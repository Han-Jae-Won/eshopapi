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
package com.kth.nkshop.emc.dsp.web.controller.api;

import java.util.LinkedHashMap;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.MessageSource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.datacache.common.LuaScriptManager;
import com.kth.nkshop.emc.dsp.web.service.RedisAPIService;
import com.kth.nkshop.emtc.domain.common.RestResponse;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * Luascript raw data 조회 Redis API Controller
 *
 * @author 모바일개발팀 boseong.hwang
 * @since 2021. 2. 15.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일             수정자     수정내용
 * ----------         ------   -------------------
 * 2021. 2. 15.      boseong.hwang   최초 생성
 * </pre>
 */
@RestController("DspRedisApiController")
//@RequiredArgsConstructor
//@AllArgsConstructor 
@RequestMapping(value = "/web/api")
@Api(value = "/web/api", description = "Redis API")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
//@SuppressWarnings({"unchecked", "rawtypes"})
public class RedisApiController extends DefaultAPIController{
	
	@Autowired
	private MessageSource messageSource;
	
	@Autowired
	private RedisAPIService redisAPIService;
	
    @ApiOperation(value = "Best 상품 정보 리스트 조회", notes = "Best 상품 정보 리스트를 조회한다.\nSample {ctgrCdId : 70000003, expoMmrClsfCd : 001, cstId : 000000, startRow : 0, rowPerPage : 20}")
	@RequestMapping(value = "/getBestProductSummaryListAll/{ctgrCdId}/{expoMmrClsfCd}/{cstId}/{startRow}/{rowPerPage}", 
					method = RequestMethod.GET, 
					produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse<List<String>> getBestProductSummaryListAll(
										@PathVariable @ApiParam(value = "카테고리코드", example = "70000003", required = true) String ctgrCdId,
										@PathVariable @ApiParam(value = "노출회원유형코드", example = "001", required = true) String expoMmrClsfCd,
										@PathVariable @ApiParam(value = "고객ID", example = "000000", required = true) String cstId,	
										@PathVariable @ApiParam(value = "시작 row", example = "0", required = true) int startRow,
										@PathVariable @ApiParam(value = "row 표시 수", example = "20", required = true) int rowPerPage
										) throws RestException{
	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getBestProductSummaryListAll(ctgrCdId, expoMmrClsfCd, cstId, startRow, rowPerPage));
        	restResponse.setResult(HttpStatus.OK, messageSource);
    		
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
    	
		return restResponse;
	}
    
    
    @ApiOperation(value = "TVShopping 편성표 조회", notes = "TVShopping 편성표를 조회한다.\nSample {searchDate : 20210205}")
	@RequestMapping(value = "/getBroadcastTvshopping/{searchDate}", 
					method = RequestMethod.GET, 
					produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse<List<String>> getBroadcastTvshopping(
								@PathVariable @ApiParam(value = "날짜", example = "20210205", required = true) String searchDate
								) throws RestException{
	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getBroadcastTvshopping(searchDate));
        	restResponse.setResult(HttpStatus.OK, messageSource);
    		
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
    	
		return restResponse;
	}
    
    @ApiOperation(value = "전시 카테고리 조회", notes = "전시 카테고리를 조회한다.\nSample {ctgrCdId : 70000005}")
  	@RequestMapping(value = "/getDisplayCategory/{ctgrCdId}", 
  					method = RequestMethod.GET, 
  					produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getDisplayCategory(
											@PathVariable @ApiParam(value = "카테고리코드", example = "70000005", required = true) String ctgrCdId
											) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
            restResponse.setData(redisAPIService.getDisplayCategory(ctgrCdId));
        	restResponse.setResult(HttpStatus.OK, messageSource);
    		
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
        
        return restResponse;
        
    }
    
    @ApiOperation(value = "전시 카테고리 리스트 조회", notes = "전시 카테고리 리스트를 조회한다.\nSample {expoMdaTpCd : 004, storeClsfCd: 001}")
  	@RequestMapping(value = "/getDisplayCategoryList/{expoMdaTpCd}/{storeClsfCd}", 
  					method = RequestMethod.GET, 
  					produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getDisplayCategoryList(
	    								@PathVariable @ApiParam(value = "노출매체구분코드", example = "004", required = true) String expoMdaTpCd,
	    								@PathVariable @ApiParam(value = "매장유형코드", example = "001", required = true) String storeClsfCd
	    								) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
            
    		restResponse.setData(redisAPIService.getDisplayCategoryList(expoMdaTpCd, storeClsfCd));
        	restResponse.setResult(HttpStatus.OK, messageSource);
    		
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
    	
    	return restResponse;
    }
    
    @ApiOperation(value = "전시 템플릿 조회", notes = "전시 템플릿을 조회한다.\nSample {tmplNo : 7}")
  	@RequestMapping(value = "/getDisplayTemplate/{tmplNo}", 
  					method = RequestMethod.GET, 
  					produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getDisplayTemplate(
    									@PathVariable @ApiParam(value = "템플릿번호", example = "7", required = true) String tmplNo
    									) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
			
    		restResponse.setData(redisAPIService.getDisplayTemplate(tmplNo));
        	restResponse.setResult(HttpStatus.OK, messageSource);
    		
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
    	
    	return restResponse;
    }
    
    @ApiOperation(value = "구좌 타이틀 조회", notes = "구좌 타이틀, 서브타이틀을 조회한다.\nSample {ctgrCdId : 589, tmplNo : 14, dpCrnNo : 343, dpCrnItmNo : 1, dpPrdId : 1}")
    @RequestMapping(value = "/getDpCornerTitles/{ctgrCdId}/{tmplNo}/{dpCrnNo}/{dpCrnItmNo}/{dpPrdId}", 
				    method = RequestMethod.GET, 
				    produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getDpCornerTitles(
							    		@PathVariable @ApiParam(value = "카테고리코드", example = "589", required = true) String ctgrCdId,
							    		@PathVariable @ApiParam(value = "템플릿번호", example = "14", required = true) String tmplNo,
							    		@PathVariable @ApiParam(value = "전시구좌번호", example = "343", required = true) String dpCrnNo,
							    		@PathVariable @ApiParam(value = "전시구좌아이템번호", example = "1", required = true) String dpCrnItmNo,
							    		@PathVariable @ApiParam(value = "전시상품ID", example = "1", required = true) String dpPrdId
							    		) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getDpCornerTitles(ctgrCdId, tmplNo, dpCrnNo, dpCrnItmNo, dpPrdId));
    		restResponse.setResult(HttpStatus.OK, messageSource);
    		
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return restResponse;
    }
    
    @ApiOperation(value = "이미지 배너 리스트 조회", notes = "이미지 배너 리스트를 조회한다.\nSample {ctgrCdId : 589, tmplNo : 14, dpCrnNo : 343, dpCrnItmNo : 1, expoMdaTpCd : 004}")
    @RequestMapping(value = "/getImgBannerList/{ctgrCdId}/{tmplNo}/{dpCrnNo}/{dpCrnItmNo}/{expoMdaTpCd}", 
				    method = RequestMethod.GET, 
				    produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getImgBannerList(
					    		@PathVariable @ApiParam(value = "카테고리코드", example = "589", required = true) String ctgrCdId,
					    		@PathVariable @ApiParam(value = "템플릿번호", example = "14", required = true) String tmplNo,
					    		@PathVariable @ApiParam(value = "전시구좌번호", example = "343", required = true) String dpCrnNo,
					    		@PathVariable @ApiParam(value = "전시구좌아이템번호", example = "1", required = true) String dpCrnItmNo,
					    		@PathVariable @ApiParam(value = "노출매체구분코드", example = "004", required = true) String expoMdaTpCd
					    		) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getImgBannerList(ctgrCdId, tmplNo, dpCrnNo, dpCrnItmNo, expoMdaTpCd));
    		restResponse.setResult(HttpStatus.OK, messageSource);
    		
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return restResponse;
    }
   
    @ApiOperation(value = "전시 상품 리스트 조회", notes = "전시 상품 리스트를 조회한다.\nSample {ctgrCdId : 589, tmplNo : 14, dpCrnNo : 541, dpCrnItmNo : 1, expoMmrClsfCd : 001, expoMdaTpCd : 004, cstId: 000000}")
    @RequestMapping(value = "/getProductSummaryByScoreDpTemplate/{ctgrCdId}/{tmplNo}/{dpCrnNo}/{dpCrnItmNo}/{expoMmrClsfCd}/{expoMdaTpCd}/{cstId}", 
				    method = RequestMethod.GET, 
				    produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getProductSummaryByScoreDpTemplate(
					    		@PathVariable @ApiParam(value = "카테고리코드", example = "589", required = true)  String ctgrCdId,
					    		@PathVariable @ApiParam(value = "템플릿번호", example = "14", required = true) String tmplNo,
					    		@PathVariable @ApiParam(value = "전시구좌번호", example = "541", required = true) String dpCrnNo,
					    		@PathVariable @ApiParam(value = "전시구좌아이템번호", example = "1", required = true) String dpCrnItmNo,
					    		@PathVariable @ApiParam(value = "노출회원유형코드", example = "001", required = true) String expoMmrClsfCd,
					    		@PathVariable @ApiParam(value = "노출매체구분코드", example = "004", required = true) String expoMdaTpCd,
					    		@PathVariable @ApiParam(value = "고객ID", example = "000000", required = true) String cstId
					    		) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getProductSummaryByScoreDpTemplate(ctgrCdId, tmplNo, dpCrnNo, dpCrnItmNo, expoMmrClsfCd, expoMdaTpCd, cstId));
    		restResponse.setResult(HttpStatus.OK, messageSource);
    		
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return restResponse;
    }
    
    @ApiOperation(value = "기획전 상품 리스트 조회", notes = "기획전 상품 리스트를 조회한다.\nSample {spdpId : 2000000362, spdpDtlNo : 1, expoMmrClsfCd : 001, cstId: 000000}")
    @RequestMapping(value = "/getProductSummaryByScoreSpecialplan/{spdpId}/{spdpDtlNo}/{expoMmrClsfCd}/{cstId}", 
				    method = RequestMethod.GET, 
				    produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getProductSummaryByScoreSpecialplan(
					    		@PathVariable @ApiParam(value = "기획전ID", example = "2000000362", required = true) String spdpId,
					    		@PathVariable @ApiParam(value = "기획전상세번호", example = "1", required = true) String spdpDtlNo,
					    		@PathVariable @ApiParam(value = "노출회원유형코드", example = "001", required = true) String expoMmrClsfCd,
					    		@PathVariable @ApiParam(value = "고객ID", example = "000000", required = true) String cstId
					    		) throws RestException{
					    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getProductSummaryByScoreSpecialplan(spdpId, spdpDtlNo, expoMmrClsfCd, cstId));
    		restResponse.setResult(HttpStatus.OK, messageSource);
    		
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return restResponse;
    }
    
    @ApiOperation(value = "TV쇼핑 상품 리스트 조회", notes = "TV쇼핑 상품 리스트를 조회한다.\nSample {brdSchedId : 4000004450, expoMmrClsfCd : 001, cstId: 000000}")
    @RequestMapping(value = "/getProductSummaryByScoreTVShopping/{brdSchedId}/{expoMmrClsfCd}/{cstId}", 
				    method = RequestMethod.GET, 
				    produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getProductSummaryByScoreTVShopping(
					    		@PathVariable @ApiParam(value = "편성표ID", example = "4000004450", required = true) String brdSchedId,
					    		@PathVariable @ApiParam(value = "노출회원유형코드", example = "001", required = true) String expoMmrClsfCd,
					    		@PathVariable @ApiParam(value = "고객ID", example = "000000", required = true) String cstId
					    		) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getProductSummaryByScoreTVShopping(brdSchedId, expoMmrClsfCd, cstId));
    		restResponse.setResult(HttpStatus.OK, messageSource);
    		
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return restResponse;
    }
    
    @ApiOperation(value = "상품 리스트 조회", notes = "상품 리스트를 조회한다.\nSample {spdpId : 2000000242, expoMmrClsfCd : 001, cstId: 000000}")
    @RequestMapping(value = "/getProductSummaryListAll/{spdpId}/{expoMmrClsfCd}/{cstId}", 
				    method = RequestMethod.GET, 
				    produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getProductSummaryListAll(
					    		@PathVariable @ApiParam(value = "기획전ID", example = "2000000242", required = true) String spdpId,
					    		@PathVariable @ApiParam(value = "노출회원유형코드", example = "001", required = true) String expoMmrClsfCd,
					    		@PathVariable @ApiParam(value = "고객ID", example = "000000", required = true) String cstId
					    		) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getProductSummaryListAll(spdpId, expoMmrClsfCd, cstId));
    		restResponse.setResult(HttpStatus.OK, messageSource);
    		
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return restResponse;
    }
    
    @ApiOperation(value = "최근 상품 조회", notes = "최근 상품을 조회한다.\nSample {cstId: 202102512470}")
    @RequestMapping(value = "/getRecentProduct/{cstId}", 
				    method = RequestMethod.GET, 
				    produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getRecentProduct(
					    		@PathVariable @ApiParam(value = "고객ID", example = "202102512470", required = true) String cstId
					    		) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getRecentProduct(cstId));
    		restResponse.setResult(HttpStatus.OK, messageSource);
    		
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return restResponse;
    }
    
    @ApiOperation(value = "최근 상품 리스트 조회", notes = "최근 상품 리스트를 조회한다.\nSample {cstId: 202102512470, expoMmrClsfCd: 001}")
    @RequestMapping(value = "/getRecentProductNew/{cstId}/{expoMmrClsfCd}", 
				    method = RequestMethod.GET, 
				    produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getRecentProductNew(
					    		@PathVariable @ApiParam(value = "고객ID", example = "202102512470", required = true) String cstId,
					    		@PathVariable @ApiParam(value = "노출회원유형코드", example = "001", required = true) String expoMmrClsfCd
					    		) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getRecentProductNew(cstId, expoMmrClsfCd));
    		restResponse.setResult(HttpStatus.OK, messageSource);
    		
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return restResponse;
    }
    
    @ApiOperation(value = "기획전 상세 리스트 조회", notes = "기획전 상세 리스트를 조회한다.\nSample {spdpId: 2000000362}")
    @RequestMapping(value = "/getSpecialPlanDetailList/{spdpId}", 
				    method = RequestMethod.GET, 
				    produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getSpecialPlanDetailList(
					    		@PathVariable @ApiParam(value = "기획전ID", example = "2000000362", required = true) String spdpId
					    		) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getSpecialPlanDetailList(spdpId));
    		restResponse.setResult(HttpStatus.OK, messageSource);
    		
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return restResponse;
    }
    
    @ApiOperation(value = "기획전 템플릿 리스트 조회", notes = "기획전 템플릿 리스트를 조회한다.\nSample {ctgrCdId: 589, tmplNo: 14, dpCrnNo: 910, dpCrnItmNo: 1, expoMdaTpCd: 001}")
    @RequestMapping(value = "/getSpecialPlanListDpTemplate/{ctgrCdId}/{tmplNo}/{dpCrnNo}/{dpCrnItmNo}/{expoMdaTpCd}", 
				    method = RequestMethod.GET, 
				    produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getSpecialPlanListDpTemplate(
					    		@PathVariable @ApiParam(value = "카테고리코드", example = "589", required = true) String ctgrCdId,
					    		@PathVariable @ApiParam(value = "템플릿번호", example = "14", required = true) String tmplNo,
					    		@PathVariable @ApiParam(value = "전시구좌번호", example = "910", required = true) String dpCrnNo,
					    		@PathVariable @ApiParam(value = "전시구좌아이템번호", example = "1", required = true) String dpCrnItmNo,
					    		@PathVariable @ApiParam(value = "노출매체구분코드", example = "001", required = true) String expoMdaTpCd
					    		) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getSpecialPlanListDpTemplate(ctgrCdId, tmplNo, dpCrnNo, dpCrnItmNo, expoMdaTpCd));
    		restResponse.setResult(HttpStatus.OK, messageSource);
    		
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return restResponse;
    }
    
    @ApiOperation(value = "기획전 카테고리 리스트 조회", notes = "기획전 카테고리 리스트를 조회한다.\nSample {ctgrCdId: 2000000362, expoMdaTpCd: 004}")
    @RequestMapping(value = "/getSpecialPlanListDpCategory/{ctgrCdId}/{expoMdaTpCd}", 
				    method = RequestMethod.GET, 
				    produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getSpecialPlanListDpCategory(
					    		@PathVariable @ApiParam(value = "카테고리코드", example = "2000000362", required = true) String ctgrCdId,
					    		@PathVariable @ApiParam(value = "노출매체구분코드", example = "004", required = true) String expoMdaTpCd
					    		) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getSpecialPlanListDpCategory(ctgrCdId, expoMdaTpCd));
    		restResponse.setResult(HttpStatus.OK, messageSource);
    		
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return restResponse;
    }
    
    @ApiOperation(value = "기획전 카테고리 조회", notes = "기획전 카테고리를 조회한다.\nSample {spdpId: 2000000362, expoMdaTpCd: 004}")
    @RequestMapping(value = "/getSpecialPlanMaster/{spdpId}/{expoMdaTpCd}", 
    method = RequestMethod.GET, 
    produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getSpecialPlanMaster(
					    		@PathVariable @ApiParam(value = "기획전ID", example = "2000000362", required = true) String spdpId,
					    		@PathVariable @ApiParam(value = "노출매체구분코드", example = "004", required = true) String expoMdaTpCd
					    		) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getSpecialPlanMaster(spdpId, expoMdaTpCd));
    		restResponse.setResult(HttpStatus.OK, messageSource);
    		
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return restResponse;
    }
    
    @ApiOperation(value = "기획전 카테고리 Top 리스트 조회", notes = "기획전 카테고리 Top 리스트를 조회한다.\nSample {spdpId: 2000000362}")
    @RequestMapping(value = "/getSpecialPlanTopList/{spdpId}", 
				    method = RequestMethod.GET, 
				    produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getSpecialPlanTopList(
					    		@PathVariable @ApiParam(value = "기획전ID", example = "2000000362", required = true) String spdpId
					    		) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getSpecialPlanTopList(spdpId));
    		restResponse.setResult(HttpStatus.OK, messageSource);
    		
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return restResponse;
    }
    
    @ApiOperation(value = "전시 코너 조회", notes = "전시 코너를 조회한다.\nSample {tmplNo: 14, dpCrnNo: 910}")
    @RequestMapping(value = "/getTemplateCorner/{tmplNo}/{dpCrnNo}", 
				    method = RequestMethod.GET, 
				    produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getTemplateCorner(
							    		@PathVariable @ApiParam(value = "템플릿번호", example = "14", required = true) String tmplNo,
							    		@PathVariable @ApiParam(value = "전시구좌번호", example = "910", required = true) String dpCrnNo
							    		) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getTemplateCorner(tmplNo, dpCrnNo));
    		restResponse.setResult(HttpStatus.OK, messageSource);
    		
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return restResponse;
    }
    
    @ApiOperation(value = "전시 코너 아이템 리스트 조회", notes = "전시 코너 아이템 리스트를 조회한다.\nSample {dpCrnNo: 910}")
    @RequestMapping(value = "/getTemplateCornerItemTargetList/{dpCrnNo}", 
				    method = RequestMethod.GET, 
				    produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getTemplateCornerItemTargetList(
					    		@PathVariable @ApiParam(value = "전시구좌번호", example = "910", required = true) String dpCrnNo
					    		) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getTemplateCornerItemTargetList(dpCrnNo));
    		restResponse.setResult(HttpStatus.OK, messageSource);
    		
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return restResponse;
    }
    
    @ApiOperation(value = "전시 코너 리스트 조회", notes = "전시 코너 리스트를 조회한다.\nSample {tmplNo : 14, expoMdaTpCd : 004}")
    @RequestMapping(value = "/getTemplateCornerList/{tmplNo}/{expoMdaTpCd}", 
				    method = RequestMethod.GET, 
				    produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<List<String>> getTemplateCornerList(
					    		@PathVariable @ApiParam(value = "템플릿번호", example = "14", required = true) String tmplNo,
					    		@PathVariable @ApiParam(value = "노출매체구분코드", example = "004", required = true) String expoMdaTpCd
					    		) throws RestException{
    	
    	RestResponse<List<String>> restResponse = new RestResponse<List<String>>();
    	
    	try {
    		
    		restResponse.setData(redisAPIService.getTemplateCornerList(tmplNo, expoMdaTpCd));
    		restResponse.setResult(HttpStatus.OK, messageSource);
    		
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return restResponse;
    }
    
    
    //========== 미사용 스크립트  ==========//
    
//	@ApiOperation(value = "[미사용] 상품 정보 조회", notes = "상품 정보를 조회한다.")
//	@RequestMapping(value = "/getBestProductExptApDtmInfo/{key_1}", 
//					method = RequestMethod.GET, 
//					produces = MediaType.APPLICATION_JSON_VALUE)
//	public RestResponse<Object> getBestProductExptApDtmInfo(
//										@PathVariable(required = true) String key_1
//										) throws RestException{
//	
//		RestResponse<Object> restResponse = new RestResponse<Object>();
//		restResponse.setData(null);
//		restResponse.setResult(HttpStatus.OK, messageSource);
//		
//		return restResponse;
//	}
//	
//	@ApiOperation(value = "[미사용] 상품 정보 조회", notes = "상품 정보를 조회한다.")
//	@RequestMapping(value = "/getBestProductList/{key_1}", 
//	method = RequestMethod.GET, 
//	produces = MediaType.APPLICATION_JSON_VALUE)
//	public RestResponse<Object> getBestProductList(
//										@PathVariable(required = true) String key_1
//										) throws RestException{
//		
//		RestResponse<Object> restResponse = new RestResponse<Object>();
//		restResponse.setData(null);
//		restResponse.setResult(HttpStatus.OK, messageSource);
//		
//		return restResponse;
//	}
//	
//	@ApiOperation(value = "[미사용] 상품 정보 조회", notes = "상품 정보를 조회한다.")
//	@RequestMapping(value = "/getBestProductSummary/{key_1}", 
//	method = RequestMethod.GET, 
//	produces = MediaType.APPLICATION_JSON_VALUE)
//	public RestResponse<Object> getBestProductSummary(
//										@PathVariable(required = true) String key_1,
//										@PathVariable(required = true) String key_2,
//										@PathVariable(required = true) String key_3,
//										@PathVariable(required = true) String key_4,
//										@PathVariable(required = true) String key_5
//										) throws RestException{
//		
//		RestResponse<Object> restResponse = new RestResponse<Object>();
//		restResponse.setData(null);
//		restResponse.setResult(HttpStatus.OK, messageSource);
//		
//		return restResponse;
//	}
	
}
