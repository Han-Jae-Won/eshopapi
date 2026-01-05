package com.kth.nkshop.emtc.dsp.api.dao.maindb;

import java.util.Map;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.dsp.broadcastKth.BroadcastKthRVO;

@Mapper
@Repository
public interface BroadcastKthMainDbMapper {

	List<BroadcastKthRVO> getBroadcastPrdInfo(Map<String, Object> dateMap);
}
