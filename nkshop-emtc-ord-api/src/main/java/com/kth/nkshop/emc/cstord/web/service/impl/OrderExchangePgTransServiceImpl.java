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
package com.kth.nkshop.emc.cstord.web.service.impl;

import static com.kth.nkshop.emc.cstord.web.util.ServletUtil.getOriginHeader;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.OrderExchangePgTransService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.inipay.ec.IniPayTransECSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.mc.IniPayTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayBankTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayCardTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayCellphoneTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayVbankTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayBankTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayCardTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayCellphoneTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayVbankTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayPaymentsApprovalSVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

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
 * 2019.01.08    yhmoon76        최초작성
 *      </pre>
 * @since 2019.01.08
 */
@Service("OrdOrderExchangePgTransServiceImpl")
public class OrderExchangePgTransServiceImpl implements OrderExchangePgTransService {
    private static final Logger LOG = LoggerFactory.getLogger(OrderExchangePgTransServiceImpl.class);
    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public OrderMasterSVO setOrderExchange(PayTransVO payTransVO) throws RestException {

        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayExchange/pg/setOrderExchange", payTransVO, RestResponse.class, getOriginHeader())).getBody(); //250916 emtc.cstord.api SessionUtil 사용으로 getOriginHeader 적용
            if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(orderMaster.getData(), new TypeReference<OrderMasterSVO>() {});
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return rvo;
    }

    @Override
    public OrderMasterSVO iniPayECResultTrans(IniPayTransECSVO iniPayTransECSVO, Boolean isLogin) throws RestException {

        orderValidation(iniPayTransECSVO, isLogin);

        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayExchange/pg/iniPayECResultTrans", iniPayTransECSVO, RestResponse.class, getOriginHeader())).getBody(); //250916 emtc.cstord.api SessionUtil 사용으로 getOriginHeader 적용
            if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(orderMaster.getData(), new TypeReference<OrderMasterSVO>() {
                });
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return rvo;
    }

    @Override
    public OrderMasterSVO iniPayMCResultTrans(IniPayTransMCSVO iniPayTransMCSVO, Boolean isLogin) throws RestException {
        orderValidation(iniPayTransMCSVO, isLogin);

        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayExchange/pg/iniPayMCResultTrans", iniPayTransMCSVO, RestResponse.class, getOriginHeader())).getBody(); //250916 emtc.cstord.api SessionUtil 사용으로 getOriginHeader 적용
            if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(orderMaster.getData(), new TypeReference<OrderMasterSVO>() {
                });
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return rvo;
    }

    @Override
    public OrderMasterSVO kcpPayResultTrans(KcpPayTransSVO kcpPayTransSVO, Boolean isLogin) throws RestException {
        orderValidation(kcpPayTransSVO, isLogin);

        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayExchange/pg/kcpPayResultTrans", kcpPayTransSVO, RestResponse.class, getOriginHeader())).getBody(); //250916 emtc.cstord.api SessionUtil 사용으로 getOriginHeader 적용
            if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(orderMaster.getData(), new TypeReference<OrderMasterSVO>() {
                });
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                LOG.info("KCP 결제 호출 에러 : ", e);
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.info("KCP 결제 호출 에러 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return rvo;
    }

    @Override
    public OrderMasterSVO smilePayCardResultTrans(SmilePayCardTransECSVO smilePayCardTransECSVO, Boolean isLogin) throws RestException {
        orderValidation(smilePayCardTransECSVO, isLogin);

        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayExchange/pg/smilePayEcCardResultTrans", smilePayCardTransECSVO, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 getOriginHeader 적용
            if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(orderMaster.getData(), new TypeReference<OrderMasterSVO>() {
                });
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return rvo;
    }

    @Override
    public OrderMasterSVO smilePayBankResultTrans(SmilePayBankTransECSVO smilePayBankTransECSVO, Boolean isLogin) throws RestException {
        orderValidation(smilePayBankTransECSVO, isLogin);

        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayExchange/pg/smilePayEcBankResultTrans", smilePayBankTransECSVO, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 getOriginHeader 적용
            if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(orderMaster.getData(), new TypeReference<OrderMasterSVO>() {
                });
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return rvo;
    }

    @Override
    public OrderMasterSVO smilePayVbankResultTrans(SmilePayVbankTransECSVO smilePayVbankTransECSVO, Boolean isLogin) throws RestException {
        orderValidation(smilePayVbankTransECSVO, isLogin);

        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayExchange/pg/smilePayEcVbankResultTrans", smilePayVbankTransECSVO, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 헤더 적용
            if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(orderMaster.getData(), new TypeReference<OrderMasterSVO>() {
                });
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return rvo;
    }

    @Override
    public OrderMasterSVO smilePayCellphoneResultTrans(SmilePayCellphoneTransECSVO smilePayCellphoneTransECSVO, Boolean isLogin) throws RestException {
        orderValidation(smilePayCellphoneTransECSVO, isLogin);

        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayExchange/pg/smilePayEcCellphoneResultTrans", smilePayCellphoneTransECSVO, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 getOriginHeader 적용
            if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(orderMaster.getData(), new TypeReference<OrderMasterSVO>() {
                });
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return rvo;
    }

    @Override
    public OrderMasterSVO smilePayCardMcResultTrans(SmilePayCardTransMCSVO smilePayCardTransMCSVO, Boolean isLogin) throws RestException {
        orderValidation(smilePayCardTransMCSVO, isLogin);

        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayExchange/pg/smilePayMcCardResultTrans", smilePayCardTransMCSVO, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 getOriginHeader 적용
            if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(orderMaster.getData(), new TypeReference<OrderMasterSVO>() {
                });
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return rvo;
    }

    @Override
    public OrderMasterSVO smilePayBankMcResultTrans(SmilePayBankTransMCSVO smilePayBankTransMCSVO, Boolean isLogin) throws RestException {
        orderValidation(smilePayBankTransMCSVO, isLogin);

        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayExchange/pg/smilePayMcBankResultTrans", smilePayBankTransMCSVO, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 getOriginHeader 적용
            if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(orderMaster.getData(), new TypeReference<OrderMasterSVO>() {
                });
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return rvo;
    }

    @Override
    public OrderMasterSVO smilePayVbankMcResultTrans(SmilePayVbankTransMCSVO smilePayMcVbankTransSVO, Boolean isLogin) throws RestException {
        orderValidation(smilePayMcVbankTransSVO, isLogin);

        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayExchange/pg/smilePayMcVbankResultTrans", smilePayMcVbankTransSVO, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 헤더 적용
            if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(orderMaster.getData(), new TypeReference<OrderMasterSVO>() {
                });
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return rvo;
    }

    @Override
    public OrderMasterSVO smilePayCellphoneMcResultTrans(SmilePayCellphoneTransMCSVO smilePayCellphoneTransMCSVO, Boolean isLogin) throws RestException {
        orderValidation(smilePayCellphoneTransMCSVO, isLogin);

        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayExchange/pg/smilePayMcCellphoneResultTrans", smilePayCellphoneTransMCSVO, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 getOriginHeader 적용
            if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(orderMaster.getData(), new TypeReference<OrderMasterSVO>() {
                });
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return rvo;
    }

    @Override
    public OrderMasterSVO kiccPayECResultTrans(Object object, Boolean isLogin, String pathVariable) throws RestException {
        OrderMasterSVO rvo = null;
        try {
            RestResponse<OrderMasterSVO> orderMaster =
                    ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil
                            .sendPOSTRestFul(ordApiUrl + "/orderPayExchange/pg/kiccPayECResultTrans/"+pathVariable, object, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 헤더 적용
            if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(orderMaster.getData(), OrderMasterSVO.class);
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return rvo;
    }

    @Override
    public OrderMasterSVO kiccPayMCResultTrans(Object object, Boolean isLogin, String pathVariable) throws RestException {
        OrderMasterSVO rvo = null;
        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil
                    .sendPOSTRestFul(ordApiUrl + "/orderPayExchange/pg/kiccPayMCResultTrans/" + pathVariable, object, RestResponse.class, getOriginHeader())
            ).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 getOriginHeader 적용

            if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue((orderMaster.getData()), OrderMasterSVO.class);
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return rvo;
    }

    @Override
    public OrderMasterSVO tossPayResultTrans(TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO) throws RestException {
        OrderMasterSVO rvo = null;
        try {
            RestResponse<OrderMasterSVO>  orderMaster  = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayExchange/pg/tossPayResultTrans", tossPayPaymentsApprovalSVO, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 getOriginHeader 적용
            if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(orderMaster.getData(), new TypeReference<OrderMasterSVO>() {});
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return rvo;
    }

    /**
     * 결제 데이타 체크
     *
     * @param payTransVO
     */
    private void orderValidation(PayTransVO payTransVO, Boolean isLogin) throws RestException {
//        OrderSheetSVO orderSheetSVO = new OrderSheetSVO();
//        orderSheetSVO.setTmpOrdSeq(payTransVO.getTmpOrdSeq());
//        OrderUtil.setEcLoginInfo(orderSheetSVO);
//        OrderSheetRVO orderSheet= orderSheetService.getOrderSheet(orderSheetSVO,isLogin);
//        LOG.debug(orderSheet.toString());
    }
}
