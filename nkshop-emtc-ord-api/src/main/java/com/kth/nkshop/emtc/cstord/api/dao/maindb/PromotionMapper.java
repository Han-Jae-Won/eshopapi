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

package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.AttnEventSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerResultRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryPromotionCustomerSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GiftPromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.HaveCouponRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.OfferRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionOrdPmtAcpXSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionOrderRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionOrderSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionPgmRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionPgmSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideNstPointSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvidePointSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderPointSaveRVO;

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
 *      </pre>
 */

@Mapper
@Repository
public interface PromotionMapper {
    CouponRVO getCoupon(String cpnId);
    int insertProvideCoupon(CouponSaveSVO saveSvo);
    int checkIsEntryPromotion(EntryCustomerSaveSVO svo);
    int entryPromotion(EntryCustomerSaveSVO svo);
    /**
     * @param iseCstId
     * @return
     */
    List<HaveCouponRVO> getHaveCoupon(String iseCstId);
    /**
     * @param svo
     * @return
     */
    List<CouponRVO> selectGradeBenefitCouponList(GradeBenefitSVO svo);
    /**
     * @param svo
     * @return
     */
    List<OfferRVO> selectGradeBenefitSavePointList(GradeBenefitSVO svo);
    /**
     * @param svo
     * @return
     */
    List<HaveCouponRVO> hasCoupon(ProvideCouponSVO svo);
    
    PromotionTargetRVO getPromotionTarget(PromotionTargetSVO svo);
    List<CouponRVO> getDownloadCouponList(PromotionSVO promotionSvo);
    List<CouponRVO> getGdasPromotionList(PromotionSVO promotionSvo);
    void insertOrdPmtAcpX(PromotionOrdPmtAcpXSVO ordPmtAcpXSVO);
    List<String> getSaleMediaType(String prdId);
    /**
     * 이벤트 시작일/종료일/한정여부/한정수량/임직원여부 조회
     * @param intgEventId
     * @return
     */
    //CouponRVO getEventInfo(String intgEventId);
    CouponRVO getEventInfo(EventValidationSVO svo);
    /**
     * 이벤트 잔여수량 조회
     * @param intgEventId
     * @return
     */
    int getMktEventRmQty(String intgEventId);
    /**
     * 이벤트 잔여수량 수정
     * @param intgEventId
     * @return
     */
    int updateMktEventRmQty(String intgEventId);
    
    /**
     * 적립금 내역 확인
     * @param ProvidePointSVO
     * @return
     */
    List<HaveCouponRVO> hasPointList(ProvidePointSVO providePointSVO);
    
    /**
     * 오퍼 정보 가져오기
     * @param intgEventId
     * @return
     */
    OrderPointSaveRVO selectOferInfo(String intgEventId);
    
    /**
     * 오퍼 정보 가져오기(프로모션 우선 순위 기준)
     * @param intgEventId
     * @return
     */
    OrderPointSaveRVO selectOferInfoWithIntgEventIds(@Param("intgEventIds")List<String> intgEventIds);
    
    /**
     * 오퍼 정보 가져오기
     * @param intgEventId
     * @return
     */
    List<OrderPointSaveRVO> selectOferInfoList(@Param("intgEventIdList")List<String> intgEventIdList);
    
    /**
     * 적립금부여사용 저장.
     * @param orderPointSaveRVO
     * @return
     */
    int insertSavePointDetail(OrderPointSaveRVO orderPointSaveRVO);
    
    /**
     * 이벤트 시작일/종료일/한정여부/한정수량/임직원여부 조회
     * @param eventValidationSVO
     * @return
     */
    List<CouponRVO> getEventInfoWithoutId(EventValidationSVO eventValidationSVO);
    
	int insertAttendInfo(AttnEventSVO svo);
	
	int getAcmlAttnCnt(AttnEventSVO svo);

	void updateEventRmQty(String intgEventId);

    /**
     * 등급 프로모션의 쿠폰ID 및 쿠폰 다운로드 여부 체크
     * @param cstGdTpCd
     * 		  cstId
     *        intgEventIdList
     * @return
     */
    List<CouponRVO> getGradeCouponEventInfo(@Param("cstGdTpCd") String cstGdTpCd, @Param("cstId") String cstId, @Param("intgEventIdList") List<String> intgEventIdList);

    /**
     * 복수 쿠폰 목록 가져오기 2021-06-08 by Andrew Kim
     * @param paramMap
     * @return
     */
    List<Map<String, Object>> getMultiCoupon(Map<String, Object> paramMap);

    /**
     * 임직원 여부 조회 처리 추가 2021-06-15 by Andrew Kim
     * @param cstId
     * @return
     */
    int getEmYn(Map<String, Object> paramMap);
    
    /**
     * @Method checkProvideNstPoint  
     * @Author boseong.hwang
     * @Desc 엔스테이션 적립금 지급 중복 체크
     * @param nstKey
     * @return
     */
    int checkProvideNstPoint(String nstKey);
    
    /**
     * @Method insertNstPoint  
     * @Author boseong.hwang
     * @Desc 엔스테이션 적립금 수신 이력 저장
     * @param svo
     */
    void insertNstPointHistory(ProvideNstPointSVO svo);

    /**
     * @Method chkAllianceMktYn
     * @Author Andrew Kim
     * @Date 2022-03-21
     * @Desc 제휴 마케팅 확인
     * @return
     */
    List<Map<String, Object>> chkAllianceMktYn();
    
    /**
     * 알파페이 프로모션 응모 등록(일 1회한정)
     * 
     * @param 
     * @return 
     * @exception
     */
    int insertAlphaPayEntryPromotion(EntryCustomerSaveSVO svo);
    
    /**
     * 응모프로모션 당첨자 조회
     * 
     * @param 
     * @return 
     * @exception
     */
    List<EntryCustomerResultRVO> selectEntryWinnerResultList(EntryPromotionCustomerSVO svo);
    
    /**
     * 오늘날짜의 응모프로모션ID조회
     * 
     * @param 
     * @return 
     * @exception
     */
    String selectFindPromotionId(@Param("intgEventIdList") List<String> intgEventIdList);

    int getBzetRegYn(Map<String, Object> paramMap);

    Map<String, Object> getBzetInfo(Map<String, Object> paramMap);

    int insertBzetCstInfo(Map<String, Object> insertMap);

    /**
     * KSHOPSR-7670 상품평 프로모션 조회
     *
     * @param
     * @return
     * @exception
     */
    GoodsAssessmentRVO getGoodsAssessment(EventValidationSVO svo);
    
    PromotionOrderRVO getEvtOrderInfo(PromotionOrderSVO svo);
    
    /**
     * 사은품, 추가구성품 프로모션 조회
     * 
     * @return
     */
    List<GiftPromotionRVO> selectGiftPromotion(PromotionSVO promotionSvo);
    
    /**
     * 고객혜택 등급 이벤트ID 조회
     * 
     * @return
     */
    List<String> selectGradeEventId(String IntgEventThmId);
    
    /**
     * 자동지급 등급 쿠폰 조회
     * 
     * @return
     */
    List<ProvideCouponSVO> selectGradeCouponList(ProvideCouponSVO provideCouponSvo);
    
    /**
     * PGM관련(기대평,라이브톡) 이벤트ID 조회
     * 
     * @return
     */
    List<PromotionPgmRVO> selectPgmPromtion(PromotionPgmSVO svo);
    
    /**
     * 프로모션ID에 속한 쿠폰ID인지 확인 
     * @param svo
     * @return
     */
    int selectExistPromotionCpn(ProvideCouponSVO svo);
}
