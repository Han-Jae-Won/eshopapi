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

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.BasketService;
import com.kth.nkshop.emc.cstord.web.service.DeliveryFeeService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.CategoryWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockParentRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketProductSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionListResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionTargetSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketAddSVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketConditionSetRVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketCountRVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketCountSVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketKeepStoreSVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketModifySVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketQuantityModifySVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketRVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketRemoveSVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeProductSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSVO;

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
@Service("OrdBasketServiceImpl")
public class BasketServiceImpl implements BasketService {

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(BasketServiceImpl.class);

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    /* Api 호출 URL */
    @Value("${api.dsp.url}")
    private String dspApiUrl;


    @Value("${img.root.path[0]}") // TODO: [0] 이거 빼야 하는데 에러나서 일단 넣어둠. 안책임한테 확인할 것
    private String tobeImageHost;

    @Value("${img.root.asis.domain}")
    private String asisImageHost;


    @Autowired
    private PromotionServiceImpl promotionService;


    @Autowired
    private DeliveryFeeService deliveryFeeService;

    private static final ObjectMapper objectMapper = new ObjectMapper()
            .setSerializationInclusion(JsonInclude.Include.NON_NULL).configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Override
    public BasketConditionSetRVO findBasketList(BasketSVO basketSVO, boolean isLogin, StaticUrlManager staticUrlManager) throws RestException {
        BasketConditionSetRVO basketConditionSetRVO = null;

        try {
            RestResponse<BasketConditionSetRVO> restResponse = ((ResponseEntity<RestResponse<BasketConditionSetRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/basket/basketList", basketSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                basketConditionSetRVO = objectMapper.convertValue(restResponse.getData(), BasketConditionSetRVO.class);

                if (basketConditionSetRVO != null && basketConditionSetRVO.getSellingList() != null && basketConditionSetRVO.getSellingList().size() > 0) {
                    LOG.info("findBasketList custId : {},  cstIfyVal : {},  : sellingCnt : {}", basketSVO.getCstId(), basketSVO.getCstIfyVal(), basketConditionSetRVO.getSellingList().size());

                    OrderUtil.decideImageHost(basketConditionSetRVO.getSellingList(), staticUrlManager);
                    
                    if (basketSVO.getMaxCnt() == 0) {//장바구니가 아닐 경우만 maxCnt 가 온다.

                        BigDecimal totalTmpUntOrdAmt = new BigDecimal(0);
                        BigDecimal totalDscAmt = new BigDecimal(0);

                        int totalUntCount = 0;
                        for (BasketRVO basketRVO : basketConditionSetRVO.getSellingList()) {
                            // 상품명 특수문자 치환처리 추가 2022-04-21 by Andrew Kim
                            basketRVO.setPrdNm(StringUtil.unEscapeString(basketRVO.getPrdNm()));

                            //KSHOPSR-4296 모바일 상품명에 [ " ] 문자값이 있을 경우 스크립트 오류
                            //basketRVO.setPrdNm(StringUtil.escapeString2(basketRVO.getPrdNm()));
                            BigDecimal pkTotalTmpUntOrdAmt = new BigDecimal(0);
                            BigDecimal pkTotalDscAmt = new BigDecimal(0);
                            if ("Y".equals(basketRVO.getPkprdYn())) {// 팩 가격 계산
                                //todo 팩 타입에 따라서 프로모션 적용 변경

                                for (BasketRVO subBasketRVO : basketRVO.getSubBasketList()) {
                                    subBasketRVO.setSlMdaTpCd(basketSVO.getSlMdaTpCd());
                                    subBasketRVO.setOrdMdaTpCd(basketSVO.getOrdMdaTpCd());
                                    setPromotion(subBasketRVO, isLogin);
                                    pkTotalTmpUntOrdAmt = pkTotalTmpUntOrdAmt.add(subBasketRVO.getOrdAmt());
                                    pkTotalDscAmt = pkTotalDscAmt.add(subBasketRVO.getDsnAmt());
                                }
                                basketRVO.setOrdAmt(pkTotalTmpUntOrdAmt);
                                basketRVO.setDsnAmt(pkTotalDscAmt);

                                totalTmpUntOrdAmt = totalTmpUntOrdAmt.add(pkTotalTmpUntOrdAmt);
                                totalDscAmt = totalDscAmt.add(pkTotalDscAmt);
                            } else {
                                basketRVO.setSlMdaTpCd(basketSVO.getSlMdaTpCd());
                                basketRVO.setOrdMdaTpCd(basketSVO.getOrdMdaTpCd());
                                setPromotion(basketRVO, isLogin);
                                totalTmpUntOrdAmt = totalTmpUntOrdAmt.add(basketRVO.getOrdAmt());
                                totalDscAmt = totalDscAmt.add(basketRVO.getDsnAmt());
                                totalUntCount += basketRVO.getBaskQty();
                            }
                        }

                        basketConditionSetRVO.setTotalTmpUntOrdAmt(totalTmpUntOrdAmt);
                        basketConditionSetRVO.setTotalDscAmt(totalDscAmt);

                        basketConditionSetRVO.setTotalUntCount(totalUntCount);
                    }

                    /**
                     * immediateDscList를 실제로 사용하는 부분이 없음.
                     * 소스 히스토리 분석 결과 ui/ux이전(2020.09월 이전) ec -> basket.html에서 사용하였으나 그 이후 삭제된것으로 확인 됨.
                     * ui가 변경 되면서 html에서 삭제는 하였으나 데이터 처리부분인 이부분에는 삭제를 하지 않은 것으로 추측
                     * 되돌릴시 OrderUtil -> setPromotionForBasket의 promoDscList, promoCardList도 원복 해야함
                     * 
                    List<ImmediateDscRVO> immediateDscList = null;
                    ImmediateDscRVO immediateDscRVO = null;
                    for(BasketRVO basketRVO : basketConditionSetRVO.getSellingList()){
                        immediateDscList = new ArrayList<>();
                        if(basketRVO.getPromoDscList() != null && basketRVO.getPromoDscList().size() > 0){
                            for(OrderPromoRVO orderPromoRVO : basketRVO.getPromoDscList()){
                                immediateDscRVO = new ImmediateDscRVO();
                                immediateDscRVO.setIntgEventNm(orderPromoRVO.getIntgEventNm());
                                immediateDscRVO.setOfrAmt(orderPromoRVO.getOfrAmt());
                                immediateDscRVO.setFeeRtAmntTpCd(orderPromoRVO.getFeeRtAmntTpCd());

                                immediateDscList.add(immediateDscRVO);
                            }

                        }
                        if(basketRVO.getPromoCardList() != null && basketRVO.getPromoCardList().size() > 0){
                            for(OrderCardRVO orderCardRVO : basketRVO.getPromoCardList()){
                                immediateDscRVO = new ImmediateDscRVO();
                                immediateDscRVO.setIntgEventNm(orderCardRVO.getIntgEventNm());
                                immediateDscRVO.setOfrAmt(orderCardRVO.getOfrAmt());
                                immediateDscRVO.setFeeRtAmntTpCd(orderCardRVO.getFeeRtAmntTpCd());

                                immediateDscList.add(immediateDscRVO);
                            }
                        }

                        immediateDscList.sort(new Comparator<ImmediateDscRVO>() {
                            @Override
                            public int compare(ImmediateDscRVO o1, ImmediateDscRVO o2) {
                                int res = o1.getFeeRtAmntTpCd().compareTo(o2.getFeeRtAmntTpCd());
                                if (res == 0) {
                                    return o2.getOfrAmt().compareTo(o1.getOfrAmt());
                                } else {
                                    return res;
                                }
                            }
                        });
                        basketRVO.setImmediateDscList(immediateDscList);
                    }
                    */

                    //배송비 조회 및 판매 가능 제품 정렬
                    getDeliveryFeeSellingList(basketConditionSetRVO, basketSVO);
                }

                if (basketConditionSetRVO != null && basketConditionSetRVO.getStopSellingList() != null && basketConditionSetRVO.getStopSellingList().size() > 0) {
                    OrderUtil.decideImageHost(basketConditionSetRVO.getStopSellingList(), staticUrlManager);
                    
                    if (basketSVO.getMaxCnt() == 0) {//장바구니가 아닐 경우만 maxCnt 가 온다.
                        for (BasketRVO basketRVO : basketConditionSetRVO.getStopSellingList()) {
                            basketRVO.setSlMdaTpCd(basketSVO.getSlMdaTpCd());
                            basketRVO.setOrdMdaTpCd(basketSVO.getOrdMdaTpCd());
                            setPromotion(basketRVO, isLogin);
                        }
                    }

                    /**
                     * 
                    List<ImmediateDscRVO> immediateDscList = null;
                    ImmediateDscRVO immediateDscRVO = null;
                    for(BasketRVO basketRVO : basketConditionSetRVO.getStopSellingList()){
                        immediateDscList = new ArrayList<>();
                        if(basketRVO.getPromoDscList() != null && basketRVO.getPromoDscList().size() > 0){
                            for(OrderPromoRVO orderPromoRVO : basketRVO.getPromoDscList()){
                                immediateDscRVO = new ImmediateDscRVO();
                                immediateDscRVO.setIntgEventNm(orderPromoRVO.getIntgEventNm());
                                immediateDscRVO.setOfrAmt(orderPromoRVO.getOfrAmt());
                                immediateDscRVO.setFeeRtAmntTpCd(orderPromoRVO.getFeeRtAmntTpCd());

                                immediateDscList.add(immediateDscRVO);
                            }

                        }
                        if(basketRVO.getPromoCardList() != null && basketRVO.getPromoCardList().size() > 0){
                            for(OrderCardRVO orderCardRVO : basketRVO.getPromoCardList()){
                                immediateDscRVO = new ImmediateDscRVO();
                                immediateDscRVO.setIntgEventNm(orderCardRVO.getIntgEventNm());
                                immediateDscRVO.setOfrAmt(orderCardRVO.getOfrAmt());
                                immediateDscRVO.setFeeRtAmntTpCd(orderCardRVO.getFeeRtAmntTpCd());

                                immediateDscList.add(immediateDscRVO);
                            }
                        }

                        immediateDscList.sort(new Comparator<ImmediateDscRVO>() {
                            @Override
                            public int compare(ImmediateDscRVO o1, ImmediateDscRVO o2) {
                                int res = o1.getFeeRtAmntTpCd().compareTo(o2.getFeeRtAmntTpCd());
                                if (res == 0) {
                                    return o2.getOfrAmt().compareTo(o1.getOfrAmt());
                                } else {
                                    return res;
                                }
                            }
                        });
                        basketRVO.setImmediateDscList(immediateDscList);
                    }
                     */
                    
                    getDeliveryFeeStopSellingList(basketConditionSetRVO, basketSVO);
                }

                if (basketConditionSetRVO != null && basketConditionSetRVO.getEndOfSaleList() != null && basketConditionSetRVO.getEndOfSaleList().size() > 0) {
                    OrderUtil.decideImageHost(basketConditionSetRVO.getEndOfSaleList(), staticUrlManager);
                    
                    if (basketSVO.getMaxCnt() == 0) {//장바구니가 아닐 경우만 maxCnt 가 온다.
                        for (BasketRVO basketRVO : basketConditionSetRVO.getEndOfSaleList()) {
                            basketRVO.setSlMdaTpCd(basketSVO.getSlMdaTpCd());
                            basketRVO.setOrdMdaTpCd(basketSVO.getOrdMdaTpCd());
                            setPromotion(basketRVO, isLogin);
                        }
                    }

                    /**
                     * 
                    List<ImmediateDscRVO> immediateDscList = null;
                    ImmediateDscRVO immediateDscRVO = null;
                    for(BasketRVO basketRVO : basketConditionSetRVO.getEndOfSaleList()){
                        immediateDscList = new ArrayList<>();
                        if(basketRVO.getPromoDscList() != null && basketRVO.getPromoDscList().size() > 0){
                            for(OrderPromoRVO orderPromoRVO : basketRVO.getPromoDscList()){
                                immediateDscRVO = new ImmediateDscRVO();
                                immediateDscRVO.setIntgEventNm(orderPromoRVO.getIntgEventNm());
                                immediateDscRVO.setOfrAmt(orderPromoRVO.getOfrAmt());
                                immediateDscRVO.setFeeRtAmntTpCd(orderPromoRVO.getFeeRtAmntTpCd());

                                immediateDscList.add(immediateDscRVO);
                            }

                        }
                        if(basketRVO.getPromoCardList() != null && basketRVO.getPromoCardList().size() > 0){
                            for(OrderCardRVO orderCardRVO : basketRVO.getPromoCardList()){
                                immediateDscRVO = new ImmediateDscRVO();
                                immediateDscRVO.setIntgEventNm(orderCardRVO.getIntgEventNm());
                                immediateDscRVO.setOfrAmt(orderCardRVO.getOfrAmt());
                                immediateDscRVO.setFeeRtAmntTpCd(orderCardRVO.getFeeRtAmntTpCd());

                                immediateDscList.add(immediateDscRVO);
                            }
                        }

                        immediateDscList.sort(new Comparator<ImmediateDscRVO>() {
                            @Override
                            public int compare(ImmediateDscRVO o1, ImmediateDscRVO o2) {
                                int res = o1.getFeeRtAmntTpCd().compareTo(o2.getFeeRtAmntTpCd());
                                if (res == 0) {
                                    return o2.getOfrAmt().compareTo(o1.getOfrAmt());
                                } else {
                                    return res;
                                }
                            }
                        });
                        basketRVO.setImmediateDscList(immediateDscList);
                    }
                    */
                    getDeliveryFeeEndOfSaleList(basketConditionSetRVO, basketSVO);
                }
            }
        } catch (ResourceAccessException e) {
            LOG.error("findBasketList ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("findBasketList Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }


        return basketConditionSetRVO;
    }
    
    @Override
    public BasketConditionSetRVO findSimpleBasketList(BasketSVO basketSVO, boolean isLogin, StaticUrlManager staticUrlManager) throws RestException {
        BasketConditionSetRVO basketConditionSetRVO = null;
        LOG.info("findSimpleBasketList parameter : {}", basketSVO);
        try {
            RestResponse<BasketConditionSetRVO> restResponse = ((ResponseEntity<RestResponse<BasketConditionSetRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/basket/basketList", basketSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                basketConditionSetRVO = objectMapper.convertValue(restResponse.getData(), BasketConditionSetRVO.class);
                //LOG.info("findSimpleBasketList validation : basketConditionSetRVO {}", basketConditionSetRVO);
                // Simple Promotion 
                if (basketConditionSetRVO.getSellingList().size() > 0 || basketConditionSetRVO.getStopSellingList().size() > 0 || basketConditionSetRVO.getEndOfSaleList().size() > 0) {
                	setSimplePromotion(basketConditionSetRVO, basketSVO, isLogin);
                }
                //LOG.info("########### size : {}",basketConditionSetRVO.getSellingList().size());
                if (basketConditionSetRVO.getSellingList().size() > 0) {
                    //LOG.info("findBasketList custId : {},  cstIfyVal : {},  : sellingCnt : {}", basketSVO.getCstId(), basketSVO.getCstIfyVal(), basketConditionSetRVO.getSellingList().size());

                    OrderUtil.decideImageHost(basketConditionSetRVO.getSellingList(), staticUrlManager);
                    //장바구니가 아닐 경우만 maxCnt 가 온다.
                    if (basketSVO.getMaxCnt() == 0) {

                        BigDecimal totalTmpUntOrdAmt = new BigDecimal(0);
                        BigDecimal totalDscAmt = new BigDecimal(0);
                        int totalUntCount = 0;
                        for (BasketRVO basketRVO : basketConditionSetRVO.getSellingList()) {
                            // 상품명 특수문자 치환처리 추가 2022-04-21 by Andrew Kim
                            basketRVO.setPrdNm(StringUtil.unEscapeString(basketRVO.getPrdNm()));

                            //KSHOPSR-4296 모바일 상품명에 [ " ] 문자값이 있을 경우 스크립트 오류
                            //basketRVO.setPrdNm(StringUtil.escapeString2(basketRVO.getPrdNm()));
                            BigDecimal pkTotalTmpUntOrdAmt = new BigDecimal(0);
                            BigDecimal pkTotalDscAmt = new BigDecimal(0);
                            if ("Y".equals(basketRVO.getPkprdYn())) {// 팩 가격 계산
                                //todo 팩 타입에 따라서 프로모션 적용 변경
                                for (BasketRVO subBasketRVO : basketRVO.getSubBasketList()) {
                                    subBasketRVO.setSlMdaTpCd(basketSVO.getSlMdaTpCd());
                                    subBasketRVO.setOrdMdaTpCd(basketSVO.getOrdMdaTpCd());
                                    //setPromotion(subBasketRVO, isLogin);
                                    //if (subBasketRVO.getStockQty() <= 0) {
                                    //	continue;
                                    //}
                                    pkTotalTmpUntOrdAmt = pkTotalTmpUntOrdAmt.add(subBasketRVO.getOrdAmt() == null? subBasketRVO.getSlPc().multiply(BigDecimal.valueOf(subBasketRVO.getBaskQty())) : subBasketRVO.getOrdAmt());
                                    pkTotalDscAmt = pkTotalDscAmt.add(subBasketRVO.getDsnAmt() == null? BigDecimal.valueOf(0) : subBasketRVO.getDsnAmt());
                                }
                                basketRVO.setOrdAmt(pkTotalTmpUntOrdAmt);
                                basketRVO.setDsnAmt(pkTotalDscAmt);

                                totalTmpUntOrdAmt = totalTmpUntOrdAmt.add(pkTotalTmpUntOrdAmt);
                                totalDscAmt = totalDscAmt.add(pkTotalDscAmt);
                            } 
                            else {
                                basketRVO.setSlMdaTpCd(basketSVO.getSlMdaTpCd());
                                basketRVO.setOrdMdaTpCd(basketSVO.getOrdMdaTpCd());
                                //setPromotion(basketRVO, isLogin);
                                //LOG.info("prdid {}, totalTmpUntOrdAmt : {}, basketRVO.getOrdAmt() : {} ",basketRVO.getPrdId(), basketRVO.getOrdAmt());
                                
                                if (basketRVO.getOrdAmt() == null) { 
                                	LOG.info("basketRVO.getOrdAmt() is null !! prdid {}, basketRVO : {} ", basketRVO.getPrdId(), basketRVO);
                                }
                                // 품절인것은 전체합계서 제외
                                //if (basketRVO.getStockQty() <= 0) {
                                //	continue;
                                //}
                                // 안전장치
                                totalTmpUntOrdAmt = totalTmpUntOrdAmt.add(basketRVO.getOrdAmt() == null? basketRVO.getSlPc().multiply(BigDecimal.valueOf(basketRVO.getBaskQty())) : basketRVO.getOrdAmt());
                                totalDscAmt = totalDscAmt.add(basketRVO.getDsnAmt() == null? BigDecimal.valueOf(0) : basketRVO.getDsnAmt());
                                totalUntCount += basketRVO.getBaskQty();
                            }
                        }

                        basketConditionSetRVO.setTotalTmpUntOrdAmt(totalTmpUntOrdAmt);
                        basketConditionSetRVO.setTotalDscAmt(totalDscAmt);
                        basketConditionSetRVO.setTotalUntCount(totalUntCount);
                    }
                    //배송비 조회 및 판매 가능 제품 정렬
                    getDeliveryFeeSellingList(basketConditionSetRVO, basketSVO);
                }

                if (basketConditionSetRVO.getStopSellingList().size() > 0) {
                    OrderUtil.decideImageHost(basketConditionSetRVO.getStopSellingList(), staticUrlManager);                    
                    if (basketSVO.getMaxCnt() == 0) {//장바구니가 아닐 경우만 maxCnt 가 온다.
                        for (BasketRVO basketRVO : basketConditionSetRVO.getStopSellingList()) {
                            basketRVO.setSlMdaTpCd(basketSVO.getSlMdaTpCd());
                            basketRVO.setOrdMdaTpCd(basketSVO.getOrdMdaTpCd());
                            //setPromotion(basketRVO, isLogin);
                        }
                    }                    
                    getDeliveryFeeStopSellingList(basketConditionSetRVO, basketSVO);
                }

                if (basketConditionSetRVO.getEndOfSaleList().size() > 0) {
                    OrderUtil.decideImageHost(basketConditionSetRVO.getEndOfSaleList(), staticUrlManager);                    
                    if (basketSVO.getMaxCnt() == 0) {//장바구니가 아닐 경우만 maxCnt 가 온다.
                        for (BasketRVO basketRVO : basketConditionSetRVO.getEndOfSaleList()) {
                            basketRVO.setSlMdaTpCd(basketSVO.getSlMdaTpCd());
                            basketRVO.setOrdMdaTpCd(basketSVO.getOrdMdaTpCd());
                            //setPromotion(basketRVO, isLogin);
                        }
                    }
                    getDeliveryFeeEndOfSaleList(basketConditionSetRVO, basketSVO);
                }
            }
        } catch (ResourceAccessException e) {
            LOG.error("findBasketList ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("findBasketList Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }


        return basketConditionSetRVO;
    }

    /**
     * 배송비 계산및 상품 정렬 처리
     * @param basketConditionSetRVO
     * @param basketSVO
     * @throws RestException
     */
    private void getDeliveryFeeSellingList(BasketConditionSetRVO basketConditionSetRVO, BasketSVO basketSVO) throws RestException{

        List<BasketRVO> sellingTemp = basketConditionSetRVO.getSellingList();
        List<BasketRVO> selling = new ArrayList<>();//진행
        if (sellingTemp.size() > 0) {

            List<DeliveryFeeProductSVO> deliveryFeeProductSVOS = new ArrayList<>();
            HashMap<String, BasketRVO> indexSelling = new HashMap<>();
            for (BasketRVO basketRVO : sellingTemp) {
                if ("Y".equals(basketRVO.getPkprdYn())) {
                    if (basketRVO.getSubBasketList() != null && basketRVO.getSubBasketList().size() > 0) {
                        for (BasketRVO pkProduct : basketRVO.getSubBasketList()) {
                            setDeliveryFeeProduct(deliveryFeeProductSVOS, pkProduct);
                        }
                    }
                    indexSelling.put(basketRVO.getPkprdDtlId(), basketRVO);
                } else {
                    indexSelling.put(basketRVO.getPrdId() + "^" + basketRVO.getUntSeq(), basketRVO);
                    setDeliveryFeeProduct(deliveryFeeProductSVOS, basketRVO);
                }
            }

            //배송 주소 세팅
            DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO();
            deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(basketSVO.getCstDlvAddrId()));
            deliveryFeeSVO.setProductSVOList(deliveryFeeProductSVOS);

            //배송비 조회
            List<DeliveryFeeRVO> deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO);

            BasketRVO tempBasketRVO = null;
            BigDecimal bundleSlPc = BigDecimal.valueOf(0);//묶음 상품 가격
            BigDecimal bundleSlPcSale = BigDecimal.valueOf(0);//묶음 상품 가격 - 할인적용
            String bundleDlvfPlcyClsfCd = "";//묶음 상품의 최 상의 정책
            BigDecimal pkSlPc = BigDecimal.valueOf(0);//팩 상품 가격
            BigDecimal totalSlPc = BigDecimal.valueOf(0);//전체 가격
            BigDecimal totalDlvf = BigDecimal.valueOf(0);//전체 배송비


            for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
                if(basketSVO.getMaxCnt() > 0 && selling.size() >= basketSVO.getMaxCnt()){
                    break;
                }
                if (StringUtils.isEmpty(deliveryFeeRVO.getPkprdDtlId())) {//팩 상품이 아닐경우
                    tempBasketRVO = indexSelling.get(deliveryFeeRVO.getPrdId() + "^" + deliveryFeeRVO.getUntSeq());
                    if (tempBasketRVO != null) {
                        
                        tempBasketRVO.setDlvfPlcyClsfCd(deliveryFeeRVO.getDlvfPlcyClsfCd());
                        tempBasketRVO.setDlvf(deliveryFeeRVO.getDlvf());
                        tempBasketRVO.setSubSumDlvf(deliveryFeeRVO.getSubSumDlvf());
                        tempBasketRVO.setTotalDlvf(deliveryFeeRVO.getTotalDlvf());
                        tempBasketRVO.setRowspan(deliveryFeeRVO.getRowspan());
                        tempBasketRVO.setRowRn(deliveryFeeRVO.getRowRn());

                        if (deliveryFeeRVO.getRowspan() > 1) {
                            switch (deliveryFeeRVO.getDlvfPlcyClsfCd()) {
                                case "A":
                                    bundleDlvfPlcyClsfCd = "A";
                                    break;
                                case "B":
                                    if (!"A".equals(bundleDlvfPlcyClsfCd)) {
                                        bundleDlvfPlcyClsfCd = "B";
                                    }
                                    break;
                                case "D":
                                    if (!"A".equals(bundleDlvfPlcyClsfCd) || !"B".equals(bundleDlvfPlcyClsfCd)) {
                                        bundleDlvfPlcyClsfCd = "D";
                                    }
                                    break;
                                default:
                            }
                            
                            bundleSlPc = bundleSlPc.add(tempBasketRVO.getSlPc().multiply(BigDecimal.valueOf(tempBasketRVO.getBaskQty())));
                            if (StringUtil.isEmpty(tempBasketRVO.getOrdAmt())) {
                                tempBasketRVO.setOrdAmt(BigDecimal.valueOf(0));
                            }
                            bundleSlPcSale = bundleSlPcSale.add(tempBasketRVO.getOrdAmt());
                        }

                        if (deliveryFeeRVO.getRowspan() > 1 && deliveryFeeRVO.getRowRn() == deliveryFeeRVO.getRowspan()) {
                            tempBasketRVO.setBundleSlPc(bundleSlPc);
                            tempBasketRVO.setBundleSlPcSale(bundleSlPcSale);
                            tempBasketRVO.setBundleDlvfPlcyClsfCd(bundleDlvfPlcyClsfCd);//yongho 여기 부터 묶음 상품 배송 정책 처리
                            totalSlPc = totalSlPc.add(bundleSlPc);
                            totalDlvf = totalDlvf.add(tempBasketRVO.getSubSumDlvf());
                            bundleSlPc = BigDecimal.valueOf(0);//묶음 가격 초기화
                            bundleSlPcSale = BigDecimal.valueOf(0);//묶음 가격 초기화 - 할인적용
                            bundleDlvfPlcyClsfCd = "";
                        }
                        if (deliveryFeeRVO.getRowspan() <= 1) {
                            totalSlPc = totalSlPc.add(tempBasketRVO.getSlPc().multiply(BigDecimal.valueOf(tempBasketRVO.getBaskQty())));
                            totalDlvf = totalDlvf.add(tempBasketRVO.getSubSumDlvf());
                        }
                        /*if (tempBasketRVO.getStockQty() > 0) {
	                        totalDlvf = totalDlvf.add(tempBasketRVO.getSubSumDlvf());
	                        totalSlPc = totalSlPc.add(tempBasketRVO.getSlPc().multiply(BigDecimal.valueOf(tempBasketRVO.getBaskQty())));
                        }*/

                        selling.add(tempBasketRVO);
                    }
                } else {//팩상품일경우
                    tempBasketRVO = indexSelling.get(deliveryFeeRVO.getPkprdDtlId());

                    if (tempBasketRVO != null && tempBasketRVO.getSubBasketList() != null) {
                        for (BasketRVO sub : tempBasketRVO.getSubBasketList()) {
                            if (deliveryFeeRVO.getPrdId().equals(sub.getPrdId()) && deliveryFeeRVO.getUntSeq().equals(sub.getUntSeq())) {
                                sub.setDlvfPlcyClsfCd(deliveryFeeRVO.getDlvfPlcyClsfCd());
                                sub.setDlvf(deliveryFeeRVO.getDlvf());
                                sub.setSubSumDlvf(deliveryFeeRVO.getSubSumDlvf());
                                sub.setTotalDlvf(deliveryFeeRVO.getTotalDlvf());
                                sub.setRowspan(deliveryFeeRVO.getRowspan());
                                sub.setRowRn(deliveryFeeRVO.getRowRn());

                                if (deliveryFeeRVO.getRowRn() == deliveryFeeRVO.getRowspan()) {//팩 배송비 계산 ROW_RN == ROWSPAN 이 같은 경우만 합한다. TOTAL_DLVF 값만
                                    if (tempBasketRVO.getTotalDlvf() != null) {
                                        tempBasketRVO.setTotalDlvf(tempBasketRVO.getTotalDlvf().add(deliveryFeeRVO.getTotalDlvf()));//배송비
                                    } else {
                                        tempBasketRVO.setTotalDlvf(deliveryFeeRVO.getTotalDlvf());//배송비
                                    }
                                }
                                pkSlPc = pkSlPc.add(sub.getSlPc());
                            }
                        }

                        boolean isPkprd = false;
                        for (BasketRVO sub : selling) {
                            if (deliveryFeeRVO.getPkprdDtlId().equals(sub.getPkprdDtlId())) {
                                isPkprd = true;
                            }
                        }
                        if (!isPkprd) {
                            tempBasketRVO.setRowspan(0);
                            tempBasketRVO.setSlPc(pkSlPc);//가격
                            totalSlPc = totalSlPc.add(pkSlPc);
                            totalDlvf = totalDlvf.add(tempBasketRVO.getTotalDlvf());
                            pkSlPc = BigDecimal.valueOf(0);//팩 가격 초기화
                            selling.add(tempBasketRVO);
                        }
                    }
                }
            }
            LOG.info("##################### selling {}", selling);
            basketConditionSetRVO.setSellingList(selling);
            basketConditionSetRVO.setTotalSlPc(totalSlPc);
            basketConditionSetRVO.setTotalDlvf(totalDlvf);
        }
    }

    /**
     * 배송비 계산및 상품 정렬 처리
     * @param basketConditionSetRVO
     * @param basketSVO
     * @throws RestException
     */
    private void getDeliveryFeeStopSellingList(BasketConditionSetRVO basketConditionSetRVO, BasketSVO basketSVO) throws RestException{
        List<BasketRVO> sellingTemp = basketConditionSetRVO.getStopSellingList();
        List<BasketRVO> selling = new ArrayList<>();//진행
        if (sellingTemp.size() > 0) {

            List<DeliveryFeeProductSVO> deliveryFeeProductSVOS = new ArrayList<>();
            HashMap<String, BasketRVO> indexSelling = new HashMap<>();
            for (BasketRVO basketRVO : sellingTemp) {
                if ("Y".equals(basketRVO.getPkprdYn())) {
                    if (basketRVO.getSubBasketList() != null && basketRVO.getSubBasketList().size() > 0) {
                        for (BasketRVO pkProduct : basketRVO.getSubBasketList()) {
                            setDeliveryFeeProduct(deliveryFeeProductSVOS, pkProduct);
                        }
                    }
                    indexSelling.put(basketRVO.getPkprdDtlId(), basketRVO);
                } else {
                    indexSelling.put(basketRVO.getPrdId() + "^" + basketRVO.getUntSeq(), basketRVO);
                    setDeliveryFeeProduct(deliveryFeeProductSVOS, basketRVO);
                }
            }

            //배송 주소 세팅
            DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO();
            deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(basketSVO.getCstDlvAddrId()));
            deliveryFeeSVO.setProductSVOList(deliveryFeeProductSVOS);

            //배송비 조회
            List<DeliveryFeeRVO> deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO);

            BasketRVO tempBasketRVO = null;

            for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
                if(basketSVO.getMaxCnt() > 0 && selling.size() >= basketSVO.getMaxCnt()){
                    break;
                }
                if (StringUtils.isEmpty(deliveryFeeRVO.getPkprdDtlId())) {//팩 상품이 아닐경우
                    tempBasketRVO = indexSelling.get(deliveryFeeRVO.getPrdId() + "^" + deliveryFeeRVO.getUntSeq());
                    if (tempBasketRVO != null) {
                        tempBasketRVO.setSubSumDlvf(deliveryFeeRVO.getSubSumDlvf());
                        selling.add(tempBasketRVO);
                    }
                }
            }

            basketConditionSetRVO.setStopSellingList(selling);
        }
    }
    
    /**
     * 배송비 계산및 상품 정렬 처리
     * @param basketConditionSetRVO
     * @param basketSVO
     * @throws RestException
     */
    private void getDeliveryFeeEndOfSaleList(BasketConditionSetRVO basketConditionSetRVO, BasketSVO basketSVO) throws RestException{
        List<BasketRVO> sellingTemp = basketConditionSetRVO.getEndOfSaleList();
        List<BasketRVO> selling = new ArrayList<>();//진행
        if (sellingTemp.size() > 0) {

            List<DeliveryFeeProductSVO> deliveryFeeProductSVOS = new ArrayList<>();
            HashMap<String, BasketRVO> indexSelling = new HashMap<>();
            for (BasketRVO basketRVO : sellingTemp) {
                if ("Y".equals(basketRVO.getPkprdYn())) {
                    if (basketRVO.getSubBasketList() != null && basketRVO.getSubBasketList().size() > 0) {
                        for (BasketRVO pkProduct : basketRVO.getSubBasketList()) {
                            setDeliveryFeeProduct(deliveryFeeProductSVOS, pkProduct);
                        }
                    }
                    indexSelling.put(basketRVO.getPkprdDtlId(), basketRVO);
                } else {
                    indexSelling.put(basketRVO.getPrdId() + "^" + basketRVO.getUntSeq(), basketRVO);
                    setDeliveryFeeProduct(deliveryFeeProductSVOS, basketRVO);
                }
            }

            //배송 주소 세팅
            DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO();
            deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(basketSVO.getCstDlvAddrId()));
            deliveryFeeSVO.setProductSVOList(deliveryFeeProductSVOS);

            //배송비 조회
            List<DeliveryFeeRVO> deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO);

            BasketRVO tempBasketRVO = null;

            for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
                if(basketSVO.getMaxCnt() > 0 && selling.size() >= basketSVO.getMaxCnt()){
                    break;
                }
                if (StringUtils.isEmpty(deliveryFeeRVO.getPkprdDtlId())) {//팩 상품이 아닐경우
                    tempBasketRVO = indexSelling.get(deliveryFeeRVO.getPrdId() + "^" + deliveryFeeRVO.getUntSeq());
                    if (tempBasketRVO != null) {
                        tempBasketRVO.setSubSumDlvf(deliveryFeeRVO.getSubSumDlvf());
                        selling.add(tempBasketRVO);
                    }
                }
            }

            basketConditionSetRVO.setEndOfSaleList(selling);
        }
    }

    private void setDeliveryFeeProduct(List<DeliveryFeeProductSVO> deliveryFeeProductSVOS, BasketRVO basketRVO) {
        DeliveryFeeProductSVO deliveryFeeProductSVO;
        deliveryFeeProductSVO = new DeliveryFeeProductSVO();

        deliveryFeeProductSVO.setPrdId(basketRVO.getPrdId());
        deliveryFeeProductSVO.setUntSeq(basketRVO.getUntSeq());
        deliveryFeeProductSVO.setOrdQty(basketRVO.getBaskQty());
        deliveryFeeProductSVO.setOrdAmt(basketRVO.getOrdAmt());
        deliveryFeeProductSVO.setPkprdDtlId(StringUtils.defaultString(basketRVO.getPkprdDtlId()));
        deliveryFeeProductSVO.setOrdNum(DateUtil.format(basketRVO.getMdfDtm(), "yyyyMMddHHmmss"));

        deliveryFeeProductSVOS.add(deliveryFeeProductSVO);
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     */
    @Override
    public PagingVO<ProductSummaryRVO> getBestProductSummary(CategoryWithProductSVO productSvo) throws RestException {
        PagingVO<ProductSummaryRVO> productSummaryRVO = null;
        try {
            RestResponse<PagingVO<ProductSummaryRVO>> response = (RestResponse<PagingVO<ProductSummaryRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/bestProductSummaryListForSix", productSvo, RestResponse.class, restUtil.getHeader())
                    .getBody();
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                productSummaryRVO = objectMapper.convertValue(response.getData(), new TypeReference<PagingVO<ProductSummaryRVO>>() {
                });
            }

        } catch (ResourceAccessException e) {
            LOG.error("getBestProductSummary ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("getBestProductSummary Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return productSummaryRVO;
    }

    /**
     * 주문상품의 프로모션 정보 설정
     *
     * @param basketRVO
     * @return
     * @throws RestException
     * @throws RestException
     */
    private void setPromotion(BasketRVO basketRVO, boolean isLogin) throws RestException {

        PromotionTargetSVO promotionTargetSVO = new PromotionTargetSVO();
        promotionTargetSVO.setPrdId(basketRVO.getPrdId()); //전사싱품ID
        promotionTargetSVO.setSlMdaTpCd(basketRVO.getSlMdaTpCd());
        promotionTargetSVO.setOrdMdaTpCd(basketRVO.getOrdMdaTpCd());
        promotionTargetSVO.setLmsmDsnYn("Y");
        promotionTargetSVO.setOrdQty(basketRVO.getOrdQty());
        promotionTargetSVO.setAllCoId(basketRVO.getAllCoId());
        if(isLogin){
            promotionTargetSVO.setCstId(basketRVO.getCstId());
        }
        HttpServletRequest request = CommonUtil.getHttpServletRequest();
        promotionTargetSVO.setDeviceType(DeviceUtil.getDeviceDetail(request));

        /**
         * KSHOPSR-2466 장바구니 진입 시 속도 개선을 위해 장바구니용 프로모션 새로 땀
         */
        PromotionResponse promoRtnVo = promotionService.getPromotionForBasket(promotionTargetSVO);
        OrderUtil.setPromotionForBasket(basketRVO, promoRtnVo, isLogin, null);
    }
    
    /**
     * 주문상품의 프로모션 정보 설정
     *
     * @param basketRVO
     * @return
     * @throws RestException
     * @throws RestException
     */
    private void setSimplePromotion(BasketConditionSetRVO basketConditionSetRVO, BasketSVO basketSvo, boolean isLogin) throws RestException {
    	LOG.info("setSimplePromotion parameter : BasketConditionSetRVO {}, BasketSVO {}, isLogin {}", basketConditionSetRVO, basketSvo, isLogin);
    	BasketPromotionTargetSVO promotionTargetSVO = new BasketPromotionTargetSVO();
    	
    	List<BasketProductSVO> basketProductSVOList = new ArrayList<BasketProductSVO>();
    	for (BasketRVO basketRvo : basketConditionSetRVO.getSellingList()) {    		
    		if ("Y".equals(basketRvo.getPkprdYn())) {
                for (BasketRVO subBasketRvo : basketRvo.getSubBasketList()) {
                	BasketProductSVO productSvo = new BasketProductSVO();                	
                	productSvo.setPrdId(subBasketRvo.getPrdId());
                	productSvo.setOrdQty(subBasketRvo.getBaskQty());                	
                	productSvo.setAllCoId(subBasketRvo.getAllCoId());
                	//productSvo.setSlMdaTpCd(basketSvo.getSlMdaTpCd()); 유입은 하나, 세팅은 상품별로 판매매체세팅
            		basketProductSVOList.add(productSvo);
                }
    		}
    		else {
	    		BasketProductSVO productSvo = new BasketProductSVO();
	    		productSvo.setPrdId(basketRvo.getPrdId());
	    		productSvo.setOrdQty(basketRvo.getBaskQty());
	    		productSvo.setAllCoId(basketRvo.getAllCoId());
	    		//productSvo.setSlMdaTpCd(basketSvo.getSlMdaTpCd());
	    		basketProductSVOList.add(productSvo);
    		}
    	}
    	for (BasketRVO basketRvo : basketConditionSetRVO.getStopSellingList()) {
    		BasketProductSVO productSvo = new BasketProductSVO();
    		productSvo.setPrdId(basketRvo.getPrdId());
    		productSvo.setOrdQty(basketRvo.getBaskQty());
    		productSvo.setAllCoId(basketRvo.getAllCoId());
    		//productSvo.setSlMdaTpCd(basketSvo.getSlMdaTpCd());
    		basketProductSVOList.add(productSvo);
    	}
    	for (BasketRVO basketRvo : basketConditionSetRVO.getEndOfSaleList()) {
    		BasketProductSVO productSvo = new BasketProductSVO();
    		productSvo.setPrdId(basketRvo.getPrdId());
    		productSvo.setOrdQty(basketRvo.getBaskQty());
    		productSvo.setAllCoId(basketRvo.getAllCoId());
    		//productSvo.setSlMdaTpCd(basketSvo.getSlMdaTpCd());
    		basketProductSVOList.add(productSvo);
    	}
    	
    	promotionTargetSVO.setBasketProductSVOList(basketProductSVOList);
    	promotionTargetSVO.setSlMdaTpCd(basketSvo.getSlMdaTpCd());
    	promotionTargetSVO.setOrdMdaTpCd(basketSvo.getOrdMdaTpCd());
    	promotionTargetSVO.setServiceChannel(basketSvo.getServiceChannel());
        
        if(isLogin){
            promotionTargetSVO.setCstId(basketSvo.getCstId());
            promotionTargetSVO.setCstGdTpCd(basketSvo.getCstGdTpCd());
        }
        HttpServletRequest request = CommonUtil.getHttpServletRequest();
        promotionTargetSVO.setDeviceType(DeviceUtil.getDeviceDetail(request));
        promotionTargetSVO.setAppKind(DeviceUtil.getAppKind(request));

        BasketPromotionListResponse promoRtnVo = promotionService.getSimplePromotionForBasket(promotionTargetSVO);
        OrderUtil.setSimplePromotionForBasket(basketConditionSetRVO.getSellingList(), promoRtnVo, isLogin);
        OrderUtil.setSimplePromotionForBasket(basketConditionSetRVO.getStopSellingList(), promoRtnVo, isLogin);
        OrderUtil.setSimplePromotionForBasket(basketConditionSetRVO.getEndOfSaleList(), promoRtnVo, isLogin);
        //팩상품
        for (BasketRVO basketRvo : basketConditionSetRVO.getSellingList()) {    		
    		if ("Y".equals(basketRvo.getPkprdYn())) {
    			for (BasketRVO subBasketRvo : basketRvo.getSubBasketList()) {
    				OrderUtil.setSimplePromotionForBasket(subBasketRvo, promoRtnVo, isLogin);
    			}
    		}
        }
        LOG.info("setSimplePromotion finish : BasketConditionSetRVO {}, BasketSVO {}, isLogin {}", basketConditionSetRVO, basketSvo, isLogin);
    }

    @Override
    public Boolean addBasket(BasketAddSVO[] svo) throws RestException {
        boolean status = false;

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/basket/addBasket", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
            }
        } catch (ResourceAccessException e) {
            LOG.error("addBasket ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("addBasket Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return status;
    }

    @Override
    public List<TempOrderSVO> findBasketOrderList(BasketSVO basketSVO) throws RestException {
        List<TempOrderSVO> tempOrderSVOS = null;

        try {
            RestResponse<List<TempOrderSVO>> restResponse = ((ResponseEntity<RestResponse<List<TempOrderSVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/basket/basketOrderList", basketSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                tempOrderSVOS = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<TempOrderSVO>>() {});
            }
        } catch (ResourceAccessException e) {
            LOG.error("findBasketOrderList ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("findBasketOrderList Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return tempOrderSVOS;
    }

    @Override
    public BasketConditionSetRVO findBasketInfo(BasketSVO basketSVO) throws RestException {
        BasketConditionSetRVO basketConditionSetRVO = null;

        try {
            RestResponse<BasketConditionSetRVO> restResponse = ((ResponseEntity<RestResponse<BasketConditionSetRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/basket/findBasketInfo", basketSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                basketConditionSetRVO = objectMapper.convertValue(restResponse.getData(), BasketConditionSetRVO.class);
            }
        } catch (ResourceAccessException e) {
            LOG.error("findBasketInfo ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("findBasketInfo Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return basketConditionSetRVO;
    }

    @Override
    public Boolean modifyBasketKeepStore(BasketKeepStoreSVO basketKeepStoreSVO) throws RestException {
        boolean status = false;

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/basket/modifyBasketKeepStore", basketKeepStoreSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
            }
        } catch (ResourceAccessException e) {
            LOG.error("modifyBasketKeepStore ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("modifyBasketKeepStore Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return status;
    }

    @Override
    public Boolean modifyBasketQuantity(BasketQuantityModifySVO basketQuantityModifySVO) throws RestException {
        boolean status = false;

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/basket/modifyBasketQuantity", basketQuantityModifySVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
            }
        } catch (ResourceAccessException e) {
            LOG.error("modifyBasketQuantity ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("modifyBasketQuantity Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return status;
    }

    @Override
    public Boolean modifyBasket(List<BasketModifySVO> basketModifySVOList) throws RestException {
        boolean status = false;

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/basket/modifyBasket", basketModifySVOList, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
            }
        } catch (ResourceAccessException e) {
            LOG.error("basketModifySVOList ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("basketModifySVOList Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return status;
    }

    @Override
    public Boolean removeBasket(BasketRemoveSVO basketRemoveSVO) throws RestException {
        boolean status = false;

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/basket/removeBasket", basketRemoveSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
            }
        } catch (ResourceAccessException e) {
            LOG.error("removeBasket ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("removeBasket Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return status;
    }

    @Override
    public List<UnitProductWithStockParentRVO> findOptionList(UnitProductListSVO svo) throws RestException {
        List<UnitProductWithStockParentRVO> returnMap = null;

        try {
            RestResponse<List<UnitProductWithStockParentRVO>> restResponse = ((ResponseEntity<RestResponse<List<UnitProductWithStockParentRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/unitProductListWithStock", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                returnMap = objectMapper.convertValue(restResponse.getData(), ArrayList.class);
            }
        } catch (ResourceAccessException e) {
            LOG.error("findOptionList ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("findOptionList Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return returnMap;
    }

    @Override
    public Boolean modifySwitchMembers(BasketSVO svo) throws RestException {
        boolean status = false;

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/basket/modifySwitchMembers", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
            }
        } catch (ResourceAccessException e) {
            LOG.error("modifySwitchMembers ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("modifySwitchMembers Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return status;
    }

    @Override
    public BasketCountRVO findBasketCount(BasketCountSVO svo) throws RestException {
        BasketCountRVO basketCountRVO = null;

        try {
            RestResponse<BasketCountRVO> restResponse = ((ResponseEntity<RestResponse<BasketCountRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/basket/findBasketCount", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                basketCountRVO = objectMapper.convertValue(restResponse.getData(), BasketCountRVO.class);
            }
        } catch (ResourceAccessException e) {
            LOG.error("findBasketCount ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("findBasketCount Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return basketCountRVO;
    }
}
