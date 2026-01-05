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

import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.alliance.AllianceCancelDoFlagRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceOrderRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceOrderRequestSVO;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018.12.17    yhmoon76        최초작성
 *      </pre>
 * @since 2018.12.17
 */
public interface AllianceOrderService {

    @Deprecated
    AllianceCancelDoFlagRVO getTorderdtDoFlag(String ordId, String ordSeq) throws RestException;

    @Deprecated
    AllianceOrderRVO insertOrder(AllianceOrderRequestSVO oDataList, HttpServletRequest req, HttpServletResponse res) throws RestException;
    
    Map<String, Object> getCustNoForOrderNo(String orderNo) throws RestException;
    
    List<Map<String, Object>> getOrderGoodsName(String orderNo) throws RestException;
    
    int getShipCnt(String orderNo) throws RestException;
    
    Map<String, Object> getReceiverSeqInfo(String custNo, String orderNo) throws RestException;

    String selectOrderStatus(String ordId, String ordSeq);
}
