package com.kth.nkshop.emtc.cstord.api.controller;

import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.alphaPay.*;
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
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.MypageAlphaPayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@RequestMapping(value = "/api/mypage/pay")
@Api(value = "/api/mypage/pay")
@ApiResponses({ @ApiResponse(code = 500, message = "서버에러", response = ErrorResponse.class) })
public class MypageAlphaPayController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(MypageAlphaPayController.class);

	@Autowired
	private MessageSource messageSource;

	@Autowired
	private MypageAlphaPayService alphaPayService;
	
	@ApiOperation(value = "알파페이 회원정보 확인", notes = "알파페이 회원정보 확인")
    @RequestMapping(value = "/searchAlphaPayUserInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "알파페이 회원정보 확인 성공", response = AlphaPayCustomerInfoRVO.class)
    })
	@ResponseBody
    public RestResponse<AlphaPayCustomerInfoRVO> searchAlphaPayUserInfo(@Valid @RequestBody AlphaPaySchMemSVO svo, BindingResult bindingResult) throws RestException {
	    checkValidation(bindingResult);
	    LOG.info("svo: " + svo.toString());
	    AlphaPayCustomerInfoRVO rvo =  alphaPayService.searchAlphaPayUserInfo(svo);

		if(null != rvo) {
			return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }
	
	@ApiOperation(value = "알파페이 결제관리 수정", notes = "알파페이 결제관리 수정")
    @RequestMapping(value = "/saveAlphaPayCtl", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "알파페이 결제관리 수정 성공", response = Boolean.class)
    })
	@ResponseBody
    public RestResponse<?> saveAlphaPayCtl(@Valid @RequestBody AlphaPayCtlSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        try {
        	if (alphaPayService.updateAlphaPayCtl(svo)) {
        		return new RestResponse<>(HttpStatus.OK, messageSource);
        	}
        }
        catch (RestException re) {
        	RestResponse<?> rst = new RestResponse<>();
        	rst.setResultCode(HttpStatus.NOT_FOUND.toString());
        	rst.setResultMessage(re.getMessage());
        	return rst;
        }
        return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    }
	
	@ApiOperation(value = "알파페이 결제수단 리스트 조회", notes = "알파페이 결제수단 리스트 조회", response = AlphaPayPayinfosSVO.class)
	@RequestMapping(value = "/searchPayInfos", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "알파페이 결제수단 리스트 조회", response = AlphaPayPayinfosRVO.class)})
	@ResponseBody
	public RestResponse<AlphaPayPayinfosRVO> searchPayInfos(@Valid @RequestBody AlphaPayPayinfosSVO svo, BindingResult bindingResult) throws RestException {	
		checkValidation(bindingResult);
		LOG.info("svo: " + svo.toString());
		AlphaPayPayinfosRVO rvo =  alphaPayService.searchPayInfos(svo);

		if(null != rvo) {
			return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
	}
	
	@ApiOperation(value = "알파페이 회원 서비스 해지", notes = "알파페이 회원 서비스 해지", response = AlphaPaySchMemSVO.class)
	@RequestMapping(value = "/withdrawal", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "알파페이 회원 서비스 해지", response = AlphaPaySchMemRVO.class)})
	@ResponseBody
	public RestResponse<?> withdrawal(@Valid @RequestBody AlphaPayCtlSVO svo, BindingResult bindingResult) throws RestException {	
		checkValidation(bindingResult);
        LOG.info("svo: " + svo.toString());
        
        try {
        	if (alphaPayService.withdrawal(svo)) {
        		return new RestResponse<>(HttpStatus.OK, messageSource);
        	}
        }
        catch (RestException re) {
        	RestResponse<?> rst = new RestResponse<>();
        	rst.setResultCode(HttpStatus.NOT_FOUND.toString());
        	rst.setResultMessage(re.getMessage());
        	return rst;
        }
        return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
	}
	
	@ApiOperation(value = "알파페이 결제정보 삭제", notes = "알파페이 결제정보 삭제", response = AlphaPayBaseSVO.class)
    @RequestMapping(value = "/delPayInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "알파페이 결제정보 삭제", response = AlphaPayBaseRVO.class)})
    @ResponseBody
    public RestResponse<?> delPayInfo(@Valid @RequestBody AlphaPayCtlSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        LOG.info("svo: " + svo.toString());
        
        try {
        	if (alphaPayService.delPayInfo(svo)) {
        		return new RestResponse<>(HttpStatus.OK, messageSource);
        	}
        }
        catch (RestException re) {
        	RestResponse<?> rst = new RestResponse<>();
        	rst.setResultCode(HttpStatus.NOT_FOUND.toString());
        	rst.setResultMessage(re.getMessage());
        	return rst;
        }
        return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    }
    
    @ApiOperation(value = "알파페이 결제 승인 요청", notes = "알파페이 결제 승인 요청", response = AlphaPayPayReqApplSVO.class)
    @RequestMapping(value = "/payReqAppl", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "알파페이 결제 승인 요청", response = AlphaPayPayReqApplRVO.class)})
    @ResponseBody
    public RestResponse<AlphaPayPayReqApplRVO> payReqAppl(@Valid @RequestBody AlphaPayPayReqApplSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        LOG.info("svo: " + svo.toString());
        AlphaPayPayReqApplRVO rvo =  alphaPayService.payReqAppl(svo);

        if(null != rvo) {
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "알파페이 주 결제수단 설정", notes = "알파페이 주 결제수단 설정", response = AlphaPayPayReqApplSVO.class)
    @RequestMapping(value = "/setReqPay", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "알파페이 주 결제수단 설정", response = AlphaPayPayReqApplRVO.class)})
    @ResponseBody
    public RestResponse<?> setReqPay(@Valid @RequestBody AlphaPayMajSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        LOG.info("svo: " + svo.toString());

        try {
        	if (alphaPayService.setReqPay(svo)) {
        		return new RestResponse<>(HttpStatus.OK, messageSource);
        	}
        }
        catch (RestException re) {
        	RestResponse<?> rst = new RestResponse<>();
        	rst.setResultCode(HttpStatus.NOT_FOUND.toString());
        	rst.setResultMessage(re.getMessage());
        	return rst;
        }
        return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    }
    
    @ApiOperation(value = "알파페이 결제관리 등록", notes = "알파페이 결제관리 등록")
    @RequestMapping(value = "/regAlphaPayCtl", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "알파페이 결제관리 등록 성공", response = Boolean.class)
    })
	@ResponseBody
    public RestResponse<?> regAlphaPayCtl(@Valid @RequestBody AlphaPayCtlSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        try {
        	if (alphaPayService.insertAlphaPayCtl(svo)) {
        		return new RestResponse<>(HttpStatus.OK, messageSource);
        	}
        }
        catch (RestException re) {
        	RestResponse<?> rst = new RestResponse<>();
        	rst.setResultCode(HttpStatus.NOT_FOUND.toString());
        	rst.setResultMessage(re.getMessage());
        	return rst;
        }
        return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    }

    /* BrandPay */

    // 알파페이 가입 여부 확인
    @ApiOperation(value = "알파페이 가입 여부 확인", notes = "알파페이 가입 여부 확인", response = AlphaPayCstCtlVO.class)
    @RequestMapping(value = "/alphaPayUserInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "알파페이 가입 여부 확인", response = AlphaPayCstCtlVO.class)
    })
    @ResponseBody
    public RestResponse<AlphaPayCstCtlVO> selectAlphaPayUserInfo(@Valid @RequestBody AlphaPayCstCtlVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        AlphaPayCstCtlVO rvo = alphaPayService.selectAlphaPayUserInfo(svo);
        RestResponse<AlphaPayCstCtlVO> restResponse = new RestResponse<>();

        if(null != rvo) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvo);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }

        return restResponse;
    }

}
