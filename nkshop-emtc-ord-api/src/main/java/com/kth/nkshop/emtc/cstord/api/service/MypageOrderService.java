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

import java.util.List;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.order.*;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;

import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderSVO;
/**
 * 클래스에 대한 상세 설명
 *
 * @author choijinu
 * @version 1.0.0
 * @see
 * 
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.21.    choijinu        최초작성
 *      </pre>
 * 
 * @since 2019.03.21.
 */
public interface MypageOrderService {
	
	/**
	 * 주문/배송조회 건수 조회
	 * 
	 * @param svo
	 * @return
	 */
	MypageOrderStatusRVO searchOrderCount(MypageOrderStatusSVO svo) throws RestException;

	/**
	 * 주문/배송조회 리스트 조회
	 * 
	 * @param svo
	 * @return
	 */
	PagingVO<MypageOrderRVO> searchOrderList(MypageOrderSVO svo) throws RestException;

	/**
	 * 상세주문내역 조회
	 * 
	 * @param svo
	 * @return
	 */
	MypageOrderRVO getOrderDetail(MypageOrderDetailSVO svo) throws RestException;

	/**
	 * 주문/배송조회 상태별 주문건수
	 * 
	 * @param svo
	 * @return
	 */
	MypageOrderStatusRVO getOrderStatusCount(MypageOrderStatusSVO svo) throws RestException;

	/**
	 * 취소/교환 CS분류관리마스터 조회
	 * 
	 * @param svo
	 * @return
	 */
	List<MypageCodeRVO> getClaimReasonCode(String csTpCd) throws RestException;

	/**
	 * 취소/반품 환불금액 조회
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
	boolean setOrderCancel(MypageOrderClaimSVO svo) throws RestException;

	/**
	 * 반품신청 처리
	 * 
	 * @param svo
	 * @return
	 */
	boolean setOrderReturn(MypageOrderClaimSVO svo) throws RestException;

	/**
	 * 상담수정 처리
	 * 
	 * @param svo
	 * @return
	 */
	boolean setCounselModify(MypageOrderClaimSVO svo) throws RestException;

	/**
	 * 상담취소 처리
	 * 
	 * @param svo
	 * @return
	 */
	boolean setCounselCancel(MypageOrderClaimSVO svo) throws RestException;

	/**
	 * e쿠폰 반품신청 처리
	 * 
	 * @param svo
	 * @return
	 */
	RestResponse<?> setOrderEcpnReturn(MypageOrderClaimSVO svo) throws RestException;

	/**
	 * @param orderSvo
	 * @return
	 */
	SimpleOrderStatusRVO getOrderStatusForUpgrade(MypageOrderStatusSVO orderSvo);

	/**
	 * 비회원 주문조회 로그인
	 * 
	 * @param svo
	 * @return
	 */
	MypageOrderRVO getGuestOrder(GuestOrderSVO svo) throws RestException;
	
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
	 * 현금영수증 출력 상세조회
	 * 
	 * @param svo
	 * @return
	 */
	MypageOrderInfoReceiptRVO showDetailCashReceipt(MypageOrderCashReceiptSVO svo) throws RestException;
	
	/**
	 * 현금영수증 신청번호 변경 처리
	 * 
	 * @param svo
	 * @return
	 */
	boolean modifyCashReceipt(MypageOrderCashReceiptSVO svo) throws RestException;
	
	/**
	 * 현금영수증 취소 처리
	 * 
	 * @param ordId
	 * @param cstId
	 * @param instprId
	 * @param cashRcpHngStsCd
	 * @param cashRcpCnlRsnTpCd
	 * @return
	 */
	boolean cancelCashReceipts(String ordId, String cstId, String instprId, String cashRcpHngStsCd, String cashRcpCnlRsnTpCd) throws RestException;
	
	/**
	 * 현금영수증 결제수단 변경 처리
	 * 
	 * @param payList
	 * @param payTransVO
	 * @return
	 */
	boolean setPayChangeCashReceipts(List<MypageOrderPayRVO> payList, PayTransVO payTransVO, OrderMasterSVO orderMasterSVO) throws RestException;
	
	/**
     * 개인통관부호 변경 처리
     * 
     * @param svo
     * @return
     */
    boolean modifyIndvIhrtCuclMark(MypageOrderDetailSVO svo) throws RestException;
    
    /**
     * 선물 수령일 경과 자동 취소 처리
     * @param svo
	 * @return
	 */
	boolean setGiftOrderCancel(MypageOrderClaimSVO svo) throws RestException;
	
	/**
	 * PG역환-EMC에서 취소/교환/환불 가능한지 조회 (incis/kcp/TV리모컨결제(kicc제외)인경우 EMC에서 취소/교환/환불 불가처리)
	 * @param payList
	 * @return
	 * @throws RestException
	 */
	boolean getEmcCancelPssInfo(List<MypageOrderPayRVO> payList) throws RestException;
	
	/**
	 * EMC CS코드 세분화 조회
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	List<MypagePrdClaimCodeList> getClaimReasonCodeDetailList(MypageOrderClaimCodeSVO svo) throws RestException;

	PagingVO<MypageFailSmsRVO> getFailSMSList(MypageOrderSVO svo) throws RestException;

	boolean updateReserveDate(MypageECouponDateSVO svo) throws RestException;

	/**
	 * 기프티쇼 상품 발송 실패 엑셀다운로드 리스트 조회
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	List<MypageFailSmsRVO> getFailSMSExcelList(MypageOrderDetailSVO svo) throws RestException;

	/**
	 * 결제수단변경 현금영수증 조회
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	List<MypageOrderInfoReceiptRVO>  selectOrderCashReceipt(MypageOrderCashReceiptSVO svo) throws RestException;

	/**
	 * 반품신청 취소 처리
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	boolean saveOrderReturnCancel(MypageOrderClaimSVO svo) throws RestException;

    /**
     * 반품 배송 현황 조회
     *
     * @param svo
     * @return
     * @throws RestException
     */
    MypageOrderDeliveryDetailsRVO getOrderReturnDeliveryInfo(MypageOrderDeliveryStatusInfoSVO svo) throws RestException;

    /**
     * 교환 배송 현황 조회
     * @param svo
     * @return
     * @throws RestException
     */
    MypageOrderDeliveryDetailsRVO getOrderExchangeDeliveryInfo(MypageOrderDeliveryStatusInfoSVO svo) throws RestException;
}
