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

import javax.validation.Valid;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerAuthEmailSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerJoinSVO;
import com.kth.nkshop.emtc.domain.cst.mail.MailSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;

/**
 * [class 설명]
 *
 * @author theonesangdy
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.08    theonesangdy        최초작성
 * 2019.03.19    이세훈          목록조회, 삭제
 *      </pre>
 * @since 2019.03.08
 */
public interface EmailService {

    /**
     * @param mailSVO
     * @return
     */
    String sendMail(MailSVO mailSVO) throws RestException;

    /**
     * @param mailSVO
     * @return
     */
    String sendMailByEm(MailSVO mailSVO) throws RestException;

    /**
     * @param mailSVO
     * @return
     */
    String sendMailByCuAuth(MailSVO mailSVO) throws RestException;

    /**
     * @param mailSVO
     * @return
     */
    String sendMailByEmailAuth(MailSVO mailSVO) throws RestException;

    /**
     * @param customerJoinSVO
     * @return
     */
    String sendMailByJoin(CustomerJoinSVO customerJoinSVO) throws RestException;

    /**
     * @param customerJoinSVO
     * @return
     * @throws RestException
     */
    String sendMailBySnsJoin(CustomerJoinSVO customerJoinSVO) throws RestException;

    /**
     * @param MailSVO
     * @return
     * @throws RestException
     */
	String emailAuthCancle(MailSVO mailSVO) throws RestException;

	/**
     * @param CustomerAuthEmailSVO
     * @return
     * @throws RestException
     */
	String emailAuthCodeConfirm(CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException;

	/**
     * @param CustomerAuthEmailSVO
     * @return
     * @throws RestException
     */
	String pushEmailAuthConfirm(CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException;

	/**
     * @param CustomerAuthEmailSVO
     * @return
     * @throws RestException
     */
	String customAdConfirm(CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException;


    /**
     * @param customerAuthEmailSVO
     * @return
     * @throws RestException
     */
    String ktGroupAdConfirm(@Valid CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException;


        /**
         * @param CustomerAuthEmailSVO
         * @return
         * @throws RestException
         */
	String authChangeId(CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException;

    /**
     * @param customerAuthEmailSVO
     * @return
     * @throws RestException
     */
    RestResponse<?> rmdPrdRcvConfirm(@Valid CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException;
    
    /**
     * @param customerAuthEmailSVO
     * @return
     * @throws RestException
     */
    RestResponse<?> rmdPrdRcvJoin(@Valid CustomerJoinSVO customerJoinSVO) throws RestException;
    
    /**
     * @param emailId, ordId
     * @rethrn
     * @throws RestException
     */
    String orderDealSttEmail(PayTransVO payTransVO) throws RestException;
    
    /**
     * K쇼핑 이메일 수신거부
     * 
     * @param 
     * @return 
     * @exception
     */
    RestResponse<?> emailUnsubscribe(@Valid CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException;
    
    /**
     * @param customerJoinSVO
     * @return
     * @throws RestException
     */
    String sendPersnlInfoCllctNoty(CustomerJoinSVO customerJoinSVO) throws RestException;
}
