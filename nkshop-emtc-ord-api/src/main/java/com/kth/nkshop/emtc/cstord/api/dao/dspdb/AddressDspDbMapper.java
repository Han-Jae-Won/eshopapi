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

package com.kth.nkshop.emtc.cstord.api.dao.dspdb;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;

/**
 * [class 설명] 
 *
 * @author sehun
 * @since 2019. 5. 27.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 27.    sehun        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface AddressDspDbMapper {

    int selectDeliveryAddressCnt(CustomerDeliveryAddressSVO customerDeliveryAddressSVO);
    
    List<CustomerDeliveryAddressDetailRVO> selectDeliveryAddresstList(CustomerDeliveryAddressSVO customerDeliveryAddressSVO);
    
    List<CustomerDeliveryAddressDetailRVO> selectLatelyAddresstList(CustomerDeliveryAddressSVO customerDeliveryAddressSVO);
}
