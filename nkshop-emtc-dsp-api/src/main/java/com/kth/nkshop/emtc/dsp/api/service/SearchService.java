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

import java.util.List;

import com.kth.nkshop.emc.common.exception.RestException;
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

public interface SearchService {
    SearchRVO search(SearchSVO svo) throws RestException;
    List<TrendKeywordRVO> getTrendKeywordList() throws RestException;
    List<PersonKeywordRVO> getPersonKeywordList(PersonKeywordSVO svo) throws RestException;
    AutoCompleteEntity getAutoCompleteKeyword(String query) throws RestException;
    List<SpecialKeywordEntity> getAutoCompleteKeywordSpecialPlan(AutoCompleteSVO svo) throws RestException;
    List<SearchPromotionRVO> searchPromotion(SearchSVO svo) throws RestException;
    List<SearchEventRVO> searchEvent(SearchSVO svo) throws RestException;
    List<String> getRecommendKeywordGoodsList(SearchSVO svo) throws RestException;
	SearchRVO searchBarText() throws RestException;
}
