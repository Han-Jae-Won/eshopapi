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

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.mask.MaskResponse;
import com.kth.nkshop.emc.cstord.web.service.MypageOrderService;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.lang3.StringUtils;
import com.kth.nkshop.emc.common.util.CommonConstants;

import com.kth.nkshop.emtc.domain.common.RestResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.MypageClaimService;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimExchangeCancelResultRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimExchangeCancelSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimDeliveryAmtSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimExchangeSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimPayChangeSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockParentRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.cstord.web.service.OrderExchangePgTransService;

/**
 * [class 설명]
 *
 * @author theonesangdy
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.04.26    theonesangdy        최초작성
 *      </pre>
 * @since 2019.04.26
 */
@RestController("CstMypageClaimAPIController")
@RequestMapping(value = "/web/api/mypage/claim")
@Api(value = "/web/api/mypage/claim", description = "주문변경API")
public class MypageClaimAPIController extends DefaultAPIController {
    private static final Logger orderLog = LoggerFactory.getLogger("order.MypageClaimAPIController");
    private static final Logger LOG = LoggerFactory.getLogger(MypageClaimAPIController.class);

	
	/* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    private MypageClaimService mypageClaimService;
    
    @Autowired
    private CustomerService customerService;

    @Autowired
    private MessageSource messageSource;

    @Autowired
    protected Aes256Cipher aes256Cipher;

    @Autowired
    private OrderExchangePgTransService orderExchangePgTransService;

    @Autowired
    private MypageOrderService mypageOrderService;
    
    /**
     * 상품의 옵션 목록조회
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "상품 옵션 목록 조회", notes = "상품의 옵션 목록을 조회합니다.", response = UnitProductWithStockParentRVO.class)
    @RequestMapping(value = "/getProductOptionList")
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록")
    })
    @ResponseBody
    public List<UnitProductWithStockParentRVO> getProductOptionList(@Valid @RequestBody UnitProductListSVO svo, BindingResult bindingResult) throws RestException {
        return mypageClaimService.getProductOptionList(svo);
    }
    
    /**
     * 임시테이블 저장및 PG 데이타 조회
     *
     * @param tempOrderSaveSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "임시테이블 저장 및 PG 데이터 조회", notes = "임시테이블 저장 및 PG 데이터 조회를 처리합니다.", response = PgMidInfoRVO.class)
    @RequestMapping(value = "/tempExchangeOrderSave")
    @ApiResponses({
            @ApiResponse(code = 200, message = "처리결과")
    })
    @ResponseBody
    public PgMidInfoRVO tempExchangeOrderSave(@Valid @RequestBody MypageClaimExchangeSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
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
    	
    	/**
         * mc 일부 기기 쿠키삭제되는 현상으로 인해 리프레쉬 토큰을 던져쿠키가 삭제 됐을시 이 토큰으로 쿠키 재생성 한다
         */
        String refreshToken = CommonUtil.getCookie(request, "nkrt");
        svo.setRefreshToken(refreshToken);
        
        // 페이북 여부 
        String payboocYn = CodeConstants.YN_N;
    	String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
    	if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
			payboocYn = CodeConstants.YN_Y;
		}
    	svo.setPayboocYn(payboocYn);
    	
        return mypageClaimService.tempExchangeOrderSave(svo);
    }

    /**
     * 교환 무료배송 처리
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "교환 무료배송 처리", notes = "교환 무료배송을 처리합니다.")
    @RequestMapping(value = "/order/setOrderExchange")
    @ApiResponses({
            @ApiResponse(code = 200, message = "처리결과")
    })
    public RestResponse<?> setOrderExchange(@RequestBody Map<String, Object> body, HttpServletRequest request) throws RestException {
        OrderMasterSVO rvo = null;
        try {
            LOG.info("request.getParameter merchantData : {}",request.getParameter("merchantData"));
            String requestBodymerchantDataString = (String) body.get("merchantData");
            LOG.info("requestBodymerchantDataString : {}",requestBodymerchantDataString);

            String requestMerchantData = request.getParameter("merchantData");

            if(!StringUtil.isNotEmpty(requestMerchantData)) {
                requestMerchantData = (String) body.get("merchantData");
            }

//            String merchantDataString = aes256Cipher.decrypt(StringUtils.defaultString(request.getParameter("merchantData")));
            String merchantDataString = aes256Cipher.decrypt(StringUtils.defaultString(requestMerchantData));
            Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(merchantDataString);
            LOG.info("merchantData : {}",merchantData);

            PayTransVO payTransVO = new PayTransVO();
            payTransVO.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_EX);
            payTransVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
            if ("EC".equals(DeviceUtil.getDevice(request))) {
            	OrderUtil.setEcLoginInfo(payTransVO);//세션의 로그인 정보 세팅
            }
            else {
            	OrderUtil.setMcLoginInfo(payTransVO);//세션의 로그인 정보 세팅
            }
            OrderUtil.setTransParam(request, payTransVO);//PG 에서 보낸 파라미터 세팅
            OrderUtil.setMerchantData(merchantData, payTransVO);//PG에 보낸 고유 kth 파라미터 세팅

            rvo = orderExchangePgTransService.setOrderExchange(payTransVO);

        }catch (RestException e){
            LOG.warn(e.getMessage(), e);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    /**
     * 결제변경 
     *
     * @param tempOrderSaveSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "결제변경", notes = "결제변경을 처리합니다.")
    @RequestMapping(value = "/checkPayChangeAndSearchPg")
    @ApiResponses({
            @ApiResponse(code = 200, message = "처리결과")
    })
    @ResponseBody
    public RestResponse<?> checkPayChangeAndSearchPg(@Valid @RequestBody MypageClaimPayChangeSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        svo.setIpAddr(OrderUtil.getMaskingClientIp(request));    
        
        PgMidInfoRVO pgMidInfoRVO =  mypageClaimService.checkPayChangeAndSearchPg(svo);
        orderLog.info("{} checkPayChangeAndSearchPg return : {} ",OrderUtil.getOrderLog(request), pgMidInfoRVO.toString());
//        return pgMidInfoRVO;
        return new RestResponse<>(pgMidInfoRVO, HttpStatus.OK, messageSource);
        
    }
    
    /**
     * 상품 배송비 조회(제주, 도서산간 포함)
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "상품 배송비 조회(제주, 도서산간 포함)", notes = "제주, 도서산간을 포함한 상품 배송비를 조회합니다.")
    @RequestMapping(value = "/getProductDeliveryAmt")
    @ApiResponses({
            @ApiResponse(code = 200, message = "배송비조회결과")
    })
    @ResponseBody
    public String getProductDeliveryAmt(@Valid @RequestBody MypageClaimDeliveryAmtSVO svo, BindingResult bindingResult) throws RestException {
        return mypageClaimService.getProductDeliveryAmt(svo);
    }

    /**
     * 교환 취소
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "교환 취소", notes = "교환 취소를 처리합니다.")
    @RequestMapping(value = "/order/saveOrderExchCan")
    @ApiResponses({
            @ApiResponse(code = 200, message = "처리 결과")
    })
    public RestResponse<?> saveOrderExchCan(@Valid @RequestBody MypageClaimExchangeCancelSVO svo, HttpServletRequest request) throws RestException {
        MypageClaimExchangeCancelResultRVO rvo = null;
        try {
            LOG.info("MypageClaimAPIController saveOrderExchCan request : {}", request);
            LOG.info("MypageClaimAPIController saveOrderExchCan svo : {}", svo);

            if ("005".equals(svo.getMdaTpCd())) {
                CommonUtil.setMcSystemId(svo);
            } else {
                CommonUtil.setEcSystemId(svo);
            }

            rvo = mypageClaimService.saveOrderExchCan(svo);

        }catch (RestException e){
            LOG.warn(e.getMessage(), e);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    /**
     * 취교반 가능 체크
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "취교반 가능 체크", notes = "취소, 교환, 반품이 가능한지 체크합니다.")
    @RequestMapping(value = "/claimChk")
    @ApiResponses({
            @ApiResponse(code = 200, message = "처리 결과")
    })
    @MaskResponse
    public RestResponse<?> claimChk(@Valid @RequestBody MypageOrderDetailSVO svo, HttpServletRequest request) throws ViewException {
        MypageOrderRVO rvo = null;
        try {
            LOG.info("MypageClaimAPIController claimChk request : {}", request);
            LOG.info("MypageClaimAPIController claimChk svo : {}", svo);

            rvo = mypageOrderService.getOrderDetail(svo);

        }catch (ViewException e){
            LOG.warn(e.getMessage(), e);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }
}
