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

import com.kth.nkshop.emtc.domain.dsp.product.UnitProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockParentRVO;

/**
 * 상품 옵션 서비스
 *
 * @author removealot
 * @since 2019. 3. 8.
 * @version
 * @see
 *
 *      <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 3. 8.   removealot  최초 생성
 *      </pre>
 */
public interface UnitProductService {

	/**
	 * 전시상품 옵션 주문가능 재고 조회: 상품별
	 * 
	 * @author removealot
	 * @since 2019. 3. 11.
	 * @param dpPrdId 전시상품ID
	 * @param prdId 상품ID
	 * @param packproduct 팩상품여부 조회 여부. true인 경우 pkprdId도 같이 넘겨야 함.
	 * @param pkprdId 팩상품ID
	 * @param untPrdIds 속성상품ID 목록
	 * @param untSeqs 속성일련번호 목록
	 * @param broadcast 방송상품여부
	 * @return
	 */
	List<UnitProductWithStockParentRVO> getUnitProductListWithStock(UnitProductListSVO svo);
	
	/**
	 * 단일옵션 여부 조회 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	String getSingleOptionYN(String prdId);

	String getFirstUnitProduct(String prdId);
}
