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

import javax.validation.Valid;

import com.kth.nkshop.emtc.cstord.api.service.impl.OrderPayEcouponServiceImpl;
import com.kth.nkshop.emtc.domain.common.MhowsResult;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.SaveECouponLogSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.*;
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
import com.kth.nkshop.emtc.cstord.api.service.EcouponService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 1. 22.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 22.    JoHyunChul        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/api/ecoupon")
@Api(value = "/ecoupon")
public class EcouponController extends DefaultAPIController {
    private static final Logger LOG = LoggerFactory.getLogger(EcouponController.class);
    
    @Autowired
    private MessageSource messageSource;
    
    @Autowired
    private EcouponService eCouponService;

    @Autowired
    private OrderPayEcouponServiceImpl orderPayEcouponService;
    
    @ApiOperation(value = "E쿠폰 사용자인증", notes = "사용자의 MMS 수신가능 여부 체크.")
    @RequestMapping(value = "/authUser", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "E쿠폰 사용자인증")
    })
    @ResponseBody
    public RestResponse<?> authUser(@Valid @RequestBody AuthUserSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);
        
        if(eCouponService.authUser(svo)) {
            return new RestResponse<>(HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "E쿠폰 전송요청", notes = "E쿠폰 전송요청을 한다.")
    @RequestMapping(value = "/requestEcoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "E쿠폰 전송요청")
    })
    @ResponseBody
    public RestResponse<MhowsRequestResponse> requestEcoupon(@Valid @RequestBody RequestEcouponSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);
        
        MhowsRequestResponse rvo = eCouponService.requestEcoupon(svo);
        
        if(null != rvo) {
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "E쿠폰 재전송요청", notes = "E쿠폰 재전송요청을 한다.")
    @RequestMapping(value = "/resendEcoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "E쿠폰 재전송요청")
    })
    @ResponseBody
    public RestResponse<?> resendEcoupon(@Valid @RequestBody ResendEcouponSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);
        
        return eCouponService.resendEcoupon(svo);
    }
    
    @ApiOperation(value = "E쿠폰 상태조회", notes = "E쿠폰 상태를 조회한다.")
    @RequestMapping(value = "/getEcouponStatus", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "E쿠폰 상태조회")
    })
    @ResponseBody
    public RestResponse<?> getEcouponStatus(@Valid @RequestBody EcouponStatusSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);
        
        return eCouponService.getEcouponStatus(svo);
    }
    
    @ApiOperation(value = "E쿠폰 취소요청", notes = "E쿠폰 취소요청을 한다.")
    @RequestMapping(value = "/cancelEcoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "E쿠폰 취소요청")
    })
    @ResponseBody
    public RestResponse<?> cancelEcoupon(@Valid @RequestBody EcouponCancelSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);
        
        return eCouponService.cancelEcoupon(svo);
    }

    @ApiOperation(value = "E쿠폰 발송 요청 로그 연동", notes = "E쿠폰 발송 요청 로그를 등록 한다.")
    @RequestMapping(value = "/setECouponSendHistory", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "E쿠폰 발송 요청 로그 연동")
    })
    public void setECouponSendHistory(@Valid @RequestBody SaveECouponLogSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);

        orderPayEcouponService.setECouponSendHistory(svo);
    }

    @ApiOperation(value = "결제정보전달", notes = "결제정보전달(해당 업체가 결제 후 결제된 정보를 전달하기 위한 API)")
    @RequestMapping(value = "/regPayCdet", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결제정보전달(해당 업체가 결제 후 결제된 정보를 전달하기 위한 API)")
    })
    @ResponseBody
    public RestResponse<?> regPayCdet(@Valid @RequestBody RegPayCdetSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);

        MhowsResult resultVo = eCouponService.regPayCdet(svo);

        if(resultVo != null) {
            return new RestResponse<>(resultVo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }

    @ApiOperation(value = "결제취소정보전달", notes = "결제취소정보전달(해당 업체가 결제 취소 후 결제 취소된 정보를 전달하기 위한 API)")
    @RequestMapping(value = "/cancelPayCdet", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결제취소정보전달(해당 업체가 결제 취소 후 결제 취소된 정보를 전달하기 위한 API)")
    })
    @ResponseBody
    public RestResponse<?> cancelPayCdet(@Valid @RequestBody CancelPayCdetSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);
        MhowsResult resultVo = eCouponService.cancelPayCdet(svo);

        if(resultVo != null) {
            return new RestResponse<>(resultVo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
}
