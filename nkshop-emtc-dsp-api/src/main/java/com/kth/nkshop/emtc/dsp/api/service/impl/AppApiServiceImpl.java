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

package com.kth.nkshop.emtc.dsp.api.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.dsp.api.model.AppSplashImageDetail;
import lombok.extern.slf4j.Slf4j;
import org.apache.axis.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.alphagi.ApgCheckPlayRVO;
import com.kth.nkshop.emtc.domain.alphagi.ApgCheckPlaySVO;
import com.kth.nkshop.emtc.domain.app.AlertRVO;
import com.kth.nkshop.emtc.domain.app.AppInfoRVO;
import com.kth.nkshop.emtc.domain.app.AppInfoSVO;
import com.kth.nkshop.emtc.domain.app.AppManageRVO;
import com.kth.nkshop.emtc.domain.app.AppPushAgreeRVO;
import com.kth.nkshop.emtc.domain.app.AppPushAgreeSVO;
import com.kth.nkshop.emtc.domain.app.AppRequestSVO;
import com.kth.nkshop.emtc.domain.app.IntroRVO;
import com.kth.nkshop.emtc.domain.app.NotiAlertRVO;
import com.kth.nkshop.emtc.domain.app.PopupRVO;
import com.kth.nkshop.emtc.domain.app.SplashRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.AppDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.AppMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.FCCMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.SplashMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.AppApiService;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2019. 4. 29.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 4. 29.    pecman        최초작성
 *      </pre>
 */
@Service
@Slf4j
public class AppApiServiceImpl implements AppApiService{

    final String USR_TMNL_OS_CLSF_CD_003_IOS_ANDROID_ONLY = "003";
    final String USR_TMNL_OS_CLSF_CD_002_IOS_ONLY = "002";
    final String USR_TMNL_OS_CLSF_CD_001_ANDROID_ONLY = "001";

    @Autowired
    AppDspDbMapper appDspDbMapper;
    
    @Autowired
    AppMainDbMapper appMainDbMapper;
    
    @Autowired SplashMainDbMapper splashMainDbMapper;
    
    @Autowired
    private FCCMapper fccMapper;
    
    @Autowired
    private RestUtil restUtil;
    
    @Value("${emtc.gateway.url}")
    private String emtcGWUrl;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final Logger LOG = LoggerFactory.getLogger(AppApiServiceImpl.class);
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.AppApiService#getAppIntro(com.kth.nkshop.emtc.domain.app.AppInfoSVO)
     */
    @Override
    //@Cacheable()
    public IntroRVO getAppIntro(AppInfoSVO appInfoSVO) {
        IntroRVO introRVO = new IntroRVO();
        
        // try {
		// 	log.debug("appInfoSVO = " + objectMapper.writeValueAsString(appInfoSVO));
		// } catch (JsonProcessingException e) {
		// }
        
        List<AppManageRVO> appManageRVOList = new ArrayList<AppManageRVO>();

        AlertRVO alertRVO = new AlertRVO();
        NotiAlertRVO notiAlertRVO = null; 
        // //TO-BE 기존 종료쿼리 주석 후 오라클DB에서 같이 조회.
        //appInfoRVO = appDspDbMapper.getAppInfo(appInfoSVO);
        //appManageRVO = appDspDbMapper.getAppAlert(appInfoSVO);
        AppInfoRVO appInfoRVO = appMainDbMapper.getAppInfo(appInfoSVO);
        if(appInfoRVO == null) {
            appInfoRVO = new AppInfoRVO();
            appInfoRVO.setApltVrsnVal(appInfoSVO.getApltVrsnVal());
        }
        //전시공통정보: 앱 도메인정보 및 튜토리얼정보 조회
        CommInfoRVO commInfoRVO = appMainDbMapper.commInfoDetail("BASE","BASE_APP","baseInfo");
        if(commInfoRVO != null){
            appInfoRVO.setDmAddr(commInfoRVO.getUsrDfnt1Val());
            appInfoRVO.setTtrlUrlAddr(commInfoRVO.getUsrDfnt2Val());
        }

        appManageRVOList = appMainDbMapper.getAppAlert(appInfoSVO);

        appInfoSVO.setCtgrCdId("549"); // 카테고리 ID : 549(MC 홈)
        appInfoSVO.setPopExpoChnlTpCd("01"); //팝업노출채널 구분코드 : 01(전시팝업)
        if(DeviceUtil.compareVersion2("2.9.3", appInfoSVO.getApltVrsnVal()) > -1) {
        	appInfoSVO.setOldAppYn("Y");
        }
        
        List<PopupRVO> popupRVOList = appDspDbMapper.getPopupInfoList(appInfoSVO);
        
        appInfoSVO.setPopExpoChnlTpCd("04"); //팝업노출채널 구분코드 : 04(AOS종료팝업)
        //TO-BE 기존 종료쿼리 주석 후 오라클DB에서 같이 조회. 최근등록팝업 1개.
        appInfoSVO.setPopTpCd("40"); //팝업구분코드: 40(AOS종료팝업)
        //PopupRVO aosClosePopupRVO = appDspDbMapper.getPopupInfo(appInfoSVO);
        PopupRVO aosClosePopupRVO = appMainDbMapper.getAosClosePopup(appInfoSVO);
        
        appInfoSVO.setPopExpoChnlTpCd("05"); //팝업노출채널 구분코드 : 05(임직원팝업)
        List<PopupRVO> emPopupRVOList = appDspDbMapper.getPopupInfoList(appInfoSVO);
        
        /*
         * AS-IS 마지막버전으로 체크 > TO-BE 버전 전체 조회후 강제업데이트 체크 로직 추가
        if(appManageRVO != null) {
        	if(DeviceUtil.compareVersion(appInfoSVO.getApltVrsnVal(), appManageRVO.getApltVrsnVal()) == -1) {
        		String type = appManageRVO.getApltUpdClsfCd();
        		
    	        if(type != null && !type.equals("")) {
    	        	if(type.equals("01")) { // 일반
    	        		alertRVO.setType("1");
    	        	}else if(type.equals("02")) {   // 긴급
    	        		alertRVO.setType("2");
    	        	}else if(type.equals("03")) {   // 강제
    	        		alertRVO.setType("3");
    	        	}
    	        	alertRVO.setTitle(appManageRVO.getNtcTpcNm());
    	        	alertRVO.setMessage(appManageRVO.getNtcCnn());
    	        	alertRVO.setLinkUrl(appManageRVO.getLnkUrlAddr());
    	        	alertRVO.setPopExpoTms(appManageRVO.getPopExpoTms());
	        		
    	        	if(appManageRVO.getUsrTmnlOsClsfCd().equals("001")) {
    	        		// AOS(안드로이드)일 경우
    	        		alertRVO.setAosImgUrl(appManageRVO.getCtntPtNm() + appManageRVO.getCtntFlNm());
    	        	} else {
    	        		// IOS(아이폰)일 경우
    	        		alertRVO.setIosImgUrl(appManageRVO.getCtntPtNm() + appManageRVO.getCtntFlNm());
    	        	}
    	        }
        	}
        }
        */
        if (appManageRVOList != null && !appManageRVOList.isEmpty()) {
          String currentVersion = appInfoSVO.getApltVrsnVal();
           
          // 현재 버전보다 높은 버전만 필터링
          List<AppManageRVO> newerVersions = appManageRVOList.stream()
              .filter(rvo -> DeviceUtil.compareVersion2(currentVersion, rvo.getApltVrsnVal()) < 0)
              .collect(Collectors.toList());

          if (!newerVersions.isEmpty()) {
              // 최신 버전 (정렬 기준: 버전값 기준 내림차순)
              Optional<AppManageRVO> latestVersionOpt = newerVersions.stream()
                  .sorted((a, b) -> DeviceUtil.compareVersion2(b.getApltVrsnVal(), a.getApltVrsnVal()))
                  .findFirst();

              if (latestVersionOpt.isPresent()) {
                  AppManageRVO latestVersion = latestVersionOpt.get();

                  // 1. 최신 버전이 긴급이면 즉시 처리
                  if ("02".equals(latestVersion.getApltUpdClsfCd())) {
                      notiAlertRVO = new NotiAlertRVO();
                      if(StringUtil.isNotEmpty(appInfoSVO.getDmTpCd())) {
                          notiAlertRVO.setNotiUrl(latestVersion.getCtntPtNm());
                      }
                      alertRVO.setType("2");
                      alertRVO.setTitle(latestVersion.getNtcTpcNm());
                      alertRVO.setMessage(latestVersion.getNtcCnn());
                      alertRVO.setLinkUrl(latestVersion.getLnkUrlAddr());
                      alertRVO.setPopExpoTms(latestVersion.getPopExpoTms());

                      appInfoRVO.setLatestAppVersion(latestVersion.getApltVrsnVal());

                      //as-is대응
                      if (latestVersion.getCtntPtNm() != null && !latestVersion.getCtntPtNm().isEmpty()
                              && latestVersion.getCtntFlNm() != null && !latestVersion.getCtntFlNm().isEmpty()) {
                          if(latestVersion.getUsrTmnlOsClsfCd().equals("001")) {
                              // AOS(안드로이드)일 경우
                              alertRVO.setAosImgUrl(latestVersion.getCtntPtNm() + latestVersion.getCtntFlNm());
                          } else {
                              // IOS(아이폰)일 경우
                              alertRVO.setIosImgUrl(latestVersion.getCtntPtNm() + latestVersion.getCtntFlNm());
                          }
                      }

                  }
                  else {
                    // 2. 강제 업데이트("03") 먼저 찾기
                    Optional<AppManageRVO> forcedUpdateOpt = newerVersions.stream()
                        .filter(rvo -> "03".equals(rvo.getApltUpdClsfCd()))
                        .findFirst();

                    // 3. 없으면 일반 업데이트("01") 찾기
                    Optional<AppManageRVO> optionalUpdateOpt = newerVersions.stream()
                        .filter(rvo -> "01".equals(rvo.getApltUpdClsfCd()))
                        .findFirst();

                    AppManageRVO selected = forcedUpdateOpt.orElse(optionalUpdateOpt.orElse(null));
                    if (selected != null) {
                        String type = "03".equals(selected.getApltUpdClsfCd()) ? "3" : "1";

                        alertRVO.setType(type);
                        //마지막버전으로 설정
                        alertRVO.setTitle(latestVersionOpt.get().getNtcTpcNm());
                        alertRVO.setMessage(latestVersionOpt.get().getNtcCnn());
                        alertRVO.setLinkUrl(latestVersionOpt.get().getLnkUrlAddr());
                        alertRVO.setPopExpoTms(latestVersionOpt.get().getPopExpoTms());
                        if (latestVersion.getCtntPtNm() != null && !latestVersion.getCtntPtNm().isEmpty()
                            && latestVersion.getCtntFlNm() != null && !latestVersion.getCtntFlNm().isEmpty()) {
                            alertRVO.setImgUrl(latestVersion.getCtntPtNm() + latestVersion.getCtntFlNm());

                            if(latestVersion.getUsrTmnlOsClsfCd().equals("001")) {
                                // AOS(안드로이드)일 경우
                                alertRVO.setAosImgUrl(latestVersion.getCtntPtNm() + latestVersion.getCtntFlNm());
                            } else {
                                // IOS(아이폰)일 경우
                                alertRVO.setIosImgUrl(latestVersion.getCtntPtNm() + latestVersion.getCtntFlNm());
                            }
                        }

                        appInfoRVO.setLatestAppVersion(latestVersionOpt.get().getApltVrsnVal());
                    }
                  }
              }
          }
          else{
              appInfoRVO.setLatestAppVersion(appInfoSVO.getApltVrsnVal());
          }
        }
        else{
            appInfoRVO.setLatestAppVersion(appInfoSVO.getApltVrsnVal());
        }

        // 스플래시 조회
        List<SplashRVO> splashRVOList = new ArrayList<SplashRVO>();
        splashRVOList = splashMainDbMapper.getSplashInfoList(appInfoSVO);
        
        //TO-BE 동영상 우선체크 후 해상별 이미지 체크
        if(splashRVOList != null
            && !splashRVOList.isEmpty()
            && StringUtil.isEmpty(splashRVOList.get(0).getSplshPctrUrlAddr())) {
        
          SplashRVO selectedDetailSplash = splashRVOList.stream().findFirst().orElse(null);
          List<AppSplashImageDetail> resolutionList = null;
        //   if(selectedDetailSplash != null) {
        // 	try {
        // 		log.debug("selectedSplash = " + objectMapper.writeValueAsString(selectedDetailSplash));
        // 	} catch (JsonProcessingException e) {
        // 		// TODO Auto-generated catch block
        // 	}
        //   }
          
          // 해상도별 세부 이미지가 있는 경우 AS-IS IOS/AOS동시등록 > TO-BE 001:AOS 002:IOS 003:AOS/IOS 모두 조회로 변경 
          resolutionList = ( selectedDetailSplash != null 
                              && (USR_TMNL_OS_CLSF_CD_003_IOS_ANDROID_ONLY.equals(selectedDetailSplash.getUsrTmnlOsClsfCd())
                                  || USR_TMNL_OS_CLSF_CD_002_IOS_ONLY.equals(selectedDetailSplash.getUsrTmnlOsClsfCd())
                                  || USR_TMNL_OS_CLSF_CD_001_ANDROID_ONLY.equals(selectedDetailSplash.getUsrTmnlOsClsfCd()))
                                )? 
          		splashMainDbMapper.getAppSplashDetailImages(selectedDetailSplash.getApltSplshSeq(), appInfoSVO.getUsrTmnlOsClsfCd() ) 
          					: null;    // 현재 노출될 스플래시 정보에 사용자 단말 유형과 동일한 세부 이미지 조회
  
          AppSplashImageDetail selectedDetailImage = null;
  
          // 가로 세로 지정된 경우
          if(appInfoSVO.getScreenLonger() != null && appInfoSVO.getScreenShorter() != null && resolutionList != null && resolutionList.size() > 0){
              // OS 특정 해상도에 대응하도록 편성한 경우
              final double userAspectRatio = ((double) appInfoSVO.getScreenLonger() / (double) appInfoSVO.getScreenShorter());
              log.info("세부 스플래시 상세 유형 (전체 개수) = " + resolutionList.size());
              log.info("사용자 화면비 = " + appInfoSVO.getScreenLonger() + "x" + appInfoSVO.getScreenShorter() + " (" + userAspectRatio + ")");

              // 1. 특수 비율 (Z Fold / Z Flip) 먼저 체크
              final boolean isExtraWide = userAspectRatio >= 2.40 && userAspectRatio <= 2.48; // Z Fold 커버, Z Flip
              final boolean isNearSquare = userAspectRatio >= 1.15 && userAspectRatio <= 1.30;  // Z Fold

              AppSplashImageDetail specialMatchEntry = null;

              if (isExtraWide) {
                  log.info("특수 비율 매칭: Z Fold/Flip ({})", userAspectRatio);
                  // DB 리스트에서 'Z Fold/Flip'에 해당하는 코드를 가진 entry를 찾아 할당 (예: A220090)
                  specialMatchEntry = resolutionList.stream()
                          .filter(e -> "A220090".equals(e.getSplshImgDtlTpCd()))
                          .findFirst()
                          .orElse(null);
              } else if (isNearSquare) {
                  log.info("특수 비율 매칭: Z Fold ({})", userAspectRatio);
                  // DB 리스트에서 'Z Fold 메인'에 해당하는 코드를 가진 entry를 찾아 할당 (예: A050040)
                  specialMatchEntry = resolutionList.stream()
                          .filter(e -> "A070050".equals(e.getSplshImgDtlTpCd()))
                          .findFirst()
                          .orElse(null);
              }

              if (specialMatchEntry != null) {
                  selectedDetailImage = specialMatchEntry;
              } else {
                  log.info("세부 스플래시 상세 유형 = " + resolutionList.size());
                  for (AppSplashImageDetail entry : resolutionList) {
                      final String[] val = entry.getUsrDfnt2Val().split(":");
                      if (val.length != 2)
                          throw new IllegalArgumentException("화면비 형식을 X:Y 형태로 설정해 주세요");
                      double axis1 = Double.parseDouble(val[0]), axis2 = Double.parseDouble(val[1]);
                      if (axis1 < axis2) {  // 긴방향/짧은방향 할 수 있도록
                          double tmp = axis1;
                          axis1 = axis2;
                          axis2 = tmp;
                      }
                      final double aspectRatio = axis1 / axis2;
                      final double aspectRatioRangeStart = aspectRatio - 0.1, aspectRatioRangeEnd = aspectRatio + 0.1;
                      final boolean included = userAspectRatio >= aspectRatioRangeStart && userAspectRatio < aspectRatioRangeEnd;

                      log.info("사용자 화면비 = " + appInfoSVO.getScreenLonger() + "x" + appInfoSVO.getScreenShorter() + " (" + userAspectRatio + "), 비교 유형 = " + entry.getSplshImgDtlTpNm() + "(" + entry.getSplshImgDtlTpCd() + "), 비교 유형 화면비 = " + aspectRatio + ", 포함 = " + included);

                      if (included) {
                          selectedDetailImage = entry;
                          break;
                      }
                  }
              }
          }
          
          // 일치하는 이미지가 없으면 기본 노출 이미지
          if(selectedDetailImage == null) {
              selectedDetailImage = resolutionList != null && resolutionList.size() > 0 ? resolutionList.stream().filter( a ->  "Y".equals(a.getUsrDfnt4Val()) ).findFirst().orElse(null) : null;
          	// try {
  			// 	log.info("기본 이미지로 대체 - " + objectMapper.writeValueAsString(selectedDetailImage));
  			// } catch (JsonProcessingException e) {
  			// }
          }
          
          if(selectedDetailSplash != null && selectedDetailImage != null) {
              // 상세 스플래시 이미지가 있으면 그 URL 을 사용한다
          	// splashRVOList;
          	// selectedDetailImage;
          	selectedDetailSplash.setImgUrl(selectedDetailImage.getImgUrl());
          }
  
          if(selectedDetailImage == null)
              log.warn("사용할 수 있는 App Splash 이미지가 없습니다");
        
        }

        introRVO.setAppInfoRVO(appInfoRVO);
        introRVO.setSplashRVOList(splashRVOList);
        introRVO.setPopupRVOList(popupRVOList);
        introRVO.setAlertRVO(alertRVO);
        introRVO.setAosClosePopupRVO(aosClosePopupRVO);
        introRVO.setEmPopupRVOList(emPopupRVOList);
        
        //TO-BE 긴급알림추가
        introRVO.setNotiAlertRVO(notiAlertRVO);
        
        return introRVO;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.AppApiService#setCustomerPushAgree(com.kth.nkshop.emtc.domain.app.AppRequestSVO)
     */
    @Override
    public boolean setCustomerPushAgree(AppRequestSVO appRequestSVO) throws RestException{

        AppPushAgreeSVO appPushAgreeSVO = new AppPushAgreeSVO();
              
        appPushAgreeSVO.setApltVrsnVal(appRequestSVO.getAppVersion());
        
        if(appRequestSVO.getOs().equalsIgnoreCase("AOS")) {
            appPushAgreeSVO.setUsrTmnlOsClsfCd("001");
        }else if(appRequestSVO.getOs().equalsIgnoreCase("IOS")) {
            appPushAgreeSVO.setUsrTmnlOsClsfCd("002");
        }else {
            throw new RestException("잘못된 파라미터입니다.");
        }
        
        CommonUtil.setMcSystemId(appRequestSVO);
        
        appPushAgreeSVO.setCstId(appRequestSVO.getCstId());
        appPushAgreeSVO.setUsrTmnlOsVrsnVal(appRequestSVO.getOsVersion());
        appPushAgreeSVO.setUsrTmnlMdlNm(appRequestSVO.getDevice());
        appPushAgreeSVO.setUsrTmnlIdtfId(appRequestSVO.getUuid());
        appPushAgreeSVO.setPushDstTokenVal(appRequestSVO.getPushToken());
        appPushAgreeSVO.setPushRcvAgrmYn(appRequestSVO.getAgreeYn());
        appPushAgreeSVO.setInstprId(appRequestSVO.getInstprId());
        appPushAgreeSVO.setMdfprId(appRequestSVO.getMdfprId());
        appPushAgreeSVO.setMktPushRcvAgrmYn(appRequestSVO.getMktAgreeYn());
        
        appMainDbMapper.insertCustomerPushAgree(appPushAgreeSVO);
        
        return true;
    }
    
    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.dsp.api.service.AppApiService#setCustomerPushAgree(com.kth.nkshop.emtc.domain.app.AppRequestSVO)
    */
   @Override
   public AppPushAgreeRVO getCustomerPushAgree(String uuid, String cstId, String appVersion) throws RestException{

       AppPushAgreeSVO appPushAgreeSVO = new AppPushAgreeSVO();
       
       /*if("비회원".equals(cstId)) {
           if(StringUtils.isEmpty(uuid)) {
               return new AppPushAgreeRVO();
           }
           
           appPushAgreeSVO.setUsrTmnlIdtfId(uuid);
           appPushAgreeSVO.setCstId(cstId);
       }else {
           appPushAgreeSVO.setCstId(cstId);
       }*/
       
       LOG.info(">>>>> getCustomerPushAgree uuid ({}) , cstId ({})", uuid , cstId);
       
       if("비회원".equals(cstId)) {
           if(StringUtils.isEmpty(uuid)) {
               return new AppPushAgreeRVO();
           }
       }
       
       appPushAgreeSVO.setUsrTmnlIdtfId(uuid);
       appPushAgreeSVO.setCstId(cstId);
       appPushAgreeSVO.setApltVrsnVal(appVersion);
       LOG.info(">>>>> getCustomerPushAgree ({})", appPushAgreeSVO);
       AppPushAgreeRVO appPushAgreeRVO = appMainDbMapper.selectCustomerPushAgree(appPushAgreeSVO);
       if(appPushAgreeRVO == null) {
         appPushAgreeSVO.setCstId("");
         appPushAgreeSVO.setApltVrsnVal("");
         appPushAgreeRVO = appMainDbMapper.selectCustomerPushAgree(appPushAgreeSVO);
       }
       return appPushAgreeRVO;
   }
   
   /** 
   * [메소드 설명]
   * [params 설명]
   * [return 설명]
   * [throws 설명]
   * @see com.kth.nkshop.emtc.dsp.api.service.AppApiService#setCustomerPushAgree(com.kth.nkshop.emtc.domain.app.AppRequestSVO)
   */
  @Override
  public boolean setCustomerMktAgree(AppRequestSVO appRequestSVO) throws RestException{

      AppPushAgreeSVO appPushAgreeSVO = new AppPushAgreeSVO();
      
      CommonUtil.setMcSystemId(appRequestSVO);

      appPushAgreeSVO.setCstId(appRequestSVO.getCstId());
      appPushAgreeSVO.setMdfprId(appRequestSVO.getMdfprId());
      appPushAgreeSVO.setMktPushRcvAgrmYn(appRequestSVO.getMktAgreeYn());
      
      appMainDbMapper.updateCustomerMktAgree(appPushAgreeSVO);
      
      return true;
  }
  
  /** 
  * [메소드 설명]
  * [params 설명]
  * [return 설명]
  * [throws 설명]
  */
 @Override
 public AppPushAgreeRVO getCustomerMktAgree(String cstId) throws RestException{

     AppPushAgreeSVO appPushAgreeSVO = new AppPushAgreeSVO();
     AppPushAgreeRVO appPushAgreeRVO = new AppPushAgreeRVO();
     
     appPushAgreeSVO.setCstId(cstId);
     
     appPushAgreeRVO = appMainDbMapper.selectCustomerMktAgree(appPushAgreeSVO);
     
     String areePopExpireDay = fccMapper.searchSystemConfig("EMC_AGREE_POP_EXPIRE_DAY");
     appPushAgreeRVO.setAgreePopExpireDay(areePopExpireDay);
     
     return appPushAgreeRVO;
 }
 	
    @SuppressWarnings("unchecked")
	@Override
	public ApgCheckPlayRVO checkPlayAlphagi(ApgCheckPlaySVO apgCheckPlaySVO) throws RestException {
		
    	RestResponse<ApgCheckPlayRVO> restResponse = new RestResponse<ApgCheckPlayRVO>();
		
    	String errMsg = null;
    	
		try {
			
        	restResponse = (RestResponse<ApgCheckPlayRVO>) restUtil
	                    .sendPOSTRestFul(emtcGWUrl + "/alphagi/check/play", apgCheckPlaySVO, RestResponse.class, restUtil.getHeader()).getBody();
        	
        	if(!HttpStatus.OK.toString().equals(restResponse.getResultCode())) 
    			errMsg = restResponse.getResultMessage();
        	
		} catch (Exception e) {
	        errMsg = e.getMessage();
        }
		
		if(StringUtil.isNotEmpty(errMsg)) {
			LOG.error("API 서버 통신 오류 {}", errMsg);
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "API 통신 중 오류가 발생하였습니다.");
		}
    	
		return objectMapper.convertValue(restResponse.getData(), ApgCheckPlayRVO.class);
	}
}
