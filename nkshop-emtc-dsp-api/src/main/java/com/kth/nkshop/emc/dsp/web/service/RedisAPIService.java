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
package com.kth.nkshop.emc.dsp.web.service;

import java.util.LinkedHashMap;
import java.util.List;


/**
 * Luascript raw data 조회 Redis API Service
 *
 * @author 모바일개발팀 boseong.hwang
 * @since 2021. 2. 15.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일             수정자     수정내용	
 * ----------         ------   -------------------
 * 2021. 2. 15.      모바일개발팀 boseong.hwang   최초 생성
 * </pre>
 */
public interface RedisAPIService {
	public List<String> getBestProductSummaryListAll(String ctgrCdId, String expoMmrClsfCd, String cstId,int startRow,int rowPerPage) throws Exception;
	public List<String> getBroadcastTvshopping(String searchDate) throws Exception;
	public List<String> getDisplayCategory(String ctgrCdId) throws Exception;
	public List<String> getDisplayCategoryList(String expoMdaTpCd, String storeClsfCd) throws Exception;
	public List<String> getDisplayTemplate(String tmplNo) throws Exception;
	public List<String> getDpCornerTitles(String ctgrCdId, String tmplNo, String dpCrnNo, String dpCrnItmNo, String dpPrdId) throws Exception;
	public List<String> getImgBannerList(String ctgrCdId, String tmplNo, String dpCrnNo, String dpCrnItmNo, String expoMdaTpCd) throws Exception;
	public List<String> getProductSummaryByScoreDpTemplate(String ctgrCdId, String tmplNo, String dpCrnNo, String dpCrnItmNo, String expoMmrClsfCd, String expoMdaTpCd, String cstId) throws Exception;
	public List<String> getProductSummaryByScoreTVShopping(String brdSchedId, String expoMmrClsfCd, String cstId) throws Exception;
	public List<String> getProductSummaryListAll(String spdpId, String expoMmrClsfCd, String cstId) throws Exception;
	public List<String> getProductSummaryByScoreSpecialplan(String spdpId, String spdpDtlNo, String expoMmrClsfCd, String cstId) throws Exception;
	public List<String> getRecentProduct(String cstId) throws Exception;
	public List<String> getRecentProductNew(String cstId, String expoMmrClsfCd) throws Exception;
	public List<String> getSpecialPlanDetailList(String spdpId) throws Exception;
	public List<String> getSpecialPlanListDpTemplate(String ctgrCdId, String tmplNo, String dpCrnNo, String dpCrnItmNo,String expoMdaTpCd) throws Exception;
	public List<String> getSpecialPlanListDpCategory(String ctgrCdId, String expoMdaTpCd) throws Exception;
	public List<String> getSpecialPlanMaster(String spdpId, String expoMdaTpCd) throws Exception;
	public List<String> getSpecialPlanTopList(String spdpId) throws Exception;
	public List<String> getTemplateCorner(String tmplNo, String dpCrnNo) throws Exception;
	public List<String> getTemplateCornerItemTargetList(String dpCrnNo) throws Exception;
	public List<String> getTemplateCornerList(String tmplNo, String expoMdaTpCd) throws Exception;
//	public List<LinkedHashMap<String, String>> getBestProductSummaryListAll(String ctgrCdId, String expoMmrClsfCd, String cstId,int startRow,int rowPerPage) throws Exception;
//	public List<LinkedHashMap<String, String>> getBroadcastTvshopping(String searchDate) throws Exception;
//	public LinkedHashMap<String, String> getDisplayCategory(String ctgrCdId) throws Exception;
//	public List<LinkedHashMap<String, String>> getDisplayCategoryList(String expoMdaTpCd, String storeClsfCd) throws Exception;
//	public LinkedHashMap<String, String> getDisplayTemplate(String tmplNo) throws Exception;
//	public LinkedHashMap<String, String> getDpCornerTitles(String ctgrCdId, String tmplNo, String dpCrnNo, String dpCrnItmNo, String dpPrdId) throws Exception;
//	public List<LinkedHashMap<String, String>> getImgBannerList(String ctgrCdId, String tmplNo, String dpCrnNo, String dpCrnItmNo, String expoMdaTpCd) throws Exception;
//	public List<LinkedHashMap<String, String>> getProductSummaryByScoreDpTemplate(String ctgrCdId, String tmplNo, String dpCrnNo, String dpCrnItmNo, String expoMmrClsfCd, String expoMdaTpCd, String cstId) throws Exception;
//	public List<LinkedHashMap<String, String>> getProductSummaryByScoreSpecialplan(String spdpId, String spdpDtlNo, String expoMmrClsfCd, String cstId) throws Exception;
//	public List<LinkedHashMap<String, String>> getProductSummaryByScoreTVShopping(String brdSchedId, String expoMmrClsfCd, String cstId) throws Exception;
//	public List<LinkedHashMap<String, String>> getProductSummaryListAll(String spdpId, String expoMmrClsfCd, String cstId) throws Exception;
//	public List<LinkedHashMap<String, String>> getRecentProduct(String cstId) throws Exception;
//	public List<LinkedHashMap<String, String>> getRecentProductNew(String cstId, String expoMmrClsfCd) throws Exception;
//	public List<LinkedHashMap<String, String>> getSpecialPlanDetailList(String spdpId) throws Exception;
//	public List<LinkedHashMap<String, String>> getSpecialPlanListDpTemplate(String ctgrCdId, String tmplNo, String dpCrnNo, String dpCrnItmNo,String expoMdaTpCd) throws Exception;
//	public List<LinkedHashMap<String, String>> getSpecialPlanListDpCategory(String ctgrCdId, String expoMdaTpCd) throws Exception;
//	public LinkedHashMap<String, String> getSpecialPlanMaster(String spdpId, String expoMdaTpCd) throws Exception;
//	public List<LinkedHashMap<String, String>> getSpecialPlanTopList(String spdpId) throws Exception;
//	public LinkedHashMap<String, String> getTemplateCorner(String tmplNo, String dpCrnNo) throws Exception;
//	public List<LinkedHashMap<String, String>> getTemplateCornerItemTargetList(String dpCrnNo) throws Exception;
//	public List<LinkedHashMap<String, String>> getTemplateCornerList(String tmplNo, String expoMdaTpCd) throws Exception;
}
