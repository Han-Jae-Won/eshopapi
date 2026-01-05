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

package com.kth.nkshop.emc.dsp.web.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.dsp.web.service.CustomerService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerGradeRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerGradeStandardRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO;

import lombok.extern.slf4j.Slf4j;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 5. 8.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 8.    JoHyunChul        최초작성
 *      </pre>
 */

@Slf4j
@Service("DspCustomerServiceImpl")
public class CustomerServiceImpl implements CustomerService {
    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String custordApiUrl;
    
    @Autowired
    private RestUtil restUtil;
    
    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emc.dsp.web.service.CustomerService#getCustomer(com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO)
    */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<CustomerRVO> getCustomer(CustomerFindCstIdSVO customerSvo) {
        RestResponse<CustomerRVO> response = null;
        
        try {
            response = (RestResponse<CustomerRVO>) restUtil.sendPOSTRestFul(custordApiUrl + "/customer/searchCustomerByCstId", customerSvo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            log.warn(e.getMessage(), e);
        }
        return response;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.CustomerService#getCustomerGrade()
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<CustomerGradeRVO>> getCustomerGrade(GradeBenefitSVO gradeBenefitSvo) {
        RestResponse<List<CustomerGradeRVO>> response = null;
        
        try {
            response = (RestResponse<List<CustomerGradeRVO>>) restUtil.sendPOSTRestFul(custordApiUrl + "/customer/searchCustomerGrade", gradeBenefitSvo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            log.warn(e.getMessage(), e);
        }
        return response;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.CustomerService#getCustomerGradeStandard(com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<CustomerGradeStandardRVO> getCustomerGradeStandard(GradeBenefitSVO gradeBenefitSvo) {
        RestResponse<CustomerGradeStandardRVO> response = null;
        
        try {
            response = (RestResponse<CustomerGradeStandardRVO>) restUtil.sendPOSTRestFul(custordApiUrl + "/customer/searchGradeStandard", gradeBenefitSvo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            log.warn(e.getMessage(), e);
        }
        return response;
    }
}
