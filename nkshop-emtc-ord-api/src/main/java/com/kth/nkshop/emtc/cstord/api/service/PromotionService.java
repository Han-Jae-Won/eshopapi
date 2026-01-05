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

package com.kth.nkshop.emtc.cstord.api.service;

import java.util.List;
import java.util.Map;

import com.kth.nkshop.emc.common.exception.OrderErrorCodeException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.promotion.AttnEventSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponDownloadResponseRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerResultRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryPromotionCustomerSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.OfferRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionAlphaPayEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionOrdPmtAcpXSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionOrderRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionOrderSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionPgmSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideMultiCouponSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideNstPointSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvidePointSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanBzetRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanBzetSVO;
import com.kth.nkshop.emtc.domain.ord.order.EmcOrderBasicDetailRVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderMastSVO;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 3. 7.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 3. 7.    JoHyunChul        최초작성
 * 2021. 5. 31.   Andrew Kim        복수 쿠폰 지급 처리 추가 (provideCoupons method)
 *      </pre>
 */

public interface PromotionService {

    CouponRVO provideCoupon(ProvideCouponSVO svo) throws RestException;

    /**
     * 복수 쿠폰 지급 처리 2021-05-31 by Andrew Kim
     * @param svo
     * @return
     * @throws RestException
     */
    Map<String, Object> provideCoupons(ProvideMultiCouponSVO svo) throws RestException;

    boolean entryPromotion(EntryCustomerSaveSVO svo) throws RestException;
    
    boolean providePoint(ProvidePointSVO svo) throws RestException;
    
    /**
     * @Method provideNstPoint  
     * @Author boseong.hwang
     * @Desc 엔스테이션 적립금 지급
     * @param svo
     * @return
     * @throws RestException
     */
    boolean provideNstPoint(ProvideNstPointSVO svo) throws RestException;
    
    /**
     * @param svo
     * @return
     */
    boolean provideCouponList(List<ProvideCouponSVO> svo) throws RestException;

    CouponDownloadResponseRVO provideCouponListV2(List<ProvideCouponSVO> svo);
    /**
     * @param svo
     * @return
     */
    List<CouponRVO> getGradeBenefitCouponList(GradeBenefitSVO svo);
    /**
     * @param svo
     * @return
     */
    List<OfferRVO> getGradeBenefitSavePointList(GradeBenefitSVO svo);
    
    List<CouponRVO> getDownload14CouponList(PromotionTargetSVO targetSvo) throws RestException;
    
    List<CouponRVO> getDownload15CouponList(PromotionTargetSVO targetSvo) throws RestException;
    
    void insertOrdPmtAcpX(PromotionOrdPmtAcpXSVO ordPmtAcpXSVO) throws RestException;
    
    boolean	hasCoupon(ProvideCouponSVO svo) throws RestException;
    
    List<CouponRVO> getGdasOngoingPromotionList(EventValidationSVO svo) throws RestException;

    List<CouponRVO> getGdasPromotionPntList(EventValidationSVO svo) throws RestException;

    boolean provideReward(EventValidationSVO svo) throws RestException;
    
    boolean entryAttendance(AttnEventSVO svo) throws RestException;

    List<CouponRVO> getGradeCouponEventInfo(List<ProvideCouponSVO> svo) throws RestException;

    /**
     * @Author Andrew Kim
     * @Date 2022-03-21
     * @Desc 제휴 마케팅 정보 확인
     * @return
     */
    List<Map<String, Object>> chkAllianceMktYn();

    /**
     * 
     * 알파페이 등록고객 응모프로모션 
     * @param 
     * @return 
     * @exception
     */
    PromotionAlphaPayEventRVO alphaPayEntryPromition(EntryPromotionCustomerSVO svo) throws RestException;
    
    /**
     * 알파페이 응모 프로모션 당첨자 조회
     * 
     * @param 
     * @return 
     * @exception
     */
    List<EntryCustomerResultRVO> getEntryPromotionWinner(EntryPromotionCustomerSVO svo) throws RestException;

    SpecialplanBzetRVO provideBzetGrade(SpecialplanBzetSVO svo) throws RestException;
    
    PromotionOrderRVO getEvtOrderInfo(PromotionOrderSVO svo) throws RestException;
    /**
     * 2023 추석 프로모션(적립금지급)
     * @param svo
     * @return
     * @throws RestException
     */
    PromotionEventRVO providePointByIds(ProvidePointSVO svo) throws RestException;
    void getCheckGiftPromotion(EmcOrderBasicDetailRVO basicSVO, TempOrderMastSVO tmpSVO, List<EmcOrderBasicDetailRVO> subList) throws OrderErrorCodeException; 

    /**
     * PGM관련 프로모션 조회
     * @param svo
     * @return
     */
    boolean providePgmReward(PromotionPgmSVO svo) throws RestException;
    
    /**
     * 고객등급 쿠폰 자동 다운로드
     * @param svo
     * @return
     * @throws RestException
     */
    public void provideGradeCoupon(ProvideCouponSVO svo) throws RestException;
}
