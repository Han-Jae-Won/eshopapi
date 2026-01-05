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

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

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
public class ServletInitializer extends SpringBootServletInitializer {

    /**
     * Spring application configure method(자동 생성 메소드)
     */
	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		return application.sources(NkshopEmcCstordApiApplication.class);
	}

}
