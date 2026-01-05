package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMessageSendCallBackSVO;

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

public interface GiftiShowCallBackService {
    /**
     * 기프티쇼 e쿠폰 MBS 발송 문자 수신 결과 리포트
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<Void> getMbsMessageSendReport(GiftiShowMessageSendCallBackSVO svo) throws RestException;
}
