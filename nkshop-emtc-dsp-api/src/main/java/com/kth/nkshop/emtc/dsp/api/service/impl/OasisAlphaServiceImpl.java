package com.kth.nkshop.emtc.dsp.api.service.impl;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaBroadcastInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaProductInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaSVO;
import com.kth.nkshop.emtc.dsp.api.service.OasisAlphaService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class OasisAlphaServiceImpl implements OasisAlphaService {
	private static final Logger LOG = LoggerFactory.getLogger(OasisAlphaServiceImpl.class);
	
	@Autowired
	private RestUtil restUtil;
	
	@Value("${emtc.gateway.url}")
	private String emtcGWUrl;
	
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<OasisAlphaBroadcastInfoRVO> getOasisAlphaBroadcastInfo() throws RestException {
		RestResponse<OasisAlphaBroadcastInfoRVO> restResponse = null;
		
		try {
			LOG.info("oasisAlpha emtcGWUrl : " + emtcGWUrl);
			restResponse = (RestResponse<OasisAlphaBroadcastInfoRVO>) restUtil.sendPOSTRestFul(emtcGWUrl + "/oasisAlpha/getOasisAlphaBroadcastInfo", null, RestResponse.class, restUtil.getHeader()).getBody();
			LOG.info("oasisAlpha api getOasisAlphaBroadcastInfo : {}", restResponse.getData());
		} catch (IOException | ResourceAccessException e) {
			log.error("오아시스알파 방송정보 조회 API 오류", e);
		} catch (Exception e) {
			log.error("오아시스알파 방송정보 조회 API 오류", e);
		}
		
		return restResponse;
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<OasisAlphaProductInfoRVO> getOasisAlphaProductInfo(OasisAlphaSVO oasisAlphaSVO) throws RestException {
		RestResponse<OasisAlphaProductInfoRVO> restResponse = null;
		
		try {
			restResponse = (RestResponse<OasisAlphaProductInfoRVO>) restUtil.sendPOSTRestFul(emtcGWUrl + "/oasisAlpha/getOasisAlphaProductInfo", oasisAlphaSVO, RestResponse.class, restUtil.getHeader()).getBody();
			LOG.info("oasisAlpha api getOasisAlphaProductInfo : {}", restResponse.getData());
		} catch (IOException | ResourceAccessException e) {
			log.error("오아시스알파 상품정보 조회 API 오류", e);
		} catch (Exception e) {
			log.error("오아시스알파 상품정보 조회 API 오류", e);
		}
		
		return restResponse;
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<OasisAlphaRVO> checkOasisAlphaJoinYn(OasisAlphaSVO oasisAlphaSVO) throws RestException {
		RestResponse<OasisAlphaRVO> restResponse = null;
		
		try {
			restResponse = (RestResponse<OasisAlphaRVO>) restUtil.sendPOSTRestFul(emtcGWUrl + "/oasisAlpha/checkOasisAlphaJoinYn", oasisAlphaSVO, RestResponse.class, restUtil.getHeader()).getBody();
			LOG.info("oasisAlpha api checkOasisAlphaJoinYn : {}", restResponse.getData());
		} catch (IOException | ResourceAccessException e) {
			log.error("오아시스알파 회원여부 조회 API 오류", e);
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "오아시스알파 회원여부 조회 실패");
		} catch (Exception e) {
			log.error("오아시스알파 회원여부 조회 API 오류", e);
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "오아시스알파 회원여부 조회 실패");
		}
		
		return restResponse;
	}
}
