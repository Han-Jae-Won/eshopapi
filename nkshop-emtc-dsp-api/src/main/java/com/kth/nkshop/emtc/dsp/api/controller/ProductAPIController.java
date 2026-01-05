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

import static com.kth.nkshop.emc.common.util.CodeConstants.YN_N;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.dsp.gdas.GdasRmdRequest;
import com.kth.nkshop.emtc.domain.dsp.product.*;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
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
import com.kth.nkshop.emc.common.tvapp.util.Constants;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.gdas.GdasCstShtfRequest;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.dsp.api.service.PackproductService;
import com.kth.nkshop.emtc.dsp.api.service.ProductService;
import com.kth.nkshop.emtc.dsp.api.service.UnitProductService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명]
 *
 * @author JoHyunChul
 * @since 2018. 12. 11.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 11.    JoHyunChul        최초작성
 * 2019. 2. 26.   removealot  클래스명 변경
 *      </pre>
 */
@RestController
@RequestMapping(value = "/api/product")
@Api(value = "/product", description = "상품")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class ProductAPIController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(ProductAPIController.class);
	@Autowired
	private MessageSource messageSource;

	@Autowired
	ProductService productService;
	@Autowired
	UnitProductService unitService;
	@Autowired
	private PackproductService packproductService;

	private boolean isBlank(String str) {
		return org.apache.commons.lang3.StringUtils.isBlank(str);
	}

	@SuppressWarnings("unused")
	private boolean isNotBlank(String str) {
		return org.apache.commons.lang3.StringUtils.isNotBlank(str);
	}


	@PostMapping("/productMetaInfo")
	public RestResponse<ProductMetaRVO> productMetaInfo(@Valid @RequestBody ProductMetaSVO metaSvo) {
		RestResponse<ProductMetaRVO> restResponse = new RestResponse<>();

		// 1. 유효한 상품 확인
		ProductMasterRVO prdMVo = productService.getDisplayProductIdInfo(metaSvo.getPrdId());

		if (prdMVo == null) {
			restResponse.setResultCode(Constants.PRODUCT_NOT_REGISTERED);
			restResponse.setResultMessage("해당 상품은 등록되지 않은 상품입니다. 상품 확인 후 서비스 이용해 주시기 바랍니다.");

			return restResponse;
		}

		// 2. 상품 조회 (상품명, 상품이미지)
		String dpPrdId = prdMVo.getDpPrdId();
		metaSvo.setDpPrdId(dpPrdId);
		ProductMetaRVO rvo = productService.getProductMeta(metaSvo);

		if (rvo == null) {
			switch (prdMVo.getSlStsCd()) {
				case Constants.PRODUCT_SALE_READY_CD:
					restResponse.setResultCode(Constants.PRODUCT_SALE_READY);
					restResponse.setResultMessage("상품 판매 준비중입니다.");
					return restResponse;
				case Constants.PRODUCT_SALE_END_CD:
					restResponse.setResultCode(Constants.PRODUCT_SALE_END);
					restResponse.setResultMessage("상품 판매가 종료되었습니다. 더 좋은 상품으로 찾아뵙겠습니다.");
					return restResponse;
				case Constants.PRODUCT_SALE_STOP_CD:
					restResponse.setResultCode(Constants.PRODUCT_SALE_STOP);
					restResponse.setResultMessage("상품 판매가 중단되었습니다. 주문할 수 없는 상품입니다.");
					return restResponse;
				default:
					restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
					restResponse.setResultMessage("상품정보가 존재하지 않습니다.");
					return restResponse;
			}
		}

		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(rvo);
		return restResponse;
	}
	
	/**
	 * 상품 조회 API
	 * 
	 * @author removealot
	 * @since 2019. 1. 31.
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "상품 조회", notes = "상품 조회 API", response = Boolean.class)
	@RequestMapping(value = "/productInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductWithRelevantInfoRVO.class) })
	@ResponseBody
	public RestResponse<ProductWithRelevantInfoRVO> productInfo(@Valid @RequestBody ProductSVO svo, BindingResult bindingResult)
			throws RestException {
		
		if (StringUtils.isEmpty(svo.getPrdId()) && (svo.getPrdIds() == null || svo.getPrdIds().length < 1 || StringUtils.isEmpty(svo.getPrdIds()[0]))) {
			throw new RestException("상품ID은(는) 반드시 값이 존재해야 합니다.");
		}
		StopWatch watch = new StopWatch();
		watch.start();
		
		LOG.debug("svo: " + svo.toString());
		checkValidation(bindingResult);
		
		// 현재 시각
		LocalDateTime now = LocalDateTime.now();
		// TODO removealot: test code
//		LocalDateTime now = LocalDateTime.of(2019, 4, 9, 9, 35);
		
//		String dpPrdId = productService.getDisplayProductId(svo.getPrdId());
	    // DP_PRD_ID, SL_STS_CD : 상태코드 00 진행, 11 판매중단, 19 폐기/판매종료, 99 판매 준비중
		// OSS_DLV_YN 해외배송 여부
		ProductMasterRVO prdMVo = productService.getDisplayProductIdInfo(svo.getPrdId());

		RestResponse<ProductWithRelevantInfoRVO> restResponse = new RestResponse<>();
		if(prdMVo == null) {
			restResponse.setResultCode(Constants.PRODUCT_NOT_REGISTERED);
			restResponse.setResultMessage("해당 상품은 등록되지 않은 상품입니다. 상품 확인 후 서비스 이용해 주시기 바랍니다.");
			return restResponse;
		}
		
		String dpPrdId = prdMVo.getDpPrdId();
		// 상품 정보 조회
		ProductWithRelevantInfoRVO rvo = productService.getProduct(dpPrdId, null, ClientMediaType.valueOfIAESafe(svo.getClientMediaType()),
				now, ProductQueryType.PRODUCT, svo);

		if (rvo == null) { // 조회된 상품이 없으면 메서드 종료
			if( Constants.PRODUCT_SALE_READY_CD.equals(prdMVo.getSlStsCd())) {
				// 판매준비중 = 99 TODO 임시코드
				restResponse.setResultCode(Constants.PRODUCT_SALE_READY);
				restResponse.setResultMessage("상품 판매 준비중입니다.");
				return restResponse;
			}else if( Constants.PRODUCT_SALE_END_CD.equals(prdMVo.getSlStsCd())) {
				// 폐기/판매종료 = 19
				restResponse.setResultCode(Constants.PRODUCT_SALE_END);
				restResponse.setResultMessage("상품 판매가 종료되었습니다. 더 좋은 상품으로 찾아뵙겠습니다.");
				return restResponse;
			}else if( Constants.PRODUCT_SALE_STOP_CD.equals(prdMVo.getSlStsCd())) {
				// 판매중단 = 11
				restResponse.setResultCode(Constants.PRODUCT_SALE_STOP);
				restResponse.setResultMessage("상품 판매가 중단되었습니다. 주문할 수 없는 상품입니다.");
				return restResponse;
			}
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품정보가 존재하지 않습니다.");
			return restResponse;
		}
		
		if(YN_Y.equals(prdMVo.getOssDlvYn())) {
//			restResponse.setResultCode(Constants.PRODUCT_OSS_DLV_Y);
//			restResponse.setResultMessage("해외 배송 상품은 상품상세 진입이 불가합니다.");
//			return restResponse;
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
			rvo.setSaleStatusDescription("주문 불가: 해외 배송 상품.");
		}
		
		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(rvo);
		
		watch.stop();
		LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
		return restResponse;
	}

	/**
	 * 상품 조회 API
	 * 
	 * @author removealot
	 * @since 2019. 1. 31.
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "상품 조회", notes = "상품 조회 API", response = Boolean.class)
	@RequestMapping(value = "/productList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductWithRelevantInfoRVO.class) })
	@ResponseBody
	public RestResponse<List<ProductWithRelevantInfoRVO>> productList(@Valid @RequestBody ProductSVO svo, BindingResult bindingResult)
			throws RestException {
		
		if (StringUtils.isEmpty(svo.getPrdId()) && (svo.getPrdIds() == null || svo.getPrdIds().length < 1 || StringUtils.isEmpty(svo.getPrdIds()[0]))) {
			throw new RestException("상품ID은(는) 반드시 값이 존재해야 합니다.");
		}
		StopWatch watch = new StopWatch();
		watch.start();

		LOG.debug("svo: " + svo.toString());
		checkValidation(bindingResult);

		// 현재 시각
		LocalDateTime now = LocalDateTime.now();
		// TODO removealot: test code
//		LocalDateTime now = LocalDateTime.of(2019, 4, 9, 9, 35);

		final String[] dpPrdIds = productService.getDisplayProductIds(svo.getPrdIds());
		
		// 상품 정보 조회
		RestResponse<List<ProductWithRelevantInfoRVO>> restResponse = new RestResponse<List<ProductWithRelevantInfoRVO>>();
		List<ProductWithRelevantInfoRVO> productList = new LinkedList<>();
		for (String prdId : dpPrdIds) {
			ProductWithRelevantInfoRVO rvo = productService.getProduct(prdId, null, ClientMediaType.valueOfIAESafe(svo.getClientMediaType()),
					now, ProductQueryType.PRODUCT, svo);
			if (rvo != null) {
				productList.add(rvo);
			}
		}
		if (productList.isEmpty()) { // 조회된 상품이 없으면 메서드 종료
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품정보가 존재하지 않습니다.");
			return restResponse;
		}

		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(productList);

		watch.stop();
		LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
		return restResponse;
	}

	/**
	 * 테스트: 상품 최소정보 목록 조회 API
	 * 
	 * @author removealot
	 * @since 2019. 1. 31.
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "테스트: 상품 최소정보 목록 조회", notes = "테스트용 API. clientMediaType 외 다른 파라미터는 무시함.", response = Boolean.class)
	@RequestMapping(value = "/productMinimalList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductWithRelevantInfoRVO.class) })
	@ResponseBody
	public RestResponse<List<ProductWithRelevantInfoRVO>> productMinimalList(@Valid @RequestBody ProductMinimalListSVO svo,
			BindingResult bindingResult) throws RestException {
		RestResponse<List<ProductWithRelevantInfoRVO>> restResponse = new RestResponse<List<ProductWithRelevantInfoRVO>>();

		LOG.debug("svo: " + svo.toString());
		checkValidation(bindingResult);

		StopWatch watch = new StopWatch();
		watch.start();

		// 현재 시각
		LocalDateTime now = LocalDateTime.now();
		
		final String[] dpPrdIds = productService.getDisplayProductIds(svo.getPrdIds());

		List<ProductWithRelevantInfoRVO> productMinimalList
				= productService.getProductMinimalList(dpPrdIds, ClientMediaType.valueOfIAESafe(svo.getClientMediaType()),
						ImageSelectionType.THUMBNAIL_ONLY, now, svo.getSessionCstClsfCd(), svo.getCstId());

		watch.stop();

		if (productMinimalList.isEmpty()) { // 조회된 상품이 없으면 메서드 종료
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품정보가 존재하지 않습니다.");
			return restResponse;
		}

		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("처리 시간(밀리초): " + watch.getTotalTimeMillis());
		restResponse.setData(productMinimalList);
		return restResponse;
	}

	/**
	 * 찜 등록 여부 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 12.
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "찜 등록 여부 조회", notes = "찜 등록 여부 조회 API", response = Boolean.class)
	@RequestMapping(value = "/wishResistered", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<Boolean> wishResistered(@Valid @RequestBody WishSVO svo, BindingResult bindingResult) throws RestException {
		StopWatch watch = new StopWatch();
		watch.start();

		LOG.debug("svo: " + svo.toString());
		checkValidation(bindingResult);

		boolean result = productService.isResisteredWishlist(svo.getPrdId(), svo.getCstId());

		RestResponse<Boolean> restResponse = new RestResponse<Boolean>();
		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(result);

		watch.stop();
		LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
		return restResponse;
	}

	/**
	 * 검색어 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 12.
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "검색어 목록 조회", notes = "검색어 목록 조회 API", response = Boolean.class)
	@RequestMapping(value = "/searchWordList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductSearchwordDetailRVO.class) })
	@ResponseBody
	public RestResponse<List<ProductSearchwordDetailRVO>> searchWordList(@Valid @RequestBody SearchwordSVO svo, BindingResult bindingResult)
			throws RestException {
		StopWatch watch = new StopWatch();
		watch.start();

		LOG.debug("svo: " + svo.toString());
		checkValidation(bindingResult);

		// 검색어 목록 조회
		List<ProductSearchwordDetailRVO> rvo = productService.getProductSearchwordList(svo.getPrdId(), svo.getPrdIds());
		RestResponse<List<ProductSearchwordDetailRVO>> restResponse = new RestResponse<List<ProductSearchwordDetailRVO>>();

		if (rvo.isEmpty()) {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품 검색어 목록이 존재하지 않습니다.");
		} else {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		}

		watch.stop();
		LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
		return restResponse;
	}

	/**
	 * 제휴용 상품 상세설명 조회 API<br>
	 * 매체유형에 맞는 딱 한 건의 상품 기술서(=일반고시, 상세설명 HTML)만 조회한다.<br>
	 * 
	 * @author removealot
	 * @since 2019. 1. 31.
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "상품 상세설명 조회", notes = "상품 상세설명 조회 API", response = Boolean.class)
	@RequestMapping(value = "/alliance/productManual", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductManualDetailRVO.class) })
	@ResponseBody
	public RestResponse<ProductManualDetailRVO> productManual(@Valid @RequestBody ProductManualSVO svo, BindingResult bindingResult)
			throws RestException {
		StopWatch watch = new StopWatch();
		watch.start();

		LOG.debug("svo: " + svo.toString());
		checkValidation(bindingResult);

		ProductManualDetailRVO rvo
				= productService.getProductManual(svo.getPrdId(), ClientMediaType.valueOfIAESafe(svo.getClientMediaType()));
		RestResponse<ProductManualDetailRVO> restResponse = new RestResponse<ProductManualDetailRVO>();

		if (rvo == null) {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품 상세설명이 존재하지 않습니다.");
		} else {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		}

		watch.stop();
		LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
		return restResponse;
	}

	@ApiOperation(value = "상품 옵션 목록 조회", notes = "재고가 포함된 상품 옵션 목록을 조회한다.", response = Boolean.class)
	@RequestMapping(value = "/unitProductListWithStock", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = UnitProductWithStockParentRVO.class) })
	@ResponseBody
	public RestResponse<List<UnitProductWithStockParentRVO>> unitProductListWithStock(@Valid @RequestBody UnitProductListSVO svo,
			BindingResult bindingResult) throws RestException {
		StopWatch watch = new StopWatch();
		watch.start();

		LOG.debug("svo: " + svo.toString());

		checkValidation(bindingResult);

		if ((isBlank(svo.getPrdId()) && isBlank(svo.getDpPrdId())) && (false == svo.getPackproduct() || isBlank(svo.getPkprdId()))) {
			throw new RestException(HttpStatus.BAD_REQUEST, "상품ID나 팩상품ID 둘 중 하나는 존재해야 합니다. 팩상품 조회일 경우 팩상품 여부를 true로 설정하세요.");
		}

//		throw new RestException(HttpStatus.BAD_REQUEST, errorMessage);

		List<UnitProductWithStockParentRVO> rvo = unitService.getUnitProductListWithStock(svo);

		RestResponse<List<UnitProductWithStockParentRVO>> restResponse = new RestResponse<List<UnitProductWithStockParentRVO>>();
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
	
	@ApiOperation(value = "상품평 조회", notes = "상품평을 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/getGdasList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = GoodsAssessmentRVO.class) })
	@ResponseBody
	public RestResponse<PagingVO<GoodsAssessmentRVO>> getGdasList(@Valid @RequestBody GoodsAssessmentListSVO svo,
			BindingResult bindingResult) throws RestException {

		LOG.debug("svo: " + svo);
		checkValidation(bindingResult);

		PagingVO<GoodsAssessmentRVO> pagingVo = productService.getGoodsAssessmentList(svo);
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

	@ApiOperation(value = "상품평 상세조회", notes = "상품평 상세를 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/getGdas", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = GoodsAssessmentRVO.class) })
	@ResponseBody
	public RestResponse<GoodsAssessmentRVO> getGdas(@Valid @RequestBody GoodsAssessmentSVO svo, BindingResult bindingResult)
			throws RestException {

		checkValidation(bindingResult);

		GoodsAssessmentRVO rvo = productService.getGoodsAssessment(svo);
		RestResponse<GoodsAssessmentRVO> restResponse = new RestResponse<GoodsAssessmentRVO>();

		if (rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품평정보가 존재하지 않습니다.");
		}
		return restResponse;
	}

	@ApiOperation(value = "상품평 평점 조회", notes = "상품평 평점을 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/getPrdEvalScr", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductEvaluationScoreRVO.class) })
	@ResponseBody
	public RestResponse<ProductEvaluationScoreRVO> getPrdEvalScr(@Valid @RequestBody ProductEvaluationScoreSVO svo,
			BindingResult bindingResult) throws RestException {

		checkValidation(bindingResult);

		ProductEvaluationScoreRVO rvo = productService.getProductEvaluationScore(svo);
		RestResponse<ProductEvaluationScoreRVO> restResponse = new RestResponse<ProductEvaluationScoreRVO>();

		if (rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품평점정보가 존재하지 않습니다.");
		}
		return restResponse;
	}
	
    @ApiOperation(value = "상품평 평점율 목록 조회", notes = "상품평 평점율 목록을 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/getPrdEvalRatioScrList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductEvaluationScoreRVO.class) })
    @ResponseBody
    public RestResponse<List<ProductEvaluationScoreRVO>> getPrdEvalRatioScrList(@Valid @RequestBody ProductEvaluationScoreSVO svo, BindingResult bindingResult) throws RestException {
        
        checkValidation(bindingResult);
        
        List<ProductEvaluationScoreRVO> rvoRatioList = productService.getProductEvaluationRatioScoreList(svo);
        
        RestResponse<List<ProductEvaluationScoreRVO>> restResponse = new RestResponse<List<ProductEvaluationScoreRVO>>();
        
        if (rvoRatioList != null && rvoRatioList.size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvoRatioList);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("상품평 평점율 목록 정보가 존재하지 않습니다.");
        }
        return restResponse;
    }
    
    @ApiOperation(value = "상품평 최대 평점율의 평점 개수 조회", notes = "상품평 최대 평점율의 평점 개수를 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/getMaxEvalRatioScrCnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductEvaluationScoreRVO.class) })
    @ResponseBody
    public RestResponse<ProductEvaluationScoreRVO> getMaxEvalRatioScrCnt(@Valid @RequestBody ProductEvaluationScoreSVO svo, BindingResult bindingResult) throws RestException {
    	
    	checkValidation(bindingResult);
    	
    	ProductEvaluationScoreRVO rvoRatio = productService.getMaxEvaluationRatioScoreCnt(svo);
    	
    	RestResponse<ProductEvaluationScoreRVO> restResponse = new RestResponse<ProductEvaluationScoreRVO>();
    	
    	if (rvoRatio != null) {
    		restResponse.setResultCode(HttpStatus.OK.toString());
    		restResponse.setResultMessage("정상적으로 처리되었습니다.");
    		restResponse.setData(rvoRatio);
    	} else {
    		restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
    		restResponse.setResultMessage("상품평 평점율 목록 정보가 존재하지 않습니다.");
    	}
    	return restResponse;
    }

	@ApiOperation(value = "상품평 저장", notes = "상품평을 저장합니다.", response = Boolean.class)
//	@RequestMapping(value = "/auth/saveGdas", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@RequestMapping(value = "/saveGdas", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<?> saveGdas(@Valid @RequestBody GoodsAssessmentSaveSVO svo, BindingResult bindingResult)
			throws RestException {

		checkValidation(bindingResult);

		int gdsCnt = productService.getGoodsAssessmentCnt(svo);
		if(gdsCnt == 0) {
			// 조회테스트용 등록
			svo.setPrchInfoExpoYn(YN_N);
			svo.setMainExpoYn(YN_N);
			if (productService.saveGoodsAssessment(svo)) {
				return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
			} else {
				return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
			}
		} else {
			if(svo.getGdasWrtgPntmTpCd() != "" && svo.getGdasWrtgPntmTpCd().equals("20")) {
				return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "한달 사용 상품평이 이미 등록되어 있습니다.");
			} else {
				return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "상품평이 이미 등록되어 있습니다.");
			}
		}
	}

	@ApiOperation(value = "상품평 수정", notes = "상품평을 수정합니다.", response = Boolean.class)
//	@RequestMapping(value = "/auth/modifyGdas", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@RequestMapping(value = "/modifyGdas", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<?> modifyGdas(@Valid @RequestBody GoodsAssessmentModifySVO svo, BindingResult bindingResult)
			throws RestException {

		checkValidation(bindingResult);

		if (productService.modifyGoodsAssessment(svo)) {
			return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
		}
	}

	@ApiOperation(value = "상품평count조회", notes = "상품평count 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/getGdasCount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = GoodsAssessmentRVO.class) })
	@ResponseBody
	public RestResponse<Integer> getGdasCount(@Valid @RequestBody GoodsAssessmentListSVO svo,
			BindingResult bindingResult) throws RestException {

		checkValidation(bindingResult);

		int result = productService.getGoodsAssessmentCount(svo);
		RestResponse<Integer> restResponse = new RestResponse<>();

		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(result);
		return restResponse;
	}
	
	@ApiOperation(value = "상품평 삭제", notes = "상품평을 삭제합니다.", response = Boolean.class)
    @RequestMapping(value = "/removeGdas", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
    @ResponseBody
    public RestResponse<?> removeGdas(@Valid @RequestBody GoodsAssessmentRemoveSVO svo, BindingResult bindingResult)
            throws RestException {

        checkValidation(bindingResult);

        if (productService.removeGoodsAssessment(svo)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }
	
	@ApiOperation(value = "상품문의 조회", notes = "상품문의를 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/getPrdInqy", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<PagingVO<ProductInquiryRVO>> getPrdInqy(@Valid @RequestBody ProductInquirySVO svo,
			BindingResult bindingResult) throws RestException {

		checkValidation(bindingResult);

		PagingVO<ProductInquiryRVO> pagingVo = productService.getProductInquiryList(svo);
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

	@ApiOperation(value = "상품문의 개수 조회", notes = "상품문의의 개수를 조회합니다.", response = Integer.class)
	@RequestMapping(value = "/getPrdInqyCnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Integer.class) })
	@ResponseBody
	public RestResponse<Integer> getPrdInqyCnt(@Valid @RequestBody ProductInquirySVO svo, BindingResult bindingResult)
			throws RestException {
		checkValidation(bindingResult);
		RestResponse<Integer> restResponse = new RestResponse<>();
		Integer prdInqyCnt = productService.getProductInquiryCnt(svo);
		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(prdInqyCnt);
		return restResponse;
	}

	@ApiOperation(value = "추천상품 조회", notes = "추천상품을 조회합니다.", response = ProductInfoResponse.class)
	@RequestMapping(value = "/getRecommendProducts", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductInfoResponse.class) })
	@ResponseBody
	public RestResponse<List<ProductSummaryRVO>> getRecommendProducts() throws RestException {
		List<ProductSummaryRVO> resultList = productService.getRecommendProductList();

		if (resultList != null && resultList.size() > 0) {
			return new RestResponse<>(resultList, HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
	}

	@ApiOperation(value = "베스트상품 조회", notes = "베스트상품을 조회합니다.", response = ProductInfoResponse.class)
    @RequestMapping(value = "/bestProductList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductInfoResponse.class) })
    @ResponseBody
	public RestResponse<PagingVO<ProductWithRelevantInfoRVO>> bestProductList(@RequestBody BestProductSVO svo) throws RestException {
	    PagingVO<ProductWithRelevantInfoRVO> pagingVo = productService.getBestProductList(svo);
        RestResponse<PagingVO<ProductWithRelevantInfoRVO>> restResponse = new RestResponse<>();

		if (pagingVo != null && pagingVo.getList() != null && pagingVo.getList().size() > 0) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(pagingVo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("베스트 상품정보가 존재하지 않습니다.");
		}
		return restResponse;
	}
	
	@ApiOperation(value = "베스트상품 조회", notes = "베스트상품을 조회합니다.", response = ProductInfoResponse.class)
    @RequestMapping(value = "/bestProductSummaryList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductInfoResponse.class) })
    @ResponseBody
    public RestResponse<PagingVO<ProductSummaryRVO>> bestProductSummaryList(@RequestBody BestProductSVO svo) throws RestException {
        PagingVO<ProductSummaryRVO> pagingVo = productService.getBestProductSummaryList(svo);
        RestResponse<PagingVO<ProductSummaryRVO>> restResponse = new RestResponse<>();

        if (pagingVo != null && pagingVo.getList() != null && pagingVo.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVo);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("베스트 상품정보가 존재하지 않습니다.");
        }
        return restResponse;
    }

	@ApiOperation(value = "베스트상품 6개 조회", notes = "베스트상품을 조회합니다.", response = ProductInfoResponse.class)
    @RequestMapping(value = "/bestProductSummaryListForSix", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductInfoResponse.class) })
    @ResponseBody
    public RestResponse<PagingVO<ProductSummaryRVO>> bestProductSummaryListForSix(@RequestBody CategoryWithProductSVO svo) throws RestException {
        PagingVO<ProductSummaryRVO> pagingVo = productService.getBestProductSummaryListForSix(svo);
        RestResponse<PagingVO<ProductSummaryRVO>> restResponse = new RestResponse<>();

        if (pagingVo != null && pagingVo.getList() != null && pagingVo.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVo);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("베스트 상품정보가 존재하지 않습니다.");
        }
        return restResponse;
    }

	@ApiOperation(value = "같이 본 상품 목록 조회", notes = "같이 본 상품 목록 조회 API", response = Boolean.class)
	@RequestMapping(value = "/inquiryPrdRmdList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductWithRelevantInfoRVO.class) })
	@ResponseBody
	public RestResponse<List<ProductWithRelevantInfoRVO>> inquiryPrdRmdList(@Valid @RequestBody RecommendproductSVO svo,
			BindingResult bindingResult) throws RestException {
		LOG.debug("svo: " + svo.toString());
		checkValidation(bindingResult);

		// 같이 본 상품 목록 조회
		RestResponse<List<ProductWithRelevantInfoRVO>> restResponse = new RestResponse<List<ProductWithRelevantInfoRVO>>();
		List<ProductWithRelevantInfoRVO> rvo = productService.getInquiryPrdRmdList(svo);

		if (rvo.isEmpty()) {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("같이 본 상품 목록이 존재하지 않습니다.");
		} else {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		}
		return restResponse;
	}

	@ApiOperation(value = "함께 구매한 상품 목록 조회", notes = "함께 구매한 상품 목록 조회 API", response = Boolean.class)
	@RequestMapping(value = "/purchasePrdRmdList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductWithRelevantInfoRVO.class) })
	@ResponseBody
	public RestResponse<List<ProductWithRelevantInfoRVO>> purchasePrdRmdList(@Valid @RequestBody RecommendproductSVO svo,
			BindingResult bindingResult) throws RestException {
		LOG.debug("svo: " + svo.toString());
		checkValidation(bindingResult);

		// 같이 본 상품 목록 조회
		RestResponse<List<ProductWithRelevantInfoRVO>> restResponse = new RestResponse<List<ProductWithRelevantInfoRVO>>();
		List<ProductWithRelevantInfoRVO> rvo = productService.getPurchasePrdRmdList(svo);

		if (rvo.isEmpty()) {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("함께 구매한 상품 목록이 존재하지 않습니다.");
		} else {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		}
		return restResponse;
	}
	
	@ApiOperation(value = "상품요약정보 조회", notes = "상품요약정보를 조회합니다.", response = ProductInfoResponse.class)
    @RequestMapping(value = "/getProductSummaryInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductInfoResponse.class) })
    @ResponseBody
    public RestResponse<ProductSummaryRVO> getProductSummaryInfo(@RequestBody ProductSummarySVO svo) throws RestException {
	    List<ProductSummaryRVO> productSummaryList = productService.getProductSummaryList(svo);
	    ProductSummaryRVO productInfo = null;
	    if(null != productSummaryList && productSummaryList.size() > 0) {
	        productInfo = productSummaryList.get(0);
	    }
        RestResponse<ProductSummaryRVO> restResponse = new RestResponse<>();

        if (productInfo != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(productInfo);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("상품요약정보가 존재하지 않습니다.");
        }
        return restResponse;
    }

	// 상품요약정보 List 호출 신규 추가
	@ApiOperation(value = "상품요약정보 조회", notes = "상품요약정보를 조회합니다.", response = ProductInfoResponse.class)
	@RequestMapping(value = "/getProductSummaryInfoNew", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductInfoResponse.class) })
	@ResponseBody
	public RestResponse<List<ProductSummaryRVO>> getProductSummaryInfoNew(@RequestBody ProductSummarySVO svo) throws RestException {
		List<ProductSummaryRVO> productSummaryList = productService.getProductSummaryList(svo);
		RestResponse<List<ProductSummaryRVO>> restResponse = new RestResponse<>();

		if (productSummaryList != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(productSummaryList);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품요약정보가 존재하지 않습니다.");
		}
		return restResponse;
	}
	
	@ApiOperation(value = "상품평 정보 포함한 상품 요약 정보 목록 조회", notes = "상품평 정보 포함한 상품 요약 정보 목록 조회합니다.", response = ProductInfoResponse.class)
    @RequestMapping(value = "/getProductSummaryListByPrdIds", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductInfoResponse.class) })
    @ResponseBody
    public RestResponse<List<ProductSummaryRVO>> getProductSummaryListByPrdIds(@RequestBody ProductSummarySVO svo) throws RestException {
	    List<ProductSummaryRVO> productSummaryList = productService.getProductSummaryListByPrdIds(svo);

        RestResponse<List<ProductSummaryRVO>> restResponse = new RestResponse<>();

        if (!productSummaryList.isEmpty()) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(productSummaryList);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("상품평 정보 포함한 상품요약정보가 존재하지 않습니다.");
        }
        return restResponse;
    }
	
	@ApiOperation(value = "상품요약정보 리스트 조회", notes = "상품요약정보 리스트를 조회합니다.", response = ProductInfoResponse.class)
	@RequestMapping(value = "/getProductSummaryInfoList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductInfoResponse.class) })
	@ResponseBody
	public RestResponse<List<ProductSummaryRVO>> getProductSummaryInfoList(@RequestBody ProductSummarySVO svo) throws RestException {
		List<ProductSummaryRVO> productSummaryList = productService.getProductSummaryInfoList(svo);
		
		RestResponse<List<ProductSummaryRVO>> restResponse = new RestResponse<>();
		
		if (!productSummaryList.isEmpty()) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(productSummaryList);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품요약정보가 존재하지 않습니다.");
		}
		return restResponse;
	}
	
	/**
	 * 상품 오등록신고 데이터 생성
	 * 
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 6. 26.
	 */
	@ApiOperation(value = "상품 오등록신고 데이터 생성", notes = "상품 오등록신고 데이터 생성", response = ProductInfoResponse.class)
	@RequestMapping(value = "/faultregistrationReportAdd", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductInfoResponse.class) })
	@ResponseBody
	public RestResponse<Boolean> faultregistrationReportAdd(@Valid @RequestBody ProductFaultregistrationReportSVO svo, BindingResult bindingResult) throws RestException {
		LOG.debug("svo: " + svo.toString());
		checkValidation(bindingResult);
		
		boolean result = productService.addFaultRegistrationReport(svo);
		RestResponse<Boolean> restResponse = new RestResponse<>();
		
		if (result) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(result);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("데이터가 생성되지 않았습니다.");
			restResponse.setData(result);
		}
		return restResponse;
	}
	
    @ApiOperation(value = "전시 상품정보 조회", notes = "전시 상품정보를 조회합니다.")
    @RequestMapping(value = "/getDisplayProductInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "전시 상품정보 조회", response = DisplayTemplateRVO.class)
    })
    @ResponseBody
    public RestResponse<List<ProductSummaryRVO>> getDisplayProductInfo(@RequestBody CornerItemWithProductSVO svo, BindingResult bindingResult) throws RestException {
    	
    	if (StringUtils.isEmpty(svo.getPrdId()) && StringUtils.isEmpty(svo.getDlrId())) {
    		return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    	}

        List<ProductSummaryRVO> rvoList = productService.getCornerItemProductSummaryList(svo);
        
        if(rvoList == null || CollectionUtils.isEmpty(rvoList)) {
        	return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    	return new RestResponse<>(rvoList, HttpStatus.OK, messageSource);
    }
    
    /**
     * 상품 주문 건수 조회
     * mkkim
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "상품 주문 건수 조회", notes = "상품 주문 건수를 조회합니다.")
    @RequestMapping(value = "/getOrderCountList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "상품 주문 건수 조회", response = DisplayTemplateRVO.class)
    })
    @ResponseBody
    public RestResponse<List<ProductSummaryRVO>> getOrderCountList(@RequestBody ProductSummarySVO svo, BindingResult bindingResult) throws RestException {
        
        if (svo.getPrdIds() == null || CollectionUtils.isEmpty(svo.getPrdIds())) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        List<ProductSummaryRVO> rvo = productService.getOrderCountList(svo);

        if(rvo == null || CollectionUtils.isEmpty(rvo)) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "비대면 상품 목록 조회", notes = "비대면 상품 목록 조회 API", response = Boolean.class)
    @RequestMapping(value = "/getNftfProductList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductWithRelevantInfoRVO.class) })
    @ResponseBody
    public RestResponse<List<ProductSummaryRVO>> getNftfProductList(@Valid @RequestBody NftfProductListSVO svo,
            BindingResult bindingResult) throws RestException {
        LOG.debug("svo: " + svo.toString());
        checkValidation(bindingResult);

        // 현재 시각
        LocalDateTime now = LocalDateTime.now();

        // 비대면 상품 목록 조회
        String dpPrdId = svo.getPrdId();
        RestResponse<List<ProductSummaryRVO>> restResponse = new RestResponse<List<ProductSummaryRVO>>();
        List<ProductSummaryRVO> rvo = productService.getNftfProductList(dpPrdId, null, ClientMediaType.valueOfIAESafe(svo.getClientMediaType()),
                now, ProductQueryType.PRODUCT, svo);

        if (rvo.isEmpty()) {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("비대면 상품 목록이 존재하지 않습니다.");
        } else {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvo);
        }
        return restResponse;
    }

    @ApiOperation(value = "선물하기 상품판매가능상태 조회", notes = "KSHOPSR-2205 상품판매가능상태 조회", response = Boolean.class)
    @RequestMapping(value = "/getPresentPrdStatus", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductWithRelevantInfoRVO.class) })
    @ResponseBody
    public RestResponse<List<ProductWithRelevantInfoRVO>> getPresentPrdStatus(@Valid @RequestBody ProductSVO svo, BindingResult bindingResult) throws RestException {
    	LOG.debug("svo: " + svo.toString());
    	checkValidation(bindingResult);
    	
    	LocalDateTime now = LocalDateTime.now();
    	
    	List<ProductWithRelevantInfoRVO> rvo = productService.getPresentPrdStatus(svo, now);
    	
    	 if(rvo == null || CollectionUtils.isEmpty(rvo)) {
             return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
         }
         return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }
    
    /**
     * 상품 주문 건수 조회
     * changho.hur
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "상품별 주문 건수 조회", notes = "상품 주문 건수를 조회합니다.")
    @RequestMapping(value = "/getOrderCount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "상품 주문 건수 조회", response = DisplayTemplateRVO.class)
    })
    @ResponseBody
    public RestResponse<ProductSummaryRVO> getOrderCount(@RequestBody ProductSummarySVO svo, BindingResult bindingResult) throws RestException {
        if (StringUtils.isEmpty(svo.getPrdId())) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        
        PackproductSVO pkPrdSVO = new PackproductSVO();
        pkPrdSVO.setPkprdId(svo.getPrdId());
        
        ProductSummaryRVO rvo = null;
        
        if(packproductService.isPack(pkPrdSVO)) {
        	rvo = productService.getPackOrderCount(svo);
        }else {
        	rvo = productService.getOrderCount(svo);
        }
        
        if(rvo == null) {
        	rvo = new ProductSummaryRVO();
        	rvo.setPrdId(svo.getPrdId());
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

	@ApiOperation(value = "상품평 신고 등록", notes = "상품평 신고 등록 API", response = Boolean.class)
	@RequestMapping(value = "/addGdasReport", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<?> addGdasReport(@Valid @RequestBody GoodsAssessmentReportSVO svo, BindingResult bindingResult) throws RestException {
		checkValidation(bindingResult);
		
		if (productService.addGdasReport(svo)) {
			return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
		}
	}
	
	@ApiOperation(value = "상품평 신고 삭제", notes = "상품평 신고  삭제 API", response = Boolean.class)
	@RequestMapping(value = "/removeGdasReport", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<?> removeGdasReport(@Valid @RequestBody GoodsAssessmentReportSVO svo, BindingResult bindingResult) throws RestException {
		checkValidation(bindingResult);
		
		if (productService.removeGdasReport(svo)) {
			return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
		}
	}
	
	@ApiOperation(value = "상품평 차단하기", notes = "상품평 차단하기 API", response = Boolean.class)
	@RequestMapping(value = "/gdas/cstShtf/add", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<?> cstShtfReg(@Valid @RequestBody GdasCstShtfRequest svo) throws RestException {

		if (productService.addGdasCstShtf(svo)) {
			return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
		}
	}
	
	@ApiOperation(value = "상품평 차단 해제", notes = "상품평 차단 해제 API", response = Boolean.class)
	@RequestMapping(value = "/gdas/cstShtf/remove", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<?> cstShtfUnreg(@Valid @RequestBody GdasCstShtfRequest svo) throws RestException {

		if (productService.removeGdasCstShtf(svo)) {
			return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
		}
	}


	@ApiOperation(value = "상품평 도움이 됐어요 등록", notes = "상품평 도움이 됐어요 등록 API", response = Boolean.class)
	@RequestMapping(value = "/gdas/rmd/add", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<?> rmdAdd(@Valid @RequestBody GdasRmdRequest svo) throws RestException {

		if (productService.addGdasRmd(svo)) {
			return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
		}
	}
	@ApiOperation(value = "상품평 도움이 됐어요 해제", notes = "상품평 도움이 됐어요 해제 API", response = Boolean.class)
	@RequestMapping(value = "/gdas/rmd/remove", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<?> rmdRemove(@Valid @RequestBody GdasRmdRequest svo) throws RestException {

		if (productService.removeGdasRmd(svo)) {
			return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
		}
	}
	@ApiOperation(value = "상품상세 > 상품평 > 상품평가 항목 조회", notes = "상품상세 > 상품평 > 상품평가 항목 조회", response = Boolean.class)
	@RequestMapping(value = "/getPrdEvalItemList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<?> getPrdEvalItemList(@Valid @RequestBody ProductEvaluationItemSVO svo,
										  BindingResult bindingResult) throws RestException {

		checkValidation(bindingResult);

		List<ProductEvaluationItemMasterRVO> listPrdEvalRvo = productService.getProductEvaluationItemList(svo);
		RestResponse<List<ProductEvaluationItemMasterRVO>> restResponse = new RestResponse<List<ProductEvaluationItemMasterRVO>>();

		if (listPrdEvalRvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(listPrdEvalRvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품평가항목이 존재하지 않습니다.");
		}
		return restResponse;
	}

	@ApiOperation(value = "상품평 통합여부", notes = "상품평 통합여부를 조회합니다.", response = Integer.class)
	@RequestMapping(value = "/getGdasIntgCunt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Integer.class) })
	@ResponseBody
	public RestResponse<Integer> getGdasIntgCunt(@Valid @RequestBody GoodsAssessmentListSVO svo, BindingResult bindingResult)
			throws RestException {
		checkValidation(bindingResult);
		RestResponse<Integer> restResponse = new RestResponse<>();
		Integer gdasIntgCunt = productService.getGdasIntegratedCunt(svo.getPrdId());
		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(gdasIntgCunt);
		return restResponse;
	}
	
	@ApiOperation(value = "상품 카테고리 조회", notes = "상품 카테고리 조회합니다.", response = Integer.class)
	@RequestMapping(value = "/getProductCategoryInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductCategoryRVO.class) })
	@ResponseBody
	public RestResponse<List<ProductCategoryRVO>> getProductCategoryInfo(@Valid @RequestBody ProductSummarySVO svo, BindingResult bindingResult)
			throws RestException {
		checkValidation(bindingResult);
		
		List<ProductCategoryRVO> listPrdCateRvo = productService.getProductCategoryInfo(svo);
		RestResponse<List<ProductCategoryRVO>> restResponse = new RestResponse<>();
		
		if (listPrdCateRvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(listPrdCateRvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품 카테고리가 존재하지 않습니다.");
		}
		return restResponse;
	}
	
	@ApiOperation(value = "추천 상품 정보 조회", notes = "추천 상품 정보 조회", response = Boolean.class)
    @RequestMapping(value = "/getRecommendProductSummaryList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductSummaryRVO.class) })
    @ResponseBody
    public RestResponse<List<ProductSummaryRVO>> getRecommendProductSummaryList(@Valid @RequestBody ProductSummarySVO svo,
            BindingResult bindingResult) throws RestException {
		checkValidation(bindingResult);

        RestResponse<List<ProductSummaryRVO>> restResponse = new RestResponse<List<ProductSummaryRVO>>();

        // 목록 조회
        List<ProductSummaryRVO> rvo = productService.getRecommendProductSummaryList(svo);        
        
        if(rvo.isEmpty()) {
        	restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("추천 상품 정보가 존재하지 않습니다.");
            return restResponse;
        }
        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(rvo);
        
        return restResponse;
    }
	
	@ApiOperation(value = "추천 상품 카테고리별 정보 조회", notes = "추천 상품 상품 카테고리별 정보 조회", response = Boolean.class)
    @RequestMapping(value = "/getRecommendCateProductSummaryList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductSummaryByRecommendCateRVO.class) })
    @ResponseBody
    public RestResponse<List<ProductSummaryByRecommendCateRVO>> getRecommendCateProductSummaryList(@Valid @RequestBody ProductSummarySVO svo,
            BindingResult bindingResult) throws RestException {
		checkValidation(bindingResult);

        RestResponse<List<ProductSummaryByRecommendCateRVO>> restResponse = new RestResponse<List<ProductSummaryByRecommendCateRVO>>();

        // 목록 조회
        List<ProductSummaryByRecommendCateRVO> rvo = productService.getRecommendCateProductSummaryList(svo);        
        
        if(rvo.isEmpty()) {
        	restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("추천 상품 정보가 존재하지 않습니다.");
            return restResponse;
        }
        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(rvo);
        
        return restResponse;
    }


	@ApiOperation(value = "RM 상품 조회", notes = "RM 상품 조회", response = Boolean.class)
	@RequestMapping(value = "/getRmProductInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductRmRVO.class) })
	@ResponseBody
	public RestResponse<ProductRmRVO> getRmProductInfo(@RequestBody String prdId) throws RestException {
		RestResponse<ProductRmRVO> restResponse = new RestResponse<>();
		ProductRmRVO rvo = productService.getRmProductInfo(prdId);

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		}

		return restResponse;
	}
	
	@ApiOperation(value = "버즈니 추천 상품 정보 조회", notes = "추천 상품 정보 조회", response = Boolean.class)
    @RequestMapping(value = "/getBuzzniRecommendProductSummaryList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductSummaryRVO.class) })
    @ResponseBody
    public RestResponse<List<ProductSummaryRVO>> getBuzzniRecommendProductSummaryList(@Valid @RequestBody ProductSummarySVO svo,
            BindingResult bindingResult) throws RestException {
		checkValidation(bindingResult);

        RestResponse<List<ProductSummaryRVO>> restResponse = new RestResponse<List<ProductSummaryRVO>>();

        // 목록 조회
        List<ProductSummaryRVO> rvo = productService.getBuzzniRecommendProductSummaryList(svo);
        
        if(rvo.isEmpty()) {
        	restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("추천 상품 정보가 존재하지 않습니다.");
            return restResponse;
        }
        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(rvo);
        
        return restResponse;
    }

	@ApiOperation(value = "상품 리스트 뱃지 조회", notes = "상품 리스트 뱃지 조회", response = Map.class)
	@RequestMapping(value = "/getProductListBadge", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Map.class) })
	@ResponseBody
	public RestResponse<Map<String, ProductDetailNewBannerRVO>> getProductListBadge(@RequestBody ProductListBadgeSVO productListBadgeSVO) {
		RestResponse<Map<String, ProductDetailNewBannerRVO>>  restResponse = new RestResponse<>();

		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(productService.getProductListBadge(productListBadgeSVO));

		return restResponse;
	}
	
	@ApiOperation(value = "상품요약 리스트 조회", notes = "상품요약 리스트를 조회합니다.", response = ProductInfoResponse.class)
	@RequestMapping(value = "/getProductSummaryList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductInfoResponse.class) })
	@ResponseBody
	public RestResponse<List<ProductSummaryRVO>> getProductSummaryList(@RequestBody ProductSummarySVO svo) throws RestException {
		List<ProductSummaryRVO> productSummaryList = productService.getProductSummaryList(svo);
		
		RestResponse<List<ProductSummaryRVO>> restResponse = new RestResponse<>();
		
		if (!productSummaryList.isEmpty()) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(productSummaryList);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품요약정보가 존재하지 않습니다.");
		}
		return restResponse;
	}
}
