package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoSVO;

import java.io.UnsupportedEncodingException;
import java.security.NoSuchAlgorithmException;

public interface PgMidInfoTossService {
    PgMidInfoRVO getPgMidInfo4Toss(PgMidInfoSVO pgMidInfoSVO, TempOrderSaveSVO tempOrderSaveSVO) throws RestException;
    boolean isTossMnsCtl(String mnsCtlId);
}
