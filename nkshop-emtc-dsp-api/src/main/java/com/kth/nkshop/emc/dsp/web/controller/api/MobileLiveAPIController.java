package com.kth.nkshop.emc.dsp.web.controller.api;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.dsp.web.service.MobileLiveService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlBrdSchdListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlBrdSchdSecondListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlSchdInfoListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlWebPlayerBrdInfo;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController("DspMobileLiveAPIController")
@RequestMapping(value = "/web/api")
public class MobileLiveAPIController extends DefaultAPIController {
	/* Logger */
	private static final Logger LOG = LoggerFactory.getLogger(MobileLiveAPIController.class);

	@Autowired
	private MessageSource messageSource;

	@Autowired
	private MobileLiveService mobileLiveService;

	@ApiOperation(value = "편성리스트 조회", notes = "편성 리스트 조회-1차개발")
	@GetMapping(value = "/mobilelive/getBroadcastSchdList", produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "편성리스트  조회 성공") })
	@ResponseBody
	public RestResponse<MlBrdSchdListRVO> getBroadcastSchdList(HttpServletRequest request, HttpServletResponse response,
			@RequestParam(value = "selectDate", required = false) String selectDate) throws RestException {
		//checkLogin();
		
		//노출회원유형 
		String cstClsfCd = "001";
		if (!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
			cstClsfCd = SessionUtil.getCstClsfCd();
		}
		
		LOG.info("노출회원유형:{}", SessionUtil.getCstClsfCd());
		
		//매체구분으로 가격/프로모션 정보 상이(mc/ios/android)
		String device = DeviceUtil.getDeviceDetail(request);
		
		return mobileLiveService.getBroadcastSchdList(cstClsfCd, device);
	}

	@ApiOperation(value = "편성리스트 조회", notes = "편성 리스트 조회 - 2차개발")
	@GetMapping(value = "/mobilelive/2.0/getBroadcastSchdList", produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "편성리스트  조회 성공") })
	@ResponseBody
	public RestResponse<MlBrdSchdSecondListRVO> getBroadcastSchdSecList(HttpServletRequest request, HttpServletResponse response) throws RestException {
		//checkLogin();
		
		//노출회원유형 
		String cstClsfCd = "001";
		if (!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
			cstClsfCd = SessionUtil.getCstClsfCd();
		}
		
		LOG.info("노출회원유형:{}", SessionUtil.getCstClsfCd());
		
		//매체구분으로 가격/프로모션 정보 상이(mc/ios/android)
		String device = DeviceUtil.getDeviceDetail(request);
		
		return mobileLiveService.getBroadcastSchdSecList(cstClsfCd, device);
	}
	
	@ApiOperation(value = "편성 조회 (편성ID를 이용)", notes = "편성 조회")
	@GetMapping(value = "/mobilelive/2.0/getBroadcastInfo", produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "편성 조회 성공") })
	@ResponseBody
	public RestResponse<MlSchdInfoListRVO> getBroadcastInfo(HttpServletRequest request, HttpServletResponse response,
			@RequestParam(value = "brdSchdId", required = false) String brdSchdId) throws RestException {
		//checkLogin();
		
		//노출회원유형 
		String cstClsfCd = "001";
		if (!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
			cstClsfCd = SessionUtil.getCstClsfCd();
		}
		
		LOG.info("노출회원유형:{}", SessionUtil.getCstClsfCd());
		
		//매체구분으로 가격/프로모션 정보 상이(mc/ios/android)
		String device = DeviceUtil.getDeviceDetail(request);
		String cstId = SessionUtil.getCstId();
		
		
		return mobileLiveService.getBroadcastInfo(cstClsfCd, device, brdSchdId, cstId);
	}
	
	@ApiOperation(value = "웹플레이어-현재방송정보조회", notes = "웹플레이어-현재방송정보조회)")
	@GetMapping(path = "/mobilelive/webplayer/getCurrentBroadcastInfo", produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "success") })
	@ResponseBody
	public RestResponse<MlWebPlayerBrdInfo> getWebPlayerCurrentBroadcastInfo() throws RestException {
		return mobileLiveService.getWebPlayerCurrentBroadcastInfo();
	}
}
