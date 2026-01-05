package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPayCancelSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftishowCancelPaymentSVO;

/**
 * [class 설명]
 *
 * @author minseo
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025.08.18.    minseo        최초작성
 *      </pre>
 * @since 2025.08.18.
 */
public interface GiftiShowCancelPayService {

    /**
     * 기프티쇼닷컴 결제 취소 수신 처리 (G2004)
     * @param svo GiftiShowPayCancelSVO 타입의 요청 모델
     * @return boolean (true : 정상 처리, false : 서버 오류)
     * @throws RestException
     */
    RestResponse<Void> getCancelPayGiftishow(GiftiShowPayCancelSVO svo) throws RestException;

    /**
     * 기프티쇼닷컴 결제 취소 처리 (G2003)
     * @param svo GiftishowCancelPaymentSVO 타입의 요청 모델
     * @return RestResponse (200 : 정상 처리, 500 : 서버 오류)
     * @throws RestException
     */
    RestResponse<Void> sendCancelPayGiftishow (GiftishowCancelPaymentSVO svo) throws RestException;
}
