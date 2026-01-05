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
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelRefundTransSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.*;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.*;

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
public interface SmilePayService {

    /**
     * 스마트로 카드 결제 PC 승인
     *
     * @param smilePayCardTransECSVO
     * @return
     * @throws RestException
     */
    SmilePayCardTransECRVO cardECResultTrans(SmilePayCardTransECSVO smilePayCardTransECSVO) throws RestException;

    /**
     * 스마트로 계좌이체 결제 PC 승인
     *
     * @param smilePayBankTransECSVO
     * @return
     * @throws RestException
     */
    SmilePayBankTransECRVO bankECResultTrans(SmilePayBankTransECSVO smilePayBankTransECSVO) throws RestException;

    /**
     * 스마트로 가상계좌 결제 PC 승인
     *
     * @param smilePayVbankTransECSVO
     * @return
     * @throws RestException
     */
    SmilePayVbankTransECRVO vbankECResultTrans(SmilePayVbankTransECSVO smilePayVbankTransECSVO) throws RestException;

    /**
     * 스마트로 핸드폰 결제 PC 승인
     *
     * @param smilePayCellphoneTransECSVO
     * @return
     * @throws RestException
     */
    SmilePayCellphoneTransECRVO cellphoneECResultTrans(SmilePayCellphoneTransECSVO smilePayCellphoneTransECSVO) throws RestException;

    /**
     * 스마트로 카드 결제 Mobile 승인
     *
     * @param smilePayCardTransMCSVO
     * @return
     * @throws RestException
     */
    SmilePayCardTransMCRVO cardMCResultTrans(SmilePayCardTransMCSVO smilePayCardTransMCSVO) throws RestException;

    /**
     * 스마트로 계좌이체 결제 Mobile 승인
     *
     * @param smilePayBankTransMCSVO
     * @return
     * @throws RestException
     */
    SmilePayBankTransMCRVO bankMCResultTrans(SmilePayBankTransMCSVO smilePayBankTransMCSVO) throws RestException;

    /**
     * 스마트로 가상계좌 결제 Mobile 승인
     *
     * @param smilePayVbankTransMCSVO
     * @return
     * @throws RestException
     */
    SmilePayVbankTransMCRVO vbankMCResultTrans(SmilePayVbankTransMCSVO smilePayVbankTransMCSVO) throws RestException;

    /**
     * 스마트로 핸드폰 결제 Mobile 승인
     *
     * @param smilePayCellphoneTransMCSVO
     * @return
     * @throws RestException
     */
    SmilePayCellphoneTransMCRVO cellphoneMCResultTrans(SmilePayCellphoneTransMCSVO smilePayCellphoneTransMCSVO) throws RestException;

    /**
     * 스마트로 결제 취소
     *
     * @param smilePayCancelTransSVO
     * @return
     * @throws RestException
     */
    SmilePayCancelTransRVO cancelResultTrans(SmilePayCancelTransSVO smilePayCancelTransSVO) throws RestException;

    /**
     * 스마트로 가상계좌 환불
     *
     * @param smilePayCancelRefundTransSVO
     * @return
     * @throws RestException
     */
    /*환불 관련 추가 2019-11-26*/
    SmilePayCancelTransRVO cancelRefundResultTrans(SmilePayCancelRefundTransSVO smilePayCancelRefundTransSVO) throws RestException;
}
