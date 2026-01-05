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
package com.kth.nkshop.emc.cstord.web.service.impl;

import com.kth.nkshop.emc.common.util.CommonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.CustomerLnService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerLoginNoRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerLoginNoSVO;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.02.08    yhmoon76        최초작성
 *
 * @since 2019.02.08
 */
@Service("CstCustomerLnServiceImpl")
public class CustomerLnServiceImpl implements CustomerLnService {


    private static final Logger LOG = LoggerFactory.getLogger(CustomerLnServiceImpl.class);

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    /* Api 호출 URL */
    @Value("${api.bo.url}")
    private String boApiUrl;

    /* dsp 호출 URL */
    @Value("${api.dsp.url}")
    private String dspApiUrl;

    /* web.domain URL */
    @Value("${web.domain}")
    private String webDomain;

    private final ObjectMapper objectMapper = new ObjectMapper();


	   /**
	    * @param customerLoginNoSVO
	    * @return CustomerLoginNoRVO
	    */
	   @Override
	   public CustomerLoginNoRVO searchCustomerType04(CustomerLoginNoSVO customerLoginNoSVO) throws RestException {
		   
		   CustomerLoginNoRVO customerLoginNoRVO = new CustomerLoginNoRVO();

	       try {
	    	   
	           RestResponse<CustomerLoginNoRVO> restResponse 
	           	= ((ResponseEntity<RestResponse<CustomerLoginNoRVO>>) restUtil.sendPOSTRestFul(
	           			                                                               ordApiUrl + "/customer/searchCustomerType04"
	           			                                                             , customerLoginNoSVO
	           			                                                             , RestResponse.class
	           			                                                             , restUtil.getHeader())).getBody();

	           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
	        	   customerLoginNoRVO = objectMapper.convertValue(restResponse.getData(), CustomerLoginNoRVO.class);
	           }
	           
	       } catch (ResourceAccessException e) {
	           if (e.getCause() instanceof RestException) {
	               throw (RestException) e.getCause();
	           } else {
	               throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	           }
	       } catch (Exception e) {
	           throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	       }
	       return customerLoginNoRVO;
	   }  


	   /**
	    * {@inheritDoc}
	    *
	    * @author goldfish
	    * @since 2019. 9. 25.
	    * @param customerLoginNoSVO
	    * @return
	    * @throws RestException
	    */
		@Override
		public CustomerLoginNoRVO searchLoginNoCustomerInfo(CustomerLoginNoSVO customerLoginNoSVO) throws RestException {
			// TODO Auto-generated method stub
			
			CustomerLoginNoRVO customerLoginNoRVO = new CustomerLoginNoRVO();

			try {
		   
				RestResponse<CustomerLoginNoRVO> restResponse 
					= ((ResponseEntity<RestResponse<CustomerLoginNoRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchLoginNoCustomerInfo"
					       			                                                             , customerLoginNoSVO
					       			                                                             , RestResponse.class
					       			                                                             , restUtil.getHeader())).getBody();

				if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
					customerLoginNoRVO = objectMapper.convertValue(restResponse.getData(), CustomerLoginNoRVO.class);
				}
	 
			}catch(ResourceAccessException e) {
				if (e.getCause() instanceof RestException) {
					throw (RestException) e.getCause();
				}else{
					throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
				}
			}catch(Exception e) {
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
			}
			return customerLoginNoRVO;
		}   

	   
		/**
		 * {@inheritDoc}
		 *
		 * @author goldfish
		 * @since 2019. 9. 25.
		 * @param customerLoginNoSVO
		 * @return
		 * @throws RestException
		 */
	   @Override
	   public CustomerLoginNoRVO joinCustomerLoginNo(CustomerLoginNoSVO customerLoginNoSVO) throws RestException {
		   
		   CustomerLoginNoRVO customerLoginNoRVO = new CustomerLoginNoRVO();

		   CommonUtil.setSystemId(customerLoginNoSVO);


		   try {
	    	   
	    	   RestResponse<CustomerLoginNoRVO> restResponse  
	           	= ((ResponseEntity<RestResponse<CustomerLoginNoRVO>>) restUtil.sendPOSTRestFul(
	           			                                                               ordApiUrl + "/customer/joinCustomerLoginNo"
	           			                                                             , customerLoginNoSVO
	           			                                                             , RestResponse.class
	           			                                                             , restUtil.getHeader())).getBody();

	           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
	        	   customerLoginNoRVO = objectMapper.convertValue(restResponse.getData(), CustomerLoginNoRVO.class);
	           }
	           
	       } catch (ResourceAccessException e) {
	           if (e.getCause() instanceof RestException) {
	               throw (RestException) e.getCause();
	           } else {
	               throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	           }
	       } catch (Exception e) {
	           throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	       }
	       return customerLoginNoRVO;
	   }
	   
	   @Override
	   public CustomerLoginNoRVO loginNoUpdate(CustomerLoginNoSVO customerLoginNoSVO) throws RestException {
		   
		   CustomerLoginNoRVO customerLoginNoRVO = new CustomerLoginNoRVO();

		   CommonUtil.setSystemId(customerLoginNoSVO);

	       try {
	    	   
	    	   RestResponse<CustomerLoginNoRVO> restResponse  
	           	= ((ResponseEntity<RestResponse<CustomerLoginNoRVO>>) restUtil.sendPOSTRestFul(
	           			                                                               ordApiUrl + "/customer/loginNoUpdate"
	           			                                                             , customerLoginNoSVO
	           			                                                             , RestResponse.class
	           			                                                             , restUtil.getHeader())).getBody();

	           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
	        	   customerLoginNoRVO = objectMapper.convertValue(restResponse.getData(), CustomerLoginNoRVO.class);
	        	   customerLoginNoRVO.setErrCode("0000");
	           }else {
	        	   customerLoginNoRVO.setErrCode("9999");
	           }
	           
	       } catch (ResourceAccessException e) {
	           if (e.getCause() instanceof RestException) {
	               throw (RestException) e.getCause();
	           } else {
	               throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	           }
	       } catch (Exception e) {
	           throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	       }
	       return customerLoginNoRVO;
	   }   




}
