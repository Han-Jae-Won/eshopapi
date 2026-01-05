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

package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerUnReceivedReportRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerUnReceivedReportSVO;


/**
 * [class 설명] 
 *
 * @author sehun
 * @since 2019. 3. 29.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 3. 29.    sehun        최초작성
 *      </pre>
 */

public interface OrderEtcService {
    
    PagingVO<CustomerDeliveryAddressDetailRVO> getDeliveryAddrList(CustomerDeliveryAddressSVO svo) throws ViewException;

    Boolean delDeliveryAddr(CustomerDeliveryAddressDetailRemoveSVO svo) throws ViewException;
    
    CustomerUnReceivedReportRVO setUnReceivedReport(CustomerUnReceivedReportSVO svo) throws ViewException;
    
}
