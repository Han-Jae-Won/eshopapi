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

package com.kth.nkshop.emtc.dsp.api.service.impl;

import static com.kth.nkshop.emc.common.util.CodeConstants.*;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.MonthDay;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotEmpty;

import com.kth.nkshop.emc.common.annotation.IntegrityConstraint;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.common.TransactionSVO;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.TransactionMapper;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.dsp.event.AttendenceEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.AttnEventSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CalendarEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardInterestFreeRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardInterestFreeSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardKBPromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveRVO;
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
import com.kth.nkshop.emtc.domain.dsp.promotion.PackProductComponentRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProductPromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionCntbtnRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionCntbtnSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionGiveAwayRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionWinnerChkRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionWinnerChkSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvidePointSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideRandomCpnRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideRandomCpnSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerTargetRVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.PromotionDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.PromotionMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.ProductService;
import com.kth.nkshop.emtc.dsp.api.service.PromotionService;
/**
 * 프로모션 서비스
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

@Service
public class PromotionServiceImpl implements PromotionService {
    private static final Logger LOG = LoggerFactory.getLogger(PromotionServiceImpl.class);
    
    private static final String OFR_CLS_CLSF_GIFT			= "10"; // 사은품
    private static final String OFR_CLS_CLSF_PN				= "20"; // 적립금
    private static final String OFR_CLS_CLSF_PC_DSN			= "30"; // 가격할인
    private static final String OFR_CLS_CLSF_PC_DPL_DSN		= "40"; // 가격중복할인
    private static final String OFR_CLS_CLSF_CPN_DSN		= "50"; // 쿠폰
    private static final String OFR_CLS_CLSF_GIVEAWAY  = "60";    // 경품 
    private static final String OFR_CLS_CLSF_LUMP_SUM_DSN	= "70"; // 일시불할인
    private static final String OFR_CLS_CLSF_ARS_DSN		= "80"; // ARS할인
    private static final String OFR_CLS_CLSF_ADD_COMP		= "90"; // 추가구성품
    
    private static final String KT15_EVENT_ID = "299912316000M";    // kt15요금제 프로모션 번호
    private static final String EXEMP_EVENT_ID = "299912319000M";    // 임직원할인 프로모션 번호
    
    @Autowired
    ProductService productService;
    
    @Autowired
    PromotionMainDbMapper mainDbMapper;
    
    @Autowired
    PromotionDspDbMapper dspDbMapper;

    // 랜덤 쿠폰 할인율별 수량
	@Value("${cpn.90.cnt}")
	private String cpn90Cnt;

	@Value("${cpn.50.cnt}")
	private String cpn50Cnt;

	@Value("${cpn.25.cnt}")
	private String cpn25Cnt;

	@Value("${cpn.10.cnt}")
	private String cpn10Cnt;

	@Value("${cpn.5.cnt}")
	private String cpn5Cnt;

	/**
     * 주문매체코드 값 확인
     * 
     * @author mega
     * @since 2019. 8. 1.
     * @param targetSvo
     */
	private void setOrdMdaTpCd(PromotionTargetSVO targetSvo) {
		if ( StringUtils.isNotEmpty(targetSvo.getOrdMdaTpCd()) ) {
			return;
		}
		switch (targetSvo.getSlMdaTpCd()) {
			case SL_MDA_TP_CD_61:
				targetSvo.setOrdMdaTpCd(ORD_MDA_CD_WEB);
				break;
			case SL_MDA_TP_CD_65:
				targetSvo.setOrdMdaTpCd(ORD_MDA_CD_MOB);
				break;
			default:
				targetSvo.setOrdMdaTpCd(ORD_MDA_CD_WEB);
		}
	}
	
	/**
	 * 무이자할부정보 세팅
	 * 
	 * @author mega
	 * @since 2019. 8. 28.
	 * @param targetRvo
	 */
	private void setInftInttInfo(PromotionTargetRVO targetRvo) {
		// 기본 무이자 정보가 존재 할수 있기 떄문에 단기무이자에 대한 체크 제거
		/* if (!YN_Y.equals(targetRvo.getIntfInttUseYn())) {
			return;
		}*/
		CardInterestFreeSVO svo = new CardInterestFreeSVO();
		svo.setCardIntfInttMmsCnn(targetRvo.getIntfInttMms());
		List<CardInterestFreeRVO> cardInterestFreeList = dspDbMapper.getInterestFreeOfEachCardList(svo);
		if (cardInterestFreeList != null && !CollectionUtils.isEmpty(cardInterestFreeList)) {
			targetRvo.setCardInterestFreeList(cardInterestFreeList);
		}
	}
	
     /** 
     * @see com.kth.nkshop.emtc.dsp.api.service.PromotionService#getApplyPromotionList(com.kth.nkshop.emtc.domain.dsp.promotion.PromotionSVO)
     */
    @Override
    public PromotionResponse getApplyPromotionList(PromotionTargetSVO targetSvo) throws RestException {
        PromotionResponse response = new PromotionResponse();
        
        // 주문매체코드 확인
        setOrdMdaTpCd(targetSvo);
        // 판매매체코드 확인
        String orgSlMdaTpCd = targetSvo.getSlMdaTpCd();
        String slMdaTpCd = productService.getApplySaleMediaType(targetSvo.getPrdId(), targetSvo.getSlMdaTpCd());
        targetSvo.setSlMdaTpCd(slMdaTpCd);
        
        // 통합행사대상값 세팅
        PromotionTargetRVO targetRvo = dspDbMapper.getPromotionTarget(targetSvo);
        if(null == targetRvo) {
            return null;
        }
        response.setTargetRvo(targetRvo);
        
        //판매매체코드 원복
        targetSvo.setSlMdaTpCd(orgSlMdaTpCd);
        
        if (!PRD_SP_TP_CD_10.equals(targetRvo.getPrdSpTpCd())) {
            // 무이자할부정보 세팅
            setInftInttInfo(targetRvo);
            
        	// 1-1. 기본가격할인액(ARS할인)
        	PromotionRVO arsDiscount = this.getArsDiscountPromotion(targetSvo, targetRvo);
        	response.setArsDiscount(arsDiscount);
        	
        	// 1-2. 기본가격할인액(일시불할인)
        	PromotionRVO lumpSumDiscount = this.getLumpSumDiscountPromotion(targetSvo, targetRvo, arsDiscount);
        	response.setLumpSumDiscount(lumpSumDiscount);
        	
        	// 2. 상품별가격할인액(가격할인)
        	PromotionRVO discountPrice = this.getDiscountPricePromotion(targetRvo, new PromotionSVO(targetSvo, targetRvo), arsDiscount, lumpSumDiscount);
        	response.setDiscountPrice(discountPrice);
        	
        	// 3. 상품별중복가격할인액
        	PromotionRVO duplicateDiscountPrice = this.getDuplicateDiscountPricePromotion(targetRvo, new PromotionSVO(targetSvo, targetRvo), arsDiscount, lumpSumDiscount, discountPrice);
        	response.setDuplicateDiscountPrice(duplicateDiscountPrice);
        	
        	// 4. 상품별 쿠폰할인액(다운로드가능 쿠폰)
        	this.getDownloadCouponList(response, targetRvo, new PromotionSVO(targetSvo, targetRvo), arsDiscount, lumpSumDiscount, discountPrice, duplicateDiscountPrice);
        	
        	// 5. 카드제휴추가할인 : CardDiscountList(카드즉시할인 OR 카드청구할인), CardLongTermInterestFeeList(카드장기무이자)
        	this.getCardDiscountList(response, targetSvo, targetRvo);
        	
        	// 6-1. 적립금
        	this.getSavePointPromotionList(response, targetRvo, new PromotionSVO(targetSvo, targetRvo), arsDiscount, lumpSumDiscount, discountPrice, duplicateDiscountPrice);
        	
        	// 7. 상품평작성 프로모션 여부
        	response.setExistGdasPromotionYn(this.isExistGdasPromotion(new PromotionSVO(targetSvo, targetRvo)));
        }
        // 6-2. 사은품
        this.getGiftPromotionList(response, targetSvo, targetRvo);
        // 6-3. 추가구성품
        this.getAddComponentsList(response, targetSvo, targetRvo);
        
        return response;
    }
    
    /** 
     * KSHOPSR-2466 장바구니 진입 시 속도 개선
     * 장바구니 전용으로 기존 주문서와 같은 프로모션 로직을 장바구니에 필요한 로직만 남기고 삭제 함
     * 추후 금액이 맞지 않는 경우가 생긴다면 삭제한 로직 살펴본후 변경이 필요 할수 있음
     * 삭제 - 무이자할부정보, 상품별 쿠폰할인액(다운로드가능 쿠폰), 적립금, 상품평작성 프로모션 여부, 사은품, 추가구성품
     */
//    @Override
//    public PromotionResponse getApplyPromotionListForBasket(PromotionTargetSVO targetSvo) throws RestException {
//        PromotionResponse response = new PromotionResponse();
//        
//        // 주문매체코드 확인
//        setOrdMdaTpCd(targetSvo);
//        // 판매매체코드 확인
//        String orgSlMdaTpCd = targetSvo.getSlMdaTpCd();
//        String slMdaTpCd = productService.getApplySaleMediaType(targetSvo.getPrdId(), targetSvo.getSlMdaTpCd());
//        targetSvo.setSlMdaTpCd(slMdaTpCd);
//        
//        // 통합행사대상값 세팅
//        PromotionTargetRVO targetRvo = dspDbMapper.getPromotionTarget(targetSvo);
//        if(null == targetRvo) {
//            return null;
//        }
//        response.setTargetRvo(targetRvo);
//        
//        //판매매체코드 원복
//        targetSvo.setSlMdaTpCd(orgSlMdaTpCd);
//        
//        if (!PRD_SP_TP_CD_10.equals(targetRvo.getPrdSpTpCd())) {
//            
//            // 1-1. 기본가격할인액(ARS할인)
//            PromotionRVO arsDiscount = this.getArsDiscountPromotion(targetSvo, targetRvo);
//            response.setArsDiscount(arsDiscount);
//            
//            // 1-2. 기본가격할인액(일시불할인)
//            PromotionRVO lumpSumDiscount = this.getLumpSumDiscountPromotion(targetSvo, targetRvo, arsDiscount);
//            response.setLumpSumDiscount(lumpSumDiscount);
//            
//            // 2. 상품별가격할인액(가격할인)
//            PromotionRVO discountPrice = this.getDiscountPricePromotion(targetRvo, new PromotionSVO(targetSvo, targetRvo), arsDiscount, lumpSumDiscount);
//            response.setDiscountPrice(discountPrice);
//            
//            // 3. 상품별중복가격할인액
//            PromotionRVO duplicateDiscountPrice = this.getDuplicateDiscountPricePromotion(targetRvo, new PromotionSVO(targetSvo, targetRvo), arsDiscount, lumpSumDiscount, discountPrice);
//            response.setDuplicateDiscountPrice(duplicateDiscountPrice);
//            
//            // 5. 카드제휴추가할인 : CardDiscountList(카드즉시할인 OR 카드청구할인), CardLongTermInterestFeeList(카드장기무이자)
//            this.getCardDiscountList(response, targetSvo, targetRvo);
//            
//        }
//        
//        return response;
//    }

    /**
     * 상품평작성 프로모션 여부
     * 
     * @param promotionSVO
     * @return
     */
    private String isExistGdasPromotion(PromotionSVO promotionSvo) {
    	String result = YN_N;
        promotionSvo.setBhvrTpCd(BHVR_TP_CD_10);  // 행동구분코드 : 상품구매
        List<String> bhvrDtlTpCd = new ArrayList<>();
        bhvrDtlTpCd.add(BHVR_TP_DTL_CD_20);
        bhvrDtlTpCd.add(BHVR_TP_DTL_CD_21);
        bhvrDtlTpCd.add(BHVR_TP_DTL_CD_32);
        promotionSvo.setBhvrTpDtlCd(bhvrDtlTpCd);
        setMdaCds(promotionSvo);
        
        List<PromotionRVO> promotionList = dspDbMapper.getPromotion(promotionSvo);
        if (promotionList != null && promotionList.size() > 0) {
        	result = YN_Y;
        }
        return result;
    }
    
    /**
     * 노출매체 Setting
     * 
     * @author mega
     * @since 2019. 10. 13.
     * @param promotionSvo
     */
    private void setMdaCds(PromotionSVO promotionSvo) {
    	if (StringUtils.isNotEmpty(promotionSvo.getMdaCd())) {
    		promotionSvo.setMdaCds(new String[] {promotionSvo.getMdaCd()});
    		return;
    	}
    	if (StringUtils.isEmpty(promotionSvo.getDeviceType())) {
        	promotionSvo.setMdaCds(new String[] {
        			"EC01", // EC
        			"MC01", // 모바일웹
        			"MC04", // 안드로이드앱
        			"MC06", // iOS앱
        			"M001"  // 모바일Web
        	});
        	return;
    	}
		switch(promotionSvo.getDeviceType()) {
			case CodeConstants.EC:
				promotionSvo.setMdaCds(new String[] {
						"EC01" // EC
				});
				break;
			case CodeConstants.MC:
				promotionSvo.setMdaCds(new String[] {
						"MC01", // 모바일웹
						"M001", // 모바일Web
				});
				break;
			case CodeConstants.IOS:
				promotionSvo.setMdaCds(new String[] {
						"MC06"  // iOS앱
				});
				break;
			case CodeConstants.ANDROID:
				promotionSvo.setMdaCds(new String[] {
						"MC04"  // 안드로이드앱
				});
				break;
			default:
				break;
		}
    }    

    /**
     * @param targetRvo
     * @param promotionSvo
     * @return
     */
    private PromotionRVO getArsDiscountPromotion(PromotionTargetSVO targetSvo, PromotionTargetRVO targetRvo) {
    	
    	PromotionRVO resultRvo = null;
    	if(YN_N.equals(targetSvo.getArsDsnYn())) {
    		return resultRvo;
    	}
    	PromotionSVO promotionSvo = new PromotionSVO(targetSvo, targetRvo);
        promotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);  // 통합행사구분코드 : 프로모션
        promotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);  // 행사혜택제공구분코드 : 일반
        promotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_10);  // 오퍼제공방식구분코드 : 시스템자동
        promotionSvo.setOfrPrvsPntmTpCd(OFR_PRVS_PNTM_TP_CD_11);  // 오퍼제공시점구분코드 : 상품확인시
        promotionSvo.setBhvrTpCd(BHVR_TP_CD_10);  // 행동구분코드 : 상품구매
        promotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);  // 행사대상구분코드 : 상품별
        promotionSvo.setAllCardEventTpCd(ALL_CARD_EVENT_TP_CD_90); // 제휴카드행사구분코드 : 미선택
        promotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_ARS_DSN);  // 오퍼분류유형코드 : ARS할인
        setMdaCds(promotionSvo);
        
        resultRvo = dspDbMapper.getPromotionDesc(promotionSvo);
        
        BigDecimal basePrice = targetRvo.getSlPc();
        if (resultRvo != null && targetRvo.getArsDsnAmt() != null) {
            basePrice = basePrice.subtract(targetRvo.getArsDsnAmt());
            resultRvo.setApplyPromotionPrice(basePrice);
            resultRvo.setShopBrnAmt(targetRvo.getShopArsDsnAmt());
            resultRvo.setDlrBrnAmt(targetRvo.getDlrArsDsnAmt());
            resultRvo.setOfrAmt(targetRvo.getArsDsnAmt());
        }
        return resultRvo;
    }

    /**
     * @param targetRvo
     * @param promotionSvo
     * @return
     */
    private PromotionRVO getLumpSumDiscountPromotion(PromotionTargetSVO targetSvo, PromotionTargetRVO targetRvo, PromotionRVO prePromotionRvo) {
        
    	PromotionRVO resultRvo = null;
        if (YN_Y.equals(targetRvo.getLmsmDsnImpssYn()) || YN_N.equals(targetSvo.getLmsmDsnYn())) {
        	return resultRvo;
        }
        
        PromotionSVO promotionSvo = new PromotionSVO(targetSvo, targetRvo);
        promotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);  // 통합행사구분코드 : 프로모션
        promotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);  // 행사혜택제공구분코드 : 일반
        promotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_10);  // 오퍼제공방식구분코드 : 시스템자동
        promotionSvo.setOfrPrvsPntmTpCd(OFR_PRVS_PNTM_TP_CD_20);  // 오퍼제공시점구분코드 : 결제시
        promotionSvo.setBhvrTpCd(BHVR_TP_CD_10);  // 행동구분코드 : 상품구매
        promotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);  // 행사대상구분코드 : 상품별
        promotionSvo.setAllCardEventTpCd(ALL_CARD_EVENT_TP_CD_90); // 제휴카드행사구분코드 : 미선택
        promotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_LUMP_SUM_DSN);  // 오퍼분류유형코드 : 일시불할인
        setMdaCds(promotionSvo);
        
        resultRvo = dspDbMapper.getPromotionDesc(promotionSvo);
        
        if (resultRvo != null) {
        	BigDecimal basePrice = targetRvo.getSlPc();
        	if (prePromotionRvo != null) {
        		basePrice = prePromotionRvo.getApplyPromotionPrice();
        	}
        	if (targetRvo.getLmsmDsnAmt() != null) {
        		basePrice = basePrice.subtract(targetRvo.getLmsmDsnAmt());
        		resultRvo.setShopBrnAmt(targetRvo.getShopLmsmDsnAmt());
        		resultRvo.setDlrBrnAmt(targetRvo.getDlrLmsmDsnAmt());
        		resultRvo.setOfrAmt(targetRvo.getLmsmDsnAmt());
        	}
            resultRvo.setApplyPromotionPrice(basePrice);
        }
        
        return resultRvo;
    }

    /**
     * 상품별 가격할인액 조회
     * 
     * @author mega
     * @since 2019. 7. 29.
     * @param targetRvo
     * @param promotionSvo
     * @param arsDiscount
     * @param lumpSumDiscount
     * @return PromotionRVO
     * @throws RestException
     */
	private PromotionRVO getDiscountPricePromotion(PromotionTargetRVO targetRvo, PromotionSVO promotionSvo,
			PromotionRVO arsDiscount, PromotionRVO lumpSumDiscount) throws RestException {
		
		PromotionRVO resultRvo = null;
        if(YN_Y.equals(targetRvo.getPcDsnImpssYn())) {
            return resultRvo;
        }
        promotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);  // 통합행사구분코드 : 프로모션
        promotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);  // 행사혜택제공구분코드 : 일반
        promotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_10);  // 오퍼제공방식구분코드 : 시스템자동
        promotionSvo.setOfrPrvsPntmTpCd(OFR_PRVS_PNTM_TP_CD_11);  // 오퍼제공시점구분코드 : 상품확인시
        promotionSvo.setBhvrTpCd(BHVR_TP_CD_10);  // 행동구분코드 : 상품구매
        promotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);  // 행사대상구분코드 : 상품별
        promotionSvo.setAllCardEventTpCd(ALL_CARD_EVENT_TP_CD_90); // 제휴카드행사구분코드 : 미선택
        promotionSvo.setApStdTpCd(AP_STD_TP_CD_10);  // 적용기준구분코드 : 단일상품별
        promotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_PC_DSN);  // 오퍼분류유형코드 : 가격할인
        promotionSvo.setKt15EventId(KT15_EVENT_ID); // kt15요금제 프로모션 번호
        promotionSvo.setExempEventId(EXEMP_EVENT_ID); // 임직원할인 프로모션 번호
        setMdaCds(promotionSvo);
        
        // 가격할인 프로모션 조회
        List<PromotionRVO> promotionList = dspDbMapper.getPromotion(promotionSvo);
        if(promotionList.size() == 0) {
            return null;
        }
        
        BigDecimal basePrice = targetRvo.getSlPc();
        if(null != lumpSumDiscount) {
        	basePrice = lumpSumDiscount.getApplyPromotionPrice();
        } else if(null != arsDiscount) {
        	basePrice = arsDiscount.getApplyPromotionPrice();
        }

		// 우선순위별 정렬: 임직원 -> KT15 -> 등급 -> 나머지
		promotionList.sort((p1, p2) -> {
		    int priority1 = getPromotionPriority(p1.getIntgEventId(), p1.getEventApCstTpCd());
		    int priority2 = getPromotionPriority(p2.getIntgEventId(), p2.getEventApCstTpCd());
		    return Integer.compare(priority1, priority2);
		});

        for (PromotionRVO promotion : promotionList) {
            if(!FEE_RT_AMNT_TP_CD_1.equals(promotion.getFeeRtAmntTpCd()) && !FEE_RT_AMNT_TP_CD_2.equals(promotion.getFeeRtAmntTpCd())) {
            	continue;
            }

			// 임직원 할인
            if ( EXEMP_EVENT_ID.equals(promotion.getIntgEventId()) ) {
                resultRvo = exempSectionDiscount(targetRvo, basePrice, resultRvo, promotion);
                continue;
            }

            BigDecimal discountPrice = promotion.getOfrAmt();
            if (FEE_RT_AMNT_TP_CD_2.equals(promotion.getFeeRtAmntTpCd())) {
            	discountPrice = basePrice.multiply(promotion.getOfrAmt()).divide(new BigDecimal(100), -1, BigDecimal.ROUND_DOWN);
				// 최대할인금액 제한 적용 (KT15 요금제는 예외)
            	if(!KT15_EVENT_ID.equals(promotion.getIntgEventId()) && discountPrice.compareTo(promotion.getMaxDsnAmt()) == 1
            			&& promotion.getMaxDsnAmt().compareTo(new BigDecimal(0)) == 1) {
            		discountPrice = promotion.getMaxDsnAmt();
            	}
            }
            promotion.setApplyPromotionPrice(basePrice);
            if (discountPrice != null) {
            	promotion.setApplyPromotionPrice(basePrice.subtract(discountPrice));
            }

			// 마진율 확인
            if ( !this.checkMarginRate(targetRvo, promotion) ) {
            	continue;
            }
			if (resultRvo == null || (resultRvo != null
					&& resultRvo.getApplyPromotionPrice().compareTo(promotion.getApplyPromotionPrice()) == 1)) {
				resultRvo = promotion;
			}
        }
        
        if ( resultRvo != null ) {
        	if (lumpSumDiscount != null) {
        		resultRvo.setPreIntgEventId(lumpSumDiscount.getIntgEventId());
        		resultRvo.setPreOfrSeq(lumpSumDiscount.getOfrSeq());
        	}
        	else if (arsDiscount != null) {
        		resultRvo.setPreIntgEventId(arsDiscount.getIntgEventId());
        		resultRvo.setPreOfrSeq(arsDiscount.getOfrSeq());
        	}

			// 할인 타입별 프로모션명 설정
			String discountPromotionNm = getDiscountPromotionName(resultRvo.getIntgEventId(), resultRvo.getEventApCstTpCd());
			resultRvo.setDiscountPromotionNm(discountPromotionNm);

			// 등급할인인 경우 추가 정보 설정
			if (EVENT_AP_CST_TP_CD_20.equals(resultRvo.getEventApCstTpCd())) {
				setGradeDiscountInfo(resultRvo, basePrice, promotionSvo.getCstGdTpCd());
			}
        }
        
        return resultRvo;
    }

	private int getPromotionPriority(String eventId, String eventApCstTpCd) {
	    if (EXEMP_EVENT_ID.equals(eventId) || EVENT_AP_CST_TP_CD_30.equals(eventApCstTpCd)) return 1;        // 임직원 최우선
	    if (KT15_EVENT_ID.equals(eventId)) return 2;         // KT15 두번째
	    if (EVENT_AP_CST_TP_CD_20.equals(eventApCstTpCd)) return 3;           // 등급할인 세번째
	    return 4;                                             // 나머지 마지막
	}

	private String getDiscountPromotionName(String eventId, String eventApCstTpCd) {
		if (EXEMP_EVENT_ID.equals(eventId) || EVENT_AP_CST_TP_CD_30.equals(eventApCstTpCd)) {
			return "임직원 할인";
		}
		if (KT15_EVENT_ID.equals(eventId)) {
			return "KT 요금제 할인";
		}
		if (EVENT_AP_CST_TP_CD_20.equals(eventApCstTpCd)) {
			return "회원 등급 혜택";
		}
		return "가격 할인";
	}

	private void setGradeDiscountInfo(PromotionRVO resultRvo, BigDecimal basePrice, String cstGdTpCd) {
		// 할인금액 계산
		BigDecimal discountAmount = basePrice.subtract(resultRvo.getApplyPromotionPrice());

		// 등급명 설정
		String gradeName = getGradeName(cstGdTpCd);

		// 할인율 설정 (퍼센트 타입인 경우)
		BigDecimal discountRate = null;
		if (FEE_RT_AMNT_TP_CD_2.equals(resultRvo.getFeeRtAmntTpCd())) {
			discountRate = resultRvo.getOfrAmt(); // 이미 퍼센트 값
		}

		resultRvo.setGradeName(gradeName);           // 등급명 (VIP, VVIP 등)
		resultRvo.setGradeDiscountRate(discountRate); // 할인율 (5% 등)
		resultRvo.setGradeDiscountAmount(discountAmount); // 할인금액 (1,600원 등)
	}

	private String getGradeName(String eventId) {
		switch (eventId) {
			case CST_GD_TP_CD_VVIP: return "VVIP";
			case CST_GD_TP_CD_VIP: return "VIP";
			case CST_GD_TP_CD_GOLD: return "GOLD";
			case CST_GD_TP_CD_SILVER: return "SILVER";
			case CST_GD_TP_CD_WELCOME: return "WELCOME";
			default: return "회원";
		}
	}

	/**
	 * 임직원 구간할인 설정
	 * 
	 * @author mega
	 * @since 2019. 7. 29.
	 * @param targetRvo
	 * @param basePrice
	 * @param resultRvo
	 * @param promotion
	 * @return
	 */
	private PromotionRVO exempSectionDiscount(PromotionTargetRVO targetRvo, BigDecimal basePrice,
			PromotionRVO promRvo, PromotionRVO promotion) {
		
		PromotionRVO resultRvo = null;
		if (promRvo != null) {
			resultRvo = new PromotionRVO();
			try {
				BeanUtils.copyProperties(resultRvo, promRvo);
			}
			catch (Exception e) {
				LOG.error(e.getMessage(), e);
				return promRvo;
			}
		}
		
		if (targetRvo == null) {
			return resultRvo;
		}
		// 판매가격 - 판매부가세
		BigDecimal salePrice = basePrice;
//		if (targetRvo.getSlVatAmt() != null) {
//			salePrice = basePrice.subtract(targetRvo.getSlVatAmt());
//		}
		// 매입가격 - 매입부가세
		BigDecimal buyPrice = targetRvo.getPrsPc();
//		if (targetRvo.getPrsVatAmt() != null) {
//			buyPrice = targetRvo.getPrsPc().subtract(targetRvo.getPrsVatAmt());
//		}
		
		if ( salePrice.compareTo(new BigDecimal(0)) < 1 ) {
			return resultRvo;
		}
		BigDecimal marginRate = (salePrice.subtract(buyPrice)).divide(salePrice, 4, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal(100));
		
		ExempSectionDiscountSVO exempDsnSvo = new ExempSectionDiscountSVO();
		exempDsnSvo.setBsnsGrpCd("000"); // 기업그룹코드(000: KT)
		exempDsnSvo.setBsnsCd("010"); // 기업코드(010: KTH)
		
		List<ExempSectionDiscountRVO> exempDsnList = dspDbMapper.getExempDiscountInfoList(exempDsnSvo);
		
		BigDecimal exempDiscountRt = new BigDecimal(0);
		BigDecimal discountPrice = null;
		for (ExempSectionDiscountRVO dRvo : exempDsnList) {
			if (dRvo.getPrdBgnMagnRt().compareTo(marginRate) <= 0 && dRvo.getPrdClMagnRt().compareTo(marginRate) >= 0) {
				exempDiscountRt = dRvo.getDsnRt();
				LOG.debug("marginRate: {}, min: {}, max: {}, rt: {}", marginRate, dRvo.getPrdBgnMagnRt(), dRvo.getPrdClMagnRt(), dRvo.getDsnRt());
				break;
			}
		}
		
		if (exempDiscountRt != null) {
			discountPrice = basePrice.multiply(exempDiscountRt).divide(new BigDecimal(100), -1, BigDecimal.ROUND_DOWN);
		}
		promotion.setOfrAmt(exempDiscountRt);
		promotion.setFeeRtAmntTpCd(FEE_RT_AMNT_TP_CD_2);
		promotion.setApplyPromotionPrice(basePrice);
		if (discountPrice != null) {
			promotion.setApplyPromotionPrice(basePrice.subtract(discountPrice));
		}
		
		if (resultRvo == null || (resultRvo != null
				&& resultRvo.getApplyPromotionPrice().compareTo(promotion.getApplyPromotionPrice()) == 1)) {
			resultRvo = promotion;

			String discountPromotionNm = getDiscountPromotionName(resultRvo.getIntgEventId(), null);
			resultRvo.setDiscountPromotionNm(discountPromotionNm);
		}
		return resultRvo;
	}

    private PromotionRVO getDuplicateDiscountPricePromotion(
            PromotionTargetRVO targetRvo, PromotionSVO promotionSvo, 
            PromotionRVO arsDiscount, PromotionRVO lumpSumDiscount, PromotionRVO preDiscountPrice) throws RestException {
        
        promotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);  // 통합행사구분코드 : 프로모션
        promotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);  // 행사혜택제공구분코드 : 일반
        promotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_10);  // 오퍼제공방식구분코드 : 시스템자동
        promotionSvo.setOfrPrvsPntmTpCd(OFR_PRVS_PNTM_TP_CD_11);  // 오퍼제공시점구분코드 : 상품확인시
        promotionSvo.setBhvrTpCd(BHVR_TP_CD_10);  // 행동구분코드 : 상품구매
        promotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);  // 행사대상구분코드 : 상품별
        promotionSvo.setAllCardEventTpCd(ALL_CARD_EVENT_TP_CD_90); // 제휴카드행사구분코드 : 미선택
        promotionSvo.setApStdTpCd(AP_STD_TP_CD_10);  // 적용기준구분코드 : 단일상품별
        promotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_PC_DPL_DSN);  // 오퍼분류유형코드 : 가격중복할인
        setMdaCds(promotionSvo);
        
        // 가격중복할인 프로모션 조회
        List<PromotionRVO> promotionList = dspDbMapper.getPromotion(promotionSvo);
        if(promotionList.size() == 0) {
            return null;
        }
        
        PromotionRVO resultRvo = null;
        BigDecimal basePrice = targetRvo.getSlPc();
        
        if(preDiscountPrice != null) {
        	basePrice = preDiscountPrice.getApplyPromotionPrice();
        }
        else if (lumpSumDiscount != null) {
            basePrice = lumpSumDiscount.getApplyPromotionPrice();
        }
        else if(arsDiscount != null) {
            basePrice = arsDiscount.getApplyPromotionPrice();
        }
        
        for (PromotionRVO promotion : promotionList) {
        	
        	if(!FEE_RT_AMNT_TP_CD_1.equals(promotion.getFeeRtAmntTpCd()) && !FEE_RT_AMNT_TP_CD_2.equals(promotion.getFeeRtAmntTpCd())) {
        		continue;
        	}
        	
        	BigDecimal discountPrice = promotion.getOfrAmt();
        	if (FEE_RT_AMNT_TP_CD_2.equals(promotion.getFeeRtAmntTpCd())) {
        		discountPrice = basePrice.multiply(promotion.getOfrAmt()).divide(new BigDecimal(100), -1, BigDecimal.ROUND_DOWN);
        		if(discountPrice.compareTo(promotion.getMaxDsnAmt()) == 1 && promotion.getMaxDsnAmt().compareTo(new BigDecimal(0)) == 1) {
        			discountPrice = promotion.getMaxDsnAmt();
        		}
        	}
        	promotion.setApplyPromotionPrice(basePrice.subtract(discountPrice));
        	
        	if ( !this.checkMarginRate(targetRvo, promotion) ) {
        		continue;
        	}
        	if (resultRvo == null || (resultRvo != null
        			&& resultRvo.getApplyPromotionPrice().compareTo(promotion.getApplyPromotionPrice()) == 1)) {
        		resultRvo = new PromotionRVO();
        		try {
        			BeanUtils.copyProperties(resultRvo, promotion);
        		}
        		catch (Exception e) {
        			LOG.error(e.getMessage(), e);
        		}
        	}
        }
        
		if (resultRvo != null ) {
			if (preDiscountPrice != null) {
				resultRvo.setPreIntgEventId(preDiscountPrice.getIntgEventId());
				resultRvo.setPreOfrSeq(preDiscountPrice.getOfrSeq());
			}
			else if (lumpSumDiscount != null) {
				resultRvo.setPreIntgEventId(lumpSumDiscount.getIntgEventId());
				resultRvo.setPreOfrSeq(lumpSumDiscount.getOfrSeq());
			}
			else if (arsDiscount != null) {
				resultRvo.setPreIntgEventId(arsDiscount.getIntgEventId());
				resultRvo.setPreOfrSeq(arsDiscount.getOfrSeq());
			}
		}
		
		return resultRvo;
	}
    
    /**
     * 다운로드쿠폰 리스트 조회
     * 
     * @author mega
     * @since 2019. 9. 8.
     * @param response
     * @param targetRvo
     * @param promotionSvo
     * @param arsDiscount
     * @param lumpSumDiscount
     * @param preDiscountPrice
     * @param duplicateDiscountPrice
     */
    private void getDownloadCouponList(PromotionResponse response, PromotionTargetRVO targetRvo, PromotionSVO promotionSvo,
    		PromotionRVO arsDiscount, PromotionRVO lumpSumDiscount, PromotionRVO preDiscountPrice, PromotionRVO duplicateDiscountPrice) {
        promotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);  // 통합행사구분코드 : 프로모션
        promotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);  // 행사혜택제공구분코드 : 일반
        promotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_20);  // 오퍼제공방식구분코드 : 다운로드
        promotionSvo.setOfrPrvsPntmTpCd(OFR_PRVS_PNTM_TP_CD_11);  // 오퍼제공시점구분코드 : 상품확인시
        promotionSvo.setBhvrTpCd(BHVR_TP_CD_10);  // 행동구분코드 : 상품구매
        promotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);  // 행사대상구분코드 : 상품별
        promotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_CPN_DSN);  // 오퍼분류유형코드 : 쿠폰
        setMdaCds(promotionSvo);
        /**
         * 다운로드 쿠폰 중, 제휴쿠폰은 popup HTML 을 통해서만 제공되도록 수정. 이수정차장 요청
         * [2019-10-22]
         */
        // KSHOPSR-12511 상품상세에서 제휴쿠폰 다운로드 받게 처리
        String uri = null;
        
        try {
        	HttpServletRequest request = CommonUtil.getHttpServletRequest();
        	uri = request.getRequestURI();
        } catch (NullPointerException e) {
        	// 팩상품인경우 오류가 발생함 
            LOG.warn(e.getMessage(), e);
        }
        
        if (StringUtil.isEmpty(uri) || uri.indexOf("/product") < 0) {
        	promotionSvo.setAllCoId("");
        } 
        
        // KSHOPSR-14033 쿠폰 불가 상품 
        if (CodeConstants.YN_Y.equals(targetRvo.getPrdCpnUseImpssYn())) {
        	return;
        }
        
        // 다운로드 쿠폰 조회
        List<CouponRVO> couponList =  dspDbMapper.getDownloadCouponList(promotionSvo);
        List<CouponRVO> resultList = new ArrayList<>();
        
        if (couponList == null || couponList.size() < 1) {
        	return;
        }
        
        BigDecimal basePrice = targetRvo.getSlPc();
        
        if(duplicateDiscountPrice != null) {
        	basePrice = duplicateDiscountPrice.getApplyPromotionPrice();
        }
        else if (preDiscountPrice != null) {
        	basePrice = preDiscountPrice.getApplyPromotionPrice();
        }
        else if (lumpSumDiscount != null) {
            basePrice = lumpSumDiscount.getApplyPromotionPrice();
        }
        else if(arsDiscount != null) {
            basePrice = arsDiscount.getApplyPromotionPrice();
        }
        
        for (CouponRVO cpnRvo : couponList) {
        	if(!FEE_RT_AMNT_TP_CD_1.equals(cpnRvo.getFeeRtAmntTpCd()) && !FEE_RT_AMNT_TP_CD_2.equals(cpnRvo.getFeeRtAmntTpCd())) {
        		continue;
        	}
        	
        	// 상품상세에서 다운로드 받을수 있는 제휴쿠폰은 마진체크 하지 않는다.
        	if (StringUtil.isEmpty(uri) || uri.indexOf("/product") < 0  || StringUtil.isEmpty(cpnRvo.getAllCoId())) {
        		if ( !CPN_TP_CD_30.equals(cpnRvo.getCpnTpCd()) && !this.checkMarginRate(targetRvo, cpnRvo, basePrice) ) {
            		continue;
            	}
            } 
        	
            // KSHOPSR-7066 쿠폰 한정수량, 참여제한 체크
            String cpnIsePssYn = "Y"; // 쿠폰발급 가능여부
            
            // 한정수량 체크
            if("Y".equals(cpnRvo.getLmtdQtyYn())) {
                int rmQty = mainDbMapper.getMktEventRmQty(cpnRvo.getIntgEventId());
                if(rmQty <= 0) {
//                    throw new RestException(HttpStatus.BAD_REQUEST, "쿠폰이 모두 소진되었습니다.");
                	cpnIsePssYn = "N";
                }
            }
            
            if(!StringUtils.isEmpty(promotionSvo.getCstId())) {
	            cpnRvo.setCstId(promotionSvo.getCstId());
	            List<HaveCouponRVO> hasCoupon = mainDbMapper.hasCoupon(cpnRvo);
	            
	            if (hasCoupon != null && hasCoupon.size() > 0) {
	            	HaveCouponRVO stdCpn = hasCoupon.get(0);
	            	//최대 다운로드 체크
	            	BigDecimal maxCnt = stdCpn.getMaxAplctDwldTms();
	            	if (maxCnt.compareTo(new BigDecimal(0)) > 0 && new BigDecimal(hasCoupon.size()).compareTo(maxCnt) > -1) {
//	            		if(maxCnt.compareTo(new BigDecimal(1)) == 0) throw new RestException(HttpStatus.BAD_REQUEST, "쿠폰을 이미 다운받으셨습니다.");
//	            		else throw new RestException(HttpStatus.BAD_REQUEST, "모든 쿠폰을 다운받으셨습니다.");
	            		cpnIsePssYn = "N";
	            	}
	            	//주기별 최대 다운로드 체크
	            	BigDecimal perCnt = stdCpn.getCclPerAplctDwldTms();
	            	if (perCnt.compareTo(new BigDecimal(0)) > 0) {
	            		if(!checkPerCnt(hasCoupon, stdCpn, perCnt, true)) {
	            			cpnIsePssYn = "N";
	            		}
	            	}
	            }
            }
            cpnRvo.setCpnIsePssYn(cpnIsePssYn);
            
        	CouponRVO rtnRvo = new CouponRVO();
        	try {
        		BeanUtils.copyProperties(rtnRvo, cpnRvo);
        		resultList.add(rtnRvo);
        	}
        	catch (Exception e) {
        		LOG.error(e.getMessage(), e);
        		resultList.add(cpnRvo);
        	}
        }
        if (resultList.size() < 1) {
        	return;
        }
        
        response.setDownloadCouponList(resultList);
    }
    
    /**
     * 카드할인 리스트 조회 (MKT_EVENT_INFO_M.ALL_CARD_EVENT_TP_CD)
     * '10' : 장기무이자
     * '20' : 즉시할인 
     * '30' : 청구할인
     * 
     * @param promotionSvo
     * @return
     */
    private void getCardDiscountList(PromotionResponse response, PromotionTargetSVO targetSvo, PromotionTargetRVO targetRvo) {

    	PromotionSVO promotionSvo = new PromotionSVO(targetSvo, targetRvo);
    	promotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);  // 통합행사구분코드 : 프로모션
        promotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);  // 행사혜택제공구분코드 : 일반
        promotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_10);  // 오퍼제공방식구분코드 : 시스템자동
        promotionSvo.setOfrPrvsPntmTpCd(OFR_PRVS_PNTM_TP_CD_20);  // 오퍼제공시점구분코드 : 결제시
        promotionSvo.setBhvrTpCd(BHVR_TP_CD_10);  // 행동구분코드 : 상품구매
        promotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);  // 행사대상구분코드 : 상품별
        promotionSvo.setApStdTpCd(AP_STD_TP_CD_20);  // 적용기준구분코드 : 행사상품내
        promotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_PC_DPL_DSN);  // 오퍼분류유형코드 : 가격할인
        setMdaCds(promotionSvo);
        
        // 카드할인 조회
        List<CardRVO> cardList =  dspDbMapper.getCardDiscountList(promotionSvo);
        if(cardList == null || cardList.size() < 1) {
        	return;
        }
        List<CardRVO> cardDiscountList = new ArrayList<>();
        List<CardRVO> cardLongTermInterestFeeList = new ArrayList<>();
        
        boolean kbPromotionExistYN = false;
        
        for (CardRVO rvo : cardList) {
			if (ALL_CARD_EVENT_TP_CD_10.equals(rvo.getAllCardEventTpCd()) && rvo.getCardIntfInttMms() > 0
					&& YN_Y.equals(targetRvo.getIntfInttUseYn())) {
        		cardLongTermInterestFeeList.add(rvo);
        	}
			if (ALL_CARD_EVENT_TP_CD_20.equals(rvo.getAllCardEventTpCd())
					|| (ALL_CARD_EVENT_TP_CD_30.equals(rvo.getAllCardEventTpCd())
							&& !YN_Y.equals(targetRvo.getClaimDsnImpssYn()))) {
				
				// 페이북인경우 BC카드 청구할인 만 노출 
	        	if (StringUtil.isNotEmpty(targetSvo.getPayboocYn()) && CodeConstants.YN_Y.equals(targetSvo.getPayboocYn())) {
	        		if (CodeConstants.CARD_CODE_BC.equals(rvo.getCrcCtlId())) {
	        			cardDiscountList.add(rvo);
	        		}
	        	} else {
	        		cardDiscountList.add(rvo);
	        	}
				
				// KSHOPSR-10662 KB국민카드 청구할인 문구 노출 
//				if ("011".equals(rvo.getCrcCtlId())) {
//					kbPromotionExistYN = true;
//				}
			}
        }
        if (cardDiscountList.size() > 0) {
        	// KSHOPSR-10662 KB국민카드 청구할인 문구 노출
//        	try {
//        		if (kbPromotionExistYN) {
//            		for (CardRVO cardRVO : cardDiscountList) {
//        				if ("011".equals(cardRVO.getCrcCtlId())) {
//        					// 화면에 노출하는 프로모션 시작/종료 날짜
//        					StringBuffer displayDateTxt = new StringBuffer();
//        					if (cardRVO.getIntgEventBgnDtm() != null && cardRVO.getIntgEventClDtm() != null) {
//        						displayDateTxt.append(DateUtil.format(cardRVO.getIntgEventBgnDtm(), "MM"));
//            					displayDateTxt.append(".");
//            					displayDateTxt.append(DateUtil.format(cardRVO.getIntgEventBgnDtm(), "dd"));
//            					displayDateTxt.append("~");
//            					displayDateTxt.append(DateUtil.format(cardRVO.getIntgEventClDtm(), "MM"));
//            					displayDateTxt.append(".");
//            					displayDateTxt.append(DateUtil.format(cardRVO.getIntgEventClDtm(), "dd"));
//        					}
//
//        					cardRVO.setDisplayDateTxt(displayDateTxt.toString());
//        				}
//                	}
//                }
//        	} catch(Exception e) {
//        		LOG.error(">>>>KB 카드 프로모션 조회 오류 :", e);
//        	}
        	
        	response.setCardDiscountList(cardDiscountList);
        }
        if (cardLongTermInterestFeeList.size() > 0) {
        	response.setCardLongTermInterestFeeList(cardLongTermInterestFeeList);
        }
    }
    
    /**
     * @param targetRvo
     * @param promotionSVO
     * @return
     */
    private void getSavePointPromotionList(PromotionResponse response, PromotionTargetRVO targetRvo, PromotionSVO promotionSvo,
    		PromotionRVO arsDiscount, PromotionRVO lumpSumDiscount, PromotionRVO preDiscountPrice, PromotionRVO duplicateDiscountPrice) {
        if(YN_Y.equals(targetRvo.getPnPaymImpssYn())) {
            return;
        }
        promotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);  // 통합행사구분코드 : 프로모션
        promotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);  // 행사혜택제공구분코드 : 일반
        promotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_10);  // 오퍼제공방식구분코드 : 시스템자동
//        promotionSvo.setBhvrTpCd(BHVR_TP_CD_10);  // 행동구분코드 : 상품구매
        promotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);  // 행사대상구분코드 : 상품별
        promotionSvo.setAllCardEventTpCd(ALL_CARD_EVENT_TP_CD_90); // 제휴카드행사구분코드 : 미선택
        promotionSvo.setApStdTpCd(AP_STD_TP_CD_10);  // 적용기준구분코드 : 단일상품별
        promotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_PN);  // 오퍼분류유형코드 : 적립금
        setMdaCds(promotionSvo);

        List<String> bhvrTpCdList = new ArrayList<>();
        bhvrTpCdList.add(BHVR_TP_CD_10);;  // 행동구분코드 : 상품구매
        bhvrTpCdList.add(BHVR_TP_CD_20);;  // 행동구분코드 : 비구매
        promotionSvo.setBhvrTpCdList(bhvrTpCdList);
        
        List<PromotionRVO> savePointList = dspDbMapper.getSavePointPromotionList(promotionSvo);
        if(savePointList == null || savePointList.size() < 1) {
            return;
        }
        
        List<PromotionRVO> resultList = new ArrayList<>();
        BigDecimal basePrice = targetRvo.getSlPc();
        
        if(duplicateDiscountPrice != null) {
        	basePrice = duplicateDiscountPrice.getApplyPromotionPrice();
        }
        else if (preDiscountPrice != null) {
        	basePrice = preDiscountPrice.getApplyPromotionPrice();
        }
        else if (lumpSumDiscount != null) {
            basePrice = lumpSumDiscount.getApplyPromotionPrice();
        }
        else if(arsDiscount != null) {
            basePrice = arsDiscount.getApplyPromotionPrice();
        }
        
        PromotionRVO rtnRvo = null;
        List<String> containsIntgEventId = new ArrayList<String>();
        
        for (PromotionRVO saveRvo : savePointList) {
            LOG.info(">>>> cstId : {}, savePointList : {}, containsIntgEventId : {}", promotionSvo.getCstId(), saveRvo, containsIntgEventId);
            //KSHOPSR-1512 적립금이 간헐적으로 같은 intg_event_id로 적립되는 현상 발생. intg_event_id로 중복 제거하는 방어 코드 삽입
            if (!containsIntgEventId.contains(saveRvo.getIntgEventId())) {
                
                if(!FEE_RT_AMNT_TP_CD_1.equals(saveRvo.getFeeRtAmntTpCd()) && !FEE_RT_AMNT_TP_CD_2.equals(saveRvo.getFeeRtAmntTpCd())) {
                    continue;
                }
                BigDecimal discountPrice = saveRvo.getOfrAmt();
                if (FEE_RT_AMNT_TP_CD_2.equals(saveRvo.getFeeRtAmntTpCd())) {
                    discountPrice = basePrice.multiply(saveRvo.getOfrAmt()).divide(new BigDecimal(100), -1, BigDecimal.ROUND_DOWN);
                    if(discountPrice.compareTo(saveRvo.getMaxSvngAmt()) == 1 && saveRvo.getMaxSvngAmt().compareTo(new BigDecimal(0)) == 1) {
                        discountPrice = saveRvo.getMaxSvngAmt();
                    }
                }
                
                if (discountPrice.compareTo(new BigDecimal(0)) > 0) {
                    rtnRvo = new PromotionRVO();
                    try {
                        BeanUtils.copyProperties(rtnRvo, saveRvo);
                        resultList.add(rtnRvo);
                    }
                    catch (Exception e) {
                        LOG.error(e.getMessage(), e);
                        rtnRvo = saveRvo;
                        resultList.add(rtnRvo);
                    }
                    
                }
                
                containsIntgEventId.add(saveRvo.getIntgEventId());
            }
            
        }
        LOG.info(">>>> savePointList resultList : {}",resultList);
        if (resultList.size() <= 0) {
        	return;
        }
        
        response.setSavePointPromotionList(resultList);
    }
    
    /**
     * 사은품 조회
     * 
     * @author mega
     * @since 2019. 7. 30.
     * @param response
     * @param targetSvo
     * @param targetRvo
     */
	private void getGiftPromotionList(PromotionResponse response, PromotionTargetSVO targetSvo, PromotionTargetRVO targetRvo) {
		if(YN_Y.equals(targetRvo.getGfPaymImpssYn())) {
			return;
		}
		PromotionSVO promotionSvo = new PromotionSVO(targetSvo, targetRvo);
		promotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);  // 통합행사구분코드 : 프로모션
		promotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);  // 행사혜택제공구분코드 : 일반
		promotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_10);  // 오퍼제공방식구분코드 : 시스템자동
		promotionSvo.setBhvrTpCd(BHVR_TP_CD_10);  // 행동구분코드 : 상품구매
		promotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);  // 행사대상구분코드 : 상품별
		promotionSvo.setAllCardEventTpCd(ALL_CARD_EVENT_TP_CD_90); // 제휴카드행사구분코드 : 미선택
		promotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_GIFT);  // 오퍼분류유형코드 : 사은품
		promotionSvo.setPrdClsfCd(PRD_CLSF_CD_10);
		setMdaCds(promotionSvo);
		
		// 사은품 프로모션 조회
		List<GiftPromotionRVO> giftPromotionList = dspDbMapper.selectGiftPromotion(promotionSvo);
		
		for(GiftPromotionRVO promotionRvo : giftPromotionList) {
			promotionSvo.setIntgEventId(promotionRvo.getIntgEventId());
			List<GiftProductRVO> giftProductList = dspDbMapper.selectGiftProduct(promotionSvo);
			List<GiftProductRVO> giftProductNewList = new ArrayList<>();
			if (giftProductList != null && CollectionUtils.isNotEmpty(giftProductList)) {
				for (GiftProductRVO rvo : giftProductList) {
					if (YN_N.equals(rvo.getWhlSlMdaYn()) && StringUtils.isEmpty(rvo.getDtlClsfCdVal())) {
						continue;
					}
					giftProductNewList.add(rvo);
				}
			}
			promotionRvo.setGiftProductList(giftProductNewList);
		}
		response.setGiftPromotionList(giftPromotionList);
	}
	
	/**
	 * 추가구성품 조회
	 * 
	 * @author mega
	 * @since 2019. 10. 15.
	 * @param response
	 * @param targetSvo
	 * @param targetRvo
	 */
	private void getAddComponentsList(PromotionResponse response, PromotionTargetSVO targetSvo, PromotionTargetRVO targetRvo) {
		if(YN_Y.equals(targetRvo.getGfPaymImpssYn())) {
			return;
		}
		PromotionSVO promotionSvo = new PromotionSVO(targetSvo, targetRvo);
		promotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);  // 통합행사구분코드 : 프로모션
		promotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);  // 행사혜택제공구분코드 : 일반
		promotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_10);  // 오퍼제공방식구분코드 : 시스템자동
		promotionSvo.setBhvrTpCd(BHVR_TP_CD_10);  // 행동구분코드 : 상품구매
		promotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);  // 행사대상구분코드 : 상품별
		promotionSvo.setAllCardEventTpCd(ALL_CARD_EVENT_TP_CD_90); // 제휴카드행사구분코드 : 미선택
		promotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_ADD_COMP);  // 오퍼분류유형코드 : 사은품
		promotionSvo.setPrdClsfCd(PRD_CLSF_CD_30);
		setMdaCds(promotionSvo);
		
		// 사은품 프로모션 조회
		List<GiftPromotionRVO> giftPromotionList = dspDbMapper.selectGiftPromotion(promotionSvo);
		
		for(GiftPromotionRVO promotionRvo : giftPromotionList) {
			promotionSvo.setIntgEventId(promotionRvo.getIntgEventId());
			List<GiftProductRVO> giftProductList = dspDbMapper.selectGiftProduct(promotionSvo);
			List<GiftProductRVO> giftProductNewList = new ArrayList<>();
			if (giftProductList != null && CollectionUtils.isNotEmpty(giftProductList)) {
				for (GiftProductRVO rvo : giftProductList) {
					if (YN_N.equals(rvo.getWhlSlMdaYn()) && StringUtils.isEmpty(rvo.getDtlClsfCdVal())) {
						continue;
					}
					giftProductNewList.add(rvo);
				}
			}
			promotionRvo.setGiftProductList(giftProductNewList);
		}
		response.setAddComponentsList(giftPromotionList);
	}
    
    /**
     * @param promotionSvo
     * @return
     */
    private List<GiftRVO> getGiftList(PromotionSVO promotionSvo) {
        promotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);  // 통합행사구분코드 : 프로모션
        promotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);  // 행사혜택제공구분코드 : 일반
        promotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_10);  // 오퍼제공방식구분코드 : 시스템자동
        promotionSvo.setBhvrTpCd(BHVR_TP_CD_10);  // 행동구분코드 : 상품구매
        promotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);  // 행사대상구분코드 : 상품별
        promotionSvo.setAllCardEventTpCd(ALL_CARD_EVENT_TP_CD_90); // 제휴카드행사구분코드 : 미선택
        promotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_GIFT);  // 오퍼분류유형코드 : 사은품
        
        // 사은품 조회
        List<GiftRVO> resultRvoList =  dspDbMapper.getGiftList(promotionSvo);
        if(resultRvoList.size() > 0) {
            return resultRvoList;
        } else {
            return null; 
        }
    }
    
    /**
     * @param targetRvo
     * @return
     */
    private List<PackProductComponentRVO> getPackProductComponentList(PromotionTargetSVO targetSvo) {
        List<PackProductComponentRVO> resultRvoList = new ArrayList<>();
        List<String> packProductComponentId = dspDbMapper.getPackProductComponentIdList(targetSvo);
        
        for(String prdId : packProductComponentId) {
            PackProductComponentRVO rvo = new PackProductComponentRVO();
            PromotionTargetSVO svo = new PromotionTargetSVO();
            svo.setPrdId(prdId);
            svo.setSlMdaTpCd(targetSvo.getSlMdaTpCd());
            PromotionTargetRVO targetRvo = dspDbMapper.getPromotionTarget(targetSvo);
            
            // 통합행사대상값 세팅
            List<GiftRVO> giftList = this.getGiftList(new PromotionSVO(svo, targetRvo));
            
            rvo.setTargetRvo(targetRvo);
            rvo.setGiftList(giftList);
            
            resultRvoList.add(rvo);
        }
        
        if(resultRvoList.size() > 0) {
            return resultRvoList;
        } else {
            return null;
        }
    }
    
    private boolean checkMarginRate(PromotionTargetRVO targetRvo, PromotionRVO promotionRvo) {
    	
    	if (targetRvo == null) {
    		return false;
    	}
        // 판매가격 - 판매부가세
        BigDecimal salePrice = promotionRvo.getApplyPromotionPrice();
//        if (targetRvo.getSlVatAmt() != null) {
//        	salePrice = promotionRvo.getApplyPromotionPrice().subtract(targetRvo.getSlVatAmt());
//        }
        // 매입가격 - 매입부가세
        BigDecimal buyPrice = targetRvo.getPrsPc();
//        if (targetRvo.getPrsVatAmt() != null) {
//        	buyPrice = targetRvo.getPrsPc().subtract(targetRvo.getPrsVatAmt());
//        }
        
        if ( salePrice.compareTo(new BigDecimal(0)) < 1 ) {
        	return false;
        }
        
        //BigDecimal marginRate = (salePrice.subtract(buyPrice)).divide(salePrice, 2, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal(100));
        
        // KSHOPSR-16747 프로모션 마진율 계산 개선(소수점 2번째 자리에서 반올림 처리)
        BigDecimal marginRate = (salePrice.subtract(buyPrice)).divide(salePrice, 10, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP);
        
        if(marginRate.compareTo(promotionRvo.getStdMagnRt()) == -1) {
            return false;
        } else {
            return true;
        }
    }
    
    private boolean checkMarginRate(PromotionTargetRVO targetRvo, CouponRVO cpnRvo, BigDecimal basePrice) {
    	
    	if (targetRvo == null) {
    		return false;
    	}
    	BigDecimal discountPrice = cpnRvo.getCpnApAmt();
    	if (FEE_RT_AMNT_TP_CD_2.equals(cpnRvo.getFeeRtAmntTpCd())) {
    		discountPrice = basePrice.multiply(cpnRvo.getCpnApAmt()).divide(new BigDecimal(100), -1, BigDecimal.ROUND_HALF_UP);
    		if(discountPrice.compareTo(cpnRvo.getMaxDsnAmt()) == 1 && cpnRvo.getMaxDsnAmt().compareTo(new BigDecimal(0)) == 1) {
    			discountPrice = cpnRvo.getMaxDsnAmt();
    		}
    	}
    	
    	// 판매가격 - 판매부가세
    	BigDecimal salePrice = basePrice.subtract(discountPrice);
//    	if (targetRvo.getSlVatAmt() != null) {
//    		salePrice = basePrice.subtract(targetRvo.getSlVatAmt());
//    	}
    	// 매입가격 - 매입부가세
    	BigDecimal buyPrice = targetRvo.getPrsPc();
//    	if (targetRvo.getPrsVatAmt() != null) {
//    		buyPrice = targetRvo.getPrsPc().subtract(targetRvo.getPrsVatAmt());
//    	}
    	
    	if ( salePrice.compareTo(new BigDecimal(0)) < 1 ) {
    		return false;
    	}
    	
    	//BigDecimal marginRate = (salePrice.subtract(buyPrice)).divide(salePrice, 2, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal(100));
    	
    	// KSHOPSR-16747 프로모션 마진율 계산 개선(소수점 2번째 자리에서 반올림 처리)
        BigDecimal marginRate = (salePrice.subtract(buyPrice)).divide(salePrice, 10, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP);
        
        if(marginRate.compareTo(cpnRvo.getStdMagnRt()) == -1) {
    		return false;
    	} else {
    		return true;
    	}
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.PromotionService#getCardInterestFreeList(java.lang.String)
     */
    @Override
    public List<CardInterestFreeRVO> getCardInterestFreeList(CardInterestFreeSVO svo) {
        return dspDbMapper.getCardInterestFreeList(svo);
    }

    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.PromotionService#getPrdIdListByEventId(java.lang.String)
     */
    @Override
    public ProductPromotionRVO getPrdIdListByEventId(@NotEmpty String intgEventId) {
        return dspDbMapper.getPrdIdListByEventId(intgEventId);
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.PromotionService#getCustomerGradeBenefit(com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO)
     */
    @Override
    public List<GradeBenefitRVO> getGradeBenefit(GradeBenefitSVO svo) {
        return mainDbMapper.selectGradeBenefit(svo);
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.PromotionService#getCustomerGradeBenefit(com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO)
     */
    @Override
    public GradeBenefitRVO getCustomerGradeBenefit(GradeBenefitSVO svo) {
        return mainDbMapper.selectCustomerGradeBenefit(svo);
    }
    
    @Override
    public EntryCustomerSaveRVO validateEntryPromotion(EventValidationSVO svo) throws RestException {
    	EntryCustomerSaveRVO rvo = new EntryCustomerSaveRVO();
    	//프로모션 정보 조회
    	PromotionRVO promotion = dspDbMapper.getPromotionInfo(svo);
    	if(promotion == null) {
    		rvo.setExpire(true);
        	return rvo;
    	}
    	svo.setIntgEventBgnDtm(promotion.getIntgEventBgnDtm());
    	svo.setIntgEventClDtm(promotion.getIntgEventClDtm());

    	// 응모 제한 수량 검증 추가 2021-06-16 by Andrew Kim
		// 응모 제한 수량 조회는 전시 DB 사용 (기존과 동일)
		if("Y".equals(promotion.getLmtdQtyYn())) {
			int rmQty = 0;
			rmQty = dspDbMapper.getEventRmQty(svo.getIntgEventId());

			if(rmQty <= 0) {
				rvo.setAbleToEntry(false);
				return rvo;
			}

			// 응모자 수 검증 추가 2021-06-16 by Andrew Kim
			// 응모자 수 확인은 메인 DB 사용 (Oracle DB의 응모자 테이블을 이벤트 아이디로 조회)
			int aplctQty = 0;
			aplctQty = mainDbMapper.getAplctQty(svo.getIntgEventId());

			// 응모자 수가 제한 수량과 같거나 많은 경우 응모 제한 처리 2021-06-16 by Andrew Kim
			if(aplctQty >= promotion.getLmtdQty()) {
				rvo.setAbleToEntry(false);
				return rvo;
			}
		}
    	
    	//참여주기 검증(1.행사기간내총횟수 2.참여주기가 있으면 주기당횟수)
    	if(promotion.getMaxAplctDwldTms() > 0) {	// maxAplctDwldTms가 0 이면 제한없음
    		if(mainDbMapper.checkIsEntryPromotion(svo) >= promotion.getMaxAplctDwldTms()) {
        		rvo.setDuplicate(true);
//              throw new RestException(HttpStatus.BAD_REQUEST, "이미 참여한 이벤트입니다. 응모내역은 마이페이지>참여한 이벤트에서 확인하세요.");
        		return rvo;
            }
    	}
    	if(promotion.getPrtcCclTpCd() != null && !promotion.getPrtcCclTpCd().equals(PRTC_CCL_TP_CD_00)) {
    		svo.setCycle(promotion.getPrtcCclTpCd());
    		if(mainDbMapper.checkIsEntryPromotion(svo) >= promotion.getCclPerAplctDwldTms()) {
        		rvo.setDuplicate(true);
//              throw new RestException(HttpStatus.BAD_REQUEST, "이미 참여한 이벤트입니다. 응모내역은 마이페이지>참여한 이벤트에서 확인하세요.");
        		return rvo;
            }
    	}
    	//이벤트(emc) 전시기간 검증
    	// KSHOPSR-2738 기획전으로 이벤트 응모에 대한 처리 추가
        if(StringUtil.isNotEmpty(svo.getEventNo()) && dspDbMapper.getDateAbleEntryEvent(svo) == 0) {
        	rvo.setExpire(true);
        	return rvo;
//        	throw new RestException(HttpStatus.BAD_REQUEST, "해당이벤트는 종료되었습니다.");
        }
        //적용고객 검증
        if(promotion.getExempExptYn().equals(YN_Y) && svo.getEmYn().equals(YN_Y)) {	//임직원제외여부 : Y이면 제외
        	rvo.setNotEmPrtcTrt(true);
        	return rvo;
        }
        if(promotion.getWhlMmrYn().equals(YN_N) && promotion.getEventApCstTpCd() != null) {
        	List<String> eventValidationRvo = dspDbMapper.getEventApplicationCustomer(svo);
        	switch (promotion.getEventApCstTpCd()) {
			case "20":	//회원등급
				if(!eventValidationRvo.contains(svo.getCstGdTpCd())) {
					rvo.setNotPrtcGdTrt(true);
					return rvo;
				}
				break;
			case "30":	//임직원
				if(svo.getEmYn().equals(YN_N)) {
					rvo.setNotPrtcTrt(true);
					return rvo;
				}
				break;
			case "40":	//고객평가단
				if(svo.getCstEvgrYn().equals(YN_N)) {
					rvo.setNotPrtcTrt(true);
					return rvo;
				}
				break;
			case "50":	//장기미이용고객
				if(!eventValidationRvo.contains(svo.getCustDormantTpCd())) {
					rvo.setNotPrtcTrt(true);
					return rvo;
				}
				break;
			default:
				break;
			}
        }

		//통합행사 행동구분 검증
		rvo.setBhvrTpCd(promotion.getBhvrTpCd());
		if(promotion.getBhvrTpCd().equals(BHVR_TP_CD_10)) { // 상품구매
			// 고객행동유형 자동인 경우 프로모션 대상으로 처리하지 않음
			if (promotion.getCstPrtcClsfCd().equals(CST_PRTC_CLSF_CD_10)) {
				rvo.setExpire(true);
				return rvo;
			}

			// 프로모션 대상상품 주문완료 여부 체크
			if (mainDbMapper.getOrderCompleteCnt(svo) < promotion.getOrdTms()) {
				rvo.setNotComplete(true);
				rvo.setOrdTms(promotion.getOrdTms());
				return rvo;
			}
		} else if(promotion.getBhvrTpCd().equals(BHVR_TP_CD_20)) { // 비구매
			if(!promotion.getBhvrTpDtlCd().equals(BHVR_TP_DTL_CD_18)) {
				rvo.setNotComplete(true);
				return rvo;
			}
		} else { // 행동구분값이 없는 경우
			rvo.setNotComplete(true);
			return rvo;
		}
        rvo.setAbleToEntry(true);

    	return rvo;
    }

	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	@IntegrityConstraint(trstId = "'TRD001-'.concat(#svo.getIntgEventId()).concat(#svo.getCstId())")
    public EntryCustomerSaveRVO entryPromotion(EntryCustomerSaveSVO svo) throws RestException {
    	EntryCustomerSaveRVO rvo = new EntryCustomerSaveRVO();

    	// validateEntryPromotion에서 유효성 검증을 했지만 최종 응모 처리 전 제한 수량 프로모션에 대해서는 다시 한 번 유효성 검증 진행
		// 유효성 검증 이후 응모 처리하는 사이에 마감될 수 있으므로 추가 검증 진행 2021-06-16 by Andrew Kim
		EventValidationSVO validateSVO = new EventValidationSVO();
		validateSVO.setIntgEventId(svo.getIntgEventId());

		PromotionRVO promotion = dspDbMapper.getPromotionInfo(validateSVO);
		if(promotion == null) {
			rvo.setExpire(true);
			return rvo;
		}

		if("Y".equals(promotion.getLmtdQtyYn())) {
			int rmQty = 0;
			rmQty = dspDbMapper.getEventRmQty(svo.getIntgEventId());

			if(rmQty <= 0) {
				rvo.setAbleToEntry(false);
				return rvo;
			}

			// 응모자 수 검증 추가 2021-06-16 by Andrew Kim
			// 응모자 수 확인은 메인 DB 사용 (Oracle DB의 응모자 테이블을 이벤트 아이디로 조회)
			int aplctQty = 0;
			aplctQty = mainDbMapper.getAplctQty(svo.getIntgEventId());

			// 응모자 수가 제한 수량과 같거나 많은 경우 응모 제한 처리 2021-06-16 by Andrew Kim
			if(aplctQty >= promotion.getLmtdQty()) {
				rvo.setAbleToEntry(false);
				return rvo;
			}
		}

    	// 통합행사응모고객마스터(MKT_EVENT_APLCT_CST_M) and 응모이벤트정보동의이력(EMC_APLCT_EVENT_INFO_AGRM_H) 둘 다 정상적으로 등록된후
    	// KSHOPSR-2738 기획전으로 이벤트 응모에 대한 처리 추가
        if(mainDbMapper.entryPromotion(svo) > 0 && (StringUtil.isEmpty(svo.getEventNo()) || (StringUtil.isNotEmpty(svo.getEventNo()) && mainDbMapper.eventInfoAgreeInfo(svo) > 0))) {
        	rvo.setEntry(true);

        	// 제한수량 프로모션인 경우 응모 완료 시 잔여수량 업데이트 처리 2021-06-16 by Andrew Kim
			if("Y".equals(promotion.getLmtdQtyYn())) {
				mainDbMapper.updateEventRmQty(svo.getIntgEventId());
			}

        } else {
        	rvo.setEntry(false);
        }

        return rvo;
    }
    
    @Override
    public AttendenceEventRVO getAttendenceDateList(AttnEventSVO svo) {
    	AttendenceEventRVO attendenceEventRVO = new AttendenceEventRVO();
    	//출석일수 리스트 > 전시디비로 변경
    	List<Integer> dateList = mainDbMapper.getAttendenceDateList(svo);
    	attendenceEventRVO.setDateList(dateList);
    	
    	//출석포인트 계산하기
//    	attendenceEventRVO.setTotalPoint(setDailyPoint(dateList));
    	return attendenceEventRVO;
    }
    
    /**
     * 상품평 응모이벤트 
     * 
     * @author mega
     * @since 2019. 7. 29.
     * @param targetRvo
     * @param promotionSvo
     * @param arsDiscount
     * @param lumpSumDiscount
     * @return PromotionRVO
     * @throws RestException
     */
	public void insertGdasPromotion(EntryCustomerSaveSVO entryCustomerSaveSVO) {
		
		if (entryCustomerSaveSVO == null || StringUtils.isEmpty(entryCustomerSaveSVO.getCstId())) {
			return;
		}
		PromotionTargetSVO targetSvo = new PromotionTargetSVO();
		targetSvo.setCstId(entryCustomerSaveSVO.getCstId());
		
		if (INST_MDA_TP_CD_001.equals(entryCustomerSaveSVO.getInstMdaTpCd())) {
			targetSvo.setDeviceType(EC);
			targetSvo.setSlMdaTpCd(SL_MDA_TP_CD_61);
			targetSvo.setOrdMdaTpCd(ORD_MDA_CD_WEB);
		}
		else {
			targetSvo.setDeviceType(MC);
			targetSvo.setSlMdaTpCd(SL_MDA_TP_CD_65);
			targetSvo.setOrdMdaTpCd(ORD_MDA_CD_MOB);
		}
		PromotionTargetRVO targetRvo = new PromotionTargetRVO();
		targetRvo.setDpPrdId(entryCustomerSaveSVO.getDpPrdId());
		targetRvo.setSrcngMdaTpCd(entryCustomerSaveSVO.getSrcngMdaTpCd());
		
		/**
		PromotionSVO promotionSvo = new PromotionSVO(targetSvo, targetRvo);
        promotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);  // 통합행사구분코드 : 프로모션
        promotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_20);  // 행사혜택제공구분코드 : 응모
        promotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_30);  // 오퍼제공방식구분코드 : 관리자수동
        promotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);  // 행사대상구분코드 : 상품별
        promotionSvo.setAllCardEventTpCd(ALL_CARD_EVENT_TP_CD_90); // 제휴카드행사구분코드 : 미선택
        promotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_GIFT);  // 오퍼분류유형코드 : 사은품
        promotionSvo.setCtgrCdId(new ArrayList<>());
        promotionSvo.setBrdSchdId(new ArrayList<>());
        setMdaCds(promotionSvo);
        
        List<PromotionRVO> promotionList = dspDbMapper.getPromotion(promotionSvo);
        
        if(promotionList.size() == 0) {
        	// 오퍼 유형을 사은품으로 해서 확인되는 프로모션이 없을 경우 오퍼 유형을 적립금을 변경하여 다시 조회  2020-03-17 by andrew Kim
        	promotionSvo = new PromotionSVO(targetSvo, targetRvo);
            promotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);  // 통합행사구분코드 : 프로모션
            promotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_20);  // 행사혜택제공구분코드 : 응모
            promotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_30);  // 오퍼제공방식구분코드 : 관리자수동
            promotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);  // 행사대상구분코드 : 상품별
            promotionSvo.setAllCardEventTpCd(ALL_CARD_EVENT_TP_CD_90); // 제휴카드행사구분코드 : 미선택
            promotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_PN);  // 오퍼분류유형코드 : 적립금
            promotionSvo.setCtgrCdId(new ArrayList<>());
            promotionSvo.setBrdSchdId(new ArrayList<>());
            
        	promotionList = dspDbMapper.getPromotion(promotionSvo);
        	
        	if(promotionList.size() == 0) {
        		return;
        	}
        }
        
        **/

		List<PromotionRVO> promotionList = new ArrayList<PromotionRVO>();
		promotionList = checkGdasPromotion(targetSvo, targetRvo, entryCustomerSaveSVO);
        
		if(null != promotionList && 0 < promotionList.size()) {
	        for (PromotionRVO prom : promotionList) {
	        	entryCustomerSaveSVO.setIntgEventId(prom.getIntgEventId());
	        	if (mainDbMapper.getGdasPromotionCount(entryCustomerSaveSVO) > 0) {
	        		continue;
	        	}
	        	
	        	if(StringUtils.isNotBlank(prom.getBhvrTpDtlCd())) {
		        	if(prom.getBhvrTpDtlCd().equals("20")) {
		        	    mainDbMapper.insertGdasPromotion(entryCustomerSaveSVO);
		        	} else if(prom.getBhvrTpDtlCd().equals("21")) {
		        	    if(entryCustomerSaveSVO.getImgAttYn().equals("Y")) {
		        	        mainDbMapper.insertGdasPromotion(entryCustomerSaveSVO);
		        	    }
		        	}
	        	}
	        }
		} else {
			return;
		}
	}
	
	/**
	 * 상품평 응모 프로모션 조회 추가  2020-03-18 by Andrew Kim
	 * @param targetSvo
	 * @param targetRvo
	 * @return
	 */
	private List<PromotionRVO> checkGdasPromotion(PromotionTargetSVO targetSvo, PromotionTargetRVO targetRvo, EntryCustomerSaveSVO entryCustomerSaveSVO) {
		
		List<PromotionRVO> resultList = new ArrayList<PromotionRVO>();
		
		// 오퍼 유형 사은품으로 조회
		PromotionSVO promotionSvo = new PromotionSVO(targetSvo, targetRvo);
		promotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);  // 통합행사구분코드 : 프로모션
        promotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_20);  // 행사혜택제공구분코드 : 응모
        promotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_30);  // 오퍼제공방식구분코드 : 관리자수동
        promotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);  // 행사대상구분코드 : 상품별
        promotionSvo.setAllCardEventTpCd(ALL_CARD_EVENT_TP_CD_90); // 제휴카드행사구분코드 : 미선택
        promotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_GIFT);  // 오퍼분류유형코드 : 사은품
        promotionSvo.setCtgrCdId(new ArrayList<>());
        promotionSvo.setBrdSchdId(new ArrayList<>());
        
        // 이벤트에 주문기간이 있을 경우 주문날짜가 필요함
        promotionSvo.setOrdDtm(entryCustomerSaveSVO.getOrdDtm());
        
        setMdaCds(promotionSvo);
        
        resultList = dspDbMapper.getPromotion(promotionSvo);
        
        if(resultList.size() == 0) {
        	// 오퍼 유형 사은품으로 결과가 없을 경우 적립금 유형으로 조회 
        	promotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_PN);  // 오퍼분류유형코드 : 적립금
			resultList = dspDbMapper.getPromotion(promotionSvo);
        	
        	if(resultList.size() == 0) {
        		// 오퍼 유형 적립금으로 결과가 없을 경우 쿠폰 유형으로 조회 
        		promotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_CPN_DSN);
        		resultList = dspDbMapper.getPromotion(promotionSvo);
        		
        		if(resultList.size() == 0) {
        			// 오퍼 유형 쿠폰으로도 결과가 없을 경우 경품 유형으로 최종 조회 
        			promotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_GIVEAWAY);
        			resultList = dspDbMapper.getPromotion(promotionSvo);
        		}
        	}
        }
		
		return resultList;
	}
    
    private int setDailyPoint(List<Integer> dateList) {
    	
    	LocalDate localDate = LocalDate.now();
    	int year = localDate.getYear();
    	int month = localDate.getMonthValue();
    	int lastDay = localDate.getMonth().maxLength();
    	
    	int totalPoint = 0;
    	
    	for(int i=1; i <= lastDay; i++) {
    		DateTime abc = new DateTime(year, month, i, 0, 0, 0);
//    		월 :1 화 :2 --- 일:7
    		if(abc.getDayOfWeek() < 6) {	//평일
    			totalPoint = dateList.contains(i) ? totalPoint+=20 : totalPoint;
    		}else if(abc.getDayOfWeek() >= 6) {
    			totalPoint = dateList.contains(i) ? totalPoint+=100 : totalPoint;
    		}
    	}
    	return totalPoint;
    }

	@Override
	public List<CalendarEventRVO> getAttendenceEventList() {
		return mainDbMapper.getCalEventList();
	}
	   
    @Override
    public ProvideRandomCpnRVO chkDownloadCpn(ProvideRandomCpnSVO svo) {
        ProvideRandomCpnRVO result = new ProvideRandomCpnRVO();
        
        if(null != svo) {
           // if(StringUtil.isEmpty(svo.getCstId())) {
                // 고객 아이디가 없을 경우 프로모션 대상 아님
                //result.setPromoTargetYn(false);
                //result.setPromoTargetRsn("로그인 후 이용 가능합니다.");
                //result.setResultGu("201");
                
                //return result;
            //}
            
         // 임직원 여부 확인
            /**
            if(StringUtil.isNotEmpty(svo.getEmYn())) {
                if("Y".equals(svo.getEmYn())) {
                    // 임직원인 경우 프로모션 대상 아님
                    result.setPromoTargetYn(false);
                    result.setPromoTargetRsn("임직원은 참여하실 수 없습니다.");
                    result.setCstId(svo.getCstId());
                    result.setEmYn("Y");
                    result.setResultGu("202");
                    
                    return result;
                }
                
            } else {
                // 임직원 여부 값이 없을 경우 고객 아이디로 임직원 여부 조회 
                String emYn = mainDbMapper.getEmYn(svo.getCstId());
                
                if(StringUtil.isNotEmpty(emYn) && "Y".equals(emYn)) {
                    result.setPromoTargetYn(false);
                    result.setPromoTargetRsn("임직원은 참여하실 수 없습니다.");
                    result.setCstId(svo.getCstId());
                    result.setEmYn("Y");
                    result.setResultGu("202");
                    
                    return result;
                }
            }
             **/
            
            if(StringUtil.isNotEmpty(svo.getIntgEventId())) {
                List<Map<String, Object>> cpnInfoList = new ArrayList<Map<String, Object>>();
                List<Map<String, Object>> cpnCntList = new ArrayList<Map<String, Object>>();
                List<Map<String, Object>> cpnCntList2 = new ArrayList<Map<String, Object>>();
                List<String> cpnList = new ArrayList<String>();
                Map<String, Object> paramMap = new HashMap<String, Object>();
                
                try {
                    cpnInfoList = mainDbMapper.getRandomCpnList(svo.getIntgEventId()); 
                    
                    if(null != cpnInfoList && 0 < cpnInfoList.size()) {
                        LOG.info("randomcpnsize : " + cpnInfoList.size());
                        for(int i=0; i < cpnInfoList.size(); i++) {
                            cpnList.add(String.valueOf(cpnInfoList.get(i).get("CPN_ID")));
                            
                            if(90 == Integer.parseInt(String.valueOf(cpnInfoList.get(i).get("OFR_AMT")))) {
                                paramMap.put("cpn90", String.valueOf(cpnInfoList.get(i).get("CPN_ID")));
                            } else if(50 == Integer.parseInt(String.valueOf(cpnInfoList.get(i).get("OFR_AMT")))) {
                                paramMap.put("cpn50", String.valueOf(cpnInfoList.get(i).get("CPN_ID")));
                            } else if(30 == Integer.parseInt(String.valueOf(cpnInfoList.get(i).get("OFR_AMT")))) {
                                paramMap.put("cpn25", String.valueOf(cpnInfoList.get(i).get("CPN_ID")));
                            } else if(20 == Integer.parseInt(String.valueOf(cpnInfoList.get(i).get("OFR_AMT")))) {
                                paramMap.put("cpn10", String.valueOf(cpnInfoList.get(i).get("CPN_ID")));
                            } else {
                                paramMap.put("cpn5", String.valueOf(cpnInfoList.get(i).get("CPN_ID")));
                            }
                        }
                        
                        paramMap.put("intgEventId", svo.getIntgEventId());
                        paramMap.put("cpnList", cpnList);
                        if(null != svo.getCstId() && !"".equals(svo.getCstId()) && 0 < svo.getCstId().length()) {
                            paramMap.put("cstId", svo.getCstId());
                        }
                        paramMap.put("cpn90Cnt", Integer.parseInt(cpn90Cnt));
                        paramMap.put("cpn50Cnt", Integer.parseInt(cpn50Cnt));
                        paramMap.put("cpn25Cnt", Integer.parseInt(cpn25Cnt));
                        paramMap.put("cpn10Cnt", Integer.parseInt(cpn10Cnt));
                        paramMap.put("cpn5Cnt", Integer.parseInt(cpn5Cnt));
                        
                        // 이미 받은 쿠폰이 있는지 먼저 확인
                        if(null != svo.getCstId() && !"".equals(svo.getCstId()) && 0 < svo.getCstId().length()) {
                            cpnCntList = mainDbMapper.getRandomCpnPrvsCnt(paramMap);
                        }
                        
                        Map<String, Object> chkMap = new HashMap<String, Object>();
                        chkMap.put("intgEventId", svo.getIntgEventId());
                        if(null != cpnCntList && 0 < cpnCntList.size()) {
                            chkMap.put("cpnId", cpnCntList.get(0).get("CPN_ID"));
                            
                            Map<String, Object> resultMap = new HashMap<String, Object>();
                            resultMap = mainDbMapper.chkCpnRate(chkMap);
                            
                            paramMap.remove("cstId");
                            cpnCntList2 = mainDbMapper.getRandomCpnPrvsCnt(paramMap);

                            
                            if(null != resultMap && 0 < resultMap.size()) {
                                result.setPromoTargetYn(false);
                                result.setPromoTargetRsn("이미 쿠폰을 지급 받으셨습니다.");
                                result.setRandomRate(Integer.parseInt(String.valueOf(resultMap.get("OFR_AMT"))));
                                result.setResultGu("999");
                                
                                return result;
                            } else {
                            	LOG.error("ERROR 202 : 조회 과정에서 오류가 발생되었습니다. - 쿠폰 할인율 정보 조회 오류");
                                result.setPromoTargetYn(false);
                                result.setPromoTargetRsn("조회 과정에서 오류가 발생되었습니다.");
                                result.setResultGu("202");
                                
                                return result;
                            }
                        } else {
                            List<Map<String, Object>> chkList = new ArrayList<Map<String, Object>>();
                            List<String> chkCpnList = new ArrayList<String>();

                            if(null != svo.getIntgEventId() && !"".equals(svo.getIntgEventId()) && 0 < svo.getIntgEventId().length()) {
                                // 이벤트 아이디가 있을 경우 먼저 선착순 마감 여부 확인 진행
                                chkList = mainDbMapper.getRandomCpnList(svo.getIntgEventId());

                                if(null != chkList && 0 < chkList.size()) {
                                    for(int i=0; i < chkList.size(); i++) {
                                        chkCpnList.add(String.valueOf(chkList.get(i).get("CPN_ID")));
                                    }

                                    if(null != chkCpnList && 0 < chkCpnList.size()) {
                                        Map<String, Object> chkCntMap = new HashMap<String, Object>();
                                        chkCntMap.put("cpnList", chkCpnList);
                                        chkCntMap.put("intgEventId", svo.getIntgEventId());

                                        Map<String, Object> resultCnt = new HashMap<String, Object>();
                                        resultCnt = mainDbMapper.chkCntList(chkCntMap);

                                        if(null != resultCnt && 0 < resultCnt.size()) {
                                            int chkCnt = 0;
                                            chkCnt = Integer.parseInt(cpn90Cnt) + Integer.parseInt(cpn50Cnt) + Integer.parseInt(cpn25Cnt) + Integer.parseInt(cpn10Cnt) + Integer.parseInt(cpn5Cnt);
                                            if(Integer.parseInt(String.valueOf(resultCnt.get("CNT"))) >= chkCnt) {
                                                // 조회된 수량이 쿠폰의 전체 수량보다 크거나 같으면 선착순 마감 상태
                                            	LOG.error("ERROR 997 : 선착순 마감");
                                                result.setResultGu("997");
                                                result.setPromoTargetYn(false);
                                                result.setPromoTargetRsn("선착순 마감");

                                                return result;
                                            } else {
                                                // 보유 쿠폰이 없다면 프로모션 추첨 대상
                                                result.setPromoTargetYn(true);
                                                result.setPromoTargetRsn("프로모션 추첨 대상입니다.");
                                                result.setResultGu("200");
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                    	LOG.error("ERROR 202 : 지급 가능한 쿠폰 정보가 없습니다.");
                        result.setPromoTargetYn(false);
                        result.setPromoTargetRsn("지급 가능한 쿠폰 정보가 없습니다.");
                        result.setResultGu("202");
                    }
                } catch(Exception e) {
                	LOG.error("ERROR 202 : 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
                    result.setPromoTargetYn(false);
                    result.setPromoTargetRsn("조회 과정에서 오류가 발생되었습니다.");
                    result.setResultGu("202");
                }
            }
            
        } else {
        	LOG.error("ERROR 202 : 조회에 필요한 정보가 없습니다.");
            result.setPromoTargetYn(false);
            result.setPromoTargetRsn("조회에 필요한 정보가 없습니다.");
            result.setResultGu("202");
        }
        
        return result;
    }

    /**
     * 랜덤 프로모션 쿠폰 지급 처리 추가
     * @author Andrew Kim
     * @since 2022. 04.26.
     * @return
     */
    @Override
    public ProvideRandomCpnRVO provideRandomCoupon(ProvideRandomCpnSVO svo) {
        ProvideRandomCpnRVO result = new ProvideRandomCpnRVO();
		boolean diff = diffYn(7, 1);

        String aCpn90Cnt = cpn90Cnt;
        String aCpn50Cnt = cpn50Cnt;
        String aCpn25Cnt = cpn25Cnt;
        String aCpn10Cnt = cpn10Cnt;
        String aCpn5Cnt = cpn5Cnt;

		if(diff) {
			aCpn90Cnt = String.valueOf(15);
			aCpn50Cnt = String.valueOf(30);
			aCpn25Cnt = String.valueOf(50);
			aCpn10Cnt = String.valueOf(100);
			aCpn5Cnt = String.valueOf(2805);
		}

        // 고객 아이디로 프로모션 기간 내 신규 가입 여부, 임직원 여부, 동일 프로모션으로 발급받은 쿠폰 보유 유무 확인
        // 로그인 여부 확인
        if(null != svo) {
            if(StringUtil.isEmpty(svo.getCstId())) {
                // 고객 아이디가 없을 경우 프로모션 대상 아님
                result.setPromoTargetYn(false);
                result.setPromoTargetRsn("로그인 후 이용 가능합니다.");
                result.setResultGu("201");
                
                return result;
            }
            
            // 임직원 여부 확인 
            if(StringUtil.isNotEmpty(svo.getEmYn())) {
                if("Y".equals(svo.getEmYn())) {
                    // 임직원인 경우 프로모션 대상 아님
                    result.setPromoTargetYn(false);
                    result.setPromoTargetRsn("임직원은 참여하실 수 없습니다.");
                    result.setCstId(svo.getCstId());
                    result.setEmYn("Y");
                    result.setResultGu("202");
                    
                    return result;
                }
                
            } else {
                // 임직원 여부 값이 없을 경우 고객 아이디로 임직원 여부 조회 
                String emYn = mainDbMapper.getEmYn(svo.getCstId());
                
                if(StringUtil.isNotEmpty(emYn) && "Y".equals(emYn)) {
                    result.setPromoTargetYn(false);
                    result.setPromoTargetRsn("임직원은 참여하실 수 없습니다.");
                    result.setCstId(svo.getCstId());
                    result.setEmYn("Y");
                    result.setResultGu("202");
                    
                    return result;
                }
            }
            
            // 이벤트 아이디로 쿠폰 정보 조회
            if(StringUtil.isNotEmpty(svo.getIntgEventId())) {
                // 프로모션을 통해 일단위 지급된 개별 랜덤 쿠폰 수량 조회 - 하루 총 3,000장 / 90% - 15장, 50% - 30장, 25% - 50장, 10% - 100장, 10% - 2805장
				// 7월 프로모션 시 수량 변경 - 하루 총 3,000장 / 90% - 5장, 50% - 10장, 30% - 30장, 20% - 200장, 15% - 2755장
                // 지급 가능 수량이 남아 있는 경우 랜덤 추첨 진행 
                List<Map<String, Object>> cpnInfoList = new ArrayList<Map<String, Object>>();
                List<Map<String, Object>> cpnCntList = new ArrayList<Map<String, Object>>();
                List<String> cpnList = new ArrayList<String>();
                Map<String, Object> paramMap = new HashMap<String, Object>();
                
                try {
                    cpnInfoList = mainDbMapper.getRandomCpnList(svo.getIntgEventId()); 
                    // 쿠폰 정보가 있을 경우 개별 쿠폰의 일별 지급 수량 조회 
                    if(null != cpnInfoList && 0 < cpnInfoList.size()) {
                        LOG.info("randomcpnsize : " + cpnInfoList.size());
                        for(int i=0; i < cpnInfoList.size(); i++) {
                            cpnList.add(String.valueOf(cpnInfoList.get(i).get("CPN_ID")));

                            if(diff) {
								if (90 == Integer.parseInt(String.valueOf(cpnInfoList.get(i).get("OFR_AMT")))) {
									paramMap.put("cpn90", String.valueOf(cpnInfoList.get(i).get("CPN_ID")));
								} else if (50 == Integer.parseInt(String.valueOf(cpnInfoList.get(i).get("OFR_AMT")))) {
									paramMap.put("cpn50", String.valueOf(cpnInfoList.get(i).get("CPN_ID")));
								} else if (30 == Integer.parseInt(String.valueOf(cpnInfoList.get(i).get("OFR_AMT")))) {
									paramMap.put("cpn25", String.valueOf(cpnInfoList.get(i).get("CPN_ID")));
								} else if (15 == Integer.parseInt(String.valueOf(cpnInfoList.get(i).get("OFR_AMT")))) {
									paramMap.put("cpn10", String.valueOf(cpnInfoList.get(i).get("CPN_ID")));
								} else {
									paramMap.put("cpn5", String.valueOf(cpnInfoList.get(i).get("CPN_ID")));
								}
							} else {
								if (90 == Integer.parseInt(String.valueOf(cpnInfoList.get(i).get("OFR_AMT")))) {
									paramMap.put("cpn90", String.valueOf(cpnInfoList.get(i).get("CPN_ID")));
								} else if (50 == Integer.parseInt(String.valueOf(cpnInfoList.get(i).get("OFR_AMT")))) {
									paramMap.put("cpn50", String.valueOf(cpnInfoList.get(i).get("CPN_ID")));
								} else if (30 == Integer.parseInt(String.valueOf(cpnInfoList.get(i).get("OFR_AMT")))) {
									paramMap.put("cpn25", String.valueOf(cpnInfoList.get(i).get("CPN_ID")));
								} else if (20 == Integer.parseInt(String.valueOf(cpnInfoList.get(i).get("OFR_AMT")))) {
									paramMap.put("cpn10", String.valueOf(cpnInfoList.get(i).get("CPN_ID")));
								} else {
									paramMap.put("cpn5", String.valueOf(cpnInfoList.get(i).get("CPN_ID")));
								}
							}
                        }
                        
                        paramMap.put("intgEventId", svo.getIntgEventId());
                        paramMap.put("cpnList", cpnList);
                        paramMap.put("cstId", svo.getCstId());
                        paramMap.put("cpn90Cnt", Integer.parseInt(aCpn90Cnt));
                        paramMap.put("cpn50Cnt", Integer.parseInt(aCpn50Cnt));
                        paramMap.put("cpn25Cnt", Integer.parseInt(aCpn25Cnt));
                        paramMap.put("cpn10Cnt", Integer.parseInt(aCpn10Cnt));
                        paramMap.put("cpn5Cnt", Integer.parseInt(aCpn5Cnt));
                        
                        // 이미 받은 쿠폰이 있는지 먼저 확인 
                        cpnCntList = mainDbMapper.getRandomCpnPrvsCnt(paramMap);
                        
                        if(null != cpnCntList && 0 < cpnCntList.size()) {
                            result.setPromoTargetYn(false);
                            result.setPromoTargetRsn("이미 쿠폰을 지급 받으셨습니다.");
                            result.setResultGu("999");
                        } else {
                            Map<String, Object> chkRegYn = new HashMap<String, Object>();
                            chkRegYn = mainDbMapper.selectRegYn(paramMap);
                            
                            if(null != chkRegYn && 0 < chkRegYn.size()) {
                            
                                if("0".equals(String.valueOf(chkRegYn.get("CNT")))) {
                                    // 이벤트 기간동안 참여한 회원이 아니므로 프로모션 참여 불가 처리 
                                    result.setPromoTargetYn(false);
                                    result.setPromoTargetRsn("기존 회원은 참여가 불가능합니다.");
                                    result.setResultGu("202");
                                    
                                    return result;
                                } else {
                                    // 동일 query에서 고객아이디를 제외하고 쿠폰 지급 수량 조회 
                                    paramMap.remove("cstId");
                                    
                                    try {
                                        cpnCntList = mainDbMapper.getRandomCpnPrvsCnt(paramMap);
                                        
                                        Map<String, Object> insertMap = new HashMap<String, Object>();
                                        String except = "";
                                        String rate = "";
                                        
                                        // 쿠폰 지급 수량 정보가 있을 경우 프로모션 추첨 가능 여부 확인
                                        if(null != cpnCntList && 0 < cpnCntList.size()) {
                                            // 일 지급 수량이 남은 쿠폰 및 일일 전체 지급 수량 조회 후 지급 수량이 남지 않은 쿠폰은 랜덤 추첨 대상에서 제외 
                                            //int totalCnt = 0, cpn90Cnt = 0, cpn50Cnt = 0, cpn20Cnt = 0, cpn15Cnt = 0, cpn10Cnt = 0;
                                            StringBuilder strBuilder = new StringBuilder();
                                            
                                            for(int i=0; i < cpnCntList.size(); i++) {
                                                if(null != cpnCntList.get(i).get("CPN_ID") && !"".equals(cpnCntList.get(i).get("CPN_ID"))) {
                                                    if(paramMap.get("cpn90").equals(cpnCntList.get(i).get("CPN_ID")) && "N".equals(cpnCntList.get(i).get("RANDOM_YN"))) {
                                                        strBuilder.append("1");
                                                    }
                                                    
                                                    if(paramMap.get("cpn50").equals(cpnCntList.get(i).get("CPN_ID")) && "N".equals(cpnCntList.get(i).get("RANDOM_YN"))) {
                                                        strBuilder.append("2");
                                                    }
                                         
                                                    if(paramMap.get("cpn25").equals(cpnCntList.get(i).get("CPN_ID")) && "N".equals(cpnCntList.get(i).get("RANDOM_YN"))) {
                                                        strBuilder.append("3");
                                                    }
                                                    
                                                    if(paramMap.get("cpn10").equals(cpnCntList.get(i).get("CPN_ID")) && "N".equals(cpnCntList.get(i).get("RANDOM_YN"))) {
                                                        strBuilder.append("4");
                                                    }
                                                    
                                                    if(paramMap.get("cpn5").equals(cpnCntList.get(i).get("CPN_ID")) && "N".equals(cpnCntList.get(i).get("RANDOM_YN"))) {
                                                        strBuilder.append("5");
                                                    }
                                                }
                                            }
                                            
                                            except = strBuilder.toString();
                                            LOG.info("exceptString : " + except);
                                            LOG.info("exceptStringSize : " + except.length());
                                            
                                            // 제외 대상이 있고 만약 모두 제외 대상이라면 쿠폰이 전량 소진된 것이므로 쿠폰 소진 안내 
                                            if(null != except && !"".equals(except) && 0 < except.length() && 5 == except.length() && except.contains("1") && except.contains("2") && except.contains("3") && except.contains("4") && except.contains("5")) {
                                                result.setPromoTargetYn(false);
                                                result.setPromoTargetRsn("앗, 오늘의 랜덤 쿠폰 선착순 마감되었습니다.");
                                                result.setResultGu("998");
                                                
                                                return result;
                                            } else {
                                                // 소진되지 않은 쿠폰이 있을 경우에는 랜덤 추첨 진행
                                                rate = randomDsnRate(3000, except);
                                                LOG.info("randomcpn rate : " + rate);
                                                
                                                if(null != rate && !"".equals(rate)) {
                                                    insertMap = insertCpnMap(rate, cpnInfoList);
                                                }
                                            }
                                            
                                        } else {
                                            // 지급된 이력이 없을 경우 최초이므로 무조건 입력
                                            rate = randomDsnRate(3000, except);
                                            LOG.info("randomcpn rate : " + rate);
                                            
                                            if(null != rate && !"".equals(rate)) {
                                                insertMap = insertCpnMap(rate, cpnInfoList);
                                            }
                                        }
                                        
                                        if(null != insertMap && null != insertMap.get("iseAftUsePssDdTpCd") && !"".equals(insertMap.get("iseAftUsePssDdTpCd")) && "20".equals(insertMap.get("iseAftUsePssDdTpCd"))) {
                                            Calendar cal = Calendar.getInstance();
                                            cal.set(Calendar.HOUR_OF_DAY , 0);
                                            cal.set(Calendar.MINUTE , 0);
                                            cal.set(Calendar.SECOND , 0);
                                            insertMap.put("usePssBgnDtm", new Date(cal.getTimeInMillis()));
                                            cal.add(Calendar.DATE, Integer.parseInt(String.valueOf(insertMap.get("iseAftUsePssAddDdCunt"))));
                                            cal.set(Calendar.HOUR_OF_DAY , 23);
                                            cal.set(Calendar.MINUTE , 59);
                                            cal.set(Calendar.SECOND , 59);
                                            insertMap.put("usePssClDtm", new Date(cal.getTimeInMillis()));
                                        } else {
                                            // 입력 대상 데이터가 있어야 날짜 설정 가능, 입력 대상 데이터가 없을 경우에는 오류로 처리
                                            if(null != insertMap) {
                                                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
                                                Date sDate = null, eDate = null;
                                                
                                                try {
                                                    sDate = sdf.parse(String.valueOf(insertMap.get("usePssBgnDtm")));
                                                    eDate = sdf.parse(String.valueOf(insertMap.get("usePssClDtm")));
                                                } catch(Exception e) {
                                                    LOG.error("ERROR : " + e.toString());
                                                    result.setPromoTargetYn(false);
                                                    result.setPromoTargetRsn("날짜 설정 과정에서 오류가 발생되었습니다.");
                                                    result.setResultGu("202");
                                                    
                                                    return result;
                                                }
                                                insertMap.put("usePssBgnDtm", sDate);
                                                insertMap.put("usePssClDtm", eDate);
                                            } else {
                                            	LOG.error("ERROR 202 : 입력 대상 데이터가 없습니다.");
                                                result.setPromoTargetYn(false);
                                                result.setPromoTargetRsn("입력 대상 데이터가 없습니다.");
                                                result.setResultGu("202");
                                                return result;
                                            }
                                        }
                                        
                                        insertMap.put("intgEventId", svo.getIntgEventId());
                                        insertMap.put("iseCstId", svo.getCstId());
                                        insertMap.put("cpnCnvStsCd", "20");
                                        insertMap.put("instprId", svo.getInstprId());
                                        insertMap.put("mdfprId", svo.getMdfprId());
                                        
                                        try {
                                            mainDbMapper.insertRandomCpn(insertMap);
                                            
                                            result.setIntgEventId(svo.getIntgEventId());
                                            result.setPromoTargetYn(true);
                                            result.setPromoTargetRsn("쿠폰이 발급되었습니다.");
                                            result.setCstId(svo.getCstId());
                                            result.setEmYn("N");
                                            result.setRandomRate(Integer.parseInt(rate));
                                            
                                            return result;
                                        } catch(Exception e) {
                                            LOG.error("ERROR insert randomcpn : " + e.toString());
                                            result.setPromoTargetYn(false);
                                            result.setPromoTargetRsn("쿠폰 정보 입력 과정에서 오류가 발생되었습니다.");
                                            result.setResultGu("202");
                                            
                                            return result;
                                        }
                                        
                                    } catch(Exception e) {
                                        LOG.error("ERROR select possible randomcpn count : " + e.toString());
                                        result.setPromoTargetYn(false);
                                        result.setPromoTargetRsn("오류가 발생되었습니다. - " + e.toString());
                                        result.setResultGu("202");
                                        
                                        return result;
                                    }
                                }
                            } else {
                            	LOG.error("ERROR 202 : 오류가 발생되었습니다. - 쿠폰 다운로드 여부 확인 불가");
                                result.setPromoTargetYn(false);
                                result.setPromoTargetRsn("오류가 발생되었습니다.");
                                result.setResultGu("202");
                                
                                return result;
                            }
                            
                        }
                        
                    } else {
                    	LOG.error("ERROR 202 : 지급 가능한 쿠폰 정보가 없습니다.");
                        result.setPromoTargetYn(false);
                        result.setPromoTargetRsn("지급 가능한 쿠폰 정보가 없습니다.");
                        result.setResultGu("202");
                        
                        return result;
                    }
                } catch(Exception e) {
                    LOG.error("ERROR select randomcpn info : " + e.toString());
                    result.setPromoTargetYn(false);
                    result.setPromoTargetRsn("오류가 발생되었습니다. - " + e.toString());
                    result.setResultGu("202");
                    
                    return result;
                }
                
            } else {
            	LOG.error("ERROR 202 : 프로모션 참여에 필요한 정보가 없습니다. - 프로모션 아이디 없음");
                result.setPromoTargetYn(false);
                result.setPromoTargetRsn("프로모션 참여에 필요한 정보가 없습니다.");
                result.setResultGu("202");
                
                return result;
            }
            
        } else {
            // 필수값이 없을 경우 프로모션 처리 불가 
        	LOG.error("ERROR 202 : 프로모션 참여에 필요한 필수값이 없습니다.");
            result.setPromoTargetYn(false);
            result.setPromoTargetRsn("프로모션 참여에 필요한 필수값이 없습니다.");
            result.setResultGu("202");
            
            return result;
        }
        
        return result;
    }

    public boolean diffYn(int month, int day) {
		boolean result = false;

    	MonthDay monday = MonthDay.now();
		MonthDay aimday = MonthDay.of(month,day);
		int diff = monday.compareTo(aimday);

		if(diff < 0) {
			result = true;
		}

		return result;
	}
    
    public String randomDsnRate(int repeat, String except) {
        String result = "";
        double lucky, rate1 = 0.002, rate2 = 0.003, rate3 = 0.01, rate4 = 0.067, rate5 = 1;
		boolean diff = false;

		diff = diffYn(7, 1);

		// 7월 1일 이전이면 6월 기준의 비율 적용
		if(diff) {
			rate1 = 0.005;
			rate2 = 0.03;
			rate3 = 0.05;
			rate4 = 0.07;
		}
        
        try {
            lucky = new SecureRandom().nextDouble();
            LOG.info("randomcpn_lucky : " + lucky);
            
            if(null != except && !"".equals(except) && 0 < except.length()) {
                if(1 == except.length()) {
                    rate4 = 1;
                }
                
                if(2 == except.length()) {
                    rate4 = 1;
                    rate3 = 1;
                }
                
                if(3 == except.length()) {
                    rate4 = 1;
                    rate3 = 1;
                    rate2 = 1;
                }
                
                if(4 == except.length()) {
                    rate4 = 1;
                    rate3 = 1;
                    rate2 = 1;
                    rate1 = 1;
                }
                
                // 제외 대상이 있을 경우 해당 항목 제외하고 확인 
                if(!except.contains("5")) {
                    if(lucky < rate5) {
                    	if(diff) {
                    	    result = "10";
						} else {
							result = "15";
						}
                    }
                }
                
                if(!except.contains("4")) {
                    if(lucky < rate4) {
                    	if(diff) {
                    	    result = "15";
						} else {
							result = "20";
						}
                    }
                }
                
                if(!except.contains("3")) {
                    if(lucky < rate3) { result = "30"; }
                }
                
                if(!except.contains("2")) {
                    if(lucky < rate2) { result = "50"; }
                }
                
                if(!except.contains("1")) {
                    if(lucky < rate1) { result = "90"; }
                }
            } else { 
                // 제외 대상이 없으면 모두 확인 
                if(lucky < rate5) { if(diff) { result = "10"; } else { result = "15"; } }
                if(lucky < rate4) { if(diff) { result = "15"; } else { result = "20"; } }
                if(lucky < rate3) { result = "30"; }
                if(lucky < rate2) { result = "50"; }
                if(lucky < rate1) { result = "90"; }
            }
            
            if(null != result && !"".equals(result) && 0 < result.length()) {
                
            } else {
                if(repeat == 0) {
                    return result;
                } else {
                    LOG.info("randomrepeat : " + repeat);
                    LOG.info("except : " + except);
                    randomDsnRate(repeat - 1, except);
                }
            }
        } catch(Exception e) {
            LOG.error("randomcpn_randomrate_error : " + e.toString());
        }
        
        return result;
    }
    
    public Map<String, Object> insertCpnMap(String rate, List<Map<String, Object>> cpnList) {
        Map<String, Object> resultMap = new HashMap<String, Object>();
        
        if(null != rate && !"".equals(rate) && 0 < rate.length()) {
            if(null != cpnList && 0 < cpnList.size()) {
                for(int i=0; i < cpnList.size(); i++) {
                    if(rate.equals(String.valueOf(cpnList.get(i).get("OFR_AMT")))) {
                        resultMap.put("cpnId", cpnList.get(i).get("CPN_ID"));
                        resultMap.put("shopBrnAmt", cpnList.get(i).get("SHOP_BRN_AMT"));
                        resultMap.put("dlrBrnAmt", cpnList.get(i).get("DLR_BRN_AMT"));
                        resultMap.put("cpnPaymMtdTpCd", cpnList.get(i).get("CPN_PAYM_MTD_TP_CD"));
                        resultMap.put("dsnAmt", cpnList.get(i).get("OFR_AMT"));
                        resultMap.put("iseAftUsePssDdTpCd", cpnList.get(i).get("ISE_AFT_USE_PSS_DD_TP_CD"));
                        resultMap.put("iseAftUsePssAddDdCunt", cpnList.get(i).get("ISE_AFT_USE_PSS_ADD_DD_CUNT"));
                        resultMap.put("usePssBgnDtm", cpnList.get(i).get("USE_PSS_BGN_DTM"));
                        resultMap.put("usePssClDtm", cpnList.get(i).get("USE_PSS_CL_DTM"));

                        break;
                    }
                }
            }
        }
        
        return resultMap;
    }
	
	 /**
     * @Author Soulers
     * @Date 2022-05-23
     * @Desc 기부 가능 주문 리스트 조회
     * @return
     */
     @Override
     public List<PromotionCntbtnRVO> getCntbtnList(PromotionCntbtnSVO svo) throws RestException {           
         return mainDbMapper.getCntbtnList(svo);
     }
     
     /**
     * @Author Soulers
     * @Date 2022-05-23
     * @Desc 기부 현황 조회
     * @return
     */
     @Override
     public PromotionCntbtnRVO getCntbtnAmtSum(PromotionCntbtnSVO svo) throws RestException {       
         
         // 전체
         PromotionCntbtnRVO rvo = mainDbMapper.getCntbtnAmtSum(svo);
         
         // 개별
         if (StringUtils.isNotBlank(svo.getCstId())) {
             PromotionCntbtnRVO rvo2 = mainDbMapper.getCntbtnAmt(svo);
             rvo.setCntbtnAmt(rvo2.getCntbtnAmt());
             rvo.setCntbtnAmtCnt(rvo2.getCntbtnAmtCnt());
         } 
        
         return rvo;
     }
     
     /**
      * [메소드 설명]
      * [params 설명]
      * [return 설명]
      * [throws 설명]
      * @see com.kth.nkshop.emtc.cstord.api.service.PromotionService#entryCntbtnPromotion(com.kth.nkshop.emtc.domain.dsp.promotion.PromotionCntbtnSVO)
      */
      @Override
      public EntryCustomerSaveRVO  entryCntbtnPromotion(EntryCustomerSaveSVO  svo) throws RestException {
          
          EntryCustomerSaveRVO rvo = new EntryCustomerSaveRVO();
          
          PromotionCntbtnSVO pSvo = new PromotionCntbtnSVO();
          pSvo.setCstId(svo.getCstId());
          
          // 응모 처리 전 이벤트 마감인지 체크
          EventValidationSVO validateSVO = new EventValidationSVO();
          validateSVO.setIntgEventId(svo.getIntgEventId());
          
          PromotionRVO promotion = dspDbMapper.getPromotionInfo(validateSVO);
          
          if(promotion == null) {
              rvo.setExpire(true); // 프로모션 만료
              rvo.setEntry(false);
              return rvo;
          }else {
              rvo.setExpire(false);
          }
          
          // 나의 기부 내역 조회
          PromotionCntbtnRVO pRvo =  getCntbtnAmtSum(pSvo);
          
          // 기부 한도 체크
          if(pRvo.getCntbtnAmtSum() >= 20000000) {
              rvo.setAbleToEntry(false);
              rvo.setEntry(false);
              return rvo;
          }else {
              rvo.setAbleToEntry(true);
          }
          
          // 기부 이력 체크
          if(pRvo.getCntbtnAmtCnt() > 0) {
              rvo.setGvHstyYn(true);
          }else {
              rvo.setGvHstyYn(false);
          }

          // 기부 가능 리스트 조회         
          List<PromotionCntbtnRVO> list = getCntbtnList(pSvo);
          
          // 미 기부 건수 유무
          if (list.size() > 0) {
              rvo.setGvBfrYn(true);
          }else {
              rvo.setGvBfrYn(false);
          }
          
          // 기부 가능 건수 있을때만 실행
          if(rvo.getGvBfrYn()) {
              
              int count = 1;
              
              for(int i=0; i < list.size(); i++) {
                  
                  // 통합 행사응모 고객 마스터(MKT_EVENT_APLCT_CST_M) and 응모이벤트정보동의이력(EMC_APLCT_EVENT_INFO_AGRM_H) 둘 다 정상적으로 등록된후
                  //  기부 프로모션의 기부 하기 진행
                  //if( mainDbMapper.entryPromotion(svo) > 0 && mainDbMapper.eventInfoAgreeInfo(svo) > 0)  {
                  svo.setOrdId(list.get(i).getOrgOrdId());
                  //svo.setOrdDtm(list.get(i).getOrdDtm()); // 묶음 주문 일때, 주문 일자를 뭘 넣을지 몰라서 전부 안 넣음
                  
                  if( mainDbMapper.entryPromotion(svo) > 0)  {
                          
                      rvo.setEntry(true); // 응모 완료
                      
                      // 기부 진행
                      pSvo.setIntgEventId(svo.getIntgEventId());
                      //pSvo.setOrdId(list.get(i).getOrdId()); // 묶음 주문 일때, 주문 아이디를 뭘 넣을지 몰라서 전부 안 넣음
                      pSvo.setOrgOrdId(list.get(i).getOrgOrdId());
                      //pSvo.setOrdDtm(list.get(i).getOrdDtm()); // 묶음 주문 일때, 주문 일자를 뭘 넣을지 몰라서 전부 안 넣음
                      pSvo.setInstprId(svo.getInstprId());
                      pSvo.setMdfprId(svo.getMdfprId());
                      
                      LOG.info("IntgEventId: {}, OrdId: {}, OrdDtm: {}", pSvo.getIntgEventId(), pSvo.getOrgOrdId(), pSvo.getOrdDtm());
                      
                      if(mainDbMapper.entryCntbtnPromotion(pSvo) > 0) { // 기부 성공
                          rvo.setGvSuccCnt(count++);
                          rvo.setGvSuccAmt(rvo.getGvSuccCnt() * 1000);
                      }else {
                          rvo.setEntry(false);
                      }
                      
                  } else {
                      rvo.setEntry(false);
                  }       
              }
          }else {
              rvo.setEntry(false);
          }
          return rvo;
      }

  	private boolean checkPerCnt(List<HaveCouponRVO> hasCoupon, HaveCouponRVO stdCpn, BigDecimal perCnt, boolean isCoupon) {
  		int stdTermVal = 0;
  		int cpnTermVal = 0;
  		String termCaseVal = stdCpn.getPrtcCclTpCd();
  		switch (termCaseVal) {
  		case "10":
  			stdTermVal = 1;
  			break;
  		case "20":
  			stdTermVal = 7;
  			break;
  		case "30":
  			stdTermVal = 30;
  			break;
  		case "40":
  			stdTermVal = 90;
  			break;
  		case "50":
  			stdTermVal = 365;
  			break;
  		default:
  			stdTermVal = 0;
  			break;
  		}
  		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
  		Calendar calendar2 = Calendar.getInstance();
  		try {
  			calendar2.setTime(sdf.parse(sdf.format(new Date())));
  		} catch (ParseException e) {
  			calendar2.setTime(new Date());
  		}
  		if(stdTermVal == 30) {
  			calendar2.add(Calendar.MONTH, -1);
  		} else if(stdTermVal == 90) {
  			calendar2.add(Calendar.MONTH, -3);
  		} else if(stdTermVal == 365) {
  			calendar2.add(Calendar.YEAR, -1);
  		} else {
  			calendar2.add(Calendar.DATE, (stdTermVal * -1));
  		}
  		for (HaveCouponRVO cpn : hasCoupon) {
  			Calendar calendar1 = Calendar.getInstance();
  			calendar1.setTime(cpn.getInstDtm());
  			if (calendar1.compareTo(calendar2) > 0) {
  				cpnTermVal++;
  				if (new BigDecimal(cpnTermVal).compareTo(perCnt) > -1) {
//  					if(isCoupon) throw new RestException(HttpStatus.BAD_REQUEST, "기간 내 가능한 모든 쿠폰을 다운받으셨습니다.");
//  					else throw new RestException(HttpStatus.BAD_REQUEST, "기간 내 가능한 모든 적립금을 다운받으셨습니다.");
  					if(isCoupon) return false;
  				}
  			}
  		}
  		return true;
  	}
  	
  	@Override
  	public PromotionWinnerChkRVO winnerCheckPromotion(PromotionWinnerChkSVO svo) {
  		PromotionWinnerChkRVO data = new PromotionWinnerChkRVO();
  		String entryYn = "N";
  		List<PromotionGiveAwayRVO> giveAways = new ArrayList<PromotionGiveAwayRVO>();
  		
  		// 응모행사ID 있는 경우
  		if(StringUtil.isNotEmpty(svo.getIntgEventIdForEntry())) entryYn = mainDbMapper.entryCheck(svo);
  		// 추첨행사ID 있는 경우
  		if(svo.getIntgEventIdsForDraw() != null && svo.getIntgEventIdsForDraw().size() > 0) giveAways = mainDbMapper.winnerCheck(svo);
  		
  		data.setEntryYn(entryYn);
  		
  		if(giveAways.size() > 0) {
  			data.setWinnerYn("Y");
  			data.setWinnerList(giveAways);
  		} else {
  			data.setWinnerYn("N");
  		}
  		
  		return data;
  	}

}
