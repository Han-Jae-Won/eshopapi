package com.kth.nkshop.emtc.dsp.api.service.impl;

import static com.kth.nkshop.emc.common.util.CodeConstants.ALL_CARD_EVENT_TP_CD_10;
import static com.kth.nkshop.emc.common.util.CodeConstants.ALL_CARD_EVENT_TP_CD_20;
import static com.kth.nkshop.emc.common.util.CodeConstants.ALL_CARD_EVENT_TP_CD_30;
import static com.kth.nkshop.emc.common.util.CodeConstants.ALL_CARD_EVENT_TP_CD_90;
import static com.kth.nkshop.emc.common.util.CodeConstants.AP_STD_TP_CD_10;
import static com.kth.nkshop.emc.common.util.CodeConstants.AP_STD_TP_CD_20;
import static com.kth.nkshop.emc.common.util.CodeConstants.BHVR_TP_CD_10;
import static com.kth.nkshop.emc.common.util.CodeConstants.EVENT_BNFT_PRVS_TP_CD_10;
import static com.kth.nkshop.emc.common.util.CodeConstants.EVENT_TRT_TP_CD_10;
import static com.kth.nkshop.emc.common.util.CodeConstants.FEE_RT_AMNT_TP_CD_1;
import static com.kth.nkshop.emc.common.util.CodeConstants.FEE_RT_AMNT_TP_CD_2;
import static com.kth.nkshop.emc.common.util.CodeConstants.INTG_EVENT_TP_CD_10;
import static com.kth.nkshop.emc.common.util.CodeConstants.OFR_PRVS_MTD_TP_CD_10;
import static com.kth.nkshop.emc.common.util.CodeConstants.OFR_PRVS_PNTM_TP_CD_11;
import static com.kth.nkshop.emc.common.util.CodeConstants.OFR_PRVS_PNTM_TP_CD_20;
import static com.kth.nkshop.emc.common.util.CodeConstants.ORD_MDA_CD_MOB;
import static com.kth.nkshop.emc.common.util.CodeConstants.ORD_MDA_CD_WEB;
import static com.kth.nkshop.emc.common.util.CodeConstants.PRD_SP_TP_CD_10;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_61;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_65;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_N;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketProductRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketProductSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionListResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionTargetSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ExempSectionDiscountRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ExempSectionDiscountSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionRVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.BasketPromotionDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.BasketPromotionService;
import com.kth.nkshop.emtc.dsp.api.service.ProductService;
/**
 * [class 설명] 
 *
 * @author goodbug
 * @since 2025. 6. 19.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025. 6. 19.    goodbug        최초작성
 *      </pre>
 */
@Service
public class BasketPromotionServiceImpl implements BasketPromotionService {
    private static final Logger LOG = LoggerFactory.getLogger(BasketPromotionServiceImpl.class);
    
    private static final String OFR_CLS_CLSF_GIFT			= "10"; // 사은품
    private static final String OFR_CLS_CLSF_PN				= "20"; // 적립금
    private static final String OFR_CLS_CLSF_PC_DSN			= "30"; // 가격할인
    private static final String OFR_CLS_CLSF_PC_DPL_DSN		= "40"; // 가격중복할인
    private static final String OFR_CLS_CLSF_CPN_DSN		= "50"; // 쿠폰
    private static final String OFR_CLS_CLSF_GIVEAWAY  = "60";      // 경품 
    private static final String OFR_CLS_CLSF_LUMP_SUM_DSN	= "70"; // 일시불할인
    private static final String OFR_CLS_CLSF_ARS_DSN		= "80"; // ARS할인
    private static final String OFR_CLS_CLSF_ADD_COMP		= "90"; // 추가구성품
    
    private static final String ARS_EVENT_ID = "299912319999M";     // ARS할인
    private static final String LUMP_EVENT_ID = "299912318000M";    // 일시불할인
    private static final String KT15_EVENT_ID = "299912316000M";    // kt15요금제 프로모션 번호
    private static final String EXEMP_EVENT_ID = "299912319000M";   // 임직원할인 프로모션 번호
    
    @Autowired
    ProductService productService;
        
    @Autowired
    BasketPromotionDspDbMapper dspDbMapper;
    
	@Override
	public BasketPromotionListResponse getApplySimplePromotionListForBasket(BasketPromotionTargetSVO targetSvo) throws RestException {
		BasketPromotionListResponse basketPromotionListResponse = new BasketPromotionListResponse();
		LOG.info("getApplySimplePromotionListForBasket parameter : {}", targetSvo);
		
		try {
			// 주문매체코드 확인
	        setOrdMdaTpCd(targetSvo);
	        
	        // 상품별 판매매체 설정
	        getApplySaleMediaType(targetSvo);
	        //LOG.info("getApplySimplePromotionListForBasket targetSvo : {}", targetSvo);
	        // 통합행사대상값 세팅 (상품별로 세팅한 판매매체로 조회)
	        List<BasketPromotionTargetRVO> targetRvoList = dspDbMapper.getPromotionTarget(targetSvo);
	        if (targetRvoList == null) {
	            return basketPromotionListResponse;
	        }
	        
	        // 매체코드/주문매체/판매매체는 파라미터로, 제휴코드는 장바구니에 저장된 상품별 제휴코드로 프로모션을 설정한다
        
	        // 1-1. 기본가격할인액(ARS할인)
	        List<PromotionRVO> arsDiscountList = this.getArsDiscountPromotion(targetSvo, targetRvoList);
	        
	        // 1-2. 기본가격할인액(일시불할인)
	        List<PromotionRVO> lumpSumDiscountList = this.getLumpSumDiscountPromotion(targetSvo, targetRvoList, arsDiscountList);
	        
	        // 2. 상품별가격할인액(가격할인)
	        List<PromotionRVO> discountPriceList = this.getDiscountPricePromotion(targetSvo, targetRvoList, arsDiscountList, lumpSumDiscountList);
	        
	        // 3. 상품별중복가격할인액
	        List<PromotionRVO> duplicateDiscountPriceList = this.getDuplicateDiscountPricePromotion(targetSvo, targetRvoList, arsDiscountList, lumpSumDiscountList, discountPriceList);
	        
	        // 5. 카드제휴추가할인 : CardDiscountList(카드즉시할인 OR 카드청구할인), CardLongTermInterestFeeList(카드장기무이자)
	        List<List<CardRVO>> cardList = this.getCardDiscountList(targetSvo, targetRvoList);
	        // 즉시할인
	        List<CardRVO> cardDiscountList = cardList.get(0);
	        // 무이자할인
	        List<CardRVO> cardLongTermInterestFeeList = cardList.get(1);
	
	        List<BasketPromotionResponse> promotionResponseList = new ArrayList<BasketPromotionResponse>();           	
	    	// 상품정보
	    	for (BasketPromotionTargetRVO promotionTarget : targetRvoList) {
	    		BasketPromotionResponse basketPromotionResponse = new BasketPromotionResponse();  // 이구조는 유지한다
	    		String prdId = promotionTarget.getPrdId();
	
	   			basketPromotionResponse.setTargetRvo(promotionTarget);
	        	
	        	// 상담상품이면 프로모션을 붙이지 않는다
	        	if (PRD_SP_TP_CD_10.equals(promotionTarget.getPrdSpTpCd())) {
	        		continue;
	        	}
	        	
	        	// ars할인
	        	for (PromotionRVO arsDiscount : arsDiscountList) {
	        		if (prdId.equals(arsDiscount.getPrdId())) {
	        			basketPromotionResponse.setArsDiscount(arsDiscount);
	        		}
	        	}
	        	
	        	// 일시불할인
	        	for (PromotionRVO lumpSumDiscount : lumpSumDiscountList) {
	        		if (prdId.equals(lumpSumDiscount.getPrdId())) {
	        			basketPromotionResponse.setLumpSumDiscount(lumpSumDiscount);
	        		}
	        	}
	        	
	        	// 상품별할인
	        	for (PromotionRVO discountPrice : discountPriceList) {
	        		if (prdId.equals(discountPrice.getPrdId())) {
	        			basketPromotionResponse.setDiscountPrice(discountPrice);
	        		}
	        	}
	        	
	        	// 상품별중복할인
	        	for (PromotionRVO duplicateDiscountPrice : duplicateDiscountPriceList) {
	        		if (prdId.equals(duplicateDiscountPrice.getPrdId())) {
	        			basketPromotionResponse.setDuplicateDiscountPrice(duplicateDiscountPrice);
	        		}
	        	}
	        	
	        	// 카드할인 (즉시할인)
	        	List<CardRVO> prdCardDiscountList = new ArrayList<CardRVO>();
	        	for (CardRVO card : cardDiscountList) {
	        		if (prdId.equals(card.getPrdId())) {
	        			card.setPrdId("0");
	        			prdCardDiscountList.add(card);
	        		}
	        	}
	        	basketPromotionResponse.setCardDiscountList(prdCardDiscountList);
	        	
	        	// 카드할인 (무이자)
	        	List<CardRVO> prdCardLongTermInterestFeeList = new ArrayList<CardRVO>();
	        	for (CardRVO card : cardLongTermInterestFeeList) {
	        		if (prdId.equals(card.getPrdId())) {
	        			card.setPrdId(null);
	        			prdCardLongTermInterestFeeList.add(card);
	        		}
	        	}
	        	basketPromotionResponse.setCardLongTermInterestFeeList(prdCardLongTermInterestFeeList);
	        	
	        	// 최종
	        	promotionResponseList.add(basketPromotionResponse);
	        }
	        basketPromotionListResponse.setBasketPromotionResponseList(promotionResponseList);
		}
		catch (Exception e) {
			LOG.error("getApplySimplePromotionListForBasket error {}", e.getMessage()); 
		}
        
        LOG.info("getApplySimplePromotionListForBasket finish : {}", basketPromotionListResponse);
		return basketPromotionListResponse;
	}
	
	/**
     * 노출매체 Setting
     * 
     * @author mega
     * @since 2019. 10. 13.
     * @param promotionSvo
     */
    private void setMdaCds(BasketPromotionSVO promotionSvo) {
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
        			"M001", // 모바일Web
        			"EC04", //기쇼EC
        			"MC17", //기쇼모바일웹
        			"MC15", //기쇼ISO
        			"MC16"  //기쇼AOS
        	});
        	return;
    	}
		switch(promotionSvo.getDeviceType()) {
			case CodeConstants.EC:
				if (CodeConstants.SERVICE_CHANNEL_ALPHA.equals(promotionSvo.getServiceChannel())) {
					promotionSvo.setMdaCds(new String[] {
							"EC01" // EC
					});
				}
				else if (CodeConstants.SERVICE_CHANNEL_GIFTISHOW.equals(promotionSvo.getServiceChannel())) {
					promotionSvo.setMdaCds(new String[] {
							"EC04"  // 기쇼EC
					});
				}
				else {
					promotionSvo.setMdaCds(new String[] {
							"EC01", // EC
							"EC04"  // 기쇼EC
					});
				}
				break;
			case CodeConstants.MC:
				if (CodeConstants.SERVICE_CHANNEL_ALPHA.equals(promotionSvo.getServiceChannel())) {
					promotionSvo.setMdaCds(new String[] {
							"MC01", // 모바일웹
							"M001", // 모바일Web
					});
				}
				else if (CodeConstants.SERVICE_CHANNEL_GIFTISHOW.equals(promotionSvo.getServiceChannel())) {
					promotionSvo.setMdaCds(new String[] {
							"MC17"  // 기쇼모바일웹
					});
				}
				else {
					promotionSvo.setMdaCds(new String[] {
							"MC01", // 모바일웹
							"M001", // 모바일Web
							"MC17"  // 기쇼모바일웹
					});
				}
				break;
			case CodeConstants.IOS:
				if (CodeConstants.APP_KIND_ALPHA.equals(promotionSvo.getAppKind())) {
					promotionSvo.setMdaCds(new String[] {
							"MC06"  // iOS앱
					});
				}
				else if (CodeConstants.APP_KIND_GIFTISHOW.equals(promotionSvo.getAppKind())) {
					promotionSvo.setMdaCds(new String[] {
							"MC15"  // 기쇼ISO
					});
				}
				else {
					promotionSvo.setMdaCds(new String[] {
							"MC06", // iOS앱
							"MC15"  // 기쇼ISO
					});
				}
				break;
			case CodeConstants.ANDROID:
				if (CodeConstants.APP_KIND_ALPHA.equals(promotionSvo.getAppKind())) {
					promotionSvo.setMdaCds(new String[] {
							"MC04"  // 안드로이드앱
					});
				}
				else if (CodeConstants.APP_KIND_GIFTISHOW.equals(promotionSvo.getAppKind())) {
					promotionSvo.setMdaCds(new String[] {
							"MC16"  // 기쇼AOS
					});
				}
				else {
					promotionSvo.setMdaCds(new String[] {
							"MC04", // 안드로이드앱
							"MC16"  // 기쇼AOS
					});
				}
				break;
			default:
				break;
		}
    }
	
	/**
	 * ARS 할인
	 * @param targetSvo
	 * @param targetRvoList
	 * @return
	 */
	private List<PromotionRVO> getArsDiscountPromotion(BasketPromotionTargetSVO targetSvo, List<BasketPromotionTargetRVO> targetRvoList) {

		//LOG.info("getArsDiscountPromotion parameter : targetSvo {}, targetRvoList {}", targetSvo, targetRvoList);
    	BasketPromotionSVO basketPromotionSvo = new BasketPromotionSVO(targetSvo, targetRvoList);
    	basketPromotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);           // 통합행사구분코드 : 프로모션
    	basketPromotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);  // 행사혜택제공구분코드 : 일반
    	basketPromotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_10);        // 오퍼제공방식구분코드 : 시스템자동
    	basketPromotionSvo.setOfrPrvsPntmTpCd(OFR_PRVS_PNTM_TP_CD_11);      // 오퍼제공시점구분코드 : 상품확인시
    	basketPromotionSvo.setBhvrTpCd(BHVR_TP_CD_10);                      // 행동구분코드 : 상품구매
    	basketPromotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);             // 행사대상구분코드 : 상품별
    	basketPromotionSvo.setAllCardEventTpCd(ALL_CARD_EVENT_TP_CD_90);    // 제휴카드행사구분코드 : 미선택
    	basketPromotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_ARS_DSN);           // 오퍼분류유형코드 : ARS할인
    	basketPromotionSvo.setIntgEventId(ARS_EVENT_ID);
        setMdaCds(basketPromotionSvo);
        
        List<PromotionRVO> resultRvoList = dspDbMapper.getPromotionDesc(basketPromotionSvo);
        for (BasketPromotionTargetRVO targetRvo : targetRvoList) {
        	String prdId = targetRvo.getPrdId();
        	BigDecimal basePrice = targetRvo.getSlPc();
        	
        	for (PromotionRVO resultRvo : resultRvoList) {
        		if (prdId.equals(resultRvo.getPrdId())) {
        			if (targetRvo.getArsDsnAmt() != null) {
	        			basePrice = basePrice.subtract(targetRvo.getArsDsnAmt());	        			
	        			resultRvo.setShopBrnAmt(targetRvo.getShopArsDsnAmt());  // 당사부담
	                    resultRvo.setDlrBrnAmt(targetRvo.getDlrArsDsnAmt());    // 협력사부담
	                    resultRvo.setOfrAmt(targetRvo.getArsDsnAmt());          // 오퍼금액
        			}
        			resultRvo.setApplyPromotionPrice(basePrice);
        		}
        	}
        }
        //LOG.info("getArsDiscountPromotion finish : resultRvoList {}", resultRvoList);
        return resultRvoList;
    }
	
	/**
	 * 일시불 할인
	 * @param targetSvo
	 * @param targetRvoList
	 * @param arsDiscountList
	 * @return
	 */
	private List<PromotionRVO> getLumpSumDiscountPromotion(BasketPromotionTargetSVO targetSvo, List<BasketPromotionTargetRVO> targetRvoList, List<PromotionRVO> arsDiscountList) {

		BasketPromotionSVO basketPromotionSvo = new BasketPromotionSVO(targetSvo, targetRvoList);
		basketPromotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);           // 통합행사구분코드 : 프로모션
		basketPromotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);  // 행사혜택제공구분코드 : 일반
		basketPromotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_10);        // 오퍼제공방식구분코드 : 시스템자동
		basketPromotionSvo.setOfrPrvsPntmTpCd(OFR_PRVS_PNTM_TP_CD_20);      // 오퍼제공시점구분코드 : 결제시
		basketPromotionSvo.setBhvrTpCd(BHVR_TP_CD_10);                      // 행동구분코드 : 상품구매
		basketPromotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);             // 행사대상구분코드 : 상품별
		basketPromotionSvo.setAllCardEventTpCd(ALL_CARD_EVENT_TP_CD_90);    // 제휴카드행사구분코드 : 미선택
		basketPromotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_LUMP_SUM_DSN);      // 오퍼분류유형코드 : 일시불할인
		basketPromotionSvo.setIntgEventId(LUMP_EVENT_ID);
        setMdaCds(basketPromotionSvo);
        
        List<PromotionRVO> resultRvoList = dspDbMapper.getPromotionDesc(basketPromotionSvo);
        for (BasketPromotionTargetRVO targetRvo : targetRvoList) {
        	String prdId = targetRvo.getPrdId();
        	BigDecimal basePrice = targetRvo.getSlPc();
        	
        	for (PromotionRVO arsDiscount : arsDiscountList) {
        		if (prdId.equals(arsDiscount.getPrdId()) && arsDiscount.getApplyPromotionPrice() != null) {
        			basePrice = arsDiscount.getApplyPromotionPrice();
        			break;
        		}
        	}
        	
        	for (PromotionRVO resultRvo : resultRvoList) {
        		if (prdId.equals(resultRvo.getPrdId())) {
        			if (targetRvo.getLmsmDsnAmt() != null && YN_N.equals(targetRvo.getLmsmDsnImpssYn())) {
	        			basePrice = basePrice.subtract(targetRvo.getLmsmDsnAmt());        			
	        			resultRvo.setShopBrnAmt(targetRvo.getShopLmsmDsnAmt());  // 당사부담
	                    resultRvo.setDlrBrnAmt(targetRvo.getDlrLmsmDsnAmt());    // 협력사부담
	                    resultRvo.setOfrAmt(targetRvo.getLmsmDsnAmt());          // 오퍼금액
        			}
        			resultRvo.setApplyPromotionPrice(basePrice);
        		}        		
        	}
        }
        return resultRvoList;
    }

    /**
     * 상품별 할인
     * @param targetSvo
     * @param targetRvoList
     * @param arsDiscountList
     * @param lumpSumDiscountList
     * @return
     * @throws RestException
     */
	private List<PromotionRVO> getDiscountPricePromotion(BasketPromotionTargetSVO targetSvo, List<BasketPromotionTargetRVO> targetRvoList, List<PromotionRVO> arsDiscountList, List<PromotionRVO> lumpSumDiscountList) throws RestException {

		List<PromotionRVO> resultRvoList = new ArrayList<PromotionRVO>();
		BasketPromotionSVO basketPromotionSvo = new BasketPromotionSVO(targetSvo, targetRvoList);
		basketPromotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);           // 통합행사구분코드 : 프로모션
		basketPromotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);  // 행사혜택제공구분코드 : 일반
		basketPromotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_10);        // 오퍼제공방식구분코드 : 시스템자동
		basketPromotionSvo.setOfrPrvsPntmTpCd(OFR_PRVS_PNTM_TP_CD_11);      // 오퍼제공시점구분코드 : 상품확인시
		basketPromotionSvo.setBhvrTpCd(BHVR_TP_CD_10);                      // 행동구분코드 : 상품구매
		basketPromotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);             // 행사대상구분코드 : 상품별
		basketPromotionSvo.setAllCardEventTpCd(ALL_CARD_EVENT_TP_CD_90);    // 제휴카드행사구분코드 : 미선택
		basketPromotionSvo.setApStdTpCd(AP_STD_TP_CD_10);                   // 적용기준구분코드 : 단일상품별
		basketPromotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_PC_DSN);            // 오퍼분류유형코드 : 가격할인
		basketPromotionSvo.setKt15EventId(KT15_EVENT_ID);                   // kt15요금제 프로모션 번호
		basketPromotionSvo.setExempEventId(EXEMP_EVENT_ID);                 // 임직원할인 프로모션 번호
        setMdaCds(basketPromotionSvo);
        
        List<PromotionRVO> promotionRvoList = dspDbMapper.getPromotion(basketPromotionSvo);
        if (promotionRvoList.size() == 0) {
            return resultRvoList;
        }
        
        for (BasketPromotionTargetRVO targetRvo : targetRvoList) {
        	if (YN_Y.equals(targetRvo.getPcDsnImpssYn())) {
        		continue;
        	}
        	
        	String prdId = targetRvo.getPrdId();
        	BigDecimal basePrice = targetRvo.getSlPc();        	
        	String preIntgEventId = null;
        	long ofrSeq = 0;
        	
        	// basePrice 설정
        	boolean isExistLump = false;
        	for (PromotionRVO lumpSumDiscount : lumpSumDiscountList) {
        		if (prdId.equals(lumpSumDiscount.getPrdId()) && lumpSumDiscount.getApplyPromotionPrice() != null) {
        			basePrice = lumpSumDiscount.getApplyPromotionPrice();
        			preIntgEventId = lumpSumDiscount.getIntgEventId();
        			ofrSeq = lumpSumDiscount.getOfrSeq();
        			isExistLump = true;
        			break;
        		}
        	}
        	if (!isExistLump) {
	        	for (PromotionRVO arsDiscount : arsDiscountList) {
	        		if (prdId.equals(arsDiscount.getPrdId()) && arsDiscount.getApplyPromotionPrice() != null) {
	        			basePrice = arsDiscount.getApplyPromotionPrice();
	        			preIntgEventId = arsDiscount.getIntgEventId();
	        			ofrSeq = arsDiscount.getOfrSeq();
	        			break;
	        		}
	        	}
        	}
        	
        	PromotionRVO resultRvo = null;
        	for (PromotionRVO promotionRvo : promotionRvoList) {
        		
        		if (prdId.equals(promotionRvo.getPrdId())) {
        			// 정액/정률이 아니면
            		if (!FEE_RT_AMNT_TP_CD_1.equals(promotionRvo.getFeeRtAmntTpCd()) && !FEE_RT_AMNT_TP_CD_2.equals(promotionRvo.getFeeRtAmntTpCd())) {
                    	continue;
                    }
            		// 임직원할인
                    if (EXEMP_EVENT_ID.equals(promotionRvo.getIntgEventId())) {
                    	resultRvo = exempSectionDiscount(targetRvo, basePrice, resultRvo, promotionRvo);
                    	LOG.info("getDiscountPricePromotion for exemp prdId {}, promotionRvo {} ,resultRvo {}",prdId, promotionRvo, resultRvo);
                        continue;
                    }
        			
        			BigDecimal discountPrice = promotionRvo.getOfrAmt();
                    if (FEE_RT_AMNT_TP_CD_2.equals(promotionRvo.getFeeRtAmntTpCd())) {
                    	discountPrice = basePrice.multiply(promotionRvo.getOfrAmt()).divide(new BigDecimal(100), -1, BigDecimal.ROUND_DOWN);
                    	if(!KT15_EVENT_ID.equals(promotionRvo.getIntgEventId()) && discountPrice.compareTo(promotionRvo.getMaxDsnAmt()) == 1 && promotionRvo.getMaxDsnAmt().compareTo(new BigDecimal(0)) == 1) {
                    		discountPrice = promotionRvo.getMaxDsnAmt();
                    	}
                    }
                    
                    promotionRvo.setApplyPromotionPrice(basePrice);
                    promotionRvo.setPreIntgEventId(preIntgEventId);
                    promotionRvo.setPreOfrSeq(ofrSeq);
                    if (discountPrice != null) {
                    	promotionRvo.setApplyPromotionPrice(basePrice.subtract(discountPrice));
                    }
                    
                    // 마진체크
                    if (!this.checkMarginRate(targetRvo, promotionRvo)) {
                    	continue;
                    }
                    
                    // 할인율 가장 큰거
        			if (resultRvo == null || (resultRvo != null
        					&& resultRvo.getApplyPromotionPrice().compareTo(promotionRvo.getApplyPromotionPrice()) == 1)) {
        				resultRvo = promotionRvo;
        			}
        		}
        	}
        	if (resultRvo != null) {
        		resultRvoList.add(resultRvo);
        	}
        }
        LOG.info("getDiscountPricePromotion finish : {}",resultRvoList);
        return resultRvoList;
    }
	
	/**
	 * 상품별 중복할인
	 * @param targetSvo
	 * @param targetRvoList
	 * @param arsDiscountList
	 * @param lumpSumDiscountList
	 * @param discountPriceList
	 * @return
	 * @throws RestException
	 */
	private List<PromotionRVO> getDuplicateDiscountPricePromotion(BasketPromotionTargetSVO targetSvo, List<BasketPromotionTargetRVO> targetRvoList, List<PromotionRVO> arsDiscountList, List<PromotionRVO> lumpSumDiscountList, List<PromotionRVO> discountPriceList) throws RestException {
        LOG.info("getDuplicateDiscountPricePromotion start : arsDiscountList {}, lumpSumDiscountList {}, discountPriceList {}", arsDiscountList, lumpSumDiscountList, discountPriceList);
		List<PromotionRVO> resultRvoList = new ArrayList<PromotionRVO>();
		BasketPromotionSVO basketPromotionSvo = new BasketPromotionSVO(targetSvo, targetRvoList);
		basketPromotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);           // 통합행사구분코드 : 프로모션
		basketPromotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);  // 행사혜택제공구분코드 : 일반
		basketPromotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_10);        // 오퍼제공방식구분코드 : 시스템자동
		basketPromotionSvo.setOfrPrvsPntmTpCd(OFR_PRVS_PNTM_TP_CD_11);      // 오퍼제공시점구분코드 : 상품확인시
		basketPromotionSvo.setBhvrTpCd(BHVR_TP_CD_10);                      // 행동구분코드 : 상품구매
        basketPromotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);             // 행사대상구분코드 : 상품별
        basketPromotionSvo.setAllCardEventTpCd(ALL_CARD_EVENT_TP_CD_90);    // 제휴카드행사구분코드 : 미선택
        basketPromotionSvo.setApStdTpCd(AP_STD_TP_CD_10);                   // 적용기준구분코드 : 단일상품별
        basketPromotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_PC_DPL_DSN);        // 오퍼분류유형코드 : 가격중복할인
        setMdaCds(basketPromotionSvo);
        
        // 가격중복할인 프로모션 조회
        List<PromotionRVO> promotionRvoList = dspDbMapper.getPromotion(basketPromotionSvo);
        if(promotionRvoList.size() == 0) {
            return resultRvoList;
        }
        
        for (BasketPromotionTargetRVO targetRvo : targetRvoList) {
	        String prdId = targetRvo.getPrdId();
	    	BigDecimal basePrice = targetRvo.getSlPc();        	
	    	String preIntgEventId = null;
	    	long ofrSeq = 0;
	    	
	    	// basePrice 설정
	    	boolean isDiscountExist = false;
	    	for (PromotionRVO discountPrice : discountPriceList) {
	    		if (prdId.equals(discountPrice.getPrdId()) && discountPrice.getApplyPromotionPrice() != null) {
	    			basePrice = discountPrice.getApplyPromotionPrice();
	    			preIntgEventId = discountPrice.getIntgEventId();
	    			ofrSeq = discountPrice.getOfrSeq();
	    			isDiscountExist = true;
	    			break;
	    		}
	    	}
	    	if (!isDiscountExist) {
		    	boolean isExistLump = false;
		    	for (PromotionRVO lumpSumDiscount : lumpSumDiscountList) {
		    		if (prdId.equals(lumpSumDiscount.getPrdId()) && lumpSumDiscount.getApplyPromotionPrice() != null) {
		    			basePrice = lumpSumDiscount.getApplyPromotionPrice();
		    			preIntgEventId = lumpSumDiscount.getIntgEventId();
		    			ofrSeq = lumpSumDiscount.getOfrSeq();
		    			isExistLump = true;
		    			break;
		    		}
		    	}
		    	if (!isExistLump) {
		        	for (PromotionRVO arsDiscount : arsDiscountList) {
		        		if (prdId.equals(arsDiscount.getPrdId()) && arsDiscount.getApplyPromotionPrice() != null) {
		        			basePrice = arsDiscount.getApplyPromotionPrice();
		        			preIntgEventId = arsDiscount.getIntgEventId();
		        			ofrSeq = arsDiscount.getOfrSeq();
		        			break;
		        		}
		        	}
		    	}
	    	}
	    	
	    	PromotionRVO resultRvo = null;
        	for (PromotionRVO promotionRvo : promotionRvoList) {
        		if (prdId.equals(promotionRvo.getPrdId())) {
        			// 정액/정률이 아니면
            		if (!FEE_RT_AMNT_TP_CD_1.equals(promotionRvo.getFeeRtAmntTpCd()) && !FEE_RT_AMNT_TP_CD_2.equals(promotionRvo.getFeeRtAmntTpCd())) {
                    	continue;
                    }
        			
        			BigDecimal discountPrice = promotionRvo.getOfrAmt();
                    if (FEE_RT_AMNT_TP_CD_2.equals(promotionRvo.getFeeRtAmntTpCd())) {
                    	discountPrice = basePrice.multiply(promotionRvo.getOfrAmt()).divide(new BigDecimal(100), -1, BigDecimal.ROUND_DOWN);
                    	if (discountPrice.compareTo(promotionRvo.getMaxDsnAmt()) == 1 && promotionRvo.getMaxDsnAmt().compareTo(new BigDecimal(0)) == 1) {
                			discountPrice = promotionRvo.getMaxDsnAmt();
                		}
                    }
                    
                    promotionRvo.setApplyPromotionPrice(basePrice);
                    promotionRvo.setPreIntgEventId(preIntgEventId);
                    promotionRvo.setPreOfrSeq(ofrSeq);
                    if (discountPrice != null) {
                    	promotionRvo.setApplyPromotionPrice(basePrice.subtract(discountPrice));
                    }
                    
                    // 마진체크
                    if (!this.checkMarginRate(targetRvo, promotionRvo)) {
                    	continue;
                    }
                    
                    // 할인율 가장 큰거
        			if (resultRvo == null || (resultRvo != null
        					&& resultRvo.getApplyPromotionPrice().compareTo(promotionRvo.getApplyPromotionPrice()) == 1)) {
        				resultRvo = promotionRvo;
        			}
        		}
        	}
        	if (resultRvo != null) {
        		resultRvoList.add(resultRvo);
        	}
        }   
		
		return resultRvoList;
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
    private List<List<CardRVO>> getCardDiscountList(BasketPromotionTargetSVO targetSvo, List<BasketPromotionTargetRVO> targetRvoList) {
    	LOG.info("getCardDiscountList parameter : targetSvo {}, targetRvoList {}", targetSvo, targetRvoList);
    	List<List<CardRVO>> cardRvoList = new ArrayList<List<CardRVO>>();
		BasketPromotionSVO basketPromotionSvo = new BasketPromotionSVO(targetSvo, targetRvoList);
		basketPromotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);           // 통합행사구분코드 : 프로모션
		basketPromotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);  // 행사혜택제공구분코드 : 일반
		basketPromotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_10);        // 오퍼제공방식구분코드 : 시스템자동
		basketPromotionSvo.setOfrPrvsPntmTpCd(OFR_PRVS_PNTM_TP_CD_20);      // 오퍼제공시점구분코드 : 결제시
		basketPromotionSvo.setBhvrTpCd(BHVR_TP_CD_10);                      // 행동구분코드 : 상품구매
		basketPromotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);             // 행사대상구분코드 : 상품별
		basketPromotionSvo.setApStdTpCd(AP_STD_TP_CD_20);                   // 적용기준구분코드 : 행사상품내
		basketPromotionSvo.setOfrClsClsfCd(OFR_CLS_CLSF_PC_DPL_DSN);        // 오퍼분류유형코드 : 가격할인
        setMdaCds(basketPromotionSvo);
        
        // 카드할인 조회
        List<CardRVO> cardList =  dspDbMapper.getCardDiscountList(basketPromotionSvo);       
        
        List<CardRVO> cardDiscountList = new ArrayList<CardRVO>();
        List<CardRVO> cardLongTermInterestFeeList = new ArrayList<CardRVO>();        
        for (BasketPromotionTargetRVO targetRvo : targetRvoList) {
        	String prdId = targetRvo.getPrdId();
	        for (CardRVO cardRvo : cardList) {
	        	//LOG.info("prdId {}, promotion {}", prdId, cardRvo);
	        	if (prdId.equals(cardRvo.getPrdId())) {	        	
					if (ALL_CARD_EVENT_TP_CD_10.equals(cardRvo.getAllCardEventTpCd()) && cardRvo.getCardIntfInttMms() > 0 /*무이자할부개월수*/
							&& YN_Y.equals(targetRvo.getIntfInttUseYn())) {
		        		cardLongTermInterestFeeList.add(cardRvo);
		        	}
					if (ALL_CARD_EVENT_TP_CD_20.equals(cardRvo.getAllCardEventTpCd())
							|| (ALL_CARD_EVENT_TP_CD_30.equals(cardRvo.getAllCardEventTpCd())
									&& !YN_Y.equals(targetRvo.getClaimDsnImpssYn()))) {
						
						// 페이북인경우 BC카드 청구할인 만 노출 
			        	if (StringUtil.isNotEmpty(targetSvo.getPayboocYn()) && CodeConstants.YN_Y.equals(targetSvo.getPayboocYn())) {
			        		if (CodeConstants.CARD_CODE_BC.equals(cardRvo.getCrcCtlId())) {
			        			cardDiscountList.add(cardRvo);
			        		}
			        	} 
			        	else {
			        		cardDiscountList.add(cardRvo);
			        	}
					}
	        	}	        	
	        }	        
        }
        cardRvoList.add(cardDiscountList);
        cardRvoList.add(cardLongTermInterestFeeList);        
        LOG.info("getCardDiscountList finish : cardDiscountList {}, cardLongTermInterestFeeList {}", cardDiscountList, cardLongTermInterestFeeList);
        return cardRvoList;
    }
	
    /**
	 * 임직원 구간할인 설정
	 * @param targetRvo
	 * @param basePrice
	 * @param promRvo
	 * @param promotion
	 * @return
	 */
	private PromotionRVO exempSectionDiscount(BasketPromotionTargetRVO targetRvo, BigDecimal basePrice,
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
		}
		return resultRvo;
	}
	
	/**
	 * 프로모션 마진 체크
	 * @param targetRvo
	 * @param promotionRvo
	 * @return
	 */
	private boolean checkMarginRate(BasketPromotionTargetRVO targetRvo, PromotionRVO promotionRvo) {    	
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
        
        // saleprice <= 0
        if ( salePrice.compareTo(new BigDecimal(0)) < 1 ) {
        	return false;
        }
        // marginrate = (saleprice - buyprice) / (saleprice) * 100
//        2025.10.14 마진율 상품과 동일하게 수정(미적용 건 적용)
//        BigDecimal marginRate = (salePrice.subtract(buyPrice)).divide(salePrice, 2, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal(100));
		BigDecimal marginRate = (salePrice.subtract(buyPrice)).divide(salePrice, 10, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP);
        // marginrate < stdmagnrt
        //LOG.info("checkMarginRate prdId {}, promotionId {}, marginRate {}, promotionStdMargnRt {}", targetRvo.getPrdId(), promotionRvo.getIntgEventId() ,marginRate, promotionRvo.getStdMagnRt());
        if(marginRate.compareTo(promotionRvo.getStdMagnRt()) == -1) {
            return false;
        } else {
            return true;
        }
    }
	
	
	/**
	 * 상품별 판매매체 세팅
	 * @param targetSvo
	 */
	public BasketPromotionTargetSVO getApplySaleMediaType(BasketPromotionTargetSVO targetSvo) {		
		List<BasketProductRVO> saleMediaTypeList = dspDbMapper.getSaleMediaType(targetSvo);
		
		for (BasketProductSVO bpsvo : targetSvo.getBasketProductSVOList()) {
			for (BasketProductRVO bprvo : saleMediaTypeList) {
				if (bpsvo.getPrdId().equals(bprvo.getPrdId())) {
					bpsvo.setSlMdaTpCd(bprvo.getSlMdaTpCd());
				}
			}
		}
		return targetSvo;
	}
	
	/**
     * 주문매체코드 값 확인
     * 
     * @author mega
     * @since 2019. 8. 1.
     * @param targetSvo
     */
	private void setOrdMdaTpCd(BasketPromotionTargetSVO targetSvo) {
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
	
	
	    
}
