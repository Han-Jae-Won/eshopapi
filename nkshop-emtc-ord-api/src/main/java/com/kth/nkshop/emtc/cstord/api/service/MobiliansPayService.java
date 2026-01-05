package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.ord.mobiliansPay.MobiliansPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.mobiliansPay.MobiliansPayCancelTransSVO;

public interface MobiliansPayService {
    MobiliansPayCancelTransRVO cancelResultTrans(MobiliansPayCancelTransSVO svo) throws RestException;
}
