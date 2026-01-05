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
package com.kth.nkshop.emc.cstord.web.controller.emc;

import javax.servlet.http.HttpServletRequest;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emtc.domain.alphaPay.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;

import com.kth.nkshop.emc.cstord.web.service.MypageAlphaPayService;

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
 * 2020.03.23       mkkim           기존 - 무조건 세션 cstId로 변경 하여 셋팅 -> 비회원일때 null로 셋팅됨
 *                                  변경 - 세션이 있을때(회원) 일때만 세션에서 셋팅 하게 변경
 *      </pre>
 */
@RestController("CstMypageAlphaPayEMCController")
@RequestMapping(value = "/mypage/pay")
public class MypageAlphaPayEMCController extends CustOrdDefaultEMCController {

    private static final Logger LOG = LoggerFactory.getLogger(MypageAlphaPayEMCController.class);

    /* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    private MypageAlphaPayService mypageAlphaPayService;

    /* Api 호출 URL */
	@Value("${alphapay.api.url}")
	private String alphapayApiUrl;

    // 알파페이 관리 홈
    @RequestMapping(value = "/auth/main")
    public ModelAndView alphaPayMngMain(HttpServletRequest request) throws ViewException {
    	CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        String cstId = SessionUtil.getCstId();
        String device = DeviceUtil.getDevice(request);
        String bioMngYn = "N";

        if("APP".equalsIgnoreCase(device)) {
            String userAgent = CommonUtil.nvl(request.getHeader("user-agent")).toLowerCase();
            String appVerStr = "";
            int appVerNum = 0;
            int stIdx = userAgent.indexOf("appver=");

            if(stIdx > -1) {
                appVerStr = userAgent.substring(stIdx, userAgent.indexOf(";", stIdx)).replaceAll("[^0-9]", "");
            }

            if(!"".equals(appVerStr)) {
                appVerNum = Integer.parseInt(appVerStr);
            }

            if(appVerNum >= 283) {
                bioMngYn = "Y";
            }
        }

        mav.addObject("bioMngYn", bioMngYn);

        String pssSvo = "37";
        String alphaPayPssYN = "Y";

        try {
            alphaPayPssYN = mypageAlphaPayService.getAlphaPayPssYN(pssSvo);
        } catch (Exception e) {
            LOG.error("알파페이 장애상태 조회 오류 >>>>: {}", e.getMessage());
        }

        mav.addObject("alphaPayPssYN", alphaPayPssYN);

        // 브랜드페이 가입 여부 확인
        AlphaPayCstCtlVO svo = new AlphaPayCstCtlVO();
        svo.setCstId(cstId);

        try {
            AlphaPayCstCtlVO rvo = mypageAlphaPayService.selectAlphaPayUserInfo(svo);

            mav.addObject("userInfo", rvo);
        } catch(Exception e) {
            throw new ViewException(e.getMessage());
        }

        mav.setViewName("mc/mypage/alphaPayMain");

        return mav;
    }

    // 알파페이 결제관리 리스트
    @RequestMapping(value = "/auth/mnsList")
    public ModelAndView mnsList(HttpServletRequest request) throws ViewException{
    	CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
    	String cstId = SessionUtil.getCstId();

        try {
            // 기존 알파페이 가입 여부 확인
        	/*AlphaPaySchMemSVO svo     = new AlphaPaySchMemSVO();
        	svo.setUserId(SessionUtil.getCstId());
        	AlphaPayCustomerInfoRVO rvo = mypageAlphaPayService.searchAlphaPayUserInfo(svo);
            mav.addObject("userInfo",rvo);*/

        	// 브랜드페이 가입여부 및 상태 확인
            AlphaPayCstCtlVO svo = new AlphaPayCstCtlVO();
            svo.setCstId(cstId);

            AlphaPayCstCtlVO rvo = mypageAlphaPayService.selectAlphaPayUserInfo(svo);
            mav.addObject("userInfo", rvo);

            // 결제수단 조회
            AlphaPayCommonSVO methodSVO = new AlphaPayCommonSVO();
            methodSVO.setCustomerKey(cstId);
            AlphaPayMethodRVO methodRVO = mypageAlphaPayService.orderByMnsList(methodSVO);

            // rvo가 null이 아니거나 CSTID가 공백이 아니거나 탈퇴하지 않은 사용자인 경우
        	if(rvo != null && !"".equals(StringUtil.defaultString(rvo.getCstId(), "")) && "N".equals(StringUtil.defaultString(rvo.getWtwYn()))) {
                mav.addObject("cardList", methodRVO.getCards());
        		mav.addObject("bankList", methodRVO.getAccounts());
        	} else {
        		mav.setView(new RedirectView("/mc/mypage/pay/auth/main", true, false));
        		return mav;
        	}
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }
        mav.setViewName("mc/mypage/alphaPayMnsList");
        return mav;
    }

    // 알파페이 현금영수증 정보 관리
    @RequestMapping(value = "/auth/cashReceipt")
    public ModelAndView cashReceipt(HttpServletRequest request) throws ViewException {
    	CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

        try {
        	// 기존 알파페이 가입 여부 확인
        	/*AlphaPaySchMemSVO svo     = new AlphaPaySchMemSVO();
        	svo.setUserId(SessionUtil.getCstId());
        	AlphaPayCustomerInfoRVO rvo = mypageAlphaPayService.searchAlphaPayUserInfo(svo);
            mav.addObject("userInfo",rvo);*/

            // 브랜드페이 가입여부 및 상태 확인
            AlphaPayCstCtlVO svo = new AlphaPayCstCtlVO();
            svo.setCstId(SessionUtil.getCstId());

            AlphaPayCstCtlVO rvo = mypageAlphaPayService.selectAlphaPayUserInfo(svo);
            mav.addObject("userInfo", rvo);

        	if(rvo == null || "".equals(StringUtil.defaultString(rvo.getCstId(), ""))) {
        		mav.setView(new RedirectView("/mc/mypage/pay/auth/main", true, false));
        		return mav;
        	}
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }
        mav.setViewName("mc/mypage/alphaPayCashReceipt");
        return mav;
    }

    // 알파페이 이용약관 리스트
    @RequestMapping(value = "/auth/policyList")
    public ModelAndView policyList(HttpServletRequest request) throws ViewException {
    	CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

        try {
        	// 기존 알파페이 가입 여부 확인
        	AlphaPaySchMemSVO svo     = new AlphaPaySchMemSVO();
        	svo.setUserId(SessionUtil.getCstId());
        	AlphaPayCustomerInfoRVO rvo = mypageAlphaPayService.searchAlphaPayUserInfo(svo);
            mav.addObject("userInfo",rvo);

            // 브랜드페이 가입여부 및 상태 확인
            AlphaPayCstCtlVO svo1 = new AlphaPayCstCtlVO();
            svo1.setCstId(SessionUtil.getCstId());

            AlphaPayCstCtlVO rvo2 = mypageAlphaPayService.selectAlphaPayUserInfo(svo1);
            mav.addObject("userInfo2", rvo2);

        	if(rvo2 == null || "".equals(StringUtil.defaultString(rvo2.getCstId(), ""))) {
        		mav.setView(new RedirectView("/mc/mypage/pay/auth/main", true, false));
        		return mav;
        	}
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }

        mav.setViewName("mc/mypage/alphaPayPolicyList");
        return mav;
    }

    // 알파페이 이용약관 상세
    /*@RequestMapping(value = "/auth/policyDetail")
    public ModelAndView policyDetail(HttpServletRequest request) throws ViewException {
    	CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

        AlphaPaySchMemSVO svo     = new AlphaPaySchMemSVO();
        svo.setUserId(SessionUtil.getCstId());

        try {
        	// 알파페이 가입 여부 확인
        	AlphaPayCustomerInfoRVO rvo = mypageAlphaPayService.searchAlphaPayUserInfo(svo);

            mav.addObject("userInfo",rvo);
        	if(rvo == null || "".equals(StringUtil.defaultString(rvo.getWpayCstKey(), ""))) {
        		mav.setViewName("mc/mypage/alphaPayMain");
        		return mav;
        	}
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }
        mav.setViewName("mc/mypage/alphaPayPolicyDetail");
        return mav;
    }*/

    // 알파페이 해지 안내
    /*@RequestMapping(value = "/auth/withdrawal")
    public ModelAndView withdrawal(HttpServletRequest request) throws ViewException {
    	CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

        try {
        	// 알파페이 가입 여부 확인
        	AlphaPaySchMemSVO svo     = new AlphaPaySchMemSVO();
        	svo.setUserId(SessionUtil.getCstId());
        	svo.setSignatureType("withdrawal");

        	AlphaPayCustomerInfoRVO rvo = mypageAlphaPayService.searchAlphaPayUserInfo(svo);

            mav.addObject("userInfo",rvo);
        	if(rvo == null || "".equals(StringUtil.defaultString(rvo.getWpayCstKey(), ""))) {
        		mav.setView(new RedirectView("/mc/mypage/pay/auth/main", true, false));
        		return mav;
        	}
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }

        mav.addObject("alphapayApiUrl", alphapayApiUrl);
        mav.setViewName("mc/mypage/alphaPayWithdrawal");
        return mav;
    }*/

    // 알파페이 생체인증 설정
    @RequestMapping(value = "/auth/biometricPage")
    public ModelAndView biometricPage(HttpServletRequest request) throws ViewException {
    	CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

        try {
        	// 기존 알파페이 가입 여부 확인
        	/*AlphaPaySchMemSVO svo     = new AlphaPaySchMemSVO();
        	svo.setUserId(SessionUtil.getCstId());
        	svo.setSignatureType("withdrawal");
        	AlphaPayCustomerInfoRVO rvo = mypageAlphaPayService.searchAlphaPayUserInfo(svo);
            mav.addObject("userInfo",rvo);*/

            // 브랜드페이 가입여부 및 상태 확인
            AlphaPayCstCtlVO svo = new AlphaPayCstCtlVO();
            svo.setCstId(SessionUtil.getCstId());

            AlphaPayCstCtlVO rvo = mypageAlphaPayService.selectAlphaPayUserInfo(svo);
            mav.addObject("userInfo", rvo);

        	if(rvo == null || "".equals(StringUtil.defaultString(rvo.getCstId(), ""))) {
        		mav.setView(new RedirectView("/mc/mypage/pay/auth/main", true, false));
        		return mav;
        	}
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }

        mav.setViewName("mc/mypage/alphaPayBiometricPage");
        return mav;
    }

    // 알파페이 이니시스 호출용 페이지
    @RequestMapping(value = "/auth/wpayLinkPage")
    public ModelAndView wpayLinkPage(HttpServletRequest request) throws ViewException {
    	CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

    	String signatureType = StringUtils.defaultString(request.getParameter("signatureType"));
    	String tempOrdSeq = StringUtils.defaultString(request.getParameter("tempOrdSeq"));
    	String payMethod = StringUtils.defaultString(request.getParameter("payMethod"));
    	String orderType = StringUtils.defaultString(request.getParameter("orderType"));
    	String payRegUrl = "";
        try {
        	// 알파페이 가입 여부 확인
        	AlphaPaySchMemSVO svo     = new AlphaPaySchMemSVO();
        	svo.setUserId(SessionUtil.getCstId());
        	svo.setSignatureType(signatureType);
        	svo.setTempOrdSeq(tempOrdSeq);
        	svo.setPayMethod(payMethod);
        	svo.setOrderType(orderType);

        	mav.addObject("userInfo", mypageAlphaPayService.searchAlphaPayUserInfo(svo));

			if("accReg".equals(signatureType)) {
				payRegUrl = alphapayApiUrl+"/u/payreg/acct";
			} else if("cardReg".equals(signatureType)) {
				payRegUrl = alphapayApiUrl+"/u/payreg/card";
			}
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }

        mav.addObject("payRegUrl", payRegUrl);
        mav.addObject("alphapayApiUrl", alphapayApiUrl);
        mav.addObject("signatureType", signatureType);
        mav.setViewName("mc/mypage/wpayLinkPage");
        return mav;
    }
}
