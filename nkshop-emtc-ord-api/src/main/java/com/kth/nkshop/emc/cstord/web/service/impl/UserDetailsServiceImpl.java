/**
 * [KShopping] version [1.0.0]
 *
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 * This is a proprietary software of kth corp, and you may not use this file except in compliance
 * with license agreement with kth corp. Any redistribution or use of this software, with or without
 * modification shall be strictly prohibited without prior written approval of kth corp, and the
 * copyright notice above does not evidence any actual or intended publication of such software.
 *
 */

package com.kth.nkshop.emc.cstord.web.service.impl;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.servlet.http.HttpServletRequest;

import com.kth.nkshop.emc.common.util.*;
import org.apache.commons.beanutils.BeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.CustomAuthenticationException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.cstord.web.service.CustOrdDefaultService;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.EmailService;
import com.kth.nkshop.emc.cstord.web.service.SnsAuthService;
import com.kth.nkshop.emtc.domain.common.EcBasicRVO;
import com.kth.nkshop.emtc.domain.common.McBasicRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.AuthUser;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerJoinSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerLoginHistorySVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerPwdErrSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanBzetRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanBzetSVO;

/**
 * Spring boot security의 User 처리를 위한 클래스
 *
 * @author stkim7
 * @since 2018.10.14
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *  수정일      수정자        수정내용
 * ----------    ---------      ------------
 * 2018.10.14  stkim7       최초작성
 *      </pre>
 */

@Service("CstUserDetailsServiceImpl")
public class UserDetailsServiceImpl implements UserDetailsService, UserInfoService {

    /* Json 파싱을 위한 클래스 */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    private static final String TOPIC_NAME = "TOPIC-LOGIN-INFO";

    private static final DateFormat LOGIN_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

    @Autowired
    private RestTemplate restTemplate;

    /* Api 호출 URL */
    @Value("${api.auth.userInfo.url}") // http://.../cust/customer/searchCustomer
    private String userInfoUrl;

    @Value("${ktm.bzet}")
    private String ktmBzetCode;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    /* Sha512 encryption tool */
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RestUtil restUtil;

    /*
    @Autowired
    private KafkaTemplate<Long, String> kafkaTemplate;
    */

    @Autowired
    private SnsAuthService snsAuthService;
    
    @Autowired
    private CustomerService customerService;
    
    @Autowired
    private CustOrdDefaultService custOrdDefaultService;
    
    @Autowired
    private EmailService emailService;
    
    /* User 정보를 읽어 오는 메소드 */
    @Override
    public UserDetails loadUserByUsername(String webMmrId) throws UsernameNotFoundException {
        List<GrantedAuthority> roles = new ArrayList<GrantedAuthority>();
        roles.add(new SimpleGrantedAuthority("USER"));
        
        AuthUser authUserInfo         = getUserInfo(webMmrId);
        String      strAbleLoginDate    = "";

        if(authUserInfo == null) {
            throw new UsernameNotFoundException("no user info from cust-api");
        }

        /*탈퇴 계정*/
        if ("Y".equals(authUserInfo.getWtwYn())) {
            throw new CustomAuthenticationException("Your account is wtw." + strAbleLoginDate);
        }

        /*휴면 회원 계정 ID/PW 일치 해야 하므로, 여기서 exception을 발생시키면 안된다*/
        /*
        if ("150".equals(authUserInfo.getCustDormantTpCd())){
            throw new CustomAuthenticationException("Your account is dormant Account.");
        }
        */
        
        /*로그인 10회 실패시 계정 잠금 처리*/
        authUserInfo.setWebMmrId(webMmrId);
        try {
			strAbleLoginDate        = isLockCutomer(authUserInfo);
		} catch (RestException e) {
			LOG.warn(e.getMessage(), e);
		}

        if (!CommonUtil.nvl(strAbleLoginDate).contentEquals("")) {
            throw new CustomAuthenticationException("Your account is locked." + strAbleLoginDate);
        }

        return authUserInfo;
    }

    /**
     * @param customerRvo
     * @return
     * @Todo 10번 로그인 실패로 잠금 계정의 로그인 가능 시간을 리턴한다.
     */
    @Override
    public String isLockCutomer(AuthUser authUserInfo) throws RestException {

        String  strAbleLoginDate    = "";
        int     nErrCnt             = authUserInfo.getPwdErrCnt();

        if (nErrCnt >= 10) {
            Timestamp nowTimestamp      = new Timestamp(System.currentTimeMillis());
            Timestamp lastLoginFailDate = new Timestamp(authUserInfo.getMdfDtm().getTime());
            SimpleDateFormat sdf        = new SimpleDateFormat("hh시 mm분", Locale.getDefault());

            long diff = nowTimestamp.getTime() - lastLoginFailDate.getTime();
            long min =  diff / (1000 * 60);

            if(min < 30){
                strAbleLoginDate    = sdf.format(authUserInfo.getAbleLoginDtm());
            } else {
            	// 30분 초과 시 패스워드 에러 카운트 초기화
            	CustomerPwdErrSVO   svo     = new CustomerPwdErrSVO();

                svo.setInitYn("Y");
                svo.setWebMmrId(authUserInfo.getWebMmrId());
                CommonUtil.setSystemId(svo);
                
            	this.updateUserPwdErrCnt(svo);
            }
        }

        return strAbleLoginDate;
    }

    @Override
    public AuthUser getUserInfo(String webMmrId) {
        
        List<GrantedAuthority> roles = new ArrayList<GrantedAuthority>();
        roles.add(new SimpleGrantedAuthority("USER"));

        LOG.debug(">>>>> getUserInfo: loginId(webMmrId)=[{}]", webMmrId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        CustomerSVO customerSVO = new CustomerSVO();
        customerSVO.setWebMmrId(webMmrId);
        customerSVO.setIsLoginYn("Y");
        customerSVO.setKtBzetCode(ktmBzetCode);
        
        if (!CommonUtil.nvl(SessionUtil.getPrinfoSprnYn()).contentEquals("") && SessionUtil.getPrinfoSprnYn().equalsIgnoreCase("Y")) {
            customerSVO.setPrInfoSprnYn("Y");
        }
        
        HttpEntity<CustomerSVO> httpEntity = new HttpEntity<CustomerSVO>(customerSVO, headers);

        ResponseEntity<RestResponse> response =
                restTemplate.exchange(userInfoUrl, HttpMethod.POST, httpEntity, RestResponse.class);

        RestResponse<CustomerRVO> responseResult = response.getBody();
        LOG.debug(">>>>> getUserInfo: api response body=[{}]", responseResult);

        CustomerRVO customerRVO;
        if(responseResult.getResultCode().equals(HttpStatus.OK.toString())) {
            customerRVO = objectMapper.convertValue(responseResult.getData(), CustomerRVO.class);
            LOG.debug(">>>>> getUserInfo: api response data=[{}]", customerRVO);
        } else {
            return null;
        }

        /*휴면 회원 계정*/
		/*
		 * if ("150".equals(customerRVO.getCustDormantTpCd())){ throw new
		 * CustomAuthenticationException("Your account is dormant Account."); }
		 */
        
        // 패스워드 없는 계정 임의로 패스워드 삽입
        String password = "";
        if (StringUtils.isEmpty(customerRVO.getPassword())) {
        	password = "1";
        } else {
        	password = customerRVO.getPassword();
        }

        AuthUser authUserInfo =
                new AuthUser(customerRVO.getCustId(), password, roles);

        authUserInfo.setCustNm(customerRVO.getCustNm());
        authUserInfo.setCstGdTpCd(customerRVO.getCstGdTpCd());
        authUserInfo.setWebMmrId(webMmrId);
        authUserInfo.setCstId(customerRVO.getCustId());
        authUserInfo.setCustCertYn(customerRVO.getCustCertYn());
        authUserInfo.setPassUpdateYn(customerRVO.getPassUpdateYn());
        authUserInfo.setCustDormantTpCd(customerRVO.getCustDormantTpCd());
        authUserInfo.setCstPhone(customerRVO.getPhoneNo());
        authUserInfo.setSmsRcvYn(customerRVO.getSmsReceiveYn());
        authUserInfo.setExempTpCd(customerRVO.getExempTpCd());
        authUserInfo.setCustPositionTpCd(customerRVO.getCustPositionTpCd());
        authUserInfo.setPwdErrCnt(customerRVO.getPwdErrCnt());
        authUserInfo.setAbleLoginDtm(customerRVO.getAbleLoginDtm());
        authUserInfo.setMdfDtm(customerRVO.getMdfDtm());
        authUserInfo.setCstEmail(customerRVO.getCustEmail());
        authUserInfo.setWtwYn(customerRVO.getWtwYn());
        authUserInfo.setAdltCrtfYn(customerRVO.getAdltCrtfYn());
        authUserInfo.setAdltCrtfDtm(customerRVO.getAdltCrtfDtm());
        authUserInfo.setEmYn(customerRVO.getEmYn());
        authUserInfo.setCstClsfCd(customerRVO.getCstClsfCd());
        authUserInfo.setCngMblEchTelNo(customerRVO.getCngMblEchTelNo());
        authUserInfo.setUmmrYn(customerRVO.getUmmrYn());
        authUserInfo.setCrtfTelNo(customerRVO.getCrtfTelNo());
        authUserInfo.setLofoTpCd(customerRVO.getLofoTpCd());
        authUserInfo.setKtmYn(customerRVO.getKtmYn());
        authUserInfo.setSmsRcvYn(customerRVO.getSmsReceiveYn());
        authUserInfo.setNghtSmsRcvYn(customerRVO.getNghtSmsRcvYn());
        
        authUserInfo.setLoginNoYn(customerRVO.getLoginNoYn());
        authUserInfo.setLoginNo(customerRVO.getLoginNo());
        
        authUserInfo.setAsIsSnsJoinYn(customerRVO.getAsIsSnsJoinYn());
        
        authUserInfo.setMktAgreeYn(customerRVO.getMktAgreeYn());
        
        /* KSHOPSR-1654 GA 적용 */
        authUserInfo.setCstJnDate(DateUtil.format(customerRVO.getInstDtm(),"yyyyMMdd"));
        // 고객등록매체
        authUserInfo.setCstInstMda(customerRVO.getInstprId());
        // 고객최근접속일
        authUserInfo.setRcntCnncDtm(customerRVO.getRcntCnncDtm());
        // 고객로그인여부
        authUserInfo.setCstLgnYn("N");
        // 고객생일
        authUserInfo.setBirDate(customerRVO.getBirDate());
        // 고객성별
        authUserInfo.setGnrTpCd(customerRVO.getGnrTpCd());
        // 고객등급명
        authUserInfo.setCstGdTpCdNm(customerRVO.getCustLevelTpNm());
        // 최초가입수단
        authUserInfo.setFirstSignup(customerRVO.getFirstSignup());
        
        // 고객ID(암호화)
        authUserInfo.setEncCstId(passwordEncoder.encode(customerRVO.getCustId()));
        
        //휴면 방지 복원
        authUserInfo.setPrinfoSprnStorYn(customerRVO.getPrinfoSprnStorYn());
        
        //비밀번호 변경 날짜
        authUserInfo.setWebMmrPwdChgDate(customerRVO.getWebMmrPwdChgDate());
        
        // 맞춤형추천상품혜택 수신여부
        authUserInfo.setRmdPrdRcvYn(customerRVO.getRmdPrdRcvYn());
        
        authUserInfo.setAllBzetNm(customerRVO.getAllBzetNm()); // 제휴업체명
        authUserInfo.setBzetLvYn(customerRVO.getBzetLvYn()); // 제휴 등급 유효성 여부
        authUserInfo.setBzetLvClDtmYn(customerRVO.getBzetLvClDtmYn()); // 제휴 등급 마지막 달 여부
        SessionUtil.setCstGdApDate(customerRVO.getCstGdApDate() != null ? DateUtil.format(customerRVO.getCstGdApDate(),"yyyyMMddHHmmss") : "");  // 고객등급적용일자
        
        /* KSHOPSR-10190 이메일 수신동의여부 추가 */
        authUserInfo.setEmailRcvYn(customerRVO.getGdncEmailRcvYn());
        authUserInfo.setPushEmailYn(customerRVO.getPushEmailYn());
        authUserInfo.setTelRcvYn(customerRVO.getTelRcvYn());

        authUserInfo.setCngArTelno(customerRVO.getCngArTelno()); // 수취인지역전화번호
        authUserInfo.setCngTelofTelno(customerRVO.getCngTelofTelno()); // 수취인국전화번호
        authUserInfo.setCngEchTelno(customerRVO.getCngEchTelno()); // 수취인개별전화번호

        authUserInfo.setIpinCiYn(customerRVO.getIpinCiYn()); // IPIN_CI번호 존재여부

        authUserInfo.setAbsorbedYn(customerRVO.getAbsorbedYn()); // 흡수여부
        
        return authUserInfo;
    }
    
    @Override
    public AuthUser getUserInfo(String webMmrId, String loginNoYn) {

        List<GrantedAuthority> roles = new ArrayList<GrantedAuthority>();
        roles.add(new SimpleGrantedAuthority("USER"));

        LOG.debug(">>>>> getUserInfo: loginId(webMmrId)=[{}]", webMmrId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        CustomerSVO customerSVO = new CustomerSVO();
        customerSVO.setWebMmrId(webMmrId);
        customerSVO.setIsLoginYn("Y");
        customerSVO.setLoginNoYn(loginNoYn);

        HttpEntity<CustomerSVO> httpEntity = new HttpEntity<CustomerSVO>(customerSVO, headers);

        ResponseEntity<RestResponse> response =
                restTemplate.exchange(userInfoUrl, HttpMethod.POST, httpEntity, RestResponse.class);

        RestResponse<CustomerRVO> responseResult = response.getBody();
        LOG.debug(">>>>> getUserInfo: api response body=[{}]", responseResult);

        CustomerRVO customerRVO;
        if(responseResult.getResultCode().equals(HttpStatus.OK.toString())) {
            customerRVO = objectMapper.convertValue(responseResult.getData(), CustomerRVO.class);
            LOG.debug(">>>>> getUserInfo: api response data=[{}]", customerRVO);
        } else {
            return null;
        }

        /*휴면 회원 계정*/
        /*
         * if ("150".equals(customerRVO.getCustDormantTpCd())){ throw new
         * CustomAuthenticationException("Your account is dormant Account."); }
         */
        
        // 패스워드 없는 계정 임의로 패스워드 삽입
        String password = "";
        if (StringUtils.isEmpty(customerRVO.getPassword())) {
            password = "1";
        } else {
            password = customerRVO.getPassword();
        }

        AuthUser authUserInfo =
                new AuthUser(customerRVO.getCustId(), password, roles);

        authUserInfo.setCustNm(customerRVO.getCustNm());
        authUserInfo.setCstGdTpCd(customerRVO.getCustLevelTpCd());
        authUserInfo.setWebMmrId(webMmrId);
        authUserInfo.setCstId(customerRVO.getCustId());
        authUserInfo.setCustCertYn(customerRVO.getCustCertYn());
        authUserInfo.setPassUpdateYn(customerRVO.getPassUpdateYn());
        authUserInfo.setCustDormantTpCd(customerRVO.getCustDormantTpCd());
        authUserInfo.setCstPhone(customerRVO.getPhoneNo());
        authUserInfo.setSmsRcvYn(customerRVO.getSmsReceiveYn());
        authUserInfo.setExempTpCd(customerRVO.getExempTpCd());
        authUserInfo.setCustPositionTpCd(customerRVO.getCustPositionTpCd());
        authUserInfo.setPwdErrCnt(customerRVO.getPwdErrCnt());
        authUserInfo.setAbleLoginDtm(customerRVO.getAbleLoginDtm());
        authUserInfo.setMdfDtm(customerRVO.getMdfDtm());
        authUserInfo.setCstEmail(customerRVO.getCustEmail());
        authUserInfo.setWtwYn(customerRVO.getWtwYn());
        authUserInfo.setAdltCrtfYn(customerRVO.getAdltCrtfYn());
        authUserInfo.setAdltCrtfDtm(customerRVO.getAdltCrtfDtm());
        authUserInfo.setEmYn(customerRVO.getEmYn());
        authUserInfo.setCstClsfCd(customerRVO.getCstClsfCd());
        authUserInfo.setCngMblEchTelNo(customerRVO.getCngMblEchTelNo());
        
        authUserInfo.setLoginNoYn(customerRVO.getLoginNoYn());
        authUserInfo.setLoginNo(customerRVO.getLoginNo());
        
        authUserInfo.setAsIsSnsJoinYn(customerRVO.getAsIsSnsJoinYn());

        authUserInfo.setMktAgreeYn(customerRVO.getMktAgreeYn());
        
        /* KSHOPSR-1654 GA 적용 */
        authUserInfo.setCstJnDate(DateUtil.format(customerRVO.getInstDtm(),"yyyyMMdd"));
        // 고객등록매체
        authUserInfo.setCstInstMda(customerRVO.getInstprId());
        // 고객최근접속일
        authUserInfo.setRcntCnncDtm(customerRVO.getRcntCnncDtm());
        // 고객로그인여부
        authUserInfo.setCstLgnYn("N");
        // 고객생일
        authUserInfo.setBirDate(customerRVO.getBirDate());
        // 고객성별
        authUserInfo.setGnrTpCd(customerRVO.getGnrTpCd());
        // 고객등급명
        authUserInfo.setCstGdTpCdNm(customerRVO.getCustLevelTpNm());
        
        // 고객ID(암호화)
        authUserInfo.setEncCstId(passwordEncoder.encode(customerRVO.getCustId()));
        
        // 맞춤형추천상품혜택 수신여부
        authUserInfo.setRmdPrdRcvYn(customerRVO.getRmdPrdRcvYn());
        
        authUserInfo.setAllBzetNm(customerRVO.getAllBzetNm()); // 제휴업체명
        authUserInfo.setBzetLvYn(customerRVO.getBzetLvYn()); // 제휴 등급 유효성 여부
        authUserInfo.setBzetLvClDtmYn(customerRVO.getBzetLvClDtmYn()); // 제휴 등급 마지막 달 여부
        SessionUtil.setCstGdApDate(customerRVO.getCstGdApDate() != null ? DateUtil.format(customerRVO.getCstGdApDate(),"yyyyMMddHHmmss") : "");  // 고객등급적용일자
        
        /* KSHOPSR-10190 이메일 수신동의여부 추가 */
        authUserInfo.setEmailRcvYn(customerRVO.getGdncEmailRcvYn());
        authUserInfo.setPushEmailYn(customerRVO.getPushEmailYn());
        authUserInfo.setTelRcvYn(customerRVO.getTelRcvYn());
        
        return authUserInfo;
    }
    
     /**
     * 로그인 성공시 사용자id 와 로그인 시간을 kafka 로 보내는 메서드
     * @param custId 사용자id
     * @see com.kth.nkshop.emc.common.util.UserInfoService#sendUserLoginDatetime()
     */
    @Override
    public void sendUserLoginDatetime(String custId) {
        long sendKey = System.currentTimeMillis();
        String sendData = String.format("{\"custId\": \"%s\", \"loginDt\": \"%s\"}", custId, LOGIN_DATE_FORMAT.format(new Date()));
        LOG.debug(">>>>> sending message=[{}]", sendData);
        //kafkaTemplate.send(TOPIC_NAME, sendKey, sendData);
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
    public int updateUserPwdErrCnt(CustomerPwdErrSVO svo) throws RestException {
        int             nErrCnt     = 0;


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
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.common.util.UserInfoService#socailLogin(com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO)
     */
    @Override
    public SocialLoginRVO mergeSocialLoginInfo(SocialLoginSVO svo) throws RestException {

        return snsAuthService.mergeSocialLoginInfo(svo);
    }

    // 일반 로그인으로 들어오는 경우 2차 비밀번호가 설정되어 있다면 SNSLOGINYN과 SNS TYPE을 세션에 넣는다.
    @Override
    public void setSnsLoginInfo(String cstId, String snsTpCd) throws RestException {

        
        if (!StringUtils.isEmpty(cstId)){
            SnsSecPwdRVO    snsAuthRVO  = snsAuthService.getSnsSecPwdInfo(cstId);

            // 연결해제 하는 sns아이디가 로그인한 sns와 같으면 아무거나 가져와서 넣음
        	if (!StringUtils.isEmpty(snsTpCd) && 
        			(!StringUtils.isEmpty(SessionUtil.getSnsTpcd()) &&
        			snsTpCd.equals(SessionUtil.getSnsTpcd()) || StringUtils.isEmpty(SessionUtil.getSnsTpcd()))) {
        		if (snsAuthRVO != null) {
        			SessionUtil.setSnsTpcd(snsAuthRVO.getSnsTpCd());
        		}
                else {
                    snsAuthRVO = new SnsSecPwdRVO();
                }
        	}

            // 2차 비밀번호가 설정되어 있다면 
            if ("1".equals(snsAuthRVO.getSecPwdUseFlag())){
                try {
    
                    CustomerSnsLinkSVO svo  = new CustomerSnsLinkSVO();
                    svo.setCstId(cstId);
                    List<CustomerSnsLinkRVO> rvos = snsAuthService.getSocialInfoById(svo);
    
                    if (rvos != null && rvos.size() > 0) {
                        for (CustomerSnsLinkRVO tempRvo : rvos) {
                            if (!StringUtils.isEmpty(tempRvo.getSnsTpCd())){
								// SessionUtil.setSnsLoginYn("Y");
                                SessionUtil.setSnsLoginType(tempRvo.getSnsTpCd());
                                break;
                            }
                        }
                    } else {
                        SessionUtil.removeSnsLoginYn();
                        SessionUtil.removeSnsLoginType();
                    }               
    
                } catch (Exception e) {
                    throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
                }
            } else {
                SessionUtil.removeSnsLoginYn();
                SessionUtil.removeSnsLoginType();
            }    
        }
    }

    @Override
    public McBasicRVO getMCBasicInfo() throws ViewException{
        return custOrdDefaultService.getMCBasicInfo();
    }

    @Override
    public EcBasicRVO getECBasicInfo() throws ViewException {
        return custOrdDefaultService.getECBasicInfo();
    }
    
    /**
     * 로그인 이력 저장
     * @author soom1021
     * @since 2019. 10. 23.
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public void insertCustomerLoginHistory(String cstId)  throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();

        CustomerLoginHistorySVO svo = new CustomerLoginHistorySVO();
        
        CommonUtil.setSystemId(svo);
        
        HttpServletRequest req = ((ServletRequestAttributes)RequestContextHolder.currentRequestAttributes()).getRequest();
        /*String ip = req.getHeader("X-FORWARDED-FOR");
        if (ip == null) {
            ip = req.getRemoteAddr();
        }*/
        String ip = DeviceUtil.getClntIp(req);
        svo.setCnncIpAddr(ip);
        
        if (CodeConstants.SYSTEM_EC_ID.equals(DeviceUtil.getDevice(req))) {
        	svo.setCnncMdaTpCd("61");
        } else {
        	svo.setCnncMdaTpCd("62");
        }
        svo.setCstId(cstId);
        
        // app - authentication api 호출이면 수정자 등 MC로 셋팅
        LOG.info(">>>>> insertCustomerLoginHistory RequestURI  :{}" , req.getRequestURI());
        
        if(req.getRequestURI().contains("authentication")) {
            svo.setInstprId(CodeConstants.SYSTEM_MC_ID);
            svo.setMdfprId(CodeConstants.SYSTEM_MC_ID);
        }
        
        try {
            restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/insertCustomerLoginHistory", svo, RestResponse.class, restUtil.getHeader())).getBody();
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
    
    /**
     * 회원정보를 조회하여 패스워드입력실패횟수만 가져온다
     * @author soom1021
     * @since 2019. 11. 29.
     * @param webMmrId
     * @return
     * @throws RestException
     */
	@Override
	public int searchCustomerPwdErrCnt(String webMmrId) throws RestException {
		int             nErrCnt     = 0;
       
		CustomerSVO svo = new CustomerSVO();
		svo.setWebMmrId(webMmrId);
		
        if (!CommonUtil.nvl(SessionUtil.getPrinfoSprnYn()).contentEquals("") && SessionUtil.getPrinfoSprnYn().equalsIgnoreCase("Y")) {
            svo.setPrInfoSprnYn("Y");
        }
        
		try {
			RestResponse<Integer> restResponse = ((ResponseEntity<RestResponse<Integer>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchCustomerPwdErrCnt/", svo, RestResponse.class, restUtil.getHeader())).getBody();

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
     * 웹 아이디를 이용해서 중복된 회원 아이디와 회원 상태(분리보관 유무)를 조회 한다.
     * @author soom1021
     * @since 2019. 11. 29.
     * @param webMmrId
     * @return
     * @throws RestException
     */
    @Override
    public List<CustomerRVO> searchCustomerListByWebId(String webMmrId) throws RestException {
        return customerService.searchCustomerListByWebId(webMmrId);
    }

	@Override
	public void provideReward(EventValidationSVO svo) throws RestException {
		// TODO Auto-generated method stub
		
	}
	
	/**
	    * 제휴 골드 등급 부여 처리 추가 2022-08-19 by Andrew Kim
	    * @param svo
	    * @return
	    */
	   @Override
	   public SpecialplanBzetRVO provideBzetGrade(SpecialplanBzetSVO svo) throws RestException {
	       return customerService.provideBzetGrade(svo);
	   }
	
	     /**
	     * [메소드 설명]
	     * [params 설명]
	     * [return 설명]
	     * [throws 설명]
	     * @see com.kth.nkshop.emc.common.util.UserInfoService#sendPersnlInfoCllctNoty(com.kth.nkshop.emtc.domain.cst.auth.CustomerJoinSVO)
	     */
	    @Override
	    public String sendPersnlInfoCllctNoty(CustomerJoinSVO  svo) throws RestException {
	        return emailService.sendPersnlInfoCllctNoty(svo);
	    }
	    
}
