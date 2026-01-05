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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.DeliveryAddressMapper;
import com.kth.nkshop.emtc.cstord.api.service.DeliveryAddressService;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 2. 8.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 2. 8.    JoHyunChul        최초작성
 *      </pre>
 */

@Service
public class DeliveryAddressServiceImpl implements DeliveryAddressService {
    @Autowired
    DeliveryAddressMapper deliveryAddressMapper;
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.DeliveryAddressService#getDeliveryAreaType(java.lang.String)
     */
    @Override
    public String getDeliveryAreaType(String zipcode) throws RestException {
        return deliveryAddressMapper.getDeliveryAreaType(zipcode);
    }

}
