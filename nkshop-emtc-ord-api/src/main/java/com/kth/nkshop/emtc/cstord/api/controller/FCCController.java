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
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.FCCService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.FCCRVO;
import com.kth.nkshop.emtc.domain.cst.customer.FCCSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2019. 1. 17.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 17.    pecman        최초작성
 *      </pre>
 */
@RestController
@RequestMapping(value = "/cust/fccCheck")
@Api(value = "/cust/fccCheck", description = "callgate 휴대폰 정보 요청")
public class FCCController extends DefaultAPIController {

    
    @Autowired
    private MessageSource messageSource;
    
    @Autowired
    FCCService fCCService;
    
    /**
     * 
     * @param fccSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "휴대폰번호 인증", notes = "고객의 휴대폰 번호를 인증합니다.")
    @RequestMapping(value = "/checkNumber", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "휴대폰 번호 인증")
    })
    @ResponseBody
    public RestResponse<FCCRVO> checkNumber(@Valid @RequestBody FCCSVO fccSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);
        
        FCCRVO fccRVO = new FCCRVO();
        
        try {
            fccRVO = fCCService.inquiry(fccSVO);
            RestResponse<FCCRVO> restResponse = new RestResponse<FCCRVO>(HttpStatus.OK, messageSource);
            restResponse.setData(fccRVO);
            
            return restResponse;
        }
        catch (Exception e) {
            throw new RestException("500", "오류가 발생했습니다.");
        }
    }
    
}
