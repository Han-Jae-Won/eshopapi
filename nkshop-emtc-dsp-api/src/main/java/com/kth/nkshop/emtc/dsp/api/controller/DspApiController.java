package com.kth.nkshop.emtc.dsp.api.controller;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.google.common.collect.ImmutableMap;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;
import com.kth.nkshop.emtc.dsp.api.service.impl.DspComp;
import com.kth.nkshop.emtc.dsp.api.service.impl.DspTmplComp;

@RestController
@RequestMapping("/api/dsp")
public class DspApiController {
    
    @Autowired
    private DspComp dspComp;
    
    @Autowired
    private DspTmplComp dspTmplComp;
    
    private <T> Map<String, Object> success(T data) {
        return ImmutableMap.<String, Object>builder()
                .put("resultCode"   , HttpStatus.OK.toString())
                .put("resultMessage", "OK")
                .put("data"         , data)
                .build();
    }
    
    @PostMapping("/getCategoryTemplate")
    public Map<String, Object> getCategoryTemplate(@Valid @RequestBody DisplayTemplateSVO svo) throws Exception {
        return success(dspTmplComp.getCategoryTemplate(svo));
    }
    
    @GetMapping("/categoryTemplate")
    public Map<String, Object> getCategoryTemplate(
            @RequestParam(name="ctgrCdId"  , required=false) String ctgrCdId    ,
            @RequestParam(name="tmplNo"    , required=false) String tmplNo      ) throws Exception {
        return success(dspTmplComp.getCategoryTemplateSimple(ctgrCdId, tmplNo));
    }
    
    @GetMapping("/dpctgr/dp/map")
    public Map<String, Object> getDisplayCategoryDpMap(
            @RequestParam(name="storeClsfCd"    , required=false) String storeClsfCd    ,
            @RequestParam(name="upperCtgrCdId"  , required=false) String upperCtgrCdId  ,
            @RequestParam(name="ctgrDepthDg"    , required=false) String ctgrDepthDg    ,
            @RequestParam(name="groupBy"        , required=false) String groupBy        ) {
        return success(dspComp.getDisplayCategoryDpMap(storeClsfCd, upperCtgrCdId, ctgrDepthDg, groupBy));
    }
    
    @GetMapping("/product/wishlist")
    public Map<String, Object> wishlist(
            @RequestParam(name="cstId"  , required=false) String cstId,
            @RequestParam(name="prdIds" , required=false) List<String> prdIds) {
        return success(dspComp.getWishlistMap(cstId, prdIds));
    }
    
    @GetMapping("/product/evalscr")
    public Map<String, Object> evalscr(@RequestParam(name="prdIds", required=false) List<String> prdIds) {
        return success(dspComp.getPrdEvalScr(prdIds));
    }
    
    @GetMapping("/product/gdascnt")
    public Map<String, Object> gdascnt(
            @RequestParam(name="prdIds"     , required=false) List<String> prdIds,
            @RequestParam(name="pkprdId"    , required=false) String pkprdId     ) {
        return success(dspComp.getGdasCnt(prdIds, pkprdId));
    }
    
    @GetMapping("/product/ntfcbest")
    public Map<String, Object> getBestBrdNtfcProductSummary(
            @RequestParam(name="ymd"            , required=false) String ymd            ,
            @RequestParam(name="addDay"         , required=false) String addDay         ,
            @RequestParam(name="n"              , required=false) String n              ,
            @RequestParam(name="expoMmrClsfCd"  , required=false) String expoMmrClsfCd  ) {
        return success(dspComp.getBestBrdNtfcProductSummary(ymd, NumberUtils.toInt(addDay, -7), NumberUtils.toInt(n, 10), expoMmrClsfCd));
    }

}
