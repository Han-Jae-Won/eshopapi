package com.kth.nkshop.emtc.dsp.api.dao.dspdb;

import static java.util.function.Function.identity;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;

@Mapper
@Repository
public interface DspDspDbMapper {
    
    final Logger log = LoggerFactory.getLogger(DspDspDbMapper.class);
    
    List<String> selectWishlistPrdIds(@Param("cstId") String cstId, @Param("prdIds") List<String> prdIds);
    
    List<Map<String, Object>> selectGdasSummary(
            @Param("prdIds")    List<String> prdIds ,
            @Param("pkprdId")   String pkprdId      ,
            @Param("isImg")     Boolean isImg       ,
            @Param("isBest")    Boolean isBest
            );
    
    default
    Map<String, Object> sumMapValue(Map<String, Object> a, Map<String, Object> b, String key) {
        a.put(key, MapUtils.getLongValue(a, key, 0) + MapUtils.getLongValue(b, key, 0));
        return a;
    }
    
    default
    Map<String, Object> sumMapValue(List<Map<String, Object>> list, String ... keys) {
        return list.stream().reduce(Maps.newLinkedHashMap(), (a, b) -> {
            Stream.of(keys).forEach(key -> {
                sumMapValue(a, b, key);
            });      
            return a;
        });        
    }
    
    default
    long sumMapValueLong(List<Map<String, Object>> list, String key) {
        return MapUtils.getLongValue(sumMapValue(list, new String[] {key}), key, 0);
    }
    
    default
    int sumMapValueInt(List<Map<String, Object>> list, String key) {
        return MapUtils.getIntValue(sumMapValue(list, new String[] {key}), key, 0);
    }
    
    default
    Map<String, Object> selectGdasCntTotal(List<String> prdIds, String pkprdId, Boolean isImg, Boolean isBest) {
        List<Map<String, Object>> list = selectGdasSummary(prdIds, pkprdId, isImg, isBest);
        Map<String, Object> total = sumMapValue(list, "gdasCunt", "gdasSumScr");
        int size        = CollectionUtils.size(list);        
        long gdasCunt   = MapUtils.getLongValue(total, "gdasCunt");
        long gdasSumScr = MapUtils.getLongValue(total, "gdasSumScr");
        int gdasAvgScr  = size == 0 ? 0 : (int)Math.round(gdasSumScr / gdasCunt); 
        int starScore   = (int)Math.ceil(gdasAvgScr / 10);        
        return ImmutableMap.<String, Object>builder()
                .put("gdasCunt"     , gdasCunt)
                .put("gdasSumScr"   , gdasSumScr)
                .put("gdasAvgScr"   , gdasAvgScr)
                .put("starScore"    , starScore)
                .put("list"         , list)
                .build();
    }
    
    default
    Map<String, Integer> selectGdasCnt(List<String> prdIds, String pkprdId) {
        return ImmutableMap.<String, Integer>builder()
                .put("totalCnt", sumMapValueInt(selectGdasSummary(prdIds, pkprdId, false, false), "gdasCunt"))
                .put("photoCnt", sumMapValueInt(selectGdasSummary(prdIds, pkprdId, true, false), "gdasCunt"))
                .build();        
    }
    
    List<Map<String, Object>> selectBroadcastSchedule(@Param("prdIds") List<String> prdIds);
    
    default
    Map<String, Boolean> prdOnAir(List<String> prdIds) {
        Map<String, Boolean> result = Optional.ofNullable(prdIds).map(Collection::stream).orElseGet(Stream::empty).collect(toMap(identity(), prdId -> false));
        try {
            Map<String, Boolean> prdOnAir = selectBroadcastSchedule(prdIds).stream().collect(toMap(
                    m -> MapUtils.getString(m, "prdId") ,
                    m -> MapUtils.getBoolean(m, "onair"),
                    (a, b) -> a || b, HashMap::new));
            result.putAll(prdOnAir);
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result;
    }
    
    default
    Map<String, Boolean> prdOnAir(String[] prdIds) {
        return prdOnAir(Arrays.asList(prdIds));
    }
    
    List<Map<String, Object>> selectDisplayCornerExpo(
            @Param("ctgrCdId")      String ctgrCdId     ,
            @Param("tmplNo")        String tmplNo       ,
            @Param("dpCrnNo")       String dpCrnNo      ,
            @Param("dpCrnItmNo")    String dpCrnItmNo   ,
            @Param("crnExpoInfoCd") String crnExpoInfoCd
            );
    
    default
    Map<String, List<Map<String, Object>>> selectDisplayCornerExpoGroupBy(String ctgrCdId, String tmplNo, String groupByKey) {
        return selectDisplayCornerExpo(ctgrCdId, tmplNo, null, null, null).stream().collect(groupingBy(m -> MapUtils.getString(m, groupByKey),LinkedHashMap::new,toList()));
    }
    
    default
    Map<String, String> selectDisplayCornerExpoMap(String ctgrCdId, String tmplNo) {
        return selectDisplayCornerExpo(ctgrCdId, tmplNo, null, null, null).stream().collect(
                LinkedHashMap::new,
                (m, v) -> m.put(MapUtils.getString(v, "key"), MapUtils.getString(v, "val")),
                LinkedHashMap::putAll);
    }
    
    List<Map<String, Object>> selectDisplayCornerUrl(
            @Param("ctgrCdId")      String ctgrCdId     ,
            @Param("tmplNo")        String tmplNo       ,
            @Param("dpCrnNo")       String dpCrnNo      ,
            @Param("dpCrnItmNo")    String dpCrnItmNo   ,
            @Param("expoMdaTpCd")   String expoMdaTpCd
            );
    
    default
    Map<String, Map<String, Object>> selectDisplayCornerUrlMap(String ctgrCdId, String tmplNo, String expoMdaTpCd) {
        return selectDisplayCornerUrl(ctgrCdId, tmplNo, null, null, expoMdaTpCd).stream().collect(
                LinkedHashMap::new,
                (m, v) -> m.put(MapUtils.getString(v, "key"), v),
                LinkedHashMap::putAll);
    }
    
    List<Map<String, Object>> selectDisplayCategoryDp(
            @Param("storeClsfCd")   String storeClsfCd  ,
            @Param("upperCtgrCdId") String upperCtgrCdId,
            @Param("ctgrDepthDg")   String ctgrDepthDg
            );
    
    default
    Map<String, Map<String, Object>> selectDisplayCategoryDpMap(String storeClsfCd, String upperCtgrCdId, String ctgrDepthDg, String groupBy) {
        return selectDisplayCategoryDp(storeClsfCd, upperCtgrCdId, ctgrDepthDg).stream().collect(
                LinkedHashMap::new,
                (m, v) -> m.put(MapUtils.getString(v, groupBy), v),
                LinkedHashMap::putAll);                
    }
    
    List<Map<String, Object>> selectBestBrdNtfcProduct(
            @Param("fromDate")  String  fromDate ,
            @Param("toDate")    String  toDate   ,
            @Param("n")         Integer n
            );
    
    default
    List<String> selectBestBrdNtfcPrdIds(String fromDate, String toDate, Integer n) {
        return selectBestBrdNtfcProduct(fromDate, toDate, n).stream()
                .map(m -> MapUtils.getString(m, "prdId"))
                .collect(toList());
    }

}
