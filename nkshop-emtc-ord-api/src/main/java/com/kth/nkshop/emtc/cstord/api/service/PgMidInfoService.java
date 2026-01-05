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
package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoSVO;

import java.io.UnsupportedEncodingException;
import java.security.NoSuchAlgorithmException;

/**
 * [class 설명]
 *
 * @author choijinu
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.19    choijinu        최초작성
 *      </pre>
 * @since 2019.03.19
 */
public interface PgMidInfoService {

    /**
     * 이니시스 카드 결제 PC 승인
     *
     * @param iniPayTransECSVO
     * @return
     * @throws RestException
     */
    PgMidInfoRVO getPgMidInfo(TempOrderSaveSVO tempOrderSaveSVO) throws UnsupportedEncodingException, NoSuchAlgorithmException, RestException;
}
