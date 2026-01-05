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

package com.kth.nkshop.emtc.cstord.api.controller;

import java.util.List;

import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.service.CustomerService;
import com.kth.nkshop.emtc.cstord.api.service.SnsAuthService;
import com.kth.nkshop.emtc.domain.appCard.AppCardAddrRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardAddrSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardBaseSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardCustomerRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdInfoYnSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginAppSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLogoutSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerPwdErrSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명]
 *
 * @author JoHyunChul
 * @since 2019. 1. 8.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 8.    JoHyunChul        최초작성
 *      </pre>
 */

@RestController
@RequestMapping("/api/snsAuth")
@Api(value = "/snsAuth", description = "인증")
@ApiResponses({
    @ApiResponse(code = 500, message = "서버에러", response = ErrorResponse.class)
})
public class SnsAuthController extends DefaultAPIController {

    private static final Logger LOG = LoggerFactory.getLogger(MessageController.class);

    @Autowired
    SnsAuthService snsAuthService;

    @Autowired
    CustomerService customerService;

    @Autowired
    MessageSource messageSource;

    @ApiOperation(value = "SNS 로그인 연동", notes = "SNS 로그인 연동.", response = RestResponse.class)
    @RequestMapping(value = "/socailLogin", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "SNS 로그인 연동", response = RestResponse.class)
    })
    @ResponseBody
    public RestResponse<?> socialLogin(@Valid @RequestBody SocialLoginSVO svo, BindingResult bindingResult) throws RestException {

        LOG.info("SnsAuthController socialLogin svo : {}", svo);
        checkValidation(bindingResult);

        SocialLoginRVO resultRvo = snsAuthService.socialLogin(svo);

        if(null != resultRvo) {
            return new RestResponse<>(resultRvo, HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }

    @ApiOperation(value = "SNS 로그아웃", notes = "SNS 로그아웃.", response = RestResponse.class)
    @RequestMapping(value = "/socailLogout", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "SNS 로그아웃", response = RestResponse.class)
    })
    @ResponseBody
    public RestResponse<?> socialLogout(@Valid @RequestBody SocialLogoutSVO svo, BindingResult bindingResult) throws RestException {

        LOG.info("SnsAuthController socialLogout svo : {}", svo);
        checkValidation(bindingResult);

        boolean result = snsAuthService.socialLogout(svo);

        LOG.info("SnsAuthController socialLogout result : {}", result);

        if(result) {
            return new RestResponse<>(HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }

    @ApiOperation(value = "SNS 계정정보 Merge.", notes = "SNS 계정정보  Merge.", response = RestResponse.class)
    @RequestMapping(value = "/mergeSocialLoginInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "SNS 계정정보  Merge", response = RestResponse.class)
    })
    @ResponseBody
    public RestResponse<?> mergeSocialLoginInfo(@Valid @RequestBody SocialLoginSVO svo, BindingResult bindingResult) throws RestException {

        LOG.info("SnsAuthController mergeSocialLoginInfo svo : {}", svo);
        checkValidation(bindingResult);

        SocialLoginRVO resultRvo = snsAuthService.mergeSocialLoginInfo(svo);

        if(null != resultRvo) {
            return new RestResponse<>(resultRvo, HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }

    @ApiOperation(value = "SNS 계정정보 가져온다.", notes = "SNS 계정정보  가져온다.", response = RestResponse.class)
    @RequestMapping(value = "/getSocialLoginInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "SNS 계정정보  가져온다.", response = RestResponse.class)
    })
    @ResponseBody
    public RestResponse<?> getSocialLoginInfo(@Valid @RequestBody SocialLoginSVO svo, BindingResult bindingResult) throws RestException {

        LOG.info("SnsAuthController getSocialLoginInfo svo : {}", svo);
        checkValidation(bindingResult);

        CustomerSnsLinkRVO resultRvo = snsAuthService.getSocialLoginInfo(svo);

        if(null != resultRvo) {
            return new RestResponse<>(resultRvo, HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "APP을 통해 SNS 계정정보 가져온다.", notes = "APP을 통해 SNS 계정정보  가져온다.", response = RestResponse.class)
    @RequestMapping(value = "/getSocialLoginInfoByApp", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
    	@ApiResponse(code = 200, message = "SNS 계정정보  가져온다.", response = RestResponse.class)
    })
    @ResponseBody
    public RestResponse<?> getSocialLoginInfoByApp(@Valid @RequestBody SocialLoginAppSVO svo, BindingResult bindingResult) throws RestException {
    	
    	LOG.info("SnsAuthController getSocialLoginInfoByApp svo : {}", svo);
    	checkValidation(bindingResult);
    	
    	CustomerSnsLinkRVO resultRvo = snsAuthService.getSocialLoginInfoApp(svo);
    	
    	if(null != resultRvo) {
    		return new RestResponse<>(resultRvo, HttpStatus.OK, messageSource);
    	}else{
    		return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    	}
    }

    @ApiOperation(value = "SNS 연동 계정정보 가져온다.", notes = "SNS 연동 계정정보  가져온다.", response = RestResponse.class)
    @RequestMapping(value = "/getSocialInfoById", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "SNS 연동 계정정보  가져온다.", response = RestResponse.class)
    })
    @ResponseBody
    public RestResponse<List<CustomerSnsLinkRVO>> getSocialInfoById(@Valid @RequestBody CustomerSnsLinkSVO svo, BindingResult bindingResult) throws RestException {

        LOG.info("SnsAuthController getSocialInfoById svo : {}", svo);

        if (StringUtil.isEmpty(svo.getCstId()) && StringUtil.isEmpty(svo.getSnsUsrId())) {
            return new RestResponse<>(HttpStatus.BAD_REQUEST, messageSource);
        }

        List<CustomerSnsLinkRVO>                  rvos       = snsAuthService.getCustomerSnsLinkByCstId(svo);

        if (rvos == null || rvos.size() == 0) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvos, HttpStatus.OK, messageSource);
        }
    }
    
    @ApiOperation(value = "SNS 연동 계정정보 가져온다.", notes = "SNS 연동 계정정보  가져온다.", response = RestResponse.class)
    @RequestMapping(value = "/getCustomerSnsLink", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "SNS 연동 계정정보  가져온다.", response = RestResponse.class)
    })
    @ResponseBody
    public RestResponse<CustomerSnsLinkRVO> getCustomerSnsLink(@Valid @RequestBody SocialLoginAppSVO socialLoginAppSvo, BindingResult bindingResult) throws RestException {

        LOG.info("SnsAuthController getCustomerSnsLink svo : {}", socialLoginAppSvo);

        if (StringUtil.isEmpty(socialLoginAppSvo.getSnsUsrId()) && StringUtil.isEmpty(socialLoginAppSvo.getSnsTpCd())) {
            return new RestResponse<>(HttpStatus.BAD_REQUEST, messageSource);
        }
        
        SocialLoginRVO svo = new SocialLoginRVO();
        svo.setCstId(socialLoginAppSvo.getCstId());
       	svo.setProviderUserId(socialLoginAppSvo.getSnsUsrId());	
        svo.setSnsTpCd(socialLoginAppSvo.getSnsTpCd());
        svo.setPrinfoSprnStorYn(socialLoginAppSvo.getPrinfoSprnStorYn());

        CustomerSnsLinkRVO                  rvo       = snsAuthService.getCustomerSnsLink(svo);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        }
    }
    
    @ApiOperation(value = "SNS 2차 비밀번호 정보안내 여부 .", notes = "SNS 2차 비밀번호 정보안내 여부 설정한다.", response = RestResponse.class)
    @RequestMapping(value = "/setSnsSecPwdInfoYn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
    	@ApiResponse(code = 200, message = "SNS 2차 비밀번호 정보안내 여부 설정한다.", response = RestResponse.class)
    })
    @ResponseBody
    public RestResponse<?> setSnsSecPwdInfoYn(@Valid @RequestBody SnsSecPwdInfoYnSVO svo, BindingResult bindingResult) throws RestException {
    	
    	LOG.info("SnsAuthController setSnsSecPwdInfoYn svo : {}", svo);
    	
    	checkValidation(bindingResult);

        if(snsAuthService.setSnsSecPwdInfoYn(svo)) {
            return new RestResponse<>(HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "SNS 2차 비밀번호 설정.", notes = "SNS 2차 비밀번호 설정/해제 한다.", response = RestResponse.class)
    @RequestMapping(value = "/setSnsSecPwd", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
    	@ApiResponse(code = 200, message = "SNS 2차 비밀번호 설정/해제 한다.", response = RestResponse.class)
    })
    @ResponseBody
    public RestResponse<?> setSnsSecPwd(@Valid @RequestBody SnsSecPwdSVO svo, BindingResult bindingResult) throws RestException {
    	
    	LOG.info("SnsAuthController setSnsSecPwd svo : {}", svo);
    	
    	checkValidation(bindingResult);
    	
        RestResponse<Boolean> restResponse = new RestResponse<Boolean>();
        
        // 현재 패스워드 존재 시 비교 로직 추가
        if(StringUtils.isNotEmpty(svo.getSecPwdUseFlag()) && 
        		"1".equals(svo.getSecPwdUseFlag()) &&
        		snsAuthService.verifySnsSecPwd(svo)) {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("현재 패스워드와 일치합니다.");
            
    		return restResponse;
        }

        boolean isTargetPasswordCmpn = "1".equals(svo.getSecPwdUseFlag());
        svo.setSecPwdUseFlag("1");
        
    	if(snsAuthService.setSnsSecPwd(svo)) {
            // KSHOPSR-8739 비밀번호 변경 프로모션
            boolean isProvideCoupon = false;
            if(isTargetPasswordCmpn) {
                ProvideCouponSVO coupon = new ProvideCouponSVO();
                coupon.setInstprId(svo.getInstprId());
                coupon.setMdfprId(svo.getMdfprId());
                coupon.setIseCstId(svo.getCstId());
                coupon.setEmYn(svo.getEmYn());

                isProvideCoupon = customerService.provideCouponPasswordCmpn(coupon);
            }

            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(isProvideCoupon);

            return restResponse;
    	}else{
    		return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    	}
    }
    
    /**
    *
    * @param webId
    * @return
    * @throws RestException
    */
   @ApiOperation(value = "SNS 2차 비밀번호 검증", notes = "SNS 2차  패스워가 일치하는지 확인합니다.")
   @RequestMapping(value = "/verifySnsSecPwd", method = RequestMethod.POST)
   @ApiResponses({
           @ApiResponse(code = 200, message = "SNS 2차 비밀번호 검증")
   })
   @ResponseBody
   public RestResponse<Integer> verifySnsSecPwd(@Valid @RequestBody SnsSecPwdSVO svo, BindingResult bindingResult) throws RestException{

       checkValidation(bindingResult);
       RestResponse<Integer>   restResponse     = new RestResponse<Integer>();
       CustomerFindCstIdSVO     findSVo         = new CustomerFindCstIdSVO();
       
       findSVo.setCstId(svo.getCstId());

       CustomerRVO         rvo      = customerService.searchCustomerByCstId(findSVo);
       CustomerPwdErrSVO   pwdSVO   = new CustomerPwdErrSVO();
       int                 nErrCnt  = 0;
       
       BeanUtils.copyProperties(svo, pwdSVO);
       pwdSVO.setWebMmrId(rvo.getWebMmrId());

       if(snsAuthService.verifySnsSecPwd(svo)) {
            pwdSVO.setInitYn("Y");
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("현재 패스워드와 일치합니다.");

            // 로그인 & 다음부턴 확인안하기 시 해제 
            if ("Y".equals(svo.getLoginYn()) && "2".equals(svo.getSecPwdUseFlag())) {
            	snsAuthService.setSnsSecPwd(svo);
            }
            
       }else{
            pwdSVO.setInitYn("N");
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("일치하지 않은 패스워드입니다.");
       }

       //restResponse.setData(customerService.updatePasswordErrCnt(pwdSVO));

       return restResponse;
   }
   
   @ApiOperation(value = "SNS 2차 비밀번호 정보 가져온다.", notes = "SNS 2차 비밀번호 정보 가져온다.", response = RestResponse.class)
   @RequestMapping(value = "/getSnsSecPwdInfo/{cstId}", method = RequestMethod.GET)
   @ApiResponses({
       @ApiResponse(code = 200, message = "SNS 2차 비밀번호 정보 가져온다.", response = RestResponse.class)
   })
   @ResponseBody
   public RestResponse<SnsSecPwdRVO> getSnsSecPwdInfo(@PathVariable(value="cstId") String cstId) throws RestException {


       if (StringUtil.isEmpty(cstId)) {
           return new RestResponse<>(HttpStatus.BAD_REQUEST, messageSource);
       }

       SnsSecPwdRVO		rvo		= snsAuthService.getSnsSecPwdInfo(cstId);

       if (rvo == null) {
           return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
       } else {
           return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
       }
   }
   
   @ApiOperation(value = "인증 거래번호 발급 요청", notes = "인증 거래번호 발급 요청", response = RestResponse.class)
   @RequestMapping(value = "/reqTransNo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
       @ApiResponse(code = 200, message = "인증 거래번호 발급 요청", response = RestResponse.class)
   })
   @ResponseBody
   public RestResponse<AppCardCustomerRVO> reqTransNo(@Valid @RequestBody AppCardBaseSVO svo, BindingResult bindingResult) throws RestException {
       
       checkValidation(bindingResult);
       
       AppCardCustomerRVO rvo = snsAuthService.reqTransNo(svo);

       if (rvo == null) {
           return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
       } else {
           return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
       }
   }
   
   @ApiOperation(value = "인증 결과 조회", notes = "인증 결과 조회", response = RestResponse.class)
   @RequestMapping(value = "/reqAuthData", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
       @ApiResponse(code = 200, message = "인증 결과 조회", response = RestResponse.class)
   })
   @ResponseBody
   public RestResponse<?> reqAuthData(@Valid @RequestBody AppCardBaseSVO svo, BindingResult bindingResult) throws RestException {
       
       checkValidation(bindingResult);
       
       AppCardCustomerRVO rvo = snsAuthService.reqAuthData(svo);

       if (rvo == null) {
           return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
       } else {
           return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
       }
   }
   
   @ApiOperation(value = "로그인, 회원가입 , 토큰 인증 결과 통보", notes = "로그인, 회원가입 , 토큰 인증 결과 통보", response = RestResponse.class)
   @RequestMapping(value = "/authPass", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
       @ApiResponse(code = 200, message = "로그인, 회원가입 , 토큰 인증 결과 통보", response = RestResponse.class)
   })
   @ResponseBody
   public RestResponse<?> authPass(@Valid @RequestBody AppCardBaseSVO svo, BindingResult bindingResult) throws RestException {
       
       checkValidation(bindingResult);
       
       AppCardCustomerRVO rvo = snsAuthService.authPass(svo);

       if (rvo == null) {
           return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
       } else {
           return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
       }
   }
   
   @ApiOperation(value = "토큰 인증 요청", notes = "토큰 인증 요청", response = RestResponse.class)
   @RequestMapping(value = "/reqAuthTokenData", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
       @ApiResponse(code = 200, message = "토큰 인증 요청", response = RestResponse.class)
   })
   @ResponseBody
   public RestResponse<?> reqAuthTokenData(@Valid @RequestBody AppCardBaseSVO svo, BindingResult bindingResult) throws RestException {
       
       checkValidation(bindingResult);
       
       AppCardCustomerRVO rvo = snsAuthService.reqAuthTokenData(svo);

       if (rvo == null) {
           return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
       } else {
           return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
       }
   }

    @ApiOperation(value = "인증토큰 상태 확인", notes = "인증토큰 상태 확인 요청", response = RestResponse.class)
    @RequestMapping(value = "/reqAuthTokenCheck", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "토큰 인증 요청", response = RestResponse.class)
    })
    @ResponseBody
    public RestResponse<Boolean> reqAuthTokenCheck(@Valid @RequestBody AppCardBaseSVO svo, BindingResult bindingResult) throws RestException {

        checkValidation(bindingResult);

        AppCardCustomerRVO rvo = snsAuthService.reqAuthTokenData(svo);

        if (rvo.getCi() != null) {
            return new RestResponse<Boolean>(true,HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<Boolean>(false, HttpStatus.NOT_FOUND, messageSource);
        }
    }
   
   @ApiOperation(value = "주소 조회", notes = "주소 조회", response = RestResponse.class)
   @RequestMapping(value = "/appCrdAddrFind", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
       @ApiResponse(code = 200, message = "주소 조회", response = RestResponse.class)
   })
   @ResponseBody
   public RestResponse<?> appCrdAddrFind(@Valid @RequestBody AppCardAddrSVO svo, BindingResult bindingResult) throws RestException {
       checkValidation(bindingResult);
       
       AppCardAddrRVO rvo = snsAuthService.appCrdAddrFind(svo);
      
       if (rvo == null) {
           return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
       } else {
           return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
       }
   }
   
   @ApiOperation(value = "앱카드 연동 계정정보 가져온다.", notes = "앱카드 연동 계정정보  가져온다.", response = RestResponse.class)
   @RequestMapping(value = "/getAppCrdInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
       @ApiResponse(code = 200, message = "앱카드 연동 계정정보  가져온다.", response = RestResponse.class)
   })
   @ResponseBody
   public RestResponse<AppCardCustomerRVO> getAppCrdInfo(@Valid @RequestBody CustomerSnsLinkSVO svo, BindingResult bindingResult) throws RestException {

       LOG.info("SnsAuthController getAppCrdInfo svo : {}", svo);

       if (StringUtil.isEmpty(svo.getCstId()) ) {
           return new RestResponse<>(HttpStatus.BAD_REQUEST, messageSource);
       }

       AppCardCustomerRVO                  rvo       = snsAuthService.getAppCrdInfo(svo);

       if (rvo == null) {
           return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
       } else {
           return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
       }
   }
   
   @ApiOperation(value = "앱카드 인증 결과 조회 회원 식별자로 조회 가져온다.", notes = "앱카드 인증 결과 조회 회원 식별자로 조회 가져온다.", response = RestResponse.class)
   @RequestMapping(value = "/findCustomerByAppCrd", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
       @ApiResponse(code = 200, message = "앱카드 연동 계정정보  가져온다.", response = RestResponse.class)
   })
   @ResponseBody
   public RestResponse<List<CustomerSnsLinkRVO>> findCustomerByAppCrd(@Valid @RequestBody SocialLoginAppSVO socialLoginAppSVO, BindingResult bindingResult) throws RestException {

       LOG.info("SnsAuthController findCustomerByAppCrd svo : {}", socialLoginAppSVO);

       List<CustomerSnsLinkRVO>                  rvos       = snsAuthService.findCustomerByAppCrd(socialLoginAppSVO);

       if (rvos == null) {
           return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
       } else {
           return new RestResponse<>(rvos, HttpStatus.OK, messageSource);
       }
   }
   
   @ApiOperation(value = "제휴 연동 계정정보 가져온다.", notes = "제휴 연동 계정정보  가져온다.", response = RestResponse.class)
   @RequestMapping(value = "/getAllianceCustomerSnsLink", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
       @ApiResponse(code = 200, message = "제휴 연동 계정정보  가져온다.", response = RestResponse.class)
   })
   @ResponseBody
   public RestResponse<CustomerSnsLinkRVO> getAllianceCustomerSnsLink(@Valid @RequestBody SocialLoginAppSVO socialLoginAppSvo, BindingResult bindingResult) throws RestException {

       LOG.info("SnsAuthController getAllianceCustomerSnsLink svo : {}", socialLoginAppSvo);

       if (StringUtil.isEmpty(socialLoginAppSvo.getSnsUsrId()) && StringUtil.isEmpty(socialLoginAppSvo.getSnsTpCd())) {
           return new RestResponse<>(HttpStatus.BAD_REQUEST, messageSource);
       }
       
       SocialLoginRVO svo = new SocialLoginRVO();
       svo.setProviderUserId(socialLoginAppSvo.getSnsUsrId());	
       svo.setSnsTpCd(socialLoginAppSvo.getSnsTpCd());
       
       CustomerSnsLinkRVO                  rvo       = snsAuthService.getAllianceCustomerSnsLink(svo);

       if (rvo == null) {
           return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
       } else {
           return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
       }
   }
}
