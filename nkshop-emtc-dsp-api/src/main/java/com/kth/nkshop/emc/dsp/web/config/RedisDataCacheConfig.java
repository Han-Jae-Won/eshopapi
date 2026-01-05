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
package com.kth.nkshop.emc.dsp.web.config;

import java.time.Duration;

import com.kth.nkshop.emc.datacache.config.RedisConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.CacheKeyPrefix;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

/**
 * @Cacheable 사용하기 위한 설정
 *
 * @author changho.hur
 * @since 2020. 12. 10.
 * @version 1.0.0
 * @see ProductServiceImpl.getOrderCount
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2020. 12. 10.    changho.hur        최초작성
 *      </pre>
 */
@EnableCaching
@Configuration
public class RedisDataCacheConfig {

    // productMasterRedisConnectionFactory 는 dataCache 모듈의 RedisConfig 에 정의돼 있음
    @Autowired
    @Qualifier(RedisConfig.PRODUCT_DB0_MASTER_REPLICA_REDIS_CONNECTION_FACTORY_BEAN)
    private RedisConnectionFactory redisConnectionFactory;

    @Bean("redisDataCacheManager")
    public RedisCacheManager redisQueryCacheManager() {

        CacheKeyPrefix cacheKeyPrefix = new CacheKeyPrefix() {
            @Override
            public String compute(String cacheName) {
                return cacheName + ":";
            }
        };

        RedisCacheConfiguration redisCacheConfig =
                RedisCacheConfiguration.defaultCacheConfig()
                        .serializeValuesWith(SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()))
                        .entryTtl(Duration.ofMinutes(10l))
                        .computePrefixWith(cacheKeyPrefix);

        RedisCacheManager.RedisCacheManagerBuilder builder =
                RedisCacheManager.builder(new CustomRedisCacheWriter(redisConnectionFactory))
                        .cacheDefaults(redisCacheConfig);
        return builder.build();
    }

}