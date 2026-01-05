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

import java.util.List;
import java.util.Map;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseRVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqRVO;
import com.kth.nkshop.emtc.domain.dsp.board.NoticeListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.NoticeRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventSVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventWinnerRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

/**
 * [class 설명] 
 *
 * @author sehun
 * @since 2019. 4. 9.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 4. 9.    sehun        최초작성
 *      </pre>
 */

public interface CustomerCenterService {
    
    PagingVO<FaqRVO> getFaqList(FaqListSVO svo) throws ViewException;
    
    List<CommCodeVO> getCodeList(CommCodeVO codeVo) throws ViewException;
    
    PagingVO<NoticeRVO> getNoticeList(NoticeListSVO svo) throws ViewException;
    
    PagingVO<EventWinnerRVO> getEventWinnerList(EventSVO eventSvo) throws ViewException;
    
    List<FaqRVO> getTopFaqList(FaqListSVO svo) throws ViewException;
    
    Map<String, List<ClauseRVO>> getPolicyList(ClauseListSVO svo) throws ViewException, RestException;

    Map<String, List<ClauseRVO>> getDlrList() throws RestException;
    
    List<CommCodeVO> getBOCodeList(CommCodeVO codeVo) throws ViewException;
}
