package com.kth.nkshop.emtc.dsp.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionListResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionTargetSVO;

/**
 * [class 설명] 
 *
 * @author goodbug
 * @since 2025. 6. 19.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025. 6. 19.    goodbug        최초작성
 *      </pre>
 */
public interface BasketPromotionService {

	/**
     * 장바구니용 프로모션 조회
     * @param svo
     * @return
     * @throws RestException
     */
    BasketPromotionListResponse getApplySimplePromotionListForBasket(BasketPromotionTargetSVO svo) throws RestException;
    
}
