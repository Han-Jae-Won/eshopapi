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

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URLEncoder;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import static com.kth.nkshop.emc.common.util.CodeConstants.HEADER_CURRENT_CHANNEL;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.alphaPay.*;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointRVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.mask.MaskResponse;
import com.kth.nkshop.emc.cstord.web.service.CustOrdDefaultService;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.MypageAlphaPayService;
import com.kth.nkshop.emc.cstord.web.service.MypageService;
import com.kth.nkshop.emc.cstord.web.service.PromotionService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerKtGrp3rdInfAgRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerLoginNoSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerPasswordSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerUseLmtSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliverySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.OrderCountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.OrderCountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.ProvidePointNewSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponApplyNmRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponApplyNmSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerInfoUpdateSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostSiGuGunListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostSiGuGunListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseInfoSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideMultiCouponSVO;

import io.swagger.annotations.ApiOperation;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.02.08    yhmoon76        최초작성
 *      </pre>
 * @since 2019.02.08
 */
@RestController("CstMypageAPIController")
@RequestMapping(value = "/web/api/mypage")
@Api(value = "web/api/mypage", description = "마이페이지")
public class MypageAPIController extends DefaultAPIController {
	/* Api 호출 URL */
	@Value("${alphapay.api.url}")
	private String alphapayApiUrl;

    @Autowired
    private MypageService mypageService;

    @Autowired
    PromotionService promotionService;

    @Autowired
    CustomerService customerService;

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private MypageAlphaPayService mypageAlphaPayService;

    @Autowired
    private CustOrdDefaultService custOrdDefaultService;

    /* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;

    @Value("${file.download.path}")
    private String filePath;

    private static final Logger LOG = LoggerFactory.getLogger(MypageAPIController.class);

    @ApiOperation(value = "E쿠폰현황 목록 조회", notes = "E쿠폰현황 목록을 조회합니다.", response = ECouponStatusListRVO[].class)
    @RequestMapping(value = "/getECouponStsList")
    @ApiResponses({
            @ApiResponse(code = 200, message = "E쿠폰현황 목록 조회", response = ECouponStatusListRVO[].class)
    })
    @ResponseBody
    public List<ECouponStatusListRVO> getECouponStsList(@Valid @RequestBody ECouponStatusListSVO eCouponStatusListSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        List<ECouponStatusListRVO> eCouponStatusListRVO = mypageService.getECouponStsList(eCouponStatusListSVO);
        return eCouponStatusListRVO;
    }

    /**
     * E쿠폰 재전송
     * @param resendECouponSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "E쿠폰 재전송", notes = "E쿠폰을 재전송합니다.", response = ResendECouponRVO.class)
    @RequestMapping(value = "/resendECoupon")
    @ApiResponses({
            @ApiResponse(code = 200, message = "E쿠폰 재전송", response = ResendECouponRVO.class)
    })
    @ResponseBody
    public ResendECouponRVO resendECoupon(@Valid @RequestBody ResendECouponSVO resendECouponSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        ResendECouponRVO resendECouponRVO = mypageService.resendECoupon(resendECouponSVO);
        return resendECouponRVO;
    }

    /*기존 사용자 정보로 주문한 이력 있는지 체크*/
    @ApiOperation(value = "회원 수정", notes = "회원 수정를 변경합니다.")
    @RequestMapping(value = "/updateCustInfo", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원 수정")
    })
    @ResponseBody
    public Boolean updateCustInfo(@Valid @RequestBody CustomerInfoUpdateSVO customerInfoUpdateSVO) throws RestException{
        LOG.debug("MypageAPIController updateCustInfo customerInfoUpdateSVO : {}" , customerInfoUpdateSVO);
    	// KSHOPSR-7674 [보안성검토] 이전 패스워드 재사용 - 파라미터 고객ID가 아닌 세션의 고객ID사용으로 변경
    	customerInfoUpdateSVO.setCstId(SessionUtil.getCstId());
    	return mypageService.updateCustInfo(customerInfoUpdateSVO);
    }

    @ApiOperation(value = "이용권 사용", notes = "이용권을 사용합니다.", response = Boolean.class)
    @RequestMapping(value = "/useVoucher", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "이용권 사용 여부", response = Boolean.class)
    })
    @ResponseBody
    public Boolean useVoucher(@Valid @RequestBody VoucherUseInfoSVO voucherUseInfoSVO, HttpServletRequest request) throws RestException{

        CustomerUseLmtSVO svo = new CustomerUseLmtSVO();
        /*String clientIp = request.getHeader("ns-client-ip");
        if (!org.springframework.util.StringUtils.hasText(clientIp)) {
            clientIp = request.getHeader("x-forwarded-for");
        }
        if (!org.springframework.util.StringUtils.hasText(clientIp)) {
            clientIp = request.getRemoteAddr();
        }*/
        String clientIp = DeviceUtil.getClntIp(request);
        svo.setUseLmtId(clientIp);
        svo.setUseLmtTpCd("01");
        customerService.searchCustomerUseLmt(svo);

    	if(voucherUseInfoSVO.getCstId() == null ||voucherUseInfoSVO.getCstId().equals("")) {
    		voucherUseInfoSVO.setCstId(SessionUtil.getCstId());
    		voucherUseInfoSVO.setEmYn(SessionUtil.getEmYn());
    	}

    	if ("EC".equals(DeviceUtil.getDevice(request))) {
    		CommonUtil.setEcSystemId(voucherUseInfoSVO);
        }else {
        	CommonUtil.setMcSystemId(voucherUseInfoSVO);
        }

        return mypageService.useVoucher(voucherUseInfoSVO);
    }

    /**
     * 안심택배함 팝업 시/군/구 목록 조회
     * @param safePostSiGuGunListSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "안심택배함 팝업 시/군/구 목록 조회", notes = "안심택배함 팝업 시/군/구 목록을 조회합니다.", response = SafePostSiGuGunListRVO[].class)
    @RequestMapping(value = "/getSafePostSiGuGunList")
    @ApiResponses({
            @ApiResponse(code = 200, message = "안심택배함 팝업 시/군/구 목록 조회", response = SafePostSiGuGunListRVO[].class)
    })
    @ResponseBody
    public List<SafePostSiGuGunListRVO> getSafePostSiGuGunList(@Valid @RequestBody SafePostSiGuGunListSVO safePostSiGuGunListSVO) throws RestException {
        List<SafePostSiGuGunListRVO> siGuGunList = mypageService.getSafePostSiGuGunList(safePostSiGuGunListSVO); //안심택배함 팝업 시/군/구 목록 조회
        return siGuGunList;
    }

    /**
     * 주문배송정보 변경
     * @param changeDeliverySVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "주문배송정보 변경", notes = "주문배송정보를 변경합니다.")
    @RequestMapping(value = "/changeOrderDeliveryInfo")
    @ApiResponses({
            @ApiResponse(code = 200, message = "주문배송정보 변경")
    })
    @ResponseBody
    public Map<String, Object> changeOrderDeliveryInfo(@Valid @RequestBody ChangeDeliverySVO changeDeliverySVO) throws RestException {
        return mypageService.changeOrderDeliveryInfo(changeDeliverySVO); //주문배송정보 변경
    }

    /**
     * 쿠폰 적용 대상 가져오기
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원 쿠폰 적용대상 조회", notes = "회원 쿠폰 적용대상 조회합니다.", response = CouponApplyNmRVO[].class)
    @RequestMapping(value = "/getCouponApplyName")
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원 쿠폰목록 조회", response = CouponApplyNmRVO[].class)
    })
    @ResponseBody
    public List<CouponApplyNmRVO> getCouponApplyName(@Valid @RequestBody CouponApplyNmSVO svo) throws RestException {
        return mypageService.getCouponApplyName(svo); //주문배송정보 변경
    }

    /**
     * 쿠폰 한번에 다운받기
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "리스트 쿠폰발급", notes = "리스트 쿠폰을 발급한다.", response =Boolean.class)
    @RequestMapping(value = "/provideCouponList")
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    @ResponseBody
    public Boolean provideCouponList(@Valid @RequestBody List<ProvideCouponSVO> svo) throws RestException {
        return mypageService.provideCouponList(svo); //주문배송정보 변경
    }

    /**
     * 쿠폰 발급<br>
     * FIXME 이 메서드는 전시가 아니라 회원/주문에 있어야 하지 않나 싶은데, 일단 교차 도메인 오류를 피하기 위해 여기에 둠.
     *
     * @param svo
     * @return
     * @throws RestException
     * @author removealot
     * @since 2019. 4. 10.
     */
    @ApiOperation(value = "쿠폰발급", notes = "쿠폰을 발급한다.")
//  @RequestMapping(value = "/promotion/auth/provideCoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @RequestMapping(value = "/promotion/provideCoupon", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록")
    })
    @ResponseBody
    public RestResponse<?> provideCoupon(@RequestBody ProvideCouponSVO svo) throws RestException {
        RestResponse<?> restResp = promotionService.provideCoupon(svo);
        return restResp;
    }

    /**
     * 고객등급 쿠폰 자동 다운로드
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "고객등급 쿠폰 자동 다운로드", notes = "고객등급 쿠폰 자동 다운로드한다.")
    @RequestMapping(value = "/promotion/provideGradeCoupon", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록")
    })
    @ResponseBody
    public RestResponse<?> provideGradeCoupon(@RequestBody ProvideCouponSVO svo) throws RestException {
        RestResponse<?> restResp = promotionService.provideGradeCoupon(svo);
        return restResp;
    }

    /**
     * KSHOPSR-7349 상품평 등록 관련 프로모션 목록 조회<br>
     *
     * @param svo
     * @return
     * @throws RestException
     * @author YSA
     * @since 2022. 10. 27.
     */
    @ApiOperation(value = "상품평 등록 관련 프로모션 목록 조회", notes = "상품평 등록 관련 프로모션 목록 조회")
    @RequestMapping(value = "/promotion/getGdasOngoingPromotionList", method = RequestMethod.POST)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
    @ResponseBody
    public RestResponse<?> getGdasOngoingPromotionList (@RequestBody EventValidationSVO svo, HttpServletRequest request, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException {

        svo.setIntgEventId(" ");	// ordApi로 넘겨줄때 빈값이면 문제됨
        svo.setDeviceType(DeviceUtil.getDeviceDetail(request));
        svo.setAppKind(DeviceUtil.getAppKind(request));
        svo.setServiceChannel(channel);
        RestResponse<?> restResp = mypageService.getGdasOngoingPromotionList(svo);
        return restResp;
    }
    /**
     * KSHOPSR-7349 상품평 등록 관련 프로모션 목록 조회<br>
     *
     * @param svo
     * @return
     * @throws RestException
     * @author KMK
     * @since 2022. 11. 14.
     */
    @ApiOperation(value = "상품평 등록 관련 프로모션 목록 조회", notes = "상품평 등록 관련 프로모션 목록 조회")
    @RequestMapping(value = "/promotion/getGdasPromotionPntList", method = RequestMethod.POST)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
    @ResponseBody
    public RestResponse<?> getGdasPromotionPntList (@RequestBody EventValidationSVO svo, HttpServletRequest request, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException {

        svo.setIntgEventId(" ");	// ordApi로 넘겨줄때 빈값이면 문제됨
        svo.setDeviceType(DeviceUtil.getDeviceDetail(request));
        svo.setServiceChannel(channel);
        svo.setAppKind(DeviceUtil.getAppKind(request));
        svo.setDeviceType(DeviceUtil.getDeviceDetail(request));
        RestResponse<?> restResp = mypageService.getGdasPromotionPntList(svo);
        return restResp;
    }

    /*회원정보 휴대폰번호 수정 */
    @ApiOperation(value = "회원 휴대폰번호 수정", notes = "회원 휴대폰번호를 변경합니다.")
    @RequestMapping(value = "/updateCustMblTelno", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원 휴대폰번호 수정")
    })
    @ResponseBody
    public RestResponse<?> updateCustMblTelno(@Valid @RequestBody CustomerInfoUpdateSVO customerInfoUpdateSVO) throws RestException{
        CustomerRVO custRVO = customerService.searchCustomerByCstId(SessionUtil.getCstId());

        // 회원정보 휴대폰번호 수정할 때 TOBE에서는 본인인증 이미 한 상태여서 인증 요청한 핸드폰 및 인증 문자 check를 할 필요 없다.
        if("ModifyCustInfo".equals(customerInfoUpdateSVO.getViewNm())){
            return mypageService.updateCustMblTelno(customerInfoUpdateSVO, custRVO);
        }

        if(SessionUtil.getCheckSmsAuth(customerInfoUpdateSVO.getCngMblTelno(), customerInfoUpdateSVO.getTxtAuthNum())) {
            return mypageService.updateCustMblTelno(customerInfoUpdateSVO, custRVO);
        } else {
            throw new RestException(HttpStatus.BAD_REQUEST, "입력하신 인증번호가 일치하지 않습니다. 확인 후 다시 입력해 주세요.");
        }
    }

    /* SMS 수신동의 수정 */
    @ApiOperation(value = "SMS 수신동의 변경", notes = "회원 수정를 변경합니다.")
    @RequestMapping(value = "/updateSmsReceive", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "SMS 수신동의 변경")
    })
    @ResponseBody
    public Boolean updateSmsReceive(@Valid @RequestBody CustomerInfoUpdateSVO customerInfoUpdateSVO) throws RestException{
        return mypageService.updateSmsReceive(customerInfoUpdateSVO);
    }

    /**
     * 복수 쿠폰 지급 API
     * @author Andrew Kim
     * @since 2021.06.24
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "복수쿠폰 발급", notes = "복수 쿠폰을 발급한다.")
    @RequestMapping(value = "/promotion/provideCoupons")
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과 목록")
    })
    @ResponseBody
    public RestResponse<?> provideCoupons(@RequestBody ProvideMultiCouponSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        RestResponse<?> restResp = new RestResponse<>();
        String cstId = SessionUtil.getCstId();
        LOG.info(">>>>>>>>>>>>>>>>cstId:{}", cstId);

        if(StringUtils.isBlank(cstId)) {
            restResp.setResultCode("201");
            restResp.setResultMessage("로그인 후 이용해 주세요");
            return restResp;
        }

        svo.setIseCstId(SessionUtil.getCstId());
        restResp = promotionService.provideCoupons(svo);
        return restResp;
    }

    /**
     * 고객 결제 건수 조회
     * @author Andrew Kim
     * @since 2021. 06. 15
     * @param orderCountSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "고객 결제 건수 조회", notes = "고객 결제 건수를 조회합니다.")
    @RequestMapping(value = "/getOrderCount")
    @ApiResponses({
            @ApiResponse(code = 200, message = "고객 결제 건수 조회")
    })
    @ResponseBody
    public OrderCountRVO getOrderCount(@Valid @RequestBody OrderCountSVO orderCountSVO) throws RestException {
        OrderCountRVO restResp = mypageService.getOrderCount(orderCountSVO);

        return restResp;
    }

    @ApiOperation(value = "적립금지급", notes = "적립금을 지급한다.")
    @RequestMapping(value = "/providePoint", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록")
    })
    @ResponseBody
    public RestResponse<?> providePoint(@Valid @RequestBody ProvidePointNewSVO svo) throws RestException {
        RestResponse<?> restResp = promotionService.providePoint(svo);
        return restResp;
    }

    @ApiOperation(value = "회원 사용가능 적립금 조회", notes = "회원의 사용가능 정보를 조회합니다.")
    @RequestMapping(value = "/getUsePssPnAmt", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "적립금 합계 조회")
    })
    @ResponseBody
    public RestResponse<?> getUsePssPnAmt(@Valid @RequestBody SavePointSummarySVO svo) throws RestException {
        RestResponse<?> restResp = mypageService.getUsePssPnAmt(svo);
        return restResp;
    }


    @ApiOperation(value = "쿠폰 및 적립금 자동 발급", notes = "쿠폰 및 적립금 자동 발급")
    @RequestMapping(value = "/provideGdasPoint", method = RequestMethod.POST)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
    @ResponseBody
    public RestResponse<?> provideGdasPoint(@Valid @RequestBody SavePointInfoSVO svo, HttpServletRequest request, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException {
        RestResponse<?> restResp = new RestResponse<>();
        EventValidationSVO eventData = new EventValidationSVO();

        svo.setCstId(SessionUtil.getCstId());
        // 일단 적립여부 체크
        if(mypageService.getGdasPointInfo(svo)) {
        	eventData.setIntgEventId(" ");	// ordApi로 넘겨줄때 빈값이면 문제됨
            eventData.setCstId(SessionUtil.getCstId());
            eventData.setEmYn(SessionUtil.getEmYn());
            eventData.setCstGdTpCd(SessionUtil.getCstGdTpCd());

            eventData.setOfrPrvsPntmTpCd("18");
            eventData.setOrdId(svo.getOrdId());
            eventData.setOrdSeq(svo.getOrdSeq());
            eventData.setPrdId(svo.getPrdId());
            eventData.setBhvrTpDtlCd("20"); // KSHOPSR-7670 상품평 리워드 지급은 등록된 상품평 데이터로 구분 처리
            eventData.setDeviceType(DeviceUtil.getDeviceDetail(request));
            eventData.setServiceChannel(channel);
            eventData.setAppKind(DeviceUtil.getAppKind(request));
            restResp = mypageService.provideReward(eventData);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }

        return restResp;
    }

    /**
     * NStation 연동 최대 적립금 조회
     * @param
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "NStation 연동 최대 적립금 조회", notes = "NStation 연동 최대 적립금 조회")
    @RequestMapping(value = "/getNStnMxRwd")
    @ApiResponses({
            @ApiResponse(code = 200, message = "NStation 연동 최대 적립금 조회")
    })
    @ResponseBody
    public CustomerRVO getNStnMxRwd(HttpServletRequest request) throws RestException {
        return mypageService.getNStnMxRwd(CommonUtil.nvl(SessionUtil.getCstId()));
    }

    /**
     * 알파페이 사용자 정보 조회
     * @param
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "알파페이 회원정보 확인", notes = "알파페이 회원정보 확인")
    @RequestMapping(value = "/pay/userInfo", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "알파페이 회원정보 확인 성공", response = AlphaPayCustomerInfoRVO.class)
    })
    @ResponseBody
    public AlphaPayCustomerInfoRVO searchPayUserInfo(@Valid @RequestBody AlphaPaySchMemSVO svo) throws RestException {
    	svo.setUserId(SessionUtil.getCstId());
    	AlphaPayCustomerInfoRVO restResp = mypageAlphaPayService.searchAlphaPayUserInfo(svo);
    	restResp.setAlphapayApiUrl(alphapayApiUrl);
        return restResp;
    }

    /**
     * 알파페이 퀵 결제 사용여부 저장
     * @param
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "알파페이 결제관리 수정", notes = "알파페이 결제관리 수정")
    @RequestMapping(value = "/pay/saveAlphaPayCtl", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "알파페이 결제관리 수정 성공")
    })
    @ResponseBody
    public RestResponse<?> saveAlphaPayCtl(@Valid @RequestBody AlphaPayCtlSVO svo) throws RestException {
    	svo.setCstId(SessionUtil.getCstId());
    	RestResponse<?> restResp = mypageAlphaPayService.saveAlphaPayCtl(svo);
        return restResp;
    }

    /**
     * 알파페이 결제정보 삭제
     * @param
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "알파페이 결제정보 삭제", notes = "알파페이 결제정보 삭제")
    @RequestMapping(value = "/pay/delPayInfo", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "알파페이 결제정보 삭제")})
    @ResponseBody
    public RestResponse<?> delPayInfo(@Valid @RequestBody AlphaPayCtlSVO svo) throws RestException {
    	svo.setCstId(SessionUtil.getCstId());
    	RestResponse<?> restResp = mypageAlphaPayService.delPayInfo(svo);
        return restResp;
    }

    /**
     * 알파페이 해지
     * @param
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "알파페이 회원 서비스 해지", notes = "알파페이 회원 서비스 해지")
    @RequestMapping(value = "/pay/withdrawal", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "알파페이 회원 서비스 해지")})
    @ResponseBody
    public RestResponse<?> withdrawal(@Valid @RequestBody AlphaPayCtlSVO svo) throws RestException {
    	svo.setCstId(SessionUtil.getCstId());
    	RestResponse<?> restResp = mypageAlphaPayService.withdrawal(svo);
        return restResp;
    }

    /**
     * 대표 결제수단 설정/해지
     * @param
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "알파페이 주 결제수단 설정", notes = "알파페이 주 결제수단 설정")
    @RequestMapping(value = "/pay/setReqPay", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "알파페이 주 결제수단 설정")})
    @ResponseBody
    public RestResponse<?> setReqPay(@Valid @RequestBody AlphaPayMajSVO svo) throws RestException {
    	svo.setCstId(SessionUtil.getCstId());
    	RestResponse<?> restResp = mypageAlphaPayService.setReqPay(svo);
        return restResp;
    }

    @ApiOperation(value = "툴팁 조회(방송중판매 상품 여부)", notes = "방송중 상품 조회")
    @RequestMapping(value = "/getOnAirToolTip")
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
    public RestResponse<String> getOnAirToolTip(@RequestParam(name = "dateValue") String dateValue, HttpServletRequest request) throws RestException {
    	String toolTip = "";
    	TvshoppingScheduleSVO svo = new TvshoppingScheduleSVO();
        svo.setSearchDate(dateValue);
        svo.setClientMediaType("MC");
        if(!StringUtil.isEmpty(SessionUtil.getCstId())) {
            svo.setCstId(SessionUtil.getCstId());
        }
        if(!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
            svo.setSessionCstClsfCd(SessionUtil.getCstClsfCd());
        } else {
            svo.setSessionCstClsfCd("001");
        }

        toolTip = mypageService.getOnAirToolTip(svo);

        return new RestResponse<String>(toolTip, "200", "SUCCESS");
    }

    @ApiOperation(value = "기프티쇼 업로드 샘플 엑셀 다운로드", notes = "기프티쇼 등록용 샘플 엑셀 파일을 다운로드합니다.", response = byte.class)
    @RequestMapping(value = "/excelDownload", method = RequestMethod.GET, produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> downloadGiftShowSampleExcel(HttpServletRequest request) throws UnsupportedEncodingException {
        String path = "/d2/emc/xlsx/";
        String fileName = "giftShowTemplate.xls";
        String realFileName = "기프티쇼_연락처등록_양식.xls";

        if (path.startsWith("/d2")) {
            path = path.substring(path.indexOf("/d2") + 3);
        }

        String fullPath = filePath + path;
        Path fileStorageLocation = Paths.get(fullPath).toAbsolutePath().normalize();
        Path resolvedPath = fileStorageLocation.resolve(fileName).normalize();

        if (!resolvedPath.toFile().isFile()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource;
        try {
            resource = new UrlResource(resolvedPath.toUri());
        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        }

        String userAgent = request.getHeader("User-Agent");
        if (userAgent != null && (userAgent.contains("MSIE") || userAgent.contains("Trident") || userAgent.contains("Chrome"))) {
            realFileName = URLEncoder.encode(realFileName, "UTF-8").replaceAll("\\+", "%20");
        } else {
            realFileName = new String(realFileName.getBytes("UTF-8"), "ISO-8859-1");
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + realFileName + "\"")
                .body(resource);
    }

    @ApiOperation(value = "/auth/modifyCustInfo", notes = "/auth/modifyCustInfo")
    @RequestMapping(value = "/auth/modifyCustInfo")
    @ApiResponses({@ApiResponse(code = 200, message = "결과")})
    @MaskResponse
    public RestResponse<?> modifyCustInfo(HttpServletRequest request,
                                          @RequestParam(value="chngPrvcyFlag",  required=false, defaultValue="N") String chngPrvcyFlag,
                                          @RequestParam(value="redirectUrl",  required=false, defaultValue="") String redirectUrl,
                                          CustomerPasswordSVO svo, CustomerLoginNoSVO customerLoginNoSVO) throws ViewException, IOException {
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager, custOrdDefaultService.getMCBasicInfo());
        String webId   = SessionUtil.getCstWebId();

        CustomerRVO rvo;

        boolean bSnsLogin   = ("Y".equals(SessionUtil.getSnsLoginYn())) ? true : false;


        LOG.info(">>>>> modifyCustOnfo bSnsLogin : "+ bSnsLogin);
        LOG.info(">>>>> modifyCustOnfo SessionUtil.getModifyCustYn() : "+ SessionUtil.getModifyCustYn());
        LOG.info(">>>>> modifyCustOnfo SessionUtil.getSnsLoginAuthYn() : "+ SessionUtil.getSnsLoginAuthYn());
        LOG.info(">>>>> modifyCustOnfo customerLoginNoSVO.getAttribute2() : "+ customerLoginNoSVO.getAttribute2());
        LOG.info(">>>>> modifyCustOnfo StringUtil.null2void(customerLoginNoSVO.getAttribute2()) : "+ StringUtil.null2void(customerLoginNoSVO.getAttribute2()));
        LOG.info(">>>>> modifyCustOnfo chngPrvcyFlag : "+ chngPrvcyFlag);

        try {
            if ("Y".equals(SessionUtil.getLoginNoYn()) && "Y".equals(StringUtil.null2void(customerLoginNoSVO.getAttribute2())) ) {
                CustomerSnsLinkRVO slrVO = new CustomerSnsLinkRVO();
                slrVO.setCstId(SessionUtil.getCstId());
                slrVO.setLoginNoYn("Y");
                rvo = customerService.searchCustomerByCstId(slrVO);
            }else {
                if (webId.equals(SessionUtil.getCstId())) {
                    rvo = customerService.searchCustomerByCstId(SessionUtil.getCstId());
                } else {
                    rvo = customerService.searchCustomer(webId);
                }
            }

            rvo.setMaskingRnmBscAddr(StringUtil.maskingBscAddr(rvo.getRnmBscAddr()));
            rvo.setMaskingRnmDtlAddr(StringUtil.maskingStr(rvo.getRnmDtlAddr()));

            // 모의 해킹 관련 START
            rvo.setPassword("");
            rvo.setBirDate(null);
            rvo.setCustEmail("");
            rvo.setPhoneNo("");
            rvo.setCustNm("");
            rvo.setCrtfTelNo("");
            rvo.setIpinCiNo("");
            rvo.setCngArTelno("");
            rvo.setCngTelofTelno("");
            rvo.setCngEchTelno("");
            rvo.setCngMblIfyTelno("");
            rvo.setCngMblTelofTelNo("");
            rvo.setCngMblEchTelNo("");
            rvo.setWebMmrId("");
            rvo.setCustId("");
            rvo.setDlgCstId("");
            rvo.setCustEngNm("");
            rvo.setCngTelno("");

            String isApp = DeviceUtil.isAPP(request);
            if(!"APP".equals(isApp)){
                rvo.setRnmBscAddr("");
                rvo.setRnmDtlAddr("");
                rvo.setCngNm(StringUtil.getMaskingCstNm(rvo.getCngNm()));
            }
            rvo.setLnmDtlAddr("");
            rvo.setLnmBscAddr("");
            rvo.setInputBscAddr("");
            rvo.setInputDtlAddr("");
            rvo.setWhlAddr("");
            // 모의 해킹 관련 END

            LOG.info(">>>>> modifyCustOnfo IpinCiNo = {}"+ rvo.getIpinCiNo());

        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }

//        if(!org.springframework.util.StringUtils.isEmpty(webId)){
//            mav.addObject("webId",          webId);
//        }

        //KSHOPSR-19077 - 회원정보수정 개인통관고유부호는 수동으로 마스킹 처리
        //ModelAndView 는 어노테이션이 적용되지 않는다고 함
        if(!StringUtils.isEmpty(rvo.getIndvIhrtCuclMark())) {
        	rvo.setIndvIhrtCuclMark(StringUtil.getMaskingIndvIhrtCuclMark(rvo.getIndvIhrtCuclMark()));
        }
        
        mav.addObject("custInfo",       rvo);

        return new RestResponse<>(mav,  HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "KT 그룹 제3자 정보 동의 상세 정보 조회", notes = "KT 그룹 제3자 정보 동의 상세 정보를 조회합니다.")
    @RequestMapping(value = "/auth/ktG3rdRvo")
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
    public RestResponse<?> ktG3rdRvo(HttpServletRequest request,
                                          @RequestParam(value="chngPrvcyFlag",  required=false, defaultValue="N") String chngPrvcyFlag,
                                          @RequestParam(value="redirectUrl",  required=false, defaultValue="") String redirectUrl,
                                          CustomerPasswordSVO svo, CustomerLoginNoSVO customerLoginNoSVO) throws ViewException, IOException {
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager, custOrdDefaultService.getMCBasicInfo());
        String webId   = SessionUtil.getCstWebId();

        CustomerRVO rvo;

        boolean bSnsLogin   = ("Y".equals(SessionUtil.getSnsLoginYn())) ? true : false;


        // KT 그룹 제3자 정보 동의 상세
        CustomerKtGrp3rdInfAgRVO ktG3rdRvo = null;

        LOG.info(">>>>> modifyCustOnfo bSnsLogin : "+ bSnsLogin);
        LOG.info(">>>>> modifyCustOnfo SessionUtil.getModifyCustYn() : "+ SessionUtil.getModifyCustYn());
        LOG.info(">>>>> modifyCustOnfo SessionUtil.getSnsLoginAuthYn() : "+ SessionUtil.getSnsLoginAuthYn());
        LOG.info(">>>>> modifyCustOnfo customerLoginNoSVO.getAttribute2() : "+ customerLoginNoSVO.getAttribute2());
        LOG.info(">>>>> modifyCustOnfo StringUtil.null2void(customerLoginNoSVO.getAttribute2()) : "+ StringUtil.null2void(customerLoginNoSVO.getAttribute2()));
        LOG.info(">>>>> modifyCustOnfo chngPrvcyFlag : "+ chngPrvcyFlag);

        try {
            if ("Y".equals(SessionUtil.getLoginNoYn()) && "Y".equals(StringUtil.null2void(customerLoginNoSVO.getAttribute2())) ) {
                CustomerSnsLinkRVO slrVO = new CustomerSnsLinkRVO();
                slrVO.setCstId(SessionUtil.getCstId());
                slrVO.setLoginNoYn("Y");
                rvo = customerService.searchCustomerByCstId(slrVO);
            }else {
                if (webId.equals(SessionUtil.getCstId())) {
                    rvo = customerService.searchCustomerByCstId(SessionUtil.getCstId());
                } else {
                    rvo = customerService.searchCustomer(webId);
                }
            }

            LOG.info(">>>>> modifyCustOnfo IpinCiNo = {}"+ rvo.getIpinCiNo());

            // KT 그룹 제3자 정보 동의 상세 정보 조회
            if(!org.springframework.util.StringUtils.isEmpty(rvo.getIpinCiNo())) {
                ktG3rdRvo  = customerService.searchKtGrp3rdInfAg(rvo.getIpinCiNo());
            }

            if(ktG3rdRvo != null && ktG3rdRvo.getCUST_AGRMENT_INFO() != null) {
                for(int i=0; i<ktG3rdRvo.getCUST_AGRMENT_INFO().size(); i++) {
                    LOG.info(">>>>> CustomerAgInfRVO getAGRMENT_YN = {}", ktG3rdRvo.getCUST_AGRMENT_INFO().get(i).getAGRMENT_YN());
                    LOG.info(">>>>> CustomerAgInfRVO getPRVDR_GRP_CHN_ID = {}", ktG3rdRvo.getCUST_AGRMENT_INFO().get(i).getPRVDR_GRP_CHN_ID());
                    LOG.info(">>>>> CustomerAgInfRVO getRCVR_GRP_CHN_ID = {}", ktG3rdRvo.getCUST_AGRMENT_INFO().get(i).getRCVR_GRP_CHN_ID());
                }
            }

        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }

        // KT 그룹 제3자 정보 동의 상세 정보 조회
        /* KSHOPSR-19077 ipinCi 정보 삭제  */
        ktG3rdRvo.setCUST_CI("");
        mav.addObject("ktG3rdRvo",        ktG3rdRvo);

        // KT 그룹 제3자 정보 - 원본 데이터
        mav.addObject("rcvrGrpKtAgrYnOri",        ktG3rdRvo != null ? ktG3rdRvo.getRcvrGrpKtAgrYn() : "");
        mav.addObject("rcvrGrpBcAgrYnOri",        ktG3rdRvo != null ? ktG3rdRvo.getRcvrGrpBcAgrYn () : "");
        mav.addObject("AD_RCV_AGRMENT_YNOri",        ktG3rdRvo != null ? ktG3rdRvo.getAD_RCV_AGRMENT_YN() : "");

        return new RestResponse<>(mav,  HttpStatus.OK, messageSource);
    }
}
