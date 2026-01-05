package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.ord.ecoupon.TestSendEcouponSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;

import java.util.Map;

public interface OrderPayService {

    /**
     * 배송비 조회
     *
     * @param deliveryFeeSVO
     * @return
     * @throws RestException
     */
    PgMidInfoRVO createTempOrderAndSearchPg(TempOrderSaveSVO tempOrderSaveSVO) throws RestException;

    Map<String, Object> ecpnTestMmsSend(TestSendEcouponSVO svo) throws RestException;
}
