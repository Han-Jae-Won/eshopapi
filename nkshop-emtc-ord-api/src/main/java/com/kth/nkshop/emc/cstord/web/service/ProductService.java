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

package com.kth.nkshop.emc.cstord.web.service;

import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockParentRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

/**
 * [class 설명] 
 *
 * @author sehun
 * @since 2019. 5. 8.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 8.    sehun        최초작성
 *      </pre>
 */

public interface ProductService {
    /**
     * 상품 조회
     * 
     * @param svo
     * @return
     * @throws RestException
     * @throws JsonProcessingException
     * @author removealot
     * @since 2019. 3. 22.
     */
    RestResponse<List<ProductWithRelevantInfoRVO>> getProductList(ProductSVO svo) throws RestException;
    
    /**
	 * 팩상품 조회
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 29.
	 */
	RestResponse<PackproductRVO> getPackproduct(PackproductSVO svo) throws RestException;

	/**
	 * 새벽배송 상품 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	String getOasisProduct(ProductSVO svo) throws RestException;
	
	/**
	 * 상품 옵션리스트 조회
	 * 
	 * @return
	 * @throws RestException
	 */
	List<UnitProductWithStockParentRVO> findOptionList(UnitProductListSVO svo) throws RestException;
	
	/**
	 * 주문상품 카테고리리스트 조회
	 * 
	 * @return
	 * @throws RestException
	 */
	List<ProductCategoryRVO> getProductCategoryInfo(ProductSummarySVO svo) throws RestException;

	/**
	 * 기타 공통코드 조회
	 *
	 * @param codeVo
	 * @return
	 * @throws RestException
	 */
	public List<CommCodeVO> getBOCodeList(CommCodeVO codeVo) throws RestException;
}
