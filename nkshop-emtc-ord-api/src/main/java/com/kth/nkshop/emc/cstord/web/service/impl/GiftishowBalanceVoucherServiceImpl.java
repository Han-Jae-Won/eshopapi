package com.kth.nkshop.emc.cstord.web.service.impl;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.GiftishowBalanceVoucherService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.*;
import lombok.extern.slf4j.Slf4j;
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
 * 2025.07.01.    minseo.lee        최초작성
 *      </pre>
 * @since 2025.07.01.
 */
@Slf4j
@Service("GiftishowPointsBalServiceImpl")
public class GiftishowBalanceVoucherServiceImpl implements GiftishowBalanceVoucherService {

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    /**
     * 기프티쇼 잔액형 상품권 사용 내역 및 현재 잔액 조회
     * @param svo GiftiShowBalanceVoucherSVO 타입의 요청 모델
     * @return GiftiShowBalanceVoucherRVO 결과 모델
     * @throws RestException
     */
    public RestResponse<GiftiShowBalanceVoucherRVO> getCurrentBalanceAndHistory(GiftiShowBalanceVoucherSVO svo) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<GiftiShowBalanceVoucherRVO> restResponse = ((ResponseEntity<RestResponse<GiftiShowBalanceVoucherRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftishow/balancevoucher/history", svo, RestResponse.class, restUtil.getHeader())).getBody();
            log.info("GiftiShowBalanceVoucherRVO restResponse={}", restResponse);
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                return restResponse;
            } else {
                restResponse.setResultCode("500");
                return restResponse;
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }
}
