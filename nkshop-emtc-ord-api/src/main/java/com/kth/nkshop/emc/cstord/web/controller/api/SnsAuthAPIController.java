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

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.kth.nkshop.emc.common.exception.ErrorResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.cstord.web.service.EmailService;
import com.kth.nkshop.emc.cstord.web.service.SnsAuthService;
import com.kth.nkshop.emtc.domain.appCard.AppCardBaseSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardCustomerRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLogoutSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerJoinSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdInfoYnSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdSVO;

import static com.kth.nkshop.emc.common.util.StringUtil.isEmpty;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.02.08    yhmoon76        최초작성
 *      </pre>
 * @since 2019.02.08
 */
@RestController("CstSnsAuthAPIController")
@RequestMapping(value = "/web/api/sns")
@Api(value = "/web/api/sns", description = "sns")
@ApiResponses({
        @ApiResponse(code = 500, message = "서버에러", response = ErrorResponse.class)
})
public class SnsAuthAPIController extends DefaultAPIController {

    @Autowired
    private SnsAuthService snsAuthService;

    @Autowired
    private MessageSource messageSource;
    
    @Autowired
    private EmailService emailService;

    @ApiOperation(value = "SNS 로그아웃", notes = "SNS 로그아웃.", response = RestResponse.class)
    @RequestMapping(value = "/auth/socialLogout")
    @ApiResponses({
            @ApiResponse(code = 200, message = "SNS 로그아웃", response = RestResponse.class)
    })
    @ResponseBody
    public RestResponse<?> socialLogout(@Valid @RequestBody SocialLogoutSVO svo, BindingResult bindingResult) throws RestException {
    	// KSHOPSR-7674 [보안성검토] 이전 패스워드 재사용 - 파라미터 고객ID가 아닌 세션의 고객ID사용으로 변경
    	svo.setCstId(SessionUtil.getCstId());
    	
        /* 개인정보 수집 출처 안내 메일 전송 - 연결 해제 시는 메일 보내지 않는 다고 함
    	CustomerJoinSVO customerJoinSVO = new CustomerJoinSVO();
    	customerJoinSVO.setCustId(SessionUtil.getCstId());
    	customerJoinSVO.setSnsTpCd(svo.getSnsTpCd());
    	emailService.sendPersnlInfoCllctNoty(customerJoinSVO);
         */
        return snsAuthService.socialLogout(svo);
    }

    /**
     * 통합회원이 있을 경우, SNS 계정을 병합한다.
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "통합회원이 있을 경우, SNS 계정을 병합", notes = "통합회원이 있을 경우, SNS 계정을 병합한다.", response = RestResponse.class)
    @RequestMapping(value = "/mergeSocialLoginInfo")
    @ApiResponses({
            @ApiResponse(code = 200, message = "SNS 계정정보  Merge", response = RestResponse.class)
    })
    @ResponseBody
    public SocialLoginRVO noAuthMergeSocialLoginInfo(@Valid @RequestBody SocialLoginSVO svo, BindingResult bindingResult) throws RestException {

        SocialLoginRVO		rvo		= new SocialLoginRVO();

        if(isEmpty(SessionUtil.getCstId()) && isEmpty(SessionUtil.getDlgCstId())) {
            throw new RestException("대표고객 ID를 찾지 못했습니다.");
        }

        String sessionCstId = isEmpty(SessionUtil.getCstId()) ? SessionUtil.getDlgCstId() : SessionUtil.getCstId();

        if (sessionCstId.equals(svo.getCstId())) {

            rvo = snsAuthService.mergeSocialLoginInfo(svo);

            if(rvo != null && rvo.getSendMailYn()) {

                /* 개인정보 수집 출처 안내 메일 전송 */
                CustomerJoinSVO customerJoinSVO = new CustomerJoinSVO();
                customerJoinSVO.setCustId(rvo.getCstId());
                customerJoinSVO.setSnsTpCd(svo.getSnsTpCd());
                customerJoinSVO.setCustEmail(rvo.getEmail());
                emailService.sendPersnlInfoCllctNoty(customerJoinSVO);
            }
            return rvo;
        } else {
            throw new RestException("회원 정보가 일치하지 않습니다.");
        }
    }

    @ApiOperation(value = "SNS 계정정보 Merge.", notes = "SNS 계정정보  Merge.", response = RestResponse.class)
    @RequestMapping(value = "/auth/mergeSocialLoginInfo")
    @ApiResponses({
            @ApiResponse(code = 200, message = "SNS 계정정보  Merge", response = RestResponse.class)
    })
    @ResponseBody
    public SocialLoginRVO mergeSocialLoginInfo(@Valid @RequestBody SocialLoginSVO svo, BindingResult bindingResult) throws RestException {

    	SocialLoginRVO		rvo		= new SocialLoginRVO();
    	
    	if (SessionUtil.getCstId().equals(svo.getCstId())) {
    	    
    	    rvo = snsAuthService.mergeSocialLoginInfo(svo);
    	    
    	    if(rvo != null && rvo.getSendMailYn()) {
    	        
    	        /* 개인정보 수집 출처 안내 메일 전송 */
    	        CustomerJoinSVO customerJoinSVO = new CustomerJoinSVO();
                customerJoinSVO.setCustId(SessionUtil.getCstId());
                customerJoinSVO.setSnsTpCd(svo.getSnsTpCd());
                customerJoinSVO.setCustEmail(rvo.getEmail());
                emailService.sendPersnlInfoCllctNoty(customerJoinSVO);
    	    }
    	    return rvo;
    	    // return snsAuthService.mergeSocialLoginInfo(svo);
    	} else {
    		return rvo;
    	}
    }

    @ApiOperation(value = "SNS 2차 비밀번호 정보안내 여부 .", notes = "SNS 2차 비밀번호 정보안내 여부 설정한다.", response = RestResponse.class)
    @RequestMapping(value = "/auth/setSnsSecPwdInfoYn")
    @ApiResponses({
            @ApiResponse(code = 200, message = "SNS 2차 비밀번호 정보안내 여부 설정한다.", response = RestResponse.class)
    })
    @ResponseBody
    public RestResponse<?> setSnsSecPwdInfoYn(@Valid @RequestBody SnsSecPwdInfoYnSVO svo, BindingResult bindingResult) throws RestException {
    	
    	return snsAuthService.setSnsSecPwdInfoYn(svo);
    }

    @ApiOperation(value = "SNS 2차 비밀번호 설정.", notes = "SNS 2차 비밀번호 설정/해제 한다.", response = RestResponse.class)
    @RequestMapping(value = "/setSnsSecPwd")
    @ApiResponses({
            @ApiResponse(code = 200, message = "SNS 2차 비밀번호 설정/해제 한다.", response = RestResponse.class)
    })
    @ResponseBody
    public RestResponse<?> setSnsSecPwd(@Valid @RequestBody SnsSecPwdSVO svo, HttpServletResponse res, BindingResult bindingResult) throws RestException {
        svo.setEmYn(SessionUtil.getEmYn());
        
    	return snsAuthService.setSnsSecPwd(res, svo);
    }

    @ApiOperation(value = "SNS 2차 비밀번호 검증", notes = "SNS 2차  패스워가 일치하는지 확인합니다.")
    @RequestMapping(value = "/verifySnsSecPwd")
    @ApiResponses({
            @ApiResponse(code = 200, message = "SNS 2차 비밀번호 검증")
    })
    @ResponseBody
    public RestResponse<Integer> verifySnsSecPwd(@Valid @RequestBody SnsSecPwdSVO svo, HttpServletResponse res, BindingResult bindingResult) throws RestException {
    	
    	return snsAuthService.verifySnsSecPwd(res, svo);
    }

    @ApiOperation(value = "SNS 2차 비밀번호 정보 가져온다.", notes = "SNS 2차 비밀번호 정보 가져온다.", response = RestResponse.class)
    @RequestMapping(value = "/auth/getSnsSecPwdInfo/{cstId}")
    @ApiResponses({
            @ApiResponse(code = 200, message = "SNS 2차 비밀번호 정보 가져온다.", response = RestResponse.class)
    })
    @ResponseBody
    public SnsSecPwdRVO getSnsSecPwdInfo(@PathVariable(value="cstId") String cstId) throws RestException {
    	
    	return snsAuthService.getSnsSecPwdInfo(cstId);
    }

    @ApiOperation(value = "인증 거래번호 발급 요청", notes = "인증 거래번호 발급 요청", response = RestResponse.class)
    @RequestMapping(value = "/reqTransNo")
    @ApiResponses({
            @ApiResponse(code = 200, message = "인증 거래번호 발급 요청", response = RestResponse.class)
    })
    @ResponseBody
    public AppCardCustomerRVO reqTransNo(@Valid @RequestBody AppCardBaseSVO svo, HttpServletResponse res, BindingResult bindingResult) throws RestException {
        return snsAuthService.reqTransNo(svo);
    }

    @ApiOperation(value = "인증 결과 조회", notes = "인증 결과 조회", response = RestResponse.class)
    @RequestMapping(value = "/reqAuthData")
    @ApiResponses({
            @ApiResponse(code = 200, message = "인증 결과 조회", response = RestResponse.class)
    })
    @ResponseBody
    public AppCardCustomerRVO reqAuthData(@Valid @RequestBody AppCardBaseSVO svo, HttpServletResponse res, BindingResult bindingResult) throws RestException {
        return snsAuthService.reqAuthData(svo);
    }

    @ApiOperation(value = "로그인, 회원가입 , 토큰 인증 결과 통보", notes = "로그인, 회원가입 , 토큰 인증 결과 통보", response = RestResponse.class)
    @RequestMapping(value = "/authPass")
    @ApiResponses({
            @ApiResponse(code = 200, message = "로그인, 회원가입 , 토큰 인증 결과 통보", response = RestResponse.class)
    })
    @ResponseBody
    public AppCardCustomerRVO authPass(@Valid @RequestBody AppCardBaseSVO svo, HttpServletResponse res, BindingResult bindingResult) throws RestException {
        return snsAuthService.authPass(svo);
    }

    @ApiOperation(value = "토큰 인증 요청", notes = "토큰 인증 요청", response = RestResponse.class)
    @RequestMapping(value = "/reqAuthTokenData")
    @ApiResponses({
            @ApiResponse(code = 200, message = "토큰 인증 요청", response = RestResponse.class)
    })
    @ResponseBody
    public AppCardCustomerRVO reqAuthTokenData(@Valid @RequestBody AppCardBaseSVO svo, HttpServletResponse res, BindingResult bindingResult) throws RestException {
        return snsAuthService.reqAuthTokenData(svo);
    }

    @ApiOperation(value = "인증토큰 상태 확인", notes = "인증토큰 상태 확인 요청", response = RestResponse.class)
    @RequestMapping(value = "/reqAuthTokenCheck")
    @ApiResponses({
            @ApiResponse(code = 200, message = "토큰 인증 요청", response = RestResponse.class)
    })
    @ResponseBody
    public Boolean reqAuthTokenCheck(@Valid @RequestBody AppCardBaseSVO svo, BindingResult bindingResult) throws RestException {
        return snsAuthService.reqAuthTokenCheck(svo);
    }
    
}
