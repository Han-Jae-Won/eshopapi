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

package com.kth.nkshop.emtc.cstord.api.controller;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.service.PromotionService;
import com.kth.nkshop.emtc.cstord.api.service.SnsAuthService;
import com.kth.nkshop.emtc.cstord.api.service.impl.CustomerLnServiceImpl;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerLoginNoRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerLoginNoSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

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

@RestController
@RequestMapping(value = "/api/customer")
@Api(value = "/customer", description = "회원정보")
public class CustomerLnController extends DefaultAPIController{

    private static final Logger LOG = LoggerFactory.getLogger(CustomerLnController.class);

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private CustomerLnServiceImpl customerLnService;

    @Autowired
    SnsAuthService snsAuthService;
    
    @Autowired
    PromotionService promotionService; 

    /**
    *
    * @param customerSVO
    * @param bindingResult
    * @return
    * @throws RestException
    */
   @ApiOperation(value = "WEB회원ID 회원정보 조회", notes = "회원정보를 조회합니다.")
   @RequestMapping(value = "/searchCustomerType04", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "회원정보 조회")
   })
   @ResponseBody
   public RestResponse<CustomerLoginNoRVO> searchCustomerType04(@Valid @RequestBody CustomerLoginNoSVO customerLoginNoSVO, BindingResult bindingResult) throws RestException{
       LOG.info("customerLoginNoSVO: " + customerLoginNoSVO);

   checkValidation(bindingResult);

   CustomerLoginNoRVO customerLoginNoRVO = customerLnService.searchCustomerType04(customerLoginNoSVO);
   RestResponse<CustomerLoginNoRVO> restResponse = new RestResponse<CustomerLoginNoRVO>();

   if(customerLoginNoRVO != null) {
       restResponse.setResultCode(HttpStatus.OK.toString());
       restResponse.setResultMessage("정상적으로 처리되었습니다.");
       restResponse.setData(customerLoginNoRVO);
   }else{
       //throw new RestException(HttpStatus.NOT_FOUND, "회원정보가 존재하지 않습니다.");
   restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
   restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
       }

       return restResponse;
   }  
   
   	
   	/**
   	 * 고객번호 기준으로 회원정보를 구합니다.
   	 * 
   	 * @author goldfish
   	 * @since 2019. 9. 25.
   	 * @param customerLoginNoSVO
   	 * @param bindingResult
   	 * @return
   	 * @throws RestException
   	 */
 	@ApiOperation(value = "고객ID 회원정보 조회", notes = "회원정보를 조회합니다.")
 	@RequestMapping(value = "/searchLoginNoCustomerInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
 	@ApiResponses({
 		@ApiResponse(code = 200, message = "회원정보 조회")
 	})
 	@ResponseBody
 	public RestResponse<CustomerLoginNoRVO> searchLoginNoCustomerInfo(@Valid @RequestBody CustomerLoginNoSVO customerLoginNoSVO, BindingResult bindingResult) throws RestException{
 		LOG.info("customerLoginNoSVO: " + customerLoginNoSVO);
 		
 		checkValidation(bindingResult);
 		
 		
 		CustomerLoginNoRVO customerLoginNoRVO = new CustomerLoginNoRVO();
 		
 		if( "loginCert".equals(StringUtil.null2void(customerLoginNoSVO.getPmode())) 
 				|| "loginCertDefault".equals(StringUtil.null2void(customerLoginNoSVO.getPmode()))
 				|| "loginNoFind".equals(StringUtil.null2void(customerLoginNoSVO.getPmode())) ) {
 			customerLoginNoRVO = customerLnService.searchLoginNoCustomerInfoTp2(customerLoginNoSVO);
 		}else {
 			customerLoginNoRVO = customerLnService.searchLoginNoCustomerInfo(customerLoginNoSVO);
 		}
 		
 		if( customerLoginNoRVO == null ) {
 			customerLoginNoRVO = new CustomerLoginNoRVO();
 		}
 		
 		RestResponse<CustomerLoginNoRVO> restResponse = new RestResponse<CustomerLoginNoRVO>();
 		
 		restResponse.setResultCode(HttpStatus.OK.toString());
 		restResponse.setResultMessage("정상적으로 처리되었습니다.");
 		restResponse.setData(customerLoginNoRVO);
 		
 		return restResponse;
 	}
 	
 	/**
 	 * 회원가입 - 로그인번호
 	 * 
 	 * @author goldfish
 	 * @since 2019. 9. 25.
 	 * @param customerLoginNoSVO
 	 * @param bindingResult
 	 * @return
 	 * @throws RestException
 	 */
 	@ApiOperation(value = "로그인번호_회원가입", notes = "로그인번호를 등록합니다.")
 	@RequestMapping(value = "/joinCustomerLoginNo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
 	@ApiResponses({
 		@ApiResponse(code = 200, message = "회원정보 조회")
 	})
 	@ResponseBody
 	public RestResponse<CustomerLoginNoRVO> joinCustomerLoginNo(@Valid @RequestBody CustomerLoginNoSVO customerLoginNoSVO, BindingResult bindingResult) throws RestException{
 		LOG.info("customerLoginNoSVO: " + customerLoginNoSVO);
 	
 		checkValidation(bindingResult);
 		
 		RestResponse<CustomerLoginNoRVO> restResponse = new RestResponse<CustomerLoginNoRVO>();
 		
 		ObjectMapper objectMapper = new ObjectMapper();// customerLoginNoSVO.setLoginNoNew("")
 		CustomerLoginNoRVO customerLoginNoRVO = objectMapper.convertValue(customerLoginNoSVO, CustomerLoginNoRVO.class);
 	
 		if (customerLnService.joinCustomerLoginNo(customerLoginNoSVO)) {
 			restResponse.setResultCode(HttpStatus.OK.toString());
 			restResponse.setResultMessage("정상적으로 처리되었습니다.");
 			restResponse.setData(customerLoginNoRVO);
 			
 			// 프로모션 리워드 지급여부판단(쿠폰, 적립금)
 	        EventValidationSVO eventSVO = new EventValidationSVO();
 	        eventSVO.setInstprId(customerLoginNoSVO.getInstprId());
 	        eventSVO.setMdfprId(customerLoginNoSVO.getMdfprId());
 	        eventSVO.setCstId(customerLoginNoSVO.getCustId());
 	        eventSVO.setCstPstnClsCd("30");
 	        eventSVO.setBhvrTpDtlCd("11");
 	        eventSVO.setCstGdTpCd("131");
 	        promotionService.provideReward(eventSVO);
 	        
 			//return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
 		}else {
 			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
 			restResponse.setResultMessage("처리되지 않았습니다.");
 			restResponse.setData(customerLoginNoRVO);
 			//return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
 		}
 		
 		return restResponse;
 	}  
 	
 	
 	@ApiOperation(value = "로그인번호_비밀번호 변경", notes = "로그인번호를 변경합니다.")
 	@RequestMapping(value = "/loginNoUpdate", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
 	@ApiResponses({
 		@ApiResponse(code = 200, message = "회원정보 조회")
 	})
 	@ResponseBody
 	public RestResponse<CustomerLoginNoRVO> loginNoUpdate(@Valid @RequestBody CustomerLoginNoSVO customerLoginNoSVO, BindingResult bindingResult) throws RestException{
 		LOG.info("customerLoginNoSVO: " + customerLoginNoSVO);
 	
 		checkValidation(bindingResult);
 		
 		RestResponse<CustomerLoginNoRVO> restResponse = new RestResponse<CustomerLoginNoRVO>();
 		
 		ObjectMapper objectMapper = new ObjectMapper();
 		//CustomerLoginNoRVO customerLoginNoRVO = objectMapper.convertValue(customerLoginNoSVO, CustomerLoginNoRVO.class);
 		CustomerLoginNoRVO customerLoginNoRVO = new CustomerLoginNoRVO();
 	
 		if (customerLnService.loginNoUpdate(customerLoginNoSVO)) {
 			restResponse.setResultCode(HttpStatus.OK.toString());
 			restResponse.setResultMessage("정상적으로 처리되었습니다.");
 			restResponse.setData(customerLoginNoRVO);
 			//return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
 		}else {
 			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
 			restResponse.setResultMessage("처리되지 않았습니다.");
 			restResponse.setData(customerLoginNoRVO);
 			//return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
 		}
 		
 		return restResponse;
 	}  	
     
    
    
    
}
