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

import java.util.List;
import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.common.DisplayTopDrawRVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.common.TooltipRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.dsp.api.service.CodeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2019. 4. 9.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 4. 9.    pecman        최초작성
 *      </pre>
 */

@RestController
@RequestMapping("/api/code")
@Api(value = "/code", description = "코드")
public class CodeController extends DefaultAPIController{

    @Autowired
    CodeService codeService;
    
    @ApiOperation(value = "코드 조회", notes = "코드를 조회합니다.", response =CommCodeVO.class)
    @RequestMapping(value = "/getCode", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = CommCodeVO.class)
    })
    public RestResponse<List<CommCodeVO>> getCode(@Valid @RequestBody CommCodeVO commCodeVO, BindingResult bindingResult) throws RestException {

        checkValidation(bindingResult);
        
        List<CommCodeVO> rvoList = codeService.getCodeInfo(commCodeVO);
        RestResponse<List<CommCodeVO>> restResponse = new RestResponse<>();
        
        if(rvoList != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvoList);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("코드정보가 존재하지 않습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "기타 코드 조회", notes = "기타 코드를 조회합니다.", response =CommCodeVO.class)
    @RequestMapping(value = "/getBOCode", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = CommCodeVO.class)
    })
    public RestResponse<List<CommCodeVO>> getBOCode(@Valid @RequestBody CommCodeVO commCodeVO, BindingResult bindingResult) throws RestException {

        checkValidation(bindingResult);
        
        List<CommCodeVO> rvoList = codeService.getBOCodeInfo(commCodeVO);
        RestResponse<List<CommCodeVO>> restResponse = new RestResponse<>();
        
        if(rvoList != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvoList);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("코드정보가 존재하지 않습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "툴팁 조회", notes = "툴팁을 조회합니다.", response =CommCodeVO.class)
    @RequestMapping(value = "/getTooltip", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = CommCodeVO.class)
    })
    public RestResponse<List<TooltipRVO>> getTooltip(@Valid @RequestBody TooltipRVO tooltipRVO, BindingResult bindingResult) throws RestException {

        checkValidation(bindingResult);
        
        List<TooltipRVO> rvoList = codeService.getTooltip(tooltipRVO);
        RestResponse<List<TooltipRVO>> restResponse = new RestResponse<>();
        
        if(rvoList != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvoList);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("코드정보가 존재하지 않습니다.");
        }
        
        return restResponse;
    }


    @ApiOperation(value = "헤더 및 GNB 로고 및 색상 정보 조회", notes = "코드를 조회합니다.", response =CommCodeVO.class)
    @RequestMapping(value = "/getTopDrawInfo", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = CommCodeVO.class)
    })
    public RestResponse<DisplayTopDrawRVO> getTopDrawInfo() throws RestException {

        DisplayTopDrawRVO topDrawRVO = codeService.getTopDrawInfo();
        RestResponse<DisplayTopDrawRVO> restResponse = new RestResponse<>();

        if(topDrawRVO != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(topDrawRVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("코드정보가 존재하지 않습니다.");
        }

        return restResponse;
    }

}
