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
import com.kth.nkshop.emtc.domain.ord.inicis.*;
import com.kth.nkshop.emtc.domain.ord.inicis.ec.InicisTransECSVO;
import com.kth.nkshop.emtc.domain.ord.inicis.mc.InicisTransMCSVO;

/**
 * [class 설명]
 *
 * @author plateer b2c
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025.07.21    plateer b2c         최초작성
 *      </pre>
 * @since 2025.07.21
 */
public interface InicisService {

    /**
     * 이니시스계좌실명인증
     *
     * @param accountCheckSVO
     * @return
     * @throws RestException
     */
    AccountCheckRVO accountCheck(AccountCheckSVO accountCheckSVO) throws RestException;

    /**
     * 이니시스 카드 결제 PC 승인
     *
     * @param inicisTransECSVO
     * @return
     * @throws RestException
     */
    InicisCardTransRVO cardECResultTrans(InicisTransECSVO inicisTransECSVO) throws RestException;

    /**
     * 이니시스 계좌이체 결제 PC 승인
     *
     * @param InicisTransECSVO
     * @return
     * @throws RestException
     */
    InicisBankTransRVO bankECResultTrans(InicisTransECSVO inicisTransECSVO) throws RestException;

    /**
     * 이니시스 가상계좌 결제 PC 승인
     *
     * @param InicisTransECSVO
     * @return
     * @throws RestException
     */
    InicisVbankTransRVO vbankECResultTrans(InicisTransECSVO inicisTransECSVO) throws RestException;

    /**
     * 이니시스 핸드폰 결제 PC 승인
     *
     * @param inicisTransECSVO
     * @return
     * @throws RestException
     */
    InicisCellphoneTransRVO cellphoneECResultTrans(InicisTransECSVO inicisTransECSVO) throws RestException;

    /**
     * 이니시스 카드 결제 Mobile 승인
     *
     * @param inicisTransMCSVO
     * @return
     * @throws RestException
     */
    InicisCardTransRVO cardMCResultTrans(InicisTransMCSVO inicisTransMCSVO) throws RestException;

    /**
     * 이니시스 계좌이체 결제 Mobile 승인
     *
     * @param inicisTransMCSVO
     * @return
     * @throws RestException
     */
    InicisBankTransRVO bankMCResultTrans(InicisTransMCSVO inicisTransMCSVO) throws RestException;

    /**
     * 이니시스 가상계좌 결제 Mobile 승인
     *
     * @param inicisTransMCSVO
     * @return
     * @throws RestException
     */
    InicisVbankTransRVO vbankMCResultTrans(InicisTransMCSVO inicisTransMCSVO) throws RestException;

    /**
     * 이니시스 핸드폰 결제 Mobile 승인
     *
     * @param inicisTransMCSVO
     * @return
     * @throws RestException
     */
    InicisCellphoneTransRVO cellphoneMCResultTrans(InicisTransMCSVO inicisTransMCSVO) throws RestException;

    /**
     * 이니시스 결제 취소
     *
     * @param inicisCancelTransSVO
     * @return
     * @throws RestException
     */
    InicisCancelTransRVO cancelResultTrans(InicisCancelTransSVO inicisCancelTransSVO) throws RestException;

    /**
     * 이니시스 무통장 환불
     *
     * @param inicisCancelTransSVO
     * @return
     * @throws RestException
     */
    /*환불 관련 추가 2019-11-26*/
    InicisCancelTransRVO cancelRefundResultTrans(InicisCancelTransSVO inicisCancelTransSVO) throws RestException;

    /**
     * 이니시스 핸드폰 환불
     * @param inicisCancelTransSVO
     * @return
     * @throws RestException
     */
    /*환불 관련 추가 2019-11-26*/
    InicisCancelTransRVO cancelHppRefundResultTrans(InicisCancelTransSVO inicisCancelTransSVO) throws RestException;
}
