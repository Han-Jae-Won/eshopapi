package com.kth.nkshop.emc.dsp.web.controller.api;

import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MMR_CLSF_CD_001;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MMR_CLSF_CD_003;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.MapUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.dsp.web.service.impl.DspApiPx;
import com.kth.nkshop.emc.dsp.web.service.impl.DspData;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController("DspDspApiController")
@RequestMapping(value = "/web/api/dsp")
public class DspApiController {
	
	@Autowired
	private DspApiPx dspApiPx;
    
    @Autowired
    private DspData dspData;
    
    @Autowired
    private ResourceLoader resourceLoader;
    
    private Map<String, Map<String, Object>> sampleDataMap = new LinkedHashMap<>();
    
    @PostConstruct
    private void loadSampleData() {
        ObjectMapper objectMapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        String[] keys = {"D_PICKS_PERSONAL", "D_PICKS_GOODS", "D_PICKS_PROFILE", "D_PICKS_GOODS_SRCH", "D_PICKS_PROFILE_CTGR"};
        Stream.of(keys).forEach(key -> {
            Resource resource = resourceLoader.getResource("classpath:sample/" + key + ".json");
            try {
                String value = IOUtils.toString(resource.getInputStream(), StandardCharsets.UTF_8);
                if (StringUtils.isNotBlank(value)) {
                    sampleDataMap.put(key, objectMapper.readValue(value, new TypeReference<Map<String, Object>>() {}));
                }
            } catch (Exception e) {
                log.warn(e.getMessage(), e);
            }
        });
    }
    
    private String expoMmrClsfCd() {
        String cstClsfCd    = SessionUtil.getCstClsfCd();
        boolean isEm        = StringUtils.equals(SessionUtil.getEmYn(), YN_Y);
        return StringUtils.isEmpty(cstClsfCd)
                ? EXPO_MMR_CLSF_CD_001
                : StringUtils.equals(cstClsfCd, EXPO_MMR_CLSF_CD_003) && isEm ? "099" : cstClsfCd;
    }
    
    @GetMapping("/tmpl/product")
    public Object moreProduct(
            @RequestParam(name="ctgrCdId"       , required=false)   String ctgrCdId         ,
            @RequestParam(name="tmplNo"         , required=false)   String tmplNo           ,
            @RequestParam(name="dpCrnNo"        , required=false)   String dpCrnNo          ,
            @RequestParam(name="dpCrnItmNo"     , required=false)   String dpCrnItmNo       ,
            @RequestParam(name="prdExpoInfoVal" , required=false)   String prdExpoInfoVal   ,
            @RequestParam(name="ctgrId"         , required=false)   String ctgrId           ,
            @RequestParam(name="offset"         , required=false)   Long offset             ,
            @RequestParam(name="limit"          , required=false)   Long limit              ) throws Exception {
        return dspData.getTmplProduct(ctgrCdId, tmplNo, dpCrnNo, dpCrnItmNo, prdExpoInfoVal, ctgrId, offset, limit);
    }
    
    @GetMapping("/broadcast/product")
    public Object getBroadcastScheduleProductList(
            @RequestParam(name="type"       , required=false)   String type       ,
            @RequestParam(name="brdSchdId"  , required=false)   String brdSchdId  ,
            @RequestParam(name="date"       , required=false)   String date       ,
            @RequestParam(name="offset"     , required=false)   Long offset       ,
            @RequestParam(name="limit"      , required=false)   Long limit        ) throws Exception {
        return dspData.getBroadcastScheduleProductList(type, date, brdSchdId, expoMmrClsfCd(), offset, limit);
    }
    
    @GetMapping("/ml/broadcast/status")
    public Object getMLBroadcastStatus(@RequestParam(name="brdSchdId"  , required=false)   String brdSchdId    ) throws Exception {
        Map<String, Object> result = dspData.getMLBroadcastStatus(brdSchdId, new Date().getSeconds());
        log.debug("ML방송상태 :: BRD_SCHD_ID = " + brdSchdId + " ==> " + result);
        return result;
    }

    @PostMapping("/px/{backend}/**")
    public Object forwardApi(HttpServletRequest request, @PathVariable String backend, @RequestBody Object body) throws Throwable {
        String uri = "/" + request.getRequestURL().toString().split("/px/" + backend + "/")[1];
        return dspApiPx.execApi(backend, uri, body);
    }
    
    @GetMapping("/daisy/dummy/**")
    public Object daisyDummy(@RequestParam(name="command", required=false) String command) {
        return MapUtils.getObject(sampleDataMap, command, new Object());
    }
}
