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

import java.util.List;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindRVO;
import com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

/**
 * [class 설명]
 *
 * @author theonesangdy
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.08    theonesangdy        최초작성
 * 2019.03.19    이세훈          목록조회, 삭제
 *      </pre>
 * @since 2019.03.08
 */
public interface EmployessService {

    /**
     * @param email
     * @return
     * @throws RestException
     */
    EmployeeFindRVO checkDupEmployeeMail(String email) throws RestException;

    /**
     * @param employeeFindSVO
     * @return
     * @throws RestException
     */
    boolean updateEmYn(EmployeeFindSVO employeeFindSVO) throws RestException;

    /**
     * @param employeeFindSVO
     * @return
     * @throws RestException
     */
    boolean withdrawal(EmployeeFindSVO employeeFindSVO) throws RestException;
    
    /**
     * @param List<CommCodeVO> 
     * @return
     * @throws RestException
     */
    List<CommCodeVO> baseExempDmList() throws RestException; 

}
