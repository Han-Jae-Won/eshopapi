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

package com.kth.nkshop.emtc.dsp.api.service;

import com.kth.nkshop.emtc.domain.kplayy.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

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

public interface KplayyApiService {

    List<KplayyMainCategoryListVo> getMainContentsList(KplayyCategoryVo kplayyCategoryVo);

    List<KplayyMainWatchListVo> getMainWatchList(KplayyApiContentVo kplayyApiContentVo);

    List<KplayyCategoryContentsListVo> getCategoryContentsList(KplayyApiContentVo kplayyApiContentVo);
    String getCateNm(KplayyApiContentVo kplayyApiContentVo);

    KplayyContentDetailVo getContentDetail(KplayyApiContentVo kplayyApiContentVo);
    KplayyContentDetail2Vo getContentDetail2(KplayyApiContentVo kplayyApiContentVo);

    List<KplayySeriesGroupVo> getSeriesGroup(String salescd);
    
    List<KplayySeriesListVo> getSeriesList(String cstId, String salesCd);
    List<KPlayyEpisodeEntry> getEpisodeList(String cstId, String salesCd);
    
    List<IndividualSeasonEntry> getSeasons(String salesCd);
    
    boolean isPlayingStatus(Integer videoTimeSeconds, Integer playingTimeSeconds);
    boolean isWatchFinished(Integer videoTimeSeconds, Integer playingTimeSeconds);
    
    List<com.kth.nkshop.emtc.domain.kplayy.EmcCstVodWatchH> getLastPlayPositions(String cstId, List<String> salescds);

    List<KplayyWithListVo> getWithList(String actNms, String staffNms, String genreList, String salesCd  /*KplayyContentDetailVo kplayyContentDetailVo */);

    int insertWatchTable(KplayyApiContentVo kplayyApiContentVo);
    void updateWatchTable(KplayyApiContentVo kplayyApiContentVo);

    KplayyVodUrlVo getVodUrl(GeneralRequestVo kplayyApiContentVo);    
    
    CustomerGradeInfo getCustomerGrade(String cstId);
    MainContent getMainContent(String cstId);
}
