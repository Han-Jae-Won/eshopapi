package com.kth.nkshop.emc.dsp.web.service.impl;

import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.dsp.web.service.ProductDiscountDataService;
import com.kth.nkshop.emc.dsp.web.service.ProductPromotionService;
import com.kth.nkshop.emc.dsp.web.service.UserSelectionDiscountService;
import com.kth.nkshop.emtc.domain.dsp.product.DiscountSelectionResult;
import com.kth.nkshop.emtc.domain.dsp.product.PointApplicationResult;
import com.kth.nkshop.emtc.domain.dsp.product.PointSelectionInfo;
import com.kth.nkshop.emtc.domain.dsp.product.PriceCalculationResult;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.SelectableCardDiscountInfo;
import com.kth.nkshop.emtc.domain.dsp.product.SelectableCouponInfo;
import com.kth.nkshop.emtc.domain.dsp.product.UserDiscountSelectionRequest;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderCouponRVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserSelectionDiscountServiceImpl implements UserSelectionDiscountService {
    private final ProductPromotionService productPromotionService;
    private final ProductDiscountDataService productDiscountDataService;

    @Override
    public DiscountSelectionResult calculateDiscountByUserSelection(UserDiscountSelectionRequest request) {

        DiscountSelectionResult result = new DiscountSelectionResult();

        // 1. 기본 가격 정보 설정
        result.setOriginalPrice(request.getOriginalPrice());
        result.setLowestPrice(request.getLowestPrice());
        result.setBasicDiscountRate(productDiscountDataService.calculateBasicDiscountRate(
                request.getOriginalPrice(), request.getLowestPrice()));

        // 2. 원본 데이터 설정
        result.setOriginalNormalCoupons(request.getOriginalNormalCoupons());
        result.setOriginalDuplicateCoupons(request.getOriginalDuplicateCoupons());
        result.setExcludeCoupons(request.getExcludeCoupons());
        result.setOriginalCardDiscounts(request.getOriginalCardDiscounts());

        // 3. 사용자 선택에 따른 단계별 계산 및 동적 필터링
        BigDecimal currentPrice = request.getLowestPrice();
        BigDecimal normalCouponDiscount = BigDecimal.ZERO;
        BigDecimal duplicateCouponDiscount = BigDecimal.ZERO;
        BigDecimal pointUsageAmount = BigDecimal.ZERO;
        BigDecimal cardDiscountAmount = BigDecimal.ZERO;

        // 3-1. 일반쿠폰 적용 및 선택 가능한 일반쿠폰 목록 생성
        List<SelectableCouponInfo> availableNormalCoupons = createSelectableCouponListWithRecommendation(
                request.getOriginalNormalCoupons(), request, currentPrice);

        if (request.getSelectedNormalCouponId() != null) {
            OrderCouponRVO selectedNormal = findCouponFromOriginalList(
                    request.getOriginalNormalCoupons(), request.getSelectedNormalCouponId());

            if (selectedNormal != null && isCouponApplicableAtPrice(selectedNormal, request, currentPrice)) {
                normalCouponDiscount = productDiscountDataService.calculateCouponDiscountAmount(selectedNormal, currentPrice);
                currentPrice = currentPrice.subtract(normalCouponDiscount);
            } else {
                // 선택한 일반쿠폰이 적용 불가능한 경우 선택 해제
                request.setSelectedNormalCouponId(null);
            }
        }

        // 3-2. 중복쿠폰 적용 및 선택 가능한 중복쿠폰 목록 생성 (일반쿠폰 적용 후 가격 기준)
        List<SelectableCouponInfo> availableDuplicateCoupons = createSelectableCouponListWithRecommendation(
                request.getOriginalDuplicateCoupons(), request, currentPrice);

        if (request.getSelectedDuplicateCouponId() != null) {
            OrderCouponRVO selectedDuplicate = findCouponFromOriginalList(
                    request.getOriginalDuplicateCoupons(), request.getSelectedDuplicateCouponId());

            if (selectedDuplicate != null && isCouponApplicableAtPrice(selectedDuplicate, request, currentPrice)) {
                duplicateCouponDiscount = productDiscountDataService.calculateCouponDiscountAmount(selectedDuplicate, currentPrice);
                currentPrice = currentPrice.subtract(duplicateCouponDiscount);
            } else {
                // 선택한 중복쿠폰이 적용 불가능한 경우 선택 해제
                request.setSelectedDuplicateCouponId(null);
            }
        }

        // 3-3. 적립금 적용 및 적립금 정보 설정
        PointSelectionInfo pointInfo = createPointSelectionInfo(request, currentPrice);
        pointUsageAmount = pointInfo.getCurrentUsageAmount();
        currentPrice = currentPrice.subtract(pointUsageAmount);

        // 3-4. 청구할인 적용 및 선택 가능한 청구할인 목록 생성 (적립금 적용 후 가격 기준)
        List<SelectableCardDiscountInfo> availableCardDiscounts = createSelectableCardDiscountListWithRecommendation(
                request.getOriginalCardDiscounts(), currentPrice, request.getPayboocMoneyPayYn());

        if (request.getSelectedCardDiscountId() != null && CodeConstants.YN_N.equals(request.getPayboocMoneyPayYn())) {
            CardRVO selectedCard = findCardDiscountFromOriginalList(
                    request.getOriginalCardDiscounts(), request.getSelectedCardDiscountId());

            if (selectedCard != null && isCardDiscountApplicableAtPrice(selectedCard, currentPrice)) {
                cardDiscountAmount = productDiscountDataService.calculateCardDiscountAmount(selectedCard, currentPrice);
                currentPrice = currentPrice.subtract(cardDiscountAmount);
            } else {
                // 선택한 청구할인이 적용 불가능한 경우 선택 해제
                request.setSelectedCardDiscountId(null);
            }
        }

        // 5. 결과 설정
        result.setAvailableNormalCoupons(availableNormalCoupons);
        result.setAvailableDuplicateCoupons(availableDuplicateCoupons);
        result.setSelectedNormalCouponId(request.getSelectedNormalCouponId());
        result.setSelectedDuplicateCouponId(request.getSelectedDuplicateCouponId());

        result.setPointInfo(pointInfo);

        result.setAvailableCardDiscounts(availableCardDiscounts);
        result.setSelectedCardDiscountId(request.getSelectedCardDiscountId());

        // 6. 최종 가격 계산 결과 설정
        PriceCalculationResult finalResult = createPriceCalculationResult(
                request, currentPrice, normalCouponDiscount, duplicateCouponDiscount,
                pointUsageAmount, cardDiscountAmount);
        result.setFinalResult(finalResult);

        return result;
    }

    /**
     * PointSelectionInfo 생성
     */
    private PointSelectionInfo createPointSelectionInfo(UserDiscountSelectionRequest request, BigDecimal currentPrice) {

        PointApplicationResult pointResult = productPromotionService.calculatePointUsage(
                currentPrice, request.getUserPointAmount(), request.isInnerCircle());

        PointSelectionInfo pointInfo = new PointSelectionInfo();
        pointInfo.setAvailablePointAmount(request.getUserPointAmount());
        pointInfo.setMaxUsablePointAmount(pointResult.getMaxUsablePointAmount());
        pointInfo.setPointUsageType(pointResult.getPointUsageType());

        // 적립금 사용 여부에 따른 실제 사용량 계산
        boolean isPointUse = "Y".equals(request.getPointUseYn());
        BigDecimal actualUsageAmount = calculateActualPointUsage(
            request.getUserPointAmount(),
            pointResult.getMaxUsablePointAmount(),
            isPointUse
        );

        pointInfo.setCurrentUsageAmount(actualUsageAmount);
        pointInfo.setUseMaxPointDefault(isPointUse);

        return pointInfo;
    }

    private BigDecimal calculateActualPointUsage(BigDecimal userPointAmount, BigDecimal maxUsableAmount, boolean isPointUse) {
        if (!isPointUse || userPointAmount == null || userPointAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        // 보유 적립금과 사용가능 적립금 중 작은 값 사용
        return userPointAmount.min(maxUsableAmount);
    }

    /**
     * 현재 가격 기준으로 쿠폰 적용 가능 여부 체크
     */
    private boolean isCouponApplicableAtPrice(OrderCouponRVO coupon, UserDiscountSelectionRequest request, BigDecimal currentPrice) {

        // 기존 ProductSVO 사용해서 체크
        ProductSVO checkSvo = request.getOriginalProductSVO();
        if (checkSvo == null) return false;

        checkSvo.setLowestPrice(currentPrice);

        return productPromotionService.isCouponApplicable(coupon, checkSvo, request.getExcludeCoupons());
    }

    /**
     * 현재 가격 기준으로 청구할인 적용 가능 여부 체크
     */
    private boolean isCardDiscountApplicableAtPrice(CardRVO cardDiscount, BigDecimal currentPrice) {
        return currentPrice.compareTo(cardDiscount.getApStdAmt()) >= 0 &&
                cardDiscount.getOfrAmt().compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * CardDiscountRVO를 SelectableCardDiscountInfo로 변환
     */
    private SelectableCardDiscountInfo convertToSelectableCardDiscountInfo(CardRVO cardDiscount, BigDecimal basePrice) {

        SelectableCardDiscountInfo info = new SelectableCardDiscountInfo();

        info.setIntgEventId(cardDiscount.getIntgEventId());
        info.setCardCoNm(cardDiscount.getCardCoNm());
        info.setIntgEventNm(cardDiscount.getIntgEventNm());
        info.setOfrAmt(cardDiscount.getOfrAmt());
        info.setFeeRtAmntTpCd(cardDiscount.getFeeRtAmntTpCd());
        info.setApStdAmt(cardDiscount.getApStdAmt());
        info.setMaxDsnAmt(cardDiscount.getMaxDsnAmt());

        // 예상 할인금액 계산
        BigDecimal expectedDiscount = productDiscountDataService.calculateCardDiscountAmount(cardDiscount, basePrice);
        info.setExpectedDiscountAmount(expectedDiscount);

        return info;
    }

    /**
     * PriceCalculationResult 생성
     */
    private PriceCalculationResult createPriceCalculationResult(
            UserDiscountSelectionRequest request,
            BigDecimal finalPrice,
            BigDecimal normalCouponDiscount,
            BigDecimal duplicateCouponDiscount,
            BigDecimal pointUsageAmount,
            BigDecimal cardDiscountAmount) {

        PriceCalculationResult result = new PriceCalculationResult();

        result.setOriginalPrice(request.getOriginalPrice());
        result.setLowestPrice(request.getLowestPrice());
        result.setBasicDiscountRate(productDiscountDataService.calculateBasicDiscountRate(
                request.getOriginalPrice(), request.getLowestPrice()));

        result.setPriceAfterCoupon(request.getLowestPrice().subtract(normalCouponDiscount).subtract(duplicateCouponDiscount));
        result.setPriceAfterPoint(result.getPriceAfterCoupon().subtract(pointUsageAmount));
        result.setFinalPrice(finalPrice);

        result.setNormalCouponDiscount(normalCouponDiscount);
        result.setDuplicateCouponDiscount(duplicateCouponDiscount);
        result.setTotalCouponDiscount(normalCouponDiscount.add(duplicateCouponDiscount));
        result.setPointUsageAmount(pointUsageAmount);
        result.setCardDiscountAmount(cardDiscountAmount);

        BigDecimal totalDiscountAmount = normalCouponDiscount.add(duplicateCouponDiscount)
                .add(pointUsageAmount).add(cardDiscountAmount);
        result.setTotalDiscountAmount(totalDiscountAmount);

        Integer totalDiscountRate = productDiscountDataService.calculateTotalDiscountRate(
                request.getOriginalPrice(), finalPrice);
        result.setTotalDiscountRate(totalDiscountRate);

        return result;
    }


    /**
     * 원본 쿠폰 목록에서 ID로 쿠폰 찾기
     */
    private OrderCouponRVO findCouponFromOriginalList(List<OrderCouponRVO> originalCoupons, String couponId) {
        if (originalCoupons == null || couponId == null) {
            return null;
        }

        return originalCoupons.stream()
                .filter(coupon -> (coupon.getIntgEventId() + "_" + coupon.getCpnId() + "_" + coupon.getCpnIseSeq()).equals(couponId))
                .findFirst()
                .orElse(null);
    }

    /**
     * 원본 청구할인 목록에서 ID로 청구할인 찾기
     */
    private CardRVO findCardDiscountFromOriginalList(List<CardRVO> originalCardDiscounts, String cardDiscountId) {
        if (originalCardDiscounts == null || cardDiscountId == null) {
            return null;
        }

        return originalCardDiscounts.stream()
                .filter(cardDiscount -> cardDiscount.getIntgEventId().equals(cardDiscountId))
                .findFirst()
                .orElse(null);
    }

    /**
     * 선택 가능한 쿠폰 목록 생성 및 추천 설정 (할인금액 큰 순으로 정렬)
     */
    private List<SelectableCouponInfo> createSelectableCouponListWithRecommendation(
            List<OrderCouponRVO> originalCoupons,
            UserDiscountSelectionRequest request,
            BigDecimal currentPrice) {

        List<SelectableCouponInfo> selectableCoupons = new ArrayList<>();

        if (originalCoupons == null || CodeConstants.YN_Y.equals(request.getOriginalProductSVO().getPrdCpnUseImpssYn())) {
            return selectableCoupons;
        }

        for (OrderCouponRVO coupon : originalCoupons) {
            if (isCouponApplicableAtPrice(coupon, request, currentPrice)) {
                SelectableCouponInfo selectableInfo = productDiscountDataService.convertToSelectableCouponInfo(coupon, currentPrice);
                selectableCoupons.add(selectableInfo);
            }
        }

        if (selectableCoupons.isEmpty()) {
            return selectableCoupons;
        }

        // 할인금액 큰 순으로 정렬
        selectableCoupons.sort(Comparator.comparing(SelectableCouponInfo::getExpectedDiscountAmount).reversed());

        // 첫 번째 쿠폰(최대 할인)을 추천으로 설정
        if (!selectableCoupons.isEmpty()) {
            selectableCoupons.get(0).setRecommended(true);
        }

        return selectableCoupons;
    }

    /**
     * 선택 가능한 청구할인 목록 생성 및 추천 설정 (할인금액 큰 순으로 정렬)
     */
    private List<SelectableCardDiscountInfo> createSelectableCardDiscountListWithRecommendation(
            List<CardRVO> originalCardDiscounts,
            BigDecimal currentPrice,
            String payboocMoneyPayYn) {

        List<SelectableCardDiscountInfo> selectableCardDiscounts = new ArrayList<>();

        if (CodeConstants.YN_Y.equals(payboocMoneyPayYn)) {
            return selectableCardDiscounts; // 페이북머니 결제시 청구할인 불가
        }

        if (originalCardDiscounts == null) {
            return selectableCardDiscounts;
        }

        for (CardRVO cardDiscount : originalCardDiscounts) {
            if (isCardDiscountApplicableAtPrice(cardDiscount, currentPrice)) {
                SelectableCardDiscountInfo selectableInfo = convertToSelectableCardDiscountInfo(cardDiscount, currentPrice);
                selectableCardDiscounts.add(selectableInfo);
            }
        }

        // 할인금액 큰 순으로 정렬
        selectableCardDiscounts.sort(Comparator.comparing(SelectableCardDiscountInfo::getExpectedDiscountAmount).reversed());

        // 첫 번째 청구할인(최대 할인)을 추천으로 설정
        if (!selectableCardDiscounts.isEmpty()) {
            selectableCardDiscounts.get(0).setRecommended(true);
        }

        return selectableCardDiscounts;
    }
}