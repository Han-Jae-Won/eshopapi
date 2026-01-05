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

package com.kth.nkshop.emtc.dsp.api.controller;

import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.kplayy.*;
import com.kth.nkshop.emtc.dsp.api.service.KplayyApiService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * [class 설명] 
 *
 * @author 20120016/김만수
 * @since 2021.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2020.03 			20120016		kplayy api
 *      </pre>
 */
@RestController
@RequestMapping(value = "/api/kplayy")
public class KplayyApiController {

    @Value("${kplayy.poster.img.path}")
    private String kplayyPosterImgPath;
    @Value("${kplayy.steelcut.img.path}")
    private String kplayySteelcutImgPath;
    
    @Autowired
    private MessageSource messageSource;
    
    @Autowired
    KplayyApiService kplayyApiService;
    
    private static final Logger LOG = LoggerFactory.getLogger(KplayyApiController.class);

    /**
     * '/display/api/kplayy/main'
     * @param kplayyApiContentVo
     * cst_id 고객 아이디
     * @return
     */
    @RequestMapping(value = "/main", method = RequestMethod.POST)
    @ResponseBody
    public KplayyResponse<KplayyApiContentVo> getMainContentsList(@RequestBody KplayyApiContentVo kplayyApiContentVo){

        KplayyResponse<KplayyApiContentVo> kplayyResponse = new KplayyResponse<>();

        try{
            KplayyCategoryVo kplayyCategoryVo = new KplayyCategoryVo();

            LocalDateTime today = LocalDateTime.now();

            kplayyCategoryVo.setToday(today);
            //카테고리별 컨텐츠 리스트
            List<KplayyMainCategoryListVo> categoryList = kplayyApiService.getMainContentsList(kplayyCategoryVo);
            
            // 고객 등급
            CustomerGradeInfo customerGradeInfo = kplayyApiService.getCustomerGrade(kplayyApiContentVo.getCstid()) ;
            kplayyResponse.setCustomer( customerGradeInfo );

            final boolean hasCstId = !StringUtils.isEmpty(kplayyApiContentVo.getCstid()) ;            
            if(hasCstId && customerGradeInfo.canPlayContent()){
                //시청이력 리스트
            	// 2021-03-31 :: GOLD/SILVER 등급만 기존 시청 이력 내려줌
                List<KplayyMainWatchListVo> watchList = kplayyApiService.getMainWatchList(kplayyApiContentVo);
                kplayyResponse.setWatchList(watchList);                                
            }
            
            // 메인 컨텐츠
            kplayyResponse.setMainContent(kplayyApiService.getMainContent(kplayyApiContentVo.getCstid()));
            
            kplayyResponse.setStatusCode(HttpStatus.OK.value());
            kplayyResponse.setMessage(HttpStatus.OK.name());
            kplayyResponse.setCategoryList(categoryList);

        }catch(Exception e){
            kplayyResponse.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            kplayyResponse.setMessage(HttpStatus.INTERNAL_SERVER_ERROR.name());
        }
        
        return kplayyResponse;
    }


    /**
     * /display/api/kplayy/contentlist
     * @param kplayyApiContentVo
     * category_idx 카테고리 인덱스
     * @return
     */
    @RequestMapping(value = "/contentlist", method = RequestMethod.POST)
    @ResponseBody
    public KplayyResponse<KplayyApiContentVo> getCategoryContentsList(@RequestBody KplayyApiContentVo kplayyApiContentVo){

        KplayyResponse<KplayyApiContentVo> kplayyResponse = new KplayyResponse<>();

        try{
            if(kplayyApiContentVo.getCategoryidx() > 0 ){
                LocalDateTime today = LocalDateTime.now();
                kplayyApiContentVo.setToday(today);

                //카테고리별 컨텐츠 리스트
                List<KplayyCategoryContentsListVo> categoryContentList = kplayyApiService.getCategoryContentsList(kplayyApiContentVo);
                String cateNm = kplayyApiService.getCateNm(kplayyApiContentVo);

                if(categoryContentList.size()>0){

                    for(int i=0;i<categoryContentList.size();i++){
                        categoryContentList.get(i).setPoster(kplayyPosterImgPath+"/L/L_" + categoryContentList.get(i).getGoodsCd() + ".jpg");
                    }

                    kplayyResponse.setStatusCode(HttpStatus.OK.value());
                    kplayyResponse.setMessage(HttpStatus.OK.name());
                    kplayyResponse.setList(categoryContentList);
                    kplayyResponse.setCategoryName(cateNm);
                }else{
                    kplayyResponse.setStatusCode(HttpStatus.NO_CONTENT.value());
                    kplayyResponse.setMessage(HttpStatus.NO_CONTENT.name());
                }
            }else{
                kplayyResponse.setStatusCode(HttpStatus.BAD_REQUEST.value());
                kplayyResponse.setMessage(HttpStatus.BAD_REQUEST.name());
            }

        }catch(Exception e){
            kplayyResponse.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            kplayyResponse.setMessage(HttpStatus.INTERNAL_SERVER_ERROR.name());
        }

        return kplayyResponse;
    }


    /**
     * /display/api/kplayy/contentdetail
     * @param kplayyApiContentVo
     * *salescd 매출상품코드
     * cstid 고객 아이디
     * @return
     */
    @RequestMapping(value = "/contentdetail", method = RequestMethod.POST)
    @ResponseBody
    public KplayyResponse<KplayyApiContentVo> getContentDetail(@RequestBody KplayyApiContentVo kplayyApiContentVo){

        KplayyResponse<KplayyApiContentVo> kplayyResponse = new KplayyResponse<>();

        try{
            if( StringUtils.isEmpty(kplayyApiContentVo.getSalescd())){
                kplayyResponse.setStatusCode(HttpStatus.BAD_REQUEST.value());
                kplayyResponse.setMessage(HttpStatus.BAD_REQUEST.name());
            }else{

                //컨텐츠 상세
                KplayyContentDetailVo contentDetail = kplayyApiService.getContentDetail(kplayyApiContentVo);

                if(contentDetail != null){

                	final boolean seriesYn = "Y".equals(contentDetail.getSeriesYn());
                    LOG.info("salescd [" + kplayyApiContentVo.getSalescd() + "] ==> SERIES");
                    
                    contentDetail.setCstid(kplayyApiContentVo.getCstid());

                    //시리즈인경우
                    if(seriesYn){

                        String seriesGroupSalescd = contentDetail.getSeriesGroup();
                        String originSalescd = contentDetail.getSalescd();
                        LOG.info("salescd [" + kplayyApiContentVo.getSalescd() + "] ==> seriesGroupSalescd = " + seriesGroupSalescd + ", originSalescd = " + originSalescd );
                        
                      //묶음 시리즈의 경우.
                        if(seriesGroupSalescd != null && !"".equals(seriesGroupSalescd)){
                        	LOG.info("묶음 시리즈 처리. 대체매출상품코드 ==> " + seriesGroupSalescd);
                            contentDetail.setSalescd(seriesGroupSalescd);
                        }

                        //시리즈 그룹
                        List<KplayySeriesGroupVo> seriesGroup = kplayyApiService.getSeriesGroup(contentDetail.getSalescd());
                        if(seriesGroup == null || seriesGroup.size() == 0) {
                        	// 시리즈 취급 받으려고 임시 조치
                        	KplayySeriesGroupVo self = new KplayySeriesGroupVo();
                        	self.setGroupSalescd(contentDetail.getSalescd());
                        	self.setGroupSort(1);
                        	seriesGroup = new LinkedList<>();
                        	seriesGroup.add(self);
                        }
                        contentDetail.setGroupList(seriesGroup);

                        //그룹에 해당하는 시리즈 회차 리스트
                        List<KplayySeriesListVo> seriesList = kplayyApiService.getSeriesList(kplayyApiContentVo.getCstid(), contentDetail.getSalescd());
                        LOG.info("loading series-list. salescd [" + contentDetail.getSalescd() + "/" + kplayyApiContentVo.getCstid() + "] ==> episode = " + seriesList.size());
                        contentDetail.setSeriesList(seriesList);
                        contentDetail.setSalescd(originSalescd);
                    }

                    //함께 볼만한 영화
                    List<KplayyWithListVo> withList = kplayyApiService.getWithList(contentDetail.getActnm(), contentDetail.getStaffnm(), contentDetail.getGenre(), contentDetail.getSalescd());
                    contentDetail.setWithList(withList);

                    kplayyResponse.setStatusCode(HttpStatus.OK.value());
                    kplayyResponse.setMessage(HttpStatus.OK.name());
                    kplayyResponse.setData(contentDetail);
                }else{
                    kplayyResponse.setStatusCode(HttpStatus.NO_CONTENT.value());
                    kplayyResponse.setMessage(HttpStatus.NO_CONTENT.name());
                }

            }

        }catch(Exception e){
            LOG.error("컨텐츠 상세 오류", e);

            kplayyResponse.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            kplayyResponse.setMessage(HttpStatus.INTERNAL_SERVER_ERROR.name());
        }

        return kplayyResponse;
    }


    /**
     * /display/api/kplayy/series
     * @param kplayyContentDetailVo
     * *salescd 상품매출코드
     * cstid 고객 아이디
     * @return
     */
    @RequestMapping(value = "/series", method = RequestMethod.POST)
    @ResponseBody
    public KplayyResponse<KplayyApiContentVo> getSeriesList(@RequestBody KplayyContentDetailVo kplayyContentDetailVo){

        KplayyResponse<KplayyApiContentVo> kplayyResponse = new KplayyResponse<>();

        try{
            if("".equals(kplayyContentDetailVo.getSalescd()) || kplayyContentDetailVo.getSalescd() == null){
                kplayyResponse.setStatusCode(HttpStatus.BAD_REQUEST.value());
                kplayyResponse.setMessage(HttpStatus.BAD_REQUEST.name());
            }else{
                //그룹에 해당하는 시리즈 회차 리스트
                List<KplayySeriesListVo> seriesList = kplayyApiService.getSeriesList(kplayyContentDetailVo.getCstid(), kplayyContentDetailVo.getSalescd());

                if(seriesList.size() > 0){
                    kplayyResponse.setStatusCode(HttpStatus.OK.value());
                    kplayyResponse.setMessage(HttpStatus.OK.name());
                    kplayyResponse.setSeriesList(seriesList);
                }else{
                    kplayyResponse.setStatusCode(HttpStatus.NO_CONTENT.value());
                    kplayyResponse.setMessage(HttpStatus.NO_CONTENT.name());
                }
            }

        }catch(Exception e){
            kplayyResponse.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            kplayyResponse.setMessage(HttpStatus.INTERNAL_SERVER_ERROR.name());
        }

        return kplayyResponse;
    }


    /**
     * /display/api/kplayy/timesave
     * @param kplayyApiContentVo
     * *salescd
     * *cstid
     * *savetime
     * @return
     */
    @RequestMapping(value = "/timesave", method = RequestMethod.POST)
    @ResponseBody
    public RestResponse<KplayyApiContentVo> setVodWatch(@RequestBody KplayyApiContentVo kplayyApiContentVo){

    	RestResponse<KplayyApiContentVo> kplayyResponse = new RestResponse<>();

        try{
            if( StringUtils.isEmpty(kplayyApiContentVo.getSalescd()) || StringUtils.isEmpty(kplayyApiContentVo.getCstid()) )   
            	return new RestResponse<KplayyApiContentVo>(HttpStatus.BAD_REQUEST, messageSource);
                        
        	// 마지막 시청 시각 갱신
            kplayyApiService.updateWatchTable(kplayyApiContentVo);
        	kplayyResponse.setResult(HttpStatus.OK, messageSource);
        	kplayyResponse.setData(kplayyApiContentVo);
        
        }catch(Exception e){
            LOG.error("error while kplayy timesave api", e);
            kplayyResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }

        return kplayyResponse;
    }
    



    /**
     * /display/api/kplayy/vodurl
     * @param kplayyApiContentVo
     * *salescd 매출 상품 코드
     * *cstid   고객 아이디
     * @return
     */
    @RequestMapping(value = "/vodurl", method = RequestMethod.POST)
    @ResponseBody
    public RestResponse<KplayyVodUrlVo> getVodurl(@RequestBody GeneralRequestVo req){

    	RestResponse<KplayyVodUrlVo> kplayyResponse = new RestResponse<>();

        try{
        	final String cstId = req.getCstId();
        	
        	if( StringUtils.isEmpty(req.getSalescd()) || StringUtils.isEmpty(cstId) )   
            	return new RestResponse<KplayyVodUrlVo>(HttpStatus.BAD_REQUEST, messageSource);
        	
        	KplayyVodUrlVo vodUrl = kplayyApiService.getVodUrl(req);

            if(vodUrl != null){
                kplayyResponse.setResult(HttpStatus.OK, HttpStatus.OK.name());
                kplayyResponse.setData(vodUrl);
            }else{
                kplayyResponse.setResult(HttpStatus.NOT_FOUND, messageSource);
            }

        }catch(Exception e){
        	LOG.error("error while getting kplayy vodurl api", e);
            kplayyResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }

        return kplayyResponse;
    }

    @RequestMapping(value = "/getSeriesContentInfo", method = RequestMethod.POST)
    @ResponseBody
    public RestResponse<SeriesContentInfo> getSeriesContentInfo(@RequestBody GeneralRequestVo req){

    	RestResponse<SeriesContentInfo> kplayyResponse = null;

        try{
            if( StringUtils.isEmpty(req.getSalescd()))
                throw new IllegalArgumentException("매출상품코드가 없습니다");
                
            //그룹에 해당하는 시리즈 회차 리스트
            List<KplayySeriesListVo> seriesList = kplayyApiService.getSeriesList(req.getCstId(), req.getSalescd());

            if(seriesList.size() > 0){
                List<IndividualSeasonEntry> seasons = kplayyApiService.getSeasons(req.getSalescd());
                
            	SeriesContentInfo data = new SeriesContentInfo();
            	data.setSeriesList(seriesList);
            	data.setSeasons(seasons);
            	
            	kplayyResponse = new RestResponse<>(data, HttpStatus.OK, messageSource);
            	                
            }else{
            	kplayyResponse = new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
            }
            
        }catch(IllegalArgumentException e) {
        	LOG.error("파라미터 오류 ", e);
        	kplayyResponse = new RestResponse<>(HttpStatus.BAD_REQUEST, messageSource);
        }catch(Exception e){
            kplayyResponse = new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }

        return kplayyResponse;
    }

    /**
     * /display/api/kplayy/contentdetail2
     * @param kplayyApiContentVo
     * *salescd 매출상품코드
     * cstid 고객 아이디
     * @return
     */
    @RequestMapping(value = "/contentdetail2", method = RequestMethod.POST)
    @ResponseBody
    public KplayyResponse<KplayyApiContentVo> getContentDetail2(@RequestBody KplayyApiContentVo kplayyApiContentVo){

        KplayyResponse<KplayyApiContentVo> kplayyResponse = new KplayyResponse<>();

        final Comparator<KPlayyEpisodeEntry> lastEpisodeComparator = (p1, p2) -> Long.compare(p2.getLastWatchDtm(), p1.getLastWatchDtm());

        try{
            if( StringUtils.isEmpty(kplayyApiContentVo.getSalescd())){
                kplayyResponse.setStatusCode(HttpStatus.BAD_REQUEST.value());
                kplayyResponse.setMessage(HttpStatus.BAD_REQUEST.name());
            }else{

                //컨텐츠 상세
                KplayyContentDetail2Vo contentDetail = kplayyApiService.getContentDetail2(kplayyApiContentVo);

                final boolean seriesYn = "Y".equals(contentDetail.getSeriesYn());
                LOG.info("salescd [" + kplayyApiContentVo.getSalescd() + "] ==> SERIES = " + seriesYn);
                
                if(!StringUtils.isEmpty(kplayyApiContentVo.getCstid()))
                	kplayyResponse.setCustomer( kplayyApiService.getCustomerGrade(kplayyApiContentVo.getCstid()) );
                
                if(contentDetail != null){

                    contentDetail.setCstid(kplayyApiContentVo.getCstid());

                    //함께 볼만한 영화
                    List<KplayyWithListVo> withList = kplayyApiService.getWithList(contentDetail.getActnm(), contentDetail.getStaffnm(), contentDetail.getGenre(), contentDetail.getSalescd());
                    contentDetail.setWithList(withList);
                    
                    //시리즈인경우
                    if(seriesYn){

                        String seriesGroupSalescd = contentDetail.getSeriesGroup();
                        String originSalescd = contentDetail.getSalescd();
                        LOG.info("salescd [" + kplayyApiContentVo.getSalescd() + "] ==> seriesGroupSalescd = " + seriesGroupSalescd + ", originSalescd = " + originSalescd );
                        
                        //묶음 시리즈의 경우.
                        if(seriesGroupSalescd != null && !"".equals(seriesGroupSalescd)){
                        	LOG.info("묶음 시리즈 처리. 대체매출상품코드 ==> " + seriesGroupSalescd);
                            contentDetail.setSalescd(seriesGroupSalescd);
                        }

                        //시리즈 그룹
                        List<KplayySeriesGroupVo> seriesGroup = kplayyApiService.getSeriesGroup(contentDetail.getSalescd());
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
                        	List<KPlayyEpisodeEntry> episodeList = kplayyApiService.getEpisodeList(kplayyApiContentVo.getCstid(), entry.getGroupSalescd());
                        	// 시청 이력을 MainDB 에서 불러오기
                        	List<com.kth.nkshop.emtc.domain.kplayy.EmcCstVodWatchH> playPositions = kplayyApiService.getLastPlayPositions(contentDetail.getCstid(), episodeList.stream().map(a -> a.getSalescd()).collect(Collectors.toList()));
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
                            	ep.setWatchFinished( kplayyApiService.isWatchFinished(ep.getVideoTime() * 60,  ep.getSavedTime() ) );
                            	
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
                        	lastView.setIsLastView(true);
                        }else {
                        	LOG.info("마지막 시청 이력 없음 --> 맨 처음 에피소드");
                        }
                        
                        contentDetail.setGroupList(allSeries);
                        
                        contentDetail.setSalescd(originSalescd);
                    }

                    kplayyResponse.setStatusCode(HttpStatus.OK.value());
                    kplayyResponse.setMessage(HttpStatus.OK.name());
                    kplayyResponse.setData(contentDetail);
                }else{
                    kplayyResponse.setStatusCode(HttpStatus.NO_CONTENT.value());
                    kplayyResponse.setMessage(HttpStatus.NO_CONTENT.name());
                }

            }

        }catch(Exception e){
            LOG.error("컨텐츠 상세 오류", e);

            kplayyResponse.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            kplayyResponse.setMessage(HttpStatus.INTERNAL_SERVER_ERROR.name());
        }

        return kplayyResponse;
    }

}
