package com.kth.nkshop.emtc.dsp.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.display.DspCrnMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspCrnSVO;
import com.kth.nkshop.emtc.dsp.api.model.DspCrnEnum;

import java.util.Map;

public interface CrnProcService {
    DspCrnEnum getSupportedCrnType();
    void processData(String dpPageCrnId, DspCrnSVO dspCrnSVO, DspCrnMasterRVO responseModel) throws RestException;
}