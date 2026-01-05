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

package com.kth.nkshop.emc.dsp.web.service.impl;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.kth.nkshop.emc.common.tvapp.util.Constants;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.datacache.web.cst.RecentProductMgmt;
import com.kth.nkshop.emc.dsp.web.service.ProductPromotionService;
import com.kth.nkshop.emc.dsp.web.service.RecentProductService;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.gdas.GdasRmdRequest;
import com.kth.nkshop.emtc.domain.dsp.product.*;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationRVO;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationSVO;
import com.kth.nkshop.emtc.dsp.api.model.GradeExpoMmrClsfCdEnum;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.datacache.web.dsp.CustomerDataMgmt;
import com.kth.nkshop.emc.dsp.web.service.DisplayService;
import com.kth.nkshop.emc.dsp.web.service.ProductService;
import com.kth.nkshop.emtc.domain.common.DaisyRecommendResponse;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerWithProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryDeleteSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySaveSVO;
import com.kth.nkshop.emtc.domain.dsp.display.DaisyRecommendRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlSVO;
import com.kth.nkshop.emtc.domain.dsp.gdas.GdasCstShtfRequest;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoSVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderCouponRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderLimitProductRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderLimitProductSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;

/**
 * dsp-web: 상품 API 서비스
 *
 * @author JoHyunChul
 * @since 2018. 12. 14.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 14.    JoHyunChul        최초작성
 *      </pre>
 */
@Service("DspProductServiceImpl")
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    @SuppressWarnings("unused")
    private static final Logger LOG = LoggerFactory.getLogger(ProductServiceImpl.class);

    public static final String PRODUCT_SHARE_SMS_SENDER = "18998869";
    public static final String PRODUCT_SHARE_SMS_TEMPLATE_NO = "0151";
    public static final String PRODUCT_SHARE_SMS_TEMPLATE_NAME = "KT알파 쇼핑 상품정보 공유";
    public static final String PRODUCT_SHARE_SMS_REGISTRANT = "EC";

    @Autowired
    private RestUtil restUtil;
    /** 전시 API URL */
    @Value("${api.dsp.url}")
    private String dspApiUrl;
    /** 전시 API URL */
    @Value("${api.custord.url}")
    private String custordApiUrl;
    /* Api 호출 URL */
    @Value("${api.bo.url}")
    private String boApiUrl;
    /* Api 호출 URL */
    @Value("${web.domain}")
    private String webDomain;
    /* Api 호출 URL */
    @Value("${web.mobile.domain}")
    private String webMobileDomain;

    @Value("${emtc.daisy.recommend.url}")
    private String daisyApiUrl;

    private final RecentProductMgmt prodMgmt;
    private final DisplayService displayService;

    private final CustomerDataMgmt customerDataMgmt;

    private final DspData dspData;

    private final DspApi dspApi;

    private final RecentProductService recentProductService;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private final ProductPromotionService productPromotionService;

    private final RestTemplate restTemplate;

    private String generateCertNumber(int nCertNumLength) {

        int range = (int) Math.pow(10, nCertNumLength);
        int trim = (int) Math.pow(10, nCertNumLength - 1);
        int result = new SecureRandom().nextInt(range) + trim;

        if (result > range) {
            result = result - trim;
        }
        return String.valueOf(result);
    }

    /**
     * {@inheritDoc}
     *
     * @author removealot
     * @since 2019. 3. 21.
     * @param svo
     * @return
     * @throws RestException
     * @throws JsonProcessingException
     */
    @Override
    @SuppressWarnings("unchecked")
    public RestResponse<ProductWithRelevantInfoRVO> getProductInfo(ProductSVO svo) throws RestException {
        RestResponse<ProductWithRelevantInfoRVO> restResp = null;
        try {
            restResp = (RestResponse<ProductWithRelevantInfoRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/productInfo", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @Override
    public ProductMetaRVO getProductMetaInfo(ProductMetaSVO metaSvo) throws RestException {
        RestResponse<ProductMetaRVO> restResponse;

        try {
            restResponse = restUtil.sendPOSTRestFul(
                dspApiUrl + "/product/productMetaInfo",
                metaSvo,
                new ParameterizedTypeReference<RestResponse<ProductMetaRVO>>() {},
                restUtil.getHeader()
            );
        } catch (RestException e) {
            throw e;
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }

        if (restResponse == null) {
            throw new RestException(HttpStatus.BAD_REQUEST, "상품 정보가 없습니다.");
        }

        ProductMetaRVO rvo = restResponse.getData();

        if (rvo == null) {
            if (Arrays.asList(
                Constants.PRODUCT_SALE_READY,
                Constants.PRODUCT_SALE_END,
                Constants.PRODUCT_SALE_STOP,
                Constants.PRODUCT_OSS_DLV_Y
            ).contains(restResponse.getResultCode())) {
                throw new RestException(restResponse.getResultCode(), restResponse.getResultMessage());
            }
            throw new RestException(HttpStatus.BAD_REQUEST, "상품 정보가 없습니다.");
        }

        if (SaleStatus.YOU_SHALL_NOT_PASS.equals(rvo.getSaleStatus())) {
            throw new RestException(HttpStatus.BAD_REQUEST, "상품상세 진입불가 상품입니다.");
        }

        return rvo;
    }

    /**
     * {@inheritDoc}
     *
     * @author removealot
     * @since 2019. 3. 21.
     * @param svo
     * @return
     * @throws RestException
     * @throws JsonProcessingException
     */
    @Override
    @SuppressWarnings("unchecked")
    public RestResponse<List<ProductWithRelevantInfoRVO>> getProductList(@Valid ProductSVO svo) throws RestException {
        RestResponse<List<ProductWithRelevantInfoRVO>> restResp = null;
        try {
            if (StringUtils.isEmpty(svo.getPrdId()) && svo.getPrdIds() != null && svo.getPrdIds().length > 0) {
                svo.setPrdId(svo.getPrdIds()[0]);
            }
            restResp = (RestResponse<List<ProductWithRelevantInfoRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/productList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    /**
     * {@inheritDoc}
     *
     * @author removealot
     * @since 2019. 4. 29.
     * @param svo
     * @return
     * @throws RestException
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<PackproductRVO> getPackproduct(PackproductSVO svo) throws RestException {
        RestResponse<PackproductRVO> restResp = null;
        try {
            restResp = (RestResponse<PackproductRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/packproduct/packproduct", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    /**
     * {@inheritDoc}
     *
     * @author removealot
     * @since 2019. 3. 26.
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    @SuppressWarnings("unchecked")
    public RestResponse<List<ProductSearchwordDetailRVO>> getProductSearchwordList(SearchwordSVO svo) throws RestException {
        RestResponse<List<ProductSearchwordDetailRVO>> restResp = null;
        try {
            restResp = (RestResponse<List<ProductSearchwordDetailRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/searchWordList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    /**
     * {@inheritDoc}
     *
     * @author removealot
     * @since 2019. 3. 26.
     * @param svo
     * @return
     * @throws RestException
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<DeliveryFeeInfoRVO> getDeliveryFeeInfo(DeliveryFeeInfoSVO svo) throws RestException {
        return dspApi.getDeliveryFeeInfo(svo.getPrdId());
		/*
		RestResponse<DeliveryFeeInfoRVO> restResp = null;
		try {
			restResp = (RestResponse<DeliveryFeeInfoRVO>) restUtil
					.sendPOSTRestFul(custordApiUrl + "/deliveryFee/deliveryFeeInfo", svo, RestResponse.class, restUtil.getHeader())
					.getBody();
		} catch (Exception e) {
			throw new RestException(e.getMessage());
		}
		return restResp;

		 */
    }

    @Override
    public RestResponse<List<DeliveryFeeInfoRVO>> getDeliveryFeeInfoList(List<String> prdIds) throws RestException {
        return dspApi.getDeliveryFeeInfoList(prdIds);
    }

    /**
     * {@inheritDoc}
     *
     * @author removealot
     * @since 2019. 4. 9.
     * @param svo
     * @return
     * @throws RestException
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<CustomerRVO> searchCustomer(CustomerSVO svo) throws RestException {
        RestResponse<CustomerRVO> restResp = null;
        try {
            restResp = (RestResponse<CustomerRVO>) restUtil
                    .sendPOSTRestFul(custordApiUrl + "/customer/searchCustomer", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    /**
     * {@inheritDoc}
     *
     * @author removealot
     * @since 2019. 3. 22.
     * @param svo
     * @return
     * @throws RestException
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<Boolean> getWishResistered(WishSVO svo) throws RestException {
        RestResponse<Boolean> restResp = null;
        try {
            restResp = (RestResponse<Boolean>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/wishResistered", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    /**
     * {@inheritDoc}
     *
     * @author removealot
     * @since 2019. 3. 21.
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<?> addWishProduct(WishProductSaveSVO wishProductSaveSVO) throws Exception {
        RestResponse<?> restResp = null;
        try {
            restResp = (RestResponse<?>) restUtil
                    .sendPOSTRestFul(custordApiUrl + "/mypage/addWishProduct", wishProductSaveSVO, RestResponse.class, restUtil.getHeader()).getBody();

            if (restResp.getResultCode().equals(HttpStatus.OK.toString())) {
                customerDataMgmt.addWishProduct(wishProductSaveSVO);
            }

        } catch (Exception e) {
            throw new Exception();
        }
        return restResp;
    }

    /**
     * {@inheritDoc}
     *
     * @author removealot
     * @since 2019. 3. 22.
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<?> removeWishProduct(WishProductRemoveSVO wishProductRemoveSVO) throws RestException {
        RestResponse<?> restResp = null;
        try {
            restResp = (RestResponse<?>) restUtil
                    .sendPOSTRestFul(custordApiUrl + "/mypage/removeWishProduct", wishProductRemoveSVO, RestResponse.class, restUtil.getHeader()).getBody();

            if (restResp.getResultCode().equals(HttpStatus.OK.toString())) {
                customerDataMgmt.delWishProduct(wishProductRemoveSVO);
            }
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    /**
     * {@inheritDoc}
     *
     * @author removealot
     * @since 2019. 4. 4.
     * @param svo
     * @return
     * @throws RestException
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<ProductWithRelevantInfoRVO>> getProductListByPackproductId(@Valid PackcomponentProductListSVO svo) throws RestException {
        RestResponse<List<ProductWithRelevantInfoRVO>> restResp = null;
        try {
            restResp = (RestResponse<List<ProductWithRelevantInfoRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/packproduct/packcomponentProductList", svo, RestResponse.class, restUtil.getHeader())
                    .getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<ProductWithRelevantInfoRVO>> getProductMinimalList(ProductMinimalListSVO svo) throws RestException {
        RestResponse<List<ProductWithRelevantInfoRVO>> restResp = null;
        try {
            restResp = (RestResponse<List<ProductWithRelevantInfoRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/productMinimalList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }


    /**
     * [메소드 설명] [params 설명] [return 설명] [throws 설명]
     * @throws RestException
     *
     * @see com.kth.nkshop.emc.dsp.web.service.ProductService#getRecommendProduct()
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<ProductInfoResponse>> getRecommendProduct() throws RestException {
        RestResponse<List<ProductInfoResponse>> response = null;
        try {
            response = (RestResponse<List<ProductInfoResponse>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/getRecommendProducts", null, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return response;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<ProductEvaluationScoreRVO> getProductEvaluationScore(ProductEvaluationScoreSVO svo) throws RestException {
        RestResponse<ProductEvaluationScoreRVO> restResp = null;
        try {
            restResp = (RestResponse<ProductEvaluationScoreRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/getPrdEvalScr", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<ProductEvaluationScoreRVO>> getProductEvaluationRatioScoreList(ProductEvaluationScoreSVO svo) throws RestException {
        RestResponse<List<ProductEvaluationScoreRVO>> restResp = null;
        try {
            restResp = (RestResponse<List<ProductEvaluationScoreRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/getPrdEvalRatioScrList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<ProductEvaluationScoreRVO> getMaxEvaluationRatioScoreCnt(ProductEvaluationScoreSVO svo) throws RestException {
        RestResponse<ProductEvaluationScoreRVO> restResp = null;
        try {
            restResp = (RestResponse<ProductEvaluationScoreRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/getMaxEvalRatioScrCnt", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<ProductEvaluationScoreRVO>> getPackEvaluationScore(ProductEvaluationScoreSVO svo) throws RestException {
        RestResponse<List<ProductEvaluationScoreRVO>> restResp = null;
        try {
            restResp = (RestResponse<List<ProductEvaluationScoreRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/packproduct/getPackprdEvalScr", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<PagingVO<GoodsAssessmentRVO>> getPackProductReviewList(PackGoodsAssessmentListSVO svo) throws RestException {
        RestResponse<PagingVO<GoodsAssessmentRVO>> restResp = null;
        try {
            restResp = (RestResponse<PagingVO<GoodsAssessmentRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/packproduct/getPackGoodsAssessmentList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<Integer> getPackGdasCount(PackGoodsAssessmentListSVO svo) throws RestException {
        RestResponse<Integer> restResp = null;
        try {
            restResp = (RestResponse<Integer>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/packproduct/getPackGdasCount", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<GoodsAssessmentRVO>> getPackEvaluationRatioScoreList(PackGoodsAssessmentListSVO svo) throws RestException {
        RestResponse<List<GoodsAssessmentRVO>> restResp = null;
        try {
            restResp = (RestResponse<List<GoodsAssessmentRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/packproduct/getPackEvalRatioScrList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @Override
    public List<GoodsAssessmentRVO> getB2CPackEvaluationRatioScoreList(PackGoodsAssessmentListSVO svo) {
        try {
            ParameterizedTypeReference<RestResponse<List<GoodsAssessmentRVO>>> typeRef = new ParameterizedTypeReference<RestResponse<List<GoodsAssessmentRVO>>>() {};

            RestResponse<List<GoodsAssessmentRVO>> restResp = restUtil
                    .sendPOSTRestFul(dspApiUrl + "/packproduct/getPackEvalRatioScrList", svo, typeRef, restUtil.getHeader());
            if (restResp != null) {
                return restResp.getData();
            }
        } catch (Exception e) {
            LOG.error("getPackEvaluationRatioScoreList2: {}", e.getMessage());
        }
        return null;
    }

    @Override
    public RestResponse<GoodsAssessmentRVO> getMaxPackEvaluationScoreCnt(PackGoodsAssessmentListSVO svo) throws RestException {
        RestResponse<GoodsAssessmentRVO> restResp = null;
        try {
            restResp = (RestResponse<GoodsAssessmentRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/packproduct/getMaxPackEvaluationScoreCnt", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    public GoodsAssessmentRVO getB2CMaxPackEvaluationScoreCnt(PackGoodsAssessmentListSVO svo) {
        try {
            ParameterizedTypeReference<RestResponse<GoodsAssessmentRVO>> typeRef = new ParameterizedTypeReference<RestResponse<GoodsAssessmentRVO>>() {};
            RestResponse<GoodsAssessmentRVO> restResp = restUtil.sendPOSTRestFul(dspApiUrl + "/packproduct/getMaxPackEvaluationScoreCnt", svo, typeRef, restUtil.getHeader());
            if (restResp != null) {
                return restResp.getData();
            }
        } catch (Exception e) {
            LOG.error("getMaxPackEvaluationScoreCnt2: {}", e.getMessage());
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<PagingVO<GoodsAssessmentRVO>> getProductReviewList(GoodsAssessmentListSVO svo) throws RestException {
        RestResponse<PagingVO<GoodsAssessmentRVO>> restResp = null;
        try {
            restResp = (RestResponse<PagingVO<GoodsAssessmentRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/getGdasList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<Integer> getGdasCount(GoodsAssessmentListSVO svo) throws RestException {
        RestResponse<Integer> restResp = null;
        try {
            restResp = (RestResponse<Integer>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/getGdasCount", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @Override
    public RestResponse<?> modifyGdas(GoodsAssessmentModifySVO svo) throws RestException {
        RestResponse<?> restResp = null;
        try {
            restResp = (RestResponse<?>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/modifyGdas", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @Override
    public RestResponse<?> removeGdas(GoodsAssessmentRemoveSVO svo) throws RestException {
        RestResponse<?> restResp = null;
        try {
            restResp = (RestResponse<?>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/removeGdas", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<Integer> getPrdInqyCnt(ProductInquirySVO svo) throws RestException {
        RestResponse<Integer> restResp = null;
        try {
            restResp = (RestResponse<Integer>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/getPrdInqyCnt", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<PagingVO<ProductInquiryRVO>> getPrdInqy(ProductInquirySVO svo) throws RestException {
        RestResponse<PagingVO<ProductInquiryRVO>> restResp = null;
        try {
            restResp = (RestResponse<PagingVO<ProductInquiryRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/getPrdInqy", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @Override
    public RestResponse<?> addPersonalInquiry(PersonalInquirySaveSVO svo) throws RestException {
        RestResponse<?> restResp = null;
        try {
            restResp = (RestResponse<?>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/board/addPersonalInquiry", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @Override
    public RestResponse<?> removePersonalInquiry(PersonalInquiryDeleteSVO svo) throws RestException {
        RestResponse<?> restResp = null;
        try {
            restResp = (RestResponse<?>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/board/removePersonalInquiry", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<Integer> getPackprdInqyCnt(ProductInquirySVO svo) throws RestException {
        RestResponse<Integer> restResp = null;
        try {
            restResp = (RestResponse<Integer>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/packproduct/getPackprdInqyCnt", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<PagingVO<ProductInquiryRVO>> getPackprdInqy(ProductInquirySVO svo) throws RestException {
        RestResponse<PagingVO<ProductInquiryRVO>> restResp = null;
        try {
            restResp = (RestResponse<PagingVO<ProductInquiryRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/packproduct/getPackprdInqy", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<ProductWithRelevantInfoRVO>> getInquiryPrdRmdList(RecommendproductSVO svo) throws RestException {
        RestResponse<List<ProductWithRelevantInfoRVO>> restResp = null;
        try {
            restResp = (RestResponse<List<ProductWithRelevantInfoRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/inquiryPrdRmdList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<ProductWithRelevantInfoRVO>> getPurchasePrdRmdList(RecommendproductSVO svo) throws RestException {
        RestResponse<List<ProductWithRelevantInfoRVO>> restResp = null;
        try {
            restResp = (RestResponse<List<ProductWithRelevantInfoRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/purchasePrdRmdList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    /**
     * [메소드 설명] [params 설명] [return 설명] [throws 설명]
     *
     * @see com.kth.nkshop.emc.dsp.web.service.ProductService#getBestProduct(com.kth.nkshop.emtc.domain.dsp.product.BestProductSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<PagingVO<ProductWithRelevantInfoRVO>> getBestProduct(BestProductSVO productSvo) {
        RestResponse<PagingVO<ProductWithRelevantInfoRVO>> response = null;
        try {
            response = (RestResponse<PagingVO<ProductWithRelevantInfoRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/bestProductList", productSvo, RestResponse.class, restUtil.getHeader())
                    .getBody();
        } catch (Exception e) {
            return null;
        }
        return response;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<PagingVO<ProductSummaryRVO>> getBestProductSummary(BestProductSVO productSvo) {
        // DspData 적용
        RestResponse<PagingVO<ProductSummaryRVO>> response = new RestResponse<PagingVO<ProductSummaryRVO>>();
        PagingVO<ProductSummaryRVO> data = dspData.getBestProductSummaryList(productSvo);
        if (data != null && CollectionUtils.isNotEmpty(data.getList())) {
            response.setResultCode(HttpStatus.OK.toString());
            response.setData(data);
        }
        return response;
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.ProductService#addRecentProduct(java.lang.String)
     */
    @Override
    public boolean addRecentProduct(RecentProductSVO recentProductSVO) throws RestException {
        boolean result = false;
        try {
            result = prodMgmt.addRecentProductNew(recentProductSVO);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return result;
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.ProductService#getRecentProduct(java.lang.String)
     */
    @Override
    public List<String> getRecentProduct(String device) throws RestException {
        RecentProductSVO recentProductSVO = new RecentProductSVO();
        List<String> resultString = new ArrayList<String>();
        try {
            if (!StringUtil.isEmpty(SessionUtil.getCstId())) {
                recentProductSVO.setCstId(SessionUtil.getCstId());
            }
            if (!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
                recentProductSVO.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
            }
            recentProductSVO.setDevice(device);
            resultString = recentProductService.getRecentProduct(recentProductSVO); // prodMgmt.getRecentProduct(recentProductSVO);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return resultString;
        //return prodMgmt.getRecentProduct(cstId);
    }

    @SuppressWarnings("unchecked")
    @Override
    public List<ProductSummaryRVO> getGdasScoreList(ProductSummarySVO svo) throws RestException {
        List<ProductSummaryRVO> recentProductList = null;
        try {
            RestResponse<List<ProductSummaryRVO>> restResponse = ((ResponseEntity<RestResponse<List<ProductSummaryRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/getProductSummaryListByPrdIds", svo, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                recentProductList = objectMapper.convertValue(restResponse.getData(), ArrayList.class);
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return recentProductList;
    }

    @Override
    public boolean deleteRecentProduct(String cstId, String prdId) throws RestException {
        boolean result = false;
        try {
            result = prodMgmt.deleteRecentProductNew(cstId, prdId);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<ProductSummaryRVO> getProductSummaryInfo(ProductSummarySVO productSvo) {
        RestResponse<ProductSummaryRVO> response = null;
        try {
            response = (RestResponse<ProductSummaryRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/getProductSummaryInfo", productSvo, RestResponse.class, restUtil.getHeader())
                    .getBody();
        } catch (Exception e) {
            return null;
        }
        return response;
    }

    @SuppressWarnings("unchecked")
    @Override
    public String sendSms(String originalUrl, String originalMessage, String receiver, String requestSender) throws RestException {
        String sender = requestSender;
        if (StringUtils.isBlank(originalUrl) && StringUtils.isBlank(originalMessage) && StringUtils.isBlank(receiver)) {
            throw new IllegalArgumentException("url, message, receiver는 필수값입니다.");
        }
        String message = generateSmsShareMessage(originalUrl, originalMessage);
        String rtnMsg = "시스템 에러가 발생했습니다.\n잠시 후 다시 시도 해 주세요.";

        MultiValueMap<String, Object> mvMap = new LinkedMultiValueMap<String, Object>();
        Map<Object, Object> resultMap = new HashMap<>();
        String strAuthNum = generateCertNumber(6);

        if (StringUtils.isBlank(sender)) {
            sender = PRODUCT_SHARE_SMS_SENDER;
        }
        mvMap.add("MSG_TMPL_SEQ", PRODUCT_SHARE_SMS_TEMPLATE_NO);
        mvMap.add("MSG_TMPL_NM", PRODUCT_SHARE_SMS_TEMPLATE_NAME);
        mvMap.add("CALLBACK", sender);
        mvMap.add("PHONE", receiver);
        mvMap.add("MSG", message);
        mvMap.add("INSTPR_ID", PRODUCT_SHARE_SMS_REGISTRANT);
        mvMap.add("MDFPR_ID", PRODUCT_SHARE_SMS_REGISTRANT);

        try {
            LOG.info("sendSms rtnMsg. bf : " + rtnMsg);
            resultMap = restTemplate.postForObject(boApiUrl + "/message/workMsgSend", mvMap, Map.class);
            if (resultMap != null) {
                LOG.info("resultMap.get(success) : " + resultMap.get("success"));
                LOG.info("resultMap.get(errMessage) : " + resultMap.get("errMessage"));
            }
            else {
                resultMap = new HashMap<>();
            }
            if (resultMap.get("success") != null && "true".equals(resultMap.get("success").toString())) {
                rtnMsg = "SMS를 발송하였습니다.";
                SessionUtil.setSmsAuthNum(strAuthNum);
            } else if (StringUtils.isNotEmpty((String) resultMap.get("errMessage"))) {
                rtnMsg = (String) resultMap.get("errMessage");
            }
            LOG.info("snedSms rtnMsg. af : " + rtnMsg);
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return rtnMsg;
    }

    @Override
    public String generateSmsShareMessage(String originalUrl, String originalMessage) {
        ShortUrlSVO shortUrlSvo = new ShortUrlSVO();
//        shortUrlSvo.setTarget("NAVER");
//        shortUrlSvo.setUrl(originalUrl.replace(webDomain, webMobileDomain).replace("/ec/", "/mc/"));
        shortUrlSvo.setUrl(originalUrl);
        RestResponse<ShortUrlRVO> shortUrlRestResp = displayService.getShortUrl(shortUrlSvo);
        if (shortUrlRestResp == null) {
            return null;
        }
        ShortUrlRVO shortUrlRvo = objectMapper.convertValue(shortUrlRestResp.getData(), ShortUrlRVO.class);
        String shortUrl = shortUrlRvo.getUrl();
        return originalMessage + "\n" + shortUrl;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<Boolean> addFaultRegistrationReport(ProductFaultregistrationReportSVO svo) throws RestException {
        RestResponse<Boolean> response = null;
        try {
            response = (RestResponse<Boolean>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/faultregistrationReportAdd", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return response;
    }

    @SuppressWarnings("unchecked")
    @Override
    public OrderLimitProductRVO getOrderLimitProduct(OrderLimitProductSVO svo) throws RestException {

        OrderLimitProductRVO rvo = null;
        try {
            RestResponse<OrderLimitProductRVO> restResp = null;
            restResp = (RestResponse<OrderLimitProductRVO>) restUtil
                    .sendPOSTRestFul(custordApiUrl + "/order/getOrderLimitProduct", svo, RestResponse.class, restUtil.getHeader())
                    .getBody();
            if (HttpStatus.OK.toString().equals(restResp.getResultCode())) {
                rvo = objectMapper.convertValue(restResp.getData(), OrderLimitProductRVO.class);
            }
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return rvo;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<Boolean> isPack(PackproductSVO svo) throws RestException {
        RestResponse<Boolean> restResp = null;
        try {
            restResp = (RestResponse<Boolean>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/packproduct/isPack", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<ProductSummaryRVO>> getDisplayProductInfo(CornerItemWithProductSVO svo) throws RestException {
        RestResponse<List<ProductSummaryRVO>> restResp = null;
        try {
            restResp = (RestResponse<List<ProductSummaryRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/getDisplayProductInfo", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    /**
     * 상품 주문 건수 조회
     *
     */
    @SuppressWarnings("unchecked")
    @Override
    @Cacheable(value = "getOrderCountList", key = "#svo.getPrdIds()", cacheManager = "ehcacheManager")
    public RestResponse<List<ProductSummaryRVO>> getOrderCountList(ProductSummarySVO svo) throws RestException {
        RestResponse<List<ProductSummaryRVO>> restResp = null;
        try {
            restResp = (RestResponse<List<ProductSummaryRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/getOrderCountList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    /**
     * 상품별 주문 건수 조회
     *
     */
    @SuppressWarnings("unchecked")
    @Override
    @Cacheable(value = "dataCache:display:product:order:count", cacheManager = "redisDataCacheManager", key = "#svo.getPrdId()") // key springEL 사용하세요.
    public RestResponse<ProductSummaryRVO> getOrderCount(ProductSummarySVO svo) throws RestException {
        RestResponse<ProductSummaryRVO> restResp = null;
//        LOG.debug("not cached : prdId : {}", svo.getPrdId());
        try {
            restResp = (RestResponse<ProductSummaryRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/getOrderCount", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    /**
     * 캐쉬 삭제
     */
    @Override
    @CacheEvict(value = "getOrderCountList", key = "#svo.getPrdIds()", cacheManager = "ehcacheManager")
    public RestResponse<List<ProductSummaryRVO>> removeOrderCountListCache(ProductSummarySVO svo) {
        return null;
    }

    /**
     * 비대면 상품 목록 조회
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<ProductSummaryRVO>> getNftfProductList(NftfProductListSVO svo) throws RestException {
        RestResponse<List<ProductSummaryRVO>> restResp = null;
        try {
            restResp = (RestResponse<List<ProductSummaryRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/getNftfProductList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    /**
     * 연관 상품 목록 조회
     */
    @SuppressWarnings("unchecked")
    @Override
    public List<ProductSummaryRVO> getPickGoodsList(PickGoodsListSVO svo) throws RestException {
        // 연관 상품 리스트 결과
        List<ProductSummaryRVO> pickGoodsList = new ArrayList<ProductSummaryRVO>();

        // local 환경 skip 처리
        if ("local".equals(System.getProperty("spring.profiles.active"))) {
            return pickGoodsList;
        }

        try {
            StringBuilder sb = new StringBuilder();
            sb.append(daisyApiUrl).append("/daisyApi/picks/bo/pickGoodsList.do");

            if (StringUtil.isNotEmpty(svo.getCommand())) {
                sb.append("?command=").append(svo.getCommand());
            }
            if (StringUtil.isNotEmpty(svo.getType())) {
                sb.append("&type=").append(svo.getType());
            }
            if (StringUtil.isNotEmpty(svo.getPid())) {
                sb.append("&pid=").append(svo.getPid());
            }
            if (StringUtil.isNotEmpty(svo.getZone())) {
                sb.append("&zone=").append(svo.getZone());
            }
            if (StringUtil.isNotEmpty(svo.getClient())) {
                sb.append("&client=").append(svo.getClient());
            }
            if (StringUtil.isNotEmpty(svo.getPrdId())) {
                sb.append("&goods=").append(svo.getPrdId()).append(URLEncoder.encode("|||", "UTF-8"));
            }

            LOG.info("daisy recommend url : {}", sb.toString());
            DaisyRecommendResponse restResponse = (DaisyRecommendResponse) restUtil.sendGETRestFul(sb.toString(), DaisyRecommendResponse.class, restUtil.getHeader()).getBody();
            LOG.debug("result = {}", restResponse);

            List<DaisyRecommendRVO> recommendList = restResponse.getGoods();
            List<String> prdIds = new ArrayList<String>();
            if (recommendList != null) {
                if (recommendList.size() > 10) {
                    recommendList = recommendList.subList(0, 10);
                }

                for (DaisyRecommendRVO recommendInfo : recommendList) {
                    prdIds.add(recommendInfo.getGoodsCode());
                }
            }
            LOG.info("daisy recommend recommendList : {}", recommendList);

            String cstId = svo.getCstId();
            String sessionCstClsfCd = svo.getSessionCstClsfCd();

            ProductSummarySVO productSvo = new ProductSummarySVO();
            productSvo.setPrdIds(prdIds);
            productSvo.setExpoMmrClsfCd(sessionCstClsfCd);
            productSvo.setCstId(cstId);
            productSvo.setOrderBy("PRDIDS");    // prdIds 순서대로 정렬

            try {
                StringBuilder sb2 = new StringBuilder();
                sb2.append(dspApiUrl).append("/product/getProductSummaryInfoList");
                RestResponse<List<ProductSummaryRVO>> restResponse2 = (RestResponse<List<ProductSummaryRVO>>) restUtil.sendPOSTRestFul(sb2.toString(), productSvo, RestResponse.class, restUtil.getHeader()).getBody();
                LOG.debug("result2 = {}", restResponse2);
                pickGoodsList = objectMapper.convertValue(restResponse2.getData(), new TypeReference<List<ProductSummaryRVO>>() {
                });
            } catch (Exception e) {
                LOG.error("상품요약 정보 API 조회중 오류발생", e);
            }
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return pickGoodsList;
    }

    /**
     * 기타 공통 코드 조회
     */
    public List<CommCodeVO> getBOCodeList(CommCodeVO codeVo) throws ViewException {
        List<CommCodeVO> codeList = null;
        try {
            RestResponse<List<CommCodeVO>> restResponse = ((ResponseEntity<RestResponse<List<CommCodeVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/code/getBOCode", codeVo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                codeList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CommCodeVO>>() {
                });
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return codeList;
    }

    /**
     * 공통 코드 조회
     */
    public List<CommCodeVO> getCodeList(CommCodeVO codeVo) throws ViewException {
        List<CommCodeVO> codeList = null;
        try {
            RestResponse<List<CommCodeVO>> restResponse = ((ResponseEntity<RestResponse<List<CommCodeVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/code/getCode", codeVo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                codeList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CommCodeVO>>() {
                });
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return codeList;
    }

    @Override
    public RestResponse<?> addGdasReport(GoodsAssessmentReportSVO svo) throws RestException {
        RestResponse<?> restResp = null;
        try {
            restResp = (RestResponse<?>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/addGdasReport", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @Override
    public RestResponse<?> removeGdasReport(GoodsAssessmentReportSVO svo) throws RestException {
        RestResponse<?> restResp = null;
        try {
            restResp = (RestResponse<?>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/removeGdasReport", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }


    @Override
    public RestResponse<?> addGdasCstShtf(GdasCstShtfRequest svo) throws RestException {
        RestResponse<?> restResp = null;
        try {
            restResp = (RestResponse<?>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/gdas/cstShtf/add", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @Override
    public RestResponse<?> removeGdasCstShtf(GdasCstShtfRequest svo) throws RestException {
        RestResponse<?> restResp = null;
        try {
            restResp = (RestResponse<?>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/gdas/cstShtf/remove", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }


    @Override
    public RestResponse<?> addGdasRmd(GdasRmdRequest svo) throws RestException {
        RestResponse<?> restResp = null;
        try {
            restResp = (RestResponse<?>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/gdas/rmd/add", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @Override
    public RestResponse<?> removeGdasRmd(GdasRmdRequest svo) throws RestException {
        RestResponse<?> restResp = null;
        try {
            restResp = (RestResponse<?>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/gdas/rmd/remove", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @Override
    public RestResponse<GoodsAssessmentRVO> getGdasDetail(GoodsAssessmentSVO svo) throws RestException {
        RestResponse<GoodsAssessmentRVO> restResp = null;
        try {
            restResp = (RestResponse<GoodsAssessmentRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/getGdas", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<ProductEvaluationItemMasterRVO>> getProductEvaluationItemList(ProductEvaluationItemSVO svo) throws RestException {
        RestResponse<List<ProductEvaluationItemMasterRVO>> restResp = null;
        try {
            restResp = (RestResponse<List<ProductEvaluationItemMasterRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/getPrdEvalItemList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @SuppressWarnings("null")
    @Override
    public ProductWithRelevantInfoRVO getCpnInfoByPrd(ProductSVO svo, ProductWithRelevantInfoRVO productModel) throws RestException {
        ProductWithRelevantInfoRVO rvo = null;

        try {
            // 제외 리스트 조회를 위해서 파라미터 셋팅
            svo.setPrdClsId(productModel.getPrdClsId());
            svo.setCtgrCdId(productModel.getCtgrCdId());
            svo.setBrndId(productModel.getBrndId());
            svo.setDlrId(productModel.getDlrId());
            svo.setMdId(productModel.getMdId());
            svo.setPkprdId(productModel.getPkprdId());

            // 마진율 계산에 필요
            svo.setPrdCpnUseImpssYn(productModel.getPrdCpnUseImpssYn());  //상품쿠폰사용불가여부
            svo.setLowestPrice(productModel.getLowestPrice()); // 최저 할인가
            svo.setPrsPc(productModel.getPromotion().getTargetRvo().getPrsPc()); // 매입가격
            svo.setSrcngMdaTpCd(productModel.getSrcngMdaTpCd()); // 소싱매체구분코드
            svo.setPrdSpTpCd(productModel.getPrdSpTpCd()); // 상품형태구분코드

            LOG.info(">>>>> (로그인) 마진율 파라미터 PrdCpnUseImpssYn ({}) , LowestPrice ({}) ,  PrsPc ({}) ", svo.getPrdCpnUseImpssYn(), svo.getLowestPrice(), svo.getPrsPc());

            RestResponse<ProductWithRelevantInfoRVO> restResponse = ((ResponseEntity<RestResponse<ProductWithRelevantInfoRVO>>) restUtil.sendPOSTRestFul(custordApiUrl + "/order/getCpnInfoByPrd", svo, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), ProductWithRelevantInfoRVO.class);

                // 비즈니스 로직
                boolean insertCoupon = false;
                OrderCouponRVO tmpCouponVo = new OrderCouponRVO();

                //2020.03.27 상품별 쿠폰 미적용 여부 추가
                if (rvo.getMyCouponList() != null && "N".equals(svo.getPrdCpnUseImpssYn())) { // 쿠폰 사용 불가 여부
                    for (OrderCouponRVO couponVo : rvo.getMyCouponList()) {

                        if (!couponVo.getCpnId().equals(tmpCouponVo.getCpnId()) || !couponVo.getCpnIseSeq().equals(tmpCouponVo.getCpnIseSeq())) {
                            if (insertCoupon) {
                                setCoupon(rvo, tmpCouponVo, svo.getLowestPrice());
                            }
                            tmpCouponVo = new OrderCouponRVO();
                            insertCoupon = false;
                        }

                        if (CodeConstants.CPN_USE_TP_CD_10.equals(couponVo.getCpnUseTpCd())) {           //쿠폰 사용 가능 상품
                            if (CodeConstants.EVENT_TRT_CLSF_CD_10.equals(couponVo.getEventTrtClsfCd()) && StringUtil.defaultString(svo.getPrdId(), "").equals(couponVo.getCpnUseTrtId())) {          //상품
                                insertCoupon = true;
                            } else if (CodeConstants.EVENT_TRT_CLSF_CD_20.equals(couponVo.getEventTrtClsfCd()) && StringUtil.defaultString(svo.getPrdClsId(), "").equals(couponVo.getCpnUseTrtId())) { //상품별
                                insertCoupon = true;
                            } else if (CodeConstants.EVENT_TRT_CLSF_CD_30.equals(couponVo.getEventTrtClsfCd()) && StringUtil.defaultString(svo.getCtgrCdId(), "").contains(StringUtil.defaultString(couponVo.getCpnUseTrtId(), "blank"))) { //카테고리
                                insertCoupon = true;
                            } else if (CodeConstants.EVENT_TRT_CLSF_CD_40.equals(couponVo.getEventTrtClsfCd()) && StringUtil.defaultString(svo.getBrndId(), "").equals(couponVo.getCpnUseTrtId())) {   //브랜드
                                insertCoupon = true;
                            } else if (CodeConstants.EVENT_TRT_CLSF_CD_50.equals(couponVo.getEventTrtClsfCd()) && StringUtil.defaultString(svo.getDlrId(), "").equals(couponVo.getCpnUseTrtId())) {    //공급업체
                                insertCoupon = true;
                            } else if (CodeConstants.EVENT_TRT_CLSF_CD_60.equals(couponVo.getEventTrtClsfCd()) && StringUtil.defaultString(svo.getMdId(), "").equals(couponVo.getCpnUseTrtId())) {     //MD
                                insertCoupon = true;
                            } else if (CodeConstants.EVENT_TRT_CLSF_CD_70.equals(couponVo.getEventTrtClsfCd())) { //TODO PGM ->편성프로그램ID 가져오는 곳 확인필요.
                                LOG.debug("코드 추가 해야 함");
                            } else if (CodeConstants.EVENT_TRT_CLSF_CD_80.equals(couponVo.getEventTrtClsfCd()) && StringUtil.defaultString(svo.getPkprdId(), "").equals(couponVo.getCpnUseTrtId())) {  //팩상품
                                insertCoupon = true;
                            } else if (CodeConstants.EVENT_TRT_CLSF_CD_90.equals(couponVo.getEventTrtClsfCd())) {                                                 //전체
                                insertCoupon = true;
                            }
                        }

                        if (rvo.getRmvCouponList() != null) {
                            for (OrderCouponRVO rmvCpn : rvo.getRmvCouponList()) {
                                if (couponVo.getCpnId().equals(rmvCpn.getCpnId())) {
                                    if (CodeConstants.EVENT_TRT_CLSF_CD_10.equals(rmvCpn.getEventTrtClsfCd()) && StringUtil.defaultString(svo.getPrdId(), "").equals(rmvCpn.getCpnUseTrtId())) {            //상품
                                        insertCoupon = false;
                                    } else if (CodeConstants.EVENT_TRT_CLSF_CD_20.equals(rmvCpn.getEventTrtClsfCd()) && StringUtil.defaultString(svo.getPrdClsId(), "").equals(rmvCpn.getCpnUseTrtId())) { //상품별
                                        insertCoupon = false;
                                    } else if (CodeConstants.EVENT_TRT_CLSF_CD_30.equals(rmvCpn.getEventTrtClsfCd()) && StringUtil.defaultString(svo.getCtgrCdId(), "").contains(StringUtil.defaultString(rmvCpn.getCpnUseTrtId(), "blank"))) { //카테고리
                                        insertCoupon = false;
                                    } else if (CodeConstants.EVENT_TRT_CLSF_CD_40.equals(rmvCpn.getEventTrtClsfCd()) && StringUtil.defaultString(svo.getBrndId(), "").equals(rmvCpn.getCpnUseTrtId())) {   //브랜드
                                        insertCoupon = false;
                                    } else if (CodeConstants.EVENT_TRT_CLSF_CD_50.equals(rmvCpn.getEventTrtClsfCd()) && StringUtil.defaultString(svo.getDlrId(), "").equals(rmvCpn.getCpnUseTrtId())) {    //공급업체
                                        insertCoupon = false;
                                    } else if (CodeConstants.EVENT_TRT_CLSF_CD_60.equals(rmvCpn.getEventTrtClsfCd()) && StringUtil.defaultString(svo.getMdId(), "").equals(rmvCpn.getCpnUseTrtId())) {     //MD
                                        insertCoupon = false;
                                    } else if (CodeConstants.EVENT_TRT_CLSF_CD_70.equals(rmvCpn.getEventTrtClsfCd())) { //TODO PGM ->편성프로그램ID 가져오는 곳 확인필요.
                                        LOG.debug("코드 추가 해야 함");
                                    } else if (CodeConstants.EVENT_TRT_CLSF_CD_80.equals(rmvCpn.getEventTrtClsfCd()) && StringUtil.defaultString(svo.getPkprdId(), "").equals(rmvCpn.getCpnUseTrtId())) {  //팩상품
                                        insertCoupon = false;
                                    }
                                }
                            }
                        }
                        //마진률 계산해서 마진률을 초과하면 쿠폰을 제외함.
                        if (!CodeConstants.CPN_TP_CD_30.equals(couponVo.getCpnTpCd()) && insertCoupon == true) {
                            if (svo != null) {
                                //1.마진률 계산
                                //AS-IS 쿠폰 기준마진율 계산 (판매가 - 할인가 - 매체할인 - 쿠폰할인가 - 매입가 / 판매가 - 할인가 - 매체할인 - 쿠폰할인가) * 100
                                // 판매가 - 할인가 - 매체할인 = 최저할인가
                                BigDecimal margin = new BigDecimal(0);

                                // 상품의 최저 할인가 - 쿠폰 할인 금액이 > 0
                                if (svo.getLowestPrice().subtract(couponVo.getDsnAmt()).compareTo(new BigDecimal(0)) == 1) {
                                    if (CodeConstants.FEE_RT_AMT_TP_CD_RT.equals(couponVo.getFeeRtAmntTpCd())) { // 정률
                                        BigDecimal tmpDiscountAmt = svo.getLowestPrice().multiply(couponVo.getOfrAmt().divide(BigDecimal.valueOf(100)));

                                        // KSHOPSR-3695 쿠폰 기준마진율 계산시 최대할인금액 적용
                                        if (couponVo.getMaxDsnAmt() == null || BigDecimal.ZERO.equals(couponVo.getMaxDsnAmt())) {
                                            // 최대할인금액 설정 없는 경우 쿠폰 할인금액 적용
                                        } else if (tmpDiscountAmt.compareTo(couponVo.getMaxDsnAmt()) > 0) {
                                            // 최대할인금액 보다 쿠폰 할인금액 큰 경우 쿠폰 최대할인금액 적용
                                            tmpDiscountAmt = couponVo.getMaxDsnAmt();
                                        }

                                        margin = svo.getLowestPrice().subtract(tmpDiscountAmt).subtract(svo.getPrsPc())
                                                .multiply(new BigDecimal(100)).divide(svo.getLowestPrice().subtract(tmpDiscountAmt), 2, BigDecimal.ROUND_HALF_UP);

                                    } else { // 정액
                                        margin = svo.getLowestPrice().subtract(couponVo.getDsnAmt()).subtract(svo.getPrsPc())
                                                .multiply(new BigDecimal(100)).divide(svo.getLowestPrice().subtract(couponVo.getDsnAmt()), 2, BigDecimal.ROUND_HALF_UP);
                                    }
                                } else {
                                    insertCoupon = false;
                                }

                                if (margin.compareTo(couponVo.getStdMagnRt()) < 0) {
                                    insertCoupon = false;
                                }
                            } else {
                                insertCoupon = false;
                                svo = new ProductSVO();
                            }
                        }
                        // 배송비 쿠폰은 한종류의 상품을 하나만 구매할때만 노출함.
                        if (CodeConstants.CPN_TP_CD_30.equals(couponVo.getCpnTpCd())) {
                            insertCoupon = false;
                        }

                        // 소싱매체구분 적용.
                        if (!"00".equals(svo.getSrcngMdaTpCd()) && !"00".equals(couponVo.getSrcngMdaTpCd()) && !StringUtil.defaultString(svo.getSrcngMdaTpCd(), "").equals(couponVo.getSrcngMdaTpCd())) {
                            insertCoupon = false;
                        }

                        // 제휴사인입시 쿠폰 노출여부 체크
                        if (CodeConstants.YN_N.equals(couponVo.getWhlAllChnlYn())
                                && !StringUtils.defaultIfBlank(couponVo.getAllCoId(), "blank").contains(StringUtils.defaultIfBlank(svo.getAllCoId(), "empty"))) {
                            insertCoupon = false;
                        }

                        // 제휴사가 라이브홈(000007), 홈쇼핑모아(000004)이 혼합상품일 경우 해당 제휴사 쿠폰적용 예외처리
                        if ("20".equals(svo.getPrdSpTpCd()) && "000007,000004".contains(StringUtils.defaultIfBlank(svo.getAllCoId(), ""))
                                && (StringUtils.defaultIfBlank(couponVo.getAllCoId(), "blank").contains("000007") || StringUtils.defaultIfBlank(couponVo.getAllCoId(), "blank").contains("000004"))) {
                            insertCoupon = false;
                        }

                        tmpCouponVo = (OrderCouponRVO) couponVo.clone();
                    } // end for

                }

                // 위에 쿠폰 리스트에서 하나씩 가져와서, promoCouponList에 들어 있지 않다면, setCoupon을 해주는데.. 여기에는 이게 왜 있는 거지?
                if (insertCoupon) {
                    setCoupon(rvo, tmpCouponVo, svo.getLowestPrice());
                    tmpCouponVo = new OrderCouponRVO();
                    insertCoupon = false;
                }

                //쿠폰 금액별 정렬
                if (rvo.getPromoCouponList() != null && !rvo.getPromoCouponList().isEmpty()) {
                    rvo.getPromoCouponList().sort(Comparator.reverseOrder());
                    if (!rvo.getPromoCouponList().isEmpty()) {
                        for (int i = 0; i < rvo.getPromoCouponList().size(); i++) {
                            if (i == 0) {
                                rvo.setMaxDiscount(svo.getLowestPrice().subtract(rvo.getPromoCouponList().get(i).getDsnAmt()));
                                rvo.setTotalDiscountPrice(rvo.getPromoCouponList().get(i).getDsnAmt());
                            }
                        }
                    }
                }
            }

        } catch (RestException e) {
            throw new RestException(e.getMessage());
        }
        return rvo;
    }

    private void setCoupon(ProductWithRelevantInfoRVO pVo, OrderCouponRVO cVo, BigDecimal lowestPrice) {
        //TODO 할인금액(ARS,일시불) 제외하고 계산
        // 적용기준 금액보다 상품금액이 큰 경우에만 쿠폰 세팅.
        if (lowestPrice.subtract(cVo.getApStdAmt()).intValue() > 0) {
            // 정률인 경우 금액으로 계산.
            if (CodeConstants.FEE_RT_AMT_TP_CD_RT.equals(cVo.getFeeRtAmntTpCd())) {
                BigDecimal tmpDiscountAmt = lowestPrice.multiply(cVo.getOfrAmt().divide(BigDecimal.valueOf(100)));

                if (cVo.getMaxDsnAmt().compareTo(tmpDiscountAmt) > 0 || BigDecimal.valueOf(0).compareTo(cVo.getMaxDsnAmt()) == 0) {
                    // 정률 쿠폰인 경우 1원단위는 버린다.
                    cVo.setDsnAmt(tmpDiscountAmt.divide(BigDecimal.valueOf(10), 0, BigDecimal.ROUND_FLOOR).multiply(BigDecimal.valueOf(10)));
                } else {
                    cVo.setDsnAmt(cVo.getMaxDsnAmt());
                }
            } else if (CodeConstants.FEE_RT_AMT_TP_CD_AMT.equals(cVo.getFeeRtAmntTpCd())) { // 정액
                BigDecimal tmpDiscountAmt = cVo.getOfrAmt();
                if (cVo.getMaxDsnAmt().compareTo(tmpDiscountAmt) > 0 || BigDecimal.valueOf(0).compareTo(cVo.getMaxDsnAmt()) == 0) {
                    cVo.setDsnAmt(tmpDiscountAmt);
                } else {
                    cVo.setDsnAmt(cVo.getMaxDsnAmt());
                }
            }

            //쿠폰 세팅.
            if (CodeConstants.CPN_TP_CD_10.equals(cVo.getCpnTpCd())) {
                if (pVo.getPromoCouponList() == null) {
                    pVo.setPromoCouponList(new ArrayList<OrderCouponRVO>());
                }

                // 이미 들어가 있는 쿠폰이라면, 넣지 않는다.
                if (pVo.getPromoCouponList() != null) {

                    if (pVo.getPromoCouponList().isEmpty()) {
                        pVo.getPromoCouponList().add(cVo);
                    } else {
                        boolean inFlag = true;
                        for (int i = 0; i < pVo.getPromoCouponList().size(); i++) {
                            if (pVo.getPromoCouponList().get(i).getCpnId().equals(cVo.getCpnId())
                                    && pVo.getPromoCouponList().get(i).getIntgEventId().equals(cVo.getIntgEventId())) {
                                inFlag = false;
                                break;
                            }
                        }
                        if (inFlag) {
                            pVo.getPromoCouponList().add(cVo);
                        }
                    }
                }
            }
        }
    }

    // 비 회원(비 로그인) 일때 최대 할인가 구하기
    @Override
    public ProductWithRelevantInfoRVO getCpnInfoByPrdForNLgn(ProductWithRelevantInfoRVO svo) {
        ProductWithRelevantInfoRVO rvo = new ProductWithRelevantInfoRVO();

        // 일단, 로그 출력
        if (!svo.getPromotion().getDownloadCouponList().isEmpty()) {
            for (int i = 0; i < svo.getPromotion().getDownloadCouponList().size(); i++) {
                LOG.info(">>>>> DownloadCouponList : id ({}), IntgEventId ({}, name({}) ) ", svo.getPromotion().getDownloadCouponList().get(i).getCpnId(),
                        svo.getPromotion().getDownloadCouponList().get(i).getIntgEventId(), svo.getPromotion().getDownloadCouponList().get(i).getCpnNm());
            }
        }

        // 비즈니스 로직
        boolean insertCoupon = false;
        CouponRVO tmpCouponVo = new CouponRVO();

        if (svo.getPromotion().getDownloadCouponList() != null && !svo.getPromotion().getDownloadCouponList().isEmpty()) {
            for (CouponRVO couponVo : svo.getPromotion().getDownloadCouponList()) {
                // 마진율 구하기
                // AS-IS 쿠폰 기준마진율 계산 (판매가 - 할인가 - 매체할인 - 쿠폰할인가 - 매입가 / 판매가 - 할인가 - 매체할인 - 쿠폰할인가) * 100
                // 판매가 - 할인가 - 매체할인 = 최저할인가
                BigDecimal margin = new BigDecimal(0);
                insertCoupon = true;

                // 상품의 최저 할인가 - 최대 쿠폰 할인 금액이 > 0 
                //if( svo.getLowestPrice().subtract(couponVo.getMaxDsnAmt()).compareTo(new BigDecimal(0)) == 1 ) {
                if (CodeConstants.FEE_RT_AMT_TP_CD_RT.equals(couponVo.getFeeRtAmntTpCd())) { // 정률

                    // 최저가 * 할인율
                    BigDecimal tmpDiscountAmt = svo.getLowestPrice().multiply(couponVo.getCpnApAmt().divide(BigDecimal.valueOf(100)));

                    // 쿠폰 기준마진율 계산시 최대할인금액 적용
                    if (couponVo.getMaxDsnAmt() == null || BigDecimal.ZERO.equals(couponVo.getMaxDsnAmt()) || couponVo.getMaxDsnAmt().compareTo(BigDecimal.ZERO) == 0) {
                        // 최대할인금액 설정 없는 경우 쿠폰 할인금액 적용
                    } else if (tmpDiscountAmt.compareTo(couponVo.getMaxDsnAmt()) > 0) {
                        // 최대할인금액 보다 쿠폰 할인금액 큰 경우 쿠폰 최대할인금액 적용
                        tmpDiscountAmt = couponVo.getMaxDsnAmt();
                    }

                    margin = svo.getLowestPrice().subtract(tmpDiscountAmt).subtract(svo.getPromotion().getTargetRvo().getPrsPc())
                            .multiply(new BigDecimal(100)).divide(svo.getLowestPrice().subtract(tmpDiscountAmt), 2, BigDecimal.ROUND_HALF_UP);
                } else { // 정액

                    margin = svo.getLowestPrice().subtract(couponVo.getCpnApAmt()).subtract(svo.getPromotion().getTargetRvo().getPrsPc())
                            .multiply(new BigDecimal(100)).divide(svo.getLowestPrice().subtract(couponVo.getCpnApAmt()), 2, BigDecimal.ROUND_HALF_UP);
                }


                if (margin.compareTo(couponVo.getStdMagnRt()) < 0) {
                    insertCoupon = false;
                }
                //} 


                // 소싱매체구분 적용.
                if (!"00".equals(svo.getSrcngMdaTpCd()) && !"00".equals(couponVo.getSrcngMdaTpCd()) && !StringUtil.defaultString(svo.getSrcngMdaTpCd(), "").equals(couponVo.getSrcngMdaTpCd())) {
//                    couponLog.append("level : 7").append(" SrcngMdaTpCd : ").append(svo.getSrcngMdaTpCd());
                    insertCoupon = false;
                }

                if (insertCoupon) {
                    tmpCouponVo = (CouponRVO) couponVo.clone();
                    setCoupon(rvo, tmpCouponVo, svo.getLowestPrice());
                    tmpCouponVo = new CouponRVO();
                }
            } // end for

            //쿠폰 금액별 정렬
            if (rvo.getPromotion() != null && rvo.getPromotion().getDownloadCouponList() != null && !rvo.getPromotion().getDownloadCouponList().isEmpty()) {
                rvo.getPromotion().getDownloadCouponList().sort(Comparator.reverseOrder());
                if (!rvo.getPromotion().getDownloadCouponList().isEmpty()) {
                    for (int i = 0; i < rvo.getPromotion().getDownloadCouponList().size(); i++) {
                        if (i == 0) {
                            rvo.setMaxDiscount(svo.getLowestPrice().subtract(rvo.getPromotion().getDownloadCouponList().get(i).getCpnApAmt()));
                            rvo.setTotalDiscountPrice(rvo.getPromotion().getDownloadCouponList().get(i).getCpnApAmt());
                        }
                    }
                }
            }
        }
        return rvo;
    }

    private void setCoupon(ProductWithRelevantInfoRVO pVo, CouponRVO cVo, BigDecimal lowestPrice) {
        // 적용기준 금액보다 상품금액이 큰 경우에만 쿠폰 세팅.
        if (lowestPrice.subtract(cVo.getApStdAmt()).intValue() > 0) {
            // 정률인 경우 금액으로 계산.
            if (CodeConstants.FEE_RT_AMT_TP_CD_RT.equals(cVo.getFeeRtAmntTpCd())) {
                BigDecimal tmpDiscountAmt = lowestPrice.multiply(cVo.getCpnApAmt().divide(BigDecimal.valueOf(100)));

                if (cVo.getMaxDsnAmt().compareTo(tmpDiscountAmt) > 0 || BigDecimal.valueOf(0).compareTo(cVo.getMaxDsnAmt()) == 0) {
                    // 정률 쿠폰인 경우 1원단위는 버린다.
                    cVo.setCpnApAmt(tmpDiscountAmt.divide(BigDecimal.valueOf(10), 0, BigDecimal.ROUND_FLOOR).multiply(BigDecimal.valueOf(10)));
                } else {
                    cVo.setCpnApAmt(cVo.getMaxDsnAmt());
                }
            } else if (CodeConstants.FEE_RT_AMT_TP_CD_AMT.equals(cVo.getFeeRtAmntTpCd())) { // 정액
                BigDecimal tmpDiscountAmt = cVo.getCpnApAmt();
                if (cVo.getMaxDsnAmt().compareTo(tmpDiscountAmt) > 0 || BigDecimal.valueOf(0).compareTo(cVo.getMaxDsnAmt()) == 0) {
                    cVo.setCpnApAmt(tmpDiscountAmt);
                } else {
                    cVo.setCpnApAmt(cVo.getMaxDsnAmt());
                }
            }

            //쿠폰 세팅.
            if (pVo.getPromotion() == null) {
                pVo.setPromotion(new PromotionResponse());
                pVo.getPromotion().setDownloadCouponList(new ArrayList<CouponRVO>());
            }

            // KSHOPSR-14033 상품의 가격이 쿠폰의 할인가보다 작은경우 제외 처리
            if (lowestPrice.subtract(cVo.getCpnApAmt()).compareTo(new BigDecimal(0)) == 1) {
                pVo.getPromotion().getDownloadCouponList().add(cVo);
            }

        }
    }

    @Override
    public boolean orderHistoryCheck(CustomerWithProductSVO svo) throws RestException {
        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(custordApiUrl + "/customer/orderHistoryCheck/", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                return restResponse.getData();
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return false;
    }


    @Override
    public RestResponse<List<CouponRVO>> getGdasPromotionPntList(EventValidationSVO svo) throws RestException {
        RestResponse<List<CouponRVO>> restResponse = null;
        try {
            restResponse = ((ResponseEntity<RestResponse<List<CouponRVO>>>) restUtil.sendPOSTRestFul(custordApiUrl + "/promotion/getGdasPromotionPntList", svo, RestResponse.class, restUtil.getHeader())).getBody();
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return restResponse;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<Integer> getGdasIntgCunt(GoodsAssessmentListSVO svo) throws RestException {
        RestResponse<Integer> restResp = null;
        try {
            restResp = (RestResponse<Integer>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/getGdasIntgCunt", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    /**
     * 앱카드 노출여부
     * @param CustomerSVO
     * @return CustomerRVO
     */
    @SuppressWarnings("unchecked")
    @Override
    public CustomerRVO searchAppCrdErrYN(CustomerSVO svo) throws RestException {
        CustomerRVO customerRVO = null;

        try {
            RestResponse<CustomerRVO> restResponse = ((ResponseEntity<RestResponse<CustomerRVO>>) restUtil.sendPOSTRestFul(custordApiUrl + "/customer/searchAppCrdErrYN/", svo, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                customerRVO = objectMapper.convertValue(restResponse.getData(), CustomerRVO.class);
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return customerRVO;
    }

    /**
     * 고객등급조회
     * @param CustomerSVO
     * @return CustomerRVO
     */
    @Override
    @SuppressWarnings("unchecked")
    public CustomerRVO searchCstLevel(CustomerSVO customerSVO) throws RestException {
        CustomerRVO customerRVO = null;
        try {
            RestResponse<CustomerRVO> restResp = (RestResponse<CustomerRVO>) restUtil
                    .sendPOSTRestFul(custordApiUrl + "/customer/searchCstLevel", customerSVO, RestResponse.class, restUtil.getHeader()).getBody();

            if (HttpStatus.OK.toString().equals(restResp.getResultCode())) {
                customerRVO = objectMapper.convertValue(restResp.getData(), CustomerRVO.class);
            }
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return customerRVO;
    }

    @Override
    public boolean addRecentProductNew(RecentProductSVO recentProductSVO) throws RestException {
        boolean result = false;
        try {
            result = prodMgmt.addRecentProductNewKey(recentProductSVO);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return result;
    }

    @Override
    public List<String> getRecentProductNew(String device) throws RestException {
        RecentProductSVO recentProductSVO = new RecentProductSVO();
        List<String> resultString = new ArrayList<String>();
        try {
            if (!StringUtil.isEmpty(SessionUtil.getCstId())) {
                recentProductSVO.setCstId(SessionUtil.getCstId());
            }
            if (!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
                recentProductSVO.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
            }

            if (!StringUtil.isEmpty(SessionUtil.getCstGdTpCd())) {
                String cstGdTpCd = SessionUtil.getCstGdTpCd();
                String gradeExpoMmrClsfCd = GradeExpoMmrClsfCdEnum.toEnum(cstGdTpCd, SessionUtil.getCstClsfCd()).getCode();
                recentProductSVO.setGradeExpoMmrClsfCd(gradeExpoMmrClsfCd);
            }
            recentProductSVO.setDevice(device);
            resultString = recentProductService.getRecentProductNew(recentProductSVO); // prodMgmt.getRecentProduct(recentProductSVO);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return resultString;
    }

    @Override
    public boolean deleteRecentProductNew(String cstId, String prdId) throws RestException {
        boolean result = false;
        try {
            result = prodMgmt.deleteRecentProductNewKey(cstId, prdId);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return result;
    }

    @Override
    public boolean deleteRecentProductList(String cstId) throws RestException {
        boolean result = false;
        try {
            result = prodMgmt.removeRecentProductList(cstId);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public ProductRmRVO getRmProductInfo(String prdId) throws RestException{
        ProductRmRVO rmRes = null;
        try {

            RestResponse<ProductRmRVO> rmResp = (RestResponse<ProductRmRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/getRmProductInfo", prdId, RestResponse.class, restUtil.getHeader()).getBody();

            if (rmResp != null && rmResp.getResultCode() != null && HttpStatus.OK.toString().equals(rmResp.getResultCode())) {
                rmRes = objectMapper.convertValue(rmResp.getData(), ProductRmRVO.class);
            }
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }

        return rmRes;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<RmValidationRVO> getRmValidationResult(RmValidationSVO rmSvo) throws RestException {
        List<RmValidationRVO> rmList = new ArrayList<>();
        try {
            RestResponse<List<RmValidationRVO>> res = (RestResponse<List<RmValidationRVO>>) restUtil.sendPOSTRestFul(custordApiUrl + "/rm/rmValidation", rmSvo, RestResponse.class, restUtil.getHeader()).getBody();
            if (res != null && res.getResultCode() != null && HttpStatus.OK.toString().equals(res.getResultCode())) {
                TypeReference<List<RmValidationRVO>> typeRef = new TypeReference<List<RmValidationRVO>>() {};
                rmList = objectMapper.convertValue(res.getData(), typeRef);
            }
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return rmList;
    }

    @Override
    public ProductWithRelevantInfoRVO getCpnInfoByPrdEnhanced(ProductSVO svo, ProductWithRelevantInfoRVO productModel) {
        ProductWithRelevantInfoRVO rvo = null;
        try {
            // 제외 리스트 조회를 위해서 파라미터 셋팅
            svo.setPrdClsId(productModel.getPrdClsId());
            svo.setCtgrCdId(productModel.getCtgrCdId());
            svo.setBrndId(productModel.getBrndId());
            svo.setDlrId(productModel.getDlrId());
            svo.setMdId(productModel.getMdId());
            svo.setPkprdId(productModel.getPkprdId());

            // 마진율 계산에 필요
            svo.setPrdCpnUseImpssYn(productModel.getPrdCpnUseImpssYn());  //상품쿠폰사용불가여부
            svo.setLowestPrice(productModel.getLowestPrice()); // 최저 할인가
            svo.setPrsPc(productModel.getPromotion().getTargetRvo().getPrsPc()); // 매입가격
            svo.setSrcngMdaTpCd(productModel.getSrcngMdaTpCd()); // 소싱매체구분코드
            svo.setPrdSpTpCd(productModel.getPrdSpTpCd()); // 상품형태구분코드
            RestResponse<ProductWithRelevantInfoRVO> restResponse = restUtil.sendPOSTRestFul(custordApiUrl + "/order/getCpnInfoByPrd", svo, new ParameterizedTypeReference<RestResponse<ProductWithRelevantInfoRVO>>() {}, restUtil.getHeader());

            if (restResponse != null && HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = restResponse.getData();

                // 새로운 중복쿠폰 처리 로직 적용
                if (rvo.getMyCouponList() != null && !rvo.getMyCouponList().isEmpty() && "N".equals(svo.getPrdCpnUseImpssYn())) {

                    // cpnId별로 cpnIseSeq가 가장 큰 쿠폰만 필터링하여 원본 리스트 교체
                    List<OrderCouponRVO> deduplicatedList = rvo.getMyCouponList().stream()
                        .collect(Collectors.groupingBy(OrderCouponRVO::getCpnId))
                        .values()
                        .stream()
                        .map(coupons -> coupons.stream()
                            .max(Comparator.comparing(coupon ->
                                coupon.getCpnIseSeq() != null ? Long.parseLong(coupon.getCpnIseSeq()) : 0L))
                            .orElse(null))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());

                    rvo.setMyCouponList(deduplicatedList);

                    // 이제 기존 로직 그대로 사용
                    CouponApplicationResult result = productPromotionService.processOptimalCoupons(
                            svo,
                            rvo.getMyCouponList(),
                            rvo.getRmvCouponList()
                    );

                    // 적용 가능한 모든 쿠폰을 promoCouponList에 저장
                    List<OrderCouponRVO> allApplicableCoupons = new ArrayList<>();

                    if (result.getApplicableNormalCoupons() != null) {
                        allApplicableCoupons.addAll(result.getApplicableNormalCoupons());
                    }

                    if (result.getApplicableDuplicateCoupons() != null) {
                        allApplicableCoupons.addAll(result.getApplicableDuplicateCoupons());
                    }

                    // 선택된 쿠폰들에 할인금액 설정 (기존 로직 유지)
                    if (result.getSelectedNormalCoupon() != null) {
                        result.getSelectedNormalCoupon().setDsnAmt(result.getNormalCouponDiscount());
                    }

                    if (result.getSelectedDuplicateCoupon() != null) {
                        result.getSelectedDuplicateCoupon().setDsnAmt(result.getDuplicateCouponDiscount());
                    }

                    rvo.setPromoCouponList(allApplicableCoupons);
                    rvo.setMaxDiscount(result.getFinalDiscountPrice());
                    rvo.setTotalDiscountPrice(result.getTotalDiscountAmount());
                    rvo.setCouponApplicationResult(result);
                } else {
                    // 쿠폰 사용 불가능한 경우 빈 리스트 설정
                    rvo.setPromoCouponList(new ArrayList<>());
                    rvo.setMaxDiscount(svo.getLowestPrice());
                    rvo.setTotalDiscountPrice(BigDecimal.ZERO);
                }
            }
        } catch (RestException e) {
            LOG.error(">>>>> (Enhanced) 쿠폰 정보 조회 중 오류 발생: {}", e.getMessage());
        } catch (Exception e) {
            LOG.error(">>>>> (Enhanced) 예상치 못한 오류 발생: {}", e.getMessage());
        }
        return rvo;
    }

    @Override
    @SuppressWarnings("unchecked")
    public BigDecimal getUsePssPnAmt(String cstId) {
        BigDecimal usPssPnAmt = BigDecimal.ZERO;
        SavePointSummarySVO svo = new SavePointSummarySVO();
        svo.setCustId(cstId);
        try {
            RestResponse<Integer> restResponse = (RestResponse<Integer>) restUtil.sendPOSTRestFul(custordApiUrl + "/mypage/getUsePssPnAmt", svo, RestResponse.class, restUtil.getHeader()).getBody();
            if (restResponse != null && Objects.equals(restResponse.getResultCode(), HttpStatus.OK.toString())) {
                return BigDecimal.valueOf(restResponse.getData());
            }
        } catch (Exception e) {
            LOG.error("getUsePssPnAmt error: {}", e.getMessage());
        }
        return usPssPnAmt;
    }

    @Override
    public List<CouponRVO> getGdasPromotionPntList2(EventValidationSVO svo) {
        try {
            RestResponse<List<CouponRVO>> couponRvo = restUtil.sendPOSTRestFul(custordApiUrl + "/promotion/getGdasPromotionPntList", svo, new ParameterizedTypeReference<RestResponse<List<CouponRVO>>>() {}, restUtil.getHeader());
            if (couponRvo != null) {
                return couponRvo.getData();
            }
        } catch (Exception e) {
            LOG.error("getGdasPromotionPntList2 error: {}", e.getMessage());
        }
        return null;
    }

    @Override
    public List<String> getNoUserRecentProductSummary(RecentProductSVO recentProductSVO, String device) throws RestException {
        List<String> resultString = new ArrayList<String>();
        try {
            if (!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
                recentProductSVO.setExpoMmrClsfCd("001");
            }
            recentProductSVO.setDevice(device);
            resultString = recentProductService.getNoUserRecentProductSummary(recentProductSVO); // prodMgmt.getRecentProduct(recentProductSVO);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return resultString;
    }

    @Override
    public Map<String, ProductDetailNewBannerRVO> getProductListBadge(ProductListBadgeSVO productListBadgeSVO) {
        try {
            RestResponse<Map<String, ProductDetailNewBannerRVO>> res = (RestResponse<Map<String, ProductDetailNewBannerRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/getProductListBadge", productListBadgeSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(res.getResultCode())) {
                TypeReference<Map<String, ProductDetailNewBannerRVO>> typeRef = new TypeReference<Map<String, ProductDetailNewBannerRVO>>() {
                };
                return objectMapper.convertValue(res.getData(), typeRef);
            }
        } catch (Exception e) {
            LOG.error("getProductListBadge error: {}", e.getMessage());
        }
        return Collections.emptyMap();
    }

    @Override
    public ProductMetaRVO getPackproductMetaInfo(ProductMetaSVO svo, boolean isLogin, HttpServletRequest request) throws RestException {
        RestResponse<ProductMetaRVO> restResponse;

        try {
            restResponse = restUtil.sendPOSTRestFul(
                dspApiUrl + "/packproduct/packproductMetaInfo",
                    svo,
                    new ParameterizedTypeReference<RestResponse<ProductMetaRVO>>() {},
                    restUtil.getHeader()
            );
        } catch (RestException e) {
            throw e;
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }

        if (restResponse == null) {
            throw new RestException(HttpStatus.BAD_REQUEST, "상품 정보가 없습니다.");
        }

        ProductMetaRVO rvo = restResponse.getData();
        String resultMessage = restResponse.getResultMessage();

        if (rvo == null) {
            String message = StringUtil.defaultString(resultMessage, "상품 정보가 없습니다.");
            throw new RestException(HttpStatus.BAD_REQUEST, message);
        }

        if (SaleStatus.YOU_SHALL_NOT_PASS.equals(rvo.getSaleStatus())) {
            throw new RestException(HttpStatus.BAD_REQUEST, "상품상세 진입불가 상품입니다.");
        }

        // 1-1. 구성상품 중 성인상품 체크
        List<ProductMetaRVO> productList = rvo.getProductMetaList();
        boolean hasAdultProduct = productList.stream()
            .anyMatch(product -> YN_Y.equals(product.getAdltPrdYn()));

        if (hasAdultProduct) {
            String redirectType = getAdultProductRedirectType(isLogin);
            if (redirectType != null) {
                return createPackAdultRedirectRVO(svo.getPrdId(), redirectType, request);
            }
        }

        return rvo;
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

    private ProductMetaRVO createPackAdultRedirectRVO(String pkprdId, String redirectType, HttpServletRequest request) {
        StringBuffer sbParams = createRedirectParams(request);
        ProductMetaRVO basicRvo = new ProductMetaRVO();
        ProductRedirectRVO redirectRvo = new ProductRedirectRVO();
        redirectRvo.setNeedRedirect(true);
        redirectRvo.setRedirectType(redirectType);
        redirectRvo.setRedirectId(pkprdId);
        redirectRvo.setRedirectParams(sbParams.toString());
        basicRvo.setRedirectInfo(redirectRvo);
        return basicRvo;
    }

    private StringBuffer createRedirectParams(HttpServletRequest request) {
        Map<String, String[]> paramMap = request.getParameterMap();
        StringBuffer sbParams = new StringBuffer();
        for (String key : paramMap.keySet()) {
            for (int i = 0; i < paramMap.get(key).length; i++) {
                sbParams.append(StringUtils.isEmpty(sbParams) ? "?" : "&");
                sbParams.append(String.format("%s=%s", key, paramMap.get(key)[i]));
            }
        }
        return sbParams;
    }

}
