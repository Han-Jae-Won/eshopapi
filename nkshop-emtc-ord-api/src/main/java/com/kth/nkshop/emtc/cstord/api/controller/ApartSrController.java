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

package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.ApartSrService;
import com.kth.nkshop.emtc.domain.apart.sr.SrProofSVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * [class 설명]
 *
 * @author 20130077
 * @since 2024.06.04
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2024.06.04    20130077        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/api/apart/sr")
@Api(value = "SR", description = "SR")
public class ApartSrController extends DefaultAPIController{

    private static final Logger LOG = LoggerFactory.getLogger(ApartSrController.class);

    @Autowired
    private ApartSrService apartSrService;

	@ApiOperation(value = "SR 여부 조회", notes = "SR 여부를 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/isNotExist", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<Boolean> isNotExist(@Valid @RequestBody SrProofSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("srId : {}", svo.getSrId());
		checkValidation(bindingResult);

		boolean result = apartSrService.isNotExist(svo.getSrId());

		RestResponse<Boolean> restResponse = new RestResponse<Boolean>();
		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(result);

		return restResponse;
	}

	@ApiOperation(value = "고객증빙자료 등록 여부 조회", notes = "고객증빙자료 등록 여부를 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/isRegistered", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<Boolean> isRegistered(@Valid @RequestBody SrProofSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("srId : {}", svo.getSrId());
		checkValidation(bindingResult);

		boolean result = apartSrService.isRegistered(svo.getSrId());

		RestResponse<Boolean> restResponse = new RestResponse<Boolean>();
		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(result);

		return restResponse;
	}

	@ApiOperation(value = "고객증빙자료 등록일 만료 여부 조회", notes = "고객증빙자료 등록일 만료 여부를 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/isExpired", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<Boolean> isExpire(@Valid @RequestBody SrProofSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("srId : {}", svo.getSrId());
		checkValidation(bindingResult);

		boolean result = apartSrService.isExpired(svo.getSrId());

		RestResponse<Boolean> restResponse = new RestResponse<Boolean>();
		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(result);

		return restResponse;
	}
}
