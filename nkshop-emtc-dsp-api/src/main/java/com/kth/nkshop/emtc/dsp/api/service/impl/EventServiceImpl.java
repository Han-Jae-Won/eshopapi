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

import static com.kth.nkshop.emc.common.util.CodeConstants.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.survey.SurveyInfoSVO;
import com.kth.nkshop.emtc.domain.dsp.event.ApplicationEventRVO;
import com.kth.nkshop.emtc.domain.dsp.event.AttendenceEventRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventPromotionBannerSVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventSVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventWinnerDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventWinnerRVO;
import com.kth.nkshop.emtc.domain.dsp.event.NoticeEventRVO;
import com.kth.nkshop.emtc.domain.dsp.event.SurveyEventRVO;
import com.kth.nkshop.emtc.domain.dsp.event.SurveyEventResultRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionRVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.EventDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.PromotionDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.PromotionMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.EventService;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 5. 7.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 7.    JoHyunChul        최초작성
 *      </pre>
 */

@Service
public class EventServiceImpl implements EventService {
    @Autowired
    private EventDspDbMapper eventDspDbMapper;
    
    @Autowired
    private PromotionDspDbMapper promotionDspDbMapper;
    
    @Autowired
    PromotionMainDbMapper mainDbMapper;
    
    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.dsp.api.service.EventService#getEventList(com.kth.nkshop.emtc.domain.dsp.event.EventSVO)
    */
    @Override
    public PagingVO<EventRVO> getEventList(EventSVO svo) {
    	
    	PagingVO<EventRVO> pagingVO = new PagingVO<>(svo, eventDspDbMapper.selectEventCount(svo));
		List<EventRVO> eventList = eventDspDbMapper.selectEventList(svo);
		for(EventRVO ele : eventList) {
			ele.setEventNm(StringUtil.unEscapeString(ele.getEventNm()));
			ele.setEventSmplCmmt(StringUtil.unEscapeString(ele.getEventSmplCmmt()));
		}
    	pagingVO.setList(eventList);

		return pagingVO;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.EventService#getEventDetail(com.kth.nkshop.emtc.domain.dsp.event.EventSVO)
     */
    @Override
    public EventDetailRVO getEventDetail(EventSVO svo) {
        EventDetailRVO detailRvo = eventDspDbMapper.selectEventDetail(svo);
        detailRvo.setEventNm(StringUtil.unEscapeString(detailRvo.getEventNm()));
        detailRvo.setEventSmplCmmt(StringUtil.unEscapeString(detailRvo.getEventSmplCmmt()));
        
        if("001".equals(detailRvo.getEventClsfCd())) {
            // 공지형
            NoticeEventRVO noticeEvent = eventDspDbMapper.selectNoticeEvent(svo);
        	noticeEvent.setEcCtntHtmlCnn(StringUtil.unEscapeString(noticeEvent.getEcCtntHtmlCnn()));
        	noticeEvent.setMcCtntHtmlCnn(StringUtil.unEscapeString(noticeEvent.getMcCtntHtmlCnn()));
            detailRvo.setNoticeEvent(noticeEvent);
        } else if("002".equals(detailRvo.getEventClsfCd())) {
            // 응모형
            ApplicationEventRVO applicationEvent = eventDspDbMapper.selectApplicationEvent(svo);
        	applicationEvent.setEcCtntHtmlCnn(StringUtil.unEscapeString(applicationEvent.getEcCtntHtmlCnn()));
        	applicationEvent.setMcCtntHtmlCnn(StringUtil.unEscapeString(applicationEvent.getMcCtntHtmlCnn()));
            applicationEvent.setPrinfoClltAgrmCnn(StringUtil.unEscapeString(applicationEvent.getPrinfoClltAgrmCnn()));
            applicationEvent.setPrinfoClltChcCnn(StringUtil.unEscapeString(applicationEvent.getPrinfoClltChcCnn()));
            applicationEvent.setPrinfoHngTragCnn(StringUtil.unEscapeString(applicationEvent.getPrinfoHngTragCnn()));
            applicationEvent.setPrinfoPrvsAgrmCnn(StringUtil.unEscapeString(applicationEvent.getPrinfoPrvsAgrmCnn()));
            applicationEvent.setPrinfoPrvsChcCnn(StringUtil.unEscapeString(applicationEvent.getPrinfoPrvsChcCnn()));
            applicationEvent.setMngmPolcyAgrmCnn(StringUtil.unEscapeString(applicationEvent.getMngmPolcyAgrmCnn()));
            applicationEvent.setEtcAgrmArcCnn(StringUtil.unEscapeString(applicationEvent.getEtcAgrmArcCnn()));
            detailRvo.setApplicationEvent(applicationEvent);
            //프로모션 정보 조회 : 응모시 바로 쿠폰발행 행사인지 검증
        	EventValidationSVO validationSvo = new EventValidationSVO();
        	validationSvo.setIntgEventId(detailRvo.getIntgEventId());
            validationSvo.setEventBnftPrvsTpCd(EVENT_BNFT_PRVS_TP_CD_10);	//행사혜택제공구분코드: 일반
            validationSvo.setOfrPrvsMtdTpCd(OFR_PRVS_MTD_TP_CD_10);			//오퍼제공방식구분코드 : 시스템자동
            validationSvo.setOfrPrvsPntmTpCd(OFR_PRVS_PNTM_TP_CD_13);		//오퍼제공시점구분코드 : 응모시
            validationSvo.setBhvrTpCd(BHVR_TP_CD_20);						//행동구분코드 : 비구매
            validationSvo.setBhvrTpDtlCd(BHVR_TP_DTL_CD_18);				//행동구분상세코드 : 이벤트응모
            validationSvo.setOfrClsClsfCd(OFR_CLS_CLSF_CD_50);				//오퍼분류유형코드 : 쿠폰
            PromotionRVO promotion = promotionDspDbMapper.getPromotionInfo(validationSvo); 
            detailRvo.setCpnId(promotion == null ? null : promotion.getCpnId());
        } else if("003".equals(detailRvo.getEventClsfCd())) {
            // 퀴즈형
            SurveyEventRVO surveyEvent = eventDspDbMapper.selectSurveyEvent(svo);
        	surveyEvent.setEcCtntHtmlCnn(StringUtil.unEscapeString(surveyEvent.getEcCtntHtmlCnn()));
        	surveyEvent.setMcCtntHtmlCnn(StringUtil.unEscapeString(surveyEvent.getMcCtntHtmlCnn()));
            detailRvo.setSurveyEvent(surveyEvent);
            if(ANS_CLSF_CD_01.equals(surveyEvent.getAnsClsfCd())) {
            	List<SurveyEventResultRVO> surveyEventResult = eventDspDbMapper.selectSurveyEventResult(svo);
            	int totalCount = 0;
            	if(surveyEventResult.size() > 0) {
            		for(SurveyEventResultRVO ele : surveyEventResult) {
            			totalCount += ele.getCount();
            		}
            	}
        		for(int i=0; i<surveyEvent.getAnsArcCunt(); i++) {
        			if(i >= surveyEventResult.size()) {
        				SurveyEventResultRVO temp = new SurveyEventResultRVO();
        				temp.setCstAplctInputVal(Integer.toString(i+1));
        				temp.setPercentage(new BigDecimal(0));
        				surveyEventResult.add(i, temp);
        			}else {
        				SurveyEventResultRVO ele = surveyEventResult.get(i);
            			if(Integer.parseInt(ele.getCstAplctInputVal()) == i+1) {
            				BigDecimal percentage = new BigDecimal(ele.getCount()).divide(new BigDecimal(totalCount), 2, BigDecimal.ROUND_HALF_UP);
                			ele.setPercentage(percentage.multiply(new BigDecimal(100)));
            			}else {
            				SurveyEventResultRVO temp = new SurveyEventResultRVO();
            				temp.setCstAplctInputVal(Integer.toString(i+1));
            				temp.setPercentage(new BigDecimal(0));
            				surveyEventResult.add(i, temp);
            			}
        			}
        		}
        		LocalDateTime localDateTime = LocalDateTime.now();
        		surveyEventResult.get(0).setStandardHour(localDateTime.minusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            	detailRvo.setSurveyEventResult(surveyEventResult);
            }
        }
        return detailRvo;
    }

    @Override
    public AttendenceEventRVO getAttendanceEventDetail(EventSVO svo) {
//    	AttendenceEventRVO attendenceEventRvo = eventDspDbMapper.selectAttendanceEventDetail(svo);
    	AttendenceEventRVO attendenceEventRvo = mainDbMapper.getEventPrtcYn(svo);
    	
    	return attendenceEventRvo;
    }
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.EventService#getEventWinnerList(com.kth.nkshop.emtc.domain.dsp.event.EventSVO)
     */
    @Override
    public PagingVO<EventWinnerRVO> getEventWinnerList(EventSVO svo) {
    	PagingVO<EventWinnerRVO> pagingVO = new PagingVO<>(svo, eventDspDbMapper.selectEventWinnerCount(svo));
		pagingVO.setList(eventDspDbMapper.selectEventWinnerList(svo));

		return pagingVO;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.EventService#getEventWinnerDetail(com.kth.nkshop.emtc.domain.dsp.event.EventSVO)
     */
    @Override
    public EventWinnerDetailRVO getEventWinnerDetail(EventSVO svo) {
    	EventWinnerDetailRVO eventWinnerDetail = eventDspDbMapper.getEventWinnerDetail(svo);
    	if(eventWinnerDetail != null) {
    		if(StringUtil.isNotEmpty(eventWinnerDetail.getEventCnn())) {
        		eventWinnerDetail.setEventCnn(StringUtil.unEscapeString(eventWinnerDetail.getEventCnn()));
        	}
        	if(eventWinnerDetail.getCustomerWinnerList().size() > 0) {
        		for(CustomerRVO ele : eventWinnerDetail.getCustomerWinnerList()) {
        			ele.setCustNm(ele.getCustNm().substring(0, 1) + "**");
        			ele.setWebMmrId(ele.getWebMmrId().substring(0, 2) + "**");
        		}
        	}
    	}
        return eventWinnerDetail;
    }

    @Override
    public List<EventRVO> getPromotionBannerList(EventPromotionBannerSVO svo) {
    	return eventDspDbMapper.getPromotionBannerList(svo);
    }
    
    @Override
	public Boolean checkMyEventWin(EventSVO svo) {
		int result = eventDspDbMapper.selectMyEventWin(svo);
		return result > 0 ? true : false;
	}
    
    @Override
	public String getAttendenceEvent(EventSVO svo) {
		return eventDspDbMapper.selectAttendenceEvent(svo);
	}
    
    @Override
    public List<EventRVO> selectEventListForSearch(EventPromotionBannerSVO svo) {
    	return eventDspDbMapper.selectEventListForSearch(svo);
    }

	@Override
	public boolean insertSurvey(SurveyInfoSVO svo) {
		return mainDbMapper.insertSurvey(svo) > 0 ? true : false;
	}
}
