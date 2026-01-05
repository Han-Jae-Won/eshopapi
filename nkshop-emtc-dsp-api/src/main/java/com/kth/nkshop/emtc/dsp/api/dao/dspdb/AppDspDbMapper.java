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

import java.util.List;

import com.kth.nkshop.emtc.dsp.api.model.AppSplashImageDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.app.AppInfoRVO;
import com.kth.nkshop.emtc.domain.app.AppInfoSVO;
import com.kth.nkshop.emtc.domain.app.AppManageRVO;
import com.kth.nkshop.emtc.domain.app.PopupRVO;
import com.kth.nkshop.emtc.domain.app.SplashRVO;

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
@Mapper
@Repository
public interface AppDspDbMapper {
	AppInfoRVO getAppInfo(AppInfoSVO appInfoSVO);
    AppManageRVO getAppAlert(AppInfoSVO appInfoSVO);
    List<SplashRVO> getSplashInfoList(AppInfoSVO appInfoSVO);
    List<PopupRVO> getPopupInfoList(AppInfoSVO appInfoSVO);
    PopupRVO getPopupInfo(AppInfoSVO appInfoSVO);
}
