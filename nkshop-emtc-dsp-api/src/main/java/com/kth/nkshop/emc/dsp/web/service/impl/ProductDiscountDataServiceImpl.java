package com.kth.nkshop.emc.dsp.web.service.impl;

import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.dsp.web.service.ProductDiscountDataService;
import com.kth.nkshop.emc.dsp.web.service.ProductPromotionService;
import com.kth.nkshop.emtc.domain.dsp.product.DiscountSelectionResult;
import com.kth.nkshop.emtc.domain.dsp.product.PointApplicationResult;
import com.kth.nkshop.emtc.domain.dsp.product.PointSelectionInfo;
import com.kth.nkshop.emtc.domain.dsp.product.PriceCalculationResult;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDiscountDataParams;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.product.SelectableCardDiscountInfo;
import com.kth.nkshop.emtc.domain.dsp.product.SelectableCouponInfo;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderCouponRVO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductDiscountDataServiceImpl implements ProductDiscountDataService {

    private final ProductPromotionService productPromotionService;

    @Override
    public DiscountSelectionResult createDiscountSelectionData(ProductDiscountDataParams params) {
        DiscountSelectionResult result = new DiscountSelectionResult();
        // 1. 기본 가격 정보 설정
        setBasicPriceInfo(result, params.getProductModel());

        // 2-1. 쿠폰 원본 데이터 저장 (필터링 전 전체 목록)
        setOriginalCouponData(result, params.getCpnInfo());

        // 2-2. 적용 가능한 쿠폰 목록 생성
        BigDecimal couponDiscount = setCouponSelectionData(result, params.getCpnInfo(), params.getSvo());

        // 3. 적립금 선택 정보 설정
        BigDecimal pointDiscount = setPointSelectionData(result, params.getUserPointAmount(), params.isInnerCircle(), couponDiscount, params.isPointUsable());

        // 4. 청구할인 선택 정보 설정
        setCardDiscountSelectionData(result, params.getCardDiscountList(), pointDiscount, params.getPayboocMoneyPayYn());

        // 5. 최적 조합으로 최종 가격 계산
        calculateOptimalPricing(result);

        return result;
    }

    /**
     * 기본 가격 정보 설정
     */
    private void setBasicPriceInfo(DiscountSelectionResult result, ProductWithRelevantInfoRVO productModel) {
        result.setOriginalPrice(productModel.getOriginalPrice());
        result.setBasicDiscountRate(productModel.getDiscountRate());
        result.setLowestPrice(productModel.getLowestPrice());
    }

    /**
     * 원본 쿠폰 데이터 저장 (필터링 전 전체 목록)
     */
    private void setOriginalCouponData(DiscountSelectionResult result, ProductWithRelevantInfoRVO cpnInfo) {

        if (cpnInfo == null || cpnInfo.getMyCouponList() == null || cpnInfo.getMyCouponList().isEmpty()) {
            result.setOriginalNormalCoupons(new ArrayList<>());
            result.setOriginalDuplicateCoupons(new ArrayList<>());
            result.setExcludeCoupons(new ArrayList<>());
            return;
        }

        // 타입별로 분류 (필터링 하지 않고 원본 그대로)
        List<OrderCouponRVO> originalNormal = cpnInfo.getMyCouponList().stream()
                .filter(coupon -> CodeConstants.CPN_TP_CD_10.equals(coupon.getCpnTpCd()))
                .collect(Collectors.toList());

        List<OrderCouponRVO> originalDuplicate = cpnInfo.getMyCouponList().stream()
                .filter(coupon -> CodeConstants.CPN_TP_CD_20.equals(coupon.getCpnTpCd()))
                .collect(Collectors.toList());

        result.setOriginalNormalCoupons(originalNormal);
        result.setOriginalDuplicateCoupons(originalDuplicate);
        result.setExcludeCoupons(cpnInfo.getRmvCouponList() != null ? cpnInfo.getRmvCouponList() : new ArrayList<>());
    }

    /**
     * 쿠폰 선택 데이터 설정
     */
    private BigDecimal setCouponSelectionData(DiscountSelectionResult result,
                                              ProductWithRelevantInfoRVO cpnInfo,
                                              ProductSVO svo) {

        if (cpnInfo == null
            || cpnInfo.getPromoCouponList() == null
            || cpnInfo.getPromoCouponList().isEmpty()) {
            result.setAvailableNormalCoupons(new ArrayList<>());
            result.setAvailableDuplicateCoupons(new ArrayList<>());
            return svo.getLowestPrice();
        }

        // 적용 가능한 쿠폰들을 타입별로 분류
        List<OrderCouponRVO> normalCoupons = filterCouponsByType(cpnInfo.getPromoCouponList(), CodeConstants.CPN_TP_CD_10);
        List<OrderCouponRVO> duplicateCoupons = filterCouponsByType(cpnInfo.getPromoCouponList(), CodeConstants.CPN_TP_CD_20);

        // 적용 가능한 쿠폰만 필터링
        List<OrderCouponRVO> applicableNormalCoupons = filterApplicableCoupons(normalCoupons, svo, cpnInfo.getRmvCouponList());
        List<OrderCouponRVO> applicableDuplicateCoupons = filterApplicableCoupons(duplicateCoupons, svo, cpnInfo.getRmvCouponList());

        // 1. 일반쿠폰 할인금액 계산 및 추천 쿠폰 설정
        List<SelectableCouponInfo> normalCouponInfos = convertToSelectableCouponInfoList(applicableNormalCoupons, svo.getLowestPrice());

        // 일반쿠폰 정렬 및 추천 설정
        normalCouponInfos.sort(Comparator.comparing(SelectableCouponInfo::getExpectedDiscountAmount).reversed());
        BigDecimal maxNormalDiscount = BigDecimal.ZERO;
        if (!normalCouponInfos.isEmpty()) {
            normalCouponInfos.get(0).setRecommended(true);
            maxNormalDiscount = normalCouponInfos.get(0).getExpectedDiscountAmount();
        }

        // 2. 중복쿠폰 할인금액 계산 및 추천 쿠폰 설정
        BigDecimal priceAfterNormalCoupon = svo.getLowestPrice().subtract(maxNormalDiscount);
        if (priceAfterNormalCoupon.compareTo(BigDecimal.ZERO) < 0) {
            priceAfterNormalCoupon = BigDecimal.ZERO;
        }

        List<SelectableCouponInfo> duplicateCouponInfos = convertToSelectableCouponInfoList(applicableDuplicateCoupons, priceAfterNormalCoupon);

        // 중복쿠폰 정렬 및 추천 설정
        duplicateCouponInfos.sort(Comparator.comparing(SelectableCouponInfo::getExpectedDiscountAmount).reversed());
        BigDecimal maxDuplicateDiscount = BigDecimal.ZERO;
        if (!duplicateCouponInfos.isEmpty()) {
            duplicateCouponInfos.get(0).setRecommended(true);
            maxDuplicateDiscount = duplicateCouponInfos.get(0).getExpectedDiscountAmount();
        }

        // 3. 최종 쿠폰 적용 후 가격 계산
        BigDecimal priceAfterAllCoupons = priceAfterNormalCoupon.subtract(maxDuplicateDiscount);
        if (priceAfterAllCoupons.compareTo(BigDecimal.ZERO) < 0) {
            priceAfterAllCoupons = BigDecimal.ZERO;
        }

        result.setAvailableNormalCoupons(normalCouponInfos);
        result.setAvailableDuplicateCoupons(duplicateCouponInfos);

        // 기본 선택된 쿠폰 설정 (추천 쿠폰)
        setDefaultSelectedCoupons(result);

        return priceAfterAllCoupons;
    }

    /**
     * 적립금 선택 정보 설정
     */
    private BigDecimal setPointSelectionData(DiscountSelectionResult result,
                                             BigDecimal userPointAmount,
                                             boolean innerCircle,
                                             BigDecimal basePrice,
                                             boolean isPointUsable) {

        PointSelectionInfo pointInfo = new PointSelectionInfo();

        if (!isPointUsable) {
            pointInfo.setAvailablePointAmount(BigDecimal.ZERO);
            pointInfo.setMaxUsablePointAmount(BigDecimal.ZERO);
            pointInfo.setCurrentUsageAmount(BigDecimal.ZERO);
            pointInfo.setPointUsageType("INSUFFICIENT");
            pointInfo.setPriceAfterPoint(basePrice);
            pointInfo.setUseMaxPointDefault(false);

            result.setPointInfo(pointInfo);
            return basePrice;
        }

        pointInfo.setAvailablePointAmount(userPointAmount);

        PointApplicationResult pointResult = productPromotionService.calculatePointUsage(basePrice, userPointAmount, innerCircle);

        pointInfo.setMaxUsablePointAmount(pointResult.getMaxUsablePointAmount());
        pointInfo.setCurrentUsageAmount(pointResult.getRecommendedPointAmount());
        pointInfo.setPointUsageType(pointResult.getPointUsageType());
        pointInfo.setPriceAfterPoint(pointResult.getPriceAfterPoint());

        // 적립금 최대 사용 체크박스 기본값 설정
        boolean useMaxPointDefault = pointResult.getMaxUsablePointAmount().compareTo(BigDecimal.ZERO) > 0;
        pointInfo.setUseMaxPointDefault(useMaxPointDefault);

        result.setPointInfo(pointInfo);

        return pointResult.getPriceAfterPoint();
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
            if (productPromotionService.isCouponApplicable(coupon, svo, excludeCoupons)) {
                applicableCoupons.add(coupon);
            }
        }

        return applicableCoupons;
    }

    /**
     * OrderCouponRVO를 SelectableCouponInfo로 변환
     */
    private List<SelectableCouponInfo> convertToSelectableCouponInfoList(List<OrderCouponRVO> coupons,
                                                                         BigDecimal basePrice) {

        List<SelectableCouponInfo> result = new ArrayList<>();

        for (OrderCouponRVO coupon : coupons) {
            SelectableCouponInfo info = convertToSelectableCouponInfo(coupon, basePrice);

            // 예상 할인금액 계산
            BigDecimal expectedDiscount = calculateCouponDiscountAmount(coupon, basePrice);
            info.setExpectedDiscountAmount(expectedDiscount);

            result.add(info);
        }

        return result;
    }


    /**
     * 쿠폰 할인금액 계산
     */
    public BigDecimal calculateCouponDiscountAmount(OrderCouponRVO coupon, BigDecimal basePrice) {

        // 적용기준금액 체크
        if (basePrice.subtract(coupon.getApStdAmt()).compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal discountAmount = BigDecimal.ZERO;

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
     * 기본 선택된 쿠폰 설정
     */
    private void setDefaultSelectedCoupons(DiscountSelectionResult result) {

        // 일반쿠폰 중 추천 쿠폰 선택
        result.getAvailableNormalCoupons().stream()
                .filter(SelectableCouponInfo::isRecommended)
                .findFirst()
                .ifPresent(coupon -> result.setSelectedNormalCouponId(coupon.getIntgEventId() + "_" + coupon.getCpnId() + "_" + coupon.getCpnIseSeq()));

        // 중복쿠폰 중 추천 쿠폰 선택
        result.getAvailableDuplicateCoupons().stream()
                .filter(SelectableCouponInfo::isRecommended)
                .findFirst()
                .ifPresent(coupon -> result.setSelectedDuplicateCouponId(coupon.getIntgEventId() + "_" + coupon.getCpnId() + "_" + coupon.getCpnIseSeq()));
    }

    /**
     * 청구할인 선택 정보 설정
     */
    private void setCardDiscountSelectionData(DiscountSelectionResult result,
                                              List<CardRVO> cardDiscountList,
                                              BigDecimal basePrice,
                                              String payboocMoneyPayYn) {

        List<SelectableCardDiscountInfo> cardDiscountInfos = new ArrayList<>();

        // 페이북머니 결제인 경우 청구할인 불가
        if (CodeConstants.YN_Y.equals(payboocMoneyPayYn) ||
                CollectionUtils.isEmpty(cardDiscountList)) {
            result.setAvailableCardDiscounts(cardDiscountInfos);
            return;
        }

        // 원본 카드 청구 할인 목록 저장
        result.setOriginalCardDiscounts(cardDiscountList);

        // 적용 가능한 청구할인만 필터링하고 SelectableCardDiscountInfo로 변환
        for (CardRVO cardDiscount : cardDiscountList) {

            // 적용기준금액 체크
            if (basePrice.compareTo(cardDiscount.getApStdAmt()) < 0) {
                continue;
            }

            // 할인율 체크
            if (cardDiscount.getOfrAmt().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            SelectableCardDiscountInfo info = new SelectableCardDiscountInfo();
            info.setIntgEventId(cardDiscount.getIntgEventId());
            info.setCardCoNm(cardDiscount.getCardCoNm());
            info.setIntgEventNm(cardDiscount.getIntgEventNm());
            info.setOfrAmt(cardDiscount.getOfrAmt());
            info.setFeeRtAmntTpCd(cardDiscount.getFeeRtAmntTpCd());
            info.setApStdAmt(cardDiscount.getApStdAmt());
            info.setMaxDsnAmt(cardDiscount.getMaxDsnAmt());

            // 예상 할인금액 계산
            BigDecimal expectedDiscount = calculateCardDiscountAmount(cardDiscount, basePrice);
            info.setExpectedDiscountAmount(expectedDiscount);

            cardDiscountInfos.add(info);
        }

        // 할인금액 큰 순으로 정렬
        cardDiscountInfos.sort(Comparator.comparing(SelectableCardDiscountInfo::getExpectedDiscountAmount).reversed());

        // 첫 번째 청구할인(최대 할인)을 추천으로 설정하고 기본 선택
        if (!cardDiscountInfos.isEmpty()) {
            SelectableCardDiscountInfo recommendedCard = cardDiscountInfos.get(0);
            recommendedCard.setRecommended(true);
            result.setSelectedCardDiscountId(recommendedCard.getIntgEventId());
        }

        result.setAvailableCardDiscounts(cardDiscountInfos);
    }

    /**
     * 최적 조합으로 최종 가격 계산
     */
    private void calculateOptimalPricing(DiscountSelectionResult result) {

        PriceCalculationResult priceResult = new PriceCalculationResult();

        // 기본 가격 정보
        priceResult.setOriginalPrice(result.getOriginalPrice());
        priceResult.setLowestPrice(result.getLowestPrice());
        priceResult.setBasicDiscountRate(result.getBasicDiscountRate());

        BigDecimal currentPrice = result.getLowestPrice();

        // 1. 쿠폰 할인 적용
        BigDecimal normalCouponDiscount = BigDecimal.ZERO;
        BigDecimal duplicateCouponDiscount = BigDecimal.ZERO;

        // 일반쿠폰 적용
        if (result.getSelectedNormalCouponId() != null) {
            SelectableCouponInfo selectedNormal = findCouponById(result.getAvailableNormalCoupons(), result.getSelectedNormalCouponId());
            if (selectedNormal != null) {
                normalCouponDiscount = selectedNormal.getExpectedDiscountAmount();
                currentPrice = currentPrice.subtract(normalCouponDiscount);
            }
        }

        // 중복쿠폰 적용 (일반쿠폰 적용 후 가격 기준으로 재계산)
        if (result.getSelectedDuplicateCouponId() != null) {
            SelectableCouponInfo selectedDuplicate = findCouponById(result.getAvailableDuplicateCoupons(), result.getSelectedDuplicateCouponId());
            if (selectedDuplicate != null) {
                OrderCouponRVO duplicateCouponRVO = convertToOrderCouponRVO(selectedDuplicate);
                duplicateCouponDiscount = calculateCouponDiscountAmount(duplicateCouponRVO, currentPrice);
                currentPrice = currentPrice.subtract(duplicateCouponDiscount);
            }
        }

        priceResult.setNormalCouponDiscount(normalCouponDiscount);
        priceResult.setDuplicateCouponDiscount(duplicateCouponDiscount);
        priceResult.setTotalCouponDiscount(normalCouponDiscount.add(duplicateCouponDiscount));
        priceResult.setPriceAfterCoupon(currentPrice);

        // 2. 적립금 적용
        BigDecimal pointUsageAmount = BigDecimal.ZERO;
        if (result.getPointInfo() != null && result.getPointInfo().isUseMaxPointDefault()) {
            // 적립금 최대 사용시 - 쿠폰 적용 후 가격 기준으로 재계산
            PointApplicationResult pointResult = productPromotionService.calculatePointUsage(
                    currentPrice,
                    result.getPointInfo().getAvailablePointAmount(),
                    "INNER_CIRCLE".equals(result.getPointInfo().getPointUsageType())
            );
            pointUsageAmount = pointResult.getRecommendedPointAmount();
            currentPrice = currentPrice.subtract(pointUsageAmount);
        }

        priceResult.setPointUsageAmount(pointUsageAmount);
        priceResult.setPriceAfterPoint(currentPrice);

        // 3. 청구할인 적용 (적립금 적용 후 가격 기준으로 재계산)
        BigDecimal cardDiscountAmount = BigDecimal.ZERO;
        if (result.getSelectedCardDiscountId() != null) {
            SelectableCardDiscountInfo selectedCard = findCardDiscountById(result.getAvailableCardDiscounts(), result.getSelectedCardDiscountId());
            if (selectedCard != null) {
                CardRVO cardRVO = convertToCardRVO(selectedCard);
                cardDiscountAmount = calculateCardDiscountAmount(cardRVO, currentPrice);
                currentPrice = currentPrice.subtract(cardDiscountAmount);
            }
        }

        priceResult.setCardDiscountAmount(cardDiscountAmount);
        priceResult.setFinalPrice(currentPrice);

        // 4. 총 할인 금액 및 할인율 계산
        BigDecimal totalDiscountAmount = normalCouponDiscount.add(duplicateCouponDiscount)
                .add(pointUsageAmount).add(cardDiscountAmount);
        priceResult.setTotalDiscountAmount(totalDiscountAmount);

        Integer totalDiscountRate = calculateTotalDiscountRate(
                result.getOriginalPrice(), currentPrice);
        priceResult.setTotalDiscountRate(totalDiscountRate);

        result.setFinalResult(priceResult);
    }

    /**
     * 청구할인 금액 계산 (소수점 0자리 버림으로 통일)
     */
    public BigDecimal calculateCardDiscountAmount(CardRVO cardDiscount, BigDecimal basePrice) {
        BigDecimal discountAmount = BigDecimal.ZERO;

        if (CodeConstants.FEE_RT_AMT_TP_CD_RT.equals(cardDiscount.getFeeRtAmntTpCd())) {
            // 정률 할인 - 소수점 0자리, 버림 처리로 통일
            discountAmount = basePrice.multiply(cardDiscount.getOfrAmt())
                    .divide(new BigDecimal(100), 0, BigDecimal.ROUND_DOWN);
        } else {
            // 정액 할인
            discountAmount = cardDiscount.getOfrAmt();
        }

        // 최대할인금액 제한 적용
        if (cardDiscount.getMaxDsnAmt() != null &&
                cardDiscount.getMaxDsnAmt().compareTo(BigDecimal.ZERO) > 0 &&
                discountAmount.compareTo(cardDiscount.getMaxDsnAmt()) > 0) {
            discountAmount = cardDiscount.getMaxDsnAmt();
        }

        return discountAmount;
    }

    /**
     * 쿠폰 ID로 쿠폰 정보 찾기
     */
    private SelectableCouponInfo findCouponById(List<SelectableCouponInfo> coupons, String couponId) {
        return coupons.stream()
                .filter(coupon -> (coupon.getIntgEventId() + "_" + coupon.getCpnId() + "_" + coupon.getCpnIseSeq()).equals(couponId))
                .findFirst()
                .orElse(null);
    }

    /**
     * 청구할인 ID로 청구할인 정보 찾기
     */
    private SelectableCardDiscountInfo findCardDiscountById(List<SelectableCardDiscountInfo> cardDiscounts, String cardDiscountId) {
        return cardDiscounts.stream()
                .filter(cardDiscount -> cardDiscount.getIntgEventId().equals(cardDiscountId))
                .findFirst()
                .orElse(null);
    }

    /**
     * 할인율 계산 (소수점 버림)
     */
    private Integer calculateDiscountRate(BigDecimal originalPrice, BigDecimal discountedPrice) {
        if (originalPrice == null || discountedPrice == null ||
                originalPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }

        BigDecimal discountAmount = originalPrice.subtract(discountedPrice);
        BigDecimal discountRate = discountAmount.multiply(new BigDecimal(100))
                .divide(originalPrice, 2, BigDecimal.ROUND_HALF_UP);

        return discountRate.setScale(0, BigDecimal.ROUND_HALF_UP).intValue();
    }

    /**
     * 기본 할인율 계산 (원가 대비 최저가)
     */
    public Integer calculateBasicDiscountRate(BigDecimal originalPrice, BigDecimal lowestPrice) {
        return calculateDiscountRate(originalPrice, lowestPrice);
    }

    /**
     * 총 할인율 계산 (원가 대비 최종가)
     */
    public Integer calculateTotalDiscountRate(BigDecimal originalPrice, BigDecimal finalPrice) {
        return calculateDiscountRate(originalPrice, finalPrice);
    }

    @Override
    public SelectableCouponInfo convertToSelectableCouponInfo(OrderCouponRVO coupon, BigDecimal basePrice) {
        SelectableCouponInfo info = new SelectableCouponInfo();

        info.setCpnId(coupon.getCpnId());
        info.setCpnIseSeq(coupon.getCpnIseSeq());
        info.setIntgEventId(coupon.getIntgEventId());
        info.setCpnNm(coupon.getCpnNm());
        info.setCpnTpCd(coupon.getCpnTpCd());
        info.setOfrAmt(coupon.getOfrAmt());
        info.setFeeRtAmntTpCd(coupon.getFeeRtAmntTpCd());
        info.setMaxDsnAmt(coupon.getMaxDsnAmt());
        info.setApStdAmt(coupon.getApStdAmt());
        info.setUsePssClDtm(coupon.getUsePssClDtm());

        // 예상 할인금액 계산
        BigDecimal expectedDiscount = calculateCouponDiscountAmount(coupon, basePrice);
        info.setExpectedDiscountAmount(expectedDiscount);

        return info;
    }

    /**
     * SelectableCouponInfo를 OrderCouponRVO로 변환
     */
    private OrderCouponRVO convertToOrderCouponRVO(SelectableCouponInfo couponInfo) {
        OrderCouponRVO coupon = new OrderCouponRVO();
        coupon.setIntgEventId(couponInfo.getIntgEventId());
        coupon.setCpnId(couponInfo.getCpnId());
        coupon.setCpnIseSeq(couponInfo.getCpnIseSeq());
        coupon.setOfrAmt(couponInfo.getOfrAmt());
        coupon.setFeeRtAmntTpCd(couponInfo.getFeeRtAmntTpCd());
        coupon.setMaxDsnAmt(couponInfo.getMaxDsnAmt());
        coupon.setApStdAmt(couponInfo.getApStdAmt());
        return coupon;
    }

    /**
     * SelectableCardDiscountInfo를 CardRVO로 변환
     */
    private CardRVO convertToCardRVO(SelectableCardDiscountInfo cardInfo) {
        CardRVO card = new CardRVO();
        card.setIntgEventId(cardInfo.getIntgEventId());
        card.setOfrAmt(cardInfo.getOfrAmt());
        card.setFeeRtAmntTpCd(cardInfo.getFeeRtAmntTpCd());
        card.setMaxDsnAmt(cardInfo.getMaxDsnAmt());
        card.setApStdAmt(cardInfo.getApStdAmt());
        return card;
    }

}
