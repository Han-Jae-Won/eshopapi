package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.approve.KiccCommonAprvTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccAcntTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccCardTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccMobTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccSPayTransSVO;

public interface KiccPayVoWrapService {
    // EC
    KiccCardTransSVO objectToCardTransSVO(Object param) throws RestException;
    KiccCardTransSVO objectToSamsungpayTransSVO(Object param) throws RestException;
    KiccSPayTransSVO objectToKakaopayTransSVO(Object param) throws RestException;
    KiccSPayTransSVO objectToPaycoTransSVO(Object param) throws RestException;
    KiccAcntTransSVO objectToAcntTransSVO(Object param) throws RestException;
    KiccCommonAprvTransSVO objectToCommonTransSVO(Object param) throws RestException;
    KiccCommonAprvTransSVO objectToMobTransSVO(Object param) throws RestException;

    // MC
    KiccCardTransSVO objectToSamsungpayMcTransSVO(Object param) throws RestException;
    KiccCardTransSVO objectToCardMcTransSVO(Object param) throws RestException;
    KiccSPayTransSVO objectToKakaopayMcTransSVO(Object param) throws RestException;
    KiccSPayTransSVO objectToPaycoMcTransSVO(Object param) throws RestException;
    KiccAcntTransSVO objectToAcntMcTransSVO(Object param) throws RestException;
    KiccCommonAprvTransSVO objectToCommonMcTransSVO(Object param) throws RestException;
    KiccCommonAprvTransSVO objectToMobMcTransSVO(Object param) throws RestException;
}
