package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoSVO;

import java.io.UnsupportedEncodingException;
import java.security.NoSuchAlgorithmException;

public interface PgMidInfoKiccService {
    PgMidInfoRVO getPgMidInfo4Kicc(PgMidInfoSVO pgMidInfoSVO, TempOrderSaveSVO tempOrderSaveSVO) throws UnsupportedEncodingException, NoSuchAlgorithmException, RestException;
    PgMidInfoRVO getPgMidInfo4KiccComPay(PgMidInfoSVO pgMidInfoSVO,PgMidInfoRVO pgMidInfoRVO,TempOrderSaveSVO  tempOrderSaveSVO) throws RestException, UnsupportedEncodingException;
    PgMidInfoRVO getPgMidInfo4KiccCardPay(PgMidInfoSVO pgMidInfoSVO,PgMidInfoRVO pgMidInfoRVO,TempOrderSaveSVO  tempOrderSaveSVO) throws  UnsupportedEncodingException;
    boolean isKiccCardMnsCtl(String mnsCtlId);
    boolean isKiccComMnsCtl(String mnsCtlId);
    boolean isKiccNormalMnsCtl(String mnsCtlId);
}
