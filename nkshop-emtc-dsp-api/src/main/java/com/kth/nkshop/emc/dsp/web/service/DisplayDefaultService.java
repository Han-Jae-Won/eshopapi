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

import java.util.List;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emtc.domain.common.EcBasicRVO;
import com.kth.nkshop.emtc.domain.common.McBasicRVO;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchSVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketCountRVO;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 3. 11.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 3. 11.    JoHyunChul        최초작성
 *      </pre>
 */

public interface DisplayDefaultService {
    List<DisplayCategoryRVO> getDisplayCategory1Depth(DisplayCategorySVO svo) throws RestException;
    String searchIntegration(SearchSVO svo) throws ViewException;
    McBasicRVO getMCBasicInfo() throws RestException;
    EcBasicRVO getECBasicInfo() throws ViewException;
    SavePointSummaryRVO getSummarySavePoint(SavePointSummarySVO savePointSummarySVO) throws RestException;
    int getCouponCount() throws RestException;
    BasketCountRVO getBasketCount() throws RestException;
    RestResponse<PagingVO<WishProductRVO>> wishProductList(WishProductSVO wishProductSVO) throws RestException;
    CustomerNickNameRVO getCustomerNickName(CustomerNickNameSVO svo) throws RestException;
    CustomerRVO searchFrcCstLevel(CustomerSVO svo) throws RestException;
}
