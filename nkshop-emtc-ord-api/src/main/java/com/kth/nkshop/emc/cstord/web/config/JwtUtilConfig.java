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

import java.io.IOException;
import org.apache.commons.codec.DecoderException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import com.kth.nkshop.emc.common.auth.JwtConfig;
import com.kth.nkshop.emc.common.auth.TokenService;
import com.kth.nkshop.emc.common.util.JwtUtil;

/**
 * JWT 인증 관련 UTIL 설정하는 클래스
 * 
 * @author changhohur
 * @since 2019.01.02
 * @version 1.0.0
 * @see
 * 
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *  수정일      수정자        수정내용
 * ----------    ---------      ------------
 * 2018.10.14  changhohur       최초작성
 *      </pre>
 */

@Configuration
public class JwtUtilConfig {
    
    /* keystore file path */
    @Value("${emtc.keystore.path}")
    private String keyStorePath;
    
    @Autowired
    TokenService tokenService;

    /* Jwt 환경 설정을 위한 클래스 등록 */
    @Bean(name = "jwtConfig")
    @Profile("local")
    public JwtConfig jwtConfigLocal() throws DecoderException, IOException {
        JwtConfig jwtConfig = new JwtConfig(keyStorePath);
        
        jwtConfig.setLocalTest(true)
                .loginProcessUrl("/auth/loginProcess")
                .loginPageUrl("/loginPage")
                .loginFailureUrl("/loginPage")
                .addAuthRequest("/**/auth/**", "USER");

        return jwtConfig;
    }
    
    /* Jwt 환경 설정을 위한 클래스 등록 */
    @Bean(name = "jwtConfig")
    @Profile("!local")
    public JwtConfig jwtConfig() throws DecoderException, IOException {
        JwtConfig jwtConfig = new JwtConfig(keyStorePath);
        
        jwtConfig.loginProcessUrl("/auth/loginProcess")
                .loginPageUrl("/loginPage")
                .loginFailureUrl("/loginPage")
                .addAuthRequest("/**/auth/**", "USER");

        return jwtConfig;
    }
    
    /**
     * JWT UTIL 클래스를 메소드
     * 
     * @return JwtUtil
     * @throws IOException 
     * @throws DecoderException 
     */
    @Bean(name = "jwtUtil")
    public JwtUtil jwtUtilConfig() throws DecoderException, IOException{
          return new JwtUtil(jwtConfig());
    }

}
