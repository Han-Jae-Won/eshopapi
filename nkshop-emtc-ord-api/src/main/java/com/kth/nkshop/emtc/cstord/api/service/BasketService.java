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
package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.ord.basket.*;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSVO;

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
 * 2018.12.10    yhmoon76        최초작성
 *      </pre>
 * @since 2018.12.10
 */
public interface BasketService {

    List<TempOrderSVO> findBasketOrderList(BasketSVO basketSVO);

    List<BasketRVO> findBasketInfo(BasketSVO basketSVO);

    /**
     * 장바구니 상품수 카운트 정보
     *
     * @param basketCountSVO
     * @return
     */
    BasketCountRVO findBasketCount(BasketCountSVO basketCountSVO);

    BasketConditionSetRVO findBasketList(BasketSVO basketSVO);

    /**
     * 장바구니 상품 담기
     *
     * @param basketAddSVO
     * @return
     * @throws RestException
     */
    boolean addBasket(BasketAddSVO[] basketAddSVO) throws RestException;

    /**
     * 장바구니 상품 담기
     *
     * @param basketAddSVO
     * @return
     * @throws RestException
     */
    boolean mergeBasket(BasketAddSVO[] basketAddSVO) throws RestException;

    /**
     * 장바구니 상품 수량 변경
     *
     * @param basketQuantityModifySVO
     * @return
     * @throws RestException
     */
    boolean modifyBasketQuantity(BasketQuantityModifySVO basketQuantityModifySVO) throws RestException;

    /**
     * 장바구니 수정
     *
     * @param basketModifySVOList
     * @return
     * @throws RestException
     */
    boolean modifyBasket(List<BasketModifySVO> basketModifySVOList) throws RestException;

    /**
     * <pre>
     * 장바구니 상품 삭제 처리
     * 일반 상품, 팩 상품 삭제 처리를 한다.
     * 팩 상품의 경우 팩 상품에 하위 상품 까지 삭제 처리 한다.
     *      04번 선택구매 딜상품형 상품은 일반 상품 처럼 단건으로 삭제 처리 가능하다.
     * </pre>
     *
     * @param basketRemoveSVO
     * @return
     */
    boolean removeBasket(BasketRemoveSVO basketRemoveSVO);

    /**
     * 장바구니 계속 저장하기
     *
     * @param basketKeepStoreSVO
     * @return
     */
    boolean modifyBasketKeepStore(BasketKeepStoreSVO basketKeepStoreSVO);

    boolean modifySwitchMembers(BasketSVO svo);
}
