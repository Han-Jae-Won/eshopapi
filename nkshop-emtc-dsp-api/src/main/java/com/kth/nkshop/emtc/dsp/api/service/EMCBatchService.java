package com.kth.nkshop.emtc.dsp.api.service;

import com.kth.nkshop.emtc.domain.batch.JobVO;

public interface EMCBatchService {

	int deleteBatchData(String batchId);
	int insertBatchData(JobVO jobVO);
}
