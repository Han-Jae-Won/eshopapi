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

import static com.kth.nkshop.emc.common.util.CodeConstants.YN_N;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;
import static com.kth.nkshop.emc.cstord.web.util.ServletUtil.getOriginHeader;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.RestUnwatchedException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.datacache.web.cst.RecentProductMgmt;
import com.kth.nkshop.emtc.cstord.api.service.MemberIntegrationService;
import com.kth.nkshop.emtc.domain.common.LoginLogRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginAppSVO;
import com.kth.nkshop.emtc.domain.cst.customer.*;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerInfoUpdateSVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoAddInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionPasswordCmpnRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserIdAvaliableSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserIntegrationTargetUserSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserLoginFailInitSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserPasswordResetSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserRVO;
import org.apache.commons.codec.DecoderException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.auth.JwtConfig;
import com.kth.nkshop.emc.common.auth.TokenService;
import com.kth.nkshop.emc.common.exception.CipherException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.EmailService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkSVO;
import com.kth.nkshop.emtc.domain.cst.mail.MailSVO;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerRMRKRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerRMRKSVO;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseRVO;
import com.kth.nkshop.emtc.domain.dsp.product.RecentProductSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanBzetRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanBzetSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentListWIthoutTemplateSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static com.kth.nkshop.emc.common.alliance.util.StringUtil.isEmpty;
import static com.kth.nkshop.emc.common.util.SessionUtil.getCheckAdltCrtf;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.02.08    yhmoon76        최초작성
 *
 * @since 2019.02.08
 */
@Service("CstCustomerServiceImpl")
public class CustomerServiceImpl implements CustomerService {

    private static final Logger LOG = LoggerFactory.getLogger(CustomerServiceImpl.class);
    private static final Logger loginLOG = LoggerFactory.getLogger("login.CustomerService");

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    /* Api 호출 URL */
    @Value("${api.bo.url}")
    private String boApiUrl;

    /* dsp 호출 URL */
    @Value("${api.dsp.url}")
    private String dspApiUrl;

    /* web.domain URL */
    @Value("${web.domain}")
    private String webDomain;
    
	/** 고객주문 API URL */
    @Value("${api.custord.url}")
    private String custordApiUrl;  
    
    @Value("${sms.hash.key}")
    private String smsHashKey;

    @Value("${ktm.bzet}")
    private String ktmBzetCode;

    @Value("${file.download.path}")
    private String filePath;

    @Autowired
    private RecentProductMgmt prodMgmt;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private EmailService emailService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private MemberIntegrationService memberIntegrationService;

    @Autowired
    public JwtUtil jwtUtil;

    @Autowired
    private JwtConfig jwtConfig;

    @Autowired
    private MessageSource messageSource;

    @Autowired
    protected Aes256Cipher aes256Cipher;

    @Autowired
    private RestTemplate restTemplate;

    public static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

    private final Map<String, CommInfoRVO> htmlCache = new ConcurrentHashMap<>();
    private final Map<String, Long> cacheTime = new ConcurrentHashMap<>();
    private static final long CACHE_TTL = 10 * 60 * 1000L; // 10분


    /**
     * @param webId
     * @return
     */
    @Override
    public CustomerRVO searchCustomer(String webId) throws RestException {
        CustomerRVO customerRVO = new CustomerRVO();

        try {
            RestResponse<CustomerRVO> restResponse = ((ResponseEntity<RestResponse<CustomerRVO>>) restUtil.sendGETRestFul(ordApiUrl + "/customer/search/" + webId, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                customerRVO = objectMapper.convertValue(restResponse.getData(), CustomerRVO.class);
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
        return customerRVO;
    }
    
    /**
     * @param webId
     * @return
     */
    @Override
    public CustomerRVO searchCustomer2(String webId) throws RestException {
        CustomerRVO customerRVO = new CustomerRVO();

        try {
            RestResponse<CustomerRVO> restResponse = ((ResponseEntity<RestResponse<CustomerRVO>>) restUtil.sendGETRestFul(ordApiUrl + "/customer/search2/" + webId, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                customerRVO = objectMapper.convertValue(restResponse.getData(), CustomerRVO.class);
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
        return customerRVO;
    }
    
    /**
     * @param webId
     * @return
     */
    @Override
    public List<CustomerRVO> searchCustomerList(String webId) throws RestException {
    	List<CustomerRVO> listCustomerRVO = null;

    	try {
    		RestResponse<List<CustomerRVO>> restResponse = ((ResponseEntity<RestResponse<List<CustomerRVO>>>) restUtil.sendGETRestFul(ordApiUrl + "/customer/searchList/" + webId, RestResponse.class, restUtil.getHeader())).getBody();

    		if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
    			listCustomerRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CustomerRVO>>(){});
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
    	return listCustomerRVO;
    }
    
    /**
     * @param webId
     * @return
     */
    @Override
    public List<CustomerRVO> searchCustomerListByWebId(String webId) throws RestException {
        List<CustomerRVO> listCustomerRVO = null;

        try {
            RestResponse<List<CustomerRVO>> restResponse = ((ResponseEntity<RestResponse<List<CustomerRVO>>>) restUtil.sendGETRestFul(ordApiUrl + "/customer/searchCustomerListByWebId/" + webId, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                listCustomerRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CustomerRVO>>(){});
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
        return listCustomerRVO;
    }
    
    /**
     * @param email
     * @return
     */
    @Override
    public List<CustomerRVO> searchCustomerEmailList(String email) throws RestException {
    	List<CustomerRVO> listCustomerRVO = null;

    	try {
    		RestResponse<List<CustomerRVO>> restResponse = ((ResponseEntity<RestResponse<List<CustomerRVO>>>) restUtil.sendGETRestFul(ordApiUrl + "/customer/searchEmailList/" + email, RestResponse.class, restUtil.getHeader())).getBody();

    		if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
    			listCustomerRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CustomerRVO>>(){});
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
    	return listCustomerRVO;
    }

    /**
     * @param webId
     * @return
     */
    @Override
    public List<CustomerFindRVO> findPhoneNo(String phoneNo) throws RestException {
    	List<CustomerFindRVO> listCustomerRVO = null;

    	try {
    		RestResponse<List<CustomerFindRVO>> restResponse = ((ResponseEntity<RestResponse<List<CustomerFindRVO>>>) restUtil.sendGETRestFul(ordApiUrl + "/customer/findPhoneNo/" + phoneNo, RestResponse.class, restUtil.getHeader())).getBody();

    		if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
    			listCustomerRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CustomerFindRVO>>(){});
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
    	return listCustomerRVO;
    }

    /**
     * @param webId
     * @return
     */
    @Override
    public CustomerRVO searchCustomerByCstId(String cstId) throws RestException {
        CustomerRVO             customerRVO = new CustomerRVO();
        CustomerFindCstIdSVO    svo         = new CustomerFindCstIdSVO();

        svo.setCstId(cstId);
        svo.setKtBzetCode(ktmBzetCode);

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchCustomerByCstId", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                customerRVO = objectMapper.convertValue(restResponse.getData(), CustomerRVO.class);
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

        return customerRVO;
    }

    @Override
    public CustomerRVO searchCustomerByCstId(CustomerSnsLinkRVO rvo) throws RestException {
        CustomerRVO             customerRVO = new CustomerRVO();
        CustomerFindCstIdSVO    svo         = new CustomerFindCstIdSVO();

        svo.setCstId(rvo.getCstId());
        svo.setLoginNoYn(rvo.getLoginNoYn());
        svo.setKtBzetCode(ktmBzetCode);
        if( "Y".equals(StringUtil.null2void(rvo.getTvCertYn()))) {
            svo.setLoginNoYn("Y");
        }

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchCustomerByCstId", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                customerRVO = objectMapper.convertValue(restResponse.getData(), CustomerRVO.class);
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

        return customerRVO;
    }


    /**
     * @param webId
     * @return
     */
    @Override
    public CustomerRVO findCustomer(CustomerFindCstIdSVO svo) throws RestException {
    	CustomerRVO             customerRVO = new CustomerRVO();

    	try {
    		RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/findCustomer", svo, RestResponse.class, restUtil.getHeader())).getBody();
    		if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
    			customerRVO = objectMapper.convertValue(restResponse.getData(), CustomerRVO.class);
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

    	return customerRVO;
    }

    @Override
    public Boolean msgAppDown(String phoneNo) throws RestException {
        // TODO Auto-generated method stub
        boolean                         status      = false;
        Map<String, Object>             resultMap   = new HashMap<>();
        String                          appDownUrl  = webDomain + "/custord/mc/customer/appDown";
        HttpServletRequest 				request 	 = CommonUtil.getHttpServletRequest();
        String							strInstId	 = (request != null && "EC".equals(DeviceUtil.getDevice(request))) ? "EC" : "MC";

        if (CommonUtil.nvl(phoneNo).contentEquals("")) {
            return false;
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON_UTF8);
            HttpEntity<Object> entity = new HttpEntity<Object>(headers);
            MultiValueMap<String, Object> mvMap = new LinkedMultiValueMap<String, Object>();

            mvMap.add("MSG_TMPL_SEQ",    "0148");
            mvMap.add("MSG_TMPL_NM",     "앱 다운로드 SMS. ");
            mvMap.add("SUBJECT",         "[KT알파 쇼핑] 모바일 APP 설치 안내");
            mvMap.add("CALLBACK",        "18998869");
            mvMap.add("DST_STD_REF_VAL", "");
            mvMap.add("PHONE",           phoneNo);
            mvMap.add("MSG",             "[KT알파 쇼핑] 모바일 APP 설치 안내드립니다. \r\n 아래 링크에서 다운로드 받고, 더 많은 혜택과 함께 하세요 \r\n\r\n " + appDownUrl);
            mvMap.add("INSTPR_ID",       strInstId);
            mvMap.add("MDFPR_ID",        strInstId);

            resultMap = restTemplate.postForObject(boApiUrl + "/message/workMsgSend", mvMap, Map.class);

            if(resultMap != null && resultMap.get("success") != null && !"true".equals(resultMap.get("success").toString())) {
                status = false;
            } else {
                status = true;
            }

        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }


        return status;
    }


    /**
     * @param phoneNO
     * @return
     */
    @Override
    public Boolean msgSend(String phoneNO) throws RestException {

        boolean                         status      = false;
        Map<String, Object>             resultMap   = new HashMap<>();
        String                          strAuthNum  = generateCertNumber(6);
        HttpServletRequest 				request 	 = CommonUtil.getHttpServletRequest();
        String							strInstId	 = (request != null && "EC".equals(DeviceUtil.getDevice(request))) ? "EC" : "MC";

        // 현재 문자가 전송되지 않음으로 000000 으로 하드 코딩한다.
        // String                          strAuthNum  = "000000";


        if (CommonUtil.nvl(phoneNO).contentEquals("")) {
            return false;
        }

        String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON_UTF8);

            HttpEntity<Object> entity = new HttpEntity<Object>(headers);

            MultiValueMap<String, Object> mvMap = new LinkedMultiValueMap<String, Object>();
 
            mvMap.add("BSC_SN_TP_CD",    "00");
            mvMap.add("MSG_TMPL_SEQ",    "0010");        // 인증 문자 메시지 템플릿
            mvMap.add("MSG_TMPL_NM",     "인증번호 SMS 발송");
            mvMap.add("CALLBACK",        "18998869");
            mvMap.add("DST_STD_REF_VAL", "");
            mvMap.add("PHONE",           phoneNO);
            mvMap.add("MSG",             "<#> [KT알파 쇼핑] 인증번호 [" + strAuthNum + "]를 입력해주세요. "+smsHashKey);
            mvMap.add("INSTPR_ID",       strInstId);
            mvMap.add("MDFPR_ID",        strInstId);

            resultMap = restTemplate.postForObject(boApiUrl + "/message/workMsgSend", mvMap, Map.class);

            LOG.info("msgSend phoneNO : {} resultMap : {}", phoneNO, resultMap != null ? resultMap.toString() : "null");

            if (resultMap != null && resultMap.get("success") != null && "true".equals(resultMap.get("success").toString())) {

                if (!webDomain.contains("kshop.co.kr")){
            		LOG.info("strAuthNum =" + strAuthNum);
                }
                status = true;
                SessionUtil.setSmsAuthNum(strAuthNum);
                SessionUtil.setSmsAuthPhone(phoneNO);
                SessionUtil.setSmsAuthCnt("0");
            }
            
        	// 테스트용
//            if (activeProfile.contentEquals("local")
//                    || activeProfile.contentEquals("dev")
//                    || activeProfile.contentEquals("tb")
//                    ) {
//                SessionUtil.setSmsAuthNum("000000");
//                SessionUtil.setSmsAuthPhone(phoneNO);
//                SessionUtil.setSmsAuthCnt("0");
//            }
            LOG.info("SessionUtil.getSmsAuthCnt() : "+SessionUtil.getSmsAuthCnt());
        } catch (Exception e) {
        	// 테스트용
            if (activeProfile.contentEquals("local")
                    || activeProfile.contentEquals("dev")
                    || activeProfile.contentEquals("tb")
                    ) {
                SessionUtil.setSmsAuthNum("000000");
                SessionUtil.setSmsAuthPhone(phoneNO);
                SessionUtil.setSmsAuthCnt("0");
            }
            LOG.info("exception SessionUtil.getSmsAuthCnt() : "+SessionUtil.getSmsAuthCnt());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }


        return status;
    }

    /**
     * @param phoneNO
     * @return
     */
	@Override
	public Boolean msgSendNotiTalk(String phoneNO) throws RestException {
		boolean                         status      = false;
        Map<String, Object>             resultMap   = new HashMap<>();
        String                          strAuthNum  = generateCertNumber(6);
        HttpServletRequest 				request 	 = CommonUtil.getHttpServletRequest();
        String							strInstId	 = ("EC".equals(DeviceUtil.getDevice(request))) ? "EC" : "MC";

        // 현재 문자가 전송되지 않음으로 000000 으로 하드 코딩한다.
        // String                          strAuthNum  = "000000";


        if (CommonUtil.nvl(phoneNO).contentEquals("")) {
            return false;
        }

        String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON_UTF8);

            HttpEntity<Object> entity = new HttpEntity<Object>(headers);

            MultiValueMap<String, Object> mvMap = new LinkedMultiValueMap<String, Object>();
            
            String msg = "[KT알파 쇼핑] 인증번호 [" + strAuthNum + "]";

            mvMap.add("BSC_SN_TP_CD",    "01");
            mvMap.add("MSG_TMPL_SEQ",    "0010");        // 인증 문자 메시지 템플릿
            mvMap.add("MSG_TMPL_NM",     "인증번호 SMS 발송");
            mvMap.add("CALLBACK",        "18998869");
            mvMap.add("DST_STD_REF_VAL", "");
            mvMap.add("PHONE",           phoneNO);
            mvMap.add("MSG",             msg);
            mvMap.add("INSTPR_ID",       strInstId);
            mvMap.add("MDFPR_ID",        strInstId);
            mvMap.add("FAILED_MSG",    msg); //알림톡 발송실패시 SMS발송 메세지.

            resultMap = restTemplate.postForObject(boApiUrl + "/message/workMsgSend", mvMap, Map.class);

            LOG.debug("phoneNO : {} resultMap : {}", phoneNO, resultMap != null ? resultMap.toString() : "null");

            if (resultMap != null && resultMap.get("success") != null && "true".equals(resultMap.get("success").toString())) {

                if (!webDomain.contains("kshop.co.kr")){
            		LOG.info("strAuthNum =" + strAuthNum);
                }
                status = true;
                SessionUtil.setSmsAuthNum(strAuthNum);
                SessionUtil.setSmsAuthPhone(phoneNO);
                SessionUtil.setSmsAuthCnt("0"); //발송 시 초기화 처리
            }

        	// 테스트용
            if (activeProfile.contentEquals("local")
                    || activeProfile.contentEquals("dev")
                    || activeProfile.contentEquals("tb")
                    ) {
                SessionUtil.setSmsAuthNum("000000");
                SessionUtil.setSmsAuthPhone(phoneNO);
                SessionUtil.setSmsAuthCnt("0");
            }
            LOG.info("SessionUtil.getSmsAuthCnt() : "+SessionUtil.getSmsAuthCnt());
        } catch (Exception e) {
        	// 테스트용
            if (activeProfile.contentEquals("local")
                    || activeProfile.contentEquals("dev")
                    || activeProfile.contentEquals("tb")
                    ) {
                SessionUtil.setSmsAuthNum("000000");
                SessionUtil.setSmsAuthPhone(phoneNO);
                SessionUtil.setSmsAuthCnt("0");
            }
            LOG.info("exception SessionUtil.getSmsAuthCnt() : "+SessionUtil.getSmsAuthCnt());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }


        return status;
	}

    /**
     * @param customerFindSVO
     * @return
     */
    @Override
    public List<CustomerFindRVO> findCustomerId(@Valid CustomerFindSVO customerFindSVO) throws RestException {
        List<CustomerFindRVO> rvos = new ArrayList<>();

        try {
            RestResponse<List<CustomerFindRVO>> restResponse = ((ResponseEntity<RestResponse<List<CustomerFindRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/findCustomerId/", customerFindSVO, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvos = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CustomerFindRVO>>(){});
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
        return rvos;
    }

    /**
     * @param customerFindSVO
     * @return
     */
    @Override
    public List<CustomerFindRVO> findCustomerIdForWithdrawal(@Valid CustomerFindSVO customerFindSVO) throws RestException {
        List<CustomerFindRVO> rvos = new ArrayList<>();

        try {
            RestResponse<List<CustomerFindRVO>> restResponse = ((ResponseEntity<RestResponse<List<CustomerFindRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/findCustomerIdForWithdrawal/", customerFindSVO, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvos = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CustomerFindRVO>>(){});
            }
        } catch (ResourceAccessException e) {
        	LOG.error("findCustomerIdForWithdrawal ERROR : {}", e.getMessage());
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
        	LOG.error("findCustomerIdForWithdrawal ERROR : {}", e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return rvos;
    }

    /**
     * @param customerFindSVO
     * @return
     */
    @Override
    public CustomerFindRVO findCustomerByCi(CustomerFindSVO customerFindSVO) throws RestException {
        CustomerFindRVO rvo = new CustomerFindRVO();

        try {
            RestResponse<CustomerFindRVO> restResponse = ((ResponseEntity<RestResponse<CustomerFindRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/findCustomerByCi", customerFindSVO, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<CustomerFindRVO>(){});
            }
        } catch (ResourceAccessException e) {
            LOG.error("findCustomerByCi ERROR : {}", e.getMessage());
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("findCustomerByCi ERROR : {}", e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return rvo;
    }

    /**
     * @param customerFindSVO
     * @return
     */
    @Override
    public List<CustomerFindRVO> findCustomerByCiForWithdrawal(CustomerFindSVO customerFindSVO) throws RestException {
        List<CustomerFindRVO> rvo = new ArrayList<>();

        try {
            RestResponse<List<CustomerFindRVO>> restResponse = ((ResponseEntity<RestResponse<List<CustomerFindRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/findCustomerByCiForWithdrawal", customerFindSVO, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getDataList(), new TypeReference<List<CustomerFindRVO>>(){});
            }
        } catch (ResourceAccessException e) {
            LOG.error("findCustomerByCiForWithdrawal ERROR : {}", e.getMessage());
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("findCustomerByCiForWithdrawal ERROR : {}", e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return rvo;
    }
    
    /**
     * @param customerFindSVO
     * @return
     */
    @Override
    public List<CustomerFindRVO> findCustomerTvMemDormantCheck(@Valid CustomerFindSVO customerFindSVO) throws RestException {
    	List<CustomerFindRVO> rvos = new ArrayList<>();
        try {
            RestResponse<List<CustomerFindRVO>> restResponse = ((ResponseEntity<RestResponse<List<CustomerFindRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/findCustomerTvMemDormantCheck/", customerFindSVO, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvos = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CustomerFindRVO>>(){});
            }
        } catch (ResourceAccessException e) {
        	LOG.error("findCustomerTvMemDormantCheck ERROR : {}", e.getMessage());
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
        	LOG.error("findCustomerTvMemDormantCheck ERROR : {}", e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return rvos;
    }
    /**
     * @param customerFindSVO
     * @return
     */
    @Override
    public List<CustomerFindRVO> idMasking(List<CustomerFindRVO> listRvo) {
        List<CustomerFindRVO> rvos = new ArrayList<>();
        //Pattern pattern = Pattern.compile(".{3}$");
        String          strId   = "";
        StringBuffer    sb      = new StringBuffer();

        for (CustomerFindRVO rvo : listRvo) {

            strId   = rvo.getWebMmrId();
            strId   = strId.substring(0, (strId.length() - 3));

            sb.append(strId).append("***");

            rvo.setWebMmrId(sb.toString());
            rvos.add(rvo);

            strId       = "";
            sb.setLength(0);
        }

        return rvos;
    }

    /** 탈퇴여부 체크
     * @param customerFindSVO
     * @return
     */
    @Override
    public Boolean checkWtw(List<CustomerFindRVO> listRvo) {
        boolean         bResult     = false;


        for (CustomerFindRVO rvo : listRvo) {
            if ("Y".equals(rvo.getWtwYn())) {
                bResult     = true;
                break;
            }
        }

        return bResult;
    }


    /**
     * @param customerJoinSVO
     * @return
     */
    @Override
    public String  joinCustomer(@Valid CustomerJoinSVO customerJoinSVO) throws RestException {
        //boolean status = false;
        String strCstId = "";

        CommonUtil.setSystemId(customerJoinSVO);

        HttpServletRequest 				request 	 = CommonUtil.getHttpServletRequest();
        String							strInstId	 = (request != null && "EC".equals(DeviceUtil.getDevice(request))) ? "EC" : "MC";

        if("EC".equals(strInstId)){
        	customerJoinSVO.setWebMmrInflxPtTpCd("EC");
        }else{
        	customerJoinSVO.setWebMmrInflxPtTpCd("MC");
        }

        // saId 값이 있고 그 값의 길이가 40을 넘을 경우는 오류이므로 후속 진행을 하지 않도록 처리 2022-09-30 by Andrew Kim
        if(null != customerJoinSVO.getSaid() && !"".equals(customerJoinSVO.getSaid())) {
            if(40 < customerJoinSVO.getSaid().length()) {
                LOG.warn("WARN : SAID 값이 잘못되었습니다.");
                return strCstId;
            }
        }

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/join", customerJoinSVO, RestResponse.class, getOriginHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                strCstId = objectMapper.convertValue(restResponse.getData(), new TypeReference<String>(){});
                LOG.info(">>>>> joinCustomer retrun cstId ({})" , strCstId);
                //status = true;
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
        //return status;
        return strCstId;
    }

    /**
     * @param customerSNSJoinSVO
     * @return
     */
    @Override
    public String joinSNSCustomer(@Valid CustomerSNSJoinSVO customerSNSJoinSVO) throws RestException {
        String strCstId = "";

        CommonUtil.setSystemId(customerSNSJoinSVO);

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/joinSNS", customerSNSJoinSVO, RestResponse.class, getOriginHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                strCstId = objectMapper.convertValue(restResponse.getData(), new TypeReference<String>(){});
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
        return strCstId;
    }

    /** 회원 탈퇴
     * @param customerDeleteSVO
     * @return
     */
    @Override
    public Boolean withdrawalSave(@Valid CustomerDeleteSVO customerDeleteSVO)  throws RestException {
        boolean status = false;

        CommonUtil.setSystemId(customerDeleteSVO);
        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/auth/deleteCustomerInfo", customerDeleteSVO, RestResponse.class, getOriginHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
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
        try {
                if (status) {

                    MailSVO mailSVO = new MailSVO<>();

                    mailSVO.setCustId(SessionUtil.getCstId());
                    mailSVO.setWebMmrId(SessionUtil.getCstWebId());
                    mailSVO.setCustName(SessionUtil.getCstNm());
                    mailSVO.setCustEmail(SessionUtil.getCstEmail());
                    mailSVO.setMailKnd("002");

                    switch (customerDeleteSVO.getWtwRsnCd()) {
                        case "01":
                            mailSVO.setData("상품품질불만");
                            break;
                        case "02":
                            mailSVO.setData("배송지연");
                            break;
                        case "03":
                            mailSVO.setData("교환/환불/반품불만");
                            break;
                        case "04":
                            mailSVO.setData("개인정보유출방지");
                            break;
                        case "10":
                            mailSVO.setData("기존회원중복가입");
                        default:
                            mailSVO.setData("기타");
                            break;
                    }

                    emailService.sendMail(mailSVO);
                }
        } catch(Exception e){
            LOG.error("SEND EMAIL ERROR : {}", e.getMessage());
        }


        return status;
    }

    public String generateCertNumber(int nCertNumLength ) {
        int    range   = (int)Math.pow(10,nCertNumLength);
        int    trim    = (int)Math.pow(10, nCertNumLength-1);
        int    result  = new SecureRandom().nextInt(range) + trim;

        if(result > range){
            result = result - trim;
        }

        return String.valueOf(result);
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.CustomerService#searchCustomerRMRK()
     */
    @Override
    public List<CustomerRMRKRVO> searchCustomerRMRK() throws RestException {
        List<CustomerRMRKRVO>       rvos    = new ArrayList<>();
        CustomerRMRKSVO             svo     = new CustomerRMRKSVO();


        svo.setCustId(SessionUtil.getCstId());
        svo.setRmrkTpCd("10"); // 관심정보

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/searchCustomerRMRK", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvos = objectMapper.convertValue(restResponse.getData(), ArrayList.class);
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

        return rvos;
    }

    /**
     * @param customerPCSVO
     * @return
     */
    @Override
    public RestResponse<?> updatePassword(@Valid CustomerPasswordChangeSVO customerPCSVO, HttpServletRequest request, HttpServletResponse response)  throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();

        CommonUtil.setSystemId(customerPCSVO);

        try {
            restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/changePassword", customerPCSVO, RestResponse.class, restUtil.getHeader())).getBody();
            LOG.debug("SessionUtil.getPassUpdateYn()="+SessionUtil.getPassUpdateYn());
            if(SessionUtil.getPassUpdateYn()) {
            	this.makeUpdatePasswordToken(request, response);
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        } finally {
        	SessionUtil.removePassUpdateKey();
        }

        return restResponse;
    }

    /**
     * 90일 비빌번호 변경 후 로그인을 시키기 위한 궁여지책 2020-06-19 NKSHOPEMC-127
     * @param response
     * @throws DecoderException
     * @throws CipherException
     * @throws UnsupportedEncodingException
     */
	private void makeUpdatePasswordToken(HttpServletRequest request, HttpServletResponse response) throws DecoderException, CipherException, UnsupportedEncodingException {

		String refreshToken = SessionUtil.getPassUpdateToken();
		
		// KSHOPSR-13071 이미 로그인되어 있는 경우 방어 처리 추가
        if(StringUtils.isEmpty(refreshToken)) {
        	refreshToken = jwtUtil.getRecentToken(request,"nkrt");
        	if(StringUtil.isNotEmpty(refreshToken)) {
	            LOG.info("[makeUpdatePasswordToken]### password updateToken is null");
	            
	            jwtUtil.makeAccessToken(refreshToken);
	
	            LOG.info("[makeUpdatePasswordToken]### already Login");
	
	            SessionUtil.removePassUpdateToken();
	            SessionUtil.removePassUpdateYn();
	            SessionUtil.removeIsPassUpdateAutoLogin();
	            
	            return;
            } else {
            	refreshToken = jwtUtil.getRecentToken(request,"nkrtPassUd");
            }
        }        
        
		String accessToken = jwtUtil.makeAccessToken(refreshToken);

		CommonUtil.setCookie(response, "nkat", accessToken, -1);
		CommonUtil.setCookie(response, "nkrt", refreshToken, -1);

		/*token expire time 검증 위한 로그*/
		try {
            if(refreshToken != null && refreshToken != "") {
                Claims rt_claims = Jwts.parser().setSigningKey(jwtConfig.getSecretKeyBytes()).parseClaimsJws(refreshToken).getBody();
                LOG.info("[makeUpdatePasswordToken]### RESULT - cst_id : {}_t  , expire time : {}",   jwtUtil.getUserId(refreshToken), rt_claims.getExpiration());
            }else {
                LOG.info("[makeUpdatePasswordToken]### refreshToken is null");
            }

		} catch (Exception ex) {
			LOG.error("[makeUpdatePasswordToken]### RESULT - cst_id : {}_t , token  is not valid cause=[{}] , token({}) ",  jwtUtil.getUserId(refreshToken), ex.getMessage() , refreshToken);
		}

		tokenService.writeRefreshToken(SessionUtil.getCstId(), refreshToken, SessionUtil.isPassUpdateAutoLogin()); // custId, rt
		
		// 유실 토큰용 쿠키 제거
		CommonUtil.removeCookie(response, "nkrtPassUd");
		
		SessionUtil.removePassUpdateToken();
		SessionUtil.removePassUpdateYn();
		SessionUtil.removeIsPassUpdateAutoLogin();
	}

    /**
     * @param customerPCSVO
     * @return
     */
    @Override
    public RestResponse<?> updateSaPassword(@Valid CustomerSettopPasswordSVO customerSPSVO)  throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();

        CommonUtil.setSystemId(customerSPSVO);

        try {
            restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/changeSaPassword", customerSPSVO, RestResponse.class, restUtil.getHeader())).getBody();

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

    /**
     * @param customerPCSVO
     * @return
     */
    @Override
    public RestResponse<?> resetPassword(@Valid CustomerPasswordResetSVO customerPCSVO)  throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();

        CommonUtil.setSystemId(customerPCSVO);

        try {
            restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/resetPassword", customerPCSVO, RestResponse.class, restUtil.getHeader())).getBody();

            if(SessionUtil.getSelfCertificationYn() != null && SessionUtil.getSelfCertificationYn().equals("Y")) {
                SessionUtil.setSelfCertificationYn(null);
            }
            SessionUtil.setGuestCstId(null);

            // 동일한 ID의 기쇼 실패카운트 초기화
            GiftiShowUserLoginFailInitSVO initSVO = new GiftiShowUserLoginFailInitSVO();
            initSVO.setUserId(customerPCSVO.getWebMmrId());
            memberIntegrationService.giftiShowLoginFailCntInit(initSVO);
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

    /**
     * @param customerSVO
     * @return
     */
    @Override
    public RestResponse<?> noChangePassword(CustomerSVO customerSVO, HttpServletRequest request, HttpServletResponse response)  throws RestException {
        RestResponse<?> restResponseNew = new RestResponse<>();

        CommonUtil.setSystemId(customerSVO);

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/noChangePassword", customerSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                restResponseNew.setResultCode(HttpStatus.OK.toString());
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        } finally {
        	SessionUtil.removePassUpdateKey();
        }
        return restResponseNew;
    }

    /**
     * 비밀번호 변경여부 체크일자 30일 뒤로 변경
     * @param customerSVO
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<Boolean> changePasswordModifyDtm(CustomerSVO customerSVO) throws RestException {
        RestResponse<Boolean> res = null;
        try {
            res = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/changePasswordModifyDtm", customerSVO, RestResponse.class, restUtil.getHeader())).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return res;
    }

    /**
     * @param customerJoinSVO
     * @return
     */
    @Override
    public Boolean combineJoin(@Valid CustomerJoinSVO customerJoinSVO)  throws RestException {
        boolean status = false;

        CommonUtil.setSystemId(customerJoinSVO);

        // 셋탑박스 아이디가 있으면서 길이가 40이 넘을 경우 복호화되지 않은 값으로 판단하여 복호화 처리 추가 2022-09-26 by Andrew Kim
        if(null != customerJoinSVO.getSaid() && !"".equals(customerJoinSVO.getSaid()) && 40 < customerJoinSVO.getSaid().length()) {
            LOG.warn("WARN : SAID값이 잘못되었습니다. - " + customerJoinSVO.getSaid());
            status = false;
        } else {

            try {
                RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/combineJoin", customerJoinSVO, RestResponse.class, restUtil.getHeader())).getBody();
                if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                    status = true;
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

        return status;
    }

    @Override
    public Boolean combineJoinSns(@Valid CustomerSNSJoinSVO svo)  throws RestException {
        boolean status = false;

        CommonUtil.setSystemId(svo);

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/combineJoinSns", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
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
        return status;
    }

    /**
     * @param customerJoinSVO
     * @return
     */
    @Override
    public Map<String, List<ClauseRVO>> getClauseList(@Valid ClauseListSVO svo) throws RestException {
        Map<String, List<ClauseRVO>> rvoMap = new HashMap<>();
        try {
            RestResponse<Map<String, List<ClauseRVO>>> restResponse = ((ResponseEntity<RestResponse<Map<String, List<ClauseRVO>>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/board/getClauseList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvoMap = objectMapper.convertValue(restResponse.getData(), new TypeReference<Map<String, List<ClauseRVO>>>() {});
                return rvoMap;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                List<ClauseRVO> rvoList = new ArrayList<>();
                ClauseRVO rvo = new ClauseRVO();
                if("200".equals(svo.getClusClsfCd())) {
                    rvo.setClusClsfCd("200");
                    rvo.setClusDtlClsfCd(svo.getClusDtlClsfCd());
                }else if("400".equals(svo.getClusClsfCd())) {
                    rvo.setClusClsfCd("400");
                }else {
                    rvo.setClusClsfCd("300");
                }
                rvoList.add(rvo);
                rvoMap.put("rvoList", rvoList);
                rvoMap.put("rvoDetail", null);
                return rvoMap;
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "이용약관 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    /** 이용약관
     * @param customerJoinSVO
     * @return
     */
    @Override
    public Map<String, List<ClauseRVO>> getClauseListByTerms()  throws RestException {
        ClauseListSVO   svo         = new ClauseListSVO();
        Map<String, List<ClauseRVO>> clusMap = new HashMap<>();

        svo.setClusClsfCd("200");
        svo.setClusDtlClsfCd("201");

        clusMap = getClauseList(svo);
        return clusMap;
    }

    /** 이용약관
     * @param clusDtlClsfCd
     * @param dlrYn
     * @return
     */
    @Override
    public Map<String, List<ClauseRVO>> getClauseListByTerms(String clusDtlClsfCd, String dmTpCd)  throws RestException {
        ClauseListSVO   svo         = new ClauseListSVO();
        Map<String, List<ClauseRVO>> clusMap = new HashMap<>();

        svo.setClusClsfCd("200");
        svo.setClusDtlClsfCd(clusDtlClsfCd);
        svo.setDmTpCd(dmTpCd);

        clusMap = getClauseList(svo);
        return clusMap;
    }

    /** 개인정보수집 안내
     * @param customerJoinSVO
     * @return
     */
    @Override
    public Map<String, List<ClauseRVO>> getClauseListByInfo()  throws RestException {
        ClauseListSVO   svo         = new ClauseListSVO();
        Map<String, List<ClauseRVO>> clusMap = new HashMap<>();

        svo.setClusClsfCd("100");
        svo.setClusDtlClsfCd("201");

        clusMap = getClauseList(svo);
        return clusMap;
    }

    /**
     * @param customerPasswordSVO
     * @return
     */
    @Override
    public Boolean verifyPassword(CustomerPasswordSVO customerPasswordSVO) throws RestException {
        boolean status = false;

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/verifyPassword", customerPasswordSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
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
        return status;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.CustomerService#addRecentProduct(java.lang.String, java.util.List)
     */
    @Override
    public boolean addRecentProduct(String cstId, List<RecentProductSVO> recentProductSVOList) throws RestException{
    	boolean result = false;
    	try {
    		result = prodMgmt.addRecentProductListNewKey(cstId, recentProductSVOList);
    	}catch(Exception e) {
    		throw new RestException(e.getMessage());
    	}
        return result;
    }

    /**
     * @param customerChnageNameSVO
     * @return
     */
    @Override
    public RestResponse<?> updateCstName(@Valid CustomerInfoUpdateSVO customerChnageNameSVO, CustomerRVO custRVO) throws RestException{
        RestResponse<?> restResponse = new RestResponse<>();

        CommonUtil.setSystemId(customerChnageNameSVO);

        try {
            restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/updateCstName", customerChnageNameSVO, RestResponse.class, getOriginHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                String          cstNm        = (StringUtils.isEmpty(customerChnageNameSVO.getCstEngName())) ? customerChnageNameSVO.getCstName() : customerChnageNameSVO.getCstEngName();
                SessionUtil.setCstNm(cstNm);

                SessionUtil.setCrtftelno(customerChnageNameSVO.getPhoneNo());
                SessionUtil.setBirthdate(customerChnageNameSVO.getBirthDay());

            }else{
                SessionUtil.setCstNm(custRVO.getCustNm());
                SessionUtil.setCstPhone(custRVO.getPhoneNo());
                SessionUtil.setCrtftelno(custRVO.getCrtfTelNo());
                SessionUtil.setBirthdate(custRVO.getBirDate());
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

        return restResponse;
    }

    /**
     * @param customerSVO
     * @return
     */
    @Override
    public RestResponse<?> updateIpinCiNo(@Valid CustomerSVO customerSVO) throws RestException{
        RestResponse<?> restResponse = new RestResponse<>();

        CommonUtil.setSystemId(customerSVO);

        try {

            restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/updateIpinCiNo", customerSVO, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                SessionUtil.setIpinCiYn("Y");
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

        return restResponse;
    }
    
    /**
     * @param cstRestoreSVO
     * @return
     */
    @Override
    public RestResponse<?> restoreCustomerInfo(CustomerRestoreSVO cstRestoreSVO) throws RestException{
        
        RestResponse<?> restResponse = new RestResponse<>();
        /*boolean status = false;*/

        CommonUtil.setSystemId(cstRestoreSVO);

        try {
            restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/restoreCustomerInfo", cstRestoreSVO, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            /*if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
            }*/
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

    /**
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @throws RestException
    * @see com.kth.nkshop.emc.common.util.UserInfoService#updateUserPwdErrCnt(java.lang.String)
    */
   @Override
   public int checkPassword(CustomerPasswordSVO svo) throws RestException {
       int             nErrCnt     = 0;

       CommonUtil.setSystemId(svo);
       try {
           RestResponse<Integer> restResponse = ((ResponseEntity<RestResponse<Integer>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/checkPassword/", svo, RestResponse.class, restUtil.getHeader())).getBody();

           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
               nErrCnt     = restResponse.getData().intValue();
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

       return nErrCnt;

   }

   @Override
   public String isLockCutomer(CustomerRVO rvo) throws RestException{

    String  strAbleLoginDate    = "";
    int     nErrCnt             = rvo.getPwdErrCnt();

    if (nErrCnt >= 10) {
        Timestamp nowTimestamp      = new Timestamp(System.currentTimeMillis());
        Timestamp lastLoginFailDate = new Timestamp(rvo.getMdfDtm().getTime());
        SimpleDateFormat sdf        = new SimpleDateFormat("hh시 mm분", Locale.getDefault());

        long diff = nowTimestamp.getTime() - lastLoginFailDate.getTime();
        long min =  diff / (1000 * 60);

        if(min < 30){
            strAbleLoginDate    = sdf.format(rvo.getAbleLoginDtm());
        } 
        // 30분 초과 시 패스워드 에러 카운트 초기화
		else {
			CustomerPwdErrSVO   svo     = new CustomerPwdErrSVO();
			
			svo.setInitYn("Y");
			svo.setWebMmrId(rvo.getWebMmrId());
			CommonUtil.setSystemId(svo);
			
			this.updateUserPwdErrCnt(svo);
		}
    }

    return strAbleLoginDate;
   }
   	
	public int updateUserPwdErrCnt(CustomerPwdErrSVO svo) throws RestException {
		int nErrCnt = 0;
		
		try {
			RestResponse<Integer> restResponse = ((ResponseEntity<RestResponse<Integer>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/updatePasswordErrCnt/", svo, RestResponse.class, restUtil.getHeader())).getBody();
			
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				nErrCnt     = restResponse.getData().intValue();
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
		
		return nErrCnt;
	}

   /**
    * @param webId
    * @return
    */
   @Override
   public boolean updateAdultYn(String cstId) throws RestException {

       boolean status = false;

       CustomerFindCstIdSVO    svo         = new CustomerFindCstIdSVO();

       svo.setCstId(cstId);

       CommonUtil.setSystemId(svo);

       try {
           RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/updateAdultYn", svo, RestResponse.class, restUtil.getHeader())).getBody();
           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
               status   = true;

               SessionUtil.setAdltCrtfYn("Y");
               SessionUtil.setAdltCrtfDtm(DateUtil.getToday("yyyyMMdd"));
               SessionUtil.setAdltCrtfFlag("Y");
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

       return status;
   }

   @Override
   public RestResponse<?> mergeSaid(@Valid SaidUpdateSVO svo) throws RestException {

	   RestResponse<?> restResponse = new RestResponse<>();

	   CommonUtil.setSystemId(svo);

	   if (!StringUtils.isEmpty(SessionUtil.getCstId())) {

		   svo.setCstId(SessionUtil.getCstId());

		   // 임시 비밀번호 4자리 설정
		   String sapw = generateCertNumber(4);
		   svo.setSapw(sapw);

           // 셋탑박스 아이디가 있으면서 길이가 40이 넘을 경우 복호화되지 않은 값으로 판단하여 복호화 처리 추가 2022-09-26 by Andrew Kim
           if(null != svo.getSaid() && !"".equals(svo.getSaid())) {
               if(40 < svo.getSaid().length()) {
                   LOG.warn("WARN : SAID값이 잘못되었습니다.");
                   restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
                   restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
                   restResponse.setResultMessage("SAID값이 잘못되었습니다.");
               } else {
                   try {
                       restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/mergeSaid", svo, RestResponse.class, restUtil.getHeader())).getBody();

                       if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                           // 임시 비밀번호 설정
                           CustomerRVO     rvo = this.searchCustomerByCstId(SessionUtil.getCstId());

                           msgSettopPwSend(rvo.getPhoneNo(), sapw);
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
           } else {
               LOG.warn("WARN : SAID 값이 없습니다.");
               restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
               restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
               restResponse.setResultMessage("SAID값이 없습니다.");
           }
	   }

	   return restResponse;
   }

	/**
    * @param phoneNO
    * @return
    */
	public Boolean msgSettopPwSend(String phoneNO, String strAuthNum) throws RestException {

       boolean                         status      = false;
       Map<String, Object>             resultMap   = new HashMap<>();
       HttpServletRequest 				request 	 = CommonUtil.getHttpServletRequest();
       String							strInstId	 = (request != null && "EC".equals(DeviceUtil.getDevice(request))) ? "EC" : "MC";

       if (CommonUtil.nvl(phoneNO).contentEquals("")) {
           return false;
       }

       String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));

       try {
           HttpHeaders headers = new HttpHeaders();
           headers.setContentType(MediaType.APPLICATION_JSON_UTF8);

           HttpEntity<Object> entity = new HttpEntity<Object>(headers);

           MultiValueMap<String, Object> mvMap = new LinkedMultiValueMap<String, Object>();

           // 테스트용
           if (activeProfile.contentEquals("stage")) {
               mvMap.add("MSG_TMPL_SEQ",    "0163");
           } else {
               mvMap.add("MSG_TMPL_SEQ",    "0164");
           }
           mvMap.add("MSG_TMPL_NM",     "임시셋탑 비밀번호 안내");
           mvMap.add("CALLBACK",        "18998869");
           mvMap.add("DST_STD_REF_VAL", "");
           mvMap.add("PHONE",           phoneNO);
           mvMap.add("MSG",             "[KT알파 쇼핑]임시 설정된 셋탑 비밀번호는  [" + strAuthNum + "] 입니다.");
           mvMap.add("INSTPR_ID",       strInstId);
           mvMap.add("MDFPR_ID",        strInstId);

           resultMap = restTemplate.postForObject(boApiUrl + "/message/workMsgSend", mvMap, Map.class);

           LOG.debug("phoneNO : {} resultMap : {}", phoneNO, resultMap != null ? resultMap.toString() : "null");

           if (resultMap != null && resultMap.get("success") != null && "true".equals(resultMap.get("success").toString())) {
               if (!webDomain.contains("kshop.co.kr")){
           		LOG.info("strAuthNum =" + strAuthNum);
               }
               status = true;
           }
       } catch (Exception e) {
           throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
       }

       return status;
	}





	/**
	* @param cstRestoreSVO
	* @return
	*/
	@Override
	public RestResponse<String> searchBlockCustomer(CustomerSVO svo) throws RestException{
		RestResponse<String> restResponse = new RestResponse<>();

        try {
            restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchBlockCustomer", svo, RestResponse.class, restUtil.getHeader())).getBody();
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

	/**
	* @param CustomerNickNameSVO
	* @return
	*/
	public RestResponse<?> insertCustomerNickName(CustomerNickNameSVO svo) throws RestException{
		RestResponse<?> restResponse = new RestResponse<String>();

		CommonUtil.setSystemId(svo);

		try {
            restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/insertCustomerNickName", svo, RestResponse.class, restUtil.getHeader())).getBody();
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

	/**
	 * 닉네임 중복 체크 및 유효성 체크
	 */
	public RestResponse<?> checkNickName(CustomerNickNameSVO svo) throws RestException{
		RestResponse<?> restResponse = new RestResponse<String>();

		CommonUtil.setSystemId(svo);

		try {
            restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/checkNickName", svo, RestResponse.class, restUtil.getHeader())).getBody();

            if("816".equals(restResponse.getResultCode())) {
            	restResponse.setResultMessage("닉네임 길이는 30byte입니다.");
            }

        	if("817".equals(restResponse.getResultCode())) {
        		restResponse.setResultMessage("닉네임에 특수문자가 포함되어 있습니다.(영/한/숫자만가능)");
        	}

        	if("818".equals(restResponse.getResultCode())) {
        		restResponse.setResultMessage("닉네임에 욕설이 포함되어 있습니다.");
        	}

        	if("815".equals(restResponse.getResultCode())) {
        		restResponse.setResultMessage("중복된 닉네임입니다.");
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

        return restResponse;
	}

	public CustomerUseLmtRVO searchCustomerUseLmt(CustomerUseLmtSVO svo) throws RestException{
		CustomerUseLmtRVO rvo = new CustomerUseLmtRVO();

		CommonUtil.setSystemId(svo);
        try {
        	RestResponse<CustomerUseLmtRVO> restResponse = ((ResponseEntity<RestResponse<CustomerUseLmtRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchCustomerUseLmt", svo, RestResponse.class, restUtil.getHeader())).getBody();
        	if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<CustomerUseLmtRVO>(){});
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

        return rvo;
	}

    public RestResponse<?> updateCustomerMktAgree(CustomerMktAgreeSVO svo) throws RestException {
        RestResponse<?> restResponse = new RestResponse<String>();
        
        CommonUtil.setSystemId(svo);
        
        try {
            restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/updateCustomerMktAgree", svo, RestResponse.class, restUtil.getHeader())).getBody();
            
            SessionUtil.setMktAgreeYn(svo.getMktAgreeYn());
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

    /**
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
     * @throws ViewException
    * @see com.kth.nkshop.emc.cstord.web.service.EmployessService#sendMail(com.kth.nkshop.emtc.domain.cst.employee.EmployeeMailSVO)
    */
   @Override
   public CustomerRVO checkDupCustomMailAuth(String email) throws RestException{
       // TODO Auto-generated method stub
       CustomerRVO rvo = new CustomerRVO();
       CustomerAuthEmailSVO customerAuthEmailSVO = new CustomerAuthEmailSVO();
       customerAuthEmailSVO.setEmail(email);
       CommonUtil.setSystemId(customerAuthEmailSVO);

       try {
           RestResponse<CustomerRVO> restResponse = ((ResponseEntity<RestResponse<CustomerRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/checkDupCustomMailAuth", customerAuthEmailSVO, RestResponse.class, restUtil.getHeader())).getBody();
           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<CustomerRVO>() {});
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
       return rvo;
   }


   /**
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
     * @throws ViewException
    * @see com.kth.nkshop.emc.cstord.web.service.EmployessService#sendMail(com.kth.nkshop.emtc.domain.cst.employee.EmployeeMailSVO)
    */
   @Override
   public CustomerAuthEmailRVO searchEmailAuthCustomer(CustomerAuthEmailSVO svo) throws RestException{
       // TODO Auto-generated method stub
	   CustomerAuthEmailRVO rvo = new CustomerAuthEmailRVO();
	   CommonUtil.setSystemId(svo);

	   try {
		   RestResponse<CustomerAuthEmailRVO> restResponse = ((ResponseEntity<RestResponse<CustomerAuthEmailRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchEmailAuthCustomer", svo, RestResponse.class, restUtil.getHeader())).getBody();
		   if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
               rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<CustomerAuthEmailRVO>(){});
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

       return rvo;
   }


   /**
    * @param CustomerAuthEmailSVO
    * @return
    */
   @Override
   public RestResponse<?> updateCustEmailAuthYn(CustomerAuthEmailSVO svo) throws RestException {

	   RestResponse<?> restResponse = new RestResponse<String>();

	   CommonUtil.setSystemId(svo);

       try {
           restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/updateCustEmailAuthYn", svo, RestResponse.class, restUtil.getHeader())).getBody();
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


   /**
    * @param CustomerAuthEmailSVO
    * @return
    */
   @Override
   public RestResponse<?> updateUseEmailAuthYn(CustomerAuthEmailSVO svo) throws RestException {

	   RestResponse<?> restResponse = new RestResponse<String>();

	   CommonUtil.setSystemId(svo);

       try {
           restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/updateUseEmailAuthYn", svo, RestResponse.class, restUtil.getHeader())).getBody();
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

   /**
    * @param CustomerAuthEmailSVO
    * @return
    */
   @Override
   public RestResponse<?> updateCustIDChange(CustomerAuthEmailSVO svo) throws RestException {

	   RestResponse<?> restResponse = new RestResponse<String>();

	   CommonUtil.setSystemId(svo);

       try {
           restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/updateCustIDChange", svo, RestResponse.class, restUtil.getHeader())).getBody();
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

   /**
    * @param CustomerAuthEmailSVO
    * @return
    */
   @Override
   public RestResponse<?> updateCustEmailChange(CustomerAuthEmailSVO svo) throws RestException {

	   RestResponse<?> restResponse = new RestResponse<String>();

	   CommonUtil.setSystemId(svo);

       try {
           restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/updateCustEmailChange", svo, RestResponse.class, restUtil.getHeader())).getBody();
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

   /**
	* @param CustomerNickNameSVO
	* @return
	*/
	public RestResponse<?> updateNickName(CustomerNickNameSVO svo) throws RestException{
		RestResponse<?> restResponse = new RestResponse<String>();

		CommonUtil.setSystemId(svo);

		try {
           restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/updateNickName", svo, RestResponse.class, restUtil.getHeader())).getBody();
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


	/**
	* @param CustomerNickNameSVO
	* @return
	*/
	public RestResponse<?> deleteNickName(CustomerNickNameSVO svo) throws RestException{
		RestResponse<?> restResponse = new RestResponse<String>();

		CommonUtil.setSystemId(svo);

		try {
           restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/deleteNickName", svo, RestResponse.class, restUtil.getHeader())).getBody();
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

	/**
	* @param CustomerChangeEmailSVO
	* @return
	*/
	public RestResponse<?> updateEmailAddr(CustomerChangeEmailSVO svo) throws RestException{
		RestResponse<?> restResponse = new RestResponse<String>();

		CommonUtil.setSystemId(svo);

		try {
			restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/updateEmailAddr", svo, RestResponse.class, restUtil.getHeader())).getBody();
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

    /**
     * @param svo
     * @return
     */
    public RestResponse<?> searchPushEmailYn(CustomerChangeEmailSVO svo) throws RestException{
        RestResponse<?> restResponse = new RestResponse<String>();

        CommonUtil.setSystemId(svo);

        try {
            restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchPushEmailYn", svo, RestResponse.class, restUtil.getHeader())).getBody();

            if("200".equals(restResponse.getResultCode())){
                SessionUtil.setPushEmailYn(restResponse.getData().toString());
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

        return restResponse;
    }
	
    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emc.dsp.web.service.CustomerService#getCustomer(com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO)
    */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<CustomerRVO> getCustomer(CustomerFindCstIdSVO customerSvo) throws RestException {
        return (RestResponse<CustomerRVO>) restUtil.sendPOSTRestFul(custordApiUrl + "/customer/searchCustomerByCstId", customerSvo, RestResponse.class, restUtil.getHeader()).getBody();
    }	

	/**
	    * [메소드 설명]
	    * [params 설명]
	    * [return 설명]
	    * [throws 설명]
	     * @throws ViewException
	    * @see com.kth.nkshop.emc.cstord.web.service.EmployessService#sendMail(com.kth.nkshop.emtc.domain.cst.employee.EmployeeMailSVO)
	    */
	   @Override
	   public CustomerRVO getEmailAuthInfo(MailSVO mailSVO) throws RestException{
	       // TODO Auto-generated method stub
	       CustomerRVO rvo = new CustomerRVO();
	       CustomerAuthEmailSVO customerAuthEmailSVO = new CustomerAuthEmailSVO();
	       customerAuthEmailSVO.setCustId(mailSVO.getCustId());
	       customerAuthEmailSVO.setCustEmail(mailSVO.getCustEmail());
	       CommonUtil.setSystemId(customerAuthEmailSVO);

	       try {
	           RestResponse<CustomerRVO> restResponse = ((ResponseEntity<RestResponse<CustomerRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/getEmailAuthInfo", customerAuthEmailSVO, RestResponse.class, restUtil.getHeader())).getBody();
	           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
	            rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<CustomerRVO>() {});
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
	       return rvo;
	   }
	   
	   /* 휴면방지기간 설정 */
	   public RestResponse<?> updateChangeDormandy(@Valid CustomerSVO customerSVO) throws RestException {
	        RestResponse<?> restResponse = new RestResponse<String>();
	        CommonUtil.setSystemId(customerSVO);
	        
	        try {
	            restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/updateChangeDormandy", customerSVO, RestResponse.class, restUtil.getHeader())).getBody();
	            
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
	   
	   /* 개인통관고유부호 변경 설정 */
	   public RestResponse<?> upadteChangeUniPassNum(@Valid CustomerSVO customerSVO) throws RestException {
			// TODO Auto-generated method stub
			RestResponse<?> restResponse = new RestResponse<String>();
	        CommonUtil.setSystemId(customerSVO);
	        
	        try {
	            restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/upadteChangeUniPassNum", customerSVO, RestResponse.class, restUtil.getHeader())).getBody();
	            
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
	   
	   /* 개인통관고유부호 삭제 설정 */
	   public RestResponse<?> deleteChangeUniPassNum(@Valid CustomerSVO customerSVO) throws RestException {
			// TODO Auto-generated method stub
			RestResponse<?> restResponse = new RestResponse<String>();
	        CommonUtil.setSystemId(customerSVO);
	        
	        try {
	            restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/deleteChangeUniPassNum", customerSVO, RestResponse.class, restUtil.getHeader())).getBody();
	            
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

	   /**
	    * 개인통관고유부호 유효성 체크
	    */
	   public RestResponse<?> uniPassNumCheck(CustomerSVO svo) throws RestException{
	   	RestResponse<?> restResponse = new RestResponse<String>();
	   	CommonUtil.setSystemId(svo);
	   	try {
	   		restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/uniPassNumCheck", svo, RestResponse.class, restUtil.getHeader())).getBody();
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
	   
	   /* TV 비밀번호 설정 */
	   public RestResponse<?> updateTvMobilePassword(@Valid CustomerSettopPasswordSVO customerSPSVO) throws RestException{
			// TODO Auto-generated method stub
			RestResponse<?> restResponse = new RestResponse<String>();
		   	CommonUtil.setSystemId(customerSPSVO);

           // 셋탑박스 아이디가 있으면서 길이가 40이 넘을 경우 복호화되지 않은 값으로 판단하여 복호화 처리 추가 2022-09-26 by Andrew Kim
           if(null != customerSPSVO.getSaid() && !"".equals(customerSPSVO.getSaid()) && 40 < customerSPSVO.getSaid().length()) {
               LOG.warn("WARN : SAID값이 잘못되었습니다. - " + customerSPSVO.getSaid());
               restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
               restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
               restResponse.setResultMessage("SAID값이 잘못되었습니다.");
           } else {

               try {
                   restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/updateTvMobilePassword", customerSPSVO, RestResponse.class, restUtil.getHeader())).getBody();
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

		   	return restResponse;
		}
	   
	   /**
        * @param customerFindSVO
        * @return
        */
       @Override
       public List<CustomerRVO> searchCustomerTv(@Valid CustomerTvSVO   customerTvSVO) throws RestException {
           List<CustomerRVO> rvos = new ArrayList<>();

           try {
               RestResponse<List<CustomerRVO>> restResponse = ((ResponseEntity<RestResponse<List<CustomerRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchCustomerTv/", customerTvSVO, RestResponse.class, restUtil.getHeader())).getBody();

               if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                   rvos = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CustomerRVO>>(){});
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
           return rvos;
       }
       
       /**
        * [메소드 설명]
        * [params 설명]
        * [return 설명]
        * [throws 설명]
        * @throws RestException
        * @see com.kth.nkshop.emc.common.util.UserInfoService#updateUserPwdErrCnt(java.lang.String)
        */
       @Override
       public int searchTvPwCnt(CustomerTvSVO svo) throws RestException {
           int             cnt     = 0;

           try {
               RestResponse<Integer> restResponse = ((ResponseEntity<RestResponse<Integer>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchTvPwCnt/", svo, RestResponse.class, restUtil.getHeader())).getBody();

               if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                   cnt     = restResponse.getData().intValue();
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

           return cnt;

       }
       
       /**
        * @param svo
        * @return
        */
       @Override
       public CustomerRVO searchInvldCustomer(CustomerSVO svo) throws RestException {
           CustomerRVO customerRVO = new CustomerRVO();

           try {
               RestResponse<CustomerRVO> restResponse = ((ResponseEntity<RestResponse<CustomerRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchInvldCustomer/", svo, RestResponse.class, restUtil.getHeader())).getBody();

               if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                   customerRVO = objectMapper.convertValue(restResponse.getData(), CustomerRVO.class);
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
           return customerRVO;
       }

        public RestResponse<Boolean> chkAge15(CustomerSVO svo) throws RestException{
            RestResponse<Boolean> restResponse = new RestResponse<Boolean>();

            try {
                restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/chkAge15", svo, RestResponse.class, restUtil.getHeader())).getBody();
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
        
        /**
         * @param svo
         * @return
         */
        @Override
        public CustomerRVO searchCstLevel(CustomerSVO svo) throws RestException {
            CustomerRVO rvo = null;

            try {
                RestResponse<CustomerRVO> restResponse = ((ResponseEntity<RestResponse<CustomerRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchCstLevel/", svo, RestResponse.class, restUtil.getHeader())).getBody();

                if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                    rvo = objectMapper.convertValue(restResponse.getData(), CustomerRVO.class);
                    
                    LOG.info(">>>>> CustNm({}) GnrTpCd({})  BirDate({})  CustLevelTpCd({})  CustLevelTpNm({})  StdYymm({})  NordAmt({})  NordQty({}) DdlBgnYymm({})  DdlClYymm({})",  
                            rvo.getCustNm(), rvo.getGnrTpCd(), rvo.getBirDate(), rvo.getCustLevelTpCd(), rvo.getCustLevelTpNm(), rvo.getStdYymm(), rvo.getNordAmt(), rvo.getNordQty(), rvo.getDdlBgnYymm(), rvo.getDdlClYymm());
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
            return rvo;
        }
        
        /**
         * @param svo
         * @return
         */
        @Override
        public CustomerRVO searchFrcCstLevel(CustomerSVO svo) throws RestException {
            CustomerRVO rvo = new CustomerRVO();
            List<CustomerRVO> list = null;

            try {

                RestResponse<List<CustomerRVO>> restResponse = ((ResponseEntity<RestResponse<List<CustomerRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchFrcCstLevel/", svo, RestResponse.class, restUtil.getHeader())).getBody();

                if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                    list = objectMapper.convertValue(restResponse. getData(), new TypeReference<List<CustomerRVO>>(){});
                    for(int i=0; i<list.size(); i++) {
                        if(list.get(i).getNxtYymmYn().equalsIgnoreCase("Y")){ // 익월 등급만 
                            rvo.setFrcStdYymm(list.get(i).getFrcStdYymm());
                            rvo.setFrcCustLevelTpCd(list.get(i).getFrcCustLevelTpCd());
                            rvo.setFrcDdlBgnYymm(list.get(i).getFrcDdlBgnYymm());
                            rvo.setFrcDdlClYymm(list.get(i).getFrcDdlClYymm());
                            rvo.setNordAmt(list.get(i).getNordAmt());
                            rvo.setNordQty( list.get(i).getNordQty() < 0 ? 0 : list.get(i).getNordQty() );
                            rvo.setNxtYymmYn(list.get(i).getNxtYymmYn());
                            rvo.setAchvCustLevelTpNm(list.get(i).getAchvCustLevelTpNm());
                            if(!isEmpty(list.get(i).getNxtInfo())) {
                                String nxtInfo = list.get(i).getNxtInfo();
                                String[] nxtInfoList = nxtInfo.split(",");
                                if(nxtInfoList.length > 3) {
                                    rvo.setFrcCustLevelTpCd(nxtInfoList[1]);
                                    rvo.setFrcCustLevelTpNm(nxtInfoList[2]);
                                    rvo.setFrcReqNordQty(Integer.parseInt(nxtInfoList[3]));
                                    rvo.setFrcReqNordAmt(BigDecimal.valueOf(Integer.parseInt(nxtInfoList[4])));
                                } else {
                                    rvo.setFrcCustLevelTpCd(nxtInfoList[1]);
                                    rvo.setFrcCustLevelTpNm(nxtInfoList[2]);
                                }
                            }
                        }                                
                    }
                    LOG.info(">>>>> FrcStdYymm({}) FrcCustLevelTpCd({}) tFrcDdlBgnYymm({}) FrcDdlClYymm({}) NordAmt({}) NordQty({}) NxtYymmYn({})", 
                    rvo.getFrcStdYymm(), rvo.getFrcCustLevelTpCd(), rvo.getFrcDdlBgnYymm(), rvo.getFrcDdlClYymm(), rvo.getNordAmt(), rvo.getNordQty(), rvo.getNxtYymmYn() );
                    
                    String frcCstLvSts = ""; /* 1: 패밀리,  2: 실버, 3: 골드  ex) {최신등급}{예상등급} 형식 13, 22 */
                    
//                    // 세션에 최신등급 정보가 없다면, 조회 함
//                    if (CommonUtil.nvl(SessionUtil.getCstGdTpCd()).contentEquals("")) {
//                        CustomerRVO tmpRvo = null;
//                        tmpRvo = searchCstLevel(svo);
//                        SessionUtil.setCstGdTpCd(tmpRvo.getCustLevelTpCd());
//                    }
//
//                    /*
//                     * 조회 된 예상 순주문 금액(건수)를 이용해서 예상 고객 등급 코드와 이름을 설정
//                    * 골드(최근 6개월 2회 * 10만원 이상) , 실버(최근 6개월 1회 * 5만원 이상) , 패밀리 (최근 6개월 5만원미만 & 구매이력 X)
//                    * BigDecimal 비교 - 같을경우 0 , 피 비교대상이 클경우 -1, 작을경우 1
//                    */
//                    if( rvo.getNordQty() > 1 &&  rvo.getNordAmt().compareTo(new BigDecimal(100000))  >=  0 ) {
//                        rvo.setFrcCustLevelTpCd("111");
//                        rvo.setFrcCustLevelTpNm("GOLD");
//                    }else if(rvo.getNordQty() > 0 &&  rvo.getNordAmt().compareTo(new BigDecimal(50000))  >=  0) {
//                        rvo.setFrcCustLevelTpCd("121");
//                        rvo.setFrcCustLevelTpNm("SILVER");
//                    }else {
//                        rvo.setFrcCustLevelTpCd("131");
//                        rvo.setFrcCustLevelTpNm("FAMILY");
//                    }
//
//                    // 예상 등급 판별에 따른 msg  : 세션에 들어있는 최신등급을 사용(당월등급X)
//                    frcCstLvSts = CommonUtil.getCstLvSts(SessionUtil.getCstGdTpCd()); // 최신 등급 추가
//                    frcCstLvSts = frcCstLvSts + CommonUtil.getCstLvSts(rvo.getFrcCustLevelTpCd());
//                    rvo.setFrcCstLvSts(frcCstLvSts);
//
//                    LOG.info(">>>>> 예상 등급 판별에 따른 msg : frcCstLvSts({})" , frcCstLvSts);
//
//                    /*
//                     * 예상 등급 달성을 위해서 필요한 주문금액과 주문 건수 만들기
//                     * 예상 문구 케이스
//                     *   12 : 실버 달성
//                     *   11 : 실버 미달성  (n건, n원)
//                     *   13/23/33 : 골드달성(현 등급과 상관없이 예상 등급이 3)
//                     *   21/22/31/32 : 골드 미달성 (n건, n원)
//                     *   BigDecimal 비교 - 같을경우 0 , 피 비교대상이 클경우 -1, 작을경우 1
//                   */
//
//                    switch(frcCstLvSts) {
//
//                    case "11": // 실버 미달성 (최근 6개월 1회 * 5만원 이상)  (n건, n원)
//                        if(rvo.getNordQty() < 1) {
//                            rvo.setFrcReqNordQty(1);
//                        }
//                        if(rvo.getNordAmt().compareTo(new BigDecimal(50000)) == -1) {
//                            rvo.setFrcReqNordAmt( new BigDecimal(50000).subtract(rvo.getNordAmt())) ;
//                        }
//                        break;
//
//                    case "12": // 실버 달성
//                        break;
//
//                    case "13": case "23": case "33": // 골드달성
//                        break;
//
//                    case "21": case "22": case "31": case "32": // 골드 미달성 (최근 6개월 2회 * 10만원 이상)   (n건, n원)
//                        if(rvo.getNordQty() < 2) {
//                            rvo.setFrcReqNordQty(2-rvo.getNordQty());
//                        }
//                        if(rvo.getNordAmt().compareTo(new BigDecimal(100000)) == -1) {
//                            rvo.setFrcReqNordAmt( new BigDecimal(100000).subtract(rvo.getNordAmt())) ;
//                        }
//                        break;
//
//                        default:
//                            LOG.info(">>>>> 예상 등급 판별에 따른 msg : none");
//                    }
                    
                    LOG.info(">>>>> 예상 등급 달성에 필요 FrcReqNordAmt({})  FrcReqNordQty({})" ,  rvo.getFrcReqNordAmt(), rvo.getFrcReqNordQty() );
                    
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
            return rvo;
        }

    /***
     *
      *@param cstId
     * @return boolean (임직원 여부)
     * @throws RestException
     */
    @Override
    public boolean checkEmployee(String cstId) throws RestException {

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/checkEmployee/", cstId, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                return restResponse.getData();
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return false;
    }

    /***
     *
     * @param webMmrId, password
     * @return boolean (비밀번호 유효성 여부)
     */
    public RestResponse<?> validPassword(String webMmrId, String password) {
        try {
            // 1. 비밀번호 값 유무 검증
            if (StringUtils.isEmpty(password)) {
                LOG.info("not valid password (empty) : webMmrId={}, password={}", webMmrId, password);
                //return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "비밀번호는 영문/숫자/특수문자 조합 8~18자 또는 영문/숫자/특수문자 중 2개 조합 9~18자로 사용해 주세요.");
                return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "비밀번호는 영문/숫자/특수문자 조합 9~18자로 사용해 주세요.");
            }

            // 2. 자리수, 사용가능 문자열 검증 (KSHOPSR-8798 비밀번호 설정 기준 적용)
            String ensPattern = "^(?=.*[A-Za-z])(?=.*[0-9])(?=.*[!\"#$%&'()*+,-./:;<=>?@\\[\\]^_`{|}~])[A-Za-z0-9!\"#$%&'()*+,-./:;<=>?@\\[\\]^_`{|}~]{9,18}$";
    		String enPattern = "^(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]{9,18}$";
    		String esPattern = "^(?=.*[A-Za-z])(?=.*[!\"#$%&'()*+,-./:;<=>?@\\[\\]^_`{|}~])[A-Za-z!\"#$%&'()*+,-./:;<=>?@\\[\\]^_`{|}~]{9,18}$";
    		String nsPattern = "^(?=.*[0-9])(?=.*[!\"#$%&'()*+,-./:;<=>?@\\[\\]^_`{|}~])[0-9!\\\"#$%&'()*+,-./:;<=>?@\\\\[\\\\]^_`{|}~]{9,18}$";			
          
         	if(!(Pattern.matches(ensPattern, password) || Pattern.matches(enPattern, password) || Pattern.matches(esPattern, password)|| Pattern.matches(nsPattern, password))){
         		LOG.info("not valid password (unacceptable characters) : webMmrId={}, password={}", webMmrId, password);
                //return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "비밀번호는 8~18자 영문/숫자/특수문자 3개 모두 조합 또는 9~18자 영문/숫자/특수문자 중 2개 조합으로 사용해 주세요.");
                return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "비밀번호는 영문/숫자/특수문자 조합 9~18자로 사용해 주세요.");
         	}

            // 3. 동일숫자 3개 이상 검증
         	String pattern = "(\\d)\\1\\1";
            Matcher match = Pattern.compile(pattern).matcher(password);
            if (match.find()) {
                LOG.info("not valid password (same letter) : webMmrId={}, password={}", webMmrId, password);
                return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "비밀번호 내 동일 숫자 3자리 이상은 사용할 수 없습니다.");
            }

            // 4. 연속숫자 3자리 이상 검증
            char c = 0;
            char b = 0;
            int cnt = 0;
            for (int i = 0; i < password.length(); i++) {
                c = password.charAt(i);
                if (c >= 48 && c <= 57 && (b + 1 == c)) {
                    cnt++;
                    if (cnt >= 2) {
                        LOG.info("not valid password (consecutive numbers) : webMmrId={}, password={}", webMmrId, password);
                        return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "비밀번호 내 연속 숫자(정순/역순 포함) 3자리 이상은 사용할 수 없습니다.");
                    }
                } else {
                    cnt = 0;
                }
                b = c;
            }

            for (int i = 0; i < password.length(); i++) {
                c = password.charAt(i);
                if (c >= 48 && c <= 57 && (b - 1 == c)) {
                    cnt++;
                    if (cnt >= 2) {
                        LOG.info("not valid password (consecutive numbers) : webMmrId={}, password={}", webMmrId, password);
                        return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "비밀번호 내 연속 숫자(정순/역순 포함) 3자리 이상은 사용할 수 없습니다.");
                    }
                } else {
                    cnt = 0;
                }
                b = c;
            }

            // 5. 아이디 동일 여부 검증
            if (password.equals(webMmrId)) {
                LOG.info("not valid password (same as webMmrId) : webMmrId={}, password={}", webMmrId, password);
                return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "아이디와 동일한 비밀번호는 사용할 수 없습니다.");
            }
        } catch(Exception e) {
            // 예기치 못한 예외 발생한 경우 정상 처리
            LOG.error("not valid password (exception) : webMmrId={}, password={}, {}", webMmrId, password, e.getMessage());
            return new RestResponse<>(HttpStatus.OK.toString(), "");
        }

        return new RestResponse<>(HttpStatus.OK.toString(), "");
    }
    
    /**
    * @param CustomerSVO
    * @return
    */
    public RestResponse<?> mdyKtGrp3rdInfAg(CustomerSVO svo) throws RestException{
        
         // TODO Auto-generated method stub
         RestResponse<?> restResponse = new RestResponse<String>();
         CommonUtil.setSystemId(svo);
        
         try {
             restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/mdyKtGrp3rdInfAg", svo, RestResponse.class, restUtil.getHeader())).getBody();
         } catch(Exception e) {
             // 예기치 못한 예외 발생한 경우 정상 처리
             LOG.error("kt grp 3rd info modify exception : cstId = {}, CUST_CI={}, {}", svo.getCstId(), svo.getIpinCiNo(), e.getMessage());
             return new RestResponse<>(HttpStatus.OK.toString(), "");
         }

         return restResponse;
     }

    /**
     * @param svo
     * @return
     */
    public String searchCi(CustomerSVO svo) throws RestException{
        RestResponse<String> restResponse = new RestResponse<String>();
        CommonUtil.setSystemId(svo);

        String ci = "";

        try {
            restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchCi", svo, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                ci = objectMapper.convertValue(restResponse.getData(), String.class);
            }
        } catch(Exception e) {
            // 예기치 못한 예외 발생한 경우 정상 처리
            LOG.error("kt grp 3rd searchCi exception : cstId = {}, CUST_CI={}, {}", svo.getCstId(), svo.getIpinCiNo(), e.getMessage());
            return "";
        }

        return ci;
    }
    
    /**
     * @param svo
     * @return
     */
    @Override
    public CustomerKtGrp3rdInfAgRVO searchKtGrp3rdInfAg(String ipinCiNo) throws RestException {
        
        CustomerKtGrp3rdInfAgRVO rvo = new CustomerKtGrp3rdInfAgRVO();
        
        try {
            
            RestResponse<CustomerKtGrp3rdInfAgRVO> restResponse = ((ResponseEntity<RestResponse<CustomerKtGrp3rdInfAgRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchKtGrp3rdInfAg", ipinCiNo, RestResponse.class, restUtil.getHeader())).getBody();
            
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<CustomerKtGrp3rdInfAgRVO>(){});
            }
            
        } catch(Exception e) {
            // 예기치 못한 예외 발생한 경우 정상 처리
            LOG.error("kt grp 3rd info search exception : CUST_CI={}, {}", ipinCiNo, e.getMessage());
            return rvo;
        }
        return rvo;
    }

    /**
     * @param svo
     * @return
     */
    @Override
    public CustomerRVO searchBzetCstLvl(CustomerSVO svo) throws RestException {
        CustomerRVO rvo = null;

        try {
            RestResponse<CustomerRVO> restResponse = ((ResponseEntity<RestResponse<CustomerRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchBzetCstLvl/", svo, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), CustomerRVO.class);
                
                LOG.info(">>>>> custId({}) bzetCode({})  cstGdApDate({})  custLevelTpCd({})  bgnDtm({})  clDtm({})  allBzetNm({})  mmsCunt({}) bzetLvYn({}) ",  
                        rvo.getCustId(), rvo.getBzetCode(), rvo.getCstGdApDate(), rvo.getCustLevelTpCd(), rvo.getBgnDtm(), rvo.getClDtm(), rvo.getAllBzetNm(), rvo.getMmsCunt(), rvo.getBzetLvYn());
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
        return rvo;
    }
    
    /***
    *
     *@param svo
    * @throws RestException
    */
   @Override
   public boolean insertBzetCstGdD(@Valid CustomerSVO svo) throws RestException {
       
       CommonUtil.setSystemId(svo);
       
       try {
           RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/insertBzetCstGdD/", svo, RestResponse.class, restUtil.getHeader())).getBody();

           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
               return restResponse.getData();
           }
       } catch (Exception e) {
           throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
       }

       return false;
   }
   
   /**
    * 제휴 골드 등급 부여 처리 추가 2022-08-19 by Andrew Kim
    * @param svo
    * @return
    */
   @Override
   public SpecialplanBzetRVO provideBzetGrade(SpecialplanBzetSVO svo) throws RestException {
       
       SpecialplanBzetRVO rvo = null;

       try {
           
           RestResponse<SpecialplanBzetRVO> restResponse = ((ResponseEntity<RestResponse<SpecialplanBzetRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/promotion/provideBzetGrade/", svo, RestResponse.class, restUtil.getHeader())).getBody();
           
           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
               rvo = objectMapper.convertValue(restResponse.getData(), SpecialplanBzetRVO.class);
           }
        
       } catch (Exception e) {
           throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
       }

       return rvo;
   }
   
   @Override
   public DisplayCornerRVO getLayerBanner(DisplayCornerContentListWIthoutTemplateSVO svo) throws RestException {
	   // TODO Auto-generated method stub
	   DisplayCornerRVO layerBannerRvo = new DisplayCornerRVO();
	   try {
		   RestResponse<DisplayCornerRVO> restResponse = (RestResponse<DisplayCornerRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/display/getDisplayCornerContentListWIthoutTemplate", svo, RestResponse.class, restUtil.getHeader()).getBody();
		   layerBannerRvo = objectMapper.convertValue(restResponse.getData(), DisplayCornerRVO.class);
		   
		   LOG.debug("layerBannerRvo : {}", layerBannerRvo);
	   } catch (Exception e) {
		   return layerBannerRvo;
	   }
	   return layerBannerRvo;
   }
   
   /**
    * @param svo
    * @return
    */
   @Override
   public CustomerRVO searchAppCrdErrYN(CustomerSVO svo) throws RestException {
       CustomerRVO customerRVO = new CustomerRVO();

       try {
           RestResponse<CustomerRVO> restResponse = ((ResponseEntity<RestResponse<CustomerRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchAppCrdErrYN/", svo, RestResponse.class, restUtil.getHeader())).getBody();

           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
               customerRVO = objectMapper.convertValue(restResponse.getData(), CustomerRVO.class);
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
       return customerRVO;
   }

    @Override
    public PromotionPasswordCmpnRVO getPromotionPasswordCmpnInfo() throws RestException {
        PromotionPasswordCmpnRVO rvo = null;
        try {
            RestResponse<PromotionPasswordCmpnRVO> restResponse = ((ResponseEntity<RestResponse<PromotionPasswordCmpnRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/getPromotionPasswordCmpnInfo", null, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<PromotionPasswordCmpnRVO>() {});
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return rvo;
    }

    @Override
    public boolean hasCoupon(ProvideCouponSVO svo) {
        boolean result = false;

        try {
            RestResponse<?> restResp = (RestResponse<?>) restUtil.sendPOSTRestFul(custordApiUrl + "/promotion/hasCoupon", svo, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResp.getResultCode())) {
                result = true;
            }
        } catch (Exception e) {
            return result;
        }
        return result;
    }
    
	@Override
	public List<CustomerRVO> searchDLGCustomerList(String cstId) throws RestException {
		// TODO Auto-generated method stub
		List<CustomerRVO> listCustomerRVO = null;

        try {
        	CustomerSVO svo = new CustomerSVO();
        	svo.setCstId(cstId);
            RestResponse<List<CustomerRVO>> restResponse = (RestResponse<List<CustomerRVO>>) restUtil.sendPOSTRestFul(custordApiUrl + "/customer/searchDLGCustomerList", svo, RestResponse.class, restUtil.getHeader()).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                listCustomerRVO = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CustomerRVO>>() {});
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
        return listCustomerRVO;
	}
	
	/**
     * @param CustomerChangeBirthDaySVO
     * @return
     */
	@Override
	public RestResponse<?> updateBirthDay(@Valid CustomerChangeBirthDaySVO customerCBSVO, HttpServletRequest request,
			HttpServletResponse response) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();

        CommonUtil.setSystemId(customerCBSVO);

        try {
            restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/updateBirthDay", customerCBSVO, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                SessionUtil.setAgrde(customerCBSVO.getBirDate());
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

        return restResponse;
	}
	
	/**
     * @param customerPCSVO
     * @return
     */
    @Override
    public RestResponse<?> updateWebMmrId(@Valid CustomerChangeWebMmrIdSVO customerWMISVO, HttpServletRequest request, HttpServletResponse response)  throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();

        CommonUtil.setSystemId(customerWMISVO);

        try {
            restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/changeWebMmrId", customerWMISVO, RestResponse.class, restUtil.getHeader())).getBody();
            
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                SessionUtil.setCstWebId(customerWMISVO.getWebMmrId());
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

        return restResponse;
    }
    
    /**
     * @param customerPCSVO
     * @return
     */
    @Override
    public RestResponse<?> updateEmail(@Valid CustomerAuthEmailSVO customerEmailSVO, HttpServletRequest request, HttpServletResponse response)  throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();

        CommonUtil.setSystemId(customerEmailSVO);

        try {
            restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/updateCustEmailChange", customerEmailSVO, RestResponse.class, restUtil.getHeader())).getBody();
            
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	SessionUtil.setCstEmail(customerEmailSVO.getCustEmail());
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

        return restResponse;
    }
    
	@Override
	public RestResponse<?> sendJoinSms(CustomerJoinSVO svo) throws RestException{
		RestResponse<?> restResponse = new RestResponse<>();
		List<CustomerFindRVO>    listResult;
		CustomerFindSVO customerFindSVO = new CustomerFindSVO();
		CustomerRVO customerRvo = new CustomerRVO();
		
		try {
			BeanUtils.copyProperties(svo, customerFindSVO);
			listResult = this.findCustomerId(customerFindSVO);
			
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
	       		//회원 가입 sms 전송
	       		BeanUtils.copyProperties(result.get(0), customerRvo);
	       		SMSSendSVO<CustomerRVO> smsSVO = new SMSSendSVO<>();
	       		smsSVO.setCustId(result.get(0).getCustId());
	       		smsSVO.setCustName(result.get(0).getCustNm());
	       		smsSVO.setCustPhoneNum(result.get(0).getPhoneNo());
	       		smsSVO.setData(customerRvo);
	       		smsSVO.setSmsKnd("join");
	       		CommonUtil.setSystemId(smsSVO);
	       		
	       		restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/sendJoinSms", smsSVO, RestResponse.class, restUtil.getHeader())).getBody();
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
		return restResponse;
	}
	
	@Override
	public RestResponse<?> sendSnsJoinSms(CustomerJoinSVO svo) throws RestException{
		RestResponse<?> restResponse = new RestResponse<>();
		CustomerRVO rvo = new CustomerRVO();
		try {
			rvo = this.searchCustomerByCstId(svo.getCustId());
			
			if (rvo != null) {
				//회원 가입 sms 전송
				SMSSendSVO<CustomerRVO> smsSVO = new SMSSendSVO<>();
				smsSVO.setCustId(rvo.getCustId());
				smsSVO.setCustName(rvo.getCustNm());
				smsSVO.setCustPhoneNum(rvo.getPhoneNo());
				smsSVO.setData(rvo);
				smsSVO.setSmsKnd("join");
				CommonUtil.setSystemId(smsSVO);
				
				restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/sendJoinSms", smsSVO, RestResponse.class, restUtil.getHeader())).getBody();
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
		return restResponse;
	}
	
	@Override
	public Boolean withdrawalSaveByAlliance(@Valid CustomerDeleteSVO customerDeleteSVO) throws RestException {
		boolean status = false;
		List<CustomerSnsLinkRVO> snsRVO = new ArrayList<CustomerSnsLinkRVO>();
		CustomerSnsLinkSVO snsSVO = new CustomerSnsLinkSVO();
		snsSVO.setCstId(customerDeleteSVO.getCustId());

		try {
			RestResponse<List<CustomerSnsLinkRVO>> snsRestResponse = (RestResponse<List<CustomerSnsLinkRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/snsAuth/getSocialInfoById", snsSVO, RestResponse.class, restUtil.getHeader()).getBody();

			if (HttpStatus.OK.toString().equals(snsRestResponse.getResultCode())) {
				snsRVO = objectMapper.convertValue(snsRestResponse.getData(), new TypeReference<List<CustomerSnsLinkRVO>>(){});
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

		if (snsRVO != null && snsRVO.size() == 1) {
			if("06".equals(snsRVO.get(0).getSnsTpCd())) {
				customerDeleteSVO.setAllianceYn(YN_Y);
				customerDeleteSVO.setSnsTpCd(snsRVO.get(0).getSnsTpCd());
				customerDeleteSVO.setSnsUsrId(snsRVO.get(0).getSnsUsrId());
			} else {
				throw new RestException(HttpStatus.NOT_FOUND.toString(), "회원 정보를 찾을 수 없습니다.");
			}
		} else {
			throw new RestException(HttpStatus.NOT_FOUND.toString(), "회원 정보를 찾을 수 없습니다.");
		}

		CommonUtil.setSystemId(customerDeleteSVO);
		try {
			RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/auth/deleteCustomerInfo", customerDeleteSVO, RestResponse.class, getOriginHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				status = true;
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

        return status;
    }
    
    @Override
	public Boolean orderLimitCustomerChk(CustomerSVO svo) throws RestException {
		boolean status = false;
		
		try {
			RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/orderLimitCustomerChk", svo, RestResponse.class, restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				status = true;
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}
		
		return status;
	}

    /**
     * 고객 로그인 시 알파/기쇼 통합여부 확인
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<CustomerIntegrationCheckRVO> integrationLoginCheck(CustomerIntegrationCheckSVO svo) throws RestException {
        RestResponse<CustomerIntegrationCheckRVO> rvo = null;

        try {
            rvo = ((ResponseEntity<RestResponse<CustomerIntegrationCheckRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/memberIntegration/integrationLoginCheck", svo, RestResponse.class, getOriginHeader())).getBody();
        } catch (ResourceAccessException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RestException) {
                RestException restEx = (RestException) cause;
                HttpStatus httpStatus = Integer.parseInt(restEx.getErrorCode()) > 100 ? HttpStatus.valueOf(Integer.parseInt(restEx.getErrorCode())) : HttpStatus.BAD_REQUEST;
                writeLoginLog(svo.getWebMmrId(), svo.getAutoLogin(), "N");
                throw new RestException(httpStatus, restEx.getErrorCode(), restEx.getMessage());
            } else {
                writeLoginLog(svo.getWebMmrId(), svo.getAutoLogin(), "N");
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            writeLoginLog(svo.getWebMmrId(), svo.getAutoLogin(), "N");
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        /**
         * 응답코드가 유효하지 않을 경우 에러 리턴
         */
        if(rvo != null && rvo.getResultCode() != null && Integer.parseInt(rvo.getResultCode()) < 200) {
            writeLoginLog(svo.getWebMmrId(), svo.getAutoLogin(), "N");
            throw new RestException(HttpStatus.BAD_REQUEST, rvo.getResultCode(), rvo.getResultMessage());
        }

        return rvo;
    }

    /**
     * 본인인증 후 로그인 정보 교차 검증
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<CustomerIntegrationCheckRVO> integrationLoginMergeCheck(CustomerIntegrationLoginCheckSVO svo) throws RestException {
        RestResponse<CustomerIntegrationCheckRVO> res = null;
        CustomerIntegrationCheckRVO rvo = null;

        try {
            res = ((ResponseEntity<RestResponse<CustomerIntegrationCheckRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/memberIntegration/integrationLoginMergeCheck", svo, RestResponse.class, getOriginHeader())).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                if(Objects.equals(((RestException) e.getCause()).getErrorMsg(), "600")) {
                    throw new RestUnwatchedException("600", "기프티쇼 휴대폰번호가 일치하지 않습니다.");
                } else if(Objects.equals(((RestException) e.getCause()).getErrorMsg(), "601")) {
                    throw new RestUnwatchedException("500", "CI를 찾을 수 없습니다.");
                } else {
                    throw (RestException) e.getCause();
                }
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return res;
    }

    /**
     * 본인인증 후 고객 알파/기쇼 통합여부 확인
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<CustomerIntegrationCheckRVO> integrationMergeCheck(CustomerFindSVO svo) throws RestException {
        RestResponse<CustomerIntegrationCheckRVO> rvo = null;
        try {
            rvo = ((ResponseEntity<RestResponse<CustomerIntegrationCheckRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/memberIntegration/integrationMergeCheck", svo, RestResponse.class, getOriginHeader())).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                if(Objects.equals(((RestException) e.getCause()).getErrorMsg(), "600")) {
                    throw new RestUnwatchedException("600", "기프티쇼 휴대폰번호가 일치하지 않습니다.");
                } else if(Objects.equals(((RestException) e.getCause()).getErrorMsg(), "601")) {
                    throw new RestUnwatchedException("500", "CI를 찾을 수 없습니다.");
                } else {
                    throw (RestException) e.getCause();
                }
            } else {
                throw new RestUnwatchedException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return rvo;
    }

    /**
     * 통합회원 재인증
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<Boolean> reAuth(CustomerFindSVO svo) throws RestException {
        RestResponse<Boolean> rvo = null;
        try {
            rvo = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/memberIntegration/reAuth", svo, RestResponse.class, getOriginHeader())).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return rvo;
    }

    /**
     * 기프티쇼 통합 가능 회원목록 조회
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public List<GiftiShowUserRVO> getIntegratedInfoList(GiftiShowUserIntegrationTargetUserSVO svo) throws RestException {
        List<GiftiShowUserRVO> rvo = new ArrayList<>();

        try {
            RestResponse<List<GiftiShowUserRVO>> res = ((ResponseEntity<RestResponse<List<GiftiShowUserRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/memberIntegration/integratedInfoList", svo, RestResponse.class, restUtil.getHeader())).getBody();

            if(res != null && res.getResultCode().equals("0000")) {
                rvo = (List<GiftiShowUserRVO>) objectMapper.convertValue(res.getDataList(), List.class);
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
        return rvo;
    }

    /**
     * 기프티쇼 아이디 사용가능여부 체크
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public Boolean idAvailableCheck(GiftiShowUserIdAvaliableSVO svo) throws RestException {
        Boolean rvo = false;

        try {
            RestResponse<Boolean> res = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/memberIntegration/idAvailableCheck", svo, RestResponse.class, getOriginHeader())).getBody();

            if(res != null && res.getResultCode().equals("0000")) {
                rvo = objectMapper.convertValue(res.getData(), Boolean.class);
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
        return rvo;
    }

    /**
     * 통합 대상 정보 및 가입 이력 정보를 생성한다.
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<CustomerIntegrationInfoRVO> makeIntegratedInfoList(CustomerFindSVO svo) throws RestException {
        List<CustomerIntegrationRVO> target = new ArrayList<>();
        List<CustomerIntegrationRVO> log = new ArrayList<>();
        List<GiftiShowUserRVO> gsList = new ArrayList<>();
        List<CustomerFindRVO> apList = new ArrayList<>();
        List<String> targetCstId = new ArrayList<>();   // Target에 중복이 포함되지 않게 CST_ID를 관리
        String apId = "";
        String gsId = "";
        Set<String> apIdSet = new HashSet<>();
        Set<String> gsIdSet = new HashSet<>();
        RestResponse<CustomerIntegrationInfoRVO> res = new RestResponse<>();
        CustomerIntegrationInfoRVO rvo = new CustomerIntegrationInfoRVO();
        res.setResultCode(HttpStatus.OK.toString());
        res.setResultMessage("정상적으로 처리되었습니다.");

        // Pattern 객체를 미리 생성
        Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

        String CI = SessionUtil.getGftCi() != null ? SessionUtil.getGftCi() : SessionUtil.getApCi();

        CustomerRVO apSRvo = null;
        GiftiShowUserRVO gsSRvo = null;
        try {
            if(SessionUtil.getApUser() != null) {
                apSRvo = objectMapper.readValue(SessionUtil.getApUser(), CustomerRVO.class);
            };
            if(SessionUtil.getGftUser() != null) {
                gsSRvo = objectMapper.readValue(SessionUtil.getGftUser(), GiftiShowUserRVO.class);
            }
        } catch (Exception e) {
            throw new RestException("로그인 회원정보 파싱에 실패했습니다.");
        }

        try {
            // 로그인 인증에 통과한 알파 회원정보가 있을 경우 타겟에 추가
            if(apSRvo != null) {
                String userTpCd = "";
                String snsTpCd = apSRvo.getSnsTpCd();
                String snsTpNm = "";

                switch(apSRvo.getCustPositionClsCd()) {
                    case "10" : userTpCd = "4"; break;  // 전화회원
                    case "30" : userTpCd = "1"; break;  // EMC회원
                    case "40" : userTpCd = "3"; break;  // TV회원
                    default : userTpCd = "1"; break;
                }
                // SNS 가입정보가 있을 경우 SNS 회원으로 설정
                if(!isEmpty(snsTpCd)) {
                    userTpCd = "2";
                    switch(snsTpCd) {
                        case "01": snsTpCd = "naver"; snsTpNm = "네이버 간편 회원"; break;
                        // case "02": snsTpNm = "페이스북 간편 회원"; break;
                        case "03": snsTpCd = "kakao"; snsTpNm = "카카오 간편 회원"; break;
                        case "04": snsTpCd = "apple"; snsTpNm = "애플 간편 회원"; break;
                        case "05": snsTpCd = "appCard"; snsTpNm = "앱카드 간편 회원"; break;
                        // case "06": snsTpCd = "paybooc"; snsTpNm = "페이북 간편 회원"; break;
                    }
                }

                CustomerIntegrationRVO ciRvo = CustomerIntegrationRVO
                        .builder()
                        .cstId(apSRvo.getCustId())
                        .email(apSRvo.getCustEmail())
                        .webMmrId(!snsTpNm.isEmpty() ? snsTpNm : apSRvo.getWebMmrId())
                        .userTpCd(userTpCd)
                        .userName(apSRvo.getCustNm())
                        .phoneNo(apSRvo.getPhoneNo())
                        .gender(apSRvo.getGnrTpCd())
                        .birthDate(apSRvo.getBirDate())
                        .snsTpCd(snsTpCd)
                        .userInstDtm(apSRvo.getMmrInstDtm())
                        .channel("1")
                        .availableYn("Y")
                        .build();

                // WebId가 존재하고, SNS 회원가입한 회원은 아닌 경우
                if(apSRvo.getWebMmrId() != null && isEmpty(snsTpNm)) {
                    // SNS가 아닐 경우 알파 WebMmrId 목록에 저장
                    if(isEmpty(snsTpCd)) apIdSet.add(apSRvo.getWebMmrId());
                    GiftiShowUserIdAvaliableSVO dupCheckSvo = new GiftiShowUserIdAvaliableSVO();
                    dupCheckSvo.setUserId(apSRvo.getWebMmrId());
                    Boolean dupCheckRvo = idAvailableCheck(dupCheckSvo);

                    // 아이디가 사용가능 한 경우
                    if(dupCheckRvo || (gsSRvo != null && gsSRvo.getUserId().equals(apSRvo.getWebMmrId()))) {
                        Matcher matcher = EMAIL_PATTERN.matcher(apSRvo.getWebMmrId());

                        // 고객ID가 이메일 유형이 아닌 경우만 Target에 추가
                        if(!matcher.matches()) {
                            // 일반, SNS 회원들만 Target에 적재(TV, 전화는 신규 계정 생성만 가능)
                            if(userTpCd.equals("1") || userTpCd.equals("2")) {
                                targetCstId.add(ciRvo.getCstId());
                                target.add(ciRvo);
                            }
                        } else {
                            ciRvo.setAvailableYn("N");
                            ciRvo.setNotAvailableReason("이메일형식");
                        }
                    } else {
                        // 아이디를 기프티쇼에서 다른 사람이 사용 중 인 경우
                        ciRvo.setAvailableYn("N");
                        ciRvo.setNotAvailableReason("중복ID");
                    }
                } else {
                    // 일반, SNS 회원들만 Target에 적재(TV, 전화는 신규 계정 생성만 가능)
                    if(userTpCd.equals("1") || userTpCd.equals("2")) {
                        targetCstId.add(ciRvo.getCstId());
                        target.add(ciRvo);
                    }
                }
                // Log에 RVO 저장
                log.add(ciRvo);
                apId = ciRvo.getWebMmrId(); // 중복 방지를 위해 로그인 아이디 저장
            }

            // 로그인 인증에 통과한 기쇼 회원정보가 있을 경우 타겟에 추가
            if(gsSRvo != null) {
                String userTpCd = "1";
                String gender = "";
                String snsTpCd = null;
                String snsTpNm = "";

                // SNS 가입정보가 있을 경우 SNS 회원으로 설정
                if(!gsSRvo.getUserType().equals("1")) {
                    userTpCd = "2";
                }

                // 성별 코드로 변경
                if(gsSRvo.getUserSex().equals("M")) {
                    gender = "1";
                } else {
                    gender = "2";
                }

                // SNS 정보 설정
                switch(gsSRvo.getUserType()) {
                    case "1": break; //일반회원
                    case "2": snsTpCd = "kakao"; snsTpNm = "카카오 간편 회원"; break;
                    case "3": snsTpCd = "naver"; snsTpNm = "네이버 간편 회원"; break;
                    case "4": snsTpCd = "facebook"; snsTpNm = "페이스북 간편 회원"; break;
                    case "5": snsTpCd = "apple"; snsTpNm = "애플 간편 회원"; break;
                }

                CustomerIntegrationRVO ciRvo = CustomerIntegrationRVO
                        .builder()
                        .cstId(gsSRvo.getUserNo())
                        .userPassword(gsSRvo.getUserPassword())
                        .email(gsSRvo.getUserEmail())
                        .webMmrId(!snsTpNm.isEmpty() ? snsTpNm : gsSRvo.getUserId())
                        .userTpCd(userTpCd)
                        .userName(gsSRvo.getUserName())
                        .phoneNo(gsSRvo.getUserMdn())
                        .gender(gender)
                        .birthDate(gsSRvo.getUserBirthday())
                        .snsTpCd(snsTpCd)
                        .userInstDtm(gsSRvo.getUserInstDt() + gsSRvo.getUserInstTm())
                        .userKtmembershipYn(gsSRvo.getUserKtmembershipYn())
                        .channel("2")
                        .availableYn("Y")
                        .userBankId(gsSRvo.getUserBankId())
                        .userBankName(gsSRvo.getUserBankName())
                        .userAccountNum(gsSRvo.getUserAccountNum())
                        .userAccountName(gsSRvo.getUserAccountName())
                        .build();

                // SNS가 아닐 경우 기쇼 WebMmrId 목록에 저장
                if(isEmpty(snsTpCd)) gsIdSet.add(gsSRvo.getUserId());

                if (apSRvo != null) {
                    // 아이디가 사용가능 한 경우
                    if(!apSRvo.getWebMmrId().equals(gsSRvo.getUserId())) {
                        Matcher matcher = EMAIL_PATTERN.matcher(gsSRvo.getUserId());

                        // 고객ID가 이메일 유형이 아니고 알파에 중복계정이 없는 경우 Target에 추가
                        if(!matcher.matches() && gsSRvo.getUserStatus().equals("1")) {
                            targetCstId.add(ciRvo.getCstId());
                            target.add(ciRvo);
                        } else {
                            ciRvo.setAvailableYn("N");
                            ciRvo.setNotAvailableReason("이메일형식");
                        }
                    } else {
                        // 아이디를 알파쇼핑에서 다른 사람이 사용 중 인 경우
                        ciRvo.setAvailableYn("N");
                        ciRvo.setNotAvailableReason("중복ID");
                    }
                } else {
                    List<CustomerRVO> customerRVO = searchCustomerList(gsSRvo.getUserId());

                    // 아이디가 사용가능 한 경우
                    if((customerRVO == null || customerRVO.isEmpty())) {
                        Matcher matcher = EMAIL_PATTERN.matcher(gsSRvo.getUserId());

                        // 고객ID가 이메일 유형이 아니고 알파에 중복계정이 없는 경우 Target에 추가
                        if(!matcher.matches() && gsSRvo.getUserStatus().equals("1")) {
                            targetCstId.add(ciRvo.getCstId());
                            target.add(ciRvo);
                        } else {
                            ciRvo.setAvailableYn("N");
                            ciRvo.setNotAvailableReason("이메일형식");
                        }
                    } else {
                        // 아이디를 알파쇼핑에서 다른 사람이 사용 중 인 경우
                        ciRvo.setAvailableYn("N");
                        ciRvo.setNotAvailableReason("중복ID");
                    }
                }

                // Log에 RVO 저장
                log.add(ciRvo);
                gsId = ciRvo.getWebMmrId(); // 중복 방지를 위해 로그인 아이디 저장
            }
        } catch (Exception e) {
            LOG.error("[makeIntegratedInfoList] 로그인 회원정보 맵핑 ERROR ::: {}", e);
            throw new RestException("로그인 회원정보 맵핑에 실패했습니다.");
        }
        
        try {
            // 1. 알파회원 고객정보 조회
            svo.setNoIdCheck(YN_Y);
            apList = findCustomerIdForWithdrawal(svo);

            // 1.1 최근 탈퇴 이력이 있는지 검사
            for (CustomerFindRVO apRvo : apList) {
                // 통합한 회원의 탈퇴정보가 있을 경우
                if (apRvo.getUmmrYn().equals(YN_Y) &&
                        apRvo.getWtwYn().equals(YN_Y)){
                    // 1.1.1 탈퇴회원은 목록에 추가하지 않고 무시한다.
                } else if(apRvo.getWtwYn().equals(YN_N)) {

                    // 예외 케이스, CI가 없는데 통합회원인 경우, 목록에서 제외
                    if (apRvo.getUmmrYn().equals(YN_Y) && isEmpty(apRvo.getCi())) {
                        continue;
                    }

                    // 예외 케이스, CI가 있고 통합회원인데, 본인인증 CI와 미일치
                    if (apRvo.getUmmrYn().equals(YN_Y) && !isEmpty(apRvo.getCi()) && !apRvo.getCi().equals(CI)) {
                        continue;
                    }

                    // 이미 Target에 데이터가 있으면 무시
                    // SNS 로그인에서만 발생하므로 알파에서만 검사
                    if(targetCstId.contains(apRvo.getCustId())) {
                        continue;
                    }

                    String userTpCd = "";
                    String snsTpCd = apRvo.getSnsTpCd();
                    String snsTpNm = "";

                    switch(apRvo.getCstPstnClsCd()) {
                        case "10" : userTpCd = "4"; break;  // 전화회원
                        case "30" : userTpCd = "1"; break;  // EMC회원
                        case "40" : userTpCd = "3"; break;  // TV회원
                        default : userTpCd = "1"; break;
                    }

                    if(!isEmpty(snsTpCd)) {
                        userTpCd = "2";
                        switch(snsTpCd) {
                            case "01": snsTpCd = "naver"; snsTpNm = "네이버 간편 회원"; break;
                            // case "02": snsTpNm = "페이스북 간편 회원"; break;
                            case "03": snsTpCd = "kakao"; snsTpNm = "카카오 간편 회원"; break;
                            case "04": snsTpCd = "apple"; snsTpNm = "애플 간편 회원"; break;
                            case "05": snsTpCd = "appCard"; snsTpNm = "앱카드 간편 회원"; break;
                            //case "06": snsTpCd = "paybooc"; snsTpNm = "페이북 간편 회원"; break;
                        }
                    }

                    String webMmrId = !snsTpNm.isEmpty() ? snsTpNm : apRvo.getWebMmrId();

                    // 웹회원ID가 없는 케이스 방어 (TV, 전화)
                    if(webMmrId == null) {
                        webMmrId = "";
                    }

                    // 로그인 아이디가 있을 경우 중복을 방지
                    if((webMmrId.isEmpty() || !webMmrId.equals(apId)) || !isEmpty(snsTpCd)) {
                        // SNS 가입정보가 있을 경우 SNS 회원으로 설정

                        CustomerIntegrationRVO ciRvo = CustomerIntegrationRVO
                                .builder()
                                .cstId(apRvo.getCustId())
                                .email(apRvo.getEmail())
                                .webMmrId(webMmrId)
                                .userTpCd(userTpCd)
                                .userName(apRvo.getCustNm())
                                .phoneNo(apRvo.getPhoneNo())
                                .gender(apRvo.getGnrTpCd())
                                .birthDate(apRvo.getBirDate())
                                .snsTpCd(snsTpCd)
                                .userInstDtm(apRvo.getMmrInstDtm())
                                .channel("1")
                                .availableYn("Y")
                                .build();

                        // WebId가 존재하고, SNS 회원가입한 회원은 아닌 경우
                        if(apRvo.getWebMmrId() != null && isEmpty(snsTpNm)) {
                            // SNS가 아닐 경우 알파 WebMmrId 목록에 저장
                            if(isEmpty(snsTpCd)) apIdSet.add(apRvo.getWebMmrId());
                            GiftiShowUserIdAvaliableSVO dupCheckSvo = new GiftiShowUserIdAvaliableSVO();
                            dupCheckSvo.setUserId(apRvo.getWebMmrId());
                            Boolean dupCheckRvo = idAvailableCheck(dupCheckSvo);

                            // 아이디가 사용가능 한 경우
                            if(dupCheckRvo) {
                                Matcher matcher = EMAIL_PATTERN.matcher(apRvo.getWebMmrId());

                                // 고객ID가 이메일 유형이 아닌 경우만 Target에 추가
                                if(!matcher.matches()) {
                                    // 일반, SNS 회원들만 Target에 적재(TV, 전화는 신규 계정 생성만 가능)
                                    if(userTpCd.equals("1") || userTpCd.equals("2")) {
                                        target.add(ciRvo);
                                    }
                                } else {
                                    ciRvo.setAvailableYn("N");
                                    ciRvo.setNotAvailableReason("이메일형식");
                                }
                            } else {
                                // 아이디를 기프티쇼에서 다른 사람이 사용 중 인 경우
                                ciRvo.setAvailableYn("N");
                                ciRvo.setNotAvailableReason("중복ID");
                            }
                        } else {
                            // 일반, SNS 회원들만 Target에 적재(TV, 전화는 신규 계정 생성만 가능)
                            if(userTpCd.equals("1") || userTpCd.equals("2")) {
                                target.add(ciRvo);
                            }
                        }
                        // Log에 RVO 저장
                        log.add(ciRvo);
                    }
                }
            }

            // 2. CI 정보가 있을 경우, 기쇼 가입정보 조회
            if(CI != null) {
                GiftiShowUserIntegrationTargetUserSVO itsvo = new GiftiShowUserIntegrationTargetUserSVO();
                itsvo.setUserAuthCi(CI);
                itsvo.setUserMdn(svo.getPhoneNo());
                gsList = getIntegratedInfoList(itsvo);
            } else {
                throw new RestUnwatchedException(HttpStatus.INTERNAL_SERVER_ERROR.toString(),"CI가 존재하지 않습니다.");
            }

            // 3. 기쇼 정보를 정렬 배열로 옮겨 담는다.
            if(!gsList.isEmpty()) {
                for(int i = 0; i < gsList.size(); i++) {
                    GiftiShowUserRVO gsRvo = objectMapper.convertValue(gsList.get(i), GiftiShowUserRVO.class);

                    String userTpCd = "1";
                    String gender = "";
                    String snsTpCd = null;
                    String snsTpNm = "";

                    // SNS 가입정보가 있을 경우 SNS 회원으로 설정
                    if(!gsRvo.getUserType().equals("1")) {
                        userTpCd = "2";
                    }

                    // 성별 코드로 변경
                    if(gsRvo.getUserSex().equals("M")) {
                        gender = "1";
                    } else {
                        gender = "2";
                    }

                    // SNS 정보 설정
                    switch(gsRvo.getUserType()) {
                        case "1": break; //일반회원
                        case "2": snsTpCd = "kakao"; snsTpNm = "카카오 간편 회원"; break;
                        case "3": snsTpCd = "naver"; snsTpNm = "네이버 간편 회원"; break;
                        case "4": snsTpCd = "facebook"; snsTpNm = "페이스북 간편 회원"; break;
                        case "5": snsTpCd = "apple"; snsTpNm = "애플 간편 회원"; break;
                    }

                    String webMmrId = !snsTpNm.isEmpty() ? snsTpNm : gsRvo.getUserId();

                    // SNS가 아닐 경우 기쇼 WebMmrId 목록에 저장
                    if(isEmpty(snsTpCd)) gsIdSet.add(gsRvo.getUserId());

                    // 로그인 아이디가 있을 경우 중복을 방지
                    if(!webMmrId.equals(gsId)) {

                        CustomerIntegrationRVO ciRvo = CustomerIntegrationRVO
                                .builder()
                                .cstId(gsRvo.getUserNo())
                                .userPassword(gsRvo.getUserPassword())
                                .email(gsRvo.getUserEmail())
                                .webMmrId(!snsTpNm.isEmpty() ? snsTpNm : gsRvo.getUserId())
                                .userTpCd(userTpCd)
                                .userName(gsRvo.getUserName())
                                .phoneNo(gsRvo.getUserMdn())
                                .gender(gender)
                                .birthDate(gsRvo.getUserBirthday())
                                .snsTpCd(snsTpCd)
                                .userInstDtm(gsRvo.getUserInstDt() + gsRvo.getUserInstTm())
                                .userKtmembershipYn(gsRvo.getUserKtmembershipYn())
                                .channel("2")
                                .availableYn("Y")
                                .userBankId(gsRvo.getUserBankId())
                                .userBankName(gsRvo.getUserBankName())
                                .userAccountNum(gsRvo.getUserAccountNum())
                                .userAccountName(gsRvo.getUserAccountName())
                                .build();

                        // 일반회원 일 경우만 Target에 추가
                        if(gsRvo.getUserType().equals("1")) {
                            List<CustomerRVO> customerRVO = searchCustomerList(gsRvo.getUserId());

                            boolean exists = apList.stream()
                                    .anyMatch(c -> gsRvo.getUserId().equals(c.getWebMmrId()));

                            // 아이디가 사용가능 한 경우
                            if((customerRVO == null || customerRVO.isEmpty()) && !exists) {
                                Matcher matcher = EMAIL_PATTERN.matcher(gsRvo.getUserId());

                                // 고객ID가 이메일 유형이 아니고 알파에 중복계정이 없는 경우 Target에 추가
                                if(!matcher.matches() && gsRvo.getUserStatus().equals("1")) {
                                    target.add(ciRvo);
                                } else {
                                    ciRvo.setAvailableYn("N");
                                    ciRvo.setNotAvailableReason("이메일형식");
                                }
                            } else {
                                // 아이디를 알파쇼핑에서 다른 사람이 사용 중 인 경우
                                ciRvo.setAvailableYn("N");
                                ciRvo.setNotAvailableReason("중복ID");
                            }
                        }

                        // Log에 RVO 저장
                        log.add(ciRvo);
                    }
                }
            }

            // 4. 로그인 한 알파 계정의 중복ID 제외여부 재검증 (중복 기쇼 ID가 본인명의면 알파 계정을 사용 가능 처리 )
            if(apSRvo != null) {
                try {
                    CustomerRVO finalApSRvo = apSRvo;
                    if(!isEmpty(finalApSRvo.getWebMmrId())) {
                        // 일반 회원 케이스
                        boolean logExist = log.stream().anyMatch(user -> user.getWebMmrId().equals(finalApSRvo.getWebMmrId()) && user.getChannel().equals("2"));
                        boolean targetExist = target.stream().anyMatch(user -> user.getWebMmrId().equals(finalApSRvo.getWebMmrId()));

                        //  로그에는 있고, 타겟에는 없으면 타겟에 추가
                        if(logExist && !targetExist) {
                            CustomerIntegrationRVO apRvo = log.get(0);
                            apRvo.setAvailableYn(null);
                            apRvo.setNotAvailableReason(null);
                            target.add(apRvo);
                        }
                    } else {
                        // SNS 케이스
                        boolean logExist = log.stream().anyMatch(user -> user.getCstId().equals(finalApSRvo.getCustId()) && user.getChannel().equals("2"));
                        boolean targetExist = target.stream().anyMatch(user -> user.getCstId().equals(finalApSRvo.getCustId()));

                        //  로그에는 있고, 타겟에는 없으면 타겟에 추가
                        if(logExist && !targetExist) {
                            CustomerIntegrationRVO apRvo = log.get(0);
                            apRvo.setAvailableYn(null);
                            apRvo.setNotAvailableReason(null);
                            target.add(apRvo);
                        }
                    }
                } catch (Exception e) {
                    LOG.error("[makeIntegratedInfoList] 로그인 한 알파 계정의 중복ID 제외여부 재검증 ERROR ::: {}", e);
                    throw new RestException(HttpStatus.BAD_REQUEST, "알파 로그인 계정 확인 중 오류가 발생했습니다.");
                }
            }

            // 5. 로그인 한 계정은 아닌 알파&기쇼에 동일한 계정이 있는 경우
            if(!isEmpty(apIdSet)) {
                Set<String> intersection = new HashSet<>(apIdSet);
                intersection.retainAll(gsIdSet);    // 알파ID, 기쇼ID 모두 보유한 케이스 확인
                
                if(!isEmpty(intersection)) {
                    for (String webMmrId : intersection) {
                        boolean targetExist = target.stream().anyMatch(user -> user.getWebMmrId().equals(webMmrId));

                        //  타겟에 없으면 타겟에 추가
                        if(!targetExist) {
                            CustomerIntegrationRVO logRvo = log.stream()
                                    .filter(user -> user.getWebMmrId().equals(webMmrId) && user.getChannel().equals("1"))
                                    .findFirst()
                                    .orElse(null);
                            // 로그에서 알파계정을 꺼내어 타겟에 추가
                            if(!isEmpty(logRvo)) {
                                logRvo.setAvailableYn(null);
                                logRvo.setNotAvailableReason(null);
                                target.add(logRvo);
                            }
                        }
                    }
                }
            }

            // 6. Target, Log 정책으로 정렬
            // 정렬기준 1. ci != null, 2. userInstDtm 오름차순
            target.sort(
                    Comparator
                            .comparing(CustomerIntegrationRVO::getCi, Comparator.nullsLast(String::compareTo))
                            .thenComparing(CustomerIntegrationRVO::getUserInstDtm) // 문자열 숫자 비교
            );

            // 정렬기준 1. snsTpCd가 != null, 2. channel 오름차순 (숫자로 비교), 3. userInstDtm 오름차순
            log.sort(
                    Comparator
                            .comparingInt((CustomerIntegrationRVO u) -> u.getSnsTpCd() != null ? 1 : 0)
                            .thenComparing(
                                    CustomerIntegrationRVO::getChannel,
                                    Comparator.nullsLast(String::compareTo)
                            )
                            .thenComparing(
                                    CustomerIntegrationRVO::getUserInstDtm,
                                    Comparator.nullsLast(String::compareTo)
                            )
            );

            target.forEach((e -> {
                LOG.info("[makeIntegratedInfoList][TARGET] CST_ID ::: {}, SNS_TP_CD ::: {}, USER_INST_DTM ::: {}",e.getCstId(),e.getSnsTpCd(),e.getUserInstDtm());
            }));

            log.forEach((e -> {
                LOG.info(e.getCstId() + " " + e.getSnsTpCd() + " " + e.getUserInstDtm());
                LOG.info("[makeIntegratedInfoList][LOG] CST_ID ::: {}, SNS_TP_CD ::: {}, USER_INST_DTM ::: {}",e.getCstId(),e.getSnsTpCd(),e.getUserInstDtm());
            }));

            rvo.setLogList(log);
            rvo.setTargetList(target);
            res.setData(rvo);

        } catch (Exception e) {
            LOG.error("[makeIntegratedInfoList] error ::: {}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "회원 통합 대상 정보 생성 중 오류가 발생했습니다.");
        }

        return res;
    }

    /**
     * 회원 통합
     * > 신규 또는 미통합 회원에 대해 회원 통합을 진행한다.
     * @param svo
     * @return
     */
    @Override
    public RestResponse<String> memberIntegration(MemberIntegrationSVO svo) throws RestException {
        RestResponse<String> res = null;

        try {
            res = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/memberIntegration/", svo, RestResponse.class, getOriginHeader())).getBody();
        } catch (ResourceAccessException e) {
            if(Objects.equals(((RestException) e.getCause()).getErrorMsg(), "601")) {
                throw new RestUnwatchedException("500", "CI를 찾을 수 없습니다.");
            } else {
                throw (RestException) e.getCause();
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return res;
    }

    /**
     * 성인인증 여부 체크
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<Boolean> adultAuthCheck() throws RestException {
        RestResponse<Boolean> res = new RestResponse<>();
        res.setResultCode(HttpStatus.OK.toString());
        res.setResultMessage("정상적으로 처리되었습니다.");
        res.setData(false);


        // 세션의 성인인증여부가 유효할 경우
        if (getCheckAdltCrtf()) {
            res.setData(true);
        }

        return res;
    }

    @Override
    public RestResponse<Boolean> pwdChange(GiftiShowUserPasswordResetSVO svo) throws RestException {
        RestResponse<Boolean> res = null;

        try {
            res = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/memberIntegration/pwdChange", svo, RestResponse.class, getOriginHeader())).getBody();

            if(SessionUtil.getSelfCertificationYn() != null && SessionUtil.getSelfCertificationYn().equals("Y")) {
                SessionUtil.setSelfCertificationYn(null);
            }
            SessionUtil.setGuestCstId(null);
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return res;
    }

    @Override
    @SuppressWarnings("unchecked")
    public RestResponse<CommInfoRVO> commInfoDetail(String clsCdId, String cdGrpId, String cdVal) throws RestException {
        RestResponse<CommInfoRVO> restResp = null;
        StringBuilder url = new StringBuilder(dspApiUrl);
        url.append("/commInfo/commInfoDetail");
        url.append("?clsCdId=").append(clsCdId);
        url.append("&cdGrpId=").append(cdGrpId);
        url.append("&cdVal=").append(cdVal);

        try {
            restResp = (RestResponse<CommInfoRVO>) restUtil
                    .sendGETRestFul(url.toString(), RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @Override
    public CustomerSnsLinkRVO getCustomerSnsLink(SocialLoginAppSVO svo) throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();
        CustomerSnsLinkRVO rvo = new CustomerSnsLinkRVO();

        try {
            restResponse = (RestResponse<CustomerSnsLinkRVO>) restUtil.sendPOSTRestFul(custordApiUrl + "/snsAuth/getAllianceCustomerSnsLink", svo, RestResponse.class, restUtil.getHeader()).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<CustomerSnsLinkRVO>(){});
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

        return rvo;
    }

    @Override
    public Boolean updatePersonalInfo(CustomerSVO svo) throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();
        boolean result = false;
        try {
            restResponse = (RestResponse<CustomerSnsLinkRVO>) restUtil.sendPOSTRestFul(custordApiUrl + "/customer/updatePersonalInfo", svo, RestResponse.class, getOriginHeader()).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                result = true;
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

        return result;
    }

    @Override
    public RestResponse<CommInfoRVO> getCommInfoDetail(String clsCdId, String cdGrpId, String cdVal) throws RestException {
        RestResponse<CommInfoRVO> restResp = null;

        StringBuilder url = new StringBuilder(dspApiUrl);
        url.append("/commInfo/commInfoDetail");
        url.append("?clsCdId=").append(clsCdId);
        url.append("&cdGrpId=").append(cdGrpId);
        url.append("&cdVal=").append(cdVal);

        try {
            restResp = (RestResponse<CommInfoRVO>) restUtil.sendGETRestFul(url.toString(), RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @Override
    public CommInfoRVO getCommInfoWithHtml(String clsCdId, String cdGrpId, String cdVal) throws RestException {
        String cacheKey = clsCdId + "|" + cdGrpId + "|" + cdVal;
        long now = System.currentTimeMillis();

        // 캐시유효 반환
        if (htmlCache.containsKey(cacheKey)) {
            long savedTime = cacheTime.getOrDefault(cacheKey, 0L);
            if (now - savedTime < CACHE_TTL) {
                return htmlCache.get(cacheKey);
            } else {
                // 만료 제거
                htmlCache.remove(cacheKey);
                cacheTime.remove(cacheKey);
            }
        }

        ObjectMapper mapper = new ObjectMapper();

        try {
            Object data = getCommInfoDetail(clsCdId, cdGrpId, cdVal).getData();
            CommInfoRVO commInfo = mapper.convertValue(data, CommInfoRVO.class);

            if (commInfo.getAddInfoList() != null) {
                for (CommInfoAddInfoRVO addInfo : commInfo.getAddInfoList()) {
                    String fullPath = filePath + addInfo.getAttFlPtNm().replace("/d2/", "/") + addInfo.getAttFlNm();
                    File file = new File(fullPath);

                    try (FileReader filereader = new FileReader(file)) {
                        StringBuilder htmlText = new StringBuilder();
                        int ch;
                        while ((ch = filereader.read()) != -1) {
                            htmlText.append((char) ch);
                        }
                        addInfo.setHtmlContent(htmlText.toString());
                    } catch (FileNotFoundException e) {
                        LOG.error("파일 없음: {}", file.getAbsolutePath());
                    } catch (IOException e) {
                        LOG.error("파일 읽기 실패: {}", file.getAbsolutePath(), e);
                    }
                }
            }

            // 캐시 저장
            htmlCache.put(cacheKey, commInfo);
            cacheTime.put(cacheKey, now);

            return commInfo;

        } catch (Exception e) {
            LOG.error("getCommInfoWithHtml error: {}", e.getMessage(), e);
            return null;
        }
    }





    /**
     * 고객 최근 3개월 주문실적 조회
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<CustomerOrdRcntRcrdRVO> getRecentOrderPerformance(String cstId) throws RestException {
        RestResponse<CustomerOrdRcntRcrdRVO> res = null;
        try {
            res = (RestResponse<CustomerOrdRcntRcrdRVO>) restUtil.sendGETRestFul(custordApiUrl + "/customer/orders/recent-performance?cstId="+cstId, RestResponse.class, restUtil.getHeader()).getBody();

        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return res;
    }

    /**
     * APP 로그인 시 UUID 검증하여 추가 인증 필요 여부 확인
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public Boolean checkRequireAuthByAppUUID(AppUUIDAuthSVO svo) throws RestException {
        RestResponse<Boolean> res = null;
        try {
            res = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/app/login/check/uuid", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return res.getData();
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    /**
     * 새로운 환경에서 로그인 시 추가 인증이 완료된 건에 대해 고객 APP 인증 이력 저장
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public boolean insertAppUUIDAuthInfo(AppUUIDAuthSVO svo) throws RestException {
        RestResponse<Void> res = null;
        boolean UUIDSetResult = false;
        try {
            res = ((ResponseEntity<RestResponse<Void>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/app/login/set/uuid", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(res.getResultCode())) {
                UUIDSetResult = true;
            } else {
                UUIDSetResult = false;
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return UUIDSetResult;
    }

    /**
     * 기프티쇼 이용약관 동의 대상 조회
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<String> giftiShowTermsTarget(String cstId) throws RestException {
        RestResponse<String> res = null;
        try {
            res = (RestResponse<String>) restUtil.sendGETRestFul(custordApiUrl + "/customer/giftiShowTermsTarget?cstId="+cstId, RestResponse.class, restUtil.getHeader()).getBody();

        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return res;
    }

    /**
     * 기프티쇼 이용약관 동의
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<String> giftiShowTermsAgree(String cstId) throws RestException {
        RestResponse<String> res = null;

        CustomerSVO svo = new CustomerSVO();
        svo.setCstId(cstId);

        HttpServletRequest 				request 	 = CommonUtil.getHttpServletRequest();
        String							strInstId	 = ("EC".equals(DeviceUtil.getDevice(request))) ? "EC" : "MC";

        svo.setInstprId(strInstId);
        svo.setMdfprId(strInstId);

        try {
            res = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(custordApiUrl + "/customer/giftiShowTermsAgree", svo, RestResponse.class, restUtil.getHeader())).getBody();

        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return res;
    }

    /**
     * 로그인 성공/실패 로그 기록
     * @param webMmrId
     * @param autoLogin
     * @param successYn
     */
    public void writeLoginLog(String webMmrId, String autoLogin, String successYn) {
        HttpServletRequest  request         = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        /* 로그인 실패 정보 별도 로그로 저장 */
        LoginLogRVO lgnLog = new LoginLogRVO();
        lgnLog.setClientIp(DeviceUtil.getClntIp(request));
        lgnLog.setWebMmrId(webMmrId);
        lgnLog.setConnectTime(DateUtil.toDateString());
        lgnLog.setSuccessYn(successYn);
        lgnLog.setOs(DeviceUtil.getClntOS(request));
        lgnLog.setBrowser(DeviceUtil.getClntBrw(request));
        lgnLog.setReferer(request.getHeader("REFERER"));
        lgnLog.setUserAgent(request.getHeader("USER-AGENT"));
        lgnLog.setAutoLoginYn(autoLogin);
        loginLOG.info("{}", lgnLog);
    }
}
