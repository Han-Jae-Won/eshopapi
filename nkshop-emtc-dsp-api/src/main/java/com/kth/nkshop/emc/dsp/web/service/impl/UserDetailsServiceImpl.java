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

package com.kth.nkshop.emc.dsp.web.service.impl;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.kth.nkshop.emc.common.util.RestTemplateConfig;
import com.kth.nkshop.emc.common.util.RestUtil;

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
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.UserInfoService;
import com.kth.nkshop.emc.dsp.web.service.PromotionService;
import com.kth.nkshop.emtc.domain.common.EcBasicRVO;
import com.kth.nkshop.emtc.domain.common.McBasicRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.AuthUser;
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

@Service("DspUserDetailsServiceImpl")
public class UserDetailsServiceImpl implements UserDetailsService, UserInfoService {

    /* Json 파싱을 위한 클래스 */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    //private static final String TOPIC_NAME = "TOPIC-LOGIN-INFO";

    //private static final DateFormat LOGIN_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

    @Autowired
    private RestTemplate restTemplate;

    /* Api 호출 URL */
    @Value("${api.auth.userInfo.url}") // http://.../cust/customer/searchCustomer
    private String userInfoUrl;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
	PromotionService promotionService;
    
    @Autowired
    private RestUtil restUtil;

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
        
        return authUserInfo;
    }
    
     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.common.util.UserInfoService#sendUserLoginDatetime(java.lang.String)
     */
    @Override
    public void sendUserLoginDatetime(String custId) {
        // TODO Auto-generated method stub

    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.common.util.UserInfoService#updateUserPwdErrCnt(com.kth.nkshop.emtc.domain.cst.customer.CustomerPwdErrSVO)
     */
    @Override
    public int updateUserPwdErrCnt(CustomerPwdErrSVO svo) throws RestException {
        // TODO Auto-generated method stub
        return 0;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.common.util.UserInfoService#mergeSocialLoginInfo(com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO)
     */
    @Override
    public SocialLoginRVO mergeSocialLoginInfo(SocialLoginSVO svo) throws RestException {
        // TODO Auto-generated method stub
        return null;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see org.springframework.security.core.userdetails.UserDetailsService#loadUserByUsername(java.lang.String)
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // TODO Auto-generated method stub
        return null;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.common.util.UserInfoService#getMCBasicInfo()
     */
    @Override
    public McBasicRVO getMCBasicInfo() throws ViewException {
        // TODO Auto-generated method stub
        return null;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.common.util.UserInfoService#getECBasicInfo()
     */
    @Override
    public EcBasicRVO getECBasicInfo() throws ViewException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void setSnsLoginInfo(String cst, String snsTpCd)  throws RestException{
        // TODO Auto-generated method stub
    }

    /**
     * 로그인 이력 저장
     * @param svo
     * @return
     * @throws RestException
     */
	@Override
	public void insertCustomerLoginHistory(String cstId) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();

        CustomerLoginHistorySVO svo = new CustomerLoginHistorySVO();
        
        CommonUtil.setSystemId(svo);
        
        HttpServletRequest req = CommonUtil.getHttpServletRequest();
        String ip = DeviceUtil.getClntIp(req);
        svo.setCnncIpAddr(ip);

        if (CodeConstants.SYSTEM_EC_ID.equals(DeviceUtil.getDevice(req))) {
        	svo.setCnncMdaTpCd("61");
        } else {
        	svo.setCnncMdaTpCd("62");
        }
        svo.setCstId(cstId);
        
        // app - intro api 호출이면 수정자 등 MC로 셋팅
        LOG.info(">>>>> insertCustomerLoginHistory RequestURI  :{}" , req.getRequestURI());
        
        if(req.getRequestURI().contains("intro")) {
        	svo.setCnncMdaTpCd("62");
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
	
	@Override
	public String isLockCutomer(AuthUser authUserInfo) throws RestException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int searchCustomerPwdErrCnt(String webMmrId) throws RestException {
		// TODO Auto-generated method stub
		return 0;
	}
	
	@Override
	public List<CustomerRVO> searchCustomerListByWebId(String webMmrId) throws RestException {
	    // TODO Auto-generated method stub
	    return null;
	}

	@Override
	public void provideReward(EventValidationSVO svo) throws RestException {
		promotionService.provideReward(svo);
	}
	
	@Override
	public SpecialplanBzetRVO provideBzetGrade(SpecialplanBzetSVO svo) throws RestException {
	    // TODO Auto-generated method stub
	    return null;
	 }

   @Override
   public String  sendPersnlInfoCllctNoty(CustomerJoinSVO  svo) throws RestException {
       // TODO Auto-generated method stub
       return null;
   }
}
