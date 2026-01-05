package com.kth.nkshop.emc.cstord.web.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.OasisAlphaService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.OasisAlphaLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.OasisAlphaLinkSVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaSVO;

@Service("OrdOasisAlphaServiceImpl")
public class OasisAlphaServiceImpl implements OasisAlphaService {
	
	private static final Logger LOG = LoggerFactory.getLogger(OasisAlphaServiceImpl.class);

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

	@SuppressWarnings("unchecked")
	@Override
	public OasisAlphaRVO checkOasisAlphaJoinYn(OasisAlphaSVO oasisAlphaSVO) throws RestException {
		  OasisAlphaRVO oasisAlphaRVO = null;

	       try {
	            RestResponse<OasisAlphaRVO> restResponse = ((ResponseEntity<RestResponse<OasisAlphaRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/oasisAlpha/checkOasisAlphaJoinYn", oasisAlphaSVO, RestResponse.class, restUtil.getHeader())).getBody();
	            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
	                oasisAlphaRVO = objectMapper.convertValue(restResponse.getData(), OasisAlphaRVO.class);
	            }
	        } catch (ResourceAccessException e) {
	            if (e.getCause() instanceof RestException) {
	                throw (RestException) e.getCause();
	            } else {
	                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	            }
	        } catch (Exception e) {
	            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	        }
	        return oasisAlphaRVO;
	}

	@SuppressWarnings("unchecked")
	@Override
	public OasisAlphaLinkRVO deleteOasisAlphaLink(OasisAlphaLinkSVO oasisAlphaLinkSVO) throws RestException {
		OasisAlphaLinkRVO oasisAlphaLinkRVO = null;

	       try {
	            RestResponse<OasisAlphaLinkRVO> restResponse = ((ResponseEntity<RestResponse<OasisAlphaLinkRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/oasisAlpha/deleteOasisAlphaLink", oasisAlphaLinkSVO, RestResponse.class, restUtil.getHeader())).getBody();
	            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
	                oasisAlphaLinkRVO = objectMapper.convertValue(restResponse.getData(), OasisAlphaLinkRVO.class);
	            }
	        } catch (ResourceAccessException e) {
	            if (e.getCause() instanceof RestException) {
	                throw (RestException) e.getCause();
	            } else {
	                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	            }
	        } catch (Exception e) {
	            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	        }
	        return oasisAlphaLinkRVO;
	}

	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<OasisAlphaLinkRVO> joinOasisAlpha(OasisAlphaLinkSVO oasisAlphaLinkSVO) throws RestException {
		RestResponse<OasisAlphaLinkRVO> restResponse = null;
		
		oasisAlphaLinkSVO.setMdfprId("OALPHA");
		oasisAlphaLinkSVO.setInstprId("OALPHA");
		
		try {
			restResponse = ((ResponseEntity<RestResponse<OasisAlphaLinkRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/oasisAlpha/joinOasisAlpha", oasisAlphaLinkSVO, RestResponse.class, restUtil.getHeader())).getBody();
		} catch (ResourceAccessException e) {
			if (e.getCause() instanceof RestException) {
				throw (RestException) e.getCause();
			} else {
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}
		return restResponse;
	}
}
