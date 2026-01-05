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

package com.kth.nkshop.emtc.cstord.api.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.*;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPaySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetProductRVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;

/**
 * [class 설명] 
 *
 * @author theonesangdy
 * @since 2019. 03. 19.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 03. 19.    theonesangdy        최초작성
 *      </pre>
 */

public interface MypageClaimService {
    
    /**
     * 취소완료, 교환신청, 교환완료, 반품신청, 반품완료 총 건수
     * @param mypageClaimTotalCountSVO
     * @return
     */
    MypageClaimTotalCountRVO getClaimTotalStatusCount(MypageClaimTotalCountSVO mypageClaimTotalCountSVO);
    
    /**
     * 취소/교환/반품 리스트
     * @param mypageClaimListSVO
     * @return
     */
    PagingVO<MypageClaimListRVO> getClaimList(MypageClaimListSVO mypageClaimListSVO);

    /**
     * 취소/교환/반품 리스트
     * @param mypageClaimListSVO
     * @return
     */
    PagingVO<MypageOrderRVO> getTotalClaimList(MypageClaimListSVO mypageClaimListSVO);

    /**
     * 취소/교환/반품 상세
     * @param mypageClaimDetailSVO
     * @return
     */
    List<MypageClaimDetailRVO> getClaimDetail(MypageClaimDetailSVO mypageClaimDetailSVO);
	
    /**
     * 상품 배송비 조회(제주, 도서산간 포함)
     * @param svo
     * @return
     */
    BigDecimal getProductDeliveryAmt(MypageClaimDeliveryAmtSVO svo);

    /**
     * 결제 수단 변경 대상 상품 조회
     * @param svo
     * @return
     */
    List<OrderSheetProductRVO> getOrderPayChangePrdIdList(MypageClaimPayChangeSVO svo);

    /**
     * 결제정보 조회
     * @param svo
     * @return
     */
	MypageOrderPayRVO getOrderPayInfo(@Valid MypageOrderPaySVO mypageOrderPaySVO);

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
