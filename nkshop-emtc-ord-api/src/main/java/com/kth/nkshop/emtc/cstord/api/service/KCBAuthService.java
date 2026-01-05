package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.KCBOtpCheckRVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBOtpCheckSVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBSmsSendRVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBSmsSendSVO;

/**
 * KCB GW 통신을 위한 서비스
 *
 * @author jungmo
 * @version 1.0
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 6. 14.        jungmo      최초 생성
 * </pre>
 * @since 25. 6. 14.
 */
public interface KCBAuthService {

    RestResponse<KCBSmsSendRVO> smsSend(KCBSmsSendSVO svo) throws RestException;
    RestResponse<KCBOtpCheckRVO> otpCheck(KCBOtpCheckSVO svo) throws RestException;
}