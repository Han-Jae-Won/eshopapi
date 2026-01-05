package com.kth.nkshop.emtc.dsp.api.service.impl;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emtc.domain.dsp.broadcastKth.BroadcastKthRVO;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.BroadcastKthMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.BroadcastKthService;

@Service
public class BroadcastKthServiceImpl implements BroadcastKthService {

	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(BroadcastKthServiceImpl.class);
	
	@Autowired
	private BroadcastKthMainDbMapper broadcastKthMainDbMapper;
	
	@Override
	public BroadcastKthRVO getBroadcastPrdInfo(String infoDate) {
		
		List<BroadcastKthRVO> resultList = new ArrayList<BroadcastKthRVO>();
		BroadcastKthRVO result = new BroadcastKthRVO();
		
		Map<String, Object> dateMap = new HashMap<String, Object>();
		
		dateMap.put("infoDate", infoDate);
		
		try {
			resultList = broadcastKthMainDbMapper.getBroadcastPrdInfo(dateMap);
			
			if(null != resultList && 0 < resultList.size()) {
				result = resultList.get(0);
			}
		} catch(Exception e) {
			LOG.error("ERROR : " + e.toString());
		}
		
		return result;
	}
}
