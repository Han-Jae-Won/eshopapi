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

package com.kth.nkshop.emtc.dsp.api.dao.dspdb;

import com.kth.nkshop.emtc.domain.kplayy.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
@Repository
public interface KplayyDspDbMapper {

    List<KplayyMainCategoryListVo> getMainCategoryList(KplayyCategoryVo kplayyCategoryVo);

    List<KplayyContentsListVo> getContentList(KplayyCategoryVo kplayyCategoryVo);

    List<KplayyMainWatchListVo> getMainWatchList(@Param("watches") List<com.kth.nkshop.emtc.domain.kplayy.KplayyMainWatchListVo> rawWatchData);

    List<KplayyCategoryContentsListVo> getCategoryContentsList(KplayyApiContentVo kplayyApiContentVo);
    String getCateNm(KplayyApiContentVo kplayyApiContentVo);

    KplayyContentDetailVo getContentDetail(KplayyApiContentVo kplayyApiContentVo);
    KplayyContentDetail2Vo getContentDetail2(KplayyApiContentVo kplayyApiContentVo);

    List<KplayySeriesGroupVo> getSeriesGroup(@Param("salescd") String salescd);

    List<KplayySeriesListVo> getSeriesList(@Param("salescd") String salescd, @Param("cstId") String cstId );
    List<KPlayyEpisodeEntry> getEpisodeList(@Param("salescd") String salescd, @Param("cstId") String cstId );

    List<KplayyWithListVo> getWithList(KplayyContentDetailVo kplayyContentDetailVo);

    KplayyVodUrlVo getVodUrl(@Param("salescd") String salescd);
    
    List<IndividualSeasonEntry> getAssociatedSeriesList(@Param("salescd") String salescd);
    
    MainContent getMainContent();
    MainContent getCandidateMainContent();
    MainContent getSpecifiedMainContent(@Param("salescd") String salescd);
}