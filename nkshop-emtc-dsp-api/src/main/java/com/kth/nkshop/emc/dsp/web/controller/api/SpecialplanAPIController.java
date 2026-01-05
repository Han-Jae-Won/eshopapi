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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.dsp.web.service.SpecialplanService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterWithUnitRVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 상품 API 컨트롤러
 *
 * @author removealot
 * @since 2019. 3. 15.
 * @version
 * @see
 *
 *      <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 3. 15.   removealot  최초 생성
 *      </pre>
 */
@RestController("DspSpecialplanAPIController")
@RequestMapping(value = "/web/api")
@Api(value = "/web/api", description = "기획전 API")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class SpecialplanAPIController extends DefaultAPIController{
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(SpecialplanAPIController.class);

	@Autowired
	private SpecialplanService specialplanService;

	/**
	 * 카테고리 혹은 상품과 연결된 모든 기획전을 목록으로 조회
	 * 
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 4.
	 */
	@ApiOperation(value = "기획전 목록 조회", notes = "카테고리 혹은 상품과 연결된 모든 기획전을 목록으로 조회한다.", response = Boolean.class)
	@RequestMapping(value = "/specialplan/specialplanList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = SpecialplanMasterWithUnitRVO.class) })
	@ResponseBody
	public RestResponse<PagingVO<SpecialplanMasterWithUnitRVO>> specialplanList(@RequestBody SpecialplanListSVO svo) throws RestException {
		RestResponse<PagingVO<SpecialplanMasterWithUnitRVO>> restResponse = specialplanService.getSpecialplanList(svo);
		return restResponse;
	}
}
