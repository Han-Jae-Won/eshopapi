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

package com.kth.nkshop.emtc.dsp.api.dao.maindb;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.dsp.board.ClauseListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EventWinInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EventWinInfoSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqRVO;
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
@Mapper
@Repository
public interface BoardMainDbMapper {

    List<FaqRVO> getFaqList(FaqListSVO svo);
    
    int getFaqListCnt(FaqListSVO svo);
    
    FaqRVO getFaqDetail(FaqDetailSVO svo);
    
    List<FaqRVO> getTopFaqList(FaqListSVO svo);
    
    void updateFaqInqCunt(FaqDetailSVO svo);
    
    List<ClauseRVO> getClauseList(ClauseListSVO svo);
    
    List<ClauseRVO> getClauseDetail(ClauseListSVO svo);
    
    List<NoticeRVO> getNoticeList(NoticeListSVO svo);
    
    int getNoticeListCnt(NoticeListSVO svo);
    
    /**
     * 1:1문의
     */
    List<PersonalInquiryRVO> getPersonalInquiryList(PersonalInquirySVO svo);
    
    int getPersonalInquiryListCnt(PersonalInquirySVO svo);
    
    List<PersonalInquiryRVO> getGroupByCnt(PersonalInquirySVO svo);
    
    List<PersonalInquiryProductRVO> selectOrderProduct(PersonalInquiryProductSVO svo);
    
    int selectOrderProductCnt(PersonalInquiryProductSVO svo);
    
    String getSrIdSequenceNo();
    
    void insertPersonalInquiryMaster(PersonalInquirySaveSVO svo);
    
    void insertPersonalInquiryDetail(PersonalInquirySaveSVO svo);
    
    void updatePersonalInquiryMaster(PersonalInquirySaveSVO svo);
    
    void updatePersonalInquiryDetail(PersonalInquirySaveSVO svo);
    
    void deletePersonalInquiryMaster(PersonalInquiryDeleteSVO svo);
    
    void deletePersonalInquiryDetail(PersonalInquiryDeleteSVO svo);
    
    int getEventWinInfoListCnt(EventWinInfoSVO svo);
    
    List<EventWinInfoRVO> getEventWinInfoList(EventWinInfoSVO svo);

    /**
     * 업체 & 협력사 리스트
     * @param
     * @return
     */
    List<ClauseRVO> getDlrList();
    /**
     * 업체 & 협력사 리스트
     * @param 
     * @return
     */
    List<ClauseRVO> getDlrList1();
    
    /**
     * 업체 & 협력사 리스트
     * @param 
     * @return
     */
    List<ClauseRVO> getDlrList2();
    
    /**
     * 업체 & 협력사 리스트
     * @param 
     * @return
     */
    List<ClauseRVO> getDlrList3(String n3pInfoPrvsClsCd);
    
    /**
     * 업체 & 협력사 리스트
     * @param 
     * @return
     */
	List<ClauseRVO> getDlrList4();
    
    /**
     * 문의 내역이 본인 문의 내역인지 확인
     * @param svo
     * @return
     */
    int getPersonalInquiryCnt(PersonalInquirySaveSVO svo);
}
