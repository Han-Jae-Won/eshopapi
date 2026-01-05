package com.kth.nkshop.emtc.dsp.api.controller;

import java.util.Map;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.broadcastKth.BroadcastKthRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastKth.BroadcastKthSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.dsp.api.service.BroadcastKthService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 
 * @author hyoungjukim
 * @desc 회사 홈페이지 지원용 데이터 조회 API Controller
 *
 */
@RestController
@RequestMapping(value = "/api/broadcastKth")
@Api(value = "/broadcastKth", description = "회사홈페이지노출데이터")
@ApiResponses({
       @ApiResponse(code=500, message = "서버 에러.", response = ErrorResponse.class)
})
public class BroadcastKthApiController extends DefaultAPIController {

	private static final Logger LOG = LoggerFactory.getLogger(BroadcastKthApiController.class);
	
	@Autowired
	private BroadcastKthService broadcastKthService;
	
	@ApiOperation(value = "회사 홈페이지 노출용 상품 데이터 조회", notes = "회사 홈페이지 노출용 상품 데이터를 조회합니다.", response = BroadcastKthRVO.class)
    @RequestMapping(value = "/getBroadcastPrdInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "방송상품 데이터", response = BroadcastKthRVO.class)
    })
	@ResponseBody
	public RestResponse<BroadcastKthRVO> getBroadcastPrdInfo(@Valid @RequestBody BroadcastKthSVO svo,  BindingResult bindingResult) {
		
		RestResponse<BroadcastKthRVO> restResponse = new RestResponse<>();
		BroadcastKthRVO broadcastKthRvo = new BroadcastKthRVO();
		String infoDate = "";
		
		if(null != svo && null != svo.getInfoDate() && !"".equals(svo.getInfoDate())) {
		    infoDate = svo.getInfoDate();
		}
		
		try {
			broadcastKthRvo = broadcastKthService.getBroadcastPrdInfo(infoDate);
			
			if(null != broadcastKthRvo) {
				restResponse.setData(broadcastKthRvo);
				restResponse.setResultCode(HttpStatus.OK.toString());
	            restResponse.setResultMessage("정상적으로 처리되었습니다.");
			} else {
				restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
	            restResponse.setResultMessage("회사 홈페이지 노출용 데이터가 없습니다.");
			}
		} catch(Exception e) {
			LOG.error("ERROR : " + e.toString());
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회사 홈페이지 노출용 데이터 조회 과정에서 오류가 발생하였습니다.");
		}
		
		return restResponse;
	}
}
