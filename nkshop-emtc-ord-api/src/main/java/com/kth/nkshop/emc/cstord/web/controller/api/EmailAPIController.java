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

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.kth.nkshop.emtc.domain.common.PagingVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.servlet.ModelAndView;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.EmailService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerAuthEmailSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerJoinSVO;
import com.kth.nkshop.emtc.domain.cst.mail.MailSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;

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
@RestController("OrdEmailAPIController")
@RequestMapping(value = "/web/api/email")
@Api(value = "/web/api/email", description = "이메일API")
public class EmailAPIController extends DefaultAPIController {
	
	private static final Logger LOG = LoggerFactory.getLogger(CustomerAPIController.class);
    @Autowired
    private EmailService emailService;
    
    /* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;

    @ApiOperation(value = "이메일 발송", notes = "이메일을 발송합니다")
    @RequestMapping(value = "/sendMail")
    @ApiResponses({
            @ApiResponse(code = 200, message = "이메일 발송 결과")
    })
    @ResponseBody
    public RestResponse<String> sendMail(@RequestBody MailSVO mailSVO, BindingResult bindingResult) throws RestException {
        //checkValidation(bindingResult);

        String strResult        = "";

        strResult        = emailService.sendMail(mailSVO);
        RestResponse<String> restResponse = new RestResponse<String>();

        if(strResult == "200") {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 메일이 발송되었습니다.");
            restResponse.setData(strResult);
        }else{
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("메일 발송에 실패하였습니다.");
            restResponse.setData(strResult);
        }

        return restResponse;
    }

    @ApiOperation(value = "임직원 이메일 발송", notes = "임직원에게 이메일을 발송합니다.")
    @RequestMapping(value = "/sendMailByEm")
    @ApiResponses(
            @ApiResponse(code = 200, message = "임직원 이메일 발송 결과")
    )
    @ResponseBody
    public RestResponse<String> sendMailByEm(@RequestBody MailSVO mailSVO, BindingResult bindingResult) throws RestException {
        //checkValidation(bindingResult);

        String strResult        = "";

        strResult        = emailService.sendMailByEm(mailSVO);
        RestResponse<String> restResponse = new RestResponse<String>();

        if(strResult == "200") {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 메일이 발송되었습니다.");
            restResponse.setData(strResult);
        }else{
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("메일 발송에 실패하였습니다.");
            restResponse.setData(strResult);
        }

        return restResponse;
    }

    @ApiOperation(value = "이메일 인증 정보 저장", notes = "이메일 인증 정보 저장")
    @RequestMapping(value = "/sendMailByCuAuth")
    @ApiResponses({
            @ApiResponse(code = 200, message = "이메일 인증 정보 저장")
    })
    @ResponseBody
    public RestResponse<String> sendMailByCuAuth(@RequestBody MailSVO mailSVO, BindingResult bindingResult) throws RestException {

        String strResult = "";
        if(StringUtils.isEmpty(mailSVO.getCustId())){
        	mailSVO.setCustId(SessionUtil.getCstId());
        }
        if("recEmailAgree".equals(mailSVO.getEmailAuthType())) {
        	strResult = emailService.sendMailByEmailAuth(mailSVO);
        }else{
        	strResult = emailService.sendMailByCuAuth(mailSVO);
        }
        RestResponse<String> restResponse = new RestResponse<String>();

        if(strResult == "200") {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 메일이 발송되었습니다.");
            restResponse.setData(strResult);
        }else if(strResult == "300"){
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("중복된 이메일이 존재합니다.");
            restResponse.setData(strResult);
        }else{
        	restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("메일 발송에 실패하였습니다.");
            restResponse.setData(strResult);
        }

        return restResponse;
    }

    @ApiOperation(value = "회원가입 시 이메일 전송", notes = "회원가입 시 이메일을 전송합니다.")
    @RequestMapping(value = "/sendMailByJoin")
    @ApiResponses({
            @ApiResponse(code = 200, message = "이메일 발송 성공 여부")
    })
    @ResponseBody
    public RestResponse<String> sendMailByJoin(@RequestBody CustomerJoinSVO customerJoinSVO, BindingResult bindingResult) throws RestException {
        //checkValidation(bindingResult);

        String strResult        = "";

        strResult        = emailService.sendMailByJoin(customerJoinSVO);
        RestResponse<String> restResponse = new RestResponse<String>();

        if(strResult == "200") {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 메일이 발송되었습니다.");
            restResponse.setData(strResult);
        }else{
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("메일 발송에 실패하였습니다.");
            restResponse.setData(strResult);
        }

        return restResponse;
    }

    @ApiOperation(value = "이메일 인증 취소", notes = "이메일 인증 취소")
    @RequestMapping(value = "/emailAuthCancle")
    @ApiResponses({
            @ApiResponse(code = 200, message = "이메일 인증 취소")
    })
    @ResponseBody
    public RestResponse<String> emailAuthCancle(@RequestBody MailSVO mailSVO, BindingResult bindingResult) throws RestException {

        String strResult = "";

        strResult = emailService.emailAuthCancle(mailSVO);
        RestResponse<String> restResponse = new RestResponse<String>();

        if(strResult == "200") {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("보낸 메일의 인증이 취소 되었습니다.");
            restResponse.setData(strResult);
        }else{
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("보낸 메일의 인증이 취소가 실패하였습니다.");
            restResponse.setData(strResult);
        }

        return restResponse;
    }

    @ApiOperation(value = "이메일 인증처리", notes = "이메일 인증처리")
    @RequestMapping(value = "/emailAuthCodeConfirm")
    @ApiResponses({
            @ApiResponse(code = 200, message = "이메일 인증처리")
    })
    @ResponseBody
    public RestResponse<String> emailAuthCodeConfirm(@RequestBody CustomerAuthEmailSVO customerAuthEmailSVO, BindingResult bindingResult) throws RestException {

        String strResult = "";

        strResult = emailService.emailAuthCodeConfirm(customerAuthEmailSVO);
        RestResponse<String> restResponse = new RestResponse<String>();

        if (strResult == "200") {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("인증이 완료되었습니다. 새로운 ID로 로그인 해주세요.");
            restResponse.setData(strResult);
        } else if (strResult == "300") {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("인증 코드가 일치하지 않습니다.");
            restResponse.setData(strResult);
        } else if (strResult == "400") {
        	restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("인증 시간이 초과 되었습니다.");
            restResponse.setData(strResult);
        } else if (strResult == "600") {
        	restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("인증 코드 인증 횟수가 초과 되었습니다. 인증 코드 재발송 해주세요.");
            restResponse.setData(strResult);
        } else {
        	restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("인증 실패하였습니다.");
            restResponse.setData(strResult);
        }

        return restResponse;
    }

    @ApiOperation(value = "이메일 수신 동의 인증처리", notes = "이메일 수신 동의 인증처리")
    @RequestMapping(value = "/pushEmailAuthConfirm")
    @ApiResponses({
            @ApiResponse(code = 200, message = "이메일 수신 동의 인증처리")
    })
    @ResponseBody
    public RestResponse<String> pushEmailAuthConfirm(@RequestBody CustomerAuthEmailSVO customerAuthEmailSVO, BindingResult bindingResult) throws RestException {

        String strResult = "";

        strResult = emailService.pushEmailAuthConfirm(customerAuthEmailSVO);
        RestResponse<String> restResponse = new RestResponse<String>();

        if (strResult == "200") {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정보 변경이 완료되었습니다.");
            restResponse.setData(strResult);

            SessionUtil.setPushEmailYn("Y");
        } else if (strResult == "300") {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("인증 코드가 일치하지 않습니다.");
            restResponse.setData(strResult);
        } else if (strResult == "500") {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("인증 시스템에 문제가 있습니다. 관리자에게 문의해 주세요.");
            restResponse.setData(strResult);
        } else {
        	restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("인증 실패하였습니다.");
            restResponse.setData(strResult);
        }

        return restResponse;
    }

    @ApiOperation(value = "맞춤형 광고 설정 처리", notes = "맞춤형 광고 설정 처리")
    @RequestMapping(value = "/customAdConfirm")
    @ApiResponses({
            @ApiResponse(code = 200, message = "맞춤형 광고 설정 처리")
    })
    @ResponseBody
    public RestResponse<String> customAdConfirm(@RequestBody CustomerAuthEmailSVO customerAuthEmailSVO, BindingResult bindingResult) throws RestException {

        String strResult = "";

        // KSHOPSR-7674 [보안성검토] 이전 패스워드 재사용 - 파라미터 고객ID가 아닌 세션의 고객ID사용으로 변경
        customerAuthEmailSVO.setCustId(SessionUtil.getCstId());
        strResult = emailService.customAdConfirm(customerAuthEmailSVO);
        RestResponse<String> restResponse = new RestResponse<String>();

        if (strResult == "200") {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정보 변경이 완료되었습니다.");
            restResponse.setData(strResult);
            SessionUtil.setMktAgreeYn(customerAuthEmailSVO.getGdncCustomAdRcvYn());
        } else if (strResult == "300") {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("인증 시스템에 문제가 있습니다. 관리자에게 문의해 주세요.");
            restResponse.setData(strResult);
        } else {
        	restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("인증 실패하였습니다.");
            restResponse.setData(strResult);
        }

        return restResponse;
    }


    @ApiOperation(value = "KT그룹 마케팅 동의 설정 처리", notes = "KT그룹 마케팅 동의 설정 처리")
    @RequestMapping(value = "/ktGroupAdConfirm")
    @ApiResponses({
            @ApiResponse(code = 200, message = "KT그룹 마케팅 동의 설정 처리")
    })
    @ResponseBody
    public RestResponse<String> ktGroupAdConfirm(@RequestBody CustomerAuthEmailSVO customerAuthEmailSVO, BindingResult bindingResult) throws RestException {

        String strResult = "";
        
        strResult = emailService.ktGroupAdConfirm(customerAuthEmailSVO);
        RestResponse<String> restResponse = new RestResponse<String>();

        if (strResult == "200") {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정보 변경이 완료되었습니다.");
            restResponse.setData(strResult);
        } else if (strResult == "300") {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("인증 시스템에 문제가 있습니다. 관리자에게 문의해 주세요.");
            restResponse.setData(strResult);
        } else {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("인증 실패하였습니다.");
            restResponse.setData(strResult);
        }

        return restResponse;
    }

    @ApiOperation(value = "이메일 인증처리된 사용자 아이디 바로 변경 처리", notes = "이메일 인증처리된 사용자 아이디 바로 변경 처리")
    @RequestMapping(value = "/authChangeId")
    @ApiResponses({
            @ApiResponse(code = 200, message = "이메일 인증처리")
    })
    @ResponseBody
    public RestResponse<String> authChangeId(@RequestBody CustomerAuthEmailSVO customerAuthEmailSVO, BindingResult bindingResult) throws RestException {

        String strResult = "";
        
        // KSHOPSR-7674 [보안성검토] 이전 패스워드 재사용 - 파라미터 고객ID가 아닌 세션의 고객ID사용으로 변경
        customerAuthEmailSVO.setCustId(SessionUtil.getCstId());
        strResult = emailService.authChangeId(customerAuthEmailSVO);
        RestResponse<String> restResponse = new RestResponse<String>();

        if (strResult == "200") {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("인증이 완료되었습니다. 새로운 ID로 로그인 해주세요.");
            restResponse.setData(strResult);
        } else {
        	restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("인증 실패하였습니다.");
            restResponse.setData(strResult);
        }

        return restResponse;
    }
    
    //회원수정 시 맞춤형 상품 및 혜택 안낵 문자 발송
    @ApiOperation(value = "회원 수정 시 상품 및 혜택 안내", notes = "회원 수정 시 상품 및 혜택 안내 문자를 발송합니다.")
    @RequestMapping(value = "/rmdPrdRcvConfirm")
    @ApiResponses({
            @ApiResponse(code = 200, message = "맞춤형 상품 및 혜택 안내 수신")
    })
    @ResponseBody
    public RestResponse<?> rmdPrdRcvConfirm(@RequestBody CustomerAuthEmailSVO customerAuthEmailSVO, BindingResult bindingResult) throws RestException {
    	if(StringUtils.isNotBlank(SessionUtil.getCstId())) {
    		customerAuthEmailSVO.setCustId(SessionUtil.getCstId());
    		LOG.info(">>>>> rmdPrdRcvYn in session : {} " , SessionUtil.getRmdPrdRcvYn());
        } else {
            throw new RestException(HttpStatus.BAD_REQUEST, "로그인이 필요한 서비스 입니다.");
        }

        RestResponse<?> restResponse = emailService.rmdPrdRcvConfirm(customerAuthEmailSVO);

        if("200".equals(restResponse.getResultCode())){
            // 맞춤형 상품 및 혜택 안내 수신 동
            SessionUtil.setRmdPrdRcvYn(customerAuthEmailSVO.getRmdPrdRcvYn());
        }

        return restResponse;
    }
    
    //회원가입 시 맞춤형 상품 및 혜택 안낵 문자 발송
    @ApiOperation(value = "회원 가입 시 상품 및 혜택 안내", notes = "회원 가입 시 상품 및 혜택 안내 문자를 발송합니다.")
    @RequestMapping(value = "/rmdPrdRcvJoin")
    @ResponseBody
    @ApiResponses({
            @ApiResponse(code = 200, message = "맞춤형 상품 및 혜택 안내 수신")
    })
    public RestResponse<?> rmdPrdRcvJoin(@RequestBody CustomerJoinSVO customerJoinSVO, BindingResult bindingResult) throws RestException {
    	RestResponse<?> res = null;
    	try {
    		String strResult = "";
            LOG.info("====================getRmdPrdRcvYn : " + customerJoinSVO.getRmdPrdRcvYn());
            res = emailService.rmdPrdRcvJoin(customerJoinSVO);
            LOG.info("====================getResultCode : " +  res.getResultCode());
    	}catch (RestException e) {
            LOG.warn(e.getMessage(), e);
    	}
        return res;
    }

    @ApiOperation(value = "거래명세서 이메일 발송", notes = "거래명세서 이메일 발송합니다.")
    @RequestMapping(value = "/orderDealSttEmail")
    @ApiResponses({
            @ApiResponse(code = 200, message = "거래명세서 이메일 발송 결과")
    })
    @ResponseBody
    public RestResponse<String> orderDealSttEmail(@RequestBody PayTransVO payTransVO) throws RestException {

    	String cstId = StringUtil.defaultString(SessionUtil.getCstId());

    	// KSHOPSR-19077 이메일 마스킹 처리인경우 세션에서 조회되도록 수정 
    	String emailId = StringUtil.defaultString(payTransVO.getCstEmail());
    	if (StringUtil.isNotEmpty(emailId) && emailId.contains("*")) {
    		emailId = SessionUtil.getCstEmail();
            payTransVO.setCstEmail(emailId);
    	}

        String ordId = StringUtil.defaultString(payTransVO.getOrdId());
        RestResponse<String> restResponse = new RestResponse<String>();
        payTransVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
        
        if("".equals(cstId)) {
        	restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("로그인이 필요합니다.");
            
            return restResponse;
        }
        
        if("".equals(emailId) || "".equals(ordId)) {
        	restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("이메일 주소 또는 주문번호가 존재하지 않습니다.");
            
            return restResponse;
        }
        payTransVO.setCstId(cstId);
        payTransVO.setCstWebId(SessionUtil.getCstWebId());
        payTransVO.setCstNm(SessionUtil.getCstNm());

        String strResult = emailService.orderDealSttEmail(payTransVO);

        if("200".equals(strResult)) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 메일이 발송되었습니다.");
            restResponse.setData(strResult);
        }else{
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("메일 발송에 실패하였습니다.");
            restResponse.setData(strResult);
        }

        return restResponse;
    }

    @ApiOperation(value = "이메일 수신거부", notes = "이메일 수신 거부 처리합니다.")
    @RequestMapping(value = "/emailUnsubscribe")
    @ApiResponses({
            @ApiResponse(code = 200, message = "이메일 수신 거부 처리")
    })
    @ResponseBody RestResponse<?> emailUnsubscribe(@RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException {
    	svo.setAdEmailRcvYn("N"); // 수신거부
    	return emailService.emailUnsubscribe(svo);
    }
   
}
