package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.CustomerService;
import com.kth.nkshop.emtc.cstord.api.service.GiftiShowCancelPayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPayCancelSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftishowCancelPaymentSVO;
import groovy.util.logging.Slf4j;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping(value = "/api/giftishow/pay")
@Api(value = "/api/giftishow/pay", description = "기프티쇼 닷컴 결제 취소 수신 처리")
public class GiftiShowCancelPayController extends DefaultAPIController {

    private static final Logger LOG = LoggerFactory.getLogger(GiftiShowCancelPayController.class);

    @Autowired
    private GiftiShowCancelPayService giftiShowCancelPayService;

    @Autowired
    private CustomerService customerService;

    @ApiOperation(value = "기프티쇼닷컴 결제 취소 수신 처리", notes = "기프티쇼닷컴 결제 취소를 수신하여 주문 상태 업데이트 및 취소 이력을 생성합니다.",  response = RestResponse.class)
    @RequestMapping(value = "/cancel", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼닷컴 결제 취소 수신 정상 처리 여부", response = RestResponse.class)
    })
    public RestResponse<Void> cancelPayGiftishow(@Valid @RequestBody GiftiShowPayCancelSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        RestResponse<Void> restResponse = new RestResponse<>();

        try {
            restResponse = giftiShowCancelPayService.getCancelPayGiftishow(svo);
            LOG.info(restResponse.toString());
        } catch (Exception e) {
            LOG.error(e.getMessage(), e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return restResponse;
    }

    @ApiOperation(value = "기프티쇼 닷컴 결제 취소 요청", notes = "기프티쇼 닷컴 결제 취소 요청합니다.", response = Map.class)
    @RequestMapping(value = "/sendCancel", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "요청성공", response = Map.class)
    })
    @ResponseBody
    public RestResponse<Void> sendCancel(@Valid @RequestBody GiftishowCancelPaymentSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException{
        LOG.info("GiftiShowCancelPayController sendCancel svo : " + svo);

        checkValidation(bindingResult);

        String dlgCstId = customerService.searchDlgCstIdByCstId(svo.getCstId());
        svo.setDigCstId(dlgCstId);

        RestResponse<Void> restResponse = new RestResponse<>();

        try {
            restResponse = giftiShowCancelPayService.sendCancelPayGiftishow(svo);
            LOG.info(restResponse.toString());
        } catch (Exception e) {
            LOG.error(e.getMessage(), e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return restResponse;
    }
}
