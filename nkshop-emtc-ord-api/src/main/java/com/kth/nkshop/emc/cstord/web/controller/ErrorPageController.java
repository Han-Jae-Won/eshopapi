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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2019. 5. 2.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 2.    pecman        최초작성
 *      </pre>
 */
@Controller
public class ErrorPageController{

    private static final Logger LOG = LoggerFactory.getLogger(ErrorPageController.class);
    
    @Autowired
    private StaticUrlManager staticUrlManager;
    
    @RequestMapping(value="/error404")
    public ModelAndView error(HttpServletRequest request) throws RestException, ViewException{
    	LOG.debug("request.getHeader(Accept)="+request.getHeader("Accept"));
        LOG.debug("request.getContentType()="+request.getContentType());
        LOG.debug("request.getRequestURI()="+request.getRequestURI());
        LOG.debug("request.getContextPath()="+request.getContextPath());
        LOG.debug("request.getRequestURL()="+request.getRequestURL().toString());

        if (CommonUtil.nvl(request.getContentType()).contains("application/json")) {
            throw new RestException(HttpStatus.NOT_FOUND, "요청하신 API를 찾을 수 없습니다.");
        }else {
        	CustomModelAndView mv = new CustomModelAndView(staticUrlManager);
        	
        	// 페이북 오류인경우 별도 페이지로 이동 
        	String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
        	if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
        		mv.setViewName("/error/paybooc_mc");
        	} else {
	        	if(DeviceUtil.getDevice(request).equals("EC")) {
	        		mv.setViewName("/error/404_ec");
	        	}else {
	        		mv.setViewName("/error/404_mc");
	        	}
        	}
        	
        	return mv;
        }
    }
    
    @RequestMapping(value="/error500")
    public ModelAndView error500(HttpServletRequest request) throws RestException, ViewException{
    	LOG.debug("request.getContentType()="+request.getContentType());
        LOG.debug("request.getRequestURI()="+request.getRequestURI());
        LOG.debug("request.getContextPath()="+request.getContextPath());
        LOG.debug("request.getRequestURL()="+request.getRequestURL().toString());

        if (CommonUtil.nvl(request.getContentType()).contains("application/json")) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오류가 발생했습니다.");
        }else {
        	CustomModelAndView mv = new CustomModelAndView(staticUrlManager);
        	
        	// 페이북 오류인경우 별도 페이지로 이동 
        	String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
        	if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
        		mv.setViewName("/error/paybooc_mc");
        	} else {
	        	if(DeviceUtil.getDevice(request).equals("EC")) {
	        		mv.setViewName("/error/500_ec");
	        	}else {
	        		mv.setViewName("/error/500_mc");
	        	}
        	}
        	
        	return mv;
        }
    }
    
    
    @RequestMapping(value="/allianceError")
    public ModelAndView allianceError(HttpServletRequest request) throws RestException, ViewException{
    	LOG.debug("request.getContentType()="+request.getContentType());
        LOG.debug("request.getRequestURI()="+request.getRequestURI());
        LOG.debug("request.getContextPath()="+request.getContextPath());
        LOG.debug("request.getRequestURL()="+request.getRequestURL().toString());

        if (CommonUtil.nvl(request.getContentType()).contains("application/json")) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오류가 발생했습니다.");
        }else {
        	CustomModelAndView mv = new CustomModelAndView(staticUrlManager);
        	mv.setViewName("/error/paybooc_mc");
        	return mv;
        }
    }
    
    /*
    @RequestMapping("/error")
    public ModelAndView handleError(HttpServletRequest request) throws RestException{
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        LOG.debug("called handleError");
        CustomModelAndView mv = new CustomModelAndView(staticUrlManager);
        
        if (status != null) {
        	
            Integer statusCode = Integer.valueOf(status.toString());    
            if(statusCode == HttpStatus.NOT_FOUND.value()) {
            	
            	if (CommonUtil.nvl(request.getContentType()).contains("application/json")) {
                    throw new RestException(HttpStatus.NOT_FOUND, "요청하신 API를 찾을 수 없습니다.1");
                }else {
	            	if(DeviceUtil.getDevice(request).equals("EC")) {
	            		mv.setViewName("/error/404_ec");
	            	}else {
	            		mv.setViewName("/error/404_mc");
	            	}
                }
            }
            else if(statusCode == HttpStatus.INTERNAL_SERVER_ERROR.value()) {
            	
            	if (CommonUtil.nvl(request.getContentType()).contains("application/json")) {
                    throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "요청하신 API를 찾을 수 없습니다.1");
                }else {
	            	if(DeviceUtil.getDevice(request).equals("EC")) {
	            		mv.setViewName("/error/500_ec");
	            	}else {
	            		mv.setViewName("/error/500_mc");
	            	}
                }
            }
        }
        
        return mv;
    }

	@Override
	public String getErrorPath() {
		// TODO Auto-generated method stub
		return null;
	}
    */
}
