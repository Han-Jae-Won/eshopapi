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
package com.kth.nkshop.emc.cstord.web.controller.api;

//import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.controller.DefaultWebAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
//import com.kth.nkshop.emc.cstord.web.service.MypageService;
import com.kth.nkshop.emc.cstord.web.service.OrderExchangePgTransService;
//import com.kth.nkshop.emc.cstord.web.service.OrderPayService;
import com.kth.nkshop.emc.cstord.web.service.OrderPgTransService;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransRVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.cert.KiccCertEcRVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.cert.KiccCertMcRVO;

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
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.*;


import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 교환 결제 관련 API 호출 Controller
 *
 * @author taeyong
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025.08.06    taeyong        최초작성
 *      </pre>
 * @since 2025.08.06
 */
@RestController("OrderExchangePayAPIController")
@RequestMapping(value = "/web/api/orderPayExchange")
public class OrderExchangePayAPIController extends DefaultWebAPIController {

    /* Logger */
    private static final Logger orderLog = LoggerFactory.getLogger("order.OrderExchangePayAPIController");
    private static final Logger LOG = LoggerFactory.getLogger(OrderExchangePayAPIController.class);

    @Autowired
    private OrderPgTransService orderPgTransService;

//    @Autowired
//    private OrderPayService orderPayService;
//
//    @Autowired
//    private MypageService mypageService;

    @Autowired
    private StaticUrlManager staticUrlManager;

//    @Autowired
//    private Aes256Cipher aes256Cipher;

    @Autowired
    private OrderExchangePgTransService orderExchangePgTransService;

    @RequestMapping(value = "/tosspay/confirm")
    @ResponseBody
    public Map<String, Object> tosspayConfirm(@Valid @RequestBody Map<String, Object> requestBody
                                            , HttpServletRequest request
                                            , HttpServletResponse response) throws ViewException {
        checkLogin();

        String paymentKey = (String) requestBody.get("paymentKey");
        String orderId = (String) requestBody.get("orderId");
        String message = (String) requestBody.get("message");
        Integer amount = Integer.valueOf(requestBody.get("amount").toString());
        String ordId = (String) requestBody.get("ordId");
        String tmpOrdSeq = (String) requestBody.get("tmpOrdSeq");

        String isEc = DeviceUtil.getDevice(request);

        LOG.info("orderPayExchange tosspayConfirm paymentKey = {} ", paymentKey);
        LOG.info("orderPayExchange tosspayConfirm orderId = {} ", orderId);
        LOG.info("orderPayExchange tosspayConfirm message = {} ", message);
        LOG.info("orderPayExchange tosspayConfirm amount = {} ", amount);
//        LOG.info("orderPayExchange tosspayConfirm resultType = {} ", resultType);
        LOG.info("orderPayExchange tosspayConfirm tmpOrdSeq = {} ", tmpOrdSeq);
        LOG.info("orderPayExchange tosspayConfirm ordId = {} ", ordId);

        TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO = new TossPayPaymentsApprovalSVO();
        Map<String, Object> result = new HashMap<String, Object>();

        try {
            //Email전송시 필요한 Static 정보세팅.
            if (CodeConstants.EC.equals(isEc)) {
                tossPayPaymentsApprovalSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB));
            }else{
                tossPayPaymentsApprovalSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB));
            }

            tossPayPaymentsApprovalSVO.setPaymentKey(paymentKey);
            tossPayPaymentsApprovalSVO.setOrderId(orderId);
            tossPayPaymentsApprovalSVO.setOrdId(ordId);
            tossPayPaymentsApprovalSVO.setExchangeOrdId(orderId);
            tossPayPaymentsApprovalSVO.setAmount(amount);
            String[] orderIds = orderId.split("-");
            if(orderIds.length==2){
                tossPayPaymentsApprovalSVO.setOrdId(orderIds[0]);
                tossPayPaymentsApprovalSVO.setPayId(orderIds[1]);
            }

            //세션의 로그인 정보 세팅
            if (CodeConstants.EC.equals(isEc)) {
                OrderUtil.setEcLoginInfo(tossPayPaymentsApprovalSVO);
            }else{
                OrderUtil.setMcLoginInfo(tossPayPaymentsApprovalSVO);
            }

            tossPayPaymentsApprovalSVO.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_EX);

            LOG.debug("{} orderPayExchange tosspayConfirm tossPayPaymentsApprovalSVO = {} ", tossPayPaymentsApprovalSVO.toString());
            OrderMasterSVO rvo = this.orderExchangePgTransService.tossPayResultTrans(tossPayPaymentsApprovalSVO);

            LOG.info("orderPayExchange tosspayConfirm rvo = {} ", rvo.toString());

            if(rvo != null){
                result.put("ordId", rvo.getOrdId());
                result.put("cstId", rvo.getCstId());
                result.put("cstNm", rvo.getNonCstNm());
                result.put("cstPhoneNo", rvo.getNonCstPhoneNo());
                result.put("nextUrl", "exchangeComplete");
            }else{
                result.put("nextUrl", "orderError");
                result.put("errorMsg", "rvo null");
                result.put("tmpOrdSeq", tmpOrdSeq);
            }

        } catch (RestException e){
            LOG.info("orderPayExchange tosspayConfirm e.getLocalizedMessage() = {} ", e.getLocalizedMessage());
            result = new HashMap<String, Object>();
            result.put("nextUrl", "orderError");
            result.put("errorMsg", e.getLocalizedMessage());
            result.put("tmpOrdSeq", tmpOrdSeq);
        }

        return result;
    }

    /**
     * 스마트로 승인 페이지
     *
     * @param request
     * @return
     */
    @RequestMapping(value = "/smilePayResultTrans")
    public void smilePayResultTrans(HttpServletRequest request, HttpServletResponse response) throws Exception {
        orderLog.info("{} smilePayResultTrans param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));

        String isEc = DeviceUtil.getDevice(request);
        Map<String, Object> result;
        if (CodeConstants.EC.equals(isEc)) {
            result = this.smilePayECPayResultTrans(request);
        } else {
            result = this.smilePayMCPayResultTrans(request);
        }

        LOG.info("OrderExchangePayAPIController smilePayResultTrans result : {}", result);

        StringBuilder url = new StringBuilder("/custord/orderExchange/smilePayResultTrans?");

        for (Map.Entry<String, Object> entry : result.entrySet()) {
            String key = URLEncoder.encode(entry.getKey(), "UTF-8");
            String value = URLEncoder.encode(String.valueOf(entry.getValue()), "UTF-8");
            url.append(key).append("=").append(value).append("&");
        }

        if (url.charAt(url.length() - 1) == '&') {
            url.deleteCharAt(url.length() - 1);
        }

        LOG.info("OrderExchangePayAPIController smilePayResultTrans url.toString() : {}", url.toString());

        response.sendRedirect(url.toString());

    } //-- end of smilePayResultTrans() method


    private Map smilePayECPayResultTrans(HttpServletRequest request) throws ViewException {
        Map<String, Object> result = new HashMap<String, Object>();

        try {
        	/*String merchantDataString = aes256Cipher.decrypt(StringUtils.defaultString(request.getParameter("MallReserved")));
            merchantData = OrderUtil.getMerchantDataEncrypt(merchantDataString);
            */
            // MallReserved 길이변경에 따라 알파페이에서 사용한 방법으로 처리
            AlphaPayTransSVO alphaPaySVO = new AlphaPayTransSVO();
            alphaPaySVO.setTmpOrdSeq(Integer.parseInt(request.getParameter("tmpOrdSeq")));
            AlphaPayTransRVO transRVO = orderPgTransService.getAlphaPayReqAuthInfo(alphaPaySVO);
            LOG.info("OrderExchangePayAPIController smilePayECPayResultTrans transRVO : {}", transRVO);

            Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(transRVO.getWpayLinkCnn());
            LOG.info("OrderExchangePayAPIController smilePayECPayResultTrans merchantData : {}", merchantData);

            String methodType = StringUtils.defaultString(request.getParameter("PayMethod"));
            LOG.info("OrderExchangePayAPIController smilePayECPayResultTrans methodType : {}", methodType);

            OrderMasterSVO rvo = new OrderMasterSVO();
            switch (StringUtils.defaultString(request.getParameter("PayMethod"))){
                case "CARD" :
                    SmilePayCardTransECSVO smilePayPcCardTransSVO = OrderUtil.getSmilePayCardTransSVO(request);
                    smilePayPcCardTransSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
                    OrderUtil.setEcLoginInfo(smilePayPcCardTransSVO);//세션의 로그인 정보 세팅
                    OrderUtil.setMerchantData(merchantData, smilePayPcCardTransSVO);//PG에 보낸 고유 kth 파라미터 세팅
                    rvo = orderExchangePgTransService.smilePayCardResultTrans(smilePayPcCardTransSVO, checkLogin());
                    break;
                case "BANK" :
                    SmilePayBankTransECSVO smilePayPcBankTransSVO = OrderUtil.getSmilePayBankTransSVO(request);
                    smilePayPcBankTransSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
                    OrderUtil.setEcLoginInfo(smilePayPcBankTransSVO);//세션의 로그인 정보 세팅
                    OrderUtil.setMerchantData(merchantData, smilePayPcBankTransSVO);//PG에 보낸 고유 kth 파라미터 세팅
                    rvo = orderExchangePgTransService.smilePayBankResultTrans(smilePayPcBankTransSVO, checkLogin());
                    break;
                case "VBANK" :
                    SmilePayVbankTransECSVO smilePayPcVbankTransSVO = OrderUtil.getSmilePayVbankTransSVO(request);
                    smilePayPcVbankTransSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
                    OrderUtil.setEcLoginInfo(smilePayPcVbankTransSVO);//세션의 로그인 정보 세팅
                    OrderUtil.setMerchantData(merchantData, smilePayPcVbankTransSVO);//PG에 보낸 고유 kth 파라미터 세팅
                    rvo = orderExchangePgTransService.smilePayVbankResultTrans(smilePayPcVbankTransSVO, checkLogin());
                    break;
                case "CELLPHONE" :
                    SmilePayCellphoneTransECSVO smilePayCellphoneTransECSVO = OrderUtil.getSmilePayCellphoneTransSVO(request);
                    smilePayCellphoneTransECSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
                    OrderUtil.setEcLoginInfo(smilePayCellphoneTransECSVO);//세션의 로그인 정보 세팅
                    OrderUtil.setMerchantData(merchantData, smilePayCellphoneTransECSVO);//PG에 보낸 고유 kth 파라미터 세팅
                    rvo =  orderExchangePgTransService.smilePayCellphoneResultTrans(smilePayCellphoneTransECSVO, checkLogin());
                    break;
                default:
                    new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "결제 유형이 존재 하지 않습니다.");
                    break;
            }

            LOG.info("OrderExchangePayAPIController smilePayECPayResultTrans rvo : {}", rvo);

            result.put("ordId",rvo.getClaimOrdId());
            result.put("cstId",rvo.getCstId());
            result.put("cstNm",rvo.getNonCstNm());
            result.put("cstPhoneNo",rvo.getNonCstPhoneNo());
            result.put("payId",rvo.getPayTransVO().getPayId());

            result.put("nextUrl","exchangeComplete");
        }catch (RestException e){
            LOG.debug("#### OrderExchangePayAPIController smilePayECPayResultTrans e.getMessage() : {}", e.getMessage());
            result.put("nextUrl","exchangeCompleteError");
        }

        return result;
    }

    private Map smilePayMCPayResultTrans(HttpServletRequest request) throws ViewException {
        Map<String, Object> result = new HashMap<String, Object>();

        OrderMasterSVO rvo = new OrderMasterSVO();
        try {
        	 /*String merchantDataString = aes256Cipher.decrypt(StringUtils.defaultString(request.getParameter("MallReserved")));
            merchantData = OrderUtil.getMerchantDataEncrypt(merchantDataString);
            */
            // MallReserved 길이변경에 따라 알파페이에서 사용한 방법으로 처리
            AlphaPayTransSVO alphaPaySVO = new AlphaPayTransSVO();
            alphaPaySVO.setTmpOrdSeq(Integer.parseInt(request.getParameter("tmpOrdSeq")));
            AlphaPayTransRVO transRVO = orderPgTransService.getAlphaPayReqAuthInfo(alphaPaySVO);
            LOG.debug("#### OrderExchangePayAPIController smilePayMCPayResultTrans transRVO : {}", transRVO);

            Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(transRVO.getWpayLinkCnn());
            LOG.info("OrderExchangePayAPIController smilePayMCPayResultTrans merchantData : {}",merchantData);

            String methodType = StringUtils.defaultString(request.getParameter("PayMethod"));
            LOG.debug("#### OrderExchangePayAPIController smilePayMCPayResultTrans methodType : {}", methodType);

            switch (methodType){
                case "CARD" :
                    SmilePayCardTransMCSVO smilePayCardTransMCSVO = OrderUtil.getSmilePayCardTransMCSVO(request);
                    smilePayCardTransMCSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
                    OrderUtil.setMcLoginInfo(smilePayCardTransMCSVO);//세션의 로그인 정보 세팅
                    OrderUtil.setMerchantData(merchantData, smilePayCardTransMCSVO);//PG에 보낸 고유 kth 파라미터 세팅

                    // 페이북 여부 (STAGE에서 상용으로 호출하기 위한 구분값)
                    String payboocYn = CodeConstants.YN_N;
                    String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
                    if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
                        payboocYn = CodeConstants.YN_Y;
                    }

                    smilePayCardTransMCSVO.setPayboocYn(payboocYn);

                    rvo = orderExchangePgTransService.smilePayCardMcResultTrans(smilePayCardTransMCSVO, checkLogin());
                    break;
                case "BANK" :
                    SmilePayBankTransMCSVO smilePayBankTransMCSVO = OrderUtil.getSmilePayBankTransMCSVO(request);
                    smilePayBankTransMCSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
                    OrderUtil.setMcLoginInfo(smilePayBankTransMCSVO);//세션의 로그인 정보 세팅
                    OrderUtil.setMerchantData(merchantData, smilePayBankTransMCSVO);//PG에 보낸 고유 kth 파라미터 세팅
                    rvo = orderExchangePgTransService.smilePayBankMcResultTrans(smilePayBankTransMCSVO, checkLogin());
                    break;
                case "VBANK" :
                    SmilePayVbankTransMCSVO smilePayVbankTransMCSVO = OrderUtil.getSmilePayVbankTransMCSVO(request);
                    smilePayVbankTransMCSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
                    OrderUtil.setMcLoginInfo(smilePayVbankTransMCSVO);//세션의 로그인 정보 세팅
                    OrderUtil.setMerchantData(merchantData, smilePayVbankTransMCSVO);//PG에 보낸 고유 kth 파라미터 세팅
                    rvo = orderExchangePgTransService.smilePayVbankMcResultTrans(smilePayVbankTransMCSVO, checkLogin());
                    break;
                case "CELLPHONE" :
                    SmilePayCellphoneTransMCSVO smilePayCellphoneTransMCSVO = OrderUtil.getSmilePayCellphoneTransMCSVO(request);
                    smilePayCellphoneTransMCSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
                    OrderUtil.setMcLoginInfo(smilePayCellphoneTransMCSVO);//세션의 로그인 정보 세팅
                    OrderUtil.setMerchantData(merchantData, smilePayCellphoneTransMCSVO);//PG에 보낸 고유 kth 파라미터 세팅
                    rvo =  orderExchangePgTransService.smilePayCellphoneMcResultTrans(smilePayCellphoneTransMCSVO, checkLogin());
                    break;
                default:
                    throw new ViewException(HttpStatus.BAD_REQUEST, "파라미터 오류입니다.");
            }

            LOG.debug("#### OrderExchangePayAPIController smilePayMCPayResultTrans rvo : {}", rvo);

            result.put("ordId",rvo.getClaimOrdId());
            result.put("cstId",rvo.getCstId());
            result.put("cstNm",rvo.getNonCstNm());
            result.put("cstPhoneNo",rvo.getNonCstPhoneNo());
            result.put("payId",rvo.getPayTransVO().getPayId());

            result.put("nextUrl","exchangeComplete");
        }catch (RestException e){
            LOG.debug("#### OrderExchangePayAPIController smilePayMCPayResultTrans e.getMessage() : {}", e.getMessage());
            result.put("nextUrl","exchangeCompleteError");
        }

        return result;
    }


    /**
     * KICC 승인 페이지
     *
     * @param request
     * @return
     */
    @RequestMapping(value = "/kiccPayResultTrans/{payType}")
    public void kiccResultTrans(HttpServletRequest request, HttpServletResponse response, @PathVariable String payType, @RequestParam(name = "tmpOrdSeq", required = false) String tmpOrdSeq, @RequestParam(name = "orgOrderId", required = false) String orgOrderId) throws Exception {
        orderLog.info("{} inicisPayResultTrans param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));

        String isEc = DeviceUtil.getDevice(request);
        Map<String, Object> result;

        LOG.debug("#### OrderExchangePayAPIController kiccResultTrans payType : {}", payType);
        
        if (CodeConstants.EC.equals(isEc)) {
            result = this.kiccECPayResultTrans(request, payType, tmpOrdSeq, orgOrderId);
        } else {
            result = this.kiccMCPayResultTrans(request, payType, tmpOrdSeq, orgOrderId);
        }

        LOG.debug("#### OrderExchangePayAPIController kiccResultTrans result : {}", result);

        StringBuilder url = new StringBuilder("/custord/orderExchange/payResultTrans?");

        for (Map.Entry<String, Object> entry : result.entrySet()) {
            String key = URLEncoder.encode(entry.getKey(), "UTF-8");
            String value = URLEncoder.encode(String.valueOf(entry.getValue()), "UTF-8");
            url.append(key).append("=").append(value).append("&");
        }

        if (url.charAt(url.length() - 1) == '&') {
            url.deleteCharAt(url.length() - 1);
        }

        LOG.debug("#### OrderExchangePayAPIController kiccResultTrans url.toString() : {}", url.toString());

        response.sendRedirect(url.toString());

    }

    private Map kiccECPayResultTrans(HttpServletRequest request, String payType, String tmpOrdSeq, String orgOrderId) throws ViewException {
        Map<String, Object> result = new HashMap<String, Object>();
        KiccCertEcRVO kiccCertEcRVO = new KiccCertEcRVO();

        try {
            LOG.info("{} OrderExchangePayAPIController kiccECPayResultTrans param = {} ",OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));
            //OrderUtil.setTransParam(request, kiccCertEcRVO);//주문번호 세팅 카카오페이의 경우 추가적으로 필드명이 달라서 set 해야함
            // payType 별 Parameter Mapping
            kiccCertEcRVO = this.orderPgTransService.getKiccEcCertRVO(request,payType);
            String resCd = StringUtils.isEmpty(kiccCertEcRVO.getEpResCd())? kiccCertEcRVO.getResCd() : kiccCertEcRVO.getEpResCd();
            String resMsg = StringUtils.isEmpty(kiccCertEcRVO.getEpResMsg())? kiccCertEcRVO.getResMsg() : kiccCertEcRVO.getEpResMsg();

            LOG.debug("#### OrderExchangePayAPIController kiccECPayResultTrans kiccCertEcRVO : {}", kiccCertEcRVO);
            LOG.info("{} OrderExchangePayAPIController kiccECPayResultTrans resCd = {} ", resCd);
            LOG.info("{} OrderExchangePayAPIController kiccECPayResultTrans resMsg = {} ", resMsg);

            if(!"0000".equalsIgnoreCase(resCd)){
                resMsg = URLDecoder.decode(resMsg, String.valueOf(StandardCharsets.UTF_8));
                Integer start = resMsg.indexOf("[");
                Integer end = resMsg.indexOf("]");
                if (start > -1 && end > -1) resMsg = resMsg.replace(resMsg.substring(start, end), "");
                resMsg = resMsg.replace("[", "").replace("]", "");
                result.put("nextUrl", "exchangeCompleteError");
                LOG.info("{} OrderExchangePayAPIController kiccECPayResultTrans !0000 resMsg = {} ", resMsg);
                result.put("errorMsg", resMsg);
                result.put("tmpOrdSeq", tmpOrdSeq);
            }

            kiccCertEcRVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
            OrderUtil.setEcLoginInfo(kiccCertEcRVO);//세션의 로그인 정보 세팅

            LOG.debug("#### OrderExchangePayAPIController kiccECPayResultTrans kiccCertEcRVO.getShopOrderNo() : {}  / kiccCertEcRVO.getCstId : {} , cstIfyVal : {}", kiccCertEcRVO.getShopOrderNo(), kiccCertEcRVO.getCstId(), kiccCertEcRVO.getCstIfyVal());

            OrderMasterSVO rvo = this.orderExchangePgTransService.kiccPayECResultTrans(kiccCertEcRVO, checkLogin(),payType);
            LOG.debug("#### OrderExchangePayAPIController kiccECPayResultTrans kiccPayReturnUrl : {}", rvo);
            result.put("ordId", rvo.getOrdId());
            result.put("cstId", rvo.getCstId());
            result.put("cstNm", rvo.getNonCstNm());
            result.put("cstPhoneNo", rvo.getNonCstPhoneNo());
            result.put("payId", rvo.getPayTransVO().getPayId());
            result.put("nextUrl", "exchangeComplete");
        }catch (RestException e){
            LOG.error("{} OrderExchangePayAPIController kiccECPayResultTrans kiccPayReturnUrl RestException msg = {} = {} ",OrderUtil.getOrderLog(request), e.toString());

            result.put("nextUrl", "exchangeCompleteError");
            result.put("errorMsg", e.getLocalizedMessage());
            result.put("tmpOrdSeq", kiccCertEcRVO.getEpOrderNo());
        }catch (UnsupportedEncodingException e) {
            LOG.error("{} OrderExchangePayAPIController kiccECPayResultTrans kiccPayReturnUrl UnsupportedEncodingException msg = {} = {} ",OrderUtil.getOrderLog(request), e.toString());

            result = new HashMap<String, Object>();
            result.put("nextUrl", "exchangeCompleteError");
            result.put("errorMsg", "일시적 시스템 오류");
            result.put("tmpOrdSeq", kiccCertEcRVO.getEpOrderNo());
        }

        return result;
    }

    private Map kiccMCPayResultTrans(HttpServletRequest request, String payType, String tmpOrdSeq, String orgOrderId) throws ViewException {
        LOG.info(">>>>>>>>>>>>>[MC]  {} OrderExchangePayAPIController kiccMCPayResultTrans param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));

        Map<String, Object> result;

        KiccCertMcRVO kiccCertMcRVO = new KiccCertMcRVO();

        try {
            result = new HashMap<String, Object>();

            LOG.info("{} OrderExchangePayAPIController kiccMCPayResultTrans param = {}", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));
            OrderUtil.setTransParam(request, kiccCertMcRVO); //PG 에서 보낸 파라미터 할당.
            kiccCertMcRVO = this.orderPgTransService.getKiccMcCertRVO(request, payType); // payType 별 Parameter Mapping
            LOG.debug("#### OrderExchangePayAPIController kiccMCPayResultTrans kiccCertMcRVO : {}", kiccCertMcRVO);

            String resCd = StringUtils.isEmpty(kiccCertMcRVO.getSpResCd())? kiccCertMcRVO.getResCd() : kiccCertMcRVO.getSpResCd();
            String resMsg = StringUtils.isEmpty(kiccCertMcRVO.getSpResMsg())? kiccCertMcRVO.getResMsg() : kiccCertMcRVO.getSpResMsg();
            if(!"0000".equalsIgnoreCase(resCd)){
                resMsg = URLDecoder.decode(resMsg, String.valueOf(StandardCharsets.UTF_8));
                Integer start = resMsg.indexOf("[");
                Integer end = resMsg.indexOf("]");
                if (start > -1 && end > -1) resMsg = resMsg.replace(resMsg.substring(start, end), "");
                resMsg = resMsg.replace("[", "").replace("]", "");
                result.put("nextUrl", "exchangeCompleteError");
                result.put("errorMsg", resMsg);
                LOG.debug("#### OrderExchangePayAPIController kiccMCPayResultTrans !0000 resMsg : {}", resMsg);
                result.put("tmpOrdSeq", tmpOrdSeq);
            }

            kiccCertMcRVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); // Email전송시 필요한 Static 정보세팅.
            OrderUtil.setMcLoginInfo(kiccCertMcRVO);

            // 페이북 여부 (STAGE에서 상용으로 호출하기 위한 구분값)
            String payboocYn = CodeConstants.YN_N;
            String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
            if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
                payboocYn = CodeConstants.YN_Y;
            }

            kiccCertMcRVO.setPayboocYn(payboocYn);

            OrderMasterSVO rvo = this.orderExchangePgTransService.kiccPayMCResultTrans(kiccCertMcRVO, checkLogin(), payType);

            LOG.debug("#### OrderExchangePayAPIController kiccMCPayResultTrans rvo : {}", rvo);
            result.put("ordId", rvo.getOrdId());
            result.put("cstId", rvo.getCstId());
            result.put("cstNm", rvo.getNonCstNm());
            result.put("cstPhoneNo", rvo.getNonCstPhoneNo());
            result.put("payId", rvo.getPayTransVO().getPayId());
            result.put("nextUrl", "exchangeComplete");
        } catch (RestException e) {
            LOG.info("{} OrderExchangePayAPIController kiccMCPayResultTrans RestException msg = {} = {} ",OrderUtil.getOrderLog(request), e.toString());
            result = new HashMap<String, Object>();
            result.put("nextUrl", "exchangeCompleteError");
            result.put("errorMsg", e.getLocalizedMessage());
            result.put("tmpOrdSeq", tmpOrdSeq);
        } catch (UnsupportedEncodingException e) {
            LOG.info("{} OrderExchangePayAPIController kiccMCPayResultTrans UnsupportedEncodingException msg = {} = {} ",OrderUtil.getOrderLog(request), e.toString());
            result = new HashMap<String, Object>();
            result.put("nextUrl", "exchangeCompleteError");
            result.put("errorMsg", "일시적 시스템 오류");
            result.put("tmpOrdSeq", tmpOrdSeq);
        }

        return result;
    }
}
