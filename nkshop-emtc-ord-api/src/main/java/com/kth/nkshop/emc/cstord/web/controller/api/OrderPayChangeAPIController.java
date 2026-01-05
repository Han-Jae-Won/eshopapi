package com.kth.nkshop.emc.cstord.web.controller.api;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;

import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emc.cstord.web.service.MypageClaimService;
import com.kth.nkshop.emc.cstord.web.service.OrderChangePgTransService;
import com.kth.nkshop.emc.cstord.web.service.OrderPgTransService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.approve.KiccCommonAprvTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.cert.KiccCertMcRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayVbankTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayPaymentsApprovalSVO;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.lang3.StringUtils;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emtc.domain.ord.kiccpay.cert.KiccCertEcRVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayVbankTransECSVO;

import java.util.HashMap;
import java.util.Map;
import java.net.URLEncoder;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

@RestController("OrdOrderPayChangeEMCController")
@RequestMapping(value = "/web/api/orderPayChange")
public class OrderPayChangeAPIController extends CustOrdDefaultEMCController {
    private static final Logger LOG = LoggerFactory.getLogger(OrderPayChangeAPIController.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.OrderPayChangeEMCController");

    @Autowired
    protected Aes256Cipher aes256Cipher;

    /* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    private OrderChangePgTransService orderChangePgTransService;

    @Autowired
    private OrderPgTransService orderPgTransService;

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private MypageClaimService mypageClaimService;

    @ApiOperation(value = "스마트로 인증완료 및 승인요청", notes = "스마트로 인증완료 및 승인요청을 합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "스마트로 인증완료 및 승인요청")
    })
    @RequestMapping(value = "/smilePayChangeReturnUrl")
    public void smilePayChangeResultTrans(HttpServletRequest request, HttpServletResponse response) throws Exception {
        orderLog.info("{} smilePayChangeReturnUrl param = {} ",
                OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));
        String isEc = DeviceUtil.getDevice(request);
        Map<String, Object> result = new HashMap<>();

        String ordId = StringUtils.defaultString(request.getParameter("ordId"));
        Map<String,String> merchantData = getPayChangeMerchantData(ordId);
        LOG.info("request:::{}, ordId:::{},  merchantData:::{}",request, ordId,  merchantData);
        try {
            if (CodeConstants.EC.equals(isEc)) {
                result = this.smilePayEcProcess(request,ordId,merchantData);
            } else {
                result = this.smilePayMcProcess(request,ordId,merchantData);
            }
        } catch (Exception e) {
            result.put("ordId", ordId);
            result.put("errorMsg", "결제 처리 중 오류 발생");
            LOG.error("smilePayChangeReturnUrl error: {}", e.toString());
        }

        // 결과값 쿼리 스트링으로 변환
        StringBuilder url = new StringBuilder("/custord/orderPayChange/smilePayResultTrans?");
        for (Map.Entry<String, Object> entry : result.entrySet()) {
            String key = URLEncoder.encode(entry.getKey(), "UTF-8");
            String value = URLEncoder.encode(String.valueOf(entry.getValue()), "UTF-8");
            url.append(key).append("=").append(value).append("&");
        }

        // 마지막 & 제거
        if (url.charAt(url.length() - 1) == '&') {
            url.deleteCharAt(url.length() - 1);
        }

        // 리다이렉트
        response.sendRedirect(url.toString());
    }

    private Map<String, Object> smilePayEcProcess(HttpServletRequest request,String ordId, Map<String,String> merchantData) {
        Map<String, Object> result = new HashMap<>();
        try {
            String methodType = StringUtils.defaultString(request.getParameter("PayMethod"));

            if (StringUtil.isEmpty(ordId) || StringUtil.isEmpty(methodType)) {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "주문정보가 없습니다.");
            }

            SmilePayVbankTransECSVO vo = OrderUtil.getSmilePayVbankTransSVO(request);


            vo.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB));
            if ("EC".equals(DeviceUtil.getDevice(request))) {
            	OrderUtil.setEcLoginInfo(vo);
            }
            else {
            	OrderUtil.setMcLoginInfo(vo);
            }
            if ("VBANK".equals(methodType)) {
                vo.setOrdId(ordId);
                vo.setPgCoId(PgConstants.PAY_PG_SMILEPAY);
                vo.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_VBANK);
                vo.setPayId(vo.getMoid());
                OrderUtil.setMerchantData(merchantData, vo);
                OrderMasterSVO rvo = orderChangePgTransService.smilePayVbankResultTrans(vo, checkLogin());
                result.put("ordId", ordId);
                if (rvo != null) {
                    result.put("nextUrl", "orderChangeComplete");
                } else {
                    result.put("nextUrl", "orderChangeError");
                    result.put("errorMsg", "결제 변경 중 오류가 발생했습니다.");
                }
            }
        } catch (Exception e) {
            result.put("ordId", ordId);
            result.put("nextUrl", "orderChangeError");
            result.put("errorMsg", e.getMessage());
        }
        return result;
    }

    private Map<String, Object> smilePayMcProcess(HttpServletRequest request,String ordId, Map<String,String> merchantData) {
        Map<String, Object> result = new HashMap<>();
        try {
            String methodType = StringUtils.defaultString(request.getParameter("PayMethod"));

            if (StringUtil.isEmpty(ordId) || StringUtil.isEmpty(methodType)) {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "주문정보가 없습니다.");
            }

            SmilePayVbankTransMCSVO vo = OrderUtil.getSmilePayVbankTransMCSVO(request);
            vo.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB));
            OrderUtil.setMcLoginInfo(vo);


            if ("VBANK".equals(methodType)) {
                vo.setOrdId(ordId);
                vo.setPgCoId(PgConstants.PAY_PG_SMILEPAY);
                vo.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_VBANK);
                vo.setPayId(vo.getMoid());
                OrderUtil.setMerchantData(merchantData, vo);
                vo.setCstId(checkLogin(vo));
                OrderMasterSVO rvo = orderChangePgTransService.smilePayVbankMcResultTrans(vo, checkLogin());
                result.put("ordId", ordId);
                if (rvo != null) {
                    result.put("nextUrl", "orderChangeComplete");
                } else {
                    result.put("nextUrl", "orderChangeError");
                    result.put("errorMsg", "결제 변경 중 오류가 발생했습니다.");
                }
            }
        } catch (Exception e) {
            result.put("ordId", ordId);
            result.put("nextUrl", "orderChangeError");
            result.put("errorMsg", e.getMessage());
        }
        return result;
    }


    @ApiOperation(value = "KICC 인증완료 및 승인요청", notes = "KICC 인증완료 및 승인요청을 합니다.")
    @ResponseBody
    @ApiResponses({
            @ApiResponse(code = 200, message = "KICC 인증완료 및 승인요청")
    })
    @RequestMapping(value = "/kiccPayChangeReturnUrl/{payType}")
    public void kiccPayReturnUnified(@PathVariable("payType") String payType,
                                     @RequestParam(name = "orgOrderId", required = false) String orgOrderId,
                                     HttpServletRequest request,
                                     HttpServletResponse response) throws Exception {

        String isEc = DeviceUtil.getDevice(request);
        Map<String, Object> result = new HashMap<>();
        Map<String,String> merchantData = getPayChangeMerchantData(orgOrderId);

        LOG.info("request:::{}, payType:::{}, orgOrderId:::{}, merchantData:::{}",request, payType, orgOrderId, merchantData);
        try {
            if (CodeConstants.EC.equals(isEc)) {
                result = kiccEcProcess(request, payType, orgOrderId, merchantData);
            } else {
                result = kiccMcProcess(request, payType, orgOrderId, merchantData);
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("ordId", orgOrderId);
            result.put("errorMsg", "결제 처리 중 오류 발생: " + e.getMessage());
        }

        // 결과를 쿼리 스트링으로 변환해서 리다이렉트
        StringBuilder url = new StringBuilder("/custord/orderPayChange/kiccPayResultTrans?");
        for (Map.Entry<String, Object> entry : result.entrySet()) {
            String key = URLEncoder.encode(entry.getKey(), "UTF-8");
            String value = URLEncoder.encode(String.valueOf(entry.getValue()), "UTF-8");
            url.append(key).append("=").append(value).append("&");
        }
        if (url.charAt(url.length() - 1) == '&') {
            url.deleteCharAt(url.length() - 1);
        }

        response.sendRedirect(url.toString());
    }

    private Map<String, Object> kiccEcProcess(HttpServletRequest request, String payType, String orgOrderId, Map<String,String> merchantData) throws Exception {
        Map<String, Object> result = new HashMap<>();
        try {
            KiccCertEcRVO ecRvo = orderPgTransService.getKiccEcCertRVO(request, payType);
            String resCd = StringUtils.defaultIfEmpty(ecRvo.getEpResCd(), ecRvo.getResCd());
            String resMsg = StringUtils.defaultIfEmpty(ecRvo.getEpResMsg(), ecRvo.getResMsg());

            if (!"0000".equalsIgnoreCase(resCd)) {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, resMsg);
            }

            KiccCommonAprvTransSVO svo = new KiccCommonAprvTransSVO();
            svo.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB));
            if ("EC".equals(DeviceUtil.getDevice(request))) {
            	OrderUtil.setEcLoginInfo(svo);
            }
            else {
            	OrderUtil.setMcLoginInfo(svo);
            }
            if (KiccConstants.PAY_PG_KICC_VITUAL_TYPE.equals(payType)) {
                OrderUtil.setMerchantData(merchantData, svo);
                svo.setOrdId(orgOrderId);
                svo.setPgCoId(PgConstants.PAY_PG_KICC);
                svo.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_VBANK);
                svo.setPayId(ecRvo.getShopOrderNo());
                svo.setCstId(SessionUtil.getCstId());
                svo.setShopOrderNo(ecRvo.getShopOrderNo());
                svo.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + ecRvo.getShopOrderNo());
                svo.setAuthorizationId(ecRvo.getAuthorizationId());
                svo.setApprovalReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
            }

            OrderMasterSVO rvo = orderChangePgTransService.kiccPayECResultTrans(svo, checkLogin(), payType);
            result.put("success", rvo != null);
            result.put("ordId", orgOrderId);
            result.put("nextUrl", "orderChangeComplete");
        } catch (RestException e) {
            result.put("ordId", orgOrderId);
            result.put("nextUrl", "orderChangeError");
            result.put("errorMsg", e.getMessage());
            throw new RuntimeException(e);
        }
            return result;
    }

    private Map<String, Object> kiccMcProcess(HttpServletRequest request, String payType, String orgOrderId, Map<String,String> merchantData) throws Exception {
        Map<String, Object> result = new HashMap<>();
        try {
            KiccCertMcRVO mcRvo = orderPgTransService.getKiccMcCertRVO(request, payType);
            String resCd = StringUtils.defaultIfEmpty(mcRvo.getSpResCd(), mcRvo.getResCd());
            String resMsg = StringUtils.defaultIfEmpty(mcRvo.getSpResMsg(), mcRvo.getResMsg());

            if (!"0000".equalsIgnoreCase(resCd)) {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, resMsg);
            }

            KiccCommonAprvTransSVO svo = new KiccCommonAprvTransSVO();
            svo.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB));
            OrderUtil.setMcLoginInfo(svo);

            if (KiccConstants.PAY_PG_KICC_VITUAL_TYPE.equals(payType)) {
                OrderUtil.setMerchantData(merchantData, svo);
                svo.setOrdId(orgOrderId);
                svo.setPgCoId(PgConstants.PAY_PG_KICC);
                svo.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_VBANK);
                svo.setPayId(mcRvo.getShopOrderNo());
                svo.setCstId(SessionUtil.getCstId());
                svo.setShopOrderNo(mcRvo.getShopOrderNo());
                svo.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + mcRvo.getShopOrderNo());
                svo.setAuthorizationId(mcRvo.getAuthorizationId());
                svo.setApprovalReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
            }

            OrderMasterSVO rvo = orderChangePgTransService.kiccPayMCResultTrans(svo, checkLogin(), payType);
            result.put("success", rvo != null);
            result.put("ordId", orgOrderId);
            result.put("nextUrl", "orderChangeComplete");
        } catch (RestException e) {
            result.put("ordId", orgOrderId);
            result.put("nextUrl", "orderChangeError");
            result.put("errorMsg", e.getMessage());
            throw new RuntimeException(e);
        }
        return result;
    }


    @ApiOperation(value = "tossPay 인증완료 및 승인요청", notes = "tossPay 인증완료 및 승인요청을 합니다.",response = Map.class)
    @ApiResponses({
            @ApiResponse(code = 200, message = "tossPay 인증완료 및 승인요청" ,response = Map.class)
    })
    @RequestMapping(value = "/tossPayChangeConfirm")
    @ResponseBody
    public Map<String, Object> tossPayChangeConfirm(@Valid @RequestBody Map<String, Object> requestBody,
                                                    HttpServletRequest request,
                                                    HttpServletResponse response) throws RestException {

        checkLogin();

        String paymentKey = (String) requestBody.get("paymentKey");
        String orderId = (String) requestBody.get("orderId");
        String message = (String) requestBody.get("message");
        Integer amount = Integer.valueOf(requestBody.get("amount").toString());
        String ordId = (String) requestBody.get("ordId");
        String payMethod = (String) requestBody.get("payMethod");
        String resultType = (String) requestBody.get("resultType");



        Map<String, Object> resultMap = new HashMap<>();
        TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO = new TossPayPaymentsApprovalSVO();


        Map<String,String> merchantData = getPayChangeMerchantData(ordId);
        try {

            OrderUtil.setMerchantData(merchantData, tossPayPaymentsApprovalSVO);

            //Email전송시 필요한 Static 정보세팅.
            String isEc = DeviceUtil.getDevice(request);
            if (CodeConstants.EC.equals(isEc)) {
                tossPayPaymentsApprovalSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB));
                OrderUtil.setEcLoginInfo(tossPayPaymentsApprovalSVO);
            }else{
                tossPayPaymentsApprovalSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB));
                OrderUtil.setMcLoginInfo(tossPayPaymentsApprovalSVO);
            }

            // SVO 설정
            tossPayPaymentsApprovalSVO.setPaymentKey(paymentKey);
            tossPayPaymentsApprovalSVO.setOrderId(orderId);
            tossPayPaymentsApprovalSVO.setAmount(amount);
            tossPayPaymentsApprovalSVO.setOrdId(ordId);
            tossPayPaymentsApprovalSVO.setCstId(SessionUtil.getCstId());
            tossPayPaymentsApprovalSVO.setPgCoId(PgConstants.PAY_PG_TOSS);
            tossPayPaymentsApprovalSVO.setPayMnsCtlId(payMethod);
            tossPayPaymentsApprovalSVO.setPayId(orderId);

            // orderId 에서 ordId, payId 분리
            if (StringUtil.isNotEmpty(orderId)) {
                String[] orderIds = orderId.split("-");
                if (orderIds.length == 2) {
                    tossPayPaymentsApprovalSVO.setOrdId(orderIds[0]);
                    tossPayPaymentsApprovalSVO.setPayId(orderIds[1]);
                }
            }

            orderLog.info("tossPayChangeConfirm svo = {}", tossPayPaymentsApprovalSVO);

            // PG 결과 처리
            OrderMasterSVO rvo = orderChangePgTransService.tossPayResultTrans(tossPayPaymentsApprovalSVO);

            if (rvo != null) {
                resultMap.put("ordId", ordId);
                resultMap.put("nextUrl", "orderChangeComplete");
            } else {
                resultMap.put("ordId", ordId);
                resultMap.put("nextUrl", "orderChangeError");
                resultMap.put("errorMsg", "결제 변경 처리에 실패했습니다.");
            }

        } catch (RestException e) {
            orderLog.error("tossPayChangeConfirm error : {}", e.getMessage());
            resultMap.put("errorMsg", e.getMessage());
        }

        return resultMap;
    }

    // merchantData 세팅
    private Map<String, String>  getPayChangeMerchantData(String ordId) throws RestException {
        try {
            MypageOrderRVO tmpRvo = mypageClaimService.selectTmpOrdSeq(ordId);
            MypageOrderRVO wpayLinkCnnRvo = mypageClaimService.selectWpayLinkCnn(String.valueOf(tmpRvo.getTmpOrdSeq()));
            Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(wpayLinkCnnRvo.getWpayLinkCnn());
            LOG.info("merchantData : {}", merchantData);
            return merchantData;
        } catch (RestException e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "merchantData 조회오류");
        }
    }

}
