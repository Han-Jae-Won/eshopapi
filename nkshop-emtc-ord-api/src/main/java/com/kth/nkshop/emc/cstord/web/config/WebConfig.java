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

package com.kth.nkshop.emc.cstord.web.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.mobile.device.DeviceResolverRequestFilter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import com.kth.nkshop.emc.common.web.EcMcRewriteFilter;
import com.kth.nkshop.emc.common.web.RequestAllianceInterceptor;
import com.kth.nkshop.emc.common.web.RequestCheckFilter;
import com.kth.nkshop.emc.common.web.RequestCheckInterceptor;
import com.kth.nkshop.emc.common.web.RequestUriInterceptor;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2019. 3. 11.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 3. 11.    pecman        최초작성
 *      </pre>
 */

@Configuration
public class WebConfig implements WebMvcConfigurer {

    //    @Bean
    public FilterRegistrationBean<EcMcRewriteFilter> ecMcFilter() {
        return new FilterRegistrationBean<EcMcRewriteFilter>(new EcMcRewriteFilter());
    }

    //@Bean
    public FilterRegistrationBean<RequestCheckFilter> requestCheckFilter() {
        return new FilterRegistrationBean<RequestCheckFilter>(new RequestCheckFilter());
    }

    // @Bean // Filter로 변경
    // public DeviceResolverHandlerInterceptor deviceResolverHandlerInterceptor() {
    //     return new DeviceResolverHandlerInterceptor();
    // } 

    @Bean
    public RequestCheckInterceptor RequestCheckInterceptor() {
        return new RequestCheckInterceptor();
    }

    @Bean
    public RequestUriInterceptor requestUriInterceptor() {
        return new RequestUriInterceptor();
    }

    @Bean
    public RequestAllianceInterceptor requestAllianceInterceptor() {
        return new RequestAllianceInterceptor();
    }

    /**
     * Spring Security Filter보다 먼저 실행해서 Device 정보를 설정하기 위해 Interceptor -> Filter로 변경
     */
    @Bean
    public FilterRegistrationBean<DeviceResolverRequestFilter> deviceResolverRequestFilter() {
        FilterRegistrationBean<DeviceResolverRequestFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new DeviceResolverRequestFilter());
        registrationBean.addUrlPatterns("/*"); // 모든 요청에 대해 필터 적용
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE); // 필터 체인에서 가장 높은 우선순위로 실행
        return registrationBean;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // KSHOPSR-13348 세션유실 이슈 대응
        String[] loginCheckUri = new String[]{
                "/**/gdas/rmd/add"
                , "/**/promotion/provideCoupon"
                , "/**/promotion/providePoint"
                , "/**/promotion/entryPromotion/valid"
                , "/**/promotion/gradeCouponIssue"
                , "/**/promotion/provideGradeCoupon"
                , "/**/deliveryAddresstDetailModify"
                , "/**/upadteChangeUniPassNum"
                , "/**/deleteChangeUniPassNum"
                , "/**/uniPassNumCheck/**"
                , "/**/mdyKtGrp3rdInfAg"
                , "/**/updateBirthDay"
                , "/**/rmdPrdRcvConfirm"
                , "/**/promotion/provideCoupons"
        };

        // 제휴사 URL 체크
        String[] allianceCheckUri = new String[]{
                "/**/alliance/orderSheet"
                , "/**/alliance/orderList"
                , "/**/alliance/orderDetail"
                , "/**/alliance/orderCancel"
                , "/**/alliance/orderReturn"
                , "/**/alliance/orderExchange"
                , "/**/alliance/claimSheet"
                , "/**/alliance/orderComplete"
        };
        // registry.addInterceptor(new DeviceResolverHandlerInterceptor());
        registry.addInterceptor(new RequestCheckInterceptor());
        registry.addInterceptor(requestUriInterceptor()).addPathPatterns(loginCheckUri);
        registry.addInterceptor(requestAllianceInterceptor()).addPathPatterns(allianceCheckUri);
    }

}
