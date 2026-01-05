/**
DefaultAPIController * [KShopping] version [1.0.0]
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

package com.kth.nkshop.emtc.cstord.api.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.TestService;

/**
 * Test를 위해 임의로 생성한 controller class
 * 
 * @author changhohur
 * @since 2018.10.29
 * @version 1.0.0
 * @see
 * 
 * <pre>
 * << 개정이력(Modification information) >>
 * 
 *  수정일      수정자        수정내용
 * ----------    ---------      ------------
 * 2018.10.29  changhohur       최초작성
 * </pre>
 */

@RestController
public class TestApiController extends DefaultAPIController{

      private static final Logger LOG = LoggerFactory.getLogger(TestApiController.class);
      
      @Autowired
      private TestService testService;
      
      /**
       * 
       * @param reqParam
       * @return
       * @throws RestException
       */
      @RequestMapping(value="/dspdbcontest", method=RequestMethod.POST)
      public String dspdbcontest() throws RestException {


          LOG.debug("아 또~~!??");

          LOG.debug("한번더 테스트. 정상파일 포함");

          testService.getDspDbConnetTest();
          return "success"; 
      }
      
      @RequestMapping(value="/testestest", method=RequestMethod.POST)
      public void testestest() throws RestException {
          LOG.debug("새로 만든 api 테스트");
      }
      
      
      @RequestMapping(value="/conflicTest", method=RequestMethod.POST)
      public String conflicTest() throws RestException {
          LOG.debug("새로운 api 가 필요했다니...");
          return "conflict";
      }
}
