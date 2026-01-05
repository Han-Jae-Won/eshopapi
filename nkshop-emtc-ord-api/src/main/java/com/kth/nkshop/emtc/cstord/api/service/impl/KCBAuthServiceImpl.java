package com.kth.nkshop.emtc.cstord.api.service.impl;

import static com.kth.nkshop.emc.cstord.web.util.ServletUtil.getOriginHeader;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.service.KCBAuthService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.KCBOtpCheckRVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBOtpCheckSVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBSmsSendRVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBSmsSendSVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * KCB GW 통신을 위한 서비스
 *
 * @author jungmo
 * @version 1.0
 * @see <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 6. 14.        jungmo      최초 생성
 * </pre>
 * @since 25. 6. 14.
 */
@Service
@Slf4j
public class KCBAuthServiceImpl implements KCBAuthService {

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    /**
     * KCB 본인인증 > SMS 발송
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<KCBSmsSendRVO> smsSend(KCBSmsSendSVO svo) throws RestException {
        RestResponse<KCBSmsSendRVO> rvo;

        try {
            rvo = (RestResponse<KCBSmsSendRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/cust/kcbAuth/smsSend", svo, RestResponse.class, getOriginHeader()).getBody();
        } catch (Exception e) {
            log.error("KCB 본인인증 > SMS 발송 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return rvo;
    }

    /**
     * KCB 본인인증 > 인증번호 검증
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<KCBOtpCheckRVO> otpCheck(KCBOtpCheckSVO svo) throws RestException {
        RestResponse<KCBOtpCheckRVO> rvo;

        try {
            rvo = (RestResponse<KCBOtpCheckRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/cust/kcbAuth/otpCheck", svo, RestResponse.class, getOriginHeader()).getBody();
        } catch (Exception e) {
            log.error("KCB 본인인증 > 인증번호 검증 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return rvo;
    }
}
