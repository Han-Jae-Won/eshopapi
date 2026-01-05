package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.*;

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

public interface GiftishowBalanceVoucherService {

    /**
     * 기프티쇼 잔액형 상품권 사용 내역 및 현재 잔액 조회
     * @param giftiShowBalanceVoucherSVO 타입의 요청 모델
     * @return RestResponse<GiftiShowBalanceVoucherRVO> 결과 모델
     * @throws RestException
     */
    RestResponse<GiftiShowBalanceVoucherRVO> getCurrentBalanceAndHistory(GiftiShowBalanceVoucherSVO giftiShowBalanceVoucherSVO) throws RestException;
}
