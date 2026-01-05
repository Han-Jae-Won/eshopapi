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

package com.kth.nkshop.emc.dsp.web.service;

import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvPlusScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvPlusScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkMessageRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkMessageSVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 4. 3.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 4. 3.    JoHyunChul        최초작성
 *      </pre>
 */

public interface BroadcastService {

    /**
     * @param cstWebId
     * @return
     */
    RestResponse<CustomerRVO> getCustomerInfo(String cstWebId) throws ViewException;
    
    /**
     * @param cstWebId
     * @return
     * @throws RestException 
     */
    CustomerRVO getCustomerInfoCstId(CustomerFindCstIdSVO customerSVO) throws RestException;

    /**
     * @param svo
     * @return
     */
    PagingVO<TvshoppingScheduleWithProductRVO> getTvshoppingScheduleList(TvshoppingScheduleSVO svo) throws ViewException;
    
    /**
     * @param svo
     * @return
     */
    PagingVO<TvPlusScheduleWithProductRVO> getTvPlusScheduleList(TvPlusScheduleSVO svo) throws ViewException;
    
    /**
     * 
     * @param svo
     * @return
     */
    TvshoppingScheduleWithProductRVO getCurrentBroadcastProduct(TvshoppingScheduleSVO svo);
    /**
     * 
     * @param svo
     * @return
     */
    TvshoppingScheduleWithProductRVO getCurrentBroadcastInfo(TvshoppingScheduleSVO svo);
    
    /**
     * 
     * @param svo
     * @return
     */
    TvshoppingScheduleWithProductRVO getCertainCurrentBroadcastProduct(TvshoppingScheduleSVO svo);
    
    /**
     * 
     * @param svo
     * @return
     */
    TvshoppingScheduleWithProductRVO getNextBroadcastProduct(TvshoppingScheduleSVO svo);
    
    /**
     * 
     * @param svo
     * @return
     */
    TvPlusScheduleWithProductRVO getCurrentTvPlusProduct(TvPlusScheduleSVO svo);
    
    /**
     * 
     * @param svo
     * @return
     */
    TvPlusScheduleWithProductRVO getNextTvPlusProduct(TvPlusScheduleSVO svo);
    
    /**
     * 
     * @param detailSvo
     * @return
     * @throws ViewException
     */
    RestResponse<BroadcastNotificationRVO> getBroadcastNtfcDetail(BroadcastNotificationDetailSVO detailSvo) throws ViewException;

    /**
     * @param svo
     * @return
     */
    PagingVO<TvshoppingScheduleWithProductRVO> getTvshoppingScheduleListForActionBar(TvshoppingScheduleSVO svo) throws ViewException;
    
    /**
     * @param brdSchdId
     * @return
     */
    List<ProductSummaryRVO> onAirTvShoppingProductList(String brdSchdId) throws ViewException;
    
    /**
     * @param 
     * @return
     */
    String getOnAirToolTip(TvshoppingScheduleSVO svo);
    
    /**
     * @param 
     * @return
     */
    LiveTalkInfoRVO getLiveTalkInfo(LiveTalkSVO svo);

    /**
     * @param 
     * @return
     */
    List<ProductSummaryRVO> getLiveTalkProductList(String brdSchdId) throws RestException;
    
    /**
     * @param 
     * @return
     */
    LiveTalkMessageRVO saveLiveTalkMessage(LiveTalkMessageSVO svo) throws RestException;
    
    /**
     * @param LiveTalkMessageSVO
     * @return Boolean
     */
	RestResponse<?> liveTalkMessage(LiveTalkMessageSVO svo);
	
	/**
     * @param LiveTalkMessageSVO
     * @return Boolean
     */
	RestResponse<String> checkLiveTalkPrtcPss(LiveTalkSVO svo);
}