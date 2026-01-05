package com.kth.nkshop.emc.cstord.web.service.impl;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.GiftishowCancelPayAPIService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPayCancelSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftishowCancelPaymentSVO;
import groovy.util.logging.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/**
 * [class 설명]
 *
 * @author minseo.lee
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025.08.14.    minseo.lee        최초작성
 *      </pre>
 * @since 2025.08.14.
 */
@Slf4j
@Service("GiftishowCancelPayAPIServiceImpl")
public class GiftishowCancelPayAPIServiceImpl implements GiftishowCancelPayAPIService {

    private static final Logger LOG = LoggerFactory.getLogger(GiftishowCancelPayAPIServiceImpl.class);

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    /**
     * 기프티쇼 닷컴 결제 취소 수신 처리 api
     * @param svo GiftiShowPayCancelSVO
     * @return RestResponse
     * @throws RestException
     */
    @Override
    public RestResponse<Void> cancelPay(GiftiShowPayCancelSVO svo) throws RestException {
        RestResponse<Void> restResponse = new RestResponse<>();
        try {
            restResponse = ((ResponseEntity<RestResponse<Void>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftishow/pay/cancel", svo, RestResponse.class, restUtil.getHeader())).getBody();
        } catch (Exception e) {
            LOG.error(e.getMessage(), e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.toString());
        }
        return restResponse;
    }

    /**
     * 기프티쇼 닷컴 결제 취소 요청
     *
     * @param svo
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    public RestResponse<Void> sendCancel(GiftishowCancelPaymentSVO svo) throws RestException {
        RestResponse<Void> restResponse = new RestResponse<>();

        try {
            restResponse = ((ResponseEntity<RestResponse<Void>>)  restUtil.sendPOSTRestFul(ordApiUrl + "/giftishow/pay/sendCancel", svo, RestResponse.class, restUtil.getHeader())).getBody();
        } catch(Exception e) {
            LOG.error("기프티쇼 닷컴 결제 취소 요청 오류!! {}",e.getMessage());
        }

        return restResponse;
    }
}
