package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.OrderPgRestException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.service.KiccPayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.kiccpay.*;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.approve.KiccCommonAprvTransRVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.approve.KiccCommonAprvTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.cert.KiccCommonRegTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.cert.KiccCommonCertEcRVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class KiccPayServiceImpl implements KiccPayService {

    @Autowired
    private RestUtil restUtil;
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final Logger LOG = LoggerFactory.getLogger(KiccPayServiceImpl.class);

    @Override
    public KiccAprvTransRVO cardResultTrans(KiccCardTransSVO kiccCardTransSVO) throws RestException{
        KiccAprvTransRVO kiccAprvTransRVO = null;

        try {
            RestResponse<KiccAprvTransRVO> restResponse = (RestResponse<KiccAprvTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/kiccpay/cardResultTrans", kiccCardTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                kiccAprvTransRVO = objectMapper.convertValue(restResponse.getData(), KiccAprvTransRVO.class);
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "KICC 카드 결제 승인 통신 에러");
            }
        } catch (OrderPgRestException e ){
            LOG.error("KICC 카드 결제 승인 통신 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        catch (Exception e) {
            LOG.error("KICC 카드 결제 승인 통신 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return kiccAprvTransRVO;
    }

    @Override
    public KiccCommonCertEcRVO commonRegResultTrans(KiccCommonRegTransSVO kiccCommonRegTransSVO)  throws RestException {

        KiccCommonCertEcRVO kiccCommonCertEcRVO = null;
        try {
            RestResponse<KiccCommonCertEcRVO> restResponse = (RestResponse<KiccCommonCertEcRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/kiccpay/commonRegResultTrans", kiccCommonRegTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                kiccCommonCertEcRVO = objectMapper.convertValue(restResponse.getData(), KiccCommonCertEcRVO.class);
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "KICC 통합결제 인증 에러");
            }
        } catch (OrderPgRestException e) {
            LOG.error("KICC 통합결제 인증 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (Exception e) {
            LOG.error("KICC 통합결제 인증 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return kiccCommonCertEcRVO;
    }

    @Override
    public KiccAprvTransRVO sPayResultTrans(KiccSPayTransSVO kiccSPayTransSVO)  throws RestException {
        KiccAprvTransRVO kiccAprvTransRVO = null;

        try {
            RestResponse<KiccAprvTransRVO> restResponse = (RestResponse<KiccAprvTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/kiccpay/sPayResultTrans", kiccSPayTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                kiccAprvTransRVO = objectMapper.convertValue(restResponse.getData(), KiccAprvTransRVO.class);
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "KICC 카카오페이* 페이코 승인 통신 에러");
            }
        } catch (OrderPgRestException e) {
            LOG.error("KICC 카카오페이* 페이코 승인 통신 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }catch (Exception e) {
            LOG.error("KICC 카카오페이* 페이코 승인 통신 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return kiccAprvTransRVO;
    }

    @Override
    public KiccCommonAprvTransRVO mobResultTrans(KiccCommonAprvTransSVO kiccCommonAprvTransSVO)  throws RestException{
        KiccCommonAprvTransRVO kiccCommonAprvTransRVO = null;

        try {
            RestResponse<KiccCommonAprvTransRVO> restResponse = (RestResponse<KiccCommonAprvTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/kiccpay/mobResultTrans", kiccCommonAprvTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                kiccCommonAprvTransRVO = objectMapper.convertValue(restResponse.getData(), KiccCommonAprvTransRVO.class);
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "KICC 모바일 간편 승인 통신 에러");
            }
        } catch (OrderPgRestException e) {
            LOG.error("KICC 모바일 간편 승인 통신 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (Exception e) {
            LOG.error("KICC 모바일 간편 승인 통신 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return kiccCommonAprvTransRVO;
    }
    @Override
    public KiccAprvTransRVO acntResultTrans(KiccAcntTransSVO kiccAcntTransSVO)  throws RestException{
        KiccAprvTransRVO kiccAprvTransRVO = null;

        try {
            RestResponse<KiccAprvTransRVO> restResponse = (RestResponse<KiccAprvTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/kiccpay/acntResultTrans", kiccAcntTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                kiccAprvTransRVO = objectMapper.convertValue(restResponse.getData(), KiccAprvTransRVO.class);
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "KICC 계좌이체 승인 통신 에러");
            }
        } catch (OrderPgRestException e) {
            LOG.error("KICC 계좌이체 승인 통신 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (Exception e) {
            LOG.error("KICC 계좌이체 승인 통신 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return kiccAprvTransRVO;
    }

    @Override
    public KiccCommonAprvTransRVO vAcctResultTrans(KiccCommonAprvTransSVO kiccCommonAprvTransSVO) throws RestException {
        KiccCommonAprvTransRVO kiccCommonAprvTransRVO = null;

        try {
            RestResponse<KiccCommonAprvTransRVO> restResponse = (RestResponse<KiccCommonAprvTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/kiccpay/vAcctResultTrans", kiccCommonAprvTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                kiccCommonAprvTransRVO = objectMapper.convertValue(restResponse.getData(), KiccCommonAprvTransRVO.class);
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "KICC 가상계좌 승인 통신 에러");
            }
        } catch (OrderPgRestException e) {
            LOG.error("KICC 가상계좌 승인 통신 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (Exception e) {
            LOG.error("KICC 가상계좌 승인 통신 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return kiccCommonAprvTransRVO;
    }

    @Override
    public KiccChangeTransRVO changeResultTrans(KiccChangeTransSVO kiccChangeTransSVO)  throws RestException{
        KiccChangeTransRVO kiccChangeTransRVO = null;

        try {
            RestResponse<KiccChangeTransRVO> restResponse = (RestResponse<KiccChangeTransRVO>)  restUtil.sendPOSTRestFul(gatewayUrl + "/order/kiccpay/changeResultTrans", kiccChangeTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                kiccChangeTransRVO = objectMapper.convertValue(restResponse.getData(), KiccChangeTransRVO.class);
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "KICC 취소 에러");
            }
        } catch (OrderPgRestException e) {
            LOG.error("KICC 취소 통신 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (Exception e) {
            LOG.error("KICC 취소 통신 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return kiccChangeTransRVO;
    }
}
