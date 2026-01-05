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

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.board.FaqListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.search.*;

import java.util.List;

/**
 * [class 설명]
 *
 * @author JoHyunChul
 * @since 2019. 3. 20.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 * 수정일             수정자           수정내용
 * -------------    ---------      ------------
 * 2019. 3. 20.     JoHyunChul     최초작성
 * 2021. 8. 13      boseong.hwang  검색고도화3차 수정
 *      </pre>
 */

public interface SearchService {
	
	/**
	 * 급상승검색어 리스트
	 * @return
	 * @throws ViewException
	 */
    List<TrendKeywordRVO> getTrendKeywordList();
    
    /**
     * 연령별성별Hot검색어 리스트
     * @param svo
     * @return
     * @throws ViewException
     */
    List<PersonKeywordRVO> getPersonKeywordList(PersonKeywordSVO svo);
    
    /**
     * 검색어 자동완성
     * @param query
     * @return
     */
    AutoCompleteEntity getAutoCompleteKeyword(String query);
    
    /**
     * 검색어 자동완성 기획전
     * @param query
     * @param mda
     * @return
     */
    List<SpecialKeywordEntity> getAutoCompleteKeywordSpecialPlan(String query, String mda);

    /**
     * 검색
     * @param svo
     * @return
     */
    SearchRVO search(SearchSVO svo);
    
    /**
     * 검색어 연관 기획전 리스트
     * @param svo
     * @return
     */
    List<SearchPromotionRVO> getPromotionList(SearchSVO svo);
    
    /**
     * 검색어 추천 상품 리스트
     * @param svo
     * @return
     */
    List<ProductSummaryRVO> getRecommendKeywordGoodsList(SearchSVO svo);
    
    List<SearchEventRVO> getEvent(SearchSVO svo);
    SearchRVO getBarText() throws ViewException;

	PagingVO<FaqRVO> getFaqList(FaqListSVO svo) throws ViewException;

    /**
     * 검색 키인시 검색 바로가기 정보 조회
     * @param schQckSrchSVO
     * @return List<SchQckSrchRVO>
     */
    RestResponse<SchQckSrchRVO> getSchQckSrchInfo(SchQckSrchSVO schQckSrchSVO) throws RestException;

    /**
     * 검색 키인시 기획전 목록 조회
     * @param schDspPageSVO
     * @return List<SchDspPageRVO>
     */
    RestResponse<List<SchDspPageRVO>> getSchDspPageList(SchDspPageSVO schDspPageSVO) throws RestException;

}
