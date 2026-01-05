package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.cstord.api.service.CustomerService;
import com.kth.nkshop.emtc.cstord.api.service.GiftiShowGiftBoxService;
import com.kth.nkshop.emtc.cstord.api.service.GiftishowAlphaPointApiService;
import com.kth.nkshop.emtc.cstord.api.service.GiftishowPosService;
import com.kth.nkshop.emtc.cstord.api.service.KtVoucherService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerUseLmtRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerUseLmtSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.giftishow.*;
import com.kth.nkshop.emtc.domain.ord.order.CardCodeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [class 설명]
 *
 * @author taeyong
 * @since 2025. 06. 20.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025. 06. 20.    taeyong        최초작성
 *      </pre>
 */
@Slf4j
@RestController
@RequestMapping(value = "/api/giftishowpoint")
@Api(value = "/api/giftishowpoint", description = "기프티쇼알파포인트")
public class GiftishowAlphaPointController extends DefaultAPIController {

    @Autowired
    private GiftishowAlphaPointApiService giftishowAlphaPointService;

    @Autowired
    private GiftiShowGiftBoxService giftiShowGiftBoxService;

    @Autowired
    private GiftishowPosService giftishowPosService;

    @Autowired
    private KtVoucherService ktVoucherService;

    @Autowired
    private CustomerService customerService;

	@ApiOperation(value = "기프티쇼 알파포인트 사용가능 포인트 조회", notes = "0101.기프티쇼 알파포인트 사용가능 포인트를 조회합니다.", response = GiftiShowPointRVO.class)
    @RequestMapping(value = "/pointBalance", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "요청성공", response = GiftiShowPointRVO.class)
    })
    @ResponseBody
    public RestResponse<GiftiShowPointRVO> pointBalance(@Valid @RequestBody String cstId, BindingResult bindingResult) throws RestException{
		log.info("GiftishowAlphaPointController pointBalance cstId : " + cstId);

        checkValidation(bindingResult);

        RestResponse<GiftiShowPointRVO> restResponse    = new RestResponse<>();

        //서비스에서 처리
        //String dlgCstId = customerService.searchDlgCstIdByCstId(cstId);

        GiftiShowPointRVO res = giftishowAlphaPointService.getUsePssAlphaPnAmt(cstId);

        if(res != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(res);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }

        return restResponse;
    }

    @ApiOperation(value = "소멸예정포인트(30일이내) 조회", notes = "0108.소멸예정(30일이내) 포인트를 조회합니다.", response = GiftiShowPointRVO.class)
    @RequestMapping(value = "/pointExtinction", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "요청성공", response = GiftiShowPointRVO.class)
    })
    @ResponseBody
    public RestResponse<GiftiShowPointRVO> pointExtinction(@Valid @RequestBody String cstId, BindingResult bindingResult) throws RestException{
        log.info("GiftishowAlphaPointController pointExtinction cstId : " + cstId);

        checkValidation(bindingResult);

        RestResponse<GiftiShowPointRVO> restResponse    = new RestResponse<>();

        String dlgCstId = customerService.searchDlgCstIdByCstId(cstId);

        GiftiShowPointRVO res = giftishowAlphaPointService.getExtAlphaPnAmt(dlgCstId);

        if(res != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(res);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }

        return restResponse;
    }

    @ApiOperation(value = "포인트 이력 조회", notes = "0102.포인트 이력을 조회합니다.", response = GiftiShowPointRVO.class)
    @RequestMapping(value = "/pointHistory", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "요청성공", response = GiftiShowPointRVO.class)
    })
    @ResponseBody
    public RestResponse<GiftiShowPointRVO> pointHistory(@Valid @RequestBody GiftiShowPointSVO.PointHistoryParam pointHistoryParam, BindingResult bindingResult) throws RestException{
        log.info("GiftishowAlphaPointController pointHistory pointHistoryParam : " + pointHistoryParam);

        checkValidation(bindingResult);

        RestResponse<GiftiShowPointRVO> restResponse    = new RestResponse<>();

        // service에서 처리
        //String dlgCstId = customerService.searchDlgCstIdByCstId(pointHistoryParam.getUser_id());
        //pointHistoryParam.setUser_id(dlgCstId);

        GiftiShowPointRVO res = giftishowAlphaPointService.getAlphaPnHistoryList(pointHistoryParam);
        log.info("GiftishowAlphaPointController pointHistory res : " + res);

        if(res != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(res);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }

        return restResponse;
    }

    @ApiOperation(value = "환불 가능 포인트 목록 조회", notes = "0111.환불 가능 포인트 목록 조회합니다.", response = GiftiShowPointRVO.class)
    @RequestMapping(value = "/pointRefundPossible", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "요청성공", response = GiftiShowPointRVO.class)
    })
    @ResponseBody
    public RestResponse<GiftiShowPointRVO> pointRefundPossible(@Valid @RequestBody GiftiShowPointSVO.PointRefundPossibleParam pointRefundPossibleParam, BindingResult bindingResult) throws RestException{
        log.info("GiftishowAlphaPointController pointRefundPossible pointRefundPossibleParam : " + pointRefundPossibleParam);

        checkValidation(bindingResult);

        RestResponse<GiftiShowPointRVO> restResponse    = new RestResponse<>();

        String dlgCstId = customerService.searchDlgCstIdByCstId(pointRefundPossibleParam.getUser_id());
        pointRefundPossibleParam.setUser_id(dlgCstId);

        GiftiShowPointRVO res = giftishowAlphaPointService.getAlphaPnRefundPossibleList(pointRefundPossibleParam);

        if(res != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(res);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }

        return restResponse;
    }

    @ApiOperation(value = "기프티쇼 상품권 등록 알파포인트 전환", notes = "기프티쇼 상품권을 등록하여 알파포인트로 전환합니다.", response = Map.class)
    @RequestMapping(value = "/cpnRegToAlphaPointChgn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "요청성공", response = Map.class)
    })
    @ResponseBody
    public RestResponse<Map<String, Object>> cpnRegToAlphaPointChgn(@Valid @RequestBody GiftiShowMBSCouponSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException{
        log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn svo : " + svo.toString());

        checkValidation(bindingResult);

        RestResponse<Map<String, Object>> restResponse    = new RestResponse<>();
        Map<String, Object> map = new HashMap<String, Object>();

        map.put("resCode", "E9999");

        CustomerUseLmtSVO useLmtSVO = new CustomerUseLmtSVO();
        useLmtSVO.setUseLmtId(svo.getUseLmtId());
        useLmtSVO.setUseLmtTpCd("11");
        useLmtSVO.setInstprId(svo.getInstprId());
        useLmtSVO.setMdfprId(svo.getMdfprId());

        // 6회이상 잠겼는지 체크
        CustomerUseLmtRVO useLmtRVO = ktVoucherService.customerUseLmtCheck(useLmtSVO);

        log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn useLmtRVO : " + useLmtRVO);

        if("1".equals(useLmtRVO.getUseLmtYn())) {
            map.put("resCode", "E9011"); //사용제한
        } else{
            //상품권 상세조회 - 단일상품권상세정보(0451)
            MyCouponVO res =  giftiShowGiftBoxService.getCouponInfo(svo);

            log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn res : " + res);

            if(res != null) {
                // 핀상태 발행(01), 재발행(06)
                if("01".equals(res.getPinStatusCd()) || "06".equals(res.getPinStatusCd())){
                    // 고객 사용제한 초기화
                    ktVoucherService.updateCustomerReset(useLmtSVO);

                    // 상품권 잔액 확인
                    GiftiShowPOSBalanceCheckerSVO giftiShowPOSBalanceCheckerSVO = new GiftiShowPOSBalanceCheckerSVO();
                    giftiShowPOSBalanceCheckerSVO.setPos_fun_type("01");
                    giftiShowPOSBalanceCheckerSVO.setReceiver_chk_type("2");
                    giftiShowPOSBalanceCheckerSVO.setNum_input_type("1");
                    giftiShowPOSBalanceCheckerSVO.setPin_no(svo.getPin_no());

                    GiftiShowPOSBalanceCheckerRVO giftiShowPOSBalanceCheckerRVO = giftishowPosService.getGiftishowposBlanceChecker(giftiShowPOSBalanceCheckerSVO);

                    log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn giftiShowPOSBalanceCheckerRVO : " + giftiShowPOSBalanceCheckerRVO);

                    if(giftiShowPOSBalanceCheckerRVO != null) {
                        log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn giftiShowPOSBalanceCheckerRVO.getResCode() : " + giftiShowPOSBalanceCheckerRVO.getResCode());
                        log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn giftiShowPOSBalanceCheckerRVO.getResMsg() : " + giftiShowPOSBalanceCheckerRVO.getResMsg());

                        if("0000".equals(giftiShowPOSBalanceCheckerRVO.getResCode())){

                            if(giftiShowPOSBalanceCheckerRVO.getValidPrdEndDt() != null){
                                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
                                LocalDate endDate = LocalDate.parse(giftiShowPOSBalanceCheckerRVO.getValidPrdEndDt(), formatter);

                                // 오늘 날짜
                                LocalDate today = LocalDate.now();

                                log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn today : " + today);
                                log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn endDate : " + endDate);

                                // 유효기간 체크
                                if (!today.isAfter(endDate)) {
                                    // 포인트로 전환 할 금액
                                    String chargeAmount = "0";

                                    log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn giftiShowPOSBalanceCheckerRVO.getBalance() : " + giftiShowPOSBalanceCheckerRVO.getBalance());

                                    if(giftiShowPOSBalanceCheckerRVO.getBalance() != null){
                                        chargeAmount = giftiShowPOSBalanceCheckerRVO.getBalance();
                                    } else{
                                        if(giftiShowPOSBalanceCheckerRVO.getPosNetResVo() != null){
                                            log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn giftiShowPOSBalanceCheckerRVO.getPosNetResVo() : " + giftiShowPOSBalanceCheckerRVO.getPosNetResVo());

                                            if(giftiShowPOSBalanceCheckerRVO.getPosNetResVo().getPrcost() != null){
                                                chargeAmount = giftiShowPOSBalanceCheckerRVO.getPosNetResVo().getPrcost();
                                            }
                                        }
                                    }

                                    log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn chargeAmount : " + chargeAmount);

                                    if(Integer.parseInt(chargeAmount) > 0){
                                        // 상품권 -> 포인트 전환 프로세스

                                        log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn SessionUtil.getCstId() : " + SessionUtil.getCstId());
                                        log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn svo.getCstId() : " + svo.getCstId());

                                        String dlgCstId = customerService.searchDlgCstIdByCstId(svo.getCstId());

                                        GiftiShowPointSVO.PointAddParam pointAddParam = new GiftiShowPointSVO.PointAddParam();
//                                        pointAddParam.setUser_id(svo.getCstId());
                                        pointAddParam.setUser_id(dlgCstId);
                                        pointAddParam.setLoggingApiExeTpVal("FO_GFT2PNT");
                                        pointAddParam.setAction_type("01");
                                        pointAddParam.setAction_type_detail("05");
                                        pointAddParam.setMemo("상품권 포인트 전환");
                                        pointAddParam.setCharge_amount(chargeAmount);
                                        pointAddParam.setEcpnPinNo(svo.getPin_no());
                                        pointAddParam.setRequest_info1(svo.getPin_no());
                                        pointAddParam.setRequest_info2("");
                                        pointAddParam.setRecharge_type_cd("07");

                                        Boolean cpnRegToAlphaPointChgn = giftishowAlphaPointService.cpnRegToAlphaPointChgn(pointAddParam);

                                        log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn cpnRegToAlphaPointChgn : " + cpnRegToAlphaPointChgn);

                                        if(cpnRegToAlphaPointChgn) {
                                            map.put("resCode", "0000");
                                        }else{
                                            log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn 9999 E0108 : " );
                                            map.put("resCode", "E0108");
                                        }
                                    }else{
                                        log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn 88888 E0006 : " );
                                        map.put("resCode", "E0006");
                                    }
                                } else {
                                    log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn 88888 E0007 : " );

                                    map.put("resCode", "E0007");
                                }
                            }
                        }else{
                            // 고객 사용제한 + 1
                            log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn 555555 E0303 : " );

                            ktVoucherService.insertCustomerUseLmtCtl(useLmtSVO);
                            map.put("resCode", "E0303");
                        }
                    }else{
                        // 고객 사용제한 + 1
                        log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn 666666 E0303 : " );

                        ktVoucherService.insertCustomerUseLmtCtl(useLmtSVO);
                        map.put("resCode", "E0303");
                    }
                }else if("02".equals(res.getPinStatusCd())){
                    // 교환(사용완료)
                    // 고객 사용제한 + 1
                    log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn 222222 E0006 : " );

                    ktVoucherService.insertCustomerUseLmtCtl(useLmtSVO);
                    map.put("resCode", "E0006");
                }else if("08".equals(res.getPinStatusCd()) || "11".equals(res.getPinStatusCd())){
                    log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn 11 E0007 : " );
                    // 08: 기간만료, 11: 잔액기간만료
                    // 고객 사용제한 + 1
                    ktVoucherService.insertCustomerUseLmtCtl(useLmtSVO);
                    map.put("resCode", "E0007");
                }else{
                    // 고객 사용제한 + 1
                    log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn 11111 E0303 : " );

                    ktVoucherService.insertCustomerUseLmtCtl(useLmtSVO);
                    map.put("resCode", "E0303");
                }
            }else{
                // 고객 사용제한 + 1
                log.info("GiftishowAlphaPointController cpnRegToAlphaPointChgn 2222222 E0002 : " );

                ktVoucherService.insertCustomerUseLmtCtl(useLmtSVO);
                map.put("resCode", "E0002");
            }
        }

        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(map);

        return restResponse;
    }

    @ApiOperation(value = "잔액 환불 포인트 조회", notes = "0110.잔액 환불 포인트를 조회합니다.", response = GiftiShowPointRVO.class)
    @RequestMapping(value = "/pointRefundRemain", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "요청성공", response = GiftiShowPointRVO.class)
    })
    @ResponseBody
    public RestResponse<GiftiShowPointRVO> pointRefundRemain(@Valid @RequestBody String cstId, BindingResult bindingResult) throws RestException{
        log.info("GiftishowAlphaPointController pointRefundRemain cstId : " + cstId);

        checkValidation(bindingResult);

        RestResponse<GiftiShowPointRVO> restResponse    = new RestResponse<>();

        String dlgCstId = customerService.searchDlgCstIdByCstId(cstId);

        GiftiShowPointRVO res = giftishowAlphaPointService.getPointRefundRemain(dlgCstId);

        if(res != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(res);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }

        return restResponse;
    }

    @ApiOperation(value = "알파포인트 포인트 적립 취소(충전취소)", notes = "포인트 충전으로 충전한 알파포인트를 취소 합니다.", response = Map.class)
    @RequestMapping(value = "/pointAddCancel", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "요청성공", response = Map.class)
    })
    @ResponseBody
    public RestResponse<Map<String, Object>> pointAddCancel(@Valid @RequestBody GiftiShowPointSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException{
        log.info("GiftishowAlphaPointController pointAddCancel svo : " + svo);

        checkValidation(bindingResult);

        RestResponse<Map<String, Object>> restResponse    = new RestResponse<>();
        Map<String, Object> map = new HashMap<String, Object>();

        map.put("resCode", "0000");

        // 포인트 충전 포인트 취소 프로세스
//        String dlgCstId = customerService.searchDlgCstIdByCstId(cstId);

        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(map);

        return restResponse;
    }

    @ApiOperation(value = "알파포인트 환불 신청", notes = "알파포인트 환불 신청을 합니다.", response = Map.class)
    @RequestMapping(value = "/refundRequest", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "요청성공", response = Map.class)
    })
    @ResponseBody
    public RestResponse<Map<String, Object>> refundRequest(@Valid @RequestBody GiftiShowPointSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException{
        log.info("GiftishowAlphaPointController refundRequest svo : " + svo);

        checkValidation(bindingResult);

        RestResponse<Map<String, Object>> restResponse    = new RestResponse<>();
        Map<String, Object> map = new HashMap<String, Object>();

        String dlgCstId = customerService.searchDlgCstIdByCstId(svo.getCstId());
        svo.setCstId(dlgCstId);

        // 알파포인트 환불 신청 프로세스
        Map<String, Object> resultMap = giftishowAlphaPointService.refundRequest(svo);

        if(resultMap != null) {
            map.put("resCode", resultMap.get("resCd"));
            map.put("resMsg", resultMap.get("resMsg"));

            if("0000".equals(resultMap.get("resCd"))) {
                restResponse.setResultCode(HttpStatus.OK.toString());
                restResponse.setResultMessage("정상적으로 처리되었습니다.");
            }else{
                restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
                restResponse.setResultMessage(String.valueOf(resultMap.get("resMsg")));
            }
            restResponse.setData(map);
        }else{
            map.put("resCode", "9999");
            map.put("resMsg", "알파포인트 환불 신청하기 중 오류 발생하였습니다.");

            restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
            restResponse.setResultMessage("알파포인트 환불 신청하기 중 오류 발생하였습니다.");
            restResponse.setData(map);
        }

        return restResponse;
    }

    @ApiOperation(value = "포인트 전체 취소(포인트 차감 취소)", notes = "포인트 전체 취소(포인트 차감 취소) 신청을 합니다.", response = Map.class)
    @RequestMapping(value = "/pointUseCancel", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "요청성공", response = Map.class)
    })
    @ResponseBody
    public RestResponse<GiftiShowPointRVO> pointUseCancel(@Valid @RequestBody GiftiShowPointSVO.PointUseCancelParam pointUseCancelParam, BindingResult bindingResult, HttpServletRequest request) throws RestException{
        log.info("GiftishowAlphaPointController pointUseCancel svo : " + pointUseCancelParam);

        checkValidation(bindingResult);

        RestResponse<GiftiShowPointRVO> restResponse    = new RestResponse<>();

        // 대표고객아이디 조회
        String dlgCstId = customerService.searchDlgCstIdByCstId(pointUseCancelParam.getUser_id());
        pointUseCancelParam.setUser_id(dlgCstId);

        // 알파포인트 포인트 차감 취소 신청 프로세스
        restResponse = giftishowAlphaPointService.pointUseCancel(pointUseCancelParam);

        if(restResponse != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
        }else{
            restResponse = new RestResponse<>();
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }

        return restResponse;
    }

    @ApiOperation(value = "포인트 부분 취소(포인트 차감 취소)", notes = "포인트 부분 취소(포인트 차감 취소) 신청을 합니다.", response = Map.class)
    @RequestMapping(value = "/pointUsePartCancel", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "요청성공", response = Map.class)
    })
    @ResponseBody
    public RestResponse<GiftiShowPointRVO> pointUsePartCancel(@Valid @RequestBody GiftiShowPointSVO.PointUsePartCancelParam pointUsePartCancelParam, BindingResult bindingResult, HttpServletRequest request) throws RestException{
        log.info("GiftishowAlphaPointController pointUsePartCancel svo : " + pointUsePartCancelParam);

        checkValidation(bindingResult);

        RestResponse<GiftiShowPointRVO> restResponse    = new RestResponse<>();

        // 대표고객아이디 조회
        String dlgCstId = customerService.searchDlgCstIdByCstId(pointUsePartCancelParam.getUser_id());
        pointUsePartCancelParam.setUser_id(dlgCstId);

        // 알파포인트 포인트 차감 취소 신청 프로세스
        restResponse = giftishowAlphaPointService.pointUsePartCancel(pointUsePartCancelParam);

        if(restResponse != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
        }else{
            restResponse = new RestResponse<>();
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }

        return restResponse;
    }

    @ApiOperation(value = "신용카드 관리 ID 정보 조회", notes = "알파포인트 충전 시 신용카드 관리 ID 정보 조회 합니다.", response = Map.class)
    @RequestMapping(value = "/getCardCdInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "요청성공", response = Map.class)
    })
    @ResponseBody
    public RestResponse<MypageOrderRVO> getCardCdInfo(@Valid @RequestBody String cstId, BindingResult bindingResult, HttpServletRequest request) throws RestException{
        log.info("GiftishowAlphaPointController getCardCdInfo cstId : " + cstId);

        checkValidation(bindingResult);

        RestResponse<MypageOrderRVO> restResponse    = new RestResponse<>();

        MypageOrderRVO rvo = giftishowAlphaPointService.getCardCdInfo();

        if(!rvo.getCardCodeList().isEmpty()) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvo);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }

        return restResponse;
    }

    @ApiOperation(value = "전시공통정보관리 maxPoint 조회", notes = "전시공통정보관리 maxPoint 조회를 합니다.", response = Map.class)
    @RequestMapping(value = "/getMaxPoint", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "요청성공", response = Map.class)
    })
    @ResponseBody
    public RestResponse<Map<String, Object>> getMaxPoint() throws RestException{
        RestResponse<Map<String, Object>> restResponse    = new RestResponse<>();
        Map<String, Object> map = new HashMap<String, Object>();

        int maxPoint = giftishowAlphaPointService.getMaxPoint();

        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");

        map.put("maxPoint", maxPoint);

        restResponse.setData(map);

        return restResponse;
    }
}
