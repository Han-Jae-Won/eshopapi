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

import java.util.List;

import javax.validation.Valid;

import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.domain.dsp.etc.FooterRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.dsp.api.service.CodeService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryProductSVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupAllRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupSVO;
import com.kth.nkshop.emtc.domain.dsp.display.MainBannerRVO;
import com.kth.nkshop.emtc.domain.dsp.display.WishAndBasketProductRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerBrandRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentListWIthoutTemplateSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerProductRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSpecialPlanRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;
import com.kth.nkshop.emtc.dsp.api.service.DisplayService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2018. 12. 19.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 19.    JoHyunChul        최초작성
 *      </pre>
 */

@RestController
@RequestMapping("/api/display")
@Api(value = "/display", description = "전시")
public class DisplayApiController extends DefaultAPIController {
    private static final Logger LOG = LoggerFactory.getLogger(DisplayApiController.class);
    
    @Autowired
    private MessageSource messageSource;
    
    @Autowired
    DisplayService displayService;

    @Autowired
    CodeService codeService;
    
    @ApiOperation(value = "템플릿 조회", notes = "템플릿을 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getDpTmpl", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = DisplayTemplateRVO.class)
    })
    public RestResponse<DisplayTemplateRVO> getDisplayTemplate(@Valid @RequestBody DisplayTemplateSVO svo, BindingResult bindingResult) throws RestException {
        
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        DisplayTemplateRVO rvo = displayService.getDisplayTemplate(svo);
        RestResponse<DisplayTemplateRVO> restResponse = new RestResponse<>();
        
        if(rvo != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvo);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("템플릿정보가 존재하지 않습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "전시구좌 조회", notes = "전시구좌를 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getDpCrn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = DisplayCornerRVO.class)
    })
    public RestResponse<DisplayCornerRVO> getDisplayCorner(@Valid @RequestBody DisplayCornerSVO svo, BindingResult bindingResult) throws RestException {
        
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        DisplayCornerRVO rvo = displayService.getDisplayCorner(svo);
        RestResponse<DisplayCornerRVO> restResponse = new RestResponse<>();
        
        if(rvo != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvo);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("구좌정보가 존재하지 않습니다.");
        }
        
        return restResponse;
    }

    @ApiOperation(value = "전시구좌 컨텐츠 조회", notes = "전시구좌 컨테츠를 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getDpCtnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = DisplayCornerContentRVO.class)
    })
    public RestResponse<PagingVO<DisplayCornerContentRVO>> getDisplayCornerContentList(@Valid @RequestBody DisplayCornerContentSVO svo, BindingResult bindingResult) throws RestException {
        
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        PagingVO<DisplayCornerContentRVO> pagingVo = displayService.getDisplayCornerContentList(svo);
        RestResponse<PagingVO<DisplayCornerContentRVO>> restResponse = new RestResponse<>();
        
        if(pagingVo != null && pagingVo.getList() != null && pagingVo.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVo);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("컨텐츠정보가 존재하지 않습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "전시구좌 상품 조회", notes = "전시구좌 상품을 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getDpPrd", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = DisplayCornerProductRVO.class)
    })
    public RestResponse<PagingVO<DisplayCornerProductRVO>> getDisplayCornerProductList(@Valid @RequestBody DisplayCornerContentSVO svo, BindingResult bindingResult) throws RestException {
        
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        PagingVO<DisplayCornerProductRVO> pagingVo = displayService.getDisplayCornerProductList(svo);
        RestResponse<PagingVO<DisplayCornerProductRVO>> restResponse = new RestResponse<>();
        
        if(pagingVo != null && pagingVo.getList() != null && pagingVo.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVo);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("상품정보가 존재하지 않습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "전시구좌 기획전 조회", notes = "전시구좌 기획전을 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getDpSpdp", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = DisplayCornerSpecialPlanRVO.class)
    })
    public RestResponse<PagingVO<DisplayCornerSpecialPlanRVO>> getDisplayCornerSpecialPlanList(@Valid @RequestBody DisplayCornerContentSVO svo, BindingResult bindingResult) throws RestException {
        
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        PagingVO<DisplayCornerSpecialPlanRVO> pagingVo = displayService.getDisplayCornerSpecialPlanList(svo);
        RestResponse<PagingVO<DisplayCornerSpecialPlanRVO>> restResponse = new RestResponse<>();
        
        if(pagingVo != null && pagingVo.getList() != null && pagingVo.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVo);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("기획전정보가 존재하지 않습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "전시구좌 브랜드 조회", notes = "전시구좌 브랜드를 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getDpBrnd", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = DisplayCornerSpecialPlanRVO.class)
    })
    public RestResponse<PagingVO<DisplayCornerBrandRVO>> getDIsplayCornerBrandList(@Valid @RequestBody DisplayCornerContentSVO svo, BindingResult bindingResult) throws RestException {
        
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        PagingVO<DisplayCornerBrandRVO> pagingVo = displayService.getDIsplayCornerBrandList(svo);
        RestResponse<PagingVO<DisplayCornerBrandRVO>> restResponse = new RestResponse<>();
        
        if(pagingVo != null && pagingVo.getList() != null && pagingVo.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVo);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("브랜드정보가 존재하지 않습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "전시카테고리 전체 조회", notes = "전시카테고리를 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getAllDpCtgr", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = DisplayCategoryRVO[].class)
    })
    public RestResponse<List<DisplayCategoryRVO>> getAllLevelDisplayCategoryList(@Valid @RequestBody DisplayCategorySVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);
        
        List<DisplayCategoryRVO> rvoList = displayService.getAllLevelDisplayCategoryList(svo);
        
        if(rvoList != null && rvoList.size() > 0) {
            return new RestResponse<>(rvoList, HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }

    @ApiOperation(value = "전시카테고리 루트레벨 조회", notes = "전시카테고리 루트레벨을 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getRootDpCtgr", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = DisplayCategoryRVO[].class)
    })
    public RestResponse<List<DisplayCategoryRVO>> getRootDisplayCategoryList(@Valid @RequestBody DisplayCategorySVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);

        List<DisplayCategoryRVO> rvoList = displayService.getRootDisplayCategoryList(svo);

        if (CollectionUtils.isEmpty(rvoList)) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }

        return new RestResponse<>(rvoList, HttpStatus.OK, messageSource);
    }
    
    @ApiOperation(value = "하위 전시카테고리 조회", notes = "특정 전시카테고리의 자식카테고리를 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getDpCtgrWithChild", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = DisplayCategoryRVO[].class)
    })
    public RestResponse<DisplayCategoryRVO> getDisplayCategoryWithChild(@Valid @RequestBody DisplayCategorySVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("getDpCtgrWithChild svo : {}", svo);
        checkValidation(bindingResult);
        
        DisplayCategoryRVO rvo = displayService.getDisplayCategoryWithChild(svo);
        
        if(rvo != null) {
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "하위 전시카테고리 조회", notes = "특정 전시카테고리의 자식카테고리를 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getChildDpCtgr", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = DisplayCategoryRVO[].class)
    })
    public RestResponse<List<DisplayCategoryRVO>> getChildDisplayCategoryList(@Valid @RequestBody DisplayCategorySVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo : {}", svo);
        checkValidation(bindingResult);
        
        List<DisplayCategoryRVO> rvoList = displayService.getChildDisplayCategoryList(svo);
        
        if(rvoList != null && rvoList.size() > 0) {
            return new RestResponse<>(rvoList, HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "전시카테고리 상품 조회", notes = "전시카테고리 상품을 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getDpCtgrPrd", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = ProductWithRelevantInfoRVO.class)
    })
    public RestResponse<PagingVO<ProductSummaryRVO>> getDisplayCategoryProductList(@Valid @RequestBody DisplayCategoryProductSVO svo, BindingResult bindingResult) throws RestException {
        
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        PagingVO<ProductSummaryRVO> pagingVo = displayService.getDisplayCategoryProductList(svo);
        
        if(pagingVo != null && pagingVo.getList() != null && pagingVo.getList().size() > 0) {
            return new RestResponse<>(pagingVo, HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "전시카테고리 상품 조회", notes = "전시카테고리 상품을 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getDpCtgrTvPrd", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = ProductWithRelevantInfoRVO.class)
    })
    public RestResponse<PagingVO<ProductSummaryRVO>> getDisplayCategoryTvProductList(@Valid @RequestBody DisplayCategoryProductSVO svo, BindingResult bindingResult) throws RestException {
        
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        PagingVO<ProductSummaryRVO> pagingVo = displayService.getDisplayCategoryTvProductList(svo);
        
        if(pagingVo != null && pagingVo.getList() != null && pagingVo.getList().size() > 0) {
            return new RestResponse<>(pagingVo, HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "단축url 생성", notes = "단축url을 생성합니다.")
    @RequestMapping(value = "/getShortUrl", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "단축url 생성")
    })
    @ResponseBody
    public RestResponse<ShortUrlRVO> getShortUrl(@Valid @RequestBody ShortUrlSVO shortUrlSVO, BindingResult bindingResult) throws RestException{
        RestResponse<ShortUrlRVO> restResponse = new RestResponse<ShortUrlRVO>();
        ShortUrlRVO shortUrlRVO = new ShortUrlRVO();
        
        shortUrlRVO = displayService.getShortUrl(shortUrlSVO);
        
        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(shortUrlRVO);
        
        return restResponse;
    }
    
    @ApiOperation(value = "템플릿 전시구좌 조회", notes = "템플릿과 전시구좌목록을 조회합니다.")
    @RequestMapping(value = "/getCategoryTemplate", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "템플릿 전시구좌 조회", response = DisplayTemplateRVO.class)
    })
    @ResponseBody
    public RestResponse<DisplayTemplateRVO> getCategoryTemplate(@RequestBody @Valid DisplayTemplateSVO templateSvo, BindingResult bindingResult) throws RestException {
        LOG.info("templateSvo : {}", templateSvo);
        checkValidation(bindingResult);
        
        DisplayTemplateRVO rvo = displayService.getCategoryTemplate(templateSvo);
        
        if(null != rvo) {
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "전시구좌 조회", notes = "전시구좌를 조회합니다.")
    @RequestMapping(value = "/getCategoryCorner", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "전시구좌 조회", response = DisplayTemplateRVO.class)
    })
    @ResponseBody
    public RestResponse<DisplayCornerRVO> getCategoryCorner(@RequestBody @Valid DisplayCornerSVO cornerSvo, BindingResult bindingResult) throws RestException {
        LOG.info("cornerSvo : {}", cornerSvo);
        checkValidation(bindingResult);
        
        DisplayCornerRVO rvo = displayService.getCategoryCorner(cornerSvo);
        
        if(null != rvo) {
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "전시팝업 목록조회", notes = "전시팝업 목록을 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getDisplayPopupList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = DisplayPopupRVO[].class)
    })
    public RestResponse<List<DisplayPopupAllRVO>> getDisplayPopupList(@RequestBody @Valid DisplayPopupSVO popupSvo, BindingResult bindingResult) throws RestException {
        LOG.info("popupSvo : {}", popupSvo);
        checkValidation(bindingResult);
        
        List<DisplayPopupAllRVO> displayPopupList = displayService.getDisplayPopupList(popupSvo);
        
        if(null != displayPopupList && displayPopupList.size() > 0) {
            return new RestResponse<>(displayPopupList, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }

    @ApiOperation(value = "비정형 카테고리조회", notes = "비정형 카테고리를 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getNotDisplayCategory", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = DisplayCategoryRVO[].class)
    })
    public RestResponse<List<DisplayCategoryRVO>> getNotDisplayCategory(@RequestBody @Valid DisplayCategorySVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);

        List<DisplayCategoryRVO> categoryRvoList = displayService.getNotDisplayCategory(svo);

        if(null != categoryRvoList && categoryRvoList.size() > 0) {
            return new RestResponse<>(categoryRvoList, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "통합 전시팝업 목록조회", notes = "통합 전시팝업 목록을 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getCombineDisplayPopupList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = DisplayPopupRVO[].class)
    })
    public RestResponse<List<DisplayPopupAllRVO>> getCombineDisplayPopupList(@RequestBody @Valid DisplayPopupSVO popupSvo, BindingResult bindingResult) throws RestException {
        LOG.info("popupSvo : {}", popupSvo);
        checkValidation(bindingResult);
        
        List<DisplayPopupAllRVO> displayPopupList = displayService.getCombineDisplayPopupAllList(popupSvo);
        
        if(null != displayPopupList && displayPopupList.size() > 0) {
            return new RestResponse<>(displayPopupList, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "전시팝업 목록조회", notes = "전시팝업 목록을 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getDisplayPreviewPopupList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = DisplayPopupRVO[].class)
    })
    public RestResponse<DisplayPopupAllRVO> getDisplayPreviewPopupList(@RequestBody @Valid DisplayPopupSVO popupSvo, BindingResult bindingResult) throws RestException {
        LOG.info("popupSvo : {}", popupSvo);
        checkValidation(bindingResult);
        
        DisplayPopupAllRVO displayPopupList = displayService.getDisplayPreviewPopupList(popupSvo);
        
        if(null != displayPopupList ) {
            return new RestResponse<>(displayPopupList, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "헤더 오늘의 키워드 조회", notes = "헤더 오늘의 키워드를 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getCornerItemContent", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = DisplayCornerContentSVO[].class)
    })
    public RestResponse<List<DisplayCornerContentRVO>> getCornerItemContent(@RequestBody @Valid DisplayCornerContentSVO popupSvo, BindingResult bindingResult) throws RestException {
        LOG.info("popupSvo : {}", popupSvo);
        checkValidation(bindingResult);
        
        List<DisplayCornerContentRVO> displayCornerItemList = displayService.getCornerItemContent(popupSvo);
        
        if(null != displayCornerItemList && displayCornerItemList.size() > 0) {
            return new RestResponse<>(displayCornerItemList, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "기획전,이벤트카테고리 조회", notes = "기획전,이벤트카테고리를 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getCategoryRelatedContent", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = DisplayCategoryRVO[].class)
    })
    public RestResponse<List<DisplayCategoryRVO>> getCategoryRelatedContent(@RequestBody @Valid DisplayCategorySVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);

        List<DisplayCategoryRVO> categoryRvoList = displayService.getCategoryRelatedContent(svo);
        
        if(null != categoryRvoList && categoryRvoList.size() > 0) {
            return new RestResponse<>(categoryRvoList, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
	@ApiOperation(value = "템플릿 없이 카테고리에 직접 연결된 전시구좌 컨텐츠 조회", notes = "템플릿 없이 카테고리에 직접 연결된 전시구좌 컨텐츠 조회", response = Boolean.class)
	@RequestMapping(value = "/getDisplayCornerContentListWIthoutTemplate", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = DisplayCornerRVO.class) })
	public RestResponse<DisplayCornerRVO> getDisplayCornerContentListWIthoutTemplate(
			@Valid @RequestBody DisplayCornerContentListWIthoutTemplateSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo : {}", svo);
		checkValidation(bindingResult);

		DisplayCornerRVO rvoList = displayService.getDisplayCornerContentListWIthoutTemplate(svo);
		RestResponse<DisplayCornerRVO> restResponse = new RestResponse<>();

		if (rvoList != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvoList);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("컨텐츠정보가 존재하지 않습니다.");
		}

		return restResponse;
	}
	
	@ApiOperation(value = "카테고리별 팩상품 조회", notes = "카테고리별 팩상품을 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getDealprdByCategory", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = ProductSummaryRVO[].class)
    })
    public RestResponse<List<ProductSummaryRVO>> getDealprdByCategory(@RequestBody @Valid DisplayCategoryProductSVO categorySvo, BindingResult bindingResult) throws RestException {
        LOG.info("popupSvo : {}", categorySvo);
        checkValidation(bindingResult);
        
        List<ProductSummaryRVO> productList = displayService.getDealprdByCategory(categorySvo);
        
        if(null != productList && productList.size() > 0) {
            return new RestResponse<>(productList, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
	
	@ApiOperation(value = "메인 배너 조회", notes = "메인 배너 조회", response = Boolean.class)
	@RequestMapping(value = "/getMainBanner", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = MainBannerRVO.class) })
	public RestResponse<MainBannerRVO> getMainBanner() throws RestException {
		MainBannerRVO rvoList = displayService.getMainBanner();
		RestResponse<MainBannerRVO> restResponse = new RestResponse<>();

		if (rvoList != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvoList);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("컨텐츠정보가 존재하지 않습니다.");
		}

		return restResponse;
	}
			
	@ApiOperation(value = "카테고리명으로 카테고리 조회", notes = "카테고리명으로 카테고리 조회", response = DisplayCategoryRVO.class)
	@RequestMapping(value = "/getCategoryByName", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과", response = DisplayCategoryRVO.class) })
	public RestResponse<DisplayCategoryRVO> getCategoryByName(@RequestBody DisplayCategorySVO displayCategorySVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        DisplayCategoryRVO rvo = displayService.getCategoryByName(displayCategorySVO);
		RestResponse<DisplayCategoryRVO> restResponse = new RestResponse<>();

		if (rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("카테고리 정보가 존재하지 않습니다.");
		}

		return restResponse;
	}
    
    @ApiOperation(value = "마케팅 동의팝업 미노출일수 조회", notes = "마케팅 동의팝업 미노출일수 조회", response = Boolean.class)
    @RequestMapping(value = "/getAgreePopExpireDay", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = MainBannerRVO.class) })
    public RestResponse<String> getAgreePopExpireDay() throws RestException {
        String agreePopExpireDay = displayService.getAgreePopExpireDay();
        RestResponse<String> restResponse = new RestResponse<>();

        if (StringUtils.isNotEmpty(agreePopExpireDay)) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(agreePopExpireDay);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("컨텐츠정보가 존재하지 않습니다.");
        }

        return restResponse;
    }
    
    @ApiOperation(value = "상품추천용 찜/장바구니 상품코드 조회", notes = "상품추천용 찜/장바구니 상품코드 조회", response = Boolean.class)
    @RequestMapping(value = "/getWishAndBasketProduct", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = WishAndBasketProductRVO.class) })
    public RestResponse<WishAndBasketProductRVO> getWishAndBasketProduct(@RequestBody @Valid DisplayTemplateSVO templateSvo, BindingResult bindingResult) throws RestException {
    	checkValidation(bindingResult);
    	
    	RestResponse<WishAndBasketProductRVO> restResponse = new RestResponse<>();
    	
    	WishAndBasketProductRVO wishAndBasketProduct = displayService.getWishAndBasketProduct(templateSvo);
    	
    	if (wishAndBasketProduct != null) {
    		restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(wishAndBasketProduct);
    	}else {
    		restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품이 존재하지 않습니다.");
    	}
    	
    	return restResponse;
    }

    @ApiOperation(value = "대표자명, 개인정보관리책임자명 조회", notes = "대표자명, 개인정보관리책임자명을 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getFooterInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = DisplayCategoryRVO[].class)
    })
    public RestResponse<FooterRVO> getFooterInfo() throws RestException {
        // 로직 변경시 emc DisplayApiController 의 getFooterInfo() 메소드도 같이 변경해야 함
        CommCodeVO commCodeVo = new CommCodeVO();
        commCodeVo.setCodeGrpId("CRR_FOOTER");
        
        List<CommCodeVO> rvoList = codeService.getBOCodeInfo(commCodeVo);
        FooterRVO rvo = new FooterRVO();

        if(null != rvoList && rvoList.size() > 0) {
            for(CommCodeVO vo : rvoList) {
                if("00".equals(vo.getCode())) rvo.setDlgtNm(vo.getUsrDfnt1Val());
                if("10".equals(vo.getCode())) rvo.setRspprNm(vo.getUsrDfnt1Val());
            }
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        } else {
            rvo.setDlgtNm("-");
            rvo.setRspprNm("-");
            
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        }
    }
}
