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

import java.io.IOException;
import java.security.InvalidKeyException;
import org.apache.commons.codec.DecoderException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.common.encrypt.PayboocAes256Cipher;
import com.kth.nkshop.emc.common.encrypt.Sha512PasswordEncoder;

@Configuration
public class EncryptConfig {
      /* Spring Environment class */
      @Autowired
      private Environment env;

      /**
       * Aes256 Cipher를 등록하는 메소드
       * 
       * @return Aes256Cipher
       * @throws InvalidKeyException 키 관련 익셉션
       * @throws IOException 파일 IO 관련 익셉션
       * @throws DecoderException Base64 Decoding 관련 익셉션
       */
      @Bean(name = "aes256Cipher")
      public Aes256Cipher aes256Cipher() throws InvalidKeyException, IOException, DecoderException {
            return new Aes256Cipher(env.getProperty("emtc.keystore.path"), "aes256.key");
      }
      
      /**
       * Sha512 Encryptiong tool을 등록하는 메소드
       * @return Sha512Encoder
       */
      @Bean
      public PasswordEncoder passworEncoder() {
            return new Sha512PasswordEncoder();
      }
      
      @Bean(name="payboocAes256Cipher")
      public PayboocAes256Cipher payboocAes256Cipher() throws InvalidKeyException, IOException, DecoderException {
    	  return new PayboocAes256Cipher(env.getProperty("emtc.keystore.path"), "paybooc.key", "paybooc.iv");
      }
}
