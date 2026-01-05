package com.kth.nkshop.emc.cstord.web.service;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.domain.common.RestResponse;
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
	RestResponse<?> payRequest(KtVoucherSVO svo) throws RestException;
	
	/**
	 * 알파포인트 전환취소
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	RestResponse<?> payCancel(KtVoucherSVO svo) throws RestException;
	
	/**
	 * 알파포인트 환불가능 금액 및 환불계좌 확인
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	RestResponse<?> getRfnPssAlphaPoint(KtVoucherSVO svo) throws RestException;

	/**
	 * 알파포인트 환불
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	RestResponse<?> payRfn(KtVoucherSVO svo) throws RestException;
}
