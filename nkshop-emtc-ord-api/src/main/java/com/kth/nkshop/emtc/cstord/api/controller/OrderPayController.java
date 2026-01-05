package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emtc.cstord.api.service.*;
import com.kth.nkshop.emtc.cstord.api.service.impl.OrderPayAlphaPointServiceImpl;
import com.kth.nkshop.emtc.cstord.api.service.impl.OrderPayConsultingServiceImpl;
import com.kth.nkshop.emtc.cstord.api.service.impl.OrderPayEcouponServiceImpl;
import com.kth.nkshop.emtc.cstord.api.service.impl.OrderPayGeneralServiceImpl;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayPaymentSVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransRVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayTransRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayTransSVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.ecoupon.TestSendEcouponSVO;
import com.kth.nkshop.emtc.domain.ord.inicis.ec.InicisTransECSVO;
import com.kth.nkshop.emtc.domain.ord.inicis.mc.InicisTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.ec.IniPayTransECSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.mc.IniPayTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.approve.KiccCommonAprvTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccAcntTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccCardTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccSPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayBankTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayCardTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayCellphoneTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayVbankTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayBankTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayCardTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayCellphoneTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayVbankTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayPaymentsApprovalSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;


@RestController
@RequestMapping(value = "/api/orderPay")
@Api(value = "/api/orderPay", description = "주문서결제")
public class OrderPayController extends DefaultAPIController {

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(OrderPayController.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.OrderPayController");

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private OrderPayGeneralServiceImpl orderPayService;

    @Autowired
    private OrderPayEcouponServiceImpl  orderPayEcouponService;

    @Autowired
    private OrderPayAlphaPointServiceImpl  orderPayAlphaPointServiceImpl;

    @Autowired
    private OrderPayConsultingServiceImpl orderPayConsultingService;

    @Autowired
    private AppCardPayService appCardPayService;
    @Autowired
    private KiccPayVoWrapService kiccPayVoWrapService;

    @Autowired
    private TossPayService tossPayService;

    @Autowired
    private AsyncOrderAfterProcessService asyncService;

    private OrderPayService getOrderPayService(String orderSheetType) throws RestException{
        LOG.debug("#### orderSheetType : {}", orderSheetType);
        if (CommonConstants.ORDER_SHEET_TYPE_E.equals(orderSheetType)) {
            return orderPayEcouponService;
        } else if (CommonConstants.ORDER_SHEET_TYPE_C.equals(orderSheetType)) {
            return orderPayConsultingService;
        } else if (CommonConstants.ORDER_SHEET_TYPE_G.equals(orderSheetType)) {
            return orderPayService;
        } else if (CommonConstants.ORDER_SHEET_TYPE_AP.equals(orderSheetType)) {
            return orderPayAlphaPointServiceImpl;
        }else{
            throw new RestException(HttpStatus.NOT_FOUND, "주문서 타입이 없습니다.");
        }
    }


    @ApiOperation(value = "임시테이블 등록및 결제 수단 조회", notes = "임시테이블 등록및 결제 수단 조회합니다.",
            response = CommCodeVO[].class)
    @RequestMapping(value = "/createTempOrderAndSearchPg", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "임시테이블 등록및 결제 수단 조회",
            response = CommCodeVO[].class)})
    @ResponseBody
    public RestResponse<PgMidInfoRVO> createTempOrderAndSearchPg(@Valid @NotNull @RequestBody TempOrderSaveSVO tempOrderSaveSVO, BindingResult bindingResult) throws RestException {
    	PgMidInfoRVO rvo = getOrderPayService(tempOrderSaveSVO.getOrderSheetType()).createTempOrderAndSearchPg(tempOrderSaveSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "전액 포인트 결제시 주문정보 생성 및 결제 처리", notes = "전액 포인트 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/onlyPointPay", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "전액 포인트 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> onlyPointPay(@Valid @NotNull @RequestBody PayTransVO payTransVO) throws RestException {
        OrderMasterSVO rvo = getOrderPayService(payTransVO.getOrderSheetType()).createOrder(payTransVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "이니시스 EC 결제시 주문정보 생성 및 결제 처리", notes = "이니시스 EC 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/iniPayECResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "이니시스 EC 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> iniPayECResultTrans(@Valid @NotNull @RequestBody IniPayTransECSVO iniPayTransECSVO) throws RestException {
        orderAmtValidation(iniPayTransECSVO);
        OrderMasterSVO rvo = getOrderPayService(iniPayTransECSVO.getOrderSheetType()).createOrder(iniPayTransECSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "이니시스 MC 결제시 주문정보 생성 및 결제 처리", notes = "이니시스 MC 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = CommCodeVO[].class)
    @RequestMapping(value = "/pg/iniPayMCResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "이니시스 MC 결제시 주문정보 생성 및 결제 처리",
            response = CommCodeVO[].class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> iniPayMCResultTrans(@Valid @NotNull @RequestBody IniPayTransMCSVO iniPayTransMCSVO) throws RestException {
        orderAmtValidation(iniPayTransMCSVO);
        OrderMasterSVO rvo = getOrderPayService(iniPayTransMCSVO.getOrderSheetType()).createOrder(iniPayTransMCSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "B2C 이니시스 MC 결제시 주문정보 생성 및 결제 처리", notes = "B2C 이니시스 MC 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = CommCodeVO[].class)
    @RequestMapping(value = "/pg/inicisMCResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "B2C 이니시스 MC 결제시 주문정보 생성 및 결제 처리",
            response = CommCodeVO[].class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> inicisMCResultTrans(@Valid @NotNull @RequestBody InicisTransMCSVO inicisTransMCSVO) throws RestException {
        orderAmtValidation(inicisTransMCSVO);
        OrderMasterSVO rvo = getOrderPayService(inicisTransMCSVO.getOrderSheetType()).createOrder(inicisTransMCSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "B2C 이니시스 EC 결제시 주문정보 생성 및 결제 처리", notes = "B2C 이니시스 EC 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/inicisECResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "B2C 이니시스 EC 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> inicisECResultTrans(@Valid @NotNull @RequestBody InicisTransECSVO inicisTransECSVO) throws RestException {
        orderAmtValidation(inicisTransECSVO);
        OrderMasterSVO rvo = getOrderPayService(inicisTransECSVO.getOrderSheetType()).createOrder(inicisTransECSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "KCP 결제시 주문정보 생성 및 결제 처리", notes = "KCP 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/kcpPayResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "KCP 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO>  kcpPayResultTrans(@Valid @NotNull @RequestBody KcpPayTransSVO kcpPayTransSVO) throws RestException {
        orderAmtValidation(kcpPayTransSVO);
        OrderMasterSVO rvo = getOrderPayService(kcpPayTransSVO.getOrderSheetType()).createOrder(kcpPayTransSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "스마트로 EC 카드 결제시 주문정보 생성 및 결제 처리", notes = "스마트로 EC 카드 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/smilePayEcCardResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "스마트로 EC 카드 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO>  smilePayEcCardResultTrans(@Valid @NotNull @RequestBody SmilePayCardTransECSVO smilePayCardTransECSVO) throws RestException {
    	// KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
    	if (StringUtil.isNotEmpty(smilePayCardTransECSVO.getAmt())) {
    		smilePayCardTransECSVO.setPgTotalOrdAmt(new BigDecimal(smilePayCardTransECSVO.getAmt()));
    	}
    	orderAmtValidation(smilePayCardTransECSVO);
        OrderMasterSVO rvo = getOrderPayService(smilePayCardTransECSVO.getOrderSheetType()).createOrder(smilePayCardTransECSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "스마트로 EC 계좌이체 결제시 주문정보 생성 및 결제 처리", notes = "스마트로 EC 계좌이체 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/smilePayEcBankResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "스마트로 EC 계좌이체 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO>  smilePayEcBankResultTrans(@Valid @NotNull @RequestBody SmilePayBankTransECSVO smilePayBankTransECSVO) throws RestException {
    	// KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
    	if (StringUtil.isNotEmpty(smilePayBankTransECSVO.getAmt())) {
    		smilePayBankTransECSVO.setPgTotalOrdAmt(new BigDecimal(smilePayBankTransECSVO.getAmt()));
    	}
        orderAmtValidation(smilePayBankTransECSVO);
        OrderMasterSVO rvo = getOrderPayService(smilePayBankTransECSVO.getOrderSheetType()).createOrder(smilePayBankTransECSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "스마트로 EC 가상계좌 결제시 주문정보 생성 및 결제 처리", notes = "스마트로 EC 가상계좌 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/smilePayEcVbankResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "스마트로 EC 가상계좌 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO>  smilePayEcVbankResultTrans(@Valid @NotNull @RequestBody SmilePayVbankTransECSVO smilePayVbankTransECSVO) throws RestException {
    	// KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
    	if (StringUtil.isNotEmpty(smilePayVbankTransECSVO.getAmt())) {
    		smilePayVbankTransECSVO.setPgTotalOrdAmt(new BigDecimal(smilePayVbankTransECSVO.getAmt()));
    	}
        orderAmtValidation(smilePayVbankTransECSVO);
        OrderMasterSVO rvo = getOrderPayService(smilePayVbankTransECSVO.getOrderSheetType()).createOrder(smilePayVbankTransECSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "스마트로 EC 휴대폰 결제시 주문정보 생성 및 결제 처리", notes = "스마트로 EC 휴대폰 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/smilePayEcCellphoneResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "스마트로 EC 휴대폰 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO>  smilePayEcCellphoneResultTrans(@Valid @NotNull @RequestBody SmilePayCellphoneTransECSVO smilePayCellphoneTransECSVO) throws RestException {
    	// KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
    	if (StringUtil.isNotEmpty(smilePayCellphoneTransECSVO.getAmt())) {
    		smilePayCellphoneTransECSVO.setPgTotalOrdAmt(new BigDecimal(smilePayCellphoneTransECSVO.getAmt()));
    	}
        orderAmtValidation(smilePayCellphoneTransECSVO);
        OrderMasterSVO rvo = getOrderPayService(smilePayCellphoneTransECSVO.getOrderSheetType()).createOrder(smilePayCellphoneTransECSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "스마트로 MC 카드 결제시 주문정보 생성 및 결제 처리", notes = "스마트로 MC 카드 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/smilePayMcCardResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "스마트로 MC 카드 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO>  smilePayMcCardResultTrans(@Valid @NotNull @RequestBody SmilePayCardTransMCSVO smilePayCardTransMCSVO) throws RestException {
    	// KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
    	if (StringUtil.isNotEmpty(smilePayCardTransMCSVO.getAmt())) {
    		smilePayCardTransMCSVO.setPgTotalOrdAmt(new BigDecimal(smilePayCardTransMCSVO.getAmt()));
    	}
        orderAmtValidation(smilePayCardTransMCSVO);
        OrderMasterSVO rvo = getOrderPayService(smilePayCardTransMCSVO.getOrderSheetType()).createOrder(smilePayCardTransMCSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "스마트로 MC 계좌이체 결제시 주문정보 생성 및 결제 처리", notes = "스마트로 MC 계좌이체 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/smilePayMcBankResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "스마트로 MC 계좌이체 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO>  smilePayMcBankResultTrans(@Valid @NotNull @RequestBody SmilePayBankTransMCSVO smilePayBankTransMCSVO) throws RestException {
    	// KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
    	if (StringUtil.isNotEmpty(smilePayBankTransMCSVO.getAmt())) {
    		smilePayBankTransMCSVO.setPgTotalOrdAmt(new BigDecimal(smilePayBankTransMCSVO.getAmt()));
    	}
        orderAmtValidation(smilePayBankTransMCSVO);
        OrderMasterSVO rvo = getOrderPayService(smilePayBankTransMCSVO.getOrderSheetType()).createOrder(smilePayBankTransMCSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "스마트로 MC 가상계좌 결제시 주문정보 생성 및 결제 처리", notes = "스마트로 MC 가상계좌 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/smilePayMcVbankResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "스마트로 MC 가상계좌 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO>  smilePayMcVbankResultTrans(@Valid @NotNull @RequestBody SmilePayVbankTransMCSVO smilePayMcVbankTransSVO) throws RestException {
    	// KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
    	if (StringUtil.isNotEmpty(smilePayMcVbankTransSVO.getAmt())) {
    		smilePayMcVbankTransSVO.setPgTotalOrdAmt(new BigDecimal(smilePayMcVbankTransSVO.getAmt()));
    	}
        orderAmtValidation(smilePayMcVbankTransSVO);
        OrderMasterSVO rvo = getOrderPayService(smilePayMcVbankTransSVO.getOrderSheetType()).createOrder(smilePayMcVbankTransSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "스마트로 MC 휴대폰 결제시 주문정보 생성 및 결제 처리", notes = "스마트로 MC 휴대폰 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/smilePayMcCellphoneResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "스마트로 MC 휴대폰 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO>  smilePayMcCellphoneResultTrans(@Valid @NotNull @RequestBody SmilePayCellphoneTransMCSVO smilePayCellphoneTransMCSVO) throws RestException {
        LOG.info("==================== smilePayMcCellphoneResultTrans start ====================");
        LOG.info("smilePayCellphoneTransMCSVO : {}", smilePayCellphoneTransMCSVO.toString());
        // KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
    	if (StringUtil.isNotEmpty(smilePayCellphoneTransMCSVO.getAmt())) {
    		smilePayCellphoneTransMCSVO.setPgTotalOrdAmt(new BigDecimal(smilePayCellphoneTransMCSVO.getAmt()));
    	}
        orderAmtValidation(smilePayCellphoneTransMCSVO);
        OrderMasterSVO rvo = getOrderPayService(smilePayCellphoneTransMCSVO.getOrderSheetType()).createOrder(smilePayCellphoneTransMCSVO);
        LOG.info("==================== smilePayMcCellphoneResultTrans end ====================");
        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "상담상품 주문시 주문정보 생성 및 결제 처리", notes = "상담상품 주문시임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/orderConsulting", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "상담상품 주문시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> orderConsulting(@Valid @NotNull @RequestBody PayTransVO payTransVO, BindingResult bindingResult, HttpServletRequest request) throws RestException {

        OrderMasterSVO rvo = getOrderPayService(payTransVO.getOrderSheetType()).createOrder(payTransVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "네이버페이 결제시  주문정보 생성 및 결제 처리", notes = "네이버페이 결제시  임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/naverPayReturnTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "네이버페이 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO>  naverPayReturnTrans(@Valid @NotNull @RequestBody NaverPayTransSVO naverPayTransSVO) throws RestException {
        LOG.info("==================== naverPayReturnTrans start ====================");
        LOG.info("naverPayTransSVO : {}", naverPayTransSVO.toString());
        orderAmtValidation(naverPayTransSVO);
        OrderMasterSVO rvo = getOrderPayService(naverPayTransSVO.getOrderSheetType()).createOrder(naverPayTransSVO);
        LOG.info("==================== naverPayReturnTrans end ====================");
        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    /*@ApiOperation(value = "알파페이 결제시  주문정보 생성 및 결제 처리", notes = "알파페이 결제시  임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
    		response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/alphaPayResultTrans", method = RequestMethod.POST,
    consumes = MediaType.APPLICATION_JSON_VALUE,
    produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "알파페이 결제시 주문정보 생성 및 결제 처리",
    response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO>  alphaPayResultTrans(@Valid @NotNull @RequestBody AlphaPayTransSVO alphaPayTransSVO) throws RestException {
    	LOG.info("==================== alphaPayResultTrans start ====================");
    	LOG.info("alphaPayTransSVO : {}", alphaPayTransSVO.toString());
    	orderAmtValidation(alphaPayTransSVO);
    	OrderMasterSVO rvo = getOrderPayService(alphaPayTransSVO.getOrderSheetType()).createOrder(alphaPayTransSVO);
    	LOG.info("==================== alphaPayResultTrans end ====================");
    	if (rvo == null) {
    		return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    	}
    	return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }*/

    @ApiOperation(value = "알파페이 결제시  주문정보 생성 및 결제 처리", notes = "알파페이 결제시  임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/alphaPayResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "알파페이 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO>  alphaPayResultTrans(@Valid @NotNull @RequestBody AlphaPayTransSVO svo) throws RestException {
        LOG.info("==================== alphaPayResultTrans start ====================");
        LOG.info("alphaPayTransSVO : {}", svo.toString());
        orderAmtValidation(svo);
        OrderMasterSVO rvo = getOrderPayService(svo.getOrderSheetType()).createOrder(svo);
        LOG.info("==================== alphaPayResultTrans end ====================");
        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "브랜드페이 결제시 주문정보 생성 및 결제 처리", notes = "브랜드페이 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/brandPayResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "알파페이 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO>  brandPayResultTrans(@Valid @NotNull @RequestBody AlphaPayPaymentSVO alphaPayPaymentSVO) throws RestException {
        LOG.error("==================== brandPayResultTrans start ====================");
        LOG.error("AlphaPayPaymentSVO : {}", alphaPayPaymentSVO.toString());
        AlphaPayPaymentSVO svo = tossPayService.getMerchanData(alphaPayPaymentSVO);
        // KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
        if (alphaPayPaymentSVO.getAmount() > 0) {
        	alphaPayPaymentSVO.setPgTotalOrdAmt(new BigDecimal(alphaPayPaymentSVO.getAmount()));
        }
        orderAmtValidation(svo);
        OrderMasterSVO rvo = null;
        rvo = getOrderPayService(svo.getOrderSheetType()).createOrder(svo);
        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        LOG.error("==================== brandPayResultTrans end ====================");
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "알파페이 승인전 필요한 주문데이터 조회", notes = "알파페이 승인전 필요한 주문데이터 조회",
    		response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/getAlphaPayReqAuthInfo", method = RequestMethod.POST,
    consumes = MediaType.APPLICATION_JSON_VALUE,
    produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "알파페이 결제시 주문정보 생성 및 결제 처리",
    response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<AlphaPayTransRVO>  getAlphaPayReqAuthInfo(@Valid @NotNull @RequestBody AlphaPayTransSVO alphaPayTransSVO) throws RestException {
    	LOG.info("getAlphaPayReqAuthInfo alphaPayTransSVO : {}", alphaPayTransSVO.toString());
    	// 알파페이 승인시 필요한 정보조회(알파페이는 세션유실로 인해 merchantData값 전달 안함)
    	AlphaPayTransRVO transRVO = orderPayService.getAlphaPayReqAuthInfo(alphaPayTransSVO);

    	if (transRVO == null) {
    		return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    	}
    	return new RestResponse<>(transRVO, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "엡카드 결제 인증완료 및  승인 요청", notes = "엡카드 결제 인증완료 및  승인 요청",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/appCardPayReturnTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "엡카드 결제시 주문정보 생성 및 결제 처리",
            response = AppCardPayTransRVO.class)})
    @ResponseBody
    public RestResponse<?>  appCardPayReturnTrans(@Valid @NotNull @RequestBody AppCardPayTransSVO appCardPayTransSVO) throws RestException {
    	LOG.info(">>>>>>>>appCardPayTransSVO : {}", appCardPayTransSVO.toString());
    	orderAmtValidation(appCardPayTransSVO);

    	// 앱카드 인증완료 처리
    	AppCardPayTransRVO appAuthRVO = null;
    	if (CodeConstants.YN_N.equals(appCardPayTransSVO.getAuthYN())) {
    		appAuthRVO = appCardPayService.appCardPayAuthResult(appCardPayTransSVO);
        	LOG.info(">>>>>>>> 앱카드 인증완료 API appAuthRVO : {}", appAuthRVO.toString());

        	// K쇼핑 주문데이터 생성 및 승인요청
        	if (appAuthRVO != null) {
        		appCardPayTransSVO.setAcntId(appAuthRVO.getAcntId());
        		appCardPayTransSVO.setUserNo(appAuthRVO.getUserNo());
        	}
    	} else {
    		// 승인요청
    		appCardPayTransSVO.setAcntId(appCardPayTransSVO.getAcntId());
    		appCardPayTransSVO.setUserNo(appCardPayTransSVO.getUserNo());
        }

    	LOG.info(">>>>>>앱카드 결제 카드정보 acntId:{}, userNo:{}", appCardPayTransSVO.getAcntId(), appCardPayTransSVO.getUserNo());

    	OrderMasterSVO rvo = getOrderPayService(appCardPayTransSVO.getOrderSheetType()).createOrder(appCardPayTransSVO);

    	if (rvo != null) {
    		return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    	}

    	return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    }

    /**
     * 결제 데이타 체크
     *
     * @param payTransVO
     */
    private void orderAmtValidation(PayTransVO payTransVO) throws RestException{
        BigDecimal tmpAmt = null;
        try {
            tmpAmt = getOrderPayService(payTransVO.getOrderSheetType()).getOrderCheckAmt(payTransVO);
            orderLog.info("[결제금액 위변조 체크] orderAmtValidation 주문번호:{}, pg사:{}, pg응답금액:{}, 결제요청금액:{}, DB에서 계산한 금액:{}", payTransVO.getOrdId(), payTransVO.getPgCoId(), payTransVO.getPgTotalOrdAmt(), payTransVO.getRlTotalOrdAmt(), tmpAmt);
            
            // KICC, 스마트로, TOSS
            if (PgConstants.PAY_PG_KICC.equals(payTransVO.getPgCoId()) || PgConstants.PAY_PG_SMILEPAY.equals(payTransVO.getPgCoId()) || PgConstants.PAY_PG_TOSS.equals(payTransVO.getPgCoId())) {
            	if (payTransVO.getPgTotalOrdAmt() != null && payTransVO.getPgTotalOrdAmt().compareTo(BigDecimal.ZERO) > 0) {
            		// pg에서 전달온 가격과 merchant data rlTotalOrdAmt비교 
            		if (payTransVO.getPgTotalOrdAmt().compareTo(payTransVO.getRlTotalOrdAmt()) != 0) {
            			orderLog.error("[결제금액 위변조 체크] orderAmtValidation error -> PG에서 전달받은가격과 merchant(rlTotalOrdAmt)다른경우");
	                    throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "주문 정보가 변경되어 정상적으로 처리되지 않았습니다.");
            		}
            		//  pg에서 전달한 가격과 DB조회가격 비교 
            		if (payTransVO.getPgTotalOrdAmt().compareTo(tmpAmt) != 0) {	
            			orderLog.error("[결제금액 위변조 체크] orderAmtValidation error -> PG에서 전달받은가격과  DB조회가격이 다른경우");
	                    throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "주문 정보가 변경되어 정상적으로 처리되지 않았습니다.");
	                }
            	}
            } 
            	
            // merchant data rlTotalOrdAmt값과 DB조회가격 비교 
        	if (payTransVO.getRlTotalOrdAmt().compareTo(tmpAmt) != 0) {
                orderLog.error("[결제금액 위변조 체크] orderAmtValidation error -> merchant(rlTotalOrdAmt)와 DB조회가격이 다른경우");
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "주문 정보가 변경되어 정상적으로 처리되지 않았습니다.");
            }
            
        }catch (Exception e){
            orderLog.error("[결제금액 위변조 체크] orderAmtValidation error -> in custId : {},  cstIfyVal : {}, rlTotalOrdAmt : {}, tmpAmt : {}, tempOrderSaveSVO : {}", payTransVO.getCstId(), payTransVO.getCstIfyVal(), payTransVO.getRlTotalOrdAmt(), tmpAmt, payTransVO.toString());
            throw e;
        }
    }
    
    private void orderPgValidation(PayTransVO payTransVO, String pgCoId) throws RestException{
		if (StringUtil.isEmpty(payTransVO.getPgCoId()) || !pgCoId.equals(payTransVO.getPgCoId())) {
			LOG.error(">>>주문번호 :{}, PG사코드:{}, 저장된 PG사 코드:{}", payTransVO.getOrdId(), pgCoId, payTransVO.getPgCoId());
        	throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
		}
    }

    @ApiOperation(value = "KICC EC 결제시 주문정보 생성 및 결제 처리", notes = "KICC EC 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/kiccPayECResultTrans/{payType}", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "KICC EC 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> KiccPayECResultTrans(@Valid @NotNull @RequestBody Object param, @PathVariable String payType) throws RestException {
        OrderMasterSVO rvo = null;
        if(KiccConstants.PAY_PG_KICC_CARD_TYPE.equals(payType)) {
            KiccCardTransSVO kiccCardTransSVO = kiccPayVoWrapService.objectToCardTransSVO(param);
            orderAmtValidation(kiccCardTransSVO);
            orderPgValidation(kiccCardTransSVO, PgConstants.PAY_PG_KICC);
            rvo = getOrderPayService(kiccCardTransSVO.getOrderSheetType()).createOrder(kiccCardTransSVO);
        } else if(KiccConstants.PAY_PG_KICC_SAM_TYPE.equals(payType)) {
            KiccCardTransSVO kiccSamsungpayTransSVO = kiccPayVoWrapService.objectToSamsungpayTransSVO(param);
            orderAmtValidation(kiccSamsungpayTransSVO);
            orderPgValidation(kiccSamsungpayTransSVO, PgConstants.PAY_PG_KICC);
            rvo = getOrderPayService(kiccSamsungpayTransSVO.getOrderSheetType()).createOrder(kiccSamsungpayTransSVO);
        } else if(KiccConstants.PAY_PG_KICC_KAKA_TYPE.equals(payType)) {
            KiccSPayTransSVO kiccKakaopayTransSVO = kiccPayVoWrapService.objectToKakaopayTransSVO(param);
            orderAmtValidation(kiccKakaopayTransSVO);
            orderPgValidation(kiccKakaopayTransSVO, PgConstants.PAY_PG_KICC);
            rvo = getOrderPayService(kiccKakaopayTransSVO.getOrderSheetType()).createOrder(kiccKakaopayTransSVO);
        } else if(KiccConstants.PAY_PG_KICC_PAYCO_TYPE.equals(payType)) {
            KiccSPayTransSVO kiccPaycoTransSVO = kiccPayVoWrapService.objectToPaycoTransSVO(param);
            orderAmtValidation(kiccPaycoTransSVO);
            orderPgValidation(kiccPaycoTransSVO, PgConstants.PAY_PG_KICC);
            rvo = getOrderPayService(kiccPaycoTransSVO.getOrderSheetType()).createOrder(kiccPaycoTransSVO);
        } else if(KiccConstants.PAY_PG_KICC_BANK_TYPE.equals(payType)) {
            KiccAcntTransSVO kiccAcntTransSVO = kiccPayVoWrapService.objectToAcntTransSVO(param);
            orderAmtValidation(kiccAcntTransSVO);
            orderPgValidation(kiccAcntTransSVO, PgConstants.PAY_PG_KICC);
            rvo = getOrderPayService(kiccAcntTransSVO.getOrderSheetType()).createOrder(kiccAcntTransSVO);
        } else if(KiccConstants.PAY_PG_KICC_VITUAL_TYPE.equals(payType)) {
            KiccCommonAprvTransSVO kiccCommonAprvTransSVO = kiccPayVoWrapService.objectToCommonTransSVO(param);
            orderAmtValidation(kiccCommonAprvTransSVO);
            orderPgValidation(kiccCommonAprvTransSVO, PgConstants.PAY_PG_KICC);
            rvo = getOrderPayService(kiccCommonAprvTransSVO.getOrderSheetType()).createOrder(kiccCommonAprvTransSVO);
        } else if(KiccConstants.PAY_PG_KICC_CELLPH_TYPE.equals(payType)) {
            KiccCommonAprvTransSVO kiccMobTransSVO = kiccPayVoWrapService.objectToMobTransSVO(param);
            orderAmtValidation(kiccMobTransSVO);
            orderPgValidation(kiccMobTransSVO, PgConstants.PAY_PG_KICC);
            rvo = getOrderPayService(kiccMobTransSVO.getOrderSheetType()).createOrder(kiccMobTransSVO);
        }

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "KICC MC 결제시 주문정보 생성 및 결제 처리", notes = "KICC MC 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/kiccPayMCResultTrans/{payType}", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "KICC MC 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> KiccPayMCResultTrans(@Valid @NotNull @RequestBody Object param, @PathVariable String payType) throws RestException {
        OrderMasterSVO rvo = null;
        LOG.info("kiccPayMCResultTrans param : {}",param);
        if (KiccConstants.PAY_PG_KICC_CARD_TYPE.equals(payType)) {
            KiccCardTransSVO kiccCardTransSVO = kiccPayVoWrapService.objectToCardMcTransSVO(param);
            orderAmtValidation(kiccCardTransSVO);
            orderPgValidation(kiccCardTransSVO, PgConstants.PAY_PG_KICC);
            rvo = getOrderPayService(kiccCardTransSVO.getOrderSheetType()).createOrder(kiccCardTransSVO);
        } else if (KiccConstants.PAY_PG_KICC_SAM_TYPE.equals(payType)) {
            KiccCardTransSVO kiccSamsungpayMcTransSVO = kiccPayVoWrapService.objectToSamsungpayMcTransSVO(param);
            orderAmtValidation(kiccSamsungpayMcTransSVO);
            orderPgValidation(kiccSamsungpayMcTransSVO, PgConstants.PAY_PG_KICC);
            rvo = getOrderPayService(kiccSamsungpayMcTransSVO.getOrderSheetType()).createOrder(kiccSamsungpayMcTransSVO);
        } else if (KiccConstants.PAY_PG_KICC_KAKA_TYPE.equals(payType)) {
            KiccSPayTransSVO kiccKakaopayTransSVO = kiccPayVoWrapService.objectToKakaopayMcTransSVO(param);
            orderAmtValidation(kiccKakaopayTransSVO);
            orderPgValidation(kiccKakaopayTransSVO, PgConstants.PAY_PG_KICC);
            rvo = getOrderPayService(kiccKakaopayTransSVO.getOrderSheetType()).createOrder(kiccKakaopayTransSVO);
        } else if (KiccConstants.PAY_PG_KICC_PAYCO_TYPE.equals(payType)) {
            KiccSPayTransSVO kiccPaycoTransSVO = kiccPayVoWrapService.objectToPaycoMcTransSVO(param);
            orderAmtValidation(kiccPaycoTransSVO);
            orderPgValidation(kiccPaycoTransSVO, PgConstants.PAY_PG_KICC);
            rvo = getOrderPayService(kiccPaycoTransSVO.getOrderSheetType()).createOrder(kiccPaycoTransSVO);
        } else if (KiccConstants.PAY_PG_KICC_BANK_TYPE.equals(payType)) {
            KiccAcntTransSVO kiccAcntTransSVO = kiccPayVoWrapService.objectToAcntMcTransSVO(param);
            orderAmtValidation(kiccAcntTransSVO);
            orderPgValidation(kiccAcntTransSVO, PgConstants.PAY_PG_KICC);
            rvo = getOrderPayService(kiccAcntTransSVO.getOrderSheetType()).createOrder(kiccAcntTransSVO);
        } else if (KiccConstants.PAY_PG_KICC_VITUAL_TYPE.equals(payType) ) {
            KiccCommonAprvTransSVO kiccCommonAprvTransSVO = kiccPayVoWrapService.objectToCommonMcTransSVO(param);
            orderAmtValidation(kiccCommonAprvTransSVO);
            orderPgValidation(kiccCommonAprvTransSVO, PgConstants.PAY_PG_KICC);
            rvo = getOrderPayService(kiccCommonAprvTransSVO.getOrderSheetType()).createOrder(kiccCommonAprvTransSVO);
        } else if ( KiccConstants.PAY_PG_KICC_CELLPH_TYPE.equals(payType)) {
            KiccCommonAprvTransSVO kiccMobTransSVO = kiccPayVoWrapService.objectToMobMcTransSVO(param);
            orderAmtValidation(kiccMobTransSVO);
            orderPgValidation(kiccMobTransSVO, PgConstants.PAY_PG_KICC);
            rvo = getOrderPayService(kiccMobTransSVO.getOrderSheetType()).createOrder(kiccMobTransSVO);
        }

//        orderAmtValidation(param);
        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }
    @ApiOperation(value = "토스 결제 승인 ", notes = "토스 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/tossPayResultTrans", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "토스 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> tossPayResultTrans(@Valid @NotNull @RequestBody TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO) throws RestException {
        TossPayPaymentsApprovalSVO svo = tossPayService.getMerchanData(tossPayPaymentsApprovalSVO);
        // KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
        if (tossPayPaymentsApprovalSVO.getAmount().intValue() > 0) {
        	tossPayPaymentsApprovalSVO.setPgTotalOrdAmt(new BigDecimal(tossPayPaymentsApprovalSVO.getAmount().intValue()));
        }
        
        // KSHOPSR-13162 결제승인시 PG사 변경 방어 처리 
        orderPgValidation(svo, PgConstants.PAY_PG_TOSS);
        
        orderAmtValidation(svo);
        OrderMasterSVO rvo = null;
        rvo = getOrderPayService(svo.getOrderSheetType()).createOrder(svo);
        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "임시 주문 번호 조회", notes = "사용자 인증 취소시 임시 주문 번호를 조회",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/getTempOderId", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "토스 결제시 주문정보 생성 및 결제 처리",
            response = AlphaPayTransRVO.class)})
    @ResponseBody
    public RestResponse<AlphaPayTransRVO> getTempOrderId(@Valid @NotNull @RequestBody TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO) throws RestException {
        AlphaPayTransRVO rvo = tossPayService.getTempOrderId(tossPayPaymentsApprovalSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "e쿠폰 후처리프로세스", notes = "e쿠폰 후처리프로세스",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/order/ecpnOrderAfterProc", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "e쿠폰 주문 완료 후 비동기 프로세스 처리",
            response = AlphaPayTransRVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> ecpnOrderAfterProc(@Valid @NotNull @RequestBody String ordId) throws RestException {
        //AlphaPayTransRVO rvo = tossPayService.getTempOrderId(tossPayPaymentsApprovalSVO);
        OrderMasterSVO rvo = new OrderMasterSVO();
        rvo.setOrdId(ordId);
//        rvo.
        asyncService.asyncEcpnAfterProcessTp10(ordId);//getOrderPayService(payTransVO.getOrderSheetType()).createOrder(payTransVO);


        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "e쿠폰 테스트 발송", notes = "e쿠폰 테스트 발송",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/ecpnTestMmsSend", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "e쿠폰 테스트 발송",
            response = Map.class)})
    @ResponseBody
    public RestResponse<Map<String, Object>> ecpnTestMmsSend(@Valid @NotNull @RequestBody TestSendEcouponSVO request) throws RestException {

        Map<String, Object> map;
        map = orderPayEcouponService.ecouponMmsTestSend(request);

        if (map == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(map, HttpStatus.OK, messageSource);
    }

//    @ApiOperation(value = "알파포인트 롤백 테스트", notes = "알파포인트 롤백 테스트",
//            response = OrderMasterSVO.class)
//    @RequestMapping(value = "/alphaPointRollbackTest", method = RequestMethod.POST,
//            consumes = MediaType.APPLICATION_JSON_VALUE,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    @ApiResponses({@ApiResponse(code = 200, message = "알파포인트 롤백 테스트",
//            response = Map.class)})
//    @ResponseBody
//    public RestResponse<Map<String, Object>> alphaPointRollbackTest(@Valid @NotNull @RequestBody TestSendEcouponSVO request) throws RestException {
//
//        PayTransVO svo;
//        OrderMasterSVO orderMasterSVO;
//
//        orderMasterSVO = new OrderMasterSVO();
//        svo = new PayTransVO();
//
//        orderMasterSVO.setCstId("202503516797");
//        orderMasterSVO.setOrdId("20251119273538674");
//        orderMasterSVO.setNonCstNm("채종호테스트");
//        orderMasterSVO.setInstprId("TEST");
//        orderMasterSVO.setMdfprId("TEST");
//
//        svo.setUseAlphaPnAmt(BigDecimal.valueOf(1000));
//        svo.setOnlyPointYN("N");
//        svo.setInstprId("TEST");
//        svo.setMdfprId("TEST");
//
//
//        orderPayEcouponService.orderAlphaPointUsePay(svo, orderMasterSVO);
//
//        Map<String, Object> map = new HashMap<String, Object>();
//        map.put("USE_orderMasterSVO", orderMasterSVO);
//        map.put("USE_PayTransVO", svo);
//
//        orderPayEcouponService.orderAlphaPointUsePayCancel(svo, orderMasterSVO);
//        map.put("CANCEL_orderMasterSVO", orderMasterSVO);
//        map.put("CANCEL_PayTransVO", svo);
//
//
//        return new RestResponse<>(map, HttpStatus.OK, messageSource);
//    }
}
