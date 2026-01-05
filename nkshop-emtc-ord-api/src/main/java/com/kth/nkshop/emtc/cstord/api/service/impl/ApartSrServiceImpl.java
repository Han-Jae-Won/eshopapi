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

import com.kth.nkshop.emtc.cstord.api.dao.maindb.ApartSrMapper;
import com.kth.nkshop.emtc.cstord.api.service.ApartSrService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * [class 설명]
 *
 * @author 20130077
 * @since 2024.06.04
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2024.06.04    20130077        최초작성
 *      </pre>
 */

@Service
public class ApartSrServiceImpl implements ApartSrService {
    
    @Autowired
    private ApartSrMapper apartSrMapper;

    @Override
    public boolean isNotExist(String srId) {        
        return apartSrMapper.selectSr(srId) == 0;
    }
    
    @Override
    public boolean isRegistered(String srId) {        
        return apartSrMapper.selectRegisteredSr(srId) > 0;        
    }

    @Override
    public boolean isExpired(String srId) {        
        return apartSrMapper.selectExpiredSr(srId) > 0;
    }
    
}
