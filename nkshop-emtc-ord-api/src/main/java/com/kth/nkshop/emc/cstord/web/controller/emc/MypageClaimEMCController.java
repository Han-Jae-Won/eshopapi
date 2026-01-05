/**
 * [KShopping] version [1.0.0]
 *
 *  Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 *  This is a proprietary software of kth corp, and you may not use this file except in
 *  compliance with license agreement with kth corp. Any redistribution or use of this
 *  software, with or without modification shall be strictly prohibited without prior written
 *  approval of kth corp, and the copyright notice above does not evidence any actual or
 *  intended publication of such software.
 *
 */
package com.kth.nkshop.emc.cstord.web.controller.emc;

import java.util.HashMap;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.kth.nkshop.emc.cstord.web.mask.MaskResponse;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;

import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.impl.MypageClaimServiceImpl;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimDetailRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimTotalCountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimTotalCountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPaySVO;

import com.kth.nkshop.emtc.domain.common.RestResponse;
/**
 * 클래스에 대한 상세 설명
 *
 * @author xxxx팀 yoonsongei
 * @since 2025. 6. 20.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일             수정자     수정내용
 * ----------         ------   -------------------
 * 2025. 6. 20.      yoonsongei   최초 생성
 * </pre>
 */

@RestController("CstMypageClaimEMCController")
@RequestMapping(value = "/web/emc/mypage/claim")
@Api(value = "/web/emc/mypage/claim", description = "취소/교환/반품")
public class MypageClaimEMCController extends CustOrdDefaultEMCController {
	private static final Logger LOG = LoggerFactory.getLogger(MypageClaimEMCController.class);

	@Autowired
	private MessageSource messageSource;
	/* Static url manager */
	@Autowired
	StaticUrlManager staticUrlManager;

	@Value("${ini.pay.script.domain}")
	private String iniPayScriptDomain;

	@Value("${kcp.pay.script.domain}")
	private String kcpPayScriptDomain;

	@Autowired
	private MypageClaimServiceImpl mypageClaimService;
	
    @Autowired
    private CustomerService customerService;

	/* 취소/교환/반품 메인 페이지 */
    @ApiOperation(value = "취소/교환/반품 메인 페이지", notes = "취소/교환/반품 메인 페이지")
	@RequestMapping(value = "/auth/claimSheet")
    @ApiResponses({@ApiResponse(code = 200, message = "취소/교환/반품 메인 페이지")})
	public RestResponse<?> claimSheet(HttpServletRequest request) throws ViewException {
		CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
//		mav.setViewName("ec/mypage/claimSheet");

		String claimType = request.getParameter("claimType");
		String schOrdStsCd = request.getParameter("schOrdStsCd");
		
		if (claimType == null) {
			claimType = "01";
		}

		String payboocYn = CodeConstants.YN_N;

		String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
		if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
			payboocYn = CodeConstants.YN_Y;
		}

		mav.addObject("payboocYn", payboocYn);
		mav.addObject("claimType", claimType);
		mav.addObject("schOrdStsCd", schOrdStsCd);
		mav.addObject("cstId", SessionUtil.getCstId());
		return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
	}

    @ApiOperation(value = "취소완료, 교환신청, 교환완료, 반품신청, 반품완료 총 건수", notes = "취소완료, 교환신청, 교환완료, 반품신청, 반품완료 총 건수를 조회합니다.", response = MypageClaimTotalCountRVO.class)
	@RequestMapping(value = "/getClaimTotalStatusCount")
    @ApiResponses({@ApiResponse(code = 200, message = "취소완료, 교환신청, 교환완료, 반품신청, 반품완료 총 건수", response = MypageClaimTotalCountRVO.class)})
	public RestResponse<?> getClaimTotalStatusCount(@Valid @RequestBody MypageClaimTotalCountSVO mypageClaimTotalCountSVO) throws ViewException {
		CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
//		mav.setViewName("ec/mypage/claimStatus");
		MypageClaimTotalCountRVO totalCount = mypageClaimService.getClaimTotalStatusCount(mypageClaimTotalCountSVO);
		mav.addObject("totalCount", totalCount);
		return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
	}

	/**
	 * 취소/교환/반품 목록조회
	 * 
	 * @param mypageClaimListSVO
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 * @throws ViewException 
	 */
    @ApiOperation(value = "취소/교환/반품 목록조회", notes = "취소/교환/반품 목록을 조회합니다.")
	@RequestMapping(value = "/getClaimList")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록")})
	@MaskResponse
	public RestResponse<?> getClaimList(@Valid @RequestBody MypageClaimListSVO mypageClaimListSVO, BindingResult bindingResult) throws RestException, ViewException {
		final boolean isLogin = checkLogin();
		CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
		String claimDiv = mypageClaimListSVO.getClaimDiv();
//		if ("90".equals(claimDiv)) {
//			mav.setViewName("ec/mypage/claimCancelList");
//		} else if ("40".equals(claimDiv)) {
//			mav.setViewName("ec/mypage/claimExchangeList");
//		} else {
//			mav.setViewName("ec/mypage/claimReturnList");
//		}

		LOG.debug("MypageClaimEMCController getClaimList SessionUtil.getCstId()= {} ", SessionUtil.getCstId());
		LOG.debug("MypageClaimEMCController getClaimList svo.getCstId()= {} ", mypageClaimListSVO.getCstId());

		mypageClaimListSVO.setCstId(SessionUtil.getCstId());

		try {
			PagingVO<MypageOrderRVO> claimList = mypageClaimService.getTotalClaimList(mypageClaimListSVO);
			mav.addObject("claimList", claimList);
			mav.addObject("schOrdStsCd", mypageClaimListSVO.getSchOrdStsCd());
		} catch (Exception e) {
			mav.addObject("claimList", null);
			mav.addObject("schOrdStsCd", null);
		}

		// 고객정보조회
//		if(!StringUtils.isEmpty(SessionUtil.getCstId()) && mypageClaimListSVO.getCstId().equals(SessionUtil.getCstId())) {
//			CustomerRVO cstInfo = customerService.searchCustomerByCstId(mypageClaimListSVO.getCstId());
//			if(null != cstInfo) {
//				if(!mypageClaimListSVO.getCstId().equals(cstInfo.getCustId())) {
//					mav.addObject("claimList", null);
//					mav.addObject("schOrdStsCd", null);
//				}else {
//					try {
//						PagingVO<MypageOrderRVO> claimList = mypageClaimService.getTotalClaimList(mypageClaimListSVO);
//						mav.addObject("claimList", claimList);
//						mav.addObject("schOrdStsCd", mypageClaimListSVO.getSchOrdStsCd());
//					} catch (Exception e) {
//						mav.addObject("claimList", null);
//						mav.addObject("schOrdStsCd", null);
//					}
//				}
//			}else {
//				mav.addObject("claimList", null);
//				mav.addObject("schOrdStsCd", null);
//			}
//		}else {
//			mav.addObject("claimList", null);
//			mav.addObject("schOrdStsCd", null);
//		}
		
		return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
	}

	/**
	 * 취소/교환/반품 상세조회
	 * 
	 * @param mypageClaimDetailSVO
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 */
    @ApiOperation(value = "취소/교환/반품 상세조회", notes = "취소/교환/반품 내역의 상세정보를 조회합니다")
	@RequestMapping(value = "/getClaimDetail")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록")})
	@MaskResponse
	public RestResponse<?> getClaimDetail(@Valid @RequestBody MypageClaimDetailSVO mypageClaimDetailSVO, BindingResult bindingResult) throws ViewException {
		CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
		String claimDiv = mypageClaimDetailSVO.getClaimDiv();
//		if ("90".equals(claimDiv)) {
//			mav.setViewName("ec/mypage/claimCancelDetail");
//		} else if ("40".equals(claimDiv)) {
//			mav.setViewName("ec/mypage/claimExchangeDetail");
//		} else {
//			mav.setViewName("ec/mypage/claimReturnDetail");
//		}
		List<MypageClaimDetailRVO> itemList = mypageClaimService.getClaimDetail(mypageClaimDetailSVO);
		mav.addObject("itemList", itemList);

		HashMap<String, Object> detailInfo = new HashMap<String, Object>();
		detailInfo.put("ordId", itemList.get(0).getOrdId()); // 주문번호
		detailInfo.put("ordDtm", itemList.get(0).getOrdDtm()); // 주문일시
		detailInfo.put("ordClaimCnt", itemList.size()); // 주문클래임건수
		detailInfo.put("orgOrdId", itemList.get(0).getOrgOrdId()); // 원주문번호
		detailInfo.put("ordAmt", itemList.get(0).getOrdAmt()); // 주문금액
		detailInfo.put("refundAmt", itemList.get(0).getRefundAmt()); // 환불금액
		detailInfo.put("minusAmt", itemList.get(0).getMinusAmt()); // 차감금액
		detailInfo.put("discAmt", itemList.get(0).getDiscAmt()); // 적립금 + 할인금액
		detailInfo.put("pnAlwnAmt", itemList.get(0).getPnAlwnAmt()); // 적립금부여금액
		detailInfo.put("dsnAmt", itemList.get(0).getDsnAmt()); // 할인금액
		detailInfo.put("dlvfAmt", itemList.get(0).getDlvfAmt()); // 배송비
		mav.addObject("detailInfo", detailInfo);

		return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
	}

	/**
	 * 교환신청 완료
	 * 
	 * @param mypageClaimDetailSVO
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 */
    @ApiOperation(value = "교환신청 완료", notes = "교환신청 완료를 처리합니다.")
	@RequestMapping(value = "/orderExchangeComplete")
    @ApiResponses({@ApiResponse(code = 200, message = "처리결과")})
	public RestResponse<?> orderExchangeComplete(HttpServletRequest request) throws ViewException {
		CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
//		mav.setViewName("ec/mypage/orderExchangeComplete");
		
		MypageClaimDetailSVO mypageClaimDetailSVO = new MypageClaimDetailSVO();
		mypageClaimDetailSVO.setClaimDiv("40");
		mypageClaimDetailSVO.setOrdId(request.getParameter("ordId"));
		mypageClaimDetailSVO.setImgClsfCd("BASE");
		mypageClaimDetailSVO.setImgSzClsfCd("082");
		
		List<MypageClaimDetailRVO> itemList = mypageClaimService.getClaimDetail(mypageClaimDetailSVO);
		mav.addObject("itemList", itemList);
		
		MypageOrderPaySVO mypageOrderPaySVO = new MypageOrderPaySVO();
		mypageOrderPaySVO.setOrdId(request.getParameter("ordId"));
		mypageOrderPaySVO.setPayId(request.getParameter("payId"));
		MypageOrderPayRVO mypageOrderPayRVO = mypageClaimService.getOrderPayInfo(mypageOrderPaySVO);
		mav.addObject("payInfo", mypageOrderPayRVO);

		HashMap<String, Object> detailInfo = new HashMap<String, Object>();
		detailInfo.put("ordId", itemList.get(0).getOrdId()); // 주문번호
		detailInfo.put("ordDtm", itemList.get(0).getOrdDtm()); // 주문일시
		detailInfo.put("ordMdaTpNm", itemList.get(0).getOrdMdaTpNm()); // 주문매체구분코드명
		detailInfo.put("ordClaimCnt", itemList.size()); // 주문클래임건수
		detailInfo.put("orgOrdId", itemList.get(0).getOrgOrdId()); // 원주문번호
		detailInfo.put("ordAmt", itemList.get(0).getOrdAmt()); // 주문금액
		detailInfo.put("refundAmt", itemList.get(0).getRefundAmt()); // 환불금액
		detailInfo.put("minusAmt", itemList.get(0).getMinusAmt()); // 차감금액
		detailInfo.put("discAmt", itemList.get(0).getDiscAmt()); // 적립금 + 할인금액
		detailInfo.put("pnAlwnAmt", itemList.get(0).getPnAlwnAmt()); // 적립금부여금액
		detailInfo.put("dsnAmt", itemList.get(0).getDsnAmt()); // 할인금액
		detailInfo.put("dlvfAmt", itemList.get(0).getDlvfAmt()); // 배송비
		detailInfo.put("orderType", itemList.get(0).getOrderType()); // KSHOPSR-2205 선물주문인지 일반주문인지 
		
		mav.addObject("detailInfo", detailInfo);

		String payboocYn = CodeConstants.YN_N;

		String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
		if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
			payboocYn = CodeConstants.YN_Y;
		}

		mav.addObject("payboocYn", payboocYn);

		return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
	}
}
