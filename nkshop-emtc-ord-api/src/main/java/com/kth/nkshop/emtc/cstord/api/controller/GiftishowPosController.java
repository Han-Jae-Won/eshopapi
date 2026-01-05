package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.GiftishowPosService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPOSBalanceCheckerRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPOSBalanceCheckerSVO;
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

/**
 * [class 설명] 
 *
 * @author taeyong
 * @since 2025. 06. 24.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025. 06. 24.    taeyong        최초작성
 *      </pre>
 */
@Slf4j
@RestController
@RequestMapping(value = "/api/giftishowpos")
@Api(value = "/api/giftishowpos", description = "기프티쇼 POS")
public class GiftishowPosController extends DefaultAPIController {

    @Autowired
    private GiftishowPosService giftishowPosService;

	@ApiOperation(value = "0459.금액권잔액확인", notes = "0459.금액권잔액을 조회 합니다.", response = GiftiShowPOSBalanceCheckerRVO.class)
    @RequestMapping(value = "/blanceChecker", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "요청성공", response = GiftiShowPOSBalanceCheckerRVO.class)
    })
    @ResponseBody
    public RestResponse<GiftiShowPOSBalanceCheckerRVO> blanceChecker(@Valid @RequestBody GiftiShowPOSBalanceCheckerSVO svo, BindingResult bindingResult) throws RestException{
		log.info("GiftishowPosController blanceChecker svo : " + svo);

        checkValidation(bindingResult);

        RestResponse<GiftiShowPOSBalanceCheckerRVO> restResponse    = new RestResponse<>();

        GiftiShowPOSBalanceCheckerRVO res = giftishowPosService.getGiftishowposBlanceChecker(svo);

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
}
