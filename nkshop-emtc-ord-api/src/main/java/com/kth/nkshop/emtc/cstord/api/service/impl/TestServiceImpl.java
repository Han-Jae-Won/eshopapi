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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.kth.nkshop.emtc.cstord.api.dao.dspdb.TestReadonlyMapper;
import com.kth.nkshop.emtc.cstord.api.dao.dspdbwritable.TestWritableMapper;
import com.kth.nkshop.emtc.cstord.api.service.TestService;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * [class 설명] 
 *
 * @author user
 * @since 2019. 2. 11.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 2. 11.    user        최초작성
 *      </pre>
 */
@Service
public class TestServiceImpl implements TestService {
    
    private static final Logger LOG = LoggerFactory.getLogger(TestServiceImpl.class);
    
    @Autowired
    private TestReadonlyMapper testReadonlyMapper;
    
    @Autowired
    private TestWritableMapper testWritableMapper;

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.TestService#getDspDbConnetTest()
     */
    @Override
    public void getDspDbConnetTest() {
        
        testReadonlyMapper.updateTest();
        
        LOG.debug("한번더 머지 테스트. 정상파일 포함");
        LOG.debug(">>>>> [TEST] Readonly Test=[{}]", testReadonlyMapper.selectNow());
        LOG.debug(">>>>> [TEST] Writable Test=[{}]", testWritableMapper.selectTest1());
        
    }

}
