package com.kth.nkshop.emtc.dsp.api.controller;

import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.dsp.api.service.DisplayCategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping(value = "/api/data")
public class XRedisDataCacheController {

    final MessageSource messageSource;
    final DisplayCategoryService displayCategoryService;

    @RequestMapping(value = "getDisplayCategoryList", produces = MediaType.APPLICATION_JSON_VALUE, method = RequestMethod.POST)
    public RestResponse<List<DisplayCategoryRVO>> getDisplayCategoryList(@RequestParam(value="ctgrCdId",required = false) String ctgrCdId){
        try{
            List<DisplayCategoryRVO> res = displayCategoryService.getDisplayCategoryList(ctgrCdId);
            return new RestResponse<>(res, HttpStatus.OK, messageSource);
        }catch (Exception e){
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }

    @RequestMapping(value = "getMenuDisplayCategoryList", produces = MediaType.APPLICATION_JSON_VALUE, method = RequestMethod.POST)
    public RestResponse<List<DisplayCategoryRVO>> getMenuDisplayCategoryList(@RequestBody DisplayCategorySVO svo){
        try{
            return new RestResponse<>(displayCategoryService.getMenuDisplayCategoryList(svo.getExpoMdaTpCd()), HttpStatus.OK, messageSource);
        }catch (Exception e){
            log.error("error in getDisplayCategoryMenu. expoMdaTpCd = " + svo.getExpoMdaTpCd(), e);
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }
}
