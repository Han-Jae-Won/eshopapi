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
package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.dsp.product.*;
import com.kth.nkshop.emtc.domain.ord.basket.*;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSVO;

import java.util.List;

/**
 * 장바구니 관련 기능
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.02.08    yhmoon76        최초작성
 *      </pre>
 * @since 2019.02.08
 */
public interface BasketService {
    /**
     * 장바구니 리스트 가져 오기
     *
     * @param basketSVO
     * @return
     * @throws RestException
     */
    BasketConditionSetRVO findBasketList(BasketSVO basketSVO, boolean isLogin, StaticUrlManager staticUrlManager) throws RestException;
    
    /**
     * 장바구니 리스트 가져 오기
     *
     * @param basketSVO
     * @return
     * @throws RestException
     */
    BasketConditionSetRVO findSimpleBasketList(BasketSVO basketSVO, boolean isLogin, StaticUrlManager staticUrlManager) throws RestException;

    /**
     * 장바구니에 이런상품 어때요? 데이타 조회
     *
     * @param productSvo
     * @return
     * @throws RestException
     */
    PagingVO<ProductSummaryRVO> getBestProductSummary(CategoryWithProductSVO productSvo) throws RestException;

    /**
     * 주문하기시 주문할 장바구니 상품을 주문서에 넘기는 타입의 데이타로 조회
     *
     * @param basketSVO
     * @return
     * @throws RestException
     */
    List<TempOrderSVO> findBasketOrderList(BasketSVO basketSVO) throws RestException;

    /**
     * 장바구니 정보 조회
     *
     * @param basketSVO
     * @return
     * @throws RestException
     */
    BasketConditionSetRVO findBasketInfo(BasketSVO basketSVO) throws RestException;

    /**
     * 장바구니 상품 등록
     *
     * @param svo
     * @return
     * @throws RestException
     */
    Boolean addBasket(BasketAddSVO[] svo) throws RestException;

    /**
     * 장바구니 상품 계속 저장하기
     *
     * @param basketKeepStoreSVO
     * @return
     * @throws RestException
     */
    Boolean modifyBasketKeepStore(BasketKeepStoreSVO basketKeepStoreSVO) throws RestException;

    /**
     * 장바구니 상품 수량 변경
     *
     * @param basketQuantityModifySVO
     * @return
     * @throws RestException
     */
    Boolean modifyBasketQuantity(BasketQuantityModifySVO basketQuantityModifySVO) throws RestException;

    /**
     * 장바구니 상품 수정
     *
     * @param basketModifySVOList
     * @return
     * @throws RestException
     */
    Boolean modifyBasket(List<BasketModifySVO> basketModifySVOList) throws RestException;

    /**
     * 장바구니 상품 삭제
     *
     * @param basketRemoveSVO
     * @return
     * @throws RestException
     */
    Boolean removeBasket(BasketRemoveSVO basketRemoveSVO) throws RestException;

    /**
     * 옵션 조회
     *
     * @param svo
     * @return
     * @throws RestException
     */
    List<UnitProductWithStockParentRVO> findOptionList(UnitProductListSVO svo) throws RestException;

    /**
     * 로그인시 비로그인 장바구니와 로그인 장바구니의 통합
     * 로그인시 호출해 준다.
     *
     * @param svo
     * @return
     * @throws RestException
     */
    Boolean modifySwitchMembers(BasketSVO svo) throws RestException;

    /**
     * 장바구니 상품수 카운트 정보
     *
     * @param svo
     * @return
     * @throws RestException
     */
    BasketCountRVO findBasketCount(BasketCountSVO svo) throws RestException;
}
