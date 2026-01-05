package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.GiftiShowGiftBoxService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.*;
import com.kth.nkshop.emtc.domain.ord.basket.BasketConditionSetRVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponCancelSVO;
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

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * [class 설명] 
 *
 * @author chanheejung
 * @since 2025. 05. 27.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025. 05. 27.    chanheejung        최초작성
 *      </pre>
 */
@Slf4j
@RestController
@RequestMapping(value = "/api/giftbox")
@Api(value = "/api/giftbox", description = "기프티쇼선물함")
public class GiftiShowGiftBoxController extends DefaultAPIController {

    @Autowired
    private GiftiShowGiftBoxService giftiShowGiftBoxService;



	@ApiOperation(value = "구매내역 및 선물 받은 내역 리스트", notes = "0401.구매내역 및 선물 받은 내역 리스트를 조회합니다.", response = MyCouponVO.class)
    @RequestMapping(value = "/getCoupons", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "구매내역 및 선물 받은 내역 리스트", responseContainer = "List", response = MyCouponVO.class)
    })
    @ResponseBody
    public RestResponse<List<MyCouponVO>> getCoupons(@Valid @RequestBody GiftiShowMBSCouponsSVO svo, BindingResult bindingResult) throws RestException{
		log.info("giftiShowMBSCouponsSVO: " + svo);

        checkValidation(bindingResult);

        RestResponse<List<MyCouponVO>> restResponse    = new RestResponse<>();
        List<MyCouponVO> res =  giftiShowGiftBoxService.getCoupons(svo);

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



    @ApiOperation(value = "기프티쇼 매체연동 수신자 교환가능 핀 정보 조회", notes = "0410.기프티쇼 매체연동 수신자 교환가능 핀 정보를 조회합니다.", response = MyCouponVO.class)
    @RequestMapping(value = "/getReceiverExchposblInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼 매체연동 수신자 교환가능 핀 정보 조회", responseContainer = "List", response = MyCouponVO.class)
    })
    @ResponseBody
    public RestResponse<List<MyCouponVO>> getReceiverExchposblInfo(@Valid @RequestBody GiftiShowMBSReceiverExchposblInfoSVO svo, BindingResult bindingResult) throws RestException{
        log.info("GiftiShowMBSReceiverExchposblInfoSVO: " + svo);

        checkValidation(bindingResult);

        RestResponse<List<MyCouponVO>> restResponse    = new RestResponse<>();

        List<MyCouponVO> res = null;

        if ("Y".equals(svo.getIsBarcodeYn())) {
            res = giftiShowGiftBoxService.getReceiverExchposblInfoBarcode(svo); // 바텀바 > 바코드(바로사용 기프티쇼)
        } else {
            res =  giftiShowGiftBoxService.getReceiverExchposblInfo(svo); // 기프티쇼 선물함
        }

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



    @ApiOperation(value = "기프티쇼 매체연동 단일 쿠폰 상세 정보", notes = "기프티쇼 매체연동 단일 쿠폰 상세 정보를 조회합니다.", response = MyCouponVO.class)
    @RequestMapping(value = "/getCouponDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼 매체연동 단일 쿠폰 상세 정보", response = MyCouponVO.class)
    })
    @ResponseBody
    public RestResponse<?> getCouponDetail(@Valid @RequestBody ApiDto apiDto, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);

        RestResponse<MyCouponVO> restResponse    = new RestResponse<>();
        MyCouponVO res =  giftiShowGiftBoxService.getCouponDetail(apiDto);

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



    @ApiOperation(value = "기프티쇼 매체연동 단일 쿠폰 상세 정보", notes = "0451.기프티쇼 매체연동 단일 쿠폰 상세 정보를 조회합니다.", response = MyCouponVO.class)
    @RequestMapping(value = "/getCouponInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼 매체연동 단일 쿠폰 상세 정보", response = MyCouponVO.class)
    })
    @ResponseBody
    public RestResponse<MyCouponVO> getCouponInfo(@Valid @RequestBody GiftiShowMBSCouponSVO svo, BindingResult bindingResult) throws RestException{
        log.info("GiftiShowMBSReceiverExchposblInfoSVO: " + svo);

        checkValidation(bindingResult);

        RestResponse<MyCouponVO> restResponse    = new RestResponse<>();
        MyCouponVO res =  giftiShowGiftBoxService.getCouponInfo(svo);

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



    @ApiOperation(value = "기프티쇼 쿠폰 자동 기간연장 API", notes = "MMS 발송한 쿠폰의 유효기간을 연장할때 사용하는 API (기간만료 전 사용가능)", response = GiftiShowApiResponse.class)
    @RequestMapping(value = "/extendCoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼 매체연동 단일 쿠폰 상세 정보", response = GiftiShowApiResponse.class)
    })
    @ResponseBody
    public RestResponse<GiftiShowApiResponse> extendCoupon(@Valid @RequestBody ApiDto apiDto, BindingResult bindingResult) throws RestException{
        log.info("ApiDto: " + apiDto);

        checkValidation(bindingResult);

        RestResponse<GiftiShowApiResponse> restResponse    = new RestResponse<>();
        GiftiShowApiResponse res =  giftiShowGiftBoxService.extendCoupon(apiDto);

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



    @ApiOperation(value = "기프티쇼 쿠폰 재전송", notes = "기프티쇼 쿠폰을 재전송 합니다.", response = GiftiShowMBSResponseRVO.class)
    @RequestMapping(value = "/resendCoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼 쿠폰을 재전송 합니다.", response = GiftiShowMBSResponseRVO.class)
    })
    @ResponseBody
    public RestResponse<GiftiShowMBSResponseRVO> resendCoupon(@Valid @RequestBody GiftiShowMBSResendSVO svo, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);

        RestResponse<GiftiShowMBSResponseRVO> restResponse    = new RestResponse<>();
        GiftiShowMBSResponseRVO res =  giftiShowGiftBoxService.resendCoupon(svo);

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



    /**
     * 기프티쇼 단일 상품 정보 (0101)
     * @param svo
     * @return RestResponse<GiftiShowMBSGoodsRVO>
     * @throws RestException
     */
    @ApiOperation(value = "단일 상품 정보", notes = "0101.단일 상품 정보를 조회 합니다.", response = GiftiShowMBSGoodsRVO.class)
    @RequestMapping(value = "/goods", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "단일 상품 정보 조회", response = GiftiShowMBSGoodsRVO.class)
    })
    @ResponseBody
    public RestResponse<GiftiShowMBSGoodsRVO> goods(@Valid @RequestBody GiftiShowMBSGoodsSVO svo, BindingResult bindingResult) throws RestException{
        log.info("svo: " + svo);

        checkValidation(bindingResult);

        RestResponse<GiftiShowMBSGoodsRVO> restResponse    = new RestResponse<>();
        GiftiShowMBSGoodsRVO res =  giftiShowGiftBoxService.goods(svo);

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



    /**
     * 기프티쇼 환불 제외 대상 목록
     * @return RestResponse<List>
     * @throws RestException
     */
    @ApiOperation(value = "기프티쇼 환불 제외 대상 목록", notes = "기프티쇼 환불 제외 대상 목록을 조회 합니다.", response = String.class)
    @RequestMapping(value = "/noRefundBrandCodeList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼 환불 제외 대상 목록", response = String.class)
    })
    @ResponseBody
    public RestResponse<List<String>> noRefundBrandCodeList() throws RestException{
        RestResponse<List<String>> restResponse    = new RestResponse<>();
        List<String> res =  giftiShowGiftBoxService.noRefundBrandCodeList();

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



    /**
     * 기프티쇼 선물함 환불신청(포인트 환불)
     * @return RestResponse<Map<String, Object>>
     * @throws RestException
     */
    @ApiOperation(value = "기프티쇼 선물함 포인트 환불신청", notes = "포인트 환불신청을 합니다.")
    @RequestMapping(value = "/pointRefund", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼 선물함 포인트 환불신청")
    })
    @ResponseBody
    public RestResponse<Map<String, Object>> pointRefund(@Valid @RequestBody GiftiShowRefundSVO svo) throws RestException{
        RestResponse<Map<String, Object>> restResponse    = new RestResponse<>();
        Map<String, Object> res = giftiShowGiftBoxService.pointRefund(svo);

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



    /**
     * 기프티쇼 선물함 환불신청(계좌입금 환불)
     * @return RestResponse<Map<String, Object>>
     * @throws RestException
     */
    @ApiOperation(value = "기프티쇼 선물함 계좌입금 환불신청", notes = "계좌입금 환불신청을 합니다.")
    @RequestMapping(value = "/acnRefund", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼 선물함 계좌입금 환불신청")
    })
    @ResponseBody
    public RestResponse<Map<String, Object>> acnRefund(@Valid @RequestBody GiftiShowRefundSVO svo) throws RestException{
        RestResponse<Map<String, Object>> restResponse    = new RestResponse<>();
        Map<String, Object> res = giftiShowGiftBoxService.acnRefund(svo);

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



    @ApiOperation(value = "수신거절 리스트 조회", notes = "수신거절 리스트 조회", response = MyCouponVO.class)
    @RequestMapping(value = "/getCouponRefuseReceiveList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "수신거절 리스트 조회", responseContainer = "List", response = MyCouponVO.class)
    })
    @ResponseBody
    public RestResponse<List<MyCouponVO>> getCouponRefuseReceiveList(@Valid @RequestBody ApiDto apiDto, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);

        RestResponse<List<MyCouponVO>> restResponse    = new RestResponse<>();
        List<MyCouponVO> res =  giftiShowGiftBoxService.getCouponRefuseReceiveList(apiDto);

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



    @ApiOperation(value = "수신거절 API", notes = "수신거절 API", response = MyCouponVO.class)
    @RequestMapping(value = "/recvRefuse", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "수신거절 API", responseContainer = "List", response = GiftiShowApiResult.class)
    })
    @ResponseBody
    public RestResponse<RecvRefuseRVO> recvRefuse(@Valid @RequestBody RecvRefuseListSVO recvRefuseListSVO, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);

        RestResponse<RecvRefuseRVO> restResponse    = new RestResponse<>();
        List<RecvRefuseRVO> res =  giftiShowGiftBoxService.recvRefuse(recvRefuseListSVO);

        if(res != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setDataList(res);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        return restResponse;
    }



    /**
     * 기프티쇼 환불잔액 조회
     * @return RestResponse<Map<String, Object>>
     * @throws RestException
     */
    @ApiOperation(value = "기프티쇼 환불잔액 조회", notes = "기프티쇼 환불잔액을 조회 합니다.")
    @RequestMapping(value = "/getRefundBalance", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼 환불잔액 조회")
    })
    @ResponseBody
    public RestResponse<Map<String, Object>> getRefundBalance(@Valid @RequestBody GiftiShowRefundSVO svo) throws RestException{
        RestResponse<Map<String, Object>> restResponse    = new RestResponse<>();
        Map<String, Object> res = giftiShowGiftBoxService.getRefundBalance(svo);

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



    /**
     * 기프티쇼 기간만료 환불 가능 채널(매체)코드
     * @return RestResponse<List>
     * @throws RestException
     */
    @ApiOperation(value = "기프티쇼 환불 제외 대상 목록", notes = "기프티쇼 환불 제외 대상 목록을 조회 합니다.", response = String.class)
    @RequestMapping(value = "/refundChanl", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼 환불 제외 대상 목록", response = String.class)
    })
    @ResponseBody
    public RestResponse<List<String>> refundChanl() throws RestException{
        RestResponse<List<String>> restResponse    = new RestResponse<>();
        List<String> res =  giftiShowGiftBoxService.refundChanl();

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

    @ApiOperation(value = "상품권 상태확인 API", notes = "상품권 취소 전 단계, 상품권 상태를 확인 한 후에 취소가 가능할 경우 취소API를 이용한다", response = MyCouponVO.class)
    @RequestMapping(value = "/apiCouponStatus", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "상품권 취소 전 단계, 상품권 상태를 확인 한 후에 취소가 가능할 경우 취소API를 이용한다", response = ApiCouponStatusResponse.class)
    })
    @ResponseBody
    public RestResponse<ApiCouponStatusResponse> apiCouponStatus(@Valid @RequestBody EcouponCancelSVO ecouponCancelSVO, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);

        RestResponse<ApiCouponStatusResponse> restResponse    = new RestResponse<>();
        ApiCouponStatusResponse apiCouponStatusResponse = null;

        apiCouponStatusResponse =  giftiShowGiftBoxService.apiCouponStatus(ecouponCancelSVO);

        if(apiCouponStatusResponse != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(apiCouponStatusResponse);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        return restResponse;
    }
}
