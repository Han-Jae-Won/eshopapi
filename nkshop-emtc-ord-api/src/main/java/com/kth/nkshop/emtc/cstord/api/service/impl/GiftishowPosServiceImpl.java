package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.service.GiftishowPosService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPOSBalanceCheckerRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPOSBalanceCheckerSVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GiftishowPosServiceImpl implements GiftishowPosService {

    private static final Logger LOG = LoggerFactory.getLogger(GiftishowPosServiceImpl.class);

    @Autowired
    private RestUtil restUtil;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /* gw 호출 URL */
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    /**
     * 금액권잔액확인
     *
     * @param svo
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    public GiftiShowPOSBalanceCheckerRVO getGiftishowposBlanceChecker(GiftiShowPOSBalanceCheckerSVO svo) throws RestException {
        RestResponse<GiftiShowPOSBalanceCheckerRVO> restResponse = new RestResponse<GiftiShowPOSBalanceCheckerRVO>();

        GiftiShowPOSBalanceCheckerRVO rvo = new GiftiShowPOSBalanceCheckerRVO();

        try {
            restResponse = (RestResponse<GiftiShowPOSBalanceCheckerRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpos/blanceChecker", svo, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowPOSBalanceCheckerRVO.class);

        } catch(Exception e) {
            LOG.error("금액권잔액확인회 오류!! {}",e.getMessage());
        }

        return rvo;
    }
}
