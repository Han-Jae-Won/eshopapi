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

import java.util.List;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EventWinInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EventWinInfoSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EntryEventRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EntryEventSVO;
import com.kth.nkshop.emtc.domain.dsp.board.NoticeListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.NoticeRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryDeleteSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryProductRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryProductSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySaveSVO;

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

    /**
     * FAQ
     */
    PagingVO<FaqRVO> getFaqList(FaqListSVO svo);
    
    FaqRVO getFaqDetail(FaqDetailSVO svo) throws RestException;
    
    List<FaqRVO> getTopFaqList(FaqListSVO svo) throws RestException;
    
    void saveFaqInqCunt(FaqDetailSVO svo) throws RestException;
    
    /**
     *  약관
     */
    List<ClauseRVO> getClauseList(ClauseListSVO svo) throws RestException;
    
    List<ClauseRVO> getClauseDetail(ClauseListSVO svo) throws RestException;
    
    /**
     *  공지사항
     */
    PagingVO<NoticeRVO> getNoticeList(NoticeListSVO svo) throws RestException;
    
    /**
     *  1:1문의
     */   
    PagingVO<PersonalInquiryRVO> getPersonalInquiryList(PersonalInquirySVO svo) throws RestException;
    
    List<PersonalInquiryRVO> getGroupByCnt(PersonalInquirySVO svo) throws RestException;
    
    PagingVO<PersonalInquiryProductRVO> findOrderProduct(PersonalInquiryProductSVO svo) throws RestException;
    
    boolean savePersonalInquiry(PersonalInquirySaveSVO svo) throws RestException;
    
    boolean removePersonalInquiry(PersonalInquiryDeleteSVO svo) throws RestException;
    
    PagingVO<EventWinInfoRVO> getEventWinInfoList(EventWinInfoSVO svo) throws RestException;
    
    /**
     * 참여한 이벤트
     */
    PagingVO<EntryEventRVO> getEntryEventList(EntryEventSVO svo) throws RestException;
    
    /**
     *  업체 & 협력사 리스트
     */
    List<ClauseRVO> getDlrList() throws RestException;

    List<ClauseRVO> getDlrList1(String n3pInfoPrvsClsCd) throws RestException;
    
    List<ClauseRVO> getDlrList2() throws RestException;
    
    List<ClauseRVO> getDlrList4() throws RestException;
    
}
