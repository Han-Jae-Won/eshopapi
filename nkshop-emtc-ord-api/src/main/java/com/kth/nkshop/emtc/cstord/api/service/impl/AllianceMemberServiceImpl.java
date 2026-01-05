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

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.AllianceMemberMapper;
import com.kth.nkshop.emtc.cstord.api.service.AllianceMemberService;

/**
 * [class 설명] 
 *
 * @author seo9093
 * @since 2019. 5. 10.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 10.    seo9093        최초작성
 *      </pre>
 */
@Service
public class AllianceMemberServiceImpl implements AllianceMemberService {
    /* Logger */
    private static final Logger logger = LoggerFactory.getLogger(AllianceMemberService.class);
    
    @Autowired
    private AllianceMemberMapper memberMapper;
    
    @Override
    public Map<String, Object> getReceiverHp(String custNo) throws RestException{
        Map<String, Object> resultMap = memberMapper.getReceiverHp(custNo);
        return resultMap;
    }
}
