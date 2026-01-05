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

package com.kth.nkshop.emc.dsp.web.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.dsp.web.service.BoardService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseRVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqRVO;
import com.kth.nkshop.emtc.domain.dsp.board.NoticeListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.NoticeRVO;

import static com.kth.nkshop.emc.dsp.web.config.XRedisConfig.*;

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
@Service("DspBoardServiceImpl")
@Slf4j
public class BoardServiceImpl implements BoardService{
    private static final Logger LOG = LoggerFactory.getLogger(BoardServiceImpl.class);

    @Autowired
    private RestUtil restUtil;
    
    /* Api 호출 URL */
    @Value("${api.dsp.url}")
    private String dspApiUrl;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.BoardService#getFaqList(com.kth.nkshop.emtc.domain.dsp.board.FaqListSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_60M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_MISC_NOTICE_LIST
            , key          = "{ 'faq', #svo.faqClsClsfCd, #svo.expoMdaTpCd, T(com.kth.nkshop.emc.common.util.SimpleDateTimeHelper).currentHour }")
    public List<FaqRVO> getFaqListNoQuestion(FaqListSVO svo) throws RestException {
        return ((ResponseEntity<List<FaqRVO>>)restUtil.sendPOSTRestFul(dspApiUrl+"/faq/getFaqList", svo, ArrayList.class, restUtil.getHeader())).getBody();
    }
    public List<FaqRVO> getFaqList(FaqListSVO svo) throws RestException {
        return ((ResponseEntity<List<FaqRVO>>)restUtil.sendPOSTRestFul(dspApiUrl+"/faq/getFaqList", svo, ArrayList.class, restUtil.getHeader())).getBody();
    }
      
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.BoardService#getFaqDetail(com.kth.nkshop.emtc.domain.dsp.board.FaqDetailSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public FaqRVO getFaqDetail(FaqDetailSVO svo) throws RestException {
        return ((ResponseEntity<FaqRVO>)restUtil.sendPOSTRestFul(dspApiUrl+"/faq/getFaqDetail", svo, FaqRVO.class, restUtil.getHeader())).getBody();
    }
    
     /** 
     * FAQ TOP 10 : 검색 없이 노출되는 경우   (redis cache 는 단순 목록만 조회되도록, 상세 검색은 캐시 안함)
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.BoardService#getTopFaqList(com.kth.nkshop.emtc.domain.dsp.board.FaqListSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_60M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_MISC_NOTICE_LIST
            , key          = "{ 'faq10', #svo.faqClsClsfCd, #svo.expoMdaTpCd, T(com.kth.nkshop.emc.common.util.SimpleDateTimeHelper).currentHour }")
    public List<FaqRVO> getTopFaqListNoQuestion(FaqListSVO svo) throws RestException {
        return ((ResponseEntity<List<FaqRVO>>)restUtil.sendPOSTRestFul(dspApiUrl+"/faq/getTopFaqList", svo, ArrayList.class, restUtil.getHeader())).getBody();
    }

    /*
        FAQ TOP 10 목록 조회
     */
    public List<FaqRVO> getTopFaqList(FaqListSVO svo) throws RestException {
        return ((ResponseEntity<List<FaqRVO>>)restUtil.sendPOSTRestFul(dspApiUrl+"/faq/getTopFaqList", svo, ArrayList.class, restUtil.getHeader())).getBody();
    }

     /** 
     * 이용약관 목록 조회
     */
    @SuppressWarnings("unchecked")
    @Override
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT /* 1일 */
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_MISC_NOTICE_LIST
            , key          = "{ 'clause', #svo.clusClsfCd, #svo.clusDtlClsfCd, #svo.implDate, T(com.kth.nkshop.emc.common.util.SimpleDateTimeHelper).currentDay }")
    public Map<String, List<ClauseRVO>> getClauseList(ClauseListSVO svo) throws RestException {
        return ((ResponseEntity<Map<String, List<ClauseRVO>>>)restUtil.sendPOSTRestFul(dspApiUrl+"/faq/getClauseList", svo, HashMap.class, restUtil.getHeader())).getBody();
    }
    
     /** 
     * 공지 사항 목록 조회
     *  @param svo 공지 사항 요청 데이터
      *
     * @see com.kth.nkshop.emc.dsp.web.service.BoardService#getNoticeList(com.kth.nkshop.emtc.domain.dsp.board.NoticeListSVO)
     */
     @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_60S
             , condition    = CACHE_ON_CONDITION
             , cacheNames   = KEY_MISC_NOTICE_LIST
             , key          = "{ 'notice', #svo.expoMdaTpCd, #svo.mainExpoYn, #svo.startRow, #svo.rowsPerList, T(com.kth.nkshop.emc.common.util.SimpleDateTimeHelper).currentMinute }")
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<PagingVO<NoticeRVO>> getNoticeList(NoticeListSVO svo) {
        RestResponse<PagingVO<NoticeRVO>>restResponse = null;
        try {
            restResponse 
                = ((ResponseEntity<RestResponse<PagingVO<NoticeRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/board/getNoticeList", svo, RestResponse.class, restUtil.getHeader())).getBody();
        } catch(RestException e) {
            LOG.debug("공시사항 목록 API 호출 중 오류", e);
            return restResponse;
        }
        return restResponse;
    }
    
    @Override
    public Map<String, List<ClauseRVO>> getAgreeList(ClauseListSVO svo) throws RestException {
    	Map<String, List<ClauseRVO>> rvoMap = new HashMap<>();
        RestResponse<Map<String, List<ClauseRVO>>> restResponse = ((ResponseEntity<RestResponse<Map<String, List<ClauseRVO>>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/board/getClauseList", svo, RestResponse.class, restUtil.getHeader())).getBody();
        if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            rvoMap = objectMapper.convertValue(restResponse.getData(), new TypeReference<Map<String, List<ClauseRVO>>>() {});
        } else {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "이용약관 조회가 실패되었습니다.");
        }
        
		return rvoMap;
    }
}
