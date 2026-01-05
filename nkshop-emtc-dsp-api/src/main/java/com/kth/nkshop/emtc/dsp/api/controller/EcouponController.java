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
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.ecoupon.EcouponRVO;
import com.kth.nkshop.emtc.domain.dsp.ecoupon.EcouponSVO;
import com.kth.nkshop.emtc.dsp.api.service.EcouponService;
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
    EcouponService eCouponService;
    
    @ApiOperation(value = "E쿠폰 상품조회", notes = "E쿠폰 상품을 조회합니다.")
    @RequestMapping(value = "/getEcouponList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "단축url 생성")
    })
    @ResponseBody
    public RestResponse<List<EcouponRVO>> getEcouponList(@Valid @RequestBody EcouponSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);
        
        List<EcouponRVO> rvoList = eCouponService.getEcouponList(svo);
        
        if(null != rvoList && rvoList.size() > 0) {
            return new RestResponse<>(rvoList, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "E쿠폰 판매상태 조회", notes = "E쿠폰 판매상태를 조회합니다.")
    @RequestMapping(value = "/checkEcouponSaleState", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "E쿠폰 판매상태 조회")
    })
    @ResponseBody
    public RestResponse<?> checkEcouponSaleState(@Valid @RequestBody EcouponSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);
        
        if(eCouponService.checkEcouponSaleState(svo)) {
            return new RestResponse<>(HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
}
