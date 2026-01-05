/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.impl.IniPayServiceImpl;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.inipay.AccountCheckRVO;
import com.kth.nkshop.emtc.domain.ord.inipay.AccountCheckSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.01.02    yhmoon76        최초작성
 *      </pre>
 * @since 2019.01.02
 */
@RestController
@RequestMapping(value = "/api/inipay")
@Api(value = "/api/inipay", description = "이니시스 결제 관련")
public class IniPayController extends DefaultAPIController {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(IniPayController.class);

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private IniPayServiceImpl iniPayService;


    @ApiOperation(value = "이니시스계좌실명인증", notes = "이니시스계좌실명인증을 조회 합니다.", response = AccountCheckRVO.class)
    @RequestMapping(value = "/accountCheck", method = {RequestMethod.POST}, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "이니시스계좌실명인증", response = AccountCheckRVO.class)
    })
    @ResponseBody
    public RestResponse<AccountCheckRVO> accountCheck(@Valid @RequestBody AccountCheckSVO accountCheckSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        RestResponse<AccountCheckRVO> restResponse = new RestResponse<>();
        AccountCheckRVO rvo = iniPayService.accountCheck(accountCheckSVO);
        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        }
    }
}
