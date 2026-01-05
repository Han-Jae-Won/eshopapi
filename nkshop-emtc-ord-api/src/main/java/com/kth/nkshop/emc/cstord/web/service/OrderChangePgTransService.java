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
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.approve.KiccCommonAprvTransSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayVbankTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayVbankTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayPaymentsApprovalSVO;

import java.util.Map;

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
public interface OrderChangePgTransService {
	
	/**
	 * 토스 인증완료 및 결제승인
	 * @param tossPayPaymentsApprovalSVO
	 * @return
	 * @throws RestException
	 */
	OrderMasterSVO tossPayResultTrans(TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO) throws RestException;
	
	/**
	 * EC - 스마트로 인증완료 및 결제 승인
	 * @param smilePayVbankTransECSVO
	 * @param isLogin
	 * @return
	 * @throws RestException
	 */
    OrderMasterSVO smilePayVbankResultTrans(SmilePayVbankTransECSVO smilePayVbankTransECSVO, Boolean isLogin) throws RestException;

    /**
     * MC - 스마트로 인증완료 및 결제 승인
     * @param smilePayVbankTransMCSVO
     * @param isLogin
     * @return
     * @throws RestException
     */
    OrderMasterSVO smilePayVbankMcResultTrans(SmilePayVbankTransMCSVO smilePayVbankTransMCSVO, Boolean isLogin) throws RestException;
    
    /**
     * EC KICC 인증완료 및 결제승인
     * @param object
     * @param isLogin
     * @param pathVariable
     * @return
     * @throws RestException
     */
    OrderMasterSVO kiccPayECResultTrans(Object object, Boolean isLogin,String pathVariable) throws RestException;

    /**
     * MC KICC 인증완료 및 결제승인
     * @param object
     * @param isLogin
     * @param pathVariable
     * @return
     * @throws RestException
     */
    OrderMasterSVO kiccPayMCResultTrans(KiccCommonAprvTransSVO kiccCommonAprvTransSVO, Boolean isLogin, String pathVariable) throws RestException;

	/**
	 * merchantData 사용을 위한 tempOrdSeq조회
	 * @param ordId
	 * @return
	 * @throws RestException
	 */
	MypageOrderRVO selectTmpOrdSeq(String ordId) throws RestException;

	/**
	 * merchantData 조회
	 * @param tmpOrdId
	 * @return
	 * @throws RestException
	 */
	MypageOrderRVO selectWpayLinkCnn(String tmpOrdId) throws RestException;

}
