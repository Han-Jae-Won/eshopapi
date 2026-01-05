package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import java.math.BigDecimal;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherRVO;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherSVO;

@Mapper
@Repository
public interface KtVoucherMapper {

	/**
	 * 알파포인트 연동 로그 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	int insertKtVoucherLog(KtVoucherRVO svo);
	
	/**
	 * 알파포인트 전환
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	int insertOrdCstApnCnvX(KtVoucherRVO svo);
	
	/**
	 * 전환 승인번호 조회 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	KtVoucherRVO selectApvNo(KtVoucherSVO svo);
	
	/**
	 * 알파포인트 전환 취소
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	int insertOrdCstApnCnvXCnvCancel(KtVoucherRVO svo);
	
	/**
	 * 알파포인트 전환 취소
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	void execSP_ORD_CST_APN_CNV_CNL(KtVoucherRVO svo);
	
	/**
	 * 사용가능 알파포인트 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	BigDecimal selectApnRmAmt(String cstId);
	
	/**
	 * 주문결제시 알파포인트 사용 
	 * [메소드설명]
	 * @param 
	 * @return 
	 * @exception
	 */
	int insertOrdCstApnUseX(KtVoucherSVO svo);
	
	/**
	 * 알파포인트 사용 내역 배부 처리 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	void execSP_ORD_CST_APN_USE_STT_DIV(KtVoucherSVO svo);
	
	/**
	 * 알파포인트 전환 처리
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	void execSP_ORD_CST_APN_CNV(KtVoucherRVO svo);
	
	/**
	 * 알파포인트 환불 처리
	 * 
	 * @param
	 * @return
	 * @exception
	 */
	void execSP_ORD_CST_APN_RFN(KtVoucherRVO svo);
	
	/**
	 * 환불 계좌 조회
	 */
	RefundAccountRVO selectRefundAccount(String cstId);

	/**
	 * 알파포인트 소멸(전환) 처리
	 *
	 * @param
	 * @return
	 * @exception
	 */
	void execSP_ORD_CST_APN_TNR_STT_DIV(KtVoucherSVO svo);

	/**
	 * (구)알파포인트 유효종료일자 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	String selectVldClDate(String apnUseSttSeq);
}
