package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.KCBAuthService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.KCBOtpCheckRVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBOtpCheckSVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBRVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBSmsSendRVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBSmsSendSVO;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * KCB GW 호출 컨트롤러
 *
 * @author jungmo
 * @version 1.0
 * @see <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 6. 14.        jungmo      최초 생성
 * </pre>
 * @since 25. 6. 14.
 */
@RestController
@RequestMapping(value = "/api/kcb")
public class KCBAuthController extends DefaultAPIController {

    @Autowired
    private KCBAuthService kcbAuthService;

    @ApiOperation(value = "KCB 인증번호 발송", notes = "KCB 인증번호를 발송 합니다.", response = KCBRVO.class)
    @RequestMapping(value = "/smsSend", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "SMS 발송 결과", response = KCBRVO.class) })
    @ResponseBody
    public RestResponse<KCBSmsSendRVO> smsSend(@Valid @RequestBody KCBSmsSendSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        try {
            return kcbAuthService.smsSend(svo);
        }
        catch (Exception e) {
            throw new RestException("500", "오류가 발생했습니다.");
        }
    }

    @ApiOperation(value = "KCB 인증번호 검증", notes = "KCB 인증번호를 검증 합니다.", response = KCBRVO.class)
    @RequestMapping(value = "/otpCheck", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "인증번호 검증 결과", response = KCBRVO.class) })
    @ResponseBody
    public RestResponse<KCBOtpCheckRVO> otpCheck(@Valid @RequestBody KCBOtpCheckSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        try {
            return kcbAuthService.otpCheck(svo);
        }
        catch (Exception e) {
            throw new RestException("500", "오류가 발생했습니다.");
        }
    }
}
