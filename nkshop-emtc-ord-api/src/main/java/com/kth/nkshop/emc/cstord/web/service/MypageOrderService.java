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
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.OrderDetailResendECouponSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.*;
import com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponStatusSVO;

/**
 * [class 설명]
 *
 * @author choijinu
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.21.    choijinu        최초작성
 *      </pre>
 * @since 2019.03.21.
 */
public interface MypageOrderService {
    /**
     * 주문/배송조회 리스트 조회
     * @param MypageOrderSVO
     * @return
     * @throws RestException
     */
    PagingVO<MypageOrderRVO> getOrderList(MypageOrderSVO svo) throws RestException;
    
    /**
     * 상세주문내역 조회
     * @param MypageOrderSVO
     * @return
     * @throws RestException
     */
    MypageOrderRVO getOrderDetail(MypageOrderDetailSVO svo) throws ViewException;
    
    /**
     * 주문/배송조회 상태별 주문건수
     * 
     * @param svo
     * @return
     */
    MypageOrderStatusRVO getOrderStatusCount(MypageOrderStatusSVO svo) throws ViewException;
    
    /** 
     * 취소/교환 CS분류관리마스터 조회
     * 
     * @param csTpCd
     * @return
     */
    List<MypageCodeRVO> getClaimReasonCode(String csTpCd) throws ViewException;

    /**
     * 주문취소 취소/반품 환불금액 조회
     * 
     * @param svo
     * @return
     */
    MypageOrderRefundRVO getOrderRefundAmt(MypageOrderClaimSVO svo) throws RestException;

    /**
     * 주문취소 처리
     * 
     * @param svo
     * @return
     */
    Boolean setOrderCancel(MypageOrderClaimSVO svo) throws RestException;
    
    /**
     * 반품신청 처리
     * 
     * @param svo
     * @return
     */
    Boolean setOrderReturn(MypageOrderClaimSVO svo) throws RestException;

    /**
     * 상담수정 처리
     * 
     * @param svo
     * @return
     */
    Boolean setCounselModify(MypageOrderClaimSVO svo) throws RestException;
    
    /**
     * 상담취소 처리
     * 
     * @param svo
     * @return
     */
    Boolean setCounselCancel(MypageOrderClaimSVO svo) throws RestException;
    
    /**
     * E쿠폰 상태 조회
     * 
     * @param svo
     * @return
     */
    RestResponse<?> getEcouponStatus(EcouponStatusSVO svo) throws RestException;
    
    /**
     * E쿠폰 재전송
     * 
     * @param svo
     * @return
     */
    RestResponse<ResendECouponRVO> setOrderEcpnResend(ResendECouponSVO svo) throws RestException;

    /**
     * 상세주문내역 e쿠폰 재전송
     *
     * @param svo
     * @return
     */
    RestResponse<ResendECouponRVO> setOrderDetailEcpnResend(OrderDetailResendECouponSVO svo) throws RestException;
    
    /**
     * e쿠폰 반품신청 처리
     * 
     * @param svo
     * @return
     */
    Boolean setOrderEcpnReturn(MypageOrderClaimSVO svo) throws RestException;

    /**
     * 비회원 주문조회 로그인
     * 
     * @param svo
     * @return
     */
    RestResponse<MypageOrderRVO> getGuestOrder(GuestOrderSVO svo) throws RestException;

    Boolean checkPayChange(MypagePayChangeSVO svo) throws RestException;

    /**
     * 영수증 조회
     *
     * @param svo
     * @return
     */
    MypageOrderCashReceiptRVO getOrderReceipt(MypageOrderCashReceiptSVO svo) throws RestException;
    
    /**
     * 현금영수증 출력
     *
     * @param svo
     * @return
     */
    MypageOrderCashReceiptRVO showCashReceipt(MypageOrderCashReceiptSVO svo) throws RestException;
    
    /**
     * 현금영수증 출력 상세
     *
     * @param svo
     * @return
     */
    MypageOrderInfoReceiptRVO showDetailCashReceipt(MypageOrderCashReceiptSVO svo) throws RestException;
    
    /**
     * 현금영수증 변경 처리
     *
     * @param svo
     * @return
     */
    Boolean modifyCashReceipt(MypageOrderCashReceiptSVO svo) throws RestException;
    
	/**
	 * 주문/배송조회 건수 조회
	 * @author soom1021
	 * @since 2019. 8. 30.
	 * @return
	 * @throws RestException
	 */
	String searchOrderCount() throws RestException;
	
	/**
     * 개인통관부호 변경 처리
     *
     * @param svo
     * @return
     */
    Boolean modifyIndvIhrtCuclMark(MypageOrderDetailSVO svo) throws RestException;
    
    /**
     * 상품별 반품 CS코드 매핑 
     * @param rvo
     * @return
     * @throws RestException
     */
    void getReturnClaimReasonCode(MypageOrderRVO rvo) throws ViewException;
    
    /**
     * EMC CS코드 세분화 조회
     * @param svo
     * @return
     * @throws RestException
     */
    List<MypagePrdClaimCodeList> getClaimReasonCodeDetailList(MypageOrderClaimCodeSVO svo) throws RestException;

    /**
     * e쿠폰 발송실패 목록 조회
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<PagingVO<MypageFailSmsRVO>> getFailSMSList(MypageOrderSVO svo) throws RestException;

    /**
     * 기프티쇼 상품 발송 실패 엑셀다운로드 리스트
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<List<MypageFailSmsRVO>> getFailSMSExcelList(MypageOrderDetailSVO svo) throws RestException;

    /**
     * 결제수단변경 현금영수증 조회
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<List<MypageOrderInfoReceiptRVO>>  selectOrderCashReceipt(MypageOrderCashReceiptSVO svo) throws RestException;

    /**
     * 반품취소 처리
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<?> saveOrderReturnCancel(MypageOrderClaimSVO svo) throws RestException;

    /**
     * 반품 현황 조회
     *
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<MypageOrderDeliveryDetailsRVO> getOrderReturnDeliveryInfo(MypageOrderDeliveryStatusInfoSVO svo) throws RestException;

    /**
     * 교환 현황 조회
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<MypageOrderDeliveryDetailsRVO> getOrderExchangeDeliveryInfo(MypageOrderDeliveryStatusInfoSVO svo) throws RestException;

    /**
     * e쿠폰 예약발송일시 수정
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<?> updateReserveDate(MypageECouponDateSVO svo) throws RestException;
}
