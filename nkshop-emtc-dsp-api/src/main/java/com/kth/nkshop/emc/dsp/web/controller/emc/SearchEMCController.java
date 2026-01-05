/**
 * [KShopping] version [1.0.0]
 *
 *  Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 *  This is a proprietary software of kth corp, and you may not use this file except in
 *  compliance with license agreement with kth corp. Any redistribution or use of this
 *  software, with or without modification shall be strictly prohibited without prior written
 *  approval of kth corp, and the copyright notice above does not evidence any actual or
 *  intended publication of such software.
 *
 */

package com.kth.nkshop.emc.dsp.web.controller.emc;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.controller.DefaultEMCController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_004;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_005;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_006;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.dsp.web.service.BuzzniSearchService;
import com.kth.nkshop.emc.dsp.web.service.ProductService;
import com.kth.nkshop.emc.dsp.web.service.SearchService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.BestProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.CornerItemWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDetailNewBannerRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductListBadgeSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.search.KeywordListRVO;
import com.kth.nkshop.emtc.domain.dsp.search.PopularKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.search.ProductSearchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.ProductSearchSVO;
import com.kth.nkshop.emtc.domain.dsp.search.RelationKeywordSVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchDspPageRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchDspPageSVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchInfoSVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchQckSrchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchQckSrchSVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchResultRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoSVO;
import com.kth.nkshop.emtc.dsp.api.model.GradeExpoMmrClsfCdEnum;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * [class 설명]
 *
 * @author ymbae
 * @since 2025. 6. 16.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025. 6. 16.    ymbae        최초작성
 *      </pre>
 */
@Slf4j
@RestController
@RequestMapping(value = "web/emc/search")
@RequiredArgsConstructor
public class SearchEMCController extends DefaultEMCController {
    StaticUrlManager staticUrlManager;

    private final SearchService searchService;

    private final ProductService productService;

	private final BuzzniSearchService buzzniSearchService;

    @Value("${img.root.path[0]}") // TODO: [0] 이거 빼야 하는데 에러나서 일단 넣어둠. 안책임한테 확인할 것
	private String tobeImageHost;
	/** ASIS 이미지 호스트 */
    @Value("${img.root.asis.domain}")
	private String asisImageHost;

    @Value("${dsp.category.giftshow.root.ctgrCdId}")
    private String giftshowRootCtgrCdId;

	private final ObjectMapper objectMapper;

    private final MessageSource messageSource;

	/**
	 * 배송비 정책 조회
	 * 
	 * @param prdId
	 * @return
	 * @author removealot
	 * @throws RestException 
	 * @since 2019. 4. 15.
	 */
	private DeliveryFeeInfoRVO getDeliveryFee(String prdId) throws RestException {
		DeliveryFeeInfoSVO deliveryFeeSvo = new DeliveryFeeInfoSVO();
		deliveryFeeSvo.setPrdId(prdId);
		RestResponse<DeliveryFeeInfoRVO> deliveryFeeRestResp = productService.getDeliveryFeeInfo(deliveryFeeSvo);
		DeliveryFeeInfoRVO deliveryFeeRvo = objectMapper.convertValue(deliveryFeeRestResp.getData(), DeliveryFeeInfoRVO.class);
		return deliveryFeeRvo;
	}
	
	/**
	 * 전시상품 조회
	 * 
	 * @author mega
	 * @since 2019. 9. 17.
	 * @param dispPrdSvo
	 * @return
	 * @throws RestException
	 */
	private List<ProductSummaryRVO> getDisplayProductInfo(CornerItemWithProductSVO dispPrdSvo) throws RestException {
		RestResponse<List<ProductSummaryRVO>> restResp = productService.getDisplayProductInfo(dispPrdSvo);
		return objectMapper.convertValue(restResp.getData(), new TypeReference<List<ProductSummaryRVO>>() {});
	}

    @ApiOperation(value = "검색페이지 인기검색어, 홈쇼핑 기획전 조회",
            notes = "검색페이지 인기검색어, 홈쇼핑 기획전을 조회합니다.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "요청성공", response = RestResponse.class),
    })
    @GetMapping(value = "/search")
    public RestResponse<SchInfoRVO> search(@ModelAttribute SchInfoSVO schInfoSVO) throws RestException {

        // 인기 검색어 조회
        RestResponse<PopularKeywordRVO> popularKeywordListRes = buzzniSearchService.getPopularKeywordList();
        SchDspPageSVO schDspPageSVO = new SchDspPageSVO();
        schDspPageSVO.setDpYn(schInfoSVO.getDpYn());
        schDspPageSVO.setPageClsfCd(schInfoSVO.getPageClsfCd());
        schDspPageSVO.setDmTpCds(schInfoSVO.getDmTpCds());
        // 전시 기획전 목록 조회
        RestResponse<List<SchDspPageRVO>> schDspPageListRes = searchService.getSchDspPageList(schDspPageSVO);

        SchInfoRVO schInfoRVO = new SchInfoRVO();

        ObjectMapper mapper = new ObjectMapper();
        PopularKeywordRVO data = mapper.convertValue(popularKeywordListRes.getData(), PopularKeywordRVO.class);

        schInfoRVO.setPopularKeywordList(data.getResults());
        schInfoRVO.setCreatedAt(data.getCreatedAt());
        schInfoRVO.setSchDspPageList(schDspPageListRes.getData());

        return new RestResponse<>(schInfoRVO, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "검색 결과 조회",
            notes = "검색 결과를 조회합니다.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "요청성공", response = RestResponse.class),
    })
    @GetMapping(value = "/result")
    public RestResponse<SearchResultRVO> result(HttpServletRequest request, @ModelAttribute SearchSVO svo, @ModelAttribute ProductSearchSVO bSearchSvo) throws RestException {

        String query  = StringUtil.defaultString(bSearchSvo.getQuery());
        List<String> listQuery = new ArrayList<String>();
        // KSHOPSR-1255 배송 예정일 추가
        String dlvReqrDd = StringUtil.defaultString(svo.getDlvReqrDd());
        String dstArrDate =  StringUtil.defaultString(svo.getDstArrDate());
        String dlvCoNm = StringUtil.defaultString(svo.getDlvCoNm());

        if(!org.springframework.util.StringUtils.isEmpty(dlvReqrDd)){
            // 아이폰 앱에서 인코딩 이슈 있어 추가 디코딩
            try{
                String converted = URLDecoder.decode(dlvReqrDd, "UTF-8");
                dlvReqrDd = converted;
            }catch (Exception e){
                log.error("error while decoding dlvReqrDd", e);
            }
        }
        if(!org.springframework.util.StringUtils.isEmpty(dstArrDate)){
            // 아이폰 앱에서 인코딩 이슈 있어 추가 디코딩
            try{
                String converted = URLDecoder.decode(dstArrDate, "UTF-8");
                dstArrDate = converted;
            }catch (Exception e){
                log.error("error while decoding dstArrDate", e);
            }
        }
        
        svo.setDlvReqrDd(dlvReqrDd);
        svo.setDstArrDate(dstArrDate);
        String returnStr = "";
        final boolean doSearch = (StringUtil.isNotEmpty(query) && query.length() != returnStr.length());
        
        if (!StringUtils.isEmpty(query)) {
            // 특수문자 체크
            Pattern pattern = Pattern.compile("[\\s\\{\\}\\[\\]\\/?.,;:|\\)*~`!^\\-_+<>@\\#$%&\\\\\\=\\(\\'\\\"]");
            Matcher matcher = pattern.matcher(query);

            while(matcher.find()){
                returnStr += matcher.group();
            } 
        }

        bSearchSvo.setQuery(svo.getQuery());
        if(StringUtil.isNotEmpty(svo.getOquery())) {
            bSearchSvo.setRequeries(svo.getOquery());
        }
        if(StringUtil.isEmpty(svo.getOnAirSale()) || "Y".equals(svo.getOnAirSale())) {
            bSearchSvo.setTvProduct(true);
        }else {
            bSearchSvo.setTvProduct(false);
        }
        //상품검색
        bSearchSvo.setOffset(svo.getFrom());

        if(StringUtil.isEmpty(svo.getOnAirSale()) || "N".equals(svo.getOnAirSale())) {
            bSearchSvo.setTvProduct(false);
        }else{
            bSearchSvo.setTvProduct(true);
        }

        bSearchSvo.setOrder(svo.getOrder());
        bSearchSvo.setMainCategoryCodes(svo.getCtgr());

        // 혜택/배송
        if (!StringUtils.isEmpty(svo.getBenefits())) {
            String[]    benefitsList   = svo.getBenefits().split(",");
            for (String benefit : benefitsList) {
                if("has_coupon_discount".equals(benefit)) {
                    bSearchSvo.setHasCouponDiscount(true);
                }else if("has_no_interest".equals(benefit)) {
                    bSearchSvo.setHasNoInterest(true);
                }else if("is_free_shipping".equals(benefit)) {
                    bSearchSvo.setFreeShipping(true);
                }else if("has_reward".equals(benefit)) {
                    bSearchSvo.setHasReward(true);
                }
            }
        }

        // group1_code: 디바이스 유형
        String deviceId = DeviceUtil.getDeviceDetail(request);
        log.info("userGroup deviceId={}", deviceId);
        bSearchSvo.setUserGroup(deviceId);

        // group2_code: 고객유형
        String cstGdTpCd = SessionUtil.getCstGdTpCd();
        String gradeExpoMmrClsfCd = GradeExpoMmrClsfCdEnum.toEnum(cstGdTpCd, SessionUtil.getCstClsfCd()).getCode();
        bSearchSvo.setUserGroup2(gradeExpoMmrClsfCd);

        // 버즈니 deviceId
        if(StringUtil.isNotEmpty(svo.getDeviceId())) {
            bSearchSvo.setDeviceId(svo.getDeviceId());
        }

        // 매진 상품 최하위 노출 정렬
        bSearchSvo.setInStockDesc(true);

        ProductSearchRVO buzzniSearchRVO = new ProductSearchRVO();
        RelationKeywordSVO relationSVO = new RelationKeywordSVO();
        KeywordListRVO relationKeywordList = new KeywordListRVO();
        SearchResultRVO searchResultRVO = new SearchResultRVO();
        relationSVO.setQuery(query);
        relationSVO.setLimit(bSearchSvo.getLimit());
        searchResultRVO.setTobeImageHost(tobeImageHost);
        searchResultRVO.setTobeImageHost(tobeImageHost);

        boolean isGoogleBot = isGoogleUserAgent(request);
        if (isGoogleBot) {
            bSearchSvo.setPurpose("test");
        }

        if(doSearch || StringUtil.isNotEmpty(svo.getDlrId())) {
            if(StringUtil.isNotEmpty(svo.getDlrId())) {
                bSearchSvo.setSellerCodes(svo.getDlrId());
            }
            RestResponse<ProductSearchRVO> rvo = buzzniSearchService.search(bSearchSvo);
            if(HttpStatus.OK.toString().equals(rvo.getResultCode())) {
                buzzniSearchRVO = objectMapper.convertValue(rvo.getData(), ProductSearchRVO.class);

                List<String> prdIds = Optional.ofNullable(buzzniSearchRVO.getProducts())
                        .orElse(Collections.emptyList())
                        .stream()
                        .map(ProductSummaryRVO::getDpPrdId)
                        .collect(Collectors.toList());

                if (!prdIds.isEmpty()) {
                    // 검색결과기준으로 뱃지 조회
                    ProductListBadgeSVO productListBadgeSVO = new ProductListBadgeSVO(prdIds, setExpoChnlTpCd(DeviceUtil.getDevice(request)), null);
                    Map<String, ProductDetailNewBannerRVO> badgeMap = productService.getProductListBadge(productListBadgeSVO);

                    buzzniSearchRVO.getProducts().forEach(summary ->
                            summary.setBadge(badgeMap.get(summary.getDpPrdId()))
                    );
                }
            }
            if(doSearch) {
                RestResponse<KeywordListRVO> relationResRponse = buzzniSearchService.getRelationKeywordList(relationSVO);
                 if(relationResRponse != null && relationResRponse.getResultCode().equals(HttpStatus.OK.toString())) {
                    relationKeywordList = objectMapper.convertValue(relationResRponse.getData(), KeywordListRVO.class);
                }
            }

            // 인기상품 BEST 조회
            if(StringUtil.isEmpty(svo.getDlrId()) && !StringUtil.equals(CodeConstants.YN_Y,svo.getPrdWithoutBestPrd())) {
                ProductSearchRVO buzzniBestProductRVO = new ProductSearchRVO();
                ProductSearchSVO bestProductParam = new ProductSearchSVO();
                bestProductParam.setQuery(svo.getQuery());
                bestProductParam.setUserGroup(deviceId);
                bestProductParam.setUserGroup2(gradeExpoMmrClsfCd);
                bestProductParam.setOrder("trending");
                bestProductParam.setSoldout(false);
                bestProductParam.setLimit(10);
                // 매진 상품 최하위 노출 정렬
                bestProductParam.setInStockDesc(true);
                if (isGoogleBot) {
                    bestProductParam.setPurpose("test");
                }
                // 버즈니 deviceId
                if(StringUtil.isNotEmpty(svo.getDeviceId())) {
                    bestProductParam.setDeviceId(svo.getDeviceId());
                }
                RestResponse<ProductSearchRVO> bestRvo = buzzniSearchService.search(bestProductParam);
                if(HttpStatus.OK.toString().equals(bestRvo.getResultCode())) {
                    buzzniBestProductRVO = objectMapper.convertValue(bestRvo.getData(), ProductSearchRVO.class);
                }
                searchResultRVO.setBuzzniBestProduct(buzzniBestProductRVO);
            }
        }

        searchResultRVO.setSearchSvo(svo);
        searchResultRVO.setBuzzniSearchSVO(bSearchSvo);
        searchResultRVO.setSearchResult(buzzniSearchRVO);
        searchResultRVO.setTotalCnt(buzzniSearchRVO.getTotal());
        searchResultRVO.setTvTotalCnt(buzzniSearchRVO.getTotalTv());

        relationKeywordList.setResults(relationKeywordList.getResults());

        searchResultRVO.setRelationList(relationKeywordList);

        if(query.length() == returnStr.length()) {
            listQuery.add(returnStr);
        } else {
            if(query.indexOf(" ") > 0)
            query = query.replace(" ", ",");

        listQuery = new ArrayList<>(Arrays.asList(query.split(",")));
        }

        // 결과내 재검색 키워드
        if (StringUtils.isNotEmpty(svo.getOquery())) {
            String[] oqueryList = svo.getOquery().split(",");

            for (String oquery : oqueryList){
                listQuery.remove(oquery);
            }
            if (StringUtils.isNotEmpty(svo.getOquery())) {
                searchResultRVO.setOqueryList(Arrays.asList(svo.getOquery().split(",")));
            }
        } else {
            searchResultRVO.setOqueryList(Collections.emptyList());
        }

        searchResultRVO.setQueryList(listQuery);

        if(StringUtils.isNotBlank(svo.getCtgr())
                || StringUtils.isNotBlank(svo.getFilters())
                || StringUtils.isNotBlank(svo.getBenefits())
                || StringUtils.isNotBlank(svo.getBrandName())
                || StringUtils.isNotBlank(svo.getOquery())
                || (StringUtils.isNotBlank(svo.getOnAirSale()) && svo.getOnAirSale().equals("Y"))
        ) {
            searchResultRVO.setIsSearchDetail(true);
        } else {
            searchResultRVO.setIsSearchDetail(false);
        }

        /* 묶음배송 결과조회 */
        if (StringUtils.isNotEmpty(svo.getDlrId())) {//getDlrId
             log.info("묶음배송 결과조회 ::::::::::::");
            try {

                CornerItemWithProductSVO dispPrdSvo = new CornerItemWithProductSVO();
                if (StringUtils.isNotEmpty(svo.getPrdId())) {
                    String prdId = svo.getPrdId();
                    dispPrdSvo.setPrdId(prdId);
                    dispPrdSvo.setGradeExpoMmrClsfCd(gradeExpoMmrClsfCd);
                    dispPrdSvo.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
                    dispPrdSvo.setPrdListType("productInfo");
                    List<ProductSummaryRVO> productList = getDisplayProductInfo(dispPrdSvo);

                    searchResultRVO.setProductInfo(productList);
                    searchResultRVO.setDeliveryFeeModel(getDeliveryFee(prdId));
                    // KSHOPSR-1255 배송 예정일 추가
                    searchResultRVO.setDlvReqrDd(dlvReqrDd);
                    searchResultRVO.setDstArrDate(StringUtils.isEmpty(dstArrDate) ? null : dstArrDate);
                    searchResultRVO.setDlvCoNm(dlvCoNm);
                }
                dispPrdSvo.setDlrId(svo.getDlrId()); //getDlrId
                dispPrdSvo.setPrdListType("bundleBest");
                List<ProductSummaryRVO> bundleBestList = getDisplayProductInfo(dispPrdSvo);

                /* KSHOPSR-11623 묶음배송 BEST 상품 별점 색상 미표시 수정 */
                if(bundleBestList != null && bundleBestList.size() > 0) {
                    for(ProductSummaryRVO bestProduct : bundleBestList) {
                        if(StringUtil.isNotEmpty(bestProduct.getGdasSumScr())
                                && StringUtil.isNotEmpty(bestProduct.getGdasCunt())
                                && !"0".equals(bestProduct.getGdasSumScr())
                                && !"0".equals(bestProduct.getGdasCunt())) {
                            long gdasCalSrc = Long.parseLong(bestProduct.getGdasSumScr()) / Long.parseLong(bestProduct.getGdasCunt());
                            bestProduct.setGdasCalScr(String.valueOf((int)(gdasCalSrc  % 10) == 0 ? (int)(gdasCalSrc / 10) : (int)(gdasCalSrc / 10) + 1 ));

                        }
                    }
                }
                searchResultRVO.setBundleBestList(bundleBestList);
            } catch (RestException e) {
                throw new RestException(e.getMessage());
            }
        }

        return new RestResponse<>(searchResultRVO, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "검색 키인시 검색 바로가기 정보 조회",
            notes = "검색 키인시 검색 바로가기 정보 조회합니다.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "요청성공", response = RestResponse.class),
    })
    @PostMapping(value = "/getSchQckSrchInfo")
    public RestResponse<SchQckSrchRVO> getSchQckSrchInfo(@RequestBody SchQckSrchSVO schQckSrchSVO) throws RestException {
        try {
            RestResponse<SchQckSrchRVO> response = searchService.getSchQckSrchInfo(schQckSrchSVO);
            return new RestResponse<>(response.getData(), HttpStatus.OK, messageSource);
        } catch (RestException ex) {
            return new RestResponse<>(null, HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }

    @ApiOperation(value = "검색 결과 없을 경우 인기상품 조회",
            notes = "검색 결과 없을 경우 인기상품 조회합니다.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "요청성공", response = RestResponse.class),
    })
    @PostMapping(value = "/getBestProductList")
    public RestResponse<SearchResultRVO> getBestProductList(@RequestBody BestProductSVO productSvo, HttpServletRequest request) throws RestException {

        SearchResultRVO searchResultRVO = new SearchResultRVO();
        ProductSearchRVO productSearchRVO = new ProductSearchRVO();
        if(productSvo.getCurrentPage() == 0) {
            productSvo.setCurrentPage(1);
        }
        productSvo.setRowsPerList(10);
        productSvo.setRowsPerPage(1);
        productSvo.setExpoMdaTpCd(getExpoMdaTpCd(request));

        if (StringUtils.equals(productSvo.getCtgrCdId(), "giftiShow")) {
            productSvo.setCtgrCdId(giftshowRootCtgrCdId);
        }

        RestResponse<PagingVO<ProductSummaryRVO>> productResponse = productService.getBestProductSummary(productSvo);
        if(HttpStatus.OK.toString().equals(productResponse.getResultCode())) {
            PagingVO<ProductSummaryRVO> pagingVo =
                    objectMapper.convertValue(productResponse.getData(), new TypeReference<PagingVO<ProductSummaryRVO>>() {});

            productSearchRVO.setProducts(pagingVo.getList());
            searchResultRVO.setSearchResult(productSearchRVO);
        }

        searchResultRVO.setTobeImageHost(tobeImageHost);
        searchResultRVO.setTobeImageHost(tobeImageHost);

        return new RestResponse<>(searchResultRVO, HttpStatus.OK, messageSource);
    }

    private String getExpoMdaTpCd(HttpServletRequest request) {
        String deviceDetail = DeviceUtil.getDeviceDetail(request);

        if (Arrays.asList(CodeConstants.IOS, CodeConstants.ANDROID).contains(deviceDetail)) {
            return EXPO_MDA_TP_CD_006;  // APP
        }

        String expoMdaTpCd = "";
        if (CodeConstants.MC.equals(deviceDetail)) {
            expoMdaTpCd = EXPO_MDA_TP_CD_005;  // MC
        } else if (CodeConstants.EC.equals(deviceDetail)) {
            expoMdaTpCd =  EXPO_MDA_TP_CD_004;  // EC
        }
        return expoMdaTpCd;
    }

    @ApiOperation(value = "날짜별 인기검색어 조회 (랭킹 페이지)",
            notes = "해당하는 날짜의 인기검색어를 조회합니다.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "요청성공", response = RestResponse.class),
    })
    @GetMapping(value = "/popularKeywordByDate")
    public RestResponse<SchInfoRVO> popularKeywordByDate(@RequestParam(value = "datetime") String datetime) throws RestException {

        // 인기 검색어 조회
        RestResponse<PopularKeywordRVO> popularKeywordListRes = buzzniSearchService.getPopularKeywordListByDate(datetime);

        SchInfoRVO schInfoRVO = new SchInfoRVO();

        ObjectMapper mapper = new ObjectMapper();
        PopularKeywordRVO data = mapper.convertValue(popularKeywordListRes.getData(), PopularKeywordRVO.class);

        schInfoRVO.setPopularKeywordList(data.getResults());
        schInfoRVO.setCreatedAt(data.getCreatedAt());

        return new RestResponse<>(schInfoRVO, HttpStatus.OK, messageSource);
    }

    private String setExpoChnlTpCd(String deviceTp) {
        if(CodeConstants.EC.equals(deviceTp)) {
            return CodeConstants.EXPO_CHNL_TP_CD_30;
        } else if(CodeConstants.MC.equals(deviceTp)) {
            return CodeConstants.EXPO_CHNL_TP_CD_40;
        }
        else if (CodeConstants.APP.equals(deviceTp)) {
            return CodeConstants.EXPO_CHNL_TP_CD_50;
        }

        return CodeConstants.EXPO_CHNL_TP_CD_30;
    }

    private boolean isGoogleUserAgent(HttpServletRequest req) {
        String ua = req.getHeader("User-Agent");
        return ua != null && ua.toLowerCase().contains("googlebot");
    }

    private boolean verifyGoogleBotIp(String ip) {
        try {
            InetAddress addr = InetAddress.getByName(ip);

            String host = addr.getCanonicalHostName();


            // googlebot.com 또는 google.com으로 끝나는지 확인
            if (!(host.endsWith("googlebot.com") || host.endsWith("google.com"))) {
                return false;
            }

            // Forward DNS → 다시 hostname → IP 재확인
            InetAddress[] forwardAddrs = InetAddress.getAllByName(host);
            for (InetAddress forward : forwardAddrs) {
                if (forward.getHostAddress().equals(ip)) {
                    return true;
                }
            }
        } catch (Exception e) {
            return false; // 오류 시 Googlebot 아님
        }

        return false;
    }

    public boolean googleBotCheck(HttpServletRequest req) {
        String ip = req.getRemoteAddr();
        String ua = req.getHeader("User-Agent");

        if (!isGoogleUserAgent(req)) {
            return false;
        }

        // 개발 테스트를 위함
        if ("1".equals(req.getHeader("X-Debug-Googlebot-Test"))) {
            return true;
        }

        boolean result = verifyGoogleBotIp(ip);

        if (result) {
            log.info("[GOOGLEBOT-DETECTED] UA={} IP={} → REAL GOOGLEBOT TRUE", ua, ip);
        } else {
            log.info("[GOOGLEBOT-FAILED] UA={} IP={}", ua, ip);
        }

        return result;
    }
}
