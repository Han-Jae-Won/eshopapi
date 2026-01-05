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

import javax.validation.Valid;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerLoginNoRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerLoginNoSVO;

/**
 * [class 설명]
 *
 * @author jojosale99
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.05    jojosale99        최초작성
 *      </pre>
 * @since 2019.03.05
 */
public interface CustomerLnService {

	CustomerLoginNoRVO searchCustomerType04(CustomerLoginNoSVO customerLoginNoSVO) throws RestException;

	/**
	 * 
	 * 
	 * @author goldfish
	 * @since 2019. 9. 25.
	 * @param customerLoginNoSVO
	 * @return
	 * @throws RestException
	 */
	CustomerLoginNoRVO searchLoginNoCustomerInfo(CustomerLoginNoSVO customerLoginNoSVO) throws RestException;
	
	
	/**
	 * 로그인번호 - 회원 가입처리
	 * 
	 * @author goldfish
	 * @since 2019. 9. 25.
	 * @param customerLoginNoSVO
	 * @return
	 * @throws RestException
	 */
	CustomerLoginNoRVO joinCustomerLoginNo(@Valid CustomerLoginNoSVO customerLoginNoSVO) throws RestException;	
	
	CustomerLoginNoRVO loginNoUpdate(@Valid CustomerLoginNoSVO customerLoginNoSVO) throws RestException;
}
