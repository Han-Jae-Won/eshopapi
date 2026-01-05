package com.kth.nkshop.emtc.dsp.api.dao.maindb;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.batch.JobVO;

@Mapper
@Repository
public interface EMCBatchMainDbMapper {
	int deleteReservationBatchJob(String batchId);
	int insertJobSchedule(JobVO jobVO);
}
