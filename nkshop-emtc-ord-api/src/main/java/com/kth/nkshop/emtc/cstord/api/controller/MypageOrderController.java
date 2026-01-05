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

import java.util.List;

import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.cst.mypage.order.*;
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
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.MypageOrderService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 클래스에 대한 상세 설명
 *
 * @author choijinu
 * @version 1.0.0
 * @see
 * 
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.21.    choijinu        최초작성
 *      </pre>
 * 
 * @since 2019.03.21.
 */
@RestController
@RequestMapping("/api/mypage/order")
@Api(value = "/mypage", description = "마이페이지")
@ApiResponses({ @ApiResponse(code = 500, message = "서버에러", response = ErrorResponse.class) })
public class MypageOrderController extends DefaultAPIController {

	private static final Logger LOG = LoggerFactory.getLogger(MypageOrderController.class);

	@Autowired
	private MessageSource messageSource;

	@Autowired
	MypageOrderService mypageOrderService;

	@ApiOperation(value = "주문/배송조회 건수 조회", notes = "주문/배송조회 건수를 조회합니다.", response = PagingVO.class)
	@RequestMapping(value = "/searchOrderCount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "주문/배송조회 건수", response = PagingVO.class)})
	@ResponseBody
	public RestResponse<MypageOrderStatusRVO> searchOrderCount(@Valid @RequestBody MypageOrderStatusSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		RestResponse<MypageOrderStatusRVO> restResponse = new RestResponse<>();

		MypageOrderStatusRVO rvo = mypageOrderService.searchOrderCount(svo);

		if (rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("주문/배송조회 건수가 존재하지 않습니다.");
		}
		return restResponse;
	}

	@ApiOperation(value = "주문/배송조회 목록 조회", notes = "주문/배송조회 목록을 조회합니다.", response = PagingVO.class)
	@RequestMapping(value = "/searchOrderList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "주문/배송조회 결과목록", response = PagingVO.class)})
	@ResponseBody
	public RestResponse<PagingVO<MypageOrderRVO>> searchOrderList(@Valid @RequestBody MypageOrderSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		RestResponse<PagingVO<MypageOrderRVO>> restResponse = new RestResponse<>();

		PagingVO<MypageOrderRVO> pagingVO = mypageOrderService.searchOrderList(svo);

		if (pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(pagingVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("주문/배송조회 목록이 존재하지 않습니다.");
		}
		return restResponse;
	}

	@ApiOperation(value = "상세주문내역 조회", notes = "상세주문내역을 조회합니다.", response = MypageOrderRVO.class)
	@RequestMapping(value = "/getOrderDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "상세주문내역 결과", response = MypageOrderRVO.class)})
	@ResponseBody
	public RestResponse<MypageOrderRVO> getOrderDetail(@Valid @RequestBody MypageOrderDetailSVO svo,
													   BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		RestResponse<MypageOrderRVO> restResponse = new RestResponse<>();

		MypageOrderRVO mypageOrderRVO = mypageOrderService.getOrderDetail(svo);

		if (mypageOrderRVO != null && mypageOrderRVO.getProductList() != null
				&& mypageOrderRVO.getProductList().size() > 0) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(mypageOrderRVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상세주문내역이 존재하지 않습니다.");
		}
		return restResponse;
	}

	@ApiOperation(value = "고객 주문상태 현황 조회", notes = "고객의 주문상태 현황을 조회합니다.", response = MypageOrderStatusRVO.class)
	@RequestMapping(value = "/getOrderStatusCount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "고객 주문상태 현황 결과", response = MypageOrderStatusRVO.class)})
	public RestResponse<MypageOrderStatusRVO> getOrderStatusCount(@Valid @RequestBody MypageOrderStatusSVO svo,
																  BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		RestResponse<MypageOrderStatusRVO> restResponse = new RestResponse<>();

		MypageOrderStatusRVO mypageOrderStatusRVO = mypageOrderService.getOrderStatusCount(svo);

		if (mypageOrderStatusRVO != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(mypageOrderStatusRVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("고객 주문상태 현황이 존재하지 않습니다.");
		}
		return restResponse;
	}

	@ApiOperation(value = "취소/교환 CS분류관리마스터 조회", notes = "취소/교환  CS분류관리마스터 조회", response = MypageCodeRVO.class)
	@RequestMapping(value = "/getClaimReasonCode", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "CS분류관리마스터", response = MypageCodeRVO.class)})
	@ResponseBody
	public RestResponse<List<MypageCodeRVO>> getClaimReasonCode(@RequestBody String csTpCd) throws RestException {
		LOG.info("csTpCd: " + csTpCd);

		RestResponse<List<MypageCodeRVO>> restResponse = new RestResponse<>();

		List<MypageCodeRVO> mypageCodeRVO = mypageOrderService.getClaimReasonCode(csTpCd);

		if (mypageCodeRVO != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(mypageCodeRVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("CS분류관리마스터 코드가 존재하지 않습니다.");
		}
		return restResponse;
	}

	@ApiOperation(value = "취소/반품 환불금액 조회", notes = "취소/반품 환불금액을 조회합니다.", response = MypageOrderRefundRVO.class)
	@RequestMapping(value = "/getOrderRefundAmt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "취소/반품 환불금액 처리 결과", response = MypageOrderRefundRVO.class)})
	public RestResponse<MypageOrderRefundRVO> getOrderRefundAmt(@Valid @RequestBody MypageOrderClaimSVO svo,
																BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		RestResponse<MypageOrderRefundRVO> restResponse = new RestResponse<>();

		MypageOrderRefundRVO mypageOrderRefundRVO = mypageOrderService.getOrderRefundAmt(svo);

		if (mypageOrderRefundRVO != null) {
			mypageOrderRefundRVO.setCsTpCd(svo.getCsTpCd());

			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(mypageOrderRefundRVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("취소/반품 환불금액이 존재하지 않습니다.");
		}
		return restResponse;
	}

	@ApiOperation(value = "주문취소 처리", notes = "고객의 주문을 취소 처리합니다.")
	@RequestMapping(value = "/setOrderCancel", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "주문취소 처리 결과")})
	public RestResponse<?> setOrderCancel(@Valid @RequestBody MypageOrderClaimSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("setOrderCancel svo : {}", svo.toString());
		checkValidation(bindingResult);

		if (mypageOrderService.setOrderCancel(svo)) {
			return new RestResponse<>(HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}

	@ApiOperation(value = "반품신청 처리", notes = "고객의 반품신청을 처리합니다.")
	@RequestMapping(value = "/setOrderReturn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "반품신청 처리 결과")})
	public RestResponse<?> setOrderReturn(@Valid @RequestBody MypageOrderClaimSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		if (mypageOrderService.setOrderReturn(svo)) {
			return new RestResponse<>(HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}

	@ApiOperation(value = "상담수정 처리", notes = "고객의 상담신청을 수정 처리합니다.")
	@RequestMapping(value = "/setCounselModify", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "상담수정 처리 결과")})
	public RestResponse<?> setCounselModify(@Valid @RequestBody MypageOrderClaimSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		if (mypageOrderService.setCounselModify(svo)) {
			return new RestResponse<>(HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}

	@ApiOperation(value = "상담취소 처리", notes = "고객의 상담신청을 취소 처리합니다.")
	@RequestMapping(value = "/setCounselCancel", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "상담취소 처리 결과")})
	public RestResponse<?> setCounselCancel(@Valid @RequestBody MypageOrderClaimSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		if (mypageOrderService.setCounselCancel(svo)) {
			return new RestResponse<>(HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}

	@ApiOperation(value = "e쿠폰 반품신청 처리", notes = "고객의 e쿠폰 반품신청을 처리합니다.")
	@RequestMapping(value = "/setOrderEcpnReturn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "e쿠폰 반품신청 처리 결과")})
	public RestResponse<?> setOrderEcpnReturn(@Valid @RequestBody MypageOrderClaimSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		return mypageOrderService.setOrderEcpnReturn(svo);
	}

	@ApiOperation(value = "비회원 주문조회 로그인 처리", notes = "비회원 주문조회 로그인을 처리합니다.", response = MypageOrderClaimSVO.class)
	@RequestMapping(value = "/getGuestOrder", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "비회원 주문조회 로그인 처리 결과")})
	public RestResponse<MypageOrderRVO> getGuestOrder(@Valid @RequestBody GuestOrderSVO svo,
													  BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		RestResponse<MypageOrderRVO> restResponse = new RestResponse<>();

		MypageOrderRVO mypageOrderRVO = mypageOrderService.getGuestOrder(svo);

		if (mypageOrderRVO != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(mypageOrderRVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("일치하는 주문 정보를 조회할 수 없습니다. 입력내용을 다시 확인해 주세요.");
		}
		return restResponse;
	}

	@ApiOperation(value = "주문 영수증 조회", notes = "주문 영수증 조회를 처리합니다.", response = MypageOrderCashReceiptSVO.class)
	@RequestMapping(value = "/getOrderReceipt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "주문 영수증 조회 처리 결과")})
	public RestResponse<?> getOrderReceipt(@Valid @RequestBody MypageOrderCashReceiptSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		RestResponse<MypageOrderCashReceiptRVO> restResponse = new RestResponse<>();

		MypageOrderCashReceiptRVO rvo = mypageOrderService.getOrderReceipt(svo);

		if (rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("주문 영수증 조회 처리 결과가 존재하지 않습니다.");
		}
		return restResponse;
	}

	@ApiOperation(value = "현금영수증 출력", notes = "현금영수증 출력을 처리합니다.", response = MypageOrderCashReceiptSVO.class)
	@RequestMapping(value = "/showCashReceipt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "현금영수증 출력 처리 결과")})
	public RestResponse<?> showCashReceipt(@Valid @RequestBody MypageOrderCashReceiptSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		RestResponse<MypageOrderCashReceiptRVO> restResponse = new RestResponse<>();

		MypageOrderCashReceiptRVO rvo = mypageOrderService.showCashReceipt(svo);

		if (rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("주문 영수증 조회 처리 결과가 존재하지 않습니다.");
		}
		return restResponse;
	}

	@ApiOperation(value = "현금영수증 출력 상세조회", notes = "현금영수증 출력 상세조회를 처리합니다.", response = MypageOrderCashReceiptSVO.class)
	@RequestMapping(value = "/showDetailCashReceipt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "현금영수증 출력 상세조회 처리 결과")})
	public RestResponse<?> showDetailCashReceipt(@Valid @RequestBody MypageOrderCashReceiptSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		RestResponse<MypageOrderInfoReceiptRVO> restResponse = new RestResponse<>();

		MypageOrderInfoReceiptRVO rvo = mypageOrderService.showDetailCashReceipt(svo);

		if (rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("주문 영수증 조회 처리 결과가 존재하지 않습니다.");
		}
		return restResponse;
	}

	@ApiOperation(value = "현금영수증 신청번호 변경 처리", notes = "현금영수증 신청번호 변경 처리합니다.")
	@RequestMapping(value = "/modifyCashReceipt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "현금영수증 신청번호 변경 결과")})
	public RestResponse<?> modifyCashReceipt(@Valid @RequestBody MypageOrderCashReceiptSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		if (mypageOrderService.modifyCashReceipt(svo)) {
			return new RestResponse<>(HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}

	@ApiOperation(value = "개인통관부호 변경 처리", notes = "개인통관부호 변경 처리합니다.")
	@RequestMapping(value = "/modifyIndvIhrtCuclMark", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "개인통관부호 변경 결과")})
	public RestResponse<?> modifyIndvIhrtCuclMark(@Valid @RequestBody MypageOrderDetailSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		if (mypageOrderService.modifyIndvIhrtCuclMark(svo)) {
			return new RestResponse<>(HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}

	@ApiOperation(value = "선물 수령일 경과 자동 취소 처리", notes = "고객의 주문을 취소 처리합니다.")
	@RequestMapping(value = "/setGiftOrderCancel", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "선물 수령일 경과 자동 취소 처리 결과")})
	public RestResponse<?> setGiftOrderCancel(@Valid @RequestBody MypageOrderClaimSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		try {
			if (mypageOrderService.setGiftOrderCancel(svo)) {
				return new RestResponse<>(HttpStatus.OK, messageSource);
			} else {
				return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
			}
		} catch (Exception e) {
			// TODO: handle exception
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}

	@ApiOperation(value = "EMC CS코드 세분화 조회", notes = "EMC CS코드 세분화 조회", response = MypageCodeRVO.class)
	@RequestMapping(value = "/getClaimReasonCodeDetailList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "EMC CS코드 세분화 조회", response = MypageCodeRVO.class)})
	@ResponseBody
	public RestResponse<List<MypagePrdClaimCodeList>> getClaimReasonCodeDetailList(@RequestBody MypageOrderClaimCodeSVO svo) throws RestException {
		RestResponse<List<MypagePrdClaimCodeList>> restResponse = new RestResponse<>();

		List<MypagePrdClaimCodeList> mypageCodeRVO = mypageOrderService.getClaimReasonCodeDetailList(svo);

		if (mypageCodeRVO != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(mypageCodeRVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("CS분류관리마스터 코드가 존재하지 않습니다.");
		}
		return restResponse;
	}

	@ApiOperation(value = "e쿠폰 발송실패 목록 조회", notes = "e쿠폰 발송실패 목록을 조회합니다.", response = PagingVO.class)
	@RequestMapping(value = "/getFailSMSList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "e쿠폰 발송실패 결과목록", response = PagingVO.class)})
	@ResponseBody
	public RestResponse<PagingVO<MypageFailSmsRVO>> getFailSMSList(@Valid @RequestBody MypageOrderSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		RestResponse<PagingVO<MypageFailSmsRVO>> restResponse = new RestResponse<>();

		PagingVO<MypageFailSmsRVO> pagingVO = mypageOrderService.getFailSMSList(svo);

		if (pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(pagingVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("e쿠폰 발송실패 목록이 존재하지 않습니다.");
		}
		return restResponse;
	}

	@ApiOperation(value = "e쿠폰 예약발송일시 수정", notes = "e쿠폰 예약발송일시를 수정합니다.", response = PagingVO.class)
	@RequestMapping(value = "/updateReserveDate", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "e쿠폰 예약발송 성공여부", response = PagingVO.class)})
	@ResponseBody
	public RestResponse<?> updateReserveDate(@Valid @RequestBody MypageECouponDateSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("updateReserveDate svo: " + svo.toString());
		checkValidation(bindingResult);

		try {
			if (mypageOrderService.updateReserveDate(svo)) {
				return new RestResponse<>(HttpStatus.OK, messageSource);
			} else {
				return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}


	}

	@ApiOperation(value = "기프티쇼 상품 발송 실패 엑셀다운로드 리스트 조회", notes = "기프티쇼 상품 발송 실패 엑셀다운로드 대상의 리스트를 조회 합니다.", response = MypageFailSmsRVO.class)
	@RequestMapping(value = "/getFailSMSExcelList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "기프티쇼 상품 발송 실패 엑셀다운로드 리스트", response = MypageFailSmsRVO.class)})
	@ResponseBody
	public RestResponse<List<MypageFailSmsRVO>> getFailSMSExcelList(@Valid @RequestBody MypageOrderDetailSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		RestResponse<List<MypageFailSmsRVO>> restResponse = new RestResponse<>();

		List<MypageFailSmsRVO> list = mypageOrderService.getFailSMSExcelList(svo);

		if (list != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(list);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("기프티쇼 상품 발송 실패 목록이 존재하지 않습니다.");
		}
		return restResponse;
	}

	@ApiOperation(value = "현금영수증조회", notes = "현금영수증을 조회합니다.")
	@RequestMapping(value = "/selectOrderCashReceipt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "개인통관부호 변경 결과")})
	public RestResponse<?> selectOrderCashReceipt(@RequestBody MypageOrderCashReceiptSVO svo)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		List<MypageOrderInfoReceiptRVO> rList = mypageOrderService.selectOrderCashReceipt(svo);
		if (rList != null && !rList.isEmpty()) {
			return new RestResponse<>(rList,HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}

	@ApiOperation(value = "반품취소 처리", notes = "고객의 반품신청을 취소 처리합니다.")
	@RequestMapping(value = "/saveOrderReturnCancel", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "반품취소 처리 결과")})
	public RestResponse<?> saveOrderReturnCancel(@Valid @RequestBody MypageOrderClaimSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		if (mypageOrderService.saveOrderReturnCancel(svo)) {
			return new RestResponse<>(HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}

    @ApiOperation(value = "반품 배송 현황 조회", notes = "반품 신청 건의 배송 현황을 조회합니다,")
    @RequestMapping(value = "/getOrderReturnDeliveryInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "반품 배송 현황 조회 결과")
    })
    public RestResponse<?> getOrderReturnDeliveryInfo(@RequestBody MypageOrderDeliveryStatusInfoSVO svo) throws RestException {
        LOG.info("svo: " + svo.toString());
        try {
            MypageOrderDeliveryDetailsRVO rvo = mypageOrderService.getOrderReturnDeliveryInfo(svo);
            LOG.info("반품 배송 현황 조회 결과 ::: " + rvo.toString());
            if (rvo != null) {
                return new RestResponse<>(rvo,HttpStatus.OK, messageSource);
            } else {
                return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

    }

    @ApiOperation(value = "교환 배송 현황 조회", notes = "교환 회수 상품과 교환 배송 상품의 배송 현황을 조회합니다,")
    @RequestMapping(value = "/getOrderExchangeDeliveryInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "교환 회수/배송 상품 배송 현황 조회 결과")
    })
    public RestResponse<?> getOrderExchangeDeliveryInfo(@RequestBody MypageOrderDeliveryStatusInfoSVO svo) throws RestException {
        LOG.info("svo: " + svo.toString());

        try {
            MypageOrderDeliveryDetailsRVO rvo = mypageOrderService.getOrderExchangeDeliveryInfo(svo);
            LOG.info("교환 배송 현황 조회 결과 ::: " + rvo.toString());
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
}
