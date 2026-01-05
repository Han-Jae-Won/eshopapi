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

import com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindRVO;
import com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;
import java.util.List;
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
@Mapper
@Repository
public interface EmployeeMapper {

    /**
     * @param employeeFindSVO
     * @return
     */
    EmployeeFindRVO searchEmployee(@Valid EmployeeFindSVO employeeFindSVO);

    /**
     * @param employeeFindSVO
     * @return
     */
    EmployeeFindRVO getEmployeeExist(@Valid EmployeeFindSVO employeeFindSVO);
    
    /**
     * @param employeeFindSVO
     * @return
     */
    EmployeeFindRVO getEmployeeExist2(@Valid EmployeeFindSVO employeeFindSVO);

    /**
     * @param employeeFindSVO
     */
    void updateEmYn(@Valid EmployeeFindSVO employeeFindSVO);

    /**
     * @param email
     * @return
     */
    EmployeeFindRVO searchEmEmail(String email);

    /**
     * @param email
     * @return
     */
    int searchEmEmailCnt(String email);

    void updateOrdRcvInfo(@Valid EmployeeFindSVO employeeFindSVO);
    
    /**
     * @param List<CommCodeVO>
     * @return
     */
    List<CommCodeVO> getBaseExempDmList();
}
