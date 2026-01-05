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
package com.kth.nkshop.emtc.cstord.api.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.OrderPgRestException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.service.KcpPayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayBankTransRVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayCardTransRVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayCellphoneTransRVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayPreTransRegRVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayPreTransRegSVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayVbankTransRVO;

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
@Service
public class KcpPayServiceImpl implements KcpPayService {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(KcpPayServiceImpl.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.KcpPayServiceImpl");

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public KcpPayPreTransRegRVO preTransReg(KcpPayPreTransRegSVO kcpPayPreTransRegSVO) throws RestException {
        KcpPayPreTransRegRVO kcpPayPreTransRegRVO = null;

        try {
            RestResponse<KcpPayPreTransRegRVO> restResponse = (RestResponse<KcpPayPreTransRegRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/kcppay/preTransReg", kcpPayPreTransRegSVO, RestResponse.class, restUtil.getHeaderWithUserAgent()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                kcpPayPreTransRegRVO = objectMapper.convertValue(restResponse.getData(), KcpPayPreTransRegRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "KCP 거래등록");
            }
        } catch (Exception e) {
            orderLog.error("KCP 거래등록 오류 : ", e);
            LOG.error("KCP 거래등록 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return kcpPayPreTransRegRVO;
    }

    @Override
    public KcpPayCardTransRVO cardResultTrans(KcpPayTransSVO kcpPayTransSVO) throws RestException {
        KcpPayCardTransRVO kcpPayCardTransRVO = null;

        try {
            RestResponse<KcpPayCardTransRVO> restResponse = (RestResponse<KcpPayCardTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/kcppay/cardResultTrans", kcpPayTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                kcpPayCardTransRVO = objectMapper.convertValue(restResponse.getData(), KcpPayCardTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "KCP 카드 결제 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("KCP 카드 결제 승인 오류 : ", e);
            LOG.error("KCP 카드 결제 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return kcpPayCardTransRVO;
    }

    @Override
    public KcpPayBankTransRVO bankResultTrans(KcpPayTransSVO kcpPayTransSVO) throws RestException {
        KcpPayBankTransRVO kcpPayBankTransRVO = null;

        try {
            RestResponse<KcpPayBankTransRVO> restResponse = (RestResponse<KcpPayBankTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/kcppay/bankResultTrans", kcpPayTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                kcpPayBankTransRVO = objectMapper.convertValue(restResponse.getData(), KcpPayBankTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "KCP 계좌이체 결제 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("KCP 계좌이체 결제 승인 오류 : ", e);
            LOG.error("KCP 계좌이체 결제 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return kcpPayBankTransRVO;
    }

    @Override
    public KcpPayVbankTransRVO vbankResultTrans(KcpPayTransSVO kcpPayTransSVO) throws RestException {
        KcpPayVbankTransRVO kcpPayVbankTransRVO = null;

        try {
            RestResponse<KcpPayVbankTransRVO> restResponse = (RestResponse<KcpPayVbankTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/kcppay/vbankResultTrans", kcpPayTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                kcpPayVbankTransRVO = objectMapper.convertValue(restResponse.getData(), KcpPayVbankTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "KCP 가상계좌 결제 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("KCP 가상계좌 결제 승인 오류 : ", e);
            LOG.error("KCP 가상계좌 결제 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return kcpPayVbankTransRVO;
    }

    @Override
    public KcpPayCellphoneTransRVO cellphoneResultTrans(KcpPayTransSVO kcpPayTransSVO) throws RestException {
        KcpPayCellphoneTransRVO kcpPayCellphoneTransRVO = null;

        try {
            RestResponse<KcpPayCellphoneTransRVO> restResponse = (RestResponse<KcpPayCellphoneTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/kcppay/cellphoneResultTrans", kcpPayTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                kcpPayCellphoneTransRVO = objectMapper.convertValue(restResponse.getData(), KcpPayCellphoneTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "KCP 핸드폰 결제 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("KCP 핸드폰 결제 승인 오류 : ", e);
            LOG.error("KCP 핸드폰 결제 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return kcpPayCellphoneTransRVO;
    }

    @Override
    public KcpPayCancelTransRVO cancelResultTrans(KcpPayCancelTransSVO kcpPayCancelTransSVO) throws RestException {
        KcpPayCancelTransRVO kcpPayCancelTransRVO = null;

        try {
            RestResponse<KcpPayCancelTransRVO> restResponse = (RestResponse<KcpPayCancelTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/kcppay/cancelResultTrans", kcpPayCancelTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                kcpPayCancelTransRVO = objectMapper.convertValue(restResponse.getData(), KcpPayCancelTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "KCP 결제 취소 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("KCP 결제 취소 오류 : ", e);
            LOG.error("KCP 결제 취소 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return kcpPayCancelTransRVO;
    }

    /*환불 관련 추가 2019-11-26*/
    @Override
    public KcpPayCancelTransRVO cancelRefundResultTrans(KcpPayCancelTransSVO kcpPayCancelTransSVO) throws RestException {
        KcpPayCancelTransRVO kcpPayCancelTransRVO = null;

        try {
            RestResponse<KcpPayCancelTransRVO> restResponse = (RestResponse<KcpPayCancelTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/kcppay/cancelRefundResultTrans", kcpPayCancelTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                kcpPayCancelTransRVO = objectMapper.convertValue(restResponse.getData(), KcpPayCancelTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "KCP 결제 취소 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("KCP 결제 취소 오류 : ", e);
            LOG.error("KCP 결제 취소 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return kcpPayCancelTransRVO;
    }
}
