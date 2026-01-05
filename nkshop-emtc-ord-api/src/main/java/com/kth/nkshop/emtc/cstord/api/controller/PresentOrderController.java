package com.kth.nkshop.emtc.cstord.api.controller;

import java.util.List;

import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.cst.message.SMSSendRVO;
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
import com.kth.nkshop.emtc.cstord.api.service.PresentOrderService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliveryDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentCardImageRVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentCardImageSVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentCardThemeRVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentCardThemeSVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderInfoRVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderPrdSVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderSVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderSummaryRVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;


/**
* 선물주문조회
*
* @author mih
* @since 2021. 1. 20.
* @version 1.0.0
* @see
*
* <pre>
* << 개정이력(Modification information) >>
*
* 수정일                          수정자               수정내용
* ------------- --------- ------------
* 2021. 1. 20.      mih    최초작성
* </pre>
*/

@RestController
@RequestMapping(value = "/api/present")
@Api(value = "/api/present", description = "선물주문조회")
public class PresentOrderController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(PresentOrderController.class);
	@Autowired
    private MessageSource messageSource;
	
	@Autowired
	private PresentOrderService presentOrderService;

    @ApiOperation(value = "선물주문조회", notes = "선물주문조회",response = PresentOrderInfoRVO.class)
    @RequestMapping(value = "/main", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "선물주문조회",response = PresentOrderInfoRVO.class)})
    @ResponseBody
    public RestResponse<PresentOrderInfoRVO> getPresentOrderInfo(@Valid @RequestBody PresentOrderSVO svo, BindingResult bindingResult) throws RestException {
    	checkValidation(bindingResult);
    	
    	LOG.info(">>>>>>>>>ordId>>>>>:{}", svo.getOrdId());
    	PresentOrderInfoRVO rvo = presentOrderService.getPresentOrderInfo(svo);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } 
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }
    
    
    @ApiOperation(value = "배송지 입력시 배송가능한 주소인지 확인 ", notes = "배송지 입력시 배송가능한 주소인지 확인 - 추가배송비가 존재하거나, 배송불가지역 조회 ")
    @RequestMapping(value = "/checkPossibleDelivery", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
    	@ApiResponse(code = 200, message = "배송지 입력시 배송가능한 주소인지 확인 - 추가배송비가 존재하거나, 배송불가지역 조회 ")
    })
    @ResponseBody
    public RestResponse<?> checkPossibleDelivery(@Valid @RequestBody ChangeDeliveryDetailSVO deliverySVO, BindingResult bindingResult) throws RestException{
    	LOG.info("deliverySVO : " + deliverySVO);
    	checkValidation(bindingResult);
    	
    	presentOrderService.checkPossibleDelivery(deliverySVO);
    	return new RestResponse<>(HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "선물수락", notes = "선물수락처리")
    @RequestMapping(value = "/accept", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "선물수락처리")
    })
    @ResponseBody
    public RestResponse<?> accept(@Valid @RequestBody PresentOrderDeliverySVO deliverySVO, BindingResult bindingResult) throws RestException{
        LOG.info("deliverySVO : " + deliverySVO);
        checkValidation(bindingResult);
        presentOrderService.accept(deliverySVO);
        return new RestResponse<>(HttpStatus.OK, messageSource);
    }
    
	@ApiOperation(value = "선물거절", notes = "선물거절처리")
	@RequestMapping(value = "/refusal", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "주문취소 처리 결과") })
	public RestResponse<?> refusal(@Valid @RequestBody MypageOrderClaimSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		if (presentOrderService.refusal(svo)) {
			return new RestResponse<>(HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}

	@ApiOperation(value = "옵션변경처리", notes = "옵션변경처리")
	@RequestMapping(value = "/changeUntPrd", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "옵션변경처리") })
	public RestResponse<?> changeUntPrd(@Valid @RequestBody PresentOrderPrdSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);
		
		if (presentOrderService.changeUntPrd(svo)) {
			return new RestResponse<>(HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}
	
	@ApiOperation(value = "알림톡/SMS 재전송", notes = "알림톡/SMS 재전송")
	@RequestMapping(value = "/resendSms", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "알림톡/SMS 재전송") })
	public RestResponse<?> resendSms(@Valid @RequestBody PresentOrderSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		
		checkValidation(bindingResult);
		int resendCount = presentOrderService.resendSms(svo);
		
		if (resendCount > 0) {
			return new RestResponse<>(resendCount, HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}
	
	@ApiOperation(value = "선물주문요약조회(사은품)", notes = "선물주문요약조회(사은품)")
	@RequestMapping(value = "/getPresentOrderSummaryInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "선물주문요약조회(사은품)") })
	public RestResponse<?> getPresentOrderSummaryInfo(@Valid @RequestBody PresentOrderSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		
		checkValidation(bindingResult);
		PresentOrderSummaryRVO rvo = presentOrderService.getPresentOrderSummaryInfo(svo);
		
		if (rvo != null) {
			return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
		} else {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"선물 주문이 존재하지 않습니다.");
		}
	}


	@ApiOperation(value = "선물 카드 테마 조회 ", notes = "선물 카드 테마 조회 ")
	@RequestMapping(value = "/getPresentCardThemeList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "선물 카드 테마 조회 ") })
	public RestResponse<?> getPresentCardThemeList(@Valid @RequestBody PresentCardThemeSVO svo, BindingResult bindingResult)
			throws RestException {
		List<PresentCardThemeRVO> rvo = presentOrderService.getPresentCardThemeList(svo);

		if (rvo != null) {
			return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
		} else {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"선물 카드 이미지가 존재하지 않습니다.");
		}
	}

	@ApiOperation(value = "선물 카드 이미지 조회 ", notes = "선물 카드 이미지 조회 ")
	@RequestMapping(value = "/getPresentCardImgList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "선물 카드 이미지 조회 ") })
	public RestResponse<?> getPresentCardImgList(@Valid @RequestBody PresentCardImageSVO svo, BindingResult bindingResult)
			throws RestException {
		List<PresentCardImageRVO> rvo = presentOrderService.getPresentCardImgList(svo);
		
		if (rvo != null) {
			return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
		} else {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"선물 카드 이미지가 존재하지 않습니다.");
		}
	}

	@ApiOperation(value = "선물하기 short url 조회", notes = "선물하기 short url 조회")
	@RequestMapping(value = "/getPresentShortUrl", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "선물하기 short url 조회") })
	public RestResponse<?> getPresentShortUrl(@Valid @RequestBody String ordId, BindingResult bindingResult)
			throws RestException {
		String presentShortUrl = presentOrderService.getPresentShortUrl(ordId);
		
		if (presentShortUrl != null) {
			return new RestResponse<>(presentShortUrl, HttpStatus.OK, messageSource);
		} else {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"선물하기 short Url 조회가 실패되었습니다.");
		}
	}

	@ApiOperation(value = "SMS 템플릿 조회", notes = "SMS 템플릿 조회")
	@RequestMapping(value = "/getSmsTemplate", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "SMS 템플릿 조회") })
	public RestResponse<?> getSmsTemplate(@Valid @RequestBody PresentOrderSVO svo, BindingResult bindingResult)
			throws RestException {
		SMSSendRVO rvo = presentOrderService.getSmsTemplate(svo);

		if (rvo != null) {
			return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
		} else {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"SMS 템플릿 조회가 실패되었습니다.");
		}
	}

	@ApiOperation(value = "점유인증조회", notes = "점유인증조회",response = PresentOrderInfoRVO.class)
	@RequestMapping(value = "/getAuthPhoneNumber", method = RequestMethod.POST,
			consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({@ApiResponse(code = 200, message = "점유인증조회",response = PresentOrderInfoRVO.class)})
	@ResponseBody
	public RestResponse<PresentOrderInfoRVO> getAuthPhoneNumber(@Valid @RequestBody PresentOrderSVO svo, BindingResult bindingResult) throws RestException {
		checkValidation(bindingResult);

		LOG.info(">>>>>>>>>ordId>>>>>:{}", svo.getOrdId());
		PresentOrderInfoRVO rvo = presentOrderService.getAuthPhoneNumber(svo);

		if (rvo == null) {
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
		return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
	}

}
