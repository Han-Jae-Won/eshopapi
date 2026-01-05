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

import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.service.DeliveryAddressService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 2. 7.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 2. 7.    JoHyunChul        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/api/dlvaddr")
@Api(value = "/dlvaddr")
public class DeliveryAddressController extends DefaultAPIController {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(DeliveryAddressController.class);
    
    @Autowired
    private MessageSource messageSource;
    
    @Autowired
    private DeliveryAddressService deliveryAddressService;
    
    /**
     * @param zipcode 우편번호
     * @param bindingResult
     * @return
     * 10 : 일반
     * 20 : 도서/산간
     * 30 : 제주
     * @throws RestException
     */
    @ApiOperation(value = "배송지역구분코드 조회", notes = "우편번호의 배송지역구분코드값을 조회한다.")
    @RequestMapping(value = "/getDeliveryAreaType/{zipcode}", method = RequestMethod.GET)
    @ApiResponses({
            @ApiResponse(code = 200, message = "배송지역구분코드 조회")
    })
    public RestResponse<String> getDeliveryAreaType(@PathVariable(value="zipcode") String zipcode) throws RestException {
        LOG.debug("zipcode : {}", zipcode);
        
        if(!Pattern.matches("^[0-9]{5,6}", zipcode)) {
            throw new RestException(HttpStatus.BAD_REQUEST, "우편번호은(는) 5자리 이상 6자리 이하의 숫자입니다.");
        }
        
        String deliveryTypeCode = deliveryAddressService.getDeliveryAreaType(zipcode);

        if(StringUtil.isNotEmpty(deliveryTypeCode)) {
            return new RestResponse<>(deliveryTypeCode, HttpStatus.OK, messageSource);
        }else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        
    }
}
