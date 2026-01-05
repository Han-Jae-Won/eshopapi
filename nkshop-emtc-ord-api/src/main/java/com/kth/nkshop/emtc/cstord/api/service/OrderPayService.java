package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransRVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;

import java.math.BigDecimal;

public interface OrderPayService {
    /**
     * 임시 테이블 저장및 PG사 조회
     *
     * @param tempOrderSaveSVO
     * @return
     * @throws RestException
     */
    PgMidInfoRVO createTempOrderAndSearchPg(TempOrderSaveSVO tempOrderSaveSVO) throws RestException;

    /**
     * 결제 완료 처리
     *
     * @param payTransVO
     * @return
     * @throws RestException
     */
    OrderMasterSVO createOrder(PayTransVO payTransVO) throws RestException;

    BigDecimal getOrderCheckAmt(PayTransVO payTransVO) throws RestException;

    /**
     * 알파페이 인증 완료후 필요한 정보 조회
     * 
     * @param 
     * @return 
     * @exception
     */
    AlphaPayTransRVO getAlphaPayReqAuthInfo(AlphaPayTransSVO svo) throws RestException;
}
