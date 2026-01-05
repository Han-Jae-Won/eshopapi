package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.GiftiShowCallBackService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMessageSendCallBackSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping(value = "/api/giftishow/callBack")
@Api(value = "/api/giftishow/callBack", description = "기프티쇼CallBack수신")
public class GiftiShowCallBackController extends DefaultAPIController {

    private static final Logger LOG = LoggerFactory.getLogger(GiftiShowCallBackController.class);

    @Autowired
    GiftiShowCallBackService giftiShowCallBackService;

    @ApiOperation(value = "e쿠폰 MBS 발송 문자 수신 결과 리포트", notes = "e쿠폰 주문/발송 후 기프티쇼 MBS 시스템의 수신 결과 리포트 전송 API 요청을 처리합니다.", response = RestResponse.class)
    @RequestMapping(value = "/message/send/result", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "수신 결과 리포트 전송 API 처리 결과", response = RestResponse.class)
    })
    public RestResponse<Void> getMbsMessageSendReport(@Valid @RequestBody GiftiShowMessageSendCallBackSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        RestResponse<Void> restResponse = new RestResponse<>();

        try {
            restResponse = giftiShowCallBackService.getMbsMessageSendReport(svo);
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return restResponse;
    }
}
