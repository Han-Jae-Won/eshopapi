/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emc.cstord.web.controller.api;

import com.kth.nkshop.emc.cstord.web.service.SnsAuthService;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.CustomAuthenticationException;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.cstord.web.service.AuthService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.AuthRVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import com.kth.nkshop.emc.common.util.JwtUtil;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * [class 설명]
 *
 * @author mslee
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2020.04.22    mslee        최초작성
 *      </pre>
 * @since 2020.04.22
 */
@RestController("CstAuthAPIController")
@RequestMapping(value = "/web/api/authentication")
@Api(value = "/web/api/authentication", description = "인증")
@ApiResponses({
        @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class)
})
public class AuthAPIController extends DefaultAPIController {
    private static final Logger LOG = LoggerFactory.getLogger(AuthAPIController.class);
    
    @Autowired
    private MessageSource messageSource;
    
    @Autowired
    private AuthService authService;

    @Autowired
    private SnsAuthService snsAuthService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * @param nkat
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "인증 요청", notes = "토큰을 제출하여 인증을 요청합니다")
    @RequestMapping(value = "/authenticate", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
    @ResponseBody
    public RestResponse<AuthRVO> authenticate(@RequestParam(value="nkat", required=true) String nkat,
            @RequestParam(value="nkrt", required=true) String nkrt,
            @RequestParam(value="autoLogin", required=true) String autoLogin) throws RestException {
        AuthRVO authRVO = null;
        RestResponse<AuthRVO> restResponse = new RestResponse<AuthRVO>();
        
        try {
            authRVO = authService.authenticate(nkat, nkrt, autoLogin);
            
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(authRVO);
            
            // 정상적인 인증 처리 후 로그인 이력을 추가함 , 세션에 고객 아이디는 없음
            if(authRVO!= null && authRVO.getNkat() != null && authRVO.getNkat() != "") {
                
                String cst_id = jwtUtil.getUserId(authRVO.getNkat());
                LOG.info(">>>>> in authenticate getUserId : nkat > cst_id ({})" ,  cst_id);
                
                /* KSHOPSR-11222 앱 재구동시 로그인상태인 경우 이력 DB 저장 (/dsp-web/api/app/init/intro로 이력적재 이동) */
                /*if(StringUtil.isNotEmpty(cst_id)) {
                    userInfoService.insertCustomerLoginHistory(cst_id);
                }*/
                
            }
            
        } catch (CustomAuthenticationException e) {
            restResponse.setResultCode(HttpStatus.FORBIDDEN.toString());
            restResponse.setResultMessage("인증 실패했습니다.");
            
        } catch (Exception e) {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("오류가 발생했습니다.");
        }
        
        return restResponse;
    }
    
    /**
     * @param cstId
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "토큰 발급", notes = "테스트 토큰을 발급합니다", response = AuthRVO.class, produces = MediaType.APPLICATION_JSON_VALUE)
    @RequestMapping(value = "/getToken", method = RequestMethod.GET)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
    @ResponseBody
    public RestResponse<String> getToken(@RequestParam(value="cstId", required=true) String cstId,
            @RequestParam(value="cstNm", required=true) String cstNm,
            @RequestParam(value="webMmrId", required=true) String webMmrId,
            @RequestParam(value="exprireTime", required=true) Integer expireTime) throws RestException {
        
        String token = authService.getToken(cstId, cstNm, webMmrId, expireTime * 1000);
        return new RestResponse<String>(token, HttpStatus.OK, messageSource);
    }

    /**
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "자동로그인 토큰 발급", notes = "자동로그인 체크 시 토큰을 재발행합니다.", response = AuthRVO.class, produces = MediaType.APPLICATION_JSON_VALUE)
    @RequestMapping(value = "/getAutoToken", method = RequestMethod.GET)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
    @ResponseBody
    public RestResponse<Void> getAutoToken(HttpServletRequest request, HttpServletResponse response) throws RestException {

        authService.getAutoToken(request, response);
        return new RestResponse<Void>(HttpStatus.OK, messageSource);
    }

    /**
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "생체인증 토큰 발급", notes = "생체인증 토큰을 발급합니다", response = AuthRVO.class, produces = MediaType.APPLICATION_JSON_VALUE)
    @RequestMapping(value = "/getBiometricAuthToken", method = RequestMethod.GET)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
    @ResponseBody
    public RestResponse<String> getBiometricAuthToken(HttpServletRequest request, HttpServletResponse response) throws RestException {

        String token = authService.getBiometricAuthToken(request, response);
        return new RestResponse<String>(token, HttpStatus.OK, messageSource);
    }

    /**
     * @param svo
     * @return
     */
    @ApiOperation(value = "인증 요청", notes = "토큰을 제출하여 인증을 요청합니다")
    @RequestMapping(value = "/authenticateBiometric", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
    @ResponseBody
    public RestResponse<AuthRVO> authenticateBiometric(@RequestBody AuthRVO svo, HttpServletRequest request, HttpServletResponse response) {
        AuthRVO authRVO = null;
        RestResponse<AuthRVO> restResponse = new RestResponse<AuthRVO>();

        if(svo == null || svo.getNkbt() == null) {
            restResponse.setResultCode(HttpStatus.FORBIDDEN.toString());
            restResponse.setResultMessage("인증 토큰이 누락되었습니다.");
        } else {
            try {
                authRVO = authService.authenticateBiometric(svo.getNkbt(), request, response);

                CustomerSnsLinkRVO rvo = new CustomerSnsLinkRVO();

                rvo.setCstId(jwtUtil.getUserId(svo.getNkbt()));
                rvo.setSnsTpCd(jwtUtil.getSnsTpCd(svo.getNkbt()));
                rvo.setBioLoginYn(true);

                snsAuthService.createLoginInfo(response, rvo);

                snsAuthService.modifySwitchMembers();

                restResponse.setResultCode(HttpStatus.OK.toString());
                restResponse.setResultMessage("정상적으로 처리되었습니다.");
                restResponse.setData(authRVO);

            } catch (CustomAuthenticationException e) {
                restResponse.setResultCode(HttpStatus.FORBIDDEN.toString());
                restResponse.setResultMessage("인증 실패했습니다.");

            } catch (Exception e) {
                restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
                restResponse.setResultMessage("오류가 발생했습니다.");
            }
        }

        return restResponse;
    }
}
