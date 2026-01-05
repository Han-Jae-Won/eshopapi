/**
 * [KShopping] version [1.0.0]
 *
 *  Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 *  This is a proprietary software of kth corp, and you may not use this file except in
 *  compliance with license agreement with kth corp. Any redistribution or use of this
 *  software, with or without modification shall be strictly prohibited without prior written
 *  approval of kth corp, and the copyright notice above does not evidence any actual or
 *  intended publication of such software.
 *
 */

package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.alliance.util.CodeConstants;
import com.kth.nkshop.emc.common.alliance.util.ConvertUtil;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.PgConstants;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.*;
import com.kth.nkshop.emtc.cstord.api.service.AllianceClaimService;
import com.kth.nkshop.emtc.cstord.api.service.AllianceCsService;
import com.kth.nkshop.emtc.cstord.api.service.AllianceMemberService;
import com.kth.nkshop.emtc.domain.alliance.*;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliveryDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.SpFulInvcStsCnlVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.*;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeProductSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliveryFeeSVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * [class 설명] 
 *
 * @author seo9093
 * @since 2019. 5. 10.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 10.    seo9093        최초작성
 *      </pre>
 */
@Service
public class AllianceClaimServiceImpl implements AllianceClaimService {
    
    private static final Logger logger = LoggerFactory.getLogger(AllianceClaimService.class);

    @Autowired
    private Aes256Cipher cipher;

    @Autowired
    private AllianceCsService allianceCsService;

    @Autowired
    private AllianceMemberService memberService;

    @Autowired
    private DeliveryFeeServiceImpl deliveryFeeService;

    @Autowired
    private SimpleMypageServiceImpl simpleMypageService;

    @Autowired
    private MypagePayServiceImpl mypagePayService;

    @Autowired
    private AllianceOrderMapper allianceOrderMapper;

    @Autowired
    private AllianceReturnMapper allianceReturnMapper;

    @Autowired
    private AllianceCancelMapper allianceCancelMapper;

    @Autowired
    private OrderPayMapper orderPayMapper;

    @Autowired
    private MypageOrderMapper mypageOrderMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
	private DeliveryFeeMapper deliveryFeeMapper;
    
    @Autowired
    private MypageClaimMapper mypageClaimMapper;
    
    @Autowired
    private PgMidInfoMapper pgMidInfoMapper;

    @Autowired
    private MypageMapper mypageMapper;

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public AllianceOrderClaimRVO cancelOrder(String orderId, AllianceOrderClaimSVO claimRequest, HttpServletRequest request) throws RestException {
        AllianceOrderClaimRVO rvo = new AllianceOrderClaimRVO();
        String alliance = claimRequest.getAlliance();

        // 1. 취소 검증
        logger.info("=============== 1. 취소 검증 시작 ===========================");
        Map<String, Object> validateResult = this.validateCancel(orderId, claimRequest, request);

        if (!"200".equals(validateResult.get("code"))) {
            rvo.setResult((String) validateResult.get("result"));
            rvo.setCode((String) validateResult.get("code"));
            rvo.setMessage((String) validateResult.get("message"));
            return rvo;
        }
        logger.info("취소 검증 완료");

        String cstId = (String) validateResult.get("cstId");
        String cstDlvAddrId = (String) validateResult.get("cstDlvAddrId");

        Map<String, Object> cancelResult = this.processCancel(orderId, cstId, cstDlvAddrId, claimRequest, request);

        rvo.setResult((String) cancelResult.get("result"));
        rvo.setCode((String) cancelResult.get("code"));
        rvo.setMessage((String) cancelResult.get("message"));

        if ("200".equals(cancelResult.get("code"))) {
            rvo.setCancelSeqList((List<AllianceOrderClaimRVO.Cancel>) cancelResult.get("cancelSeqList"));
        } else {
            // RollBack 처리
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();

            // 409 출고전 취소
            if("409".equals(cancelResult.get("code"))) {
                // 출고전취소 접수중인지 체크
                if (allianceOrderMapper.selectCancelBeforeShipment(alliance, orderId) < 1) {

                    // CS 입력
                    AllianceSaveSrSVO srSVO = new AllianceSaveSrSVO();
                    Map<String, Object> custHpMap = memberService.getReceiverHp(cstId);
                    if(null != custHpMap && 0 < custHpMap.size()) {
                        srSVO.setPhoneNo1(String.valueOf(custHpMap.get("RECEIVER_HP1")));
                        srSVO.setPhoneNo2(String.valueOf(custHpMap.get("RECEIVER_HP2")));
                        srSVO.setPhoneNo3(String.valueOf(custHpMap.get("RECEIVER_HP3")));
                    }

                    StringBuilder csContents = new StringBuilder();
                    csContents.append("[응대 불필요]");
                    csContents.append("\nK쇼핑 주문번호 : ").append(orderId);

                    csContents.append("\n\n출고전취소 주문입니다.");

                    srSVO.setContent(csContents.toString());

                    List<AllianceSrOrderSVO> srOrderList = new ArrayList<>();
                    for (AllianceClaimProductSVO claimProduct : claimRequest.getClaimProductList()) {
                        AllianceSrOrderSVO srOrder = new AllianceSrOrderSVO();
                        srOrder.setPrdId(claimProduct.getProductId());
                        srOrder.setUntPrdId(claimProduct.getUnitProductId());
                        srOrderList.add(srOrder);
                    }

                    srSVO.setOrdId(orderId);
                    srSVO.setCstId(cstId);
                    srSVO.setSrMclsId(CodeConstants.Alliance.fromCode(alliance).getPreShipmentReturnMclsId());
                    srSVO.setSrSclsId(CodeConstants.Alliance.fromCode(alliance).getPreShipmentReturnSclsId());
                    srSVO.setOrderList(srOrderList);
                    allianceCsService.createSrInfo(srSVO, request);
                } else {
                    AllianceSaveSrSVO srSVO = new AllianceSaveSrSVO();

                    StringBuilder csContents = new StringBuilder();
                    csContents.append("[응대 불필요]");
                    csContents.append("\nK쇼핑 주문번호").append(orderId);

                    srSVO.setContent(csContents.toString());

                    List<AllianceSrOrderSVO> srOrderList = new ArrayList<>();
                    for(AllianceClaimProductSVO claimProduct : claimRequest.getClaimProductList()) {
                        AllianceSrOrderSVO srOrder = new AllianceSrOrderSVO();
                        srOrder.setPrdId(claimProduct.getProductId());
                        srOrder.setUntPrdId(claimProduct.getUnitProductId());
                        srOrderList.add(srOrder);
                    }

                    srSVO.setOrdId(orderId);
                    srSVO.setCstId(cstId);
                    srSVO.setSrMclsId(CodeConstants.Alliance.fromCode(alliance).getCancelFailMclsId());
                    srSVO.setSrSclsId(CodeConstants.Alliance.fromCode(alliance).getCancelFailSclsId());
                    srSVO.setOrderList(srOrderList);
                    allianceCsService.createSrInfo(srSVO, request);
                }
            }
        }

        return rvo;
    }

    public Map<String, Object> validateCancel (String orderId, AllianceOrderClaimSVO claimRequest, HttpServletRequest request) {
        Map<String, Object> resultMap = new HashMap<>();

        String alliance = claimRequest.getAlliance();

        String cstId = allianceOrderMapper.getCustNoForOrderNo(orderId);

        if (StringUtil.isEmpty(cstId)) {
            AllianceSaveSrSVO srSVO = new AllianceSaveSrSVO();
            srSVO.setContent("결제취소/반품에 필요한 고객번호가 확인되지 않습니다.");

            List<AllianceSrOrderSVO> srOrderList = new ArrayList<>();
            for(AllianceClaimProductSVO claimProduct : claimRequest.getClaimProductList()) {
                AllianceSrOrderSVO srOrder = new AllianceSrOrderSVO();
                srOrder.setPrdId(claimProduct.getProductId());
                srOrder.setUntPrdId(claimProduct.getUnitProductId());
                srOrderList.add(srOrder);
            }

            srSVO.setOrdId(orderId);
            srSVO.setCstId(cstId);
            srSVO.setSrMclsId(CodeConstants.Alliance.fromCode(alliance).getCancelFailMclsId());
            srSVO.setSrSclsId(CodeConstants.Alliance.fromCode(alliance).getCancelFailSclsId());
            srSVO.setOrderList(srOrderList);
            allianceCsService.createSrInfo(srSVO, request);

            resultMap.put("code", "404");
            resultMap.put("result", "fail");
            resultMap.put("message", "결제 취소/반품에 필요한 고객번호가 확인되지 않습니다.");
            return resultMap;
        }

        Map<String, Object> receiverSeqMap = allianceOrderMapper.getReceiverSeqInfo(cstId, orderId);
        if(receiverSeqMap == null || receiverSeqMap.get("receiverSeq") == null) {
            resultMap.put("code", "404");
            resultMap.put("result", "fail");
            resultMap.put("message", "결제 취소/반품에 필요한 고객 배송지가 확인되지 않습니다.");
            return resultMap;
        }

        // 이미 제휴에서 취소처리되었다는 말이므로 배송중인지 여부 조회해서 배송중이면 더 진행하지 않고 SMS발송 및 CS 등록.
        if(claimRequest.isClaimCompleted()){
            if(allianceOrderMapper.getShipCnt(orderId) > 0){
                try {
                    // CS 입력
                    AllianceSaveSrSVO srSVO = new AllianceSaveSrSVO();
                    Map<String, Object> custHpMap = memberService.getReceiverHp(cstId);
                    if(null != custHpMap && 0 < custHpMap.size()) {
                        srSVO.setPhoneNo1(String.valueOf(custHpMap.get("RECEIVER_HP1")));
                        srSVO.setPhoneNo2(String.valueOf(custHpMap.get("RECEIVER_HP2")));
                        srSVO.setPhoneNo3(String.valueOf(custHpMap.get("RECEIVER_HP3")));
                    }

                    StringBuilder csContents = new StringBuilder();
                    csContents.append("[응대 불필요]");
                    csContents.append("\nK쇼핑 주문번호 : ").append(orderId);

                    List<Map<String, Object>> productNameList = allianceOrderMapper.getOrderGoodsName(orderId);
                    if (productNameList != null && 0 < productNameList.size()) {
                        String productName = "";
                        String productNameVal = String.valueOf(productNameList.get(0).get("mobileGoodsName"));
                        String goodsPrice = String.valueOf(productNameList.get(0).get("salePrice"));

                        if (productNameList.size() > 1) {
                            productName = productNameVal + " 외 " + String.valueOf(productNameList.get(0).get("goodsCnt")) + "건";
                        } else {
                            productName = productNameVal;
                        }

                        csContents.append("\n주문 상품명 : ").append(productName);
                        csContents.append("\n주문 상품 가격 : ").append(goodsPrice);
                    }

                    if(!"MADLAN".equals(alliance)) {
                        csContents.append("\n\n위 상품이 선 환불 되었습니다.");
                    }

                    srSVO.setContent(csContents.toString());

                    List<AllianceSrOrderSVO> srOrderList = new ArrayList<>();
                    for(AllianceClaimProductSVO claimProduct : claimRequest.getClaimProductList()) {
                        AllianceSrOrderSVO srOrder = new AllianceSrOrderSVO();
                        srOrder.setPrdId(claimProduct.getProductId());
                        srOrder.setUntPrdId(claimProduct.getUnitProductId());
                        srOrderList.add(srOrder);
                    }

                    srSVO.setOrdId(orderId);
                    srSVO.setCstId(cstId);
                    srSVO.setSrMclsId(CodeConstants.Alliance.fromCode(alliance).getCancelFailMclsId());
                    srSVO.setSrSclsId(CodeConstants.Alliance.fromCode(alliance).getCancelFailSclsId());
                    srSVO.setOrderList(srOrderList);
                    allianceCsService.createSrInfo(srSVO, request);

                    resultMap.put("code", "422");
                    resultMap.put("result", "fail");
                    resultMap.put("message", "이미 출고되었습니다 - 출고전반품 - 담당자 SMS발송 및 CS등록");
                    return resultMap;
                } catch (Exception e) {
                    resultMap.put("code", "500");
                    resultMap.put("result", "fail");
                    resultMap.put("message", "이미 출고되었습니다 - 출고전반품 - 담당자 SMS발송 및 CS등록중 에러 발생" + e.toString());
                    return resultMap;
                }
            }
        }

        resultMap.put("code", "200");
        resultMap.put("result", "success");
        resultMap.put("message", "정상 처리되었습니다.");
        resultMap.put("cstId", cstId);
        resultMap.put("cstDlvAddrId", receiverSeqMap.get("receiverSeq"));
        return resultMap;
    }

    public Map<String, Object> processCancel(String orderNo, String cstId, String cstDlvAddrId, AllianceOrderClaimSVO claimRequest, HttpServletRequest request) throws RestException {
        Map<String, Object> resultMap = new HashMap<>();
        List<AllianceOrderClaimRVO.Cancel> cancelSeqList = new ArrayList<>();

        MypageOrderClaimSVO svo = new MypageOrderClaimSVO();

        String alliance = claimRequest.getAlliance();

        String insertId = CodeConstants.CODE_CUSTOMER_MEDIATYPE;
        List<AllianceClaimProductSVO> claimProductList = claimRequest.getClaimProductList();
        
        svo.setOrdId(orderNo);
        svo.setCstId(cstId);
        svo.setInstprId(insertId);
        
        if(claimProductList != null && claimProductList.size() > 0) {
            List<MypageOrderClaimProductSVO> prdSvo = new ArrayList<>();
            for(AllianceClaimProductSVO claimProduct : claimProductList) {
                MypageOrderClaimProductSVO prdVo = new MypageOrderClaimProductSVO();
                prdVo.setOrdId(orderNo);
                prdVo.setOrdSeq(claimProduct.getOrderSeq());
                prdVo.setPrdId(claimProduct.getProductId());
                prdVo.setCnlQty(claimProduct.getClaimQty());
                prdVo.setCsClsCdVal(CodeConstants.CODE_CANCELCODE);
                prdVo.setCstDlvAddrId(cstDlvAddrId);
                prdSvo.add(prdVo);
            }
            svo.setProductList(prdSvo);
        }
        
        MypageOrderDetailSVO dtlSvo = new MypageOrderDetailSVO();
        dtlSvo.setOrdId(svo.getOrdId());
        dtlSvo.setCstId(svo.getCstId());
        dtlSvo.setPayStsCd("20");
        
        // 주문상세정보 조회
        MypageOrderRVO ordDetail = getOrderDetail(dtlSvo);

        // 처리시스템구분코드
        String hngSysTpCs = "";
        
        // 접수방법구분코드
        String acpWayTpCd = "07";
        
        svo.setInstprId(CodeConstants.CODE_CUSTOMER_MEDIATYPE);
        
        // 주문 상품 목록
        List<MypageOrderProductRVO> ordPrdList = ordDetail.getProductList();
        // 주문 상품할인 목록
        List<MypageOrderDsnRVO> dsnList = ordDetail.getDsnList();
        // 주문 결제상세 목록
        List<MypageOrderPayRVO> payList = ordDetail.getPayList();
        // 결제취소 목록
        List<MypageOrderPayRVO> cnlPayList = new ArrayList<MypageOrderPayRVO>();
        // 주문 취소 목록
        List<MypageOrderClaimProductSVO> cnlPrdList = svo.getProductList();
        
        // 주문금액
        BigDecimal ordAmt = BigDecimal.ZERO;
        // 차감금액
        BigDecimal cnlAmt = BigDecimal.ZERO;
        // 차감할인금액
        BigDecimal cnlDsnAmt = BigDecimal.ZERO;
        // 총잔여금액
        BigDecimal totalRmAmt = BigDecimal.ZERO;
        // 총취소금액
        BigDecimal totalCnlAmt = BigDecimal.ZERO;
        // 총취소할인금액
        BigDecimal totalCnlDsnAmt = BigDecimal.ZERO;
        // 취소수량
        BigDecimal cnlQty = BigDecimal.ZERO;
        // 잔여수량
        BigDecimal rmQty = BigDecimal.ZERO;

        // 취소 가능수량이 없을경우
        if(null == ordPrdList || ordPrdList.size() == 0) {
            resultMap.put("code", "422");
            resultMap.put("result", "fail");
            resultMap.put("message", "취소가능 수량이 없습니다.");
            return resultMap;
        }

        // 주문 유효성 검사 시작
        for (MypageOrderProductRVO ordPrd : ordPrdList) {
            for (MypageOrderClaimProductSVO cnlPrd : cnlPrdList) {
                if (cnlPrd.getOrdSeq().equals(ordPrd.getOrdSeq()) && cnlPrd.getOrdId().equals(ordPrd.getOrdId())) {
                    logger.info("ALLIANCE-CANCEL 취소 상품ID >> {}, ordPrd >> {}" , ordPrd.getPrdId(), ConvertUtil.objectToJson(ordPrd));
                    
                    //상품번호가 같지 않을경우
                    if(!cnlPrd.getPrdId().equals(ordPrd.getPrdId())) {
                        resultMap.put("code", "422");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "상품번호가 다릅니다.(k쇼핑상품번호(k쇼핑) - " + ordPrd.getPrdId() + ", k쇼핑상품번호(제휴요청) - " + cnlPrd.getPrdId() + ")");
                        return resultMap;
                    }
                    
                    //잔여수량보다 취소수량이 더 큰경우
                    if(ordPrd.getRmQty() < cnlPrd.getCnlQty()) {
                        resultMap.put("code", "422");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "취소수량이 취소가능수량보다 많습니다.");
                        return resultMap;
                    }
                    
                    // 취소 가능상태인지 확인
                    if (!"10".equals(ordPrd.getOrdStsCd()) && !"20".equals(ordPrd.getOrdStsCd())
                            && !"25".equals(ordPrd.getOrdStsCd()) && !"30".equals(ordPrd.getOrdStsCd())) {
                        resultMap.put("code", "422");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "취소 불가 상태입니다.");
                        return resultMap;
                    }
                    
                    cnlPrd.setAcpWayTpCd(acpWayTpCd);

                    // 출고전취소(SR등록 20191010)
                    if ("30".equals(ordPrd.getOrdStsCd())) {
                        resultMap.put("code", "409");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "이미 출고되었습니다 - 출고전취소 - CS등록");
                        return resultMap;
                    } else {
                        //업체지시시 운송장 상태 변경 프로시저 호출
                        if ("25".equals(ordPrd.getOrdStsCd())) {
                            SpFulInvcStsCnlVO vo = new SpFulInvcStsCnlVO();
                            vo.setOrdId(cnlPrd.getOrdId());
                            vo.setOrdSeq(cnlPrd.getOrdSeq());
                            vo.setOrdCnlQty(cnlPrd.getCnlQty());
                            vo.setUserId(svo.getInstprId());
                            
                            mypageOrderMapper.callSpFulInvcStsCnl(vo);
                            
                            if (!"00000".equals(vo.getOutResultCode())) {
                                throw new RestException(HttpStatus.BAD_REQUEST, "운송장 상태 변경 프로시저 오류");
                            }
                        }
                        
                        // 주문취소
                        cnlPrd.setOrdClsfCd("10");
                        
                        // 전체취소
                        if (cnlPrd.getCnlQty() == ordPrd.getRmQty()) {
                            // 주문상태코드 "90"
                            cnlPrd.setOrdStsCd("90");
                        }
                        
                        // 할인정보리스트
                        cnlQty = BigDecimal.valueOf(cnlPrd.getCnlQty());
                        rmQty = BigDecimal.valueOf(ordPrd.getRmQty());
                        totalRmAmt = ordPrd.getTotalRmAmt();
                        cnlDsnAmt = BigDecimal.ZERO;
                            
                        ordAmt = (ordPrd.getOrdAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), 4, BigDecimal.ROUND_FLOOR).multiply(cnlQty)).setScale(0, BigDecimal.ROUND_UP);

                        logger.info("ALLIANCE-CANCEL ordAmt : ordPrd.getOrdAmt()(1) : {}", ordPrd.getOrdAmt());
                        logger.info("ALLIANCE-CANCEL ordAmt :cnlQty(1) : {}", cnlQty);
                        logger.info("ALLIANCE-CANCEL ordAmt : (ordPrd.getOrdQty() : {}", (ordPrd.getOrdQty()));
                        for (MypageOrderDsnRVO dsn : dsnList) {
                            if (cnlPrd.getOrdSeq().equals(dsn.getOrdSeq()) && ("30".equals(dsn.getOfrClsClsfCd())
                                    || "40".equals(dsn.getOfrClsClsfCd()) || "50".equals(dsn.getOfrClsClsfCd())
                                    || "70".equals(dsn.getOfrClsClsfCd()) || "80".equals(dsn.getOfrClsClsfCd()))) {
                                if ("50".equals(dsn.getOfrClsClsfCd()) && rmQty.compareTo(cnlQty) == 0) {
                                    cnlDsnAmt = cnlDsnAmt.add(dsn.getDsnAmt());
                                    logger.info("ALLIANCE-CANCEL ordAmt : cnlDsnAmt(1) : {}", cnlDsnAmt);
                                    logger.info("ALLIANCE-CANCEL ordAmt : dsn.getDsnAmt()(1) : {}", dsn.getDsnAmt());
                                }else {
                                    cnlDsnAmt = cnlDsnAmt.add(dsn.getDsnAmt().multiply(cnlQty));
                                    logger.info("ALLIANCE-CANCEL ordAmt : cnlDsnAmt(1) : {}", cnlDsnAmt);
                                    logger.info("ALLIANCE-CANCEL ordAmt : dsn.getDsnAmt()(1) : {}", dsn.getDsnAmt());
                                    logger.info("ALLIANCE-CANCEL ordAmt : dsn.cnlQty()(1) : {}", cnlQty);
                                }
                            }
                        }

                        cnlAmt = ordAmt.subtract(cnlDsnAmt);
                        logger.info("ALLIANCE-CANCEL ordAmt : ordAmt(1) : {}", ordAmt);
                        logger.info("ALLIANCE-CANCEL ordAmt : cnlDsnAmt(1) : {}", cnlDsnAmt);

                        cnlPrd.setCnlAmt(cnlAmt);
                        cnlPrd.setCnlDsnAmt(cnlDsnAmt);
                        cnlPrd.setCstId(svo.getCstId());
                        cnlPrd.setInstprId(svo.getInstprId());

                        totalCnlAmt = totalCnlAmt.add(cnlAmt);
                        logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(1) : {}", totalCnlAmt);
                        totalCnlDsnAmt = totalCnlDsnAmt.add(cnlDsnAmt);

                        // 배송비조회하기 위해 set
                        ordPrd.setRmQty(ordPrd.getRmQty() - cnlPrd.getCnlQty());
                        ordPrd.setTotalRmAmt(totalRmAmt.subtract(cnlAmt));

                        String cancelSeq = mypageOrderMapper.selectOrdCnlSeq(cnlPrd);
                        cnlPrd.setOrdCnlSeq(cancelSeq);

                        AllianceOrderClaimRVO.Cancel cancelSeqInfo = new AllianceOrderClaimRVO.Cancel();
                        cancelSeqInfo.setOrderSeq(cnlPrd.getOrdSeq());
                        cancelSeqInfo.setCancelSeq(cancelSeq);
                        cancelSeqList.add(cancelSeqInfo);

                        // ORD_ORD_CNL_H[주문취소이력] insert
                        mypageOrderMapper.insertOrderCancelHistory(cnlPrd);
                        
                        // ORD_ORD_BSC_D[주문기본상세] update
                        mypageOrderMapper.updateOrderBaseDetail(cnlPrd);

                        // 사은품포함여부
                        if ("Y".equals(ordPrd.getGfInclYn())) {
                            List<MypageOrderProductRVO> gfList = ordPrd.getGfList();
                            MypageOrderClaimProductSVO gfCnlSvo = null;
                            for (MypageOrderProductRVO gf : gfList) {
                                // 사은품 출고전취소 주문기본상세 신규 생성
                                gfCnlSvo = new MypageOrderClaimProductSVO();
                                gfCnlSvo.setOrdId(gf.getOrdId());
                                gfCnlSvo.setOrdSeq(gf.getOrdSeq());
                                gfCnlSvo.setOrdClsfCd(cnlPrd.getOrdClsfCd());
                                gfCnlSvo.setCnlQty(cnlPrd.getCnlQty());
                                gfCnlSvo.setCnlAmt(BigDecimal.ZERO);
                                gfCnlSvo.setCnlDsnAmt(BigDecimal.ZERO);
                                gfCnlSvo.setCsClsCdVal(cnlPrd.getCsClsCdVal());
                                gfCnlSvo.setAcpWayTpCd(acpWayTpCd);
                                gfCnlSvo.setInstprId(svo.getInstprId());

                                gfCnlSvo.setOrdCnlSeq(mypageOrderMapper.selectOrdCnlSeq(gfCnlSvo));
                                
                                //업체지시시 운송장 상태 변경 프로시저 호출
                                if ("25".equals(ordPrd.getOrdStsCd())) {
                                    SpFulInvcStsCnlVO vo = new SpFulInvcStsCnlVO();
                                    vo.setOrdId(gf.getOrdId());
                                    vo.setOrdSeq(gf.getOrdSeq());
                                    vo.setOrdCnlQty(cnlPrd.getCnlQty());
                                    vo.setUserId(svo.getInstprId());
                                    
                                    mypageOrderMapper.callSpFulInvcStsCnl(vo);
                                    
                                    if (!"00000".equals(vo.getOutResultCode())) {
                                        throw new RestException(HttpStatus.BAD_REQUEST, "사은품 운송장 상태 변경 프로시저 오류");
                                    }
                                }
                                
                                // ORD_ORD_CNL_H[주문취소이력] 사은품취소 insert
                                mypageOrderMapper.insertOrderCancelHistory(gfCnlSvo);
                                
                                // ORD_ORD_PRD_D[주문상품상세] 취소수량 update
                                mypageOrderMapper.updateOrderProductDetail(gfCnlSvo);
                                
                                gfCnlSvo.setInvcId(gf.getInvcId());
                                gfCnlSvo.setOrdStockHngTpCd("130");

                                // ORD_ORD_STOCK_D[주문재고상세] 취소수량 insert
                                mypageOrderMapper.insertOrderStockDetail(gfCnlSvo);
                            }

                            // ORD_ORD_BSC_D[주문기본상세] 사은품취소 update
                            mypageOrderMapper.updateGiftCancel(cnlPrd);
                        }

                        // ORD_ORD_PRD_D[주문상품상세] 취소수량 update
                        mypageOrderMapper.updateOrderProductDetail(cnlPrd);

                        cnlPrd.setInvcId(ordPrd.getInvcId());
                        cnlPrd.setOrdStockHngTpCd("130");

                        // ORD_ORD_STOCK_D[주문재고상세] 취소수량 insert
                        mypageOrderMapper.insertOrderStockDetail(cnlPrd);
                    }

                    ordPrd.setOrdStsCdNm("주문취소");
                }
            }
        }

        // 배송비 조회 목록
        List<DeliveryFeeSVO> deliveryFeeSVOS = new ArrayList<>();

        for (MypageOrderProductRVO ordPrd : ordPrdList) {
            if (ordPrd.getRmQty() > 0) {
                // 배송비조회 취소상품목록
                DeliveryFeeProductSVO deliveryFeeProductSVO = new DeliveryFeeProductSVO();
                deliveryFeeProductSVO.setPrdId(ordPrd.getPrdId());
                deliveryFeeProductSVO.setUntSeq(ordPrd.getUntSeq());
                deliveryFeeProductSVO.setOrdQty(ordPrd.getRmQty());
                deliveryFeeProductSVO.setOrdAmt(ordPrd.getTotalRmAmt());

                DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO(); // 배송 주소 세팅
                deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(ordPrd.getCstDlvAddrId()));
                List<DeliveryFeeProductSVO> temp = new ArrayList<>();
                temp.add(deliveryFeeProductSVO);
                deliveryFeeSVO.setProductSVOList(temp);
                deliveryFeeSVOS.add(deliveryFeeSVO);
            }
        }

        // 배송비 조회
        BigDecimal afTotalDlvf = BigDecimal.ZERO; // 변경된 전체 배송비

        List<OrderDeliveryFeeSVO> orgDeliveryFeeSVOS = mypageOrderMapper.selectOrderDeliveryFeeList(svo);

        List<OrderDeliveryFeeSVO> afDeliveryFeeSVOS = new ArrayList<>();

        if (deliveryFeeSVOS.size() == 0) {
            if (ordDetail.getTotalDlvfAmt().compareTo(BigDecimal.ZERO) != 0) {
                afTotalDlvf = ordDetail.getTotalDlvfAmt();

                // 전체 취소일 경우 배송비 취소
                totalCnlAmt = totalCnlAmt.add(afTotalDlvf);
                logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(2) : {}", totalCnlAmt);
                for (OrderDeliveryFeeSVO orgDeliveryFeeSVO : orgDeliveryFeeSVOS) {
                    orgDeliveryFeeSVO.setInstprId(svo.getInstprId());
                    // ORD_ORD_DLVF_D[주문배송비상세] 배송비 취소 insert
                    mypageOrderMapper.insertOrderDeliveryFeeCancel(orgDeliveryFeeSVO);
                }
            }
            logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
            logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
        } else {
            logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
            OrderDeliveryFeeSVO deliveryFee = new OrderDeliveryFeeSVO();
            SimpleDateFormat fm = new SimpleDateFormat("yyyyMMddHHmmss");
            for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
                deliveryFeeSVO.setOrgOrdDtm(fm.format(ordDetail.getOrdDtm())); //원주문일시의 배송비데이터로 조회
                deliveryFeeSVO.setOrdId(ordDetail.getOrdId());  //원주문번호로 배송비일련번호 조회
                List<DeliveryFeeRVO> deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO); // 배송비 조회
                for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
                    if ((deliveryFeeRVO.getRowspan() < 2 || deliveryFeeRVO.getRowspan() == deliveryFeeRVO.getRowRn()) && deliveryFeeRVO.getSubSumDlvf().compareTo(BigDecimal.ZERO) > 0) {
                        afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());

                        deliveryFee = new OrderDeliveryFeeSVO();
                        deliveryFee.setOrdId(svo.getOrdId());
                        deliveryFee.setCstDlvAddrId(deliveryFeeSVO.getCstDlvAddrId());
                        deliveryFee.setDlrId(deliveryFeeRVO.getDlrId());
                        deliveryFee.setDlvPnpTpCd(deliveryFeeRVO.getDlvPnpTpCd());
                        deliveryFee.setDlvfAmt(deliveryFeeRVO.getSubSumDlvf().toString());
                        deliveryFee.setInstprId(svo.getInstprId());
                        deliveryFee.setMdfprId(svo.getInstprId());
                        afDeliveryFeeSVOS.add(deliveryFee);
                        logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                    }
                    logger.info("ALLIANCE-CANCEL cancel : deliveryFeeRVO : {}", deliveryFeeRVO.toString());
                    logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                }
                logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
            }

            logger.info("ALLIANCE-CANCEL cancel : {} / {}", ordDetail.getTotalDlvfAmt(), afTotalDlvf);
            logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
            if (ordDetail.getTotalDlvfAmt().compareTo(afTotalDlvf) != 0) {
                logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);

                List<OrderDeliveryFeeSVO> newDlvfList = new ArrayList<>();
                List<OrderDeliveryFeeSVO> cnlDlvfList = new ArrayList<>();
                boolean isCheck = true;

                logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                //신규부여 배송비
                for (OrderDeliveryFeeSVO afDlvfSVO : afDeliveryFeeSVOS) {
                    isCheck = true;

                    logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                    for (OrderDeliveryFeeSVO orgDlvfSVO : orgDeliveryFeeSVOS) {
                        if (orgDlvfSVO.getCstDlvAddrId().equals(afDlvfSVO.getCstDlvAddrId())
                            && orgDlvfSVO.getDlrId().equals(afDlvfSVO.getDlrId())
                            && orgDlvfSVO.getDlvfAmt().compareTo(afDlvfSVO.getDlvfAmt()) == 0) {
                            isCheck = false;
                            logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                        }
                    }

                    logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                    if (isCheck) {
                        newDlvfList.add(afDlvfSVO);
                        logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                    }
                }
                logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);

                //취소 배송비
                for (OrderDeliveryFeeSVO orgDlvfSVO : orgDeliveryFeeSVOS) {
                    isCheck = true;
                    logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);

                    for (OrderDeliveryFeeSVO afDlvfSVO : afDeliveryFeeSVOS) {
                        if (orgDlvfSVO.getCstDlvAddrId().equals(afDlvfSVO.getCstDlvAddrId())
                            && orgDlvfSVO.getDlrId().equals(afDlvfSVO.getDlrId())
                            && orgDlvfSVO.getDlvfAmt().compareTo(afDlvfSVO.getDlvfAmt()) == 0) {
                            isCheck = false;
                        }
                    }

                    if (isCheck) {
                        cnlDlvfList.add(orgDlvfSVO);
                    }
                }
                logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);

                for (OrderDeliveryFeeSVO cnlDlvfSVO : cnlDlvfList) {
                    cnlDlvfSVO.setInstprId(svo.getInstprId());
                    // ORD_ORD_DLVF_D[주문배송비상세] 배송비 취소 insert
                    mypageOrderMapper.insertOrderDeliveryFeeCancel(cnlDlvfSVO);
                }

                logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                for (OrderDeliveryFeeSVO newDlvfSVO : newDlvfList) {
                    // ORD_ORD_DLVF_D[주문배송비상세] 배송비  insert
                    orderPayMapper.insertOrderDeliveryFee(newDlvfSVO);
                }
                logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);

                totalCnlAmt = totalCnlAmt.subtract(afTotalDlvf.subtract(ordDetail.getTotalDlvfAmt()));
                logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
            }
        }

        payList = ordDetail.getPayList();

        // 결제상세 정렬
        Collections.sort(payList, new Comparator<MypageOrderPayRVO>() {
            @Override
            public int compare(MypageOrderPayRVO o1, MypageOrderPayRVO o2) {
                if (Integer.parseInt(o1.getPayMnsCtlId()) > Integer.parseInt(o2.getPayMnsCtlId())) {
                    return 1;
                } else if (Integer.parseInt(o1.getPayMnsCtlId()) < Integer.parseInt(o2.getPayMnsCtlId())) {
                    return -1;
                } else {
                    return 0;
                }
            }
        });

        // 현금영수증 취소 여부
        boolean isCashReceipts = false;

        // 결제취소
        for (MypageOrderPayRVO pay : payList) {

            if (totalCnlAmt.compareTo(BigDecimal.ZERO) == 0) {
                break;
            }

            if ("N".equals(pay.getCnlYn()) && pay.getRfnPssAmt().compareTo(BigDecimal.ZERO) > 0) {
                if ("02".equals(pay.getPayMnsCtlId())) {
                    if ("10".equals(pay.getPayStsCd())) {
                        if (pay.getClaimAmt().compareTo(totalCnlAmt) <= 0) {
                            pay.setBlanceAmt(pay.getClaimAmt());
                            pay.setRfnPssAmt(pay.getClaimAmt());
                            totalCnlAmt = totalCnlAmt.subtract(pay.getClaimAmt());
                            logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(4) : {}", totalCnlAmt);
                        }else {
                            throw new RestException(HttpStatus.BAD_REQUEST, "부분취소 불가 오류");
                        }
                    }else {
                        if (StringUtils.isEmpty(svo.getAcnNo()) || StringUtils.isEmpty(svo.getBnId())) {
                            throw new RestException(HttpStatus.BAD_REQUEST, "환불계좌정보 누락 오류");
                        }

                        if (pay.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
                            pay.setBlanceAmt(pay.getRfnPssAmt());
                            totalCnlAmt = totalCnlAmt.subtract(pay.getRfnPssAmt());
                            logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(5) : {}", totalCnlAmt);
                        } else if (pay.getRfnPssAmt().compareTo(totalCnlAmt) > 0) {
                            pay.setBlanceAmt(totalCnlAmt);
                            totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
                            logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(6) : {}", totalCnlAmt);
                        }
                    }
                }else {
                    if (pay.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
                        pay.setBlanceAmt(pay.getRfnPssAmt());
                        totalCnlAmt = totalCnlAmt.subtract(pay.getRfnPssAmt());
                        logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(7) : {}", totalCnlAmt);
                    } else if (pay.getRfnPssAmt().compareTo(totalCnlAmt) > 0 && "Y".equals(pay.getParCnlPssYn())) {
                        pay.setBlanceAmt(totalCnlAmt);
                        totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
                        logger.info("ALLIANCE-CANCEL cancel : totalCnlAmt(8) : {}", totalCnlAmt);
                    }
                }
            }

            if (pay.getBlanceAmt() != null && pay.getBlanceAmt().compareTo(BigDecimal.ZERO) > 0) {
                if (PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pay.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_BANK.equals(pay.getPayMnsCtlId())) {
                    isCashReceipts = true;
                }
                pay.setCncrId(svo.getCstId());
                pay.setInstprId(svo.getInstprId());
                pay.setMdfprId(svo.getInstprId());
                pay.setHngSysTpCd(hngSysTpCs);
                cnlPayList.add(pay);
            }
        }

        if (cnlPayList.size() > 0 && totalCnlAmt.compareTo(BigDecimal.ZERO) == 0) {
            MypageOrderRefundSVO mypageOrderRefundSVO = null;
            if (!"".equals(svo.getAcnNo()) && !"".equals(svo.getBnId())) {
                mypageOrderRefundSVO = new MypageOrderRefundSVO();
                mypageOrderRefundSVO.setCstId(svo.getCstId());
                mypageOrderRefundSVO.setOrgOrdId(svo.getOrdId());
                mypageOrderRefundSVO.setPayMnsCtlId("52");
                mypageOrderRefundSVO.setCsClsCdVal(cnlPrdList.get(0).getCsClsCdVal());
                mypageOrderRefundSVO.setBnId(svo.getBnId());
                mypageOrderRefundSVO.setBnNm(svo.getBnNm());
                mypageOrderRefundSVO.setRfnAcnNo(cipher.encrypt(svo.getAcnNo()));
                mypageOrderRefundSVO.setAcchNm(svo.getAcchNm());
                mypageOrderRefundSVO.setInstprId(svo.getInstprId());
                mypageOrderRefundSVO.setMdfprId(svo.getInstprId());
            }
            mypagePayService.setPayCancel(cnlPayList, mypageOrderRefundSVO);//취소환불처리
        } else {
            logger.info("ALLIANCE-CANCEL "+orderNo + " totalCnlAmt >>> " + totalCnlAmt);
            throw new RestException(HttpStatus.BAD_REQUEST, "환불 금액이  올바르지 않습니다.");
        }

        List<String> list = allianceOrderMapper.selectCanceldtOrderWSeq(orderNo);
        String orderWSeqs = "";
        
        for(String orderWSeq : list) {
            if("".equals(orderWSeqs)){
                orderWSeqs = orderWSeq;
            }else{
                orderWSeqs = orderWSeqs + "|" + orderWSeq;
            }
        }
        
        resultMap.put("code", "200");
        resultMap.put("result", "success");
        resultMap.put("message", "결제 취소에 성공하였습니다.");
        resultMap.put("cancelSeqList", cancelSeqList);

        return resultMap;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public AllianceOrderClaimRVO returnOrder(String orderId, AllianceOrderClaimSVO claimRequest, HttpServletRequest request) throws RestException {
        AllianceOrderClaimRVO rvo = new AllianceOrderClaimRVO();
        String alliance = claimRequest.getAlliance();

        String addr = claimRequest.getAddr1();

        // 1. 반품 검증
        logger.info("=============== 1. 반품 검증 시작 ===========================");
        Map<String, Object> validateResult = this.validateReturn(orderId, claimRequest, request);
        String cstId = (String) validateResult.get("cstId");

        Map<String, Object> returnResult = null;
        if ("200".equals(validateResult.get("code"))) {

            // 반품 처리
            returnResult = this.processReturn(
                    orderId, cstId, validateResult.get("cstDlvAddrId").toString(), validateResult.get("dlvArTpCd").toString(), claimRequest, request);

            // RollBack 처리
            if (!"200".equals(returnResult.get("code"))) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            }

            rvo.setResult((String) returnResult.get("result"));
            rvo.setCode((String) returnResult.get("code"));
            rvo.setMessage((String) returnResult.get("message"));
            rvo.setReturnOrderList((List<AllianceOrderClaimRVO.Return>) returnResult.get("returnOrderList"));
        } else {
            rvo.setResult((String) validateResult.get("result"));
            rvo.setCode((String) validateResult.get("code"));
            rvo.setMessage((String) validateResult.get("message"));
        }

        List<AllianceSrOrderSVO> srOrderList = new ArrayList<>();
        AllianceSaveSrSVO srSVO = new AllianceSaveSrSVO();
        srSVO.setContent(
                this.getReturnCsContents(validateResult, returnResult, addr, orderId, claimRequest.getReturnContent()));

        for(AllianceClaimProductSVO claimProduct : claimRequest.getClaimProductList()) {
            AllianceSrOrderSVO srOrderSVO = new AllianceSrOrderSVO();
            srOrderSVO.setPrdId(claimProduct.getProductId());
            srOrderSVO.setUntPrdId(claimProduct.getUnitProductId());
            srOrderSVO.setOrderSeq(claimProduct.getOrderSeq());
            srOrderList.add(srOrderSVO);
        }

        // 반품의 경우 정보를 CS로 남겨준다.
        srSVO.setOrdId(orderId);
        srSVO.setCstId(cstId);
        srSVO.setSrMclsId(CodeConstants.Alliance.fromCode(alliance).getReturnMclsId());
        srSVO.setSrSclsId(CodeConstants.Alliance.fromCode(alliance).getReturnSclsId());
        srSVO.setOrderList(srOrderList);
        AllianceSaveSrRVO allianceSaveSrRVO = allianceCsService.createSrInfo(srSVO, request);

        // 마들랜 반품 CS 처리 후 상담일련번호 리턴
        if("MADLAN".equals(alliance)) {
            rvo.setSrId(allianceSaveSrRVO.getSrId());
        }

        return rvo;
    }

    private String getReturnCsContents (Map<String, Object> validateResult, Map<String, Object> processResult, String addr, String orderId, String returnContent) {
        StringBuilder csContents = new StringBuilder();

        String validateResultCode = validateResult == null ? null : (String) validateResult.get("code");
        String processResultCode = processResult == null ? null : (String) processResult.get("code");

        if (!"200".equals(validateResultCode) && "401".equals(validateResultCode)) {
            csContents.append("결제취소/반품에 필요한 고객번호가 확인되지 않습니다.");
        } else if ("200".equals(validateResultCode) && !"200".equals(processResultCode)) {

            // 설치상품/주문제작상품 인 경우
            if("423".equals(validateResultCode)) {
                csContents.append("[응대 불필요]");
                csContents.append("\n설치상품/주문제작상품 반품 요청입니다. 반품 접수해 주세요.");

            // 사은품 포함인 경우
            } else if("403".equals(validateResultCode)) {
                csContents.append("[응대 불필요]");
                csContents.append("\n사은품이 포함된 반품 요청입니다. 반품 접수가 필요한 주문입니다.");
            }
            csContents.append("\nK쇼핑 주문번호 : ").append(orderId);
                if(!CommonUtil.nvl(addr).contentEquals("")) {
                    csContents.append("\n회수 정보 : ").append(addr);
                }else{
                    csContents.append("\n회수 정보 : 주문정보와 동일");
                }

                if(!CommonUtil.nvl(returnContent).contentEquals("")) {
                    csContents.append("\n\n반품 요청 정보 : ").append(returnContent);
                }
                csContents.append("\n\n업체 과실일 경우, 배송료 차감해주셔야 합니다.");
        } else {
            csContents.append("[응대 불필요]");
            csContents.append("\nK쇼핑 주문번호 : ").append(orderId);

            if(!CommonUtil.nvl(addr).contentEquals("")) {
                csContents.append("\n회수 정보 : ").append(addr);
            }else{
                csContents.append("\n회수 정보 : 주문정보와 동일");
            }

            if(!CommonUtil.nvl(returnContent).contentEquals("")) {
                csContents.append("\n\n반품 요청 정보 : ").append(returnContent);
            }
            csContents.append("\n\n업체 과실일 경우, 배송료 차감해주셔야 합니다.");
        }

        return csContents.toString();
    }

    public Map<String, Object> validateReturn (String orderId, AllianceOrderClaimSVO claimRequest, HttpServletRequest request) {
        Map<String, Object> resultMap = new HashMap<>();

        String cstId = allianceOrderMapper.getCustNoForOrderNo(orderId);
        if (StringUtil.isEmpty(cstId)) {
            resultMap.put("code", "401");
            resultMap.put("result", "fail");
            resultMap.put("message", "결제 취소/반품에 필요한 고객번호가 확인되지 않습니다.");
            return resultMap;
        }

        Map<String, Object> receiverSeqMap = allianceOrderMapper.getReceiverSeqInfo(cstId, orderId);
        if(receiverSeqMap == null || receiverSeqMap.get("receiverSeq") == null) {
            resultMap.put("code", "404");
            resultMap.put("result", "fail");
            resultMap.put("message", "결제 취소/반품에 필요한 고객 배송지가 확인되지 않습니다.");
            return resultMap;
        }
        String cstDlvAddrId = (String) receiverSeqMap.get("receiverSeq");

        for(AllianceClaimProductSVO claimProduct : claimRequest.getClaimProductList()) {
            int claimCnt = allianceReturnMapper.selectReturnAbleClaimCnt(orderId, claimProduct.getOrderSeq(), claimProduct.getProductId(), null);
            if (0 < claimCnt) {
                resultMap.put("code", "409");
                resultMap.put("result", "fail");
                resultMap.put("message", "이미 반품 또는 교환 접수된 주문입니다. - 주문번호 - " + orderId + " 상품코드 : " + claimProduct.getProductId() + " - 주문일련번호(orderSeq) - " + claimProduct.getOrderSeq());
                return resultMap;
            }
        }

        String dlvArTpCd = allianceReturnMapper.selectReturnReceiver(cstId, cstDlvAddrId);
        if (StringUtil.isEmpty(dlvArTpCd)) {
            resultMap.put("code", "404");
            resultMap.put("result", "fail");
            resultMap.put("message", "회수지 주소를 찾을 수 없습니다.");
            return resultMap;
        }

        resultMap.put("code", "200");
        resultMap.put("result", "success");
        resultMap.put("cstId", cstId);
        resultMap.put("cstDlvAddrId", cstDlvAddrId);
        resultMap.put("dlvArTpCd", dlvArTpCd);
        return resultMap;
    }

    public Map<String, Object> processReturn(String orderId, String cstId, String cstDlvAddrId, String dlvArTpCd, AllianceOrderClaimSVO claimRequest, HttpServletRequest request) throws RestException {
        Map<String, Object> resultMap = new HashMap<>();
        MypageOrderClaimSVO svo = new MypageOrderClaimSVO();
        List<AllianceClaimProductSVO> claimProducList = claimRequest.getClaimProductList();

        svo.setOrdId(orderId);
        svo.setCstId(cstId);
        svo.setInstprId(CodeConstants.CODE_CUSTOMER_MEDIATYPE);

        MypageOrderDetailSVO dtlSvo = new MypageOrderDetailSVO();
        dtlSvo.setOrdId(svo.getOrdId());
        dtlSvo.setCstId(svo.getCstId());
        svo.setCsTpCd("30");
        svo.setCstDlvAddrId(cstDlvAddrId);

        List<MypageOrderClaimProductSVO> prdSvo = new ArrayList<>();
        for(AllianceClaimProductSVO claimProduct : claimProducList) {
            MypageOrderClaimProductSVO prdVo = new MypageOrderClaimProductSVO();
            prdVo.setOrdId(orderId);
            prdVo.setOrdSeq(claimProduct.getOrderSeq());
            prdVo.setPrdId(claimProduct.getProductId());
            prdVo.setCnlQty(claimProduct.getClaimQty());
            prdVo.setCstDlvAddrId(cstDlvAddrId);
            prdSvo.add(prdVo);
        }
        svo.setProductList(prdSvo);

        // 주문상세정보 조회 ### 이곳에서 k쇼핑 주문 데이터를 가져온다.
        MypageOrderRVO ordDetail = getOrderDetail(dtlSvo);

        // 접수방법구분코드
        String acpWayTpCd = "07";

        svo.setInstprId(CodeConstants.CODE_CUSTOMER_MEDIATYPE);

        // 주문 상품 목록
        List<MypageOrderProductRVO> ordPrdList = ordDetail.getProductList();
        // 클레임 상품 목록
        List<MypageOrderClaimProductSVO> cnlPrdList = svo.getProductList();

        List<MypageOrderDsnRVO> dsnList = new ArrayList<>();

        // 배송지변경 목록
        List<ChangeDeliveryDetailSVO> cstDlvAddrList = svo.getCstDlvAddrList();

        // 반품신청 주문ID
        String claimOrdId = "";

        List<AllianceOrderClaimRVO.Return> returnOrderList = new ArrayList<>();

        // 반품신청 주문일련번호
        String claimOrdSeq = "";

        // 반품수량
        BigDecimal cnlQty = BigDecimal.ZERO;

        // 잔여수량
        BigDecimal rmQty = BigDecimal.ZERO;

        // 주문금액
        BigDecimal ordAmt = BigDecimal.ZERO;

        // 차감금액
        BigDecimal dsnAmt = BigDecimal.ZERO;

        // 총잔여금액
        BigDecimal totalRmAmt = BigDecimal.ZERO;

        // 취소금액
        BigDecimal cnlAmt = BigDecimal.ZERO;

        // 반품배송비
        BigDecimal dlvfAmt = BigDecimal.ZERO;

        // 배송지 변경 처리
        if (cstDlvAddrList != null) {
            for (ChangeDeliveryDetailSVO cstDlvAddr : cstDlvAddrList) {
                cstDlvAddr.setInstprId(CodeConstants.CODE_CUSTOMER_MEDIATYPE);
                cstDlvAddr.setMdfprId(CodeConstants.CODE_CUSTOMER_MEDIATYPE);
                cstDlvAddr.setCstId(svo.getCstId());
                cstDlvAddr.setOrdId(svo.getOrdId());

                if(StringUtils.isEmpty(cstDlvAddr.getNewCstDlvAddrId())){
                    if("Y".equals(cstDlvAddr.getBscAddrYn())) {

                        // 기존 주소 정보 미사용 처리 (ORD_CST_DLV_ADDR_D)
                        Map<String, Object> insertAddrMap = new HashMap<>();
                        insertAddrMap.put("cstId", cstDlvAddr.getCstId());
                        insertAddrMap.put("mdfprId", cstDlvAddr.getMdfprId());
                        orderPayMapper.updateCstDlvBscAddrYn(insertAddrMap);
                    }

                    // 반품 배송지 입력 (ORD_CST_DLV_ADDR_D)
                    if(mypageMapper.insertCstDlvAddrInfo(cstDlvAddr) > 0) {
                        cstDlvAddr.setNewCstDlvAddrId(cstDlvAddr.getCstId() + "" + cstDlvAddr.getDlvAddrSeq());
                        for (MypageOrderClaimProductSVO cnlPrd : cnlPrdList) {
                            cnlPrd.setCstDlvAddrId(cstDlvAddr.getNewCstDlvAddrId());
                        }
                    }
                }else {
                    for (MypageOrderClaimProductSVO cnlPrd : cnlPrdList) {
                        cnlPrd.setCstDlvAddrId(cstDlvAddr.getNewCstDlvAddrId());
                    }
                }
            }
        }

        for (MypageOrderProductRVO ordPrd : ordPrdList) {
            for (MypageOrderClaimProductSVO cnlPrd : cnlPrdList) {
                if (cnlPrd.getOrdId().equals(ordPrd.getOrdId()) && cnlPrd.getOrdSeq().equals(ordPrd.getOrdSeq())) {
                    cnlPrd.setAcpWayTpCd(acpWayTpCd);
                    //반품가능여부체크
                    if(!"Y".equals(ordPrd.getRtnPssYn()) || (!"40".equals(ordPrd.getOrdStsCd()) && !"80".equals(ordPrd.getOrdStsCd()))) {
                        resultMap.put("code", "422");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "반품가능 불가 상태입니다.");
                        return resultMap;
                    }

                    //잔여수량보다 반품수량이 더 큰경우
                    if(ordPrd.getRmQty() < cnlPrd.getCnlQty()) {
                        resultMap.put("code", "422");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "반품수량이 반품가능수량보다 많습니다.");
                        return resultMap;
                    }

                    if ("Y".equals(ordPrd.getOrdMkgYn()) || "Y".equals(ordPrd.getInslDlvYn())) {
                        resultMap.put("code", "423");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "제작/설치 상품은 반품이 불가능 합니다.");
                        return resultMap;
                    }

                    //사은품 포함시 SR처리
                    if ("Y".equals(ordPrd.getGfInclYn())) {
                        resultMap.put("code", "403");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "사은품 포함시 SR 등록 처리");
                        return resultMap;
                    }

                    totalRmAmt = ordPrd.getTotalRmAmt();
                    cnlQty = BigDecimal.valueOf(cnlPrd.getCnlQty());
                    rmQty = BigDecimal.valueOf(ordPrd.getRmQty());
                    dsnAmt = BigDecimal.ZERO;

                    ordAmt = (ordPrd.getOrdAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), 4, BigDecimal.ROUND_FLOOR).multiply(cnlQty)).setScale(0, BigDecimal.ROUND_UP);

                    // 할인정보리스트
                    for (MypageOrderDsnRVO ordDsn : ordDetail.getDsnList()) {
                        if (cnlPrd.getOrdSeq().equals(ordDsn.getOrdSeq()) && ("30".equals(ordDsn.getOfrClsClsfCd())
                                || "40".equals(ordDsn.getOfrClsClsfCd()) || "50".equals(ordDsn.getOfrClsClsfCd())
                                || "70".equals(ordDsn.getOfrClsClsfCd()) || "80".equals(ordDsn.getOfrClsClsfCd()))) {
                            if ("50".equals(ordDsn.getOfrClsClsfCd())) {
                                if (rmQty.compareTo(cnlQty) == 0) {
                                    dsnAmt = dsnAmt.add(ordDsn.getDsnAmt());
                                    ordDsn.setTotalDsnAmt(ordDsn.getDsnAmt());

                                    dsnList.add(ordDsn);
                                }
                            }else {
                                dsnAmt = dsnAmt.add(ordDsn.getDsnAmt().multiply(cnlQty));
                                ordDsn.setTotalDsnAmt(ordDsn.getDsnAmt().multiply(cnlQty));

                                dsnList.add(ordDsn);
                            }
                        }
                    }

                    cnlAmt = ordAmt.subtract(dsnAmt);

                    // 제휴 반품 STEP 4 반품 마스터 테이블 저장 및 ORD_ID 신규 생성(ORD_ID추출 : PG_SQ_ORD_KEY.FN_ORD_ID(), 마스터 테이블 저장 ORD_ORD_BSC_M)
                    if ("".equals(claimOrdId)) {
                        claimOrdId = mypageOrderMapper.selectCliamOrdId(); //여기서 주문번호 키값 뽑아옴 (PG_SQ_ORD_KEY.FN_ORD_ID())
                        svo.setClaimOrdId(claimOrdId);

                        mypageOrderMapper.insertOrderClaimMaster(svo); // 마스터 테이블에 뽑은 키값 저장 (ORD_ORD_BSC_M)
                    }

                    // 배송지역구분코드 구하기
                    DeliveryFeeSVO dlvfSVO = new DeliveryFeeSVO();

                    List<DeliveryFeeProductSVO> productSVOList = new ArrayList<>();

                    DeliveryFeeProductSVO dlvfPrdSVO = new DeliveryFeeProductSVO();
                    dlvfPrdSVO.setPrdId(cnlPrd.getPrdId());

                    productSVOList.add(dlvfPrdSVO);

                    dlvfSVO.setCstDlvAddrId(cnlPrd.getCstDlvAddrId());
                    dlvfSVO.setProductSVOList(productSVOList);

                    cnlPrd.setDlvArTpCd(deliveryFeeMapper.selectDlvArTpCd(dlvfSVO));

                    // 귀책대상 : 고객(912601), 판매자(912602)
                    cnlPrd.setCsClsCdVal(claimRequest.getReturnType());
                    if ("912601".equals(claimRequest.getReturnType())) {
                        dlvfAmt = mypageOrderMapper.selectRtnDeliveryAmt(cnlPrd);
                    } else if ("912602".equals(claimRequest.getReturnType())) {
                        dlvfAmt = BigDecimal.ZERO;
                    }

                    // 반품신청 주문기본상세 신규 생성
                    cnlPrd.setClaimOrdId(claimOrdId);
                    cnlPrd.setOrdClsfCd("30"); // 주문유형코드 "30:반품"
                    cnlPrd.setOrdStsCd("10"); // 주문상태코드 "10:접수"
                    cnlPrd.setInstprId(svo.getInstprId());
                    cnlPrd.setCstId(svo.getCstId());

                    /** emc 소스 참고 2021.04.15
                     * 반품 등록할때 수량별로 나눠 등록하다보니 반품배송비에 반품수량을 곱하면 2개이상 반품시 반품배송비가 문제가 됨
                     * ex) 3개 반품시 각 로우에 반품 비용이 5000원이 아닌 15000원의 반품배송비가 들어가게됨
                     * cnlPrd.setDlvfAmt(dlvfAmt.multiply(cnlQty));
                     */
                    cnlPrd.setDlvfAmt(dlvfAmt);
                    List<Map<String, Object>> dlrInfo = new ArrayList<>();
                    String prsClsfCd = "";    // 상품의 매입유형코드 - 00 : 직매입
                    String dlvMtdTpCd = "";    // 상품의 배송방식코드 - 2 : 직배송 / 3 : 센터배송

                    // 상품의 매입유형코드와 배송방식 구분코드값이 확인되지 않을 경우는 무조건 업체의 협력사 코드 입력
                    // 매입유형코드와 배송방식 구분코드가 있을 경우 직매입 또는 직배송/센터배송인 경우에만 kth 코드 입력
                    if(null != ordPrd.getPrdId() && !"".equals(ordPrd.getPrdId())) {
                        dlrInfo = mypageOrderMapper.getDlrInfo(ordPrd.getPrdId());

                        if(null != dlrInfo && 0 < dlrInfo.size()) {
                            prsClsfCd = dlrInfo.get(0).get("PRS_CLSF_CD").toString();
                            dlvMtdTpCd = dlrInfo.get(0).get("DLV_MTD_TP_CD").toString();

                            if("00".equals(prsClsfCd)) {
                                cnlPrd.setDlrId("100001");
                            } else if("2".equals(dlvMtdTpCd) || "3".equals(dlvMtdTpCd)) {
                                cnlPrd.setDlrId("100001");
                            } else {
                                cnlPrd.setDlrId(ordPrd.getDlrId());
                            }
                        } else {
                            cnlPrd.setDlrId(ordPrd.getDlrId());
                        }

                    } else {
                        cnlPrd.setDlrId(ordPrd.getDlrId());
                    }
                    cnlPrd.setDlvPnpTpCd(ordPrd.getDlvPnpTpCd());

                    AllianceOrderClaimRVO.Return returnOrder = new AllianceOrderClaimRVO.Return();
                    List<String> returnOrdSeqList = new ArrayList<>();
                    for (int i = 0; i < cnlQty.intValue(); i++) {
                        // 제휴 반품 STEP 6 반품 SEQ생성 (ORD_ORD_BSC_D, 반품 수량만큼 생성되기에 ORD_SEQ MAX+1로 설정)
                        claimOrdSeq = mypageOrderMapper.selectClaimOrdSeq(claimOrdId); //ORD_SEQ값 추출 (ORD_ORD_BSC_D)에서 MAX값으로 가져옴

                        cnlPrd.setClaimOrdSeq(claimOrdSeq);

                        // ORD_ORD_BSC_D[주문기본상세] 반품신청 주문기본상세 insert
                        if (cnlPrd.getCstDlvAddrId() == null) {
                            cnlPrd.setCstDlvAddrId(ordPrd.getCstDlvAddrId());
                            cnlPrd.setDlvMsgTpCd(ordPrd.getDlvMsgTpCd());
                            cnlPrd.setDlvMsgCnn(ordPrd.getDlvMsgCnn());
                        }

                        // 반품 상세 테이블 저장 (ORD_ORD_BSC_D)
                        mypageOrderMapper.insertOrderClaimDetail(cnlPrd); // 반품 정보 저장 (ORD_ORD_BSC_D)

                        if (dlvfAmt.compareTo(BigDecimal.ZERO) > 0) {
                            cnlPrd.setDlvfOtkClsfCd("30");

                            logger.info("ALLIANCE-RETURN 반품 1-3 >>주문번호 : {}, 반품 배송비 : {}", orderId, cnlPrd.getDlvfAmt());

                            // 제휴 반품 STEP 8 반품 배송비 저장 (ORD_ORD_DLVF_D)
                            mypageOrderMapper.insertOrderDlvfDetail(cnlPrd);
                        }

                        // 사은품포함여부 (주문 상세에서 가져옴)
                        if ("Y".equals(ordPrd.getGfInclYn())) {
                            List<MypageOrderProductRVO> gfList = ordPrd.getGfList();

                            MypageOrderClaimProductSVO gfCnlPrd = null;

                            for (MypageOrderProductRVO gf : gfList) {
                                // 사은품 반품신청 주문기본상세 신규 생성
                                gf.setClaimOrdId(cnlPrd.getClaimOrdId());
                                gf.setClaimOrdSeq(cnlPrd.getClaimOrdSeq());
                                gf.setCnlQty(1);
                                gf.setInstprId(svo.getInstprId());
                                gf.setOrdClsfCd(cnlPrd.getOrdClsfCd()); // 주문유형코드
                                gf.setOrdStsCd(cnlPrd.getOrdStsCd()); // 주문상태코드
                                gf.setCsClsCdVal(cnlPrd.getCsClsCdVal());
                                gf.setCnlRsnDtlCnn(cnlPrd.getCnlRsnDtlCnn());
                                gf.setAcpWayTpCd(acpWayTpCd);

                                // 반품 사은품 정보 저장 (ORD_ORD_BSC_D)
                                mypageOrderMapper.insertGiftCancel(gf);

                                // ORD_ORD_PRD_D[주문상품상세] 반품접수수량 update
                                gfCnlPrd = new MypageOrderClaimProductSVO();
                                gfCnlPrd.setOrdId(gf.getOrdId());
                                gfCnlPrd.setOrdSeq(gf.getOrdSeq());
                                gfCnlPrd.setOrdClsfCd(cnlPrd.getOrdClsfCd());
                                gfCnlPrd.setCnlQty(gf.getCnlQty());
                                gfCnlPrd.setInstprId(svo.getInstprId());

                                // 사은품 반품 접수 수량 변경 (ORD_ORD_PRD_D)
                                mypageOrderMapper.updateOrderProductDetail(gfCnlPrd);
                            }

                            // 제휴 반품 STEP 11 사은품 반품 수량 변경 (ORD_ORD_BSC_D, STEP 10과 테이블 다름)
                            mypageOrderMapper.updateGiftCancel(cnlPrd);
                        }

                        returnOrdSeqList.add(claimOrdSeq);
                    }
                    returnOrder.setReturnOrderId(claimOrdId);
                    returnOrder.setOrgOrdSeq(ordPrd.getOrdSeq());
                    returnOrder.setReturnOrderSeqList(returnOrdSeqList);
                    returnOrderList.add(returnOrder);

                    cnlPrd.setCnlQty(cnlQty.intValue());

                    // 원주문 데이터에 반품 수량 입력 (ORD_ORD_BSC_D)
                    mypageOrderMapper.updateOrderBaseDetail(cnlPrd);

                    // 원주문 데이터에 반품 수량 입력 (ORD_ORD_PRD_D)
                    mypageOrderMapper.updateOrderProductDetail(cnlPrd);

                    // 배송비조회하기 위해 set
                    ordPrd.setRmQty(ordPrd.getRmQty() - cnlPrd.getCnlQty());
                    ordPrd.setTotalRmAmt(totalRmAmt.subtract(cnlAmt));

                    StringBuffer csClsCdVal = new StringBuffer();
                    csClsCdVal = csClsCdVal.append(cnlPrd.getCsClsCdValNm());
                    if (StringUtils.isNotEmpty(cnlPrd.getCnlRsnDtlCnn())) {
                        csClsCdVal = csClsCdVal.append(" - ").append(cnlPrd.getCnlRsnDtlCnn());
                    }
                    ordPrd.setCsClsCdVal(csClsCdVal.toString());
                    ordPrd.setOrdStsCdNm("반품신청");
                }
            }
        }

        // 배송비 조회 목록
        List<DeliveryFeeSVO> deliveryFeeSVOS = new ArrayList<>();

        for (MypageOrderProductRVO ordPrd : ordPrdList) {
            if (ordPrd.getRmQty() > 0) {
                // 배송비조회 취소상품목록
                DeliveryFeeProductSVO deliveryFeeProductSVO = new DeliveryFeeProductSVO();
                deliveryFeeProductSVO.setPrdId(ordPrd.getPrdId());
                deliveryFeeProductSVO.setUntSeq(ordPrd.getUntSeq());
                deliveryFeeProductSVO.setOrdQty(ordPrd.getRmQty());
                deliveryFeeProductSVO.setOrdAmt(ordPrd.getTotalRmAmt());

                // 배송비조회 배송지정보
                boolean flag = true;
                for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
                    if (deliveryFeeSVO.getCstDlvAddrId().equals(svo.getCstDlvAddrId())) {
                        List<DeliveryFeeProductSVO> temp = deliveryFeeSVO.getProductSVOList();
                        temp.add(deliveryFeeProductSVO);
                        deliveryFeeSVO.setProductSVOList(temp);

                        flag = false;
                        break;
                    }
                }
                if (flag) {
                    DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO(); // 배송 주소 세팅
                    deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(svo.getCstDlvAddrId()));
                    List<DeliveryFeeProductSVO> temp = new ArrayList<>();
                    temp.add(deliveryFeeProductSVO);
                    deliveryFeeSVO.setProductSVOList(temp);
                    deliveryFeeSVOS.add(deliveryFeeSVO);
                }
            }
        }

        // 배송비
        BigDecimal afTotalDlvf = BigDecimal.ZERO; // 변경된 전체 배송비

        List<MypageOrderClaimProductSVO> orgDeliveryFeeSVOS = new ArrayList<>();

        MypageOrderClaimProductSVO deliveryFee = new MypageOrderClaimProductSVO();

        for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
            List<DeliveryFeeRVO> deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO); // 배송비 조회
            for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
                if ((deliveryFeeRVO.getRowspan() < 2 || deliveryFeeRVO.getRowspan() == deliveryFeeRVO.getRowRn()) && deliveryFeeRVO.getSubSumDlvf().compareTo(BigDecimal.ZERO) > 0) {
                    afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
                    logger.info("ALLIANCE-RETURN 반품 1-4 >>주문번호 : {}, 배송비 : {}", orderId, afTotalDlvf);
                    deliveryFee = new MypageOrderClaimProductSVO();
                    deliveryFee.setClaimOrdId(svo.getOrdId());
                    deliveryFee.setCstDlvAddrId(deliveryFeeSVO.getCstDlvAddrId());
                    deliveryFee.setDlvfOtkClsfCd("30"); //2021.02.15 김형주 차장 요청에 의해 반품 값인 30으로 저장하도록 변경
                    deliveryFee.setDlrId(deliveryFeeRVO.getDlrId());
                    deliveryFee.setDlvPnpTpCd(deliveryFeeRVO.getDlvPnpTpCd());
                    deliveryFee.setDlvfAmt(deliveryFeeRVO.getSubSumDlvf());
                    deliveryFee.setInstprId(svo.getInstprId());
                    deliveryFee.setPrdId(deliveryFeeRVO.getPrdId());

                    orgDeliveryFeeSVOS.add(deliveryFee);
                }
            }
        }

        logger.info("ALLIANCE-RETURN 반품 1-5 >>주문번호 : {}, 원주문 배송비 : {}", orderId, ordDetail.getTotalDlvfAmt());
        logger.info("ALLIANCE-RETURN 반품 1-6 >>주문번호 : {}, 비교 배송비 : {}", orderId, afTotalDlvf);
        // 원주문 배송비와 비교
        if (ordDetail.getTotalDlvfAmt().compareTo(afTotalDlvf) != 0) {
            for (MypageOrderClaimProductSVO mypageOrderClaimProductSVO : orgDeliveryFeeSVOS) {
                // ORD_ORD_DLVF_D[주문배송비상세] 원주문 배송비  insert

                // 배송비 협력업체 코드 수정 처리 - 직매입 (PRS_CLSF_CD가 00) 이거나 직배송 또는 센터배송 (DLV_MTD_TP_CD가 2 또는 3) 인 경우 배송비 협력업체 코드에 kth코드(100001) 세팅 처리    2020-10-27 by Andrew Kim
                List<Map<String, Object>> dlvList = new ArrayList<Map<String, Object>>();
                Map<String, Object> dlvMap = new HashMap<String, Object>();

                try {
                    dlvList = allianceOrderMapper.selectDlvInfoList(mypageOrderClaimProductSVO.getPrdId().toString());
                } catch(Exception e) {
                    throw new RestException("제휴 주문 입력 시 배송비 협력업체 코드 수정 과정에서 오류가 발생 되었습니다.");
                }

                if(null != dlvList && 0 < dlvList.size()) {
                    dlvMap = dlvList.get(0);

                    if(null != dlvMap && 0 < dlvMap.size()) {
                        String prsClsfCd = dlvMap.get("PRS_CLSF_CD").toString();
                        String dlvMtdTpCd = dlvMap.get("DLV_MTD_TP_CD").toString();
                        String entpCode = "";

                        if("00".equals(prsClsfCd)) {
                            entpCode = "100001";    // 매입유형코드가 직매입(00)인 경우 협력업체코드에 kth코드(100001) 세팅 2020-10-27 by Andrew Kim
                        } else if("2".equals(dlvMtdTpCd) || "3".equals(dlvMtdTpCd)) {
                            entpCode = "100001";    // 배송방식 유형코드가 직배송(2) 또는 센터배송(3)인 경우 kth코드(100001) 세팅 2020-10-27 by Andrew Kim
                        } else {
                            entpCode = mypageOrderClaimProductSVO.getDlrId();    // 매입유형코드가 직매입이 아니고 배송방식 유형코드가 직배송이나 센터배송이 아닌 경우에는 협력업체 코드 세팅 2020-10-27 by Andrew Kim
                        }

                        mypageOrderClaimProductSVO.setDlrId(entpCode);
                    }
                }

                logger.info("ALLIANCE-RETURN 반품 1-7 >>주문번호 : {}, 저장 배송비 : {}", orderId, mypageOrderClaimProductSVO.getDlvfAmt());
            }
        }

        resultMap.put("code", "200");
        resultMap.put("result", "success");
        resultMap.put("message", "반품 처리에 성공하였습니다.");
        resultMap.put("returnOrderList", returnOrderList);
        return resultMap;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public AllianceCancelWithdrawalRVO withdrawalReturn(String orgOrdId, String orgOrdSeq, String allCoOrdNo) {
        AllianceCancelWithdrawalRVO rvo = new AllianceCancelWithdrawalRVO();

        /*
         *  주문유형코드 ORD_ORD_BSC_D.ORD_CLSF_CD
         *  10  일반주문
         *  30  일반반품
         *  40  교환주문
         *  45  교환반품
         *  70  출고전취소
         *
         * ORD_CLSF_CD 가 30 이고 철회되지 않은 반품건만 가져온다 목록이 없으면 이미 반품철회신청되었다는말임.
         * 그렇게 가져온 목록에서 ORD_STS_CD 가 10 이 아닌거 있으면 반품진행중. 철회불가.
         */

        // 반품/교환 철회 대상이 조회된 경우 해당 값으로 새로 입력할 철회 데이터 및 기존 데이터 수정을 위한 값을 생성한다.
        List<AllianceClaimRVO> selectClaimList = allianceCancelMapper.selectClaimdtListForWithdrawal(orgOrdId, orgOrdSeq, allCoOrdNo);

        List<AllianceClaimRVO> updateClaimList = new ArrayList<>();
        List<AllianceClaimRVO> updateClaimGiftList = new ArrayList<>();
        if(selectClaimList != null && selectClaimList.size() > 0) {
            for(AllianceClaimRVO claim : selectClaimList) {
                // 접수 상태
                if(!claim.getOrdStsCd().equals("10")){
                    rvo.setCode("422");
                    rvo.setResult("fail");
                    rvo.setMessage("반품 진행중. 철회 불가.");
                    return rvo;
                }

                if(claim.getGfYn().equals("Y")) {
                    updateClaimGiftList.add(claim);
                }else {
                    updateClaimList.add(claim);
                }
            }
        }else{
            // 반품철회 가능한 반품 신청내역이 존재하지 않음
            rvo.setCode("404");
            rvo.setResult("fail");
            rvo.setMessage("반품 신청 내역이 존재하지 않습니다.");

            return rvo;
        }

        // 철회 처리
        if(null != updateClaimList && 0 < updateClaimList.size()) {
            for(AllianceClaimRVO rqst : updateClaimList) {
                allianceCancelMapper.updateReturnClaimdt(rqst);
                allianceCancelMapper.updateReturnOrgClaimdt(rqst);
                allianceCancelMapper.updateOrdergoodsClaimCanQty(rqst);

                //배송비 (반품취소31)로 등록
                allianceCancelMapper.insertOrderRtnCnlDlvfDetail(rqst.getOrdId(), rqst.getOrdSeq(), CodeConstants.CODE_CUSTOMER_MEDIATYPE);
            }
        }

        if(null != updateClaimGiftList && 0 < updateClaimGiftList.size()) {
            for(AllianceClaimRVO rqst : updateClaimList) {
                allianceCancelMapper.updateReturnClaimdt(rqst);
                allianceCancelMapper.updateReturnOrgClaimdt(rqst);
                allianceCancelMapper.updateOrdergoodsClaimCanQty(rqst);
            }
        }

        rvo.setCode("200");
        rvo.setResult("success");
        rvo.setMessage("반품 철회 처리에 성공하였습니다.");

        return rvo;
    }

    /**
     * <pre>
     *     상품 계층형 model 만들기 (상품 level)
     *     부모 객체 찾아 하위에 담기
     *     사은품
     * </pre>
     *
     * @param rvo
     * @param list
     */
    private void addCnlGiftList(MypageOrderProductRVO rvo, List<MypageOrderProductRVO> list) {
        for (MypageOrderProductRVO o : list) {
            logger.trace(o.getOrdId() + "=" + rvo.getGfPrdtOrdId());
            logger.trace(o.getOrdSeq() + "=" + rvo.getGfPrdtOrdSeq());
            if (o.getOrdId().equals(rvo.getGfPrdtOrdId()) && o.getOrdCnlSeq().equals(rvo.getOrdCnlSeq()) && o.getOrdSeq().equals(rvo.getGfPrdtOrdSeq())) {
                if (o.getGfList() == null) {
                    o.setGfList(new ArrayList<>());
                }
                o.getGfList().add(rvo);
            }
        }
    }
    
    /**
     * 상세주문내역 조회
     */
    @Override
    public MypageOrderRVO getOrderDetail(MypageOrderDetailSVO svo) throws RestException {
        // 주문 정보
        MypageOrderRVO rvo = mypageOrderMapper.selectOrderDetail(svo);
        
        MypageOrderRVO allianceTotalDlvfAmt = mypageOrderMapper.selectAllianceTotalDlvfAmt(svo);
        
        //주문정보에서 조회하는 배송비는 공통쿼리라서 손댈수 없고 제휴사에서 사용하는 배송비를 따로 추출한다.
        //제휴사 배송비는 선결제가 아니기 때문에 무조건 빠질수밖에 없어 따로 가져온다.
        if(allianceTotalDlvfAmt != null) {
        	rvo.setTotalDlvfAmt(allianceTotalDlvfAmt.getTotalDlvfAmt());
        }
        
        if (rvo.getClaimOrdCnt() > 0) {
            rvo.setClaimOrdList(mypageOrderMapper.selectClaimDetailList(svo));
        }

        svo.setSchOrdType(rvo.getOrdType());

        // 상품 정보
        List<MypageOrderProductRVO> prdList = mypageOrderMapper.selectOrderDetialProduct(svo);
        
        // 상품 정보 계층형 구조로 변경
        List<MypageOrderProductRVO> hierarchical = new ArrayList<>();

        for (MypageOrderProductRVO prd : prdList) {
            if (!"Y".equals(prd.getGfYn())) {
                prd.setGfList(new ArrayList<>());
                hierarchical.add(prd);
            } else {
                addGiftList(prd, hierarchical);
            }
        }
        
        rvo.setProductList(new ArrayList<>());
        
        for (MypageOrderProductRVO prd : hierarchical) {
            if (rvo.getOrdId().equals(prd.getOrdId())) {
                rvo.getProductList().add(prd);
                
                if (prd.getOrdCnlQty() > 0) {
                    for (MypageOrderRVO claimOrd : rvo.getClaimOrdList()) {
                        if (claimOrd.getOrdId().equals(prd.getOrdId())) {
                            MypageClaimListRVO mypageClaimListRVO = new MypageClaimListRVO();
                            mypageClaimListRVO.setOrdId(claimOrd.getOrdId());
                            
                            List<MypageOrderProductRVO> cnlPrdList = mypageClaimMapper.selectCancelProductList(mypageClaimListRVO);
                            
                            List<MypageOrderProductRVO> cnlHierarchical = new ArrayList<>(); // 계층형 구조로 변경

                            for (MypageOrderProductRVO cnlPrd : cnlPrdList) {
                                if (!"Y".equals(cnlPrd.getGfYn())) {
                                    cnlHierarchical.add(cnlPrd);
                                } else {
                                    addCnlGiftList(cnlPrd, cnlHierarchical);
                                }
                            }
                            
                            claimOrd.setProductList(cnlHierarchical);
                        }
                    }
                }
            } else {
                for (MypageOrderRVO claimOrd : rvo.getClaimOrdList()) {
                    if (claimOrd.getOrdId().equals(prd.getOrdId())) {
                        if (claimOrd.getProductList() == null) {
                            claimOrd.setProductList(new ArrayList<>());
                        }
                        claimOrd.getProductList().add(prd);
                    }
                }
            }
        }

        // 상품평 등록 위한 단일(ordSeq) 상품 정보
        if (svo.getOrdSeq() != null) {
            MypageOrderProductRVO prdRvo = null;
            for (MypageOrderProductRVO prd : hierarchical) {
                if (svo.getOrdSeq().equals(prd.getOrdSeq()) && svo.getOrdId().equals(prd.getOrdId())) {
                    prdRvo = prd;
                }
            }

            hierarchical = new ArrayList<>();
            hierarchical.add(prdRvo);
            
            // 출고전취소 처리
            if ("30".equals(prdRvo.getOrdStsCd())) {
                rvo.setPartCnlPssYn("N");
                rvo.setDlvBgnYn("Y");
            }
            
            rvo.setProductList(hierarchical);
        }else {
            for (MypageOrderProductRVO prd : hierarchical) {
                // 출고전취소 처리
                if ("30".equals(prd.getOrdStsCd())) {
                    rvo.setPartCnlPssYn("N");
                    rvo.setDlvBgnYn("Y");
                }
            }
        }

        // 배송지 정보
        List<MypageOrderDlvRVO> dlvList = new ArrayList<MypageOrderDlvRVO>();
        // 할인 정보
        List<MypageOrderDsnRVO> dsnList = new ArrayList<MypageOrderDsnRVO>();
        // 결재 정보
        List<MypageOrderPayRVO> payList = new ArrayList<MypageOrderPayRVO>();
        
        rvo.setDlvList(new ArrayList<MypageOrderDlvRVO>());
        rvo.setDsnList(new ArrayList<MypageOrderDsnRVO>());
        rvo.setPayList(new ArrayList<MypageOrderPayRVO>());

        if ("01".equals(rvo.getOrdType())) {
            dlvList = mypageOrderMapper.selectOrderDlv(svo);
            
            if (rvo.getClaimOrdCnt() > 0) {
                rvo.setClaimDlvList(mypageOrderMapper.selectOrderDetailDlv(svo));
            }
            
            rvo.setAreaCode(orderMapper.selectCommCode("AREA_CODE"));//일반전화번호 국번
            rvo.setMobilePrefix(orderMapper.selectCommCode("MOBILE_PREFIX"));//핸드폰 전화번호 국번
            rvo.setDlvMsgCd(orderMapper.selectCommCode("DLV_MSG_TP_CD"));//배송메시지 선택
        }

        // 할인 정보
        dsnList = mypageOrderMapper.selectOrderDsn(rvo.getOrdId());

        // 결재 정보
        payList = mypageOrderMapper.selectOrderPay(svo);

        for (MypageOrderPayRVO pay : payList) {
            if (pay.getPayMnsIdNo() != null) {
                pay.setPayMnsIdNo(cipher.decrypt(pay.getPayMnsIdNo()));
            }

            if ("02".equals(pay.getPayMnsCtlId()) && "10".equals(pay.getPayStsCd())) {
                rvo.setPartCnlPssYn("N");
            }
        }

        rvo.setDlvList(dlvList);
        rvo.setDsnList(dsnList);
        rvo.setPayList(payList);
        
        rvo.setVbankExpDate(getVbankExpDate());
        
        if (!"".equals(svo.getOrderPayCtlType())) {
            rvo.setCardCodeList(orderMapper.selectCardCdInfo());// 카드 리스트

            if ("payChange".equals(svo.getOrderPayCtlType())) {
                rvo.setProductPaymentPSS(mypageOrderMapper.selectProductPssPayment(svo));// 결제 가능 수단 리스트
                // 최소 청구 할인 가져 오기
//              List<CardRVO> minimBillingDiscountList = OrderUtil.minimBillingDiscount(hierarchical);
                rvo.setMinimBillingDiscountList(new ArrayList<CardRVO>());
            }
        }

        return rvo;
    }
    
    private String getVbankExpDate() {
        int VbankExpDate = Integer.parseInt(StringUtils.defaultString(pgMidInfoMapper.selectVBankExpDate(),"0"));
        return DateUtil.format(DateUtil.addDate(new Date(),VbankExpDate),"yyyy.MM.dd");
    }
    
    /**
     * <pre>
     *     상품 계층형 model 만들기 (상품 level)
     *     부모 객체 찾아 하위에 담기
     *     사은품
     * </pre>
     *
     * @param rvo
     * @param list
     */
    private void addGiftList(MypageOrderProductRVO rvo, List<MypageOrderProductRVO> list) {
        for (MypageOrderProductRVO o : list) {
            logger.trace(o.getOrdId() + "=" + rvo.getGfPrdtOrdId());
            logger.trace(o.getOrdSeq() + "=" + rvo.getGfPrdtOrdSeq());
            if (o.getOrdId().equals(rvo.getGfPrdtOrdId()) && o.getOrdSeq().equals(rvo.getGfPrdtOrdSeq())) {
                if (o.getGfList() == null) {
                    o.setGfList(new ArrayList<>());
                }
                o.getGfList().add(rvo);
            }
        }
    }
    
    /**
     * 취소/반품 환불금액 조회
     * 
     * [메소드 설명] [params 설명] [return 설명] [throws 설명]
     * 
     */
    @Override
    public MypageOrderRefundRVO getOrderRefundAmt(MypageOrderClaimSVO svo) throws RestException {
        MypageOrderRefundRVO rvo = new MypageOrderRefundRVO();

        MypageOrderDetailSVO dtlSvo = new MypageOrderDetailSVO();
        dtlSvo.setOrdId(svo.getOrdId());
        dtlSvo.setCstId(svo.getCstId());

        // 주문상세정보 조회
        MypageOrderRVO ordDetailInfo = getOrderDetail(dtlSvo);

        // 주문 상품 목록
        List<MypageOrderProductRVO> ordPrdInfoList = ordDetailInfo.getProductList();
        // 주문 상품할인 목록
        List<MypageOrderDsnRVO> ordDsnInfoList = ordDetailInfo.getDsnList();
        // 주문 결제상세 목록
        List<MypageOrderPayRVO> payInfoList = ordDetailInfo.getPayList();
        // 클레임 상품 목록
        List<MypageOrderClaimProductSVO> cnlPrdInfoList = svo.getProductList();
        // 결제취소 목록
        List<MypageOrderPayRVO> cnlPayInfoList = new ArrayList<MypageOrderPayRVO>();
        // 할인상세 목록
        List<MypageOrderDsnRVO> dsnInfoList = new ArrayList<MypageOrderDsnRVO>();

        // 주문금액
        BigDecimal ordAmt = BigDecimal.ZERO;
        // 차감금액
        BigDecimal dsnAmt = BigDecimal.ZERO;
        // 취소금액
        BigDecimal cnlAmt = BigDecimal.ZERO;
        // 반품배송비
        BigDecimal rtnDlvfAmt = BigDecimal.ZERO;
        // 총잔여금액
        BigDecimal totalRmAmt = BigDecimal.ZERO;
        // 총취소금액
        BigDecimal totalCnlAmt = BigDecimal.ZERO;
        // 주문수량
        BigDecimal ordQty = BigDecimal.ZERO;
        // 잔여수량
        BigDecimal rmQty = BigDecimal.ZERO;
        // 취소수량
        BigDecimal cnlQty = BigDecimal.ZERO;

        for (MypageOrderProductRVO ordPrdInfo : ordPrdInfoList) {
            
            ordPrdInfo.setCnlAmt(BigDecimal.ZERO);

            for (MypageOrderClaimProductSVO cnlPrd : cnlPrdInfoList) {

                if (cnlPrd.getOrdSeq().equals(ordPrdInfo.getOrdSeq()) && cnlPrd.getOrdId().equals(ordPrdInfo.getOrdId())) {
                    ordQty = BigDecimal.valueOf(ordPrdInfo.getOrdQty());
                    rmQty = BigDecimal.valueOf(ordPrdInfo.getRmQty());
                    cnlQty = BigDecimal.valueOf(cnlPrd.getCnlQty());
                    totalRmAmt = ordPrdInfo.getTotalRmAmt();

                    ordAmt = ordAmt.add(ordPrdInfo.getOrdAmt().divide(ordQty, BigDecimal.ROUND_UP).multiply(cnlQty));

                    // 할인정보리스트
                    for (MypageOrderDsnRVO ordDsnInfo : ordDsnInfoList) {
                        if (cnlPrd.getOrdSeq().equals(ordDsnInfo.getOrdSeq()) && ("30".equals(ordDsnInfo.getOfrClsClsfCd())
                                || "40".equals(ordDsnInfo.getOfrClsClsfCd()) || "50".equals(ordDsnInfo.getOfrClsClsfCd())
                                || "70".equals(ordDsnInfo.getOfrClsClsfCd()) || "80".equals(ordDsnInfo.getOfrClsClsfCd()))) {
                            if ("50".equals(ordDsnInfo.getOfrClsClsfCd()) && rmQty.compareTo(cnlQty) == 0) {
                                dsnAmt = dsnAmt.add(ordDsnInfo.getDsnAmt());
                                ordDsnInfo.setTotalDsnAmt(ordDsnInfo.getDsnAmt());
                            }else {
                                dsnAmt = dsnAmt.add(ordDsnInfo.getDsnAmt().multiply(cnlQty));
                                ordDsnInfo.setTotalDsnAmt(ordDsnInfo.getDsnAmt().multiply(cnlQty));
                            }
                            dsnInfoList.add(ordDsnInfo);
                        }
                    }
                    
                    if(totalRmAmt != BigDecimal.ZERO) {
                        cnlAmt = totalRmAmt.divide(rmQty, BigDecimal.ROUND_UP).multiply(cnlQty).subtract(dsnAmt);
                    }

                    // 배송비조회하기 위해 set
                    ordPrdInfo.setCnlQty(cnlPrd.getCnlQty());
                    ordPrdInfo.setCnlAmt(cnlAmt);
                    ordPrdInfo.setDspAmt(ordPrdInfo.getDspAmt().divide(ordQty, BigDecimal.ROUND_UP).multiply(cnlQty));

                    // 반품배송비
                    if ("30".equals(svo.getCsTpCd()) || "25".equals(svo.getCsTpCd())) {
                    	// 배송지역구분코드 구하기 
						DeliveryFeeSVO dlvfSVO = new DeliveryFeeSVO();
						
						List<DeliveryFeeProductSVO> productSVOList = new ArrayList<>();
						
						DeliveryFeeProductSVO dlvfPrdSVO = new DeliveryFeeProductSVO();
						dlvfPrdSVO.setPrdId(cnlPrd.getPrdId());
						
						productSVOList.add(dlvfPrdSVO);
						
						dlvfSVO.setProductSVOList(productSVOList);
						
						// 반품 배송비 계산(제주/도서산산 포함)
						if (!StringUtils.isEmpty(svo.getNewZipNo())) {
							dlvfSVO.setZipNo(svo.getNewZipNo());
							dlvfSVO.setDlvBscAddr(svo.getNewLnmBscAddr());
						}else if (!StringUtils.isEmpty(svo.getNewCstDlvAddrId())) {
							dlvfSVO.setCstDlvAddrId(svo.getNewCstDlvAddrId());
						}else {
							dlvfSVO.setCstDlvAddrId(ordPrdInfo.getCstDlvAddrId());
						}
						
						cnlPrd.setDlvArTpCd(deliveryFeeMapper.selectDlvArTpCd(dlvfSVO));
                        
                        BigDecimal rtnDeliveryAmt = mypageOrderMapper.selectRtnDeliveryAmt(cnlPrd);
                        
                        if (rtnDeliveryAmt != null) {
                            rtnDlvfAmt = rtnDlvfAmt.add(rtnDeliveryAmt.multiply(cnlQty).multiply(BigDecimal.valueOf(-1)));
                        }
                    }
                }
            }
        }

        // 배송비 조회 목록
        List<DeliveryFeeSVO> deliveryFeeSVOS = new ArrayList<>();

        for (MypageOrderProductRVO ordPrdInfo : ordPrdInfoList) {
            if (ordPrdInfo.getRmQty()-ordPrdInfo.getCnlQty() > 0) {
                // 배송비조회 취소상품목록
                DeliveryFeeProductSVO deliveryFeeProductSVO = new DeliveryFeeProductSVO();
                deliveryFeeProductSVO.setPrdId(ordPrdInfo.getPrdId());
                deliveryFeeProductSVO.setUntSeq(ordPrdInfo.getUntSeq());
                deliveryFeeProductSVO.setOrdQty(ordPrdInfo.getRmQty()-ordPrdInfo.getCnlQty());
                deliveryFeeProductSVO.setOrdAmt(ordPrdInfo.getTotalRmAmt().subtract(ordPrdInfo.getCnlAmt()));

                // 배송비조회 배송지정보
                boolean flag = true;
                for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
                    if (deliveryFeeSVO.getCstDlvAddrId().equals(ordPrdInfo.getCstDlvAddrId())) {
                        List<DeliveryFeeProductSVO> temp = deliveryFeeSVO.getProductSVOList();
                        temp.add(deliveryFeeProductSVO);
                        deliveryFeeSVO.setProductSVOList(temp);

                        flag = false;
                        break;
                    }
                }
                if (flag) {
                    DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO(); // 배송 주소 세팅
                    deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(svo.getCstDlvAddrId()));
                    List<DeliveryFeeProductSVO> temp = new ArrayList<>();
                    temp.add(deliveryFeeProductSVO);
                    deliveryFeeSVO.setProductSVOList(temp);
                    deliveryFeeSVOS.add(deliveryFeeSVO);
                }
            }
        }

        // 배송비
        BigDecimal afTotalDlvf = BigDecimal.ZERO; // 변경된 전체 배송비
        SimpleDateFormat fm = new SimpleDateFormat("yyyyMMddHHmmss");

        if (deliveryFeeSVOS.size() != 0) {
            for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
            	deliveryFeeSVO.setOrgOrdDtm(fm.format(ordDetailInfo.getOrdDtm())); //원주문일시의 배송비데이터로 조회
            	deliveryFeeSVO.setOrdId(ordDetailInfo.getOrdId());  //원주문번호로 배송비일련번호 조회
                List<DeliveryFeeRVO> deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO); // 배송비 조회
                for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
                    if (deliveryFeeRVO.getRowspan() > 1 && deliveryFeeRVO.getRowRn() == deliveryFeeRVO.getRowspan()) {
                        afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
                    }
                    if (deliveryFeeRVO.getRowspan() <= 1) {
                        afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
                    }
                }
            }
        }

        // 원주문 배송비와 비교
        if (ordDetailInfo.getTotalDlvfAmt().compareTo(afTotalDlvf) != 0) {
            rvo.setTotalDlvfAmt(ordDetailInfo.getTotalDlvfAmt().subtract(afTotalDlvf));
        } else {
            rvo.setTotalDlvfAmt(BigDecimal.ZERO);
        }

        // 반품배송비
        if ("30".equals(svo.getCsTpCd())) {
            rvo.setRtnDlvfAmt(rtnDlvfAmt);
        }else if ("25".equals(svo.getCsTpCd())) {
            rvo.setTotalDlvfAmt(BigDecimal.ZERO);
            rvo.setRtnDlvfAmt(rtnDlvfAmt);
        }else {
            rvo.setRtnDlvfAmt(BigDecimal.ZERO);
        }
        
        // 결제상세 정렬
        Collections.sort(payInfoList, new Comparator<MypageOrderPayRVO>() {
            @Override
            public int compare(MypageOrderPayRVO o1, MypageOrderPayRVO o2) {
                if (Integer.parseInt(o1.getPayMnsCtlId()) > Integer.parseInt(o2.getPayMnsCtlId())) {
                    return 1;
                } else if (Integer.parseInt(o1.getPayMnsCtlId()) < Integer.parseInt(o2.getPayMnsCtlId())) {
                    return -1;
                } else {
                    return 0;
                }
            }
        });
        
        totalCnlAmt = ordAmt.subtract(dsnAmt).add(rvo.getTotalDlvfAmt()).add(rtnDlvfAmt);

        // 환불정보
        for (MypageOrderPayRVO payInfo : payInfoList) {
            
            if (totalCnlAmt.compareTo(BigDecimal.ZERO) == 0) {
                break;
            }
            
            if ("N".equals(payInfo.getCnlYn()) && payInfo.getRfnPssAmt().compareTo(BigDecimal.ZERO) > 0) {
                if ("02".equals(payInfo.getPayMnsCtlId())) {
                    if ("10".equals(payInfo.getPayStsCd())) {
                        if (payInfo.getClaimAmt().compareTo(totalCnlAmt) <= 0) {
                            payInfo.setBlanceAmt(payInfo.getClaimAmt());
                            payInfo.setRfnPssAmt(payInfo.getClaimAmt());
                            totalCnlAmt = totalCnlAmt.subtract(payInfo.getClaimAmt());
                        }else {
                            throw new RestException(HttpStatus.BAD_REQUEST, "부분취소 불가 오류");
                        }
                    }else {
                        if (payInfo.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
                            payInfo.setBlanceAmt(payInfo.getRfnPssAmt());
                            totalCnlAmt = totalCnlAmt.subtract(payInfo.getRfnPssAmt());
                        } else if (payInfo.getRfnPssAmt().compareTo(totalCnlAmt) > 0) {
                            payInfo.setBlanceAmt(totalCnlAmt);
                            totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
                        }
                    }
                }else {
                    if (payInfo.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
                        payInfo.setBlanceAmt(payInfo.getRfnPssAmt());
                        totalCnlAmt = totalCnlAmt.subtract(payInfo.getRfnPssAmt());
                    } else if (payInfo.getRfnPssAmt().compareTo(totalCnlAmt) > 0 && "Y".equals(payInfo.getParCnlPssYn())) {
                        payInfo.setBlanceAmt(totalCnlAmt);
                        totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
                    }
                }
            }

            if (payInfo.getBlanceAmt() != null && payInfo.getBlanceAmt().compareTo(BigDecimal.ZERO) > 0) {
                payInfo.setCncrId(svo.getCstId());
                payInfo.setInstprId(svo.getInstprId());
                payInfo.setMdfprId(svo.getInstprId());
                cnlPayInfoList.add(payInfo);
            }
        }

        // 환불계좌정보 필요 여부 : 무통장입금, 핸드폰익월결제
        boolean flag = false;
        for (MypageOrderPayRVO cnlPayInfo : cnlPayInfoList) {
            if ("02".equals(cnlPayInfo.getPayMnsCtlId())) {
                flag = true;
                break;
            }
            if ("10".equals(cnlPayInfo.getPayMnsCtlId())) {
                if (DateUtil.format(new Date(),"yyyyMM").equals(DateUtil.format(cnlPayInfo.getApvDtm(),"yyyyMM"))){
                    flag = true;
                    break;
                }
            }
        }
        
        if (flag) {
            // 환불계좌정보 조회
            RefundAccountSVO refundAccountSVO = new RefundAccountSVO();
            refundAccountSVO.setCstId(ordDetailInfo.getCstId());
            refundAccountSVO.setCurrentPage(1);
            refundAccountSVO.setRowsPerPage(1);
            refundAccountSVO.setRowsPerList(1);

            PagingVO<RefundAccountRVO> pagingVO = simpleMypageService.findRefundAccount(refundAccountSVO);

            if (pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
                rvo.setRefundAccount(pagingVO.getList().get(0));
            }
        }

        rvo.setOrdType(ordDetailInfo.getOrdType());
        rvo.setOrdAmt(ordAmt);
        rvo.setDsnAmt(dsnAmt);
        rvo.setTotalRmAmt(ordAmt.subtract(dsnAmt).add(rvo.getTotalDlvfAmt()).add(rtnDlvfAmt));
        rvo.setDsnList(dsnInfoList);
        rvo.setPayList(cnlPayInfoList);
        
        return rvo;
    }
    
}
