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
package com.kth.nkshop.emc.cstord.web.controller;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMBSCouponSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponCancelSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponStatusSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.MhowsRequestResponse;
import com.kth.nkshop.emtc.domain.ord.ecoupon.RequestEcouponSVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author changhohur
 * @since 2018. 12. 3.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 3.    changhohur        최초작성
 *      </pre>
 */
@Controller
@RequestMapping(value = "/web/api/test")
@Api(value = "/web/api/test")
public class TestController {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(TestController.class);

    /**
     * post parameter를 key-value 형태로 받는 방법
     * 
     * @param reqParam
     * @param model
     * @return
     * @throws JsonProcessingException
     */
//    @RequestMapping(value = "/")
    public ModelAndView root(HttpServletRequest request) {
        LOG.info(" order index.");
        /*
        HttpSession session = request.getSession();
        String userName = (String)session.getAttribute("custNameTest");
        String userGrade = (String)session.getAttribute("custGradeTest");
        */
        String userName = SessionUtil.getCstNm();
        String userGrade = SessionUtil.getCstGdTpCd();
        
        LOG.debug("SessionId:"+SessionUtil.getSessionId());
        
        ModelAndView mav = new ModelAndView("index");
        mav.addObject("testUserName", userName);
        mav.addObject("testUserGrade", userGrade);
        return mav;

    } 
    
    /**
     * post parameter를 key-value 형태로 받는 방법
     * 
     * @param reqParam
     * @param model
     * @return
     * @throws JsonProcessingException
     */
    @RequestMapping(value = "/test")
    public ModelAndView test(HttpServletRequest request) {
        LOG.info(" order test.");
        /*
        HttpSession session = request.getSession();
        String userName = (String)session.getAttribute("custNameTest");
        String userGrade = (String)session.getAttribute("custGradeTest");
        */
        String userName = SessionUtil.getCstNm();
        String userGrade = SessionUtil.getCstGdTpCd();
        
        ModelAndView mav = new ModelAndView("test");
        mav.addObject("testUserName", userName);
        mav.addObject("testUserGrade", userGrade);
        return mav;
    }
    
    @Autowired
    private RestUtil restUtil;
    
    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;
    
    @Value("${spring.profiles.active}")
	String activeProfile = "";
    
    @ApiOperation(value = "E쿠폰 전송요청", notes = "E쿠폰 전송요청을 한다.(request.asp)")
    @RequestMapping(value = "/requestEcoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "E쿠폰 전송요청")
    })
    @ResponseBody
    public RestResponse<MhowsRequestResponse> requestEcoupon(@Valid @RequestBody RequestEcouponSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        LOG.debug("springActiveProfile : {}", activeProfile);
        
        OrderUtil.setLoginInfo(svo);
        
        RestResponse<MhowsRequestResponse> restResponse = new RestResponse<>();
        if (activeProfile.contentEquals("local")
                || activeProfile.contentEquals("dev")
                || activeProfile.contentEquals("tb")
                || activeProfile.contentEquals("stage")
                || activeProfile.contentEquals("stage2")
                ) {
        	restResponse = ((ResponseEntity<RestResponse<MhowsRequestResponse>>) restUtil.sendPOSTRestFul(ordApiUrl + "/ecoupon/requestEcoupon", svo, RestResponse.class, restUtil.getHeader())).getBody();
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "E쿠폰 취소요청", notes = "E쿠폰 취소를 요청 한다.(coupon_cancel.asp)")
    @RequestMapping(value = "/cancelEcoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "E쿠폰 전송요청")
    })
    @ResponseBody
    public RestResponse<MhowsRequestResponse> cancelEcoupon(@Valid @RequestBody EcouponCancelSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        LOG.debug("springActiveProfile : {}", activeProfile);
        
        OrderUtil.setLoginInfo(svo);
        
        RestResponse<MhowsRequestResponse> restResponse = new RestResponse<>();
        if (activeProfile.contentEquals("local")
                || activeProfile.contentEquals("dev")
                || activeProfile.contentEquals("tb")
                || activeProfile.contentEquals("stage")
                || activeProfile.contentEquals("stage2")
                ) {
        	restResponse = ((ResponseEntity<RestResponse<MhowsRequestResponse>>) restUtil.sendPOSTRestFul(ordApiUrl + "/ecoupon/cancelEcoupon", svo, RestResponse.class, restUtil.getHeader())).getBody();
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "E쿠폰 상태조회", notes = "E쿠폰 상태를 요청 한다.(coupon_status.asp)")
    @RequestMapping(value = "/getEcouponStatus", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "E쿠폰 전송요청")
    })
    @ResponseBody
    public RestResponse<MhowsRequestResponse> getEcouponStatus(@Valid @RequestBody EcouponStatusSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        LOG.debug("springActiveProfile : {}", activeProfile);
        
        OrderUtil.setLoginInfo(svo);
        
        RestResponse<MhowsRequestResponse> restResponse = new RestResponse<>();
        if (activeProfile.contentEquals("local")
                || activeProfile.contentEquals("dev")
                || activeProfile.contentEquals("tb")
                || activeProfile.contentEquals("stage")
                || activeProfile.contentEquals("stage2")
                ) {
        	restResponse = ((ResponseEntity<RestResponse<MhowsRequestResponse>>) restUtil.sendPOSTRestFul(ordApiUrl + "/ecoupon/getEcouponStatus", svo, RestResponse.class, restUtil.getHeader())).getBody();
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "E쿠폰 단일쿠폰상세", notes = "E쿠폰 단일쿠폰상세를 요청 한다.(0451 coupon)")
    @RequestMapping(value = "/getCouponInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "E쿠폰 전송요청")
    })
    @ResponseBody
    public RestResponse<MhowsRequestResponse> getCouponInfo(@Valid @RequestBody GiftiShowMBSCouponSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        LOG.debug("springActiveProfile : {}", activeProfile);
        
        OrderUtil.setLoginInfo(svo);
        
        RestResponse<MhowsRequestResponse> restResponse = new RestResponse<>();
        if (activeProfile.contentEquals("local")
                || activeProfile.contentEquals("dev")
                || activeProfile.contentEquals("tb")
                || activeProfile.contentEquals("stage")
                || activeProfile.contentEquals("stage2")
                ) {
        	restResponse = ((ResponseEntity<RestResponse<MhowsRequestResponse>>) restUtil.sendPOSTRestFul(ordApiUrl + "/api/giftbox/getCouponInfo", svo, RestResponse.class, restUtil.getHeader())).getBody();
        }
        
        return restResponse;
    }

}
