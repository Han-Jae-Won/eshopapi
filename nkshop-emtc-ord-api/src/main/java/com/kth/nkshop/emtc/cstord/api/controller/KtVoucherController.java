package com.kth.nkshop.emtc.cstord.api.controller;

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
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emtc.cstord.api.service.KtVoucherService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerUseLmtRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerUseLmtSVO;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherRVO;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherSVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@RequestMapping(value = "/api/mypage/ktvoucher")
@Api(value = "/api/mypage/ktvoucher")
@ApiResponses({ @ApiResponse(code = 500, message = "서버에러", response = ErrorResponse.class) })
public class KtVoucherController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(KtVoucherController.class);

	@Autowired
	private MessageSource messageSource;

	@Autowired
	private KtVoucherService ktVoucherService;
	
	@ApiOperation(value = "알파포인트 인증 및 잔액조회", notes = "알파포인트 인증 및 잔액조회")
    @RequestMapping(value = "/voucherAuth", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "알파포인트 인증 및 잔액조회 성공")
    })
	@ResponseBody
    public RestResponse<KtVoucherRVO> voucherAuth(@Valid @RequestBody KtVoucherSVO svo, BindingResult bindingResult) throws RestException {
	    checkValidation(bindingResult);
	    LOG.info("svo: " + svo.toString());
	    // 조회 제한
	    CustomerUseLmtSVO useLmtSVO = new CustomerUseLmtSVO();
	    useLmtSVO.setUseLmtId(svo.getUseLmtId());
	    useLmtSVO.setUseLmtTpCd("11");
	    if ("005".equals(svo.getMdaTpCd())) {
 			CommonUtil.setMcSystemId(useLmtSVO);
 		} else {
 			CommonUtil.setEcSystemId(useLmtSVO);
 		}
	    CustomerUseLmtRVO useLmtRVO = ktVoucherService.customerUseLmtCheck(useLmtSVO);
	    if("1".equals(useLmtRVO.getUseLmtYn())) {
	    	KtVoucherRVO kRvo = new KtVoucherRVO();
	    	kRvo.setResultCd("001");
	    	kRvo.setSuccess(false);
	    	kRvo.setErrCdVal("E9011");	//사용제한
	    	kRvo.setErrRsnCmmt(useLmtRVO.getMessage());
	    	
	    	return new RestResponse<>(kRvo, HttpStatus.OK, messageSource);
	    }
	    
        KtVoucherRVO rvo =  ktVoucherService.voucherAuth(svo);
        
        if(null != rvo) {
        	if (!rvo.isSuccess()) {
        		if("E0002".equals(rvo.getErrCdVal()) || "E0005".equals(rvo.getErrCdVal())) {
        			//제한처리 입력
        			CustomerUseLmtRVO cuRVO = ktVoucherService.insertCustomerUseLmtCtl(useLmtSVO);
        			rvo.setErrRsnCmmt(cuRVO.getMessage());
        		} else {
        			ktVoucherService.ktVoucherAlertMessage(rvo);
        		}
        	} else {
        		ktVoucherService.updateCustomerReset(useLmtSVO);
        	}
        	return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }
	
	@ApiOperation(value = "알파포인트 전환", notes = "알파포인트 전환", response = KtVoucherSVO.class)
	@RequestMapping(value = "/payRequest", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "알파포인트 전환", response = KtVoucherSVO.class)})
	@ResponseBody
	public RestResponse<KtVoucherRVO> payRequest(@Valid @RequestBody KtVoucherSVO svo, BindingResult bindingResult) throws RestException {	
		checkValidation(bindingResult);
		LOG.info("svo: " + svo.toString());
		KtVoucherRVO rvo =  ktVoucherService.payRequest(svo);

		if(null != rvo) {
			if (!rvo.isSuccess()) {
        		if("E0002".equals(rvo.getErrCdVal()) || "E0005".equals(rvo.getErrCdVal())) {
        			rvo.setErrRsnCmmt("유효한 번호가 아닙니다.\n번호를 다시 확인해주세요.");
        		} else {
        			ktVoucherService.ktVoucherAlertMessage(rvo);
        		}
        	}
        	return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
	}

	@ApiOperation(value = "알파포인트 금액차감 취소 요청", notes = "알파포인트 금액차감 취소 요청", response = KtVoucherSVO.class)
	@RequestMapping(value = "/payCancel", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "알파포인트 금액차감 취소 요청", response = KtVoucherSVO.class)})
	@ResponseBody
	public RestResponse<KtVoucherRVO> payCancel(@Valid @RequestBody KtVoucherSVO svo, BindingResult bindingResult) throws RestException {
		checkValidation(bindingResult);
		LOG.info("svo: " + svo.toString());
		KtVoucherRVO rvo =  ktVoucherService.payCancel(svo);
		
        if(null != rvo) {
        	if (rvo.isSuccess()) {
        		if("E0002".equals(rvo.getErrCdVal()) || "E0005".equals(rvo.getErrCdVal())) {
        			rvo.setErrRsnCmmt("유효한 번호가 아닙니다.\n번호를 다시 확인해주세요.");
        		} else {
        			ktVoucherService.ktVoucherAlertMessage(rvo);
        		}
        	}
        	return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
	}
	
	@ApiOperation(value = "알파포인트 환불 요청", notes = "알파포인트 환불 요청", response = KtVoucherSVO.class)
	@RequestMapping(value = "/payRfn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "알파포인트 환불 요청", response = KtVoucherSVO.class)})
	@ResponseBody
	public RestResponse<KtVoucherRVO> payRfn(@Valid @RequestBody KtVoucherSVO svo, BindingResult bindingResult) throws RestException {
		checkValidation(bindingResult);
		if ("005".equals(svo.getMdaTpCd())) {
 			CommonUtil.setMcSystemId(svo);
 		} else {
 			CommonUtil.setEcSystemId(svo);
 		}
		LOG.info("svo: " + svo.toString());
		KtVoucherRVO rvo =  ktVoucherService.payRfn(svo);
		
        if(null != rvo) {
        	return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
	}
}
