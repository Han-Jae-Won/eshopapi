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
package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.ProvidePointNewSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionListResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionTargetSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideMultiCouponSVO;

/**
 * [class 설명] 
 *
 * @author yhmoon76
 * @since 2019.03.04
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.04    yhmoon76        최초작성
 *      </pre>
 */
public interface PromotionService {
    PromotionResponse getPromotion(PromotionTargetSVO svo) throws RestException;

    /**
     * @param svo
     * @return
     * @throws RestException 
     */
    RestResponse<?> provideCoupon(ProvideCouponSVO svo) throws RestException;

    /**
     * 복수 쿠폰 지급하는 API
     * @author Andrew Kim
     * @sincd 2021.06.24
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<?> provideCoupons(ProvideMultiCouponSVO svo) throws RestException;

    /**
     * 장바구니용 프로모션 조회
     */
    PromotionResponse getPromotionForBasket(PromotionTargetSVO svo) throws RestException;
    
    /**
     * 장바구니용 프로모션 조회
     */
    BasketPromotionListResponse getSimplePromotionForBasket(BasketPromotionTargetSVO svo) throws RestException;

    RestResponse<?> providePoint(ProvidePointNewSVO svo) throws RestException;
    
    /**
     * 고객등급 쿠폰 자동 다운로드
     * @param svo
     * @return
     * @throws RestException
     */
    public RestResponse<?> provideGradeCoupon(ProvideCouponSVO svo) throws RestException;
}
