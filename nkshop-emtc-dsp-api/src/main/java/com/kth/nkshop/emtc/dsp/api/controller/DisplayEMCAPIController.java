package com.kth.nkshop.emtc.dsp.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.display.*;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwProductRVO;
import com.kth.nkshop.emtc.dsp.api.service.DisplayEMCService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/display")
@Api(value = "/display", description = "전시 EMC API Controller")
@RequiredArgsConstructor
public class DisplayEMCAPIController extends DefaultAPIController {
    private static final Logger LOG = LoggerFactory.getLogger(DisplayEMCAPIController.class);

    private final DisplayEMCService displayEMCService;
    private final MessageSource messageSource;

    @ApiOperation(value = "GNB 목록 조회", notes = "GNB 목록을 조회합니다.")
    @RequestMapping(value = "/getGnbList", method = RequestMethod.GET, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = GnbRVO[].class)
    })
    public RestResponse<List<GnbRVO>> getGnbList(@RequestParam String dmTpCd, @RequestParam String expoChnlTpCd) throws RestException {
        List<GnbRVO> gnbList = displayEMCService.getGnbList(dmTpCd, expoChnlTpCd);
        return new RestResponse<>(gnbList, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "GNB 목록 조회", notes = "GNB 목록을 조회합니다.")
    @RequestMapping(value = "/getGnbInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = GnbRVO[].class)
    })
    public RestResponse<List<GnbRVO>> getGnbInfo(@RequestBody GnbSVO gnbSVO) throws RestException {
        List<GnbRVO> gnbList = displayEMCService.getGnbInfo(gnbSVO);
        return new RestResponse<>(gnbList, HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "전시 페이지 정보 조회", notes = "전시 페이지 정보를 조회합니다.")
    @RequestMapping(value = "/getDspPageInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = DspPageRVO.class)
    })
    public RestResponse<DspPageRVO> getDspPageInfo(@RequestBody DspPageSVO dspPageSVO) throws RestException {
        try {
            if(StringUtil.isEmpty(dspPageSVO.getDpPageId())) {
                throw new RestException(HttpStatus.BAD_REQUEST.toString(), "dpPageId is required.");
            }
            DspPageRVO dspPageRVO = displayEMCService.getDspPageInfo(dspPageSVO);

            //수정: 페이지 정보 조회 시 조회 결과가 없다면 exception을 뱉지말고 response로 응답
            if(dspPageRVO == null) {
                LOG.error("getDspPageInfo Error - dpPageId: {}, message: {}",
                        dspPageSVO.getDpPageId(),"DisplayEmcController: getDspPageInfo : null, 페이지 정보를 찾을 수 없습니다.");
                return new RestResponse<>(null, HttpStatus.BAD_REQUEST, messageSource);
            }
            return new RestResponse<>(dspPageRVO, HttpStatus.OK, messageSource);
        }
        catch (RestException e) {
            LOG.error("getDspPageInfo Error - dpPageId: {}, message: {}",
                    dspPageSVO.getDpPageId(), e.getMessage(), e);
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), e.getMessage());
        }
        catch (Exception e) {
            LOG.error("getDspPageInfo Error - message: {}", e.getMessage(), e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.getMessage());
        }
    }

    @ApiOperation(value = "전시 구좌 상세 조회", notes = "전시페이지구좌ID로 구좌 상세 정보를 조회합니다.")
    @RequestMapping(value = "/getCrnDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "전시 구좌 상세 정보", response = DspCrnMasterRVO.class)
    })
    public RestResponse<DspCrnMasterRVO> getCrnDetail(
            @RequestBody DspCrnSVO dspCrnSVO) throws RestException {
        try {
            DspCrnMasterRVO crnDetail = displayEMCService.getCrnInfo(dspCrnSVO);
            return new RestResponse<>(crnDetail, HttpStatus.OK, messageSource);
        } catch (RestException e) {
            LOG.error("getCrnDetail RestException - crnId: {}, message: {}",
                    dspCrnSVO.getDpPageCrnId(), e.getMessage(), e);
            throw e;

        } catch (Exception e) {
            LOG.error("getCrnDetail Error - crnId: {}, message: {}",
                    dspCrnSVO.getDpPageCrnId(), e.getMessage(), e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.getMessage());

        }
    }

    @ApiOperation(value = "전시 구좌 PGM 상세 조회", notes = "구좌 PGM 상세 정보를 조회합니다.")
    @RequestMapping(value = "/getCrnPgmDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "전시 구좌 상세 정보", response = DspCrnMasterRVO.class)
    })
    public RestResponse<List<DspPgmRVO>> getCrnPgmDetail(
            @RequestBody DspPgmSVO dspPgmSVO) throws RestException {
        try {
            List<DspPgmRVO> crnPgmDetail = displayEMCService.getCrnPgmDetail(dspPgmSVO);
            return new RestResponse<>(crnPgmDetail, HttpStatus.OK, messageSource);
        } catch (Exception e) {
            LOG.error(e.toString());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    @ApiOperation(value = "숏폼 프로그램코드 VOD리스트 조회", notes = "숏폼 프로그램코드 VOD리스트를 조회합니다.")
    @RequestMapping(value = "/getCrnPgmVodList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "숏폼 프로그램코드 VOD리스트 정보", response = DspCrnMasterRVO.class)
    })
    public RestResponse<List<RvwProductRVO>> getCrnPgmVodList(
            @RequestBody DspCrnSVO dspCrnSVO) throws RestException {
        try {
            List<RvwProductRVO> crnPgmVodList = displayEMCService.getCrnPgmVodList(dspCrnSVO);
            return new RestResponse<>(crnPgmVodList, HttpStatus.OK, messageSource);
        } catch (Exception e) {
            LOG.error(e.toString());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }


    @ApiOperation(value = "전시 페이지 BO 미리보기용 정보 조회", notes = "전시 페이지 BO 미리보기용 정보를 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = DspPageRVO.class)
    })
    @GetMapping("/preview/page/{dpPageId}")
    public RestResponse<DspPageRVO> getDspPreviewPageInfo(@PathVariable("dpPageId") String dpPageId) throws RestException {
        DspPageRVO dspPageRVO = displayEMCService.getDspPreviewPageInfo(dpPageId);
        if(dspPageRVO == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(dspPageRVO, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "전시 구좌 BO 미리보기용 상세 조회", notes = "전시페이지구좌ID로 구좌 BO 미리보기용 상세 정보를 조회합니다.")
    @RequestMapping(value = "/preview/crn/{dpPageCrnId}", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "전시 구좌 상세 정보", response = DspCrnMasterRVO.class)
    })
    public RestResponse<DspCrnMasterRVO> getPreviewCrnDetailInfo(
            @PathVariable String dpPageCrnId) throws RestException {
        try {
            DspCrnMasterRVO crnDetail = displayEMCService.getPreviewCrnDetailInfo(dpPageCrnId);
            return new RestResponse<>(crnDetail, HttpStatus.OK, messageSource);
        } catch (Exception e) {
            LOG.error(e.toString());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }


    @ApiOperation(value = "카테고리별 도메인구분코드 조회", notes = "전시카테고리코드ID로 도메인구분코드를 조회합니다.")
    @GetMapping("/getDmTpCdByCtgrCdId")
    @ApiResponses({
            @ApiResponse(code = 200, message = "도메인구분코드", response = String.class)
    })
    public RestResponse<String> getDmTpCdByCtgrCdId(@RequestParam(name="ctgrCdId"  , required=false) String ctgrCdId) throws RestException {
        String dmTpCd = displayEMCService.getDmTpCdByCtgrCdId(ctgrCdId);
        return new RestResponse<>(dmTpCd, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "하위카테고리 조회", notes = "전시카테고리코드ID로 하위카테고리를 조회합니다.")
    @GetMapping("/getSubCategories")
    @ApiResponses({
            @ApiResponse(code = 200, message = "도메인구분코드", response = CategoryRVO.class)
    })
    public RestResponse<List<CategoryRVO>> getSubCategories(@RequestParam(name="ctgrCdId") String ctgrCdId) throws RestException {
        List<CategoryRVO> ctgrCdList = displayEMCService.getSubCategories(ctgrCdId);
        return new RestResponse<>(ctgrCdList, HttpStatus.OK, messageSource);
    }
}
