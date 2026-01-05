package com.kth.nkshop.emc.cstord.web.controller.emc;


import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.cstord.web.service.MypageGiftCardMessageService;

import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.giftCard.*;
import groovy.util.logging.Slf4j;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@lombok.extern.slf4j.Slf4j
@RestController("MypageGiftMessageEMCController")
@RequestMapping(value = "/web/emc/auth/mypage/giftMessage")
@Api(value = "/web/emc/auth/mypage/giftMessage", description = "선물메시지")
@Slf4j
@RequiredArgsConstructor
public class MypageGiftCardMessageEMCController {

    private final MypageGiftCardMessageService mypageGiftCardMessageService;

    private final MessageSource messageSource;

    @ApiOperation(value = "선물메시지 이미지 리스트 조회", notes = "선물메시지 이미지 리스트 조회한다.")
    @PostMapping("/giftCardMessageList")
    @ApiResponses({
            @ApiResponse(code = 200, message = "선물메시지 이미지 리스트 조회한다.", response = GiftThmMessageRVO.class)
    })
    @ResponseBody
    public RestResponse<List<GiftThmMessageRVO>> giftCardMessageList(@RequestBody GiftCardMessageSVO giftCardMessageSVO) throws RestException{
        try {
            List<GiftThmMessageRVO> result = mypageGiftCardMessageService.giftCardMessageList(giftCardMessageSVO);
            log.info("MypageGiftMessageEMCController.giftCardMessageList Parameter => {}", giftCardMessageSVO);
            return new RestResponse<>(result, HttpStatus.OK, messageSource);
        } catch (Exception e) {
            log.error("MypageGiftMessageEMCController.giftCardMessageList Error => {}", e.getMessage());
            return new RestResponse<>(null, HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }

    @ApiOperation(value = "선물메시지 관리 내 정보 조회", notes = "선물메시지 관리 내 정보 조회한다.")
    @PostMapping("/giftCardMessageDetail")
    @ApiResponses({
            @ApiResponse(code = 200, message = "선물메시지 관리 내 정보 조회한다.", response = GiftThmMessageRVO.class)
    })
    @ResponseBody
    public RestResponse<List<GiftCardMessageRVO>> giftCardMessageDetail(@RequestBody GiftCstGiftMessageSVO giftCstGiftMessageSVO) throws RestException{
        try {
            List<GiftCardMessageRVO> result = mypageGiftCardMessageService.giftCardMessageDetail(giftCstGiftMessageSVO);
            log.info("MypageGiftMessageEMCController.giftCardMessageDetail Detail Parameter => {}", giftCstGiftMessageSVO);
            return new RestResponse<>(result, HttpStatus.OK, messageSource);
        } catch (Exception e) {
            log.error("MypageGiftMessageEMCController.giftCardMessageDetail Error => {}", e.getMessage());
            return new RestResponse<>(null, HttpStatus.INTERNAL_SERVER_ERROR, messageSource);

        }
    }

    @ApiOperation(value = "선물메시지 관리 내 선물카드 정보 등록", notes = "선물메시지 관리 내 선물카드 정보 등록한다.")
    @PostMapping("/addGiftCardMessage")
    @ApiResponses({
            @ApiResponse(code = 200, message = "선물메시지 관리 내 선물카드 정보 등록한다.", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<Boolean> addGiftCardMessage(@RequestBody GiftCstGiftMessageSVO giftCstGiftMessageSVO, HttpServletRequest request) throws RestException{
        try {
            mypageGiftCardMessageService.addGiftCardMessage(giftCstGiftMessageSVO, request);
            log.info("MypageGiftMessageEMCController.addGiftCardMessage Parameter => {}", giftCstGiftMessageSVO);
            return new RestResponse<>(true, HttpStatus.OK, messageSource);
        } catch (Exception e) {
            // 에러 응답도 회사 RestResponse 컨벤션에 맞게
            log.error("MypageGiftMessageEMCController.addGiftCardMessage Error => {}", e.getMessage());
            return new RestResponse<>(false, HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }

    @ApiOperation(value = "선물메시지 관리 내 선물카드 정보 수정", notes = "선물메시지 관리 내 선물카드 정보 수정한다.")
    @PostMapping("/updateGiftCardMessage")
    @ApiResponses({
            @ApiResponse(code = 200, message = "선물메시지 관리 내 선물카드 정보 수정한다.", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<Boolean> updateGiftCardMessage(@RequestBody GiftCstGiftMessageSVO giftCstGiftMessageSVO, HttpServletRequest request) throws RestException{
        try {

            mypageGiftCardMessageService.updateGiftCardMessage(giftCstGiftMessageSVO, request);
            log.info("MypageGiftMessageEMCController.updateGiftCardMessage Parameter => {}", giftCstGiftMessageSVO);
            return new RestResponse<>(true, HttpStatus.OK, messageSource);
        } catch (Exception e) {
            log.error("MypageGiftMessageEMCController.updateGiftCardMessage Error => {}", e.getMessage());
            return new RestResponse<>(false, HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }

    @ApiOperation(value = "선물메시지 디폴트 이미지 리스트 조회", notes = "선물메시지 디폴트 이미지 리스트 조회한다.")
    @PostMapping("/selectGiftCardMessageDefaultImg")
    @ApiResponses({
            @ApiResponse(code = 200, message = "선물메시지 디폴트 이미지 리스트 조회한다.", response = GiftThmMessageRVO.class)
    })
    @ResponseBody
    public RestResponse<List<GiftThmMessageRVO>> selectGiftCardMessageDefaultImg(@RequestBody GiftCardMessageSVO giftCardMessageSVO) throws RestException{
        try {
            List<GiftThmMessageRVO> result = mypageGiftCardMessageService.selectGiftCardMessageDefaultImg(giftCardMessageSVO);
            log.info("MypageGiftMessageEMCController.selectGiftCardMessageDefaultImg Parameter => {}", giftCardMessageSVO);
            return new RestResponse<>(result, HttpStatus.OK, messageSource);
        } catch (Exception e) {
            log.error("MypageGiftMessageEMCController.selectGiftCardMessageDefaultImg Error => {}", e.getMessage());
            return new RestResponse<>(null, HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }

    @ApiOperation(value = "선물메시지 등록여부 확인", notes = "선물메시지 등록여부 확인한다.")
    @PostMapping("/giftCardMessageCount")
    @ApiResponses({
            @ApiResponse(code = 200, message = "선물메시지 등록여부 확인한다.", response = GiftThmMessageRVO.class)
    })
    @ResponseBody
    public RestResponse<Integer> giftCardMessageCount(@RequestBody GiftCstGiftMessageSVO giftCstGiftMessageSVO) throws RestException{
        try {
            int result = mypageGiftCardMessageService.giftCardMessageCount(giftCstGiftMessageSVO);
            log.info("MypageGiftMessageEMCController.giftCardMessageCount Parameter => {}", giftCstGiftMessageSVO);
            return new RestResponse<>(result, HttpStatus.OK, messageSource);
        } catch (Exception e) {
            log.error("MypageGiftMessageEMCController.giftCardMessageCount Error => {}", e.getMessage());
            return new RestResponse<>(null, HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }
}
