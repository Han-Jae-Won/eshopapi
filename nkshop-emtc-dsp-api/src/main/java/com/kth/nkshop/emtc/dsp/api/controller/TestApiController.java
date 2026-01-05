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
package com.kth.nkshop.emtc.dsp.api.controller;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.cst.EmployeeVo;
import com.kth.nkshop.emtc.dsp.api.service.TestService;

/**
 * Test를 위해 임의로 생성한 controller class
 * 
 * @author stkim7
 * @since 2018.10.29
 * @version 1.0.0
 * @see
 * 
 * <pre>
 * << 개정이력(Modification information) >>
 * 
 *  수정일      수정자        수정내용
 * ----------    ---------      ------------
 * 2018.10.29  stkim7       최초작성
 * </pre>
 */

@RestController
public class TestApiController {
    private static final Logger LOG = LoggerFactory.getLogger(TestApiController.class);
    
    @Autowired
    private TestService testService;
    
    @RequestMapping(value="/testcache/{nowkey}", method=RequestMethod.GET)
    public String test1(@PathVariable("nowkey") String param) throws RestException {
        
        
        return testService.getDataTest(param);
    }
    
    /**
     * 
     * @param reqParam
     * @return
     * @throws RestException
     */
    @RequestMapping(value="/testTx/{name}", method=RequestMethod.GET)
    public String testTx(@PathVariable("name") String name) throws RestException {
          
          testService.updateMultiTable(name);
          
          return "success"; 
    }
}
