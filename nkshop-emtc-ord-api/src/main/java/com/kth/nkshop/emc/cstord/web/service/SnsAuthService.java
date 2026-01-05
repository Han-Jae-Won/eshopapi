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

import java.io.UnsupportedEncodingException;
import java.util.List;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.appCard.AppCardAddrRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardAddrSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardBaseSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardCustomerRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLogoutSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdInfoYnSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginAppSVO;

/**
 * [class 설명]
 *
 * @author jojosale99
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.05    jojosale99        최초작성
 *      </pre>
 * @since 2019.03.05
 */
public interface SnsAuthService {

    /**
     * @param svo
     * @return
     */
    RestResponse<SocialLoginRVO> socailLogin(SocialLoginSVO svo) throws RestException;

    /**
     * @param svo
     * @return
     */
    RestResponse<?> socialLogout(SocialLogoutSVO svo) throws RestException;

    /**
     * @return
     */
    Boolean isLocal();

    /**
     * @param snsTpCd
     * @return
     */
    String getStaticUrl(String snsTpCd);

    /**
     * @param svo
     * @return
     * @throws RestException
     */
    SocialLoginRVO mergeSocialLoginInfo(SocialLoginSVO svo) throws RestException;

    /**
     * @param svo
     * @return
     * @throws RestException
     */
    CustomerSnsLinkRVO getSocialLoginInfo(SocialLoginSVO svo) throws RestException;

    /**
     * @param res
     * @param rvo
     * @throws UnsupportedEncodingException
     * @throws RestException
     */

    void createLoginInfo(HttpServletResponse res, CustomerSnsLinkRVO rvo) throws UnsupportedEncodingException, RestException;

    /**
     * @param svo
     * @return
     * @throws RestException
     */
    List<CustomerSnsLinkRVO> getSocialInfoById(CustomerSnsLinkSVO svo) throws RestException;
    
    /**
     * SNS 연동 정보 가져오기
     * @param SocialLoginAppSVO
     * @return CustomerSnsLinkRVO
     * @throws RestException
     */
    CustomerSnsLinkRVO getCustomerSnsLink(SocialLoginAppSVO svo) throws RestException;

    /**
     * @param type
     */
    void setLoginType(String type);

    /**
     *
     */
    void modifySwitchMembers() throws RestException;

    /**
     * @param redirectUrl
     */
    void setSnsRedirectUrl(String redirectUrl);

	RestResponse<?> setSnsSecPwdInfoYn(@Valid SnsSecPwdInfoYnSVO svo) throws RestException;

	RestResponse<?> setSnsSecPwd(HttpServletResponse res, @Valid SnsSecPwdSVO svo) throws RestException;

	RestResponse<Integer> verifySnsSecPwd(HttpServletResponse res, @Valid SnsSecPwdSVO svo) throws RestException;

	SnsSecPwdRVO getSnsSecPwdInfo(@Valid String cstId)  throws RestException;

	CustomerSnsLinkRVO getSocialLoginInfoApp(SocialLoginAppSVO svo) throws RestException;

    /**
     * @param svo
     * @return
     */
    
    AppCardCustomerRVO reqTransNo(AppCardBaseSVO  svo) throws RestException;
    
    AppCardCustomerRVO reqAuthData(AppCardBaseSVO  svo) throws RestException;
    
    AppCardCustomerRVO authPass(AppCardBaseSVO  svo) throws RestException;
    
    AppCardCustomerRVO reqAuthTokenData(AppCardBaseSVO  svo) throws RestException;

    Boolean reqAuthTokenCheck(AppCardBaseSVO  svo) throws RestException;
    
    AppCardAddrRVO appCrdAddrFind(AppCardAddrSVO  svo) throws RestException;
    
    /**
     * @param svo
     * @return
     * @throws RestException
     */
    AppCardCustomerRVO getAppCrdInfo(CustomerSnsLinkSVO svo) throws RestException;
    
    /**
     * @param customerFindSVO
     * @return
     * @throws RestException
     */
    List<CustomerSnsLinkRVO> findCustomerByAppCrd(SocialLoginAppSVO socialLoginAppSVO) throws RestException;
}
