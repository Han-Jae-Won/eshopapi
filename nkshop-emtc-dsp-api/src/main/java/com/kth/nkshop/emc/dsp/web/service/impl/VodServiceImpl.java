package com.kth.nkshop.emc.dsp.web.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.dsp.web.service.VodService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.ProductVodEncodingSVO;

@Service("DspVodServiceImpl")
public class VodServiceImpl implements VodService{

	private static final Logger LOG = LoggerFactory.getLogger(VodServiceImpl.class);
	
	@Value("${api.dsp.url}")
    private String dspApiUrl;
	
	@Autowired
    private RestUtil restUtil;

	@Override
	public RestResponse<?> vodIncodingResult(ProductVodEncodingSVO productVodEncodingSVO) throws RestException {
		
		StringBuilder sb = new StringBuilder();
		sb.append(dspApiUrl).append("/vod/vod-encoding-result");
		RestResponse<?> restResponse = new RestResponse();
		
		try {
			restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(sb.toString(), productVodEncodingSVO, RestResponse.class, restUtil.getHeader()).getBody();
		}catch(Exception e) {
			LOG.error("/vod/vod-encoding-result API 호출중 오류발생.", e);
			throw new RestException("vod-encoding-result API 호출중 오류발생");
		}
		return restResponse;
	}
}
