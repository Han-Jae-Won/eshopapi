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

package com.kth.nkshop.emc.dsp.web.controller.api;

import static com.kth.nkshop.emc.common.util.CodeConstants.*;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponDownloadResponseRVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestHeader;

import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.dsp.web.service.PromotionService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.event.AttendenceEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.AttnEventSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CalendarEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardInterestFreeRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerResultRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryPromotionCustomerSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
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

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import com.kth.nkshop.emc.common.util.DateUtil;

/**
 * web 프로젝트용 API 컨트롤러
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
@RestController("DspPromotionAPIController")
@RequestMapping(value = "/web/api")
@Api(value = "/web/api", description = "프로모션API")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class PromotionAPIController extends DefaultAPIController {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(PromotionAPIController.class);

	@SuppressWarnings("unused")
	@Autowired
	private MessageSource messageSource;

	@Autowired
	PromotionService promotionService;

	/**
	 * 카드 무이자 할부 조회
	 * 
	 * @param crcCtlId
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 8.
	 */
	@ApiOperation(value = "카드무이자할부 조회", notes = "카드사의 무이자할부 정보를 조회한다.")
	@RequestMapping(value = "/promotion/getCardInterestFreeList", method = RequestMethod.GET)
	@ApiResponses({ @ApiResponse(code = 200, message = "카드무이자할부 조회") })
	public RestResponse<List<CardInterestFreeRVO>> getCardInterestFreeList(String crcCtlId) throws RestException {
		RestResponse<List<CardInterestFreeRVO>> rvoList = promotionService.getCardInterestFreeList(crcCtlId);
		return rvoList;
	}

	/**
	 * 쿠폰 발급<br>
	 * FIXME 이 메서드는 전시가 아니라 회원/주문에 있어야 하지 않나 싶은데, 일단 교차 도메인 오류를 피하기 위해 여기에 둠. 
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 10.
	 */
	@ApiOperation(value = "쿠폰발급", notes = "쿠폰을 발급한다.", response = Boolean.class)
//	@RequestMapping(value = "/promotion/auth/provideCoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@RequestMapping(value = "/promotion/provideCoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	public RestResponse<?> provideCoupon(@RequestBody ProvideCouponSVO svo) throws RestException {
	    RestResponse<?> restResp = new RestResponse<>();
        
	    String cstId = SessionUtil.getCstId();
        if (StringUtils.isBlank(cstId)) {
            restResp.setResultCode("201");
            restResp.setResultMessage("고객 ID가 존재하지 않습니다.");
            return restResp;
        }

		String ummryn = SessionUtil.getUmmryn();	//회원 통합 여부
		String cstGdTpCd = StringUtils.equals("Y", ummryn) ? SessionUtil.getCstGdTpCd() : "999";

        svo.setIseCstId(cstId);
        svo.setEmYn(SessionUtil.getEmYn());
        svo.setCstGdTpCd(cstGdTpCd);
        svo.setBzetLvYn(SessionUtil.getBzetLvYn()); // 제휴 고객 유효 값
        
        String cstGdApDate = SessionUtil.getCstGdApDate();
        if (StringUtils.isNotEmpty(cstGdApDate)) {
            svo.setCstGdApDate(DateUtil.getDate(cstGdApDate, "yyyyMMddHHmmss")); // 제휴 고객 등록일
        }

		restResp = promotionService.provideCoupon(svo);
		return restResp;
	}
	
	/**
	 * 적립금 지급<br>
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author leewo
	 * @since 2020. 11. 17.
	 */
	@ApiOperation(value = "적립금지급", notes = "적립금을 지급한다.", response = Boolean.class)
	@RequestMapping(value = "/promotion/providePoint", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	public RestResponse<?> providePoint(@RequestBody ProvidePointSVO svo, HttpServletRequest request, BindingResult bindingResult) throws RestException {
	    LOG.info("providePoint svo : {}", svo);
	    RestResponse<?> restResp = new RestResponse<>();
        
	    String cstId = SessionUtil.getCstId();
        if (StringUtils.isBlank(cstId)) {
            restResp.setResultCode("201");
            restResp.setResultMessage("고객 ID가 존재하지 않습니다.");
            return restResp;
        }
        
        svo.setIseCstId(cstId);
        svo.setEmYn(SessionUtil.getEmYn());
        svo.setCstGdTpCd(SessionUtil.getCstGdTpCd());
//		restResp = promotionService.providePoint(svo);

		PromotionEventRVO promotionEventRVO = this.providePointByIds(svo, request, bindingResult);
		restResp.setResultMessage(promotionEventRVO.getResultMessage());
		restResp.setResultCode(promotionEventRVO.getResultCode());

		return restResp;
	}
	
	/**
	 * 엔스테이션 적립금 지급<br>
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author boseong.hwang
	 * @since 2021. 12. 14.
	 */
	@ApiOperation(value = "엔스테이션 적립금지급", notes = "엔스테이션 적립금을 지급한다.", response = Boolean.class)
	@RequestMapping(value = "/nst/providePoint", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	public RestResponse<?> provideNstPoint(@RequestBody ProvideNstPointSVO svo) throws RestException {
		LOG.info("provideNstPoint svo : {}", svo);
		return promotionService.provideNstPoint(svo);
	}
	
	@ApiOperation(value = "프로모션 응모등록", notes = "특정 프로모션에 응모데이터를 등록한다.", response =Boolean.class)
    @RequestMapping(value = "/promotion/validateEntryPromotion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<EntryCustomerSaveRVO> validateEntryPromotion(@Valid @RequestBody EventValidationSVO svo, HttpServletRequest request, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
    	String cstId = SessionUtil.getCstId();
		if (StringUtils.isNotBlank(cstId)) {
			svo.setCstId(cstId);
			svo.setEmYn(StringUtils.isNotBlank(SessionUtil.getEmYn()) ? SessionUtil.getEmYn() : "N");
			svo.setCstEvgrYn(SessionUtil.getCstEvgrYn());
			svo.setCstGdTpCd(SessionUtil.getCstGdTpCd());
			svo.setCustDormantTpCd(SessionUtil.getCustDormantTpCd());
			setSystemId(svo, request);
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "필수값 누락");
		}
		RestResponse<EntryCustomerSaveRVO> restResponse = promotionService.validateEntryPromotion(svo);
		
		return restResponse;
    }
	
	@ApiOperation(value = "프로모션 응모등록", notes = "특정 프로모션에 응모데이터를 등록한다.", response =Boolean.class)
    @RequestMapping(value = "/promotion/entryPromotion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<EntryCustomerSaveRVO> entryPromotion(@Valid @RequestBody EntryCustomerSaveSVO svo, HttpServletRequest request, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
    	String cstId = SessionUtil.getCstId();
		if (StringUtils.isNotBlank(cstId)) {
			svo.setCstId(cstId);
			setSystemId(svo, request);
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "필수값 누락");
		}
		RestResponse<EntryCustomerSaveRVO> restResponse = promotionService.entryPromotion(svo);
		
		return restResponse;
    }

	/**
	 * KSHOPSR-9036 응모 프로모션
	 * @param validSVO
	 * @param request
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 * @author boseong.hwang
	 * @since 2021. 12. 14.
	 */
	@ApiOperation(value = "프로모션 응모등록(유효성 체크 버전)", notes = "응모여부 유효성 체크 후 특정 프로모션에 응모 데이터를 등록한다.)", response =Boolean.class)
	@RequestMapping(value = "/promotion/entryPromotion/valid", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
	})
	public RestResponse<EntryCustomerSaveRVO> entryPromotionValid(@Valid @RequestBody EventValidationSVO validSVO, HttpServletRequest request, BindingResult bindingResult) throws RestException {
		LOG.info("svo: {}", validSVO);
		checkValidation(bindingResult);

		final String cstId = SessionUtil.getCstId();
		String ummryn = SessionUtil.getUmmryn();	//회원 통합 여부
		String cstGdTpCd = StringUtils.equals("Y", ummryn) ? SessionUtil.getCstGdTpCd() : "999";

		if (StringUtils.isNotBlank(cstId)) {
			validSVO.setCstId(cstId);
			validSVO.setEmYn(StringUtils.isNotBlank(SessionUtil.getEmYn()) ? SessionUtil.getEmYn() : "N");
			validSVO.setCstEvgrYn(SessionUtil.getCstEvgrYn());
			validSVO.setCstGdTpCd(cstGdTpCd);
			validSVO.setCustDormantTpCd(SessionUtil.getCustDormantTpCd());
			setSystemId(validSVO, request);
		} else
			throw new RestException(HttpStatus.BAD_REQUEST, "고객ID 없음");

		/* 응모 유효성 검증 */
		RestResponse<EntryCustomerSaveRVO> restResponse = promotionService.validateEntryPromotion(validSVO);

		if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {

			LOG.info("valid data: {}", restResponse.getData());

			EntryCustomerSaveRVO validRVO = new ObjectMapper().convertValue(restResponse.getData(), EntryCustomerSaveRVO.class);

			/* 응모 가능한 경우 응모 등록 */
			if(validRVO.getAbleToEntry() != null && validRVO.getAbleToEntry()){
				EntryCustomerSaveSVO saveSVO = new EntryCustomerSaveSVO();
				saveSVO.setCstId(validSVO.getCstId());
				saveSVO.setIntgEventId(validSVO.getIntgEventId());
				setSystemId(saveSVO, request);
				restResponse = promotionService.entryPromotion(saveSVO);
			}

		}

		return restResponse;
	}

    
    @ApiOperation(value = "출석체크 일수 체크", notes = "출석체크 일수를 체크합니다.", response =Boolean.class)
    @RequestMapping(value = "/promotion/getAttendenceDateList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = AttendenceEventRVO.class)
    })
    public RestResponse<AttendenceEventRVO> getAttendenceDateList(@RequestBody AttnEventSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("getAttendenceDateList svo : {}", svo);
        
		String cstId = SessionUtil.getCstId();
		if (StringUtils.isNotBlank(cstId)) {
			svo.setIseCstId(cstId);
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "필수값 누락");
		}
		
		RestResponse<AttendenceEventRVO> rvoList = promotionService.getAttendenceDateList(svo);
        return rvoList;
    }
    
    private void setSystemId(Object svo, HttpServletRequest request) {
		switch (DeviceUtil.getDevice(request)) {
			case EC:
				CommonUtil.setEcSystemId(svo);
				break;
			case MC:
			case APP:
				CommonUtil.setMcSystemId(svo);
				break;
			default:
				break;
		}
	}
    
    /**
	 * 쿠폰 발급 확인<br>
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author heomh
	 * @since 2020. 8. 13.
	 */
	@ApiOperation(value = "쿠폰발급 확인", notes = "쿠폰 발금 확인한다.", response = Boolean.class)
	@RequestMapping(value = "/promotion/hasCoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	public RestResponse<?> hasCoupon (@RequestBody ProvideCouponSVO svo) throws RestException {
	    LOG.info("provideCoupon svo : {}", svo);
	    RestResponse<?> restResp = new RestResponse<>();
        
	    String cstId = SessionUtil.getCstId();
        if (StringUtils.isBlank(cstId)) {
            restResp.setResultCode("201");
            restResp.setResultMessage("고객 ID가 존재하지 않습니다.");
            return restResp;
        }
        
        svo.setIseCstId(cstId);
		restResp = promotionService.hasCoupon(svo);
		return restResp;
	}
	
	@ApiOperation(value = "OTT 프로모션 응모등록", notes = "특정 프로모션에 응모데이터를 등록한다.", response =Boolean.class)
    @RequestMapping(value = "/promotion/ottEntryPromotion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<EntryCustomerSaveRVO> ottEntryPromotion(@Valid @RequestBody EventValidationSVO svo, HttpServletRequest request, BindingResult bindingResult) throws RestException {
		LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        EntryCustomerSaveSVO saveSvo = new EntryCustomerSaveSVO();
        
    	String cstId = SessionUtil.getCstId();
		if (StringUtils.isNotBlank(cstId)) {
			svo.setCstId(cstId);
			svo.setEmYn(StringUtils.isNotBlank(SessionUtil.getEmYn()) ? SessionUtil.getEmYn() : "N");
			svo.setCstEvgrYn(SessionUtil.getCstEvgrYn());
			svo.setCstGdTpCd(SessionUtil.getCstGdTpCd());
			svo.setCustDormantTpCd(SessionUtil.getCustDormantTpCd());
			setSystemId(svo, request);
			
			saveSvo.setCstId(cstId);
			setSystemId(saveSvo, request);
		} else {
			throw new RestException(HttpStatus.CREATED, "필수값 누락");
		}
		
		saveSvo.setIntgEventId(svo.getIntgEventId());
		saveSvo.setIsSurvey(svo.getIsSurvey());
		RestResponse<EntryCustomerSaveRVO> restResponse = promotionService.ottEntryPromotion(svo, saveSvo);
		
		return restResponse;
    }
    
    /**
	 * 쿠폰 및 적립금 지급<br>
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author leewo
	 * @since 2021. 02. 25.
	 */
	@ApiOperation(value = "쿠폰 및 적립금 지급", notes = "쿠폰 및 적립금 지급", response = Boolean.class)
	@RequestMapping(value = "/promotion/provideReward", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	public RestResponse<?> provideReward (@RequestBody EventValidationSVO svo, HttpServletRequest req, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException {
	    LOG.info(">>>>> provideReward svo : {}", svo);
	    RestResponse<?> restResp = new RestResponse<>();
	    
        svo.setCstId(StringUtil.isNotEmpty(svo.getCstId()) ? svo.getCstId() : SessionUtil.getCstId());
        svo.setEmYn(SessionUtil.getEmYn());
        svo.setCstGdTpCd(SessionUtil.getCstGdTpCd());
        svo.setServiceChannel(channel);
        svo.setAppKind(DeviceUtil.getAppKind(req));
        svo.setDeviceType(DeviceUtil.getDeviceDetail(req));
        LOG.info(">>>>> provideReward CstId : {}", svo.getCstId());
		restResp = promotionService.provideReward(svo);
		return restResp;
	}
	
	@ApiOperation(value = "출석체크 프로모션 등록", notes = "출석체크 프로모션 정보를 등록한다.", response =Boolean.class)
    @RequestMapping(value = "/promotion/entryAttendance", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<?> entryAttendance(@RequestBody AttnEventSVO svo, HttpServletRequest request, BindingResult bindingResult) throws RestException {
        LOG.info("entryAttendance svo : {}", svo);
        RestResponse<?> restResp = new RestResponse<>();
        
        String cstId = SessionUtil.getCstId();
        String emYn = SessionUtil.getEmYn();
        
        if (StringUtils.isBlank(cstId)) {
            restResp.setResultCode("201");
            restResp.setResultMessage("고객 ID가 존재하지 않습니다.");
            return restResp;
        }
        if (StringUtils.isNotEmpty(cstId) && "Y".equals(emYn)) {
            restResp.setResultCode("202");
            restResp.setResultMessage("임직원 분들은 참여가 불가합니다.");
            return restResp;
        }
        
        svo.setIseCstId(cstId);
        svo.setEmYn(SessionUtil.getEmYn());
        svo.setCstPstnClsCd(SessionUtil.getCstPstnTpCd());
        restResp = promotionService.entryAttendance(svo);
        return restResp;
    }

	/**
	 * 고객 등급 쿠폰 발급 확인<br>
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 10.
	 */
	@ApiOperation(value = "고객 등급 쿠폰 발급 확인", notes = "고객 등급 쿠폰을 확인한다.", response = Boolean.class)
	@RequestMapping(value = "/promotion/gradeCouponIssue", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	public RestResponse<?> gradeCouponIssue(@RequestBody ProvideGradeBenefitSVO svo, HttpServletRequest request) throws RestException {
	    RestResponse<?> restResp = new RestResponse<>();
	    
	    String cstId = SessionUtil.getCstId();
        if (StringUtils.isBlank(cstId)) {
            restResp.setResultCode("201");
            restResp.setResultMessage("고객 ID가 존재하지 않습니다.");
            return restResp;
        }
        
        svo.setIseCstId(cstId);
        svo.setEmYn(SessionUtil.getEmYn());
        svo.setCstGdTpCd(SessionUtil.getCstGdTpCd());
		boolean result = promotionService.gradeCouponIssue(svo);
		
		if(result) {
			restResp.setResultCode("200");
            restResp.setResultMessage("발급 가능한 쿠폰이 있습니다.");
            return restResp;
		} else {
			restResp.setResultCode("404");
            restResp.setResultMessage("쿠폰을 모두 발급 받았거나 발급 가능한 쿠폰이 없습니다.");
            return restResp;
		}
	}
	
	/**
	 * 고객 등급 쿠폰 발급<br>
	 * FIXME 이 메서드는 전시가 아니라 회원/주문에 있어야 하지 않나 싶은데, 일단 교차 도메인 오류를 피하기 위해 여기에 둠. 
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 10.
	 */
	@ApiOperation(value = "고객 등급 쿠폰 발급", notes = "고객 등급 쿠폰을 발급한다.", response = Boolean.class)
	@RequestMapping(value = "/promotion/provideGradeCoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	public RestResponse<?> provideGradeCoupon(@RequestBody ProvideGradeBenefitSVO svo, HttpServletRequest request) throws RestException {
	    RestResponse<?> restResp = new RestResponse<>();
	    String device = "EC".equals(StringUtil.defaultString(DeviceUtil.getDevice(request), "MC"))?"EC":"MC";
	    
	    String cstId = SessionUtil.getCstId();
        if (StringUtils.isBlank(cstId)) {
            restResp.setResultCode("201");
            restResp.setResultMessage("고객 ID가 존재하지 않습니다.");
            return restResp;
        }
        
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());

        SimpleDateFormat df = new SimpleDateFormat ( "dd", Locale.KOREA );
        int date = Integer.parseInt(df.format(cal.getTime()));
        SimpleDateFormat tf = new SimpleDateFormat ( "HHmm", Locale.KOREA );
        int HHmm = Integer.parseInt(tf.format(cal.getTime()));
        
        // 매월 1일 등급 산정 시간 전 알럿 처리
        if(date == 1 && HHmm < 1000) {
        	restResp.setResultCode("404");
        	restResp.setResultMessage("혜택 준비 중입니다.\n조금만 기다려주세요 ^^");
        	return restResp;
        }

        svo.setIseCstId(cstId);
        svo.setEmYn(SessionUtil.getEmYn());
        svo.setCstGdTpCd(SessionUtil.getCstGdTpCd());
        restResp = promotionService.provideGradeCoupon(svo, device);
        
        return restResp;
	}
	
	@ApiOperation(value = "출석체크 일수 체크", notes = "출석체크 일수를 체크합니다.", response =Boolean.class)
    @RequestMapping(value = "/promotion/getAttendenceEventList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = AttendenceEventRVO.class)
    })
    public RestResponse<List<CalendarEventRVO>> getAttendenceEventList() throws RestException {
		RestResponse<List<CalendarEventRVO>> rvoList = promotionService.getAttendenceEventList();
        return rvoList;
    }


    /**
     * 랜덤 프로모션 쿠폰 발급 api 추가
     * @param svo
     * @param request
     * @return
     * @throws RestException
     * @author Andrew Kim
     * @since 2022. 04.26.
     */
    @ApiOperation(value = "랜덤 쿠폰 지급", notes = "랜덤 쿠폰을 지급합니다.", response = Boolean.class)
    @RequestMapping(value = "/promotion/provideRandomCoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = ProvideRandomCpnRVO.class)
    })
    public RestResponse<ProvideRandomCpnRVO> provideRandomCoupon(@Valid @NotNull @RequestBody ProvideRandomCpnSVO svo, HttpServletRequest request, BindingResult bindingResult) throws RestException {
        LOG.info(">>>>> provideRandomCoupon svo : {}", svo);
        checkValidation(bindingResult);
        
        
        RestResponse<ProvideRandomCpnRVO> restResp = new RestResponse<ProvideRandomCpnRVO>();
        String cstId = "";
        
		if(StringUtil.isEmpty(svo.getCstId())) {
			cstId = SessionUtil.getCstId();
			if (StringUtils.isBlank(cstId)) {
				restResp.setResultCode("201");
				restResp.setResultMessage("고객 ID가 존재하지 않습니다.");
				return restResp;
			}
		} else {
			cstId = svo.getCstId();
		}
        
        
        svo.setCstId(cstId);
        svo.setEmYn(SessionUtil.getEmYn());
        svo.setCstGdTpCd(SessionUtil.getCstGdTpCd());
        
        //restResp.setResultCode(HttpStatus.OK.toString());
        //restResp.setResultMessage("전달받은 값 - cstId : " + cstId + " / intgEventId : " + svo.getIntgEventId());
        restResp = promotionService.provideRandomCoupon(svo);

        // 고객번호를 이용하여 신규가입유무, 임직원 유무 확인하여 신규가입이면서 임직원이 아닌 경우 랜덤 프로모션 지급 대상으로 판단, 임직원인 경우는 제외

        return restResp;
    }
    
    @ApiOperation(value = "쿠폰 보유 확인", notes = "쿠폰 보유 여부를 확인한다.", response = Boolean.class)
    @RequestMapping(value = "/promotion/chkDownloadCpn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = ProvideRandomCpnRVO.class)
    })
    public RestResponse<ProvideRandomCpnRVO> chkDownloadCpn(@RequestBody ProvideRandomCpnSVO svo, HttpServletRequest request, BindingResult bindingResult) throws RestException {
        LOG.info(">>>>> provideRandomCoupon svo : {}", svo);
        //checkValidation(bindingResult);
        
        RestResponse<ProvideRandomCpnRVO> restResp = new RestResponse<ProvideRandomCpnRVO>();
        String cstId = "";
        
        if(null != svo) {
            if(StringUtil.isEmpty(svo.getCstId())) {
                cstId = SessionUtil.getCstId();
                /**if (StringUtils.isBlank(cstId)) {
                    restResp.setResultCode("201");
                    restResp.setResultMessage("고객 ID가 존재하지 않습니다.");
                    return restResp;
                }**/
            } else {
                cstId = svo.getCstId();
            }
			svo.setCstId(cstId);
        } else {
			svo = new ProvideRandomCpnSVO();
		}
        
        svo.setEmYn(SessionUtil.getEmYn());
        svo.setCstGdTpCd(SessionUtil.getCstGdTpCd());
        
        restResp = promotionService.chkDownloadCpn(svo);
        
        return restResp;
    }
    
	
    @ApiOperation(value = "나의 기부 내역 조회", notes = "나의 기부 내역을 조회 한다", response =Boolean.class)
     @RequestMapping(value = "/promotion/myGiveHistory", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
     @ApiResponses({
         @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
     })
     public RestResponse<PromotionCntbtnRVO> myGiveHistory(HttpServletRequest request) throws RestException {

        String cstId = SessionUtil.getCstId();
         
         PromotionCntbtnSVO svo = new PromotionCntbtnSVO();
         
         if (StringUtils.isNotBlank(cstId)) {
             svo.setCstId(cstId);
         } 
         
         RestResponse<PromotionCntbtnRVO> restResponse = promotionService.myGiveHistory(svo);
         
         return restResponse;
     }
    
    @ApiOperation(value = "기부 프로모션 응모등록 및 기부하기", notes = "기부 프로모션 응모등록 및 기부하기.", response =Boolean.class)
    @RequestMapping(value = "/promotion/entryCntbtnPromotion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<EntryCustomerSaveRVO> entryCntbtnPromotion(HttpServletRequest request) throws RestException {
        
        String cstId = SessionUtil.getCstId();
       
        EntryCustomerSaveSVO svo = new EntryCustomerSaveSVO();
        
        if (StringUtils.isNotBlank(cstId)) {
            svo.setCstId(cstId);
            setSystemId(svo, request);
        }
        
        RestResponse<EntryCustomerSaveRVO> restResponse = promotionService.entryCntbtnPromotion(svo);
        
        return restResponse;
    }
    
    @ApiOperation(value = "달성율 조회", notes = "달성율을 조회 한다.", response =Boolean.class)
    @RequestMapping(value = "/promotion/getGvAchvmntRt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<PromotionCntbtnRVO> getGvAchvmntRt(HttpServletRequest request) throws RestException {

        PromotionCntbtnSVO svo = new PromotionCntbtnSVO();
        
        // 달성율 조회
        RestResponse<PromotionCntbtnRVO> restResponse = promotionService.getGvAchvmntRt(svo);
        return restResponse;
    }
    
    
    /**
     * 알파페이 등록고객 응모프로모션 (응모하기)
     * 
     * @param 
     * @return 
     * @exception
     */
    @RequestMapping(value = "/promotion/alphapay/entryPromotion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public PromotionAlphaPayEventRVO alphaPayEntryPromition(@Valid @RequestBody EntryPromotionCustomerSVO svo, HttpServletRequest request, BindingResult bindingResult) throws RestException {
    	checkValidation(bindingResult);
    	String cstId = SessionUtil.getCstId();
    	
        if (StringUtils.isEmpty(cstId)) {
        	PromotionAlphaPayEventRVO rvo = new PromotionAlphaPayEventRVO();
        	rvo.setEntryResultCd("201");
        	rvo.setEntryResult(false);
        	rvo.setEntryResultMsg("로그인 후 응모가 가능합니다.<br>로그인하시겠습니까?");
        	return rvo;
        } 
        
        if(StringUtil.isEmpty(svo.getIntgEventIds())) {
        	PromotionAlphaPayEventRVO rvo = new PromotionAlphaPayEventRVO();
        	rvo.setEntryResult(false);
        	rvo.setEntryResultMsg("응모 프로모션 정보가 없습니다.");
        	return rvo;
		} else {
			String[] intgEventIds = svo.getIntgEventIds().split(",");
			List<String> idList = new ArrayList<String>(Arrays.asList(intgEventIds));
			svo.setIntgEventIdList(idList);
		}
        
        
        svo.setCstId(cstId);
        return promotionService.alphaPayEntryPromition(svo);
    }

    /**
     * 알파페이 등록고객 응모프로모션 (당첨자조회)
     * 
     * @param 
     * @return 
     * @exception
     */
    @RequestMapping(value = "/promotion/getEntryPromotionWinner")
    @ResponseBody
    public RestResponse<List<EntryCustomerResultRVO>> getEntryPromotionWinner(@Valid @RequestBody EntryPromotionCustomerSVO svo, HttpServletRequest request, BindingResult bindingResult) throws RestException {
    	checkValidation(bindingResult);
    	
    	if(StringUtil.isEmpty(svo.getIntgEventIds())) {
    		return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "응모 프로모션 정보가 없습니다.");
		} else {
			String[] intgEventIds = svo.getIntgEventIds().split(",");
			List<String> idList = new ArrayList<String>(Arrays.asList(intgEventIds));
			svo.setIntgEventIdList(idList);
		}
    	
    	return promotionService.getEntryPromotionWinner(svo);
    }
    
    @ApiOperation(value = "프로모션 당첨확인", notes = "프로모션 당첨확인한다.", response =Boolean.class)
    @RequestMapping(value = "/promotion/winnerCheckPromotion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<PromotionWinnerChkRVO> winnerCheckPromotion(@Valid @RequestBody PromotionWinnerChkSVO svo, HttpServletRequest request, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);

		String cstId = SessionUtil.getCstId();
		if (StringUtils.isNotBlank(cstId)) {
			svo.setCstId(cstId);
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "고객ID 없음");
		}
		RestResponse<PromotionWinnerChkRVO> restResponse = promotionService.winnerCheckPromotion(svo);
		
		return restResponse;
    }
    
    
    /**
	 * 고객 이벤트 상품 구매내역 조회(금액, 횟수)<br>
	 * 
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 10.
	 */
	@ApiOperation(value = "고객 이벤트 상품 구매내역 조회(금액, 횟수)", notes = "쿠폰을 발급한다.", response = Boolean.class)
	@RequestMapping(value = "/promotion/evtOrdSearch", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	public RestResponse<PromotionOrderRVO> evtOrdSearch(@RequestBody PromotionOrderSVO svo) throws RestException {
	    RestResponse<PromotionOrderRVO> restResp = new RestResponse<>();
        
	    String cstId = SessionUtil.getCstId();
        if (StringUtils.isBlank(cstId)) {
            restResp.setResultCode("201");
            restResp.setResultMessage("고객 ID가 존재하지 않습니다.");
            return restResp;
        }
        
        svo.setCstId(cstId);
        svo.setEmYn(StringUtils.isNotBlank(SessionUtil.getEmYn()) ? SessionUtil.getEmYn() : "N");

		restResp = promotionService.getEvtOrderInfo(svo);
		return restResp;
	}
	
	/**
     * ID 목록 기준 적립금 지급 (AS-IS 2023 추석프로모션(적립금지급))
     * 
     * @param 
     * @return 
     * @exception
     */
    @RequestMapping(value = "/promotion/providePointByIds", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public PromotionEventRVO providePointByIds(@Valid @RequestBody ProvidePointSVO svo, HttpServletRequest request, BindingResult bindingResult) throws RestException {
    	checkValidation(bindingResult);
    	String cstId = SessionUtil.getCstId();
    	PromotionEventRVO rvo = new PromotionEventRVO();
    	
        if (StringUtils.isEmpty(cstId)) {
        	rvo.setResult(false);
        	rvo.setResultCode("201");
        	rvo.setResultMessage("로그인 후 응모가 가능합니다.\n로그인 하시겠습니까?");
        	return rvo;
        } 
        
        if (!cstId.equals(svo.getIseCstId())) {
        	rvo.setResult(false);
        	rvo.setResultMessage("고객정보 확인 필요합니다.");
        	return rvo;
        }
        
        if(StringUtil.isEmpty(svo.getIntgEventId())) {
        	rvo.setResult(false);
        	rvo.setResultMessage("프로모션 정보가 없습니다.");
        	return rvo;
		}

		String ummryn = SessionUtil.getUmmryn();	//회원 통합 여부
		String cstGdTpCd = StringUtils.equals("Y", ummryn) ? SessionUtil.getCstGdTpCd() : "999";

		String[] intgEventIds = svo.getIntgEventId().split(",");
		List<String> idList = new ArrayList<>(Arrays.asList(intgEventIds));
		svo.setIntgEventIdList(idList);
        svo.setIseCstId(cstId);
        svo.setEmYn(SessionUtil.getEmYn());
        svo.setCstGdTpCd(cstGdTpCd);
        
        return promotionService.providePointByIds(svo);
    }

	@ApiOperation(value = "리스트 쿠폰발급", notes = "리스트 쿠폰을 발급한다.", response = CouponDownloadResponseRVO.class)
	@RequestMapping(value = "/promotion/provideCouponListV2")
	@ApiResponses({
			@ApiResponse(code = 200, message = "결과", response = CouponDownloadResponseRVO.class)
	})
	@ResponseBody
	public RestResponse<CouponDownloadResponseRVO> provideCouponListV2(@Valid @RequestBody List<ProvideCouponSVO> svo) throws RestException {
		return promotionService.provideCouponListV2(svo);
	}
}