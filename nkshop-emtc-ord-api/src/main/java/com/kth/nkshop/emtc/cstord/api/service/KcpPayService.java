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
package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.ord.kcppay.*;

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
 * 2019.01.31    yhmoon76        최초작성
 *      </pre>
 * @since 2019.01.31
 */
public interface KcpPayService {
	
	/**
     * KCP 거래등록
     *
     * @param kcpPayPreTransRegSVO
     * @return
     * @throws RestException
     */
	KcpPayPreTransRegRVO preTransReg(KcpPayPreTransRegSVO kcpPayPreTransRegSVO) throws RestException;

    /**
     * KCP 카드 결제 승인
     *
     * @param kcpPayTransSVO
     * @return
     * @throws RestException
     */
    KcpPayCardTransRVO cardResultTrans(KcpPayTransSVO kcpPayTransSVO) throws RestException;

    /**
     * KCP 계좌이체 결제 승인
     *
     * @param kcpPayTransSVO
     * @return
     * @throws RestException
     */
    KcpPayBankTransRVO bankResultTrans(KcpPayTransSVO kcpPayTransSVO) throws RestException;

    /**
     * KCP 가상계좌 결제 승인
     *
     * @param kcpPayTransSVO
     * @return
     * @throws RestException
     */
    KcpPayVbankTransRVO vbankResultTrans(KcpPayTransSVO kcpPayTransSVO) throws RestException;

    /**
     * KCP 핸드폰 결제 승인
     *
     * @param kcpPayTransSVO
     * @return
     * @throws RestException
     */
    KcpPayCellphoneTransRVO cellphoneResultTrans(KcpPayTransSVO kcpPayTransSVO) throws RestException;

    /**
     * KCP 결제 취소
     *
     * @param kcpPayCancelTransSVO
     * @return
     * @throws RestException
     */
    KcpPayCancelTransRVO cancelResultTrans(KcpPayCancelTransSVO kcpPayCancelTransSVO) throws RestException;

    /**
     * KCP 가상계좌 환불
     *
     * @param kcpPayCancelTransSVO
     * @return
     * @throws RestException
     */
    /*환불 관련 추가 2019-11-26*/
    KcpPayCancelTransRVO cancelRefundResultTrans(KcpPayCancelTransSVO kcpPayCancelTransSVO) throws RestException;
}
