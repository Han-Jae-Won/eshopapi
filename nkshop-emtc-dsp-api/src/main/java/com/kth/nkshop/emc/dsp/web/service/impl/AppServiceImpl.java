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

package com.kth.nkshop.emc.dsp.web.service.impl;

import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_006;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.kth.nkshop.emtc.domain.app.*;
import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.auth.JwtConfig;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.JwtUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.dsp.web.service.AppService;
import com.kth.nkshop.emc.dsp.web.service.DisplayDefaultService;
import com.kth.nkshop.emc.dsp.web.service.DisplayService;
import com.kth.nkshop.emtc.domain.alphagi.ApgCheckPlayRVO;
import com.kth.nkshop.emtc.domain.alphagi.ApgCheckPlaySVO;
import com.kth.nkshop.emtc.domain.common.LoginLogRVO;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentListWIthoutTemplateSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerTargetRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;

/**
 * [class 설명]
 *
 * @author pecman
 * @since 2019. 4. 24.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 4. 24.    pecman        최초작성
 *      </pre>
 */
@Service("DspAppServiceImpl")
@Slf4j
public class AppServiceImpl implements AppService{

    @Autowired
    DisplayService displayService;

    @Autowired
    DisplayDefaultService displayDefaultService;

    @Autowired
    private RestUtil restUtil;

    @Autowired
    protected Aes256Cipher aes256Cipher;

    /* Api 호출 URL */
    @Value("${api.dsp.url}")
    private String dspApiUrl;

    @Value("${api.custord.url}")
    private String custordApiUrl;

    @Value("${app.cart.url}")
    private String cartUrl;

    @Value("${app.search.url}")
    private String searchUrl;

    @Value("${app.mypage.url}")
    private String myPageUrl;

    @Value("${app.join.url}")
    private String joinUrl;

    @Value("${app.kcpresult.url}")
    private String kcpResultUrl;

    @Value("${app.savePoint.url}")
    private String savePointUrl;

    @Value("${app.coupone.url}")
    private String couponeUrl;

    @Value("${app.delivery.url}")
    private String deliveryUrl;

    @Value("${app.favoriteProduct.url}")
    private String favoriteProductUrl;

    @Value("${app.recentViewedProduct.url}")
    private String recentViewedProductUrl;

    @Value("${app.searchResult.url}")
    private String searchResultUrl;

    @Value("${app.login.url}")
    private String loginUrl;

    @Value("${web.mobile.domain}")
    private String domain;

    @Value("${app.entrStore.url}")
    private String entrStoreUrl;

    @Value("${app.kPlayy.url}")
    private String kPlayyUrl;
    
    @Value("${custord.was.url}")
    private String custordWasUrl;    

    @Autowired
    private StaticUrlManager staticUrlManager;

    @Autowired
    private JwtConfig jwtConfig;

    @Autowired
    private JwtUtil jwtUtil;

    //@Autowired
   // private DpCategoryMgmt dpCategoryMgmt;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String STORE_CLSF_CTG = "001";

    private static final Logger LOG = LoggerFactory.getLogger(AppServiceImpl.class);
    
     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.AppService#initIntro(com.kth.nkshop.emtc.domain.app.AppRequestSVO)
     */
    @Override
    @SuppressWarnings("unchecked")
    public IntroRVO initIntro(AppRequestSVO appRequestSVO) throws RestException{
        /**
         * appInfo
         *          appVersion
         *          downloadUrl
         * splash
         *          imgUrl
         * popup
         *          imgUrl
         *          linkUrl
         * ios : ios
         * android : aos
         * google store : G
         * one store : O
         * apple store : A
         */
    	IntroRVO introRVO = new IntroRVO();
        AppInfoSVO appInfoSVO = new AppInfoSVO();
        RestResponse<IntroRVO> restResponse = new RestResponse<IntroRVO>();

        String os = appRequestSVO.getOs();
        appInfoSVO.setApltVrsnVal(appRequestSVO.getAppVersion());
        
        //도메인구분코드 ktalpha : 10 giftishow:20
        if(!StringUtil.isEmpty(appRequestSVO.getDomainType())) {
            if ("ktalpha".equals(appRequestSVO.getDomainType())) {
                appInfoSVO.setDmTpCd("10");
            } else {
                appInfoSVO.setDmTpCd("20");
            }
        }
        

        if(appRequestSVO.getScreenWidth() != null && appRequestSVO.getScreenHeight() != null){
            int longer = appRequestSVO.getScreenWidth() > appRequestSVO.getScreenHeight() ? appRequestSVO.getScreenWidth() : appRequestSVO.getScreenHeight();
            int shorter = appRequestSVO.getScreenWidth() > appRequestSVO.getScreenHeight() ? appRequestSVO.getScreenHeight() : appRequestSVO.getScreenWidth();

            appInfoSVO.setScreenLonger(longer);
            appInfoSVO.setScreenShorter(shorter);
        }

        if(os.equals("ios")) {

        	LOG.info("iOS version check:"+DeviceUtil.compareVersion2("2.3.7", appRequestSVO.getAppVersion()));

        	appInfoSVO.setUsrTmnlOsClsfCd("002");
        	appInfoSVO.setAppstrClsfCd("10");    // appstore

        }else if(os.equals("aos")) {

        	appInfoSVO.setUsrTmnlOsClsfCd("001");
            if(appRequestSVO.getMarket() == null || appRequestSVO.getMarket().equals("G")) {
            	appInfoSVO.setAppstrClsfCd("20");   // google store
            }else if(appRequestSVO.getMarket().equals("O")) {
                appInfoSVO.setAppstrClsfCd("30");   // one-store
            }else {
                throw new RestException(HttpStatus.BAD_REQUEST, "잘못된 파라미터입니다.");
            }
        }

        /* AppApiController(/api/app/init/intro)로 이동
        String refreshToken = appRequestSVO.getNkrt();
        String emYn = "N";

        if(refreshToken != null && !"".equals(refreshToken)) {
            String cstId = jwtUtil.getUserId(refreshToken);

            CustomerFindCstIdSVO cstSVO = new CustomerFindCstIdSVO();
            cstSVO.setCstId(cstId);

            if(cstId != null) {
            	RestResponse<CustomerRVO> responseCustomer = customerService.getCustomer(cstSVO);

            	if("200".equals(responseCustomer.getResultCode())) {
            		CustomerRVO customerRVO = objectMapper.convertValue(responseCustomer.getData(), CustomerRVO.class);
            		if(customerRVO != null) emYn = StringUtil.defaultString(customerRVO.getEmYn(), "N");
            	}
            }
        }*/

        try {
            restResponse = (RestResponse<IntroRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/app/getAppIntro", appInfoSVO, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            LOG.error("api 통신중 오류발생", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "api 통신중 오류발생");
        }

        introRVO = objectMapper.convertValue(restResponse.getData(), IntroRVO.class);
        /**
         * KSHOPSR-13675 BI logo 관리 기능 연동
         * API 캐시 공통 적용을 위해 was에서 값 세팅
         */
        introRVO.setLogoRVO(new LogoRVO(displayService.getTopDrawInfo(), appRequestSVO.getAppVersion()));
        // 임직원 여부값 전달
        introRVO.setEmYn(appRequestSVO.getEmYn());

        AppInfoRVO appInfoRVO = new AppInfoRVO();

        if(introRVO.getAppInfoRVO() != null
         && StringUtil.isEmpty(introRVO.getAppInfoRVO().getLnkUrlAddr())) {
	        appInfoRVO.setApltVrsnVal(appRequestSVO.getAppVersion());

            //도메인정보가 없을경우 ktalpha로 고정
            if(StringUtil.isEmpty(appInfoSVO.getDmTpCd())){
                appInfoSVO.setDmTpCd("10");
            }
	        //도메인구분코드별 링크변경
	        //ktalpha
	        if(appInfoSVO.getDmTpCd().equals("10")) {
    	        if(appInfoSVO.getUsrTmnlOsClsfCd().equals("001")){
    	    		if(appInfoSVO.getAppstrClsfCd().equals("20")) {
                        introRVO.getAppInfoRVO().setLnkUrlAddr("https://play.google.com/store/apps/details?id=com.kth.kshop");
    	    		}else if(appInfoSVO.getAppstrClsfCd().equals("30")) {
                        introRVO.getAppInfoRVO().setLnkUrlAddr("http://onesto.re/0000688615");
    	    		}
    	    	}else if(appInfoSVO.getUsrTmnlOsClsfCd().equals("002")){
                    introRVO.getAppInfoRVO().setLnkUrlAddr("https://itunes.apple.com/kr/app/id1034727287");
    	    	}
	        }
	        //giftishow
	        //TO-DO 다운로드링크 확인
	        else {
	          if(appInfoSVO.getUsrTmnlOsClsfCd().equals("001")){
                if(appInfoSVO.getAppstrClsfCd().equals("20")) {
                    introRVO.getAppInfoRVO().setLnkUrlAddr("https://play.google.com/store/apps/details?id=com.mhows.giftishow");
                }else if(appInfoSVO.getAppstrClsfCd().equals("30")) {
                    introRVO.getAppInfoRVO().setLnkUrlAddr("https://m.onestore.co.kr/ko-kr/apps/appsDetail.omp?prodId=0000692577");
                }
              }else if(appInfoSVO.getUsrTmnlOsClsfCd().equals("002")){
                  introRVO.getAppInfoRVO().setLnkUrlAddr("https://apps.apple.com/kr/app/id432272468");
              }
	        }
        }
        //introRVO.setAppInfoRVO(appInfoRVO);

        List<SplashRVO> splashRVOList = new ArrayList<SplashRVO>();
        splashRVOList = introRVO.getSplashRVOList();

        List<PopupRVO> popupRVOList = new ArrayList<PopupRVO>();
        popupRVOList = introRVO.getPopupRVOList();

        PopupRVO aosClosePopupRVO = new PopupRVO();
        aosClosePopupRVO = introRVO.getAosClosePopupRVO();

        List<PopupRVO> emPopupRVOList = new ArrayList<PopupRVO>();
        emPopupRVOList = introRVO.getEmPopupRVOList();

        List<SplashRVO> splashRVONewList = new ArrayList<SplashRVO>();

        // 이미지 경로 앞에 scheme + 도메인 붙이기
        if(!splashRVOList.isEmpty() && StringUtil.isEmpty(splashRVOList.get(0).getSplshPctrUrlAddr())) {
        	final String imgDomain = staticUrlManager.imgDomain();
        	for(SplashRVO splashRVO : splashRVOList) {
        		log.info("using img-domain = " + imgDomain);
        		splashRVO.setImgUrl(imgDomain + splashRVO.getImgUrl());
        		splashRVONewList.add(splashRVO);
        	}
        }else if(!splashRVOList.isEmpty()) {
        	SplashRVO splashRVO = new SplashRVO();
            splashRVO.setSplshPctrUrlAddr(splashRVOList.get(0).getSplshPctrUrlAddr());
            splashRVONewList.add(splashRVO);
        }
        

        // AOS종료팝업
        if(aosClosePopupRVO != null
            && !StringUtil.isEmpty(aosClosePopupRVO.getImgUrl())){
          	if(!aosClosePopupRVO.getImgUrl().startsWith("http")) {
          		aosClosePopupRVO.setImgUrl(staticUrlManager.imgDomain()+aosClosePopupRVO.getImgUrl());
          	}
            
        }
        
        //ALERT팝업
        if(introRVO.getAlertRVO() != null
            && !StringUtil.isEmpty(introRVO.getAlertRVO())){

            if(!StringUtil.isEmpty(introRVO.getAlertRVO().getImgUrl())) {
                if (!introRVO.getAlertRVO().getImgUrl().startsWith("http")) {
                    introRVO.getAlertRVO().setImgUrl(staticUrlManager.imgDomain() + introRVO.getAlertRVO().getImgUrl());
                }
            }
//            if(!StringUtil.isEmpty(introRVO.getAlertRVO().getAosImgUrl())) {
//                if (!introRVO.getAlertRVO().getAosImgUrl().startsWith("http")) {
//                    introRVO.getAlertRVO().setAosImgUrl(staticUrlManager.imgDomain() + introRVO.getAlertRVO().getAosImgUrl());
//                }
//            }
//            if(!StringUtil.isEmpty(introRVO.getAlertRVO().getIosImgUrl())) {
//                if (!introRVO.getAlertRVO().getIosImgUrl().startsWith("http")) {
//                    introRVO.getAlertRVO().setIosImgUrl(staticUrlManager.imgDomain() + introRVO.getAlertRVO().getIosImgUrl());
//                }
//            }
        }
        
        if(introRVO.getAppInfoRVO() != null
            && !StringUtil.isEmpty(introRVO.getAppInfoRVO())
            && !StringUtil.isEmpty(introRVO.getAppInfoRVO().getTtrlUrlAddr())) {
            if(!introRVO.getAppInfoRVO().getTtrlUrlAddr().startsWith("http")) {
              String staticUrl = staticUrlManager.staticDomain().replaceAll("/d2/emc", "");
              introRVO.getAppInfoRVO().setTtrlUrlAddr(staticUrl+introRVO.getAppInfoRVO().getTtrlUrlAddr());
            }
        }

        // KSHOPSR-7457 일반/임직원 팝업 우선순위 비교, 롤링시간 세팅
        comparePopupOrder(popupRVOList, emPopupRVOList);

        // 앱푸시 수신동의 팝업 하드 코딩 KSHOPSR-2691
        List<PopupRVO> pushPopupRVOList = new ArrayList<PopupRVO>();

        /* KSHOPSR-10161 마케팅 푸시 수신동의 팝업 미노출 */
        /*PopupRVO pushPopupRVO = new PopupRVO();
        pushPopupRVO.setImgUrl("https://imgs.kshop.co.kr/d2/emc/202205/27/20220527181041a141e50.png");
        pushPopupRVO.setBtnLinkUrl(staticUrlManager.urlDisplay() + "/mc/specialplan/detail?spdpId=2000002401&isMain=false");
        pushPopupRVO.setPopNotExpoDurDdCunt(1);
        pushPopupRVO.setRollingTime(0);
        pushPopupRVO.setOrder(1);

        pushPopupRVOList.add(pushPopupRVO);*/

        introRVO.setPushPopupRVOList(pushPopupRVOList);

        introRVO.setSplashRVOList(splashRVONewList);

        return introRVO;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.AppService#initUi(com.kth.nkshop.emtc.domain.app.AppRequestSVO)
     */
    @Override
    public UiRVO initUi(AppRequestSVO appRequestSVO) throws RestException {
        UiRVO uiRVO = new UiRVO();

        DisplayCategorySVO displayMenuCategorySVO = new DisplayCategorySVO();
        displayMenuCategorySVO.setStoreClsfCd("002");          // 비정형
        displayMenuCategorySVO.setExpoMdaTpCd("006");          // APP
        displayMenuCategorySVO.setGnbExpoYn("Y");
        displayMenuCategorySVO.setLwstCtgrYn("Y");

        List<DisplayCategoryRVO> menuCategoryRVOList = displayService.getNotDisplayCategoryList(displayMenuCategorySVO);

        List<GnbRVO> gnbRVOList = new ArrayList<GnbRVO>();

        for(DisplayCategoryRVO displayCategoryRVO : menuCategoryRVOList) {
            GnbRVO gnbRVO = new GnbRVO();
            StringBuilder imgUrlStringBuilder = new StringBuilder();

            if(displayCategoryRVO.getPtgrImgPtNm() != null) {
                imgUrlStringBuilder.append(staticUrlManager.imgDomain()).append(displayCategoryRVO.getPtgrImgPtNm()).append(displayCategoryRVO.getPtgrImgFlNm());
            }

            StringBuilder linkUrlStringBuilder = new StringBuilder();

            if(displayCategoryRVO.getPrntClsfCd().equals("005")) {// 기획전 일 경우
            	linkUrlStringBuilder.append(domain).append("/display/mc/specialplan/detail?").append("spdpId=").append(displayCategoryRVO.getTmplNo());
            }else if(displayCategoryRVO.getPrntClsfCd().equals("002") && displayCategoryRVO.getStoreExpoClsfCd().equals("20008")) {// 추천GNB.URL.설정.(노출유형:20008)
            	linkUrlStringBuilder.append(domain).append("/display/mc/recommend/main?").append("ctgrCdId=").append(displayCategoryRVO.getCtgrCdId()).append("&tmplNo=").append(displayCategoryRVO.getTmplNo());
            }else if(displayCategoryRVO.getPrntClsfCd().equals("002") && !displayCategoryRVO.getCtgrCdId().equals("549")) {// 이벤트 일 경우 TODO 홈일 경우 임시로 하드코딩
            	linkUrlStringBuilder.append(domain).append("/display/mc/display/displayCategoryTemplate?").append("ctgrCdId=").append(displayCategoryRVO.getCtgrCdId()).append("&tmplNo=").append(displayCategoryRVO.getTmplNo());
            }else {
            	linkUrlStringBuilder.append(domain).append("/display").append(displayCategoryRVO.getLnkUrlAddr());
            }

            /**
             * GA 수집 용
             * 설명 : APP의 GNB 이동시 GA수집을 위한 파라미터 추가
             * 작성자 : seokwon
             */
            try {
                if (linkUrlStringBuilder.indexOf("?") < 0) {
                    linkUrlStringBuilder.append("?");
                    linkUrlStringBuilder.append("gaGnbIdx=").append(displayCategoryRVO.getNum());
                } else {
                    linkUrlStringBuilder.append("&gaGnbIdx=").append(displayCategoryRVO.getNum());
                }

                linkUrlStringBuilder.append("&gaGnbNm=").append(
                    URLEncoder.encode(displayCategoryRVO.getCtgrNm(), "UTF-8")
                );

                if (displayCategoryRVO.getGnbFlagPhrsVal() != null) {
                    linkUrlStringBuilder.append("&gaGnbFlagNm=").append(
                            URLEncoder.encode(displayCategoryRVO.getGnbFlagPhrsVal(), "UTF-8")
                    );
                } else {
                    linkUrlStringBuilder.append("&gaGnbFlagNm=").append("None");
                }

            } catch (UnsupportedEncodingException e) {
                LOG.error("APP GNB API 인코딩 에러", e);
            }

            gnbRVO.setImgUrl(imgUrlStringBuilder.toString());
            gnbRVO.setText(displayCategoryRVO.getCtgrNm());
            gnbRVO.setTextColor("000000");
            gnbRVO.setLinkUrl(linkUrlStringBuilder.toString());
            gnbRVO.setCtgrCdId(displayCategoryRVO.getCtgrCdId()); // NKSHOPEMC-405 추가
            Date dpStartDate = displayCategoryRVO.getDpBgnDtm();

            /*
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(new Date());

            calendar.add(Calendar.DAY_OF_MONTH, -7);
            Date dayBeforeWeek = calendar.getTime();

            int dateCompareInt = dpStartDate.compareTo(dayBeforeWeek);
            if(dateCompareInt == 1 || dateCompareInt == 0) {
            	gnbRVO.setIsNew("Y");
            }else {
            	gnbRVO.setIsNew("N");
            }
            */

            String gnbFlagYn = displayCategoryRVO.getGnbFlagYn();
            Date gnbFlagBgnDtm = displayCategoryRVO.getGnbFlagBgnDtm();
            Date gnbFlagClDtm = displayCategoryRVO.getGnbFlagClDtm();
            Date now = new Date();

            if(gnbFlagYn.equals("Y") && gnbFlagBgnDtm.before(now) && gnbFlagClDtm.after(now)){
            	gnbRVO.setIsNew("Y");
            	gnbRVO.setGnbFlagPhrsVal(displayCategoryRVO.getGnbFlagPhrsVal());
            }else {
            	gnbRVO.setIsNew("N");
            }

            /*
            gnbRVO.setGnbFlagYn(displayCategoryRVO.getGnbFlagYn());
            gnbRVO.setGnbFlagPhrsVal(displayCategoryRVO.getGnbFlagPhrsVal());
            gnbRVO.setGnbFlagBgnDtm(displayCategoryRVO.getGnbFlagBgnDtm());
            gnbRVO.setGnbFlagClDtm(displayCategoryRVO.getGnbFlagClDtm());
            */

            gnbRVOList.add(gnbRVO);
        }
        
        // KSHOPSR-12073 GNB 메뉴 노출 개선 - 구버전(2.9.3 이하) GNB 홈 순서 고정
        if(DeviceUtil.compareVersion2("2.9.3", appRequestSVO.getAppVersion()) > -1) {
	    	List<GnbRVO> gnbRVOList2 = new ArrayList<GnbRVO>();
	    	int homeIndex = 3;
	    	for(int i = 0; i < gnbRVOList.size(); i++) {
	    		GnbRVO gnbRVO = gnbRVOList.get(i);
	    		if("549".equals(gnbRVO.getCtgrCdId())) {
	    			homeIndex = i;
	    			break;
	    		}
	    	}
	    	for(int i = 0; i < gnbRVOList.size(); i++) {
	    		if(i == 1) {
	    			gnbRVOList2.add(gnbRVOList.get(homeIndex));
	    		} else if(i == homeIndex) {
	    			gnbRVOList2.add(gnbRVOList.get(1));
	    		} else {
	    			gnbRVOList2.add(gnbRVOList.get(i));
	    		}
	    	}
	    	gnbRVOList = gnbRVOList2;
	    }

        DisplayCategorySVO displayCategorySVO = new DisplayCategorySVO();
        displayCategorySVO.setStoreClsfCd(STORE_CLSF_CTG);
        displayCategorySVO.setDpYn("Y");
        displayCategorySVO.setExpoMdaTpCd("");
        displayCategorySVO.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
        displayCategorySVO.setUseYn("Y");
        //displayCategorySVO.setCtgrDepthDg(1);

        List<DisplayCategoryRVO> categoryRVOList = displayDefaultService.getDisplayCategory1Depth(displayCategorySVO);
        List<CategoryRVO> lnbCategoryRVOList = new ArrayList<CategoryRVO>();
        LnbRVO lnbRVO = new LnbRVO();

        for(DisplayCategoryRVO displayCategoryRVO : categoryRVOList) {
            CategoryRVO categoryRVO = new CategoryRVO();
            StringBuilder imgUrlStringBuilder = new StringBuilder();
            LOG.debug("staticUrlManager.imgDomain():"+staticUrlManager.imgDomain());

            if(displayCategoryRVO.getPtgrImgPtNm() != null) {
                imgUrlStringBuilder.append(staticUrlManager.imgDomain()).append(displayCategoryRVO.getPtgrImgPtNm()).append(displayCategoryRVO.getPtgrImgFlNm());
            }

            StringBuilder linkUrlStringBuilder = new StringBuilder();
            linkUrlStringBuilder.append(domain).append("/display/mc/display/displayCategoryTemplate");
            linkUrlStringBuilder.append("?ctgrCdId=").append(displayCategoryRVO.getCtgrCdId());
            linkUrlStringBuilder.append("&storeClsfCd=").append(displayCategoryRVO.getStoreClsfCd());
            linkUrlStringBuilder.append("&tmplNo=").append(displayCategoryRVO.getTmplNo());

            categoryRVO.setImgUrl(imgUrlStringBuilder.toString());
            categoryRVO.setText(displayCategoryRVO.getCtgrNm());
            categoryRVO.setTextColor("000000");
            categoryRVO.setLinkUrl(linkUrlStringBuilder.toString());
            categoryRVO.setAdbrixCode("");
            lnbCategoryRVOList.add(categoryRVO);
        }
        lnbRVO.setCategoryRVOList(lnbCategoryRVOList);
        lnbRVO.setJoinUrl(joinUrl);
        lnbRVO.setLoginUrl(loginUrl);

        PopupRVO bannerRVO = new PopupRVO();

        DisplayCornerContentListWIthoutTemplateSVO svo = new DisplayCornerContentListWIthoutTemplateSVO();
		svo.setCtgrCdId("821");
		svo.setExpoMdaTpCd(EXPO_MDA_TP_CD_006);

        RestResponse<DisplayCornerRVO> layerBannerResponse;
		layerBannerResponse = displayService.getDisplayCornerContentListWIthoutTemplate(svo);

		if (layerBannerResponse.getResultCode().equals(HttpStatus.OK.toString())) {
			DisplayCornerRVO layerBannerRvo = objectMapper.convertValue(layerBannerResponse.getData(), new TypeReference<DisplayCornerRVO>() {});

			List<DisplayCornerTargetRVO> displayCornerTargetList = layerBannerRvo.getDisplayCornerTargetList();
			String imgUrl = displayCornerTargetList.get(0).getContents().get(0).getMcCtntPtNm();
			String imgNm = displayCornerTargetList.get(0).getContents().get(0).getMcCtntFlNm();

			String imgLink = displayCornerTargetList.get(0).getContents().get(0).getMcLnkUrlAddr();

			bannerRVO.setImgUrl(staticUrlManager.imgDomain()+imgUrl+imgNm);
			bannerRVO.setLinkUrl(imgLink);
		}

        lnbRVO.setBannerRVO(bannerRVO);

        UrlRVO urlRVO = new UrlRVO();
        urlRVO.setCart(cartUrl);
        urlRVO.setSearch(searchUrl);
        urlRVO.setMyPage(myPageUrl);
        urlRVO.setJoin(joinUrl);
        urlRVO.setKcpResult(kcpResultUrl);
        urlRVO.setSavePoint(savePointUrl);
        urlRVO.setCoupone(couponeUrl);
        urlRVO.setDelivery(deliveryUrl);
        urlRVO.setFavoriteProduct(favoriteProductUrl);
        urlRVO.setRecentViewedProduct(recentViewedProductUrl);
        urlRVO.setSearchResult(searchResultUrl);
        // KSHOPSR-97 입점안내 url 추가
        urlRVO.setEntrStore(entrStoreUrl);

        // KSHOPSR-2566 K PLAYY url 추가
        urlRVO.setKPlayy(kPlayyUrl);
        uiRVO.setUrlRVO(urlRVO);
        uiRVO.setGnbRVOList(gnbRVOList);
        uiRVO.setLnbRVO(lnbRVO);

        // KSHOPSR-3826 알파기 프로모션 URL 추가
        //uiRVO.setAlphagiUrl(displayService.getAlphagiUrl());
        uiRVO.setAlphagiUrl(null); // 알파기 프로모션 종료

		/* KSHOPSR-3689 모바일라이브 툴팁 추가 */
        //uiRVO.setTooltip(displayService.getMlTooltip());
        uiRVO.setTooltip(null); //모바일라이브 서비스 종료;

        uiRVO.setColorRVO(new ColorRVO(displayService.getTopDrawInfo(), appRequestSVO.getAppVersion()));

        return uiRVO;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.AppService#setCustomerPushAgree(com.kth.nkshop.emtc.domain.app.AppRequestSVO)
     */
    @Override
    @SuppressWarnings("unchecked")
    public boolean setCustomerPushAgree(AppRequestSVO appRequestSVO) throws RestException{

        RestResponse<?> restResponse = new RestResponse<>();

        String accessToken = appRequestSVO.getNkat();
        String refreshToken = appRequestSVO.getNkrt();

        if(refreshToken != null && !"".equals(refreshToken)) {

            if(!jwtUtil.isValidToken(refreshToken)) {
                LOG.info("사용자 인증값 오류");
                appRequestSVO.setCstId("비회원");
            }else {
                LOG.info("UserId : " + jwtUtil.getUserId(refreshToken));

                String cstId = jwtUtil.getUserId(refreshToken);
                appRequestSVO.setCstId(cstId);
            }

        }else {
            appRequestSVO.setCstId("비회원");
        }

        if(appRequestSVO.getMktAgreeYn() == null || "".equals(appRequestSVO.getMktAgreeYn())) {
            appRequestSVO.setMktAgreeYn(appRequestSVO.getAgreeYn());
        }

        try {
            restResponse = (RestResponse<?>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/app/setCustomerPushAgree", appRequestSVO, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            LOG.error("api 통신중 오류발생", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "api 통신중 오류발생");
        }

        LOG.info("restResponse.getResultCode():"+restResponse.getResultCode());

        if(restResponse.getResultCode().equals(HttpStatus.OK.toString())) {
            return true;
        }

        return false;
    }
     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.AppService#getShortUrl(com.kth.nkshop.emtc.domain.app.AppRequestSVO)
     */
    @Override
    @SuppressWarnings("unchecked")
    public ShortUrlRVO getShortUrl(AppRequestSVO appRequestSVO) throws RestException{

        RestResponse<ShortUrlRVO> restResponse = new RestResponse<ShortUrlRVO>();
        ShortUrlSVO shortUrlSVO = new ShortUrlSVO();
        shortUrlSVO.setTarget("naver");
        shortUrlSVO.setUrl(appRequestSVO.getUrl());

        try {
            restResponse = (RestResponse<ShortUrlRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/display/getShortUrl", shortUrlSVO, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            LOG.error("api 통신중 오류발생", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "api 통신중 오류발생");
        }

        return objectMapper.convertValue(restResponse.getData(), ShortUrlRVO.class);
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.AppService#getCustomerShoppingInfo()
     */
    @Override
    public CustomerShoppingInfoRVO getCustomerShoppingInfo() throws RestException {

        CustomerShoppingInfoRVO customerShoppingInfoRVO = new CustomerShoppingInfoRVO();

        if(SessionUtil.getCstId() != null) {
            try {

	            SavePointSummarySVO SavePointSummarySVO = new SavePointSummarySVO();
	            SavePointSummarySVO.setCustId(SessionUtil.getCstId());

	            String savedMoney = displayDefaultService.getSummarySavePoint(SavePointSummarySVO).getUsePssPnAmt();
	            String couponCount = Integer.toString(displayDefaultService.getCouponCount());
	            String cartCount = Integer.toString(displayDefaultService.getBasketCount().getSelling());
	            CustomerNickNameSVO nickSvo = new CustomerNickNameSVO();
	            nickSvo.setCstId(SessionUtil.getCstId());
	            CustomerNickNameRVO nickRvo = displayDefaultService.getCustomerNickName(nickSvo);
	            if(nickRvo != null) {
	            	customerShoppingInfoRVO.setNcknmNm(nickRvo.getNcknmNm());
	            }
	            if(savedMoney == null) {
	            	savedMoney = "0";
	            }
	            customerShoppingInfoRVO.setSavedMoney(savedMoney);
	            customerShoppingInfoRVO.setCouponCount(couponCount);
	            customerShoppingInfoRVO.setCartCount(cartCount);

	            WishProductSVO svo = new WishProductSVO();
	            svo.setCstId(SessionUtil.getCstId());
	            svo.setMdaTpCd("005");
	            svo.setCurrentPage(1);
	            svo.setRowsPerPage(10);
	            svo.setRowsPerList(10);
	            RestResponse<PagingVO<WishProductRVO>> allWishProductList = displayDefaultService.wishProductList(svo);

	            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	            PagingVO<WishProductRVO> pagingVO = objectMapper.convertValue(allWishProductList.getData(), new TypeReference<PagingVO<WishProductRVO>>() {});
	            //customerShoppingInfoRVO.setWishCount(Integer.toString(pagingVO.getTotalCnt()));

	            if(pagingVO != null) {
	            	customerShoppingInfoRVO.setWishCount(Integer.toString(pagingVO.getTotalCnt()));
	            }else {
	            	customerShoppingInfoRVO.setWishCount("0");
	            }

	            // 고객 등급 정보 관련 셋팅 - 고객등급, 나이대, 성별이 세션에 하나라도 NULL이면 실행
	            LOG.info(">>>>>  customer api 실행 조건 cstId ({}_) CstGdTpCd ({}) Agrde ({}) GnrTpCd ({})" , SessionUtil.getCstId(),  SessionUtil.getCstGdTpCd(), SessionUtil.getAgrde(), SessionUtil.getGnrTpCd());

	            //if (CommonUtil.nvl(SessionUtil.getAgrde()).contentEquals("") || CommonUtil.nvl(SessionUtil.getGnrTpCd()).contentEquals("") || CommonUtil.nvl(SessionUtil.getCstGdTpCd()).contentEquals("")) {
                    CustomerRVO customerRVO = new CustomerRVO();

                    CustomerSVO customerSVO     = new CustomerSVO();
                    customerSVO.setCstId(SessionUtil.getCstId());
                    RestResponse<CustomerRVO> restResponse = ((ResponseEntity<RestResponse<CustomerRVO>>) restUtil.sendPOSTRestFul(custordApiUrl + "/customer/searchCstLevel", customerSVO, RestResponse.class, restUtil.getHeader())).getBody();

                    if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                        customerRVO = objectMapper.convertValue(restResponse.getData(), CustomerRVO.class);
                    }

                    SessionUtil.setAgrde(customerRVO.getBirDate());
                    SessionUtil.setGnrTpCd(customerRVO.getGnrTpCd());
                    SessionUtil.setCstGdTpCd(customerRVO.getCustLevelTpCd());

                    LOG.info(">>>>>  customer api cstId ({}_) CstGdTpCd ({})" , SessionUtil.getCstId(),  SessionUtil.getCstGdTpCd());

	            //}

	            customerShoppingInfoRVO.setAgrde(SessionUtil.getAgrde());
	            customerShoppingInfoRVO.setGnrTpCd(SessionUtil.getGnrTpCd());
	            customerShoppingInfoRVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());
	            // KSHOPSR-7457 MC/APP 임직원 팝업 관리 기능 -> 로그인시 임직원 여부 값 전달
	            customerShoppingInfoRVO.setEmYn(StringUtil.defaultString(SessionUtil.getEmYn(), "N"));

	            try {

	            	/* KSHOPSR-5181 엔스테이션 연동을 위한 고객ID 암호화 */
	            	String cstId = SessionUtil.getCstId();
	            	String encCstId = URLEncoder.encode(aes256Cipher.encrypt(cstId), "UTF-8");

	            	customerShoppingInfoRVO.setEncCstId(encCstId);

	            	LOG.info("### cst_id: {} / encrypt cst_id : {}", cstId, encCstId);

	    		} catch (UnsupportedEncodingException e) {
	    			LOG.error("### error encrypt cst_id : {}", e.getMessage());
	    		}

	            LOG.info(">>>>>SessionUtil in  Agrde({})  GnrTpCd({}) CstGdTpCd({})" , customerShoppingInfoRVO.getAgrde(), customerShoppingInfoRVO.getGnrTpCd(), customerShoppingInfoRVO.getCstGdTpCd());

            }catch(Exception e) {
            	LOG.error("회원정보 조회 APP API 호출 오류", e);
            	throw new RestException("");
            }
        }else {
            throw new RestException(HttpStatus.UNAUTHORIZED, "인증되지 않았습니다.");
        }

        return customerShoppingInfoRVO;
    }

   /**
   * [메소드 설명]
   * [params 설명]
   * [return 설명]
   * [throws 설명]
   * @see com.kth.nkshop.emc.dsp.web.service.AppService#getCustomerPushAgree(com.kth.nkshop.emtc.domain.app.AppRequestSVO)
   */
  @Override
  @SuppressWarnings("unchecked")
  public AppRequestRVO getCustomerPushAgree(String uuid, String nkat, String nkrt, String appVersion) throws RestException {
      AppRequestRVO appRequestRVO = new AppRequestRVO();
      AppPushAgreeRVO appPushAgreeRVO = new AppPushAgreeRVO();

      RestResponse<?> restResponse = new RestResponse<>();

      String accessToken = nkat;
      String refreshToken = nkrt;

      String cstId = "";

      if(refreshToken != null && !"".equals(refreshToken)) {

          if(!jwtUtil.isValidToken(refreshToken)) {
              LOG.info("사용자 인증값 오류");
              cstId = "비회원";
          }else {
              LOG.info("UserId : " + jwtUtil.getUserId(refreshToken));

              cstId = jwtUtil.getUserId(refreshToken);
          }

      }else {
          cstId = "비회원";
      }

      LOG.info("uuid : " + uuid);

      StringBuffer sbUrl = new StringBuffer(dspApiUrl)
                            .append("/app/getCustomerPushAgree/")
                            .append(uuid)
                            .append("?appVersion=")
                            .append(appVersion)
                            .append("&cstId=")
                            .append(cstId);

      try {
          restResponse = (RestResponse<?>) restUtil
                  .sendGETRestFul(sbUrl.toString(), RestResponse.class, restUtil.getHeader()).getBody();
      } catch (Exception e) {
          LOG.error("api 통신중 오류발생", e);
          throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "api 통신중 오류발생");
      }

      LOG.info("restResponse.getResultCode():"+restResponse.getResultCode());

      appPushAgreeRVO =  objectMapper.convertValue(restResponse.getData(), AppPushAgreeRVO.class);

      if(appPushAgreeRVO != null) {
          appRequestRVO.setAgreeYn(appPushAgreeRVO.getPushRcvAgrmYn());        // 푸시수신동의여부
          appRequestRVO.setMktAgreeYn(appPushAgreeRVO.getMktPushRcvAgrmYn());  // 마케팅푸시수신동의여부

          String apltVrsnVal = appPushAgreeRVO.getApltVrsnVal(); // 앱버전

          LOG.info("version check : " + DeviceUtil.compareVersion2("2.5.1", apltVrsnVal));

          if(appPushAgreeRVO.getApltVrsnVal() != null) {
              if(DeviceUtil.compareVersion2("2.5.1", apltVrsnVal) == 1) {
                  appRequestRVO.setMktAgreeYn(appPushAgreeRVO.getPushRcvAgrmYn());
              }
          }
      }

      return appRequestRVO;
  }

  /**
   * [메소드 설명]
   * [params 설명]
   * [return 설명]
   * [throws 설명]
   * @see com.kth.nkshop.emc.dsp.web.service.AppService#getCustomerPushAgree(com.kth.nkshop.emtc.domain.app.AppRequestSVO)
   */
  @Override
  @SuppressWarnings("unchecked")
  public AppRequestRVO getCustomerPushAgree(String uuid, String appVersion) throws RestException {
      AppRequestRVO appRequestRVO = new AppRequestRVO();

      RestResponse<?> restResponse = new RestResponse<>();

      String cstId = SessionUtil.getCstId();

      LOG.info(">>>>> agreeInfo getCustomerPushAgree uuid ({})", uuid);

      try {
          restResponse = (RestResponse<?>) restUtil
                  .sendGETRestFul(dspApiUrl + "/app/getCustomerPushAgree/"+uuid+"?cstId="+cstId+"&appVersion="+appVersion, RestResponse.class, restUtil.getHeader()).getBody();
      } catch (Exception e) {
          LOG.error("api 통신중 오류발생", e);
          throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "api 통신중 오류발생");
      }

      AppPushAgreeRVO appPushAgreeRVO =  objectMapper.convertValue(restResponse.getData(), AppPushAgreeRVO.class);

      if(appPushAgreeRVO != null) {
    	  if ( "Y".equals(appPushAgreeRVO.getMktPushRcvAgrmYn())
    		&& "Y".equals(appPushAgreeRVO.getPushRcvAgrmYn()) ) {
              appRequestRVO.setAgreeYn("Y");        // 마케팅 푸쉬 모두동의일 경우
    	  } else {
    		  appRequestRVO.setAgreeYn("N");
    	  }

      }

      return appRequestRVO;
  }

      /**
      * [메소드 설명]
      * [params 설명]
      * [return 설명]
      * [throws 설명]
      * @see com.kth.nkshop.emc.dsp.web.service.AppService#setCustomerPushAgree(com.kth.nkshop.emtc.domain.app.AppRequestSVO)
      */
     @Override
     @SuppressWarnings("unchecked")
     public boolean setCustomerMktAgree(AppRequestSVO appRequestSVO) throws RestException{

         RestResponse<?> restResponse = new RestResponse<>();

         String accessToken = appRequestSVO.getNkat();
         String refreshToken = appRequestSVO.getNkrt();

         if(refreshToken != null && !"".equals(refreshToken)) {

             if(!jwtUtil.isValidToken(refreshToken)) {
                 LOG.info("사용자 인증값 오류");
                 throw new RestException("사용자 인증값이 잘못되었습니다.");
             }

             LOG.info("UserId : " + jwtUtil.getUserId(refreshToken));

             String cstId = jwtUtil.getUserId(refreshToken);
             appRequestSVO.setCstId(cstId);
         }

         try {
             restResponse = (RestResponse<?>) restUtil
                     .sendPOSTRestFul(dspApiUrl + "/app/setCustomerMktAgree", appRequestSVO, RestResponse.class, restUtil.getHeader()).getBody();
         } catch (Exception e) {
             LOG.error("api 통신중 오류발생", e);
             throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "api 통신중 오류발생");
         }

         LOG.info("restResponse.getResultCode():"+restResponse.getResultCode());

         SessionUtil.setMktAgreeYn(appRequestSVO.getMktAgreeYn());

         if(restResponse.getResultCode().equals(HttpStatus.OK.toString())) {
             return true;
         }

         return false;
     }

     /**
      * [메소드 설명]
      * [params 설명]
      * [return 설명]
      * [throws 설명]
      * @see com.kth.nkshop.emc.dsp.web.service.AppService#getInitPopup(com.kth.nkshop.emtc.domain.app.AppRequestSVO)
      */
     @Override
     @SuppressWarnings("unchecked")
     public IntroRVO getInitPopup(AppRequestSVO appRequestSVO) throws RestException{
         IntroRVO introRVO = new IntroRVO();
         AppPushAgreeRVO appPushAgreeRVO = new AppPushAgreeRVO();

         RestResponse<?> restResponse = new RestResponse<>();

         PopupRVO popupRVO = new PopupRVO();
         List<PopupRVO> popupRVOList = new ArrayList<PopupRVO>();

         String accessToken = appRequestSVO.getNkat();
         String refreshToken = appRequestSVO.getNkrt();
         String cstId = "";

         if(refreshToken != null && !"".equals(refreshToken)) {

             if(!jwtUtil.isValidToken(refreshToken)) {
                 LOG.info("사용자 인증값 오류");
                 throw new RestException("사용자 인증값이 잘못되었습니다.");
             }

             LOG.info("UserId : " + jwtUtil.getUserId(refreshToken));

             cstId = jwtUtil.getUserId(refreshToken);
         }

         try {
             restResponse = (RestResponse<?>) restUtil
                     .sendGETRestFul(dspApiUrl + "/app/getCustomerMktAgree/"+cstId, RestResponse.class, restUtil.getHeader()).getBody();

         } catch (Exception e) {
             LOG.error("api 통신중 오류발생", e);
             throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "api 통신중 오류발생");
         }

         LOG.info("restResponse.getResultCode():"+restResponse.getResultCode());

         appPushAgreeRVO =  objectMapper.convertValue(restResponse.getData(), AppPushAgreeRVO.class);
         
         /* KSHOPSR-10161 마케팅 푸시 수신동의 팝업 미노출 */
         /*
         if("N".equals(appPushAgreeRVO.getMktInfoClltAgrmYn())) {
             int agreePopExpireDay = appPushAgreeRVO.getAgreePopExpireDay() != null ? Integer.parseInt(appPushAgreeRVO.getAgreePopExpireDay()) : 7;
             popupRVO.setType("001");
             popupRVO.setImgUrl("https://imgs.kshop.co.kr/d2/emc/202205/27/20220527181041b03d220.png");
             popupRVO.setBtnLinkUrl(domain + "/display/api/app/customer/mkt/agree");
             popupRVO.setPopNotExpoDurDdCunt(agreePopExpireDay);
             popupRVOList.add(popupRVO);
         }
         */
         
         introRVO.setPopupRVOList(popupRVOList);

         return introRVO;
     }

	@SuppressWarnings("unchecked")
	@Override
	public ApgCheckPlayRVO checkPlayAlphagi(String accessToken, String playType) throws RestException {

		RestResponse<ApgCheckPlayRVO> restResponse = new RestResponse<ApgCheckPlayRVO>();

		String errMsg = null;

		try {

			/* doit5 playType 변환 */
			switch (playType) {
    		case "ML":	playType = "Live-K";	break;
    		case "KP":	playType = "K-player";	break;
			/* default: 그 이외 파라미터 doit5 정의에 따름 */
    		}

			LOG.info("AccessToken: {}", accessToken);

			if(jwtUtil.isValidToken(accessToken)) {

				String cstId = jwtUtil.getUserId(accessToken);

				ApgCheckPlaySVO apgCheckPlaySVO = new ApgCheckPlaySVO();

				/* 고객번호 암호화 */
				String encCstId = aes256Cipher.encrypt(cstId);
				LOG.info("cstId: {} | encCstId: {} | decCstId: {} ", cstId, encCstId, aes256Cipher.decrypt(encCstId));

				apgCheckPlaySVO.setEncCstId(encCstId);
	        	apgCheckPlaySVO.setPlayType(playType);
				/* 서버 시각 세팅 */
	        	apgCheckPlaySVO.setTm(StringUtil.getLocalDateTime("yyyyMMdd"));

				restResponse = (RestResponse<ApgCheckPlayRVO>) restUtil
		                    .sendPOSTRestFul(dspApiUrl + "/app/alphagi/check/play", apgCheckPlaySVO, RestResponse.class, restUtil.getHeader()).getBody();

				if(!HttpStatus.OK.toString().equals(restResponse.getResultCode()))
					errMsg = restResponse.getResultMessage();

            }else
            	throw new Exception("사용자 인증값이 잘못되었습니다.");

		}catch (RestException | ResourceAccessException e) {
			LOG.error("API 서버 통신 오류", e);
			errMsg = "API 통신 중 오류가 발생하였습니다.";
		}catch (Exception e) {
			LOG.error("API 오류", e);
	        errMsg = e.getMessage();
        }

		if(StringUtil.isNotEmpty(errMsg))
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, errMsg);

		return objectMapper.convertValue(restResponse.getData(), ApgCheckPlayRVO.class);
	}

	private void comparePopupOrder(List<PopupRVO> popupRVOList, List<PopupRVO> emPopupRVOList) {
        int popupOrder = 0;
        int emPopupOrder = 0;
        int popupRollingTime = 3;
        int emPopupRollingTime = 3;
        int popNotExpoDurDdCunt = 0;
        int emPopNotExpoDurDdCunt = 0;

        if(popupRVOList.size() != 0) {
        	popupOrder = popupRVOList.get(0).getOrder();
        	popupRollingTime = popupRVOList.get(0).getRollingTime();
        	popNotExpoDurDdCunt = popupRVOList.get(0).getPopNotExpoDurDdCunt();
        }

        if(emPopupRVOList.size() != 0) {
        	emPopupOrder = emPopupRVOList.get(0).getOrder();
        	emPopupRollingTime = emPopupRVOList.get(0).getRollingTime();
        	emPopNotExpoDurDdCunt = emPopupRVOList.get(0).getPopNotExpoDurDdCunt();
        }

        if(popupOrder <= emPopupOrder) {
        	// 일반 팝업
        	if(popupRVOList.size() != 0) {
        		for(PopupRVO popupRVO : popupRVOList) {
        			if(!popupRVO.getImgUrl().startsWith("http")) {
        				popupRVO.setImgUrl(staticUrlManager.imgDomain()+popupRVO.getImgUrl());
        			}
        			popupRVO.setOrder(2);
        			popupRVO.setRollingTime(popupRollingTime);
        			popupRVO.setPopNotExpoDurDdCunt(popNotExpoDurDdCunt);
        		}
        	}

        	// 임직원 팝업
        	if(emPopupRVOList.size() != 0) {
        		for(PopupRVO popupRVO : emPopupRVOList) {
        			if(!popupRVO.getImgUrl().startsWith("http")) {
        				popupRVO.setImgUrl(staticUrlManager.imgDomain()+popupRVO.getImgUrl());
        			}
        			popupRVO.setOrder(3);
        			popupRVO.setRollingTime(emPopupRollingTime);
        			popupRVO.setPopNotExpoDurDdCunt(emPopNotExpoDurDdCunt);
        		}
        	}
        }else if(popupOrder > emPopupOrder) {
        	// 일반 팝업
        	if(popupRVOList.size() != 0) {
        		for(PopupRVO popupRVO : popupRVOList) {
        			if(!popupRVO.getImgUrl().startsWith("http")) {
        				popupRVO.setImgUrl(staticUrlManager.imgDomain()+popupRVO.getImgUrl());
        			}
        			popupRVO.setOrder(3);
        			popupRVO.setRollingTime(popupRollingTime);
        			popupRVO.setPopNotExpoDurDdCunt(popNotExpoDurDdCunt);
        		}
        	}

        	// 임직원 팝업
        	if(emPopupRVOList.size() != 0) {
        		for(PopupRVO popupRVO : emPopupRVOList) {
        			if(!popupRVO.getImgUrl().startsWith("http")) {
        				popupRVO.setImgUrl(staticUrlManager.imgDomain()+popupRVO.getImgUrl());
        			}
        			popupRVO.setOrder(2);
        			popupRVO.setRollingTime(emPopupRollingTime);
        			popupRVO.setPopNotExpoDurDdCunt(emPopNotExpoDurDdCunt);
        		}
        	}
        }
	}

	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<?> loginLogInsert(LoginLogRVO lgnLog) throws RestException {
		RestResponse<?> restResponse = null;
		
		try {
			restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(custordWasUrl + "/web/api/customer/loginLogInsert", lgnLog, RestResponse.class, restUtil.getHeader())).getBody();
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
}
