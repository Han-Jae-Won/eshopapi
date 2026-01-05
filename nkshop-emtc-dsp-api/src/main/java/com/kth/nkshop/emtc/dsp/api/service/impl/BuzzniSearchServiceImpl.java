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

package com.kth.nkshop.emtc.dsp.api.service.impl;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.search.AutoCompleteEntity;
import com.kth.nkshop.emtc.domain.dsp.search.AutoCompleteSVO;
import com.kth.nkshop.emtc.domain.dsp.search.BuzzniRecommendRVO;
import com.kth.nkshop.emtc.domain.dsp.search.KeywordListRVO;
import com.kth.nkshop.emtc.domain.dsp.search.PopularKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.search.PopularKeywordSVO;
import com.kth.nkshop.emtc.domain.dsp.search.PopularProductRVO;
import com.kth.nkshop.emtc.domain.dsp.search.PopularProductSVO;
import com.kth.nkshop.emtc.domain.dsp.search.ProductSearchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.ProductSearchSVO;
import com.kth.nkshop.emtc.domain.dsp.search.RecentKeywordDelRVO;
import com.kth.nkshop.emtc.domain.dsp.search.RecentKeywordSVO;
import com.kth.nkshop.emtc.domain.dsp.search.RecommendKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.search.RelationKeywordSVO;
import com.kth.nkshop.emtc.domain.dsp.search.SpecialKeywordEntity;
import com.kth.nkshop.emtc.dsp.api.service.BuzzniSearchService;
import com.kth.nkshop.emtc.dsp.api.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import java.io.IOException;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class BuzzniSearchServiceImpl implements BuzzniSearchService {
    private static final Logger LOG = LoggerFactory.getLogger(BuzzniSearchServiceImpl.class);
    
    @Value("${emtc.gateway.url}")
    private String emtcGWUrl;
    
    private final RestUtil restUtil;
    
	private final ObjectMapper objectMapper;

	private final ProductService productService;

    @SuppressWarnings("unchecked")
	@Override
	public RestResponse<PopularKeywordRVO> getPopularKeywordList(PopularKeywordSVO popularKeywordSVO) throws RestException {
    	LOG.info("buzzni getPopularKeywordList::::::::::::::::::::");
		RestResponse<PopularKeywordRVO> restResponse = null;
		try {
			LOG.info("buzzni emtcGWUrl : " + emtcGWUrl);
			restResponse = (RestResponse<PopularKeywordRVO>) restUtil.sendPOSTRestFul(emtcGWUrl + "/buzzni/getPopularKeywordList", popularKeywordSVO, RestResponse.class).getBody();
			LOG.info("Buzzni api getPopularKeywordList : {}", restResponse.getData());
		} catch (IOException | ResourceAccessException e) {
			LOG.error("버즈니 인기검색어목록 API 오류", e);
		} catch (Exception e) {
			LOG.error("버즈니 인기검색어목록 API 오류", e);
		}
		
		return restResponse;
	}
    
    @SuppressWarnings("unchecked")
	@Override
	public RestResponse<KeywordListRVO> getRecentKeywordList(RecentKeywordSVO recentSvo) throws RestException{
    	LOG.info("buzzni getRecentKeywordList::::::::::::::::::::");
    	RestResponse<KeywordListRVO> restResponse = null;
		
		try {
			LOG.info("buzzni emtcGWUrl : " + emtcGWUrl);
			restResponse = (RestResponse<KeywordListRVO>) restUtil.sendPOSTRestFul(emtcGWUrl + "/buzzni/getRecentKeywordList", recentSvo, RestResponse.class).getBody();
			LOG.info("Buzzni api getRecentKeywordList : {}", restResponse.getData());
		} catch (IOException | ResourceAccessException e) {
			LOG.error("버즈니 최근검색어목록 API 오류", e);
		} catch (Exception e) {
			LOG.error("버즈니 최근검색어목록 API 오류", e);
		}
		
		return restResponse;
	}
    
    @SuppressWarnings("unchecked")
	@Override
	public RestResponse<RecommendKeywordRVO> getRecommendKeywordList(String deviceId) throws RestException {
    	LOG.info("buzzni getRecommendKeywordList::::::::::::::::::::");
		RestResponse<RecommendKeywordRVO> restResponse = null;
		
		try {
			LOG.info("buzzni emtcGWUrl : " + emtcGWUrl);
			restResponse = (RestResponse<RecommendKeywordRVO>) restUtil.sendPOSTRestFul(emtcGWUrl + "/buzzni/getRecommendKeywordList", deviceId, RestResponse.class).getBody();
			LOG.info("Buzzni api getRecommendKeywordList : {}", restResponse.getData());
		} catch (IOException | ResourceAccessException e) {
			LOG.error("버즈니 추천검색어목록 API 오류", e);
		} catch (Exception e) {
			LOG.error("버즈니 추천검색어목록 API 오류", e);
		}
		
		return restResponse;
	}
    
    @SuppressWarnings("unchecked")
	@Override
	public RestResponse<KeywordListRVO> getRelationKeywordList(RelationKeywordSVO relationSVO) throws RestException {
    	LOG.info("buzzni getRelationKeywordList::::::::::::::::::::", relationSVO.getQuery());
    	RestResponse<KeywordListRVO> restResponse = null;
		relationSVO.setQuery(relationSVO.getQuery().replace(",", " "));
		
		try {
			LOG.info("buzzni emtcGWUrl : " + emtcGWUrl);
			restResponse = (RestResponse<KeywordListRVO>) restUtil.sendPOSTRestFul(emtcGWUrl + "/buzzni/getRelationKeywordList", relationSVO, RestResponse.class).getBody();
			LOG.info("Buzzni api getRelationKeywordList : {}", restResponse.getData());
		} catch (IOException | ResourceAccessException e) {
			LOG.error("버즈니 연관검색어목록 API 오류", e);
		} catch (Exception e) {
			LOG.error("버즈니 연관검색어목록 API 오류", e);
		}
		
		return restResponse;
	}
    
    @SuppressWarnings("unchecked")
	@Override
	public AutoCompleteEntity getAutoCompleteKeyword(AutoCompleteSVO svo) throws RestException {
    	LOG.info("buzzni getAutoCompleteKeyword::::::::::::::::::::");
    	AutoCompleteEntity rvo = new AutoCompleteEntity();
		
		try {
			LOG.info("buzzni emtcGWUrl : " + emtcGWUrl);
			RestResponse<AutoCompleteEntity> restResponse = (RestResponse<AutoCompleteEntity>) restUtil.sendPOSTRestFul(emtcGWUrl + "/buzzni/getAutoCompleteKeyword", svo, RestResponse.class).getBody();
			LOG.info("Buzzni api getAutoCompleteKeyword : {}", restResponse.getData());
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				rvo = objectMapper.convertValue(restResponse.getData(), AutoCompleteEntity.class);
				rvo.setCategoryList(new ArrayList<String>());
				rvo.setSpecialList(new ArrayList<SpecialKeywordEntity>());
			}
		} catch (IOException | ResourceAccessException e) {
			LOG.error("버즈니 자동완성검색어목록  API 오류", e);
		} catch (Exception e) {
			LOG.error("버즈니 자동완성검색어목록 API 오류", e);
		}
		
		return rvo;
	}
    
    @SuppressWarnings("unchecked")
	@Override
	public RestResponse<RecentKeywordDelRVO> recentKeywordDelete(RecentKeywordSVO svo) throws RestException {
    	LOG.info("buzzni recentKeywordDelete::::::::::::::::::::");
    	RestResponse<RecentKeywordDelRVO> restResponse = null;
		
		try {
			LOG.info("buzzni emtcGWUrl : " + emtcGWUrl);
			restResponse =  (RestResponse<RecentKeywordDelRVO>) restUtil.sendPOSTRestFul(emtcGWUrl + "/buzzni/recentKeywordDelete", svo, RecentKeywordDelRVO.class).getBody();
			LOG.info("Buzzni api recentKeywordDelete : {}", restResponse);
		} catch (IOException | ResourceAccessException e) {
			LOG.error("버즈니 최근검색어목록삭제  API 오류", e);
		} catch (Exception e) {
			LOG.error("버즈니 최근검색어목록삭제 API 오류", e);
		}
		
		return restResponse;
	}

    @SuppressWarnings("unchecked")
	@Override
	public ProductSearchRVO search(ProductSearchSVO svo) throws RestException {
    	LOG.info("buzzni search::::::::::::::::::::"+svo);
		RestResponse<ProductSearchRVO> restResponse = null;
		ProductSearchRVO productSearchRVO = new ProductSearchRVO();
		
		try {
			LOG.info("buzzni emtcGWUrl : " + emtcGWUrl);
			restResponse = (RestResponse<ProductSearchRVO>) restUtil.sendPOSTRestFul(emtcGWUrl + "/buzzni/search", svo, RestResponse.class).getBody();
			productSearchRVO = objectMapper.convertValue(restResponse.getData(), ProductSearchRVO.class);
			LOG.info("Buzzni api search : {}", restResponse.getData());
		} catch (IOException | ResourceAccessException e) {
			LOG.error("버즈니 상품검색 API 오류", e);
		} catch (Exception e) {
			LOG.error("버즈니 상품검색 API 오류", e);
		}
		
		return productSearchRVO;
	}
    
    @SuppressWarnings("unchecked")
	@Override
	public RestResponse<BuzzniRecommendRVO> getRecommendProductList(ProductSearchSVO svo) throws RestException {
    	LOG.debug("buzzni getRecommendProductList::::::::::::::::::::"+svo);
    	
		RestResponse<BuzzniRecommendRVO> restResponse = null;
		try {
			LOG.info("buzzni getRecommendProductList emtcGWUrl : " + emtcGWUrl);
			restResponse = (RestResponse<BuzzniRecommendRVO>) restUtil.sendPOSTRestFul(emtcGWUrl + "/buzzni/getRecommendProductList", svo, RestResponse.class).getBody();
			LOG.info("Buzzni getRecommendProductList data : {}", restResponse.getData());
		} catch (IOException | ResourceAccessException e) {
			LOG.error("버즈니 추천상품 리스트 조회  API 오류", e);
		} catch (Exception e) {
			LOG.error("버즈니 추천상품 리스트 조회 API 오류", e);
		}
		
		return restResponse;
	}

	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<PopularProductRVO> getPopularProductList(PopularProductSVO svo) throws RestException {
		LOG.info("buzzni getPopularProductList::::::::::::::::::::"+svo);

		RestResponse<PopularProductRVO> restResponse = null;
		try {
			LOG.info("buzzni getPopularProductList emtcGWUrl : " + emtcGWUrl);
			restResponse = (RestResponse<PopularProductRVO>) restUtil.sendPOSTRestFul(emtcGWUrl + "/buzzni/getPopularProductList", svo, RestResponse.class).getBody();
			LOG.info("Buzzni getPopularProductList data : {}", restResponse.getData());
		} catch (IOException | ResourceAccessException e) {
			LOG.error("버즈니 인기상품 리스트 조회 API 오류", e);
		} catch (Exception e) {
			LOG.error("버즈니 인기상품 리스트 조회 API 오류", e);
		}

		return restResponse;
	}

}
