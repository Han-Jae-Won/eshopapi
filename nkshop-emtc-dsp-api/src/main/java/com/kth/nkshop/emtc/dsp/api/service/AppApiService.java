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

package com.kth.nkshop.emtc.dsp.api.service;

import javax.validation.Valid;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.alphagi.ApgCheckPlayRVO;
import com.kth.nkshop.emtc.domain.alphagi.ApgCheckPlaySVO;
import com.kth.nkshop.emtc.domain.app.AppInfoSVO;
import com.kth.nkshop.emtc.domain.app.AppPushAgreeRVO;
import com.kth.nkshop.emtc.domain.app.AppRequestSVO;
import com.kth.nkshop.emtc.domain.app.IntroRVO;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2019. 4. 29.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 4. 29.    pecman        최초작성
 *      </pre>
 */

public interface AppApiService {

    IntroRVO getAppIntro(AppInfoSVO appInfoSVO);
    boolean setCustomerPushAgree(AppRequestSVO appRequestSVO) throws RestException;
    AppPushAgreeRVO getCustomerPushAgree(String uuid, String cstId, String appVersion) throws RestException;
    boolean setCustomerMktAgree(@Valid AppRequestSVO appRequestSVO) throws RestException;
    AppPushAgreeRVO getCustomerMktAgree(String cstId) throws RestException;
    ApgCheckPlayRVO checkPlayAlphagi(ApgCheckPlaySVO apgCheckPlaySVO) throws RestException;
}
