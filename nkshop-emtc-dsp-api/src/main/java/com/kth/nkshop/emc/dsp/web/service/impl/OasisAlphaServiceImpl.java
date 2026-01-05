package com.kth.nkshop.emc.dsp.web.service.impl;

import static com.kth.nkshop.emc.dsp.web.config.XRedisConfig.XREDIS_CACHE_MANAGER_TTL_5M;

import java.io.IOException;

import static com.kth.nkshop.emc.dsp.web.config.XRedisConfig.CACHE_ON_CONDITION;
import static com.kth.nkshop.emc.dsp.web.config.XRedisConfig.KEY_OALPHA_BROADCAST_LIST;
import static com.kth.nkshop.emc.dsp.web.config.XRedisConfig.KEY_OALPHA_PRODUCT_LIST;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.dsp.web.service.OasisAlphaService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaBroadcastInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaProductInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaSVO;

import lombok.extern.slf4j.Slf4j;

@Service("DspOasisAlphaServiceImpl")
@Slf4j
public class OasisAlphaServiceImpl implements OasisAlphaService {
	private static final Logger LOG = LoggerFactory.getLogger(OasisAlphaServiceImpl.class);
	
	@Autowired
	private RestUtil restUtil;
	
	@Value("${api.dsp.url}")
	private String dspApiUrl;
	
	@Value("${api.custord.url}")
	private String custordApiUrl;
	
	private final ObjectMapper objectMapper = new ObjectMapper();
	
	@Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_5M
			, condition     = CACHE_ON_CONDITION
			, cacheNames    = KEY_OALPHA_BROADCAST_LIST
			, key           = "'getOasisAlphaBroadcastInfo'")
	@Override
	@SuppressWarnings("unchecked")
	public RestResponse<OasisAlphaBroadcastInfoRVO> getOasisAlphaBroadcastInfo() {
		RestResponse<OasisAlphaBroadcastInfoRVO> response = null;
		try {
			response = (RestResponse<OasisAlphaBroadcastInfoRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/oasisAlpha/getOasisAlphaBroadcastInfo", null, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (IOException | ResourceAccessException e) {
			log.error("오아시스알파 방송정보 조회 오류", e);
		} catch (Exception e) {
			log.error("오아시스알파 방송정보 조회 오류", e);
		}
		
		return response;
	}
	
	@Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_5M
			, condition     = CACHE_ON_CONDITION
			, cacheNames    = KEY_OALPHA_PRODUCT_LIST
			, key           = "'getOasisAlphaProductInfo'")
	@Override
	@SuppressWarnings("unchecked")
	public RestResponse<OasisAlphaProductInfoRVO> getOasisAlphaProductInfo(OasisAlphaSVO oasisAlphaSVO) {
		RestResponse<OasisAlphaProductInfoRVO> response = null;
		
		try {
			response = (RestResponse<OasisAlphaProductInfoRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/oasisAlpha/getOasisAlphaProductInfo", oasisAlphaSVO, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (IOException | ResourceAccessException e) {
			log.error("오아시스알파 상품정보 조회 오류", e);
		} catch (Exception e) {
			log.error("오아시스알파 상품정보 조회 오류", e);
		}
		
		return response;
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<OasisAlphaRVO> checkOasisAlphaJoinYn(OasisAlphaSVO oasisAlphaSVO) throws RestException {
		RestResponse<OasisAlphaRVO> response = null;
		
		try {
			response = (RestResponse<OasisAlphaRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/oasisAlpha/checkOasisAlphaJoinYn", oasisAlphaSVO, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (ResourceAccessException e) {
			if (e.getCause() instanceof RestException) {
				throw (RestException) e.getCause();
			} else {
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}
		return response;
	}
}
