package com.kth.nkshop.emc.dsp.web.controller.api;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.dsp.web.service.CommInfoService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController("DspCommInfoApiController")
@RequestMapping(value = "/web/api")
@Api(value = "/web/api", description = "전시공통정보 API")
public class CommInfoAPIController extends DefaultAPIController {

    @Qualifier("DspCommInfoServiceImpl")
    @Autowired
    private CommInfoService commInfoService;

    @ApiOperation(value = "전시 공통 정보 상세 조회 API", notes = "전시 공통 정보 상세를 조회합니다.")
    @RequestMapping(value = "/commInfo/commInfoDetail", method = RequestMethod.GET, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = CommInfoRVO.class) })
    @ResponseBody
    public RestResponse<CommInfoRVO> selectDspCommInfoDetail(
            @RequestParam String clsCdId,
            @RequestParam String cdGrpId,
            @RequestParam String cdVal) throws RestException {

        return commInfoService.commInfoDetail(clsCdId, cdGrpId, cdVal);
    }

    @ApiOperation(value = "전시 공통 정보 관리 목록 조회 API", notes = "동일한 분류코드 ID와 코드그룹 ID로 등록된 전시 공통 정보 관리 목록을 조회합니다.")
    @PostMapping("/commInfo/commInfoList")
    public RestResponse<List<CommInfoRVO>> selectDsCommInfoList(@Valid @RequestBody CommInfoSVO svo) throws RestException {
        return commInfoService.commInfoList(svo);
    }

    @ApiOperation(value = "CSV 파일 읽기",
            notes = "파일 경로와 파일명을 받아서 CSV 파일 내용을 반환합니다.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "요청성공", response = RestResponse.class),
            @ApiResponse(code = 404, message = "파일을 찾을 수 없음", response = RestResponse.class),
            @ApiResponse(code = 500, message = "서버 내부 오류", response = RestResponse.class),
    })
    @GetMapping(value = "/commInfo/readCsvFile", produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> readCsvFile(
            @RequestParam(value = "filePath", required = false, defaultValue = "") String filePath,
            @RequestParam(value = "fileName", required = true) String fileName) throws RestException {

        List<String> csvLines = commInfoService.readCsvFile(filePath, fileName);

        RestResponse<List<String>> restResponse = new RestResponse<>();
        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(csvLines);
        return restResponse;
    }
}
