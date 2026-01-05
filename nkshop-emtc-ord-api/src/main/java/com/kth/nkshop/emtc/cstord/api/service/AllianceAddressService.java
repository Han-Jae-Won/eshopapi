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

import javax.servlet.http.HttpServletRequest;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.alliance.AllianceModifyAddrRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSearchAddrRVO;
import com.kth.nkshop.emtc.domain.cst.address.AllianceModifyAddrSVO;

/**
 * [class 설명] 
 *
 * @author seo9093
 * @since 2019. 5. 10.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 10.    seo9093        최초작성
 *      </pre>
 */

public interface AllianceAddressService {
    
    AllianceSearchAddrRVO getReceiverAddress(String ordId, String prdId, String untPrdId, String gu) throws RestException;
    
    AllianceModifyAddrRVO updateReceiverAddress(String ordId, AllianceModifyAddrSVO allianceModifyAddrSVO, HttpServletRequest req) throws RestException;
}
