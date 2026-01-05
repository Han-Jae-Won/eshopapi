package com.kth.nkshop.emc.cstord.web.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.AppCardPayService;
import com.kth.nkshop.emc.cstord.web.service.OrderSheetService;
import com.kth.nkshop.emc.cstord.web.service.QuickOrderService;
import com.kth.nkshop.emtc.domain.appCard.AppCardListRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListSVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.giftishow.MyCouponVO;
import com.kth.nkshop.emtc.domain.ord.order.*;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoSVO;
import com.kth.nkshop.emtc.domain.ord.quickOrder.QuickOrderInfoRVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("OrdQuickOrderServiceImpl")
public class QuickOrderServiceImpl implements QuickOrderService {

    private static final Logger LOG = LoggerFactory.getLogger(QuickOrderServiceImpl.class);

    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    private RestUtil restUtil;

    @Value("${api.custord.url}")
    private String ordApiUrl;

    @Autowired
    private OrderSheetService orderSheetService;

    @Autowired
    private AppCardPayService appCardPayService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public TempOrderSaveSVO getQuickOrderInfo(OrderSheetSVO orderSheetSVO, boolean checkLogin, HttpServletRequest request) throws RestException {

        //(요건추가) 주소정보 마스킹 관련해서 수정사항을 위해 추가
        String device = DeviceUtil.getDevice(request);

        // 주문 인증전 createTempOrderAndSearchPg 호출을 위한 param setting
        TempOrderSaveSVO tmpSvo = new TempOrderSaveSVO();

        // 주문 상품 조회
        orderSheetSVO.setQuickPayAccessYN(CodeConstants.YN_Y); //퀵결제에서 접근
        OrderSheetRVO orderSheetRVO = orderSheetService.getOrderSheet(orderSheetSVO, checkLogin, null);

        tmpSvo.setCstId(orderSheetSVO.getCstId());

        //퀵결제 관련 정보 조회를 먼저 진행
        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("cstId", orderSheetSVO.getCstId());
        requestMap.put("tmpOrdSeq", orderSheetSVO.getTmpOrdSeq());
        requestMap.put("productPaymentPSSRVO", orderSheetRVO.getProductPaymentPSS());
        QuickOrderInfoRVO quickOrderInfoRVO = new QuickOrderInfoRVO();
        quickOrderInfoRVO = this.getQuickOrderInfoFromOrdApi(requestMap);

        if(quickOrderInfoRVO != null) {
            // 주문매체코드 62(모바일)이 아니거나 실결제금액이 1000원 미만 일 경우 퀵결제 호출 X
            if(!"62".equals(orderSheetRVO.getOrdMdaTpCd()) || orderSheetRVO.getRlTotalOrdAmt().compareTo(new BigDecimal("1000")) < 0 ){
                quickOrderInfoRVO.setQuickOrderPossible(false);
            }

            if(!quickOrderInfoRVO.isQuickOrderPossible()) {
                LOG.info("##getQuickOrderInfo isQuickOrderPossible : {}", quickOrderInfoRVO.isQuickOrderPossible());
                tmpSvo.setQuickOrderInfo(quickOrderInfoRVO);
                return tmpSvo;
            }
        }
        else {
            quickOrderInfoRVO = new QuickOrderInfoRVO();
        }

        // 쿠폰 선 적용
        orderSheetService.setAutoCouponAmt(orderSheetRVO, orderSheetSVO.getTmpOrdSeq());

        // 쿠폰 선 적용후에 쿠폰 할인금액 계산하여 최종 결제금액 노출
        BigDecimal rlTotalOrdAmt = orderSheetRVO.getRlTotalOrdAmt().subtract(orderSheetRVO.getTotalPromoCouponAmt());

        List<TempOrderDeliverySVO> deliveryList = new ArrayList<TempOrderDeliverySVO>();
        List<TempOrderDeliveryPrdSVO> productList = new ArrayList<TempOrderDeliveryPrdSVO>();
        List<TempOrderDeliveryGiftPrdSVO> giftProductList = null;
        TempOrderDeliverySVO dsvo = new TempOrderDeliverySVO();
        PgMidInfoSVO pgsvo = new PgMidInfoSVO();
        CustomerDeliveryAddressDetailRVO adrs = orderSheetRVO.getAddress();
        if(adrs == null) {
            adrs = new CustomerDeliveryAddressDetailRVO();
        }

        //(요건추가) 퀵주문서 - APP은 그냥 노출, MC는 마스킹처리 한 후 노출.
        // NKSHOPB2C-22340 APP, MC 모두 마스킹 없이 노출
//        if(!device.equals(CodeConstants.APP)) {
//            for( CustomerDeliveryAddressDetailRVO cdadRVO :  quickOrderInfoRVO.getAddrList()) {
//                cdadRVO.setCngNm(staticUrlManager.maskingCstNm(cdadRVO.getCngNm()));
//                cdadRVO.setCngMblTelno(staticUrlManager.maskingCPNum(cdadRVO.getCngMblIfyTelno() + cdadRVO.getCngMblTelofTelNo() + cdadRVO.getCngMblEchTelNo()));
//                cdadRVO.setDlvBscAddr(staticUrlManager.maskingBscAddr(cdadRVO.getRnmBscAddr()));
//                cdadRVO.setDlvDtlAddr(staticUrlManager.maskingStr(cdadRVO.getRnmDtlAddr()));
//            }
//            adrs.setCngMblTelno(staticUrlManager.maskingCPNum(adrs.getCngMblIfyTelno()  + adrs.getCngMblTelofTelNo() + adrs.getCngMblEchTelNo()));
//        }

        dsvo.setCstDlvAddrId(adrs.getCstDlvAddrId());
        dsvo.setRnmBscAddr(adrs.getDlvBscAddr());
        dsvo.setRnmDtlAddr(adrs.getRnmDtlAddr());
        dsvo.setSafetyHdlvAddrYn(CodeConstants.YN_N);
        dsvo.setBscAddrYn(adrs.getBscAddrYn());
        dsvo.setDlvpSavYn(CodeConstants.YN_N);
        dsvo.setDeliveryFee(orderSheetRVO.getTotalDeliveryFee().toString());

        // 상품
        for (OrderSheetProductRVO prd : orderSheetRVO.getOrderSameProductList()) {
            giftProductList = new ArrayList<TempOrderDeliveryGiftPrdSVO>();
            for (OrderSheetProductRVO giftPrd : prd.getSubPrdList()) {
                TempOrderDeliveryGiftPrdSVO giftPsvo = new TempOrderDeliveryGiftPrdSVO();
                giftPsvo.setTmpOrdSeq(giftPrd.getTmpOrdSeq());
                giftPsvo.setTmpOrdDtlSeq(giftPrd.getTmpOrdDtlSeq());
                giftPsvo.setPrdId(giftPrd.getPrdId());
                giftPsvo.setUntPrdId(giftPrd.getUntPrdId());
                giftPsvo.setUntSeq(giftPrd.getUntSeq());
                giftPsvo.setOrdQty(giftPrd.getOrdQty());
                giftPsvo.setWhNo(giftPrd.getWhNo());
                giftPsvo.setOrdQtyTpCd(giftPrd.getOrdQtyTpCd());
                giftProductList.add(giftPsvo);
            }
            TempOrderDeliveryPrdSVO psvo = new TempOrderDeliveryPrdSVO();

            psvo.setTmpOrdSeq(prd.getTmpOrdSeq());
            psvo.setTmpOrdDtlSeq(prd.getTmpOrdDtlSeq());
            psvo.setPrdId(prd.getPrdId());
            psvo.setUntPrdId(prd.getUntPrdId());
            psvo.setUntSeq(prd.getUntSeq());
            psvo.setOrdUntAmt(prd.getOrdUntAmt());
            psvo.setOrdQty(prd.getOrdQty());
            psvo.setWhNo(prd.getWhNo());
            psvo.setPrdNm(prd.getPrdNm());
            psvo.setUntDtlNm(prd.getUntDtlNm());
            psvo.setDlvfPlcyClsfNm(prd.getDlvfPlcyClsfNm());
            psvo.setOrdQtyTpCd(prd.getOrdQtyTpCd());
            psvo.setGiftProductList(giftProductList);
            productList.add(psvo);
        }

        dsvo.setProductList(productList);
        deliveryList.add(dsvo);

        int claimDsnRt = 0;
        if (orderSheetRVO.getMinimBillingDiscount().compareTo(BigDecimal.ZERO) > 0) {
            claimDsnRt = orderSheetRVO.getMinimBillingDiscount().intValue();
        }

        //앱카드 조회 추가
        AppCardListRVO appCardListRVO = null;
        if (CodeConstants.YN_Y.equals(orderSheetRVO.getTvhubAppCardPayPssYN())) {
            AppCardListSVO appCardSvo = new AppCardListSVO();
            appCardSvo.setCstId(orderSheetSVO.getCstId());
            appCardSvo.setTmpOrdSeq(orderSheetSVO.getTmpOrdSeq());
            appCardSvo.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_65);
            appCardSvo.setRlTotalOrdAmt(orderSheetRVO.getRlTotalOrdAmt());
            appCardSvo.setServiceChannel(orderSheetSVO.getServiceChannel());
            appCardSvo.setAppKind(orderSheetSVO.getAppKind());
            appCardSvo.setDeviceType(orderSheetSVO.getDeviceType());
            appCardListRVO = appCardPayService.getPayCardList(appCardSvo);

        }

        pgsvo.setClaimDsnRt(claimDsnRt);
        pgsvo.setBillingDsnEventId(orderSheetRVO.getBillingDsnEventId());
        pgsvo.setLngtrIntfYn(CodeConstants.YN_N);
        pgsvo.setIsPayMnsSave(CodeConstants.YN_N);
        pgsvo.setSysTpCd("20");

        tmpSvo.setDeliveryList(deliveryList);
        tmpSvo.setPgMidInfoSVO(pgsvo);
        tmpSvo.setRlTotalOrdAmt(rlTotalOrdAmt);
//        tmpSvo.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_G);
        tmpSvo.setOrderSheetType(orderSheetRVO.getOrderSheetType()); // E쿠폰의 경우도 퀵결제 가능하기 때문에 orderSheetType orderSheetRVO값으로 넣어줌

        tmpSvo.setOrdMdaTpCd(orderSheetRVO.getOrdMdaTpCd());
        tmpSvo.setAcpWayTpCd(orderSheetSVO.getAcpWapTpCd()); // 접수방법구분코드 전화 01, 모바일 03, 인터넷 04, ARS 05, TVAPP 06, 오픈마켓 07, 기타 99
        
        // E쿠폰 주문서인 경우 orderType 기프티쇼 주문으로 변경
        if(CommonConstants.ORDER_SHEET_TYPE_E.equals(orderSheetRVO.getOrderSheetType())){
            tmpSvo.setOrderType(CommonConstants.ORDER_TYPE_GIFTISHOW);    
        }else{
            tmpSvo.setOrderType(CommonConstants.ORDER_TYPE_OD);
        }
        tmpSvo.setOrdId(orderSheetRVO.getOrdId());
        tmpSvo.setTmpOrdSeq(orderSheetSVO.getTmpOrdSeq());
        tmpSvo.setDlgPrdNm(orderSheetRVO.getDlgPrdNm());
        tmpSvo.setNonCstNm(SessionUtil.getCstNm());
        tmpSvo.setNonCstPhoneNo(orderSheetRVO.getCustInfoTelNo());
        tmpSvo.setNonCstEmail(SessionUtil.getCstEmail());

        //getTempOrder에서 조회한 데이터
        tmpSvo.setOrderSheetRVO(orderSheetRVO);

        //기등록된 앱카드 목록 조회 데이터
        quickOrderInfoRVO.setAppCardList(appCardListRVO);

        //삼성페이 결제수단 체크 용도
        boolean iosFlag = false;
        //KSHOPSR-16398 (And) 삼성단말 외 안드로이드 단말에서 삼성페이 노출 관련 수정
        boolean isSpPossible = false;
        String user_agent = request.getHeader("User-Agent");
        if (StringUtil.isNotEmpty(user_agent)) { // iOS
            if(!user_agent.matches(".*Android.*")){
                iosFlag = true;
            } else if (user_agent.matches(".*Samsung.*") || user_agent.matches(".*SM-.*")){
                isSpPossible = true;
            }
        }
        quickOrderInfoRVO.setIosFlag(iosFlag);
        quickOrderInfoRVO.setSpPossible(isSpPossible);
        tmpSvo.setQuickOrderInfo(quickOrderInfoRVO);

        return tmpSvo;
    }

    private QuickOrderInfoRVO getQuickOrderInfoFromOrdApi(Map<String, Object> requstMap) throws RestException {

        Map<String, Object> returnMap = new HashMap<>();
        QuickOrderInfoRVO quickOrderInfoRVO = new QuickOrderInfoRVO();

        try {
            RestResponse<QuickOrderInfoRVO> restResponse = ((ResponseEntity<RestResponse<QuickOrderInfoRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/quickOrder/info", requstMap, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                quickOrderInfoRVO = objectMapper.convertValue(restResponse.getData(), QuickOrderInfoRVO.class);
            } else {
                quickOrderInfoRVO = new QuickOrderInfoRVO();
            }
        } catch (Exception e) {
            LOG.error("## getQuickOrderInfoFromOrdApi 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(),"퀵주문 정보조회가 실패되었습니다.");
        }

        return quickOrderInfoRVO;
    }

    /**
     * 퀵주문 마스킹 해제된 배송지 목록 조회
     *
     * @param
     * @return
     * @exception
     */
    @Override
    public List<CustomerDeliveryAddressDetailRVO> quickPayDlvrAddr(Map<String, Object> map) throws RestException {
        List<CustomerDeliveryAddressDetailRVO> rvo = null;

        try {
            RestResponse<List<CustomerDeliveryAddressDetailRVO>> restResponse = ((ResponseEntity<RestResponse<List<CustomerDeliveryAddressDetailRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/quickOrder/quickPayDlvrAddr", map, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CustomerDeliveryAddressDetailRVO>>(){});

                for( CustomerDeliveryAddressDetailRVO v :  rvo) {
                    v.setCngMblTelno(v.getCngMblIfyTelno() + "-" + v.getCngMblTelofTelNo() + "-" + v.getCngMblEchTelNo());
                }
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return rvo;
    }
}
