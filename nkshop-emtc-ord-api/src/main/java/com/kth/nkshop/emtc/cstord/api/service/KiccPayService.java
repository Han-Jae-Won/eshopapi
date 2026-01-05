package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.ord.kiccpay.*;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.approve.KiccCommonAprvTransRVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.approve.KiccCommonAprvTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.cert.KiccCommonRegTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.cert.KiccCommonCertEcRVO;

public interface KiccPayService {

    KiccAprvTransRVO cardResultTrans(KiccCardTransSVO kiccCardTransSVO)throws RestException;
    KiccCommonCertEcRVO commonRegResultTrans(KiccCommonRegTransSVO kiccCommonRegTransSVO)throws RestException;
    KiccAprvTransRVO sPayResultTrans(KiccSPayTransSVO kiccSPayTransSVO)throws RestException;
    KiccCommonAprvTransRVO mobResultTrans(KiccCommonAprvTransSVO kiccCommonAprvTransSVO)throws RestException;
    KiccAprvTransRVO acntResultTrans(KiccAcntTransSVO kiccAcntTransSVO)throws RestException;
    KiccCommonAprvTransRVO vAcctResultTrans(KiccCommonAprvTransSVO kiccCommonAprvTransSVO)throws RestException;
    /**
     * Kicc 변경/취소 (환불 포함)
     */
    KiccChangeTransRVO changeResultTrans(KiccChangeTransSVO kiccChangeTransSVO)throws RestException;
}
