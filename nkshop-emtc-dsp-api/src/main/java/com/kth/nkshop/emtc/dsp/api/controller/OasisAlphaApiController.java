package com.kth.nkshop.emtc.dsp.api.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaBroadcastInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaProductInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaSVO;
import com.kth.nkshop.emtc.dsp.api.service.OasisAlphaService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@RequestMapping(value = "/api/oasisAlpha")
@Api(value = "/api", description = "오아시스알파 API")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class OasisAlphaApiController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(OasisAlphaApiController.class);
	
	@Autowired
	private OasisAlphaService oasisAlphaService;
	
	@ApiOperation(value = "오아시스알파 방송정보 조회", notes = "오아시스알파 방송정보 조회 API", response = Boolean.class)
	@RequestMapping(value = "/getOasisAlphaBroadcastInfo", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<OasisAlphaBroadcastInfoRVO> getOasisAlphaBroadcastInfo() throws RestException {
		return oasisAlphaService.getOasisAlphaBroadcastInfo();
	}
	
	@ApiOperation(value = "오아시스알파 상품정보 조회", notes = "오아시스알파 상품정보 조회 API", response = Boolean.class)
	@RequestMapping(value = "/getOasisAlphaProductInfo", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<OasisAlphaProductInfoRVO> getOasisAlphaProductInfo(@RequestBody OasisAlphaSVO oasisAlphaSVO) throws RestException {
		return oasisAlphaService.getOasisAlphaProductInfo(oasisAlphaSVO);
	}
	
	@ApiOperation(value = "오아시스알파 회원여부 조회", notes = "오아시스알파 회원여부 조회", response = Boolean.class)
	@RequestMapping(value = "/checkOasisAlphaJoinYn", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<OasisAlphaRVO> checkOasisAlphaJoinYn(@RequestBody OasisAlphaSVO oasisAlphaSVO) throws RestException {
		return oasisAlphaService.checkOasisAlphaJoinYn(oasisAlphaSVO);
	}
}
