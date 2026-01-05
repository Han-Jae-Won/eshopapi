package com.kth.nkshop.emtc.dsp.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.search.SchQckSrchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchQckSrchSVO;
import com.kth.nkshop.emtc.dsp.api.service.SchQckSrchService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping(value = "/api/schQckSrch")
@Api(value = "/schQckSrch", description = "검색바로가기")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
@RequiredArgsConstructor
public class SchQckSrchController extends DefaultAPIController {

    private final SchQckSrchService sctQckSrchService;

    private final MessageSource messageSource;

    @ApiOperation(value = "검색", notes = "검색 키인시 검색 바로가기 정보 조회")
    @PostMapping("/getSchQckSrchInfo")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "요청성공", response = RestResponse.class),
    })
    @ResponseBody
    public RestResponse<SchQckSrchRVO> getSchQckSrchInfo(@RequestBody SchQckSrchSVO searchQckSrchSVO) throws RestException {

        SchQckSrchRVO schQckSrchList = sctQckSrchService.getSchQckSrchInfo(searchQckSrchSVO);

        return new RestResponse<>(schQckSrchList, HttpStatus.OK, messageSource);
    }
}
