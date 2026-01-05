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

import com.kth.nkshop.emtc.cstord.api.dao.maindb.TempOrderMapper;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.OrderChangePgTransService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.approve.KiccCommonAprvTransSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayVbankTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayVbankTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayPaymentsApprovalSVO;

import java.util.Collections;
import java.util.Map;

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
@Service("OrdOrderChangePgTransServiceImpl")
public class OrderChangePgTransServiceImpl implements OrderChangePgTransService {
    private static final Logger LOG = LoggerFactory.getLogger(OrderChangePgTransServiceImpl.class);
    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private TempOrderMapper tempOrderMapper;

    @Override
    public OrderMasterSVO tossPayResultTrans(TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO) throws RestException {
        OrderMasterSVO rvo = null;
        try {
            RestResponse<OrderMasterSVO>  orderMaster  = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayChange/pg/tossPayResultTrans", tossPayPaymentsApprovalSVO, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 헤더 적용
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
            RestResponse<OrderMasterSVO>  orderMaster  = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayChange/pg/smilePayEcVbankResultTrans", smilePayVbankTransECSVO, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 헤더 적용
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
    public OrderMasterSVO smilePayVbankMcResultTrans(SmilePayVbankTransMCSVO smilePayVbankTransMCSVO, Boolean isLogin) throws RestException {
        OrderMasterSVO rvo = null;

        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayChange/pg/smilePayMcVbankResultTrans", smilePayVbankTransMCSVO, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 헤더 적용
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
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayChange/pg/kiccPayECResultTrans/"+pathVariable, object, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 헤더 적용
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
    public OrderMasterSVO kiccPayMCResultTrans(KiccCommonAprvTransSVO kiccCommonAprvTransSVO, Boolean isLogin, String pathVariable) throws RestException {
        OrderMasterSVO rvo = null;
        try {
            RestResponse<OrderMasterSVO> orderMaster = ((ResponseEntity<RestResponse<OrderMasterSVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPayChange/pg/kiccPayMCResultTrans/" + pathVariable, kiccCommonAprvTransSVO, RestResponse.class, getOriginHeader())).getBody(); // 250915 emtc.cstord.api SessionUtil 사용으로 헤더 적용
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
    public MypageOrderRVO selectTmpOrdSeq(String ordId) throws RestException {
        return tempOrderMapper.selectTmpOrdSeq(ordId);
    }

    @Override
    public MypageOrderRVO selectWpayLinkCnn(String tmpOrdId) throws RestException {
        return tempOrderMapper.selectTmpOrdSeq(tmpOrdId);
    }
}
