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
package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.CustomAuthenticationException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.cst.auth.AuthRVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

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
public interface AuthService {

    AuthRVO authenticate(String nkat, String nkrt, String autoLogin) throws RestException, CustomAuthenticationException;    
    String getToken(String cstId, String cstNm, String webMmrId, int exprireTime) throws RestException;
    void getAutoToken(HttpServletRequest request, HttpServletResponse response);
    String getBiometricAuthToken(HttpServletRequest request, HttpServletResponse response);
    AuthRVO authenticateBiometric(String nkbt, HttpServletRequest request, HttpServletResponse response) throws CustomAuthenticationException;
    
}
