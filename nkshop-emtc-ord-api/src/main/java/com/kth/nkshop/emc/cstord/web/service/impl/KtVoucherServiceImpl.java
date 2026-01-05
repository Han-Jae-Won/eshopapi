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
import com.kth.nkshop.emc.cstord.web.service.KtVoucherService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherRVO;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherSVO;


@Service("OrdKtVoucherServiceImpl")
public class KtVoucherServiceImpl implements KtVoucherService {
	private static final Logger LOG = LoggerFactory.getLogger(KtVoucherServiceImpl.class);

    
    @Autowired
    private RestUtil restUtil;

    @Autowired
    private ObjectMapper objectMapper;
    
    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;
    
    @Override
    public KtVoucherRVO voucherAuth(KtVoucherSVO svo) throws RestException {
    	KtVoucherRVO rvo = null;
    	
    	try {
            RestResponse<KtVoucherRVO> restResponse = ((ResponseEntity<RestResponse<KtVoucherRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/ktvoucher/voucherAuth", svo, RestResponse.class, restUtil.getHeader())).getBody();
             
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	rvo = objectMapper.convertValue(restResponse.getData(), KtVoucherRVO.class);
            } else {
            	throw new RestException(restResponse.getResultCode(), restResponse.getResultMessage());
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
    	
    	return rvo;
    	
    }
    
    @Override
    public RestResponse<?> payRequest(KtVoucherSVO svo) throws RestException {
    	RestResponse<?> restResponse = new RestResponse<>();
    	
    	try {
    		restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/ktvoucher/payRequest", svo, RestResponse.class, restUtil.getHeader())).getBody();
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
    
    @Override
    public RestResponse<?> payCancel(KtVoucherSVO svo) throws RestException {
    	RestResponse<?> restResponse = new RestResponse<>();
    	
    	try {
    		restResponse = ((ResponseEntity<RestResponse<KtVoucherRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/ktvoucher/payCancel", svo, RestResponse.class, restUtil.getHeader())).getBody();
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

	@Override
	public RestResponse<?> getRfnPssAlphaPoint(KtVoucherSVO svo) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();
    	
    	try {
    		restResponse = ((ResponseEntity<RestResponse<KtVoucherRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/alpha/getRfnPssAlphaPoint", svo, RestResponse.class, restUtil.getHeader())).getBody();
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

	@Override
	public RestResponse<?> payRfn(KtVoucherSVO svo) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();
    	
    	try {
    		restResponse = ((ResponseEntity<RestResponse<KtVoucherRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/ktvoucher/payRfn", svo, RestResponse.class, restUtil.getHeader())).getBody();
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
