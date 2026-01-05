/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emc.cstord.web.controller;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.SecureRandom;
import java.util.List;
import java.util.Random;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.UrlValidator;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionPasswordCmpnRVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.JwtUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.impl.LoginServiceImpl;
import com.kth.nkshop.emtc.domain.common.TooltipRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emc.common.auth.TokenService;

/**
 * [class 설명]
 *
 * @author theonesangdy
 * @since 2019.03.08
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.08    theonesangdy        최초작성
 * 2019.03.19    이세훈          목록조회, 삭제
 *      </pre>
 */
@RestController
public class LoginController extends CustOrdDefaultEMCController {

    private static final Logger LOG = LoggerFactory.getLogger(LoginController.class);

    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private LoginServiceImpl loginService;
    
    @Autowired
    private TokenService tokenService;

    @Autowired
    private CustomerService customerService;

    // 접속 기기에 따로 접속 URL을 변경한다.
    @RequestMapping(value = "/loginPage")
    public ModelAndView loginPage(HttpServletRequest request, HttpServletResponse response,
            @RequestParam(value="isIos",  required=false, defaultValue="") String isIos,
            @RequestParam(value="p",  required=false, defaultValue="") String findPw,
            @RequestParam(value="m",  required=false, defaultValue="") String uLogin) throws ViewException, UnsupportedEncodingException {

    	boolean isLogin = checkLogin();
    	
        // 로그인 페이지 진입 시, 만료시간 30분짜리 랜덤쿠키 생성
    	String guid = CommonUtil.guid();
    	String rndTkn = jwtUtil.mkRndTkn(guid);
    	LOG.info("############ loginPage call guid ({}) rndTkn ({})", guid, rndTkn);
    	
    	tokenService.writeRndTkn(guid, rndTkn); // 랜덤 토큰 redis 저장
    	CommonUtil.setCookie(response, "rndTkn", rndTkn, -1); // 랜덤 토큰 쿠키 저장
    	
    	// 아이폰으로 로그인 화면 진입 시 로그아웃처리
        if (StringUtils.isNotEmpty(isIos) && DeviceUtil.getDeviceDetail(request).equals(isIos)) {
        	HttpSession session = request.getSession(false);

            CommonUtil.removeCookie(response, "nkat");
            CommonUtil.removeCookie(response, "nkrt");

            // 세션 삭제
            if(session != null){
                session.invalidate();
            }

            isLogin = false;
        }

        CustomModelAndView mav = null;
        if ( "EC".equals(DeviceUtil.getDevice(request))) {
        	mav = new CustomModelAndView(isLogin, staticUrlManager, getECBasicInfo());
        }else {
        	mav = new CustomModelAndView(isLogin, staticUrlManager, getMCBasicInfo());
        }

        //String accessToken = CommonUtil.getCookie(request, "nkat");
        //boolean validToken = jwtUtil.isValidToken(accessToken);

        LOG.debug(">>>>> Referer=[{}]", request.getHeader("Referer"));
        LOG.info(">>>>> loginPage isLogin ({}) refere ({})", isLogin, request.getHeader("Referer"));
        LOG.info(">>>>> loginPage isLogin ({}) reqUri ({})", isLogin, request.getRequestURI());

        // KSHOPSR-8739 비밀번호 변경 프로모션
        PromotionPasswordCmpnRVO pwdCmpnRVO = null;
        try {
            pwdCmpnRVO = customerService.getPromotionPasswordCmpnInfo();
            mav.addObject("pwdCmpnRVO", pwdCmpnRVO);
        } catch (Exception e) {
            LOG.error(e.getMessage(), e);
        }

        if (isLogin) {
            LOG.debug(">>>>> TOKEN is Valid!!!!");
            String referer = request.getHeader("Referer");

            try {
                if(referer == null || referer.equals("")) {
                    response.sendRedirect(jwtUtil.getIndexUrl(request));
                }else {
                    response.sendRedirect(referer.replaceAll("[\\r\\n]",""));
                }
            } catch (IOException e) {
            	LOG.error("리다이렉트 오류", e);
                throw new ViewException("리다이렉트 오류");
            }
        }

        LOG.debug("DeviceUtil.getDevice(request):"+DeviceUtil.getDevice(request));

        if ("EC".equals(DeviceUtil.getDevice(request))) {
        	if(StringUtils.isNotEmpty(findPw) && "findPw".equals(findPw)){
        		mav.addObject("findPw", "Y");
        	}
            LOG.debug("this request is by EC");
            mav.setViewName("ec/customer/login");

        } else {
        	if(StringUtils.isNotEmpty(uLogin) && "uLogin".equals(uLogin)){
        		mav.addObject("uLogin", "Y");
        	}
        	
        	// 2022.06 KSHOPSR-6937 로그인 마케팅 문구 조회
        	/*CommCodeVO commCodeVO = new CommCodeVO();
            commCodeVO.setCodeGrpId("EMC_MKT_DSP");
            commCodeVO.setCode("MKT_LOGIN_MSG");
        	
            List<CommCodeVO> codeList = loginService.getBoCodeList(commCodeVO);
            
            LOG.info("codeList : {}", codeList);
            
            mav.addObject("codeList", codeList);*/
        	// KSHOPSR-6943 [MC] 로그인/가입완료 화면 마케팅 노출 관리
            TooltipRVO tooltipRVO = new TooltipRVO();
        	tooltipRVO.setTltpTpCd("T01");
        	
            List<TooltipRVO> tooltipList = loginService.getTooltipList(tooltipRVO);
            TooltipRVO tooltip = null;
            
            if(tooltipList != null && tooltipList.size() > 0) {
            	int tooltipListSize = tooltipList.size();
	            int randNum = 0;
	            
	            if (tooltipListSize > 1) {
	                randNum = new SecureRandom().nextInt(tooltipListSize); // 난수
	            }
	            
	            tooltip = tooltipList.get(randNum);
	            tooltip.setTltpCnn(StringUtil.unEscapeString(tooltip.getTltpCnn()));
            }
            
            LOG.info("tooltip : {}", tooltip);
            
            mav.addObject("tooltip", tooltip);
            
            LOG.debug("this request is by MC");
            mav.setViewName("mc/customer/login");
        }

        mav.addObject("redirectUrl", UrlValidator.validateRedirectUrl(request.getParameter("redirectUrl")));
        mav.addObject("said", request.getParameter("said"));
        LOG.info(">>>>> loginPage said ({})", request.getParameter("said"));
        return mav;
    }



}