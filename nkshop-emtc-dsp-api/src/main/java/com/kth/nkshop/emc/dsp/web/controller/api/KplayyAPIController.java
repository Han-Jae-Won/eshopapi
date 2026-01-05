package com.kth.nkshop.emc.dsp.web.controller.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.dsp.web.service.KPlayyService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.kplayy.GeneralRequestVo;
import com.kth.nkshop.emtc.domain.kplayy.KplayyApiContentVo;
import com.kth.nkshop.emtc.domain.kplayy.KplayyResponse;
import com.kth.nkshop.emtc.domain.kplayy.KplayyVodUrlVo;
import com.kth.nkshop.emtc.domain.kplayy.SeriesContentInfo;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController("DspKplayyAPIController")
@RequestMapping(value = "/web/api/kplayy")
@Api(value = "/web/api/kplayy", description = "K PLAYY API")
@ApiResponses({
       @ApiResponse(code=500, message = "서버 에러", response = ErrorResponse.class)
})
public class KplayyAPIController {

	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(KplayyAPIController.class);

	@SuppressWarnings("unused")
	@Autowired
	private MessageSource messageSource;
	
	@Autowired
	KPlayyService kPlayyService;

	@ApiOperation(value = "", notes = "메인 화면.")
	@RequestMapping(value = "/main", method = RequestMethod.POST)
	@ApiResponses({ @ApiResponse(code = 200, message = "메인 화면 정보") })
	public KplayyResponse<KplayyApiContentVo> getMain(@RequestBody KplayyApiContentVo kplayyApiContentVo) throws RestException {
		
		return kPlayyService.getMain(kplayyApiContentVo);
	}
	
	@ApiOperation(value = "", notes = "카테고리 컨텐츠 목록")
	@RequestMapping(value = "/contentlist", method = RequestMethod.POST)
	@ApiResponses({ @ApiResponse(code = 200, message = "카테고리 컨텐츠 목록") })
	public KplayyResponse<KplayyApiContentVo> getCategoryContentsList(@RequestBody KplayyApiContentVo kplayyApiContentVo) throws RestException {
		
		return kPlayyService.getContentList(kplayyApiContentVo);
	}
	
	@ApiOperation(value = "", notes = "컨텐츠 상세")
	@RequestMapping(value = "/contentdetail", method = RequestMethod.POST)
	@ApiResponses({ @ApiResponse(code = 200, message = "상세") })
	public KplayyResponse<KplayyApiContentVo> getContentDetail(@RequestBody KplayyApiContentVo kplayyApiContentVo) throws RestException {
		
		return kPlayyService.getContentDetail(kplayyApiContentVo);
	}
	
	@ApiOperation(value = "", notes = "시리즈 목록")
	@RequestMapping(value = "/series", method = RequestMethod.POST)
	@ApiResponses({ @ApiResponse(code = 200, message = "시리즈 목록") })
	public KplayyResponse<KplayyApiContentVo> getSeriesList(@RequestBody KplayyApiContentVo kplayyApiContentVo) throws RestException {
		
		return kPlayyService.getSeries(kplayyApiContentVo);
	}
	
	@ApiOperation(value = "", notes = "시청 시각 기록")
	@RequestMapping(value = "/timesave", method = RequestMethod.POST, consumes = { MediaType.APPLICATION_FORM_URLENCODED_VALUE})
	@ApiResponses({ @ApiResponse(code = 200, message = "정상 여부") })
	public RestResponse<KplayyApiContentVo> setVodWatch(KplayyApiContentVo kplayyApiContentVo) throws RestException {
		
		// 로그인 체크 겸 로그인 토큰 유지 
		/*
		if(!checkLogin()) {
			LOG.info("비-로그인 상태 - cstId = " + kplayyApiContentVo.getCstid() + ", salesCd = " + kplayyApiContentVo.getSalescd());
			return new RestResponse<>(HttpStatus.FORBIDDEN, messageSource);			
		}
		*/
				
		LOG.info("요청 cstId = " + kplayyApiContentVo.getCstid() + ", salescd = " + kplayyApiContentVo.getSalescd() + ", time = " + kplayyApiContentVo.getSavetime());
		return  kPlayyService.getTimeSave(kplayyApiContentVo);
	}
	
	@ApiOperation(value = "", notes = "VOD 재생 URL 조회")
	@RequestMapping(value = "/vodurl", method = RequestMethod.POST, consumes = { MediaType.APPLICATION_FORM_URLENCODED_VALUE})
	@ApiResponses({ @ApiResponse(code = 200, message = "정상 여부") })
	public RestResponse<KplayyVodUrlVo> vodUrl(KplayyApiContentVo kplayyApiContentVo) throws RestException {
		
		// 로그인 체크 겸 로그인 토큰 유지
		/*
		if(!checkLogin()) {
			LOG.info("비-로그인 상태 - cstId = " + kplayyApiContentVo.getCstid() + ", salesCd = " + kplayyApiContentVo.getSalescd());
			return new RestResponse<>(HttpStatus.FORBIDDEN, messageSource);			
		}
		*/
		
		LOG.info("요청 salescd = " + kplayyApiContentVo.getSalescd() + ", cstId = " + kplayyApiContentVo.getCstid());
		GeneralRequestVo req = new GeneralRequestVo();
		req.setCstId(kplayyApiContentVo.getCstid());
		req.setSalescd(kplayyApiContentVo.getSalescd());
		return kPlayyService.getVodUrl(req);
	}
	
	// 2차 오픈 대응 API =======================================
	
	@ApiOperation(value = "", notes = "VOD 재생 URL 조회")
	@RequestMapping(value = "/app/getVodUrl", method = RequestMethod.POST, consumes = { MediaType.APPLICATION_FORM_URLENCODED_VALUE})
	@ApiResponses({ @ApiResponse(code = 200, message = "정상 여부") })
	public RestResponse<KplayyVodUrlVo> getVodUrl(GeneralRequestVo req) throws RestException {
		
		LOG.info("VOD 재생 URL 조회 - 요청 salescd = " + req.getSalescd() + ", cstId = " + req.getCstId());
		return kPlayyService.getVodUrl(req);
	}
	
	@ApiOperation(value = "", notes = "시리즈 목록")
	@RequestMapping(value = "/app/getSeriesContentInfo", method = RequestMethod.POST, consumes = { MediaType.APPLICATION_FORM_URLENCODED_VALUE})
	@ApiResponses({ @ApiResponse(code = 200, message = "시리즈 목록") })
	public RestResponse<SeriesContentInfo> getSeriesContentInfo(GeneralRequestVo req) throws RestException {
		
		LOG.info("시리즈 목록 - 요청 salescd = " + req.getSalescd() + ", cstId = " + req.getCstId());
		return kPlayyService.getSeriesContentInfo(req);
	}

	
	@ApiOperation(value = "", notes = "컨텐츠 상세")
	@RequestMapping(value = "/contentdetail2", method = RequestMethod.POST)
	@ApiResponses({ @ApiResponse(code = 200, message = "상세") })
	public KplayyResponse<KplayyApiContentVo> getContentDetail2(@RequestBody KplayyApiContentVo kplayyApiContentVo) throws RestException {
		
		return kPlayyService.getContentDetail2(kplayyApiContentVo);
	}	
}
