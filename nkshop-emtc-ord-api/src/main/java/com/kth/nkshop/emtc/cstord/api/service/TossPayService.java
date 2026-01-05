package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayPaymentSVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransRVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.TossAccountCheckRVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.TossPayPaymentsRVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossAccountCheckSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayCancelsSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayCreatePaymentSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayPaymentsApprovalSVO;

public interface TossPayService {

    TossPayPaymentsRVO createPayment(TossPayCreatePaymentSVO tossPayCreatePaymentSVO) throws RestException;

    TossPayPaymentsApprovalSVO getMerchanData(TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO) throws RestException;
    AlphaPayPaymentSVO getMerchanData(AlphaPayPaymentSVO alphaPayPaymentSVO) throws RestException;

    TossPayPaymentsRVO tossPayResultTrans(TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO) throws RestException;

    TossAccountCheckRVO tossAccountCheck(TossAccountCheckSVO tossAccountCheckSVO) throws RestException;
    TossPayPaymentsRVO cancelPayment(TossPayCancelsSVO tossPayCancelsSVO) throws  RestException;
    AlphaPayTransRVO getTempOrderId(TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO) throws RestException;
}
