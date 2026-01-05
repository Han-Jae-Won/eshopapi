package com.kth.nkshop.emtc.cstord.api.service;

import java.util.List;

import com.kth.nkshop.emtc.domain.dsp.support.PgSettleMonRVO;

public interface SupportService {
    List<PgSettleMonRVO> getPgSettleMonList();
}
