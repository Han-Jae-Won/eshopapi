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

package com.kth.nkshop.emtc.dsp.api.controller;

import java.util.List;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.survey.SurveyInfoSVO;
import com.kth.nkshop.emtc.domain.dsp.event.AttendenceEventRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventPromotionBannerSVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventSVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventWinnerDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventWinnerRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.dsp.api.service.EventService;
import com.kth.nkshop.emtc.dsp.api.service.PromotionService;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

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

@RestController
@RequestMapping("/api/event")
public class EventApiController extends DefaultAPIController {
    private static final Logger LOG = LoggerFactory.getLogger(DisplayApiController.class);
    
    @Autowired
    private MessageSource messageSource;
    
    @Autowired
    private EventService eventService;
    
    @Autowired
    private PromotionService promotionService;
    
    @ApiOperation(value = "이벤트 조회", notes = "이벤트 목록을 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getEventList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = EventRVO.class)
    })
    public RestResponse<PagingVO<EventRVO>> getEventList(@Valid @RequestBody EventSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
		
		PagingVO<EventRVO> rvoList = eventService.getEventList(svo);
		RestResponse<PagingVO<EventRVO>> restResponse = new RestResponse<>();
        
        if(rvoList != null && rvoList.getList() != null && rvoList.getList().size() > 0) {
        	restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvoList);
        }else{
        	restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("카테고리가 존재하지 않습니다.");
        }
        return restResponse;
    }
    
    @ApiOperation(value = "이벤트 상세조회", notes = "이벤트를 상세조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getEventDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = EventDetailRVO.class)
    })
    public RestResponse<EventDetailRVO> getEventDetail(@Valid @RequestBody EventSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        EventDetailRVO eventDetailRvo = eventService.getEventDetail(svo);
        
        if(eventDetailRvo != null) {
            return new RestResponse<>(eventDetailRvo, HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "출석체크 이벤트 상세조회", notes = "출석체크 이벤트를 상세조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getAttendanceEventDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = AttendenceEventRVO.class)
    })
    public RestResponse<AttendenceEventRVO> getAttendanceEventDetail(@Valid @RequestBody EventSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        AttendenceEventRVO attendenceEventDetailRvo = eventService.getAttendanceEventDetail(svo);
        
        if(attendenceEventDetailRvo != null) {
            return new RestResponse<>(attendenceEventDetailRvo, HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "당첨자발표 목록조회", notes = "당첨자발표 목록을 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getEventWinnerList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = DisplayTemplateRVO.class)
    })
    public RestResponse<PagingVO<EventWinnerRVO>> getEventWinnerList(@Valid @RequestBody EventSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        PagingVO<EventWinnerRVO> rvoList = eventService.getEventWinnerList(svo);
		RestResponse<PagingVO<EventWinnerRVO>> restResponse = new RestResponse<>();
        
        if(rvoList != null && rvoList.getList() != null && rvoList.getList().size() > 0) {
        	restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvoList);
        }else{
        	restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("데이터가 존재하지 않습니다.");
        }
        return restResponse;
    }
    
    @ApiOperation(value = "당첨자발표 상세조회", notes = "당첨자발표를 상세조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getEventWinnerDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = DisplayTemplateRVO.class)
    })
    public RestResponse<EventWinnerDetailRVO> getEventWinnerDetail(@Valid @RequestBody EventSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        EventWinnerDetailRVO eventWinnerDetailRvo = eventService.getEventWinnerDetail(svo);
        
        if(eventWinnerDetailRvo != null) {
            return new RestResponse<>(eventWinnerDetailRvo, HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "프로모션 배너 조회", notes = "프로모션 배너를 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getPromotionBannerList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = EventRVO.class)
    })
    public RestResponse<List<EventRVO>> getPromotionBannerList(@Valid @RequestBody EventPromotionBannerSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        List<EventRVO> rvoList = eventService.getPromotionBannerList(svo);
        
        if(rvoList != null && rvoList.size() > 0) {
            return new RestResponse<>(rvoList, HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "나의 당첨여부 확인", notes = "나의 당첨여부를 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/checkMyEventWin", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<Boolean> checkMyEventWin(@Valid @RequestBody EventSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        Boolean winYn = eventService.checkMyEventWin(svo);
        
//        if(rvoList != null && rvoList.size() > 0) {
//            return new RestResponse<>(rvoList, HttpStatus.OK, messageSource);
//        }else{
//            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
//        }
        return new RestResponse<>(winYn, HttpStatus.OK, messageSource);
    }
    
    @ApiOperation(value = "출석체크 이벤트 조회", notes = "출석체크 이벤트를 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getAttendenceEvent", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<String> getAttendenceEvent(@Valid @RequestBody EventSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        String attendence = eventService.getAttendenceEvent(svo);
        
        if(attendence != null) {
        	return new RestResponse<>(attendence, HttpStatus.OK, messageSource);
        }else{
        	return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "설문조사", notes = "설문조사 내역 저장.", response =Boolean.class)
    @RequestMapping(value = "/surveyInsert", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "저장결과", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> surveyInsert(@Valid @RequestBody SurveyInfoSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        if(eventService.insertSurvey(svo)) {
			return new RestResponse<>(HttpStatus.OK, messageSource);
		}
        
        return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    }
    
}
