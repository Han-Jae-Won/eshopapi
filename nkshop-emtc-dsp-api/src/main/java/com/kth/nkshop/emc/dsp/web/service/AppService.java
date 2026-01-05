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

package com.kth.nkshop.emc.dsp.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.alphagi.ApgCheckPlayRVO;
import com.kth.nkshop.emtc.domain.app.AppRequestRVO;
import com.kth.nkshop.emtc.domain.app.AppRequestSVO;
import com.kth.nkshop.emtc.domain.app.CustomerShoppingInfoRVO;
import com.kth.nkshop.emtc.domain.app.IntroRVO;
import com.kth.nkshop.emtc.domain.app.UiRVO;
import com.kth.nkshop.emtc.domain.common.LoginLogRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlRVO;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2019. 4. 24.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 4. 24.    pecman        최초작성
 *      </pre>
 */

public interface AppService {

    IntroRVO initIntro(AppRequestSVO appRequestSVO) throws RestException;
    UiRVO initUi(AppRequestSVO appRequestSVO) throws RestException;
    boolean setCustomerPushAgree(AppRequestSVO appRequestSVO) throws RestException;
    ShortUrlRVO getShortUrl(AppRequestSVO appRequestSVO) throws RestException;
    CustomerShoppingInfoRVO getCustomerShoppingInfo() throws RestException;
    AppRequestRVO getCustomerPushAgree(String uuid, String nkat, String nkrt, String appVersion) throws RestException;
    AppRequestRVO getCustomerPushAgree(String uuid, String appVersion) throws RestException;
    boolean setCustomerMktAgree(AppRequestSVO appRequestSVO) throws RestException;
    IntroRVO getInitPopup(AppRequestSVO appRequestSVO) throws RestException;
    ApgCheckPlayRVO checkPlayAlphagi(String refreshToken, String playType) throws RestException;
    RestResponse<?> loginLogInsert(LoginLogRVO lgnLog) throws RestException;
}
