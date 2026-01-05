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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanCtntWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanSVO;
import com.kth.nkshop.emtc.dsp.api.model.MobileLiveNtfcResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.BroadcastScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.dsp.api.service.BroadcastNotificationService;
import com.kth.nkshop.emtc.dsp.api.service.BroadcastScheduleService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 클래스에 대한 상세 설명
 *
 * @author goldfish
 * @since 2019. 2. 20.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 2. 20.  goldfish  최초 생성
 * </pre>
 */
@RestController
@RequestMapping(value = "/api/broadcastNotification")
@Api(value = "/broadcastNotification", description = "방송알림")
@ApiResponses({
       @ApiResponse(code=500, message = "서버 에러.", response = ErrorResponse.class)
})
public class BroadcastNotificationAPIController extends DefaultAPIController{

	private static final Logger LOG = LoggerFactory.getLogger(BroadcastNotificationAPIController.class);
	
	@Autowired
	BroadcastNotificationService broadcastNotificationService;
	
	@Autowired
	BroadcastScheduleService broadcastScheduleService;

    @Autowired
    private MessageSource messageSource;
	
	@ApiOperation(value = "방송상품 알림 목록 조회", notes = "방송상품 알림 목록을 조회합니다.", response = BroadcastNotificationRVO.class)
    @RequestMapping(value = "/findBroadcastNtfcList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "방송상품 알림 결과목록", response = BroadcastNotificationRVO.class)
    })
    @ResponseBody
    public RestResponse<PagingVO<BroadcastNotificationRVO>> findBroadcastNtfcList(@Valid @RequestBody BroadcastNotificationSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo.toString());   
        checkValidation(bindingResult);
        PagingVO<BroadcastNotificationRVO> pagingVO = broadcastNotificationService.findBroadcastNtfc(svo);
        
        RestResponse<PagingVO<BroadcastNotificationRVO>> restResponse = new RestResponse<>();
        
        if(pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("방송상품 알림 목록이 존재하지 않습니다.");
        }
        return restResponse;
    }
	
	@ApiOperation(value = "방송상품 알림 단건 조회", notes = "방송상품 알림 상세정보를 조회합니다.", response = BroadcastNotificationRVO.class)
    @RequestMapping(value = "/searchBroadcastNtfcDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "방송상품 알림 단건 조회", response = BroadcastNotificationRVO.class)
    })
    @ResponseBody
	public RestResponse<BroadcastNotificationRVO> searchBroadcastNtfcDetail(@Valid @RequestBody BroadcastNotificationDetailSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());   
        checkValidation(bindingResult);
        // 현재 시각
//     	LocalDateTime now = LocalDateTime.now();
//     	
//     	String clientMdaType = "";
//     	if(svo.getMdaTpCd().equals("004")) {
//     		clientMdaType = "EC";
//     	}else if(svo.getMdaTpCd().equals("005")) {
//     		clientMdaType = "MC";
//     	}else {
//     		clientMdaType = "EC";
//     	}
//     	
//     	LocalDate localDate = LocalDate.now();
//     	String searchStartDate = localDate.format(DateTimeFormatter.BASIC_ISO_DATE);
     	
//		List<BroadcastScheduleWithProductRVO> scheduleList = broadcastScheduleService.getTvshoppingScheduleList(1, 5, searchStartDate,
//																	ClientMediaType.valueOfIAESafe(clientMdaType), now, null, svo.getSessionCstClsfCd(), true);
        
        BroadcastNotificationRVO rvo = broadcastNotificationService.findBroadcastNtfcDetail(svo);
        RestResponse<BroadcastNotificationRVO> restResponse = new RestResponse<BroadcastNotificationRVO>();
        
        if (rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("방송상품 알림 정보가 존재하지 않습니다.");
		}
		return restResponse;
	}
	
	@ApiOperation(value = "방송상품 알림 등록", notes = "방송상품 알림을 등록합니다.", response = Boolean.class)
    @RequestMapping(value = "/addBroadcastNtfc", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "방송상품 알림 등록", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<String> addBroadcastNtfc(@Valid @RequestBody BroadcastNotificationSaveSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        RestResponse<String> restResponse = new RestResponse<String>();
        
        if(!StringUtil.isEmpty(svo.getSmsRcvYn()) && !svo.getSmsRcvYn().equals("Y")) {
        	restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("방송 알림을 받기 위해서는 반드시 광고성정보 SMS 수신동의를 하셔야합니다.");
			return restResponse;
        }
//      동일 회원, 동일 상품일 경우 RETURN
        BroadcastNotificationSaveSVO findbroadcastNtfcAlreadyAddYn = broadcastNotificationService.findbroadcastNtfcAlreadyAddYn(svo.getCstId(), svo.getPrdId());
        if(findbroadcastNtfcAlreadyAddYn == null) {
        	restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("존재하지 않는 상품입니다.");
			return restResponse;
        }
        if(!StringUtil.isEmpty(findbroadcastNtfcAlreadyAddYn.getExistYn()) && findbroadcastNtfcAlreadyAddYn.getExistYn() > 0) {
        	restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("이미 등록된 상품입니다.");
			return restResponse;
        }
        
        svo.setMlNtfcYn("N");
        String brdNtfcSeq = broadcastNotificationService.addBroadcastNtfc(svo);
        if (StringUtil.isNotEmpty(brdNtfcSeq)) {
        	restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(brdNtfcSeq);
        }else {
        	restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			restResponse.setResultMessage("처리되지 않았습니다.");
        }
        return restResponse;
    }
	
	@ApiOperation(value = "방송상품 알림 수정", notes = "방송상품 알림을 수정합니다.", response = Boolean.class)
    @RequestMapping(value = "/modifyBroadcastNtfc", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "방송상품 알림 수정", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> modifyBroadcastNtfc(@Valid @RequestBody BroadcastNotificationSaveSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        if(StringUtil.isEmpty(svo.getBrdNtfcCtlSeq())) {
        	return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "상품이 존재하지 않습니다.");
        }
        if (broadcastNotificationService.modifyBroadcastNtfc(svo) > 0) {
        	return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }
	
	@ApiOperation(value = "방송상품 알림 삭제", notes = "방송상품 알림을 삭제합니다.", response = Boolean.class)
    @RequestMapping(value = "/removeBroadcastNtfc", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "방송상품 알림 삭제", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> removeBroadcastNtfc(@Valid @RequestBody BroadcastNotificationRemoveSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        if(svo.getBrdNtfcCtlSeqs()== null || svo.getBrdNtfcCtlSeqs().size() < 1) {
        	return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "목록이 존재하지 않습니다.");
        }
        //완전삭제
        if (broadcastNotificationService.removeBroadcastNtfc(svo) > 0) {
        	return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "등록 되지 않은 방송알림입니다.");
        }
    }
	
	@ApiOperation(value = "모바일라이브 알림 등록", notes = "방송상품 알림을 등록합니다.", response = Boolean.class)
    @RequestMapping(value = "/addMobileLiveNtfc", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "방송상품 알림 등록", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<String> addMobileLiveNtfc(@Valid @RequestBody BroadcastNotificationSaveSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        RestResponse<String> restResponse = new RestResponse<String>();
        
        if(!StringUtil.isEmpty(svo.getSmsRcvYn()) && !svo.getSmsRcvYn().equals("Y")) {
        	restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("방송 알림을 받기 위해서는 반드시 광고성정보 SMS 수신동의를 하셔야합니다.");
			return restResponse;
        }
//      동일 회원, 동일 상품일 경우 RETURN

		try {
			LOG.info("방송알림 대상 :: cstId = " + svo.getCstId() + ", 편성ID = " + svo.getSchdSeq() + ", BrdNtfcCtlSeq = " + svo.getBrdNtfcCtlSeq() + ", prdId = " + svo.getPrdId() + ", 기간 = " + svo.getRcvDurTpCd() + "/" + svo.getRcvTmsTpCd());
			MobileLiveNtfcResult result = broadcastNotificationService.addMobileLiveNtfc((svo));
            try {
                broadcastNotificationService.saveMobileLiveNtfcHistory(result, svo);
            }catch (Exception e)
            {
                LOG.error("내부 기록 저장 중 오류", e);
            }
            restResponse = result.getResult();
        }
		catch (Exception e){
			LOG.error("ML 방송 알림 등록 중 오류", e);
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, "방송 알림 등록 처리 중 오류가 발생하였습니다");
		}

        return restResponse;
    }
	
	@ApiOperation(value = "모바일라이브 알림 삭제", notes = "방송상품 알림을 삭제합니다.", response = RestResponse.class)
    @RequestMapping(value = "/removeMobileLiveNtfc", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "방송상품 알림 삭제", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> removeMobileLiveNtfc(@Valid @RequestBody BroadcastNotificationRemoveSVO svo, BindingResult bindingResult) throws Exception{
        checkValidation(bindingResult);

        try{
            if("".equals(StringUtil.defaultString(svo.getBrdNtfcCtlSeq(), "")) && "".equals(StringUtil.defaultString(svo.getSchdSeq(), ""))) {
                return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "목록이 존재하지 않습니다.");
            }
            MobileLiveNtfcResult result = broadcastNotificationService.removeMobileLiveNtfc(svo);
            try {
                broadcastNotificationService.saveMobileLiveNtfcHistory(result, svo);
            }catch (Exception e){
                LOG.error("내부 기록 저장 중 오류", e);
            }
            return result.getResult();
        }catch (Exception e){
            LOG.error("ML 방송 알림 삭제 처리 중 오류", e);
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, "방송 알림 삭제 처리 중 오류가 발생하였습니다");
        }
    }

    @ApiOperation(value = "PGM 방송상품 알림 단건 조회", notes = "PGM 방송상품 알림 상세정보를 조회합니다.", response = BroadcastNotificationRVO.class)
    @RequestMapping(value = "/getPgmNotification", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "PGM 방송상품 알림 단건 조회", response = BroadcastNotificationRVO.class)
    })
    @ResponseBody
    public RestResponse<BroadcastNotificationRVO> getPgmNotification(@Valid @RequestBody BroadcastNotificationDetailSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo.toString());
        checkValidation(bindingResult);

        BroadcastNotificationRVO rvo = broadcastNotificationService.findPgmNtfcDetail(svo);
        RestResponse<BroadcastNotificationRVO> restResponse = new RestResponse<BroadcastNotificationRVO>();

        if (rvo != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvo);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("방송상품 알림 정보가 존재하지 않습니다.");
        }
        return restResponse;
    }

    /**
     * 방송알림 PGM 조회
     *
     * @author
     * @since 2025.06.23.
     * @param BroadcastNotificationDetailSVO
     * @return BroadcastNotificationRVO
     * @throws RestException
     */

    @PostMapping(value = "/getSelectSpecialplanDetailList")
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RvwSpecialplanCtntWithProductRVO.class) })
    @ResponseBody
    public RestResponse<List<BroadcastNotificationRVO>> getSelectSpecialplanDetailList(@RequestBody BroadcastNotificationDetailSVO svo) throws RestException {
        List<BroadcastNotificationRVO> BroadcastNotificationRVO = broadcastNotificationService.selectSpecialplanPgmList(svo);
        if (BroadcastNotificationRVO != null) {
            return new RestResponse<>(BroadcastNotificationRVO, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }

    }
}
