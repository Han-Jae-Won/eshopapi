package com.kth.nkshop.emc.dsp.web.controller.emc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.controller.DefaultEMCController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.dsp.web.service.BuzzniSearchService;
import com.kth.nkshop.emc.dsp.web.service.DisplayEMCService;
import com.kth.nkshop.emc.dsp.web.service.ProductService;
import com.kth.nkshop.emc.dsp.web.service.RecommendMCService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryBannerRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryEmcRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryMainSVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryMainTabInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoAddInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.GftsPopularBrndRVO;
import com.kth.nkshop.emtc.domain.dsp.display.BuzzniRecommendSVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspBroadcastRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspBroadcastSVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspCrnMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspPageRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspPgmRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspPgmSVO;
import com.kth.nkshop.emtc.domain.dsp.display.GnbRVO;
import com.kth.nkshop.emtc.domain.dsp.display.GnbSVO;
import com.kth.nkshop.emtc.domain.dsp.display.RecommendProductSVO;
import com.kth.nkshop.emtc.domain.dsp.display.RecommendRVO;
import com.kth.nkshop.emtc.domain.dsp.display.RecommendSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.product.ComponentProductWithUnitRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryByRecommendCateRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanCmntRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanCmntSVO;
import com.kth.nkshop.emtc.domain.dsp.search.BuzzniRecoPrdRVO;
import com.kth.nkshop.emtc.domain.dsp.search.BuzzniRecommendRVO;
import com.kth.nkshop.emtc.domain.dsp.search.PopularProductRVO;
import com.kth.nkshop.emtc.domain.dsp.search.PopularProductSVO;
import com.kth.nkshop.emtc.domain.dsp.search.ProductSearchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.ProductSearchSVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;
import com.kth.nkshop.emtc.dsp.api.model.GradeExpoMmrClsfCdEnum;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MMR_CLSF_CD_003;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_N;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;

@Slf4j
@RestController
@RequestMapping(value = "web/emc")
@RequiredArgsConstructor
public class DisplayEMCController extends DefaultEMCController {
    private final DisplayEMCService displayEMCService;
    private final BuzzniSearchService buzzniSearchService;
    private final StaticUrlManager staticUrlManager;
    @Autowired
    private MessageSource messageSource;

    @Value("${img.root.path[0]}") // TODO: [0] 이거 빼야 하는데 에러나서 일단 넣어둠. 안책임한테 확인할 것
    private String tobeImageHost;

    private final RecommendMCService recommendService;

    private final ProductService productService;

    private final ObjectMapper objectMapper;

    public static final int MIN_RECOMMEND_PRODUCT_COUNT = 4;

    @ApiOperation(value = "GNB 목록 조회", notes = "GNB 목록을 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = GnbRVO[].class)
    })
    @GetMapping("/display/gnb")
    public RestResponse<List<GnbRVO>> getGnbList(@RequestParam String dmTpCd, HttpServletRequest request) {
        checkLogin();
        String deviceTp = DeviceUtil.getDevice(request);
        try {
            List<GnbRVO> gnbList = Optional.ofNullable(displayEMCService.getGnbList(dmTpCd, deviceTp))
                    .orElse(Collections.emptyList());
            return new RestResponse<>(gnbList, HttpStatus.OK, messageSource);
        } catch (RestException e) {
            log.error("GNB 목록 조회 error : {}", e.getMessage(), e);
            return new RestResponse<>( HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }

    @ApiOperation(value = "GNB 목록 조회", notes = "GNB 목록을 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = GnbRVO[].class)
    })
    @PostMapping(value = "/display/gnbInfo")
    public RestResponse<List<GnbRVO>> getGnbInfo(@RequestBody GnbSVO gnbSVO, HttpServletRequest request) {
        checkLogin();
        String deviceTp = DeviceUtil.getDevice(request);
        gnbSVO.setExpoChnlTpCd(deviceTp);
        try {
            List<GnbRVO> gnbList = Optional.ofNullable(displayEMCService.getGnbInfo(gnbSVO))
                    .orElse(Collections.emptyList());
            return new RestResponse<>(gnbList, HttpStatus.OK, messageSource);
        } catch (RestException e) {
            log.error("GNB 목록 조회 error : {}", e.getMessage(), e);
            return new RestResponse<>( HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }

    @ApiOperation(value = "전시 페이지 정보 조회", notes = "전시 페이지 정보를 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = DspPageRVO.class),
            @ApiResponse(code = 710, message = "준비중이거나 종료된 기획전입니다."),
            @ApiResponse(code = 711, message = "노출 허용되는 매체들을 나열한 문자열(예 :PC, 모바일 웹)"),
            @ApiResponse(code = 901, message = "노출 허용되는 회원등급들을 나열한 문자열(예: VVIP, VIP, GOLD)"),
            @ApiResponse(code = 902, message = "노출 허용되는 회원종류의 문자열(예: 페이북 회원)"),
    })
    @GetMapping("/display/page/{dpPageId}")
    public RestResponse<DspPageRVO> getDspPageInfo(@PathVariable("dpPageId") String dpPageId,
                                                   @RequestParam(value = "from") String from,
                                                   HttpServletRequest request) throws RestException {
        checkLogin();
        String deviceTp = DeviceUtil.getDevice(request);
        String clntIp = DeviceUtil.getClntIp(request);

        return displayEMCService.getDspPageInfo(dpPageId, deviceTp, from, clntIp);
    }

    @ApiOperation(value = "전시 구좌 상세 조회", notes = "전시페이지구좌ID로 구좌 상세 정보를 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = DspCrnMasterRVO.class)
    })
    @GetMapping("/display/crn/{dpPageCrnId}")
    public RestResponse<DspCrnMasterRVO> getCrnDetail(@PathVariable String dpPageCrnId,
                                                      @RequestParam(value = "from") String from,
                                                      @RequestParam(value = "broadcastRefresh", required = false, defaultValue = "false") Boolean broadcastRefresh,
                                                      HttpServletRequest request) throws RestException {
        checkLogin();

        //디바이스 타입
        String deviceTp = DeviceUtil.getDevice(request);

        // 페이북 여부 (뱃지)
        String payboocYn = YN_N;
        String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
        if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
            payboocYn = YN_Y;
        }

        //제휴 ID (뱃지)
        String allCoId = YN_Y.equals(payboocYn) ? allianceCode : SessionUtil.getWithCode();

        return displayEMCService.getCrnInfo(dpPageCrnId, deviceTp, allCoId, from, broadcastRefresh);
    }

    @ApiOperation(value = "전시 구좌 PGM 상세 조회", notes = "전시 구좌 PGM 상세 정보를 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = DspCrnMasterRVO.class)
    })
    @GetMapping("/display/crn/pgm")
    public RestResponse<List<DspPgmRVO>> getCrnPgmDetail(DspPgmSVO dspPgmSVO, HttpServletRequest request) throws RestException {
        checkLogin();
        String deviceTp = DeviceUtil.getDevice(request);
        try {
            List<DspPgmRVO> dspPgmList = Optional.ofNullable(displayEMCService.getCrnPgmDetail(dspPgmSVO, deviceTp))
                    .orElse(Collections.emptyList());
            return new RestResponse<>(dspPgmList, HttpStatus.OK, messageSource);
        } catch (RestException e) {
            log.error("전시 구좌 PGM 상세 조회 error : {}", e.getMessage(), e);
            return new RestResponse<>( HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }


    @ApiOperation(value = "전시 PGM 리뷰 목록 조회", notes = "전시 PGM 리뷰 목록을 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = RvwSpecialplanCmntRVO.class)
    })
    @GetMapping("/display/pgmRvwList")
    public RestResponse<PagingVO<RvwSpecialplanCmntRVO>> getPgmRvwList(RvwSpecialplanCmntSVO svo) throws RestException {
        checkLogin();

        PagingVO<RvwSpecialplanCmntRVO> rvwCmntList = displayEMCService.getPgmRvwList(svo);
        return new RestResponse<>(rvwCmntList, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "전시 카테고리 메뉴 목록 조회", notes = "전시 카테고리 메뉴 목록 조회 API", response = DisplayCategoryMainTabInfoRVO.class)
    @GetMapping("/display/categoryMainTabInfo")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록", response = DisplayCategoryMainTabInfoRVO.class) })
    public RestResponse<DisplayCategoryMainTabInfoRVO> categoryMainTab(HttpServletRequest request, DisplayCategoryMainSVO displayCategoryMainSVO) throws RestException {
        DisplayCategoryMainTabInfoRVO displayCategoryMainTabInfoRVO = displayEMCService.categoryMainTabInfo(request, displayCategoryMainSVO);
        return new RestResponse<>(displayCategoryMainTabInfoRVO, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "전시 카테고리 랭킹 상품 조회", notes = "전시 카테고리 랭킹 상품 조회 API", response = ProductSummaryRVO.class)
    @GetMapping("/display/getRankingProductSummary")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록", response = ProductSummaryRVO.class) })
    public RestResponse<List<ProductSummaryRVO>> getRankingProductSummary(HttpServletRequest request, DisplayCategoryMainSVO displayCategoryMainSVO) throws RestException {
        List<ProductSummaryRVO> rankingProductList = displayEMCService.getRankingProductSummary(request, displayCategoryMainSVO);
        return new RestResponse<>(rankingProductList, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "카테고리 메인배너 목록 조회", notes = "카테고리 메인배너 목록 조회 API", response = CommInfoAddInfoRVO.class)
    @GetMapping("/display/getCategoryMainBannerList")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록", response = CommInfoAddInfoRVO.class) })
    public RestResponse<List<CommInfoAddInfoRVO>> getCategoryMainBannerList() throws RestException {
        List<CommInfoAddInfoRVO> categoryMainBannerList = displayEMCService.getCategoryMainBannerList();
        return new RestResponse<>(categoryMainBannerList, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "1뎁스 전시 카테고리 조회", notes = "1뎁스 전시 카테고리 조회 API", response = DisplayCategoryEmcRVO.class)
    @GetMapping("/display/displayCategoryTemplate")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록", response = DisplayCategoryRVO.class) })
    public RestResponse<DisplayCategoryEmcRVO> displayCategoryTemplate(HttpServletRequest request, HttpServletResponse response, DisplayTemplateSVO templateSvo) throws RestException {
        checkLogin();
        DisplayCategoryEmcRVO displayCategoryEmcRVO  = displayEMCService.displayCategoryTemplate(request, templateSvo);
        return new RestResponse<>(displayCategoryEmcRVO, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "전시카테고리 배너 목록 조회", notes = "전시카테고리 배너 목록 조회 API", response = DisplayCategoryBannerRVO.class)
    @GetMapping("/display/getCategoryBannerList")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록", response = DisplayCategoryBannerRVO.class) })
    public RestResponse<List<DisplayCategoryBannerRVO>> getCategoryBannerList(
            HttpServletRequest request,
            DisplayTemplateSVO templateSVO) throws RestException {
        checkLogin();
        String deviceTp = DeviceUtil.getDevice(request);
        return new RestResponse<>(displayEMCService.getCategoryBannerList(deviceTp, templateSVO), HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "전시카테고리 베스트상품 조회", notes = "전시카테고리 베스트 상품 조회 API", response = ProductSummaryRVO.class)
    @GetMapping("/display/getBestProductSummary")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록", response = ProductSummaryRVO.class) })
    public RestResponse<PagingVO<ProductSummaryRVO>> getBestProductSummary(HttpServletRequest request, HttpServletResponse response, DisplayTemplateSVO templateSVO) throws RestException {
        checkLogin();
        return new RestResponse<>(displayEMCService.getBestProductSummary(request, templateSVO), HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "버즈니 조회", notes = "버즈니 조회 API", response = ProductSearchRVO.class)
    @GetMapping("/display/buzzniSearch")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록", response = ProductSearchRVO.class) })
    public RestResponse<ProductSearchRVO> buzzniSearch(HttpServletRequest request, SearchSVO searchSvo, ProductSearchSVO buzzniSearchSvo) {
        String ctgrCdId = StringUtil.defaultString(request.getParameter("ctgrCdId"), "");
        ProductSearchRVO buzzniSearchRVO = displayEMCService.buzzniSearch(ctgrCdId, searchSvo, buzzniSearchSvo, request);
        return new RestResponse<>(buzzniSearchRVO, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "기프티쇼 인기 브랜드 목록 조회", notes = "기프티쇼 인기 브랜드 목록 조회 API", response = GftsPopularBrndRVO.class)
    @GetMapping("/display/getGiftshowPopularBrandList")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록", response = GftsPopularBrndRVO.class) })
    public RestResponse<List<GftsPopularBrndRVO>> getGiftshowPopularBrandList() throws RestException {
        List<GftsPopularBrndRVO> gftsPopularBrndRVOList = displayEMCService.getGiftshowPopularBrandList();
        return new RestResponse<>(gftsPopularBrndRVOList, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "기프티쇼 카테고리별 브랜드정보 조회", notes = "기프티쇼 카테고리별 브랜드정보 조회 API", response = GftsPopularBrndRVO.class)
    @GetMapping("/display/getGiftshowBrandInfoList")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록", response = GftsPopularBrndRVO.class) })
    public RestResponse<List<GftsPopularBrndRVO>> getGiftshowBrandInfoList(@RequestParam String ctgrCdId) throws RestException {
        List<GftsPopularBrndRVO> responseList = displayEMCService.getGiftshowBrandInfoList(ctgrCdId);
        return new RestResponse<>(responseList, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "구좌 베스트상품 조회", notes = "구좌 베스트 상품 조회 API", response = ProductSummaryRVO.class)
    @GetMapping("/display/crn/getBestProductSummary")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록", response = ProductSummaryRVO.class) })
    public RestResponse<PagingVO<ProductSummaryRVO>> getCrnBestProductSummary(HttpServletRequest request, HttpServletResponse response, DisplayTemplateSVO templateSVO) throws RestException {
        checkLogin();
        return new RestResponse<>(displayEMCService.getCrnBestProductSummary(request, templateSVO), HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "추천 상품 요약 정보 조회", notes = "추천 상품 요약 정보 조회 API", response = ProductSummaryRVO.class)
    @PostMapping("/display/recommendProductSummaryList")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록", response = ProductSummaryRVO.class) })
    public RestResponse<RecommendRVO> recommendProductSummaryList(HttpServletRequest request,
                                                                  @RequestBody RecommendSVO svo) throws RestException {
        checkLogin();
        RecommendRVO recommendRVO = new RecommendRVO();

        // 페이북 여부 (뱃지)
        String payboocYn = YN_N;
        String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
        String requestUrl = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        if (requestUrl.contains("/specialplan/alliance/detail") && StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
            payboocYn = YN_Y;
        }

        //제휴 ID (뱃지)
        String allCoId = YN_Y.equals(payboocYn) ? allianceCode : SessionUtil.getWithCode();

        // NKSHOPB2C-22636 60. "최근 본 상품과 비슷한 상품"(홈 구좌, 상품 상세) 노출 제한 제거 : 5개 미만인 경우에도 결과 노출
        if (!"recentPrdRmdList".equals(svo.getDivId())  && !"productRecentPrdRmdList".equals(svo.getDivId())) {
            if (CollectionUtils.isEmpty(svo.getGoodsList()) || svo.getGoodsList().size() <= MIN_RECOMMEND_PRODUCT_COUNT) {
                // 5개 미만 또는 null → 상품 없음
                recommendRVO.setHasProduct("N");
                return new RestResponse<>(recommendRVO, HttpStatus.OK, messageSource);
            }
        }

        List<RecommendProductSVO> prdList = new ArrayList<RecommendProductSVO>();
        if(svo != null &&
                ("recentPrdRmdList".equals(svo.getDivId()) ||
                "myRecentPrdRmdList".equals(svo.getDivId()) ||
                "productRecentPrdRmdList".equals(svo.getDivId()) ||
                "myWishPrdRmdList".equals(svo.getDivId()))) {
            prdList = svo.getGoodsList();
        } else if(!(svo == null || svo.getGoodsList() == null || svo.getGoodsList().size() == 0)){
            prdList = svo.getGoodsList();
        }

        ProductSummarySVO svo2 = new ProductSummarySVO();
        List<String> prdIds = new ArrayList<String>();
        List<String> recentPrdIds = new ArrayList<String>();

        // 회원등급
        String cstGdTpCd = SessionUtil.getCstGdTpCd();
        String gradeExpoMmrClsfCd = GradeExpoMmrClsfCdEnum.toEnum(cstGdTpCd, SessionUtil.getCstClsfCd()).getCode();
        svo2.setGradeExpoMmrClsfCd(gradeExpoMmrClsfCd);

        ///뱃지 정보를 위한 정보들 세팅
        if(StringUtil.isNotEmpty(svo.getDpCrnNo())) {
            svo2.setDpCrnNo(svo.getDpCrnNo());
        }
        svo2.setClientMediaType(ClientMediaType.chooseTypeByDevice(DeviceUtil.getDevice(request)));
        svo2.setAllCoId(allCoId);

        if(!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
            if(EXPO_MMR_CLSF_CD_003.equals(SessionUtil.getCstClsfCd()) && YN_Y.equals(SessionUtil.getEmYn())) {
                svo2.setExpoMmrClsfCd("099");	// 노출회원유형 : 임직원 + 15요금제회원
            }else {
                svo2.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
            }
        } else {
            svo2.setExpoMmrClsfCd("001");
        }

        if(prdList != null && prdList.size() > 0) {
            for(RecommendProductSVO recPrd:prdList) {
                prdIds.add(recPrd.getGoodsCd());
            }
            svo2.setPrdIds(prdIds);
        }

        List<HashMap<String, String>> recentPrdList = new ArrayList<HashMap<String, String>>();
        // 최근 본 상품 추천인 경우
        if("recentPrdRmdList".equals(svo.getDivId()) || "myRecentPrdRmdList".equals(svo.getDivId()) ||
                "productRecentPrdRmdList".equals(svo.getDivId()) || "myWishPrdRmdList".equals(svo.getDivId())) {
            if(null != svo.getRecentPrdList()) {
                if (svo.getRecentPrdList().size() > 0) {
                    int rPrdCount = 1;
                    for (String rPrd : svo.getRecentPrdList()) {
                        if (rPrdCount > 10) break;
                        String[] prdDetail = rPrd.split("\\|");
                        HashMap<String, String> prdMap = new HashMap<String, String>();
                        if ("myWishPrdRmdList".equals(svo.getDivId())) {
                            if (prdDetail[1].indexOf(tobeImageHost) < 0)
                                prdDetail[1] = tobeImageHost + prdDetail[1];
                            prdMap.put("prdId", prdDetail[0]);
                            prdMap.put("prdImg", prdDetail[1]);
                            prdMap.put("prdNm", prdDetail[2]);
                        } else {
                            if (prdDetail[2].indexOf(tobeImageHost) < 0) prdDetail[2] = tobeImageHost + prdDetail[2];
                            prdMap.put("prdId", prdDetail[0]);
                            prdMap.put("prdImg", prdDetail[2]);
                            prdMap.put("prdNm", prdDetail[3]);
                        }
                        recentPrdList.add(prdMap);
                        rPrdCount++;
                    }
                }
            }
            if(prdIds.size() > 0) recentPrdIds.addAll(prdIds);
            recentPrdIds.add(0, svo.getRecentPrdId());
            svo2.setPrdIds(recentPrdIds);
            svo2.setDivId(svo.getDivId());
        }

        if("bestPrdRmdList".equals(svo.getDivId()) ||
           "specialplanPrdRmdList".equals(svo.getDivId()) ||
           "fashionPrdRmdList".equals(svo.getDivId()) ||
           "mypagePrdRmdList".equals(svo.getDivId())) // 추천 상품 최대 갯수 30개 위한 추가
         {
            if(!StringUtil.isEmpty(SessionUtil.getCstId())) {
                svo2.setCstId(SessionUtil.getCstId());
            }
            svo2.setFrom(CodeConstants.CRN_ITM_EXPO_CLSF_CD_028);
            svo2.setDivId(svo.getDivId());
        }

        List<ProductSummaryByRecommendCateRVO> recommendCateByProductList = new ArrayList<ProductSummaryByRecommendCateRVO>();
        if("cateByPrdRmdList".equals(svo.getDivId())) {
            recommendCateByProductList = recommendService.getRecommendCateProductSummaryList(svo2);
            if(recommendCateByProductList != null && recommendCateByProductList.size() > MIN_RECOMMEND_PRODUCT_COUNT) {
                recommendRVO.setHasProduct("Y");
                recommendRVO.setCampaignKey(svo.getCampaignKey());
                recommendRVO.setAlgorithmCd(svo.getAlgorithmCd());
                recommendRVO.setRecentPrdList(prdIds);
                recommendRVO.setDivId(svo.getDivId());
                recommendRVO.setProductsummaryData(recommendCateByProductList);
                return new RestResponse<>(recommendRVO, HttpStatus.OK, messageSource);
            }else {
                return new RestResponse<>(recommendRVO, HttpStatus.OK, messageSource);
            }
        }

        List<ProductSummaryRVO> recommendProductList = recommendService.getRecommendProductSummaryList(svo2);

        if(recommendProductList != null && !recommendProductList.isEmpty()) {
            // NKSHOPB2C-22636 60. "최근 본 상품과 비슷한 상품"(홈 구좌, 상품 상세) 노출 제한 제거 : 5개 미만인 경우에도 결과 노출
            if(!"recentPrdRmdList".equals(svo.getDivId()) && !"productRecentPrdRmdList".equals(svo.getDivId()) && recommendProductList.size() <= MIN_RECOMMEND_PRODUCT_COUNT) {
                recommendRVO.setHasProduct("N");
            } else {
                recommendRVO.setHasProduct("Y");
                recommendRVO.setCampaignKey(svo.getCampaignKey());
                recommendRVO.setAlgorithmCd(svo.getAlgorithmCd());
                recommendRVO.setRecentPrdList(prdIds);
                recommendRVO.setDpCrnNm(svo.getDpCrnNm());

                recommendRVO.setProductsummaryData(recommendCateByProductList);
                recommendRVO.setRecommendProductList(recommendProductList);
                return new RestResponse<>(recommendRVO, HttpStatus.OK, messageSource);
            }
        } else {
            recommendRVO.setHasProduct("N");
        }
        return new RestResponse<>(recommendRVO, HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "편성표 조회", notes = "편성표 정보를 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = DspBroadcastRVO.class)
    })
    @GetMapping("/display/broadcast")
    public RestResponse<DspBroadcastRVO> getBroadCastList(
            DspBroadcastSVO dspBroadcastSVO,
            @RequestParam(value = "broadcastRefresh", required = false, defaultValue = "false") Boolean broadcastRefresh,
            HttpServletRequest request) throws RestException {
        checkLogin();
        String deviceTp = DeviceUtil.getDevice(request);

        return displayEMCService.getBroadCastInfo(dspBroadcastSVO, deviceTp, broadcastRefresh);
    }

    @ApiOperation(value = "버즈니 추천 상품 목록 조회", notes = "버즈니 추천 상품 목록 조회 API", response = RecommendRVO.class)
    @PostMapping("/display/getBuzzniRecommendProductList")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록", response = RecommendRVO.class) })
    public RestResponse<RecommendRVO> buzzniRecommendProductList(@RequestBody BuzzniRecommendSVO svo, HttpServletRequest request) throws RestException {

        // prdId 필수 영역 관련 방어로직
        String prdId = svo.getPrdId();
        String divId = svo.getDivId();
        String dlgPrdId = "";

        boolean isEmptyPrdId =
                prdId == null || prdId.trim().isEmpty();

        boolean requiresPrdId =
                "thisPrdRmd".equals(divId) ||
                "tvPlusShoppingPrd".equals(divId) ||
                "homeshoppingRelated".equals(divId) ||
                "giftishowRelated".equals(divId) ||
                "tvShoppingPrd".equals(divId);

        if (isEmptyPrdId && requiresPrdId) {
            RecommendRVO emptyRecommendRvo = new RecommendRVO();
            emptyRecommendRvo.setHasProduct("N");
            return new RestResponse<>(emptyRecommendRvo, HttpStatus.OK, messageSource);
        }

        String isPackYn = null != svo.getIsPackYn() ? svo.getIsPackYn() : "N";

        if("Y".equals(isPackYn)) {
            PackproductSVO packSvo = new PackproductSVO();
            packSvo.setCstId(SessionUtil.getCstId());
            packSvo.setSessionCstClsfCd(SessionUtil.getCstClsfCd());
            packSvo.setClientMediaType(ClientMediaType.chooseTypeByDevice(DeviceUtil.getDevice(request)).toString());
            packSvo.setPkprdId(svo.getPrdId());

            RestResponse<PackproductRVO> packProductRvo = productService.getPackproduct(packSvo);

            PackproductRVO packproductRVO = objectMapper.convertValue(packProductRvo.getData(), PackproductRVO.class);

            if(null != packproductRVO.getStructure()){
                for(ComponentProductWithUnitRVO item : packproductRVO.getStructure().getComponentProductList()){
                    if(item.getDlgPrdYn().equals("Y")){
                        dlgPrdId = item.getPrdId();
                        break;
                    }
                }
            }else{
                RecommendRVO emptyRecommendRvo = new RecommendRVO();
                emptyRecommendRvo.setHasProduct("N");
                return new RestResponse<>(emptyRecommendRvo, HttpStatus.OK, messageSource);
            }
        }

        RecommendRVO recommendRVO = new RecommendRVO();
        ProductSearchSVO buzzniSearchSVO = new ProductSearchSVO();
        if("".equals(dlgPrdId)){
            buzzniSearchSVO.setPid(svo.getPrdId());
        }else{
            buzzniSearchSVO.setPid(dlgPrdId);
        }
        buzzniSearchSVO.setDeviceId(svo.getDeviceId());
        buzzniSearchSVO.setLimit(svo.getLimit());
        buzzniSearchSVO.setType(svo.getDivId());

        String cstGdTpCd = SessionUtil.getCstGdTpCd();
        String gradeExpoMmrClsfCd = GradeExpoMmrClsfCdEnum.toEnum(cstGdTpCd, SessionUtil.getCstClsfCd()).getCode();
        buzzniSearchSVO.setGradeExpoMmrClsfCd(gradeExpoMmrClsfCd);
        buzzniSearchSVO.setUserId(svo.getUserId());

        RestResponse<BuzzniRecommendRVO> buzzniSearchRVO = displayEMCService.getBuzzniRecommendProductList(buzzniSearchSVO);
        ProductSummarySVO svo2 = new ProductSummarySVO();
        List<String> prdIds = new ArrayList<String>();

        svo2.setDivId(divId);

        if(!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
            if(EXPO_MMR_CLSF_CD_003.equals(SessionUtil.getCstClsfCd()) && YN_Y.equals(SessionUtil.getEmYn())) {
                svo2.setExpoMmrClsfCd("099");	// 노출회원유형 : 임직원 + 15요금제회원
            }else {
                svo2.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
            }
        } else {
            svo2.setExpoMmrClsfCd("001");
        }

        svo2.setExempPrdYn(StringUtil.isEmpty(SessionUtil.getEmYn()) ? "N" : SessionUtil.getEmYn());

        if(buzzniSearchRVO != null && buzzniSearchRVO.getData() != null) {
            BuzzniRecommendRVO data = objectMapper.convertValue(buzzniSearchRVO.getData(), BuzzniRecommendRVO.class);
            if(data != null && CollectionUtils.isNotEmpty(data.getResults())) {
                List<BuzzniRecoPrdRVO> prdList = data.getResults();
                for(BuzzniRecoPrdRVO prd : prdList) {
                    if(prd != null && StringUtil.isNotEmpty(prd.getPid())) {
                        prdIds.add(prd.getPid());
                    }
                }
                svo2.setPrdIds(prdIds);
            }
        }

        // 버즈니 추천데이터 5개 이상 체크로직 없을시 미노출
        // homeshoppingRelated, giftishowRelated는 5개 미만 비노출 정책 제외
        boolean isNotPolicy = "homeshoppingRelated".equals(divId) || "giftishowRelated".equals(divId);
        
        List<ProductSummaryRVO> recommendProductList = new ArrayList<ProductSummaryRVO>();
        if (isNotPolicy || prdIds.size() > MIN_RECOMMEND_PRODUCT_COUNT) {
            List<ProductSummaryRVO> tempList = recommendService.getBuzzniRecommendProductSummaryList(svo2);
            if (tempList != null) {
                recommendProductList = tempList;
            }
        }

        if(CollectionUtils.isNotEmpty(recommendProductList) && (isNotPolicy || recommendProductList.size() > MIN_RECOMMEND_PRODUCT_COUNT)) {
            List<ProductSummaryRVO> productList = recommendProductList.size() > 10
                    ? recommendProductList.subList(0, 10)
                    : recommendProductList;
            recommendRVO.setRecommendProductList(productList);
            recommendRVO.setHasProduct("Y");
            recommendRVO.setDivId(svo.getDivId());
            recommendRVO.setClickarea(svo.getClickarea());
        }else {
            recommendRVO.setHasProduct("N");
        }

        return new RestResponse<>(recommendRVO, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "버즈니 인기 상품 목록 조회", notes = "버즈니 인기 상품 목록 조회 API", response = RecommendRVO.class)
    @PostMapping("/display/getBuzzniPopularProductList")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록", response = RecommendRVO.class) })
    public RestResponse<RecommendRVO> getBuzzniPopularProductList(@RequestBody PopularProductSVO svo) throws RestException {
        if(StringUtil.isEmpty(svo.getDatetime())) {
            log.error("getBuzzniPopularProductList : datetime은 필수값입니다.");
            return new RestResponse<>( HttpStatus.BAD_REQUEST, messageSource);
        }
        RestResponse<PopularProductRVO> popularProductRvo = buzzniSearchService.getBuzzniPopularProductList(svo);
        ProductSummarySVO productSummarySVO = new ProductSummarySVO();
        List<String> prdIds = new ArrayList<String>();
        if(!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
            if(EXPO_MMR_CLSF_CD_003.equals(SessionUtil.getCstClsfCd()) && YN_Y.equals(SessionUtil.getEmYn())) {
                productSummarySVO.setExpoMmrClsfCd("099");	// 노출회원유형 : 임직원 + 15요금제회원
            }else {
                productSummarySVO.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
            }
        } else {
            productSummarySVO.setExpoMmrClsfCd("001");
        }

        productSummarySVO.setExempPrdYn(StringUtil.isEmpty(SessionUtil.getEmYn()) ? "N" : SessionUtil.getEmYn());

        int buzzniResCount = 0;
        if(popularProductRvo != null) {
            PopularProductRVO data = objectMapper.convertValue(popularProductRvo.getData(), PopularProductRVO.class);
            if(data != null && StringUtil.isNotEmpty(data.getResults())) {
                List<BuzzniRecoPrdRVO> prdList = data.getResults();
                for(BuzzniRecoPrdRVO prd : prdList) {
                    prdIds.add(prd.getPid());
                }
                productSummarySVO.setPrdIds(prdIds);
                buzzniResCount = prdList.size();
            }
        }

        List<ProductSummaryRVO> popularProductList = prdIds.size() > 0 ? recommendService.getBuzzniRecommendProductSummaryList(productSummarySVO) : new ArrayList<ProductSummaryRVO>();
        RecommendRVO recommendRVO = new RecommendRVO();
        if(popularProductList != null && !popularProductList.isEmpty()) {
            recommendRVO.setRecommendProductList(popularProductList);
            recommendRVO.setHasProduct("Y");
            recommendRVO.setBuzzniResCount(buzzniResCount);
        }else {
            recommendRVO.setHasProduct("N");
        }

        return new RestResponse<>(recommendRVO, HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "전시 구좌 BO 미리보기용 상세 조회", notes = "전시페이지구좌ID로 구좌 BO 미리보기용 상세 정보를 조회합니다.")
    @GetMapping(value = "/display/preview/crn/{dpPageCrnId}")
    @ApiResponses({
            @ApiResponse(code = 200, message = "전시 구좌 BO 미리보기용 상세 ", response = DspCrnMasterRVO.class)
    })
    public RestResponse<DspCrnMasterRVO> getPreviewCrnDetailInfo(
            @PathVariable String dpPageCrnId) throws RestException {
        checkLogin();

        return displayEMCService.getPreviewCrnDetailInfo(dpPageCrnId);
    }
}
