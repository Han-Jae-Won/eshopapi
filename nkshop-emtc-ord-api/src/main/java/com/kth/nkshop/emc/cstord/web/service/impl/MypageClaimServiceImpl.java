/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emc.cstord.web.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.cstord.web.service.MypageOrderService;
import com.kth.nkshop.emc.cstord.web.service.MypageService;
import com.kth.nkshop.emc.cstord.web.service.PromotionService;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.*;
import com.kth.nkshop.emtc.domain.cst.mypage.order.*;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetProductRVO;
import com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderSearchRVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.OrderErrorCodeException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.cstord.web.service.MypageClaimService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockParentRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.02.08    yhmoon76        최초작성
 *      </pre>
 * @since 2019.02.08
 */
@Service("CstMypageClaimServiceImpl")
public class MypageClaimServiceImpl implements MypageClaimService {
	
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(OrderSheetServiceImpl.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.OrderPayServiceImpl");

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    /* Api 호출 URL */
    @Value("${api.dsp.url}")
    private String dspApiUrl;

    @Autowired
    private MypageService mypageService;

    @Autowired
    private MypageOrderService mypageOrderService;

    @Autowired
    private PromotionService promotionService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 취소완료, 교환신청, 교환완료, 반품신청, 반품완료 총 건수
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageClaimService#getClaimTotalCount(com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimTotalCountSVO)
     */
    @Override
    public MypageClaimTotalCountRVO getClaimTotalStatusCount(MypageClaimTotalCountSVO mypageClaimTotalCountSVO) throws ViewException {
        MypageClaimTotalCountRVO mypageClaimTotalCountRVO = null;
        try {
            RestResponse<MypageClaimTotalCountRVO> restResponse = ((ResponseEntity<RestResponse<MypageClaimTotalCountRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/claim/getClaimTotalStatusCount", mypageClaimTotalCountSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                mypageClaimTotalCountRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<MypageClaimTotalCountRVO>(){});
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof ViewException) {
                throw (ViewException) e.getCause();
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return mypageClaimTotalCountRVO;
    }

    /**
     * 취소/교환/반품 내역조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageClaimService#getClaimList(com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimListSVO)
     */
    @Override
    public PagingVO<MypageClaimListRVO> getClaimList(MypageClaimListSVO mypageClaimListSVO) throws RestException {
        PagingVO<MypageClaimListRVO> mypageClaimListRVO = new PagingVO<>();
        try {
            RestResponse<PagingVO<MypageClaimListRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<MypageClaimListRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/claim/getClaimList", mypageClaimListSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                mypageClaimListRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<MypageClaimListRVO>>(){});
            }
        } catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}
        return mypageClaimListRVO;
    }

    /**
     * 취소/교환/반품 내역조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageClaimService#getTotalClaimList(com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimListSVO)
     */
    @Override
    public PagingVO<MypageOrderRVO> getTotalClaimList(MypageClaimListSVO mypageClaimListSVO) throws RestException {
        PagingVO<MypageOrderRVO> mypageClaimListRVO = null;
        try {
            RestResponse<PagingVO<MypageOrderRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<MypageOrderRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/claim/getTotalClaimList", mypageClaimListSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                mypageClaimListRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<MypageOrderRVO>>(){});
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return mypageClaimListRVO;
    }
    
    /**
     * 취소/교환/반품 상세조회
     * @param mypageClaimDetailSVO
     * @return
     * @throws RestException
     */
    @Override
    public List<MypageClaimDetailRVO> getClaimDetail(MypageClaimDetailSVO mypageClaimDetailSVO) throws ViewException {
        List<MypageClaimDetailRVO> mypageClaimDetailRVO = new ArrayList<>();
        try {
            RestResponse<List<MypageClaimDetailRVO>> restResponse = ((ResponseEntity<RestResponse<List<MypageClaimDetailRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/claim/getClaimDetail", mypageClaimDetailSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                mypageClaimDetailRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<MypageClaimDetailRVO>>(){});
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof ViewException) {
                throw (ViewException) e.getCause();
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return mypageClaimDetailRVO;
    }
    
    /**
     * 상품의 옵션 목록조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageClaimService#getProductOptionList(com.kth.nkshop.emtc.domain.dsp.product.UnitProductListSVO)
     */
    @Override
    public List<UnitProductWithStockParentRVO> getProductOptionList(UnitProductListSVO svo) throws RestException {
        List<UnitProductWithStockParentRVO> returnMap = new ArrayList<>();

        try {
        	svo.setDpPrdIdYn("N");
        	// KSHOPSR-11663 예약판매 프로세스 개선 - 교환인경우 재고조회시  FN_GET_ORD_PSS_QTY 주문유형코드 파라미터 추가 
        	svo.setStockOrdClsfCd(CodeConstants.ORD_CLSF_40);
            RestResponse<List<UnitProductWithStockParentRVO>> restResponse = ((ResponseEntity<RestResponse<List<UnitProductWithStockParentRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/unitProductListWithStock", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                returnMap = objectMapper.convertValue(restResponse.getData(), ArrayList.class);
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
        return returnMap;
    }
    
    /**
     * 교환신청 임시저장
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageClaimService#tempExchangeOrderSave(com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimExchangeSVO)
     */
    @Override
    public PgMidInfoRVO tempExchangeOrderSave(MypageClaimExchangeSVO svo) throws RestException {
        PgMidInfoRVO result = new PgMidInfoRVO();
        
        try {
            RestResponse<PgMidInfoRVO> restResponse = ((ResponseEntity<RestResponse<PgMidInfoRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/claim/tempExchangeOrderSave", svo, RestResponse.class, restUtil.getHeaderWithUserAgent())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                result = objectMapper.convertValue(restResponse.getData(), PgMidInfoRVO.class);
                LOG.info("tempExchangeOrderSave PgMidInfoRVO result : " + result);
            }
        } catch (ResourceAccessException e) {
            LOG.error("PG 정보 조회 오류 : {}",e);
            orderLog.error("PG 정보 조회 오류 : {}",e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("PG 정보 조회 오류 : {}",e);
            orderLog.error("PG 정보 조회 오류 : {}",e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return result;
    }

    @Override
    public PgMidInfoRVO checkPayChangeAndSearchPg(MypageClaimPayChangeSVO svo) throws RestException {
        PgMidInfoRVO result = new PgMidInfoRVO();

        svo.setCstId(SessionUtil.getCstId());

        //checkPayChange(svo);

        try {
            //2020-01-21 청구 할인 조회 및 적용 처리
            /*RestResponse<List<OrderSheetProductRVO>> ordPrdIdsResult = ((ResponseEntity<RestResponse<List<OrderSheetProductRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/claim/getOrderPayChangePrdIdList", svo, RestResponse.class, restUtil.getHeaderWithUserAgent())).getBody();
            if (HttpStatus.OK.toString().equals(ordPrdIdsResult.getResultCode())) {
                List<OrderSheetProductRVO> ordPrdIds =  objectMapper.convertValue(ordPrdIdsResult.getData(), new TypeReference<List<OrderSheetProductRVO>>(){});

                if(!ordPrdIds.isEmpty() && ordPrdIds.size() > 0) {
                    boolean isCardinstantDiscount = ordPrdIds.size() == 1 ? true : false;
                    for (OrderSheetProductRVO ordVo : ordPrdIds) {
                        setPromotion(ordVo, true, svo.getPgMidInfoSVO().getCrcCtlId(), String.valueOf(svo.getPgMidInfoSVO().getInttMms()), isCardinstantDiscount);//프로모션 세팅
                    }


                    //최소 청구 할인 가져 오기
                    List<CardRVO> minimBillingDiscountList = OrderUtil.minimBillingDiscount(ordPrdIds);

                    if(minimBillingDiscountList != null && minimBillingDiscountList.size() >= 0){
                        for(CardRVO rvo : minimBillingDiscountList) {
                        	//TODO KSHOPSR-2092 카드 결제 UI 개선 - 우리카드 추가 및 카드 결제 안내문구 개선
                            String crcCtlId = "033".equals(StringUtil.defaultString(svo.getPgMidInfoSVO().getCrcCtlId()))?"031":svo.getPgMidInfoSVO().getCrcCtlId();
                            if (StringUtils.defaultString(crcCtlId).equals(rvo.getCrcCtlId()) && svo.getRlTotalOrdAmt().compareTo(rvo.getApStdAmt()) >= 0){
                                svo.getPgMidInfoSVO().setClaimDsnRt(rvo.getOfrAmt().intValue());
                                svo.getPgMidInfoSVO().setBillingDsnEventId(rvo.getIntgEventId());
                            }
                        }
                    }
                }
			}*/
            LOG.info("결제 변경 PG 정보 조회 오류 web S");
            LOG.info("결제 변경 PG 정보 조회 오류 web param {}", svo);
            RestResponse<PgMidInfoRVO> restResponse = ((ResponseEntity<RestResponse<PgMidInfoRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/claim/checkPayChangeAndSearchPg", svo, RestResponse.class, restUtil.getHeaderWithUserAgent())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                result = objectMapper.convertValue(restResponse.getData(), PgMidInfoRVO.class);
            }
        } catch (OrderErrorCodeException e) {
        	LOG.error("결제 변경 PG 정보 조회 오류 : {}",e);
            throw new RestException(e.getErrorCode(), e.getErrorMsg());
        } catch (ResourceAccessException e) {
            LOG.error("결제 변경 PG 정보 조회 오류 : {}",e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("결제 변경  PG 정보 조회 오류 : {}",e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return result;
    }


    /**
     * 주문상품의 프로모션 정보 설정
     *
     * @param ordVo
     * @return
     * @throws Exception
     * @throws RestException
     */
    private void setPromotion(OrderSheetProductRVO ordVo, Boolean isLogin, String crcCtlId, String lmsmDsnYn, boolean isCardinstantDiscount) throws RestException {

        HttpServletRequest request = CommonUtil.getHttpServletRequest();

        String mdaTp  =DeviceUtil.getDevice(request);
        String slMdaTpCd = "";
        String ordMdaTpCd = "";

        if((CodeConstants.EC).equals(mdaTp)){
            ordMdaTpCd = CodeConstants.ORD_MDA_CD_WEB;
            slMdaTpCd = CodeConstants.SL_MDA_TP_CD_61;
        }else{
            ordMdaTpCd = CodeConstants.ORD_MDA_CD_MOB;
            slMdaTpCd = CodeConstants.SL_MDA_TP_CD_65;
        }


        PromotionTargetSVO promotionTargetSVO = new PromotionTargetSVO();
        promotionTargetSVO.setPrdId(ordVo.getPrdId());
        promotionTargetSVO.setSlMdaTpCd(slMdaTpCd);
        promotionTargetSVO.setOrdMdaTpCd(ordMdaTpCd);
        promotionTargetSVO.setLmsmDsnYn(StringUtils.defaultString(lmsmDsnYn,"Y"));
        promotionTargetSVO.setOrdQty(ordVo.getOrdQty());
        promotionTargetSVO.setAllCoId(ordVo.getAllCoId());
        if(isLogin){
            promotionTargetSVO.setCstId(ordVo.getCstId());
            promotionTargetSVO.setCstGdTpCd(ordVo.getCstGdTpCd());
        }
        
        promotionTargetSVO.setServiceChannel(ordVo.getServiceChannel());
        promotionTargetSVO.setAppKind(DeviceUtil.getAppKind(request));
        promotionTargetSVO.setDeviceType(DeviceUtil.getDeviceDetail(request));
        
        PromotionResponse promoRtnVo = promotionService.getPromotion(promotionTargetSVO);
        OrderUtil.setPromotion(ordVo,promoRtnVo, isLogin,crcCtlId, isCardinstantDiscount);
    }

    private void checkPayChange(MypageClaimPayChangeSVO mypageClaimPayChangeSVO)throws RestException{

        if(PgConstants.PAY_MNS_CTL_ID_POINTMONEY.equals(mypageClaimPayChangeSVO.getPgMidInfoSVO().getPayMnsCtlId())){

            SavePointSummarySVO savePointSummarySVO = new SavePointSummarySVO();
            savePointSummarySVO.setCustId(SessionUtil.getCstId());
            SavePointSummaryRVO savePointSummaryRVO= mypageService.getSummarySavePoint(savePointSummarySVO);

            BigDecimal usePssPnAmt = new BigDecimal(savePointSummaryRVO.getUsePssPnAmt());

            if(mypageClaimPayChangeSVO.getRlTotalOrdAmt().compareTo(usePssPnAmt) > 0){
                throw new RestException(HttpStatus.BAD_REQUEST.toString(), "적립금이 부족합니다.");
            }

        }

        try {
            MypageOrderDetailSVO mypageOrderDetailSVO = new MypageOrderDetailSVO();
            mypageOrderDetailSVO.setCstId(SessionUtil.getCstId());
            mypageOrderDetailSVO.setOrdId(mypageClaimPayChangeSVO.getOrdId());
            mypageOrderDetailSVO.setOrderPayCtlType("payChange");

            MypageOrderRVO mypageOrderRVO = mypageOrderService.getOrderDetail(mypageOrderDetailSVO);

            if(mypageOrderRVO.getPayList() == null){
                throw new RestException(HttpStatus.BAD_REQUEST,"이전 결제 수단이 존재 하지 않습니다.");
            }

            if(mypageOrderRVO.getPayList().size() > 2){
                throw new RestException(HttpStatus.BAD_REQUEST,"이전 결제이 다중 결제인 경우 결제 수단 변경할수 없습니다.");
            }

            MypageOrderPayRVO payRVO = new MypageOrderPayRVO();
            
            for(MypageOrderPayRVO payInfo : mypageOrderRVO.getPayList()) {
            	if (!"05".equals(payInfo.getPayMnsCtlId())) {
            		payRVO = payInfo;
            	}
            }

            if(CodeConstants.YN_Y.equals(payRVO.getCnlYn())){
                throw new RestException(HttpStatus.BAD_REQUEST,"취소된 결제 입니다.");
            }

            if(PgConstants.PAY_MNS_CTL_ID_CARD.equals(payRVO.getPayMnsCtlId())){//이전 결제가 카드일경우
                if(!PgConstants.PAY_MNS_CTL_ID_CARD.equals(mypageClaimPayChangeSVO.getPgMidInfoSVO().getPayMnsCtlId())){//카드 일 경우 카드로만 결제수단 변경이 가능하다.
                    throw new RestException(HttpStatus.BAD_REQUEST,"변결할수 없는 결제 수단입니다.");
                }

                if(!CodeConstants.PAY_STS_CD_20.equals(payRVO.getPayStsCd())){
                    throw new RestException(HttpStatus.BAD_REQUEST,"변결할수 없는 결제 상태 입니다.");
                }
            }
            if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payRVO.getPayMnsCtlId())){//이전 결제가 무통장일 경우
                if(!(PgConstants.PAY_MNS_CTL_ID_CARD.equals(mypageClaimPayChangeSVO.getPgMidInfoSVO().getPayMnsCtlId())
                        || PgConstants.PAY_MNS_CTL_ID_POINTMONEY.equals(mypageClaimPayChangeSVO.getPgMidInfoSVO().getPayMnsCtlId())
                        || PgConstants.PAY_MNS_CTL_ID_VBANK.equals(mypageClaimPayChangeSVO.getPgMidInfoSVO().getPayMnsCtlId())
                )){
                    throw new RestException(HttpStatus.BAD_REQUEST,"변결할수 없는 결제 수단입니다.");
                }

                if(!CodeConstants.PAY_STS_CD_10.equals(payRVO.getPayStsCd())){
                    throw new RestException(HttpStatus.BAD_REQUEST,"변결할수 없는 결제 상태 입니다.");
                }
            }

            if(mypageClaimPayChangeSVO.getPgMidInfoSVO() == null){
                throw new RestException(HttpStatus.BAD_REQUEST,"결제 정보가 존재하지 않습니다.");
            }

            //yongho 프로모션 체크


            // 카드 즉시할인 프로모션 체크

            //가격 중복 할인 Map
            Map<String,MypageOrderDsnRVO> dsnRVOMap = new HashMap<>();
            List<MypageOrderDsnRVO> mypageOrderDsnRVOList= mypageOrderRVO.getDsnList();
            for(MypageOrderDsnRVO mypageOrderDsnRVO : mypageOrderDsnRVOList){
                if("70".equals(mypageOrderDsnRVO.getOfrClsClsfCd())){//일시불 프로모션 체크
                    if(PgConstants.PAY_MNS_CTL_ID_CARD.equals(mypageClaimPayChangeSVO.getPgMidInfoSVO().getPayMnsCtlId())
                            && mypageClaimPayChangeSVO.getPgMidInfoSVO().getInttMms() > 0
                    ){
                        LOG.info("일시불 할인 정보 상이 custId : {} , mypageClaimPayChangeSVO ",mypageClaimPayChangeSVO.getCstId(),mypageClaimPayChangeSVO.toString());
                        throw new RestException(HttpStatus.BAD_REQUEST,"프로모션 정보가 다릅니다. 당사 고객센터(1899-2211)로 변경 요청 바랍니다.");
                    }
                }

                if("40".equals(mypageOrderDsnRVO.getOfrClsClsfCd()) && "20".equals(mypageOrderDsnRVO.getAllCardEventTpCd())){
                    dsnRVOMap.put(mypageOrderDsnRVO.getIntgEventId(),mypageOrderDsnRVO);
                }
                LOG.info(mypageOrderDsnRVO.toString());
            }

            //카드 즉시할인 체크
            //할부 여부
            if(dsnRVOMap.size() > 0){
                for(MypageOrderProductRVO mypageOrderProductRVO :mypageOrderRVO.getProductList()) {
                    PromotionTargetSVO promotionTargetSVO = new PromotionTargetSVO();
                    promotionTargetSVO.setPrdId(mypageOrderProductRVO.getPrdId());
                    promotionTargetSVO.setSlMdaTpCd(mypageClaimPayChangeSVO.getMdaTpCd());

                    PromotionResponse promoRtnVo = promotionService.getPromotion(promotionTargetSVO);
                    for(CardRVO card : promoRtnVo.getCardDiscountList()){
                        if("20".equals(card.getAllCardEventTpCd())){
                            MypageOrderDsnRVO  rvo = dsnRVOMap.get(card.getIntgEventId());
                            if(rvo == null){
                                LOG.info("카드 즉시할인 상이 custId : {} , mypageClaimPayChangeSVO ",mypageClaimPayChangeSVO.getCstId(),mypageClaimPayChangeSVO.toString());
                                throw new RestException(HttpStatus.BAD_REQUEST,"프로모션 정보가 다릅니다. 당사 고객센터(1899-2211)로 변경 요청 바랍니다.");
                            }else{
                                dsnRVOMap.remove(card.getIntgEventId());
                            }
                        }
                    }
                }
                if(dsnRVOMap.size() > 0){
                    LOG.info("카드 즉시할인 상이 custId : {} , mypageClaimPayChangeSVO ",mypageClaimPayChangeSVO.getCstId(),mypageClaimPayChangeSVO.toString());
                    throw new RestException(HttpStatus.BAD_REQUEST,"프로모션 정보가 다릅니다. 당사 고객센터(1899-2211)로 변경 요청 바랍니다.");
                }
            }

//            LOG.info(mypageClaimPayChangeSVO.getPrdIdList().toString());
        }catch (ViewException e){
            throw new RestException(e.getErrorCode(),e.getErrorMsg());
        }
    }
    
    /**
     * 상품 배송비 조회(제주, 도서산간 포함)
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public String getProductDeliveryAmt(MypageClaimDeliveryAmtSVO svo) throws RestException {
        String deliveryAmt = "";
        
        try {
            RestResponse<String> restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/claim/getProductDeliveryAmt", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                deliveryAmt = objectMapper.convertValue(restResponse.getData(), new TypeReference<String>(){});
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
        return deliveryAmt;
    }
    
    /**
     * 결제정보 조회
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public MypageOrderPayRVO getOrderPayInfo(MypageOrderPaySVO svo) throws ViewException {
    	MypageOrderPayRVO mypageOrderPayRVO = null;
        
        try {
            RestResponse<MypageOrderPayRVO> restResponse = ((ResponseEntity<RestResponse<MypageOrderPayRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/claim/getOrderPayInfo", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	mypageOrderPayRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<MypageOrderPayRVO>(){});
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof ViewException) {
                throw (ViewException) e.getCause();
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return mypageOrderPayRVO;
    }

    @Override
    public MypageOrderRVO selectTmpOrdSeq(String ordId) throws RestException {
        MypageOrderRVO mypageOrderRVO = null;
        Map<String, String> params = new HashMap<>();
        params.put("ordId", ordId);
        try {
            RestResponse<MypageOrderRVO> restResponse = ((ResponseEntity<RestResponse<MypageOrderRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/claim/selectTmpOrdSeq", params, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                mypageOrderRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<MypageOrderRVO>(){});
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
        return mypageOrderRVO;
    }

    @Override
    public MypageOrderRVO selectWpayLinkCnn(String tmpOrdId) throws RestException {
        MypageOrderRVO mypageOrderRVO = null;
        Map<String, String> params = new HashMap<>();
        params.put("tmpOrdId", tmpOrdId);
        try {
            RestResponse<MypageOrderRVO> restResponse = ((ResponseEntity<RestResponse<MypageOrderRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/claim/selectWpayLinkCnn", params, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                mypageOrderRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<MypageOrderRVO>(){});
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
        return mypageOrderRVO;
    }

    /**
     * 교환 취소
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public MypageClaimExchangeCancelResultRVO saveOrderExchCan(MypageClaimExchangeCancelSVO svo) throws RestException {
        MypageClaimExchangeCancelResultRVO mypageClaimExchangeCancelResultRVO = null;

        try {
            RestResponse<MypageClaimExchangeCancelResultRVO> restResponse = ((ResponseEntity<RestResponse<MypageClaimExchangeCancelResultRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/claim/saveOrderExchCan", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                mypageClaimExchangeCancelResultRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<MypageClaimExchangeCancelResultRVO>(){});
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
        return mypageClaimExchangeCancelResultRVO;
    }
}
