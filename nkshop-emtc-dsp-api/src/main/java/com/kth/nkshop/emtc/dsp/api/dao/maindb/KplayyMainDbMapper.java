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

package com.kth.nkshop.emtc.dsp.api.dao.maindb;

import com.kth.nkshop.emtc.domain.kplayy.KplayyApiContentVo;

import java.util.Date;
import java.util.HashMap;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface KplayyMainDbMapper {
    int insertWatchTable(KplayyApiContentVo kplayyApiContentVo);
    void updateWatchTable(KplayyApiContentVo kplayyApiContentVo);
    
    com.kth.nkshop.emtc.domain.kplayy.EmcCstVodWatchH selectWatchRow(KplayyApiContentVo kplayyApiContentVo);
    int updateWatchRow(KplayyApiContentVo kplayyApiContentVo);
    int insertWatchRow(KplayyApiContentVo kplayyApiContentVo);
    
    com.kth.nkshop.emtc.domain.kplayy.EmcCstDdVodWatchH selectDailyWatchTable(@Param("now") Date now, @Param("cstId") String cstId, @Param("salescd") String salescd );
    int updateDailyWatchTable(@Param("now") Date now, @Param("cstId") String cstId, @Param("salescd") String salescd, @Param("watchTime") Integer watchTime );
    int insertDailyWatchTable(@Param("now") Date now, @Param("cstId") String cstId, @Param("salescd") String salescd, @Param("watchTime") Integer watchTime );
    
    List<com.kth.nkshop.emtc.domain.kplayy.KplayyMainWatchListVo> getMainWatchList(@Param("cstId") String cstId);
    Integer getVodLastPlayTime(@Param("cstId") String cstId, @Param("salescd") String salescd);
    
    List<com.kth.nkshop.emtc.domain.kplayy.EmcCstVodWatchH> getLastPlayPositions(@Param("cstId") String cstId, @Param("salescds") List<String> salescds);
    
    com.kth.nkshop.emtc.domain.kplayy.CustomerGradeInfo getCustomerGrade(@Param("cstId") String cstId);
}
