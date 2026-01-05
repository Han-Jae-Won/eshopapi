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
import com.kth.nkshop.emtc.domain.ord.inipay.*;
import com.kth.nkshop.emtc.domain.ord.inipay.ec.IniPayTransECSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.mc.IniPayTransMCSVO;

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
 * 2019.01.02    yhmoon76        최초작성
 *      </pre>
 * @since 2019.01.02
 */
public interface IniPayService {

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
     * @param iniPayTransECSVO
     * @return
     * @throws RestException
     */
    IniPayCardTransRVO cardECResultTrans(IniPayTransECSVO iniPayTransECSVO) throws RestException;

    /**
     * 이니시스 계좌이체 결제 PC 승인
     *
     * @param iniPayTransECSVO
     * @return
     * @throws RestException
     */
    IniPayBankTransRVO bankECResultTrans(IniPayTransECSVO iniPayTransECSVO) throws RestException;

    /**
     * 이니시스 가상계좌 결제 PC 승인
     *
     * @param iniPayTransECSVO
     * @return
     * @throws RestException
     */
    IniPayVbankTransRVO vbankECResultTrans(IniPayTransECSVO iniPayTransECSVO) throws RestException;

    /**
     * 이니시스 핸드폰 결제 PC 승인
     *
     * @param iniPayTransECSVO
     * @return
     * @throws RestException
     */
    IniPayCellphoneTransRVO cellphoneECResultTrans(IniPayTransECSVO iniPayTransECSVO) throws RestException;

    /**
     * 이니시스 카드 결제 Mobile 승인
     *
     * @param iniPayTransMCSVO
     * @return
     * @throws RestException
     */
    IniPayCardTransRVO cardMCResultTrans(IniPayTransMCSVO iniPayTransMCSVO) throws RestException;

    /**
     * 이니시스 계좌이체 결제 Mobile 승인
     *
     * @param iniPayTransMCSVO
     * @return
     * @throws RestException
     */
    IniPayBankTransRVO bankMCResultTrans(IniPayTransMCSVO iniPayTransMCSVO) throws RestException;

    /**
     * 이니시스 가상계좌 결제 Mobile 승인
     *
     * @param iniPayTransMCSVO
     * @return
     * @throws RestException
     */
    IniPayVbankTransRVO vbankMCResultTrans(IniPayTransMCSVO iniPayTransMCSVO) throws RestException;

    /**
     * 이니시스 핸드폰 결제 Mobile 승인
     *
     * @param iniPayTransMCSVO
     * @return
     * @throws RestException
     */
    IniPayCellphoneTransRVO cellphoneMCResultTrans(IniPayTransMCSVO iniPayTransMCSVO) throws RestException;

    /**
     * 이니시스 결제 취소
     *
     * @param iniPayCancelTransSVO
     * @return
     * @throws RestException
     */
    IniPayCancelTransRVO cancelResultTrans(IniPayCancelTransSVO iniPayCancelTransSVO) throws RestException;

    /**
     * 이니시스 무통장 환불
     *
     * @param iniPayCancelTransSVO
     * @return
     * @throws RestException
     */
    /*환불 관련 추가 2019-11-26*/
    IniPayCancelTransRVO cancelRefundResultTrans(IniPayCancelTransSVO iniPayCancelTransSVO) throws RestException;

    /**
     * 이니시스 핸드폰 환불
     * @param iniPayCancelTransSVO
     * @return
     * @throws RestException
     */
    /*환불 관련 추가 2019-11-26*/
    IniPayCancelTransRVO cancelHppRefundResultTrans(IniPayCancelTransSVO iniPayCancelTransSVO) throws RestException;
}
