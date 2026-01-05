/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in compliance
 * with license agreement with kth corp. Any redistribution or use of this software, with or without
 * modification shall be strictly prohibited without prior written approval of kth corp, and the
 * copyright notice above does not evidence any actual or intended publication of such software.
 */
package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.alliance.util.CodeConstants;
import com.kth.nkshop.emc.common.alliance.util.ConvertUtil;
import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.dao.dspdb.AllianceGoodsDspDbMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.*;
import com.kth.nkshop.emtc.cstord.api.service.AllianceCsService;
import com.kth.nkshop.emtc.cstord.api.service.AllianceOrderCreateService;
import com.kth.nkshop.emtc.cstord.api.service.AllianceOrderV2Service;
import com.kth.nkshop.emtc.domain.alliance.*;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GiftPromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeProductSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderProductSVO;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * [class 설명]
 *
 * @author seo9093
 * @version 1.0.0
 * @see
 * 
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.05.10    seo9093        최초작성
 *      </pre>
 * 
 * @since 2019.05.10
 */
@Service
public class AllianceOrderCreateServiceImpl implements AllianceOrderCreateService {
    
    /* Logger */
    private static final Logger logger = LoggerFactory.getLogger(AllianceOrderCreateServiceImpl.class);
    
    @Autowired
    private AllianceOrderMapper allianceOrderMapper;
    
    @Autowired
    private AllianceMemberMapper allianceMemberMapper;
    
    @Autowired
    private AllianceGoodsMapper goodsMapper;
    
    @Autowired
    private AllianceCsService csService;
    
    @Autowired
    private DeliveryFeeMapper deliveryFeeMapper;
    
    @Autowired
    protected StockMapper stockMapper;

    @Autowired
    private AllianceGoodsDspDbMapper goodsDspDbMapper;

    @Autowired
    private OrderPayMapper orderPayMapper;
    
    @Autowired
    private RestUtil restUtil;
    
    @Value("${api.display.url}")
    private String apiDpUrl;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public AllianceOrderCreateRVO paymentOrder(String orderId, String orderSeq) throws RestException {
        AllianceOrderCreateRVO rvo = new AllianceOrderCreateRVO();

        Map<String, Object> orderStatusMap = allianceOrderMapper.selectOrderSeqStatus(orderId, orderSeq);

        if (orderStatusMap != null) {
            if ("10".equals(orderStatusMap.get("ordStsCd"))) {
                // 주문상태 : 접수 -> 완료
                orderStatusMap.put("ordStatusCode", orderStatusMap.get("ordStsCd"));
                allianceOrderMapper.updateOrderStatus(orderStatusMap);

                // 사은품 주문상태 : 접수 -> 완료
                if ("Y".equals(orderStatusMap.get("gfInclYn"))) {
                    allianceOrderMapper.updateGiftOrderStatus(orderStatusMap);
                }

                // 결제상태 : 접수 -> 완료
                allianceOrderMapper.updatePayComplete(orderStatusMap);

                rvo.setResult("success");
                rvo.setCode("200");
                rvo.setMessage("무통장 주문 건을 신규 주문 건으로 변경하였습니다.");
            } else if ("90".equals(orderStatusMap.get("ordStatusCode"))) {
                rvo.setResult("fail");
                rvo.setCode("422");
                rvo.setMessage("무통장 입금되었으나 K쇼핑 취소된 주문입니다.");
            }
        } else {
            rvo.setResult("fail");
            rvo.setCode("404");
            rvo.setMessage("무통장 주문이 아닙니다.");
        }

        return rvo;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public AllianceOrderCreateRVO createOrder(
            AllianceOrderCreateSVO orderRequest,
            HttpServletRequest request) {

        AllianceOrderCreateRVO rvo = new AllianceOrderCreateRVO();
        String allianceOrderId = orderRequest.getAllianceOrderId();
        List<AllianceOrderProductSVO> requestProductList = orderRequest.getProductList();

        String alliance = orderRequest.getAlliance();

        if (CodeConstants.Alliance.fromCode(alliance) == null || CodeConstants.Alliance.fromMedia(orderRequest.getMediaCode()) == null) {
            rvo.setCode("400");
            rvo.setResult("fail");
            rvo.setMessage("잘못된 요청입니다.");

            return rvo;
        }

        if (StringUtil.isEmpty(orderRequest.getAddr1())) {
            rvo.setCode("400");
            rvo.setResult("fail");
            rvo.setMessage("주소정보가 없습니다.");

            return rvo;
        }

        if((orderRequest.getPhoneNo1() == null || orderRequest.getPhoneNo1().length() == 0)
                && (orderRequest.getReceiverPhone1() == null || orderRequest.getReceiverPhone1().length() == 0)) {
            rvo.setCode("400");
            rvo.setResult("fail");
            rvo.setMessage("연락처 정보가 없습니다.");

            return rvo;
        }

        try {
            // 중복 주문 기존 주문 리턴
            for(AllianceOrderProductSVO requestProduct : requestProductList) {
                String allCoOrdNo = requestProduct.getAllianceProductOrderNo();
                String orderId = allianceOrderMapper.selectOrderIdByAlliance(allCoOrdNo);

                // 기존 주문이 있다면 다시 주문이 되지 않도록 처리
                if(StringUtils.isNotEmpty(orderId)) {
                    rvo.setOrderDetail(allianceOrderMapper.selectOrderDetailList(orderId));
                    rvo.setAllianceOrderId(orderRequest.getAllianceOrderId());
                    rvo.setOrderId(orderId);

                    rvo.setCode("409");
                    rvo.setResult("fail");
                    rvo.setMessage("이미 주문 처리된 건입니다. 동일 주문에 대해서는 재주문 입력이 불가합니다.");

                    return rvo;
                }
            }

            // 상품 옵션, 사은품 판매 상태 및 재고 체크
            for(AllianceOrderProductSVO requestProduct : requestProductList) {
                //본품 재고 체크
                if(allianceOrderMapper.selectOptionCount(requestProduct.getUnitProductId()) > 0) {
                    if(null != requestProduct.getGifts() && requestProduct.getGifts().size() > 0) {
                        for(AllianceGiftVO giftList : requestProduct.getGifts()) {
                            //사은품 재고 체크
                            if(allianceOrderMapper.selectOptionCount(giftList.getGiftUnitProductId()) < 1) { //사은품 재고 없거나 판매중이 아닐경우
                                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();

                                Map<String, Object> content = new HashMap<>();
                                content.put("content", "사은품이 품절이나 판매중지 되었습니다.");
                                failCsInsert(content, "", "",
                                        orderRequest.getAlliance(), orderRequest.getAllianceOrderId(), "", 0, orderRequest, request);

                                rvo.setCode("422");
                                rvo.setResult("fail");
                                rvo.setMessage("사은품이 품절이나 판매중지 되었습니다.");

                                return rvo;
                            }
                        }
                    }
                } else { //본품 옵션이 재고가 없거나 판매중이 아닐경우
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();

                    Map<String, Object> content = new HashMap<>();
                    content.put("content", "해당 옵션이 품절이나 판매중지 되었습니다.");
                    failCsInsert(content, "", "",
                            orderRequest.getAlliance(), orderRequest.getAllianceOrderId(), "", 0, orderRequest, request);

                    rvo.setCode("422");
                    rvo.setResult("fail");
                    rvo.setMessage("해당 옵션이 품절이나 판매중지 되었습니다.");

                    return rvo;
                }

                // 방송중판매 상품만 해당됨
                if (!goodsDspDbMapper.isOnAirProduct(requestProduct.getProductId())) {
                    rvo.setCode("422");
                    rvo.setResult("fail");
                    rvo.setMessage("방송중에만 구매가 가능한 상품입니다.(방송전30분~방송종료후30분)");

                    return rvo;
                }
            }

            // 1. 회원 생성
            logger.info("=============== 1. 회원 생성 시작 ===========================");
            Map<String, String> memberResult = createMember(orderRequest);

            if (!"200".equals(memberResult.get("code"))) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                rvo.setResult("fail");
                rvo.setCode("500");
                rvo.setMessage("회원정보 생성에 실패하였습니다.");
                return rvo;
            }

            String custNo = memberResult.get("custNo");
            logger.info("회원 생성 완료. custNo: {}", custNo);

            // 2. 주문 검증
            logger.info("=============== 2. 주문 검증 시작 ===========================");
            Map<String, Object> validateResult = validateOrder(custNo, orderRequest, request);

            if (!"200".equals(validateResult.get("code"))) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                rvo.setResult(validateResult.get("result").toString());
                rvo.setCode(validateResult.get("code").toString());
                rvo.setMessage(validateResult.get("message").toString());
                return rvo;
            }
            logger.info("주문 검증 완료");

            // validateOrder에서 반환된 데이터 추출
            AlliancePayPurchaseRequestRVO inputRequest = (AlliancePayPurchaseRequestRVO) validateResult.get("inputRequest");
            AlliancePayPurchaseVO purchase = (AlliancePayPurchaseVO) validateResult.get("purchase");

            // 3. 주문 데이터 변환
            logger.info("=============== 3. 주문 데이터 변환 시작 ===========================");
            Map<String, Object> transformResult = transformOrderData(inputRequest, purchase, orderRequest, request);

            if (!"200".equals(transformResult.get("code"))) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                rvo.setResult(transformResult.get("result").toString());
                rvo.setCode(transformResult.get("code").toString());
                rvo.setMessage(transformResult.get("message").toString());
                return rvo;
            }
            logger.info("주문 데이터 변환 완료");

            // transformOrderData에서 반환된 데이터 추출
            List<PayOrderReceiptsVO> orderReceiptsList = (List<PayOrderReceiptsVO>) transformResult.get("orderReceiptsList");
            List<PayReceiverVO> receiverList = (List<PayReceiverVO>) transformResult.get("receiverList");
            PayOrdermVO orderm = (PayOrdermVO) transformResult.get("orderm");
            List<PayOrderGoodsVO> orderGoodsList = (List<PayOrderGoodsVO>) transformResult.get("orderGoodsList");
            List<PayOrderdtVO> orderdtList = (List<PayOrderdtVO>) transformResult.get("orderdtList");
            List<PayOrderPromoVO> orderPromoList = (List<PayOrderPromoVO>) transformResult.get("orderPromoList");
            List<PayOrderPromoVO> burdenPromoList = (List<PayOrderPromoVO>) transformResult.get("burdenPromoList");
            PayCustSystemVO custSystem = (PayCustSystemVO) transformResult.get("custSystem");
            List<PayOrderShipCostVO> orderShipCostList = (List<PayOrderShipCostVO>) transformResult.get("orderShipCostList");
            String insertId = transformResult.get("insertId").toString();
            Timestamp orderDate = (Timestamp) transformResult.get("orderDate");
            String orderId = transformResult.get("orderNo").toString();

            // 4. 주문 저장
            logger.info("=============== 4. 주문 저장 시작 ===========================");
            Map<String, Object> saveResult = saveOrder(
                    orderReceiptsList,
                    receiverList,
                    orderm,
                    orderGoodsList,
                    orderdtList,
                    orderPromoList,
                    burdenPromoList,
                    custSystem,
                    orderShipCostList,
                    insertId,
                    custNo,
                    orderDate,
                    orderId,
                    inputRequest
            );

            if (!"200".equals(saveResult.get("code"))) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                rvo.setResult(saveResult.get("result").toString());
                rvo.setCode(saveResult.get("code").toString());
                rvo.setMessage(saveResult.get("message").toString());
                return rvo;
            }
            logger.info("주문 저장 완료. orderNo: {}", orderId);

            // 5. 최종 성공 응답
            rvo.setResult("success");
            rvo.setCode("200");
            rvo.setMessage("주문이 정상적으로 처리되었습니다.");
            rvo.setAllianceOrderId(allianceOrderId);
            rvo.setOrderId(orderId);
            rvo.setCustNo(custNo);
            rvo.setOrderDetail(allianceOrderMapper.selectOrderDetailList(orderId));

            logger.info("=============== 주문 생성 완료 ===========================");
            logger.info("주문번호: {}, 고객번호: {}", rvo.getOrderId(), rvo.getCustNo());
        } catch (Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            logger.error("주문 처리 중 예외 발생: {}", e.getMessage(), e);

            Map<String, Object> content = new HashMap<>();
            content.put("content", "Error : " + e.getMessage());
            failCsInsert(content, "", "", orderRequest.getAlliance(), allianceOrderId, "", 0, orderRequest, request);
            rvo.setResult("fail");
            rvo.setCode("500");
            rvo.setMessage("주문 처리 중 오류가 발생했습니다.");
        }

        return rvo;
    }

    public Map<String, String> createMember(
            AllianceOrderCreateSVO orderRequest) {
        Map<String, String> resultMap = new HashMap<>();

        String alliance = orderRequest.getAlliance();
        String mediaType = CodeConstants.CODE_CUSTOMER_MEDIATYPE;

        // 회원 이름 뒤에 날짜 붙이기위해 날짜 정보 생성
        String dTime = DateUtil.getMemberTime();
        String custName = "";
        if("AUCTION".equals(alliance)) {
            custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_AUCTION_NAME + dTime;
        } else if("GMARKET".equals(alliance)) {
            custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_GMARKET_NAME + dTime;
        } else if("11ST".equals(alliance)) {
            custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_11ST_NAME + dTime;
        } else if("COUPANG".equals(alliance)) {
            custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_COUPANG_NAME + dTime;
        } else if("LOTTEON".equals(alliance)) {
            custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_LOTTEON_NAME + dTime;
        } else if("QUEENIT_API".equals(alliance)) {
            custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_CAFE24_QUEENIT_NAME + dTime;
        } else if("SSG".equals(alliance)) {
            custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_SSG_NAME + dTime;
        } else if("MADLAN".equals(alliance)){
            custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_MADLAN_NAME + dTime;
        } else if("BENEPIA".equals(alliance)){
            custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_BENEPIA_NAME + dTime;
        } else if("TOSS".equals(alliance)){
            custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_TOSS_NAME + dTime;
        }

        // 제휴회원정보 생성을 위한 기본값 세팅
        String custGb = CodeConstants.CODE_CUSTOMER_NONMEMBER_CUSTGB;
        String membGb = CodeConstants.CODE_CUSTOMER_MEMBGB;
        String custWarning = CodeConstants.CODE_CUSTOMER_CUSTWARNING;
        String dmYn = CodeConstants.CODE_CUSTOMER_DMYN;
        String country = CodeConstants.CODE_CUSTOMER_COUNTRY;
        String custRegiAgreeYn = CodeConstants.CODE_CUSTOMER_NONMEMBER_CUSTREGIAGREEYN;
        String smsYn = CodeConstants.CODE_CUSTOMER_NONMEMBER_SMSYN;
        String emailYn = CodeConstants.CODE_CUSTOMER_NONMEMBER_EMAILYN;
        String orderMedia = CodeConstants.CODE_CUSTOMER_ALLIANCE_ORDERMEDIA;

        String custGender = CodeConstants.CODE_CUSTOMER_NONMEMBER_CUSTGENDER;
        String memId = "";
        String password = "";

        String custHp = orderRequest.getPhoneNo1() + orderRequest.getPhoneNo2() + orderRequest.getPhoneNo3();
        String custTel = orderRequest.getPhoneNo1() + orderRequest.getPhoneNo2() + orderRequest.getPhoneNo3();
        String custEmail = "";

        String receiveMethod = "07";
        String selectAddr = "1";
        String postNo = CodeConstants.CODE_CUSTOMER_REGI_POSTNO;
        String postSeq = CodeConstants.CODE_CUSTOMER_REGI_POSTSEQ;

        String inputAddr = "";
        String fullAddr = "";

        // 고객번호 생성
        String custNo = allianceMemberMapper.getCustNo();

        String membNo = "";
        Map<String, Object> insertCustomerMap = new HashMap<>();
        insertCustomerMap.put("custNo", custNo);
        insertCustomerMap.put("memId", memId);
        insertCustomerMap.put("password", password);
        insertCustomerMap.put("membNo", membNo);
        insertCustomerMap.put("custName", custName);
        insertCustomerMap.put("sex", custGender);
        insertCustomerMap.put("custEmail", custEmail);
        insertCustomerMap.put("orderMedia", orderMedia);
        insertCustomerMap.put("birthDayYn", "N");
        insertCustomerMap.put("custBirth", "");
        insertCustomerMap.put("country", country);
        insertCustomerMap.put("insertId", mediaType);
        insertCustomerMap.put("modifyId", mediaType);

        allianceMemberMapper.insertTcustomer(insertCustomerMap);
        allianceMemberMapper.insertTcustomerD(insertCustomerMap);

        // ORD_CST_ETC_D,ORD_CST_ORD_PRST_S 테이블에 정보 입력
        Map<String, Object> insertCustSystemMap = new HashMap<>();
        insertCustSystemMap.put("custNo", custNo);
        insertCustSystemMap.put("custGb", custGb);
        insertCustSystemMap.put("membGb", membGb);
        insertCustSystemMap.put("custWarning", custWarning);
        insertCustSystemMap.put("birthDay", "");
        insertCustSystemMap.put("dmYn", dmYn);
        insertCustSystemMap.put("modifyId", mediaType);
        insertCustSystemMap.put("orderMedia", orderMedia);
        insertCustSystemMap.put("custRegiAgreeYn", custRegiAgreeYn);
        insertCustSystemMap.put("receiveMethod", receiveMethod);
        insertCustSystemMap.put("smsYn", smsYn);
        insertCustSystemMap.put("emailYn", emailYn);
        allianceMemberMapper.insertTcustsystem(insertCustSystemMap);
        allianceMemberMapper.insertTcustsystem2(insertCustSystemMap);

        // 기본 배송지 정보 입력
        String receiverSeq = allianceMemberMapper.getReceiverSeq(custNo);
        logger.info("배송지 seq 생성 완료 : " + receiverSeq);

        Map<String, Object> insertReceiverMap = new HashMap<>();
        insertReceiverMap.put("custNo", custNo);
        insertReceiverMap.put("custName", custName);
        insertReceiverMap.put("defaultYn", "Y");
        insertReceiverMap.put("useYn", "Y");
        insertReceiverMap.put("receiverSeq", receiverSeq);
        insertReceiverMap.put("insertId", mediaType);
        insertReceiverMap.put("modifyId", mediaType);

        String custTel1 = "";
        String custTel2 = "";
        String custTel3 = "";
        if(!CommonUtil.nvl(custTel).contentEquals("")) {
            if(custTel.length() == 9) {
                custTel1 = custTel.substring(0, 2);
                custTel2 = custTel.substring(2, 5);
                custTel3 = custTel.substring(5, 9);
            } else if(custTel.length() == 10) {
                custTel1 = custTel.substring(0, 3);
                custTel2 = custTel.substring(3, 6);
                custTel3 = custTel.substring(6, 10);
            } else if(custTel.length() ==  11) {
                custTel1 = custTel.substring(0, 3);
                custTel2 = custTel.substring(3, 7);
                custTel3 = custTel.substring(7, 11);
            } else if(custTel.length() ==  12) {
                custTel1 = custTel.substring(0, 4);
                custTel2 = custTel.substring(4, 8);
                custTel3 = custTel.substring(8, 12);
            }
        }
        insertReceiverMap.put("custTel", custTel);
        insertReceiverMap.put("custTel1", custTel1);
        insertReceiverMap.put("custTel2", custTel2);
        insertReceiverMap.put("custTel3", custTel3);

        String custHp1 = "";
        String custHp2 = "";
        String custHp3 = "";
        if(!CommonUtil.nvl(custHp).contentEquals("")) {
            if(custHp.length() == 10) {
                custHp1 = custHp.substring(0, 3);
                custHp2 = custHp.substring(3, 6);
                custHp3 = custHp.substring(6, 10);
            } else if(custHp.length() == 11) {
                custHp1 = custHp.substring(0, 3);
                custHp2 = custHp.substring(3, 7);
                custHp3 = custHp.substring(7, 11);
            } else if(custHp.length() ==  12) {
                custHp1 = custHp.substring(0, 4);
                custHp2 = custHp.substring(4, 8);
                custHp3 = custHp.substring(8, 12);
            }
        }
        insertReceiverMap.put("custHp", custHp);
        insertReceiverMap.put("custHp1", custHp1);
        insertReceiverMap.put("custHp2", custHp2);
        insertReceiverMap.put("custHp3", custHp3);

        insertReceiverMap.put("postNo", postNo);
        insertReceiverMap.put("postSeq", postSeq);
        insertReceiverMap.put("inputAddr", inputAddr);
        insertReceiverMap.put("fullAddr", fullAddr);
        insertReceiverMap.put("selectAddr", selectAddr);

        insertReceiverMap.put("roadPostNo", postNo);
        insertReceiverMap.put("roadPostSeq", postSeq);
        insertReceiverMap.put("roadPostAddr", inputAddr);
        insertReceiverMap.put("stdPostNo", "");
        insertReceiverMap.put("stdPostSeq", "");
        insertReceiverMap.put("stdPostAddr", "");

        allianceMemberMapper.insertReceiver(insertReceiverMap);
        logger.info("배송지 정보 입력 완료");

        resultMap.put("code", "200");
        resultMap.put("result", "success");
        resultMap.put("message", "회원정보 생성에 성공하였습니다.");
        resultMap.put("custNo", custNo);

        return resultMap;
    }

    public Map<String, Object> validateOrder(
            String custNo,
            AllianceOrderCreateSVO orderRequest,
            HttpServletRequest request) throws RestException, CloneNotSupportedException {

        String mediaCode = orderRequest.getMediaCode();
        String alliance = orderRequest.getAlliance();
        String allianceOrderId = orderRequest.getAllianceOrderId();

        Map<String, Object> resultMap = new HashMap<>();

        String orderMedia = CodeConstants.CODE_CUSTOMER_ALLIANCE_ORDERMEDIA;

        AlliancePayPurchaseVO purchase = new AlliancePayPurchaseVO();

        List<AllianceOrderProductSVO> requestProductList = orderRequest.getProductList();

        String custPhoneNo = "";
        String receiverPhoneNo = "";

        custPhoneNo = orderRequest.getPhoneNo1() + orderRequest.getPhoneNo2() + orderRequest.getPhoneNo3();
        receiverPhoneNo = orderRequest.getReceiverPhone1() + orderRequest.getReceiverPhone2() + orderRequest.getReceiverPhone3();

        purchase.setOrderMedia(orderMedia);
        purchase.setMediaCode(mediaCode);

        AlliancePayMemberRVO member = allianceMemberMapper.selectPayMemberBaseInfo(custNo);

        AlliancePayPurchaseRequestRVO inputRequest = null;

        String membGb = "XX";

        List<AlliancePayOrderGoodsInfoRVO> orderProductList = new ArrayList<>();
        AlliancePayOrderGoodsInfoRVO orderProduct = null;

        List<PayGiftGoodsVO> goodsPromo10 = new ArrayList<>();
        PayPromoVO goodsPromo30 = new PayPromoVO();
        List<PayPromoVO> goodsPromoList = null;

        // 배송지 정보 설정
        if (member != null) {
            membGb = member.getMembGb();

            inputRequest = new AlliancePayPurchaseRequestRVO();
            inputRequest.setCustName(member.getCustName());
            inputRequest.setCustTel1(orderRequest.getPhoneNo1());
            inputRequest.setCustTel2(orderRequest.getPhoneNo2());
            inputRequest.setCustTel3(orderRequest.getPhoneNo3());
            inputRequest.setBuyerTel(inputRequest.getCustTel1() + inputRequest.getCustTel2() + inputRequest.getCustTel3());
            inputRequest.setReceiverHp1(orderRequest.getPhoneNo1());
            inputRequest.setReceiverHp2(orderRequest.getPhoneNo2());
            inputRequest.setReceiverHp3(orderRequest.getPhoneNo3());
            inputRequest.setEmail(member.getEmailAddr());
            inputRequest.setSinglePaymentYn("N");
            inputRequest.setBankExpireDate(CodeConstants.CODE_CUSTOMER_BANKEXPIREDATE);
            inputRequest.setBuyername(member.getCustName());
            inputRequest.setMemId(member.getMemId());

            inputRequest.setInputPost(CommonUtil.nvl(member.getReceiverPost()).contentEquals("") ? "" : member.getReceiverPost());
            inputRequest.setInputPostSeq(CommonUtil.nvl(member.getReceiverPostSeq()).contentEquals("") ? "" : member.getReceiverPostSeq());
            inputRequest.setInputAddr(CommonUtil.nvl(member.getReceiverBase()).contentEquals("") ? "" : member.getReceiverBase());
            inputRequest.setInputCustAreaGb(CommonUtil.nvl(member.getReceiverCustAreaGb()).contentEquals("") ? "" : member.getReceiverCustAreaGb());
            inputRequest.setInputDetail(CommonUtil.nvl(member.getReceiverPostAddr()).contentEquals("") ? "" : member.getReceiverPostAddr());

            inputRequest.setJibunPost(CommonUtil.nvl(member.getReceiverStdPost()).contentEquals("") ? "" : member.getReceiverStdPost());
            inputRequest.setJibunPostSeq(CommonUtil.nvl(member.getReceiverStdPostSeq()).contentEquals("") ? "" : member.getReceiverStdPostSeq());
            inputRequest.setJibunAddr(CommonUtil.nvl(member.getReceiverStdBase()).contentEquals("") ? "" : member.getReceiverStdBase());
            inputRequest.setJibunCustAreaGb(CommonUtil.nvl(member.getReceiverStdCustAreaGb()).contentEquals("") ? "" : member.getReceiverStdCustAreaGb());
            inputRequest.setJibunDetail(CommonUtil.nvl(member.getReceiverStdPostAddr()).contentEquals("") ? "" : member.getReceiverStdPostAddr());

            inputRequest.setRoadPost(CommonUtil.nvl(member.getReceiverRoadPost()).contentEquals("") ? "" : member.getReceiverRoadPost());
            inputRequest.setRoadPostSeq(CommonUtil.nvl(member.getReceiverRoadPostSeq()).contentEquals("") ? "" : member.getReceiverRoadPostSeq());
            inputRequest.setRoadAddr(CommonUtil.nvl(member.getReceiverRoadBase()).contentEquals("") ? "" : member.getReceiverRoadBase());
            inputRequest.setRoadCustAreaGb(CommonUtil.nvl(member.getReceiverRoadCustAreaGb()).contentEquals("") ? "" : member.getReceiverRoadCustAreaGb());
            inputRequest.setRoadDetail(CommonUtil.nvl(member.getReceiverRoadPostAddr()).contentEquals("") ? "" : member.getReceiverRoadPostAddr());

            inputRequest.setReceiverName(orderRequest.getName());

            // 회원 기본정보 확인 내용중 우편번호가 있으면서 999999, 999998 이 아닌 경우에는 회원정보에서 가져온 주소 사용
            // 우편번호가 없거나 999999, 999998인 경우에는 입력받은 주소로 사용
            if("999999".equals(member.getReceiverPost()) || "999998".equals(member.getReceiverPost())) {
                inputRequest.setInputPost("");
                inputRequest.setInputPostSeq("");
                inputRequest.setInputAddr("");
                inputRequest.setInputCustAreaGb("");
                inputRequest.setInputDetail("");
                inputRequest.setSelectAddr("1");
                inputRequest.setCustName(member.getCustName());
                inputRequest.setCustTel1(orderRequest.getPhoneNo1());
                inputRequest.setCustTel2(orderRequest.getPhoneNo2());
                inputRequest.setCustTel3(orderRequest.getPhoneNo3());
                inputRequest.setBuyerTel(inputRequest.getCustTel1() + inputRequest.getCustTel2() + inputRequest.getCustTel3());
                inputRequest.setReceiverHp1(orderRequest.getPhoneNo1());
                inputRequest.setReceiverHp2(orderRequest.getPhoneNo2());
                inputRequest.setReceiverHp3(orderRequest.getPhoneNo3());

                if(!custPhoneNo.equals(receiverPhoneNo)) {
                    inputRequest.setReceiverHp1(orderRequest.getReceiverPhone1());
                    inputRequest.setReceiverHp2(orderRequest.getReceiverPhone2());
                    inputRequest.setReceiverHp3(orderRequest.getReceiverPhone3());
                }

                inputRequest.setEmail(member.getEmailAddr());
                inputRequest.setSinglePaymentYn("N");
                inputRequest.setBankExpireDate(CodeConstants.CODE_CUSTOMER_BANKEXPIREDATE);
                inputRequest.setBuyername(member.getCustName());
                inputRequest.setMemId(member.getMemId());
                inputRequest.setReceiverName(orderRequest.getName());

                String addr = orderRequest.getAddr1();
                String postNo = orderRequest.getPostNo();

                if(!CommonUtil.nvl(postNo).contentEquals("")) {
                    if(postNo.contains("-")) {
                        postNo = postNo.replace("-", "");
                    }
                }

                AllianceAddrZipRVO postMap = allianceMemberMapper.getRecentPostSeqForPostNo(postNo);

                String postCustAreaGb = "";
                String postSelectAddr = "1";
                if(!CommonUtil.nvl(postMap).contentEquals("")) {
                    postCustAreaGb = String.valueOf(postMap.getDlvArTpCd());
                } else {
                    postCustAreaGb = "10";
                }

                String seqAddr = orderRequest.getAddr2();
                String detailAddr = orderRequest.getAddr3();
                String detailAddrVal = orderRequest.getAddr3();
                String tempAddr = "";
                if(seqAddr.indexOf("(")> -1 && seqAddr.indexOf(")")> -1){
                    int index1 = seqAddr.indexOf("(", 1);
                    int index2 = seqAddr.lastIndexOf(")");
                    tempAddr = seqAddr.substring(index1, index2+1);
                    seqAddr = seqAddr.substring(0, index1);
                    detailAddr = detailAddrVal + tempAddr;
                }

                inputRequest.setInputPost(orderRequest.getPostNo());
                inputRequest.setInputAddr(detailAddrVal);
                inputRequest.setInputPostSeqAddr(seqAddr);
                inputRequest.setInputCustAreaGb(postCustAreaGb);

                inputRequest.setInputDetail(detailAddr);

                inputRequest.setFullAddr(addr);
                inputRequest.setSelectAddr(postSelectAddr);
            }

            // 주문서 입력용 정보 생성
            inputRequest.setCashReceiptReqeustGb("1");
            inputRequest.setCashReceiptReqeustNo(member.getReceiverHp1() + member.getReceiverHp2() + member.getReceiverHp3());

            // 주문할 상품의 상태 확인
            List<AllianceOrderProductSVO> tmpOrderList = new ArrayList<>();
            AlliancePaySelectGoodsSVO tmpOg = null;

            String prdId = "";
            String dpPrdId = "";
            for (AllianceOrderProductSVO requestProduct : requestProductList) {
                prdId = requestProduct.getProductId();
                String productName = "";
                double price = 0;

                String priceSeq = "";
                Map<String, Object> priceMap = new HashMap<>();

                SalePriceHistoryVO lastPriceHistory = goodsDspDbMapper.selectLastSalePriceHistory(alliance, requestProduct.getDpPrdId(), orderRequest.getAllOrdDate());

                if (lastPriceHistory != null && prdId != null && !prdId.equals(requestProduct.getDpPrdId())){
                    lastPriceHistory = goodsDspDbMapper.selectLastSalePrice(prdId, orderRequest.getAllOrdDate(), lastPriceHistory.getSlPc());
                }

                PromotionHistoryVO lastPromotionHistory = goodsDspDbMapper.selectLastPromotionHistory(alliance, requestProduct.getDpPrdId(), orderRequest.getAllOrdDate());

                if (lastPriceHistory != null && lastPromotionHistory != null){
                    logger.info("{} last sale price history exists", ConvertUtil.objectToJson(lastPriceHistory));
                    priceMap.put("goodsPriceSeq", lastPriceHistory.getPrdPcSeq());

                    if (CodeConstants.CODE_AUCTION_MEDIACODE.equals(mediaCode) || CodeConstants.CODE_GMARKET_MEDIACODE.equals(mediaCode)){
                        if (!"Y".equals(goodsDspDbMapper.isValidPromotion(orderRequest.getAllOrdDate(), lastPromotionHistory.getPmtNo()))){
                            logger.info("이베이 프로모션 종료됨 할인 제외 처리, 주문번호 : {}", allianceOrderId);
                            lastPromotionHistory.setPmtNo(null);
                            lastPromotionHistory.setDsnAmt(new BigDecimal("0"));
                            lastPromotionHistory.setArsDsnAmt(new BigDecimal("0"));
                        }
                    }

                    requestProduct.setLastSalePrice(lastPriceHistory);
                    requestProduct.setLastPromotion(lastPromotionHistory);
                } else {
                    Map<String, Object> content = new HashMap<String, Object>();
                    content.put("content", "Error : 상품 가격의 연동 이력이 없습니다.");
                    failCsInsert(content, "", custNo, alliance, allianceOrderId, "", 0, orderRequest, request);

                    resultMap.put("code", "404");
                    resultMap.put("result", "fail");
                    resultMap.put("message", "상품 가격의 연동 이력이 없습니다.");
                    return resultMap;
                }

                logger.info("002. price map size : " + priceMap.size());
                priceSeq = String.valueOf(priceMap.get("goodsPriceSeq"));

                if(!CommonUtil.nvl(priceSeq).contentEquals("")) {
                    requestProduct.setPriceSeq(priceSeq);
                } else {
                    logger.error("Error : 상품 가격의 일련번호가 없습니다.");
                    Map<String, Object> content = new HashMap<String, Object>();
                    content.put("content", "Error : 상품 가격의 일련번호가 없습니다.");
                    failCsInsert(content, "", custNo, alliance, allianceOrderId, "", 0, orderRequest, request);

                    resultMap.put("code", "404");
                    resultMap.put("result", "fail");
                    resultMap.put("message", "상품 가격의 일련번호가 없습니다.");
                    return resultMap;
                }

                AlliancePayGoodsRVO goods = goodsMapper.selectPayGoods(
                        orderMedia, mediaCode, membGb, requestProduct.getProductId(), member.getEmYn(), purchase.getMediaGb(), "", requestProduct.getPriceSeq());
                if (goods != null) {
                    productName = goods.getMobileGoodsName();
                    price = goods.getSalePrice();

                    tmpOrderList.add(requestProduct);

                    int orderQty = 0;
                    orderQty = requestProduct.getOrderQty();

                    if(orderQty < goods.getOrderMinQty()) {
                        Map<String, Object> content = new HashMap<String, Object>();
                        content.put("content", "본 상품의 최소구매수량은 " + goods.getOrderMinQty() + "개 입니다.");
                        failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);

                        resultMap.put("result", "fail");
                        resultMap.put("code", "422");
                        resultMap.put("message", "본 상품의 최소구매수량은 " + goods.getOrderMinQty() + "개 입니다.");
                        return resultMap;
                    }

                } else {
                    Map<String, Object> content = new HashMap<String, Object>();
                    content.put("content", "판매중인 상품이 아닙니다.[" + prdId + "]");
                    failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);

                    resultMap.put("result", "fail");
                    resultMap.put("code", "422");
                    resultMap.put("message", "판매중인 상품이 아닙니다.");
                    return resultMap;
                }
            }

            requestProductList = tmpOrderList;

            // 주문 관련 테이블에 저장할 상품정보 생성
            for (AllianceOrderProductSVO requestProduct : requestProductList) {
                goodsPromo10 = new ArrayList<>();
                goodsPromo30 = new PayPromoVO();

                dpPrdId = requestProduct.getDpPrdId();
                prdId = requestProduct.getProductId();
                String productName = "";
                double price = 0;

                if (null != requestProduct.getGifts() && 0 < requestProduct.getGifts().size()) {
                    requestProduct.setGiftListCount(requestProduct.getGifts().size());
                }

                AlliancePayGoodsRVO product = goodsMapper.selectPayGoods(
                        orderMedia, mediaCode, membGb, requestProduct.getProductId(), member.getEmYn(), purchase.getMediaGb(), "", requestProduct.getPriceSeq());

                if (product != null) {
                    productName = product.getMobileGoodsName();
                    price = product.getSalePrice();

                    //WHL_ORD_MDA_YN전체주문매체여부
                    if ("Y".equals(product.getOrderMediaSaleYn())) {
                        //SL_BGN_DTM ~ SL_CL_DTM판매기간미포함
                        if ("N".equals(product.getSaleDurYn())) {
                            Map<String, Object> content = new HashMap<String, Object>();
                            content.put("content", product.getMobileGoodsName() + "은 판매중인 상품이 아닙니다.[" + prdId + "]");
                            failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);

                            resultMap.put("code", "422");
                            resultMap.put("result", "fail");
                            resultMap.put("message", product.getMobileGoodsName() + "은 판매중인 상품이 아닙니다.");
                            return resultMap;
                        }

                        requestProduct.setTotalOrderQty(this.getCalGoodsSumOrderQty(requestProduct, requestProductList));

                        String shipOrderMsg = "";
                        //DLVF_PLCY_CLSF_CD배송비정책유형코드
                        if ("A".equals(product.getShipCostFlag())) {
                            //ISMN_DLVF도서산간배송비
                            if (0 < product.getAddOrdCostAmt()) {
                                shipOrderMsg = "";
                            } else {
                                shipOrderMsg = "무료배송";
                            }
                        } else if ("B".equals(product.getShipCostFlag())) {
                            shipOrderMsg = "";
                        } else {
                            shipOrderMsg = "";
                        }
                        product.setShipOrderMsg(shipOrderMsg);
                        product.setNorestMonths(StringUtil.getNorestAllotMonthsNumber(product.getNorestAllotMonths()));

                        String entpMasterCode = allianceOrderMapper.selectEntpMasterCode(product.getEntpCode());
                        product.setEntpMasterCode(entpMasterCode);

                        purchase.setJewelryGoodsYN("Y");
                        purchase.setEcouponMhowsGoodsYN("Y");

                        PayGoodsdtVO productDetail = goodsMapper.selectPayGoodsdtByGoodsCode(prdId, requestProduct.getUnitProductId(), product.getStockChkPlace());

                        // 가격할인정보 설정 및, 여러 조건에 의해 판매 가능 여부 체크함(매체 판매 가능여부, 판매종료등등..)
                        if (productDetail != null) {
                            orderProduct = new AlliancePayOrderGoodsInfoRVO();

                            // 대표(전시)상품코드 추가 : https://jira.ktalpha.com/browse/MOBDXDEV-327
                            if(StringUtils.isNotEmpty(requestProduct.getDpPrdId())) {
                                orderProduct.setDpPrdId(requestProduct.getDpPrdId()); //대표상품코드
                            } else { //대표 상품코드가 넘어오지 않은경우 하위 상품코드를 세팅
                                orderProduct.setDpPrdId(requestProduct.getProductId()); //하위 상품코드
                            }

                            orderProduct.setGoods(product);
                            orderProduct.setTotalOrderQty(requestProduct.getTotalOrderQty());

                            // gmarket 주문번호가 입력될 수 있도록 세팅해준다.
                            orderProduct.setGmarketOrderNo(requestProduct.getAllianceProductOrderNo());
                            //SHOP구분코드(10:방송,20:온라인)
                            orderProduct.setShpTpCd(requestProduct.getShpTpCd());
                            //주문수량코드(1:실재고수량 2:공급계획수량 3:주문가능수량)
                            orderProduct.setOrdQtyTpCd(productDetail.getOrdQtyTpCd());
                            //공급계획ID
                            orderProduct.setSplyPlanId(com.kth.nkshop.emc.common.util.StringUtil.defaultString(productDetail.getSplyPlanId(),""));
                            //공급계획상세일련번호
                            orderProduct.setSplyPlanDtlSeq(com.kth.nkshop.emc.common.util.StringUtil.defaultString(productDetail.getSplyPlanDtlSeq(),""));

                            if (0 < productDetail.getOrderAbleCount()) {
                                if (requestProduct.getOrderQty() <= productDetail.getOrderAbleCount()) {
                                    if("00".equals(productDetail.getSaleGb())){//SL_STS_CD-판매상태코드
                                        orderProduct.setOrderQty(requestProduct.getOrderQty());
                                        orderProduct.setGoodsdtCode(productDetail.getGoodsdtCode());
                                        orderProduct.setGoodsdtInfo(productDetail.getGoodsdtInfo());

                                        // 상품의 가격정보조회 - saleMedia를 찾기 위한 조회
                                        String saleMedia = "65";
                                        Map<String, Object> priceMap = new HashMap<>();

                                        priceMap.put("salePrice", requestProduct.getLastSalePrice().getSlPc());
                                        priceMap.put("buyCost", requestProduct.getLastSalePrice().getPrsCost());

                                        orderProduct.setBuyCost(new BigDecimal(priceMap.get("buyCost").toString()).doubleValue());

                                        PromotionTargetSVO promotionTargetSVO = new PromotionTargetSVO();
                                        PromotionResponse promotionResponse = new PromotionResponse();

                                        //https://jira.ktalpha.com/browse/MOBDXDEV-327 대표 상품 코드로 프로모션 조회
                                        if(StringUtils.isEmpty(dpPrdId)){
                                            //대표상품 코드가 없으면 prdId로 조회
                                            promotionTargetSVO.setPrdId(productDetail.getGoodsCode());
                                        } else {
                                            promotionTargetSVO.setPrdId(dpPrdId); //대표 상품 코드로 프로모션 정보 조회
                                        }

                                        promotionTargetSVO.setSlMdaTpCd(saleMedia);
                                        promotionTargetSVO.setMdaCd(mediaCode);

                                        // 방송상품 ARS 자동할인 제외
                                        if(com.kth.nkshop.emc.common.util.CodeConstants.SRCNG_MDA_TP_CD_01.equals(product.getSrcngMdaTpCd())){
                                            promotionTargetSVO.setArsDsnYn("N");
                                        }
                                        logger.info("### ARS 자동할인 여부 : " + promotionTargetSVO.getArsDsnYn());

                                        RestResponse<PromotionResponse> responseResult = new RestResponse<PromotionResponse>();
                                        responseResult = (RestResponse<PromotionResponse>) restUtil.sendPOSTRestFul(
                                                apiDpUrl + "/api/promotion/getPromotion", promotionTargetSVO, RestResponse.class,
                                                restUtil.getHeader()).getBody();
                                        promotionResponse = objectMapper.convertValue(responseResult.getData(), PromotionResponse.class);
                                        logger.info("프로모션 조회 >>> {}", ConvertUtil.objectToJson(promotionResponse));

                                        try {
                                            if (requestProduct.getLastSalePrice() != null && requestProduct.getLastPromotion() != null){
                                                logger.info("### Order Price Check ### {},{},{},{},{},{},{},{},{},{},{},{},{},{},{}", alliance, orderRequest.getAllOrdDate(), requestProduct.getDpPrdId(), prdId,
                                                        requestProduct.getLastSalePrice().getPrdPcSeq(), requestProduct.getLastSalePrice().getSlPc(), requestProduct.getLastSalePrice().getLinkDtm(),
                                                        requestProduct.getLastPromotion().getPmtNo(), requestProduct.getLastPromotion().getArsDsnAmt(), requestProduct.getLastPromotion().getDsnAmt(), requestProduct.getLastPromotion().getLinkDtm(),
                                                        promotionResponse.getTargetRvo().getPrdPcSeq(), promotionResponse.getTargetRvo().getSlPc(),
                                                        promotionResponse.getArsDiscount() == null ? ",0" : promotionResponse.getArsDiscount().getIntgEventId() + "," + promotionResponse.getArsDiscount().getOfrAmt(),
                                                        promotionResponse.getDiscountPrice() == null ? ",0" : promotionResponse.getDiscountPrice().getIntgEventId() + "," + promotionResponse.getDiscountPrice().getOfrAmt()
                                                );
                                            }
                                        } catch (Exception e){
                                            logger.info("### ERROR Order Price Check ###");
                                        }

                                        goodsPromoList = new ArrayList<>();
                                        BigDecimal salePrice = new BigDecimal(priceMap.get("salePrice").toString());
                                        PayPromoVO payPromoVO = new PayPromoVO();

                                        logger.info("{} last promotion history exists", ConvertUtil.objectToJson(requestProduct.getLastPromotion()));
                                        /*
                                         * (원판매액 - ars할인액) 기준으로 가격할인, 중복할인 적용
                                         */
                                        orderProduct.getGoods().setArsDcAmt(0);
                                        //ARS할인 프로모션
                                        if (requestProduct.getLastPromotion().getArsDsnAmt().intValue() > 0){
                                            //2021.1027 매입유형 추가 / 직매입일경우 당사부담 100%
                                            PromotionRVO promotionArsDsn = goodsDspDbMapper.selectPromotionByHistory("299912319999M");
                                            promotionArsDsn.setShopBrnAmt(requestProduct.getLastSalePrice().getShopArsDsnAmt());
                                            promotionArsDsn.setDlrBrnAmt(requestProduct.getLastSalePrice().getDlrArsDsnAmt());
                                            promotionArsDsn.setOfrAmt(requestProduct.getLastPromotion().getArsDsnAmt());

                                            payPromoVO = this.getApplyPromotionList(promotionArsDsn, salePrice, prdId, "ARS할인 프로모션", product.getBuyDivCode());

                                            if(null != payPromoVO) {
                                                goodsPromoList.add(payPromoVO);
                                                salePrice = salePrice.subtract(new BigDecimal(String.valueOf(payPromoVO.getDoAmt())));
                                                orderProduct.getGoods().setArsDcAmt(payPromoVO.getDoAmt());
                                            }
                                        }

                                        //가격할인 프로모션
                                        if ( StringUtil.isNotEmpty(requestProduct.getLastPromotion().getPmtNo()) && !"299912319999M".equals(requestProduct.getLastPromotion().getPmtNo())){
                                            PromotionRVO promotionDsn = goodsDspDbMapper.selectPromotionByHistory(requestProduct.getLastPromotion().getPmtNo());
                                            if(promotionDsn.getOfrAmt().intValue() > 0) {
                                                //2021.1027 매입유형 추가 / 직매입일경우 당사부담 100%
                                                payPromoVO = this.getApplyPromotionList(promotionDsn, salePrice, prdId, "가격할인 프로모션", product.getBuyDivCode());

                                                if(null != payPromoVO) {
                                                    goodsPromoList.add(payPromoVO);
                                                }
                                            }
                                        }

                                        //사은품
                                        List<GiftPromotionRVO> promotionGiftList = null;
                                        if(promotionResponse != null && promotionResponse.getGiftPromotionList() != null && promotionResponse.getGiftPromotionList().size() > 0) {
                                            promotionGiftList = promotionResponse.getGiftPromotionList();
                                            for(GiftPromotionRVO vo:promotionGiftList) {
                                                payPromoVO = new PayPromoVO();
                                                payPromoVO.setPromoNo(vo.getIntgEventId());
                                                payPromoVO.setPromoName(vo.getIntgEventNm());
                                                payPromoVO.setPromoBdate(vo.getIntgEventBgnDtm().toString());
                                                payPromoVO.setPromoEdate(vo.getIntgEventClDtm().toString());
                                                payPromoVO.setMinMarginRate(vo.getStdMagnRt().doubleValue());
                                                payPromoVO.setMarginRateYn(vo.getStdMagnRt().doubleValue() > 0?"Y":"N");

                                                payPromoVO.setLimitYn(vo.getLmtdQtyYn());
                                                payPromoVO.setLimitQty((int)vo.getLmtdQty());

                                                //vo.getGfPaymTpCd();//사은품지급코드(10   전체제공),(20   사은품선택)
                                                payPromoVO.setDoType("10");

                                                logger.info("사은품 프로모션 >>> " + ConvertUtil.objectToJson(payPromoVO));

                                                goodsPromoList.add(payPromoVO);
                                            }
                                        }

                                        //추가구성품
                                        List<GiftPromotionRVO> promotionAddCompList = null;
                                        if(promotionResponse != null && promotionResponse.getAddComponentsList() != null && promotionResponse.getAddComponentsList().size() > 0) {
                                            promotionAddCompList = promotionResponse.getAddComponentsList();
                                            for(GiftPromotionRVO vo:promotionAddCompList) {
                                                payPromoVO = new PayPromoVO();
                                                payPromoVO.setPromoNo(vo.getIntgEventId());
                                                payPromoVO.setPromoName(vo.getIntgEventNm());
                                                payPromoVO.setPromoBdate(vo.getIntgEventBgnDtm().toString());
                                                payPromoVO.setPromoEdate(vo.getIntgEventClDtm().toString());
                                                payPromoVO.setMinMarginRate(vo.getStdMagnRt().doubleValue());
                                                payPromoVO.setMarginRateYn(vo.getStdMagnRt().doubleValue() > 0?"Y":"N");

                                                payPromoVO.setLimitYn(vo.getLmtdQtyYn());
                                                payPromoVO.setLimitQty((int)vo.getLmtdQty());

                                                payPromoVO.setDoType("90");

                                                logger.info("추가구성품 프로모션 >>> " + ConvertUtil.objectToJson(payPromoVO));

                                                goodsPromoList.add(payPromoVO);
                                            }
                                        }

                                        if (null != goodsPromoList) {
                                            logger.info("### goodsPromoList {}", ConvertUtil.objectToJson(goodsPromoList));

                                            PayPromoVO po = null;
                                            for (int i = 0; i < goodsPromoList.size(); i++) {
                                                po = new PayPromoVO();
                                                po = goodsPromoList.get(i);

                                                //10사은품90추가구성품
                                                if ("10".equals(po.getDoType()) || "90".equals(po.getDoType())) {
                                                    // 쿠팡의 경우 사은품 프로모션이 있는 상품이 주문에 들어올 경우 판매자 인입취소한다
                                                    //2020.08.20 위메프도 마찬가지로 사은품 있는 상품 연동 안함
                                                    if((alliance.equals("COUPANG") || alliance.equals("WMP")) && ("10".equals(po.getDoType()) || "90".equals(po.getDoType()))) {
                                                        Map<String, Object> content = new HashMap<String, Object>();
                                                        content.put("content", "사은품이 있는 상품은 주문할 수 없습니다.");
                                                        failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);

                                                        resultMap.put("code", "422");
                                                        resultMap.put("result", "fail");
                                                        resultMap.put("message", "사은품이 있는 상품은 주문할 수 없습니다.");
                                                        return resultMap;
                                                    }

                                                    List<PayGiftGoodsVO> giftList = goodsMapper.selectPayGiftGoodsByPromoNo(po.getPromoNo(), prdId);

                                                    if (null != giftList) {
                                                        if (0 < requestProduct.getGiftListCount()) {
                                                            for (PayGiftGoodsVO gf : giftList) {
                                                                // G마켓에서는 프로모션 번호와 프로모션의 일련번호가 오지 않으므로 주문 단계에서 확인하여 넣어주어야 한다.
                                                                String giftGoodsCode = "";
                                                                String giftPromoNo = "";
                                                                String giftPromoSeq = "";

                                                                giftGoodsCode = gf.getGiftGoodsCode();
                                                                giftPromoNo = gf.getPromoNo();
                                                                giftPromoSeq = gf.getPromoSeq();

                                                                for (AllianceGiftVO psgf : requestProduct.getGifts()) {
                                                                    // 인입받은 사은품의 상품정보와 DB에서 확인한 상품의 정보가 동일할 경우 인입받은 상품의 사은품 프로모션 정보로 DB에서 확인한 프로모션 정보를 넣어준다.
                                                                    if(giftGoodsCode.equals(psgf.getGiftProductId())) {
                                                                        if(CommonUtil.nvl(psgf.getPromoNo()).contentEquals("")) {
                                                                            psgf.setPromoNo(giftPromoNo);
                                                                            psgf.setPromoSeq(giftPromoSeq);
                                                                        }
                                                                    }

                                                                    if(gf.getPromoNo().equals(psgf.getPromoNo())) {
                                                                        if (gf.getGiftGoodsCode().equals(psgf.getGiftProductId())) {
                                                                            PayGoodsdtVO giftdt = goodsMapper.selectPayGoodsdtByGoodsCode(gf.getGiftGoodsCode(), psgf.getGiftUnitProductId()
                                                                                    , gf.getStockChkPlace());

                                                                            if (null != giftdt) {
                                                                                if (0 < giftdt.getOrderAbleCount()) {
                                                                                    if (giftdt.getOrderAbleCount() >= requestProduct.getOrderQty()) {
                                                                                        //2015.09.14 단품의 판매구분 체크
                                                                                        if("00".equals(giftdt.getSaleGb())){
                                                                                            logger.info("선택사은품psgf >> {}", psgf.getGiftUnitProductId() );
                                                                                            logger.info("선택사은품giftdt >> {}", giftdt.getGoodsdtCode() );
                                                                                            gf.setSelectGiftGoodsdtCode(psgf.getGiftUnitProductId());
                                                                                            gf.setSelectGiftGoodsdtInfo(giftdt.getGoodsdtInfo());
                                                                                            gf.setAppType(po.getAppType());
                                                                                            gf.setDoType(po.getDoType());
                                                                                            gf.setValidDays(po.getValidDays());
                                                                                            gf.setOwnProcCost(po.getOwnProcCost());
                                                                                            gf.setEntpProcCost(po.getEntpProcCost());

                                                                                            //2017.01.06 사은품 한정수량 체크
                                                                                            gf.setLimitYn(po.getLimitYn()); //프로모션 한정수량 제한여부
                                                                                            gf.setLimitQty(po.getLimitQty()); //프로모션 한정수량

                                                                                            //주문수량코드(1:실재고수량 2:공급계획수량 3:주문가능수량)
                                                                                            gf.setOrdQtyTpCd(giftdt.getOrdQtyTpCd());
                                                                                            //공급계획ID
                                                                                            gf.setSplyPlanId(com.kth.nkshop.emc.common.util.StringUtil.defaultString(giftdt.getSplyPlanId(),""));
                                                                                            //공급계획상세일련번호
                                                                                            gf.setSplyPlanDtlSeq(com.kth.nkshop.emc.common.util.StringUtil.defaultString(giftdt.getSplyPlanDtlSeq(),""));

                                                                                            goodsPromo10.add(gf);

                                                                                        }else{
                                                                                            logger.error("{}", "[사은품] " + giftdt.getGoodsdtInfo() + " 단품은 판매종료 되었습니다.");
                                                                                            Map<String, Object> content = new HashMap<String, Object>();
                                                                                            content.put("content", "[사은품] " + giftdt.getGoodsdtInfo() + " 단품은 판매종료 되었습니다.");
                                                                                            failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);

                                                                                            resultMap.put("code", "422");
                                                                                            resultMap.put("result", "fail");
                                                                                            resultMap.put("message", "[사은품] " + giftdt.getGoodsdtInfo() +  " 단품은 판매종료 되었습니다.");
                                                                                            return resultMap;
                                                                                        }
                                                                                    } else {
                                                                                        Map<String, Object> content = new HashMap<String, Object>();
                                                                                        content.put("content", "[사은품] "+ gf.getGiftGoodsName() + " 남은 수량을 초과 하였습니다. [남은수량 : " + giftdt.getOrderAbleCount() + ", 주문수량" + requestProduct.getOrderQty() + "]");
                                                                                        failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);

                                                                                        resultMap.put("code", "422");
                                                                                        resultMap.put("result", "fail");
                                                                                        resultMap.put("message", "[사은품] " + gf.getGiftGoodsName() + " 남은 수량을 초과 하였습니다.(남은수량 : " + giftdt.getOrderAbleCount() + ")");
                                                                                        return resultMap;
                                                                                    }
                                                                                } else {
                                                                                    logger.error("{}", "[사은품] " + gf.getGiftGoodsName() + " 매진되었습니다. [" + gf.getGiftGoodsCode() + "]");
                                                                                    Map<String, Object> content = new HashMap<String, Object>();
                                                                                    content.put("content", "[사은품] " + gf.getGiftGoodsName() + " 매진되었습니다. [" + gf.getGiftGoodsCode() + "]");
                                                                                    failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);

                                                                                    resultMap.put("code", "422");
                                                                                    resultMap.put("result", "fail");
                                                                                    resultMap.put("message", "[사은품] " + gf.getGiftGoodsName() + " 매진되었습니다.");
                                                                                    return resultMap;
                                                                                }
                                                                            } else {
                                                                                logger.error("{}", "[사은품] " + gf.getGiftGoodsName() + "의 단품이 없습니다.[" + gf.getGiftGoodsCode()+ "]");
                                                                                Map<String, Object> content = new HashMap<String, Object>();
                                                                                content.put("content", "[사은품] " + gf.getGiftGoodsName() + "의 단품이 없습니다.[" + gf.getGiftGoodsCode()+ "]");
                                                                                failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);

                                                                                resultMap.put("code", "422");
                                                                                resultMap.put("result", "fail");
                                                                                resultMap.put("message", "[사은품] " + gf.getGiftGoodsName() + "의 단품이 없습니다.");
                                                                                return resultMap;
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }

                                                        } else {
                                                            Map<String, Object> content = new HashMap<String, Object>();
                                                            content.put("content", "[사은품] " + product.getMobileGoodsName() + " 사은품을 선택해 주세요.[" + prdId + "]");
                                                            failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);

                                                            resultMap.put("code", "422");
                                                            resultMap.put("result", "fail");
                                                            resultMap.put("message", product.getMobileGoodsName() + "의 사은품을 선택해 주세요. 1-5");
                                                            return resultMap;
                                                        }
                                                    } else {
                                                        if (0 < requestProduct.getGiftListCount()) {
                                                            logger.error("{}", product.getMobileGoodsName() + " 사은품이 없습니다.[" + prdId + "]");
                                                            Map<String, Object> content = new HashMap<String, Object>();
                                                            content.put("content", product.getMobileGoodsName() + " 사은품이 없습니다.[" + prdId + "]");
                                                            failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);

                                                            resultMap.put("code", "422");
                                                            resultMap.put("result", "fail");
                                                            resultMap.put("message", product.getMobileGoodsName() + " 사은품이 없습니다.[" + prdId + "]");
                                                            return resultMap;
                                                        }
                                                    }

                                                    goodsPromoList.remove(i);
                                                    i--;
                                                } else if("30".equals(po.getDoType())) {
                                                    goodsPromo30 = po;
                                                    logger.debug("=================================================================프로모션 금액이 판매가보다 큰 경우 테스트11111");
                                                    goodsPromoList.remove(i);
                                                    i--;
                                                    logger.debug("=================================================================프로모션 금액이 판매가보다 큰 경우 테스트111111");
                                                }
                                            }
                                        }

                                        if (null != goodsPromo10 && 0 < goodsPromo10.size()) {
                                            orderProduct.setGoodsPromo10(goodsPromo10);
                                            logger.info("goodsPromo10 >> {}",ConvertUtil.objectToJson(goodsPromo10));
                                        }

                                        if (null != goodsPromo30 && !CommonUtil.nvl(goodsPromo30.getPromoNo()).contentEquals("")) {
                                            orderProduct.setGoodsPromo30(goodsPromo30);
                                        }

                                        if (null != goodsPromoList && 0 < goodsPromoList.size()) {
                                            orderProduct.setGoodsPromoList(goodsPromoList);
                                        }

                                        // 당사부담할인(2차할인) - 11번가는 1차+2차할인이 같이 내려와 예외처리
                                        // 제휴사마다 정책이 틀리기 때문에 예외 사항이 있으면 추가해야 할듯
                                        orderProduct.setShopBrnExAmt(requestProduct.getShopBrnExAmt());
                                        orderProduct.setTotalShopBrnExAmt(requestProduct.getShopBrnExAmt());

                                        if(CodeConstants.CODE_11ST_MEDIACODE.equals(mediaCode)) { // 11번가
                                            if (null != goodsPromo30 && !CommonUtil.nvl(goodsPromo30.getPromoNo()).contentEquals("")) {
                                                double shopBrnExAmt = requestProduct.getShopBrnExAmt() - ((goodsPromo30.getOwnProcCost() + goodsPromo30.getEntpProcCost())*requestProduct.getOrderQty());

                                                logger.info("ShopBrnExAmt : "+requestProduct.getShopBrnExAmt());
                                                logger.info("OwnProcCost : "+goodsPromo30.getOwnProcCost());
                                                logger.info("EntpProcCost : "+goodsPromo30.getEntpProcCost());
                                                logger.info("계산된 shopBrnExAmt : "+shopBrnExAmt);

                                                if(shopBrnExAmt > 0) {
                                                    orderProduct.setShopBrnExAmt(shopBrnExAmt);
                                                    orderProduct.setTotalShopBrnExAmt(shopBrnExAmt);
                                                } else {
                                                    orderProduct.setShopBrnExAmt(0);
                                                    orderProduct.setTotalShopBrnExAmt(0);
                                                }
                                            }
                                        }

                                        orderProductList.add(orderProduct);
                                    } else {
                                        Map<String, Object> content = new HashMap<String, Object>();
                                        content.put("content", productDetail.getGoodsdtInfo() + " 단품은 판매종료 되었습니다.");
                                        failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);

                                        resultMap.put("code", "422");
                                        resultMap.put("result", "fail");
                                        resultMap.put("message", productDetail.getGoodsdtInfo() + " 단품은 판매종료 되었습니다.");
                                        return resultMap;
                                    }
                                } else {
                                    Map<String, Object> content = new HashMap<>();

                                    resultMap.put("code", "422");
                                    resultMap.put("result", "fail");
                                    if("없음".equals(productDetail.getGoodsdtInfo())) {
                                        resultMap.put("message", "[" + product.getMobileGoodsName() + "]의 구매가능한 수량이 없습니다.");
                                        content = new HashMap<>();
                                        content.put("content", "[" + product.getMobileGoodsName() + "]의 구매가능한 수량이 없습니다.");
                                        failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);
                                    } else {
                                        resultMap.put("message", "[" + product.getMobileGoodsName() + "-" + productDetail.getGoodsdtInfo() + "]의 구매가능한 수량이 없습니다.");
                                        content = new HashMap<>();
                                        content.put("content", "[" + product.getMobileGoodsName() + "-" + productDetail.getGoodsdtInfo() + "]의 구매가능한 수량이 없습니다.");
                                        failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);
                                    }
                                    return resultMap;
                                }
                            } else {
                                logger.error("{}", product.getMobileGoodsName() + "의 단품 판매가능한 수량이 없습니다.[" + prdId + ", " + requestProduct.getUnitProductId() + "]");
                                Map<String, Object> content = new HashMap<>();

                                resultMap.put("code", "422");
                                resultMap.put("result", "fail");
                                if("없음".equals(productDetail.getGoodsdtInfo())) {
                                    resultMap.put("message", "[" + product.getMobileGoodsName() + "]의 구매가능한 수량이 없습니다.");
                                    content = new HashMap<>();
                                    content.put("content", product.getMobileGoodsName() + "의 단품 판매가능한 수량이 없습니다.[" + prdId + ", " + requestProduct.getUnitProductId() + "]");
                                    failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);
                                } else {
                                    resultMap.put("message", "[" + product.getMobileGoodsName() + "-" + productDetail.getGoodsdtInfo() + "]의 구매가능한 수량이 없습니다.");
                                    content = new HashMap<>();
                                    content.put("content", "[" + product.getMobileGoodsName() + "-" + productDetail.getGoodsdtInfo() + "]의 구매가능한 수량이 없습니다.");
                                    failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);
                                }
                                return resultMap;
                            }
                        } else {
                            Map<String, Object> content = new HashMap<String, Object>();
                            content.put("content", product.getMobileGoodsName() + "의 단품정보가 없습니다.[" + prdId + ", " + requestProduct.getUnitProductId() + "]");
                            failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);

                            resultMap.put("code", "422");
                            resultMap.put("result", "fail");
                            resultMap.put("message", product.getMobileGoodsName() + "의 단품정보가 없습니다.");
                            return resultMap;
                        }
                    } else {
                        logger.error("{}", "현재 매체에서 판매가 불가능한 상품입니다.[" + orderMedia + ", " + prdId + "]");
                        Map<String, Object> content = new HashMap<String, Object>();
                        content.put("content", "현재 매체에서 판매가 불가능한 상품입니다.[" + orderMedia + ", " + prdId + "]");
                        failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);

                        resultMap.put("code", "422");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "현재 매체에서 판매가 불가능한 상품입니다.[" + orderMedia + ", " + prdId + "]");
                        return resultMap;
                    }
                } else {
                    logger.error("{}", "판매중인 상품이 아닙니다.[" + prdId + "]");
                    Map<String, Object> content = new HashMap<String, Object>();
                    content.put("content", "판매중인 상품이 아닙니다.[" + prdId + "]");
                    failCsInsert(content, "", custNo, alliance, allianceOrderId, productName, price, orderRequest, request);

                    resultMap.put("code", "422");
                    resultMap.put("result", "fail");
                    resultMap.put("message", "판매중단된 상품입니다.");
                    return resultMap;
                }
            }

            purchase.setMember(member);
            purchase.setOrderList(orderProductList);

            this.orderGoodsDcAmt(purchase, inputRequest.getNonMemberYn());

            this.setOrderGoodsDcAmt(purchase, inputRequest);

            String custAreaGb = inputRequest.getInputCustAreaGb();
            if (CommonUtil.nvl(custAreaGb).contentEquals("")) {
                custAreaGb = "10";
            }

            String addr2 = orderRequest.getAddr2();

            // 도서산간 배송 가능 여부 체크
            if(!"10".equals(custAreaGb)){
                for(AlliancePayOrderGoodsInfoRVO orList:purchase.getOrderList()) {
                    ProductMasterRVO productRvo = goodsMapper.selectDlvArTpCd(orList.getGoods().getGoodsCode());

                    if("20".equals(custAreaGb) && "Y".equals(productRvo.getIsmnArDlvImpssYn())) {
                        Map<String, Object> content = new HashMap<String, Object>();
                        content.put("content", orList.getGoods().getGoodsCode()+"는 도서산간 배송 불가 상품입니다.");
                        failCsInsert(content, "", custNo, alliance, allianceOrderId, "", 0, orderRequest, request);

                        resultMap.put("code", "422");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "도서산간 배송 불가 상품이 존재합니다.");
                        return resultMap;
                    }

                    if("30".equals(custAreaGb) && "Y".equals(productRvo.getJejuArDlvImpssYn())) {
                        Map<String, Object> content = new HashMap<String, Object>();
                        content.put("content", orList.getGoods().getGoodsCode()+"는 제주 배송 불가 상품입니다.");
                        failCsInsert(content, "", custNo, alliance, allianceOrderId, "", 0, orderRequest, request);

                        resultMap.put("code", "422");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "제주 배송 불가 상품이 존재합니다.");
                        return resultMap;
                    }
                }
            }

            /* 10 : 일반 지역
             * 20 : 도서산간
             * 30 : 제주
             * 도서산산/제주 배송비와 일반 배송비 비교후 추가 금액 있는 경우 주문 취소
             */
            if("10".equals(custAreaGb)
                    || alliance.equals("11ST")
                    || alliance.equals("WMP")
                    || alliance.equals("QUEENIT_API")
                    || alliance.equals("SSG")
                    || alliance.equals("NAVER_DIR")
                    || alliance.equals("BENEPIA")
                    || alliance.equals("TOSS")
            ) {
                // 총 배송비
                purchase.setTotalShipCost(this.orderTotalShipCost(purchase, custAreaGb, addr2));
            } else if("30".equals(custAreaGb) && alliance.equals("LOTTEON")) {
                // 제주 총 배송비
                purchase.setTotalShipCost(this.orderTotalShipCost(purchase, custAreaGb, addr2));
            } else {
                AlliancePayPurchaseVO tmpPurchase = new AlliancePayPurchaseVO();
                purchase.setTotalShipCost(orderTotalShipCost(purchase, custAreaGb, addr2)); // 총 배송비
                tmpPurchase.setTotalShipCost(orderTotalShipCost(purchase, "10", addr2));    // 비교용 배송비

                // 총 배송비와 비교용 배송비가 다를 경우 주문 불가
                if(purchase.getTotalShipCost() != tmpPurchase.getTotalShipCost()) {
                    Map<String, Object> content = new HashMap<String, Object>();
                    content.put("content", "복수배송비가 책정되어있어 주문이 불가합니다.[기본배송비 : " + purchase.getTotalShipCost() + " - 복수배송비 : " + tmpPurchase.getTotalShipCost() + "]");
                    failCsInsert(content, "", custNo, alliance, allianceOrderId, "", 0, orderRequest, request);

                    resultMap.put("code", "422");
                    resultMap.put("result", "fail");
                    resultMap.put("message", "복수배송비가 책정되어있어 주문이 불가합니다.");
                    return resultMap;
                }
            }

            // (판매가+배송비) - 프로모션 - 2차할인 정보 비교 후 유효성 체크
            double orderPrice = purchase.getSalePrice() + purchase.getTotalShipCost() - purchase.getPromo3090TotalPrice() - purchase.getPromo70TotalPrice() - purchase.getTotalShopBrnExAmt();
            logger.info("salePrice > "+purchase.getSalePrice() + ", TotalShipCost > "+purchase.getTotalShipCost()+", Promo3090TotalPrice >"+purchase.getPromo3090TotalPrice()+", Promo70TotalPrice > "+purchase.getPromo70TotalPrice()+", totalShopBrnExAmt(2차할인 총가격) > "+purchase.getTotalShopBrnExAmt());
            if(orderPrice <= 0){
                resultMap.put("code", "422");
                resultMap.put("result", "fail");
                resultMap.put("message", "주문금액이 0보다 작습니다.");
                return resultMap;
            }

            purchase.setOrderPrice(orderPrice);

            double useableOpoint = 0;
            purchase.setUseableOpoint(useableOpoint);

            String orderNo = allianceOrderMapper.selectPayOrderNo();
            purchase.setOrderNo(orderNo);

            logger.info("=============== 주문 정보 셋팅 ===========================");
            this.orderSetting(purchase);
            logger.info("=============== 주문 수량 잡기 ===========================");
            this.calStockCheck(purchase);

            try {
                String orderDate = StringUtil.getLocalDateTime("yyyyMMddHHmmss");
                purchase.setOrderDate(new Timestamp(StringUtil.toDate(orderDate, "yyyyMMddHHmmss").getTime()));
            } catch (Exception e) {
                logger.error("{}", "주문시간 변경에 실패 하였습니다.");
                Map<String, Object> content = new HashMap<String, Object>();
                content.put("content", "주문시간 변경에 실패 하였습니다.");
                failCsInsert(content, orderNo, custNo, alliance, allianceOrderId, "", 0, orderRequest, request);

                resultMap.put("code", "500");
                resultMap.put("result", "fail");
                resultMap.put("message", "주문시간 변경에 실패 하였습니다.");
                return resultMap;
            }

            // 성공 시 purchase와 inputRequest를 resultMap에 담아서 리턴
            resultMap.put("code", "200");
            resultMap.put("result", "success");
            resultMap.put("message", "주문 검증이 완료되었습니다.");
            resultMap.put("purchase", purchase);
            resultMap.put("inputRequest", inputRequest);

        } else {
            Map<String, Object> content = new HashMap<>();
            content.put("content", "Error : 회원정보가 없습니다.");
            failCsInsert(content, "", custNo, alliance, allianceOrderId, "", 0, orderRequest, request);

            resultMap.put("result", "fail");
            resultMap.put("code", "404");
            resultMap.put("message", "회원정보가 없습니다.");

            return resultMap;
        }

        return resultMap;
    }

    public Map<String, Object> transformOrderData(
            AlliancePayPurchaseRequestRVO input,
            AlliancePayPurchaseVO order,
            AllianceOrderCreateSVO orderRequest,
            HttpServletRequest request) {

        String mediaType = orderRequest.getMediaCode();
        String payMethod = orderRequest.getPayMethod();
        String alliance = orderRequest.getAlliance();
        String allianceOrderId = orderRequest.getAllianceOrderId();

        Map<String, Object> resultMap = new HashMap<>();

        Timestamp orderDate = order.getOrderDate();
        AlliancePayMemberRVO member = order.getMember();
        String orderNo = order.getOrderNo();

        // 배송 메시지 세팅
        input.setShipMsg(orderRequest.getDeliveryMessage());

        PayOrderReceiptsVO receipts = null;
        boolean isPresent = false;

        List<PayOrderReceiptsVO> orderReceiptsList = new ArrayList<>();
        String insertId = mediaType;
        String modifyId = mediaType;

        String pgType = CodeConstants.CODE_ALLIANCE_PG;

        // 결제 금액이 있을 경우 주문정보 입력용 데이터 생성
        if(0 < order.getOrderPrice()) {
            if("CARD".equals(payMethod)) {
                receipts = settingCardOrderReceipts(input, order, member, orderNo, orderDate, insertId, pgType);
                orderReceiptsList.add(receipts);
            } else if("VBANK".equals(payMethod)){
                input.setPayMethod("4");
                receipts = settingVBankOrderReceipts(input, order, member, orderNo, orderDate, insertId, pgType);
                orderReceiptsList.add(receipts);
            } else if("HP".equals(payMethod)) {
                receipts = settingHppOrderReceipts(order, orderNo, orderDate, insertId, pgType);
                orderReceiptsList.add(receipts);
            } else {
                receipts = settingDirectBankOrderReceipts(input, order, member, orderNo, orderDate, insertId, pgType);
                orderReceiptsList.add(receipts);
            }
        } else {
            resultMap.put("code" ,"422");
            resultMap.put("result", "fail");
            resultMap.put("message", "주문 연계정보 저장 과정에서 오류가 발생되었습니다.");
            return resultMap;
        }

        PayReceiverVO receiver = null;
        List<PayReceiverVO> receiverList = this.settingReceiver(input, member, insertId);

        for(PayReceiverVO rc : receiverList) {
            if("INSERT".equals(rc.getActionType())) {
                receiver = rc;
                break;
            }
        }

        // 주문 마스터 정보 셋팅
        PayOrdermVO orderm = this.settingOrderm(input, member, orderNo, order, "", insertId);
        orderm.setIpAddr("");

        // 주문상품 기본및 상세 정보 셋팅(settingOrderGoods:사은품)
        this.settingOrderdt(member, input, order, isPresent, insertId);
        this.settingOrderGoods(input, order, orderDate);

        // 주문 상품정보
        List<PayOrderGoodsVO> orderGoodsList = order.getOrderSetting().getOgvList();

        // 주문 상품 상세 정보
        List<PayOrderdtVO> orderdtList = order.getOrderSetting().getOdvList();

        // 주문에 적용된 프로모션 정보
        Map<String, Object> promoMap = this.settingOrderPromo(orderGoodsList, order.getOrderList());

        List<PayOrderPromoVO> orderPromoList = (List<PayOrderPromoVO>) promoMap.get("orderPromoList");

        // 제휴사의 경우 일시불 할인은 적용하지 않으므로 빼준다. 후불,무통장만 있음
        if(null != orderPromoList) {
            for(int i=0; i < orderPromoList.size(); i++) {
                if("70".equals(orderPromoList.get(i).getDoType())) {
                    orderPromoList.remove(i);
                    i--;
                }
            }
        }

        List<PayOrderPromoVO> burdenPromoList = (List<PayOrderPromoVO>) promoMap.get("burdenPromoList");

        PayCustSystemVO custSystem = this.settingCustSystem(member, orderDate);

        List<PayOrderShipCostVO> orderShipCostList = this.settingOrderShipCost(order.getOrderShipCostList(), orderNo, receiver, insertId);

        // saveOrder에 필요한 모든 데이터를 resultMap에 담아서 리턴
        resultMap.put("code", "200");
        resultMap.put("result", "success");
        resultMap.put("message", "주문 데이터 변환이 완료되었습니다.");
        resultMap.put("orderReceiptsList", orderReceiptsList);
        resultMap.put("receiverList", receiverList);
        resultMap.put("orderm", orderm);
        resultMap.put("orderGoodsList", orderGoodsList);
        resultMap.put("orderdtList", orderdtList);
        resultMap.put("orderPromoList", orderPromoList);
        resultMap.put("burdenPromoList", burdenPromoList);
        resultMap.put("custSystem", custSystem);
        resultMap.put("orderShipCostList", orderShipCostList);
        resultMap.put("insertId", insertId);
        resultMap.put("orderDate", orderDate);
        resultMap.put("orderNo", orderNo);

        return resultMap;
    }

    Map<String, Object> saveOrder(
            List<PayOrderReceiptsVO> orderReceiptsList,
            List<PayReceiverVO> receiverList,
            PayOrdermVO orderm,
            List<PayOrderGoodsVO> orderGoodsList,
            List<PayOrderdtVO> orderdtList,
            List<PayOrderPromoVO> orderPromoList,
            List<PayOrderPromoVO> burdenPromoList,
            PayCustSystemVO custSystem,
            List<PayOrderShipCostVO> orderShipCostList,
            String insertId,
            String custNo,
            Timestamp orderDate,
            String orderNo,
            AlliancePayPurchaseRequestRVO input) {

        logger.info("==================== insertOrder START =====================");
        Map<String, Object> resultMap = new HashMap<String, Object>();

        try {
            int executeCount = 0;

            // 고객 구매일 업데이트
            if (null != custSystem) {
                logger.debug("{}", "======== ORD_CST_ORD_PRST_S UPDATE START ==========");
                custSystem.setModifyId(insertId);
                executeCount = allianceMemberMapper.updatePayFirstOrderDate(custNo, orderDate, orderm.getOrderMedia(), insertId);
                if(1 > executeCount) {
                    logger.error("{}", "사용자 구매일 저장 오류");
                    resultMap.put("code", "500");
                    resultMap.put("result", "fail");
                    resultMap.put("message", "사용자 구매일 저장 오류");
                    return resultMap;
                }
                logger.debug("{}", "======== ORD_CST_ORD_PRST_S UPDATE END   ==========");
            }

            // 배송지 저장
            if (null != receiverList && 0 < receiverList.size()) {
                logger.debug("{}", "======== ORD_CST_DLV_ADDR_D INSERT START ==========");
                for (PayReceiverVO receiver : receiverList) {
                    receiver.setInsertId(insertId);
                    receiver.setModifyId(insertId);

                    logger.debug("receiver insert : {}", ConvertUtil.objectToJson(receiver));

                    if("defaultAddr".equals(receiver.getDefaultGu()) || "Y".equals(receiver.getDefaultYn())) {
                        List<Map<String, Object>> chkDefaultReceiverCntList = new ArrayList<Map<String, Object>>();

                        try {
                            Map<String, Object> defaultReceiverSelectMap = new HashMap<String, Object>();
                            defaultReceiverSelectMap.put("custNo", receiver.getCustNo());

                            chkDefaultReceiverCntList = allianceMemberMapper.getDefaultReceiverCntList(defaultReceiverSelectMap);

                            if(0 < chkDefaultReceiverCntList.size()) {
                                for(int i=0; i < chkDefaultReceiverCntList.size(); i++) {
                                    try {
                                        Map<String, Object> receiverUpdateMap = new HashMap<String, Object>();
                                        receiverUpdateMap.put("receiverSeq", chkDefaultReceiverCntList.get(i).get("receiverSeq"));
                                        receiverUpdateMap.put("custNo", receiver.getCustNo());

                                        allianceMemberMapper.updateDefaultReceiverStatus(receiverUpdateMap);
                                    } catch(Exception e) {
                                        logger.error("{}", "기존 배송지를 기타 배송지로 변경하는 과정에서 오류가 발생되었습니다.");
                                        resultMap.put("code", "500");
                                        resultMap.put("result", "fail");
                                        resultMap.put("message", "배송지 정보 변경 오류");
                                        return resultMap;
                                    }
                                }
                            }
                        } catch(Exception e) {
                            logger.error("{}", "기본 배송지 유무 확인 오류");
                            resultMap.put("code", "500");
                            resultMap.put("result", "fail");
                            resultMap.put("message", "기본 배송지 유무 확인 오류");
                            return resultMap;
                        }
                    }

                    executeCount = allianceMemberMapper.insertPayReceiver(receiver);
                    if(1 > executeCount) {
                        logger.error("{}", "배송지 정보 저장 오류");
                        resultMap.put("code", "500");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "배송지 정보 저장 오류");
                        return resultMap;
                    }
                }
                logger.debug("{}", "======== ORD_CST_DLV_ADDR_D INSERT END   ==========");
            }

            // 주문 마스터 정보 저장
            if (null != orderm) {
                logger.debug("{}", "======== ORD_ORD_BSC_M INSERT START ==========");
                orderm.setOrderNo(orderNo);
                orderm.setCustNo(custNo);
                orderm.setOrderDate(orderDate);
                orderm.setInsertId(insertId);
                String firstOrderDate = allianceMemberMapper.selectPayFirstOrderDate(custNo);

                executeCount = allianceOrderMapper.insertPayOrderm(orderm);
                if(1 > executeCount) {
                    logger.error("{}", "주문 마스터 저장 오류");
                    resultMap.put("code", "500");
                    resultMap.put("result", "fail");
                    resultMap.put("message", "주문 마스터 정보 저장 오류");
                    return resultMap;
                }
                logger.debug("{}", "======== ORD_ORD_BSC_M INSERT END   ==========");

                if("".equals(firstOrderDate) || firstOrderDate== null){
                    Map<String,Object> param = new HashMap<String,Object>();
                    param.put("cust_no", custNo);
                    param.put("first_order_date",orderDate);
                    param.put("first_msale_gb","02");
                    param.put("modify_id",insertId);
                    allianceOrderMapper.updateFirstOrderDate(param);
                }

                // 최종 주문일 저장
                Map<String, Object> updateMap = new HashMap<String, Object>();
                updateMap.put("custNo", custNo);
                updateMap.put("last_order_date", orderDate);
                updateMap.put("modify_id", insertId);

                allianceOrderMapper.updateLastOrderDate(updateMap);

            }

            // 주문 상품 기본정보 저장
            if (null != orderGoodsList && 0 < orderGoodsList.size()) {
                logger.debug("{}", "======== ORD_ORD_PRD_D INSERT START ==========");
                for (PayOrderGoodsVO og : orderGoodsList) {
                    og.setOrderNo(orderNo);
                    og.setCustNo(custNo);
                    og.setOrderDate(orderDate);
                    og.setInsertId(insertId);

                    if(null != og.getGoodsCode() && !"".equals(og.getGoodsCode())) {
                        String dlvfSeq = allianceOrderMapper.getDlvfSeq(og.getGoodsCode());
                        if(null != dlvfSeq && !"".equals(dlvfSeq)) {
                            og.setDlvfSeq(dlvfSeq);
                        }
                    }

                    executeCount = allianceOrderMapper.insertPayOrderGoods(og);
                    if(1 > executeCount) {
                        logger.error("{}", "주문 기본 저장 오류");
                        resultMap.put("code", "500");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "주문 기본 상품정보 정보 저장 오류");
                        return resultMap;
                    }
                }
                logger.debug("{}", "======== ORD_ORD_PRD_D INSERT END   ==========");
            }

            // 주문 상품 상세정보 저장
            List<PayOrderStockVO> stockUList = new ArrayList<PayOrderStockVO>();
            if (null != orderdtList && 0 < orderdtList.size()) {
                logger.debug("{}", "======== ORD_ORD_BSC_D INSERT START ==========");

                PayOrderStockVO stockU = null;
                for (PayOrderdtVO dt : orderdtList) {
                    //배송예정일,출고예정일
                    OrderProductSVO orderProductSVO = allianceOrderMapper.getStkoDlv(dt.getGoodsCode());
                    try {
                        DateFormat formatter;
                        formatter = new SimpleDateFormat("yyyy-MM-dd");
                        Date date = formatter.parse(this.setStkoDlvArrDate(orderProductSVO, true));
                        Timestamp timeStampDate = new Timestamp(date.getTime());
                        dt.setDelyHopeDate(timeStampDate);//배송예정일

                        date = formatter.parse(this.setStkoDlvArrDate(orderProductSVO, false));
                        timeStampDate = new Timestamp(date.getTime());
                        dt.setStkoArrDate(timeStampDate);//출고예정일

                    } catch(Exception e) {
                        e.toString();
                    }

                    if(null != input) {
                        if("Y".equals(input.getChooseDelyDateYn()) && null != input.getChooseDelyDate()) {
                            dt.setDelyHopeYn("Y");
                            try {
                                DateFormat formatter;
                                formatter = new SimpleDateFormat("yyyy-MM-dd");
                                Date date = formatter.parse(input.getChooseDelyDate());
                                Timestamp timeStampDate = new Timestamp(date.getTime());

                                dt.setDelyHopeDate(timeStampDate);
                            } catch(Exception e) {
                                e.toString();
                            }
                        }
                    }
                    dt.setOrderNo(orderNo);
                    dt.setCustNo(custNo);
                    dt.setOrderDate(orderDate);
                    dt.setLastProcId(insertId);

                    // MD 사용자 아이디 저장을 위한 조회 처리 추가
                    if(StringUtils.isNotEmpty(dt.getGoodsCode())) {
                        String mdUsrId = "";
                        Map<String, Object> paramMap = new HashMap<String, Object>();
                        paramMap.put("prdId", dt.getGoodsCode());

                        mdUsrId = allianceOrderMapper.selectMdUsrId(paramMap);

                        if(null != mdUsrId && !"".equals(mdUsrId)) {
                            dt.setMdUsrId(mdUsrId);
                        }
                    }

                    // ORD_ORD_BSC_D 테이블 INSERT
                    executeCount = allianceOrderMapper.insertPayOrderdt(dt);

                    if(1 > executeCount) {
                        logger.error("{}", "주문상세 저장 오류");
                        resultMap.put("code", "500");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "주문 상세정보 저장 오류");
                        return resultMap;
                    }

                    stockU = new PayOrderStockVO();
                    stockU.setGoodsCode(dt.getGoodsCode());
                    stockU.setGoodsdtCode(dt.getGoodsdtCode());
                    stockU.setDoFlag(dt.getDoFlag());
                    stockU.setOrderQty(dt.getOrderQty());
                    stockU.setWhCode(dt.getWhCode());
                    stockU.setModifyId(insertId);
                    stockU.setOrderNo(orderNo);
                    stockU.setOrderGSeq(dt.getOrderGSeq());
                    stockU.setInsertDate(orderDate);
                    stockU.setOrdQtyTpCd(dt.getOrdQtyTpCd());
                    stockU.setGoodsSelectNo(dt.getGoodsSelectNo());
                    stockUList.add(stockU);
                }
                logger.debug("{}", "======== ORD_ORD_BSC_D INSERT END   ==========");
            }

            // 결제 수단 정보
            if (null != orderReceiptsList && 0 < orderReceiptsList.size()) {
                logger.debug("{}", "======== ORD_ORD_PAY_D INSERT START ==========");
                for (PayOrderReceiptsVO ors : orderReceiptsList) {
                    if(CommonUtil.nvl(ors.getReceiptNo()).contentEquals("")) {
                        String receiptsNo = allianceOrderMapper.selectPayReceiptsNo();
                        ors.setReceiptNo(receiptsNo);
                    }
                    ors.setOrderNo(orderNo);
                    ors.setCustNo(custNo);
                    ors.setProcDate(orderDate);
                    ors.setProcId(insertId);

                    if (null == ors.getOkDate() && 10 < Integer.parseInt(ors.getDoFlag())) {
                        ors.setOkDate(orderDate);
                        if (!"03".equals(ors.getSettleGb())) {
                            ors.setReceiptDate(orderDate);
                        }
                    }

                    if (null == ors.getOkDate() && 10 == Integer.parseInt(ors.getDoFlag())) {
                        ors.setOkDate(orderDate);
                        if (!"03".equals(ors.getSettleGb())) {
                            ors.setReceiptDate(orderDate);
                        }
                    }

                    // ORD_ORD_PAY_D insert
                    executeCount = allianceOrderMapper.insertPayOrderreceipts(ors);
                    if(1 > executeCount) {
                        logger.error("{}", "결제수단 저장 오류");
                        resultMap.put("code", "500");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "결제수단 저장 오류");
                        return resultMap;
                    }
                }
                logger.debug("{}", "======== ORD_ORD_PAY_D INSERT END   ==========");
            }

            logger.debug("{}", "======== ORD_ORD_STOCK_D INSERT START ==========");
            PayCounselVO counsel = new PayCounselVO();
            counsel.setOrderNo(orderm.getOrderNo());
            allianceOrderMapper.deletePayCounselByOrderNo(counsel);
            for(PayOrderStockVO stock : stockUList){
                executeCount = allianceOrderMapper.insertOrdStockDetail(stock);
                if (1 > executeCount){
                    logger.error("{}", "ORD_ORD_STOCK_D Insert Error");
                    resultMap.put("code", "500");
                    resultMap.put("result", "fail");
                    resultMap.put("message", "주문수량 저장 오류");
                    return resultMap;
                }
            }
            logger.debug("{}", "======== ORD_ORD_STOCK_D INSERT END   ==========");

            // 프로모션 정보 저장 (ORD_ORD_DSN_D)
            if (null != orderPromoList && 0 < orderPromoList.size()) {
                logger.debug("{}", "======== ORD_ORD_DSN_D INSERT START ==========");
                for (PayOrderPromoVO promo : orderPromoList) {
                    promo.setSeq(allianceOrderMapper.selectPayOrderPromoSeq());
                    promo.setInsertDate(orderDate);
                    promo.setInsertId(insertId);

                    // ORD_ORD_DSN_D insert
                    executeCount = allianceOrderMapper.insertPayOrderPromo(promo);

                    if(1 > executeCount) {
                        logger.error("{}", "프로모션 저장 오류");
                        resultMap.put("code", "500");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "프로모션 정보 저장 오류");
                        return resultMap;
                    }

                    // 사은품/추가구성품 일경우 당사부담금/협력사부담금 업데이트
                    if ("10".equals(promo.getDoType()) || "90".equals(promo.getDoType())) {
                        orderPayMapper.updateDiscountGift(orderNo);
                    }
                }
                logger.debug("{}", "======== ORD_ORD_DSN_D INSERT END   ==========");
            }

            // 당사 부담 할인(2차 할인) 정보 저장
            if (null != burdenPromoList && 0 < burdenPromoList.size()) {
                logger.debug("{}", "======== ORD_ORD_DSN_D 2차할인 INSERT START ==========");
                for (PayOrderPromoVO promo : burdenPromoList) {
                    promo.setSeq(allianceOrderMapper.selectPayOrderPromoSeq());
                    promo.setInsertDate(orderDate);
                    promo.setInsertId(insertId);

                    // ORD_ORD_DSN_D insert
                    executeCount = allianceOrderMapper.insertShopBrnPromo(promo);

                    if(1 > executeCount) {
                        logger.error("{}", "당사 부담 2차 할인 프로모션 저장 오류");
                        resultMap.put("code", "500");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "당사 부담 2차 할인 프로모션 정보 저장 오류");
                        return resultMap;
                    }
                }
                logger.debug("{}", "======== ORD_ORD_DSN_D 2차할인 INSERT END   ==========");
            }

            // 배송비 저장 (ORD_ORD_DLVF_D)
            logger.debug("배송비 : {}", ConvertUtil.objectToJson(orderShipCostList));
            if (null != orderShipCostList && 0 < orderShipCostList.size()) {
                logger.debug("{}", "======== ORD_ORD_DLVF_D INSERT START ==========");
                for (PayOrderShipCostVO orderShipcost : orderShipCostList) {
                    orderShipcost.setSeq(allianceOrderMapper.selectPayOrderShipSeq(orderNo));
                    orderShipcost.setCustNo(custNo);
                    if(orderShipcost.getShpfeeCost() > 0) {//배송비 0인 데이터는 생성하면 안됨
                        executeCount = allianceOrderMapper.insertPayOrderShipCost(orderShipcost);
                        if(1 > executeCount) {
                            logger.error("{}", "배송비정보 저장 오류");
                            resultMap.put("code", "500");
                            resultMap.put("result", "fail");
                            resultMap.put("message", "배송비정보 저장 오류");
                            return resultMap;
                        }
                    }
                }
                logger.debug("{}", "======== ORD_ORD_DLVF_D INSERT END   ==========");
            }

        } catch(Exception up) {
            resultMap.put("code", "500");
            resultMap.put("result", "fail");
            resultMap.put("message", "주문정보 저장 과정에서 오류가 발생되었습니다.");
            return resultMap;
        }

        resultMap.put("code", "200");
        resultMap.put("result", "success");
        resultMap.put("message", "주문정보 저장에 성공하였습니다.");

        return resultMap;
    }

    int getCalGoodsSumOrderQty(AllianceOrderProductSVO product, List<AllianceOrderProductSVO> requestProductList) {
        int totalOrderQty = 0;

        for(AllianceOrderProductSVO requestProduct : requestProductList){
            if(product.getProductId().equals(requestProduct.getProductId())){
                totalOrderQty += requestProduct.getOrderQty();
            }
        }

        return totalOrderQty;
    }

    double orderTotalShipCost(AlliancePayPurchaseVO data, String custAreaGb, String addr2) throws RestException {
        if (null != data && null != data.getOrderList()
                && 0 < data.getOrderList().size()) {
            if (null != data.getMember() && !CommonUtil.nvl(data.getMember().getCustNo()).contentEquals("")) {
                List<AlliancePayOrderGoodsInfoRVO> lists = data.getOrderList();
                List<DeliveryFeeProductSVO> productSVOList = new ArrayList<DeliveryFeeProductSVO>();
                DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO();
                deliveryFeeSVO.setZipNo(data.getMember().getReceiverPost());
                deliveryFeeSVO.setDlvBscAddr(addr2);//상세주소가 제외된 주소

                for (AlliancePayOrderGoodsInfoRVO og : lists) {
                    DeliveryFeeProductSVO productSVO = new DeliveryFeeProductSVO();

                    double salePrice = 0;
                    salePrice = og.getGoods().getSalePrice() - og.getGoods().getPromoDcAmt();//ARS할인까지포함
                    BigDecimal ordAmt = new BigDecimal(String.valueOf(salePrice));

                    productSVO.setPrdId(og.getGoods().getGoodsCode());
                    productSVO.setOrdAmt(ordAmt.multiply(new BigDecimal(og.getOrderQty())));
                    productSVO.setOrdQty(og.getOrderQty());

                    productSVOList.add(productSVO);
                }
                deliveryFeeSVO.setProductSVOList(productSVOList);

                /*
                 * emc배송비 로직 같다 붙인거
                 */
                BigDecimal totalDeliveryFee = BigDecimal.valueOf(0);//전체 배송비
                List<PayOrderShipCostVO> orderShipCostList = new ArrayList<>();

                if (deliveryFeeSVO != null && deliveryFeeSVO.getProductSVOList() != null && deliveryFeeSVO.getProductSVOList().size() > 0) {
                    deliveryFeeSVO.setDlvArTpCd(StringUtils.defaultString(custAreaGb,"10")); //메소드 호출시 지역 구분 입력함(배송비 검증시 필요하기에 'custAreaGb'수정시 영향도 분석 필요)

                    List<DeliveryFeeRVO> deliveryFeeRVOS = deliveryFeeMapper.selectDeliveryFeeList(deliveryFeeSVO);//하나의 배송지의 배송비 가져 오기
                    PayOrderShipCostVO orderShipCost = null;

                    List<String> containsDlrIdList = new ArrayList<>();  //중복제거를 위한 string list
                    for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS){
                        if ((deliveryFeeRVO.getRowspan() < 2 || deliveryFeeRVO.getRowspan() == deliveryFeeRVO.getRowRn()) && deliveryFeeRVO.getSubSumDlvf().compareTo(BigDecimal.ZERO) > 0) {
                            logger.info("### 배송비 dlrId : " + deliveryFeeRVO.getDlrId());

                            // 개별배송비('C') 인경우 업체코드가 동일하면 row 합치기
                            orderShipCost = new PayOrderShipCostVO();
                            orderShipCost.setShpfeeCode("20");
                            orderShipCost.setDelyType(deliveryFeeRVO.getDlvPnpTpCd());
                            orderShipCost.setEntpCode(deliveryFeeRVO.getDlrId());

                            if ("C".equals(deliveryFeeRVO.getDlvfPlcyClsfCd())) {
                                if(!containsDlrIdList.contains(deliveryFeeRVO.getDlrId())) {
                                    containsDlrIdList.add(deliveryFeeRVO.getDlrId());

                                    orderShipCost.setShpfeeCost(deliveryFeeRVO.getTotalDlvf().doubleValue());
                                    orderShipCostList.add(orderShipCost);

                                    // 전체 배송비 더하기
                                    totalDeliveryFee = totalDeliveryFee.add(deliveryFeeRVO.getTotalDlvf());
                                }
                            } else {
                                orderShipCost.setShpfeeCost(deliveryFeeRVO.getSubSumDlvf().doubleValue());
                                orderShipCostList.add(orderShipCost);

                                // 전체 배송비 더하기
                                totalDeliveryFee = totalDeliveryFee.add(deliveryFeeRVO.getSubSumDlvf());
                            }

                        }
                    }
                }

                data.setOrderShipCostList(orderShipCostList);

                logger.info("### 배송비 totalDeliveryFee : " + totalDeliveryFee.doubleValue());

                return totalDeliveryFee.doubleValue();

            } else {
                throw new RestException("주문자 정보가 없습니다.");
            }
        } else {
            throw new RestException("주문내역이 없습니다.");
        }
    }

    void orderSetting(AlliancePayPurchaseVO data) throws RestException {
        if (null != data && null != data.getOrderList()
                && 0 < data.getOrderList().size()) {
            PayOrderSettingVO orderSetting = new PayOrderSettingVO();
            List<AlliancePayOrderGoodsInfoRVO> lists = data.getOrderList(); // 주문 상품 목록
            List<PayOrderGoodsVO> ogvList = new ArrayList<PayOrderGoodsVO>(); // 주문기본목록
            List<PayOrderdtVO> odvList = new ArrayList<PayOrderdtVO>(); // 주문 상세목록

            PayOrderGoodsVO ogv = null; // 주문 기본 정보
            PayOrderdtVO odv = null; // 주문 상세 정보
            String orderNo = data.getOrderNo(); // 주문 번호
            String custNo = data.getMember().getCustNo();
            String orderGSeq = "0";

            for (AlliancePayOrderGoodsInfoRVO og : lists) {
                String gfPrdtOrdSeq = "";
                orderGSeq = StringUtil.increaseLpad(orderGSeq, 3, "0");
                gfPrdtOrdSeq = orderGSeq;
                og.setOrderGSeq(orderGSeq);
                ogv = new PayOrderGoodsVO();
                ogv.setOrderNo(orderNo); // 주문번호
                ogv.setOrderGSeq(orderGSeq); // 주문 순번
                ogv.setCustNo(custNo); // 고객번호
                ogv.setOrderGb("10");
                ogv.setSetYn(og.getGoods().getSetYn());
                ogv.setGoodsCode(og.getGoods().getGoodsCode());
                ogv.setOrderQty(og.getOrderQty());
                ogv.setSalePrice(og.getGoods().getSalePrice());
                ogv.setNorestAllotMonths(og.getGoods().getNorestAllotMonths());
                ogv.setShipCostCode(og.getGoods().getShipCostCode());

                ogvList.add(ogv);

                String goodsSelectNo = allianceOrderMapper.selectGoodsSelectNo();
                odv = new PayOrderdtVO();
                odv.setOrderNo(orderNo);
                odv.setOrderGSeq(orderGSeq);
                odv.setOrderGb("10");
                odv.setDoFlag("10");
                odv.setGoodsGb("10");

                odv.setMediaGb(data.getMediaGb());
                odv.setMediaCode(data.getMediaCode());

                odv.setGoodsCode(og.getGoods().getGoodsCode());
                odv.setGoodsdtCode(og.getGoodsdtCode());
                odv.setGoodsdtInfo(og.getGoodsdtInfo());
                odv.setSalePrice(og.getGoods().getSalePrice());
                odv.setOrderQty(og.getOrderQty());
                odv.setSyslast(og.getOrderQty());

                odv.setMdCode(og.getGoods().getMdCode());
                odv.setWhCode(og.getGoods().getWhCode());
                odv.setSaleYn("Y");
                odv.setDelyType(og.getGoods().getDelyType());
                //2016.04.28 직배송 프로세스 변경
                //PRD_PRD_M 테이블의 DLV_MTD_TP_CD 값이 2 인 경우 DLV_CO_ID 사용 , 아닌경우 DEFAULT값("10") 저장
                if("2".equals(og.getGoods().getDirectShipYn())){
                    odv.setDelyGb(og.getGoods().getCompanyDelyGb());
                }else{
                    odv.setDelyGb("10");
                }

                odv.setCustDelyFlag("0");
                odv.setSingleDueGb("00");
                odv.setDirectYn(og.getGoods().getDirectShipYn());

                //odv.setSlipYn("Y");미사용
                odv.setStockChkPlace(og.getGoods().getStockChkPlace());

                odv.setBuyPrice(og.getGoods().getBuyPrice());
                odv.setBuyCost(og.getBuyCost());
                odv.setReservDelyYn(og.getGoods().getReservGoodsYn());

                odv.setBuyMed(og.getGoods().getBuyMed());

                odv.setReservGoodsYn(og.getGoods().getReservGoodsYn());
                odv.setReservGoodsDate(og.getGoods().getReservOutDate());

                odv.setPackYn("N");
                odv.setAnonyYn("N");
                odv.setHappyCardYn("N");
                odv.setReceiptYn("N");
                odv.setMobileGoodsName(og.getGoods().getMobileGoodsName());

                odv.setGmarketOrderNo(og.getGmarketOrderNo());    // torderdt 테이블에 입력할 gmarket 주문번호 세팅


                //E쿠폰 상품코드(엠하우스)
                odv.setPartnershipGoodsCode(og.getGoods().getPartnershipGoodsCode());

                //2016.07.26 실시간 가격변동
                odv.setSaleMedia(og.getGoods().getSaleMedia());
                odv.setGoodspriceseq(og.getGoods().getGoodspriceseq());
                odv.setOrderMedia(data.getOrderMedia());
                odv.setTvaOnlyYn(og.getGoods().getTvaOnlyYn());

                if(null == og.getGoodsPromo10()) {
                    odv.setGfInclYn("N");
                    odv.setGfYn("N");
                }else {
                    odv.setGfInclYn("Y");
                    odv.setGfYn("N");
                }

                odv.setShpTpCd(og.getShpTpCd());//SHOP구분코드
                odv.setOrdQtyTpCd(og.getOrdQtyTpCd());//주문수량코드

                odv.setPrsClsfCd(og.getGoods().getBuyDivCode());

                odv.setGoodsSelectNo(goodsSelectNo);//상품선택시퀀스

                odv.setSplyPlanId(og.getSplyPlanId());//공급계획ID
                odv.setSplyPlanDtlSeq(og.getSplyPlanDtlSeq());//공급계획상세일련번호

                odvList.add(odv);

                List<PayGiftGoodsVO> plists = og.getGoodsPromo10(); // 사은품 목록
                if (null != plists && 0 < plists.size()) {
                    for (PayGiftGoodsVO gg : plists) {
                        goodsSelectNo = allianceOrderMapper.selectGoodsSelectNo();
                        orderGSeq = StringUtil.increaseLpad(orderGSeq, 3, "0");
                        odv = new PayOrderdtVO();
                        odv.setOrderNo(orderNo);
                        odv.setOrderGSeq(orderGSeq);
                        odv.setOrderGb("10");
                        odv.setDoFlag("10");
                        odv.setGoodsGb("30");
                        odv.setMediaGb(data.getMediaGb());
                        odv.setMediaCode(data.getMediaCode());
                        odv.setGoodsCode(gg.getGiftGoodsCode());
                        odv.setGoodsdtCode(gg.getSelectGiftGoodsdtCode());
                        odv.setGoodsdtInfo(gg.getSelectGiftGoodsdtInfo());
                        odv.setOrderQty(og.getOrderQty());
                        odv.setSyslast(og.getOrderQty());
                        odv.setMdCode(gg.getMdCode());
                        odv.setWhCode(gg.getWhCode());
                        odv.setSaleYn("N");
                        odv.setDelyType(gg.getDelyType());

                        //2016.04.28 직배송 프로세스 변경
                        //PRD_PRD_M 테이블의 DLV_MTD_TP_CD 값이 2 인 경우 DLV_CO_ID 사용 , 아닌경우 DEFAULT값("10") 저장
                        if("2".equals(gg.getDirectShipYn())){
                            odv.setDelyGb(gg.getCompanyDelyGb());
                        }else{
                            odv.setDelyGb("10");
                        }

                        //odv.setCustDelyFlag("0");미사용
                        //odv.setSingleDueGb("00");미사용
                        //odv.setSaveamtGb("90");미사용
                        //odv.setSlipYn("Y");미사용
                        odv.setStockChkPlace(gg.getStockChkPlace());
                        odv.setDirectYn(gg.getDirectShipYn());
                        odv.setBuyPrice(gg.getBuyPrice());

                        odv.setVatRate(og.getGoods().getBuyVatRate());
                        odv.setBuyMed(gg.getBuyMed());
                        odv.setReservGoodsYn(gg.getReservGoodsYn());
                        odv.setReservGoodsDate(gg.getReservOutDate());

                        odv.setPackYn("N");
                        odv.setAnonyYn("N");
                        odv.setHappyCardYn("N");
                        odv.setReceiptYn("N");
                        odv.setMobileGoodsName(og.getGoods().getMobileGoodsName());

                        //2015.03.05 상품의 사은품 사후 배송건
                        if("Y".equals(gg.getMaingoodsDeliveryEndYn())){
                            odv.setGiftDeliveryTermDay(gg.getGiftDeliveryTermDay());
                            odv.setMaingoodsDeliveryEndYn(gg.getMaingoodsDeliveryEndYn());
                        }

                        //2016.07.26 실시간 가격변동
                        odv.setSaleMedia(gg.getSaleMedia());
                        odv.setGoodspriceseq(gg.getGoodspriceseq());
                        odv.setOrderMedia(data.getOrderMedia());

                        //2017.01.06 사은품 한정수량 체크
                        odv.setLimitYn(gg.getLimitYn());
                        odv.setLimitQty(gg.getLimitQty());
                        odv.setPromoNo(gg.getPromoNo());

                        odv.setGfInclYn("N");
                        odv.setGfYn("Y");
                        odv.setGfPrdtOrdId(orderNo);
                        odv.setGfPrdtOrdSeq(gfPrdtOrdSeq);

                        odv.setShpTpCd(og.getShpTpCd());//SHOP구분코드
                        odv.setOrdQtyTpCd(gg.getOrdQtyTpCd());//주문수량코드

                        odv.setGoodsSelectNo(goodsSelectNo);//상품선택시퀀스

                        odv.setSplyPlanId(gg.getSplyPlanId());//공급계획ID
                        odv.setSplyPlanDtlSeq(gg.getSplyPlanDtlSeq());//공급계획상세일련번호
                        // 사은품의 경우 사은품의 상품코드로 매입유형을 확인하여 사용하도록 수정
                        String gfPrsClsfCd = "";
                        gfPrsClsfCd = allianceOrderMapper.selectGfPrsClsfCd(gg.getGiftGoodsCode());
                        if(null != gfPrsClsfCd && !"".equals(gfPrsClsfCd)) {
                        	odv.setPrsClsfCd(gfPrsClsfCd);
                        } else {
                        	odv.setPrsClsfCd(og.getGoods().getBuyDivCode());    // 만약 매입유형코드가 없을 경우에는 본품의 매입유형 코드값으로 기본값 세팅
                        }

                        // 사은품의 매출액 계산을 위해 사은품의 매입 원가를 확인한다.
                        double gfBuyCost = 0;
                        Map<String, Object> buyCostMap = new HashMap<String, Object>();

                        if(null != gg.getGiftGoodsCode() && !"".equals(gg.getGiftGoodsCode())) {
                        	try {
                        		buyCostMap = allianceOrderMapper.selectGfBuyCost(gg.getGiftGoodsCode(), gg.getGoodspriceseq());
                        	} catch(Exception e) {
                        		logger.error("ERROR : " + e.toString());
                        	}

	                        if(null != buyCostMap && 0 < buyCostMap.size()) {
	                        	gfBuyCost = Double.parseDouble(buyCostMap.get("PRS_COST").toString());
	                        	if(gfBuyCost > 0) {
	                        		odv.setBuyCost(gfBuyCost);
	                        	} else {
	                        		odv.setBuyCost(0);
	                        	}
	                        }
                        }

                        odvList.add(odv);
                    }
                }
            }

            if (null != odvList && null != ogvList && 0 < odvList.size() && 0 < ogvList.size()) {
                orderSetting.setOdvList(odvList);
                orderSetting.setOgvList(ogvList);

                data.setOrderSetting(orderSetting);
            } else {
                throw new RestException("주문내역이 없습니다.");
            }
        } else {
            throw new RestException("주문내역이 없습니다.");
        }
    }

    void orderGoodsDcAmt(AlliancePayPurchaseVO data, String nonMemberYn) {
        if (null != data && null != data.getOrderList()
                && 0 < data.getOrderList().size()) {
            List<AlliancePayOrderGoodsInfoRVO> lists = data.getOrderList();
            double dcAmt = 0;

            double promo3090TotalPrice = 0;
            double promo70TotalPrice = 0;

            double arsDcTotalPrice = 0;    // 매체할인 총합 금액 표시용

            double couponTotalPrice = 0;

            double doubleCouponTotalPrice = 0;    // 중복쿠폰

            double salePrice = 0;
            double totalShopBrnExAmt = 0;			// 총 2차할인가격

            // 비회원이 아닌 경우만 가격할인 적용 - 비회원인 경우 가격할인 적용하지 않음
            if(!("Y").equals(nonMemberYn)) {
                for (AlliancePayOrderGoodsInfoRVO og : lists) {

                    // 가격할인 프로모션
                    if (null != og.getGoodsPromo30()) {
                        dcAmt = 0;
                        dcAmt = StringUtil.modAmt(dcAmt+ og.getGoodsPromo30().getDoAmt());

                        dcAmt = StringUtil.modAmt(dcAmt * og.getOrderQty());
                        og.setPromo3090Amt(StringUtil.modAmt(og.getPromo3090Amt() + dcAmt));
                    }

                    // ARS 할인
                    if (0 < og.getGoods().getArsDcAmt()) {
                        dcAmt = 0;
                        dcAmt = StringUtil.modAmt(dcAmt + og.getGoods().getArsDcAmt());

                        dcAmt = StringUtil.modAmt(dcAmt * og.getOrderQty());
                        og.setArsDcAmt(dcAmt);    // 매체 할인 금액을 별도로 내보내기 위해...
                        og.setPromo3090Amt(StringUtil.modAmt(og.getPromo3090Amt() + dcAmt));
                    }

                    promo3090TotalPrice += og.getPromo3090Amt();
                    promo70TotalPrice += og.getPromo70Amt();
                    couponTotalPrice += og.getCouponAmt();
                    doubleCouponTotalPrice += og.getDoubleCouponAmt();
                    arsDcTotalPrice += og.getArsDcAmt();
                    totalShopBrnExAmt += og.getTotalShopBrnExAmt();

                    salePrice += og.getGoods().getSalePrice() * og.getOrderQty();
                }
            }

            data.setPromo3090TotalPrice(promo3090TotalPrice);
            data.setPromo70TotalPrice(promo70TotalPrice);
            data.setArsDcTotalPrice(arsDcTotalPrice);    // 매체할인 총합 금액 추가
            data.setSalePrice(salePrice);
            data.setCouponTotalPrice(couponTotalPrice);
            data.setDoubleCouponTotalPrice(doubleCouponTotalPrice);    // 중복쿠폰 할인금액 추가
            data.setTotalShopBrnExAmt(totalShopBrnExAmt);    // 2차할인 총 금액 추가
        } else {
            logger.error("Error : 주문데이터가 없습니다.");
        }
    }

    void setOrderGoodsDcAmt(AlliancePayPurchaseVO data, AlliancePayPurchaseRequestRVO input) throws CloneNotSupportedException {
        if (null != data && null != data.getOrderList() && 0 < data.getOrderList().size()) {
            List<AlliancePayOrderGoodsInfoRVO> lists = data.getOrderList();

            double dcAmt = 0;
            double dcAmtGoods = 0;
            double dcAmtMemb = 0; // 회원등급별 할인이 없으므로 0이다.

            // 비회원이 아닌 경우에만 할인 적용 - 비회원인 경우에는 모든 할인이 적용되지 않는다.
            if(!("Y").equals(input.getNonMemberYn())) {
                for (AlliancePayOrderGoodsInfoRVO og : lists) {
                    AlliancePayGoodsRVO tmpOg = new AlliancePayGoodsRVO();
                    tmpOg = (AlliancePayGoodsRVO) og.getGoods().clone();

                    dcAmt = 0;
                    dcAmtGoods = 0;
                    dcAmtMemb = 0; // 회원등급별 할인이 없으므로 0이다.
                    tmpOg.setDcAmtGoods(0);

                    // 가격할인 프로모션
                    if (null != og.getGoodsPromo30()) {
                        dcAmt = 0;
                        dcAmt = StringUtil.modAmt(dcAmt + og.getGoodsPromo30().getDoAmt());
                        dcAmtGoods = StringUtil.modAmt(dcAmtGoods + dcAmt);

                        dcAmt = StringUtil.modAmt(dcAmt * og.getOrderQty());
                        tmpOg.setDcAmtGoods(StringUtil.modAmt(tmpOg.getDcAmtGoods() + dcAmt));
                    }

                    // ARS 할인
                    if (0 < tmpOg.getArsDcAmt()) {
                        dcAmt = 0;
                        dcAmt = StringUtil.modAmt(dcAmt + tmpOg.getArsDcAmt());
                        dcAmtGoods = StringUtil.modAmt(dcAmtGoods + dcAmt);

                        dcAmt = StringUtil.modAmt(dcAmt * og.getOrderQty());
                        tmpOg.setDcAmtGoods(StringUtil.modAmt(tmpOg.getDcAmtGoods() + dcAmt));
                    }

                    // 상품 1개 샀을때 할인 금액
                    tmpOg.setDcAmtBase(StringUtil.modAmt(dcAmtGoods + dcAmtMemb));
                    tmpOg.setPromoDcAmt(StringUtil.modAmt(dcAmtGoods + dcAmtMemb));//배송비계산시 필요
                    // 상품 수량 포함된 최종 할인금액
                    tmpOg.setDcAmtGoodsMemb(StringUtil.modAmt(tmpOg.getDcAmtGoods() + tmpOg.getDcAmtMemb()));
                    // 상품 수량 포함된 최종 할인 금액
                    tmpOg.setDcAmt(tmpOg.getDcAmtGoodsMemb());
                    //
                    tmpOg.setDcAmtDiv(StringUtil.modAmt(tmpOg.getDcAmt() - tmpOg.getDcAmtGoodsMemb()));

                    if(0 < tmpOg.getSalePrice()) {
                        double orgTotAmt = StringUtil.modAmt(tmpOg.getSalePrice() * og.getOrderQty());
                        tmpOg.setDcRateGoods(StringUtil.modAmt(tmpOg.getDcAmtGoods() / orgTotAmt * 100, 4, 2));
                        tmpOg.setDcRateGoodsMemb(StringUtil.modAmt(tmpOg.getDcAmtGoodsMemb() / orgTotAmt * 100, 4, 2));
                        tmpOg.setDcRateDiv(StringUtil.modAmt(tmpOg.getDcAmtDiv() / orgTotAmt * 100, 4, 2));
                        tmpOg.setDcRate(StringUtil.modAmt(tmpOg.getDcAmt() / orgTotAmt * 100, 4, 2));
                    }
                    og.setGoods(tmpOg);
                }
            }
        } else {
            logger.error("Error : 주문데이터가 없습니다.");
        }
    }

    void calStockCheck(AlliancePayPurchaseVO data) throws RestException {
        try{
            List<PayOrderdtVO> odvList = data.getOrderSetting().getOdvList();
            List<PayOrderStockVO> stockInList = new ArrayList<PayOrderStockVO>();

            PayOrderStockVO si = null;

            for (PayOrderdtVO odt : odvList) {
                si = new PayOrderStockVO();
                si.setGoodsCode(odt.getGoodsCode());
                si.setGoodsdtCode(odt.getGoodsdtCode());
                si.setGoodsdtInfo(odt.getGoodsdtInfo());
                si.setOrderNo(odt.getOrderNo());
                si.setOrderGSeq(odt.getOrderGSeq());
                si.setGoodsSelectNo(odt.getGoodsSelectNo());
                si.setCounselQty(odt.getOrderQty());
                si.setDelyType(odt.getDelyType());
                si.setStockChkPlace(odt.getStockChkPlace());
                si.setDelyGb(odt.getDelyGb());
                si.setWhCode(odt.getWhCode());
                si.setCustNo(odt.getCustNo());
                si.setReceiverSeq(odt.getReceiverSeq());
                if ("30".equals(odt.getGoodsGb())) { //사은품
                    si.setSelectFlag("1");
                } else {
                    si.setSelectFlag("2");
                }
                si.setInsertId(data.getOrderId());
                si.setMediaCode(data.getMediaCode());
                si.setMediaGb(data.getMediaGb());

                stockInList.add(si);

            }
            data.setStockInList(stockInList);

        }catch(Exception e){
            throw new RestException(e.getMessage());
        }
    }

    public PayOrderReceiptsVO settingVBankOrderReceipts(AlliancePayPurchaseRequestRVO input, AlliancePayPurchaseVO order, AlliancePayMemberRVO member, String orderNo, Timestamp orderDate, String insertId, String pgType) {
        PayOrderReceiptsVO receipts = new PayOrderReceiptsVO();
        receipts.setOrderNo(orderNo);
        receipts.setDoFlag("10");
        receipts.setQuestAmt(order.getOrderPrice());
        receipts.setRepayPbAmt(order.getOrderPrice());
        receipts.setCustNo(member.getCustNo());
        receipts.setDepositor(member.getCustName());
        if(("Y").equals(input.getNonMemberYn())) {
            receipts.setDepositor(input.getBuyerName1());
        } else if(("비회원").equals(member.getCustName())) {
            receipts.setDepositor(input.getBuyerName1());
        }
        receipts.setSettleGb("11");    // 제휴(이베이) 무통장 주문이나 (PG사 없는) 결제 취소를 위해 외상매출로 설정
        receipts.setOkDate(null);
        receipts.setOkErrorCode("0000");
        receipts.setRemark2V("");
        receipts.setEndYn("Y");
        receipts.setReceiptDate(receipts.getOkDate());
        receipts.setReceiptPlanDate(orderDate);
        receipts.setReceiptAmt(order.getOrderPrice());
        receipts.setRemark("");
        receipts.setVanComp(pgType);
        receipts.setPayboxIdentifiant("");
        receipts.setCodDelyYn("N");
        receipts.setDivideYn("N");
        receipts.setSaveamtUseFlag("0");
        receipts.setOkNo("");
        receipts.setCardName("");
        receipts.setCardBankCode("");
        receipts.setCardNo("");
        receipts.setNorestYn("");
        receipts.setPayMonth(0);
        receipts.setOkMed("100");
        receipts.setPartialCancelYn("");
        receipts.setEndYn("Y");
        receipts.setProtxTxauthno("");
        receipts.setInsertId(insertId);
        receipts.setProcId(insertId);

        if(null == receipts.getOkDate() || "".equals(receipts.getOkDate().toString()) || Integer.parseInt(receipts.getDoFlag()) > 10) {
            receipts.setOkDate(orderDate);
            if(!receipts.getSettleGb().equals("03") ){
                receipts.setReceiptDate( orderDate );
            }
        }

        return receipts;
    }

    public PayOrderReceiptsVO settingCardOrderReceipts(AlliancePayPurchaseRequestRVO input, AlliancePayPurchaseVO order, AlliancePayMemberRVO member, String orderNo, Timestamp orderDate, String insertId, String pgType) {
        PayOrderReceiptsVO receipts = new PayOrderReceiptsVO();
        receipts.setOrderNo(orderNo);
        receipts.setDoFlag("90");
        receipts.setCustNo(member.getCustNo());
        receipts.setDepositor(member.getCustName());
        if(("Y").equals(input.getNonMemberYn())) {
            receipts.setDepositor(input.getBuyerName1());
        } else if(("비회원").equals(member.getCustName())) {
            receipts.setDepositor(input.getBuyerName1());
        }
        receipts.setSettleGb("11");    // 제휴사 매출의 경우 결제수단을 넣지 않고 무조건 외상매출로 입력
        receipts.setOkDate(orderDate);
        receipts.setOkErrorCode("0000");
        receipts.setRemark2V("");
        receipts.setEndYn("Y");
        receipts.setReceiptDate(receipts.getOkDate());
        receipts.setRemark("");
        receipts.setVanComp(pgType);
        receipts.setPayboxIdentifiant("");
        receipts.setCodDelyYn("N");
        receipts.setDivideYn("N");
        receipts.setSaveamtUseFlag("0");
        receipts.setOkNo("");
        receipts.setCardName("");
        receipts.setCardBankCode("");
        receipts.setCardNo("");
        receipts.setNorestYn("");
        receipts.setPayMonth(1);
        receipts.setOkMed("100");
        receipts.setPartialCancelYn("");
        receipts.setEndYn("Y");
        receipts.setProtxTxauthno("");
        receipts.setInsertId(insertId);
        receipts.setProcId(insertId);
        receipts.setQuestAmt(order.getOrderPrice());   // CLAIM_AMT 청구금액
        receipts.setReceiptAmt(order.getOrderPrice()); // PAYI_AMT 입금금액
        receipts.setRepayPbAmt(order.getOrderPrice()); // RFN_PSS_AMT 환불가능금액

        if(null == receipts.getOkDate() || "".equals(receipts.getOkDate().toString()) || Integer.parseInt(receipts.getDoFlag()) > 10) {
            receipts.setOkDate(orderDate);
            if(!receipts.getSettleGb().equals("03") ){
                receipts.setReceiptDate( orderDate );
            }
        }

        return receipts;
    }

    /**
     * <pre>
     * 1. 개요 : 핸드폰 및 실시간 계좌이체 데이터 setting Service
     * 2. 처리내용 : DB에 입력할 핸드폰 및 실시간 계좌이체 데이터를 세팅한다.
     * </pre>
     *
     * @Methoe Name : settingHppOrderReceipts
     * @param orderNo
     * @param orderDate
     * @param insertId
     * @param pgType
     * @return
     * @throws Exception
     */
    public PayOrderReceiptsVO settingHppOrderReceipts(AlliancePayPurchaseVO order, String orderNo, Timestamp orderDate, String insertId, String pgType) {
        PayOrderReceiptsVO receipts = new PayOrderReceiptsVO();
        receipts.setOrderNo(orderNo);
        receipts.setSettleGb("11");
        receipts.setDoFlag("90");
        receipts.setCardNo("");
        receipts.setOkNo("");

        receipts.setQuestAmt(order.getOrderPrice());
        receipts.setRepayPbAmt(order.getOrderPrice());
        receipts.setReceiptAmt(order.getOrderPrice());
        receipts.setOkDate(orderDate);

        receipts.setRemark2V("");
        receipts.setRemark("");
        receipts.setPayboxIdentifiant("");
        receipts.setVanComp(pgType);

        receipts.setCardBankCode("");
        receipts.setCardName("핸드폰");
        receipts.setNorestYn("N");
        receipts.setPayMonth(0);
        receipts.setOkMed("000");
        receipts.setPartialCancelYn("N");
        receipts.setEndYn("Y");

        receipts.setCodDelyYn("N");
        receipts.setDivideYn("N");

        receipts.setInsertId(insertId);
        receipts.setProcId(insertId);

        if(null == receipts.getOkDate() || "".equals(receipts.getOkDate().toString()) || Integer.parseInt(receipts.getDoFlag()) > 10) {
            receipts.setOkDate(orderDate);
            if(!receipts.getSettleGb().equals("03") ){
                receipts.setReceiptDate( orderDate );
            }
        }
        return receipts;
    }

    /**
     * <pre>
     * 1. 개요 : 무통장 입금 데이터 setting Service
     * 2. 처리내용 : DB에 입력할 무통장 입금 데이터를 세팅한다.
     * </pre>
     *
     * @Methoe Name : settingDirectBankOrderReceipts
     * @param input
     * @param member
     * @param orderNo
     * @param orderDate
     * @param insertId
     * @param pgType
     * @return
     * @throws Exception
     */
    public PayOrderReceiptsVO settingDirectBankOrderReceipts(AlliancePayPurchaseRequestRVO input, AlliancePayPurchaseVO order, AlliancePayMemberRVO member, String orderNo, Timestamp orderDate, String insertId, String pgType) {
        PayOrderReceiptsVO receipts = new PayOrderReceiptsVO();
        receipts.setOrderNo(orderNo);
        receipts.setDoFlag("90");
        receipts.setQuestAmt(order.getOrderPrice());
        receipts.setRepayPbAmt(order.getOrderPrice());
        receipts.setCustNo(member.getCustNo());
        receipts.setDepositor(member.getCustName());
        if(("Y").equals(input.getNonMemberYn())) {
            receipts.setDepositor(input.getBuyerName1());
        } else if(("비회원").equals(member.getCustName())) {
            receipts.setDepositor(input.getBuyerName1());
        }
        receipts.setSettleGb("11");
        receipts.setOkDate(orderDate);
        receipts.setOkErrorCode("0000");
        receipts.setRemark2V("");
        receipts.setEndYn("Y");
        receipts.setReceiptDate(null);
        receipts.setReceiptAmt(0);
        receipts.setRemark("");
        receipts.setVanComp(pgType);
        receipts.setPayboxIdentifiant("");
        receipts.setCodDelyYn("N");
        receipts.setDivideYn("N");
        receipts.setSaveamtUseFlag("N");
        receipts.setOkNo("");
        receipts.setProtxTxauthno("");
        receipts.setCardBankCode("");
        receipts.setCardName("");
        receipts.setReceiptPlanDate(orderDate);
        receipts.setNorestYn("N");
        receipts.setPayMonth(0);
        receipts.setOkMed("10");
        receipts.setPartialCancelYn("Y");
        receipts.setInsertId(insertId);
        receipts.setProcId(insertId);

        return receipts;
    }

    List<PayReceiverVO> settingReceiver(AlliancePayPurchaseRequestRVO input, AlliancePayMemberRVO member, String insertId) {
        List<PayReceiverVO> receiverList = new ArrayList<>();
        PayReceiverVO receiver = null;
        Boolean isBeforeAddr = false;
        String receiverSeq = allianceMemberMapper.getReceiverSeq(member.getCustNo());
        input.setNewReceiverSeq(receiverSeq);

        receiver = new PayReceiverVO();
         receiver.setReceiverSeq(receiverSeq);
         receiver.setActionType("INSERT");
         receiver.setDefaultYn("N");
         receiver.setUseYn("Y");
         receiver.setRoadAddrYn("N");
         receiver.setDefaultGu(input.getAddrCheck());

        // 공통 입력 부분
            receiver.setCustNo(member.getCustNo());
            receiver.setReceiver(input.getReceiverName());
            receiver.setReceiver1(input.getReceiverName());

            // 입력주소
            receiver.setReceiverPost(input.getInputPost());
            receiver.setReceiverPostSeq(input.getInputPostSeq());
            receiver.setReceiverPostAddr(input.getInputDetail());
            receiver.setReceiverPostSeqAddr(input.getInputPostSeqAddr());

            // 지번주소
            if(!CommonUtil.nvl(input.getJibunPost()).contentEquals("")
                    && !"999999".equals(input.getJibunPost())
                    && !"999998".equals(input.getJibunPost())
                    && !CommonUtil.nvl(input.getJibunPostSeq()).contentEquals("")
                    && !CommonUtil.nvl(input.getJibunDetail()).contentEquals("")){

                receiver.setReceiverStdPost(input.getJibunPost());
                receiver.setReceiverStdPostSeq(input.getJibunPostSeq());
                receiver.setReceiverStdPostAddr(input.getJibunDetail());
                receiver.setReceiverStdPostSeqAddr(input.getJibunPostSeqAddr());
            } else {
                receiver.setReceiverStdPost(null);
                receiver.setReceiverStdPostSeq(null);
                receiver.setReceiverStdPostAddr(null);
                receiver.setReceiverStdPostSeqAddr(null);
            }

            // 도로명
            if(!CommonUtil.nvl(input.getRoadPost()).contentEquals("")
                    && !"999999".equals(input.getRoadPost())
                    && !"999998".equals(input.getRoadPost())
                    && !CommonUtil.nvl(input.getRoadPostSeq()).contentEquals("")
                    && !CommonUtil.nvl(input.getRoadDetail()).contentEquals("")){

                receiver.setReceiverRoadPost(input.getRoadPost());
                receiver.setReceiverRoadPostSeq(input.getRoadPostSeq());
                receiver.setReceiverRoadPostAddr(input.getRoadDetail());
                receiver.setReceiverRoadPostSeqAddr(input.getRoadPostSeqAddr());
            } else {
                receiver.setReceiverRoadPost(null);
                receiver.setReceiverRoadPostSeq(null);
                receiver.setReceiverRoadPostAddr(null);
                receiver.setReceiverRoadPostSeqAddr(null);
            }

            // 배송지로 선택한 값
            receiver.setSelectAddr(input.getSelectAddr());

            // 전체주소
            receiver.setFullAddr(input.getFullAddr());

            // 전화번호
            if(!CommonUtil.nvl(input.getReceiverDdd()).contentEquals("")
                    && !CommonUtil.nvl(input.getReceiverTel1()).contentEquals("")
                    && !CommonUtil.nvl(input.getReceiverTel2()).contentEquals("")){

                receiver.setTel(input.getReceiverDdd() + input.getReceiverTel1() + input.getReceiverTel2());
                receiver.setReceiverDdd(input.getReceiverDdd());
                receiver.setReceiverTel1(input.getReceiverTel1());
                receiver.setReceiverTel2(input.getReceiverTel2());
            } else if(!CommonUtil.nvl(input.getReceiverHp1()).contentEquals("")
                    && !CommonUtil.nvl(input.getReceiverHp2()).contentEquals("")
                    && !CommonUtil.nvl(input.getReceiverHp3()).contentEquals("")) {
                receiver.setTel(input.getReceiverHp1() + input.getReceiverHp2() + input.getReceiverHp3());
                receiver.setReceiverDdd(input.getReceiverHp1());
                receiver.setReceiverTel1(input.getReceiverHp2());
                receiver.setReceiverTel2(input.getReceiverHp3());
            } else {
                receiver.setTel("");
                receiver.setReceiverDdd("");
                receiver.setReceiverTel1("");
                receiver.setReceiverTel2("");
            }

            // 휴대전화 번호
            receiver.setReceiverHp(input.getReceiverHp1() + input.getReceiverHp2() + input.getReceiverHp3());
            receiver.setReceiverHp1(input.getReceiverHp1());
            receiver.setReceiverHp2(input.getReceiverHp2());
            receiver.setReceiverHp3(input.getReceiverHp3());

            receiver.setValidTelYn("Y");
            receiver.setSmartOrderYn("N");

            receiver.setInsertId(insertId);
            receiver.setModifyId(insertId);

            if(!isBeforeAddr){
                receiverList.add(receiver);
            }

            return receiverList;
    }

    PayOrdermVO settingOrderm(AlliancePayPurchaseRequestRVO input, AlliancePayMemberRVO member, String orderNo, AlliancePayPurchaseVO order, String remoteIp, String insertId) {
        PayOrdermVO orderm = new PayOrdermVO();
        orderm.setOrderNo(orderNo);
        orderm.setCustNo(member.getCustNo());
        orderm.setMembGb(member.getMembGb());
        orderm.setOrderDate(order.getOrderDate());
        orderm.setOrderMedia(order.getOrderMedia());
        orderm.setInsertId(insertId);
        orderm.setIpAddr(remoteIp);
        orderm.setSenderName(input.getCustName());
        if(("Y").equals(input.getNonMemberYn())) {
            orderm.setSenderName(input.getBuyerName1());
        } else if(("비회원").equals(member.getCustName())) {
            orderm.setSenderName(input.getBuyerName1());
        } else {
            orderm.setSenderName(member.getCustName());
        }
        orderm.setChannel("");
        orderm.setChannelId("");

        return orderm;
    }

    void settingOrderdt(AlliancePayMemberRVO member, AlliancePayPurchaseRequestRVO input, AlliancePayPurchaseVO order, boolean isPresent, String insertId) {
        List<PayOrderdtVO> orderdtList = order.getOrderSetting().getOdvList();
        List<AlliancePayOrderGoodsInfoRVO> orderInfoList = order.getOrderList();
        String custNo = member.getCustNo();
        String orderDtDoFlag = "20";

        //가상계좌인경우 접수단계
        if("4".equals(input.getPayMethod())) {
            orderDtDoFlag = "10";
        }

        for(PayOrderdtVO dt : orderdtList) {

            dt.setCustNo(custNo);
            dt.setLocalName(input.getLocalName()); //2021.09.07 해외몰 현지 고객명 추가 (localName)
            dt.setReceiverSeq(input.getNewReceiverSeq());
            dt.setMediaGb(order.getMediaGb());

            dt.setMediaCode(order.getMediaCode());

            if(null != input.getChooseDelyDate()) {
                try {
                    DateFormat formatter;
                    formatter = new SimpleDateFormat("yyyy-MM-dd");
                     // you can change format of date

                    Date date = formatter.parse(input.getChooseDelyDate());

                    Timestamp timeStampDate = new Timestamp(date.getTime());
                    dt.setDelyHopeDate(timeStampDate);
                    dt.setDelyHopeYn("Y");    // 지정배송일이 있을 경우 지정배송일 유무값을 1로 변경해준다.
                } catch(Exception e) {
                    e.toString();
                }
            }

            //VC 매체코드인경우 mediaGb는 "05"로 수정
            if(order.getMediaCode().indexOf("VC") > -1){
                 dt.setMediaGb("05");
            }

            dt.setLastProcId(insertId);
            dt.setOrderDate(order.getOrderDate());
            dt.setLastProcId(insertId);

            // 사은품인 경우 아래 내용이 주석 처리되어 있어 사은품의 주문 상태가 접수로만 입력되는 오류 발생
            if("30".equals(dt.getGoodsGb())) {
                // 사은품
                dt.setCustDelyFlag("0");
                dt.setSingleDueGb("00");
                dt.setSaveamtGb("90");
                dt.setSlipYn("Y");
                dt.setDoFlag(orderDtDoFlag);
            } else {
                for(AlliancePayOrderGoodsInfoRVO ogi : orderInfoList) {
                    String goodsCode = ogi.getGoods().getGoodsCode();
                    String goodsdtCode = ogi.getGoodsdtCode();
                    int tmpOrderQty = ogi.getOrderQty();
                    if(goodsCode.equals(dt.getGoodsCode()) && goodsdtCode.equals(dt.getGoodsdtCode()) && tmpOrderQty == dt.getOrderQty() && ogi.getOrderGSeq().equals(dt.getOrderGSeq())) {
                        AlliancePayGoodsRVO goods = ogi.getGoods();

                        int orderQty =  dt.getOrderQty();
                        double dcAmt = goods.getDcAmt();
                        logger.info("dcAmt11-->"+dcAmt);
                        double dcRate = goods.getDcRate();
                        double orderAmt = StringUtil.modAmt(goods.getSalePrice() * orderQty);
                        if(ogi.getShopBrnExAmt() > 0) { // 2차할인
                        	logger.info("ogi.getShopBrnExAmt()-->"+ogi.getShopBrnExAmt());
                        	dcAmt = goods.getDcAmt() + ogi.getShopBrnExAmt();		// 2차할인 가격 할인가에 +
                        	dcRate = StringUtil.modAmt(dcAmt / orderAmt * 100, 4, 2);	// 2차할인을 더한 할인가로 할인율 구한다. 소수점 버림
                        }
                        double rsaleAmt = StringUtil.modAmt((orderAmt - dcAmt), 3);
                        double rateAmt = StringUtil.modAmt(rsaleAmt / ((goods.getBuyVatRate() / 100) + 1));
                        double rsaleNet = StringUtil.modAmt((rsaleAmt -  StringUtil.modAmt(rsaleAmt - rateAmt)), 3);
                        if("1".equals(goods.getTaxYn())) {//과세일경우만
                            rsaleNet = StringUtil.modAmt(rsaleAmt / 1.1);
                        }
                        double rsaleVat = 0;
                        if(!"0".equals(goods.getTaxYn())){//TXTN_CLSF_CD(0:면세,1:과세,2:영세,X:없음)
                            rsaleVat = StringUtil.modAmt(( rsaleAmt - ( rsaleAmt - ( rsaleAmt - rateAmt ))), 3);
                        }

                        logger.info("orderQty-->"+orderQty);
                        logger.info("dcAmt22-->"+dcAmt);
                        logger.info("dcRate-->"+dcRate);
                        logger.info("orderAmt-->"+orderAmt);
                        logger.info("rsaleAmt-->"+rsaleAmt);
                        logger.info("rateAmt-->"+rateAmt);
                        logger.info("rsaleNet-->"+rsaleNet);

                        dt.setDoFlag(orderDtDoFlag);
                        dt.setSalePrice(goods.getSalePrice()); //SL_PC
                        dt.setDcRateGoods(goods.getDcRateGoodsMemb());
                        dt.setDcAmtGoods(goods.getDcAmtGoods());
                        dt.setDcAmtMemb(goods.getDcAmtMemb());
                        dt.setDcAmtDiv(goods.getDcAmtDiv());
                        dt.setDcAmtCard(goods.getDcAmtCard());
                        dt.setSyslastDcGoods(goods.getDcAmtGoods());
                        dt.setSyslastDcMemb(goods.getDcAmtMemb());
                        dt.setSyslastDcDiv(goods.getDcAmtDiv());
                        dt.setSyslastDcCard(goods.getDcAmtCard());
                        dt.setMsg(input.getShipMsg());
                        dt.setSaveamt(goods.getSaveamt());
                        dt.setSaveamtGb((goods.getSaveamt() > 0) ? "00" : "90");
                        dt.setECouponEndDate(goods.getECouponEndDate());
                        dt.setExnPssYn(goods.getExnPssYn());//교환가능여부
                        dt.setRtnPssYn(goods.getRtnPssYn());//반품가능여부
                        dt.setDpPrdId(ogi.getDpPrdId()); //대표(전시)상품코드 추가 : https://jira.ktalpha.com/browse/MOBDXDEV-327

                        dt.setVatRate(goods.getBuyVatRate());	//과세율(TXTN_RT)
                        dt.setOrderAmt(orderAmt); 				//주문금액 ORD_AMT
                        dt.setDcRate(dcRate);					//할인율(DSN_RT)
                        dt.setDcAmt(dcAmt);						//할인금액(DSN_AMT)
                        dt.setRsaleNet(rsaleNet);				//매출공급금액(SLS_SPLY_AMT) 직매입일시 해당 값만을 사용
                        dt.setSyslastNet(rsaleNet);				//실제주문순금액(RL_ORD_NAMT), 총잔여순금액(TOTAL_RM_NAMT)
                        dt.setRsaleVat(rsaleVat);				//실제주문부가세금액(RL_ORD_VAT_AMT)
                        dt.setRsaleAmt(rsaleAmt);				//실제주문금액(RL_ORD_AMT)
                        dt.setSyslastDc(dcAmt);					//총잔여할인금액(TOTAL_RM_DSN_AMT)
                        dt.setSyslastVat(rsaleVat);				//총잔여부가세금액( TOTAL_RM_VAT_AMT)
                        dt.setSyslastAmt(rsaleAmt);				//총잔여금액(TOTAL_RM_AMT)

                        // 증정일 경우
                        if(isPresent) {
                            dt.setSingleDueGb("08");
                        } else {
                            dt.setSingleDueGb("00");
                        }

                        if("30".equals(dt.getGoodsGb())) {
                    		dt.setCustDelyFlag("0");
                            dt.setSingleDueGb("00");
                            dt.setSaveamtGb("90");
                            dt.setSlipYn("Y");
                            dt.setDoFlag(orderDtDoFlag);
                    	}

                        break;
                    }
                }
            }
        }
        order.getOrderSetting().setOdvList(orderdtList);
    }

    void settingOrderGoods(AlliancePayPurchaseRequestRVO input, AlliancePayPurchaseVO order, Timestamp orderDate) {
        List<PayOrderGoodsVO> orderGoodsList = order.getOrderSetting().getOgvList();
        List<AlliancePayOrderGoodsInfoRVO> orderInfoList = order.getOrderList();

        String hp = input.getReceiverHp1() + input.getReceiverHp2() + input.getReceiverHp3();
        String inviGoodsType = order.getInviGoodsType();
        for(PayOrderGoodsVO ogv : orderGoodsList) {
            for(AlliancePayOrderGoodsInfoRVO dt : orderInfoList) {
                if(ogv.getOrderGSeq().equals(dt.getOrderGSeq())) {
                    double dcAmt = dt.getGoods().getDcAmt();
                    double dcRate = dt.getGoods().getDcRate();
                    if(dt.getShopBrnExAmt() > 0) { // 2차할인
                    	logger.info("settingOrderGoods dt.getShopBrnExAmt()-->"+dt.getShopBrnExAmt());
                    	dcAmt = dt.getGoods().getDcAmt() + dt.getShopBrnExAmt();		// 2차할인 가격 할인가에 +
                    	dcRate = StringUtil.modAmt(dcAmt / (dt.getGoods().getSalePrice()*ogv.getOrderQty()) * 100, 4, 2);	// 2차할인을 더한 할인가로 할인율 구한다. 소수점 버림
                    }
                    ogv.setDcRate(dcRate);
                    ogv.setDcAmt(dcAmt);
                    ogv.setDcAmtGoods(dt.getGoods().getDcAmtGoods());
                    ogv.setDcAmtMemb(dt.getGoods().getDcAmtMemb());
                    ogv.setDcAmtDiv(dt.getGoods().getDcAmtDiv());
                    ogv.setDcAmtCard(dt.getGoods().getDcAmtCard());
                    ogv.setOrderDate(orderDate);

                    //2016.06.24 실시간 가격 변동
                    ogv.setSaleMedia(dt.getGoods().getSaleMedia());
                    ogv.setGoodspriceseq(dt.getGoods().getGoodspriceseq());

                    if (!"00".equals(inviGoodsType)) {
                        ogv.setCounselTel(hp);
                    }

                    //2016.03.11 E쿠폰 받는사람 이름
                    if("20".equals(inviGoodsType)){
                        ogv.setCounselName(input.getReceiverName());
                    }

                    // 상담상품인 경우 상담 신청자 이름
                    if("10".equals(inviGoodsType)) {
                        ogv.setCounselName(input.getReceiverName());
                    }
                    break;
                }
            }
        }
        order.getOrderSetting().setOgvList(orderGoodsList);
    }

    Map<String, Object> settingOrderPromo(List<PayOrderGoodsVO> orderGoodsList, List<AlliancePayOrderGoodsInfoRVO> orderInfoList) {
        List<PayOrderPromoVO> orderPromoList = new ArrayList<PayOrderPromoVO>();
        List<PayOrderPromoVO> burdenPromoList = new ArrayList<PayOrderPromoVO>();
        PayOrderPromoVO orderPromo = null;
        List<PayGiftGoodsVO> giftList = null;

        for(PayOrderGoodsVO og : orderGoodsList) {
            for(AlliancePayOrderGoodsInfoRVO g : orderInfoList) {
                if(og.getOrderGSeq().equals(g.getOrderGSeq())) {
                    // 사은품
                    if(null != g.getGoodsPromo10() && 0 < g.getGoodsPromo10().size()) {
                        giftList = g.getGoodsPromo10();
                        for(PayGiftGoodsVO gi : giftList) {
                            orderPromo = new PayOrderPromoVO();
                            orderPromo.setPromoNo(gi.getPromoNo());
                            orderPromo.setAppType(gi.getAppType());
                            orderPromo.setDoType(gi.getDoType());
                            orderPromo.setOrderNo(og.getOrderNo());
                            orderPromo.setOrderGSeq(og.getOrderGSeq());
                            orderPromo.setValidDays(gi.getValidDays());
                            orderPromo.setProcAmt((gi.getOwnProcCost() + gi.getEntpProcCost()) * g.getOrderQty());
                            orderPromo.setProcCost(gi.getOwnProcCost() + gi.getEntpProcCost());
                            orderPromo.setOwnProcCost(gi.getOwnProcCost());
                            orderPromo.setEntpProcCost(gi.getEntpProcCost());
                            orderPromo.setEntpCode(CommonUtil.nvl(gi.getEntpCode()).contentEquals("") ? "" : gi.getEntpCode());

                            orderPromoList.add(orderPromo);
                        }
                    }

                    // 가격할인
                    if(null != g.getGoodsPromo30()) {
                        orderPromo = setOrderPromo(g.getGoodsPromo30(), og.getOrderNo(), og.getOrderGSeq(), g.getOrderQty());
                        orderPromoList.add(orderPromo);
                    }

                    if(null != g.getGoodsPromoList() && 0 < g.getGoodsPromoList().size()) {
                        for(PayPromoVO promo : g.getGoodsPromoList()) {
                            if(!"50".equals(promo.getDoType()) && !"60".equals(promo.getDoType())) {
                                orderPromoList.add(setOrderPromo(promo, og.getOrderNo(),  og.getOrderGSeq(), g.getOrderQty()));
                            }
                        }
                    }

                    // 당사부담할인 데이터 셋팅(2차할인)
                    if(g.getShopBrnExAmt() > 0) {

                    	int shopBrnExAmt = 0;

                    	// 2차할인 데이터는 합산으로 내려옴.
                    	// 신규 주문 인입이라 나머지 상관없이 갯수로 나누어 할인액 셋팅.
                    	if(g.getOrderQty() > 1) {
                    		shopBrnExAmt = (int) (g.getShopBrnExAmt() / g.getOrderQty());
                    	} else {
                    		shopBrnExAmt = (int) g.getShopBrnExAmt();
                    	}

                        orderPromo = new PayOrderPromoVO();
                        orderPromo.setDoType("30");	// 가격할인
                        orderPromo.setPromoNo("299912315000M"); // 2차할인프로모션 지정 코드
                        orderPromo.setOrderNo(og.getOrderNo());
                        orderPromo.setOrderGSeq(og.getOrderGSeq());
                        orderPromo.setOwnProcCost(shopBrnExAmt);
                        orderPromo.setProcAmt(g.getShopBrnExAmt());
                        orderPromo.setProcCost(shopBrnExAmt);

                    	burdenPromoList.add(orderPromo);
                    }
                }
            }
        }

        Map<String, Object> promoMap = new HashMap<String, Object>();
        if(1 > orderPromoList.size() ){
            orderPromoList = null;
        }

        promoMap.put("orderPromoList", orderPromoList);
        promoMap.put("burdenPromoList", burdenPromoList);
        promoMap.put("lotteryPromoCustList", null);
        promoMap.put("couponIssieList", null);

        return promoMap;
    }

    PayOrderPromoVO setOrderPromo(PayPromoVO promo, String orderNo, String orderGSeq, int orderQty) {
        PayOrderPromoVO orderPromo = new PayOrderPromoVO();
        orderPromo.setPromoNo(promo.getPromoNo());
        orderPromo.setAppType(promo.getAppType());
        orderPromo.setDoType(promo.getDoType());
        orderPromo.setOrderNo(orderNo);
        orderPromo.setOrderGSeq(orderGSeq);
        orderPromo.setValidDays(promo.getValidDays());

        orderPromo.setProcAmt((promo.getOwnProcCost() + promo.getEntpProcCost()) * orderQty);
        orderPromo.setProcCost(promo.getOwnProcCost() + promo.getEntpProcCost());
        orderPromo.setOwnProcCost(promo.getOwnProcCost());
        orderPromo.setEntpProcCost(promo.getEntpProcCost());
        orderPromo.setEntpCode(CommonUtil.nvl(promo.getEntpCode()).contentEquals("") ? "" : promo.getEntpCode());

        return orderPromo;
    }

    PayCustSystemVO settingCustSystem(AlliancePayMemberRVO member, Timestamp orderDate) {
        PayCustSystemVO custSystem = new PayCustSystemVO();

        custSystem.setCustGb(member.getCustGb());
        custSystem.setMembGb(member.getMembGb());
        custSystem.setCustNo(member.getCustNo());

        if("Y".equals(member.getFirstOrderYn())) {
            custSystem.setFirstMsaleGb("02");
            custSystem.setFirstOrderDate(orderDate);
        }

        custSystem.setModifyDate(orderDate);
        return custSystem;
    }

    List<PayOrderShipCostVO> settingOrderShipCost(List<PayOrderShipCostVO> orderShipCostList, String orderNo, PayReceiverVO receiver, String insertId) {
        List<PayOrderShipCostVO> orderShipList = new ArrayList<>();
        for (PayOrderShipCostVO osc : orderShipCostList) {
            osc.setOrderNo(orderNo);
            osc.setReceiverSeq(receiver.getReceiverSeq());
            osc.setType("10");
            osc.setInsertId(insertId);
            orderShipList.add(osc);
        }
        return orderShipList;
    }

    public String setStkoDlvArrDate(OrderProductSVO orderProductSVO, Boolean calcDlvDayYn) {
        String rtnDay = "";
        int term = calcDlvDayYn?2:1;
        Map<String, Object> paramMap = new HashMap<String, Object>();
        paramMap.put("UNT_PRD_ID", orderProductSVO.getUntPrdId());
        paramMap.put("ORD_QTY", orderProductSVO.getOrdQty());
        paramMap.put("DLV_YN", calcDlvDayYn?"Y":"N");

        stockMapper.selectSpFulOrdDlvArrDay(paramMap);

        rtnDay = com.kth.nkshop.emc.common.util.StringUtil.isNotEmpty(paramMap.get("RETURN_DTM"))?paramMap.get("RETURN_DTM").toString():DateUtil.getBetweenToday(term);

        return rtnDay;
    }

    public PayPromoVO getApplyPromotionList(PromotionRVO vo, BigDecimal PsalePrice, String goodsCode, String type, String BuyDivCode) {
        PayPromoVO payPromoVO = new PayPromoVO();
        payPromoVO.setPromoNo(vo.getIntgEventId());
        payPromoVO.setPromoName(vo.getIntgEventNm());
        payPromoVO.setPromoBdate(vo.getIntgEventBgnDtm().toString());
        payPromoVO.setPromoEdate(vo.getIntgEventClDtm().toString());
        payPromoVO.setMinMarginRate(vo.getStdMagnRt().doubleValue());
        payPromoVO.setMarginRateYn(vo.getStdMagnRt().doubleValue() > 0?"Y":"N");

        payPromoVO.setDoType(vo.getOfrClsClsfCd());
        payPromoVO.setEntpCode(vo.getDlrId());

        String feeRtAmntTpCd = vo.getFeeRtAmntTpCd();
        BigDecimal dsnPrc = BigDecimal.ZERO;//할인금액
        BigDecimal shopBrnAmt = BigDecimal.ZERO;//당사부담금
        BigDecimal dlrBrnAmt = BigDecimal.ZERO;//협력사부담금
        BigDecimal doAmt = vo.getOfrAmt();//프로모션 정율또는정액
        BigDecimal salePrice = new BigDecimal(PsalePrice.toString());//판매금액

        //FEE_RT_AMNT_TP_CD(1:정액,2:정율)
        //null 들어올시 방어코드
        if(null == feeRtAmntTpCd || "".equals(feeRtAmntTpCd)) {
            feeRtAmntTpCd = allianceOrderMapper.selectFeeRtAmntTpCd(vo.getIntgEventId().toString(), goodsCode);
        }

        //할인금액
        if("1".equals(feeRtAmntTpCd)) {//정액
            dsnPrc = dsnPrc.add(doAmt);
        }else if("2".equals(feeRtAmntTpCd)) {//정율
            dsnPrc = dsnPrc.add(salePrice.multiply(doAmt).divide(new BigDecimal(100), -1, BigDecimal.ROUND_DOWN));
        }

        //계산된 할인금액이 최대할인금액보다 클경우 최대할인금액으로 변경(최대할인금액이 0이상일 경우)
        if(vo.getMaxDsnAmt().doubleValue() < dsnPrc.doubleValue() && vo.getMaxDsnAmt().doubleValue() > 0) {
            dsnPrc = new BigDecimal(vo.getMaxDsnAmt().doubleValue());
        }

        //당사부담,협력사부담
        if("1".equals(feeRtAmntTpCd)) {
            shopBrnAmt = new BigDecimal(vo.getShopBrnAmt().doubleValue());
            dlrBrnAmt = new BigDecimal(vo.getDlrBrnAmt().doubleValue());
        }else if("2".equals(feeRtAmntTpCd)) {
            shopBrnAmt = dsnPrc.multiply(vo.getShopBrnAmt()).divide(new BigDecimal(100), 0, BigDecimal.ROUND_HALF_UP);
            dlrBrnAmt = dsnPrc.multiply(vo.getDlrBrnAmt()).divide(new BigDecimal(100), 0, BigDecimal.ROUND_HALF_UP);
        }

        payPromoVO.setDoAmt(dsnPrc.doubleValue());

        if (StringUtils.isNotEmpty(BuyDivCode) && BuyDivCode.equals("00")) {
            // 직매입인경우 당사부당금 100%로 처리한다.
            payPromoVO.setOwnProcCost((shopBrnAmt.add(dlrBrnAmt)).doubleValue());
            payPromoVO.setEntpProcCost(0);
        } else {
            payPromoVO.setOwnProcCost(shopBrnAmt.doubleValue());
            payPromoVO.setEntpProcCost(dlrBrnAmt.doubleValue());
        }

        logger.info("프로모션 타입 >>> {}",type);
        logger.info("프로모션 >>> {}",ConvertUtil.objectToJson(payPromoVO));

        if (null == feeRtAmntTpCd || "".equals(feeRtAmntTpCd) || payPromoVO.getDoAmt() == 0) {
            return null;
        }

        return payPromoVO;
    }

    public Map<String, Object> failCsInsert(Map<String, Object> infoMap, String orderId, String custId, String alliance, String allianceOrderNo, String goodsName, double goodsPrice, AllianceOrderCreateSVO orderRequest, HttpServletRequest request) {
        Map<String, Object> resultMap = new HashMap<>();
        AllianceSaveSrSVO srSVO = new AllianceSaveSrSVO();
        AllianceSaveSrRVO result = new AllianceSaveSrRVO();

        if(null != infoMap && 0 < infoMap.size()) {
            StringBuilder contentSb = new StringBuilder();
            String content = "";    // 주문실패 사유
            content = String.valueOf(infoMap.get("content"));
            contentSb.append("[응대 불필요]");
            // G마켓 주문번호
            contentSb.append("[제휴몰 주문번호] : ").append(allianceOrderNo);

            // 상품명
            contentSb.append("[주문 상품명] : ").append(goodsName);

            // 상품가격
            if(0 < goodsPrice) {
                contentSb.append("[주문 상품 가격] : ").append(goodsPrice);
            } else {
                contentSb.append("[주문 상품 가격] : ");
            }

            // 주문 실패 사유
            contentSb.append("[주문 실패 사유] : ").append(content);

            // G 마켓 주문자명 및 주문자 전화번호
            if(null != orderRequest) {
                contentSb.append("[제휴몰 주문자명] : ").append(orderRequest.getName());
                contentSb.append("[제휴몰 주문자 전화번호] : ").append(orderRequest.getPhoneNo1()).append("-").append(orderRequest.getPhoneNo2()).append("-").append(orderRequest.getPhoneNo3());
            } else {
                contentSb.append("[제휴몰 주문자명] : ");
                contentSb.append("[제휴몰 주문자 전화번호] : ");
            }

            srSVO.setContent(contentSb.toString());
//            잘못된 설정을 하고 있어 일단 주석 처리
//            srSVO.setOrdMdaTpCd(alliance);
//            srSVO.setOrdId(allianceOrderNo);
            srSVO.setCstId(custId);
            srSVO.setSrMclsId(CodeConstants.Alliance.fromCode(alliance).getOrderFailMclsId());
            srSVO.setSrSclsId(CodeConstants.Alliance.fromCode(alliance).getOrderFailSclsId());

            result = csService.createSrInfo(srSVO, request);
        } else {
            logger.error("Error : CS 정보 입력 과정에서 오류가 발생되었습니다.");
        }
        resultMap.put("code", result.getCode());
        resultMap.put("result", result.getResult());
        resultMap.put("message", result.getMessage());

        return resultMap;
    }

}