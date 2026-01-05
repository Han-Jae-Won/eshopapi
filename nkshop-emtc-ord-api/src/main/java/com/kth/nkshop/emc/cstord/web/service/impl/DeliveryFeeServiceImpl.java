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
package com.kth.nkshop.emc.cstord.web.service.impl;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.DeliveryFeeService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import java.util.ArrayList;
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
@Service("OrdDeliveryFeeServiceImpl")
public class DeliveryFeeServiceImpl implements DeliveryFeeService {
    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    private static final ObjectMapper objectMapper = new ObjectMapper()
            .setSerializationInclusion(JsonInclude.Include.NON_NULL).configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Override
    public DeliveryFeeInfoRVO findDeliveryFeeInfo(DeliveryFeeInfoSVO deliveryFeeInfoSVO) throws RestException {
        DeliveryFeeInfoRVO deliveryFeeInfoRVO = null;

        try {
            RestResponse<DeliveryFeeInfoRVO> restResponse = ((ResponseEntity<RestResponse<DeliveryFeeInfoRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/deliveryFee/deliveryFeeInfo", deliveryFeeInfoSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                deliveryFeeInfoRVO = objectMapper.convertValue(restResponse.getData(), DeliveryFeeInfoRVO.class);
            }else if (HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                throw new RestException(HttpStatus.BAD_REQUEST.toString(), "배송 정책이 없습니다.");
            }else{
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "조회 실패 하였습니다.");
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return deliveryFeeInfoRVO;
    }

    @Override
    public List<DeliveryFeeRVO> findDeliveryFeeList(DeliveryFeeSVO deliveryFeeSVO) throws RestException {
        List<DeliveryFeeRVO> deliveryFeeRVOList = null;

        try {
            RestResponse<List<DeliveryFeeRVO>> restResponse = ((ResponseEntity<RestResponse<List<DeliveryFeeRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/deliveryFee/findDeliveryFeeList", deliveryFeeSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                deliveryFeeRVOList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<DeliveryFeeRVO>>() {});
            }else if (HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                throw new RestException(HttpStatus.BAD_REQUEST.toString(), "배송비가 없습니다.");
            }else{
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "조회 실패 하였습니다.");
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return deliveryFeeRVOList;
    }
}
