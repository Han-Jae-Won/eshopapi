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
package com.kth.nkshop.emc.cstord.web.controller.emc;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.service.SnsAuthService;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerTvSVO;

import static com.kth.nkshop.emc.common.util.StringUtil.isEmpty;
import static com.kth.nkshop.emc.cstord.web.util.LoginUtil.clearLoginSession;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @since 2019.02.20
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.02.20    yhmoon76        최초작성
 *      </pre>
 */
@RestController("CstCustomerTvEMCController")
@RequestMapping(value = "/web/emc/customer")
public class CustomerTvEMCController extends CustOrdDefaultEMCController {

    private static final Logger LOG = LoggerFactory.getLogger(CustomerTvEMCController.class);

    @Autowired
    SnsAuthService snsAuthService;
    
    @Autowired
    protected Aes256Cipher aes256Cipher;
    
    /* TV 회원 인증 화면
     * 간편가입(비회원) - cstId=null , redirect_url (said=TT20180051 포함)  / redirect_url : https://m-d.kshop.co.kr/custord/mc/customer/join
     * 배송지 변경 - cstId , redirect_url / redirect_url : https://m-d.kshop.co.kr/custord/mc/mypage/auth/deliveryAddress
     * 주문 - cstId or cstId=null , redirectUrl , said / redirectUrl : https://www.kshop.co.kr/custord/ec/mypage/order/auth/orderDetail
     * 주문취소 - cstId , said , redirectUrl / redirectUrl : https://m.kshop.co.kr/custord/mc/mypage/order/auth/orderDetail
     * 암호화는 AES256 
     * */
    @ApiOperation(value = "TV 회원 인증 화면", notes = "TV 회원 인증 화면", response = CustomerTvSVO.class)
    @RequestMapping(value = "/tv/certification", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "TV회원인증화면")})
    public RestResponse<CustomerTvSVO> tvCertification(@RequestBody CustomerTvSVO svo) {
        RestResponse<CustomerTvSVO> res = new RestResponse<>();
        res.setResultCode(HttpStatus.OK.toString());
        res.setResultMessage("정상적으로 처리 되었습니다.");
        
        LOG.info(">>>>> Encrypt :: CstId: {}, Said: {} , redirect_url: {}", svo.getCstId(), svo.getSaid(), svo.getRedirect_url());

        String oriCstId = svo.getCstId() !=null ? svo.getCstId().replace(" ", "+") : null;
        String oriSaid = svo.getSaid() !=null ? svo.getSaid().replace(" ", "+") : null;

        LOG.info(">>>>> Encoding :: CstId: {}, Said: {} , redirect_url: {}", oriCstId, oriSaid, svo.getRedirect_url());
        
        String cstId   = StringUtil.null2void(aes256Cipher.decrypt(oriCstId) !=null ? aes256Cipher.decrypt(oriCstId) : null);
        String said  = StringUtil.null2void(aes256Cipher.decrypt(oriSaid) != null ? aes256Cipher.decrypt(oriSaid) : null);
        String redirect_url = svo.getRedirect_url();

        LOG.info(">>>>> Decrypt :: CstId: {}, Said: {} , redirect_url: {}", cstId, said, redirect_url);
        
        // redirect_url에 said가 있다면
        if(redirect_url != null && redirect_url.indexOf("said=") > -1){ 
            String temp = redirect_url.substring(redirect_url.indexOf("said=")).split("&")[0]; // 암호화된 said ex) said=XXXXXX
            temp = temp.replace("said=", ""); 
            
            try {
                // 복호화된 said - url encodeing , AES가 섞인경우도 있다. ex) xxxxxx
                said = StringUtil.null2void(aes256Cipher.decrypt(URLDecoder.decode(temp, "UTF-8")) != null ? aes256Cipher.decrypt(URLDecoder.decode(temp, "UTF-8")) : temp); 
                LOG.info(">>>>> said from redirect_url : {}", said);
                
                said = URLEncoder.encode(said, "UTF-8");
                LOG.info(">>>>> said from redirect_url Encode : {}", said);
            }catch(UnsupportedEncodingException e) {
                res.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
                res.setResultMessage("셋톱박스 ID 복호화 중 오류가 발생했습니다.");
                return res;
            }
            redirect_url = redirect_url.replace(temp, said);
            LOG.info(">>>>> redirect_url replace said : {}", redirect_url);
        }
        
        // redirect_url에 phoneNo가 있다면
        if(redirect_url != null && redirect_url.indexOf("phoneNo=") > -1){
            String temp = redirect_url.substring(redirect_url.indexOf("phoneNo=")).split("&")[0];  // 암호회된 phoneNo ex) phoneNo=xxxxx
            temp = temp.replace("phoneNo=", ""); 
            String temp2 = "";
            
            try {
                // 복호화된 phoneNo - url encodeing , AES가 섞인경우도 있다.  phoneNo ex) xxxxxx
                temp2 =  StringUtil.null2void(aes256Cipher.decrypt( URLDecoder.decode(temp, "UTF-8")) != null ? aes256Cipher.decrypt( URLDecoder.decode(temp, "UTF-8")) : temp);
                LOG.info(">>>>> phoneNo from  redirect_url : {}", temp2);
            }catch(UnsupportedEncodingException e) {
                res.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
                res.setResultMessage("휴대폰번호 복호화 중 오류가 발생했습니다.");
                return res;
            }
            
            redirect_url = redirect_url.replace(temp, temp2);
            LOG.info(">>>>> redirect_url replace phoneNo : {}", redirect_url);
        }
        
        // redirect_url에 said가 두개 올떄, 제거 코드...
        if(redirect_url != null && ( redirect_url.indexOf("said=") != redirect_url.lastIndexOf("said=") ) ){ // 1개 이상
            LOG.info(">>>>> redirect_url에 said가 두개 제거 전 , redirect_url: {}", redirect_url);
            LOG.info(">>>>> said indexOf : {} ", redirect_url.indexOf("said="));
            LOG.info(">>>>> said lastIndexOf : {}  ", redirect_url.lastIndexOf("said="));
            String temp = redirect_url.substring(redirect_url.lastIndexOf("said=")-1);
            redirect_url = redirect_url.replace(temp, "");
            LOG.info(">>>>> redirect_url에 said가 두개 제거 후 , redirect_url: {}", redirect_url);
        }

        clearLoginSession();
   
        svo.setCstId(cstId);
        svo.setSaid(said);
        svo.setRedirect_url(redirect_url);
        
        LOG.info(">>>>> 복호화 :: CstId: {}, Said: {} , redirect_url: {}", svo.getCstId(), svo.getSaid(), svo.getRedirect_url());

        res.setData(svo);
        
       return res;
    }
    
    /**
     * TV회원 로그인 처리
     * 
     * @author goldfish
     * @since 2019. 9. 30.
     * @param request
     * @param response
     * @param customerLoginNoSVO
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "TV회원 로그인 처리", notes = "TV회원의 로그인을 처리합니다.", response = RestResponse.class)
    @RequestMapping(value = "/tvLoginProcess", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "TV회원 로그인 처리")})
    @ResponseBody
    public RestResponse<Void> tvLoginProcess( HttpServletRequest  request, HttpServletResponse response
                                           , @RequestBody CustomerTvSVO customerTvSVO ) throws RestException {
        RestResponse<Void> res = new RestResponse<>();
        res.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
        res.setResultMessage("TV 로그인 중 오류가 발생했습니다.");


        String sessionCstId = SessionUtil.getDlgCstId();
        if(isEmpty(sessionCstId)){
            sessionCstId = SessionUtil.getCstId();
        }

        if(isEmpty(customerTvSVO.getCstId()) || isEmpty(sessionCstId) || !sessionCstId.equals(customerTvSVO.getCstId())) {
            LOG.error("TV 로그인 처리 > 유효하지 않은 로그인 요청 ::: {}",customerTvSVO.getCstId());
            throw new RestException("올바르지 않은 로그인 요청입니다.");
        }
        
        // 정상 사용자 세션 생성하기 ----------------------------------------------- [S]
        CustomerSnsLinkRVO snsLinkVO = new CustomerSnsLinkRVO();
        snsLinkVO.setCstId(customerTvSVO.getCstId());
        snsLinkVO.setCstNm(customerTvSVO.getCustNm());
        
        snsLinkVO.setTvCertYn("Y");

        try {
            snsAuthService.createLoginInfo(response, snsLinkVO);
            snsAuthService.modifySwitchMembers();
            if(customerTvSVO.getRedirect_url() != null && customerTvSVO.getRedirect_url().contains("deliveryAddress") ) { // 배송지 일때, 인증없이 배송지 목록 이동 위해 넣음
                SessionUtil.setModifyCustYn("Y");
            }
            res.setResultCode(HttpStatus.OK.toString());
            res.setResultMessage("정상적으로 처리되었습니다.");
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
       
        LOG.info("####################################################################################");
        LOG.info("####################################################################################");
        LOG.info(">>>>> tvLoginProcess >>> SessionUtil.getCstId() : " + SessionUtil.getCstId());
        LOG.info("####################################################################################");
        LOG.info("####################################################################################");
        
        return res;
        
    }  
   
}
