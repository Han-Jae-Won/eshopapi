package com.kth.nkshop.emc.dsp.web.service.impl;

import static com.kth.nkshop.emc.dsp.web.config.XRedisConfig.*;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.domain.dsp.display.*;
import com.kth.nkshop.emtc.domain.dsp.etc.FooterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSearchwordDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwPgmRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwProductRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanCtntCtlSVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanCtntWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoSVO;
import com.kth.nkshop.emtc.dsp.api.model.GradeExpoMmrClsfCdEnum;
import org.apache.commons.collections.BidiMap;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections.bidimap.DualHashBidiMap;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.StopWatch;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisConnectionUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RecommendRestUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.domain.common.DaisyRecommendationResponse;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderStatusRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanDetailWithContentsRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanTopContentsWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveNotificationRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlBrdSchdSecondListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlBrdStatusRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlPrdRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlSchdInfoListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlSchdSecondListRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockSVO;

import lombok.extern.slf4j.Slf4j;
import net.logstash.logback.encoder.org.apache.commons.lang3.RegExUtils;

@Slf4j
@Component
public class DspApi {
    
    @Value("${api.dsp.url}")
    private String dspApiUrl;
    
    @Value("${api.custord.url}")
    private String ordApiUrl;
    
    @Value("${emtc.daisy.recommend.url}")
    private String daisyApiUrl;
    
    @Value("${api.mobilelive.url}")
    private String mlApiUrl;
    
    @Value("${api.mobilelive.pctrPlayUrlAddr.FL:rtmp://livetv.kshop.co.kr/livetv4/_definist_/filelive4/playlist}")
    private String pctrPlayUrlAddrFL;
    
    @Autowired
    private RestUtil restUtil;
    
    @Autowired
    private RecommendRestUtil recommendRestUtil;
    
    @Autowired
    @Qualifier("productRedisTemplate")  // 기존 database 0
    private RedisTemplate<String, String> redisTemplate;
    
    @Autowired
    @Qualifier(XREDIS_TEMPLATE)         // 신규 database 1
    private RedisTemplate<String, String> xRedisTemplate;
    
    @Autowired private DspApi self;

    private ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    
    private Pattern nonDigitPattern = Pattern.compile("[\\D]");
    
    // 노출 회원 유형
    private BidiMap expoMmr = new DualHashBidiMap(ImmutableMap.<String, String>builder()
            .put("001", "gen")
            .put("002", "emp")
            .put("003", "1.5")
            .put("099", "max")
            .build());
    
    public static final Map<String, String> CACHE_PUT_METHOD = ImmutableMap.<String, String>builder()
//            .put(KEY_DP_CATEGORY_ALL        , "getAllDisplayCategoryCachePut"                   )
//            .put(KEY_DP_CATEGORY_GNB        , "getGnbMenuListCachePut"                          )
//            .put(KEY_DP_TEMPLATE            , "getCategoryTemplateCachePut"                     )
//          .put(KEY_DP_TIMEDEAL_PRD_PRICE  , "timeDealProductPriceMapCachePut"                 )   // 타임딜 상품가격은 구조적인 예외, cstId 기반은 삭제 정책을 유지
//            .put(KEY_BROADCAST_LIST         , "getTvShoppingSchedulePagingListPojoMapCachePut"  )
//            .put(KEY_BROADCAST_PRD_DTL      , "getBroadcastScheduleProductDtlListCachePut"      )
//            .put(KEY_ML_BROADCAST_LIST      , "getMLBScheduleListCachePut"                      )
//            .put(KEY_PRD_BEST               , "getBestProductSummaryListPojoMapCachePut"        )
//          .put(KEY_PACKPRD_INFO           , "getPackproductCachePut"                          )   // cstId 기반은 삭제 정책을 유지
//            .put(KEY_SPDP_DETAIL_LIST       , "getSpecialplanContentsCachePut"                  )
//            .put(KEY_SPDP_DETAIL_TOP        , "getSpecialplanTopContentsCachePut"               )
//            .put(KEY_SPDP_LIST              , "getSpecialplanListWithProductsCachePut"          )
            .put(KEY_B2C_PRD_BEST           , "getBestProductSummaryListPojoMapCachePut"        )
            .put(KEY_B2C_DP_GNB             , "getGnbListCachePut"                              )
            .put(KEY_B2C_DP_PAGE            , "getDspPageInfoCachePut"                          )
            .put(KEY_B2C_DP_CRN             , "getCrnInfoCachePut"                              )
            .put(KEY_B2C_DP_SPDP_PAGE       , "getDspSpdpPageInfoCachePut"                      )
            .put(KEY_B2C_DP_SPDP_CRN        , "getSpdpCrnInfoCachePut"                          )
            .put(KEY_B2C_DP_CRN_PGM         , "getCrnPgmDetailCachePut"                         )
            .put(KEY_B2C_DP_CRN_PGMVOD_LIST , "getCrnPgmVodListCachePut"                        )
            .put(KEY_B2C_BROADCAST_LIST     , "getScheduleTvShoppingSchedulePagingListPojoMapCachePut"  )
            .put(KEY_B2C_BROADCAST_ONAIR_LIST, "getTvShoppingSchedulePagingListPojoMapCachePut" )
            .put(KEY_B2C_PACKPRD_INFO        , "getPackproductCachePut"                          )   // cstId 기반은 삭제 정책을 유지
            .build();
    
    public String getCachePutMethod(String key) {
        return MapUtils.getString(CACHE_PUT_METHOD, key, "");
    }
    
    public void setCacheKeyCstId(String key, String cstClsfCd, String cstId, Duration ttl) {
        if (StringUtils.isNotBlank(cstClsfCd)) {
            xRedisTemplate.opsForValue().set(key + ":cstId:" + cstClsfCd, String.valueOf(cstId), ttl);    
        }
    }
    
    public String getCacheKeyCstId(String key, String cstClsfCd) {
        return StringUtils.isBlank(cstClsfCd) ? null : xRedisTemplate.opsForValue().get(key + ":cstId:" + cstClsfCd);
    }

    
    // API
    
    @SuppressWarnings("unchecked")
    private <T> RestResponse<T> api(String baseUrl, String uri, Object reqObj) throws RestException {
        String url = new StringBuilder(baseUrl).append(uri).toString();
        log.debug("## API REQ : {}, {}", url, reqObj);
        RestResponse<T> rsp = (RestResponse<T>) restUtil.sendPOSTRestFul(url, reqObj, RestResponse.class, restUtil.getHeader()).getBody();
        log.debug("## API RSP : {}, {}", url, rsp.getResultCode());
        // log.debug("## API RSP : {}, {}", url, rsp.getData());
        return rsp;
    }
    
    @SuppressWarnings("unchecked")
    private <T> RestResponse<T> apiGet(String baseUrl, String uri, Map<String, Object> params) throws RestException {
        String url = new StringBuilder(baseUrl).append(uri).toString();
        log.debug("## API REQ : {}, {}", url, params);
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url);
        if (Objects.nonNull(params)) {
            params.entrySet().forEach(entry -> builder.queryParam(entry.getKey(), entry.getValue()));
        }
        RestResponse<T> rsp = (RestResponse<T>) restUtil.sendGETRestFul(builder.build().toUriString(), RestResponse.class, restUtil.getHeader()).getBody();
        log.debug("## API RSP : {}, {}", url, rsp.getResultCode());
        // log.debug("## API RSP : {}, {}", url, rsp.getData());
        return rsp;
    }

    private <T> T api(String baseUrl, String uri, Object reqObj, Class<T> rspType) throws RestException {
        RestResponse<T> rsp = api(baseUrl, uri, reqObj);
        return objectMapper.convertValue(rsp.getData(), rspType);
    }

    private <T> T api(String baseUrl, String uri, Object reqObj, TypeReference<T> rspType) throws RestException {
        RestResponse<T> rsp = api(baseUrl, uri, reqObj);
        return objectMapper.convertValue(rsp.getData(), rspType);
    }
    
    private <T> T apiGet(String baseUrl, String uri, Map<String, Object> params, Class<T> rspType) throws RestException {
        RestResponse<T> rsp = apiGet(baseUrl, uri, params);
        return objectMapper.convertValue(rsp.getData(), rspType);
    }
    
    private <T> T apiGet(String baseUrl, String uri, Map<String, Object> params, TypeReference<T> rspType) throws RestException {
        RestResponse<T> rsp = apiGet(baseUrl, uri, params);
        return objectMapper.convertValue(rsp.getData(), rspType);
    }
    
    private <T> List<T> listApi(String baseUrl, String uri, Object reqObj, TypeReference<List<T>> rspType) throws RestException {
        List<T> rsp = api(baseUrl, uri, reqObj, rspType);
        return Optional.ofNullable(rsp).orElseGet(ArrayList<T>::new);
    }
    
    private <T> PagingVO<T> pageApi(String baseUrl, String uri, Object reqObj, TypeReference<PagingVO<T>> rspType) throws RestException {
        return api(baseUrl, uri, reqObj, rspType);
    }
    
    private <T> List<T> pageListApi(String baseUrl, String uri, Object reqObj, TypeReference<PagingVO<T>> rspType) throws RestException {
        PagingVO<T> rsp = api(baseUrl, uri, reqObj, rspType);
        return Optional.ofNullable(rsp).map(PagingVO<T>::getList).orElseGet(ArrayList<T>::new);
    }
    
    
    // API Map Params

    private Map<String, Object> params(Object ... params) {
        int count = (params == null || params.length % 2 == 1) ? 0 : params.length / 2;
        return IntStream.range(0, count).boxed()
                .collect(LinkedHashMap::new, (m, i) -> m.put(params[i * 2].toString(), params[i * 2 + 1]), LinkedHashMap::putAll);        
    }
    
    private String listParam(List<String> list) {
        return Optional.ofNullable(list).map(Collection::stream).orElseGet(Stream::empty).collect(joining(","));
    }
    
    
    // POJO - MAP 
    
    private <T> Map<String, Object> toPojoMap(T pojo) {
        Map<String, Object> result = null;
        try {
            result = objectMapper.convertValue(pojo, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result; 
    }
    
    private <T> T fromPojoMap(Map<String, Object> map, TypeReference<T> valueType) {
        T result = null;
        try {
            result = objectMapper.convertValue(map, valueType);
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result;
    }
    
    
    // DSP API
    
    public Map<String, Object> dspApi(String uri, Object reqObj) throws RestException {
        return api(dspApiUrl, uri, reqObj, new TypeReference<Map<String, Object>>() {});
    }
    
    public Map<String, Object> dspApiGet(String uri, Map<String, Object> params) throws RestException {
        return apiGet(dspApiUrl, uri, params, new TypeReference<Map<String, Object>>() {});
    }
    
    public <T> T dspApiGet(String uri, Map<String, Object> params, Class<T> rspType) throws RestException {
        return apiGet(dspApiUrl, uri, params, rspType);
    }
    
    public <T> T dspApiGet(String uri, Map<String, Object> params, TypeReference<T> rspType) throws RestException {
        return apiGet(dspApiUrl, uri, params, rspType);
    }
    
    public <T> T dspApi(String uri, Object reqObj, Class<T> rspType) throws RestException {
        return api(dspApiUrl, uri, reqObj, rspType);
    }
    
    private <T> List<T> dspListApi(String uri, Object reqObj, TypeReference<List<T>> rspType) throws RestException {
        return listApi(dspApiUrl, uri, reqObj, rspType);
    }
    
    private List<Map<String, Object>> dspListApi(String uri, Object reqObj) throws RestException {
        return listApi(dspApiUrl, uri, reqObj, new TypeReference<List<Map<String, Object>>>() {});
    }
    
    private <T> PagingVO<T> dspPageApi(String uri, Object reqObj, TypeReference<PagingVO<T>> rspType) throws RestException {
        return pageApi(dspApiUrl, uri, reqObj, rspType);
    }
    
    
    // ORD API
    
    public Map<String, Object> ordApi(String uri, Object reqObj) throws RestException {
        return api(ordApiUrl, uri, reqObj, new TypeReference<Map<String, Object>>() {});
    }
    
    @SuppressWarnings("unused")
	private <T> T ordApi(String uri, Object reqObj, Class<T> rspType) throws RestException {
        return api(ordApiUrl, uri, reqObj, rspType);
    }
    
    private <T> List<T> ordListApi(String uri, Object reqObj, TypeReference<List<T>> rspType) throws RestException {
        return listApi(ordApiUrl, uri, reqObj, rspType);
    }
    
    @SuppressWarnings("unused")
	private <T> List<T> ordPageListApi(String uri, Object reqObj, TypeReference<PagingVO<T>> rspType) throws RestException {
        return pageListApi(ordApiUrl, uri, reqObj, rspType);
    }
    
	private <T> List<T> dspPageListApi(String uri, Object reqObj, TypeReference<PagingVO<T>> rspType) throws RestException {
        return pageListApi(dspApiUrl, uri, reqObj, rspType);
    }
    
    @SuppressWarnings("unchecked")
    public <T> T daisyApi(String uri, Map<String, Object> params, Object rspType) throws RestException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(daisyApiUrl + uri);
        if (MapUtils.isNotEmpty(params)) {
            params.entrySet().stream().forEach(entry -> uriBuilder.queryParam(entry.getKey(), entry.getValue()));
        }
        String url = uriBuilder.toUriString();
        log.debug("## API REQ : {}", url);
        try {
            ResponseEntity<String> rsp = (ResponseEntity<String>)recommendRestUtil.sendGETRestFul(url, String.class, recommendRestUtil.getHeader());
            log.debug("## API RSP : {}, {}", url, rsp.getBody());
            return rspType instanceof TypeReference
                    ? objectMapper.readValue(rsp.getBody(), (TypeReference<T>)rspType)
                    : objectMapper.readValue(rsp.getBody(), (Class<T>)rspType);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
    }
    
    public Map<String, Object> daisyApi(String uri, Map<String, Object> params) throws RestException {
        return daisyApi(uri, params, new TypeReference<Map<String, Object>>() {});
    }
    
    public DaisyRecommendationResponse pickGoodsListWithCtgr(String command, String type, String pid, String zone, String client, String age, String gender, Long cnt) throws RestException {
        // local 환경 skip 처리
        if("local".equals(System.getProperty("spring.profiles.active"))) {
            return new DaisyRecommendationResponse();
        }
        
        return daisyApi("/daisyApi/picks/bo/pickGoodsListWithCtgr.do", params(
                "command"   , command   ,               
                "type"      , type      ,
                "pid"       , pid       ,
                "zone"      , zone      ,
                "client"    , client    ,
                "age"       , age       ,
                "gender"    , gender    ,
                "cnt"       , cnt
                ), DaisyRecommendationResponse.class);
    }
    
    public Map<String, Object> pickGoodsListWithCtgrNew(String command, String type, String pid, String zone, String client, String age, String gender, Long cnt) throws RestException {
        return daisyApi("/daisyApi/picks/bo/pickGoodsListWithCtgr.do", params(
                "command"   , command   ,               
                "type"      , type      ,
                "pid"       , pid       ,
                "zone"      , zone      ,
                "client"    , client    ,
                "age"       , age       ,
                "gender"    , gender    ,
                "cnt"       , cnt
                ));
    }
    
    public Map<String, Object> pickGoodsList(String command, String type, String pid, String zone, String client, Map<String, Object> addParams) throws RestException {
        // local 환경 skip 처리
        if("local".equals(System.getProperty("spring.profiles.active"))) {
            return new HashMap<String, Object>();
        }
        
        Map<String, Object> params = params(
                "command"   , command   ,               
                "type"      , type      ,
                "pid"       , pid       ,
                "zone"      , zone      ,
                "client"    , client
                );
        if (MapUtils.isNotEmpty(addParams)) {
            params.putAll(addParams);            
        }
        return daisyApi("/daisyApi/picks/bo/pickGoodsList.do", params);
    }
    
    /*
    public Map<String, Object> pickGoodsList(String command, String type, String pid, String zone, String client, String word) throws RestException {
        return daisyApi("/daisyApi/picks/bo/pickGoodsList.do", params(
                "command"   , command   ,               
                "type"      , type      ,
                "pid"       , pid       ,
                "zone"      , zone      ,
                "client"    , client    ,
                "word"      , word
                ));
    }
    */
    
    public Map<String, Object> cxResultList(String command, String type, String pid, String zone, String client, String age, String gender, Long cnt) throws RestException {
        return daisyApi("/daisyApi/cx/bo/cxResultList.do", params(
                "command"   , command   ,               
                "type"      , type      ,
                "pid"       , pid       ,
                "zone"      , zone      ,
                "client"    , client    ,
                "age"       , age       ,
                "gender"    , gender
                ));
    }

    @SuppressWarnings("unchecked")
    private Stream<Map<String, String>> pipelinedHGetStream(RedisTemplate<String, String> rt, List<String> keys) {
        return rt.executePipelined((RedisCallback<List<Map<String, String>>>) con -> {
            try {
                keys.stream().forEach(key -> con.hGetAll(StringUtils.defaultString(key).getBytes()));
            } catch(Exception e) {
                log.warn(e.getMessage(), e);
            } finally {
                RedisConnectionUtils.releaseConnection(con, rt.getConnectionFactory(), false);
            }
            return null;
        }).stream().map(e -> (Map<String, String>)e);
    }

    public Map<String, Map<String, String>> getRedisCustInfo(String cstId, List<String> prdIds) {
        Map<String, Map<String, String>> result = null;
        List<String> keys = prdIds.stream().map(prdId -> "customer:" + cstId + ":" + prdId).collect(toList());
        int idx[] = {-1};
        try {
            result = pipelinedHGetStream(redisTemplate, keys)
                    .peek(m -> idx[0]++)
                    .filter(MapUtils::isNotEmpty)
                    .collect(toMap(m -> prdIds.get(idx[0]), Function.identity(), (a, b) -> b, LinkedHashMap<String, Map<String, String>>::new));
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return Optional.ofNullable(result).orElseGet(HashMap::new);
    }
    
    public List<Map<String, String>> getRedisProducts(String expoMmrClsfCd, List<String> prdIds) {
        String clsfVal = MapUtils.getString(expoMmr, expoMmrClsfCd);
        List<String> keys = prdIds.stream().map(prdId -> "product:" + clsfVal + ":" + prdId).collect(toList());
        return pipelinedHGetStream(redisTemplate, keys).collect(toList());
    }
    
    
    // Mobile Live API
    
    public <T> T mlApi(String uri, Object reqObj, Class<T> rspType) throws RestException {
        return api(mlApiUrl, uri, reqObj, rspType);
    }

    public Map<String, Object> mlApi(String uri, Object reqObj) throws RestException {
        return api(mlApiUrl, uri, reqObj, new TypeReference<Map<String, Object>>() {});
    }

    public List<Map<String, Object>> mlListApi(String uri, Object reqObj) throws RestException {
        return api(mlApiUrl, uri, reqObj, new TypeReference<List<Map<String, Object>>>() {});
    }
    
    public <T> List<T> mlListApi(String uri, Object reqObj, TypeReference<List<T>> rspType) throws RestException {
        return listApi(mlApiUrl, uri, reqObj, rspType);
    }    
    
    private String keyJoining(Object[] keys) {
        return Stream.of(keys)
                .map(arg -> arg == null ? "null" : arg.toString())
                .collect(joining(","));        
    }
    
    public String getCacheKey(String cacheName, Object[] keys) {
        return cacheName + ":" + keyJoining(keys);
    }
    
    public String key(Collection<?> list) {
        String val = Optional.ofNullable(list).map(Collection::stream).orElseGet(Stream::empty)
                .map(String::valueOf)
                .collect(Collectors.joining(";"));
        return "[" + val + "]";
    }
    
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
             , condition    = CACHE_ON_CONDITION
             , cacheNames   = "p"
             , key          = "@dspApi.getCacheKey(#cacheName, #keys)")
    public String cacheKey(String cacheName, Object[] keys, Object[] args) {
        return keyJoining(args);
    }

    // display API
    
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_5M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_DP_TEMPLATE
            , key          = "{ #ctgrCdId, #tmplNo, #tmplClsfCd, #expoMdaTpCd, #expoMmrClsfCd, #rowsPerList }")
    public DisplayTemplateRVO getCategoryTemplate(String ctgrCdId, String tmplNo, String tmplClsfCd, String expoMdaTpCd, String expoMmrClsfCd, Integer rowsPerList) throws RestException {
        return dspApi("/dsp/getCategoryTemplate", params(
                "ctgrCdId"          , ctgrCdId      ,
                "tmplNo"            , tmplNo        ,
                "tmplClsfCd"        , tmplClsfCd    ,
                "expoMdaTpCd"       , expoMdaTpCd   ,
                "expoMmrClsfCd"     , expoMmrClsfCd ,
                "sessionCstClsfCd"  , expoMmrClsfCd
                ), DisplayTemplateRVO.class);
    }
    
    public DisplayTemplateRVO categoryTemplate(String ctgrCdId, String tmplNo) throws RestException {
        return dspApiGet("/dsp/categoryTemplate", params(
                "ctgrCdId"  , ctgrCdId   ,
                "tmplNo"    , tmplNo
                ), DisplayTemplateRVO.class);
    }    
    
    @CachePut(cacheManager  = XREDIS_CACHE_MANAGER_TTL_5M
            , condition     = CACHE_ON_CONDITION
            , cacheNames    = KEY_DP_TEMPLATE
            , key           = "{ #ctgrCdId, #tmplNo, #tmplClsfCd, #expoMdaTpCd, #expoMmrClsfCd, #rowsPerList }")
    public DisplayTemplateRVO getCategoryTemplateCachePut(String ctgrCdId, String tmplNo, String tmplClsfCd, String expoMdaTpCd, String expoMmrClsfCd, Integer rowsPerList) throws RestException {
        return getCategoryTemplate(ctgrCdId, tmplNo, tmplClsfCd, expoMdaTpCd, expoMmrClsfCd, rowsPerList);
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_60S
             , condition    = CACHE_ON_CONDITION
             , cacheNames   = KEY_B2C_DP_CATEGORY_ALL)
    public List<DisplayCategoryRVO> getAllDisplayCategory() throws RestException {
    	return dspListApi("/display/getAllDpCtgr", params(
                "storeClsfCd"      , "001"         ,   // 전시 카테고리
    	        "expoMmrClsfCd"    , "" ,
    	        "expoMdaTpCd"      , ""            ,   // 현재 사용하고 있지 않음
    	        "ctgrDepthDg"      , 0             ,   // 현재 0
    	        "dpYn"             , "Y"           ,
    	        "useYn"            , "Y"
    	        ), new TypeReference<List<DisplayCategoryRVO>>() {});
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_60S
             , condition    = CACHE_ON_CONDITION
             , cacheNames   = KEY_B2C_DP_CATEGORY_ROOT)
    public List<DisplayCategoryRVO> getRootCategoryList() throws RestException {
        return dspListApi("/display/getRootDpCtgr", params(
                "storeClsfCd"      , "001"         ,   // 전시 카테고리
                "dpYn"             , "Y"           ,
                "useYn"            , "Y"
        ), new TypeReference<List<DisplayCategoryRVO>>() {});
    }
    
    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_TTL_60S
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_DP_CATEGORY_ALL)
    public List<DisplayCategoryRVO> getAllDisplayCategoryCachePut() throws RestException {
        return getAllDisplayCategory();
    }

    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_TTL_60S
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_DP_CATEGORY_ROOT)
    public List<DisplayCategoryRVO> getRootCategoryListCachePut() throws RestException {
        return getRootCategoryList();
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
             , condition    = CACHE_ON_CONDITION            
             , cacheNames   = KEY_DP_CATEGORY_GNB
             , key          = "#expoMdaTpCd")
    public List<DisplayCategoryRVO> getGnbMenuList(String expoMdaTpCd) throws RestException {
        return dspListApi("/display/getNotDisplayCategory", params(
                "storeClsfCd"       , "002"         ,	// 비정형
                "expoMdaTpCd"       , expoMdaTpCd   ,
                "ctgrDepthDg"       ,  0            ,   // 현재 0
                "gnbExpoYn"         , "Y"           ,
                "lwstCtgrYn"        , "Y"
                ), new TypeReference<List<DisplayCategoryRVO>>() {});
    }


    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_DP_GNB
            , key          = "{#dmTpCd, #expoChnlTpCd}")
    public List<GnbRVO> getGnbList(String dmTpCd, String expoChnlTpCd) throws RestException {
        return dspApiGet("/display/getGnbList", params(
                "dmTpCd"             , dmTpCd       ,
                "expoChnlTpCd"       , expoChnlTpCd
        ), new TypeReference<List<GnbRVO>>() {});
    }

    public List<GnbRVO> getGnbInfo(GnbSVO gnbSVO) throws RestException {
        return dspListApi("/display/getGnbInfo", gnbSVO
        , new TypeReference<List<GnbRVO>>() {});
    }

    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_DP_GNB
            , key          = "{#dmTpCd, #expoChnlTpCd}")
    public List<GnbRVO> getGnbListCachePut(String dmTpCd, String expoChnlTpCd) throws RestException {
        return getGnbList(dmTpCd, expoChnlTpCd);
    }


    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_DP_PAGE
            , key          = "{#dspPageSVO.dpPageId, #dspPageSVO.cstGdTpCd, #dspPageSVO.emYn, #dspPageSVO.ktmYn, #dspPageSVO.paybookYn}")
    public DspPageRVO getDspPageInfo(DspPageSVO dspPageSVO) throws RestException {
        return dspApi("/display/getDspPageInfo",dspPageSVO, DspPageRVO.class);
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_DP_SPDP_PAGE
            , key          = "{#dspPageSVO.dpPageId, #dspPageSVO.cstGdTpCd, #dspPageSVO.emYn, #dspPageSVO.ktmYn, #dspPageSVO.paybookYn}")
    public DspPageRVO getDspSpdpPageInfo(DspPageSVO dspPageSVO) throws RestException {
        return dspApi("/display/getDspPageInfo",dspPageSVO, DspPageRVO.class);
    }

    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_DP_PAGE
            , key          = "{#dpPageId, #cstGdTpCd, #emYn, #ktmYn, #paybookYn}")
    public DspPageRVO getDspPageInfoCachePut(String dpPageId, String cstGdTpCd, String emYn, String ktmYn, String paybookYn) throws RestException {
        DspPageSVO dspPageSVO = new DspPageSVO();
        dspPageSVO.setDpPageId(dpPageId);
        dspPageSVO.setCstGdTpCd(cstGdTpCd);
        dspPageSVO.setEmYn(emYn);
        dspPageSVO.setKtmYn(ktmYn);
        dspPageSVO.setPaybookYn(paybookYn);

        return getDspPageInfo(dspPageSVO);
    }

    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_DP_SPDP_PAGE
            , key          = "{#dpPageId, #cstGdTpCd, #emYn, #ktmYn, #paybookYn}")
    public DspPageRVO getDspSpdpPageInfoCachePut(String dpPageId, String cstGdTpCd, String emYn, String ktmYn, String paybookYn) throws RestException {
        DspPageSVO dspPageSVO = new DspPageSVO();
        dspPageSVO.setDpPageId(dpPageId);
        dspPageSVO.setCstGdTpCd(cstGdTpCd);
        dspPageSVO.setEmYn(emYn);
        dspPageSVO.setKtmYn(ktmYn);
        dspPageSVO.setPaybookYn(paybookYn);

        return getDspSpdpPageInfo(dspPageSVO);
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_DP_CRN
            , key = "{#dspCrnSVO.dpPageCrnId, #dspCrnSVO.cstGdTpCd, #dspCrnSVO.cstClsfCd}")
    public DspCrnMasterRVO getCrnInfo(DspCrnSVO dspCrnSVO) throws RestException {
        return dspApi("/display/getCrnDetail", dspCrnSVO, DspCrnMasterRVO.class);
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_DP_SPDP_CRN
            , key = "{#dspCrnSVO.dpPageCrnId, #dspCrnSVO.cstGdTpCd, #dspCrnSVO.cstClsfCd}")
    public DspCrnMasterRVO getSpdpCrnInfo(DspCrnSVO dspCrnSVO) throws RestException {
        return dspApi("/display/getCrnDetail", dspCrnSVO, DspCrnMasterRVO.class);
    }

    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_DP_CRN
            , key = "{#dpPageCrnId, #cstGdTpCd, #cstClsfCd}")
    public DspCrnMasterRVO getCrnInfoCachePut(String dpPageCrnId, String cstGdTpCd, String cstClsfCd) throws RestException {
        DspCrnSVO dspCrnSVO = new DspCrnSVO();
        dspCrnSVO.setDpPageCrnId(dpPageCrnId);
        dspCrnSVO.setCstGdTpCd(cstGdTpCd);
        dspCrnSVO.setCstClsfCd(cstClsfCd);

        return getCrnInfo(dspCrnSVO);
    }

    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_DP_SPDP_CRN
            , key = "{#dpPageCrnId, #cstGdTpCd, #cstClsfCd}")
    public DspCrnMasterRVO getSpdpCrnInfoCachePut(String dpPageCrnId, String cstGdTpCd, String cstClsfCd) throws RestException {
        DspCrnSVO dspCrnSVO = new DspCrnSVO();
        dspCrnSVO.setDpPageCrnId(dpPageCrnId);
        dspCrnSVO.setCstGdTpCd(cstGdTpCd);
        dspCrnSVO.setCstClsfCd(cstClsfCd);

        return getCrnInfo(dspCrnSVO);
    }


    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition = CACHE_ON_CONDITION
            , cacheNames = KEY_B2C_DP_CRN_PGM
            , key = "{#dspPgmSVO.pgmId, #dspPgmSVO.cstGdTpCd, #dspPgmSVO.type, #dspPgmSVO.replayExpoCont, #dspPgmSVO.cstClsfCd}")
    public List<DspPgmRVO> getCrnPgmDetail(DspPgmSVO dspPgmSVO) throws RestException {
        return dspListApi("/display/getCrnPgmDetail", dspPgmSVO, new TypeReference<List<DspPgmRVO>>() {});
    }

    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition = CACHE_ON_CONDITION
            , cacheNames = KEY_B2C_DP_CRN_PGM
            , key = "{#pgmId, #cstGdTpCd, #type, #replayExpoCont, #cstClsfCd}")
    public List<DspPgmRVO> getCrnPgmDetailCachePut(String pgmId, String cstGdTpCd, String type, String replayExpoCont, String cstClsfCd) throws RestException {
        DspPgmSVO dspPgmSVO = new DspPgmSVO();
        dspPgmSVO.setPgmId(pgmId);
        dspPgmSVO.setCstGdTpCd(cstGdTpCd);
        dspPgmSVO.setType(type);
        dspPgmSVO.setReplayExpoCont(Integer.parseInt(StringUtils.defaultString(replayExpoCont, "2")));
        dspPgmSVO.setCstClsfCd(cstClsfCd);

        return getCrnPgmDetail(dspPgmSVO);
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_DP_ETC
            , key          = "'footer'")
    public FooterRVO getFooterInfo() throws RestException {
        return dspApi("/display/getFooterInfo", params(), FooterRVO.class);
    }
    
    public Map<String, Map<String, Object>> getDisplayCategoryDpMap(String storeClsfCd, String ctgrDepthDg, String groupBy) throws RestException {
        return dspApiGet("/dsp/dpctgr/dp/map", params(
                "storeClsfCd"   , storeClsfCd   ,
                "ctgrDepthDg"   , ctgrDepthDg   ,
                "groupBy"       , groupBy
                ), new TypeReference<Map<String, Map<String, Object>>>() {});
    }
    
    public DisplayCornerRVO getDisplayCornerContentListWIthoutTemplate(String ctgrCdId, String expoMdaTpCd) throws RestException {
        return dspApi("/display/getDisplayCornerContentListWIthoutTemplate", params(
                "ctgrCdId"          , ctgrCdId      ,
                "expoMdaTpCd"       , expoMdaTpCd
                ), DisplayCornerRVO.class);
    }
    
    public Map<String, Object> getWishAndBasketProduct(String cstId) throws RestException {
        return dspApi("/display/getWishAndBasketProduct", params("cstId", cstId));        
    }
    
    
    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
            , condition    = CACHE_ON_CONDITION            
            , cacheNames   = KEY_DP_CATEGORY_GNB
            , key          = "#expoMdaTpCd")
    public List<DisplayCategoryRVO> getGnbMenuListCachePut(String expoMdaTpCd) throws RestException {
        return getGnbMenuList(expoMdaTpCd);
    }
    
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
             , condition    = CACHE_ON_CONDITION
             , cacheNames   = KEY_PRD_INFO
             , key          = "{ #prdId, #sessionCstClsfCd, #clientMediaType, #ordMdaTpCd, #slMdaTpCd }")
    public ProductWithRelevantInfoRVO productInfo(String prdId, String sessionCstClsfCd, String deviceType, String clientMediaType, String ordMdaTpCd, String slMdaTpCd) throws RestException {
        return dspApi("/product/productInfo", params(
                "prdId"             , prdId             ,
                "sessionCstClsfCd"  , sessionCstClsfCd  ,
                "deviceType"        , deviceType        ,
                "clientMediaType"   , clientMediaType   ,
                "ordMdaTpCd"        , ordMdaTpCd        ,
                "slMdaTpCd"         , slMdaTpCd         ,
                "mdaCd"             , ""                    // 현재 공백
                ), ProductWithRelevantInfoRVO.class);
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_30M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_PRD_SUMMARY_INFO
            , key          = "{ #dpPrdId, #expoMmrClsfCd, #gradeExpoMmrClsfCd }")
    public ProductSummaryRVO getProductSummaryInfo(String dpPrdId, String expoMmrClsfCd, String gradeExpoMmrClsfCd) throws RestException{
        return dspApi("/product/getProductSummaryInfo", params(
                "prdId"             , dpPrdId,
                "expoMmrCstfCd"  , expoMmrClsfCd,
                "gradeExpoMmrClsfCd", gradeExpoMmrClsfCd
        ), ProductSummaryRVO.class);
    }

    @SuppressWarnings("unchecked")
    public List<ProductSummaryRVO> getProductSummaryInfoNew(List<String> dpPrdIds, String expoMmrClsfCd, String gradeExpoMmrClsfCd) throws RestException {
        final Object raw = dspApi(
                "/product/getProductSummaryInfoNew",
                params(
                        "prdIds", dpPrdIds,
                        "expoMmrClsfCd", expoMmrClsfCd,
                        "gradeExpoMmrClsfCd", gradeExpoMmrClsfCd
                ),
                Object.class
        );
        log.info("getProductSummaryInfoNew productSummaryList=>{}", raw);
        if (raw == null) {
            return java.util.Collections.emptyList();
        }

        try {
            if (raw instanceof List) {
                return objectMapper.convertValue(
                        raw,
                        new TypeReference<List<ProductSummaryRVO>>() {}
                );
            }else{
                return java.util.Collections.emptyList();
            }
        } catch (Exception e) {
            log.error("error while parsing getProductSummaryInfoNew response - prdIds:{}, expoMmrClsfCd:{}, gradeExpoMmrClsfCd:{}",
                    dpPrdIds, expoMmrClsfCd, gradeExpoMmrClsfCd, e);
            return java.util.Collections.emptyList();
        }
    }


    public List<ProductWithRelevantInfoRVO> productList(List<String> prdIds, String cstId, String sessionCstClsfCd, String deviceType, String clientMediaType, String ordMdaTpCd, String slMdaTpCd) throws RestException {
        return dspListApi("/product/productList", params(
                "prdIds"            , prdIds            ,
                "cstId"             , cstId             ,
                "sessionCstClsfCd"  , sessionCstClsfCd  ,
                "deviceType"        , deviceType        ,
                "clientMediaType"   , clientMediaType   ,
                "ordMdaTpCd"        , ordMdaTpCd        ,
                "slMdaTpCd"         , slMdaTpCd         ,
                "mdaCd"             , ""                    // 현재 공백
                ), new TypeReference<List<ProductWithRelevantInfoRVO>>() {});
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_30S
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_PRD_DELIVERY_FEE_INFO
            , key          = "{ #prdId}")
    public RestResponse<DeliveryFeeInfoRVO> getDeliveryFeeInfo(String prdId) throws RestException {
        RestResponse<DeliveryFeeInfoRVO> restResp = null;
        try {
            DeliveryFeeInfoSVO svo = new DeliveryFeeInfoSVO();
            svo.setPrdId(prdId);

            restResp = (RestResponse<DeliveryFeeInfoRVO>) restUtil
                    .sendPOSTRestFul(ordApiUrl + "/deliveryFee/deliveryFeeInfo", svo, RestResponse.class, restUtil.getHeader())
                    .getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
        /*
        RestResponse<DeliveryFeeInfoRVO> res = productService.getDeliveryFeeInfo(svo);

        return objectMapper.convertValue( res.getData(), new TypeReference<Map<String, Object>>() {});
        // return ordApi("/deliveryFee/deliveryFeeInfo", params("prdId", prdId));

         */
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_30S
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_PRD_DELIVERY_FEE_INFO
            , key          = "{ #prdId}")
    public DeliveryFeeInfoRVO getDeliveryFeeInfo2(String prdId) throws RestException {
        try {
            ParameterizedTypeReference<RestResponse<DeliveryFeeInfoRVO>> typeRef = new ParameterizedTypeReference<RestResponse<DeliveryFeeInfoRVO>>() {};
            DeliveryFeeInfoSVO svo = new DeliveryFeeInfoSVO();
            svo.setPrdId(prdId);

            RestResponse<DeliveryFeeInfoRVO> rvo = restUtil.sendPOSTRestFul(ordApiUrl + "/deliveryFee/deliveryFeeInfo", svo, typeRef, restUtil.getHeader());
            if (rvo != null) {
                return rvo.getData();
            }
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return null;
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_30S
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_PRD_DELIVERY_FEE_INFO_LIST
            , key          = "{ #prdIds }")
    public RestResponse<List<DeliveryFeeInfoRVO>> getDeliveryFeeInfoList(List<String> prdIds) throws RestException {
        RestResponse<List<DeliveryFeeInfoRVO>> restResp;
        try {
            List<DeliveryFeeInfoSVO> svoList = new ArrayList<>();

            for (String prdId : prdIds) {
                DeliveryFeeInfoSVO svo = new DeliveryFeeInfoSVO();
                svo.setPrdId(prdId);
                svoList.add(svo);
            }

            restResp = (RestResponse<List<DeliveryFeeInfoRVO>>) restUtil
                    .sendPOSTRestFul(ordApiUrl + "/deliveryFee/deliveryFeeInfoList", svoList, RestResponse.class, restUtil.getHeader())
                    .getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_30S
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_PRD_DELIVERY_FEE_INFO
            , key          = "{ #prdIds }")
    public List<DeliveryFeeInfoRVO> getDeliveryFeeInfoListForPack(List<String> prdIds) throws RestException {
        try {
            ParameterizedTypeReference<RestResponse<List<DeliveryFeeInfoRVO>>> typeRef = new ParameterizedTypeReference<RestResponse<List<DeliveryFeeInfoRVO>>>() {};

            List<DeliveryFeeInfoSVO> svoList = new ArrayList<>();

            for (String prdId : prdIds) {
                DeliveryFeeInfoSVO svo = new DeliveryFeeInfoSVO();
                svo.setPrdId(prdId);
                svoList.add(svo);
            }

            RestResponse<List<DeliveryFeeInfoRVO>> restResp = restUtil.sendPOSTRestFul(ordApiUrl + "/deliveryFee/deliveryFeeInfoList", svoList, typeRef, restUtil.getHeader());
            if (restResp != null) {
                return restResp.getData();
            }
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return null;
    }
    
    // cacheDate 는 expire 처리를 위해 필요
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_24H
             , condition    = CACHE_ON_CONDITION
             , cacheNames   = KEY_B2C_PACKPRD_INFO
             , key          = "{ #cacheDate, #pkprdId, #sessionCstClsfCd, #deviceType, #clientMediaType, #ordMdaTpCd, #slMdaTpCd, #allCoId, #cstGdTpCd }")
    public PackproductRVO getPackproduct(String cacheDate, String pkprdId, String cstId, String sessionCstClsfCd, String deviceType, String clientMediaType, String ordMdaTpCd, String slMdaTpCd, String allCoId, String userIp, String cstGdTpCd) throws RestException {
        return dspApi("/packproduct/packproduct", params(
                "pkprdId"           , pkprdId           ,
                "cstId"             , cstId             ,
                "sessionCstClsfCd"  , sessionCstClsfCd  ,
                "deviceType"        , deviceType        ,
                "clientMediaType"   , clientMediaType   ,
                "ordMdaTpCd"        , ordMdaTpCd        ,
                "slMdaTpCd"         , slMdaTpCd         ,
                "mdaCd"             , ""                ,   // 사용하지 않는듯
                "allCoId"           , allCoId           ,
                "userIp"            , userIp            ,
                "cstGdTpCd"         , cstGdTpCd
                ), PackproductRVO.class);
    }

    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_TTL_24H
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_PACKPRD_INFO
            , key          = "{ #cacheDate, #pkprdId, #sessionCstClsfCd, #deviceType, #clientMediaType, #ordMdaTpCd, #slMdaTpCd, #allCoId, #cstGdTpCd }")
    public PackproductRVO getPackproductCachePut(String cacheDate, String pkprdId, String sessionCstClsfCd, String deviceType, String clientMediaType, String ordMdaTpCd, String slMdaTpCd, String allCoId, String cstGdTpCd) throws RestException {
       return getPackproduct(cacheDate, pkprdId, null, sessionCstClsfCd, deviceType, clientMediaType, ordMdaTpCd, slMdaTpCd, allCoId, null, cstGdTpCd);
    }
    
    public Map<String, Object> getWishlistMap(String cstId, List<String> prdIds) throws RestException {
        return dspApiGet("/dsp/product/wishlist", params(
                "cstId"     , cstId             ,
                "prdIds"    , listParam(prdIds) ));
    }

    public Map<String, Object> getProductEvalScr(List<String> prdIds) throws RestException {
        return dspApiGet("/dsp/product/evalscr", params(
                "prdIds"    , listParam(prdIds)));
    }
    
    public Map<String, Object> getGdasCount(List<String> prdIds, String pkprdId) throws RestException {
        return dspApiGet("/dsp/product/gdascnt", params(
                "prdIds"    , listParam(prdIds) ,
                "pkprdId"   , pkprdId
                ));
    }
    
    public List<Map<String, Object>> getProductSearchwordList(List<String> prdIds) throws RestException {
        return dspListApi("/product/searchWordList", params("prdIds", prdIds));
    }

    public List<ProductSearchwordDetailRVO> getProductSearchwordList2(List<String> prdIds) throws RestException {
        return dspListApi("/product/searchWordList", params("prdIds", prdIds), new TypeReference<List<ProductSearchwordDetailRVO>>() {});
    }
    
    public Integer getPrdInqyCnt(String pkprdId, String pkprdYn) throws RestException {
        return dspApi("/product/getPrdInqyCnt", params("pkprdId", pkprdId, "pkprdYn", pkprdYn), Integer.class);
    }
    
    public PagingVO<ProductInquiryRVO> getPrdInqy(String pkprdId, String prdId, String cstId, String srPgsStsCd, Integer currentPage, Integer rowsPerList, Integer rowsPerPage) throws RestException {
        return dspPageApi("/product/getPrdInqy", params(
                "pkprdId"       , pkprdId       ,
                "prdId"         , prdId         ,
                "srPgsStsCd"    , srPgsStsCd    ,
                "cstId"         , cstId         ,
                "currentPage"   , currentPage   ,
                "rowsPerList"   , rowsPerList   ,
                "rowsPerPage"   , rowsPerPage
                ), new TypeReference<PagingVO<ProductInquiryRVO>>() {});
    }

    public PagingVO<ProductInquiryRVO> getNewPrdInqy(String pkprdId, String prdId, String cstId, String srPgsStsCd, Integer currentPage, Integer rowsPerList, Integer rowsPerPage, String dpYn, String pkprdYn) throws RestException {
        return dspPageApi("/product/getPrdInqy", params(
                "pkprdId"       , pkprdId       ,
                "prdId"         , prdId         ,
                "srPgsStsCd"    , srPgsStsCd    ,
                "cstId"         , ""            ,
                "dpYn"          , dpYn          ,
                "currentPage"   , currentPage   ,
                "rowsPerList"   , rowsPerList   ,
                "rowsPerPage"   , rowsPerPage   ,
                "pkprdYn"       , pkprdYn       ,
                "loginCstId"    , cstId
                ), new TypeReference<PagingVO<ProductInquiryRVO>>() {});
    }
    
    @CachePut(cacheManager  = XREDIS_CACHE_MANAGER_TTL_60M
            , condition     = CACHE_ON_CONDITION
            , cacheNames    = KEY_DP_TIMEDEAL_PRD_PRICE
            , key           = "{ #tmdlNo, #sessionCstClsfCd, #deviceType, #clientMediaType, #ordMdaTpCd, #slMdaTpCd }"
    )
    public Map<String, Map<String, Object>> timeDealProductPriceMapCachePut(String tmdlNo, List<String> prdIds, String cstId, String sessionCstClsfCd, String deviceType, String clientMediaType, String ordMdaTpCd, String slMdaTpCd) throws RestException {
        StopWatch sw = StopWatch.createStarted();
        Function<BigDecimal, Integer> toInt = v -> v == null ? 0 : v.intValue();    // Integer.MAX_VALUE = 2,147,483,647
        Map<String, Map<String, Object>> priceMap = productList(prdIds, cstId, sessionCstClsfCd, deviceType, clientMediaType, ordMdaTpCd, slMdaTpCd).stream()
                .collect(toMap(prd -> StringUtils.defaultIfBlank(prd.getPrdId(), prd.getDpPrdId()), prd -> Maps.newLinkedHashMap(ImmutableMap.<String, Object>builder()
                        .put("prdId"            , StringUtils.defaultIfBlank(prd.getPrdId(), prd.getDpPrdId()))
                        .put("originalPrice"    , toInt.apply(prd.getOriginalPrice()))
                        .put("lowestPrice"      , toInt.apply(prd.getLowestPrice()))
                        .put("discountRate"     , prd.getDiscountRate())
                        .build())));
        log.debug("# templateProductPriceMap time = {}ms", sw.getTime());
        return priceMap;
    }
    
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_60M
             , condition    = CACHE_ON_CONDITION
             , cacheNames   = KEY_DP_TIMEDEAL_PRD_PRICE
             , key          = "{ #tmdlNo, #sessionCstClsfCd, #deviceType, #clientMediaType, #ordMdaTpCd, #slMdaTpCd }")
    public Map<String, Map<String, Object>> timeDealProductPriceMap(String tmdlNo, List<String> prdIds, String sessionCstClsfCd, String deviceType, String clientMediaType, String ordMdaTpCd, String slMdaTpCd)  {
       return Maps.newLinkedHashMap(); // cachePut 에 의해서 캐시 생성하며 여기서는 빈값 리턴 
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_60M
             , condition    = CACHE_ON_CONDITION
             , cacheNames   = KEY_B2C_PRD_BEST
             , key          = "{ #ctgrCdId, #filter, #expoMmrClsfCd, #cstGdTpCd, #expoMdaTpCd, #minPrice, #maxPrice, #currentPage, #rowsPerList, #rowsPerPage }"
    )
    public Map<String, Object> getBestProductSummaryListPojoMap(String ctgrCdId, String filter, String expoMmrClsfCd, String cstGdTpCd, String expoMdaTpCd, BigDecimal minPrice, BigDecimal maxPrice, Integer currentPage, Integer rowsPerList, Integer rowsPerPage) throws RestException {
        ctgrCdId = StringUtils.equalsIgnoreCase(ctgrCdId, "ALL") ? "" : ctgrCdId;
        boolean isBroadcast = StringUtils.equals(filter, "1");

        String gradeExpoMmrClsfCd = GradeExpoMmrClsfCdEnum.toEnum(cstGdTpCd, expoMmrClsfCd).getCode();

        PagingVO<ProductSummaryRVO> result = dspPageApi("/product/bestProductSummaryList", params(
                "ctgrCdId"          , ctgrCdId          ,
                "broadcast"         , isBroadcast       ,
                "expoMmrClsfCd"     , expoMmrClsfCd     ,
                "cstGdTpCd"         , cstGdTpCd         ,
                "expoMdaTpCd"       , expoMdaTpCd       ,
                "minPrice"          , minPrice          ,
                "maxPrice"          , maxPrice          ,
                "currentPage"       , currentPage       ,
                "rowsPerList"       , rowsPerList       ,
                "rowsPerPage"       , rowsPerPage
                ), new TypeReference<PagingVO<ProductSummaryRVO>>() {});
        return toPojoMap(result);
    }
    
    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_TTL_60M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_PRD_BEST
            , key          = "{ #ctgrCdId, #filter, #expoMmrClsfCd, #cstGdTpCd, #expoMdaTpCd, #minPrice, #maxPrice, #currentPage, #rowsPerList, #rowsPerPage }"
    )
    public Map<String, Object> getBestProductSummaryListPojoMapCachePut(String ctgrCdId, String filter, String expoMmrClsfCd, String cstGdTpCd, String expoMdaTpCd, String minPrice, String maxPrice, Integer currentPage, Integer rowsPerList, Integer rowsPerPage) throws RestException {
        BigDecimal minPriceBd = StringUtils.isEmpty(minPrice) ? null : new BigDecimal(minPrice);
        BigDecimal maxPriceBd = StringUtils.isEmpty(maxPrice) ? null : new BigDecimal(maxPrice);
        return getBestProductSummaryListPojoMap(ctgrCdId, filter, expoMmrClsfCd, cstGdTpCd, expoMdaTpCd, minPriceBd, maxPriceBd, currentPage, rowsPerList, rowsPerPage);
    }
    
    // GenericJackson2JsonRedisSerializer Unrecognized field 오류 대응 (PagingVO), TODO 직접 ignore 처리하거나
    public PagingVO<ProductSummaryRVO> getBestProductSummaryList(String ctgrCdId, String filter, String expoMmrClsfCd, String cstGdTpCd, String expoMdaTpCd, BigDecimal minPrice, BigDecimal maxPrice, Integer currentPage, Integer rowsPerList, Integer rowsPerPage) throws RestException {
        Map<String, Object> result = self.getBestProductSummaryListPojoMap(ctgrCdId, filter, expoMmrClsfCd, cstGdTpCd, expoMdaTpCd, minPrice, maxPrice,  currentPage, rowsPerList, rowsPerPage);
        return fromPojoMap(result, new TypeReference<PagingVO<ProductSummaryRVO>>() {});
    }

    public List<ProductSummaryRVO> getProductSummaryInfoList(String sessionCstClsfCd, List<String> prdIds) throws RestException {
        ProductSummarySVO svo = new ProductSummarySVO();
        svo.setExpoMmrClsfCd(sessionCstClsfCd);
        svo.setPrdIds(prdIds);
        return dspListApi("/product/getProductSummaryInfoList", svo, new TypeReference<List<ProductSummaryRVO>>() {});
    }
    
    
    // ntfc best
    public List<ProductSummaryRVO> getNtfcBestProductSummaryList(String ymd, int addDay, int n, String expoMmrClsfCd) throws RestException {
        return dspApiGet("/dsp//product/ntfcbest", params(
                "ymd"           , ymd           ,
                "addDay"        , addDay        ,
                "n"             , n             ,
                "expoMmrClsfCd" , expoMmrClsfCd
                ), new TypeReference<List<ProductSummaryRVO>>() {});
    }
    
    
    // broadcastSchedule API

    /**
     * 편성표 목록 불러오기
     * @param type  "1" : TV쇼핑 편성, "2" : TV플러스 편성
     * @param searchDate
     * @param sessionCstClsfCd
     * @return
     * @throws RestException
     */
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition     = CACHE_ON_CONDITION
            , cacheNames    = KEY_B2C_BROADCAST_ONAIR_LIST
            , key           = "{ #type, #searchDate, #sessionCstClsfCd, #cstGdTpCd}")
    public Map<String, Object> getTvShoppingSchedulePagingListPojoMap(String type, String searchDate, String sessionCstClsfCd, String cstGdTpCd) throws RestException {

        String cstId = SessionUtil.getCstId();

        String uri = StringUtils.equals(type, "2")
                ? "/broadcastSchedule/getTvPlusSchedulePagingList"
                : "/broadcastSchedule/getTvShoppingSchedulePagingList";
        PagingVO<TvshoppingScheduleWithProductRVO> result = dspPageApi(uri, params(
                "searchDate"        , searchDate        ,
                "sessionCstClsfCd"  , sessionCstClsfCd  ,
                "cstGdTpCd"         , cstGdTpCd         ,
                "clientMediaType"   , "EC"              ,    // 기본값 설정
                "cstId"             , cstId             ,
                "currentPage"       , "1"               ,
                "rowsPerList"       , "100"             ,    // 임의 큰 값
                "rowsPerPage"       , "1"
                ), new TypeReference<PagingVO<TvshoppingScheduleWithProductRVO>>() {});
        // productList empty 인 경우 필터링
        if (Objects.nonNull(result)) {
            result.setList(Optional.ofNullable(result.getList()).map(Collection::stream).orElseGet(Stream::empty)
                    .filter(sch -> CollectionUtils.isNotEmpty(sch.getProductList()))
                    .collect(toList()));
        }
        // API 호출 결과 null 인 경우 있음 
        return toPojoMap(ObjectUtils.defaultIfNull(result, new PagingVO<TvshoppingScheduleWithProductRVO>()));
    }

    // cachePut 기존 호환
//    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
//            , condition     = CACHE_ON_CONDITION
//            , cacheNames    = KEY_BROADCAST_LIST
//            , key           = "{ #searchDate, #sessionCstClsfCd, #clientMediaType }")
//    public Map<String, Object> getTvShoppingSchedulePagingListPojoMapCachePut(String searchDate, String sessionCstClsfCd) throws RestException {
//        String cstGdTpCd = SessionUtil.getCstGdTpCd();
//        return getTvShoppingSchedulePagingListPojoMap("1", searchDate, sessionCstClsfCd, cstGdTpCd);
//    }
    
//    // cachePut 신규
    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition     = CACHE_ON_CONDITION
            , cacheNames    = KEY_B2C_BROADCAST_ONAIR_LIST
            , key           = "{ #type, #searchDate, #sessionCstClsfCd, #cstGdTpCd}")
    public Map<String, Object> getTvShoppingSchedulePagingListPojoMapCachePut(String type, String searchDate, String sessionCstClsfCd, String cstGdTpCd) throws RestException {
        return getTvShoppingSchedulePagingListPojoMap(type, searchDate, sessionCstClsfCd, cstGdTpCd);
    }

    public List<TvshoppingScheduleWithProductRVO> getTvShoppingSchedulePagingList(String type, String searchDate, String sessionCstClsfCd, String clientMediaType) throws RestException {
        String cstGdTpCd = StringUtils.defaultString(SessionUtil.getCstGdTpCd(),"240");
        Map<String, Object> result = self.getTvShoppingSchedulePagingListPojoMap(type, searchDate, sessionCstClsfCd, cstGdTpCd);
        PagingVO<TvshoppingScheduleWithProductRVO> pagingResult = fromPojoMap(result, new TypeReference<PagingVO<TvshoppingScheduleWithProductRVO>>() {});
        return pagingResult.getList();
    }

    /**
     * TV 편성표 조회 (캐시 갱신)
     * 새로고침 버튼 클릭 시 호출되어 캐시를 강제로 갱신합니다.
     */
    public List<TvshoppingScheduleWithProductRVO> getTvShoppingSchedulePagingListWithCacheRefresh(String type, String searchDate, String sessionCstClsfCd, String cstGdTpCd) throws RestException {
        Map<String, Object> result = self.getTvShoppingSchedulePagingListPojoMapCachePut(type, searchDate, sessionCstClsfCd, cstGdTpCd);
        PagingVO<TvshoppingScheduleWithProductRVO> pagingResult = fromPojoMap(result, new TypeReference<PagingVO<TvshoppingScheduleWithProductRVO>>() {});
        return pagingResult.getList();
    }

    public PagingVO<TvshoppingScheduleWithProductRVO> getTvShoppingSchedulePagedList(String type, String searchDate, String sessionCstClsfCd, String clientMediaType) throws RestException {
        String cstGdTpCd = StringUtils.defaultString(SessionUtil.getCstGdTpCd(),"240");
        Map<String, Object> result = self.getTvShoppingSchedulePagingListPojoMap(type, searchDate, sessionCstClsfCd, cstGdTpCd);
        PagingVO<TvshoppingScheduleWithProductRVO> pagingResult = fromPojoMap(result, new TypeReference<PagingVO<TvshoppingScheduleWithProductRVO>>() {});
        return pagingResult;
    }

    // cacheDate, brdSchdId 는 캐시처리를 위해 묶어주는 역할만 함, cacheDate 는 expire 처리를 위해 필요
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
             , condition    = CACHE_ON_CONDITION
             , cacheNames   = KEY_B2C_BROADCAST_PRD_DTL
             , key          = "{ #cacheDate, #brdSchdId, @dspApi.key(#prdIds), #sessionCstClsfCd, #deviceType, #clientMediaType, #ordMdaTpCd, #slMdaTpCd}")
    public List<ProductWithRelevantInfoRVO> getBroadcastScheduleProductDtlList(String cacheDate, String brdSchdId, List<String> prdIds, String cstId, String sessionCstClsfCd, String deviceType, String clientMediaType, String ordMdaTpCd, String slMdaTpCd) throws RestException {
        setCacheKeyCstId(KEY_B2C_BROADCAST_PRD_DTL, sessionCstClsfCd, cstId, Duration.ofMinutes(60));
        return productList(prdIds, cstId, sessionCstClsfCd, deviceType, clientMediaType, ordMdaTpCd, slMdaTpCd);
    }
    
    @CacheEvict(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_BROADCAST_PRD_DTL
            , key          = "{ #cacheDate, #brdSchdId, @dspApi.key(#prdIds), #sessionCstClsfCd, #deviceType, #clientMediaType, #ordMdaTpCd, #slMdaTpCd}")
    public void getBroadcastScheduleProductDtlListCacheEvict(String cacheDate, String brdSchdId, List<String> prdIds, String sessionCstClsfCd, String deviceType, String clientMediaType, String ordMdaTpCd, String slMdaTpCd) throws RestException {}

    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_BROADCAST_PRD_DTL
            , key          = "{ #cacheDate, #brdSchdId, @dspApi.key(#prdIds), #sessionCstClsfCd, #deviceType, #clientMediaType, #ordMdaTpCd, #slMdaTpCd}")
    public List<ProductWithRelevantInfoRVO> getBroadcastScheduleProductDtlListCachePut(String cacheDate, String brdSchdId, List<String> prdIds, String sessionCstClsfCd, String deviceType, String clientMediaType, String ordMdaTpCd, String slMdaTpCd) throws Exception {
        String cstId = getCacheKeyCstId(KEY_BROADCAST_PRD_DTL, sessionCstClsfCd);
        if (StringUtils.isNotBlank(sessionCstClsfCd) && StringUtils.isBlank(cstId)) {
            self.getBroadcastScheduleProductDtlListCacheEvict(cacheDate, brdSchdId, prdIds, sessionCstClsfCd, deviceType, clientMediaType, ordMdaTpCd, slMdaTpCd);
            throw new Exception("getCacheKeyCstId cstId is null. cstClsfCd = " + sessionCstClsfCd);
        }
        return getBroadcastScheduleProductDtlList(cacheDate, brdSchdId, prdIds, cstId, sessionCstClsfCd, deviceType, clientMediaType, ordMdaTpCd, slMdaTpCd);
    }     
    
    
    // mobileLive API
    
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT  // 1일
            , condition     = CACHE_ON_CONDITION
            , cacheNames    = KEY_ML_BROADCAST_LIST
            , key           = "{ #date, #cstClsfCd, #clientMediaType }")
    public List<MlSchdInfoListRVO> getMLBScheduleList(String date, String cstClsfCd, String clientMediaType) throws RestException {
        log.info("ML방송목록 조회 :: date = " + date + ", cstClsfCd = " + cstClsfCd + ", clientMediaType = " + clientMediaType);
        MlBrdSchdSecondListRVO rvo = mlApi("/2.0/getBroadcastSchdListForRedis", params(
        		"schdDateList"		, Arrays.asList(date)	,
                "cstClsfCd"         , cstClsfCd				,
                "clientMediaType"   , clientMediaType
                ), MlBrdSchdSecondListRVO.class);
        List<MlSchdSecondListRVO> list = rvo.getSchdList();
        return Optional.ofNullable(list).map(Collection::stream).orElseGet(Stream::empty)
        		// 날짜 필터링
                .filter(sch -> StringUtils.equals(date, StringUtils.removeAll(sch.getSchdDate(), "-")))
                .flatMap(sch -> sch.getItemList().stream())
                // 시간 포매팅
                .peek(item -> item.setBrdTime(RegExUtils.removeAll(item.getBrdTime(), nonDigitPattern)))
                .peek(item -> item.setBrdBgnDtm(RegExUtils.removeAll(item.getBrdBgnDtm(), nonDigitPattern)))
                .peek(item -> item.setBrdClDtm(RegExUtils.removeAll(item.getBrdClDtm(), nonDigitPattern)))
                .peek(item -> item.setBrdBgnDtm(item.getBrdBgnDtm() + item.getBrdTime() + "00"))
                // 방송 상태는 "READY" 로 초기화
                .peek(item -> item.setBrdStatus("READY"))
                // pctrPlayUrlAddrFL 변경
                .peek(item -> item.setPctrPlayUrlAddr(StringUtils.equalsIgnoreCase(item.getBrdClsfTpVal(), "FL")
                        ? pctrPlayUrlAddrFL
                        : item.getPctrPlayUrlAddr()))
                // 다시 정렬
                .sorted(Comparator.comparing(MlSchdInfoListRVO::getBrdBgnDtm))
                .collect(toList());
    }
    
    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
            , condition     = CACHE_ON_CONDITION
            , cacheNames    = KEY_ML_BROADCAST_LIST
            , key           = "{ #date, #cstClsfCd, #clientMediaType }")
    public List<MlSchdInfoListRVO> getMLBScheduleListCachePut(String date, String cstClsfCd, String clientMediaType) throws RestException {
        // 상품도 같이 처리
        List<MlSchdInfoListRVO> schdList = getMLBScheduleList(date, cstClsfCd, clientMediaType);
        Optional.ofNullable(schdList).map(Collection::stream).orElseGet(Stream::empty).forEach(sch -> {
            try {
                self.getMLBScheduleProductListCachePut(sch.getBrdSchdId(), cstClsfCd, clientMediaType, sch.getPrdList());
            } catch (Exception e) {
                log.warn(e.getMessage(), e);
            }
        });
        return schdList;
    }
    
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
            , condition     = CACHE_ON_CONDITION
            , cacheNames    = KEY_ML_BROADCAST_PRD
            , key           = "{ #brdSchdId, #cstClsfCd, #clientMediaType }")
    public List<ProductSummaryRVO> getMLBScheduleProductList(String brdSchdId, String cstClsfCd, String clientMediaType, List<MlPrdRVO> prdList) throws RestException {
        Set<String> prdIdSet = Optional.ofNullable(prdList).map(Collection::stream).orElseGet(Stream::empty)
                .map(MlPrdRVO::getPrdId)
                .filter(Objects::nonNull)
                .collect(toSet());
        Map<String, ProductSummaryRVO> productMap = CollectionUtils.isEmpty(prdIdSet)
                ? null
                : Optional.ofNullable(getProductSummaryInfoList(cstClsfCd, prdIdSet.stream().collect(toList()))).map(Collection::stream).orElseGet(Stream::empty)
                    .filter(Objects::nonNull)
                    .filter(p -> StringUtils.isNotBlank(p.getDpPrdId()))
                    .collect(toMap(p -> p.getDpPrdId(), p -> p, (a, b) -> b));
        return Optional.ofNullable(prdList).map(Collection::stream).orElseGet(Stream::empty)
                .map(p -> (ProductSummaryRVO)MapUtils.getObject(productMap, p.getPrdId()))
                .filter(Objects::nonNull)
                .collect(toList());
    }
    
    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
            , condition     = CACHE_ON_CONDITION
            , cacheNames    = KEY_ML_BROADCAST_PRD
            , key           = "{ #brdSchdId, #cstClsfCd, #clientMediaType }")
    public List<ProductSummaryRVO> getMLBScheduleProductListCachePut(String brdSchdId, String cstClsfCd, String clientMediaType, List<MlPrdRVO> prdList) throws RestException {
        return getMLBScheduleProductList(brdSchdId, cstClsfCd, clientMediaType, prdList);
    }

    public List<MobileLiveNotificationRVO> getMobileLiveNotificationList(String cstId, List<String> schdList) throws RestException {
        return mlListApi("/getMobileLiveNotificationList", params("cstId", cstId, "schdList", schdList), new TypeReference<List<MobileLiveNotificationRVO>>() {});
    }
    
    public MobileLiveNotificationRVO getMobileLiveNotificationAllYn(String cstId) throws RestException {
        return mlApi("/getMobileLiveNotificationAllYn", params("cstId", cstId), MobileLiveNotificationRVO.class);
    }

    public MlBrdStatusRVO getMLBroadcastStatusInfo(String brdSchdId) throws RestException {
        log.info("방송 상태 정보 조회 - " + brdSchdId);
        return mlApi("/getBroadcastStatusInfo", params("brdSchdId", brdSchdId), MlBrdStatusRVO.class);
    }
    
    /*
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
             , condition    = CACHE_ON_CONDITION
             , cacheNames   = KEY_BROADCAST_LIST
             , key          = "{ #sessionCstClsfCd, #clientMediaType, #searchDate, #currentPage, #rowsPerList, #rowsPerPage }")
    public Map<String, Object> getTvShoppingSchedulePagingListPojoMap(String sessionCstClsfCd, String clientMediaType, String searchDate, Integer currentPage, Integer rowsPerList, Integer rowsPerPage) throws RestException {
        PagingVO<TvshoppingScheduleWithProductRVO> result = dspPageApi("/broadcastSchedule/getTvShoppingSchedulePagingList", params(
                "sessionCstClsfCd"  , sessionCstClsfCd  ,
                "clientMediaType"   , clientMediaType   ,
                "searchDate"        , searchDate        ,
                "currentPage"       , currentPage       ,
                "rowsPerList"       , rowsPerList       ,
                "rowsPerPage"       , rowsPerPage
                ), new TypeReference<PagingVO<TvshoppingScheduleWithProductRVO>>() {});
        // API 호출 결과 null 인 경우 있음 
        return toPojoMap(ObjectUtils.defaultIfNull(result, new PagingVO<TvshoppingScheduleWithProductRVO>()));
    }
    
    public PagingVO<TvshoppingScheduleWithProductRVO> getTvShoppingSchedulePagingList(String sessionCstClsfCd, String clientMediaType, String searchDate, Integer currentPage, Integer rowsPerList, Integer rowsPerPage) throws RestException {
        Map<String, Object> result = self.getTvShoppingSchedulePagingListPojoMap(sessionCstClsfCd, clientMediaType, searchDate, currentPage, rowsPerList, rowsPerPage);
        return fromPojoMap(result, new TypeReference<PagingVO<TvshoppingScheduleWithProductRVO>>() {});
    }
    
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
             , condition    = CACHE_ON_CONDITION
             , cacheNames   = KEY_BROADCAST_CURRENT
             , key          = "{ #sessionCstClsfCd, #clientMediaType, #searchDate, #currentPage, #rowsPerList, #rowsPerPage, #mode }")
    public TvshoppingScheduleWithProductRVO getCurrentTvShoppingSchedule(String sessionCstClsfCd, String clientMediaType, String searchDate, Integer currentPage, Integer rowsPerList, Integer rowsPerPage, String mode) throws RestException {
        return dspApi("/broadcastSchedule/getCurrentTvShoppingSchedule", params(
                "sessionCstClsfCd"  , sessionCstClsfCd  ,
                "clientMediaType"   , clientMediaType   ,
                "searchDate"        , searchDate        ,
                "currentPage"       , currentPage       ,
                "rowsPerList"       , rowsPerList       ,
                "rowsPerPage"       , rowsPerPage       ,
                "mode"              , mode
                ), TvshoppingScheduleWithProductRVO.class);
    }
    */
    
    
    // specialplan API

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
             , condition    = CACHE_ON_CONDITION
             , cacheNames   = KEY_SPDP_LIST
             , key          = "{ #ctgrCdId, #expoMdaTpCd, #expoMmrClsfCd, #currentPage, #rowsPerList, #rowsPerPage, #allCoId }")
    public List<SpecialplanListWithProductRVO> getSpecialplanListWithProducts(String ctgrCdId, String expoMdaTpCd, String expoMmrClsfCd, Integer currentPage, Integer rowsPerList, Integer rowsPerPage, String allCoId) throws RestException {
        return dspListApi("/specialplan/specialplanListWithProducts", params(
                "ctgrCdId"          , ctgrCdId      ,
                "expoMdaTpCd"       , expoMdaTpCd   ,
                "expoMmrClsfCd"     , expoMmrClsfCd ,
                "currentPage"       , currentPage   ,
                "rowsPerList"       , rowsPerList   ,
                "rowsPerPage"       , rowsPerPage,
                "allCoId",      allCoId
                ), new TypeReference<List<SpecialplanListWithProductRVO>>() {});
    }

    /* CachePut 호출 */
    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_SPDP_LIST
            , key          = "{ #ctgrCdId, #expoMdaTpCd, #expoMmrClsfCd, #currentPage, #rowsPerList, #rowsPerPage, #allCoId }")
    public List<SpecialplanListWithProductRVO> getSpecialplanListWithProductsCachePut(String ctgrCdId, String expoMdaTpCd, String expoMmrClsfCd, Integer currentPage, Integer rowsPerList, Integer rowsPerPage, String allCoId) throws RestException {
        return getSpecialplanListWithProducts(ctgrCdId, expoMdaTpCd, expoMmrClsfCd, currentPage, rowsPerList, rowsPerPage, allCoId);
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
             , condition    = CACHE_ON_CONDITION
             , cacheNames   = KEY_SPDP_DETAIL_TOP
             , key          = "{ #spdpId, #expoMdaTpCd, #expoMmrClsfCd }")    
    public SpecialplanTopContentsWithProductRVO getSpecialplanTopContents(String spdpId, String expoMdaTpCd, String expoMmrClsfCd) throws RestException {
        return dspApi("/specialplan/specialplanTopContents", params(
                "spdpId"            , spdpId            ,
                "expoMdaTpCd"       , expoMdaTpCd       ,
                "expoMmrClsfCd"     , expoMmrClsfCd
                ), SpecialplanTopContentsWithProductRVO.class);
    }
    
    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_SPDP_DETAIL_TOP
            , key          = "{ #spdpId, #expoMdaTpCd, #expoMmrClsfCd }")    
    public SpecialplanTopContentsWithProductRVO getSpecialplanTopContentsCachePut(String spdpId, String expoMdaTpCd, String expoMmrClsfCd) throws RestException {
        return getSpecialplanTopContents(spdpId, expoMdaTpCd, expoMmrClsfCd);
    }
    

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
             , condition    = CACHE_ON_CONDITION
             , cacheNames   = KEY_SPDP_DETAIL_LIST
             , key          = "{ #spdpId, #sessionCstClsfCd, #clientMediaType, #expoMdaTpCd, #expoMmrClsfCd }")
    public List<SpecialplanDetailWithContentsRVO> getSpecialplanContents(String spdpId, String sessionCstClsfCd, String clientMediaType, String expoMdaTpCd, String expoMmrClsfCd) throws RestException {
        return dspListApi("/specialplan/getSpecialplanContents", params(
                "spdpId"            , spdpId            ,
                "sessionCstClsfCd"  , sessionCstClsfCd  ,
                "clientMediaType"   , clientMediaType   ,
                "expoMdaTpCd"       , expoMdaTpCd       ,
                "expoMmrClsfCd"     , expoMmrClsfCd
                ), new TypeReference<List<SpecialplanDetailWithContentsRVO>>() {});
    }
    
    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_SPDP_DETAIL_LIST
            , key          = "{ #spdpId, #sessionCstClsfCd, #clientMediaType, #expoMdaTpCd, #expoMmrClsfCd }")
    public List<SpecialplanDetailWithContentsRVO> getSpecialplanContentsCachePut(String spdpId, String sessionCstClsfCd, String clientMediaType, String expoMdaTpCd, String expoMmrClsfCd) throws RestException {
        return getSpecialplanContents(spdpId, sessionCstClsfCd, clientMediaType, expoMdaTpCd, expoMmrClsfCd);
    }
    
    
    // order
    
    public MypageOrderStatusRVO getOrderCount(String cstId, String startYmd, String endYmd) throws RestException {
        return ordApi("/mypage/order/searchOrderCount", params(
                "cstId", cstId,
                "schSttDt", startYmd,
                "schEndDt", endYmd
                ), MypageOrderStatusRVO.class);
    }
    
    
    // stock API

    public List<StockRVO> getProductOrdPssQtyList(StockSVO svo) throws RestException {
        return ordListApi("/stock/selectProductOrdPssQtyList", svo, new TypeReference<List<StockRVO>>() {});
    }
    
    public List<TvshoppingScheduleWithProductRVO> getTvshoppingPssQtyList(List<TvshoppingScheduleWithProductRVO> rvo) throws RestException {
        return ordListApi("/stock/getTvshoppingPssQtyList", rvo, new TypeReference<List<TvshoppingScheduleWithProductRVO>>() {});
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
             , condition    = CACHE_ON_CONDITION            
             , cacheNames   = KEY_PRD_ORD_PSS_QTY
             , key          = "#prdId")
    public Integer getProductOrdPssQty(String prdId) throws RestException {
        StockSVO svo = new StockSVO();
        svo.setDpPrdId(prdId);
        return getProductOrdPssQtyList(svo).stream().mapToInt(StockRVO::getMaxOrdPssQty).sum();
    }
    
    /**
     * 신규추천GNB.상품코드조회.
     * 
     * @param command
     * @return
     * @throws RestException
     */
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition    = CACHE_ON_CONDITION            
            , cacheNames   = KEY_DP_RECOMMEND_GNB
            , key          = "{#ctgrCdId, #tmplNo, #dpCrnNo, #currentPage, #rowsPerPage}")
    public List<Map<String, Object>> getRecommendGnbPrdIds(String ctgrCdId, String tmplNo, String dpCrnNo, int currentPage, int rowsPerPage) throws RestException {
    	
    	List<Map<String, Object>> recommendPrdIds = dspApi("/recommend/getRecommendGnbPrdIds", params(
                "ctgrCdId", ctgrCdId
                ,"tmplNo", tmplNo
                ,"dpCrnNo", dpCrnNo
                ,"currentPage", currentPage
                ,"rowsPerPage", rowsPerPage
                ), List.class);
    	
    	return recommendPrdIds;
    }
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_60M
            , condition = CACHE_ON_CONDITION
            , cacheNames = KEY_DP_CATEGORY_ITEM
            , key = "{#svo.ctgrCdId, #svo.tmplNo, #svo.dpCrnNo, #svo.expoMdaTpCd}" )
    public List<DisplayCornerContentRVO> getCornerItemContent(DisplayCornerContentSVO svo) throws RestException{

        log.debug("getCornerItemContent REQ = " + svo);
        List<DisplayCornerContentRVO> pojo = dspListApi("/display/getCornerItemContent", svo, new TypeReference<List<DisplayCornerContentRVO>>(){});
        log.debug("getCornerItemContent RES = " + pojo);
        return pojo;

        // 아래는 원래 코드 (getECBasicInfo 에 있던 코드)
        /*
        if(isRedisDBUse) {
            try {
                displayCornerTargetRVO = dpTemplateMgmt.getDisplayCornerItemDetail(contentsSvo);
            }catch(Exception e) {
                LOG.error("redis 조회 실패, mysql로 전환", e);
            }
        }

        List<DisplayCornerContentRVO> todayKeywordList = null;

        if(displayCornerTargetRVO == null || displayCornerTargetRVO.getContents().size() == 0) {
            LOG.debug("mysql에 데이터 호출");
            RestResponse<List<DisplayCornerContentRVO>> contents = displayService.getCornerItemContent(contentsSvo);
            todayKeywordList = objectMapper.convertValue(contents.getData(), new TypeReference<List<DisplayCornerContentRVO>>() {});
            //ecBasicRVO.setTodayKeyword(contents.getData());
        }else {
            todayKeywordList = displayCornerTargetRVO.getContents();
            //ecBasicRVO.setTodayKeyword(displayCornerTargetRVO.getContents());
        }
        return todayKeywordList;
         */
    }
    
    public PagingVO<TvshoppingScheduleWithProductRVO> getTvshoppingScheduleListForActionBar(TvshoppingScheduleSVO svo) throws RestException {
        // clientMediaType 기본값 설정
        svo.setClientMediaType("EC");
        Map<String, Object> result = self.getTvShoppingSchedulePagingListForActionBarPojoMap(svo);
        PagingVO<TvshoppingScheduleWithProductRVO> pagingResult = fromPojoMap(result, new TypeReference<PagingVO<TvshoppingScheduleWithProductRVO>>() {});
        return pagingResult;
    }
    
	@Cacheable(cacheManager = XREDIS_CACHE_MANAGER_MISC
            , condition    = CACHE_ON_CONDITION            
            , cacheNames   = KEY_B2C_BROADCAST_POPUP
            , key          = "{#svo.searchDate}")
    public Map<String, Object> getTvShoppingSchedulePagingListForActionBarPojoMap(TvshoppingScheduleSVO svo) throws RestException {
		// clientMediaType 기본값 설정
        svo.setClientMediaType("EC");
		PagingVO<TvshoppingScheduleWithProductRVO> result = dspPageApi("/broadcastSchedule/getTvShoppingSchedulePagingListForActionBar", svo, new TypeReference<PagingVO<TvshoppingScheduleWithProductRVO>>() {});
    	
		if (Objects.nonNull(result)) {
            result.setList(Optional.ofNullable(result.getList()).map(Collection::stream).orElseGet(Stream::empty)
                    //.filter(sch -> CollectionUtils.isNotEmpty(sch.getProductList()))
                    .collect(toList()));
        }
        // API 호출 결과 null 인 경우 있음 
        return toPojoMap(ObjectUtils.defaultIfNull(result, new PagingVO<TvshoppingScheduleWithProductRVO>()));
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_5M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_RVWSPDP_DETAIL
            , key          = "{ #spdpId, #expoMdaTpCd, #expoMmrClsfCd, #rvwSpdpDtlId, #isPreview }")
    public RvwSpecialplanRVO getRvwSpecialplanDetail(String spdpId, String expoMdaTpCd, String expoMmrClsfCd, String rvwSpdpDtlId, String isPreview) throws RestException {
        return dspApi("/rvwspecialplan/rvwSpecialplanDetail", params(
                "spdpId"            , spdpId            ,
                "expoMdaTpCd"       , expoMdaTpCd       ,
                "expoMmrClsfCd"     , expoMmrClsfCd     ,
                "rvwSpdpDtlId"      , rvwSpdpDtlId      ,
                "isPreview"         , isPreview
        ), RvwSpecialplanRVO.class);
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_5M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_RVWSPDP_PGMVOD_LIST
            , key          = "{ #spdpId, #expoMmrClsfCd, #replayExpoCont }")
    public List<RvwProductRVO> getPgmVodList(String spdpId, String expoMmrClsfCd, int replayExpoCont) throws RestException {
        return dspListApi("/rvwspecialplan/pgmVodList", params(
                "spdpId"            , spdpId            ,
                "expoMmrClsfCd"     , expoMmrClsfCd     ,
                "replayExpoCont"    , replayExpoCont
        ), new TypeReference<List<RvwProductRVO>>() {});
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_5M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_RVWSPDP_PGM_LIST
            , key          = "{ #spdpId, #type, #replayExpoCont }")
    public List<RvwPgmRVO> getPgmList(String spdpId, String type, int replayExpoCont) throws RestException {
        return dspListApi("/rvwspecialplan/pgmList", params(
                "spdpId"            , spdpId            ,
                "type"              , type              ,
                "replayExpoCont"    , replayExpoCont
        ), new TypeReference<List<RvwPgmRVO>>() {});
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_5M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_RVWSPDP_PGM_PRODUCT_LIST
            , key          = "{ #brdSchdId, #expoMmrClsfCd }")
    public List<RvwProductRVO> getPgmProductList(String brdSchdId, String expoMmrClsfCd) throws RestException {
        return dspListApi("/rvwspecialplan/pgmProductList", params(
                "brdSchdId"         , brdSchdId         ,
                "expoMmrClsfCd"     , expoMmrClsfCd
        ), new TypeReference<List<RvwProductRVO>>() {});
    }
    
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_5M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_RVWSPDP_PGM_PRODUCT_LIST
            , key          = "{ #svo.rvwSpdpId, #svo.rvwSpdpDtlId, #svo.rvwSpdpDtlCtntNo, #svo.expoMmrClsfCd, #svo.cstId, #svo.searchType }")
    public RvwSpecialplanCtntWithProductRVO getRvwSpecialplanCtnt(RvwSpecialplanCtntCtlSVO svo) throws RestException {
        return dspApi("/rvwspecialplan/rvwSpecialplanCtnt", svo, RvwSpecialplanCtntWithProductRVO.class);
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition = CACHE_ON_CONDITION
            , cacheNames = KEY_B2C_DP_CRN_PGMVOD_LIST
            , key = "{#svo.brdPgmId, #svo.cstGdTpCd, #svo.cstClsfCd}")
    public List<RvwProductRVO> getCrnPgmVodList(DspCrnSVO svo) throws RestException {
                return dspListApi("/display/getCrnPgmVodList", svo, new TypeReference<List<RvwProductRVO>>() {});
    }

    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_TTL_10M
            , condition = CACHE_ON_CONDITION
            , cacheNames = KEY_B2C_DP_CRN_PGMVOD_LIST
            , key = "{#brdPgmId, #cstGdTpCd, #cstClsfCd}")
    public List<RvwProductRVO> getCrnPgmVodListCachePut(String brdPgmId, String cstGdTpCd, String cstClsfCd) throws RestException {
        DspCrnSVO svo = new DspCrnSVO();
        svo.setBrdPgmId(brdPgmId);
        svo.setCstGdTpCd(cstGdTpCd);
        svo.setCstClsfCd(cstClsfCd);

        return getCrnPgmVodList(svo);
    }

    /**
     * 편성표용 편성표 목록 불러오기 (숏폼포함)
     * @param type  "1" : TV쇼핑 편성, "2" : TV플러스 편성
     * @param searchDate
     * @param sessionCstClsfCd
     * @return
     * @throws RestException
     */
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_60M
            , condition     = CACHE_ON_CONDITION
            , cacheNames    = KEY_B2C_BROADCAST_LIST
            , key           = "{ #type, #searchDate, #sessionCstClsfCd, #cstGdTpCd}")
    public Map<String, Object> getScheduleTvShoppingSchedulePagingListPojoMap(String type, String searchDate, String sessionCstClsfCd, String cstGdTpCd) throws RestException {

        String cstId = SessionUtil.getCstId();

        String uri = StringUtils.equals(type, "2")
                ? "/broadcastSchedule/getScheduleTvPlusSchedulePagingList"
                : "/broadcastSchedule/getScheduleTvShoppingSchedulePagingList";
        PagingVO<TvshoppingScheduleWithProductRVO> result = dspPageApi(uri, params(
                "searchDate"        , searchDate        ,
                "sessionCstClsfCd"  , sessionCstClsfCd  ,
                "cstGdTpCd"         , cstGdTpCd         ,
                "cstId"             , cstId             ,
                "clientMediaType"   , "EC"              ,    // 기본값 설정
                "currentPage"       , "1"               ,
                "rowsPerList"       , "100"             ,    // 임의 큰 값
                "rowsPerPage"       , "1"
                ), new TypeReference<PagingVO<TvshoppingScheduleWithProductRVO>>() {});
        // productList empty 인 경우 필터링
        if (Objects.nonNull(result)) {
            result.setList(Optional.ofNullable(result.getList()).map(Collection::stream).orElseGet(Stream::empty)
                    .filter(sch -> CollectionUtils.isNotEmpty(sch.getProductList()))
                    .collect(toList()));
        }
        // API 호출 결과 null 인 경우 있음
        return toPojoMap(ObjectUtils.defaultIfNull(result, new PagingVO<TvshoppingScheduleWithProductRVO>()));
    }

    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_TTL_60M
            , condition     = CACHE_ON_CONDITION
            , cacheNames    = KEY_B2C_BROADCAST_LIST
            , key           = "{ #type, #searchDate, #sessionCstClsfCd, #cstGdTpCd}")
    public Map<String, Object> getScheduleTvShoppingSchedulePagingListPojoMapCachePut(String type, String searchDate, String sessionCstClsfCd, String cstGdTpCd) throws RestException {
        return getScheduleTvShoppingSchedulePagingListPojoMap(type, searchDate, sessionCstClsfCd, cstGdTpCd);
    }

    public List<TvshoppingScheduleWithProductRVO> getScheduleTvShoppingSchedulePagingList(String type, String searchDate, String sessionCstClsfCd, String cstGdTpCd) throws RestException {
        Map<String, Object> result = self.getScheduleTvShoppingSchedulePagingListPojoMap(type, searchDate, sessionCstClsfCd, cstGdTpCd);
        PagingVO<TvshoppingScheduleWithProductRVO> pagingResult = fromPojoMap(result, new TypeReference<PagingVO<TvshoppingScheduleWithProductRVO>>() {
        });
        return pagingResult.getList();
    }

    /**
     * 편성표 조회 (캐시 갱신)
     * 새로고침 버튼 클릭 시 호출되어 캐시를 강제로 갱신합니다.
     */
    public List<TvshoppingScheduleWithProductRVO> getScheduleTvShoppingSchedulePagingListWithCacheRefresh(String type, String searchDate, String sessionCstClsfCd, String cstGdTpCd) throws RestException {
        Map<String, Object> result = self.getScheduleTvShoppingSchedulePagingListPojoMapCachePut(type, searchDate, sessionCstClsfCd, cstGdTpCd);
        PagingVO<TvshoppingScheduleWithProductRVO> pagingResult = fromPojoMap(result, new TypeReference<PagingVO<TvshoppingScheduleWithProductRVO>>() {});
        return pagingResult.getList();
    }

    public String getDmTpCdByCtgrCdId(String ctgrCdId) throws RestException {
        return dspApiGet("/display/getDmTpCdByCtgrCdId", params(
                "ctgrCdId"  , ctgrCdId
                ), String.class);
    }

    public List<CategoryRVO> getSubCategories(String ctgrCdId) throws RestException {
        return dspApiGet("/display/getSubCategories", params(
                "ctgrCdId"  , ctgrCdId
                ), new TypeReference<List<CategoryRVO>>() {});
    }
}
