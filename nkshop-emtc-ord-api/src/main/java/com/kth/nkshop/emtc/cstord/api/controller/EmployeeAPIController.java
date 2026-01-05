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
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.EmployeeService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindRVO;
import com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명]
 *
 * @author jojosale99
 * @since 2019.02.25.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.02.25.    jojosale99        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/api/employee")
@Api(value = "/employee", description = "임직원")
public class EmployeeAPIController extends DefaultAPIController{

    private static final Logger LOG = LoggerFactory.getLogger(MessageController.class);

    @Autowired
    private EmployeeService     emService;

    /**
     *
     * @param customerSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "임직원 인증처리", notes = "임직원 인증 처리합니다.")
    @RequestMapping(value = "/employeeAuth", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "임직원 인증처리")
    })
    @ResponseBody
    public RestResponse<?> employeeAuth(@Valid @RequestBody EmployeeFindSVO employeeFindSVO, BindingResult bindingResult) throws RestException{
        LOG.info("employeeAuthSVO: " + employeeFindSVO);

        checkValidation(bindingResult);

        if (emService.updateEmYn(employeeFindSVO)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }

    }

    /**
     *
     * @param customerSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "임직원 메일 중복 확인", notes = "임직원 메일 중복 확인합니다.")
    @RequestMapping(value = "/checkDupEmployee/{email}", method = RequestMethod.GET)
    @ApiResponses({
        @ApiResponse(code = 200, message = "임직원 메일 중복 확인")
    })
    @ResponseBody
    public RestResponse<EmployeeFindRVO> checkDupEmployee(@PathVariable(value="email") String email) throws RestException{

        if (StringUtils.isEmpty(email)) {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "이메일이 존재하지 않습니다.");
        }

        RestResponse<EmployeeFindRVO> restResponse = new RestResponse<EmployeeFindRVO>();
        EmployeeFindRVO     rvo     = emService.searchEmployeeEmail(email);


        if (rvo != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("중복된 임직원 이메일이 존재합니다.");
            restResponse.setData(rvo);
        } else {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("중복된 임직원 이메일이 존재하지 않습니다.");
        }

        return restResponse;
    }

    /**
     *
     * @param customerSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "임직원 중복가입 방어처리 API", notes = "임직원 중복가입 방어처리 API 입니다.")
    @RequestMapping(value = "/withdrawal", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "임직원 중복가입 방어처리 성공")
    })
    @ResponseBody
    public RestResponse<?> withdrawal(@Valid @RequestBody EmployeeFindSVO employeeFindSVO, BindingResult bindingResult) throws RestException{

        LOG.info("employeeAuthSVO: " + employeeFindSVO);

        checkValidation(bindingResult);

        if (emService.withdrawal(employeeFindSVO)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }

    }
}
