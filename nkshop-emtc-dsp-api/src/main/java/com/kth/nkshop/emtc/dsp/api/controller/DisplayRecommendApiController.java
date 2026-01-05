package com.kth.nkshop.emtc.dsp.api.controller;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.apache.commons.collections.MapUtils;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.display.DaisyRecommendationRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayRecommendGnbSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;
import com.kth.nkshop.emtc.dsp.api.service.DisplayRecommendApiService;
import com.kth.nkshop.emtc.dsp.api.service.DisplayService;
import com.kth.nkshop.emtc.dsp.api.service.ProductService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@RequestMapping("/api/recommend")
@Api(value = "/display", description = "전시")
public class DisplayRecommendApiController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(DisplayRecommendApiController.class);

    @Autowired
    private MessageSource messageSource;
    
    @Autowired
    private DisplayRecommendApiService displayRecommendApiService;
    
    @ApiOperation(value = "추천GNB 상품목록 조회", notes = "추천GNB 상품목록을 조회합니다.")
    @RequestMapping(value = "/getRecommendGnbPrdIds", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "추천GNB 상품목록 조회", response = List.class)
    })
    @ResponseBody
    public RestResponse<List<Map<String, Object>>> getRecommendGnbPrdIds(
    		@RequestBody DisplayRecommendGnbSVO recommendGnbSvo) throws RestException {
        LOG.info("#####recommendGnbSvo={}", recommendGnbSvo);
        
        //
        String ctgrCdId = recommendGnbSvo.getCtgrCdId();
        String tmplNo = recommendGnbSvo.getTmplNo();
        String dpCrnNo = recommendGnbSvo.getDpCrnNo();
        int currentPage = recommendGnbSvo.getCurrentPage();
        int rowsPerPage = recommendGnbSvo.getRowsPerPage();
        
        //추천데이터.조회.
        List<Map<String, Object>> recommendGnbRvo = displayRecommendApiService.getRecommendGnbPrdIds(ctgrCdId, tmplNo, dpCrnNo, currentPage, rowsPerPage);
        
        if(null != recommendGnbRvo) {
            return new RestResponse<>(recommendGnbRvo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
}
