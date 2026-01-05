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

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.CipherException;
import com.kth.nkshop.emtc.domain.kplayy.*;
import com.kth.nkshop.emtc.dsp.api.controller.KplayyApiController;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.KplayyDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.dspdbwritable.KplayyWritableMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.KplayyMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.KplayyApiService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class KplayyApiServiceImpl implements KplayyApiService {
    @Value("${kplayy.poster.img.path}")
    private String kplayyPosterImgPath;
    @Value("${kplayy.steelcut.img.path}")
    private String kplayySteelcutImgPath;
    @Value("${kplayy.img.path}")
    private String kplayyImgPath;
    
    @Value("${kplayy.cdn.secure-token}")
    private String kplayyCDNSecureToken;

    private String vodPrefix = "https://vod.kshop.co.kr";
    private String vodPathPrefix = "/tkvod/_definst_/kplayy/vod/main/";
    private String hlsVodSuffix = "/playlist.m3u8";
    
    @Autowired
    Aes256Cipher cipher;
        
    private static final Logger LOG = LoggerFactory.getLogger(KplayyApiServiceImpl.class);
    final Comparator<KPlayyEpisodeEntry> lastEpisodeComparator = (p1, p2) -> Long.compare(p2.getLastWatchDtm(), p1.getLastWatchDtm());

    @Autowired
    KplayyDspDbMapper kplayyDspDbMapper;

    @Autowired
    KplayyWritableMapper kplayyWritableMapper;

    @Autowired
    KplayyMainDbMapper kplayyMainDbMapper;

    final SimpleDateFormat timestampFormatter = new SimpleDateFormat("yyyyMMddHHmmss");
    
    String compositeContentPosterImageUrl(String goodsCd, Date lastModifiedDate) {
    	return kplayyPosterImgPath+"/L/L_" + goodsCd + ".jpg" + (lastModifiedDate != null ? "?t=" + timestampFormatter.format(lastModifiedDate) : "");
    }
    
    String compositeStillcutUrl(String goodsCd, Integer seriesSort, Date lastModifiedDate) {
        return kplayySteelcutImgPath+"/STEEL_CUT/" + goodsCd + "_pst" + String.format("%02d", seriesSort) + ".jpg" + (lastModifiedDate != null ? "?t=" + timestampFormatter.format(lastModifiedDate) : "" );    	
    }

    // KSHOPSR-3324 :: 컨텐츠 상세 위에 표시되는 대표 스틸컷 
    // contentType = 'A' --> [goodscd]_pst01.jpg
    // contentType = 'B' --> [goodscd]_pst00.jpg
    // contentType = 'C' --> [salescd].jpg
    String compositeStillcutUrl(String contentType, String salesCd, String goodsCd, Integer seriesSort, Date lastModifiedDate) {
        return kplayySteelcutImgPath+"/STEEL_CUT/" + 
        				(
        				 "A".equals(contentType) ? goodsCd + "_pst" + String.format("%02d", seriesSort) :
        				 "B".equals(contentType) ? goodsCd + "_pst" + String.format("%02d", seriesSort) :
        				  salesCd
        				) 
        				+ ".jpg" + (lastModifiedDate != null ? "?t=" + timestampFormatter.format(lastModifiedDate) : "" );    	
    }
    
    String compositeMainContentImageUrl(Integer mainContentId, Date mdfDtm) {
    	return kplayyImgPath + "/main/MD_" + mainContentId + ".jpg?t=" + timestampFormatter.format(mdfDtm) ;
    }
    
    @Override
    public List<KplayyMainCategoryListVo> getMainContentsList(KplayyCategoryVo kplayyCategoryVo) {

        List<KplayyMainCategoryListVo> categoryList = new ArrayList<>();
        List<KplayyContentsListVo> contentList = new ArrayList<>();

        categoryList = kplayyDspDbMapper.getMainCategoryList(kplayyCategoryVo);
        contentList = kplayyDspDbMapper.getContentList(kplayyCategoryVo);

        for (int i = 0; i < categoryList.size(); i++) {
            int categoryIdx = categoryList.get(i).getCategoryIdx();

            List<KplayyContentsListVo> list = new ArrayList<>();
            for(KplayyContentsListVo item : contentList){
                if(item.getCategoryIdx() == categoryIdx){
                    item.setContentPoster( compositeContentPosterImageUrl(item.getGoodsCd(), item.getLastModifiedDate()) );  //  kplayyPosterImgPath+"/L/L_" + item.getGoodsCd() + ".jpg";
                    list.add(item);
                }
            }
            categoryList.get(i).setContentList(list);
        }

        return categoryList;
    }

    @Override
    public List<KplayyMainWatchListVo> getMainWatchList(KplayyApiContentVo kplayyApiContentVo) {

    	// 시청 내역 조회
        List<KplayyMainWatchListVo> rawList = kplayyMainDbMapper.getMainWatchList(kplayyApiContentVo.getCstid());
        
        // 시청 내역으로 시청 내역 데이터 완성
        List<KplayyMainWatchListVo> watchList = null;
        if(rawList != null && rawList.size() > 0) {
            watchList = kplayyDspDbMapper.getMainWatchList(rawList);
        	
            for(int i=0;i<watchList.size();i++){
//              watchList.get(i).setWatchSteelcut(kplayySteelcutImgPath + "/STEEL_CUT/" + watchList.get(i).getGoodsCd() + "_pst" + String.format("%02d", watchList.get(i).getSeriesSort()) + ".jpg");
              watchList.get(i).setWatchSteelcut(compositeStillcutUrl(watchList.get(i).getGoodsCd(), watchList.get(i).getSeriesSort(), watchList.get(i).getUpDate()));
            }
        }
        
        return watchList;
    }


    @Override
    public List<KplayyCategoryContentsListVo> getCategoryContentsList(KplayyApiContentVo kplayyApiContentVo) {

        List<KplayyCategoryContentsListVo> categoryContentsList = new ArrayList<>();

        categoryContentsList = kplayyDspDbMapper.getCategoryContentsList(kplayyApiContentVo);

        return categoryContentsList;
    }
    @Override
    public String getCateNm(KplayyApiContentVo kplayyApiContentVo) {

        String cateNm = kplayyDspDbMapper.getCateNm(kplayyApiContentVo);
        return cateNm;
    }

    public boolean isPlayingStatus(Integer videoTimeSeconds, Integer playingTimeSeconds) {
    	return playingTimeSeconds > 0 &&
    			Math.abs(videoTimeSeconds - playingTimeSeconds) > 120;
    }
    
    public boolean isWatchFinished(Integer videoTimeSeconds, Integer playingTimeSeconds) {
    	return playingTimeSeconds > 0 &&
    			Math.abs(videoTimeSeconds - playingTimeSeconds) <= 120;
    }
    
    @Override
    public KplayyContentDetailVo getContentDetail(KplayyApiContentVo kplayyApiContentVo) {

        KplayyContentDetailVo contentDetail = new KplayyContentDetailVo();

        // 마지막 재생 위치
        LOG.info("request data is " + kplayyApiContentVo.getCstid() + "/" + kplayyApiContentVo.getSalescd());
        Integer vodLastPlayTime = 0;
        if(!StringUtils.isEmpty(kplayyApiContentVo.getCstid()))
        	vodLastPlayTime = kplayyMainDbMapper.getVodLastPlayTime(kplayyApiContentVo.getCstid(), kplayyApiContentVo.getSalescd());
        
        if(vodLastPlayTime == null)
        	vodLastPlayTime = 0;        	
        
        contentDetail = kplayyDspDbMapper.getContentDetail(kplayyApiContentVo);
        
        if(contentDetail != null) {
        	//contentDetail.setPoster(kplayyPosterImgPath+"/L/L_" + contentDetail.getGoodsCd() + ".jpg");
            contentDetail.setPoster( compositeContentPosterImageUrl(contentDetail.getGoodsCd(), contentDetail.getUpDate()) );
            //contentDetail.setSteelcut1(kplayySteelcutImgPath+"/STEEL_CUT/" + contentDetail.getGoodsCd() + "_pst" + String.format("%02d", contentDetail.getSeriesSort()) + ".jpg");
            contentDetail.setSteelcut1(compositeStillcutUrl(contentDetail.getGoodsCd(), contentDetail.getSeriesSort(), contentDetail.getUpDate()));       
            
            //,if(emc.LAST_PLAY_TIME is null or abs( cast(playy.video_time as signed) * 60 - ifnull(emc.LAST_PLAY_TIME, 0)) <![CDATA[ < ]]> 120, 0, emc.LAST_PLAY_TIME)  as saved_time
            final Integer videoTimeInSecond = contentDetail.getVideoTime() * 60;
            
            int offset = Math.abs(videoTimeInSecond - vodLastPlayTime) < 120 ? 0 : vodLastPlayTime;
            contentDetail.setSavedTime(offset);
                        
            /* 2021-03-02 19:09 줄거리 줄바꿈을 CMS 에서 조절하는걸로 
            try {
	            String filteredSynopsis = contentDetail.getSynopsis().replaceAll("<br\\s?\\/?>", "");
	            contentDetail.setSynopsis(filteredSynopsis);
            }catch(Exception e) {
            }
            */
        }

        return contentDetail;
    }

    @Override
    public KplayyContentDetail2Vo getContentDetail2(KplayyApiContentVo kplayyApiContentVo) {

        KplayyContentDetail2Vo contentDetail = new KplayyContentDetail2Vo();

        // 마지막 재생 위치
        LOG.info("request data is " + kplayyApiContentVo.getCstid() + "/" + kplayyApiContentVo.getSalescd());
        Integer vodLastPlayTime = 0;
        if(!StringUtils.isEmpty(kplayyApiContentVo.getCstid()))
        	vodLastPlayTime = kplayyMainDbMapper.getVodLastPlayTime(kplayyApiContentVo.getCstid(), kplayyApiContentVo.getSalescd());
        
        if(vodLastPlayTime == null)
        	vodLastPlayTime = 0;        	
        
        contentDetail = kplayyDspDbMapper.getContentDetail2(kplayyApiContentVo);
        
        if(contentDetail != null) {
            contentDetail.setPoster( compositeContentPosterImageUrl(contentDetail.getGoodsCd(), contentDetail.getUpDate()) );
            
            // KSHOPSR-3324 :: 시리즈 VOD 인 경우 개별 시리즈 1회차가 아닌 개별 시리즈 스틸컷 사용            
            contentDetail.setSteelcut1(compositeStillcutUrl(contentDetail.getContentType(), contentDetail.getSalescd(),  contentDetail.getGoodsCd(), contentDetail.getSeriesSort(), contentDetail.getUpDate()));       
            
            final Integer videoTimeInSecond = contentDetail.getVideoTime() * 60;
            
            int offset = Math.abs(videoTimeInSecond - vodLastPlayTime) < 120 ? 0 : vodLastPlayTime;
            contentDetail.setSavedTime(offset);            
        }

        return contentDetail;
    }
    
    @Override
    public List<KplayySeriesGroupVo> getSeriesGroup(String salescd) {

        List<KplayySeriesGroupVo> seriesGroup = new ArrayList<>();

        seriesGroup = kplayyDspDbMapper.getSeriesGroup(salescd);

        return seriesGroup;
    }
    
    @Override
    public List<KplayySeriesListVo> getSeriesList(String cstId, String salesCd) {

        List<KplayySeriesListVo> seriesList = kplayyDspDbMapper.getSeriesList(salesCd, cstId);
        for(int i=0;i<seriesList.size();i++) {
            //String path = kplayySteelcutImgPath+"/STEEL_CUT/" + kplayyContentDetailVo.getGoodsCd() + "_pst" + String.format("%02d", seriesList.get(i).getSeriesSort()) + ".jpg";
        	String path = compositeStillcutUrl(seriesList.get(i).getGoodsCd(), seriesList.get(i).getSeriesSort(), seriesList.get(i).getUpDate());
            seriesList.get(i).setSeriesStillcutImageUrl(path);        	
        }

        return seriesList;
    }

    public List<KPlayyEpisodeEntry> getEpisodeList(String cstId, String salesCd) {

        List<KPlayyEpisodeEntry> seriesList = kplayyDspDbMapper.getEpisodeList(salesCd, cstId);
        for(int i=0;i<seriesList.size();i++) {
            //String path = kplayySteelcutImgPath+"/STEEL_CUT/" + kplayyContentDetailVo.getGoodsCd() + "_pst" + String.format("%02d", seriesList.get(i).getSeriesSort()) + ".jpg";
        	String path = compositeStillcutUrl(seriesList.get(i).getGoodscd(), seriesList.get(i).getSort(), seriesList.get(i).getUpDate());
            seriesList.get(i).setStillcutImageUrl(path);        	
        }

        return seriesList;
    }
    
    public List<com.kth.nkshop.emtc.domain.kplayy.EmcCstVodWatchH> getLastPlayPositions(String cstId, List<String> salescds){
    	
    	List<com.kth.nkshop.emtc.domain.kplayy.EmcCstVodWatchH> all = kplayyMainDbMapper.getLastPlayPositions(cstId, salescds);
    	return all;
    }

    @Override
    public List<KplayyWithListVo> getWithList(String actNms, String staffNms, String genreList, String salesCd /*,  KplayyContentDetailVo kplayyContentDetailVo*/) {

        List<KplayyWithListVo> withList = new ArrayList<>();

        List<KplayyWithListVo> withData = new ArrayList<>();

        //String actNms = kplayyContentDetailVo.getActnm();
        //String staffNms = kplayyContentDetailVo.getStaffnm();
        //String genreList = kplayyContentDetailVo.getGenre();

        KplayyContentDetailVo withSearch = new KplayyContentDetailVo();
        withSearch.setSalescd(/*kplayyContentDetailVo.getSalescd()*/ salesCd);
//        LocalDateTime today = LocalDateTime.now();
//        withSearch.setToday(today);


        if(!"".equals(genreList) && genreList != null){
            String genre[] = genreList.split(",");

            for(int i=0; i<genre.length;i++){
                withSearch.setGenre(genre[i]);
                withData = kplayyDspDbMapper.getWithList(withSearch);
                withList.addAll(withData);
                if(withList.size() >= 12) break;
            }
            withSearch.setGenre(null);
        }
        withList = removeDuplicateMovie(withList);

        if(!"".equals(actNms) && actNms != null && withList.size() < 12){
            String actNm[] = actNms.split(",");

            for(int i=0; i<actNm.length;i++){
                withSearch.setActnm(actNm[i]);
                withData = kplayyDspDbMapper.getWithList(withSearch);
                withList.addAll(withData);
                if(withList.size() >= 12) break;
            }
            withSearch.setActnm(null);
        }
        withList = removeDuplicateMovie(withList);

        if(!"".equals(staffNms) && staffNms != null && withList.size() < 12){
            String staffNm[] = staffNms.split(",");

            for(int i=0; i<staffNm.length;i++){
                withSearch.setStaffnm(staffNm[i]);
                withData = kplayyDspDbMapper.getWithList(withSearch);
                withList.addAll(withData);
                if(withList.size() >= 12) break;
            }
            withSearch.setStaffnm(null);
        }
        withList = removeDuplicateMovie(withList);

        List<KplayyWithListVo> reusltList = null;

        if(withList.size() >= 12){
            reusltList = withList.subList(0,12);
            
        }else{
            reusltList = withList;
        }
        
        // 포스터 경로 설정
        for(int i=0;i<reusltList.size();i++){
        	reusltList.get(i).setWithPoster( compositeContentPosterImageUrl(reusltList.get(i).getWithGoodscd(), reusltList.get(i).getUpDate()) );
        }
        
        return reusltList;
    }

    @Override
    public int insertWatchTable(KplayyApiContentVo kplayyApiContentVo) {
        int cnt = 0;
        cnt = kplayyMainDbMapper.insertWatchTable(kplayyApiContentVo);
        return cnt;
    }
    
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public void updateWatchTable(KplayyApiContentVo kplayyApiContentVo) {
    	
    	// 시청 기록 저장 #1
    	try {
    		//kplayyMainDbMapper.updateWatchTable(kplayyApiContentVo);
    		
    		com.kth.nkshop.emtc.domain.kplayy.EmcCstVodWatchH entry = kplayyMainDbMapper.selectWatchRow(kplayyApiContentVo);
    		if(entry != null)
    			kplayyMainDbMapper.updateWatchRow(kplayyApiContentVo);
    		else
    			kplayyMainDbMapper.insertWatchRow(kplayyApiContentVo);
    		
    	}catch(Exception e) {
    		LOG.error("재생 시간 기록 중 오류. cstId/salescd = " + kplayyApiContentVo.getCstid() + "/" + kplayyApiContentVo.getSalescd(), e);
    	}
    	
    	Date now = new Date();
    	
    	// 시청 기록 저장 #2
    	try {
    		
    		com.kth.nkshop.emtc.domain.kplayy.EmcCstDdVodWatchH entry = kplayyMainDbMapper.selectDailyWatchTable(now, kplayyApiContentVo.getCstid(), kplayyApiContentVo.getSalescd());
    		if(entry != null)
    			kplayyMainDbMapper.updateDailyWatchTable(now, kplayyApiContentVo.getCstid(), kplayyApiContentVo.getSalescd(), kplayyApiContentVo.getWatchtime());
    		else
    			kplayyMainDbMapper.insertDailyWatchTable(now, kplayyApiContentVo.getCstid(), kplayyApiContentVo.getSalescd(), kplayyApiContentVo.getWatchtime());
    		
    	}catch(Exception e) {
    		LOG.error("재생 시간2 기록 중 오류. cstId/salescd = " + kplayyApiContentVo.getCstid() + "/" + kplayyApiContentVo.getSalescd(), e);
    		
    	}
    }

    final int CONTINUE_PLAY_OFFSET = -3;
    
    String generateKtCdnJwtToken(String vodPhysicalPath, Date expireAt, String cstId) throws IllegalArgumentException, UnsupportedEncodingException, Exception, CipherException {
    	
    	Map<String, Object> headers = new HashMap<>();
    	headers.put("typ", "JWT");
    	headers.put("alg", "HS256");

    	final Algorithm algorithm = Algorithm.HMAC256(kplayyCDNSecureToken);

    	String generatedToken = JWT.create()
        .withIssuer("auth0")
        
        .withHeader(headers)
        
        .withExpiresAt(expireAt)
        .withClaim("path", vodPhysicalPath)            	
        .withClaim("kshopCstId", cipher.encrypt(cstId) )		// 퍼간 사람 잡기
        
        .sign(algorithm);
    	
    	return generatedToken;
    }
    
    @Override
    public KplayyVodUrlVo getVodUrl(GeneralRequestVo req) {
        KplayyVodUrlVo resp = new KplayyVodUrlVo();
        
        // 시작 지점, HD/SD 여부 조회
        Integer lastPlayTime = kplayyMainDbMapper.getVodLastPlayTime(req.getCstId(), req.getSalescd());
        if(lastPlayTime == null)
        	lastPlayTime = 0;
      	lastPlayTime += CONTINUE_PLAY_OFFSET;
      	if(lastPlayTime < 0)
      		lastPlayTime = 0;
        
        resp = kplayyDspDbMapper.getVodUrl(req.getSalescd());
        resp.setSavedTime(String.valueOf(lastPlayTime));
        
        if(resp != null ){
            
        	// 2021-03-30 :: MCN 컨텐츠 식별은 매출상품코드(salescd) 가 A 로 시작하는걸로 간주
        	final boolean isMcnVideo = req.getSalescd().startsWith("A"); // "MCN".equalsIgnoreCase(resp.getGoodscd());
        	String url;
        	
        	if(isMcnVideo) {
        		url = resp.getCdnUrl();
        		
        	}else {
                String physicalFilename = vodPathPrefix + req.getSalescd() + (("Y".equals(resp.getIsHd())) ? "_HD" : "_SD") + ".mp4";
                Calendar cal = Calendar.getInstance();
                //cal.add(Calendar.MINUTE, vodUrl.getVideoTime());
                cal.add(Calendar.MINUTE, Math.min(resp.getVideoTime(), 120));
                final Date expireAt = cal.getTime();
                
                String token = null;
                try{
                	token = generateKtCdnJwtToken(physicalFilename, expireAt, req.getCstId());
                }catch(Exception e) {
                	LOG.error("error while generating CDN token", e);
                	token = "";
                }
                
                LOG.info("physical filename = " + physicalFilename + " ==> token is " + token);
                url = vodPrefix + physicalFilename + hlsVodSuffix + "?token=" + token;        		
        	}
            
            resp.setVodUrl(url);
        }
        return resp;
    }



    private List<KplayyWithListVo> removeDuplicateMovie(List<KplayyWithListVo> list) {
        List<KplayyWithListVo> uniqList = new ArrayList<KplayyWithListVo>();

        for (int i = 0; i < list.size(); i++) {
            boolean isDup = false;
            for (int j = i + 1; j < list.size(); j++) {
                if (list.get(j).getWithSalescd().equals(list.get(i).getWithSalescd())) {
                    isDup = true;
                    break;
                }
            }
            if (!isDup)
                uniqList.add(list.get(i));
        }

        return uniqList;
    }

	@Override
	public List<IndividualSeasonEntry> getSeasons(String salesCd) {
		return kplayyDspDbMapper.getAssociatedSeriesList(salesCd);
	}

	final SimpleDateFormat gradeApDateSdf = new SimpleDateFormat("yy.MM.dd");
	final SimpleDateFormat fullDateSdf = new SimpleDateFormat("yyyy.MM.dd");
	
	final static HashMap<String, String> validCustomerGrades = new HashMap<>();
	
	static {
		validCustomerGrades.put("111", "GOLD");
		validCustomerGrades.put("121", "SILVER");
		validCustomerGrades.put("131", "FAMILY");		
	}
	
	final String defaultCustomerGrade = "131";
	
	@Override
	public CustomerGradeInfo getCustomerGrade(String cstId) {
		CustomerGradeInfo info = null;
		
		if(!StringUtils.isEmpty(cstId))
			info = kplayyMainDbMapper.getCustomerGrade(cstId);
		
		if(info != null) {
			if(!validCustomerGrades.containsKey(info.getCstGdTpCd())) {
				LOG.info("조회된 고객 등급[" + info.getCstGdTpCd() + "] ==> 기본 등급 처리");
				info = null;	// 기본값 처리
			}
		}
		
		if(info == null) {
			// 고객 등급 정보가 없거나, 로그인 상태가 아닌 경우
			info = new CustomerGradeInfo();
			
			// FAMILY 로 처리
			info.setCstGdTpCd(defaultCustomerGrade);
			info.setCstGdTpNm(validCustomerGrades.get(defaultCustomerGrade));						
		}
		
		// 등급 산정 기간 
		Calendar cal = Calendar.getInstance();
		// 시작 : 7개월전 21일
		cal.set(Calendar.DAY_OF_MONTH, 1);
		cal.add(Calendar.MONTH, -7);			
		cal.set(Calendar.DAY_OF_MONTH, 21);
		info.setCstGdApDateFrom( gradeApDateSdf.format(cal.getTime()) );
		
		// 끝 : 지난달 20일
		Calendar cal2 = Calendar.getInstance();
		cal2.set(Calendar.DAY_OF_MONTH, 1);
		cal2.add(Calendar.MONTH, -1);
		cal2.set(Calendar.DAY_OF_MONTH, 20);
		info.setCstGdApDateTo( gradeApDateSdf.format(cal2.getTime()) );
		
		LOG.info("등급 산정 기간 - " + fullDateSdf.format(cal.getTime()) + " ~ " + fullDateSdf.format(cal2.getTime()) );
		
		return info;
	}

	@Override
	public MainContent getMainContent(String cstId) {
		MainContent mainContent = kplayyDspDbMapper.getMainContent();
		if(mainContent == null)
			mainContent = kplayyDspDbMapper.getCandidateMainContent();
		
		if(mainContent != null) {
			KplayyApiContentVo vo = new KplayyApiContentVo();
			vo.setSalescd(mainContent.getSalescd());
			
			KplayyContentDetailVo contentDetail = kplayyDspDbMapper.getContentDetail(vo);
	        
			if(contentDetail != null) {
                final boolean seriesYn = "Y".equals(contentDetail.getSeriesYn());
                
                String selectedSalescd = null;
                if(seriesYn){
    				// 시리즈인 경우만 처리 : 이어보기 or 첫번째
                    contentDetail.setCstid(cstId);

                    String seriesGroupSalescd = contentDetail.getSeriesGroup();
                    
                    //묶음 시리즈의 경우.
                    if(seriesGroupSalescd != null && !"".equals(seriesGroupSalescd)){
                    	LOG.info("묶음 시리즈 처리. 대체매출상품코드 ==> " + seriesGroupSalescd);
                        contentDetail.setSalescd(seriesGroupSalescd);
                    }

                    //시리즈 그룹
                    List<KplayySeriesGroupVo> seriesGroup = getSeriesGroup(contentDetail.getSalescd());
                    if(seriesGroup == null || seriesGroup.size() == 0) {
                    	// 시리즈 취급 받으려고 임시 조치
                    	KplayySeriesGroupVo self = new KplayySeriesGroupVo();
                    	self.setGroupSalescd(contentDetail.getSalescd());
                    	self.setGroupSort(1);
                    	seriesGroup = new LinkedList<>();
                    	seriesGroup.add(self);
                    }
                    
                    List<KPlayySeriesEntry> allSeries = new LinkedList<>();
                    List<KPlayyEpisodeEntry> allEpisodes = new LinkedList<>();
                    
                    KPlayyEpisodeEntry previousEntry = null;
                    
                    for(KplayySeriesGroupVo entry : seriesGroup) {
                    	
                    	KPlayySeriesEntry series = new KPlayySeriesEntry();
                    	series.setGroupName(entry.getGroupName());
                    	series.setGroupSalescd(entry.getGroupSalescd());
                    	series.setGroupSort(entry.getGroupSort());
                    	                        	
                    	// 개별 시즌의 에피소드 목록 불러오기
                    	List<KPlayyEpisodeEntry> episodeList = getEpisodeList(cstId, entry.getGroupSalescd());
                    	// 시청 이력을 MainDB 에서 불러오기
                    	List<com.kth.nkshop.emtc.domain.kplayy.EmcCstVodWatchH> playPositions = getLastPlayPositions(contentDetail.getCstid(), episodeList.stream().map(a -> a.getSalescd()).collect(Collectors.toList()));
                    	// allEpisodePlayPositions.addAll( playPositions );
                    	
                    	for(int i=0;i<episodeList.size();i++) {
                    		KPlayyEpisodeEntry ep = episodeList.get(i);
                        	EmcCstVodWatchH watchEntry = playPositions != null ? playPositions.stream().filter(a -> a.getVodSlsPrdId().equals(ep.getSalescd())).findFirst().orElse(null) : null;
                        	int pos = (int)(watchEntry != null ? watchEntry.getLastPlayTime() : 0);
                        	ep.setSavedTime(pos);
                        	ep.setIsLastView(false);
                        	ep.setLastWatchDtm(watchEntry != null ? watchEntry.getMdfDtm().getTime() : 0);
                        	// LOG.info(" 재생 시간 설정 -- " + ep.getSalescd() + ":" + ep.getName() + " ==> " + ep.getSavedTime() + "@" + ep.getLastWatchDtm());
                        	
                        	// 마지막 재생 시간
                        	ep.setWatchFinished( isWatchFinished(ep.getVideoTime() * 60,  ep.getSavedTime() ) );
                        	
                        	// linked list
                        	if(previousEntry != null)
                        		previousEntry.setNext( ep );
                        	previousEntry = ep;
                        }
                        
                        allEpisodes.addAll(episodeList);
                    	series.setEpisodes(episodeList);
                    	allSeries.add(series);
                    	
                    }

                    // 마지막 재생 : 시청 이력 있는것 중에 가장 최근 시청한 에피소드
                    KPlayyEpisodeEntry lastView = allEpisodes.stream().filter(a -> a.getLastWatchDtm() > 0).sorted(lastEpisodeComparator).findFirst().orElse(null);
                    if(lastView != null) {
                    	if(lastView.getWatchFinished()) {
                        	LOG.info("마지막 시청한 항목 [" + lastView.getSalescd() + ":" + lastView.getName() + "] 이 완료 처리되어 있어 다음 회차로 넘김");
                        	lastView = lastView.getNext();                   
                    		
                    	}else {
                    		LOG.info("재생중 컨텐츠 [" + lastView.getSalescd() + ":" + lastView.getName() + "] 이 완료 처리되어 있어 다음 회차로 넘김");
                    	}
                    }else {
                    	LOG.info("시청 이력 없음");
                    }
                    
                    // 전체 매체시리즈에 대해 마지막 재생 정보 읽기                        
                    // 마지막 시청 중 컨텐츠(마지막 보던 EP 또는 마지막 완료 EP의 다음 컨텐츠) 
                    if(lastView != null) {
                    	LOG.info("마지막 시청 이력 " + lastView.getSort() + ":" + lastView.getName() + " -- " + lastView.getSalescd());
                    	selectedSalescd = lastView.getSalescd();
                    }else {
                    	LOG.info("마지막 시청 이력 없음 --> 맨 처음 에피소드. 에피소드 갯수=" + allEpisodes.size() );
                    	selectedSalescd = allEpisodes.size() > 0 ? allEpisodes.get(0).getSalescd() : null;
                    }
                    if(selectedSalescd != null) {
                    	mainContent.setSalescd(selectedSalescd);
                    	LOG.info("메인 컨텐츠 대상 변뎡 --- " + selectedSalescd + " ==> " + mainContent.getTitle());
                    }
                                        
                }else {
                	// 단품VOD
                }	
			}else {
				LOG.info("조회 오류 " + vo.getSalescd());
			}
		}
			
		if(mainContent != null) {
			mainContent.setImageUrl( compositeMainContentImageUrl(mainContent.getMainContentId(), mainContent.getMdfDtm()));			
			
			// 2021-03-26 :: 줄바꿈 처리 (enter ->
			mainContent.setDesc( mainContent.getDesc().replaceAll("\n", "<br/>") );
		}
		return mainContent;
	}


}
