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
package com.kth.nkshop.emc.cstord.web.controller.emc;

import java.util.Date;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.tvapp.util.DateUtil;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;

import com.kth.nkshop.emc.cstord.web.service.SurveyService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.survey.SurveyInfoSVO;

/**
 * [class 설명] 
 *
 * @author leewo
 * @since 2021. 9. 6.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2021. 9. 6.    leewo        최초작성
 *      </pre>
 */

@RestController("CstSurveyEMCController")
@RequestMapping(value = "/survey")
@Api(value = "/survey")
public class SurveyEMCController extends CustOrdDefaultEMCController {
	
	@Autowired
    StaticUrlManager staticUrlManager;
	
	@Autowired
	SurveyService surveyService;

    @ApiOperation(value = "설문기간 종료 시 종료페이지 이동", notes = "설문기간 지나면 종료페이지로 이동합니다.")
	@RequestMapping("/main")
    @ApiResponses({@ApiResponse(code = 200, message = "종료페이지")})
    public ModelAndView surveyMain(HttpServletRequest request) throws ViewException {
		CustomModelAndView mv = new CustomModelAndView(staticUrlManager, getMCBasicInfo());
		
		// 설문기간 지나면 종료페이지로 이동하도록
		/*
		 * Date now = new Date(); Date endDtm = DateUtil.getDate("20210910235959",
		 * "yyyyMMddHHmmss"); if( now.after( endDtm ) ) {
		 * mv.setViewName("mc/survey/surveyEnd"); } else {
		 * mv.setViewName("mc/survey/surveyMain"); }
		 */
		mv.setViewName("mc/survey/surveyComplete");
		
		return mv;
	}

    @ApiOperation(value = "설문기간 종료 시 종료페이지 이동", notes = "설문기간 지나면 종료페이지로 이동합니다.")
	@RequestMapping("/surveyRequest")
    @ApiResponses({@ApiResponse(code = 200, message = "종료페이지")})
    public ModelAndView surveyRequest(HttpServletRequest request) throws ViewException {
		CustomModelAndView mv = new CustomModelAndView(staticUrlManager, getMCBasicInfo());
		
		// 설문기간 지나면 종료페이지로 이동하도록
		/*
		 * Date now = new Date(); Date endDtm = DateUtil.getDate("20210910235959",
		 * "yyyyMMddHHmmss"); if( now.after( endDtm ) ) {
		 * mv.setViewName("mc/survey/surveyEnd"); } else {
		 * mv.setViewName("mc/survey/surveyRequest"); }
		 */
		mv.setViewName("mc/survey/surveyComplete");
		
		return mv;
	}

    @ApiOperation(value = "설문조사", notes = "설문조사 내역 저장.")
	@RequestMapping("/submitSurvey")
    @ApiResponses({
            @ApiResponse(code = 200, message = "저장결과")
    })
	@ResponseBody
	public RestResponse<?> submitSurvey(@Valid @RequestBody SurveyInfoSVO svo) throws RestException {
		// 등록 로직
		return surveyService.surveyInfoInsert(svo);
	}

    @ApiOperation(value = "설문기간 종료 시 종료페이지 이동", notes = "설문기간 지나면 종료페이지로 이동합니다.")
	@RequestMapping("/complete")
    @ApiResponses({@ApiResponse(code = 200, message = "종료페이지")})
	public ModelAndView surveyComplete(HttpServletRequest request) throws ViewException {
		CustomModelAndView mv = new CustomModelAndView(staticUrlManager, getMCBasicInfo());
		
		// 설문기간 지나면 종료페이지로 이동하도록
		/*
		 * Date now = new Date(); Date endDtm = DateUtil.getDate("20210910235959",
		 * "yyyyMMddHHmmss"); if( now.after( endDtm ) ) {
		 * mv.setViewName("mc/survey/surveyEnd"); } else {
		 * mv.setViewName("mc/survey/surveyComplete"); }
		 */
		mv.setViewName("mc/survey/surveyComplete");
		
		return mv;
	}

}
