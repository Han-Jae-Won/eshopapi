package com.kth.nkshop.emtc.cstord.api.service;


import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowBalanceVoucherRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowBalanceVoucherSVO;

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
 * 2025.07.03.    minseo        최초작성
 *      </pre>
 * @since 2025.07.03.
 */
public interface GiftiShowBalanceVoucherService {

    /**
     * 기프티쇼 매체연동 잔액관리형 상품 조회 로직 통합
     * 1. 핀 상세 정보 확인 API
     * 2. 기프티쇼 매체연동 잔액관리형 상품 상품 핀 이력 리스트(0311)
     * 3. 기프티쇼 매체연동 잔액관리형 상품 현재 잔액 확인(0312)
     * @param svo GiftiShowBalanceVoucherSVO 타입의 요청 모델
     * @return GiftiShowBalanceVoucherRVO 타입의 결과 모델
     * @throws RestException
     */
    GiftiShowBalanceVoucherRVO getCurrentBalanceAndHistory(GiftiShowBalanceVoucherSVO svo) throws RestException;
}
