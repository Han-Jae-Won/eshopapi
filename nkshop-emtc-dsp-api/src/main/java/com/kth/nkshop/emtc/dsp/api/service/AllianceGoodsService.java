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

package com.kth.nkshop.emtc.dsp.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.alliance.*;

import java.util.List;

/**
 * [class 설명] 
 *
 * @author seo9093
 * @since 2019. 5. 3.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 3.    seo9093        최초작성
 *      </pre>
 */

public interface AllianceGoodsService {

    @Deprecated
    AllianceGoodsInfoRVO getGoodsInfo(String prdId) throws RestException;

    @Deprecated
    AllianceGoodsAbleQtyRVO getOrderAbleQty(String prdId, String alliance) throws RestException;

    @Deprecated
    AllianceGoodsEnteuserRVO getEntpuser(String allYn, String bdmnYn, String startRow, String endRow) throws RestException;

    @Deprecated
    AllianceGoodsEnteuserRVO getEntpuserByCode(String dlrId, String entpManSeq, String bdmnYn) throws RestException;

    AllianceGoodsAbleQtyRVO getProductAvailability(String alliance, String prdId) throws RestException;

    List<AllianceSearchGoodsEnteuserRVO> getShippingReturnCenterDay();

    List<AllianceSearchGoodsEnteuserRVO> getShippingReturnCenter(String dlrId, String sharCrrSeq, String rtarCrrSeq);
    
    AllianceBroadCastScheduleRVO getBroadCastSchedule(String sDate, String eDate) throws RestException;
}