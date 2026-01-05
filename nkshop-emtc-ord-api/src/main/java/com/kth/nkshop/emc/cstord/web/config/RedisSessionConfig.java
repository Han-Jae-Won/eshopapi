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

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import io.lettuce.core.ClientOptions;
import io.lettuce.core.ReadFrom;
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.SocketOptions;
import io.lettuce.core.pubsub.StatefulRedisPubSubConnection;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.connection.RedisConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisSentinelConfiguration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisClientConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettucePoolingClientConfiguration;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.session.data.redis.RedisFlushMode;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;
import org.springframework.session.web.http.CookieSerializer;
import org.springframework.session.web.http.DefaultCookieSerializer;
import com.kth.nkshop.emc.common.util.CommonUtil;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;

import static java.time.Duration.ofMillis;

/**
 * HTTP SESSION 정보를 REDIS 에 적재
 *
 * @author user
 * @since 2018. 12. 20.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 20.    user        최초작성
 *      </pre>
 */

@EnableRedisHttpSession(redisNamespace="spring.session.emc", maxInactiveIntervalInSeconds=1800, redisFlushMode=RedisFlushMode.ON_SAVE )
@Slf4j
public class RedisSessionConfig {

    @Value("${redis.sessionstore.host:}")
    private String redisHost;

    @Value("${redis.sessionstore.port:0}")
    private int redisPort;

    @Value("${redis.sessionstore.connectionTimeout:3000}")
    private long redisConnectionTimeout;

    @Value("${redis.sessionstore.readTimeout:3000}")
    private long redisReadTimeout;

    @Value("${sentinel.server.ip:}")
    private String sentinelServerIp;

    @Value("${redis.sessionstore.master:emc-sess-master}")
    private String emcSessionMasterName;

    @Value("${redis.sessionstore.pool.maxTotal:50}")
    private int poolMaxTotal;

    @Value("${redis.sessionstore.pool.maxIdle:50}")
    private int poolMaxIdle;

    final Integer EMC_SESSION_DB_NUMBER = 0;


    private String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));
    /**
     * Redis session 커넥션 팩토리 생성 메서드
     *
     * @return JedisConnectionFactory
     */
    @Bean(name = "redisConnectionFactory")
    public RedisConnectionFactory redisConnectionFactory() {
        final List<String> sentinelServerIps = Stream.of(sentinelServerIp.split("[, ]"))
                .map(String::trim)
                .filter(a -> !StringUtils.isEmpty(a))
                .collect(Collectors.toList());
        final boolean useSentinelService = !sentinelServerIps.isEmpty();

        SocketOptions socketOptions = SocketOptions.builder()
                .connectTimeout(ofMillis(redisConnectionTimeout))
                .build();
        ClientOptions clientOptions = ClientOptions.builder()
                .socketOptions(socketOptions)
                .autoReconnect(true)
                .build();

        LettuceClientConfiguration clientConfig = null;
        GenericObjectPoolConfig poolConfig = new GenericObjectPoolConfig();
        poolConfig.setMaxTotal(poolMaxTotal);
        poolConfig.setMaxIdle(poolMaxIdle);
        poolConfig.setMaxWaitMillis(3000); // 연결 풀 요청 대기시간

        RedisConfiguration redisConfiguration = null;
        LettuceConnectionFactory connectionFactory = null;
        if(useSentinelService){
            // 센티널 구성

            clientConfig = LettucePoolingClientConfiguration.builder()
                    .commandTimeout(ofMillis(redisReadTimeout))
                    .clientOptions(clientOptions)
                    .poolConfig(poolConfig)
                    //.readFrom(ReadFrom.REPLICA)
                    .readFrom(ReadFrom.REPLICA_PREFERRED)       // 복제에서 읽어보고 안되면 마스터에서라도 읽도록..
                    .build();

            RedisSentinelConfiguration config = new RedisSentinelConfiguration().master(emcSessionMasterName);
            log.info("EMC-SESSION  :: redis master name = " + emcSessionMasterName);

            for(String entry : sentinelServerIps){
                String[] tokens = entry.split(":");

                log.info("adding SENTINEL at " + tokens[0] + ":" + tokens[1]);
                config.sentinel(tokens[0], Integer.parseInt(tokens[1]));
            }
            redisConfiguration = config;
            connectionFactory = new LettuceConnectionFactory(redisConfiguration, clientConfig);

        }else{
            // 직접 redis 접속

            clientConfig = LettucePoolingClientConfiguration.builder()
                    .commandTimeout(ofMillis(redisReadTimeout))
                    .clientOptions(clientOptions)
                    .poolConfig(poolConfig)
                    .build();

            log.info("EMC-SESSION :: stand-alone redis at " + redisHost + ":" + redisPort);
            redisConfiguration = new RedisStandaloneConfiguration(redisHost, redisPort);
            connectionFactory = new LettuceConnectionFactory(redisConfiguration, clientConfig);

        }
        connectionFactory.setDatabase(EMC_SESSION_DB_NUMBER);   // EMC 세션은 0 번
        return connectionFactory;
    }

    /**
     * SessionStore위한 Redis 템플릿을 생성하는 메소드
     *
     * @return RedisTemplate
     */
    @Bean(name = "redisTemplate")
    public RedisTemplate<String, String> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate<String, String> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(redisConnectionFactory);
        redisTemplate.setDefaultSerializer(new StringRedisSerializer());
//        redisTemplate.setEnableTransactionSupport(true);
        return redisTemplate;
    }

    /**
     * SessionCookie 값 설정을 위한 메서드
     *
     * @return
     */
    @Bean
    public CookieSerializer cookieSerializer() {
        DefaultCookieSerializer serializer = new DefaultCookieSerializer();
        serializer.setCookieName("nksid");
        serializer.setCookiePath("/");
        if (!activeProfile.contentEquals("local")) {
            serializer.setUseSecureCookie(true);
        }
        serializer.setDomainName("kshop.co.kr");
        return serializer;
    }

    /**
     * 레디스 PubSub을 위한 펙토리
     * @param redisConnectionFactory
     * @return
     */
    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(RedisConnectionFactory redisConnectionFactory) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(redisConnectionFactory);
        return container;
    }
}