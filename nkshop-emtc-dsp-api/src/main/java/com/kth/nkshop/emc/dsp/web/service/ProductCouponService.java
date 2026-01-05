package com.kth.nkshop.emc.dsp.web.service;

import com.kth.nkshop.emtc.domain.dsp.product.CouponBenefitSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;

public interface ProductCouponService {
    PromotionResponse getApplyPromotionList(CouponBenefitSVO request);
}
