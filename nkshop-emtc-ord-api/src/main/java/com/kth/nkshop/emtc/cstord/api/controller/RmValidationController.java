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

import java.util.ArrayList;
import java.util.List;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import com.kth.nkshop.emtc.cstord.api.service.RmValidationService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationRVO;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationSVO;
import com.kth.nkshop.emtc.domain.ord.rm.SaveEcpnLimitVO;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
/**
 * 클래스에 대한 상세 설명
 *
 * @author xxxx팀 lenovo
 * @since 2025. 6. 11.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일             수정자     수정내용
 * ----------         ------   -------------------
 * 2025. 6. 11.      lenovo   최초 생성
 * </pre>
 */
@RestController
@RequestMapping(value = "/api/rm")
public class RmValidationController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(RmValidationController.class);
	
	@Autowired
    private MessageSource messageSource;
    
    @Autowired
    private RmValidationService rmValidationService;
    
    @ApiOperation(value = "RM검증", notes = "상품의RM을 검증한다.", response =Boolean.class)
    @RequestMapping(value = "/rmValidation", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<List<RmValidationRVO>> rmValidation(@Valid @RequestBody RmValidationSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        List<RmValidationRVO> list = new ArrayList<RmValidationRVO>();
        try {
        	list = rmValidationService.getRmValidationResult(svo);
            RestResponse<List<RmValidationRVO>> rst = new RestResponse<List<RmValidationRVO>>(HttpStatus.OK, messageSource);
            
            if (list != null && list.size() > 0) {
            	rst.setData(list);
            }
            return rst;
        } catch (RestException re) {
        	RestResponse<List<RmValidationRVO>> rst = new RestResponse<List<RmValidationRVO>>();
        	rst.setResultCode(HttpStatus.NOT_FOUND.toString());
        	rst.setResultMessage(re.getMessage());
        	return rst;
        }
    }
    
    @ApiOperation(value = "계정당구매제한일자입력", notes = "상품의RM을 검증을 위해 계정당구매제한 일자를 저장한다.", response =Boolean.class)
    @RequestMapping(value = "/insertAccntEcpnPrchLmtX", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<List<RmValidationRVO>> insertAccntEcpnPrchLmtX(@Valid @RequestBody SaveEcpnLimitVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        try {
        	rmValidationService.insertAccntEcpnPrchLmtX(svo);
            RestResponse<List<RmValidationRVO>> rst = new RestResponse<List<RmValidationRVO>>(HttpStatus.OK, messageSource);
            
            return rst;
        } catch (RestException re) {
        	RestResponse<List<RmValidationRVO>> rst = new RestResponse<List<RmValidationRVO>>();
        	rst.setResultCode(HttpStatus.NOT_FOUND.toString());
        	rst.setResultMessage(re.getMessage());
        	return rst;
        }
    }
    
    @ApiOperation(value = "동일번호구매제한일자입력", notes = "상품의RM을 검증을 위해 동일번호당구매제한 일자를 저장한다.", response =Boolean.class)
    @RequestMapping(value = "/insertMblEcpnPrchLmtX", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<List<RmValidationRVO>> insertMblEcpnPrchLmtX(@Valid @RequestBody SaveEcpnLimitVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        try {
        	rmValidationService.insertMblEcpnPrchLmtX(svo);
            RestResponse<List<RmValidationRVO>> rst = new RestResponse<List<RmValidationRVO>>(HttpStatus.OK, messageSource);
            
            return rst;
        } catch (RestException re) {
        	RestResponse<List<RmValidationRVO>> rst = new RestResponse<List<RmValidationRVO>>();
        	rst.setResultCode(HttpStatus.NOT_FOUND.toString());
        	rst.setResultMessage(re.getMessage());
        	return rst;
        }
    }
}
