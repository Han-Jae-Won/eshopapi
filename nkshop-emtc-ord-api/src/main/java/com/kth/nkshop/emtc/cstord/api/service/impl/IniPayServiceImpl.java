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
import com.kth.nkshop.emtc.cstord.api.service.IniPayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.inipay.*;
import com.kth.nkshop.emtc.domain.ord.inipay.ec.IniPayTransECSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.mc.IniPayTransMCSVO;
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
@Service
public class IniPayServiceImpl implements IniPayService {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(IniPayServiceImpl.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.IniPayServiceImpl");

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
            RestResponse<AccountCheckRVO> restResponse = (RestResponse<AccountCheckRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inipay/accountCheck", accountCheckSVO, RestResponse.class, restUtil.getHeader()).getBody();
            accountCheckRVO = objectMapper.convertValue(restResponse.getData(), AccountCheckRVO.class);
        } catch (Exception e) {
            orderLog.error("이니시스계좌실명인증 확인 오류 : ", e);
            LOG.error("이니시스계좌실명인증 확인 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return accountCheckRVO;
    }

    @Override
    public IniPayCardTransRVO cardECResultTrans(IniPayTransECSVO iniPayTransECSVO) throws RestException {
        IniPayCardTransRVO iniPayCardTransRVO = null;

        try {
            RestResponse<IniPayCardTransRVO> restResponse = ((ResponseEntity<RestResponse<IniPayCardTransRVO>>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inipay/cardECResultTrans", iniPayTransECSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                iniPayCardTransRVO = objectMapper.convertValue(restResponse.getData(), IniPayCardTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 카드 결제 PC 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 카드 결제 PC 승인 오류 : ", e);
            LOG.error("이니시스 카드 결제 PC 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return iniPayCardTransRVO;
    }

    @Override
    public IniPayBankTransRVO bankECResultTrans(IniPayTransECSVO iniPayTransECSVO) throws RestException {
        IniPayBankTransRVO iniPayBankTransRVO = null;

        try {
            RestResponse<IniPayBankTransRVO> restResponse = (RestResponse<IniPayBankTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inipay/bankECResultTrans", iniPayTransECSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                iniPayBankTransRVO = objectMapper.convertValue(restResponse.getData(), IniPayBankTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 계좌이체 결제 PC 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 계좌이체 결제 PC 승인 오류 : ", e);
            LOG.error("이니시스 계좌이체 결제 PC 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return iniPayBankTransRVO;
    }

    @Override
    public IniPayVbankTransRVO vbankECResultTrans(IniPayTransECSVO iniPayTransECSVO) throws RestException {
        IniPayVbankTransRVO iniPayVbankTransRVO = null;

        try {
            RestResponse<IniPayVbankTransRVO> restResponse = (RestResponse<IniPayVbankTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inipay/vbankECResultTrans", iniPayTransECSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                iniPayVbankTransRVO = objectMapper.convertValue(restResponse.getData(), IniPayVbankTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 가상계좌 결제 PC 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 가상계좌 결제 PC 승인 오류 : ", e);
            LOG.error("이니시스 가상계좌 결제 PC 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return iniPayVbankTransRVO;
    }

    @Override
    public IniPayCellphoneTransRVO cellphoneECResultTrans(IniPayTransECSVO iniPayTransECSVO) throws RestException {
        IniPayCellphoneTransRVO iniPayCellphoneTransRVO = null;

        try {
            RestResponse<IniPayCellphoneTransRVO> restResponse = (RestResponse<IniPayCellphoneTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inipay/cellphoneECResultTrans", iniPayTransECSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                iniPayCellphoneTransRVO = objectMapper.convertValue(restResponse.getData(), IniPayCellphoneTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 핸드폰 결제 PC 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 핸드폰 결제 PC 승인 오류 : ", e);
            LOG.error("이니시스 핸드폰 결제 PC 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return iniPayCellphoneTransRVO;
    }

    @Override
    public IniPayCardTransRVO cardMCResultTrans(IniPayTransMCSVO iniPayTransMCSVO) throws RestException {
        IniPayCardTransRVO iniPayCardTransRVO = null;

        try {
            RestResponse<IniPayCardTransRVO> restResponse = (RestResponse<IniPayCardTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inipay/cardMCResultTrans", iniPayTransMCSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                iniPayCardTransRVO = objectMapper.convertValue(restResponse.getData(), IniPayCardTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 카드 결제 Mobile 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 카드 결제 Mobile 승인 오류 : ", e);
            LOG.error("이니시스 카드 결제 Mobile 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return iniPayCardTransRVO;
    }

    @Override
    public IniPayBankTransRVO bankMCResultTrans(IniPayTransMCSVO iniPayTransMCSVO) throws RestException {
        IniPayBankTransRVO iniPayBankTransRVO = null;

        try {
            RestResponse<IniPayBankTransRVO> restResponse = (RestResponse<IniPayBankTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inipay/bankMCResultTrans", iniPayTransMCSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                iniPayBankTransRVO = objectMapper.convertValue(restResponse.getData(), IniPayBankTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 계좌이체 결제 Mobile 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 계좌이체 결제 Mobile 승인 오류 : ", e);
            LOG.error("이니시스 계좌이체 결제 Mobile 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return iniPayBankTransRVO;
    }

    @Override
    public IniPayVbankTransRVO vbankMCResultTrans(IniPayTransMCSVO iniPayTransMCSVO) throws RestException {
        IniPayVbankTransRVO iniPayVbankTransRVO = null;

        try {
            RestResponse<IniPayVbankTransRVO> restResponse = (RestResponse<IniPayVbankTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inipay/vbankMCResultTrans", iniPayTransMCSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                iniPayVbankTransRVO = objectMapper.convertValue(restResponse.getData(), IniPayVbankTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 가상계좌 결제 Mobile 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 가상계좌 결제 Mobile 승인 오류 : ", e);
            LOG.error("이니시스 가상계좌 결제 Mobile 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return iniPayVbankTransRVO;
    }

    @Override
    public IniPayCellphoneTransRVO cellphoneMCResultTrans(IniPayTransMCSVO iniPayTransMCSVO) throws RestException {
        IniPayCellphoneTransRVO iniPayCellphoneTransRVO = null;

        try {
            RestResponse<IniPayCellphoneTransRVO> restResponse = (RestResponse<IniPayCellphoneTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inipay/cellphoneMCResultTrans", iniPayTransMCSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                iniPayCellphoneTransRVO = objectMapper.convertValue(restResponse.getData(), IniPayCellphoneTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 핸드폰 결제 Mobile 승인 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 핸드폰 결제 Mobile 승인 오류 : ", e);
            LOG.error("이니시스 핸드폰 결제 Mobile 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return iniPayCellphoneTransRVO;
    }

    @Override
    public IniPayCancelTransRVO cancelResultTrans(IniPayCancelTransSVO iniPayCancelTransSVO) throws RestException {
        IniPayCancelTransRVO iniPayCancelTransRVO = null;

        try {
            RestResponse<IniPayCancelTransRVO> restResponse = (RestResponse<IniPayCancelTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inipay/cancelResultTrans", iniPayCancelTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                iniPayCancelTransRVO = objectMapper.convertValue(restResponse.getData(), IniPayCancelTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 결제 취소 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 결제 취소 오류 : ", e);
            LOG.error("이니시스 결제 취소 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return iniPayCancelTransRVO;
    }

    /*환불 관련 추가 2019-11-26*/
    @Override
    public IniPayCancelTransRVO cancelRefundResultTrans(IniPayCancelTransSVO iniPayCancelTransSVO) throws RestException {
        IniPayCancelTransRVO iniPayCancelTransRVO = null;

        try {
            RestResponse<IniPayCancelTransRVO> restResponse = (RestResponse<IniPayCancelTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inipay/cancelRefundResultTrans", iniPayCancelTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                iniPayCancelTransRVO = objectMapper.convertValue(restResponse.getData(), IniPayCancelTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 결제 취소 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 결제 취소 오류 : ", e);
            LOG.error("이니시스 결제 취소 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return iniPayCancelTransRVO;
    }

    /*환불 관련 추가 2019-11-26*/
    @Override
    public IniPayCancelTransRVO cancelHppRefundResultTrans(IniPayCancelTransSVO iniPayCancelTransSVO) throws RestException {
        IniPayCancelTransRVO iniPayCancelTransRVO = null;

        try {
            RestResponse<IniPayCancelTransRVO> restResponse = (RestResponse<IniPayCancelTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/inipay/cancelHppRefundResultTrans", iniPayCancelTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                iniPayCancelTransRVO = objectMapper.convertValue(restResponse.getData(), IniPayCancelTransRVO.class);
                //TODO 로그 데이타 저장
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "이니시스 결제 취소 통신 에러");
            }
        } catch (Exception e) {
            orderLog.error("이니시스 결제 취소 오류 : ", e);
            LOG.error("이니시스 결제 취소 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return iniPayCancelTransRVO;
    }
}
