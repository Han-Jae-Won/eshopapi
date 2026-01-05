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
import com.kth.nkshop.emtc.domain.alliance.AllianceCancelDoFlagRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceOrderRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceOrderRequestSVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * [class 설명]
 *
 * @author kimmk
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025.08.10    kimmk        최초작성
 *      </pre>
 *
 * @since 2025.08.10
 */
public interface AllianceECouponOrderService {

    AllianceOrderRVO insertECouponOrder(AllianceOrderRequestSVO oDataList, HttpServletRequest req, HttpServletResponse res) throws RestException;

}
