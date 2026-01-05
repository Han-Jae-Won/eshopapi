package com.kth.nkshop.emc.dsp.web.controller.emc;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.controller.DefaultEMCController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.tvapp.util.Constants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.DisplayWebUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.dsp.web.service.CommInfoService;
import com.kth.nkshop.emc.dsp.web.service.ProductCouponService;
import com.kth.nkshop.emc.dsp.web.service.ProductDiscountDataService;
import com.kth.nkshop.emc.dsp.web.service.ProductPromotionService;
import com.kth.nkshop.emc.dsp.web.service.ProductService;
import com.kth.nkshop.emc.dsp.web.service.UserSelectionDiscountService;
import com.kth.nkshop.emc.dsp.web.service.impl.ProductCommonPresentation;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.product.CouponBenefitRVO;
import com.kth.nkshop.emtc.domain.dsp.product.CouponBenefitSVO;
import com.kth.nkshop.emtc.domain.dsp.product.DiscountSelectionResult;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductBestReviewRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDetailBasicRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDetailInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDiscountDataParams;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMetaRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMetaSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductPhotoReviewRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductPromotionSupport;
import com.kth.nkshop.emtc.domain.dsp.product.ProductQueryType;
import com.kth.nkshop.emtc.domain.dsp.product.ProductRedirectRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductReviewRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductReviewSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductRmRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSearchwordDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.product.SaleStatus;
import com.kth.nkshop.emtc.domain.dsp.product.SearchwordSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UserDiscountSelectionRequest;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationRVO;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.HandlerMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

import static com.kth.nkshop.emc.common.util.CodeConstants.EC;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_005;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MMR_CLSF_CD_002;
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
import static java.util.stream.Collectors.toMap;

@Slf4j
@RestController
@RequestMapping(value = "web/emc")
@RequiredArgsConstructor
@Api(value = "/web/emc", description = "상품 상세")
public class ProductEMCController extends DefaultEMCController {

    private final StaticUrlManager staticUrlManager;

    private final MessageSource messageSource;

    private final ProductService productService;

    private final ProductDiscountDataService productDiscountDataService;
    private final UserSelectionDiscountService userSelectionDiscountService;
    private final ProductCouponService productCouponService;
    private final ProductPromotionService productPromotionService;
    private final CommInfoService commInfoService;
    private final ObjectMapper objectMapper;

    @Value("${ktmembers.inapp.alliancecode}")
    private String ktAllianceCode;

    @GetMapping("/product/meta/{prdId}")
    public RestResponse<ProductMetaRVO> productMeta(@ApiParam(value = "상품 ID", required = true, example = "PRD001") @PathVariable String prdId,
                                                    HttpServletRequest request) throws RestException {

        boolean isLogin = checkLogin();
        String deviceClientMediaType = DeviceUtil.getDevice(request);
        String clientMediaType = EC.equals(deviceClientMediaType) ? EC : MC;

        ProductMetaSVO svo = new ProductMetaSVO();
        svo.setPrdId(prdId);

        String deviceType = DeviceUtil.getDeviceDetail(request);

        svo.setClientMediaType(ClientMediaType.chooseTypeByDevice(clientMediaType));

        // 매체 타입 코드 설정
        Map<String, String> mediaCodes = setupMediaCodes(clientMediaType, null, null, null, null);

        svo.setOrdMdaTpCd(mediaCodes.get("ordMdaTpCd"));
        svo.setSlMdaTpCd(mediaCodes.get("slMdaTpCd"));
        svo.setDeviceType(deviceType);

        // 1. 팩상품 체크 - 리다이렉트 필요
        try {
            if (isPack(prdId, clientMediaType)) {
                ProductMetaRVO rvo = new ProductMetaRVO();
                rvo.setRedirectInfo(createRedirectResponse(request, "pack", prdId));
                return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
            }
        } catch (RestException e) {
            log.error("pack api error: {}", e.getMessage());
            throw new RestException(e.getMessage());
        }

        ProductMetaRVO rvo = productService.getProductMetaInfo(svo);

        if (rvo == null) {
            throw new RestException(HttpStatus.BAD_REQUEST, "상품 메타 정보가 없습니다.");
        }

        // 2. 성인상품 체크 - 리다이렉트 필요
        if (YN_Y.equals(rvo.getAdltPrdYn())) {
            String redirectType = getAdultProductRedirectType(isLogin);
            if (redirectType != null) {
                rvo.setRedirectInfo(createRedirectResponse(request, redirectType, prdId));
                return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
            }
        }

        // 3. 전시상품 ID 체크 - 다른 경우 리다이렉트
        final String dpPrdId = rvo.getDpPrdId();
        if (StringUtils.isNotEmpty(dpPrdId) && !prdId.equals(dpPrdId)) {
            rvo.setRedirectInfo(createRedirectResponse(request, "product", dpPrdId));
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        }

        // 이미지 호스트 설정
        ProductCommonPresentation.decideImageHost(rvo.getImageList());


        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(
            value = "상품 조회",
            notes = "상품 상세 정보를 조회하는 API입니다. 미리보기 모드와 다양한 미디어 코드를 지원합니다.",
            response = RestResponse.class
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "상품 조회 성공", response = RestResponse.class),
            @ApiResponse(code = 500, message = "오류")
    })
    @GetMapping(value = {"/product/{prdId}", "/alliance/product/{prdId}"})
    public RestResponse<ProductDetailBasicRVO> product(@ApiParam(value = "상품 ID", required = true, example = "PRD001") @PathVariable String prdId,
                                                       @ApiParam(value = "미리보기 모드 여부", example = "false") @RequestParam(name = "preview", required = false) boolean preview,
                                                       @ApiParam(value = "주문 매체 타입", example = "WEB") @RequestParam(name = "ordMdaTpCd", required = false) String p_ordMdaTpCd,
                                                       @ApiParam(value = "판매 매체 구분 코드", example = "61") @RequestParam(name = "slMdaTpCd", required = false) String p_slMdaTpCd,
                                                       @ApiParam(value = "매체코드", example = "EC01") @RequestParam(name = "mediaCode", required = false) String p_mediaCode,
                                                       @ApiParam(value = "주문 매체", example = "61") @RequestParam(name = "orderMedia", required = false) String p_orderMedia,
                                                       @ApiParam(value = "검색어", example = "화장품") @RequestParam(name = "srwrVal", required = false) String srwrVal,
                                                       @ApiParam(value = "샵구분코드", example = "10") @RequestParam(name = "mcnshpcd", required = false) String mcnshpcd,
                                                       HttpServletRequest request, HttpServletResponse response) throws RestException {
        // 1) 로그인 확인
        boolean isLogin = checkLogin();
        String deviceClientType = DeviceUtil.getDevice(request);
        String clientMediaType = EC.equals(deviceClientType) ? EC : MC;
        String requestUrl = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        // 페이북 여부
        String payboocYn = YN_N;
        // 페이북 머니 여부 
        String payboocMoneyPayYn = YN_N;

        String ktMembershipYn = YN_N;

        String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);

        if (requestUrl.contains("/alliance/product") && StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
            if (StringUtil.isNotEmpty(request.getParameter("payboocMoneyPayYn")) && YN_Y.equals(request.getParameter("payboocMoneyPayYn"))) {
                payboocMoneyPayYn = YN_Y;
            } else {
                try {
                    CommonUtil.setCookie(response, "PAYBOOCMONEYPAYYN", YN_N, 24*60*60);
                } catch (UnsupportedEncodingException ux) {
                    log.error("페이북머니상품여부 쿠키 셋팅 중 오류 발생: {}", ux.getMessage());
                }
            }
            payboocYn = YN_Y;
        }

        if (ktAllianceCode != null && ktAllianceCode.equals(allianceCode)) {
            ktMembershipYn = YN_Y;
        }


        ProductDetailBasicRVO rvo = new ProductDetailBasicRVO();
        rvo.setPayboocMoneyPayYn(payboocMoneyPayYn);
        rvo.setPayboocYn(payboocYn);
        rvo.setKtMembershipYn(ktMembershipYn);
        rvo.setPreviewMode(preview);

        /*
         * ProductMCController.java
         * 1) KSHOPSR-2380 TV to Mobile (이관대상)
         * - TVAPP에서 BASE64로 인코딩후 암호화진행 해서 '+'가 들어오는 케이스 존재
         * - GET방식으로 전송하면 '+'가 공백으로 치환하기 때문에 TVAPP에서 cstId 전달시 인코딩 방식 변경 필요 (base64urlsafe)
         * - 허나 TVAPP 변경이 어려워... 공백으로 들어오는경우 +로 치환처리함('+'말고 몇개 더 있기 때문에 해당방식으로는 임시방편에 불가!!)
         * */
        String cst_id = StringUtils.defaultString(request.getParameter("cst_id"));
        String cst_nm = StringUtils.defaultString(request.getParameter("cst_nm"), "");
        String said = StringUtils.defaultString(request.getParameter("said"));
        if (StringUtil.isNotEmpty(cst_id)) {
            cst_id = cst_id.replaceAll("\\s", "+");
        }

        rvo.setCstIdByTv(cst_id);
        rvo.setCstNmByTv(cst_nm);
        rvo.setSaid(said);

        rvo.setClientMediaType(clientMediaType);

        /*
         * ProductMCController.java
         * 2) KSHOPSR-9546 핏콜 서비스 도입 (이관대상)
         * - 앱카드 노출여부 (티비허브 장애 대응 앱카드결제 노출여부) 확인
         * */
        String cardCode = StringUtils.defaultString(request.getParameter("cardCode"));
        String withCode = StringUtils.defaultString(request.getParameter("with_code"));

        if (!StringUtils.isEmpty(cardCode) || withCode.equals("100311")) {

            rvo.setFitCollYn("Y");
            rvo.setCardCode(cardCode);
            rvo.setWithCode(withCode);

            try {
                RestResponse<CommInfoRVO> cmmRvoRes = commInfoService.commInfoDetail("BASE", "BASE_PAY", "appCardShowYn");

                if (Objects.equals(cmmRvoRes.getResultCode(), HttpStatus.OK.toString())) {
                    CommInfoRVO cmmRvo = objectMapper.convertValue(cmmRvoRes.getData(), CommInfoRVO.class);
                    if (cmmRvo != null) {
                        rvo.setAppCrdErrYN(cmmRvo.getUsrDfnt1Val());
                    }
                }
            } catch (RestException e) {
                log.error("앱카드 노출여부 (티비허브 장애 대응 앱카드결제 노출여부) 에러 searchAppCrdErrYN error : {}", e.getMessage());
            }
        }

        // 매체 타입 코드 설정
        Map<String, String> mediaCodes = setupMediaCodes(clientMediaType, p_ordMdaTpCd, p_slMdaTpCd, p_mediaCode, p_orderMedia);

        String slMdaTpCd = mediaCodes.get("slMdaTpCd");
        String ordMdaTpCd = mediaCodes.get("ordMdaTpCd");
        String mdaCd = mediaCodes.get("mdaCd");

        String allCoId = YN_Y.equals(payboocYn) ? allianceCode : CommonUtil.getCookie(request, SessionUtil.WITHCODE);
        String deviceType = DeviceUtil.getDeviceDetail(request);

        try {
            if (isPack(prdId, clientMediaType)) {
                ProductRedirectRVO redirectRvo = createRedirectResponse(request, "pack", prdId);
                rvo.setRedirectInfo(redirectRvo);
                return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
            }
        } catch (RestException e) {
            log.error("pack api error: {}", e.getMessage());
            throw new RestException(e.getMessage());
        }


        // 세션에 cstId가 있으면 .. (로그인 했으면)
        if (isLogin && StringUtils.isNotBlank(SessionUtil.getCstId())) {
            // 임직원 여부
            rvo.setInnerCircle((YN_Y.equals(SessionUtil.getEmYn()) || EXPO_MMR_CLSF_CD_002.equals(SessionUtil.getCstClsfCd())));
        }
        if (isLogin) {
            if (StringUtils.isNotBlank(SessionUtil.getCstId())) {
                rvo.setCstId(SessionUtil.getCstId());
            }
            if (StringUtils.isNotBlank(SessionUtil.getCstNm())) {
                rvo.setCstNm(SessionUtil.getCstNm());
            }
        }

        // 상품 기본정보 조회
        ProductSVO svo = new ProductSVO();
        svo.setPrdId(prdId);
        svo.setCstId(SessionUtil.getCstId());
        svo.setClientMediaType(clientMediaType);
        svo.setSessionCstClsfCd(SessionUtil.getCstClsfCd());
        svo.setPreview(preview);
        svo.setAllCoId(allCoId);
        svo.setOrdMdaTpCd(ordMdaTpCd);
        svo.setSlMdaTpCd(slMdaTpCd);
        svo.setDeviceType(deviceType);
        svo.setMdaCd(mdaCd);
        svo.setPayboocYn(payboocYn);

        /*
         * ProductMCController.java
         * 3) KSHOPSR-2920 사용자IP 별 상품기술서 Proxy 확대 적용
         * */
        svo.setUserIp(DeviceUtil.getClntIp(request));

        /*
         * ProductMCController.java
         * 4) KSHOPSR-13001 고객등급구분코드 조회
         * */
        if (StringUtils.isNotBlank(SessionUtil.getCstId())) {
            CustomerSVO customerSVO = new CustomerSVO();
            customerSVO.setCstId(SessionUtil.getCstId());
            try {
                CustomerRVO customerRVO = productService.searchCstLevel(customerSVO);
                svo.setCstGdTpCd(customerRVO.getCustLevelTpCd());
            } catch (RestException e) {
                log.error("고객등급구분코드 조회 에러 searchCstLevel error : {}", e.getMessage());
            }
        }

        // 상품 기본 정보 조회
        RestResponse<ProductWithRelevantInfoRVO> restResp;
        try {
            restResp = productService.getProductInfo(svo);
        } catch (RestException e) {
            throw new RestException(e.getMessage());
        }

        ProductWithRelevantInfoRVO productModel = objectMapper.convertValue(restResp.getData(), new TypeReference<ProductWithRelevantInfoRVO>() {
        });

        if (productModel == null) {
            // 상품상세에서  상태코드 (00 진행, 11 판매중단, 19 폐기/판매종료, 99 판매 준비중) 19 와 99 는 오류페이지에서 보여지게 한다.
            if (Constants.PRODUCT_SALE_READY.equals(restResp.getResultCode()) || Constants.PRODUCT_SALE_END.equals(restResp.getResultCode()) || Constants.PRODUCT_SALE_STOP.equals(restResp.getResultCode()) || Constants.PRODUCT_OSS_DLV_Y.equals(restResp.getResultCode())) {
                throw new RestException(restResp.getResultCode(), restResp.getResultMessage());
            }
            throw new RestException(HttpStatus.BAD_REQUEST, "상품 정보가 없습니다.");
        } else if (SaleStatus.YOU_SHALL_NOT_PASS.equals(productModel.getSaleStatus())) {
            throw new RestException(HttpStatus.BAD_REQUEST, "상품상세 진입불가 상품입니다.");
        }

        // 성인상품
        if (YN_Y.equals(productModel.getAdltPrdYn())) {
            String redirectType = getAdultProductRedirectType(isLogin);
            if (redirectType != null) {
                ProductRedirectRVO redirectRvo = createRedirectResponse(request, "adult", prdId);
                rvo.setRedirectInfo(redirectRvo);
                return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
            }
        }

        // 전시상품 id 가 상품 상세 진입 id 와 다른 경우 redirect 해줘야함
        final String dpPrdId = productModel.getDpPrdId();
        rvo.setPrdId(dpPrdId);

        if (!prdId.equals(dpPrdId)) {
            ProductRedirectRVO redirectRvo = createRedirectResponse(request, "product", prdId);
            rvo.setRedirectInfo(redirectRvo);
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        }

        // 판매가능여부 false -> 로그
        if (!productModel.isSellable()) {
            log.debug("product logging: sellable: {}", false);
            log.debug("product logging: sale status: {}", productModel.getSaleStatus());
            log.debug("product logging: sale status formal description: {}", productModel.getSaleStatus().getDescription());
            log.debug("product logging: sale status actual description: {}", productModel.getSaleStatusDescription());
        }

        // 바로구매바 텍스트 설정
        ProductCommonPresentation.setRealTrueActualSaleStatusDescription(productModel);

        if (productModel.getPromotion() != null && productModel.getPromotion().getDownloadCouponList() != null) {

            List<CouponRVO> filteredCoupons = productModel.getPromotion().getDownloadCouponList().stream()
                    .filter(this::isCouponUsable)
                    .collect(toList());

            productModel.getPromotion().setDownloadCouponList(filteredCoupons);

            // KSHOPSR-12511 제휴쿠폰 노출
            if (!productModel.getPromotion().getDownloadCouponList().isEmpty()) {
                // 제휴쿠폰은 별도로 담기 (최대할인가 계산시 쿠폰 마진 체크시 제외됨)
                List<CouponRVO> allCoCouponList = productModel.getPromotion().getDownloadCouponList().stream().filter(cpn -> StringUtil.isNotEmpty(cpn.getAllCoId())).collect(toList());
                productModel.getPromotion().setDownloadAllCoCouponList(allCoCouponList);
            }
        }

        productModel.setSvo(svo);
        // 한 번에 모든 할인 정보 조회 + 선택 가능한 옵션들 제공
        ProductWithRelevantInfoRVO newCpnInfo2 = productService.getCpnInfoByPrdEnhanced(svo, productModel);
        ProductDiscountDataParams dataParams = new ProductDiscountDataParams();
        if (isLogin && productModel.isPointUsable()) {
            BigDecimal userPointAmount = productService.getUsePssPnAmt(SessionUtil.getCstId());
            boolean isInnerCircle = rvo.isInnerCircle();
            dataParams.setUserPointAmount(userPointAmount);
            dataParams.setInnerCircle(isInnerCircle);

        } else {
            dataParams.setUserPointAmount(BigDecimal.ZERO);
            dataParams.setInnerCircle(false);

        }
        dataParams.setSvo(svo);
        dataParams.setCpnInfo(newCpnInfo2);
        dataParams.setCardDiscountList(productModel.getPromotion().getCardDiscountList());
        dataParams.setPayboocMoneyPayYn(payboocMoneyPayYn);
        dataParams.setProductModel(productModel);
        dataParams.setPointUsable(productModel.isPointUsable());
        DiscountSelectionResult selectionData = productDiscountDataService.createDiscountSelectionData(dataParams);
        productModel.setOriginalPrice(selectionData.getOriginalPrice());
        productModel.setLowestPrice(selectionData.getLowestPrice());
        productModel.setDiscountRate(selectionData.getBasicDiscountRate());

        // 4. 새로운 선택 데이터 추가
        productModel.getPromotion().setDiscountSelectionData(selectionData);


        if (productModel.getPromotion() != null) {
            List<CouponRVO> downloadCouponList = new ArrayList<>();

            if (productModel.getPromotion().getDownloadCouponList() != null && !productModel.getPromotion().getDownloadCouponList().isEmpty()) {

                // 일반 쿠폰 필터링 (getAllCoId()가 비어있는 쿠폰들만 필터링 - 제휴 제외 로직)
                // 사용기간 유효성 검증도 함께 적용
                List<CouponRVO> downloadCpnList = productModel.getPromotion().getDownloadCouponList().stream()
                        .filter(cpn -> StringUtil.isEmpty(cpn.getAllCoId()))
                        .collect(toList());
                if (!CollectionUtils.isEmpty(downloadCpnList)) {
                    downloadCouponList.addAll(downloadCpnList);
                }
            }

            // 제휴쿠폰 처리
            if (productModel.getPromotion().getDownloadAllCoCouponList() != null && !productModel.getPromotion().getDownloadAllCoCouponList().isEmpty()) {
                // 동일 프로모션(intgEventId로 그룹핑) 갯수 셋팅
                Map<String, List<CouponRVO>> allCpnCntList = productModel.getPromotion().getDownloadAllCoCouponList().stream()
                        .collect(groupingBy(CouponRVO::getIntgEventId, LinkedHashMap::new, collectingAndThen(toList(), list -> {
                            return list.stream()
                                    .peek(g -> g.setAllCoIdCpnCnt(list.size()))
                                    .collect(toList());
                        })));

                // 제휴쿠폰 노출(동일 프로모션 ID인경우 합치기)
                if (!CollectionUtils.isEmpty(allCpnCntList.values())) {
                    // 동일한 intgEventId를 가진 쿠폰들 중에서 cpnApAmt(쿠폰적용금액)가 가장 큰 쿠폰 선택
                    List<CouponRVO> allCoIdCouponList = allCpnCntList.values().stream().flatMap(List::stream)
                            .collect(groupingBy(CouponRVO::getIntgEventId, maxBy(Comparator.comparing(CouponRVO::getCpnApAmt))))
                            .entrySet()
                            .stream()
                            .map(e -> e.getValue().get())
                            .collect(toList());

                    downloadCouponList.addAll(allCoIdCouponList);

                    // 제휴사 쿠폰 다운로드 이미지
                    DisplayWebUtil.setAllCoIdImgClass(allCoIdCouponList);
                }
            }

            if (!downloadCouponList.isEmpty()) {
                ProductSVO calculationSvo = createCalculationSvo(productModel);

                // 각 쿠폰의 할인 정보를 한 번에 계산하고 저장
                Map<CouponRVO, BigDecimal> actualDiscountMap = new HashMap<>();

                for (CouponRVO coupon : downloadCouponList) {
                    BigDecimal actualDiscount = productPromotionService.calculateCouponDiscountAmount(coupon, calculationSvo.getLowestPrice());
                    boolean marginSatisfied = productPromotionService.isMarginSatisfiedForCoupon(coupon, calculationSvo);

                    // 계산 결과 저장 (재사용을 위해)
                    actualDiscountMap.put(coupon, actualDiscount);

                    // 표시용 값 설정
                    productPromotionService.setMaxDiscountValueForDisplay(coupon, actualDiscount, marginSatisfied);
                }

                // 1. 최대 할인 쿠폰 찾기 (이미 계산된 값 사용)
                CouponRVO maxDiscountCoupon = downloadCouponList.stream()
                        .filter(coupon -> productPromotionService.isMarginSatisfiedForCoupon(coupon, calculationSvo))
                        .max((o1, o2) -> {
                            BigDecimal actualDiscount1 = actualDiscountMap.get(o1);
                            BigDecimal actualDiscount2 = actualDiscountMap.get(o2);
                            return actualDiscount1.compareTo(actualDiscount2);
                        })
                        .orElse(null);

                // 2. 최대 할인 정보를 rvo에 설정
                if (maxDiscountCoupon != null) {
                    productModel.setMaxDiscountValue(maxDiscountCoupon.getMaxDiscountValue());
                    productModel.setMaxDiscountFeeRtAmntTpCd(maxDiscountCoupon.getFeeRtAmntTpCd());
                }

                // 3. 정렬 - 제휴 쿠폰 우선, 각 그룹 내에서 할인금액 큰 순, 할인금액 같으면 종료일시 임박한 순
                downloadCouponList.sort((o1, o2) -> {
                    // 1. 제휴 쿠폰 우선
                    boolean isAlliance1 = !StringUtil.isEmpty(o1.getAllCoId());
                    boolean isAlliance2 = !StringUtil.isEmpty(o2.getAllCoId());

                    if (isAlliance1 != isAlliance2) {
                        return isAlliance1 ? -1 : 1;
                    }

                    // 2. 같은 그룹(제휴 또는 일반) 내에서 할인금액 큰 순으로 정렬
                    BigDecimal actualDiscount1 = actualDiscountMap.get(o1);
                    BigDecimal actualDiscount2 = actualDiscountMap.get(o2);

                    // null 체크
                    if (actualDiscount1 == null && actualDiscount2 == null) {
                        return 0;
                    } else if (actualDiscount1 == null) {
                        return 1; // null은 뒤로
                    } else if (actualDiscount2 == null) {
                        return -1; // null은 뒤로
                    }

                    // 할인금액 비교
                    int discountComparison = actualDiscount2.compareTo(actualDiscount1); // 내림차순
                    if (discountComparison != 0) {
                        return discountComparison;
                    }

                    // 3. 할인금액이 같으면 종료일시 임박한 순 (오름차순)
                    Date eventClDtm1 = o1.getIntgEventClDtm();
                    Date eventClDtm2 = o2.getIntgEventClDtm();

                    if (eventClDtm1 == null && eventClDtm2 == null) {
                        return 0;
                    } else if (eventClDtm1 == null) {
                        return 1; // null은 뒤로 (종료일시 없는 것은 후순위)
                    } else if (eventClDtm2 == null) {
                        return -1; // null은 뒤로
                    }

                    // 종료일시 임박한 순 (오름차순)
                    return eventClDtm1.compareTo(eventClDtm2);
                });

                productModel.getPromotion().setDownloadCouponList(downloadCouponList);
            }
        }

        rvo.setFoodlike(productModel.isFoodlike());
        rvo.setCpnInfo(newCpnInfo2);
        ProductCommonPresentation.adjustProduct(productModel, ProductQueryType.PRODUCT);
        rvo.setPromotionSupport(new ProductPromotionSupport(productModel.getPromotion(), productModel.getOriginalPrice()));

        // sessionStorage "pd" 용 productModel
        rvo.setPd(Collections.singletonList(ProductCommonPresentation.cloneLimitedRVO(productModel)));


        // 배송비 정책 조회
        if (!productModel.isCounsel() && !productModel.isEcoupon()) {
            DeliveryFeeInfoRVO deliveryFeeRvo = new DeliveryFeeInfoRVO();
            try {
                deliveryFeeRvo = getDeliveryFee(dpPrdId);
            } catch (RestException e) {
                log.error("getDeliveryFee error: {}", e.getMessage());
            }
            rvo.setDeliveryFeeModel(deliveryFeeRvo);
        }
        if (productModel.getBroadcastBrotherList() != null && !productModel.getBroadcastBrotherList().isEmpty()) {
            try {
                List<String> brotherPrdIds = productModel.getBroadcastBrotherList().stream()
                        .map(ProductWithRelevantInfoRVO::getPrdId) // brother 객체의 상품ID getter 메서드
                        .collect(toList());

                List<DeliveryFeeInfoRVO> brotherDeliveryFeeList = getDeliveryFeeList(brotherPrdIds);

                Map<String, DeliveryFeeInfoRVO> deliveryFeeMap = brotherDeliveryFeeList.stream()
                        .collect(toMap(
                                DeliveryFeeInfoRVO::getPrdId,
                                Function.identity()
                        ));

                productModel.getBroadcastBrotherList().forEach(brother -> {
                    DeliveryFeeInfoRVO deliveryFee = deliveryFeeMap.get(brother.getPrdId());
                    if (deliveryFee != null) {
                        brother.setDeliveryFeeModel(deliveryFee);
                    }
                });

            } catch (RestException e) {
                throw new RestException(e.getMessage());
            }
        }

        // 기프티쇼 상품(ecoupon)인 경우 rm상품조회하기
        if (productModel.isEcoupon()) {
            ProductRmRVO rmInfo = productService.getRmProductInfo(prdId);
            if (YN_Y.equals(rmInfo.getRmEstbsYn())) {
                rvo.setRmProduct(true);
            }
            rvo.setRmPrdInfo(rmInfo);
            RmValidationSVO rmSvo = new RmValidationSVO();
            rmSvo.setPrdId(prdId);
            rmSvo.setOrdQty(1);
            rmSvo.setOrdAmt(productModel.getOriginalPrice().floatValue());
            List<RmValidationRVO> rmRvo = productService.getRmValidationResult(rmSvo);
            rvo.setRmValidationList(rmRvo);
            // 특정 결과코드가 있는 경우에만 READY_FOR_SALE 상태로 설정
            if (rmRvo != null && !rmRvo.isEmpty()) {
                Set<String> targetCodes = new HashSet<>(Arrays.asList("9001", "9002", "9011", "9021", "9022", "9023", "9024"));
                boolean hasTargetCode = rmRvo.stream()
                        .anyMatch(validation -> targetCodes.contains(validation.getRsltCd()));

                if (hasTargetCode) {
                    productModel.setSaleStatus(SaleStatus.READY_FOR_SALE);
                }
            }
        }

        rvo.setPrdId(prdId);
        rvo.setProductModel(productModel);
        rvo.setSlMdaTpCd(slMdaTpCd);
        rvo.setOrdMdaTpCd(ordMdaTpCd);
        rvo.setAllCoId(allCoId);
        rvo.setMdaCd(mdaCd);

        // 현재 선택된 카테고리의 하위 카테고리 조회
        rvo.setCategory(productModel.getCategory());
        // 현재 선택된 카테고리의 상위
        rvo.setCategoryM(productModel.getCategoryM());


        // KSHOPSR-479 검색어 추가
        if (StringUtil.isNotEmpty(srwrVal)) {
            try {
                srwrVal = URLDecoder.decode(srwrVal, "UTF-8");
            } catch (UnsupportedEncodingException e) {
                log.error("srwrVal URLDecoder decode error: {}", e.getMessage());
            }
        } else {
            srwrVal = "";
        }
        rvo.setSrwrVal(srwrVal);
        // KSHOPSR-446 MCN 실적확인을 위한 매출분기기준 및 BI항목 적용
        rvo.setShpTpCd(StringUtil.defaultString(mcnshpcd));

        ProductEvaluationScoreRVO prdEvalScrRvo;
        List<ProductEvaluationScoreRVO> brotherScrList = new ArrayList<>();
        try {
            prdEvalScrRvo = getProductEvaluationScore(prdId);
            rvo.setPrdEvalScrModel(prdEvalScrRvo);

            if (productModel.getBroadcastBrotherList() != null && !productModel.getBroadcastBrotherList().isEmpty()) {
                for (ProductWithRelevantInfoRVO bro : productModel.getBroadcastBrotherList()) {
                    brotherScrList.add(getProductEvaluationScore(bro.getPrdId()));
                }
                rvo.setBrotherScrList(brotherScrList);
            }

        } catch (RestException e) {
            log.error("getProductEvaluationScore error, {}", e.getMessage());
        }


        /*
         * ProductMCController.java
         * KSHOPSR-7066 6개월내 구매 이력 확인
         * */
        CustomerWithProductSVO chkSvo = new CustomerWithProductSVO();
        chkSvo.setCstId(StringUtils.isNotEmpty(SessionUtil.getCstId()) ? SessionUtil.getCstId() : "");
        chkSvo.setPrdId(prdId);
//        try {
//            rvo.setOrder(productService.orderHistoryCheck(chkSvo));
//        } catch (RestException e) {
//            log.error("orderHistoryCheck: {}", e.getMessage());
//            throw e;
//        }


        /*
         * ProductMCController.java
         * KSHOPSR-7349 상품평 프로모션 내용 조회
         * 페이북인경우 상품평 프로모션 제외처리
         * */
        if (YN_Y.equals(payboocYn)) {
            rvo.setGdasPromotion(null);
            rvo.setGdasPromoMaxDsnAmt(BigDecimal.ZERO);
        } else {
            EventValidationSVO evSvo = new EventValidationSVO();
            evSvo.setIntgEventId(" ");    // ordApi로 넘겨줄때 빈값이면 문제됨
            evSvo.setPrdId(prdId);
            evSvo.setFoodlike(productModel.isFoodlike());
            evSvo.setCstId(StringUtils.isNotEmpty(SessionUtil.getCstId()) ? SessionUtil.getCstId() : "");
            evSvo.setAppKind(DeviceUtil.getAppKind(request));
            evSvo.setDeviceType(DeviceUtil.getDeviceDetail(request));
            RestResponse<List<CouponRVO>> gdasPromRst;
            BigDecimal gdasPromoMaxDsnAmt = BigDecimal.ZERO;

            try {
                gdasPromRst = productService.getGdasPromotionPntList(evSvo);
                List<CouponRVO> gdasPromotionList = objectMapper.convertValue(gdasPromRst.getData(), new TypeReference<List<CouponRVO>>() {
                });
                for (CouponRVO ele : gdasPromotionList) {
                    if (gdasPromoMaxDsnAmt.compareTo(ele.getMaxDsnAmt()) < 0) {
                        gdasPromoMaxDsnAmt = ele.getMaxDsnAmt();
                    }
                }
                rvo.setGdasPromotion(gdasPromotionList);
            } catch (RestException e) {
                log.error("getGdasPromotionPntList error: {}", e.getMessage());
            }
            rvo.setGdasPromoMaxDsnAmt(gdasPromoMaxDsnAmt);
        }


        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    private DeliveryFeeInfoRVO getDeliveryFee(String prdId) throws RestException {
        DeliveryFeeInfoSVO deliveryFeeSvo = new DeliveryFeeInfoSVO();
        deliveryFeeSvo.setPrdId(prdId);
        RestResponse<DeliveryFeeInfoRVO> deliveryFeeRestResp = productService.getDeliveryFeeInfo(deliveryFeeSvo);
        return objectMapper.convertValue(deliveryFeeRestResp.getData(), DeliveryFeeInfoRVO.class);
    }

    private List<DeliveryFeeInfoRVO> getDeliveryFeeList(List<String> prdIds) throws RestException {
        RestResponse<List<DeliveryFeeInfoRVO>> deliveryFeeRestResp = productService.getDeliveryFeeInfoList(prdIds);
        List<?> rawDataList = deliveryFeeRestResp.getData();

        return rawDataList.stream()
                .map(data -> objectMapper.convertValue(data, DeliveryFeeInfoRVO.class))
                .collect(toList());
    }

    private ProductEvaluationScoreRVO getProductEvaluationScore(String prdId) throws RestException {
        ProductEvaluationScoreSVO prdEvalScrSvo = new ProductEvaluationScoreSVO();
        prdEvalScrSvo.setPrdId(prdId);
        RestResponse<ProductEvaluationScoreRVO> prdEvalScrRestResp = productService.getProductEvaluationScore(prdEvalScrSvo);
        return ProductCommonPresentation.adjustEvaluationScore(prdEvalScrRestResp);
    }

    private boolean isPack(String prdId, String clientMediaType) throws RestException {
        // 팩상품여부 체크
        PackproductSVO packSvo = new PackproductSVO();
        packSvo.setPkprdId(prdId);
        packSvo.setClientMediaType(clientMediaType);

        RestResponse<Boolean> packRestResp = productService.isPack(packSvo);
        return packRestResp.getData();
    }

    private String encodeStr(String str, String enc) {
        try {
            return URLEncoder.encode(str, enc);
        } catch (UnsupportedEncodingException e) {
            log.error(e.getMessage(), e);
        }
        return str;
    }

    @ApiOperation(
            value = "상품 리뷰 평가 항목 및 비율 조회",
            notes = "상품의 리뷰 점수별 비율 및 평가 항목 정보를 조회합니다.",
            response = RestResponse.class
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "리뷰 점수 비율 조회 성공", response = RestResponse.class),
            @ApiResponse(code = 500, message = "오류")
    })
    @PostMapping("/product/reviewScoreRatioList")
    public RestResponse<ProductReviewSummaryRVO> reviewScoreRatioList(@ApiParam(value = "상품 ID", required = true) @RequestParam(name = "prdId") String prdId) throws RestException {
        ProductEvaluationScoreSVO prdEvalScrSvo = new ProductEvaluationScoreSVO();
        prdEvalScrSvo.setPrdId(prdId);
        RestResponse<List<ProductEvaluationScoreRVO>> rvoRatioList = productService.getProductEvaluationRatioScoreList(prdEvalScrSvo);
        RestResponse<ProductEvaluationScoreRVO> rvoMaxRatioInfo = productService.getMaxEvaluationRatioScoreCnt(prdEvalScrSvo);

        ProductEvaluationItemSVO prdEvalItemSvo = new ProductEvaluationItemSVO();
        prdEvalItemSvo.setPrdId(prdId);
        RestResponse<List<ProductEvaluationItemMasterRVO>> prdEvalItemList = productService.getProductEvaluationItemList(prdEvalItemSvo);

        ProductReviewSummaryRVO rvo = new ProductReviewSummaryRVO();
        rvo.setRvoRatioList(rvoRatioList.getData());

        ProductEvaluationScoreRVO maxRatioInfo = convertToProductEvaluationScoreRVO(rvoMaxRatioInfo.getData());
        rvo.setMaxRatioInfo(maxRatioInfo);

        rvo.setPrdEvalItemList(prdEvalItemList.getData());

        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    private ProductEvaluationScoreRVO convertToProductEvaluationScoreRVO(Object data) {
        if (data instanceof LinkedHashMap) {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.convertValue(data, ProductEvaluationScoreRVO.class);
        } else if (data instanceof ProductEvaluationScoreRVO) {
            return (ProductEvaluationScoreRVO) data;
        }
        return null;
    }

    @ApiOperation(
            value = "최근 사진 리뷰 조회",
            notes = "상품의 최근 사진 리뷰 목록을 조회합니다. 미리보기 영역에 노출됩니다.",
            response = RestResponse.class
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "사진 리뷰 미리보기 조회 성공", response = RestResponse.class),
            @ApiResponse(code = 500, message = "오류")
    })
    @PostMapping(value = "/product/recentPhotoReviewList")
    public RestResponse<ProductPhotoReviewRVO> recentPhotoReviewList(@ApiParam(value = "상품 ID", required = true) @RequestParam(name = "prdId") String prdId,
                                                                     @ApiParam(value = "식품,건강용품 여부") @RequestParam(name = "foodlike", required = false) Boolean foodlike) throws RestException {

        ProductPhotoReviewRVO rvo = new ProductPhotoReviewRVO();
        if (foodlike) {
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        }

        checkLogin();
        GoodsAssessmentListSVO reviewSvo = new GoodsAssessmentListSVO();

        reviewSvo.setPrdId(prdId);
        reviewSvo.setDpYn(YN_Y);
        reviewSvo.setDelYn(YN_N);
        reviewSvo.setMdaTpCd(EXPO_MDA_TP_CD_005);
        reviewSvo.setSortOption("recent");

        reviewSvo.setImgAttYn(YN_Y);
        reviewSvo.setCurrentPage(1);
        reviewSvo.setRowsPerList(10);
        reviewSvo.setRowsPerPage(10);

        // KSHOPSR-6581 리뷰를 보려는 고객ID
        final String reviewCstId = SessionUtil.getCstId();
        reviewSvo.setReviewCstId(reviewCstId);


        // 사진 리뷰 목록 조회
        RestResponse<PagingVO<GoodsAssessmentRVO>> photoReviewRestResp = productService.getProductReviewList(reviewSvo);
        PagingVO<GoodsAssessmentRVO> photoReviewRvo = ProductCommonPresentation.adjustReviewList(photoReviewRestResp);
        rvo.setPhotoReviewModel(photoReviewRvo);

        // 개수 조회용 설정
        reviewSvo.setBestGdasYn(YN_N);

        // 전체 리뷰 개수 조회
        reviewSvo.setImgAttYn(YN_N);
        rvo.setTotalReviewCount(productService.getGdasCount(reviewSvo).getData());

        // 사진 리뷰 개수 조회
        reviewSvo.setImgAttYn(YN_Y);
        rvo.setPhotoReviewCount(productService.getGdasCount(reviewSvo).getData());

        rvo.setFoodlike(foodlike);
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(
            value = "상품 리뷰 목록 조회",
            notes = "상품의 리뷰 목록을 다양한 조건으로 필터링하여 조회합니다. 페이징, 정렬, 이미지 유무, 별점 등의 조건을 지원합니다.",
            response = RestResponse.class
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "리뷰 목록 조회 성공", response = RestResponse.class),
            @ApiResponse(code = 500, message = "오류")
    })
    @PostMapping("/product/reviewList")
    public RestResponse<ProductReviewRVO> reviewList(@ApiParam(value = "상품 ID", required = true) @RequestParam(name = "prdId") String prdId,
                                                     @ApiParam(value = "현재 페이지 번호", required = true) @RequestParam(name = "currentPage") int currentPage,
                                                     @ApiParam(value = "정렬 옵션", required = true) @RequestParam(name = "sortOption") String sortOption,
                                                     @ApiParam(value = "리뷰 검색 옵션", required = true) @RequestParam(name = "reviewSearchOption") String reviewSearchOption,
                                                     @ApiParam(value = "이미지 첨부 여부", required = false) @RequestParam(name = "imgAttYn", required = false) String imgAttYn,
                                                     @ApiParam(value = "별점 점수", required = false) @RequestParam(name = "starScore", required = false) long starScore,
                                                     @ApiParam(value = "상품 옵션 배열", required = false) @RequestParam(name = "unitInfo", required = false) String[] unitInfo,
                                                     @ApiParam(value = "상품 옵션 순번", required = false) @RequestParam(name = "unitSeq", required = false) String unitSeq,
                                                     @ApiParam(value = "식품,건강용품 여부", required = false) @RequestParam(name = "foodlike", required = false) Boolean foodlike) throws RestException {

        checkLogin();
        GoodsAssessmentListSVO reviewSvo = new GoodsAssessmentListSVO();
        reviewSvo.setPrdId(prdId);
        reviewSvo.setDpYn(YN_Y);
        reviewSvo.setDelYn(YN_N);
        reviewSvo.setMdaTpCd(EXPO_MDA_TP_CD_005);
        reviewSvo.setBestGdasYn(YN_N);
        reviewSvo.setSortOption(StringUtil.isEmpty(sortOption) ? "useful" : sortOption);

        reviewSvo.setImgAttYn(StringUtil.isEmpty(imgAttYn) ? YN_N : imgAttYn);
        reviewSvo.setStarScore(starScore);
        reviewSvo.setPrdDtlCstId(SessionUtil.getCstId());

        // unitInfo null 체크 추가
        if (unitInfo != null && unitInfo.length >= 4) {
            reviewSvo.setUntDtlYn("".equals(unitInfo[0]) && "".equals(unitInfo[1]) && "".equals(unitInfo[2]) && "".equals(unitInfo[3]) ? "N" : "Y");
            reviewSvo.setUntDtlId1(unitInfo[0]);
            reviewSvo.setUntDtlId2(unitInfo[1]);
            reviewSvo.setUntDtlId3(unitInfo[2]);
            reviewSvo.setUntDtlId4(unitInfo[3]);
        } else {
            reviewSvo.setUntDtlYn("N");
        }

        reviewSvo.setUnitSeq(unitSeq);

        switch (reviewSearchOption) {
            case "normal":
                reviewSvo.setWrtgPntmTpYn(YN_N);
                break;
            case "afterAMonth":
                reviewSvo.setWrtgPntmTpYn(YN_Y);
                break;
            case "photo":
                reviewSvo.setImgAttYn(YN_Y);
                break;
            case "helpful":
                reviewSvo.setRmdYn(YN_Y);
                break;
        }

        // 페이징
        reviewSvo.setCurrentPage(currentPage);
        reviewSvo.setRowsPerList(10);
        reviewSvo.setRowsPerPage(10);

        // KSHOPSR-6581 리뷰를 보려는 고객ID
        final String reviewCstId = SessionUtil.getCstId();
        reviewSvo.setReviewCstId(reviewCstId);

        // 리뷰 목록 조회
        RestResponse<PagingVO<GoodsAssessmentRVO>> reviewRestResp = productService.getProductReviewList(reviewSvo);
        PagingVO<GoodsAssessmentRVO> reviewRvo = ProductCommonPresentation.adjustReviewList(reviewRestResp);

        ProductReviewRVO rvo = new ProductReviewRVO();
        rvo.setReviewModel(reviewRvo);

        // 전체,포토별 개수 (순서 수정)
        reviewSvo.setBestGdasYn(YN_N);

        // 전체 리뷰 개수
        reviewSvo.setImgAttYn(YN_N);
        rvo.setTotalReviewCount(productService.getGdasCount(reviewSvo).getData());

        // 사진 리뷰 개수
        reviewSvo.setImgAttYn(YN_Y);
        rvo.setPhotoReviewCount(productService.getGdasCount(reviewSvo).getData());

        // KSHOPSR-6098 상품평 신고 유형 코드 조회
        CommCodeVO commCodeVO = new CommCodeVO();
        commCodeVO.setCodeGrpId("GDAS_RPT_CLSF_CD");

        List<CommCodeVO> gdasRptTypeList;
        try {
            gdasRptTypeList = productService.getCodeList(commCodeVO);
        } catch (ViewException e) {
            throw new RestException(e.getMessage());
        }

        RestResponse<Integer> gdasIntrCunt = productService.getGdasIntgCunt(reviewSvo);

        rvo.setGdasIntgYn(gdasIntrCunt.getData() > 0 ? "Y" : "N"); // 괄호 수정
        rvo.setGdasRptTypeList(gdasRptTypeList);
        rvo.setSortOption(sortOption);
        rvo.setSearchOption(reviewSearchOption);
        rvo.setFilterOptionYn(reviewSvo.getUntDtlYn());
        rvo.setFilterStar(reviewSvo.getStarScore());
        rvo.setImgAttYn(imgAttYn);
        rvo.setFoodlike(foodlike != null ? foodlike : false);

        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(
            value = "연관 태그 목록 조회",
            notes = "상품의 연관 검색어/태그 목록을 조회합니다. 단일 상품 또는 여러 상품을 대상으로 조회할 수 있습니다.",
            response = RestResponse.class
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "연관 태그 조회 성공", response = RestResponse.class),
            @ApiResponse(code = 500, message = "오류")
    })
    @GetMapping("/product/searchWordList")
    public RestResponse<List<ProductSearchwordDetailRVO>> searchWordList(@ApiParam(value = "단일 상품 ID", required = false) @RequestParam(name = "prdId", required = false) String prdId,
                                                                         @ApiParam(value = "여러 상품 ID 배열", required = false) @RequestParam(name = "prdIds", required = false) String[] prdIds) throws RestException {
        SearchwordSVO svo = new SearchwordSVO();
        svo.setPrdId(prdId);
        svo.setPrdIds(prdIds);

        // 상품 기본정보 조회

        return productService.getProductSearchwordList(svo);
    }

    @ApiOperation(
            value = "상품 문의 목록 조회",
            notes = "상품의 문의 목록을 조회합니다. 페이징 처리 및 완료 상태 필터링, 비밀글 숨김 옵션을 제공합니다.",
            response = RestResponse.class
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "문의 목록 조회 성공", response = RestResponse.class),
            @ApiResponse(code = 500, message = "오류")
    })
    @PostMapping("/product/inquiryList")
    public RestResponse<ProductDetailInquiryRVO> inquiryList(@ApiParam(value = "상품 ID", required = true) @RequestParam(name = "prdId") String prdId,
                                                             @ApiParam(value = "현재 페이지 번호", required = true) @RequestParam(name = "currentPage") int currentPage,
                                                             @ApiParam(value = "답변완료글 여부", required = true) @RequestParam(name = "srPgsStsCd") Boolean srPgsStsCd,
                                                             @ApiParam(value = "비밀글 제외 여부", required = false) @RequestParam(name = "hideSecret", required = false) Boolean hideSecret) throws RestException {
        checkLogin();
        ProductDetailInquiryRVO inquiry = new ProductDetailInquiryRVO();

        ProductInquirySVO svo = new ProductInquirySVO();
        svo.setPrdId(prdId);
        if (hideSecret) {
            svo.setDpYn("Y"); // 공개글만
        }
        // 총 개수
        RestResponse<Integer> totalInqyCount = productService.getPrdInqyCnt(svo);
        inquiry.setTotalInqyCount(totalInqyCount.getData());
        // 목록
        svo.setSrPgsStsCd(srPgsStsCd ? "02" : ""); // SR_PGS_STS_CD_900
        svo.setCstId("");
        svo.setDpYn(hideSecret ? "Y" : null);
        // 페이징
        svo.setCurrentPage(currentPage);
        svo.setRowsPerList(10);
        svo.setRowsPerPage(10);
        svo.setLoginCstId(SessionUtil.getCstId());

        RestResponse<PagingVO<ProductInquiryRVO>> restResp = productService.getPrdInqy(svo);
        PagingVO<ProductInquiryRVO> rvo = objectMapper.convertValue(restResp.getData(), new TypeReference<PagingVO<ProductInquiryRVO>>() {
        });
        if (rvo != null && !rvo.isEmpty()) {
            for (ProductInquiryRVO ele : rvo.getList()) {
                ele.setWebMmrId(ProductCommonPresentation.markStarToPartofId(ele.getWebMmrId()));
                ele.setCngMblTelno(ProductCommonPresentation.markMaskedToTelno(ele.getCngMblTelno()));
                ele.setCngMblTelnoStr(ProductCommonPresentation.markMaskedUserInformation(ele.getWebMmrId(), ele.getCngMblTelno()));
            }
        }
        inquiry.setInquiryList(rvo); //inquiryList
        inquiry.setChkAnswer(srPgsStsCd); // chkAnswer
        inquiry.setChkHideSecret(hideSecret);

        return new RestResponse<>(inquiry, HttpStatus.OK, messageSource);
    }

    @ApiOperation(
            value = "베스트 상품평 목록 조회",
            notes = "상품의 베스트 리뷰 목록을 조회합니다. 상품 ID와 식품/건강용품 여부로 필터링을 지원합니다.",
            response = RestResponse.class
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "베스트 리뷰 목록 조회 성공", response = RestResponse.class),
            @ApiResponse(code = 500, message = "오류")
    })
    @PostMapping("/product/bestReviewList")
    public RestResponse<ProductBestReviewRVO> bestReviewList(
            @ApiParam(value = "상품 ID", required = true) @RequestParam(name = "prdId", required = true) String prdId,
            @ApiParam(value = "식품, 건강용품 여부", required = false) @RequestParam(name = "foodlike", required = false) Boolean foodlike) throws RestException {

        checkLogin();
        ProductBestReviewRVO rvo = new ProductBestReviewRVO();
        // 베스트, 그냥 공통 SVO: reviewSvo
        GoodsAssessmentListSVO reviewSvo = new GoodsAssessmentListSVO();
        // 평점
        ProductEvaluationScoreRVO prdEvalScrRvo = getProductEvaluationScore(prdId);
        rvo.setPrdEvalScrRvo(prdEvalScrRvo);

        // 10점만점 → 5점 만점 평점으로 변경
        if (prdEvalScrRvo != null) {
            double result = Math.floor(((double) prdEvalScrRvo.getGdasAvgScr() / 20) * 10) / 10;
            rvo.setTotalStarScore(String.valueOf(result));
        }

        // 베스트상품평목록
        reviewSvo.setPrdId(prdId);
        reviewSvo.setDpYn(YN_Y);
        reviewSvo.setDelYn(YN_N);
        reviewSvo.setMdaTpCd(EXPO_MDA_TP_CD_005);
        reviewSvo.setSortOption("recent");

        reviewSvo.setBestGdasYn(YN_Y);
        reviewSvo.setImgAttYn(YN_N);
        reviewSvo.setCurrentPage(1);
        reviewSvo.setRowsPerList(100);
        reviewSvo.setRowsPerPage(10);

        final String reviewCstId = SessionUtil.getCstId();
        reviewSvo.setReviewCstId(reviewCstId);

        RestResponse<PagingVO<GoodsAssessmentRVO>> bestReviewRestResp = productService.getProductReviewList(reviewSvo);
        PagingVO<GoodsAssessmentRVO> bestReviewRvo = ProductCommonPresentation.adjustReviewList(bestReviewRestResp);
        rvo.setBestReviewModel(bestReviewRvo);

        reviewSvo.setBestGdasYn(YN_N);
        reviewSvo.setImgAttYn(YN_N);
        rvo.setTotalReviewCount(productService.getGdasCount(reviewSvo).getData());

        reviewSvo.setImgAttYn(YN_Y);
        rvo.setPhotoReviewCount(productService.getGdasCount(reviewSvo).getData());


        rvo.setFoodlike(foodlike);
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(
            value = "선택 프로모션 혜택 재계산",
            notes = "상품 상세에서 사용자가 선택한 프로모션에 따라 혜택을 재계산합니다.",
            response = RestResponse.class
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "혜택 재계산 성공", response = RestResponse.class),
            @ApiResponse(code = 500, message = "오류")
    })
    @PostMapping("/product/calculateBenefits")
    public RestResponse<DiscountSelectionResult> calculateBenefits(
            @ApiParam(value = "사용자 선택 프로모션 정보", required = true) @RequestBody UserDiscountSelectionRequest request) {
        DiscountSelectionResult result = userSelectionDiscountService.calculateDiscountByUserSelection(request);
        return new RestResponse<>(result, HttpStatus.OK, messageSource);
    }

    @ApiOperation(
            value = "쿠폰 다운로드  혜택 재계산",
            notes = "상품 상세에서 사용자가 쿠폰을 다운로드 받은 후 혜택을 재계산합니다.",
            response = RestResponse.class
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "혜택 재계산 성공", response = RestResponse.class),
            @ApiResponse(code = 500, message = "오류")
    })
    @PostMapping("/product/getCouponBenefits")
    public RestResponse<CouponBenefitRVO> getCouponBenefits(@RequestBody CouponBenefitSVO request) {
        checkLogin();
        CouponBenefitRVO rvo = new CouponBenefitRVO();
        ProductWithRelevantInfoRVO newProductModel = request.getProductModel();
        PromotionResponse promotion = productCouponService.getApplyPromotionList(request);
        ProductWithRelevantInfoRVO couponInfo = new ProductWithRelevantInfoRVO();
        try {
            couponInfo = productService.getCpnInfoByPrdEnhanced(request.getSvo(), request.getProductModel());
        } catch (RestException e) {
            log.error("getCouponBenefits getCpnInfoByPrdEnhanced error: {}", e.getMessage());
        }

        rvo.setCpnInfo(couponInfo);

        ProductDiscountDataParams dataParams = new ProductDiscountDataParams();

        if (request.getUserPointAmount() != null) {
            dataParams.setUserPointAmount(request.getUserPointAmount());
        } else {
            dataParams.setUserPointAmount(BigDecimal.ZERO);
        }
        dataParams.setInnerCircle(request.isInnerCircle());


        dataParams.setSvo(request.getSvo());
        dataParams.setCpnInfo(couponInfo);
        dataParams.setCardDiscountList(promotion.getCardDiscountList());
        dataParams.setPayboocMoneyPayYn(request.getPayboocMoneyPayYn());
        dataParams.setProductModel(request.getProductModel());
        dataParams.setPointUsable(request.getProductModel().isPointUsable());
        DiscountSelectionResult selectionData = productDiscountDataService.createDiscountSelectionData(dataParams);

        newProductModel.setOriginalPrice(selectionData.getOriginalPrice());
        newProductModel.setLowestPrice(selectionData.getLowestPrice());
        newProductModel.setDiscountRate(selectionData.getBasicDiscountRate());

        newProductModel.getPromotion().setDiscountSelectionData(selectionData);
        newProductModel.getPromotion().setDownloadCouponList(promotion.getDownloadCouponList());

        rvo.setPromotionSupport(new ProductPromotionSupport(promotion, request.getProductModel().getOriginalPrice()));
        rvo.setProductModel(newProductModel);

        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    private ProductSVO createCalculationSvo(ProductWithRelevantInfoRVO productModel) {
        ProductSVO calculationSvo = new ProductSVO();
        calculationSvo.setLowestPrice(productModel.getLowestPrice());
        calculationSvo.setPrsPc(productModel.getPromotion().getTargetRvo().getPrsPc());
        calculationSvo.setSrcngMdaTpCd(productModel.getSrcngMdaTpCd());
        calculationSvo.setPrdSpTpCd(productModel.getPrdSpTpCd());
        calculationSvo.setPrdCpnUseImpssYn(productModel.getPrdCpnUseImpssYn());

        // 기타 필요한 필드들...
        calculationSvo.setPrdClsId(productModel.getPrdClsId());
        calculationSvo.setCtgrCdId(productModel.getCtgrCdId());
        calculationSvo.setBrndId(productModel.getBrndId());
        calculationSvo.setDlrId(productModel.getDlrId());
        calculationSvo.setMdId(productModel.getMdId());
        calculationSvo.setPkprdId(productModel.getPkprdId());

        return calculationSvo;
    }

    private String getAdultProductRedirectType(boolean isLogin) {
        if (!isLogin) {
            return "login";
        }
        if (!SessionUtil.getCheckAdltCrtf()) {
            return "adult";
        }
        return null;
    }

    private ProductRedirectRVO createRedirectResponse(HttpServletRequest request, String redirectType, String redirectId) {
        Map<String, String[]> paramMap = request.getParameterMap();
        StringBuffer sbParams = new StringBuffer();

        for (String key : paramMap.keySet()) {
            for (String value : paramMap.get(key)) {
                // pack 타입일 때만 인코딩 처리
                if ("pack".equalsIgnoreCase(redirectType) && needsEncoding(key)) {
                    value = encodeStr(value, "UTF-8");
                }
                sbParams.append(StringUtils.isEmpty(sbParams) ? "?" : "&");
                sbParams.append(String.format("%s=%s", key, value));
            }
        }

        ProductRedirectRVO redirectRvo = new ProductRedirectRVO();
        redirectRvo.setNeedRedirect(true);
        redirectRvo.setRedirectType(redirectType);
        redirectRvo.setRedirectId(redirectId);
        redirectRvo.setRedirectParams(sbParams.toString());

        return redirectRvo;
    }

    private boolean needsEncoding(String key) {
        return "tmplNm".equals(key) || "dpCrnNm".equals(key) || "gaGnbNm".equals(key);
    }

    /**
     * 쿠폰의 사용기간 유효성을 검증하는 메서드
     *
     * @param coupon 검증할 쿠폰
     * @return 현재 시점에서 사용 가능한 쿠폰인지 여부
     */
    private boolean isCouponUsable(CouponRVO coupon) {
        Date now = new Date();
        Date endDateTime = coupon.getOrgCpnUsePssClDtm();

        if (endDateTime == null) {
            return true;
        }

        return !now.after(endDateTime);
    }

    /**
     * 클라이언트 매체 타입과 요청 파라미터에 따라 매체 코드들을 설정합니다.
     *
     * @param clientMediaType 클라이언트 매체 타입
     * @param p_ordMdaTpCd    파라미터로 전달된 주문 매체 타입 코드
     * @param p_slMdaTpCd     파라미터로 전달된 판매 매체 구분 코드
     * @param p_mediaCode     파라미터로 전달된 매체 코드
     * @param p_orderMedia    파라미터로 전달된 주문 매체
     * @return Map - ordMdaTpCd, slMdaTpCd, mdaCd
     */
    private Map<String, String> setupMediaCodes(String clientMediaType, String p_ordMdaTpCd, String p_slMdaTpCd, String p_mediaCode, String p_orderMedia) {
        boolean isEC = EC.equals(clientMediaType);
        String ordMdaTpCd = isEC ? ORD_MDA_CD_WEB : ORD_MDA_CD_MOB;
        String slMdaTpCd = isEC ? SL_MDA_TP_CD_61 : SL_MDA_TP_CD_65;
        String mdaCd = "";

        // 파라미터로 전달된 값이 있으면 오버라이드
        if (StringUtils.isNotEmpty(p_slMdaTpCd)) {
            slMdaTpCd = p_slMdaTpCd;
        }
        if (StringUtils.isNotEmpty(p_ordMdaTpCd)) {
            ordMdaTpCd = p_ordMdaTpCd;
        }
        if (StringUtils.isNotEmpty(p_mediaCode)) {
            mdaCd = p_mediaCode;
        }
        if (StringUtils.isNotEmpty(p_orderMedia)) {
            ordMdaTpCd = p_orderMedia;
        }

        Map<String, String> result = new HashMap<>();
        result.put("ordMdaTpCd", ordMdaTpCd);
        result.put("slMdaTpCd", slMdaTpCd);
        result.put("mdaCd", mdaCd);

        return result;
    }
}
