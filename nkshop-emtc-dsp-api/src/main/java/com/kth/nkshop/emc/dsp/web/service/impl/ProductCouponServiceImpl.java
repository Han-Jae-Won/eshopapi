package com.kth.nkshop.emc.dsp.web.service.impl;

import com.kth.nkshop.emc.common.util.DisplayWebUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.dsp.web.service.ProductCouponService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.CouponBenefitSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.maxBy;
import static java.util.stream.Collectors.toList;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductCouponServiceImpl implements ProductCouponService {

    private final RestUtil restUtil;
    @Value("${api.dsp.url}")
    private String dspApiUrl;

    private final ProductPromotionServiceImpl productPromotionService;

    @Override
    public PromotionResponse getApplyPromotionList(CouponBenefitSVO request) {
        PromotionResponse promotion = new PromotionResponse();

        PromotionTargetSVO svo = new PromotionTargetSVO();
        svo.setPrdId(request.getProductModel().getPrdId());
        svo.setCstId(request.getSvo().getCstId());
        svo.setAllCoId(request.getSvo().getAllCoId());
        svo.setSlMdaTpCd(request.getSvo().getSlMdaTpCd());
        svo.setOrdMdaTpCd(request.getSvo().getOrdMdaTpCd());
        svo.setDeviceType(request.getSvo().getDeviceType());
        svo.setMdaCd(request.getSvo().getMdaCd());
        svo.setCstGdTpCd(request.getSvo().getCstGdTpCd());
        svo.setPayboocYn(request.getPayboocYn());

        try {
            ParameterizedTypeReference<RestResponse<PromotionResponse>> typeRef =
                    new ParameterizedTypeReference<RestResponse<PromotionResponse>>() {};

            RestResponse<PromotionResponse> promotionResponse = restUtil.sendPOSTRestFul(
                    dspApiUrl + "/promotion/product/getPromotion",
                    svo,
                    typeRef,
                    restUtil.getHeader()
            );

            if (promotionResponse != null) {
                promotion = promotionResponse.getData();
            }
        } catch (Exception e) {
            log.error("getApplyPromotionList error: {}", e.getMessage());
        }

        List<CouponRVO> finalCouponList = new ArrayList<>();

        // 일반 쿠폰과 제휴사 쿠폰 분리
        separateAndSetCouponsByType(promotion);

        // 일반 쿠폰 처리
        addRegularCoupons(promotion, finalCouponList);

        // 제휴사 쿠폰 처리
        addPartnerCoupons(promotion, finalCouponList);

        // 최종 쿠폰 리스트 정렬 및 설정
        setFinalCouponList(promotion, finalCouponList, request.getSvo());

        return promotion;
    }

    private void separateAndSetCouponsByType(PromotionResponse promotion) {
        List<CouponRVO> downloadCouponList = promotion.getDownloadCouponList();
        if (CollectionUtils.isEmpty(downloadCouponList)) {
            return;
        }

        List<CouponRVO> partnerCouponList = downloadCouponList.stream()
                .filter(coupon -> StringUtil.isNotEmpty(coupon.getAllCoId()))
                .collect(toList());

        promotion.setDownloadAllCoCouponList(partnerCouponList);
    }

    private void addRegularCoupons(PromotionResponse promotion, List<CouponRVO> finalCouponList) {
        List<CouponRVO> downloadCouponList = promotion.getDownloadCouponList();
        if (CollectionUtils.isEmpty(downloadCouponList)) {
            return;
        }

        List<CouponRVO> regularCouponList = downloadCouponList.stream()
                .filter(coupon -> StringUtil.isEmpty(coupon.getAllCoId()))
                .filter(this::isCouponUsable)
                .collect(toList());

        if (!CollectionUtils.isEmpty(regularCouponList)) {
            finalCouponList.addAll(regularCouponList);
        }
    }

    private void addPartnerCoupons(PromotionResponse promotion, List<CouponRVO> finalCouponList) {
        List<CouponRVO> partnerCouponList = promotion.getDownloadAllCoCouponList();
        if (CollectionUtils.isEmpty(partnerCouponList)) {
            return;
        }

        // 제휴사별 쿠폰 개수 설정
        Map<String, List<CouponRVO>> couponsByEventId = groupCouponsByEventId(partnerCouponList);

        if (CollectionUtils.isEmpty(couponsByEventId.values())) {
            return;
        }

        // 각 이벤트별 최고 할인 쿠폰 선택
        List<CouponRVO> bestPartnerCouponList = selectBestCouponsByEvent(couponsByEventId);

        finalCouponList.addAll(bestPartnerCouponList);

        // 제휴사 쿠폰 이미지 설정
        DisplayWebUtil.setAllCoIdImgClass(bestPartnerCouponList);
    }

    private Map<String, List<CouponRVO>> groupCouponsByEventId(List<CouponRVO> partnerCouponList) {
        return partnerCouponList.stream()
                .filter(this::isCouponUsable)
                .collect(groupingBy(CouponRVO::getIntgEventId, LinkedHashMap::new,
                        collectingAndThen(toList(), this::setCouponCountForGroup)));
    }

    private List<CouponRVO> setCouponCountForGroup(List<CouponRVO> couponGroup) {
        int groupSize = couponGroup.size();
        return couponGroup.stream()
                .peek(coupon -> coupon.setAllCoIdCpnCnt(groupSize))
                .collect(toList());
    }

    private List<CouponRVO> selectBestCouponsByEvent(Map<String, List<CouponRVO>> couponsByEventId) {
        return couponsByEventId.values().stream()
                .flatMap(List::stream)
                .collect(groupingBy(CouponRVO::getIntgEventId,
                        maxBy(Comparator.comparing(CouponRVO::getCpnApAmt))))
                .entrySet()
                .stream()
                .map(entry -> entry.getValue().get())
                .collect(toList());
    }

    private void setFinalCouponList(PromotionResponse promotion, List<CouponRVO> finalCouponList, ProductSVO calculationSvo) {
        if (promotion == null || finalCouponList == null || calculationSvo == null) {
            return;
        }

        if (finalCouponList.isEmpty()) {
            return;
        }

        Map<CouponRVO, BigDecimal> actualDiscountMap = new HashMap<>();
        BigDecimal lowestPrice = calculationSvo.getLowestPrice();

        for (CouponRVO coupon : finalCouponList) {
            if (coupon == null) {
                continue;
            }

            BigDecimal actualDiscount = productPromotionService.calculateCouponDiscountAmount(coupon, lowestPrice);
            if (actualDiscount != null) {
                actualDiscountMap.put(coupon, actualDiscount);
            }
        }

        finalCouponList.sort((c1, c2) -> {
            if (c1 == null && c2 == null) return 0;
            if (c1 == null) return 1;
            if (c2 == null) return -1;
            return compareByPartnerCouponPriority(c1, c2, actualDiscountMap);
        });

        promotion.setDownloadCouponList(finalCouponList);

        List<CouponRVO> allCoCouponList = finalCouponList.stream()
            .filter(Objects::nonNull) // null 쿠폰 필터링
            .filter(cpn -> {
                String allCoId = cpn.getAllCoId();
                return StringUtil.isNotEmpty(allCoId);
            })
            .collect(Collectors.toList());

        promotion.setDownloadAllCoCouponList(allCoCouponList);
    }

    private int compareByPartnerCouponPriority(CouponRVO coupon1, CouponRVO coupon2, Map<CouponRVO, BigDecimal> actualDiscountMap) {
        // 1. 제휴 쿠폰 우선
        boolean isAlliance1 = !StringUtil.isEmpty(coupon1.getAllCoId());
        boolean isAlliance2 = !StringUtil.isEmpty(coupon2.getAllCoId());

        if (isAlliance1 != isAlliance2) {
            return isAlliance1 ? -1 : 1;
        }

        // 2. 같은 그룹 내에서 할인금액 큰 순으로 정렬
        BigDecimal actualDiscount1 = actualDiscountMap.get(coupon1);
        BigDecimal actualDiscount2 = actualDiscountMap.get(coupon2);

        if (actualDiscount1 == null && actualDiscount2 == null) {
            return 0;
        } else if (actualDiscount1 == null) {
            return 1;
        } else if (actualDiscount2 == null) {
            return -1;
        }

        int discountComparison = actualDiscount2.compareTo(actualDiscount1);
        if (discountComparison != 0) {
            return discountComparison;
        }

        // 3. 할인금액이 같으면 종료일시 임박한 순
        Date eventClDtm1 = coupon1.getIntgEventClDtm();
        Date eventClDtm2 = coupon2.getIntgEventClDtm();

        if (eventClDtm1 == null && eventClDtm2 == null) {
            return 0;
        } else if (eventClDtm1 == null) {
            return 1;
        } else if (eventClDtm2 == null) {
            return -1;
        }

        return eventClDtm1.compareTo(eventClDtm2);
    }

    /**
     * 쿠폰의 사용기간 유효성을 검증하는 메서드
     * @param coupon 검증할 쿠폰
     * @return 현재 시점에서 사용 가능한 쿠폰인지 여부
     */
    private boolean isCouponUsable(CouponRVO coupon) {
        Date now = new Date();
        // 사용 가능 종료 일시 체크
        return coupon.getOrgCpnUsePssClDtm() == null || !now.after(coupon.getOrgCpnUsePssClDtm());
    }
}
