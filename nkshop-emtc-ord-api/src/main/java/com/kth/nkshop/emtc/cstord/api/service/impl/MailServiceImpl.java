/**
 * [KShopping] version [1.0.0]
 *
 *  Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 *  This is a proprietary software of kth corp, and you may not use this file except in
 *  compliance with license agreement with kth corp. Any redistribution or use of this
 *  software, with or without modification shall be strictly prohibited without prior written
 *  approval of kth corp, and the copyright notice above does not evidence any actual or
 *  intended publication of such software.
 *
 */

package com.kth.nkshop.emtc.cstord.api.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MailMapper;
import com.kth.nkshop.emtc.cstord.api.service.MailService;
import com.kth.nkshop.emtc.cstord.api.util.MailUtil;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mail.MailGWSVO;
import com.kth.nkshop.emtc.domain.cst.mail.MailLogSVO;
import com.kth.nkshop.emtc.domain.cst.mail.MailRVO;
import com.kth.nkshop.emtc.domain.cst.mail.MailSVO;

/**
 * [class 설명]
 *
 * @author pecman
 * @since 2019. 1. 28.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 28.    pecman        최초작성
 *      </pre>
 */

@Service
public class MailServiceImpl implements MailService{

	private static final Logger LOG = LoggerFactory.getLogger(MailServiceImpl.class);

    @Value("${emtc.gateway.url}")
    private String emtcGWUrl;

    @Autowired
    private RestUtil restUtil;

    @Autowired
    private MailUtil mailUtil;// = new MailUtil();

    @Autowired
    private MailMapper mailMapper;

    private static final String SENDER_EMAIL = "kshop@kshop.co.kr";
    private static final String SENDER_NAME = "KT알파 쇼핑";

    private final ObjectMapper objectMapper = new ObjectMapper();

     /**
     * 메일발송 GW 호출
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.MailService#sendMail(com.kth.nkshop.emtc.domain.cst.customer.MailCustomerSVO)
     */
    @Override
    @SuppressWarnings({"unchecked"})
    public MailRVO sendMail(MailSVO<?> mailSVO) throws RestException{

        String mailKnd = mailSVO.getMailKnd();
        MailGWSVO mailGWSVO = new MailGWSVO();

        /**
         * 회원가입 : 001
         * 회원탈퇴 : 002
         * 개인정보파기사전안내 : 003
         * 임직원인증 : 004
         * 임직원 복수계정 사용안내 : 005
         * 임직원 복수인증 삭제안내 : 006
         * 개인정보변경안내 : 007
         * 주문내역 : 008
         * E-쿠폰 주문완료 : 009
         * 발송완료 : 010
         * 취소완료 : 011
         * E-쿠폰 구매취소 : 012
         * 교환신청 접수 : 013
         * 반품신청 접수 : 014
         * 환불완료 : 015
         * 1:1문의 답변 : 016
         * 상품문의 답변 : 017
         * 이메일 인증 : 019
         * 선물하기 주문완료 : 021
         * 선물하기 교환접수 : 022
         * 선물하기 반품접수 : 023
         *  SNS 회원가입, 간편계정 연결 및 해제 시 개인 정보 수집 출처 안내 : 270
         */
        switch(mailKnd) {
            case "001":
                mailGWSVO = mailUtil.makeJoin(mailSVO);
                break;
            case "002":
                mailGWSVO = mailUtil.makeWithdrawal(mailSVO);
                break;
            case "003":
                mailGWSVO = mailUtil.makeDropPersonalInfo(mailSVO);
                break;
            case "004":
                mailGWSVO = mailUtil.makeCertEmployee(mailSVO);
                break;
            case "005":
                mailGWSVO = mailUtil.makeInformDupEmployee(mailSVO);
                break;
            case "006":
                mailGWSVO = mailUtil.makeInformDeleteDupEmployee(mailSVO);
                break;
            case "007":
                mailGWSVO = mailUtil.makeInformChangePersonalInfo(mailSVO);
                break;
            case "008":
                mailGWSVO = mailUtil.makeOrderList(mailSVO);
                break;
            case "009":
                mailGWSVO = mailUtil.makeOrderECoupon(mailSVO);
                break;
            case "010":
                mailGWSVO = mailUtil.makeCompleteSend(mailSVO);
                break;
            case "011":
                mailGWSVO = mailUtil.makeCompleteCancel(mailSVO);
                break;
            case "012":
                mailGWSVO = mailUtil.makeCompleteCancelECoupon(mailSVO);
                break;
            case "013":
                mailGWSVO = mailUtil.makeRequestedExchange(mailSVO);
                break;
            case "014":
                mailGWSVO = mailUtil.makeRequestedRefund(mailSVO);
                break;
            case "015":
                mailGWSVO = mailUtil.makeCompleteRefund(mailSVO);
                break;
            case "016":
                mailGWSVO = mailUtil.makeResponseUserQuestion(mailSVO);
                break;
            case "017":
                mailGWSVO = mailUtil.makeResponseUserGoodsQuestion(mailSVO);
                break;
            case "018":
                mailGWSVO = mailUtil.makePersonalInformationUsageNotification(mailSVO);
                break;
            case "019":
                mailGWSVO = mailUtil.makeJoinEmailAuth(mailSVO);
                break;
            case "021":
            	// 주소를 비노출처리해야해서 주문내역과 분리 (내용은 거의동일)
            	mailGWSVO = mailUtil.makePresentOrderList(mailSVO);
            	break;
            case "022":
            	//mailGWSVO = mailUtil.makeRequestedPresentExchange(mailSVO);
            	mailGWSVO = mailUtil.makeRequestedExchange(mailSVO);
            	break;
            case "023":
            	//mailGWSVO = mailUtil.makeRequestedPresentRefund(mailSVO);
            	mailGWSVO = mailUtil.makeRequestedRefund(mailSVO);
            	break;
            case "024":	//거래명세서
            	mailGWSVO = mailUtil.makeDealStt(mailSVO);
            	break;
            case "270":    // 개인정보 수집 출처 안내
                mailGWSVO = mailUtil.makePersnlInfoCllctNoty(mailSVO);
                break;
            default:
                throw new RestException("400", "메일유형이 없습니다.");

        }

        mailGWSVO.setSenderEmail(SENDER_EMAIL);
        mailGWSVO.setSenderName(SENDER_NAME);

        MailRVO mailRVO = new MailRVO();

        // 메일 주소가 없을 경우 발송 차단 처리 추가 2021-05-31 by Andrew Kim
        if(null != mailGWSVO) {
            if(null != mailGWSVO.getReceiverEmail() && !"".equals(mailGWSVO.getReceiverEmail()) && 0 < mailGWSVO.getReceiverEmail().length()) {
                RestResponse<MailRVO> restResponse = (RestResponse<MailRVO>) restUtil
                        .sendPOSTRestFul(emtcGWUrl + "/cust/mail/sendMail", mailGWSVO, RestResponse.class)
                        .getBody();

                mailRVO = objectMapper.convertValue(restResponse.getData(), MailRVO.class);
            }
        }

        saveMailLog(mailRVO, mailGWSVO);

        return mailRVO;
    }

    private void saveMailLog(MailRVO mailRVO, MailGWSVO mailGWSVO) {

    	try {
	        MailLogSVO mailLogSVO = new MailLogSVO();

	        BeanUtils.copyProperties(mailGWSVO, mailLogSVO);

	        //if(mailRVO.getResultCode().equalsIgnoreCase("100")) {
	        if ("100".equalsIgnoreCase(mailRVO.getResultCode())) {
	            mailLogSVO.setSuccessYn("Y");
	        }else {
	            mailLogSVO.setSuccessYn("N");
	        }
	        mailMapper.insertMailLog(mailLogSVO);
    	}catch(Exception e) {
    		LOG.error("메일발송로그 저장 중 오류발생", e);
    	}
    }

}
