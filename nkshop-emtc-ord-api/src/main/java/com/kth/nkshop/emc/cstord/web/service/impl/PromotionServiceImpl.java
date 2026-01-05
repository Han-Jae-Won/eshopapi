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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.auth.JwtConfig;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.JwtUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.service.PromotionService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.ProvidePointNewSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionListResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.BasketPromotionTargetSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideMultiCouponSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvidePointSVO;

/**
 * [class 설명] 
 *
 * @author yhmoon76
 * @since 2019.03.04
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.04    yhmoon76        최초작성
 *      </pre>
 */
@Service("OrdPromotionServiceImpl")
public class PromotionServiceImpl implements PromotionService {

    @Autowired
    private MessageSource messageSource;
    
    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.dsp.url}")
    private String dspApiUrl;
    
    /** 전시 API URL */
    @Value("${api.custord.url}")
    private String custordApiUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    JwtConfig jwtConfig = null;

    private static final Logger LOG = LoggerFactory.getLogger(PromotionServiceImpl.class);

    @Override
    public PromotionResponse getPromotion(PromotionTargetSVO svo) throws RestException {
        PromotionResponse promotionResponse = null;
        try {
            RestResponse<PromotionResponse> restResponse = (RestResponse<PromotionResponse>) restUtil.sendPOSTRestFul(dspApiUrl + "/promotion/getPromotion", svo, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                promotionResponse = objectMapper.convertValue(restResponse.getData(), PromotionResponse.class);
            }
            
        }catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        }catch (Exception e){
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return promotionResponse;
    }
    
    @Override
    public PromotionResponse getPromotionForBasket(PromotionTargetSVO svo) throws RestException {
        PromotionResponse promotionResponse = null;
        try {
            RestResponse<PromotionResponse> restResponse = (RestResponse<PromotionResponse>) restUtil.sendPOSTRestFul(dspApiUrl + "/promotion/getPromotionForBasket", svo, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                promotionResponse = objectMapper.convertValue(restResponse.getData(), PromotionResponse.class);
            }
            
        }catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        }catch (Exception e){
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return promotionResponse;
    }
    
    @Override
    public BasketPromotionListResponse getSimplePromotionForBasket(BasketPromotionTargetSVO svo) throws RestException {
    	BasketPromotionListResponse promotionResponse = null;
        try {
            RestResponse<PromotionResponse> restResponse = (RestResponse<PromotionResponse>) restUtil.sendPOSTRestFul(dspApiUrl + "/promotion/getSimplePromotionForBasket", svo, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                promotionResponse = objectMapper.convertValue(restResponse.getData(), BasketPromotionListResponse.class);
            }
            
        }catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        }catch (Exception e){
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return promotionResponse;
    }
    
    @Override
    public RestResponse<?> provideCoupon(ProvideCouponSVO svo) throws RestException {
        RestResponse<?> restResp = null;

        CommonUtil.setSystemId(svo);

        try {
            restResp = (RestResponse<?>) restUtil
                    .sendPOSTRestFul(custordApiUrl + "/promotion/provideCoupon", svo, RestResponse.class, restUtil.getHeader())
                    .getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return restResp;
    }

    /**
     * 복수 쿠폰 지급하는 API
     * @author Andrew Kim
     * @sincd 2021.06.24
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<?> provideCoupons(ProvideMultiCouponSVO svo) throws RestException {
        RestResponse<?> restResp = null;

        CommonUtil.setSystemId(svo);

        try {
            restResp = (RestResponse<?>) restUtil.sendPOSTRestFul(custordApiUrl + "/promotion/provideCoupons", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch(Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return restResp;
    }

    @Override
    public RestResponse<?> providePoint(ProvidePointNewSVO svo) throws RestException {
        RestResponse<?> restResp = new RestResponse();
        String cstId = "";

        // 1. access token 유효성 체크
        try {
            cstId = jwtUtil.getUserId(svo.getNkat());
        } catch(Exception e) {
            LOG.error(e.getMessage(), e);
        }

        // 2. access token 유효하지 않은 경우 refresh token 으로 access token 생성
        try {
            if(StringUtil.isEmpty(cstId)) {
                svo.setNkat(jwtUtil.makeAccessToken(svo.getNkrt(), ""));
                cstId = jwtUtil.getUserId(svo.getNkat());
            }
        } catch(Exception e) {
            LOG.error(e.getMessage(), e);
        }

        // 3. 인증 결과 확인 후  적립금 지급 요청
        try {
            if(StringUtil.isEmpty(svo.getNkat()) || StringUtil.isEmpty(cstId)) {
                LOG.error("providePoint custId : {},  nkat : {},  nkrt : {}", cstId, svo.getNkat(), svo.getNkrt());

                restResp.setResultCode("403");
                restResp.setResultMessage("인증 오류입니다.");
                return restResp;
            }

            CommonUtil.setSystemId(svo);

            ProvidePointSVO providePointSVO = new ProvidePointSVO();
            providePointSVO.setIseCstId(cstId);
            providePointSVO.setIntgEventId(svo.getIntgEventId());
            providePointSVO.setInstprId(svo.getInstprId());
            providePointSVO.setMdfprId(svo.getMdfprId());

            restResp = (RestResponse<?>) restUtil
                    .sendPOSTRestFul(custordApiUrl + "/promotion/providePoint", providePointSVO, RestResponse.class, restUtil.getHeader())
                    .getBody();
        } catch (Exception e) {
            LOG.error(e.getMessage(), e);
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }

        return restResp;
    }
    
    /**
     * 고객등급 쿠폰 자동 다운로드
     */
    @Override
    public RestResponse<?> provideGradeCoupon(ProvideCouponSVO svo) throws RestException {
        RestResponse<?> restResp = null;

        CommonUtil.setSystemId(svo);

        try {
            restResp = (RestResponse<?>) restUtil.sendPOSTRestFul(custordApiUrl + "/promotion/provideGradeCoupon", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch(Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return restResp;
    }
}
