package com.kth.nkshop.emc.cstord.web.controller.emc;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.kth.nkshop.emc.common.util.CodeConstants.HEADER_CURRENT_CHANNEL;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emtc.domain.cst.mypage.order.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import com.kth.nkshop.emc.common.encrypt.Sha256AlphaPayEncrypt;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.cstord.web.mask.MaskResponse;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.PgConstants;
import com.kth.nkshop.emc.common.util.ProductUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.AlphaPayService;
import com.kth.nkshop.emc.cstord.web.service.MypageAlphaService;
import com.kth.nkshop.emc.cstord.web.service.MypageOrderService;
import com.kth.nkshop.emc.cstord.web.service.MypageService;
import com.kth.nkshop.emc.cstord.web.service.OrderPayService;
import com.kth.nkshop.emc.cstord.web.service.OrderPgTransService;
import com.kth.nkshop.emc.cstord.web.service.PresentOrderService;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransRVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransSVO;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageCodeRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderCashReceiptRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderCashReceiptSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDlvRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderInfoReceiptRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRefundRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderStatusRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderStatusSVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetSVO;
import com.kth.nkshop.emtc.domain.ord.order.PgBankCodeVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderProductSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;


@RestController("OrdMypageOrderEMCController")
@RequestMapping(value = "/web/emc/mypage/order")
@Api(value = "/web/emc/mypage/order", description = "마이페이지주문내역")
public class MypageOrderEMCController extends CustOrdDefaultEMCController {
    private static final Logger LOG = LoggerFactory.getLogger(MypageOrderEMCController.class);
    private static final Logger orderLog = LoggerFactory.getLogger(MypageOrderEMCController.class);

    /* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;

    @Value("${ini.pay.script.domain}")
    private String iniPayScriptDomain;

    @Value("${kcp.pay.script.domain}")
    private String kcpPayScriptDomain;

    @Value("${alphapay.seed.key}")
    private String g_SEEDKEY;

    @Value("${alphapay.seed.iv}")
    private String g_SEEDIV;


    @Autowired
    private MypageService mypageService;

    @Autowired
    private MypageOrderService mypageOrderService;

    @Autowired
    private PresentOrderService presentOrderService;

    @Autowired
    private MypageAlphaService mypageAlphaService;

    @Autowired
    private AlphaPayService alphaPayService;

    @Autowired
    private OrderPayService orderPayService;

    @Autowired
    private OrderPgTransService orderPgTransService;

    @Autowired
    private MessageSource messageSource;

    @Value("${smile.pay.receipt.url}")
    private String smilepayReceiptUrl;

    /**
     * 주문/배송조회 리스트 조회
     *
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "주문/배송조회 리스트 조회", notes = "주문/배송 리스트를 조회합니다.")
    @RequestMapping(value = "/getOrderList")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록")})
    public RestResponse<Map<String, Object>> getOrderList(@RequestBody MypageOrderSVO svo) throws RestException {
        final boolean isLogin = checkLogin();
        CustomModelAndView mv = new CustomModelAndView(staticUrlManager);
        mv.setViewName("ec/mypage/orderPrdList");

//        svo.setCstId(SessionUtil.getCstId());
        svo.setLoginYn(true);
        PagingVO<MypageOrderRVO> orderList = mypageOrderService.getOrderList(svo);

        mv.addObject("orderList", orderList);

        // 프로모션 여부에 따라 툴팁 적용
        Date now = new Date();
        Date startDtm = DateUtil.getDate("20210831235959", "yyyyMMddHHmmss");
        if( now.after( startDtm ) ) {
            mv.addObject("showToolTip", "N");
        }

        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * 주문/배송조회 상태별 주문건수 조회
     *
     * @param request
     * @return
     * @throws ViewException
     */
    @ApiOperation(value = "주문/배송조회 상태별 주문건수 조회", notes = "주문/배송조회 상태별 주문건수를 조회합니다.")
    @RequestMapping(value = "/getOrderStatus")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록")})
    public RestResponse<Map<String, Object>> searchOrderStatus(@RequestBody MypageOrderStatusSVO svo) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
        mv.setViewName("ec/mypage/orderStatus");

        MypageOrderStatusRVO rvo = mypageOrderService.getOrderStatusCount(svo);

        mv.addObject("schOrdType", svo.getSchOrdType());
        mv.addObject("schOrdStsCd", svo.getSchOrdStsCd());
        mv.addObject("orderStatus", rvo);

        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }
    /**
     * 주문/배송조회 리스트 화면 로드
     *
     * @param request
     * @return
     * @throws ViewException
     */
    @ApiOperation(value = "주문/배송조회 리스트 화면 로드", notes = "주문/배송조회 리스트 화면을 로드합니다.")
    @RequestMapping(value = {"/auth/orderList", "/alliance/orderList"}, method = RequestMethod.GET)
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
    public RestResponse<Map<String, Object>> orderList(HttpServletRequest request) throws ViewException {
        String requestUrl = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);

        CustomModelAndView mv;

        if (requestUrl.contains("/auth/orderList")) {
            // EC 요청
            mv = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
            mv.setViewName("ec/mypage/orderList");
        } else if (requestUrl.contains("/alliance/orderList") &&
                StringUtil.isNotEmpty(allianceCode) &&
                staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
            // PAYBOOC 요청
            mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
            mv.setViewName("mc/paybooc/mypage/payboocOrderList");
        } else {
            // 기본 MC 요청
            mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
            mv.setViewName("mc/mypage/orderList");
        }

        // 파라미터 설정
        String schOrdType = request.getParameter("schOrdType");
        String schOrdStsCd = request.getParameter("schOrdStsCd");

        if (schOrdType == null) {
            schOrdType = "01";
        }

        mv.addObject("cstId", SessionUtil.getCstId());
        mv.addObject("cstNm", SessionUtil.getCstNm());
        mv.addObject("schOrdType", schOrdType);
        mv.addObject("schOrdStsCd", schOrdStsCd);

        // 툴팁 조건 처리
        Date now = new Date();
        Date startDtm = DateUtil.getDate("20210831235959", "yyyyMMddHHmmss");
        if (now.after(startDtm)) {
            mv.addObject("showToolTip", "N");
        }

        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * 주문/배송조회 리스트 조회
     *
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "주문/배송조회 리스트 조회", notes = "주문/배송조회 리스트를 조회합니다.")
    @RequestMapping(value = "/searchOrderList", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록")})
    @MaskResponse
    public RestResponse<Map<String, Object>> searchOrderList(HttpServletRequest request, @RequestBody MypageOrderSVO svo) throws RestException {
        final boolean isLogin = checkLogin();
        CustomModelAndView mv = new CustomModelAndView(staticUrlManager);

        // 요청 경로 확인
        String requestUrl = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);

        if (requestUrl.contains("/getOrderList")) {
            // EC 요청
            mv.setViewName("ec/mypage/orderPrdList");
        } else if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
            // PAYBOOC 요청
            mv.setViewName("mc/paybooc/mypage/payboocOrderPrdList");
        } else {
            // 기본 MC 요청
            mv.setViewName("mc/mypage/orderPrdList");
        }

        LOG.debug("searchOrderList SessionUtil.getCstId()= {} ", SessionUtil.getCstId());
        LOG.debug("searchOrderList svo.getCstId()= {} ", svo.getCstId());

        svo.setCstId(SessionUtil.getCstId());
        svo.setLoginYn(isLogin);

        String isAPP = DeviceUtil.isAPP(request);
        svo.setIsApp(isAPP);

        // 주문 목록 조회
        PagingVO<MypageOrderRVO> orderList = mypageOrderService.getOrderList(svo);
        mv.addObject("orderList", orderList);

        // 툴팁 노출 여부
        Date now = new Date();
        Date startDtm = DateUtil.getDate("20210831235959", "yyyyMMddHHmmss");
        if (now.after(startDtm)) {
            mv.addObject("showToolTip", "N");
        }

        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "주문상세", notes = "주문상세를 조회합니다.", response = MypageOrderRVO.class)
    @RequestMapping(value = {"/auth/orderDetail", "/alliance/orderDetail"})
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과", response =  MypageOrderRVO.class)})
    @ResponseBody // JSON 직접 반환
    @MaskResponse
    public MypageOrderRVO orderDetailDirect(HttpServletRequest request) throws ViewException {
        boolean loginYn = checkLogin();
        String ordId = request.getParameter("ordId");
//        String cstId = request.getParameter("cstId");
        String schOrdType = request.getParameter("schOrdType");
        String claimOrdId = request.getParameter("claimOrdId");
        String schPageName = request.getParameter("schPageName");
        String orgCstDlvAddrId = request.getParameter("orgCstDlvAddrId");
        String claimOrdSeq = request.getParameter("claimOrdSeq");
        String ordCnlSeq = request.getParameter("ordCnlSeq");
        String orgOrdSeq = request.getParameter("orgOrdSeq");
        String ordClsfCd = request.getParameter("ordClsfCd");

        MypageOrderDetailSVO svo = new MypageOrderDetailSVO();
        svo.setCstId(SessionUtil.getCstId());
        svo.setOrdId(ordId);

        if (schOrdType != null && !schOrdType.isEmpty()) {
            // String을 List<String>으로 변환해서 세팅
            svo.setSchOrdType(schOrdType);
        }

        svo.setDetailViewYN(CodeConstants.YN_Y);
        svo.setLoginYn(loginYn);
        svo.setOrderPayCtlType("optionChange");
        svo.setClaimOrdId(claimOrdId);
        svo.setSchPageName(schPageName);
        svo.setOrgCstDlvAddrId(orgCstDlvAddrId);
        svo.setClaimOrdSeq(claimOrdSeq);
        svo.setOrdCnlSeq(ordCnlSeq);
        svo.setOrgOrdSeq(orgOrdSeq);
        svo.setOrdClsfCd(ordClsfCd);


        MypageOrderRVO rvo = mypageOrderService.getOrderDetail(svo);

        // 마스킹 제거 (Postman에서 데이터 보려면 주석 처리)
        if (rvo.getDlvList() != null) {
            for (MypageOrderDlvRVO dlvRVO : rvo.getDlvList()) {
                dlvRVO.setCngMblTelno(dlvRVO.getCngMblTelno()); // 마스킹 제거
            }
        }
        // KSHOPSR-19053 address 분리 연락처 필드 및 불필요한 masking 필드 제거 (보안)
        if (rvo.getAddress() != null) {
            rvo.getAddress().setCngMblIfyTelno(null);
            rvo.getAddress().setCngMblTelofTelNo(null);
            rvo.getAddress().setCngMblEchTelNo(null);
            rvo.getAddress().setMaskingCngNm(null);
            rvo.getAddress().setMaskingCngMblTelNo(null);
            rvo.getAddress().setMaskingRnmBscAddr(null);
            rvo.getAddress().setMaskingRnmDtlAddr(null);
        }

        return rvo; // JSON으로 데이터 반환
    }


    /**
     * 주문/배송조회 화면 로드
     *
     * @param request
     * @return
     * @throws ViewException
     */
//    @RequestMapping(value = {"/auth/orderDetail", "/alliance/orderDetail"})
//    public RestResponse<Map<String, Object>> orderDetail(HttpServletRequest request) throws ViewException {
//        boolean loginYn = checkLogin();
//        String requestUrl = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
//        String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
//
//        boolean isEC = requestUrl.contains("/auth/orderDetail") && !requestUrl.contains("/alliance/");
//        CustomModelAndView mv = new CustomModelAndView(loginYn, staticUrlManager, isEC ? getECBasicInfo() : getMCBasicInfo());
//
//        if (!isEC && StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
//            mv.setViewName("mc/paybooc/mypage/payboocOrderDetail");
//        } else {
//            mv.setViewName(isEC ? "ec/mypage/orderDetail" : "mc/mypage/orderDetail");
//        }
//
//        String ordId = request.getParameter("ordId");
//        String historyTarget = StringUtils.defaultString(request.getParameter("historyTarget"));
//
//        MypageOrderDetailSVO svo = new MypageOrderDetailSVO();
//        svo.setCstId(SessionUtil.getCstId());
//        svo.setOrdId(ordId);
//        svo.setDetailViewYN(CodeConstants.YN_Y);
//        svo.setLoginYn(loginYn);
//        svo.setOrderPayCtlType("optionChange");
//
//        MypageOrderRVO rvo = mypageOrderService.getOrderDetail(svo);
//
//        if (rvo.getDlvList() != null) {
//            for (MypageOrderDlvRVO dlvRVO : rvo.getDlvList()) {
//                dlvRVO.setCngMblTelno(StringUtil.getMaskingCPNum(dlvRVO.getCngMblTelno()));
//            }
//        }
//
//        if (isEC && rvo.getAddress() != null && rvo.getAddress().getCstDlvAddrId() != null) {
//            rvo.getAddress().setMaskingCngNm(staticUrlManager.maskingCstNm(rvo.getAddress().getCngNm()));
//            rvo.getAddress().setMaskingCngMblTelNo(staticUrlManager.maskingCPNum(rvo.getAddress().getCngMblTelofTelNo() + rvo.getAddress().getCngMblEchTelNo()));
//            rvo.getAddress().setMaskingRnmBscAddr(staticUrlManager.maskingBscAddr(rvo.getAddress().getRnmBscAddr()));
//            rvo.getAddress().setMaskingRnmDtlAddr(staticUrlManager.maskingStr(rvo.getAddress().getRnmDtlAddr()));
//        }
//
//        RefundAccountRVO refundInfo = Optional.ofNullable(rvo.getRefundInfo())
//                .map(info -> info.getRefundAccount())
//                .orElse(new RefundAccountRVO());
//
//        if (rvo.getPayList() != null) {
//            List<MypageOrderPayRVO> payList = rvo.getPayList();
//            for (MypageOrderPayRVO pay : payList) {
//                if (PgConstants.RFN_FLAG_VAL_VBANK.equals(pay.getPayMnsCtlId()) &&
//                        ("22".equals(pay.getPayStsCd()) || "90".equals(pay.getPayStsCd()))) {
//
//                    if (StringUtils.isNotEmpty(refundInfo.getAcnNo())) {
//                        pay.setPayMnsIdNo(refundInfo.getAcnNo());
//                        pay.setPayMnsIdNm(refundInfo.getBnNm());
//                    } else {
//                        pay.setPayMnsIdNo(pay.getPayMnsIdNo());
//                    }
//                }
//            }
//            rvo.setPayList(payList);
//        }
//
//        if (CommonConstants.ORDER_TYPE_PRESENT.equals(rvo.getOrderType()) &&
//                "02".equals(rvo.getPresentSendType()) &&
//                "10".equals(rvo.getPresentStsCd())) {
//
//            try {
//                String presentShortUrl = presentOrderService.getPresentShortUrl(rvo.getOrdId());
//                rvo.setPresentShortUrl(presentShortUrl);
//            } catch (RestException e) {
//                LOG.error("마이페이지 상세 주문내역에서 선물하기 short Url 조회 실패 , 주문번호 : {}", rvo.getOrdId());
//            }
//
//            Date acceptDate = DateUtil.addDate(rvo.getOrdDtm(), 7);
//            rvo.setAcceptDate(DateUtil.format(acceptDate, "M월 d일"));
//        }
//
//        mv.addObject("orderDetail", rvo);
//        mv.addObject("modify", request.getParameterValues("modify"));
//        mv.addObject("historyTarget", historyTarget);
//
//        Date now = new Date();
//        Date startDtm = DateUtil.getDate("20210831235959", "yyyyMMddHHmmss");
//        if (now.after(startDtm)) {
//            mv.addObject("showToolTip", "N");
//        }
//
//        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
//    }

    /**
     * 반품 현황 조회
     * @param svo :: MypageOrderDeliveryStatusInfoSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "반품 현황 조회", notes = "반품 상품의 배송 현황을 조회합니다.", response = MypageOrderDeliveryDetailsRVO.class)
    @RequestMapping(value = "/orderReturn/deliveryInfo", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "배송조회결과", response =   MypageOrderDeliveryDetailsRVO.class)})
    public RestResponse<MypageOrderDeliveryDetailsRVO> orderReturnDeliveryInfo(@RequestBody MypageOrderDeliveryStatusInfoSVO svo) throws RestException {
        RestResponse<MypageOrderDeliveryDetailsRVO> restResponse = new RestResponse<>();

        restResponse = mypageOrderService.getOrderReturnDeliveryInfo(svo);

        return restResponse;
    }

    /**
     * 교환 현황 조회
     * @param svo :: MypageOrderDeliveryStatusInfoSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "교환 현황 조회", notes = "교환 상품 및 교환 회수 상품의 배송 현황을 조회합니다.", response = MypageOrderDeliveryDetailsRVO.class)
    @RequestMapping(value = "/orderExchange/deliveryInfo", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "배송조회결과", response =   MypageOrderDeliveryDetailsRVO.class)})
    public RestResponse<MypageOrderDeliveryDetailsRVO> orderExchangeDeliveryInfo(@RequestBody MypageOrderDeliveryStatusInfoSVO svo) throws RestException {
        RestResponse<MypageOrderDeliveryDetailsRVO> restResponse = new RestResponse<>();

        try {
            restResponse = mypageOrderService.getOrderExchangeDeliveryInfo(svo);
        } catch (RestException e) {
            throw new RestException(e.getMessage());
        }

        return restResponse;
    }
    /**
     * 주문취소 화면 로드
     *
     * @param request
     * @return
     * @throws ViewException
     */
    @ApiOperation(value = "주문취소화면로드", notes = "주문취소화면을 로드합니다")
    @RequestMapping(value = {"/auth/orderCancel", "/alliance/orderCancel"}, method = RequestMethod.GET)
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
    @MaskResponse
    public RestResponse<Map<String, Object>> orderCancel(HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

        String payboocYn = CodeConstants.YN_N;

        String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
        if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
            payboocYn = CodeConstants.YN_Y;
        }

        mv.addObject("payboocYn", payboocYn);
        mv.setViewName("mc/mypage/orderCancel");

        String csTpCd = "20";
        MypageOrderDetailSVO svo = new MypageOrderDetailSVO();
        svo.setCstId(SessionUtil.getCstId());
        svo.setOrdId(request.getParameter("ordId"));
        if (request.getParameter("ordSeq")!=null) {
            svo.setOrdSeq(request.getParameter("ordSeq"));
        }
        svo.setSchPageName("cancelRequest");

        MypageOrderRVO rvo = mypageOrderService.getOrderDetail(svo);

        //KSHOPSR-7124 [EMC 공통] 주문 취소/교환/반품 시 수량 1개여도 수량 선택해야 하는 이슈
        rvo.setSingleOrderYn("N");
        if(rvo.getProductList() != null && rvo.getProductList().size() == 1 && rvo.getProductList().get(0).getRmQty() == 1) {
            rvo.setSingleOrderYn("Y");
        }

        for (MypageOrderProductRVO prd : rvo.getProductList()) {
            if ("30".equals(prd.getOrdStsCd())) {
                csTpCd = "25";
                break;
            }
        }

        List<MypageCodeRVO> codeList = mypageOrderService.getClaimReasonCode(csTpCd);

        // KSHOPSR-2205 선물하기 인경우 부분취소 불가 처리 , 주문취소시 선물거절 노출(통테2차에서 나온 오류로 DB데이터를 수정하려니 너무 많은 곳 (회원,비회원,E쿠폰,상담,반품,교환등) 수정 필요하여 어쩔수 없이 하드코딩 처리 )
        if (CommonConstants.ORDER_TYPE_PRESENT.equals(rvo.getOrderType())) {
            rvo.setPartCnlPssYn("N");

            MypageCodeRVO presentCode = new MypageCodeRVO();

            presentCode.setCd("200104");
            presentCode.setCdNm("선물거절");

            codeList.add(presentCode);
        }


        mv.addObject("orderDetail", rvo);
        mv.addObject("csCodeList", codeList);    //20:취소,25:출고전취소,92:교환(EMC),91:반품(EMC)

        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * 주문취소 취소/반품 환불금액 조회
     *
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "주문취소 취소/반품 환불금액 조회", notes = "주문취소 시 취소/반품의 환불금액을 조회합니다.")
    @RequestMapping(value = "/orderRefundAmt", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
    @MaskResponse
    public RestResponse<Map<String, Object>> getOrderRefundAmt(@Valid @RequestBody MypageOrderClaimSVO svo, BindingResult bindingResult) throws RestException {
        Map<String, Object> result = new HashMap<>();

        MypageOrderRefundRVO rvo = mypageOrderService.getOrderRefundAmt(svo);

        List<PgBankCodeVO> bankList = new ArrayList<>();

        try {
            bankList = mypageService.getBankList();
        } catch (ViewException e) {
            throw new RestException(e.getMessage());
        }

        result.put("refundDetail", rvo);
        result.put("bankList", bankList);

        return new RestResponse<>(result, HttpStatus.OK, messageSource);
    }

    /**
     * 반품신청 화면 로드
     *
     * @param request
     * @return
     * @throws ViewException
     */
    @ApiOperation(value = "반품신청 화면 로드", notes = "반품신청 화면을 로드합니다.")
    @RequestMapping(value = {"/auth/orderReturn", "/alliance/orderReturn"}, method = RequestMethod.GET)
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
    @MaskResponse
    public RestResponse<Map<String, Object>> orderReturn(HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

        String payboocYn = CodeConstants.YN_N;

        String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
        if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
            payboocYn = CodeConstants.YN_Y;
        }

        mv.addObject("payboocYn", payboocYn);
        mv.setViewName("mc/mypage/orderReturn");


        MypageOrderDetailSVO svo = new MypageOrderDetailSVO();
        svo.setCstId(SessionUtil.getCstId());
        svo.setOrdId(request.getParameter("ordId"));
        svo.setCstDlvAddrId(request.getParameter("cstDlvAddrId"));
        svo.setSchPageName(request.getParameter("schPageName"));

        MypageOrderRVO rvo = mypageOrderService.getOrderDetail(svo);

        //KSHOPSR-7124 [EMC 공통] 주문 취소/교환/반품 시 수량 1개여도 수량 선택해야 하는 이슈
        rvo.setSingleOrderYn("N");
        if(rvo.getProductList() != null && rvo.getProductList().size() == 1 && rvo.getProductList().get(0).getRmQty() == 1 && "Y".equals(rvo.getProductList().get(0).getRtnPssYn())) {
            rvo.setSingleOrderYn("Y");
        }

        if(rvo.getDlvList() != null && rvo.getDlvList().size() > 0) {
            for(MypageOrderDlvRVO dlvRVO : rvo.getDlvList()) {
                dlvRVO.setCngMblTelno(StringUtil.getMaskingCPNum(dlvRVO.getCngMblTelno()));
            }
        }

        if(rvo != null && rvo.getAddress() != null && rvo.getAddress().getCstDlvAddrId() != null) {
            rvo.getAddress().setMaskingCngNm(staticUrlManager.maskingCstNm(rvo.getAddress().getCngNm()));
            rvo.getAddress().setMaskingCngMblTelNo(staticUrlManager.maskingCPNum(rvo.getAddress().getCngMblTelofTelNo()+""+rvo.getAddress().getCngMblEchTelNo()));
            rvo.getAddress().setMaskingRnmBscAddr(staticUrlManager.maskingBscAddr(rvo.getAddress().getRnmBscAddr()));
            rvo.getAddress().setMaskingRnmDtlAddr(staticUrlManager.maskingStr(rvo.getAddress().getRnmDtlAddr()));
        }

        // KSHOPSR-10600 (EMC) 고객 반품 접수 코드 체계에 따른 서비스 개선
        mypageOrderService.getReturnClaimReasonCode(rvo);

        mv.addObject("orderDetail", rvo);

        // KSHOPSR-10600 (EMC) 고객 반품 접수 코드 체계에 따른 서비스 개선
        //mv.addObject("csCodeList", mypageOrderService.getClaimReasonCode("91"));    //20:취소,25:출고전취소,92:교환(EMC),91:반품(EMC)

        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * e쿠폰반품신청 화면 로드
     *
     * @param request
     * @return
     * @throws ViewException
     */
    @ApiOperation(value = "e쿠폰반품신청 화면 로드", notes = "e쿠폰의 반품신청 화면을 로드합니다.")
    @RequestMapping(value = "/auth/orderEcpnReturn", method = RequestMethod.GET)
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
    public RestResponse<Map<String, Object>> orderEpcnReturn(HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        mv.setViewName("mc/mypage/orderEcpnReturn");

        MypageOrderDetailSVO svo = new MypageOrderDetailSVO();
        svo.setCstId(SessionUtil.getCstId());
        svo.setOrdId(request.getParameter("ordId"));
        svo.setOrdSeq(request.getParameter("ordSeq"));

        MypageOrderRVO rvo = mypageOrderService.getOrderDetail(svo);

        List<MypageCodeRVO> codeList = mypageOrderService.getClaimReasonCode("91");

        // KSHOPSR-875 E쿠폰인경우 단순변심,상품불만,제공내용다름만 반품코드 노출되도록 수정
        List<MypageCodeRVO> returnCodeList = new ArrayList<MypageCodeRVO>();
        for (MypageCodeRVO code : codeList) {
            if ("912702".equals(code.getCd()) || "912705".equals(code.getCd()) ||"912706".equals(code.getCd())) {
                // KSHOPSR-1197 E쿠폰 반품 사유 수정
                if ("912702".equals(code.getCd())) {
                    code.setCdNm("상품불만");
                }

                returnCodeList.add(code);
            }
        }

        mv.addObject("orderDetail", rvo);
        mv.addObject("csCodeList", returnCodeList);    //20:취소,25:출고전취소,92:교환(EMC),91:반품(EMC)

        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * 상담취소 화면 로드
     *
     * @param request
     * @return
     * @throws ViewException
     */
    @ApiOperation(value = "상담취소 화면 로드", notes = "상담취소 화면을 로드합니다.")
    @RequestMapping(value = "/auth/counselCancel", method = RequestMethod.GET)
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
    public RestResponse<Map<String, Object>> counselCancel(HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        mv.setViewName("mc/mypage/counselCancel");

        MypageOrderDetailSVO svo = new MypageOrderDetailSVO();
        svo.setCstId(SessionUtil.getCstId());
        svo.setOrdId(request.getParameter("ordId"));

        MypageOrderRVO rvo = mypageOrderService.getOrderDetail(svo);

        mv.addObject("orderDetail", rvo);
        mv.addObject("csCodeList", mypageOrderService.getClaimReasonCode("20"));    //20:취소,25:출고전취소,92:교환(EMC),91:반품(EMC)

        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * 주문교환 화면 로드
     *
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "주문교환 화면 로드", notes = "주문교환 화면을 로드합니다.")
    @RequestMapping(value = {"/auth/orderExchange", "/alliance/orderExchange"}, method = RequestMethod.GET)
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
    public RestResponse<Map<String, Object>> orderExchange(HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

        String payboocYn = CodeConstants.YN_N;

        String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
        if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
            payboocYn = CodeConstants.YN_Y;
        }

        mv.addObject("payboocYn", payboocYn);
        mv.setViewName("mc/mypage/orderExchange");

        String testPgCoId = StringUtils.defaultString(request.getParameter("testPgCoId"));
        mv.addObject("testPgCoId", testPgCoId);

        MypageOrderDetailSVO svo = new MypageOrderDetailSVO();
        svo.setCstId(SessionUtil.getCstId());
        svo.setOrdId(request.getParameter("ordId"));
        svo.setOrdSeq(request.getParameter("ordSeq"));

        MypageOrderRVO rvo = Optional.ofNullable(mypageOrderService.getOrderDetail(svo)).orElse(new MypageOrderRVO());

        //KSHOPSR-7124 [EMC 공통] 주문 취소/교환/반품 시 수량 1개여도 수량 선택해야 하는 이슈
        rvo.setSingleOrderYn("N");
        if(rvo.getProductList() != null && rvo.getProductList().size() == 1 && rvo.getProductList().get(0).getRmQty() == 1 && "Y".equals(rvo.getProductList().get(0).getExnPssYn())) {
            rvo.setSingleOrderYn("Y");
        }

        if(rvo.getDlvList() != null && rvo.getDlvList().size() > 0) {
            for(MypageOrderDlvRVO dlvRVO : rvo.getDlvList()) {
                dlvRVO.setPgCngMblTelno(dlvRVO.getCngMblTelno());    // pg 전달을 위해 마스킹 처리하지 않은 전화번호 세팅 추가 2022-02-08 by Andrew Kim
                dlvRVO.setCngMblTelno(StringUtil.getMaskingCPNum(dlvRVO.getCngMblTelno()));
            }
        }

        if(rvo.getAddress() != null && rvo.getAddress().getCstDlvAddrId() != null) {
            rvo.getAddress().setMaskingCngNm(staticUrlManager.maskingCstNm(rvo.getAddress().getCngNm()));
            rvo.getAddress().setMaskingCngMblTelNo(staticUrlManager.maskingCPNum(rvo.getAddress().getCngMblTelofTelNo()+""+rvo.getAddress().getCngMblEchTelNo()));
            rvo.getAddress().setMaskingRnmBscAddr(staticUrlManager.maskingBscAddr(rvo.getAddress().getRnmBscAddr()));
            rvo.getAddress().setMaskingRnmDtlAddr(staticUrlManager.maskingStr(rvo.getAddress().getRnmDtlAddr()));
        }

        rvo.setExchangeYn("Y");    // 교환 주문 시 마스킹된 전화번호 처리를 위해 교환 여부 추가 2022-02-08 by Andrew Kim

        // 보유 알파포인트 조회
//        AlphaPointSummaryRVO alphaRvo = new AlphaPointSummaryRVO();
//
//        try {
//            AlphaPointSummarySVO alphaSVO = new AlphaPointSummarySVO();
//            alphaSVO.setCstId(SessionUtil.getCstId());
//            alphaRvo = mypageAlphaService.getSummaryAlphaPoint(alphaSVO);
//        } catch (RestException e) {
//            LOG.error(e.getMessage());
//            alphaRvo.setUsePssApnAmt("0");
//        }

//        mv.addObject("usePssAlphaPnAmt", alphaRvo.getUsePssApnAmt());
        mv.addObject("usePssAlphaPnAmt", 0);

        //PG사 도메인 정보 config 정보 set
        mv.addObject("iniPayScriptDomain", iniPayScriptDomain);
        mv.addObject("kcpPayScriptDomain", kcpPayScriptDomain);

        mv.addObject("orderDetail", rvo);
        mv.addObject("csCodeList", mypageOrderService.getClaimReasonCode("92"));    //20:취소,25:출고전취소,92:교환(EMC),91:반품(EMC)

        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * 현금영수증 조회
     *
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "현금영수증 조회", notes = "현금영수증을 조회합니다")
    @RequestMapping(value = "/getOrderReceipt")
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
    public RestResponse<Map<String, Object>> getOrderReceipt(@RequestBody MypageOrderCashReceiptSVO svo, BindingResult bindingResult) throws ViewException {
        final boolean isLogin = checkLogin();

        CustomModelAndView mv = new CustomModelAndView(staticUrlManager);

        if (svo.getCstId() == null) {
            svo.setCstId(SessionUtil.getCstId());
        }

        try {
            MypageOrderCashReceiptRVO rvo = mypageOrderService.getOrderReceipt(svo);

            mv.addObject("orderReceipt", rvo);
        }catch (RestException e){
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR,e.getMessage());
        }


        //스마일페이 영수증 조회URL
        mv.addObject("smilepayReceiptUrl", smilepayReceiptUrl);

//		if("replace".equals(svo.getFlag())){
//			mv.setViewName("ec/mypage/popOrderReceiptInfo");
//		}else{
        mv.setViewName("ec/mypage/popOrderReceipt");
//		}

        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * 카드 영수증 조회
     *
     * @param request
     * @return
     * @throws RestException
     */
//    @RequestMapping(value = "/showCardReceipt")
//    public ModelAndView getOrderReceipt(HttpServletRequest request) throws ViewException {
//        MypageOrderCashReceiptSVO svo = new MypageOrderCashReceiptSVO();
//
//        CustomModelAndView mv = new CustomModelAndView(staticUrlManager, getECBasicInfo());
//
//        String ordId = request.getParameter("ordIdCard");
//        String cstId = request.getParameter("cstIdCard");
//        String flag = request.getParameter("flag");
//
//        svo.setOrdId(ordId);
//        svo.setCstId(cstId);
//        svo.setFlag(flag);
//
//        try {
//            MypageOrderCashReceiptRVO rvo = mypageOrderService.getOrderReceipt(svo);
//
//            if (rvo.getReceiptCount() > 0) {
//
//                for (int i = 0; i < rvo.getReceiptList().size(); i++) {
//                    if (PgConstants.PAY_MNS_CTL_ID_CARD.equals(rvo.getReceiptList().get(i).getPayMnsCtlId()) || PgConstants.RFN_FLAG_VAL_CARD.equals(rvo.getReceiptList().get(i).getPayMnsCtlId())) {
//                        if (rvo.getReceiptList().get(i).getPayMnsIdNo() != null)
//                            rvo.getReceiptList().get(i).setPayMnsIdNo(StringUtil.getMaskingCardNum(rvo.getReceiptList().get(i).getPayMnsIdNo()));
//                    } else if (PgConstants.PAY_MNS_CTL_ID_SAMSUNG.equals(rvo.getReceiptList().get(i).getPayMnsCtlId())) {
//                        if (rvo.getReceiptList().get(i).getPayMnsIdNo() != null) {
//                            String cardNum = rvo.getReceiptList().get(i).getPayMnsIdNo();
//                            StringBuffer maskingCardNum = new StringBuffer();
//                            if (cardNum.length() < 16) {
//                                cardNum = StringUtils.rightPad(cardNum, 16, "*");
//                            }
//                            maskingCardNum = maskingCardNum.append(cardNum.substring(0, 4)).append("-").append(cardNum.substring(4, 8)).append("-****-").append("****");
//
//                            rvo.getReceiptList().get(i).setPayMnsIdNo(maskingCardNum.toString());
//                        }
//                    } else if (PgConstants.PAY_MNS_CTL_ID_KAKAO.equals(rvo.getReceiptList().get(i).getPayMnsCtlId())) {
//                        rvo.getReceiptList().get(i).setPayMnsIdNo("****-****-****-****");
//                    } else if (PgConstants.PAY_MNS_CTL_ID_TOSS.equals(rvo.getReceiptList().get(i).getPayMnsCtlId()) || PgConstants.RFN_FLAG_VAL_TOSS.equals(rvo.getReceiptList().get(i).getPayMnsCtlId())
//                            || PgConstants.PAY_MNS_CTL_ID_PAYCO.equals(rvo.getReceiptList().get(i).getPayMnsCtlId()) || PgConstants.RFN_FLAG_VAL_PAYCO.equals(rvo.getReceiptList().get(i).getPayMnsCtlId())) {
//                        String cardNum = rvo.getReceiptList().get(i).getPayMnsIdNo();
//                        StringBuffer maskingCardNum = new StringBuffer();
//                        if (cardNum.length() < 16) {
//                            cardNum = StringUtils.rightPad(cardNum, 16, "*");
//                        }
//                        maskingCardNum = maskingCardNum.append(cardNum.substring(0, 4)).append("-").append(cardNum.substring(4, 8)).append("-****-").append("****");
//
//                        rvo.getReceiptList().get(i).setPayMnsIdNo(maskingCardNum.toString());
//                    }
//                }
//            }
//
//            mv.addObject("orderReceipt", rvo);
//        } catch (RestException e) {
//            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
//        }
//
//        mv.setViewName("ec/mypage/popCardOrderReceipt");
//
//        return mv;
//    }

    @ApiOperation(value = "현금영수증 조회", notes = "현금영수증을 조회합니다", response = MypageOrderCashReceiptRVO.class)
    @RequestMapping(value = "/showCashReceipt")
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과", response = MypageOrderCashReceiptRVO.class)})
    public RestResponse<MypageOrderCashReceiptRVO> showCashReceipt(@RequestBody MypageOrderCashReceiptSVO svo) throws RestException {
        RestResponse<MypageOrderCashReceiptRVO> restResponse = new RestResponse<>();

        try {
            MypageOrderCashReceiptRVO rvo = mypageOrderService.showCashReceipt(svo);

            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvo);
        } catch (RestException e) {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return restResponse;
    }

    @ApiOperation(value = "현금영수증 상세조회", notes = "현금영수증의 상세정보를 조회합니다.", response = MypageOrderInfoReceiptRVO.class)
    @RequestMapping(value = "/showDetailCashReceipt")
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과", response = MypageOrderInfoReceiptRVO.class)})
    public RestResponse<MypageOrderInfoReceiptRVO> showDetailCashReceipt(@RequestBody MypageOrderCashReceiptSVO svo) throws RestException {
        RestResponse<MypageOrderInfoReceiptRVO> restResponse = new RestResponse<>();

        try {
            MypageOrderInfoReceiptRVO rvo = mypageOrderService.showDetailCashReceipt(svo);
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvo);
        } catch (RestException e) {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage(e.getMessage());
            throw new RestException(e.getMessage());
        }

        return restResponse;
    }

    /**
     * 결제수단변경 화면 로드
     *
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "결제수단변경 화면 로드", notes = "결제수단변경 화면을 로드합니다.")
    @RequestMapping(value = "/auth/payChange", method = RequestMethod.GET)
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
    @MaskResponse
    public RestResponse<Map<String, Object>> payChange(HttpServletRequest request) throws ViewException {
        Map<String, Object> result = new HashMap<>();

        MypageOrderDetailSVO svo = new MypageOrderDetailSVO();
        svo.setCstId(SessionUtil.getCstId());
        svo.setOrdId(request.getParameter("ordId"));
        svo.setOrderPayCtlType("payChange");

        MypageOrderRVO rvo = mypageOrderService.getOrderDetail(svo);

        result.put("iniPayScriptDomain", iniPayScriptDomain);
        result.put("kcpPayScriptDomain", kcpPayScriptDomain);
        result.put("orderDetail", rvo);

        StringBuffer payPrdNm = new StringBuffer();
        if(rvo.getProductList() != null && rvo.getProductList().size() > 0){
            payPrdNm.append(subStrByte(rvo.getProductList().get(0).getPrdNm(), 38));
            if(rvo.getProductList().size() > 1) {
                payPrdNm.append(" 외" + (rvo.getProductList().size()-1));
            }
        }

        String payMnsCtlId = "";
        BigDecimal claimAmt = BigDecimal.ZERO;
        BigDecimal usePnAmt = BigDecimal.ZERO;
        BigDecimal useAPnAmt = BigDecimal.ZERO;
        if(rvo.getPayList() != null && rvo.getPayList().size() > 0){

            if (rvo.getPayList().size() > 3) {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR, "목합결제 결제수단변경 처리 오류");
            }

            for (MypageOrderPayRVO pay : rvo.getPayList()) {
                if ("05".equals(pay.getPayMnsCtlId())) {
                    usePnAmt = pay.getClaimAmt();
                }else if("18".equals(pay.getPayMnsCtlId())) {
                    useAPnAmt = pay.getClaimAmt();
                }else{
                    payMnsCtlId = pay.getPayMnsCtlId();
                    claimAmt = pay.getClaimAmt();
                }
            }
        }

        String cngMblTelno = "";
        String cngNm = "";
        if(rvo.getDlvList() != null && rvo.getDlvList().size() > 0){
            cngMblTelno = rvo.getDlvList().get(0).getCngMblTelno();
            cngNm = rvo.getDlvList().get(0).getCngNm();
        }
        try {
            MypageOrderCashReceiptSVO  receiptSvo = new MypageOrderCashReceiptSVO();
            receiptSvo.setOrdId(request.getParameter("ordId"));
            receiptSvo.setCstId(SessionUtil.getCstId());
            receiptSvo.setCashRcpIseCnlTpCd("1");
            RestResponse<List<MypageOrderInfoReceiptRVO>> receipt = mypageOrderService.selectOrderCashReceipt(receiptSvo);
            result.put("receipt", receipt.getData());
        } catch (RestException e) {
            LOG.error("결제수단 변경 기존 현금영수증 정보조회 실패 , 주문번호 : {}", request.getParameter("ordId"));
        }
        result.put("payPrdNm", OrderUtil.payPrdNmReplace(payPrdNm.toString()));
        result.put("payMnsCtlId", payMnsCtlId);
        result.put("claimAmt", claimAmt);
        result.put("usePnAmt", usePnAmt);
        result.put("useAPnAmt", useAPnAmt);
        result.put("cngMblTelno", cngMblTelno);
        result.put("cngNm", cngNm);
        result.put("sctEmail", SessionUtil.getCstEmail());

        String testPgCoId = StringUtils.defaultString(request.getParameter("testPgCoId"));
        result.put("testPgCoId", testPgCoId);

        return new RestResponse<>(result, HttpStatus.OK, messageSource);
    }

    /**
     * 주문 취소 Error 화면
     *
     * @param
     * @return
     * @exception
     */
    @ApiOperation(value = "주문 취소 오류 화면", notes = "주문 취소 오류 화면 로드")
    @RequestMapping(value = "/orderCancelError")
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
    public ModelAndView orderError(HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

        String cancelMsg = null;
        String ordId = null;
        String errorMsg = null;
        String cstId = null;

        try {
            cancelMsg = StringUtils.defaultString(URLDecoder.decode(request.getParameter("errorMsg"), "UTF-8"));

            String[] msg = cancelMsg.split("\\^");


            if (msg.length > 0 && StringUtil.isNotEmpty(msg[0])) {
                ordId = msg[0];
            }

            if (msg.length > 1 && StringUtil.isNotEmpty(msg[1])) {
                cstId = msg[1];
            }

            if (msg.length > 2 && StringUtil.isNotEmpty(msg[2])) {
                errorMsg = msg[2];
            }
        } catch (Exception e) {
            LOG.error("주문취소 실패오류 페이지 호출시 오류 발생:{}", e);
        }


        mv.addObject("ordId", StringUtils.defaultString(ordId));
        mv.addObject("cstId", StringUtils.defaultString(cstId));
        mv.addObject("errorMsg",StringUtils.defaultString(errorMsg));

        mv.setViewName("mc/mypage/orderCancelError");
        return mv;
    }

    /**
     * 상품상세에서 퀵 결제인증 (알파페이) - app(사용안함)
     *
     * @param
     * @return
     * @exception
     */
    @ApiOperation(value = "상품상세에서 퀵 결제인증", notes = "상품상세에서 퀵 결제 인증을 합니다.")
    @RequestMapping(value = "/auth/appQuickPayAuth")
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
    public ModelAndView appQuickPayAuth(HttpServletRequest request, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws ViewException {
        boolean checkLogin = checkLogin();

        CustomModelAndView mv = new CustomModelAndView(checkLogin, staticUrlManager, getMCBasicInfo());
        boolean result = false;
        try {
            // 필수값 체크
            if (StringUtil.isEmpty(request.getParameter("wpayUserKey"))
                    || StringUtil.isEmpty(request.getParameter("wpayToken"))
                    || StringUtil.isEmpty(request.getParameter("cardCode"))
                    || StringUtil.isEmpty(request.getParameter("tmpOrdSeq"))
            ) {
                throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
            }

            OrderSheetSVO orderSheetSVO = new OrderSheetSVO();
            orderSheetSVO.setAcpWapTpCd("03");
            orderSheetSVO.setTmpOrdSeq(Integer.parseInt(request.getParameter("tmpOrdSeq")));
            orderSheetSVO.setCardCode(request.getParameter("cardCode"));
            orderSheetSVO.setCstId(SessionUtil.getCstId());
            orderSheetSVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());
            orderSheetSVO.setServiceChannel(channel);
            orderSheetSVO.setAppKind(DeviceUtil.getAppKind(request));
            orderSheetSVO.setDeviceType(DeviceUtil.getDeviceDetail(request));
            if (CodeConstants.EC.equals(DeviceUtil.getDevice(request))) {
        		OrderUtil.setEcLoginInfo(orderSheetSVO);
            }else {
            	OrderUtil.setMcLoginInfo(orderSheetSVO);
            }

            TempOrderSaveSVO tmpSvo = alphaPayService.getQuickPayInfo(orderSheetSVO, checkLogin);

            tmpSvo.getPgMidInfoSVO().setWpayToken(request.getParameter("wpayToken"));
            tmpSvo.getPgMidInfoSVO().setWpayUserKey(request.getParameter("wpayUserKey"));
            tmpSvo.getPgMidInfoSVO().setCrcCtlId(request.getParameter("cardCode"));
            tmpSvo.getPgMidInfoSVO().setIntfYn("N");
            tmpSvo.getPgMidInfoSVO().setInttMms(0);
            tmpSvo.getPgMidInfoSVO().setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD);
            tmpSvo.getPgMidInfoSVO().setPrmptPayUseYn(request.getParameter("prmptPayUseYn"));
            tmpSvo.setQuickOrderYN(CodeConstants.YN_Y); // 퀵결제 주문 여부(GA)

            /**
             * mc 일부 기기 쿠키삭제되는 현상으로 인해 리프레쉬 토큰을 던져쿠키가 삭제 됐을시 이 토큰으로 쿠키 재생성 한다
             * PG사 셋팅 할때 getMerchantData 에 암호화해서 삽입하여 전송
             */
            String refreshToken = CommonUtil.getCookie(request, "nkrt");
            tmpSvo.setRefreshToken(refreshToken);

            PgMidInfoRVO pgMidInfoRVO = orderPayService.createTempOrderAndSearchPg(tmpSvo);
            if (pgMidInfoRVO == null) {
                throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
            }

            if (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(pgMidInfoRVO.getPayMnsCtlId())
                    || PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(pgMidInfoRVO.getPayMnsCtlId())
            ) {
                result = true;
                mv.addObject("pgInfo", pgMidInfoRVO);
                mv.setViewName("mc/orderSheet/orderAlphaQuickPayForm");
            }
        } catch (RestException e) {
            LOG.info("{} quickPayAuth ERROR msg = {} ", e.toString());
            mv.addObject("errorMsg", e.toString());
            result = false;
        }

        if (!result) {
            mv.setViewName("mc/orderSheet/quickAlphaPayErrForm");
            mv.addObject("alphaPayYN","Y");
            mv.addObject("nextUrl","/custord/mc/orderError");
            mv.addObject("tmpOrdSeq", request.getParameter("tmpOrdSeq"));
        }

        return mv;
    }

    /**
     * 알파페이 인증결과  - android 하단 액션바 노출로 인해 mypage에다가 작업(하단액션바 미노출 스크립트를 추가했지만 노출됨..) : mypage/order/auth 경로로처리해야 하단액션바 노출 안됨.
     *
     * @param request
     * @return
     * @throws UnsupportedEncodingException
     */
    @ApiOperation(value = "알파페이 인증결과", notes = "알파페이 인증결과를 조회합니다")
    @RequestMapping(value = "/auth/alphaPayReturnUrl")
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
    public ModelAndView alphaPayReturnUrl(HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        orderLog.info("{} alphaPayReturnUrl param = {} ",OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));
        mv.setViewName("mc/orderSheet/payReturnUrl");

        AlphaPayTransSVO alphaPaySVO = new AlphaPayTransSVO();

        try {
            LOG.info("################## 알파페이 인증완료 ###############");
            LOG.info("resultCode : {}", 	request.getParameter("resultCode"));
            LOG.info("resultMsg : {}", 	URLDecoder.decode(request.getParameter("resultMsg"), "UTF-8"));
            LOG.info("wtid : {}", 		request.getParameter("wtid"));
            LOG.info("wpayUserKey : {}", 	request.getParameter("wpayUserKey"));
            LOG.info("wpayToken : {}", 		request.getParameter("wpayToken"));
            LOG.info("wpayDomain : {}", 	request.getParameter("wpayDomain"));
            LOG.info("tmpOrdSeq : {}", 	request.getParameter("tmpOrdSeq"));


            // 성공이 아닌경우 에러페이지로 이동
            if(!CodeConstants.INI_APPROVE_RESULT_CODE_SUCCESS.equals(request.getParameter("resultCode"))) {
                mv.addObject("nextUrl","/custord/mc/orderError");
                mv.addObject("alphaPayYN","Y");
                mv.addObject("errorMsg", URLDecoder.decode(StringUtils.defaultString(request.getParameter("resultMsg")), "UTF-8"));
                mv.addObject("tmpOrdSeq", request.getParameter("tmpOrdSeq"));
                return mv;
            }

            if (StringUtil.isEmpty(request.getParameter("tmpOrdSeq"))
                    || StringUtil.isEmpty(request.getParameter("wpayUserKey"))
                    || StringUtil.isEmpty(request.getParameter("wtid"))
                    || StringUtil.isEmpty(request.getParameter("wpayToken"))
            ) {
                mv.addObject("nextUrl","/custord/mc/orderError");
                mv.addObject("errorMsg", "주문정보가 존재하지 않습니다.");
                return mv;
            }

            alphaPaySVO.setTmpOrdSeq(Integer.parseInt(request.getParameter("tmpOrdSeq")));
            AlphaPayTransRVO transRVO = orderPgTransService.getAlphaPayReqAuthInfo(alphaPaySVO);

            Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(transRVO.getWpayLinkCnn());
            OrderUtil.setMerchantData(merchantData, alphaPaySVO);//PG에 보낸 고유 kth 파라미터 세팅

            // 동일건으로 중복해서 들어오는경우 처리
            if (transRVO != null && transRVO.getExistOrderCnt() > 0) {
                CustomModelAndView rmv = new CustomModelAndView(staticUrlManager);
                rmv.addObject("ordId",alphaPaySVO.getOrdId());
                rmv.addObject("cstId",alphaPaySVO.getCstId());
                rmv.addObject("cstNm",alphaPaySVO.getNonCstNm());
                rmv.addObject("cstPhoneNo",alphaPaySVO.getNonCstPhoneNo());
                rmv.addObject("quickOrderYN", alphaPaySVO.getQuickOrderYN()); // 퀵결제 주문 여부
                rmv.setView(new RedirectView("/mc/orderComplete", true, false));
                return rmv;
            }
            // wpayUserKey, wpayToken값 복호화 처리 (GW에서 암호화 처리 하기때문)
            String wpayUserKey = Sha256AlphaPayEncrypt.seedDecrypt(request.getParameter("wpayUserKey"), g_SEEDKEY, g_SEEDIV);
            String wpayToken = Sha256AlphaPayEncrypt.seedDecrypt(request.getParameter("wpayToken"), g_SEEDKEY, g_SEEDIV);

            alphaPaySVO.setWtid(StringUtils.defaultString(request.getParameter("wtid")));
            alphaPaySVO.setWpayUserKey(StringUtils.defaultString(wpayUserKey));
            alphaPaySVO.setWpayToken(StringUtils.defaultString(wpayToken));
            alphaPaySVO.setWpayDomain(StringUtils.defaultString(request.getParameter("wpayDomain")));
            alphaPaySVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.

            OrderUtil.setMcLoginInfo(alphaPaySVO);//세션의 로그인 정보 세팅

            /**
             * mc 쿠키 및 세션 삭제되는 오류로 인해 새로 세션 및 쿠키 생성. vo에 setCrstId
             */
            //alphaPaySVO.setCstId(checkLogin(alphaPaySVO)); ㅌㅌㅌ checklogin 함수 변경 필요


            orderLog.info("{} alphaPayReturnUrl alphaPaySVO = {} ",OrderUtil.getOrderLog(request), alphaPaySVO.toString());
            OrderMasterSVO rvo = orderPgTransService.alphaPayResultTrans(alphaPaySVO, checkLogin());

            mv.addObject("ordId",rvo.getOrdId());
            mv.addObject("cstId",rvo.getCstId());
            mv.addObject("cstNm",rvo.getNonCstNm());
            mv.addObject("cstPhoneNo",rvo.getNonCstPhoneNo());

            // KSHOPSR-479 상품 단품 코드+검색어 추가
            String untPrdIds = "";
            for(OrderDeliverySVO deliverySVO: rvo.getOrderDeliveryList()) {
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
            mv.addObject("untPrdIds", untPrdIds);
            mv.addObject("quickOrderYN", rvo.getQuickOrderYN()); // 퀵결제 주문 여부
            mv.addObject("nextUrl","/custord/mc/orderComplete");
        }catch (Exception e){
            orderLog.info("{} alphaPayReturnUrl ERROR msg = {} ",OrderUtil.getOrderLog(request), e.toString());
            mv.addObject("nextUrl","/custord/mc/orderError");
            mv.addObject("alphaPayYN","Y");
            mv.addObject("errorMsg", e.toString());
            mv.addObject("tmpOrdSeq", request.getParameter("tmpOrdSeq"));
        }

        return mv;
    }

    private String subStrByte(String target, int byteSize) {
        byte[] bytes = target.getBytes();
        String returnValue = target;

        if(bytes.length > byteSize ) {
            returnValue = new String(bytes, 0, byteSize );
        }
        return returnValue;
    }
}
