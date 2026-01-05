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

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import com.kth.nkshop.emtc.domain.alliance.AllianceBroadCastScheduleInfoRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSearchGoodsAbleQtyRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSearchGoodsEnteuserRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSearchGoodsInfoRVO;
import com.kth.nkshop.emtc.domain.app.AppInfoSVO;
import com.kth.nkshop.emtc.domain.app.SplashRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockSVO;
import com.kth.nkshop.emtc.dsp.api.model.AppSplashImageDetail;

@Mapper
@Repository
public interface SplashMainDbMapper {
    List<AppSplashImageDetail> getAppSplashDetailImages(@Param("apltSplshSeq") Integer apltSplshSeq, @Param("usrTmnlOsClsfCd") String usrTmnlOsClsfCd);
    List<SplashRVO> getSplashInfoList(AppInfoSVO appInfoSVO);

}
