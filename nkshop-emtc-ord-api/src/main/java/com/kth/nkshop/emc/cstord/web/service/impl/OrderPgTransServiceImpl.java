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
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.cstord.web.service.OrderPgTransService;
import com.kth.nkshop.emc.cstord.web.service.OrderSheetService;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayPaymentSVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransRVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayTransSVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.inicis.InicisCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.inicis.InicisCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.inicis.ec.InicisTransECSVO;
import com.kth.nkshop.emtc.domain.ord.inicis.mc.InicisTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.IniPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.inipay.IniPayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.ec.IniPayTransECSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.mc.IniPayTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.*;
import com.kth.nkshop.emtc.domain.ord.kiccpay.cert.*;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderProductSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayBankTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayCardTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayCellphoneTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayVbankTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayBankTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayCardTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayCellphoneTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayVbankTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayPaymentsApprovalSVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import javax.servlet.http.HttpServletRequest;
import java.util.Objects;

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
@Service("OrdOrderPgTransServiceImpl")
public class OrderPgTransServiceImpl implements OrderPgTransService {
    private static final Logger LOG = LoggerFactory.getLogger(OrderPgTransServiceImpl.class);
    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private OrderSheetService orderSheetService;

    @Override
    public OrderMasterSVO onlyPointPay(PayTransVO payTransVO) throws RestException {
        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/onlyPointPay", payTransVO, RestResponse.class, getOriginHeader())).getBody();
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
        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/iniPayECResultTrans", iniPayTransECSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public OrderMasterSVO iniPayMCResultTrans(IniPayTransMCSVO iniPayTransMCSVO, Boolean isLogin) throws RestException {
        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/iniPayMCResultTrans", iniPayTransMCSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public RestResponse<IniPayCancelTransRVO> iniPayCancelResultTrans(IniPayCancelTransSVO iniPayCancelTransSVO) throws RestException {
        RestResponse<IniPayCancelTransRVO> iniPayTransRVO = null;

        try {
            iniPayTransRVO = ((ResponseEntity<RestResponse<IniPayCancelTransRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/sample/pg/iniPayCancelResultTrans", iniPayCancelTransSVO, RestResponse.class, getOriginHeader())).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return iniPayTransRVO;
    }


    @Override
    public OrderMasterSVO inicisECResultTrans(InicisTransECSVO inicisTransECSVO, Boolean isLogin) throws RestException {
        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/inicisECResultTrans", inicisTransECSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public OrderMasterSVO inicisMCResultTrans(InicisTransMCSVO inicisTransMCSVO, Boolean isLogin) throws RestException {
        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/inicisMCResultTrans", inicisTransMCSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public RestResponse<InicisCancelTransRVO> inicisCancelResultTrans(InicisCancelTransSVO inicisCancelTransSVO) throws RestException {
        RestResponse<InicisCancelTransRVO> inicisTransRVO = null;

        try {
            inicisTransRVO = ((ResponseEntity<RestResponse<InicisCancelTransRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/inicisCancelResultTrans", inicisCancelTransSVO, RestResponse.class, getOriginHeader())).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return inicisTransRVO;
    }


    @Override
    public KcpPayPreTransRegRVO kcpPayPreTransReg(KcpPayPreTransRegSVO kcpPayPreTransRegSVO) throws RestException {
        RestResponse<KcpPayPreTransRegRVO> restResponse = null;
        KcpPayPreTransRegRVO kcpPayPreTransRegRVO = null;
        try {
        	restResponse = ((ResponseEntity<RestResponse<KcpPayPreTransRegRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/sample/pg/kcpPayPreTransReg", kcpPayPreTransRegSVO, RestResponse.class, restUtil.getHeaderWithUserAgent())).getBody();

        	if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
        		kcpPayPreTransRegRVO = objectMapper.convertValue(restResponse.getData(), KcpPayPreTransRegRVO.class);
        	}
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                LOG.info("에러 : ",e);
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.info("에러 : ",e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return kcpPayPreTransRegRVO;
    }

    @Override
    public OrderMasterSVO kcpPayResultTrans(KcpPayTransSVO kcpPayTransSVO, Boolean isLogin) throws RestException {
        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO>  orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/kcpPayResultTrans", kcpPayTransSVO, RestResponse.class, getOriginHeader())).getBody();
            if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(orderMaster.getData(), new TypeReference<OrderMasterSVO>() {});
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                LOG.info("KCP 결제 호출 에러 : ",e);
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.info("KCP 결제 호출 에러 : ",e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return rvo;
    }

    @Override
    public RestResponse<KcpPayCardTransRVO> kcpPayCardResultTrans(KcpPayTransSVO kcpPayTransSVO) throws RestException {
        RestResponse<KcpPayCardTransRVO> kcpPayCardTransRVO = null;

        try {
            kcpPayCardTransRVO = ((ResponseEntity<RestResponse<KcpPayCardTransRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/sample/pg/kcpPayCardResultTrans", kcpPayTransSVO, RestResponse.class, getOriginHeader())).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return kcpPayCardTransRVO;
    }

    @Override
    public RestResponse<KcpPayBankTransRVO> kcpPayBankResultTrans(KcpPayTransSVO kcpPayTransSVO) throws RestException {
        RestResponse<KcpPayBankTransRVO> kcpPayBankTransRVO = null;

        try {
            kcpPayBankTransRVO = ((ResponseEntity<RestResponse<KcpPayBankTransRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/sample/pg/kcpPayBankResultTrans", kcpPayTransSVO, RestResponse.class, getOriginHeader())).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return kcpPayBankTransRVO;
    }

    @Override
    public RestResponse<KcpPayVbankTransRVO> kcpPayVbankResultTrans(KcpPayTransSVO kcpPayTransSVO) throws RestException {
        RestResponse<KcpPayVbankTransRVO> kcpPayVbankTransRVO = null;

        try {
            kcpPayVbankTransRVO = ((ResponseEntity<RestResponse<KcpPayVbankTransRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/sample/pg/kcpPayVbankResultTrans", kcpPayTransSVO, RestResponse.class, getOriginHeader())).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return kcpPayVbankTransRVO;
    }

    @Override
    public OrderMasterSVO kcpPayCellphoneResultTrans(KcpPayTransSVO kcpPayTransSVO) throws RestException {
        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO>  orderMaster  = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/sample/pg/kcpPayCellphoneResultTrans", kcpPayTransSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public OrderMasterSVO smilePayCardResultTrans(SmilePayCardTransECSVO smilePayCardTransECSVO, Boolean isLogin) throws RestException {
        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO>  orderMaster  = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/smilePayEcCardResultTrans", smilePayCardTransECSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public OrderMasterSVO smilePayBankResultTrans(SmilePayBankTransECSVO smilePayBankTransECSVO, Boolean isLogin) throws RestException {
        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO>  orderMaster  = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/smilePayEcBankResultTrans", smilePayBankTransECSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public OrderMasterSVO smilePayVbankResultTrans(SmilePayVbankTransECSVO smilePayVbankTransECSVO, Boolean isLogin) throws RestException {
        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO>  orderMaster  = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/smilePayEcVbankResultTrans", smilePayVbankTransECSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public OrderMasterSVO smilePayCellphoneResultTrans(SmilePayCellphoneTransECSVO smilePayCellphoneTransECSVO, Boolean isLogin) throws RestException {
        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO>  orderMaster  = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/smilePayEcCellphoneResultTrans", smilePayCellphoneTransECSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public OrderMasterSVO smilePayCardMcResultTrans(SmilePayCardTransMCSVO smilePayCardTransMCSVO, Boolean isLogin) throws RestException {
        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO>  orderMaster  = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/smilePayMcCardResultTrans", smilePayCardTransMCSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public OrderMasterSVO smilePayBankMcResultTrans(SmilePayBankTransMCSVO smilePayBankTransMCSVO, Boolean isLogin) throws RestException {
        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO>  orderMaster  = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/smilePayMcBankResultTrans", smilePayBankTransMCSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public OrderMasterSVO smilePayVbankMcResultTrans(SmilePayVbankTransMCSVO smilePayMcVbankTransSVO, Boolean isLogin) throws RestException {
        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO>  orderMaster  = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/smilePayMcVbankResultTrans", smilePayMcVbankTransSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public OrderMasterSVO smilePayCellphoneMcResultTrans(SmilePayCellphoneTransMCSVO smilePayCellphoneTransMCSVO, Boolean isLogin) throws RestException {

        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO>  orderMaster  = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/smilePayMcCellphoneResultTrans", smilePayCellphoneTransMCSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public OrderMasterSVO orderConsulting(PayTransVO payTransVO, Boolean isLogin) throws RestException {

        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/orderConsulting", payTransVO, RestResponse.class, getOriginHeader())).getBody();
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
    public OrderMasterSVO naverPayReturnTrans(NaverPayTransSVO naverPayTransSVO, Boolean isLogin) throws RestException {

    	OrderMasterSVO rvo = null;

    	try {
    		RestResponse<OrderMasterSVO>  orderMaster  = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/naverPayReturnTrans", naverPayTransSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public OrderMasterSVO alphaPayResultTrans(AlphaPayTransSVO alphaPayTransSVO, Boolean isLogin) throws RestException {

    	OrderMasterSVO rvo = null;

    	try {
    		RestResponse<OrderMasterSVO>  orderMaster  = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/alphaPayResultTrans", alphaPayTransSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public OrderMasterSVO brandPayResultTrans(AlphaPayPaymentSVO svo, Boolean isLogin) throws RestException {
        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/brandPayResultTrans", svo, RestResponse.class, getOriginHeader())).getBody();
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
    public AlphaPayTransRVO getAlphaPayReqAuthInfo(AlphaPayTransSVO svo) throws RestException {

    	AlphaPayTransRVO rvo = null;

    	try {
    		RestResponse<AlphaPayTransRVO>  orderMaster  = ((ResponseEntity<RestResponse<AlphaPayTransRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/getAlphaPayReqAuthInfo", svo, RestResponse.class, getOriginHeader())).getBody();
    		if (HttpStatus.OK.toString().equals(orderMaster.getResultCode())) {
    			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    			rvo = objectMapper.convertValue(orderMaster.getData(), new TypeReference<AlphaPayTransRVO>() {});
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
    public OrderMasterSVO appCardPayReturnTrans(AppCardPayTransSVO appCardPayTransSVO) throws RestException {

    	OrderMasterSVO rvo = null;

    	try {
    		RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/appCardPayReturnTrans", appCardPayTransSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public OrderMasterSVO kiccPayECResultTrans(Object object, Boolean isLogin, String pathVariable) throws RestException {
        OrderMasterSVO rvo = null;
        try {
            RestResponse<OrderMasterSVO> orderMaster =
                    ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil
                            .sendPOSTRestFul(ordApiUrl + "/orderPay/pg/kiccPayECResultTrans/"+pathVariable, object, RestResponse.class, getOriginHeader())).getBody();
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
        LOG.info("KICCMCORDPAY REQUEST PARAM: {}",object);
        try {
            RestResponse<OrderMasterSVO> orderMaster =
                    ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(
                                ordApiUrl + "/orderPay/pg/kiccPayMCResultTrans/" + pathVariable
                                , object, RestResponse.class, getOriginHeader())
                    ).getBody();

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
    public KiccCertEcRVO getKiccEcCertRVO(HttpServletRequest request, String payType)throws RestException{
        // PayType 별 Parameter Mapping
        KiccCertEcRVO vo = null;
        if(payType.equalsIgnoreCase(KiccConstants.PAY_PG_KICC_CARD_TYPE)) vo = (KiccCertEcRVO)OrderUtil.getParamVOInstance(request, KiccCardEcCertRVO.class);//PG 에서 보낸 파라미터 세팅
        else if(KiccConstants.PAY_PG_KICC_KAKA_TYPE.equalsIgnoreCase(payType)) vo = (KiccCertEcRVO)OrderUtil.getParamVOInstance(request, KiccKkoPayEcCertRVO.class);
        else if(KiccConstants.PAY_PG_KICC_SAM_TYPE.equalsIgnoreCase(payType)) vo = (KiccCertEcRVO)OrderUtil.getParamVOInstance(request, KiccSamPayEcCertRVO.class);
        else if(KiccConstants.PAY_PG_KICC_PAYCO_TYPE.equalsIgnoreCase(payType)) vo = (KiccCertEcRVO)OrderUtil.getParamVOInstance(request, KiccPcoPayEcCertRVO.class);
        else if(KiccConstants.PAY_PG_KICC_CELLPH_TYPE.equalsIgnoreCase(payType)) vo = (KiccCertEcRVO)OrderUtil.getParamVOInstance(request, KiccCommonCertEcRVO.class);
        else if(KiccConstants.PAY_PG_KICC_BANK_TYPE.equalsIgnoreCase(payType)) vo = (KiccCertEcRVO)OrderUtil.getParamVOInstance(request, KiccAcntEcRVO.class);
        else if(KiccConstants.PAY_PG_KICC_VITUAL_TYPE.equalsIgnoreCase(payType)) vo = (KiccCertEcRVO)OrderUtil.getParamVOInstance(request, KiccCommonCertEcRVO.class);

        // Mapping 안될경우 예외 처리
        if(Objects.isNull(vo)) throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
        /* TODO 웹에서 처리 */
        //this.checkKiccEcResCd(vo);

        return vo;
    }

    private void checkKiccEcResCd(KiccCertEcRVO param) throws RestException{
        String resCode = StringUtils.defaultString(Objects.isNull(param.getEpResCd()) ? param.getResCd():param.getEpResCd(),"");
        String msg = StringUtils.defaultString(Objects.isNull(param.getEpResMsg()) ? param.getResMsg():param.getEpResMsg(),"");
        if(!PgConstants.PAY_PG_EC_INICIS_SUCCESS.equalsIgnoreCase(resCode)){
            LOG.info("KICC 결제 인증 에러 : {}  KiccCertEcRVO : {}",msg, param);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, msg);
        }
    }


    @Override
    public KiccCertMcRVO getKiccMcCertRVO(HttpServletRequest request, String payType) throws RestException{
        KiccCertMcRVO vo = null;

        if (payType.equalsIgnoreCase(KiccConstants.PAY_PG_KICC_CARD_TYPE))        // 카드
            vo = (KiccCertMcRVO) OrderUtil.getParamVOInstance(request, KiccCardMcCertRVO.class);
        else if (KiccConstants.PAY_PG_KICC_KAKA_TYPE.equalsIgnoreCase(payType)){  // 카카오 페이
            vo = (KiccCertMcRVO) OrderUtil.getParamVOInstance(request, KiccKkoPayMcCertRVO.class);
        }
        else if (KiccConstants.PAY_PG_KICC_SAM_TYPE.equalsIgnoreCase(payType)){   // 삼성페이
            vo = (KiccCertMcRVO) OrderUtil.getParamVOInstance(request, KiccSamPayMcCertRVO.class);
        }
        else if (KiccConstants.PAY_PG_KICC_PAYCO_TYPE.equalsIgnoreCase(payType)){ // 페이코
            vo = (KiccCertMcRVO) OrderUtil.getParamVOInstance(request, KiccPcoPayMcCertRVO.class);
        }
        else if (KiccConstants.PAY_PG_KICC_CELLPH_TYPE.equalsIgnoreCase(payType)){ // 휴대폰결제
            vo = (KiccCertMcRVO) OrderUtil.getParamVOInstance(request, KiccCommonCertMcRVO.class);
        }
        else if (KiccConstants.PAY_PG_KICC_BANK_TYPE.equalsIgnoreCase(payType)){   // 케이 뱅크
            vo = (KiccCertMcRVO) OrderUtil.getParamVOInstance(request, KiccAcntMcRVO.class);
        }
        else if (KiccConstants.PAY_PG_KICC_VITUAL_TYPE.equalsIgnoreCase(payType)){  // 가상계좌 결제(무통장입금)
            vo = (KiccCertMcRVO) OrderUtil.getParamVOInstance(request, KiccCommonCertMcRVO.class);
        }

        // Mapping 안될경우 예외 처리
        if (Objects.isNull(vo)){
            throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
        }
        /* TODO Web에서 코드 예외처리로 임시주석, 추후 정상 작동하면 코드 삭제 예정 */
        //this.checkKiccMcResCd(vo);

        return vo;
    }

    private void checkKiccMcResCd(KiccCertMcRVO param) throws RestException {
        String resCode = StringUtils.defaultString(Objects.isNull(param.getSpResCd()) ? param.getResCd():param.getSpResCd(),"");
        String msg = StringUtils.defaultString(Objects.isNull(param.getSpResMsg()) ? param.getResMsg():param.getSpResMsg(),"");
        if(!PgConstants.PAY_PG_EC_INICIS_SUCCESS.equalsIgnoreCase(resCode)){
            LOG.info("KICC 결제 인증 에러 : {}  KiccCertMcRVO : {}",msg, param);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, msg);
        }
    }


    @Override
    public String getDspPrdtNm(OrderMasterSVO param) {
        // KSHOPSR-479 상품 단품 코드+검색어 추가
        String untPrdIds = "";
        for(OrderDeliverySVO deliverySVO: param.getOrderDeliveryList()) {
            for(OrderProductSVO prdSVO: deliverySVO.getOrderProductList()) {
                if(prdSVO.getOrdQty() > 0) {
                    for(int i = 0; i < prdSVO.getOrdQty(); i++) {
                        String srwrVal = StringUtil.defaultString(prdSVO.getSrwrVal(), "");
                        if(!"".equals(srwrVal))srwrVal = srwrVal.replaceAll(",", " ");
                        if("".equals(untPrdIds)) {
                            untPrdIds = ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                        } else {
                            untPrdIds = untPrdIds +","+ ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                        }
                    }
                }
            }
        }
        return untPrdIds;
    }

    @Override
    public OrderMasterSVO tossPayResultTrans(TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO) throws RestException {
        OrderMasterSVO rvo = null;
        try {
            RestResponse<OrderMasterSVO>  orderMaster  = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/tossPayResultTrans", tossPayPaymentsApprovalSVO, RestResponse.class, getOriginHeader())).getBody();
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
    public String getTempOrderId(String ordId) throws RestException {
        String tempOrderId = null;
        AlphaPayTransRVO rvo = null;
        try {
            TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO = new TossPayPaymentsApprovalSVO();
            tossPayPaymentsApprovalSVO.setOrdId(ordId);
            RestResponse<AlphaPayTransRVO>  alphaPayTransRVO  = ((ResponseEntity<RestResponse<AlphaPayTransRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/pg/getTempOderId", tossPayPaymentsApprovalSVO, RestResponse.class, getOriginHeader())).getBody();
            if (HttpStatus.OK.toString().equals(alphaPayTransRVO.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                rvo = objectMapper.convertValue(alphaPayTransRVO.getData(), new TypeReference<AlphaPayTransRVO>() {});
                tempOrderId = rvo.getTmpOrdSeq();
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return tempOrderId;
    }
}
