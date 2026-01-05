package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.security.NoSuchAlgorithmException;
import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.EncoderException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.CipherException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CipherUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.service.KMCAuthService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.KMCCheckAuthNumberSVO;
import com.kth.nkshop.emtc.domain.cst.auth.KMCRVO;
import com.kth.nkshop.emtc.domain.cst.auth.KMCReRequestAuthSVO;
import com.kth.nkshop.emtc.domain.cst.auth.KMCRequestAuthSVO;
import com.kth.nkshop.emtc.domain.cst.auth.KMCSVO;

@Service
public class KMCAuthServiceImpl implements KMCAuthService {
    private static Logger logger = LoggerFactory.getLogger(KMCAuthServiceImpl.class);


    @Autowired
    private RestUtil restUtil;

    @Value("${emtc.gateway.url}")
    private String emtcGWUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 
     * [메소드 설명] [params 설명] [return 설명] [throws 설명]
     * 
     * @see com.kth.nkshop.emtc.cst.api.service.KMCAuthService#phoneAuth(com.kth.nkshop.emtc.domain.cst.auth.KMCRequestAuthSVO)
     */
    @Override
    @SuppressWarnings({"unchecked"})
    public RestResponse<KMCRVO> phoneAuth(KMCRequestAuthSVO kmcRequestAuthSVO)
            throws RestException, NoSuchAlgorithmException, CipherException, EncoderException {

        StringBuilder sb = new StringBuilder();
        sb.append(kmcRequestAuthSVO.getPhoneNo()).append("/");
        sb.append(kmcRequestAuthSVO.getPhoneCorp().toUpperCase()).append("/");
        sb.append(kmcRequestAuthSVO.getBirthDay()).append("/");
        sb.append(kmcRequestAuthSVO.getGender()).append("/");
        sb.append(kmcRequestAuthSVO.getNation()).append("/");
        sb.append(kmcRequestAuthSVO.getName());

        String encValue = CipherUtil.encrypt(sb.toString());
        KMCSVO kmcSVO = new KMCSVO();
        kmcSVO.setEncValue(encValue);

        logger.debug("param=" + encValue);

        RestResponse<KMCRVO> restResponse = (RestResponse<KMCRVO>) restUtil
                .sendPOSTRestFul(emtcGWUrl + "/cust/kmcAuth/requestPhoneAuth", kmcSVO, RestResponse.class)
                .getBody();

        /**
         * 테스트를 위해 암호화값을 복호화한 후 반환. 추후 복호화 하지 않고 반환으로 수정 필요
         */
        KMCRVO kmcRVO = new KMCRVO();
        kmcRVO = objectMapper.convertValue(restResponse.getData(), KMCRVO.class);
        try {
            String resultValue = CipherUtil.decrypt(kmcRVO.getData());
            kmcRVO.setData(resultValue);
            restResponse.setData(kmcRVO);
        } catch (DecoderException e) {
            logger.warn(e.getMessage(), e);
        }

        return restResponse;
    }

    /**
     * 
     * [메소드 설명] [params 설명] [return 설명] [throws 설명]
     * 
     * @see com.kth.nkshop.emtc.cst.api.service.KMCAuthService#smsAuth(com.kth.nkshop.emtc.domain.cst.auth.KMCCheckAuthNumberSVO)
     */
    @Override
    @SuppressWarnings({"unchecked"})
    public RestResponse<KMCRVO> smsAuth(KMCCheckAuthNumberSVO kmcCheckAuthNumberSVO)
            throws RestException, DecoderException, CipherException, NoSuchAlgorithmException,
            EncoderException {

        StringBuilder sb = new StringBuilder();

        sb.append(kmcCheckAuthNumberSVO.getSmsNum()).append("/");
        sb.append(kmcCheckAuthNumberSVO.getCheck_1()).append("/");
        sb.append(kmcCheckAuthNumberSVO.getCheck_2()).append("/");
        sb.append(kmcCheckAuthNumberSVO.getCheck_3());

        String encValue = CipherUtil.encrypt(sb.toString());
        KMCSVO kmcSVO = new KMCSVO();
        kmcSVO.setEncValue(encValue);

        RestResponse<KMCRVO> restResponse = (RestResponse<KMCRVO>) restUtil
                .sendPOSTRestFul(emtcGWUrl + "/cust/kmcAuth/checkAuthNumber", kmcSVO, RestResponse.class)
                .getBody();

        return restResponse;
    }

    /**
     * 
     * [메소드 설명] [params 설명] [return 설명] [throws 설명]
     * 
     * @see com.kth.nkshop.emtc.cst.api.service.KMCAuthService#smsRetry(java.lang.String)
     */
    @Override
    @SuppressWarnings({"unchecked"})
    public RestResponse<KMCRVO> smsRetry(KMCReRequestAuthSVO kmcReRequestAuthSVO)
            throws RestException, DecoderException, CipherException, NoSuchAlgorithmException,
            EncoderException {

        StringBuilder sb = new StringBuilder();

        logger.debug("check_1=" + kmcReRequestAuthSVO.getCheck_1());
        logger.debug("check_2=" + kmcReRequestAuthSVO.getCheck_2());
        logger.debug("check_3=" + kmcReRequestAuthSVO.getCheck_3());

        sb.append(kmcReRequestAuthSVO.getCheck_1()).append("/");
        sb.append(kmcReRequestAuthSVO.getCheck_2()).append("/");
        sb.append(kmcReRequestAuthSVO.getCheck_3());

        String encValue = CipherUtil.encrypt(sb.toString());


        KMCSVO kmcSVO = new KMCSVO();
        kmcSVO.setEncValue(encValue);

        RestResponse<KMCRVO> restResponse = (RestResponse<KMCRVO>) restUtil
                .sendPOSTRestFul(emtcGWUrl + "/cust/kmcAuth/retryPhoneAuth", kmcSVO, RestResponse.class)
                .getBody();


        /**
         * 테스트를 위해 암호화값을 복호화한 후 반환. 추후 복호화 하지 않고 반환으로 수정 필요
         */
        KMCRVO kmcRVO = new KMCRVO();
        kmcRVO = objectMapper.convertValue(restResponse.getData(), KMCRVO.class);
        try {
            String resultValue = CipherUtil.decrypt(kmcRVO.getData());
            kmcRVO.setData(resultValue);
            restResponse.setData(kmcRVO);
        } catch (DecoderException e) {
            logger.warn(e.getMessage(), e);
        }
        
        return restResponse;
    }



}
