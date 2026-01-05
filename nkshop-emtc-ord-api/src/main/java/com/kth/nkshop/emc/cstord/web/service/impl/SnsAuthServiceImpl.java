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
package com.kth.nkshop.emc.cstord.web.service.impl;

import static com.kth.nkshop.emc.cstord.web.util.ServletUtil.getOriginHeader;

import static com.kth.nkshop.emc.common.util.CodeConstants.*;
import static com.kth.nkshop.emc.common.util.StringUtil.isEmpty;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionPasswordCmpnRVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.JwtUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.util.UserInfoService;
import com.kth.nkshop.emc.cstord.web.service.BasketService;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.OrderSheetService;
import com.kth.nkshop.emc.cstord.web.service.SnsAuthService;
import com.kth.nkshop.emtc.domain.appCard.AppCardAddrRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardAddrSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardBaseSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardCustomerRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdInfoYnSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginAppSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLogoutSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanBzetRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanBzetSVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketSVO;
import com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderChangeCstIdSVO;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.02.08    yhmoon76        최초작성
 *      </pre>
 * @since 2019.02.08
 */
@Service("CstSnsAuthServiceImpl")
public class SnsAuthServiceImpl implements SnsAuthService {

    private static final Logger LOG = LoggerFactory.getLogger(SnsAuthServiceImpl.class);

    @Autowired
    private RestUtil restUtil;

    @Autowired
    private JwtUtil jwtUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    @Value("${web.domain}")
    private String webDomain;

    @Value("${web.mobile.domain}")
    private String mobileDomain;

    /* Api 호출 URL */
    @Value("${api.bo.url}")
    private String boApiUrl;

    @Value("${cust.static.url}")
    private String custStaticurl;

    @Value("${cust.static.https.url}")
    private String custStaticurls;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private CustomerService customerService;

    @Autowired
    private BasketService basketService;

    @Autowired
    private OrderSheetService orderSheetService;

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.SnsAuthService#socailLogin(com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO)
     */
    @Override
    public RestResponse<SocialLoginRVO> socailLogin(SocialLoginSVO svo) throws RestException {
        RestResponse<SocialLoginRVO> restResponse = new RestResponse<>();

        LOG.info(">>>>> SnsAuthServiceImpl socailLogin svo : {}" , svo);
        LOG.info(">>>>> SnsAuthServiceImpl socailLogin svo.getRedirectUrl() : {}" , svo.getRedirectUrl());
        LOG.info(">>>>> SnsAuthServiceImpl socailLogin svo.getSnsTpCd() : {}" , svo.getSnsTpCd());

        if (StringUtils.isEmpty(svo.getRedirectUrl())) {
            svo.setRedirectUrl(getStaticUrl(svo.getSnsTpCd()));
        }

        CommonUtil.setSystemId(svo);
        
        try {
            restResponse = (RestResponse<SocialLoginRVO>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/socailLogin", svo, RestResponse.class, restUtil.getHeader()).getBody();
            LOG.info(">>>>> SnsAuthServiceImpl socailLogin restResponse : {}" , restResponse);
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return restResponse;
    }


    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.SnsAuthService#socailLogin(com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO)
     */
    @Override
    public SocialLoginRVO mergeSocialLoginInfo(SocialLoginSVO svo) throws RestException {
        RestResponse<SocialLoginRVO>    restResponse    = new RestResponse<>();
        SocialLoginRVO                  rvo             = new SocialLoginRVO();

        LOG.info(">>>>> SnsAuthServiceImpl mergeSocialLoginInfo svo : {}" , svo);
        LOG.info(">>>>> SnsAuthServiceImpl mergeSocialLoginInfo svo.getRedirectUrl() : {}" , svo.getRedirectUrl());
        LOG.info(">>>>> SnsAuthServiceImpl mergeSocialLoginInfo svo.getSnsTpCd() : {}" , svo.getSnsTpCd());

        if (StringUtils.isEmpty(svo.getRedirectUrl())) {
            svo.setRedirectUrl(getStaticUrl(svo.getSnsTpCd()));
        }

        CommonUtil.setSystemId(svo);

        try {
            restResponse = (RestResponse<SocialLoginRVO>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/mergeSocialLoginInfo", svo, RestResponse.class, getOriginHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), SocialLoginRVO.class);
            }

        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return rvo;
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.SnsAuthService#socailLogin(com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO)
     */
    @Override
    public CustomerSnsLinkRVO getSocialLoginInfo(SocialLoginSVO svo) throws RestException {
        RestResponse<CustomerSnsLinkRVO>    restResponse    = new RestResponse<>();
        CustomerSnsLinkRVO                  rvo             = new CustomerSnsLinkRVO();

        LOG.info(">>>>> SnsAuthServiceImpl getSocialLoginInfo svo : {}" , svo);
        LOG.info(">>>>> SnsAuthServiceImpl getSocialLoginInfo svo.getRedirectUrl() : {}" , svo.getRedirectUrl());
        LOG.info(">>>>> SnsAuthServiceImpl getSocialLoginInfo svo.getSnsTpCd() : {}" , svo.getSnsTpCd());

        if (StringUtils.isEmpty(svo.getRedirectUrl())) {
            svo.setRedirectUrl(getStaticUrl(svo.getSnsTpCd()));
        }

        try {
            restResponse = (RestResponse<CustomerSnsLinkRVO>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/getSocialLoginInfo", svo, RestResponse.class, getOriginHeader(), 50*1000).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), CustomerSnsLinkRVO.class);
            }

        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return rvo;
    }
    
    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.SnsAuthService#socailLogin(com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO)
     */
    @Override
    public CustomerSnsLinkRVO getSocialLoginInfoApp(SocialLoginAppSVO svo) throws RestException {
    	RestResponse<CustomerSnsLinkRVO>    restResponse    = new RestResponse<>();
    	CustomerSnsLinkRVO                  rvo             = new CustomerSnsLinkRVO();

        LOG.info(">>>>> SnsAuthServiceImpl getSocialLoginInfoApp svo : {}" , svo);
        LOG.info(">>>>> SnsAuthServiceImpl getSocialLoginInfoApp svo.getRedirectUrl() : {}" , svo.getRedirectUrl());
        LOG.info(">>>>> SnsAuthServiceImpl getSocialLoginInfoApp svo.getSnsTpCd() : {}" , svo.getSnsTpCd());

    	if (StringUtils.isEmpty(svo.getRedirectUrl())) {
    		svo.setRedirectUrl(getStaticUrl(svo.getSnsTpCd()));
    	}
    	
    	try {
    		restResponse = (RestResponse<CustomerSnsLinkRVO>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/getSocialLoginInfoByApp", svo, RestResponse.class, getOriginHeader(), 50*1000).getBody();
    		if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
    			rvo = objectMapper.convertValue(restResponse.getData(), CustomerSnsLinkRVO.class);
    		}
    		
    	} catch (ResourceAccessException e) {
    		if (e.getCause() instanceof RestException) {
    			throw (RestException) e.getCause();
    		} else {
    			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
    		}
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
    	}
    	
    	return rvo;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.SnsAuthService#socialLogout(com.kth.nkshop.emtc.domain.cst.auth.SocialLogoutSVO)
     */
    @Override
    public RestResponse<?> socialLogout(SocialLogoutSVO svo) throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();

        CommonUtil.setSystemId(svo);

        try {
            restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/socailLogout", svo, RestResponse.class, restUtil.getHeader()).getBody();

            
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	/* KSHOPSR-9546 핏콜 서비스 도입  */
                if(svo.getSnsTpCd().equals("05") && (StringUtil.isNotEmpty(SessionUtil.getAppCrdLinkYn()) && SessionUtil.getAppCrdLinkYn().equalsIgnoreCase("Y"))) {
                	SessionUtil.removeAppCrdLinkYn();
                }
                
                userDetailsService.setSnsLoginInfo(svo.getCstId(), svo.getSnsTpCd());
            }

        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return restResponse;
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.SnsAuthService#socialLogout(com.kth.nkshop.emtc.domain.cst.auth.SocialLogoutSVO)
     */
    @Override
    public List<CustomerSnsLinkRVO> getSocialInfoById(CustomerSnsLinkSVO svo) throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();
        List<CustomerSnsLinkRVO> rvos = new ArrayList<>();

        try {
            restResponse = (RestResponse<List<CustomerSnsLinkRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/getSocialInfoById", svo, RestResponse.class, restUtil.getHeader()).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvos = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CustomerSnsLinkRVO>>(){});
            }

        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return rvos;
    }
    
    /**
     * SNS ID로 SNS 연동 정보 가져오기
     * @param SocialLoginAppSVO
     * @return CustomerSnsLinkRVO
     * @throws RestException
     * @see com.kth.nkshop.emc.cstord.web.service.SnsAuthService#getSocialInfoBySnsUsrId(com.kth.nkshop.emtc.domain.cst.auth.SocialLoginAppSVO)
     */
    @SuppressWarnings("unchecked")
	@Override
    public CustomerSnsLinkRVO getCustomerSnsLink(SocialLoginAppSVO svo) throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();
        CustomerSnsLinkRVO rvo = new CustomerSnsLinkRVO();

        try {
            restResponse = (RestResponse<CustomerSnsLinkRVO>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/getCustomerSnsLink", svo, RestResponse.class, restUtil.getHeader()).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<CustomerSnsLinkRVO>(){});
            }

        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return rvo;
    }

    @Override
    public Boolean isLocal() {
        boolean bResult     = false;

        if (ordApiUrl.contains("localhost")) {
            bResult = true;
        }

        return bResult;
    }


    @Override
    public String getStaticUrl(String snsTpCd) {
        LOG.info(">>>>> SnsAuthServiceImpl getStaticUrl snsTpCd : {}" , snsTpCd);
        HttpServletRequest  req         = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String              domain          = req.getServerName();
        String              strUrl          = "";
        String              strReturnUrl    = "";
        String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));
        String device = DeviceUtil.getDevice(req);

        if (activeProfile.contentEquals("local")) {
            strUrl = "http://" +req.getServerName() + ":3000/custord/customer"; //포트 필요없어질 시 제거
        } else {
            if(device.equals("EC")) {
                strUrl = webDomain + "/custord/customer";
            } else {
                strUrl = mobileDomain + "/custord/customer";
            }
        }

        LOG.info(">>>>> SnsAuthServiceImpl getStaticUrl strUrl : {}" , strUrl);

        switch (snsTpCd) {
            case "01":
                strReturnUrl = strUrl + "/naverLoginCallback";
                break;
            case "02":
                strReturnUrl = strUrl + "/facebookLoginCallback";
                break;
            case "03":
                strReturnUrl = strUrl + "/kakaoLoginCallback";
                break;
            default:
                break;
        }

        LOG.info(">>>>> SnsAuthServiceImpl getStaticUrl strReturnUrl : {}" , strReturnUrl);

        return strReturnUrl;
    }


     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @throws UnsupportedEncodingException
     * @throws RestException
     * @see com.kth.nkshop.emc.cstord.web.service.SnsAuthService#createLoginInfo(javax.servlet.http.HttpServletResponse)
     */
    @Override
    public void createLoginInfo(HttpServletResponse res, CustomerSnsLinkRVO rvo) throws UnsupportedEncodingException, RestException {
        HttpServletRequest  req         = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        Long        now         = System.currentTimeMillis();
        String[]    arrAuth     = {"USER"};
        CustomerRVO customerRVO = new CustomerRVO();
        
        // 제휴 코드 존재하면, 제휴 등급 가입하기
        if( !StringUtils.isEmpty(rvo.getBzetCode())) {
            
            SpecialplanBzetSVO svo = new SpecialplanBzetSVO();
            svo.setBzetCode(rvo.getBzetCode());
            svo.setCstId(rvo.getCstId());
            CommonUtil.setSystemId(rvo);
            
            //  IOS 인 경우 세션 공유 문제 있어 기획전 상세에서 제휴 등록
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes == null ? null : servletRequestAttributes.getRequest();
            
            boolean iosFlag = false;
            String user_agent = request == null ? "" : request.getHeader("User-Agent");
            if (!StringUtils.isEmpty(user_agent) && !user_agent.matches(".*Android.*")) {
                iosFlag = true;
            }
            
            // IOS 외 실행
            if(!iosFlag) {                
                SpecialplanBzetRVO bzetInfo = customerService.provideBzetGrade(svo);
                LOG.info(">>>>> 제휴 등급 api 연동 결과 cstId ({})  iosFlag ({}) BzetApiCode ({}) BzetApiMsg ({})" , svo.getCstId(), iosFlag, bzetInfo.getResultCode(), bzetInfo.getResultMessage());
                
                SessionUtil.setBzetApiCode(bzetInfo.getResultCode());
                SessionUtil.setBzetApiMsg(bzetInfo.getResultMessage());
            
            }
        }

        customerRVO = customerService.searchCustomerByCstId(rvo.getCstId());
        
        // webMmrId가 없으면 cstId로 채움
        String webMmrId = "";
        if (StringUtils.isEmpty(customerRVO.getWebMmrId())) {
        	webMmrId = rvo.getCstId();
        } else {
        	webMmrId = customerRVO.getWebMmrId();
        }
        
        
        String cstNm = (StringUtils.isEmpty(customerRVO.getCustNm())) ? customerRVO.getCustEngNm() : customerRVO.getCustNm();

        // 생체인증 로그인에서 호출하지 않은 경우만 (대부분 케이스)
        if(!rvo.isBioLoginYn()) {
            String deviceType    = DeviceUtil.getDevice(req);
            // SNS는 자동로그인 처리
            int cookieMaxAge = jwtUtil.getCookieMaxAge(true, deviceType);
            String refreshToken = "";

            if( "Y".equals(StringUtil.null2void(rvo.getLoginNoYn())) ) {
                refreshToken = jwtUtil.makeRefreshToken(rvo.getCstId(), arrAuth, cstNm, webMmrId, customerRVO.getCngMblEchTelNo(), rvo.getSnsTpCd(), true, "", "LN", "", customerRVO.getUmmrYn());
                // TV 회원 인증 로그인 여부
            } else if( "Y".equals(StringUtil.null2void(rvo.getTvCertYn())) ) {
                refreshToken = jwtUtil.makeRefreshToken(rvo.getCstId(), arrAuth, cstNm, webMmrId, customerRVO.getCngMblEchTelNo(), rvo.getSnsTpCd(), true, "", "TV", "", customerRVO.getUmmrYn());
            } else {
                refreshToken = jwtUtil.makeRefreshToken(rvo.getCstId(), arrAuth, cstNm, webMmrId, customerRVO.getCngMblEchTelNo(), rvo.getSnsTpCd(), true, "", "", "", customerRVO.getUmmrYn());
            }

            String accessToken = jwtUtil.makeAccessToken(refreshToken, "");

            CommonUtil.setCookie(res, "nkat", accessToken, cookieMaxAge);
            CommonUtil.setCookie(res, "nkrt", refreshToken, cookieMaxAge);
            CommonUtil.setCookie(res, "autoLogin", "Y", cookieMaxAge);
            CommonUtil.setCookie(res, "tokenRefreshFlag", "Y", -1);
        }
        
        SessionUtil.setCstNm(customerRVO.getCustNm());
        SessionUtil.setCstGdTpCd(customerRVO.getCustLevelTpCd());
        SessionUtil.setCstId(rvo.getCstId());
        SessionUtil.setCstWebId(webMmrId);
        SessionUtil.setUmmrYn(customerRVO.getUmmrYn());
        SessionUtil.setCstCertYn(customerRVO.getCustCertYn());
        SessionUtil.setCstClsfCd(customerRVO.getCstClsfCd());
        SessionUtil.setBirthdate(customerRVO.getBirDate());
        SessionUtil.setCstPhone(customerRVO.getPhoneNo());
        SessionUtil.setCrtftelno(customerRVO.getCrtfTelNo());
        SessionUtil.setBirthdate(customerRVO.getBirDate());
        SessionUtil.setKtmYn(customerRVO.getKtmYn());
        SessionUtil.setSmsRcvYn(customerRVO.getSmsReceiveYn());
        SessionUtil.setExempTpCd(customerRVO.getExempTpCd());
        SessionUtil.setEmYn(customerRVO.getEmYn());
        SessionUtil.setCstPstnTpCd(customerRVO.getCustPositionTpCd());
        SessionUtil.setCstEmail(customerRVO.getCustEmail());
        SessionUtil.setAdltCrtfYn(customerRVO.getAdltCrtfYn());
        SessionUtil.setAdltCrtfDtm(customerRVO.getAdltCrtfDtm());
        SessionUtil.setCustDormantTpCd(customerRVO.getCustDormantTpCd());
        SessionUtil.setKtmYn(customerRVO.getKtmYn());
        SessionUtil.setLofotpcd(customerRVO.getLofoTpCd());
        
        LOG.info(">>>>> cst_id ({}) , CstGdTpCd ({})", SessionUtil.getCstId() , SessionUtil.getCstGdTpCd());
        
        LOG.info(">>>>> createLoginInfo webMmrId({}), cstId ({}), asIsSnsJoinYn ({}), fitCollYn ({})", customerRVO.getWebMmrId(), rvo.getCstId(), customerRVO.getAsIsSnsJoinYn(), rvo.getFitCollYn());
        /* WebId가 없는 경우는 sns 회원 가입 or 핏콜 서비스 이용 시 앱카드로 로그인 */
        if (StringUtils.isEmpty(customerRVO.getWebMmrId()) || rvo.getCstId().equals(customerRVO.getWebMmrId())
        		|| (!StringUtils.isEmpty(customerRVO.getAsIsSnsJoinYn()) && "Y".equals(customerRVO.getAsIsSnsJoinYn()))
        		|| (!StringUtils.isEmpty(rvo.getFitCollYn()) && rvo.getFitCollYn().equalsIgnoreCase("Y"))) {
            SessionUtil.setSnsJoinYn("Y");
            // SNS 로그인 여부는 세션에 없을 경우만 처리
            if(isEmpty(SessionUtil.getSnsLoginYn())) {
                SessionUtil.setSnsLoginYn("Y");
            }
            setLoginType(rvo.getSnsTpCd());
        }
        LOG.info(">>>>> createLoginInfo Session snsLoginYn ({}), Session snsTpCd ({})", SessionUtil.getSnsLoginYn(), SessionUtil.getSnsTpcd());
        
        if(!isEmpty(customerRVO.getCstClsfCd())) {
        	if(EXPO_MMR_CLSF_CD_003.equals(customerRVO.getCstClsfCd()) && YN_Y.equals(customerRVO.getEmYn())) {	
        		SessionUtil.setCstClsfCd("099");	// 노출회원유형 : 임직원 + 15요금제회원
        	}else {
        		SessionUtil.setCstClsfCd(customerRVO.getCstClsfCd());
        	}
        } else {
        	SessionUtil.setCstClsfCd("001");
        }
        SessionUtil.setLoginNoYn(customerRVO.getLoginNoYn());
        
        // TV 회원 인증 로그인 여부
        if( "Y".equals(StringUtil.null2void(rvo.getTvCertYn())) ) {
        	SessionUtil.setTvCertYn("Y");
        }
        
        if (SessionUtil.getCheckAdltCrtf()) {
        	SessionUtil.setAdltCrtfFlag("Y");
        } else {
        	SessionUtil.setAdltCrtfFlag("N");
        }
        
        /* 마케팅 수신동의 여부 */
        SessionUtil.setMktAgreeYn(customerRVO.getMktAgreeYn());
        
        /* KSHOPSR-1654 GA 적용 */
        SessionUtil.setJnDate(DateUtil.format(customerRVO.getInstDtm(),"yyyyMMdd"));
        // 고객등록매체
        SessionUtil.setInstMda(customerRVO.getInstprId());
        // 고객최근접속일
        SessionUtil.setRcntCnncDtm(customerRVO.getRcntCnncDtm());
        // 고객로그인여부
        SessionUtil.setLgnYn("Y");
        // 고객연령대
        SessionUtil.setAgrde(customerRVO.getBirDate());
        // 고객성별
        SessionUtil.setGnrTpCd(customerRVO.getGnrTpCd());
        // 고객등급명
        SessionUtil.setCstGdTpCdNm(customerRVO.getCustLevelTpNm());
        
        // 제휴 등급 관련 - sns 로그인쪽 넣음
        SessionUtil.setAllBzetNm(customerRVO.getAllBzetNm());
        SessionUtil.setBzetLvYn(customerRVO.getBzetLvYn());
        SessionUtil.setBzetLvClDtmYn(customerRVO.getBzetLvClDtmYn());
        SessionUtil.setCstGdApDate(customerRVO.getCstGdApDate() != null ? DateUtil.format(customerRVO.getCstGdApDate(),"yyyyMMddHHmmss") : "");  // 고객등급적용일자

        // 고객ID(암호화)
        SessionUtil.setEncCstId(passwordEncoder.encode(customerRVO.getCustId()));
        
        // 맞춤형추천상품혜택 수신여부
        SessionUtil.setRmdPrdRcvYn(customerRVO.getRmdPrdRcvYn());
        
        /* KSHOPSR-10190 이메일 수신동의여부 추가 */
        SessionUtil.setEmailRcvYn(customerRVO.getGdncEmailRcvYn());
        SessionUtil.setPushEmailYn(customerRVO.getPushEmailYn()); // 이메일 인증여부
        SessionUtil.setTelRcvYn(customerRVO.getTelRcvYn()); // 광고전화수신여부
        
        try {
			// 로그인 이력 추가
			userInfoService.insertCustomerLoginHistory(rvo.getCstId());
		} catch (RestException e) {
			LOG.error("Login History {}",e.getMessage());
		}
    }

    // SNS Login Type 을 저장한다.
    @Override
    public void setLoginType(String snsLoginType) {

        if (!StringUtils.isEmpty(snsLoginType)) {
            SessionUtil.setSnsLoginType(snsLoginType);
            SessionUtil.setSnsTpcd(snsLoginType);
        }
    }


     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.SnsAuthService#modifySwitchMembers()
     */
    @Override
    public void modifySwitchMembers() throws RestException {
        BasketSVO svo = new BasketSVO();
        svo.setCstIfyVal(SessionUtil.getCstIfyVal());
        svo.setCstId(SessionUtil.getCstId());


        Boolean state = basketService.modifySwitchMembers(svo);

        if(StringUtils.isNotEmpty(SessionUtil.getCstId()) && StringUtils.isNotEmpty(SessionUtil.getCstIfyVal())){
            //임시주문서 사용자 변경
            TempOrderChangeCstIdSVO tempOrderChangeCstIdSVO = new TempOrderChangeCstIdSVO();
            tempOrderChangeCstIdSVO.setCstId(SessionUtil.getCstId());
            tempOrderChangeCstIdSVO.setCstIfyVal(SessionUtil.getCstIfyVal());
            tempOrderChangeCstIdSVO.setMdfprId(svo.getMdfprId());
            orderSheetService.modifyTempOrderChangeCstId(tempOrderChangeCstIdSVO);
        }
        SessionUtil.removeCstIfyVal();
    }

    @Override
    public void setSnsRedirectUrl(String redirectUrl) {
        if (!isEmpty(redirectUrl)) {
            SessionUtil.setSnsRedirectUrl(redirectUrl);
        }
    }


	@Override
	public RestResponse<?> setSnsSecPwdInfoYn(@Valid SnsSecPwdInfoYnSVO svo) throws RestException{
		RestResponse<?> restResponse = new RestResponse<>();

        CommonUtil.setSystemId(svo);

        try {
            restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/setSnsSecPwdInfoYn", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return restResponse;
	}


	@Override
	public RestResponse<?> setSnsSecPwd(HttpServletResponse res, @Valid SnsSecPwdSVO svo) throws RestException{
		RestResponse<PromotionPasswordCmpnRVO> restResponse = new RestResponse<>();

        CommonUtil.setSystemId(svo);

        try {
            RestResponse<Boolean> ordApiRestResponse = (RestResponse<Boolean>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/setSnsSecPwd", svo, RestResponse.class, restUtil.getHeader()).getBody();
            restResponse.setResultCode(ordApiRestResponse.getResultCode());
            restResponse.setResultMessage(ordApiRestResponse.getResultMessage());

            if (HttpStatus.OK.toString().equals(ordApiRestResponse.getResultCode())) {
                userDetailsService.setSnsLoginInfo(svo.getCstId(), "");
            }

            if (HttpStatus.OK.toString().equals(ordApiRestResponse.getResultCode())) {
                // KSHOPSR-8739 비밀번호 변경 프로모션
                PromotionPasswordCmpnRVO promotionPasswordCmpnRVO = new PromotionPasswordCmpnRVO();
                promotionPasswordCmpnRVO.setProvideCpn(ordApiRestResponse.getData());
                
                // 2차 비밀번호 재설정 했는데 로그인 상태가 아니면 로그인 진행
                if (StringUtils.isEmpty(SessionUtil.getCstId()) && !StringUtils.isEmpty(svo.getSnsTpCd())) {
                    CustomerSnsLinkRVO  rvo = new CustomerSnsLinkRVO();

                    rvo.setCstId(svo.getCstId());
                    rvo.setSnsTpCd(svo.getSnsTpCd());
                	createLoginInfo(res, rvo);
        
                    // 회원 장바구니 동기화
                    modifySwitchMembers();

                    promotionPasswordCmpnRVO.setLogin(true);
                }

                restResponse.setData(promotionPasswordCmpnRVO);
            }
            
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return restResponse;
	}


	@Override
	public RestResponse<Integer> verifySnsSecPwd(HttpServletResponse res,@Valid SnsSecPwdSVO svo) throws RestException{
		RestResponse<Integer> restResponse = new RestResponse<>();

        CommonUtil.setSystemId(svo);

        try {
            restResponse = (RestResponse<Integer>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/verifySnsSecPwd", svo, RestResponse.class, restUtil.getHeader()).getBody();
            
            // 로그인 & 성공인 경우 세션 추가 
            if ("Y".equals(svo.getLoginYn()) && HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                CustomerSnsLinkRVO  rvo = new CustomerSnsLinkRVO();

                rvo.setCstId(svo.getCstId());
                rvo.setSnsTpCd(svo.getSnsTpCd());
            	createLoginInfo(res, rvo);
    
                // 회원 장바구니 동기화
                modifySwitchMembers();

                //SessionUtil.setSnsLoginAuthYn("Y");
            }
             
            // sns2차 비밀번호 인증 이후 chkpassword를 지나침
            if (!StringUtils.isEmpty(svo.getLoginPageYn()) && "N".equals(svo.getLoginPageYn())) {
                //if ("1".equals(svo.getSecPwdUseFlag()) && HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                	// sns2차 비밀번호 인증 이후 chkpassword를 지나침
                	SessionUtil.setSnsLoginAuthYn("Y");
                	SessionUtil.setModifyCustYn("Y"); 
                }
            }
             
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return restResponse;
	}


	@Override
	public SnsSecPwdRVO getSnsSecPwdInfo(@Valid String cstId)  throws RestException{
		RestResponse<SnsSecPwdRVO> restResponse = new RestResponse<>();
		SnsSecPwdRVO		rvo 		= new SnsSecPwdRVO();
		
		if (!StringUtils.isEmpty(cstId)) {
			
			try {
				restResponse = (RestResponse<SnsSecPwdRVO>) restUtil.sendGETRestFul(ordApiUrl + "/snsAuth/getSnsSecPwdInfo/" + cstId, RestResponse.class, restUtil.getHeader()).getBody();
				if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
					
					rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<SnsSecPwdRVO>() {});
				}
			} catch (ResourceAccessException e) {
				if (e.getCause() instanceof RestException) {
					throw (RestException) e.getCause();
				} else {
					throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
				}
			} catch (Exception e) {
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
			}
		} else {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "CST ID 가 존재하지 않습니다.");
		}

        return rvo;
	}
	
	@Override
    public AppCardCustomerRVO reqTransNo(AppCardBaseSVO svo)  throws RestException{
	   
	    AppCardCustomerRVO rvo = null;
	    
	    try {
	        
	        RestResponse<AppCardCustomerRVO> restResponse = ((ResponseEntity<RestResponse<AppCardCustomerRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/reqTransNo", svo, RestResponse.class, restUtil.getHeader())).getBody();
	        
	        if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
	            rvo = objectMapper.convertValue(restResponse.getData(), AppCardCustomerRVO.class);
	            LOG.info("reqTransNo response  : {}", rvo);
	        }
	        
	    } catch (Exception e) {
            LOG.error("인증 거래번호 발급 요청 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(),"인증 거래번호 발급 요청에 실패 하였습니다.");
        }

        return rvo;
    }
	
	@Override
    public AppCardCustomerRVO reqAuthData(AppCardBaseSVO svo)  throws RestException{
       
        AppCardCustomerRVO rvo = null;
        
        try {
            
            RestResponse<AppCardCustomerRVO> restResponse = ((ResponseEntity<RestResponse<AppCardCustomerRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/reqAuthData", svo, RestResponse.class, restUtil.getHeader())).getBody();
            
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), AppCardCustomerRVO.class);
                LOG.info("reqAuthData response  : {}", rvo);
            }
            
        } catch (Exception e) {
            LOG.error("인증 결과 조회 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(),"인증 결과 조회에 실패 하였습니다.");
        }

        return rvo;
    }
	
	@Override
    public AppCardCustomerRVO authPass(AppCardBaseSVO svo)  throws RestException{
       
        AppCardCustomerRVO rvo = null;
        
        try {
            
            if(StringUtils.isNotEmpty(SessionUtil.getCstId()) ){
                svo.setStoreUserNo(SessionUtil.getCstId());
            }
            
            RestResponse<AppCardCustomerRVO> restResponse = ((ResponseEntity<RestResponse<AppCardCustomerRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/authPass", svo, RestResponse.class, restUtil.getHeader())).getBody();
            
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), AppCardCustomerRVO.class);
                LOG.info("authPass response  : {}", rvo);
            }
            
        } catch (Exception e) {
            LOG.error("로그인, 회원가입 , 토큰 인증 결과 통보:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(),"로그인, 회원가입 , 토큰 인증 결과 통보에 실패 하였습니다.");
        }

        return rvo;
    }
	
	@Override
    public AppCardCustomerRVO reqAuthTokenData(AppCardBaseSVO svo)  throws RestException{
       
        AppCardCustomerRVO rvo = null;
        
        try {
            
            RestResponse<AppCardCustomerRVO> restResponse = ((ResponseEntity<RestResponse<AppCardCustomerRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/reqAuthTokenData", svo, RestResponse.class, restUtil.getHeader())).getBody();
            
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), AppCardCustomerRVO.class);
                LOG.info("reqAuthTokenData response  : {}", rvo);
            }
            
        } catch (Exception e) {
            LOG.error("토큰 인증 요청 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(),"토큰 인증 요청에 실패 하였습니다.");
        }

        return rvo;
    }
    @Override
    public Boolean reqAuthTokenCheck(AppCardBaseSVO svo)  throws RestException{

        Boolean rvo = false;

        try {

            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/reqAuthTokenCheck", svo, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), Boolean.class);
                LOG.info("reqAuthTokenCheck response  : {}", rvo);
            }

        } catch (Exception e) {
            LOG.error("토큰 체크 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(),"토큰 체크 요청이 실패 하였습니다.");
        }

        return rvo;
    }

	@SuppressWarnings("unchecked")
	@Override
	public AppCardAddrRVO appCrdAddrFind(AppCardAddrSVO svo) throws RestException {
		AppCardAddrRVO rvo = new AppCardAddrRVO();
		
		try {
            RestResponse<AppCardAddrRVO> restResponse = ((ResponseEntity<RestResponse<AppCardAddrRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/appCrdAddrFind/", svo, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	rvo = objectMapper.convertValue(restResponse.getData(), AppCardAddrRVO.class);
            }
        } catch (Exception e) {
            LOG.error("주소 조회 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(),"주소 조회에 실패 하였습니다.");
        }
		
		return rvo;
	}
	
	@Override
    public AppCardCustomerRVO getAppCrdInfo(CustomerSnsLinkSVO svo) throws RestException {
        RestResponse<AppCardCustomerRVO> restResponse = new RestResponse<>();
        AppCardCustomerRVO rvo = new AppCardCustomerRVO();

        try {
            restResponse = (RestResponse<AppCardCustomerRVO>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/getAppCrdInfo", svo, RestResponse.class, restUtil.getHeader()).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<AppCardCustomerRVO>() {});
            }

        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return rvo;
    }


	@SuppressWarnings("unchecked")
	@Override
	public List<CustomerSnsLinkRVO> findCustomerByAppCrd(SocialLoginAppSVO socialLoginAppSVO) throws RestException {
		List<CustomerSnsLinkRVO> rvos = new ArrayList<>();

        try {
            RestResponse<List<CustomerSnsLinkRVO>> restResponse = ((ResponseEntity<RestResponse<List<CustomerSnsLinkRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/findCustomerByAppCrd/", socialLoginAppSVO, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvos = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CustomerSnsLinkRVO>>(){});
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return rvos;
	}
}
