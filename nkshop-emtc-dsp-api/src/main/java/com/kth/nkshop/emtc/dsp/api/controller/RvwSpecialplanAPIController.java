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

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.RestUnwatchedException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.*;
import com.kth.nkshop.emtc.dsp.api.service.RvwSpecialplanService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 리뷰기획전 API Controller
 *
 * @author minsung.lee
 * @since 2024. 7. 28.
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2024. 7. 28.   minsung.lee  최초 생성
 * </pre>
 */
@RestController
@RequestMapping(value = "/api/rvwspecialplan")
@Api(value = "/rvwspecialplan", description = "리뷰기획전")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class RvwSpecialplanAPIController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(RvwSpecialplanAPIController.class);

	@Autowired
    private MessageSource messageSource;
	
	@Autowired
	private RvwSpecialplanService rvwSpecialplanService;

	/**
	 * 리뷰기획전 상세 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO spdpId, expoMdaTpCd, expoMmrClsfCd, rvwSpdpDtlId, isPreview
	 * @return RvwSpecialplanRVO
	 * @throws RestException
	 */
	@ApiOperation(value = "기획전 조회", notes = "기획전 한 건의 상세정보를 조회한다.", response = RvwSpecialplanRVO.class)
	@RequestMapping(value = "/rvwSpecialplanDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RvwSpecialplanRVO.class) })
	@ResponseBody
	public RestResponse<RvwSpecialplanRVO> getRvwSpecialplanDetail(@Valid @RequestBody RvwSpecialplanSVO svo,
			BindingResult bindingResult) throws RestException {
		LOG.debug("svo: {}", svo.toString());
		checkValidation(bindingResult);

		RvwSpecialplanRVO rvwSpecialplanRVO = rvwSpecialplanService.getRvwSpecialplanDetail(svo);

		if (rvwSpecialplanRVO != null) {
			return new RestResponse<>(rvwSpecialplanRVO, HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
	}

	/**
	 * 리뷰기획전 인기방송 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO spdpId, expoMmrClsfCd, replayExpoCont
	 * @return List<RvwProductRVO>
	 * @throws RestException
	 */
	@ApiOperation(value = "기획전 조회", notes = "리뷰기획전 인기방송 정보를 조회한다.", response = RvwProductRVO.class)
	@RequestMapping(value = "/pgmVodList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RvwProductRVO.class) })
	@ResponseBody
	public RestResponse<List<RvwProductRVO>> getPgmVodList(@RequestBody RvwSpecialplanSVO svo,
			BindingResult bindingResult) throws RestException {
		LOG.debug("svo: {}", svo.toString());
		checkValidation(bindingResult);

		List<RvwProductRVO> list = rvwSpecialplanService.getPgmVodList(svo);

		if (list != null && !list.isEmpty()) {
			return new RestResponse<>(list, HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
	}

	/**
	 * 편성 정보 목록 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO spdpId, expoMmrClsfCd, replayExpoCont
	 * @return List<RvwPgmRVO>
	 * @throws RestException
	 */
	@ApiOperation(value = "기획전 조회", notes = "리뷰기획전 인기방송 정보를 조회한다.", response = RvwPgmRVO.class)
	@RequestMapping(value = "/pgmList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RvwProductRVO.class) })
	@ResponseBody
	public RestResponse<List<RvwPgmRVO>> getPgmList(@RequestBody RvwSpecialplanSVO svo,
			BindingResult bindingResult) throws RestException {
		LOG.debug("svo: {}", svo.toString());
		checkValidation(bindingResult);

		List<RvwPgmRVO> list = rvwSpecialplanService.getPgmList(svo);

		if (list != null && !list.isEmpty()) {
			return new RestResponse<>(list, HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
	}

	/**
	 * 편성 상품 목록 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO spdpId, expoMmrClsfCd, replayExpoCont
	 * @return List<RvwProductRVO>
	 * @throws RestException
	 */
	@ApiOperation(value = "기획전 조회", notes = "리뷰기획전 인기방송 정보를 조회한다.", response = RvwProductRVO.class)
	@RequestMapping(value = "/pgmProductList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RvwProductRVO.class) })
	@ResponseBody
	public RestResponse<List<RvwProductRVO>> getPgmProductList(@RequestBody RvwSpecialplanSVO svo,
			BindingResult bindingResult) throws RestException {
		LOG.debug("svo: {}", svo.toString());
		checkValidation(bindingResult);

		List<RvwProductRVO> list = rvwSpecialplanService.getPgmProductList(svo);

		if (list != null && !list.isEmpty()) {
			return new RestResponse<>(list, HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
	}

	/**
	 * 리뷰 목록 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanCmntSVO
	 * @return RestResponse
	 * @throws RestException
	 */
	@ApiOperation(value = "리뷰 조회", notes = "리뷰를 조회한다.", response = RestResponse.class)
	@RequestMapping(value = "/getRvwCmntList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RestResponse.class) })
	@ResponseBody
	public RestResponse<PagingVO<RvwSpecialplanCmntRVO>> getRvwCmntList(@RequestBody RvwSpecialplanCmntSVO svo, BindingResult bindingResult) throws RestException {
		LOG.debug("svo: {}", svo.toString());
		checkValidation(bindingResult);

		PagingVO<RvwSpecialplanCmntRVO> list = rvwSpecialplanService.getRvwCmntList(svo);

		if (list != null && !list.isEmpty()) {
			return new RestResponse<>(list, HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
	}

	/**
	 * 리뷰 등록
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanCmntSVO
	 * @return RestResponse
	 * @throws RestException
	 */
	@ApiOperation(value = "리뷰 등록", notes = "리뷰를 등록한다.", response = RestResponse.class)
	@RequestMapping(value = "/regRvwCmnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RestResponse.class) })
	@ResponseBody
	public RestResponse<RvwPromotionRVO> regRvwCmnt(@RequestBody RvwSpecialplanCmntSVO svo, BindingResult bindingResult) throws RestException {
		LOG.debug("svo: {}", svo.toString());
		checkValidation(bindingResult);

		return rvwSpecialplanService.regRvwCmnt(svo);
	}

	/**
	 * 리뷰 수정
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanCmntSVO
	 * @return RestResponse
	 * @throws RestException
	 */
	@ApiOperation(value = "리뷰 수정", notes = "리뷰를 수정한다.", response = RestResponse.class)
	@RequestMapping(value = "/modifyRvwCmnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RestResponse.class) })
	@ResponseBody
	public RestResponse<?> modifyRvwCmnt(@RequestBody RvwSpecialplanCmntSVO svo, BindingResult bindingResult) throws RestException {
		LOG.debug("svo: {}", svo.toString());
		checkValidation(bindingResult);

		return rvwSpecialplanService.modifyRvwCmnt(svo);
	}

	/**
	 * 리뷰 삭제
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanCmntSVO
	 * @return RestResponse
	 * @throws RestException
	 */
	@ApiOperation(value = "리뷰 삭제", notes = "리뷰를 삭제한다.", response = RestResponse.class)
	@RequestMapping(value = "/removeRvwCmnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RestResponse.class) })
	@ResponseBody
	public RestResponse<?> removeRvwCmnt(@RequestBody RvwSpecialplanCmntSVO svo, BindingResult bindingResult) throws RestException {
		LOG.debug("svo: {}", svo.toString());
		checkValidation(bindingResult);

		boolean isSuccess = rvwSpecialplanService.removeRvwCmnt(svo);

		if(isSuccess) {
			return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
		}
	}
	
	/**
	 * 리뷰기획전 추천상품 조회
	 *
	 * @author
	 * @since 2025.02.06.
	 * @param RvwSpecialplanCtntCtlSVO
	 * @return RvwSpecialplanCtntWithProductRVO
	 * @throws RestException
	 */
	@ApiOperation(value = "리뷰기획전 추천상품 조회", notes = "리뷰기획전 추천상품 정보를 조회한다.", response = RvwSpecialplanCtntWithProductRVO.class)
	@RequestMapping(value = "/rvwSpecialplanCtnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RvwSpecialplanCtntWithProductRVO.class) })
	@ResponseBody
	public RestResponse<RvwSpecialplanCtntWithProductRVO> getRvwSpecialplanCtnt(@Valid @RequestBody RvwSpecialplanCtntCtlSVO svo,
			BindingResult bindingResult) throws RestException {
		checkValidation(bindingResult);
		
		RvwSpecialplanCtntWithProductRVO rvwSpecialplanCtntRVO = rvwSpecialplanService.getRvwSpecialplanCtnt(svo);

		if (rvwSpecialplanCtntRVO != null) {
			return new RestResponse<>(rvwSpecialplanCtntRVO, HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
	}

	/**
	 * 리뷰기획전 추천상품 조회
	 *
	 * @author
	 * @since 2025.05.29.
	 * @param RvwSpecialplanCtntCtlSVO
	 * @return RvwSpecialplanCtntWithProductRVO
	 * @throws RestException
	 */

	@PostMapping(value = "/getSelectRvwSpecialplanDetailList")
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RvwSpecialplanCtntWithProductRVO.class) })
	@ResponseBody
	public RestResponse<List<RvwSpecialplanRVO>> getSelectRvwSpecialplanDetailList(@RequestBody RvwSpecialplanSVO svo) throws RestException {
		List<RvwSpecialplanRVO> rvwSpecialplanRVO = rvwSpecialplanService.selectRvwSpecialplanDetailList(svo);

		if (rvwSpecialplanRVO != null) {
			return new RestResponse<>(rvwSpecialplanRVO, HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}


	/**
	 * 리뷰 목록 조회 (답글리스트 포함  (b2c EMC))
	 *
	 * @author
	 * @since 2025. 7. 3.
	 * @param RvwSpecialplanCmntSVO
	 * @return RestResponse
	 * @throws RestException
	 */
	@ApiOperation(value = "리뷰 목록 조회", notes = "리뷰 목록을 조회한다.", response = RestResponse.class)
	@RequestMapping(value = "/getPgmRvwList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RestResponse.class) })
	@ResponseBody
	public RestResponse<PagingVO<RvwSpecialplanCmntRVO>> getPgmRvwList(@RequestBody RvwSpecialplanCmntSVO svo, BindingResult bindingResult) throws RestException {
		LOG.debug("svo: {}", svo.toString());
		checkValidation(bindingResult);

		PagingVO<RvwSpecialplanCmntRVO> list = rvwSpecialplanService.getPgmRvwList(svo);

		if (list != null && !list.isEmpty()) {
			return new RestResponse<>(list, HttpStatus.OK, messageSource);
		} else {
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
	}

	/**
	 * 리뷰 등록 (b2c EMC)
	 *
	 * @author
	 * @since 2025. 7. 4.
	 * @param RvwSpecialplanCmntSVO
	 * @return RestResponse
	 * @throws RestException
	 */
	@ApiOperation(value = "리뷰 등록", notes = "리뷰를 등록한다.", response = RestResponse.class)
	@RequestMapping(value = "/regPgmRvw", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RestResponse.class) })
	@ResponseBody
	public RestResponse<RvwPromotionRVO> regPgmRvw(@RequestBody RvwSpecialplanCmntSVO svo) throws RestException {
		return rvwSpecialplanService.regPgmRvw(svo);
	}

}
