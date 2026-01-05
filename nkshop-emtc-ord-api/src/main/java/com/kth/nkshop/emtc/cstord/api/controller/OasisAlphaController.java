package com.kth.nkshop.emtc.cstord.api.controller;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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
import com.kth.nkshop.emtc.cstord.api.service.OasisAlphaService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.OasisAlphaLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.OasisAlphaLinkSVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaSVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@RequestMapping(value = "/api/oasisAlpha")
@Api(value = "/oasisAlpha", description = "오아이스알파 회원 연동")
public class OasisAlphaController extends DefaultAPIController{
	
	private static final Logger LOG = LoggerFactory.getLogger(MessageController.class);
    
    @Autowired
    private OasisAlphaService oasisAlphaService;
    
    /**
     *오아시스알파 회원 여부 조회
     * @param OasisAlphaSVO
     * @param BindingResult
     * @return OasisAlphaRVO
     * @throws RestException
     */
	@ApiOperation(value = "오아시스알파 회원 여부 조회", notes = "회원고유번호를 이용한 오아시스알파 회원 여부 조회를 조회합니다.")
    @RequestMapping(value = "/checkOasisAlphaJoinYn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "오아시스알파 연동 조회")
    })
    @ResponseBody
    public RestResponse<OasisAlphaRVO> checkOasisAlphaJoinYn(@Valid @RequestBody OasisAlphaSVO oasisAlphaSVO, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);

        OasisAlphaRVO oasisAlphaRVO = oasisAlphaService.checkOasisAlphaJoinYn(oasisAlphaSVO);
        RestResponse<OasisAlphaRVO> restResponse = new RestResponse<OasisAlphaRVO>();

        if(oasisAlphaRVO != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(oasisAlphaRVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("오아시스알파 연동 조회가 존재하지 않습니다.");
        }

        return restResponse;
    }

    /**
     *오아시스알파 연동 해제
     * @param OasisAlphaLinkSVO
     * @param BindingResult
     * @return OasisAlphaLinkRVO
     * @throws RestException
     */
    @ApiOperation(value = "오아시스알파 연동 해제", notes = "회원고유번호를 이용한 오아시스알파 연동 정보를 해제합니다.")
    @RequestMapping(value = "/deleteOasisAlphaLink", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "오아시스알파 연동 해제")
    })
    @ResponseBody
    public RestResponse<OasisAlphaLinkRVO> deleteOasisAlphaLink(@Valid @RequestBody OasisAlphaLinkSVO oasisAlphaLinkSVO, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);

        OasisAlphaLinkRVO oasisAlphaLinkRVO = oasisAlphaService.deleteOasisAlphaLink(oasisAlphaLinkSVO);
        RestResponse<OasisAlphaLinkRVO> restResponse = new RestResponse<OasisAlphaLinkRVO>();

        if(oasisAlphaLinkRVO != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(oasisAlphaLinkRVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("오아시스알파 연동 해제가 실패하였습니다.");
        }

        return restResponse;
    }
	
	@ApiOperation(value = "오아시스알파 로그인 연동", notes = "오아시스알파 로그인 연동", response = Boolean.class)
	@RequestMapping(value = "/joinOasisAlpha", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "오아시스알파 로그인 연동") })
	@ResponseBody
	public RestResponse<OasisAlphaLinkRVO> joinOasisAlpha(@Valid @RequestBody OasisAlphaLinkSVO oasisAlphaLinkSVO, BindingResult bindingResult) throws RestException {
		LOG.info(">>>>>>>>>>>>> joinOasisAlpha svo : ({})", oasisAlphaLinkSVO.toString());
		
		checkValidation(bindingResult);
		
		RestResponse<OasisAlphaLinkRVO> restResponse = new RestResponse<OasisAlphaLinkRVO>();
		
		if(oasisAlphaService.joinOasisAlpha(oasisAlphaLinkSVO)) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
		}else {
			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			restResponse.setResultMessage("처리되지 않았습니다.");
		}
		
		return restResponse;
	}
}
