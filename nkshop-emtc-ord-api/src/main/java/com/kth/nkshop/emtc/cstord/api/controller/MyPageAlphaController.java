package com.kth.nkshop.emtc.cstord.api.controller;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.MypageAlphaService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointRVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명]
 *
 * @author heomh
 * @since 2021. 09. 27.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2021. 09. 27.    heomh        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/api/mypage/alpha")
@Api(value = "/mypage/alpha", description = "마이페이지 알파포인트")
public class MyPageAlphaController extends DefaultAPIController {
	
	private static final Logger LOG = LoggerFactory.getLogger(MyPageAlphaController.class);
    
    @Autowired
    private MypageAlphaService mypageAlphaService;
	
    @ApiOperation(value = "알파포인트 합계 조회", notes = "알파포인트 합계 정보를 조회합니다.", response = SavePointRVO.class)
    @RequestMapping(value = "/getSummaryAlphaPoint", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "알파포인트 합계 조회", response = SavePointRVO.class)
    })
    @ResponseBody
    public RestResponse<AlphaPointSummaryRVO> getSummaryAlphaPoint(@Valid @RequestBody AlphaPointSummarySVO alphaPointSummarySVO, BindingResult bindingResult) throws RestException{
        LOG.info("alphaPointSummarySVO: " + alphaPointSummarySVO);
        
        checkValidation(bindingResult);
        AlphaPointSummaryRVO alphaPointSummaryRVO = mypageAlphaService.getSummaryAlphaPoint(alphaPointSummarySVO);
        RestResponse<AlphaPointSummaryRVO> restResponse = new RestResponse<AlphaPointSummaryRVO>();

        if(alphaPointSummaryRVO != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(alphaPointSummaryRVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "알파포인트 전환/사용/소멸예정 내역조회", notes = "알파포인트 전환/사용/소멸예정 내역을 조회합니다.", response = SavePointRVO[].class)
    @RequestMapping(value = "/getAlphaPointList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "적립금 적립/사용/소멸예정 내역조회", response = SavePointRVO[].class)
    })
    @ResponseBody
    public RestResponse<PagingVO<AlphaPointRVO>> getAlphaPointList(@Valid @RequestBody AlphaPointSVO alphaPointSVO, BindingResult bindingResult) throws RestException{
        LOG.info("alphaPointSVO: " + alphaPointSVO);
        
        checkValidation(bindingResult);
        
        RestResponse<PagingVO<AlphaPointRVO>> restResponse = new RestResponse<>();
        PagingVO<AlphaPointRVO> pagingVO = mypageAlphaService.getAlphaPointList(alphaPointSVO);
        
        
        if (pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "알파포인트 상세 내역조회", notes = "알파포인트 상세 내역을 조회합니다.", response = SavePointRVO[].class)
    @RequestMapping(value = "/getAlphaPointDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "적립금 적립/사용/소멸예정 내역조회", response = SavePointRVO[].class)
    })
    @ResponseBody
    public RestResponse<AlphaPointInfoRVO> getAlphaPointDetail(@Valid @RequestBody AlphaPointInfoSVO alphaPointInfoSVO, BindingResult bindingResult) throws RestException{
        LOG.info("alphaPointInfoSVO: " + alphaPointInfoSVO);
        
        checkValidation(bindingResult);
        
        RestResponse<AlphaPointInfoRVO> restResponse = new RestResponse<>();
        AlphaPointInfoRVO rvo = mypageAlphaService.getAlphaPointDetail(alphaPointInfoSVO);
        
        
        if(rvo != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvo);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "알파포인트 환불가능 금액 조회", notes = "알파포인트 환불가능 금액 정보를 조회합니다.", response = SavePointRVO.class)
    @RequestMapping(value = "/getRfnPssAlphaPoint", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "알파포인트 환불가능 금액 조회", response = SavePointRVO.class)
    })
    @ResponseBody
    public RestResponse<AlphaPointSummaryRVO> getRfnPssAlphaPoint(@Valid @RequestBody AlphaPointSummarySVO alphaPointSummarySVO, BindingResult bindingResult) throws RestException{
        LOG.info("alphaPointSummarySVO: " + alphaPointSummarySVO);
        
        checkValidation(bindingResult);
        AlphaPointSummaryRVO alphaPointSummaryRVO = mypageAlphaService.getRfnPssAlphaPoint(alphaPointSummarySVO);
        RestResponse<AlphaPointSummaryRVO> restResponse = new RestResponse<AlphaPointSummaryRVO>();

        if(alphaPointSummaryRVO != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(alphaPointSummaryRVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
}
