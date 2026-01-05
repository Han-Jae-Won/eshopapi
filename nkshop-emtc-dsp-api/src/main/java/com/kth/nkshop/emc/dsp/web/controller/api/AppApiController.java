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

package com.kth.nkshop.emc.dsp.web.controller.api;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ResourceAccessException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.JwtUtil;
import com.kth.nkshop.emc.common.util.UserInfoService;
import com.kth.nkshop.emc.dsp.web.service.AppService;
import com.kth.nkshop.emc.dsp.web.service.CustomerService;
import com.kth.nkshop.emtc.domain.alphagi.ApgCheckPlayRVO;
import com.kth.nkshop.emtc.domain.app.AlertRVO;
import com.kth.nkshop.emtc.domain.app.AppInfoRVO;
import com.kth.nkshop.emtc.domain.app.AppRequestRVO;
import com.kth.nkshop.emtc.domain.app.AppRequestSVO;
import com.kth.nkshop.emtc.domain.app.CustomerShoppingInfoRVO;
import com.kth.nkshop.emtc.domain.app.IntroRVO;
import com.kth.nkshop.emtc.domain.app.PopupRVO;
import com.kth.nkshop.emtc.domain.app.SplashRVO;
import com.kth.nkshop.emtc.domain.app.UiRVO;
import com.kth.nkshop.emtc.domain.common.LoginLogRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.common.RestResponseSerializer;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlRVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2019. 4. 23.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 4. 23.    pecman        최초작성
 *      </pre>
 */
@RestController("DspAppApiController")
@RequestMapping(value = "/web/api/app")
@Api(value = "/web/api/app", description = "APP")
public class AppApiController extends DefaultAPIController{

	private static final Logger LOG = LoggerFactory.getLogger(AppApiController.class);
	
	@Autowired
	private MessageSource messageSource;
	
    @Autowired
    private AppService appService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private CustomerService customerService;
    
    @Autowired
    private UserInfoService userInfoService;

    @Value("${img.root.path[0]}")
    private String tobeImageHost;
    /**
     * APP에서 처음 접속시 접근하는 기본정보 API
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "APP intro api", notes = "")
    @RequestMapping(value = "/init/intro", produces = MediaType.APPLICATION_JSON_VALUE)
    public String initIntro (
            HttpServletRequest request, HttpServletResponse response,
            @RequestParam(value="appVersion",   required=true) String appVersion,
            @RequestParam(value="os",           required=true) String os,
            @RequestParam(value="market",       required=false) String market,
            @RequestParam(value="screenWidth", required = false) Integer screenWidth,
            @RequestParam(value="screenHeight", required = false) Integer screenHeight,
            @RequestParam(value="nkrt"          , required=false) String nkrt,
            @RequestParam(value="nkat"          , required=false) String nkat,
            @RequestParam(value="domainType"    , required=false ) String domainType
            ) throws RestException{
        
        IntroRVO introRVO = new IntroRVO();
        
        AppRequestSVO appRequestSVO = new AppRequestSVO();
        appRequestSVO.setAppVersion(appVersion);
        appRequestSVO.setOs(os);
        appRequestSVO.setMarket(market);
        appRequestSVO.setScreenWidth(screenWidth);
        appRequestSVO.setScreenHeight(screenHeight);
        appRequestSVO.setNkrt(nkrt);
        appRequestSVO.setNkat(nkat);
        appRequestSVO.setDomainType(domainType);
        boolean isOld = false;
        
        //Old버전 체크
        if(os.equals("ios")) {
            if(DeviceUtil.compareVersion2("2.3.7", appRequestSVO.getAppVersion()) != -1) {
                isOld = true;
            }
            }else if(os.equals("aos")) {
            if(DeviceUtil.compareVersion2("2.3.5", appRequestSVO.getAppVersion()) != -1) {
                isOld = true;
            }
        }

        RestResponse<IntroRVO> restResponse = new RestResponse<IntroRVO>();
        String result = "";

        if(isOld) {

            introRVO = processOldApp(appRequestSVO);
            restResponse.setData(introRVO);
            restResponse.setResult(HttpStatus.OK, "OK");

            ObjectMapper objectMapper = new ObjectMapper();

            SimpleModule simpleModule = new SimpleModule();
            simpleModule.addSerializer(RestResponse.class, new RestResponseSerializer());

            objectMapper.registerModule(simpleModule);

            try {
                result = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(restResponse);
            } catch (JsonProcessingException e) {
                LOG.error("app intro 정보 조회중 오류발생, 옛날버전", e);
                restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
            }
        }else {
            try {
                if( (appRequestSVO.getScreenHeight() != null && appRequestSVO.getScreenHeight() == 0) || (appRequestSVO.getScreenWidth() != null && appRequestSVO.getScreenWidth() == 0) )
                    throw new IllegalArgumentException("화면 가로/세로 크기 지정이 잘못 되었습니다");

                /* KSHOPSR-11222 앱 재구동시 로그인상태인 경우 이력 DB 저장 */
                appRequestSVO.setEmYn("N");
                if(nkrt != null && !"".equals(nkrt)) {
                    String cstId = jwtUtil.getUserId(nkrt);

                    CustomerFindCstIdSVO cstSVO = new CustomerFindCstIdSVO();
                    cstSVO.setCstId(cstId);
                    LOG.info(">>>>>> app intro cstId ({})", cstId);
                    if(cstId != null) {
                        RestResponse<CustomerRVO> responseCustomer = customerService.getCustomer(cstSVO);

                        if("200".equals(responseCustomer.getResultCode())) {
                            ObjectMapper objectMapper = new ObjectMapper();
                            CustomerRVO customerRVO = objectMapper.convertValue(responseCustomer.getData(), CustomerRVO.class);
                            if(customerRVO != null) {
                                appRequestSVO.setEmYn(StringUtil.defaultString(customerRVO.getEmYn(), "N"));

                                String tokensStatus = ""; /* 1: 유효,  2: 만료, 3: null or 변조 ex) {AT}{RT} 형식 11, 22 */
                                /*get token stauts*/
                                tokensStatus = Integer.toString(jwtUtil.getTokenStatus(appRequestSVO.getNkat()));
                                tokensStatus = tokensStatus + Integer.toString(jwtUtil.getTokenStatus(appRequestSVO.getNkrt()));
                                LOG.info(">>>>>> app intro tokensStatus ({})", tokensStatus);

                                if(!(tokensStatus.equals("22") || tokensStatus.equals("23") || tokensStatus.equals("32") || tokensStatus.equals("33"))) {
                                    String webMmrId = StringUtil.isEmpty(customerRVO.getWebMmrId()) ? cstId : customerRVO.getWebMmrId();
                                    LoginLogRVO lgnLog = new LoginLogRVO();
                                    lgnLog.setClientIp(DeviceUtil.getClntIp(request));
                                    lgnLog.setWebMmrId(webMmrId);
                                    lgnLog.setConnectTime(DateUtil.toDateString());
                                    lgnLog.setSuccessYn("Y");
                                    lgnLog.setOs(os.toUpperCase());
                                    lgnLog.setBrowser(DeviceUtil.getClntBrw(request));
                                    lgnLog.setReferer(request.getHeader("REFERER"));
                                    lgnLog.setUserAgent(request.getHeader("USER-AGENT"));
                                    // api 호출 시 앱 구동 오류 방지
                                    try {
                                        appService.loginLogInsert(lgnLog);
                                    } catch (IOException e) {
                                        LOG.error("app intro IOException : "+e.getMessage());
                                    }  catch (ResourceAccessException e) {
                                        LOG.error("app intro ResourceAccessException : "+e.getMessage());
                                    } catch (Exception e) {
                                        LOG.error("app intro Exception : "+e.getMessage());
                                    }

                                    userInfoService.insertCustomerLoginHistory(cstId);
                                }
                            }
                        }
                    }
                }
                introRVO = appService.initIntro(appRequestSVO);

                //KSHOPSR-2581 모바일앱 전시팝업 GNB 이동 타입 추가
                if(introRVO.getPopupRVOList() != null && introRVO.getPopupRVOList().size() > 0) {
                    for(PopupRVO popup:introRVO.getPopupRVOList()) {
                        if(StringUtil.isNotEmpty(popup.getLinkUrl())) {
                            if(popup.getLinkUrl().indexOf("goGnb") > -1 && popup.getLinkUrl().indexOf("ctgrCdId") > -1) {
                                String[] ctgrCdIds = popup.getLinkUrl().split("=");
                                if(ctgrCdIds.length > 1 && StringUtil.isNotEmpty(ctgrCdIds[1])){
                                    if(DeviceUtil.compareVersion2("2.5.6", appRequestSVO.getAppVersion()) < 1) {
                                        popup.setLinkUrl("kshop://goHome?gnbCtgrCdId="+ctgrCdIds[1]);
                                    } else {
                                        popup.setLinkUrl("");
                                    }
                                }
                            }
                        }
                    }
                }
                if(StringUtils.isNotEmpty(introRVO.getAlertRVO().getAosImgUrl())) {
                    introRVO.getAlertRVO().setAosImgUrl(tobeImageHost + introRVO.getAlertRVO().getAosImgUrl());
                }

                if(StringUtils.isNotEmpty(introRVO.getAlertRVO().getIosImgUrl())) {
                    introRVO.getAlertRVO().setIosImgUrl(tobeImageHost + introRVO.getAlertRVO().getIosImgUrl());
                }
                restResponse.setData(introRVO);
                restResponse.setResult(HttpStatus.OK, messageSource);

                result = new ObjectMapper().writeValueAsString(restResponse);

            }catch(Exception e) {
                LOG.error("app intro 정보 조회중 오류발생", e);
                restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
            }

        }
        
        return result;
    }
    
    private IntroRVO processOldApp(AppRequestSVO appRequestSVO) {
    	LOG.info("this is old app : "+appRequestSVO.toString());
    	
    	IntroRVO introRVO = new IntroRVO();
    	AppInfoRVO appInfoRVO = new AppInfoRVO();
    	appInfoRVO.setApltVrsnVal("");
    	appInfoRVO.setLnkUrlAddr("");
    	
    	SplashRVO splashRVO = new SplashRVO();
    	splashRVO.setImgUrl("http://imgs.kshop.co.kr/emcms/190930/1569831690658.png");
    	
    	List<SplashRVO> splashRVOList = new ArrayList<SplashRVO>();
    	splashRVOList.add(splashRVO);
    	
    	AlertRVO alertRVO = new AlertRVO();
    	alertRVO.setType("3");
    	alertRVO.setTitle("업데이트 안내");
    	alertRVO.setMessage("KT알파 쇼핑 고도화로 인해 기존 APP을 사용할 수 없습니다. 앱 다운로드로 이동합니다.");
    	
    	if(appRequestSVO.getOs().equals("ios")){
    		alertRVO.setLinkUrl("https://itunes.apple.com/kr/app/apple-store/id1034727287?mt=8");
    	}else if(appRequestSVO.getMarket().equals("G")) {
    		alertRVO.setLinkUrl("market://details?id=com.kth.kshop");
    	}else {
    		alertRVO.setLinkUrl("http://onesto.re/0000688615");
    	}
    	
    	PopupRVO popupRVO = new PopupRVO();
    	List<PopupRVO> popupRVOList = new ArrayList<PopupRVO>();
    	
    	popupRVO.setImgUrl("http://imgs.kshop.co.kr/emcms/191025/1571963745248.jpg");
    	popupRVO.setLinkUrl("http://m.kshop.co.kr/planshop/70012736");
    	popupRVOList.add(popupRVO);
    	
    	popupRVO.setImgUrl("http://imgs.kshop.co.kr/emcms/191025/1571964372302.jpg");
    	popupRVO.setLinkUrl("http://m.kshop.co.kr/planshop/70014998");
    	popupRVOList.add(popupRVO);
    	
    	popupRVO.setImgUrl("http://imgs.kshop.co.kr/emcms/191023/1571791761597.jpg");
    	popupRVO.setLinkUrl("http://m.kshop.co.kr/planshop/70013620");
    	popupRVOList.add(popupRVO);
    	
    	popupRVO.setImgUrl("http://imgs.kshop.co.kr/emcms/190930/1569833713872.jpg");
    	popupRVO.setLinkUrl("http://m.kshop.co.kr/planshop/70015118");
    	popupRVOList.add(popupRVO);
    	
    	popupRVO.setImgUrl("http://imgs.kshop.co.kr/emcms/191021/1571617011269.jpg");
    	popupRVO.setLinkUrl("http://m.kshop.co.kr/planshop/70009865");
    	popupRVOList.add(popupRVO);
    	
    	introRVO.setAppInfoRVO(appInfoRVO);
    	introRVO.setSplashRVOList(splashRVOList);
    	introRVO.setAlertRVO(alertRVO);
    	introRVO.setPopupRVOList(popupRVOList);
    	
    	return introRVO;
    }
    
    /**
     * APP에서 처음 접속시 접근하는 기본 UI 정보 API
     * @param appVersion
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "APP ui api", notes = "")
    @RequestMapping(value = "/init/ui", produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<UiRVO> initUi (
            @RequestParam(value="appVersion",   required=false, defaultValue="1") String appVersion
            ) throws RestException {

        RestResponse<UiRVO> restResponse = new RestResponse<UiRVO>();
        UiRVO uiRVO = new UiRVO();
        
        AppRequestSVO appRequestSVO = new AppRequestSVO();
        appRequestSVO.setAppVersion(appVersion);
        
        try {
            uiRVO = appService.initUi(appRequestSVO);
            restResponse.setData(uiRVO);
            restResponse.setResult(HttpStatus.OK, messageSource);
        }catch(Exception e) {
        	restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
        return restResponse;
    }
    
    /**
     * APP에서 호출하는 push 수신동의 정보 송수신 API
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "APP push 수신동의", notes = "")
    @RequestMapping(value = "/customer/push/agree", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<?> setCustomerPushAgree(
            @RequestParam(value="appVersion"    , required=true) String appVersion,
            @RequestParam(value="os"            , required=true) String os,
            @RequestParam(value="osVersion"     , required=true) String osVersion,
            @RequestParam(value="device"        , required=true) String device,
            @RequestParam(value="uuid"          , required=true) String uuid,
            @RequestParam(value="pushToken"     , required=true) String pushToken,
            @RequestParam(value="agreeYn"       , required=true) String agreeYn,
            @RequestParam(value="mktAgreeYn"    , required=false) String mktAgreeYn,
            @RequestParam(value="nkrt"          , required=false) String nkrt,
            @RequestParam(value="nkat"          , required=false) String nkat
            ) throws RestException {
        
        RestResponse<?> restResponse = new RestResponse<>();
        AppRequestSVO appRequestSVO = new AppRequestSVO();
        appRequestSVO.setAppVersion(appVersion);//                                  APLT_VRSN_VAL
        appRequestSVO.setOs(os); //aos, ios                                         USR_TMNL_OS_CLSF_CD
        appRequestSVO.setOsVersion(osVersion); //                                   USR_TMNL_OS_VRSN_VAL
        appRequestSVO.setDevice(device); //모델명 Galaxy Nexus                        USR_TMNL_MDL_NM
        appRequestSVO.setUuid(uuid); //PhoneState.getGlobalDeviceToken(context))    USR_TMNL_IDTF_ID
        appRequestSVO.setPushToken(pushToken); //APMSUtil.getGCMToken(context))     PUSH_DST_TOKEN_VAL
        appRequestSVO.setNkat(nkat);
        appRequestSVO.setNkrt(nkrt);
        appRequestSVO.setAgreeYn(agreeYn);//                                        PUSH_RCV_AGRM_YN
        appRequestSVO.setAssentYn(agreeYn);
        appRequestSVO.setMktAgreeYn(mktAgreeYn);
   
        try {
            if(appService.setCustomerPushAgree(appRequestSVO)) {
            	restResponse.setResult(HttpStatus.OK, messageSource);
            }else {
            	restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
            }
        }catch(Exception e) {
            restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
        return restResponse;
    }
    
    /**
     * 상품 상세정보 SNS공유를 위한 단축 url 생성 API
     * @param url
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "단축 URL 생성", notes = "")
    @RequestMapping(value = "/urlshortener/bridge", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<ShortUrlRVO> getShortUrl (
            @RequestParam(value="url",          required=true) String url
            ) throws RestException {
    	
    	RestResponse<ShortUrlRVO> restResponse = new RestResponse<ShortUrlRVO>();
    	
        if(StringUtils.isNotEmpty(url)) {
        	
            try {
                url = URLEncoder.encode(url, "UTF-8");
            } catch(Exception e) {
                LOG.warn("encoding failed. url: {}", url);
            }
            
            AppRequestSVO appRequestSVO = new AppRequestSVO();
            appRequestSVO.setUrl(url);
            
            ShortUrlRVO shortUrlRVO = new ShortUrlRVO();
            try {
            	shortUrlRVO = appService.getShortUrl(appRequestSVO);
            	restResponse.setData(shortUrlRVO);
            	restResponse.setResult(HttpStatus.OK, messageSource);
            }catch(Exception e) {
            	restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);           
            }
            
        }else 
        	restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);          
        
        
        return restResponse;
    }
    
    /**
     * 고객 쇼핑 정보 반환 API
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "고객 쇼핑정보 반환", notes = "")
    @ApiResponses({
        @ApiResponse(code=403, message = "인증오류", response = ErrorResponse.class)
    })
    @RequestMapping(value = "/auth/customer", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<CustomerShoppingInfoRVO> getCustomerShoppingInfo () throws RestException {
        RestResponse<CustomerShoppingInfoRVO> restResponse = new RestResponse<CustomerShoppingInfoRVO>();
        
        CustomerShoppingInfoRVO customerShoppingInfoRVO = null;
        
        try {
            customerShoppingInfoRVO = appService.getCustomerShoppingInfo();
            restResponse.setData(customerShoppingInfoRVO);
            restResponse.setResult(HttpStatus.OK, messageSource);
        }catch(RestException e) {
        	throw new RestException("회원정보 조회중 오류가 발생했습니다.");
        }
        return restResponse;
    }

    /**
     * APP push 수신동의 조회 API
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "APP push 수신동의 조회", notes = "")
    @RequestMapping(value = "/customer/push/agree", method = RequestMethod.GET)
    public RestResponse<AppRequestRVO> getCustomerPushAgree (
            @RequestParam(value="uuid"          , required=true) String uuid,
            @RequestParam(value="nkat"          , required=false) String nkat,
            @RequestParam(value="nkrt"          , required=false) String nkrt,
            @RequestParam(value="appVersion"    , required=false) String appVersion
            ) throws RestException {

        RestResponse<AppRequestRVO> restResponse = new RestResponse<>();
        AppRequestSVO appRequestSVO = new AppRequestSVO();
        AppRequestRVO appRequestRVO = new AppRequestRVO();
        
        appRequestSVO.setUuid(uuid);
        appRequestSVO.setNkat(nkat);
        appRequestSVO.setNkrt(nkrt);
        
        try {
            // KSHOPSR-8046 UUID 전달되지 않는 경우 예외 처리
            if(StringUtils.isNotEmpty(uuid)) {
                appRequestRVO = appService.getCustomerPushAgree(uuid, nkat, nkrt, appVersion);
            }
            
            restResponse.setData(appRequestRVO);
            restResponse.setResult(HttpStatus.OK, messageSource);
        }catch(Exception e) {
            restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }

        return restResponse;
    }
    
    /**
     * 마케팅 정보 수집 동의 여부 저장 API
     * @param 
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "마케팅 정보 수집 동의 여부 저장", notes = "")
    @RequestMapping(value = "/customer/mkt/agree", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<?> setCustomerMktAgree(
            @RequestParam(value="mktAgreeYn"    , required=true) String mktAgreeYn,
            @RequestParam(value="nkat"          , required=false) String nkat,
            @RequestParam(value="nkrt"          , required=false) String nkrt

            ) throws RestException {
        
        RestResponse<?> restResponse = new RestResponse<>();
        AppRequestSVO appRequestSVO = new AppRequestSVO();
        
        appRequestSVO.setMktAgreeYn(mktAgreeYn);
        appRequestSVO.setNkat(nkat);
        appRequestSVO.setNkrt(nkrt);
   
        try {
            if(appService.setCustomerMktAgree(appRequestSVO)) {
                restResponse.setResult(HttpStatus.OK, messageSource);
            }else {
                restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
            }
        }catch(Exception e) {
            restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
        return restResponse;
    }
    
    /**
     * 마케팅 팝업 정보 조회 API
     * @param
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "마케팅 팝업 정보 조회", notes = "")
    @RequestMapping(value = "/init/popup", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<IntroRVO> initPopup (
            HttpServletRequest request, HttpServletResponse response,
            @RequestParam(value="nkat"          , required=false) String nkat,
            @RequestParam(value="nkrt"          , required=false) String nkrt
            ) throws RestException{
        
        RestResponse<IntroRVO> restResponse = new RestResponse<>();
        AppRequestSVO appRequestSVO = new AppRequestSVO();
        IntroRVO introRVO = new IntroRVO();
        
        appRequestSVO.setNkat(nkat);
        appRequestSVO.setNkrt(nkrt);
        
        try {
            introRVO = appService.getInitPopup(appRequestSVO);
            restResponse.setData(introRVO);
            restResponse.setResult(HttpStatus.OK, messageSource);
        }catch(Exception e) {
            LOG.error("app intro 정보 조회중 오류발생", e);
            restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }

        return restResponse;
    }
    
    
//	@ApiOperation(value = "수동으로 1분배치 시작(emc_batch_m 테이블에 저장도 안된경우 호출)", notes = "앱송출 시작시 배치를 실행시키는데 배치실행이 안된경우 수동으로 배치 시작 처리(emc_batch_m 테이블에 저장도 안된경우 호출)")
//	@PostMapping(path = "/batch/start", produces = MediaType.APPLICATION_JSON_VALUE)
//	@ApiResponses({ @ApiResponse(code = 200, message = "success") })
//	public RestResponse<?> setBatchStart(HttpServletRequest request, HttpServletResponse response,
//			@RequestParam(value = "brdSchdId", required = true) String brdSchdId) throws RestException {
//		
//	}
    
    /**
     * 
     * @param request
     * @param response
     * @param playType - 모바일라이브 OR K플레이
     * @param tm - 시청시간 YYYYMMDD
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "알파기 - 영상 3분 재생 확인", notes = "알파기 - 모바일라이브/K플레이 영상 3분 재생 확인")
    @PostMapping(path = "/alphagi/check/play",produces = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<ApgCheckPlayRVO> checkPlayAlphagi (
	            HttpServletRequest request, HttpServletResponse response,
	            @RequestParam(value="playType"	, required=true) String playType,
	            @RequestParam(value="tm"		, required=false) String tm
            ) throws RestException{
        
        RestResponse<ApgCheckPlayRVO> restResponse = new RestResponse<ApgCheckPlayRVO>();
        
        try {
        	
            restResponse.setData(appService.checkPlayAlphagi(request.getHeader("nkat"), playType));
            restResponse.setResult(HttpStatus.OK, messageSource);
            
        }catch(Exception e) {
            restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
            
        }

        return restResponse;
    }
}
