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

package com.kth.nkshop.emc.dsp.web.service;

import java.util.List;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.event.AttendenceEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.AttnEventSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CalendarEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardInterestFreeRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponDownloadResponseRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerResultRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryPromotionCustomerSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionAlphaPayEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionCntbtnRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionCntbtnSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionOrderRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionOrderSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionWinnerChkRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionWinnerChkSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideGradeBenefitSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideNstPointSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvidePointSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideRandomCpnRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideRandomCpnSVO;

/**
 * 프로모션 서비스
 *
 * @author removealot
 * @since 2019. 4. 8.
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 4. 8.   removealot  최초 생성
 * </pre>
 */
public interface PromotionService {

	/**
	 * 카드 무이자 할부 조회
	 * 
	 * @param crcCtlId
	 * @return
	 * @author removealot
	 * @since 2019. 4. 8.
	 */
	RestResponse<List<CardInterestFreeRVO>> getCardInterestFreeList(String crcCtlId);

	/**
	 * 쿠폰 발급
	 * 
	 * @param svo
	 * @return
	 * @author removealot
	 * @since 2019. 4. 10.
	 */
	RestResponse<?> provideCoupon(ProvideCouponSVO svo);
	
	/**
	 * 적립금 지급
	 * 
	 * @param svo
	 * @return
	 * @author leewo
	 * @since 2020. 11. 17.
	 */
	RestResponse<?> providePoint(ProvidePointSVO svo);
	
	/**
	 * 엔스테이션 적립금 지급
	 * 
	 * @param svo
	 * @return
	 * @author boseong.hwang
	 * @since 2021. 12. 16.
	 */
	RestResponse<?> provideNstPoint(ProvideNstPointSVO svo);

    /**
     * @param gradeBenefitSvo
     * @return
     */
    RestResponse<List<GradeBenefitRVO>> getGradeBenefit(GradeBenefitSVO gradeBenefitSvo);

    /**
     * @param gradeBenefitSvo
     * @return
     */
    RestResponse<GradeBenefitRVO> getCustomerGradeBenefit(GradeBenefitSVO gradeBenefitSvo);

    /**
     * 프로모션(이벤트) 응모 가능 여부 체크
     * @author goldfish
     * @since 2019. 9. 10.
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<EntryCustomerSaveRVO> validateEntryPromotion(EventValidationSVO svo) throws RestException;
    /**
     * 프로모션(이벤트) 응모등록
     * @author goldfish
     * @since 2019. 7. 19.
     * @param svo
     * @return
     */
    RestResponse<EntryCustomerSaveRVO> entryPromotion(EntryCustomerSaveSVO svo) throws RestException;
    
    /**
     * 출석체크 일수 체크
     * @author goldfish
     * @since 2019. 7. 19.
     * @param svo
     * @return
     */
    RestResponse<AttendenceEventRVO> getAttendenceDateList(AttnEventSVO svo) throws RestException;
    
    /**
	 * 쿠폰 발급 확인
	 * 
	 * @param svo
	 * @return
	 * @author heomh
	 * @since 2020. 8. 13.
	 */
	RestResponse<?> hasCoupon(ProvideCouponSVO svo);
	
	 /**
     * OTT 프로모션(이벤트) 응모등록
     * @author heomh
     * @since 2021. 2. 24.
     * @param svo
     * @return
     */
    RestResponse<EntryCustomerSaveRVO> ottEntryPromotion(EventValidationSVO svo, EntryCustomerSaveSVO saveSvo) throws RestException;
    
    /**
	 * 쿠폰 및 적립금 지급
	 * 
	 * @param svo
	 * @return
	 * @author leewo
	 * @since 2021. 2. 25.
	 */
	RestResponse<?> provideReward(EventValidationSVO svo);

	RestResponse<?> entryAttendance(AttnEventSVO svo) throws RestException;
	
	/**
	 * 고객 등급 쿠폰 발급 확인
	 * 
	 * @param svo
	 * @return
	 * @since 2021. 4. 8.
	 */
	boolean gradeCouponIssue(ProvideGradeBenefitSVO svo) throws RestException;
	
	/**
	 * 고객 등급 쿠폰 발급
	 * 
	 * @param svo
	 * @return
	 * @since 2021. 4. 8.
	 */
	RestResponse<?> provideGradeCoupon(ProvideGradeBenefitSVO svo, String device) throws RestException;
	
	/**
     * 출석체크 노출 이벤트
     * @author leewo
     * @since 2021. 9. 16.
     * @param svo
     * @return
     */
    RestResponse<List<CalendarEventRVO>> getAttendenceEventList() throws RestException;
    
    /**
     * Random coupon 지급 프로모션 
     * @author Andrew Kim
     * @since 2022. 05. 10 
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<ProvideRandomCpnRVO> provideRandomCoupon(ProvideRandomCpnSVO svo) throws RestException;
    
    RestResponse<ProvideRandomCpnRVO> chkDownloadCpn(ProvideRandomCpnSVO svo) throws RestException;

    /**
     * 기부 현황 조회
     * @author goldfish
     * @since 2019. 7. 19.
     * @param svo
     * @return
     */
    RestResponse<PromotionCntbtnRVO> getCntbtnAmtSum(PromotionCntbtnSVO svo);
    
    /**
     * 나의 기부 내역 조회
     * @author goldfish
     * @since 2019. 7. 19.
     * @param svo
     * @return
     */
    RestResponse<PromotionCntbtnRVO> myGiveHistory(PromotionCntbtnSVO svo) throws RestException;
    
    /**
     * 기부 프로모션 응모등록 및 기부하기
     * @author goldfish
     * @since 2019. 7. 19.
     * @param svo
     * @return
     */
    RestResponse<EntryCustomerSaveRVO> entryCntbtnPromotion(EntryCustomerSaveSVO svo) throws RestException;
    
    /**
     * 달성율 조회
     * @author goldfish
     * @since 2019. 7. 19.
     * @param svo
     * @return
     */
    RestResponse<PromotionCntbtnRVO> getGvAchvmntRt(PromotionCntbtnSVO svo) throws RestException;
    
    /**
     * 알파페이 등록고객 응모프로모션 
     * 
     * @param 
     * @return 
     * @exception
     */
    PromotionAlphaPayEventRVO alphaPayEntryPromition(EntryPromotionCustomerSVO svo) throws RestException;
    
    /**
     * 알파페이 당첨자 조회
     * 
     * @param 
     * @return 
     * @exception
     */
    RestResponse<List<EntryCustomerResultRVO>> getEntryPromotionWinner(EntryPromotionCustomerSVO svo) throws RestException;

    /**
     * 응모 프로모션 당첨 조회
     * 
     * @param 
     * @return 
     * @exception
     */
    RestResponse<PromotionWinnerChkRVO> winnerCheckPromotion(PromotionWinnerChkSVO svo) throws RestException;
    
    /**
     * @param promotionSvo
     * @return
     */
    RestResponse<PromotionOrderRVO> getEvtOrderInfo(PromotionOrderSVO promotionSvo) throws RestException;
    
    /**
     * ID 기반 프로모션 적용(AS-IS 추석 프로모션)
     * @param promotionSvo
     * @return
     * @throws RestException
     */
    PromotionEventRVO providePointByIds(ProvidePointSVO promotionSvo) throws RestException;

	RestResponse<CouponDownloadResponseRVO> provideCouponListV2(List<ProvideCouponSVO> svo) throws RestException;
}
