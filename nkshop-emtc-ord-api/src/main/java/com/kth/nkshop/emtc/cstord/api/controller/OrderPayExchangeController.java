package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonConstants;
import com.kth.nkshop.emc.common.util.KiccConstants;
import com.kth.nkshop.emtc.cstord.api.service.KiccPayVoWrapService;
import com.kth.nkshop.emtc.cstord.api.service.OrderPayService;
import com.kth.nkshop.emtc.cstord.api.service.TossPayService;
import com.kth.nkshop.emtc.cstord.api.service.impl.OrderPayExchangeServiceImpl;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.inipay.ec.IniPayTransECSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.mc.IniPayTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.approve.KiccCommonAprvTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccAcntTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccCardTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccSPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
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

@RestController
@RequestMapping(value = "/api/orderPayExchange")
@Api(value = "/api/orderPayExchange", description = "주문서결제")
public class OrderPayExchangeController extends DefaultAPIController {

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(OrderPayChangeController.class);

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private OrderPayExchangeServiceImpl orderPayExchangeService;

    @Autowired
    private KiccPayVoWrapService kiccPayVoWrapService;

    @Autowired
    private TossPayService tossPayService;
    
    @ApiOperation(value = "교환주문정보 생성 처리", notes = "임시 교환주문정보로 교환주문을 생성 처리 진행합니다.",
            response = CommCodeVO[].class)
    @RequestMapping(value = "/pg/setOrderExchange", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "교환주문정보 생성 처리",
            response = CommCodeVO[].class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> setOrderExchange(@Valid @RequestBody PayTransVO payTransVO, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        OrderMasterSVO rvo = orderPayExchangeService.createOrder(payTransVO);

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
    public RestResponse<OrderMasterSVO> iniPayCardECResultTrans(@Valid @RequestBody IniPayTransECSVO iniPayTransECSVO, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        OrderMasterSVO rvo = orderPayExchangeService.createOrder(iniPayTransECSVO);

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
    public RestResponse<OrderMasterSVO> iniPayMCResultTrans(@Valid @RequestBody IniPayTransMCSVO iniPayTransMCSVO) throws RestException {
        OrderMasterSVO rvo = orderPayExchangeService.createOrder(iniPayTransMCSVO);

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
    public RestResponse<OrderMasterSVO> kcpPayCardResultTrans(@Valid @RequestBody KcpPayTransSVO kcpPayTransSVO) throws RestException {
        OrderMasterSVO rvo = orderPayExchangeService.createOrder(kcpPayTransSVO);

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
    public RestResponse<OrderMasterSVO> smilePayEcCardResultTrans(@Valid @RequestBody SmilePayCardTransECSVO smilePayCardTransECSVO) throws RestException {
        OrderMasterSVO rvo = orderPayExchangeService.createOrder(smilePayCardTransECSVO);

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
    public RestResponse<OrderMasterSVO> smilePayEcBankResultTrans(@Valid @RequestBody SmilePayBankTransECSVO smilePayBankTransECSVO) throws RestException {
        OrderMasterSVO rvo = orderPayExchangeService.createOrder(smilePayBankTransECSVO);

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
    public RestResponse<OrderMasterSVO> smilePayEcVbankResultTrans(@Valid @RequestBody SmilePayVbankTransECSVO smilePayVbankTransECSVO) throws RestException {
        OrderMasterSVO rvo = orderPayExchangeService.createOrder(smilePayVbankTransECSVO);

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
    public RestResponse<OrderMasterSVO> smilePayEcCellphoneResultTrans(@Valid @RequestBody SmilePayCellphoneTransECSVO smilePayCellphoneTransECSVO) throws RestException {
        OrderMasterSVO rvo = orderPayExchangeService.createOrder(smilePayCellphoneTransECSVO);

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
    public RestResponse<OrderMasterSVO> smilePayMcCardResultTrans(@Valid @RequestBody SmilePayCardTransMCSVO smilePayCardTransMCSVO) throws RestException {
        OrderMasterSVO rvo = orderPayExchangeService.createOrder(smilePayCardTransMCSVO);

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
    public RestResponse<OrderMasterSVO> smilePayMcBankResultTrans(@Valid @RequestBody SmilePayBankTransMCSVO smilePayBankTransMCSVO) throws RestException {
        OrderMasterSVO rvo = orderPayExchangeService.createOrder(smilePayBankTransMCSVO);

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
    public RestResponse<OrderMasterSVO> smilePayMcVbankResultTrans(@Valid @RequestBody SmilePayVbankTransMCSVO smilePayMcVbankTransSVO) throws RestException {
        OrderMasterSVO rvo = orderPayExchangeService.createOrder(smilePayMcVbankTransSVO);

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
    public RestResponse<OrderMasterSVO> smilePayMcCellphoneResultTrans(@Valid @RequestBody SmilePayCellphoneTransMCSVO smilePayCellphoneTransMCSVO) throws RestException {
        OrderMasterSVO rvo = orderPayExchangeService.createOrder(smilePayCellphoneTransMCSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "KICC EC 결제시 주문정보 생성 및 결제 처리", notes = "KICC EC 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/kiccPayECResultTrans/{payType}", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "KICC EC 결제시 주문정보 생성 및 결제 처리",
            response = OrderMasterSVO.class)})
    @ResponseBody
    public RestResponse<OrderMasterSVO> KiccPayECResultTrans(@Valid @RequestBody Object param, @PathVariable String payType) throws RestException {
        OrderMasterSVO rvo = null;
        if(KiccConstants.PAY_PG_KICC_CARD_TYPE.equals(payType)) {
            KiccCardTransSVO kiccCardTransSVO = kiccPayVoWrapService.objectToCardTransSVO(param);
            rvo = orderPayExchangeService.createOrder(kiccCardTransSVO);
        } else if(KiccConstants.PAY_PG_KICC_SAM_TYPE.equals(payType)) {
            KiccCardTransSVO kiccSamsungpayTransSVO = kiccPayVoWrapService.objectToSamsungpayTransSVO(param);
            rvo = orderPayExchangeService.createOrder(kiccSamsungpayTransSVO);
        } else if(KiccConstants.PAY_PG_KICC_KAKA_TYPE.equals(payType)) {
            KiccSPayTransSVO kiccKakaopayTransSVO = kiccPayVoWrapService.objectToKakaopayTransSVO(param);
            rvo = orderPayExchangeService.createOrder(kiccKakaopayTransSVO);
        } else if(KiccConstants.PAY_PG_KICC_PAYCO_TYPE.equals(payType)) {
            KiccSPayTransSVO kiccPaycoTransSVO = kiccPayVoWrapService.objectToPaycoTransSVO(param);
            rvo = orderPayExchangeService.createOrder(kiccPaycoTransSVO);
        } else if(KiccConstants.PAY_PG_KICC_BANK_TYPE.equals(payType)) {
            KiccAcntTransSVO kiccAcntTransSVO = kiccPayVoWrapService.objectToAcntTransSVO(param);
            rvo = orderPayExchangeService.createOrder(kiccAcntTransSVO);
        } else if(KiccConstants.PAY_PG_KICC_VITUAL_TYPE.equals(payType)) {
            KiccCommonAprvTransSVO kiccCommonAprvTransSVO = kiccPayVoWrapService.objectToCommonTransSVO(param);
            rvo = orderPayExchangeService.createOrder(kiccCommonAprvTransSVO);
        } else if(KiccConstants.PAY_PG_KICC_CELLPH_TYPE.equals(payType)) {
            KiccCommonAprvTransSVO kiccMobTransSVO = kiccPayVoWrapService.objectToMobTransSVO(param);
            rvo = orderPayExchangeService.createOrder(kiccMobTransSVO);
        }

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "KICC MC 결제시 주문정보 생성 및 결제 처리", notes = "KICC EC 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.",
            response = OrderMasterSVO.class)
    @RequestMapping(value = "/pg/kiccPayMCResultTrans/{payType}", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public RestResponse<OrderMasterSVO> kiccPayMCResultTrans(@Valid @RequestBody Object param, @PathVariable String payType) throws RestException{
        OrderMasterSVO rvo = null;
        if (KiccConstants.PAY_PG_KICC_CARD_TYPE.equals(payType)) {
            KiccCardTransSVO kiccCardTransSVO = kiccPayVoWrapService.objectToCardMcTransSVO(param);
            rvo = orderPayExchangeService.createOrder(kiccCardTransSVO);
        } else if (KiccConstants.PAY_PG_KICC_SAM_TYPE.equals(payType)) {
            KiccCardTransSVO kiccSamsungpayMcTransSVO = kiccPayVoWrapService.objectToSamsungpayMcTransSVO(param);
            rvo = orderPayExchangeService.createOrder(kiccSamsungpayMcTransSVO);
        } else if (KiccConstants.PAY_PG_KICC_KAKA_TYPE.equals(payType)) {
            KiccSPayTransSVO kiccKakaopayTransSVO = kiccPayVoWrapService.objectToKakaopayMcTransSVO(param);
            rvo = orderPayExchangeService.createOrder(kiccKakaopayTransSVO);
        } else if (KiccConstants.PAY_PG_KICC_PAYCO_TYPE.equals(payType)) {
            KiccSPayTransSVO kiccPaycoTransSVO = kiccPayVoWrapService.objectToPaycoMcTransSVO(param);
            rvo = orderPayExchangeService.createOrder(kiccPaycoTransSVO);
        } else if (KiccConstants.PAY_PG_KICC_BANK_TYPE.equals(payType)) {
            KiccAcntTransSVO kiccAcntTransSVO = kiccPayVoWrapService.objectToAcntMcTransSVO(param);
            rvo = orderPayExchangeService.createOrder(kiccAcntTransSVO);
        } else if (KiccConstants.PAY_PG_KICC_VITUAL_TYPE.equals(payType) ) {
            KiccCommonAprvTransSVO kiccCommonAprvTransSVO = kiccPayVoWrapService.objectToCommonMcTransSVO(param);
            rvo = orderPayExchangeService.createOrder(kiccCommonAprvTransSVO);
        } else if ( KiccConstants.PAY_PG_KICC_CELLPH_TYPE.equals(payType)) {
            KiccCommonAprvTransSVO kiccMobTransSVO = kiccPayVoWrapService.objectToMobMcTransSVO(param);
            rvo = orderPayExchangeService.createOrder(kiccMobTransSVO);
        }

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
    public RestResponse<OrderMasterSVO> tossPayResultTrans(@Valid @RequestBody TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO) throws RestException {
        String payId = tossPayPaymentsApprovalSVO.getPayId();
        TossPayPaymentsApprovalSVO svo = tossPayService.getMerchanData(tossPayPaymentsApprovalSVO);
        svo.setPayId(payId);
        svo.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_EX);
        OrderMasterSVO rvo = orderPayExchangeService.createOrder(svo);


        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }
}
