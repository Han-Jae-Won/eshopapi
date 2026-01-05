package com.kth.nkshop.emc.dsp.web.controller.api;

import java.util.Map;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.dsp.web.service.DisplayEMCService;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.kth.nkshop.emc.dsp.web.service.impl.DspAdm;

@RestController("DspAdmApiController")
@RequestMapping(value = "/web/api/adm")
@RequiredArgsConstructor
public class AdmApiController {

    private final DisplayEMCService displayEMCService;
    
    @Autowired
    private DspAdm dspAdm;
    
    @GetMapping("/cachePut")
    public Map<String, Object> cachePutGet(
            @RequestParam(name="method"     , required=false) String method     ,
            @RequestParam(name="values"     , required=false) String values     ,
            @RequestParam(name="async"      , required=false) String async      ) throws Exception {
        return result("0", BooleanUtils.toBoolean(async)
                ? dspAdm.cachePutAsync(method, values)
                : dspAdm.cachePut(method, values));
    }
    
    @PostMapping("/cachePut")
    public Map<String, Object> cachePutPost(@RequestBody Map<String, Object> body) throws Exception {
        String method       = MapUtils.getString(body, "method");
        String values       = MapUtils.getString(body, "values");
        String async        = MapUtils.getString(body, "async");
        return result("0", BooleanUtils.toBoolean(async)
                ? dspAdm.cachePutAsync(method, values)
                : dspAdm.cachePut(method, values));
    }
    
    @GetMapping("/px/load")
    public Map<String, Object> loadApiPx() {
    	return result("0", dspAdm.loadDspApiPxMap());
    }
    
    private Map<String, Object> result(String code, Object data) {
        return ImmutableMap.<String, Object>builder()
                .put("result"   , code)
                .put("data"     , ObjectUtils.defaultIfNull(data, Maps.newHashMap()))
                .build();
    }

    @ApiOperation(value = "카테고리메서드 캐시 갱신", notes = "카테고리메서드 캐시 갱신", response =Boolean.class)
    @RequestMapping(value = "/cachePut/allCategoryMethods", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = DisplayCategoryRVO[].class)
    })
    public void cachePutAllCategoryMethods() throws RestException {
        displayEMCService.cachePutAllCategoryMethods();
    }

}
