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

package com.kth.nkshop.emtc.cstord.api.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import com.kth.nkshop.emtc.cstord.api.service.impl.OrderPayChangeServiceImpl;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.*;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetProductRVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.cstord.web.mask.MaskResponse;
import com.kth.nkshop.emc.common.util.CommonConstants;
import com.kth.nkshop.emtc.cstord.api.service.MypageClaimService;
import com.kth.nkshop.emtc.cstord.api.service.impl.OrderPayExchangeServiceImpl;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPaySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명]
 *
 * @author theonesangdy
 * @since 2019. 03. 19.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 03. 19.    theonesangdy        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/api/mypage/claim")
@Api(value = "/mypage/claim", description = "마이페이지 클레임")
public class MypageClaimController extends DefaultAPIController {

	private static final Logger LOG = LoggerFactory.getLogger(MessageController.class);

	@Autowired
	private MessageSource messageSource;

	@Autowired
	private MypageClaimService mypageClaimService;

	@Autowired
	private OrderPayExchangeServiceImpl orderPayExchangeService;

	@Autowired
	private OrderPayChangeServiceImpl orderPayChangeService;

	@ApiOperation(value = "취소완료, 교환신청, 교환완료, 반품신청, 반품완료 총 건수", notes = "취소완료, 교환신청, 교환완료, 반품신청, 반품완료 총 건수를 조회합니다.", response = MypageClaimTotalCountRVO[].class)
	@RequestMapping(value = "/getClaimTotalStatusCount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "취소완료, 교환신청, 교환완료, 반품신청, 반품완료 총 건수", response = MypageClaimTotalCountRVO[].class) })
	@ResponseBody
	public RestResponse<MypageClaimTotalCountRVO> getClaimTotalStatusCount(
			@Valid @RequestBody MypageClaimTotalCountSVO mypageClaimTotalCountSVO, BindingResult bindingResult)
			throws RestException {
		LOG.info("mypageClaimTotalCountSVO: " + mypageClaimTotalCountSVO);

		checkValidation(bindingResult);
		MypageClaimTotalCountRVO mypageClaimTotalCountRVO = mypageClaimService
				.getClaimTotalStatusCount(mypageClaimTotalCountSVO);
		RestResponse<MypageClaimTotalCountRVO> restResponse = new RestResponse<MypageClaimTotalCountRVO>();
		if (mypageClaimTotalCountRVO != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(mypageClaimTotalCountRVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "취소/교환/반품 내역조회", notes = "취소/교환/반품 내역을 조회합니다.", response = MypageClaimListRVO.class)
	@RequestMapping(value = "/getClaimList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "취소/교환/반품 내역조회", response = PagingVO.class) })
	@ResponseBody
	public RestResponse<PagingVO<MypageClaimListRVO>> getClaimList(
			@Valid @RequestBody MypageClaimListSVO mypageClaimListSVO, BindingResult bindingResult)
			throws RestException {
		LOG.info("mypageClaimListSVO: " + mypageClaimListSVO);

		checkValidation(bindingResult);
		PagingVO<MypageClaimListRVO> mypageClaimListRVO = mypageClaimService.getClaimList(mypageClaimListSVO);
		RestResponse<PagingVO<MypageClaimListRVO>> restResponse = new RestResponse<PagingVO<MypageClaimListRVO>>();
		if (mypageClaimListRVO != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(mypageClaimListRVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "취소/교환/반품 내역조회", notes = "취소/교환/반품 내역을 조회합니다.", response = MypageClaimListRVO.class)
	@RequestMapping(value = "/getTotalClaimList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "취소/교환/반품 내역조회", response = PagingVO.class) })
	@ResponseBody
	public RestResponse<PagingVO<MypageOrderRVO>> getTotalClaimList(
			@Valid @RequestBody MypageClaimListSVO mypageClaimListSVO, BindingResult bindingResult)
			throws RestException {
		LOG.info("mypageClaimListSVO: " + mypageClaimListSVO);

		checkValidation(bindingResult);
		PagingVO<MypageOrderRVO> mypageClaimListRVO = mypageClaimService.getTotalClaimList(mypageClaimListSVO);
		RestResponse<PagingVO<MypageOrderRVO>> restResponse = new RestResponse<PagingVO<MypageOrderRVO>>();
		if (mypageClaimListRVO != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(mypageClaimListRVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "취소/교환/반품 상세조회", notes = "취소/교환/반품 상세정보를 조회합니다.", response = MypageClaimDetailRVO.class)
	@RequestMapping(value = "/getClaimDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "취소/교환/반품 상세조회", response = MypageClaimDetailRVO.class) })
	@ResponseBody
	public RestResponse<List<MypageClaimDetailRVO>> getClaimDetail(
			@Valid @RequestBody MypageClaimDetailSVO mypageClaimDetailSVO, BindingResult bindingResult)
			throws RestException {
		LOG.info("mypageClaimDetailSVO: " + mypageClaimDetailSVO);

		checkValidation(bindingResult);
		List<MypageClaimDetailRVO> mypageClaimDetailRVO = mypageClaimService.getClaimDetail(mypageClaimDetailSVO);
		RestResponse<List<MypageClaimDetailRVO>> restResponse = new RestResponse<List<MypageClaimDetailRVO>>();
		if (mypageClaimDetailRVO != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(mypageClaimDetailRVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "임시테이블 등록및 결제 수단 조회(교환)", notes = "임시테이블 등록및 결제 수단 조회합니다.", response = PgMidInfoRVO.class)
	@RequestMapping(value = "/tempExchangeOrderSave", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "임시테이블 등록및 결제 수단 조회", response = PgMidInfoRVO.class) })
	@MaskResponse
	@ResponseBody
	public RestResponse<PgMidInfoRVO> tempExchangeOrderSave(
			@Valid @RequestBody MypageClaimExchangeSVO mypageClaimExchangeSVO, BindingResult bindingResult)
			throws RestException {

		LOG.info("tempExchangeOrderSave mypageClaimExchangeSVO: " + mypageClaimExchangeSVO);

		mypageClaimExchangeSVO.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_EX);
		
		// KSHOPSR-11663 예약판매 프로세스 개선 - 교환인경우 재고조회시  FN_GET_ORD_PSS_QTY 주문유형코드 파라미터 추가
		mypageClaimExchangeSVO.setStockOrdClsfCd(CodeConstants.ORD_CLSF_40);
		
		PgMidInfoRVO rvo = orderPayExchangeService.createTempOrderAndSearchPg(mypageClaimExchangeSVO);

		if (rvo == null) {
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
		return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
	}

	@ApiOperation(value = "결제수단 변경시 PG조회", notes = "결제수단 변경시 PG조회", response = PgMidInfoRVO.class)
	@RequestMapping(value = "/checkPayChangeAndSearchPg", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결제수단 변경시 PG조회", response = PgMidInfoRVO.class) })
	@ResponseBody
	public RestResponse<PgMidInfoRVO> checkPayChangeAndSearchPg(
			@Valid @RequestBody MypageClaimPayChangeSVO mypageClaimPayChangeSVO, BindingResult bindingResult)
			throws RestException {
		mypageClaimPayChangeSVO.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_CH);
		PgMidInfoRVO rvo = orderPayChangeService.createTempOrderAndSearchPg(mypageClaimPayChangeSVO);
		if (rvo == null) {
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
		return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
	}

	@ApiOperation(value = "결제 수단 변경 대상 상품 조회", notes = "결제 수단 변경 대상 상품 조회합니다.", response = PgMidInfoRVO.class)
	@RequestMapping(value = "/getOrderPayChangePrdIdList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결제 수단 변경 대상 상품", response = PgMidInfoRVO.class) })
	@ResponseBody
	public RestResponse<List<OrderSheetProductRVO>> getOrderPayChangePrdIdList(
			@Valid @RequestBody MypageClaimPayChangeSVO mypageClaimPayChangeSVO, BindingResult bindingResult)
			throws RestException {

		List<OrderSheetProductRVO> rvo = mypageClaimService.getOrderPayChangePrdIdList(mypageClaimPayChangeSVO);

		if (rvo == null) {
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
		return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
	}

	@ApiOperation(value = "상품 배송비 조회(제주, 도서산간 포함)", notes = "상품 배송비 조회(제주, 도서산간 포함)", response = String.class)
	@RequestMapping(value = "/getProductDeliveryAmt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "상품 배송비 조회(제주, 도서산간 포함)", response = String.class) })
	@ResponseBody
	public RestResponse<String> getProductDeliveryAmt(
			@Valid @RequestBody MypageClaimDeliveryAmtSVO mypageClaimDeliveryAmtSVO, BindingResult bindingResult)
			throws RestException {
		LOG.info("mypageClaimDeliveryAmtSVO: " + mypageClaimDeliveryAmtSVO);

		checkValidation(bindingResult);
		BigDecimal deliveryAmt = mypageClaimService.getProductDeliveryAmt(mypageClaimDeliveryAmtSVO);
		RestResponse<String> restResponse = new RestResponse<String>();
		if (deliveryAmt != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(deliveryAmt.toString());
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "결제정보 조회", notes = "결제정보를 조회합니다.", response = MypageOrderPayRVO.class)
	@RequestMapping(value = "/getOrderPayInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결제정보 조회", response = MypageOrderPayRVO.class) })
	@ResponseBody
	public RestResponse<MypageOrderPayRVO> getOrderPayInfo(@Valid @RequestBody MypageOrderPaySVO mypageOrderPaySVO,
			BindingResult bindingResult) throws RestException {
		LOG.info("mypageOrderPaySVO: " + mypageOrderPaySVO);

		checkValidation(bindingResult);
		MypageOrderPayRVO mypageOrderPayRVO = mypageClaimService.getOrderPayInfo(mypageOrderPaySVO);
		RestResponse<MypageOrderPayRVO> restResponse = new RestResponse<MypageOrderPayRVO>();
		if (mypageOrderPayRVO != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(mypageOrderPayRVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "임시주문ID 조회", notes = "임시주문ID를 조회합니다.", response = MypageOrderRVO.class)
	@RequestMapping(value = "/selectTmpOrdSeq", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "임시주문ID 조회", response = MypageOrderRVO.class) })
	@ResponseBody
	public RestResponse<MypageOrderRVO> selectTmpOrdSeq(@RequestBody Map<String, Object> params,
														   BindingResult bindingResult) throws RestException {
		String ordId = (String) params.get("ordId");
		MypageOrderRVO mypageOrderRVO = mypageClaimService.selectTmpOrdSeq(ordId);
		RestResponse<MypageOrderRVO> restResponse = new RestResponse<MypageOrderRVO>();
		if (mypageOrderRVO != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(mypageOrderRVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "merchantData 조회", notes = "merchantData를 조회합니다.", response = MypageOrderRVO.class)
	@RequestMapping(value = "/selectWpayLinkCnn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "merchantData 조회", response = MypageOrderRVO.class) })
	@ResponseBody
	public RestResponse<MypageOrderRVO> selectWpayLinkCnn(@RequestBody Map<String, Object> params,
														BindingResult bindingResult) throws RestException {
		String tmpOrdId = (String) params.get("tmpOrdId");
		MypageOrderRVO mypageOrderRVO = mypageClaimService.selectWpayLinkCnn(tmpOrdId);
		RestResponse<MypageOrderRVO> restResponse = new RestResponse<MypageOrderRVO>();
		if (mypageOrderRVO != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(mypageOrderRVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}
		return restResponse;
	}

	@ApiOperation(value = "교환 취소", notes = "교환을 취소합니다.", response = MypageClaimExchangeCancelResultRVO.class)
	@RequestMapping(value = "/saveOrderExchCan", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "교환 취소", response = MypageClaimExchangeCancelResultRVO.class) })
	@ResponseBody
	public RestResponse<MypageClaimExchangeCancelResultRVO> saveOrderExchCan(@RequestBody MypageClaimExchangeCancelSVO svo,
														  BindingResult bindingResult) throws RestException {
		MypageClaimExchangeCancelResultRVO mypageClaimExchangeCancelResultRVO = mypageClaimService.saveOrderExchCan(svo);
		RestResponse<MypageClaimExchangeCancelResultRVO> restResponse = new RestResponse<MypageClaimExchangeCancelResultRVO>();
		if (mypageClaimExchangeCancelResultRVO != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(mypageClaimExchangeCancelResultRVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}
		return restResponse;
	}
}
