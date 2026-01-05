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

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.controller.DefaultMCController;
import com.kth.nkshop.emc.common.controller.DefaultWebAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.MypageService;
import com.kth.nkshop.emc.cstord.web.service.OrderPayService;
import com.kth.nkshop.emc.cstord.web.service.OrderPgTransService;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransRVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayTransSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.TestSendEcouponSVO;
import com.kth.nkshop.emtc.domain.ord.inicis.ec.InicisTransECSVO;
import com.kth.nkshop.emtc.domain.ord.inicis.mc.InicisTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.mc.IniPayTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.cert.KiccCertEcRVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.cert.KiccCertMcRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliveryPrdSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderProductSVO;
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
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 주문 결제 관련 API 호출 Controller
 *
 * @author Dorothy
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.07    Dorothy        최초작성
 *      </pre>
 * @since 2019.03.07
 */
@RestController("OrdOrderPayAPIController")
@RequestMapping(value = "/web/api/orderPay")
@Api(value = "/web/api/orderPay", description = "주문 결제 관련 API")
public class OrderPayAPIController extends DefaultWebAPIController {

    /* Logger */
    private static final Logger orderLog = LoggerFactory.getLogger("order.OrderPayAPIController");
    private static final Logger LOG = LoggerFactory.getLogger(OrderPayAPIController.class);

    @Autowired
    private OrderPgTransService orderPgTransService;

    @Autowired
    private OrderPayService orderPayService;

    @Autowired
    private MypageService mypageService;

    @Autowired
    private StaticUrlManager staticUrlManager;

    @Autowired
    private Aes256Cipher aes256Cipher;

    @Value("${ktmembers.inapp.alliancecode:}")
    private String ktmembersWithCode;
    /**
     * 임시테이블 저장및 PG 데이타 조회
     *
     * @param tempOrderSaveSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "임시테이블 저장 및 PG 테이터 조회", notes = "임시테이블 저장 및 PG 데이터를 조회합니다.", response = PgMidInfoRVO.class)
    @RequestMapping(value = "/createTempOrderAndSearchPg")
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과", response = PgMidInfoRVO.class)})
    @ResponseBody
    public PgMidInfoRVO createTempOrderAndSearchPg(@Valid @RequestBody TempOrderSaveSVO tempOrderSaveSVO, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        checkValidation(bindingResult);

        checkLogin();
        orderLog.info("{} createTempOrderAndSearchPg param : {} ", OrderUtil.getOrderLog(request), tempOrderSaveSVO.toString());

        /**
         * mc 일부 기기 쿠키삭제되는 현상으로 인해 리프레쉬 토큰을 던져쿠키가 삭제 됐을시 이 토큰으로 쿠키 재생성 한다
         * PG사 셋팅 할때 getMerchantData 에 암호화해서 삽입하여 전송
         */
        String refreshToken = CommonUtil.getCookie(request, "nkrt");
        tempOrderSaveSVO.setRefreshToken(refreshToken);
        orderLog.info("refreshToken web orderpaycontroller : {}", refreshToken);

        tempOrderSaveSVO.setExempYn(SessionUtil.getEmYn()); //임직원 여부.

        checkValidation(bindingResult);
        if (CodeConstants.ORD_MDA_CD_MOB.equals(tempOrderSaveSVO.getOrdMdaTpCd())) {
            OrderUtil.setMcLoginInfo(tempOrderSaveSVO);
            if (!tempOrderSaveSVO.getDeliveryList().isEmpty()) {
                for (TempOrderDeliverySVO tempOrderDeliverySVO : tempOrderSaveSVO.getDeliveryList()) {
                    OrderUtil.setMcLoginInfo(tempOrderDeliverySVO);
                    if (tempOrderDeliverySVO.getProductList() != null && tempOrderDeliverySVO.getProductList().size() > 0) {
                        for (TempOrderDeliveryPrdSVO tempOrderDeliveryPrdSVO : tempOrderDeliverySVO.getProductList()) {
                            OrderUtil.setMcLoginInfo(tempOrderDeliveryPrdSVO);
                        }
                    }
                }
            }
        } else {
            OrderUtil.setLoginInfo(tempOrderSaveSVO);
            if (!tempOrderSaveSVO.getDeliveryList().isEmpty()) {
                for (TempOrderDeliverySVO tempOrderDeliverySVO : tempOrderSaveSVO.getDeliveryList()) {
                    OrderUtil.setLoginInfo(tempOrderDeliverySVO);
                    if (tempOrderDeliverySVO.getProductList() != null && tempOrderDeliverySVO.getProductList().size() > 0) {
                        for (TempOrderDeliveryPrdSVO tempOrderDeliveryPrdSVO : tempOrderDeliverySVO.getProductList()) {
                            OrderUtil.setLoginInfo(tempOrderDeliveryPrdSVO);
                        }
                    }
                }
            }
        }

        //tempOrderSaveSVO.setIpAddr(StringUtil.getMaskingIp());
        tempOrderSaveSVO.setIpAddr(OrderUtil.getMaskingClientIp(request));    // 기존 StringUtil이 아닌 OrderUtil에서 마스킹된 client ip 정보 가져오도록 변경 2022-06-20 by Andrew Kim

        // 페이북 여부 
        String payboocYn = CodeConstants.YN_N;
        String ktmembersYn = CodeConstants.YN_N;
        String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
        if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
            payboocYn = CodeConstants.YN_Y;
            //페이북 머니 여부
            tempOrderSaveSVO.getPgMidInfoSVO().setPayboocMoneyPayYn(CommonUtil.getCookie(request, SessionUtil.PAYBOOCMONEYPAYYN));
        }
        tempOrderSaveSVO.setPayboocYn(payboocYn);

        if (StringUtil.isNotEmpty(allianceCode) && ktmembersWithCode.equals(allianceCode)) {
            ktmembersYn = CodeConstants.YN_Y;
            //페이북 머니 여부
            tempOrderSaveSVO.getPgMidInfoSVO().setKtmembersYn(CodeConstants.YN_Y);
        }
        tempOrderSaveSVO.setKtmembersYn(ktmembersYn);

        PgMidInfoRVO pgMidInfoRVO = orderPayService.createTempOrderAndSearchPg(tempOrderSaveSVO);
        orderLog.info("{} orderSheet return : {} ", OrderUtil.getOrderLog(request), pgMidInfoRVO.toString());
        return pgMidInfoRVO;
    }

    /**
     * 적립금 조회.
     *
     * @param orderVo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "적립금 조회", notes = "적립금을 조회합니다.", response = SavePointSummaryRVO.class)
    @RequestMapping(value = "/getSummarySavePoint")
    @ApiResponses({@ApiResponse(code = 200, message = "적립금 조회결과", response = SavePointSummaryRVO.class)})
    @ResponseBody
    public SavePointSummaryRVO getSummarySavePoint(HttpServletRequest request) throws RestException {
        checkLogin();
        orderLog.info("{} getSummarySavePoint param : {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));

        SavePointSummarySVO svo = new SavePointSummarySVO();

        svo.setCustId(SessionUtil.getCstId());

        SavePointSummaryRVO savePointSummaryRVO = mypageService.getSummarySavePoint(svo);

        orderLog.info("{} orderSheet return : {} ", OrderUtil.getOrderLog(request), savePointSummaryRVO.toString());
        return savePointSummaryRVO;
    }


    @ApiOperation(value = "토스 결제 승인 ", notes = "토스 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.")
    @RequestMapping(value = "/tosspay/confirm")
    @ApiResponses({@ApiResponse(code = 200, message = "토스 결제시 주문정보 생성 및 결제 처리")})
    @ResponseBody
    public Map<String, Object> tosspayConfirm(@Valid @RequestBody Map<String, Object> requestBody
    ) throws ViewException {
        checkLogin();

        String paymentKey = (String) requestBody.get("paymentKey");
        String orderId = (String) requestBody.get("orderId");
        String message = (String) requestBody.get("message");
        Integer amount = Integer.valueOf(requestBody.get("amount").toString());
        String ordId = (String) requestBody.get("ordId");
        String tmpOrdSeq = (String) requestBody.get("tmpOrdSeq");

        orderLog.info("tosspayConfirm paymentKey = {} / orderId : {} / amount : {} / ordId : {}", paymentKey, orderId, amount, ordId);

        TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO = new TossPayPaymentsApprovalSVO();

        Map<String, Object> result = new HashMap<String, Object>();

        try {

            tossPayPaymentsApprovalSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
            tossPayPaymentsApprovalSVO.setPaymentKey(paymentKey);
            tossPayPaymentsApprovalSVO.setOrderId(orderId);
            tossPayPaymentsApprovalSVO.setAmount(amount);
            tossPayPaymentsApprovalSVO.setOrdId(ordId);
            String[] orderIds = orderId.split("-");
            if (orderIds.length == 2) {
                tossPayPaymentsApprovalSVO.setOrdId(orderIds[0]);
                tossPayPaymentsApprovalSVO.setPayId(orderIds[1]);
            }
            OrderUtil.setMcLoginInfo(tossPayPaymentsApprovalSVO);

            orderLog.info("tossPayPaymentsApprovalSVO = {} ", tossPayPaymentsApprovalSVO.toString());
            OrderMasterSVO rvo = this.orderPgTransService.tossPayResultTrans(tossPayPaymentsApprovalSVO);

            result.put("ordId", rvo.getOrdId());
            result.put("cstId", rvo.getCstId());
            result.put("cstNm", rvo.getNonCstNm());
            result.put("cstPhoneNo", rvo.getNonCstPhoneNo());
            result.put("untPrdIds", this.orderPgTransService.getDspPrdtNm(rvo));
            result.put("nextUrl", "orderComplete");

        } catch (RestException e) {
            orderLog.info("tossPayReturnUrl ERROR msg = {} ", e.toString());
            result = new HashMap<String, Object>();
            result.put("nextUrl", "orderError");
            result.put("errorMsg", e.getLocalizedMessage());
            result.put("tmpOrdSeq", tmpOrdSeq);
        }
        return result;
    }


    //주문서에선 이걸 사용
    @ApiOperation(value = "토스 결제 승인 ", notes = "토스 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.")
    @RequestMapping(value = "/tossPayResultTrans/{resultType}")
    @ApiResponses({@ApiResponse(code = 200, message = "토스 결제시 주문정보 생성 및 결제 처리")})
    public void tossPayResultTrans(@PathVariable("resultType") String resultType,  HttpServletRequest request, HttpServletResponse response) throws Exception {
        orderLog.info("{} tossPayResultTrans param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));
        Map<String, Object> result = new HashMap<String, Object>();

        if("fail".equals(resultType)) {
            orderLog.info("tossPayReturnUrl fail");
            result = new HashMap<String, Object>();
            result.put("nextUrl", "orderError");
            result.put("errorMsg", request.getParameter("message"));
            result.put("tmpOrdSeq", request.getParameter("tmpOrdSeq"));
        } else {
            checkLogin();

            String paymentKey =  request.getParameter("paymentKey");
            String orderId = Optional.ofNullable(request.getParameter("orderId")).orElse("");
            String message =  request.getParameter("message");
            Integer amount = Integer.valueOf(Optional.ofNullable(request.getParameter("amount")).orElse("0"));
            String ordId =  request.getParameter("ordId");
            String tmpOrdSeq =  request.getParameter("tmpOrdSeq");

            orderLog.info("tossPayResultTrans paymentKey = {} / orderId : {} / amount : {} / ordId : {}", paymentKey, orderId, amount, ordId);

            TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO = new TossPayPaymentsApprovalSVO();

            try {

                tossPayPaymentsApprovalSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
                tossPayPaymentsApprovalSVO.setPaymentKey(paymentKey);
                tossPayPaymentsApprovalSVO.setOrderId(orderId);
                tossPayPaymentsApprovalSVO.setAmount(amount);
                tossPayPaymentsApprovalSVO.setOrdId(ordId);
                String[] orderIds = orderId.split("-");
                if (orderIds.length == 2) {
                    tossPayPaymentsApprovalSVO.setOrdId(orderIds[0]);
                    tossPayPaymentsApprovalSVO.setPayId(orderIds[1]);
                }
                OrderUtil.setMcLoginInfo(tossPayPaymentsApprovalSVO);

                orderLog.info("tossPayPaymentsApprovalSVO = {} ", tossPayPaymentsApprovalSVO.toString());
                OrderMasterSVO rvo = this.orderPgTransService.tossPayResultTrans(tossPayPaymentsApprovalSVO);

                result.put("ordId", rvo.getOrdId());
                result.put("cstId", rvo.getCstId());
                result.put("cstNm", rvo.getNonCstNm());
                result.put("cstPhoneNo", rvo.getNonCstPhoneNo());
                result.put("untPrdIds", this.orderPgTransService.getDspPrdtNm(rvo));
                result.put("nextUrl", "orderComplete");

            } catch (RestException e) {
                orderLog.info("tossPayReturnUrl ERROR msg = {} ", e.toString());
                result = new HashMap<String, Object>();
                result.put("nextUrl", "orderError");
                result.put("errorMsg", e.getLocalizedMessage());
                result.put("tmpOrdSeq", tmpOrdSeq);
            }
        }

        StringBuilder url = new StringBuilder("/custord/tossPayResultTrans?");
        for (Map.Entry<String, Object> entry : result.entrySet()) {
            String key = URLEncoder.encode(entry.getKey(), "UTF-8");
            String value = URLEncoder.encode(String.valueOf(entry.getValue()), "UTF-8");
            url.append(key).append("=").append(value).append("&");
        }

        if (url.charAt(url.length() - 1) == '&') {
            url.deleteCharAt(url.length() - 1);
        }
        orderLog.info("OrderPayAPIController tossPayResultTrans url = {} ", url.toString());

        //response.sendRedirect(url.toString());
        response.setStatus(HttpServletResponse.SC_FOUND);
        response.setHeader("Location", url.toString());
        response.flushBuffer();
    }

    /**
     * 이니시스 승인 페이지
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "이니시스 승인 페이지", notes = "이니시스 승인 페이지 redirect")
    @RequestMapping(value = "/inicisPayResultTrans")
    @ApiResponses({@ApiResponse(code = 200, message = "이니시스 승인 페이지")})
    public void inicisPayResultTrans(HttpServletRequest request, HttpServletResponse response) throws Exception {
        orderLog.info("{} inicisPayResultTrans param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));

        String isEc = DeviceUtil.getDevice(request);
        Map<String, Object> result = new HashMap<String, Object>();
        if (CodeConstants.EC.equals(isEc)) {
            result = this.inicisECPayResultTrans(request);
        } else {
            result = this.inicisMCPayResultTrans(request);
        }

        StringBuilder url = new StringBuilder("/custord/inicisPayResultTrans?");

        for (Map.Entry<String, Object> entry : result.entrySet()) {
            String key = URLEncoder.encode(entry.getKey(), "UTF-8");
            String value = URLEncoder.encode(String.valueOf(entry.getValue()), "UTF-8");
            url.append(key).append("=").append(value).append("&");
        }

        if (url.charAt(url.length() - 1) == '&') {
            url.deleteCharAt(url.length() - 1);
        }


        orderLog.info("OrderPayAPIController inicisPayResultTrans url = {} ", url.toString());

        //response.sendRedirect(url.toString());
        response.setStatus(HttpServletResponse.SC_FOUND);
        response.setHeader("Location", url.toString());
        response.flushBuffer();
    }

    private Map inicisECPayResultTrans(HttpServletRequest request) throws ViewException {
        orderLog.info("{} inicisECPayResultTrans param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));
        InicisTransECSVO inicisTransECSVO = new InicisTransECSVO();
        Map<String, Object> result = new HashMap<String, Object>();

        try {
            String merchantDataString = aes256Cipher.decrypt(StringUtils.defaultString(request.getParameter("merchantData")));

            Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(merchantDataString);
            LOG.info("merchantData : {}", merchantData);

            inicisTransECSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.

            OrderUtil.setEcLoginInfo(inicisTransECSVO);//세션의 로그인 정보 세팅
            OrderUtil.setMerchantData(merchantData, inicisTransECSVO);//PG에 보낸 고유 kth 파라미터 세팅
            OrderUtil.setTransParam(request, inicisTransECSVO);//PG 에서 보낸 파라미터 세팅

            if (!PgConstants.PAY_PG_EC_INICIS_SUCCESS.equals(inicisTransECSVO.getResultCode())) {
                LOG.info("inicis 결제 인증 에러 : {}  inicisTransECSVO : {}", inicisTransECSVO.getResultMsg(), inicisTransECSVO.toString());
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, inicisTransECSVO.getResultMsg());
            }

            orderLog.info("{} inicisCardReturnUrl iniPayTransECSVO = {} ", OrderUtil.getOrderLog(request), inicisTransECSVO.toString());
            OrderMasterSVO rvo = orderPgTransService.inicisECResultTrans(inicisTransECSVO, checkLogin());

            result.put("ordId", rvo.getOrdId());
            result.put("cstId", rvo.getCstId());
            result.put("cstNm", rvo.getNonCstNm());
            result.put("cstPhoneNo", rvo.getNonCstPhoneNo());

            // KSHOPSR-479 상품 단품 코드+검색어 추가
            String untPrdIds = "";
            for (OrderDeliverySVO deliverySVO : rvo.getOrderDeliveryList()) {
                for (OrderProductSVO prdSVO : deliverySVO.getOrderProductList()) {
                    if (prdSVO.getOrdQty() > 0) {
                        for (int i = 0; i < prdSVO.getOrdQty(); i++) {
                            String srwrVal = StringUtil.defaultString(prdSVO.getSrwrVal(), "");
                            if (!"".equals(srwrVal)) srwrVal = srwrVal.replaceAll(",", " ");
                            if ("".equals(untPrdIds)) {
                                untPrdIds = ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            } else {
                                untPrdIds = untPrdIds + "," + ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            }
                        }
                    }
                }
            }
            result.put("untPrdIds", untPrdIds);
            result.put("nextUrl", "orderComplete");
            result.put("orderSheetType", inicisTransECSVO.getOrderSheetType());
            result.put("rlTotalOrdAmt", inicisTransECSVO.getRlTotalOrdAmt());
        } catch (RestException e) {
            orderLog.info("{} iniPayCardReturnUrl ERROR msg = {} = {} ", OrderUtil.getOrderLog(request), e.toString());
            String resultCode = StringUtil.defaultString(request.getParameter("resultCode"), "");
            if (resultCode.length() > 0 && !PgConstants.PAY_PG_EC_INICIS_SUCCESS.equals(resultCode)) {
                LOG.error("iniPayCardReturnUrl resultMsg : {}, iniPayTransECSVO : {} ", StringUtil.defaultString(request.getParameter("resultMsg"), ""), inicisTransECSVO.toString());
            }
            result = new HashMap<String, Object>();
            result.put("nextUrl", "orderError");
            result.put("errorMsg", e.getLocalizedMessage());
            result.put("tmpOrdSeq", inicisTransECSVO.getTmpOrdSeq());
            result.put("orderSheetType", inicisTransECSVO.getOrderSheetType());
        }

        return result;
    }


    private Map inicisMCPayResultTrans(HttpServletRequest request) throws ViewException {
        orderLog.info("{} inicisMCPayResultTrans param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));

        InicisTransMCSVO inicisTransMCSVO = new InicisTransMCSVO();
        Map<String, Object> result = new HashMap<String, Object>();
        try {
            LOG.info("################## 이니시스 인증완료 ###############");
            LOG.info("P_STATUS : {}", request.getParameter("P_STATUS"));
            LOG.info("P_RMESG1 : {}", request.getParameter("P_RMESG1"));
            LOG.info("P_TID : {}", request.getParameter("P_TID"));
            LOG.info("P_REQ_URL : {}", request.getParameter("P_REQ_URL"));
            LOG.info("P_AMT : {}", request.getParameter("P_AMT"));
            LOG.info("P_NOTI : {}", request.getParameter("P_NOTI"));

            String merchantDataString = aes256Cipher.decrypt(StringUtils.defaultString(request.getParameter("P_NOTI")));
            Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(merchantDataString);

            // 사용자가 취소하면 취소페이지로 이동한다.
            // KSHPSR-3849 결제 에러, 취소 모두 01로 리턴되어 주문 실패 페이지 이동으로 변경
            if ("01".equals(request.getParameter("P_STATUS"))) {
                result.put("errorMsg", StringUtils.defaultString(request.getParameter("P_RMESG1")));
                result.put("tmpOrdSeq", merchantData.get("tmpOrdSeq"));
                result.put("orderSheetType", StringUtils.defaultString(merchantData.get("orderSheetType")));
                LOG.info("merchantData.get orderSheetType : {}", StringUtils.defaultString(merchantData.get("orderSheetType")));

                if(CommonConstants.ORDER_SHEET_TYPE_AP.equals(StringUtils.defaultString(merchantData.get("orderSheetType")))){
                    result.put("nextUrl", "orderCancel");
                }else{
                    result.put("nextUrl", "orderError");
                }
                return result;
            }

            inicisTransMCSVO.setStatus(StringUtils.defaultString(request.getParameter("P_STATUS")));
            inicisTransMCSVO.setRmesg1(StringUtils.defaultString(request.getParameter("P_RMESG1")));
            inicisTransMCSVO.setTid(StringUtils.defaultString(request.getParameter("P_TID")));
            inicisTransMCSVO.setReqUrl(StringUtils.defaultString(request.getParameter("P_REQ_URL")));
            inicisTransMCSVO.setNoti(StringUtils.defaultString(request.getParameter("P_NOTI")));
            inicisTransMCSVO.setAmt(StringUtils.defaultString(request.getParameter("P_AMT")));
            inicisTransMCSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
            //signKey

            OrderUtil.setMcLoginInfo(inicisTransMCSVO);//세션의 로그인 정보 세팅
            OrderUtil.setTransParam(request, inicisTransMCSVO);//PG 에서 보낸 파라미터 세킹
            OrderUtil.setMerchantData(merchantData, inicisTransMCSVO);//PG에 보낸 고유 kth 파라미터 세팅

            /**
             * mc 쿠키 및 세션 삭제되는 오류로 인해 새로 세션 및 쿠키 생성. vo에 setCrstId
             */
            //inicisTransMCSVO.setCstId(checkLogin(inicisTransMCSVO));


            orderLog.info("{} inicisMCPayResultTrans iniPayTransMCSVO = {} ", OrderUtil.getOrderLog(request), inicisTransMCSVO.toString());
            OrderMasterSVO rvo = orderPgTransService.inicisMCResultTrans(inicisTransMCSVO, checkLogin());

            result.put("ordId", rvo.getOrdId());
            result.put("cstId", rvo.getCstId());
            result.put("cstNm", rvo.getNonCstNm());
            result.put("cstPhoneNo", rvo.getNonCstPhoneNo());

            // KSHOPSR-479 상품 단품 코드+검색어 추가
            String untPrdIds = "";
            for (OrderDeliverySVO deliverySVO : rvo.getOrderDeliveryList()) {
                for (OrderProductSVO prdSVO : deliverySVO.getOrderProductList()) {
                    if (prdSVO.getOrdQty() > 0) {
                        for (int i = 0; i < prdSVO.getOrdQty(); i++) {
                            String srwrVal = StringUtil.defaultString(prdSVO.getSrwrVal(), "");
                            if (!"".equals(srwrVal)) srwrVal = srwrVal.replaceAll(",", " ");
                            if ("".equals(untPrdIds)) {
                                untPrdIds = ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            } else {
                                untPrdIds = untPrdIds + "," + ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            }
                        }
                    }
                }
            }
            result.put("untPrdIds", untPrdIds);
            result.put("nextUrl", "orderComplete");
            result.put("orderSheetType", inicisTransMCSVO.getOrderSheetType());
            result.put("rlTotalOrdAmt", inicisTransMCSVO.getRlTotalOrdAmt());
        } catch (RestException e) {
            orderLog.info("{} inicisMCPayResultTrans ERROR msg = {} = {} ", OrderUtil.getOrderLog(request), e.toString());
            result.put("nextUrl", "orderError");
            result.put("errorMsg", e.getLocalizedMessage());
            result.put("tmpOrdSeq", inicisTransMCSVO.getTmpOrdSeq());
            result.put("orderSheetType", inicisTransMCSVO.getOrderSheetType());
        }

        return result;
    }

    /**
     * 스마트로 주문 실패 URL
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "스마트로 주문 실패 URL", notes = "스마트로 주문 실패 URL")
    @RequestMapping(value = "/smilePayCancel")
    @ApiResponses({@ApiResponse(code = 200, message = "스마트로 승인 페이지")})
    public void smilePayCancel(HttpServletRequest request, HttpServletResponse response) throws Exception {
        orderLog.info("{} smilePayCancel param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));

        StringBuilder url = new StringBuilder("/custord/smilePayResultTrans?");

        HashMap<String, Object> result = new HashMap<String, Object>();

        result.put("nextUrl", "orderError");
        result.put("errorMsg", "결제가 취소 되었습니다.");
        result.put("tmpOrdSeq", request.getParameter("tmpOrdSeq"));
        for (Map.Entry<String, Object> entry : result.entrySet()) {
            String key = URLEncoder.encode(entry.getKey(), "UTF-8");
            String value = URLEncoder.encode(String.valueOf(entry.getValue()), "UTF-8");
            url.append(key).append("=").append(value).append("&");
        }

        if (url.charAt(url.length() - 1) == '&') {
            url.deleteCharAt(url.length() - 1);
        }

        //response.sendRedirect(url.toString());
        response.setStatus(HttpServletResponse.SC_FOUND);
        response.setHeader("Location", url.toString());
        response.flushBuffer();

    } //-- end of smilePayCancel() method

    /**
     * 스마트로 승인 페이지
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "스마트로 승인 페이지", notes = "스마트로 승인 페이지 redirect")
    @RequestMapping(value = "/smilePayResultTrans")
    @ApiResponses({@ApiResponse(code = 200, message = "스마트로 승인 페이지")})
    public void smilePayResultTrans(HttpServletRequest request, HttpServletResponse response) throws Exception {
        orderLog.info("{} smilePayResultTrans param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));

        String isEc = DeviceUtil.getDevice(request);
        Map<String, Object> result;
        if (CodeConstants.EC.equals(isEc)) {
            result = this.smilePayECPayResultTrans(request);
        } else {
            result = this.smilePayMCPayResultTrans(request);
        }

        StringBuilder url = new StringBuilder("/custord/smilePayResultTrans?");

        for (Map.Entry<String, Object> entry : result.entrySet()) {
            String key = URLEncoder.encode(entry.getKey(), "UTF-8");
            String value = URLEncoder.encode(String.valueOf(entry.getValue()), "UTF-8");
            url.append(key).append("=").append(value).append("&");
        }

        if (url.charAt(url.length() - 1) == '&') {
            url.deleteCharAt(url.length() - 1);
        }

        //response.sendRedirect(url.toString());
        response.setStatus(HttpServletResponse.SC_FOUND);
        response.setHeader("Location", url.toString());
        response.flushBuffer();

    } //-- end of smilePayResultTrans() method


    private Map smilePayECPayResultTrans(HttpServletRequest request) throws ViewException {
        Map<String, Object> result = new HashMap<String, Object>();
        Map<String, String> merchantData = new HashMap<>();

        try {
            // MallReserved 길이변경에 따라 알파페이에서 사용한 방법으로 처리
            AlphaPayTransSVO alphaPaySVO = new AlphaPayTransSVO();
            alphaPaySVO.setTmpOrdSeq(Integer.parseInt(request.getParameter("tmpOrdSeq")));
            AlphaPayTransRVO transRVO = orderPgTransService.getAlphaPayReqAuthInfo(alphaPaySVO);

            merchantData = OrderUtil.getMerchantDataEncrypt(transRVO.getWpayLinkCnn());
            LOG.info("merchantData : {}", merchantData);

            String methodType = StringUtils.defaultString(request.getParameter("PayMethod"));

            // KSHOPSR-3849 스마트로 결제 실패 시 에러 페이지 이동 처리
            String resultCode = StringUtils.defaultString(request.getParameter("ResultCode"));
            String resultMsg = StringUtils.defaultString(request.getParameter("ResultMsg"));
            try {
                resultMsg = URLDecoder.decode(resultMsg, "UTF-8");
                resultMsg = StringUtils.replaceAll(resultMsg, "\\+", " ");
            } catch (UnsupportedEncodingException e) {
               LOG.warn(e.getMessage(), e);
            }

            orderLog.info("smilePayResultTrans smilePayPcCardTransSVO result msg = {} = {} = {} ", OrderUtil.getOrderLog(request), resultCode, resultMsg);

            if (merchantData == null || merchantData.isEmpty()) {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, resultMsg);
            }

            // KSHOPSR-13162 결제승인시 PG사 변경 방어 처리
            String merchantPgCoId = StringUtils.defaultString(merchantData.get("pgCoId"));
            if (StringUtil.isEmpty(merchantPgCoId) || !PgConstants.PAY_PG_SMILEPAY.equals(merchantPgCoId)) {
                LOG.error(">>>주문번호 :{}, 저장된 PG사 코드:{}", StringUtils.defaultString(merchantData.get("ordId")), merchantPgCoId);
                throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
            }

            OrderMasterSVO rvo = new OrderMasterSVO();
            switch (StringUtils.defaultString(request.getParameter("PayMethod"))) {
                case "CARD":
                    SmilePayCardTransECSVO smilePayPcCardTransSVO = OrderUtil.getSmilePayCardTransSVO(request);
                    smilePayPcCardTransSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
                    OrderUtil.setEcLoginInfo(smilePayPcCardTransSVO);//세션의 로그인 정보 세팅
                    OrderUtil.setMerchantData(merchantData, smilePayPcCardTransSVO);//PG에 보낸 고유 kth 파라미터 세팅

                    orderLog.info("{} smilePayResultTrans smilePayPcCardTransSVO = {} ", OrderUtil.getOrderLog(request), smilePayPcCardTransSVO.toString());
                    rvo = orderPgTransService.smilePayCardResultTrans(smilePayPcCardTransSVO, checkLogin());

                    break;
                case "BANK":
                    SmilePayBankTransECSVO smilePayPcBankTransSVO = OrderUtil.getSmilePayBankTransSVO(request);
                    smilePayPcBankTransSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
                    OrderUtil.setEcLoginInfo(smilePayPcBankTransSVO);//세션의 로그인 정보 세팅
                    OrderUtil.setMerchantData(merchantData, smilePayPcBankTransSVO);//PG에 보낸 고유 kth 파라미터 세팅
                    rvo = orderPgTransService.smilePayBankResultTrans(smilePayPcBankTransSVO, checkLogin());

                    orderLog.info("{} smilePayResultTrans smilePayPcBankTransSVO = {} ", OrderUtil.getOrderLog(request), smilePayPcBankTransSVO.toString());
                    break;
                case "VBANK":
                    SmilePayVbankTransECSVO smilePayPcVbankTransSVO = OrderUtil.getSmilePayVbankTransSVO(request);
                    smilePayPcVbankTransSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
                    OrderUtil.setEcLoginInfo(smilePayPcVbankTransSVO);//세션의 로그인 정보 세팅
                    OrderUtil.setMerchantData(merchantData, smilePayPcVbankTransSVO);//PG에 보낸 고유 kth 파라미터 세팅
                    rvo = orderPgTransService.smilePayVbankResultTrans(smilePayPcVbankTransSVO, checkLogin());

                    orderLog.info("{} smilePayResultTrans smilePayPcVbankTransSVO = {} ", OrderUtil.getOrderLog(request), smilePayPcVbankTransSVO.toString());
                    break;
                case "CELLPHONE":
                    SmilePayCellphoneTransECSVO smilePayCellphoneTransECSVO = OrderUtil.getSmilePayCellphoneTransSVO(request);
                    smilePayCellphoneTransECSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
                    OrderUtil.setEcLoginInfo(smilePayCellphoneTransECSVO);//세션의 로그인 정보 세팅
                    OrderUtil.setMerchantData(merchantData, smilePayCellphoneTransECSVO);//PG에 보낸 고유 kth 파라미터 세팅

                    orderLog.info("{} smilePayResultTrans smilePayCellphoneTransECSVO = {} ", OrderUtil.getOrderLog(request), smilePayCellphoneTransECSVO.toString());
                    rvo = orderPgTransService.smilePayCellphoneResultTrans(smilePayCellphoneTransECSVO, checkLogin());
                    break;
                default:
                    new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "결제 유형이 존재 하지 않습니다.");
                    break;
            }

            result.put("ordId", rvo.getOrdId());
            result.put("cstId", rvo.getCstId());
            result.put("cstNm", rvo.getNonCstNm());
            result.put("cstPhoneNo", rvo.getNonCstPhoneNo());

            // KSHOPSR-479 상품 단품 코드+검색어 추가
            String untPrdIds = "";
            for (OrderDeliverySVO deliverySVO : rvo.getOrderDeliveryList()) {
                for (OrderProductSVO prdSVO : deliverySVO.getOrderProductList()) {
                    if (prdSVO.getOrdQty() > 0) {
                        for (int i = 0; i < prdSVO.getOrdQty(); i++) {
                            String srwrVal = StringUtil.defaultString(prdSVO.getSrwrVal(), "");
                            if (!"".equals(srwrVal)) srwrVal = srwrVal.replaceAll(",", " ");
                            if ("".equals(untPrdIds)) {
                                untPrdIds = ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            } else {
                                untPrdIds = untPrdIds + "," + ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            }
                        }
                    }
                }
            }
            result.put("untPrdIds", untPrdIds);
            result.put("nextUrl", "orderComplete");
        } catch (RestException e) {
            orderLog.info("{} smilePayResultTrans ERROR msg = {} = {} ", OrderUtil.getOrderLog(request), e.toString());
            result = new HashMap<String, Object>();
            result.put("nextUrl", "orderError");
            result.put("errorMsg", e.getLocalizedMessage());
            result.put("tmpOrdSeq", request.getParameter("tmpOrdSeq"));
        }

        return result;
    }

    private Map smilePayMCPayResultTrans(HttpServletRequest request) throws ViewException {
        Map<String, Object> result = new HashMap<String, Object>();

        Map<String, String> merchantData = new HashMap<>();
        OrderMasterSVO rvo = new OrderMasterSVO();

        try {
            // MallReserved 길이변경에 따라 알파페이에서 사용한 방법으로 처리
            AlphaPayTransSVO alphaPaySVO = new AlphaPayTransSVO();
            alphaPaySVO.setTmpOrdSeq(Integer.parseInt(request.getParameter("tmpOrdSeq")));
            AlphaPayTransRVO transRVO = orderPgTransService.getAlphaPayReqAuthInfo(alphaPaySVO);

            merchantData = OrderUtil.getMerchantDataEncrypt(transRVO.getWpayLinkCnn());
            LOG.info("merchantData : {}", merchantData);

            String methodType = StringUtils.defaultString(request.getParameter("PayMethod"));
            LOG.info("methodType : {}", methodType);

            // KSHOPSR-13162 결제승인시 PG사 변경 방어 처리
            String merchantPgCoId = StringUtils.defaultString(merchantData.get("pgCoId"));
            if (StringUtil.isEmpty(merchantPgCoId) || !PgConstants.PAY_PG_SMILEPAY.equals(merchantPgCoId)) {
                LOG.error(">>>주문번호 :{}, 저장된 PG사 코드:{}", StringUtils.defaultString(merchantData.get("ordId")), merchantPgCoId);
                throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
            }

            switch (methodType) {
                case "CARD":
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
                    orderLog.info("{} smilePayResultTrans smilePayCardTransMCSVO = {} ", OrderUtil.getOrderLog(request), smilePayCardTransMCSVO.toString());
                    rvo = orderPgTransService.smilePayCardMcResultTrans(smilePayCardTransMCSVO, checkLogin());

                    break;
                case "BANK":
                    SmilePayBankTransMCSVO smilePayBankTransMCSVO = OrderUtil.getSmilePayBankTransMCSVO(request);
                    smilePayBankTransMCSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
                    OrderUtil.setMcLoginInfo(smilePayBankTransMCSVO);//세션의 로그인 정보 세팅
                    OrderUtil.setMerchantData(merchantData, smilePayBankTransMCSVO);//PG에 보낸 고유 kth 파라미터 세팅

                    orderLog.info("{} smilePayResultTrans smilePayBankTransMCSVO = {} ", OrderUtil.getOrderLog(request), smilePayBankTransMCSVO.toString());
                    rvo = orderPgTransService.smilePayBankMcResultTrans(smilePayBankTransMCSVO, checkLogin());

                    break;
                case "VBANK":
                    SmilePayVbankTransMCSVO smilePayVbankTransMCSVO = OrderUtil.getSmilePayVbankTransMCSVO(request);
                    smilePayVbankTransMCSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
                    OrderUtil.setMcLoginInfo(smilePayVbankTransMCSVO);//세션의 로그인 정보 세팅
                    OrderUtil.setMerchantData(merchantData, smilePayVbankTransMCSVO);//PG에 보낸 고유 kth 파라미터 세팅

                    orderLog.info("{} smilePayResultTrans smilePayVbankTransMCSVO = {} ", OrderUtil.getOrderLog(request), smilePayVbankTransMCSVO.toString());
                    rvo = orderPgTransService.smilePayVbankMcResultTrans(smilePayVbankTransMCSVO, checkLogin());

                    break;
                case "CELLPHONE":
                    SmilePayCellphoneTransMCSVO smilePayCellphoneTransMCSVO = OrderUtil.getSmilePayCellphoneTransMCSVO(request);
                    smilePayCellphoneTransMCSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
                    OrderUtil.setMcLoginInfo(smilePayCellphoneTransMCSVO);//세션의 로그인 정보 세팅
                    OrderUtil.setMerchantData(merchantData, smilePayCellphoneTransMCSVO);//PG에 보낸 고유 kth 파라미터 세팅

                    orderLog.info("{} smilePayResultTrans smilePayCellphoneTransMCSVO = {} ", OrderUtil.getOrderLog(request), smilePayCellphoneTransMCSVO.toString());
                    rvo = orderPgTransService.smilePayCellphoneMcResultTrans(smilePayCellphoneTransMCSVO, checkLogin());

                    break;
                default:
                    throw new ViewException(HttpStatus.BAD_REQUEST, "파라미터 오류입니다.");
            }

            result.put("ordId", rvo.getOrdId());
            result.put("cstId", rvo.getCstId());
            result.put("cstNm", rvo.getNonCstNm());
            result.put("cstPhoneNo", rvo.getNonCstPhoneNo());

            // KSHOPSR-479 상품 단품 코드+검색어 추가
            String untPrdIds = "";
            for (OrderDeliverySVO deliverySVO : rvo.getOrderDeliveryList()) {
                for (OrderProductSVO prdSVO : deliverySVO.getOrderProductList()) {
                    if (prdSVO.getOrdQty() > 0) {
                        for (int i = 0; i < prdSVO.getOrdQty(); i++) {
                            String srwrVal = StringUtil.defaultString(prdSVO.getSrwrVal(), "");
                            if (!"".equals(srwrVal)) srwrVal = srwrVal.replaceAll(",", " ");
                            if ("".equals(untPrdIds)) {
                                untPrdIds = ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            } else {
                                untPrdIds = untPrdIds + "," + ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            }
                        }
                    }
                }
            }
            result.put("untPrdIds", untPrdIds);
            result.put("nextUrl", "orderComplete");
        } catch (RestException e) {
            orderLog.info("{} smilePayResultTrans ERROR msg = {} = {} ", OrderUtil.getOrderLog(request), e.toString());
            result = new HashMap<String, Object>();

            result.put("nextUrl", "orderError");
            result.put("errorMsg", e.getLocalizedMessage());
            result.put("tmpOrdSeq", merchantData.get("tmpOrdSeq"));
        }

        return result;
    }


    /**
     * KICC 승인 페이지
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "KICC 승인 페이지", notes = "KICC 승인 페이지 redirect")
    @RequestMapping(value = "/kiccPayResultTrans/{payType}")
    @ApiResponses({@ApiResponse(code = 200, message = "KICC 승인 페이지")})
    public void kiccResultTrans(HttpServletRequest request, HttpServletResponse response, @PathVariable String payType, @RequestParam(name = "tmpOrdSeq", required = false) String tmpOrdSeq, @RequestParam(name = "orgOrderId", required = false) String orgOrderId) throws Exception {
        orderLog.info("{} kiccResultTrans param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));

        String isEc = DeviceUtil.getDevice(request);
        Map<String, Object> result;
        if (CodeConstants.EC.equals(isEc)) {
            result = this.kiccECPayResultTrans(request, payType, tmpOrdSeq, orgOrderId);
        } else {
            result = this.kiccMCPayResultTrans(request, payType, tmpOrdSeq, orgOrderId);
        }

        StringBuilder url = new StringBuilder("/custord/payResultTrans?");

        for (Map.Entry<String, Object> entry : result.entrySet()) {
            String key = URLEncoder.encode(entry.getKey(), "UTF-8");
            String value = URLEncoder.encode(String.valueOf(entry.getValue()), "UTF-8");
            url.append(key).append("=").append(value).append("&");
        }

        if (url.charAt(url.length() - 1) == '&') {
            url.deleteCharAt(url.length() - 1);
        }

        response.setStatus(HttpServletResponse.SC_FOUND);
        response.setHeader("Location", url.toString());
        response.flushBuffer();

//        response.sendRedirect(url.toString());

    }


    private Map kiccECPayResultTrans(HttpServletRequest request, String payType, String tmpOrdSeq, String orgOrderId) throws ViewException {
        Map<String, Object> result = new HashMap<String, Object>();
        KiccCertEcRVO kiccCertEcRVO = new KiccCertEcRVO();

        try {
            LOG.info(">>>>>>>>>>>>>[EC]  {} kiccPayReturnUrl param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));
            //OrderUtil.setTransParam(request, kiccCertEcRVO);//주문번호 세팅 카카오페이의 경우 추가적으로 필드명이 달라서 set 해야함
            // payType 별 Parameter Mapping
            kiccCertEcRVO = this.orderPgTransService.getKiccEcCertRVO(request, payType);
            String resCd = StringUtils.isEmpty(kiccCertEcRVO.getEpResCd()) ? kiccCertEcRVO.getResCd() : kiccCertEcRVO.getEpResCd();
            String resMsg = StringUtils.isEmpty(kiccCertEcRVO.getEpResMsg()) ? kiccCertEcRVO.getResMsg() : kiccCertEcRVO.getEpResMsg();

            //PC에서 개발자모드로 PG창을 열면 MC가 아닌 EC로 판단한다.
            // + 그래서 EC의 resCd, resMsg가  null이면 화면 노출용으로 resMsg를 MC꺼로 한번 더 체크 한다,
            if(resCd == null  && resMsg == null){
                KiccCertMcRVO kiccCertMcRVO = this.orderPgTransService.getKiccMcCertRVO(request, payType);
                resCd = StringUtils.isEmpty(kiccCertMcRVO.getSpResCd()) ? kiccCertMcRVO.getResCd() : kiccCertMcRVO.getSpResCd();
                resMsg = StringUtils.isEmpty(kiccCertMcRVO.getSpResMsg()) ? kiccCertMcRVO.getResMsg() : kiccCertMcRVO.getSpResMsg();
            }

            if (!"0000".equalsIgnoreCase(resCd)) {
                // kicc 카카오페이 등은 [USER] 이런식 으로 코드를 Message 에 넣어서 반환 넣는다 제거 안하면 노출 안됨 2023-08-20
                if(resMsg != null) {
                    resMsg = URLDecoder.decode(resMsg, String.valueOf(StandardCharsets.UTF_8));
                    Integer start = resMsg.indexOf("[");
                    Integer end = resMsg.indexOf("]");
                    if (start > -1 && end > -1) resMsg = resMsg.replace(resMsg.substring(start, end), "");
                    resMsg = resMsg.replace("[", "").replace("]", "");
                }
                result.put("nextUrl", "orderError");
                result.put("errorMsg", resMsg);
                result.put("tmpOrdSeq", tmpOrdSeq);
//                return mv;
            } else {
            	kiccCertEcRVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
                OrderUtil.setEcLoginInfo(kiccCertEcRVO);//세션의 로그인 정보 세팅
                LOG.info(">>>>이메일 정보 kiccCertEcRVO :{}", kiccCertEcRVO.toString());
                
                /* 가상계좌의 경우 shopOrderId가 payId로 사용하기 때문에 orderId를 세팅 */
                if (KiccConstants.PAY_PG_KICC_VITUAL_TYPE.equals(payType)) {
                    kiccCertEcRVO.setOrgOrderId(orgOrderId);
                    kiccCertEcRVO.setIsVirtual(true);
                } else {
                    kiccCertEcRVO.setIsVirtual(false);
                }
                LOG.debug("#### kiccCertEcRVO : {}  / kiccCertEcRVO.getCstId : {} , cstIfyVal : {}", kiccCertEcRVO.getShopOrderNo(), kiccCertEcRVO.getCstId(), kiccCertEcRVO.getCstIfyVal());
                // 완료Url  Set
                
                OrderMasterSVO rvo = this.orderPgTransService.kiccPayECResultTrans(kiccCertEcRVO, checkLogin(), payType);
                LOG.debug("#### kiccPayReturnUrl : {}", rvo);
                result.put("ordId", rvo.getOrdId());
                result.put("cstId", rvo.getCstId());
                result.put("cstNm", rvo.getNonCstNm());
                result.put("cstPhoneNo", rvo.getNonCstPhoneNo());
                result.put("untPrdIds", this.orderPgTransService.getDspPrdtNm(rvo));
                result.put("nextUrl", "orderComplete");

            }
        } catch (RestException e) {
            orderLog.info("{} kiccPayReturnUrl ERROR msg = {} = {} ", OrderUtil.getOrderLog(request), e.toString());
            result = new HashMap<String, Object>();
            result.put("nextUrl", "orderError");
            result.put("errorMsg", e.getLocalizedMessage());
            result.put("tmpOrdSeq", tmpOrdSeq);
        } catch (UnsupportedEncodingException e) {
            orderLog.info("{} kiccPayReturnUrl ERROR msg = {} = {} ", OrderUtil.getOrderLog(request), e.toString());
            result = new HashMap<String, Object>();
            result.put("nextUrl", "orderError");
            result.put("errorMsg", "일시적 시스템 오류");
            result.put("tmpOrdSeq", tmpOrdSeq);
        }

        return result;
    }

    private Map kiccMCPayResultTrans(HttpServletRequest request, String payType, String tmpOrdSeq, String orgOrderId) throws ViewException {
        LOG.info(">>>>>>>>>>>>>[MC]  {} kiccPayReturnUrl param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));

        Map<String, Object> result;
        KiccCertMcRVO kiccCertMcRVO;

        try {
            result = new HashMap<String, Object>();
            orderLog.info("{} kiccPayReturnUrl param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));
            // payType 별 Parameter Mapping
            kiccCertMcRVO = this.orderPgTransService.getKiccMcCertRVO(request, payType);
            String resCd = StringUtils.isEmpty(kiccCertMcRVO.getSpResCd()) ? kiccCertMcRVO.getResCd() : kiccCertMcRVO.getSpResCd();
            String resMsg = StringUtils.isEmpty(kiccCertMcRVO.getSpResMsg()) ? kiccCertMcRVO.getResMsg() : kiccCertMcRVO.getSpResMsg();

            //PC에서 개발자모드로 PG창을 열면 MC가 아닌 EC로 판단한다.
            // + 그래서 EC의 resCd, resMsg가  null이면 화면 노출용으로 resMsg를 MC꺼로 한번 더 체크 한다,
            if(resCd == null  && resMsg == null){
                KiccCertEcRVO kiccCertEcRVO = this.orderPgTransService.getKiccEcCertRVO(request, payType);
                resCd = StringUtils.isEmpty(kiccCertEcRVO.getEpResCd()) ? kiccCertEcRVO.getResCd() : kiccCertEcRVO.getEpResCd();
                resMsg = StringUtils.isEmpty(kiccCertEcRVO.getEpResMsg()) ? kiccCertEcRVO.getResMsg() : kiccCertEcRVO.getEpResMsg();
            }

            if (!"0000".equalsIgnoreCase(resCd)) {
                // kicc 카카오페이 등은 [USER] 이런식 으로 코드를 Message 에 넣어서 반환 넣는다 제거 안하면 노출 안됨 2023-08-20
                resMsg = URLDecoder.decode(resMsg, String.valueOf(StandardCharsets.UTF_8));
                Integer start = resMsg.indexOf("[");
                Integer end = resMsg.indexOf("]");
                if (start > -1 && end > -1) resMsg = resMsg.replace(resMsg.substring(start, end), "");
                resMsg = resMsg.replace("[", "").replace("]", "");
                result.put("nextUrl", "orderPayError");
                result.put("errorMsg", resMsg);
                result.put("tmpOrdSeq", tmpOrdSeq);
            } else {
                kiccCertMcRVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB));
                OrderUtil.setMcLoginInfo(kiccCertMcRVO);
                if (KiccConstants.PAY_PG_KICC_VITUAL_TYPE.equals(payType)) {
                    kiccCertMcRVO.setOrgOrderId(orgOrderId);
                    kiccCertMcRVO.setIsVirtual(true);
                } else kiccCertMcRVO.setIsVirtual(false);

                // 페이북 여부 (STAGE에서 상용으로 호출하기 위한 구분값)
                String payboocYn = CodeConstants.YN_N;
                String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
                if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
                    payboocYn = CodeConstants.YN_Y;
                }

                kiccCertMcRVO.setPayboocYn(payboocYn);

                OrderMasterSVO rvo = this.orderPgTransService.kiccPayMCResultTrans(kiccCertMcRVO, checkLogin(), payType);

                result.put("ordId", rvo.getOrdId());
                result.put("cstId", rvo.getCstId());
                result.put("cstNm", rvo.getNonCstNm());
                result.put("cstPhoneNo", rvo.getNonCstPhoneNo());
                result.put("untPrdIds", this.orderPgTransService.getDspPrdtNm(rvo));
                result.put("nextUrl", "orderComplete");
            }

        } catch (RestException e) {
            orderLog.info("{} kiccPayReturnUrl ERROR msg = {} = {} ", OrderUtil.getOrderLog(request), e.toString());
            result = new HashMap<String, Object>();
            result.put("nextUrl", "orderPayError");
            result.put("errorMsg", e.getLocalizedMessage());
            result.put("tmpOrdSeq", tmpOrdSeq);
        } catch (UnsupportedEncodingException e) {
            orderLog.info("{} kiccPayReturnUrl ERROR msg = {} = {} ", OrderUtil.getOrderLog(request), e.toString());
            result = new HashMap<String, Object>();
            result.put("nextUrl", "orderPayError");
            result.put("errorMsg", "일시적 시스템 오류");
            result.put("tmpOrdSeq", tmpOrdSeq);
        }

        return result;
    }

    /**
     * 전액 포인트 결제시 주문정보 생성 및 결제 처리
     *
     * @param payTransVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "전액 포인트 결제 시 주문정보 생성 및 결제 처리", notes = "전액 포인트로 결제 시 주문정보 생성 및 결제 처리합니다.")
    @RequestMapping(value = "/onlyPointPay")
    @ApiResponses({@ApiResponse(code = 200, message = "전액 포인트 결제 결과")})
    @ResponseBody
    public Map<String, Object> onlyPointPay(@RequestBody TempOrderSaveSVO tempOrderSaveSVO, HttpServletRequest request) throws ViewException {
//        orderLog.info("{} onlyPointPay param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));

        orderLog.info("{} onlyPointPay param : {} ", OrderUtil.getOrderLog(request), tempOrderSaveSVO.toString());

        //mv.setViewName("mc/orderSheet/payReturnUrl");
        Map<String, Object> result = new HashMap<String, Object>();

        PayTransVO payTransVO = new PayTransVO();

        try {
            String merchantDataString = aes256Cipher.decrypt(StringUtils.defaultString(tempOrderSaveSVO.getMerchantData()));
            Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(merchantDataString);
            LOG.info("merchantData : {}", merchantData);

            payTransVO.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_G);
            payTransVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.

            OrderUtil.setMcLoginInfo(payTransVO);//세션의 로그인 정보 세팅
            //OrderUtil.setTransParam(tempOrderSaveSVO, payTransVO);//PG 에서 보낸 파라미터 세팅
            payTransVO.setOrdId(tempOrderSaveSVO.getOrdId());
            OrderUtil.setMerchantData(merchantData, payTransVO);//PG에 보낸 고유 kth 파라미터 세팅

            orderLog.info("{} onlyPointPay payTransVO = {} ", OrderUtil.getOrderLog(request), payTransVO.toString());
            OrderMasterSVO rvo = orderPgTransService.onlyPointPay(payTransVO);

            result.put("ordId", rvo.getOrdId());
            result.put("cstId", rvo.getCstId());
            result.put("cstNm", payTransVO.getNonCstNm());
            result.put("cstPhoneNo", payTransVO.getNonCstPhoneNo());

            // KSHOPSR-479 상품 단품 코드+검색어 추가
            String untPrdIds = "";
            for (OrderDeliverySVO deliverySVO : rvo.getOrderDeliveryList()) {
                for (OrderProductSVO prdSVO : deliverySVO.getOrderProductList()) {
                    if (prdSVO.getOrdQty() > 0) {
                        for (int i = 0; i < prdSVO.getOrdQty(); i++) {
                            String srwrVal = StringUtil.defaultString(prdSVO.getSrwrVal(), "");
                            if (!"".equals(srwrVal)) srwrVal = srwrVal.replaceAll(",", " ");
                            if ("".equals(untPrdIds)) {
                                untPrdIds = ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            } else {
                                untPrdIds = untPrdIds + "," + ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            }
                        }
                    }
                }
            }
            result.put("untPrdIds", untPrdIds);
            result.put("nextUrl", "orderComplete");
        } catch (RestException e) {
            orderLog.info("{} onlyPointPay ERROR msg = {} = {} ", OrderUtil.getOrderLog(request), e.toString());
            result = new HashMap<String, Object>();
            result.put("nextUrl", "orderPayError");
            result.put("errorMsg", e.getLocalizedMessage());
            result.put("tmpOrdSeq", payTransVO.getTmpOrdSeq());
        }
        return result;
    }


    /**
     * 상담상품
     *
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "상담상품 주문시 주문정보 생성 및 결제 처리", notes = "상담상품 주문시임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.")
    @RequestMapping(value = "/orderConsulting")
    @ApiResponses({@ApiResponse(code = 200, message = "상담상품 주문시 주문정보 생성 및 결제 처리")})
    @ResponseBody
    public Map<String, Object> orderConsulting(@RequestBody TempOrderSaveSVO tempOrderSaveSVO, HttpServletRequest request) throws ViewException {
        orderLog.info("{} orderConsulting param = {} ", OrderUtil.getOrderLog(request), tempOrderSaveSVO.toString());

        PayTransVO payTransVO = new PayTransVO();
        Map<String, Object> result = new HashMap<String, Object>();

        try {
            String merchantDataString = aes256Cipher.decrypt(StringUtils.defaultString(tempOrderSaveSVO.getMerchantData()));
            Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(merchantDataString);
            LOG.info("merchantData : {}", merchantData);

            payTransVO.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_C);
            payTransVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.

            OrderUtil.setEcLoginInfo(payTransVO);//세션의 로그인 정보 세팅
            payTransVO.setOrdId(tempOrderSaveSVO.getOrdId());
            OrderUtil.setMerchantData(merchantData, payTransVO);//PG에 보낸 고유 kth 파라미터 세팅

            orderLog.info("{} orderConsulting payTransVO = {} ", OrderUtil.getOrderLog(request), payTransVO.toString());
            OrderMasterSVO rvo = orderPgTransService.orderConsulting(payTransVO, checkLogin());

            result.put("ordId", rvo.getOrdId());
            result.put("cstId", rvo.getCstId());
            result.put("cstNm", rvo.getNonCstNm());
            result.put("cstPhoneNo", rvo.getNonCstPhoneNo());

            // KSHOPSR-479 상품 단품 코드+검색어 추가
            String untPrdIds = "";
            for (OrderDeliverySVO deliverySVO : rvo.getOrderDeliveryList()) {
                for (OrderProductSVO prdSVO : deliverySVO.getOrderProductList()) {
                    if (prdSVO.getOrdQty() > 0) {
                        for (int i = 0; i < prdSVO.getOrdQty(); i++) {
                            String srwrVal = StringUtil.defaultString(prdSVO.getSrwrVal(), "");
                            if (!"".equals(srwrVal)) srwrVal = srwrVal.replaceAll(",", " ");
                            if ("".equals(untPrdIds)) {
                                untPrdIds = ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            } else {
                                untPrdIds = untPrdIds + "," + ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            }
                        }
                    }
                }
            }
            result.put("untPrdIds", untPrdIds);
            result.put("nextUrl", "orderComplete");
        } catch (RestException e) {
            orderLog.info("{} orderConsulting ERROR msg = {} = {} ", OrderUtil.getOrderLog(request), e.toString());
            result = new HashMap<String, Object>();
            result.put("nextUrl", "orderPayError");
            result.put("errorMsg", e.getLocalizedMessage());
            result.put("tmpOrdSeq", payTransVO.getTmpOrdSeq());
        }
        return result;
    }


    /**
     * 네이버페이 승인 페이지
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "네이버페이 승인 페이지", notes = "네이버페이 승인 페이지 redirect")
    @RequestMapping(value = "/naverPayResultTrans")
    @ApiResponses({@ApiResponse(code = 200, message = "네이버페이 승인 페이지")})
    public void naverPayResultTrans(HttpServletRequest request, HttpServletResponse response) throws Exception {
        orderLog.info("{} naverPayResultTrans param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));

        String isEc = DeviceUtil.getDevice(request);
        Map<String, Object> result;
        if (CodeConstants.EC.equals(isEc)) {
            result = this.naverPayECPayResultTrans(request);
        } else {
            result = this.naverPayMCPayResultTrans(request);
        }

        StringBuilder url = new StringBuilder("/custord/naverPayResultTrans?");

        for (Map.Entry<String, Object> entry : result.entrySet()) {
            String key = URLEncoder.encode(entry.getKey(), "UTF-8");
            String value = URLEncoder.encode(String.valueOf(entry.getValue()), "UTF-8");
            url.append(key).append("=").append(value).append("&");
        }

        if (url.charAt(url.length() - 1) == '&') {
            url.deleteCharAt(url.length() - 1);
        }

//        response.sendRedirect(url.toString());
        response.setStatus(HttpServletResponse.SC_FOUND);
        response.setHeader("Location", url.toString());
        response.flushBuffer();

    } //-- end of naverPayResultTrans() method


    private Map naverPayECPayResultTrans(HttpServletRequest request) throws ViewException {
        Map<String, Object> result = new HashMap<String, Object>();

        NaverPayTransSVO naverPayTransSVO = new NaverPayTransSVO();

        try {
            String paymentId = StringUtils.defaultString(request.getParameter("paymentId"));

            if (StringUtil.isEmpty(paymentId)) {
                orderLog.error("naverPayResultTrans 네이버페이 인증완료 실패  paymentId null");
                throw new RestException(HttpStatus.BAD_REQUEST, "네이버페이 인증완료 실패. 다시 시도해 주시기 바랍니다.");
            }

            String merchantDataString = aes256Cipher.decrypt(StringUtils.defaultString(request.getParameter("merchantData")));
            Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(merchantDataString);

            OrderMasterSVO rvo = new OrderMasterSVO();
            naverPayTransSVO.setPaymentId(paymentId);
            naverPayTransSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.

            OrderUtil.setEcLoginInfo(naverPayTransSVO);//세션의 로그인 정보 세팅
            OrderUtil.setMerchantData(merchantData, naverPayTransSVO);//PG에 보낸 고유 kth 파라미터 세팅

            orderLog.info("{} naverPayResultTrans naverPayTransSVO = {} ", OrderUtil.getOrderLog(request), naverPayTransSVO.toString());
            rvo = orderPgTransService.naverPayReturnTrans(naverPayTransSVO, checkLogin());

            result.put("ordId", rvo.getOrdId());
            result.put("cstId", rvo.getCstId());
            result.put("cstNm", rvo.getNonCstNm());
            result.put("cstPhoneNo", rvo.getNonCstPhoneNo());

            // KSHOPSR-479 상품 단품 코드+검색어 추가
            String untPrdIds = "";
            for (OrderDeliverySVO deliverySVO : rvo.getOrderDeliveryList()) {
                for (OrderProductSVO prdSVO : deliverySVO.getOrderProductList()) {
                    if (prdSVO.getOrdQty() > 0) {
                        for (int i = 0; i < prdSVO.getOrdQty(); i++) {
                            String srwrVal = StringUtil.defaultString(prdSVO.getSrwrVal(), "");
                            if (!"".equals(srwrVal)) srwrVal = srwrVal.replaceAll(",", " ");
                            if ("".equals(untPrdIds)) {
                                untPrdIds = ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            } else {
                                untPrdIds = untPrdIds + "," + ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            }
                        }
                    }
                }
            }
            result.put("untPrdIds", untPrdIds);
            result.put("nextUrl", "orderComplete");
        } catch (RestException e) {
            LOG.info("naverPayResultTrans ErrMsg:{}, request: {}", e.getMessage(), OrderUtil.getOrderLog(request));

            result.put("nextUrl", "orderPayError");
            result.put("errorMsg", e.getLocalizedMessage());
            result.put("tmpOrdSeq", naverPayTransSVO.getTmpOrdSeq());
        }

        return result;
    }

    private Map naverPayMCPayResultTrans(HttpServletRequest request) throws ViewException {
        Map<String, Object> result = new HashMap<String, Object>();
        NaverPayTransSVO naverPayTransSVO = new NaverPayTransSVO();

        try {

            String resultCode = StringUtils.defaultString(request.getParameter("resultCode"));
            String resultMessage = StringUtils.defaultString(request.getParameter("resultMessage"));

            // merchantData db에 저장된 값 사용
            AlphaPayTransSVO alphaPaySVO = new AlphaPayTransSVO();
            alphaPaySVO.setTmpOrdSeq(Integer.parseInt(request.getParameter("tmpOrdSeq")));
            AlphaPayTransRVO transRVO = orderPgTransService.getAlphaPayReqAuthInfo(alphaPaySVO);

            Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(transRVO.getWpayLinkCnn());
            LOG.info("merchantData : {}",merchantData);

            if (!"Success".equals(resultCode)) {
                if ("userCancel".equals(resultMessage)) {
                    resultMessage = "네이버 페이 결제를 취소하셨습니다.";
                } else if ("webhookFail".equals(resultMessage)) {
                    resultMessage = "네이버페이 결제 호출이 실패되었습니다.";
                } else if ("paymentTimeExpire".equals(resultMessage)) {
                    resultMessage = "네이버페이 결제 가능한 시간이 지났습니다.";
                } else if ("OwnerAuthFail".equals(resultMessage)) {
                    resultMessage = "타인 명의 카드는 결제가 불가능 합니다.\n회원 본인 명의의 카드로 결제해 주세요.";
                }

                orderLog.error("naverPayResultTrans 네이버 페이 인증완료 실패 : {}", resultMessage);

                result.put("nextUrl", "orderPayError");
                result.put("errorMsg", resultMessage);
                result.put("tmpOrdSeq", merchantData.get("tmpOrdSeq"));
                return result;
            }

            String paymentId = StringUtils.defaultString(request.getParameter("paymentId"));

            if (StringUtil.isEmpty(paymentId)) {
                orderLog.error("naverPayResultTrans 네이버페이 인증완료 실패  paymentId null");

                result.put("nextUrl", "orderPayError");
                result.put("errorMsg", "네이버페이 인증완료 실패");
                return result;
            }

            naverPayTransSVO.setPaymentId(paymentId);
            naverPayTransSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.

            OrderUtil.setMcLoginInfo(naverPayTransSVO);//세션의 로그인 정보 세팅
            OrderUtil.setMerchantData(merchantData, naverPayTransSVO);//PG에 보낸 고유 kth 파라미터 세팅

            OrderMasterSVO rvo = orderPgTransService.naverPayReturnTrans(naverPayTransSVO, checkLogin());

            result.put("ordId", rvo.getOrdId());
            result.put("cstId", rvo.getCstId());
            result.put("cstNm", rvo.getNonCstNm());
            result.put("cstPhoneNo", rvo.getNonCstPhoneNo());

            // KSHOPSR-479 상품 단품 코드+검색어 추가
            String untPrdIds = "";
            for (OrderDeliverySVO deliverySVO : rvo.getOrderDeliveryList()) {
                for (OrderProductSVO prdSVO : deliverySVO.getOrderProductList()) {
                    if (prdSVO.getOrdQty() > 0) {
                        for (int i = 0; i < prdSVO.getOrdQty(); i++) {
                            String srwrVal = StringUtil.defaultString(prdSVO.getSrwrVal(), "");
                            if (!"".equals(srwrVal)) srwrVal = srwrVal.replaceAll(",", " ");
                            if ("".equals(untPrdIds)) {
                                untPrdIds = ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            } else {
                                untPrdIds = untPrdIds + "," + ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            }
                        }
                    }
                }
            }
            result.put("untPrdIds", untPrdIds);
            result.put("nextUrl", "orderComplete");

        } catch (Exception e) {
            LOG.info("naverPayResultTrans ErrMsg:{}, request: {}", e.getMessage(), OrderUtil.getOrderLog(request));

            result = new HashMap<String, Object>();

            result.put("nextUrl", "orderPayError");
            result.put("errorMsg", e.getLocalizedMessage());
            result.put("tmpOrdSeq", naverPayTransSVO.getTmpOrdSeq());
        }

        return result;
    }


    /**
     * 앱카드 인증결과 조회 및 승인요청
     *
     * @param
     * @return
     * @throws
     */
    @ApiOperation(value = "앱카드 인증결과 조회 및 승인요청", notes = "앱카드 인증결과를 조회하고 승인요청합니다.")
    @RequestMapping(value = "/appCardPayApprovalReq")
    @ApiResponses({@ApiResponse(code = 200, message = "앱카드 인증결과 조회 및 승인요청")})
    @ResponseBody
    public Map<String, Object> appCardPayApprovalReq(@RequestBody AppCardPayTransSVO appCardPayTransSVO, HttpServletRequest request) throws ViewException {
        LOG.info(">>>>>>>>>>>>앱카드 인증결과 param:{}", appCardPayTransSVO.toString());
        Map<String, Object> result = new HashMap<String, Object>();

        try {
            LOG.info("{} 앱카드 인증결과 appCardPayApprovalReq param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));

            // MallReserved 조회 - 알파페이에서 사용한 방법으로 처리
            AlphaPayTransSVO alphaPaySVO = new AlphaPayTransSVO();
            alphaPaySVO.setTmpOrdSeq(appCardPayTransSVO.getTmpOrdSeq());
            AlphaPayTransRVO transRVO = orderPgTransService.getAlphaPayReqAuthInfo(alphaPaySVO);

            if (transRVO == null || StringUtil.isEmpty(transRVO.getWpayLinkCnn())) {
                throw new RestException(HttpStatus.BAD_REQUEST, "앱카드 결제 오류입니다.");
            }

            Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(transRVO.getWpayLinkCnn());
            LOG.info("merchantData : {}", merchantData);

            appCardPayTransSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
            OrderUtil.setMerchantData(merchantData, appCardPayTransSVO);//PG에 보낸 고유 kth 파라미터 세팅
            OrderUtil.setMcLoginInfo(appCardPayTransSVO);//세션의 로그인 정보 세팅

            // 앱카드 결제 인증완료 API 호출 및  승인처리 (원클릭인경우에는 승인처리)
            OrderMasterSVO rvo = orderPgTransService.appCardPayReturnTrans(appCardPayTransSVO);

            result.put("ordId", rvo.getOrdId());
            result.put("cstId", rvo.getCstId());
            result.put("cstNm", rvo.getNonCstNm());
            result.put("cstPhoneNo", rvo.getNonCstPhoneNo());

            // KSHOPSR-479 상품 단품 코드+검색어 추가
            String untPrdIds = "";
            for (OrderDeliverySVO deliverySVO : rvo.getOrderDeliveryList()) {
                for (OrderProductSVO prdSVO : deliverySVO.getOrderProductList()) {
                    if (prdSVO.getOrdQty() > 0) {
                        for (int i = 0; i < prdSVO.getOrdQty(); i++) {
                            String srwrVal = StringUtil.defaultString(prdSVO.getSrwrVal(), "");
                            if (!"".equals(srwrVal)) srwrVal = srwrVal.replaceAll(",", " ");
                            if ("".equals(untPrdIds)) {
                                untPrdIds = ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            } else {
                                untPrdIds = untPrdIds + "," + ProductUtil.getSliceUntPrdId(prdSVO.getUntPrdId(), "%7C") + "%7C" + srwrVal;
                            }
                        }
                    }
                }
            }

            result.put("untPrdIds", untPrdIds);
            result.put("nextUrl", "orderComplete");

        } catch (Exception e) {
            LOG.info("appCardPayApprovalReq ErrMsg:{}, request: {}", e.getMessage(), OrderUtil.getOrderLog(request));

            result = new HashMap<String, Object>();
            result.put("nextUrl", "orderPayError");
            result.put("errorMsg", e.getLocalizedMessage());
        }

        return result;

    } //-- end of appCardPayApprovalReq


    @RequestMapping(value = "/inicisCloseUrl", method = {RequestMethod.GET, RequestMethod.POST})
    public void inicisCloseUrl(HttpServletRequest request, HttpServletResponse response) throws Exception {

        // 캐시 관련 헤더 추가
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<script type=\"text/javascript\">");
        out.println("    parent.INIStdPay.viewOff();");
        out.println("</script>");
        out.flush();
        out.close();
    }

    @RequestMapping(value = "/ecpnTestMmsSend")
    @ResponseBody
    public Map<String, Object> ecpnTestMmsSend(@Valid  @RequestBody TestSendEcouponSVO svo,  HttpServletRequest request, HttpServletResponse response) throws Exception {

        OrderUtil.setLoginInfo(svo);

        return orderPayService.ecpnTestMmsSend(svo);
    }

}
