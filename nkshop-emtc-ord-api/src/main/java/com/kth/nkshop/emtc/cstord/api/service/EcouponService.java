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

package com.kth.nkshop.emtc.cstord.api.service;

import javax.validation.Valid;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.MhowsResult;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMBSResponseRVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.*;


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

public interface EcouponService {
    boolean authUser(@Valid AuthUserSVO svo) throws RestException;
    MhowsRequestResponse requestEcoupon(@Valid RequestEcouponSVO svo) throws RestException;
    RestResponse<?> resendEcoupon(@Valid ResendEcouponSVO svo) throws RestException;
    RestResponse<?> getEcouponStatus(@Valid EcouponStatusSVO svo) throws RestException;
    RestResponse<?> cancelEcoupon(@Valid EcouponCancelSVO svo) throws RestException;
    EcouponCouponDetailRVO getCouponInfo(@Valid RequestEcouponSVO svo) throws RestException;
    boolean getCheckProductInfo(@Valid RequestEcouponSVO svo) throws RestException;
    MhowsResult regPayCdet(@Valid RegPayCdetSVO svo) throws RestException;
    MhowsResult cancelPayCdet(@Valid CancelPayCdetSVO svo) throws RestException;
    GiftiShowMBSResponseRVO testSendEcoupon(@Valid TestSendEcouponSVO svo) throws RestException;


}
