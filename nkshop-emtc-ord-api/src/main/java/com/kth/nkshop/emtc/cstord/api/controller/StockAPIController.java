/**
 * [KShopping] version [1.0.0]
 *
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 * This is a proprietary software of kth corp, and you may not use this file except in compliance
 * with license agreement with kth corp. Any redistribution or use of this software, with or without
 * modification shall be strictly prohibited without prior written approval of kth corp, and the
 * copyright notice above does not evidence any actual or intended publication of such software.
 *
 */

package com.kth.nkshop.emtc.cstord.api.controller;

import java.util.List;

import javax.validation.Valid;

import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.StopWatch;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.service.StockService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockSVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 임시주문서 처리 controller
 *
 * @author Dorothy
 * @since 2019. 1. 21.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 21.    Dorothy        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/api/stock")
@Api(value = "/api/stock", description = "재고")
public class StockAPIController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(StockAPIController.class);

//    @Autowired
//    private MessageSource messageSource;

    @Autowired
    private StockService stockService;

    @ApiOperation(value = "전시상품 재고 조회", notes = "전시상품ID의 하위 상품 속성 재고를 조회합니다.", response = StockRVO[].class)
    @RequestMapping(value = "/selectProductOrdPssQtyList", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses(
            {@ApiResponse(code = 200, message = "전시상품 속성 재고 목록", response = StockRVO[].class)}
            )
    @ResponseBody
    public RestResponse<List<StockRVO>> selectProductOrdPssQtyList(@Valid @RequestBody StockSVO stockSVO, BindingResult bindingResult) 
            throws RestException {
    	StopWatch watch = new StopWatch();
		watch.start();
		
        checkValidation(bindingResult);
        List<StockRVO> prdStockOrdQtyList =  stockService.getProductOrdPssQty(stockSVO);
        
        RestResponse<List<StockRVO>> restResponse = new RestResponse<List<StockRVO>>();

        watch.stop();
		LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
        
        if (CollectionUtils.isEmpty(prdStockOrdQtyList)) {
        	LOG.info("상품 주문가능재고 정보가 없습니다. (dpPrdId: {}, untSeq: {})", stockSVO.getDpPrdId(), stockSVO.getUntSeq());
        	restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품 주문가능재고 정보가 없습니다.");
        } else {
	        restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(prdStockOrdQtyList);
        }
		return restResponse;
    }
    
    
    @ApiOperation(value = "TV 편성표 재고 조회", notes = "TV 편성표의 하위 상품 속성 재고를 조회합니다.", response = StockRVO[].class)
    @RequestMapping(value = "/getTvshoppingPssQtyList", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses(
            {@ApiResponse(code = 200, message = "TV 편성표 재고 목록", response = TvshoppingScheduleWithProductRVO[].class)}
            )
    @ResponseBody
    public RestResponse<List<TvshoppingScheduleWithProductRVO>> getTvshoppingPssQtyList(@Valid @RequestBody List<TvshoppingScheduleWithProductRVO> tvShoppingListRVO, BindingResult bindingResult) 
            throws RestException {
        StopWatch watch = new StopWatch();
        
        RestResponse<List<TvshoppingScheduleWithProductRVO>> restResponse = new RestResponse<List<TvshoppingScheduleWithProductRVO>>();
        
        if (StringUtil.isEmpty(tvShoppingListRVO.get(0).getBrdBgnDtm())) {
            LOG.info("tvShoppingListRVO 정보가 없습니다.");
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("tvShoppingListRVO 정보가 없습니다.");
        }
        
        watch.start();
        checkValidation(bindingResult);
        
        for (TvshoppingScheduleWithProductRVO tvRvo : tvShoppingListRVO) {
            StockSVO stockSVO = new StockSVO();
            stockSVO.setBrdBgnDtm(tvRvo.getBrdBgnDtm());
            stockSVO.setBrdSchdId(tvRvo.getBrdSchdId());
            for (ProductSummaryRVO tvShoppingSVO : tvRvo.getProductList() ) {
                stockSVO.setDpPrdId(tvShoppingSVO.getDpPrdId());
                List<StockRVO> prdStockOrdQtyList =  stockService.getTvshoppingPssQtyList(stockSVO);
                tvShoppingSVO.setStockList(prdStockOrdQtyList);
            }
        }
        watch.stop();
        
        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(tvShoppingListRVO);
        
        return restResponse;
    }
}
