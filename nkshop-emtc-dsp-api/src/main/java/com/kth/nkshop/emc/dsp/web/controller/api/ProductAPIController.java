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

package com.kth.nkshop.emc.dsp.web.controller.api;

import static com.kth.nkshop.emc.common.util.CodeConstants.APP;
import static com.kth.nkshop.emc.common.util.CodeConstants.EC;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_004;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_005;
import static com.kth.nkshop.emc.common.util.CodeConstants.INST_MDA_TP_CD_001;
import static com.kth.nkshop.emc.common.util.CodeConstants.INST_MDA_TP_CD_002;
import static com.kth.nkshop.emc.common.util.CodeConstants.INQY_CLSF_TP_CD_03;
import static com.kth.nkshop.emc.common.util.CodeConstants.MC;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_N;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.dsp.gdas.GdasRmdRequest;
import com.kth.nkshop.emtc.domain.dsp.product.*;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.dsp.web.service.ProductService;
import com.kth.nkshop.emc.dsp.web.service.impl.DspData;
import com.kth.nkshop.emc.dsp.web.service.impl.ProductCommonPresentation;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryDeleteSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySaveSVO;
import com.kth.nkshop.emtc.domain.dsp.gdas.GdasCstShtfRequest;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoSVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderLimitProductRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderLimitProductSVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 상품 API 컨트롤러
 *
 * @author removealot
 * @since 2019. 3. 15.
 * @version
 * @see
 *
 *      <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 3. 15.   removealot  최초 생성
 *      </pre>
 */
@RestController("DspProductAPIController")
@RequestMapping(value = "/web/api")
@Api(value = "/web/api", description = "상품API")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class ProductAPIController extends DefaultAPIController {
	/* Logger */
	private static final Logger LOG = LoggerFactory.getLogger(ProductAPIController.class);

	@Autowired
	private MessageSource messageSource;

	/*상품문의 sr분류코드 : 진짜 코드 생기면 codeConstant에 추가 : 대분류코드API서비스에서 하는게 좋을거같은데...*/
	private static final String SR_LCLS_ID = "13";
	private static final String SR_MCLS_ID = "02";

	@Autowired
	private ProductService productService;

	@Autowired
	private DspData dspData;

	private static final ObjectMapper objectMapper = new ObjectMapper()
			.setSerializationInclusion(Include.NON_NULL).configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

	/**
	 * 상품 조회
	 * 
	 * @author removealot
	 * @since 2019. 3. 18.
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "상품 조회", notes = "상품 조회용 API", response = Boolean.class)
	@RequestMapping(value = "/product/productList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductWithRelevantInfoRVO.class) })
	@ResponseBody
	public RestResponse<List<ProductWithRelevantInfoRVO>> product(HttpServletRequest request, @RequestBody ProductSVO svo)
			throws RestException {
		if (StringUtils.isNotBlank(SessionUtil.getCstId())) {
			svo.setCstId(SessionUtil.getCstId());
			svo.setSessionCstClsfCd(SessionUtil.getCstClsfCd());
			svo.setClientMediaType(ClientMediaType.chooseTypeByDevice(DeviceUtil.getDevice(request)).toString());
		}
		RestResponse<List<ProductWithRelevantInfoRVO>> restResponse = productService.getProductList(svo);
		if (!restResponse.getResultCode().equals("200")) {
			return restResponse;
		}
		
		// 응답하는 데이터 제한
		List<ProductWithRelevantInfoRVO> productList
				= objectMapper.convertValue(restResponse.getData(), new TypeReference<List<ProductWithRelevantInfoRVO>>() {});
		
		for (ProductWithRelevantInfoRVO productModel : productList) {
			// 로깅
			if (!productModel.isSellable()) {
				LOG.debug("product logging: sellable: {}", false);
				LOG.debug("product logging: sale status: {}", productModel.getSaleStatus());
				LOG.debug("product logging: sale status formal description: {}", productModel.getSaleStatus().getDescription());
				LOG.debug("product logging: sale status actual description: {}", productModel.getSaleStatusDescription());
			}
			ProductCommonPresentation.setRealTrueActualSaleStatusDescription(productModel);
			ProductCommonPresentation.decideImageHost(productModel.getThumbnailList());
		}
		
		List<ProductWithRelevantInfoRVO> cloneList = new ArrayList<>();
		for (ProductWithRelevantInfoRVO ele : productList) {
			cloneList.add(ProductCommonPresentation.cloneLimitedRVO(ele));
		}
		restResponse.setData(cloneList);
		return restResponse;
	}

	/**
	 * 검색어 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 12.
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "검색어 목록 조회", notes = "검색어 목록 조회 API", response = Boolean.class)
	@RequestMapping(value = "/product/searchWordList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductSearchwordDetailRVO.class) })
	@ResponseBody
	public RestResponse<List<ProductSearchwordDetailRVO>> searchWordList(@RequestBody SearchwordSVO svo) throws RestException {
		RestResponse<List<ProductSearchwordDetailRVO>> restResponse = productService.getProductSearchwordList(svo);
		return restResponse;
	}

	/**
	 * 상품 배송비 정책 조회
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 4.
	 */
	@ApiOperation(value = "상품 배송비 정책 조회", notes = "상품 배송비 정책 조회 API", response = Boolean.class)
	@RequestMapping(value = "/product/deliveryFeeInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductWithRelevantInfoRVO.class) })
	@ResponseBody
	public RestResponse<DeliveryFeeInfoRVO> deliveryFeeInfo(@RequestBody DeliveryFeeInfoSVO svo) throws RestException {
		RestResponse<DeliveryFeeInfoRVO> restResponse = productService.getDeliveryFeeInfo(svo);
		return restResponse;
	}

	/**
	 * 회원정보 조회
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 9.
	 * @deprecated 2019-04-09, removealot: 사용 금지
	 */
	@Deprecated
	@ApiOperation(value = "회원정보 조회", notes = "회원정보를 조회합니다.")
	@RequestMapping(value = "/product/auth/searchCustomer", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	@RequestMapping(value = "/product/searchCustomer", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "회원정보 조회") })
	@ResponseBody
	public RestResponse<CustomerRVO> searchCustomer(@RequestBody CustomerSVO svo) throws RestException {
		svo.setWebMmrId(SessionUtil.getCstWebId());
		RestResponse<CustomerRVO> restResp = productService.searchCustomer(svo);
		return restResp;
	}

	/**
	 * 찜 등록 여부 조회
	 * 
	 * @author removealot
	 * @since 2019. 3. 21.
	 * @param prdId
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "찜 등록 여부 조회", notes = "찜 등록 여부 조회 API", response = Boolean.class)
	@RequestMapping(value = "/product/auth/wishResistered", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	@RequestMapping(value = "/product/wishResistered", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<Boolean> wishResistered(@RequestBody WishSVO svo) throws RestException {
		// 세션 정보
		String cstId = SessionUtil.getCstId();
		svo.setCstId(cstId);

		RestResponse<Boolean> restResponse = productService.getWishResistered(svo);
		return restResponse;
	}
	
    @SuppressWarnings("unchecked")
    @RequestMapping(value = "/product/auth/getWishlistMap", method = RequestMethod.POST)
    public RestResponse<Map<String, Object>> getWishlistMap(@RequestBody Map<String, Object> map) throws RestException {
        List<String> prdIds = (List<String>)MapUtils.getObject(map, "prdIds", new ArrayList<String>());
		return new RestResponse<>(dspData.getWishlistMap(SessionUtil.getCstId(), prdIds), HttpStatus.OK, messageSource);
    }


	/**
	 * 찜 상품 등록
	 * 
	 * @author removealot
	 * @since 2019. 3. 21.
	 * @param prdId
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value = "찜 상품 등록", notes = "찜 상품 등록 API", response = Boolean.class)
	@RequestMapping(value = "/product/auth/addWishProduct", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	@RequestMapping(value = "/product/addWishProduct", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<?> addWishProduct(@RequestBody WishProductSaveSVO svo, HttpServletRequest request) throws Exception {
		// 세션 정보
		String cstId = SessionUtil.getCstId();
		svo.setCstId(cstId);
		setSystemId(svo, request);

		RestResponse<?> restResponse = productService.addWishProduct(svo);
		return restResponse;
	}

	/**
	 * 시스템ID 설정(등록자/수정자 컬럼에 사용됨)
	 * 
	 * @param svo
	 * @param request
	 * @author removealot
	 * @since 2019. 4. 25.
	 */
	private void setSystemId(Object svo, HttpServletRequest request) {
		switch (DeviceUtil.getDevice(request)) {
			case EC:
				CommonUtil.setEcSystemId(svo);
				break;
			case MC:
			case APP:
				CommonUtil.setMcSystemId(svo);
				break;
			default:
				break;
		}
	}

//	/**
//	 * 팩 구성상품 정보 조회
//	 * 
//	 * @param svo
//	 * @return
//	 * @throws RestException
//	 * @author removealot
//	 * @since 2019. 4. 4.
//	 */
//	@ApiOperation(value = "팩 구성상품 정보 조회", notes = "팩을 구성하는 상품들의 정보 조회", response = Boolean.class)
//	@RequestMapping(value = "/packcomponentProductList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
//	@ResponseBody
//	public RestResponse<List<ProductWithRelevantInfoRVO>> packcomponentProductList(@Valid @RequestBody PackcomponentProductListSVO svo) throws RestException {
//		RestResponse<List<ProductWithRelevantInfoRVO>> restResponse = productService.getProductListByPackproductId(svo);
//		return restResponse;
//	}

	/**
	 * 찜 상품 삭제
	 * 
	 * @param prdId
	 * @return
	 * @author removealot
	 * @throws RestException
	 * @since 2019. 3. 22.
	 */
	@ApiOperation(value = "찜 상품 삭제", notes = "찜 상품 삭제 API", response = Boolean.class)
	@RequestMapping(value = "/product/auth/removeWishProduct", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	@RequestMapping(value = "/product/removeWishProduct", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductWithRelevantInfoRVO.class) })
	@ResponseBody
	public RestResponse<?> removeWishProduct(@RequestBody WishProductRemoveSVO svo) throws RestException {
		// 세션 정보
		String cstId = SessionUtil.getCstId();
		svo.setCstId(cstId);

		RestResponse<?> restResponse = productService.removeWishProduct(svo);
		return restResponse;
	}

	@ApiOperation(value = "상품평 개수조회", notes = "상품평 개수 조회 API", response = Boolean.class)
	@RequestMapping(value = "/product/getGdasCount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<Integer> getGdasCount(@RequestBody GoodsAssessmentListSVO svo, HttpServletRequest request) throws RestException {
		
		svo.setDpYn(YN_Y);
		svo.setDelYn(YN_N);
		svo.setBestGdasYn(YN_N);
		svo.setImgAttYn(YN_N);
		svo.setPrdDtlCstId(SessionUtil.getCstId());

		switch (DeviceUtil.getDevice(request)) {
			case EC:
				svo.setMdaTpCd(EXPO_MDA_TP_CD_004);
				break;
			case MC:
			case APP:
				svo.setMdaTpCd(EXPO_MDA_TP_CD_005);
				break;
			default:
				break;
		}

		RestResponse<Integer> restResponse = productService.getGdasCount(svo);
		return restResponse;
	}

	/**
	 * 상품평점 조회
	 * 
	 * @param prdId
	 * @return
	 * @author removealot
	 * @throws RestException 
	 * @since 2019. 4. 15.
	 */
	@ApiOperation(value = "상품평점조회", notes = "상품평점조회 API", response = Boolean.class)
	@RequestMapping(value = "/product/getPrdEvaluationScore", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<ProductEvaluationScoreRVO> getPrdEvaluationScore(@RequestBody ProductEvaluationScoreSVO svo) throws RestException {
		RestResponse<ProductEvaluationScoreRVO> prdEvalScrRestResp = productService.getProductEvaluationScore(svo);
		ProductEvaluationScoreRVO prdEvalScrRvo = ProductCommonPresentation.adjustEvaluationScore(prdEvalScrRestResp);
		prdEvalScrRestResp.setData(prdEvalScrRvo);
		return prdEvalScrRestResp;
	}

	/**
	 * 상품평 수정
	 * 
	 * @author removealot
	 * @since 2019. 3. 21.
	 * @param prdId
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "상품평 수정", notes = "상품평 수정 API", response = Boolean.class)
	@RequestMapping(value = "/product/auth/modifyGdas", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	@RequestMapping(value = "/product/modifyGdas", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<?> modifyGdas(@RequestBody GoodsAssessmentModifySVO svo, HttpServletRequest request) throws RestException {
		// 세션 정보
		svo.setDpYn(svo.getDelYn().equals(YN_N) ? YN_Y : YN_N);
		setSystemId(svo, request);

		RestResponse<?> restResponse = productService.modifyGdas(svo);
		return restResponse;
	}
	
	/**
	 * 상품평 삭제
	 * 
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 6. 25.
	 */
	@ApiOperation(value = "상품평 삭제", notes = "상품평을 삭제합니다.", response = Boolean.class)
    @RequestMapping(value = "/product/auth/removeGdas", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
    @ResponseBody
    public RestResponse<?> removeGdas(@RequestBody GoodsAssessmentRemoveSVO svo, HttpServletRequest request)
            throws RestException {
		svo.setCstId(SessionUtil.getCstId());
		svo.setMdfprId(SessionUtil.getCstWebId());
		
		setSystemId(svo, request);
        return productService.removeGdas(svo);
    }

	@ApiOperation(value = "상품문의 개수조회", notes = "상품문의 개수 조회 API", response = Boolean.class)
	@RequestMapping(value = "/product/getPrdInqyCnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<Integer> getPrdInqyCnt(@RequestBody ProductInquirySVO svo) throws RestException {
		RestResponse<Integer> restResponse = productService.getPrdInqyCnt(svo);
		return restResponse;
	}

	@ApiOperation(value = "상품문의 저장", notes = "상품문의 저장 API", response = Boolean.class)
	@RequestMapping(value = "/product/auth/addPersonalInquiry", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	@RequestMapping(value = "/product/addPersonalInquiry", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<?> addPersonalInquiry(@RequestBody PersonalInquirySaveSVO svo, HttpServletRequest request) throws RestException {
		// 1:1문의랑 같은 API
		// 세션 정보
		String cstId = SessionUtil.getCstId();
		svo.setSrLclsId(SR_LCLS_ID);
		svo.setSrMclsId(SR_MCLS_ID);
		svo.setCstId(cstId);
		svo.setSmsReqsYn(svo.getSmsReqsYn() == null ? YN_N : YN_Y);
		svo.setEmailReqsYn(svo.getEmailReqsYn() == null ? YN_N : YN_Y);
		// 비밀글로 문의하기: 체크박스가 선택이 안되어있으면(=null이면) 공개임 --> 전시여부:Y
		svo.setDpYn(svo.getDpYn() == null ? YN_Y : YN_N);
		setSystemId(svo, request);

		RestResponse<?> restResponse = productService.addPersonalInquiry(svo);
		return restResponse;
	}

	@ApiOperation(value = "상품문의 삭제", notes = "상품문의 삭제 API", response = Boolean.class)
	@RequestMapping(value = "/product/auth/removePersonalInquiry", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	@RequestMapping(value = "/product/removePersonalInquiry", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<?> removePersonalInquiry(@RequestBody PersonalInquiryDeleteSVO svo, HttpServletRequest request)
			throws RestException {
		// 1:1문의랑 같은 API
		String cstId = SessionUtil.getCstId();
		svo.setCstId(cstId);
		svo.setSrLclsId("13");
		svo.setSrMclsId(SR_MCLS_ID);
		setSystemId(svo, request);

		RestResponse<?> restResponse = productService.removePersonalInquiry(svo);
		return restResponse;
	}

	@ApiOperation(value = "최근본 상품 등록", notes = "최근본 상품 등록 API")
	@RequestMapping(value = "/product/auth/addRecentProduct", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> addRecentProduct(@RequestBody RecentProductSVO recentProductSVO) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();

		recentProductSVO.setCstId(SessionUtil.getCstId());

		if (productService.addRecentProduct(recentProductSVO)) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResult(HttpStatus.OK, messageSource);
		} else {
			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}

		return restResponse;
	}

	@CrossOrigin("*")
	@ApiOperation(value = "최근본 상품 조회", notes = "최근본 상품 조회 API")
	@RequestMapping(value = "/product/auth/getRecentProduct", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<List<String>> getRecentProduct(HttpServletRequest request) throws RestException {
		RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
		String device = DeviceUtil.getDevice(request);
		
		try {
			restResponse.setData(productService.getRecentProduct(device));
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResult(HttpStatus.OK, messageSource);
		} catch (Exception e) {
			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}

		return restResponse;
	}
	@CrossOrigin("*")
	@ApiOperation(value = "상품평 정보 포함한 최근본 상품 조회", notes = "상품평 정보 포함한 최근본 상품 조회 API")
	@RequestMapping(value = "/product/auth/getRecentProductWithGdasInfo", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<List<ProductSummaryRVO>> getRecentProductWithGdasInfo(HttpServletRequest request) throws RestException {
		RestResponse<List<ProductSummaryRVO>> restResponse = new RestResponse<List<ProductSummaryRVO>>();
		
		List<ProductSummaryRVO> recentList = new ArrayList<ProductSummaryRVO>();
		String device = DeviceUtil.getDevice(request);
		List<String> resultString = new ArrayList<String>();
		
		try {
			resultString = productService.getRecentProduct(device);
			if(resultString.size() > 0) {
				List<String> prdIds = new ArrayList<String>();
				
				resultString.stream().limit(10).forEach(t -> { if(t.indexOf('|') > 0) { prdIds.add(t.split("\\|")[0]); } });
				
				if(prdIds.size() > 0) {
					// KSHOPSR-7349 해당 상품 코드의 상품평 정보(상품별 점수 총합, 총 갯수) 조회하여 정보 추가
					ProductSummarySVO svo = new ProductSummarySVO();
					
					svo.setPrdIds(prdIds);
					svo.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
					
					recentList = productService.getGdasScoreList(svo);
				}
			}
			restResponse.setData(recentList);
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResult(HttpStatus.OK, messageSource);
		} catch (Exception e) {
			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		
		return restResponse;
	}

	@ApiOperation(value = "최근본 상품 삭제", notes = "최근본 상품 삭제 API")
	@RequestMapping(value = "/product/auth/deleteRecentProduct", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> deleteRecentProduct(@RequestParam(value = "prdId", required = false) String prdId) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();

		if (productService.deleteRecentProduct(SessionUtil.getCstId(), prdId)) {
			// if(productService.deleteRecentProduct("201904165034", prdId)) {
			restResponse.setResult(HttpStatus.OK, messageSource);
		} else {
			restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}

		return restResponse;
	}

	@ApiOperation(value = "상품 공유 SMS 보내기", notes = "상품 공유 SMS 보내기용 API", response = Boolean.class)
	@RequestMapping(value = "/product/auth/sendSms", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductWithRelevantInfoRVO.class) })
	@ResponseBody
	public RestResponse<String> sendSms(@RequestBody ProductSmsShareSVO svo) throws RestException {
		if (StringUtils.isBlank(svo.getMessage()) && StringUtils.isBlank(svo.getUrl())) {
			throw new RestException("필수값 누락");
		}
		// 수신자 번호가 파라미터에 없으면
		if (StringUtils.isBlank(svo.getReceiver())) {
			if (StringUtils.isBlank(SessionUtil.getCstPhone())) {
				throw new RestException("필수값 누락");
			}
			svo.setReceiver(SessionUtil.getCstPhone());
		}

		RestResponse<String> resp = new RestResponse<>();
		resp.setData(productService.sendSms(svo.getUrl(), svo.getMessage(), svo.getReceiver(), svo.getSender()));
		resp.setResult(HttpStatus.OK, messageSource);
		return resp;
	}

	@ApiOperation(value = "상품 공유 SMS 메시지 만들기", notes = "상품 공유 SMS 메시지 만들기용 API", response = Boolean.class)
	@RequestMapping(value = "/product/generateSmsShareMessage", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductWithRelevantInfoRVO.class) })
	@ResponseBody
	public RestResponse<String> generateSmsShareMessage(@RequestBody ProductSmsShareSVO svo) throws RestException {
		if (StringUtils.isBlank(svo.getMessage()) && StringUtils.isBlank(svo.getUrl())) {
			throw new RestException("필수값 누락");
		}

		String message = productService.generateSmsShareMessage(svo.getUrl(), svo.getMessage());

		RestResponse<String> resp = new RestResponse<>();
		if (message == null) {
			resp.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		} else {
			resp.setData(message);
			resp.setResult(HttpStatus.OK, messageSource);
		}
		return resp;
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
	@RequestMapping(value = "/product/faultregistrationReportAdd", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductInfoResponse.class) })
	@ResponseBody
	public RestResponse<Boolean> faultregistrationReportAdd(@RequestBody ProductFaultregistrationReportSVO svo, HttpServletRequest request) throws RestException {
		if (StringUtils.isNotBlank(SessionUtil.getCstId())) {
			svo.setCstId(SessionUtil.getCstId());
		}
		svo.setInqyClsfTpCd(INQY_CLSF_TP_CD_03);
		svo.setAswrYn(YN_N);
		setSystemId(svo, request);
		
		RestResponse<Boolean> restResponse = productService.addFaultRegistrationReport(svo);
		if (restResponse == null) {
			restResponse = new RestResponse<Boolean>();
			restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);			
		}
		return restResponse;
	}
	
	@RequestMapping(value = "/product/getOrderLimitProduct", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public RestResponse<Map<String, Object>> getOrderLimitProduct(@Valid @RequestBody OrderLimitProductSVO[] svoArr) throws RestException {
		
		RestResponse<Map<String, Object>> resp = new RestResponse<>();
		
		for (OrderLimitProductSVO svo : svoArr) {
			OrderLimitProductRVO rvo = productService.getOrderLimitProduct(svo);
			
			if (rvo == null || !YN_Y.equals(rvo.getOrdLmtPrdYn())) {
				resp.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
				break;
			}
			else {
				boolean isOrdLmtOver = rvo.getOrdLmtQty() >= rvo.getTotalOrdQty() + svo.getOrdQty();
				resp.setResult(isOrdLmtOver ? HttpStatus.OK : HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
//				resp.setResultMessage(String.format("해당 상품은 %s일 내 %s개까지 구매 가능합니다.", rvo.getOrdLmtDur(), rvo.getOrdLmtQty()));
				resp.setResultMessage(String.format("일정 기간 내 %s개까지 구매 가능한 상품입니다.", rvo.getOrdLmtQty()));
				if (!isOrdLmtOver) {
					break;
				}
			}
		}
		return resp;
	}
	
	/**
	 * 상품 주문 건수 조회
	 * mkkim
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "상품 주문 건수 조회", notes = "상품 주문 건수 API")
    @RequestMapping(value = "/product/getOrderCountList", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
    @ResponseBody
    public RestResponse<List<ProductSummaryRVO>> getOrderCountList(@RequestBody ProductSummarySVO svo) throws RestException {
	    long start = System.currentTimeMillis(); // 수행시간 측정
	    RestResponse<List<ProductSummaryRVO>> restResponse = productService.getOrderCountList(svo);
        long end = System.currentTimeMillis();
        LOG.info(svo.getPrdIds()+ "의 Cache 수행시간 : "+ Long.toString(end-start));
        return restResponse;
    }
	
	/**
	 * 상품 주문 건수 조회
	 * mkkim
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "상품별 주문 건수 조회", notes = "상품별 주문 건수 API")
    @RequestMapping(value = "/product/getOrderCount", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
    @ResponseBody
    public RestResponse<ProductSummaryRVO> getOrderCount(@RequestBody ProductSummarySVO svo) throws RestException {
	    return productService.getOrderCount(svo);
    }
	
	
	/**
     * 캐쉬 삭제 
     * mkkim
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "상품 주문 건수 캐쉬 삭제", notes = "상품 주문 건수 캐쉬를 삭제 합니다.")
    @RequestMapping(value = "/product/removeOrderCountListCache", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "상품 주문 건수 캐쉬 삭제", response = DisplayTemplateRVO.class)
    })
    @ResponseBody
    public RestResponse<List<ProductSummaryRVO>> removeOrderCountListCache(@RequestBody ProductSummarySVO svo, BindingResult bindingResult) throws RestException {
        RestResponse<List<ProductSummaryRVO>> restResponse = productService.removeOrderCountListCache(svo);
        return restResponse;
    }

	/**
	 * 상품평 신고 등록
	 * 
	 * @since 2022. 2. 15.
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "상품평 신고 등록", notes = "상품평 신고 등록 API", response = Boolean.class)
	@RequestMapping(value = "/product/auth/addGdasReport", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<?> addGdasReport(@RequestBody GoodsAssessmentReportSVO svo, HttpServletRequest request) throws RestException {
		if(StringUtils.isNotBlank(SessionUtil.getCstId())) {
			svo.setCstId(SessionUtil.getCstId());
		}
		
		switch (DeviceUtil.getDevice(request)) {
			case EC:
				svo.setInstMdaTpCd(INST_MDA_TP_CD_001);
				break;
			case MC:
			case APP:
				svo.setInstMdaTpCd(INST_MDA_TP_CD_002);
				break;
			default:
				break;
		}
		
		setSystemId(svo, request);
		
		RestResponse<?> restResponse = productService.addGdasReport(svo);
		return restResponse;
	}
	
	/**
	 * 상품평 신고 삭제
	 * 
	 * @since 2022. 2. 15.
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "상품평 신고 삭제", notes = "상품평 신고 삭제 API", response = Boolean.class)
	@RequestMapping(value = "/product/auth/removeGdasReport", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<?> removeGdasReport(@RequestBody GoodsAssessmentReportSVO svo, HttpServletRequest request) throws RestException {
		svo.setCstId(SessionUtil.getCstId());
		svo.setRptCnlYn("Y");
		setSystemId(svo, request);
	return productService.removeGdasReport(svo);
	}
	
	@ApiOperation(value = "상품평 차단하기", notes = "상품평 차단하기 API", response = Boolean.class)
	@RequestMapping(value = "/gdas/cstShtf/add", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<?> gdasCstShtfAdd(@RequestBody GdasCstShtfRequest svo, HttpServletRequest request) throws RestException {
		
		if(StringUtil.isEmpty(svo.getPrdId()) || StringUtil.isEmpty(svo.getGdasNo()) )
			throw new RestException("상품평 식별자가 없습니다");
		
		svo.setCstId(SessionUtil.getCstId());
		
		RestResponse<?> restResponse = productService.addGdasCstShtf(svo);
		return restResponse;
	}
	
	@ApiOperation(value = "상품평 차단 해제", notes = "상품평 차단 해제 API", response = Boolean.class)
	@RequestMapping(value = "/gdas/cstShtf/remove", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<?> gdasCstShtfRemove(@RequestBody GdasCstShtfRequest svo, HttpServletRequest request) throws RestException {
		if(StringUtil.isEmpty(svo.getPrdId()) || StringUtil.isEmpty(svo.getGdasNo()) )
			throw new RestException("상품평 식별자가 없습니다");
		
		svo.setCstId(SessionUtil.getCstId());
		
		return productService.removeGdasCstShtf(svo);
	}

	@ApiOperation(value = "상품평 도움이 됐어요 등록", notes = "상품평 도움이 됐어요 등록", response = Boolean.class)
	@RequestMapping(value = "/gdas/rmd/add", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<?> gdasRmdAdd(@RequestBody GdasRmdRequest svo, HttpServletRequest request) throws RestException {
		if(StringUtil.isEmpty(svo.getPrdId()) || StringUtil.isEmpty(svo.getGdasNo()) || StringUtil.isEmpty(SessionUtil.getCstId()) )
			throw new RestException("상품평 식별자가 없습니다");

		svo.setCstId(SessionUtil.getCstId());

		switch (DeviceUtil.getDevice(request)) {
			case EC:
				svo.setInstMdaTpCd(INST_MDA_TP_CD_001);
				break;
			case MC:
			case APP:
				svo.setInstMdaTpCd(INST_MDA_TP_CD_002);
				break;
			default:
				break;
		}

		setSystemId(svo, request);

		return productService.addGdasRmd(svo);
	}
	@ApiOperation(value = "상품평 도움이 됐어요 해제", notes = "상품평 도움이 됐어요 해제", response = Boolean.class)
	@RequestMapping(value = "/gdas/rmd/remove", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<?> gdasRmdRemove(@RequestBody GdasRmdRequest svo, HttpServletRequest request) throws RestException {
		if(StringUtil.isEmpty(svo.getPrdId()) || StringUtil.isEmpty(svo.getGdasNo()) )
			throw new RestException("상품평 식별자가 없습니다");

		svo.setCstId(SessionUtil.getCstId());

		switch (DeviceUtil.getDevice(request)) {
			case EC:
				svo.setInstMdaTpCd(INST_MDA_TP_CD_001);
				break;
			case MC:
			case APP:
				svo.setInstMdaTpCd(INST_MDA_TP_CD_002);
				break;
			default:
				break;
		}

		setSystemId(svo, request);

		return productService.removeGdasRmd(svo);
	}

	@ApiOperation(value = "상품평 상세조회 (단일)", notes = "상품평 상세조회 (단일)", response = Boolean.class)
	@RequestMapping(value = "/gdas/getGdasDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<GoodsAssessmentRVO> getGdasDetail(@RequestBody GoodsAssessmentSVO svo, HttpServletRequest request) throws RestException {
		switch (DeviceUtil.getDevice(request)) {
			case EC:
				svo.setMdaTpCd(INST_MDA_TP_CD_001);
				break;
			case MC:
			case APP:
				svo.setMdaTpCd(INST_MDA_TP_CD_002);
				break;
			default:
				break;
		}

		setSystemId(svo, request);
		svo.setReviewCstId(SessionUtil.getCstId());

		RestResponse<GoodsAssessmentRVO> reviewRestResp = productService.getGdasDetail(svo);
		GoodsAssessmentRVO reviewRvo = ProductCommonPresentation.adjustReview(reviewRestResp);
		reviewRestResp.setData(reviewRvo);


		return reviewRestResp;
	}
	@ApiOperation(value = "사진 상품평 목록", notes = "사진 상품평 목록", response = Boolean.class)
	@RequestMapping(value = "/gdas/getPhotoGdasList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<PagingVO<GoodsAssessmentRVO>> getPhotoGdasList(@RequestBody GoodsAssessmentListSVO svo, HttpServletRequest request) throws RestException {
		switch (DeviceUtil.getDevice(request)) {
			case EC:
				svo.setMdaTpCd(INST_MDA_TP_CD_001);
				break;
			case MC:
			case APP:
				svo.setMdaTpCd(INST_MDA_TP_CD_002);
				break;
			default:
				break;
		}

		setSystemId(svo, request);

		final String reviewCstId = SessionUtil.getCstId();
		svo.setReviewCstId(reviewCstId);

		svo.setDpYn(YN_Y);
		svo.setDelYn(YN_N);
		svo.setMdaTpCd(EXPO_MDA_TP_CD_005);

		svo.setImgAttYn(YN_Y);
		// 페이징이 있어서..
		svo.setCurrentPage(svo.getCurrentPage());
		svo.setRowsPerList(svo.getRowsPerList());
		svo.setRowsPerPage(30);

		RestResponse<PagingVO<GoodsAssessmentRVO>> reviewRestResp = productService.getProductReviewList(svo);
		PagingVO<GoodsAssessmentRVO> reviewRvo = ProductCommonPresentation.adjustReviewList(reviewRestResp);
		reviewRestResp.setData(reviewRvo);

		return reviewRestResp;
	}

	@ApiOperation(value = "최근본 상품 등록", notes = "최근본 상품 등록 API")
	@RequestMapping(value = "/auth/product/addRecentProductNew", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> addRecentProductNew(@RequestBody RecentProductSVO recentProductSVO) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();

		// ToDo 회원 로그인 처리
		recentProductSVO.setCstId(SessionUtil.getCstId());

		if (productService.addRecentProductNew(recentProductSVO)) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResult(HttpStatus.OK, messageSource);
		} else {
			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}

		return restResponse;
	}

	@ApiOperation(value = "최근본 상품 조회", notes = "최근본 상품 조회 API")
	@PostMapping("/auth/product/getRecentProductNew")
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<List<String>> getRecentProductNew(@RequestBody RecentProductSVO recentProductSVO, HttpServletRequest request) throws RestException {
		RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
		String device = DeviceUtil.getDevice(request);

		try {
			restResponse.setData(productService.getRecentProductNew(device));
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResult(HttpStatus.OK, messageSource);
		} catch (Exception e) {
			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}

		return restResponse;
	}

	@ApiOperation(value = "최근본 상품 삭제", notes = "최근본 상품 삭제 API")
	@PostMapping(value = "/auth/product/deleteRecentProductNew")
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> deleteRecentProductNew(@RequestBody RecentProductSVO recentProductSVO) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();

		// ToDo 회원 로그인 처리

		if(productService.deleteRecentProductNew(SessionUtil.getCstId(), recentProductSVO.getPrdId())){
			restResponse.setResult(HttpStatus.OK, messageSource);
		} else {
			restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}

		return restResponse;
	}

	@ApiOperation(value = "최근본 상품 전체 삭제", notes = "최근본 상품 전체 삭제 API")
	@RequestMapping(value = "/auth/product/deleteRecentProductList", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> deleteRecentProductList(HttpServletRequest request) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();

		// ToDo 회원 로그인 처리
		if(productService.deleteRecentProductList(SessionUtil.getCstId())){
			restResponse.setResult(HttpStatus.OK, messageSource);
		} else {
			restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}

		return restResponse;
	}

	@ApiOperation(value = "최근 본 상품 비회원 상품요약정보 조회)", notes = "최근 본 상품 비회원 상품요약정보 조회")
	@PostMapping("/product/getNoUserRecentProductSummary")
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<List<String>> getNoUserRecentProductSummary(@RequestBody RecentProductSVO recentProductSVO, HttpServletRequest request) throws RestException {
		RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
		String device = DeviceUtil.getDevice(request);

		try {
			restResponse.setData(productService.getNoUserRecentProductSummary(recentProductSVO, device));
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResult(HttpStatus.OK, messageSource);
		} catch (Exception e) {
			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}

		return restResponse;
	}
}
