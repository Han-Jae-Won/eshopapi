package com.kth.nkshop.emtc.dsp.api.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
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
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.broadcastKth.BroadcastKthRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastKth.BroadcastKthSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkChnlSVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkMessageRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkMessageSVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkSVO;
import com.kth.nkshop.emtc.domain.gw.liveTalk.TalkPlusSendMsgRVO;
import com.kth.nkshop.emtc.domain.gw.liveTalk.TalkPlusSendMsgSVO;
import com.kth.nkshop.emtc.dsp.api.service.BroadcastKthService;
import com.kth.nkshop.emtc.dsp.api.service.LiveTalkService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@RequestMapping(value = "/api/liveTalk")
@Api(value = "/liveTalk", description = "라이브톡")
@ApiResponses({
       @ApiResponse(code=500, message = "서버 에러.", response = ErrorResponse.class)
})
public class LiveTalkApiController extends DefaultAPIController {

	private static final Logger LOG = LoggerFactory.getLogger(LiveTalkApiController.class);
	
	@Autowired
	private MessageSource messageSource;
	
	@Autowired
	private LiveTalkService liveTalkService;
	
	@ApiOperation(value = "방송 라이브 톡 상세 데이터 조회", notes = "방송 라이브 톡 상세 데이터 조회합니다.", response = BroadcastKthRVO.class)
    @RequestMapping(value = "/liveTalkInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "라이브톡 데이터", response = LiveTalkInfoRVO.class)
    })
	@ResponseBody
	public RestResponse<LiveTalkInfoRVO> liveTalkInfo(@Valid @RequestBody LiveTalkSVO svo,  BindingResult bindingResult) {
		
		RestResponse<LiveTalkInfoRVO> restResponse = new RestResponse<>();
		
		try {
			LiveTalkInfoRVO rvo = liveTalkService.getLiveTalkInfo(svo);
			
			if(rvo != null) {
				restResponse.setData(rvo);
				restResponse.setResultCode(HttpStatus.OK.toString());
	            restResponse.setResultMessage("정상적으로 처리되었습니다.");
			} else {
				restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
	            restResponse.setResultMessage("방송 라이브 톡 상세 데이터가 없습니다.");
			}
		} catch(Exception e) {
			LOG.error("ERROR : " + e.toString());
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("방송 라이브 톡 상세 데이터 조회 과정에서 오류가 발생하였습니다.");
		}
		
		return restResponse;
	}
	
	@ApiOperation(value = "라이브톡 메시지 저장", notes = "라이브톡 메시지 저장합니다.")
	@RequestMapping(value = "/liveTalkMessage", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "라이브톡 메시지 저장 결과") })
	public RestResponse<?> liveTalkMessage(@Valid @RequestBody LiveTalkMessageSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);
		
		try {
			if (liveTalkService.liveTalkMessage(svo)) {
				return new RestResponse<>(HttpStatus.OK, messageSource);
			} else {
				return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
			}
		} catch (Exception e) {
			// TODO: handle exception
			LOG.error("liveTalkMessage error ", e);
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	}
	
	@ApiOperation(value = "라이브톡 전체 메시지 조회", notes = "라이브톡 전체 메시지 조회합니다.")
	@RequestMapping(value = "/liveTalkFullMessage", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "라이브톡 전체 메시지 조회 결과") })
	public RestResponse<?> liveTalkFullMessage(@Valid @RequestBody LiveTalkMessageSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);
		
		RestResponse<List<LiveTalkMessageRVO>> restResponse = new RestResponse<>();
		
		try {
			List<LiveTalkMessageRVO> rvo = liveTalkService.liveTalkFullMessage(svo);
			
			restResponse.setData(rvo);
			restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
		} catch (Exception e) {
			// TODO: handle exception
			LOG.error("liveTalkFullMessage error ", e);
			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("라이브톡 전체 메시지 조회에 실패 하였습니다.");
		}
		
		return restResponse;
	}
	
	@ApiOperation(value = "알파 룸 라이브톡 메시지 전송", notes = "알파 룸 라이브톡 메시지 전송합니다.")
	@RequestMapping(value = "/sendLiveTalkMessage", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "알파 룸 라이브톡 메시지 전송 결과") })
	public RestResponse<TalkPlusSendMsgRVO> sendLiveTalkMessage(@Valid @RequestBody TalkPlusSendMsgSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);
		
		RestResponse<TalkPlusSendMsgRVO> restResponse = new RestResponse<>();
		try {
			Map<String, String> dataMap = svo.getData();
			if(dataMap == null) {
				dataMap = new HashMap<String, String>();
			}
			dataMap.put("adminName", "톡PD");
			svo.setData(dataMap);
			
			TalkPlusSendMsgRVO rvo = liveTalkService.sendLiveTalkMessage(svo);
			if (rvo != null) {
				restResponse.setData(rvo);
				restResponse.setResultCode(HttpStatus.OK.toString());
	            restResponse.setResultMessage("정상적으로 처리되었습니다.");
			} else {
				restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
	            restResponse.setResultMessage("알파 룸 라이브톡 메시지 전송에 실패 하였습니다.");
			}
		} catch (Exception e) {
			// TODO: handle exception
			LOG.error("liveTalkMessage error ", e);
			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("알파 룸 라이브톡 메시지 전송에 실패 하였습니다.");
		}
		
		return restResponse;
	}
	
	@ApiOperation(value = "라이브톡 참여가능 여부 조회", notes = "라이브톡 참여가능 여부 조회합니다.")
	@RequestMapping(value = "/checkLiveTalkPrtcPss", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "라이브톡 참여가능 여부 조회 결과") })
	public RestResponse<String> checkLiveTalkPrtcPss(@Valid @RequestBody LiveTalkSVO svo, BindingResult bindingResult)
			throws RestException {
		LOG.info("svo: " + svo.toString());
		checkValidation(bindingResult);
		
		RestResponse<String> restResponse = new RestResponse<>();
		
		try {
			String result = liveTalkService.checkLiveTalkPrtcPss(svo);
			// 00: 참여가능, 01: 방송시작전, 02: 방송종료, 03: 참여불가
			restResponse.setData(result);
			restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
		} catch (Exception e) {
			// TODO: handle exception
			LOG.error("liveTalkFullMessage error ", e);
			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("라이브톡 참여 가능 여부 조회 실패 하였습니다.");
		}
		
		return restResponse;
	}
}
