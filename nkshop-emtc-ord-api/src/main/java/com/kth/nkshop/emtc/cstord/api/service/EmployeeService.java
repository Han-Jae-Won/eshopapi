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

package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindRVO;
import com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindSVO;

import javax.validation.Valid;

/**
 * [class 설명]
 *
 * @author jojosale99
 * @since 2019.02.25.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.02.25.    jojosale99        최초작성
 *      </pre>
 */

public interface EmployeeService {

    /**
     * @param employeeFindSVO
     * @return
     * @throws RestException
     */
    boolean updateEmYn(@Valid EmployeeFindSVO employeeFindSVO) throws RestException;

    /**
     * @param email
     * @return
     */
    int getEmployeeEmailCnt(String email) throws RestException;

    /**
     * @param employeeFindSVO
     * @return
     */
    boolean withdrawal(@Valid EmployeeFindSVO employeeFindSVO) throws RestException;

    /**
     * @param deEamil
     */
    void deleteEmployessAuth(String deEamil, EmployeeFindSVO employeeFindSVO) throws RestException;

    /**
     * @param email
     * @return
     * @throws RestException
     */
    EmployeeFindRVO searchEmployeeEmail(String email) throws RestException;

}
