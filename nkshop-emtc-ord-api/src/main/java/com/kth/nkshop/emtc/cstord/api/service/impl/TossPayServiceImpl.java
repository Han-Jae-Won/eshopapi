package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.OrderPgRestException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.PgConstants;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.PgMidInfoMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.TempOrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.TossPayService;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayPaymentSVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.TossAccountCheckRVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.TossPayPaymentsRVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossAccountCheckSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayCancelsSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayCreatePaymentSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayPaymentsApprovalSVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TossPayServiceImpl implements TossPayService {
    @Autowired
    private RestUtil restUtil;
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    @Autowired
    private PgMidInfoMapper pgMidInfoMapper;
    @Autowired
    private TempOrderMapper tempOrderMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final Logger LOG = LoggerFactory.getLogger(TossPayServiceImpl.class);
    @Override
    public TossPayPaymentsRVO createPayment(TossPayCreatePaymentSVO tossPayCreatePaymentSVO) throws RestException {
        TossPayPaymentsRVO tossPayPaymentsRVO = null;
        try {
            RestResponse<TossPayPaymentsRVO> restResponse = (RestResponse<TossPayPaymentsRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/tossPay/createTossPay", tossPayCreatePaymentSVO, RestResponse.class, restUtil.getHeader()).getBody();

            tossPayPaymentsRVO = objectMapper.convertValue(restResponse.getData(), TossPayPaymentsRVO.class);
            if(StringUtils.isEmpty(tossPayPaymentsRVO.getCode()))
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "Toss 페이 결제 생성 에러");
        } catch (OrderPgRestException e) {
            LOG.error("Toss 페이 결제 생성 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (Exception e) {
            LOG.error("Toss 페이 결제 생성 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return tossPayPaymentsRVO;
    }

    @Override
    public TossPayPaymentsApprovalSVO getMerchanData(TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO) throws RestException {
        try {
            AlphaPayTransRVO merchantVo = tempOrderMapper.selectAlphaPayReqAuthByOrdId(tossPayPaymentsApprovalSVO.getOrdId());

            LOG.debug("####  merchantVo : {} ", merchantVo.getWpayLinkCnn());

            Map<String, String> merchantData = Optional.ofNullable(OrderUtil.getMerchantDataEncrypt(merchantVo.getWpayLinkCnn())).orElse(new HashMap<>());
            List<String> nullKeys =  merchantData.keySet().stream().filter(key -> "null".equals(merchantData.get(key))|| Objects.isNull(merchantData.get(key))).collect(Collectors.toList());
            nullKeys.forEach( key -> merchantData.remove(key));
            OrderUtil.setMerchantData(merchantData, tossPayPaymentsApprovalSVO);
        } catch (NullPointerException e) {
            LOG.error("Toss 페이 결제 승인 전 주문 데이터 이동 중 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (Exception e) {
            LOG.error("Toss 페이 결제 승인 전 주문 데이터 이동 중 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return tossPayPaymentsApprovalSVO;
    }

    @Override
    public AlphaPayPaymentSVO getMerchanData(AlphaPayPaymentSVO alphaPayPaymentSVO) throws RestException {
        try {
            AlphaPayTransRVO merchantVo = tempOrderMapper.selectAlphaPayReqAuthByOrdId(alphaPayPaymentSVO.getOrderId());

            LOG.debug("####  merchantVo : {} ", merchantVo.getWpayLinkCnn());

            Map<String, String> merchantData = Optional.ofNullable(OrderUtil.getMerchantDataEncrypt(merchantVo.getWpayLinkCnn())).orElse(new HashMap<>());
            List<String> nullKeys =  merchantData.keySet().stream().filter(key -> "null".equals(merchantData.get(key))|| Objects.isNull(merchantData.get(key))).collect(Collectors.toList());
            nullKeys.forEach( key -> merchantData.remove(key));
            OrderUtil.setMerchantData(merchantData, alphaPayPaymentSVO);
        } catch (NullPointerException e) {
            LOG.error("Toss 페이 결제 승인 전 주문 데이터 이동 중 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (Exception e) {
            LOG.error("Toss 페이 결제 승인 전 주문 데이터 이동 중 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return alphaPayPaymentSVO;
    }

    @Override
    public TossPayPaymentsRVO tossPayResultTrans(TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO) throws RestException {
        /* toss shop 키를 조회*/
        MypageOrderPayRVO pay = new MypageOrderPayRVO();
        pay.setPgCoId(tossPayPaymentsApprovalSVO.getPgCoId());
        pay.setMid(tossPayPaymentsApprovalSVO.getMid());
        String tossShopKey = pgMidInfoMapper.selectShopKey(pay);
        String[] tossShopKeyArr = tossShopKey.split(":");
        String secretKey = tossShopKeyArr[1] + ":";
        TossPayPaymentsRVO tossPayPaymentsRVO = null;
        tossPayPaymentsApprovalSVO.setSecretKey("Basic " + Base64.getEncoder().encodeToString(secretKey.getBytes()));
        try {
            RestResponse<TossPayPaymentsRVO> restResponse = (RestResponse<TossPayPaymentsRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/tossPay/paymentsApproval", tossPayPaymentsApprovalSVO, RestResponse.class, restUtil.getHeader()).getBody();
            tossPayPaymentsRVO = objectMapper.convertValue(restResponse.getData(), TossPayPaymentsRVO.class);
            if(StringUtils.isEmpty(tossPayPaymentsRVO.getCode()))
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "Toss 페이 결제 승인 에러");
        } catch (OrderPgRestException e) {
            LOG.error("Toss 페이 결제 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (Exception e) {
            LOG.error("Toss 페이 결제 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return tossPayPaymentsRVO;
    }

    @Override
    public TossAccountCheckRVO tossAccountCheck(TossAccountCheckSVO tossAccountCheckSVO) throws RestException {
        TossAccountCheckRVO tossAccountCheckRVO = null;
        try {
            RestResponse<TossAccountCheckRVO> restResponse = (RestResponse<TossAccountCheckRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/tossPay/accountCheck", tossAccountCheckSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                tossAccountCheckRVO = objectMapper.convertValue(restResponse.getData(), TossAccountCheckRVO.class);
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "Toss 계좌실명인증 확인 에러");
            }
        } catch (OrderPgRestException e) {
            LOG.error("Toss 계좌실명인증 확인 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (Exception e) {
            LOG.error("Toss 계좌실명인증 확인 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return tossAccountCheckRVO;
    }

    @Override
    public TossPayPaymentsRVO cancelPayment(TossPayCancelsSVO tossPayCancelsSVO) throws RestException {
        TossPayPaymentsRVO tossPayPaymentsRVO = null;
        try {
            RestResponse<TossPayPaymentsRVO> restResponse = (RestResponse<TossPayPaymentsRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/tossPay/cancelPayment", tossPayCancelsSVO, RestResponse.class, restUtil.getHeader()).getBody();
            tossPayPaymentsRVO = objectMapper.convertValue(restResponse.getData(), TossPayPaymentsRVO.class);
            if(StringUtils.isEmpty(tossPayPaymentsRVO.getCode()))
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "Toss 페이 결제 취소 에러");
        } catch (OrderPgRestException e) {
            LOG.error("Toss 페이 결제 취소 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (Exception e) {
            LOG.error("Toss 페이 결제 취소 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return tossPayPaymentsRVO;
    }

    @Override
    public AlphaPayTransRVO getTempOrderId(TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO) throws RestException {
        AlphaPayTransRVO alphaPayTransRVO = null;
        try {
            alphaPayTransRVO = tempOrderMapper.selectAlphaPayReqAuthByOrdId(tossPayPaymentsApprovalSVO.getOrdId());
        } catch (Exception e) {
            LOG.error("임시 주문 번호 조회 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return alphaPayTransRVO;
    }


}
