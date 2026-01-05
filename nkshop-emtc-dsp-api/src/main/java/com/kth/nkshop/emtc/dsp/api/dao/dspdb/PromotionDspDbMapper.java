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

package com.kth.nkshop.emtc.dsp.api.dao.dspdb;

import java.util.List;

import javax.validation.constraints.NotEmpty;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.dsp.promotion.CardInterestFreeRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardInterestFreeSVO;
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
import com.kth.nkshop.emtc.domain.dsp.promotion.ProductPromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 3. 18.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 3. 18.    JoHyunChul        최초작성
 *      </pre>
 */

@Repository
@Mapper
public interface PromotionDspDbMapper {
	
    PromotionTargetRVO getPromotionTarget(PromotionTargetSVO targetSvo);
    PromotionRVO getPromotionDesc(PromotionSVO promotionSvo);
    List<PromotionRVO> getPromotion(PromotionSVO promotionSvo);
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
     * 출석체크 일수 조회
     * @author goldfish
     * @since 2019. 7. 18.
     * @param svo
     * @return
     */
    List<Integer> getAttendenceDateList(EntryCustomerSaveSVO svo);
    
    /**
     * 이벤트 기간 조회
     * @author goldfish
     * @since 2019. 7. 18.
     * @param svo
     * @return
     */
    int getDateAbleEntryEvent(EventValidationSVO svo);
    
    /**
     * 이벤트 응모 조건 검증용 프로모션 정보 단건 조회
     * @author goldfish
     * @since 2019. 9. 9.
     * @param svo
     * @return
     */
    PromotionRVO getPromotionInfo(EventValidationSVO svo);
    
    /**
     * 이벤트 응모 조건 검증용 적용고객 조회
     * @author goldfish
     * @since 2019. 9. 9.
     * @param svo
     * @return
     */
    List<String> getEventApplicationCustomer(EventValidationSVO svo);
    
    /**
     * 임직원 구간할인정보 리스트 조회
     * 
     * @author mega
     * @since 2019. 10. 22.
     * @param svo
     * @return
     */
    List<ExempSectionDiscountRVO> getExempDiscountInfoList(ExempSectionDiscountSVO svo);

    /**
     * 프로모션 한정 수량 조회
     * @author Andrew Kim
     * @since 2021. 06. 16
     * @param intgEventId
     * @return
     */
    int getEventRmQty(String intgEventId);

    /**
     * 카드사별 무이자 할부 기간 조회
     * @return
     */
    List<CardInterestFreeRVO> getInterestFreeOfEachCardList(CardInterestFreeSVO svo);
}
