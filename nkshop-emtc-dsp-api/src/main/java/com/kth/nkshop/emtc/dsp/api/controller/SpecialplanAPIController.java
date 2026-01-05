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

import com.kth.nkshop.emc.common.tvapp.util.Constants;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.StopWatch;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanContentsSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanDetailContentsWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanDetailWithContentsRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterWithTopContentsRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterWithUnitRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanTopContentsWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanWithProductListSVO;
import com.kth.nkshop.emtc.dsp.api.service.SpecialplanService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 기획전 API 컨트롤러
 *
 * @author removealot
 * @since 2019. 1. 25.
 * @version
 * @see
 *
 *      <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  -------     -------------------
 * 2019. 1. 25.   removealot  최초 생성
 * 2019. 2. 26.   removealot  클래스명 변경
 *      </pre>
 */
@RestController
@RequestMapping(value = "/api/specialplan")
@Api(value = "/specialplan", description = "기획전")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class SpecialplanAPIController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(SpecialplanAPIController.class);

	@Autowired
    private MessageSource messageSource;
	
	@Autowired
	private SpecialplanService specialplanService;

	/**
	 * 기획전 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 1. 25.
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "기획전 목록 조회", notes = "카테고리 혹은 상품과 연결된 모든 기획전을 목록으로 조회한다.", response = Boolean.class)
	@RequestMapping(value = "/specialplanList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = SpecialplanMasterWithUnitRVO.class) })
	@ResponseBody
	public RestResponse<PagingVO<SpecialplanMasterWithUnitRVO>> specialplanList(@Valid @RequestBody SpecialplanListSVO svo,
			BindingResult bindingResult) throws RestException {
		StopWatch watch = new StopWatch();
		watch.start();
		
		LOG.debug("svo: {}", svo.toString());
		checkValidation(bindingResult);

		RestResponse<PagingVO<SpecialplanMasterWithUnitRVO>> restResponse = new RestResponse<PagingVO<SpecialplanMasterWithUnitRVO>>();

		// 개수 조회
		int count = specialplanService.getSpecialplanCount(svo.getCtgrCdId(), svo.getPrdId(), svo.getPrdIds(), svo.getOrderCondition(),
				svo.getExpoMmrClsfCd(), svo.getExpoMdaTpCd(), svo.getCurrentDateTime());
		if (count == 0) {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("기획전 목록이 존재하지 않습니다.");
			return restResponse;
		}

		// 데이터 조회
		List<SpecialplanMasterWithUnitRVO> rvo
				= specialplanService.getSpecialplanList(svo.getStartRow(), svo.getEndRow(), svo.getCtgrCdId(), svo.getPrdId(),
						svo.getPrdIds(), svo.getOrderCondition(), svo.getExpoMmrClsfCd(), svo.getExpoMdaTpCd(), svo.getCurrentDateTime());
		
		for(SpecialplanMasterWithUnitRVO specialplan : rvo) {
		    if("Y".equals(specialplan.getDlgPrdExpoYn())) {
		        // 현재 시각
		        LocalDateTime now = LocalDateTime.now();
		        specialplan.setContentsCount(specialplanService.getDelegateSpecialplanContentsCount(specialplan.getSpdpId(), true));
		        
		        List<SpecialplanDetailContentsWithProductRVO> contentsList = specialplanService.getDelegateSpecialplanContentsList(1, 9, specialplan.getSpdpId(),
		                true, svo.getCstId(), ClientMediaType.valueOfIAESafe(svo.getExpoMdaTpCd()), now, svo.getExpoMmrClsfCd());
		        specialplan.setContentsList(contentsList);
		    }
		}
		
		PagingVO<SpecialplanMasterWithUnitRVO> pagingVo = new PagingVO<SpecialplanMasterWithUnitRVO>();
		pagingVo.setAbstractPagingSVOEntity(svo);
		pagingVo.setTotalCnt(count);
		pagingVo.setList(rvo);

		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(pagingVo);
		
		watch.stop();
		LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
		return restResponse;
	}

	/**
	 * 카테고리별 기획전 연결 상품 포함 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 1. 25.
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "카테고리별 기획전 연결 상품 포함 목록 조회", notes = "특정 카테고리와 연결된 기획전과 해당 기획전에 연결된 상품정보를 목록으로 조회한다.", response = Boolean.class)
	@RequestMapping(value = "/specialplanWithProductList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = SpecialplanMasterWithUnitRVO.class) })
	@ResponseBody
	public RestResponse<List<SpecialplanMasterWithUnitRVO>> specialplanWithProductList(
			@Valid @RequestBody SpecialplanWithProductListSVO svo, BindingResult bindingResult) throws RestException {
		StopWatch watch = new StopWatch();
		watch.start();
		
		LOG.debug("svo: {}", svo.toString());
		checkValidation(bindingResult);

		// 현재 시각
		LocalDateTime now = LocalDateTime.now();
		
		List<SpecialplanMasterWithUnitRVO> rvo = specialplanService.getSpecialplanWithProductList(svo.getCtgrCdId(), svo.getExpoMmrClsfCd(),
				svo.getExpoMdaTpCd(), svo.getCurrentDateTime(), ClientMediaType.valueOfIAESafe(svo.getClientMediaType()), now, svo.getSessionCstClsfCd(), svo.getCstId());
		RestResponse<List<SpecialplanMasterWithUnitRVO>> restResponse = new RestResponse<List<SpecialplanMasterWithUnitRVO>>();

		if (rvo == null || rvo.isEmpty()) {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("기획전 목록이 존재하지 않습니다.");
		} else {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		}
		
		watch.stop();
		LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
		return restResponse;
	}

	/**
	 * 기획전 한 건 조회
	 * 
	 * @author removealot
	 * @since 2019. 1. 25.
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "기획전 조회", notes = "기획전 한 건의 상세정보를 조회한다.", response = Boolean.class)
	@RequestMapping(value = "/specialplan", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = SpecialplanMasterWithTopContentsRVO.class) })
	@ResponseBody
	public RestResponse<SpecialplanMasterWithTopContentsRVO> specialplan(@Valid @RequestBody SpecialplanMasterSVO svo,
			BindingResult bindingResult) throws RestException {
		StopWatch watch = new StopWatch();
		watch.start();
		
		LOG.debug("svo: {}", svo.toString());
		checkValidation(bindingResult);

		SpecialplanMasterWithTopContentsRVO rvo = specialplanService.getSpecialplan(svo.getSpdpId(), svo.getExpoMmrClsfCd(),
				svo.getExpoMdaTpCd(), svo.getCurrentDateTime());
		
		RestResponse<SpecialplanMasterWithTopContentsRVO> restResponse = new RestResponse<SpecialplanMasterWithTopContentsRVO>();
		
		if (rvo == null) {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("기획전이 존재하지 않습니다.");
			return restResponse;
		}
		
		// 현재 시각
        LocalDateTime now = LocalDateTime.now();
        List<SpecialplanDetailContentsWithProductRVO> contentsList = specialplanService.getDelegateSpecialplanContentsList(1, 4, rvo.getSpdpId(),
                false, svo.getCstId(), ClientMediaType.valueOfIAESafe(svo.getExpoMdaTpCd()), now, svo.getExpoMmrClsfCd());
        rvo.setDelegateList(contentsList);

		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(rvo);
		
		watch.stop();
		LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
		return restResponse;
	}

	/**
	 * 가획전-유닛별 컨텐츠(=상품) 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 1. 25.
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "기획전 컨텐츠 목록 조회", notes = "기획전 컨텐츠(=기획전에 연결된 상품들) 목록을 조회한다.", response = Boolean.class)
	@RequestMapping(value = "/specialplanContentsList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = SpecialplanDetailContentsWithProductRVO.class) })
	@ResponseBody
	public RestResponse<List<SpecialplanDetailContentsWithProductRVO>> specialplanContentsList(
			@Valid @RequestBody SpecialplanContentsSVO svo, BindingResult bindingResult) throws RestException {
		StopWatch watch = new StopWatch();
		watch.start();
		
		LOG.debug("svo: {}", svo.toString());
		checkValidation(bindingResult);
		
		// 현재 시각
		LocalDateTime now = LocalDateTime.now();
		
		List<SpecialplanDetailContentsWithProductRVO> rvo = specialplanService.getSpecialplanContentsList(svo.getSpdpId(),
				svo.getSpdpDtlNo(), svo.getSpdpDtlNos(), ClientMediaType.valueOfIAESafe(svo.getClientMediaType()), now, svo.getSessionCstClsfCd(), svo.getCstId());
		RestResponse<List<SpecialplanDetailContentsWithProductRVO>> restResponse
				= new RestResponse<List<SpecialplanDetailContentsWithProductRVO>>();

		if (rvo == null || rvo.isEmpty()) {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("기획전 컨텐츠 목록이 존재하지 않습니다.");
		} else {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		}
		
		watch.stop();
		LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
		return restResponse;
	}

	/**
     * 가획전-유닛별 컨텐츠(=상품) 목록 조회
     * 
     * @author removealot
     * @since 2019. 1. 25.
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "기획전 유닛 컨텐츠 목록 조회", notes = "기획전 유닛 컨텐츠(=기획전에 연결된 상품들) 목록을 조회한다.", response = Boolean.class)
    @RequestMapping(value = "/getSpecialplanDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = SpecialplanDetailWithContentsRVO.class) })
    @ResponseBody
    public RestResponse<SpecialplanDetailWithContentsRVO> getSpecialplanDetail(
            @Valid @RequestBody SpecialplanContentsSVO svo, BindingResult bindingResult) throws RestException {
        StopWatch watch = new StopWatch();
        watch.start();
        
        LOG.debug("svo: {}", svo.toString());
        checkValidation(bindingResult);
        
        // 현재 시각
        LocalDateTime now = LocalDateTime.now();
        
        SpecialplanDetailWithContentsRVO rvo = specialplanService.getSpecialplanDetail(svo.getSpdpId(),
                svo.getSpdpDtlNo(), svo.getCstId(), ClientMediaType.valueOfIAESafe(svo.getClientMediaType()), now, svo.getSessionCstClsfCd());
        RestResponse<SpecialplanDetailWithContentsRVO> restResponse
        = new RestResponse<SpecialplanDetailWithContentsRVO>();
        
        /*
        List<SpecialplanDetailContentsWithProductRVO> rvo = specialplanService.getSpecialplanContentsList(svo.getSpdpId(),
                svo.getSpdpDtlNo(), svo.getSpdpDtlNos(), ClientMediaType.valueOfIAESafe(svo.getClientMediaType()), now, svo.getSessionCstClsfCd());
        RestResponse<List<SpecialplanDetailContentsWithProductRVO>> restResponse
                = new RestResponse<List<SpecialplanDetailContentsWithProductRVO>>();
        */
        
        if (rvo == null) {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("기획전 컨텐츠 목록이 존재하지 않습니다.");
        } else {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvo);
        }
        
        watch.stop();
        LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
        return restResponse;
    }
    
    @ApiOperation(value = "카테고리별 기획전 연결 상품 포함 목록 조회", notes = "특정 카테고리와 연결된 기획전과 해당 기획전에 연결된 상품정보를 목록으로 조회한다.", response = Boolean.class)
    @RequestMapping(value = "/specialplanListWithProducts", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = SpecialplanMasterWithUnitRVO.class) })
    @ResponseBody
    public RestResponse<List<SpecialplanListWithProductRVO>> specialplanListWithProducts(
            @Valid @RequestBody SpecialplanListSVO svo, BindingResult bindingResult) throws RestException {
        StopWatch watch = new StopWatch();
        watch.start();
        
        LOG.debug("svo: {}", svo.toString());
        checkValidation(bindingResult);

        List<SpecialplanListWithProductRVO> specialplanList = specialplanService.getSpecialplanListWithProducts(svo);

        watch.stop();
        LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
        
        if (specialplanList != null && specialplanList.size() > 0) {
            return new RestResponse<>(specialplanList, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "기획전 상단컨텐츠 조회", notes = "기획전 한 건의 상단컨텐츠정보를 조회한다.", response = Boolean.class)
    @RequestMapping(value = "/specialplanTopContents", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = SpecialplanMasterWithTopContentsRVO.class) })
    @ResponseBody
    public RestResponse<SpecialplanTopContentsWithProductRVO> specialplanTopContents(@Valid @RequestBody SpecialplanMasterSVO svo,
            BindingResult bindingResult) throws RestException {
        StopWatch watch = new StopWatch();
        watch.start();
        
        LOG.debug("svo: {}", svo.toString());
        checkValidation(bindingResult);

        SpecialplanTopContentsWithProductRVO specialplanTopContents = specialplanService.getSpecialplanTopContents(svo);
        
        if (specialplanTopContents != null) {
            return new RestResponse<>(specialplanTopContents, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "기획전 유닛 컨텐츠 목록 조회", notes = "기획전 유닛 컨텐츠(=기획전에 연결된 상품들) 목록을 조회한다.", response = Boolean.class)
    @RequestMapping(value = "/getSpecialplanContents", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = SpecialplanDetailWithContentsRVO.class) })
    @ResponseBody
    public RestResponse<List<SpecialplanDetailWithContentsRVO>> specialplanContents(
//    public RestResponse<SpecialplanDetailWithContentsRVO> specialplanContents(
            @Valid @RequestBody SpecialplanContentsSVO svo, BindingResult bindingResult) throws RestException {
        StopWatch watch = new StopWatch();
        //watch.start();
        
        LOG.debug("svo: {}", svo.toString());
        checkValidation(bindingResult);
        
        // 현재 시각
        //LocalDateTime now = LocalDateTime.now();
        
        List<SpecialplanDetailWithContentsRVO> contentsRvo = specialplanService.getSpecialplanContents(svo);
//        SpecialplanDetailWithContentsRVO contentsRvo = specialplanService.getSpecialplanContents(svo);
        
        //watch.stop();
        //LOG.debug("처리 시간(밀리초): {}", watch.getTotalTimeMillis());
        
        if (contentsRvo != null) {
            return new RestResponse<>(contentsRvo, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }

	@ApiOperation(value = "리뷰기획전여부 조회", notes = "리뷰기획전여부를 조회한다.", response = Boolean.class)
	@RequestMapping(value = "/isRvwSpecialplan", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<Boolean> isRvwSpecialplan(@RequestParam(name = "spdpId", required = false) String spdpId) throws RestException {
		StopWatch watch = new StopWatch();
		watch.start();

		LOG.info("spdpId : {}", spdpId);

		boolean isRvwSpecialplan = specialplanService.isRvwSpecialplan(spdpId);
		return new RestResponse<>(isRvwSpecialplan, HttpStatus.OK, messageSource);
	}

	@ApiOperation(value = "기획전 전시 여부 조회", notes = "기획전 전시 여부를 조회한다.", response = Boolean.class)
	@RequestMapping(value = "/isReadySpecialplan", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	@ResponseBody
	public RestResponse<Boolean> isReadySpecialplan(@RequestParam(name = "spdpId", required = false) String spdpId) throws RestException {
		StopWatch watch = new StopWatch();
		watch.start();

		LOG.info("spdpId : {}", spdpId);

		boolean isReadySpecialplan = specialplanService.isReadySpecialplan(spdpId);
		return new RestResponse<>(isReadySpecialplan, HttpStatus.OK, messageSource);
	}
}
