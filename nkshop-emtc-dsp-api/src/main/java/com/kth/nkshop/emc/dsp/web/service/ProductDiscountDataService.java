package com.kth.nkshop.emc.dsp.web.service;

import com.kth.nkshop.emtc.domain.dsp.product.DiscountSelectionResult;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDiscountDataParams;
import com.kth.nkshop.emtc.domain.dsp.product.SelectableCouponInfo;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderCouponRVO;

import java.math.BigDecimal;

public interface ProductDiscountDataService {
    DiscountSelectionResult createDiscountSelectionData(ProductDiscountDataParams params);

    Integer calculateTotalDiscountRate(BigDecimal originalPrice, BigDecimal currentPrice);

    BigDecimal calculateCouponDiscountAmount(OrderCouponRVO selectedNormal, BigDecimal currentPrice);

    BigDecimal calculateCardDiscountAmount(CardRVO selectedCard, BigDecimal currentPrice);

    Integer calculateBasicDiscountRate(BigDecimal originalPrice, BigDecimal lowestPrice);

    SelectableCouponInfo convertToSelectableCouponInfo(OrderCouponRVO coupon, BigDecimal basePrice);
}
