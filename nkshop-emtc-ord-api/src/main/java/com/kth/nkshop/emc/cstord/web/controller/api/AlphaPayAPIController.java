package com.kth.nkshop.emc.cstord.web.controller.api;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emtc.domain.alphaPay.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.kth.nkshop.emc.common.controller.DefaultWebAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonConstants;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.cstord.web.service.AlphaPayService;
import com.kth.nkshop.emc.cstord.web.service.OrderSheetService;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetProductRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliveryGiftPrdSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliveryPrdSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoSVO;
import org.springframework.web.servlet.ModelAndView;

/**
 * 주문페이지에서 사용하는 알파페이
 *
 * @author mih
 * @since 2022. 4. 7.
 * @version 1.0.0
 * @see
 *
 * <pre>
 * << 개정이력(Modification information) >>
 *
 * 수정일                          수정자               수정내용
 * ------------- --------- ------------
 * 2022. 4. 7.      mih    최초작성
 * </pre>
 */
@RestController("OrdAlphaPayAPIController")
@RequestMapping(value = "/web/api/alphaPay")
public class AlphaPayAPIController extends DefaultWebAPIController {
//    private static final Logger LOG = LoggerFactory.getLogger(AlphaPayAPIController.class);
//
//    /* Alpha Pay */
//    @Value("${alphapay.mid}")
//    private String alphaPayMid;
//
//    @Autowired
//    private AlphaPayService alphaPayService;
//
//    @Autowired
//    private OrderSheetService orderSheetService;
//
//
//    /**
//     * 주문서페이지에서 알파페이 결제정보 리스트 조회
//     *
//     * @param
//     * @return
//     * @exception
//     */
//    @RequestMapping(value = "/getAlphaPayList")
//    @ResponseBody
//    public OrderAlphaPayPayInfosRVO getAlphaPayList(@Valid @RequestBody OrderAlphaPayPayInfosSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
//        return alphaPayService.getAlphaPayList(svo);
//    }
//
//    /**
//     * 상품상세에서 퀵 결제시 주문 정보 조회
//     *
//     * @param
//     * @return
//     * @exception
//     */
//    @RequestMapping(value = "/quickPayInfo")
//    @ResponseBody
//    public TempOrderSaveSVO quickPayInfo(@Valid @RequestBody OrderSheetSVO orderSheetSVO, HttpServletRequest request, BindingResult bindingResult) throws RestException {
//        checkValidation(bindingResult);
//
//        boolean checkLogin = checkLogin();
//
//        //KSHOPSR-1227 EC, MC 인지 파악후 그에 맞는 ordMdaTpCd 셋팅
//        String isEc = DeviceUtil.getDevice(request);
//        String acpWapTpCd = "03";
//        if (CodeConstants.EC.equals(isEc)) {
//            OrderUtil.setEcLoginInfo(orderSheetSVO);
//            acpWapTpCd = "04";
//        } else {
//            OrderUtil.setMcLoginInfo(orderSheetSVO);
//        }
//
//        OrderUtil.setLoginInfo(orderSheetSVO);
//        orderSheetSVO.setAcpWapTpCd(acpWapTpCd);
//
//        if(!checkLogin){
//            // 미로그인 상태인경우 퀵결제 가능여부 false로 처리
//            TempOrderSaveSVO rvo = new TempOrderSaveSVO();
//            QuickAlphaPayInfoRVO payrvo = new QuickAlphaPayInfoRVO();
//            payrvo.setQuickPayPssYn(false);
//            rvo.setAlphaPayInfo(payrvo);
//
//            return rvo;
//        }
//        orderSheetSVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());
//
//        TempOrderSaveSVO tmpSvo = alphaPayService.getQuickPayInfo(orderSheetSVO, checkLogin);
//
//        return tmpSvo;
//    }
//
//    /* BrandPay */
//    /**
//     * 미동의 약관 조회
//     */
//    @RequestMapping(value = "/terms")
//    @ResponseBody
//    public List<AlphaPayTermsRVO> terms(@RequestBody AlphaPayTermsSVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.terms(svo);
//    }
//
//    /**
//     * 약관 동의
//     */
//    @RequestMapping(value = "/terms/agree")
//    @ResponseBody
//    public AlphaPayAgreeRVO agree(@RequestBody AlphaPayAgreeSVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.agree(svo);
//    }
//
//
//    /**
//     * 브랜드페이 회원가입
//     */
//    @RequestMapping(value = "/customers/join")
//    @ResponseBody
//    public AlphaPayCstCtlVO customerJoin(@RequestBody AlphaPayCstCtlVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.customerJoin(svo);
//    }
//
//    /**
//     * AccessToken 발급
//     */
//    @RequestMapping(value = "/authorizations/accessToken", method = RequestMethod.GET)
//    @ResponseBody
//    public AlphaPayAccessTokenRVO accessToken(AlphaPayAccessTokenSVO svo) throws RestException {
//        return alphaPayService.accessToken(svo);
//    }
//
//    /**
//     * AccessToken을 이용한 결제 수단 조회
//     */
//    /*@RequestMapping(value = "/payments/methods/accessToken")
//    @ResponseBody
//    public AlphaPayMethodRVO methodsAccessToken(@RequestBody AlphaPayCommonSVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.methodsAccessToken(svo);
//    }*/
//
//    /**
//     * SecretKey를 이용한 결제 수단 조회
//     */
//    @RequestMapping(value = "/payments/methods/secretKey")
//    @ResponseBody
//    public AlphaPayMethodRVO methodsSecretKey(@RequestBody AlphaPayCommonSVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.methodsSecretKey(svo);
//    }
//
//    /**
//     * 대표 결제수단 저장
//     */
//    @RequestMapping(value = "/mns/save")
//    @ResponseBody
//    public AlphaPayMnsCtlVO mnsSave(@RequestBody AlphaPayMnsCtlVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.mnsSave(svo);
//    }
//
//    /**
//     * 대표 결제수단 조회
//     */
//    @RequestMapping(value = "/mns")
//    @ResponseBody
//    public AlphaPayMnsCtlVO mnsInfo(@RequestBody AlphaPayMnsCtlVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.mnsInfo(svo);
//    }
//
//    /**
//     * 원터치 결제 사용 여부 변경
//     */
//    @RequestMapping(value = "/toggleOneTouchPay")
//    @ResponseBody
//    public AlphaPayCstCtlVO toggleOneTouchPay(@RequestBody AlphaPayCstCtlVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.toggleOneTouchPay(svo);
//    }
//
//    /**
//     * 생체인증 사용 여부 변경
//     */
//    @RequestMapping(value = "/bioCrtfUseYn")
//    @ResponseBody
//    public AlphaPayCstCtlVO bioCrtfUseYn(@RequestBody AlphaPayCstCtlVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.bioCrtfUseYn(svo);
//    }
//
//    /**
//     * 카드 결제 수단 삭제
//     */
//    @RequestMapping(value = "/payments/methods/card/remove")
//    @ResponseBody
//    public AlphaPayCardRVO cardRemove(@RequestBody AlphaPayCommonSVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.cardRemove(svo);
//    }
//
//    /**
//     * 계좌 결제 수단 삭제
//     */
//    @RequestMapping(value = "/payments/methods/account/remove")
//    @ResponseBody
//    public AlphaPayBankAccountRVO accountRemove(@RequestBody AlphaPayCommonSVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.accountRemove(svo);
//    }
//
//    /**
//     * 자동 결제 실행
//     */
//    /*@RequestMapping(value = "/payments/auto")
//    @ResponseBody
//    public AlphaPayPaymentRVO paymentAuto(@RequestBody AlphaPayAutoPaymentSVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.paymentAuto(svo);
//    }*/
//
//    /**
//     * 결제 취소
//     */
//    /*@RequestMapping(value = "/payments/cancel")
//    @ResponseBody
//    public AlphaPayPaymentRVO paymentCancel(@RequestBody AlphaPayCancleSVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.paymentCancel(svo);
//    }*/
//
//    /**
//     * 회원 탈퇴 처리
//     */
//    @RequestMapping(value = "/customers/remove")
//    @ResponseBody
//    public AlphaPayWithdrawRVO customerRemove(@RequestBody AlphaPayCommonSVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.customerRemove(svo);
//    }
//
//    /**
//     * 카드 혜택 조회
//     */
//    @RequestMapping(value = "/promotions/card")
//    @ResponseBody
//    public AlphaPayCardPromotionRVO promotionCards(@RequestBody AlphaPayCommonSVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.promotionCards(svo);
//    }
//
//    /**
//     * 현금영수증 발급 설정
//     */
//    @RequestMapping(value = "/saveCashReceipt")
//    @ResponseBody
//    public AlphaPayCstCtlVO saveCashReceipt(@RequestBody AlphaPayCstCtlVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.saveCashReceipt(svo);
//    }
//
//    /**
//     * 알파페이 키 조회
//     */
//    @RequestMapping(value = "/getAlphaPayKey")
//    @ResponseBody
//    public AlphaPayGetKeyRVO getAlphaPayKey(@RequestBody AlphaPayGetKeySVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.getAlphaPayKey(svo);
//    }
//
//    /**
//     * 기존 알파페이 가입자 조회
//     */
//    @RequestMapping(value = "/getAlphaPayCtl")
//    @ResponseBody
//    public AlphaPayCustomerInfoRVO getAlphaPayCtl(@RequestBody AlphaPaySchMemSVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.getAlphaPayCtl(svo);
//    }
//
//    /**
//     * 브랜드페이 회원 조회
//     */
//    @RequestMapping(value = "/getBrandPayCtl")
//    @ResponseBody
//    public AlphaPayCstCtlVO getBrandPayCtl(@RequestBody AlphaPayCstCtlVO svo, HttpServletRequest request) throws RestException {
//        return alphaPayService.getBrandPayCtl(svo);
//    }
//
//    /**
//     * 중복거래체크
//     *
//     * @param request
//     * @return
//     */
//    @RequestMapping(value="/dupOrderChk")
//    @ResponseBody
//    public Map<String, String> dupOrderChk(HttpServletRequest request, @RequestBody Map<String, String> svo) throws RestException, ViewException {
//        Map<String, String> result = new HashMap<>();
//        String orderId = svo.get("orderId");
//        String dupYn = alphaPayService.dupOrderChk(orderId);
//        result.put("dupYn", dupYn);
//
//        return result;
//    }
}
