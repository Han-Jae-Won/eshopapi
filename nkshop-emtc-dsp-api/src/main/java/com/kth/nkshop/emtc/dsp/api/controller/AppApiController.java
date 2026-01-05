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

package com.kth.nkshop.emtc.dsp.api.controller;

import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.app.*;
import com.kth.nkshop.emtc.domain.common.DisplayTopDrawRVO;
import com.kth.nkshop.emtc.dsp.api.service.CodeService;
import com.kth.nkshop.emtc.dsp.api.service.DisplayService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.alphagi.ApgCheckPlayRVO;
import com.kth.nkshop.emtc.domain.alphagi.ApgCheckPlaySVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.board.FaqRVO;
import com.kth.nkshop.emtc.dsp.api.service.AppApiService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2019. 4. 29.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 4. 29.    pecman        최초작성
 *      </pre>
 */
@RestController
@RequestMapping(value = "/api/app")
@Api(value = "/app", description = "앱 api")
@ApiResponses({
       @ApiResponse(code=500, message = "서버 에러.", response = ErrorResponse.class)
})
public class AppApiController extends DefaultAPIController {

    @Autowired
    AppApiService appApiService;

    @Autowired
    CodeService codeService;

    private static final Logger LOG = LoggerFactory.getLogger(AppApiController.class);
    
    @ApiOperation(value = "App intro정보 조회", notes = "App의 intro시 필요정보를 조회한다.", response = Boolean.class)
    @RequestMapping(value = "/getAppIntro", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = FaqRVO.class)
    })
    @ResponseBody
    public RestResponse<IntroRVO> getAppIntro(@Valid @RequestBody AppInfoSVO appInfoSVO, BindingResult bindingResult) throws RestException {
    	LOG.info("appInfoSVO: " + appInfoSVO.toString());	
    	checkValidation(bindingResult);
        RestResponse<IntroRVO> restResponse = new RestResponse<IntroRVO>();

        try {
            IntroRVO introRVO = appApiService.getAppIntro(appInfoSVO);
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(introRVO);
        }catch(Exception e) {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString()); 
            restResponse.setResultMessage("처리중 오류가 발생했습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "App push 수신 동의", notes = "App의 push 수신동의를 변경한다.", response = Boolean.class)
    @RequestMapping(value = "/setCustomerPushAgree", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = FaqRVO.class)
    })
    @ResponseBody
    public RestResponse<?> setCustomerPushAgree(@Valid @RequestBody AppRequestSVO appRequestSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        LOG.info("setCustomerPushAgree appRequestSVO: " + appRequestSVO.toString());  
        
        RestResponse<?> restResponse = new RestResponse<>();
        
        if(appApiService.setCustomerPushAgree(appRequestSVO)) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
        }else {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("정상적으로 처리되지 않았습니다.");
        }
        return restResponse;
    }
    
    @ApiOperation(value = "APP push 수신동의 조회 API", notes = "APP push 수신동의 여부를 조회한다.", response = Boolean.class)
    @RequestMapping(value = "/getCustomerPushAgree/{uuid}", method = RequestMethod.GET)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = FaqRVO.class)
    })
    @ResponseBody
    public RestResponse<AppPushAgreeRVO> getCustomerPushAgree(
            @PathVariable("uuid") String uuid, 
            @RequestParam(value = "cstId", required = false) String cstId,
            @RequestParam(value = "appVersion", required = false) String appVersion
            ) throws RestException {
        
        RestResponse<AppPushAgreeRVO> restResponse = new RestResponse<>();
        
        AppPushAgreeRVO appPushAgreeRVO = new AppPushAgreeRVO();
        
        LOG.info("uuid : " + uuid);
        
        try {
            appPushAgreeRVO = appApiService.getCustomerPushAgree(uuid, cstId, appVersion);
            
            restResponse.setData(appPushAgreeRVO);
            restResponse.setResultCode(HttpStatus.OK.toString()); 
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
        }catch(Exception e) {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString()); 
            restResponse.setResultMessage("처리중 오류가 발생했습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "마케팅 정보 수집 동의 여부 저장", notes = "마케팅 정보 수집 동의 여부를 저장한다.", response = Boolean.class)
    @RequestMapping(value = "/setCustomerMktAgree", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = FaqRVO.class)
    })
    @ResponseBody
    public RestResponse<?> setCustomerMktAgree(@Valid @RequestBody AppRequestSVO appRequestSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        LOG.info("setCustomerMktAgree appRequestSVO: " + appRequestSVO.toString());  
        
        RestResponse<?> restResponse = new RestResponse<>();
        
        if(appApiService.setCustomerMktAgree(appRequestSVO)) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
        }else {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("정상적으로 처리되지 않았습니다.");
        }
        return restResponse;
    }
    
    @ApiOperation(value = "APP push 마케팅 수신동의 조회 API", notes = "APP push 마케팅 수신동의 여부를 조회한다.", response = Boolean.class)
    @RequestMapping(value = "/getCustomerMktAgree/{cstId}", method = RequestMethod.GET)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = FaqRVO.class)
    })
    @ResponseBody
    public RestResponse<AppPushAgreeRVO> getCustomerMktAgree(@PathVariable("cstId") String cstId) throws RestException {
        RestResponse<AppPushAgreeRVO> restResponse = new RestResponse<>();
        
        AppPushAgreeRVO appPushAgreeRVO = new AppPushAgreeRVO();
        try {
            appPushAgreeRVO = appApiService.getCustomerMktAgree(cstId);
            
            restResponse.setData(appPushAgreeRVO);
            restResponse.setResultCode(HttpStatus.OK.toString()); 
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
        }catch(Exception e) {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString()); 
            restResponse.setResultMessage("처리중 오류가 발생했습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "알파기 - 영상 3분 재생 확인", notes = "알파기 - 영상 3분 재생 확인", response = ApgCheckPlayRVO.class)
    @PostMapping(value = "/alphagi/check/play", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과코드", response = ApgCheckPlayRVO.class)
    })
    @ResponseBody
    public RestResponse<ApgCheckPlayRVO> checkPlayAlphagi(@Valid @RequestBody ApgCheckPlaySVO apgCheckPlaySVO, BindingResult bindingResult) throws RestException {
    	
        checkValidation(bindingResult);
        RestResponse<ApgCheckPlayRVO> restResponse = new RestResponse<ApgCheckPlayRVO>();

        try {
            
        	restResponse.setData(appApiService.checkPlayAlphagi(apgCheckPlaySVO));
            restResponse.setResult(HttpStatus.OK, "정상적으로 처리되었습니다.");
            
        }catch(Exception e) {
            LOG.error("알파기 - 영상 3분 재생 확인 중 오류발생", e);
            restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        
        return restResponse;
    }
}
