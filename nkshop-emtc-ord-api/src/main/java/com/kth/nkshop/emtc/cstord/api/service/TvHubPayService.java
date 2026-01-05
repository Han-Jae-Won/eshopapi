package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.ord.tvHubPay.TvHubPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.tvHubPay.TvHubPayCancelTransSVO;

public interface TvHubPayService {
    TvHubPayCancelTransRVO cancelResultTrans(TvHubPayCancelTransSVO tvHubPayCancelTransSVO) throws RestException;
    TvHubPayCancelTransRVO returnResultTrans(TvHubPayCancelTransSVO tvHubPayCancelTransSVO) throws RestException;
}
