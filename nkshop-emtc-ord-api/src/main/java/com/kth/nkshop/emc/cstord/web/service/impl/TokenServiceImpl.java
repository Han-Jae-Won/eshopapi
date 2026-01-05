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

package com.kth.nkshop.emc.cstord.web.service.impl;

import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.kth.nkshop.emc.common.auth.JwtConfig;
import com.kth.nkshop.emc.common.auth.TokenService;
import com.kth.nkshop.emc.common.util.JwtUtil;

/**
 * 토큰 관리를 위한 서비스(interface는 common 프로젝트에 선언되어 있음)
 *
 * @author stkim7
 * @since 2018. 11. 8.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 11. 8.    stkim7        최초작성
 *      </pre>
 */

@Service("CstTokenServiceImpl")
public class TokenServiceImpl implements TokenService {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(TokenServiceImpl.class);
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private JwtConfig jwtConfig;
    
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    /**
     * Refresh 토큰 정보를 저장 하는 메소드 (refresh 토큰이 없을 경우 insert, 있을 경우 update 해야 함)
     * 
     * @param user 사용자 id
     * @param refreshToken 리프레시 토큰
     * @see com.kth.nkshop.emc.common.auth.TokenService#writeRefreshToken(java.lang.String,
     *      java.lang.String)
     */
    @Override
    public void writeRefreshToken(String custId, String refreshToken, boolean isAutoLogin) {
        LOG.info(">>>>> writeRefreshToken called");
        // redis 에 refresh token 저장
        String key = new StringBuilder("spring.session.emc:nkrt:").append(custId).toString();
        try {
            //long ttl = redisTemplate.getExpire(key); // default : seconds
            LOG.debug(">>>>> isAutoLogin ={}", isAutoLogin);
            
            if(isAutoLogin) {
                redisTemplate.opsForValue().set(key, refreshToken, jwtConfig.getRefreshTokenExpiration(), TimeUnit.MILLISECONDS);
            } else {
                redisTemplate.opsForValue().set(key, refreshToken, jwtConfig.getAccessTokenExpiration(), TimeUnit.MILLISECONDS);
            }
            
        } catch (Exception e) { // TODO 혹시 몰라서 넣어놓은것. 필요없으면 빼주세요.
            redisTemplate.opsForValue().set(key, refreshToken, jwtConfig.getAccessTokenExpiration(), TimeUnit.MILLISECONDS);
        }
    }

    /**
     * refresh 토큰이 db에 있는지 없는지 체크하는 메소드
     * 
     * @param refreshToken 리프레시 토큰
     * @return 토큰 유무
     * @see com.kth.nkshop.emc.common.auth.TokenService#refreshTokenExistInTokenStore(java.lang.String)
     */
    @Override
    public boolean refreshTokenExistInTokenStore(String refreshToken) {
        // 토큰에서 userId 가져옴
        String custId = jwtUtil.getUserId(refreshToken);
        // redis 토큰스토어에 refreshToken 있는지 확인
        String nkrt = redisTemplate.opsForValue().get("spring.session.emc:nkrt:"+custId);
        
        if(!StringUtils.hasText(nkrt)) {
            LOG.debug(">>>>> not exists user token for custid({})", custId);
           return false; 
        }
        LOG.debug(">>>>> exists user token ok.");
        return true;
    }

     /** 
     * Refresh 토큰 정보를 삭제 하는 메소드 (로그아웃시에 실행)
     * @param user 사용자 id
     * @see com.kth.nkshop.emc.common.auth.TokenService#deleteRefreshToken(java.lang.String)
     */
    @Override
    public void deleteRefreshToken(String custId) {
        LOG.debug(">>>>> [TEST] 리프레시 토큰 삭제 호출!! userId=[{}]", custId);
        redisTemplate.delete("spring.session.emc:nkrt:"+custId);
    }

    @Override
    public String getRefreshToken(String cstId) {
        LOG.debug(">>>>> getRefreshToken userId=[{}]", cstId);
        return redisTemplate.opsForValue().get("spring.session.emc:nkrt:"+cstId);
    }
    
    /**
     * 랜덤 토큰 저장
     * @see com.kth.nkshop.emc.common.auth.TokenService#writeRefreshToken(java.lang.String, java.lang.String)
     */
    @Override
    public void writeRndTkn(String guid, String rndTkn) {
        
        LOG.info("############ writeRndTkn called");
        // redis 에 random token 저장
        String key = new StringBuilder("userLogin:").append(guid).toString();
        
        try {
            redisTemplate.opsForValue().set(key, rndTkn, 1800000, TimeUnit.MILLISECONDS);
        } catch (Exception e) { // TODO 혹시 몰라서 넣어놓은것. 필요없으면 빼주세요.
            redisTemplate.opsForValue().set(key, rndTkn, 1800000, TimeUnit.MILLISECONDS);
        }
    }

    /**
     * 랜덤 토큰 유무 in redis
     * @see com.kth.nkshop.emc.common.auth.TokenService#refreshTokenExistInTokenStore(java.lang.String)
     */
    @Override
    public boolean rndTknExistInTokenStore(String randomToken) {
        
        // 토큰에서 guid 가져옴
        String guid = jwtUtil.getGuid(randomToken);
        
        if(guid == null) {
            return false; 
        }
        
        // redis 토큰스토어에 랜덤토큰 있는지 확인
        String rndTkn = redisTemplate.opsForValue().get("userLogin:"+guid);
        
        if(!StringUtils.hasText(rndTkn)) {
            LOG.info("############ not exists random token for guid ({})", guid);
           return false; 
        }
        LOG.info("############ exists user token ok. guid ({})", guid);
        return true;
    }

     /** 
     * 랜덤 토큰 삭제
     * @see com.kth.nkshop.emc.common.auth.TokenService#deleteRefreshToken(java.lang.String)
     */
    @Override
    public void deleteRndToken(String randomToken) {
        
        // 토큰에서 guid 가져옴
        String guid = jwtUtil.getGuid(randomToken);
        
        if(guid == null) {
            return; 
        }
        
        LOG.info("############  deleteRndToken guid ({})", guid);
        redisTemplate.delete("userLogin:"+guid);
    }
}
