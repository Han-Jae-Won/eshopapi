package com.kth.nkshop.emtc.cstord.api.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.service.ShortUrlService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.SearchAddrRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlSVO;

/**
 * 단축 URL 
* 
*
* @author mih
* @since 2021. 1. 18.
* @version 1.0.0
* @see
*
* <pre>
* << 개정이력(Modification information) >>
*
* 수정일                          수정자               수정내용
* ------------- --------- ------------
* 2021. 1. 18.      mih    최초작성
* </pre>
 */

@Service
public class ShortUrlServiceImpl implements ShortUrlService {
	
	@Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
	@Override
	public ShortUrlRVO getShortUrl(ShortUrlSVO shortUrlSVO) throws RestException {
		
		ShortUrlRVO shortUrlRVO = new ShortUrlRVO();
		
        RestResponse<SearchAddrRVO> restResponse =  (RestResponse<SearchAddrRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/display/getShortUrl", shortUrlSVO, RestResponse.class,restUtil.getHeader()).getBody();
        
        if(restResponse.getResultCode().equals(HttpStatus.OK.toString())) {
            shortUrlRVO = objectMapper.convertValue(restResponse.getData(), ShortUrlRVO.class);
        }else {
            throw new RestException(restResponse.getResultCode(), restResponse.getResultMessage());
        }
        
        return shortUrlRVO;
	}
}
