package com.kth.nkshop.emc.cstord.web.config;

import io.lettuce.core.*;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurerSupport;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.CacheKeyPrefix;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisSentinelConfiguration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettucePoolingClientConfiguration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.time.Duration.*;

// display-was 에 있는 XRedisConfig 의 축소 버전입니다
// 코드 변경은 같이 해주세요

@Configuration("XRedisConfig")
@EnableCaching
@Slf4j
public class XRedisConfig extends CachingConfigurerSupport {

    public static final String EMC_PRODUCT_MASTER           = "emc-product-master";
    public static final Integer EMC_PRODUCT_MASTER_DB_NUMBER = 1;

    public static final String XREDIS_TEMPLATE              = "XREDIS_TEMPLATE";
    public static final String XREDIS_CONNECTION_FACTORY    = "XREDIS_CONNECTION_FACTORY";

    public static final String XREDIS_CACHE_MANAGER_MISC = "XREDIS_CACHE_MANAGER_MISC";
    public static final String XREDIS_CACHE_MANAGER_TTL_30S = "XREDIS_CACHE_MANAGER_TTL_30S";
    public static final String XREDIS_CACHE_MANAGER_TTL_60S = "XREDIS_CACHE_MANAGER_TTL_60S";
    public static final String XREDIS_CACHE_MANAGER_TTL_5M = "XREDIS_CACHE_MANAGER_TTL_5M";
    public static final String XREDIS_CACHE_MANAGER_TTL_10M = "XREDIS_CACHE_MANAGER_TTL_10M";
    public static final String XREDIS_CACHE_MANAGER_TTL_30M = "XREDIS_CACHE_MANAGER_TTL_30M";
    public static final String XREDIS_CACHE_MANAGER_TTL_60M = "XREDIS_CACHE_MANAGER_TTL_60M";
    public static final String XREDIS_CACHE_MANAGER_TTL_24H = "XREDIS_CACHE_MANAGER_TTL_24H";
    public static final String XREDIS_CACHE_MANAGER_TTL_10D = "XREDIS_CACHE_MANAGER_TTL_10D";
    public static final String XREDIS_CACHE_MANAGER_DEFAULT = XREDIS_CACHE_MANAGER_TTL_24H;

    public static final String KEY_PRD_INFO                 = "x:product:info";
    public static final String KEY_PRD_PRICE                = "x:product:price";
    public static final String KEY_PRD_ORD_PSS_QTY          = "x:product:ordPssQty";
    public static final String KEY_PRD_BEST                 = "x:product:best";
    public static final String KEY_PRD_NTFC_BEST            = "x:product:ntfcbest";
    public static final String KEY_PACKPRD_INFO             = "x:packprd:info";
    public static final String KEY_DP_TEMPLATE              = "x:display:template";
    public static final String KEY_DP_TIMEDEAL_PRD_PRICE    = "x:display:timeDeal:product:price";
    public static final String KEY_DP_CATEGORY_ALL          = "x:display:category:all";
    public static final String KEY_DP_CATEGORY_ITEM        = "x:display:category:item";
    public static final String KEY_DP_CATEGORY_GNB          = "x:display:category:gnb";
    public static final String KEY_DP_ETC                   = "x:display:etc";  
    public static final String KEY_DP_RECOMMEND_GNB			= "x:display:recommend:gnb";
    public static final String KEY_BROADCAST_LIST           = "x:broadcast:list";
    public static final String KEY_BROADCAST_PRD_DTL        = "x:broadcast:productDtl";
    public static final String KEY_ML_BROADCAST_LIST        = "x:ml:broadcast:list";
    public static final String KEY_ML_BROADCAST_PRD         = "x:ml:broadcast:product";
    public static final String KEY_SPDP_LIST                = "x:spdp:list";
    public static final String KEY_SPDP_DETAIL_TOP          = "x:spdp:dtl:top";
    public static final String KEY_SPDP_DETAIL_LIST         = "x:spdp:dtl:list";
    public static final String KEY_REC_CTRG_PRD             = "x:recommend:ctgrPrd";
    public static final String KEY_BROADCAST_POPUP 			= "x:broadcast:popup";

    @Value("${redisdb.cacheOn:true}")
    private boolean cacheOn;

    public boolean cacheOn() {
        return cacheOn;
    }

    public static final String CACHE_ON_CONDITION = "@XRedisConfig.cacheOn()";
    // standalone 설정
    @Value("${redis.datacache.host:}")
    private String redisHost;
    @Value("${redis.datacache.port:7003}")
    private int redisPort;

    // sentinel 사용시 sentinel 서버의 ip:port 목록
    @Value("${sentinel.server.ip:}")
    private String sentinelServerIp;
    // database 설정 - 1번
    @Value("${redis.datacache.database:1}")
    private int database;
    // connection timeout 설정
    @Value("${redis.datacache.connectionTimeout:500}")
    private int connectionTimeout;
    // read timeout 설정
    @Value("${redis.datacache.readTimeout:1000}")
    private int readTimeout;

    @Value("${redis.datacache.master:emc-product-master}")
    private String emcProductMasterName;

    @Value("${redis.datacache.pool.maxTotal:100}")
    private int poolMaxTotal;

    @Value("${redis.datacache.pool.maxIdle:100}")
    private int poolMaxIdle;

    @Bean(XREDIS_CONNECTION_FACTORY)
    RedisConnectionFactory xRedisConnectionFactory(){
        final List<String> sentinelServerIps = Stream.of(sentinelServerIp.split("[, ]"))
                .map(String::trim)
                .filter(a -> !StringUtils.isEmpty(a))
                .collect(Collectors.toList());
        final boolean useSentinelService = !sentinelServerIps.isEmpty();

        SocketOptions socketOptions = SocketOptions.builder()
                .connectTimeout(ofMillis(connectionTimeout))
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
                    .commandTimeout(ofMillis(readTimeout))
                    .clientOptions(clientOptions)
                    .poolConfig(poolConfig)
                    //.readFrom(ReadFrom.REPLICA)
                    .readFrom(ReadFrom.REPLICA_PREFERRED)       // 복제에서 읽어보고 안되면 마스터에서라도 읽도록..
                    .build();

            RedisSentinelConfiguration config = new RedisSentinelConfiguration().master(emcProductMasterName);
            log.info("전시정보 마스터 이름 = " + emcProductMasterName);

            for(String entry : sentinelServerIps){
                String[] tokens = entry.split(":");     // entry 는 IP:port 형태

                log.info("전시-DB" + EMC_PRODUCT_MASTER_DB_NUMBER + " - adding SENTINEL at " + tokens[0] + ":" + tokens[1]);
                config.sentinel(tokens[0], Integer.parseInt(tokens[1]));
            }
            redisConfiguration = config;
            connectionFactory = new LettuceConnectionFactory(redisConfiguration, clientConfig);

        }else{
            // 직접 redis 접속
            assert !StringUtils.isEmpty(redisHost);

            log.info("전시-DB" + EMC_PRODUCT_MASTER_DB_NUMBER + " - STAND-ALONE REDIS " + redisHost + ":" + redisPort);

            clientConfig = LettucePoolingClientConfiguration.builder()
                    .commandTimeout(ofMillis(readTimeout))
                    .clientOptions(clientOptions)
                    .poolConfig(poolConfig)
                    .build();

            redisConfiguration = new RedisStandaloneConfiguration(redisHost, redisPort);
            connectionFactory = new LettuceConnectionFactory(redisConfiguration, clientConfig);

        }
        // Configuration 또는 ConnectionFactory 에서 setDatabase 로 사용할 DB 지정
        connectionFactory.setDatabase(EMC_PRODUCT_MASTER_DB_NUMBER);
        return connectionFactory;
    }

    RedisCacheManager createRedisCacheManager(Duration ttl) {
        CacheKeyPrefix cacheKeyPrefix = new CacheKeyPrefix() {
            @Override
            public String compute(String cacheName) {
                return cacheName + ":";
            }
        };
        RedisCacheConfiguration redisCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .entryTtl(ttl)
                .computePrefixWith(cacheKeyPrefix);
        return RedisCacheManager.builder(xRedisConnectionFactory())
                .cacheDefaults(redisCacheConfig)
                .build();
    }

    @Bean(XREDIS_CACHE_MANAGER_MISC)
    public RedisCacheManager xRedisCacheManagerMisc() {
        return createRedisCacheManager(ofSeconds(10));
    }

    @Bean(XREDIS_CACHE_MANAGER_TTL_30S)
    public RedisCacheManager xRedisCacheManagerTTL30s() {
        return createRedisCacheManager(ofSeconds(30));
    }

    @Bean(XREDIS_CACHE_MANAGER_TTL_60S)
    public RedisCacheManager xRedisCacheManagerTTL60s() {
        return createRedisCacheManager(ofSeconds(60));
    }

    @Bean(XREDIS_CACHE_MANAGER_TTL_5M)
    public RedisCacheManager xRedisCacheManagerTTL5m() {
        return createRedisCacheManager(ofMinutes(5));
    }

    @Bean(XREDIS_CACHE_MANAGER_TTL_10M)
    public RedisCacheManager xRedisCacheManagerTTL10m() {
        return createRedisCacheManager(ofMinutes(10));
    }

    @Bean(XREDIS_CACHE_MANAGER_TTL_30M)
    public RedisCacheManager xRedisCacheManagerTTL30m() {
        return createRedisCacheManager(ofMinutes(30));
    }

    @Bean(XREDIS_CACHE_MANAGER_TTL_60M)
    public RedisCacheManager xRedisCacheManagerTTL60m() {
        return createRedisCacheManager(ofMinutes(60));
    }

    @Bean(XREDIS_CACHE_MANAGER_TTL_24H)
    public RedisCacheManager xRedisCacheManagerTTL24h() {
        return createRedisCacheManager(ofHours(24));
    }

    @Bean(XREDIS_CACHE_MANAGER_TTL_10D)
    public RedisCacheManager xRedisCacheManagerTTL10d() {
        return createRedisCacheManager(ofDays(10));
    }
    @Bean(XREDIS_TEMPLATE)
    public RedisTemplate<String, String> xRedisTemplate() {
        RedisTemplate<String, String> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(xRedisConnectionFactory());
        redisTemplate.setDefaultSerializer(new StringRedisSerializer());
        return redisTemplate;
    }

    @Override
    @Bean
    public CacheErrorHandler errorHandler(){
        return new CacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException e, Cache cache, Object key) {
                log.warn("CACHE-GET-ERROR :: key = " + key + ", MSG = " + e.getMessage(), e);
            }

            @Override
            public void handleCachePutError(RuntimeException e, Cache cache, Object key, Object value) {
                log.warn("CACHE-PUT-ERROR :: key = " + key + ", value = " + value + ", MSG = " + e.getMessage(), e);
            }

            @Override
            public void handleCacheEvictError(RuntimeException e, Cache cache, Object key) {
                log.warn("CACHE-EVICT-ERROR :: key = " + key + ", MSG = " + e.getMessage(), e);
            }

            @Override
            public void handleCacheClearError(RuntimeException e, Cache cache) {
                log.warn("CACHE-GET-ERROR :: MSG = " + e.getMessage(), e);
            }
        };
    }
}