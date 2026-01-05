package com.kth.nkshop.emc.dsp.web.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.dsp.web.service.BroadcastKthService;
import com.kth.nkshop.emtc.domain.app.IntroRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.broadcastKth.BroadcastKthRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastKth.BroadcastKthSVO;

@Service("DspBroadcastKthServiceImpl")
public class BroadcastKthServiceImpl implements BroadcastKthService {

	@Autowired
    private RestUtil restUtil;
    
    @Value("${api.dsp.url}")
    private String dspApiUrl;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    private static final Logger LOG = LoggerFactory.getLogger(BroadcastKthServiceImpl.class);
	
    @Override
    @SuppressWarnings("unchecked")
	public BroadcastKthRVO getPrdInfo(String infoDate) {
		
    	RestResponse<BroadcastKthRVO> restResponse = new RestResponse<>();
		BroadcastKthRVO broadcastKthRvo = new BroadcastKthRVO();
		BroadcastKthSVO svo = new BroadcastKthSVO();
		
		if(null != infoDate && !"".equals(infoDate)) {
			svo.setInfoDate(infoDate);
		}
		
		try {
			restResponse = (RestResponse<BroadcastKthRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/broadcastKth/getBroadcastPrdInfo", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch(Exception e) {
			LOG.error("ERROR : " + e.toString());
		}
		
		if(null != restResponse && HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
		    broadcastKthRvo = objectMapper.convertValue(restResponse.getData(), BroadcastKthRVO.class);
		    return broadcastKthRvo;
		}
		
		return null;
	}
}
