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
import javax.servlet.http.HttpServletRequest;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.alliance.AllianceCancelRVO;
import com.kth.nkshop.emtc.domain.alliance.AlliancePaySelectGoodsSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRefundRVO;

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

public interface AllianceNewCancelService {

    @Deprecated
    AllianceCancelRVO allianceCancel(String orderNo, String custNo, String ip, String wasName, 
            String serviceMode, String insertId, String cancelCode, String cancelMsg, String bankCode, String bankNum, String accountHolder, List<AlliancePaySelectGoodsSVO> goodsList, String gu, String allianceCancelNo, String alliance, HttpServletRequest req, String overseasCancelBeforeShipmentYN) throws RestException;
    
    MypageOrderRefundRVO getOrderRefundAmt(MypageOrderClaimSVO svo) throws RestException;
    
    MypageOrderRVO getOrderDetail(MypageOrderDetailSVO svo) throws RestException;
    
    
}
