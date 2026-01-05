package com.kth.nkshop.emtc.cstord.api.service;

import java.util.List;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.DlvCsHolidayMessageRVO;

public interface CodeService {
	/**
	 * BO 코드 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	List<CommCodeVO> selectBOCodeInfo(CommCodeVO svo) throws RestException;
	
	/**
	 * 연휴기간 배송예정일 문구 조회 
	 * @param prdId
	 * @return
	 * @throws RestException
	 */
	DlvCsHolidayMessageRVO selectDlvCsHolidayMessage(List<String> prdList) throws RestException;
}
