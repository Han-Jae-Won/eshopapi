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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.OrderPgRestException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.service.SmilePayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelRefundTransSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.*;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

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
public class SmilePayServiceImpl implements SmilePayService {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(SmilePayServiceImpl.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.SmilePayServiceImpl");

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public SmilePayCardTransECRVO cardECResultTrans(SmilePayCardTransECSVO smilePayCardTransECSVO) throws RestException {
        SmilePayCardTransECRVO smilePayCardTransECRVO = null;

        try {
            RestResponse<SmilePayCardTransECRVO> restResponse = (RestResponse<SmilePayCardTransECRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/smilepay/cardECResultTrans", smilePayCardTransECSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                smilePayCardTransECRVO = objectMapper.convertValue(restResponse.getData(), SmilePayCardTransECRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "스마트로 카드 결제 PC 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("스마트로 카드 결제 PC 승인 오류 : ", e);
            LOG.error("스마트로 카드 결제 PC 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return smilePayCardTransECRVO;
    }

    @Override
    public SmilePayBankTransECRVO bankECResultTrans(SmilePayBankTransECSVO smilePayBankTransECSVO) throws RestException {
        SmilePayBankTransECRVO smilePayBankTransECRVO = null;

        try {
            RestResponse<SmilePayBankTransECRVO> restResponse = (RestResponse<SmilePayBankTransECRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/smilepay/bankECResultTrans", smilePayBankTransECSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                smilePayBankTransECRVO = objectMapper.convertValue(restResponse.getData(), SmilePayBankTransECRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "스마트로 계좌이체 결제 PC 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("스마트로 계좌이체 결제 PC 승인 오류 : ", e);
            LOG.error("스마트로 계좌이체 결제 PC 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return smilePayBankTransECRVO;
    }

    @Override
    public SmilePayVbankTransECRVO vbankECResultTrans(SmilePayVbankTransECSVO smilePayVbankTransECSVO) throws RestException {
        SmilePayVbankTransECRVO smilePayVbankTransECRVO = null;

        try {
            RestResponse<SmilePayVbankTransECRVO> restResponse = (RestResponse<SmilePayVbankTransECRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/smilepay/vbankECResultTrans", smilePayVbankTransECSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                smilePayVbankTransECRVO = objectMapper.convertValue(restResponse.getData(), SmilePayVbankTransECRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "스마트로 가상계좌 결제 PC 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("스마트로 가상계좌 결제 PC 승인 오류 : ", e);
            LOG.error("스마트로 가상계좌 결제 PC 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return smilePayVbankTransECRVO;
    }

    @Override
    public SmilePayCellphoneTransECRVO cellphoneECResultTrans(SmilePayCellphoneTransECSVO smilePayCellphoneTransECSVO) throws RestException {
        SmilePayCellphoneTransECRVO smilePayCellphoneTransECRVO = null;

        try {
            RestResponse<SmilePayCellphoneTransECRVO> restResponse = (RestResponse<SmilePayCellphoneTransECRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/smilepay/cellphoneECResultTrans", smilePayCellphoneTransECSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                smilePayCellphoneTransECRVO = objectMapper.convertValue(restResponse.getData(), SmilePayCellphoneTransECRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "스마트로 핸드폰 결제 PC 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("스마트로 핸드폰 결제 PC 승인 오류 : ", e);
            LOG.error("스마트로 핸드폰 결제 PC 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return smilePayCellphoneTransECRVO;
    }

    @Override
    public SmilePayCardTransMCRVO cardMCResultTrans(SmilePayCardTransMCSVO smilePayCardTransMCSVO) throws RestException {
        SmilePayCardTransMCRVO smilePayCardTransMCRVO = null;

        try {
            RestResponse<SmilePayCardTransMCRVO> restResponse = (RestResponse<SmilePayCardTransMCRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/smilepay/cardMCResultTrans", smilePayCardTransMCSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                smilePayCardTransMCRVO = objectMapper.convertValue(restResponse.getData(), SmilePayCardTransMCRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "스마트로 카드 결제 Mobile 승인 통신 에러");
            }
        } catch (Exception e) {
            LOG.error("스마트로 카드 결제 Mobile 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return smilePayCardTransMCRVO;
    }

    @Override
    public SmilePayBankTransMCRVO bankMCResultTrans(SmilePayBankTransMCSVO smilePayBankTransMCSVO) throws RestException {
        SmilePayBankTransMCRVO smilePayBankTransMCRVO = null;

        try {
            RestResponse<SmilePayBankTransMCRVO> restResponse = (RestResponse<SmilePayBankTransMCRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/smilepay/bankMCResultTrans", smilePayBankTransMCSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                smilePayBankTransMCRVO = objectMapper.convertValue(restResponse.getData(), SmilePayBankTransMCRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "스마트로 계좌이체 결제 Mobile 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("스마트로 계좌이체 결제 Mobile 승인 오류 : ", e);
            LOG.error("스마트로 계좌이체 결제 Mobile 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return smilePayBankTransMCRVO;
    }

    @Override
    public SmilePayVbankTransMCRVO vbankMCResultTrans(SmilePayVbankTransMCSVO smilePayVbankTransMCSVO) throws RestException {
        SmilePayVbankTransMCRVO smilePayVbankTransMCRVO = null;

        try {
            RestResponse<SmilePayVbankTransMCRVO> restResponse = (RestResponse<SmilePayVbankTransMCRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/smilepay/vbankMCResultTrans", smilePayVbankTransMCSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                smilePayVbankTransMCRVO = objectMapper.convertValue(restResponse.getData(), SmilePayVbankTransMCRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "스마트로 가상계좌 결제 Mobile 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("스마트로 가상계좌 결제 Mobile 승인 오류 : ", e);
            LOG.error("스마트로 가상계좌 결제 Mobile 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return smilePayVbankTransMCRVO;
    }

    @Override
    public SmilePayCellphoneTransMCRVO cellphoneMCResultTrans(SmilePayCellphoneTransMCSVO smilePayCellphoneTransMCSVO) throws RestException {
        SmilePayCellphoneTransMCRVO smilePayCellphoneTransMCRVO = null;

        try {
            RestResponse<SmilePayCellphoneTransMCRVO> restResponse = (RestResponse<SmilePayCellphoneTransMCRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/smilepay/cellphoneMCResultTrans", smilePayCellphoneTransMCSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                smilePayCellphoneTransMCRVO = objectMapper.convertValue(restResponse.getData(), SmilePayCellphoneTransMCRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "스마트로 핸드폰 결제 Mobile 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("스마트로 핸드폰 결제 Mobile 승인 오류 : ", e);
            LOG.error("스마트로 핸드폰 결제 Mobile 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return smilePayCellphoneTransMCRVO;
    }

    @Override
    public SmilePayCancelTransRVO cancelResultTrans(SmilePayCancelTransSVO smilePayCancelTransSVO) throws RestException {
        SmilePayCancelTransRVO smilePayCancelTransRVO = null;

        try {
            RestResponse<SmilePayCancelTransRVO> restResponse = (RestResponse<SmilePayCancelTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/smilepay/cancelResultTrans", smilePayCancelTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                smilePayCancelTransRVO = objectMapper.convertValue(restResponse.getData(), SmilePayCancelTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "스마트로 결제 취소 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("스마트로 결제 취소 오류 : ", e);
            LOG.error("스마트로 결제 취소 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return smilePayCancelTransRVO;
    }

    /*환불 관련 추가 2019-11-26*/
    @Override
    public SmilePayCancelTransRVO cancelRefundResultTrans(SmilePayCancelRefundTransSVO smilePayCancelRefundTransSVO) throws RestException {
        SmilePayCancelTransRVO smilePayCancelTransRVO = null;

        try {
            RestResponse<SmilePayCancelTransRVO> restResponse = (RestResponse<SmilePayCancelTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/smilepay/cancelRefundResultTrans", smilePayCancelRefundTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                smilePayCancelTransRVO = objectMapper.convertValue(restResponse.getData(), SmilePayCancelTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "스마트로 결제 취소 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("스마트로 결제 취소 오류 : ", e);
            LOG.error("스마트로 결제 취소 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return smilePayCancelTransRVO;
    }
}
