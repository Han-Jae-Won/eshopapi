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

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.dsp.web.service.EventService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.event.AttendenceEventRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventPromotionBannerSVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventSVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventWinnerDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventWinnerRVO;

import lombok.extern.slf4j.Slf4j;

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

@Slf4j
@Service("DspEventServiceImpl")
public class EventServiceImpl implements EventService {
    /* Api 호출 URL */
    @Value("${api.dsp.url}")
    private String dspApiUrl;
    
    @Autowired
    private RestUtil restUtil;
    
    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emc.dsp.web.service.EventService#getEventList(com.kth.nkshop.emtc.domain.dsp.event.EventSVO)
    */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<PagingVO<EventRVO>> getEventList(EventSVO eventSvo) {
        RestResponse<PagingVO<EventRVO>> response = null;
        
        try {
            response = (RestResponse<PagingVO<EventRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/event/getEventList", eventSvo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            log.warn(e.getMessage(), e);
        }
        return response;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.EventService#getEventDetail(com.kth.nkshop.emtc.domain.dsp.event.EventSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<EventDetailRVO> getEventDetail(EventSVO eventSvo) {
        RestResponse<EventDetailRVO> response = null;
        
        try {
            response = (RestResponse<EventDetailRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/event/getEventDetail", eventSvo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            log.warn(e.getMessage(), e);
        }
        return response;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<AttendenceEventRVO> getAttendanceEventDetail(EventSVO eventSvo) {
    	RestResponse<AttendenceEventRVO> response = null;
    	try {
            response = (RestResponse<AttendenceEventRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/event/getAttendanceEventDetail", eventSvo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            log.warn(e.getMessage(), e);
        }
        return response;
    }
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.EventService#getEventWinnerList(com.kth.nkshop.emtc.domain.dsp.event.EventSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<PagingVO<EventWinnerRVO>> getEventWinnerList(EventSVO eventSvo) {
        RestResponse<PagingVO<EventWinnerRVO>> response = null;
        
        try {
            response = (RestResponse<PagingVO<EventWinnerRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/event/getEventWinnerList", eventSvo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            log.warn(e.getMessage(), e);
        }
        return response;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.EventService#getEventWinnerDetail(com.kth.nkshop.emtc.domain.dsp.event.EventSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<EventWinnerDetailRVO> getEventWinnerDetail(EventSVO eventSvo) {
        RestResponse<EventWinnerDetailRVO> response = null;
        
        try {
            response = (RestResponse<EventWinnerDetailRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/event/getEventWinnerDetail", eventSvo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            log.warn(e.getMessage(), e);
        }
        return response;
    }

    /**
     * {@inheritDoc}
     *
     * @author removealot
     * @since 2019. 5. 24.
     * @param svo
     * @return
     */
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<List<EventRVO>> getPromotionBannerList(EventPromotionBannerSVO svo) {
		RestResponse<List<EventRVO>> response = null;
        try {
			response = (RestResponse<List<EventRVO>>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/event/getPromotionBannerList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            log.warn(e.getMessage(), e);
        }
        return response;
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<Boolean> checkMyEventWin(EventSVO svo) {
		RestResponse<Boolean> response = null;
		try {
			response = (RestResponse<Boolean>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/event/checkMyEventWin", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            log.warn(e.getMessage(), e);
        }
        return response;
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<String> getAttendenceEvent(EventSVO svo) {
		RestResponse<String> response = null;
		try {
			response = (RestResponse<String>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/event/getAttendenceEvent", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            log.warn(e.getMessage(), e);
        }
        return response;
	}
}
