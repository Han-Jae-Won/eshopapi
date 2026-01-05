/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.ord.inipay.ec.IniPayTransECSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.mc.IniPayTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayBankTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayCardTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayCellphoneTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayVbankTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayBankTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayCardTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayCellphoneTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayVbankTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayPaymentsApprovalSVO;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.01.08    yhmoon76        최초작성
 *      </pre>
 * @since 2019.01.08
 */
public interface OrderExchangePgTransService {

    /**
     * 교환 무료배송 처리
     *
     * @param payTransVO
     * @return
     * @throws RestException
     */
	OrderMasterSVO setOrderExchange(PayTransVO payTransVO) throws RestException;

    /**
     * EC 이니시스 결제 승인 호출
     *
     * @param iniPayTransECSVO
     * @return
     * @throws RestException
     */
    OrderMasterSVO iniPayECResultTrans(IniPayTransECSVO iniPayTransECSVO, Boolean isLogin) throws RestException;

    /**
     * MC 이니시스 결제 승인 호출
     *
     * @param iniPayTransMCSVO
     * @return
     * @throws RestException
     */
    OrderMasterSVO iniPayMCResultTrans(IniPayTransMCSVO iniPayTransMCSVO, Boolean isLogin) throws RestException;

    /**
     * KCP 결제 승인 호출
     *
     * @param kcpPayTransSVO
     * @return
     * @throws RestException
     */
    OrderMasterSVO kcpPayResultTrans(KcpPayTransSVO kcpPayTransSVO, Boolean isLogin) throws RestException;


    OrderMasterSVO smilePayCardResultTrans(SmilePayCardTransECSVO smilePayCardTransECSVO, Boolean isLogin) throws RestException;

    OrderMasterSVO smilePayCardMcResultTrans(SmilePayCardTransMCSVO smilePayCardTransMCSVO, Boolean isLogin) throws RestException;

    OrderMasterSVO smilePayBankResultTrans(SmilePayBankTransECSVO smilePayBankTransECSVO, Boolean isLogin) throws RestException;

    OrderMasterSVO smilePayBankMcResultTrans(SmilePayBankTransMCSVO smilePayBankTransMCSVO, Boolean isLogin) throws RestException;

    OrderMasterSVO smilePayVbankResultTrans(SmilePayVbankTransECSVO smilePayVbankTransECSVO, Boolean isLogin) throws RestException;

    OrderMasterSVO smilePayVbankMcResultTrans(SmilePayVbankTransMCSVO smilePayVbankTransMCSVO, Boolean isLogin) throws RestException;

    OrderMasterSVO smilePayCellphoneResultTrans(SmilePayCellphoneTransECSVO smilePayCellphoneTransECSVO, Boolean isLogin) throws RestException;

    OrderMasterSVO smilePayCellphoneMcResultTrans(SmilePayCellphoneTransMCSVO smilePayCellphoneTransMCSVO, Boolean isLogin) throws RestException;

    OrderMasterSVO kiccPayECResultTrans(Object object, Boolean isLogin, String pathVariable) throws RestException;

    OrderMasterSVO kiccPayMCResultTrans(Object object, Boolean isLogin, String pathVariable) throws RestException;

    OrderMasterSVO tossPayResultTrans(TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO) throws RestException;
}
