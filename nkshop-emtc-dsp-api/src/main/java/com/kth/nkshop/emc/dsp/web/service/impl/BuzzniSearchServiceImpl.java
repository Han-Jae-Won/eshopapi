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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.dsp.web.service.BuzzniSearchService;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import java.io.IOException;


@Service("DspBuzzniSearchServiceImpl")
public class BuzzniSearchServiceImpl implements BuzzniSearchService {
    private static final Logger LOG = LoggerFactory.getLogger(BuzzniSearchServiceImpl.class);

    @Autowired
    private RestUtil restUtil;

    @Autowired
    private ObjectMapper objectMapper;
    
    @Value("${api.dsp.url}")
    private String dspApiUrl;

	@Value("${dsp.category.giftshow.root.ctgrCdId}")
	private String giftshowRootCtgrCdId;

    //최근검색어목록
    @SuppressWarnings("unchecked")
	@Override
	public RestResponse<KeywordListRVO> getRecentKeywordList(RecentKeywordSVO recentSvo) {
		RestResponse<KeywordListRVO> response = null;
		
		try {
			response = (RestResponse<KeywordListRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/buzzniSearch/getRecentKeywordList", recentSvo, RestResponse.class).getBody();
		} catch (IOException | ResourceAccessException e) {
			LOG.error("오류", e);
		} catch (Exception e) {
			LOG.error("오류", e);
		}
		
		return response;
	}
    
    //자동완성검색어목록
	@SuppressWarnings("unchecked")
	@Override
	public AutoCompleteEntity getAutoCompleteKeyword(AutoCompleteSVO svo) {
		AutoCompleteEntity entity = new AutoCompleteEntity();
		entity.setQuery(svo.getQuery());
		try {
			RestResponse<AutoCompleteEntity> response = (RestResponse<AutoCompleteEntity>) restUtil.sendPOSTRestFul(dspApiUrl + "/buzzniSearch/getAutoCompleteKeyword", svo, RestResponse.class).getBody();
			entity = objectMapper.convertValue(response.getData(), AutoCompleteEntity.class);
		} catch (IOException | ResourceAccessException e) {
			LOG.error("오류", e);
		} catch (Exception e) {
			LOG.error("오류", e);
		}

		// 알파쇼핑, 기프티쇼 카테고리 구분
		if(entity.getCategoryGroupList() != null){
			entity.getCategoryGroupList().forEach(category -> {
				if (category == null) return;

				final String codesRaw = category.getCodes();
				if (codesRaw == null || codesRaw.isEmpty()) {
					return;
				}

				String[] codesArray = category.getCodes().split(":");
				if(codesArray.length == 0) return;

				int lastIndex = codesArray.length - 1;
				if (codesArray[0].equals(giftshowRootCtgrCdId)) {
					category.setDmTpCd(CodeConstants.DM_TP_CD_20);
				} else {
					category.setDmTpCd(CodeConstants.DM_TP_CD_10);
				}
				category.setCtgrCdId(codesArray[lastIndex]);
				category.setUpperCtgrCdId(lastIndex > 0 ? codesArray[lastIndex - 1] : null);

				String updatedName = category.getNames().replace(":", " > ");
				category.setNames(updatedName);
			});
		}

		return entity;
	}
	
	//연관검색어목록
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<KeywordListRVO> getRelationKeywordList(RelationKeywordSVO relationSVO) {
		RestResponse<KeywordListRVO> response = null;
		
		try {
			response = (RestResponse<KeywordListRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/buzzniSearch/getRelationKeywordList", relationSVO, RestResponse.class).getBody();
		} catch (IOException | ResourceAccessException e) {
			LOG.error("오류", e);
		} catch (Exception e) {
			LOG.error("오류", e);
		}
		
		return response;
	}
	
	//인기검색어목록
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<PopularKeywordRVO> getPopularKeywordList() {
		RestResponse<PopularKeywordRVO> response = null;
		PopularKeywordSVO popularKeywordSVO = new PopularKeywordSVO();

		try {
			response = (RestResponse<PopularKeywordRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/buzzniSearch/getPopularKeywordList", popularKeywordSVO, RestResponse.class).getBody();
		} catch (IOException | ResourceAccessException e) {
			LOG.error("오류", e);
		} catch (Exception e) {
			LOG.error("오류", e);
		}
		
		return response;
	}
	
	//추천검색어목록
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<RecommendKeywordRVO> getRecommendKeywordList(String deviceId) {
		RestResponse<RecommendKeywordRVO> response = null;
		
		try {
			response = (RestResponse<RecommendKeywordRVO>) restUtil.sendGETRestFul(dspApiUrl + "/buzzniSearch/getRecommendKeywordList?deviceId="+deviceId, RestResponse.class).getBody();
		} catch (IOException | ResourceAccessException e) {
			LOG.error("오류", e);
		} catch (Exception e) {
			LOG.error("오류", e);
		}
		
		return response;
	}
	
	//최근검색어목록삭제
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<RecentKeywordDelRVO> recentKeywordDelete(RecentKeywordSVO svo) {
		RestResponse<RecentKeywordDelRVO> response = null;
		
		try {
			response = (RestResponse<RecentKeywordDelRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/buzzniSearch/recentKeywordDelete", svo, RecentKeywordDelRVO.class).getBody();
		} catch (IOException | ResourceAccessException e) {
			LOG.error("오류", e);
		} catch (Exception e) {
			LOG.error("오류", e);
		}
		
		return response;
	}
	
	//상품검색
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<ProductSearchRVO> search(ProductSearchSVO svo) {
		RestResponse<ProductSearchRVO> response = null;
		LOG.info("buzzni search svo"+svo);
		try {
			response = (RestResponse<ProductSearchRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/buzzniSearch/search", svo, RestResponse.class).getBody();
		} catch (IOException | ResourceAccessException e) {
			LOG.error("오류", e);
		} catch (Exception e) {
			LOG.error("오류", e);
		}
		
		return response;
	}

	// 버즈니 추천상품
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<BuzzniRecommendRVO> getBuzzniRecommendProductList(ProductSearchSVO svo) {
		RestResponse<BuzzniRecommendRVO> response = null;

		try {
			response = (RestResponse<BuzzniRecommendRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/buzzniSearch/getRecommendProductList", svo, RestResponse.class).getBody();
		} catch (IOException e) {
			LOG.error("buzzni getRecommendProductList IOException - Request: pid={}, deviceId={}, limit={}, type={}, userId={}",
					svo.getPid(), svo.getDeviceId(), svo.getLimit(), svo.getType(), svo.getUserId());
		} catch (ResourceAccessException e) {
			LOG.error("buzzni getRecommendProductList ResourceAccessException (타임아웃/네트워크 오류) - Request: pid={}, deviceId={}, limit={}, type={}, userId={}",
					svo.getPid(), svo.getDeviceId(), svo.getLimit(), svo.getType(), svo.getUserId());
		} catch (Exception e) {
			LOG.error("buzzni getRecommendProductList Exception (422 에러 포함) - Request: pid={}, deviceId={}, limit={}, type={}, userId={}, gradeExpoMmrClsfCd={}, Error: {}",
					svo.getPid(), svo.getDeviceId(), svo.getLimit(), svo.getType(), svo.getUserId(), svo.getGradeExpoMmrClsfCd(), e.getMessage());
		}

		return response;
	}

	//날짜별인기검색어목록
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<PopularKeywordRVO> getPopularKeywordListByDate(String datetime) {
		RestResponse<PopularKeywordRVO> response = null;
		PopularKeywordSVO popularKeywordSVO = new PopularKeywordSVO();
		popularKeywordSVO.setDatetime(datetime);
		LOG.info("getPopularKeywordList dspApiUrl::::::::::::::::::::::::" + dspApiUrl);
		try {
			response = (RestResponse<PopularKeywordRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/buzzniSearch/getPopularKeywordList", popularKeywordSVO, RestResponse.class).getBody();
		} catch (IOException | ResourceAccessException e) {
			LOG.error("오류", e);
		} catch (Exception e) {
			LOG.error("오류", e);
		}

		return response;
	}

	//버즈니 인기상품
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<PopularProductRVO> getBuzzniPopularProductList(PopularProductSVO svo) {
		RestResponse<PopularProductRVO> response = null;
		LOG.info("getPopularProductList dspApiUrl::::::::::::::::::::::::" + dspApiUrl);
		try {
			response = (RestResponse<PopularProductRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/buzzniSearch/getPopularProductList", svo, RestResponse.class).getBody();
		} catch (IOException | ResourceAccessException e) {
			LOG.error("오류", e);
		} catch (Exception e) {
			LOG.error("오류", e);
		}

		return response;
	}
}
