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

package com.kth.nkshop.emtc.dsp.api.dao.maindb;

import java.util.List;
import java.util.Map;

import javax.validation.constraints.NotEmpty;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.cst.survey.SurveyInfoSVO;
import com.kth.nkshop.emtc.domain.dsp.event.AttendenceEventRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.AttnEventSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CalendarEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardInterestFreeRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardInterestFreeSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardKBPromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ExempSectionDiscountRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ExempSectionDiscountSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GiftProductRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GiftPromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GiftRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.HaveCouponRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.OfferRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProductPromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionCntbtnRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionCntbtnSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionGiveAwayRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionWinnerChkRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionWinnerChkSVO;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 2. 14.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 2. 14.    JoHyunChul        최초작성
 *      </pre>
 */

@Mapper
@Repository
public interface PromotionMainDbMapper {
	
    PromotionTargetRVO getPromotionTarget(PromotionTargetSVO svo);
    PromotionRVO getPromotionDesc(PromotionSVO promotionSvo);
    List<PromotionRVO> getPromotion(PromotionSVO svo);
    List<CouponRVO> getDownloadCouponList(PromotionSVO promotionSvo);
    List<CardRVO> getCardDiscountList(PromotionSVO promotionSvo);
    List<PromotionRVO> getSavePointPromotionList(PromotionSVO promotionSvo);
    List<GiftRVO> getGiftList(PromotionSVO promotionSvo);
    List<String> getPackProductComponentIdList(PromotionTargetSVO targetSvo);
    List<CardInterestFreeRVO> getCardInterestFreeList(CardInterestFreeSVO svo);
    ProductPromotionRVO getPrdIdListByEventId(@NotEmpty String intgEventId);
    List<GiftPromotionRVO> selectGiftPromotion(PromotionSVO promotionSvo);
    List<GiftProductRVO> selectGiftProduct(PromotionSVO promotionSvo);
    List<GradeBenefitRVO> selectGradeBenefit(GradeBenefitSVO svo);
    GradeBenefitRVO selectCustomerGradeBenefit(GradeBenefitSVO svo);
    
    /**
     * 이벤트 이미 참여했는지 조회
     * @author goldfish
     * @since 2019. 7. 18.
     * @param svo
     * @return
     */
    int checkIsEntryPromotion(EventValidationSVO svo);
    
    /**
     * 이벤트 응모 
     * @author goldfish
     * @since 2019. 7. 18.
     * @param svo
     * @return
     */
    int entryPromotion(EntryCustomerSaveSVO svo);
    
    /**
     * 응모 이벤트 정보동의 이력 
     * @author goldfish
     * @since 2020. 11. 04.
     * @param svo
     * @return
     */
    int eventInfoAgreeInfo(EntryCustomerSaveSVO svo);
    
    /**
     * 출석체크 일수 조회
     * @author goldfish
     * @since 2019. 7. 18.
     * @param svo
     * @return
     */
    List<Integer> getAttendenceDateList(AttnEventSVO svo);
    
    /**
     * 임직원 구간할인정보 리스트 조회
     * 
     * @author mega
     * @since 2019. 10. 22.
     * @param svo
     * @return
     */
    List<ExempSectionDiscountRVO> getExempDiscountInfoList(ExempSectionDiscountSVO svo);
    
    int getGdasPromotionCount(EntryCustomerSaveSVO svo);
    
    int insertGdasPromotion(EntryCustomerSaveSVO svo);
    
    AttendenceEventRVO getEventPrtcYn(EventSVO svo);

    /**
     * 프로모션 응모자 수 조회
     * @author Andrew Kim
     * @since 2021. 06. 16
     * @param intgEventId
     * @return
     */
    int getAplctQty(String intgEventId);

    void updateEventRmQty(String intgEventId);
    
    int insertSurvey(SurveyInfoSVO svo);
    
    List<CalendarEventRVO> getCalEventList();
    
    
    /**
     * 임직원 여부 확인 
     * @param cstId
     * @return
     */
    String getEmYn(String cstId);
    
    List<Map<String, Object>> getRandomCpnList(String intgEventId);
    
    List<Map<String, Object>> getRandomCpnPrvsCnt(Map<String, Object> paramMap);
    
    void insertRandomCpn(Map<String, Object> insertMap);
    
    Map<String, Object> chkCpnRate(Map<String, Object> chkMap);
    
    Map<String, Object> selectRegYn(Map<String, Object> chkMap);

    Map<String, Object> chkCntList(Map<String, Object> chkMap);
    
    /**
     * 기부 가능 주문 리스트 조회
     * @param svo
     * @return
     */
    List<PromotionCntbtnRVO> getCntbtnList(PromotionCntbtnSVO svo);
    
    /**
     * 기부 현황 조회 - 전체
     * @param intgEventId
     * @return
     */
    PromotionCntbtnRVO getCntbtnAmtSum(PromotionCntbtnSVO svo);
    
    /**
     * 기부 신청 하기
     * @param intgEventId
     * @return
     */
    int entryCntbtnPromotion(PromotionCntbtnSVO svo);
    
    /**
     * 기부 현황 조회 - 개별
     * @param intgEventId
     * @return
     */
    PromotionCntbtnRVO getCntbtnAmt(PromotionCntbtnSVO svo);
    
	int getMktEventRmQty(String intgEventId);
	
	List<HaveCouponRVO> hasCoupon(CouponRVO svo);

    /**
     * 주문완료 주문건 조회
     * @param intgEventId
     * @return
     */
    int getOrderCompleteCnt(EventValidationSVO svo);
    
    /**
     * 응모 여부 조회
     * @author leewo
     * @since 2022. 11. 17
     * @param svo
     * @return
     */
    String entryCheck(PromotionWinnerChkSVO svo);
    
    /**
     * 당첨자 조회
     * @author leewo
     * @since 2022. 11. 17
     * @param svo
     * @return
     */
    List<PromotionGiveAwayRVO> winnerCheck(PromotionWinnerChkSVO svo);
    
    /**
     * KSHOPSR-8963 현재날짜에 존재하는 KB국민카드 청구프로모션 조회(KBPAY인지 KB국민카드인지) 
     * 
     * @param 
     * @return 
     * @exception
     */
//    CardKBPromotionRVO selectKbCardPromotionList(String code);
}
