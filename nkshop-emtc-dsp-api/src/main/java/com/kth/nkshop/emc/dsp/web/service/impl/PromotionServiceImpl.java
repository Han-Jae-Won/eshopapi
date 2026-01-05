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

package com.kth.nkshop.emc.dsp.web.service.impl;

import java.net.URLDecoder;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.kth.nkshop.emtc.domain.dsp.promotion.CouponDownloadResponseRVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.dsp.web.service.CustomerService;
import com.kth.nkshop.emc.dsp.web.service.PromotionService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.dsp.event.AttendenceEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.AttnEventSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CalendarEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardInterestFreeRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardInterestFreeSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponRVO;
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

import javax.validation.Valid;

/**
 * 프로모션 서비스 구체화 클래스
 *
 * @author removealot
 * @since 2019. 4. 8.
 *
 *        <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 4. 8.   removealot  최초 생성
 *        </pre>
 */
@Service("DspPromotionServiceImpl")
public class PromotionServiceImpl implements PromotionService {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(PromotionServiceImpl.class);

	@Autowired
	private MessageSource messageSource;

	@Autowired
	private RestUtil restUtil;
	
	@Autowired
	private Aes256Cipher aes256Cipher;

	/** 전시 API URL */
	@Value("${api.dsp.url}")
	private String dspApiUrl;
	/** 전시 API URL */
	@Value("${api.custord.url}")
	private String custordApiUrl;
	
	/** 신규 회원 적립금 응모 이벤트 ID */
	@Value("${code.newCustEntryEvent.id}")
	private String newCustEntryEventId;
	/** 신규 회원 쿠폰 이벤트 ID */
	@Value("${code.newCustCouponEvent.id}")
	private String newCustCouponEventId;
	
	 /** 기부 프로모션 통합 행사 ID */
    @Value("${code.giveEvt.id}")
    private String giveEvtId;
    
	@Autowired
	CustomerService customerService;

	private static final ObjectMapper objectMapper = new ObjectMapper();
	
	/**
	 * {@inheritDoc}
	 *
	 * @author removealot
	 * @since 2019. 4. 8.
	 * @param crcCtlId
	 * @return
	 */
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<List<CardInterestFreeRVO>> getCardInterestFreeList(String crcCtlId) {
		RestResponse<List<CardInterestFreeRVO>> restResp = null;
		try {
			CardInterestFreeSVO svo = new CardInterestFreeSVO();
			svo.setCrcCtlId(crcCtlId);
			restResp = (RestResponse<List<CardInterestFreeRVO>>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/promotion/getCardInterestFreeList", svo, RestResponse.class, restUtil.getHeader())
					.getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		return restResp;
	}

	/**
	 * {@inheritDoc}
	 *
	 * @author removealot
	 * @since 2019. 4. 10.
	 * @param svo
	 * @return
	 */
	@Override
	public RestResponse<?> provideCoupon(ProvideCouponSVO svo) {
		
		RestResponse<?> restResp = null;
		
		CustomerFindCstIdSVO customerFindCstIdSVO = new CustomerFindCstIdSVO();
		customerFindCstIdSVO.setCstId(svo.getIseCstId());
		customerFindCstIdSVO.setLoginNoYn(SessionUtil.getLoginNoYn());

		CustomerRVO cstInfo = objectMapper.convertValue(customerService.getCustomer(customerFindCstIdSVO).getData(), CustomerRVO.class);
		
		CommonUtil.setSystemId(svo);
		
		svo.setCstPstnClsCd(cstInfo.getCustPositionClsCd());
		
		try {
			restResp = (RestResponse<?>) restUtil
					.sendPOSTRestFul(custordApiUrl + "/promotion/provideCoupon", svo, RestResponse.class, restUtil.getHeader())
					.getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		return restResp;
	}
	
	/**
	 * {@inheritDoc}
	 *
	 * @author leewo
	 * @since 2020. 11. 17.
	 * @param svo
	 * @return
	 */
	@Override
	public RestResponse<?> providePoint(ProvidePointSVO svo) {
		
		RestResponse<?> restResp = null;
		
		CustomerFindCstIdSVO customerFindCstIdSVO = new CustomerFindCstIdSVO();
		customerFindCstIdSVO.setCstId(svo.getIseCstId());
		customerFindCstIdSVO.setLoginNoYn(SessionUtil.getLoginNoYn());

		CustomerRVO cstInfo = objectMapper.convertValue(customerService.getCustomer(customerFindCstIdSVO).getData(), CustomerRVO.class);
		
		CommonUtil.setSystemId(svo);
		
		svo.setCstPstnClsCd(cstInfo.getCustPositionClsCd());
		
		try {
			restResp = (RestResponse<?>) restUtil
					.sendPOSTRestFul(custordApiUrl + "/promotion/providePoint", svo, RestResponse.class, restUtil.getHeader())
					.getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		return restResp;
	}
	
	@Override
	public RestResponse<?> provideNstPoint(ProvideNstPointSVO svo) {
		
		RestResponse<?> restResp = null;
		
		try {
			
			/* 암호화된 고객ID 복호화 */
			String decCstId = aes256Cipher.decrypt(URLDecoder.decode(svo.getCstId(), "UTF-8"));
			
			if(StringUtil.isEmpty(decCstId))
				throw new Exception("decrypt custId is null");
			
			svo.setCstId(decCstId);
			LOG.info("decrypt cstId: {}", svo.getCstId());
			
		} catch (Exception e) {
			LOG.error("error decrypt cstId: {}", e.getMessage());
			restResp = new RestResponse<>();
			restResp.setResultCode("201");
			restResp.setResultMessage("고객 ID를 확인해주세요.");
			return restResp;
		}
		
		CustomerFindCstIdSVO customerFindCstIdSVO = new CustomerFindCstIdSVO();
		customerFindCstIdSVO.setCstId(svo.getCstId());
		customerFindCstIdSVO.setLoginNoYn(SessionUtil.getLoginNoYn());
		
		CustomerRVO cstInfo = objectMapper.convertValue(customerService.getCustomer(customerFindCstIdSVO).getData(), CustomerRVO.class);
		
		svo.setCstPstnClsCd(cstInfo.getCustPositionClsCd());
		svo.setEmYn(SessionUtil.getEmYn());
		svo.setCstGdTpCd(SessionUtil.getCstGdTpCd());
		
		CommonUtil.setSystemId(svo);
		
		try {
			restResp = (RestResponse<?>) restUtil
					.sendPOSTRestFul(custordApiUrl + "/promotion/provideNstPoint", svo, RestResponse.class, restUtil.getHeader())
					.getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		return restResp;
	}

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.PromotionService#getGradeBenefit(com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<GradeBenefitRVO>> getGradeBenefit(GradeBenefitSVO gradeBenefitSvo) {
        RestResponse<List<GradeBenefitRVO>> restResp = null;
        try {
            restResp = (RestResponse<List<GradeBenefitRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/promotion/getGradeBenefit", gradeBenefitSvo, RestResponse.class, restUtil.getHeader())
                    .getBody();
        } catch (Exception e) {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
        return restResp;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.PromotionService#getCustomerGradeBenefit(com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<GradeBenefitRVO> getCustomerGradeBenefit(GradeBenefitSVO gradeBenefitSvo) {
        RestResponse<GradeBenefitRVO> restResp = null;
        try {
            restResp = (RestResponse<GradeBenefitRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/promotion/getCustomerGradeBenefit", gradeBenefitSvo, RestResponse.class, restUtil.getHeader())
                    .getBody();
        } catch (Exception e) {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<EntryCustomerSaveRVO> validateEntryPromotion(EventValidationSVO svo) throws RestException {
    	RestResponse<EntryCustomerSaveRVO> restResp = null;
		try {
			// KSHOPSR-463 신규 회원 프로모션 이벤트 여부 확인
			String[] entryEventIds = newCustEntryEventId.split(",");
			List<String> entryEventList = new ArrayList<String>(Arrays.asList(entryEventIds));
			
			if(entryEventList.indexOf(svo.getIntgEventId()) > -1) {
	    		if("Y".equals(svo.getEmYn())) {
	    			EntryCustomerSaveRVO rvo = new EntryCustomerSaveRVO();
					rvo.setNotEmPrtcTrt(true);
					return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
	    		}
	    		
	    		RestResponse<String> res = (RestResponse<String>) restUtil
						.sendPOSTRestFul(custordApiUrl + "/customer/checkNewCustomer", svo, RestResponse.class, restUtil.getHeader()).getBody();
				if(!"200".equals(res.getResultCode())) {
					EntryCustomerSaveRVO rvo = new EntryCustomerSaveRVO();
					rvo.setNotNewCustPrtcTrt(true);
					return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
				}
			}
			restResp = (RestResponse<EntryCustomerSaveRVO>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/promotion/validateEntryPromotion", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			throw new RestException(e.getMessage());
		}
		return restResp;
    }
    
    @SuppressWarnings("unchecked")
    @Override
	public RestResponse<EntryCustomerSaveRVO> entryPromotion(EntryCustomerSaveSVO svo) throws RestException {
		RestResponse<EntryCustomerSaveRVO> restResp = null;
		try {
			restResp = (RestResponse<EntryCustomerSaveRVO>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/promotion/entryPromotion", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			throw new RestException(e.getMessage());
		}
		return restResp;
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<AttendenceEventRVO> getAttendenceDateList(AttnEventSVO svo) throws RestException {
		RestResponse<AttendenceEventRVO> response = null;
        try {
			response = (RestResponse<AttendenceEventRVO>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/promotion/getAttendenceDateList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(Exception e) {
        	throw new RestException(e.getMessage());
        }
        return response;
	}

	@Override
	public RestResponse<?> hasCoupon(ProvideCouponSVO svo) {
		// TODO Auto-generated method stub
		RestResponse<?> restResp = null;
		
		try {
			restResp = (RestResponse<?>) restUtil
					.sendPOSTRestFul(custordApiUrl + "/promotion/hasCoupon", svo, RestResponse.class, restUtil.getHeader())
					.getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		return restResp;
	}

	@SuppressWarnings("unchecked")
    @Override
    public RestResponse<EntryCustomerSaveRVO> ottEntryPromotion(EventValidationSVO svo, EntryCustomerSaveSVO saveSvo) throws RestException {
    	RestResponse<EntryCustomerSaveRVO> restResp = null;
		try {
			if("Y".equals(svo.getEmYn())) {
    			EntryCustomerSaveRVO rvo = new EntryCustomerSaveRVO();
				rvo.setNotEmPrtcTrt(true);
				return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    		}
    		
    		RestResponse<String> res = (RestResponse<String>) restUtil
					.sendPOSTRestFul(custordApiUrl + "/customer/ottVodPlayYn", svo, RestResponse.class, restUtil.getHeader()).getBody();
			if(!"200".equals(res.getResultCode())) {
				EntryCustomerSaveRVO rvo = new EntryCustomerSaveRVO();
				rvo.setNotComplete(true);
				return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
			}
			
			RestResponse<EntryCustomerSaveRVO> restRes = (RestResponse<EntryCustomerSaveRVO>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/promotion/validateEntryPromotion", svo, RestResponse.class, restUtil.getHeader()).getBody();
			
			if("200".equals(restRes.getResultCode())) {
				EntryCustomerSaveRVO valRvo = objectMapper.convertValue(restRes.getData(), EntryCustomerSaveRVO.class);
				LOG.info("restRes valRvo :"+valRvo.toString());
				
				if(valRvo != null && valRvo.getAbleToEntry() != null && valRvo.getAbleToEntry()) {
					restResp = (RestResponse<EntryCustomerSaveRVO>) restUtil
							.sendPOSTRestFul(dspApiUrl + "/promotion/entryPromotion", saveSvo, RestResponse.class, restUtil.getHeader()).getBody();
				} else {
					return new RestResponse<>(restRes.getData(), HttpStatus.OK, messageSource);
				}
			}
		} catch (Exception e) {
			throw new RestException(e.getMessage());
		}
		return restResp;
    }
    
    @Override
	public RestResponse<?> provideReward(EventValidationSVO svo) {
		RestResponse<?> restResp = null;
		CustomerFindCstIdSVO customerFindCstIdSVO = new CustomerFindCstIdSVO();
		customerFindCstIdSVO.setCstId(svo.getCstId());
		customerFindCstIdSVO.setLoginNoYn(SessionUtil.getLoginNoYn());

		// KSHOPSR-4875 고객정보 없는 경우 방어 처리
		if(StringUtil.isEmpty(customerFindCstIdSVO.getCstId())) {
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}

		CustomerRVO cstInfo = objectMapper.convertValue(customerService.getCustomer(customerFindCstIdSVO).getData(), CustomerRVO.class);
		
		CommonUtil.setSystemId(svo);
		svo.setCstPstnClsCd(cstInfo.getCustPositionClsCd());
		
		try {
			restResp = (RestResponse<?>) restUtil
					.sendPOSTRestFul(custordApiUrl + "/promotion/provideReward", svo, RestResponse.class, restUtil.getHeader())
					.getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		
		return restResp;
	}
    
    @SuppressWarnings("unchecked")
    @Override
	public RestResponse<?> entryAttendance(AttnEventSVO svo) throws RestException {
		RestResponse<?> restResp = null;
		
		CustomerFindCstIdSVO customerFindCstIdSVO = new CustomerFindCstIdSVO();
		customerFindCstIdSVO.setCstId(svo.getIseCstId());
		customerFindCstIdSVO.setLoginNoYn(SessionUtil.getLoginNoYn());

		CustomerRVO cstInfo = objectMapper.convertValue(customerService.getCustomer(customerFindCstIdSVO).getData(), CustomerRVO.class);
		
		CommonUtil.setSystemId(svo);
		
		svo.setCstPstnClsCd(cstInfo.getCustPositionClsCd());
		
		try {
			restResp = (RestResponse<EntryCustomerSaveRVO>) restUtil
					.sendPOSTRestFul(custordApiUrl + "/promotion/entryAttendance", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			throw new RestException(e.getMessage());
		}
		return restResp;
    }
    
    @Override
	public boolean gradeCouponIssue(ProvideGradeBenefitSVO svo) throws RestException {
    	List<CouponRVO> couponList = this.getGradeCouponEventInfo(svo);
    	
    	if(couponList != null && couponList.size() > 0) {
    		int iseCnt = 0;
			for(CouponRVO coupon : couponList) {
				if("Y".equals(coupon.getIseYn())) {
					iseCnt++;
				}
			}
			
			// 이미 모두 쿠폰 다운로드 받은 경우
			if(couponList.size() == iseCnt) {
				return false;
			} else {
				return true;
			}
    	}
		return false;
	}
    
    private List<CouponRVO> getGradeCouponEventInfo(ProvideGradeBenefitSVO svo){
		String[] custGradeEvents = {};
		List<ProvideCouponSVO> svos = new ArrayList<ProvideCouponSVO>();
		if(StringUtil.isNotEmpty(svo.getIntgEventIds())) {
			custGradeEvents = svo.getIntgEventIds().split(",");
		}
		
		// 고객 지휘 확인 (EMC/TV/ARS)
		CustomerFindCstIdSVO customerFindCstIdSVO = new CustomerFindCstIdSVO();
		customerFindCstIdSVO.setCstId(svo.getIseCstId());
		customerFindCstIdSVO.setLoginNoYn(SessionUtil.getLoginNoYn());
		
		CustomerRVO cstInfo = Optional.ofNullable(objectMapper.convertValue(customerService.getCustomer(customerFindCstIdSVO).getData(), CustomerRVO.class)).orElse(new CustomerRVO());
		svo.setCstPstnClsCd(cstInfo.getCustPositionClsCd());
        
		if(StringUtil.isNotEmpty(svo.getIntgEventThmId())) {
			ProvideCouponSVO pcs = new ProvideCouponSVO();
			pcs.setIntgEventId(" ");
			pcs.setCpnId(" "); // 필수 값이 여서 공백 처리
			pcs.setIseCstId(svo.getIseCstId());
			pcs.setEmYn(svo.getEmYn());
			pcs.setCstGdTpCd(svo.getCstGdTpCd());
			pcs.setCstPstnClsCd(svo.getCstPstnClsCd());
			pcs.setBzetLvYn(cstInfo.getBzetLvYn());  // 제휴 고객 유효 값
			if (cstInfo.getCstGdApDate() != null ) {
			    pcs.setCstGdApDate(cstInfo.getCstGdApDate()); // 제휴 고객 등록일
            }
			pcs.setIntgEventThmId(svo.getIntgEventThmId());

			svos.add(pcs);
		} else {
			for(String event:custGradeEvents) {
				ProvideCouponSVO pcs = new ProvideCouponSVO();
				pcs.setIntgEventId(event);
				pcs.setCpnId(" "); // 필수 값이 여서 공백 처리
				pcs.setIseCstId(svo.getIseCstId());
				pcs.setEmYn(svo.getEmYn());
				pcs.setCstGdTpCd(svo.getCstGdTpCd());
				pcs.setCstPstnClsCd(svo.getCstPstnClsCd());
				pcs.setBzetLvYn(cstInfo.getBzetLvYn());  // 제휴 고객 유효 값
				if (cstInfo.getCstGdApDate() != null ) {
				    pcs.setCstGdApDate(cstInfo.getCstGdApDate()); // 제휴 고객 등록일
	            }
	
				svos.add(pcs);
			}
		}
		
		// 발급 가능한 쿠폰 확인
		List<CouponRVO> couponList = new ArrayList<CouponRVO>();
		try {
			@SuppressWarnings("unchecked")
			RestResponse<List<CouponRVO>> restResponse = (RestResponse<List<CouponRVO>>) restUtil.sendPOSTRestFul(custordApiUrl + "/promotion/getGradeCouponEventInfo", svos, RestResponse.class, restUtil.getHeader()).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				couponList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CouponRVO>>() {});
			}
		} catch (Exception e) {
			return null;
		}
    	return couponList;
    }

	@Override
	public RestResponse<?> provideGradeCoupon(ProvideGradeBenefitSVO svo, String device) throws RestException {
		RestResponse<?> restResp = new RestResponse<>();
        
		List<CouponRVO> couponList = this.getGradeCouponEventInfo(svo);
		
		if(couponList != null && couponList.size() > 0) {
			int provideCnt = 0;
			int iseCnt = 0;
			for(CouponRVO coupon : couponList) {
				if("N".equals(coupon.getIseYn())) {
					ProvideCouponSVO pcsvo = new ProvideCouponSVO();
					pcsvo.setIntgEventId(coupon.getIntgEventId());
					pcsvo.setCpnId(coupon.getCpnId());
					pcsvo.setCstGdTpCd(svo.getCstGdTpCd());
					pcsvo.setIseCstId(svo.getIseCstId());
					pcsvo.setEmYn(svo.getEmYn());
					pcsvo.setCstPstnClsCd(svo.getCstPstnClsCd());
					CommonUtil.setSystemId(pcsvo);
					
					// 쿠폰 발급
					try {
						@SuppressWarnings("unchecked")
						RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(custordApiUrl + "/promotion/provideCoupon", pcsvo, RestResponse.class, restUtil.getHeader())).getBody();
						if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
							provideCnt++;
						}
					} catch (Exception e) {
						LOG.debug(e.toString());
					}
				} else {
					iseCnt++;
				}
			}
			
			// 이미 모두 쿠폰 다운로드 받은 경우
			if(couponList.size() == iseCnt) {
				restResp.setResultCode(HttpStatus.OK.toString());
				restResp.setResultMessage("쿠폰을 이미 다운받으셨습니다.");
			}
			// 모두 발급 받은 경우
			else if(couponList.size() == (provideCnt+iseCnt)) {
				restResp.setResultCode(HttpStatus.OK.toString());
				restResp.setResultMessage("쿠폰이 다운로드 되었습니다.\n마이쇼핑 > 쿠폰에서\n확인가능합니다.");
			}
			// 발급 받을 쿠폰이 있는 경우
			else {
				restResp.setResultCode(HttpStatus.NOT_FOUND.toString());
				restResp.setResultMessage("쿠폰 발급에 실패하였습니다. 잠시 후 다시 시도해 주세요.");
			}
		} else {
			restResp.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResp.setResultMessage("쿠폰 정보가 존재하지 않습니다.");
		}
        return restResp;
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<List<CalendarEventRVO>> getAttendenceEventList() throws RestException {
		RestResponse<List<CalendarEventRVO>> response = null;
        try {
			response = (RestResponse<List<CalendarEventRVO>>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/promotion/getAttendenceEventList", null, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(Exception e) {
        	throw new RestException(e.getMessage());
        }
        return response;
	}
	   
    /**
     * Random coupon 지급 프로모션 
     * @author Andrew Kim
     * @since 2022. 05. 10
     */
    @Override
    public RestResponse<ProvideRandomCpnRVO> provideRandomCoupon(ProvideRandomCpnSVO svo) throws RestException {
        RestResponse<ProvideRandomCpnRVO> restResp = new RestResponse<ProvideRandomCpnRVO>();
        
        LocalTime now = LocalTime.now();
        int curHour = now.getHour();
        
        //if(curHour < 0) {
            // 프로모션 참여는 10시부터 가능하므로 시간 확인 처리 추가 
        //    restResp.setResultCode("202");
        //    restResp.setResultMessage("10시부터 참여 가능합니다.");
        //} else {
            if(null != svo) {
                if(null != svo.getCstId() && !"".equals(svo.getCstId()) && 0 < svo.getCstId().length()) {
                    
                    CommonUtil.setSystemId(svo);
                    
                    // 고객 아이디, 프로모션 아이디값이 있을 경우 쿠폰 지급 처리 진행 
                    ProvideRandomCpnRVO rvo = new ProvideRandomCpnRVO();
                    try {
                        restResp = (RestResponse<ProvideRandomCpnRVO>) restUtil
                                .sendPOSTRestFul(dspApiUrl + "/promotion/provideRandomCoupon", svo, RestResponse.class, restUtil.getHeader()).getBody();
                        
                        if (HttpStatus.OK.toString().equals(restResp.getResultCode())) {
                            rvo = objectMapper.convertValue(restResp.getData(), new TypeReference<ProvideRandomCpnRVO>() {});
                            LOG.info("randomcpnrvo : " + rvo.getPromoTargetRsn());
                            if(null != rvo) {
                                if(rvo.getPromoTargetYn()) {
                                    restResp.setResultCode("200");
                                    restResp.setResultMessage(String.valueOf(rvo.getRandomRate()));
                                } else {
                                    if(null != rvo.getResultGu() && !"".equals(rvo.getResultGu()) && 0 < rvo.getResultGu().length()) {
                                        if(!"999".equals(rvo.getResultGu()) && !"998".equals(rvo.getResultGu())) {
                                            restResp.setResultCode("202");
                                            restResp.setResultMessage(rvo.getPromoTargetRsn());
                                        } else {
                                            if(!"998".equals(rvo.getResultGu())) {
                                                restResp.setResultCode("999");
                                                restResp.setResultMessage(rvo.getPromoTargetRsn());
                                            } else {
                                                restResp.setResultCode("998");
                                                restResp.setResultMessage(rvo.getPromoTargetRsn());
                                            }
                                        }
                                    } else {
                                        restResp.setResultCode("202");
                                        restResp.setResultMessage(rvo.getPromoTargetRsn());
                                    }
                                }
                            } else {
                                LOG.error("randomcpnError : 쿠폰 조회 결과가 없습니다.");
                                restResp.setResultCode("202");
                                restResp.setResultMessage("쿠폰 조회 결과가 없습니다.");
                            }
                        }
                    } catch(Exception e) {
                        LOG.error("randomcpnError : " + e.getMessage());
                        throw new RestException(e.getMessage());
                    }
                } else {
                    restResp.setResultCode("201");
                    restResp.setResultMessage("로그인 후 이용해 주세요.");
                }
            } else {
                restResp.setResultCode(HttpStatus.NOT_FOUND.toString());
                restResp.setResultMessage("프로모션 참여에 필요한 정보가 없습니다.");
            }
        //}

        return restResp;
    }
    
    @Override
    public RestResponse<ProvideRandomCpnRVO> chkDownloadCpn(ProvideRandomCpnSVO svo) throws RestException {
        RestResponse<ProvideRandomCpnRVO> restResp = new RestResponse<ProvideRandomCpnRVO>();
        
        //if(null != svo.getCstId() && !"".equals(svo.getCstId()) && 0 < svo.getCstId().length()) {
            CommonUtil.setSystemId(svo);
            
            ProvideRandomCpnRVO rvo = new ProvideRandomCpnRVO();
            
            try {
                restResp = (RestResponse<ProvideRandomCpnRVO>) restUtil
                        .sendPOSTRestFul(dspApiUrl + "/promotion/chkDownloadCpn", svo, RestResponse.class, restUtil.getHeader()).getBody();
                
                if (HttpStatus.OK.toString().equals(restResp.getResultCode())) {
                    rvo = objectMapper.convertValue(restResp.getData(), new TypeReference<ProvideRandomCpnRVO>() {});
                    LOG.info("randomcpnrvo : " + rvo.getPromoTargetRsn());
                    
                    if(rvo.getPromoTargetYn()) {
                        // 쿠폰을 가지고 있으면 프로모션 추첨 대상이므로 
                        restResp.setResultCode("203");
                        restResp.setResultMessage("랜덤 프로모션 추첨 대상입니다.");
                    } else {
                        if(null != rvo.getResultGu() && !"".equals(rvo.getResultGu()) && 0 < rvo.getResultGu().length()) {
                            if(!"999".equals(rvo.getResultGu()) && !"998".equals(rvo.getResultGu()) && !"997".equals(rvo.getResultGu())) {
                                restResp.setResultCode("202");
                                restResp.setResultMessage(String.valueOf(rvo.getPromoTargetRsn()));
                            } else {
                                if("998".equals(rvo.getResultGu())) {
                                    restResp.setResultCode("998");
                                    restResp.setResultMessage(rvo.getPromoTargetRsn());
                                } else if("997".equals(rvo.getResultGu())) {
                                    restResp.setResultCode("997");
                                    restResp.setResultMessage(rvo.getPromoTargetRsn());
                                } else {
                                    restResp.setResultCode("200");
                                    restResp.setResultMessage(String.valueOf(rvo.getRandomRate()));
                                }
                            }
                        } else {
                            restResp.setResultCode("202");
                            restResp.setResultMessage("오류가 발생되었습니다.");
                        }
                        
                    }
                }
            } catch(Exception e) {
                LOG.error("randomcpnError : " + e.getMessage());
                throw new RestException(e.getMessage());
            }
        //}
        
        return restResp;
    }
	
	// 기부 현황 조회
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<PromotionCntbtnRVO> getCntbtnAmtSum(PromotionCntbtnSVO svo){
        
        RestResponse<PromotionCntbtnRVO> restResp = null;
        try {
            restResp = (RestResponse<PromotionCntbtnRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/promotion/getCntbtnAmtSum", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
        return restResp;
    }
    
    // 나의 기부 내역 조회
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<PromotionCntbtnRVO> myGiveHistory(PromotionCntbtnSVO svo) throws RestException {
        RestResponse<PromotionCntbtnRVO> restResp = null;
        try {
            restResp = (RestResponse<PromotionCntbtnRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/promotion/myGiveHistory", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }
    
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<EntryCustomerSaveRVO> entryCntbtnPromotion(EntryCustomerSaveSVO svo) throws RestException {
        RestResponse<EntryCustomerSaveRVO> restResp = null;
        try {
            // 기부 프로모션 통합 이벤트 아이디
            svo.setIntgEventId(giveEvtId);
            
            restResp = (RestResponse<EntryCustomerSaveRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/promotion/entryCntbtnPromotion", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }
    
    // 달성율 조회
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<PromotionCntbtnRVO> getGvAchvmntRt(PromotionCntbtnSVO svo) throws RestException {
        
        RestResponse<PromotionCntbtnRVO> restResp = null;
        PromotionCntbtnRVO cntbtnAmtSum = new PromotionCntbtnRVO();
        try {
            restResp = (RestResponse<PromotionCntbtnRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/promotion/getCntbtnAmtSum", svo, RestResponse.class, restUtil.getHeader()).getBody();
            cntbtnAmtSum = objectMapper.convertValue(restResp.getData(), PromotionCntbtnRVO.class);
            
            // 달성율 계산
            String result2 = String.format("%.1f", cntbtnAmtSum.getCntbtnAmtSum() * 1.0 / 20000000.0 * 100.0);
            cntbtnAmtSum.setCntbtnAchvmntRt(Double.parseDouble(result2));
            LOG.info("ntbtnAchvmntRt: " + cntbtnAmtSum.getCntbtnAchvmntRt());   
            restResp.setData(cntbtnAmtSum);
        } catch (Exception e) {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
      
        return restResp;
    }
    
    
    @Override
    public PromotionAlphaPayEventRVO alphaPayEntryPromition(EntryPromotionCustomerSVO svo) throws RestException {
    	RestResponse<PromotionAlphaPayEventRVO> rvo = null;
    	PromotionAlphaPayEventRVO ervo = new PromotionAlphaPayEventRVO();
    	try {
    		rvo = (RestResponse<PromotionAlphaPayEventRVO>) restUtil.sendPOSTRestFul(custordApiUrl + "/promotion/alphaPay/entryPromotion", svo, RestResponse.class, restUtil.getHeader()).getBody();
    		
    		if (HttpStatus.OK.toString().equals(rvo.getResultCode())) {
    			ervo = objectMapper.convertValue(rvo.getData(), PromotionAlphaPayEventRVO.class);
    		}
    	} catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e){
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    	
    	return ervo;
    }
    
    
    @Override
    public RestResponse<List<EntryCustomerResultRVO>> getEntryPromotionWinner(EntryPromotionCustomerSVO svo) throws RestException {
    	RestResponse<List<EntryCustomerResultRVO>> rvo = null;
    	try {
    		rvo = (RestResponse<List<EntryCustomerResultRVO>>) restUtil.sendPOSTRestFul(custordApiUrl + "/promotion/alphaPay/getEntryPromotionWinner", svo, RestResponse.class, restUtil.getHeader()).getBody();
    		
    	} catch (ResourceAccessException e){
    		if(e.getCause() instanceof RestException){
    			throw (RestException)e.getCause();
    		}else{
    			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
    		}
    	} catch (Exception e){
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
    	}
    	
    	return rvo;
    }
    
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<PromotionWinnerChkRVO> winnerCheckPromotion(PromotionWinnerChkSVO svo) throws RestException {
    	RestResponse<PromotionWinnerChkRVO> restResp = null;
		try {
			restResp = (RestResponse<PromotionWinnerChkRVO>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/promotion/winnerCheckPromotion", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			throw new RestException(e.getMessage());
		}
		return restResp;
    }
    
    /** 
     * 고객 이벤트 상품 구매내역 조회
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.CustomerService#getEvtOrdSearch(com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<PromotionOrderRVO> getEvtOrderInfo(PromotionOrderSVO promotionSvo) throws RestException {
        RestResponse<PromotionOrderRVO> response = null;
        
        try {
            response = (RestResponse<PromotionOrderRVO>) restUtil.sendPOSTRestFul(custordApiUrl + "/promotion/getEvtOrderInfo", promotionSvo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            LOG.warn(e.getMessage(), e);
        }
        return response;
    }
    
    @Override
    public PromotionEventRVO providePointByIds(ProvidePointSVO svo) throws RestException {
    	RestResponse<PromotionEventRVO> rvo = null;
    	PromotionEventRVO peRVO = new PromotionEventRVO();
    	
		CustomerFindCstIdSVO customerFindCstIdSVO = new CustomerFindCstIdSVO();
		customerFindCstIdSVO.setCstId(svo.getIseCstId());
		customerFindCstIdSVO.setLoginNoYn(SessionUtil.getLoginNoYn());
		CustomerRVO cstInfo = objectMapper.convertValue(customerService.getCustomer(customerFindCstIdSVO).getData(), CustomerRVO.class);
		CommonUtil.setSystemId(svo);
		svo.setCstPstnClsCd(cstInfo.getCustPositionClsCd());
		
		try {
    		rvo = (RestResponse<PromotionEventRVO>) restUtil.sendPOSTRestFul(custordApiUrl + "/promotion/providePointByIds", svo, RestResponse.class, restUtil.getHeader()).getBody();
    		if (HttpStatus.OK.toString().equals(rvo.getResultCode())) {
    			peRVO = objectMapper.convertValue(rvo.getData(), PromotionEventRVO.class);
    		}
    	} catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e){
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    	
    	return peRVO;
    }

	@Override
	public RestResponse<CouponDownloadResponseRVO> provideCouponListV2(@Valid List<ProvideCouponSVO> svo) throws RestException {

	    CommonUtil.setSystemId(svo);

	    if (svo != null && !svo.isEmpty()) {
	        for (ProvideCouponSVO pcSVO : svo) {
	            CommonUtil.setSystemId(pcSVO);
	        }
	    }

	    try {
            return restUtil.sendPOSTRestFul(custordApiUrl + "/promotion/provideCouponListV2", svo, new ParameterizedTypeReference<RestResponse<CouponDownloadResponseRVO>>() {}, restUtil.getHeader());
	    } catch (Exception e) {
	        throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	    }
	}
}
