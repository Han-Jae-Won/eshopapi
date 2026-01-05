package com.kth.nkshop.emc.dsp.web.service.impl;

import static java.util.stream.Collectors.toMap;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import javax.annotation.PostConstruct;

import org.apache.commons.collections.MapUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;

import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class DspApiPx {
	
    @Value("${dsp-api-px.location:classpath:dsp-api-px.json}")
    private Resource resourceFile;
    
    @Value("${dsp-api-px.allowed:false}")
    private boolean apiPxAllowed;
	
	@Autowired
	private DspApi dspApi;
	
    private Map<String, ApiDef> apiMap;
    
    private ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    
    @Data(staticConstructor="of")
    @JsonAutoDetect(fieldVisibility = Visibility.ANY)
    @Accessors(chain=true, fluent=true)
    public static class ApiDef {
    	private String backend;
    	private String uri;
    	private List<String> fields;
    	private boolean allowed;
    	private String key() {
    		return key(backend, uri);
    	}
    	private static String key(String backend, String uri) {
    		return backend + "#" + uri;
    	}
    }     

    @PostConstruct
    public Map<String, ApiDef> loadApiMap() {
    	try {
    		String resourceJson = IOUtils.toString(resourceFile.getInputStream(), StandardCharsets.UTF_8);
    		Map<String, List<ApiDef>> resourceMap = objectMapper.readValue(resourceJson, new TypeReference<Map<String, List<ApiDef>>>() {});
    		this.apiMap = resourceMap.entrySet().stream()
    				.flatMap(entry -> entry.getValue().stream().map(api -> api.backend(entry.getKey())))
    				.collect(toMap(api -> api.key(), Function.identity(), (a, b) -> b, LinkedHashMap::new));
    	} catch (Exception e) {
    		log.warn(e.getMessage(), e);
    	}
    	return this.apiMap;
    }
    
    private boolean allowed(String backend, String uri) {
    	if (MapUtils.isEmpty(apiMap)) {
    		return false;
    	}
    	ApiDef apiDef = apiMap.get(ApiDef.key(backend, uri));
    	return apiDef != null && apiDef.allowed;
    }
	
    @SuppressWarnings("unchecked")
    public Object execApi(String backend, String uri, Object body) throws Throwable {
        if (!apiPxAllowed) {
            throw new RestException(HttpStatus.FORBIDDEN, "ApiPx Not Allowed");
        }
    	if (!allowed(backend, uri)) {
    		throw new RestException(HttpStatus.FORBIDDEN, String.format("Not Allowed API : %s, %s", backend, uri));
    	}
    	Object ret = null;
    	try {
    	    ret = StringUtils.equals(backend, "daisy")
    	            ? dspApi.daisyApi(uri, (Map<String, Object>)body, Object.class)
    	            : StringUtils.equals(backend, "ml")
    	                ? dspApi.mlApi(uri, body, Object.class)
    	                : dspApi.dspApi(uri, body, Object.class);
    	} catch (RestException e) {
    		log.warn(e.getMessage(), e);
    		throw e;
    	} catch (Exception e) {
    		log.warn(e.getMessage(), e);
    		throw e.getCause() instanceof RestException ? e.getCause() : e;
    	}
    	return ret;
    }
}
