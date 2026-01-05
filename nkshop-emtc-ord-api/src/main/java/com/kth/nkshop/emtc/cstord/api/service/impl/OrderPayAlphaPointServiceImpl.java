package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.OrderPgRestException;
import com.kth.nkshop.emc.common.exception.OrderRestException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.*;
import com.kth.nkshop.emtc.cstord.api.service.*;
import com.kth.nkshop.emtc.domain.common.MhowsResult;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.SaveECouponLogSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionOrdPmtAcpXSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPointRVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.RegPayCdetSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.AuthUserSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponCancelSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.MhowsRequestResponse;
import com.kth.nkshop.emtc.domain.ord.ecoupon.RequestEcouponSVO;
import com.kth.nkshop.emtc.domain.ord.inicis.InicisCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.inicis.InicisCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.IniPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.inipay.IniPayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.*;
import com.kth.nkshop.emtc.domain.ord.orderPay.*;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderMappingSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockOrdSVO;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.text.NumberFormat;

@Service
public class OrderPayAlphaPointServiceImpl extends OrderPayServiceAbstract  {
    private static final Logger orderLog = LoggerFactory.getLogger("order.OrderPayAlphaPointServiceImpl");

    @Autowired
    private EcouponService ecouponService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private MypageMapper mypageMapper;

    @Autowired
    private GiftiShowAlphaPointMapper giftiShowAlphaPointMapper;

    @Autowired
    private PromotionService promotionService;

    @Autowired
    private MypageOrderMapper mypageOrderMapper;

    @Autowired
    private PresentOrderService presentOrderService;

    @Autowired
    private IniPayService iniPayService;

    @Autowired
    private InicisService inicisService;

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

//    @Value("${mhows.mdcode}")
//    private String mdcode;

    @Value("${mhows.alphapoint.mdcode}")
    private String alphaPointMdcode;

    @Value("${api.custord.url}")
    private String apiCustOrdUrl;

    @Value("${batch.server.url}")
    private String batchServerUrl;    // 배치서버 호출을 위한 주소 추가 2021-05-24 by Andrew Kim

    @Autowired
    private StockService stockService;

    @Autowired
    private GiftishowAlphaPointApiService giftishowAlphaPointApiService;

    @Autowired
    private PgMidInfoMapper pgMidInfoMapper;

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(OrderPayAlphaPointServiceImpl.class);

    @Override
    public void insertTempOrderEct(TempOrderSaveSVO tempOrderSaveSVO) throws RestException {
        LOG.info("OrderPayAlphaPointServiceImpl insertTempOrderEct tempOrderSaveSVO >>>>>>>>>>>>>>> {}", tempOrderSaveSVO);

        PresentOrderMappingSVO presentOrder = null;

        // 휴대폰 번호가 유효하지 않으면 에러 발생시킴.
        /* b2c 미 사용 처리 안쓰는 api로 확인 2025.09.04
        if(tempOrderSaveSVO.getDeliveryList() != null && tempOrderSaveSVO.getDeliveryList().size() > 0) {
            for(TempOrderDeliverySVO tempOrderDeliverySVO : tempOrderSaveSVO.getDeliveryList()) {
                String phoneNo = tempOrderDeliverySVO.getCngMblIfyTelno() + tempOrderDeliverySVO.getCngMblTelofTelNo() + tempOrderDeliverySVO.getCngMblEchTelNo();
                AuthUserSVO svo = new AuthUserSVO();
                svo.setCtn(phoneNo);

                if(!ecouponService.authUser(svo)) {
                  LOG.info("OrderPayAlphaPointServiceImpl insertTempOrderEct authUser custId : {}  cstIfyVal : {} phoneNo : {}", tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getCstIfyVal(), phoneNo);
                    throw new RestException(HttpStatus.BAD_REQUEST, "휴대폰 번호가 유효하지 않습니다.("+phoneNo+")");
                }
            }
        }
         */

        int delDeliveryCnt = tempOrderMapper.deleteTmpOrderDelivery(tempOrderSaveSVO);
        int delDeliveryFeeCnt = tempOrderMapper.deleteTmpOrderDeliveryFee(tempOrderSaveSVO);
        int delDeliveryProductCnt = tempOrderMapper.deleteTmpOrderDeliveryProduct(tempOrderSaveSVO);

        orderLog.debug("OrderPayAlphaPointServiceImpl insertTempOrderEct custId : {}  cstIfyVal : {}  delDeliveryCnt : {}, delDeliveryFeeCnt : {}, delDeliveryProductCnt : {}, ",tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getCstIfyVal(),
                delDeliveryCnt, delDeliveryFeeCnt, delDeliveryProductCnt );

        //KSHOPSR-2400 배송지별 상품 복수배송지 처리
        List<TempOrderCouponRVO> allTempOrdList = orderPayMapper.selectAllTempOrdList(tempOrderSaveSVO.getTmpOrdSeq());
        LOG.info("OrderPayAlphaPointServiceImpl tempOrderSaveSVO.getDeliveryList() >>>>>>>>>>>>>>> {}",tempOrderSaveSVO.getDeliveryList());
        for (TempOrderDeliverySVO tempOrderDeliverySVO : tempOrderSaveSVO.getDeliveryList()){

            String cstId = StringUtils.isEmpty(tempOrderSaveSVO.getCstId())?tempOrderSaveSVO.getCstIfyVal():tempOrderSaveSVO.getCstId();
            String newDlvpYn = StringUtils.isEmpty(tempOrderDeliverySVO.getCstDlvAddrId())?"Y":"N";

            tempOrderDeliverySVO.setTmpOrdSeq(tempOrderSaveSVO.getTmpOrdSeq());
            tempOrderDeliverySVO.setCstId(cstId);
            tempOrderDeliverySVO.setInstprId(cstId);
            tempOrderDeliverySVO.setNewDlvpYn(newDlvpYn);
            LOG.info(tempOrderDeliverySVO.toString());
            //배송지 저장
            tempOrderMapper.insertTmpOrderDelivery(tempOrderDeliverySVO);
            LOG.info(tempOrderDeliverySVO.toString());
            //배송비 저장(e쿠폰은 배송비 없슴)
            for (TempOrderDeliveryPrdSVO tempOrderDeliveryPrdSVO: tempOrderDeliverySVO.getProductList()){

                tempOrderDeliveryPrdSVO.setTmpOrdDlvpSeq(tempOrderDeliverySVO.getTmpOrdDlvpSeq());

                //KSHOPSR-2400 임시주문서(emc_ord_bsc_dtl_t)처럼 수량별로 데이터 저장
                int size = tempOrderDeliveryPrdSVO.getOrdQty();
                for (int i = 0; i < size; i++) {
                    LOG.info(">>>>>>>>>> OrderPayAlphaPointServiceImpl allTempOrdList {} : {}",size, allTempOrdList);
                    //상품 저장
                    for (TempOrderCouponRVO allPrd : allTempOrdList) {
                        LOG.info(">>>>>>>>>> OrderPayAlphaPointServiceImpl unitPrdId : {}, {}", allPrd.getUntPrdId(), tempOrderDeliveryPrdSVO.getUntPrdId());
                        if (allPrd.getUntPrdId().equals(tempOrderDeliveryPrdSVO.getUntPrdId())) {   //전체 임시주문데이터와 맞는 상품인지 확인
                            tempOrderDeliveryPrdSVO.setOrdQty(1);   //수량별이기 때문에 무조건 수량 1개
                            tempOrderDeliveryPrdSVO.setTmpOrdDtlSeq(allPrd.getTmpOrdDtlSeq()); //tmp_ord_dtl_seq 셋팅
                            allTempOrdList.remove(allPrd);  //셋팅한 데이터 삭제
                            break;
                        }
                    }
                    tempOrderMapper.insertTmpOrderDeliverProduct(tempOrderDeliveryPrdSVO);
                    LOG.info(">>>>>>>>>> OrderPayAlphaPointServiceImpl allTempOrdList {} ", allTempOrdList);
                }

                LOG.info(tempOrderDeliveryPrdSVO.toString());
            }

            // KSHOPSR-2205 선물하기
//            if (StringUtil.isNotEmpty(tempOrderSaveSVO.getOrderType()) && CommonConstants.ORDER_TYPE_PRESENT.equals(tempOrderSaveSVO.getOrderType())) {
//              // KSHOPSR-2205 선물하기 - 선물메시지 update
//              presentOrder = new PresentOrderMappingSVO();
//              presentOrder.setOrdId(tempOrderSaveSVO.getOrdId());
//              presentOrder.setTmpOrdSeq(tempOrderSaveSVO.getTmpOrdSeq());
//              presentOrder.setGfImgId(tempOrderDeliverySVO.getPresentSelectImgSeq());
//              presentOrder.setGfMsgCnn(tempOrderDeliverySVO.getDlvMsgCnn());
//              presentOrder.setSndrNm(tempOrderSaveSVO.getChSndrNm());
//              presentOrder.setAcprNm(tempOrderDeliverySVO.getCngNm());
//              presentOrder.setCstMblTelNo(tempOrderDeliverySVO.getSctCstPhone()); //고객휴대폰번호
//              presentOrder.setCngTelNo(tempOrderDeliverySVO.getCngMblIfyTelno() + tempOrderDeliverySVO.getCngMblTelofTelNo() + tempOrderDeliverySVO.getCngMblEchTelNo());//수취인전화번호
//              presentOrder.setMdfprId(tempOrderSaveSVO.getMdfprId());
//
//              presentOrderMapper.updatePresentOrderInfo(presentOrder);
//            }
        }

//        //결제 수단 저장
//        if(StringUtils.isNotEmpty(tempOrderSaveSVO.getCstId()) && tempOrderSaveSVO.getPgMidInfoSVO() != null && "Y".equals(tempOrderSaveSVO.getPgMidInfoSVO().getIsPayMnsSave())){
//            CustPayMeansSVO CustPayMeansSVO = new CustPayMeansSVO();
//            CustPayMeansSVO.setCstId(tempOrderSaveSVO.getCstId());
//            CustPayMeansSVO.setPayMnsCtlId(tempOrderSaveSVO.getPgMidInfoSVO().getPayMnsCtlId());//결제수단관리ID
//            CustPayMeansSVO.setBnId(tempOrderSaveSVO.getPgMidInfoSVO().getBnId());//은행ID
//            CustPayMeansSVO.setCrcCtlId(tempOrderSaveSVO.getPgMidInfoSVO().getCrcCtlId());//카드ID
//            CustPayMeansSVO.setInstprId(tempOrderSaveSVO.getInstprId());
//            CustPayMeansSVO.setMdfprId(tempOrderSaveSVO.getMdfprId());
//            tempOrderMapper.insertCustPayMeans(CustPayMeansSVO);
//        }

        //2020.06.18 NKSHOPEMC-454 재고선점방식 변경 - 상담수량 입력
        for(TempOrderDeliverySVO tempOrderDeliverySVO : tempOrderSaveSVO.getDeliveryList()) {
            for(TempOrderDeliveryPrdSVO product : tempOrderDeliverySVO.getProductList()) {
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
        LOG.info("OrderPayAlphaPointServiceImpl getOrderData payTransVO >>>>>>>>>>>>>>> {}", payTransVO);

        if(!PgConstants.PAY_PG_NEW_INICIS_AP.equals(payTransVO.getPgCoId())){
            throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
        }

        //기프티쇼 알파포인트 사용가능 포인트 조회
        String usePssAlphaPnAmt = "0";
        GiftiShowPointRVO giftiShowPointRVO = giftishowAlphaPointApiService.getUsePssAlphaPnAmt(payTransVO.getCstId());

        if("0000".equals(giftiShowPointRVO.getResCode())) {
            if (giftiShowPointRVO.getBalancePoint() != null && !giftiShowPointRVO.getBalancePoint().isEmpty()) {
                usePssAlphaPnAmt = giftiShowPointRVO.getBalancePoint();
            } else {
                usePssAlphaPnAmt = "0";
            }
        }else{
            throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
        }

        BigDecimal rlTotalOrdAmt = payTransVO.getRlTotalOrdAmt();
        BigDecimal useAlphaAmt = new BigDecimal(usePssAlphaPnAmt);

        LOG.info("OrderPayAlphaPointServiceImpl rlTotalOrdAmt >>>>>>>>>>>>>>> {}", rlTotalOrdAmt);
        LOG.info("OrderPayAlphaPointServiceImpl useAlphaAmt >>>>>>>>>>>>>>> {}", useAlphaAmt);

        BigDecimal sumAmt = rlTotalOrdAmt.add(useAlphaAmt);

//        BigDecimal limitAmt = new BigDecimal("2000000");
//        if (sumAmt.compareTo(limitAmt) > 0) {
//            LOG.warn("총 결제금액이 200만원을 초과했습니다. (합계: {})", sumAmt);
//            throw new RestException(HttpStatus.BAD_REQUEST, "알파포인트는 200만원까지 충전할 수 있습니다.\n알파포인트는 최대 200만원까지 보유할 수 있습니다.");
//        }

        // 전시공통정보관리 maxPoint 조회 초과 여부 체크
        int maxPoint = giftiShowAlphaPointMapper.getMaxPoint();
        int maxPointMan = maxPoint / 10000;

        BigDecimal limitAmt = BigDecimal.valueOf(maxPoint);

        LOG.info("OrderPayAlphaPointServiceImpl limitAmt >>>>>>>>>>>>>>> {}", limitAmt);
        LOG.info("OrderPayAlphaPointServiceImpl sumAmt >>>>>>>>>>>>>>> {}", sumAmt);

        if (sumAmt.compareTo(limitAmt) > 0) {
            LOG.error("총 결제금액이 {}만원({})을 초과했습니다. (합계: {})",
                    maxPointMan, maxPoint, sumAmt);

            BigDecimal maxPointBd = BigDecimal.valueOf(maxPoint);
            BigDecimal remainAmt = maxPointBd.subtract(useAlphaAmt);

            LOG.info("OrderPayAlphaPointServiceImpl error maxPointBd >>>>>>>>>>>>>>> {}", maxPointBd);
            LOG.info("OrderPayAlphaPointServiceImpl error useAlphaAmt >>>>>>>>>>>>>>> {}", useAlphaAmt);
            LOG.info("OrderPayAlphaPointServiceImpl error remainAmt >>>>>>>>>>>>>>> {}", remainAmt);

            if (remainAmt.compareTo(BigDecimal.ZERO) < 0) {
                remainAmt = BigDecimal.ZERO;
            }

            NumberFormat numberFormat = NumberFormat.getInstance(Locale.KOREA);
            String remainAmtFormatted = numberFormat.format(remainAmt);

            LOG.info("OrderPayAlphaPointServiceImpl error numberFormat >>>>>>>>>>>>>>> {}", numberFormat);
            LOG.info("OrderPayAlphaPointServiceImpl error remainAmtFormatted >>>>>>>>>>>>>>> {}", remainAmtFormatted);

            throw new RestException(
                    HttpStatus.BAD_REQUEST,
                    String.format(
                            "알파포인트는 %s원까지 충전할 수 있습니다.%n알파포인트는 최대 %d만원까지 보유할 수 있습니다.",
                            remainAmtFormatted,
                            maxPointMan
                    )
            );
        }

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
        List<OrderDeliverySVO> orderDeliveryList = orderPayMapper.selectOrderDeliveryList(payTransVO.getTmpOrdSeq());

        if(orderDeliveryList != null && orderDeliveryList.size() > 0) {
            OrderDeliverySVO orderDeliverySVO = orderDeliveryList.get(0);
            if(StringUtil.isEmpty(payTransVO.getCstId())){
                if(CodeConstants.YN_Y.equals(orderDeliverySVO.getLoginYn())){
                    orderLog.info("##세션 비회원, 임시테이블 회원 PG cstId : {}, PG cstIfyVal : {}, cstId : {}", payTransVO.getCstId(), payTransVO.getCstIfyVal(), orderDeliveryList.get(0).getCstId());
                    throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
                }
            }else{
                if(StringUtil.isEmpty(orderDeliverySVO.getCstId())){
                    orderLog.info("##세션 회원, 임시테이블 비회원 PG cstId : {}, PG cstIfyVal : {}, cstId : {}", payTransVO.getCstId(), payTransVO.getCstIfyVal(), orderDeliveryList.get(0).getCstId());
                    throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
                }else if (!payTransVO.getCstId().equals(orderDeliverySVO.getCstId())){
                    orderLog.info("##세션 임시테이블 회원 아이디 불일치 PG cstId : {}, PG cstIfyVal : {}, cstId : {}", payTransVO.getCstId(), payTransVO.getCstIfyVal(), orderDeliveryList.get(0).getCstId());
                    throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
                }
            }
        }

        //        금액 계산
        BigDecimal supAmt = BigDecimal.ZERO;         //순금액
        BigDecimal vatAmt = BigDecimal.ZERO;         //부가세 금액
        List<String> usedCouponList = new ArrayList<String>();
        for(OrderDeliverySVO delivery : orderDeliveryList){
            // KSHOPSR-1861 주문자명 변경
            orderMasterSVO.setChSndrNm(delivery.getSndrNm());

            if(delivery.getOrderProductList() != null && delivery.getOrderProductList().size() > 0) {
                for (OrderProductSVO product : delivery.getOrderProductList()) {
                    // KSHOPSR-1514 물류쪽 프로시저 호출시 ord_ord_bsc_d.ord_sts_cd값이 이미 20으로 데이터 입력 되어야함.
                    // orderComplete에 물류쪽 프로시저를  호출하게 되면 프로시저 실패시 rollback처리하면 PG승인건은 남아있게 됨, rollback처리 안하면 주문데이터중 물류데이터는 미입력됨
                    // 그래서 orderReceipt에 프로시저 호출하게끔 처리하였으며,PG승인전에 ord_ord_bsc_d.ord_sts_cd값을  20으로 insert함
                    // product.setOrdStsCd(CodeConstants.ORD_STS_10); //주문상태 10:접수 : 결제가 완료되면 CASE에 따라 update
                    product.setOrdStsCd(CodeConstants.ORD_STS_20); //주문상태 20:접수 : 결제가 완료되면 CASE에 따라 update
                    product.setDlvMsgTpCd(delivery.getDlvMsgTpCd());
                    product.setDlvMsgCnn(delivery.getDlvMsgCnn());
                    if(!"Y".equals(product.getGfYn())) {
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
                                if(discount.getShopBrnExAmt().compareTo(BigDecimal.ZERO) > 0 || discount.getDlrBrnExAmt().compareTo(BigDecimal.ZERO) > 0 ) {// 수수료율액 구분코드값이 정액인 경우에는 계산을 하지 않고 있는 값을 그대로 사용하고 정률인 경우에만 산식으로 계산하도록 수정 처리 추가 2020-04-20 by Andrew Kim
                                    if("2".equals(discount.getFeeRtAmntTpCd())) {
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
                                if(CodeConstants.OFR_CLS_CLSF_CD_20.equals(discount.getOfrClsClsfCd())) {
                                    pnAlwnAmt = pnAlwnAmt.add(discount.getDsnAmt());
                                }else if(CodeConstants.OFR_CLS_CLSF_CD_50.equals(discount.getOfrClsClsfCd())) {
                                    //쿠폰은 하나의 상품에만 적용시킨다.
                                    if(usedCouponList.contains(discount.getCpnId()+"|"+discount.getCpnIseSeq())) {
                                        removeCouponList.add(discount);
                                    }else {
                                        couponAmt = couponAmt.add(discount.getDsnAmt());
                                        usedCouponList.add(discount.getCpnId()+"|"+discount.getCpnIseSeq());
                                    }
                                }else {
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
                                .divide((product.getTxtnRt().add(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(100))),BigDecimal.ROUND_HALF_UP
                                );
                        orderLog.debug("OrderPayAlphaPointServiceImpl AMTordId : {} , supAmt : {}",product.getOrdId(),supAmt);
                        vatAmt = product.getOrdAmt().subtract(product.getDsnAmt()).subtract(supAmt);
                        orderLog.debug("OrderPayAlphaPointServiceImpl AMTordId : {} , vatAmt : {}",product.getOrdId(),vatAmt);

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
        for(OrderStockSVO stock : orderCheckStockList) {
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
        }catch (IllegalAccessException | InvocationTargetException e){
            LOG.debug("OrderPayAlphaPointServiceImpl getOrderData 재고 세팅 에러  cstId : {}", payTransVO.getCstId(), e);
            throw new RestException(HttpStatus.BAD_REQUEST, "재고 세팅 에러");
        }

        orderMasterSVO.setOrderDeliveryList(orderDeliveryList);
        return orderMasterSVO;

    }

    @Override
    public void orderReceipt(OrderMasterSVO orderMasterSVO, PayTransVO payTransVO) throws RestException {
        LOG.info("OrderPayAlphaPointServiceImpl orderReceipt orderMasterSVO >>>>>>>>>>>>>>> {}", orderMasterSVO);
        LOG.info("OrderPayAlphaPointServiceImpl orderReceipt payTransVO >>>>>>>>>>>>>>> {}", payTransVO);

        boolean nonCstYN = false;

        if(StringUtils.isEmpty(orderMasterSVO.getCstId())){
            nonCstYN = true;
            orderMasterSVO.setCstId(createCstId(orderMasterSVO, payTransVO));
        }

        CustomerFindCstIdSVO svo = new CustomerFindCstIdSVO();
        svo.setCstId(orderMasterSVO.getCstId());
        CustomerRVO cstRvo = customerMapper.searchCustomerByCstId(svo);

        String cnselTelno = "";

        if(cstRvo != null){
            cnselTelno = StringUtils.isEmpty(cstRvo.getCrtfTelNo()) ? cstRvo.getPhoneNo() : cstRvo.getCrtfTelNo();
        }

        LOG.debug("OrderPayAlphaPointServiceImpl orderReceipt cnselTelno : " + cnselTelno);

        orderPayMapper.insertOrderMaster(orderMasterSVO);

        int ordSeq = 1;
        String upperOrdSeq = "";

        // KSHOPSR-2205 선물하기
        // 선물하기 주문인지 조회
//        String orderType = CommonConstants.ORDER_TYPE_OD;
//        PresentOrderInfoRVO existPresentInfo = presentOrderMapper.selectExistPresentOrd(payTransVO);
//        if (StringUtil.isNotEmpty(existPresentInfo)) {
//          orderType = CommonConstants.ORDER_TYPE_PRESENT;
//        }
        orderMasterSVO.setOrderType(CommonConstants.ORDER_TYPE_OD);

        for(OrderDeliverySVO delivery: orderMasterSVO.getOrderDeliveryList()){
            String cstDlvAddrId = "";

            // KSHOPSR-1745 집계테이블 미반영 KSHOPSR-1643 비회원 주문데이터 저장시 전화번호 이력테이블 동기화
            delivery.setCstId(orderMasterSVO.getCstId());

            Map<String, Object> insertMap = new HashMap<String, Object>();
            insertMap.put("cstId", delivery.getCstId());
            insertMap.put("telNo", delivery.getCngMblTelno());
            insertMap.put("instprId", orderMasterSVO.getInstprId());
            insertMap.put("mdfprId", orderMasterSVO.getMdfprId());

            if(nonCstYN) {
                LOG.info(">>>>>>>>>> OrderPayAlphaPointServiceImpl Ecoupon insertMap", insertMap);
                try {
                    orderPayMapper.insertOrdCstTelnoH(insertMap);
                } catch(Exception e) {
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

                if(null != orderProductList && 0 < orderProductList.size()) {
                    for(int i = 0; i < orderProductList.size();  i++) {
                        orderQty = orderQty + orderProductList.get(i).getOrdQty();
                        orderAmt = orderAmt.add(orderProductList.get(i).getRlOrdAmt());

                        LOG.info("=====OrderPayAlphaPointServiceImpl orderQty : " + orderQty + "========orderAmt : " + orderAmt);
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

                if(null != deliveryFeeList && 0 < deliveryFeeList.size()) {
                    for(int i = 0; i < deliveryFeeList.size(); i++) {
                        dlvfAmt += Integer.parseInt(deliveryFeeList.get(i).getDlvfAmt());
                    }
                }
                prstMap.put("dlvfAmt", dlvfAmt);

                if("EC".equals(orderMasterSVO.getInstprId())) {
                    prstMap.put("intSlsTpCd", "02");
                    prstMap.put("rcntCnncMdaTpCd", "61");
                } else {
                    prstMap.put("intSlsTpCd", "03");
                    prstMap.put("rcntCnncMdaTpCd", "62");
                }

                try {
                    orderPayMapper.insertOrdCstOrdPrstS(prstMap);
                } catch(Exception e) {
                    LOG.error("OrderPayAlphaPointServiceImpl Ecoupon receipt insertOrdCstOrdPrstS error : " + e.toString());
                }
            }

            delivery.setCstId(orderMasterSVO.getCstId());

            cstDlvAddrId = delivery.getCstDlvAddrId();

            for(OrderProductSVO product: delivery.getOrderProductList()){
                OrderProductSVO productTmp = new OrderProductSVO();

                productTmp = (OrderProductSVO) product.clone();

                if(!"Y".equals(productTmp.getGfYn())){
                    upperOrdSeq = StringUtils.leftPad(String.valueOf(ordSeq),3,'0');
                }else{
                    productTmp.setGfPrdtOrdSeq(upperOrdSeq);
                }
                productTmp.setCstDlvAddrId(StringUtils.defaultString(cstDlvAddrId, orderMasterSVO.getCstId()+"00001"));//고객배송주소ID
                productTmp.setInstprId(orderMasterSVO.getInstprId());//등록자
                productTmp.setMdfprId(orderMasterSVO.getMdfprId());//수정자
                productTmp.setCstId(orderMasterSVO.getCstId());//고객ID
                //productTmp.setPrdChcSeq("001");
                productTmp.setOrdQtyTpCd(product.getOrderStock().getOrdQtyTpCd()); //주문수량구분코드
                productTmp.setStkoClsfTpCd("110");//출고유형구분코드 일반추하로 하드 코드 확인 필요

                productTmp.setRcvrNm(StringUtils.isEmpty(cstRvo.getCustNm()) ? delivery.getCngNm() : cstRvo.getCustNm());
                productTmp.setCnselTelno(StringUtils.isEmpty(cnselTelno) ? delivery.getCngMblIfyTelno()+delivery.getCngMblTelofTelNo()+delivery.getCngMblEchTelNo() : cnselTelno);

                LOG.debug("OrderPayAlphaPointServiceImpl productTmp.getOrdAmt() : " + productTmp.getOrdAmt());
                LOG.debug("OrderPayAlphaPointServiceImpl productTmp.getOrdQty() : " + productTmp.getOrdQty());
                LOG.debug("OrderPayAlphaPointServiceImpl product.getOrdQty() : " + product.getOrdQty());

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
                productTmp.setPayCmpDateCd(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payTransVO.getPayMnsCtlId())?"1":"0");
                productTmp.setPnTrtTpCd(StringUtils.isBlank(payTransVO.getCstIfyVal())?"00":"90"); //적립금대상구분코드 회원:00 비회원:90 적립금부여일경우만 들어가야할 것 같지만 일단 BO기준으로 넣음.

                //KSHOPSR-1406
                /*
                 * KSHOPSR-7225:2022.08.09:배송예정일적용.
                 */
                productTmp.setStkoArrDate(super.setStkoDlvArrDate(productTmp,false)); //출고예정일자
                //출고예정일자를 조회하지 못할경우 DateUtil에서 오류
                if (StringUtil.isEmpty(productTmp.getStkoArrDate())) {
                    productTmp.setDlvArrDtm(productTmp.getStkoArrDate());
                } else {
                    //productTmp.setDlvArrDtm(DateUtil.addDate(Calendar.DATE, DateUtil.parse(productTmp.getStkoArrDate(), "yyyy-MM-dd"), 1, "yyyy-MM-dd"));     //배송예정일시 (출고예정일 + 1)
                    productTmp.setDlvArrDtm(super.setStkoDlvArrDate(productTmp,true));    //배송예정일시
                }


                for(int i=1 ; i<=product.getOrdQty() ; i++) { // E쿠폰은 하나씩.

                    productTmp.setOrdSeq(StringUtils.leftPad(String.valueOf(ordSeq++),3,'0'));//주문일련번호
                    productTmp.setOrdQty(1);

                    // 매출공급금액
                    if(!"Y".equals(productTmp.getGfYn())){
                        if(CodeConstants.PRS_CLSF_CD_00.equals(productTmp.getPrsClsfCd())) {
                            productTmp.setSlsSplyAmt(productTmp.getRlOrdNamt());
                        }else if(CodeConstants.PRS_CLSF_CD_10.equals(productTmp.getPrsClsfCd())) {
                            productTmp.setSlsSplyAmt(productTmp.getRlOrdNamt().subtract( productTmp.getPrsCost().multiply(BigDecimal.valueOf(productTmp.getOrdQty()))));
                        }else if(CodeConstants.PRS_CLSF_CD_20.equals(productTmp.getPrsClsfCd())) {
//                        ROUND( ( 실제주문금액- (매입가격(PRS_PC) * 주문수량) )/1 .1, 0)
                            productTmp.setSlsSplyAmt(
                                    (productTmp.getRlOrdAmt().subtract(
                                            productTmp.getPrsPc().multiply(BigDecimal.valueOf(productTmp.getOrdQty()))
                                    )
                                    ).divide(BigDecimal.valueOf(1.1),BigDecimal.ROUND_HALF_UP)
                            );
                        }
                    }

                    // MD 사용자 아이디 저장을 위한 조회 처리 추가 2020-12-18 by Andrew Kim
                    if(StringUtils.isNotEmpty(product.getPrdId())) {
                        String mdUsrId = "";
                        Map<String, Object> paramMap = new HashMap<String, Object>();
                        paramMap.put("prdId", productTmp.getPrdId());

                        mdUsrId = orderPayMapper.selectMdUsrId(paramMap);

                        if(null != mdUsrId && !"".equals(mdUsrId)) {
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



                    //고객별 주문실적 집계 프로시저는
                    /*try{
                        SpOrdCstOrdPrstSVO vo = new SpOrdCstOrdPrstSVO();
                        vo.setCstId(orderMasterSVO.getCstId());
                        vo.setOrdId(product.getOrdId());
                        vo.setOrdSeq(productTmp.getOrdSeq());
                        vo.setOrdCnlSeq("");
                        vo.setOrdTyp("1");
                        vo.setSlsTpCd("61".equals(orderMasterSVO.getOrdMdaTpCd()) ? "02" : "03");
                        vo.setUserId(orderMasterSVO.getInstprId());

                        mypageOrderMapper.callSpOrdCstOrdPrstS(vo);
                        if (vo.getRCode() != 0) {
                            LOG.info("orderReceipt 주문-고객별 주문실적 집계 프로시져 오류 : {}", vo.toString());
                        }
                    }catch (Exception e){
                        LOG.info("주문-고객별 주문실적 집계 프로시져 오류 : ", e);
                    }*/


                    //상품  저장
                    // 사은품 여부값이 Y인 경우는 사은품이므로 주문상품 상세 테이블에 저장하지 않도록 처리 추가 2020-03-05 by Andrew Kim
                    if(!"Y".equals(productTmp.getGfYn())) {
                        orderPayMapper.insertOrderProduct(productTmp);
                    }

                    //할인 저장
                    for(OrderDiscountSVO discount: productTmp.getOrderDiscountList()){

                        if(CodeConstants.YN_Y.equals(discount.getLmtdQtyYn())) {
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
                        if(CodeConstants.OFR_CLS_CLSF_CD_20.equals(discount.getOfrClsClsfCd())) {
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
                        if(CodeConstants.OFR_CLS_CLSF_CD_50.equals(discount.getOfrClsClsfCd())) {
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
                    }catch (ReflectiveOperationException e){
                        String cstIfyVal = "";
                        if(orderMasterSVO != null && orderMasterSVO.getPayTransVO() != null && orderMasterSVO.getPayTransVO().getCstIfyVal() != null){
                            cstIfyVal = orderMasterSVO.getPayTransVO().getCstIfyVal();
                        }
                        LOG.info("OrderPayAlphaPointServiceImpl orderReceipt insertOrdStockDetail custId : {},  cstIfyVal : {}, 재고 설정 변경 오류 : ",orderMasterSVO.getCstId(), cstIfyVal, e);
                        throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
                    }

                    StringBuffer ecpnNo = new StringBuffer();
                    ecpnNo.append(productTmp.getOrdId().substring(2)).append(productTmp.getOrdSeq()).append(i < 10 ? "0"+i : i);
                    //E쿠폰주문상세
                    OrderEcpnDetailVO orderEcpnDetailVO = new OrderEcpnDetailVO();
                    orderEcpnDetailVO.setOrdId(productTmp.getOrdId());
                    orderEcpnDetailVO.setOrdSeq(productTmp.getOrdSeq());
                    orderEcpnDetailVO.setMblTelno(productTmp.getCnselTelno());
                    orderEcpnDetailVO.setEcpnNo(ecpnNo.toString());
//                    orderEcpnDetailVO.setEcpnDstStsCd(CodeConstants.ECPN_DST_STS_CD_00);
                    orderEcpnDetailVO.setEcpnDstStsCd(CodeConstants.ECPN_DST_STS_CD_40);
                    orderEcpnDetailVO.setInstprId(orderMasterSVO.getInstprId());
                    orderEcpnDetailVO.setMdfprId(orderMasterSVO.getMdfprId());
                    orderEcpnDetailVO.setRcvrNm(productTmp.getRcvrNm());
                    orderEcpnDetailVO.setDstMsgCnn(productTmp.getDlvMsgCnn());
                    orderEcpnDetailVO.setEcpnBkgDstYn("N"); //예약발송여부

                    orderPayMapper.insertEcpntOrderDetail(orderEcpnDetailVO);

                    // KSHOPSR-1514 E쿠폰 물류데이터 입력 오류 수정 (ord_ord_bsc_d 테이블에 ord_sts_cd값이 '20'으로 되어야 물류데이터 입력처리됨)
                    Map<String, Object> paramMap = new HashMap<String, Object>();
                    paramMap.put("ORD_CLSF_CD", CodeConstants.ORD_CLSF_10);
                    paramMap.put("USR_ID", payTransVO.getInstprId());
                    paramMap.put("ORD_ID", payTransVO.getOrdId());

                    LOG.debug("OrderPayAlphaPointServiceImpl exceEcouponInvcStatus payTransVO : " + payTransVO);
                    LOG.debug("OrderPayAlphaPointServiceImpl exceEcouponInvcStatus paramMap : " + paramMap);

                    orderPayMapper.exceEcouponInvcStatus(paramMap);

                    LOG.debug("OrderPayAlphaPointServiceImpl exceEcouponInvcStatus RESULT_CODE : " + paramMap.get("RESULT_CODE"));
                    LOG.debug("OrderPayAlphaPointServiceImpl exceEcouponInvcStatus RESULT_ARGUMENTS : " + paramMap.get("RESULT_ARGUMENTS"));
                    LOG.debug("OrderPayAlphaPointServiceImpl exceEcouponInvcStatus TOTAL_CNT : " + paramMap.get("TOTAL_CNT"));
                    LOG.debug("OrderPayAlphaPointServiceImpl exceEcouponInvcStatus SUCCES_CNT : " + paramMap.get("SUCCES_CNT"));
                    LOG.debug("OrderPayAlphaPointServiceImpl exceEcouponInvcStatus FAIL_CNT : " + paramMap.get("FAIL_CNT"));

                    int successCnt = Integer.parseInt(StringUtil.defaultString(paramMap.get("SUCCES_CNT"), "0"));
                    if (StringUtil.isEmpty(paramMap.get("RESULT_CODE")) || !"00000".equals(paramMap.get("RESULT_CODE")) || successCnt <= 0) {
                        LOG.error(">>>OrderPayAlphaPointServiceImpl 물류데이터결과코드:{}, 결과메시지:{}, 결과성공횟수:{}", paramMap.get("RESULT_CODE"), paramMap.get("RESULT_ARGUMENTS"), paramMap.get("SUCCES_CNT"));
                        throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "E쿠폰 물류데이터 입력에 실패하였습니다.");
                    }
                }

                LOG.debug("OrderPayAlphaPointServiceImpl productTmp: " + productTmp);
                LOG.debug("OrderPayAlphaPointServiceImpl productTmp.getAllCoUsrId(): " + productTmp.getAllCoUsrId());

                // KSHOPSR-11436 E쿠폰 제휴 주문시 제휴고객ID 등록누락 오류 수정
                if(StringUtils.isNotEmpty(productTmp.getAllCoUsrId())){
                    orderPayMapper.insertOrderAllCtlX(productTmp);
                }
            }

            // KSHOPSR-2205 선물하기 - 주문매핑테이블 상태  UPDATE
//            if (CommonConstants.ORDER_TYPE_PRESENT.equals(orderMasterSVO.getOrderType())) {
//              PresentOrderMappingSVO presentOrd = new PresentOrderMappingSVO();
//              presentOrd.setTmpOrdSeq(payTransVO.getTmpOrdSeq());
//              presentOrd.setOrdId(orderMasterSVO.getOrdId());
//              presentOrd.setGfStsCd(CodeConstants.PRESENT_ORD_STS_CD_20);
//              presentOrd.setMdfprId(orderMasterSVO.getMdfprId());
//
//              // E쿠폰은 수락 주문상태로 UPDATE
//              presentOrderMapper.updatePresentOrderInfo(presentOrd);
//            }
        }

        //재고 상태 변경
        StockOrdSVO stockOrdSVO = new StockOrdSVO();
        stockOrdSVO.setOrdId(payTransVO.getOrdId());
        stockOrdSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_100);
        stockMapper.deleteOrdStockDetail(stockOrdSVO);
    }

    @Override
    public OrderMasterSVO orderComplete(PayTransVO payTransVO, OrderMasterSVO orderMasterSVO) throws RestException {
        LOG.info("OrderPayAlphaPointServiceImpl orderComplete payTransVO >>>>>>>>>>>>>>> {}", payTransVO);
        LOG.info("OrderPayAlphaPointServiceImpl orderComplete orderMasterSVO >>>>>>>>>>>>>>> {}", orderMasterSVO);

        PayTransVO rvo = new PayTransVO();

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
//        if(payTransVO.getUsePssPnAmt() != null && payTransVO.getUsePssPnAmt().compareTo(BigDecimal.ZERO) > 0) {
//            super.orderPointUsePay(payTransVO, orderMasterSVO);
//        }

        // 알파포인트 결제
//        if (payTransVO.getUseAlphaPnAmt() != null && payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
//          super.orderAlphaPointUsePay(payTransVO, orderMasterSVO);
//        }

        //E쿠폰일때도 먼저 E쿠폰을 전송하기 때문에 전송시 필요한 PAY_ID를 먼저 채번한다.
        payTransVO.setPayId(orderPayMapper.selectPayId());

        LOG.info(">>>>>>>>>OrderPayAlphaPointServiceImpl 포인트로만 결제 여부 >>>>>>>>:{}", payTransVO.getOnlyPointYN());
        LOG.info(">>>>>>>>>OrderPayAlphaPointServiceImpl 적립금 결제금액 >>>>>>>>:{}", payTransVO.getUsePssPnAmt());
        LOG.info(">>>>>>>>>OrderPayAlphaPointServiceImpl 알파포인트 결제금액 >>>>>>>>:{}", payTransVO.getUseAlphaPnAmt());

        //PG 결제
        if(CodeConstants.YN_N.equals(payTransVO.getOnlyPointYN())) {
            try{
                rvo = super.pgResultTrans(payTransVO, orderMasterSVO);
                rvo.setUsePssPnAmt(payTransVO.getUsePssPnAmt());
                rvo.setUseAlphaPnAmt(payTransVO.getUseAlphaPnAmt());

                payTransVO.setTrstIdVal(rvo.getTrstIdVal());

                LOG.info("OrderPayAlphaPointServiceImpl orderComplete pgResultTrans rvo >>>>>>>>>>>>>>> {}", rvo);

                //throw new OrderPgRestException(500,"error");

            }catch (OrderPgRestException e) { //NKSHOPEMC-491 결제데이터 누락된 주문생성 오류 수정 - 기존로직에서 최대한 영향 없이 진행하려고 신규Exception생성
                orderLog.info("OrderPayAlphaPointServiceImpl orderComplete OrderPgRestException custId : {},  cstIfyVal : {}, e : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
                // E쿠폰 취소
                ecpnOrderError(orderMasterSVO);

                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
            }catch (RestException e){
                if(rvo != null) {
                    orderLog.info("OrderPayAlphaPointServiceImpl orderComplete RestException custId : {},  cstIfyVal : {}, rvo : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), rvo.toString(), e);
                }else{
                    orderLog.info("OrderPayAlphaPointServiceImpl orderComplete RestException custId : {},  cstIfyVal : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
                }

                // E쿠폰 취소
                ecpnOrderError(orderMasterSVO);

                throw new OrderRestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getPayMessage());
            }catch (Exception e){
                if(rvo != null) {
                    orderLog.info("OrderPayAlphaPointServiceImpl orderComplete RestException custId : {},  cstIfyVal : {}, rvo : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), rvo.toString(), e);
                }else{
                    orderLog.info("OrderPayAlphaPointServiceImpl orderComplete RestException custId : {},  cstIfyVal : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
                }

                // E쿠폰 취소
                ecpnOrderError(orderMasterSVO);

                throw new OrderRestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getPayMessage());
            }

            if(!rvo.isPayState()){//pg 연동은 잘 됐으나 오류 값이 리턴 됐을 경우 모두 rollback 한다.
                orderLog.info("OrderPayAlphaPointServiceImpl orderComplete PayState custId : {},  cstIfyVal : {}, rvo : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), rvo.toString());

                // E쿠폰 취소
                ecpnOrderError(orderMasterSVO);

                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getPayMessage());
            }
            orderMasterSVO.setPayTransVO(rvo);
        } else {
            orderMasterSVO.setPayTransVO(payTransVO);
        }

        // E-쿠폰 발송 순서 변경 - 쿠폰 발송 후 결제 실패 시 쿠폰 취소가 되지 않는 문제 해결을 위해
        // 이 단계까지 오면 이미 결제는 완료된 상태이므로 E-쿠폰 발송 처리하면 됨. 2021-05-14 by Andrew Kim
        List<OrderEcpnDetailVO> returnList = new ArrayList<>();

        //E쿠폰 발송.
        returnList = sendEcouopn(payTransVO, orderMasterSVO, returnList, 1);

        LOG.info("OrderPayAlphaPointServiceImpl orderComplete 1returnList >>>>>>>>>>>>>>> {}", returnList);

        if(returnList != null && returnList.size() > 0) {
            returnList = sendEcouopn(payTransVO, orderMasterSVO, returnList, 2);

            LOG.info("OrderPayAlphaPointServiceImpl orderComplete 2returnList >>>>>>>>>>>>>>> {}", returnList);

            if(returnList != null && returnList.size() > 0) {
                returnList = sendEcouopn(payTransVO, orderMasterSVO, returnList, 3);

                LOG.info("OrderPayAlphaPointServiceImpl orderComplete 3returnList >>>>>>>>>>>>>>> {}", returnList);

                // 3회 발송 시도에도 실패하면 예약 배치를 통해 한 번 더 발송을 시도하고 그래도 실패 시 SR 남기고 종료
                // application.properties 에 배치 서버 주소 등록 필요
                if(null != returnList && 0 < returnList.size()) {
//                    Date curDate = new Date();
//                    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
//                    String currentDate = sdf.format(curDate);
//
//                    RestResponse<?> restResponse = new RestResponse<>();
//
//                    String batchReserve = batchServerUrl + "/reservation/resendEcoupon/" + orderMasterSVO.getOrdId() + "/" + orderMasterSVO.getNonCstPhoneNo() + "/" + payTransVO.getPayId() + "/" + orderMasterSVO.getCstId() + "/" + currentDate;
//                    LOG.info("===== OrderPayAlphaPointServiceImpl batch_server_url : " + batchReserve);
//
//                    if(null != restUtil) {
//                        restUtil.sendGETRestFul(batchReserve, RestResponse.class).getBody();
//                    } else {
//                        LOG.info("===== OrderPayAlphaPointServiceImpl rest util is null");
//                    }

//                    try {
//                        List<OrderEcpnDetailVO> orderEcpnDetailList = null;
//                        orderEcpnDetailList = orderPayMapper.getECouponList(payTransVO.getOrdId());
//
//                        if(null != orderEcpnDetailList && 0 < orderEcpnDetailList.size()) {
//                            for(OrderEcpnDetailVO orderEcpnDetailVO : orderEcpnDetailList) {
//                                OrderEcpnDetailVO successVO = new OrderEcpnDetailVO();
//                                successVO.setOrdId(orderMasterSVO.getOrdId());
//                                successVO.setOrdSeq(orderEcpnDetailVO.getOrdSeq());
//                                successVO.setEcpnDstSeq(orderEcpnDetailVO.getEcpnDstSeq());
//                                successVO.setEcpnDstStsCd(CodeConstants.ECPN_DST_STS_CD_40);
//                                successVO.setEcpnNo(orderEcpnDetailVO.getEcpnNo());
//                                successVO.setMdfprId(orderMasterSVO.getMdfprId());
//
//                                orderPayMapper.updateEcpntOrderDetail(successVO);
//                            }
//                        }
//                    } catch(Exception e) {
//                        LOG.error("===== OrderPayAlphaPointServiceImpl error : " + e.toString());
//                    }

                    LOG.info("OrderPayAlphaPointServiceImpl orderComplete fail payTransVO >>>>>>>>>>>>>>> {}", payTransVO);
                    throw new RestException(HttpStatus.BAD_REQUEST, "알파포인트 충전에 실패하였습니다.");
                    // 발송 실패한 경우 기 결제한 내용 결제 취소 처리 추가 / E-쿠폰의 경우 신용카드, 카카오페이, 삼성페이만 존재하므로 해당 항목에 대해서만 취소 처리 2021-11-22 by Andrew Kim
//                    if(null != payTransVO.getPayMnsCtlId() && !"".equals(payTransVO.getPayMnsCtlId())) {
//                        // PG사별, 결제수단별 결제 취소 처리
//                        LOG.info("OrderPayAlphaPointServiceImpl payTransVO.getPgCoId() : {}", payTransVO.getPgCoId());
//                        switch(payTransVO.getPgCoId()) {
//                            case PgConstants.PAY_PG_NEW_INICIS_AP:
//                                MypageOrderPayRVO mypageOrderPayRVO = new MypageOrderPayRVO();
//                                mypageOrderPayRVO.setPgCoId(payTransVO.getPgCoId());
//                                mypageOrderPayRVO.setMid(payTransVO.getMid());
//                                mypageOrderPayRVO.setIntfYn("N");
//
//                                String inicisShopKey = pgMidInfoMapper.selectShopKey(mypageOrderPayRVO);
//                                String[] inicisShopKeyArr = inicisShopKey.split(":");
//                                String secret="";
//                                String iv = "";
//                                if(inicisShopKeyArr.length>1) secret = inicisShopKeyArr[1];
//                                if(inicisShopKeyArr.length>2) iv = inicisShopKeyArr[2];
//
//                                InicisCancelTransSVO inicisCancelTransSVO = new InicisCancelTransSVO();
//                                inicisCancelTransSVO.setMid(payTransVO.getMid());
//                                inicisCancelTransSVO.setOldtid(payTransVO.getTrstIdVal());
//                                inicisCancelTransSVO.setCurrency("WON");
//                                inicisCancelTransSVO.setPrice(payTransVO.getRlTotalOrdAmt().toString());
//                                inicisCancelTransSVO.setConfirmPrice("0");
//                                inicisCancelTransSVO.setIsRepay(CodeConstants.YN_N);
//
//                                inicisCancelTransSVO.setCancelMsg("포인트 충전취소");
//                                inicisCancelTransSVO.setPayMnsCtlId(payTransVO.getPayMnsCtlId());
//                                inicisCancelTransSVO.setApiKey(secret);
//                                inicisCancelTransSVO.setApiIV(iv);
//
//                                // 클라이언트 IP 추가
//                                try{
//                                    InetAddress inetAddress = InetAddress.getLocalHost();
//                                    inicisCancelTransSVO.setClientIp(inetAddress.getHostAddress());
//                                }catch (UnknownHostException e) {
//                                    LOG.info("InetAddress.getLocalHost() Error : ", e);
//                                }
//
//                                LOG.info("OrderPayAlphaPointServiceImpl inicisCancelTransSVO : {}", inicisCancelTransSVO);
//
//                                InicisCancelTransRVO inicisCancelTransRVO = null;
//                                inicisCancelTransRVO = inicisService.cancelResultTrans(inicisCancelTransSVO);
//
//                                LOG.info("OrderPayAlphaPointServiceImpl inicisCancelTransRVO : {}", inicisCancelTransRVO);
//
//                                if(null != inicisCancelTransRVO) {
//                                    LOG.info("OrderPayAlphaPointServiceImpl inicisCancelTransRVO.getResultMsg() : {}", inicisCancelTransRVO.getResultMsg());
//                                    throw new RestException(HttpStatus.BAD_REQUEST, inicisCancelTransRVO.getResultMsg());
//                                }
//
//                                break;
//
//                            case PgConstants.PAY_PG_INICIS:
//                                IniPayCancelTransSVO iniPayCancelTransSVO = new IniPayCancelTransSVO();
//                                iniPayCancelTransSVO.setMid(payTransVO.getMid());
//                                iniPayCancelTransSVO.setOldtid(payTransVO.getTrstIdVal());
//                                iniPayCancelTransSVO.setCurrency("WON");
//                                iniPayCancelTransSVO.setPrice(payTransVO.getRlTotalOrdAmt().toString());
//                                iniPayCancelTransSVO.setConfirmPrice("0");
//                                iniPayCancelTransSVO.setIsRepay(CodeConstants.YN_N);
//
//                                IniPayCancelTransRVO iniPayCancelTransRVO = null;
//                                iniPayCancelTransRVO = iniPayService.cancelResultTrans(iniPayCancelTransSVO);
//
//                                if(null != iniPayCancelTransRVO) {
//                                    throw new RestException(HttpStatus.BAD_REQUEST, iniPayCancelTransRVO.getResultMsg());
//                                }
//
//                                break;
//                            case PgConstants.PAY_PG_KCP:
//                                KcpPayCancelTransSVO kcpPayCancelTransSVO = new KcpPayCancelTransSVO();
//                                kcpPayCancelTransSVO.setTno(payTransVO.getTrstIdVal());
//                                try {
//                                    InetAddress inetAddress = InetAddress.getLocalHost();
//
//                                    kcpPayCancelTransSVO.setRemoteAddr(inetAddress.getHostAddress());
//                                } catch (UnknownHostException e) {
//                                    LOG.info("OrderPayAlphaPointServiceImpl InetAddress.getLocalHost() Error : ", e);
//                                }
//
//                                kcpPayCancelTransSVO.setModMny(payTransVO.getRlTotalOrdAmt().toString());
//                                kcpPayCancelTransSVO.setRemMny("0");
//                                kcpPayCancelTransSVO.setClaimAmt(payTransVO.getRlTotalOrdAmt().toString());
//                                kcpPayCancelTransSVO.setMid(payTransVO.getMid());
//                                kcpPayCancelTransSVO.setShopKey(payTransVO.getShopKey());
//
//                                KcpPayCancelTransRVO kcpPayCancelTransRVO = null;
//                                kcpPayCancelTransRVO = kcpPayService.cancelResultTrans(kcpPayCancelTransSVO);
//
//                                if(null != kcpPayCancelTransRVO) {
//                                    throw new RestException(HttpStatus.BAD_REQUEST, kcpPayCancelTransRVO.getResMsg());
//                                }
//
//                                break;
//                            case PgConstants.PAY_PG_SMILEPAY:
//                                SmilePayCancelTransSVO smilePayCancelTransSVO = new SmilePayCancelTransSVO();
//                                smilePayCancelTransSVO.setPayMethod("CARD");
//                                smilePayCancelTransSVO.setMid(payTransVO.getMid());
//                                smilePayCancelTransSVO.setTid(payTransVO.getTrstIdVal());
//                                smilePayCancelTransSVO.setCancelAmt(payTransVO.getRlTotalOrdAmt().toString());
//                                smilePayCancelTransSVO.setCancelMsg("주문취소");
//                                smilePayCancelTransSVO.setPartialCancelCode("0");
//
//                                SmilePayCancelTransRVO smilePayCancelTransRVO = null;
//                                smilePayCancelTransRVO = smilePayService.cancelResultTrans(smilePayCancelTransSVO);
//
//                                if(null != smilePayCancelTransRVO) {
//                                    throw new RestException(HttpStatus.BAD_REQUEST, smilePayCancelTransRVO.getResultMsg());
//                                }
//
//                                break;
//                        }
//                    }
                }
            }
        }

        //영수증 처리
        //현금영수증 k뱅크 추가 2020.03.09
//        if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payTransVO.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_BANK.equals(payTransVO.getPayMnsCtlId())
//                || PgConstants.PAY_MNS_CTL_ID_KPAY.equals(payTransVO.getPayMnsCtlId())){
//            insertCashReceiptsList(payTransVO, orderMasterSVO);
//        }

//        //결제 완료 치기
        // KSHOPSR-1514 물류쪽 프로시저 호출시 ord_ord_bsc_d.ord_sts_cd값이 이미 20으로 데이터 입력 되어야함.
        // orderComplete에 물류쪽 프로시저를  호출하게 되면 프로시저 실패시 rollback처리하면 PG승인건은 남아있게 됨, rollback처리 안하면 주문데이터중 물류데이터는 미입력됨
        // 그래서 orderReceipt에 프로시저 호출하게끔 처리하였으며,PG승인전에 ord_ord_bsc_d.ord_sts_cd값을  20으로 insert함
//        if(!PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payTransVO.getPayMnsCtlId())) {//무통장은 없어야 하는데 우선 로직은 넣어 놓는다.
//            try {
//                orderPayMapper.updateOrderProduct(payTransVO.getOrdId());
//            }catch (Exception e){
//                orderLog.info("updateOrderProduct error custId : {}, cstIfyVal : {} ",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
//            }
//        }

        //E쿠폰이 발송되면 배송완료로 업데이트.
        // KSHOPSR-1514 E쿠폰 물류프로시저호출시 ORD_ORD_BSC_D.ORD_STS_CD 80으로 update됨
//        try {
//            orderPayMapper.updateOrderStatus(payTransVO.getOrdId(), CodeConstants.ORD_STS_80);
//        }catch (Exception e){
//            orderLog.info("updateOrderStatus error custId : {}, cstIfyVal : {} ",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
//        }

        //결제완료시 쿠폰발급.
//        if(StringUtils.isNotBlank(payTransVO.getCstId())) {
//          super.getDownload1415CouponList(payTransVO,orderMasterSVO);
//        }

        try {
            LOG.info("OrderPayAlphaPointServiceImpl getUsePssAlphaPnAmt payTransVO.getCstId() : {}", orderMasterSVO.getCstId());

            GiftiShowPointRVO giftiShowPointRVO= giftishowAlphaPointApiService.getUsePssAlphaPnAmt(orderMasterSVO.getCstId());

            LOG.info("{}", giftiShowPointRVO);

            String usePssAlphaPnAmt = "0";

            LOG.info("OrderPayAlphaPointServiceImpl getUsePssAlphaPnAmt giftiShowPointRVO.getResCode() : {}", giftiShowPointRVO.getResCode());
            if("0000".equals(giftiShowPointRVO.getResCode())) {
                if (giftiShowPointRVO.getBalancePoint() != null && !giftiShowPointRVO.getBalancePoint().isEmpty()) {
                    usePssAlphaPnAmt = giftiShowPointRVO.getBalancePoint();
                } else {
                    usePssAlphaPnAmt = "0";
                }
            }

            LOG.info("OrderPayAlphaPointServiceImpl getUsePssAlphaPnAmt usePssAlphaPnAmt : {}", usePssAlphaPnAmt);
            LOG.info("OrderPayAlphaPointServiceImpl getUsePssAlphaPnAmt payTransVO.getRlTotalOrdAmt().toString() : {}", payTransVO.getRlTotalOrdAmt().toString());

            orderMasterSVO.setUsePssAlphaPnAmt(usePssAlphaPnAmt);
            orderMasterSVO.setApplyAlphaPnAmt(payTransVO.getRlTotalOrdAmt().toString());

            //SMS 또는 알림톡(주문자 알림톡/SMS)
            SMSSendSVO<OrderMasterSVO> smsSVO = new SMSSendSVO<>();
            smsSVO.setInstprId(orderMasterSVO.getInstprId());
            smsSVO.setMdfprId(orderMasterSVO.getMdfprId());
            smsSVO.setCustId(orderMasterSVO.getCstId());
            smsSVO.setData(orderMasterSVO);
            smsSVO.setSmsKnd("alpha_point_charge");
            messageService.sendSms(smsSVO);

            // E쿠폰 선물 수락자 알림톡/SMS
//            if (CommonConstants.ORDER_TYPE_PRESENT.equals(orderMasterSVO.getOrderType())) {
//              // 선물조회 URL
//              String presentShortUrl = presentOrderService.getPresentShortUrl(orderMasterSVO.getOrdId());
//              LOG.info(">>>>>>>>>>>>>>>>>선물 조회 URL : {} ", presentShortUrl);
//              orderMasterSVO.setPresentShortUrl(presentShortUrl);
//
//              List<OrderDeliverySVO> orderDeliveryList = orderMasterSVO.getOrderDeliveryList();
//
//            // 선물수락자 정보 - 선물하기는 복수배송지 지원안함
//            for (OrderDeliverySVO delivery : orderDeliveryList) {
//              orderMasterSVO.setPresentSendPhoneNo(delivery.getCngMblTelno());
//              orderMasterSVO.setPresentReceiverNm(delivery.getCngNm());
//            }
//
//            LOG.info(">>>>>>>>>>>>>>>>>선물 수락자 정보: 이름:{}, 전화번호:{} ", orderMasterSVO.getPresentReceiverNm(), orderMasterSVO.getPresentSendPhoneNo());
//              SMSSendSVO<OrderMasterSVO> smsPresentSVO = new SMSSendSVO<>();
//              smsPresentSVO.setCustId(orderMasterSVO.getCstId());
//              smsPresentSVO.setData(orderMasterSVO);
//              smsPresentSVO.setPresentSendYN("Y");
//              smsPresentSVO.setSmsKnd("order_present_ecoupon_send");
//              messageService.sendSms(smsPresentSVO);
//            }

            // 제휴 마케팅 문자/알림톡 발송 대상 여부 확인 후 제휴 마케팅 문자/알림톡 발송 처리 추가 2022-03-21 by Andrew Kim
//            List<Map<String, Object>> chkList = new ArrayList<Map<String, Object>>();
//
//            try {
//                // 제휴 마케팅 정보 확인
//                chkList = promotionService.chkAllianceMktYn();
//
//                // 제휴 마케팅 정보가 있을 경우 마케팅 문자 발송 처리 추가
//                if(null != chkList && 0 < chkList.size()) {
//                    for(int i=0; i < chkList.size(); i++) {
//                        // 스케줄 타입을 확인하여 0인 경우만 즉시 발송에 해당, 1인 경우는 예약 발송 2022-04-06 by Andrew Kim
//                        if(null != chkList.get(i).get("SCHEDULE_TYPE") && !"".equals(chkList.get(i).get("SCHEDULE_TYPE"))) {
//                            if("0".equals(chkList.get(i).get("SCHEDULE_TYPE"))) {
//                                Map<String, Object> paramMap = new HashMap<String, Object>();
//                                paramMap.put("cstId", String.valueOf(orderMasterSVO.getCstId()));
//                                paramMap.put("allMktgId", String.valueOf(chkList.get(i).get("ALL_MKTG_ID")));
//                                paramMap.put("dplcSnPhbtMmsCunt", Integer.parseInt(String.valueOf(chkList.get(i).get("DPLC_SN_PHBT_MMS_CUNT"))));
//
//                                List<Map<String, Object>> allMktCstList = new ArrayList<Map<String, Object>>();
//
//                                // 제휴 마케팅 문자/알림톡 발송 대상자 조회
//                                allMktCstList = orderPayMapper.selectAllianceMktCstInfo(paramMap);
//
//                                // 제휴 마케팅 문자/알림톡 발송 대상자인 경우 문자/알림톡 발송 추가
//                                if(null != allMktCstList && 0 < allMktCstList.size()) {
//                                    for(int j=0; j < allMktCstList.size(); j++) {
//                                        SMSSendSVO<OrderMasterSVO> allSmsSVO = new SMSSendSVO<>();
//                                        allSmsSVO.setCustId(orderMasterSVO.getCstId());
//                                        allSmsSVO.setData(orderMasterSVO);
//                                        allSmsSVO.setMsgTmplSeq(String.valueOf(chkList.get(i).get("MSG_TMPL_SEQ")));
//                                        //allSmsSVO.setAllMktLinkUrl(String.valueOf(chkList.get(i).get("LNK_URL_ADDR")));
//                                        allSmsSVO.setCallBack(String.valueOf(chkList.get(i).get("CLBK_TELNO")));
//                                        allSmsSVO.setSmsKnd("all_mkt");
//                                        messageService.sendSms(allSmsSVO);
//
//                                        // 이력 테이블에 입력 처리 추가 2022-04-04 by Andrew Kim
//                                        Map<String, Object> insertMap = new HashMap<String, Object>();
//                                        insertMap.put("cstId", orderMasterSVO.getCstId());
//                                        insertMap.put("rcvMblTelNo", allMktCstList.get(j).get("CNG_MBL_TELNO"));
//                                        insertMap.put("allMktgId", String.valueOf(chkList.get(i).get("ALL_MKTG_ID")));
//                                        insertMap.put("instprId", orderMasterSVO.getInstprId());
//
//                                        orderPayMapper.insertAllMktgSmsHistory(insertMap);
//                                    }
//                                }
//                            } else {
//                                // 스케줄 타입이 1인 경우는 예약 발송이므로 예약 발송 시간을 세팅하여 발송 처리 필요 2022-04-06 by Andrew Kim
//                            }
//                        }
//                    }
//                }
//            } catch(Exception e) {
//                LOG.error("=====Error : " + e.toString());
//            }

        } catch (Exception e) {
            LOG.error("SEND SMS ERROR custId : {}, cstIfyVal : {} :", payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
        }
//
//        //메일전송.
//        super.sendEmail(payTransVO, orderMasterSVO);


        LOG.info("OrderPayAlphaPointServiceImpl orderComplete regPayCdet payTransVO >>>>>>>>>>>>>>> {}", payTransVO);
        LOG.info("OrderPayAlphaPointServiceImpl orderComplete regPayCdet orderMasterSVO >>>>>>>>>>>>>>> {}", orderMasterSVO);
        LOG.info("OrderPayAlphaPointServiceImpl orderComplete regPayCdet rvo >>>>>>>>>>>>>>> {}", rvo);

        // 결제 정보 전달 매체연동 (regPayCdet) start
        RegPayCdetSVO regPayCdetSVO = new RegPayCdetSVO();
        regPayCdetSVO.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_AP);
        regPayCdetSVO.setOrdId(payTransVO.getOrdId());
        regPayCdetSVO.setPayCd(payTransVO.getOrdId()); //결제코드 - 주문번호
        regPayCdetSVO.setTotalAmt(payTransVO.getRlTotalOrdAmt().toString()); //전체금액 - 주문금액(결제/할인수단별 금액 합)
        regPayCdetSVO.setMediaPayMeansCd("97"); //매체결제수단코드 - 09: 포인트(유상), 12:할인쿠폰, 15: KT멤버십포인트, 18:적립금, 97:PG
        regPayCdetSVO.setPgTypeCd("01"); //PG유형코드 - 01: 이니시스, 12: KICC
        // PG결제유형코드
        // 18: 신용카드(포인트충전), 19:실시간계좌이체(포인트충전) - 개발
        // 20: 신용카드(포인트충전), 21:실시간계좌이체(포인트충전) - 상용
        String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));
        LOG.info("OrderPayAlphaPointServiceImpl orderComplete activeProfile >>>>>>>>>>>>>>> {}", activeProfile);
        String pgPayTypeCd = "";

        if(activeProfile.equalsIgnoreCase("local")
                || activeProfile.equalsIgnoreCase("dev")
                || activeProfile.equalsIgnoreCase("tb")
                || activeProfile.equalsIgnoreCase("stage")){
            pgPayTypeCd = PgConstants.PAY_MNS_CTL_ID_CARD.equals(payTransVO.getPayMnsCtlId()) ? "18" : "19";
        }else{
            pgPayTypeCd = PgConstants.PAY_MNS_CTL_ID_CARD.equals(payTransVO.getPayMnsCtlId()) ? "20" : "21";
        }

        regPayCdetSVO.setPgPayTypeCd(pgPayTypeCd);
        regPayCdetSVO.setPgMid(payTransVO.getMid()); //PGMID정보
        regPayCdetSVO.setPaySprtonCd("01"); //결제구분코드 - 01: 구매, 02: 충전
        regPayCdetSVO.setPayStatusCd("01"); //결제상태코드 - 01: 결제, 02: 취소
        regPayCdetSVO.setPayAmt(payTransVO.getRlTotalOrdAmt().toString()); //결제금액 - 호출 결제 수단의 결제/할인금액
        regPayCdetSVO.setPayRstCd("0000"); //결제결과코드
        regPayCdetSVO.setPayRstMsg("정상처리되었습니다."); //결제결과코드메시지
        regPayCdetSVO.setPayApprvNo(rvo.getApvNo()); // PG승인번호
        regPayCdetSVO.setPayDtm(getDateTimeFormatter(rvo.getApvDtm(), "yyyyMMddHHmmss")); // 결제완료일시 (e.g. 20250430085131)
        regPayCdetSVO.setSiteTypeCd("03"); //사이트유형코드 01: CMS, 02: B2B, 03: B2C, 04: PREMIUM, 05: 기타
        regPayCdetSVO.setMediaMemTypeCd("01"); //매체회원유형코드 - 01: 포인트회원

        regPayCdetSVO.setInstprId(payTransVO.getInstprId());
        regPayCdetSVO.setMdfprId(payTransVO.getMdfprId());

        // 대표고객아이디 조회
//        CustomerRVO customerRVO =  customerMapper.searchDlgCstIdByCstId(payTransVO.getCstId());
//        LOG.info("OrderPayAlphaPointServiceImpl orderComplete customerRVO >>>>>>>>>>>>>>> {}", customerRVO);
//
//        String dlgCstId = customerRVO.getDlgCstId();
//        LOG.info("OrderPayAlphaPointServiceImpl orderComplete dlgCstId >>>>>>>>>>>>>>> {}", dlgCstId);
        regPayCdetSVO.setMemId(payTransVO.getCstId());//사용자ID - 회원번호

//        regPayCdetSVO.setCancel_url(""); //결제취소 호출 URL
//        regPayCdetSVO.setBankCd(""); //은행코드
//        regPayCdetSVO.setAccntNo(""); //계좌번호 - 사용하지 않음
//        regPayCdetSVO.setDepsorNm(""); //예금주명 - 사용하지 않음
//        regPayCdetSVO.setShopId(""); //매장아이디 - 사용하지 않음

        LOG.info("OrderPayAlphaPointServiceImpl orderComplete regPayCdetSVO >>>>>>>>>>>>>>> {}", regPayCdetSVO);
        MhowsResult mhowsResult = ecouponService.regPayCdet(regPayCdetSVO);

        LOG.info("OrderPayAlphaPointServiceImpl orderComplete mhowsResult >>>>>>>>>>>>>>> {}", mhowsResult);
        // 결제 정보 전달 매체연동 (regPayCdet) end

        return orderMasterSVO;
    }

    private List<OrderEcpnDetailVO> sendEcouopn (PayTransVO payTransVO, OrderMasterSVO orderMasterSVO, List<OrderEcpnDetailVO> list, int tryCnt) throws RestException {
        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn payTransVO >>>>>>>>>>>>>>> {}", payTransVO);
        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn orderMasterSVO >>>>>>>>>>>>>>> {}", orderMasterSVO);
        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn list >>>>>>>>>>>>>>> {}", list);
        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn tryCnt >>>>>>>>>>>>>>> {}", tryCnt);


        List<OrderEcpnDetailVO> orderEcpnDetailList = null;
        List<OrderEcpnDetailVO> successList = new ArrayList<>();
        List<OrderEcpnDetailVO> returnList = new ArrayList<>();
        List<String> pinNoList = new ArrayList<>();
        boolean cancel = false;

        if(list != null && list.size() > 0) {
            successList.addAll(list);
        }

        String prdId = "";

        if (orderMasterSVO != null
                && orderMasterSVO.getOrderDeliveryList() != null
                && !orderMasterSVO.getOrderDeliveryList().isEmpty()
                && orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList() != null
                && !orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().isEmpty()
                && orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0) != null) {

            prdId = orderMasterSVO.getOrderDeliveryList()
                    .get(0)
                    .getOrderProductList()
                    .get(0)
                    .getPrdId();
        }

        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn prdId >>>>>>>>>>>>>>> {}", prdId);

        //E쿠폰 발송
        try {
            //String  couponSendSeq = "001";
            orderEcpnDetailList = orderPayMapper.getECouponList(payTransVO.getOrdId());
            //int i = 0;

            LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn orderEcpnDetailList >>>>>>>>>>>>>>> {}", orderEcpnDetailList);

            for(OrderEcpnDetailVO orderEcpnDetailVO : orderEcpnDetailList) {
                LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn orderEcpnDetailVO >>>>>>>>>>>>>>> {}", orderEcpnDetailVO);
                //String trId = orderEcpnDetailVO.getOrdId()+ orderEcpnDetailVO.getOrdSeq() + couponSendSeq;
                MhowsRequestResponse mhowsRequestResponse = null;

                RequestEcouponSVO requestEcouponSVO = new RequestEcouponSVO();
                requestEcouponSVO.setMsg(orderEcpnDetailVO.getDstMsgCnn()+"\nFrom." + orderEcpnDetailVO.getSndrNm());
                requestEcouponSVO.setTitle("KT알파 쇼핑 기프티쇼 도착"); // AS-IS
                requestEcouponSVO.setCallback(orderMasterSVO.getNonCstPhoneNo());
                requestEcouponSVO.setGoodsId(orderEcpnDetailVO.getDlrPrdId());
                requestEcouponSVO.setPhoneNo(orderEcpnDetailVO.getMblTelno());
                requestEcouponSVO.setTrId(orderEcpnDetailVO.getEcpnNo());
                requestEcouponSVO.setGubun("Y");
                requestEcouponSVO.setUserId(orderMasterSVO.getCstId());
                requestEcouponSVO.setInstprId(orderMasterSVO.getInstprId());
                requestEcouponSVO.setMdfprId(orderMasterSVO.getMdfprId());
                requestEcouponSVO.setPrdId(prdId);
                //requestEcouponSVO.setAutoRefundFlag("E"); //E:추후신청(default), G:기쇼포인트, D:기부하기
                //requestEcouponSVO.setBannerId(bannerId);
                //requestEcouponSVO.setEncFlag(encFlag);
                requestEcouponSVO.setPayId(payTransVO.getOrdId());
                //KSHOPSR-168 E쿠폰 핀번호 수신되는 오류 수정
                requestEcouponSVO.setSmsFlag("N");
                requestEcouponSVO.setOrdId(payTransVO.getOrdId());
                requestEcouponSVO.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_AP);
                //requestEcouponSVO.setTemplateId(templateId);
                //requestEcouponSVO.setVoucherFlag(voucherFlag);

                LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn requestEcouponSVO >>>>>>>>>>>>>>> {}", requestEcouponSVO);

                mhowsRequestResponse = ecouponService.requestEcoupon(requestEcouponSVO);

                LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn mhowsRequestResponse >>>>>>>>>>>>>>> {}", mhowsRequestResponse);

                boolean sendResult = StringUtils.isNotBlank(mhowsRequestResponse.getResult().getCode()) && "1000".equals(mhowsRequestResponse.getResult().getCode());
                LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn sendResult >>>>>>>>>>>>>>> {}", sendResult);

                try {
                    /* E쿠폰연동로그 저장 */
                    SaveECouponLogSVO saveECouponLogSVO = new SaveECouponLogSVO();
                    saveECouponLogSVO.setOrdId(orderEcpnDetailVO.getOrdId());                                            //주문아이디
                    saveECouponLogSVO.setOrdSeq(orderEcpnDetailVO.getOrdSeq());                                            //주문일련번호
                    saveECouponLogSVO.setEcpnDstSeq(orderEcpnDetailVO.getEcpnDstSeq());                                    //E쿠폰발송일련번호
                    saveECouponLogSVO.setCstId(orderMasterSVO.getCstId());                                                //고객ID
                    saveECouponLogSVO.setMblTelno(orderEcpnDetailVO.getMblTelno());                                    //휴대전화번호
                    saveECouponLogSVO.setReqsTypeVal("coupon_send");                                                    //요청타입값 couponCancel
                    if(null != mhowsRequestResponse) {
                        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn mhowsRequestResponse.getValue() >>>>>>>>>>>>>>> {}", mhowsRequestResponse.getValue());
                        if(null != mhowsRequestResponse.getValue()) {
                            if (null != mhowsRequestResponse.getValue().getTrId() && !"".equals(mhowsRequestResponse.getValue().getTrId())) {
                                LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn mhowsRequestResponse.getValue().getTrId() >>>>>>>>>>>>>>> {}", mhowsRequestResponse.getValue().getTrId());
                                saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + alphaPointMdcode + "&tr_id=" + mhowsRequestResponse.getValue().getTrId());                        //연동파라미터내용
//                            saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + alphaPointMdcode + "&tr_id=");
                            } else {
                                saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + alphaPointMdcode + "&tr_id=");
                            }
                        }else{
                            saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + alphaPointMdcode + "&tr_id=");
                        }
                    }
                    saveECouponLogSVO.setHngRslCdVal(sendResult ? "1000" : "9999");    //처리결과코드
                    saveECouponLogSVO.setHngRslCnn(sendResult ? "전송성공" : "전송실패");    //처리결과내용
                    saveECouponLogSVO.setInstprId(orderMasterSVO.getInstprId());

                    LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn saveECouponLogSVO >>>>>>>>>>>>>>> {}", saveECouponLogSVO);

                    restUtil.sendPOSTRestFul(apiCustOrdUrl + "/ecoupon/setECouponSendHistory", saveECouponLogSVO, RestResponse.class, restUtil.getHeader()).getBody();
                } catch(Exception e) {
                    LOG.info("OrderPayAlphaPointServiceImpl E쿠폰연동로그 저장 에러:{}", e);
                }

                //E쿠폰 PIN번호 체크
                if(null != mhowsRequestResponse.getValue()) {
                    if(sendResult && !StringUtils.isEmpty(mhowsRequestResponse.getValue().getPinNo())) {
                        LOG.info("OrderPayAlphaPointServiceImpl E쿠폰연동 E쿠폰 pin_no mhowsRequestResponse.getValue().getPinNo() :{}", mhowsRequestResponse.getValue().getPinNo());
                        OrderEcpnDetailVO successVO = new OrderEcpnDetailVO();
                        successVO.setOrdId(orderEcpnDetailVO.getOrdId());
                        successVO.setOrdSeq(orderEcpnDetailVO.getOrdSeq());
                        successVO.setEcpnDstSeq(orderEcpnDetailVO.getEcpnDstSeq());
                        successVO.setEcpnDstStsCd(CodeConstants.ECPN_DST_STS_CD_40);
                        successVO.setEcpnNo(mhowsRequestResponse.getValue().getCtrId());
                        successVO.setMdfprId(orderMasterSVO.getMdfprId());
                        successVO.setEcpnPinNo(mhowsRequestResponse.getValue().getPinNo());

                        pinNoList.add(mhowsRequestResponse.getValue().getPinNo());

                        orderPayMapper.updateEcpntOrderDetail(successVO);

                        //전송실패 대비하여 취소를 위해 trId 저장.
                        orderEcpnDetailVO.setTrId(mhowsRequestResponse.getValue().getTrId());
                        successList.add(orderEcpnDetailVO);
                    }else {
                        // 전송실패 건이 있으면 모두 취소함.
                        LOG.info("OrderPayAlphaPointServiceImpl E쿠폰연동 E쿠폰 pin_no 에러 mhowsRequestResponse :{}", mhowsRequestResponse);
                        LOG.info("OrderPayAlphaPointServiceImpl E쿠폰연동 E쿠폰 pin_no 에러 mhowsRequestResponse.getValue().getTrId() :{}", mhowsRequestResponse.getValue().getTrId());

                        cancel = true;
                        break;
                    }
                }else{
                    // 전송실패 건이 있으면 모두 취소함.
                    LOG.info("OrderPayAlphaPointServiceImpl E쿠폰연동 E쿠폰 pin_no 에러 mhowsRequestResponse.getValue() null :{}", mhowsRequestResponse.getValue());

                    cancel = true;
                    break;
                }


                //i++;
            }

        }catch(Exception e) {
            LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn custId : {}, cstIfyVal : {}  ## E쿠폰 발송 실패!! ", payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
            if(tryCnt == 3) {
                cancel = true;
            }else {
                //retry = true; // 외부 요인에 의해 발송 실패됐을 경우 다시 시도함.
                returnList.addAll(successList);
            }
        }

        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn cancel >>>>>>>>>>>>>>> {}", cancel);
        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn pinNoList >>>>>>>>>>>>>>> {}", pinNoList);

        // 상품권 전환 및 알파포인트 적립 서비스
        if (!cancel && pinNoList.size() > 0) {
            try {
                // 기프티쇼 플랫폼은 발행/교환이 최소 1초 간격이 있어야 가능
                // 1초 대기
                Thread.sleep(1000);

                payTransVO.setPrdId(prdId);
                boolean alphaPointCharge = giftishowAlphaPointApiService.alphaPointCharge(payTransVO, pinNoList);

                LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn alphaPointCharge >>>>>>>>>>>>>>> {}", alphaPointCharge);

                //포인트충전(상품권 -> 포인트 전환 프로세스) 실패
                if(!alphaPointCharge) {
                    cancel = true;
                    returnList.addAll(successList);
                }
            } catch(Exception e) {
                LOG.error("OrderPayAlphaPointServiceImpl alphaPointCharge 실패, sendEcouopn 재시도 유도 : {}", e.getMessage());
                cancel = true;
                // returnList에 성공건을 그대로 재시도하도록 담아주면 됨
                returnList.addAll(successList);
            }
        }

        // 전송 성공 건 모두 취소함.
        LOG.info(">>>>>>OrderPayAlphaPointServiceImpl successList>>>:{}", successList.toString());
        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn 222cancel >>>>>>>>>>>>>>> {}", cancel);
        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn returnList >>>>>>>>>>>>>>> {}", returnList.toString());
        if(cancel) {
            try {
                LOG.info(">>>>>>OrderPayAlphaPointServiceImpl 취소요청>>>>>>>>>>>>>");
                cancelEcouopn(successList, orderMasterSVO);
            }catch(Exception e1) {
                LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn custId : {}, cstIfyVal : {} ## E쿠폰 취소 실패!! ", payTransVO.getCstId(), payTransVO.getCstIfyVal(), e1);

                try {
                    cancelEcouopn(successList, orderMasterSVO);
                }catch(Exception e2) {
                    LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn custId : {}, cstIfyVal : {} ## E쿠폰 취소 실패!! ", payTransVO.getCstId(), payTransVO.getCstIfyVal(), e2);

                    try {
                        cancelEcouopn(successList, orderMasterSVO);
                    }catch(Exception e3) {
                        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn custId : {}, cstIfyVal : {} ## E쿠폰 취소 실패!! ", payTransVO.getCstId(), payTransVO.getCstIfyVal(), e3);
                    }
                }
            }
        }

        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn 333cancel >>>>>>>>>>>>>>> {}", cancel);
        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn 333tryCnt >>>>>>>>>>>>>>> {}", tryCnt);
        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn successList.size() >>>>>>>>>>>>>>> {}", successList.size());
        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn 333payTransVO >>>>>>>>>>>>>>> {}", payTransVO);

        if((tryCnt == 3 && cancel == true) || successList.size() == 0) {
            // 발송 실패한 경우 기 결제한 내용 결제 취소 처리 추가 / E-쿠폰의 경우 신용카드, 카카오페이, 삼성페이만 존재하므로 해당 항목에 대해서만 취소 처리 2021-11-22 by Andrew Kim
            if(null != payTransVO.getPayMnsCtlId() && !"".equals(payTransVO.getPayMnsCtlId())) {
                // PG사별, 결제수단별 결제 취소 처리
                switch(payTransVO.getPgCoId()) {
                    case PgConstants.PAY_PG_NEW_INICIS_AP:
                        MypageOrderPayRVO mypageOrderPayRVO = new MypageOrderPayRVO();
                        mypageOrderPayRVO.setPgCoId(payTransVO.getPgCoId());
                        mypageOrderPayRVO.setMid(payTransVO.getMid());
                        mypageOrderPayRVO.setIntfYn("N");

                        String inicisShopKey = pgMidInfoMapper.selectShopKey(mypageOrderPayRVO);
                        String[] inicisShopKeyArr = inicisShopKey.split(":");
                        String secret="";
                        String iv = "";
                        if(inicisShopKeyArr.length>1) secret = inicisShopKeyArr[1];
                        if(inicisShopKeyArr.length>2) iv = inicisShopKeyArr[2];

                        InicisCancelTransSVO inicisCancelTransSVO = new InicisCancelTransSVO();
                        inicisCancelTransSVO.setMid(payTransVO.getMid());
                        inicisCancelTransSVO.setOldtid(payTransVO.getTrstIdVal());
                        inicisCancelTransSVO.setCurrency("WON");
                        inicisCancelTransSVO.setPrice(payTransVO.getRlTotalOrdAmt().toString());
                        inicisCancelTransSVO.setConfirmPrice("0");
                        inicisCancelTransSVO.setIsRepay(CodeConstants.YN_N);

                        inicisCancelTransSVO.setCancelMsg("포인트 충전취소");
                        inicisCancelTransSVO.setPayMnsCtlId(payTransVO.getPayMnsCtlId());
                        inicisCancelTransSVO.setApiKey(secret);
                        inicisCancelTransSVO.setApiIV(iv);

                        // 클라이언트 IP 추가
                        try{
                            InetAddress inetAddress = InetAddress.getLocalHost();
                            inicisCancelTransSVO.setClientIp(inetAddress.getHostAddress());
                        }catch (UnknownHostException e) {
                            LOG.info("InetAddress.getLocalHost() Error : ", e);
                        }

                        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn inicisCancelTransSVO >>>>>>>>>>>>>>> {}", inicisCancelTransSVO);

                        InicisCancelTransRVO inicisCancelTransRVO = null;
                        inicisCancelTransRVO = inicisService.cancelResultTrans(inicisCancelTransSVO);

                        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn inicisCancelTransRVO >>>>>>>>>>>>>>> {}", inicisCancelTransRVO);

                        if(null != inicisCancelTransRVO) {
                            throw new RestException(HttpStatus.BAD_REQUEST, inicisCancelTransRVO.getResultMsg());
                        }

                        break;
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

                        if(null != iniPayCancelTransRVO) {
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
                            LOG.info("OrderPayAlphaPointServiceImpl InetAddress.getLocalHost() Error : ", e);
                        }

                        kcpPayCancelTransSVO.setModMny(payTransVO.getRlTotalOrdAmt().toString());
                        kcpPayCancelTransSVO.setRemMny("0");
                        kcpPayCancelTransSVO.setClaimAmt(payTransVO.getRlTotalOrdAmt().toString());
                        kcpPayCancelTransSVO.setMid(payTransVO.getMid());
                        kcpPayCancelTransSVO.setShopKey(payTransVO.getShopKey());

                        KcpPayCancelTransRVO kcpPayCancelTransRVO = null;
                        kcpPayCancelTransRVO = kcpPayService.cancelResultTrans(kcpPayCancelTransSVO);

                        if(null != kcpPayCancelTransRVO) {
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

                        if(null != smilePayCancelTransRVO) {
                            throw new RestException(HttpStatus.BAD_REQUEST, smilePayCancelTransRVO.getResultMsg());
                        }

                        break;
                }
            }

            LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn E쿠폰 발송에 실패했습니다. cstId:"+orderMasterSVO.getCstId()+", tryCnt:"+tryCnt+", cancel:"+cancel+", successList.size:"+successList.size());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "E쿠폰 발송에 실패했습니다. cstId:"+orderMasterSVO.getCstId()+", tryCnt:"+tryCnt+", cancel:"+cancel+", successList.size:"+successList.size());
        }

        LOG.info("OrderPayAlphaPointServiceImpl sendEcouopn final returnList >>>>>>>>>>>>>>> {}", returnList.toString());
        return returnList;
    }

    private void cancelEcouopn (List<OrderEcpnDetailVO> successList, OrderMasterSVO orderMasterSVO) throws RestException {
        LOG.info("OrderPayAlphaPointServiceImpl cancelEcouopn successList >>>>>>>>>>>>>>> {}", successList);
        LOG.info("OrderPayAlphaPointServiceImpl cancelEcouopn orderMasterSVO >>>>>>>>>>>>>>> {}", orderMasterSVO);
        LOG.info("OrderPayAlphaPointServiceImpl cancelEcouopn successList.size()  >>>>>>>>>>>>>>> {}", successList.size() );

        //List<OrderEcpnDetailVO> successList = orderPayMapper.getECouponList(orderMasterSVO.getOrdId());

        if(successList != null && successList.size() > 0) {
            for(int i = 0; i < successList.size(); i++) {
                OrderEcpnDetailVO successVO = successList.get(i);

                EcouponCancelSVO svo = new EcouponCancelSVO();
                svo.setTrId(successVO.getTrId());
                svo.setOrdId(successVO.getOrdId());
                svo.setCstId(orderMasterSVO.getCstId());
                svo.setInstprId(orderMasterSVO.getInstprId());
                svo.setMdfprId(orderMasterSVO.getMdfprId());
                svo.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_AP);
                boolean successCancel = false;
                RestResponse<?> result1 = ecouponService.cancelEcoupon(svo);

                if(!HttpStatus.OK.toString().equals(result1.getResultCode())) {
                    RestResponse<?> result2 = ecouponService.cancelEcoupon(svo);

                    if(!HttpStatus.OK.toString().equals(result2.getResultCode())) {
                        RestResponse<?> result3 = ecouponService.cancelEcoupon(svo);
                        if(HttpStatus.OK.toString().equals(result3.getResultCode())) {
                            successCancel = true;
                        }
                    }else {
                        successCancel = true;
                    }
                }else {
                    successCancel = true;
                }
                if(successCancel) {
                    /* E쿠폰연동로그 저장 */
                    SaveECouponLogSVO cancelECouponLogSVO = new SaveECouponLogSVO();
                    cancelECouponLogSVO.setOrdId(successVO.getOrdId());                                           //주문아이디
                    cancelECouponLogSVO.setOrdSeq(successVO.getOrdSeq());                                         //주문일련번호
                    cancelECouponLogSVO.setEcpnDstSeq(successVO.getEcpnDstSeq());                                 //E쿠폰발송일련번호
                    cancelECouponLogSVO.setCstId(orderMasterSVO.getCstId());                                  //고객ID
                    cancelECouponLogSVO.setMblTelno(successVO.getMblTelno());                         //휴대전화번호
                    cancelECouponLogSVO.setReqsTypeVal("couponCancel");                                       //요청타입값 couponCancel
                    cancelECouponLogSVO.setLinkParamtrCnn("MDCODE=" + alphaPointMdcode +"&tr_id=" + successVO.getTrId());             //연동파라미터내용
                    cancelECouponLogSVO.setHngRslCdVal("0");  //처리결과코드
                    cancelECouponLogSVO.setHngRslCnn("Success");  //처리결과내용
                    cancelECouponLogSVO.setInstprId(orderMasterSVO.getInstprId());
                    mypageMapper.insertECouponSendHistory(cancelECouponLogSVO);                               //E쿠폰연동로그 저장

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
    private List<OrderProductSVO> setOrderStock(List<OrderStockSVO> orderStockList, OrderDeliverySVO delivery) throws IllegalAccessException, InvocationTargetException {
        LOG.info("OrderPayAlphaPointServiceImpl setOrderStock orderStockList >>>>>>>>>>>>>>> {}", orderStockList);
        LOG.info("OrderPayAlphaPointServiceImpl setOrderStock delivery >>>>>>>>>>>>>>> {}", delivery);

        List<OrderProductSVO> orderProductList = new ArrayList<>();
        OrderStockSVO setTmpStock;
        OrderProductSVO setTmpProduct;
        for (OrderProductSVO product : delivery.getOrderProductList()) {
            LOG.debug("OrderPayAlphaPointServiceImpl product =============> {},  {},  {}" ,product.getTmpOrdSeq(),product.getTmpOrdDtlSeq(),product.getOrdQty());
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
                        LOG.debug("OrderPayAlphaPointServiceImpl stock =============> {},  {},  {}" ,stock.getTmpOrdSeq(),stock.getTmpOrdDtlSeq(),stock.getOrdQty());
                        stock.setOrdQty(0);

                        break;
                    } else if (product.getOrdQty() < stock.getOrdQty()) {
                        setTmpStock = new OrderStockSVO();
                        BeanUtils.copyProperties(setTmpStock, stock);
                        setTmpStock.setOrdQty(product.getOrdQty());
                        product.setOrderStock(setTmpStock);
                        orderProductList.add(product);
                        stock.setOrdQty(stock.getOrdQty() - product.getOrdQty());
                        LOG.debug("OrderPayAlphaPointServiceImpl stock =============> {},  {},  {}" ,stock.getTmpOrdSeq(),stock.getTmpOrdDtlSeq(),stock.getOrdQty());
                        break;
                    }else if (product.getOrdQty() > stock.getOrdQty()) {
                        setTmpStock = new OrderStockSVO();
                        setTmpProduct = new OrderProductSVO();

                        BeanUtils.copyProperties(setTmpStock, stock);
                        BeanUtils.copyProperties(setTmpProduct, product);

                        setTmpProduct.setOrderStock(setTmpStock);
                        setTmpProduct.setOrdQty(stock.getOrdQty());
                        orderProductList.add(setTmpProduct);

                        product.setOrdQty(product.getOrdQty() - stock.getOrdQty());
//                      상품을 하나더 만들어야 한다.
                        LOG.debug("OrderPayAlphaPointServiceImpl stock =============> {},  {},  {}" ,stock.getTmpOrdSeq(),stock.getTmpOrdDtlSeq(),stock.getOrdQty());
                        stock.setOrdQty(0);
                    }
                }
            }
        }
        return orderProductList;
    }

    private void ecpnOrderError(OrderMasterSVO orderMasterSVO) {
        LOG.info("OrderPayAlphaPointServiceImpl ecpnOrderError orderMasterSVO >>>>>>>>>>>>>>> {}", orderMasterSVO);

        //todo E쿠폰 취소 처리
        List<OrderEcpnDetailVO> successList = orderPayMapper.getECouponList(orderMasterSVO.getOrdId());

        try {
            cancelEcouopn(successList, orderMasterSVO);
        }catch(Exception e1) {
            LOG.info("OrderPayAlphaPointServiceImpl cancelEcouopn custId : {}, cstIfyVal : {} ## E쿠폰 취소 실패1!! - ", e1);

            try {
                cancelEcouopn(successList, orderMasterSVO);
            }catch(Exception e2) {
                LOG.info("OrderPayAlphaPointServiceImpl cancelEcouopn custId : {}, cstIfyVal : {} ## E쿠폰 취소 실패2!! - ", e2);

                try {
                    cancelEcouopn(successList, orderMasterSVO);
                }catch(Exception e3) {
                    LOG.info("OrderPayAlphaPointServiceImpl cancelEcouopn custId : {}, cstIfyVal : {} ## E쿠폰 취소 실패3!! - ", e3);
                }
            }
        }
    }

    public void setECouponSendHistory (SaveECouponLogSVO svo) {
        LOG.info("OrderPayAlphaPointServiceImpl setECouponSendHistory svo >>>>>>>>>>>>>>> {}", svo);

        try {
            mypageMapper.insertECouponSendHistory(svo);
        } catch(Exception e) {
            LOG.error("OrderPayAlphaPointServiceImpl Ecoupon setECouponSendHistory error : " + e.toString());
        }
    }

    public static String getDateTimeFormatter(String inputDate, String format) {
        LOG.info("OrderPayAlphaPointServiceImpl getDateTimeFormatter inputDate >>>>>>>>>>>>>>> {}", inputDate);
        LOG.info("OrderPayAlphaPointServiceImpl getDateTimeFormatter format >>>>>>>>>>>>>>> {}", format);

        SimpleDateFormat outputFormat = new SimpleDateFormat(format);

        try {
            Date date;

            if (inputDate == null || inputDate.trim().isEmpty()) {
                date = new Date(); // 현재 시간
            } else {
                // 문자열 길이에 따라 입력 포맷 결정
                SimpleDateFormat inputFormat;
                if (inputDate.matches("\\d{14}")) { // yyyyMMddHHmmss
                    inputFormat = new SimpleDateFormat("yyyyMMddHHmmss");
                } else if (inputDate.matches("\\d{8}")) { // yyyyMMdd
                    inputFormat = new SimpleDateFormat("yyyyMMdd");
                } else {
                    inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                }

                date = inputFormat.parse(inputDate);
            }

            return outputFormat.format(date);
        } catch (Exception e) {
            LOG.error("DateTimeFormatter error", e);
            return outputFormat.format(new Date());
        }
    }
}

