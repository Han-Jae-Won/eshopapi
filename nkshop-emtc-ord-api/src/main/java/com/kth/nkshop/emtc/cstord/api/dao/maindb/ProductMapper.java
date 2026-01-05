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
package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import org.apache.ibatis.annotations.Param;

import com.kth.nkshop.emtc.domain.dsp.product.ProductMasterRVO;

/**
 * 상품 조회 sql 매퍼
 *
 * @author removealot
 * @since 2019. 3. 7.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 3. 7.  removealot  최초 생성
 * </pre>
 */
public interface ProductMapper {
    /**
     * 상품마스터 테이블만 조회<br>
	 * 상품ID외에 어떤 조건도 없음.
	 * 
	 * @author removealot
	 * @since 2019. 3. 7.
	 * @param prdId 상품ID
     * @return
     */
    ProductMasterRVO selectProductMaster(@Param("prdId") String prdId);
}
