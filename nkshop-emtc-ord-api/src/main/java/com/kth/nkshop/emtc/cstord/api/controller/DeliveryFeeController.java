/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.impl.DeliveryFeeServiceImpl;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.basket.BasketConditionSetRVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

/**
 * [class 설명] 
 *
 * @author yhmoon76
 * @since 2019.03.07
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.07    yhmoon76        최초작성
 *      </pre>
 */
@RestController
@RequestMapping(value = "/api/deliveryFee")
@Api(value = "/api/deliveryFee", description = "배송비")
public class DeliveryFeeController extends DefaultAPIController {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(DeliveryFeeController.class);



    @Autowired
    private MessageSource messageSource;

    @Autowired
    private DeliveryFeeServiceImpl deliveryFeeService;


    /**
     * 상품 배송비 정책 조회
     *
     * @param deliveryFeeInfoSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "배송비 정책 상세조회", notes = "상품의 배송비 정책을 상세조회 합니다.", response = DeliveryFeeInfoRVO.class)
    @RequestMapping(value = "/deliveryFeeInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "배송비 정책 조회", response = DeliveryFeeInfoRVO.class)
    })
    @ResponseBody
    public RestResponse<DeliveryFeeInfoRVO> deliveryFeeInfo(@Valid @RequestBody DeliveryFeeInfoSVO deliveryFeeInfoSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        DeliveryFeeInfoRVO rvos = deliveryFeeService.selectDeliveryFeeInfo(deliveryFeeInfoSVO);
        if (rvos == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvos, HttpStatus.OK, messageSource);
        }
    }

    /**
     * 상품 배송비 정책 조회 (리스트)
     *
     * @param deliveryFeeInfoSVOList
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "배송비 정책 상세조회(리스트)", notes = "상품의 배송비 정책을 상세조회 합니다.(리스트)", response = DeliveryFeeInfoRVO.class)
    @RequestMapping(value = "/deliveryFeeInfoList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "배송비 정책 조회", response = DeliveryFeeInfoRVO.class)
    })
    @ResponseBody
    public RestResponse<List<DeliveryFeeInfoRVO>> deliveryFeeInfoList(@Valid @RequestBody List<DeliveryFeeInfoSVO> deliveryFeeInfoSVOList, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        List<DeliveryFeeInfoRVO> rvos = deliveryFeeService.selectDeliveryFeeInfoList(deliveryFeeInfoSVOList);
        if (rvos == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvos, HttpStatus.OK, messageSource);
        }
    }


    /**
     * 배송지별 전체배송비 정책 조회
     *
     * @param deliveryFeeSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "배송지별 전체배송비 정책 조회", notes = "상품의 배송지별 전체배송비 정책을 조회 합니다.", response = DeliveryFeeInfoRVO.class)
    @RequestMapping(value = "/findDeliveryFeeSumList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "배송비 정책 조회", response = DeliveryFeeInfoRVO.class)
    })
    @ResponseBody
    public RestResponse<DeliverFeeSumRVO> findDeliveryFeeSumList(@Valid @RequestBody List<DeliveryFeeSVO> deliveryFeeSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        DeliverFeeSumRVO rvos = deliveryFeeService.findDeliveryFeeSumList(deliveryFeeSVO);
        if (rvos == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvos, HttpStatus.OK, messageSource);
        }
    }


    /**
     * 상품 배송비 정책 조회
     *
     * @param deliveryFeeSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "배송비 정책 조회", notes = "상품의 배송비 정책을 조회 합니다.", response = DeliveryFeeRVO[].class)
    @RequestMapping(value = "/findDeliveryFeeList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "배송비 정책 조회", response = DeliveryFeeRVO[].class)
    })
    @ResponseBody
    public RestResponse<List<DeliveryFeeRVO>> findDeliveryFeeList(@Valid @RequestBody DeliveryFeeSVO deliveryFeeSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        List<DeliveryFeeRVO> rvos = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO);
        if (rvos == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvos, HttpStatus.OK, messageSource);
        }
    }
}
