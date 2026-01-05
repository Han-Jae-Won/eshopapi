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
package com.kth.nkshop.emc.cstord.web.controller.api;

import javax.validation.Valid;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.cstord.web.service.DeliveryFeeService;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoSVO;

/**
 * 배송비 API Controller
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
@RestController("OrdDeliveryFeeAPIController")
@RequestMapping(value = "/web/api/deliveryFee")
@Api(value = "/api/deliveryFee", description = "배송비")
public class DeliveryFeeAPIController extends DefaultAPIController {

    @Autowired
    private DeliveryFeeService deliveryFeeService;

    @ApiOperation(value = "배송비 정책 상세조회", notes = "상품의 배송비 정책을 상세조회 합니다.", response = DeliveryFeeInfoRVO.class)
    @RequestMapping(value = "/findDeliveryFeeInfo")
    @ApiResponses({
            @ApiResponse(code = 200, message = "배송비 정책 조회", response = DeliveryFeeInfoRVO.class)
    })
    @ResponseBody
    public DeliveryFeeInfoRVO findDeliveryFeeInfo(@Valid @RequestBody DeliveryFeeInfoSVO deliveryFeeInfoSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        return deliveryFeeService.findDeliveryFeeInfo(deliveryFeeInfoSVO);
    }
    
}
