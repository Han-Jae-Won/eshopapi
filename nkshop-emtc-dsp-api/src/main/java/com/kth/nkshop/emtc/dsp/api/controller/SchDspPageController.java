package com.kth.nkshop.emtc.dsp.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.search.SchDspPageRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchInfoSVO;
import com.kth.nkshop.emtc.dsp.api.service.SchDspPageService;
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

import java.util.List;

@Slf4j
@RestController
@RequestMapping(value = "/api/schDspPage")
@Api(value = "/schDspPage", description = "검색전")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
@RequiredArgsConstructor
public class SchDspPageController extends DefaultAPIController {

    private final SchDspPageService schDspPageService;

    private final MessageSource messageSource;

    @ApiOperation(value = "검색", notes = "검색전 기획전 목록 조회")
    @PostMapping("/getSchDspPageList")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "요청성공", response = RestResponse.class),
    })
    @ResponseBody
    public RestResponse<List<SchDspPageRVO>> getSchDspPageList(@RequestBody SchInfoSVO schInfoSVO) throws RestException {

        List<SchDspPageRVO> schDspPageInfo = schDspPageService.getSchDspPageList(schInfoSVO);

        return new RestResponse<>(schDspPageInfo, HttpStatus.OK, messageSource);
    }
}
