package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.io.IOException;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OasisAlphaMapper;
import com.kth.nkshop.emtc.cstord.api.service.OasisAlphaService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.OasisAlphaLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.OasisAlphaLinkSVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaSVO;

@Service
public class OasisAlphaServiceImpl implements OasisAlphaService{
	private static final Logger LOG = LoggerFactory.getLogger(OasisAlphaServiceImpl.class);
	
	@Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    @Autowired
	private ObjectMapper objectMapper;
    
    @Autowired
    private OasisAlphaMapper oasisAlphaMapper; 

	/**
     * 오아시스알파 연동 해제
     * @param OasisAlphaLinkSVO
     * @return OasisAlphaLinkRVO
     * @throws RestException
     * */
	@Override
	public OasisAlphaLinkRVO deleteOasisAlphaLink(OasisAlphaLinkSVO oasisAlphaLinkSVO) throws RestException {
		OasisAlphaLinkRVO oasisAlphaLinkRVO = new OasisAlphaLinkRVO();
		oasisAlphaLinkRVO.setCstId(oasisAlphaLinkSVO.getCstId());
		oasisAlphaLinkRVO.setCstLinkKey(oasisAlphaLinkSVO.getCstLinkKey());
		oasisAlphaLinkRVO.setLgnLinkYn("Y");
				
		// GW 오아시스알파 회원 여부 조회 호출
		OasisAlphaSVO checkOasisAlphaJoinYnSVO = new OasisAlphaSVO();
		checkOasisAlphaJoinYnSVO.setUserKey(oasisAlphaLinkSVO.getCstLinkKey());
		OasisAlphaRVO checkOasisAlphaJoinYnRVO = checkOasisAlphaJoinYn(checkOasisAlphaJoinYnSVO);
		
		if(StringUtil.isNotEmpty(checkOasisAlphaJoinYnRVO) && 
				(StringUtil.isNotEmpty(checkOasisAlphaJoinYnRVO.getUserKey()) && checkOasisAlphaJoinYnRVO.getUserKey().equals(checkOasisAlphaJoinYnSVO.getUserKey())) && 
				(StringUtil.isNotEmpty(checkOasisAlphaJoinYnRVO.getUserYn()) && checkOasisAlphaJoinYnRVO.getUserYn().equalsIgnoreCase("Y"))) {
			// GW 오아시스알파 회원 연동 해제 호출 
			OasisAlphaRVO cleanOasisAlphaJoinRVO = clearOasisAlphaJoin(checkOasisAlphaJoinYnSVO);
			
			if(StringUtil.isNotEmpty(cleanOasisAlphaJoinRVO) && 
					(StringUtil.isNotEmpty(cleanOasisAlphaJoinRVO.getUserKey()) && cleanOasisAlphaJoinRVO.getUserKey().equals(checkOasisAlphaJoinYnSVO.getUserKey())) && 
					(StringUtil.isNotEmpty(cleanOasisAlphaJoinRVO.getUserYn()) && cleanOasisAlphaJoinRVO.getUserYn().equalsIgnoreCase("N"))) {
				oasisAlphaLinkRVO.setLgnLinkYn(cleanOasisAlphaJoinRVO.getUserYn());
				oasisAlphaMapper.insertOasisAlphaLink(oasisAlphaLinkSVO);
				oasisAlphaMapper.insertOasisAlphaLinkHistory(oasisAlphaLinkSVO);
			}
		}					
		
		return oasisAlphaLinkRVO;
	}

	/**
	 * GW 오아시스알파 회원 여부 조회 
	 * 
	 * @param OasisAlphaSVO
     * @return OasisAlphaRVO
     * @throws RestException
	 * */
	@SuppressWarnings("unchecked")
	@Override
	public OasisAlphaRVO checkOasisAlphaJoinYn(OasisAlphaSVO oasisAlphaSVO) throws RestException {
		OasisAlphaRVO oasisAlphaRVO = new OasisAlphaRVO();
		
		try {
        	RestResponse<OasisAlphaRVO> response = (RestResponse<OasisAlphaRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/oasisAlpha/checkOasisAlphaJoinYn", oasisAlphaSVO, RestResponse.class, restUtil.getHeader()).getBody();
            
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                oasisAlphaRVO = objectMapper.convertValue(response.getData(), OasisAlphaRVO.class);
            }
        
		} catch (IOException e) {
			LOG.error(">>> 오아시스알파 회원 여부 조회 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오아시스알파 회원 여부 조회 실패 하였습니다.");
		} catch (ResourceAccessException e) {
			LOG.error(">>> 오아시스알파 회원 여부 조회 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오아시스알파 회원 여부 조회 실패 하였습니다.");        
        } catch (Exception e) {
            LOG.error(">>> 오아시스알파 회원 여부 조회 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오아시스알파 회원 여부 조회 실패 하였습니다.");
        }

		return oasisAlphaRVO;
	}

	/**
	 * GW 오아시스알파 회원 연동 해제 
	 * 
	 * @param OasisAlphaSVO
     * @return OasisAlphaRVO
     * @throws RestException
	 * */
	@SuppressWarnings("unchecked")
	@Override
	public OasisAlphaRVO clearOasisAlphaJoin(OasisAlphaSVO oasisAlphaSVO) throws RestException {
		OasisAlphaRVO oasisAlphaRVO = new OasisAlphaRVO();
		
		try {
            
			RestResponse<OasisAlphaRVO> response = (RestResponse<OasisAlphaRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/cust/oasisAlpha/clearOasisAlphaJoin", oasisAlphaSVO, RestResponse.class, restUtil.getHeader()).getBody();
            
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                oasisAlphaRVO = objectMapper.convertValue(response.getData(), OasisAlphaRVO.class);
            }
        
		} catch (IOException e) {
			LOG.error(">>> 오아시스알파 회원 연동 해제 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오아시스알파 회원 연동 해제 실패 하였습니다.");
		} catch (ResourceAccessException e) {
			LOG.error(">>> 오아시스알파 회원 연동 해제 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오아시스알파 회원 연동 해제 실패 하였습니다.");        
        } catch (Exception e) {
            LOG.error(">>> 오아시스알파 회원 연동 해제 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오아시스알파 회원 연동 해제 실패 하였습니다.");
        }

		return oasisAlphaRVO;
	}

	@Override
	public boolean joinOasisAlpha(OasisAlphaLinkSVO oasisAlphaLinkSVO) throws RestException {
		
		if(StringUtils.isEmpty(oasisAlphaLinkSVO.getCstLinkKey()) || StringUtils.isEmpty(oasisAlphaLinkSVO.getCstId()) 
				|| StringUtils.isEmpty(oasisAlphaLinkSVO.getLgnLinkYn()) || StringUtils.isEmpty(oasisAlphaLinkSVO.getLgnLinkTpCd())) {
			return false;
		}
		
		oasisAlphaMapper.insertOasisAlphaLink(oasisAlphaLinkSVO);
		oasisAlphaMapper.insertOasisAlphaLinkHistory(oasisAlphaLinkSVO);
		
		return true;
	}

}
