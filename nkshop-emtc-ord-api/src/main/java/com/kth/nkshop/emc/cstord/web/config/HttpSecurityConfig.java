/**
 * [KShopping] version [1.0.0]
 *
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 * This is a proprietary software of kth corp, and you may not use this file except in compliance
 * with license agreement with kth corp. Any redistribution or use of this software, with or without
 * modification shall be strictly prohibited without prior written approval of kth corp, and the
 * copyright notice above does not evidence any actual or intended publication of such software.
 *
 */
package com.kth.nkshop.emc.cstord.web.config;

import com.kth.nkshop.emc.common.util.CommonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.kth.nkshop.emc.common.auth.JwtConfig;
import com.kth.nkshop.emc.common.auth.JwtTokenAuthenticationFilter;
import com.kth.nkshop.emc.common.auth.JwtUsernamePasswordAuthenticationFilter;
import com.kth.nkshop.emc.common.auth.NkshopLogoutSuccessHandler;
import com.kth.nkshop.emc.common.auth.TokenService;
import com.kth.nkshop.emc.common.util.JwtUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.UserInfoService;

import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;

/**
 * 폼 인증 & JWT 인증 관련 security 설정하는 클래스
 *
 * @author stkim7
 * @since 2018.10.14
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *  수정일      수정자        수정내용
 * ----------    ---------      ------------
 * 2018.10.14  stkim7       최초작성
 *      </pre>
 */

@Slf4j
@EnableWebSecurity
public class HttpSecurityConfig extends WebSecurityConfigurerAdapter {

    /* Logger */
    private final static Logger LOG = LoggerFactory.getLogger(HttpSecurityConfig.class);

    @Autowired
    TokenService tokenService;

    @Autowired
    JwtConfig jwtConfig;

    @Autowired
    JwtUtil jwtUtil;

    @Autowired
    UserInfoService userInfoService;

    @Autowired
    private RestUtil restUtil;


    @Bean
    public LogoutSuccessHandler logoutSuccessHandler() {
        return new NkshopLogoutSuccessHandler(tokenService, jwtUtil);
    }

    /**
     * 인증 설정을 위한 메소드
     */
    @Override
    protected void configure(HttpSecurity http) {
        try {
            http.cors().and().csrf().disable().authorizeRequests().anyRequest().permitAll().and()
                    .headers().frameOptions().sameOrigin().and()
                    .addFilter(new JwtUsernamePasswordAuthenticationFilter(tokenService, authenticationManager(),
                            jwtConfig, userInfoService, restUtil))
                    .addFilterAfter(new JwtTokenAuthenticationFilter(tokenService, jwtConfig, userInfoService),
                            UsernamePasswordAuthenticationFilter.class)
                    .logout()
                    .logoutUrl("/web/logout")
                    .logoutSuccessHandler(logoutSuccessHandler())
                    /*.and()
                    .sessionManagement()
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                    .sessionFixation().none()*/
            ;
            http.headers().frameOptions().disable();
        } catch (Exception e) {
            log.error("", e);
        }
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));

        if (activeProfile.contentEquals("local") || activeProfile.contentEquals("dev") ) { // local, dev 환경일때
            return request -> {
                String origin = request.getHeader("Origin");
                CorsConfiguration config = new CorsConfiguration();

                if (origin != null && origin.matches("^https?://([a-zA-Z0-9-]+\\.)*kshop\\.co\\.kr(:\\d+)?$")){
                    config.setAllowedOrigins(Arrays.asList(origin));
                    config.setAllowCredentials(true);
                }
                else {
                    config.setAllowedOrigins(Arrays.asList("*"));
                    config.setAllowCredentials(false);
                }

                config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "OPTIONS", "HEAD"));
                config.addAllowedHeader("*");
                config.setMaxAge(3600L);
                return config;
            };
        } else { // 그 외 환경
            UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
            source.registerCorsConfiguration("/**", new CorsConfiguration().applyPermitDefaultValues());
            return source;
        }
    }

}

