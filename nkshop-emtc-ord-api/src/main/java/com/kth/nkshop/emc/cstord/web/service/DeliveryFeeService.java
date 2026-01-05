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
package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;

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
public interface DeliveryFeeService {

    /**
     * 상품 배송 정책
     *
     * @param deliveryFeeInfoSVO
     * @return
     */
    DeliveryFeeInfoRVO findDeliveryFeeInfo(DeliveryFeeInfoSVO deliveryFeeInfoSVO) throws RestException;

    /**
     * 상품 배송비 조회
     *
     * @param deliveryFeeSVO
     * @return
     */
    List<DeliveryFeeRVO> findDeliveryFeeList(DeliveryFeeSVO deliveryFeeSVO) throws RestException;
}
