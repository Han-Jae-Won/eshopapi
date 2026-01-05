package com.kth.nkshop.emc.dsp.web.service.impl;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toSet;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.lang3.reflect.MethodUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.google.common.collect.ImmutableMap;
import com.kth.nkshop.emc.dsp.web.service.impl.DspApiPx.ApiDef;

import lombok.extern.slf4j.Slf4j;

@Slf4j
// @Aspect
@Component
public class DspAdm {
    
    @Autowired
    private DspApi dspApi;
    
    @Autowired
    private DspApiPx dspApiPx;
   
    @Async
    public void timeDealProductPriceMapCachePutAsync(String tmdlNo, List<String> prdIds, String cstId, String sessionCstClsfCd, String deviceType, String clientMediaType, String ordMdaTpCd, String slMdaTpCd) {
        try {
            dspApi.timeDealProductPriceMapCachePut(tmdlNo, prdIds, cstId, sessionCstClsfCd, deviceType, clientMediaType, ordMdaTpCd, slMdaTpCd);            
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
    }
    
    // 사용하지 않음
    /*
    @Async
    public void brdScheduleProductDtlListCachePutAsync(String brdSchdId, List<String> prdIds, String cstId, String sessionCstClsfCd, String deviceType, String clientMediaType, String ordMdaTpCd, String slMdaTpCd) {
        try {
            dspApi.getBroadcastScheduleProductListCachePut(brdSchdId, prdIds, cstId, sessionCstClsfCd, deviceType, clientMediaType, ordMdaTpCd, slMdaTpCd);
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
    }
    */

    public Object cachePut(String method, String[] values) throws Exception {
//        log.info("--> cachePut method = {}, values = {}", method, Arrays.toString(values));
        int[] idx = {-1};
        Class<?>[] parameterTypes = Stream.<Method>of(dspApi.getClass().getDeclaredMethods())
                .filter(m -> StringUtils.equals(m.getName(), method))
                .filter(m -> m.getParameterCount() == ArrayUtils.getLength(values))
                .map(m -> m.getParameterTypes())
                .findFirst().orElse(new Class[0]);
        Object[] args = Stream.<String>of(values)
                .peek(value -> idx[0]++)
                .map(value -> StringUtils.equals(value, "null")
                            ? null
                            : parameterTypes[idx[0]].equals(Integer.class)
                                ? NumberUtils.toInt(value)
                                : StringUtils.startsWith(value, "[") && StringUtils.endsWith(value, "]")
                                    ? Stream.of(StringUtils.splitPreserveAllTokens(StringUtils.substringBetween(value, "[", "]"), ";")).collect(toList())
                                    : value.toString())
                .toArray(Object[]::new);
        // null key 예외처리
        if (ArrayUtils.getLength(args) == 1 && args[0] == null) {
            args[0] = String.valueOf(args[0]);
        }
        return MethodUtils.invokeMethod(dspApi, method, args, parameterTypes);
    }
    
    public Map<String, Object> cachePut(String method, List<String[]> values) throws Exception {
        int valuesCount = values == null ? 0 : values.size();
        int[] ret = {0};
        Optional.ofNullable(values).map(Collection::stream).orElseGet(Stream::empty).forEach(v -> {
            try {
                cachePut(method, v);
                ret[0]++;
            } catch (Exception e) {
                log.warn(e.getMessage(), e);
                // 불필요
                // throw new RuntimeException(e);
            }
        });
        return ImmutableMap.<String, Object>builder()
                .put("valuesCount", valuesCount)
                .put("resultCount", ret[0])
                .put("result", valuesCount - ret[0])
                .build();
    }
    
    public Map<String, Map<String, Object>> cachePut(String method, String values) throws Exception {
//        log.info("## cachePut method = {}, values = {}", method, values);
        Map<String, Set<String>> cachePutRequest = Optional.ofNullable(StringUtils.split(values, "|")).map(Stream::<String>of).orElseGet(Stream::empty).collect(groupingBy(
                v -> StringUtils.contains(v, ":") ? StringUtils.substringBeforeLast(v, ":") : "",
                HashMap::new,
                mapping(v -> StringUtils.contains(v, ":") ? StringUtils.substringAfterLast(v, ":") : v, toSet())));
        Map<String, Map<String, Object>> result = new LinkedHashMap<>();
        cachePutRequest.entrySet().stream().forEach(entry -> {
            String cachePutMethod = StringUtils.isBlank(entry.getKey()) ? method : dspApi.getCachePutMethod(entry.getKey());
            if (StringUtils.isBlank(cachePutMethod)) {
                log.warn("# cachePut method is null : {}", entry.getValue());
                return;
            }
            try {
                List<String[]> valueList = entry.getValue().stream().map(v -> StringUtils.splitPreserveAllTokens(v, ",")).collect(toList());
                result.put(cachePutMethod, cachePut(cachePutMethod, valueList));
            } catch (Exception e) {
                log.warn(e.getMessage(), e);
            }
        });
        return result;
    }
    
    @Async
    public Map<String, Map<String, Object>> cachePutAsync(String method, String values) throws Exception {
        return cachePut(method, values);
    }
    
    public Map<String, ApiDef> loadDspApiPxMap() {
    	return dspApiPx.loadApiMap();
    }
    
    // TODO 추가 검토 필요
    // @After("execution(* com.kth.nkshop.emc.dsp.web.service.impl.DspApi.*(..)) && @annotation(org.springframework.cache.annotation.Cacheable)")
    public void setCacheKey(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature)joinPoint.getSignature();
        Method method = signature.getMethod();
        if (StringUtils.equals(method.getName(), "cacheKey")) {
            return;
        }
        log.info("## setCacheKey start : {}", method.getName());
        Cacheable cacheableAnnotation = method.getAnnotation(Cacheable.class);
        if (Objects.isNull(cacheableAnnotation)) {
            return;
        }
        String[] cacheNames = cacheableAnnotation.cacheNames();
        if (ArrayUtils.isEmpty(cacheNames)) {
            return;
        }
        String[] cacheKeyDefs = StringUtils.split(cacheableAnnotation.key(), "{}, #");
        String[] pNames = signature.getParameterNames();
        Object[] pValues = joinPoint.getArgs();
        if (ArrayUtils.getLength(pNames) != ArrayUtils.getLength(pValues)) {
            return;
        }
        Map<String, Object> params = IntStream.range(0, pNames.length).collect(LinkedHashMap::new, (m, i) -> m.put(pNames[i], pValues[i]), LinkedHashMap::putAll);
        Object[] cacheKeys = Stream.of(cacheKeyDefs).map(k -> params.get(k)).toArray(Object[]::new);
        String cacheKey = dspApi.cacheKey(cacheNames[0], cacheKeys, pValues);
        log.info("## setCacheKey end : {}", cacheKey);
    }
    
}
