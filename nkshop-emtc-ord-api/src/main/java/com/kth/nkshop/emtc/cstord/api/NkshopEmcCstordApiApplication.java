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
package com.kth.nkshop.emtc.cstord.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;

/**
 * Spring boot application (자동 생성 클래스)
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

@EnableAutoConfiguration(exclude = {
        SecurityAutoConfiguration.class, 
        DataSourceAutoConfiguration.class, 
        DataSourceTransactionManagerAutoConfiguration.class,
        RedisAutoConfiguration.class})
@SpringBootApplication
@EnableCaching
@ComponentScan({"com.kth.nkshop.emtc.cstord", "com.kth.nkshop.emc.common"
                , "com.kth.nkshop.emc.cstord"
                , "com.kth.nkshop.emc.datacache.config"
                , "com.kth.nkshop.emc.datacache.cacheable.config"
                , "com.kth.nkshop.emc.datacache.web.cst"
                , "com.kth.nkshop.emc.datacache.web.dsp"
})
public class NkshopEmcCstordApiApplication {

      /**
       * main 메소드 (자동 생성 메소드)
       * @param args
       */
	public static void main(String[] args) {
		SpringApplication.run(NkshopEmcCstordApiApplication.class, args);
	}
}
