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

package com.kth.nkshop.emc.cstord.web.service.impl;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoAddInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.CustomerCenterService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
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
@Service("CstCustomerCenterServiceImpl")
public class CustomerCenterServiceImpl implements CustomerCenterService {

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;
    
    @Value("${api.dsp.url}")
    private String dspApiUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final Logger LOG = LoggerFactory.getLogger(CustomerCenterServiceImpl.class);

    @Value("${file.download.path}")
    private String filePath;
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.CustomerCenterService#getFaqList(com.kth.nkshop.emtc.domain.dsp.board.FaqListSVO)
     */
    @Override
    public PagingVO<FaqRVO> getFaqList(FaqListSVO svo) throws ViewException {
        PagingVO<FaqRVO> faqList = new PagingVO<FaqRVO>();
        try {
            @SuppressWarnings("unchecked")
            RestResponse<PagingVO<FaqRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<FaqRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/board/getFaqList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                faqList = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<FaqRVO>>() {});
                return faqList;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                faqList.setList(null);
                faqList.setTotalCnt(0);
                return faqList;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "FAQ 목록 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.CustomerCenterService#getCodeList(java.lang.String)
     */
    @Override
    public List<CommCodeVO> getCodeList(CommCodeVO codeVo) throws ViewException {
        List<CommCodeVO> codeList = null;
        try {
            @SuppressWarnings("unchecked")
            RestResponse<List<CommCodeVO>> restResponse = ((ResponseEntity<RestResponse<List<CommCodeVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/code/getCode", codeVo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                codeList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CommCodeVO>>() {});
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return codeList;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "FAQ 코드 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        
        return codeList;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.CustomerCenterService#getNoticeList(com.kth.nkshop.emtc.domain.dsp.board.NoticeListSVO)
     */
    @Override
    public PagingVO<NoticeRVO> getNoticeList(NoticeListSVO svo) throws ViewException {
        PagingVO<NoticeRVO> pagingRvo = new PagingVO<NoticeRVO>(); 
        try {
            @SuppressWarnings("unchecked")
            RestResponse<PagingVO<NoticeRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<NoticeRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/board/getNoticeList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                pagingRvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<NoticeRVO>>() {});
                return pagingRvo;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                pagingRvo.setList(null);
                return pagingRvo;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "공지사항 목록 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }
    
       /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.CustomerCenterService#getEventWinnerList(com.kth.nkshop.emtc.domain.dsp.event.EventSVO)
     */
    @Override
    public PagingVO<EventWinnerRVO> getEventWinnerList(EventSVO eventSvo) throws ViewException {
        PagingVO<EventWinnerRVO> winnerList = null;
        try {
            RestResponse<PagingVO<EventWinnerRVO>> restResponse = (RestResponse<PagingVO<EventWinnerRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/event/getEventWinnerList", eventSvo, RestResponse.class, restUtil.getHeader()).getBody();
            if(HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                winnerList = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<EventWinnerRVO>>() {});
                return winnerList;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return winnerList;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "당첨자발표 목록 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.CustomerCenterService#getTopFaqList(com.kth.nkshop.emtc.domain.dsp.board.FaqListSVO)
     */
    @Override
    public List<FaqRVO> getTopFaqList(FaqListSVO svo) throws ViewException {
        List<FaqRVO> topFaqList = null;
        try {
            @SuppressWarnings("unchecked")
            RestResponse<List<FaqRVO>> restResponse = ((ResponseEntity<RestResponse<List<FaqRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/board/getTopFaqList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                topFaqList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<FaqRVO>>() {});
                for(int i=0; i<topFaqList.size(); i++) {
                    topFaqList.get(i).setDpPrfrRn(Integer.toString(i+1));
                    if("005".equals(svo.getExpoMdaTpCd()) && i==4) {
                        break;
                    }
                }
                return topFaqList;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return topFaqList;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "FAQ 우선순위 목록 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.CustomerCenterService#getPolicyList(com.kth.nkshop.emtc.domain.dsp.board.ClauseListSVO)
     */
    @Override
    public Map<String, List<ClauseRVO>> getPolicyList(ClauseListSVO svo) throws ViewException, RestException {
        Map<String, List<ClauseRVO>> rvoMap = new HashMap<>();
        try {
            RestResponse<Map<String, List<ClauseRVO>>> restResponse = ((ResponseEntity<RestResponse<Map<String, List<ClauseRVO>>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/board/getClauseList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvoMap = objectMapper.convertValue(restResponse.getData(), new TypeReference<Map<String, List<ClauseRVO>>>() {});

                if("400".equals(svo.getClusClsfCd())){
                    if(rvoMap.get("rvoDetail") != null && !rvoMap.get("rvoDetail").isEmpty() &&
                            StringUtil.isEmpty(rvoMap.get("rvoDetail").get(0).getEasyPiPlcyContent())) {
                        CommInfoRVO commInfo = this.getEasyPiPlcy("TEXT", "TEXT_TERM", "easyPiPlcy");
                        if(commInfo != null
                         && !commInfo.getAddInfoList().isEmpty()
                         && StringUtil.isNotEmpty(commInfo.getAddInfoList().get(0).getHtmlContent())) {
                            rvoMap.get("rvoDetail").get(0).setEasyPiPlcyContent(commInfo.getAddInfoList().get(0).getHtmlContent());
                        }
                    }
                }

                return rvoMap;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                List<ClauseRVO> rvoList = new ArrayList<>();
                ClauseRVO rvo = new ClauseRVO();
                if("200".equals(svo.getClusClsfCd())) {
                    rvo.setClusClsfCd("200");
                    rvo.setClusDtlClsfCd(svo.getClusDtlClsfCd());
                }else if("400".equals(svo.getClusClsfCd())) {
                    rvo.setClusClsfCd("400");
                    rvoMap.put("dlrList1", rvoList);
                    rvoMap.put("dlrList10", rvoList);
                    rvoMap.put("dlrList20", rvoList);
                    rvoMap.put("dlrList30", rvoList);
                    rvoMap.put("dlrList2", rvoList);
                    rvoMap.put("dlrList4", rvoList);
                }else {
                    rvo.setClusClsfCd("400");
                    rvo.setClusDtlClsfCd(svo.getClusDtlClsfCd());
                }
                rvoList.add(rvo);
                rvoMap.put("rvoList", rvoList);
                rvoMap.put("rvoDetail", null);
                return rvoMap;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "이용약관 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.CustomerCenterService#getDlrList()
     */
    @SuppressWarnings("unchecked")
	@Override
	@Cacheable(value="getDlrList", key="'getDlrList'", cacheManager="ehcacheManager")
    public Map<String, List<ClauseRVO>> getDlrList() throws RestException {
        Map<String, List<ClauseRVO>> rvoMap = new HashMap<>();
        
        try {
            RestResponse<Map<String, List<ClauseRVO>>> restResponse = ((ResponseEntity<RestResponse<Map<String, List<ClauseRVO>>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/board/getDlrList", null, RestResponse.class, restUtil.getHeader())).getBody();
            
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvoMap = objectMapper.convertValue(restResponse.getData(), new TypeReference<Map<String, List<ClauseRVO>>>() {});
                return rvoMap;
            } else {
                throw new RestException(HttpStatus.NOT_FOUND.toString(), "업체 & 협력사 리스트 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.CustomerCenterService#getCodeList(java.lang.String)
     */
    @Override
    public List<CommCodeVO> getBOCodeList(CommCodeVO codeVo) throws ViewException {
        List<CommCodeVO> codeList = null;
        try {
            @SuppressWarnings("unchecked")
            RestResponse<List<CommCodeVO>> restResponse = ((ResponseEntity<RestResponse<List<CommCodeVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/code/getBOCode", codeVo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                codeList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CommCodeVO>>() {});
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return codeList;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "기타 코드 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        
        return codeList;
    }


    @Cacheable(value="getEasyPiPlcy", key="#p0 + '_' + #p1 + '_' + #p2", cacheManager="ehcacheManager", unless="#result == null")
    public CommInfoRVO getEasyPiPlcy(String clsCdId, String cdGrpId, String cdVal) throws RestException {
        ObjectMapper mapper = new ObjectMapper();

        try {
            RestResponse<CommInfoRVO> restResp = null;

            StringBuilder url = new StringBuilder(dspApiUrl);
            url.append("/commInfo/commInfoDetail");
            url.append("?clsCdId=").append(clsCdId);
            url.append("&cdGrpId=").append(cdGrpId);
            url.append("&cdVal=").append(cdVal);

            restResp = (RestResponse<CommInfoRVO>) restUtil.sendGETRestFul(url.toString(), RestResponse.class, restUtil.getHeader()).getBody();

            // 2. VO 변환
            CommInfoRVO commInfo = mapper.convertValue(restResp.getData(), CommInfoRVO.class);

            // 3. HTML 읽기 (각 addInfo)
            if (commInfo.getAddInfoList() != null) {
                for (CommInfoAddInfoRVO addInfo : commInfo.getAddInfoList()) {
                    // 기존 소스에서 사용하던 filePath 조합 방식 그대로
                    String fullPath = filePath + addInfo.getAttFlPtNm().replace("/d2/","/") + addInfo.getAttFlNm();
                    File file = new File(fullPath);

                    FileReader filereader = null;
                    StringBuilder htmlText = new StringBuilder();

                    try {
                        filereader = new FileReader(file); // 기존 방식 그대로
                        int ch;
                        while ((ch = filereader.read()) != -1) {
                            htmlText.append((char) ch);
                        }
                        addInfo.setHtmlContent(htmlText.toString());

                    } catch (FileNotFoundException e) {
                        LOG.warn("파일 없음: {}", file.getAbsolutePath());
                    } catch (IOException e) {
                        LOG.warn("파일 읽기 실패: {}", file.getAbsolutePath(), e);
                    } finally {
                        if (filereader != null) {
                            try {
                                filereader.close();
                            } catch (IOException e2) {
                                LOG.warn("FileReader 닫기 실패", e2);
                            }
                        }
                    }
                }
            }

            return commInfo;

        } catch (Exception e) {
            LOG.error("getEasyPiPlcy error: {}", e.getMessage(), e);
            return null;
        }
    }
    
}
