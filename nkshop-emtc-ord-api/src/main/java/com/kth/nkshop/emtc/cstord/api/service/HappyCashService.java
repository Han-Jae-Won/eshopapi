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

import java.util.List;
import com.kth.nkshop.emc.common.exception.RestException;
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

public interface HappyCashService {
    RestResponse<HappyCashBalanceRVO> balance(HappyCashBalanceSVO svo) throws RestException;
    RestResponse<HappyCashPaymentRVO> payment(HappyCashPaymentSVO svo) throws RestException;
    RestResponse<HappyCashCancelRVO> cancel(HappyCashCancelSVO svo) throws RestException;
    RestResponse<HappyCashCancelNetRVO> cancelNet(HappyCashCancelNetSVO svo) throws RestException;
    RestResponse<HappyCashInfoRVO> info(HappyCashInfoSVO svo) throws RestException;
    RestResponse<List<HappyCashHistoryRVO>> histories(HappyCashHistorySVO svo) throws RestException;
}
