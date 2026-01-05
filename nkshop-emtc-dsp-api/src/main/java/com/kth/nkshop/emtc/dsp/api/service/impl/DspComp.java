package com.kth.nkshop.emtc.dsp.api.service.impl;

import static java.util.stream.Collectors.toMap;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.DspDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.ProductService;

@Component
public class DspComp {
    
    private final Logger log = LoggerFactory.getLogger(getClass());
    
    @Autowired
    private DspDspDbMapper dspMapper;
    
    @Autowired
    private ProductService productService;
    
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");

    private String getDate(String date, int addDay) {
        String result = null;
        try {
            result = dateFormat.format(new Date(dateFormat.parse(date).getTime() + 3600000L * 24 * addDay));
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result;
    }

    public Map<String, Boolean> getWishlistMap(String cstId, List<String> prdIds) {
        Map<String, Boolean> reqMap = Optional.ofNullable(prdIds).map(Collection::stream).orElseGet(Stream::empty)
                .collect(toMap(Function.identity(), p -> false, (a, b) -> a, LinkedHashMap<String, Boolean>::new));
        if (StringUtils.isEmpty(cstId)) {
            return reqMap;
        }
        try {
            Map<String, Boolean> wishListMap = Optional.ofNullable(dspMapper.selectWishlistPrdIds(cstId, prdIds)).map(Collection::stream).orElseGet(Stream::empty)
                    .collect(toMap(Function.identity(), p -> true, (a, b) -> a, LinkedHashMap<String, Boolean>::new));
            reqMap.putAll(wishListMap);
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return reqMap;
    }
    
    public Map<String, Object> getPrdEvalScr(List<String> prdIds) {
        return dspMapper.selectGdasCntTotal(prdIds, null, false, false);
    }
    
    public Map<String, Integer> getGdasCnt(List<String> prdIds, String pkprdId) {
        return dspMapper.selectGdasCnt(prdIds, pkprdId);
    }
    
    public Map<String, Map<String, Object>> getDisplayCategoryDpMap(String storeClsfCd, String upperCtgrCdId, String ctgrDepthDg, String groupBy) {
        return dspMapper.selectDisplayCategoryDpMap(storeClsfCd, upperCtgrCdId, ctgrDepthDg, groupBy);
    }
    
    public List<ProductSummaryRVO> getBestBrdNtfcProductSummary(String ymd, int addDay, int n, String expoMmrClsfCd) {
        List<String> prdIds = dspMapper.selectBestBrdNtfcPrdIds(getDate(ymd, addDay), ymd, n);
        if (CollectionUtils.isEmpty(prdIds)) {
            return new ArrayList<>();
        }
        ProductSummarySVO svo = new ProductSummarySVO();
        svo.setExpoMmrClsfCd(expoMmrClsfCd);
        svo.setPrdIds(prdIds);
        svo.setOrderBy("PRDIDS");
        return productService.getProductSummaryInfoList(svo);
    }

}
