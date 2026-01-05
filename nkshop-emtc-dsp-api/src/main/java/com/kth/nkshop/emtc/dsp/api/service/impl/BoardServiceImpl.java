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

package com.kth.nkshop.emtc.dsp.api.service.impl;

import static com.kth.nkshop.emc.common.util.CodeConstants.YN_N;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.kth.nkshop.emc.common.util.CommonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.common.PagingVO;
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
import com.kth.nkshop.emtc.domain.dsp.board.EntryEventRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EntryEventSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryProductRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryProductSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySaveSVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoAddInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.BoardDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.BoardMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.CommInfoMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.BoardService;
import java.text.Normalizer;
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
@Service
public class BoardServiceImpl implements BoardService{
    @SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(BoardServiceImpl.class);
    
    //상담-SR대분류: 코드가...아직도..  
    private static final String PRD_INQY_SR_LCLS_ID = "22";
    
    @Autowired
    private BoardMainDbMapper mapper;
    
    @Autowired
    private BoardDspDbMapper dspMapper;
    
    @Autowired
    CommInfoMainDbMapper commInfoMainDbMapper;
    
    @Value("${static.root.path[0]}")
    private String staticRootPath;

    @Value("${ep.file.path}")
    private String filePath;

    private String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BoardService#getFaqList(com.kth.nkshop.emtc.domain.dsp.svo.FaqListSVO)
     */
    @Override
    public PagingVO<FaqRVO> getFaqList(FaqListSVO svo) {
        svo.setExpoMdaTpCd(null);
        //Preview일 경우 처리
        //조건 무시
        if(!StringUtils.isEmpty(svo.getPreviewFaqId())) {
            PagingVO<FaqRVO> pagingVo = new PagingVO<>(svo, 1);
            List<FaqRVO> previewFaq = dspMapper.getPreviewFaq(svo);
            for(FaqRVO ele : previewFaq) {
                ele.setFaqAswrCnn(StringUtil.unEscapeString(ele.getFaqAswrCnn()));
            }
            pagingVo.setList(previewFaq);
            return pagingVo;
        }

        PagingVO<FaqRVO> pagingVo = new PagingVO<>(svo, dspMapper.getFaqListCnt(svo));
        List<FaqRVO> faqList = dspMapper.getFaqList(svo);
        for(FaqRVO ele : faqList) {
        	ele.setFaqAswrCnn(StringUtil.unEscapeString(ele.getFaqAswrCnn()));
        }
        pagingVo.setList(faqList);
        return pagingVo;
    }
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BoardService#getFaqDetail(com.kth.nkshop.emtc.domain.dsp.svo.FaqListSVO)
     */
    @Override
    public FaqRVO getFaqDetail(FaqDetailSVO svo) throws RestException {
        return mapper.getFaqDetail(svo);
    }
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BoardService#getTopFaqList(com.kth.nkshop.emtc.domain.dsp.svo.FaqListSVO)
     */
    @Override
    public List<FaqRVO> getTopFaqList(FaqListSVO svo) throws RestException {
        List<FaqRVO> faqTopList = dspMapper.getTopFaqList(svo);
        for(FaqRVO ele : faqTopList) {
            ele.setFaqAswrCnn(StringUtil.unEscapeString(ele.getFaqAswrCnn()));
        }
        return faqTopList;
    }
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BoardService#saveFaqInqCunt(com.kth.nkshop.emtc.domain.dsp.board.FaqListSVO)
     */
    @Override
    public void saveFaqInqCunt(FaqDetailSVO svo) throws RestException {
        mapper.updateFaqInqCunt(svo);
    }
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BoardService#getClauseList(com.kth.nkshop.emtc.domain.dsp.board.ClauseListSVO)
     */
    @Override
    public List<ClauseRVO> getClauseList(ClauseListSVO svo) throws RestException {
        return dspMapper.getClauseList(svo);
    }
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BoardService#getClauseDetail(com.kth.nkshop.emtc.domain.dsp.board.ClauseListSVO)
     */
    @Override
    public List<ClauseRVO> getClauseDetail(ClauseListSVO svo) throws RestException {
    	List<ClauseRVO> clauseList = dspMapper.getClauseDetail(svo);

    	
    	for(ClauseRVO ele : clauseList) {
    		ele.setClusCnn(StringUtil.unEscapeString(ele.getClusCnn()));
    	}

        if(clauseList.isEmpty()){
            clauseList.add(new ClauseRVO());
        }

        /*if("204".equals(svo.getClusDtlClsfCd())) {
            CommInfoRVO commInfoRVO = commInfoMainDbMapper.commInfoDetail("TEXT","TEXT_TERM","easyPiPlcy");
            if (commInfoRVO != null
                    && commInfoRVO.getAddInfoList() != null
                    && !commInfoRVO.getAddInfoList().isEmpty()) {
                CommInfoAddInfoRVO firstInfo = commInfoRVO.getAddInfoList().get(0);
                if (firstInfo.getAttFlPtNm() != null
                        && firstInfo.getAttFlNm() != null) {
                    clauseList.get(0).setEasyPiPlcyUrl(firstInfo.getAttFlPtNm()+firstInfo.getAttFlNm());
                    try {
                        String rootPath = staticRootPath;
                        if(!staticRootPath.contains("static")) {
                            rootPath = "https://static.kshop.co.kr/d2/emc";
                        }

                        URL url = new URL(rootPath + clauseList.get(0).getEasyPiPlcyUrl().replace("/d2/emc/","/"));

                        try (InputStream in = url.openStream();
                             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                            byte[] buffer = new byte[8192];
                            int bytesRead;
                            while ((bytesRead = in.read(buffer)) != -1) {
                                out.write(buffer, 0, bytesRead);
                            }
                            String content = new String(out.toByteArray(), StandardCharsets.UTF_8);
                            clauseList.get(0).setEasyPiPlcyContent(content);
                        }
                    } catch (Exception ex) {
                        clauseList.get(0).setEasyPiPlcyContent(""); // 예외 발생 시 빈값 등으로 처리
                        LOG.error("Failed to load EasyPiPlcyContent. staticRootPath: {}, activeProfile: {}, errorMessage: {}",
                                staticRootPath,
                                activeProfile,
                                ex.getMessage(),
                                ex);
                    }
                }
            }
        }*/

    	
        return clauseList;
    }
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BoardService#getNoticeList(com.kth.nkshop.emtc.domain.dsp.board.NoticeListSVO)
     */
    @Override
    public PagingVO<NoticeRVO> getNoticeList(NoticeListSVO svo) {
        PagingVO<NoticeRVO> pagingVo = new PagingVO<>(svo, dspMapper.getNoticeListCnt(svo));
        if (!StringUtils.isEmpty(svo.getPreviewNtcSeq())) {
            pagingVo = new PagingVO<>(svo, 1);
            pagingVo.setCurrentPage(1);
            pagingVo.setRowsPerList(1);
            pagingVo.setRowsPerPage(1);
        }

        List<NoticeRVO> noticeList = dspMapper.getNoticeList(svo);
        for(NoticeRVO ele : noticeList) {
        	ele.setNtcCnn(StringUtil.unEscapeString(ele.getNtcCnn()));
        }
        pagingVo.setList(noticeList);
        return pagingVo;
    }
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BoardService#getPersonalInquiryList(com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySVO)
     */
    @Override
    public PagingVO<PersonalInquiryRVO> getPersonalInquiryList(PersonalInquirySVO svo) {
        PagingVO<PersonalInquiryRVO> pagingVo = new PagingVO<>(svo, mapper.getPersonalInquiryListCnt(svo));
        List<PersonalInquiryRVO> inquiryList = mapper.getPersonalInquiryList(svo);
        for (PersonalInquiryRVO ele : inquiryList) {
            if(ele.getSrPgsStsCd().equals("답변완료")) {
                ele.setSrHngSttCnnAnswer(ele.getSrHngSttCnnAnswer().replaceAll("(\\r\\n|\\r|\\n|\\n\\r)", "<br>"));
            }
        }
        pagingVo.setList(inquiryList);
        return pagingVo;
    }
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BoardService#getGroupByCnt(com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySVO)
     */
    @Override
    public List<PersonalInquiryRVO> getGroupByCnt(PersonalInquirySVO svo) throws RestException {
        return mapper.getGroupByCnt(svo);
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BoardService#findOrderProduct(com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryProductSVO)
     */
    @Override
    public PagingVO<PersonalInquiryProductRVO> findOrderProduct(PersonalInquiryProductSVO svo) throws RestException {
    	PagingVO<PersonalInquiryProductRVO> pagingVo = new PagingVO<>(svo, dspMapper.selectOrderProductCnt(svo));
        pagingVo.setList(dspMapper.selectOrderProduct(svo));
        return pagingVo;
    }
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BoardService#savePersonalInquiry(com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySaveSVO)
     */
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    @Override
    public boolean savePersonalInquiry(PersonalInquirySaveSVO svo) throws RestException {
    	//FIXME 대분류코드:web controller에서 세팅해서 오는듯;;
    	//svo.setSrLclsId(PRD_INQY_SR_LCLS_ID);
    	svo.setSmsReqsYn(StringUtil.isEmpty(svo.getSmsReqsYn()) ? YN_N : svo.getSmsReqsYn());
        svo.setEmailReqsYn(StringUtil.isEmpty(svo.getEmailReqsYn()) ? YN_N : svo.getEmailReqsYn());
        //전시여부가 비었으면 N로 설정(상품문의일 경우 비공개)
        svo.setDpYn(StringUtil.isEmpty(svo.getDpYn()) ? YN_N : svo.getDpYn());
    	if(!StringUtil.isEmpty(svo.getCstTelno())) {
            svo.setCstArTelno(svo.getCstTelno().substring(0, 3));
            svo.setCstTelofTelno(svo.getCstTelno().substring(3, svo.getCstTelno().length()-4));
            svo.setCstEchTelno(svo.getCstTelno().substring(svo.getCstTelno().length()-4, svo.getCstTelno().length()));
        }
        if(StringUtils.isEmpty(svo.getSrId())) {
            //BO에서 가져온 srId 조합
            String srId = mapper.getSrIdSequenceNo();
            // init inquiry data
            svo.setSrId(srId);
            svo.setSrPgsStsCd("100");
            svo.setDelYn(YN_N);
            //상세
            svo.setSrHngStsCd("10");
            svo.setLdinTpCd("1");
            svo.setReLdinYn(YN_N);
            mapper.insertPersonalInquiryMaster(svo);
            mapper.insertPersonalInquiryDetail(svo);
        } else {
        	//KSHOPSR-7676 [보안성검토] 다른 사용자 1:1 문의 내역 수정이 가능한 취약점 개선 - 해당 고객의 srId인지 체크 하여 수정 진행
        	int cnt = mapper.getPersonalInquiryCnt(svo);
        	
        	if(cnt > 0) {
	            mapper.updatePersonalInquiryMaster(svo);
	            mapper.updatePersonalInquiryDetail(svo);
        	} else {
        		return false;
        	}
        }
        return true;
    }
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BoardService#deletePersonalInquiry(com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySaveSVO)
     */
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    @Override
    public boolean removePersonalInquiry(PersonalInquiryDeleteSVO svo) throws RestException {
    	//FIXME 중분류코드는 갖고 넘어옴
    	//svo.setSrLclsId(PRD_INQY_SR_LCLS_ID);
    	mapper.deletePersonalInquiryMaster(svo);
        mapper.deletePersonalInquiryDetail(svo);
        return true;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BoardService#getEventWinInfoList(com.kth.nkshop.emtc.domain.dsp.board.EventWinInfoSVO)
     */
    @Override
    public PagingVO<EventWinInfoRVO> getEventWinInfoList(EventWinInfoSVO svo) throws RestException {
        PagingVO<EventWinInfoRVO> pagingVo = new PagingVO<>(svo, dspMapper.getEventWinInfoListCnt(svo));
        pagingVo.setList(dspMapper.getEventWinInfoList(svo));
        return pagingVo;
    }
    
    /**
     * @author soom1021
     * @since 2019. 8. 6.
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public PagingVO<EntryEventRVO> getEntryEventList(EntryEventSVO svo) throws RestException {
    	PagingVO<EntryEventRVO> pagingVo = new PagingVO<>(svo, dspMapper.getEntryEventListCnt(svo));
    	pagingVo.setList(dspMapper.getEntryEventList(svo));
    	return pagingVo;
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     */
    @Override
    public List<ClauseRVO> getDlrList() throws RestException {
        return mapper.getDlrList();
    }

    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    */
   @Override
   public List<ClauseRVO> getDlrList1(String n3pInfoPrvsClsCd) throws RestException {
       if(StringUtil.isNotEmpty(n3pInfoPrvsClsCd)) {
    	   return mapper.getDlrList3(n3pInfoPrvsClsCd);
       } else {
    	   return mapper.getDlrList1();
       }
   }
   
   /** 
   * [메소드 설명]
   * [params 설명]
   * [return 설명]
   * [throws 설명]
   */
  @Override
  public List<ClauseRVO> getDlrList2() throws RestException {
      return mapper.getDlrList2();
  }
  
  /** 
   * [메소드 설명]
   * [params 설명]
   * [return 설명]
   * [throws 설명]
   */
  @Override
  public List<ClauseRVO> getDlrList4() throws RestException {
      return mapper.getDlrList4();
  }
}

