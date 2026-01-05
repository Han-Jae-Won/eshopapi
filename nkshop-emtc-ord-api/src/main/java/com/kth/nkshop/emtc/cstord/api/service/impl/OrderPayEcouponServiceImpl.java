package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.OrderPgRestException;
import com.kth.nkshop.emc.common.exception.OrderRestException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageOrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.PresentOrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.TempOrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.*;
import com.kth.nkshop.emtc.domain.common.MhowsResult;
import com.kth.nkshop.emtc.domain.cst.ktm.KTMRVO;
import com.kth.nkshop.emtc.domain.cst.ktm.KtMembersApiRequest;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMBSCouponSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMBSCouponsSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMBSResponseRVO;
import com.kth.nkshop.emtc.domain.giftishow.MyCouponVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.*;
import com.kth.nkshop.emtc.domain.ord.inipay.IniPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.inipay.IniPayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.*;
import com.kth.nkshop.emtc.domain.ord.orderPay.*;
import com.kth.nkshop.emtc.domain.ord.rm.SaveEcpnLimitVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelTransSVO;
import org.apache.commons.beanutils.BeanUtils;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageMapper;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.SaveECouponLogSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionOrdPmtAcpXSVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderInfoRVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderMappingSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockOrdSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.RegPayCdetSVO;

@Service
public class OrderPayEcouponServiceImpl extends OrderPayServiceAbstract {
    private static final Logger orderLog = LoggerFactory.getLogger("order.OrderPayEcouponServiceImpl");

    @Autowired
    private EcouponService ecouponService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private MypageMapper mypageMapper;

    @Autowired
    private PromotionService promotionService;

    @Autowired
    private MypageOrderMapper mypageOrderMapper;

    @Autowired
    private PresentOrderService presentOrderService;

    @Autowired
    private IniPayService iniPayService;

    @Autowired
    private KcpPayService kcpPayService;

    @Autowired
    private SmilePayService smilePayService;

    @Autowired
    private PresentOrderMapper presentOrderMapper;

    @Autowired
    private RestUtil restUtil;

    @Autowired
    private Aes256Cipher cipher;

    @Value("${mhows.mdcode}")
    private String mdcode;

    @Value("${api.custord.url}")
    private String apiCustOrdUrl;

    @Value("${batch.server.url}")
    private String batchServerUrl;    // 배치서버 호출을 위한 주소 추가 2021-05-24 by Andrew Kim

    @Autowired
    private StockService stockService;

    @Autowired
    private RmValidationService rmValidationService;

    @Autowired
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private KTMembersService ktMembersService;


    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(OrderPayEcouponServiceImpl.class);


    private final String RCVR_SPLIT_STR = "\\^";

    private String[] getRcvrSplit(String rcvr) {

        String[] arr = new String[2];
        if (rcvr == null) {
            return null;
        }
        if (rcvr.startsWith(RCVR_SPLIT_STR)) {  //이름없이 전화번호만 입력한 경우
            return new String[]{"", StringUtils.defaultString(rcvr.substring(1), "")};
        }
        if (rcvr.split(RCVR_SPLIT_STR).length == 2) {
            return new String[]{StringUtils.defaultString(rcvr.split(RCVR_SPLIT_STR)[0], ""), StringUtils.defaultString(rcvr.split(RCVR_SPLIT_STR)[1], "")};
        }
        return null;
    }

    private String[] getPhoneNumberSplit(String phoneNumber) {
        if (phoneNumber == null) {
            return null;
        }
        // 숫자 이외의 모든 문자 제거
        String cleanedNumber = phoneNumber.replaceAll("[^0-9]", "");

        if (cleanedNumber.length() == 11) {
            return new String[]{cleanedNumber.substring(0, 3),
                    cleanedNumber.substring(3, 7),
                    cleanedNumber.substring(7, 11)};
        } else if (cleanedNumber.length() == 10) {
            return new String[]{cleanedNumber.substring(0, 3),
                    cleanedNumber.substring(3, 7),
                    cleanedNumber.substring(7, 10)};
        } else {
            // 10자리나 11자리가 아닌 경우, 숫자만 남은 원본 문자열 반환
            return new String[]{"", "", cleanedNumber};
        }
    }


    @Override
    public void insertTempOrderEct(TempOrderSaveSVO tempOrderSaveSVO) throws RestException {

        PresentOrderMappingSVO presentOrder = null;

        //여기서 giftishow꾸미기에서 입력한 데이터로  tempOrderSaveSVO.getDeliveryList를 변경 처리 한다.  (emc_ord_bsc_dtl_t.rcvr_nm = 홍길동^010xxxxyyyy)
        List<Map<String, Object>> tempOrdList = orderPayMapper.selectAllGiftishowRcvrList(tempOrderSaveSVO.getTmpOrdSeq());
        List<TempOrderDeliverySVO> newDeliveryList = new ArrayList<TempOrderDeliverySVO>();
        TempOrderDeliverySVO newDelivery;
        try {

            if (tempOrdList != null && tempOrdList.size() > 0) {
                TempOrderDeliverySVO originalDelivery = tempOrderSaveSVO.getDeliveryList().get(0);

                for (Map<String, Object> tempOrd : tempOrdList) {

                    newDelivery = new TempOrderDeliverySVO();

                    //아래 재고 설절 변경시 (orderReceipt)  apache  beanUtils 사용..
                    //org.springframework.beans.BeanUtils.copyProperties(originalDelivery, newDelivery);
                    BeanUtils.copyProperties(newDelivery, originalDelivery);

                    String[] rcvr = getRcvrSplit(String.valueOf(tempOrd.get("RCVR_NM")));
                    if (rcvr == null) {
                        throw new RestException("가주문 테이블 수신자 정보 조회 에러");
                    }

                    newDelivery.setCngNm(rcvr[0]);
                    newDelivery.setCngMblTelno(rcvr[1]);

                    String[] mblPhoneArr = getPhoneNumberSplit(rcvr[1]);

                    if (mblPhoneArr == null) {
                        throw new RestException("가주문 테이블 수신자 핸드폰 번호 정보 조회 에러");
                    }

                    newDelivery.setCngMblIfyTelno(mblPhoneArr[0]);
                    newDelivery.setCngMblTelofTelNo(mblPhoneArr[1]);
                    newDelivery.setCngMblEchTelNo(mblPhoneArr[2]);
                    newDeliveryList.add(newDelivery);

                }
            } else {
                throw new RestException("가주문 테이블 조회 에러");
            }

            //수신자대상으로 만든 신규 주소지로 변경
            tempOrderSaveSVO.setDeliveryList(newDeliveryList);
        } catch (Exception e) {
            throw new RestException("가주문 수신자 대상 생성 에러");
        }

        // 휴대폰 번호가 유효하지 않으면 에러 발생시킴.
        /* b2c 미 사용 처리 안쓰는 api로 확인 2025.09.04
        if (tempOrderSaveSVO.getDeliveryList() != null && tempOrderSaveSVO.getDeliveryList().size() > 0) {
            for (TempOrderDeliverySVO tempOrderDeliverySVO : tempOrderSaveSVO.getDeliveryList()) {
                String phoneNo = tempOrderDeliverySVO.getCngMblTelno();
//                String phoneNo = tempOrderDeliverySVO.getCngMblIfyTelno() + tempOrderDeliverySVO.getCngMblTelofTelNo() + tempOrderDeliverySVO.getCngMblEchTelNo();

                AuthUserSVO svo = new AuthUserSVO();
                svo.setCtn(phoneNo);

                if (!ecouponService.authUser(svo)) {
                    LOG.info("insertTempOrderEct authUser custId : {}  cstIfyVal : {} phoneNo : {}", tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getCstIfyVal(), phoneNo);
                    throw new RestException(HttpStatus.BAD_REQUEST, "휴대폰 번호가 유효하지 않습니다.(" + phoneNo + ")");
                }
            }
        }
         */

        int delDeliveryCnt = tempOrderMapper.deleteTmpOrderDelivery(tempOrderSaveSVO);
        int delDeliveryFeeCnt = tempOrderMapper.deleteTmpOrderDeliveryFee(tempOrderSaveSVO);
        int delDeliveryProductCnt = tempOrderMapper.deleteTmpOrderDeliveryProduct(tempOrderSaveSVO);

        orderLog.debug("insertTempOrderEct custId : {}  cstIfyVal : {}  delDeliveryCnt : {}, delDeliveryFeeCnt : {}, delDeliveryProductCnt : {}, ", tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getCstIfyVal(),
                delDeliveryCnt, delDeliveryFeeCnt, delDeliveryProductCnt);


        //KSHOPSR-2400 배송지별 상품 복수배송지 처리 - 가주문상세 리스트
        List<TempOrderCouponRVO> allTempOrdList = orderPayMapper.selectAllTempOrdList(tempOrderSaveSVO.getTmpOrdSeq());
        LOG.info("tempOrderSaveSVO.getDeliveryList() >>>>>>>>>>>>>>> {}", tempOrderSaveSVO.getDeliveryList());
        for (TempOrderDeliverySVO tempOrderDeliverySVO : tempOrderSaveSVO.getDeliveryList()) {

            String cstId = StringUtils.isEmpty(tempOrderSaveSVO.getCstId()) ? tempOrderSaveSVO.getCstIfyVal() : tempOrderSaveSVO.getCstId();
            String newDlvpYn = StringUtils.isEmpty(tempOrderDeliverySVO.getCstDlvAddrId()) ? "Y" : "N";

            tempOrderDeliverySVO.setTmpOrdSeq(tempOrderSaveSVO.getTmpOrdSeq());
            tempOrderDeliverySVO.setCstId(cstId);
            tempOrderDeliverySVO.setInstprId(cstId);
            tempOrderDeliverySVO.setNewDlvpYn(newDlvpYn);

            tempOrderDeliverySVO.setBscAddrYn(CodeConstants.YN_N);
            tempOrderDeliverySVO.setDlvpSavYn(CodeConstants.YN_N);
            tempOrderDeliverySVO.setSafetyHdlvAddrYn(CodeConstants.YN_N);

            LOG.info(tempOrderDeliverySVO.toString());
            //배송지 저장
            tempOrderMapper.insertTmpOrderDelivery(tempOrderDeliverySVO);
            LOG.info(tempOrderDeliverySVO.toString());
            //배송비 저장(e쿠폰은 배송비 없슴)
            for (TempOrderDeliveryPrdSVO tempOrderDeliveryPrdSVO : tempOrderDeliverySVO.getProductList()) {

                //기프티쇼 주문서는 1개씩
                tempOrderDeliveryPrdSVO.setOrdQty(1);

                tempOrderDeliveryPrdSVO.setTmpOrdDlvpSeq(tempOrderDeliverySVO.getTmpOrdDlvpSeq());

                //KSHOPSR-2400 임시주문서(emc_ord_bsc_dtl_t)처럼 수량별로 데이터 저장
                int size = tempOrderDeliveryPrdSVO.getOrdQty();
                for (int i = 0; i < size; i++) {
                    LOG.info(">>>>>>>>>> allTempOrdList {} : {}", size, allTempOrdList);
                    //상품 저장
                    for (TempOrderCouponRVO allPrd : allTempOrdList) {
                        LOG.info(">>>>>>>>>> unitPrdId : {}, {}", allPrd.getUntPrdId(), tempOrderDeliveryPrdSVO.getUntPrdId());
                        if (allPrd.getUntPrdId().equals(tempOrderDeliveryPrdSVO.getUntPrdId())) {   //전체 임시주문데이터와 맞는 상품인지 확인
                            tempOrderDeliveryPrdSVO.setOrdQty(1);   //수량별이기 때문에 무조건 수량 1개
                            tempOrderDeliveryPrdSVO.setTmpOrdDtlSeq(allPrd.getTmpOrdDtlSeq()); //tmp_ord_dtl_seq 셋팅
                            allTempOrdList.remove(allPrd);  //셋팅한 데이터 삭제
                            break;
                        }
                    }
                    tempOrderMapper.insertTmpOrderDeliverProduct(tempOrderDeliveryPrdSVO);
                    LOG.info(">>>>>>>>>> allTempOrdList {} ", allTempOrdList);
                }

                LOG.info(tempOrderDeliveryPrdSVO.toString());
            }

        }

        //결제 수단 저장
        if (StringUtils.isNotEmpty(tempOrderSaveSVO.getCstId()) && tempOrderSaveSVO.getPgMidInfoSVO() != null && "Y".equals(tempOrderSaveSVO.getPgMidInfoSVO().getIsPayMnsSave())) {
            CustPayMeansSVO CustPayMeansSVO = new CustPayMeansSVO();
            CustPayMeansSVO.setCstId(tempOrderSaveSVO.getCstId());
            CustPayMeansSVO.setPayMnsCtlId(tempOrderSaveSVO.getPgMidInfoSVO().getPayMnsCtlId());//결제수단관리ID
            CustPayMeansSVO.setBnId(tempOrderSaveSVO.getPgMidInfoSVO().getBnId());//은행ID
            CustPayMeansSVO.setCrcCtlId(tempOrderSaveSVO.getPgMidInfoSVO().getCrcCtlId());//카드ID
            CustPayMeansSVO.setInstprId(tempOrderSaveSVO.getInstprId());
            CustPayMeansSVO.setMdfprId(tempOrderSaveSVO.getMdfprId());
            tempOrderMapper.insertCustPayMeans(CustPayMeansSVO);
        }

        //2020.06.18 NKSHOPEMC-454 재고선점방식 변경 - 상담수량 입력
        for (TempOrderDeliverySVO tempOrderDeliverySVO : tempOrderSaveSVO.getDeliveryList()) {
            for (TempOrderDeliveryPrdSVO product : tempOrderDeliverySVO.getProductList()) {
                StockOrdSVO stockOrdSVO = new StockOrdSVO();
                stockOrdSVO.setPrdId(product.getPrdId());
                stockOrdSVO.setUntPrdId(product.getUntPrdId());
                stockOrdSVO.setWhNo(product.getWhNo());
                stockOrdSVO.setOrdQtyTpCd(product.getOrdQtyTpCd());
                stockOrdSVO.setOrdId(tempOrderSaveSVO.getOrdId());
                stockOrdSVO.setOrdSeq(StringUtils.leftPad(String.valueOf(product.getTmpOrdDtlSeq()), 3, "0"));
                stockOrdSVO.setOrdQty(product.getOrdQty());
                stockOrdSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_100);
                stockOrdSVO.setPrdChcSeq(tempOrderMapper.selectPrdChcSeq());
                stockOrdSVO.setInstprId(product.getInstprId());
                stockOrdSVO.setMdfprId(product.getMdfprId());
                stockMapper.insertOrdStockDetail(stockOrdSVO);
            }
        }
    }

    @Override
    public OrderMasterSVO getOrderData(PayTransVO payTransVO) throws RestException {

        OrderMasterSVO orderMasterSVO = new OrderMasterSVO();
        orderMasterSVO.setOrdId(payTransVO.getOrdId());
        orderMasterSVO.setCstId(payTransVO.getCstId());
        orderMasterSVO.setOrdMdaTpCd(payTransVO.getOrdMdaTpCd());
        orderMasterSVO.setIpAddr(payTransVO.getIpAddr());
        orderMasterSVO.setNonCstNm(payTransVO.getNonCstNm());
        orderMasterSVO.setNonCstPhoneNo(payTransVO.getNonCstPhoneNo());
        orderMasterSVO.setNonCstEmail(payTransVO.getNonCstEmail());
        orderMasterSVO.setAcpWayTpCd(payTransVO.getAcpWayTpCd());
        orderMasterSVO.setInstprId(payTransVO.getInstprId());
        orderMasterSVO.setMdfprId(payTransVO.getMdfprId());

        //배송지 + 상품 + 할인 프로모션 + 배송비
        List<OrderDeliverySVO> orderDeliveryList = orderPayMapper.selectEcpnOrderDeliveryList(payTransVO.getTmpOrdSeq());

        if (orderDeliveryList != null && orderDeliveryList.size() > 0) {
            OrderDeliverySVO orderDeliverySVO = orderDeliveryList.get(0);
            if (StringUtil.isEmpty(payTransVO.getCstId())) {
                if (CodeConstants.YN_Y.equals(orderDeliverySVO.getLoginYn())) {
                    orderLog.info("##세션 비회원, 임시테이블 회원 PG cstId : {}, PG cstIfyVal : {}, cstId : {}", payTransVO.getCstId(), payTransVO.getCstIfyVal(), orderDeliveryList.get(0).getCstId());
                    throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
                }
            } else {
                if (StringUtil.isEmpty(orderDeliverySVO.getCstId())) {
                    orderLog.info("##세션 회원, 임시테이블 비회원 PG cstId : {}, PG cstIfyVal : {}, cstId : {}", payTransVO.getCstId(), payTransVO.getCstIfyVal(), orderDeliveryList.get(0).getCstId());
                    throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
                } else if (!payTransVO.getCstId().equals(orderDeliverySVO.getCstId())) {
                    orderLog.info("##세션 임시테이블 회원 아이디 불일치 PG cstId : {}, PG cstIfyVal : {}, cstId : {}", payTransVO.getCstId(), payTransVO.getCstIfyVal(), orderDeliveryList.get(0).getCstId());
                    throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
                }
            }
        }

        //        금액 계산
        BigDecimal supAmt = BigDecimal.ZERO;         //순금액
        BigDecimal vatAmt = BigDecimal.ZERO;         //부가세 금액
        List<String> usedCouponList = new ArrayList<String>();
        for (OrderDeliverySVO delivery : orderDeliveryList) {
            // KSHOPSR-1861 주문자명 변경
            orderMasterSVO.setChSndrNm(delivery.getSndrNm());

            if (delivery.getOrderProductList() != null && delivery.getOrderProductList().size() > 0) {
                for (OrderProductSVO product : delivery.getOrderProductList()) {
                    // KSHOPSR-1514 물류쪽 프로시저 호출시 ord_ord_bsc_d.ord_sts_cd값이 이미 20으로 데이터 입력 되어야함.
                    // orderComplete에 물류쪽 프로시저를  호출하게 되면 프로시저 실패시 rollback처리하면 PG승인건은 남아있게 됨, rollback처리 안하면 주문데이터중 물류데이터는 미입력됨  
                    // 그래서 orderReceipt에 프로시저 호출하게끔 처리하였으며,PG승인전에 ord_ord_bsc_d.ord_sts_cd값을  20으로 insert함
                    // product.setOrdStsCd(CodeConstants.ORD_STS_10); //주문상태 10:접수 : 결제가 완료되면 CASE에 따라 update
                    product.setOrdStsCd(CodeConstants.ORD_STS_20); //주문상태 20:접수 : 결제가 완료되면 CASE에 따라 update
                    product.setDlvMsgTpCd(delivery.getDlvMsgTpCd());
                    product.setDlvMsgCnn(delivery.getDlvMsgCnn());
                    if (!"Y".equals(product.getGfYn())) {
                        product.setOrgOrdId(product.getOrdId());  //원주문ID는 주문생성시 동일하게
                        product.setRmQty(product.getOrdQty());  //잔여수량은 주문수량으로
                        product.setOrdAmt(product.getSlPc().multiply(BigDecimal.valueOf(product.getOrdQty())));//주문금액
                        BigDecimal dsnAmt = BigDecimal.valueOf(0);
                        BigDecimal pnAlwnAmt = BigDecimal.valueOf(0);
                        BigDecimal couponAmt = BigDecimal.valueOf(0);
                        if (product.getOrderDiscountList() != null && product.getOrderDiscountList().size() > 0) {
                            List<OrderDiscountSVO> removeCouponList = new ArrayList<OrderDiscountSVO>();
                            for (OrderDiscountSVO discount : product.getOrderDiscountList()) {

                                discount.setTotalDsnAmt(discount.getDsnAmt());

                                //당사 공급사 부담금 계산  당사 0 공급사 0 이면 계산하지 않는다. 데이타 오류거나 사은품
                                if (discount.getShopBrnExAmt().compareTo(BigDecimal.ZERO) > 0 || discount.getDlrBrnExAmt().compareTo(BigDecimal.ZERO) > 0) {// 수수료율액 구분코드값이 정액인 경우에는 계산을 하지 않고 있는 값을 그대로 사용하고 정률인 경우에만 산식으로 계산하도록 수정 처리 추가 2020-04-20 by Andrew Kim
                                    if ("2".equals(discount.getFeeRtAmntTpCd())) {
                                        discount.setShopBrnExAmt(
                                                (
                                                        discount.getDsnAmt().multiply(
                                                                discount.getShopBrnExAmt().divide(discount.getShopBrnExAmt().add(discount.getDlrBrnExAmt()), 1, BigDecimal.ROUND_HALF_UP)
                                                        ).multiply(BigDecimal.valueOf(100))
                                                ).divide(BigDecimal.valueOf(100), 0, BigDecimal.ROUND_HALF_UP));
                                    }

                                    discount.setDlrBrnExAmt(discount.getDsnAmt().subtract(discount.getShopBrnExAmt()));
                                }

                                discount.setDlrId(product.getDlrId());

                                // 적립금 부여는 할인금액에서 제외한다.
                                if (CodeConstants.OFR_CLS_CLSF_CD_20.equals(discount.getOfrClsClsfCd())) {
                                    pnAlwnAmt = pnAlwnAmt.add(discount.getDsnAmt());
                                } else if (CodeConstants.OFR_CLS_CLSF_CD_50.equals(discount.getOfrClsClsfCd())) {
                                    //쿠폰은 하나의 상품에만 적용시킨다.
                                    if (usedCouponList.contains(discount.getCpnId() + "|" + discount.getCpnIseSeq())) {
                                        removeCouponList.add(discount);
                                    } else {
                                        couponAmt = couponAmt.add(discount.getDsnAmt());
                                        usedCouponList.add(discount.getCpnId() + "|" + discount.getCpnIseSeq());
                                    }
                                } else {
                                    dsnAmt = dsnAmt.add(discount.getDsnAmt());
                                }
                            }
                            //적용된 쿠폰은 삭제한다.(쿠폰은 하나의 상품에만 적용됨.)
                            for (OrderDiscountSVO discount : removeCouponList) {
                                product.getOrderDiscountList().remove(discount);
                            }
                        }
                        product.setPnAlwnAmt(pnAlwnAmt.toString());


                        product.setDsnAmt(dsnAmt.multiply(BigDecimal.valueOf(product.getOrdQty())).add(couponAmt));//할인금액
                        product.setTotalRmDsnAmt(dsnAmt.multiply(BigDecimal.valueOf(product.getOrdQty())).add(couponAmt)); //총잔여 할인금액

                        supAmt = product.getOrdAmt().subtract(product.getDsnAmt())
                                .divide((product.getTxtnRt().add(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(100))), BigDecimal.ROUND_HALF_UP
                                );
                        orderLog.debug("AMTordId : {} , supAmt : {}", product.getOrdId(), supAmt);
                        vatAmt = product.getOrdAmt().subtract(product.getDsnAmt()).subtract(supAmt);
                        orderLog.debug("AMTordId : {} , vatAmt : {}", product.getOrdId(), vatAmt);

                        product.setRlOrdVatAmt(vatAmt);//실제주문부가세금액
                        product.setTotalRmVatAmt(product.getRlOrdVatAmt());//총잔여부가세금액

                        product.setRlOrdNamt(supAmt);//실제주문순금액
                        product.setTotalRmNamt(product.getRlOrdNamt());//총잔여순금액

                        product.setDsnRt((dsnAmt.multiply(BigDecimal.valueOf(product.getOrdQty())).add(couponAmt)).multiply(BigDecimal.valueOf(100)).divide(product.getSlPc().multiply(BigDecimal.valueOf(product.getOrdQty())), 2, BigDecimal.ROUND_HALF_UP));//할인율
                        product.setRlOrdAmt(product.getSlPc().subtract(dsnAmt).multiply(BigDecimal.valueOf(product.getOrdQty())).subtract(couponAmt));//실제주문금액
                        //                        product.setSlsSplyAmt();//매출공급금액
                    }
                }
            }
        }

        // NKSHOPEMC-454 상담수량 로직변경 - PG연결후 재고체크 
        // 내가 잡은 상담수량은 제외하고 재고체크가 진행되어야 함
        // PG창에서 5분이상 경과시 배치로 재고테이블이 삭제되거나,재고조회함수(BO에서 몇분안에 있는 데이터만 조회) 호출시상담수량이 안잡혀 재고가 풀리게 되면 다른사용자가  주문완료하여 재고가 0이 되버린 상태임(내가 잡은 상담수량이 재고조회 함수 조회시 반영되지 않은 상태가 되버림)
        // 재고수량 조회후 내가 주문한 상담수량만큼 재고수량을 +해서 재고체크를 진행하려고 해도 위와 같은 케이스에선 실제 재고가 0이 되어버렸기 때문에 -재고가 발생됨 
        // 그래서 재고체크하기전에 내가 잡은 상담수량을 삭제후에 재고체크후 재고가 존재하는경우 orderReceipt()에서 재고수량(120)으로 insert처리 
        StockOrdSVO stockSVO = new StockOrdSVO();
        stockSVO.setOrdId(payTransVO.getOrdId());
        stockSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_100);
        stockMapper.deleteOrdStockDetail(stockSVO);

        //재고 체크
        List<OrderStockSVO> orderCheckStockList = stockMapper.selectOrderStockCheckList(payTransVO.getTmpOrdSeq());
        for (OrderStockSVO stock : orderCheckStockList) {
            stockService.getOrderStockCheck(stock);
        }

        //재고 가져오기
        List<OrderStockSVO> orderStockList = orderPayMapper.selectOrderStockList(payTransVO.getTmpOrdSeq());

        //        재고 넣기
        try {
            for (OrderDeliverySVO delivery : orderDeliveryList) {
                if (delivery.getOrderProductList() != null && delivery.getOrderProductList().size() > 0) {
                    delivery.setOrderProductList(setOrderStock(orderStockList, delivery));
                }
            }
        } catch (IllegalAccessException | InvocationTargetException e) {
            LOG.debug("getOrderData 재고 세팅 에러  cstId : {}", payTransVO.getCstId(), e);
            throw new RestException(HttpStatus.BAD_REQUEST, "재고 세팅 에러");
        }

        orderMasterSVO.setOrderDeliveryList(orderDeliveryList);
        return orderMasterSVO;

    }

    @Override
    public void orderReceipt(OrderMasterSVO orderMasterSVO, PayTransVO payTransVO) throws RestException {

        boolean nonCstYN = false;

        if (StringUtils.isEmpty(orderMasterSVO.getCstId())) {
            nonCstYN = true;
            orderMasterSVO.setCstId(createCstId(orderMasterSVO, payTransVO));
        }

        orderPayMapper.insertOrderMaster(orderMasterSVO);

        int ordSeq = 1;
        String upperOrdSeq = "";

        orderMasterSVO.setOrderType(CommonConstants.ORDER_TYPE_GIFTISHOW);

        LOG.info("\n\n>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>");
        LOG.info("orderDeliveryList => {}",orderMasterSVO.getOrderDeliveryList());
        LOG.info(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>\n\n");

        for (OrderDeliverySVO delivery : orderMasterSVO.getOrderDeliveryList()) {
            String cstDlvAddrId = "";

            // KSHOPSR-1745 집계테이블 미반영 KSHOPSR-1643 비회원 주문데이터 저장시 전화번호 이력테이블 동기화
            delivery.setCstId(orderMasterSVO.getCstId());

            Map<String, Object> insertMap = new HashMap<String, Object>();
            insertMap.put("cstId", delivery.getCstId());
            insertMap.put("telNo", delivery.getCngMblTelno());
            insertMap.put("instprId", orderMasterSVO.getInstprId());
            insertMap.put("mdfprId", orderMasterSVO.getMdfprId());

            if (nonCstYN) {
                LOG.info(">>>>>>>>>> Ecoupon insertMap", insertMap);
                try {
                    orderPayMapper.insertOrdCstTelnoH(insertMap);
                } catch (Exception e) {
                    LOG.error("Ecoupon receipt insertOrdCstTelnoH error : " + e.toString());
                }


                // 비회원 주문 시 고객 주문 집계 테이블 데이터 입력 추가 2020-10-28 by Andrew Kim
                Map<String, Object> prstMap = new HashMap<String, Object>();
                prstMap.put("cstId", delivery.getCstId());
                prstMap.put("instprId", orderMasterSVO.getInstprId());
                prstMap.put("mdfprId", orderMasterSVO.getMdfprId());

                int orderQty = 0;
                BigDecimal orderAmt = new BigDecimal(0);
                List<OrderProductSVO> orderProductList = delivery.getOrderProductList();

                if (null != orderProductList && 0 < orderProductList.size()) {
                    for (int i = 0; i < orderProductList.size(); i++) {
                        orderQty = orderQty + orderProductList.get(i).getOrdQty();
                        orderAmt = orderAmt.add(orderProductList.get(i).getRlOrdAmt());

                        LOG.info("=====orderQty : " + orderQty + "========orderAmt : " + orderAmt);
                    }

                    prstMap.put("ordQty", orderQty);
                    prstMap.put("ordAmt", orderAmt);
                } else {
                    prstMap.put("ordQty", 0);
                    prstMap.put("ordAmt", 0);
                }
                prstMap.put("ordQty", orderQty);
                prstMap.put("ordAmt", orderAmt);

                int dlvfAmt = 0;
                List<OrderDeliveryFeeSVO> deliveryFeeList = delivery.getOrderDeliveryFeeList();

                if (null != deliveryFeeList && 0 < deliveryFeeList.size()) {
                    for (int i = 0; i < deliveryFeeList.size(); i++) {
                        dlvfAmt += Integer.parseInt(deliveryFeeList.get(i).getDlvfAmt());
                    }
                }
                prstMap.put("dlvfAmt", dlvfAmt);

                if ("EC".equals(orderMasterSVO.getInstprId())) {
                    prstMap.put("intSlsTpCd", "02");
                    prstMap.put("rcntCnncMdaTpCd", "61");
                } else {
                    prstMap.put("intSlsTpCd", "03");
                    prstMap.put("rcntCnncMdaTpCd", "62");
                }

                try {
                    orderPayMapper.insertOrdCstOrdPrstS(prstMap);
                } catch (Exception e) {
                    LOG.error("Ecoupon receipt insertOrdCstOrdPrstS error : " + e.toString());
                }
            }

            delivery.setCstId(orderMasterSVO.getCstId());

            cstDlvAddrId = delivery.getCstDlvAddrId();

            //기프티쇼 주문서 템플릿 조회
            Map<String, Object> giftiTmpl = tempOrderMapper.selectTempGiftiTmplInfo(orderMasterSVO.getOrdId());

            orderLog.info("기프티쇼 템플릿 조회 >> {}", giftiTmpl);

            LOG.info("\n\n>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>");
            LOG.info("getOrderProductList => {}",delivery.getOrderProductList());
            LOG.info(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>\n\n");


            for (OrderProductSVO product : delivery.getOrderProductList()) {
                OrderProductSVO productTmp = new OrderProductSVO();

                productTmp = (OrderProductSVO) product.clone();

                if (!"Y".equals(productTmp.getGfYn())) {
                    upperOrdSeq = StringUtils.leftPad(String.valueOf(ordSeq), 3, '0');
                } else {
                    productTmp.setGfPrdtOrdSeq(upperOrdSeq);
                }
                productTmp.setCstDlvAddrId(StringUtils.defaultString(cstDlvAddrId, orderMasterSVO.getCstId() + "00001"));//고객배송주소ID
                productTmp.setInstprId(orderMasterSVO.getInstprId());//등록자
                productTmp.setMdfprId(orderMasterSVO.getMdfprId());//수정자
                productTmp.setCstId(orderMasterSVO.getCstId());//고객ID
                //productTmp.setPrdChcSeq("001");
                productTmp.setOrdQtyTpCd(product.getOrderStock().getOrdQtyTpCd()); //주문수량구분코드
                productTmp.setStkoClsfTpCd("110");//출고유형구분코드 일반추하로 하드 코드 확인 필요

                productTmp.setRcvrNm(delivery.getCngNm());
                productTmp.setCnselTelno(delivery.getCngMblIfyTelno() + delivery.getCngMblTelofTelNo() + delivery.getCngMblEchTelNo());

                LOG.debug("productTmp.getOrdAmt() : " + productTmp.getOrdAmt());
                LOG.debug("productTmp.getOrdQty() : " + productTmp.getOrdQty());
                LOG.debug("product.getOrdQty() : " + product.getOrdQty());

                // E쿠폰 한개 기준으로 금액 세팅.
                productTmp.setOrdAmt(productTmp.getOrdAmt().divide(BigDecimal.valueOf(productTmp.getOrdQty()), BigDecimal.ROUND_HALF_UP));//주문금액
                productTmp.setDsnAmt(productTmp.getDsnAmt().divide(BigDecimal.valueOf(product.getOrdQty()), BigDecimal.ROUND_HALF_UP));//할인금액
                productTmp.setTotalRmDsnAmt(productTmp.getTotalRmDsnAmt().divide(BigDecimal.valueOf(product.getOrdQty()), BigDecimal.ROUND_HALF_UP)); //총잔여 할인금액
                productTmp.setRlOrdVatAmt(productTmp.getRlOrdVatAmt().divide(BigDecimal.valueOf(product.getOrdQty()), BigDecimal.ROUND_HALF_UP));//실제주문부가세금액
                productTmp.setTotalRmVatAmt(productTmp.getTotalRmVatAmt().divide(BigDecimal.valueOf(product.getOrdQty()), BigDecimal.ROUND_HALF_UP));//총잔여부가세금액
                productTmp.setRlOrdNamt(productTmp.getRlOrdNamt().divide(BigDecimal.valueOf(product.getOrdQty()), BigDecimal.ROUND_HALF_UP));//실제주문순금액
                productTmp.setTotalRmNamt(productTmp.getTotalRmNamt().divide(BigDecimal.valueOf(product.getOrdQty()), BigDecimal.ROUND_HALF_UP));//총잔여순금액
                productTmp.setDsnRt(productTmp.getDsnAmt().multiply(BigDecimal.valueOf(100)).divide(product.getSlPc(), 2, BigDecimal.ROUND_HALF_UP));//할인율
                productTmp.setRlOrdAmt(product.getSlPc().subtract(productTmp.getDsnAmt()));//실제주문금액
                productTmp.setAcpWayTpCd(orderMasterSVO.getAcpWayTpCd()); //접수방법구분코드
                productTmp.setPayCmpDateCd(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payTransVO.getPayMnsCtlId()) ? "1" : "0");
                productTmp.setPnTrtTpCd(StringUtils.isBlank(payTransVO.getCstIfyVal()) ? "00" : "90"); //적립금대상구분코드 회원:00 비회원:90 적립금부여일경우만 들어가야할 것 같지만 일단 BO기준으로 넣음.

                //KSHOPSR-1406
                /*
                 * KSHOPSR-7225:2022.08.09:배송예정일적용.
                 */
                productTmp.setStkoArrDate(super.setStkoDlvArrDate(productTmp, false)); //출고예정일자
                //출고예정일자를 조회하지 못할경우 DateUtil에서 오류 
                if (StringUtil.isEmpty(productTmp.getStkoArrDate())) {
                    productTmp.setDlvArrDtm(productTmp.getStkoArrDate());
                } else {
                    //productTmp.setDlvArrDtm(DateUtil.addDate(Calendar.DATE, DateUtil.parse(productTmp.getStkoArrDate(), "yyyy-MM-dd"), 1, "yyyy-MM-dd"));     //배송예정일시 (출고예정일 + 1)
                    productTmp.setDlvArrDtm(super.setStkoDlvArrDate(productTmp, true));    //배송예정일시
                }


                for (int i = 1; i <= product.getOrdQty(); i++) { // E쿠폰은 하나씩.

                    productTmp.setOrdSeq(StringUtils.leftPad(String.valueOf(ordSeq++), 3, '0'));//주문일련번호
                    productTmp.setOrdQty(1);

                    // 매출공급금액
                    if (!"Y".equals(productTmp.getGfYn())) {
                        if (CodeConstants.PRS_CLSF_CD_00.equals(productTmp.getPrsClsfCd())) {
                            productTmp.setSlsSplyAmt(productTmp.getRlOrdNamt());
                        } else if (CodeConstants.PRS_CLSF_CD_10.equals(productTmp.getPrsClsfCd())) {
                            productTmp.setSlsSplyAmt(productTmp.getRlOrdNamt().subtract(productTmp.getPrsCost().multiply(BigDecimal.valueOf(productTmp.getOrdQty()))));
                        } else if (CodeConstants.PRS_CLSF_CD_20.equals(productTmp.getPrsClsfCd())) {
//                        ROUND( ( 실제주문금액- (매입가격(PRS_PC) * 주문수량) )/1 .1, 0)
                            productTmp.setSlsSplyAmt(
                                    (productTmp.getRlOrdAmt().subtract(
                                            productTmp.getPrsPc().multiply(BigDecimal.valueOf(productTmp.getOrdQty()))
                                    )
                                    ).divide(BigDecimal.valueOf(1.1), BigDecimal.ROUND_HALF_UP)
                            );
                        }
                    }

                    // MD 사용자 아이디 저장을 위한 조회 처리 추가 2020-12-18 by Andrew Kim
                    if (StringUtils.isNotEmpty(product.getPrdId())) {
                        String mdUsrId = "";
                        Map<String, Object> paramMap = new HashMap<String, Object>();
                        paramMap.put("prdId", productTmp.getPrdId());

                        mdUsrId = orderPayMapper.selectMdUsrId(paramMap);

                        if (null != mdUsrId && !"".equals(mdUsrId)) {
                            productTmp.setMdUsrId(mdUsrId);
                        }
                    }

                    //상품 기본 저장
                    productTmp.setPrdChcSeq(tempOrderMapper.selectPrdChcSeq());
                    // KSHOPSR-2205 선물하기 
                    productTmp.setGiftYn(CodeConstants.YN_N);
                    if (CommonConstants.ORDER_TYPE_PRESENT.equals(orderMasterSVO.getOrderType())) {
                        productTmp.setGiftYn(CodeConstants.YN_Y); // 선물하기 여부
                    }

                    orderPayMapper.insertOrderBaseProduct(productTmp);


                    //상품  저장
                    // 사은품 여부값이 Y인 경우는 사은품이므로 주문상품 상세 테이블에 저장하지 않도록 처리 추가 2020-03-05 by Andrew Kim
                    if (!"Y".equals(productTmp.getGfYn())) {
                        orderPayMapper.insertOrderProduct(productTmp);
                    }

                    //할인 저장
                    for (OrderDiscountSVO discount : productTmp.getOrderDiscountList()) {

                        if (CodeConstants.YN_Y.equals(discount.getLmtdQtyYn())) {
                            PromotionOrdPmtAcpXSVO ordPmtAcpXSVO = new PromotionOrdPmtAcpXSVO();
                            ordPmtAcpXSVO.setIntgEventId(discount.getIntgEventId());
                            ordPmtAcpXSVO.setOrdId(product.getOrdId());
                            ordPmtAcpXSVO.setPrdChcSeq(productTmp.getPrdChcSeq());
                            ordPmtAcpXSVO.setOrdSeq(productTmp.getOrdSeq());
                            ordPmtAcpXSVO.setOrdQty(productTmp.getOrdQty());
                            ordPmtAcpXSVO.setInstprId(orderMasterSVO.getInstprId());
                            ordPmtAcpXSVO.setMdfprId(orderMasterSVO.getMdfprId());

                            promotionService.insertOrdPmtAcpX(ordPmtAcpXSVO);
                        }

                        discount.setInstprId(orderMasterSVO.getInstprId());
                        discount.setMdfprId(orderMasterSVO.getMdfprId());
                        discount.setOrgOrdId(product.getOrdId());
                        discount.setOrgOrdSeq(productTmp.getOrdSeq());
                        discount.setPrdId(product.getPrdId());

                        orderPayMapper.insertDiscount(discount);

                        //적립금 부여 상세 저장
                        if (CodeConstants.OFR_CLS_CLSF_CD_20.equals(discount.getOfrClsClsfCd())) {
                            OrderPointSaveRVO orderPointSaveRVO = new OrderPointSaveRVO();
                            orderPointSaveRVO.setCstId(orderMasterSVO.getCstId());
                            orderPointSaveRVO.setOrdId(product.getOrdId());
                            orderPointSaveRVO.setOrdSeq(productTmp.getOrdSeq());
                            //orderPointSaveRVO.setPnAmt(BigDecimal.valueOf(0));
                            orderPointSaveRVO.setPnAmt(discount.getDsnAmt());    // E-쿠폰 주문 시 적립금 프로모션에 대해 적립금 지금 예상 금액이 0원으로 입력되는 오류 수정, 일반 상품과 동일하게 처리 2021-02-26 by Andrew Kim
                            orderPointSaveRVO.setPnAlwnRmAmt(discount.getDsnAmt());
                            orderPointSaveRVO.setPnHngSttCnn(discount.getCpnId());
                            orderPointSaveRVO.setTktNo(discount.getCpnId());
                            orderPointSaveRVO.setPnUseDdCunt(discount.getPnUseDdCunt());
                            orderPointSaveRVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPointSaveRVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPayMapper.insertSavePointDetail(orderPointSaveRVO);
                        }

                        //쿠폰 사용처리
                        if (CodeConstants.OFR_CLS_CLSF_CD_50.equals(discount.getOfrClsClsfCd())) {
                            discount.setIseCstId(orderMasterSVO.getCstId());
                            orderPayMapper.updateCouponUseYn(discount);
                        }
                    }

                    try {
                        StockOrdSVO stockOrdSVO = new StockOrdSVO();

                        BeanUtils.copyProperties(stockOrdSVO, product.getOrderStock());

                        stockOrdSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_120);
                        stockOrdSVO.setOrdSeq(productTmp.getOrdSeq());
                        stockOrdSVO.setOrdQty(productTmp.getOrdQty());
                        stockOrdSVO.setWhNo(product.getWhNo());
                        stockOrdSVO.setPrdChcSeq(productTmp.getPrdChcSeq());
                        stockMapper.insertOrdStockDetail(stockOrdSVO);
                    } catch (ReflectiveOperationException e) {
                        String cstIfyVal = "";
                        if (orderMasterSVO != null && orderMasterSVO.getPayTransVO() != null && orderMasterSVO.getPayTransVO().getCstIfyVal() != null) {
                            cstIfyVal = orderMasterSVO.getPayTransVO().getCstIfyVal();
                        }
                        LOG.info("orderReceipt insertOrdStockDetail custId : {},  cstIfyVal : {}, 재고 설정 변경 오류 : ", orderMasterSVO.getCstId(), cstIfyVal, e);
                        throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
                    }


                    //E쿠폰주문상세
                    OrderEcpnDetailVO orderEcpnDetailVO = new OrderEcpnDetailVO();

                    orderEcpnDetailVO.setOrdId(productTmp.getOrdId());
                    orderEcpnDetailVO.setOrdSeq(productTmp.getOrdSeq());
                    orderEcpnDetailVO.setInstprId(orderMasterSVO.getInstprId());
                    orderEcpnDetailVO.setMdfprId(orderMasterSVO.getMdfprId());

                    //e쿠폰 번호
                    StringBuffer ecpnNo = new StringBuffer();
                    ecpnNo.append(productTmp.getOrdId().substring(2)).append(productTmp.getOrdSeq()).append(i < 10 ? "0" + i : i);
                    orderEcpnDetailVO.setEcpnNo(ecpnNo.toString());


                    LOG.info("productTmp.getRcvrNm() => "+product.getRcvrNm());
                    String[] rcvr = getRcvrSplit(String.valueOf(product.getRcvrNm()));
                    LOG.info("productTmp.rcvr[0] => "+rcvr[0]);
                    LOG.info("productTmp.rcvr[1] => "+rcvr[1]);

                    orderEcpnDetailVO.setRcvrNm(rcvr[0]);
                    orderEcpnDetailVO.setMblTelno(rcvr[1]);
                    if(giftiTmpl.get("GIFT_CARD_CMMT") != null) {
                        orderEcpnDetailVO.setDstMsgCnn(String.valueOf(giftiTmpl.get("GIFT_CARD_CMMT")));
                    }

                    orderEcpnDetailVO.setDstTelno(String.valueOf(giftiTmpl.get("DST_TELNO")));

                    String tmplBkgDstYn = String.valueOf(giftiTmpl.get("BKG_DST_YN"));

                    if (CodeConstants.YN_Y.equals(tmplBkgDstYn)) {       //예약 발송
                        orderEcpnDetailVO.setEcpnDstStsCd(CodeConstants.ECPN_DST_STS_CD_20);
                        orderEcpnDetailVO.setEcpnBkgDstYn(CodeConstants.YN_Y);
                        orderEcpnDetailVO.setEcpnBkgDstDtm(String.valueOf(giftiTmpl.get("BKG_DST_DTM")));
                        orderMasterSVO.setGiftishowBkgDstDtm(String.valueOf(giftiTmpl.get("BKG_DST_DTM")));
                        orderMasterSVO.setAfterProcessTpCd(CodeConstants.AFTER_PROCESS_TP_CD_20);
                    } else {                                            //즉시 발송
                        orderEcpnDetailVO.setEcpnDstStsCd(CodeConstants.ECPN_DST_STS_CD_00);
                        orderEcpnDetailVO.setEcpnBkgDstYn(CodeConstants.YN_N);

                        orderMasterSVO.setAfterProcessTpCd(CodeConstants.AFTER_PROCESS_TP_CD_10);
                    }

                    orderPayMapper.insertEcpntOrderDetail(orderEcpnDetailVO);


                    // KSHOPSR-1514 E쿠폰 물류데이터 입력 오류 수정 (ord_ord_bsc_d 테이블에 ord_sts_cd값이 '20'으로 되어야 물류데이터 입력처리됨)
                    /* b2c tobe
                     즉시 발송 : 비동기 API처리
                     예약 발송 : 배치에서 실행

                    Map<String, Object> paramMap = new HashMap<String, Object>();
                    paramMap.put("ORD_CLSF_CD", CodeConstants.ORD_CLSF_10);
                    paramMap.put("USR_ID", payTransVO.getInstprId());
                    paramMap.put("ORD_ID", payTransVO.getOrdId());
            		
                    orderPayMapper.exceEcouponInvcStatus(paramMap);

                    int successCnt = Integer.parseInt(StringUtil.defaultString(paramMap.get("SUCCES_CNT"), "0"));
                    if (StringUtil.isEmpty(paramMap.get("RESULT_CODE")) || !"00000".equals(paramMap.get("RESULT_CODE")) || successCnt <= 0) {
                    	LOG.error(">>>물류데이터결과코드:{}, 결과메시지:{}, 결과성공횟수:{}", paramMap.get("RESULT_CODE"), paramMap.get("RESULT_ARGUMENTS"), paramMap.get("SUCCES_CNT"));
                    	throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "E쿠폰 물류데이터 입력에 실패하였습니다.");
                    }
                */
                }
                // KSHOPSR-11436 E쿠폰 제휴 주문시 제휴고객ID 등록누락 오류 수정
                if (StringUtils.isNotEmpty(productTmp.getAllCoUsrId())) {
                    orderPayMapper.insertOrderAllCtlX(productTmp);
                }
            }

        }

        //재고 상태 변경
        StockOrdSVO stockOrdSVO = new StockOrdSVO();
        stockOrdSVO.setOrdId(payTransVO.getOrdId());
        stockOrdSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_100);
        stockMapper.deleteOrdStockDetail(stockOrdSVO);
    }

    @Override
    public OrderMasterSVO orderComplete(PayTransVO payTransVO, OrderMasterSVO orderMasterSVO) throws RestException {
        PayTransVO rvo = null;

        /** E-쿠폰 발송 순서 변경 PG 승인 전 발송 시 PG 승인 실패 시 쿠폰 발송 취소가 되지 않는 경우가 있어 PG 승인 완료 후 발송으로 순서 변경 2021-05-14 by Andrew Kim
         List<OrderEcpnDetailVO> returnList = new ArrayList<>();
         //E쿠폰 발송.
         returnList = sendEcouopn(payTransVO, orderMasterSVO, returnList, 1);

         if(returnList != null && returnList.size() > 0) {
         returnList = sendEcouopn(payTransVO, orderMasterSVO, returnList, 2);

         if(returnList != null && returnList.size() > 0) {
         returnList = sendEcouopn(payTransVO, orderMasterSVO, returnList, 3);
         }
         }
         **/

        // 적립금 결제
        if (payTransVO.getUsePssPnAmt() != null && payTransVO.getUsePssPnAmt().compareTo(BigDecimal.ZERO) > 0) {
            super.orderPointUsePay(payTransVO, orderMasterSVO);
        }

        // 알파포인트 결제
        if (payTransVO.getUseAlphaPnAmt() != null && payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
            super.orderAlphaPointUsePay(payTransVO, orderMasterSVO);
        }

        //E쿠폰일때도 먼저 E쿠폰을 전송하기 때문에 전송시 필요한 PAY_ID를 먼저 채번한다.
        payTransVO.setPayId(orderPayMapper.selectPayId());

        LOG.info(">>>>>>>>>포인트로만 결제 여부 >>>>>>>>:{}", payTransVO.getOnlyPointYN());
        LOG.info(">>>>>>>>>적립금 결제금액 >>>>>>>>:{}", payTransVO.getUsePssPnAmt());
        LOG.info(">>>>>>>>>알파포인트 결제금액 >>>>>>>>:{}", payTransVO.getUseAlphaPnAmt());

        //PG 결제
        if (CodeConstants.YN_N.equals(payTransVO.getOnlyPointYN())) {
            try {

                // 앱결제페이인경우 승인처리 별도로 처리 (PG사 구분이 아니기때문에)
                if (PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(payTransVO.getPayMnsCtlId())) {
                    rvo = super.appPayResultTrans(payTransVO, orderMasterSVO);
                } else {
                    rvo = super.pgResultTrans(payTransVO, orderMasterSVO);
                }
//                rvo = super.pgResultTrans(payTransVO, orderMasterSVO);
                rvo.setUsePssPnAmt(payTransVO.getUsePssPnAmt());
                rvo.setUseAlphaPnAmt(payTransVO.getUseAlphaPnAmt());

                payTransVO.setTrstIdVal(rvo.getTrstIdVal());

                //throw new OrderPgRestException(500,"error");

            } catch (
                    OrderPgRestException e) { //NKSHOPEMC-491 결제데이터 누락된 주문생성 오류 수정 - 기존로직에서 최대한 영향 없이 진행하려고 신규Exception생성
                orderLog.info("orderComplete OrderPgRestException custId : {},  cstIfyVal : {}, e : {}", payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);

                // b2c 아래 로직 필요 없음(기프티쇼 주문서 비동기 처리 변경으로 인해..아직 발송전 상태)
                // E쿠폰 취소
                //ecpnOrderError(orderMasterSVO);

                //b2c 알파 포인트 취소 연동
                if (payTransVO.getUseAlphaPnAmt() != null && payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
                    super.orderAlphaPointUsePayCancel(payTransVO, orderMasterSVO);
                }

                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
            } catch (RestException e) {
                if (rvo != null) {
                    orderLog.info("orderComplete RestException custId : {},  cstIfyVal : {}, rvo : {}", payTransVO.getCstId(), payTransVO.getCstIfyVal(), rvo.toString(), e);
                } else {
                    orderLog.info("orderComplete RestException custId : {},  cstIfyVal : {}", payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
                }

                // b2c 아래 로직 필요 없음(기프티쇼 주문서 비동기 처리 변경으로 인해..아직 발송전 상태)
                // E쿠폰 취소
                //ecpnOrderError(orderMasterSVO);

                //b2c 알파 포인트 취소 연동
                if (payTransVO.getUseAlphaPnAmt() != null && payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
                    super.orderAlphaPointUsePayCancel(payTransVO, orderMasterSVO);
                }

                throw new OrderRestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getPayMessage());
            } catch (Exception e) {
                if (rvo != null) {
                    orderLog.info("orderComplete RestException custId : {},  cstIfyVal : {}, rvo : {}", payTransVO.getCstId(), payTransVO.getCstIfyVal(), rvo.toString(), e);
                } else {
                    orderLog.info("orderComplete RestException custId : {},  cstIfyVal : {}", payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
                }

                // b2c 아래 로직 필요 없음(기프티쇼 주문서 비동기 처리 변경으로 인해..아직 발송전 상태)
                // E쿠폰 취소
                //ecpnOrderError(orderMasterSVO);

                //b2c 알파 포인트 취소 연동
                if (payTransVO.getUseAlphaPnAmt() != null && payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
                    super.orderAlphaPointUsePayCancel(payTransVO, orderMasterSVO);
                }

                throw new OrderRestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getPayMessage());
            }

            //pg 연동은 잘 됐으나 오류 값이 리턴 됐을 경우 모두 rollback 한다.
            if (!rvo.isPayState()) {
                orderLog.info("orderComplete PayState custId : {},  cstIfyVal : {}, rvo : {}", payTransVO.getCstId(), payTransVO.getCstIfyVal(), rvo.toString());

                // b2c 아래 로직 필요 없음(기프티쇼 주문서 비동기 처리 변경으로 인해..아직 발송전 상태)
                // E쿠폰 취소
                //ecpnOrderError(orderMasterSVO);

                //b2c 알파 포인트 취소 연동
                if (payTransVO.getUseAlphaPnAmt() != null && payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
                    super.orderAlphaPointUsePayCancel(payTransVO, orderMasterSVO);
                }

                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getPayMessage());
            }
            orderMasterSVO.setPayTransVO(rvo);
        } else {
            orderMasterSVO.setPayTransVO(payTransVO);
        }

        //insertEcpnPrchLmtX E쿠폰구매제한내역
        insertAccntEcpnPrchLmtX(payTransVO, orderMasterSVO);

        //결제완료시 쿠폰발급.
        if (StringUtils.isNotBlank(payTransVO.getCstId())) {
            super.getDownload1415CouponList(payTransVO, orderMasterSVO);
        }

        try {

            //50건 이상 대량발송 시 구매자 번호로 발송 안내
            if (orderMasterSVO.getOrderDeliveryList().size() >= CodeConstants.GFTS_MMS_NOTI_HEAVY_ORDER_CNT) {

                Map<String, Object> paramMap = new HashMap<String, Object>();
                paramMap.put("CST_ID", orderMasterSVO.getCstId());
                paramMap.put("CUR_ORD_ID", orderMasterSVO.getOrdId());
                paramMap.put("LIMIT_CNT", CodeConstants.GFTS_MMS_NOTI_HEAVY_ORDER_CNT);
                paramMap.put("GFTS_MMS_SENDER_DEFAULT_NO", CodeConstants.GFTS_MMS_SENDER_DEFAULT_NO);
                int over50Cnt = orderPayMapper.selectOrdCntOver50PerDay(paramMap);
                if (over50Cnt == 0) {
                    //발송번호 조회
                    OrderEcpnDetailVO ordEcpnTemplate = orderPayMapper.selectEcpnTemplate(orderMasterSVO.getOrdId());

                    orderMasterSVO.setNonCstPhoneNo(ordEcpnTemplate.getDstTelno());

                    //50건 이상 대량발송 시 구매자 번호로 발송 안내
                    SMSSendSVO<OrderMasterSVO> smsSVO = new SMSSendSVO<>();
                    smsSVO.setCustId(orderMasterSVO.getCstId());
                    smsSVO.setData(orderMasterSVO);
                    smsSVO.setSmsKnd("order_complete_ecoupon_heavy_order");
                    messageService.sendSms(smsSVO);

                }
            }
        }catch(Exception e) {
            LOG.error("SEND HEAVY SMS ERROR custId : {}, cstIfyVal : {} :", payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
        }

        try {

            //예약 주문 여부 판단 후 알림톡 설정
            //사람수로 구분시 : orderDeliveryList.cngMblTelNo로 구분..
            //주문건수로 구분시 : orderDeliveryList의 사이즈로
            //즉시발송
            if(orderMasterSVO.getAfterProcessTpCd() != null && CodeConstants.AFTER_PROCESS_TP_CD_10.equals(orderMasterSVO.getAfterProcessTpCd())) {
                //SMS 또는 알림톡(주문자 알림톡/SMS) - 1186 변경
                Map<String, String> distinctMap = new HashMap<>();
                orderMasterSVO.getOrderDeliveryList().forEach(orderDeliveryVO -> {
                    distinctMap.put(orderDeliveryVO.getCngMblTelno(), "");
                });

                String smsKnd = "order_complete_ecoupon";
                if(distinctMap.size() > 1) {
                    smsKnd = "order_complete_ecoupon_multi";
                }

                SMSSendSVO<OrderMasterSVO> smsSVO = new SMSSendSVO<>();
                smsSVO.setCustId(orderMasterSVO.getCstId());
                smsSVO.setData(orderMasterSVO);
                smsSVO.setSmsKnd(smsKnd);
                messageService.sendSms(smsSVO);

            } else if(orderMasterSVO.getAfterProcessTpCd() != null && CodeConstants.AFTER_PROCESS_TP_CD_20.equals(orderMasterSVO.getAfterProcessTpCd())) {
                //예약발송
                Map<String, String> distinctMap = new HashMap<>();
                orderMasterSVO.getOrderDeliveryList().forEach(orderDeliveryVO -> {
                    distinctMap.put(orderDeliveryVO.getCngMblTelno(), "");
                });

                String smsKnd = "order_bkg_complete_ecoupon";
                if(distinctMap.size() > 1) {
                    smsKnd = "order_bkg_complete_ecoupon_multi";
                }

                //SMS 또는 알림톡(예약 주문자 알림톡/SMS)
                SMSSendSVO<OrderMasterSVO> smsSVO = new SMSSendSVO<>();
                smsSVO.setCustId(orderMasterSVO.getCstId());
                smsSVO.setData(orderMasterSVO);
                smsSVO.setSmsKnd(smsKnd);
                messageService.sendSms(smsSVO);
            }

            /* b2c 미사용 - e쿠폰 상품은 선물하기 없음
            // E쿠폰 선물 수락자 알림톡/SMS
            if (CommonConstants.ORDER_TYPE_PRESENT.equals(orderMasterSVO.getOrderType())) {
                // 선물조회 URL
                String presentShortUrl = presentOrderService.getPresentShortUrl(orderMasterSVO.getOrdId());
                LOG.info(">>>>>>>>>>>>>>>>>선물 조회 URL : {} ", presentShortUrl);
                orderMasterSVO.setPresentShortUrl(presentShortUrl);

                List<OrderDeliverySVO> orderDeliveryList = orderMasterSVO.getOrderDeliveryList();

                // 선물수락자 정보 - 선물하기는 복수배송지 지원안함
                for (OrderDeliverySVO delivery : orderDeliveryList) {
                    orderMasterSVO.setPresentSendPhoneNo(delivery.getCngMblTelno());
                    orderMasterSVO.setPresentReceiverNm(delivery.getCngNm());
                }

                LOG.info(">>>>>>>>>>>>>>>>>선물 수락자 정보: 이름:{}, 전화번호:{} ", orderMasterSVO.getPresentReceiverNm(), orderMasterSVO.getPresentSendPhoneNo());
                SMSSendSVO<OrderMasterSVO> smsPresentSVO = new SMSSendSVO<>();
                smsPresentSVO.setCustId(orderMasterSVO.getCstId());
                smsPresentSVO.setData(orderMasterSVO);
                smsPresentSVO.setPresentSendYN("Y");
                smsPresentSVO.setSmsKnd("order_present_ecoupon_send");
                messageService.sendSms(smsPresentSVO);
            }
             */
            
            // 제휴 마케팅 문자/알림톡 발송 대상 여부 확인 후 제휴 마케팅 문자/알림톡 발송 처리 추가 2022-03-21 by Andrew Kim
            List<Map<String, Object>> chkList = new ArrayList<Map<String, Object>>();

            try {
                // 제휴 마케팅 정보 확인
                chkList = promotionService.chkAllianceMktYn();

                // 제휴 마케팅 정보가 있을 경우 마케팅 문자 발송 처리 추가
                if (null != chkList && 0 < chkList.size()) {
                    for (int i = 0; i < chkList.size(); i++) {
                        // 스케줄 타입을 확인하여 0인 경우만 즉시 발송에 해당, 1인 경우는 예약 발송 2022-04-06 by Andrew Kim
                        if (null != chkList.get(i).get("SCHEDULE_TYPE") && !"".equals(chkList.get(i).get("SCHEDULE_TYPE"))) {
                            if ("0".equals(chkList.get(i).get("SCHEDULE_TYPE"))) {
                                Map<String, Object> paramMap = new HashMap<String, Object>();
                                paramMap.put("cstId", String.valueOf(orderMasterSVO.getCstId()));
                                paramMap.put("allMktgId", String.valueOf(chkList.get(i).get("ALL_MKTG_ID")));
                                paramMap.put("dplcSnPhbtMmsCunt", Integer.parseInt(String.valueOf(chkList.get(i).get("DPLC_SN_PHBT_MMS_CUNT"))));

                                List<Map<String, Object>> allMktCstList = new ArrayList<Map<String, Object>>();

                                // 제휴 마케팅 문자/알림톡 발송 대상자 조회
                                allMktCstList = orderPayMapper.selectAllianceMktCstInfo(paramMap);

                                // 제휴 마케팅 문자/알림톡 발송 대상자인 경우 문자/알림톡 발송 추가
                                if (null != allMktCstList && 0 < allMktCstList.size()) {
                                    for (int j = 0; j < allMktCstList.size(); j++) {
                                        SMSSendSVO<OrderMasterSVO> allSmsSVO = new SMSSendSVO<>();
                                        allSmsSVO.setCustId(orderMasterSVO.getCstId());
                                        allSmsSVO.setData(orderMasterSVO);
                                        allSmsSVO.setMsgTmplSeq(String.valueOf(chkList.get(i).get("MSG_TMPL_SEQ")));
                                        //allSmsSVO.setAllMktLinkUrl(String.valueOf(chkList.get(i).get("LNK_URL_ADDR")));
                                        allSmsSVO.setCallBack(String.valueOf(chkList.get(i).get("CLBK_TELNO")));
                                        allSmsSVO.setSmsKnd("all_mkt");
                                        messageService.sendSms(allSmsSVO);

                                        // 이력 테이블에 입력 처리 추가 2022-04-04 by Andrew Kim
                                        Map<String, Object> insertMap = new HashMap<String, Object>();
                                        insertMap.put("cstId", orderMasterSVO.getCstId());
                                        insertMap.put("rcvMblTelNo", allMktCstList.get(j).get("CNG_MBL_TELNO"));
                                        insertMap.put("allMktgId", String.valueOf(chkList.get(i).get("ALL_MKTG_ID")));
                                        insertMap.put("instprId", orderMasterSVO.getInstprId());

                                        orderPayMapper.insertAllMktgSmsHistory(insertMap);
                                    }
                                }
                            } else {
                                // 스케줄 타입이 1인 경우는 예약 발송이므로 예약 발송 시간을 세팅하여 발송 처리 필요 2022-04-06 by Andrew Kim
                            }
                        }
                    }
                }
            } catch (Exception e) {
                LOG.error("=====Error : " + e.toString());
            }

        } catch (Exception e) {
            LOG.error("SEND SMS ERROR custId : {}, cstIfyVal : {} :", payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
        }

        //메일전송.
        super.sendEmail(payTransVO, orderMasterSVO);

        //regPayCdet 호출 해 주기
        ifRegPayCdet(orderMasterSVO);


        LOG.info("### SessionUtil.getKtmYn() > "+SessionUtil.getKtmYn());
        //KTMEMBERSHIP  -  payTransVO.ktPromoDsnSeq  payTransVO.ktPromoDsnAmt
        if(payTransVO.getKtPromoDsnSeq() != null
                && !"".equals(payTransVO.getKtPromoDsnSeq())
                && payTransVO.getKtPromoDsnAmt() != null
                && !"0".equals(payTransVO.getKtPromoDsnAmt())
                && !"".equals(payTransVO.getKtPromoDsnAmt())
                && "Y".equals(SessionUtil.getKtmYn())
        ) {
            //KT프로모션 ID와 비교 해서 같으면 처리 한다.
            String ktProIntgEventId = payTransVO.getKtPromoDsnSeq();

            for(OrderDeliverySVO delivery : orderMasterSVO.getOrderDeliveryList()) {
                for(OrderProductSVO product : delivery.getOrderProductList()) {
                    for(OrderDiscountSVO discount : product.getOrderDiscountList()) {
                        if(ktProIntgEventId.equals(discount.getIntgEventId())) {
                            ifKtPromoPointUse(payTransVO, discount.getOrgOrdSeq(), discount.getDsnAmt());
                        }
                    }
                }
            }

        }

        return orderMasterSVO;
    }

    private void ifKtPromoPointUse(PayTransVO payTransVO, String orgOrdSeq, BigDecimal dsnAmt) {
        try {
            LOG.info("\n\n>>>>>> ktPromoPointUse 처리 [S] !! {}",payTransVO);

            //회원 정보 조회
            String cstId = payTransVO.getCstId();
            Map<String, Object> cstCrtfMap = orderPayMapper.selectCstCrtfInfo(cstId);

            if(cstCrtfMap != null ) {

                Map<String, Object> ordDsnMap = new HashMap<String, Object>();
                ordDsnMap.put("ordId", payTransVO.getOrdId());
                ordDsnMap.put("orgOrdSeq", orgOrdSeq);
                ordDsnMap.put("ktProIntgEventId", payTransVO.getKtPromoDsnSeq());

                String ordDsnSeq = orderPayMapper.selectOrdDsnSeq(ordDsnMap);

                String cstIpinCiNo = String.valueOf(cstCrtfMap.get("IPIN_CI_NO"));

                KtMembersApiRequest.UsePoint req = new KtMembersApiRequest.UsePoint();
                req.setCstId(cstId);
                req.setIpinCi(cstIpinCiNo);
                req.setCrtfTelNo(String.valueOf(cstCrtfMap.get("CRTF_TELNO")));
                req.setOrdPoint(StringUtil.defaultString(dsnAmt, "0"));
                req.setCoorpCoOrdNo(ordDsnSeq);


                KTMRVO ktMembersResult = ktMembersService.usePoints(req);

                LOG.info("ktMembersResult : {}", ktMembersResult);

                //성공시 ORD_ORD_DSN_D테이블이  ALL_ORD_NO 업데이트 처리
                if(CodeConstants.KTMEMBERS_API_RESULT_CODE_SUCCESS.equals(ktMembersResult.getResultCode())) {
                    String allOrdNo = null;
                    try {
                        KTMRVO.UsePoint usePoint = ktMembersResult.getUsePoint();

                        allOrdNo = usePoint.getOrdNo();
                    } catch(Exception e) {
                        LOG.error("KT MEMBERSHIP 포인트 사용 요청 처리 실패!");
                    }

                    if(allOrdNo != null ) {

                        Map<String, Object> ordDsnDMap = new HashMap<String, Object>();
                        ordDsnDMap.put("MDFPR_ID", payTransVO.getMdfprId());
                        ordDsnDMap.put("ALL_ORD_NO", allOrdNo);
                        ordDsnDMap.put("ORG_ORD_ID", payTransVO.getOrdId());
                        ordDsnDMap.put("ORD_DSN_SEQ", ordDsnSeq);
                        ordDsnDMap.put("INTG_EVENT_ID", payTransVO.getKtPromoDsnSeq());

                        int tf = orderPayMapper.updateOrdOrdDsnDKtOrdNo(ordDsnDMap);
                    }
                } else {
                    LOG.error("ktMembersResultMap : {}", ktMembersResult);
                    LOG.error("KT_MEMBERS_PROMOTION USE POINT API FAIL!!");
                }

            }


        } catch(Exception e) {
            LOG.error("\n\n>>>>>>> ktPromoPointUse 실패!!!!", e);
        }
        LOG.info("\n\n>>>>>> ktPromoPointUse 처리 [E] !! ");

    }

    private void ifRegPayCdet(OrderMasterSVO orderMasterSVO) {
        try {
            LOG.info("\n\n>>>>>> regPayCdet 처리 [S] !! {}", orderMasterSVO);

            List<Map<String, Object>> payResultList = orderPayMapper.getPayInfoByOrdId(orderMasterSVO.getOrdId());

            Map<String, Object> giftishowConvMap;
            for (Map<String, Object> payResultInfo : payResultList) {

                LOG.info(">>>>>>> 처리대상 :  {}",payResultInfo);
                giftishowConvMap = convertGiftishowPayInfo(payResultInfo);

                RegPayCdetSVO regParam = new RegPayCdetSVO();
                regParam.setOrdId(orderMasterSVO.getOrdId());
                regParam.setPayCd(orderMasterSVO.getOrdId());
                regParam.setTotalAmt(String.valueOf(payResultInfo.get("TOTAL_AMT")));//총주문금액
                regParam.setMediaPayMeansCd(String.valueOf(giftishowConvMap.get("MEDIA_PAY_MEANS_CD")));//매체 결제 수단코드 (포인트유상:09, PG:97)
                regParam.setPgTypeCd(String.valueOf(giftishowConvMap.get("PG_TYPE_CD")));//PG사코드 (01:이니시스 , 12: KICC)
                regParam.setPgPayTypeCd(String.valueOf(giftishowConvMap.get("PG_PAY_TYPE_CD")));//PG결제 수단코드 (02:신용카드, 03:게좌이체)
                regParam.setPaySprtonCd("01");//구매
                regParam.setPayStatusCd("01");//완료
                regParam.setPayRstCd("0000");
                regParam.setPayRstMsg("Success");
                regParam.setPayApprvNo(String.valueOf(payResultInfo.get("APV_NO")));
                regParam.setPayAmt(String.valueOf(payResultInfo.get("CLAIM_AMT")));//결제 수단별 결제 금액
                regParam.setPayDtm(getDateTimeFormatter(String.valueOf(payResultInfo.get("APV_DTM")), "yyyyMMddHHmmss"));//결제 완료 시간  (PG결제 완료 시간)
                regParam.setPgMid(String.valueOf(payResultInfo.get("MID")));
                regParam.setSiteTypeCd("03");//B2C
                regParam.setMemId(orderMasterSVO.getCstId());
                regParam.setMediaMemTypeCd("01");                   //매체회원유형코드
                regParam.setInstprId(String.valueOf(payResultInfo.get("INSTPR_ID")));
                regParam.setMdfprId(String.valueOf(payResultInfo.get("INSTPR_ID")));

                MhowsResult resultVo = ecouponService.regPayCdet(regParam);

                LOG.info(">>>>>>>  regPayCdet resultVo : {}", resultVo);
            }
        } catch (Exception e) {
            LOG.error("\n\n>>>>>>> regPayCdet 실패!!!!", e);
        }
        LOG.info("\n\n>>>>>> regPayCdet 처리 [E] !! ");
    }

    private List<OrderEcpnDetailVO> sendEcouopn(PayTransVO payTransVO, OrderMasterSVO
            orderMasterSVO, List<OrderEcpnDetailVO> list, int tryCnt) throws RestException {
        List<OrderEcpnDetailVO> orderEcpnDetailList = null;
        List<OrderEcpnDetailVO> successList = new ArrayList<>();
        List<OrderEcpnDetailVO> returnList = new ArrayList<>();
        boolean cancel = false;

        if (list != null && list.size() > 0) {
            successList.addAll(list);
        }
        //E쿠폰 발송
        try {
            //String  couponSendSeq = "001";
            orderEcpnDetailList = orderPayMapper.getECouponList(payTransVO.getOrdId());
            //int i = 0;

            for (OrderEcpnDetailVO orderEcpnDetailVO : orderEcpnDetailList) {
                //String trId = orderEcpnDetailVO.getOrdId()+ orderEcpnDetailVO.getOrdSeq() + couponSendSeq;
                MhowsRequestResponse mhowsRequestResponse = null;

                RequestEcouponSVO requestEcouponSVO = new RequestEcouponSVO();
                requestEcouponSVO.setMsg(orderEcpnDetailVO.getDstMsgCnn() + "\nFrom." + orderEcpnDetailVO.getSndrNm());
                requestEcouponSVO.setTitle("KT알파 쇼핑 기프티쇼 도착"); // AS-IS
                requestEcouponSVO.setCallback(orderMasterSVO.getNonCstPhoneNo());
                requestEcouponSVO.setGoodsId(orderEcpnDetailVO.getDlrPrdId());
                requestEcouponSVO.setPhoneNo(orderEcpnDetailVO.getMblTelno());
                requestEcouponSVO.setTrId(orderEcpnDetailVO.getEcpnNo());
                requestEcouponSVO.setPrdId(orderEcpnDetailVO.getPrdId());
                requestEcouponSVO.setGubun("N");
                requestEcouponSVO.setUserId(orderMasterSVO.getCstId());
                //requestEcouponSVO.setAutoRefundFlag("E");	//E:추후신청(default), G:기쇼포인트, D:기부하기
                //requestEcouponSVO.setBannerId(bannerId);
                //requestEcouponSVO.setEncFlag(encFlag);
                requestEcouponSVO.setPayId(payTransVO.getOrdId());
                //KSHOPSR-168 E쿠폰 핀번호 수신되는 오류 수정
                requestEcouponSVO.setSmsFlag("N");
                requestEcouponSVO.setOrdId(payTransVO.getOrdId());
                //requestEcouponSVO.setTemplateId(templateId);
                //requestEcouponSVO.setVoucherFlag(voucherFlag);

                mhowsRequestResponse = ecouponService.requestEcoupon(requestEcouponSVO);
                boolean sendResult = StringUtils.isNotBlank(mhowsRequestResponse.getResult().getCode()) && "1000".equals(mhowsRequestResponse.getResult().getCode());

                try {
                    /* E쿠폰연동로그 저장 */
                    SaveECouponLogSVO saveECouponLogSVO = new SaveECouponLogSVO();
                    saveECouponLogSVO.setOrdId(orderEcpnDetailVO.getOrdId());                                            //주문아이디
                    saveECouponLogSVO.setOrdSeq(orderEcpnDetailVO.getOrdSeq());                                            //주문일련번호
                    saveECouponLogSVO.setEcpnDstSeq(orderEcpnDetailVO.getEcpnDstSeq());                                    //E쿠폰발송일련번호
                    saveECouponLogSVO.setCstId(orderMasterSVO.getCstId());                                                //고객ID
                    saveECouponLogSVO.setMblTelno(orderEcpnDetailVO.getMblTelno());                                    //휴대전화번호
                    saveECouponLogSVO.setReqsTypeVal("coupon_send");                                                    //요청타입값 couponCancel
                    if (null != mhowsRequestResponse.getValue().getTrId() && !"".equals(mhowsRequestResponse.getValue().getTrId())) {
                        //saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + mdcode + "&tr_id=" + mhowsRequestResponse.getValue().getTrId());                        //연동파라미터내용
                        saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + mdcode + "&tr_id=");
                    } else {
                        saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + mdcode + "&tr_id=");
                    }
                    saveECouponLogSVO.setHngRslCdVal(sendResult ? "1000" : "9999");    //처리결과코드
                    saveECouponLogSVO.setHngRslCnn(sendResult ? "전송성공" : "전송실패");    //처리결과내용
                    saveECouponLogSVO.setInstprId(orderMasterSVO.getInstprId());

                    restUtil.sendPOSTRestFul(apiCustOrdUrl + "/ecoupon/setECouponSendHistory", saveECouponLogSVO, RestResponse.class, restUtil.getHeader()).getBody();
                } catch (Exception e) {
                    LOG.info("E쿠폰연동로그 저장 에러:{}", e);
                }

                //if(sendResult && i < 3) {
                if (sendResult) {
                    OrderEcpnDetailVO successVO = new OrderEcpnDetailVO();
                    successVO.setOrdId(orderEcpnDetailVO.getOrdId());
                    successVO.setOrdSeq(orderEcpnDetailVO.getOrdSeq());
                    successVO.setEcpnDstSeq(orderEcpnDetailVO.getEcpnDstSeq());
                    successVO.setEcpnDstStsCd(CodeConstants.ECPN_DST_STS_CD_40);
                    successVO.setEcpnNo(mhowsRequestResponse.getValue().getCtrId());
                    successVO.setMdfprId(orderMasterSVO.getMdfprId());

                    orderPayMapper.updateEcpntOrderDetail(successVO);

                    //전송실패 대비하여 취소를 위해 trId 저장.
                    orderEcpnDetailVO.setTrId(mhowsRequestResponse.getValue().getTrId());
                    successList.add(orderEcpnDetailVO);
                } else {
                    // 전송실패 건이 있으면 모두 취소함.
                    cancel = true;
                    break;
                }

                //i++;
            }

        } catch (Exception e) {
            LOG.info("sendEcouopn custId : {}, cstIfyVal : {}  ## E쿠폰 발송 실패!! ", payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
            if (tryCnt == 3) {
                cancel = true;
            } else {
                //retry = true; // 외부 요인에 의해 발송 실패됐을 경우 다시 시도함.
                returnList.addAll(successList);
            }
        }

        // 전송 성공 건 모두 취소함.
        LOG.info(">>>>>>successList>>>:{}", successList.toString());
        if (cancel) {
            try {
                LOG.info(">>>>>>취소요청>>>>>>>>>>>>>");
                cancelEcouopn(successList, orderMasterSVO);
            } catch (Exception e1) {
                LOG.info("sendEcouopn custId : {}, cstIfyVal : {} ## E쿠폰 취소 실패!! ", payTransVO.getCstId(), payTransVO.getCstIfyVal(), e1);

                try {
                    cancelEcouopn(successList, orderMasterSVO);
                } catch (Exception e2) {
                    LOG.info("sendEcouopn custId : {}, cstIfyVal : {} ## E쿠폰 취소 실패!! ", payTransVO.getCstId(), payTransVO.getCstIfyVal(), e2);

                    try {
                        cancelEcouopn(successList, orderMasterSVO);
                    } catch (Exception e3) {
                        LOG.info("sendEcouopn custId : {}, cstIfyVal : {} ## E쿠폰 취소 실패!! ", payTransVO.getCstId(), payTransVO.getCstIfyVal(), e3);
                    }
                }
            }
        }

        if ((tryCnt == 3 && cancel == true) || successList.size() == 0) {
            // 발송 실패한 경우 기 결제한 내용 결제 취소 처리 추가 / E-쿠폰의 경우 신용카드, 카카오페이, 삼성페이만 존재하므로 해당 항목에 대해서만 취소 처리 2021-11-22 by Andrew Kim
            if (null != payTransVO.getPayMnsCtlId() && !"".equals(payTransVO.getPayMnsCtlId())) {
                // PG사별, 결제수단별 결제 취소 처리
                switch (payTransVO.getPgCoId()) {
                    case PgConstants.PAY_PG_INICIS:
                        IniPayCancelTransSVO iniPayCancelTransSVO = new IniPayCancelTransSVO();
                        iniPayCancelTransSVO.setMid(payTransVO.getMid());
                        iniPayCancelTransSVO.setOldtid(payTransVO.getTrstIdVal());
                        iniPayCancelTransSVO.setCurrency("WON");
                        iniPayCancelTransSVO.setPrice(payTransVO.getRlTotalOrdAmt().toString());
                        iniPayCancelTransSVO.setConfirmPrice("0");
                        iniPayCancelTransSVO.setIsRepay(CodeConstants.YN_N);

                        IniPayCancelTransRVO iniPayCancelTransRVO = null;
                        iniPayCancelTransRVO = iniPayService.cancelResultTrans(iniPayCancelTransSVO);

                        if (null != iniPayCancelTransRVO) {
                            throw new RestException(HttpStatus.BAD_REQUEST, iniPayCancelTransRVO.getResultMsg());
                        }

                        break;
                    case PgConstants.PAY_PG_KCP:
                        KcpPayCancelTransSVO kcpPayCancelTransSVO = new KcpPayCancelTransSVO();
                        kcpPayCancelTransSVO.setTno(payTransVO.getTrstIdVal());
                        try {
                            InetAddress inetAddress = InetAddress.getLocalHost();

                            kcpPayCancelTransSVO.setRemoteAddr(inetAddress.getHostAddress());
                        } catch (UnknownHostException e) {
                            LOG.info("InetAddress.getLocalHost() Error : ", e);
                        }

                        kcpPayCancelTransSVO.setModMny(payTransVO.getRlTotalOrdAmt().toString());
                        kcpPayCancelTransSVO.setRemMny("0");
                        kcpPayCancelTransSVO.setClaimAmt(payTransVO.getRlTotalOrdAmt().toString());
                        kcpPayCancelTransSVO.setMid(payTransVO.getMid());
                        kcpPayCancelTransSVO.setShopKey(payTransVO.getShopKey());

                        KcpPayCancelTransRVO kcpPayCancelTransRVO = null;
                        kcpPayCancelTransRVO = kcpPayService.cancelResultTrans(kcpPayCancelTransSVO);

                        if (null != kcpPayCancelTransRVO) {
                            throw new RestException(HttpStatus.BAD_REQUEST, kcpPayCancelTransRVO.getResMsg());
                        }

                        break;
                    case PgConstants.PAY_PG_SMILEPAY:
                        SmilePayCancelTransSVO smilePayCancelTransSVO = new SmilePayCancelTransSVO();
                        smilePayCancelTransSVO.setPayMethod("CARD");
                        smilePayCancelTransSVO.setMid(payTransVO.getMid());
                        smilePayCancelTransSVO.setTid(payTransVO.getTrstIdVal());
                        smilePayCancelTransSVO.setCancelAmt(payTransVO.getRlTotalOrdAmt().toString());
                        smilePayCancelTransSVO.setCancelMsg("주문취소");
                        smilePayCancelTransSVO.setPartialCancelCode("0");

                        SmilePayCancelTransRVO smilePayCancelTransRVO = null;
                        smilePayCancelTransRVO = smilePayService.cancelResultTrans(smilePayCancelTransSVO);

                        if (null != smilePayCancelTransRVO) {
                            throw new RestException(HttpStatus.BAD_REQUEST, smilePayCancelTransRVO.getResultMsg());
                        }

                        break;
                }
            }

            LOG.info("sendEcouopn E쿠폰 발송에 실패했습니다. cstId:" + orderMasterSVO.getCstId() + ", tryCnt:" + tryCnt + ", cancel:" + cancel + ", successList.size:" + successList.size());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "E쿠폰 발송에 실패했습니다. cstId:" + orderMasterSVO.getCstId() + ", tryCnt:" + tryCnt + ", cancel:" + cancel + ", successList.size:" + successList.size());
        }

        return returnList;
    }


    public Map<String, Object> ecouponMmsTestSend(TestSendEcouponSVO request) throws RestException {

        Map<String, Object> resultMap = new HashMap<>();

        try {
            GiftiShowMBSResponseRVO res = ecouponService.testSendEcoupon(request);
            resultMap = objectMapper.convertValue(res, Map.class);

        } catch(Exception e) {
            resultMap = new HashMap<>();
            resultMap.put("resultCode", "9000");
            resultMap.put("resultMsg", e.getMessage());
        }

//        System.out.println("testSendResult ==>>   "+resultMap.toString());

        return resultMap;

    }//-- end of ecouponMmsTestSend


    //e쿠폰 발송만 처리 - 기존 실패건이 있으면 취소 하는 프로세스 삭제
    public boolean onlySendEcouopn(String ordId, boolean isUpdate)
                throws RestException {

        LOG.info("onlySendEcouopn init ordId : {}, isUpdate : {}", ordId, isUpdate);

        List<OrderEcpnDetailVO> orderEcpnDetailList = null;

        boolean isRetry = false;
        //E쿠폰 발송
        try {
            List<Map<String, Object>> giftishowCardBannerList = orderPayMapper.getGiftishowCardBanner();
            Map<String, Object> giftishowCardBannerMap = new HashMap<String, Object>();
            for(Map<String, Object> map : giftishowCardBannerList) {
                //GIFT_THM_CARD_ID, GFTS_LINK_ID
                giftishowCardBannerMap.put(map.get("GIFT_THM_CARD_ID").toString(), map.get("GFTS_LINK_ID"));
            }

            orderEcpnDetailList = orderPayMapper.getECouponListWithCardBanner(ordId);

            /** MMS 전송금액 구하기 **/
            int basePrc = 0;
        	int remainder = 0;
            if (orderEcpnDetailList != null && orderEcpnDetailList.size() > 0) {
            	OrderEcpnDetailVO tempOrderEcpnDetailVO = orderEcpnDetailList.get(0);
            	int payAmt = tempOrderEcpnDetailVO.getMmsClaimAmt();
            	int prdCnt = orderEcpnDetailList.size();
            	basePrc = payAmt / prdCnt;
            	remainder = payAmt % prdCnt;
            }
            
            int idx = 0;
            for (OrderEcpnDetailVO orderEcpnDetailVO : orderEcpnDetailList) {
                MhowsRequestResponse mhowsRequestResponse = null;

                int realPrc = basePrc;
                if (idx+1 <= remainder) {
                	realPrc += 1;
                }
                idx++;
                LOG.info("ordId : {} basePrc {}, remainder {}, realPrc {}", ordId, basePrc, remainder, realPrc);
                RequestEcouponSVO requestEcouponSVO = new RequestEcouponSVO();
                requestEcouponSVO.setRealPrice(String.valueOf(realPrc));
                if(orderEcpnDetailVO.getDstMsgCnn() != null && !orderEcpnDetailVO.getDstMsgCnn().equals("")&& !orderEcpnDetailVO.getDstMsgCnn().toUpperCase(Locale.ROOT).equals("NULL")) {
                    convertDstMsg(orderEcpnDetailVO);
                    requestEcouponSVO.setMsg(orderEcpnDetailVO.getDstMsgCnn() + "\nFrom." + orderEcpnDetailVO.getSndrNm());
                } else {
                    requestEcouponSVO.setMsg(CodeConstants.GFTS_MMS_MSG_DEFAULT_CNTN + "\nFrom." + orderEcpnDetailVO.getSndrNm());
                }

                requestEcouponSVO.setTitle("KT알파 쇼핑 기프티쇼 도착"); // AS-IS
                requestEcouponSVO.setCallback(orderEcpnDetailVO.getDstTelno());

                requestEcouponSVO.setGoodsId(orderEcpnDetailVO.getDlrPrdId());
                requestEcouponSVO.setPrdId(orderEcpnDetailVO.getPrdId());
                requestEcouponSVO.setPhoneNo(orderEcpnDetailVO.getMblTelno());

//                trId = ordId.substring(2) + ordSeq + "01";  BO처리 방법

                requestEcouponSVO.setTrId(orderEcpnDetailVO.getTrId());
                requestEcouponSVO.setGubun("N");
                requestEcouponSVO.setUserId(orderEcpnDetailVO.getCstId());
                requestEcouponSVO.setPayId(ordId);
                requestEcouponSVO.setSmsFlag("N");
                requestEcouponSVO.setOrdId(ordId);

                requestEcouponSVO.setInstprId("ASYNC");
                requestEcouponSVO.setMdfprId("ASYNC");

                //templateId, bannerId 셋팅
                requestEcouponSVO.setTemplateId(
                        StringUtil.defaultString(giftishowCardBannerMap.get(orderEcpnDetailVO.getGiftThmCardId()), "")
                );
                requestEcouponSVO.setBannerId(
                        StringUtil.defaultString(giftishowCardBannerMap.get(orderEcpnDetailVO.getGiftThmCardBnrId()), "")
                );

                LOG.info("onlySendEcouopn requestEcoupon ordId : {}, requestEcouponSVO : {}", ordId, requestEcouponSVO);

                mhowsRequestResponse = ecouponService.requestEcoupon(requestEcouponSVO);
                boolean sendResult = StringUtils.isNotBlank(mhowsRequestResponse.getResult().getCode()) && "1000".equals(mhowsRequestResponse.getResult().getCode());

                try {
                    /* E쿠폰연동로그 저장 */
                    SaveECouponLogSVO saveECouponLogSVO = new SaveECouponLogSVO();
                    saveECouponLogSVO.setOrdId(orderEcpnDetailVO.getOrdId());                                            //주문아이디
                    saveECouponLogSVO.setOrdSeq(orderEcpnDetailVO.getOrdSeq());                                            //주문일련번호
                    saveECouponLogSVO.setEcpnDstSeq(orderEcpnDetailVO.getEcpnDstSeq());                                    //E쿠폰발송일련번호
                    saveECouponLogSVO.setCstId(orderEcpnDetailVO.getCstId());                                                //고객ID
                    saveECouponLogSVO.setMblTelno(orderEcpnDetailVO.getMblTelno());                                    //휴대전화번호
                    saveECouponLogSVO.setReqsTypeVal("coupon_send");                                                    //요청타입값 couponCancel
                    if (null != mhowsRequestResponse && null != mhowsRequestResponse.getValue()) {
                        if (null != mhowsRequestResponse.getValue().getTrId() && !"".equals(mhowsRequestResponse.getValue().getTrId())) {
                            saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + mdcode + "&tr_id=" + mhowsRequestResponse.getValue().getTrId());                        //연동파라미터내용
                            saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + mdcode + "&tr_id=");
                        } else {
                            saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + mdcode + "&tr_id=");
                        }
                    }
                    saveECouponLogSVO.setHngRslCdVal(sendResult ? "1000" : "9999");    //처리결과코드
                    saveECouponLogSVO.setHngRslCnn(sendResult ? "전송성공" : "전송실패");    //처리결과내용
                    saveECouponLogSVO.setInstprId(orderEcpnDetailVO.getInstprId());

                    restUtil.sendPOSTRestFul(apiCustOrdUrl + "/ecoupon/setECouponSendHistory", saveECouponLogSVO, RestResponse.class, restUtil.getHeader()).getBody();
                } catch (Exception e) {
                    LOG.info("E쿠폰연동로그 저장 에러:{}", e);
                }

                if (sendResult) {
                    LOG.info("onlySendEcouopn sendResult ordId : {}, sendResult : {}", ordId, sendResult);

                    MyCouponVO couponInfo = getEcpnInfo(orderEcpnDetailVO);

                    String pinNo = "";
                    if(couponInfo != null) {
                        pinNo = couponInfo.getPinNo();
                    }

                    OrderEcpnDetailVO successVO = new OrderEcpnDetailVO();
                    successVO.setOrdId(orderEcpnDetailVO.getOrdId());
                    successVO.setOrdSeq(orderEcpnDetailVO.getOrdSeq());
                    successVO.setEcpnDstSeq(orderEcpnDetailVO.getEcpnDstSeq());
                    successVO.setEcpnDstStsCd(CodeConstants.ECPN_DST_STS_CD_40);
                    if (null != mhowsRequestResponse && null != mhowsRequestResponse.getValue()) {
                        successVO.setEcpnNo(mhowsRequestResponse.getValue().getCtrId());
                    } else {
                        successVO.setEcpnNo("");
                    }
                    successVO.setMdfprId(orderEcpnDetailVO.getInstprId());
                    successVO.setEcpnPinNo(pinNo);

                    LOG.info("onlySendEcouopn updateEcpntOrderDetail ordId : {}, successVO : {}", ordId, successVO);

                    orderPayMapper.updateEcpntOrderDetail(successVO);

                } else {
                    isRetry = true;
                    if(isUpdate) {
                        LOG.info("onlySendEcouopn ECPN_DST_STS_CD_90 ordId : {}, orderEcpnDetailVO : {}", ordId, orderEcpnDetailVO);

                        OrderEcpnDetailVO failVO = new OrderEcpnDetailVO();
                        failVO.setOrdId(orderEcpnDetailVO.getOrdId());
                        failVO.setOrdSeq(orderEcpnDetailVO.getOrdSeq());
                        failVO.setEcpnDstSeq(orderEcpnDetailVO.getEcpnDstSeq());
                        failVO.setEcpnDstStsCd(CodeConstants.ECPN_DST_STS_CD_90);
                        if (null != mhowsRequestResponse && null != mhowsRequestResponse.getValue()) {
                            failVO.setEcpnNo(mhowsRequestResponse.getValue().getCtrId());
                        } else {
                            failVO.setEcpnNo("");
                        }
                        failVO.setMdfprId(orderEcpnDetailVO.getInstprId());
                        orderPayMapper.updateEcpntOrderDetail(failVO);
                    }

                }

            } //-- end of for

        } catch (Exception e) {
            LOG.info("sendEcouopn ordId : {},   ## E쿠폰 발송 실패!! ", ordId,  e.getMessage());
            isRetry = true;
        }

        return isRetry;
    }

    public static String getDateTimeFormatter(String inputDate, String format) {

        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat outputFormat = new SimpleDateFormat(format);

        try {
            Date date = inputFormat.parse(inputDate);
            String formattedDate = outputFormat.format(date);
            System.out.println("Formatted Date: " + formattedDate);
            return formattedDate;
        } catch (Exception e) {
            return null;
        }

    }

    final String DST_MSG_NAME_TMPL = "#이름#";
    private void convertDstMsg(OrderEcpnDetailVO orderEcpnDetailVO) {
        if(orderEcpnDetailVO.getDstMsgCnn().indexOf(DST_MSG_NAME_TMPL) >= 0) {
            String rcvrNm = orderEcpnDetailVO.getRcvrNm();
            if(rcvrNm == null) {rcvrNm = "";}
            orderEcpnDetailVO.setDstMsgCnn(orderEcpnDetailVO.getDstMsgCnn().replaceAll(DST_MSG_NAME_TMPL, rcvrNm));
        }
    }

    public Map<String, Object> convertGiftishowPayInfo(Map<String, Object> payResultInfo) {
        LOG.info("convertGiftishowPayInfo : {}", payResultInfo);
        Map<String, Object> result = new HashMap<String, Object>();

        String profiles = System.getProperty("spring.profiles.active");
        boolean isTest = profiles == null ||
                profiles.contains("dev") ||
                profiles.contains("local") ||
                profiles.contains("tb") ||
                profiles.contains("stg");

        String payMnsCtlId = String.valueOf(payResultInfo.get("PAY_MNS_CTL_ID"));
        String pgCoId = (String)payResultInfo.get("PG_CO_ID");
        String mediaPayMeansCd = "";
        String pgTypeCd = "";
        String pgPayTypeCd = "";

        Map<String,String> payMnsCtlIdMap = new HashMap<String,String>();
        payMnsCtlIdMap.put("10", "01"); //핸드폰
        payMnsCtlIdMap.put("01", "02"); //신용카드
        payMnsCtlIdMap.put("12", "03"); //계좌이체
        payMnsCtlIdMap.put("32", "08"); //삼성페이
        payMnsCtlIdMap.put("34", "22"); //네이버페이
        payMnsCtlIdMap.put("31", "23"); //카카오(카드)
        payMnsCtlIdMap.put("40", "24"); //카카오(현금)
        payMnsCtlIdMap.put("35", "25"); //토스(카드)
        payMnsCtlIdMap.put("41", "26"); //토스(현금)
        payMnsCtlIdMap.put("36", "27"); //페이코(카드)
        payMnsCtlIdMap.put("42", "28"); //페이코(현금)
        payMnsCtlIdMap.put("39", "29"); //앱카드

        Map<String,String> payMnsCtlIdTestMap = new HashMap<String,String>();
        payMnsCtlIdTestMap.put("10", "01"); //핸드폰
        payMnsCtlIdTestMap.put("01", "02"); //신용카드
        payMnsCtlIdTestMap.put("12", "03"); //계좌이체
        payMnsCtlIdTestMap.put("32", "08"); //삼성페이
        payMnsCtlIdTestMap.put("20", "22"); //네이버페이
        payMnsCtlIdTestMap.put("21", "23"); //카카오(카드)
        payMnsCtlIdTestMap.put("22", "24"); //카카오(현금)
        payMnsCtlIdTestMap.put("23", "25"); //토스(카드)
        payMnsCtlIdTestMap.put("24", "26"); //토스(현금)
        payMnsCtlIdTestMap.put("25", "27"); //페이코(카드)
        payMnsCtlIdTestMap.put("26", "28"); //페이코(현금)
        payMnsCtlIdTestMap.put("27", "29"); //앱카드

        LOG.info("profiles : {}, isTest : {}, payMnsCtlId : {}, payMnsCtlIdTestMap.get(payMnsCtlId) {}, payMnsCtlIdMap.get(payMnsCtlId) : {}, pgCoId : {}",profiles, isTest, payMnsCtlId, payMnsCtlIdTestMap.get(payMnsCtlId), payMnsCtlIdMap.get(payMnsCtlId), pgCoId);
        // PG
        if (pgCoId != null && pgCoId.length() >= 2) {
            mediaPayMeansCd = "97";
            // 이니시스
            if ("21".equals(pgCoId)) {
                pgTypeCd = "01";
            }
            // KICC
            else if ("52".equals(pgCoId)) {
                pgTypeCd = isTest? "12":"14";
            }
            pgPayTypeCd = isTest? payMnsCtlIdTestMap.get(payMnsCtlId) : payMnsCtlIdMap.get(payMnsCtlId);
        }
        // 알파포인트
        else if ("18".equals(payMnsCtlId)) {
            mediaPayMeansCd = "09";
            pgTypeCd = "";
            pgPayTypeCd = "";
        }
        // 적립금
        else if ("05".equals(payMnsCtlId)) {
            mediaPayMeansCd = isTest? "18":"16";
            pgTypeCd = "";
            pgPayTypeCd = "";
        }

        result.put("MEDIA_PAY_MEANS_CD", mediaPayMeansCd);
        result.put("PG_TYPE_CD", pgTypeCd);
        result.put("PG_PAY_TYPE_CD", pgPayTypeCd);

        LOG.info("result : {}", result);

        return result;

    }

    //private void regPayCdet()

    //PIN번호 조회
    private MyCouponVO getEcpnInfo(OrderEcpnDetailVO orderEcpnDetailVO) throws RestException {
        GiftiShowMBSCouponSVO svo = new GiftiShowMBSCouponSVO();
        svo.setTr_id(orderEcpnDetailVO.getEcpnNo());
        svo.setLoggingInstprId(orderEcpnDetailVO.getInstprId());
        svo.setLoggingMdfprId(orderEcpnDetailVO.getInstprId());

        return giftiShowGiftBoxService.getCouponInfo(svo);
    }

    private void cancelEcouopn(List<OrderEcpnDetailVO> successList, OrderMasterSVO orderMasterSVO) throws
            RestException {

        //List<OrderEcpnDetailVO> successList = orderPayMapper.getECouponList(orderMasterSVO.getOrdId());

        if (successList != null && successList.size() > 0) {
            for (int i = 0; i < successList.size(); i++) {
                OrderEcpnDetailVO successVO = successList.get(i);

                EcouponCancelSVO svo = new EcouponCancelSVO();
                svo.setTrId(successVO.getTrId());
                svo.setOrdId(successVO.getOrdId());
                svo.setCstId(orderMasterSVO.getCstId());
                svo.setInstprId(orderMasterSVO.getInstprId());
                svo.setMdfprId(orderMasterSVO.getMdfprId());
                boolean successCancel = false;
                RestResponse<?> result1 = ecouponService.cancelEcoupon(svo);

                if (!HttpStatus.OK.toString().equals(result1.getResultCode())) {
                    RestResponse<?> result2 = ecouponService.cancelEcoupon(svo);

                    if (!HttpStatus.OK.toString().equals(result2.getResultCode())) {
                        RestResponse<?> result3 = ecouponService.cancelEcoupon(svo);
                        if (HttpStatus.OK.toString().equals(result3.getResultCode())) {
                            successCancel = true;
                        }
                    } else {
                        successCancel = true;
                    }
                } else {
                    successCancel = true;
                }
                if (successCancel) {
                    /* E쿠폰연동로그 저장 */
                    SaveECouponLogSVO cancelECouponLogSVO = new SaveECouponLogSVO();
                    cancelECouponLogSVO.setOrdId(successVO.getOrdId());                                            //주문아이디
                    cancelECouponLogSVO.setOrdSeq(successVO.getOrdSeq());                                            //주문일련번호
                    cancelECouponLogSVO.setEcpnDstSeq(successVO.getEcpnDstSeq());                                    //E쿠폰발송일련번호
                    cancelECouponLogSVO.setCstId(orderMasterSVO.getCstId());                                                //고객ID
                    cancelECouponLogSVO.setMblTelno(successVO.getMblTelno());                                    //휴대전화번호
                    cancelECouponLogSVO.setReqsTypeVal("couponCancel");                                                    //요청타입값 couponCancel
                    cancelECouponLogSVO.setLinkParamtrCnn("MDCODE=" + mdcode + "&tr_id=" + successVO.getTrId());                        //연동파라미터내용
                    cancelECouponLogSVO.setHngRslCdVal("0");    //처리결과코드
                    cancelECouponLogSVO.setHngRslCnn("Success");    //처리결과내용
                    cancelECouponLogSVO.setInstprId(orderMasterSVO.getInstprId());
                    mypageMapper.insertECouponSendHistory(cancelECouponLogSVO);                                        //E쿠폰연동로그 저장

                    successVO.setMdfprId(orderMasterSVO.getMdfprId());
                    successVO.setEcpnDstStsCd(CodeConstants.ECPN_DST_STS_CD_60);
                    orderPayMapper.updateEcpntOrderDetail(successVO);

                    successList.remove(i);
                    i--;
                }
            }
        }
    }

    /**
     * 상품에 재고 세팅
     *
     * @param orderStockList
     * @param delivery
     * @return
     * @throws IllegalAccessException
     * @throws InvocationTargetException
     */
    private List<OrderProductSVO> setOrderStock(List<OrderStockSVO> orderStockList, OrderDeliverySVO delivery) throws
            IllegalAccessException, InvocationTargetException {
        List<OrderProductSVO> orderProductList = new ArrayList<>();
        OrderStockSVO setTmpStock;
        OrderProductSVO setTmpProduct;
        for (OrderProductSVO product : delivery.getOrderProductList()) {
            LOG.debug("product =============> {},  {},  {}", product.getTmpOrdSeq(), product.getTmpOrdDtlSeq(), product.getOrdQty());
            for (OrderStockSVO stock : orderStockList) {
                if (delivery.getTmpOrdSeq() == stock.getTmpOrdSeq() && product.getTmpOrdDtlSeq() == stock.getTmpOrdDtlSeq()) {
//                    LOG.info(stock.toString());
//                    LOG.info("stock : " + stock.getOrdQty());
//                    LOG.info("product : " + product.getOrdQty());
                    if (product.getOrdQty() == stock.getOrdQty()) {
                        setTmpStock = new OrderStockSVO();
                        BeanUtils.copyProperties(setTmpStock, stock);
                        product.setOrderStock(setTmpStock);
                        orderProductList.add(product);
                        LOG.debug("stock =============> {},  {},  {}", stock.getTmpOrdSeq(), stock.getTmpOrdDtlSeq(), stock.getOrdQty());
                        stock.setOrdQty(0);

                        break;
                    } else if (product.getOrdQty() < stock.getOrdQty()) {
                        setTmpStock = new OrderStockSVO();
                        BeanUtils.copyProperties(setTmpStock, stock);
                        setTmpStock.setOrdQty(product.getOrdQty());
                        product.setOrderStock(setTmpStock);
                        orderProductList.add(product);
                        stock.setOrdQty(stock.getOrdQty() - product.getOrdQty());
                        LOG.debug("stock =============> {},  {},  {}", stock.getTmpOrdSeq(), stock.getTmpOrdDtlSeq(), stock.getOrdQty());
                        break;
                    } else if (product.getOrdQty() > stock.getOrdQty()) {
                        setTmpStock = new OrderStockSVO();
                        setTmpProduct = new OrderProductSVO();

                        BeanUtils.copyProperties(setTmpStock, stock);
                        BeanUtils.copyProperties(setTmpProduct, product);

                        setTmpProduct.setOrderStock(setTmpStock);
                        setTmpProduct.setOrdQty(stock.getOrdQty());
                        orderProductList.add(setTmpProduct);

                        product.setOrdQty(product.getOrdQty() - stock.getOrdQty());
//                      상품을 하나더 만들어야 한다.
                        LOG.debug("stock =============> {},  {},  {}", stock.getTmpOrdSeq(), stock.getTmpOrdDtlSeq(), stock.getOrdQty());
                        stock.setOrdQty(0);
                    }
                }
            }
        }
        return orderProductList;
    }

    private void ecpnOrderError(OrderMasterSVO orderMasterSVO) {
        //todo E쿠폰 취소 처리
        List<OrderEcpnDetailVO> successList = orderPayMapper.getECouponList(orderMasterSVO.getOrdId());

        try {
            cancelEcouopn(successList, orderMasterSVO);
        } catch (Exception e1) {
            LOG.info("cancelEcouopn custId : {}, cstIfyVal : {} ## E쿠폰 취소 실패1!! - ", e1);

            try {
                cancelEcouopn(successList, orderMasterSVO);
            } catch (Exception e2) {
                LOG.info("cancelEcouopn custId : {}, cstIfyVal : {} ## E쿠폰 취소 실패2!! - ", e2);

                try {
                    cancelEcouopn(successList, orderMasterSVO);
                } catch (Exception e3) {
                    LOG.info("cancelEcouopn custId : {}, cstIfyVal : {} ## E쿠폰 취소 실패3!! - ", e3);
                }
            }
        }
    }

    public void setECouponSendHistory(SaveECouponLogSVO svo) {
        try {
            mypageMapper.insertECouponSendHistory(svo);
        } catch (Exception e) {
            LOG.error("Ecoupon setECouponSendHistory error : " + e.toString());
        }
    }
}
