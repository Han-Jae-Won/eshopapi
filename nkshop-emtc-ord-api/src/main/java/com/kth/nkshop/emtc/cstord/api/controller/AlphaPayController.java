package com.kth.nkshop.emtc.cstord.api.controller;

import javax.validation.Valid;

import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.domain.alphaPay.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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
import com.kth.nkshop.emtc.cstord.api.service.AlphaPayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointRVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/api/alphaPay")
@Api(value = "/alphaPay", description = "알파페이")
public class AlphaPayController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(AlphaPayController.class);

	@Autowired
    private AlphaPayService alphaPayService;

	@ApiOperation(value = "알파페이 결제수단 리스트 조회", notes = "알파페이 결제수단 리스트 조회", response = SavePointRVO.class)
	@RequestMapping(value = "/getAlphaPayList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
		@ApiResponse(code = 200, message = "알파페이 결제수단 리스트 조회", response = SavePointRVO.class)
	})
	@ResponseBody
	public RestResponse<OrderAlphaPayPayInfosRVO> getAlphaPayList(@Valid @RequestBody AlphaPayPayinfosSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);
		OrderAlphaPayPayInfosRVO rvo = alphaPayService.getAlphaPayList(svo);
		RestResponse<OrderAlphaPayPayInfosRVO> restResponse = new RestResponse<OrderAlphaPayPayInfosRVO>();

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		}else{
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "미동의 약관 조회", notes = "customerKey에 해당하는 고객이 브랜드페이 사용 약관에 동의했는지 조회합니다. Basic 인증 방식을 사용합니다.", response = AlphaPayTermsSVO.class)
	@RequestMapping(value = "/terms", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
		@ApiResponse(code = 200, message = "미동의 약관 조회", response = AlphaPayTermsRVO.class)
	})
	@ResponseBody
	public RestResponse<List<AlphaPayTermsRVO>> terms(@Valid @RequestBody AlphaPayTermsSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<List<AlphaPayTermsRVO>> restResponse = new RestResponse<>();
		List<AlphaPayTermsRVO> rvo = alphaPayService.terms(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	/* (06-10 수정전)
	@ApiOperation(value = "약관동의", notes = "동의가 필요한 약관 ID의 배열과 customerKey를 보내서 customerKey에 해당하는 고객의 약관 동의를 진행합니다. Basic 인증 방식을 사용합니다. * 미동의 약관 조회 API로 동의해야 하는 약관 정보를 확인한 뒤 사용하세요.", response = AlphaPayAgreeSVO.class)
	@RequestMapping(value = "/terms/agree", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "약관동의", response = AlphaPayTermsRVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayAgreeRVO> agree(@Valid @RequestBody AlphaPayAgreeSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayAgreeRVO> restResponse = new RestResponse<>();
		AlphaPayAgreeRVO rvo = alphaPayService.agree(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}*/

	@ApiOperation(value = "약관동의", notes = "동의가 필요한 약관 ID의 배열과 customerKey를 보내서 customerKey에 해당하는 고객의 약관 동의를 진행합니다. Basic 인증 방식을 사용합니다. * 미동의 약관 조회 API로 동의해야 하는 약관 정보를 확인한 뒤 사용하세요.", response = AlphaPayAgreeSVO.class)
	@RequestMapping(value = "/terms/agree", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "약관동의", response = AlphaPayTermsRVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayAgreeRVO> agree(@Valid @RequestBody AlphaPayAgreeSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayAgreeRVO> restResponse = new RestResponse<>();
		AlphaPayAgreeRVO rvo = alphaPayService.agree(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "브랜드페이 회원가입", notes = "신규 브랜드페이 회원을 내부 테이블에 저장합니다.", response = AlphaPayCstCtlVO.class)
	@RequestMapping(value = "/customerJoin", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "브랜드페이 회원 가입", response = AlphaPayCstCtlVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayCstCtlVO> customerJoin(@Valid @RequestBody AlphaPayCstCtlVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayCstCtlVO> restResponse = new RestResponse<>();
		AlphaPayCstCtlVO rvo = alphaPayService.mergeBrndPayCtl(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "AccessToken 발급", notes = "사용자를 식별하는 Access Token을 발급 받을 수 있습니다. Basic 인증 방식을 사용합니다.", response = AlphaPayAgreeSVO.class)
	@RequestMapping(value = "/authorizations/accessToken", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "AccessToken 발급", response = AlphaPayAccessTokenRVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayAccessTokenRVO> accessToken(@Valid @RequestBody AlphaPayAccessTokenSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayAccessTokenRVO> restResponse = new RestResponse<>();
		AlphaPayAccessTokenRVO rvo = alphaPayService.accessToken(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "SecretKey로 결제수단 조회", notes = "사용자가 등록한 결제수단을 조회합니다. Basic 인증 방식을 사용합니다.", response = AlphaPayCommonSVO.class)
	@RequestMapping(value = "/payments/methods/secretKey", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "SecretKey 발급", response = AlphaPayAccessTokenRVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayMethodRVO> methodsSecretKey(@Valid @RequestBody AlphaPayCommonSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayMethodRVO> restResponse = new RestResponse<>();
		AlphaPayMethodRVO rvo = alphaPayService.methodsSecretKey(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "마이페이지 대표결제수단 상위 정렬 후 반환", notes = "마이페이지 대표결제수단 상위 정렬 후 반환", response = AlphaPayCommonSVO.class)
	@RequestMapping(value = "/orderByMnsList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "마이페이지 대표결제수단 상위 정렬 후 반환", response = AlphaPayAccessTokenRVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayMethodRVO> orderByMnsList(@Valid @RequestBody AlphaPayCommonSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayMethodRVO> restResponse = new RestResponse<>();
		AlphaPayMethodRVO rvo = alphaPayService.orderByMnsList(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	/**
	 * 주문서 대표결제수단 상위 정렬 후 반환
	 */
	@ApiOperation(value = "주문서 페이지에서 대표 결제수단 저장 후 대표결제수단 정렬하여 반환", notes = "주문서 페이지에서 대표 결제수단 저장 후 대표결제수단 정렬하여 반환합니다.")
	@RequestMapping(value = "/orderByMnsListOrder", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "주문서 페이지에서 대표 결제수단 저장 후 대표결제수단 정렬하여 반환")
	})
	@ResponseBody
	public RestResponse<List<Map<String, Object>>> orderByMnsListOrder(@Valid @RequestBody AlphaPayCommonSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<List<Map<String, Object>>> restResponse = new RestResponse<>();
		List<Map<String, Object>> list = alphaPayService.orderByMnsListOrder(svo);

		if(list != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(list);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "대표 결제수단 저장", notes = "사용자의 대표 결제수단을 저장합니다.", response = AlphaPayMnsCtlVO.class)
	@RequestMapping(value = "/mns/save", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "대표 결제수단 저장", response = AlphaPayMnsCtlVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayMnsCtlVO> mnsSave(@Valid @RequestBody AlphaPayMnsCtlVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayMnsCtlVO> restResponse = new RestResponse<>();
		AlphaPayMnsCtlVO rvo = alphaPayService.mnsSave(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "대표 결제수단 조회", notes = "사용자의 대표 결제수단을 조회합니다.", response = AlphaPayMnsCtlVO.class)
	@RequestMapping(value = "/mns", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "대표 결제수단 조회", response = AlphaPayMnsCtlVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayMnsCtlVO> mnsInfo(@Valid @RequestBody AlphaPayMnsCtlVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayMnsCtlVO> restResponse = new RestResponse<>();
		AlphaPayMnsCtlVO rvo = alphaPayService.mnsInfo(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "원터치 결제 사용 여부 변경", notes = "원터치페이 설정창에 진입하지 않고 바로 끄거나 켤 때 사용합니다.", response = AlphaPayCstCtlVO.class)
	@RequestMapping(value = "/toggleOneTouchPay", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "원터치 결제 사용 여부 변경", response = AlphaPayMethodRVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayCstCtlVO> toggleOneTouchPay(@Valid @RequestBody AlphaPayCstCtlVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayCstCtlVO> restResponse = new RestResponse<>();
		AlphaPayCstCtlVO rvo = alphaPayService.toggleOneTouchPay(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "생체여부 결제 사용 여부 변경", notes = "결제 시 비밀번호 입력 대신 생체 인증을 사용합니다", response = AlphaPayCstCtlVO.class)
	@RequestMapping(value = "/bioCrtfUseYn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "원터치 결제 사용 여부 변경", response = AlphaPayMethodRVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayCstCtlVO> bioCrtfUseYn(@Valid @RequestBody AlphaPayCstCtlVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayCstCtlVO> restResponse = new RestResponse<>();
		AlphaPayCstCtlVO rvo = alphaPayService.bioCrtfUseYn(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "결제승인", notes = "paymentKey에 해당하는 결제를 인증하고 승인합니다. Basic 인증 방식을 사용합니다. * 결제 승인 엔드포인트가 /v1/brandpay/payments/{paymentKey}에서 /v1/brandpay/payments/confirm으로 변경되었습니다. 이전 엔드포인트는 사용을 권장하지 않습니다..", response = AlphaPayPaymentSVO.class)
	@RequestMapping(value = "/payments/confirm", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "결제승인", response = AlphaPayPaymentRVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayPaymentRVO> paymentConfirm(@Valid @RequestBody AlphaPayPaymentSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayPaymentRVO> restResponse = new RestResponse<>();
		AlphaPayPaymentRVO rvo = alphaPayService.paymentConfirm(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "결제취소", notes = "승인된 결제를 paymentKey로 취소합니다.", response = AlphaPayPaymentSVO.class)
	@RequestMapping(value = "/payments/cancel", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "결제취소", response = AlphaPayPaymentRVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayPaymentRVO> paymentCancel(@Valid @RequestBody AlphaPayCancleSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayPaymentRVO> restResponse = new RestResponse<>();
		AlphaPayPaymentRVO rvo = alphaPayService.paymentCancel(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "회원 탈퇴 처리", notes = "회원 탈퇴 즉시 전체 결제수단이 삭제됩니다. Bearer 인증 방식을 사용합니다.", response = AlphaPayCommonSVO.class)
	@RequestMapping(value = "/customers/remove", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "약관동의", response = AlphaPayWithdrawRVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayWithdrawRVO> customerRemove(@Valid @RequestBody AlphaPayCommonSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayWithdrawRVO> restResponse = new RestResponse<>();
		AlphaPayWithdrawRVO rvo = alphaPayService.customerRemove(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "카드 결제수단 삭제", notes = "methodKey를 이용해서 결제수단으로 등록되어 있는 카드를 삭제합니다. Bearer 인증 방식을 사용합니다.", response = AlphaPayCommonSVO.class)
	@RequestMapping(value = "/payments/methods/card/remove", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "카드 결제수단 삭제", response = AlphaPayCardRVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayCardRVO> cardRemove(@Valid @RequestBody AlphaPayCommonSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayCardRVO> restResponse = new RestResponse<>();
		AlphaPayCardRVO rvo = alphaPayService.cardRemove(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "계좌 결제수단 삭제", notes = "methodKey를 이용해서 결제수단으로 등록되어 있는 계좌를 삭제합니다. 삭제된 계좌 정보를 담은 객체가 돌아옵니다. Bearer 인증 방식을 사용합니다.", response = AlphaPayCommonSVO.class)
	@RequestMapping(value = "/payments/methods/account/remove", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "계좌 결제수단 삭제", response = AlphaPayBankAccountRVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayBankAccountRVO> accountRemove(@Valid @RequestBody AlphaPayCommonSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayBankAccountRVO> restResponse = new RestResponse<>();
		AlphaPayBankAccountRVO rvo = alphaPayService.accountRemove(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "카드 혜택 조회", notes = "카드사별 혜택을 조회합니다. 즉시 할인, 무이자, 카드 포인트 정보가 내려갑니다. Basic 인증 방식을 사용합니다.", response = AlphaPayCommonSVO.class)
	@RequestMapping(value = "/promotions/card", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "카드 혜택 조회", response = AlphaPayCardPromotionRVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayCardPromotionRVO> promotionCards(@Valid @RequestBody AlphaPayCommonSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayCardPromotionRVO> restResponse = new RestResponse<>();
		AlphaPayCardPromotionRVO rvo = alphaPayService.promotionCards(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "현금영수증 발급 설정", notes = "고객의 현금영수증 발급 여부를 설정합니다.", response = AlphaPayCstCtlVO.class)
	@RequestMapping(value = "/saveCashReceipt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "카드 혜택 조회", response = AlphaPayCstCtlVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayCstCtlVO> saveCashReceipt(@Valid @RequestBody AlphaPayCstCtlVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayCstCtlVO> restResponse = new RestResponse<>();
		AlphaPayCstCtlVO rvo = alphaPayService.saveCashReceipt(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "알파페이 키 조회", notes = "결제수단 속성에 알맞는 알파페이 키를 조회한다", response = AlphaPayGetKeySVO.class)
	@RequestMapping(value = "/getAlphaPayKey", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "알파페이 키 조회", response = AlphaPayGetKeyRVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayGetKeyRVO> getAlphaPayKey(@Valid @RequestBody AlphaPayGetKeySVO svo, BindingResult bindingResult) throws RestException {
		checkValidation(bindingResult);

		RestResponse<AlphaPayGetKeyRVO> restResponse = new RestResponse<>();
		AlphaPayGetKeyRVO rvo = alphaPayService.getAlphaPayKey(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "알파페이 Mid로 키 조회", notes = "Mid에 맞는 알파페이 시크릿 키를 조회한다", response = AlphaPayGetKeySVO.class)
	@RequestMapping(value = "/getAlphaPayKeyForMid", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "알파페이 Mid로 키 조회", response = Map.class)
	})
	@ResponseBody
	public RestResponse<Map<String, String>> getAlphaPayKeyForMid(@Valid @RequestBody String mid, BindingResult bindingResult) throws RestException {
		checkValidation(bindingResult);

		RestResponse<Map<String, String>> restResponse = new RestResponse<>();
		Map<String, String> rvo = alphaPayService.getAlphaPayKeyForMid(mid);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "기존 알파페이 회원 조회", notes = "기존 알파페이 회원을 내부 테이블에서 조회합니다.", response = AlphaPaySchMemSVO.class)
	@RequestMapping(value = "/getAlphaPayCtl", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "기존 알파페이 회원 조회", response = AlphaPayCustomerInfoRVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayCustomerInfoRVO> getAlphaPayCtl(@Valid @RequestBody AlphaPaySchMemSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayCustomerInfoRVO> restResponse = new RestResponse<>();
		AlphaPayCustomerInfoRVO rvo = alphaPayService.getAlphaPayCtl(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "브랜드페이 회원 조회", notes = "신규 브랜드페이 회원을 내부 테이블에서 조회합니다.", response = AlphaPayCstCtlVO.class)
	@RequestMapping(value = "/getBrandPayCtl", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "기존 알파페이 회원 조회", response = AlphaPayCstCtlVO.class)
	})
	@ResponseBody
	public RestResponse<AlphaPayCstCtlVO> getBrandPayCtl(@Valid @RequestBody AlphaPayCstCtlVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<AlphaPayCstCtlVO> restResponse = new RestResponse<>();
		AlphaPayCstCtlVO rvo = alphaPayService.getBrandPayCtl(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "장애상태 조회", notes = "알파페이 장애상태 조회", response = String.class)
	@RequestMapping(value = "/getAlphaPayPssYN", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "알파페이 장애상태 조회", response = String.class)
	})
	@ResponseBody
	public RestResponse<String> getAlphaPayPssYN(@Valid @RequestBody String svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<String> restResponse = new RestResponse<>();
		String rvo = alphaPayService.getAlphaPayPssYN(svo);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "중복거래체크", notes = "알파페이 중복거래체크", response = String.class)
	@RequestMapping(value = "/dupOrderChk", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "알파페이 중복거래체크", response = String.class)
	})
	@ResponseBody
	public RestResponse<String> dupOrderChk(@Valid @RequestBody String orderId, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<String> restResponse = new RestResponse<>();
		String rvo = alphaPayService.dupOrderChk(orderId);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}
}
