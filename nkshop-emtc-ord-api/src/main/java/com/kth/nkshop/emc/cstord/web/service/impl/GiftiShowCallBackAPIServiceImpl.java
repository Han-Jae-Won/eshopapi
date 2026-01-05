package com.kth.nkshop.emc.cstord.web.service.impl;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.GiftiShowCallBackAPIService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMessageSendCallBackSVO;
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
@Service("GiftiShowCallBackAPIServiceImpl")
public class GiftiShowCallBackAPIServiceImpl implements GiftiShowCallBackAPIService {

    private static final Logger LOG = LoggerFactory.getLogger(GiftishowCancelPayAPIServiceImpl.class);

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    @Override
    public RestResponse<Void> getGiftiShowMBSMessageSendReportCallBack(GiftiShowMessageSendCallBackSVO svo) throws RestException {
        RestResponse<Void> restResponse = new RestResponse<>();

        try {
            restResponse = ((ResponseEntity<RestResponse<Void>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftishow/callBack/message/send/result", svo, RestResponse.class, restUtil.getHeader())).getBody();
        } catch (Exception e) {
            LOG.error("[기프티쇼 메시지 발송 결과 수신 처리 오류] === {}",e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "[서버 오류가 발생했습니다] === " + e.getMessage());
        }
        return restResponse;
    }
}
