package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerUseLmtRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerUseLmtSVO;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherRVO;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherSVO;

public interface KtVoucherService {
	/**
	 * 알파포인트 인증 및 잔액 조회 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	KtVoucherRVO voucherAuth(KtVoucherSVO svo) throws RestException;
	
	/**
	 * 알파포인트 전환
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	KtVoucherRVO payRequest(KtVoucherSVO svo) throws RestException;
	
	/**
	 * 알파표인트 전환 취소
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	KtVoucherRVO payCancel(KtVoucherSVO svo) throws RestException;
	
	/**
	 * 사용자 제한 확인 조회
	 * @param customerUseLmtSVO
	 * @return
	 */
	CustomerUseLmtRVO customerUseLmtCheck(CustomerUseLmtSVO customerUseLmtSVO);
	
	/**
	 * 사용자 제한 입력
	 * @param customerUseLmtSVO
	 * @return
	 */
	CustomerUseLmtRVO insertCustomerUseLmtCtl(CustomerUseLmtSVO customerUseLmtSVO);
	
	/**
	 * 사용자 제한 횟수 0으로 수정
	 * @param customerUseLmtSVO
	 * @return
	 */
	void updateCustomerReset(CustomerUseLmtSVO customerUseLmtSVO);
	
	void ktVoucherAlertMessage(KtVoucherRVO rvo);
	
	/**
	 * 알파표인트 환불
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	KtVoucherRVO payRfn(KtVoucherSVO svo) throws RestException;
}
