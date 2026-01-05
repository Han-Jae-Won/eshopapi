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

import java.util.List;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.*;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPaySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockParentRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;

/**
 * [class 설명]
 *
 * @author theonesangdy
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.08    theonesangdy        최초작성
 *      </pre>
 * @since 2019.03.08
 */
public interface MypageClaimService {
    /**
     * 취소완료, 교환신청, 교환완료, 반품신청, 반품완료 상태별 총 건수
     * @param mypageClaimTotalCountSVO
     * @return
     * @throws ViewException
     */
    MypageClaimTotalCountRVO getClaimTotalStatusCount(MypageClaimTotalCountSVO mypageClaimTotalCountSVO) throws ViewException;
    /**
     * 취소/교환/반품 내역조회
     * @param mypageClaimListSVO
     * @return
     * @throws RestException
     */
    PagingVO<MypageClaimListRVO> getClaimList(MypageClaimListSVO mypageClaimListSVO) throws RestException;

    /**
     * 취소/교환/반품 내역조회
     * @param mypageClaimListSVO
     * @return
     * @throws RestException
     */
    PagingVO<MypageOrderRVO> getTotalClaimList(MypageClaimListSVO mypageClaimListSVO) throws RestException;
    
    /**
     * 취소/교환/반품 상세조회
     * @param mypageClaimDetailSVO
     * @return
     * @throws RestException
     */
    List<MypageClaimDetailRVO> getClaimDetail(MypageClaimDetailSVO mypageClaimDetailSVO) throws ViewException;
    
    /**
     * 상품의 옵션 목록조회
     * @param svo
     * @return
     * @throws RestException
     */
    List<UnitProductWithStockParentRVO> getProductOptionList(UnitProductListSVO svo) throws RestException;
    
    /**
     * 임시교환신청저장
     * @param svo
     * @return
     * @throws RestException
     */
    PgMidInfoRVO tempExchangeOrderSave(MypageClaimExchangeSVO svo) throws RestException;

    /**
     * 결제 수단 변경 체크로직 및 사용할 pg 조회
     * @param svo
     * @return
     * @throws RestException
     */
    PgMidInfoRVO checkPayChangeAndSearchPg(MypageClaimPayChangeSVO svo) throws RestException;

    /**
     * 상품 배송비 조회(제주, 도서산간 포함)
     * @param svo
     * @return
     * @throws RestException
     */
    String getProductDeliveryAmt(MypageClaimDeliveryAmtSVO svo) throws RestException;
    
    /**
     * 결제정보 조회
     * @param svo
     * @return
     * @throws RestException
     */
    MypageOrderPayRVO getOrderPayInfo(MypageOrderPaySVO svo) throws ViewException;

    /**
     * merchantData 사용을 위한 tempOrdSeq조회
     * @param ordId
     * @return
     * @throws RestException
     */
    MypageOrderRVO selectTmpOrdSeq(String ordId) throws RestException;

    /**
     * merchantData 조회
     * @param tmpOrdId
     * @return
     * @throws RestException
     */
    MypageOrderRVO selectWpayLinkCnn(String tmpOrdId) throws RestException;

    /**
     * 교환 취소
     * @param svo
     * @return
     * @throws RestException
     */
    MypageClaimExchangeCancelResultRVO saveOrderExchCan(MypageClaimExchangeCancelSVO svo) throws RestException;
}
