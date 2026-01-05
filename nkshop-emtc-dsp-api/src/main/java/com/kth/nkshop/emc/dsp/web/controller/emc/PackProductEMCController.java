package com.kth.nkshop.emc.dsp.web.controller.emc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.ImmutableMap;
import com.kth.nkshop.emc.common.controller.DefaultEMCController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.tvapp.util.Constants;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.DisplayWebUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.dsp.web.service.ProductDiscountDataService;
import com.kth.nkshop.emc.dsp.web.service.ProductPromotionService;
import com.kth.nkshop.emc.dsp.web.service.ProductService;
import com.kth.nkshop.emc.dsp.web.service.impl.DspData;
import com.kth.nkshop.emc.dsp.web.service.impl.ProductCommonPresentation;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.dsp.product.BenefitCalculationContext;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.product.DiscountSelectionResult;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackComponentBenefitRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackComponentBenefitsRequest;
import com.kth.nkshop.emtc.domain.dsp.product.PackGoodsAssessmentListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductEvalBestReviewRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductReviewSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductBestReviewRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDetailBasicRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDetailInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDiscountDataParams;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMetaRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMetaSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductReviewRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductReviewSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSearchwordDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.kth.nkshop.emc.common.util.CodeConstants.EC;
import static com.kth.nkshop.emc.common.util.CodeConstants.MC;
import static com.kth.nkshop.emc.common.util.CodeConstants.ORD_MDA_CD_MOB;
import static com.kth.nkshop.emc.common.util.CodeConstants.ORD_MDA_CD_WEB;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_61;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_65;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_N;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;
import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.maxBy;
import static java.util.stream.Collectors.toList;


@Slf4j
@RestController
@RequestMapping(value = "web/emc")
@RequiredArgsConstructor
@Api(value = "/web/emc", description = "팩상품 상세")
public class PackProductEMCController extends DefaultEMCController {

    private final ProductService productService;
    private final ProductDiscountDataService productDiscountDataService;
    private final ProductPromotionService productPromotionService;
    private final DspData dspData;
    private final MessageSource messageSource;
    private final ObjectMapper objectMapper;

    @GetMapping("/packproduct/meta/{pkprdId}")
    public RestResponse<ProductMetaRVO> packproductMeta(
            @ApiParam(value = "팩상품 ID", required = true, example = "PRD001") @PathVariable("pkprdId") String pkprdId,
            HttpServletRequest request
    ) throws RestException {

        boolean isLogin = checkLogin();
        String deviceClientMediaType = DeviceUtil.getDevice(request);
        String clientMediaType = EC.equals(deviceClientMediaType) ? EC : MC;
        boolean isEC = EC.equals(clientMediaType);
        String ordMdaTpCd = isEC ? ORD_MDA_CD_WEB : ORD_MDA_CD_MOB;
        String slMdaTpCd = isEC ? SL_MDA_TP_CD_61 : SL_MDA_TP_CD_65;

        ProductMetaSVO svo = new ProductMetaSVO();
        svo.setPrdId(pkprdId);
        svo.setOrdMdaTpCd(ordMdaTpCd);
        svo.setSlMdaTpCd(slMdaTpCd);
        svo.setPack(true);
        svo.setClientMediaType(ClientMediaType.chooseTypeByDevice(clientMediaType));

        ProductMetaRVO rvo = productService.getPackproductMetaInfo(svo, isLogin, request);

        if (rvo == null) {
            throw new RestException(Constants.PRODUCT_SALE_END, "상품 판매가 종료되었습니다. 더 좋은 상품으로 찾아뵙겠습니다.");
        }

        ProductCommonPresentation.decideImageHost(rvo.getImageList());

        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(
            value = "팩상품 조회",
            notes = "팩상품 상세 정보를 조회하는 API입니다.",
            response = RestResponse.class
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "팩상품 조회 성공", response = RestResponse.class),
            @ApiResponse(code = 500, message = "오류")
    })
    @GetMapping("/packproduct/{pkprdId:[0-9]+}")
    public RestResponse<ProductDetailBasicRVO> packproduct(HttpServletRequest request,
                                                           @ApiParam(value = "팩상품 ID", required = true, example = "PRD001") @PathVariable(required = true) String pkprdId,
                                                           @ApiParam(value = "미리보기 모드 여부", example = "false") @RequestParam(name = "preview", required = false) boolean preview) throws RestException {
        boolean isLogin = checkLogin();

        // 1. 팩상품 상세 정보 조회
        ProductDetailBasicRVO detailRVO = dspData.getPackproductDetailModel(pkprdId, request, isLogin);

        if (detailRVO == null) {
            throw new RestException(Constants.PRODUCT_SALE_END, "상품 판매가 종료되었습니다. 더 좋은 상품으로 찾아뵙겠습니다.");
        }

        if (detailRVO.getRedirectInfo() != null && detailRVO.getRedirectInfo().isNeedRedirect()) {
            return new RestResponse<>(detailRVO, HttpStatus.OK, messageSource);
        }

        // 2. prdId 설정 (팩상품 ID)
        detailRVO.setPrdId(pkprdId);

        // 3. 평점 정보 설정
        setProductEvaluationScore(detailRVO, pkprdId);

        // 4. 상품평 프로모션 정보 설정
        setGdasPromotionInfo(detailRVO, request);

        return new RestResponse<>(detailRVO, HttpStatus.OK, messageSource);
    }

    private void setProductEvaluationScore(ProductDetailBasicRVO detailRVO, String pkprdId) {
        try {
            // 팩상품 구성 상품들의 ID 목록 수집
            List<String> productIds = detailRVO.getPpm().getProductList().stream()
                    .map(ProductWithRelevantInfoRVO::getPrdId)
                    .collect(toList());

            // 평점 정보 조회
            Map<String, Object> evalScrMap = dspData.getProductEvalScr(pkprdId, productIds);
            ProductEvaluationScoreRVO evalScoreRVO = objectMapper.convertValue(evalScrMap, ProductEvaluationScoreRVO.class);
            detailRVO.setPrdEvalScrModel(evalScoreRVO);

            // 형제 상품들에 대한 평점 정보
            setBrotherEvaluationScore(detailRVO);

        } catch (Exception e) {
            log.error("상품 평점 정보 조회 중 오류 발생. pkprdId: {}", pkprdId, e);
            setDefaultEvaluationScore(detailRVO, pkprdId);
        }
    }

    private void setBrotherEvaluationScore(ProductDetailBasicRVO detailRVO) {
        ProductWithRelevantInfoRVO delegate = detailRVO.getProductModel();

        if (delegate.getBroadcastBrotherList() != null && !delegate.getBroadcastBrotherList().isEmpty()) {
            List<ProductEvaluationScoreRVO> brotherScrList = delegate.getBroadcastBrotherList().stream()
                    .map(this::getBrotherEvaluationScore)
                    .collect(toList());
            detailRVO.setBrotherScrList(brotherScrList);
        }
    }

    private ProductEvaluationScoreRVO getBrotherEvaluationScore(ProductWithRelevantInfoRVO brother) {
        try {
            Map<String, Object> broEvalScrMap = dspData.getProductEvalScr(
                    brother.getPrdId(), Collections.singletonList(brother.getPrdId()));
            return objectMapper.convertValue(broEvalScrMap, ProductEvaluationScoreRVO.class);
        } catch (Exception e) {
            log.warn("형제 상품 평점 조회 중 오류 발생. prdId: {}", brother.getPrdId(), e);
            return createDefaultEvaluationScore(brother.getPrdId());
        }
    }

    private void setDefaultEvaluationScore(ProductDetailBasicRVO detailRVO, String pkprdId) {
        ProductEvaluationScoreRVO emptyEvalScore = createDefaultEvaluationScore(pkprdId);
        detailRVO.setPrdEvalScrModel(emptyEvalScore);
    }

    private ProductEvaluationScoreRVO createDefaultEvaluationScore(String prdId) {
        ProductEvaluationScoreRVO emptyEvalScore = new ProductEvaluationScoreRVO();
        emptyEvalScore.setPrdId(prdId);
        emptyEvalScore.setGdasCunt(0);
        emptyEvalScore.setGdasSumScr(0);
        emptyEvalScore.setGdasAvgScr(0);
        emptyEvalScore.setStarScore("0");
        return emptyEvalScore;
    }

    private void setGdasPromotionInfo(ProductDetailBasicRVO detailRVO, HttpServletRequest request) {
        try {
            ProductWithRelevantInfoRVO delegate = detailRVO.getProductModel();
            EventValidationSVO evSvo = createEventValidationSVO(delegate, request);
            evSvo.setDeviceType(DeviceUtil.getDeviceDetail(request));
            List<CouponRVO> gdasPromotionList = productService.getGdasPromotionPntList2(evSvo);

            if (gdasPromotionList != null) {
                // 최대 할인 금액 계산
                BigDecimal gdasPromoMaxDsnAmt = gdasPromotionList.stream()
                        .map(CouponRVO::getMaxDsnAmt)
                        .max(BigDecimal::compareTo)
                        .orElse(BigDecimal.ZERO);

                detailRVO.setGdasPromotion(gdasPromotionList);
                detailRVO.setGdasPromoMaxDsnAmt(gdasPromoMaxDsnAmt);
            } else {
                // null인 경우 기본값 설정
                detailRVO.setGdasPromotion(new ArrayList<>());
                detailRVO.setGdasPromoMaxDsnAmt(BigDecimal.ZERO);
            }

        } catch (Exception e) {
            log.error("GDAS 프로모션 정보 조회 중 오류 발생: {}", e.getMessage());
            detailRVO.setGdasPromotion(new ArrayList<>());
            detailRVO.setGdasPromoMaxDsnAmt(BigDecimal.ZERO);
        }
    }

    private EventValidationSVO createEventValidationSVO(ProductWithRelevantInfoRVO delegate, HttpServletRequest request) {
        EventValidationSVO evSvo = new EventValidationSVO();
        evSvo.setIntgEventId(" ");
        evSvo.setDeviceType(DeviceUtil.getDeviceDetail(request));
        evSvo.setPrdId(delegate.getPrdId());
        evSvo.setFoodlike(delegate.isFoodlike());
        evSvo.setCstId(StringUtils.isNotEmpty(SessionUtil.getCstId()) ? SessionUtil.getCstId() : "");
        return evSvo;
    }

    @ApiOperation(
            value = "팩상품 리뷰 평점 그래프 조회",
            response = RestResponse.class
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "팩상품 리뷰 평점 그래프 조회 성공", response = RestResponse.class),
            @ApiResponse(code = 500, message = "오류")
    })
    @PostMapping(value = "/packproduct/packReviewScoreRatioList")
    public RestResponse<PackproductReviewSummaryRVO> packReviewScoreRatioList(@RequestParam(name = "pkprdId", required = true) String pkprdId
            , @RequestParam(name = "prdId", required = false) List<String> prdIds) throws RestException {

        checkLogin();

        PackGoodsAssessmentListSVO reviewSvo = new PackGoodsAssessmentListSVO();
        reviewSvo.setPkprdId(pkprdId);

        String prdId = Objects.nonNull(prdIds) && CollectionUtils.size(prdIds) > 0 ? prdIds.get(0) : null;
        if (StringUtil.isNotEmpty(prdId)) {
            reviewSvo.setPrdId(prdId);
        }

        List<GoodsAssessmentRVO> rvoRatioList = productService.getB2CPackEvaluationRatioScoreList(reviewSvo);
        GoodsAssessmentRVO rvoMaxRatioInfo = productService.getB2CMaxPackEvaluationScoreCnt(reviewSvo);

        PackproductReviewSummaryRVO rvo = new PackproductReviewSummaryRVO();
        rvo.setRvoRatioList(rvoRatioList);
        rvo.setRvoMaxRatioInfo(rvoMaxRatioInfo);

        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(
            value = "팩상품 리뷰 목록 조회",
            notes = "상품의 리뷰 목록을 다양한 조건으로 필터링하여 조회합니다. 페이징, 정렬, 이미지 유무, 별점 등의 조건을 지원합니다.",
            response = RestResponse.class
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "팩상품 리뷰 목록 조회 성공", response = RestResponse.class),
            @ApiResponse(code = 500, message = "오류")
    })
    @PostMapping(value = "/packproduct/packReviewList")
    public RestResponse<ProductReviewRVO> packReviewList(
            @RequestParam(name = "pkprdId") String pkprdId,
            @RequestParam(name = "prdId", required = false) List<String> prdIds,
            @RequestParam(name = "currentPage") int currentPage,
            @RequestParam(name = "sortOption") String sortOption,
            @RequestParam(name = "imgAttYn", required = false) String imgAttYn,
            @RequestParam(name = "foodlike", required = false) String foodlike) throws RestException {

        checkLogin();

        PackGoodsAssessmentListSVO reviewSvo = new PackGoodsAssessmentListSVO();
        reviewSvo.setPkprdId(pkprdId);
        reviewSvo.setDpYn(YN_Y);
        reviewSvo.setDelYn(YN_N);
        reviewSvo.setBestGdasYn(YN_N);
        reviewSvo.setSortOption(StringUtil.isEmpty(sortOption) ? "recent" : sortOption);
        reviewSvo.setImgAttYn(StringUtil.isEmpty(imgAttYn) ? YN_N : imgAttYn);

        String prdId = Objects.nonNull(prdIds) && CollectionUtils.size(prdIds) > 0 ? prdIds.get(0) : null;
        if (StringUtil.isNotEmpty(prdId)) {
            reviewSvo.setPrdId(prdId);
        }

        reviewSvo.setCurrentPage(currentPage);
        reviewSvo.setRowsPerList(10);
        reviewSvo.setRowsPerPage(10);

        reviewSvo.setPrdDtlCstId(SessionUtil.getCstId());
        reviewSvo.setReviewCstId(SessionUtil.getCstId());

        ProductReviewRVO rvo = new ProductReviewRVO();

        RestResponse<PagingVO<GoodsAssessmentRVO>> reviewRestResp = productService.getPackProductReviewList(reviewSvo);
        PagingVO<GoodsAssessmentRVO> reviewRvo = ProductCommonPresentation.adjustReviewList(reviewRestResp);
        rvo.setReviewModel(reviewRvo);

        // 리뷰 개수 정보
        Map<String, Integer> reviewCountMap = getReviewCountMap(prdIds, pkprdId);
        rvo.setTotalReviewCount(reviewCountMap.get("totalReviewCount"));
        rvo.setPhotoReviewCount(reviewCountMap.get("photoReviewCount"));

        // KSHOPSR-6098  상품평 신고 유형 코드 조회
        CommCodeVO commCodeVO = new CommCodeVO();
        commCodeVO.setCodeGrpId("GDAS_RPT_CLSF_CD");

        List<CommCodeVO> gdasRptTypeList = new ArrayList<>();
        try {
            gdasRptTypeList = productService.getCodeList(commCodeVO);
        } catch (Exception e) {
            log.error("getCodeList: {}", e.getMessage());
        }
        rvo.setGdasRptTypeList(gdasRptTypeList);

        rvo.setFoodlike("Y".equals(foodlike));
        rvo.setSortOption(sortOption);
        rvo.setImgAttYn(imgAttYn);

        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    private Map<String, Integer> getReviewCountMap(List<String> prdIds, String pkprdId) {
        Map<String, Object> cntData = dspData.getGdasCount(prdIds, pkprdId);
        return ImmutableMap.<String, Integer>builder()
                .put("totalReviewCount", MapUtils.getInteger(cntData, "totalCnt"))
                .put("photoReviewCount", MapUtils.getInteger(cntData, "photoCnt"))
                .build();
    }

    @ApiOperation(
            value = "팩상품 문의 목록 조회",
            notes = "팩상품의 문의 목록을 조회합니다. 페이징 처리 및 완료 상태 필터링, 비밀글 숨김 옵션을 제공합니다.",
            response = RestResponse.class
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "팩상품 문의 목록 조회 성공", response = RestResponse.class),
            @ApiResponse(code = 500, message = "오류")
    })
    @PostMapping("/packproduct/inquiryList")
    public RestResponse<ProductDetailInquiryRVO> packInquiryList(
            @ApiParam(value = "팩상품 ID", required = true) @RequestParam(name = "pkprdId") String pkprdId,
            @ApiParam(value = "상품 ID", required = false) @RequestParam(name = "prdId", required = false) String prdId,
            @ApiParam(value = "현재 페이지 번호", required = true) @RequestParam(name = "currentPage") int currentPage,
            @ApiParam(value = "답변완료 보기", required = false, defaultValue = "false") @RequestParam(name = "chkAnswer") Boolean chkAnswer,
            @ApiParam(value = "비밀글 제외", required = false, defaultValue = "false") @RequestParam(name = "hideSecret") Boolean hideSecret) {

        checkLogin();
        ProductDetailInquiryRVO rvo = dspData.getPackProductInquiryRVO(pkprdId, prdId, currentPage, hideSecret, chkAnswer);
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(
            value = "팩상품의 베스트 상품평 목록 및 별점 조회",
            notes = "팩상품의 베스트 상품평 목록 및 별점을 조회합니다. 상품 ID와 식품/건강용품 여부로 필터링을 지원합니다.",
            response = RestResponse.class
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "팩상품의 베스트 상품평 목록 및 별점 조회 성공", response = RestResponse.class),
            @ApiResponse(code = 500, message = "오류")
    })
    @PostMapping(value = "/packproduct/packBestReviewList")
    public RestResponse<PackproductEvalBestReviewRVO> packBestReviewList(
            @RequestParam(name = "pkprdId", required = true) String pkprdId,
            @RequestParam(name = "prdId", required = true) List<String> prdIds,
            @RequestParam(name = "foodlike", required = false) String foodlike,
            @RequestParam(name = "allYn", required = false) String allYn) throws RestException {

        checkLogin();

        PackproductEvalBestReviewRVO rvo = new PackproductEvalBestReviewRVO();

        Map<String, Object> evalMap = dspData.getProductEvalScr(pkprdId, prdIds);
        ProductReviewSummaryRVO evalSummaryRVO = new ProductReviewSummaryRVO();

        // 전체 평점 정보를 maxRatioInfo에 설정
        ProductEvaluationScoreRVO maxRatioInfo = new ProductEvaluationScoreRVO();
        maxRatioInfo.setGdasCunt(MapUtils.getLongValue(evalMap, "gdasCunt"));
        maxRatioInfo.setGdasSumScr(MapUtils.getLongValue(evalMap, "gdasSumScr"));
        maxRatioInfo.setGdasAvgScr(MapUtils.getIntValue(evalMap, "gdasAvgScr"));
        maxRatioInfo.setStarScore(MapUtils.getString(evalMap, "starScore")); // String 타입 주의

        evalSummaryRVO.setMaxRatioInfo(maxRatioInfo);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> listMap = (List<Map<String, Object>>) evalMap.get("list");
        if (listMap != null) {
            List<ProductEvaluationScoreRVO> detailList = listMap.stream()
                    .map(detailMap -> {
                        ProductEvaluationScoreRVO detail = new ProductEvaluationScoreRVO();
                        detail.setPrdId(MapUtils.getString(detailMap, "prdId"));
                        detail.setGdasCunt(MapUtils.getLongValue(detailMap, "gdasCunt"));
                        detail.setGdasSumScr(MapUtils.getLongValue(detailMap, "gdasSumScr"));
                        detail.setGdasAvgScr(MapUtils.getIntValue(detailMap, "gdasAvgScr"));
                        detail.setStarScore(MapUtils.getString(detailMap, "starScore"));
                        return detail;
                    })
                    .collect(toList());
            evalSummaryRVO.setRvoRatioList(detailList);
        }

        rvo.setPackPrdEvalScrModel(evalSummaryRVO);
        String prdId = YN_Y.equals(allYn) ? null : prdIds.get(0);
        // 베스트상품평목록
        PackGoodsAssessmentListSVO bestReviewSvo = new PackGoodsAssessmentListSVO();
        bestReviewSvo.setPkprdId(pkprdId);
        bestReviewSvo.setPrdId(prdId);
        bestReviewSvo.setDpYn(YN_Y);
        bestReviewSvo.setDelYn(YN_N);
        bestReviewSvo.setBestGdasYn(YN_Y);
        bestReviewSvo.setSortOption("recent");
        bestReviewSvo.setImgAttYn(YN_N);
        // 페이징이 있어서..
        bestReviewSvo.setCurrentPage(1);
        bestReviewSvo.setRowsPerList(100);
        bestReviewSvo.setRowsPerPage(10);
        RestResponse<PagingVO<GoodsAssessmentRVO>> bestReviewRestResp = productService.getPackProductReviewList(bestReviewSvo);
        PagingVO<GoodsAssessmentRVO> bestReviewRvo = ProductCommonPresentation.adjustReviewList(bestReviewRestResp);

        ProductBestReviewRVO bestRvo = new ProductBestReviewRVO();
        bestRvo.setBestReviewModel(bestReviewRvo);
        Map<String, Integer> countMap = getReviewCountMap(prdIds, null);
        bestRvo.setTotalReviewCount(countMap.get("totalReviewCount"));
        bestRvo.setPhotoReviewCount(countMap.get("photoReviewCount"));

        rvo.setBestReviewRVO(bestRvo);
        rvo.setFoodlike(foodlike);

        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(
            value = "연관 태그 목록 조회",
            notes = "팩상품의 연관 검색어/태그 목록을 조회합니다",
            response = RestResponse.class
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "연관 태그 조회 성공", response = RestResponse.class),
            @ApiResponse(code = 500, message = "오류")
    })
    @PostMapping("/packproduct/packSearchWordList")
    public RestResponse<List<ProductSearchwordDetailRVO>> packSearchWordList(@RequestParam(name = "prdIds") List<String> prdIds) {
        List<ProductSearchwordDetailRVO> list = dspData.getProductSearchwordList2(prdIds, 10);
        return new RestResponse<>(list, HttpStatus.OK, messageSource);
    }

    @PostMapping("/packproduct/componentBenefitInfo")
    public RestResponse<List<PackComponentBenefitRVO>> componentBenefitInfo(
            @RequestBody PackComponentBenefitsRequest request,
            HttpServletRequest httpRequest) {
        BenefitCalculationContext context = createBenefitContext(request, httpRequest);

        List<PackComponentBenefitRVO> resultList = new ArrayList<>();
        boolean isLogin = checkLogin();
        ProductDiscountDataParams dataParams = new ProductDiscountDataParams();
        try {
            if (isLogin) {
                BigDecimal userPointAmount = productService.getUsePssPnAmt(SessionUtil.getCstId());
                boolean isInnerCircle = (YN_Y.equals(SessionUtil.getEmYn()) || CodeConstants.EXPO_MMR_CLSF_CD_002.equals(SessionUtil.getCstClsfCd()));
                dataParams.setUserPointAmount(userPointAmount);
                dataParams.setInnerCircle(isInnerCircle);
            } else {
                dataParams.setUserPointAmount(BigDecimal.ZERO);
                dataParams.setInnerCircle(false);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        for (ProductWithRelevantInfoRVO productModel : request.getProductModels()) {
            try {
                context.setProductModel(productModel);
                context.setDataParams(dataParams);
                dataParams.setPointUsable(productModel.isPointUsable());
                PackComponentBenefitRVO benefitInfo = getComponentBenefitOnly(context);
                resultList.add(benefitInfo);

            } catch (Exception e) {
                log.error("구성상품 혜택정보 조회 실패 - prdId: {}, error: {}", productModel.getPrdId(), e.getMessage());
            }
        }

        return new RestResponse<>(resultList, HttpStatus.OK, messageSource);
    }

    /**
     * Context 생성 메서드
     */
    private BenefitCalculationContext createBenefitContext(
            PackComponentBenefitsRequest request,
            HttpServletRequest httpRequest) {

        boolean isLogin = checkLogin();
        boolean isEC = "EC".equals(request.getClientMediaType());

        BenefitCalculationContext context = new BenefitCalculationContext();
        context.setLogin(isLogin);
        context.setSlMdaTpCd(isEC ? "61" : "65");
        context.setOrdMdaTpCd(isEC ? "WEB" : "MOB");
        context.setDeviceType(DeviceUtil.getDeviceDetail(httpRequest));
        context.setAllCoId(SessionUtil.getWithCode());
        context.setClientMediaType(request.getClientMediaType());

        // 로그인한 경우 고객 정보 추가
        if (isLogin && StringUtils.isNotBlank(SessionUtil.getCstId())) {
            context.setCstId(SessionUtil.getCstId());

            // 고객등급 조회
            try {
                CustomerSVO customerSVO = new CustomerSVO();
                customerSVO.setCstId(SessionUtil.getCstId());
                CustomerRVO customerRVO = productService.searchCstLevel(customerSVO);
                context.setCstGdTpCd(customerRVO.getCustLevelTpCd());
            } catch (RestException e) {
                log.error("고객등급구분코드 조회 에러: {}", e.getMessage());
            }
        }

        return context;
    }


    /**
     * 구성상품의 혜택정보만 조회 (기본정보는 제외)
     */
    private PackComponentBenefitRVO getComponentBenefitOnly(BenefitCalculationContext context)
            throws RestException {

        ProductWithRelevantInfoRVO productModel = context.getProductModel();

        if (productModel == null) {
            throw new RestException(HttpStatus.BAD_REQUEST, "상품 정보가 없습니다.");
        }

        // ProductSVO 생성
        ProductSVO svo = createProductSVO(context);

        // 쿠폰 정보 조회 -> 사용 가능한 쿠폰 조회
        ProductWithRelevantInfoRVO cpnInfo = productService.getCpnInfoByPrdEnhanced(svo, productModel);

        // 할인 정보 계산 -> 최대 혜택 계산
        DiscountSelectionResult selectionData = calculateDiscountInfo(productModel, cpnInfo, svo, context.getDataParams());

        // 프로모션 정보 설정
        PromotionResponse promotion = createPromotionInfo(productModel, selectionData);

        // 쿠폰 정보 처리
        processDownloadCoupons(productModel, promotion, svo);

        // 결과 반환
        PackComponentBenefitRVO result = new PackComponentBenefitRVO();
        result.setPrdId(productModel.getPrdId());
        result.setPromotion(promotion);
        result.setMaxDiscountValue(productModel.getMaxDiscountValue());
        result.setMaxDiscountFeeRtAmntTpCd(productModel.getMaxDiscountFeeRtAmntTpCd());
        result.setSvo(svo);
        result.setCpnInfo(cpnInfo);

        return result;
    }

    /**
     * ProductSVO 생성
     */
    private ProductSVO createProductSVO(BenefitCalculationContext context) {
        ProductSVO svo = new ProductSVO();
        svo.setPrdId(context.getProductModel().getPrdId());
        svo.setCstId(context.getCstId());
        svo.setClientMediaType(context.getClientMediaType());
        svo.setSessionCstClsfCd(context.isLogin() ? SessionUtil.getCstClsfCd() : null);
        svo.setPreview(false);
        svo.setAllCoId(context.getAllCoId());
        svo.setOrdMdaTpCd(context.getOrdMdaTpCd());
        svo.setSlMdaTpCd(context.getSlMdaTpCd());
        svo.setDeviceType(context.getDeviceType());
        svo.setCstGdTpCd(context.getCstGdTpCd());

        return svo;
    }

    private PromotionResponse createPromotionInfo(ProductWithRelevantInfoRVO productModel, DiscountSelectionResult selectionData) {
        PromotionResponse promotion = productModel.getPromotion();
        promotion.setDiscountSelectionData(selectionData);
        return promotion;
    }

    /**
     * 할인 정보 계산
     */
    private DiscountSelectionResult calculateDiscountInfo(ProductWithRelevantInfoRVO productModel, ProductWithRelevantInfoRVO cpnInfo, ProductSVO svo, ProductDiscountDataParams dataParams) {

        dataParams.setSvo(svo);
        dataParams.setCpnInfo(cpnInfo);
        dataParams.setCardDiscountList(productModel.getPromotion().getCardDiscountList());
        dataParams.setPayboocMoneyPayYn("N"); // 팩상품에서는 페이북머니 미사용
        dataParams.setProductModel(productModel);

        return productDiscountDataService.createDiscountSelectionData(dataParams);
    }

    /**
     * 다운로드 쿠폰 처리 (기존 로직과 동일)
     */
    private void processDownloadCoupons(ProductWithRelevantInfoRVO productModel, PromotionResponse promotion, ProductSVO svo) {
        if (productModel == null || productModel.getPromotion().getDownloadCouponList() == null ||
                productModel.getPromotion().getDownloadCouponList().isEmpty()) {
            return;
        }

        // 1. 원본 데이터 시간 필터링
        List<CouponRVO> originalFilteredList = productModel.getPromotion().getDownloadCouponList().stream()
                .filter(this::isCouponUsable)
                .collect(toList());

        // 2. 일반 쿠폰과 제휴 쿠폰 분리
        List<CouponRVO> downloadCouponList = originalFilteredList.stream()
                .filter(cpn -> StringUtil.isEmpty(cpn.getAllCoId()))
                .collect(toList());

        List<CouponRVO> allCoCouponList = originalFilteredList.stream()
                .filter(cpn -> StringUtil.isNotEmpty(cpn.getAllCoId()))
                .collect(toList());

        productModel.getPromotion().setDownloadAllCoCouponList(allCoCouponList);

        // 3. 제휴쿠폰 처리
        if (!allCoCouponList.isEmpty()) {
            Map<String, List<CouponRVO>> allCpnCntList = allCoCouponList.stream()
                    .collect(groupingBy(CouponRVO::getIntgEventId, LinkedHashMap::new, collectingAndThen(toList(), list -> {
                        return list.stream()
                                .peek(g -> g.setAllCoIdCpnCnt(list.size()))
                                .collect(toList());
                    })));

            if (!CollectionUtils.isEmpty(allCpnCntList.values())) {
                List<CouponRVO> allCoIdCouponList = allCpnCntList.values().stream()
                        .flatMap(List::stream)
                        .collect(groupingBy(CouponRVO::getIntgEventId, maxBy(Comparator.comparing(CouponRVO::getCpnApAmt))))
                        .entrySet().stream()
                        .map(e -> e.getValue().get())
                        .collect(toList());

                downloadCouponList.addAll(allCoIdCouponList);
                DisplayWebUtil.setAllCoIdImgClass(allCoIdCouponList);
            }
        }

        // 4. 쿠폰 할인 계산 및 정렬 처리
        if (!downloadCouponList.isEmpty()) {
            processAndSortCoupons(downloadCouponList, svo, productModel);
        }

        // 5. 최종 설정 (한 번만)
        productModel.getPromotion().setDownloadCouponList(downloadCouponList);
        promotion.setDownloadCouponList(downloadCouponList);
    }

    /**
     * 쿠폰 처리 및 정렬
     */
    private void processAndSortCoupons(List<CouponRVO> downloadCouponList, ProductSVO calculationSvo, ProductWithRelevantInfoRVO productModel) {
        Map<CouponRVO, BigDecimal> actualDiscountMap = new HashMap<>();

        // 각 쿠폰의 할인 정보 계산
        for (CouponRVO coupon : downloadCouponList) {
            BigDecimal actualDiscount = productPromotionService.calculateCouponDiscountAmount(coupon, calculationSvo.getLowestPrice());
            boolean marginSatisfied = productPromotionService.isMarginSatisfiedForCoupon(coupon, calculationSvo);

            actualDiscountMap.put(coupon, actualDiscount);
            productPromotionService.setMaxDiscountValueForDisplay(coupon, actualDiscount, marginSatisfied);
        }

        // 최대 할인 쿠폰 찾기
        CouponRVO maxDiscountCoupon = downloadCouponList.stream()
                .filter(coupon -> productPromotionService.isMarginSatisfiedForCoupon(coupon, calculationSvo))
                .max((o1, o2) -> {
                    BigDecimal actualDiscount1 = actualDiscountMap.get(o1);
                    BigDecimal actualDiscount2 = actualDiscountMap.get(o2);
                    return actualDiscount1.compareTo(actualDiscount2);
                })
                .orElse(null);

        if (maxDiscountCoupon != null) {
            productModel.setMaxDiscountValue(maxDiscountCoupon.getMaxDiscountValue());
            productModel.setMaxDiscountFeeRtAmntTpCd(maxDiscountCoupon.getFeeRtAmntTpCd());
        }

        // 쿠폰 정렬 (제휴 우선, 할인금액 큰 순, 종료일시 임박한 순)
        downloadCouponList.sort((o1, o2) -> {
            boolean isAlliance1 = !StringUtil.isEmpty(o1.getAllCoId());
            boolean isAlliance2 = !StringUtil.isEmpty(o2.getAllCoId());

            if (isAlliance1 != isAlliance2) {
                return isAlliance1 ? -1 : 1;
            }

            BigDecimal actualDiscount1 = actualDiscountMap.get(o1);
            BigDecimal actualDiscount2 = actualDiscountMap.get(o2);

            if (actualDiscount1 == null && actualDiscount2 == null) return 0;
            if (actualDiscount1 == null) return 1;
            if (actualDiscount2 == null) return -1;

            int discountComparison = actualDiscount2.compareTo(actualDiscount1);
            if (discountComparison != 0) return discountComparison;

            Date eventClDtm1 = o1.getIntgEventClDtm();
            Date eventClDtm2 = o2.getIntgEventClDtm();

            if (eventClDtm1 == null && eventClDtm2 == null) return 0;
            if (eventClDtm1 == null) return 1;
            if (eventClDtm2 == null) return -1;

            return eventClDtm1.compareTo(eventClDtm2);
        });
    }

    /**
     * 쿠폰의 사용기간 유효성을 검증하는 메서드
     *
     * @param coupon 검증할 쿠폰
     * @return 현재 시점에서 사용 가능한 쿠폰인지 여부
     */
    private boolean isCouponUsable(CouponRVO coupon) {
        Date now = new Date();

        // 사용 가능 종료 일시 체크
        return coupon.getOrgCpnUsePssClDtm() == null || !now.after(coupon.getOrgCpnUsePssClDtm());
    }

}
