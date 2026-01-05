package com.kth.nkshop.emtc.cstord.api.controller;

import java.math.BigDecimal;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.KiccConstants;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.service.KiccPayVoWrapService;
import com.kth.nkshop.emtc.cstord.api.service.impl.OrderPayChangeServiceImpl;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.approve.KiccCommonAprvTransSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayVbankTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayVbankTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayPaymentsApprovalSVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@RequestMapping(value = "/api/orderPayChange")
@Api(value = "/api/orderPayChange", description = "주문서결제")
public class OrderPayChangeController extends DefaultAPIController {

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(OrderPayChangeController.class);

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private OrderPayChangeServiceImpl orderPayChangeService;
    
    @Autowired
    private KiccPayVoWrapService kiccPayVoWrapService;

    
    @ApiOperation(value = "토스 결제 승인 ", notes = "토스 결제변경 및 기존 주문 결제 취소",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/tossPayResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "토스 결제변경 및 기존 주문 결제 취소",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> tossPayResultTrans(@Valid @NotNull @RequestBody TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO) throws RestException {
    	// 결제위변조 체크 PG에서 들어온 가격 셋팅
    	if (tossPayPaymentsApprovalSVO.getAmount().intValue() > 0) {
        	tossPayPaymentsApprovalSVO.setPgTotalOrdAmt(new BigDecimal(tossPayPaymentsApprovalSVO.getAmount().intValue()));
        }
    	
    	OrderMasterSVO rvo = orderPayChangeService.createOrder(tossPayPaymentsApprovalSVO);
        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }
    
    
    @ApiOperation(value = "스마트로 EC 가상계좌 은행명 변경 및 입금기한 연장 후 기존 주문 결제 취소", notes = "스마트로 EC 가상계좌 은행명 변경 및 입금기한 연장 후 기존 주문 결제 취소",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/smilePayEcVbankResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "스마트로 EC 가상계좌 은행명 변경 및 입금기한 연장 후 기존 주문 결제 취소",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> smilePayEcVbankResultTrans(@Valid @NotNull @RequestBody SmilePayVbankTransECSVO smilePayVbankTransECSVO) throws RestException {
    	// 결제위변조 체크 PG에서 들어온 가격 셋팅
    	if (StringUtil.isNotEmpty(smilePayVbankTransECSVO.getAmt())) {
    		smilePayVbankTransECSVO.setPgTotalOrdAmt(new BigDecimal(smilePayVbankTransECSVO.getAmt()));
    	}
    	
        OrderMasterSVO rvo = orderPayChangeService.createOrder(smilePayVbankTransECSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "스마트로 MC 가상계좌 은행명 변경 및 입금기한 연장 후 기존 주문 결제 취소", notes = "스마트로 MC 가상계좌 은행명 변경 및 입금기한 연장 후 기존 주문 결제 취소",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/smilePayMcVbankResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "스마트로 MC 가상계좌 은행명 변경 및 입금기한 연장 후 기존 주문 결제 취소",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> smilePayMcVbankResultTrans(@Valid @NotNull @RequestBody SmilePayVbankTransMCSVO smilePayMcVbankTransSVO) throws RestException {
    	// 결제위변조 체크 PG에서 들어온 가격 셋팅
    	if (StringUtil.isNotEmpty(smilePayMcVbankTransSVO.getAmt())) {
    		smilePayMcVbankTransSVO.setPgTotalOrdAmt(new BigDecimal(smilePayMcVbankTransSVO.getAmt()));
    	}
    	
        OrderMasterSVO rvo = orderPayChangeService.createOrder(smilePayMcVbankTransSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }
    
    @ApiOperation(value = "KICC EC 결제 변경 및 기존 주문 결제 취소", notes = "KICC EC 결제 변경 및 기존 주문 결제 취소",response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/kiccPayECResultTrans/{payType}", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "KICC EC 결제 변경 및 기존 주문 결제 취소",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> KiccPayECResultTrans(@Valid @NotNull @RequestBody KiccCommonAprvTransSVO kiccCommonAprvTransSVO, @PathVariable String payType) throws RestException {
        OrderMasterSVO rvo = null;
        LOG.info("KiccPayECResultTrans param : {}",kiccCommonAprvTransSVO.toString());
        
        if(KiccConstants.PAY_PG_KICC_VITUAL_TYPE.equals(payType)) {
            rvo = orderPayChangeService.createOrder(kiccCommonAprvTransSVO);
        } 

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "KICC MC 결제 변경 및 기존 주문 결제 취소", notes = "KICC MC 결제 변경 및 기존 주문 결제 취소",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/kiccPayMCResultTrans/{payType}", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "KICC MC 결제 변경 및 기존 주문 결제 취소",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> KiccPayMCResultTrans(@Valid @NotNull @RequestBody KiccCommonAprvTransSVO kiccCommonAprvTransSVO, @PathVariable String payType) throws RestException {
        OrderMasterSVO rvo = null;
        LOG.info("kiccPayMCResultTrans param : {}",kiccCommonAprvTransSVO.toString());
        
        if (KiccConstants.PAY_PG_KICC_VITUAL_TYPE.equals(payType) ) {
            rvo = orderPayChangeService.createOrder(kiccCommonAprvTransSVO);
        } 

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }
}
