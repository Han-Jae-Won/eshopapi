package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.service.MobiliansPayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.mobiliansPay.MobiliansPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.mobiliansPay.MobiliansPayCancelTransSVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class MobiliansPayServiceImpl implements MobiliansPayService {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(TvHubPayServiceImpl.class);


    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public MobiliansPayCancelTransRVO cancelResultTrans(MobiliansPayCancelTransSVO svo) throws RestException {
        MobiliansPayCancelTransRVO smilePayCancelTransRVO = null;

        try {
            RestResponse<MobiliansPayCancelTransRVO> restResponse = (RestResponse<MobiliansPayCancelTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/mobilianspay/cancelResultTrans", svo, RestResponse.class, restUtil.getHeader(),30000).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                smilePayCancelTransRVO = objectMapper.convertValue(restResponse.getData(), MobiliansPayCancelTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "모빌리언스로 결제 취소 통신 에러");
            }
        } catch (Exception e) {
            LOG.error("스마트로 결제 취소 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return smilePayCancelTransRVO;
    }
}
