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

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.controller.DefaultEMCController;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.common.web.CustomEMCModel;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.EmailService;
import com.kth.nkshop.emc.cstord.web.service.MypageAlphaService;
import com.kth.nkshop.emc.cstord.web.util.SNSUtil;

import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionPasswordCmpnRVO;
import com.sun.org.apache.xerces.internal.impl.xpath.regex.ParseException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.auth.JwtConfig;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.CustOrdDefaultService;
import com.kth.nkshop.emc.cstord.web.service.SnsAuthService;
import com.kth.nkshop.emc.cstord.web.service.impl.LoginServiceImpl;
import com.kth.nkshop.emtc.domain.appCard.AppCardBaseSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardCustomerRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.common.TooltipRVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginAppSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSNSJoinSVO;

import static com.kth.nkshop.emc.common.util.CodeConstants.YN_N;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;
import static com.kth.nkshop.emc.common.util.StringUtil.isEmpty;
import static com.kth.nkshop.emc.common.util.StringUtil.isNotEmpty;
import static com.kth.nkshop.emc.cstord.web.util.LoginUtil.clearLoginSession;

/**
 * [class 설명]
 *
 * @author JoHyunChul
 * @since 2019. 1. 9.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 9.    JoHyunChul        최초작성
 *      </pre>
 */

@RestController("CstSnsAuthController")
@RequestMapping(value = "/web/emc/sns")
public class SnsAuthController extends DefaultEMCController {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(SnsAuthController.class);

    private static final String SNS_TP_NAVER = "01";
    private static final String SNS_TP_FACEBOOK = "02";
    private static final String SNS_TP_KAKAOTALK = "03";
    private static final String SNS_TP_APPLE = "04";
    private static final String SNS_TP_APP_CARD = "05";

    @Autowired
    StaticUrlManager staticUrlManager;

    @Value("${web.domain}")
    private String webDomain;

    @Value("${web.mobile.domain}")
    private String mobileDomain;

    @Value("${kakao.app_id}")
    private String kakaoAppId;

    @Value("${naver.app_id}")
    private String naverAppId;

    @Value("${facebook.app_id}")
    private String facebookAppId;

    @Value("${apple.client.id:}")
    private String appleClientId;

    @Autowired
    SNSUtil snsUtil;

    @Autowired
    JwtConfig jwtConfig;

    @Autowired
    private SnsAuthService snsAuthService;

    @Autowired
    private CustOrdDefaultService custOrdDefaultService;

    @Autowired
    CustomerService customerService;

    @Autowired
    MypageAlphaService mypageAlphaService;

    @Autowired
    EmailService emailService;

    @Autowired
    protected Aes256Cipher aes256Cipher;

    @Autowired
    private LoginServiceImpl loginService;

    @Autowired
    private ObjectMapper objectMapper;


    @RequestMapping(value = "/naverLogin")
    public void naverLogin(HttpServletRequest request, HttpServletResponse response,
                                           @RequestParam(value="type", required=false, defaultValue="") String type,
                                           @RequestParam(value="said", required=false, defaultValue="") String said,
                                           @RequestParam(value="sslYn", required=false, defaultValue="N") String sslYn,
                                           @RequestParam(value="redirectUrl", required=false, defaultValue="") String redirectUrl,
                                           @RequestParam(value="fitCollYn", required=false, defaultValue="") String fitCollYn,
                                           @RequestParam(value="cardCode", required=false, defaultValue="") String cardCode) throws IOException {

        LOG.info(">>>>> naverLogin redirectUrl ({}), fitCollYn ({}), cardCode ({})" , redirectUrl, fitCollYn, cardCode);

        LOG.debug(">>>>> naverLogin getPrinfoSprnYn - {}", SessionUtil.getPrinfoSprnYn());
        LOG.debug(">>>>> naverLogin SnsLoginType - {}", SessionUtil.getSnsLoginType());
        LOG.debug(">>>>> naverLogin (REFERER) : {}" , request.getHeader("REFERER"));
        LOG.debug(">>>>> request.getRequestURI()  :{}" , request.getRequestURI());

        if (CommonUtil.nvl(SessionUtil.getPrinfoSprnYn()).contentEquals("")
                && !CommonUtil.nvl(request.getHeader("REFERER")).contentEquals("")
                && CommonUtil.nvl(request.getHeader("REFERER")).contains("dormantAccountSns") ) {
            SessionUtil.setPrinfoSprnYn("Y");
        }

        StringBuilder url = new StringBuilder();

        try {
            String encodedUrl = URLEncoder.encode(getStaticUrl(request)+"/naverLoginCallback?type="+type, StandardCharsets.UTF_8.toString());

            url.append("https://nid.naver.com/oauth2.0/authorize");
            url.append("?client_id=").append(naverAppId);
            url.append("&redirect_uri=").append(encodedUrl);
            url.append("&response_type=code");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }

        LOG.info("url.toString() = " + url.toString());

        /* KSHOPSR-9546 핏콜 서비스 도입 */
        redirectUrl = getRedirectUrl(redirectUrl, fitCollYn, cardCode);
        snsAuthService.setSnsRedirectUrl(UrlValidator.validateRedirectUrl(redirectUrl));
        LOG.debug(">>>>> naverLogin snsRedirectUrl - {}", SessionUtil.getSnsRedirectUrl());
        SessionUtil.setSnsLoginType(type);
        SessionUtil.setSaId(said); // NKSHOPEMC-54-new
        if(!type.equals("snsLink")) {
            SessionUtil.setSnsLoginYn("Y");
        } else {
            SessionUtil.setSnsLoginYn("N");
        }
        /*
         *  if
         * (StringUtils.isEmpty(SessionUtil.getSnsTpcd())) {
         * SessionUtil.setSnsTpcd(SNS_TP_NAVER); }
         */

        URI uri = URI.create(url.toString());
        LOG.info("uri.toString() = " + uri.toString());
        String cookieHeader = request.getHeader("Cookie");
        LOG.info("Original Cookie header = {}", cookieHeader);
        response.sendRedirect(uri.toString());
    }

    @RequestMapping(value = "/naverLoginMobile")
    @ResponseBody
    public ModelMap naverLoginMobile(HttpServletRequest request, HttpServletResponse response,
                                     @RequestParam(value="type", required=false, defaultValue="") String type,
                                     @RequestParam(value="said", required=false, defaultValue="") String said,
                                     @RequestParam(value="sslYn", required=false, defaultValue="N") String sslYn,
                                     @RequestParam(value="redirectUrl", required=false, defaultValue="") String redirectUrl,
                                     @RequestParam(value="fitCollYn", required=false, defaultValue="") String fitCollYn,
                                     @RequestParam(value="cardCode", required=false, defaultValue="") String cardCode) throws RestException {

        LOG.info(">>>>> naverLoginMobile redirectUrl ({}), fitCollYn ({}), cardCode ({})" , redirectUrl, fitCollYn, cardCode);

        LOG.debug(">>>>> naverLoginMobile getPrinfoSprnYn - {}", SessionUtil.getPrinfoSprnYn());
        LOG.debug(">>>>> naverLoginMobile SnsLoginType - {}", SessionUtil.getSnsLoginType());
        LOG.debug(">>>>> naverLoginMobile (REFERER) : {}" , request.getHeader("REFERER"));
        LOG.debug(">>>>> request.getRequestURI()  :{}" , request.getRequestURI());

        if (CommonUtil.nvl(SessionUtil.getPrinfoSprnYn()).contentEquals("")
                && !CommonUtil.nvl(request.getHeader("REFERER")).contentEquals("")
                && CommonUtil.nvl(request.getHeader("REFERER")).contains("dormantAccountSns") ) {
            SessionUtil.setPrinfoSprnYn("Y");
        }

        StringBuilder   url         = new StringBuilder();
        ModelMap        modelMap    = new ModelMap();

        try {
            url.append("https://nid.naver.com/oauth2.0/authorize");
            url.append("?client_id=").append(naverAppId);
            url.append("&redirect_uri=").append(getStaticUrl(request)).append("/naverLoginCallback");
            url.append("&response_type=code");

            modelMap.put("snsUrl", url.toString());
            modelMap.put("code", "200");
        } catch (Exception e) {
            // TODO Auto-generated catch block
            modelMap.put("code", "500");
        }

        /* KSHOPSR-9546 핏콜 서비스 도입 */
        redirectUrl = getRedirectUrl(redirectUrl, fitCollYn, cardCode);
        snsAuthService.setSnsRedirectUrl(UrlValidator.validateRedirectUrl(redirectUrl));
        LOG.debug(">>>>> naverLoginMobile snsRedirectUrl - {}", SessionUtil.getSnsRedirectUrl());
        LOG.info("SessionID SET ::: {}", SessionUtil.getSessionId());
        SessionUtil.setSnsLoginType(type);
        SessionUtil.setSaId(said); // NKSHOPEMC-54-new
        SessionUtil.setSnsLoginYn("Y");
        /*
         *  if
         * (StringUtils.isEmpty(SessionUtil.getSnsTpcd())) {
         * SessionUtil.setSnsTpcd(SNS_TP_NAVER); }
         */
        return modelMap;
    }

    @RequestMapping(value = "/naverLoginApp")
    public CustomEMCModel naverLoginApp(HttpServletRequest req, HttpServletResponse res,
                                      @RequestParam(value="type", required=false, defaultValue="") String type,
                                      @RequestParam(value="sslYn", required=false, defaultValue="N") String sslYn,
                                      @RequestParam(value="redirectUrl", required=false, defaultValue="") String redirectUrl,
                                      SocialLoginAppSVO       svo
    ) throws RestException {

        LOG.info(">>>>> naverLoginApp redirectUrl ({}), session snsRedirectUrl ({})" , redirectUrl, SessionUtil.getSnsRedirectUrl());

        if (null != svo && !StringUtils.isEmpty(svo.getSnsUsrId())){
            String snsRedirectUrl = SessionUtil.getSnsRedirectUrl();
            snsAuthService.setSnsRedirectUrl(UrlValidator.validateRedirectUrl(redirectUrl));
            svo.setSnsTpCd(SNS_TP_NAVER);
            SessionUtil.setSnsLoginType(type);
            SessionUtil.setSnsLoginYn("Y");
            /*
             *  if
             * (StringUtils.isEmpty(SessionUtil.getSnsTpcd())) {
             * SessionUtil.setSnsTpcd(SNS_TP_NAVER); }
             */

            CustomerSnsLinkRVO  rvo         = new CustomerSnsLinkRVO();


            try {

                LOG.debug(">>>>> naverLoginApp getPrinfoSprnYn - {}", SessionUtil.getPrinfoSprnYn());
                LOG.debug(">>>>> naverLoginApp SnsLoginType - {}", SessionUtil.getSnsLoginType());
                LOG.debug(">>>>> naverLoginApp (REFERER) : {}" , req.getHeader("REFERER"));
                LOG.debug(">>>>> request.getRequestURI()  :{}" , req.getRequestURI());

                /* 휴면 계정 복원 안내 화면에서 넘어 옴. 복원 유무 값을 셋팅 후 세션에서 지움 */
                if (!CommonUtil.nvl(SessionUtil.getPrinfoSprnYn()).contentEquals("") && SessionUtil.getPrinfoSprnYn().equalsIgnoreCase("Y")) {
                    svo.setPrinfoSprnStorYn("Y");
                    SessionUtil.removePrinfoSprnYn();
                    CommonUtil.setSystemId(svo);
                }

                rvo     = snsAuthService.getSocialLoginInfoApp(svo);
                rvo.setSnsTpCd(SNS_TP_NAVER);

                /* KSHOPSR-9546 핏콜 서비스 도입 */
                if((StringUtil.isNotEmpty(snsRedirectUrl) && snsRedirectUrl.indexOf("fitCollYn=Y") > -1)) {
                    return snsToAppCrdLink(rvo.getSnsTpCd(), rvo.getSnsUsrId(), snsRedirectUrl);
                } else {
                    return processSocialLogin(req, res, rvo);
                }
            } catch (Exception e) {
                //TODO: handle exception
                throw new RestException(e.getMessage());
            }

        } else {
            return errorSocialLogin(req, res);
        }

    }

    @SuppressWarnings("unchecked")
    @RequestMapping(value = "/naverLoginCallback")
    @ResponseBody
    public CustomEMCModel naverLoginCallback(HttpServletRequest req, HttpServletResponse res,
                                                            @RequestParam(value="type", required=false, defaultValue="") String type,
                                                            @RequestParam(value="error", required=false, defaultValue="") String error,
                                                            @RequestParam(value="code", required=false, defaultValue="") String code,
                                                            @RequestParam(value="atTk", required=false, defaultValue="") String atTk,
                                                            @RequestParam(value="atTk", required=false, defaultValue="") String rtTk,
                                                            @RequestParam(value="redirectUrl", required=false, defaultValue="") String redirectUrl
    ) throws RestException {
        SocialLoginSVO      svo         = new SocialLoginSVO();
        CustomerSnsLinkRVO  rvo         = new CustomerSnsLinkRVO();
        CustomEMCModel cem;

        LOG.info(">>>>> naverLoginCallback no redirectUrl, session snsRedirectUrl ({})", SessionUtil.getSnsRedirectUrl());
        LOG.debug(">>>>> naverLoginCallback getPrinfoSprnYn - {}", SessionUtil.getPrinfoSprnYn());
        LOG.debug(">>>>> naverLoginCallback SnsLoginType - {}", SessionUtil.getSnsLoginType());
        LOG.debug(">>>>> naverLoginCallback (REFERER) : {}" , req.getHeader("REFERER"));
        LOG.debug(">>>>> request.getRequestURI()  :{}" , req.getRequestURI());

        AlphaPointSummarySVO alphaPointSVO = new AlphaPointSummarySVO();
        
        // APP 콜백이고, redirectUrl이 있을 경우, Session에 추가
        if(isNotEmpty(redirectUrl)) {
            SessionUtil.setSnsRedirectUrl(redirectUrl);
        }

        clearLoginSession();

        /*
         * 최초 sns code 를 가지고 정보를 가져온다.
         * 1. 등록된 계정이 있다면 바로 로그인
         *  1-1. 토큰 업데이트
         * 2. 없다면 토큰 정보 내려줌.
         *
         * sns code가 없다면 atTk, rtTk 값을 검사한다.
         * - APP SNS LOGIN 시 해당 값들을 앱에서 제공한다.
         */

        if (!StringUtils.isEmpty(code) || (!StringUtils.isEmpty(atTk) && !StringUtils.isEmpty(rtTk))) {
            LOG.info(">>>>> naverLoginCabllack code - {}", code);
            LOG.info(">>>>> naverLoginCabllack atTk : {}" , atTk);
            LOG.info(">>>>> naverLoginCabllack rtTk : {}" , rtTk);
            svo.setCode(code);
            svo.setAtTk(atTk);
            svo.setRtTk(rtTk);
            svo.setSnsTpCd(SNS_TP_NAVER);
            SessionUtil.setSnsLoginYn("Y");

            try {

                LOG.info(">>>>> naverLoginCallback (REFERER) : {}" , req.getHeader("REFERER"));

                /* 휴면 계정 복원 안내 화면에서 넘어 옴. 복원 유무 값을 셋팅 후 세션에서 지움 */
                if (!CommonUtil.nvl(SessionUtil.getPrinfoSprnYn()).contentEquals("") && SessionUtil.getPrinfoSprnYn().equalsIgnoreCase("Y") ) {
                    svo.setPrinfoSprnStorYn("Y");
                    SessionUtil.removePrinfoSprnYn();
                    CommonUtil.setSystemId(svo);
                }

                rvo     = snsAuthService.getSocialLoginInfo(svo);
                rvo.setSnsTpCd(SNS_TP_NAVER);

                if(!isEmpty(rvo.getCstId())) {
                    CustomerRVO apRvo = customerService.searchCustomerByCstId(rvo.getCstId());
                    apRvo.setBirDate(apRvo.getBirDate2());
                    apRvo.setSnsTpCd(SNS_TP_NAVER);
                    // 4대정보 갱신이 필요할 경우 사용
                    SessionUtil.setSnsCstId(rvo.getCstId());
                    SessionUtil.setSnsTpcd(SNS_TP_NAVER);
                    SessionUtil.setAuthSnsTpCd(SNS_TP_NAVER);
                    try {
                        SessionUtil.setApUser(objectMapper.writeValueAsString(apRvo));
                    } catch (Exception e) {
                        throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파 유저 정보 저장 중 오류가 발생했습니다.");
                    }
                }
                else {
                    // 가입정보가 없는데 snsUser 정보가 없는 경우 (통합계정이 있고 인증정보 불일치)
                    if(rvo.getNewJoinNeedYn().equals(YN_N)) {
                        CustomEMCModel  mv      = new CustomEMCModel(checkLogin(), staticUrlManager, null);
                        mv.addObject("errorYn", "Y");
                        mv.addObject("errorMsg", "이미 등록한 소셜 계정이 있습니다. 소셜 계정 삭제 후 이용이 가능합니다.");
                        mv.addObject("rvo", null);
                        return mv;
                    }
                }

                // CI가 있을 경우, 세션에 저장 -> 이 후 통합회원 검증 시 사용
                if(!isEmpty(rvo.getCi())) {
                    SessionUtil.setApCi(rvo.getCi());
                    rvo.setCiExistsYn(YN_Y);
                    rvo.setCi(null);
                } else {
                    rvo.setCiExistsYn(YN_N);
                }

                // 연동이 아닌 경우 (구) 알파포인트 조회
                if(!isEmpty(rvo.getCstId()) && !type.equals("snsLink")) {
                    alphaPointSVO.setCstId(rvo.getCstId());
                    AlphaPointSummaryRVO alphaPointRVO = mypageAlphaService.getSummaryAlphaPoint(alphaPointSVO);

                    int alphaPoint = Integer.parseInt(CommonUtil.nvl(alphaPointRVO.getUsePssApnAmt(), "0"));
                    rvo.setAlphaPoint(alphaPoint);
                }

                /* KSHOPSR-9546 핏콜 서비스 도입 */
                if((StringUtil.isNotEmpty(SessionUtil.getSnsRedirectUrl()) && SessionUtil.getSnsRedirectUrl().indexOf("fitCollYn=Y") > -1)) {
                    cem = snsToAppCrdLink(rvo.getSnsTpCd(), rvo.getSnsUsrId(), SessionUtil.getSnsRedirectUrl());
                } else {
                    cem = processSocialLogin(req, res, rvo);
                }
            } catch (Exception e) {
                //TODO: handle exception
                throw new RestException(e.getMessage());
            }

        } else {
            return errorSocialLogin(req, res);
        }
        return cem;
    }

    @RequestMapping(value = "/facebookLogin")
    public String facebookLogin(HttpServletRequest request, HttpServletResponse response,
                                @RequestParam(value="type", required=false, defaultValue="") String type,
                                @RequestParam(value="sslYn", required=false, defaultValue="N") String sslYn,
                                @RequestParam(value="redirectUrl", required=false, defaultValue="") String redirectUrl) throws RestException {

        snsAuthService.setSnsRedirectUrl(UrlValidator.validateRedirectUrl(redirectUrl));
        SessionUtil.setSnsLoginType(type);
        SessionUtil.setSnsLoginYn("Y");
        /*
         *  if
         * (StringUtils.isEmpty(SessionUtil.getSnsTpcd())) {
         * SessionUtil.setSnsTpcd(SNS_TP_FACEBOOK); }
         */

        StringBuilder   url         = new StringBuilder();
        url.append("https://www.facebook.com/v3.2/dialog/oauth");
        url.append("?client_id=").append(facebookAppId);
        url.append("&redirect_uri=").append(getStaticUrl(request)).append("/sns/facebookLoginCallback");
//            url.append("&redirect_uri=").append(getStaticUrl(request)).append("/sns/facebookLoginCallback");
        url.append("&response_type=code");
        url.append("&scope=email");
        url.append("&display=popup");


        return "redirect:" + url.toString();
    }


    @RequestMapping(value = "/facebookLoginMobile")
    @ResponseBody
    public ModelMap facebookLoginMobile(HttpServletRequest request, HttpServletResponse response,
                                        @RequestParam(value="type", required=false, defaultValue="") String type,
                                        @RequestParam(value="sslYn", required=false, defaultValue="N") String sslYn,
                                        @RequestParam(value="redirectUrl", required=false, defaultValue="") String redirectUrl) throws RestException {

        snsAuthService.setSnsRedirectUrl(UrlValidator.validateRedirectUrl(redirectUrl));
        SessionUtil.setSnsLoginType(type);
        SessionUtil.setSnsLoginYn("Y");
        /*
         *  if
         * (StringUtils.isEmpty(SessionUtil.getSnsTpcd())) {
         * SessionUtil.setSnsTpcd(SNS_TP_FACEBOOK); }
         */

        StringBuilder   url         = new StringBuilder();
        ModelMap        modelMap    = new ModelMap();


        try {
            url.append("https://www.facebook.com/v3.2/dialog/oauth");
            url.append("?client_id=").append(facebookAppId);
            url.append("&redirect_uri=").append(getStaticUrl(request)).append("/sns/facebookLoginCallback");
            url.append("&response_type=code");
            url.append("&scope=email");
            url.append("&display=popup");

            modelMap.put("snsUrl", url.toString());
            modelMap.put("code", "200");
        } catch (Exception e) {
            modelMap.put("code", "500");
        }
        return modelMap;
    }

    @SuppressWarnings("unchecked")
    @RequestMapping(value = "/facebookLoginCallback")
    public CustomEMCModel facebookLoginCallback(HttpServletRequest req, HttpServletResponse res,
                                              @RequestParam(value="error", required=false, defaultValue="") String error,
                                              @RequestParam(value="code", required=false, defaultValue="") String code
    ) throws RestException {

        SocialLoginSVO      svo         = new SocialLoginSVO();
        CustomerSnsLinkRVO  rvo         = new CustomerSnsLinkRVO();

        /*
         * 최초 sns code 를 가지고 정보를 가져온다.
         * 1. 등록된 계정이 있다면 바로 로그인
         *  1-1. 토큰 업데이트
         *  @TODO 조회하고 있다면 계정 조회 반환 및 토큰 업데이트
         * 2. 없다면 토큰 정보 내려줌.
         */

        if (!StringUtils.isEmpty(code)){
            svo.setCode(code);
            svo.setSnsTpCd(SNS_TP_FACEBOOK);
            SessionUtil.setSnsLoginYn("Y");
            try {
                rvo     = snsAuthService.getSocialLoginInfo(svo);
                rvo.setSnsTpCd(SNS_TP_FACEBOOK);

                return processSocialLogin(req, res, rvo);

            } catch (Exception e) {
                //TODO: handle exception
                throw new RestException(e.getMessage());
            }
        } else {
            return errorSocialLogin(req, res);
        }
    }

    @SuppressWarnings("unchecked")
    @RequestMapping(value = "/appCrdLogin")
    public CustomEMCModel appCrdLogin(HttpServletRequest req, HttpServletResponse res,
                                    @RequestParam(value="type", required=false, defaultValue="") String type,
                                    @RequestParam(value="said", required=false, defaultValue="") String said,
                                    @RequestParam(value="sslYn", required=false, defaultValue="N") String sslYn,
                                    @RequestParam(value="redirectUrl", required=false, defaultValue="") String redirectUrl,
                                    @RequestParam(value="token", required=false, defaultValue="") String token,
                                    @RequestParam(value="authToken", required=false, defaultValue="") String authToken,
                                    @RequestParam(value="di", required=false, defaultValue="") String di,
                                    @RequestParam(value="ci", required=false, defaultValue="") String ci,
                                    @RequestParam(value="lnkTpCd", required=false, defaultValue="") String lnkTpCd,
                                    @RequestParam(value="transNo", required=false, defaultValue="") String transNo,
                                    @RequestParam(value="fitCollYn", required=false, defaultValue="") String fitCollYn
    ) throws RestException {

        LOG.info(">>>>> appCrdLogin type ({}) lnkTpCd ({}) di ({}) transNo ({}) token ({}) authToken ({}) ci ({}) redirectUrl ({}), fitCollYn ({})"
                , type, lnkTpCd, di, transNo, token, authToken, ci,  redirectUrl, fitCollYn);

        LOG.info(">>>>> appCrdLogin getPrinfoSprnYn - {}", SessionUtil.getPrinfoSprnYn());
        LOG.info(">>>>> appCrdLogin SnsLoginType - {}", SessionUtil.getSnsLoginType());
        LOG.info(">>>>> appCrdLogin (REFERER) : {}" , req.getHeader("REFERER"));
        LOG.info(">>>>> request.getRequestURI()  :{}" , req.getRequestURI());

        AlphaPointSummarySVO alphaPointSVO = new AlphaPointSummarySVO();

        SocialLoginAppSVO svo = new SocialLoginAppSVO();
        CustomerSnsLinkRVO  rvo         = new CustomerSnsLinkRVO();

        clearLoginSession();

        // KSHOPSR-10717 앱카드 계정연결 시 ID로만 인증연결 (로그인 시 앱카드 인증 후 고객식별정보 프론트 노출을 막기 위해서 수정)
        // 회원 가입이나 로그인 경우
        if(type.equals("snsJoin") || type.equals("snsLink") || (type.equals("snsLogin"))) {

            AppCardBaseSVO acSvo = new AppCardBaseSVO();
            AppCardCustomerRVO acRvo = null;

            acSvo.setToken(token);
            acSvo.setTransNo(transNo);

            if(!isEmpty(authToken)){
                acSvo.setAuthToken(authToken);
                acRvo = snsAuthService.reqAuthTokenData(acSvo);
            }else {
                acRvo = snsAuthService.reqAuthData(acSvo);
            }

            if(acRvo != null) {
                ci = acRvo.getCi();
                di = acRvo.getDi();
                svo.setEmail(acRvo.getEmail());
                svo.setDsyUsrNm(acRvo.getName());
                svo.setBirthDay(acRvo.getBirthDate());
                svo.setGender(acRvo.getGender());
                svo.setNation(acRvo.getNation());
                svo.setPhoneNo(acRvo.getPhoneNo());
            }
        }

        if(!isEmpty(di)){
            svo.setSnsUsrId(di);
            svo.setCi(ci);
            svo.setToken(token);
            svo.setTransNo(transNo);
            svo.setAuthToken(authToken);
            svo.setLnkTpCd(lnkTpCd);

            svo.setSnsTpCd(SNS_TP_APP_CARD);
            snsAuthService.setSnsRedirectUrl(UrlValidator.validateRedirectUrl(redirectUrl));
            SessionUtil.setSnsLoginType(type);
            SessionUtil.setSaId(said); // NKSHOPEMC-54-new
            SessionUtil.setSnsLoginYn("Y");

            try {

                /* 휴면 계정 복원 안내 화면에서 넘어 옴. 복원 유무 값을 셋팅 후 세션에서 지움 */
                if (!CommonUtil.nvl(SessionUtil.getPrinfoSprnYn()).contentEquals("") && SessionUtil.getPrinfoSprnYn().equalsIgnoreCase("Y")) {
                    svo.setPrinfoSprnStorYn("Y");
                    SessionUtil.removePrinfoSprnYn();
                    CommonUtil.setSystemId(svo);
                }

                rvo     = snsAuthService.getSocialLoginInfoApp(svo);
                rvo.setCi(null);
                rvo.setSnsTpCd(SNS_TP_APP_CARD);
                rvo.setTransNo(transNo);
                rvo.setToken(token);
                rvo.setFitCollYn(fitCollYn);

                if(!isEmpty(rvo.getCstId())) {
                    CustomerRVO apRvo = customerService.searchCustomerByCstId(rvo.getCstId());
                    apRvo.setBirDate(apRvo.getBirDate2());
                    apRvo.setSnsTpCd(SNS_TP_APP_CARD);
                    // 4대정보 갱신이 필요할 경우 사용
                    SessionUtil.setSnsCstId(rvo.getCstId());
                    SessionUtil.setSnsTpcd(SNS_TP_APP_CARD);
                    SessionUtil.setAuthSnsTpCd(SNS_TP_APP_CARD);
                    try {
                        SessionUtil.setApUser(objectMapper.writeValueAsString(apRvo));
                    } catch (Exception e) {
                        throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파 유저 정보 저장 중 오류가 발생했습니다.");
                    }
                }
                else {
                    // 가입정보가 없는데 snsUser 정보가 없는 경우 (통합계정이 있고 인증정보 불일치)
                    if(rvo.getNewJoinNeedYn().equals(YN_N)) {
                        CustomEMCModel  mv      = new CustomEMCModel(checkLogin(), staticUrlManager, null);
                        mv.addObject("errorYn", "Y");
                        mv.addObject("errorMsg", "이미 등록한 소셜 계정이 있습니다. 소셜 계정 삭제 후 이용이 가능합니다.");
                        mv.addObject("rvo", null);
                        return mv;
                    }
                }

                // CI가 있을 경우, 세션에 저장 -> 이 후 통합회원 검증 시 사용
                LOG.info("appCrdLogin CI ::: {}", ci);
                if(!isEmpty(ci)) {
                    SessionUtil.setApCi(ci);
                    rvo.setCiExistsYn(YN_Y);
                } else {
                    rvo.setCiExistsYn(YN_N);
                }

                // 핏콜여부가 Y면 세션에 관련 값 저장
                LOG.info(">>>>> appCrdLogin fitCollYn ::: {}", fitCollYn);
                if(!isEmpty(fitCollYn) && fitCollYn.equals(YN_Y)) {
                    LOG.info(">>>>> appCrdLogin setAppCrdLinkYn Y");
                    SessionUtil.setAppCrdLinkYn(YN_Y);
                }

                // 연동이 아닌 경우 (구) 알파포인트 조회
                if(!isEmpty(rvo.getCstId()) && !type.equals("snsLink")) {
                    alphaPointSVO.setCstId(rvo.getCstId());
                    AlphaPointSummaryRVO alphaPointRVO = mypageAlphaService.getSummaryAlphaPoint(alphaPointSVO);

                    int alphaPoint = Integer.parseInt(CommonUtil.nvl(alphaPointRVO.getUsePssApnAmt(), "0"));
                    rvo.setAlphaPoint(alphaPoint);
                }

                return processSocialLogin(req, res, rvo);
            } catch (Exception e) {
                throw new RestException(e.getMessage());
            }

        } else {
            return errorSocialLogin(req, res);
        }
    }

    @RequestMapping(value = "/appCrdLink")
    public ModelAndView appCrdLink(HttpServletRequest req, HttpServletResponse res,
                                   @RequestParam(value="cstJnTp", required=true, defaultValue="") String cstJnTp,
                                   @RequestParam(value="snsTpCd", required=false, defaultValue="") String snsTpCd,
                                   @RequestParam(value="ci", required=true, defaultValue="") String ci,
                                   @RequestParam(value="di", required=true, defaultValue="") String di,
                                   @RequestParam(value="snsUsrId", required=false, defaultValue="") String snsUsrId,
                                   @RequestParam(value="birthDay", required=true, defaultValue="") String birthDay,
                                   @RequestParam(value="gender", required=true, defaultValue="") String gender,
                                   @RequestParam(value="nation", required=true, defaultValue="") String nation,
                                   @RequestParam(value="dsyUsrNm", required=true, defaultValue="") String dsyUsrNm,
                                   @RequestParam(value="phoneNo", required=true, defaultValue="") String phoneNo,
                                   @RequestParam(value="email", required=true, defaultValue="") String email,
                                   @RequestParam(value="transNo", required=true, defaultValue="") String transNo,
                                   @RequestParam(value="token", required=true, defaultValue="") String token,
                                   @RequestParam(value="lnkTpCd", required=false, defaultValue="") String lnkTpCd,
                                   @RequestParam(value="redirectUrl", required=true, defaultValue="") String redirectUrl) throws ViewException, UnsupportedEncodingException {

        LOG.info(">>>>> appCrdLink  cstJnTp ({}), snsTpCd ({}), ci ({}), di ({}), birthDay ({}), gender ({}), nation ({}), dsyUsrNm ({}), phoneNo ({}), email ({}), redirectUrl ({})"
                , cstJnTp, snsTpCd, ci, di, birthDay, gender, nation, dsyUsrNm, phoneNo, email, redirectUrl);

        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, custOrdDefaultService.getMCBasicInfo());
        mav.addObject("cstJnTp", cstJnTp);
        mav.addObject("snsTpCd", snsTpCd);
        mav.addObject("lnkTpCd", lnkTpCd);
        mav.addObject("redirectUrl", redirectUrl);

        // 앱에서 redirectUrl
        String isAPP = DeviceUtil.isAPP(req);
        if("APP".equals(isAPP)) {
            snsAuthService.setSnsRedirectUrl(UrlValidator.validateRedirectUrl(redirectUrl));
            LOG.debug(">>>>> appCrdLink appLogin snsRedirectUrl - {}", SessionUtil.getSnsRedirectUrl());
        }

        // 앱카드 인증 결과 조회 암호화
        String ciEnc = URLEncoder.encode(aes256Cipher.encrypt(ci), "UTF-8");
        String diEnc = URLEncoder.encode(aes256Cipher.encrypt(di), "UTF-8");
        String birthDateEnc = URLEncoder.encode(aes256Cipher.encrypt(birthDay), "UTF-8");
        String genderEnc = URLEncoder.encode(aes256Cipher.encrypt(gender), "UTF-8");
        String nationEnc = URLEncoder.encode(aes256Cipher.encrypt(nation), "UTF-8");
        String nameEnc = URLEncoder.encode(aes256Cipher.encrypt(dsyUsrNm), "UTF-8");
        String phoneNoEnc = URLEncoder.encode(aes256Cipher.encrypt(phoneNo), "UTF-8");
        String emailEnc = URLEncoder.encode(aes256Cipher.encrypt(email), "UTF-8");

        mav.addObject("ciEnc", ciEnc);
        mav.addObject("diEnc", diEnc);
        mav.addObject("birthDateEnc", birthDateEnc);
        mav.addObject("genderEnc", genderEnc);
        mav.addObject("nationEnc", nationEnc);
        mav.addObject("nameEnc", nameEnc);
        mav.addObject("phoneNoEnc", phoneNoEnc);
        mav.addObject("emailEnc", emailEnc);
        mav.addObject("transNo", transNo);
        mav.addObject("token", token);

        // 툴팁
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
        mav.addObject("tooltip", tooltip);
        mav.setViewName("mc/customer/appCrdLink");
        return mav;
    }

    @RequestMapping(value = "/appCrdLinkPro")
    public ModelAndView appCrdLinkPro(HttpServletRequest req, HttpServletResponse res,
                                      @RequestParam(value="cstJnTp", required=true, defaultValue="") String cstJnTp,
                                      @RequestParam(value="memId", required=false, defaultValue="") String memId,
                                      @RequestParam(value="snsTpCd", required=false, defaultValue="") String snsTpCd,
                                      @RequestParam(value="snsUsrId", required=false, defaultValue="") String snsUsrId,
                                      @RequestParam(value="lnkTpCd", required=false, defaultValue="") String lnkTpCd,
                                      @RequestParam(value="redirectUrl", required=true, defaultValue="") String redirectUrl,
                                      @RequestParam(value="ciEnc", required=true, defaultValue="") String ciEnc,
                                      @RequestParam(value="diEnc", required=true, defaultValue="") String diEnc,
                                      @RequestParam(value="birthDateEnc", required=true, defaultValue="") String birthDateEnc,
                                      @RequestParam(value="genderEnc", required=true, defaultValue="") String genderEnc,
                                      @RequestParam(value="nationEnc", required=true, defaultValue="") String nationEnc,
                                      @RequestParam(value="nameEnc", required=true, defaultValue="") String nameEnc,
                                      @RequestParam(value="phoneNoEnc", required=true, defaultValue="") String phoneNoEnc,
                                      @RequestParam(value="emailEnc", required=true, defaultValue="") String emailEnc,
                                      @RequestParam(value="transNo", required=true, defaultValue="") String transNo,
                                      @RequestParam(value="token", required=true, defaultValue="") String token) throws ViewException, IOException {

        boolean isLogin = checkLogin();

        // 고객식별자 복호화
        String ci  = StringUtil.null2void(aes256Cipher.decrypt(URLDecoder.decode(ciEnc, "UTF-8")));
        String di  = StringUtil.null2void(aes256Cipher.decrypt(URLDecoder.decode(diEnc, "UTF-8")));
        String birthDate  = StringUtil.null2void(aes256Cipher.decrypt(URLDecoder.decode(birthDateEnc, "UTF-8")));
        String gender  = StringUtil.null2void(aes256Cipher.decrypt(URLDecoder.decode(genderEnc, "UTF-8")));
        String nation  = StringUtil.null2void(aes256Cipher.decrypt(URLDecoder.decode(nationEnc, "UTF-8")));
        String name  = StringUtil.null2void(aes256Cipher.decrypt(URLDecoder.decode(nameEnc, "UTF-8")));
        String phoneNo  = StringUtil.null2void(aes256Cipher.decrypt(URLDecoder.decode(phoneNoEnc, "UTF-8")));
        String email  = "";
        if(StringUtil.isNotEmpty(emailEnc)) {
            email  = StringUtil.null2void(aes256Cipher.decrypt(URLDecoder.decode(emailEnc, "UTF-8")));
        }

        LOG.info(">>>>> appCrdLinkPro appCrd : ci ({}), di ({}), birthDate ({}), gender ({}), nation ({}), name ({}), phoneNo ({}), email ({}), cstJnTp ({}), redirectUrl ({})"
                , ci, di, birthDate, gender, nation, name, phoneNo, email, cstJnTp, redirectUrl);

        // 일반 회원
        if(cstJnTp.equalsIgnoreCase("gnr")) {
            LOG.info(">>>>> appCrdLinkPro memId ({})", memId);

            // param 확인
            if(isEmpty(memId)){
                LOG.info(">>>>> appCrdLinkPro 일반회원 param 검증 di ({}), memId ({})", di, memId);
                return errorAppCrdLink("101", cstJnTp, "", snsUsrId, lnkTpCd, redirectUrl);
            } else {
                // 아이디 조회
                CustomerRVO  rvo = customerService.searchCustomer(memId);
                if(isEmpty(rvo)) {
                    LOG.info(">>>>> appCrdLinkPro 일반회원 아이디 검증 : 데이터 없음 di ({}), memId ({})", di, memId);
                    return errorAppCrdLink("102", cstJnTp, "", snsUsrId, lnkTpCd, redirectUrl);
                } else {
                    // 로그인 cstId 확인
                    if(isLogin && !rvo.getCustId().equals(SessionUtil.getCstId())) {
                        LOG.info(">>>>> appCrdLinkPro 로그인 일반회원 cstId 불일치 : di ({}), db cstId ({}), session cstID ({})", di, rvo.getCustId(), SessionUtil.getCstId());
                        return errorAppCrdLink("107", cstJnTp, "", snsUsrId, lnkTpCd, redirectUrl);
                    }

                    LOG.info(">>>>> appCrdLinkPro DB : birthDate ({}), gender ({}), name ({}), phoneNo ({})", rvo.getBirDate(), rvo.getGnrTpCd(), rvo.getCustNm(), rvo.getPhoneNo());

                    // 고객식별자 확인
                    if(birthDate.equals(rvo.getBirDate()) && gender.equals(rvo.getGnrTpCd()) && name.equals(rvo.getCustNm()) && phoneNo.equals(rvo.getPhoneNo())) {

                        // 앱카드 연결
                        SocialLoginSVO alSvo = new SocialLoginSVO();
                        alSvo.setSnsTpCd(SNS_TP_APP_CARD);
                        alSvo.setCstId(rvo.getCustId());
                        alSvo.setSnsUsrId(di);
                        alSvo.setDsyUsrNm(name);
                        alSvo.setTransNo(transNo);
                        alSvo.setToken(token);
                        alSvo.setCi(ci);
                        alSvo.setDi(di);
                        alSvo.setPhoneNo(phoneNo);
                        alSvo.setNation(nation);
                        alSvo.setEmail(email);
                        alSvo.setBirthday(birthDate);
                        alSvo.setGender(gender);
                        alSvo.setLnkTpCd(lnkTpCd);
                        snsAuthService.mergeSocialLoginInfo(alSvo);

                        // 로그인
                        if(isLogin) {
                            LOG.info(">>>>> appCrdLinkPro 로그인 된 일반회원 고객식별자 검증 일치 : 주문서 이동 di ({}), cstId ({})", di, rvo.getCustId());
                            // 앱카드 연동 세션 생성
                            if(isEmpty(SessionUtil.getAppCrdLinkYn()) || (StringUtil.isNotEmpty(SessionUtil.getAppCrdLinkYn()) && !SessionUtil.getAppCrdLinkYn().equalsIgnoreCase("Y"))) {
                                SessionUtil.setAppCrdLinkYn("Y");
                            }

                            return new ModelAndView("redirect:" + redirectUrl);

                            // 비로그인
                        } else {
                            LOG.info(">>>>> appCrdLinkPro 비로그인 일반회원 고객식별자 검증 일치 : 앱카드 로그인 di ({}), cstId ({})", di, rvo.getCustId());

                            // 앱카드 로그인
                            snsAuthService.setSnsRedirectUrl(UrlValidator.validateRedirectUrl(redirectUrl));
                            SessionUtil.setSnsLoginType("snsLogin");
                            SessionUtil.setSnsLoginYn("Y");

                            SocialLoginAppSVO alaSvo = new SocialLoginAppSVO();
                            BeanUtils.copyProperties(alSvo, alaSvo);

                            CustomerSnsLinkRVO calRvo = snsAuthService.getCustomerSnsLink(alaSvo);
                            calRvo.setSnsLinkYn("Y");
                            calRvo.setSnsTpCd(SNS_TP_APP_CARD);
                            calRvo.setTransNo(transNo);
                            calRvo.setToken(token);
                            if(StringUtil.isNotEmpty(redirectUrl) && redirectUrl.indexOf("fitCollYn=Y") > -1) {
                                calRvo.setFitCollYn("Y");
                            }
                            return null;
                            // appCrdLinkPro 미사용 주석처리
                            // return processSocialLogin(req, res, calRvo);
                        }

                    } else {
                        LOG.info(">>>>> appCrdLinkPro 일반회원 고객식별자 검증 : 불일치 di ({}), cstId ({})", di, rvo.getCustId());
                        return errorAppCrdLink("103", cstJnTp, "", snsUsrId, lnkTpCd, redirectUrl);
                    }
                }
            }

            // SNS 회원
        } else {
            // param 확인
            if(isEmpty(snsTpCd) || isEmpty(snsUsrId)) {
                LOG.info(">>>>> appCrdLinkPro SNS회원 param 검증 snsTpCd ({}), snsUsrId ({})", snsTpCd, snsUsrId);
                return errorAppCrdLink("104", cstJnTp, snsTpCd, snsUsrId, lnkTpCd, redirectUrl);
            } else {
                // SNS 회원 여부 확인
                SocialLoginAppSVO slaSvo = new SocialLoginAppSVO();
                slaSvo.setSnsTpCd(snsTpCd);
                slaSvo.setSnsUsrId(snsUsrId);

                CustomerSnsLinkRVO rvo = snsAuthService.getCustomerSnsLink(slaSvo);

                // SNS 미가입 회원
                if(isEmpty(rvo)) {
                    LOG.info(">>>>> appCrdLinkPro SNS 인증 : 데이터 없음 di ({}), snsTpCd ({}), snsUsrId ({})", di, snsTpCd, snsUsrId);
                    return errorAppCrdLink("105", cstJnTp, snsTpCd, snsUsrId, lnkTpCd, redirectUrl);

                    // SNS 가입 회원
                } else {
                    // 로그인 cstId 확인
                    if(isLogin && !rvo.getCstId().equals(SessionUtil.getCstId())) {
                        LOG.info(">>>>> appCrdLinkPro 로그인 SNS회원 cstId 불일치 : di ({}), db cstId ({}), session cstId ({})", di, rvo.getCstId(), SessionUtil.getCstId());
                        return errorAppCrdLink("108", cstJnTp, snsTpCd, snsUsrId, lnkTpCd, redirectUrl);
                    }

                    LOG.info(">>>>> appCrdLinkPro DB : birthDate ({}), gender ({}), name ({}), phoneNo ({})", rvo.getBirthday(), rvo.getGender(), rvo.getCstNm(), rvo.getPhoneNo());

                    // 고객식별자 확인
                    if(birthDate.equals(rvo.getBirthday()) && gender.equals(rvo.getGender()) && name.equals(rvo.getCstNm()) && phoneNo.equals(rvo.getPhoneNo())) {
                        // 앱카드 연결
                        SocialLoginSVO aclSvo = new SocialLoginSVO();
                        aclSvo.setSnsTpCd(SNS_TP_APP_CARD);
                        aclSvo.setCstId(rvo.getCstId());
                        aclSvo.setSnsUsrId(di);
                        aclSvo.setDsyUsrNm(name);
                        aclSvo.setTransNo(transNo);
                        aclSvo.setToken(token);
                        aclSvo.setCi(ci);
                        aclSvo.setDi(di);
                        aclSvo.setPhoneNo(phoneNo);
                        aclSvo.setNation(nation);
                        aclSvo.setEmail(email);
                        aclSvo.setBirthday(birthDate);
                        aclSvo.setGender(gender);
                        aclSvo.setLnkTpCd(lnkTpCd);
                        snsAuthService.mergeSocialLoginInfo(aclSvo);

                        // 로그인
                        if(isLogin) {
                            LOG.info(">>>>> appCrdLinkPro 로그인 SNS회원 고객식별자 검증 일치 : 주문서 이동 di ({}), cstId ({})", di, rvo.getCstId());
                            // 앱카드 연동 세션 생성
                            if(isEmpty(SessionUtil.getAppCrdLinkYn()) || (StringUtil.isNotEmpty(SessionUtil.getAppCrdLinkYn()) && !SessionUtil.getAppCrdLinkYn().equalsIgnoreCase("Y"))) {
                                SessionUtil.setAppCrdLinkYn("Y");
                            }

                            return new ModelAndView("redirect:" + redirectUrl);

                            // 비로그인
                        } else {
                            LOG.info(">>>>> appCrdLinkPro 비로그인 SNS회원 고객식별자 검증 일치 : 앱카드 로그인 di ({}), cstId ({})", di, rvo.getCstId());

                            // 앱카드 로그인
                            snsAuthService.setSnsRedirectUrl(UrlValidator.validateRedirectUrl(redirectUrl));
                            SessionUtil.setSnsLoginType("snsLogin");
                            SessionUtil.setSnsLoginYn("Y");

                            SocialLoginAppSVO alaSvo = new SocialLoginAppSVO();
                            BeanUtils.copyProperties(aclSvo, alaSvo);

                            CustomerSnsLinkRVO calRvo = snsAuthService.getCustomerSnsLink(alaSvo);
                            calRvo.setSnsLinkYn("Y");
                            calRvo.setSnsTpCd(SNS_TP_APP_CARD);
                            calRvo.setTransNo(transNo);
                            calRvo.setToken(token);
                            calRvo.setFitCollYn("Y");

                            // appCrdLinkPro 미사용으로 인한 주석처리
                            // return processSocialLogin(req, res, calRvo);
                            return null;
                        }

                    } else {
                        LOG.info(">>>>> appCrdLinkPro SNS회원 고객식별자 검증 : 불일치 di ({}), cstId ({})", di, rvo.getCstId());
                        return errorAppCrdLink("106", cstJnTp, snsTpCd, snsUsrId, lnkTpCd, redirectUrl);
                    }
                }
            }
        }
    }

    @RequestMapping(value = "/kakaoLogin")
    public void kakaoLogin(HttpServletRequest request, HttpServletResponse response,
                                           @RequestParam(value="type", required=false, defaultValue="") String type,
                                           @RequestParam(value="said", required=false, defaultValue="") String said,
                                           @RequestParam(value="sslYn", required=false, defaultValue="N") String sslYn,
                                           @RequestParam(value="redirectUrl", required=false, defaultValue="") String redirectUrl,
                                           @RequestParam(value="fitCollYn", required=false, defaultValue="") String fitCollYn,
                                           @RequestParam(value="cardCode", required=false, defaultValue="") String cardCode) throws IOException {

        LOG.info(">>>>> kakaoLogin redirectUrl ({}), fitCollYn ({}), cardCode ({})" , redirectUrl, fitCollYn, cardCode);

        LOG.debug(">>>>> kakaoLogin getPrinfoSprnYn - {}", SessionUtil.getPrinfoSprnYn());
        LOG.debug(">>>>> kakaoLogin SnsLoginType - {}", SessionUtil.getSnsLoginType());
        LOG.debug(">>>>> kakaoLogin (REFERER) : {}" , request.getHeader("REFERER"));
        LOG.debug(">>>>> request.getRequestURI()  :{}" , request.getRequestURI());

        if (CommonUtil.nvl(SessionUtil.getPrinfoSprnYn()).contentEquals("")
                && !CommonUtil.nvl(request.getHeader("REFERER")).contentEquals("")
                && CommonUtil.nvl(request.getHeader("REFERER")).contains("dormantAccountSns") ) {
            SessionUtil.setPrinfoSprnYn("Y");
        }

        /* KSHOPSR-9546 핏콜 서비스 도입 */
        redirectUrl = getRedirectUrl(redirectUrl, fitCollYn, cardCode);
        snsAuthService.setSnsRedirectUrl(UrlValidator.validateRedirectUrl(redirectUrl));
        LOG.debug(">>>>> kakaoLogin snsRedirectUrl - {}", SessionUtil.getSnsRedirectUrl());
        SessionUtil.setSnsLoginType(type);
        SessionUtil.setSaId(said); // NKSHOPEMC-54-new
        if(!type.equals("snsLink")) {
            SessionUtil.setSnsLoginYn("Y");
        } else {
            SessionUtil.setSnsLoginYn("N");
        }
        /*
         *  if
         * (StringUtils.isEmpty(SessionUtil.getSnsTpcd())) {
         * SessionUtil.setSnsTpcd(SNS_TP_KAKAOTALK); }
         */

        StringBuilder url = new StringBuilder();
        url.append("https://kauth.kakao.com/oauth/authorize");
        url.append("?client_id=").append(kakaoAppId);
        url.append("&redirect_uri=").append(getStaticUrl(request)).append("/kakaoLoginCallback");
        url.append("&state=").append(type);
        url.append("&response_type=code");
        url.append("&service_terms=terms_b2c_01%2Cterms_b2c_02%2Cterms_b2c_03%2Cterms_b2c_04%2Cterms_b2c_05");

        URI uri = URI.create(url.toString());
        LOG.info("uri.toString() = " + uri.toString());
        String cookieHeader = request.getHeader("Cookie");
        LOG.info("Original Cookie header = {}", cookieHeader);
        response.sendRedirect(uri.toString());
    }

    @RequestMapping(value = "/kakaoLoginMobile")
    @ResponseBody
    public ModelMap kakaoLoginMobile(HttpServletRequest request, HttpServletResponse response,
                                     @RequestParam(value="type", required=false, defaultValue="") String type,
                                     @RequestParam(value="said", required=false, defaultValue="") String said,
                                     @RequestParam(value="sslYn", required=false, defaultValue="N") String sslYn,
                                     @RequestParam(value="redirectUrl", required=false, defaultValue="") String redirectUrl,
                                     @RequestParam(value="fitCollYn", required=false, defaultValue="") String fitCollYn,
                                     @RequestParam(value="cardCode", required=false, defaultValue="") String cardCode) throws RestException {

        LOG.info(">>>>> kakaoLoginMobile redirectUrl ({}), fitCollYn ({}), cardCode ({})" , redirectUrl, fitCollYn, cardCode);
        LOG.debug(">>>>> kakaoLoginMobile getPrinfoSprnYn - {}", SessionUtil.getPrinfoSprnYn());
        LOG.debug(">>>>> kakaoLoginMobile type - {}", type);
        LOG.debug(">>>>> kakaoLoginMobile (REFERER) : {}" , request.getHeader("REFERER"));
        LOG.debug(">>>>> request.getRequestURI()  :{}" , request.getRequestURI());

        if (CommonUtil.nvl(SessionUtil.getPrinfoSprnYn()).contentEquals("")
                && !CommonUtil.nvl(request.getHeader("REFERER")).contentEquals("")
                && CommonUtil.nvl(request.getHeader("REFERER")).contains("dormantAccountSns") ) {
            SessionUtil.setPrinfoSprnYn("Y");
        }

        StringBuilder   url         = new StringBuilder();
        ModelMap        modelMap    = new ModelMap();

        try {
            url.append("https://kauth.kakao.com/oauth/authorize");
            url.append("?client_id=").append(kakaoAppId);
            url.append("&redirect_uri=").append(getStaticUrl(request)).append("/sns/kakaoLoginCallback");
            url.append("&response_type=code");


            modelMap.put("snsUrl", url.toString());
            modelMap.put("code", "200");
        } catch (Exception e) {
            modelMap.put("code", "500");
        }

        /* KSHOPSR-9546 핏콜 서비스 도입 */
        redirectUrl = getRedirectUrl(redirectUrl, fitCollYn, cardCode);
        snsAuthService.setSnsRedirectUrl(UrlValidator.validateRedirectUrl(redirectUrl));
        LOG.debug(">>>>> kakaoLoginMobile snsRedirectUrl - {}", SessionUtil.getSnsRedirectUrl());
        SessionUtil.setSnsLoginType(type);
        SessionUtil.setSaId(said); // NKSHOPEMC-54-new
        SessionUtil.setSnsLoginYn("Y");

        return modelMap;
    }

    @RequestMapping(value = "/kakaoLoginApp")
    public CustomEMCModel kakaoLoginApp(HttpServletRequest req, HttpServletResponse res,
                                      @RequestParam(value="type", required=false, defaultValue="") String type,
                                      @RequestParam(value="sslYn", required=false, defaultValue="N") String sslYn,
                                      @RequestParam(value="redirectUrl", required=false, defaultValue="") String redirectUrl,
                                      SocialLoginAppSVO       svo
    ) throws RestException {

        LOG.info(">>>>> kakaoLogin redirectUrl ({}), session snsRedirectUrl ({})" , redirectUrl, SessionUtil.getSnsRedirectUrl());
        if (null != svo && !StringUtils.isEmpty(svo.getSnsUsrId())){
            String snsRedirectUrl = SessionUtil.getSnsRedirectUrl();
            snsAuthService.setSnsRedirectUrl(UrlValidator.validateRedirectUrl(redirectUrl));
            SessionUtil.setSnsLoginType(type);
            svo.setSnsTpCd(SNS_TP_KAKAOTALK);
            SessionUtil.setSnsLoginYn("Y");
            /*
             * if (StringUtils.isEmpty(SessionUtil.getSnsTpcd())) {
             * SessionUtil.setSnsTpcd(SNS_TP_KAKAOTALK); }
             */
            CustomerSnsLinkRVO  rvo         = new CustomerSnsLinkRVO();

            try {

                LOG.debug(">>>>> kakaoLoginApp getPrinfoSprnYn - {}", SessionUtil.getPrinfoSprnYn());
                LOG.debug(">>>>> kakaoLoginApp SnsLoginType - {}", SessionUtil.getSnsLoginType());
                LOG.debug(">>>>> kakaoLoginApp (REFERER) : {}" , req.getHeader("REFERER"));
                LOG.debug(">>>>> request.getRequestURI()  :{}" , req.getRequestURI());

                /* 휴면 계정 복원 안내 화면에서 넘어 옴. 복원 유무 값을 셋팅 후 세션에서 지움 */
                if (!CommonUtil.nvl(SessionUtil.getPrinfoSprnYn()).contentEquals("") && SessionUtil.getPrinfoSprnYn().equalsIgnoreCase("Y")) {
                    svo.setPrinfoSprnStorYn("Y");
                    SessionUtil.removePrinfoSprnYn();
                    CommonUtil.setSystemId(svo);
                }

                // 약관 동의 내역
                Map<String, Object> data = new HashMap<String, Object>();

                data.put("terms_01", StringUtil.isNotEmpty(svo.getTerms_01()) ? true : false);
                data.put("terms_02", StringUtil.isNotEmpty(svo.getTerms_02()) ? true : false);
                data.put("terms_03", StringUtil.isNotEmpty(svo.getTerms_03()) ? true : false);
                data.put("terms_04", StringUtil.isNotEmpty(svo.getTerms_04()) ? true : false);

                svo.setTerms(data);

                LOG.info(">>>>> kakaoLoginSvo : {}", svo);
                rvo     = snsAuthService.getSocialLoginInfoApp(svo);
                LOG.info(">>>>> kakaoLoginRvo : {}", rvo);
                rvo.setSnsTpCd(SNS_TP_KAKAOTALK);

                /* KSHOPSR-9546 핏콜 서비스 도입 */
                if((StringUtil.isNotEmpty(snsRedirectUrl) && snsRedirectUrl.indexOf("fitCollYn=Y") > -1)) {
                    return snsToAppCrdLink(rvo.getSnsTpCd(), rvo.getSnsUsrId(), snsRedirectUrl);
                } else {
                    return processSocialLogin(req, res, rvo);
                }
            } catch (Exception e) {
                //TODO: handle exception
                throw new RestException(e.getMessage());
            }

        } else {
            return errorSocialLogin(req, res);
        }
    }

    @SuppressWarnings("unchecked")
    @RequestMapping(value = "/kakaoLoginCallback")
    public CustomEMCModel kakaoLoginCallback(HttpServletRequest req,HttpServletResponse res,
                                                           @RequestParam(value="error", required=false, defaultValue="") String error,
                                                           @RequestParam(value="code", required=false, defaultValue="") String code,
                                                           @RequestParam(value="type", required=false, defaultValue="") String type,
                                                           @RequestParam(value="atTk", required=false, defaultValue="") String atTk,
                                                           @RequestParam(value="rtTk", required=false, defaultValue="") String rtTk,
                                                           @RequestParam(value="redirectUrl", required=false, defaultValue="") String redirectUrl
    ) throws RestException {

        LOG.info(">>>>> kakaoLoginCallback no redirectUrl, session snsRedirectUrl ({})" , SessionUtil.getSnsRedirectUrl());
        LOG.debug(">>>>> kakaoLoginCallback getPrinfoSprnYn - {}", SessionUtil.getPrinfoSprnYn());
        LOG.debug(">>>>> kakaoLoginCallback SnsLoginType - {}", SessionUtil.getSnsLoginType());
        LOG.debug(">>>>> kakaoLoginCallback (REFERER) : {}" , req.getHeader("REFERER"));
        LOG.debug(">>>>> request.getRequestURI()  :{}" , req.getRequestURI());

        AlphaPointSummarySVO alphaPointSVO = new AlphaPointSummarySVO();

        // APP 콜백이고, redirectUrl이 있을 경우, Session에 추가
        if(isNotEmpty(redirectUrl)) {
            SessionUtil.setSnsRedirectUrl(redirectUrl);
        }

        clearLoginSession();

        SocialLoginSVO      svo         = new SocialLoginSVO();
        CustomerSnsLinkRVO  rvo         = new CustomerSnsLinkRVO();
        CustomEMCModel      cem;
        String returnUrl = "";

        /*
         * 최초 sns code 를 가지고 정보를 가져온다.
         * 1. 등록된 계정이 있다면 바로 로그인
         *  1-1. 토큰 업데이트
         * 2. 없다면 토큰 정보 내려줌.
         *
         * sns code가 없다면 atTk, rtTk 값을 검사한다.
         * - APP SNS LOGIN 시 해당 값들을 앱에서 제공한다.
         */

        if (!StringUtils.isEmpty(code) || (!StringUtils.isEmpty(atTk) && !StringUtils.isEmpty(rtTk))) {
            LOG.info(">>>>> kakaoLoginCallback code - {}", code);
            LOG.info(">>>>> kakaoLoginCallback atTk : {}" , atTk);
            LOG.info(">>>>> kakaoLoginCallback rtTk : {}" , rtTk);
            svo.setCode(code);
            svo.setAtTk(atTk);
            svo.setRtTk(rtTk);
            svo.setSnsTpCd(SNS_TP_KAKAOTALK);
            if(!type.equals("snsLink")) {
                SessionUtil.setSnsLoginYn("Y");
            } else {
                SessionUtil.setSnsLoginYn("N");
            }

            try {
                /* 휴면 계정 복원 안내 화면에서 넘어 옴. 복원 유무 값을 셋팅 후 세션에서 지움 */
                if (!CommonUtil.nvl(SessionUtil.getPrinfoSprnYn()).contentEquals("") && SessionUtil.getPrinfoSprnYn().equalsIgnoreCase("Y") ) {
                    svo.setPrinfoSprnStorYn("Y");
                    SessionUtil.removePrinfoSprnYn();
                    CommonUtil.setSystemId(svo);
                }

                rvo     = snsAuthService.getSocialLoginInfo(svo);
                rvo.setSnsTpCd(SNS_TP_KAKAOTALK);

                if(!isEmpty(rvo.getCstId())) {
                    CustomerRVO apRvo = customerService.searchCustomerByCstId(rvo.getCstId());
                    apRvo.setBirDate(apRvo.getBirDate2());
                    apRvo.setSnsTpCd(SNS_TP_KAKAOTALK);
                    // 4대정보 갱신이 필요할 경우 사용
                    SessionUtil.setSnsCstId(rvo.getCstId());
                    SessionUtil.setSnsTpcd(SNS_TP_KAKAOTALK);
                    SessionUtil.setAuthSnsTpCd(SNS_TP_KAKAOTALK);
                    try {
                        SessionUtil.setApUser(objectMapper.writeValueAsString(apRvo));
                    } catch (Exception e) {
                        throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파 유저 정보 저장 중 오류가 발생했습니다.");
                    }
                }
                else {
                    // 가입정보가 없는데 snsUser 정보가 없는 경우 (통합계정이 있고 인증정보 불일치)
                    if(rvo.getNewJoinNeedYn().equals(YN_N)) {
                        CustomEMCModel  mv      = new CustomEMCModel(checkLogin(), staticUrlManager, null);
                        mv.addObject("errorYn", "Y");
                        mv.addObject("errorMsg", "이미 등록한 소셜 계정이 있습니다. 소셜 계정 삭제 후 이용이 가능합니다.");
                        mv.addObject("rvo", null);
                        return mv;
                    }
                }

                // CI가 있을 경우, 세션에 저장 -> 이 후 통합회원 검증 시 사용
                if(!isEmpty(rvo.getCi())) {
                    SessionUtil.setApCi(rvo.getCi());
                    rvo.setCiExistsYn(YN_Y);
                    rvo.setCi(null);
                } else {
                    rvo.setCiExistsYn(YN_N);
                }

                // 연동이 아닌 경우 (구) 알파포인트 조회
                if(!isEmpty(rvo.getCstId()) && !type.equals("snsLink")) {
                    alphaPointSVO.setCstId(rvo.getCstId());
                    AlphaPointSummaryRVO alphaPointRVO = mypageAlphaService.getSummaryAlphaPoint(alphaPointSVO);

                    int alphaPoint = Integer.parseInt(CommonUtil.nvl(alphaPointRVO.getUsePssApnAmt(), "0"));
                    rvo.setAlphaPoint(alphaPoint);
                }

                /* KSHOPSR-9546 핏콜 서비스 도입 */
                if((StringUtil.isNotEmpty(SessionUtil.getSnsRedirectUrl()) && SessionUtil.getSnsRedirectUrl().indexOf("fitCollYn=Y") > -1)) {
                    cem = snsToAppCrdLink(rvo.getSnsTpCd(), rvo.getSnsUsrId(), SessionUtil.getSnsRedirectUrl());
                } else {
                    cem = processSocialLogin(req, res, rvo);
                }
            } catch (Exception e) {
                //TODO: handle exception
                throw new RestException(e.getMessage());
            }

        } else {
            return errorSocialLogin(req, res);
        }
        return cem;
    }

    @RequestMapping(value = "/appleLogin")
    public void appleLogin(HttpServletRequest req, HttpServletResponse res,
                                                      @RequestParam(value="type", required=false, defaultValue="") String type,
                                                      @RequestParam(value="redirectUrl", required=false, defaultValue="") String redirectUrl
    ) throws IOException {

        LOG.info(">>>>> appleLogin redirectUrl ({}), fitCollYn ({}), cardCode ({})" , redirectUrl);

        LOG.debug(">>>>> appleLogin getPrinfoSprnYn - {}", SessionUtil.getPrinfoSprnYn());
        LOG.debug(">>>>> appleLogin SnsLoginType - {}", SessionUtil.getSnsLoginType());
        LOG.debug(">>>>> appleLogin (REFERER) : {}" , req.getHeader("REFERER"));
        LOG.debug(">>>>> request.getRequestURI()  :{}" , req.getRequestURI());

        if (CommonUtil.nvl(SessionUtil.getPrinfoSprnYn()).contentEquals("")
                && !CommonUtil.nvl(req.getHeader("REFERER")).contentEquals("")
                && CommonUtil.nvl(req.getHeader("REFERER")).contains("dormantAccountSns") ) {
            SessionUtil.setPrinfoSprnYn("Y");
        }

        StringBuilder url = new StringBuilder();

        if(!type.equals("snsLink")) {
            SessionUtil.setSnsLoginYn("Y");
        } else {
            SessionUtil.setSnsLoginYn("N");
        }



        try {
            url.append("https://appleid.apple.com/auth/authorize");
            url.append("?client_id=").append(appleClientId);
            url.append("&redirect_uri=").append(getStaticUrl(req)+"/appleLoginCallback");
            url.append("&state=")
                    .append(type)
                    .append("_")
                    .append(UUID.randomUUID().toString());
            url.append("&response_type=code%20id_token&response_mode=form_post&scope=name%20email&state=xyz123&nonce=abc987");
        } catch (Exception e) {
            LOG.error("애플 로그인 URL 생성 중 오류가 발생했습니다. ::: {}", e.getMessage());
            throw new RestException("애플 로그인 URL 생성 중 오류가 발생했습니다.");
        }

        LOG.info("url.toString() = " + url.toString());

        snsAuthService.setSnsRedirectUrl(UrlValidator.validateRedirectUrl(redirectUrl));
        LOG.debug(">>>>> appleLogin snsRedirectUrl - {}", SessionUtil.getSnsRedirectUrl());
        SessionUtil.setSnsLoginType(type);

        URI uri = URI.create(url.toString());
        LOG.info("uri.toString() = " + uri.toString());
        String cookieHeader = req.getHeader("Cookie");
        LOG.info("Original Cookie header = {}", cookieHeader);
        res.sendRedirect(uri.toString());
    }

    @RequestMapping(value = "/appleLoginApp")
    public RestResponse<CustomEMCModel> appleLoginApp(HttpServletRequest req, HttpServletResponse res,
                                                      @RequestParam(value="type", required=false, defaultValue="") String type,
                                                      @RequestParam(value="sslYn", required=false, defaultValue="N") String sslYn,
                                                      @RequestParam(value="redirectUrl", required=false, defaultValue="") String redirectUrl,
                                                      @RequestParam(value="appVersion", required=false, defaultValue="") String appVersion,
                                                      SocialLoginAppSVO       svo
    ) throws RestException {

        LOG.info(">>>>> appleLoginApp redirectUrl ({}), session snsRedirectUrl ({})" , redirectUrl, SessionUtil.getSnsRedirectUrl());

        if (null != svo && !StringUtils.isEmpty(svo.getSnsUsrId())){
            String snsRedirectUrl = SessionUtil.getSnsRedirectUrl();
            snsAuthService.setSnsRedirectUrl(UrlValidator.validateRedirectUrl(redirectUrl));
            SessionUtil.setSnsLoginType(type);
            svo.setSnsTpCd(SNS_TP_APPLE);
            SessionUtil.setSnsLoginYn("Y");
            /*
             * if (StringUtils.isEmpty(SessionUtil.getSnsTpcd())) {
             * SessionUtil.setSnsTpcd(SNS_TP_KAKAOTALK); }
             */
            CustomerSnsLinkRVO  rvo         = new CustomerSnsLinkRVO();

            try {
                LOG.debug(">>>>> appleLoginApp getPrinfoSprnYn - {}", SessionUtil.getPrinfoSprnYn());
                LOG.debug(">>>>> appleLoginApp SnsLoginType - {}", SessionUtil.getSnsLoginType());
                LOG.debug(">>>>> appleLoginApp (REFERER) : {}" , req.getHeader("REFERER"));
                LOG.debug(">>>>> request.getRequestURI()  :{}" , req.getRequestURI());
                LOG.info(">>>>> appleLoginApp  appVersion :{}" , appVersion);

                rvo     = snsAuthService.getSocialLoginInfoApp(svo);
                rvo.setSnsTpCd(SNS_TP_APPLE);
                rvo.setAppVersion(appVersion);

                /* KSHOPSR-9546 핏콜 서비스 도입 */
                if((StringUtil.isNotEmpty(snsRedirectUrl) && snsRedirectUrl.indexOf("fitCollYn=Y") > -1) ||
                        (StringUtil.isNotEmpty(redirectUrl) && redirectUrl.indexOf("fitCollYn=Y") > -1)) {
                    // 미사용으로 인한 주석 처리
                    //return snsToAppCrdLink(rvo.getSnsTpCd(), rvo.getSnsUsrId(), snsRedirectUrl);
                    throw null;
                } else {
                    return new RestResponse<>(processSocialLogin(req, res, rvo), HttpStatus.OK.toString(), "성공");
                }
            } catch (Exception e) {
                //TODO: handle exception
                throw new RestException(e.getMessage());
            }

        } else {
            // 미사용으로 인한 주석 처리
            //return errorSocialLogin(req, res);
            return new RestResponse<>(HttpStatus.OK.toString(), "성공");
        }
    }

    @SuppressWarnings("unchecked")
    @RequestMapping(value = "/appleLoginCallback")
    @ResponseBody
    public CustomEMCModel appleLoginCallback(HttpServletRequest req, HttpServletResponse res,
                                             @RequestParam(value="type", required=false, defaultValue="") String type,
                                             @RequestParam(value="code", required=false, defaultValue="") String code
    ) throws RestException {
        AlphaPointSummarySVO alphaPointSVO = new AlphaPointSummarySVO();
        SocialLoginSVO      svo         = new SocialLoginSVO();
        CustomerSnsLinkRVO  rvo         = new CustomerSnsLinkRVO();
        CustomEMCModel cem;

        LOG.info(">>>>> appleLoginCallback no redirectUrl, session snsRedirectUrl ({})", SessionUtil.getSnsRedirectUrl());
        LOG.debug(">>>>> appleLoginCallback getPrinfoSprnYn - {}", SessionUtil.getPrinfoSprnYn());
        LOG.debug(">>>>> appleLoginCallback SnsLoginType - {}", SessionUtil.getSnsLoginType());
        LOG.debug(">>>>> appleLoginCallback (REFERER) : {}" , req.getHeader("REFERER"));
        LOG.debug(">>>>> request.getRequestURI()  :{}" , req.getRequestURI());

        /*
         * 최초 sns code 를 가지고 정보를 가져온다.
         * 1. 등록된 계정이 있다면 바로 로그인
         *  1-1. 토큰 업데이트
         * 2. 없다면 토큰 정보 내려줌.
         *
         * sns code가 없다면 atTk, rtTk 값을 검사한다.
         * - APP SNS LOGIN 시 해당 값들을 앱에서 제공한다.
         */

        clearLoginSession();

        if (!StringUtils.isEmpty(code)) {
            LOG.info(">>>>> appleLoginCallback code - {}", code);
            LOG.info(">>>>> appleLoginCallback redirectUri - {}", getStaticUrl(req)+"/appleLoginCallback");
            svo.setCode(code);
            svo.setRedirectUrl(getStaticUrl(req)+"/appleLoginCallback");
            svo.setSnsTpCd(SNS_TP_APPLE);

            try{
                svo.setClientSecret(snsUtil.generateClientSecret(appleClientId));
            } catch(Exception e) {
                LOG.error("APPLE CLIENT_SECRET CREATE ERROR ::: {}", e.getMessage());
                throw new RestException("APPLE CLIENT_SECRET CREATE ERROR ::: {}", e.getMessage());
            }

            if(!type.equals("snsLink")) {
                SessionUtil.setSnsLoginYn("Y");
            } else {
                SessionUtil.setSnsLoginYn("N");
            }

            try {

                LOG.info(">>>>> appleLoginCallback (REFERER) : {}" , req.getHeader("REFERER"));
                /* 휴면 계정 복원 안내 화면에서 넘어 옴. 복원 유무 값을 셋팅 후 세션에서 지움 */
                if (!CommonUtil.nvl(SessionUtil.getPrinfoSprnYn()).contentEquals("") && SessionUtil.getPrinfoSprnYn().equalsIgnoreCase("Y") ) {
                    svo.setPrinfoSprnStorYn("Y");
                    SessionUtil.removePrinfoSprnYn();
                    CommonUtil.setSystemId(svo);
                }

                rvo     = snsAuthService.getSocialLoginInfo(svo);
                rvo.setSnsTpCd(SNS_TP_APPLE);

                if(!isEmpty(rvo.getCstId())) {
                    CustomerRVO apRvo = customerService.searchCustomerByCstId(rvo.getCstId());
                    apRvo.setBirDate(apRvo.getBirDate2());
                    apRvo.setSnsTpCd(SNS_TP_APPLE);
                    // 4대정보 갱신이 필요할 경우 사용
                    SessionUtil.setSnsCstId(rvo.getCstId());
                    SessionUtil.setSnsTpcd(SNS_TP_APPLE);
                    SessionUtil.setAuthSnsTpCd(SNS_TP_APPLE);
                    try {
                        SessionUtil.setApUser(objectMapper.writeValueAsString(apRvo));
                    } catch (Exception e) {
                        throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파 유저 정보 저장 중 오류가 발생했습니다.");
                    }
                }
                else {
                    // 가입정보가 없는데 snsUser 정보가 없는 경우 (통합계정이 있고 인증정보 불일치)
                    if(rvo.getNewJoinNeedYn().equals(YN_N)) {
                        CustomEMCModel  mv      = new CustomEMCModel(checkLogin(), staticUrlManager, null);
                        mv.addObject("errorYn", "Y");
                        mv.addObject("errorMsg", "이미 등록한 소셜 계정이 있습니다. 소셜 계정 삭제 후 이용이 가능합니다.");
                        mv.addObject("rvo", null);
                        return mv;
                    }
                }

                // CI가 있을 경우, 세션에 저장 -> 이 후 통합회원 검증 시 사용
                if(!isEmpty(rvo.getCi())) {
                    SessionUtil.setApCi(rvo.getCi());
                    rvo.setCiExistsYn(YN_Y);
                    rvo.setCi(null);
                } else {
                    rvo.setCiExistsYn(YN_N);
                }

                // 연동이 아닌 경우 (구) 알파포인트 조회
                if(!isEmpty(rvo.getCstId()) && !type.equals("snsLink")) {
                    alphaPointSVO.setCstId(rvo.getCstId());
                    AlphaPointSummaryRVO alphaPointRVO = mypageAlphaService.getSummaryAlphaPoint(alphaPointSVO);

                    int alphaPoint = Integer.parseInt(CommonUtil.nvl(alphaPointRVO.getUsePssApnAmt(), "0"));
                    rvo.setAlphaPoint(alphaPoint);
                }

                cem = processSocialLogin(req, res, rvo);
            } catch (Exception e) {
                //TODO: handle exception
                throw new RestException(e.getMessage());
            }

        } else {
            return errorSocialLogin(req, res);
        }
        return cem;
    }

    public CustomEMCModel processSocialLogin(HttpServletRequest req, HttpServletResponse res,
                                             CustomerSnsLinkRVO  rvo) throws IOException, ViewException {


        String              context     = "/" + DeviceUtil.getDevice(req).toLowerCase();
        RedirectView        rv          = new RedirectView();
        boolean             bIsEC       = (context.contains("ec"));
        CustomEMCModel  mv          = null;
        String              sessionUrl  = SessionUtil.getSnsRedirectUrl();
        String              snsType     = SessionUtil.getSnsLoginType();
        String              saId		= SessionUtil.getSaId(); // NKSHOPEMC-54-new
        String              domainUrl   = getStaticUrl(req);
        String 				redirectUrl = "";
        String 				secPwInfoUrl= "";
        SnsSecPwdRVO		snsRVO		= new SnsSecPwdRVO();
        String				cstId		= SessionUtil.getCstId();

        try {

            LOG.info("processSocialLogin sessionUrl 1 = " + sessionUrl);
            LOG.info("processSocialLogin snsType 1 = " + snsType);
            LOG.info("processSocialLogin saId 1 = " + saId);
            LOG.info("processSocialLogin deviceType 1 = " + (bIsEC ? "PC" : "MO"));
            LOG.info(">>>>> 인증 토큰 갱신(processSocialLogin) authToken({})" , rvo.getAuthToken());

            LOG.info(">>>>> processSocialLogin rvo({})" , rvo.toString());

            /* 휴면 처리 테스트 로그 */
            LOG.info("processSocialLogin  ReStorePrinfoYN ({}) ", rvo.getReStorePrinfoYN());
            LOG.info("processSocialLogin  PrinfoSprnStorYn ({}) ", rvo.getPrinfoSprnStorYn());
            LOG.info("processSocialLogin  SnsLinkYn ({}) ", rvo.getSnsLinkYn());
            LOG.info("processSocialLogin  cstId ({}) ", cstId);

            /* sns 휴면 복원이 정상 처리 되었다면, 이 세션의 값을 이용해서 메인에서 알럿을 띄워준다 */
            if(!CommonUtil.nvl(rvo.getReStorePrinfoYN()).contentEquals("") && rvo.getReStorePrinfoYN().equalsIgnoreCase("Y")) {
                SessionUtil.setReStorePrinfoYN("Y");
            }

            SessionUtil.setSnsLoginType(rvo.getSnsTpCd());
            SessionUtil.setSnsTpcd(rvo.getSnsTpCd());
            SessionUtil.setSnsLoginId(rvo.getSnsUsrId());

            //SessionUtil.removeSnsLoginType();

            // 기존에 연동되어 있는 계정은 로그인 처리 진행
            // if (false) {
            if (rvo != null && !"Y".equals(rvo.getPrinfoSprnStorYn()) && "Y".equals(rvo.getSnsLinkYn())
                    && (StringUtils.isEmpty(cstId) || !StringUtils.isEmpty(cstId) && rvo.getCstId().contentEquals(cstId))) {
                // 2차 sns 정보를 가져온다.
//                snsRVO		= snsAuthService.getSnsSecPwdInfo(rvo.getCstId());
//
//                LOG.info("processSocialLogin sessionUrl 2 snsRVO = " + snsRVO);
//
//                /* sns 휴면 복원이 정상 처리 되었다면, 2차 비밀번호 안내 등 안타게.. */
//                if(!CommonUtil.nvl(rvo.getReStorePrinfoYN()).contentEquals("") && rvo.getReStorePrinfoYN().equalsIgnoreCase("Y")
//                        || rvo.getSnsTpCd().equals(SNS_TP_APP_CARD)) {
//                    snsRVO.setSecPwdInfoYn("Y");
//                    snsRVO.setSecPwdUseFlag("0");
//                }

                // SessionUtil.setSnsJoinYn("Y")

                redirectUrl     = (bIsEC) ? jwtConfig.getDefaultLoginSuccessUrlEC() : jwtConfig.getDefaultLoginSuccessUrlMC();
                //domainUrl       = domainUrl.replace("/custord", "");

                // 기존 도메인이 아닌 다른 도메인으로 리다이렉트를 방지한다.
                if (!StringUtils.isEmpty(sessionUrl)) {
                    if (!sessionUrl.contains("/custord") && !sessionUrl.contains("/display")) {
                        sessionUrl		= redirectUrl;
                    }
                }

                if (!StringUtils.isEmpty(sessionUrl) && (sessionUrl.contains("modifyCustInfo") || sessionUrl.contains("deliveryAddress"))) {
                    SessionUtil.setSnsLoginAuthYn("Y");
                }

                // 회원정보 수정 시 들어오는 snsType을 보고 체크
                if (!StringUtils.isEmpty(snsType) && (snsType.equals("snsModify") || snsType.equals("snsDelivery"))) {
                    SessionUtil.setSnsLoginAuthYn("Y");
                }

                if (!StringUtils.isEmpty(sessionUrl) && sessionUrl.contains(",")) {
                    sessionUrl = sessionUrl.split(",")[1];
                }
                LOG.info("processSocialLogin sessionUrl 2 = " + sessionUrl);
                LOG.info("processSocialLogin snsType 2 = " + snsType);
                LOG.info("processSocialLogin saId 2 = " + saId);

                //SessionUtil.setSnsLoginYn("Y");

                snsAuthService.createLoginInfo(res, rvo);


                // 회원 장바구니 동기화
                snsAuthService.modifySwitchMembers();

                //mv          = new CustomModelAndView(staticUrlManager);
                mv          = new CustomEMCModel(staticUrlManager);

                mv.addObject("snsType", snsType);

                // 모바일인 경우 리다이렉트 페이지 하나 생성하고
                // uri 스킴 호출 후 리다이

                // 최초 sns 로그인이면서 바로결제 또는 장바구니 url 이 아닌 경우는 2차 비밀번호 안내 페이지로 이동
//                if ("N".equals(snsRVO.getSecPwdInfoYn()) &&
//                        ( StringUtils.isEmpty(sessionUrl) || ((!StringUtils.isEmpty(sessionUrl) && !sessionUrl.contains("tmpOrdSeq"))
//                                && (!StringUtils.isEmpty(sessionUrl) && !sessionUrl.contains("basket"))))
//                ) {
//                    secPwInfoUrl 	= domainUrl + "/custord/" + ((bIsEC)?"ec":"mc")+ "/customer/secPwdGuide?snsTpCd=" + rvo.getSnsTpCd();
//                }

                if (isEmpty(sessionUrl) || sessionUrl.contains("loginProcess")) {
                    // redirectUrl 	= domainUrl + redirectUrl;
                    mv.addObject("redirectUrl", redirectUrl);
                } else {
                    // redirectUrl		= sessionUrl;
                    mv.addObject("redirectUrl", sessionUrl);
                }

                LOG.info("processSocialLogin sessionUrl 3 = " + sessionUrl);
                LOG.info("processSocialLogin saId 3 = " + saId);

                LOG.info("processSocialLogin bIsEC 3-2 = " + (bIsEC ? "PC" : "MO"));
                LOG.info("processSocialLogin snsType 3-2 = " + snsType);
                LOG.info("processSocialLogin snsTpCd 3-2 = " + rvo.getSnsTpCd());
                /* IOS 세션 공유 안되는 문제로 로컬 스토리지 사용 위해 넣음 - 로컬 스토리지는 마지막 값을 기억하고 있음*/
                if(!CommonUtil.nvl(rvo.getReStorePrinfoYN()).contentEquals("") && rvo.getReStorePrinfoYN().equalsIgnoreCase("Y")) {
                    mv.addObject("reStorePrinfoYN", "Y");
                }

                /* 로그인 및 앱 카드 인 경우, 인증토큰을 갱신*/
                if( SNS_TP_APP_CARD.equals(rvo.getSnsTpCd()) &&  snsType.equals("snsLogin")) {
                    AppCardBaseSVO acSvo = new AppCardBaseSVO();
                    acSvo.setToken(rvo.getToken());
                    acSvo.setTransNo(rvo.getTransNo());
                    acSvo.setStoreUserNo(rvo.getCstId());
                    AppCardCustomerRVO acRvo = snsAuthService.authPass(acSvo);
                    LOG.info("processSocialLogin authToken 3-2-1 = " + acRvo.getAuthToken());
                    rvo.setAuthToken(acRvo.getAuthToken());
                }

                mv.addObject("snsType", snsType);
                mv.addObject("rvo",     rvo);
                mv.addObject("snsRVO",  snsRVO);

                mv.addObject("snsTpCd",     rvo.getSnsTpCd());
                mv.addObject("said", saId);
                mv.addObject("secPwInfoUrl", secPwInfoUrl);
                mv.addObject("basketCnt", custOrdDefaultService.getMCBasicInfo().getBasketCnt());
            } else { // 신규
                //mv          = new CustomModelAndView(staticUrlManager);
                mv          = new CustomEMCModel(staticUrlManager);
                checkLogin();

                if (rvo != null && "Y".equals(rvo.getPrinfoSprnStorYn())) { /*분리 보관 회원*/
                    /* session에 고객 분리보관 유무를 넣는다, 복원 완료시 세션에서 해당 값 제거 */
                    SessionUtil.setPrinfoSprnYn("Y");
                    snsType = "dormant";
                    LOG.debug(">>>>> processSocialLogin setPrinfoSprnYn - {} , snsType - {} ", SessionUtil.getPrinfoSprnYn(), snsType);
                }

                mv.addObject("snsType", 	snsType);
                mv.addObject("redirectUrl", sessionUrl);
                mv.addObject("rvo", 		rvo);

                if (SNS_TP_KAKAOTALK.equals(rvo.getSnsTpCd())) {
                    CustomerFindSVO customerFindSVO = new CustomerFindSVO();
                    // 정보 확인
                    boolean joinInfo = true;
                    customerFindSVO.setSnsTpCd(rvo.getSnsTpCd());

                    // 이름 체크
                    if(isEmpty(rvo.getDsyUsrNm())) {
                        joinInfo = false;
                    } else {
                        if(Pattern.matches("^[가-힣]*$", rvo.getDsyUsrNm())) {
                            customerFindSVO.setCustNm(rvo.getDsyUsrNm());
                        } else if(Pattern.matches("^[a-zA-Z]*$", rvo.getDsyUsrNm())) {
                            if(rvo.getDsyUsrNm().length() > 20) {
                                joinInfo = false;
                            } else {
                                customerFindSVO.setCustNm(rvo.getDsyUsrNm());
                                customerFindSVO.setCustEngNm(rvo.getDsyUsrNm());
                            }
                        } else {
                            joinInfo = false;
                        }
                    }
                    // 전화번호 체크
                    if(isEmpty(rvo.getPhoneNo())) {
                        joinInfo = false;
                    } else {
                        // 정합성 체크
                        // 휴대폰 번호가 10자리, 11자리가 아닌경우
                        if(rvo.getPhoneNo().length() < 10 && rvo.getPhoneNo().length() > 11) {
                            joinInfo = false;
                        }
                        customerFindSVO.setPhoneNo(rvo.getPhoneNo());
                    }
                    // 생년월일 체크
                    if(isEmpty(rvo.getBirthday())) {
                        joinInfo = false;
                    } else {
                        String birthday = rvo.getBirthday().replaceAll("[^0-9]","");
                        if(birthday.length() == 8) {
                            try {
                                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
                                sdf.setLenient(false);
                                sdf.parse(birthday);
                            } catch(ParseException e) {
                                joinInfo = false;
                            }
                            // 회원가입 파라미터가 유효한 경우 14세 체크
                            if(joinInfo) {
                                int birthYear = Integer.parseInt(rvo.getBirthday().substring(0,4));
                                int birthMonth = Integer.parseInt(rvo.getBirthday().substring(4,6));
                                int birthDay = Integer.parseInt(rvo.getBirthday().substring(6));
                                if(DateUtil.getAge(birthYear, birthMonth, birthDay) < 14) joinInfo = false;
                            }
                            customerFindSVO.setBirDate(birthday);
                        } else {
                            joinInfo = false;
                        }
                    }

                    // 성별 체크
                    if(isEmpty(rvo.getGender())) {
                        joinInfo = false;
                    } else {
                        String gender = "1";
                        if(rvo.getGender().equalsIgnoreCase("female") || rvo.getGender().equals("F")) {
                            gender = "2";
                        }
                        customerFindSVO.setGnrTpCd(gender);
                    }

                    if(rvo.getServiceTerms() != null && rvo.getServiceTerms().size() > 0) {
                        LOG.info("ServiceTerms : {}", rvo.getServiceTerms());
                    } else {
                        joinInfo = false;
                    }

                    if(StringUtil.isNotEmpty(rvo.getSnsUsrId())) {
                        customerFindSVO.setSnsUsrId(rvo.getSnsUsrId());
                    }

                    // 고객 정보로 가입이력 확인
                    if(joinInfo) {
                        List<CustomerFindRVO> result = customerService.findCustomerIdForWithdrawal(customerFindSVO);
                        LOG.info("result size : {}", result.size());

                        // 기존 가입 이력 있음.
                        if (result == null || result.size() == 0) {
                            CustomerSNSJoinSVO customerSNSJoinSVO = new CustomerSNSJoinSVO();

                            // 서비스 약관 동의 여부 확인
            				/*
            				KakaoServiceTermsRVO serviceRvo = snsAuthService.kakaoServiceTerms(rvo);

                			if(serviceRvo != null) {
                				// 맞춤형 상품,혜택 안내 수신 동의 여부 (rmdPrdRcvYn)
                				serviceRvo.getService_terms().forEach((key, value) -> {LOG.info("kakaoSync Terms " + key + " : " + value);});
                			}
                			*/
                            BeanUtils.copyProperties(customerFindSVO, customerSNSJoinSVO);
                            customerSNSJoinSVO.setCustEmail(rvo.getEmail());
                            customerSNSJoinSVO.setSnsUsrId(rvo.getSnsUsrId());
                            customerSNSJoinSVO.setCustJoinAgreementYn(YN_Y);

//                            // 마지막 약관이 맞춤상품 추천
//                            if(StringUtil.isNotEmpty(rvo.getServiceTerms().get("terms_04")) && (boolean)rvo.getServiceTerms().get("terms_04") == true) {
//                                customerSNSJoinSVO.setRmdPrdRcvYn("Y");
//                            } else {
//                                customerSNSJoinSVO.setRmdPrdRcvYn("N");
//                            }
//                            LOG.info("rmdPrdRcvYn : {}", customerSNSJoinSVO.getRmdPrdRcvYn());
//
////                            String  strCstId    = customerService.joinSNSCustomer(customerSNSJoinSVO);
//                            CustomerSnsLinkRVO  snsRvo = new CustomerSnsLinkRVO();
//
//                            LOG.info(">>>>> joinBySns retrun cstId ({})" , strCstId);
//                            //LOG.info(">>>>> joinBySns bzetCode ({})" , customerJoinSVO.getBzetCode());
//
//                            if (StringUtil.isNotEmpty(strCstId)) {
//                                CustomerJoinSVO customerJoinSVO = new CustomerJoinSVO();
//
//                                snsRvo.setCstId(strCstId);
//                                snsRvo.setBzetCode(customerJoinSVO.getBzetCode()); // 제휴 코드 셋
//                                snsRvo.setSnsTpCd(customerSNSJoinSVO.getSnsTpCd());
//                                // 로그인 처리
//                                snsAuthService.createLoginInfo(res, snsRvo);
//                                // 회원 장바구니 동기화
//                                snsAuthService.modifySwitchMembers();
//
//                                BeanUtils.copyProperties(customerSNSJoinSVO, customerJoinSVO);
//                                customerJoinSVO.setCustId(strCstId);
//
//                                try {
//                                    if(StringUtil.isNotEmpty(customerJoinSVO.getEmail())) {
//                                        // 회원 가입 메일 전송
//                                        emailService.sendMailBySnsJoin(customerJoinSVO);
//
//                                        // 개인정보 수집 출처 안내 메일 전송
//                                        LOG.info(">>>>> joinBySns 개인정보 수집 출처 안내 메일 전송 snsTpCd ({})" , customerJoinSVO.getSnsTpCd());
//                                        emailService.sendPersnlInfoCllctNoty(customerJoinSVO);
//                                    }
//
//                                    emailService.rmdPrdRcvJoin(customerJoinSVO);
//                                } catch (Exception e) {
//                                    LOG.error("SEND EMAIL ERROR : {}", e.getMessage());
//                                }
//
//                                mv.addObject("snsType", "kakaoJoinSuccess");
//                                if (context.contains("ec")) {
//                                    mv.setViewName("ec/common/snsLoginProcess");
//                                } else {
//                                    mv.setViewName("mc/common/snsLoginProcess");
//                                }
//                            }
                            // 카카오는 로그인 콜백에서 회원가입 시키고 있어서 주석처리 )
                            //mv.addObject("snsType", "kakaoJoinSuccess");
                            if (context.contains("ec")) {
                                mv.setViewName("ec/common/snsLoginProcess");
                            } else {
                                mv.setViewName("mc/common/snsLoginProcess");
                            }
                        } else {
                            CustomerFindRVO customerData = result.get(0);
                            if (customerData.getWtwYn().equals("Y")  && customerData.getReJoinYn().equals("N")){
                                mv.addObject("snsType", "wtwCustomer");
                            }
                            if (context.contains("ec")) {
                                mv.setViewName("ec/common/snsLoginProcess");
                            } else {
                                mv.setViewName("mc/common/snsLoginProcess");
                            }
                        }
                    } else {
                        if (context.contains("ec")) {
                            mv.setViewName("ec/common/snsLoginProcess");
                        } else {
                            mv.setViewName("mc/common/snsLoginProcess");
                        }
                    }
                } else {
                    // 그외 처리는 snsLoginProcess 단에서 처리.
                    if (context.contains("ec")) {
                        mv.setViewName("ec/common/snsLoginProcess");
                    } else {
                        /* KSHOPSR-10717 앱카드 계정연결 시 ID로만 인증연결 (앱카드 인증 결과 조회 암호화) */
                        if( SNS_TP_APP_CARD.equals(rvo.getSnsTpCd()) && snsType.equals("snsLogin") && (isEmpty(sessionUrl) || sessionUrl.indexOf("fitCollYn=Y") < 0)) {
                            String ciEnc = "";
                            String diEnc = "";
                            String birthDateEnc = "";
                            String genderEnc = "";
                            String nameEnc = "";
                            String phoneNoEnc = "";
                            String nationEnc = "";
                            String emailEnc = "";
                            LOG.info(">>>>> processSocialLogin ci ({}), di ({}), birthday ({}), gender ({}), dsyUsrNm ({}), phoneNo ({}), nation ({}), email ({})"
                                    , rvo.getCi(), rvo.getDi(), rvo.getBirthday(), rvo.getGender(), rvo.getDsyUsrNm(), rvo.getPhoneNo(), rvo.getNation(), rvo.getEmail());
                            if(StringUtil.isNotEmpty(rvo.getCi())) {
                                ciEnc = URLEncoder.encode(aes256Cipher.encrypt(rvo.getCi()), "UTF-8");
                            }
                            if(StringUtil.isNotEmpty(rvo.getDi())) {
                                diEnc = URLEncoder.encode(aes256Cipher.encrypt(rvo.getDi()), "UTF-8");
                            }
                            if(StringUtil.isNotEmpty(rvo.getBirthday())) {
                                birthDateEnc = URLEncoder.encode(aes256Cipher.encrypt(rvo.getBirthday()), "UTF-8");
                            }
                            if(StringUtil.isNotEmpty(rvo.getGender())) {
                                String gender = "1";
                                if(rvo.getGender().equalsIgnoreCase("F")) {
                                    gender = "2";
                                }
                                genderEnc = URLEncoder.encode(aes256Cipher.encrypt(gender), "UTF-8");
                            }
                            if(StringUtil.isNotEmpty(rvo.getDsyUsrNm())) {
                                nameEnc = URLEncoder.encode(aes256Cipher.encrypt(rvo.getDsyUsrNm()), "UTF-8");
                            }
                            if(StringUtil.isNotEmpty(rvo.getPhoneNo())) {
                                phoneNoEnc = URLEncoder.encode(aes256Cipher.encrypt(rvo.getPhoneNo()), "UTF-8");
                            }
                            if(StringUtil.isNotEmpty(rvo.getNation())) {
                                nationEnc = URLEncoder.encode(aes256Cipher.encrypt(rvo.getNation()), "UTF-8");
                            }
                            if(StringUtil.isNotEmpty(rvo.getEmail())) {
                                emailEnc = URLEncoder.encode(aes256Cipher.encrypt(rvo.getEmail()), "UTF-8");
                            }

                            LOG.info(">>>>> processSocialLogin appCrd ciEnc : {}, diEnc : {}, birthDateEnc : {}, genderEnc : {}, nationEnc : {}, nameEnc : {}, phoneNoEnc : {}, emailEnc : {} "
                                    , ciEnc, diEnc, birthDateEnc, genderEnc, nationEnc, nameEnc, phoneNoEnc, emailEnc);

                            mv.addObject("ciEnc", ciEnc);
                            mv.addObject("diEnc", diEnc);
                            mv.addObject("birthDateEnc", birthDateEnc);
                            mv.addObject("genderEnc", genderEnc);
                            mv.addObject("nameEnc", nameEnc);
                            mv.addObject("phoneNoEnc", phoneNoEnc);
                            mv.addObject("nationEnc", nationEnc);
                            mv.addObject("emailEnc", emailEnc);
                        }
                        mv.setViewName("mc/common/snsLoginProcess");
                    }
                }
            }
        } catch (Exception e) {
            SessionUtil.removeSnsLoginType();
            throw new RestException(e.toString());
        }

        //SessionUtil.removeSnsRedirectUrl();
        // 썼으면 지워야지 ... 가입일때는.. 가입 완료 화면에서 지울거야.
        if(StringUtils.isEmpty(snsType) || !snsType.equalsIgnoreCase("snsJoin")) {
            SessionUtil.removeSnsRedirectUrl();
        }

        return mv;
    }

    public CustomEMCModel errorSocialLogin(HttpServletRequest req,HttpServletResponse res) throws RestException {
        String              context = "/" + DeviceUtil.getDevice(req).toLowerCase();
        boolean             bIsEC   = (context.contains("ec"));
            CustomEMCModel  mv      = new CustomEMCModel(checkLogin(), staticUrlManager, null);

        mv.addObject("errorYn", "Y");
        mv.addObject("rvo", null);

        if (bIsEC){
            mv.setViewName("ec/common/snsLoginProcess");
        } else {
        	/*
            if (StringUtils.isEmpty(SessionUtil.getSnsRedirectUrl())){
                mv.addObject("redirectUrl", "goLogin");
            } else {
                mv.addObject("redirectUrl", SessionUtil.getSnsRedirectUrl());
            }
            */
            mv.addObject("redirectUrl", "goLogin");
            mv.setViewName("mc/common/snsLoginProcess");
        }

        // 썼으면 지워야지
        SessionUtil.removeSnsRedirectUrl();
        SessionUtil.removeSaId(); // NKSHOPEMC-54-new

        return mv;
    }

    public ModelAndView errorAppCrdLink(String resultCode, String cstJnTp, String snsTpCd, String snsUsrId, String lnkTpCd, String redirectUrl) throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, custOrdDefaultService.getMCBasicInfo());

        mav.addObject("resultCode", resultCode);
        mav.addObject("redirectUrl", redirectUrl);

        // 핏콜 유입
        if(redirectUrl.indexOf("fitCollYn=Y") > -1) {
            // 툴팁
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

            mav.addObject("tooltip", tooltip);

            mav.addObject("cstJnTp", cstJnTp);
            mav.addObject("snsTpCd", snsTpCd);
            mav.addObject("lnkTpCd", lnkTpCd);
            mav.setViewName("mc/customer/appCrdLink");

            // 앱카드 로그인 일반계정 연결
        } else {
            CustomerSnsLinkRVO  rvo = new CustomerSnsLinkRVO();
            rvo.setSnsUsrId(snsUsrId);
            rvo.setSnsTpCd(SNS_TP_APP_CARD);
            rvo.setLnkTpCd(lnkTpCd);
            mav.addObject("snsType", "snsLogin");
            mav.addObject("rvo", rvo);
            mav.setViewName("mc/common/snsLoginProcess");
        }

        return mav;
    }

    public CustomEMCModel snsToAppCrdLink(String snsTpCd, String snsUsrId, String redirectUrl) throws ViewException {
        CustomEMCModel mav = new CustomEMCModel(checkLogin(), staticUrlManager, custOrdDefaultService.getMCBasicInfo());

        mav.addObject("snsTpCd", snsTpCd);
        mav.addObject("snsUsrId", snsUsrId);
        mav.addObject("redirectUrl", redirectUrl);
        mav.setViewName("mc/customer/appCrdLinkProcess");
        return mav;
    }

    public String getRedirectUrl(String redirectUrl, String fitCollYn, String cardCode) {
        if(StringUtil.isNotEmpty(fitCollYn)) {
            redirectUrl = redirectUrl + "&fitCollYn=" +  fitCollYn;
        }
        if(StringUtil.isNotEmpty(cardCode)) {
            redirectUrl = redirectUrl + "&cardCode=" +  cardCode;
        }
        return redirectUrl;
    }

    public String getStaticUrl(HttpServletRequest req) {
        String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));
        String device = DeviceUtil.getDevice(req);

        if (activeProfile.contentEquals("local")) {
            return "http://" +req.getServerName() + ":3000/custord/customer"; // 포트 필요없어질 시 제거
        } else {
            if(device.equals("EC")) {
                return webDomain + "/custord/customer";
            } else {
                return mobileDomain + "/custord/customer";
            }
        }
    }

    @RequestMapping(value = "/ktAlphaPolicy")
    public ModelAndView ktAlphaPolicy(HttpServletRequest request) throws ViewException {
        CustomModelAndView mav = null;
        String device = DeviceUtil.getDevice(request);

        try {
            if(device.equals("EC")) {
                mav = new CustomModelAndView(checkLogin(), staticUrlManager, custOrdDefaultService.getECBasicInfo());
                mav.addObject("termHTML", customerService.getClauseListByTerms());
                mav.setViewName("ec/customer/ktAlphaPolicy");
            } else {
                mav = new CustomModelAndView(checkLogin(), staticUrlManager, custOrdDefaultService.getMCBasicInfo());
                mav.addObject("termHTML", customerService.getClauseListByTerms());
                mav.setViewName("mc/customer/ktAlphaPolicy");
            }
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }

        return mav;
    }

    @RequestMapping(value = "/personalInfoPolicy")
    public ModelAndView personalInfoPolicy(HttpServletRequest request) throws ViewException {
        CustomModelAndView mav = null;
        String device = DeviceUtil.getDevice(request);

        if(device.equals("EC")) {
            mav = new CustomModelAndView(checkLogin(), staticUrlManager, custOrdDefaultService.getECBasicInfo());
            mav.setViewName("ec/customer/personalInfoCollectPolicy");
        } else {
            mav = new CustomModelAndView(checkLogin(), staticUrlManager, custOrdDefaultService.getMCBasicInfo());
            mav.setViewName("mc/customer/personalInfoCollectPolicy");
        }

        return mav;
    }

    @RequestMapping(value = "/personalInfoOptionalPolicy")
    public ModelAndView personalInfoOptionalPolicy(HttpServletRequest request) throws ViewException {
        CustomModelAndView mav = null;
        String device = DeviceUtil.getDevice(request);

        if(device.equals("EC")) {
            mav = new CustomModelAndView(checkLogin(), staticUrlManager, custOrdDefaultService.getECBasicInfo());
            mav.setViewName("ec/customer/personalInfoOptionalPolicy");
        } else {
            mav = new CustomModelAndView(checkLogin(), staticUrlManager, custOrdDefaultService.getMCBasicInfo());
            mav.setViewName("mc/customer/personalInfoOptionalPolicy");
        }

        return mav;
    }

    @RequestMapping(value = "/recommandPrdBenefit")
    public ModelAndView recommandPrdBenefit(HttpServletRequest request) throws ViewException {
        CustomModelAndView mav = null;
        String device = DeviceUtil.getDevice(request);

        if(device.equals("EC")) {
            mav = new CustomModelAndView(checkLogin(), staticUrlManager, custOrdDefaultService.getECBasicInfo());
            mav.setViewName("ec/customer/recommandPrdBenefit");
        } else {
            mav = new CustomModelAndView(checkLogin(), staticUrlManager, custOrdDefaultService.getMCBasicInfo());
            mav.setViewName("mc/customer/recommandPrdBenefit");
        }

        return mav;
    }


}
