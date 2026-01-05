package com.kth.nkshop.emc.cstord.web.service.impl;

import static com.kth.nkshop.emc.cstord.web.config.XRedisConfig.*;
import static java.util.stream.Collectors.toList;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.etc.FooterRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.ImmutableMap;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlBrdSchdSecondListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlSchdInfoListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlSchdSecondListRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockSVO;

import lombok.extern.slf4j.Slf4j;
import net.logstash.logback.encoder.org.apache.commons.lang3.RegExUtils;

@Slf4j
@Component
public class CstOrdApi {

    @Value("${api.mobilelive.url}")
    private String mlApiUrl;

    @Value("${api.dsp.url}")
    private String dspApiUrl;
    
    @Value("${api.custord.url}")
    private String ordApiUrl;

    @Value("${api.mobilelive.pctrPlayUrlAddr.FL:rtmp://livetv.kshop.co.kr/livetv4/_definist_/filelive4/playlist}")
    private String pctrPlayUrlAddrFL;

    @Autowired
    private RestUtil restUtil;
    
    @Autowired 
    private CstOrdApi self;

    private ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private Pattern nonDigitPattern = Pattern.compile("[\\D]");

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

    // API Map Params
    private Map<String, Object> params(Object ... params) {
        int count = (params == null || params.length % 2 == 1) ? 0 : params.length / 2;
        return IntStream.range(0, count).boxed()
                .collect(LinkedHashMap::new, (m, i) -> m.put(params[i * 2].toString(), params[i * 2 + 1]), LinkedHashMap::putAll);
    }
    
    private <T> List<T> ordListApi(String uri, Object reqObj, TypeReference<List<T>> rspType) throws RestException {
        return listApi(ordApiUrl, uri, reqObj, rspType);
    }

    // Mobile Live API
    public <T> T mlApi(String uri, Object reqObj, Class<T> rspType) throws RestException {
        return api(mlApiUrl, uri, reqObj, rspType);
    }

    public String key(Collection<?> list) {
        String val = Optional.ofNullable(list).map(Collection::stream).orElseGet(Stream::empty)
                .map(String::valueOf)
                .collect(Collectors.joining(";"));
        return "[" + val + "]";
    }
    
    private <T> PagingVO<T> dspPageApi(String uri, Object reqObj, TypeReference<PagingVO<T>> rspType) throws RestException {
        return pageApi(dspApiUrl, uri, reqObj, rspType);
    }
    
    private <T> PagingVO<T> pageApi(String baseUrl, String uri, Object reqObj, TypeReference<PagingVO<T>> rspType) throws RestException {
        return api(baseUrl, uri, reqObj, rspType);
    }
    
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

    // mobileLive API
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
            , condition     = CACHE_ON_CONDITION
            , cacheNames    = KEY_ML_BROADCAST_LIST
            , key           = "{ #date, #cstClsfCd, #clientMediaType }")
    public List<MlSchdInfoListRVO> getMLBScheduleList(String date, String cstClsfCd, String clientMediaType) throws RestException {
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
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_60M
            , condition = CACHE_ON_CONDITION
            , cacheNames = KEY_DP_CATEGORY_ITEM
            , key = "{#svo.ctgrCdId, #svo.tmplNo, #svo.dpCrnNo, #svo.expoMdaTpCd}" )
    public List<DisplayCornerContentRVO> getCornerItemContent(DisplayCornerContentSVO svo) throws Exception{
        return dspListApi("/display/getCornerItemContent", svo, new TypeReference<List<DisplayCornerContentRVO>>(){});
    }
    public <T> T dspApi(String uri, Object reqObj, Class<T> rspType) throws RestException {
        return api(dspApiUrl, uri, reqObj, rspType);
    }
    private <T> List<T> dspListApi(String uri, Object reqObj, TypeReference<List<T>> rspType) throws RestException {
        return listApi(dspApiUrl, uri, reqObj, rspType);
    }
    private <T> List<T> listApi(String baseUrl, String uri, Object reqObj, TypeReference<List<T>> rspType) throws RestException {
        List<T> rsp = api(baseUrl, uri, reqObj, rspType);
        return Optional.ofNullable(rsp).orElseGet(ArrayList<T>::new);
    }
    private <T> T api(String baseUrl, String uri, Object reqObj, TypeReference<T> rspType) throws RestException {
        RestResponse<T> rsp = api(baseUrl, uri, reqObj);
        return objectMapper.convertValue(rsp.getData(), rspType);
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

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_DP_ETC
            , key          = "'footer'")
    public FooterRVO getFooterInfo() throws RestException {
        return dspApi("/display/getFooterInfo", params(), FooterRVO.class);
    }
    
    /*  // KEY_DP_CATEGORY_MENU 대신 KEY_DP_CATEGORY_GNB 사용 (위 코드)
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_60M
            , condition = CACHE_ON_CONDITION
            , cacheNames = KEY_DP_CATEGORY_MENU
            , key = "{#svo.expoMdaTpCd}")
    public List<DisplayCategoryRVO> getMenuDisplayCategoryList(DisplayCategorySVO svo) throws Exception{
        RestResponse<List<DisplayCategoryRVO>> response = (RestResponse<List<DisplayCategoryRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/data/getMenuDisplayCategoryList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        return response.getData();
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_60M
            , condition = CACHE_ON_CONDITION
            , cacheNames = KEY_DP_CATEGORY_ALL
            , key = "{#svo.expoMdaTpCd}")
    public List<DisplayCategoryRVO> getAllDisplayCategoryList(DisplayCategorySVO svo) throws Exception{
        RestResponse<List<DisplayCategoryRVO>> response = (RestResponse<List<DisplayCategoryRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/data/getMenuDisplayCategoryList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        return response.getData();
    }*/
    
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

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_DEFAULT
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_DP_CATEGORY_ALL
            , key          = "#expoMmrClsfCd")
    public List<DisplayCategoryRVO> getAllDisplayCategory(String expoMmrClsfCd) throws RestException {
        return dspListApi("/display/getAllDpCtgr", params(
                "storeClsfCd"      , "001"         ,   // 전시 카테고리
                "expoMmrClsfCd"    , expoMmrClsfCd ,
                "expoMdaTpCd"      , ""            ,   // 현재 사용하고 있지 않음
                "ctgrDepthDg"      , 0             ,   // 현재 0
                "dpYn"             , "Y"           ,
                "useYn"            , "Y"
        ), new TypeReference<List<DisplayCategoryRVO>>() {});
    }
    
    public PagingVO<TvshoppingScheduleWithProductRVO> getTvshoppingScheduleListForActionBar(TvshoppingScheduleSVO svo) throws RestException {
        Map<String, Object> result = self.getTvShoppingSchedulePagingListForActionBarPojoMap(svo);
        PagingVO<TvshoppingScheduleWithProductRVO> pagingResult = fromPojoMap(result, new TypeReference<PagingVO<TvshoppingScheduleWithProductRVO>>() {});
        return pagingResult;
    }
    
	@Cacheable(cacheManager = XREDIS_CACHE_MANAGER_MISC
            , condition    = CACHE_ON_CONDITION            
            , cacheNames   = KEY_BROADCAST_POPUP
            , key          = "{#svo.sessionCstClsfCd}")
    public Map<String, Object> getTvShoppingSchedulePagingListForActionBarPojoMap(TvshoppingScheduleSVO svo) throws RestException {
		PagingVO<TvshoppingScheduleWithProductRVO> result = dspPageApi("/broadcastSchedule/getTvShoppingSchedulePagingListForActionBar", svo, new TypeReference<PagingVO<TvshoppingScheduleWithProductRVO>>() {});
    	
		if (Objects.nonNull(result)) {
            result.setList(Optional.ofNullable(result.getList()).map(Collection::stream).orElseGet(Stream::empty)
                    .filter(sch -> CollectionUtils.isNotEmpty(sch.getProductList()))
                    .collect(toList()));
        }
        // API 호출 결과 null 인 경우 있음 
        return toPojoMap(ObjectUtils.defaultIfNull(result, new PagingVO<TvshoppingScheduleWithProductRVO>()));
    }
}
