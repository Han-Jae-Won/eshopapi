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

import java.util.List;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.search.AutoCompleteEntity;
import com.kth.nkshop.emtc.domain.dsp.search.AutoCompleteSVO;
import com.kth.nkshop.emtc.domain.dsp.search.PersonKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.search.PersonKeywordSVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchEventRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchPromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchSVO;
import com.kth.nkshop.emtc.domain.dsp.search.SpecialKeywordEntity;
import com.kth.nkshop.emtc.domain.dsp.search.TrendKeywordRVO;
import com.kth.nkshop.emtc.dsp.api.service.SearchService;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명]
 *
 * @author JoHyunChul
 * @since 2019. 3. 13.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 3. 13.    JoHyunChul        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/api/search")
public class SearchApiController extends DefaultAPIController {
    private static final Logger LOG = LoggerFactory.getLogger(SearchApiController.class);

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private SearchService searchService;

    @ApiOperation(value = "검색", notes = "통합검색")
    @RequestMapping(value = "/search", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "검색")
    })
    @ResponseBody
    public RestResponse<SearchRVO> search(@Valid @RequestBody SearchSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);

        SearchRVO rvo = searchService.search(svo);

        if(null != rvo) {
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }

    @ApiOperation(value = "기획전 검색", notes = "기획전")
    @RequestMapping(value = "/promo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "검색 기획전")
    })
    @ResponseBody
    public RestResponse<List<SearchPromotionRVO>> searchPromotion(@Valid @RequestBody SearchSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        RestResponse<List<SearchPromotionRVO>> restResponse = new RestResponse<>();
        List<SearchPromotionRVO> result   = searchService.searchPromotion(svo);

        if (StringUtils.isEmpty(result)){
            restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        } else {
            restResponse.setData(result);
            restResponse.setResult(HttpStatus.OK, messageSource);
        }

        return restResponse;
    }

    @ApiOperation(value = "이벤트 검색", notes = "이벤트")
    @RequestMapping(value = "/event", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "검색 이벤트")
    })
    @ResponseBody
    public RestResponse<List<SearchEventRVO>> searchEvent(@Valid @RequestBody SearchSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        RestResponse<List<SearchEventRVO>> restResponse = new RestResponse<>();
        List<SearchEventRVO> result   = searchService.searchEvent(svo);

        if (StringUtils.isEmpty(result)){
            restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        } else {
            restResponse.setData(result);
            restResponse.setResult(HttpStatus.OK, messageSource);
        }

        return restResponse;
    }

    @ApiOperation(value = "급상승검색어", notes = "급상승검색어 조회")
    @RequestMapping(value = "/trendKeyword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "급상승검색어")
    })
    @ResponseBody
    public RestResponse<List<TrendKeywordRVO>> getTrendKeywordList() throws RestException {

        List<TrendKeywordRVO> rvoList = searchService.getTrendKeywordList();
        if(null != rvoList && rvoList.size() > 0) {
            return new RestResponse<>(rvoList, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "연령별성별Hot키워드", notes = "연령별성별Hot키워드 조회")
    @RequestMapping(value = "/personKeyword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
    	@ApiResponse(code = 200, message = "연령별성별Hot키워드")
    })
    @ResponseBody
    public RestResponse<List<PersonKeywordRVO>> getPersonKeywordList(@Valid @RequestBody PersonKeywordSVO svo) throws RestException {
    	
    	List<PersonKeywordRVO> rvoList = searchService.getPersonKeywordList(svo);
    	if(null != rvoList && rvoList.size() > 0) {
    		return new RestResponse<>(rvoList, HttpStatus.OK, messageSource);
    	} else {
    		return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    	}
    }
    
    @ApiOperation(value = "추천키워드상품ID", notes = "추천키워드상품ID 조회")
    @RequestMapping(value = "/recommendKeywordGoods", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
    	@ApiResponse(code = 200, message = "추천키워드상품ID")
    })
    @ResponseBody
    public RestResponse<List<String>> recommendKeywordGoodsList(@Valid @RequestBody SearchSVO svo) throws RestException {
    	
    	List<String> rvoList = searchService.getRecommendKeywordGoodsList(svo);
    	if(null != rvoList && rvoList.size() > 0) {
    		return new RestResponse<>(rvoList, HttpStatus.OK, messageSource);
    	} else {
    		return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    	}
    }
    
    @ApiOperation(value = "자동완성", notes = "자동완성어 조회")
    @RequestMapping(value = "/autoCompleteKeyword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "자동완성")
    })
    @ResponseBody
    public RestResponse<AutoCompleteEntity> autoCompleteKeyword(@RequestBody String query) throws RestException {

        AutoCompleteEntity resultEntity = searchService.getAutoCompleteKeyword(query);
        if(null != resultEntity) {
            return new RestResponse<>(resultEntity, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    //autoCompleteKeywordSpecialPlan
    @ApiOperation(value = "자동완성", notes = "자동완성어 조회 기획전")
    @RequestMapping(value = "/autoCompleteKeywordSpecialPlan", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "자동완성")
    })
    @ResponseBody
    public RestResponse<List<SpecialKeywordEntity>> autoCompleteKeywordSpecialPlan(@Valid @RequestBody AutoCompleteSVO svo) throws RestException {

    	List<SpecialKeywordEntity> specialList = searchService.getAutoCompleteKeywordSpecialPlan(svo);
        if(null != specialList) {
            return new RestResponse<>(specialList, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "검색바 문구", notes = "검색바 문구 조회")
    @RequestMapping(value = "/searchBarText", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "검색바 문구")
    })
    @ResponseBody
    public RestResponse<SearchRVO> searchBarText() throws RestException {

        SearchRVO rvo = searchService.searchBarText();

        if(null != rvo) {
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
}
