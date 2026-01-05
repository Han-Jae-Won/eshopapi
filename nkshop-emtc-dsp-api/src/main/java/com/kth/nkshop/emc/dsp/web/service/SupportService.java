package com.kth.nkshop.emc.dsp.web.service;

import java.util.List;

import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emtc.domain.dsp.support.PgSettleMonRVO;

public interface SupportService {

	List<PgSettleMonRVO> getPgSettleMonList() throws ViewException;
	
}
