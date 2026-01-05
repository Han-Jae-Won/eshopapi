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

package com.kth.nkshop.emtc.cstord.api.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.validation.Validator;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2018. 12. 18.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 18.    pecman        최초작성
 *      </pre>
 */

@Configuration
public class MessageConfig implements WebMvcConfigurer {

    @Bean
    public MessageSource messageSource(){
        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        messageSource.setBasenames("message/messages","message/validator", "message/test");
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }
    
    @Bean 
    public LocalValidatorFactoryBean validator() { 
        LocalValidatorFactoryBean localValidatorFactoryBean = new LocalValidatorFactoryBean(); 
        localValidatorFactoryBean.setValidationMessageSource(messageSource()); 
        return localValidatorFactoryBean; 
    } 
    
    @Override 
    public Validator getValidator() { 
        return validator(); 
    }

}
