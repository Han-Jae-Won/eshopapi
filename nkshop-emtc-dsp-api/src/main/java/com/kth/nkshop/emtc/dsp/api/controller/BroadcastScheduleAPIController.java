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

import java.time.LocalDateTime;
import java.util.List;

import javax.validation.Valid;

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
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.BroadcastScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvPlusScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvPlusScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleForAllianceSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.dsp.api.service.BroadcastScheduleService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 방송편성표 조회 API 컨트롤러
 *
 * @author removealot
 * @since 2019. 2. 18.
 * @version
 * @see
 *
 *      <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 2. 18.   removealot  최초 생성
 *      </pre>
 */
@RestController
@RequestMapping(value = "/api/broadcastSchedule")
@Api(value = "/broadcastSchedule", description = "방송편성표")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class BroadcastScheduleAPIController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(BroadcastScheduleAPIController.class);
	@Autowired
	private BroadcastScheduleService broadcastScheduleService;

	/**
	 * 제휴API: TV쇼핑 편성 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 13.
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "제휴API: TV쇼핑 편성 목록 조회", notes = "제휴API: TV쇼핑 편성 목록 조회", response = Boolean.class)
	@RequestMapping(value = "/alliance/tvshoppingScheduleList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = BroadcastScheduleWithProductRVO.class) })
	@ResponseBody
	public RestResponse<List<BroadcastScheduleWithProductRVO>> allianceTvshoppingScheduleList(
			@Valid @RequestBody TvshoppingScheduleForAllianceSVO svo, BindingResult bindingResult) throws RestException {
		StopWatch watch = new StopWatch();
		watch.start();
		
		LOG.debug("svo: " + svo.toString());
		checkValidation(bindingResult);

		// TODO removealot: 쿼리에서 VOD 스트리밍 주소 추가 필요

		// 현재 시각
		LocalDateTime now = LocalDateTime.now();
		List<BroadcastScheduleWithProductRVO> scheduleList = broadcastScheduleService.getTvshoppingScheduleList(svo.getSearchStartDate(),
				svo.getSearchEndDate(), ClientMediaType.valueOfIAESafe(svo.getClientMediaType()), now, svo.getCstId(), svo.getSessionCstClsfCd());

		RestResponse<List<BroadcastScheduleWithProductRVO>> restResponse = new RestResponse<List<BroadcastScheduleWithProductRVO>>();
		if (scheduleList.isEmpty()) {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("편성표가 존재하지 않습니다.");
			return restResponse;
		} else {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(scheduleList);
		}
		
		watch.stop();
		LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());

		return restResponse;
	}

    @ApiOperation(value = "현재 TV쇼핑 편성 정보 조회", notes = "현재 TV쇼핑 편성 정보 조회", response = Boolean.class)
    @RequestMapping(value = "/getCurrentTvShoppingSchedule", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = TvPlusScheduleWithProductRVO.class) })
    @ResponseBody
    public RestResponse<TvshoppingScheduleWithProductRVO> getCurrentTvShoppingScheduleProduct(@Valid @RequestBody TvshoppingScheduleSVO svo,
            BindingResult bindingResult) throws RestException {
        StopWatch watch = new StopWatch();
        watch.start();
        
        LOG.debug("svo: " + svo.toString());
        checkValidation(bindingResult);

        RestResponse<TvshoppingScheduleWithProductRVO> restResponse
                = new RestResponse<TvshoppingScheduleWithProductRVO>();

        // 목록 조회
        TvshoppingScheduleWithProductRVO rvo = broadcastScheduleService.getCurrentTvShoppingScheduleProduct(svo);


        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(rvo);
        
        watch.stop();
        LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
        
        return restResponse;
    }
    
    @ApiOperation(value = "현재 TV쇼핑 편성 정보 조회", notes = "현재 TV쇼핑 편성 정보 조회", response = Boolean.class)
    @RequestMapping(value = "/getCertainCurrentTvShoppingSchedule", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = TvPlusScheduleWithProductRVO.class) })
    @ResponseBody
    public RestResponse<TvshoppingScheduleWithProductRVO> getCertainCurrentTvShoppingScheduleProduct(@Valid @RequestBody TvshoppingScheduleSVO svo,
            BindingResult bindingResult) throws RestException {
        StopWatch watch = new StopWatch();
        watch.start();
        
        LOG.debug("svo: " + svo.toString());
        checkValidation(bindingResult);

        RestResponse<TvshoppingScheduleWithProductRVO> restResponse
                = new RestResponse<TvshoppingScheduleWithProductRVO>();

        // 목록 조회
        TvshoppingScheduleWithProductRVO rvo = broadcastScheduleService.getCertainCurrentTvShoppingScheduleProduct(svo);


        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(rvo);
        
        watch.stop();
        LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
        
        return restResponse;
    }
    
    /**
     * 
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "현재 TV플러스 편성 정보 조회", notes = "현재 TV플러스 편성 정보 조회", response = Boolean.class)
    @RequestMapping(value = "/getCurrentTvPlusSchedule", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = TvPlusScheduleWithProductRVO.class) })
    @ResponseBody
    public RestResponse<TvPlusScheduleWithProductRVO> getCurrentTvPlusScheduleProduct(@Valid @RequestBody TvPlusScheduleSVO svo,
            BindingResult bindingResult) throws RestException {
        StopWatch watch = new StopWatch();
        watch.start();
        
        LOG.debug("svo: " + svo.toString());
        checkValidation(bindingResult);

        RestResponse<TvPlusScheduleWithProductRVO> restResponse
                = new RestResponse<TvPlusScheduleWithProductRVO>();

        // 목록 조회
        TvPlusScheduleWithProductRVO rvo = broadcastScheduleService.getCurrentTvPlusScheduleProduct(svo);


        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(rvo);
        
        watch.stop();
        LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
        
        return restResponse;
    }
    
    @ApiOperation(value = "TV쇼핑 편성 목록 조회(페이징)", notes = "TV쇼핑 편성 목록 조회", response = Boolean.class)
    @RequestMapping(value = "/getTvShoppingSchedulePagingList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = TvPlusScheduleWithProductRVO.class) })
    @ResponseBody
    public RestResponse<PagingVO<TvshoppingScheduleWithProductRVO>> getTvShoppingSchedulePagingList(@Valid @RequestBody TvshoppingScheduleSVO svo,
            BindingResult bindingResult) throws RestException {
        StopWatch watch = new StopWatch();
        watch.start();
        
        LOG.debug("svo: " + svo.toString());
        checkValidation(bindingResult);

        RestResponse<PagingVO<TvshoppingScheduleWithProductRVO>> restResponse
                = new RestResponse<PagingVO<TvshoppingScheduleWithProductRVO>>();
        
        // 개수 조회
        final int count = broadcastScheduleService.getTvShoppingScheduleCount(svo);
        if (count == 0) {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("편성 목록이 존재하지 않습니다.");
            return restResponse;
        }

        // 목록 조회
        List<TvshoppingScheduleWithProductRVO> rvo = broadcastScheduleService.getTvShoppingScheduleList(svo);

        PagingVO<TvshoppingScheduleWithProductRVO> pagingVo = new PagingVO<>(svo, count);
        pagingVo.setList(rvo);

        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(pagingVo);
        
        watch.stop();
        LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
        
        return restResponse;
    }
    
    @ApiOperation(value = "TV플러스 편성 목록 조회(페이징)", notes = "TV플러스 편성 목록 조회", response = Boolean.class)
    @RequestMapping(value = "/getTvPlusSchedulePagingList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = TvPlusScheduleWithProductRVO.class) })
    @ResponseBody
    public RestResponse<PagingVO<TvPlusScheduleWithProductRVO>> getTvPlusSchedulePagingList(@Valid @RequestBody TvPlusScheduleSVO svo,
            BindingResult bindingResult) throws RestException {
        StopWatch watch = new StopWatch();
        watch.start();
        
        LOG.debug("svo: " + svo.toString());
        checkValidation(bindingResult);

        RestResponse<PagingVO<TvPlusScheduleWithProductRVO>> restResponse
                = new RestResponse<PagingVO<TvPlusScheduleWithProductRVO>>();
        
        // 개수 조회
        final int count = broadcastScheduleService.getTvPlusScheduleCount(svo);
        if (count == 0) {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("편성 목록이 존재하지 않습니다.");
            return restResponse;
        }

        // 목록 조회
        List<TvPlusScheduleWithProductRVO> rvo = broadcastScheduleService.getTvPlusScheduleList(svo);

        PagingVO<TvPlusScheduleWithProductRVO> pagingVo = new PagingVO<>(svo, count);
        pagingVo.setList(rvo);

        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(pagingVo);
        
        watch.stop();
        LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
        
        return restResponse;
    }
    
    @ApiOperation(value = "TV쇼핑 편성 목록 조회(페이징-팝업용)", notes = "TV쇼핑 편성 목록 조회", response = Boolean.class)
    @RequestMapping(value = "/getTvShoppingSchedulePagingListForActionBar", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = TvPlusScheduleWithProductRVO.class) })
    @ResponseBody
    public RestResponse<PagingVO<TvshoppingScheduleWithProductRVO>> getTvShoppingSchedulePagingListForActionBar(@Valid @RequestBody TvshoppingScheduleSVO svo,
            BindingResult bindingResult) throws RestException {
        StopWatch watch = new StopWatch();
        watch.start();
        
        LOG.debug("svo: " + svo.toString());
        checkValidation(bindingResult);

        RestResponse<PagingVO<TvshoppingScheduleWithProductRVO>> restResponse
                = new RestResponse<PagingVO<TvshoppingScheduleWithProductRVO>>();
        
        // 개수 조회
//        final int count = broadcastScheduleService.getTvShoppingScheduleCountForActionBar(svo);
//        if (count == 0) {
//            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
//            restResponse.setResultMessage("편성 목록이 존재하지 않습니다.");
//            return restResponse;
//        }

        // 목록 조회
        List<TvshoppingScheduleWithProductRVO> rvo = broadcastScheduleService.getTvShoppingScheduleListForActionBar(svo);
        if (rvo == null || rvo.isEmpty()) {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("편성 목록이 존재하지 않습니다.");
            return restResponse;
        }
        int count = rvo.size();
        PagingVO<TvshoppingScheduleWithProductRVO> pagingVo = new PagingVO<>(svo, count);
        pagingVo.setList(rvo);

        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(pagingVo);
        
        watch.stop();
        LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
        
        return restResponse;
    }
    
    @ApiOperation(value = "방송중 상품 조회", notes = "방송중 상품 조회", response = Boolean.class)
    @RequestMapping(value = "/onAirTvShoppingProductList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductSummaryRVO.class) })
    @ResponseBody
    public RestResponse<List<ProductSummaryRVO>> onAirTvShoppingProductList(@Valid @RequestBody String brdSchdId,
            BindingResult bindingResult) throws RestException {
        StopWatch watch = new StopWatch();
        watch.start();
        
        checkValidation(bindingResult);

        RestResponse<List<ProductSummaryRVO>> restResponse
                = new RestResponse<List<ProductSummaryRVO>>();

        // 목록 조회
        List<ProductSummaryRVO> rvo = broadcastScheduleService.onAirTvShoppingProductList(brdSchdId);        
        
        if(rvo.isEmpty()) {
        	restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("편성 목록이 존재하지 않습니다.");
            return restResponse;
        }
        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(rvo);
        
        watch.stop();
        LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
        
        return restResponse;
    }
    
    @ApiOperation(value = "툴팁 조회(방송중판매 상품 여부)", notes = "방송중 상품 조회", response = Boolean.class)
    @RequestMapping(value = "/getOnAirToolTip", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = String.class) })
    @ResponseBody
    public RestResponse<String> onAirTvShoppingProductList(@Valid @RequestBody TvshoppingScheduleSVO svo, BindingResult bindingResult) throws RestException {
        StopWatch watch = new StopWatch();
        watch.start();
        
        checkValidation(bindingResult);

        RestResponse<String> restResponse = new RestResponse<String>();

        // 목록 조회
        String toolTip = broadcastScheduleService.getOnAirToolTip(svo);        

        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(toolTip);
        
        watch.stop();
        LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
        
        return restResponse;
    }

    @ApiOperation(value = "편성표용 TV쇼핑 편성 목록 조회(페이징)", notes = "편성표용 TV쇼핑 편성 목록 조회", response = Boolean.class)
    @RequestMapping(value = "/getScheduleTvShoppingSchedulePagingList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = TvPlusScheduleWithProductRVO.class) })
    @ResponseBody
    public RestResponse<PagingVO<TvshoppingScheduleWithProductRVO>> getScheduleTvShoppingSchedulePagingList(@Valid @RequestBody TvshoppingScheduleSVO svo,
            BindingResult bindingResult) throws RestException {
        StopWatch watch = new StopWatch();
        watch.start();

        LOG.debug("svo: " + svo.toString());
        checkValidation(bindingResult);

        RestResponse<PagingVO<TvshoppingScheduleWithProductRVO>> restResponse
                = new RestResponse<PagingVO<TvshoppingScheduleWithProductRVO>>();

        // 개수 조회
        final int count = broadcastScheduleService.getTvShoppingScheduleCount(svo);
        if (count == 0) {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("편성 목록이 존재하지 않습니다.");
            return restResponse;
        }

        // 목록 조회
        List<TvshoppingScheduleWithProductRVO> rvo = broadcastScheduleService.getScheduleTvShoppingScheduleList(svo);

        PagingVO<TvshoppingScheduleWithProductRVO> pagingVo = new PagingVO<>(svo, count);
        pagingVo.setList(rvo);

        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(pagingVo);

        watch.stop();
        LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());

        return restResponse;
    }

    @ApiOperation(value = "편성표용 TV플러스 편성 목록 조회(페이징)", notes = "편성표용 TV플러스 편성 목록 조회", response = Boolean.class)
    @RequestMapping(value = "/getScheduleTvPlusSchedulePagingList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = TvPlusScheduleWithProductRVO.class) })
    @ResponseBody
    public RestResponse<PagingVO<TvPlusScheduleWithProductRVO>> getScheduleTvPlusSchedulePagingList(@Valid @RequestBody TvPlusScheduleSVO svo,
            BindingResult bindingResult) throws RestException {
        StopWatch watch = new StopWatch();
        watch.start();

        LOG.debug("svo: " + svo.toString());
        checkValidation(bindingResult);

        RestResponse<PagingVO<TvPlusScheduleWithProductRVO>> restResponse
                = new RestResponse<PagingVO<TvPlusScheduleWithProductRVO>>();

        // 개수 조회
        final int count = broadcastScheduleService.getTvPlusScheduleCount(svo);
        if (count == 0) {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("편성 목록이 존재하지 않습니다.");
            return restResponse;
        }

        // 목록 조회
        List<TvPlusScheduleWithProductRVO> rvo = broadcastScheduleService.getScheduleTvPlusScheduleList(svo);

        PagingVO<TvPlusScheduleWithProductRVO> pagingVo = new PagingVO<>(svo, count);
        pagingVo.setList(rvo);

        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(pagingVo);

        watch.stop();
        LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());

        return restResponse;
    }
}
