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

package com.kth.nkshop.emc.cstord.web.service.impl;

import java.util.List;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.ProductService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockParentRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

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

@Service("OrdProductServiceImpl")
public class ProductServiceImpl implements ProductService {
    @SuppressWarnings("unused")
    private static final Logger LOG = LoggerFactory.getLogger(ProductServiceImpl.class);
    @Autowired
    private MessageSource messageSource;
    @Autowired
    private RestUtil restUtil;
    /** 전시 API URL */
    @Value("${api.dsp.url}")
    private String dspApiUrl;
    /** 전시 API URL */
    @Value("${api.custord.url}")
    private String custordApiUrl;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * {@inheritDoc}
     *
     * @author removealot
     * @since 2019. 3. 21.
     * @param svo
     * @return
     * @throws RestException
     * @throws JsonProcessingException
     */
    @Override
    @SuppressWarnings("unchecked")
    public RestResponse<List<ProductWithRelevantInfoRVO>> getProductList(@Valid ProductSVO svo) throws RestException {
        RestResponse<List<ProductWithRelevantInfoRVO>> restResp = null;
        try {
            restResp = (RestResponse<List<ProductWithRelevantInfoRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/product/productList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
        return restResp;
    }
    
    /**
	 * {@inheritDoc}
	 *
	 * @author removealot
	 * @since 2019. 4. 29.
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<PackproductRVO> getPackproduct(PackproductSVO svo) throws RestException {
		RestResponse<PackproductRVO> restResp = null;
		try {
			restResp = (RestResponse<PackproductRVO>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/packproduct/packproduct", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		return restResp;
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public String getOasisProduct(ProductSVO svo) throws RestException {
		CommCodeVO ccvo = new CommCodeVO();
		ccvo.setCodeGrpId("OASIS_EMDLV_PRD");
		
		String oasisPrdYn = CodeConstants.YN_N;
		try {
			RestResponse<List<CommCodeVO>> restResp = (RestResponse<List<CommCodeVO>>) restUtil.sendPOSTRestFul(custordApiUrl + "/code/getBoCode", ccvo, RestResponse.class, restUtil.getHeader()).getBody();
			if (HttpStatus.OK.toString().equals(restResp.getResultCode())) {
            	List<CommCodeVO> oasisPrdList = objectMapper.convertValue(restResp.getData(), new TypeReference<List<CommCodeVO>>() {});
            	
            	if (oasisPrdList != null && oasisPrdList.size() > 0) {
            		for (CommCodeVO oasisPrd : oasisPrdList) {
            			if (oasisPrd.getCode().equals(svo.getPrdId())) {
        					oasisPrdYn = CodeConstants.YN_Y;
        					break;
        				}
            			
            		}
            	}
            }
			
		} catch (Exception e) {
			LOG.error(">>>>>>>새벽배송상품 조회:{}", e);
		}
		return oasisPrdYn;
	}
	
	@Override
	public List<UnitProductWithStockParentRVO> findOptionList(UnitProductListSVO svo) throws RestException {
		List<UnitProductWithStockParentRVO> returnMap = null;
	
	    try {
	    	RestResponse<List<UnitProductWithStockParentRVO>> restResponse = ((ResponseEntity<RestResponse<List<UnitProductWithStockParentRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/unitProductListWithStock", svo, RestResponse.class, restUtil.getHeader())).getBody();
		    if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
		    	objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		        returnMap = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<UnitProductWithStockParentRVO>>() {});
			}
		} catch (ResourceAccessException e) {
		    LOG.error("findOptionList ResourceAccessException : ", e);
		    if (e.getCause() instanceof RestException) {
		        throw (RestException) e.getCause();
		    } else {
		        throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		    }
		} catch (Exception e) {
		    LOG.error("findOptionList Exception : ", e);
	        throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	    }
    
        return returnMap;
	}
	
	@Override
    public List<ProductCategoryRVO> getProductCategoryInfo(ProductSummarySVO svo) throws RestException {
        List<ProductCategoryRVO> list = null;
        try {
            RestResponse<List<ProductCategoryRVO>> restResponse = ((ResponseEntity<RestResponse<List<ProductCategoryRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/getProductCategoryInfo", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if(HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                list = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<ProductCategoryRVO>>() {});
            }
        } catch(Exception e) {
            //throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        	return list;
        }
        
        return list;
    }

	/**
	 * 기타 공통 코드 조회
	 */
	public List<CommCodeVO> getBOCodeList(CommCodeVO codeVo) throws RestException {
		List<CommCodeVO> codeList = null;
		try {
			RestResponse<List<CommCodeVO>> restResponse = ((ResponseEntity<RestResponse<List<CommCodeVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/code/getBOCode", codeVo, RestResponse.class, restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				codeList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CommCodeVO>>() {
				});
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}

		return codeList;
	}
}