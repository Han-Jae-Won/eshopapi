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

package com.kth.nkshop.emtc.dsp.api.dao.dspdb;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.dsp.board.ClauseListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EntryEventRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EntryEventSVO;
import com.kth.nkshop.emtc.domain.dsp.board.EventWinInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EventWinInfoSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqRVO;
import com.kth.nkshop.emtc.domain.dsp.board.NoticeListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.NoticeRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryProductRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryProductSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquirySVO;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 5. 20.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 20.    JoHyunChul        최초작성
 *      </pre>
 */

@Mapper
@Repository
public interface BoardDspDbMapper {

    /**
     * 공지사항 전체수 조회
     * @param svo
     * @return
     */
    int getNoticeListCnt(NoticeListSVO svo);

    /**
     * 공지사항 조회
     * @param svo
     * @return
     */
    List<NoticeRVO> getNoticeList(NoticeListSVO svo);

    /**
     * 당첨자발표 전체수 조회
     * @param svo
     * @return
     */
    int getEventWinInfoListCnt(EventWinInfoSVO svo);

    /**
     * 당첨자발표 조회
     * @param svo
     * @return
     */
    List<EventWinInfoRVO> getEventWinInfoList(EventWinInfoSVO svo);
    
    /**
     * 1:1문의 연결 가능 상품 전체수 조회
     * @param svo
     * @return
     */
    int selectOrderProductCnt(PersonalInquiryProductSVO svo);
    
    /**
     * 1:1문의 연결 가능 상품 조회
     * @param svo
     * @return
     */
    List<PersonalInquiryProductRVO> selectOrderProduct(PersonalInquiryProductSVO svo);
    
    /**
     * 문의 목록 전체수 조회
     * @param svo
     * @return
     */
    int getPersonalInquiryListCnt(PersonalInquirySVO svo);

    /**
     * 문의 목록 조회
     * @param svo
     * @return
     */
    List<PersonalInquiryRVO> getPersonalInquiryList(PersonalInquirySVO svo);
    
    /**
     * 1대1문의, 상품문의 전체수 조회
     * @param svo
     * @return
     */
    List<PersonalInquiryRVO> getGroupByCnt(PersonalInquirySVO svo);
    
    /**
     * 상품문의 전체수 조회
     * @param svo
     * @return
     */
    int getProductInquiryListTotalCnt(ProductInquirySVO svo);

    /**
     * 상품문의 목록 조회
     * @param svo
     * @return
     */
    List<ProductInquiryRVO> getProductInquiryList(ProductInquirySVO svo);
    
    /**
     * FAQ목록 전체수 조회
     * @param svo
     * @return
     */
    int getFaqListCnt(FaqListSVO svo);
    
    /**
     * FAQ목록 조회
     * @param svo
     * @return
     */
    List<FaqRVO> getFaqList(FaqListSVO svo);

    /**
     * FAQ 미리보기 (BO)
     * @param svo
     * @return
     */
    List<FaqRVO> getPreviewFaq(FaqListSVO svo);
    /**
     * FAQ TOP10 목록 조회
     * @param svo
     * @return
     */
    List<FaqRVO> getTopFaqList(FaqListSVO svo);
    
    /**
     * 이용약관 시행일자 리스트 조회
     * @param svo
     * @return
     */
    List<ClauseRVO> getClauseList(ClauseListSVO svo);
    
    /**
     * 이용약관 상세리스트 조회
     * @param svo
     * @return
     */
    List<ClauseRVO> getClauseDetail(ClauseListSVO svo);

    /**
     * 참여한 이벤트 전체수 조회
     * @param svo
     * @return
     */
    int getEntryEventListCnt(EntryEventSVO svo);
    
    /**
     * 참여한 이벤트 조회
     * @param svo
     * @return
     */
    List<EntryEventRVO> getEntryEventList(EntryEventSVO svo);
    
}
