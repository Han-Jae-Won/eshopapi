package com.kth.nkshop.emtc.dsp.api.dao.dspdb;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.dsp.promotion.BasketProductRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionTargetSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ExempSectionDiscountRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ExempSectionDiscountSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionRVO;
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
@Mapper
@Repository
public interface BasketPromotionDspDbMapper {

	List<BasketPromotionTargetRVO> getPromotionTarget(BasketPromotionTargetSVO targetSvo);
    List<PromotionRVO> getPromotionDesc(BasketPromotionSVO promotionSvo);
    List<PromotionRVO> getPromotion(BasketPromotionSVO promotionSvo);
    List<CardRVO> getCardDiscountList(BasketPromotionSVO promotionSvo);
    List<BasketProductRVO>getSaleMediaType(BasketPromotionTargetSVO basketPromotionTargetSvo);
    List<ExempSectionDiscountRVO> getExempDiscountInfoList(ExempSectionDiscountSVO exempDsnSvo);
}
