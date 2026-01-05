package com.kth.nkshop.emc.cstord.web.controller.emc;

import com.kth.nkshop.emc.common.auth.JwtConfig;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;

import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emc.cstord.web.mask.MaskResponse;
import com.kth.nkshop.emc.cstord.web.service.*;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayCommonSVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayCstCtlVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListSVO;
import com.kth.nkshop.emtc.domain.common.EMCMemberRVO;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.*;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.*;
import com.kth.nkshop.emtc.domain.dsp.product.ProductCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentListWIthoutTemplateSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.ord.giftCard.*;
import com.kth.nkshop.emtc.domain.ord.order.*;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.domain.ord.present.*;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.json.simple.JSONArray;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;
import static com.kth.nkshop.emc.common.util.CodeConstants.HEADER_CURRENT_CHANNEL;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

@RestController("OrdOrderSheetEMCController")
@RequestMapping(value = "/web/emc")
public class OrderSheetEMCController extends CustOrdDefaultEMCController {

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(OrderSheetEMCController.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.OrderSheetMCController");

    @Autowired
    StaticUrlManager staticUrlManager;

    @Value("${code.spdpId}")
    private String spdpId;

    @Value("${gift.complete.mc.categoryid}")
    private String giftOrdCompleteCtgrCdId;

    @Autowired
    OrderSheetService orderSheetService;

    @Autowired
    private MypageOrderService mypageOrderService;

    @Autowired
    private AddressService addressService;

    @Autowired
    private MypageService mypageService;

    @Autowired
    private DisplayService displayService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private PresentOrderService presentOrderService;

    @Autowired
    private AlphaPayService alphaPayService;

    @Autowired
    private MypageAlphaPayService mypageAlphaPayService;

    @Autowired
    private AppCardPayService appCardPayService;

    @Autowired
    private CustomerCenterService customerCenterService;

    @Autowired
    private ProductService productService;

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private MypageGiftCardMessageService mypageGiftCardMessageService;

    @Value("${ktmembers.inapp.alliancecode:}")
    private String ktmembersWithCode;

    /** TOBE 이미지 호스트 */
    private static final String TOBE_IMAGE_HOST = "https://imgs-d.kshop.co.kr/d2"; // TODO removealot: 프로퍼티로 바꿔yo

    @Value("${arguments.order.banner.mc.basket.categorycodeid}")
    private String categoryCodeId;

    @Value("${img.root.path[0]}") // TODO: [0] 이거 빼야 하는데 에러나서 일단 넣어둠. 안책임한테 확인할 것
    private String tobeImageHost;

    JwtConfig jwtConfig = null;

    /**
     * 주문서 화면 로드
     *
     * @param orderSheetSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "주문서 화면 로드")
    @RequestMapping(value = {"/orderSheet", "/alliance/orderSheet"})
    @ApiResponses({@ApiResponse(code = 200, message = "주문서 화면")})
    public RestResponse<Map<String, Object>> orderSheet(OrderSheetSVO orderSheetSVO, HttpServletRequest request, HttpServletResponse response, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws ViewException {

        boolean isCheckLogin = checkLogin();

        CustomModelAndView mv = new CustomModelAndView(isCheckLogin, staticUrlManager, getMCBasicInfo());

        // 페이북 여부
        String requestUrl = (String)request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        boolean isPaybooc = false;
        boolean isPayboocMoney = false;

        boolean isAppCardSearch = false;

        String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
        if (requestUrl.contains("/alliance/orderSheet") &&
                (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode))
        ) {
            isPaybooc = true;
        }

        String payboocMoneyPayYn = CommonUtil.getCookie(request, SessionUtil.PAYBOOCMONEYPAYYN);
        if (isPaybooc && "Y".equals(payboocMoneyPayYn))
        {
            isPayboocMoney = true;
        }
        //b2c 페이북여부 추가
        mv.addObject("isPaybooc",isPaybooc);
        mv.addObject("isPayboocMoney",isPayboocMoney);

        boolean isKtmembers = false;
        if (StringUtil.isNotEmpty(allianceCode) && ktmembersWithCode.equals(allianceCode)) {
            isKtmembers = true;
        }
        mv.addObject("isKtmembers",isKtmembers);

        String tmpVar = StringUtils.defaultString(request.getParameter("tmpVar"));
        String orderCheck = StringUtils.defaultString(request.getParameter("orderCheck"));  //비회원 주문시 로그인 페이지에서(js) 비회원 주문하기로 넘어온 param
        String brndPayJoin = StringUtils.defaultString(request.getParameter("brndPayJoin"));
        String quickPayAddMthd = StringUtils.defaultString(request.getParameter("quickPayAddMthd"));
        String quickPayOtherMthd = StringUtils.defaultString(request.getParameter("quickPayOtherMthd"));
        String fitCollYn = StringUtils.defaultString(request.getParameter("fitCollYn")); // 핏콜여부
        String fitCollCardCode = StringUtils.defaultString(request.getParameter("cardCode")); // 핏콜카드코드
        String withCode =  StringUtils.defaultString(SessionUtil.getWithCode()); // 제휴사코드
        String fitCollLotteWithCode = "N";

        // 핏콜 여부(핏콜이면서 앱카드 인증을 받은고객인지)
        if(CodeConstants.YN_Y.equals(fitCollYn) && ((StringUtil.isNotEmpty(SessionUtil.getSnsLoginYn()) && StringUtil.isNotEmpty(SessionUtil.getSnsTpcd()))
                && SessionUtil.getSnsLoginYn().equalsIgnoreCase("Y") && SessionUtil.getSnsTpcd().equalsIgnoreCase("05"))
                || (StringUtil.isNotEmpty(SessionUtil.getAppCrdLinkYn()) && SessionUtil.getAppCrdLinkYn().equalsIgnoreCase("Y"))
        ) {
            fitCollYn = CodeConstants.YN_Y;

            // 제휴사코드가 롯데멤버스인경우
            if (StringUtil.isEmpty(fitCollCardCode) && "100311".equals(withCode)) {
                fitCollLotteWithCode = "Y";
            }
        } else {
            fitCollYn = CodeConstants.YN_N;
        }

        mv.addObject("brndPayJoin", brndPayJoin);
        mv.addObject("quickPayAddMthd", quickPayAddMthd);
        mv.addObject("quickPayOtherMthd", quickPayOtherMthd);
        mv.addObject("fitCollYn", fitCollYn);
        mv.addObject("fitCollLotteWithCode", fitCollLotteWithCode);
        orderSheetSVO.setFitCollYn(fitCollYn);

        //KSHOPSR-2380 TV to Mobile 개발
        String cst_id = StringUtils.defaultString(request.getParameter("cst_id"));
        String said = StringUtils.defaultString(request.getParameter("said"));

        if(StringUtil.isNotEmpty(tmpVar)) {
            SessionUtil.setCstIfyVal(tmpVar);
        }

        orderLog.info("{} orderSheet param : {} ",OrderUtil.getOrderLog(request),orderSheetSVO.toString());

        boolean iosFlag = false;
        String user_agent = request.getHeader("User-Agent");
        if (StringUtil.isNotEmpty(user_agent) && !user_agent.matches(".*Android.*")) { // iOS
            iosFlag = true;
        }
        mv.addObject("iosFlag", iosFlag);

        String uri =  request.getRequestURI();
        HttpSession session = request.getSession();
        String sessionId = session.getId();
        LOG.info("sessionCheck  orderSheet  uri : {}, sessionId : {}, isNewSession : {}, CstIfyVal : {}, ",uri,sessionId, session.isNew(), SessionUtil.getCstIfyVal());

        LOG.debug(" parameter /orderSheet tempOrdSeq: {}", orderSheetSVO.getTmpOrdSeq());

        if (CodeConstants.EC.equals(DeviceUtil.getDevice(request))) {
    		OrderUtil.setEcLoginInfo(orderSheetSVO);
        }else {
        	OrderUtil.setMcLoginInfo(orderSheetSVO);
            isAppCardSearch = true;
        }

        //조회 기본 정보 세팅 임시 주문서 번호
        mv.addObject("tmpOrdSeq", orderSheetSVO.getTmpOrdSeq());
        mv.addObject("orderTempSearchSVO", orderSheetSVO);

        // 이메일 리스트
        String[] commonEmails = CodeConstants.COMMON_EMAILS.split(",");
        mv.addObject("commonEmails", commonEmails);

        try {
        	String device = "EC".equals(StringUtil.defaultString(DeviceUtil.getDevice(request), "MC"))?"EC":"MC";
        	orderSheetSVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());
        	orderSheetSVO.setServiceChannel(channel);
        	orderSheetSVO.setAppKind(DeviceUtil.getAppKind(request));
        	orderSheetSVO.setDeviceType(DeviceUtil.getDeviceDetail(request));

            // 주문 상품 조회
            OrderSheetRVO orderSheetRVO = orderSheetService.getOrderSheet(orderSheetSVO, isCheckLogin, staticUrlManager);

            // KSHOPSR-3849 비회원 주문 배송지 정보 조회
            String nonCustomerAddressYn = "N";

            if(!isCheckLogin) {
                CustomerDeliveryAddressDetailRVO customerDeliveryAddressDetailRVO = orderSheetService.getTmpOrderDelivery(orderSheetSVO.getTmpOrdSeq());
                orderSheetRVO.setAddress(customerDeliveryAddressDetailRVO);

                if(customerDeliveryAddressDetailRVO != null) {
                    nonCustomerAddressYn = "Y";
                    mv.addObject("dlvMsgSeq", customerDeliveryAddressDetailRVO.getDlvMsgSeq());
                    mv.addObject("dlvMsgCnn", customerDeliveryAddressDetailRVO.getDlvMsgCnn());
                }
            }

            List<DlvMsgHsrRVO> cstRecentDlvMsgList = null;

            if(isCheckLogin){
                // 페이북 제휴가 아닌경우에만 처리
                if (!isPaybooc) {
                    // 전화번호 없을 경우 회원정보 수정 페이지로 이동 처리 2021-01-26 by Andrew Kim
                    String custTelno = orderSheetRVO.getCustInfoTelNo();
                    if(null == custTelno) {
                        Map<String, Object> errorMap = new HashMap<String, Object>();
                        errorMap.put("errorType", "CHECK_CUST_TELNO_FAIL");
                        errorMap.put("noTelMsg", "noTelno");
                        errorMap.put("redirect", "modifyCustInfo");
                        return new RestResponse<>(errorMap, HttpStatus.OK, messageSource);
//                        return getRedirectView(request, mv, String.format("%s%s", staticUrlManager.urlCustord(), "/mc/mypage/auth/modifyCustInfo"), "?noTelMsg=noTelno", true);
                    }
                }

                DlvMsgHsrSVO svo = new DlvMsgHsrSVO();

                svo.setCstId(SessionUtil.getCstId());
                svo.setCurrentPage(1);
                svo.setRowsPerList(20);
                svo.setRowsPerPage(10);
                PagingVO<DlvMsgHsrRVO> dlvMsgHsrList = addressService.getDlvMsgHsrList(svo);
                if(dlvMsgHsrList != null && dlvMsgHsrList.getTotalCnt() > 0){
                    List<DlvMsgHsrRVO> allList = dlvMsgHsrList.getList();
                    if (allList != null && !allList.isEmpty()) {
                        cstRecentDlvMsgList = allList.subList(0, Math.min(allList.size(), 5));      //최근 5개
                    }
                }

                PagingVO<DlvMsgHsrRVO> dlvMsgHsrRVO = addressService.getDlvMsgHsr(svo);

                if(dlvMsgHsrRVO != null && dlvMsgHsrRVO.getTotalCnt() > 0){
                    String dlvMsgCnn = dlvMsgHsrRVO.getList().get(0).getDlvMsgCnn();

                    if("".equals(dlvMsgCnn) || dlvMsgCnn == null){
                        mv.addObject("dlvMsgHsrMessage", "배송 메시지를 선택해 주세요.");
                    } else {
                        // KSHOPSR-4553 기본 배송메시지 변경으로 인해 치환 처리
                        String dlvMsgSeq = "dlvMgs" + dlvMsgHsrRVO.getList().get(0).getDlvMsgSeq();     //직접입력한 값이면 dlvMsg로 아니면...아래 하드코딩한 값으로 처리..
                        if(dlvMsgCnn.equals("문 앞에 놓아주세요.")) {
                            dlvMsgSeq = "130";
                        } else if (dlvMsgCnn.equals("경비실에 맡겨주세요.")){    //100
                            dlvMsgSeq = "100";
                        } else if (dlvMsgCnn.equals("택배함에 보관해주세요.")) {
                            dlvMsgSeq = "140";
                        } else if (dlvMsgCnn.equals("배송 전 휴대폰으로 연락주세요.")) {
                            dlvMsgSeq = "110";
                        }

                        mv.addObject("dlvMsgHsrMessage", dlvMsgCnn);

                        //String dlvMsgSeq = "dlvMgs" + dlvMsgHsrRVO.getList().get(0).getDlvMsgSeq();

                        mv.addObject("dlvMsgSeq", dlvMsgSeq);

                    }
                } else {
                    mv.addObject("dlvMsgHsrMessage", "배송 메시지를 선택해 주세요.");
                }

                // 쿠폰 선 적용
                orderSheetService.setAutoCouponAmt(orderSheetRVO, orderSheetSVO.getTmpOrdSeq());

                mv.addObject("totalPromoCouponAmt", orderSheetRVO.getTotalPromoCouponAmt());
                mv.addObject("couponSelectCount", orderSheetRVO.getCouponSelectCount());

                // 페이북 제휴
                if (isPaybooc) {
                    // 비씨카드만 노출되도록 수정
                    List<CardCodeVO> cardCodeList = Optional.ofNullable(orderSheetRVO.getCardCodeList()).orElseGet(Collections::emptyList).stream().filter(p->p.getCrcCtlId().equals("031")).collect(Collectors.toList());
                    orderSheetRVO.setCardCodeList(cardCodeList);
                    //고객 기본 결제수단 정보를 비씨 카드로 바꿔준다
                    OrderCstPayMnsRVO payboocCstPayMns = new OrderCstPayMnsRVO();
                    payboocCstPayMns.setCrcCtlId("031");
                    payboocCstPayMns.setPayMnsCtlId("01");
                    orderSheetRVO.setCstPayMns(payboocCstPayMns);

                    //결제 가능한 결제수단 정보를 페이북만 가능하게 처리한다..
                    ProductPaymentPSSRVO productPaymentPSS = new ProductPaymentPSSRVO();
                    productPaymentPSS.setCtlCard("Y");
                    productPaymentPSS.setCtlPointmoney("Y");

                    productPaymentPSS.setCtlAll("N");

                    productPaymentPSS.setCtlVbank("N");
                    productPaymentPSS.setCtlHp("N");
                    productPaymentPSS.setCtlKko("N");
                    productPaymentPSS.setCtlSp("N");
                    productPaymentPSS.setCtlKbank("N");
                    productPaymentPSS.setCtlBank("N");
                    productPaymentPSS.setCtlNaverpay("N");
                    productPaymentPSS.setCtlAlphaPoint("N");
                    productPaymentPSS.setAlphaPointPssYN("N");
                    productPaymentPSS.setCtlAppCard("N");
                    productPaymentPSS.setCtlPayco("N");
                    productPaymentPSS.setCtlToss("N");
                    productPaymentPSS.setCtlAlphaPayBank("N");
                    productPaymentPSS.setCtlAlphaPayCard("N");

                    orderSheetRVO.setProductPaymentPSS(productPaymentPSS);
                    orderSheetRVO.setProductPaymentPSSCnt(1);
                } else {
                    AlphaPayCstCtlVO brandPaySVO = new AlphaPayCstCtlVO();
                    brandPaySVO.setCstId(orderSheetRVO.getCstId());
                    AlphaPayCstCtlVO brandPayRVO = mypageAlphaPayService.selectAlphaPayUserInfo(brandPaySVO);

                    String pssSvo = "37";
                    String alphaPayPssYN = mypageAlphaPayService.getAlphaPayPssYN(pssSvo);
                    mv.addObject("alphaPayPssYN", alphaPayPssYN);

                    List<Map<String, Object>> methodRVO = new ArrayList<>();
                    List<OrderSheetProductRVO> orderSheetProductRVO = orderSheetRVO.getOrderProductList();
                    List<CardRVO> billingDiscountList = orderSheetProductRVO.get(0).getBillingDiscountList();
                    BigDecimal rlTotalOrdAmt = orderSheetRVO.getRlTotalOrdAmt();
                    int tmpOrdSeq = orderSheetSVO.getTmpOrdSeq();

                    // KSHOPSR-7081 앱카드 - 간편결제 카드 및 기등록된 카드 조회
                    AppCardListRVO rvo = null;
                    if (CodeConstants.YN_Y.equals(orderSheetRVO.getTvhubAppCardPayPssYN())  && isAppCardSearch) {
                        AppCardListSVO appCardSvo = new AppCardListSVO();
                        appCardSvo.setCstId(orderSheetSVO.getCstId());
                        appCardSvo.setTmpOrdSeq(orderSheetSVO.getTmpOrdSeq());
                        appCardSvo.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_65);
                        appCardSvo.setRlTotalOrdAmt(orderSheetRVO.getRlTotalOrdAmt());
                        appCardSvo.setServiceChannel(channel);
                        appCardSvo.setAppKind(DeviceUtil.getAppKind(request));
                        appCardSvo.setDeviceType(DeviceUtil.getDeviceDetail(request));
                        // 핏콜로 인입시 cardCode전달
                        if (CodeConstants.YN_Y.equals(fitCollYn)) {
                            appCardSvo.setFitCollYn(fitCollYn);
                            appCardSvo.setCardCode(fitCollCardCode);
                        }

                        rvo = appCardPayService.getPayCardList(appCardSvo);
                    }

                    mv.addObject("appCardPay", rvo);
                }
            }

            orderSheetRVO.setTmpOrdSeq(orderSheetSVO.getTmpOrdSeq());

            //b2c 추가 - as-is 배송 메시지 html 하드코딩 된 부분 리스트로 변경
            List<CommCodeVO> dlvMsgList = new ArrayList<CommCodeVO>();
            CommCodeVO dlvMsgVo = new CommCodeVO();
            dlvMsgVo.setCode("130");
            dlvMsgVo.setCodeNm("문 앞에 놓아주세요.");
            dlvMsgList.add(dlvMsgVo);
            dlvMsgVo = new CommCodeVO();
            dlvMsgVo.setCode("100");
            dlvMsgVo.setCodeNm("경비실에 맡겨주세요.");
            dlvMsgList.add(dlvMsgVo);
            dlvMsgVo = new CommCodeVO();
            dlvMsgVo.setCode("140");
            dlvMsgVo.setCodeNm("택배함에 보관해주세요.");
            dlvMsgList.add(dlvMsgVo);
            dlvMsgVo = new CommCodeVO();
            dlvMsgVo.setCode("110");
            dlvMsgVo.setCodeNm("배송 전 휴대폰으로 연락주세요.");
            dlvMsgList.add(dlvMsgVo);

            //최근 메세지 넣는다..
            if(cstRecentDlvMsgList != null && cstRecentDlvMsgList.size() > 0) {

                for(DlvMsgHsrRVO rvo : cstRecentDlvMsgList) {
                    dlvMsgVo = new CommCodeVO();
                    dlvMsgVo.setCode("dlvMgs" + rvo.getDlvMsgSeq());
                    dlvMsgVo.setCodeNm("(최근)"+rvo.getDlvMsgCnn());
                    dlvMsgList.add(dlvMsgVo);
                }

            }

            dlvMsgVo = new CommCodeVO();
            dlvMsgVo.setCode("900");
            dlvMsgVo.setCodeNm("직접입력");
            dlvMsgList.add(dlvMsgVo);
            orderSheetRVO.setDlvMsgCd(dlvMsgList);

            mv.addObject("orderSheet", orderSheetRVO);
            mv.addObject("nonCustomerAddressYn", nonCustomerAddressYn);

            if (CommonConstants.ORDER_SHEET_TYPE_E.equals(orderSheetRVO.getOrderSheetType())) {
                mv.addObject("ecoupon", "Y");
            } else if (CommonConstants.ORDER_SHEET_TYPE_C.equals(orderSheetRVO.getOrderSheetType())) {
                mv.addObject("ecoupon", "N");
            } else {
                mv.addObject("ecoupon", "N");
            }

            if(!CodeConstants.YN_Y.equals(SessionUtil.getUmmryn()) || isPaybooc) {      //미통합회원

                //orderSheetRVO.setUsePssPnAmt(BigDecimal.ZERO);
                orderSheetRVO.setUsePssAlphaPnAmt(BigDecimal.ZERO);
                //orderSheetRVO.setTotalPnAlwnAmt(BigDecimal.ZERO);
                mv.addObject("orderSheet", orderSheetRVO);

            }

            // KSHOPSR-13406 스크립트 개발 - 전시 카테고리코드/이름 (대, 중, 소) 연동
//            if(orderSheetRVO.getOrderProductList() != null && orderSheetRVO.getOrderProductList().size() > 0) {
//                List<OrderSheetProductRVO> prdList = orderSheetRVO.getOrderProductList();
//                ProductSummarySVO prdSumSVO = new ProductSummarySVO();
//                List<String> prdIds = new ArrayList<String>();
//                for(OrderSheetProductRVO prd : prdList) {
//                	if (!prdIds.contains(prd.getPrdId())) {
//                		prdIds.add(prd.getPrdId());
//                	}
//                }
//                prdSumSVO.setPrdIds(prdIds);
//
//                List<ProductCategoryRVO> cateList =  productService.getProductCategoryInfo(prdSumSVO);
//                if(cateList != null && cateList.size() > 0) {
//                    JSONArray jsonArray = new JSONArray();
//                    mv.addObject("productCategory", jsonArray.toJSONString(cateList));
//                }
//            }

        } catch (RestException e) {
            orderLog.info("{} orderSheet ERROR return : {} ",OrderUtil.getOrderLog(request),e.getErrorMsg());
            Map<String, Object> errorMap = new HashMap<String, Object>();
            errorMap.put("errorType", CommonConstants.ORDER_ERROR_SHEET_FAIL);
            errorMap.put("errorMessage", e.getErrorMsg());
            errorMap.put("redirectUrl", "orderError");
            return new RestResponse<>(errorMap, HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        } catch (Exception e) {
            LOG.info("orderSheet EMC ERROR : {}", e.toString());
            throw new ViewException(e.getMessage());
        }

        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * 주문완료 화면 로드
     *
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "주문완료 화면 로드", notes = "주문완료 화면을 로드합니다.")
    @RequestMapping(value = {"/orderComplete", "/alliance/orderComplete"})
    @ApiResponses({@ApiResponse(code = 200, message = "주문완료 화면")})
    @MaskResponse
    public RestResponse<Map<String, Object>> orderComplete(@RequestBody MypageOrderDetailSVO svo, HttpServletRequest request, HttpServletResponse response) throws ViewException, RestException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        orderLog.info("{} orderComplete param : {} ",OrderUtil.getOrderLog(request),svo.toString());
        orderLog.info("query : "+request.getParameter("query"));
        LOG.error(" parameter /orderComplete order ID: {}", svo.getOrdId());

        String completeType = "GENERAL";
        if (CodeConstants.EC.equals(DeviceUtil.getDevice(request))) {
    		OrderUtil.setEcLoginInfo(svo);
        }else {
        	OrderUtil.setMcLoginInfo(svo);
        }
        try {
            String alphaPayYN = StringUtils.defaultString(request.getParameter("alphaPayYN"));
            mv.addObject("alphaPayYN", alphaPayYN);

            // 페이북 여부
            String requestUrl = (String)request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);

            String payboocYn = CodeConstants.YN_N;

            String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
            if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
                payboocYn = CodeConstants.YN_Y;
            }

            mv.addObject("payboocYn", payboocYn);

            MypageOrderRVO mRVO = mypageOrderService.getOrderDetail(svo);

            String usePnYn = "N";

            LOG.error("## orderComplete order Type: {}", mRVO.getOrdType());

            // 핏콜인경우 세션삭제
            LOG.info("SessionUtil.getAppCrdLinkYn() orderComplete appCardLinkYn:{} " + SessionUtil.getAppCrdLinkYn());
            LOG.info("SessionUtil.getAppCrdLinkYn() orderComplete withCode:{} " + SessionUtil.getWithCode());

            if(StringUtil.isNotEmpty(SessionUtil.getAppCrdLinkYn()) && SessionUtil.getAppCrdLinkYn().equalsIgnoreCase("Y")) {
                SessionUtil.removeAppCrdLinkYn();
            }

            // 핏콜인경우 witcode삭제
            if (StringUtil.isNotEmpty(SessionUtil.getWithCode()) &&
                    ("100312".equals(SessionUtil.getWithCode()) || "100313".equals(SessionUtil.getWithCode()) || "100311".equals(SessionUtil.getWithCode()))
            ) {
                try {
                    CommonUtil.removeCookie(response, "WITHCODE");
                } catch (Exception e) {
                    orderLog.error(">>>>>>>>>>핏콜 withCode 쿠키 삭제 에러>>>:{}", e.getMessage());
                }
                LOG.info("SessionUtil.getAppCrdLinkYn() orderComplete withCode cookie:{} " + CommonUtil.getCookie(request, "WITHCODE"));
                SessionUtil.removeWithCode();
            }

            LOG.info("SessionUtil.getAppCrdLinkYn() orderComplete appCardLinkYn:{} " + SessionUtil.getAppCrdLinkYn());
            LOG.info("SessionUtil.getAppCrdLinkYn() orderComplete withCode session:{} " + SessionUtil.getWithCode());


            //고객 등급제 추가
            if(SessionUtil.getCstId() != null) {
                CustomerSVO customerSvo = new CustomerSVO();
                customerSvo.setCstId(SessionUtil.getCstId());

                CustomerRVO rvo = customerService.searchFrcCstLevel(customerSvo);
                mv.addObject("customerfrc", rvo);
            }
            // 배송지별 상품리스트 생성.
            if(mRVO.getDlvList() != null && mRVO.getDlvList().size() > 0) {
                for (MypageOrderDlvRVO dlvRVO : mRVO.getDlvList()) {
                    List<MypageOrderProductRVO> tmpList = new ArrayList<>();
                    for (MypageOrderProductRVO prodRVO : mRVO.getProductList()) {
                        if (dlvRVO.getCstDlvAddrId().equals(prodRVO.getCstDlvAddrId())) {
                            tmpList.add(prodRVO);
                        }
                    }
                    dlvRVO.setDlvProductList(tmpList);
                }
            }

            if(mRVO.getDlvList() != null && mRVO.getDlvList().size() > 0) {
                for(MypageOrderDlvRVO dlvRVO : mRVO.getDlvList()) {
                    dlvRVO.setCngMblTelno(StringUtil.getMaskingCPNum(dlvRVO.getCngMblTelno()));
                }
            }

            // 카드번호 마스킹.
            if(mRVO.getPayList() != null && mRVO.getPayList().size() > 0) {
                mRVO.setUsePnAmt(BigDecimal.valueOf(0));
                mRVO.setUseAlphaPnAmt(BigDecimal.valueOf(0));

                for(MypageOrderPayRVO payRVO : mRVO.getPayList()) {

                    // 사용한 적립금.
                    if(PgConstants.PAY_MNS_CTL_ID_POINTMONEY.equals(payRVO.getPayMnsCtlId())) {
                        mRVO.setUsePnAmt(payRVO.getRfnPssAmt());
                        usePnYn = "Y";
                    }

                    // 사용한 알파포인트
                    if(PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT.equals(payRVO.getPayMnsCtlId())) {
                        mRVO.setUseAlphaPnAmt(payRVO.getRfnPssAmt());
                        usePnYn = "Y";
                    }
                }
            }

            mRVO.setUsePnYn(usePnYn);

            // KSHOPSR-2205 선물하기 주문인경우 선물완료페이지로 이동
            if (CommonConstants.ORDER_TYPE_PRESENT.equals(mRVO.getOrderType())) {
                // 선물하기 카카오톡 전송인경우
                if ("02".equals(mRVO.getPresentSendType())) {
                    // 선물하기 short url 조회
                    String presentShortUrl = presentOrderService.getPresentShortUrl(mRVO.getOrdId());
                    mRVO.setPresentShortUrl(presentShortUrl);

                    // 선물 수락일
                    Date acceptDate = DateUtil.addDate(mRVO.getOrdDtm(),7);
                    mRVO.setAcceptDate(DateUtil.format(acceptDate,"M월 d일"));
                }

                if("02".equals(mRVO.getOrdType())){ // E쿠폰 인경우
                    List<MypageOrderProductRVO> sameDlvProductList = new ArrayList<>();
                    List<String> containsDlvList = new ArrayList<String>();

                    // 동일번호로 보내는경우 합치기
                    try {
                        int totalQty = 0;
                        for (MypageOrderProductRVO prd : mRVO.getProductList()) {
                            MypageOrderProductRVO sameDlvProduct = new MypageOrderProductRVO();

                            BeanUtils.copyProperties(sameDlvProduct, prd);
                            int ordQty = 0;

                            for (MypageOrderProductRVO sameDlv : mRVO.getProductList()) {
                                if (prd.getRcvrNm().equals(sameDlv.getRcvrNm()) && prd.getCnselTelno().equals(sameDlv.getCnselTelno())) {
                                    ordQty += prd.getOrdQty();
                                }

                                sameDlvProduct.setOrdQty(ordQty);
                            }

                            if (!containsDlvList.contains(prd.getCnselTelno())) {
                                totalQty += sameDlvProduct.getOrdQty();
                                containsDlvList.add(prd.getCnselTelno());
                                sameDlvProductList.add(sameDlvProduct);
                            }
                        }
                        mRVO.setTotalOrdQty(totalQty);
                        mRVO.setProductList(sameDlvProductList);
                    } catch (Exception e) {
                        LOG.error("동일 배송지 합치기 오류 >>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>");
                    }
                }

//                mv.setViewName("mc/orderSheet/presentOrderComplete");
                completeType = "PRESENT";

            } else {
                if("03".equals(mRVO.getOrdType())){
//                    mv.setViewName("mc/orderSheet/orderCompleteConsulting");
                    completeType = "CONSULTING";
                }else if("02".equals(mRVO.getOrdType())){
//                    mv.setViewName("mc/orderSheet/orderCompleteEcoupon");
                    completeType = "ECOUPON";

                    List<MypageOrderProductRVO> sameDlvProductList = new ArrayList<>();
                    List<String> containsDlvList = new ArrayList<String>();

                    // 동일번호로 보내는경우 합치기
                    try {
                        int totalQty = 0;
                        for (MypageOrderProductRVO prd : mRVO.getProductList()) {
                            MypageOrderProductRVO sameDlvProduct = new MypageOrderProductRVO();

                            BeanUtils.copyProperties(sameDlvProduct, prd);
                            int ordQty = 0;

                            for (MypageOrderProductRVO sameDlv : mRVO.getProductList()) {
                                if (prd.getRcvrNm().equals(sameDlv.getRcvrNm()) && prd.getCnselTelno().equals(sameDlv.getCnselTelno())) {
                                    ordQty += prd.getOrdQty();
                                }

                                sameDlvProduct.setOrdQty(ordQty);
                            }

                            if (!containsDlvList.contains(prd.getCnselTelno())) {
                                totalQty += sameDlvProduct.getOrdQty();
                                containsDlvList.add(prd.getCnselTelno());
                                sameDlvProductList.add(sameDlvProduct);
                            }
                        }
                        mRVO.setTotalOrdQty(totalQty);
                        mRVO.setProductList(sameDlvProductList);
                    } catch (Exception e) {
                        LOG.error("동일 배송지 합치기 오류 >>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>");
                    }
                }else {
                    // 페이북에서 뒤로가기시 ERR_CACHE_MISS오류 발생
                    if (CodeConstants.YN_Y.equals(payboocYn)) {
                        response.setHeader("Pragma", "no-cache");
                        response.setHeader("Cache-Control", "no-cache");
                        response.setDateHeader("Expires", 0);
                    }

//                    mv.setViewName("mc/orderSheet/orderComplete");
                    completeType = "GENERAL";

                }
            }
            mv.addObject("spdpId",spdpId);
            mv.addObject("senderName",svo.getCstNm());
            mv.addObject("senderPhone",StringUtil.getMaskingCPNum(svo.getCstPhoneNo()));

            // 이벤트 팝업 노출 KSHOPSR-4434
            mv.addObject("giftOrdCompleteCtgrCdId", giftOrdCompleteCtgrCdId);

            /*데이지 로그 관련*/
            StringBuffer gcd = new StringBuffer();
            if(mRVO != null && !mRVO.getProductList().isEmpty()) {

                if(mRVO.getProductList().size() > 1){
                    for(int i = 0 ; i < mRVO.getProductList().size() ; i++){
                        MypageOrderProductRVO prdRVO = mRVO.getProductList().get(i);
                        String useCpnYn = "N";
                        gcd.append(mRVO.getProductList().get(i).getPrdId());
                        if(i != mRVO.getProductList().size() -1){
                            gcd.append(",");
                        }

                        if(mRVO.getDsnList() != null && mRVO.getDsnList().size() > 0) {
                            for(MypageOrderDsnRVO dsnRVO: mRVO.getDsnList()) {
                                if(prdRVO.getOrdId().equals(dsnRVO.getOrdId()) && prdRVO.getOrdSeq().equals(dsnRVO.getOrdSeq()) && "50".equals(StringUtil.defaultString(dsnRVO.getOfrClsClsfCd()))) {
                                    useCpnYn = "Y";
                                }
                            }
                        }
                        prdRVO.setUseCpnYn(useCpnYn);
                    }
                }else{
                    gcd.append(mRVO.getProductList().get(0).getPrdId());
                    MypageOrderProductRVO prdRVO = mRVO.getProductList().get(0);
                    String useCpnYn = "N";
                    if(mRVO.getDsnList() != null && mRVO.getDsnList().size() > 0) {
                        for(MypageOrderDsnRVO dsnRVO: mRVO.getDsnList()) {
                            if(prdRVO.getOrdId().equals(dsnRVO.getOrdId()) && prdRVO.getOrdSeq().equals(dsnRVO.getOrdSeq()) && "50".equals(StringUtil.defaultString(dsnRVO.getOfrClsClsfCd()))) {
                                useCpnYn = "Y";
                            }
                        }
                    }
                    prdRVO.setUseCpnYn(useCpnYn);
                }
            }
            mv.addObject("orderComplete", mRVO);
            mv.addObject("orderCompleteType", completeType);        //b2c 추가 주문서 타입을 명확히 구분 짓기 위해
            mv.addObject("prdId", gcd.toString());
            mv.addObject("untPrdIds", request.getParameter("untPrdIds"));


            String pacd = "";
            if(mRVO.getPayList() != null && mRVO.getPayList().size() > 0) {
                if(mRVO.getPayList().size() > 1){
                    for(MypageOrderPayRVO payRVO : mRVO.getPayList()) {
                        // TODO 알파포인트 수정 해야 하는지 확인 필요
                        if(!PgConstants.PAY_MNS_CTL_ID_POINTMONEY.equals(payRVO.getPayMnsCtlId())){
                            pacd = payRVO.getPayMnsCtlId();
                        }
                    }
                }else{
                    pacd = mRVO.getPayList().get(0).getPayMnsCtlId();
                }
            }
            mv.addObject("pacd", pacd);
            mv.addObject("quickOrderYN", StringUtil.defaultString(request.getParameter("quickOrderYN")));

            // KSHOPSR-13406 스크립트 개발 - 전시 카테고리코드/이름 (대, 중, 소) 연동
            if(mRVO != null && mRVO.getProductList() != null && mRVO.getProductList().size() > 0) {
                List<MypageOrderProductRVO> prdList = mRVO.getProductList();
                ProductSummarySVO prdSumSVO = new ProductSummarySVO();
                List<String> prdIds = new ArrayList<String>();
                for(MypageOrderProductRVO prd : prdList) {
                	if (!prdIds.contains(prd.getPrdId())) {
                		prdIds.add(prd.getPrdId());
                	}
                }
                prdSumSVO.setPrdIds(prdIds);

                List<ProductCategoryRVO> cateList =  productService.getProductCategoryInfo(prdSumSVO);
                if(cateList != null && cateList.size() > 0) {
                    JSONArray jsonArray = new JSONArray();
                    mv.addObject("productCategory", jsonArray.toJSONString(cateList));
                }
            }
            /* 고객 등급 */
            CustomerSVO FrcCustSvo = new CustomerSVO();
            FrcCustSvo.setCstId(SessionUtil.getCstId());
            EMCMemberRVO memberRVO = new EMCMemberRVO();
            CustomerRVO FrcCustRvo = customerService.searchFrcCstLevel(FrcCustSvo);
            if(FrcCustRvo != null) {
                memberRVO.setFrcCustLevelTpCd(FrcCustRvo.getFrcCustLevelTpCd());
                memberRVO.setFrcCustLevelTpNm(FrcCustRvo.getFrcCustLevelTpNm());
                memberRVO.setFrcReqNordAmt((FrcCustRvo.getFrcReqNordAmt() != null )?FrcCustRvo.getFrcReqNordAmt(): BigDecimal.ZERO);
                memberRVO.setFrcReqNordQty(FrcCustRvo.getFrcReqNordQty());
                memberRVO.setAchvCustLevelTpNm((FrcCustRvo.getAchvCustLevelTpNm()));
            }
            mv.addObject("memberRVO", memberRVO);

        } catch (ViewException e) {
            LOG.info("orderComplete MC ERROR : ", e);
            throw new ViewException(e.getMessage());
        }
        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }


//    @RequestMapping(value = "/inicisCloseUrl")
//    public void inicisCloseUrl(HttpServletRequest request, HttpServletResponse response) throws Exception {
//        // 캐시 관련 헤더 추가
//        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
//        response.setHeader("Pragma", "no-cache");
//        response.setDateHeader("Expires", 0);
//
//        response.setContentType("text/html; charset=UTF-8");
//        PrintWriter out = response.getWriter();
//        out.println("<script type=\"text/javascript\">");
//        out.println("    parent.INIStdPay.viewOff();");
//        out.println("</script>");
//        out.flush();
//        out.close();
//    }



    // 배송지 리스트를 가져온다.
    @RequestMapping(value = "/getDeliveryAddress")
    public ModelAndView getDeliveryAddress(@RequestBody CustomerDeliveryAddressSVO svo, HttpServletRequest request) throws RestException {
        final boolean isLogin = checkLogin();

        CustomModelAndView  mav     = new CustomModelAndView(staticUrlManager);
        orderLog.info("{} getDeliveryAddress ",OrderUtil.getOrderLog(request));

        // 고객정보조회
        if(StringUtils.isNotBlank(SessionUtil.getCstId()) && svo.getCstId().equals(SessionUtil.getCstId())) {
            svo.setCstId(SessionUtil.getCstId());
            CustomerRVO cstInfo = customerService.searchCustomerByCstId(svo.getCstId());

            if(null!=cstInfo) {
                if(svo.getCstId().equals(cstInfo.getCustId())) {
                    orderLog.info("Customer information does match");
                    mav.addObject("safetyHdlvUseYn", svo.getSafetyHdlvUseYn());
                    svo.setSafetyHdlvUseYn("");
                    mav.addObject("shpngList", mypageService.deliveryAddresstList(svo));
                }else {
                    orderLog.info("Customer information does not match");
                    mav.addObject("safetyHdlvUseYn", svo.getSafetyHdlvUseYn());
                    svo.setSafetyHdlvUseYn("");
                    mav.addObject("shpngList", null);
                }
            }else {
                orderLog.info("Customer information does match");
                mav.addObject("safetyHdlvUseYn", svo.getSafetyHdlvUseYn());
                svo.setSafetyHdlvUseYn("");
                mav.addObject("shpngList", mypageService.deliveryAddresstList(svo));
            }
        }else {
            orderLog.info("SessionUtil.getCstId empty");
            mav.addObject("safetyHdlvUseYn", svo.getSafetyHdlvUseYn());
            svo.setSafetyHdlvUseYn("");
            mav.addObject("shpngList", null);
        }

        if(svo.getCurrentPage() > 1) {
            mav.setViewName("mc/orderSheet/popup/orderDlvAdrListAdd");
        } else {
            mav.setViewName("mc/orderSheet/popup/orderDlvAdrListPopup");
        }

        return mav;
    }

    // 배송지를 삭제한다.
    @ApiOperation(value = "배송지 삭제", notes = "배송지를 삭제합니다.", response = Boolean.class)
    @RequestMapping(value = "/removeDeliveryAddress")
    @ApiResponses({@ApiResponse(code = 200, message = "배송지 삭제 결과")})
    public Boolean removeDeliveryAddress(@RequestBody CustomerDeliveryAddressDetailRemoveSVO svo, HttpServletRequest request) throws RestException {
        final boolean isLogin = checkLogin();

        CustomModelAndView  mav     = new CustomModelAndView(staticUrlManager);
        orderLog.info("{} removeDeliveryAddress ",OrderUtil.getOrderLog(request));
        svo.setMdfprId(SessionUtil.getCstId());
        return addressService.removeDeliveryAddresstDetail(svo);

        //return mav;
    }


    /**
     * 선택한 쿠폰 적용.
     *
     * @param couponSVo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "선택한 쿠폰 적용", notes = "선택한 쿠폰을 적용합니다.", response = boolean.class)
    @RequestMapping(value = "/couponSave")
    @ApiResponses({@ApiResponse(code = 200, message = "선택한 쿠폰 적용")})
    @ResponseBody
    public boolean couponSave(@RequestBody TempOrderCouponSVO couponSVo, HttpServletRequest request) throws RestException {
        final boolean isLogin = checkLogin();

        CustomModelAndView mv = new CustomModelAndView(staticUrlManager);
        orderLog.info("{} couponSave ",OrderUtil.getOrderLog(request));
        //mv.setViewName("mc/orderSheet/popup/orderCouponPopup");

        List<TempOrderCouponRVO> cpnList = new ArrayList<TempOrderCouponRVO>();

        //1.회원정보 가져오기 및 체크
        couponSVo.setCstId(SessionUtil.getCstId());
        if (CodeConstants.EC.equals(DeviceUtil.getDevice(request))) {
    		OrderUtil.setEcLoginInfo(couponSVo);
        }else {
        	OrderUtil.setMcLoginInfo(couponSVo);
        }
        //couponSVo.setMediaTp("62");

        //2.데이터 세팅 //3.마진률 계산 //4.데이터 저장.
        orderSheetService.setMyCouponUsePossibleCheckSave(couponSVo);

        return true;
    }

    /**
     * 주문서 결제하기 버튼 클릭 이후 Error 화면
     *
     * @param request
     * @return
     * @throws RestException
     */
    @RequestMapping(value = "/orderError")
    public ModelAndView orderError(HttpServletRequest request) throws RestException, ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(),staticUrlManager, getMCBasicInfo());
        orderLog.info("{} orderError ",OrderUtil.getOrderLog(request));

        String alphaPayYN = StringUtils.defaultString(request.getParameter("alphaPayYN"));
        mv.addObject("alphaPayYN", alphaPayYN);

        String errorMsg = OrderUtil.getErrorMsg(request.getParameter("errorMsg"), alphaPayYN);
        if(StringUtils.isNotEmpty(errorMsg)) {
            errorMsg = "실패사유 : " + errorMsg;
        }

        String errorType = request.getParameter("errorType");
        if(StringUtils.isEmpty(errorType)) {
            errorType = CommonConstants.ORDER_ERROR_PAY_FAIL;
        }

        mv.addObject("errorType", errorType);
        mv.addObject("errorMsg", errorMsg);
        mv.addObject("tmpOrdSeq", request.getParameter("tmpOrdSeq"));

        // 선물하기 여부 조회
        boolean isPresent = false;
        if(StringUtils.isNotEmpty(request.getParameter("tmpOrdSeq"))) {
            isPresent = orderSheetService.isPresentTempOrder(request.getParameter("tmpOrdSeq"));
        }
        mv.addObject("isPresent", isPresent);

        String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
        if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
            LOG.info("페이북 에러페이지 진입");
            mv.setViewName("mc/paybooc/order/payboocOrderError");
        } else {
            mv.setViewName("mc/orderSheet/orderError");
        }

        return mv;
    }

    /**
     * 주문취소 화면 로드
     *
     * @param request
     * @return
     * @throws RestException
     */
    @RequestMapping(value = "/orderSheetCancel")
    public ModelAndView orderSheetCancel(HttpServletRequest request) throws RestException, ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        orderLog.info("{} orderSheetCancel ",OrderUtil.getOrderLog(request));

        String completeYn = StringUtil.defaultString(request.getParameter("completeYn"), "");

        mv.addObject("tmpOrdSeq", request.getParameter("tmpOrdSeq"));
        mv.addObject("deviceInfo", StringUtil.defaultString(request.getParameter("deviceInfo"), ""));

        // 선물하기 여부 조회
        boolean isPresent = false;
        if(StringUtils.isNotEmpty(request.getParameter("tmpOrdSeq"))) {
            isPresent = orderSheetService.isPresentTempOrder(request.getParameter("tmpOrdSeq"));
        }
        mv.addObject("isPresent", isPresent);
        if(CodeConstants.YN_Y.equals(completeYn)) {
            mv.setViewName("mc/orderSheet/orderSheetCancel");
        } else {
            mv.addObject("nextUrl","/custord/mc/orderSheetCancel");
            mv.addObject("errorMsg", StringUtils.defaultString(request.getParameter("ResultMsg"),""));
            mv.setViewName("mc/orderSheet/payReturnUrl");
        }

        return mv;
    }

    /**
     * 주문취소 화면 로드
     *
     * @param request
     * @return
     * @throws RestException
     */
    @RequestMapping(value = "/alliance/orderSheetCancel")
    public ModelAndView allianceOrderSheetCancel(HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        orderLog.info("{} orderSheetCancel ",OrderUtil.getOrderLog(request));

        String completeYn = StringUtil.defaultString(request.getParameter("completeYn"), "");

        mv.addObject("tmpOrdSeq", request.getParameter("tmpOrdSeq"));
        mv.addObject("deviceInfo", StringUtil.defaultString(request.getParameter("deviceInfo"), ""));

        if(CodeConstants.YN_Y.equals(completeYn)) {
            mv.setViewName("mc/paybooc/order/payboocOrderCancel");
        } else {
            mv.addObject("nextUrl","/custord/mc/alliance/orderSheetCancel");
            mv.addObject("errorMsg", StringUtils.defaultString(request.getParameter("ResultMsg"),""));
            mv.setViewName("mc/orderSheet/payReturnUrl");
        }

        return mv;
    }

    /**
     * 주문 결제 Error 화면
     *
     * @param request
     * @return
     * @throws RestException
     */
    @RequestMapping(value = "/orderPayError")
    public ModelAndView orderPayError(HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        orderLog.info("{} orderPayError ",OrderUtil.getOrderLog(request));
        mv.setViewName("mc/orderSheet/orderPayError");
        return mv;
    }

    /**
     * 배송지 목록을 가져온다.
     *
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "배송지 목록", notes = "배송지 목록을 가져옵니다.")
    @RequestMapping(value = "/getMyDeliveryAddressList", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "배송지 목록")})
    public RestResponse<Map<String, Object>> getMyDeliveryAddressList(@RequestBody CustomerDeliveryAddressSVO svo, HttpServletRequest request) throws RestException {
        final boolean isLogin = checkLogin();

        CustomModelAndView  mav     = new CustomModelAndView(staticUrlManager);
        orderLog.info("{} getMyDeliveryAddressList ",OrderUtil.getOrderLog(request));

        // 고객정보조회
        if(StringUtils.isNotBlank(SessionUtil.getCstId())) {
            svo.setCstId(SessionUtil.getCstId());
            CustomerRVO cstInfo = customerService.searchCustomerByCstId(svo.getCstId());

            if(null!=cstInfo) {
                if(svo.getCstId().equals(cstInfo.getCustId())) {
                    orderLog.info("Customer information does match");
                    mav.addObject("safetyHdlvUseYn", svo.getSafetyHdlvUseYn());
                    svo.setSafetyHdlvUseYn("");
                    mav.addObject("shpngList", addressService.deliveryAddresstList(svo));
                }else {
                    orderLog.info("Customer information does not match");
                    mav.addObject("safetyHdlvUseYn", "");
                    svo.setSafetyHdlvUseYn("");
                    mav.addObject("shpngList", null);
                }
            }else {
                orderLog.info("Customer information does match");
                mav.addObject("safetyHdlvUseYn", svo.getSafetyHdlvUseYn());
                svo.setSafetyHdlvUseYn("");
                mav.addObject("shpngList", addressService.deliveryAddresstList(svo));
            }
        }else {
            orderLog.info("SessionUtil.getCstId empty");
            mav.addObject("safetyHdlvUseYn", "");
            svo.setSafetyHdlvUseYn("");
            mav.addObject("shpngList", null);
        }

        mav.setViewName("mc/orderSheet/popup/myDeliveryAddressList");

        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * 배송지 추가 상세 정보를 가져온다.
     *
     * @param customerDeliveryAddressSVO
     * @return
     * @throws RestException
     */
    @RequestMapping(value = "/getMyDeliveryAddressInsertDetail")
    public ModelAndView getShippingAddress(@RequestBody CustomerDeliveryAddressSVO customerDeliveryAddressSVO) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

        try {
            mv.addObject("shpngInfo", addressService.findBasicDeliveryAddressDetail(customerDeliveryAddressSVO));
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }

        mv.setViewName("mc/orderSheet/popup/myDeliveryAddressInsert");
        return mv;
    }

    /**
     * 배송지 수정 상세 정보를 가져온다.
     *
     * @param customerDeliveryAddressDetailSVO
     * @return
     * @throws RestException
     */
    @RequestMapping(value = "/getMyDeliveryAddressUpdateDetail")
    public ModelAndView getMyDeliveryAddressUpdateDetail(@RequestBody CustomerDeliveryAddressDetailSVO customerDeliveryAddressDetailSVO) throws ViewException, Exception {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

        // 고객정보조회
        try {
            if(!StringUtils.isEmpty(SessionUtil.getCstId()) && customerDeliveryAddressDetailSVO.getCstId().equals(SessionUtil.getCstId())) {
                customerDeliveryAddressDetailSVO.setCstId(SessionUtil.getCstId());
                CustomerRVO cstInfo = customerService.searchCustomerByCstId(customerDeliveryAddressDetailSVO.getCstId());
                if(null!=cstInfo) {
                    if(!customerDeliveryAddressDetailSVO.getCstId().equals(cstInfo.getCustId())) {
                        mv.addObject("shpngInfo", null);
                    }else {
                        try {
                            mv.addObject("shpngInfo", addressService.findDeliveryAddressDetail(customerDeliveryAddressDetailSVO));
                        } catch (Exception e) {
                            mv.addObject("shpngInfo", null);
                        }
                    }
                }else {
                    mv.addObject("shpngInfo", null);
                }
            }else {
                mv.addObject("shpngInfo", null);
            }
        }catch(Exception e){
            mv.addObject("shpngInfo", null);
        }

        mv.setViewName("mc/orderSheet/popup/myDeliveryAddressUpdate");
        return mv;
    }

    /**
     * 배송지 메시지 정보를 가져온다.
     *
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "배송지 메시지 정보", notes = "배송지 메시지 정보를 가져옵니다.")
    @RequestMapping(value = "/getMyDeliveryAddressMessage")
    @ApiResponses({@ApiResponse(code = 200, message = "배송지 메시지 정보")})
    public RestResponse<Map<String, Object>> getMyDeliveryAddressMessage(@RequestBody DlvMsgHsrSVO svo, HttpServletRequest request) throws RestException {
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);

        orderLog.info("{} getMyDeliveryAddressMessage ", OrderUtil.getOrderLog(request));

        mav.addObject("dlvMsgHsrMessage", addressService.getDlvMsgHsrList(svo));

        mav.setViewName("mc/orderSheet/popup/myDeliveryAddressMessage");

        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * @param dlvMsgHsrSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "배송지 메시지 정보를 가져온다.", notes = "배송지 메시지 정보를 가져온다.")
    @RequestMapping(value = "/getDlvMsgHsrList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "배송지 메시지 정보를 가져온다.")
    })
    @ResponseBody
    public PagingVO<DlvMsgHsrRVO> getDlvMsgHsrList(@RequestBody DlvMsgHsrSVO dlvMsgHsrSVO) throws RestException {
        return addressService.getDlvMsgHsrList(dlvMsgHsrSVO);
    }

    /**
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "배송지 메시지 정보를 가져온다.", notes = "배송지 메시지 정보를 가져온다.")
    @RequestMapping(value = "/getMyDeliveryAddressCount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "배송지 메시지 정보를 가져온다.")
    })
    @ResponseBody
    public PagingVO<CustomerDeliveryAddressDetailRVO> getMyDeliveryAddressCount(@RequestBody CustomerDeliveryAddressSVO svo) throws RestException {
        final boolean isLogin = checkLogin();

        PagingVO<CustomerDeliveryAddressDetailRVO> ad = null;
        // 고객정보조회
        if(StringUtils.isNotBlank(SessionUtil.getCstId()) && svo.getCstId().equals(SessionUtil.getCstId())) {
            CustomerRVO cstInfo = customerService.searchCustomerByCstId(svo.getCstId());
            if(null!=cstInfo) {
                orderLog.info("getMyDeliveryAddressCount cstId1 확인:"+ svo.getCstId());
                orderLog.info("getMyDeliveryAddressCount cstId2 확인:"+ cstInfo.getCustId());
                if(svo.getCstId().equals(cstInfo.getCustId())) {
                    ad = addressService.deliveryAddresstList(svo);
                }else {
                    orderLog.info("getMyDeliveryAddressCount Customer information does not match");
                }
            }else {
                orderLog.info("getMyDeliveryAddressCount Customer information does match");
            }
        }else {
            orderLog.info("getMyDeliveryAddressCount SessionUtil.getCstId empty");
        }

        return ad;
    }

    /**
     * @param dlvMsgHsrSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "배송지 메시지 정보를 가져온다.", notes = "배송지 메시지 정보를 가져온다.")
    @RequestMapping(value = "/getDlvMsgHsr", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "배송지 메시지 정보를 가져온다.")
    })
    @ResponseBody
    public PagingVO<DlvMsgHsrRVO> getDlvMsgHsr(@RequestBody DlvMsgHsrSVO dlvMsgHsrSVO) throws RestException {
        return addressService.getDlvMsgHsr(dlvMsgHsrSVO);
    }

    public String getIndexUrl(HttpServletRequest request) {

        String redirectUrl = jwtConfig.getLoginPageUrl();

        String port = "9002";

        return "http://"+request.getRemoteHost()+":"+ port + redirectUrl;
    }

    /**
     * 리다이렉트 페이지 처리
     *
     * @author mega
     * @since 2019. 7. 9.
     * @param request
     * @param mv
     * @param url
     * @param param
     * @return
     */
    private CustomModelAndView getRedirectView(HttpServletRequest request, CustomModelAndView mv, String url, String param, boolean requiredReturn) {

        StringBuffer sb = new StringBuffer();
        sb.append(url);
        if (requiredReturn) {
            //도메인 붙으면 sns2차 비번 인증 후 오류. 어차피 이부분에서만 써서 default 처리
            sb.append("?redirectUrl=").append(encodeStr(StringUtils.isBlank(request.getRequestURL())?"":request.getRequestURI(), "UTF-8"));

            /**
             * 로그인 후 주문서 이동 시 tmpOrdSeq 가 필요한데 get 방식 redirectUrl 바로 뒤에 tmpOrdSeq가 붙어야만 getTempOrder 에 제대로 전달 됨.
             * 주문서를 통한 로그인 페이지에 referUrl는 값이 없어서 삭제 함
             sb.append("?redirectUrl=").append(encodeStr(StringUtils.isBlank(request.getRequestURL())?"":request.getRequestURL().toString(), "UTF-8"));
             sb.append("&referUrl=").append(encodeStr(StringUtils.defaultString(request.getHeader("Referer"), ""), "UTF-8"));
             */
        }
        sb.append(param);

        mv.setView(new RedirectView(sb.toString()));
        return mv;
    }

    private String encodeStr(String str, String enc) {
        try {
            return URLEncoder.encode(str, enc);
        } catch (UnsupportedEncodingException e) {
            LOG.error(e.getMessage(), e);
        }
        return str;
    }


    /**
     * 주문 배송지 추가 상세 정보를 가져온다.
     *
     * @param customerDeliveryAddressSVO
     * @return
     * @throws RestException
     */
    @RequestMapping(value = "/getMyDeliveryAddInsWithCustInfoTelNo")
    public ModelAndView getMyDeliveryAddInsWithCustInfoTelNo(@RequestBody CustomerDeliveryAddressSVO customerDeliveryAddressSVO) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

        try {
            mv.addObject("shpngInfo", addressService.getMyDeliveryAddInsWithCustInfoTelNo(customerDeliveryAddressSVO));
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }

        mv.setViewName("mc/orderSheet/popup/myDeliveryAddressInsert");
        return mv;
    }


    /**
     * KSHOPSR-2205 선물하기 주문서 화면 로드
     *
     * @param
     * @return
     * @exception
     */
    @ApiOperation(value = "선물하기 주문서 화면 로드", notes = "선물하기 주문서 화면을 로드합니다.")
    @RequestMapping(value = "/present/orderSheet")
    @ApiResponses({@ApiResponse(code = 200, message = "선물하기 주문서 화면 로드")})
    public RestResponse<Map<String, Object>> presentOrderSheet(OrderSheetSVO orderSheetSVO, HttpServletRequest request, HttpServletResponse response, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws ViewException {

        boolean isCheckLogin = checkLogin();
        CustomModelAndView mv = new CustomModelAndView(isCheckLogin, staticUrlManager, getMCBasicInfo());

        String orderCheck = StringUtils.defaultString(request.getParameter("orderCheck"));  //비회원 주문시 로그인 페이지에서(js) 비회원 주문하기로 넘어온 param
        orderLog.info("{} presentOrderSheet param : {} ",OrderUtil.getOrderLog(request),orderSheetSVO.toString());

        boolean iosFlag = false;
        String user_agent = request.getHeader("User-Agent");
        if (StringUtil.isNotEmpty(user_agent) && !user_agent.matches(".*Android.*")) { // iOS
            iosFlag = true;
        }
        mv.addObject("iosFlag", iosFlag);

        String uri =  request.getRequestURI();
        HttpSession session = request.getSession();
        String sessionId = session.getId();
        LOG.info("sessionCheck  giftOrderSheet  uri : {}, sessionId : {}, isNewSession : {}, CstIfyVal : {}, ",uri,sessionId, session.isNew(), SessionUtil.getCstIfyVal());

        String testPgCoId = StringUtils.defaultString(request.getParameter("testPgCoId"));
        mv.addObject("testPgCoId", testPgCoId);
        orderSheetSVO.setTestPgCoId(testPgCoId);

        boolean isAppCardSearch = false;
        if (CodeConstants.EC.equals(DeviceUtil.getDevice(request))) {
    		OrderUtil.setEcLoginInfo(orderSheetSVO);
        }else {
        	OrderUtil.setMcLoginInfo(orderSheetSVO);
            isAppCardSearch = true;
        }

        // KSHOPSR-9546 핏콜
        String fitCollYn = StringUtils.defaultString(request.getParameter("fitCollYn")); // 핏콜여부
        String fitCollCardCode = StringUtils.defaultString(request.getParameter("cardCode")); // 핏콜카드코드
        String withCode =  StringUtils.defaultString(SessionUtil.getWithCode()); // 제휴사코드
        String fitCollLotteWithCode = "N";

        LOG.info(">>>>fitCollYn:{}", fitCollYn);
        LOG.info(">>>>fitCollCardCode:{}", fitCollCardCode);
        LOG.info(">>>>SessionUtil.getSnsLoginYn():{}", SessionUtil.getSnsLoginYn());
        LOG.info(">>>>SessionUtil.getSnsTpcd():{}", SessionUtil.getSnsTpcd());
        LOG.info(">>>>SessionUtil.getAppCrdLinkYn():{}", SessionUtil.getAppCrdLinkYn());
        LOG.info(">>>>SessionUtil.withCode():{}", SessionUtil.getWithCode());

        // 핏콜 여부(핏콜이면서 앱카드 인증을 받은고객인지)
        if(CodeConstants.YN_Y.equals(fitCollYn) && ((StringUtil.isNotEmpty(SessionUtil.getSnsLoginYn()) && StringUtil.isNotEmpty(SessionUtil.getSnsTpcd()))
                && SessionUtil.getSnsLoginYn().equalsIgnoreCase("Y") && SessionUtil.getSnsTpcd().equalsIgnoreCase("05"))
                || (StringUtil.isNotEmpty(SessionUtil.getAppCrdLinkYn()) && SessionUtil.getAppCrdLinkYn().equalsIgnoreCase("Y"))
        ) {
            fitCollYn = CodeConstants.YN_Y;

            // 제휴사코드가 롯데멤버스인경우
            if (StringUtil.isEmpty(fitCollCardCode) && "100311".equals(withCode)) {
                fitCollLotteWithCode = "Y";
            }
        } else {
            fitCollYn = CodeConstants.YN_N;
        }

        mv.addObject("fitCollYn", fitCollYn);
        mv.addObject("fitCollLotteWithCode", fitCollLotteWithCode);
        orderSheetSVO.setFitCollYn(fitCollYn);

        String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
        boolean isKtmembers = false;
        if (StringUtil.isNotEmpty(allianceCode) && ktmembersWithCode.equals(allianceCode)) {
            isKtmembers = true;
        }
        mv.addObject("isKtmembers",isKtmembers);

        //조회 기본 정보 세팅 임시 주문서 번호
        mv.addObject("orderTempSearchSVO", orderSheetSVO);

        if(!isCheckLogin){
            /**orderCheck 달고 로그인 페이지로 이동 하는 로직
             * b2c 통합 프로젝트 해당 로직은 리액트페이지로 변경
             * 그래도 들어온 케이스는 에러페이지로
             */
            //
            Map<String, Object> errorMap = new HashMap<String, Object>();
            errorMap.put("errorType", CommonConstants.ORDER_ERROR_SHEET_FAIL);
            errorMap.put("errorMessage", "e쿠폰 상품은 선물하기 불가");
            errorMap.put("redirectUrl", "orderError");
            return new RestResponse<>(errorMap, HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }

        mv.addObject("tmpOrdSeq", orderSheetSVO.getTmpOrdSeq());

        // 선물하기 카카오톡 설치여부 확인
        String kakaoInstallYN = "N";

        String kshopKaKaoSetup = request.getHeader("kshop-kakaosetup-yn");
        if (StringUtil.isNotEmpty(kshopKaKaoSetup)) {
            kakaoInstallYN = kshopKaKaoSetup;
        }
        mv.addObject("kakaoInstallYN", kakaoInstallYN);

        try {
        	String device = "EC".equals(StringUtil.defaultString(DeviceUtil.getDevice(request), "MC"))?"EC":"MC";
            // 선물하기주문 타입 설정
            orderSheetSVO.setOrderType("PRESENTORDER");
            orderSheetSVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());
            orderSheetSVO.setServiceChannel(channel);
            orderSheetSVO.setAppKind(DeviceUtil.getAppKind(request));
            orderSheetSVO.setDeviceType(DeviceUtil.getDeviceDetail(request));
            // 주문 상품 조회
            OrderSheetRVO orderSheetRVO = orderSheetService.getOrderSheet(orderSheetSVO, isCheckLogin, staticUrlManager);

            // KSHOPSR-3849 선물하기 정보 조회
            PresentOrderInfoRVO presentOrderInfoRVO = orderSheetService.getTmpPresentOrderInfo(orderSheetSVO.getTmpOrdSeq());

            // 쿠폰 선 적용
            orderSheetService.setAutoCouponAmt(orderSheetRVO, orderSheetSVO.getTmpOrdSeq());

            //KSHOPSR-2205 선물하기 - 이미지 조회
            PresentCardImageSVO cardImgSVO = new PresentCardImageSVO();
            cardImgSVO.setOrdMdaTpCd(orderSheetSVO.getOrdMdaTpCd());
            cardImgSVO.setCardImgClsfCd("1");//메인이미지만

            PresentCardThemeSVO cardThemeSVO = new PresentCardThemeSVO();
            cardThemeSVO.setOrdMdaTpCd(orderSheetSVO.getOrdMdaTpCd());
            cardThemeSVO.setGiftThmClsfCd("1"); //이미지테마만

            List<PresentCardThemeRVO> presentCardThemeList = presentOrderService.getPresentCardThemeList(cardThemeSVO);
            List<PresentCardImageRVO> presentCardImgList = presentOrderService.getPresentCardImgList(cardImgSVO);
            if(presentCardImgList != null && presentCardImgList.size() > 0) {
                for (PresentCardImageRVO img : presentCardImgList) {
                    img.setCardImgUrl(tobeImageHost.concat(img.getCardImgUrl()));
                }
            }

            orderSheetRVO.setTmpOrdSeq(orderSheetSVO.getTmpOrdSeq());

            mv.addObject("presentCardThemeList", presentCardThemeList);
            mv.addObject("presentCardImgList", presentCardImgList);
            mv.addObject("totalPromoCouponAmt", orderSheetRVO.getTotalPromoCouponAmt());
            mv.addObject("couponSelectCount", orderSheetRVO.getCouponSelectCount());
            mv.addObject("orderSheet", orderSheetRVO);
            mv.addObject("presentOrderInfo", presentOrderInfoRVO);

            // 06-04 수정
            // 결제수단 선택 알파페이인 경우 알파페이(브랜드페이) 결제 정보 조회
            // 주문에서 알파페이(브랜드페이) 회원여부 및 결제수단 리스트 조회
//            AlphaPayCstCtlVO brandPaySVO = new AlphaPayCstCtlVO();
//            brandPaySVO.setCstId(orderSheetRVO.getCstId());
//            AlphaPayCstCtlVO brandPayRVO = mypageAlphaPayService.selectAlphaPayUserInfo(brandPaySVO);
/*
            String pssSvo = "37";
            String alphaPayPssYN = mypageAlphaPayService.getAlphaPayPssYN(pssSvo);
            mv.addObject("alphaPayPssYN", alphaPayPssYN);
*/
            List<Map<String, Object>> methodRVO = new ArrayList<>();
            List<OrderSheetProductRVO> orderSheetProductRVO = orderSheetRVO.getOrderProductList();
            List<CardRVO> billingDiscountList = orderSheetProductRVO.get(0).getBillingDiscountList();
            BigDecimal rlTotalOrdAmt = orderSheetRVO.getRlTotalOrdAmt();
            int tmpOrdSeq = orderSheetSVO.getTmpOrdSeq();

//            brandPayRVO = new AlphaPayCstCtlVO();
            // 브랜드페이 회원이 아니면 cstId만 담아서 rvo 반환
//            mv.addObject("brandPayInfo", brandPayRVO);

            // KSHOPSR-7081 앱카드 - 간편결제 카드 및 기등록된 카드 조회
            AppCardListRVO rvo = null;
            if (CodeConstants.YN_Y.equals(orderSheetRVO.getTvhubAppCardPayPssYN())  && isAppCardSearch) {
                AppCardListSVO appCardSvo = new AppCardListSVO();
                appCardSvo.setCstId(orderSheetSVO.getCstId());
                appCardSvo.setTmpOrdSeq(orderSheetSVO.getTmpOrdSeq());
                appCardSvo.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_65);
                appCardSvo.setRlTotalOrdAmt(orderSheetRVO.getRlTotalOrdAmt());
                appCardSvo.setServiceChannel(channel);
                appCardSvo.setAppKind(DeviceUtil.getAppKind(request));
                appCardSvo.setDeviceType(DeviceUtil.getDeviceDetail(request));
                // 핏콜로 인입시 cardCode전달
                if (CodeConstants.YN_Y.equals(fitCollYn)) {
                    appCardSvo.setFitCollYn(fitCollYn);
                    appCardSvo.setCardCode(fitCollCardCode);
                }

                rvo = appCardPayService.getPayCardList(appCardSvo);
            }

            mv.addObject("appCardPay", rvo);

            if(!CodeConstants.YN_Y.equals(SessionUtil.getUmmryn())) {      //미통합회원

                //orderSheetRVO.setUsePssPnAmt(BigDecimal.ZERO);
                orderSheetRVO.setUsePssAlphaPnAmt(BigDecimal.ZERO);
                //orderSheetRVO.setTotalPnAlwnAmt(BigDecimal.ZERO);
                mv.addObject("orderSheet", orderSheetRVO);

            }

            // 페이지 세팅
            if (CommonConstants.ORDER_SHEET_TYPE_E.equals(orderSheetRVO.getOrderSheetType())) {

                /* b2c 통합프로젝트 : e쿠폰 상품은 선물하기 불가..
                mv.addObject("ecoupon", "Y");
                mv.setViewName("mc/orderSheet/presentOrderSheetEcoupon");
                 */
                Map<String, Object> errorMap = new HashMap<String, Object>();
                errorMap.put("errorType", CommonConstants.ORDER_ERROR_SHEET_FAIL);
                errorMap.put("errorMessage", "e쿠폰 상품은 선물하기 불가");
                errorMap.put("redirectUrl", "orderError");
                return new RestResponse<>(errorMap, HttpStatus.INTERNAL_SERVER_ERROR, messageSource);

            } else {
                mv.addObject("ecoupon", "N");
                mv.setViewName("mc/orderSheet/presentOrderSheet");
            }

            //선물하기 주문서 사용 불가 결제수단 처리
            if(orderSheetRVO.getCstPayMns() != null) {
                if("02".equals(orderSheetRVO.getCstPayMns().getPayMnsCtlId())                       // 무통장
                        || "10".equals(orderSheetRVO.getCstPayMns().getPayMnsCtlId())               // 핸드폰
                        || "12".equals(orderSheetRVO.getCstPayMns().getPayMnsCtlId())               // 계좌이체
                ) {
                    orderSheetRVO.setCstPayMns(null);
                }
            }

            // KSHOPSR-13406 스크립트 개발 - 전시 카테고리코드/이름 (대, 중, 소) 연동
//            if(orderSheetRVO.getOrderProductList() != null && orderSheetRVO.getOrderProductList().size() > 0) {
//                List<OrderSheetProductRVO> prdList = orderSheetRVO.getOrderProductList();
//                ProductSummarySVO prdSumSVO = new ProductSummarySVO();
//                List<String> prdIds = new ArrayList<String>();
//                for(OrderSheetProductRVO prd : prdList) {
//                	if (!prdIds.contains(prd.getPrdId())) {
//                		prdIds.add(prd.getPrdId());
//                	}
//                }
//                prdSumSVO.setPrdIds(prdIds);
//
//                List<ProductCategoryRVO> cateList =  productService.getProductCategoryInfo(prdSumSVO);
//                if(cateList != null && cateList.size() > 0) {
//                    JSONArray jsonArray = new JSONArray();
//                    mv.addObject("productCategory", jsonArray.toJSONString(cateList));
//                }
//            }
        } catch (RestException e) {
            orderLog.info("{} presentOrderSheet ERROR return : {} ",OrderUtil.getOrderLog(request),e.getErrorMsg());
            Map<String, Object> errorMap = new HashMap<String, Object>();
            errorMap.put("errorType", CommonConstants.ORDER_ERROR_SHEET_FAIL);
            errorMap.put("errorMessage", e.getErrorMsg());
            errorMap.put("redirectUrl", "orderError");
            return new RestResponse<>(errorMap, HttpStatus.INTERNAL_SERVER_ERROR, messageSource);

        } catch (Exception e) {
            LOG.info("presentOrderSheet MC ERROR : {}", e.toString());
            throw new ViewException(e.getMessage());

        }

        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }


    /**
     * b2c 기프티쇼 주문서 화면 로드
     *
     * @param
     * @return
     * @exception
     */
    @ApiOperation(value = "기프티쇼 주문서 화면 로드", notes = "b2c 기프티쇼 주문서 화면을 로드합니다.")
    @RequestMapping(value = "/giftishow/orderSheet")
    @ApiResponses({@ApiResponse(code = 200, message = "기프티쇼 주문서 화면")})
    public RestResponse<Map<String, Object>> giftishowOrderSheet(OrderSheetSVO orderSheetSVO, HttpServletRequest request, HttpServletResponse response, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws ViewException {
        boolean isCheckLogin = checkLogin();
        CustomModelAndView mv = new CustomModelAndView(isCheckLogin, staticUrlManager, getMCBasicInfo());

        String orderCheck = StringUtils.defaultString(request.getParameter("orderCheck"));  //비회원 주문시 로그인 페이지에서(js) 비회원 주문하기로 넘어온 param
        orderLog.info("{} giftishowOrderSheet param : {} ",OrderUtil.getOrderLog(request),orderSheetSVO.toString());

        boolean iosFlag = false;
        boolean isAppCardSearch = false;
        String user_agent = request.getHeader("User-Agent");
        if (StringUtil.isNotEmpty(user_agent) && !user_agent.matches(".*Android.*")) { // iOS
            iosFlag = true;
        }
        mv.addObject("iosFlag", iosFlag);

        String uri =  request.getRequestURI();
        HttpSession session = request.getSession();
        String sessionId = session.getId();
        LOG.info("sessionCheck  giftishowOrderSheet  uri : {}, sessionId : {}, isNewSession : {}, CstIfyVal : {}, ",uri,sessionId, session.isNew(), SessionUtil.getCstIfyVal());

        if (CodeConstants.EC.equals(DeviceUtil.getDevice(request))) {
    		OrderUtil.setEcLoginInfo(orderSheetSVO);
        }else {
        	OrderUtil.setMcLoginInfo(orderSheetSVO);
            isAppCardSearch = true;
        }

        // KSHOPSR-9546 핏콜
        String fitCollYn = StringUtils.defaultString(request.getParameter("fitCollYn")); // 핏콜여부
        String fitCollCardCode = StringUtils.defaultString(request.getParameter("cardCode")); // 핏콜카드코드
        String withCode =  StringUtils.defaultString(SessionUtil.getWithCode()); // 제휴사코드
        String fitCollLotteWithCode = "N";

        LOG.info(">>>>fitCollYn:{}", fitCollYn);
        LOG.info(">>>>fitCollCardCode:{}", fitCollCardCode);
        LOG.info(">>>>SessionUtil.getSnsLoginYn():{}", SessionUtil.getSnsLoginYn());
        LOG.info(">>>>SessionUtil.getSnsTpcd():{}", SessionUtil.getSnsTpcd());
        LOG.info(">>>>SessionUtil.getAppCrdLinkYn():{}", SessionUtil.getAppCrdLinkYn());
        LOG.info(">>>>SessionUtil.withCode():{}", SessionUtil.getWithCode());

        // 핏콜 여부(핏콜이면서 앱카드 인증을 받은고객인지)
        if(CodeConstants.YN_Y.equals(fitCollYn) && ((StringUtil.isNotEmpty(SessionUtil.getSnsLoginYn()) && StringUtil.isNotEmpty(SessionUtil.getSnsTpcd()))
                && SessionUtil.getSnsLoginYn().equalsIgnoreCase("Y") && SessionUtil.getSnsTpcd().equalsIgnoreCase("05"))
                || (StringUtil.isNotEmpty(SessionUtil.getAppCrdLinkYn()) && SessionUtil.getAppCrdLinkYn().equalsIgnoreCase("Y"))
        ) {
            fitCollYn = CodeConstants.YN_Y;

            // 제휴사코드가 롯데멤버스인경우
            if (StringUtil.isEmpty(fitCollCardCode) && "100311".equals(withCode)) {
                fitCollLotteWithCode = "Y";
            }
        } else {
            fitCollYn = CodeConstants.YN_N;
        }


        mv.addObject("fitCollYn", fitCollYn);
        mv.addObject("fitCollLotteWithCode", fitCollLotteWithCode);
        orderSheetSVO.setFitCollYn(fitCollYn);

        String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
        boolean isKtmembers = false;
        if (StringUtil.isNotEmpty(allianceCode) && ktmembersWithCode.equals(allianceCode)) {
            isKtmembers = true;
        }
        mv.addObject("isKtmembers",isKtmembers);

        //조회 기본 정보 세팅 임시 주문서 번호
        mv.addObject("orderTempSearchSVO", orderSheetSVO);

        if(!isCheckLogin){

            /** orderCheck 달고 로그인 페이지로 이동 하는 로직
             * b2c 통합 프로젝트 해당 로직은 리액트페이지로 변경
             * 그래도 들어온 케이스는 에러페이지로
             */
            Map<String, Object> errorMap = new HashMap<String, Object>();
            errorMap.put("errorType", CommonConstants.ORDER_ERROR_SHEET_FAIL);
            errorMap.put("errorMessage", "e쿠폰 상품 비회원 주문 불가 합니다.");
            errorMap.put("redirectUrl", "orderError");
            return new RestResponse<>(errorMap, HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }

        mv.addObject("tmpOrdSeq", orderSheetSVO.getTmpOrdSeq());

        // 선물하기 카카오톡 설치여부 확인
        String kakaoInstallYN = "N";

        String kshopKaKaoSetup = request.getHeader("kshop-kakaosetup-yn");
        if (StringUtil.isNotEmpty(kshopKaKaoSetup)) {
            kakaoInstallYN = kshopKaKaoSetup;
        }
        mv.addObject("kakaoInstallYN", kakaoInstallYN);

        try {
            // 기프티쇼주문 타입 설정 : 일반주문서와 동일
            orderSheetSVO.setOrderType("ORDER");
            mv.addObject("ecoupon", "Y");
            orderSheetSVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());
            orderSheetSVO.setServiceChannel(channel);
            orderSheetSVO.setAppKind(DeviceUtil.getAppKind(request));
            orderSheetSVO.setDeviceType(DeviceUtil.getDeviceDetail(request));
            // 주문 상품 조회
            OrderSheetRVO orderSheetRVO = orderSheetService.getOrderSheet(orderSheetSVO, isCheckLogin, staticUrlManager);

            // 쿠폰 선 적용
            orderSheetService.setAutoCouponAmt(orderSheetRVO, orderSheetSVO.getTmpOrdSeq());


/**
 GIFT_THM_CLSF_CD	1	이미지  (배너, 카드)
 GIFT_THM_CLSF_CD	2	메시지

 CARD_IMG_CLSF_CD	1	메인 이미지(배너)
 CARD_IMG_CLSF_CD	2	서브 이미지(카드)
 */


            //KSHOPSR-2205 선물하기 - 이미지 조회
            PresentCardImageSVO cardImgSVO = new PresentCardImageSVO();
            cardImgSVO.setOrdMdaTpCd(orderSheetSVO.getOrdMdaTpCd());
            cardImgSVO.setCardImgClsfCd("1");//메인이미지만

            PresentCardThemeSVO cardThemeSVO = new PresentCardThemeSVO();
            cardThemeSVO.setOrdMdaTpCd(orderSheetSVO.getOrdMdaTpCd());
            cardThemeSVO.setGiftThmClsfCd("1"); //메인이미지테마만

            //--main(배너)
            List<PresentCardImageRVO> giftishowBannerImgList = presentOrderService.getPresentCardImgList(cardImgSVO);

            //--main(배너)와 카드 테마
            List<PresentCardThemeRVO> giftishowCardThemeList = presentOrderService.getPresentCardThemeList(cardThemeSVO);

            //--카드 이미지
            cardImgSVO.setCardImgClsfCd("2");

            //--main
            List<PresentCardImageRVO> giftishowCardImgList = presentOrderService.getPresentCardImgList(cardImgSVO);

            cardThemeSVO.setGiftThmClsfCd("2"); //추천메세지 테마
            cardImgSVO.setCardImgClsfCd("3");//추천메세지

            //--추천메세지 테마
            List<PresentCardThemeRVO> giftishowRcmdMsgThemeList = presentOrderService.getPresentCardThemeList(cardThemeSVO);

            //--추천메세지
            List<PresentCardImageRVO> giftishowRcmdMsgList = presentOrderService.getPresentCardImgList(cardImgSVO);

            if(giftishowCardImgList != null && giftishowCardImgList.size() > 0) {
                for (PresentCardImageRVO img : giftishowCardImgList) {
                    img.setCardImgUrl(tobeImageHost.concat(img.getCardImgUrl()));
                }
            }

            if(giftishowBannerImgList != null && giftishowBannerImgList.size() > 0) {
                for (PresentCardImageRVO img : giftishowBannerImgList) {
                    img.setCardImgUrl(tobeImageHost.concat(img.getCardImgUrl()));
                }
            }

            mv.addObject("giftishowCardThemeList", giftishowCardThemeList);
            mv.addObject("giftishowCardImgList", giftishowCardImgList);
            mv.addObject("giftishowBannerThemeList", giftishowCardThemeList);
            mv.addObject("giftishowBannerImgList", giftishowBannerImgList);

            mv.addObject("giftishowRcmdMsgThemeList", giftishowRcmdMsgThemeList);
            mv.addObject("giftishowRcmdMsgList", giftishowRcmdMsgList);

            Map<String, Object> savedCstGiftCard = new HashMap<>();
            savedCstGiftCard.put("banner", "");
            savedCstGiftCard.put("card", "");

            List<GiftCardMessageRVO> savedGiftCardList = mypageGiftCardMessageService.giftCardMessageDetail(new GiftCstGiftMessageSVO());
            if(savedGiftCardList != null && savedGiftCardList.size() > 0 && savedGiftCardList.get(0).getGiftThmId() != null) {
                for(GiftCardMessageRVO _data : savedGiftCardList) {
                    if(_data.getCardImgClsfCd() == null  || "".equals(_data.getCardImgClsfCd())) {
                        continue;
                    } else if("1".equals(_data.getCardImgClsfCd())) {       //main
                        savedCstGiftCard.put("banner", _data);
                    } else if("2".equals(_data.getCardImgClsfCd())) {       //sub
                        savedCstGiftCard.put("card", _data);
                    }
                }
            } else {

                GiftCardMessageSVO giftCardMessageSVO = new GiftCardMessageSVO();
                giftCardMessageSVO.setClsCdId("IMGS");
                giftCardMessageSVO.setInfoStsCd("Y");
                giftCardMessageSVO.setCdGrpId("IMGS_GIFT_MSG");
                List<GiftThmMessageRVO> defaultGiftCardList = mypageGiftCardMessageService.selectGiftCardMessageDefaultImg(giftCardMessageSVO);

                if(defaultGiftCardList != null && defaultGiftCardList.size() > 0) {
                    for(GiftCardMessageRVO _data : defaultGiftCardList.get(0).getCardInfo()) {
                        if(_data.getCardImgClsfCd() == null  || "".equals(_data.getCardImgClsfCd())) {
                            continue;
                        } else if("1".equals(_data.getCardImgClsfCd())) {       //main
                            savedCstGiftCard.put("banner", _data);
                        } else if("2".equals(_data.getCardImgClsfCd())) {       //sub
                            savedCstGiftCard.put("card", _data);
                        }
                    }
                }

            }

            mv.addObject("savedGiftishowCardBanner", savedCstGiftCard);

            orderSheetRVO.setTmpOrdSeq(orderSheetSVO.getTmpOrdSeq());
            mv.addObject("orderSheet", orderSheetRVO);
            mv.addObject("couponSelectCount", orderSheetRVO.getCouponSelectCount());
            mv.addObject("totalPromoCouponAmt", orderSheetRVO.getTotalPromoCouponAmt());

            mv.addObject("alphaPayPssYN", "N");

            List<Map<String, Object>> methodRVO = new ArrayList<>();
            List<OrderSheetProductRVO> orderSheetProductRVO = orderSheetRVO.getOrderProductList();
            List<CardRVO> billingDiscountList = orderSheetProductRVO.get(0).getBillingDiscountList();
            BigDecimal rlTotalOrdAmt = orderSheetRVO.getRlTotalOrdAmt();
            int tmpOrdSeq = orderSheetSVO.getTmpOrdSeq();

            // KSHOPSR-7081 앱카드 - 간편결제 카드 및 기등록된 카드 조회
            AppCardListRVO rvo = null;
            if (CodeConstants.YN_Y.equals(orderSheetRVO.getTvhubAppCardPayPssYN())  && isAppCardSearch) {
                AppCardListSVO appCardSvo = new AppCardListSVO();
                appCardSvo.setCstId(orderSheetSVO.getCstId());
                appCardSvo.setTmpOrdSeq(orderSheetSVO.getTmpOrdSeq());
                appCardSvo.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_65);
                appCardSvo.setRlTotalOrdAmt(orderSheetRVO.getRlTotalOrdAmt());
                appCardSvo.setServiceChannel(channel);
                appCardSvo.setAppKind(DeviceUtil.getAppKind(request));
                appCardSvo.setDeviceType(DeviceUtil.getDeviceDetail(request));
                // 핏콜로 인입시 cardCode전달
                if (CodeConstants.YN_Y.equals(fitCollYn)) {
                    appCardSvo.setFitCollYn(fitCollYn);
                    appCardSvo.setCardCode(fitCollCardCode);
                }

                rvo = appCardPayService.getPayCardList(appCardSvo);
            }

            mv.addObject("appCardPay", rvo);
            mv.addObject("ecoupon", "N");

            if(!CodeConstants.YN_Y.equals(SessionUtil.getUmmryn())) {      //미통합회원

                //orderSheetRVO.setUsePssPnAmt(BigDecimal.ZERO);
                orderSheetRVO.setUsePssAlphaPnAmt(BigDecimal.ZERO);
                //orderSheetRVO.setTotalPnAlwnAmt(BigDecimal.ZERO);
                mv.addObject("orderSheet", orderSheetRVO);

            }

            // KSHOPSR-13406 스크립트 개발 - 전시 카테고리코드/이름 (대, 중, 소) 연동
//            if(orderSheetRVO.getOrderProductList() != null && orderSheetRVO.getOrderProductList().size() > 0) {
//                List<OrderSheetProductRVO> prdList = orderSheetRVO.getOrderProductList();
//                ProductSummarySVO prdSumSVO = new ProductSummarySVO();
//                List<String> prdIds = new ArrayList<String>();
//                for(OrderSheetProductRVO prd : prdList) {
//                	if (!prdIds.contains(prd.getPrdId())) {
//                		prdIds.add(prd.getPrdId());
//                	}
//                }
//                prdSumSVO.setPrdIds(prdIds);
//
//                List<ProductCategoryRVO> cateList =  productService.getProductCategoryInfo(prdSumSVO);
//                if(cateList != null && cateList.size() > 0) {
//                    JSONArray jsonArray = new JSONArray();
//                    mv.addObject("productCategory", jsonArray.toJSONString(cateList));
//                }
//            }
        } catch (RestException e) {
            orderLog.info("{} giftishowOrderSheet ERROR return : {} ",OrderUtil.getOrderLog(request),e.getErrorMsg());
            Map<String, Object> errorMap = new HashMap<String, Object>();
            errorMap.put("errorType", CommonConstants.ORDER_ERROR_SHEET_FAIL);
            errorMap.put("errorMessage", e.getErrorMsg());
            errorMap.put("redirectUrl", "orderError");
            return new RestResponse<>(errorMap, HttpStatus.INTERNAL_SERVER_ERROR, messageSource);

        } catch (Exception e) {
            LOG.info("giftishowOrderSheet ERROR : {}", e.toString());
            throw new ViewException(e.getMessage());
        }

        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }
}
