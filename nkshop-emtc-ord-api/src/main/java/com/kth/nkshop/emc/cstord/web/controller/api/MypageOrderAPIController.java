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

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import static com.kth.nkshop.emc.common.util.CodeConstants.HEADER_CURRENT_CHANNEL;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.MypageOrderService;
import com.kth.nkshop.emc.cstord.web.service.MypageService;
import com.kth.nkshop.emc.cstord.web.service.PresentOrderService;
import com.kth.nkshop.emtc.cstord.api.service.SimpleMypageService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.GuestOrderSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageFailSmsRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderCashReceiptSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypagePayChangeSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponStatusSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.OrderDetailResendECouponSVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderPrdSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageECouponDateSVO;

/**
 * [class 설명]
 *
 * @author choijinu
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.04.26    choijinu        최초작성
 *      </pre>
 * @since 2019.04.26
 */
@RestController("CstMypageOrderAPIController")
@RequestMapping(value = "/web/api/mypage/order")
@Api(value = "/api/mypage/order")
public class MypageOrderAPIController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(MypageOrderAPIController.class);
	
	/* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    private MypageOrderService mypageOrderService;
    
    @Autowired
    private CustomerService customerService;
    
    @Autowired
    private MypageService mypageService;

    @Autowired
    private PresentOrderService presentOrderService;
    
	@Autowired
	SimpleMypageService simpleMypageService;
	
    /**
     * 주문취소 처리
     * 
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "주문 취소 처리", notes = "주문 취소를 처리합니다", response = Boolean.class)
    @RequestMapping(value = "/setOrderCancel")
    @ApiResponses({@ApiResponse(code = 200, message = "주문 취소 처리 결과", response = Boolean.class)})
    @ResponseBody
    public Boolean setOrderCancel(@Valid @RequestBody MypageOrderClaimSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        //svo.setIpAddr(StringUtil.getMaskingIp());
        svo.setIpAddr(OrderUtil.getMaskingClientIp(request));
        // KSHOPSR-10983 인증 우회 취약점 개선 -- 로그인 한 고객ID와 파라미터로 받은 고객ID가 포함되어 있는지 확인
        boolean correctCst = false;
        boolean nonCst = false;
        if(StringUtil.isNotEmpty(SessionUtil.getNkrt()) && StringUtil.isNotEmpty(SessionUtil.getNkat()) && StringUtil.isNotEmpty(SessionUtil.getCstId())) {
	        List<CustomerRVO> listCustomer = customerService.searchDLGCustomerList(SessionUtil.getCstId());
	        if(listCustomer != null && listCustomer.size() > 0) {
	        	for(CustomerRVO cst : listCustomer) {
	        		if(cst.getCustId().equals(svo.getCstId())) {
	        			correctCst = true;
	        			break;
	        		}
	        	}
	        }
        } else {
//        	if(StringUtil.isNotEmpty(SessionUtil.getCstId()) && svo.getCstId().equals(SessionUtil.getCstId())) {
            if( (StringUtil.isNotEmpty(SessionUtil.getGuestCstId()) && svo.getCstId().equals(SessionUtil.getGuestCstId())) || (StringUtil.isNotEmpty(SessionUtil.getCstId()) && svo.getCstId().equals(SessionUtil.getCstId()))) {
        		correctCst = true;
                // 비회원인 경우에만 환불계좌 삭제 하도록 수정
                if( (StringUtil.isNotEmpty(SessionUtil.getGuestCstId()) && svo.getCstId().equals(SessionUtil.getGuestCstId())) ){
                    nonCst = true;
                }
        	}
        }
        
        if(!correctCst) {
        	throw new RestException("CI001", "로그인 정보와 일치하지 않습니다.");
        }
        
        if ("005".equals(svo.getMdaTpCd())) {
        	svo.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
        } else {
        	svo.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
        }
        
        // KSHOPSR-2205 선물하기 주문자 취소인경우 상태값 91 (api에서 선물주문인경우 해당 코드값 사용, 일반주문인경우 해당값 미사용)
        svo.setGfStsCd(CodeConstants.PRESENT_ORD_STS_CD_91);
        
        // KSHOPSR-19077 서버 마스킹 정책 적용(예금자명이 마스킹처리가 된경우 DB에 저장된값 조회)
        if (StringUtil.isNotEmpty(svo.getAcchNm()) && svo.getAcchNm().contains("*")) {
        	RefundAccountSVO rasvo = new RefundAccountSVO();
        	rasvo.setCstId(svo.getCstId());
        	rasvo.setAcnNo(svo.getEncodeAcnNo());
        	RefundAccountRVO rarvo = simpleMypageService.selectFindRefundAccount(rasvo);
        	
        	if (rarvo != null) {
        		svo.setAcchNm(rarvo.getAcchNm());
        	}
        }
        
        // 피싱건 처리 
        if (StringUtil.isNotEmpty(SessionUtil.getCstNm()) && StringUtil.isNotEmpty(svo.getAcchNm()) && !svo.getAcchNm().equals(SessionUtil.getCstNm())) { 
        	throw new RestException("AC001", "고객명과 예금주명이 일치하지 않아 환불처리가 어렵습니다.\n안전한 처리를 위해 고객센터(1899-2211)로 연락주세요.");
        }
        
        // 페이북 여부 확인 
        String payboocYn = CodeConstants.YN_N;
    	String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
    	if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
			payboocYn = CodeConstants.YN_Y;
		}
        svo.setPayboocYn(payboocYn);
        
        boolean result = mypageOrderService.setOrderCancel(svo);
        
        // KSHOPSR-11349 기존에 저장된 환불계좌 삭제
		if(nonCst) {
	        try {
	        	RefundAccountRemoveSVO removeSvo = new RefundAccountRemoveSVO();
				removeSvo.setCstId(svo.getCstId());
				mypageService.nonCstRemoveRefundAccount(removeSvo);
	        } catch(Exception e) {
	        	return result;
	        }
		}
		return result;
    }
    
    /**
     * 반품신청 처리
     * 
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "반품신청 처리", notes = "반품신청을 처리합니다.", response = Boolean.class)
    @RequestMapping(value = "/setOrderReturn")
    @ApiResponses({@ApiResponse(code = 200, message = "반품신청 처리 결과", response = Boolean.class)})
    @ResponseBody
    public Boolean setOrderReturn(@Valid @RequestBody MypageOrderClaimSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        //svo.setIpAddr(StringUtil.getMaskingIp());
        svo.setIpAddr(OrderUtil.getMaskingClientIp(request));
        // KSHOPSR-10983 인증 우회 취약점 개선 -- 로그인 한 고객ID와 파라미터로 받은 고객ID가 포함되어 있는지 확인
        boolean correctCst = false;
        if(StringUtil.isNotEmpty(SessionUtil.getCstId())) {
	        List<CustomerRVO> listCustomer = customerService.searchDLGCustomerList(SessionUtil.getCstId());
	        if(listCustomer != null && listCustomer.size() > 0) {
	        	for(CustomerRVO cst : listCustomer) {
	        		if(cst.getCustId().equals(svo.getCstId())) {
	        			correctCst = true;
	        			break;
	        		}
	        	}
	        }
        }
        
        if(!correctCst) {
        	throw new RestException("CI001", "로그인 정보와 일치하지 않습니다.");
        }
        
        if ("005".equals(svo.getMdaTpCd())) {
        	svo.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
        } else {
        	svo.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
        }
        
        // KSHOPSR-19077 서버 마스킹 정책 적용(예금자명이 마스킹처리가 된경우 DB에 저장된값 조회)
        if (StringUtil.isNotEmpty(svo.getAcchNm()) && svo.getAcchNm().contains("*")) {
        	RefundAccountSVO rasvo = new RefundAccountSVO();
        	rasvo.setCstId(svo.getCstId());
        	rasvo.setAcnNo(svo.getEncodeAcnNo());
        	RefundAccountRVO rarvo = simpleMypageService.selectFindRefundAccount(rasvo);
        	
        	if (rarvo != null) {
        		svo.setAcchNm(rarvo.getAcchNm());
        	}
        }
        
        // 피싱건 처리 
        if (StringUtil.isNotEmpty(SessionUtil.getCstNm()) && StringUtil.isNotEmpty(svo.getAcchNm()) && !svo.getAcchNm().equals(SessionUtil.getCstNm())) { 
        	throw new RestException("AC001", "고객명과 예금주명이 일치하지 않아 환불처리가 어렵습니다.\n안전한 처리를 위해 고객센터(1899-2211)로 연락주세요.");
        }
        return mypageOrderService.setOrderReturn(svo);
    }
    
    /**
     * 상담수정 처리
     * 
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "상담수정 처리", notes = "상담수정을 처리합니다")
    @RequestMapping(value = "/setCounselModify")
    @ApiResponses({@ApiResponse(code = 200, message = "상담수정 처리 결과")})
    @ResponseBody
    public Boolean setCounselModify(@Valid @RequestBody MypageOrderClaimSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        //svo.setIpAddr(StringUtil.getMaskingIp());
        svo.setIpAddr(OrderUtil.getMaskingClientIp(request));
        return mypageOrderService.setCounselModify(svo);
    }
    
    /**
     * 상담취소 처리
     * 
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "상담취소 처리", notes = "상담취소를 처리합니다.")
    @RequestMapping(value = "/setCounselCancel")
    @ApiResponses({@ApiResponse(code = 200, message = "상담취소 처리 결과")})
    @ResponseBody
    public Boolean setCounselCancel(@Valid @RequestBody MypageOrderClaimSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        //svo.setIpAddr(StringUtil.getMaskingIp());
        svo.setIpAddr(OrderUtil.getMaskingClientIp(request));
        if ("005".equals(svo.getMdaTpCd())) {
        	svo.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
        } else {
        	svo.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
        }
        return mypageOrderService.setCounselCancel(svo);
    }
    
    /**
     * E쿠폰 상태 조회
     * 
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "E쿠폰 상태 조회", notes = "E쿠폰 상태를 조회합니다.")
    @RequestMapping(value = "/getEcouponStatus")
    @ApiResponses({@ApiResponse(code = 200, message = "E쿠폰 상태 조회 결과")})
    @ResponseBody
    public RestResponse<?> getEcouponStatus(@Valid @RequestBody EcouponStatusSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        return mypageOrderService.getEcouponStatus(svo);
    }
    
    /**
     * e쿠폰 재전송
     * 
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "e쿠폰 재전송", notes = "e쿠폰 재전송 처리합니다")
    @RequestMapping(value = "/setOrderEcpnResend")
    @ApiResponses({@ApiResponse(code = 200, message = "e쿠폰 재전송 처리 결과")})
    @ResponseBody
    public RestResponse<ResendECouponRVO> setOrderEcpnResend(@Valid @RequestBody ResendECouponSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        return mypageOrderService.setOrderEcpnResend(svo);
    }

    /**
     * 상세주문내역 e쿠폰 재전송
     *
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "상세주문내역 e쿠폰 재전송", notes = "상세주문내역 e쿠폰 재전송을 처리합니다", response = ResendECouponRVO.class)
    @RequestMapping(value = "/setOrderDetailEcpnResend")
    @ApiResponses({@ApiResponse(code = 200, message = "재전송결과", response = ResendECouponRVO.class)})
    @ResponseBody
    public RestResponse<ResendECouponRVO> setOrderDetailEcpnResend(@Valid @RequestBody OrderDetailResendECouponSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        return mypageOrderService.setOrderDetailEcpnResend(svo);
    }
    
    /**
     * e쿠폰 반품신청 처리
     * 
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "e쿠폰 반품신청 처리", notes = "e쿠폰 반품신청을 처리합니다")
    @RequestMapping(value = "/setOrderEcpnReturn")
    @ApiResponses({@ApiResponse(code = 200, message = "e쿠폰 반품신청 처리 결과")})
    @ResponseBody
    public Boolean setOrderEcpnReturn(@Valid @RequestBody MypageOrderClaimSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        //svo.setIpAddr(StringUtil.getMaskingIp());
        svo.setIpAddr(OrderUtil.getMaskingClientIp(request));
        // KSHOPSR-10983 인증 우회 취약점 개선 -- 로그인 한 고객ID와 파라미터로 받은 고객ID가 포함되어 있는지 확인
        boolean correctCst = false;
        if(StringUtil.isNotEmpty(SessionUtil.getNkrt()) && StringUtil.isNotEmpty(SessionUtil.getNkat()) && StringUtil.isNotEmpty(SessionUtil.getCstId())) {
	        List<CustomerRVO> listCustomer = customerService.searchDLGCustomerList(SessionUtil.getCstId());
	        if(listCustomer != null && listCustomer.size() > 0) {
	        	for(CustomerRVO cst : listCustomer) {
	        		if(cst.getCustId().equals(svo.getCstId())) {
	        			correctCst = true;
	        			break;
	        		}
	        	}
	        }
        } else {
//        	if(StringUtil.isNotEmpty(SessionUtil.getCstId()) && svo.getCstId().equals(SessionUtil.getCstId())) {
            if( (StringUtil.isNotEmpty(SessionUtil.getGuestCstId()) && svo.getCstId().equals(SessionUtil.getGuestCstId())) || (StringUtil.isNotEmpty(SessionUtil.getCstId()) && svo.getCstId().equals(SessionUtil.getCstId()))) {
                correctCst = true;
        	}
        }
        
        if(!correctCst) {
        	throw new RestException("CI001", "로그인 정보와 일치하지 않습니다.");
        }
        
        if ("005".equals(svo.getMdaTpCd())) {
        	svo.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
        } else {
        	svo.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
        }
        
        // KSHOPSR-2205 선물하기 주문자 취소인경우 상태값 91 (api에서 선물주문인경우 해당 코드값 사용, 일반주문인경우 해당값 미사용)
        svo.setGfStsCd(CodeConstants.PRESENT_ORD_STS_CD_91);

        // 알파포인트 충전 취소 인 경우
        if("Y".equals(svo.getAlphaPointCancelYn())){
            MypageOrderDetailSVO mypageOrderDetailSVO = new MypageOrderDetailSVO();
            mypageOrderDetailSVO.setCstId(SessionUtil.getCstId());
            mypageOrderDetailSVO.setOrdId(svo.getOrdId());
            mypageOrderDetailSVO.setAlphaPointCancelYn(svo.getAlphaPointCancelYn());
//            svo.setOrdSeq(request.getParameter("ordSeq"));

            try {
                MypageOrderRVO rvo = mypageOrderService.getOrderDetail(mypageOrderDetailSVO);
                List<MypageOrderClaimProductSVO> productList = new ArrayList<MypageOrderClaimProductSVO>();
                for (MypageOrderProductRVO product : rvo.getProductList()) {
                    MypageOrderClaimProductSVO mypageOrderClaimProductSVO = new MypageOrderClaimProductSVO();
                    mypageOrderClaimProductSVO.setOrdId(product.getOrdId());
                    mypageOrderClaimProductSVO.setOrdSeq(product.getOrdSeq());
                    mypageOrderClaimProductSVO.setCstId(product.getCstId());
                    mypageOrderClaimProductSVO.setEcpnDstSeq(product.getEcpnDstSeq());
                    mypageOrderClaimProductSVO.setCstDlvAddrId(product.getCstDlvAddrId());
                    mypageOrderClaimProductSVO.setTrId(product.getEcpnTrId());
                    mypageOrderClaimProductSVO.setMblTelno(product.getEcpnMblTelno());
                    mypageOrderClaimProductSVO.setPrdId(product.getPrdId());
                    mypageOrderClaimProductSVO.setCnlQty(product.getRmQty());
                    mypageOrderClaimProductSVO.setCsClsCdValNm("포인트 충전취소");

                    productList.add(mypageOrderClaimProductSVO);
                }

                svo.setProductList(productList);
            }catch (Exception e) {
                throw new RestException(HttpStatus.BAD_REQUEST, "상세주문내역 조회가 실패되었습니다.");
            }

        }

        return mypageOrderService.setOrderEcpnReturn(svo);
    }
    
    /**
     * 비회원 주문조회 로그인
     * 
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "비회원 주문조회 로그인", notes = "비회원 주문 조회 시 로그인 정보를 조회합니다.")
    @RequestMapping(value = "/getGuestOrder")
    @ApiResponses({@ApiResponse(code = 200, message = "비회원 주문조회 로그인 정보")})
    @ResponseBody
    public RestResponse<?> getGuestOrder(@Valid @RequestBody GuestOrderSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {

        return mypageOrderService.getGuestOrder(svo); // cstId, ordId 반환함
    }
    
    /**
     * 결제수단변경 금액 계산
     *
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "결제수단변경 금액 계산", notes = "결제수단변경 금액을 계산합니다.")
    @RequestMapping(value = "/checkPayChange")
    @ApiResponses({@ApiResponse(code = 200, message = "결제수단변경 금액 계산 결과")})
    @ResponseBody
    public Boolean checkPayChange(@Valid @RequestBody MypagePayChangeSVO svo, HttpServletRequest request, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException {
    	svo.setServiceChannel(channel);
    	svo.setAppKind(DeviceUtil.getAppKind(request));
    	svo.setDeviceType(DeviceUtil.getDeviceDetail(request));
        return mypageOrderService.checkPayChange(svo);
    }

    /**
     * 현금영수증 수정
     * 
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "현금영수증 수정", notes = "현금영수증 수정을 처리합니다.")
    @RequestMapping(value = "/modifyCashReceipt")
    @ApiResponses({ @ApiResponse(code = 200, message = "현금영수증 수정 처리 결과") })
    @ResponseBody
    public Boolean modifyCashReceipt(@Valid @RequestBody MypageOrderCashReceiptSVO svo) throws RestException {
        return mypageOrderService.modifyCashReceipt(svo);
    }
    
    /**
     * 주문/배송조회 건수 조회
     * @author soom1021
     * @since 2019. 8. 30.
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "주문/배송조회 건수 조회", notes = "주문/배송조회 건수를 조회합니다.")
    @RequestMapping(value = "/searchOrderCount")
    @ApiResponses({ @ApiResponse(code = 200, message = "주문/배송조회 건수") })
    @ResponseBody
    public String searchOrderCount() throws RestException {
        return mypageOrderService.searchOrderCount();
    }

    
    /**
     * 개인통관부호 수정
     * 
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "개인통관부호 수정", notes = "개인통관부호를 수정합니다.")
    @RequestMapping(value = "/modifyIndvIhrtCuclMark")
    @ApiResponses({ @ApiResponse(code = 200, message = "개인통관부호 수정 결과") })
    @ResponseBody
    public Boolean modifyIndvIhrtCuclMark(@Valid @RequestBody MypageOrderDetailSVO svo) throws RestException {
        return mypageOrderService.modifyIndvIhrtCuclMark(svo);
    }

    /**
     * 상품 옵션 변경 처리 (마이페이지>주문배송현황)
     *
     * @param
     * @return
     * @exception
     */
    @ApiOperation(value = "상품 옵션 변경 처리", notes = "상품 옵션 변경을 처리합니다.(마이페이지 > 주문배송현황)")
    @RequestMapping(value = "/changeUntPrd")
    @ApiResponses({ @ApiResponse(code = 200, message = "상품 옵션 변경 처리 결과") })
    @ResponseBody
    public boolean changeUntPrd(@Valid @RequestBody List<PresentOrderPrdSVO> svoList) throws RestException {
        for (PresentOrderPrdSVO vo : svoList) {
            // untPrdId값 적용
            vo.setUntPrdId(vo.getPrdId().concat(vo.getUntSeq()));
            vo.setCallType("MYPAGE");

            RestResponse<?> restResponse = presentOrderService.changeUntPrd(vo);

            if (!HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                return false;
            }
        }

        return true;
    }

    /**
     * 기프티쇼 상품 발송 실패 리스트
     *
     * @param
     * @return
     * @exception
     */
    @ApiOperation(value = "기프티쇼 상품 발송 실패 리스트", notes = "기프티쇼 상품 발송 실패 리스트를 조회합니다.", response = MypageFailSmsRVO.class)
    @RequestMapping(value = "/getFailSMSList")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록")})
    @ResponseBody
    public RestResponse<PagingVO<MypageFailSmsRVO>> getFailSMSList(@Valid @RequestBody MypageOrderSVO svo) throws RestException {
        return mypageOrderService.getFailSMSList(svo);
    }

    /**
     * 기프티쇼 상품 발송 실패 엑셀다운로드 리스트
     *
     * @param
     * @return
     * @exception
     */
    @ApiOperation(value = "기프티쇼 상품 발송 실패 엑셀다운로드 리스트", notes = "기프티쇼 상품 발송 실패 엑셀 다운로드 리스트를 조회합니다.", response = MypageFailSmsRVO[].class)
    @RequestMapping(value = "/getFailSMSExcelList")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록", response = MypageFailSmsRVO[].class)})
    @ResponseBody
    public RestResponse<List<MypageFailSmsRVO>> getFailSMSExcelList(@RequestBody MypageOrderDetailSVO svo) throws RestException {
        return mypageOrderService.getFailSMSExcelList(svo);
    }

    /**
     * 반품취소 처리
     *
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "반품취소 처리", notes = "반품을 취소합니다")
    @RequestMapping(value = "/saveOrderReturnCancel")
    @ApiResponses({@ApiResponse(code = 200, message = "취소결과")})
    @ResponseBody
    public RestResponse<?> saveOrderReturnCancel(@Valid @RequestBody MypageOrderClaimSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
//        svo.setIpAddr(OrderUtil.getMaskingClientIp(request));
//        // KSHOPSR-10983 인증 우회 취약점 개선 -- 로그인 한 고객ID와 파라미터로 받은 고객ID가 포함되어 있는지 확인
//        boolean correctCst = false;
//        if(StringUtil.isNotEmpty(SessionUtil.getCstId())) {
//            List<CustomerRVO> listCustomer = customerService.searchDLGCustomerList(SessionUtil.getCstId());
//            if(listCustomer != null && listCustomer.size() > 0) {
//                for(CustomerRVO cst : listCustomer) {
//                    if(cst.getCustId().equals(svo.getCstId())) {
//                        correctCst = true;
//                        break;
//                    }
//                }
//            }
//        }
//
//        if(!correctCst) {
//            throw new RestException("CI001", "로그인 정보와 일치하지 않습니다.");
//        }

        return mypageOrderService.saveOrderReturnCancel(svo);
    }

    /**
     * e쿠폰 예약발송일시 수정
     *
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "e쿠폰 예약발송일시 수정", notes = "e쿠폰 예약발송일시를 수정합니다")
    @RequestMapping(value = "/updateReserveDate")
    @ApiResponses({@ApiResponse(code = 200, message = "발송일시수정결과")})
    @ResponseBody
    public RestResponse<?> updateReserveDate(@Valid @RequestBody MypageECouponDateSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        return mypageOrderService.updateReserveDate(svo);
    }
}
