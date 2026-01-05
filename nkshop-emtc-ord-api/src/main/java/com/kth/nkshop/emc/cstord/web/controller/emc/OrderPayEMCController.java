package com.kth.nkshop.emc.cstord.web.controller.emc;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;

import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emc.cstord.web.service.EmailService;
import com.kth.nkshop.emc.cstord.web.service.OrderPgTransService;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransRVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayTransSVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.inipay.mc.IniPayTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.cert.KiccCertMcRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderProductSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayBankTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayCardTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayCellphoneTransMCSVO;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@RestController("OrdOrderPayEMCController")
@RequestMapping(value = "/web/emc")
public class OrderPayEMCController extends CustOrdDefaultEMCController {
    private static final Logger LOG = LoggerFactory.getLogger(OrderPayEMCController.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.OrdOrderPayEMCController");
    
    @Autowired
    protected Aes256Cipher aes256Cipher;
    
    /* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    private OrderPgTransService orderPgTransService;
    
    @Autowired
    private EmailService emailService;

    @Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private MessageSource messageSource;

	/**
     * 적립금만으로 결제
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "적립금만으로 결제", notes = "적립금만으로 결제합니다")
    @RequestMapping(value = "/order/onlyPointPay")
    @ApiResponses({@ApiResponse(code = 200, message = "결과")})
    public ModelAndView onlyPointPay(HttpServletRequest request) throws ViewException {
		CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        orderLog.info("{} onlyPointPay param = {} ",OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));
        mv.setViewName("mc/orderSheet/payReturnUrl");

		PayTransVO payTransVO = new PayTransVO();

		try {
            String merchantDataString = aes256Cipher.decrypt(StringUtils.defaultString(request.getParameter("merchantData")));
            Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(merchantDataString);
            LOG.info("merchantData : {}",merchantData);
            
            payTransVO.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_G);
            payTransVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
            
            if (CodeConstants.EC.equals(DeviceUtil.getDevice(request))) {
        		OrderUtil.setEcLoginInfo(payTransVO);
            }else {
            	OrderUtil.setMcLoginInfo(payTransVO);
            }
            OrderUtil.setTransParam(request, payTransVO);//PG 에서 보낸 파라미터 세팅
            OrderUtil.setMerchantData(merchantData, payTransVO);//PG에 보낸 고유 kth 파라미터 세팅

            orderLog.info("{} onlyPointPay payTransVO = {} ",OrderUtil.getOrderLog(request), payTransVO.toString());
			OrderMasterSVO rvo = orderPgTransService.onlyPointPay(payTransVO);

			mv.addObject("ordId",rvo.getOrdId());
			mv.addObject("cstId",rvo.getCstId());
			mv.addObject("cstNm",payTransVO.getNonCstNm());
            mv.addObject("cstPhoneNo",payTransVO.getNonCstPhoneNo());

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
			mv.addObject("nextUrl","/custord/mc/orderComplete");
        }catch (RestException e){
            orderLog.info("{} onlyPointPay ERROR msg = {} = {} ",OrderUtil.getOrderLog(request), e.toString());
			mv.addObject("nextUrl","/custord/mc/orderError");
			mv.addObject("errorMsg", e.toString());
			mv.addObject("tmpOrdSeq", payTransVO.getTmpOrdSeq());
        }
        return mv;
    }
    
    /**
     * 이니시스 인증결과
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "이니시스 인증결과", notes = "이니시스 인증결과를 반환합니다.")
    @RequestMapping(value = "/order/iniPayReturnUrl")
    @ApiResponses({@ApiResponse(code = 200, message = "이니시스 인증결과")})
    public ModelAndView iniPayCardReturnUrl(HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        orderLog.info("{} iniPayCardReturnUrl param = {} ",OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));
        mv.setViewName("mc/orderSheet/payReturnUrl");

		IniPayTransMCSVO iniPayTransMCSVO = new IniPayTransMCSVO();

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
			if("01".equals(request.getParameter("P_STATUS"))) {
				mv.addObject("nextUrl","/custord/mc/orderError");
				mv.addObject("errorMsg", StringUtils.defaultString(request.getParameter("P_RMESG1")));
				mv.addObject("tmpOrdSeq", merchantData.get("tmpOrdSeq"));
				return mv;
			}

			iniPayTransMCSVO.setStatus(StringUtils.defaultString(request.getParameter("P_STATUS")));
			iniPayTransMCSVO.setRmesg1(StringUtils.defaultString(request.getParameter("P_RMESG1")));
			iniPayTransMCSVO.setTid(StringUtils.defaultString(request.getParameter("P_TID")));
			iniPayTransMCSVO.setReqUrl(StringUtils.defaultString(request.getParameter("P_REQ_URL")));
			iniPayTransMCSVO.setNoti(StringUtils.defaultString(request.getParameter("P_NOTI")));
			iniPayTransMCSVO.setAmt(StringUtils.defaultString(request.getParameter("P_AMT")));
			iniPayTransMCSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.

			if (CodeConstants.EC.equals(DeviceUtil.getDevice(request))) {
        		OrderUtil.setEcLoginInfo(iniPayTransMCSVO);
            }else {
            	OrderUtil.setMcLoginInfo(iniPayTransMCSVO);
            }
			OrderUtil.setTransParam(request, iniPayTransMCSVO);//PG 에서 보낸 파라미터 세킹
			OrderUtil.setMerchantData(merchantData, iniPayTransMCSVO);//PG에 보낸 고유 kth 파라미터 세팅

			//총금액 확인
			//        orderSheetService.orderValidation();

			/**
             * mc 쿠키 및 세션 삭제되는 오류로 인해 새로 세션 및 쿠키 생성. vo에 setCrstId 
             */
			iniPayTransMCSVO.setCstId(checkLogin(iniPayTransMCSVO));


			orderLog.info("{} iniPayCardReturnUrl iniPayTransMCSVO = {} ",OrderUtil.getOrderLog(request), iniPayTransMCSVO.toString());
			OrderMasterSVO rvo = orderPgTransService.iniPayMCResultTrans(iniPayTransMCSVO, checkLogin());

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
			mv.addObject("nextUrl","/custord/mc/orderComplete");
        }catch (RestException e){
            orderLog.info("{} iniPayCardReturnUrl ERROR msg = {} = {} ",OrderUtil.getOrderLog(request), e.toString());
			mv.addObject("nextUrl","/custord/mc/orderError");
			mv.addObject("errorMsg", e.toString());
			mv.addObject("tmpOrdSeq", iniPayTransMCSVO.getTmpOrdSeq());
		}

        return mv;
    }
    
    /**
     * 스마트로 승인 페이지
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "smilePayResultTrans", notes = "스마일페이")
    @RequestMapping(value = "/order/smilePayResultTrans")
    @ApiResponses({@ApiResponse(code = 200, message = "주문결과")})
    public ModelAndView smilePayResultTrans(HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        orderLog.info("{} smilePayResultTrans param = {} ",OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));
        mv.setViewName("mc/orderSheet/payReturnUrl");

		Map<String, String> merchantData = new HashMap<>();
		OrderMasterSVO rvo = null;

		try {
            /*String merchantDataString = aes256Cipher.decrypt(StringUtils.defaultString(request.getParameter("MallReserved")));
            merchantData = OrderUtil.getMerchantDataEncrypt(merchantDataString);
            */
			// MallReserved 길이변경에 따라 알파페이에서 사용한 방법으로 처리
            AlphaPayTransSVO alphaPaySVO = new AlphaPayTransSVO();
            alphaPaySVO.setTmpOrdSeq(Integer.parseInt(request.getParameter("tmpOrdSeq")));
			AlphaPayTransRVO transRVO = orderPgTransService.getAlphaPayReqAuthInfo(alphaPaySVO);

			merchantData = OrderUtil.getMerchantDataEncrypt(transRVO.getWpayLinkCnn());
			LOG.info("merchantData : {}",merchantData);

			String methodType = StringUtils.defaultString(request.getParameter("PayMethod"));
            LOG.info("methodType : {}",methodType);
            
            // KSHOPSR-13162 결제승인시 PG사 변경 방어 처리 
            String merchantPgCoId = StringUtils.defaultString(merchantData.get("pgCoId"));
            if (StringUtil.isEmpty(merchantPgCoId) || !PgConstants.PAY_PG_SMILEPAY.equals(merchantPgCoId)) {
            	LOG.error(">>>주문번호 :{}, 저장된 PG사 코드:{}", StringUtils.defaultString(merchantData.get("ordId")), merchantPgCoId);
            	throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
            }

            switch (methodType){
                case "CARD" :
                    SmilePayCardTransMCSVO smilePayCardTransMCSVO = OrderUtil.getSmilePayCardTransMCSVO(request);
                    smilePayCardTransMCSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
                    if (CodeConstants.EC.equals(DeviceUtil.getDevice(request))) {
                		OrderUtil.setEcLoginInfo(smilePayCardTransMCSVO);
                    }else {
                    	OrderUtil.setMcLoginInfo(smilePayCardTransMCSVO);
                    }
                    OrderUtil.setMerchantData(merchantData, smilePayCardTransMCSVO);//PG에 보낸 고유 kth 파라미터 세팅
                    
                    /**
                     * mc 쿠키 및 세션 삭제되는 오류로 인해 새로 세션 및 쿠키 생성. vo에 setCrstId 
                     */
                    smilePayCardTransMCSVO.setCstId(checkLogin(smilePayCardTransMCSVO));
                    
                    // 페이북 여부 (STAGE에서 상용으로 호출하기 위한 구분값)
                    String payboocYn = CodeConstants.YN_N;
                    String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
                	if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
                		payboocYn = CodeConstants.YN_Y;
                	}
                    
                	smilePayCardTransMCSVO.setPayboocYn(payboocYn);
                    orderLog.info("{} smilePayResultTrans smilePayCardTransMCSVO = {} ",OrderUtil.getOrderLog(request), smilePayCardTransMCSVO.toString());
                    rvo = orderPgTransService.smilePayCardMcResultTrans(smilePayCardTransMCSVO, checkLogin());

                    break;
                case "BANK" :
                    SmilePayBankTransMCSVO smilePayBankTransMCSVO = OrderUtil.getSmilePayBankTransMCSVO(request);
                    smilePayBankTransMCSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
                    if (CodeConstants.EC.equals(DeviceUtil.getDevice(request))) {
                		OrderUtil.setEcLoginInfo(smilePayBankTransMCSVO);
                    }else {
                    	OrderUtil.setMcLoginInfo(smilePayBankTransMCSVO);
                    }
                    OrderUtil.setMerchantData(merchantData, smilePayBankTransMCSVO);//PG에 보낸 고유 kth 파라미터 세팅
                    
                    /**
                     * mc 쿠키 및 세션 삭제되는 오류로 인해 새로 세션 및 쿠키 생성. vo에 setCrstId 
                     */
                    smilePayBankTransMCSVO.setCstId(checkLogin(smilePayBankTransMCSVO));
                    orderLog.info("{} smilePayResultTrans smilePayBankTransMCSVO = {} ",OrderUtil.getOrderLog(request), smilePayBankTransMCSVO.toString());
                    rvo = orderPgTransService.smilePayBankMcResultTrans(smilePayBankTransMCSVO, checkLogin());
                    
                    break;
                case "VBANK" :
                    SmilePayVbankTransMCSVO smilePayVbankTransMCSVO = OrderUtil.getSmilePayVbankTransMCSVO(request);
                    smilePayVbankTransMCSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
                    if (CodeConstants.EC.equals(DeviceUtil.getDevice(request))) {
                		OrderUtil.setEcLoginInfo(smilePayVbankTransMCSVO);
                    }else {
                    	OrderUtil.setMcLoginInfo(smilePayVbankTransMCSVO);
                    }
                    OrderUtil.setMerchantData(merchantData, smilePayVbankTransMCSVO);//PG에 보낸 고유 kth 파라미터 세팅
                    
                    /**
                     * mc 쿠키 및 세션 삭제되는 오류로 인해 새로 세션 및 쿠키 생성. vo에 setCrstId 
                     */
                    smilePayVbankTransMCSVO.setCstId(checkLogin(smilePayVbankTransMCSVO));
                    orderLog.info("{} smilePayResultTrans smilePayVbankTransMCSVO = {} ",OrderUtil.getOrderLog(request), smilePayVbankTransMCSVO.toString());
                    rvo = orderPgTransService.smilePayVbankMcResultTrans(smilePayVbankTransMCSVO, checkLogin());
                    
                    break;
                case "CELLPHONE" :
                    SmilePayCellphoneTransMCSVO smilePayCellphoneTransMCSVO = OrderUtil.getSmilePayCellphoneTransMCSVO(request);
                    smilePayCellphoneTransMCSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
                    if (CodeConstants.EC.equals(DeviceUtil.getDevice(request))) {
                		OrderUtil.setEcLoginInfo(smilePayCellphoneTransMCSVO);
                    }else {
                    	OrderUtil.setMcLoginInfo(smilePayCellphoneTransMCSVO);
                    }
                    OrderUtil.setMerchantData(merchantData, smilePayCellphoneTransMCSVO);//PG에 보낸 고유 kth 파라미터 세팅
                    
                    /**
                     * mc 쿠키 및 세션 삭제되는 오류로 인해 새로 세션 및 쿠키 생성. vo에 setCrstId 
                     */
                    smilePayCellphoneTransMCSVO.setCstId(checkLogin(smilePayCellphoneTransMCSVO));
                    orderLog.info("{} smilePayResultTrans smilePayCellphoneTransMCSVO = {} ",OrderUtil.getOrderLog(request), smilePayCellphoneTransMCSVO.toString());
                    rvo =  orderPgTransService.smilePayCellphoneMcResultTrans(smilePayCellphoneTransMCSVO, checkLogin());
                    
                    break;
                default:
                    throw new ViewException(HttpStatus.BAD_REQUEST, "파라미터 오류입니다.");
            }
            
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
			mv.addObject("nextUrl","/custord/mc/orderComplete");
        }catch (RestException e){
            orderLog.info("{} smilePayResultTrans ERROR msg = {} = {} ",OrderUtil.getOrderLog(request), e.toString());
			mv.addObject("nextUrl","/custord/mc/orderError");
			mv.addObject("errorMsg", e.toString());
			mv.addObject("tmpOrdSeq", merchantData.get("tmpOrdSeq"));
        }
        return mv;
    }
    
    /**
     * KCP 인증결과
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "KCP 인증결과", notes = "KCP 인증결과를 반환합니다.")
    @RequestMapping(value = "/order/kcpPayResultTrans")
    @ApiResponses({@ApiResponse(code = 200, message = "KCP 인증결과")})
    public ModelAndView kcpPayResultTrans(HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        orderLog.info("{} kcpPayResultTrans param = {} ",OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));
        mv.setViewName("mc/orderSheet/payReturnUrl");

		KcpPayTransSVO kcpPayTransSVO = new KcpPayTransSVO();

		try {
			LOG.info("################## KCP 인증완료 ###############");
			LOG.info("req_tx : {}", request.getParameter("req_tx"));
			LOG.info("tran_cd : {}", request.getParameter("tran_cd"));
			LOG.info("ordr_idxx : {}", request.getParameter("ordr_idxx"));
			LOG.info("good_name : {}", request.getParameter("good_name"));
			LOG.info("good_mny : {}", request.getParameter("good_mny"));
			LOG.info("tno : {}", request.getParameter("tno"));
			LOG.info("use_pay_method : {}", request.getParameter("use_pay_method"));

			String merchantDataString = aes256Cipher.decrypt(StringUtils.defaultString(request.getParameter("param_opt_1")));
			Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(merchantDataString);
			LOG.info("merchantData : {}",merchantData);

			if(request.getParameter("req_tx") == null) { // 사용자가 취소하면 취소페이지로 이동한다.
				mv.addObject("nextUrl","/custord/mc/orderSheetCancel");
				mv.addObject("tmpOrdSeq", merchantData.get("tmpOrdSeq"));
				/*
				 * KSHOPSR-5392 AOS KCP 결제취소 후 user-agent 초기화 이슈로 APP 구분 예외처리 param_opt_2 파라미터 활용
				 */
				String deviceInfo = StringUtils.defaultString(request.getParameter("param_opt_2"));
				mv.addObject("deviceInfo", deviceInfo);
				return mv;
			}

			kcpPayTransSVO.setReqTx(StringUtils.defaultString(request.getParameter("req_tx"), ""));
			kcpPayTransSVO.setTranCd(StringUtils.defaultString(request.getParameter("tran_cd"), ""));
			kcpPayTransSVO.setOrdrIdxx(StringUtils.defaultString(request.getParameter("ordr_idxx"), ""));
			kcpPayTransSVO.setGoodName(StringUtils.defaultString(request.getParameter("good_name"), ""));
			kcpPayTransSVO.setTno(StringUtils.defaultString(request.getParameter("tno"), ""));
			kcpPayTransSVO.setBuyrName(StringUtils.defaultString(request.getParameter("buyr_name"), ""));
			kcpPayTransSVO.setBuyrTel1(StringUtils.defaultString(request.getParameter("buyr_tel1"), ""));
			kcpPayTransSVO.setBuyrTel2(StringUtils.defaultString(request.getParameter("buyr_tel2"), ""));
			kcpPayTransSVO.setBuyrMail(StringUtils.defaultString(request.getParameter("buyr_mail"), ""));
			kcpPayTransSVO.setUsePayMethod(StringUtils.defaultString(request.getParameter("use_pay_method"), ""));
			kcpPayTransSVO.setEncData(StringUtils.defaultString(request.getParameter("enc_data"), ""));
			kcpPayTransSVO.setEncInfo(StringUtils.defaultString(request.getParameter("enc_info"), ""));
			kcpPayTransSVO.setGoodMny(StringUtils.defaultString(request.getParameter("good_mny"), ""));
			kcpPayTransSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.

			if (CodeConstants.EC.equals(DeviceUtil.getDevice(request))) {
        		OrderUtil.setEcLoginInfo(kcpPayTransSVO);
            }else {
            	OrderUtil.setMcLoginInfo(kcpPayTransSVO);
            }
			//        OrderUtil.setTransParam(request, kcpPayTransSVO);//PG 에서 보낸 파라미터 세팅
			OrderUtil.setMerchantData(merchantData, kcpPayTransSVO);//PG에 보낸 고유 kth 파라미터 세팅

			/**
             * mc 쿠키 및 세션 삭제되는 오류로 인해 새로 세션 및 쿠키 생성. vo에 setCrstId 
             */
			kcpPayTransSVO.setCstId(checkLogin(kcpPayTransSVO));

            orderLog.info("{} kcpPayResultTrans kcpPayTransSVO = {} ",OrderUtil.getOrderLog(request), kcpPayTransSVO.toString());
			OrderMasterSVO rvo = orderPgTransService.kcpPayResultTrans(kcpPayTransSVO, checkLogin());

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
			mv.addObject("nextUrl","/custord/mc/orderComplete");
		}catch(RestException e) {
            orderLog.info("{} kcpPayResultTrans ERROR msg = {} = {} ",OrderUtil.getOrderLog(request), e.toString());
			mv.addObject("nextUrl","/custord/mc/orderError");
			mv.addObject("errorMsg", e.toString());
			mv.addObject("tmpOrdSeq", kcpPayTransSVO.getTmpOrdSeq());
		}
        return mv;
    }

    @ApiOperation(value = "상담상품 주문시 주문정보 생성 및 결제 처리", notes = "상담상품 주문시임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.")
    @RequestMapping(value = "/order/orderConsulting")
    @ApiResponses({@ApiResponse(code = 200, message = "상담상품 주문시 주문정보 생성 및 결제 처리")})
    public ModelAndView orderConsulting(HttpServletRequest request) throws ViewException {
		CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        orderLog.info("{} orderConsulting param = {} ",OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));
        mv.setViewName("mc/orderSheet/payReturnUrl");

		PayTransVO payTransVO = new PayTransVO();

		try {

            String merchantDataString = aes256Cipher.decrypt(StringUtils.defaultString(request.getParameter("merchantData")));
            Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(merchantDataString);
            LOG.info("merchantData : {}",merchantData);

            payTransVO.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_C);
            payTransVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.

            if (CodeConstants.EC.equals(DeviceUtil.getDevice(request))) {
        		OrderUtil.setEcLoginInfo(payTransVO);
            }else {
            	OrderUtil.setMcLoginInfo(payTransVO);
            }
            OrderUtil.setTransParam(request, payTransVO);//PG 에서 보낸 파라미터 세팅
            OrderUtil.setMerchantData(merchantData, payTransVO);//PG에 보낸 고유 kth 파라미터 세팅
            
            /**
             * mc 쿠키 및 세션 삭제되는 오류로 인해 새로 세션 및 쿠키 생성. vo에 setCrstId 
             */
            payTransVO.setCstId(checkLogin(payTransVO));

            orderLog.info("{} orderConsulting payTransVO = {} ",OrderUtil.getOrderLog(request), payTransVO.toString());
			OrderMasterSVO rvo = orderPgTransService.orderConsulting(payTransVO, checkLogin());
            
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
            mv.addObject("nextUrl","/custord/mc/orderComplete");
        }catch (RestException e){
            orderLog.info("{} orderConsulting ERROR msg = {} = {} ",OrderUtil.getOrderLog(request), e.toString());
			mv.addObject("nextUrl","/custord/mc/orderError");
			mv.addObject("errorMsg", e.toString());
			mv.addObject("tmpOrdSeq", payTransVO.getTmpOrdSeq());
        }
        return mv;
    }
    
    /**
     * 네이버 페이 인증결과 / 승인요청 페이지 
     * 
     * @param 
     * @return 
     * @exception
     */
    @ApiOperation(value = "네이버페이 결제시  주문정보 생성 및 결제 처리", notes = "네이버페이 결제시  임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.")
    @RequestMapping(value = "/order/naverPayResultTrans")
    @ApiResponses({@ApiResponse(code = 200, message = "네이버페이 결제시 주문정보 생성 및 결제 처리")})
    public ModelAndView naverPayResultTrans(HttpServletRequest request) throws ViewException {
		NaverPayTransSVO naverPayTransSVO = new NaverPayTransSVO();

		try {
			CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
			orderLog.info("{} naverPayResultTrans param = {} ",OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));

			String resultCode = StringUtils.defaultString(request.getParameter("resultCode"));
			String resultMessage = StringUtils.defaultString(request.getParameter("resultMessage"));

			String merchantDataString = aes256Cipher.decrypt(StringUtils.defaultString(request.getParameter("merchantData")));
			Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(merchantDataString);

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

				RedirectView rv = new RedirectView("/custord/mc/orderError");
				rv.addStaticAttribute("errorMsg", resultMessage);
				rv.addStaticAttribute("tmpOrdSeq", merchantData.get("tmpOrdSeq"));
				return new ModelAndView(rv);
            }

			String paymentId = StringUtils.defaultString(request.getParameter("paymentId"));

			if (StringUtil.isEmpty(paymentId)) {
				orderLog.error("naverPayResultTrans 네이버페이 인증완료 실패  paymentId null");

				RedirectView rv = new RedirectView("/custord/mc/orderError");
				rv.addStaticAttribute("errorMsg", "네이버페이 인증완료 실패");
				return new ModelAndView(rv);
			}

			naverPayTransSVO.setPaymentId(paymentId);
			naverPayTransSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.

			if (CodeConstants.EC.equals(DeviceUtil.getDevice(request))) {
        		OrderUtil.setEcLoginInfo(naverPayTransSVO);
            }else {
            	OrderUtil.setMcLoginInfo(naverPayTransSVO);
            }
			OrderUtil.setMerchantData(merchantData, naverPayTransSVO);//PG에 보낸 고유 kth 파라미터 세팅

			/**
             * mc 쿠키 및 세션 삭제되는 오류로 인해 새로 세션 및 쿠키 생성. vo에 setCrstId 
             */
			naverPayTransSVO.setCstId(checkLogin(naverPayTransSVO));

			OrderMasterSVO rvo = orderPgTransService.naverPayReturnTrans(naverPayTransSVO, checkLogin());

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
			mv.addObject("nextUrl","/custord/mc/orderComplete");
			mv.setViewName("mc/orderSheet/payReturnUrl");
			return mv;

        }catch(Exception e) {
			LOG.info("naverPayResultTrans ErrMsg:{}, request: {}", e.getMessage(), OrderUtil.getOrderLog(request));
            
            RedirectView rv = new RedirectView("/custord/mc/orderError");
			rv.addStaticAttribute("errorMsg", e.getMessage());
			rv.addStaticAttribute("tmpOrdSeq", naverPayTransSVO.getTmpOrdSeq());
            return new ModelAndView(rv);
		}
    }
    
    /**
     * 앱카드 인증결과 조회 및 승인요청 
     * 
     * @param 
     * @return 
     * @exception
     */
    @ApiOperation(value = "엡카드 결제 인증완료 및  승인 요청", notes = "엡카드 결제 인증완료 및  승인 요청")
    @RequestMapping(value = "/order/appCardPayApprovalReq")
    @ApiResponses({@ApiResponse(code = 200, message = "엡카드 결제시 주문정보 생성 및 결제 처리")})
    public ModelAndView appCardPayApprovalReq(AppCardPayTransSVO appCardPayTransSVO, HttpServletRequest request) throws ViewException {
		LOG.info(">>>>>>>>>>>>앱카드 인증결과 param:{}", appCardPayTransSVO.toString());
		try {
			CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
			//AppCardPayTransSVO appCardPayTransSVO = new AppCardPayTransSVO();
			LOG.info("{} 앱카드 인증결과 appCardPayApprovalReq param = {} ",OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));

			// MallReserved 조회 - 알파페이에서 사용한 방법으로 처리
			AlphaPayTransSVO alphaPaySVO = new AlphaPayTransSVO();
			alphaPaySVO.setTmpOrdSeq(appCardPayTransSVO.getTmpOrdSeq());
			AlphaPayTransRVO transRVO = orderPgTransService.getAlphaPayReqAuthInfo(alphaPaySVO);

			if (transRVO == null || StringUtil.isEmpty(transRVO.getWpayLinkCnn())) {
				RedirectView rv = new RedirectView("/custord/mc/orderError");
				rv.addStaticAttribute("errorMsg", "앱카드 결제 오류입니다.");
				rv.addStaticAttribute("tmpOrdSeq", request.getParameter("tmpOrdSeq"));
				return new ModelAndView(rv);
			}

			Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(transRVO.getWpayLinkCnn());
			LOG.info("merchantData : {}",merchantData);

			appCardPayTransSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
			OrderUtil.setMerchantData(merchantData, appCardPayTransSVO);//PG에 보낸 고유 kth 파라미터 세팅
			if (CodeConstants.EC.equals(DeviceUtil.getDevice(request))) {
        		OrderUtil.setEcLoginInfo(appCardPayTransSVO);
            }else {
            	OrderUtil.setMcLoginInfo(appCardPayTransSVO);
            }

			// 앱카드 결제 인증완료 API 호출 및  승인처리 (원클릭인경우에는 승인처리)
			OrderMasterSVO rvo = orderPgTransService.appCardPayReturnTrans(appCardPayTransSVO);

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
			mv.addObject("nextUrl","/custord/mc/orderComplete");
			mv.setViewName("mc/orderSheet/payReturnUrl");
			return mv;

		}catch(Exception e) {
			LOG.info("appCardPayApprovalReq ErrMsg:{}, request: {}", e.getMessage(), OrderUtil.getOrderLog(request));

			RedirectView rv = new RedirectView("/custord/mc/orderError");
			rv.addStaticAttribute("errorMsg", e.getMessage());
			return new ModelAndView(rv);
		}
    }


    /**
    * MC KICC 결제 후 승인요청
    */
    @ApiOperation(value = "KICC MC 결제시 주문정보 생성 및 결제 처리", notes = "KICC MC 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.")
    @RequestMapping(value = "/order/kiccPayReturnUrl/{payType}")
    @ApiResponses({@ApiResponse(code = 200, message = "KICC MC 결제시 주문정보 생성 및 결제 처리")})
    public ModelAndView kiccPayReturnUrl(HttpServletRequest request,
										 @PathVariable String payType,
										 @RequestParam(name = "tmpOrdSeq",required = false) String tmpOrdSeq,
										 @RequestParam(name = "orgOrderId",required = false) String orgOrderId) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), this.staticUrlManager, getMCBasicInfo());
        orderLog.info("{} kiccPay param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));
		KiccCertMcRVO kiccCertMcRVO = new KiccCertMcRVO();
		mv.setViewName("mc/orderSheet/payReturnUrl");

        try {
			orderLog.info("{} kiccPayReturnUrl param = {} ", OrderUtil.getOrderLog(request), OrderUtil.getParameterMapString(request));
			// payType 별 Parameter Mapping
			kiccCertMcRVO = this.orderPgTransService.getKiccMcCertRVO(request, payType);
			String resCd = StringUtils.isEmpty(kiccCertMcRVO.getSpResCd())? kiccCertMcRVO.getResCd() : kiccCertMcRVO.getSpResCd();
			String resMsg = StringUtils.isEmpty(kiccCertMcRVO.getSpResMsg())? kiccCertMcRVO.getResMsg() : kiccCertMcRVO.getSpResMsg();
			if(!"0000".equalsIgnoreCase(resCd)){
				// kicc 카카오페이 등은 [USER] 이런식 으로 코드를 Message 에 넣어서 반환 넣는다 제거 안하면 노출 안됨 2023-08-20
				resMsg = URLDecoder.decode(resMsg, String.valueOf(StandardCharsets.UTF_8));
				Integer start = resMsg.indexOf("[");
				Integer end = resMsg.indexOf("]");
				if(start>-1 && end>-1 )resMsg = resMsg.replace(resMsg.substring(start,end),"");
				resMsg = resMsg.replace("[","").replace("]","");
				mv.addObject("nextUrl", "/custord/mc/orderError");
				mv.addObject("errorMsg", resMsg);
				mv.addObject("tmpOrdSeq", tmpOrdSeq);
				return mv;
			}
			kiccCertMcRVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB));
           	OrderUtil.setMcLoginInfo(kiccCertMcRVO);
			if(KiccConstants.PAY_PG_KICC_VITUAL_TYPE.equals(payType)) {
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


            mv.addObject("ordId", rvo.getOrdId());
            mv.addObject("cstId", rvo.getCstId());
            mv.addObject("cstNm", rvo.getNonCstNm());
            mv.addObject("cstPhoneNo", rvo.getNonCstPhoneNo());
            mv.addObject("untPrdIds", this.orderPgTransService.getDspPrdtNm(rvo));
            mv.addObject("nextUrl", "/custord/mc/orderComplete");
        } catch (RestException e) {
            orderLog.info("{} kiccPayReturnUrl ERROR msg = {} = {} ", OrderUtil.getOrderLog(request), e.toString());
            mv.addObject("nextUrl", "/custord/mc/orderError");
            mv.addObject("errorMsg", e.toString());
            mv.addObject("tmpOrdSeq", tmpOrdSeq);
        } catch (UnsupportedEncodingException e) {
			orderLog.info("{} kiccPayReturnUrl ERROR msg = {} = {} ",OrderUtil.getOrderLog(request), e.toString());
			mv.addObject("nextUrl","/custord/mc/orderError");
			mv.addObject("errorMsg", "일시적 시스템 오류");
			mv.addObject("tmpOrdSeq", tmpOrdSeq);
		}

		return mv;
    }

	/**
	 * 토스페이 MC 승인페이지
	 */
    @ApiOperation(value = "토스 결제 승인 ", notes = "토스 결제시 임시 주문정보로 주문을 생성하고 결제 처리 진행합니다.")
	@RequestMapping(value = "/order/tossPayReturnUrl/{resultType}", method = RequestMethod.GET)
    @ApiResponses({@ApiResponse(code = 200, message = "토스 결제시 주문정보 생성 및 결제 처리")})
	public RestResponse<Map<String, Object>> tossPayMcReturnUrl(String paymentKey, String orderId, String message, Integer amount,
																@PathVariable String resultType, @RequestParam(name = "ordId",required = false) String ordId, @RequestParam(name = "tmpOrdSeq",required = false) String tmpOrdSeq) throws ViewException{


		CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
		orderLog.info("tossPayReturnUrl paymentKey = {} / orderId : {} / amount : {} / ordId : {}", paymentKey, orderId, amount, ordId);
		mv.setViewName("mc/orderSheet/payReturnUrl");
		TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO = new TossPayPaymentsApprovalSVO();
		try {
			if(!"success".equals(resultType)){
				orderLog.info("tossPayReturnUrl ERROR msg = {} ", message);
//				if(StringUtils.isEmpty(tmpOrdSeq))tmpOrdSeq = this.orderPgTransService.getTempOrderId(StringUtils.isEmpty(ordId)?orderId:ordId);
				Map<String, Object> errorMap = new HashMap<String, Object>();
				errorMap.put("errorMsg", message);
				errorMap.put("tmpOrdSeq", tmpOrdSeq);
				errorMap.put("redirect", "/custord/mc/orderError");
				return new RestResponse<>(errorMap, HttpStatus.OK, messageSource);

//				RedirectView rv = new RedirectView("/custord/mc/orderError");
//				rv.addStaticAttribute("errorMsg", message);
//				rv.addStaticAttribute("tmpOrdSeq",tmpOrdSeq);

			}

			tossPayPaymentsApprovalSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
			tossPayPaymentsApprovalSVO.setPaymentKey(paymentKey);
			tossPayPaymentsApprovalSVO.setOrderId(orderId);
			tossPayPaymentsApprovalSVO.setAmount(amount);
			tossPayPaymentsApprovalSVO.setOrdId(ordId);
			String[] orderIds = orderId.split("-");
			if(orderIds.length==2){
				tossPayPaymentsApprovalSVO.setOrdId(orderIds[0]);
				tossPayPaymentsApprovalSVO.setPayId(orderIds[1]);
			}
			OrderUtil.setMcLoginInfo(tossPayPaymentsApprovalSVO);

			orderLog.info("tossPayPaymentsApprovalSVO = {} ", tossPayPaymentsApprovalSVO.toString());
			OrderMasterSVO rvo = this.orderPgTransService.tossPayResultTrans(tossPayPaymentsApprovalSVO);

			mv.addObject("ordId",rvo.getOrdId());
			mv.addObject("cstId",rvo.getCstId());
			mv.addObject("cstNm",rvo.getNonCstNm());
			mv.addObject("cstPhoneNo",rvo.getNonCstPhoneNo());
			mv.addObject("untPrdIds", this.orderPgTransService.getDspPrdtNm(rvo));
			mv.addObject("nextUrl","/custord/mc/orderComplete");
		} catch (RestException e) {
			orderLog.info("tossPayReturnUrl ERROR msg = {} ", e.toString());
			mv.addObject("nextUrl","/custord/mc/orderError");
			mv.addObject("errorMsg", e.toString());
			mv.addObject("tmpOrdSeq", tmpOrdSeq);
		}
		return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
	}


}
