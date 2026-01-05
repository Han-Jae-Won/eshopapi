package com.kth.nkshop.emtc.dsp.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.search.SchDspPageRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchInfoSVO;

import java.util.List;

public interface SchDspPageService {
    List<SchDspPageRVO> getSchDspPageList(SchInfoSVO schInfoSVOO) throws RestException;
}
