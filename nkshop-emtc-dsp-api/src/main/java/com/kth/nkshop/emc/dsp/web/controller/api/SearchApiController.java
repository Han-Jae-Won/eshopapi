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

package com.kth.nkshop.emc.dsp.web.controller.api;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.tvapp.util.Constants;
import com.kth.nkshop.emc.dsp.web.service.BuzzniSearchService;
import com.kth.nkshop.emc.dsp.web.service.ProductService;
import com.kth.nkshop.emc.dsp.web.service.SearchService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.search.AutoCompleteEntity;
import com.kth.nkshop.emtc.domain.dsp.search.AutoCompleteSVO;
import com.kth.nkshop.emtc.domain.dsp.search.PopularKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.search.RecentKeywordDelRVO;
import com.kth.nkshop.emtc.domain.dsp.search.RecentKeywordSVO;
import com.kth.nkshop.emtc.domain.dsp.search.RecommendKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 3. 21.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 3. 21.    JoHyunChul        최초작성
 *      </pre>
 */

@Slf4j
@RestController("DspSearchApiController")
@RequestMapping(value = "/web/api/search")
@Api(value = "/web/search", description = "검색테스트")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
@RequiredArgsConstructor
public class SearchApiController extends DefaultAPIController {
	private static final Logger log = LoggerFactory.getLogger(SearchApiController.class);

    private final SearchService searchService;

    private final BuzzniSearchService buzzniSearchService;

    private final ProductService productService;

	private final MessageSource messageSource;
    /*
    @RequestMapping(value = "/initKeywordPage")
    @ResponseBody
    public Map<String, Object> initKeywordPage(@RequestParam(name = "recentKeyword") String recentKeyword) throws ViewException {
        Map<String, Object> resultMap = new HashMap<>();

        String[] recnetKeywordList = null;
        if(!StringUtils.isEmpty(recentKeyword)) {
            recnetKeywordList = recentKeyword.split(",");
        }
        resultMap.put("recentKeywordList", recnetKeywordList);
        List<String> popularKeywordList = searchService.getPopularKeywordList();
        resultMap.put("popularKeywordList", popularKeywordList);

        return resultMap;
    }
    */

	@ApiOperation(value = "검색페이지 자동완성",
			notes = "검색페이지 키인시 유사검색어 조회합니다.")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "요청성공", response = RestResponse.class),
	})
    @PostMapping(value = "/autoComplete")
    @ResponseBody
    public RestResponse<AutoCompleteEntity> getAutoCompleteKeyword(@RequestParam(name = "query") String query
            , @RequestParam(name = "deviceId", required = false) String deviceId
            , @RequestParam(name = "mainCategory", required = false) String mainCategory
            , @RequestParam(name = "category", required = false) String category
            , @RequestParam(name = "event", required = false) String event
            , @RequestParam(name = "srchSvcTp", required = false) String srchSvcTp, HttpServletRequest request) throws RestException {

        AutoCompleteSVO autoCompleteSVO = new AutoCompleteSVO();
        autoCompleteSVO.setQuery(query);
        autoCompleteSVO.setDeviceId(deviceId);
        if(Constants.TRUE.equals(mainCategory)){
            autoCompleteSVO.setMainCategory(true);
        }
        if(Constants.TRUE.equals(category)){
            autoCompleteSVO.setCategory(true);
        }
        if(Constants.TRUE.equals(event)){
            autoCompleteSVO.setEvent(true);
        }

        log.info("SearchApiController.getAutoCompleteKeyword autoCompleteSVO = {}", autoCompleteSVO.toString());
        AutoCompleteEntity entity = buzzniSearchService.getAutoCompleteKeyword(autoCompleteSVO);

		return new RestResponse<>(entity, HttpStatus.OK, messageSource);
    }
    
    @RequestMapping(value = "/search")
    @ResponseBody
    public SearchRVO search(@RequestBody SearchSVO svo) throws RestException {
        return searchService.search(svo);
    }
    
    /*KSHOPSR-15359 버즈니 검색API 최근검색어목록삭제*/
    @RequestMapping(value = "/recentKeywordDelete")
    @ResponseBody
    public RestResponse<RecentKeywordDelRVO> recentKeywordDelete(@RequestParam(name = "query") String query, @RequestParam(name = "deviceId") String deviceId) {
    	RecentKeywordSVO svo = new RecentKeywordSVO();
    	svo.setQuery(query);
    	svo.setDeviceId(deviceId);
    	return buzzniSearchService.recentKeywordDelete(svo);
    }

    /*KSHOPSR-15359 버즈니 검색API 인기검색어(EC)*/
    @RequestMapping(value = "/popularKeyword")
    @ResponseBody
    public RestResponse<PopularKeywordRVO> getPopularKeywordRVO() throws RestException{
    	return buzzniSearchService.getPopularKeywordList();
    }
    
    /*KSHOPSR-15359 버즈니 검색API 오늘의키워드(EC)*/
    @RequestMapping(value = "/recommendKeywordList")
    @ResponseBody
    public RestResponse<RecommendKeywordRVO> getRecommendKeywordList(@RequestParam(name = "deviceId") String deviceId) throws RestException{
    	return buzzniSearchService.getRecommendKeywordList(deviceId);
    }
}
