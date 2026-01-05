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

package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import com.kth.nkshop.emtc.domain.cst.customer.CustomerEtcSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerLoginNoRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerLoginNoSVO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import javax.validation.Valid;

/**
 * [class 설명]
 *
 * @author pecman
 * @since 2018. 12. 27.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 27.    pecman        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface CustomerLnMapper {

	CustomerLoginNoRVO searchCustomerType04(CustomerLoginNoSVO customerLoginNoSVO);
	boolean joinCustomerLoginNo(CustomerLoginNoSVO customerLoginNoSVO);
	boolean loginNoUpdate(CustomerLoginNoSVO customerLoginNoSVO);
	
	CustomerLoginNoRVO searchLoginNoCustomerInfo(@Valid CustomerLoginNoSVO customerLoginNoSVO);
	CustomerLoginNoRVO searchLoginNoCustomerInfoTp2(@Valid CustomerLoginNoSVO customerLoginNoSVO);	


   boolean updateCstPstnClsCd(CustomerEtcSVO customerEtcSVO);

}
