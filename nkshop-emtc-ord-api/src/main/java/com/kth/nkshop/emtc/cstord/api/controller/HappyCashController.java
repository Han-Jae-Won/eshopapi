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

import java.util.List;
import javax.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.HappyCashService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashBalanceRVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashBalanceSVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashCancelNetRVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashCancelNetSVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashCancelRVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashCancelSVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashHistoryRVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashHistorySVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashInfoRVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashInfoSVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashPaymentRVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashPaymentSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 1. 24.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 24.    JoHyunChul        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/api/happycash")
@Api(value = "/happycash")
public class HappyCashController extends DefaultAPIController {
    private static final Logger LOG = LoggerFactory.getLogger(HappyCashController.class);
    
    @Autowired
    private HappyCashService happyCashService;
    
    @ApiOperation(value = "해피캐시 잔액조회", notes = "해피캐시 잔액을 조회한다.")
    @RequestMapping(value = "/balance", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "해피캐시 잔액조회")
    })
    public RestResponse<HappyCashBalanceRVO> balance(@Valid @RequestBody HappyCashBalanceSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);
        
        return happyCashService.balance(svo);
    }
    
    @ApiOperation(value = "해피캐시 결제", notes = "해피캐시 결제요청을 한다.")
    @RequestMapping(value = "/payment", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "해피캐시 결제")
    })
    public RestResponse<HappyCashPaymentRVO> payment(@Valid @RequestBody HappyCashPaymentSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);
        
        return  happyCashService.payment(svo);
    }
    
    @ApiOperation(value = "해피캐시 결제취소", notes = "해피캐시 결제취소를 요청한다.")
    @RequestMapping(value = "/cancel", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "해피캐시 결제취소")
    })
    public RestResponse<HappyCashCancelRVO> cancel(@Valid @RequestBody HappyCashCancelSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);
        
        return happyCashService.cancel(svo);
    }
    
    @ApiOperation(value = "해피캐시 결제 망취소", notes = "해피캐시 결제 망취소를 요청한다.")
    @RequestMapping(value = "/cancelNet", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "해피캐시 결제 망취소")
    })
    public RestResponse<HappyCashCancelNetRVO> cancelNet(@Valid @RequestBody HappyCashCancelNetSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);
        
        return happyCashService.cancelNet(svo);
    }
    
    @ApiOperation(value = "해피캐시 결제정보 조회", notes = "해피캐시 결제정보를 조회한다.")
    @RequestMapping(value = "/info", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "해피캐시 결제정보 조회")
    })
    public RestResponse<HappyCashInfoRVO> info(@Valid @RequestBody HappyCashInfoSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);
        return happyCashService.info(svo);
    }
    
    @ApiOperation(value = "해피캐시 결제이력 조회", notes = "해피캐시 결제이력을 조회한다.")
    @RequestMapping(value = "/histories", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "해피캐시 결제이력 조회")
    })
    public RestResponse<List<HappyCashHistoryRVO>> histories(@Valid @RequestBody HappyCashHistorySVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);
        
        return happyCashService.histories(svo);
    }
}
