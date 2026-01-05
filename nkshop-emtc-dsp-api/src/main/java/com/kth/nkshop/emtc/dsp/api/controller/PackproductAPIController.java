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

package com.kth.nkshop.emtc.dsp.api.controller;

import java.time.LocalDateTime;
import java.util.List;

import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.dsp.product.ProductMetaRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMetaSVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.StopWatch;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackGoodsAssessmentListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackcomponentProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.dsp.api.service.PackproductService;
import com.kth.nkshop.emtc.dsp.api.service.impl.PackproductServiceImpl;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 팩상품 API 컨트롤러
 *
 * @author removealot
 * @since 2019. 1. 28.
 * @version
 * @see
 *
 *      <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 1. 28.  removealot  최초 생성
 * 2019. 2. 26.   removealot  클래스명 변경
 *      </pre>
 */
@RestController
@RequestMapping(value = "/api/packproduct")
@Api(value = "/packproduct", description = "팩상품")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class PackproductAPIController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(PackproductAPIController.class);
//	@Autowired
//	private ProductService productService;
	@Autowired
	private PackproductService packproductService;



	@PostMapping("/packproductMetaInfo")
	public RestResponse<ProductMetaRVO> packproductMetaInfo(@Valid @RequestBody ProductMetaSVO metaSvo) {
		RestResponse<ProductMetaRVO> restResponse = new RestResponse<>();

		if (metaSvo.getPrdId() != null && metaSvo.getPrdId().length() > 7) {
			LOG.info("팩상품ID 길이 초과 ({}자리): {}", metaSvo.getPrdId().length(), metaSvo.getPrdId());

			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품정보가 존재하지 않습니다: 팩상품ID는 7자리를 넘을 수 없습니다.");
			restResponse.setData(null);

			return restResponse;
		}

		ProductMetaRVO rvo = packproductService.getPackproductMetaInfo(metaSvo);

		if (rvo == null) {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품정보가 존재하지 않습니다.");
			return restResponse;
		} else {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		}

		return restResponse;
	}


	/**
	 * 팩상품 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 13.
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "팩상품 조회", notes = "팩상품 조회 API", response = Boolean.class)
	@RequestMapping(value = "/packproduct", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = PackproductRVO.class) })
	@ResponseBody
	public RestResponse<PackproductRVO> packproduct(@Valid @RequestBody PackproductSVO svo, BindingResult bindingResult)
			throws RestException {
		StopWatch watch = new StopWatch();
		watch.start();
		
		checkValidation(bindingResult);

		PackproductRVO rvo = null;

		if (svo.getPkprdId() != null && svo.getPkprdId().length() > 7) {
			LOG.info("팩상품ID 길이 초과 ({}자리): {}", svo.getPkprdId().length(), svo.getPkprdId());

			RestResponse<PackproductRVO> restResponse = new RestResponse<>();
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품정보가 존재하지 않습니다: 팩상품ID는 7자리를 넘을 수 없습니다.");
			restResponse.setData(rvo);

			watch.stop();
			return restResponse;
		}

		// 현재 시각
		LocalDateTime now = LocalDateTime.now();

		try {
			rvo = packproductService.getPackproduct(ClientMediaType.valueOfIAESafe(svo.getClientMediaType()), now, svo);
		}catch (Exception e){
			// 2023-03-28 :: 원인 파악용 로그 기록
			LOG.error("팩상품 정보 조회 중 오류", e);
			throw e;	// 다시 에러..
		}
		RestResponse<PackproductRVO> restResponse = new RestResponse<PackproductRVO>();

		if (rvo == null) {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품정보가 존재하지 않습니다.");
			return restResponse;
		} else {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		}
		
		watch.stop();
		LOG.debug("packProduct running time(ms): {} packId: {}", watch.getTotalTimeMillis(), svo.getPkprdId());
		return restResponse;
	}
	
	/**
	 * 팩 구성상품 정보 조회
	 * 
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 4.
	 */
	@ApiOperation(value = "팩 구성상품 정보 조회", notes = "팩을 구성하는 상품들의 정보 조회", response = Boolean.class)
	@RequestMapping(value = "/packcomponentProductList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<List<ProductWithRelevantInfoRVO>> packcomponentProductList(@Valid @RequestBody PackcomponentProductListSVO svo,
			BindingResult bindingResult) throws RestException {
		StopWatch watch = new StopWatch();
		watch.start();

		checkValidation(bindingResult);

		// 현재 시각
		LocalDateTime now = LocalDateTime.now();

		List<ProductWithRelevantInfoRVO> rvo = packproductService.getProductListByPackproductId(svo.getPkprdId(), svo.getExcludePrdId(),
				ClientMediaType.valueOfIAESafe(svo.getClientMediaType()), now, svo.getSessionCstClsfCd(), svo.getCstId());

		RestResponse<List<ProductWithRelevantInfoRVO>> restResponse = new RestResponse<List<ProductWithRelevantInfoRVO>>();
		if (rvo == null) {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품 기술서 목록이 존재하지 않습니다.");
		} else {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		}

		watch.stop();
		LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
		return restResponse;
	}
	
	@ApiOperation(value = "팩상품 상품평 조회", notes = "팩상품 상품평을 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/getPackGoodsAssessmentList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = GoodsAssessmentRVO.class) })
	@ResponseBody
	public RestResponse<PagingVO<GoodsAssessmentRVO>> getPackGoodsAssessmentList(@Valid @RequestBody PackGoodsAssessmentListSVO svo,
			BindingResult bindingResult) throws RestException {

		checkValidation(bindingResult);

		PagingVO<GoodsAssessmentRVO> pagingVo = packproductService.getPackGoodsAssessmentList(svo);
		RestResponse<PagingVO<GoodsAssessmentRVO>> restResponse = new RestResponse<>();

		if (pagingVo != null && pagingVo.getList() != null && pagingVo.getList().size() > 0) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(pagingVo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품평정보가 존재하지 않습니다.");
		}
		return restResponse;
	}
	
	@ApiOperation(value = "팩상품 상품평count조회", notes = "팩상품 상품평count 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/getPackGdasCount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = GoodsAssessmentRVO.class) })
	@ResponseBody
	public RestResponse<Integer> getPackGoodsAssessmentCount(@Valid @RequestBody PackGoodsAssessmentListSVO svo,
			BindingResult bindingResult) throws RestException {

		checkValidation(bindingResult);

		int result = packproductService.getPackGoodsAssessmentCount(svo);
		RestResponse<Integer> restResponse = new RestResponse<>();

		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(result);
		return restResponse;
	}
	
	@ApiOperation(value = "팩상품 > 구성상품의 평점 목록 조회", notes = "팩상품 > 구성상품의 평점 목록을 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/getPackprdEvalScr", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductEvaluationScoreRVO.class) })
	@ResponseBody
	public RestResponse<List<ProductEvaluationScoreRVO>> getPackprdEvalScr(@Valid @RequestBody ProductEvaluationScoreSVO svo,
			BindingResult bindingResult) throws RestException {

		checkValidation(bindingResult);

		List<ProductEvaluationScoreRVO> list = packproductService.getPackprdEvalScr(svo);
		RestResponse<List<ProductEvaluationScoreRVO>> restResponse = new RestResponse<List<ProductEvaluationScoreRVO>>();

		if (list != null && list.size() > 0) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(list);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품평정보가 존재하지 않습니다.");
		}
		return restResponse;
	}

	@ApiOperation(value = "팩상품 전체 구성상품의 평점별 평점율 목록 조회", notes = "팩상품 전체 구성상품의 평점별 평점율 목록을 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/getPackEvalRatioScrList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductEvaluationScoreRVO.class) })
	@ResponseBody
	public RestResponse<List<GoodsAssessmentRVO>> getPackEvalRatioScrList(@Valid @RequestBody PackGoodsAssessmentListSVO svo,
			BindingResult bindingResult) throws RestException {

		checkValidation(bindingResult);

		List<GoodsAssessmentRVO> list = packproductService.getPackEvaluationRatioScoreList(svo);
		RestResponse<List<GoodsAssessmentRVO>> restResponse = new RestResponse<List<GoodsAssessmentRVO>>();

		if (list != null && list.size() > 0) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(list);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("팩상품 전체 구성상품의 평점별 평점율 목록 정보가 존재하지 않습니다.");
		}
		return restResponse;
	}
	
	@ApiOperation(value = "팩상품 전체 구성상품의 최대 평점율의 평점 개수 조회", notes = "팩상품 전체 구성상품의 최대 평점율의 평점 개수 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/getMaxPackEvaluationScoreCnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductEvaluationScoreRVO.class) })
	@ResponseBody
	public RestResponse<GoodsAssessmentRVO> getMaxPackEvaluationScoreCnt(@Valid @RequestBody PackGoodsAssessmentListSVO svo,
			BindingResult bindingResult) throws RestException {
		
		checkValidation(bindingResult);
		
		GoodsAssessmentRVO rvoRatio = packproductService.getMaxPackEvaluationScoreCnt(svo);
		RestResponse<GoodsAssessmentRVO> restResponse = new RestResponse<GoodsAssessmentRVO>();
		
		if (rvoRatio != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvoRatio);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("팩상품 전체 구성상품의 평점별 평점율 목록 정보가 존재하지 않습니다.");
		}
		return restResponse;
	}
	
	@ApiOperation(value = "팩상품 > 상품문의 개수 조회", notes = "팩상품 > 상품문의의 개수를 조회합니다.", response = Integer.class)
	@RequestMapping(value = "/getPackprdInqyCnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Integer.class) })
	@ResponseBody
	public RestResponse<Integer> getPackproductInquiryCnt(@Valid @RequestBody ProductInquirySVO svo, BindingResult bindingResult)
			throws RestException {
		checkValidation(bindingResult);
		RestResponse<Integer> restResponse = new RestResponse<>();
		Integer prdInqyCnt = packproductService.getPackproductInquiryCnt(svo);
		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(prdInqyCnt);
		return restResponse;
	}

	@ApiOperation(value = "팩상품 > 상품문의 조회", notes = "팩상품 > 상품문의를 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/getPackprdInqy", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<PagingVO<ProductInquiryRVO>> getPackproductInquiryList(@Valid @RequestBody ProductInquirySVO svo,
			BindingResult bindingResult) throws RestException {

		checkValidation(bindingResult);

		PagingVO<ProductInquiryRVO> pagingVo = packproductService.getPackproductInquiryList(svo);
		RestResponse<PagingVO<ProductInquiryRVO>> restResponse = new RestResponse<>();

		if (pagingVo != null && pagingVo.getList() != null && pagingVo.getList().size() > 0) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(pagingVo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품문의 정보가 존재하지 않습니다.");
		}
		return restResponse;
	}
	
	@ApiOperation(value = "팩상품 여부 조회", notes = "팩상품 여부를 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/isPack", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<Boolean> isPack(@Valid @RequestBody PackproductSVO svo, BindingResult bindingResult) throws RestException {
		StopWatch watch = new StopWatch();
		watch.start();
		
		checkValidation(bindingResult);

		if (svo.getPkprdId() != null && svo.getPkprdId().length() > 7) {
			LOG.info("팩상품ID 길이 초과 ({}자리): {}", svo.getPkprdId().length(), svo.getPkprdId());

			RestResponse<Boolean> restResponse = new RestResponse<>();
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(false);

			watch.stop();
			return restResponse;
		}
		
		boolean result = packproductService.isPack(svo);

		RestResponse<Boolean> restResponse = new RestResponse<Boolean>();
		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(result);

		watch.stop();
		return restResponse;
	}
}
