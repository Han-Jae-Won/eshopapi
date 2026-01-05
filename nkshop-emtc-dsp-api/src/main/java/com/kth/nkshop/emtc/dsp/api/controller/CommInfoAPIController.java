package com.kth.nkshop.emtc.dsp.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoSVO;
import com.kth.nkshop.emtc.dsp.api.service.CommInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping(value = "/api/commInfo")
@Api(value = "/commInfo", description = "전시공통정보 API")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class CommInfoAPIController extends DefaultAPIController {
    private static final Logger log = LoggerFactory.getLogger(CommInfoAPIController.class);

    @Autowired
    private CommInfoService commInfoService;

    @ApiOperation(value = "전시 공통 정보 상세 조회 API", notes = "전시 공통 정보 상세를 조회합니다.")
    @RequestMapping(value = "/commInfoDetail", method = RequestMethod.GET, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = CommInfoRVO.class) })
    @ResponseBody
    public RestResponse<CommInfoRVO> selectDspCommInfoDetail(
            @RequestParam String clsCdId,
            @RequestParam String cdGrpId,
            @RequestParam String cdVal) throws RestException {
        RestResponse<CommInfoRVO> restResponse = new RestResponse<>();

        CommInfoRVO commInfoDetail = commInfoService.commInfoDetail(clsCdId, cdGrpId, cdVal);
        if(commInfoDetail != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(commInfoDetail);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("전시공통정보가 존재하지 않습니다.");
        }

        return restResponse;
    }


    @ApiOperation(value = "전시 공통 정보 관리 목록 조회 API", notes = "동일한 분류코드 ID와 코드그룹 ID로 등록된 전시 공통 정보 관리 목록을 조회합니다.")
    @PostMapping("/commInfoList")
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = CommInfoRVO.class) })
    public RestResponse<List<CommInfoRVO>> selectDspCommInfoList(@Valid @RequestBody CommInfoSVO svo) {
        RestResponse<List<CommInfoRVO>> restResponse = new RestResponse<>();

        List<CommInfoRVO> commInfoRVOList = commInfoService.commInfoList(svo);

        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(commInfoRVOList);

        return restResponse;
    }
}
