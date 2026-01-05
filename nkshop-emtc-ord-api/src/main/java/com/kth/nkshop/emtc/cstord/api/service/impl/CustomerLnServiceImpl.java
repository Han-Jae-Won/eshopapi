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

package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.CustomerLnMapper;
import com.kth.nkshop.emtc.cstord.api.service.CustomerLnService;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerEtcSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerLoginNoRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerLoginNoSVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

@Service
public class CustomerLnServiceImpl implements CustomerLnService{

    @Autowired
    private CustomerLnMapper customerLnMapper;

    
    /**
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see 
    */
   @Override
   public CustomerLoginNoRVO searchCustomerType04(CustomerLoginNoSVO customerLoginNoSVO) {
       return customerLnMapper.searchCustomerType04(customerLoginNoSVO);
   }
   
   
   /**
    * {@inheritDoc}
    *
    * @author goldfish
    * @since 2019. 9. 27.
    * @param customerLoginNoSVO
    * @return
    * @throws RestException
    */
   @Override
	public boolean joinCustomerLoginNo(CustomerLoginNoSVO customerLoginNoSVO) throws RestException {

       if( customerLnMapper.joinCustomerLoginNo(customerLoginNoSVO)) {


           CustomerEtcSVO customerEtcSVO =  CustomerEtcSVO.builder()
                   .cstId(customerLoginNoSVO.getCustId())
                   .cstPstnClsCd(CodeConstants.CST_PSTN_CLS_CD_EMC)
                   .build();

           customerEtcSVO.setMdfprId(customerLoginNoSVO.getMdfprId());


           return customerLnMapper.updateCstPstnClsCd(customerEtcSVO);
       }
       else
           return false;

   }

   
   /**
    * {@inheritDoc}
    *
    * @author goldfish
    * @since 2019. 9. 27.
    * @param customerLoginNoSVO
    * @return
    * @throws RestException
    */
   @Override
	public boolean loginNoUpdate(CustomerLoginNoSVO customerLoginNoSVO) throws RestException {
       return customerLnMapper.loginNoUpdate(customerLoginNoSVO);
   }   

	@Override
	public CustomerLoginNoRVO searchLoginNoCustomerInfo(@Valid CustomerLoginNoSVO customerLoginNoSVO) throws RestException {
		// TODO Auto-generated method stub
		return customerLnMapper.searchLoginNoCustomerInfo(customerLoginNoSVO);		
	}

	@Override
	public CustomerLoginNoRVO searchLoginNoCustomerInfoTp2(@Valid CustomerLoginNoSVO customerLoginNoSVO) {
		// TODO Auto-generated method stub
		return customerLnMapper.searchLoginNoCustomerInfoTp2(customerLoginNoSVO);
	}
    
    
}
