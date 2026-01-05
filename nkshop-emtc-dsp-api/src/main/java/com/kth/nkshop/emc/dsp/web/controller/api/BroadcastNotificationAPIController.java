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

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.servlet.http.HttpServletRequest;

import org.jsoup.helper.StringUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.dsp.web.service.BroadcastNotificationService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveNotificationSVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 방송알림 API 컨트롤러
 *
 * @author removealot
 * @since 2019. 4. 3.
 *
 *        <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 4. 3.   removealot  최초 생성
 *        </pre>
 */
@RestController("DspBroadcastNotificationAPIController")
@RequestMapping(value = "/web/api")
@Api(value = "/web/api", description = "방송알림 API 컨트롤러")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class BroadcastNotificationAPIController extends DefaultAPIController {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(BroadcastNotificationAPIController.class);
	@Autowired
	BroadcastNotificationService broadcastNotificationService;
	/**
	 * yyyyMMdd 포매터
	 */
	DateTimeFormatter yyyyMMdd = DateTimeFormatter.ofPattern("yyyyMMdd");

	/**
	 * 방송상품 알림 조회
	 * 
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 9.
	 */
	@ApiOperation(value = "방송상품 알림 조회", notes = "방송상품 알림 조회", response = Boolean.class)
	@RequestMapping(value = "/broadcastNotification/auth/searchBroadcastNtfcDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	@RequestMapping(value = "/broadcastNotification/searchBroadcastNtfcDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "방송상품 알림 조회", response = BroadcastNotificationRVO.class) })
	@ResponseBody
	public RestResponse<BroadcastNotificationRVO> searchBroadcastNtfcDetail(@RequestBody BroadcastNotificationDetailSVO svo)
			throws RestException {
		svo.setCstId(SessionUtil.getCstId());
		RestResponse<BroadcastNotificationRVO> restResp = broadcastNotificationService.searchBroadcastNtfcDetail(svo);
		return restResp;
	}
	
	
	/**
	 * 방송상품 알림 등록
	 * 
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 3.
	 */
	@ApiOperation(value = "방송상품 알림 등록", notes = "방송상품 알림을 등록합니다.", response = Boolean.class)
	@RequestMapping(value = "/broadcastNotification/auth/addBroadcastNtfc", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	@RequestMapping(value = "/broadcastNotification/addBroadcastNtfc", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "방송상품 알림 등록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<?> addBroadcastNtfc(@RequestBody BroadcastNotificationSaveSVO svo, HttpServletRequest request)
			throws RestException {
		if(com.kth.nkshop.emc.common.util.StringUtil.isEmpty(SessionUtil.getCstId())) {
			RestResponse<?> restResp = new RestResponse<>();
			restResp.setResultCode("401");
			restResp.setResultMessage("로그인 후 이용해 주세요.");

			return restResp;
		}
		
		String cstId = SessionUtil.getCstId();
		svo.setCstId(cstId);
		setSystemId(svo, request);
		LocalDate now = LocalDate.now();
		svo.setApBgnDtm(now.format(yyyyMMdd));
		
		RestResponse<?> restResp = broadcastNotificationService.addBroadcastNtfc(svo);
		return restResp;
	}
	
	/**
	 * 시스템ID 설정(등록자/수정자 컬럼에 사용됨)
	 * 
	 * @param svo
	 * @param request
	 * @author removealot
	 * @since 2019. 4. 25.
	 */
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
	 * 방송상품 알림 삭제
	 * 
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 3.
	 */
	@ApiOperation(value = "방송상품 알림 삭제", notes = "방송상품 알림을 삭제합니다.", response = Boolean.class)
	@RequestMapping(value = "/broadcastNotification/auth/removeBroadcastNtfc", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	@RequestMapping(value = "/broadcastNotification/removeBroadcastNtfc", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "방송상품 알림 삭제", response = Boolean.class) })
	@ResponseBody
	public RestResponse<?> removeBroadcastNtfc(@RequestBody BroadcastNotificationRemoveSVO svo)
			throws RestException {
		if(com.kth.nkshop.emc.common.util.StringUtil.isEmpty(SessionUtil.getCstId())) {
			RestResponse<?> restResp = new RestResponse<>();
			restResp.setResultCode("401");
			restResp.setResultMessage("로그인 후 이용해 주세요.");

			return restResp;
		}
		
		String cstId = SessionUtil.getCstId();
		svo.setCstId(cstId);
		
		RestResponse<?> restResp = broadcastNotificationService.removeBroadcastNtfc(svo);
		return restResp;
	}
	
	/**
	 * 모바일라이브 알림 등록
	 * 
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 3.
	 */
	@ApiOperation(value = "방송상품 알림 등록", notes = "방송상품 알림을 등록합니다.", response = Boolean.class)
	@RequestMapping(value = "/broadcastNotification/addMobileLiveNtfc", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "방송상품 알림 등록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<?> addMobileLiveNtfc(@RequestBody BroadcastNotificationSaveSVO svo, HttpServletRequest request)
			throws RestException {
		String cstId = SessionUtil.getCstId();
		
		if(StringUtil.isBlank(cstId)) {
			RestResponse<?> restResp = new RestResponse<>();
			restResp.setResultCode("201");
			restResp.setResultMessage("고객 ID는 필수 입니다.");
			return restResp;
		}
		
		svo.setCstId(cstId);
		setSystemId(svo, request);
		LocalDate now = LocalDate.now();
		svo.setApBgnDtm(now.format(yyyyMMdd));
		
		RestResponse<?> restResp = broadcastNotificationService.addMobileLiveNtfc(svo);
		return restResp;
	}
	
	/**
	 * 모바일라이브 알림 삭제
	 * 
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 3.
	 */
	@ApiOperation(value = "방송상품 알림 삭제", notes = "방송상품 알림을 삭제합니다.", response = Boolean.class)
	@RequestMapping(value = "/broadcastNotification/removeMobileLiveNtfc", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "방송상품 알림 삭제", response = Boolean.class) })
	@ResponseBody
	public RestResponse<?> removeMobileLiveNtfc(@RequestBody BroadcastNotificationRemoveSVO svo)
			throws RestException {
		String cstId = SessionUtil.getCstId();
		
		if(StringUtil.isBlank(cstId)) {
			RestResponse<?> restResp = new RestResponse<>();
			restResp.setResultCode("201");
			restResp.setResultMessage("고객 ID는 필수 입니다.");
			return restResp;
		}
		
		svo.setCstId(cstId);
		
		RestResponse<?> restResp = broadcastNotificationService.removeMobileLiveNtfc(svo);
		return restResp;
	}
	
	/**
	 * 모바일라이브 방송알림 여부 조회
	 * 
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 3.
	 */
	@ApiOperation(value = "방송알림 여부 조회", notes = "방송알림 여부 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/broadcastNotification/auth/getMobileLiveNotificationList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "방송알림 여부 조회", response = Boolean.class) })
	@ResponseBody
	public RestResponse<?> getMobileLiveNotificationList(@RequestBody MobileLiveNotificationSVO svo)
			throws RestException {
		String cstId = SessionUtil.getCstId();
		svo.setCstId(cstId);
		
		RestResponse<?> restResp = broadcastNotificationService.getMobileLiveNotificationList(svo);
		return restResp;
	}
}
