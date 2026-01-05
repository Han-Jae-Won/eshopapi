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
import com.kth.nkshop.emtc.cstord.api.service.MailService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mail.MailRVO;
import com.kth.nkshop.emtc.domain.cst.mail.MailSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2019. 1. 28.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 28.    pecman        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/api/mail")
@Api(value = "/mail", description = "메일발송")
public class MailController extends DefaultAPIController{

    @Autowired
    MailService mailService;
    
    @Autowired
    private MessageSource messageSource;
    
    /**
     * 메일발송 API
     * @param mailSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "메일발송", notes = "고객에게 메일을 발송합니다.")
    @RequestMapping(value = "/sendMail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "메일발송")
    })
    @ResponseBody
    public RestResponse<MailRVO> sendMail(@Valid @RequestBody MailSVO<?> mailSVO, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);
        
        RestResponse<MailRVO> restResponse = new RestResponse<MailRVO>(HttpStatus.OK, messageSource);
        MailRVO mailRVO = mailService.sendMail(mailSVO);
        restResponse.setData(mailRVO);
        
        return restResponse;
    }
}
