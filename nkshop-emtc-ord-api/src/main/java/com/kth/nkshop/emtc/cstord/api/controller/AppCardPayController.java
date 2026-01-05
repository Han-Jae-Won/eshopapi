package com.kth.nkshop.emtc.cstord.api.controller;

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
import com.kth.nkshop.emtc.cstord.api.service.AppCardPayService;
import com.kth.nkshop.emtc.domain.appCard.AppCardListDetailRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListSVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@RequestMapping(value = "/api/appCardPay")
@Api(value = "/getCardList", description = "앱카드 결제")
public class AppCardPayController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(AlphaPayController.class);
	
	@Autowired
    private AppCardPayService appCardPayService;
	
    @Autowired
    private MessageSource messageSource;
	
	
	@ApiOperation(value = "간편결제 카드사, 기등록된 카드사 목록 조회 ", notes = "간편결제 카드사 목록 조회 ", response = List.class)
	@RequestMapping(value = "/getPayCardList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
		@ApiResponse(code = 200, message = "간편 결제 카드사 목록 조회", response = List.class)
	})
	@ResponseBody
	public RestResponse<?> getCardList(@Valid @RequestBody AppCardListSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);
		AppCardListRVO rvo = appCardPayService.getPayCardList(svo);
		
		if(rvo != null) {
			return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
		}else{
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
	}

	@ApiOperation(value = "앱카드 삭제", notes = "앱카드 삭제", response = List.class)
	@RequestMapping(value = "/deletePayCard", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
		@ApiResponse(code = 200, message = "앱카드 삭제", response = List.class)
	})
	@ResponseBody
	public RestResponse<?> deletePayCard(@Valid @RequestBody AppCardListSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);
		LOG.info(">>>>>>>>>>>>>>>>>앱카드삭제 param:{}", svo.toString());
		boolean result = appCardPayService.deletePayCard(svo);
		
		if(result) {
			return new RestResponse<>(HttpStatus.OK, messageSource);
		}else{
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
	}
}
