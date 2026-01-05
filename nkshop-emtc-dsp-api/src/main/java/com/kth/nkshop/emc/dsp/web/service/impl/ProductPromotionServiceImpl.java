package com.kth.nkshop.emc.dsp.web.service.impl;

import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.dsp.web.service.ProductPromotionService;
import com.kth.nkshop.emtc.domain.dsp.product.CouponApplicationResult;
import com.kth.nkshop.emtc.domain.dsp.product.PointApplicationResult;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderCouponRVO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductPromotionServiceImpl implements ProductPromotionService {

    private static final BigDecimal MIN_POINT_USAGE = new BigDecimal(10); // 최소 사용 금액
    private static final BigDecimal GENERAL_CUSTOMER_POINT_RATE = new BigDecimal("0.5"); // 일반고객 50%

    @Override
    public CouponApplicationResult processOptimalCoupons(ProductSVO svo, List<OrderCouponRVO> availableCoupons, List<OrderCouponRVO> excludeCoupons) {
        CouponApplicationResult result = new CouponApplicationResult();

        // 1. 쿠폰을 타입별로 분류 (CodeConstants 활용)
        List<OrderCouponRVO> normalCoupons = filterCouponsByType(availableCoupons, CodeConstants.CPN_TP_CD_10);
        List<OrderCouponRVO> duplicateCoupons = filterCouponsByType(availableCoupons, CodeConstants.CPN_TP_CD_20);

        // 2. 적용 가능한 쿠폰만 필터링
        List<OrderCouponRVO> applicableNormalCoupons = filterApplicableCoupons(normalCoupons, svo, excludeCoupons);
        List<OrderCouponRVO> applicableDuplicateCoupons = filterApplicableCoupons(duplicateCoupons, svo, excludeCoupons);

        result.setApplicableNormalCoupons(applicableNormalCoupons);
        result.setApplicableDuplicateCoupons(applicableDuplicateCoupons);

        // 3. 일반쿠폰 중 최적 쿠폰 선택
        OrderCouponRVO bestNormalCoupon = selectBestCoupon(applicableNormalCoupons, svo.getLowestPrice());

        BigDecimal priceAfterNormalCoupon = svo.getLowestPrice();
        BigDecimal normalDiscount = BigDecimal.ZERO;

        if (bestNormalCoupon != null) {
            normalDiscount = calculateDiscountAmount(bestNormalCoupon, svo.getLowestPrice());
            priceAfterNormalCoupon = svo.getLowestPrice().subtract(normalDiscount);
            result.setSelectedNormalCoupon(bestNormalCoupon);
            result.setNormalCouponDiscount(normalDiscount);
        }

        // 4. 중복쿠폰 중 최적 쿠폰 선택 (일반쿠폰 적용 후 가격 기준)
        OrderCouponRVO bestDuplicateCoupon = selectBestCoupon(applicableDuplicateCoupons, priceAfterNormalCoupon);

        BigDecimal duplicateDiscount = BigDecimal.ZERO;
        BigDecimal finalPrice = priceAfterNormalCoupon;

        if (bestDuplicateCoupon != null) {
            duplicateDiscount = calculateDiscountAmount(bestDuplicateCoupon, priceAfterNormalCoupon);
            finalPrice = priceAfterNormalCoupon.subtract(duplicateDiscount);
            result.setSelectedDuplicateCoupon(bestDuplicateCoupon);
            result.setDuplicateCouponDiscount(duplicateDiscount);
        }

        // 5. 결과 설정
        result.setFinalDiscountPrice(finalPrice);
        result.setTotalDiscountAmount(normalDiscount.add(duplicateDiscount));

        return result;
    }

    @Override
    public PointApplicationResult calculatePointUsage(BigDecimal priceAfterCoupon, BigDecimal userPointAmount, boolean isInnerCircle) {
        if (priceAfterCoupon == null) {
            priceAfterCoupon = BigDecimal.ZERO;
        }
        if (userPointAmount == null) {
            userPointAmount = BigDecimal.ZERO;
        }

        PointApplicationResult result = new PointApplicationResult();
        result.setAvailablePointAmount(userPointAmount);

        // 1. 최소 사용 조건 체크 (10원 이상)
        if (userPointAmount.compareTo(MIN_POINT_USAGE) < 0) {
            result.setMaxUsablePointAmount(BigDecimal.ZERO);
            result.setRecommendedPointAmount(BigDecimal.ZERO);
            result.setPriceAfterPoint(priceAfterCoupon);
            result.setPointUsageType("INSUFFICIENT"); // 사용 불가
            return result;
        }

        BigDecimal maxUsablePoint;
        String usageType;

        // 2. 고객 유형별 최대 사용 가능 적립금 계산
        if (isInnerCircle) {
            // 임직원: 보유 적립금 100% 사용 가능 (단, 상품 가격을 초과할 수 없음)
            maxUsablePoint = userPointAmount.min(priceAfterCoupon);
            usageType = "INNER_CIRCLE";
        } else {
            // 일반고객: 쿠폰 적용 후 금액의 50%까지만 사용 가능
            BigDecimal maxPointByRate = priceAfterCoupon.multiply(GENERAL_CUSTOMER_POINT_RATE);
            maxUsablePoint = userPointAmount.min(maxPointByRate);
            usageType = "GENERAL";
        }

        // 3. 10원 단위로 내림 처리
        maxUsablePoint = maxUsablePoint.divide(BigDecimal.TEN, 0, RoundingMode.DOWN)
                                      .multiply(BigDecimal.TEN);

        // 4. 최종 계산
        BigDecimal recommendedPoint = maxUsablePoint;
        BigDecimal finalPrice = priceAfterCoupon.subtract(recommendedPoint);

        // 5. 결과 설정
        result.setMaxUsablePointAmount(maxUsablePoint);
        result.setRecommendedPointAmount(recommendedPoint);
        result.setPriceAfterPoint(finalPrice);
        result.setPointUsageType(usageType);

        return result;
    }

    /**
     * 쿠폰 타입별로 필터링
     */
    private List<OrderCouponRVO> filterCouponsByType(List<OrderCouponRVO> coupons, String couponTypeCode) {
        return coupons.stream()
                .filter(coupon -> couponTypeCode.equals(coupon.getCpnTpCd()))
                .collect(Collectors.toList());
    }

    /**
     * 적용 가능한 쿠폰만 필터링
     */
    private List<OrderCouponRVO> filterApplicableCoupons(List<OrderCouponRVO> coupons,
                                                         ProductSVO svo,
                                                         List<OrderCouponRVO> excludeCoupons) {

        List<OrderCouponRVO> applicableCoupons = new ArrayList<>();

        for (OrderCouponRVO coupon : coupons) {
            if (isCouponApplicable(coupon, svo, excludeCoupons)) {
                applicableCoupons.add(coupon);
            }
        }

        return applicableCoupons;
    }

    /**
     * 가장 할인금액이 큰 쿠폰 선택
     */
    private OrderCouponRVO selectBestCoupon(List<OrderCouponRVO> coupons, BigDecimal basePrice) {
        if (coupons.isEmpty()) {
            return null;
        }

        OrderCouponRVO bestCoupon = null;
        BigDecimal maxDiscount = BigDecimal.ZERO;

        for (OrderCouponRVO coupon : coupons) {
            BigDecimal discountAmount = calculateDiscountAmount(coupon, basePrice);

            if (discountAmount.compareTo(maxDiscount) > 0) {
                maxDiscount = discountAmount;
                bestCoupon = coupon;
            }
        }

        return bestCoupon;
    }

    /**
     * 쿠폰 할인금액 계산
     */
    private BigDecimal calculateDiscountAmount(OrderCouponRVO coupon, BigDecimal basePrice) {
        BigDecimal discountAmount = BigDecimal.ZERO;

        // 적용기준 금액 체크
        if (basePrice.subtract(coupon.getApStdAmt()).compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        if (CodeConstants.FEE_RT_AMT_TP_CD_RT.equals(coupon.getFeeRtAmntTpCd())) {
            // 정률 쿠폰
            discountAmount = basePrice.multiply(coupon.getOfrAmt().divide(BigDecimal.valueOf(100)));

            // 최대할인금액 적용
            if (coupon.getMaxDsnAmt() != null &&
                    coupon.getMaxDsnAmt().compareTo(BigDecimal.ZERO) > 0 &&
                    discountAmount.compareTo(coupon.getMaxDsnAmt()) > 0) {
                discountAmount = coupon.getMaxDsnAmt();
            }

            // 정률 쿠폰은 1원단위 버림
            discountAmount = discountAmount.divide(BigDecimal.valueOf(10), 0, BigDecimal.ROUND_FLOOR)
                    .multiply(BigDecimal.valueOf(10));

        } else if (CodeConstants.FEE_RT_AMT_TP_CD_AMT.equals(coupon.getFeeRtAmntTpCd())) {
            // 정액 쿠폰
            discountAmount = coupon.getOfrAmt();

            // 최대할인금액 적용
            if (coupon.getMaxDsnAmt() != null &&
                    coupon.getMaxDsnAmt().compareTo(BigDecimal.ZERO) > 0 &&
                    discountAmount.compareTo(coupon.getMaxDsnAmt()) > 0) {
                discountAmount = coupon.getMaxDsnAmt();
            }
        }

        // 할인금액이 기준가격을 초과하지 않도록
        if (discountAmount.compareTo(basePrice) > 0) {
            discountAmount = basePrice;
        }

        return discountAmount;
    }

    /**
     * 쿠폰 적용 가능 여부 판단 (기존 로직을 메서드로 분리)
     */
    public boolean isCouponApplicable(OrderCouponRVO coupon, ProductSVO svo, List<OrderCouponRVO> excludeCoupons) {

        // 1. 적용 가능 금액 미만인지 여부
        if (svo.getLowestPrice().subtract(coupon.getApStdAmt()).intValue() < 0) {
            return false;
        }

        // 2. 기본 쿠폰 사용 가능 여부
        if (!CodeConstants.CPN_USE_TP_CD_10.equals(coupon.getCpnUseTpCd())) {
            return false;
        }

        // 3. 쿠폰 적용 대상 체크
        if (!isTargetMatched(coupon, svo)) {
            return false;
        }

        // 4. 제외 쿠폰 체크
        if (isExcludedCoupon(coupon, svo, excludeCoupons)) {
            return false;
        }

        // 5. 마진율 체크
        if (!isMarginSatisfied(coupon, svo)) {
            return false;
        }

        // 6. 소싱매체구분 체크
        if (!isSourcingMediaMatched(coupon, svo)) {
            return false;
        }

        // 7. 제휴사 체크
        return isPartnershipValid(coupon, svo);
    }

    @Override
    public boolean isMarginSatisfiedForCoupon(CouponRVO coupon, ProductSVO svo) {
        // 배송비 쿠폰은 마진율 체크 안함 (단일 상품 구매시만 노출)
        if (CodeConstants.CPN_TP_CD_30.equals(coupon.getCpnTpCd())) {
            return true;
        }

        if (svo == null || svo.getLowestPrice() == null || svo.getPrsPc() == null) {
            return false;
        }

        BigDecimal discountAmount = calculateCouponDiscountAmount(coupon, svo.getLowestPrice());
        BigDecimal priceAfterDiscount = svo.getLowestPrice().subtract(discountAmount);

        // 할인 후 가격이 0 이하이면 불가
        if (priceAfterDiscount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        // 마진율 계산: (할인후가격 - 매입가) / 할인후가격 * 100
        BigDecimal margin = priceAfterDiscount.subtract(svo.getPrsPc())
                .multiply(new BigDecimal(100))
                .divide(priceAfterDiscount, 2, BigDecimal.ROUND_HALF_UP);

        return margin.compareTo(coupon.getStdMagnRt()) >= 0;
    }

    @Override
    public BigDecimal calculateCouponDiscountAmount(CouponRVO coupon, BigDecimal basePrice) {
        BigDecimal discountAmount = BigDecimal.ZERO;

        // 적용기준 금액 체크
        if (basePrice.subtract(coupon.getApStdAmt()).compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        if (CodeConstants.FEE_RT_AMT_TP_CD_RT.equals(coupon.getFeeRtAmntTpCd())) {
            // 정률 쿠폰
            discountAmount = basePrice.multiply(coupon.getCpnApAmt().divide(BigDecimal.valueOf(100)));

            // 최대할인금액 적용
            if (coupon.getMaxDsnAmt() != null &&
                    coupon.getMaxDsnAmt().compareTo(BigDecimal.ZERO) > 0 &&
                    discountAmount.compareTo(coupon.getMaxDsnAmt()) > 0) {
                discountAmount = coupon.getMaxDsnAmt();
            }

            // 정률 쿠폰은 1원단위 버림
            discountAmount = discountAmount.divide(BigDecimal.valueOf(10), 0, BigDecimal.ROUND_FLOOR)
                    .multiply(BigDecimal.valueOf(10));

        } else if (CodeConstants.FEE_RT_AMT_TP_CD_AMT.equals(coupon.getFeeRtAmntTpCd())) {
            // 정액 쿠폰
            discountAmount = coupon.getCpnApAmt();

            // 최대할인금액 적용
            if (coupon.getMaxDsnAmt() != null &&
                    coupon.getMaxDsnAmt().compareTo(BigDecimal.ZERO) > 0 &&
                    discountAmount.compareTo(coupon.getMaxDsnAmt()) > 0) {
                discountAmount = coupon.getMaxDsnAmt();
            }
        }

        // 할인금액이 기준가격을 초과하지 않도록
        if (discountAmount.compareTo(basePrice) > 0) {
            discountAmount = basePrice;
        }

        return discountAmount;
    }

    @Override
    public void setMaxDiscountValueForDisplay(CouponRVO coupon, BigDecimal actualDiscount, boolean marginSatisfied) {
        if (!marginSatisfied) {
            coupon.setMaxDiscountValue(BigDecimal.ZERO);
            return;
        }

        // 정렬용으로는 실제 할인금액 사용하지만,
        // maxDiscountValue에는 표시용 값 저장
        if (CodeConstants.FEE_RT_AMT_TP_CD_RT.equals(coupon.getFeeRtAmntTpCd())) {
            // 정률: 퍼센트 저장
            coupon.setMaxDiscountValue(coupon.getCpnApAmt());
        } else {
            // 정액: 실제 할인금액 저장
            coupon.setMaxDiscountValue(actualDiscount);
        }
    }

    /**
     * 쿠폰 적용 대상 체크
     */
    private boolean isTargetMatched(OrderCouponRVO coupon, ProductSVO svo) {
        String eventTrtClsfCd = coupon.getEventTrtClsfCd();
        String cpnUseTrtId = coupon.getCpnUseTrtId();

        switch (eventTrtClsfCd) {
            case CodeConstants.EVENT_TRT_CLSF_CD_10: // 상품
                return StringUtil.defaultString(svo.getPrdId(), "").equals(cpnUseTrtId);
            case CodeConstants.EVENT_TRT_CLSF_CD_20: // 상품별
                return StringUtil.defaultString(svo.getPrdClsId(), "").equals(cpnUseTrtId);
            case CodeConstants.EVENT_TRT_CLSF_CD_30: // 카테고리
                return StringUtil.defaultString(svo.getCtgrCdId(), "").contains(StringUtil.defaultString(cpnUseTrtId, "blank"));
            case CodeConstants.EVENT_TRT_CLSF_CD_40: // 브랜드
                return StringUtil.defaultString(svo.getBrndId(), "").equals(cpnUseTrtId);
            case CodeConstants.EVENT_TRT_CLSF_CD_50: // 공급업체
                return StringUtil.defaultString(svo.getDlrId(), "").equals(cpnUseTrtId);
            case CodeConstants.EVENT_TRT_CLSF_CD_60: // MD
                return StringUtil.defaultString(svo.getMdId(), "").equals(cpnUseTrtId);
            case CodeConstants.EVENT_TRT_CLSF_CD_70: // PGM (TODO: 편성프로그램ID)
                return false; // 현재 미구현
            case CodeConstants.EVENT_TRT_CLSF_CD_80: // 팩상품
                return StringUtil.defaultString(svo.getPkprdId(), "").equals(cpnUseTrtId);
            case CodeConstants.EVENT_TRT_CLSF_CD_90: // 전체
                return true;
            default:
                return false;
        }
    }

    /**
     * 제외 쿠폰 체크
     */
    private boolean isExcludedCoupon(OrderCouponRVO coupon, ProductSVO svo, List<OrderCouponRVO> excludeCoupons) {
        if (excludeCoupons == null) {
            return false;
        }

        for (OrderCouponRVO excludeCoupon : excludeCoupons) {
            if (coupon.getCpnId().equals(excludeCoupon.getCpnId()) &&
                    isTargetMatched(excludeCoupon, svo)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 마진율 체크
     */
    private boolean isMarginSatisfied(OrderCouponRVO coupon, ProductSVO svo) {
        // 배송비 쿠폰은 마진율 체크 안함
        if (CodeConstants.CPN_TP_CD_30.equals(coupon.getCpnTpCd())) {
            return false; // 배송비 쿠폰은 단일 상품 구매시만 노출
        }

        if (svo == null || svo.getLowestPrice() == null || svo.getPrsPc() == null) {
            return false;
        }

        BigDecimal discountAmount = calculateDiscountAmount(coupon, svo.getLowestPrice());
        BigDecimal priceAfterDiscount = svo.getLowestPrice().subtract(discountAmount);

        // 할인 후 가격이 0 이하이면 불가
        if (priceAfterDiscount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        // 마진율 계산: (할인후가격 - 매입가) / 할인후가격 * 100
        BigDecimal margin = priceAfterDiscount.subtract(svo.getPrsPc())
                .multiply(new BigDecimal(100))
                .divide(priceAfterDiscount, 2, BigDecimal.ROUND_HALF_UP);

        return margin.compareTo(coupon.getStdMagnRt()) >= 0;
    }

    /**
     * 소싱매체구분 체크
     */
    private boolean isSourcingMediaMatched(OrderCouponRVO coupon, ProductSVO svo) {
        return "00".equals(svo.getSrcngMdaTpCd()) ||
                "00".equals(coupon.getSrcngMdaTpCd()) ||
                StringUtil.defaultString(svo.getSrcngMdaTpCd(), "").equals(coupon.getSrcngMdaTpCd());
    }

    /**
     * 제휴사 체크
     */
    private boolean isPartnershipValid(OrderCouponRVO coupon, ProductSVO svo) {
        // 전채널 쿠폰이 아니고 제휴사가 맞지 않는 경우
        if (CodeConstants.YN_N.equals(coupon.getWhlAllChnlYn()) &&
                !StringUtils.defaultIfBlank(coupon.getAllCoId(), "blank").contains(StringUtils.defaultIfBlank(svo.getAllCoId(), "empty"))) {
            return false;
        }

        // 혼합상품 특별 제외 처리
        if ("20".equals(svo.getPrdSpTpCd()) &&
                "000007,000004".contains(StringUtils.defaultIfBlank(svo.getAllCoId(), "")) &&
                (StringUtils.defaultIfBlank(coupon.getAllCoId(), "blank").contains("000007") ||
                        StringUtils.defaultIfBlank(coupon.getAllCoId(), "blank").contains("000004"))) {
            return false;
        }

        return true;
    }

}
