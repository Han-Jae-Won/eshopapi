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

package com.kth.nkshop.emc.dsp.web.service;

import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.search.AutoCompleteEntity;
import com.kth.nkshop.emtc.domain.dsp.search.AutoCompleteSVO;
import com.kth.nkshop.emtc.domain.dsp.search.BuzzniRecommendRVO;
import com.kth.nkshop.emtc.domain.dsp.search.KeywordListRVO;
import com.kth.nkshop.emtc.domain.dsp.search.PopularKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.search.PopularProductRVO;
import com.kth.nkshop.emtc.domain.dsp.search.PopularProductSVO;
import com.kth.nkshop.emtc.domain.dsp.search.ProductSearchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.ProductSearchSVO;
import com.kth.nkshop.emtc.domain.dsp.search.RecentKeywordDelRVO;
import com.kth.nkshop.emtc.domain.dsp.search.RecentKeywordSVO;
import com.kth.nkshop.emtc.domain.dsp.search.RecommendKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.search.RelationKeywordSVO;

public interface BuzzniSearchService {
   //상품검색
   RestResponse<ProductSearchRVO> search(ProductSearchSVO svo);	
   //최근검색어
   RestResponse<KeywordListRVO> getRecentKeywordList(RecentKeywordSVO recentSvo);
   //검색어자동완성
   AutoCompleteEntity getAutoCompleteKeyword(AutoCompleteSVO svo);
   //연관검색어목록
   RestResponse<KeywordListRVO> getRelationKeywordList(RelationKeywordSVO relationSVO);
   //인기검색어목록
   RestResponse<PopularKeywordRVO> getPopularKeywordList();
   //추천키워드목록
   RestResponse<RecommendKeywordRVO> getRecommendKeywordList(String deviceId);
   //최근검색어목록삭제
   RestResponse<RecentKeywordDelRVO> recentKeywordDelete(RecentKeywordSVO svo);
   //추천상품목록
   RestResponse<BuzzniRecommendRVO> getBuzzniRecommendProductList (ProductSearchSVO svo);
   //날짜별인기검색어목록
   RestResponse<PopularKeywordRVO> getPopularKeywordListByDate(String datetime);
   //인기상품목록
   RestResponse<PopularProductRVO> getBuzzniPopularProductList (PopularProductSVO svo);
}
