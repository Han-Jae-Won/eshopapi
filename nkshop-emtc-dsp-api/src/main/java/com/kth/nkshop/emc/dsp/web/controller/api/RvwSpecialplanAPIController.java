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

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.dsp.web.service.RvwSpecialplanService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanCmntSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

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
@RestController("DspRvwSpecialplanAPIController")
@RequestMapping(value = "/web/api")
@Api(value = "/web/api", description = "리뷰기획전 API")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class RvwSpecialplanAPIController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(RvwSpecialplanAPIController.class);

	@Autowired
	private RvwSpecialplanService rvwSpecialplanService;
	
	/**
	 * 리뷰 등록
	 * 
	 * @param RvwSpecialplanCmntSVO
	 * @param bindingResult
	 * @return RestResponse
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 4.
	 */
	@ApiOperation(value = "리뷰 등록", notes = "리뷰를 등록한다.", response = RestResponse.class)
	@RequestMapping(value = "/rvwspecialplan/regRvwCmnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RestResponse.class) })
	@ResponseBody
	public RestResponse<?> regRvwCmnt(@RequestBody RvwSpecialplanCmntSVO svo) throws RestException {
		if(StringUtil.isEmpty(SessionUtil.getCstId())) {
			RestResponse<?> restResp = new RestResponse<>();
			restResp.setResultCode("401");
			restResp.setResultMessage("로그인 후 이용해 주세요.");
			
			return restResp;
		}
		
		svo.setUsrId(SessionUtil.getCstId());
		CommonUtil.setSystemId(svo);

		return rvwSpecialplanService.regRvwCmnt(svo);
	}

	/**
	 * 리뷰 수정
	 *
	 * @param RvwSpecialplanCmntSVO
	 * @param bindingResult
	 * @return RestResponse
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 4.
	 */
	@ApiOperation(value = "리뷰 수정", notes = "리뷰를 수정한다.", response = RestResponse.class)
	@RequestMapping(value = "/rvwspecialplan/modifyRvwCmnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RestResponse.class) })
	@ResponseBody
	public RestResponse<?> modifyRvwCmnt(@RequestBody RvwSpecialplanCmntSVO svo) throws RestException {
		if(StringUtil.isEmpty(SessionUtil.getCstId())) {
			RestResponse<?> restResp = new RestResponse<>();
			restResp.setResultCode("401");
			restResp.setResultMessage("로그인 후 이용해 주세요.");

			return restResp;
		}
		
		svo.setUsrId(SessionUtil.getCstId());
		CommonUtil.setSystemId(svo);

		return rvwSpecialplanService.modifyRvwCmnt(svo);
	}

	/**
	 * 리뷰 삭제
	 *
	 * @param RvwSpecialplanCmntSVO
	 * @param bindingResult
	 * @return RestResponse
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 4.
	 */
	@ApiOperation(value = "리뷰 삭제", notes = "리뷰를 삭제한다.", response = RestResponse.class)
	@RequestMapping(value = "/rvwspecialplan/removeRvwCmnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RestResponse.class) })
	@ResponseBody
	public RestResponse<?> removeRvwCmnt(@RequestBody RvwSpecialplanCmntSVO svo) throws RestException {
		if(StringUtil.isEmpty(SessionUtil.getCstId())) {
			RestResponse<?> restResp = new RestResponse<>();
			restResp.setResultCode("401");
			restResp.setResultMessage("로그인 후 이용해 주세요.");

			return restResp;
		}
		
		svo.setUsrId(SessionUtil.getCstId());
		CommonUtil.setSystemId(svo);

		return rvwSpecialplanService.removeRvwCmnt(svo);
	}
}
