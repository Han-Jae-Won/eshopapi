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

package com.kth.nkshop.emc.dsp.web.service;

import java.util.List;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerGradeRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerGradeStandardRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO;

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

public interface CustomerService {

    /**
     * @param customerSvo
     * @return
     */
    RestResponse<CustomerRVO> getCustomer(CustomerFindCstIdSVO customerSvo);

    /**
     * @return
     */
    RestResponse<List<CustomerGradeRVO>> getCustomerGrade(GradeBenefitSVO gradeBenefitSvo);

    /**
     * @param gradeBenefitSvo
     * @return
     */
    RestResponse<CustomerGradeStandardRVO> getCustomerGradeStandard(GradeBenefitSVO gradeBenefitSvo);

}
