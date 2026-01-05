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

package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.RestTemplateConfig;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.service.MypageService;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.EmployeeMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MessageMapper;
import com.kth.nkshop.emtc.cstord.api.service.EmployeeService;
import com.kth.nkshop.emtc.cstord.api.service.MailService;
import com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindRVO;
import com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindSVO;
import com.kth.nkshop.emtc.domain.cst.mail.MailSVO;
import com.kth.nkshop.emtc.domain.cst.message.SMSTemplateRVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;
import static com.kth.nkshop.emc.common.util.CodeConstants.*;

/**
 * [class 설명]
 *
 * @author jojosale99
 * @since 2019.02.25.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.02.25.    jojosale99        최초작성
 *      </pre>
 */

@Service
public class EmployeeServiceImpl implements EmployeeService {
    private static final Logger LOG = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    @Autowired
    private EmployeeMapper  employeeMapper;

    @Autowired
    MailService mailService;

    @Autowired
    MypageService mypageService;

    @Autowired
    private Aes256Cipher cipher;
    
    public static final String CUSTOMER_SMS_SENDER = "18998869";
    public static final String CUSTOMER_SMS_TEMPLATE_NO = "1149";
    public static final String CUSTOMER_SMS_TEMPLATE_NAME = "기존 계정 임직원 인증 중복 해제";
    
    /* Api 호출 URL */
    @Value("${api.bo.url}")
    private String boApiUrl;
    
    @Autowired
    private MessageMapper messageMapper;
    
    @Autowired
    private RestTemplate restTemplate;

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.EmployeeService#updateEmYn(com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindSVO)
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean updateEmYn(@Valid EmployeeFindSVO employeeFindSVO) throws RestException {
        // TODO Auto-generated method
 
        EmployeeFindRVO emFindRVO       = null;
        boolean         bResult         = false;
        String          deAuthCode      = "";
        String          deEamil         = "";

        deAuthCode  = cipher.decrypt(employeeFindSVO.getAuthCode());
        deEamil     = cipher.decrypt(employeeFindSVO.getEncodeEmail());

        if (CommonUtil.nvl(deAuthCode).contentEquals("") || CommonUtil.nvl(deEamil).contentEquals("")) {
            throw new RestException(HttpStatus.BAD_REQUEST, "복호화에 실패하였습니다.");
        } else if (!employeeFindSVO.getCustId().contentEquals(deAuthCode)) {
            throw new RestException(HttpStatus.BAD_REQUEST, "정상적인 인증값이 아닙니다.");
        }
        
        emFindRVO       = employeeMapper.getEmployeeExist(employeeFindSVO);

        if (null == emFindRVO) {
            throw new RestException(HttpStatus.BAD_REQUEST, "회원이 존재하지 않습니다.");
        } else if ("Y".contentEquals(emFindRVO.getWtwYn())){
            throw new RestException(HttpStatus.BAD_REQUEST, "이미 탈퇴한 회원입니다.");
        } else {
            
            employeeFindSVO.setEmYn("Y");
            employeeFindSVO.setEmail(deEamil);
            //TO-BE 중복이메일 체크
            EmployeeFindRVO emDupRVO = employeeMapper.getEmployeeExist2(employeeFindSVO);
            
            if(emDupRVO != null
                && !emDupRVO.getCustId().equals(employeeFindSVO.getCustId())//중복계정처리
                ) {
              //1. 기존계정 임직원해제
              EmployeeFindSVO emDupSVO = new EmployeeFindSVO();
              emDupSVO.setCustId(emDupRVO.getCustId());
              emDupSVO.setEmYn("N");
              emDupSVO.setEmail("");
              emDupSVO.setMdfprId(employeeFindSVO.getMdfprId());
              
              employeeMapper.updateEmYn(emDupSVO);
              //2. 해제안내문자메세지발송
              if(!StringUtil.isEmpty(emDupRVO.getCngTelno())) {
                bResult = sendSms(emDupRVO.getCngTelno(),deEamil);
              }
              
            }
          
            employeeMapper.updateEmYn(employeeFindSVO);

            /*임직원인경우 알림톡 수신불가 kshopsr-3131*/
            employeeMapper.updateOrdRcvInfo(employeeFindSVO);


            //현재 로그인한 계정일 경우 세션업데이트
            if(StringUtil.isNotEmpty(SessionUtil.getCstId()) && SessionUtil.getCstId().equals(employeeFindSVO.getCustId())) {
            	SessionUtil.setEmYn(YN_Y);
            	if(EXPO_MMR_CLSF_CD_003.equals(SessionUtil.getCstClsfCd()) && YN_Y.equals(SessionUtil.getEmYn())) {	
            		SessionUtil.setCstClsfCd("099");	// 노출회원유형 : 임직원 + 15요금제회원
            	}else {
            		SessionUtil.setCstClsfCd(EXPO_MMR_CLSF_CD_002);
            	}
            }
            
            bResult     = true;
        }
        /*
        } else if (!CommonUtil.nvl(emFindRVO.getEmEmailAddr()).contentEquals("")) {
            throw new RestException(HttpStatus.BAD_REQUEST, "임직원 중복가입 입니다.");
         */

        return bResult;
    }
     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.EmployeeService#searchEmployeeEmail(java.lang.String)
     */
    @Override
    public int getEmployeeEmailCnt(String email) throws RestException {

        return employeeMapper.searchEmEmailCnt(email);
    }

    @Override
    public EmployeeFindRVO searchEmployeeEmail(String email) throws RestException {

        return employeeMapper.searchEmEmail(email);
    }
     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.EmployeeService#withdrawal(com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindSVO)
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean withdrawal(@Valid EmployeeFindSVO employeeFindSVO) throws RestException {
        // TODO Auto-generated method

        EmployeeFindRVO emFindRVO       = null;
        boolean         bResult         = false;
        String          deAuthCode      = "";
        String          deEamil         = "";

        /*
            LOG.info("encrypt2 = " + cipher.encrypt("201902000066"));
            LOG.info("encrypt = " + test);
            LOG.info("encrypt2 = " + cipher.encrypt("201902210057"));
            LOG.info("decrypt = " + cipher.decrypt(test));

         * 201902210057 암호화 : AjzjF9vpACxsEfBs/DbYcQ==
         * test123@daum.net : 4P9ZsS2fI9ByAEShl35NG99ie6OvzQv/DvZTIX6lLRM=
        */

        //deAuthCode  = cipher.decrypt(URLDecoder.decode(employeeFindSVO.getAuthCode()));
        deEamil     = cipher.decrypt(URLDecoder.decode(employeeFindSVO.getEncodeEmail()));

        deAuthCode  = cipher.decrypt(employeeFindSVO.getAuthCode());
        deEamil     = cipher.decrypt(employeeFindSVO.getEncodeEmail());


        if (CommonUtil.nvl(deAuthCode).contentEquals("") || CommonUtil.nvl(deEamil).contentEquals("")) {
            throw new RestException(HttpStatus.BAD_REQUEST, "복호화에 실패하였습니다.");
        } else if (!employeeFindSVO.getCustId().contentEquals(deAuthCode)) {
            throw new RestException(HttpStatus.BAD_REQUEST, "정상적인 인증값이 아닙니다.");
        }

        /* 기존 메일 인증받은 계정의 임직원 인증을 삭제 및 삭제 메일 전송 */
        //deleteEmployessAuth(deEamil, employeeFindSVO.getMailStaticVO());
        deleteEmployessAuth(deEamil, employeeFindSVO);

        /* 본인인증 받은 메일로 임직원 인증 */
        emFindRVO       = employeeMapper.getEmployeeExist(employeeFindSVO);

        if (null == emFindRVO) {
            throw new RestException(HttpStatus.BAD_REQUEST, "회원이 존재하지 않습니다.");
        } else if ("Y".contentEquals(emFindRVO.getWtwYn())){
            throw new RestException(HttpStatus.BAD_REQUEST, "이미 탈퇴한 회원입니다.");
        } else {

            employeeFindSVO.setEmYn("Y");
            employeeFindSVO.setEmail(deEamil);

            employeeMapper.updateEmYn(employeeFindSVO);

            /*임직원인경우 알림톡 수신불가 kshopsr-3131*/
            employeeMapper.updateOrdRcvInfo(employeeFindSVO);


            //현재 로그인한 계정일 경우 세션업데이트
            if(StringUtil.isNotEmpty(SessionUtil.getCstId()) && SessionUtil.getCstId().equals(employeeFindSVO.getCustId())) {
            	SessionUtil.setEmYn(YN_Y);
            	if(EXPO_MMR_CLSF_CD_003.equals(SessionUtil.getCstClsfCd()) && YN_Y.equals(SessionUtil.getEmYn())) {	
            		SessionUtil.setCstClsfCd("099");	// 노출회원유형 : 임직원 + 15요금제회원
            	}else {
            		SessionUtil.setCstClsfCd(EXPO_MMR_CLSF_CD_002);
            	}
            }
            bResult     = true;
        }
        /*
        } else if (!CommonUtil.nvl(emFindRVO.getEmEmailAddr()).contentEquals("")) {
            throw new RestException(HttpStatus.BAD_REQUEST, "임직원 중복가입 입니다.");
         */

        return bResult;
    }
    /**
     * @param deEamil
     * @throws RestException
     */
    @Override
    public void deleteEmployessAuth(String deEamil, EmployeeFindSVO employeeFindSVO) throws RestException {
        if (!StringUtil.isEmpty(deEamil)) {
            EmployeeFindRVO rvo = searchEmployeeEmail(deEamil);
            EmployeeFindSVO svo = new EmployeeFindSVO();
            MailSVO<?> mailSVO  = new MailSVO();

            mailSVO.setStaticInfo(employeeFindSVO.getMailStaticVO());
            
            svo.setEmail("");
            svo.setEmYn("N");
            svo.setCustId(rvo.getCustId());
            svo.setMdfprId(employeeFindSVO.getMdfprId());

            // 기존에 인증받은 계정의 임직원 인증 삭제
            employeeMapper.updateEmYn(svo);

            // 삭제 안내 메일 전송
            mailSVO.setMailKnd("006");
            mailSVO.setCustName((StringUtil.isEmpty(rvo.getCustNm())) ? rvo.getCustEngNm(): rvo.getCustNm());
            mailSVO.setCustEmail(rvo.getEmailAddr());
            mailSVO.setCustId(rvo.getCustId());
            mailService.sendMail(mailSVO);
        }
    }
    
    @SuppressWarnings("unchecked")
    public Boolean sendSms(String phoneNo,String email) throws RestException {
        boolean                         status      = false;
        Map<String, Object>             resultMap   = new HashMap<>();
        HttpServletRequest              request      = CommonUtil.getHttpServletRequest();
        String                          strInstId    = ("EC".equals(DeviceUtil.getDevice(request))) ? "EC" : "MC";
        
        try {
            MultiValueMap<String, Object> mvMap = new LinkedMultiValueMap<String, Object>();
            
            SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate(CUSTOMER_SMS_TEMPLATE_NO);
            
            String sendMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA1$", mypageService.emailMasking(email));
            
            mvMap.add("MSG_TMPL_SEQ",    CUSTOMER_SMS_TEMPLATE_NO);
            mvMap.add("MSG_TMPL_NM",     CUSTOMER_SMS_TEMPLATE_NAME);
            mvMap.add("CALLBACK",        CUSTOMER_SMS_SENDER);
            mvMap.add("PHONE",           phoneNo);
            mvMap.add("MSG",             sendMsg);
            mvMap.add("INSTPR_ID",       strInstId);
            mvMap.add("MDFPR_ID",        strInstId);
            
            resultMap = restTemplate.postForObject(boApiUrl + "/message/workMsgSend", mvMap, Map.class);
            
            if (resultMap != null) {
                LOG.info("resultMap.get(success) : " + resultMap.get("success"));
                LOG.info("resultMap.get(errMessage) : " + resultMap.get("errMessage"));
            }

            if (resultMap != null && resultMap.get("success") != null && "true".equals(resultMap.get("success").toString())) {
                status = true;
            } 
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return status;
    }

}
