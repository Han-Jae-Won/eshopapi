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

package com.kth.nkshop.emtc.cstord.api.service;

import java.util.List;
import javax.validation.Valid;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.appCard.AppCardAddrRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardAddrSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardBaseSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardCustomerRVO;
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
 * @author JoHyunChul
 * @since 2019. 1. 8.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 8.    JoHyunChul        최초작성
 *      </pre>
 */

public interface SnsAuthService {

    SocialLoginRVO socialLogin(@Valid SocialLoginSVO svo) throws RestException;
    boolean socialLogout(@Valid SocialLogoutSVO svo);
    SocialLoginRVO mergeSocialLoginInfo(SocialLoginSVO svo) throws RestException;
    CustomerSnsLinkRVO getSocialLoginInfo(SocialLoginSVO svo) throws RestException;
    CustomerSnsLinkRVO getSocialLoginInfoApp(SocialLoginAppSVO svo) throws RestException;
    List<CustomerSnsLinkRVO> getCustomerSnsLinkByCstId(CustomerSnsLinkSVO svo);
    CustomerSnsLinkRVO getCustomerSnsLink(SocialLoginRVO socialLoginRvo);
    
	boolean setSnsSecPwdInfoYn(SnsSecPwdInfoYnSVO svo);
	boolean setSnsSecPwd(SnsSecPwdSVO svo);
	boolean verifySnsSecPwd(SnsSecPwdSVO svo);
	SnsSecPwdRVO getSnsSecPwdInfo(String cstId);
	
	AppCardCustomerRVO reqTransNo (AppCardBaseSVO svo) throws RestException;
	AppCardCustomerRVO reqAuthData (AppCardBaseSVO svo) throws RestException;
	AppCardCustomerRVO authPass (AppCardBaseSVO svo) throws RestException;
	AppCardCustomerRVO reqAuthTokenData (AppCardBaseSVO svo) throws RestException;
	AppCardAddrRVO appCrdAddrFind(AppCardAddrSVO svo) throws RestException;
	
	AppCardCustomerRVO getAppCrdInfo(CustomerSnsLinkSVO svo);
	List<CustomerSnsLinkRVO> findCustomerByAppCrd(SocialLoginAppSVO svo);
	
	CustomerSnsLinkRVO getAllianceCustomerSnsLink(SocialLoginRVO socialLoginRvo);

	SocialLoginRVO insertSnsLoginInfo(SocialLoginRVO socialLoginRvo) throws RestException;
}
