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
package com.kth.nkshop.emc.cstord.web.service.impl;

import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.kth.nkshop.emc.cstord.web.service.CustomerCenterService;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.EmailService;
import com.kth.nkshop.emc.cstord.web.service.EmployessService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerAuthEmailRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerAuthEmailSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerJoinSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindRVO;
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
 * 2019.03.19    이세훈          목록조회, 삭제
 *      </pre>
 * @since 2019.02.08
 */
@Service("OrdEmailServiceImpl")
public class EmailServiceImpl implements EmailService {

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(EmailServiceImpl.class);

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    /* Api 호출 URL */
    @Value("${web.custord.url}")
    private String custUrl;

    /* Api 호출 URL */
    @Value("${web.display.url}")
    private String displayUrl;

    /* web domain */
    @Value("${cust.static.https.url}")
    private String domain;
    
    @Value("${web.domain}")
    private String webDomain;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    private EmployessService employessService;

    @Autowired
    CustomerService customerService;

    @Autowired
    CustomerCenterService customerCenterService;


    /**
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
     * @throws ViewException
    * @see com.kth.nkshop.emc.cstord.web.service.EmployessService#sendMail(com.kth.nkshop.emtc.domain.cst.employee.EmployeeMailSVO)
    */
   @Override
   public String sendMail(@Valid MailSVO mailSVO) throws RestException{
       String               strResult   = "404";        // 일반적인 에러
       HttpServletRequest   request     = CommonUtil.getHttpServletRequest();

       if ("EC".equals(DeviceUtil.getDevice(request))) {
    	   mailSVO.setStaticInfo(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB));
       }else {
    	   mailSVO.setStaticInfo(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB));
       }
       try {
          RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mail/sendMail", mailSVO, RestResponse.class, restUtil.getHeader())).getBody();
           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
               strResult = "200";
           }
       } catch (ResourceAccessException e) {
           if (e.getCause() instanceof RestException) {
               throw (RestException) e.getCause();
           } else {
               throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
           }
       } catch (Exception e) {
           throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
       }


       return strResult;
   }

   @Override
   public String sendMailByEm(@Valid MailSVO mailSVO) throws RestException{
       // TODO Auto-generated method stub
       String           strResult   = "404";        // 일반적인 에러
       //AS-IS:이메일 전송전 인증 중복체크 TO-BE : 이메일발송 후 링크에서 체크
       EmployeeFindRVO  rvo         = null;//employessService.checkDupEmployeeMail(mailSVO.getCustEmail());

       // KSHOPSR-13611 임직원 인증 도메인 공통코드 관리 방식으로 변경
       CommCodeVO commCodeVO = new CommCodeVO();
       commCodeVO.setCodeGrpId("EMC_EXEMP_DOMAIN");

       List<CommCodeVO> codeList = new ArrayList<>();

       try {
           codeList = employessService.baseExempDmList();
       } catch (RestException e) {
           LOG.error(e.toString(), e.fillInStackTrace());
       }

       List<String> vaildEmailDomains = new ArrayList<String>();
       for(CommCodeVO vo : codeList) {
           vaildEmailDomains.add(vo.getCodeNm());
       }

       LOG.info("=== mailSVO.getCustEmail() : {}", mailSVO.getCustEmail());
       LOG.info("=== mailSVO.getCustEmail().indexOf(@) : {}", mailSVO.getCustEmail().indexOf("@"));
       LOG.info("=== mailSVO.getCustEmail() domain : {}",  mailSVO.getCustEmail().substring(mailSVO.getCustEmail().indexOf("@")+1) );

       if (!StringUtils.isEmpty(mailSVO.getCustEmail())) {
           if( mailSVO.getCustEmail().indexOf("@") >  -1) {
               if (!vaildEmailDomains.contains( mailSVO.getCustEmail().substring(mailSVO.getCustEmail().indexOf("@") +1 ))) {
                   strResult = "400"; /* 유효하지 않은 이메일 도메인 정보 */
               }
           }
       }

       if (!strResult.equals("400")) {
               strResult = sendMail(mailSVO);
       }
       return strResult;
   }

   @Override
   public String sendMailByJoin(CustomerJoinSVO customerJoinSVO) throws RestException{
       // TODO Auto-generated method stub
       CustomerFindSVO          customerFindSVO = new CustomerFindSVO();
       List<CustomerFindRVO>    listResult;
       MailSVO                  mailSVO         = new MailSVO<>();
       String                   strResult       = "404";        // 일반적인 에러

       try {

           BeanUtils.copyProperties(customerJoinSVO, customerFindSVO);
           listResult = customerService.findCustomerId(customerFindSVO);

	       	// sns 테이블도 조회하도록 수정했기 때문에 중복 데이터 삭제 처리
	       	List<CustomerFindRVO> result = new ArrayList<>();
	       	String cstId = "";

	       	for (CustomerFindRVO rvo : listResult) {
	       		if (!cstId.equals(rvo.getCustId())) {
	       			// 일반 회원
	       			if (!StringUtils.isEmpty(rvo.getWebMmrId()) && !"Y".equals(rvo.getAsIsSnsJoinYn())) {
	       				result.add(rvo);
	       			}
	       			cstId = rvo.getCustId();
	       		}
	       	}

           if (result != null && result.size() >0) {
               mailSVO.setCustId(result.get(0).getCustId());
               mailSVO.setWebMmrId(result.get(0).getWebMmrId());
               mailSVO.setCustEmail(customerJoinSVO.getCustEmail());
               mailSVO.setMailKnd("001");

               if (StringUtil.isEmpty(result.get(0).getCustNm())) {
                   mailSVO.setCustName(result.get(0).getCustEngNm());
               } else {
                   mailSVO.setCustName(result.get(0).getCustNm());
               }

               strResult = sendMail(mailSVO);
           }

       } catch (ResourceAccessException e) {
           if (e.getCause() instanceof RestException) {
               throw (RestException) e.getCause();
           } else {
               throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
           }
       } catch (Exception e) {
           throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
       }
       return strResult;
   }

   @Override
   public String sendMailBySnsJoin(CustomerJoinSVO customerJoinSVO) throws RestException{
       // TODO Auto-generated method stub
       CustomerRVO              rvo             = new CustomerRVO();
       MailSVO                  mailSVO         = new MailSVO<>();
       String                   strResult       = "404";        // 일반적인 에러

       try {

           rvo = customerService.searchCustomerByCstId(customerJoinSVO.getCustId());

           if (rvo != null) {
               mailSVO.setCustId(rvo.getCustId());
               mailSVO.setWebMmrId("");
               mailSVO.setCustEmail(customerJoinSVO.getCustEmail());
               mailSVO.setMailKnd("001");

               if (StringUtil.isEmpty(rvo.getCustNm())) {
                   mailSVO.setCustName(rvo.getCustEngNm());
               } else {
                   mailSVO.setCustName(rvo.getCustNm());
               }

               strResult = sendMail(mailSVO);
           }

       } catch (ResourceAccessException e) {
           if (e.getCause() instanceof RestException) {
               throw (RestException) e.getCause();
           } else {
               throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
           }
       } catch (Exception e) {
           throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
       }
       return strResult;
   }

   @Override
   public String sendMailByCuAuth(@Valid MailSVO mailSVO) throws RestException{
	   // TODO Auto-generated method stub

	   String strResult = "404";        // 일반적인 에러
	   CustomerRVO emailRvo = customerService.getEmailAuthInfo(mailSVO);

	   if(emailRvo != null) {
		   if((emailRvo.getSuccesAuthEmail()).equals(mailSVO.getCustEmail())) {
			   strResult = "400";
		   }else{
			   strResult = "500";
		   }
	   }else{

		   CustomerRVO rvo = customerService.checkDupCustomMailAuth(mailSVO.getCustEmail());

		   int emailAuthCode = new SecureRandom().nextInt(900000) + 100000;

		   if (rvo != null) {
			   // 중복된 메일이 존재함.
			   mailSVO.setMailKnd("020");
			   mailSVO.setData(rvo.getWebMmrId());
			   //mailSVO.setEmailAuthCode(Integer.toString(emailAuthCode));

			   //strResult = sendMail(mailSVO);

			   //if ("200".equals(strResult)) {
			   strResult = "300";
			   //}

		   } else {

			   CustomerRVO customerRVO = customerService.searchCustomer(mailSVO.getWebMmrId());

			   mailSVO.setMailKnd("019");
			   mailSVO.setEmailAuthCode(Integer.toString(emailAuthCode));
			   if(customerRVO != null) {
				   mailSVO.setCustName(customerRVO.getCustNm());
				   mailSVO.setEmail(mailSVO.getCustEmail());
			   }
			   strResult = sendMail(mailSVO);

			   if ("200".equals(strResult)) {
				   CustomerAuthEmailSVO customerAuthEmailSVO = new CustomerAuthEmailSVO();
				   customerAuthEmailSVO.setAuthCode(Integer.toString(emailAuthCode));
			       customerAuthEmailSVO.setCustEmail(mailSVO.getCustEmail());
			       customerAuthEmailSVO.setCustId(SessionUtil.getCstId());
			       customerAuthEmailSVO.setEmailAuthType(mailSVO.getEmailAuthType());
			       CommonUtil.setSystemId(customerAuthEmailSVO);

			       try {
			           RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/insertCustomerMailAuth", customerAuthEmailSVO, RestResponse.class, restUtil.getHeader())).getBody();
			            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
			                strResult = "200";
			            }
			        } catch (ResourceAccessException e) {
			            if (e.getCause() instanceof RestException) {
			                throw (RestException) e.getCause();
			            } else {
			                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
			            }
			        } catch (Exception e) {
			            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
			        }
			   }
		   }
	   }
	   return strResult;
   }

   @Override
   public String sendMailByEmailAuth(@Valid MailSVO mailSVO) throws RestException{
	   String strResult = "404";        // 일반적인 에러

	   int emailAuthCode = new SecureRandom().nextInt(900000) + 100000;
	   
	   /* 고객 정보 조회를 각 고객의 상태에 맞춰서 해야 한다. ARS , SNS, 일반 */
	   CustomerRVO customerRVO = customerService.searchCustomer(mailSVO.getWebMmrId());

	   mailSVO.setMailKnd("019");
	   mailSVO.setEmailAuthCode(Integer.toString(emailAuthCode));
	   if(customerRVO != null) {
		   mailSVO.setCustName(customerRVO.getCustNm());
		   mailSVO.setEmail(mailSVO.getCustEmail());
	   }
	   strResult = sendMail(mailSVO);

	   if ("200".equals(strResult)) {
		   CustomerAuthEmailSVO customerAuthEmailSVO = new CustomerAuthEmailSVO();
		   customerAuthEmailSVO.setAuthCode(Integer.toString(emailAuthCode));
	       customerAuthEmailSVO.setCustEmail(mailSVO.getCustEmail());
	       customerAuthEmailSVO.setCustId(SessionUtil.getCstId());
	       customerAuthEmailSVO.setEmailAuthType(mailSVO.getEmailAuthType());
	       CommonUtil.setSystemId(customerAuthEmailSVO);

	       try {
	           RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/insertCustomerMailAuth", customerAuthEmailSVO, RestResponse.class, restUtil.getHeader())).getBody();
	            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
	                strResult = "200";
	            }
	        } catch (ResourceAccessException e) {
	            if (e.getCause() instanceof RestException) {
	                throw (RestException) e.getCause();
	            } else {
	                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	            }
	        } catch (Exception e) {
	            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	        }
	   }
	   return strResult;
   }


   @Override
   public String emailAuthCancle(@Valid MailSVO mailSVO) throws RestException{
	   // TODO Auto-generated method stub
	   String strResult = "404";        // 일반적인 에러

	   CustomerAuthEmailSVO customerAuthEmailSVO = new CustomerAuthEmailSVO();
       customerAuthEmailSVO.setCustEmail(mailSVO.getCustEmail());
       customerAuthEmailSVO.setCustId(mailSVO.getCustId());
       CommonUtil.setSystemId(customerAuthEmailSVO);

	   CustomerAuthEmailRVO rvo = customerService.searchEmailAuthCustomer(customerAuthEmailSVO); //이메일 인증정보 조회

	   if (rvo != null) {

	       try {
	           RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/emailAuthCancle", customerAuthEmailSVO, RestResponse.class, restUtil.getHeader())).getBody();
	            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
	                strResult = "200";
	            }
	        } catch (ResourceAccessException e) {
	            if (e.getCause() instanceof RestException) {
	                throw (RestException) e.getCause();
	            } else {
	                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	            }
	        } catch (Exception e) {
	            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	        }
	   }
	   return strResult;
   }


   @Override
   public String emailAuthCodeConfirm(@Valid CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException{
	   // TODO Auto-generated method stub
	   String strResult = "404";        // 일반적인 에러

       CommonUtil.setSystemId(customerAuthEmailSVO);

       /*
       Date now = new Date();
       SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
       */
       //customerAuthEmailSVO.setEmail(customerAuthEmailSVO.getCustEmail());
	   CustomerAuthEmailRVO rvo = customerService.searchEmailAuthCustomer(customerAuthEmailSVO); //이메일 인증정보 조회

	   if (rvo != null) {
		   //LOG.debug("rvo.getAuthCode() = " + rvo.getAuthCode() + " / customerAuthEmailSVO.getEmailAuthCode() = " + customerAuthEmailSVO.getEmailAuthCode());
		   // 인증가능 횟수가 초과한 경우
		   if(rvo.getFailCnt() >= 5) {
			   return "600";
		   }
		   
		   if(rvo.getAuthCode().equals(customerAuthEmailSVO.getEmailAuthCode())) {

			   // 인증시간 3시간
			   try {
				   SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			       Date currentTime = new Date();
			       String current = sdf.format(currentTime);
			       Date nowTime = sdf.parse(current); //현재 시간
			       Date expireTime = sdf.parse(rvo.getExrDtm()); //메일 발송 3시간 후

				   if( nowTime.compareTo(expireTime) < 1 ) { // 인증시간 3시간안
					   RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/emailAuthCodeConfirm", customerAuthEmailSVO, RestResponse.class, restUtil.getHeader())).getBody();
					   if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
						   strResult = "200"; //성공
					   }
				   } else {
					   strResult = "400"; // 3시간 후 인증
				   }
		        } catch (ResourceAccessException e) {
		        	if (e.getCause() instanceof RestException) {
		                throw (RestException) e.getCause();
		            } else {
		                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		            }
		        } catch (Exception e) {
		            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		        }
		   } else { // 작성한 인증코드와 저장된 인증코드가 다를때
			   try {
				   customerAuthEmailSVO.setSnDtm(rvo.getSnDtm());
				   RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/updateUseEmailAuthFailCnt", customerAuthEmailSVO, RestResponse.class, restUtil.getHeader())).getBody();
				   if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
					   LOG.debug("인증코드 실패 건수 업데이트 성공 !!");
				   }
			   } catch(Exception e) {
				   LOG.debug("인증코드 실패 건수 업데이트 오류 :: "+ e.getMessage());
			   }
			   strResult = "300";
		   }
	   }else{
		   strResult = "500";
	   }

	   return strResult;
   }

   @Override
   public String pushEmailAuthConfirm(@Valid CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException{
	   // TODO Auto-generated method stub
	   String strResult = "404";        // 일반적인 에러

       CommonUtil.setSystemId(customerAuthEmailSVO);

	   CustomerAuthEmailRVO rvo = customerService.searchEmailAuthCustomer(customerAuthEmailSVO); //이메일 인증정보 조회

	   if (rvo != null) {
		   if(rvo.getAuthCode().equals(customerAuthEmailSVO.getEmailAuthCode())) {
			   try {
				   	RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/pushEmailAuthConfirm", customerAuthEmailSVO, RestResponse.class, restUtil.getHeader())).getBody();
				   	if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				   		strResult = "200"; //성공
						SessionUtil.setPushEmailYn("Y");
				   	}
			   } catch (ResourceAccessException e) {
				   if (e.getCause() instanceof RestException) {
					   throw (RestException) e.getCause();
				   } else {
					   throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
				   }
			   } catch (Exception e) {
				   throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
			   }
		   } else { // 작성한 인증코드와 저장된 인증코드가 다를때
			   strResult = "300";
		   }
	   } else { //이메일 발송 정보 데이터 없음
		   strResult = "500";
	   }
	   return strResult;
   }

   @Override
   public String customAdConfirm(@Valid CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException{
	   // TODO Auto-generated method stub
	   String strResult = "404";        // 일반적인 에러

       CommonUtil.setSystemId(customerAuthEmailSVO);

	   try {
		   	RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/customAdConfirm", customerAuthEmailSVO, RestResponse.class, restUtil.getHeader())).getBody();
		   	if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
		   		strResult = "200"; //성공
		   	}
	   } catch (ResourceAccessException e) {
		   if (e.getCause() instanceof RestException) {
			   throw (RestException) e.getCause();
		   } else {
			   throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		   }
	   } catch (Exception e) {
		   throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	   }

	   return strResult;
   }


    @Override
    public String ktGroupAdConfirm(@Valid CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException{
        // TODO Auto-generated method stub
        String strResult = "404";        // 일반적인 에러

        CommonUtil.setSystemId(customerAuthEmailSVO);

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/ktGroupAdConfirm", customerAuthEmailSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                strResult = "200"; //성공
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return strResult;
    }

   @Override
   public String authChangeId(@Valid CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException{
	   // TODO Auto-generated method stub
	   String strResult = "404";        // 일반적인 에러
	   
	   // KSHOPSR-7648 타인의 메일 주소 변경이 가능한 문제 대응 - 이미 인증 된 경우인지 체크
	   MailSVO mailSVO = new MailSVO();
	   mailSVO.setMailKnd("019");
	   mailSVO.setCustId(customerAuthEmailSVO.getCustId());
	   mailSVO.setCustName(customerAuthEmailSVO.getCustEmail()); // 이메일 인증 여부 체크를 위한 임의의 값으로 셋팅
	   mailSVO.setCustEmail(customerAuthEmailSVO.getCustEmail());
       CustomerRVO emailRvo = customerService.getEmailAuthInfo(mailSVO);

	   if(emailRvo != null) {
		   LOG.info("CSTID ======================================> " + customerAuthEmailSVO.getCustId());
	       CommonUtil.setSystemId(customerAuthEmailSVO);
	       
		   if((emailRvo.getSuccesAuthEmail()).equals(mailSVO.getCustEmail())) {
			   try {
		           RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/emailAuthIdUpdate", customerAuthEmailSVO, RestResponse.class, restUtil.getHeader())).getBody();
		            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
		                strResult = "200";
		            }
		        } catch (ResourceAccessException e) {
		            if (e.getCause() instanceof RestException) {
		                throw (RestException) e.getCause();
		            } else {
		                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		            }
		        } catch (Exception e) {
		            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		        }
		   }
	   }

	   return strResult;
   }
   
   @Override
   public RestResponse<?> rmdPrdRcvConfirm(@Valid CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException{
       // TODO Auto-generated method stub
       String strResult = "404";        // 일반적인 에러
       RestResponse<?> restResponse = new RestResponse<String>();
       
       CommonUtil.setSystemId(customerAuthEmailSVO);

       try {
           restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/rmdPrdRcvConfirm", customerAuthEmailSVO, RestResponse.class, restUtil.getHeader())).getBody();

       } catch (ResourceAccessException e) {
           if (e.getCause() instanceof RestException) {
               throw (RestException) e.getCause();
           } else {
               throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
           }
       } catch (Exception e) {
           throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
       }

       return restResponse;
   }
   
   @Override
   public RestResponse<?> rmdPrdRcvJoin(@Valid CustomerJoinSVO customerJoinSVO) throws RestException{
       // TODO Auto-generated method stub
	   CustomerFindSVO          customerFindSVO = new CustomerFindSVO();
       List<CustomerFindRVO>    listResult;
       CustomerAuthEmailSVO customerAuthEmailSVO	= new CustomerAuthEmailSVO();
       RestResponse<?> restResponse = new RestResponse<String>();
       String strResult = "404";        // 일반적인 에러
       
       CommonUtil.setSystemId(customerJoinSVO);
       try {
    	   BeanUtils.copyProperties(customerJoinSVO, customerFindSVO);
    	   listResult = customerService.findCustomerId(customerFindSVO);
           List<CustomerFindRVO> result = new ArrayList<>();
           String cstId = "";
    	
           for (CustomerFindRVO rvo : listResult) {
        	   if (!cstId.equals(rvo.getCustId())) {
    				// 일반 회원
    				//if (!StringUtils.isEmpty(rvo.getWebMmrId()) && !"Y".equals(rvo.getAsIsSnsJoinYn())) {
    					result.add(rvo);
    				//}				
    				cstId = rvo.getCustId();
    			}
           }
           if (result != null && result.size() >0) {
        	   LOG.info("====================cst_id_rmdPrdRcv : " + result.get(0).getCustId());
        	   LOG.info("====================getRmdPrdRcvYn : " + customerJoinSVO.getRmdPrdRcvYn());
        	   customerAuthEmailSVO.setCustId(result.get(0).getCustId());
        	   customerAuthEmailSVO.setRmdPrdRcvYn(customerJoinSVO.getRmdPrdRcvYn());
        	   restResponse = rmdPrdRcvConfirm(customerAuthEmailSVO);
           }
    	   
       }catch (ResourceAccessException e) {
           if (e.getCause() instanceof RestException) {
               throw (RestException) e.getCause();
           } else {
               throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
           }
       } catch (Exception e) {
           throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
       }
       return restResponse;
   }

	@Override
	public String orderDealSttEmail(PayTransVO payTransVO) throws RestException {
		RestResponse<?> restResponse = new RestResponse<String>();
	    String strResult = "404";
		
	    try {
	        restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/tax/orderDealSttEmail", payTransVO, RestResponse.class, restUtil.getHeader())).getBody();
	        if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                strResult = "200";
            }
	    } catch (ResourceAccessException e) {
	        if (e.getCause() instanceof RestException) {
	            throw (RestException) e.getCause();
	        } else {
	            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	        }
	    } catch (Exception e) {
	        throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	    }
	
	    return strResult;
	}
	
	@Override
	public RestResponse<?> emailUnsubscribe(@Valid CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException{
		RestResponse<?> restResponse = new RestResponse<>();
       
        CommonUtil.setSystemId(customerAuthEmailSVO);

        try {
        	restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/email/emailUnsubscribe", customerAuthEmailSVO, RestResponse.class, restUtil.getHeader())).getBody();
        } catch (ResourceAccessException e) {
        	if (e.getCause() instanceof RestException) {
        		throw (RestException) e.getCause();
        	} else {
        		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        	}
        } catch (Exception e) {
        	throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        
        return restResponse;
	}
	
	 @Override
	   public String sendPersnlInfoCllctNoty(CustomerJoinSVO customerJoinSVO) throws RestException{
	       // TODO Auto-generated method stub
	       CustomerRVO              rvo             = new CustomerRVO();
	       MailSVO                  mailSVO         = new MailSVO<>();
	       String                   strResult       = "404";        // 일반적인 에러

	       try {
	           
	           mailSVO.setSnsTpCd(customerJoinSVO.getSnsTpCd());
	           rvo = customerService.searchCustomerByCstId(customerJoinSVO.getCustId());

	           if (rvo != null) {
	               mailSVO.setCustId(rvo.getCustId());
	               mailSVO.setWebMmrId("");
	               mailSVO.setCustEmail(customerJoinSVO.getCustEmail() == null ? rvo.getCustEmail() : customerJoinSVO.getCustEmail());
	               mailSVO.setMailKnd("270");

	               if (StringUtil.isEmpty(rvo.getCustNm())) {
	                   mailSVO.setCustName(rvo.getCustEngNm());
	               } else {
	                   mailSVO.setCustName(rvo.getCustNm());
	               }
	               
	               LOG.info(">>>>> sendPersnlInfoCllctNoty 개인정보 수집 출처 안내 메일 전송 snsTpCd ({}) CustEmail ({})" , mailSVO.getSnsTpCd(), mailSVO.getCustEmail());
                   LOG.info(">>>>> sendPersnlInfoCllctNoty 개인정보 수집 출처 안내 메일 전송 CustEmail ({}) CustEmail ({})" , customerJoinSVO.getCustEmail(), rvo.getCustEmail());
                   
	               strResult = sendMail(mailSVO);
	           }
	           
	       } catch (ResourceAccessException e) {
	           if (e.getCause() instanceof RestException) {
	               throw (RestException) e.getCause();
	           } else {
	               throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	           }
	       } catch (Exception e) {
	           throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	       }
	       return strResult;
	   }
}
