package com.kth.nkshop.emc.cstord.web.controller.api;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.KCBService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.KCBOtpCheckRVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBOtpCheckSVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBRVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBSmsSendRVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBSmsSendSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerUseLmtRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerUseLmtSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * KCB 인증 GW 호출 컨트롤러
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
@RestController("KCBWebAPIController")
@RequestMapping(value = "/web/api/kcb")
@Api(value = "/web/api/kcb", description = "KCB본인인증API")
public class KCBAPIController extends DefaultAPIController {

    @Autowired
    private KCBService kcbService;

    @Autowired
    private CustomerService customerService;

    @Value("${sms.hash.key}")
    private String smsHashKey;

    @Value("${giftishow.sms.hash.key}")
    private String giftiShowSmsHashKey;

    /**
     * KCB 본인인증 > SMS 발송
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "KCB SMS 발송", notes = "KCB 본인인증 용 SMS을 발송합니다. ", response = KCBRVO.class)
    @RequestMapping(value = "/smsSend", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public RestResponse<KCBSmsSendRVO> smsSend(@RequestBody KCBSmsSendSVO svo, HttpServletRequest request) throws RestException {
        RestResponse<KCBSmsSendRVO> res = new RestResponse<>();
        CustomerUseLmtSVO lmtSvo = new CustomerUseLmtSVO();
        String clientIp = DeviceUtil.getClntIp(request);
        lmtSvo.setUseLmtId(clientIp);
        lmtSvo.setUseLmtTpCd("05");
        // 인증문자 서비스 해시값 구분 ( 기프티쇼/알파쇼핑 )
        if ("Y".equals(svo.getIsGiftiShowApp())) {
            svo.setAppHashStr(giftiShowSmsHashKey);
        } else {
            svo.setAppHashStr(smsHashKey);
        }
        // SMS 발송 제한 검사
        CustomerUseLmtRVO rvo = customerService.searchCustomerUseLmt(lmtSvo);

        if("0".equals(rvo.getUseLmtYn())) {
            res = kcbService.smsSend(svo);
        } else {
            res.setResultCode(HttpStatus.BAD_REQUEST.toString());
            res.setResultMessage(rvo.getMessage());
        }

        return res;
    }

    /**
     * KCB 본인인증 > 인증번호 검증
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "KCB 인증번호 검증", notes = "KCB 인증번호를 검증합니다. ", response = KCBRVO.class)
    @RequestMapping(value = "/otpCheck", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public RestResponse<KCBOtpCheckRVO> otpCheck(@RequestBody KCBOtpCheckSVO svo) throws RestException {
        return kcbService.otpCheck(svo);
    }
}
