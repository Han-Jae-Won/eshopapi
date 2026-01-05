/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import com.kth.nkshop.emtc.domain.ord.basket.*;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSVO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018.12.11    yhmoon76        최초작성
 *      </pre>
 * @since 2018.12.11
 */
@Mapper
@Repository
public interface BasketMapper {

    /**
     * <pre>
     *     회원ID(cstId)로 장바구니 상품 조회
     * </pre>
     *
     * @param basketSVO
     * @return
     */
    List<BasketRVO> selectBasketList(BasketSVO basketSVO);

    /**
     * 장바구니 상품수 카운트 정보
     *
     * @param basketCountSVO
     * @return
     */
    BasketCountRVO findBasketCount(BasketCountSVO basketCountSVO);

    List<TempOrderSVO> selectBasketOrderList(BasketSVO basketSVO);


    BasketPrdCheckRVO selectBasketProductInfo(BasketAddSVO basketAddSVO);


    /**
     * <pre>
     *     신규 팩상품 상세 ID 조회
     * </pre>
     *
     * @return
     */
    String selectBasketPkPrdDtlId(BasketAddSVO basketAddSVO);

    /**
     * <pre>
     *     계층형으로 장바구니 정보를 조회 한다.
     *     같은 상품이 있는지 검증 하기 위함
     * </pre>
     *
     * @param basketAddSVO
     * @return
     */
    List<BasketRVO> selectBasketprdList(BasketAddSVO basketAddSVO);

    /**
     * <pre>
     *     상품 등록시 사용
     * </pre>
     *
     * @param basketAddSVO
     * @return
     */
    int insertBasketProduct(BasketAddSVO basketAddSVO);

    /**
     * <pre>
     *     일반상품 삭제 사용
     * </pre>
     *
     * @param basketRemoveSVO
     * @return
     */
    int deleteBasketPrd(BasketRemoveSVO basketRemoveSVO);

    /**
     * <pre>
     *     계속 저장하기
     * </pre>
     *
     * @param basketKeepStoreSVO
     * @return
     */
    int updateBasketKeepStore(BasketKeepStoreSVO basketKeepStoreSVO);


    /**
     * <pre>
     *      장바구니 상품 수정
     * </pre>
     *
     * @param basketModifySVO
     * @return
     */
    int updateBasketPrdDetail(BasketModifySVO basketModifySVO);


    /**
     * 최대 최소 체크를 위한 상품 조회
     * @param basketModifySVO
     * @return
     */
    List<BasketPrdCheckRVO> selectOrdCheckQty(BasketQuantityModifySVO basketModifySVO);
    

    int updateBasketQuantity(BasketQuantityModifySVO basketQuantityModifySVO);

    /**
     * 장바구니 상품 수량 추가
     *
     * @param basketQuantityModifySVO
     * @return
     */
    int updateBasketProductQty(BasketAddSVO basketQuantityModifySVO);

    /**
     * <pre>
     *     장바구니 상품 수정시 수량이 0 인것을 삭제 하기 위한것
     * </pre>
     *
     * @param basketModifySVO
     * @return
     */
    int deleteBasketPrdDetail(BasketModifySVO basketModifySVO);

    int deleteHierarchicalBasketPrdDetail(BasketModifySVO basketModifySVO);

    int selectMemberIsBasket(BasketAddSVO svo);

    int updateBasketCstId(BasketModifySVO svo);

    int updateBasketQty(BasketRVO svo);
    
    /**
     * 변경하려는 상품 재고 체크 
     * @param basketModifySVO
     * @return
     */
    List<BasketPrdCheckRVO> selectPrdOrdCheckQty(BasketQuantityModifySVO basketModifySVO);
}
