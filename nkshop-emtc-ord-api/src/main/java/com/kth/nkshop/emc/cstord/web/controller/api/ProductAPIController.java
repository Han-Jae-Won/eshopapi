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

package com.kth.nkshop.emc.cstord.web.controller.api;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.cstord.web.service.ProductService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.AuthRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductMasterWithComponentsRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.product.SaleStatus;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockParentRVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author sehun
 * @since 2019. 5. 8.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 8.    sehun        최초작성
 *      </pre>
 */
@RestController("OrdProductAPIController")
@RequestMapping(value = "/web/api")
@Api(value = "/web/api", description = "상품API")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class ProductAPIController extends DefaultAPIController  {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(ProductAPIController.class);
    
    @Autowired
    private ProductService productService;
    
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
		LOG.info("svo: " + svo);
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
			setRealTrueActualSaleStatusDescription(productModel);
		}
		
		List<ProductWithRelevantInfoRVO> cloneList = new ArrayList<>();
		for (ProductWithRelevantInfoRVO ele : productList) {
			cloneList.add(generateLimitedRVO(ele));
		}
		restResponse.setData(cloneList);
		return restResponse;
	}
    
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
		LOG.info("svo: " + svo);
		if (StringUtils.isNotBlank(SessionUtil.getCstId())) {
			svo.setCstId(SessionUtil.getCstId());
			svo.setSessionCstClsfCd(SessionUtil.getCstClsfCd());
			svo.setClientMediaType(ClientMediaType.chooseTypeByDevice(DeviceUtil.getDevice(request)).toString());
		}
		RestResponse<PackproductRVO> restResponse = productService.getPackproduct(svo);
		
		// 응답하는 데이터 제한
		PackproductRVO packproduct
				= objectMapper.convertValue(restResponse.getData(), PackproductRVO.class);
		restResponse.setData(generateLimitedRVO(packproduct));
		return restResponse;
	}

	@ApiOperation(value = "새벽배송상품 조회", notes = "새벽배송상품 조회용 API", response = Boolean.class)
	@RequestMapping(value = "/oasis/product", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public RestResponse<String> getOasisProduct(HttpServletRequest request, @RequestBody ProductSVO svo) throws RestException {
		LOG.info("svo: " + svo);
		
		RestResponse<String> restResponse = new RestResponse<String>();
		restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("새벽배송상품조회");
        restResponse.setData(productService.getOasisProduct(svo));
		
        return restResponse;
	}

	@ApiOperation(value = "상품 옵션 및 재고 조회", notes = "상품 옵션 및 재고 조회", response = Boolean.class)
	@RequestMapping(value = "/product/optionList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public List<UnitProductWithStockParentRVO> getProductOptionList(HttpServletRequest request, @RequestBody ProductSVO svo) throws RestException {
		LOG.info("svo:{}", svo.toString());
		
		UnitProductListSVO unitProductListSVO = new UnitProductListSVO();
        unitProductListSVO.setPackproduct(false);
        
        if (StringUtil.isNotEmpty(svo.getDpPrdIdYn()) && "N".equals(svo.getDpPrdIdYn())) {
			unitProductListSVO.setPrdId(svo.getPrdId());
			unitProductListSVO.setDpPrdIdYn(svo.getDpPrdIdYn());
        } else {
        	unitProductListSVO.setDpPrdId(svo.getPrdId());
        }

		List<UnitProductWithStockParentRVO> tempOrderSVOS = new ArrayList<>();

		List<String> prdIds = Arrays.asList(svo.getPrdIds());

		for (String prdId : prdIds) {
			unitProductListSVO = new UnitProductListSVO();
			unitProductListSVO.setPackproduct(false);

			unitProductListSVO.setDpPrdId(prdId);
			tempOrderSVOS.addAll(productService.findOptionList(unitProductListSVO));
		}

        return tempOrderSVOS;
	}

	/**
	 * 상품의 일부 정보만 담은 새 객체 생성
	 * 
	 * @param origin
	 * @return
	 * @throws JsonProcessingException
	 * @author removealot
	 * @since 2019. 4. 15.
	 */
	private ProductWithRelevantInfoRVO generateLimitedRVO(ProductWithRelevantInfoRVO origin) {
		// 자바스크립트에서 사용할 JSON 만들기
		ProductWithRelevantInfoRVO clone = new ProductWithRelevantInfoRVO();
		clone.setPrdId(origin.getPrdId());
		clone.setDpPrdId(origin.getDpPrdId());
		clone.setPrdNm(origin.getPrdNm());
		clone.setSellable(origin.isSellable());
		clone.setSaleStatus(origin.getSaleStatus());
		clone.setOriginalPrice(origin.getOriginalPrice());
		clone.setLowestPrice(origin.getLowestPrice());
		clone.setUnitList(origin.getUnitList());
		clone.setMinOrdQty(origin.getMinOrdQty());
		clone.setMaxOrdQty(origin.getMaxOrdQty());
		clone.setOrdLmtPrdYn(origin.getOrdLmtPrdYn());
		clone.setOrdLmtDur(origin.getOrdLmtDur());
		clone.setOrdLmtQty(origin.getOrdLmtQty());
		clone.setVodList(origin.getVodList());
		clone.setPkprdId(origin.getPkprdId());
		clone.setThumbnailList(origin.getThumbnailList());
		clone.setBroadcastBrotherList(origin.getBroadcastBrotherList());
		clone.setSaleStatusDescription(origin.getSaleStatusDescription());
		clone.setCartDisable(origin.isCartDisable());
		clone.setCounsel(origin.isCounsel());
		clone.setFoodlike(origin.isFoodlike());
		clone.setVodList(origin.getVodList());
		clone.setDelegated(origin.isDelegated());
		clone.setActualGift(origin.getActualGift());
		clone.setAddComponents(origin.getAddComponents());
		//2020.05.28 NKSHOPEMC-3 단일옵션이 아닌경우 옵션 노출되도록 수정 
		clone.setSingleOptionYN(origin.getSingleOptionYN());
		clone.setBrdSchdId(origin.getBrdSchdId());
		clone.setPresentPssYN(origin.getPresentPssYN());
		clone.setAdltPrdYn(origin.getAdltPrdYn());
		return clone;
	}
	
	/**
	 * 팩상품의 일부 정보만 담은 새 객체 생성
	 * 
	 * @param origin
	 * @return
	 * @throws JsonProcessingException
	 * @author removealot
	 * @since 2019. 4. 15.
	 */
	private PackproductRVO generateLimitedRVO(PackproductRVO origin) {
		PackproductRVO clone = new PackproductRVO();
		
		PackproductMasterWithComponentsRVO cloneStructure = new PackproductMasterWithComponentsRVO();
		PackproductMasterWithComponentsRVO originStructure = origin.getStructure();
		cloneStructure.setPkprdId(originStructure.getPkprdId());
		cloneStructure.setPkprdClsfCd(originStructure.getPkprdClsfCd());
		clone.setStructure(cloneStructure);
		
		clone.setPoop(generateLimitedRVO(origin.getPoop()));
		
		List<ProductWithRelevantInfoRVO> cloneList = new ArrayList<>();
		for (ProductWithRelevantInfoRVO ele : origin.getProductList()) {
			cloneList.add(generateLimitedRVO(ele));
		}
		clone.setProductList(cloneList);
		
		clone.setSellable(origin.isSellable());
		clone.setSaleStatus(origin.getSaleStatus());
		clone.setSaleStatusDescription(origin.getSaleStatusDescription());
		
		return clone;
	}
	
	/**
	 * 전시용 판매상태설명 설정
	 * 
	 * @param productModel
	 * @author removealot
	 * @since 2019. 7. 12.
	 */
	private void setRealTrueActualSaleStatusDescription(ProductWithRelevantInfoRVO productModel) {
		// 바로구매바 텍스트 설정
		if (productModel.getSaleStatus() == null) {
			productModel.setSaleStatus(SaleStatus.NOT_FOR_SALE);
		}
		productModel.setSaleStatusDescription(productModel.getSaleStatus().getDescription());
	}
	
	
}
