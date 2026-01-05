package com.kth.nkshop.emtc.dsp.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.search.SchQckSrchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchQckSrchSVO;

public interface SchQckSrchService {
    SchQckSrchRVO getSchQckSrchInfo(SchQckSrchSVO schQckSrchSVO) throws RestException;
}
