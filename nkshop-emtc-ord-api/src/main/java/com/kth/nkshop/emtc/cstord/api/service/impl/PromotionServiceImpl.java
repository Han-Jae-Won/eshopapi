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

package com.kth.nkshop.emtc.cstord.api.service.impl;

import static com.kth.nkshop.emc.common.util.CodeConstants.ALL_CARD_EVENT_TP_CD_90;
import static com.kth.nkshop.emc.common.util.CodeConstants.BHVR_TP_CD_10;
import static com.kth.nkshop.emc.common.util.CodeConstants.BZET_VIP_CD;
import static com.kth.nkshop.emc.common.util.CodeConstants.EVENT_BNFT_PRVS_TP_CD_10;
import static com.kth.nkshop.emc.common.util.CodeConstants.EVENT_TRT_TP_CD_10;
import static com.kth.nkshop.emc.common.util.CodeConstants.INTG_EVENT_TP_CD_10;
import static com.kth.nkshop.emc.common.util.CodeConstants.OFR_PRVS_MTD_TP_CD_10;
import static com.kth.nkshop.emc.common.util.CodeConstants.PRD_CLSF_CD_10;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_01;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_61;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_65;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_70;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;
import static com.kth.nkshop.emtc.cstord.api.errorCode.promotion.ProvideCouponErrorCode.ALL_COUPON_ALREADY_DOWNLOADED;
import static com.kth.nkshop.emtc.cstord.api.errorCode.promotion.ProvideCouponErrorCode.COUPON_ALREADY_DOWNLOADED;
import static com.kth.nkshop.emtc.cstord.api.errorCode.promotion.ProvideCouponErrorCode.COUPON_NOT_FOUND;
import static com.kth.nkshop.emtc.cstord.api.errorCode.promotion.ProvideCouponErrorCode.COUPON_PROVIDE_FAIL;
import static com.kth.nkshop.emtc.cstord.api.errorCode.promotion.ProvideCouponErrorCode.COUPON_SOLD_OUT;
import static com.kth.nkshop.emtc.cstord.api.errorCode.promotion.ProvideCouponErrorCode.EMPLOYEE_NOT_ALLOWED;
import static com.kth.nkshop.emtc.cstord.api.errorCode.promotion.ProvideCouponErrorCode.EVENT_NOT_AVAILABLE;
import static com.kth.nkshop.emtc.cstord.api.errorCode.promotion.ProvideCouponErrorCode.EVENT_NOT_FOUND;
import static com.kth.nkshop.emtc.cstord.api.errorCode.promotion.ProvideCouponErrorCode.NOT_AGREE_RECOMMEND;
import static com.kth.nkshop.emtc.cstord.api.errorCode.promotion.ProvideCouponErrorCode.NOT_AGREE_SMS;
import static com.kth.nkshop.emtc.cstord.api.errorCode.promotion.ProvideCouponErrorCode.NOT_ALLOWED;
import static com.kth.nkshop.emtc.cstord.api.errorCode.promotion.ProvideCouponErrorCode.NOT_CHANGED_PASSWORD;
import static com.kth.nkshop.emtc.cstord.api.errorCode.promotion.ProvideCouponErrorCode.NOT_FIRST_BUYER;
import static com.kth.nkshop.emtc.cstord.api.errorCode.promotion.ProvideCouponErrorCode.NOT_GRADE_TARGET;
import static com.kth.nkshop.emtc.cstord.api.errorCode.promotion.ProvideCouponErrorCode.NOT_NEW_CUSTOMER;
import static java.util.stream.Collectors.toList;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponDownloadResponseRVO;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.kth.nkshop.emc.common.annotation.IntegrityConstraint;
import com.kth.nkshop.emc.common.exception.OrderErrorCodeException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.RestUnwatchedException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.BOCodeDbMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.CustomerMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageAlphaPayMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderPayMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.ProductMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.PromotionMapper;
import com.kth.nkshop.emtc.cstord.api.service.MypageAlphaPayService;
import com.kth.nkshop.emtc.cstord.api.service.MypageService;
import com.kth.nkshop.emtc.cstord.api.service.PromotionService;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayCustomerInfoRVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayPayinfosRVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayPayinfosSVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.AttnEventSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerResultRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryPromotionCustomerSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GiftPromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.HaveCouponRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.OfferRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionAlphaPayEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionEventRVO;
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
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideMultiCouponSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideNstPointSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvidePointSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanBzetRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanBzetSVO;
import com.kth.nkshop.emtc.domain.ord.order.EmcOrderBasicDetailRVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderMastSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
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
 * 2021. 5. 31.   Andrew Kim        복수 쿠폰 지급 처리 추가 (provideCoupons method)
 *      </pre>
 */

@Service
public class PromotionServiceImpl implements PromotionService {
    private static final Logger LOG = LoggerFactory.getLogger(PromotionServiceImpl.class);

    @Value("${emtc.gateway.url}")
    private String emtcGWUrl;

    @Autowired
    private RestUtil restUtil;

    @Autowired
    PromotionMapper promotionMapper;

    @Autowired
    OrderPayMapper orderPayMapper;

    @Autowired
    CustomerServiceImpl customerService;

    @Autowired
    CustomerMapper customerMapper;

    @Autowired
    BOCodeDbMapper BOcodeDbMapper;

    @Autowired
    private MypageAlphaPayService mypageAlphaPayService;

    @Autowired
	private MypageAlphaPayMapper mypageAlphaPayMapper;

	@Autowired
	private ProductMapper productMapper;

	@Autowired
	private MypageService mypageService;

    /**
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.cstord.api.service.PromotionService#provideCoupon(com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO)
    */
    @Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
//	@IntegrityConstraint(trstId = "'TRC001-'.concat(#svo.getIntgEventId()).concat(#svo.getIseCstId())")
    public CouponRVO provideCoupon(ProvideCouponSVO svo) throws RestException {
    	// 행동상세구분코드 처리를 위한 셋팅
     	EventValidationSVO customerSVO = new EventValidationSVO();
 		customerSVO.setCstId(svo.getIseCstId());
 		customerSVO.setIntgEventId(svo.getIntgEventId());
 		customerSVO.setCstPstnClsCd(svo.getCstPstnClsCd());
 		customerSVO.setCstGdTpCd(svo.getCstGdTpCd());
 		
 		// KSHOPSR-17247 모의해킹결과 개선 - 쿠폰 발급시 우회 처리 하여 대상이 아닌 경우에도 발급 되는 사항, 프로모션ID에 해당되는 쿠폰ID인지에 대한 검증로직 추가
 		int existPromotion = promotionMapper.selectExistPromotionCpn(svo);
 		if (existPromotion < 1) {
 			throw new RestException(HttpStatus.BAD_REQUEST, "이벤트 정보가 존재하지 않습니다.");	
 		}
 		
    	// 이벤트 시작일/종료일/임직원제외여부/쿠폰한정여부/한정수량 조회
    	CouponRVO eventVo = promotionMapper.getEventInfo(customerSVO);

    	if(eventVo == null) {
            throw new RestUnwatchedException(EVENT_NOT_FOUND);
        }

		// 2025-11-13 프로모션 승인 여부 체크로직 추가.
		if(!StringUtils.equals("30", eventVo.getEventApvTpCd())) {
			throw new RestUnwatchedException(EVENT_NOT_FOUND);
		}

    	// 이벤트가 진행 중인 상태가 아닌 경우
     	if(!"20".equals(eventVo.getIntgEventStsCd())) {
			throw new RestUnwatchedException(EVENT_NOT_AVAILABLE);
     	}

    	CouponRVO rvo = promotionMapper.getCoupon(svo.getCpnId());
        if(rvo == null) {
			throw new RestUnwatchedException(COUPON_NOT_FOUND);
        }

        // 2020-02-21 이벤트 기간 체크 및 쿠폰 발급 기간 체크
        Date now = new Date();
        if(eventVo.getIntgEventBgnDtm().getTime() > now.getTime() || rvo.getIseBgnDtm().getTime() > now.getTime()) {
			throw new RestUnwatchedException(EVENT_NOT_AVAILABLE);
        }

        if(eventVo.getIntgEventClDtm().getTime() < now.getTime() || rvo.getIseClDtm().getTime() < now.getTime()) {
			throw new RestUnwatchedException(EVENT_NOT_AVAILABLE);
        }

        // 한정수량 체크
        if("Y".equals(eventVo.getLmtdQtyYn())) {
            int rmQty = promotionMapper.getMktEventRmQty(svo.getIntgEventId());
            if(rmQty <= 0) {
				throw new RestUnwatchedException(COUPON_SOLD_OUT);
			}
        }

        List<HaveCouponRVO> hasCoupon = promotionMapper.hasCoupon(svo);

        if (hasCoupon != null && hasCoupon.size() > 0) {
        	HaveCouponRVO stdCpn = hasCoupon.get(0);
        	//최대 다운로드 체크
        	BigDecimal maxCnt = stdCpn.getMaxAplctDwldTms();

        	// 쿠폰 최대 다운로드 횟수는 1 이상, 내가 받은 쿠폰 1 이상
        	if (maxCnt.compareTo(new BigDecimal(0)) > 0 && new BigDecimal(hasCoupon.size()).compareTo(maxCnt) > -1) {

        	    // 고객 등급 골드 && 제휴 등급 유효 && 멤버십 쿠폰 && 제휴 등급 가입일 > 기 쿠폰 다운로드일
        	    if( StringUtil.isNotEmpty(svo.getCstGdTpCd()) && "111".equals(svo.getCstGdTpCd())
        	            &&  StringUtil.isNotEmpty(svo.getBzetLvYn()) && "Y".equals(svo.getBzetLvYn())
                        && StringUtil.isNotEmpty(eventVo.getBhvrTpDtlCd()) && "25".equals(eventVo.getBhvrTpDtlCd())
                        && StringUtil.isNotEmpty(svo.getCstGdApDate()) &&  StringUtil.isNotEmpty(stdCpn.getInstDtm())
                        && svo.getCstGdApDate().getTime() > stdCpn.getInstDtm().getTime() ) {

        	        // 제휴 등급일때, 쿠폰 다운로드 받은게 1개이면 한번 더 받게함
        	        if(maxCnt.compareTo(new BigDecimal(1)) == 0 && new BigDecimal(hasCoupon.size()).compareTo(new BigDecimal(2)) > -1) {
						throw new RestUnwatchedException(COUPON_ALREADY_DOWNLOADED);
        	        }

        	    }else {
        	        if(maxCnt.compareTo(new BigDecimal(1)) == 0)
						throw new RestUnwatchedException(COUPON_ALREADY_DOWNLOADED);
        	        else throw new RestUnwatchedException(ALL_COUPON_ALREADY_DOWNLOADED);
        	    }
        	}

        	//주기별 최대 다운로드 체크
        	BigDecimal perCnt = stdCpn.getCclPerAplctDwldTms();
        	if (perCnt.compareTo(new BigDecimal(0)) > 0) {
        		checkPerCnt(hasCoupon, stdCpn, perCnt, true);
        	}
        }

        // 2020-02-21 임직원 제외확인 로직 추가
    	if(StringUtil.isNotEmpty(svo.getEmYn()) && "Y".equals(svo.getEmYn())) {
    		if("Y".equals(eventVo.getExempExptYn())) {
				throw new RestUnwatchedException(EMPLOYEE_NOT_ALLOWED);
    		}
    	}

    	if("N".equals(eventVo.getWhlMmrYn())) {
			// 2025-11-14 B2C 통합회원 메시지 추가 처리, 오픈 후 3개월간 유지 예정
			if("20".equals(eventVo.getEventApCstTpCd()) &&  !"Y".equals(StringUtil.defaultString(eventVo.getCstGrpApYn(), ""))) {
				throw new RestUnwatchedException(NOT_GRADE_TARGET);
			}
    		if("60".equals(eventVo.getEventApCstTpCd()) &&  !"Y".equals(StringUtil.defaultString(eventVo.getCstGrpApYn(), ""))) {
				throw new RestUnwatchedException(NOT_ALLOWED);
    		}
    	}

		if( StringUtil.isNotEmpty(eventVo.getBhvrTpDtlCd()) ) {
			switch(eventVo.getBhvrTpDtlCd()) {
		    	case "11":
		    		// 신규회원가입
		    		if ( !customerService.checkNewCustomer(customerSVO) ) {
						throw new RestUnwatchedException(NOT_NEW_CUSTOMER);
		    		} else {
		    			if( customerService.checkFirstBuy(customerSVO) ) {
							throw new RestUnwatchedException(NOT_FIRST_BUYER);
		    			}
		    		}
		    		break;
		    	case "19":
		    		// 첫구매
		    		if( !customerService.checkFirstBuy(customerSVO) ) {
						throw new RestUnwatchedException(NOT_FIRST_BUYER);
		    		}
		    		break;
		    	case "22":
		    		// 광고성SMS동의
		    		if ( !customerService.checkSmsAgree(customerSVO) ) {
						throw new RestUnwatchedException(NOT_AGREE_SMS);
		    		}
		    		break;
				case "33":
					// 비밀번호변경
					if ( !customerService.isChangePassword(customerSVO.getCstId()) ) {
						throw new RestUnwatchedException(NOT_CHANGED_PASSWORD);
					}
					break;
				case "37":
					// 맞춤형 상품 혜택 안내 동의
					if ( !customerService.checkRecommandPrdBnfAgree(customerSVO) ) {
						throw new RestUnwatchedException(NOT_AGREE_RECOMMEND);
					}
					break;
	    	}
		}

        // 등록할 쿠폰제공상세 값 세팅
        CouponSaveSVO saveSvo = new CouponSaveSVO();
        saveSvo.setCpnId(svo.getCpnId());
        saveSvo.setIntgEventId(svo.getIntgEventId());
        saveSvo.setIseCstId(svo.getIseCstId());
        saveSvo.setCpnCnvStsCd(StringUtil.isNotEmpty(svo.getCpnCnvStsCd())?svo.getCpnCnvStsCd():"20");

        saveSvo.setCpnPrvsOrdId(svo.getCpnPrvsOrdId());
        saveSvo.setCpnPrvsOrdSeq(svo.getCpnPrvsOrdSeq());

        saveSvo.setShopBrnAmt(rvo.getShopBrnAmt());
        saveSvo.setDlrBrnAmt(rvo.getDlrBrnAmt());
        saveSvo.setCpnPaymMtdTpCd(rvo.getCpnPaymMtdTpCd());

        if (StringUtils.isNotEmpty(rvo.getIseAftUsePssDdTpCd()) && "20".equals(rvo.getIseAftUsePssDdTpCd())) {	// 발급후사용가능일구분코드 "20" : 사용유효일수
        	Calendar cal = Calendar.getInstance();
        	cal.set(Calendar.HOUR_OF_DAY , 0);
            cal.set(Calendar.MINUTE , 0);
            cal.set(Calendar.SECOND , 0);
            saveSvo.setUsePssBgnDtm(new Date(cal.getTimeInMillis()));
            cal.add(Calendar.DATE, rvo.getIseAftUsePssAddDdCunt());
        	cal.set(Calendar.HOUR_OF_DAY , 23);
            cal.set(Calendar.MINUTE , 59);
            cal.set(Calendar.SECOND , 59);
            saveSvo.setUsePssClDtm(new Date(cal.getTimeInMillis()));
        } else {
            saveSvo.setUsePssBgnDtm(rvo.getUsePssBgnDtm());
            saveSvo.setUsePssClDtm(rvo.getUsePssClDtm());
        }

        saveSvo.setDsnAmt(rvo.getCpnApAmt());
        saveSvo.setInstprId(svo.getInstprId());
        saveSvo.setMdfprId(svo.getMdfprId());

        // 쿠폰제공상세 등록
        if(promotionMapper.insertProvideCoupon(saveSvo) < 1) {
			throw new RestUnwatchedException(COUPON_PROVIDE_FAIL);
		}

        // 잔여수량 업데이트
        if("Y".equals(eventVo.getLmtdQtyYn())) {
            promotionMapper.updateMktEventRmQty(svo.getIntgEventId());
        }

		/* KSHOPSR-10190 인사이더 마케팅 솔루션 연동 Object 삽입 */
		CouponRVO resultRVO = new CouponRVO();
		resultRVO.setCpnId(rvo.getCpnId());
		resultRVO.setCpnNm(rvo.getCpnNm());
		resultRVO.setIntgEventBgnDtm(eventVo.getIntgEventBgnDtm());
		resultRVO.setIntgEventClDtm(eventVo.getIntgEventClDtm());

    	return resultRVO;
    }

	/**
	 * 복수 쿠폰 지급 API 2021-05-31 by Andrew Kim
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	@IntegrityConstraint(trstId = "'TRC002-'.concat(#svo.getIntgEventId()).concat(#svo.getIseCstId())")
	public Map<String, Object> provideCoupons(ProvideMultiCouponSVO svo) throws RestException {
		//boolean result = false;
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String intgEventId = "";
		String cstId = "";

		// 인입된 값이 빈 값이 아닌 경우 처리 시작
		if(null != svo) {
			if(StringUtil.isNotEmpty(svo.getIseCstId())) {
				if (null != svo.getIntgEventId() && !"".equals(svo.getIntgEventId()) && 0 < svo.getIntgEventId().length()) {
					intgEventId = svo.getIntgEventId();
					cstId = svo.getIseCstId();

					// 고객번호가 있을 경우 임직원 여부 DB에서 조회하여 세팅 2021-06-15 by Andrew Kim
					int emYn = 0;
					Map<String, Object> emMap = new HashMap<String, Object>();
					emMap.put("cstId", cstId);
					emYn = promotionMapper.getEmYn(emMap);

					if(0 < emYn) { svo.setEmYn("Y"); } else { svo.setEmYn("N"); }

					// 행동상세구분코드 처리를 위한 셋팅
					EventValidationSVO customerSVO = new EventValidationSVO();
					customerSVO.setCstId(cstId);
					customerSVO.setIntgEventId(intgEventId);
					//customerSVO.setCstPstnClsCd(svo.getCstPstnClsCd());
					//customerSVO.setCstGdTpCd(svo.getCstGdTpCd());
					
					// 이벤트 시작일/종료일/임직원제외여부/쿠폰한정여부/한정수량 조회
					CouponRVO eventVo = promotionMapper.getEventInfo(customerSVO);

					if(eventVo == null) {
						throw new RestException(HttpStatus.BAD_REQUEST, "이벤트 정보가 존재하지 않습니다.");
					}

					// 이벤트가 진행 중인 상태가 아닌 경우
					if(!"20".equals(eventVo.getIntgEventStsCd())) {
						throw new RestException(HttpStatus.BAD_REQUEST, "이벤트 참여기간이 아닙니다.");
					}

					if(StringUtil.isNotEmpty(svo.getEmYn()) && "Y".equals(svo.getEmYn())) {
						if("Y".equals(eventVo.getExempExptYn())) {
							throw new RestException(HttpStatus.BAD_REQUEST, "임직원 분들은 참여가 불가합니다.");
						}
					}

					if("N".equals(eventVo.getWhlMmrYn())) {
						if(("20".equals(eventVo.getEventApCstTpCd()) || "60".equals(eventVo.getEventApCstTpCd())) &&  !"Y".equals(StringUtil.defaultString(eventVo.getCstGrpApYn(), ""))) {
							throw new RestException(HttpStatus.BAD_REQUEST, "이벤트 참여 대상이 아닙니다.");
						}
					}

					// 프로모션 아이디로 프로모션에 적용된 쿠폰 목록 가져오기
					List<Map<String, Object>> couponList = new ArrayList<Map<String, Object>>();
					Map<String, Object> paramMap = new HashMap<String, Object>();
					paramMap.put("intgEventId", intgEventId);

					try {
						couponList = promotionMapper.getMultiCoupon(paramMap);

						if(null != couponList && 0 < couponList.size()) {
							// 쿠폰 목록이 있을 경우 유효성 체크, 쿠폰 목록에 담긴 각각의 쿠폰에 대해 유효성 확인하여 쿠폰 아이디별로 결과 확인 후 성공, 실패 리스트에 담아 return
							List<Map<String, Object>> successList = new ArrayList<Map<String, Object>>();
							List<Map<String, Object>> failList = new ArrayList<Map<String, Object>>();
							int successCnt = 0;
							int failCnt = 0;
							int totalCnt = 0;
							totalCnt = couponList.size();

							// KSHOPSR-8000 제휴 할인쿠폰 다운 가능 건수 제한
							try {
								CouponListSVO couponListSVO = new CouponListSVO();
								couponListSVO.setCstId(cstId);
								couponListSVO.setTabDiv("100");

								String cpnCnt = mypageService.getCouponListCnt(couponListSVO);
								
								CommInfoRVO commCodeRVO = BOcodeDbMapper.commInfoDetail("BASE", "BASE_CPN", "allCpnLmtQty");
								int lmtCpnCnt = 500;

								if(null != commCodeRVO) {
									lmtCpnCnt = Integer.parseInt(commCodeRVO.getUsrDfnt1Val());
								}

								LOG.info("owned coupon : {} / {} / {}", cpnCnt, totalCnt, lmtCpnCnt);

								if((Integer.parseInt(cpnCnt) + totalCnt) > lmtCpnCnt) {
									throw new RestException(HttpStatus.BAD_REQUEST, ALL_COUPON_ALREADY_DOWNLOADED.getCode(), "오늘 다운 가능한 쿠폰을 모두 받으셨습니다.\n다운 받으신 쿠폰은 마이쇼핑에서 확인 가능합니다.");
								}
							} catch(NumberFormatException e) {
								// ignore case
								LOG.warn(e.getMessage(), e);
							}

							//for(int i = 0; i < couponList.size(); i++) {
							for(Map<String, Object> couponMap : couponList) {
								// 쿠폰 유효성 체크 처리
								String cpnId = "";
								String cpnNm = "";

								//Map<String, Object> couponMap = new HashMap<String, Object>();
								//couponMap = (Map<String, Object>) couponList.get(i);
								cpnId = (String) couponMap.get("CPN_ID");

								if(null != cpnId && !"".equals(cpnId) && 0 < cpnId.length()) {
									ProvideCouponSVO cpnSvo = new ProvideCouponSVO();
									cpnSvo.setIntgEventId(intgEventId);
									cpnSvo.setIseCstId(cstId);
									cpnSvo.setCpnId(cpnId);

									List<HaveCouponRVO> hasCoupon = new ArrayList<HaveCouponRVO>();
									hasCoupon = promotionMapper.hasCoupon(cpnSvo);

									LOG.info("===== coupon size : " + hasCoupon.size());
									if (null != hasCoupon && 0 < hasCoupon.size()) {
										HaveCouponRVO stdCpn = hasCoupon.get(0);
										//최대 다운로드 체크
										BigDecimal maxCnt = stdCpn.getMaxAplctDwldTms();
										if (maxCnt.compareTo(new BigDecimal(0)) > 0 && new BigDecimal(hasCoupon.size()).compareTo(maxCnt) > -1) {
											if(maxCnt.compareTo(new BigDecimal(1)) == 0) throw new RestException(HttpStatus.BAD_REQUEST, "쿠폰을 이미 다운받으셨습니다.");
											else throw new RestException(HttpStatus.BAD_REQUEST, "모든 쿠폰을 다운받으셨습니다.");

										}
										//주기별 최대 다운로드 체크
										BigDecimal perCnt = stdCpn.getCclPerAplctDwldTms();
										if (perCnt.compareTo(new BigDecimal(0)) > 0) {
											checkPerCnt(hasCoupon, stdCpn, perCnt, true);
										}
									}

									// 쿠폰 윺효성 체크 후 이상이 없을 시 쿠폰 제공 상세 (MKT_CPN_PRVS_D) 에 정보 저장
									// 등록할 쿠폰제공상세 값 세팅
									CouponSaveSVO saveSvo = new CouponSaveSVO();
									saveSvo.setCpnId(cpnId);
									saveSvo.setIntgEventId(intgEventId);
									saveSvo.setIseCstId(cstId);
									saveSvo.setCpnCnvStsCd("20");

									saveSvo.setCpnPrvsOrdId("");
									saveSvo.setCpnPrvsOrdSeq("");

									saveSvo.setShopBrnAmt(new BigDecimal(String.valueOf(couponMap.get("SHOP_BRN_AMT"))));
									saveSvo.setDlrBrnAmt(new BigDecimal(String.valueOf(couponMap.get("DLR_BRN_AMT"))));
									saveSvo.setCpnPaymMtdTpCd(String.valueOf(couponMap.get("CPN_PAYM_MTD_TP_CD")));

									if (StringUtils.isNotEmpty(String.valueOf(couponMap.get("ISE_AFT_USE_PSS_DD_TP_CD"))) && "20".equals(String.valueOf(couponMap.get("ISE_AFT_USE_PSS_DD_TP_CD")))) {	// 발급후사용가능일구분코드 "20" : 사용유효일수
										Calendar cal = Calendar.getInstance();
										cal.set(Calendar.HOUR_OF_DAY , 0);
										cal.set(Calendar.MINUTE , 0);
										cal.set(Calendar.SECOND , 0);
										saveSvo.setUsePssBgnDtm(new Date(cal.getTimeInMillis()));
										cal.add(Calendar.DATE, Integer.parseInt(String.valueOf(couponMap.get("ISE_AFT_USE_PSS_ADD_DD_CUNT"))));
										cal.set(Calendar.HOUR_OF_DAY , 23);
										cal.set(Calendar.MINUTE , 59);
										cal.set(Calendar.SECOND , 59);
										saveSvo.setUsePssClDtm(new Date(cal.getTimeInMillis()));
									} else {
										SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
										saveSvo.setUsePssBgnDtm(sdf.parse(String.valueOf(couponMap.get("USE_PSS_BGN_DTM"))));
										saveSvo.setUsePssClDtm(sdf.parse(String.valueOf(couponMap.get("USE_PSS_CL_DTM"))));
									}

									saveSvo.setDsnAmt(new BigDecimal(String.valueOf(couponMap.get("CPN_AP_AMT"))));
									if(StringUtil.isNotEmpty(svo.getInstprId())) {
										saveSvo.setInstprId(svo.getInstprId());
									} else {
										saveSvo.setInstprId("MC");
									}

									if(StringUtil.isNotEmpty(svo.getMdfprId())) {
										saveSvo.setMdfprId(svo.getMdfprId());
									} else {
										saveSvo.setMdfprId("MC");
									}

									// 쿠폰제공상세 등록
									if(promotionMapper.insertProvideCoupon(saveSvo) < 1) {
										//throw new RestException(HttpStatus.BAD_REQUEST, "쿠폰 발급에 실패하였습니다. 잠시 후 다시 시도해 주세요.");
										Map<String, Object> fail = new HashMap<String, Object>();
										fail.put("cpnId", cpnId);
										fail.put("cpnNm", String.valueOf(couponMap.get("CPN_NM")));
										fail.put("intgEventBgnDtm",eventVo.getIntgEventBgnDtm());
										fail.put("intgEventClDtm",eventVo.getIntgEventClDtm());
										fail.put("result", "fail");
										fail.put("resultCode", "999");

										failList.add(fail);
										failCnt = failCnt + 1;
									} else {

										// 잔여수량 업데이트
										if ("Y".equals(eventVo.getLmtdQtyYn())) {
											promotionMapper.updateMktEventRmQty(svo.getIntgEventId());
										}

										Map<String, Object> success = new HashMap<String, Object>();
										success.put("cpnId", cpnId);
										success.put("cpnNm", String.valueOf(couponMap.get("CPN_NM")));
										success.put("intgEventBgnDtm",eventVo.getIntgEventBgnDtm());
										success.put("intgEventClDtm",eventVo.getIntgEventClDtm());

										success.put("result", "success");
										success.put("resultCode", "200");

										successList.add(success);
										successCnt = successCnt + 1;
									}
								}

								//couponList.remove(i);
								//i--;
							}

							if(failCnt != totalCnt) {
								resultMap.put("result", "success");
								resultMap.put("resultCode", "200");
							} else {
								resultMap.put("result", "fail");
								resultMap.put("resultCode", "999");
							}

							resultMap.put("totalCnt", totalCnt);
							resultMap.put("successCnt", successCnt);
							resultMap.put("failCnt", failCnt);
							resultMap.put("successList", successList);
							resultMap.put("failList", failList);

							if(failCnt > 0) {
								resultMap.put("resultMessage", failCnt + "개의 쿠폰이 다운로드에 실패했습니다.");
							} else {
								resultMap.put("resultMessage", "쿠폰이 다운로드 되었습니다.");
							}

						} else {
							throw new RestException(HttpStatus.BAD_REQUEST, "다운로드 가능한 쿠폰이 없습니다.");
						}
					} catch(RestException e) {
						throw e;
					} catch(Exception e) {
						LOG.error("===== error1 : " + e.toString());
						throw new RestException(HttpStatus.BAD_REQUEST, "쿠폰 정보를 가져오는 과정에서 오류가 발생 되었습니다.");
					}

				} else {
					// 프로모션 아이디가 없으면 쿠폰 지급을 할 수 없으므로 fail return
					throw new RestException(HttpStatus.BAD_REQUEST, "프로모션 아이디가 없습니다.");
				}
			} else {
				// 회원 아이디가 없으면 쿠폰 지급을 할 수 없으므로 fail return
				throw new RestException(HttpStatus.BAD_REQUEST, "고객 아이디가 없습니다.");
			}
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "쿠폰 다운로드에 필요한 정보가 잘못되었습니다.");
		}

		return resultMap;
	}

	private void checkPerCnt(List<HaveCouponRVO> hasCoupon, HaveCouponRVO stdCpn, BigDecimal perCnt, boolean isCoupon)
			throws RestException {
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
					if(isCoupon) throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "기간 내 가능한 모든 쿠폰을 다운받으셨습니다.");
					else throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "기간 내 가능한 모든 적립금을 다운받으셨습니다.");
				}
			}
		}
	}

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.PromotionService#provideCoupon(com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO)
     */
    @Override
    public boolean provideCouponList(List<ProvideCouponSVO> listSVO) throws RestException {
        Boolean bResult     = false;

        if (!listSVO.isEmpty() && listSVO.size() >0) {

            List<HaveCouponRVO> listResult = promotionMapper.getHaveCoupon(listSVO.get(0).getIseCstId());

            //중복 발급된 코드가 있는지 확인하고 있다면 제거한다.
            if (!listResult.isEmpty() && listResult.size() >0) {

                // 이미 발급된 코드가 있다면 제거한다.
                for (HaveCouponRVO result : listResult) {

                    for(Iterator<ProvideCouponSVO> it = listSVO.iterator(); it.hasNext(); )
                    {
                        String cpnId = it.next().getCpnId();

                        if (cpnId.equals(result.getCpnId())) {
                            it.remove();
                        }
                    }
                }
            }

            if (listSVO.isEmpty() || listSVO.size() <=0) {
                bResult     = false;
            } else {
                for(ProvideCouponSVO vo : listSVO) {
                    try {
                        provideCoupon(vo);
                        bResult = true;
                    }catch (RestException e){
                        LOG.info("쿠폰 한번에 받기 ",vo.toString(), e);
                    }
                }
            }

        }

        return bResult;
    }

	@Override
	public CouponDownloadResponseRVO provideCouponListV2(List<ProvideCouponSVO> listSVO) {
	    List<ProvideCouponSVO> successList = new ArrayList<>();

	    if (listSVO == null || listSVO.isEmpty()) {
	        return new CouponDownloadResponseRVO(successList, 0, true, false);
	    }

	    // 모든 쿠폰에 대해 발급 처리 시도
	    for (ProvideCouponSVO couponSVO : listSVO) {
	        try {
				if ("Y".equals(couponSVO.getAllCoIdCouponYn())) {
					ProvideMultiCouponSVO allSvo = new ProvideMultiCouponSVO();
					allSvo.setCpnId(couponSVO.getCpnId());
					allSvo.setEmYn(couponSVO.getEmYn());
					allSvo.setIseCstId(couponSVO.getIseCstId());
					allSvo.setIntgEventId(couponSVO.getIntgEventId());
					provideCoupons(allSvo);
				} else {
	            	provideCoupon(couponSVO);
				}
	            successList.add(couponSVO);
	        } catch (RestException e) {
	            LOG.info("쿠폰 발급 실패 - 쿠폰ID: {}, 고객ID: {}",
	                    couponSVO.getCpnId(), couponSVO.getIseCstId(), e);
	        }
	    }

	    int successCount = successList.size();
	    int requestCount = listSVO.size(); // 요청된 쿠폰 수
	    boolean allFail = successCount == 0 && requestCount > 0;
	    boolean isPartialSuccess = successCount < requestCount && successCount > 0; // 부분 성공

	    return new CouponDownloadResponseRVO(successList, successCount, allFail, isPartialSuccess);
	}

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.PromotionService#provideCoupon(com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO)
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	@IntegrityConstraint(trstId = "'TRC003-'.concat(#svo.getIntgEventId()).concat(#svo.getIseCstId())")
    public boolean providePoint(ProvidePointSVO svo) throws RestException {
        LOG.info("providePoint svo : {}", svo);
        // 행동상세구분코드 처리를 위한 셋팅
        EventValidationSVO customerSVO = new EventValidationSVO();
        customerSVO.setCstId(svo.getIseCstId());
        customerSVO.setIntgEventId(svo.getIntgEventId());
        customerSVO.setCstPstnClsCd(svo.getCstPstnClsCd());
		customerSVO.setCstGdTpCd(svo.getCstGdTpCd());

        CouponRVO eventVo = promotionMapper.getEventInfo(customerSVO);
        LOG.info("getEventInfo eventVo : {}", eventVo);
        // 임직원 여부 값이 없을 경우 고객번호로 DB 조회하여 임직원 여부 확인 2021-06-24 by Andrew Kim
        if (StringUtil.isEmpty(svo.getEmYn())) {
            if (StringUtil.isNotEmpty(svo.getIseCstId())) {
                int emYn = 0;
                Map<String, Object> emMap = new HashMap<String, Object>();
                emMap.put("cstId", svo.getIseCstId());

                emYn = promotionMapper.getEmYn(emMap);

                if (0 < emYn) {
                    svo.setEmYn("Y");
                } else {
                    svo.setEmYn("N");
                }
            } else {
                throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "고객 아이디가 없습니다.");
            }
        }

        if (eventVo == null) {
            throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "이벤트 정보가 존재하지 않습니다.");
        }

        // 이벤트가 진행 중인 상태가 아닌 경우
        if (!"20".equals(eventVo.getIntgEventStsCd())) {
            throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "이벤트 참여기간이 아닙니다.");
        }

        // 이벤트 기간 체크
        Date now = new Date();
        if (eventVo.getIntgEventBgnDtm().getTime() > now.getTime()) {
            throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "이벤트 참여기간이 아닙니다.");
        }

        if (eventVo.getIntgEventClDtm().getTime() < now.getTime()) {
            throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "이벤트 참여기간이 아닙니다.");
        }

        // 한정수량 체크
        if ("Y".equals(eventVo.getLmtdQtyYn())) {
            int rmQty = promotionMapper.getMktEventRmQty(svo.getIntgEventId());
            if (rmQty <= 0) {
                //throw new RestException(HttpStatus.BAD_REQUEST, "쿠폰이 모두 소진되었습니다.");
                throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "선착순 마감되었습니다. 다음 기회에 도전하세요 !");    // 적립금 한정 수량 관련 문구 수정 2021-06-18 by Andrew Kim
            }
        }

        // 별도의 생성없이 쿠폰RVO 같이 사용
        List<HaveCouponRVO> hasPointList = promotionMapper.hasPointList(svo);

        if (hasPointList != null && hasPointList.size() > 0) {
            HaveCouponRVO stdCpn = hasPointList.get(0);
            //최대 다운로드 체크
            BigDecimal maxCnt = stdCpn.getMaxAplctDwldTms();
            if (maxCnt.compareTo(new BigDecimal(0)) > 0 && new BigDecimal(hasPointList.size()).compareTo(maxCnt) > -1) {
                if (maxCnt.compareTo(new BigDecimal(1)) == 0)
                    throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "적립금을 이미 받으셨습니다.");
                else throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "모든 적립금을 다운받으셨습니다.");
            }
            //주기별 최대 다운로드 체크
            BigDecimal perCnt = stdCpn.getCclPerAplctDwldTms();
            if (perCnt.compareTo(new BigDecimal(0)) > 0) {
                checkPerCnt(hasPointList, stdCpn, perCnt, false);
            }
        }

        // 임직원 제외확인
        if (StringUtil.isNotEmpty(svo.getEmYn()) && "Y".equals(svo.getEmYn())) {
            if ("Y".equals(eventVo.getExempExptYn())) {
                throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "임직원 분들은 참여가 불가합니다.");
            }
        }

        if ("N".equals(eventVo.getWhlMmrYn())) {
			if("20".equals(eventVo.getEventApCstTpCd()) && !"Y".equals(StringUtil.defaultString(eventVo.getCstGrpApYn(), ""))) {
				throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "통합회원만 응모 가능합니다.\n마이쇼핑 상단에서 '통합회원 전환'을 클릭 해주세요.");
			}
            if ("60".equals(eventVo.getEventApCstTpCd()) && !"Y".equals(StringUtil.defaultString(eventVo.getCstGrpApYn(), ""))) {
                throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "이벤트 참여 대상이 아닙니다.");
            }
        }

        if (StringUtil.isNotEmpty(eventVo.getBhvrTpDtlCd())) {
            switch (eventVo.getBhvrTpDtlCd()) {
                case "11":
                    // 신규회원가입
                    if (!customerService.checkNewCustomer(customerSVO)) {
                        throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "이벤트 기간 내 가입하신 회원만 참여 가능합니다.");
                    }
                    break;
                case "19":
                    // 첫구매
                    if (!customerService.checkFirstBuy(customerSVO)) {
                        throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "이벤트 기간 내 첫구매하신 회원만 참여 가능합니다.");
                    }
                    break;
                case "22":
                    // 광고성SMS동의
                    if (!customerService.checkSmsAgree(customerSVO)) {
                        throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "SMS 수신동의하신 회원만 참여 가능합니다.");
                    }
                    break;
            }
        }

        // 적립
        OrderPointSaveRVO orderPointSaveRVO = promotionMapper.selectOferInfo(svo.getIntgEventId());
        LOG.info("getEventInfo orderPointSaveRVO : {}", orderPointSaveRVO);
        orderPointSaveRVO.setCstId(svo.getIseCstId());
        orderPointSaveRVO.setHngYn("Y");
        orderPointSaveRVO.setPnAlwnRmAmt(orderPointSaveRVO.getPnAmt());
        orderPointSaveRVO.setInstprId(svo.getInstprId());
        orderPointSaveRVO.setMdfprId(svo.getMdfprId());

        if (StringUtil.isNotEmpty(svo.getOrdId()) && StringUtil.isNotEmpty(svo.getOrdSeq())) {
            orderPointSaveRVO.setOrdId(svo.getOrdId());
            orderPointSaveRVO.setOrdSeq(svo.getOrdSeq());
        }
        /*
         * 적립금 구분 코드(PnTpCd)
         * 10 : 구매적립금,
         * 20 : 특별적립금,
         * 30 : 페이백적립금,
         * 40 : 첫구매적립금
         * */
        // 각각 부분에 명확한 요건을 확인하여 validation 체크해야함
        // 요건들이 상세히 나오지 않아 보류

        if (StringUtil.isNotEmpty(orderPointSaveRVO.getPnTpCd())) {
            switch (orderPointSaveRVO.getPnTpCd()) {
                case "10":
                    // 일반 프로모션
                    orderPointSaveRVO.setPnClsfCd("04");
                    orderPointSaveRVO.setPnAlwnTpCd("208");
                    break;
                case "20":
                    // 특별적립금
                    if (StringUtil.isNotEmpty(eventVo.getBhvrTpDtlCd()) &&
                            "11".equals(eventVo.getBhvrTpDtlCd())) {    //신규
                        //orderPointSaveRVO.setPnAlwnTpCd("212"); kshopsr-4380
                        orderPointSaveRVO.setPnAlwnTpCd("219");
                        orderPointSaveRVO.setPnClsfCd("10");
                    } else if (StringUtil.isNotEmpty(eventVo.getBhvrTpDtlCd()) &&
                            ("19".equals(eventVo.getBhvrTpDtlCd()))) {    // 첫 구매
                        orderPointSaveRVO.setPnAlwnTpCd("605");
                        orderPointSaveRVO.setPnClsfCd("04");
                    } else if (StringUtil.isNotEmpty(eventVo.getBhvrTpDtlCd()) &&
                            ("22".equals(eventVo.getBhvrTpDtlCd()) || "23".equals(eventVo.getBhvrTpDtlCd()))) {    // SMS 수신동의,// 앱 푸시 수신 동의
                        orderPointSaveRVO.setPnAlwnTpCd("607");
                        orderPointSaveRVO.setPnClsfCd("04");
                    } else if (StringUtil.isNotEmpty(eventVo.getBhvrTpDtlCd()) &&
                            ("24".equals(eventVo.getBhvrTpDtlCd()))) {    // 이벤트
                        orderPointSaveRVO.setPnAlwnTpCd("215");
                        orderPointSaveRVO.setPnClsfCd("88");
                    } else if (StringUtil.isNotEmpty(eventVo.getBhvrTpDtlCd()) &&
                            (("30".equals(eventVo.getBhvrTpDtlCd())) || ("31".equals(eventVo.getBhvrTpDtlCd())))) {    // 알파기 게임 관련 적립금 유형 처리 추가 2021-06-18 by Andrew Kim
                        orderPointSaveRVO.setPnAlwnTpCd("218");
                        orderPointSaveRVO.setPnClsfCd("88");
                    } else if (StringUtil.isNotEmpty(eventVo.getBhvrTpDtlCd()) &&
                            ("32".equals(eventVo.getBhvrTpDtlCd()) || "20".equals(eventVo.getBhvrTpDtlCd()) || "21".equals(eventVo.getBhvrTpDtlCd()))) {
                        orderPointSaveRVO.setPnAlwnTpCd("501");
                        orderPointSaveRVO.setPnClsfCd("04");
                    } else {
                        orderPointSaveRVO.setPnAlwnTpCd("107");
                        orderPointSaveRVO.setPnClsfCd("95");
                    }
                    break;
                case "30":
                    // 적립금페이백
                    orderPointSaveRVO.setPnClsfCd("04");
                    orderPointSaveRVO.setPnAlwnTpCd("214");
                    break;
                case "40":
                    // 첫구매감사
                    orderPointSaveRVO.setPnClsfCd("04");
                    orderPointSaveRVO.setPnAlwnTpCd("605");
                    break;
                default:
                    orderPointSaveRVO.setPnClsfCd("04");
                    orderPointSaveRVO.setPnAlwnTpCd("208");
            }
            LOG.info("insertSavePointDetail parameter orderPointSaveRVO : {}", orderPointSaveRVO);
            if (promotionMapper.insertSavePointDetail(orderPointSaveRVO) < 1
                    || orderPayMapper.insertSavePointDetailM(orderPointSaveRVO) < 1) {
                throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "적립금 지급에 실패하였습니다. 잠시 후 다시 시도해 주세요.");
            }

            // 제한수량 프로모션인 경우 응모 완료 시 잔여수량 업데이트 처리 2021-06-18 by Andrew Kim
            if ("Y".equals(eventVo.getLmtdQtyYn())) {
                promotionMapper.updateEventRmQty(svo.getIntgEventId());
            }
        } else {
            throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "적립금 구분 코드가 없습니다.");
        }

        return true;
    }

    /**
     * @Method provideNstPoint
     * @Author boseong.hwang
     * @Desc 엔스테이션 적립금 지급 KSHOPSR-5181
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	@IntegrityConstraint(trstId = "'TRC009-'.concat(#svo.getNstKey())")
    public boolean provideNstPoint(ProvideNstPointSVO svo) throws RestException {
		/* 중복 지급 체크 */
    	if(promotionMapper.checkProvideNstPoint(svo.getNstKey()) > 0) {
    		LOG.error("이미 지급된 리워드입니다. ProvideNstPointSVO:{}", svo);
    		throw new RestException(HttpStatus.BAD_REQUEST, "이미 지급된 리워드입니다.");
    	}

    	/* 적립금사용일수 */
    	svo.setPnUseDdCunt(30);

        OrderPointSaveRVO orderPointSaveRVO = new OrderPointSaveRVO();
		/* 적립금사용일수 */
        orderPointSaveRVO.setPnUseDdCunt(svo.getPnUseDdCunt());
		/* 적립금구분코드 */
        orderPointSaveRVO.setPnTpCd("20");
		/* 고객ID */
        orderPointSaveRVO.setCstId(svo.getCstId());
		/* 처리여부 */
        orderPointSaveRVO.setHngYn("Y");
		/* 적립금금액 */
        orderPointSaveRVO.setPnAmt(new BigDecimal(svo.getPnAmt()));
		/* 적립금부여잔여금액 (적립금금액과 동일하게 설정) */
		orderPointSaveRVO.setPnAlwnRmAmt(orderPointSaveRVO.getPnAmt());
		/* 적립금처리내역내용 */
        orderPointSaveRVO.setPnHngSttCnn("엔스테이션_" + svo.getNstAdNm());
        orderPointSaveRVO.setInstprId(svo.getInstprId());
        orderPointSaveRVO.setMdfprId(svo.getMdfprId());

		/* 적립금유형코드(이벤트유형) */
        orderPointSaveRVO.setPnClsfCd("88");
		/* 적립금부여코드(엔스테이션) */
        orderPointSaveRVO.setPnAlwnTpCd("220");

		/* 적립금부여내역저장 */
        if (promotionMapper.insertSavePointDetail(orderPointSaveRVO) < 1
                || orderPayMapper.insertSavePointDetailM(orderPointSaveRVO) < 1) {
        	LOG.error("적립금 지급에 실패하였습니다. OrderPointSaveRVO:{}", orderPointSaveRVO);
        	throw new RestException(HttpStatus.BAD_REQUEST, "적립금 지급에 실패하였습니다. 잠시 후 다시 시도해 주세요.");
        }

        svo.setPnAlwnSttSeq(orderPointSaveRVO.getPnAlwnSttSeq());

		/* 엔스테이션 적립금 수신 이력 저장 */
        promotionMapper.insertNstPointHistory(svo);

        try {
			/* push 발송 요청 */
        	restUtil.sendPOSTRestFul(emtcGWUrl + "/push/nst/point", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			LOG.error("error request push: {}", e.getMessage());
		}

    	return true;
    }

    /**
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.cstord.api.service.PromotionService#entryPromotion(com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveSVO)
    */
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	@IntegrityConstraint(trstId = "'TRC004-'.concat(#svo.getIntgEventId()).concat(#svo.getCstId())")
	public boolean entryPromotion(EntryCustomerSaveSVO svo) throws RestException {
		svo.setInstprId("kshop");
		svo.setMdfprId("kshop");
		if(promotionMapper.checkIsEntryPromotion(svo) > 0) {
			throw new RestException(HttpStatus.BAD_REQUEST, "이미 응모한 이벤트입니다.");
		}

		if(promotionMapper.entryPromotion(svo) > 0) {
			return true;
		} else {
			return false;
		}
	}

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.PromotionService#getGradeBenefitCouponList(com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO)
     */
    @Override
    public List<CouponRVO> getGradeBenefitCouponList(GradeBenefitSVO svo) {
        return promotionMapper.selectGradeBenefitCouponList(svo);
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.PromotionService#getGradeBenefitSavePointList(com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO)
     */
    @Override
    public List<OfferRVO> getGradeBenefitSavePointList(GradeBenefitSVO svo) {
        return promotionMapper.selectGradeBenefitSavePointList(svo);
    }

    @Override
    public List<CouponRVO> getDownload14CouponList(PromotionTargetSVO targetSvo) throws RestException {

        // 판매매체코드 확인
        String orgSlMdaTpCd = targetSvo.getSlMdaTpCd();
        String slMdaTpCd = getApplySaleMediaType(targetSvo.getPrdId(), targetSvo.getSlMdaTpCd());
        targetSvo.setSlMdaTpCd(slMdaTpCd);

        // 통합행사대상값 세팅
        PromotionTargetRVO targetRvo = promotionMapper.getPromotionTarget(targetSvo);
//        PromotionTargetRVO targetRvo = dspDbMapper.getPromotionTarget(targetSvo);
        if(null == targetRvo) {
            return null;
        }

        //판매매체코드 원복
        targetSvo.setSlMdaTpCd(orgSlMdaTpCd);

        PromotionSVO promotionSvo = new PromotionSVO(targetSvo, targetRvo);

        promotionSvo.setIntgEventTpCd("10");  // 통합행사구분코드 : 프로모션
        promotionSvo.setEventBnftPrvsTpCd("10");  // 행사혜택제공구분코드 : 일반
        promotionSvo.setOfrPrvsMtdTpCd("10");  // 오퍼제공방식구분코드 : 시스템자동
        promotionSvo.setOfrPrvsPntmTpCd("14");  // 오퍼제공시점구분코드 : 결제완료시
        promotionSvo.setBhvrTpCd("10");  // 행동구분코드 : 상품구매
        promotionSvo.setEventTrtTpCd("10");  // 행사대상구분코드 : 상품별
        promotionSvo.setOfrClsClsfCd(CodeConstants.OFR_CLS_CLSF_CD_50);  // 오퍼분류유형코드 : 쿠폰
        setMdaCds(promotionSvo);

        // 다운로드 쿠폰 조회
        List<CouponRVO> resultRvoList =  promotionMapper.getDownloadCouponList(promotionSvo);

        return resultRvoList;
    }

    @Override
    public List<CouponRVO> getDownload15CouponList(PromotionTargetSVO targetSvo) throws RestException {

        // 판매매체코드 확인
        String orgSlMdaTpCd = targetSvo.getSlMdaTpCd();
        String slMdaTpCd = getApplySaleMediaType(targetSvo.getPrdId(), targetSvo.getSlMdaTpCd());
        targetSvo.setSlMdaTpCd(slMdaTpCd);

        // 통합행사대상값 세팅
        PromotionTargetRVO targetRvo = promotionMapper.getPromotionTarget(targetSvo);
//        PromotionTargetRVO targetRvo = dspDbMapper.getPromotionTarget(targetSvo);
        if(null == targetRvo) {
            return null;
        }

        //판매매체코드 원복
        targetSvo.setSlMdaTpCd(orgSlMdaTpCd);

        PromotionSVO promotionSvo = new PromotionSVO(targetSvo, targetRvo);

        promotionSvo.setIntgEventTpCd("10");  // 통합행사구분코드 : 프로모션
        promotionSvo.setEventBnftPrvsTpCd("10");  // 행사혜택제공구분코드 : 일반
        promotionSvo.setOfrPrvsMtdTpCd("10");  // 오퍼제공방식구분코드 : 시스템자동
        promotionSvo.setOfrPrvsPntmTpCd("15");  // 오퍼제공시점구분코드 : 배송완료시
        promotionSvo.setBhvrTpCd("10");  // 행동구분코드 : 상품구매
        promotionSvo.setEventTrtTpCd("10");  // 행사대상구분코드 : 상품별
        promotionSvo.setOfrClsClsfCd(CodeConstants.OFR_CLS_CLSF_CD_50);  // 오퍼분류유형코드 : 쿠폰
        setMdaCds(promotionSvo);

        // 다운로드 쿠폰 조회
        List<CouponRVO> resultRvoList =  promotionMapper.getDownloadCouponList(promotionSvo);

        return resultRvoList;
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
	 * 노출매체 Setting, deviceType 추가
	 *
	 * @author mega
	 * @since 2019. 10. 13.
	 * @param promotionSvo
	 */
    private void setMdaCds(PromotionSVO promotionSvo, String deviceType) {
    	if (StringUtils.isNotEmpty(promotionSvo.getMdaCd())) {
    		promotionSvo.setMdaCds(new String[] {promotionSvo.getMdaCd()});
    		return;
    	}
    	if (StringUtils.isEmpty(deviceType)) {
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
		switch(deviceType) {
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
    

    @Override
    public void insertOrdPmtAcpX(PromotionOrdPmtAcpXSVO ordPmtAcpXSVO) throws RestException {
    	promotionMapper.insertOrdPmtAcpX(ordPmtAcpXSVO);
    }

	private String getApplySaleMediaType(String prdId, String slMdaTpCd) {
		List<String> slMdaTpCdList = promotionMapper.getSaleMediaType(prdId);

		if (slMdaTpCdList.contains(slMdaTpCd)) {
			return slMdaTpCd;
		} else {
			switch (slMdaTpCd) {
				case SL_MDA_TP_CD_61:
					if (slMdaTpCdList.contains(SL_MDA_TP_CD_65)) {
						return SL_MDA_TP_CD_65;
					} else if (slMdaTpCdList.contains(SL_MDA_TP_CD_01)) {
						return SL_MDA_TP_CD_01;
					} else {
						return SL_MDA_TP_CD_70;
					}
				case SL_MDA_TP_CD_65:
					if (slMdaTpCdList.contains(SL_MDA_TP_CD_61)) {
						return SL_MDA_TP_CD_61;
					} else if (slMdaTpCdList.contains(SL_MDA_TP_CD_01)) {
						return SL_MDA_TP_CD_01;
					} else {
						return SL_MDA_TP_CD_70;
					}
				default:
					if (slMdaTpCdList.contains(SL_MDA_TP_CD_01)) {
						return SL_MDA_TP_CD_01;
					} else {
						return SL_MDA_TP_CD_70;
					}
			}
		}
	}

	@Override
	public boolean hasCoupon(ProvideCouponSVO svo) throws RestException {
		// TODO Auto-generated method stub
		List<HaveCouponRVO> hasCoupon = promotionMapper.hasCoupon(svo);
		if(!hasCoupon.isEmpty() && hasCoupon.size() > 0) {
			return true;
		}
		return false;
	}

	// KSHOPSR-7349 진행 중인 상품평 프로모션 목록 조회
	@Override
	public List<CouponRVO> getGdasOngoingPromotionList(EventValidationSVO svo) throws RestException {
		// 01. 판매매체, 주문매체 코드 설정
		PromotionTargetSVO targetSvo = new PromotionTargetSVO();
		targetSvo.setServiceChannel(svo.getServiceChannel());
		targetSvo.setAppKind(svo.getAppKind());
		
		if((CodeConstants.EC).equals(svo.getDeviceType())) {
			targetSvo.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_61);
			targetSvo.setOrdMdaTpCd(CodeConstants.ORD_MDA_CD_WEB);
		} else {
			targetSvo.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_65);
			targetSvo.setOrdMdaTpCd(CodeConstants.ORD_MDA_CD_MOB);
		}

		// 02. 프로모션 대상 상품 정보 조회
		String slMdaTpCd = getApplySaleMediaType(svo.getPrdId(), targetSvo.getSlMdaTpCd());
		targetSvo.setPrdId(svo.getPrdId());
		targetSvo.setSlMdaTpCd(slMdaTpCd);
		PromotionTargetRVO targetRvo = promotionMapper.getPromotionTarget(targetSvo);

		// 03. 고객 정보 설정
		targetSvo.setCstId(svo.getCstId());
		targetSvo.setDeviceType(svo.getDeviceType());

		// 04. 상품평 프로모션 조회
		PromotionSVO promotionSvo = new PromotionSVO(targetSvo, targetRvo);
		this.setMdaCds(promotionSvo, svo.getDeviceType());

		promotionSvo.setIntgEventTpCd("10");  					// 통합행사구분코드 : 프로모션
		promotionSvo.setEventBnftPrvsTpCd("10");  				// 행사혜택제공구분코드 : 일반
		promotionSvo.setOfrPrvsMtdTpCd("10");  					// 오퍼제공방식구분코드 : 시스템자동
		promotionSvo.setOfrPrvsPntmTpCd("18");  				// 오퍼제공시점구분코드 : 상품평작성
		promotionSvo.setBhvrTpCd("20");  						// 행동구분코드 : 비구매
		promotionSvo.setEventTrtTpCd("10");  					// 행사대상구분코드 : 상품별
		promotionSvo.setAllCardEventTpCd("90"); 				// 제휴카드행사구분코드 : 미선택
		promotionSvo.setOfrClsClsfCd("20"); 					// 오퍼분류유형코드 : 적립금

		// 05. 상품평 프로모션 목록 (별점 : 32, 별점+상품평 : 20, 별점+상품평+이미지 : 21)
		List<CouponRVO> gdasPromotionList = promotionMapper.getGdasPromotionList(promotionSvo);
		if(gdasPromotionList != null && gdasPromotionList.size() > 0) {
			List<String> intgEventIds = new ArrayList<>();

			for(CouponRVO rvo : gdasPromotionList) {
				LOG.info("gdasPromotionList rvo : {}", rvo);
				// KSHOPSR-7349 포토상품평 프로모션 적립금 노출을 위한 처리
				if("21".equals(rvo.getBhvrTpDtlCd())) {
					intgEventIds.add(rvo.getIntgEventId());
				}
			}
			if(intgEventIds.size() > 0) {
				OrderPointSaveRVO orderPointSaveRVO = promotionMapper.selectOferInfoWithIntgEventIds(intgEventIds);
				if(orderPointSaveRVO != null) {
					LOG.info("orderPointSaveRVO.getPnAmt().intValue() : {}", orderPointSaveRVO.getPnAmt().intValue());
					svo.setOfrAmt(orderPointSaveRVO.getPnAmt());
				}
			}
		}
		return gdasPromotionList;
	}

	// KSHOPSR-7349 진행 중인 상품평 프로모션 목록 조회
	@Override
	public List<CouponRVO> getGdasPromotionPntList(EventValidationSVO svo) throws RestException {
		// 01. 판매매체, 주문매체 코드 설정
		PromotionTargetSVO targetSvo = new PromotionTargetSVO();
		targetSvo.setServiceChannel(svo.getServiceChannel());
		targetSvo.setAppKind(svo.getAppKind());
		
		if((CodeConstants.EC).equals(svo.getDeviceType())) {
			targetSvo.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_61);
			targetSvo.setOrdMdaTpCd(CodeConstants.ORD_MDA_CD_WEB);
		} else {
			targetSvo.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_65);
			targetSvo.setOrdMdaTpCd(CodeConstants.ORD_MDA_CD_MOB);
		}

		// 02. 프로모션 대상 상품 정보 조회
		String slMdaTpCd = getApplySaleMediaType(svo.getPrdId(), targetSvo.getSlMdaTpCd());
		targetSvo.setPrdId(svo.getPrdId());
		targetSvo.setSlMdaTpCd(slMdaTpCd);
		PromotionTargetRVO targetRvo = promotionMapper.getPromotionTarget(targetSvo);

		// 03. 고객 정보 설정
		targetSvo.setCstId(svo.getCstId());
		targetSvo.setDeviceType(svo.getDeviceType());

		// 04. 상품평 프로모션 조회
		PromotionSVO promotionSvo = new PromotionSVO(targetSvo, targetRvo);
		this.setMdaCds(promotionSvo, svo.getDeviceType());

		promotionSvo.setIntgEventTpCd("10");  					// 통합행사구분코드 : 프로모션
		promotionSvo.setEventBnftPrvsTpCd("10");  				// 행사혜택제공구분코드 : 일반
		promotionSvo.setOfrPrvsMtdTpCd("10");  					// 오퍼제공방식구분코드 : 시스템자동
		promotionSvo.setOfrPrvsPntmTpCd("18");  				// 오퍼제공시점구분코드 : 상품평작성
		promotionSvo.setBhvrTpCd("20");  						// 행동구분코드 : 비구매
		promotionSvo.setEventTrtTpCd("10");  					// 행사대상구분코드 : 상품별
		promotionSvo.setAllCardEventTpCd("90"); 				// 제휴카드행사구분코드 : 미선택
		promotionSvo.setOfrClsClsfCd("20"); 					// 오퍼분류유형코드 : 적립금

		// 05. 상품평 프로모션 목록 (별점 : 32, 별점+상품평 : 20, 별점+상품평+이미지 : 21)
		List<CouponRVO> gdasPromotionList = promotionMapper.getGdasPromotionList(promotionSvo);
		//순서 임이로 사진, 일반, 별점 순으로 하기위해 별도의 LIST 생성
		List<CouponRVO> gdasPromotionSortList = new ArrayList<CouponRVO>();

		List<String> intgEventIdList = new ArrayList<>();
		List<OrderPointSaveRVO> orderPointSaveList = new ArrayList<OrderPointSaveRVO>();
		if(gdasPromotionList != null && gdasPromotionList.size() > 0) {
			gdasPromotionSortList.add(new CouponRVO()); //사진
			gdasPromotionSortList.add(new CouponRVO()); //일반
			gdasPromotionSortList.add(new CouponRVO()); //별점

			for(CouponRVO rvo : gdasPromotionList) {
				intgEventIdList.add(rvo.getIntgEventId());
			}
			orderPointSaveList = promotionMapper.selectOferInfoList(intgEventIdList);
			if(orderPointSaveList != null && orderPointSaveList.size() > 0) {
				for(OrderPointSaveRVO opvo : orderPointSaveList) {
					for(CouponRVO cvo : gdasPromotionList) {
						if(opvo.getIntgEventId().equals(cvo.getIntgEventId())){
							cvo.setMaxDsnAmt(opvo.getPnAmt());
							if("21".equals(cvo.getBhvrTpDtlCd()) && !svo.isFoodlike()){
								if(gdasPromotionSortList.get(0).getBhvrTpDtlCd() == null){
									gdasPromotionSortList.set(0, cvo);
								}else if(gdasPromotionSortList.get(0).getBhvrTpDtlCd() != null && gdasPromotionSortList.get(0).getMaxDsnAmt().compareTo(opvo.getPnAmt()) < 0){
									gdasPromotionSortList.set(0, cvo);
								}
							}else if("20".equals(cvo.getBhvrTpDtlCd()) && !svo.isFoodlike()){
								if(gdasPromotionSortList.get(1).getBhvrTpDtlCd() == null){
									gdasPromotionSortList.set(1, cvo);
								}else if(gdasPromotionSortList.get(1).getBhvrTpDtlCd() != null && gdasPromotionSortList.get(1).getMaxDsnAmt().compareTo(opvo.getPnAmt()) < 0){
									gdasPromotionSortList.set(1, cvo);
								}
                            }else if("32".equals(cvo.getBhvrTpDtlCd())){
								if(gdasPromotionSortList.get(2).getBhvrTpDtlCd() == null){
									gdasPromotionSortList.set(2, cvo);
								}else if(gdasPromotionSortList.get(2).getBhvrTpDtlCd() != null && gdasPromotionSortList.get(2).getMaxDsnAmt().compareTo(opvo.getPnAmt()) < 0){
									gdasPromotionSortList.set(2, cvo);
								}
							}
						}
					}
				}
			}
			gdasPromotionSortList = gdasPromotionSortList.stream().filter(p->p.getBhvrTpDtlCd() != null).collect(Collectors.toList());
		}

		return gdasPromotionSortList;
	}

	@Override
	public boolean provideReward(EventValidationSVO svo) throws RestException {
		// 행동구분상세코드로 이벤트를 조회하여 알맞은 리워드 지급
		LOG.info("provideReward svo : {}", svo);

		// KSHOPSR-7670 상품평작성인 경우 통합행사 대상상세 체크하도록 개선
		// TODO 쿠폰 지급 처리 필요
		List<CouponRVO> eventList = null;
		if("20".equals(svo.getBhvrTpDtlCd())) {
			eventList = this.getGdasPromotionList(svo);
		} else {
			eventList = promotionMapper.getEventInfoWithoutId(svo);
		}

		if (eventList != null && CollectionUtils.isNotEmpty(eventList)) {
            List<String> intgEventIds = new ArrayList<>();
			for(CouponRVO event : eventList) {
				LOG.info("eventList : {}", event);

				try {
					if (StringUtil.isNotEmpty(event.getCpnId())) {
						ProvideCouponSVO coupon = new ProvideCouponSVO();
						coupon.setInstprId(svo.getInstprId());
						coupon.setMdfprId(svo.getMdfprId());
						coupon.setIntgEventId(event.getIntgEventId());
						coupon.setCpnId(event.getCpnId());
						coupon.setIseCstId(svo.getCstId());
						coupon.setCstPstnClsCd(svo.getCstPstnClsCd());
						coupon.setCstGdTpCd(svo.getCstGdTpCd());
						coupon.setEmYn(svo.getEmYn());

						provideCoupon(coupon);
					} else {
						ProvidePointSVO point = new ProvidePointSVO();
						point.setInstprId(svo.getInstprId());
						point.setMdfprId(svo.getMdfprId());
						point.setIntgEventId(event.getIntgEventId());
						point.setIseCstId(svo.getCstId());
						point.setCstPstnClsCd(svo.getCstPstnClsCd());
						point.setCstGdTpCd(svo.getCstGdTpCd());
						point.setEmYn(svo.getEmYn());

						if(StringUtil.isNotEmpty(svo.getOrdId()) && StringUtil.isNotEmpty(svo.getOrdSeq())) {
						    point.setOrdId(svo.getOrdId());
						    point.setOrdSeq(svo.getOrdSeq());
						}

						// KSHOPSR-7349 적립금 프로모션 목록이 있으면 우선 순위 적용하여 지급하도록 처리
						if("20".equals(svo.getBhvrTpDtlCd())) {
							intgEventIds.add(point.getIntgEventId());
						} else {
							providePoint(point);

							// KSHOPSR-7670 상품평 적립금 지급금액 노출을 위한 처리
							if("20".equals(svo.getBhvrTpDtlCd())) {
								OrderPointSaveRVO orderPointSaveRVO = promotionMapper.selectOferInfo(event.getIntgEventId());
								svo.setOfrAmt(orderPointSaveRVO.getPnAmt());
							}
						}
					}
				} catch (Exception e) {
					continue;
				}
			}

			// KSHOPSR-7349 적립금 프로모션 목록이 있으면 우선 순위 적용하여 지급하도록 처리
            if(intgEventIds.size() > 0) {
            	// 우선 순위 적용된 적립 프로모션
            	OrderPointSaveRVO orderPointSaveRVO = promotionMapper.selectOferInfoWithIntgEventIds(intgEventIds);

            	if(orderPointSaveRVO != null) {
            		LOG.info("orderPointSaveRVO : {}", orderPointSaveRVO);

        			ProvidePointSVO point = new ProvidePointSVO();
        			point.setInstprId(svo.getInstprId());
        			point.setMdfprId(svo.getMdfprId());
        			point.setIntgEventId(orderPointSaveRVO.getIntgEventId());
        			point.setIseCstId(svo.getCstId());
        			point.setCstPstnClsCd(svo.getCstPstnClsCd());
        			point.setCstGdTpCd(svo.getCstGdTpCd());
        			point.setEmYn(svo.getEmYn());

        			if(StringUtil.isNotEmpty(svo.getOrdId()) && StringUtil.isNotEmpty(svo.getOrdSeq())) {
					    point.setOrdId(svo.getOrdId());
					    point.setOrdSeq(svo.getOrdSeq());
					}

        			providePoint(point);

            		svo.setOfrAmt(orderPointSaveRVO.getPnAmt());
            	}
            }
			return true;
		}

		return false;
	}

	@Override
	public boolean entryAttendance(AttnEventSVO svo) throws RestException {
		EntryCustomerSaveRVO rvo = new EntryCustomerSaveRVO();

		svo.setType("today");
        if(promotionMapper.getAcmlAttnCnt(svo) > 0) {
            throw new RestException(HttpStatus.BAD_REQUEST, "이미 응모한 이벤트입니다.");
        }

        svo.setType("month");
        int acmlAttnCnt = promotionMapper.getAcmlAttnCnt(svo) + 1;

        Calendar cal = Calendar.getInstance();
        int lastDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        LOG.info("lastDay : " + lastDay);

        CommCodeVO commCodeVO = new CommCodeVO();
        commCodeVO.setCodeGrpId("ATTN_INTG_EVENT_ID");

        if(acmlAttnCnt == 10) {
        	//10일 누적 출석
        	commCodeVO.setCode("001");
        }else if(acmlAttnCnt == 20) {
        	//20일 누적 출석
        	commCodeVO.setCode("002");
        }else if(acmlAttnCnt == lastDay) {
        	//한달 개근
        	commCodeVO.setCode("003");
        }
        LOG.info("commCodeVO : {}", commCodeVO);

        if(commCodeVO.getCode() != null) {
            String attnEventId = "";
            List<CommCodeVO> commCodeRVO = BOcodeDbMapper.getBOCodeInfo(commCodeVO);
            if(commCodeRVO.size() > 0) {
            	attnEventId = commCodeRVO.get(0).getUsrDfnt1Val();
            }

            if(StringUtils.isNotEmpty(attnEventId)) {
            	ProvidePointSVO point = new ProvidePointSVO();
            	point.setInstprId(svo.getInstprId());
            	point.setMdfprId(svo.getMdfprId());
            	point.setIntgEventId(attnEventId);
            	point.setIseCstId(svo.getIseCstId());
            	point.setCstPstnClsCd(svo.getCstPstnClsCd());
            	point.setEmYn(svo.getEmYn());

            	providePoint(point);

            	svo.setIntgEventId(attnEventId);
            }
        }

        if(promotionMapper.insertAttendInfo(svo) < 1) {
            throw new RestException(HttpStatus.BAD_REQUEST, "이벤트 응모에 실패하였습니다. 잠시 후 다시 시도해 주세요.");
        }
		return true;
	}
	
	/**
	 * 고객등급 쿠폰 자동 다운로드
	 * required : cstId, emYn, cstPstnClsCd, instprId, mdfprId
	 * 실행시점 : 통합회원가입 시점 한번만 실행, 배치로 매월1일 실행
	 * @param svo
	 * @throws RestException
	 */
	public void provideGradeCoupon(ProvideCouponSVO svo) throws RestException {
		// 필수조건 체크
		if (svo.getIseCstId() == null || svo.getCstGdTpCd() == null || svo.getEmYn() == null || svo.getCstPstnClsCd() == null) {
			throw new RestUnwatchedException(EVENT_NOT_FOUND);
		}
		// 고객등급에 맞는 쿠폰 정보 조회
		List<ProvideCouponSVO> couponList = promotionMapper.selectGradeCouponList(svo);
		for (ProvideCouponSVO cpn : couponList) {
			cpn.setIseCstId(svo.getIseCstId());
			cpn.setCstGdTpCd(svo.getCstGdTpCd());
			cpn.setCstPstnClsCd(svo.getCstPstnClsCd());
			cpn.setEmYn(svo.getEmYn());
			cpn.setInstprId(svo.getInstprId());
			cpn.setMdfprId(svo.getMdfprId());
			provideCoupon(cpn);
		}
	}

	@Override
	public List<CouponRVO> getGradeCouponEventInfo(List<ProvideCouponSVO> svo) throws RestException {
		// TODO Auto-generated method stub
		List<String> intgEventIdList = new ArrayList<String>();
		
		if(StringUtil.isNotEmpty(svo.get(0).getIntgEventThmId())) {
			intgEventIdList = promotionMapper.selectGradeEventId(svo.get(0).getIntgEventThmId());
		} else {
			for(ProvideCouponSVO pSvo:svo) {
				intgEventIdList.add(pSvo.getIntgEventId());
			}
		}

		if(intgEventIdList != null && intgEventIdList.size() > 0) {

		    LOG.info("getGradeCouponEventInfo CstGdTpCd ({}) BzetLvYn({}) ", svo.get(0).getCstGdTpCd(), svo.get(0).getBzetLvYn());

		    // 고객 등급 골드 && 제휴 등급 유효
            if( StringUtil.isNotEmpty(svo.get(0).getCstGdTpCd()) && "111".equals(svo.get(0).getCstGdTpCd())
                    &&  StringUtil.isNotEmpty(svo.get(0).getBzetLvYn()) && "Y".equals(svo.get(0).getBzetLvYn()) ) {

                List<CouponRVO> cpnList = promotionMapper.getGradeCouponEventInfo(svo.get(0).getCstGdTpCd(), svo.get(0).getIseCstId(), intgEventIdList);

                // 멤버쉽 쿠폰 && 다운 받은건지 체크 && 제휴 등급 가입일 > 기 쿠폰 다운로드일
                for(CouponRVO cpn:cpnList) {

                    LOG.info("getGradeCouponEventInfo CpnId ({}) BhvrTpDtlCd ({}) InstDtm ({}) IseYn ({}) CstGdApDate({}) ", cpn.getCpnId(), cpn.getBhvrTpDtlCd(), cpn.getInstDtm(), cpn.getIseYn(), svo.get(0).getCstGdApDate());

                    if(StringUtil.isNotEmpty(cpn.getBhvrTpDtlCd()) && "25".equals(cpn.getBhvrTpDtlCd())
                            && StringUtil.isNotEmpty(svo.get(0).getCstGdApDate()) &&  StringUtil.isNotEmpty(cpn.getInstDtm())
                            && svo.get(0).getCstGdApDate().getTime() > cpn.getInstDtm().getTime() && cpn.getIseYn().equalsIgnoreCase("Y")){
                            // ISEYN 값을 N으로 변경
                            cpn.setIseYn("N");
                            LOG.info("getGradeCouponEventInfo CpnId ({}) IseYn ({})) ", cpn.getCpnId() , cpn.getIseYn());
                            break;
                    }
                }
                return cpnList;
            }else {
                return promotionMapper.getGradeCouponEventInfo(svo.get(0).getCstGdTpCd(), svo.get(0).getIseCstId(), intgEventIdList);
            }
		}

		return null;
	}

	/**
	 * @Author Andrew Kim
	 * @Date 2022-03-21
	 * @Desc 제휴 마케팅 정보 확인
	 * @return
	 */
	@Override
	public List<Map<String, Object>> chkAllianceMktYn() {
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();

		try {
			resultList = promotionMapper.chkAllianceMktYn();
		} catch(Exception e) {
			LOG.error("===== Error : " + e.toString());
		}

		return resultList;
	}


	@Override
	public PromotionAlphaPayEventRVO alphaPayEntryPromition(EntryPromotionCustomerSVO svo) throws RestException {
		PromotionAlphaPayEventRVO rvo = new PromotionAlphaPayEventRVO();

		// 오늘날짜의 응모 프로모션 ID를 조회한다.
		String promoId = promotionMapper.selectFindPromotionId(svo.getIntgEventIdList());

		if (StringUtil.isEmpty(promoId)) {
			// 시작날짜 , 종료날짜 체크 하여 문구 다르게 노출
			Date now = new Date();
			Date startDtm = DateUtil.getDate("20220805000000", "yyyyMMddHHmmss");
			Date endDtm = DateUtil.getDate("20220819235959", "yyyyMMddHHmmss");

			rvo.setEntryResult(false);
			if(now.before(startDtm)) {
				rvo.setEntryResultMsg("이벤트 오픈전입니다.");
			} else if(now.after(endDtm)) {
				rvo.setEntryResultMsg("본 이벤트는 8월 19일까지로<br>이벤트가 종료되었습니다.");
			} else {
				rvo.setEntryResultMsg("응모 프로모션 정보가 없습니다.");
			}

			return rvo;
		}

		// 알파페이 등록 조회
		AlphaPayCustomerInfoRVO payRvo = mypageAlphaPayMapper.selectAlphaPayRegisterInfo(svo.getCstId());

		if (payRvo == null) {
			rvo.setEntryResult(false);
			rvo.setEntryResultMsg("고객정보가 없습니다.");
			return rvo;
		}

		rvo.setAlphaPayCstInfo(payRvo);

		// 임직원여부
		if (CodeConstants.YN_Y.equals(payRvo.getExempYn())) {
			rvo.setEntryResult(false);
			rvo.setEntryResultMsg("임직원은 응모가<br>불가한 이벤트입니다.");
			return rvo;
		}

		// 알파페이 등록여부
		if (StringUtil.isEmpty(payRvo.getWpayCstKey())) {
			rvo.setEntryResult(false);
			rvo.setEntryResultCd("205");
			rvo.setEntryResultMsg("알파페이 등록 (결제수단 등록포함)<br>후 응모가 가능합니다.<br>알파페이에 등록하시겠습니까?");
			return rvo;
		}

		// 알파페이 결제수단 등록 여부
		AlphaPayPayinfosSVO paysvo = new AlphaPayPayinfosSVO();
		paysvo.setWpayUserKey(payRvo.getWpayCstKey());
		AlphaPayPayinfosRVO payrvo = mypageAlphaPayService.searchPayInfos(paysvo);

		if (payrvo == null || !"0000".equals(payrvo.getResultCode()) || payrvo.getPayList().isEmpty()) {
			rvo.setEntryResult(false);
			rvo.setEntryResultCd("205");
			rvo.setEntryResultMsg("알파페이 등록 (결제수단 등록포함)<br>후 응모가 가능합니다.<br>알파페이에 등록하시겠습니까?");
			return rvo;
		}

		// 일별 재응모 체크(일 1회만 가능)
		EntryCustomerSaveSVO ecsvo = new EntryCustomerSaveSVO();
		ecsvo.setIntgEventId(promoId);
		ecsvo.setCstId(svo.getCstId());
		ecsvo.setCtgrType("alphaPayEntry");
		OrderUtil.setMcLoginInfo(ecsvo);

		if(promotionMapper.checkIsEntryPromotion(ecsvo) > 0) {
			rvo.setEntryResult(false);
			rvo.setEntryResultMsg("오늘 이벤트에 응모하셨습니다.<br>내일 다시 응모해주세요.");
			return rvo;
		}

		// 응모프로모션 등록 처리
		if(promotionMapper.insertAlphaPayEntryPromotion(ecsvo) > 0) {
			rvo.setEntryResult(true);
			rvo.setEntryResultMsg("이벤트 응모가 완료되었습니다.<br>내일도 응모해주세요.");
			return rvo;
		}

		rvo.setEntryResult(false);
		rvo.setEntryResultMsg("응모하기 처리시 오류가 발생했습니다.");
		return rvo;
	}

	@Override
	public List<EntryCustomerResultRVO> getEntryPromotionWinner(EntryPromotionCustomerSVO svo) throws RestException {
		// 당첨자 조회
		List<EntryCustomerResultRVO> list =  promotionMapper.selectEntryWinnerResultList(svo);

		if (list != null && list.size() > 0) {
			for (EntryCustomerResultRVO rvo : list) {
				// K쇼핑 ID 마스킹(뒤에 3자리)
				if (StringUtil.isNotEmpty(rvo.getWebMmrId())) {
					int maskingIdSize = 0;

					if (rvo.getWebMmrId().indexOf("@") > -1) {
						maskingIdSize = rvo.getWebMmrId().indexOf("@")-2;
					} else {
						maskingIdSize = rvo.getWebMmrId().length() - 3;
					}

					String masking = "";
					for (int i=0; i < maskingIdSize; i++) {
						masking += "*";
					}

					if (rvo.getWebMmrId().indexOf("@") > -1) {
						rvo.setWebMmrId(rvo.getWebMmrId().substring(0,2).concat(masking).concat(rvo.getWebMmrId().substring(rvo.getWebMmrId().indexOf("@"), rvo.getWebMmrId().length())));
					} else {
						rvo.setWebMmrId(rvo.getWebMmrId().substring(0,3).concat(masking));
					}
				}

				// 고객이름 가운데 마스킹
				if (StringUtil.isNotEmpty(rvo.getCstNm())) {
					rvo.setCstNm(rvo.getCstNm().substring(0,rvo.getCstNm().length()-1).concat("*"));
				}

				// 휴대폰 번호 뒷자리 마스킹
				if (StringUtil.isNotEmpty(rvo.getPhoneNo())) {
					rvo.setPhoneNo(("**").concat(rvo.getPhoneNo().substring(rvo.getPhoneNo().length()-2, rvo.getPhoneNo().length())));
				}

				// 날짜 변환
				if (StringUtil.isNotEmpty(rvo.getAplctDtm())) {
					SimpleDateFormat month = new SimpleDateFormat("MM");
					SimpleDateFormat day = new SimpleDateFormat("dd");
					rvo.setResultDate(month.format(rvo.getAplctDtm()) + "월 " + day.format(rvo.getAplctDtm()) +"일");
				}
			}
		}

		return list;
	}

	/**
	 * 제휴 골드 등급 부여 처리 추가 2022-08-19 by Andrew Kim
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@Override
	public SpecialplanBzetRVO provideBzetGrade(SpecialplanBzetSVO svo) throws RestException {
		SpecialplanBzetRVO rvo = new SpecialplanBzetRVO();

		// 제휴업체 코드와 고객아이디로 임직원여부, 제휴 VIP 가입여부 확인 진행
		// 임직원인 경우 가입 제한 처리 추가
		// 일반 회원인 경우 제휴 VIP 가입 진행 -> 기존 다른 업체로 제휴 VIP 가입되어 있는 경우에는 추가 가입 불가 처리 추가

        LOG.info(">>>>> provideBzetGrade bzetCode  :{}" , svo.getBzetCode());
        LOG.info(">>>>> provideBzetGrade cst_id  :{}" , svo.getCstId());

		if(null != svo) {
			if(null != svo.getCstId() && !"".equals(svo.getCstId()) && null != svo.getBzetCode() && !"".equals(svo.getBzetCode())) {

			    LOG.info(">>>>>> 1");

				// 1. 고객 아이디로 임직원 여부 조회
				int emYn = 0;
				Map<String, Object> paramMap = new HashMap<String, Object>();
				paramMap.put("cstId", svo.getCstId());
				emYn = promotionMapper.getEmYn(paramMap);

				LOG.info(">>>>> provideBzetGrade emYn {}" , emYn);
                LOG.info(">>>>>> 2");

				if(0 < emYn) {
				    LOG.info(">>>>>> 3");
					rvo.setEmYn("Y");
					rvo.setResultCode("994");
					rvo.setResultMessage("임직원분들은 가입하실 수 없습니다.");
				} else {

				    LOG.info(">>>>>> 4");
					// 2. 고객 아이디로 제휴 골드 가입 여부 조회 (고객 아이디와 현재 일시 기준으로 아직 종료되지 않은 제휴 골드 등급 정보 존재 여부 확인)
					rvo.setEmYn("N");
					int bzetRegYn = 0;
					bzetRegYn = promotionMapper.getBzetRegYn(paramMap);
					LOG.info(">>>>>> 5");
					if(0 < bzetRegYn) {
						// 등급 부여 이력이 있을 경우 중복 등급 부여 불가
						rvo.setBzetRegYn("Y");
						rvo.setResultCode("995");
						rvo.setResultMessage("이미 적용된 VIP 제휴 등급이 있습니다.");
                        //                      해당 이벤트 기간이 종료 되었습니다.
                        // 해당 이벤트 기간이 아닙니다. 확인 후 다시 진행해 주세요.

						LOG.info(">>>>>> 6");
					} else {
						// 등급 부여 이력이 없을 경우 신규 등급 부여 처리
						Map<String, Object> insertMap = new HashMap<String, Object>();
						Map<String, Object> bzetInfoMap = new HashMap<String, Object>();
						paramMap.put("bzetCode", svo.getBzetCode());    // 제휴업체의 기간 정보를 가져오기 위해 세팅
						LOG.info(">>>>>> 7");
						// 먼저 제휴 업체의 제휴 기간을 확인
						bzetInfoMap = promotionMapper.getBzetInfo(paramMap);
						LOG.info(">>>>>> 8");

						if(null != bzetInfoMap && 0 < bzetInfoMap.size()) {

						    bzetInfoMap.forEach((key, value) -> {
						        LOG.info(">>>>> bzetCode bzetInfoMap key {} , value {}" , key, String.valueOf(value));
						    });

						    String allLinkBgnDtmYn = String.valueOf(bzetInfoMap.get("ALLLINKBGNDTMYN"));
						    String allLinkClDtmYn = String.valueOf(bzetInfoMap.get("ALLLINKCLDTMYN"));

						    LOG.info(">>>>> provideBzetGrade allLinkBgnDtmYn {}" , allLinkBgnDtmYn);
						    LOG.info(">>>>> provideBzetGrade allLinkClDtmYn {}" , allLinkClDtmYn);

						    // 제휴사 이벤트 시작 전 인가?
						    if(!StringUtil.isEmpty(allLinkBgnDtmYn) && allLinkBgnDtmYn.equalsIgnoreCase("Y") ) {
						        LOG.info(">>>>>> 12-1");
						        rvo.setResultCode("987");
						        rvo.setResultMessage("해당 이벤트 기간이 아닙니다. 확인 후 다시 진행해 주세요.");
						    }
						    //제휴사 이벤트 종료 전 인가?
					        if(!StringUtil.isEmpty(allLinkClDtmYn) && allLinkClDtmYn.equalsIgnoreCase("N")) {
						        LOG.info(">>>>>> 12-2");
	                            rvo.setResultCode("989");
		                        rvo.setResultMessage("해당 이벤트 기간이 종료 되었습니다.");
		                    }

					        // 제휴 업체 정보가 유효 할 경우 해당 업체 정보와 고객 정보를 합하여 제휴 VIP 등급 부여 처리
					        if(!StringUtil.isEmpty(allLinkBgnDtmYn) && allLinkBgnDtmYn.equalsIgnoreCase("N")
					                && !StringUtil.isEmpty(allLinkClDtmYn) && allLinkClDtmYn.equalsIgnoreCase("Y")) {

                                insertMap.put("cstId", svo.getCstId());
                                insertMap.put("bzetCode", svo.getBzetCode());
                                insertMap.put("cstGdTpCd", BZET_VIP_CD);    // VIP 등급 코드

                                if(svo.getInstprId() == null) {
                                    CommonUtil.setSystemId(svo);
                                }
                                insertMap.put("instprId", svo.getInstprId());
                                insertMap.put("mdfprId", svo.getMdfprId());

                                Calendar cal = Calendar.getInstance();
                                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
                                String startDate = "";
                                String endDate = "";

                                cal.setTime(new Date());
                                startDate = sdf.format(cal.getTime()) + "000000";
                                insertMap.put("startDate", startDate);

                                cal.add(Calendar.MONTH, Integer.parseInt(String.valueOf(bzetInfoMap.get("MMS_CUNT"))));
                                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));    // 가입한 일시에 제휴 업체 부여 기간을 더한 후 나온 달의 마지막날로 설정
                                endDate = sdf.format(cal.getTime()) + "235959";
                                insertMap.put("endDate", endDate);

                                try {
                                    LOG.info(">>>>>> 9");
                                    int insertCnt = 0;
                                    insertCnt = promotionMapper.insertBzetCstInfo(insertMap);
                                    LOG.info(">>>>>> 10");
                                    rvo.setResultCode("200");
                                    rvo.setResultMessage("제휴 VIP 회원 가입에 성공하였습니다.");

                                    // 제휴 고객 정상 등록 후 데이터 조회 - 일단, 세션에 넣고 안되면, 넘겨서 처리하는 방식으로 진행
                                    CustomerFindCstIdSVO customerSvo = new CustomerFindCstIdSVO();
                                    customerSvo.setCstId(svo.getCstId());

                                    CustomerRVO customerRVO = customerMapper.searchCustomerByCstId(customerSvo);

                                    /*SessionUtil.setAllBzetNm(customerRVO.getAllBzetNm());
                                    SessionUtil.setBzetLvYn(customerRVO.getBzetLvYn());
                                    SessionUtil.setBzetLvClDtmYn(customerRVO.getBzetLvClDtmYn());
                                    SessionUtil.setCstGdApDate(DateUtil.format(customerRVO.getCstGdApDate(),"yyyyMMddHHmmss"));*/
                                    LOG.info(">>>>> insertBzetCstInfo 후 고객 정보 조회 allLinkBgnDtmYn getAllBzetNm {}" , customerRVO.getAllBzetNm());

                                    rvo.setAllBzetNm(customerRVO.getAllBzetNm());
                                    rvo.setBzetLvYn(customerRVO.getBzetLvYn());
                                    rvo.setBzetLvClDtmYn(customerRVO.getBzetLvClDtmYn());
                                    rvo.setCstGdApDate(customerRVO.getCstGdApDate());

                                } catch(Exception e) {
                                    LOG.info(">>>>>> 11");
                                    LOG.error("inserError : " + e.toString());
                                    rvo.setResultCode("999");
                                    rvo.setResultMessage("제휴 VIP 가입 도중 오류가 발생되었습니다.");
                                }
                            }
						}else { // 제휴 코드가 존재 하지 않습니다.
						    LOG.info(">>>>>> 12");
						    rvo.setResultCode("996");
						    rvo.setResultMessage("제휴 코드가 존재 하지 않습니다.");
						}
					}

				}
			} else {
			    LOG.info(">>>>>> 13");
				if(StringUtil.isEmpty(svo.getCstId())) {
					rvo.setResultCode("997");
					rvo.setResultMessage("제휴 골드 가입을 위한 고객 아이디값이 없습니다.");
				} else {
					rvo.setResultCode("998");
					rvo.setResultMessage("제휴 골드 가입을 위한 제휴 업체 코드값이 없습니다.");
				}
			}
		} else {
		    LOG.info(">>>>>> 14");
			// 요청값이 없을 경우 오류
			rvo.setResultCode("999");
			rvo.setResultMessage("제휴 골드 가입을 위한 필수값이 없습니다.");
		}

		LOG.info(">>>>>> 15");
		return rvo;
	}

	/**
	 * 행사대상상세 미적용 건 개선 2022-10-02 by minsung.lee
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	private List<CouponRVO> getGdasPromotionList(EventValidationSVO svo) {
		// 01. 판매매체, 주문매체 코드 설정
		PromotionTargetSVO targetSvo = new PromotionTargetSVO();

		if((CodeConstants.EC).equals(svo.getDeviceType())) {
			targetSvo.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_61);
			targetSvo.setOrdMdaTpCd(CodeConstants.ORD_MDA_CD_WEB);
		} else {
			targetSvo.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_65);
			targetSvo.setOrdMdaTpCd(CodeConstants.ORD_MDA_CD_MOB);
		}

		// 02. 프로모션 대상 상품 정보 조회
		String slMdaTpCd = getApplySaleMediaType(svo.getPrdId(), targetSvo.getSlMdaTpCd());
		targetSvo.setPrdId(svo.getPrdId());
		targetSvo.setSlMdaTpCd(slMdaTpCd);
		PromotionTargetRVO targetRvo = promotionMapper.getPromotionTarget(targetSvo);

		// 03. 고객 정보 설정
		targetSvo.setCstId(svo.getCstId());
		targetSvo.setDeviceType(svo.getDeviceType());

		// 04. 상품평 프로모션 조회
		PromotionSVO promotionSvo = new PromotionSVO(targetSvo, targetRvo);
		this.setMdaCds(promotionSvo, svo.getDeviceType());

		promotionSvo.setIntgEventTpCd("10");  					// 통합행사구분코드 : 프로모션
		promotionSvo.setEventBnftPrvsTpCd("10");  				// 행사혜택제공구분코드 : 일반
		promotionSvo.setOfrPrvsMtdTpCd("10");  					// 오퍼제공방식구분코드 : 시스템자동
		promotionSvo.setOfrPrvsPntmTpCd("18");  				// 오퍼제공시점구분코드 : 상품평작성
		promotionSvo.setBhvrTpCd("20");  						// 행동구분코드 : 비구매
		promotionSvo.setEventTrtTpCd("10");  					// 행사대상구분코드 : 상품별
		promotionSvo.setAllCardEventTpCd("90"); 				// 제휴카드행사구분코드 : 미선택
		promotionSvo.setOfrClsClsfCd("20"); 					// 오퍼분류유형코드 : 적립금

		List<CouponRVO> gdasPromotionList = promotionMapper.getGdasPromotionList(promotionSvo);

		// 05. 등록한 상품평에 맞는 프로모션 설정 (별점 : 32,별점+상품평 : 20, 별점+상품평+이미지 : 21)
		List<CouponRVO> eventList = new ArrayList<CouponRVO>();

		if(gdasPromotionList != null && gdasPromotionList.size() > 0) {
			GoodsAssessmentRVO goodsAssessmentRVO = promotionMapper.getGoodsAssessment(svo);
			LOG.info("goodsAssessmentRVO : {}", goodsAssessmentRVO);

			if ("Y".equals(goodsAssessmentRVO.getImgAttYn())) {
				// 포토상품평 프로모션 여부 체크 후 등록
				for(CouponRVO rvo : gdasPromotionList) {
					if("21".equals(rvo.getBhvrTpDtlCd())) {
						eventList.add(rvo);
					}
				}

				// 상품평 프로모션 여부 체크 후 등록
				if(eventList.size() == 0) {
					for (CouponRVO rvo : gdasPromotionList) {
						if ("20".equals(rvo.getBhvrTpDtlCd())) {
							eventList.add(rvo);
						}
					}
				}

				// 별점 프로모션 여부 체크 후 등록
				if(eventList.size() == 0) {
					for (CouponRVO rvo : gdasPromotionList) {
						if ("32".equals(rvo.getBhvrTpDtlCd())) {
							eventList.add(rvo);
						}
					}
				}
			} else if (StringUtil.isNotEmpty(goodsAssessmentRVO.getGdasCnn()) && goodsAssessmentRVO.getGdasCnn().length() >= 10) {
				// 상품평 프로모션 여부 체크 후 등록
				if(eventList.size() == 0) {
					for (CouponRVO rvo : gdasPromotionList) {
						if ("20".equals(rvo.getBhvrTpDtlCd())) {
							eventList.add(rvo);
						}
					}
				}

				// 별점 프로모션 여부 체크 후 등록
				if(eventList.size() == 0) {
					for (CouponRVO rvo : gdasPromotionList) {
						if ("32".equals(rvo.getBhvrTpDtlCd())) {
							eventList.add(rvo);
						}
					}
				}
			} else {
				// 별점 프로모션 여부 체크 후 등록
				if(eventList.size() == 0) {
					for (CouponRVO rvo : gdasPromotionList) {
						if ("32".equals(rvo.getBhvrTpDtlCd())) {
							eventList.add(rvo);
						}
					}
				}
			}
		}
		return eventList;
	}

	@Override
	public PromotionOrderRVO getEvtOrderInfo(PromotionOrderSVO svo) throws RestException {
		PromotionOrderRVO rvo = new PromotionOrderRVO();
		EventValidationSVO eventData = new EventValidationSVO();

		// 이벤트 정보 조회
		eventData.setIntgEventId(svo.getIntgEventId());
		CouponRVO eventInfo = promotionMapper.getEventInfo(eventData);

		if(eventInfo.getExempExptYn().equals(YN_Y) && svo.getEmYn().equals(YN_Y)) {	//임직원제외여부 : Y이면 제외
			throw new RestException(HttpStatus.BAD_REQUEST, "임직원 계정입니다.");
        }

		// 고객 이벤트 상품 구매내역 조회
		rvo = promotionMapper.getEvtOrderInfo(svo);

		rvo.setIntgEventBgnDtm(eventInfo.getIntgEventBgnDtm());
		rvo.setIntgEventClDtm(eventInfo.getIntgEventClDtm());

		return rvo;
	}
	
	@Override
	public PromotionEventRVO providePointByIds(ProvidePointSVO svo) throws RestException {
		PromotionEventRVO rvo = new PromotionEventRVO();
		boolean result = false;
		// 오늘날짜의 응모 프로모션 ID를 조회한다.
		String promoId = promotionMapper.selectFindPromotionId(svo.getIntgEventIdList());

		if (StringUtil.isEmpty(promoId)) {
			// 시작날짜 체크 하여 문구 다르게 노출
			Date now = new Date();
			Date startDtm = DateUtil.getDate("20230901000000", "yyyyMMddHHmmss");
			
			rvo.setResult(result);
			if(now.before(startDtm)) {
				rvo.setResultMessage("이벤트 오픈전입니다.");
			} else {
				rvo.setResultMessage("이벤트 참여기간이 아닙니다.");
			}

			return rvo;
		}
		
		// 메시지 노출 구분하기 위해 
		svo.setPromotionType("chuseok");
		svo.setIntgEventId(promoId);
		
		if (providePoint(svo)) {
			rvo.setResult(true);
			rvo.setResultMessage("적립금이 지급되었습니다.");
		} else {
			rvo.setResult(false);
			rvo.setResultMessage("적립금 지급시 오류가 발생했습니다.");
		}
		
		return rvo;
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
	@Override
	public void getCheckGiftPromotion(EmcOrderBasicDetailRVO basicSVO, TempOrderMastSVO tmpSVO, List<EmcOrderBasicDetailRVO> subList) throws OrderErrorCodeException {
		List<String> giftList = new ArrayList<>();
		if (subList != null && subList.size() > 0) {
			// 동일 사은품 프로모션인데 사은품이 여러개 있는경우 subList에는 사은품 상품 갯수별로 들어옴, 들어온 프로모션코드로 list생성   
			giftList = subList.stream().map(gift -> gift.getGfPmtId()).distinct().collect(toList());
		}
		
		PromotionTargetSVO targetSvo = new PromotionTargetSVO();
		targetSvo.setSlMdaTpCd(tmpSVO.getSlMdaTpCd());
		targetSvo.setOrdMdaTpCd(tmpSVO.getOrdMdaTpCd());
		String orgSlMdaTpCd = targetSvo.getSlMdaTpCd();
		
		String slMdaTpCd = getApplySaleMediaType(basicSVO.getPrdId(), targetSvo.getSlMdaTpCd());
		targetSvo.setPrdId(basicSVO.getPrdId());
		targetSvo.setSlMdaTpCd(slMdaTpCd);
		PromotionTargetRVO targetRvo = promotionMapper.getPromotionTarget(targetSvo);
		targetSvo.setCstId(basicSVO.getCstId());
		targetSvo.setServiceChannel(tmpSVO.getServiceChannel());
		targetSvo.setAppKind(tmpSVO.getAppKind());
		targetSvo.setDeviceType(tmpSVO.getDeviceType());
        //판매매체코드 원복
        targetSvo.setSlMdaTpCd(orgSlMdaTpCd);
        
		PromotionSVO promotionSvo = new PromotionSVO(targetSvo, targetRvo);
		promotionSvo.setIntgEventTpCd(INTG_EVENT_TP_CD_10);  // 통합행사구분코드 : 프로모션
		promotionSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);  // 행사혜택제공구분코드 : 일반
		promotionSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_10);  // 오퍼제공방식구분코드 : 시스템자동
		promotionSvo.setBhvrTpCd(BHVR_TP_CD_10);  // 행동구분코드 : 상품구매
		promotionSvo.setEventTrtTpCd(EVENT_TRT_TP_CD_10);  // 행사대상구분코드 : 상품별
		promotionSvo.setAllCardEventTpCd(ALL_CARD_EVENT_TP_CD_90); // 제휴카드행사구분코드 : 미선택
		promotionSvo.setPrdClsfCd(PRD_CLSF_CD_10);
		setMdaCds(promotionSvo);
		
		// 사은품, 추가구성품 프로모션 조회
		List<GiftPromotionRVO> giftPromotionList = Optional.ofNullable(promotionMapper.selectGiftPromotion(promotionSvo)).orElse(new ArrayList<>());
		
		
		// 장바구니 주문여부
		boolean cartYn = false;
		if (!"0".equals(basicSVO.getSeq()) && !"1".equals(basicSVO.getSeq())) {
			cartYn = true;
		}
		
		// 사은품,추가구성품 프로모션이 있거나, 인입된 데이터에서 사은품,추가구성품이 이 존재하는경우 
		LOG.info(">>>상품코드:{}, 프로모션:{}, 인입된 사은품프로모션:{}, 장바구니순번:{},장바구니 여부:{}",basicSVO.getPrdId(), giftPromotionList.size(), giftList.size(), basicSVO.getSeq(), cartYn);
	
		// 조회한 프로모션갯수와 인입된 데이터(사은품,추가구성품) 갯수가 안맞는경우 error
		if ((giftPromotionList.size() > 0) || (giftList != null && giftList.size() > 0)) {
			
			if (giftPromotionList.size() > giftList.size()) {
				// 사은품 프로모션(미진행) 장바구니 담기 / 이후 사은품 프로모션(진행) 상품 포함한 장바구니 주문 시
				if (cartYn) {
					throw new OrderErrorCodeException("1001", "사은품 행사중인 상품("+basicSVO.getPrdNm()+")이 포함되어 있습니다.\n해당 상품 삭제 후 다시 장바구니에  담아 주세요.");
				} else {
					throw new OrderErrorCodeException("1001", "해당 상품은 사은품 행사중입니다.\n확인 후 다시 구매해 주세요.");
				}
			} else if (giftPromotionList.size() < giftList.size()) {
				// 사은품 프로모션(진행) 장바구니 담기 / 이후 사은품 프로모션(종료) 상품 포함한 장바구니 주문 시
				if (cartYn) {
					throw new OrderErrorCodeException("1001", "사은품 행사가 종료된 상품("+basicSVO.getPrdNm()+")이 포함되어 있습니다.\n해당 상품 삭제 후 다시 장바구니에  담아 주세요.");
				} else {
					throw new OrderErrorCodeException("1001", "해당 상품의 사은품 행사가 종료되었습니다.\n확인 후 다시 구매해 주세요.");
				}
			}
			
			int count = 0;
			for(GiftPromotionRVO promotionRvo : giftPromotionList) {
				for (String giftRVO : giftList) {
					LOG.info(">>>상품코드:{}, 조회된 프로모션:{}, 인입된프로모션:{}", basicSVO.getPrdId(), promotionRvo.getIntgEventId(), giftRVO);
					// 인입된 프로모션 코드와 조회한 프로모션코드가 일치하는지 체크 
					if (giftRVO.equals(promotionRvo.getIntgEventId())) {
						count++;
					}
				}
			}
			
			LOG.info(">>>count:{}",count);
			if (giftPromotionList.size() != count) {
				if (cartYn) {
					throw new OrderErrorCodeException("1001", "사은품 행사가 변경된 상품("+basicSVO.getPrdNm()+")이 포함되어 있습니다.\n해당 상품 삭제 후 다시 장바구니에  담아 주세요.");
				} else {
					throw new OrderErrorCodeException("1001", "해당 상품의 사은품 행사가 변경되었습니다.\n확인 후 다시 구매해 주세요. ");
				}
			} 
		}
	}
  	
  	@Override
	public boolean providePgmReward(PromotionPgmSVO svo) throws RestException {
		// 행동구분상세코드로 이벤트를 조회하여 알맞은 리워드 지급
		LOG.info("provideReward svo : {}", svo);

		// TODO PGM관련 프로모션 조회
		List<PromotionPgmRVO> eventList = promotionMapper.selectPgmPromtion(svo);

		if (eventList != null && CollectionUtils.isNotEmpty(eventList)) {
            for(PromotionPgmRVO event : eventList) {
				LOG.info("eventList : {}", event);
				try {
					if(CodeConstants.OFR_CLS_CLSF_CD_50.equals(event.getOfrClsClsfCd())) {
						ProvideCouponSVO coupon = new ProvideCouponSVO();
						coupon.setInstprId(svo.getInstprId());
						coupon.setMdfprId(svo.getMdfprId());
						coupon.setIntgEventId(event.getIntgEventId());
						coupon.setCpnId(event.getCpnId());
						coupon.setIseCstId(svo.getCstId());
						coupon.setCstPstnClsCd(svo.getCstPstnClsCd());
						coupon.setCstGdTpCd(svo.getCstGdTpCd());
						coupon.setEmYn(svo.getEmYn());

						provideCoupon(coupon);
					} else if(CodeConstants.OFR_CLS_CLSF_CD_20.equals(event.getOfrClsClsfCd())) {
						ProvidePointSVO point = new ProvidePointSVO();
						point.setInstprId(svo.getInstprId());
						point.setMdfprId(svo.getMdfprId());
						point.setIntgEventId(event.getIntgEventId());
						point.setIseCstId(svo.getCstId());
						point.setCstPstnClsCd(svo.getCstPstnClsCd());
						point.setCstGdTpCd(svo.getCstGdTpCd());
						point.setEmYn(svo.getEmYn());

						providePoint(point);
					}
				} catch (Exception e) {
					continue;
				}
			}
			return true;
		}
		return false;
	}
}
