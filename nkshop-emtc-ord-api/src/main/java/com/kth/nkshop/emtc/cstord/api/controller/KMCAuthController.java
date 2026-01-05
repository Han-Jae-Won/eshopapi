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

import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.KMCAuthService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.KMCCheckAuthNumberSVO;
import com.kth.nkshop.emtc.domain.cst.auth.KMCRVO;
import com.kth.nkshop.emtc.domain.cst.auth.KMCReRequestAuthSVO;
import com.kth.nkshop.emtc.domain.cst.auth.KMCRequestAuthSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2019. 1. 14.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 14.    pecman        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/cust/kmcAuth")
@Api(value = "/cust/kmcAuth", description = "KMC인증")
public class KMCAuthController extends DefaultAPIController{

    @Autowired
    KMCAuthService kmcAuthService;

    /**
     * 본인 인증 서비스 요청 및 결과 수신 페이지(데이터 암호화 및 통신)
     * @param kmcRequestAuthSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "휴대폰번호 인증요청", notes = "고객의 휴대폰 번호를 인증합니다.")
    @RequestMapping(value = "/requestPhoneAuth", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "휴대폰 번호 인증")
    })
    @ResponseBody
    public RestResponse<KMCRVO> reqAuth(@Valid @RequestBody KMCRequestAuthSVO kmcRequestAuthSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);
        
        try {
            return kmcAuthService.phoneAuth(kmcRequestAuthSVO);
        }
        catch (Exception e) {
            throw new RestException("500", "오류가 발생했습니다.");
        }
    }
    
    
    /**
     * SMS 인증 번호 확인 및 결과 수싞페이지(데이터 암호화 및 통신)
     * @param kmcCheckAuthNumberSVO
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "SMS인증번호 검증", notes = "고객이 입력한 SMS인증번호를 검증합니다.")
    @RequestMapping(value = "/checkAuthNumber", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "SMS인증번호 검증")
    })
    @ResponseBody
    public RestResponse<KMCRVO> reqSmsCheck(@Valid @RequestBody KMCCheckAuthNumberSVO kmcCheckAuthNumberSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);
        
        try {
            return kmcAuthService.smsAuth(kmcCheckAuthNumberSVO);
        }
        catch (Exception e) {
            throw new RestException("500", "오류가 발생했습니다.");
        }

    }

    /**
     * 인증번호 재전송 요청 및 결과 수싞페이지(데이터 암호화 및 통신)
     * @param kmcReRequestAuthSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "SMS인증번호 재전송 요청", notes = "SMS인증번호를 재전송 합니다.")
    @RequestMapping(value = "/retryPhoneAuth", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "SMS인증번호 재전송")
    })
    @ResponseBody
    public RestResponse<KMCRVO> reqSmsRetry(@Valid @RequestBody KMCReRequestAuthSVO kmcReRequestAuthSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);
        
        try {
            return kmcAuthService.smsRetry(kmcReRequestAuthSVO);
        }
        catch (Exception e) {
            throw new RestException("500", "오류가 발생했습니다.");
        }

    }
}
