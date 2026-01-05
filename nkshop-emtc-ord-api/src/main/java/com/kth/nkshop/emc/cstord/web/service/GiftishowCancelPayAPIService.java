package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPayCancelSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftishowCancelPaymentSVO;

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
public interface GiftishowCancelPayAPIService {

    /**
     * 기프티쇼 닷컴 결제 취소 수신 처리
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<Void> cancelPay(GiftiShowPayCancelSVO svo) throws RestException;

    /**
     * 기프티쇼 닷컴 결제 취소 요청
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<Void> sendCancel(GiftishowCancelPaymentSVO svo) throws RestException;
}
