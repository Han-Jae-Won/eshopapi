package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRefundSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderPaySVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.TossAccountCheckRVO;

public interface PgLogService {
    void insertPgLog(OrderPaySVO orderPaySVO, OrderMasterSVO orderMasterSVO);
    void insertPgLog(MypageOrderPayRVO orderPaySVO, OrderPaySVO insertOrderPaySVO, PayCancelTransRVO payCancelTransRVO);
    void insertPgLog(RefundAccountSaveSVO svo, TossAccountCheckRVO tossAccountCheckRVO);

}
