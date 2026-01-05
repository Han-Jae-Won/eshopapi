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

package com.kth.nkshop.emtc.dsp.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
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

import javax.servlet.http.HttpServletRequest;

public interface BuzzniSearchService {
	//인기검색어목록
	RestResponse<PopularKeywordRVO> getPopularKeywordList(PopularKeywordSVO popularKeywordSVO) throws RestException;
	//최근검색어목록
	RestResponse<KeywordListRVO> getRecentKeywordList(RecentKeywordSVO recentSvo) throws RestException;
	//추천키워드목록
	RestResponse<RecommendKeywordRVO> getRecommendKeywordList(String deviceId) throws RestException;
	//연관검색어목록
	RestResponse<KeywordListRVO> getRelationKeywordList(RelationKeywordSVO relationSVO) throws RestException;
	//자동완성검색어목록
	AutoCompleteEntity getAutoCompleteKeyword(AutoCompleteSVO svo) throws RestException;
	//최근검색어목록삭제
	RestResponse<RecentKeywordDelRVO> recentKeywordDelete(RecentKeywordSVO svo) throws RestException;
	//상품검색
	ProductSearchRVO search(ProductSearchSVO svo) throws RestException;
	//추천상품 리스트 조회
	RestResponse<BuzzniRecommendRVO> getRecommendProductList(ProductSearchSVO svo) throws RestException;
	//인기상품 리스트 조회
	RestResponse<PopularProductRVO> getPopularProductList(PopularProductSVO svo) throws RestException;
}
