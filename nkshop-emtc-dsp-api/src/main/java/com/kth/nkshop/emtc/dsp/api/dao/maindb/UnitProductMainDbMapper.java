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

package com.kth.nkshop.emtc.dsp.api.dao.maindb;

import java.math.BigDecimal;
import java.util.List;

import com.kth.nkshop.emtc.domain.dsp.product.OptionCountRVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.dsp.product.UnitProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockParentRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;

/**
 * 상품 옵션 sql mapper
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
@Mapper
@Repository
public interface UnitProductMainDbMapper {
	
	/**
	 * 재고조회를 위한 상품정보 조회
	 * 
	 * @author mega
	 * @since 2019. 10. 31.
	 * @param prdId
	 * @return
	 */
	StockRVO getStockPrdInfo(String prdId);
	
	/**
	 * 위탁판매상품 조회
	 *  : 공급계획수량이 판매가능수량
	 * @author mega
	 * @since 2019. 7. 15.
	 * @param dpPrdId 전시상품ID
	 * @param prdId 상품ID
	 * @param ordQtyTpCd 주문수량구분코드
	 * @param whNo 창고번호
	 * @return - KSHOPSR-6556 사용안함으로 주석처리 (확인 후 제거 필요)
	 */
//	List<UnitProductWithStockParentRVO> getConsignmentProductList(UnitProductListSVO svo);
	
	/**
	 * 직매입/위탁입고(특약/위수탁)상품 조회
	 *  : 실재고가 판매가능수량
	 * @author mega
	 * @since 2019. 7. 15.
	 * @param dpPrdId 전시상품ID
	 * @param prdId 상품ID
	 * @param ordQtyTpCd 주문수량구분코드
	 * @param whNo 창고번호
	 * @return - KSHOPSR-6556 사용안함으로 주석처리 (확인 후 제거 필요)
	 */
//	List<UnitProductWithStockParentRVO> getDirectProductList(UnitProductListSVO svo);
//  List<UnitProductWithStockParentRVO> getDirectProductListWithEct(UnitProductListSVO svo);
	
	/**
	 * 직매입/위탁입고(특약/위수탁)상품 + 위탁판매상품 조회
	 * 
	 * @author mega
	 * @since 2019. 10. 31.
	 * @param svo
	 * @return - KSHOPSR-6556 사용안함으로 주석처리 (확인 후 제거 필요)
	 */
//	List<UnitProductWithStockParentRVO> getDirectOrConsignmentProductList(UnitProductListSVO svo);
	
	/**
	 * 위탁판매상품 조회
	 *  : 판매(주문)가능수량
	 * @author mega
	 * @since 2019. 7. 15.
	 * @param dpPrdId 전시상품ID
	 * @param prdId 상품ID
	 * @param ordQtyTpCd 주문수량구분코드
	 * @param whNo 창고번호
	 * @return - KSHOPSR-6556 사용안함으로 주석처리 (확인 후 제거 필요)
	 */
//	List<UnitProductWithStockParentRVO> getNormalProductList(UnitProductListSVO svo);
//  List<UnitProductWithStockParentRVO> getNormalProductListWithEct(UnitProductListSVO svo);
	
	/**
	 * 일반상품 옵션 + 주문가능한 재고 조회
	 * 
	 * @author removealot
	 * @since 2019. 3. 11.
	 * @param prdId 상품ID
	 * @param untPrdIds 속성상품ID 목록
	 * @param untSeqs 속성일련번호 목록
	 * @return - KSHOPSR-6556 사용안함으로 주석처리 (확인 후 제거 필요)
	 * @Param("untPrdIds") String[] untPrdIds, @Param("untSeqs") String[] untSeqs
	 */
//	List<UnitProductWithStockParentRVO> selectUnitProductListWithStock(@Param("prdId") String prdId,
//			@Param("untPrdIds") String[] untPrdIds, @Param("untSeqs") String[] untSeqs);

	/**
	 * 팩상품(의 구성품) 옵션 + 주문가능한 재고 조회
	 * 
	 * @author removealot
	 * @since 2019. 3. 11.
	 * @param pkprdId 팩상품ID
	 * @param prdid 상품ID
	 * @param untPrdIds 속성상품ID 목록
	 * @param untSeqs 속성일련번호 목록
	 * @return - KSHOPSR-6556 사용안함으로 주석처리 (확인 후 제거 필요)
	 */
//	List<UnitProductWithStockParentRVO> selectUnitProductListWithStockForPackproduct(@Param("pkprdId") String pkprdId, @Param("prdId") String prdId,
//			@Param("untPrdIds") String[] untPrdIds, @Param("untSeqs") String[] untSeqs);
	
	/**
	 * 단일옵션인지 아닌지 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	String getSingleOptionYN(String prdId);

	/**
	 * 2020.05.28 NKSHOPEMC-3 단일옵션이 아닌경우 옵션 노출되도록 수정 - maxIndex다시 구하기 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	BigDecimal getOptionIndex(String prdId);

    String getEtcUntValYN(String prdId);
    
    /**
     * 2021.10.08 매입유형 혼합편성 체계 관련 수정
	 * 판매상품 조회
	 * @author heomh
	 * @since 2021. 10. 08.
	 * @param dpPrdId 전시상품ID
	 * @param prdId 상품ID
	 * @param whNo 창고번호
	 * @return
	 */
    List<UnitProductWithStockParentRVO> getUntProductList(UnitProductListSVO svo);
    
    /**
     * 2021.10.08 매입유형 혼합편성 체계 관련 수정
	 * 판매상품 조회 - 기타속성 존재
	 * @author heomh
	 * @since 2021. 10. 08.
	 * @param dpPrdId 전시상품ID
	 * @param prdId 상품ID
	 * @param whNo 창고번호
	 * @return
	 */
    List<UnitProductWithStockParentRVO> getUntProductEtcList(UnitProductListSVO svo);

    String getFirstUnitProduct(@Param("prdId") String prdId);

	/**
	 * 전체 옵션 수 조회 (판매중단 포함)
	 * @param dpPrdId 전시상품ID
	 * @return 전체 옵션 수 정보
	 */
	OptionCountRVO getTotalOptionCount(String dpPrdId);
}
