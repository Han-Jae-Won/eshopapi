package com.kth.nkshop.emtc.dsp.api.controller;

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
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionListResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionTargetSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.dsp.api.service.BasketPromotionService;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
@RestController
@RequestMapping("/api/promotion")
public class BasketPromotionApiController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(BasketPromotionApiController.class);
    
    @Autowired
    private MessageSource messageSource;
    
	@Autowired
    BasketPromotionService basketPromotionService;
	
	@ApiOperation(value = "장바구니 적용 프로모션 조회", notes = "장바구니 프로모션을 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getSimplePromotionForBasket", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = PromotionResponse.class)
    })
    public RestResponse<?> getApplyPromotionListForBasket(@Valid @RequestBody BasketPromotionTargetSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: {}", svo);
        checkValidation(bindingResult);

        BasketPromotionListResponse response = basketPromotionService.getApplySimplePromotionListForBasket(svo);

        if (response != null) {
            return new RestResponse<>(response, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
}
