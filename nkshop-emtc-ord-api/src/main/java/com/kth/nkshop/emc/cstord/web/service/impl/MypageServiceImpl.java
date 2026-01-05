/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emc.cstord.web.service.impl;

import static com.kth.nkshop.emc.cstord.web.util.ServletUtil.getOriginHeader;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.auth.JwtConfig;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emtc.domain.cst.mypage.*;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;

import com.kth.nkshop.emtc.domain.cst.mypage.mobilePhoneAddress.MobilePhoneAddressRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.mobilePhoneAddress.MobilePhoneAddressSVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanSVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.tvapp.util.DateUtil;
import com.kth.nkshop.emc.cstord.web.dto.SrClsDto;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.MypageService;
import com.kth.nkshop.emc.datacache.web.dsp.BroadcastMgmt;
import com.kth.nkshop.emc.datacache.web.dsp.CustomerDataMgmt;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerReceptionRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerReceptionSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.changeDelivery.ChangeDeliveryInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponApplyNmRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponApplyNmSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponDownListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerInfoUpdateSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostCityListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostSiGuGunListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostSiGuGunListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.EntryEventRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EntryEventSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryDeleteSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryProductRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryProductSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySaveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.BestProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentModifySVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import com.kth.nkshop.emtc.domain.ord.order.PgBankCodeVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockSVO;

import lombok.RequiredArgsConstructor;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.02.08    yhmoon76        최초작성
 *      </pre>
 * @since 2019.02.08
 */
@Service("CstMypageServiceImpl")
@RequiredArgsConstructor
public class MypageServiceImpl implements MypageService {
	
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(MypageServiceImpl.class);
    
    public static final String CUSTOMER_SMS_SENDER = "18998869";
    public static final String CUSTOMER_SMS_TEMPLATE_NO = "0154";
    public static final String CUSTOMER_SMS_TEMPLATE_NAME = "K쇼핑 수신여부 발송";
    
    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    @Value("${api.dsp.url}")
    private String dspApiUrl;

    /* Api 호출 URL */
    @Value("${api.bo.url}")
    private String boApiUrl;
    
    @Autowired
    protected Aes256Cipher aes256Cipher;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * TOBE 이미지 호스트
     */
    private String tobeImageHost = "https://imgs-d.kshop.co.kr/d2";
    /**
     * ASIS 이미지 호스트
     */
    private String asisImageHost = "https://imgs.kshop.co.kr";

    @Autowired
	private CustomerDataMgmt customerDataMgmt;
    
    @Autowired
    private CustomerService customerService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    JwtConfig jwtConfig = null;
    
    @Autowired
    private MessageSource messageSource;

    @Autowired
    private RestTemplate restTemplate;
    
    final CstOrdApi ordApi;


    /**
     * 방송알림 리스트 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getBroadcastNtfcList(com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSVO)
     */
    @Override
    public PagingVO<BroadcastNotificationRVO> getBroadcastNtfcList(BroadcastNotificationSVO broadcastNtfcSvo) throws ViewException {
        PagingVO<BroadcastNotificationRVO> pageRvo = null;
        try {
            @SuppressWarnings("unchecked")
            RestResponse<PagingVO<BroadcastNotificationRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<BroadcastNotificationRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastNotification/findBroadcastNtfcList", broadcastNtfcSvo, RestResponse.class, restUtil.getHeader())).getBody();
//            RestResponse<PagingVO<BroadcastNotificationRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<BroadcastNotificationRVO>>>) restUtil.sendPOSTRestFul("http://www-l.kshop.co.kr:9012/display/api/broadcastNotification/findBroadcastNtfcList", broadcastNtfcSvo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                pageRvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<BroadcastNotificationRVO>>() {});
                return pageRvo;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return pageRvo;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "나의 방송알림 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getCustomerReception(com.kth.nkshop.emtc.domain.cst.customer.CustomerReceptionSVO)
     */
    @Override
    public CustomerReceptionRVO getCustomerReception(CustomerReceptionSVO customerSvo) throws ViewException {
        CustomerReceptionRVO customerRvo = new CustomerReceptionRVO();
        try {
            @SuppressWarnings("unchecked")
            RestResponse<CustomerReceptionRVO> restResponse = ((ResponseEntity<RestResponse<CustomerReceptionRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchCustomerReception", customerSvo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                customerRvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<CustomerReceptionRVO>() {});
                return customerRvo;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return customerRvo;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "나의 연락처 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    /**
     * E쿠폰현황 리스트 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getECouponStsList(com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListSVO)
     */
    @Override
    public List<ECouponStatusListRVO> getECouponStsList(ECouponStatusListSVO eCouponStatusListSVO) throws RestException {
        List<ECouponStatusListRVO> eCouponStatusListRVO = null;
        try {
            @SuppressWarnings("unchecked")
            RestResponse<List<ECouponStatusListRVO>> restResponse = ((ResponseEntity<RestResponse<List<ECouponStatusListRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getECouponStsList", eCouponStatusListSVO, ArrayList.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                eCouponStatusListRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<ECouponStatusListRVO>>(){});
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
        return eCouponStatusListRVO;
    }

    /**
     * E쿠폰 재전송
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#resendECoupon(com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponSVO)
     */
    @Override
    public ResendECouponRVO resendECoupon(ResendECouponSVO resendECouponSVO) throws RestException {
        ResendECouponRVO resendECouponRVO = null;
        try {
            @SuppressWarnings("unchecked")
            RestResponse<ResendECouponRVO> restResponse = ((ResponseEntity<RestResponse<ResendECouponRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/resendECoupon", resendECouponSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                resendECouponRVO = objectMapper.convertValue(restResponse.getData(), ResendECouponRVO.class);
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
        return resendECouponRVO;
    }

     /**
     * 찜한상품 전체 리스트
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#wishProductList(com.kth.nkshop.emtc.domain.cst.mypage.WishProductSVO)
     */
    @Override
    public PagingVO<WishProductRVO> wishProductList(WishProductSVO svo) throws RestException {
        PagingVO<WishProductRVO> pagingRvo = new PagingVO<WishProductRVO>();
        try {
            @SuppressWarnings("unchecked")
            RestResponse<PagingVO<WishProductRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<WishProductRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/searchWishProductList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if(HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                pagingRvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<WishProductRVO>>(){});
                ProductSummarySVO summarySvo = new ProductSummarySVO();
                summarySvo.setCstId(svo.getCstId());
                if(!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
                    summarySvo.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
                } else {
                    summarySvo.setExpoMmrClsfCd("001");
                }
                List<String> prdIds = pagingRvo.getList().stream()
                        .map(WishProductRVO::getPrdId)
                        .distinct()
                        .collect(Collectors.toList());
                summarySvo.setPrdIds(prdIds);
                RestResponse<List<ProductSummaryRVO>> productRvo = ((ResponseEntity<RestResponse<List<ProductSummaryRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/getProductSummaryInfoNew", summarySvo, RestResponse.class, restUtil.getHeader())).getBody();
                if(HttpStatus.OK.toString().equals(productRvo.getResultCode())) {
                    objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    List<ProductSummaryRVO> productSummaryList = objectMapper.convertValue(productRvo.getData(), new TypeReference<List<ProductSummaryRVO>>(){});
                    // id → summary 매핑
                    Map<String, ProductSummaryRVO> summaryMap = productSummaryList.stream()
                            .collect(Collectors.toMap(ProductSummaryRVO::getDpPrdId, Function.identity(), (a, b) -> a));

                    // WishProductRVO와 매칭
                    for (WishProductRVO ele : pagingRvo.getList()) {
                        ProductSummaryRVO summary = summaryMap.get(ele.getPrdId());
                        if (summary != null) {
                            ele.setProductSummary(summary);
                        }
                    }
                }
                return pagingRvo;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                pagingRvo.setList(null);
                pagingRvo.setTotalCnt(0);
                return pagingRvo;
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "찜한상품 조회가 실패하였습니다.");
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    
    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     */
    @Override
    public PagingVO<ProductSummaryRVO> getBestProductSummary(BestProductSVO productSvo) throws RestException {
        PagingVO<ProductSummaryRVO> productSummaryRVO = null;
        try {
            RestResponse<PagingVO<ProductSummaryRVO>> response = (RestResponse<PagingVO<ProductSummaryRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/bestProductSummaryList", productSvo, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                	productSummaryRVO = objectMapper.convertValue(response.getData(), new TypeReference<PagingVO<ProductSummaryRVO>>() {
                });
            }
        } catch (ResourceAccessException e) {
            LOG.error("getBestProductSummary ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("getBestProductSummary Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return productSummaryRVO;
    }
     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#wishList(com.kth.nkshop.emtc.domain.cst.mypage.WishProductSVO)
     */
    @Override
    public PagingVO<WishProductRVO> wishList(WishProductSVO svo) throws RestException {
        PagingVO<WishProductRVO> wishList = new PagingVO<WishProductRVO>();
        try {
            RestResponse<PagingVO<WishProductRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<WishProductRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/searchWishProductList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                wishList = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<WishProductRVO>>(){});
                for(WishProductRVO ele : wishList.getList()) {
                    ProductSummarySVO summarySvo = new ProductSummarySVO();
                    summarySvo.setCstId(svo.getCstId());
                    summarySvo.setPrdId(ele.getPrdId());
                    if(!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
                        summarySvo.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
                    } else {
                        summarySvo.setExpoMmrClsfCd("001");
                    }
                    RestResponse<ProductSummaryRVO> productRvo = ((ResponseEntity<RestResponse<ProductSummaryRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/getProductSummaryInfo", summarySvo, RestResponse.class, restUtil.getHeader())).getBody();
                    if(HttpStatus.OK.toString().equals(productRvo.getResultCode())) {
                        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                        ProductSummaryRVO productSummary = objectMapper.convertValue(productRvo.getData(), new TypeReference<ProductSummaryRVO>(){});
                        ele.setProductSummary(productSummary);
                    }
                }
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                wishList.setTotalCnt(0);
                wishList.setList(null);
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "찜한상품 조회가 실패하였습니다.");
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return wishList;
    }


    @Override
    public Integer searchWishProductCount(WishProductSVO svo) throws RestException {

        Integer restResp = 0;
        try {
            RestResponse<Integer> body = (RestResponse<Integer>) restUtil
                    .sendPOSTRestFul(ordApiUrl + "/mypage/searchWishProductCount", svo, RestResponse.class, restUtil.getHeader()).getBody();
            if(HttpStatus.OK.toString().equals(body.getResultCode())) {
                restResp = body.getData();
            }
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }


    /**
     * 찜한상품 삭제
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#delWishProduct(com.kth.nkshop.emtc.domain.cst.mypage.WishProductRemoveSVO)
     */
    @Override
    public RestResponse<?> delWishProduct(WishProductRemoveSVO wishProductRemoveSVO) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/removeWishProduct", wishProductRemoveSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if(restResponse.getResultCode().equals(HttpStatus.OK.toString())) {
				customerDataMgmt.delWishProduct(wishProductRemoveSVO);
			}
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    /*회원정보 수정*/
    @Override
    public Boolean updateCustInfo(@Valid CustomerInfoUpdateSVO customerInfoUpdateSVO) throws RestException {
        LOG.debug("MypageServiceImpl updateCustInfo customerInfoUpdateSVO : {}" , customerInfoUpdateSVO);

        boolean bResult     = false;


        if ("001".equals(customerInfoUpdateSVO.getInstMdaTpCd())) {
           CommonUtil.setEcSystemId(customerInfoUpdateSVO);
        } else {
           CommonUtil.setMcSystemId(customerInfoUpdateSVO);
        }
        
        // sms email 수신여부 담아놓기
        CustomerRVO cstInfo = customerService.searchCustomerByCstId(customerInfoUpdateSVO.getCstId());

        try {
            @SuppressWarnings("unchecked")
            RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/updateCustomerInfo", customerInfoUpdateSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                bResult     = true;

                if("1".equals(customerInfoUpdateSVO.getUpdateInfoType())) {
                    SessionUtil.setEmailRcvYn(customerInfoUpdateSVO.getEmailYn());
                    SessionUtil.setTelRcvYn(customerInfoUpdateSVO.getTelRcvYn());
                    SessionUtil.setNghtSmsRcvYn(customerInfoUpdateSVO.getNghtSmsRcvYn());
                }else if("2".equals(customerInfoUpdateSVO.getUpdateInfoType())) {
                    SessionUtil.setCngArTelno(customerInfoUpdateSVO.getCngArTelno());
                    SessionUtil.setCngTelofTelno(customerInfoUpdateSVO.getCngTelofTelno());
                    SessionUtil.setCngEchTelno(customerInfoUpdateSVO.getCngEchTelno());
                }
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
        
        // sms email 문자 발송
        String beforeSmsYn = cstInfo.getSmsReceiveYn();
        String afterSmsYn = customerInfoUpdateSVO.getSmsYn();
        
        if (StringUtils.isNotEmpty(beforeSmsYn) && StringUtils.isNotEmpty(afterSmsYn) && !beforeSmsYn.equals(afterSmsYn)) {
        	if ("Y".equals(afterSmsYn)) {
        	    SessionUtil.setSmsRcvYn("Y");
        	} else {
        	    SessionUtil.setSmsRcvYn("N");
        	}
        }

        return bResult;
    }

    /**
     * 쿠폰 리스트 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getECouponStsList(com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListSVO)
     */
    @Override
    public RestResponse<PagingVO<CouponListRVO>> getCouponList(CouponListSVO couponListSVO) throws RestException {
        PagingVO<CouponListRVO> listCouponListRVO = null;
        try {
            @SuppressWarnings("unchecked")
            RestResponse<PagingVO<CouponListRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<CouponListRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getCouponList", couponListSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                return restResponse;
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
        return new RestResponse<PagingVO<CouponListRVO>>();
    }


    /**
     * 쿠폰 리스트 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getECouponStsList(com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListSVO)
     */
    @Override
    public List<CouponListRVO> getDownloadCouponList(CouponDownListSVO svo) throws RestException {
        List<CouponListRVO> listCouponListRVO = null;
        try {
            @SuppressWarnings("unchecked")
            RestResponse<List<CouponListRVO>> restResponse = ((ResponseEntity<RestResponse<List<CouponListRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getDownloadCouponList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                listCouponListRVO = objectMapper.convertValue(restResponse.getData(), ArrayList.class);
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
        return listCouponListRVO;
    }

    /**
     * 쿠폰 리스트 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getECouponStsList(com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListSVO)
     */
    @Override
    public List<CouponApplyNmRVO> getCouponApplyName(CouponApplyNmSVO svo) throws RestException {
        List<CouponApplyNmRVO> listCouponApplyNmRVO = null;
        try {
            @SuppressWarnings("unchecked")
            RestResponse<List<CouponApplyNmRVO>> restResponse = ((ResponseEntity<RestResponse<List<CouponApplyNmRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getCouponApplyName", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                listCouponApplyNmRVO = objectMapper.convertValue(restResponse.getData(), ArrayList.class);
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
        return listCouponApplyNmRVO;
    }

    /**
     * 쿠폰 리스트 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getECouponStsList(com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListSVO)
     */
    @Override
    public RestResponse<PagingVO<CouponListRVO>> getHaveCouponList(CouponListSVO couponListSVO) throws RestException {

//        if ("vldClDt".equals(couponListSVO.getSortCol())) {
//            couponListSVO.setSortCol("instDt");
//        }

        couponListSVO.setCstId(SessionUtil.getCstId());
        couponListSVO.setTabDiv("100");


        return getCouponList(couponListSVO);
    }

    /**
     * 쿠폰 리스트 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getECouponStsList(com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListSVO)
     */
    @Override
    public RestResponse<PagingVO<CouponListRVO>> getExpireCouponList(CouponListSVO couponListSVO) throws RestException {

//        if ("vldClDt".equals(couponListSVO.getSortCol())) { // 소멸 예정 쿠폰도 tobe에서 정렬을 지원, 해당 조건식 삭제 svo의 sortCol 값으로 조회
//            couponListSVO.setSortCol("instDt");
//        }

        couponListSVO.setCstId(SessionUtil.getCstId());
        couponListSVO.setTabDiv("200");

        return getCouponList(couponListSVO);
    }

    @Override
	@SuppressWarnings("unchecked")
    public int getCouponCount(String tab) throws RestException {
        CouponListSVO couponListSVO     = new CouponListSVO();

        if(tab == null){
            tab = "100";
        }

        couponListSVO.setCstId(SessionUtil.getCstId());
        couponListSVO.setTabDiv(tab);
        
        String cpnCnt = "";
        try {
            RestResponse<String> restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getCouponListCnt", couponListSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	cpnCnt = objectMapper.convertValue(restResponse.getData(), new TypeReference<String>() {});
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
        
        if(StringUtils.isEmpty(cpnCnt)) {
            return 0;
        }
        
        return Integer.parseInt(cpnCnt);
    }
    
    /**
     * 적립금 합계 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getECouponStsList(com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListSVO)
     */
    @Override
    public SavePointSummaryRVO getSummarySavePoint(SavePointSummarySVO savePointSummarySVO) throws RestException {

        SavePointSummaryRVO     rvo     = new SavePointSummaryRVO();

        try {
            @SuppressWarnings("unchecked")
            RestResponse<SavePointSummaryRVO> restResponse = ((ResponseEntity<RestResponse<SavePointSummaryRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getSummarySavePoint", savePointSummarySVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), SavePointSummaryRVO.class);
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
        return rvo;
    }
    /**
     * 적립금 적립/사용/소멸예정 내역조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getECouponStsList(com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListSVO)
     */
    @Override
    public RestResponse<PagingVO<SavePointRVO>> getSavePointList(SavePointSVO savePointSVO) throws RestException {


        if (StringUtils.isEmpty(savePointSVO.getCustId())) {
            savePointSVO.setCustId(SessionUtil.getCstId());
        }

        try {
            @SuppressWarnings("unchecked")
            RestResponse<PagingVO<SavePointRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<SavePointRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getSavePointList", savePointSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                return restResponse;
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
        return new RestResponse<PagingVO<SavePointRVO>>();
    }

    /**
     * 적립금 적립/사용/소멸예정 내역조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @throws ViewException
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getECouponStsList(com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListSVO)
     */
    @Override
    public RestResponse<PagingVO<VoucherUseListRVO>> getVoucherUseList(VoucherUseListSVO voucherUseListSVO) throws RestException, ViewException {
        PagingVO<VoucherUseListRVO> listPassRVO = null;

        // 조회 시작 종료일이 없다면 기본 1달 값을 넣어준다.
        if (StringUtils.isEmpty(voucherUseListSVO.getSchSttDt()) || StringUtils.isEmpty(voucherUseListSVO.getSchEndDt())) {

            Date        now = new Date();
            Calendar    mon = Calendar.getInstance();

            mon.add(Calendar.MONTH , -1);

            voucherUseListSVO.setSchEndDt(DateUtil.getFormattedDate(now, "yyyyMMdd"));
            voucherUseListSVO.setSchSttDt(new java.text.SimpleDateFormat("yyyyMMdd").format(mon.getTime()));
        }

        try {
            @SuppressWarnings("unchecked")
            RestResponse<PagingVO<VoucherUseListRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<VoucherUseListRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getVoucherUseList", voucherUseListSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                return restResponse;
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return new RestResponse<PagingVO<VoucherUseListRVO>>();

    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @throws ViewException
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#useVoucher(com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseInfoSVO)
     */
    @Override
    public Boolean useVoucher(@Valid VoucherUseInfoSVO voucherUseInfoSVO) throws RestException{
        boolean status = false;

        CommonUtil.setSystemId(voucherUseInfoSVO);

        try {
            @SuppressWarnings("unchecked")
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/useVoucher", voucherUseInfoSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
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
        return status;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getNextBroadcastProduct(com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO)
     */
    @Override
    public TvshoppingScheduleWithProductRVO getNextBroadcastProduct(TvshoppingScheduleSVO svo) throws ViewException {
        TvshoppingScheduleWithProductRVO scheduleRvo = null;
        try {
            @SuppressWarnings("unchecked")
            RestResponse<TvshoppingScheduleWithProductRVO> restResponse = ((ResponseEntity<RestResponse<TvshoppingScheduleWithProductRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastSchedule/getCurrentTvShoppingSchedule", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                scheduleRvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<TvshoppingScheduleWithProductRVO>() {});
                return scheduleRvo;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return scheduleRvo;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "나의 방송알림 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.ProductService#getProductSummaryInfo(com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public ProductSummaryRVO getProductSummaryInfo(ProductSummarySVO productSvo) throws ViewException {
        ProductSummaryRVO productSummary = null;
        try {
            RestResponse<ProductSummaryRVO> restResponse = ((ResponseEntity<RestResponse<ProductSummaryRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/getProductSummaryInfo", productSvo, RestResponse.class, restUtil.getHeader())).getBody();
            if(HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                productSummary = objectMapper.convertValue(restResponse.getData(), new TypeReference<ProductSummaryRVO>() {});
                return productSummary;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return productSummary;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "상품 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#updateBroadcastNtfc(com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO)
     */
    @Override
    public RestResponse<?> addBroadcastNtfc(BroadcastNotificationSaveSVO saveSvo) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/addBroadcastNtfc", saveSvo, RestResponse.class, restUtil.getHeader())).getBody();
            
            if(restResponse.getResultCode().equals(HttpStatus.OK.toString())) {
            	saveSvo.setBrdNtfcCtlSeq(restResponse.getData().toString());
				customerDataMgmt.addBroadcastNtfc(saveSvo);
				SessionUtil.setSmsRcvYn("Y");

                if("Y".equals(saveSvo.getNghtSmsRcvYn())){
                    SessionUtil.setNghtSmsRcvYn(saveSvo.getNghtSmsRcvYn());
                }
			}
            
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

      /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#updateBroadcastForm(com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO)
     */
    @Override
    public RestResponse<BroadcastNotificationRVO> updateBroadcastForm(BroadcastNotificationDetailSVO detailSvo) throws ViewException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<BroadcastNotificationRVO> restResponse = ((ResponseEntity<RestResponse<BroadcastNotificationRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastNotification/searchBroadcastNtfcDetail", detailSvo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                return restResponse;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return restResponse;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "방송알림 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#updateBroadcastNtfc(com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO)
     */
    @Override
    public RestResponse<?> updateBroadcastNtfc(BroadcastNotificationSaveSVO saveSvo) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/modifyBroadcastNtfc", saveSvo, RestResponse.class, restUtil.getHeader())).getBody();
            if(restResponse.getResultCode().equals(HttpStatus.OK.toString())) {
            	SessionUtil.setSmsRcvYn("Y");

                if("Y".equals(saveSvo.getNghtSmsRcvYn())){
                    SessionUtil.setNghtSmsRcvYn(saveSvo.getNghtSmsRcvYn());
                }
            }
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#delBroadcastNtfc(com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRemoveSVO)
     */
    @Override
    public RestResponse<?> delBroadcastNtfc(BroadcastNotificationRemoveSVO svo) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastNotification/removeBroadcastNtfc", svo, RestResponse.class, restUtil.getHeader())).getBody();
            
            if(restResponse.getResultCode().equals(HttpStatus.OK.toString())) {
				customerDataMgmt.delBroadcastNtfc(svo);
			}
			
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    @Override
    public PagingVO<CustomerDeliveryAddressDetailRVO> deliveryAddresstList(CustomerDeliveryAddressSVO svo) throws RestException {
        PagingVO<CustomerDeliveryAddressDetailRVO> listResult = new PagingVO<CustomerDeliveryAddressDetailRVO>();

        if (svo.getCurrentPage() == 0) {
        	svo.setCurrentPage(1);
            svo.setRowsPerList(10);
            svo.setRowsPerPage(10);
        }

        try {
            RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/address/deliveryAddresstList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                listResult = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<CustomerDeliveryAddressDetailRVO>>(){});
            } else {
                listResult.setTotalCnt(0);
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
        return listResult;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#addPersonalInquiry(com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySaveSVO)
     */
    @Override
    public RestResponse<?> addPersonalInquiry(PersonalInquirySaveSVO svo) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(dspApiUrl + "/board/addPersonalInquiry", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getOrderProductList(com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryProductSVO)
     */
    @Override
    public PagingVO<PersonalInquiryProductRVO> getOrderProductList(PersonalInquiryProductSVO svo) throws ViewException {
        PagingVO<PersonalInquiryProductRVO> pagingVo = new PagingVO<PersonalInquiryProductRVO>();
        try {
            RestResponse<PagingVO<PersonalInquiryProductRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<PersonalInquiryProductRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/board/auth/orderProductList", svo, RestResponse.class, getOriginHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                pagingVo = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<PersonalInquiryProductRVO>>() {});
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                pagingVo.setTotalCnt(0);
                pagingVo.setList(null);
                return pagingVo;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "문의 연결 가능 상품 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return pagingVo;
    }

    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#searchCustomer(com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO)
     */
    @Override
    public CustomerRVO searchCustomer(CustomerFindCstIdSVO svo) throws ViewException {
        CustomerRVO customerRVO = null;

        try {
            RestResponse<CustomerRVO> restResponse = ((ResponseEntity<RestResponse<CustomerRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchCustomerByCstId", svo, RestResponse.class, restUtil.getHeader())).getBody(); 
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                customerRVO = objectMapper.convertValue(restResponse.getData(), CustomerRVO.class);
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "회원정보 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return customerRVO;
    }
    
    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getPersonalInquiryList(com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySVO)
     */
    @Override
    public PersonalInquiryRVO getInquiryCount(PersonalInquirySVO svo) throws ViewException {
        PersonalInquiryRVO inquiryCnt = null;
        try {
            @SuppressWarnings("unchecked")
            RestResponse<PersonalInquiryRVO> restResponse = ((ResponseEntity<RestResponse<PersonalInquiryRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/board/getInquiryCount", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                inquiryCnt = objectMapper.convertValue(restResponse.getData(), new TypeReference<PersonalInquiryRVO>() {});
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return inquiryCnt;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "문의목록 카운트 조회가 실패하였습니다. ");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return inquiryCnt;
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getPersonalInquiryList(com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySVO)
     */
    @Override
    public PagingVO<PersonalInquiryRVO> getPersonalInquiryList(PersonalInquirySVO svo) throws ViewException {
        MypageOrderDetailSVO orderSvo= new MypageOrderDetailSVO();
        PagingVO<PersonalInquiryRVO> inquiryList = null;
        try {
            @SuppressWarnings("unchecked")
            RestResponse<PagingVO<PersonalInquiryRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<PersonalInquiryRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/board/auth/getPersonalInquiryList", svo, RestResponse.class, getOriginHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                inquiryList = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<PersonalInquiryRVO>>() {});
                for(int i=0; i<inquiryList.getList().size(); i++) {
                    if(inquiryList.getList().get(i).getOrdId() != null&&inquiryList.getList().get(i).getOrdId() != "") {
                        orderSvo.setCstId(svo.getCstId());
                        orderSvo.setOrdId(inquiryList.getList().get(i).getOrdId());
                        orderSvo.setOrdSeq(inquiryList.getList().get(i).getOrdSeq());
                        RestResponse<MypageOrderRVO> orderRvo = ((ResponseEntity<RestResponse<MypageOrderRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/order/getOrderDetail", orderSvo, RestResponse.class, restUtil.getHeader())).getBody();
                        if (HttpStatus.OK.toString().equals(orderRvo.getResultCode())) {
                            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                            MypageOrderRVO rvo = objectMapper.convertValue(orderRvo.getData(), new TypeReference<MypageOrderRVO>() {});
                            inquiryList.getList().get(i).setOrdList(rvo);
                        }
                    }
                }
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return inquiryList;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "1:1 문의내역 조회가 실패하였습니다. ");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        for (PersonalInquiryRVO item : inquiryList.getList()) {
            item.setSrHngSttCnn(htmlToString(item.getSrHngSttCnn())); // 수정된 값 세팅
        }
        return inquiryList;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getProductInquiryList(com.kth.nkshop.emtc.domain.dsp.product.ProductInquirySVO)
     */
    @Override
    public PagingVO<ProductInquiryRVO> getProductInquiryList(ProductInquirySVO svo) throws ViewException {
        PagingVO<ProductInquiryRVO> inquiryList = null;
        try {
            @SuppressWarnings("unchecked")
            RestResponse<PagingVO<ProductInquiryRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<ProductInquiryRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/getPrdInqy", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                inquiryList = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<ProductInquiryRVO>>() {});
                for(ProductInquiryRVO ele : inquiryList.getList()) {
                    ProductSummarySVO summarySvo = new ProductSummarySVO();
                    summarySvo.setCstId(svo.getCstId());
                    summarySvo.setPrdId(ele.getPrdId());
                    if(!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
                        summarySvo.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
                    } else {
                        summarySvo.setExpoMmrClsfCd("001");
                    }
                    RestResponse<ProductSummaryRVO> productRvo = ((ResponseEntity<RestResponse<ProductSummaryRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/getProductSummaryInfo", summarySvo, RestResponse.class, restUtil.getHeader())).getBody();
                    if(HttpStatus.OK.toString().equals(productRvo.getResultCode())) {
                        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                        ProductSummaryRVO productSummary = objectMapper.convertValue(productRvo.getData(), new TypeReference<ProductSummaryRVO>(){});
                        ele.setProductSummary(productSummary);
                    }
                }
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return inquiryList;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "상품 문의내역 조회가 실패하였습니다. ");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        for (ProductInquiryRVO item : inquiryList.getList()) {
            item.setSrHngSttCnn(htmlToString(item.getSrHngSttCnn())); // 수정된 값 세팅
        }


        return inquiryList;
}

    private static String htmlToString(String param) {
        if (StringUtils.isEmpty(param)) {
            return param;
        }
        return param.replaceAll("&", "&amp;")
                .replaceAll("<", "&lt;")
                .replaceAll(">", "&gt;")
                .replaceAll("\"", "&quot;")
                .replaceAll("'", "&#39;");

    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#delInquiry(com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryDeleteSVO)
     */
    @Override
    public RestResponse<?> delInquiry(PersonalInquiryDeleteSVO svo) throws ViewException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(dspApiUrl + "/board/removePersonalInquiry", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getOrderDetailSvo(com.kth.nkshop.emtc.domain.cst.mypage.MypageOrderDetailSVO)
     */
    @Override
    public MypageOrderRVO getOrderDetailSvo(MypageOrderDetailSVO svo) throws ViewException {
        MypageOrderRVO rvo = null;
        try {
            RestResponse<MypageOrderRVO> restResponse = ((ResponseEntity<RestResponse<MypageOrderRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/order/getOrderDetail", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<MypageOrderRVO>() {});
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return rvo;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "주문 상품 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return rvo;
    }

    /**
     * 안심택배함 팝업 시/도 목록 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getSafePostCityList()
     */
    @Override
    public List<SafePostCityListRVO> getSafePostCityList() throws RestException {
        List<SafePostCityListRVO> safePostCityListRVO = null;
        try {
            RestResponse<List<SafePostCityListRVO>> restResponse = ((ResponseEntity<RestResponse<List<SafePostCityListRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getSafePostCityList", null, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                safePostCityListRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<SafePostCityListRVO>>(){});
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
        return safePostCityListRVO;
    }

    /**
     * 안심택배함 팝업 시/군/구 목록 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getSafePostSiGuGunList(com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostSiGuGunListSVO)
     */
    @Override
    public List<SafePostSiGuGunListRVO> getSafePostSiGuGunList(SafePostSiGuGunListSVO safePostSiGuGunListSVO) throws RestException {
        List<SafePostSiGuGunListRVO> safePostSiGuGunListRVO = null;
        try {
            RestResponse<List<SafePostSiGuGunListRVO>> restResponse = ((ResponseEntity<RestResponse<List<SafePostSiGuGunListRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getSafePostSiGuGunList", safePostSiGuGunListSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                safePostSiGuGunListRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<SafePostSiGuGunListRVO>>(){});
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
        return safePostSiGuGunListRVO;
    }

    /**
     * 안심택배함 팝업 목록 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getSafePostSiGuGunList(com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostSiGuGunListSVO)
     */
    @Override
    public PagingVO<SafePostListRVO> getSafePostList(SafePostListSVO safePostListSVO) throws RestException {
        PagingVO<SafePostListRVO> safePostListRVO = null;
        try {
            RestResponse<PagingVO<SafePostListRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<SafePostListRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getSafePostList", safePostListSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                safePostListRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<SafePostListRVO>>(){});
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
        return safePostListRVO;
    }

    /**
     * 주문배송정보 변경
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#changeOrderDeliveryInfo(com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliverySVO)
     */
    @Override
    public Map<String, Object> changeOrderDeliveryInfo(ChangeDeliverySVO changeDeliverySVO) throws RestException {
        Map<String, Object> resultMap = new HashMap<>();
        try {
            RestResponse<Map<String, Object>> restResponse = ((ResponseEntity<RestResponse<Map<String, Object>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/changeOrderDeliveryInfo", changeDeliverySVO, RestResponse.class, restUtil.getHeader())).getBody();
//            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
//                resultMap.put("resultCode", restResponse.getResultCode());
//                resultMap.put("resultMessage", restResponse.getResultMessage());
//            }
            resultMap.put("resultCode", restResponse.getResultCode());
            resultMap.put("resultMessage", restResponse.getResultMessage());
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return resultMap;
    }


    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getGoodsAssessmentList(com.kth.nkshop.emtc.domain.cst.mypage.AssessmentProductSVO)
     */
    @Override
    public PagingVO<AssessmentProductRVO> getGoodsAssessmentList(AssessmentProductSVO svo) throws RestException {
        PagingVO<AssessmentProductRVO> pageRvo = null;
        try {
            @SuppressWarnings("unchecked")
            RestResponse<PagingVO<AssessmentProductRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<AssessmentProductRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/productToAssessmentList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                pageRvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<AssessmentProductRVO>>() {});
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return pageRvo;
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "작성 가능한 상품평 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return pageRvo;
    }
    
    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getProductEvaluationItemList(com.kth.nkshop.emtc.domain.cst.mypage.ProductEvaluationItemMasterRVO)
     */
    @Override
    public List<ProductEvaluationItemMasterRVO> getProductEvaluationItemList(ProductEvaluationItemSVO svo) throws RestException {
      List<ProductEvaluationItemMasterRVO> prdEvalItemList = null;
        try {
            RestResponse<List<ProductEvaluationItemMasterRVO>> restResponse = ((ResponseEntity<RestResponse<List<ProductEvaluationItemMasterRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getProductEvaluationItemList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                prdEvalItemList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<ProductEvaluationItemMasterRVO>>(){});
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return prdEvalItemList;
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "상품평 평가항목 목록 조회가 실패하였습니다.");
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return prdEvalItemList;
    }

      /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getCompleteGoodsAssessmentList(com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentListSVO)
     */
    @Override
    public PagingVO<GoodsAssessmentRVO> getCompleteGoodsAssessmentList(GoodsAssessmentListSVO assessmentSvo) throws RestException {
        PagingVO<GoodsAssessmentRVO> pageRvo = new PagingVO<GoodsAssessmentRVO>();
        try {
            @SuppressWarnings("unchecked")
            RestResponse<PagingVO<GoodsAssessmentRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<GoodsAssessmentRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/getGdasList", assessmentSvo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                pageRvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<GoodsAssessmentRVO>>() {});
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                pageRvo.setList(null);
                pageRvo.setTotalCnt(0);
                return pageRvo;
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "작성한 상품평 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return pageRvo;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#delGoodsAssessment(com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRemoveSVO)
     */
    @Override
    public RestResponse<?> delGoodsAssessment(GoodsAssessmentRemoveSVO svo) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/removeGdas", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#updateGoodsAssessment(com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentModifySVO)
     */
    @Override
    public RestResponse<?> updateGoodsAssessment(GoodsAssessmentModifySVO svo) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/modifyGdas", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#updateGoodsAssessmentForm(com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSVO)
     */
    @Override
    public GoodsAssessmentRVO updateGoodsAssessmentForm(GoodsAssessmentSVO svo) throws RestException{
        try {
            GoodsAssessmentRVO gdasDetail = new GoodsAssessmentRVO();
            @SuppressWarnings("unchecked")
            RestResponse<GoodsAssessmentRVO> restResponse = ((ResponseEntity<RestResponse<GoodsAssessmentRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/getGdas", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                gdasDetail = objectMapper.convertValue(restResponse.getData(), new TypeReference<GoodsAssessmentRVO>() {});
                gdasDetail.setWebMmrId(StringUtil.getMarkingToPartofId(gdasDetail.getWebMmrId()));
                return gdasDetail;
            }else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "상품평 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#addGoodsAssessment(com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSaveSVO)
     */
    @Override
    public RestResponse<?> addGoodsAssessment(GoodsAssessmentSaveSVO svo) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/saveGdas", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getRefundAccountList(com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSVO)
     */
    @Override
    public PagingVO<RefundAccountRVO> getRefundAccountList(RefundAccountSVO svo) throws ViewException {
        PagingVO<RefundAccountRVO> refundRvo = new PagingVO<RefundAccountRVO>();
        try {
            RestResponse<PagingVO<RefundAccountRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<RefundAccountRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/searchRefundAccountList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                return refundRvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<RefundAccountRVO>>(){});
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                refundRvo.setList(null);
                return refundRvo;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "환불계좌 조회가 실패하였습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getBankList()
     */
    @Override
    public List<PgBankCodeVO> getBankList() throws ViewException {
    	List<PgBankCodeVO> bankList = null;
        PgBankCodeVO svo = new PgBankCodeVO();
        try {
            RestResponse<List<PgBankCodeVO>> restResponse = ((ResponseEntity<RestResponse<List<PgBankCodeVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getBankList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                bankList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<PgBankCodeVO>>(){});
                
                // 신한은행(026)은 미노출 처리 
                List<PgBankCodeVO> list = Optional.ofNullable(bankList).orElseGet(Collections::emptyList).stream().filter(p->!p.getBnId().equals("026")).collect(Collectors.toList());
                
                return list;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
            	return bankList;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "은행코드 조회가 실패하였습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#addRefundAccount(com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSaveSVO)
     */
    @Override
    public RestResponse<?> addRefundAccount(RefundAccountSaveSVO svo) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/addRefundAccount", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#delRefundAccount(com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRemoveSVO)
     */
    @Override
    public RestResponse<?> delRefundAccount(RefundAccountRemoveSVO svo) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/removeRefundAccount", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#updateRefundAccount(com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSaveSVO)
     */
    @Override
    public RestResponse<?> updateRefundAccount(RefundAccountSaveSVO svo) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/modifyRefundAccount", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#provideCouponList(java.util.List)
     */
    @Override
    public Boolean provideCouponList(@Valid List<ProvideCouponSVO> svo) throws RestException {
        boolean status = false;

        CommonUtil.setSystemId(svo);

         if (!svo.isEmpty() && svo.size() > 0){
              for (ProvideCouponSVO pcSVO : svo){
                CommonUtil.setSystemId(pcSVO);
              }
         }
        
        try {
            @SuppressWarnings("unchecked")
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/promotion/provideCouponList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return status;
    }

	@Override
	public ChangeDeliveryInfoRVO getChangeDeliveryInfo() throws RestException {
		ChangeDeliveryInfoRVO rvo = null;
		try {
			RestResponse<ChangeDeliveryInfoRVO> restResponse = ((ResponseEntity<RestResponse<ChangeDeliveryInfoRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getChangeDeliveryInfo", null, RestResponse.class, restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<ChangeDeliveryInfoRVO>() {
				});
			}
		} catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

		return rvo;
	}
	
	/**
	 * 참여한 이벤트
	 * @author soom1021
	 * @since 2019. 8. 6.
	 * @param svo
	 * @return
	 * @throws ViewException
	 */
    @Override
    public PagingVO<EntryEventRVO> getEntryEventList(EntryEventSVO svo) throws ViewException {
        PagingVO<EntryEventRVO> eventList = null;
        try {
            @SuppressWarnings("unchecked")
            RestResponse<PagingVO<EntryEventRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<EntryEventRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/board/auth/getEntryEventList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                eventList = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<EntryEventRVO>>() {});
                return eventList;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return eventList;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "참여한 이벤트 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#refundAccountMasking(java.util.List)
     */
    @Override
    public List<RefundAccountRVO> refundAccountMasking(List<RefundAccountRVO> listRvo) {
        List<RefundAccountRVO> rvos = new ArrayList<>();
        String          strAcnNo   = "";
        StringBuffer    sb      = new StringBuffer();
        int strLength = 0;

        for (RefundAccountRVO rvo : listRvo) {
        	strAcnNo   = rvo.getAcnNo();
        	strLength = strAcnNo.length();

            sb.append(strAcnNo.substring(0, (strLength - 8))).append("****");
            sb.append(strAcnNo.substring((strLength - 4)));

            rvo.setAcnNo(sb.toString());
            rvos.add(rvo);

            strAcnNo       = "";
            sb.setLength(0);
        }

        return rvos;
    }
    
    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#phoneNoMasking(java.lang.String)
     */
    @Override
    public String phoneNoMasking(String phoneNo) {
        StringBuffer    sb      = new StringBuffer();
        
        int phoneLength = phoneNo.length();

        sb.append(phoneNo.substring(0, (phoneLength - 6))).append("***");
        sb.append(phoneNo.substring((phoneLength - 3)));
        
        return sb.toString();
    }
    
    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#emailMasking(java.lang.String)
     */
    @Override
    public String emailMasking(String pEmail) {
        StringBuffer    sb      = new StringBuffer();
        
        String emailDomain = pEmail.substring(pEmail.lastIndexOf("@"));
        pEmail = pEmail.substring(0, pEmail.lastIndexOf("@"));
        int emailLength = pEmail.length();
        
        if (emailLength < 4) {
        	for (int i=0 ; i<emailLength ; i++) {
        		sb.append("*");
        	}
        } else {
            sb.append(pEmail.substring(0, (emailLength - 3))).append("***");
        }
        
        sb.append(emailDomain);
        
        return sb.toString();
    }
    
	@SuppressWarnings("unchecked")
    public Boolean sendSms(String phoneNo, String sendText) throws RestException {
        boolean                         status      = false;
        Map<String, Object>             resultMap   = new HashMap<>();
        HttpServletRequest 				request 	 = CommonUtil.getHttpServletRequest();
        String							strInstId	 = ("EC".equals(DeviceUtil.getDevice(request))) ? "EC" : "MC";
    	
        if (StringUtils.isEmpty(phoneNo) || StringUtils.isEmpty(sendText)) {
            return false;
        }
        
        try {
            MultiValueMap<String, Object> mvMap = new LinkedMultiValueMap<String, Object>();
            
            Calendar cal = Calendar.getInstance();
            StringBuilder todayText = new StringBuilder("");
            todayText.append(Integer.toString(cal.get(Calendar.YEAR)));
            todayText.append("년 ");
            todayText.append(Integer.toString(cal.get(Calendar.MONTH)+1));
            todayText.append("월 ");
            todayText.append(Integer.toString(cal.get(Calendar.DAY_OF_MONTH)));
            todayText.append("일");

            mvMap.add("MSG_TMPL_SEQ",    CUSTOMER_SMS_TEMPLATE_NO);	// 인증 문자 메시지 템플릿
            mvMap.add("MSG_TMPL_NM",     CUSTOMER_SMS_TEMPLATE_NAME);
            mvMap.add("CALLBACK",        CUSTOMER_SMS_SENDER);
            mvMap.add("PHONE",           phoneNo);
            mvMap.add("MSG",             "[KT알파 쇼핑]" + todayText.toString() + " 요청하신 " + sendText + "가 정상적으로 처리되었습니다.");
            mvMap.add("INSTPR_ID",       strInstId);
            mvMap.add("MDFPR_ID",        strInstId);

            resultMap = restTemplate.postForObject(boApiUrl + "/message/workMsgSend", mvMap, Map.class);
			if (resultMap != null) {
				LOG.info("resultMap.get(success) : " + resultMap.get("success"));
				LOG.info("resultMap.get(errMessage) : " + resultMap.get("errMessage"));
			}
			
			LOG.info("-------------문자보내기 끝남!!--------------");

            if (resultMap != null && resultMap.get("success") != null && "true".equals(resultMap.get("success").toString())) {
                status = true;
            } 
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return status;
    }
	
	public CustomerNickNameRVO getCustomerNickName(CustomerNickNameSVO svo) throws RestException {
		CustomerNickNameRVO rvo = new CustomerNickNameRVO();
	    
	    try {
	        @SuppressWarnings("unchecked")
	        RestResponse<CustomerNickNameRVO> restResponse = ((ResponseEntity<RestResponse<CustomerNickNameRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getCustomerNickName", svo, RestResponse.class, restUtil.getHeader())).getBody();
	        if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
	            rvo = objectMapper.convertValue(restResponse.getData(), CustomerNickNameRVO.class);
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
	    return rvo;
	}
	
	/*회원정보 휴대폰번호 수정*/
    @Override
    public RestResponse<?> updateCustMblTelno(@Valid CustomerInfoUpdateSVO customerInfoUpdateSVO, CustomerRVO custRVO) throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();

        if ("001".equals(customerInfoUpdateSVO.getInstMdaTpCd())) {
           CommonUtil.setEcSystemId(customerInfoUpdateSVO);
        } else {
           CommonUtil.setMcSystemId(customerInfoUpdateSVO);
        }
     
        try {
            restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/updateCustomerMblTelno", customerInfoUpdateSVO, RestResponse.class, getOriginHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {

//                SessionUtil.setCstPhone(customerInfoUpdateSVO.getCngMblTelno());
                SessionUtil.setCrtftelno(customerInfoUpdateSVO.getCngMblTelno());

                String          cstNm        = (StringUtils.isEmpty(customerInfoUpdateSVO.getCstEngName())) ? customerInfoUpdateSVO.getCstName() : customerInfoUpdateSVO.getCstEngName();
                SessionUtil.setCstNm(cstNm);

                SessionUtil.setBirthdate(customerInfoUpdateSVO.getBirthDay());
            }else{
                SessionUtil.setCstNm(custRVO.getCustNm());

                SessionUtil.setCrtftelno(custRVO.getCrtfTelNo());
                SessionUtil.setCstPhone(custRVO.getPhoneNo());
                SessionUtil.setBirthdate(custRVO.getBirDate());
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

        return restResponse;
    }

	@Override
	public Boolean updateSmsReceive(@Valid CustomerInfoUpdateSVO customerInfoUpdateSVO) throws RestException {
		boolean bResult     = false;
		CustomerSnsLinkRVO customerSnsLinkRVO = new CustomerSnsLinkRVO();

        if ("001".equals(customerInfoUpdateSVO.getInstMdaTpCd())) {
           CommonUtil.setEcSystemId(customerInfoUpdateSVO);
        } else {
           CommonUtil.setMcSystemId(customerInfoUpdateSVO);
        }
        
        customerSnsLinkRVO.setCstId(customerInfoUpdateSVO.getCstId());
        customerSnsLinkRVO.setLoginNoYn(SessionUtil.getLoginNoYn());
        
        // sms 수신여부 담아놓기
        CustomerRVO cstInfo = customerService.searchCustomerByCstId(customerSnsLinkRVO);
        
        try {
            @SuppressWarnings("unchecked")
            RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/updateSmsReceive", customerInfoUpdateSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                bResult     = true;

                if("Y".equals(customerInfoUpdateSVO.getNghtSmsRcvYn())){
                    SessionUtil.setNghtSmsRcvYn(customerInfoUpdateSVO.getNghtSmsRcvYn());
                }

                if("Y".equals(customerInfoUpdateSVO.getEmailYn())){
                    SessionUtil.setEmailRcvYn(customerInfoUpdateSVO.getEmailYn());
                }

                if("Y".equals(customerInfoUpdateSVO.getTelRcvYn())){
                    SessionUtil.setTelRcvYn(customerInfoUpdateSVO.getTelRcvYn());
                }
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
        
        // sms 문자 발송
        String beforeSmsYn = cstInfo.getSmsReceiveYn();
        String afterSmsYn = customerInfoUpdateSVO.getSmsYn();
        
        if (StringUtils.isNotEmpty(beforeSmsYn) && StringUtils.isNotEmpty(afterSmsYn) && !beforeSmsYn.equals(afterSmsYn)) {
        	if ("Y".equals(afterSmsYn)) {
        	    SessionUtil.setSmsRcvYn("Y");
        	} else {
        	    SessionUtil.setSmsRcvYn("N");
        	}
        }

        return bResult;
	}

    /**
     * 고객 결제 건수 조회
     * @author Andrew Kim
     * @since 2021. 06. 15
     * @param orderCountSVO
     * @return
     * @throws RestException
     */
	@Override
    public OrderCountRVO getOrderCount(OrderCountSVO orderCountSVO) throws RestException {
        OrderCountRVO orderCountRVO = new OrderCountRVO();

        try {

            String nkat = "";
            String nkrt = "";
            String cstId = "";
            String message = "";

            if(null != orderCountSVO) {

                if(com.kth.nkshop.emc.common.alliance.util.StringUtil.isNotEmpty(orderCountSVO.getNkat())) { nkat = String.valueOf(orderCountSVO.getNkat()); }
                if(com.kth.nkshop.emc.common.alliance.util.StringUtil.isNotEmpty(orderCountSVO.getNkrt())) { nkrt = String.valueOf(orderCountSVO.getNkrt()); }

                if(StringUtil.isNotEmpty(nkat) && StringUtil.isNotEmpty(nkrt)) {
                    cstId = jwtUtil.getUserId(nkat);

                    if(StringUtil.isNotEmpty(String.valueOf(orderCountSVO.getCheckDate()))) {
                        if (StringUtil.isNotEmpty(cstId)) {
                            orderCountSVO.setCstId(cstId);

                            @SuppressWarnings("unchecked")
                            RestResponse<OrderCountRVO> restResponse = ((ResponseEntity<RestResponse<OrderCountRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getOrderCount", orderCountSVO, RestResponse.class, restUtil.getHeader())).getBody();
                            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                                orderCountRVO = objectMapper.convertValue(restResponse.getData(), OrderCountRVO.class);
                            }

                        } else {
                            // 고객 아이디가 없을 경우 에러
                            orderCountRVO.setResultCode("400");
                            message = "고객 아이디가 없습니다.";
                            orderCountRVO.setResultMessage("Bad Request web - " + message);
                            orderCountRVO.setOrderCnt(0);
                        }
                    } else {
                        // 조회 일자가 없을 경우 에러
                        orderCountRVO.setResultCode("400");
                        message = "조회 일자가 없습니다.";
                        orderCountRVO.setResultMessage("Bad Request web - " + message);
                        orderCountRVO.setOrderCnt(0);
                    }
                } else {
                    orderCountRVO.setResultCode("400");

                    if(com.kth.nkshop.emc.common.alliance.util.StringUtil.isEmpty(nkat)) {
                        message = "nkat 값이 없습니다.";
                        LOG.error("===== nkat 값이 없습니다.");
                    } else if(com.kth.nkshop.emc.common.alliance.util.StringUtil.isEmpty(nkrt)) {
                        message = "nkrt 값이 없습니다.";
                        LOG.error("===== nkrt 값이 없습니다.");
                    }
                    orderCountRVO.setResultMessage("Bad Request web - " + message);
                    orderCountRVO.setOrderCnt(0);
                }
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

        return orderCountRVO;
    }

	@Override
	public Boolean getGdasPointInfo(SavePointInfoSVO savePointInfoSVO) throws RestException {
		RestResponse<List<SavePointRVO>> restResp = null;
		boolean isEmpty = false;
	    try {
	        restResp = (RestResponse<List<SavePointRVO>>) restUtil
	                .sendPOSTRestFul(ordApiUrl + "/mypage/getGdasPointInfo", savePointInfoSVO, RestResponse.class, restUtil.getHeader()).getBody();
	                
	        if(restResp.getResultCode().equals(HttpStatus.OK.toString())) {
	        	if(restResp != null && restResp.getData().size() == 0) {
	        		isEmpty = true;
	        	}
	        }
	    } catch (Exception e) {
	        throw new RestException(e.getMessage());
	    }
	    return isEmpty;
	}

	@Override
	public RestResponse<?> getGdasOngoingPromotionList(EventValidationSVO svo) throws RestException {
		RestResponse<?> restResp = null;
	    LOG.info("getGdasOngoingPromotionList svo : {}" + svo);
		try {
			restResp = (RestResponse<?>) restUtil.sendPOSTRestFul(ordApiUrl + "/promotion/getGdasOngoingPromotionList", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	    return restResp;
	}

	@Override
	public RestResponse<?> getGdasPromotionPntList(EventValidationSVO svo) throws RestException {
		RestResponse<?> restResp = null;
	    LOG.info("getGdasOngoingPromotionList svo : {}" + svo);
		try {
			restResp = (RestResponse<?>) restUtil.sendPOSTRestFul(ordApiUrl + "/promotion/getGdasPromotionPntList", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	    return restResp;
	}
	
	@Override
	public RestResponse<?> provideReward(EventValidationSVO svo) throws RestException {
		RestResponse<?> restResp = null;
	    CustomerFindCstIdSVO customerFindCstIdSVO = new CustomerFindCstIdSVO();
	    customerFindCstIdSVO.setCstId(svo.getCstId());
	    customerFindCstIdSVO.setLoginNoYn(SessionUtil.getLoginNoYn());

	    CustomerRVO cstInfo = objectMapper.convertValue(customerService.getCustomer(customerFindCstIdSVO).getData(), CustomerRVO.class);
	    
	    CommonUtil.setSystemId(svo);

	    svo.setCstGdTpCd(cstInfo.getCustLevelTpCd());
	    svo.setCstPstnClsCd(cstInfo.getCustPositionClsCd());
	    LOG.info("provideReward ordWeb : {}" + svo);
		try {
			restResp = (RestResponse<?>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/promotion/provideReward", svo, RestResponse.class, restUtil.getHeader())
					.getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	    
	    return restResp;
	}

	@Override
	public Boolean chkGdasCnn(GoodsAssessmentSaveSVO svo) throws RestException {
		boolean isBadSentence = false;
		String gdasCnn = svo.getGdasCnn().toLowerCase();
		String swearWord = "개새끼|개쌔끼|개때끼|개세끼|개색끼|개색히|개쉑히|개쉐리|개쉐이|개쉑|개새꺄|개쌔꺄|개때꺄|개색꺄|개새|개쉐|십새끼|십쌔끼|십때끼|십세끼|십색끼|십색히|십쉑히|십쉐리|십쉐이|십쉑|십새꺄|십쌔꺄|십때꺄|십색꺄|십새|십쉐|씹새끼|씹쌔끼|씹때끼|씹세끼|씹색끼|씹색히|씹쉑히|씹쉐리|씹쉐이|씹쉑|씹새꺄|씹쌔꺄|씹때꺄|씹색꺄|씹새|씹쉐|바보새끼|병신새끼|쌔끼|때끼|세끼|색끼|색히|쉑히|쉐리|새꺄|쌔꺄|때꺄|색꺄|좆나게|좃나게|존나게|젖나게|젓나게|전나게|졸라게|절라게|좆나|좃나|존나|젖나|젓나|전나|졸라|절라|좆만한|좃만한|존만한|젖만한|젓만한|좆마난|좃마난|존마난|젖마난|젓마난|좆같은|좃같은|젖같은|젓같은|좆가튼|좃가튼|젖가튼|젓가튼|조까튼|저까튼|좆빠지게|좃빠지게|젖빠지게|젓빠지게|조빠지게|저빠지게|좆밥|좃밥|좁밥|젖밥|젓밥|접밥|조빱|저빱|좆까|좃까|젖까|젓까|조까|저까|좆도|좃도|젖도|조또|씨댕|씨뎅|시댕|시뎅|씨방새|씨방쉐|씨방세|시방새|시방쉐|시방세|씹탱|씹창|씨발|씨벌|씨불|씨방|씨바|씨붕|씨부|씨밸|씨팔|씨펄|씨풀|씨빡|씨이발|씨이벌|씨이불|씨이방|씨이바|씨이붕|씨이부|씨이밸|씨이팔|씨이펄|씨이풀|씨이빡|씹할|씹팔|씹펄|씹풀|씹빡|띠발|띠벌|띠불|띠방|띠바|띠붕|띠밸|띠팔|띠펄|띠풀|띠이발|띠이벌|띠이불|띠이방|띠이바|띠이붕|띠이밸|띠이팔|띠이펄|띠이풀|시벌|시팔|시이발|시이벌|시이불|시이방|시이바|시이붕|시이부|시이밸|시이팔|시이펄"
				+ "|시이풀|시이빡|쒸발|쒸벌|쒸불|쒸방|쒸바|쒸붕|쒸부|쒸밸|쒸팔|쒸펄|쒸풀|쒸빡|쒸이발|쒸이벌|쒸이불|쒸이방|쒸이바|쒸이붕|쒸이부|쒸이밸|쒸이팔|쒸이펄|쒸이풀|쒸이빡|쉬발|쉬벌|쉬불|쉬방|쉬바|쉬붕|쉬부|쉬밸|쉬팔|쉬펄|쉬풀|쉬빡|쉬이발|쉬이벌|쉬이불|쉬이방|쉬이바|쉬이붕|쉬이부|쉬이밸|쉬이팔|쉬이펄|쉬이풀|쉬이빡|쓰발|쓰벌|쓰불|쓰방|쓰바|쓰붕|쓰부|쓰밸|쓰팔|쓰펄|쓰풀|쓰빡|쓰이발|쓰이벌|쓰이불|쓰이방|쓰이바|쓰이붕|쓰이부|쓰이밸|쓰이팔|쓰이펄|쓰이풀|쓰이빡|까대|까댄|니미럴|니미랄|니미롤|니미룰|니미를|제기럴|제기랄|제기롤|제기룰|니기미|닝기미|니주가리|니미|쌍년|썅년|쌍넌|썅넌|쌍뇬|썅뇬|개년|개넌|개뇬|쌍놈|썅놈|쌍넘|썅넘|개놈|개넘|썅|지랄|지럴|지롤|쥐랄|쥐럴|쥐롤|병신|븅신|빙신|등신|벼엉신|뷰웅신|비잉신|드응신|빙시|미친놈|미친넘|미췬놈|미췬넘|미친년|미친뇬|미친넌|미췬년|미췬뇬|미췬넌|개자식|싸가지|싹아지|염병|옘병|니애미|니에미|c팔|개같은년|c8|개같은놈|씝할|새끠|세끠|쉐끼|새뤼|쇄끼|쇅끼|씨키|세키|ㅅㅐ끼|ㅅㅐㄲㅣ|ㅅㅐㄱㄱㅣ|새ㄱㄱㅣ|새ㄲㅣ|싀발|스발|스벌|쓰으방|쉬빨|쉬팍|ㅅㅅㅣ팔|ㅆㅣ팔|씁알|씝알|씹알|씝탱|뵹신|붕신|븅싄|뵹싄|병싄|존니|죶나|죨라|죶니|죤니|죤나|죶마난|죶같은|죶가튼|죶빠지게|즤랄|질알|미친|ㅇㅐ자|ㅇㅐㅈㅏ|니엠|엠창|믜친|뮈친|ㅁl친|섹히|색기|병쉰|뱅신|뱅싄|뱅쉰|븽신|애쟈|또라이|떠라이|ㅆl팔|ㅆl발|ㄴㅣㅁㅣ|ㄴlㅁl|늬미|니믜|쓰팍"
				+ "|씌팔|씌발|싀팔|ㅆ1팔|ㅆ1발|씹8|샹년|상년|씹년|씹뇬|챵녀|챵년|창뇬|챵뇬|잡뇬|잡년|계같은뇬|개같은뇬|개섹|죳나|니앰|앰창|애미|씹땡|씹넘|씝년|ㄱH뇬|샹놈|샹늠|개색|개자슥|게세끼|씨입년|씨입뇬|씌벌|싀방|싀봉|씌방|ㅆI발|ㅅ1발|ㄴ1ㅇH미|ㅈl랄|뷩신|세꺄|미칀|호로자슥|젠장|제길|젱장|우라질|제긜|젝일|듕신|새키|씨벨|시벵|시펄|씹쌔|등쉬|늬귀미|조낸|씨밝|개세|개샛끼|개쉬끼|개쓰렉기|쉬키|색갸|세캬|식키|새캬|듕시나|똘아이|똘추|ㅁ1친|ㅁ1친년|뮈췬|뮈친년|미췐|미췐년|미튄|및친|벵신|병시나|병시|찐따|뷩시|새뀌|색귀|셥새|쉽년|쉽새|쉽팔|시밝|시벨|십샹|ㅆ│발|쒸뱅|씌파|씌빨|씌밸|씌바|쒸박|씨뱅|c발|g랄|zl랄|凸|뉘미|뉘귀미|^^ㅣ발|ㄱㅐ|ㄱH|ㅅㅔㄲㅣ|ㅅHㄲI|ㅅH끼|ㅅㅔㄲㅑ|ㅅ1팔|ㅆㅣ불|ㅆㅂ|ㅅㅂ|씹발|개`|개쇄|씨`발|새'꺄|새'끼|섀캬|샹뇬|쇄키|싯팔|개씹|섀끼|쌔기|ㅁㅣ친|씨박|씨'발|씨벵|씨빨|씨브랄|씨팍|씹빨|씹세|씹쌍|ㅈ1랄|ㅆㅣ발|ㅆㅣ방|ㅆㅣ벌|ㅆ!발|쒸벨|등쉰|똘츄|ㄴㅣ미|ㄴㅣㄱㅣ|ㄴ1ㄱ1|ㄴ1ㅁ1|ㄴ1미|ㄴ1ㅇㅐ|ㄴ1애|니M창|니OH미|뷩쉰|븅쉰|빙쉰|시팍|시빨|시파|시밸|쉽뇬|ㅆ1밸|ㅆ1벨|씌벨|애좌|씻팔|ㅆ1바|개샛히|색휘|싯끼|섹키|쓉년|쓉창|호로자식|씌뱅|씨팰|씌댕|씌뎅|씹쒜|엠병|앰병|후레자식|후레자슥|호로년|후레년|씹빠|뻑큐|빠큐|ㅃr큐|개섀끼|개샹련|니뮈럴|늬기미|쓰박|씨부랄|씹샹|시밟|뒤져|짜져|꺼져|집어쳐|당근이지|말밥이지|말밥|뻘쭘"
				+ "|뽀작|아작|재수없어|밥맛이야|대가리|눈깔|아가리|후까시|깐죽|잡놈|아햏햏|뒤질래|디질래|아갈|닥쳐|흐접|허좁|흐좁|호좁|찌질이|낙태아|다방년|뷁|섋|긔지|엿먹어|개자지|개보지|애비자지|애미보지|자지|잠지|보지|섹스|공알|좆|좇|좃|빨통|딸딸이|딸따리|빠구리|빠굴이|빠굴|빠순이|빠수니|사까시|불알|부랄|번섹|번쌕|번쎅|떡치기|후장|색스|쎅스|쌕스|쉑스|섹쓰|색쓰|쎅쓰|쌕쓰|쉑쓰|창녀|창년|갈보|개싑창|죷|죳|좇나|욧나|쟈지|죠또|죵나|자쥣|죠빠|쫓까|죡쳐|보쥐|쟘쥐|꼬추|꼬츄|강간|걸레년|곧휴|쟘지|ㅈㅏㅈㅣ|ㅈㅏ지|자쥐|잠쥐|보'지|섹'스|유두|유방|차앙년|창ㄴㅕ|촹년|촹뇬|폰섹|ㅃㅏ구리|ㅃr굴|고츄|붕알|폰색|죠까|sex|fuck|fuk|porno|dildo|pussy|shit|bitch|anal|fetish|gay|lesbien|bastard|cunt|damn|asshole|귀두|뽕알|캐시스파이더|목자르는동영상|캐쉬스파이더|ogrish.com|ogrish|오그리시|오그리쉬|오그리쉬닷컴|김선일동영상|beheading|007섹스샵|007섹스티브이|007섹스티비|009sex|016섹스닷컴|1004성인용품|100boG|100bozy|10sextv|10섹스티브이|114성인용품|18sex|18sexTV|18x|21섹스넷|24에로라이브|25라이브섹스|33sexymall|365섹스웹|365포르노|365포르노테잎|386섹시매거진|3sextv|4SEX|4changamolca섹스코리아|4kkasi|588|588show|588섹스코리아|588섹스코리아성인방송|588섹스티비|588포르노|5sexshop|69Time|69XY성인디렉토리|69n69성인몰|69sex|69timepornsex|69섹스코리아|69클럽TV|섹스코리아"
				+ "|ADULTMANA|AVmolca|AV갤러리|AV재팬|AdultSearch|AdultSexshop|Adulthumor|Adultzone|Bojyty|Bozicam|GO588TV|GO섹시클럽|HOTWEB|HOTZONE|HardcorePorno|IJSEX|IJ라이브|IJ생방송|IJ에로쇼|IJ특별코너|KRTV|Korea포르노|MANABOZI|MolcaPornoTV|MolcaTV|Molcanara|Molcaparty|Molca테이프|Molca포르노섹스코리아|Molca포르노소라가이드|Molka섹스코리아|Molka코리아섹스|Mulyosex|NEVER-SEX|OIO성인용품|OK성인용품|OK섹스SHOW|PJ|PORNOBOZI|PORNO애니|PleyboG|Pleyboy|Porno바다|SEXBBS|SEXEROS|SEXJAPAN|SEXMOLCA|SEXPDS|SEXWAREZ|SEXYMAP|SEXYX|SEXY화상채팅|SEX로리타|SEX섹스코리아|SOSSEX|SexGoods|SexPorno|Sexpia|Sexwal|Sexyadong|TV플레이보이|X등급|YASATV|Yahanbozi|adult|adultlife|adultvideo|adultzon|av섹스코리아|awoodong|backbojytv|bbagury|bestbozi|binya|byuntaesex|carporno|carsex|clubero|condom|cosex|cosex.net|damoimsex|enterchannel|ero2030|ero69|eroasia|erocine|erosasia|erosian|erostyle|fetish7|fetishwoman|gabozi|gagasexy|goadult|gocinepia|gojasex|hidden-korea|hiddencam|hotbojy|hotsex|hotsexkorea|ilovesex|joungyang|jungyang|kgirlmolca|kingsex|ksex|ksex.net|kukikorea|live10tv|molca|molca365|molca588|molcaCD|molcaav"
				+ "|molcasex|molcasexnipon|molca섹스|molca섹스코리아|molca포르노|mrcondom|new소라가이드|noode|nopants|nudcouple|nude|nudlnude|oiotv|olotv섹스nipon|oralsextv|playboy|porno-tape|pornomana|pornoplayboy|pornsex|runsex|sex-sayclub|sex123|sex18|sex1818|sex4969|sexTV|sexboard|sexbuin|sexcorea|sexhangame|sexjj|sexkorea|sexkorea.com|sexkorea.net|sexkorea21|sexkoreasexkorea|sexmaxx|sexmolka|sexmovie|sexmusa|sexnipon|sexsexy|sexwal.com|sexwall|sexwall.com|sexxmolcatv|sexy|sexyclik|sexyjapan|sexynmall|sexysoul|sora'sguide|soraguide|sorasguide|sorasguide.com|sunginsite|togoero|tvbozi|tv섹스코리아|twistkim|twistkim.com|videokiller|vip24|viva포르노|warez섹스|whoissex|wonjosex|worldsex|www.porno-tape.com|www.sex123.co.kr|www.sexkorea.net|www.sexwal.com|www.sorasguide.com|www.twistkim.com|xxx|yadong|yadongclub|yadongmolca|yadong섹스코리아|yagood|yahanbamtv|yahannom|yasine|yesmolca|yessex|youngsex|zotte|zungyang|스코리아|콜닷컴|가가가가섹스샵|가가가섹스WAREZ|가가성인섹스샵|가가성인용품|가가성인용품샵|가가섹스|가가섹스포르노|가가섹스하러다가라|가고파성인용품|가나성인용품전문쇼핑몰|가람섹스성인용품|가마성인쇼핑몰|가면성인용품쇼핑몰|가보자성인용품|가시나무성인용품|가이드성인쇼핑몰"
				+ "|가이드섹스|가인코리아성인용품|가자Molca섹스코리아|가자러브샵|가자미아리|가자성인용품|가자섹스|가자섹스몰|가자섹스자료실|가자섹스코리아|가정섹스전문점|가지와오이성인용품|가지와오이섹스샵|강남카페섹스비디오테이프|강쇠닷컴|강한성인영화|걸섹스코리아갤러리|경고섹스포르노|경마장가는길성인용품|경아닷컴|고69섹슈얼|고공섹스|고려섹시인포디렉토리|고섹스588|고섹스PORNO|고에로TV|고우섹스|고우섹스성인용품점|고자섹스|고추짱|고투에로|고패티쉬|고혈압야동|공짜만화|과부촌|국제성인마트|굿걸TV|굿나잇TV|굿나잇티브이|굿섹스클럽|그룹섹스|근친상간|글래머샵|김마담성인쇼핑몰|꼬추닷컴|나고야섹스미드머니|나나성인용품|나우누리어른만화방|나이스69|나이스성인샵|나조아성인몰|나체|남녀섹시속옷|남녀자위기구|남성단련용품|남성자위기구|네버섹스|네비로스섹스샵|노노티브이|노브라|노브라TV|노팬티브이|논스톱러브성인유머|누나몰카|누두|누드112|누드119|누드25시|누드molcaTV|누드갤러리|누드다이어리|누드모델|누드모아|누드몰카TV|누드뮤직|누드사진|누드섹스|누드쇼|누드스케치|누드집|누드천사|누드커플|누드코리아|누드클럽|누드필름|누드화보|누들누드|뉴스트립|다보자성인영화관|다음섹스|다이섹스|대박성인토탈몰|더티섹스|도쿄섹스|도쿄섹스nipon|동양최고성고전|두두섹스|뒷치기|드림페티쉬|등급보류성인영화관|디지털섹스조선|떡걸|라노비아섹스샵|라이브10TV|라이브스트립|러브박사성인용품"
				+ "|러브베드|러브섹시클럽|러브장|러브젤|러브하자성인용품|러브호텔|럭키성인몰|레드섹스tv|레이싱걸|로리타|로리타.|롤리타|류미오|리얼섹스플레이|리얼에로|마나보지|마니아섹스|만화보지|망가|망가짱|모노섹스|모두모아성인용품|모모TV|몰래보기|몰래카메라|몰래캠코더|몰카|몰카365|몰카588|몰카tv|무료망가|무료몰카|무료성인|무료성인동영상|무료성인만화|무료성인방송|무료성인사이트|무료성인싸이트|무료성인엽기|무료성인영화|무료성인정보|무료섹스|무료섹스동영상|무료섹스사이트|무료야동|무료야설|무료포르노|무료포르노동영상|무료헨타이|무전망가|미국뽀르노|미국포르노|미란다성인섹스샵|미소걸성인용품|미소녀|미소녀게임|미소녀섹스가이드|미스누드|미스터콘돔|미스토픽닷컴|미스토픽성인용품점|미시촌|미쎄스터|미아리|미아리2000|미아리588|미아리tv|미아리섹스하리|미아리쇼|미아리텍사스|바나나TV|바나나티비|바이엔에로|밝은세상성인용품|벗기는고스톱|베스트성인용품|베이비아웃성인용품|변태|보스성인클럽|보조기구|보지나라|보지마TV|보지보지|보지털|부부나라|부부섹스|비너스성인용품|빈야|빈야성인|빈야성인와레즈|빨간티브이섹스|뽀르노|삐리넷|사라성인용품점|사랑의침실테크닉|사이버섹스|사창가|색스코리아|샴푸의성인정보|서양동영상|서양뽀르노|성게시판|성고민상담|성과섹스|성기|성보조기구|성상담|성인18번지|성인25시|성인CD|성인IJ|성인갤러리"
				+ "|성인게시판|성인게임|성인그리고섹스|성인극장|성인나라|성인놀이문화|성인누드|성인뉴스|성인대화|성인대화방|성인동영상|성인드라마|성인만화|성인만화나라|성인만화천국|성인망가|성인무료|성인무료동영상|성인무료사이트|성인무료영화|성인무비|성인물|성인미스랭크|성인미팅방|성인방송|성인방송국|성인방송안내|성인배우|성인별곡|성인비됴|성인비디오|성인사이트|성인사이트소개|성인사진|성인상품|성인생방송|성인샵|성인서적|성인성교육스쿨|성인섹스민국|성인섹스코리아|성인소녀경|성인소라가이드|성인소설|성인쇼|성인쇼핑|성인쇼핑몰|성인시트콤|성인싸이트|성인애니|성인애니메이션|성인야설|성인야화|성인에로무비|성인에로영화|성인엽기|성인엽기damoim|성인영상|성인영화|성인영화관|성인영화나라|성인영화방|성인영화세상|성인영화천국|성인와레즈|성인용CD|성인용품|성인용품도매센터|성인용품에로존|성인용품할인매장|성인유머|성인이미지|성인인증&x=23|성인인터넷방송|성인일본|성인자료|성인자료실|성인전용|성인전용관|성인전용정보|성인채팅|성인챗|성인천국|성인체위|성인카툰|성인컨텐츠|성인클럽|성인플래쉬|성인플래시|성인화상|성인화상채팅|성일플래쉬|성잉영화|성체위|성클리닉|성테크닉|성폭행|성행위|세븐누드닷컴|세븐섹시|세희야동|섹|섹걸|섹걸닷컴|섹골닷컴|섹마|섹쉬|섹쉬뱅크|섹쉬썸머타임|섹쉬엽기|섹스19|섹스25시|섹스2TV|섹스588섹스|섹스6mm|섹스700|섹스89|섹스DC|섹스Koreana|섹스Molca섹스코리아"
				+ "|섹스SHOW|섹스TV|섹스and포르노|섹스damoim|섹스daum|섹스molca|섹스molcaTV|섹스molca코리아|섹스molca코리아TV|섹스molca포르노|섹스molka|섹스sayclub|섹스warez|섹스yadong|섹스가이드|섹스갤러리|섹스게시판|섹스고고|섹스굿|섹스나라|섹스나라69|섹스노예|섹스다음|섹스다크|섹스닷컴|섹스데이타100|섹스도우미|섹스동|섹스동영상|섹스드라마|섹스라이브|섹스라이브TV|섹스로봇|섹스리아|섹스리얼|섹스링크|섹스마스터|섹스만화|섹스매거진|섹스모델|섹스모아TV|섹스몰|섹스몰카|섹스무비|섹스무사|섹스뮤직|섹스믹스|섹스바부제펜|섹스벨리|섹스보드|섹스보조기구|섹스보조용품|섹스부인|섹스브라|섹스비디오|섹스비안|섹스사랑|섹스사이트|섹스사진|섹스살롱|섹스샘플|섹스샵|섹스샵2080|섹스샵21|섹스서치|섹스선데이|섹스성인만화|섹스셀카|섹스소나타|섹스소라가이드|섹스소리|섹스시네|섹스심리|섹스씬|섹스아이디|섹스알리바바|섹스애니마나|섹스앤샵|섹스야다이즈|섹스야동|섹스야시네|섹스야호|섹스에니메이션|섹스에로|섹스에로스TV|섹스에로시안|섹스엔바이|섹스엔샵|섹스엠티비닷컴|섹스영상|섹스영화|섹스와레즈|섹스왈|섹스용품|섹스월|섹스월드|섹스웰|섹스인형|섹스일기|섹스자료실|섹스자세|섹스자진|섹스잡지|섹스재팬만화|섹스정보|섹스제이제이|섹스제팬|섹스제펜|섹스조선|섹스조아|섹스조인|섹스지존|섹스짱|섹스찌찌닷콤|섹스채널|섹스챗79|섹스천사|섹스천하|섹스체위|섹스촌"
				+ "|섹스캠프|섹스코러스|섹스코리아21|섹스코리아79|섹스코리아DAMOIM|섹스코리아MOLCA|섹스코리아OK|섹스코리아TV|섹스코리아jp|섹스코리아warez|섹스코리아걸|섹스코리아넷|섹스코리아라이브|섹스코리아무비|섹스코리아성인엽기|섹스코리아섹스섹스코리아|섹스코리아소라가이드|섹스코리아소라의가이드|섹스코리아앤드섹스코리아|섹스코리아엑스섹스코리아|섹스코리아조선|섹스코리아포르노|섹스코리아하우스|섹스코치|섹스크림|섹스클럽|섹스킴|섹스타임|섹스타임69|섹스테잎|섹스테크닉|섹스토이샵|섹스토이코리아|섹스투데이|섹스트립|섹스파일|섹스파크|섹스포르노|섹스포르노molca|섹스포르노샵|섹스포르노트위스트김|섹스포섹스티비|섹스포유|섹스포인트|섹스포탈|섹스프리덤|섹스피아|섹스하까|섹스하네|섹스하리|섹스한국|섹스해죠|섹스헨타이|섹스호빠|섹스홀|섹시|섹시TV|섹시wave|섹시갤러리|섹시걸|섹시게이트|섹시나라|섹시나이트|섹시누드|섹시뉴스|섹시맵|섹시무비|섹시사진|섹시샵|섹시성인용품|섹시섹스코리아|섹시스타|섹시신문|섹시씨엔엔|섹시아이제이|섹시에로닷컴|섹시엔TV|섹시엔몰|섹시연예인|섹시재팬|섹시제팬|섹시제펜|섹시조선|섹시존|섹시짱|섹시촌|섹시코디|섹시코리아|섹시클럽|섹시클릭|섹시팅하자|섹시팬티|소라가이드|소라가이드-에로천국|소라가이드TO|소라가이드앤소라가이드|소라가이드천사|소라스가이드|소라의MissTopic|소라의가이드|소라의섹스코리아가이드|소라의야설공작소"
				+ "|소라의프로포즈|소라즈가이드|쇼걸클럽|쇼우망가|쇼킹동영상|쇼킹섹스|쇼킹섹스코리아|쇼킹에로|숙모보지|스와핑|스타킹포유|신마담|실리콘하우스성인용품|심야TV|심한포르노|싹쓰리닷컴|쌕쌕이티비|쌩molca|쌩몰카|쌩보지|쌩보지쑈|쌩포르노|씨누드21|아마걸포르노|아색기가|아이러브섹스|아이러브에로스쿨|아이섹스스타|아이제이섹스|아일러브섹스티비|알몸|애로|애로영화|애마부인|애자매|야게임|야게임즈닷넷|야겜|야동|야동게시판|야사|야설|야설공작소|야설신화|야설의문|야시|야시25TV|야시MTV|야시molca|야시걸|야시꾸리|야시네|야시녀|야시랭크|야시룸|야시시|야시캠|야시코리아|야애니|야오이|야하네|야하다|야한|야한거|야한걸|야한것|야한게임|야한그림|야한놈|야한놈SEX|야한누드|야한동영상|야한만화|야한밤|야한밤TV|야한밤티브이|야한사이트|야한사진|야한소설|야한쇼닷컴|야한영화|야한이야기|야한클럽|야해|야해요|어덜트10000|어덜트TV|어덜트라이프|어덜트랜드|어덜트섹시성인영화관|어덜트존|어덜트천사TV|어덜트코믹플러스|어덜트탑10|어덜트피아|에로|에로2002|에로2030|에로69|에로69TV|에로79|에로걸즈|에로게이트|에로게임|에로관|에로극장|에로니폰|에로닷컴|에로당|에로데이|에로동|에로동영상|에로디비|에로무비|에로물|에로뮤직비디오|에로바다|에로방티브|에로배우|에로비|에로비디오|에로비안나이트|에로샵|에로세일|에로섹스TV|에로소라가이드|에로쇼|에로스"
				+ "|에로스TV|에로스데이|에로스아시아|에로스재팬|에로스코리아|에로스쿨|에로스타|에로스타일|에로스페셜|에로스포유|에로시네마|에로시안닷컴|에로시티|에로씨네|에로아시아|에로앤섹스|에로야|에로에스|에로엔조이|에로영화|에로영화관|에로올|에로와이프|에로이브|에로존|에로주|에로촬영현장|에로카|에로클릭|에로투유|에로틱코리아|에로파크|에로패티시|에로팬티|에로플래쉬|에로필름|엑스노브라|엑스모텔|엑스투어덜트|엔터채널|여성성인용품|여성자위기구|여자보지|연인사이성인샵|엽기에로|엽기적인섹스|오나니|오럴섹스|오렌지야동|오르가즘|오마담|오마이에로|오마이포르노|오빠아파|오빠아파닷컴|오빠아퍼|오사카섹스|오성인|오섹스|오섹스야|오섹스테레비|오예성인영화|오이섹스|오케이섹스|오케이섹스TV|오케이섹스molca포르노|오케이섹스티비|옷벗기기|옷벗기기게임|와우섹스|왕가스|용주골|우라본섹스코리아|울트라섹스제팬|원조교제|월드섹스|웹섹스코리아|음모|이반성인용품몰|이섹스|이승희|인섹스69|인터넷성인방송|일본동영상|일본망가|일본미소녀|일본뽀르노|일본성인만화|일본성인방송|일본섹스|일본포르노|자위|자위기구|자위씬|자위용품|자위코리아|자위행위|재팬마나|재팬만화|재팬팬티|정력강화용품|정력팬티|정력포탈|정사씬모음|정사채널|정세희|정우성인용품전문점|제이제이일본성인만화|졸라야한닷컴|좆물|좋은생활성인용품|찌찌|채널레드TV|체위|체위동영상|카섹스|칼라섹스|코리아성인가이드|코리아섹스|코리아섹스샵|코리아스트립닷컴"
				+ "|코리아엑스파일|코리아포로노|코섹스|콘돔|콘돔나라|콘돔닥터|콘돔몰|콘돔예스|콘돔피아|쿠키걸|쿨에로|크림걸|클럽AV스타|클럽에로|킬링티비|타부코리아|토탈에로|투앤투동거클럽|트위스트김|트위스트김섹스코리아|트위스트김소라가이드|트위스트킴|특수콘돔|패션앤섹스|패티쉬|패티쉬우먼|팬티캔디|페로몬|페티걸|페티쉬|페티쉬러브|페티쉬매거진|페티쉬우먼|페티쉬즘|페티쉬코리아|페티시|포로노|포르노|포르노24시|포르노CINEMA|포르노CNN|포르노TV|포르노bozi|포르노molca티비|포르노porno섹스코리아|포르노worldcup|포르노yadong|포르노yadong섹스코리아|포르노그라피|포르노로|포르노마나|포르노만화|포르노바다|포르노사진|포르노세상|포르노섹스|포르노섹스TV|포르노섹스마나|포르노섹스소라가이드|포르노섹스코리아|포르노섹스코리아소라가이드|포르노섹스트위스트김|포르노업|포르노오팔팔|포르노월드|포르노집닷컴|포르노천국|포르노천사|포르노테이프|포르노테입|포르노테잎|포르노티비2580|포르노파티|포르노플레이보이|포르로|포카리섹스|프리섹스샵|프리섹스성인용품|프리섹스코리아|플래이보이|플레이보이|플레이보이2030|플레이보이소라가이드|플레이보이온라인|플레이보조개|플레이보지|플레이섹스|피임기구|피임용품|핑크누드샵|핑크섹스샵|핑크코리아|하드코어|하리수누드|하이텔성인CLUB+19|한글섹스사이트|한글섹스코리아|한스테이성인|핫도그TV|핫성인용품|핫섹스|핫섹스재팬|핫섹스코리아|핫포르노|핫포르노섹스|항문섹스"
				+ "|해적|해피데이21성인용품|해피투섹스|향기콘돔|헤라러브샵|헨타이|헨타이망가|헬로우콘돔|헬프섹스|홈섹스TV|화이트섹스라인|후이즈섹스|훔쳐보기|히든포르노|세희네|seheene|세희네쩜넷|무비왕|av배우|잠지만화|야설소라의가이드|섹시녀사진|uh-oh.com|여성자위시대|www.uh-oh.com|bubunara|공짜성인싸이트|빈야와레즈|코섹스넷|강추야동|케이섹스|옷벗기기게임자신있는|x386|k양비디오|tprtm|옆기성인동영상|잠지털게임|성인사이트메로나|K양|메로나섹스|live10tv.com|옷벗기기게임잡지|도쿄마나|www.sex2848.com|게시판섹스|섹스존|산소와레즈|야한거벌끈벌끈|섹시포유|한국야동|두두와레즈|섹스망가|야겜usa|포노|야한게임만남의장소|조쟁이.잠지.키스|잠지hentai|여자옷벗기기게임|센스디스|센스디스무비|성현아누드|성현아누드집|에로키위|은주조갯살|빨간궁뎅이|바부와레즈|당근와레즈|게임와레즈|누드모델가능해|성인메로나|우기와레즈|성현아누드사진|꽃게와레즈|클릭와레즈|메로나|야쿠르트와레즈|오아시스걸|스카이와레즈|신마담와레즈|럭키와레즈|성인방송69채널|야한놈엽기|와레즈코리아|우기의최강와레즈|세희넷|와레즈용|와레즈79|앙마와레즈|스누피야동|누드크로키|59time|공주야동|와래즈$디아블로|에로스토토|블루와레즈|www.live10tv.com|키위와레즈|영화와레즈|www.sex012.com|2040love|성현아누두집|심마담|게시판아동|광년이보지|어두움와레즈|샤먼와레즈|섹시동영상성생활|만두와레즈|ya-han"
				+ "|대박와레즈|신마담pds|69tv|구멍야동|worldsex.com|최강와레즈|게시판성현아|sexy588|몰카넷|와레즈탑|성현아누드갤러리|야동자료실|여고야동|유민누드사진|황수정야동|게시판sex|동거사이트|게시판와레즈|가시나와레즈|어둠와레즈|와레즈사이트|와레즈게임|해적와레즈|퓨전와레즈|유틸와레즈|파랑새와레즈|우기의와레즈|꼬께와레즈|미소녀사진|확끈이와레즈|쿨와레즈|돼지와레즈|브라운와레즈|럭키월드와레즈|무료와레즈|참치와레즈|와레즈타운|메로나.co.kr|ㄴㄷㅌ|원조tv|빡촌|목욕탕몰카|은주조개살|봉숙이|live69tv|오현경비디오|애무|와레즈|warez|오레즈|오레즈와레즈|졸라맨똥피하기게임다운로드|짱와레즈|짱와레즈닷컴|h양비디오|h양|따무라|무료포르노사이트|야해요야동|야시꾸리닷컴|h양섹스비디오|누드겔러리|야덩|미야리야동|성인폰팅|성인미팅|성인번개|성인만남|성인전화|성인벙개|성인킹카|성인퀸카|졸라섹스|재벌딸포르노|재벌포르노|딸포르노|재벌딸동영상|맛있는섹스|맛있는섹스그리고사랑|미씨촌|권민중누드|권민중누드집|이브의욕망|폰섹스|전화방|번개팅|폰팅|교제알선|클리토리스|포르노사이트|성인정보검색|성인전용서비스|따무라야동|노팬티|딜도|마스터베이션|망까|멜섭|바구리|밤일|번색|본디지|빠걸|빠꾸리|빠라|빠라줘|빨간마후라|빨강마후라|빨기|빽보지|뽀로노|사까치|색골|성감대|성생활|세엑|섹골|섹녀|섹도우즈|섹무비|섹보지|섹소리|섹티즌|섹할|수타킹|스트립쑈|스쿨걸|에니탑|야껨|야똥|야섹|오랄|육봉|재랄|저년|조루|크리토리스|페니스|패티시"
				+ "|페팅|펜티|펨돔|펨섭|포르느|핸타이|헴타이|호빠|혼음|bdsm|bo지|bozi|c2joy|haduri|hardcore|hentai|IJ|jaji|jgirls|kgirls|nallari|playbog|porn|1090tv|2c8|99bb|민셩야설|보짓|뻐킹|수간|쌕쉬|쎄끈|와래즈|애널|오럴|육갑|윤간|음욕|음탕|쪼가리|컴섹|호스트빠|gangbang|jfantasy|jasal|playbozi|prno|난교|도촬|바이브레이터|불륜|뻐르너|뻐르노|뻘노|뽀르너|뽀지|뽈노|섹쑤|수음|스너프|스왑|애액|엑스터시|야근병동|음란|음부|이반|최음제|패니스|퍼르노|포경|포르너|히로뽕|asiangirl|ecstasy|hidden|oral|penis|penthouse|porner|suck|swaping|18|넣어줘|무삭제원판|색녀|좃물|퇴폐이발소|보짓물|무료성인소설|씹물|스와핑모임|부부교환섹스|섹스나이트|섹스경험담|sora's|봉숙이야동|보지빨기|여자옷벗기기|캠빨|김완선누드|김완선누드집|이혜영누드|이혜영누드집|이주현누드|이주현누드집|이주현nude|김완선nude|이혜영nude|이지현누드|이지현누드집|지현누드집|이지현누드사진|이지현누드샘플|티켓다방|여자따먹기|보지먹기|보지따기|포르노키위|포르노배우|성인포르노|공짜포르노|포르노스타|한국포르노|포르노비디오|백지영포르노|포르노자키|슬림페티쉬|무료페티쉬|스타킹페티쉬|무료성인게시판|자위방법|여자자위|화장실몰카|몰카동영상|여고생몰카|몰카리스트|스와핑몰카|이발소몰카|몰카사진|몰카사이트|백지영몰카|변태사진|변태게임|변태만화|변태이야기|변태섹스"
				+ "|변태사이트|아줌마보지|아줌마섹스|아줌마페티쉬|아줌마야|자지털|보지자지|자지빨기|헤어누드|남자누드|연예인누드|세미누드|고소영누드|셀프누드|무료누드|이효리누드|이혜영누드사진|누드동영상|이헤영누드|여자누드|남성누드|야설게시판|소라야설|무료성인야설|소라의야설|야설록|공짜야설|소라가이드야설|소라의야설가이드|소라야설공작소|야한미소녀|미아리야동|빠구리야동|무료섹스페티쉬|함소원누드|함소원|함소원누드집|함소원nude|소원누드|소원누드집|함소원헤어누드|함소원누드사진|함소원누두|함소원누드보기|자살|음독|청산가리|청산가루|쾌스천맨|쾌스천걸|퀘스천맨|퀘스천걸|미즈네|키워드샵|엔토이|폴에버|폴애버|앤토이|개삽년|개세이|개지랄|까자|레즈비언|멜섹|문섹|부부교환|빡우리|빡울|새끈|새끈남|새끈녀|색남|색폰|성인용|성인잡지|십팔금|쌔깐|쌔끈|쌕폰|씌팍|씨발넘|씨발년|씨발놈|씨발뇬|씨버럴|씨보랄|씨보럴|씨부럴|씨부리|씹보지|씹색|씹세이|씹쌔기|씹자지|씹탱구리|야캠|원조교재|정품게임|젖꼭지|젖탱|젖탱이|젼나|좆같|좆꼴리|좆빠|좇같|좇꼴려|좇꼴리|좇빠|지미랄|체모|캠색|캠섹|컴색|폰쌕|호로새끼|호스테스바|호스트바|화상색|화상섹";
		
		String[] keyWords = swearWord.split("\\|");
    	
    	// 금칙어 체크
    	for(String word:keyWords) {
    		if(gdasCnn.length() >= word.length()) {
    			if(gdasCnn.indexOf(word) > -1) {
	    			LOG.info("욕설 : "+ word);
	    			isBadSentence = true;
	    			//rvo = new CustomerNickNameRVO();
	    			//rvo.setResultCode("818");
	        		//rvo.setResultMessage("닉네임에 욕설이 포함되어 있습니다.");
	        		break;
	    		}
    		}
    	}
    	
		return isBadSentence;
	}
	
	/** 상품평 텍스트 내용 내 욕설 포함하는 단어 정보 반환 */
	@Override
	public Map<String, Object> chkBadWordGdasCnn(GoodsAssessmentSaveSVO svo) throws RestException {
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String gdasCnn = svo.getGdasCnn().toLowerCase();
		String swearWord = "개새끼|개쌔끼|개때끼|개세끼|개색끼|개색히|개쉑히|개쉐리|개쉐이|개쉑|개새꺄|개쌔꺄|개때꺄|개색꺄|개새|개쉐|십새끼|십쌔끼|십때끼|십세끼|십색끼|십색히|십쉑히|십쉐리|십쉐이|십쉑|십새꺄|십쌔꺄|십때꺄|십색꺄|십새|십쉐|씹새끼|씹쌔끼|씹때끼|씹세끼|씹색끼|씹색히|씹쉑히|씹쉐리|씹쉐이|씹쉑|씹새꺄|씹쌔꺄|씹때꺄|씹색꺄|씹새|씹쉐|바보새끼|병신새끼|쌔끼|때끼|세끼|색끼|색히|쉑히|쉐리|새꺄|쌔꺄|때꺄|색꺄|좆나게|좃나게|존나게|젖나게|젓나게|전나게|졸라게|절라게|좆나|좃나|존나|젖나|젓나|전나|졸라|절라|좆만한|좃만한|존만한|젖만한|젓만한|좆마난|좃마난|존마난|젖마난|젓마난|좆같은|좃같은|젖같은|젓같은|좆가튼|좃가튼|젖가튼|젓가튼|조까튼|저까튼|좆빠지게|좃빠지게|젖빠지게|젓빠지게|조빠지게|저빠지게|좆밥|좃밥|좁밥|젖밥|젓밥|접밥|조빱|저빱|좆까|좃까|젖까|젓까|조까|저까|좆도|좃도|젖도|조또|씨댕|씨뎅|시댕|시뎅|씨방새|씨방쉐|씨방세|시방새|시방쉐|시방세|씹탱|씹창|씨발|씨벌|씨불|씨방|씨바|씨붕|씨부|씨밸|씨팔|씨펄|씨풀|씨빡|씨이발|씨이벌|씨이불|씨이방|씨이바|씨이붕|씨이부|씨이밸|씨이팔|씨이펄|씨이풀|씨이빡|씹할|씹팔|씹펄|씹풀|씹빡|띠발|띠벌|띠불|띠방|띠바|띠붕|띠밸|띠팔|띠펄|띠풀|띠이발|띠이벌|띠이불|띠이방|띠이바|띠이붕|띠이밸|띠이팔|띠이펄|띠이풀|시벌|시팔|시이발|시이벌|시이불|시이방|시이바|시이붕|시이부|시이밸|시이팔|시이펄"
				+ "|시이풀|시이빡|쒸발|쒸벌|쒸불|쒸방|쒸바|쒸붕|쒸부|쒸밸|쒸팔|쒸펄|쒸풀|쒸빡|쒸이발|쒸이벌|쒸이불|쒸이방|쒸이바|쒸이붕|쒸이부|쒸이밸|쒸이팔|쒸이펄|쒸이풀|쒸이빡|쉬발|쉬벌|쉬불|쉬방|쉬바|쉬붕|쉬부|쉬밸|쉬팔|쉬펄|쉬풀|쉬빡|쉬이발|쉬이벌|쉬이불|쉬이방|쉬이바|쉬이붕|쉬이부|쉬이밸|쉬이팔|쉬이펄|쉬이풀|쉬이빡|쓰발|쓰벌|쓰불|쓰방|쓰바|쓰붕|쓰부|쓰밸|쓰팔|쓰펄|쓰풀|쓰빡|쓰이발|쓰이벌|쓰이불|쓰이방|쓰이바|쓰이붕|쓰이부|쓰이밸|쓰이팔|쓰이펄|쓰이풀|쓰이빡|까대|까댄|니미럴|니미랄|니미롤|니미룰|니미를|제기럴|제기랄|제기롤|제기룰|니기미|닝기미|니주가리|니미|쌍년|썅년|쌍넌|썅넌|쌍뇬|썅뇬|개년|개넌|개뇬|쌍놈|썅놈|쌍넘|썅넘|개놈|개넘|썅|지랄|지럴|지롤|쥐랄|쥐럴|쥐롤|병신|븅신|빙신|등신|벼엉신|뷰웅신|비잉신|드응신|빙시|미친놈|미친넘|미췬놈|미췬넘|미친년|미친뇬|미친넌|미췬년|미췬뇬|미췬넌|개자식|싸가지|싹아지|염병|옘병|니애미|니에미|c팔|개같은년|c8|개같은놈|씝할|새끠|세끠|쉐끼|새뤼|쇄끼|쇅끼|씨키|세키|ㅅㅐ끼|ㅅㅐㄲㅣ|ㅅㅐㄱㄱㅣ|새ㄱㄱㅣ|새ㄲㅣ|싀발|스발|스벌|쓰으방|쉬빨|쉬팍|ㅅㅅㅣ팔|ㅆㅣ팔|씁알|씝알|씹알|씝탱|뵹신|붕신|븅싄|뵹싄|병싄|존니|죶나|죨라|죶니|죤니|죤나|죶마난|죶같은|죶가튼|죶빠지게|즤랄|질알|미친|ㅇㅐ자|ㅇㅐㅈㅏ|니엠|엠창|믜친|뮈친|ㅁl친|섹히|색기|병쉰|뱅신|뱅싄|뱅쉰|븽신|애쟈|또라이|떠라이|ㅆl팔|ㅆl발|ㄴㅣㅁㅣ|ㄴlㅁl|늬미|니믜|쓰팍"
				+ "|씌팔|씌발|싀팔|ㅆ1팔|ㅆ1발|씹8|샹년|상년|씹년|씹뇬|챵녀|챵년|창뇬|챵뇬|잡뇬|잡년|계같은뇬|개같은뇬|개섹|죳나|니앰|앰창|애미|씹땡|씹넘|씝년|ㄱH뇬|샹놈|샹늠|개색|개자슥|게세끼|씨입년|씨입뇬|씌벌|싀방|싀봉|씌방|ㅆI발|ㅅ1발|ㄴ1ㅇH미|ㅈl랄|뷩신|세꺄|미칀|호로자슥|젠장|제길|젱장|우라질|제긜|젝일|듕신|새키|씨벨|시벵|시펄|씹쌔|등쉬|늬귀미|조낸|씨밝|개세|개샛끼|개쉬끼|개쓰렉기|쉬키|색갸|세캬|식키|새캬|듕시나|똘아이|똘추|ㅁ1친|ㅁ1친년|뮈췬|뮈친년|미췐|미췐년|미튄|및친|벵신|병시나|병시|찐따|뷩시|새뀌|색귀|셥새|쉽년|쉽새|쉽팔|시밝|시벨|십샹|ㅆ│발|쒸뱅|씌파|씌빨|씌밸|씌바|쒸박|씨뱅|c발|g랄|zl랄|凸|뉘미|뉘귀미|^^ㅣ발|ㄱㅐ|ㄱH|ㅅㅔㄲㅣ|ㅅHㄲI|ㅅH끼|ㅅㅔㄲㅑ|ㅅ1팔|ㅆㅣ불|ㅆㅂ|ㅅㅂ|씹발|개`|개쇄|씨`발|새'꺄|새'끼|섀캬|샹뇬|쇄키|싯팔|개씹|섀끼|쌔기|ㅁㅣ친|씨박|씨'발|씨벵|씨빨|씨브랄|씨팍|씹빨|씹세|씹쌍|ㅈ1랄|ㅆㅣ발|ㅆㅣ방|ㅆㅣ벌|ㅆ!발|쒸벨|등쉰|똘츄|ㄴㅣ미|ㄴㅣㄱㅣ|ㄴ1ㄱ1|ㄴ1ㅁ1|ㄴ1미|ㄴ1ㅇㅐ|ㄴ1애|니M창|니OH미|뷩쉰|븅쉰|빙쉰|시팍|시빨|시파|시밸|쉽뇬|ㅆ1밸|ㅆ1벨|씌벨|애좌|씻팔|ㅆ1바|개샛히|색휘|싯끼|섹키|쓉년|쓉창|호로자식|씌뱅|씨팰|씌댕|씌뎅|씹쒜|엠병|앰병|후레자식|후레자슥|호로년|후레년|씹빠|뻑큐|빠큐|ㅃr큐|개섀끼|개샹련|니뮈럴|늬기미|쓰박|씨부랄|씹샹|시밟|뒤져|짜져|꺼져|집어쳐|당근이지|말밥이지|말밥|뻘쭘"
				+ "|뽀작|아작|재수없어|밥맛이야|대가리|눈깔|아가리|후까시|깐죽|잡놈|아햏햏|뒤질래|디질래|아갈|닥쳐|흐접|허좁|흐좁|호좁|찌질이|낙태아|다방년|뷁|섋|긔지|엿먹어|개자지|개보지|애비자지|애미보지|자지|잠지|보지|섹스|공알|좆|좇|좃|빨통|딸딸이|딸따리|빠구리|빠굴이|빠굴|빠순이|빠수니|사까시|불알|부랄|번섹|번쌕|번쎅|떡치기|후장|색스|쎅스|쌕스|쉑스|섹쓰|색쓰|쎅쓰|쌕쓰|쉑쓰|창녀|창년|갈보|개싑창|죷|죳|좇나|욧나|쟈지|죠또|죵나|자쥣|죠빠|쫓까|죡쳐|보쥐|쟘쥐|꼬추|꼬츄|강간|걸레년|곧휴|쟘지|ㅈㅏㅈㅣ|ㅈㅏ지|자쥐|잠쥐|보'지|섹'스|유두|유방|차앙년|창ㄴㅕ|촹년|촹뇬|폰섹|ㅃㅏ구리|ㅃr굴|고츄|붕알|폰색|죠까|sex|fuck|fuk|porno|dildo|pussy|shit|bitch|anal|fetish|gay|lesbien|bastard|cunt|damn|asshole|귀두|뽕알|캐시스파이더|목자르는동영상|캐쉬스파이더|ogrish.com|ogrish|오그리시|오그리쉬|오그리쉬닷컴|김선일동영상|beheading|007섹스샵|007섹스티브이|007섹스티비|009sex|016섹스닷컴|1004성인용품|100boG|100bozy|10sextv|10섹스티브이|114성인용품|18sex|18sexTV|18x|21섹스넷|24에로라이브|25라이브섹스|33sexymall|365섹스웹|365포르노|365포르노테잎|386섹시매거진|3sextv|4SEX|4changamolca섹스코리아|4kkasi|588|588show|588섹스코리아|588섹스코리아성인방송|588섹스티비|588포르노|5sexshop|69Time|69XY성인디렉토리|69n69성인몰|69sex|69timepornsex|69섹스코리아|69클럽TV|섹스코리아"
				+ "|ADULTMANA|AVmolca|AV갤러리|AV재팬|AdultSearch|AdultSexshop|Adulthumor|Adultzone|Bojyty|Bozicam|GO588TV|GO섹시클럽|HOTWEB|HOTZONE|HardcorePorno|IJSEX|IJ라이브|IJ생방송|IJ에로쇼|IJ특별코너|KRTV|Korea포르노|MANABOZI|MolcaPornoTV|MolcaTV|Molcanara|Molcaparty|Molca테이프|Molca포르노섹스코리아|Molca포르노소라가이드|Molka섹스코리아|Molka코리아섹스|Mulyosex|NEVER-SEX|OIO성인용품|OK성인용품|OK섹스SHOW|PJ|PORNOBOZI|PORNO애니|PleyboG|Pleyboy|Porno바다|SEXBBS|SEXEROS|SEXJAPAN|SEXMOLCA|SEXPDS|SEXWAREZ|SEXYMAP|SEXYX|SEXY화상채팅|SEX로리타|SEX섹스코리아|SOSSEX|SexGoods|SexPorno|Sexpia|Sexwal|Sexyadong|TV플레이보이|X등급|YASATV|Yahanbozi|adult|adultlife|adultvideo|adultzon|av섹스코리아|awoodong|backbojytv|bbagury|bestbozi|binya|byuntaesex|carporno|carsex|clubero|condom|cosex|cosex.net|damoimsex|enterchannel|ero2030|ero69|eroasia|erocine|erosasia|erosian|erostyle|fetish7|fetishwoman|gabozi|gagasexy|goadult|gocinepia|gojasex|hidden-korea|hiddencam|hotbojy|hotsex|hotsexkorea|ilovesex|joungyang|jungyang|kgirlmolca|kingsex|ksex|ksex.net|kukikorea|live10tv|molca|molca365|molca588|molcaCD|molcaav"
				+ "|molcasex|molcasexnipon|molca섹스|molca섹스코리아|molca포르노|mrcondom|new소라가이드|noode|nopants|nudcouple|nude|nudlnude|oiotv|olotv섹스nipon|oralsextv|playboy|porno-tape|pornomana|pornoplayboy|pornsex|runsex|sex-sayclub|sex123|sex18|sex1818|sex4969|sexTV|sexboard|sexbuin|sexcorea|sexhangame|sexjj|sexkorea|sexkorea.com|sexkorea.net|sexkorea21|sexkoreasexkorea|sexmaxx|sexmolka|sexmovie|sexmusa|sexnipon|sexsexy|sexwal.com|sexwall|sexwall.com|sexxmolcatv|sexy|sexyclik|sexyjapan|sexynmall|sexysoul|sora'sguide|soraguide|sorasguide|sorasguide.com|sunginsite|togoero|tvbozi|tv섹스코리아|twistkim|twistkim.com|videokiller|vip24|viva포르노|warez섹스|whoissex|wonjosex|worldsex|www.porno-tape.com|www.sex123.co.kr|www.sexkorea.net|www.sexwal.com|www.sorasguide.com|www.twistkim.com|xxx|yadong|yadongclub|yadongmolca|yadong섹스코리아|yagood|yahanbamtv|yahannom|yasine|yesmolca|yessex|youngsex|zotte|zungyang|스코리아|콜닷컴|가가가가섹스샵|가가가섹스WAREZ|가가성인섹스샵|가가성인용품|가가성인용품샵|가가섹스|가가섹스포르노|가가섹스하러다가라|가고파성인용품|가나성인용품전문쇼핑몰|가람섹스성인용품|가마성인쇼핑몰|가면성인용품쇼핑몰|가보자성인용품|가시나무성인용품|가이드성인쇼핑몰"
				+ "|가이드섹스|가인코리아성인용품|가자Molca섹스코리아|가자러브샵|가자미아리|가자성인용품|가자섹스|가자섹스몰|가자섹스자료실|가자섹스코리아|가정섹스전문점|가지와오이성인용품|가지와오이섹스샵|강남카페섹스비디오테이프|강쇠닷컴|강한성인영화|걸섹스코리아갤러리|경고섹스포르노|경마장가는길성인용품|경아닷컴|고69섹슈얼|고공섹스|고려섹시인포디렉토리|고섹스588|고섹스PORNO|고에로TV|고우섹스|고우섹스성인용품점|고자섹스|고추짱|고투에로|고패티쉬|고혈압야동|공짜만화|과부촌|국제성인마트|굿걸TV|굿나잇TV|굿나잇티브이|굿섹스클럽|그룹섹스|근친상간|글래머샵|김마담성인쇼핑몰|꼬추닷컴|나고야섹스미드머니|나나성인용품|나우누리어른만화방|나이스69|나이스성인샵|나조아성인몰|나체|남녀섹시속옷|남녀자위기구|남성단련용품|남성자위기구|네버섹스|네비로스섹스샵|노노티브이|노브라|노브라TV|노팬티브이|논스톱러브성인유머|누나몰카|누두|누드112|누드119|누드25시|누드molcaTV|누드갤러리|누드다이어리|누드모델|누드모아|누드몰카TV|누드뮤직|누드사진|누드섹스|누드쇼|누드스케치|누드집|누드천사|누드커플|누드코리아|누드클럽|누드필름|누드화보|누들누드|뉴스트립|다보자성인영화관|다음섹스|다이섹스|대박성인토탈몰|더티섹스|도쿄섹스|도쿄섹스nipon|동양최고성고전|두두섹스|뒷치기|드림페티쉬|등급보류성인영화관|디지털섹스조선|떡걸|라노비아섹스샵|라이브10TV|라이브스트립|러브박사성인용품"
				+ "|러브베드|러브섹시클럽|러브장|러브젤|러브하자성인용품|러브호텔|럭키성인몰|레드섹스tv|레이싱걸|로리타|로리타.|롤리타|류미오|리얼섹스플레이|리얼에로|마나보지|마니아섹스|만화보지|망가|망가짱|모노섹스|모두모아성인용품|모모TV|몰래보기|몰래카메라|몰래캠코더|몰카|몰카365|몰카588|몰카tv|무료망가|무료몰카|무료성인|무료성인동영상|무료성인만화|무료성인방송|무료성인사이트|무료성인싸이트|무료성인엽기|무료성인영화|무료성인정보|무료섹스|무료섹스동영상|무료섹스사이트|무료야동|무료야설|무료포르노|무료포르노동영상|무료헨타이|무전망가|미국뽀르노|미국포르노|미란다성인섹스샵|미소걸성인용품|미소녀|미소녀게임|미소녀섹스가이드|미스누드|미스터콘돔|미스토픽닷컴|미스토픽성인용품점|미시촌|미쎄스터|미아리|미아리2000|미아리588|미아리tv|미아리섹스하리|미아리쇼|미아리텍사스|바나나TV|바나나티비|바이엔에로|밝은세상성인용품|벗기는고스톱|베스트성인용품|베이비아웃성인용품|변태|보스성인클럽|보조기구|보지나라|보지마TV|보지보지|보지털|부부나라|부부섹스|비너스성인용품|빈야|빈야성인|빈야성인와레즈|빨간티브이섹스|뽀르노|삐리넷|사라성인용품점|사랑의침실테크닉|사이버섹스|사창가|색스코리아|샴푸의성인정보|서양동영상|서양뽀르노|성게시판|성고민상담|성과섹스|성기|성보조기구|성상담|성인18번지|성인25시|성인CD|성인IJ|성인갤러리"
				+ "|성인게시판|성인게임|성인그리고섹스|성인극장|성인나라|성인놀이문화|성인누드|성인뉴스|성인대화|성인대화방|성인동영상|성인드라마|성인만화|성인만화나라|성인만화천국|성인망가|성인무료|성인무료동영상|성인무료사이트|성인무료영화|성인무비|성인물|성인미스랭크|성인미팅방|성인방송|성인방송국|성인방송안내|성인배우|성인별곡|성인비됴|성인비디오|성인사이트|성인사이트소개|성인사진|성인상품|성인생방송|성인샵|성인서적|성인성교육스쿨|성인섹스민국|성인섹스코리아|성인소녀경|성인소라가이드|성인소설|성인쇼|성인쇼핑|성인쇼핑몰|성인시트콤|성인싸이트|성인애니|성인애니메이션|성인야설|성인야화|성인에로무비|성인에로영화|성인엽기|성인엽기damoim|성인영상|성인영화|성인영화관|성인영화나라|성인영화방|성인영화세상|성인영화천국|성인와레즈|성인용CD|성인용품|성인용품도매센터|성인용품에로존|성인용품할인매장|성인유머|성인이미지|성인인증&x=23|성인인터넷방송|성인일본|성인자료|성인자료실|성인전용|성인전용관|성인전용정보|성인채팅|성인챗|성인천국|성인체위|성인카툰|성인컨텐츠|성인클럽|성인플래쉬|성인플래시|성인화상|성인화상채팅|성일플래쉬|성잉영화|성체위|성클리닉|성테크닉|성폭행|성행위|세븐누드닷컴|세븐섹시|세희야동|섹|섹걸|섹걸닷컴|섹골닷컴|섹마|섹쉬|섹쉬뱅크|섹쉬썸머타임|섹쉬엽기|섹스19|섹스25시|섹스2TV|섹스588섹스|섹스6mm|섹스700|섹스89|섹스DC|섹스Koreana|섹스Molca섹스코리아"
				+ "|섹스SHOW|섹스TV|섹스and포르노|섹스damoim|섹스daum|섹스molca|섹스molcaTV|섹스molca코리아|섹스molca코리아TV|섹스molca포르노|섹스molka|섹스sayclub|섹스warez|섹스yadong|섹스가이드|섹스갤러리|섹스게시판|섹스고고|섹스굿|섹스나라|섹스나라69|섹스노예|섹스다음|섹스다크|섹스닷컴|섹스데이타100|섹스도우미|섹스동|섹스동영상|섹스드라마|섹스라이브|섹스라이브TV|섹스로봇|섹스리아|섹스리얼|섹스링크|섹스마스터|섹스만화|섹스매거진|섹스모델|섹스모아TV|섹스몰|섹스몰카|섹스무비|섹스무사|섹스뮤직|섹스믹스|섹스바부제펜|섹스벨리|섹스보드|섹스보조기구|섹스보조용품|섹스부인|섹스브라|섹스비디오|섹스비안|섹스사랑|섹스사이트|섹스사진|섹스살롱|섹스샘플|섹스샵|섹스샵2080|섹스샵21|섹스서치|섹스선데이|섹스성인만화|섹스셀카|섹스소나타|섹스소라가이드|섹스소리|섹스시네|섹스심리|섹스씬|섹스아이디|섹스알리바바|섹스애니마나|섹스앤샵|섹스야다이즈|섹스야동|섹스야시네|섹스야호|섹스에니메이션|섹스에로|섹스에로스TV|섹스에로시안|섹스엔바이|섹스엔샵|섹스엠티비닷컴|섹스영상|섹스영화|섹스와레즈|섹스왈|섹스용품|섹스월|섹스월드|섹스웰|섹스인형|섹스일기|섹스자료실|섹스자세|섹스자진|섹스잡지|섹스재팬만화|섹스정보|섹스제이제이|섹스제팬|섹스제펜|섹스조선|섹스조아|섹스조인|섹스지존|섹스짱|섹스찌찌닷콤|섹스채널|섹스챗79|섹스천사|섹스천하|섹스체위|섹스촌"
				+ "|섹스캠프|섹스코러스|섹스코리아21|섹스코리아79|섹스코리아DAMOIM|섹스코리아MOLCA|섹스코리아OK|섹스코리아TV|섹스코리아jp|섹스코리아warez|섹스코리아걸|섹스코리아넷|섹스코리아라이브|섹스코리아무비|섹스코리아성인엽기|섹스코리아섹스섹스코리아|섹스코리아소라가이드|섹스코리아소라의가이드|섹스코리아앤드섹스코리아|섹스코리아엑스섹스코리아|섹스코리아조선|섹스코리아포르노|섹스코리아하우스|섹스코치|섹스크림|섹스클럽|섹스킴|섹스타임|섹스타임69|섹스테잎|섹스테크닉|섹스토이샵|섹스토이코리아|섹스투데이|섹스트립|섹스파일|섹스파크|섹스포르노|섹스포르노molca|섹스포르노샵|섹스포르노트위스트김|섹스포섹스티비|섹스포유|섹스포인트|섹스포탈|섹스프리덤|섹스피아|섹스하까|섹스하네|섹스하리|섹스한국|섹스해죠|섹스헨타이|섹스호빠|섹스홀|섹시|섹시TV|섹시wave|섹시갤러리|섹시걸|섹시게이트|섹시나라|섹시나이트|섹시누드|섹시뉴스|섹시맵|섹시무비|섹시사진|섹시샵|섹시성인용품|섹시섹스코리아|섹시스타|섹시신문|섹시씨엔엔|섹시아이제이|섹시에로닷컴|섹시엔TV|섹시엔몰|섹시연예인|섹시재팬|섹시제팬|섹시제펜|섹시조선|섹시존|섹시짱|섹시촌|섹시코디|섹시코리아|섹시클럽|섹시클릭|섹시팅하자|섹시팬티|소라가이드|소라가이드-에로천국|소라가이드TO|소라가이드앤소라가이드|소라가이드천사|소라스가이드|소라의MissTopic|소라의가이드|소라의섹스코리아가이드|소라의야설공작소"
				+ "|소라의프로포즈|소라즈가이드|쇼걸클럽|쇼우망가|쇼킹동영상|쇼킹섹스|쇼킹섹스코리아|쇼킹에로|숙모보지|스와핑|스타킹포유|신마담|실리콘하우스성인용품|심야TV|심한포르노|싹쓰리닷컴|쌕쌕이티비|쌩molca|쌩몰카|쌩보지|쌩보지쑈|쌩포르노|씨누드21|아마걸포르노|아색기가|아이러브섹스|아이러브에로스쿨|아이섹스스타|아이제이섹스|아일러브섹스티비|알몸|애로|애로영화|애마부인|애자매|야게임|야게임즈닷넷|야겜|야동|야동게시판|야사|야설|야설공작소|야설신화|야설의문|야시|야시25TV|야시MTV|야시molca|야시걸|야시꾸리|야시네|야시녀|야시랭크|야시룸|야시시|야시캠|야시코리아|야애니|야오이|야하네|야하다|야한|야한거|야한걸|야한것|야한게임|야한그림|야한놈|야한놈SEX|야한누드|야한동영상|야한만화|야한밤|야한밤TV|야한밤티브이|야한사이트|야한사진|야한소설|야한쇼닷컴|야한영화|야한이야기|야한클럽|야해|야해요|어덜트10000|어덜트TV|어덜트라이프|어덜트랜드|어덜트섹시성인영화관|어덜트존|어덜트천사TV|어덜트코믹플러스|어덜트탑10|어덜트피아|에로|에로2002|에로2030|에로69|에로69TV|에로79|에로걸즈|에로게이트|에로게임|에로관|에로극장|에로니폰|에로닷컴|에로당|에로데이|에로동|에로동영상|에로디비|에로무비|에로물|에로뮤직비디오|에로바다|에로방티브|에로배우|에로비|에로비디오|에로비안나이트|에로샵|에로세일|에로섹스TV|에로소라가이드|에로쇼|에로스"
				+ "|에로스TV|에로스데이|에로스아시아|에로스재팬|에로스코리아|에로스쿨|에로스타|에로스타일|에로스페셜|에로스포유|에로시네마|에로시안닷컴|에로시티|에로씨네|에로아시아|에로앤섹스|에로야|에로에스|에로엔조이|에로영화|에로영화관|에로올|에로와이프|에로이브|에로존|에로주|에로촬영현장|에로카|에로클릭|에로투유|에로틱코리아|에로파크|에로패티시|에로팬티|에로플래쉬|에로필름|엑스노브라|엑스모텔|엑스투어덜트|엔터채널|여성성인용품|여성자위기구|여자보지|연인사이성인샵|엽기에로|엽기적인섹스|오나니|오럴섹스|오렌지야동|오르가즘|오마담|오마이에로|오마이포르노|오빠아파|오빠아파닷컴|오빠아퍼|오사카섹스|오성인|오섹스|오섹스야|오섹스테레비|오예성인영화|오이섹스|오케이섹스|오케이섹스TV|오케이섹스molca포르노|오케이섹스티비|옷벗기기|옷벗기기게임|와우섹스|왕가스|용주골|우라본섹스코리아|울트라섹스제팬|원조교제|월드섹스|웹섹스코리아|음모|이반성인용품몰|이섹스|이승희|인섹스69|인터넷성인방송|일본동영상|일본망가|일본미소녀|일본뽀르노|일본성인만화|일본성인방송|일본섹스|일본포르노|자위|자위기구|자위씬|자위용품|자위코리아|자위행위|재팬마나|재팬만화|재팬팬티|정력강화용품|정력팬티|정력포탈|정사씬모음|정사채널|정세희|정우성인용품전문점|제이제이일본성인만화|졸라야한닷컴|좆물|좋은생활성인용품|찌찌|채널레드TV|체위|체위동영상|카섹스|칼라섹스|코리아성인가이드|코리아섹스|코리아섹스샵|코리아스트립닷컴"
				+ "|코리아엑스파일|코리아포로노|코섹스|콘돔|콘돔나라|콘돔닥터|콘돔몰|콘돔예스|콘돔피아|쿠키걸|쿨에로|크림걸|클럽AV스타|클럽에로|킬링티비|타부코리아|토탈에로|투앤투동거클럽|트위스트김|트위스트김섹스코리아|트위스트김소라가이드|트위스트킴|특수콘돔|패션앤섹스|패티쉬|패티쉬우먼|팬티캔디|페로몬|페티걸|페티쉬|페티쉬러브|페티쉬매거진|페티쉬우먼|페티쉬즘|페티쉬코리아|페티시|포로노|포르노|포르노24시|포르노CINEMA|포르노CNN|포르노TV|포르노bozi|포르노molca티비|포르노porno섹스코리아|포르노worldcup|포르노yadong|포르노yadong섹스코리아|포르노그라피|포르노로|포르노마나|포르노만화|포르노바다|포르노사진|포르노세상|포르노섹스|포르노섹스TV|포르노섹스마나|포르노섹스소라가이드|포르노섹스코리아|포르노섹스코리아소라가이드|포르노섹스트위스트김|포르노업|포르노오팔팔|포르노월드|포르노집닷컴|포르노천국|포르노천사|포르노테이프|포르노테입|포르노테잎|포르노티비2580|포르노파티|포르노플레이보이|포르로|포카리섹스|프리섹스샵|프리섹스성인용품|프리섹스코리아|플래이보이|플레이보이|플레이보이2030|플레이보이소라가이드|플레이보이온라인|플레이보조개|플레이보지|플레이섹스|피임기구|피임용품|핑크누드샵|핑크섹스샵|핑크코리아|하드코어|하리수누드|하이텔성인CLUB+19|한글섹스사이트|한글섹스코리아|한스테이성인|핫도그TV|핫성인용품|핫섹스|핫섹스재팬|핫섹스코리아|핫포르노|핫포르노섹스|항문섹스"
				+ "|해적|해피데이21성인용품|해피투섹스|향기콘돔|헤라러브샵|헨타이|헨타이망가|헬로우콘돔|헬프섹스|홈섹스TV|화이트섹스라인|후이즈섹스|훔쳐보기|히든포르노|세희네|seheene|세희네쩜넷|무비왕|av배우|잠지만화|야설소라의가이드|섹시녀사진|uh-oh.com|여성자위시대|www.uh-oh.com|bubunara|공짜성인싸이트|빈야와레즈|코섹스넷|강추야동|케이섹스|옷벗기기게임자신있는|x386|k양비디오|tprtm|옆기성인동영상|잠지털게임|성인사이트메로나|K양|메로나섹스|live10tv.com|옷벗기기게임잡지|도쿄마나|www.sex2848.com|게시판섹스|섹스존|산소와레즈|야한거벌끈벌끈|섹시포유|한국야동|두두와레즈|섹스망가|야겜usa|포노|야한게임만남의장소|조쟁이.잠지.키스|잠지hentai|여자옷벗기기게임|센스디스|센스디스무비|성현아누드|성현아누드집|에로키위|은주조갯살|빨간궁뎅이|바부와레즈|당근와레즈|게임와레즈|누드모델가능해|성인메로나|우기와레즈|성현아누드사진|꽃게와레즈|클릭와레즈|메로나|야쿠르트와레즈|오아시스걸|스카이와레즈|신마담와레즈|럭키와레즈|성인방송69채널|야한놈엽기|와레즈코리아|우기의최강와레즈|세희넷|와레즈용|와레즈79|앙마와레즈|스누피야동|누드크로키|59time|공주야동|와래즈$디아블로|에로스토토|블루와레즈|www.live10tv.com|키위와레즈|영화와레즈|www.sex012.com|2040love|성현아누두집|심마담|게시판아동|광년이보지|어두움와레즈|샤먼와레즈|섹시동영상성생활|만두와레즈|ya-han"
				+ "|대박와레즈|신마담pds|69tv|구멍야동|worldsex.com|최강와레즈|게시판성현아|sexy588|몰카넷|와레즈탑|성현아누드갤러리|야동자료실|여고야동|유민누드사진|황수정야동|게시판sex|동거사이트|게시판와레즈|가시나와레즈|어둠와레즈|와레즈사이트|와레즈게임|해적와레즈|퓨전와레즈|유틸와레즈|파랑새와레즈|우기의와레즈|꼬께와레즈|미소녀사진|확끈이와레즈|쿨와레즈|돼지와레즈|브라운와레즈|럭키월드와레즈|무료와레즈|참치와레즈|와레즈타운|메로나.co.kr|ㄴㄷㅌ|원조tv|빡촌|목욕탕몰카|은주조개살|봉숙이|live69tv|오현경비디오|애무|와레즈|warez|오레즈|오레즈와레즈|졸라맨똥피하기게임다운로드|짱와레즈|짱와레즈닷컴|h양비디오|h양|따무라|무료포르노사이트|야해요야동|야시꾸리닷컴|h양섹스비디오|누드겔러리|야덩|미야리야동|성인폰팅|성인미팅|성인번개|성인만남|성인전화|성인벙개|성인킹카|성인퀸카|졸라섹스|재벌딸포르노|재벌포르노|딸포르노|재벌딸동영상|맛있는섹스|맛있는섹스그리고사랑|미씨촌|권민중누드|권민중누드집|이브의욕망|폰섹스|전화방|번개팅|폰팅|교제알선|클리토리스|포르노사이트|성인정보검색|성인전용서비스|따무라야동|노팬티|딜도|마스터베이션|망까|멜섭|바구리|밤일|번색|본디지|빠걸|빠꾸리|빠라|빠라줘|빨간마후라|빨강마후라|빨기|빽보지|뽀로노|사까치|색골|성감대|성생활|세엑|섹골|섹녀|섹도우즈|섹무비|섹보지|섹소리|섹티즌|섹할|수타킹|스트립쑈|스쿨걸|에니탑|야껨|야똥|야섹|오랄|육봉|재랄|저년|조루|크리토리스|페니스|패티시"
				+ "|페팅|펜티|펨돔|펨섭|포르느|핸타이|헴타이|호빠|혼음|bdsm|bo지|bozi|c2joy|haduri|hardcore|hentai|IJ|jaji|jgirls|kgirls|nallari|playbog|porn|1090tv|2c8|99bb|민셩야설|보짓|뻐킹|수간|쌕쉬|쎄끈|와래즈|애널|오럴|육갑|윤간|음욕|음탕|쪼가리|컴섹|호스트빠|gangbang|jfantasy|jasal|playbozi|prno|난교|도촬|바이브레이터|불륜|뻐르너|뻐르노|뻘노|뽀르너|뽀지|뽈노|섹쑤|수음|스너프|스왑|애액|엑스터시|야근병동|음란|음부|이반|최음제|패니스|퍼르노|포경|포르너|히로뽕|asiangirl|ecstasy|hidden|oral|penis|penthouse|porner|suck|swaping|18|넣어줘|무삭제원판|색녀|좃물|퇴폐이발소|보짓물|무료성인소설|씹물|스와핑모임|부부교환섹스|섹스나이트|섹스경험담|sora's|봉숙이야동|보지빨기|여자옷벗기기|캠빨|김완선누드|김완선누드집|이혜영누드|이혜영누드집|이주현누드|이주현누드집|이주현nude|김완선nude|이혜영nude|이지현누드|이지현누드집|지현누드집|이지현누드사진|이지현누드샘플|티켓다방|여자따먹기|보지먹기|보지따기|포르노키위|포르노배우|성인포르노|공짜포르노|포르노스타|한국포르노|포르노비디오|백지영포르노|포르노자키|슬림페티쉬|무료페티쉬|스타킹페티쉬|무료성인게시판|자위방법|여자자위|화장실몰카|몰카동영상|여고생몰카|몰카리스트|스와핑몰카|이발소몰카|몰카사진|몰카사이트|백지영몰카|변태사진|변태게임|변태만화|변태이야기|변태섹스"
				+ "|변태사이트|아줌마보지|아줌마섹스|아줌마페티쉬|아줌마야|자지털|보지자지|자지빨기|헤어누드|남자누드|연예인누드|세미누드|고소영누드|셀프누드|무료누드|이효리누드|이혜영누드사진|누드동영상|이헤영누드|여자누드|남성누드|야설게시판|소라야설|무료성인야설|소라의야설|야설록|공짜야설|소라가이드야설|소라의야설가이드|소라야설공작소|야한미소녀|미아리야동|빠구리야동|무료섹스페티쉬|함소원누드|함소원|함소원누드집|함소원nude|소원누드|소원누드집|함소원헤어누드|함소원누드사진|함소원누두|함소원누드보기|자살|음독|청산가리|청산가루|쾌스천맨|쾌스천걸|퀘스천맨|퀘스천걸|미즈네|키워드샵|엔토이|폴에버|폴애버|앤토이|개삽년|개세이|개지랄|까자|레즈비언|멜섹|문섹|부부교환|빡우리|빡울|새끈|새끈남|새끈녀|색남|색폰|성인용|성인잡지|십팔금|쌔깐|쌔끈|쌕폰|씌팍|씨발넘|씨발년|씨발놈|씨발뇬|씨버럴|씨보랄|씨보럴|씨부럴|씨부리|씹보지|씹색|씹세이|씹쌔기|씹자지|씹탱구리|야캠|원조교재|정품게임|젖꼭지|젖탱|젖탱이|젼나|좆같|좆꼴리|좆빠|좇같|좇꼴려|좇꼴리|좇빠|지미랄|체모|캠색|캠섹|컴색|폰쌕|호로새끼|호스테스바|호스트바|화상색|화상섹";
		
		String[] keyWords = swearWord.split("\\|");
		
		// 금칙어 체크
		for(String word:keyWords) {
			if(gdasCnn.length() >= word.length()) {
				if(gdasCnn.indexOf(word) > -1) {
					LOG.info("욕설 : "+ word + ", first startIdx : " + gdasCnn.indexOf(word) + ", first endIdx : " + (gdasCnn.indexOf(word) + word.length()));
					resultMap.put("word", word);
					resultMap.put("startIdx", gdasCnn.indexOf(word));
					resultMap.put("endIdx", gdasCnn.indexOf(word) + word.length());
					break;
				}
			}
		}
		
		return resultMap;
	}
	
    /**
     * NStation 연동 최대 적립금 조회
     * @author nrwood
     * @since 2021. 12
     * @param CustomerSVO
     * @return CustomerRVO
     * @throws Exception 
     */
    @Override
    public CustomerRVO getNStnMxRwd(String cstId) throws RestException {
        
        CustomerRVO rvo = new CustomerRVO();
        
        try {
            
            if(StringUtil.isNotEmpty(cstId)) {
                
                CustomerSVO svo = new CustomerSVO();
                svo.setCstId(aes256Cipher.encrypt(cstId));
                
                @SuppressWarnings("unchecked")
                RestResponse<CustomerRVO> restResponse = ((ResponseEntity<RestResponse<CustomerRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getNStnMxRwd", svo, RestResponse.class, restUtil.getHeader())).getBody();
                
                if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                    rvo = objectMapper.convertValue(restResponse.getData(), CustomerRVO.class);
                    LOG.info("mxRwd result code : {}" ,  rvo.getResult());
                    LOG.info("mxRwd max reward : {}" ,  rvo.getMaxreward());
                }
                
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
        return rvo;
    }
    
    @SuppressWarnings("unchecked")
	@Override
	public PagingVO<TvshoppingScheduleWithProductRVO> getTvshoppingScheduleListForActionBar(TvshoppingScheduleSVO svo)
			throws ViewException {
		PagingVO<TvshoppingScheduleWithProductRVO> tvshoppingScheduleList = null;
        PagingVO<TvshoppingScheduleWithProductRVO> pagingVo = null;
        long curTime = System.currentTimeMillis();
        
        try {
        	pagingVo = ordApi.getTvshoppingScheduleListForActionBar(svo);
            if (!pagingVo.isEmpty()) {
                
                if(!CollectionUtils.isEmpty(pagingVo.getList())) {
                	List<TvshoppingScheduleWithProductRVO> schList = pagingVo.getList();
                	int index = 0;
                	for(TvshoppingScheduleWithProductRVO sch : schList) {
                		index++;
                		if(index == 1) {
                			//TvshoppingScheduleWithProductRVO sch = pagingVo.getList().get(0);
                        	if (sch.getBrdClDtm().getTime() < curTime) {            // 이전
                                sch.setState(-1);
                            } else if (sch.getBrdBgnDtm().getTime() > curTime) {    // 이후
                                sch.setState(1);
                            } else {                                                // 현재
                                sch.setState(0);
                            }
                            // stateSel 설정
                            sch.setStateSel(sch.getBrdBgnDtm().getTime() <= curTime && curTime < sch.getBrdClDtm().getTime() + 3600000 ? 0 : sch.getState());
                            // brdingSel 설정
                            sch.setBrdingSel(sch.getStateSel() == 0);
                            // onair 설정
                            sch.setOnair(sch.getState() == 0);
                		}
                		
                		List<ProductSummaryRVO> productList = sch.getProductList(); 
                    	if(!CollectionUtils.isEmpty(productList)) {
                    		for(ProductSummaryRVO product : productList) {
                    		    // 수량 체크(화면에서 이미지 변경 조건)
                    		    product.setStockQty(getStockQty(product.getDpPrdId()));
                    		}
                    	}
                	}
                	
                }
                
                tvshoppingScheduleList = new PagingVO<>(svo, pagingVo.getTotalCnt());
                tvshoppingScheduleList.setList(pagingVo.getList());
            }
            
        } catch(Exception e) {
            throw new ViewException(e.getMessage());
        }
        return tvshoppingScheduleList;
	}
    @SuppressWarnings("unchecked")
	@Override
	public List<ProductSummaryRVO> onAirTvShoppingProductList(String brdSchdId) throws ViewException {
    	List<ProductSummaryRVO> productList = null;
		
		try {
			RestResponse<List<ProductSummaryRVO>> response = 
                    ((ResponseEntity<RestResponse<List<ProductSummaryRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastSchedule/onAirTvShoppingProductList", brdSchdId, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                productList = objectMapper.convertValue(response.getData(), new TypeReference<List<ProductSummaryRVO>>() {});
                
                if(!CollectionUtils.isEmpty(productList)) {
                	for(ProductSummaryRVO product : productList) {                		
                		// 수량 체크(화면에서 이미지 변경 조건)
                		product.setStockQty(getStockQty(product.getDpPrdId()));
                	}
                	
                }
            }
            
        } catch(Exception e) {
            throw new ViewException(e.getMessage());
        }
		
		return productList;
	}
	
	private BigDecimal getStockQty(String prdId) {
        return getProductOrdPssQty(prdId, 1) > 0 ? BigDecimal.ONE : BigDecimal.ZERO;
    }
	
    private Integer getProductOrdPssQty(String prdId, Integer defaultValue) {
        Integer result = null;
        try {
        	result = ordApi.getProductOrdPssQty(prdId);    
        } catch (Exception e) {
            LOG.warn(e.getMessage(), e);
        }
        return Optional.ofNullable(result).orElse(defaultValue);
    }
	
	@SuppressWarnings("unchecked")
    @Override
    public String getOnAirToolTip(TvshoppingScheduleSVO svo) {
    	String toolTip = "";
    	
    	try {
    		RestResponse<String> response = 
                    ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastSchedule/getOnAirToolTip", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                toolTip = objectMapper.convertValue(response.getData(), new TypeReference<String>() {});
            }
    	} catch (RestException e) {
            LOG.warn(e.getMessage(), e);
		}
    	
		return toolTip;
    	
    }
	
	/**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#delRefundAccount(com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRemoveSVO)
     */
    @Override
    public RestResponse<?> nonCstRemoveRefundAccount(RefundAccountRemoveSVO svo) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/nonCstRemoveRefundAccount", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }
    
    @SuppressWarnings("unchecked")
	@Override
	public RestResponse<?> getSrList() throws RestException {
    	SrClsDto srClsList = new SrClsDto(); 
		try {
			RestResponse<List<SrClsDto>> response = 
                    ((ResponseEntity<RestResponse<List<SrClsDto>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getSrClsList", srClsList, RestResponse.class, restUtil.getHeader())).getBody();
            	return response;
            
        } catch(Exception e) {
            throw new RestException(e.getMessage());
        }

	}
    
    @SuppressWarnings("unchecked")
	@Override
	public RestResponse<?> getUsePssPnAmt(SavePointSummarySVO svo) throws RestException {
		try {
			RestResponse<List<SavePointSummaryRVO>> response = 
                    ((ResponseEntity<RestResponse<List<SavePointSummaryRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getUsePssPnAmt", svo, RestResponse.class, restUtil.getHeader())).getBody();
            	return response;
            
        } catch(Exception e) {
            throw new RestException(e.getMessage());
        }
	}

    @Override
    public RestResponse<List<BroadcastNotificationRVO>> getSpecialplanDetailList(BroadcastNotificationDetailSVO svo) throws RestException {
        try {
            RestResponse<List<BroadcastNotificationRVO>> response =
                    ((ResponseEntity<RestResponse<List<BroadcastNotificationRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl +"/broadcastNotification/getSelectSpecialplanDetailList", svo, RestResponse.class, restUtil.getHeader())).getBody();
//            ((ResponseEntity<RestResponse<List<BroadcastNotificationRVO>>>) restUtil.sendPOSTRestFul("http://www-l.kshop.co.kr:9012/display/api/broadcastNotification/getSelectSpecialplanDetailList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return response;

        } catch(Exception e) {
            throw new RestException(e.getMessage());
        }
    }

    @Override
    public PagingVO<MobilePhoneAddressRVO> selectCustomerAddressBookGroupList(MobilePhoneAddressSVO svo) throws RestException {
        try {
            RestResponse<?> rawResponse = ((ResponseEntity<RestResponse<?>>)
                    restUtil.sendPOSTRestFul( ordApiUrl + "/mypage/selectCustomerAddressBookGroupList",svo,RestResponse.class,restUtil.getHeader())).getBody();

            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            PagingVO<MobilePhoneAddressRVO> pagingRvo =
                    objectMapper.convertValue(rawResponse.getData(),
                            new TypeReference<PagingVO<MobilePhoneAddressRVO>>() {});

            return pagingRvo;

        } catch(Exception e) {
            throw new RestException(e.getMessage());
        }
    }

    @Override
    public RestResponse<?> upsertCustomerAddressBookGroup(List<MobilePhoneAddressSVO> svo) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/upsertCustomerAddressBookGroup", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }


    @Override
    public RestResponse<?> deleteCustomerAddressBookGroup(MobilePhoneAddressSVO svo) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/deleteCustomerAddressBookGroup", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    @Override
    public PagingVO<MobilePhoneAddressRVO> selectCustomerAddressBookDetailList(MobilePhoneAddressSVO svo) throws RestException {
        try {
            RestResponse<?> rawResponse = ((ResponseEntity<RestResponse<?>>)
                    restUtil.sendPOSTRestFul( ordApiUrl + "/mypage/selectCustomerAddressBookDetailList",svo,RestResponse.class,restUtil.getHeader())).getBody();

            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            PagingVO<MobilePhoneAddressRVO> pagingRvo =
                    objectMapper.convertValue(rawResponse.getData(),
                            new TypeReference<PagingVO<MobilePhoneAddressRVO>>() {});

            return pagingRvo;

        } catch(Exception e) {
            throw new RestException(e.getMessage());
        }
    }

    @Override
    public RestResponse<?> insertCustomerAddressBookDetail(List<MobilePhoneAddressSVO> svo) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/insertCustomerAddressBookDetail", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    @Override
    public RestResponse<?> updateCustomerAddressBookDetail(List<MobilePhoneAddressSVO> svoList) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/updateCustomerAddressBookDetail", svoList, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    @Override
    public RestResponse<?> deleteCustomerAddressBookDetail(List<MobilePhoneAddressSVO> svoList) throws RestException {
        try {
            @SuppressWarnings("unchecked")
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/deleteCustomerAddressBookDetail", svoList, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    @Override
    public RestResponse<?> provideGdasPoint(SavePointInfoSVO svo) throws RestException {
        try {
            RestResponse<?> restResponse =
                    ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/provideGdasPoint", svo, RestResponse.class, restUtil.getHeader())).getBody();
//            ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul("http://www-l.kshop.co.kr:9013/custord/api/mypage/provideGdasPoint", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }



}
