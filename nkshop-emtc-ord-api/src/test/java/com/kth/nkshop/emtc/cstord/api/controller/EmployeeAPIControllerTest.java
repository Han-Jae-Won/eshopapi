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

package com.kth.nkshop.emtc.cstord.api.controller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
//import static org.junit.jupiter.api.Assertions.*;
//import org.junit.jupiter.api.Test;
//import org.junit.runner.RunWith;

/**
 * [class 설명] 
 *
 * @author ideapad
 * @since 2019. 2. 27.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 2. 27.    ideapad        최초작성
 *      </pre>
 */
@SpringBootApplication
class EmployeeAPIControllerTest {

    private static final Logger log = LoggerFactory.getLogger(MessageController.class);
    
    @Autowired
    private Aes256Cipher cipher;
    
//    @Test
//    void test() {
//        log.info(cipher.encrypt("Not yet implemented"));
//    }

}
