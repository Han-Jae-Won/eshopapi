package com.kth.nkshop.emtc.dsp.api.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emtc.domain.batch.JobVO;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.EMCBatchMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.EMCBatchService;

@Service
public class EMCBatchServiceImpl implements EMCBatchService{

	@Autowired
    EMCBatchMainDbMapper eMCBatchMainDbMapper;
	
	@Override
	public int deleteBatchData(String batchId) {
		return eMCBatchMainDbMapper.deleteReservationBatchJob(batchId);
	}

	@Override
	public int insertBatchData(JobVO jobVO) {
		return eMCBatchMainDbMapper.insertJobSchedule(jobVO);
	}

}
