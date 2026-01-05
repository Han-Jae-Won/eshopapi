package com.kth.nkshop.emtc.cstord.api.controller;

import java.util.List;

import javax.validation.Valid;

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
import com.kth.nkshop.emtc.cstord.api.service.CodeService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@RequestMapping(value = "/api/code")
@Api(value = "/api/code", description = "코드")
public class CodeController extends DefaultAPIController {
	@Autowired
	private CodeService codeService;
    
    @ApiOperation(value = "코드 조회", notes = "코드를 조회합니다.", response =CommCodeVO.class)
    @RequestMapping(value = "/getBoCode", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = CommCodeVO.class)
    })
    public RestResponse<List<CommCodeVO>> getBoCode(@Valid @RequestBody CommCodeVO commCodeVO, BindingResult bindingResult) throws RestException {

        checkValidation(bindingResult);
        
        List<CommCodeVO> rvoList = codeService.selectBOCodeInfo(commCodeVO);
        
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
    
}
