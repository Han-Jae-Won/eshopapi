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

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Date;

import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.cstord.api.service.CustomerService;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.auth.JwtConfig;
import com.kth.nkshop.emc.common.auth.TokenService;
import com.kth.nkshop.emc.common.exception.CustomAuthenticationException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.JwtUtil;
import com.kth.nkshop.emc.cstord.web.service.AuthService;
import com.kth.nkshop.emtc.domain.cst.auth.AuthRVO;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import static com.kth.nkshop.emc.common.util.StringUtil.isEmpty;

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
 * 2018.12.17    yhmoon76        최초작성
 *      </pre>
 * @since 2018.12.17
 */
@Service("CstAuthServiceImpl")
public class AuthServiceImpl implements AuthService {
    private static final Logger LOG = LoggerFactory.getLogger(AuthServiceImpl.class);
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    JwtConfig jwtConfig = null;
    
    @Autowired
    TokenService tokenService;

    @Autowired
    CustomerService customerService;
    
    /* aes256 암호화 유틸리티 */
    @Autowired
    private Aes256Cipher aes256Cipher;
    
    @Override
    public AuthRVO authenticate(String nkat, String nkrt, String autoLogin) throws RestException, CustomAuthenticationException {
        AuthRVO authRVO = new AuthRVO();
        
        boolean result = true;
        String tokensStatus = ""; /* 1: 유효,  2: 만료, 3: null or 변조 ex) {AT}{RT} 형식 11, 22 */
        
        boolean isAutoLogin = "Y".equalsIgnoreCase(autoLogin) ? true : false;  /*Y or N*/
                
        /*get token stauts*/
        tokensStatus = Integer.toString(jwtUtil.getTokenStatus(nkat));
        tokensStatus = tokensStatus + Integer.toString(jwtUtil.getTokenStatus(nkrt));
        
        /* params - token  
        if(nkrt == null || nkrt == "") {
            LOG.info("### params : refreshToken is null , isAutoLogin : {}, tokensStatus : {}" , isAutoLogin, tokensStatus );
        }else {
            try {
                LOG.info(" ### params - cst_id : {}_t ,   isAutoLogin : {},  tokensStatus : {},  expire time : {}, nkrt : {}", jwtUtil.getUserId(nkrt), isAutoLogin, tokensStatus,  jwtUtil.getExpiration(nkrt), nkrt);
            } catch (Exception ex) {
                LOG.error("### params : cst_id : {}_t , token  is not valid cause=[{}] , token({}) ",  jwtUtil.getUserId(nkrt), ex.getMessage() , nkrt);
            }
        }*/
        
        String cstId = ""; 
        /*
         * 토큰 상태 별 case 
         * @param tokensStatus 
         *  1: 유효,  2: 만료, 3: null or 변조 ex) {AT}{RT} 형식 11, 22
         * @ case 
         *     case1: RT 갱신, RT >  redis, tokenRefreshFlag=Y/N, AT RT > native  ex) 11
         *     case2: AT만 유효 ex) 13 , 12
         *     case3: RT 갱신, AT 재발급, RT > redis,  tokenRefreshFlag=Y/N, AT RT > native  ex) 31, 21
         *     case4: 로그인 유도, session remove ex) 22, 23, 32, 33
         */
        switch(tokensStatus) {
            case "11":
                cstId = jwtUtil.getUserId(nkat);
                nkrt = jwtUtil.touchRefreshToken(nkrt, isAutoLogin, "");
                tokenService.writeRefreshToken(cstId, nkrt, isAutoLogin);
                
                authRVO.setNkat(nkat);
                authRVO.setNkrt(nkrt);
                
                break;
                
            case "13": case "12":
                authRVO.setNkat(nkat);
                authRVO.setNkrt(nkrt);
                
                break;
                
            case "31": case "21":
                nkat = jwtUtil.makeAccessToken(nkrt, "");
                
                cstId = jwtUtil.getUserId(nkat);
                nkrt = jwtUtil.touchRefreshToken(nkrt, isAutoLogin, "");
                tokenService.writeRefreshToken(cstId, nkrt, isAutoLogin);
                
                authRVO.setNkat(nkat);
                authRVO.setNkrt(nkrt);
                
                break;
                
            case "22": case "23": case "32": case "33":
                result = false;
                break;
    
            default:
                result = false;
        }
        
        if(!result) {
            throw new CustomAuthenticationException("인증 실패했습니다");
        }
        
        try {
        	/* KSHOPSR-5181 엔스테이션 연동을 위한 고객ID 암호화 */
        	String encCstId = URLEncoder.encode(aes256Cipher.encrypt(cstId), "UTF-8");
        	authRVO.setEncCstId(encCstId);
        	
        	LOG.info("### cst_id: {} / Encrypt cst_id : {}", cstId, encCstId);
        	
		} catch (UnsupportedEncodingException e) {
			LOG.error("### error encrypt cst_id : {}", e.getMessage());
		}
        
        /* result - token 
        if(authRVO.getNkrt() == null || authRVO.getNkrt() == "") {
            LOG.info("### RESULT : refreshToken is null");
        }else {
            try {
                LOG.info(" ### RESULT - cst_id : {}_t ,   isAutoLogin : {},  tokensStatus : {},  expire time : {}, nkrt : {}", jwtUtil.getUserId(authRVO.getNkrt()),  isAutoLogin, tokensStatus,  jwtUtil.getExpiration(authRVO.getNkrt()), authRVO.getNkrt());
            } catch (Exception ex) {
                LOG.error("### RESULT : cst_id : {}_t , token  is not valid cause=[{}] , token({}) ",  jwtUtil.getUserId(authRVO.getNkrt()), ex.getMessage() , authRVO.getNkrt());
            }
        } */
        
        return authRVO;
    }
    
    @Override
    public String getToken(String cstId, String cstNm, String webMmrId, int exprireTime) throws RestException {
        Long now = System.currentTimeMillis();
        
        String token = Jwts.builder().setSubject(cstId).setIssuer("kshop.co.kr")
                .claim("authorities",   new String[]{"USER"})
                .claim("cst_nm",        cstNm)
                .claim("webMmr_id",     webMmrId)
                .claim("cngEchTelNo",   "")
                .claim("snsTpCd",       "")
                .claim("uri", "")
                .setExpiration(new Date(now + exprireTime))
                .signWith(SignatureAlgorithm.HS256, jwtConfig.getSecretKeyBytes()).compact();
        
        return token;
    }

    @Override
    public void getAutoToken(HttpServletRequest request, HttpServletResponse response) {
        boolean result = true;
        String nkat = CommonUtil.getCookie(request, "nkat");
        String nkrt = CommonUtil.getCookie(request, "nkrt");
        String autoLogin = CommonUtil.getCookie(request, "autoLogin");

        LOG.info("getAuthToken nkat ::: {}", nkat);
        LOG.info("getAuthToken nkrt ::: {}", nkrt);
        LOG.info("getAuthToken autoLogin ::: {}", autoLogin);

        String tokensStatus = ""; /* 1: 유효,  2: 만료, 3: null or 변조 ex) {AT}{RT} 형식 11, 22 */

        boolean isAutoLogin = "Y".equalsIgnoreCase(autoLogin) ? true : false;  /*Y or N*/

        /*get token stauts*/
        tokensStatus = Integer.toString(jwtUtil.getTokenStatus(nkat));
        tokensStatus = tokensStatus + jwtUtil.getTokenStatus(nkrt);
        String cstId = "";

        LOG.info("getAuthToken tokensStatus ::: {}", tokensStatus);

        switch(tokensStatus) {
            case "11": case "21": case "31":
                cstId = jwtUtil.getUserId(nkat);
                nkrt = jwtUtil.touchRefreshToken(nkrt, isAutoLogin, "");
                nkat = jwtUtil.makeAccessToken(nkrt, "");
                tokenService.writeRefreshToken(cstId, nkrt, isAutoLogin);
                // 세션의 CstId와 토큰의 CstId가 동일한 경우만 토큰 재발행
                LOG.info("getAuthToken SessionUtil.getCstId ::: {}", SessionUtil.getCstId());
                LOG.info("getAuthToken cstId ::: {}", cstId);
                if(isEmpty(SessionUtil.getCstId()) || !SessionUtil.getCstId().equals(cstId)) {
                    result  = false;
                }
                break;
            default:
                result = false;
        }

        if(!result) {
            throw new CustomAuthenticationException("인증 토큰이 만료되었거나 위변조 되었습니다.");
        }

        try{
            String deviceType = DeviceUtil.getDevice(request);
            int cookieMaxAge = jwtUtil.getCookieMaxAge(isAutoLogin, deviceType);

            LOG.info("getAuthToken cookieMaxAge ::: {}", cookieMaxAge);

            CommonUtil.setCookie(response, "nkat", nkat, cookieMaxAge);
            CommonUtil.setCookie(response, "nkrt", nkrt, cookieMaxAge);
        } catch (Exception e) {
            throw new CustomAuthenticationException("인증 토큰 재발행 중 오류가 발생했습니다.");
        }
    }

    @Override
    public String getBiometricAuthToken(HttpServletRequest request, HttpServletResponse response) {
        boolean result = true;
        String nkat = CommonUtil.getCookie(request, "nkat");
        String nkrt = CommonUtil.getCookie(request, "nkrt");
        String autoLogin = CommonUtil.getCookie(request, "autoLogin");

        LOG.info("getBiometricAuthToken nkat ::: {}", nkat);
        LOG.info("getBiometricAuthToken nkrt ::: {}", nkrt);
        LOG.info("getBiometricAuthToken autoLogin ::: {}", autoLogin);

        String tokensStatus = ""; /* 1: 유효,  2: 만료, 3: null or 변조 ex) {AT}{RT} 형식 11, 22 */

        boolean isAutoLogin = "Y".equalsIgnoreCase(autoLogin) ? true : false;  /*Y or N*/

        /*get token stauts*/
        tokensStatus = Integer.toString(jwtUtil.getTokenStatus(nkat));
        tokensStatus = tokensStatus + jwtUtil.getTokenStatus(nkrt);
        String cstId = "";
        String cstNm = "";
        String webMmrId = "";
        String integrationYn = "";

        switch(tokensStatus) {
            case "11":
                cstId = jwtUtil.getUserId(nkat);
                nkrt = jwtUtil.touchRefreshToken(nkrt, isAutoLogin, "");
                tokenService.writeRefreshToken(cstId, nkrt, isAutoLogin);

                break;

            case "13": case "12":
                break;

            case "31": case "21":
                nkat = jwtUtil.makeAccessToken(nkrt, "");

                cstId = jwtUtil.getUserId(nkat);
                nkrt = jwtUtil.touchRefreshToken(nkrt, isAutoLogin, "");
                tokenService.writeRefreshToken(cstId, nkrt, isAutoLogin);
                break;

            case "22": case "23": case "32": case "33":
                result = false;
                break;

            default:
                result = false;
        }

        if(!result) {
            throw new CustomAuthenticationException("인증 토큰이 만료되었거나 위변조 되었습니다.");
        }

        cstId = jwtUtil.getUserId(nkat);
        cstNm = jwtUtil.getCstNm(nkat);
        webMmrId = jwtUtil.getWebMmrId(nkat);
        integrationYn = jwtUtil.getIntegrationYn(nkat);

        try{
            String deviceType = DeviceUtil.getDevice(request);
            int cookieMaxAge = jwtUtil.getCookieMaxAge(isAutoLogin, deviceType);

            LOG.info("getBiometricAuthToken cookieMaxAge ::: {}", cookieMaxAge);

            CommonUtil.setCookie(response, "nkat", nkat, cookieMaxAge);
            CommonUtil.setCookie(response, "nkrt", nkrt, cookieMaxAge);
        } catch (Exception e) {
            throw new CustomAuthenticationException("인증 토큰 재발행 중 오류가 발생했습니다.");
        }

        return Jwts.builder().setSubject(cstId).setIssuer("kshop.co.kr")
                .claim("authorities",   new String[]{"USER"})
                .claim("cst_nm",        cstNm)
                .claim("webMmr_id",     webMmrId)
                .claim("deviceType", "APP") // deviceType 클레임 추가
                .claim("integrationYn", integrationYn)
                .claim("cngEchTelNo",   "")
                .claim("snsTpCd",       "")
                .claim("uri", "")
                .signWith(SignatureAlgorithm.HS256, jwtConfig.getSecretKeyBytes()).compact();
    }

    @Override
    public AuthRVO authenticateBiometric(String nkbt, HttpServletRequest request, HttpServletResponse response) throws CustomAuthenticationException {
        AuthRVO authRVO = new AuthRVO();
        CustomerRVO user = null;
        boolean result = true;
        String tokensStatus = ""; /* 1: 유효,  2: 만료, 3: null or 변조 ex) {AT}{RT} 형식 11, 22 */
        boolean isAutoLogin = true;

        /*get token stauts*/
        tokensStatus = Integer.toString(jwtUtil.getTokenStatus(nkbt));

        String cstId = "";
        String webMmrId = "";
        String nkrt = "";
        String nkat = "";
        /*
         * 토큰 상태 별 case
         * @param tokensStatus
         *  1: 유효,  2: 만료, 3: null or 변조
         */
        switch(tokensStatus) {
            case "1":
                cstId = jwtUtil.getUserId(nkbt);
                webMmrId = jwtUtil.getWebMmrId(nkbt);

                if(!isEmpty(webMmrId)) {
                    try {
                        user = customerService.searchCustomer(webMmrId);
                    } catch(Exception e) {
                        throw new CustomAuthenticationException("인증 시도 중 오류가 발생했습니다.");
                    }
                    if(user != null && user.getCustId().equals(cstId) && user.getWtwYn().equals("N")) {
                        nkrt = jwtUtil.touchRefreshToken(nkbt, isAutoLogin, "");
                        tokenService.writeRefreshToken(cstId, nkbt, isAutoLogin);

                        nkat = jwtUtil.makeAccessToken(nkrt, "");

                        authRVO.setNkbt(nkbt);
                        authRVO.setNkrt(nkrt);
                        authRVO.setNkat(nkat);

                        try{
                            CommonUtil.setCookie(response, "nkat", nkat, -1);
                            CommonUtil.setCookie(response, "nkrt", nkrt, -1);
                        } catch (Exception e) {
                            throw new CustomAuthenticationException("인증 토큰 재발행 중 오류가 발생했습니다.");
                        }

                    } else {
                        result = false;
                    }
                }


                break;
            default:
                result = false;
        }

        if(!result) {
            throw new CustomAuthenticationException("인증 실패했습니다");
        }

        return authRVO;
    }
}
