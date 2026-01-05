package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.GiftiShowBalanceVoucherService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowBalanceVoucherRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowBalanceVoucherSVO;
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
import java.util.Objects;

@Slf4j
@RestController
@RequestMapping(value = "/api/giftishow/balancevoucher")
@Api(value = "/api/giftishow/balancevoucher", description = "기프티쇼 잔액형 상품권")
public class GiftiShowBalanceVoucherController extends DefaultAPIController {

    @Autowired
    private GiftiShowBalanceVoucherService giftiShowBalanceVoucherService;

    @ApiOperation(value = "핀 상세조회, 잔액형 상품권 사용 내역 리스트 및 현재 잔액 조회", notes = "핀 상세 조회, (0311, 0312).잔액형 상품권 사용 내역 리스트 및 현재 잔액을 조회합니다.", response = GiftiShowBalanceVoucherRVO.class)
    @RequestMapping(value = "/history" ,method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼 매체연동 잔액형 상품권 사용 내역 리스트 및 현재 잔액 정보", response = GiftiShowBalanceVoucherRVO.class)
    })
    @ResponseBody
    public RestResponse<GiftiShowBalanceVoucherRVO> getBalanceVoucherHistoryList(@Valid @RequestBody GiftiShowBalanceVoucherSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        RestResponse<GiftiShowBalanceVoucherRVO> restResponse = new RestResponse<>();
        GiftiShowBalanceVoucherRVO response = giftiShowBalanceVoucherService.getCurrentBalanceAndHistory(svo);
        log.info("GiftiShowBalanceVoucherRVO 값 : {}", response.toString());

        String errorCode = response.getErrorCode();

        boolean isApiSuccess = Objects.equals(errorCode, "0000");

        if (isApiSuccess) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
        } else {
            // 공통 에러 메시지
            restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
            restResponse.setResultMessage("기프티쇼 쿠폰 번호를 정확히 입력해주세요");
        }
        restResponse.setData(response);

        return restResponse;
    }
}
