package com.kth.nkshop.emc.dsp.web.config;

/*
    개선된 캐시 구조를 제공하는 REDIS 환경 설정
    DB 1

 */

import static java.time.Duration.ofDays;
import static java.time.Duration.ofHours;
import static java.time.Duration.ofMillis;
import static java.time.Duration.ofMinutes;
import static java.time.Duration.ofSeconds;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import io.lettuce.core.ReadFrom;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurerSupport;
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
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.scheduling.annotation.EnableAsync;

import io.lettuce.core.ClientOptions;
import io.lettuce.core.SocketOptions;
import org.springframework.util.StringUtils;

@EnableAsync
@Configuration("XRedisConfig")
@Slf4j
public class XRedisConfig extends CachingConfigurerSupport {

    private static final Logger LOG = LoggerFactory.getLogger(XRedisConfig.class);

    public static final String XREDIS_CONNECTION_FACTORY    = "XREDIS_CONNECTION_FACTORY";
    public static final String XREDIS_CACHE_MANAGER_MISC = "XREDIS_CACHE_MANAGER_MISC";     // 10초
    public static final String XREDIS_CACHE_MANAGER_TTL_1S = "XREDIS_CACHE_MANAGER_TTL_1S";
    public static final String XREDIS_CACHE_MANAGER_TTL_30S = "XREDIS_CACHE_MANAGER_TTL_30S";
    public static final String XREDIS_CACHE_MANAGER_TTL_60S = "XREDIS_CACHE_MANAGER_TTL_60S";
    public static final String XREDIS_CACHE_MANAGER_TTL_5M = "XREDIS_CACHE_MANAGER_TTL_5M";
    public static final String XREDIS_CACHE_MANAGER_TTL_10M = "XREDIS_CACHE_MANAGER_TTL_10M";
    public static final String XREDIS_CACHE_MANAGER_TTL_30M = "XREDIS_CACHE_MANAGER_TTL_30M";
    public static final String XREDIS_CACHE_MANAGER_TTL_60M = "XREDIS_CACHE_MANAGER_TTL_60M";
    public static final String XREDIS_CACHE_MANAGER_TTL_24H = "XREDIS_CACHE_MANAGER_TTL_24H";
    public static final String XREDIS_CACHE_MANAGER_TTL_10D = "XREDIS_CACHE_MANAGER_TTL_10D";
    public static final String XREDIS_CACHE_MANAGER_DEFAULT = XREDIS_CACHE_MANAGER_TTL_24H;

    public static final String XREDIS_TEMPLATE              = "XREDIS_TEMPLATE";
    public static final String KEY_MISC_NOTICE_LIST = "x:misc:notice";                      // 공지사항, FAQ
    public static final String KEY_MISC_DISPLAY_POPUP = "x:misc:displayPopup";              // (긴급)판업
    public static final String KEY_MISC_COMBINE_DISPLAY_POPUP = "x:misc:combineDisplayPopup";
    public static final String KEY_MISC_MAIN_BANNER = "x:misc:mainBanner";                  // 메인 배너
    public static final String KEY_MISC_JT_CODE = "x:misc:jtCode";                          // 공통코드
    public static final String KEY_MISC_PROD_GENERAL = "x:product:general";              // 상품 관련 일반
    public static final String KEY_MISC_PROD_EVAL_SCORE = "x:product:score";              // (팩)상품평점
    public static final String KEY_MISC_PROD_GDAS_COUNT = "x:product:gdasCount";          // 상품평 개수
    public static final String KEY_MISC_PROD_EVAL_STAR_SCORE = "x:product:starScore";     // 상품별점
    public static final String KEY_MISC_PROD_IS_PACK_PRD = "x:product:isPack";            // 팩상품 여부
    public static final String KEY_MISC_PROD_NFTF_LIST = "x:product:nftf";            // 비대면 상품 목록
    public static final String KEY_MISC_EVENT_SPDP_CTGR_CONTENT = "x:misc:eventSpdp:content";   // 이벤트/기획전 컨텐츠
    public static final String KEY_MISC_CORNER_ITEM_CTNT = "x:display:category:corner";   // 구좌 컨텐츠
    public static final String KEY_MISC_TVSHOP_SCHD_LIST = "x:broadcast:tv:list";   // TV쇼핑 편성 목록
    public static final String KEY_MISC_TVSHOP_CUR_PRD = "x:broadcast:tv:curPrd";   // TV쇼핑 현재 상품

    public static final String KEY_PRD_INFO                 = "x:product:info"; // 사용안함?
    public static final String KEY_PRD_SUMMARY_INFO         = "x:product:summary";
    public static final String KEY_PRD_PRICE                = "x:product:price";
    public static final String KEY_PRD_ORD_PSS_QTY          = "x:product:ordPssQty";
    public static final String KEY_PRD_BEST                 = "x:product:best";
    public static final String KEY_PRD_NTFC_BEST            = "x:product:ntfcbest";
    public static final String KEY_PACKPRD_INFO             = "x:packprd:info";

    public static final String KEY_PRD_DELIVERY_FEE_INFO    = "x:product:deliveryFee";
    public static final String KEY_DP_TEMPLATE              = "x:display:template";
    public static final String KEY_DP_TIMEDEAL_PRD_PRICE    = "x:display:timeDeal:product:price";
    public static final String KEY_DP_CATEGORY_ALL          = "x:display:category:all";

    public static final String KEY_DP_CATEGORY_ITEM         = "x:display:category:item";
    public static final String KEY_DP_CATEGORY_GNB          = "x:display:category:gnb";
    public static final String KEY_DP_RECOMMEND_GNB			= "x:display:recommend:gnb";
    public static final String KEY_DP_ETC                   = "x:display:etc";
    public static final String KEY_BROADCAST_LIST           = "x:broadcast:list";
    public static final String KEY_BROADCAST_PSS_QTY        = "x:broadcast:pss";
    public static final String KEY_BROADCAST_PRD_DTL        = "x:broadcast:productDtl";
    public static final String KEY_ML_BROADCAST_LIST        = "x:ml:broadcast:list";
    public static final String KEY_ML_BROADCAST_PRD         = "x:ml:broadcast:product";
    public static final String KEY_ML_BROADCAST_INFO        = "x:ml:broadcast:info";
    public static final String KEY_ML_BROADCAST_INFO_FROM_PRD         = "x:ml:product2schedule";
    public static final String KEY_SPDP_LIST                = "x:spdp:list";
    public static final String KEY_SPDP_DETAIL_TOP          = "x:spdp:dtl:top";
    public static final String KEY_SPDP_DETAIL_LIST         = "x:spdp:dtl:list";
    public static final String KEY_RVWSPDP_DETAIL           = "x:rvwspdp:dtl";
    public static final String KEY_RVWSPDP_PGMVOD_LIST      = "x:rvwspdp:pgmvod:list";
    public static final String KEY_RVWSPDP_PGM_LIST         = "x:rvwspdp:pgm:list";
    public static final String KEY_RVWSPDP_PGM_PRODUCT_LIST = "x:rvwspdp:pgm:product:list";
    public static final String KEY_REC_CTRG_PRD             = "x:recommend:ctgrPrd";
    public static final String KEY_ML_BROADCAST_STATUS_INFO = "x:ml:broadcast:statusInfo";
    public static final String KEY_ML_BROADCAST_CURRENT     = "x:ml:broadcast:current";
    public static final String KEY_OALPHA_BROADCAST_LIST    = "x:oalpha:broadcast:list";
    public static final String KEY_OALPHA_PRODUCT_LIST      = "x:oalpha:product:list";
    public static final String KEY_BROADCAST_POPUP 			= "x:broadcast:popup";

    public static final String KEY_B2C_DP_CATEGORY_ALL      = "b2c:display:category:all";
    public static final String KEY_B2C_DP_CATEGORY_ROOT     = "b2c:display:category:root";
    public static final String KEY_B2C_DP_BRAND_CATEGORY_MAP = "b2c:display:category:brand:map";
    public static final String KEY_B2C_PRD_BEST             = "b2c:product:best";
    public static final String KEY_B2C_DP_GNB               = "b2c:display:gnb";
    public static final String KEY_B2C_DP_PAGE              = "b2c:display:page";
    public static final String KEY_B2C_DP_SPDP_PAGE         = "b2c:display:spdp:page";
    public static final String KEY_B2C_DP_CRN               = "b2c:display:crn";
    public static final String KEY_B2C_DP_SPDP_CRN          = "b2c:display:spdp:crn";
    public static final String KEY_B2C_DP_CRN_PGM           = "b2c:display:crn:pgm";
    public static final String KEY_B2C_DP_CRN_PGMVOD_LIST   = "b2c:display:crn:pgmvod:list";
    public static final String KEY_B2C_BROADCAST_LIST       = "b2c:broadcast:list";
    public static final String KEY_B2C_BROADCAST_ONAIR_LIST = "b2c:broadcast:onair:list";
    public static final String KEY_B2C_PRD_SUMMARY_INFO     = "b2c:product:summary";

    public static final String KEY_B2C_PACKPRD_INFO         = "b2c:packprd:info";
    public static final String KEY_B2C_MISC_PROD_EVAL_SCORE = "b2c:product:score";
    public static final String KEY_B2C_PRD_DELIVERY_FEE_INFO = "b2c:product:deliveryFee";
    public static final String KEY_B2C_PRD_DELIVERY_FEE_INFO_LIST = "b2c:product:deliveryFeeList";
    public static final String KEY_B2C_BROADCAST_PRD_DTL    = "b2c:broadcast:productDtl";

    public static final String KEY_B2C_MISC_COMBINE_DISPLAY_POPUP = "b2c:misc:combineDisplayPopup";
    public static final String KEY_B2C_DP_ETC               = "b2c:display:etc";
    public static final String KEY_B2C_BROADCAST_POPUP 		= "b2c:broadcast:popup";


    public static final int DEFAULT_REDIS_SCAN_COUNT        = 1000;

    @Value("${redis.datacache.master:emc-product-master}")
    private String emcProductMasterName;

    final Integer EMC_PRODUCT_MASTER_DB_NUMBER = 2;

    // standalone 설정
    @Value("${redis.datacache.host:}")
    private String redisHost;
    @Value("${redis.datacache.port:7003}")
    private int redisPort;

    // timeout 설정
    @Value("${redis.datacache.connectionTimeout:500}")
    private int connectionTimeout;
    @Value("${redis.datacache.readTimeout:1000}")
    private int readTimeout;

    // sentinel 설정
    @Value("${sentinel.server.ip:}")
    private String sentinelServerIp;

    // database 설정 - 1번
    @Value("${redis.datacache.database:1}")
    private int database;

    @Value("${redisdb.cacheOn:true}")
    private boolean cacheOn;

    @Value("${redis.datacache.pool.maxTotal:100}")
    private int poolMaxTotal;

    @Value("${redis.datacache.pool.maxIdle:100}")
    private int poolMaxIdle;

    public boolean cacheOn() {
        return cacheOn;
    }

    public String key(Object key) {
        return String.valueOf(key);
    }

    public static final String CACHE_ON_CONDITION = "@XRedisConfig.cacheOn()";
    

    @Bean(XREDIS_CONNECTION_FACTORY)
    public RedisConnectionFactory xRedisConnectionFactory() {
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
            log.info("DISPLAY :: redis master name = " + emcProductMasterName);

            for(String entry : sentinelServerIps){
                String[] tokens = entry.split(":");     // entry 는 IP:port 형태

                log.info("PROD-DB1 - adding SENTINEL at " + tokens[0] + ":" + tokens[1]);
                config.sentinel(tokens[0], Integer.parseInt(tokens[1]));
            }
            redisConfiguration = config;
            connectionFactory = new LettuceConnectionFactory(redisConfiguration, clientConfig);

        }else{
            // 직접 redis 접속
            assert !StringUtils.isEmpty(redisHost);

            log.info("PROD-DB1 with REDIS " + redisHost + ":" + redisPort);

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

    public RedisCacheManager createRedisCacheManager(Duration ttl) {
        CacheKeyPrefix cacheKeyPrefix = new CacheKeyPrefix() {
            @Override
            public String compute(String cacheName) {
                return cacheName + ":";
            }
        };
        RedisCacheConfiguration redisCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
                .serializeValuesWith(SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()))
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

    @Bean(XREDIS_CACHE_MANAGER_TTL_1S)
    public RedisCacheManager xRedisCacheManagerTTL1S() {
        return createRedisCacheManager(ofSeconds(1));
    }

    @Bean(XREDIS_TEMPLATE)
    public RedisTemplate<String, String> xRedisTemplate() {
        RedisTemplate<String, String> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(xRedisConnectionFactory());
        redisTemplate.setDefaultSerializer(new StringRedisSerializer());
        return redisTemplate;
    }

    @Bean
    @Override
    public CacheErrorHandler errorHandler() {
        return new CacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException e, Cache cache, Object key) {
                LOG.warn(e.getMessage(), e);
            }
 
            @Override
            public void handleCachePutError(RuntimeException e, Cache cache, Object key, Object value) {
                LOG.warn(e.getMessage(), e);
            }
 
            @Override
            public void handleCacheEvictError(RuntimeException e, Cache cache, Object key) {
                LOG.warn(e.getMessage(), e);
            }
 
            @Override
            public void handleCacheClearError(RuntimeException e, Cache cache) {
                LOG.warn(e.getMessage(), e);
            }
        };
    }
}
