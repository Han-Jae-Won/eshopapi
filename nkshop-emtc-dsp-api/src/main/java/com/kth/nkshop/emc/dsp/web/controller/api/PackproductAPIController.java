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

import static com.kth.nkshop.emc.common.util.CodeConstants.*;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.dsp.web.service.ProductService;
import com.kth.nkshop.emc.dsp.web.service.impl.ProductCommonPresentation;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.product.PackGoodsAssessmentListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * dsp-web 패키지 팩상품 API 컨트롤러
 *
 * @author removealot
 * @since 2019. 5. 14.
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 5. 14.   removealot  최초 생성
 * </pre>
 */
@RestController("DspPackproductAPIController")
@RequestMapping(value = "/web/api")
@Api(value = "/web/api", description = "팩상품API")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class PackproductAPIController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(PackproductAPIController.class);

	@Autowired
	private ProductService productService;
	
	private static final ObjectMapper objectMapper = new ObjectMapper()
			.setSerializationInclusion(Include.NON_NULL).configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	
	/**
	 * 팩상품 조회
	 * 
	 * @param request
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 5. 14.
	 */
	@ApiOperation(value = "팩상품 조회", notes = "팩상품 조회용 API", response = Boolean.class)
	@RequestMapping(value = "/packproduct/packproduct", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductWithRelevantInfoRVO.class) })
	@ResponseBody
	public RestResponse<PackproductRVO> packproduct(HttpServletRequest request, @RequestBody PackproductSVO svo)
			throws RestException {
		if (StringUtils.isNotBlank(SessionUtil.getCstId())) {
			svo.setCstId(SessionUtil.getCstId());
			svo.setSessionCstClsfCd(SessionUtil.getCstClsfCd());
			svo.setClientMediaType(ClientMediaType.chooseTypeByDevice(DeviceUtil.getDevice(request)).toString());
		}
		RestResponse<PackproductRVO> restResponse = productService.getPackproduct(svo);
		
		// 응답하는 데이터 제한
		PackproductRVO packproduct
				= objectMapper.convertValue(restResponse.getData(), PackproductRVO.class);
		restResponse.setData(ProductCommonPresentation.cloneLimitedRVO(packproduct));
		return restResponse;
	}
	
	@ApiOperation(value = "팩상품 구성상품의 평점 평균 조회", notes = "팩상품 구성상품의 평점 평균 조회 API", response = Boolean.class)
	@RequestMapping(value = "/packproduct/getPackEvaluationScore", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<ProductEvaluationScoreRVO> getPackEvaluationScore(@RequestBody ProductEvaluationScoreSVO svo) throws RestException {
		//평점
		RestResponse<List<ProductEvaluationScoreRVO>> prdEvalScrRestResp = productService.getPackEvaluationScore(svo);
		RestResponse<ProductEvaluationScoreRVO> restResponse = new RestResponse<ProductEvaluationScoreRVO>();
		ProductEvaluationScoreRVO totalEvalScrRvo = new ProductEvaluationScoreRVO();
		
		restResponse.setResultCode(prdEvalScrRestResp.getResultCode());
		restResponse.setResultMessage(prdEvalScrRestResp.getResultMessage());
		
		List<ProductEvaluationScoreRVO> list = objectMapper.convertValue(prdEvalScrRestResp.getData(), new TypeReference<List<ProductEvaluationScoreRVO>>() {});
		if(CollectionUtils.isNotEmpty(list)) {
			for(ProductEvaluationScoreRVO ele : list) {
				totalEvalScrRvo.setGdasSumScr(totalEvalScrRvo.getGdasSumScr()+ele.getGdasSumScr());
				totalEvalScrRvo.setGdasCunt(totalEvalScrRvo.getGdasCunt()+ele.getGdasCunt());
			}
			totalEvalScrRvo.setGdasAvgScr(Math.round(totalEvalScrRvo.getGdasSumScr()/totalEvalScrRvo.getGdasCunt()));
			int gdasAvgScr = totalEvalScrRvo.getGdasAvgScr();
			int starScore = gdasAvgScr%10 == 0 ? gdasAvgScr/10 : (gdasAvgScr/10)+1;
			totalEvalScrRvo.setStarScore(String.valueOf(starScore));
			
			restResponse.setData(totalEvalScrRvo);
		}
		return restResponse;
	}
	
	@ApiOperation(value = "팩상품 상품평 개수조회", notes = "팩상품 상품평 개수 조회 API", response = Boolean.class)
	@RequestMapping(value = "/packproduct/getPackGdasCount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<Integer> countPackPrdGdas(@RequestBody PackGoodsAssessmentListSVO svo) throws RestException {
		svo.setDpYn(YN_Y);
		svo.setDelYn(YN_N);
		svo.setImgAttYn(YN_N);
		svo.setBestGdasYn(YN_N);
		RestResponse<Integer> restResponse = productService.getPackGdasCount(svo);
		return restResponse;
	}
	
	@ApiOperation(value = "팩상품 상품문의 개수조회", notes = "팩상품 상품문의 개수 조회 API", response = Boolean.class)
	@RequestMapping(value = "/packproduct/getPackprdInqyCount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
	@ResponseBody
	public RestResponse<Integer> getPackprdInqyCount(@RequestBody ProductInquirySVO svo) throws RestException {
		RestResponse<Integer> restResponse = productService.getPrdInqyCnt(svo);
		return restResponse;
	}
}
