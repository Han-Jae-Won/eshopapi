package com.kth.nkshop.emc.dsp.web.service;

import com.kth.nkshop.emtc.domain.dsp.product.CouponApplicationResult;
import com.kth.nkshop.emtc.domain.dsp.product.PointApplicationResult;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderCouponRVO;

import java.math.BigDecimal;
import java.util.List;

public interface ProductPromotionService {
    CouponApplicationResult processOptimalCoupons(ProductSVO svo, List<OrderCouponRVO> availableCoupons, List<OrderCouponRVO> excludeCoupons);

    PointApplicationResult calculatePointUsage(BigDecimal priceAfterCoupon, BigDecimal userPointAmount, boolean isInnerCircle);

    boolean isCouponApplicable(OrderCouponRVO coupon, ProductSVO svo, List<OrderCouponRVO> excludeCoupons);

    boolean isMarginSatisfiedForCoupon(CouponRVO coupon, ProductSVO svo);

    BigDecimal calculateCouponDiscountAmount(CouponRVO coupon, BigDecimal basePrice);

    void setMaxDiscountValueForDisplay(CouponRVO coupon, BigDecimal actualDiscount, boolean marginSatisfied);
}
