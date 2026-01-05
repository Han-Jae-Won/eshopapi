package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emtc.cstord.api.dao.maindb.PgLogMapper;
import com.kth.nkshop.emtc.cstord.api.service.SupportService;
import com.kth.nkshop.emtc.domain.dsp.support.PgSettleMonRVO;

@Service
public class SupportServiceImpl implements SupportService {

	@Autowired
	PgLogMapper pgLogMapper;
	
	@Override
	public List<PgSettleMonRVO> getPgSettleMonList() {
		List<PgSettleMonRVO> list = pgLogMapper.getPgSettleMonList();
		if(list != null && list.size() > 0) {
			return list;
		}
		return new ArrayList<PgSettleMonRVO>();
	}

}
