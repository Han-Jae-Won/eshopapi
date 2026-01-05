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

package com.kth.nkshop.emtc.dsp.api.controller;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.dsp.search.PopularKeywordSVO;
import com.kth.nkshop.emtc.domain.dsp.search.PopularProductRVO;
import com.kth.nkshop.emtc.domain.dsp.search.PopularProductSVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.search.AutoCompleteEntity;
import com.kth.nkshop.emtc.domain.dsp.search.AutoCompleteSVO;
import com.kth.nkshop.emtc.domain.dsp.search.BuzzniRecommendRVO;
import com.kth.nkshop.emtc.domain.dsp.search.KeywordListRVO;
import com.kth.nkshop.emtc.domain.dsp.search.PopularKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.search.ProductSearchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.ProductSearchSVO;
import com.kth.nkshop.emtc.domain.dsp.search.RecentKeywordDelRVO;
import com.kth.nkshop.emtc.domain.dsp.search.RecentKeywordSVO;
import com.kth.nkshop.emtc.domain.dsp.search.RecommendKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.search.RelationKeywordSVO;
import com.kth.nkshop.emtc.dsp.api.service.BuzzniSearchService;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@RequestMapping(value = "/api/buzzniSearch")
public class BuzzniSearchApiController extends DefaultAPIController {
    private static final Logger LOG = LoggerFactory.getLogger(BuzzniSearchApiController.class);

    @Autowired
    private MessageSource messageSource;
    
    @Autowired
    private BuzzniSearchService buzzniSearchService;
    
    @ApiOperation(value = "인기검색어", notes = "인기검색어조회")
	@RequestMapping(value = "/getPopularKeywordList", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "인기검색어") })
	@ResponseBody
	public RestResponse<PopularKeywordRVO> getPopularKeywordList(@RequestBody(required = false) PopularKeywordSVO popularKeywordSVO) throws RestException {
		if (popularKeywordSVO == null) {
			popularKeywordSVO = new PopularKeywordSVO(); // 기본값 생성
		}
		return buzzniSearchService.getPopularKeywordList(popularKeywordSVO);
	}
    
    @ApiOperation(value = "최근검색어목록", notes = "최근검색어목록조회")
	@RequestMapping(value = "/getRecentKeywordList", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "최근검색어목록") })
	@ResponseBody
    public RestResponse<KeywordListRVO> getRecentKeywordList(@Valid @RequestBody RecentKeywordSVO recentSvo) throws RestException {
    	return buzzniSearchService.getRecentKeywordList(recentSvo);
    }
    
    @ApiOperation(value = "추천키워드목록", notes = "추천키워드목록조회")
	@RequestMapping(value = "/getRecommendKeywordList", method = RequestMethod.GET)
    @ApiResponses({ @ApiResponse(code = 200, message = "추천키워드목록") })
	@ResponseBody
    public RestResponse<RecommendKeywordRVO> getRecommendKeywordList(@RequestParam(value = "deviceId", required = true) String deviceId) throws RestException{
    	return buzzniSearchService.getRecommendKeywordList(deviceId);
    }
    
    @ApiOperation(value = "연관검색어목록", notes = "연관검색어목록조회")
   	@RequestMapping(value = "/getRelationKeywordList", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
   	@ApiResponses({ @ApiResponse(code = 200, message = "연관검색어목록") })
   	@ResponseBody
    public RestResponse<KeywordListRVO> getRelationKeywordList(@Valid @RequestBody RelationKeywordSVO relationSVO) throws RestException{
    	return buzzniSearchService.getRelationKeywordList(relationSVO);
    }
    
    @ApiOperation(value = "자동완성검색어", notes = "자동완성검색어목록")
   	@RequestMapping(value = "/getAutoCompleteKeyword", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
   	@ApiResponses({ @ApiResponse(code = 200, message = "자동완성검색어") })
   	@ResponseBody
    public RestResponse<AutoCompleteEntity> getAutoCompleteKeyword(@Valid @RequestBody AutoCompleteSVO svo) throws RestException{
    	AutoCompleteEntity resultEntity = buzzniSearchService.getAutoCompleteKeyword(svo);
    	if(null != resultEntity) {
            return new RestResponse<>(resultEntity, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } 
    }
    
    @ApiOperation(value = "최근검색어목록삭제", notes = "최근검색어목록삭제")
   	@RequestMapping(value = "/recentKeywordDelete", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
   	@ApiResponses({ @ApiResponse(code = 200, message = "최근검색어목록삭제") })
   	@ResponseBody
    public RestResponse<RecentKeywordDelRVO> recentKeywordDelete(@Valid @RequestBody RecentKeywordSVO svo) throws RestException{
    	return buzzniSearchService.recentKeywordDelete(svo);
    }
    
    @ApiOperation(value = "상품검색", notes = "상품검색")
   	@RequestMapping(value = "/search", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
   	@ApiResponses({ @ApiResponse(code = 200, message = "상품검색") })
   	@ResponseBody
    public RestResponse<ProductSearchRVO> search(@Valid @RequestBody ProductSearchSVO svo) throws RestException{
    	ProductSearchRVO rvo = buzzniSearchService.search(svo);
    	
    	if(null != rvo) {
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "추천상품 리스트 조회", notes = "추천상품 리스트 조회")
   	@RequestMapping(value = "/getRecommendProductList", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
   	@ApiResponses({ @ApiResponse(code = 200, message = "추천상품 리스트 조회") })
   	@ResponseBody
    public RestResponse<BuzzniRecommendRVO> getRecommendProductList(@Valid @RequestBody ProductSearchSVO svo) throws RestException{
    	return buzzniSearchService.getRecommendProductList(svo);
    }

	@ApiOperation(value = "일자별 많이 조회된 상품 조회", notes = "일자별로 많이 조회된 상품을 조회")
	@RequestMapping(value = "/getPopularProductList", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public RestResponse<PopularProductRVO> getPopularProductList(@Valid @RequestBody PopularProductSVO svo) throws RestException {
		return buzzniSearchService.getPopularProductList(svo);
	}
}
