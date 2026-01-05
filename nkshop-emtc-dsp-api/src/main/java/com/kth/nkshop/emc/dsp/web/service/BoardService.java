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
import java.util.Map;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.board.FaqRVO;
import com.kth.nkshop.emtc.domain.dsp.board.NoticeListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.NoticeRVO;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseRVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqListSVO;

/**
 * [class 설명] 
 *
 * @author yhk
 * @since 2019. 1. 2.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 2.    yhk        최초작성
 *      </pre>
 */

public interface BoardService {

    List<FaqRVO> getFaqList(FaqListSVO svo) throws RestException;
    List<FaqRVO> getFaqListNoQuestion(FaqListSVO svo) throws RestException;

    FaqRVO getFaqDetail(FaqDetailSVO svo) throws RestException;

    List<FaqRVO> getTopFaqList(FaqListSVO svo) throws RestException;
    List<FaqRVO> getTopFaqListNoQuestion(FaqListSVO svo) throws RestException;

    Map<String, List<ClauseRVO>> getClauseList(ClauseListSVO svo) throws RestException;
    
    RestResponse<PagingVO<NoticeRVO>> getNoticeList(NoticeListSVO svo);
    
    /**
     * 약관 조회(getClauseList 호출시 404 error, 기존꺼는 냅두고 새로 생성)
     * @param svo
     * @return
     * @throws RestException
     */
    Map<String, List<ClauseRVO>> getAgreeList(ClauseListSVO svo) throws RestException;
}
