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

package com.kth.nkshop.emtc.dsp.api.service;

import java.util.List;
import javax.validation.constraints.NotEmpty;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.event.AttendenceEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.AttnEventSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CalendarEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardInterestFreeRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardInterestFreeSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProductPromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionCntbtnRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionCntbtnSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionWinnerChkRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionWinnerChkSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideRandomCpnRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideRandomCpnSVO;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 2. 13.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 2. 13.    JoHyunChul        최초작성
 *      </pre>
 */

public interface PromotionService {
	
	/**
	 * 적용 프로모션 리스트 조회
	 * 
	 * @author mega
	 * @since 2019. 7. 25.
	 * @param svo
	 * @return
	 * @throws RestException
	 */
    PromotionResponse getApplyPromotionList(PromotionTargetSVO svo) throws RestException;
    
    List<CardInterestFreeRVO> getCardInterestFreeList(CardInterestFreeSVO svo);
    
    ProductPromotionRVO  getPrdIdListByEventId(@NotEmpty String intgEventId);
    
    List<GradeBenefitRVO> getGradeBenefit(GradeBenefitSVO svo);

    GradeBenefitRVO getCustomerGradeBenefit(GradeBenefitSVO svo);
    
    /**
     * 이벤트 응모 가능 여부 체크
     * @author goldfish
     * @since 2019. 9. 10.
     * @param svo
     * @return
     * @throws RestException
     */
    EntryCustomerSaveRVO validateEntryPromotion(EventValidationSVO svo) throws RestException;
    
    /**
     * 이벤트 응모
     * @author goldfish
     * @since 2019. 7. 18.
     * @param svo
     * @return
     * @throws RestException
     */
    EntryCustomerSaveRVO entryPromotion(EntryCustomerSaveSVO svo) throws RestException;
    
    /**
     * 출석체크 일수 조회
     * @author goldfish
     * @since 2019. 7. 18.
     * @param svo
     * @return
     */
    AttendenceEventRVO getAttendenceDateList(AttnEventSVO svo);
    
    /**
     * 상품평응모이벤트 등록
     * 
     * @author mega
     * @since 2019. 12. 11.
     * @param entryCustomerSaveSVO
     * @throws RestException
     */
    void insertGdasPromotion(EntryCustomerSaveSVO entryCustomerSaveSVO);

    /**
     * 장바구니용 프로모션 조회
     * @param svo
     * @return
     * @throws RestException
     */
    //PromotionResponse getApplyPromotionListForBasket(PromotionTargetSVO svo) throws RestException;
    
    /**
     * 출석체크 캘린더 이벤트 조회
     * @author leewo
     * @since 2021. 9. 16.
     * @param svo
     * @return
     */
    List<CalendarEventRVO> getAttendenceEventList();
    

    ProvideRandomCpnRVO provideRandomCoupon(ProvideRandomCpnSVO svo);
    
    ProvideRandomCpnRVO chkDownloadCpn(ProvideRandomCpnSVO svo);
    
    /**
     * 기부 가능 주문 리스트 조회
     * @param svo
     * @return
     */
    List<PromotionCntbtnRVO> getCntbtnList(PromotionCntbtnSVO svo) throws RestException;
    
    /**
     * 기부 현황 조회
     * @param svo
     * @return
     */
    PromotionCntbtnRVO getCntbtnAmtSum(PromotionCntbtnSVO svo)  throws RestException;
    
    /**
     * 기부 신청 하기
     * @param svo
     * @return
     */
    EntryCustomerSaveRVO entryCntbtnPromotion(EntryCustomerSaveSVO svo) throws RestException;
    
    PromotionWinnerChkRVO winnerCheckPromotion(PromotionWinnerChkSVO svo);
}
