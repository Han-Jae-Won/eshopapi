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
import com.kth.nkshop.emtc.cstord.api.service.InicisService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.inicis.*;
import com.kth.nkshop.emtc.domain.ord.inicis.ec.InicisTransECSVO;
import com.kth.nkshop.emtc.domain.ord.inicis.mc.InicisTransMCSVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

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
 * 2025.07.21    plateer b2c        최초작성
 *      </pre>
 * @since 2025.07.21
 */
@Service
public class InicisServiceImpl implements InicisService {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(InicisServiceImpl.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.InicisServiceImpl");

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 이니시스계좌실명인증
     *
     * @param accountCheckSVO
     * @return
     * @throws RestException
     */
    @Override
    public AccountCheckRVO accountCheck(AccountCheckSVO accountCheckSVO) throws RestException {
        AccountCheckRVO accountCheckRVO = null;
        try {
            RestResponse<AccountCheckRVO> restResponse = (RestResponse<AccountCheckRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inicis/accountCheck", accountCheckSVO, RestResponse.class, restUtil.getHeader()).getBody();
            accountCheckRVO = objectMapper.convertValue(restResponse.getData(), AccountCheckRVO.class);
        } catch (Exception e) {
            orderLog.error("이니시스계좌실명인증 확인 오류 : ", e);
            LOG.error("이니시스계좌실명인증 확인 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return accountCheckRVO;
    }

    @Override
    public InicisCardTransRVO cardECResultTrans(InicisTransECSVO inicisTransECSVO) throws RestException {
        InicisCardTransRVO inicisCardTransRVO = null;

        try {
            RestResponse<InicisCardTransRVO> restResponse = ((ResponseEntity<RestResponse<InicisCardTransRVO>>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inicis/cardECResultTrans", inicisTransECSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                inicisCardTransRVO = objectMapper.convertValue(restResponse.getData(), InicisCardTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 카드 결제 PC 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 카드 결제 PC 승인 오류 : ", e);
            LOG.error("이니시스 카드 결제 PC 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return inicisCardTransRVO;
    }

    @Override
    public InicisBankTransRVO bankECResultTrans(InicisTransECSVO inicisTransECSVO) throws RestException {
        InicisBankTransRVO inicisBankTransRVO = null;

        try {
            RestResponse<InicisBankTransRVO> restResponse = (RestResponse<InicisBankTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inicis/bankECResultTrans", inicisTransECSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                inicisBankTransRVO = objectMapper.convertValue(restResponse.getData(), InicisBankTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 계좌이체 결제 PC 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 계좌이체 결제 PC 승인 오류 : ", e);
            LOG.error("이니시스 계좌이체 결제 PC 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return inicisBankTransRVO;
    }

    @Override
    public InicisVbankTransRVO vbankECResultTrans(InicisTransECSVO inicisTransECSVO) throws RestException {
        InicisVbankTransRVO inicisVbankTransRVO = null;

        try {
            RestResponse<InicisVbankTransRVO> restResponse = (RestResponse<InicisVbankTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inicis/vbankECResultTrans", inicisTransECSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                inicisVbankTransRVO = objectMapper.convertValue(restResponse.getData(), InicisVbankTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 가상계좌 결제 PC 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 가상계좌 결제 PC 승인 오류 : ", e);
            LOG.error("이니시스 가상계좌 결제 PC 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return inicisVbankTransRVO;
    }

    @Override
    public InicisCellphoneTransRVO cellphoneECResultTrans(InicisTransECSVO inicisTransECSVO) throws RestException {
        InicisCellphoneTransRVO inicisCellphoneTransRVO = null;

        try {
            RestResponse<InicisCellphoneTransRVO> restResponse = (RestResponse<InicisCellphoneTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inicis/cellphoneECResultTrans", inicisTransECSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                inicisCellphoneTransRVO = objectMapper.convertValue(restResponse.getData(), InicisCellphoneTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 핸드폰 결제 PC 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 핸드폰 결제 PC 승인 오류 : ", e);
            LOG.error("이니시스 핸드폰 결제 PC 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return inicisCellphoneTransRVO;
    }

    @Override
    public InicisCardTransRVO cardMCResultTrans(InicisTransMCSVO inicisTransMCSVO) throws RestException {
        InicisCardTransRVO inicisCardTransRVO = null;

        try {
            RestResponse<InicisCardTransRVO> restResponse = (RestResponse<InicisCardTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inicis/cardMCResultTrans", inicisTransMCSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                inicisCardTransRVO = objectMapper.convertValue(restResponse.getData(), InicisCardTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 카드 결제 Mobile 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 카드 결제 Mobile 승인 오류 : ", e);
            LOG.error("이니시스 카드 결제 Mobile 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return inicisCardTransRVO;
    }

    @Override
    public InicisBankTransRVO bankMCResultTrans(InicisTransMCSVO inicisTransMCSVO) throws RestException {
        InicisBankTransRVO inicisBankTransRVO = null;

        try {
            RestResponse<InicisBankTransRVO> restResponse = (RestResponse<InicisBankTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inicis/bankMCResultTrans", inicisTransMCSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                inicisBankTransRVO = objectMapper.convertValue(restResponse.getData(), InicisBankTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 계좌이체 결제 Mobile 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 계좌이체 결제 Mobile 승인 오류 : ", e);
            LOG.error("이니시스 계좌이체 결제 Mobile 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return inicisBankTransRVO;
    }

    @Override
    public InicisVbankTransRVO vbankMCResultTrans(InicisTransMCSVO inicisTransMCSVO) throws RestException {
        InicisVbankTransRVO inicisVbankTransRVO = null;

        try {
            RestResponse<InicisVbankTransRVO> restResponse = (RestResponse<InicisVbankTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inicis/vbankMCResultTrans", inicisTransMCSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                inicisVbankTransRVO = objectMapper.convertValue(restResponse.getData(), InicisVbankTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 가상계좌 결제 Mobile 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 가상계좌 결제 Mobile 승인 오류 : ", e);
            LOG.error("이니시스 가상계좌 결제 Mobile 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return inicisVbankTransRVO;
    }

    @Override
    public InicisCellphoneTransRVO cellphoneMCResultTrans(InicisTransMCSVO inicisTransMCSVO) throws RestException {
        InicisCellphoneTransRVO inicisCellphoneTransRVO = null;

        try {
            RestResponse<InicisCellphoneTransRVO> restResponse = (RestResponse<InicisCellphoneTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inicis/cellphoneMCResultTrans", inicisTransMCSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                inicisCellphoneTransRVO = objectMapper.convertValue(restResponse.getData(), InicisCellphoneTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 핸드폰 결제 Mobile 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 핸드폰 결제 Mobile 승인 오류 : ", e);
            LOG.error("이니시스 핸드폰 결제 Mobile 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return inicisCellphoneTransRVO;
    }

    @Override
    public InicisCancelTransRVO cancelResultTrans(InicisCancelTransSVO inicisCancelTransSVO) throws RestException {
        InicisCancelTransRVO inicisCancelTransRVO = null;

        try {
            RestResponse<InicisCancelTransRVO> restResponse = (RestResponse<InicisCancelTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inicis/cancelResultTrans", inicisCancelTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                inicisCancelTransRVO = objectMapper.convertValue(restResponse.getData(), InicisCancelTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 결제 취소 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 결제 취소 오류 : ", e);
            LOG.error("이니시스 결제 취소 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return inicisCancelTransRVO;
    }

    /*환불 관련 추가 2019-11-26*/
    @Override
    public InicisCancelTransRVO cancelRefundResultTrans(InicisCancelTransSVO inicisCancelTransSVO) throws RestException {
        InicisCancelTransRVO inicisCancelTransRVO = null;

        try {
            RestResponse<InicisCancelTransRVO> restResponse = (RestResponse<InicisCancelTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inicis/cancelRefundResultTrans", inicisCancelTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                inicisCancelTransRVO = objectMapper.convertValue(restResponse.getData(), InicisCancelTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 결제 취소 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 결제 취소 오류 : ", e);
            LOG.error("이니시스 결제 취소 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return inicisCancelTransRVO;
    }

    /*환불 관련 추가 2019-11-26*/
    @Override
    public InicisCancelTransRVO cancelHppRefundResultTrans(InicisCancelTransSVO inicisCancelTransSVO) throws RestException {
        InicisCancelTransRVO inicisCancelTransRVO = null;

        try {
            RestResponse<InicisCancelTransRVO> restResponse = (RestResponse<InicisCancelTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inicis/cancelHppRefundResultTrans", inicisCancelTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                inicisCancelTransRVO = objectMapper.convertValue(restResponse.getData(), InicisCancelTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 결제 취소 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 결제 취소 오류 : ", e);
            LOG.error("이니시스 결제 취소 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return inicisCancelTransRVO;
    }
}
