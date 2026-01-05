package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.service.TvHubPayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.tvHubPay.TvHubPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.tvHubPay.TvHubPayCancelTransSVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class TvHubPayServiceImpl implements TvHubPayService {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(TvHubPayServiceImpl.class);


    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public TvHubPayCancelTransRVO cancelResultTrans(TvHubPayCancelTransSVO tvHubPayCancelTransSVO) throws RestException {
        TvHubPayCancelTransRVO tvHubPayCancelTransRVO = null;

        try {
            RestResponse<TvHubPayCancelTransRVO> restResponse = (RestResponse<TvHubPayCancelTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/tvhubpay/cancelResultTrans", tvHubPayCancelTransSVO, RestResponse.class, restUtil.getHeader(),50000).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                tvHubPayCancelTransRVO = objectMapper.convertValue(restResponse.getData(), TvHubPayCancelTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "TV 허브로 결제 취소 통신 에러");
            }
        } catch (Exception e) {
            LOG.error("TV 허브 결제 취소 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return tvHubPayCancelTransRVO;
    }

    @Override
    public TvHubPayCancelTransRVO returnResultTrans(TvHubPayCancelTransSVO tvHubPayCancelTransSVO) throws RestException {
    	TvHubPayCancelTransRVO tvHubPayCancelTransRVO = null;
    	
    	try {
    		RestResponse<TvHubPayCancelTransRVO> restResponse = (RestResponse<TvHubPayCancelTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/tvhubpay/returnResultTrans", tvHubPayCancelTransSVO, RestResponse.class, restUtil.getHeader(),50000).getBody();
    		if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
    			tvHubPayCancelTransRVO = objectMapper.convertValue(restResponse.getData(), TvHubPayCancelTransRVO.class);
    			//TODO 로그 데이타 저장
    		} else {
    			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "TV 허브 환불 취소 통신 에러");
    		}
    	} catch (Exception e) {
    		LOG.error("TV 허브 환불 취소 오류 : ", e);
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	return tvHubPayCancelTransRVO;
    }
}
