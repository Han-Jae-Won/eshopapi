package com.kth.nkshop.emtc.cstord.api.controller;

import javax.validation.Valid;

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
import com.kth.nkshop.emtc.cstord.api.service.MypageTaxService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.BusinessInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.BusinessInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.DealSttOrdBscInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.TaxSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@RequestMapping("/api/mypage/tax")
@Api(value = "/mypage", description = "마이페이지")
@ApiResponses({ @ApiResponse(code = 500, message = "서버에러", response = ErrorResponse.class) })
public class MypageTaxController extends DefaultAPIController {

	private static final Logger LOG = LoggerFactory.getLogger(MypageTaxController.class);
	
	@Autowired
	private MessageSource messageSource;
	
	@Autowired
	MypageTaxService mypageTaxService;
	
	@ApiOperation(value = "사업자 번호로 정보 조회 ", notes = "사업자 번호로 정보를  조회합니다.", response = PagingVO.class)
	@RequestMapping(value = "/getBusinessInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "사업자 번호로 정보 조회", response = PagingVO.class) })
	@ResponseBody
	public RestResponse<BusinessInfoRVO> getBusinessInfo(@Valid @RequestBody BusinessInfoSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		BusinessInfoRVO rvo = mypageTaxService.getBusinessInfo(svo);
		return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
	}

	@ApiOperation(value = "사업자 정보 등록 ", notes = "사업자 정보 등록.", response = PagingVO.class)
	@RequestMapping(value = "/insertBusinessInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "사업자 정보 등록", response = PagingVO.class) })
	@ResponseBody
	public RestResponse<?> insertBusinessInfo(@Valid @RequestBody BusinessInfoSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);
		
		if (mypageTaxService.insertBusinessInfo(svo)) {
			return new RestResponse<>(HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}

	@ApiOperation(value = "사업자 정보 수정 ", notes = "사업자 정보 수정.", response = PagingVO.class)
	@RequestMapping(value = "/updateBusinessInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "사업자 정보 수정", response = PagingVO.class) })
	@ResponseBody
	public RestResponse<?> updateBusinessInfo(@Valid @RequestBody BusinessInfoSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);
		
		if (mypageTaxService.updateBusinessInfo(svo)) {
			return new RestResponse<>(HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}

	
	@ApiOperation(value = "거래증빙 서류 신청/조회 목록 조회", notes = "거래증빙 서류 신청/조회 목록을 조회합니다.", response = PagingVO.class)
	@RequestMapping(value = "/searchOrderTaxList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "거래증빙 서류 신청/조회 결과목록", response = PagingVO.class) })
	@ResponseBody
	public RestResponse<PagingVO<MypageOrderRVO>> searchOrdTaxinvcApplList(@Valid @RequestBody MypageOrderSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		RestResponse<PagingVO<MypageOrderRVO>> restResponse = new RestResponse<>();

		PagingVO<MypageOrderRVO> pagingVO = mypageTaxService.searchOrderTaxList(svo);

		if (pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(pagingVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("거래증빙 서류 신청/조회 목록이 존재하지 않습니다.");
		}
		return restResponse;
	}
	
	@ApiOperation(value = "세금계산서 신청 처리", notes = "세금계산서 신청 처리", response = PagingVO.class)
	@RequestMapping(value = "/insertTax", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "세금계산서 신청 처리", response = PagingVO.class) })
	@ResponseBody
	public RestResponse<?> insertTax(@Valid @RequestBody TaxSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);
		
		if (mypageTaxService.insertTax(svo)) {
			return new RestResponse<>(HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}

	@ApiOperation(value = "거래내역 조회", notes = "거래내역을 조회합니다.", response = MypageOrderRVO.class)
	@RequestMapping(value = "/getDealSttInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "거래내역 결과", response = MypageOrderRVO.class) })
	@ResponseBody
	public RestResponse<DealSttOrdBscInfoRVO> getDealSttInfo(@Valid @RequestBody MypageOrderDetailSVO svo,
			BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		RestResponse<DealSttOrdBscInfoRVO> restResponse = new RestResponse<>();

		DealSttOrdBscInfoRVO dealSttOrdBscInfoRVO = mypageTaxService.getDealSttInfo(svo);

		if (dealSttOrdBscInfoRVO != null && dealSttOrdBscInfoRVO.getDealSttOrdInfoList() != null
				&& dealSttOrdBscInfoRVO.getDealSttOrdInfoList().size() > 0) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(dealSttOrdBscInfoRVO);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상세주문내역이 존재하지 않습니다.");
		}
		return restResponse;
	}
	
	@ApiOperation(value = "거래명세서 이메일 발송", notes = "거래명세서 이메일 발송합니다.", response = PagingVO.class)
	@RequestMapping(value = "/orderDealSttEmail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "거래명세서 이메일 발송 결과", response = PagingVO.class) })
	@ResponseBody
	public RestResponse<?> orderDealSttEmail(@Valid @RequestBody PayTransVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);

		RestResponse<MypageOrderRVO> restResponse = new RestResponse<>();
		
		MypageOrderDetailSVO detailSvo = new MypageOrderDetailSVO();
		detailSvo.setCstId(svo.getCstId());
		detailSvo.setOrdId(svo.getOrdId());
		DealSttOrdBscInfoRVO dealSttOrdBscInfoRVO = mypageTaxService.getDealSttInfo(detailSvo);

		if (dealSttOrdBscInfoRVO != null && dealSttOrdBscInfoRVO.getDealSttOrdInfoList() != null
				&& dealSttOrdBscInfoRVO.getDealSttOrdInfoList().size() > 0) {
			boolean sucessYn = mypageTaxService.orderDealSttEmail(dealSttOrdBscInfoRVO, svo);
			
			if(sucessYn) {
				restResponse.setResultCode(HttpStatus.OK.toString());
			} else {
				restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			}
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상세주문내역이 존재하지 않습니다.");
		}
		return restResponse;
	}
}
