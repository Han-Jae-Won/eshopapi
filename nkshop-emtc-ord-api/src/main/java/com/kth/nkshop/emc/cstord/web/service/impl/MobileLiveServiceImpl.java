package com.kth.nkshop.emc.cstord.web.service.impl;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.MobileLiveService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveCstOrdRVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveCstOrdSVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveSalesInformationRVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveSalesInformationSVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import java.util.ArrayList;
import java.util.List;

@Service("OrdMobileLiveServiceImpl")
public class MobileLiveServiceImpl implements MobileLiveService {

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(MobileLiveServiceImpl.class);


    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    @Override
    public RestResponse<MobileLiveCstOrdRVO> getCustomerOrder(MobileLiveCstOrdSVO svo) throws RestException {
        RestResponse<MobileLiveCstOrdRVO> restResponse = null;

        try {
            restResponse = ((ResponseEntity<RestResponse<MobileLiveCstOrdRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mobileLive/getCustomerOrder", svo, RestResponse.class, restUtil.getHeader())).getBody();
        } catch (ResourceAccessException e) {
            LOG.error("findBasketOrderList ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("findBasketOrderList Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return restResponse;
    }

    @Override
    public RestResponse<List<MobileLiveSalesInformationRVO>> getSalesInformationPerMinute(MobileLiveSalesInformationSVO svo) throws RestException {
        RestResponse<List<MobileLiveSalesInformationRVO>> restResponse = null;

        try {
            restResponse = ((ResponseEntity<RestResponse<List<MobileLiveSalesInformationRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mobileLive/getSalesInformationPerMinute", svo, RestResponse.class, restUtil.getHeader())).getBody();
        } catch (ResourceAccessException e) {
            LOG.error("findBasketOrderList ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("findBasketOrderList Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return restResponse;
    }
}
