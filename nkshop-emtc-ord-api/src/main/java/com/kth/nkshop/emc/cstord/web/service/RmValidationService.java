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
package com.kth.nkshop.emc.cstord.web.service;

import java.util.List;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationRVO;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationSVO;
import com.kth.nkshop.emtc.domain.ord.rm.SaveEcpnLimitVO;

/**
 * 클래스에 대한 상세 설명
 *
 * @author goodbug
 * @since 2025. 6. 11.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일             수정자     수정내용
 * ----------         ------   -------------------
 * 2025. 6. 11.      goodbug   최초 생성
 * </pre>
 */
public interface RmValidationService {
	/**
	 * RM 검증
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	List<RmValidationRVO> getRmValidationResult(RmValidationSVO svo) throws RestException;
	
	/**
	 * 계정당 30일 주문일시 갱신
	 * @param vo
	 */
	Boolean insertAccntEcpnPrchLmtX(SaveEcpnLimitVO vo) throws RestException;
	
	/**
	 * 번호당 주문일시 갱신
	 * @param vo
	 */
	Boolean insertMblEcpnPrchLmtX(SaveEcpnLimitVO vo) throws RestException;
}
