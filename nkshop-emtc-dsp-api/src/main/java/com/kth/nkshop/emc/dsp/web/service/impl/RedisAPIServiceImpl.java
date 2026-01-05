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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.kth.nkshop.emc.dsp.web.service.BroadcastService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.datacache.common.LuaScriptManager;
import com.kth.nkshop.emc.dsp.web.service.RedisAPIService;

import lombok.extern.slf4j.Slf4j;


/**
 * Luascript raw data 조회 Redis API ServiceImpl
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
 * 2021. 2. 15.      boseong.hwang   최초 생성
 * </pre>
 */
@Service("DspRedisAPIServiceImpl")
@Slf4j
@RequiredArgsConstructor
@SuppressWarnings({"unchecked"})
public class RedisAPIServiceImpl implements RedisAPIService{
	/*
	@Autowired
    private LuaScriptManager luaScriptManager;
	*/
	@Autowired
	@Qualifier("productRedisTemplate")
	private RedisTemplate<String, String> productRedisTemplate;


	final BroadcastService broadcastService;


//	@Autowired
//	@Qualifier("rawRedisTemplate")
//	private RedisTemplate<String, String> rawRedisTemplate;

	@Override
	public List<String> getBestProductSummaryListAll(String ctgrCdId, String expoMmrClsfCd, String cstId,int startRow,int rowPerPage) throws Exception{

		List<String> keys = Arrays.asList("bestProduct:bycategory:" + ctgrCdId, getExpoMmrClsfCdVal(expoMmrClsfCd), cstId, String.valueOf(startRow), String.valueOf(rowPerPage));
		List<String> result = productRedisTemplate.execute(getScript("getBestProductSummaryListAll"), keys, new Object[] {});
		
//		List<LinkedHashMap<String, String>> bestProductSummaryList = new ArrayList<LinkedHashMap<String, String>>();
		
//		int size = result.size();
//		int idx = 0;
//		if(size > 114) {
//		
//			while (idx < size) {
//			
//				LinkedHashMap<String, String> data = new LinkedHashMap<String, String>();
//				
//				data.put("dpPrdId", result.get(idx++));
//				data.put("prdId", result.get(idx++));
//				data.put("prdNm", result.get(idx++));
//				data.put("mobPrdNm", result.get(idx++));
//				data.put("prdImgFlNm", result.get(idx++));
//				data.put("mobPrdImgFlNm", result.get(idx++));
//				data.put("prdClsfCd", result.get(idx++));
//				data.put("sngOrdYn", result.get(idx++));	                
//				data.put("onAirSlYn", result.get(idx++));
//				data.put("slStsCd", result.get(idx++));
//				data.put("whlOrdMdaYn", result.get(idx++));
//				data.put("ordMdaTpCdVal", result.get(idx++));
//				data.put("ordMdaTpCdNm", result.get(idx++));
//				data.put("slQty", result.get(idx++));
//				data.put("adltPrdYn", result.get(idx++));
//				data.put("vodUrlAddr", result.get(idx++));
//				data.put("itgbPrdTpCd", result.get(idx++));
//				
//				data.put("dlvf", result.get(idx++));
//				data.put("BrndId", result.get(idx++));
//				data.put("brndNm", result.get(idx++));
//				
//				data.put("gdasSumScr", result.get(idx++));
//				data.put("gdasCunt", result.get(idx++));
//				data.put("wlistPssPrdYn", result.get(idx++));
//				data.put("ctgrCdId", result.get(idx++));
//				data.put("ctgrNm", result.get(idx++));
//				data.put("prdInstDtm", result.get(idx++));
//				data.put("slBgnDtm", result.get(idx++));
//				data.put("slClDtm", result.get(idx++));
//				
//				data.put("tvapExcsPrdYn", result.get(idx++));
//				data.put("srcngMdaTpCd", result.get(idx++));
//				data.put("prsClsfCd", result.get(idx++));
//				data.put("maxOrdQty", result.get(idx++));
//				data.put("all3ImgFlNm", result.get(idx++));
//				data.put("pkprdId", result.get(idx++));
//				data.put("pkprdClsfCd", result.get(idx++));
//				data.put("ecPrdPcSeq", result.get(idx++));
//				
//				data.put("ecPrsPc", result.get(idx++));
//				data.put("ecSlPc", result.get(idx++));
//				data.put("ecArsDsnPc", result.get(idx++));
//				data.put("ecLmsmDsnPc", result.get(idx++));
//				data.put("ecPrdDsnApPc", result.get(idx++));
//				data.put("ecDplcDsnApPc", result.get(idx++));
//				data.put("ecCpnDsnApPc", result.get(idx++));
//				data.put("ecLsDsnPc", result.get(idx++));
//				data.put("ecDsnRt", result.get(idx++));
//				data.put("mcPrdPcSeq", result.get(idx++));
//				
//				data.put("mcPrsPc", result.get(idx++));
//				data.put("mcSlPc", result.get(idx++));
//				data.put("mcArsDsnPc", result.get(idx++));
//				data.put("mcLmsmDsnPc", result.get(idx++));
//				data.put("mcPrdDsnApPc", result.get(idx++));
//				data.put("mcDplcDsnApPc", result.get(idx++));
//				data.put("mcCpnDsnApPc", result.get(idx++));
//				data.put("mcLsDsnPc", result.get(idx++));
//				data.put("mcDsnRt", result.get(idx++));
//				
//				data.put("prdAppStsCd", result.get(idx++));
//				data.put("exptApBgnDtm", result.get(idx++));
//				data.put("exptApClDtm", result.get(idx++));
//				data.put("useYn", result.get(idx++));
//				data.put("dpExpoYn", result.get(idx++));
//				data.put("rectPrdImgFlNm", result.get(idx++));
//				data.put("wishRegistered", result.get(idx++));
//				data.put("brdNtfcCtlSeq", result.get(idx++));
//				data.put("ecPnId", result.get(idx++));
//				data.put("ecCardIntfInttMms", result.get(idx++));
//				data.put("ecLngtrIntfInttMms", result.get(idx++));
//				data.put("ecPnMaxSvngAmt", result.get(idx++));
//				data.put("ecCardId", result.get(idx++));
//				data.put("ecAllCardEventTpCd", result.get(idx++));
//				data.put("ecCpnId", result.get(idx++));
//				data.put("mcPnId", result.get(idx++));
//				data.put("mcCardIntfInttMms", result.get(idx++));
//				data.put("mcLngtrIntfInttMms", result.get(idx++));
//				data.put("mcPnMaxSvngAmt", result.get(idx++));
//				
//				data.put("mcCardId", result.get(idx++));
//				data.put("mcAllCardEventTpCd", result.get(idx++));
//				data.put("mcCpnId", result.get(idx++));
//				data.put("whlSlMdaYn", result.get(idx++));
//				data.put("slMdaTpCdVal", result.get(idx++));
//				data.put("stockQty", result.get(idx++));
//				data.put("iosPrdPcSeq", result.get(idx++));
//				data.put("iosPrsPc", result.get(idx++));
//				data.put("iosSlPc", result.get(idx++));
//				data.put("iosArsDsnPc", result.get(idx++));
//				
//				data.put("iosLmsmDsnPc", result.get(idx++));
//				data.put("iosPrdDsnApPc", result.get(idx++));
//				data.put("iosDplcDsnApPc", result.get(idx++));
//				data.put("iosCpnDsnApPc", result.get(idx++));
//				data.put("iosLsDsnPc", result.get(idx++));
//				data.put("iosDsnRt", result.get(idx++));
//				data.put("andrdPrdPcSeq", result.get(idx++));
//				data.put("andrdPrsPc", result.get(idx++));
//				data.put("andrdSlPc", result.get(idx++));
//				data.put("andrdArsDsnPc", result.get(idx++));
//				data.put("andrdLmsmDsnPc", result.get(idx++));
//				data.put("andrdPrdDsnApPc", result.get(idx++));
//				data.put("andrdDplcDsnApPc", result.get(idx++));
//				data.put("andrdCpnDsnApPc", result.get(idx++));
//				data.put("andrdLsDsnPc", result.get(idx++));
//				data.put("andrdDsnRt", result.get(idx++));
//				data.put("iosPnId", result.get(idx++));
//				data.put("iosCardIntfInttMms", result.get(idx++));
//				
//				data.put("iosLngtrIntfInttMms", result.get(idx++));
//				data.put("iosPnMaxSvngAmt", result.get(idx++));
//				data.put("iosCardId", result.get(idx++));
//				data.put("iosAllCardEventTpCd", result.get(idx++));
//				data.put("iosCpnId", result.get(idx++));
//				data.put("andrdPnId", result.get(idx++));
//				data.put("andrdCardIntfInttMms", result.get(idx++));
//				data.put("andrdLngtrIntfInttMms", result.get(idx++));
//				data.put("andrdPnMaxSvngAmt", result.get(idx++));
//				data.put("andrdCardId", result.get(idx++));
//				data.put("andrdAllCardEventTpCd", result.get(idx++));
//				data.put("andrdCpnId", result.get(idx++));
//				data.put("mobVodUrlAddr", result.get(idx++));
//				
//				bestProductSummaryList.add(data);
//			
//			}
//		}
		
		return result;
	}

	@Override
	public List<String> getBroadcastTvshopping(String searchDate) throws Exception{

		TvshoppingScheduleSVO svo = new TvshoppingScheduleSVO();
		svo.setSearchDate(searchDate);
		svo.setClientMediaType("EC");
		PagingVO<TvshoppingScheduleWithProductRVO> res = broadcastService.getTvshoppingScheduleList(svo);

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		return res.getList().stream().map(a -> a.getBrdSchdId() + "/" + a.getSchdNm() + "/" + sdf.format(a.getBrdBgnDtm()) + "/" + sdf.format(a.getBrdClDtm())).collect(Collectors.toList());
	}
	
	@Override
	public List<String> getDisplayCategory(String ctgrCdId) throws Exception{

		List<String> keys = Arrays.asList("dpcategory:detail:" + ctgrCdId);
		List<String> result = productRedisTemplate.execute(getScript("getDisplayCategory"), keys, new Object[] {});
		
//		LinkedHashMap<String, String> categoryMap = new LinkedHashMap<String, String>();
		
//		int size = result.size();
//		int idx = 0;
//		
//		if(size > 32) {
//		
//			while (idx < size) {
//			
//				categoryMap.put("ctgrCdId", result.get(idx++));
//				categoryMap.put("upperCtgrCdId", result.get(idx++));
//				categoryMap.put("upperCtgrCdNm", result.get(idx++));
//				categoryMap.put("uUpperCtgrCdNm", result.get(idx++));
//				categoryMap.put("ctgrStrcCdId", result.get(idx++));
//				categoryMap.put("storeClsfCd", result.get(idx++));
//				categoryMap.put("ctgrNm", result.get(idx++));
//				categoryMap.put("dpPrfrRn", result.get(idx++));
//				categoryMap.put("dpYn", result.get(idx++));
//				categoryMap.put("prntClsfCd", result.get(idx++));
//				categoryMap.put("listSortTpCd", result.get(idx++));
//				categoryMap.put("lnbDsyIconTpCd", result.get(idx++));
//				categoryMap.put("expoMdaTpCd", result.get(idx++));
//				categoryMap.put("expoMmrClsfCd", result.get(idx++));
//				categoryMap.put("tmplNo", result.get(idx++));
//				categoryMap.put("ptgrImgPtNm", result.get(idx++));
//				categoryMap.put("ptgrImgFlNm", result.get(idx++));
//				categoryMap.put("gnbExpoYn", result.get(idx++));
//				categoryMap.put("lnkUrlAddr", result.get(idx++));
//				categoryMap.put("dpBgnDtm", result.get(idx++));
//				categoryMap.put("dpClDtm", result.get(idx++));
//				categoryMap.put("useYn", result.get(idx++));
//				categoryMap.put("ctgrDepthDg", result.get(idx++));
//				categoryMap.put("lwstCtgrYn", result.get(idx++));
//				categoryMap.put("storeCmmt", result.get(idx++));
//				categoryMap.put("mvFrameTpCd", result.get(idx++));
//				categoryMap.put("ecCtntPtNm", result.get(idx++));
//				categoryMap.put("ecCtntFlNm", result.get(idx++));
//				categoryMap.put("ecCtntFlId", result.get(idx++));
//				categoryMap.put("mcCtntPtNm", result.get(idx++));
//				categoryMap.put("mcCtntFlNm", result.get(idx++));
//				categoryMap.put("mcCtntFlId", result.get(idx++));
//				categoryMap.put("altCnn", result.get(idx++));
//				categoryMap.put("sbstTmplNo", result.get(idx++));
//				categoryMap.put("sbstPrntClsfCd", result.get(idx++));
//			
//			}
//		}
		
		return result;
	
	}
	
	public List<String> getDisplayCategoryList(String expoMdaTpCd, String storeClsfCd) throws Exception{

		String storeClsfCdVal = "";
		
		switch (storeClsfCd) {
		case "001":
			storeClsfCdVal = "alldisplaycategory";
			break;
		case "002":
			storeClsfCdVal = "menu";
			break;
		case "003":
			storeClsfCdVal = "specialplan";
			break;
		case "004":
			storeClsfCdVal = "event";
			break;
		default:
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "잘못된 파라메터입니다. storeClsfCd: " + storeClsfCd);
		}
		
		List<String> keys = Arrays.asList("dpcategory:keys:" + getExpoMdaTpCdVal(expoMdaTpCd).toLowerCase() + ":" + storeClsfCdVal);
		List<String> result = productRedisTemplate.execute(getScript("getDisplayCategoryList"), keys, new Object[] {});
		
//		List<LinkedHashMap<String, String>> categoryList = new ArrayList<LinkedHashMap<String, String>>();
		
//		int size = result.size();
//		int idx = 0;
//		
//		if(size > 33) {
//		
//			while (idx < size) {
//			
//				LinkedHashMap<String, String> data = new LinkedHashMap<String, String>();
//				data.put("ctgrCdId", result.get(idx++));
//				data.put("upperCtgrCdId", result.get(idx++));
//				data.put("upperCtgrCdNm", result.get(idx++));
//				data.put("uUpperCtgrCdNm", result.get(idx++));
//				data.put("ctgrStrcCdId", result.get(idx++));
//				data.put("storeClsfCd", result.get(idx++));
//				data.put("ctgrNm", result.get(idx++));
//				data.put("dpPrfrRn", result.get(idx++));
//				data.put("dpYn", result.get(idx++));
//				data.put("prntClsfCd", result.get(idx++));
//				data.put("listSortTpCd", result.get(idx++));
//				data.put("lnbDsyIconTpCd", result.get(idx++));
//				data.put("expoMdaTpCd", result.get(idx++));
//				data.put("expoMmrClsfCd", result.get(idx++));
//				data.put("ptgrImgPtNm", result.get(idx++));
//				data.put("ptgrImgFlNm", result.get(idx++));
//				data.put("gnbExpoYn", result.get(idx++));
//				data.put("lnkUrlAddr", result.get(idx++));
//				data.put("dpBgnDtm", result.get(idx++));
//				data.put("dpClDtm", result.get(idx++));
//				data.put("useYn", result.get(idx++));
//				data.put("ctgrDepthDg", result.get(idx++));
//				data.put("lwstCtgrYn", result.get(idx++));
//				data.put("storeCmmt", result.get(idx++));
//				data.put("mvFraemTpCd", result.get(idx++));
//				data.put("ecCtntPtNm", result.get(idx++));
//				data.put("ecCtntFlNm", result.get(idx++));
//				data.put("ecCtntFlId", result.get(idx++));
//				data.put("mcCtntPtNm", result.get(idx++));
//				data.put("mcCtntFlNm", result.get(idx++));
//				
//				data.put("mcCtntFlId", result.get(idx++));
//				data.put("altCnn", result.get(idx++));
//				data.put("tmplNo", result.get(idx++));
//				data.put("sbstTmplNo", result.get(idx++));
//				data.put("sbstPrntClsfCd", result.get(idx++));
//				
//				categoryList.add(data);
//			
//			}
//		}
		
		return result;
	}
	
	@Override
	public List<String> getDisplayTemplate(String tmplNo) throws Exception{

		List<String> keys = Arrays.asList("dptemplate:detail:" + tmplNo);
		List<String> result = productRedisTemplate.execute(getScript("getDisplayTemplate"), keys, new Object[] {});
		
//		LinkedHashMap<String, String> templateMap = new LinkedHashMap<String, String>();
//		
//		int size = result.size();
//		int idx = 0;
//		if(size > 10) {
//			
//			while (idx < size) {
//				
//				templateMap.put("tmpNo", result.get(idx++));
//				templateMap.put("tmplClsfCd", result.get(idx++));
//				templateMap.put("expoMdaTpCd", result.get(idx++));
//				templateMap.put("tmplNm", result.get(idx++));
//				templateMap.put("ecTmplFlNm", result.get(idx++));
//				templateMap.put("ecTmplFlId", result.get(idx++));
//				templateMap.put("ecTmplSourcFlNm", result.get(idx++));
//				templateMap.put("mcTmplFlNm", result.get(idx++));
//				templateMap.put("mcTmplFlId", result.get(idx++));
//				templateMap.put("mcTmplSourcFlNm", result.get(idx++));
//				templateMap.put("useYn", result.get(idx++));
//				
//			}
//		}
		
		return result;
	}
	
	@Override
	public List<String> getDpCornerTitles(String ctgrCdId, String tmplNo, String dpCrnNo, String dpCrnItmNo, String dpPrdId) throws Exception{

		List<String> keys = Arrays.asList("dptemplate:corner:contents:" + ctgrCdId + ":" + tmplNo + ":" + dpCrnNo + ":"+ dpCrnItmNo + ":" + dpPrdId);
		List<String> result = productRedisTemplate.execute(getScript("getDpCornerTitles"), keys, new Object[] {});
		
//		LinkedHashMap<String, String> titleMap = new LinkedHashMap<String, String>();
//			
//		int size = result.size();
//		int idx = 0;
//		if(size > 1) {
//			while (idx < size) {
//				titleMap.put("ctntTpcNm", result.get(idx++));
//				titleMap.put("ctntCmmt", result.get(idx++));
//			}
//		}
		
		return result;
	}
	
	@Override
	public List<String> getImgBannerList(String ctgrCdId, String tmplNo, String dpCrnNo, String dpCrnItmNo, String expoMdaTpCd) throws Exception{

		StringBuffer sbKey_1 = new StringBuffer("dptemplate:corner:contents:")
				    			.append(ctgrCdId).append(":")
				    			.append(tmplNo).append(":")
				    			.append(dpCrnNo).append(":")
				    			.append(dpCrnItmNo).append(":list:")
				    			.append(getExpoMdaTpCdVal(expoMdaTpCd));
		StringBuffer sbKey_2 = new StringBuffer()
				    			.append(ctgrCdId).append(":")
				    			.append(tmplNo).append(":")
				    			.append(dpCrnNo).append(":")
				    			.append(dpCrnItmNo);
		
		List<String> keys = Arrays.asList(sbKey_1.toString(), sbKey_2.toString());
		List<String> result = productRedisTemplate.execute(getScript("getImgBannerList"), keys, new Object[] {});
		
//		List<LinkedHashMap<String, String>> bannerList = new ArrayList<LinkedHashMap<String, String>>();
//		
//		int size = result.size();
//		int idx = 0;
//		if(size > 26) {
//			
//			while (idx < size) {
//				
//				LinkedHashMap<String, String> data = new LinkedHashMap<String, String>();
//			
//				data.put("mcCtntFlNm", result.get(idx++));
//				data.put("ctgrCdId", result.get(idx++));
//				data.put("mcCtntPtNm", result.get(idx++));
//				data.put("pkprdYn", result.get(idx++));
//				data.put("ecCtntFlNm", result.get(idx++));
//				data.put("dpCrnCtntNo", result.get(idx++));
//				data.put("dpCrnItmNo", result.get(idx++));
//				data.put("ecCtntPtNm", result.get(idx++));
//				data.put("altCnn", result.get(idx++));
//				data.put("ecCtntHtmlCnn", result.get(idx++));
//				
//				data.put("ecMvFrameTpCd", result.get(idx++));
//				data.put("dpCrnNo", result.get(idx++));
//				data.put("expoMdaTpCd", result.get(idx++));
//				data.put("dpBgnDtm", result.get(idx++));
//				data.put("tmplNo", result.get(idx++));
//				data.put("ecLnkUrlAddr", result.get(idx++));
//				data.put("ctntCmmt", result.get(idx++));
//				data.put("dpClDtm", result.get(idx++));
//				data.put("mcCtntFlId", result.get(idx++));
//				data.put("mcCtntHtmlCnn", result.get(idx++));
//				
//				data.put("mcMvFrameTpCd", result.get(idx++));
//				data.put("ctntTpcNm", result.get(idx++));
//				data.put("ecCtntFlId", result.get(idx++));
//				data.put("dpPrfrRn", result.get(idx++));
//				data.put("mcLnkUrlAddr", result.get(idx++));
//				data.put("dpBgnStDtm", result.get(idx++));
//				data.put("dpClStDtm", result.get(idx++));
//				
//				bannerList.add(data);
//				
//			}
//		}
		
		return result;
	}
	
	@Override
	public List<String> getProductSummaryByScoreDpTemplate(String ctgrCdId, String tmplNo, String dpCrnNo, String dpCrnItmNo, String expoMmrClsfCd, String expoMdaTpCd, String cstId) throws Exception{
	
		StringBuffer sbKey = new StringBuffer("dptemplate:corner:contents:")
		.append(ctgrCdId).append(":")
		.append(tmplNo).append(":")
		.append(dpCrnNo).append(":")
		.append(dpCrnItmNo).append(":list:")
		.append(getExpoMdaTpCdVal(expoMdaTpCd));
			
		return getProductSummary("getProductSummaryByScore", sbKey.toString(), expoMmrClsfCd, cstId);
	}
	
	@Override
	public List<String> getProductSummaryByScoreSpecialplan(String spdpId, String spdpDtlNo, String expoMmrClsfCd, String cstId) throws Exception{
		    	
		StringBuffer sbKey = new StringBuffer("specialplan:product:all:")
		 				.append(spdpId).append(":")
		 				.append(spdpDtlNo);
		
		
		return getProductSummary("getProductSummaryByScore", sbKey.toString(), expoMmrClsfCd, cstId);
	}
	
	@Override
	public List<String> getProductSummaryByScoreTVShopping(String brdSchedId, String expoMmrClsfCd, String cstId) throws Exception{

		StringBuffer sbKey = new StringBuffer("broadcast:tvshopping:product:").append(brdSchedId);
		return getProductSummary("getProductSummaryByScore", sbKey.toString(), expoMmrClsfCd, cstId);
		
	}
	
	@Override
	public List<String> getProductSummaryListAll(String spdpId, String expoMmrClsfCd, String cstId) throws Exception{

		StringBuffer sbKey = new StringBuffer("specialplan:product:main:").append(spdpId);
		return getProductSummary("getProductSummaryListAll", sbKey.toString(), expoMmrClsfCd, cstId);
	}
	
	@Override
	public List<String> getRecentProduct(String cstId) throws Exception{

		List<String> keys = Arrays.asList("recentProduct:" + cstId);
		//List<String> result = productRedisTemplate.execute(getScript("getRecentProduct"), keys, new Object[] {});
		
//		List<LinkedHashMap<String, String>> recentList = new ArrayList<LinkedHashMap<String, String>>();
//		
//		int size = result.size();
//		int idx = 0;
//		if(size > 1) {
//			
//			while (idx < size-1) {
//				
//				LinkedHashMap<String, String> data = new LinkedHashMap<String, String>();
//				data.put("prdId", result.get(idx++));
//				data.put("userData", result.get(idx++));
//				recentList.add(data);
//			}
//		}
	
//		return result;
		return null;
	}
	
	@Override
	public List<String> getRecentProductNew(String cstId, String expoMmrClsfCd) throws Exception{

		List<String> keys = Arrays.asList("recentProduct:" + cstId + ":list", getExpoMmrClsfCdVal(expoMmrClsfCd), cstId);
		List<String> result = productRedisTemplate.execute(getScript("getRecentProductNew"), keys, new Object[] {});
		
//		List<LinkedHashMap<String, String>> recentList = new ArrayList<LinkedHashMap<String, String>>();
//		
//		int size = result.size();
//		int idx = 0;
//		if(size > 14) {
//			while (idx < size) {
//				
//				LinkedHashMap<String, String> data = new LinkedHashMap<String, String>();
//				
//				data.put("dpPrdId", result.get(idx++));
//				data.put("slStsCd", result.get(idx++));
//				data.put("stockQty", result.get(idx++));
//				data.put("whlOrdMdaYn", result.get(idx++));
//				data.put("ordMdaTpCdVal", result.get(idx++));
//				data.put("whlSlMdaYn", result.get(idx++));
//				data.put("slMdaTpCdVal", result.get(idx++));
//				data.put("slBgnDtm", result.get(idx++));
//				data.put("slClDtm", result.get(idx++));
//				data.put("ecLsDsnPc", result.get(idx++));
//				data.put("mcLsDsnPc", result.get(idx++));
//				data.put("iosLsDsnPc", result.get(idx++));
//				data.put("andrdLsDsnPc", result.get(idx++));
//				data.put("prdImgFlNm", result.get(idx++));
//				data.put("prdNm", result.get(idx++));
//				data.put("date", result.get(idx++));
//				
//				recentList.add(data);
//				
//			}
//		}
		
		return result;
	}
	
	@Override
	public List<String> getSpecialPlanDetailList(String spdpId) throws Exception{

		List<String> keys = Arrays.asList("specialplan:detail:dtl:" + spdpId + ":list", spdpId);
		List<String> result = productRedisTemplate.execute(getScript("getSpecialPlanDetailList"), keys, new Object[] {});
		
//		List<LinkedHashMap<String, String>> specialPlanList = new ArrayList<LinkedHashMap<String, String>>();
//		
//		int size = result.size();
//		int idx = 0;
//		if(size > 8) {
//			while (idx < size) {
//				
//				LinkedHashMap<String, String> data = new LinkedHashMap<String, String>();
//				data.put("mcTmplNo", result.get(idx++));
//				data.put("mdPmtPhrsNm", result.get(idx++));
//				data.put("spdpId", result.get(idx++));
//				data.put("spdpDtlNm", result.get(idx++));
//				data.put("expoPrdCunt", result.get(idx++));
//				data.put("ecTmplNo", result.get(idx++));
//				data.put("dpPrfrRn", result.get(idx++));
//				data.put("dpYn", result.get(idx++));
//				data.put("spdpDtlNo", result.get(idx++));
//				
//				specialPlanList.add(data);
//				
//			}
//		}
		
		return result;
	}
	
	@Override
	public List<String> getSpecialPlanListDpTemplate(String ctgrCdId, String tmplNo, String dpCrnNo, String dpCrnItmNo,String expoMdaTpCd) throws Exception{
	
		String expoMdaTpCdVal = getExpoMdaTpCdVal(expoMdaTpCd);
	
		StringBuffer sbKey = new StringBuffer("dptemplate:corner:contents:")
		    				.append(ctgrCdId).append(":")
		    				.append(tmplNo).append(":")
		    				.append(dpCrnNo).append(":")
		    				.append(dpCrnItmNo).append(":list:")
		    				.append(expoMdaTpCdVal);
	
		return getSpecialPlanList(sbKey.toString(), expoMdaTpCdVal);
		
	}
	
	@Override
	public List<String> getSpecialPlanListDpCategory(String ctgrCdId, String expoMdaTpCd ) throws Exception{
		
		String expoMdaTpCdVal = getExpoMdaTpCdVal(expoMdaTpCd);
		
		StringBuffer sbKey = new StringBuffer("dpcategory:keys:")
		    				.append(expoMdaTpCdVal.toLowerCase()).append(":specialplanList:")
		    				.append(ctgrCdId);
		
		return getSpecialPlanList(sbKey.toString(), expoMdaTpCdVal);
	}
	
	@Override
	public List<String> getSpecialPlanMaster(String spdpId, String expoMdaTpCd) throws Exception{
		
		
		String key = "specialplan:detail:" + getExpoMdaTpCdVal(expoMdaTpCd).toLowerCase() + ":" + spdpId;
		List<String> keys = Arrays.asList(key);
		List<String> result = productRedisTemplate.execute(getScript("getSpecialPlanMaster"), keys, new Object[] {});
		
//		LinkedHashMap<String, String> specialPlanMap = new LinkedHashMap<String, String>();
		
//		int idx = 0;
//		
//		if(result.size() > 13) {
//		
//			specialPlanMap.put("bnrImgLcClsfCd", result.get(idx++));
//			specialPlanMap.put("mcCtntFlNm", result.get(idx++));
//			specialPlanMap.put("spdpCmmt", result.get(idx++));
//			specialPlanMap.put("mcCtntPtNm", result.get(idx++));
//			specialPlanMap.put("bgClrVal", result.get(idx++));
//			specialPlanMap.put("spdpBnrClsfCd", result.get(idx++));
//			specialPlanMap.put("ecCtntFlNm", result.get(idx++));
//			specialPlanMap.put("spdpId", result.get(idx++));
//			specialPlanMap.put("bnrSubTpcNm", result.get(idx++));
//			specialPlanMap.put("topCtntClsfCd", result.get(idx++));
//			specialPlanMap.put("ecCtntPtNm", result.get(idx++));
//			specialPlanMap.put("altCnn", result.get(idx++));
//			specialPlanMap.put("spdpNm", result.get(idx++));
//			specialPlanMap.put("bnrMainTpcNm", result.get(idx++));
//		
//		}
		
		return result;
 	}
	
	@Override
	public List<String> getSpecialPlanTopList(String spdpId) throws Exception{

		List<String> keys = Arrays.asList("specialplan:detail:top:" + spdpId + ":list", spdpId);
		List<String> result = productRedisTemplate.execute(getScript("getSpecialPlanTopList"), keys, new Object[] {});
		
//		List<LinkedHashMap<String, String>> specialPlanTopList = new ArrayList<LinkedHashMap<String, String>>();
//		
//		int size = result.size();
//		int idx = 0;
//		if(size > 17) {
//		
//			while (idx < size) {
//			
//				LinkedHashMap<String, String> data = new LinkedHashMap<String, String>();
//				
//				data.put("mcCtntFlNm", result.get(idx++));
//				data.put("mcCtntPtNm", result.get(idx++));
//				data.put("bgClrVal", result.get(idx++));
//				data.put("ecCtntFlNm", result.get(idx++));
//				data.put("spdpId", result.get(idx++));
//				data.put("bgClsfCd", result.get(idx++));
//				data.put("ecCtntPtNm", result.get(idx++));
//				data.put("altCnn", result.get(idx++));
//				data.put("ecCtntHtmlCnn", result.get(idx++));
//				data.put("mcCtntHtmlCnn", result.get(idx++));
//				data.put("mcTmplNo", result.get(idx++));
//				data.put("spdpTopCtntSeq", result.get(idx++));
//				data.put("ecTmplNo", result.get(idx++));
//				data.put("vodUrlAddr", result.get(idx++));
//				data.put("ecCtntPtNmVod", result.get(idx++));
//				data.put("ecCtntFlNmVod", result.get(idx++));
//				data.put("mcCtntPtNmVod", result.get(idx++));
//				data.put("mcCtntFlNmVod", result.get(idx++));
//				
//				specialPlanTopList.add(data);
//			}
//		
//		}
		
		return result;
	}
	
	@Override
	public List<String> getTemplateCorner(String tmplNo, String dpCrnNo) throws Exception{

		List<String> keys = Arrays.asList("dptemplate:corner:detail:" + tmplNo + ":" + dpCrnNo);
		List<String> result = productRedisTemplate.execute(getScript("getTemplateCorner"), keys, new Object[] {});
		
//		LinkedHashMap<String, String> specialPlanMap = new LinkedHashMap<String, String>();
//		
//		int idx = 0;
//		if(result.size() > 16) {
//		
//			specialPlanMap.put("dpCrnNm", result.get(idx++));
//			specialPlanMap.put("dpCrnNo", result.get(idx++));
//			specialPlanMap.put("dpCrnSuppCmmt", result.get(idx++));
//			specialPlanMap.put("expoMmrClsfCd", result.get(idx++));
//			specialPlanMap.put("expoMdaTpCd", result.get(idx++));
//			specialPlanMap.put("dpCrnImgFlId", result.get(idx++));
//			specialPlanMap.put("mvFrameTpCd", result.get(idx++));
//			specialPlanMap.put("dpCrnImgPtNm", result.get(idx++));
//			specialPlanMap.put("dpBgnDtm", result.get(idx++));
//			specialPlanMap.put("dpCrnImgFlNm", result.get(idx++));
//			specialPlanMap.put("vrtyTypeUseYn", result.get(idx++));
//			specialPlanMap.put("altCnn", result.get(idx++));
//			specialPlanMap.put("dpClDtm", result.get(idx++));
//			specialPlanMap.put("crnExpoMtdTpCd", result.get(idx++));
//			specialPlanMap.put("lnkUrlAddr", result.get(idx++));
//			specialPlanMap.put("dpCrnCompClsfCd", result.get(idx++));
//			specialPlanMap.put("dpPrfrRn", result.get(idx++));
//			
//		}
		
		return result;
	}
	
	@Override
	public List<String> getTemplateCornerItemTargetList(String dpCrnNo) throws Exception{
		
		List<String> keys = Arrays.asList("dptemplate:corner:item:list:" + dpCrnNo, dpCrnNo);
		List<String> result = productRedisTemplate.execute(getScript("getTemplateCornerItemTargetList"), keys, new Object[] {});
		
//		List<LinkedHashMap<String, String>> cornerItemList = new ArrayList<LinkedHashMap<String, String>>();
//		int size = result.size();
//		int idx = 0;
//		if(size > 9) {
//		
//			while (idx < size) {
//			
//				LinkedHashMap<String, String> data = new LinkedHashMap<String, String>();
//				
//				data.put("imgVrtcSz", result.get(idx++));
//				data.put("dpCrnNo", result.get(idx++));
//				data.put("crnItmClsfCd", result.get(idx++));
//				data.put("imgWdthSz", result.get(idx++));
//				data.put("crnItmExpoClsfCd", result.get(idx++));
//				data.put("itmDpCunt", result.get(idx++));
//				data.put("crnItmExpoClsfFlNm", result.get(idx++));
//				data.put("dpCrnItmNo", result.get(idx++));
//				data.put("dpPrfrRn", result.get(idx++));
//				data.put("prdExpoInfoVal", result.get(idx++));
//				
//				cornerItemList.add(data);
//				
//			}
//		
//		}
		
		return result;
	}
	
	@Override
	public List<String> getTemplateCornerList(String tmplNo, String expoMdaTpCd) throws Exception{

		String key = "dptemplate:list:" + tmplNo + ":" + getExpoMdaTpCdVal(expoMdaTpCd);
		List<String> keys = Arrays.asList(key, tmplNo);
		List<String> result = productRedisTemplate.execute(getScript("getTemplateCornerList"), keys, new Object[] {});
		
//		List<LinkedHashMap<String, String>> cornerList = new ArrayList<LinkedHashMap<String, String>>();
//		int size = result.size();
//		int idx = 0;
//		if(size > 5) {
//			while (idx < size) {
//				
//				LinkedHashMap<String, String> data = new LinkedHashMap<String, String>();
//				data.put("tmplNo", result.get(idx++));
//				data.put("dpCrnRelmId", result.get(idx++));
//				data.put("dpCrnNo", result.get(idx++));
//				data.put("dpCrnCompClsfCd", result.get(idx++));
//				data.put("dpPrfrRn", result.get(idx++));
//				data.put("useYn", result.get(idx++));
//				
//				cornerList.add(data);
//			}
//		}
		
		return result;
	}
	
	/**
     * 상품 조회 공통
     * @param luaNm
     * @param key
     * @param expoMmrClsfCd
     * @param cstId
     * @return
     * @throws Exception
     */
    private List<String> getProductSummary(String luaNm, String key, String expoMmrClsfCd, String cstId) throws Exception{
    
    	cstId = StringUtil.isEmpty(cstId) ? "000000" : cstId;
		
		List<String> keys = Arrays.asList(key, getExpoMmrClsfCdVal(expoMmrClsfCd), cstId);
		List<String> result = productRedisTemplate.execute(getScript(luaNm), keys, new Object[] {});
		
//		List<LinkedHashMap<String, String>> productList = new ArrayList<LinkedHashMap<String, String>>();
		
//		int size = result.size();
//		int idx = 0;
//		if(size > 112) {
//			while (idx < size) {
//				
//				LinkedHashMap<String, String> data = new LinkedHashMap<String, String>();
//				
//                data.put("dpPrdId", result.get(idx++));
//                data.put("prdId", result.get(idx++));
//                data.put("prdNm", result.get(idx++));
//                data.put("mobPrdNm", result.get(idx++));
//                data.put("prdImgFlNm", result.get(idx++));
//                data.put("mobPrdImgFlNm", result.get(idx++));
//                data.put("prdClsfCd", result.get(idx++));
//                data.put("sngOrdYn", result.get(idx++));	                
//                data.put("onAirSlYn", result.get(idx++));
//                data.put("slStsCd", result.get(idx++));
//                data.put("whlOrdMdaYn", result.get(idx++));
//                data.put("ordMdaTpCdVal", result.get(idx++));
//                data.put("ordMdaTpCdNm", result.get(idx++));
//                data.put("slQty", result.get(idx++));
//                data.put("adltPrdYn", result.get(idx++));
//                data.put("vodUrlAddr", result.get(idx++));
//                data.put("itgbPrdTpCd", result.get(idx++));
//                
//                data.put("dlvf", result.get(idx++));
//                data.put("BrndId", result.get(idx++));
//                data.put("brndNm", result.get(idx++));
//                
//                data.put("gdasSumScr", result.get(idx++));
//                data.put("gdasCunt", result.get(idx++));
//                data.put("wlistPssPrdYn", result.get(idx++));
//                data.put("ctgrCdId", result.get(idx++));
//                data.put("ctgrNm", result.get(idx++));
//                data.put("prdInstDtm", result.get(idx++));
//                data.put("slBgnDtm", result.get(idx++));
//                data.put("slClDtm", result.get(idx++));
//                
//                data.put("tvapExcsPrdYn", result.get(idx++));
//                data.put("srcngMdaTpCd", result.get(idx++));
//                data.put("prsClsfCd", result.get(idx++));
//                data.put("maxOrdQty", result.get(idx++));
//                data.put("all3ImgFlNm", result.get(idx++));
//                data.put("pkprdId", result.get(idx++));
//                data.put("pkprdClsfCd", result.get(idx++));
//                data.put("ecPrdPcSeq", result.get(idx++));
//                
//                data.put("ecPrsPc", result.get(idx++));
//                data.put("ecSlPc", result.get(idx++));
//                data.put("ecArsDsnPc", result.get(idx++));
//                data.put("ecLmsmDsnPc", result.get(idx++));
//                data.put("ecPrdDsnApPc", result.get(idx++));
//                data.put("ecDplcDsnApPc", result.get(idx++));
//                data.put("ecCpnDsnApPc", result.get(idx++));
//                data.put("ecLsDsnPc", result.get(idx++));
//                data.put("ecDsnRt", result.get(idx++));
//                data.put("mcPrdPcSeq", result.get(idx++));
//                
//                data.put("mcPrsPc", result.get(idx++));
//                data.put("mcSlPc", result.get(idx++));
//                data.put("mcArsDsnPc", result.get(idx++));
//                data.put("mcLmsmDsnPc", result.get(idx++));
//                data.put("mcPrdDsnApPc", result.get(idx++));
//                data.put("mcDplcDsnApPc", result.get(idx++));
//                data.put("mcCpnDsnApPc", result.get(idx++));
//                data.put("mcLsDsnPc", result.get(idx++));
//                data.put("mcDsnRt", result.get(idx++));
//                
//                data.put("prdAppStsCd", result.get(idx++));
//                data.put("useYn", result.get(idx++));
//                data.put("dpExpoYn", result.get(idx++));
//                data.put("rectPrdImgFlNm", result.get(idx++));
//                data.put("wishRegistered", result.get(idx++));
//                data.put("brdNtfcCtlSeq", result.get(idx++));
//                data.put("ecPnId", result.get(idx++));
//                data.put("ecCardIntfInttMms", result.get(idx++));
//                data.put("ecLngtrIntfInttMms", result.get(idx++));
//                data.put("ecPnMaxSvngAmt", result.get(idx++));
//                data.put("ecCardId", result.get(idx++));
//                data.put("ecAllCardEventTpCd", result.get(idx++));
//                data.put("ecCpnId", result.get(idx++));
//                data.put("mcPnId", result.get(idx++));
//                data.put("mcCardIntfInttMms", result.get(idx++));
//                data.put("mcLngtrIntfInttMms", result.get(idx++));
//                data.put("mcPnMaxSvngAmt", result.get(idx++));
//                
//                data.put("mcCardId", result.get(idx++));
//                data.put("mcAllCardEventTpCd", result.get(idx++));
//                data.put("mcCpnId", result.get(idx++));
//                data.put("whlSlMdaYn", result.get(idx++));
//                data.put("slMdaTpCdVal", result.get(idx++));
//                data.put("stockQty", result.get(idx++));
//                data.put("iosPrdPcSeq", result.get(idx++));
//                data.put("iosPrsPc", result.get(idx++));
//                data.put("iosSlPc", result.get(idx++));
//                data.put("iosArsDsnPc", result.get(idx++));
//                
//                data.put("iosLmsmDsnPc", result.get(idx++));
//                data.put("iosPrdDsnApPc", result.get(idx++));
//                data.put("iosDplcDsnApPc", result.get(idx++));
//                data.put("iosCpnDsnApPc", result.get(idx++));
//                data.put("iosLsDsnPc", result.get(idx++));
//                data.put("iosDsnRt", result.get(idx++));
//                data.put("andrdPrdPcSeq", result.get(idx++));
//                data.put("andrdPrsPc", result.get(idx++));
//                data.put("andrdSlPc", result.get(idx++));
//                data.put("andrdArsDsnPc", result.get(idx++));
//                data.put("andrdLmsmDsnPc", result.get(idx++));
//                data.put("andrdPrdDsnApPc", result.get(idx++));
//                data.put("andrdDplcDsnApPc", result.get(idx++));
//                data.put("andrdCpnDsnApPc", result.get(idx++));
//                data.put("andrdLsDsnPc", result.get(idx++));
//                data.put("andrdDsnRt", result.get(idx++));
//                data.put("iosPnId", result.get(idx++));
//                data.put("iosCardIntfInttMms", result.get(idx++));
//                
//                data.put("iosLngtrIntfInttMms", result.get(idx++));
//                data.put("iosPnMaxSvngAmt", result.get(idx++));
//                data.put("iosCardId", result.get(idx++));
//                data.put("iosAllCardEventTpCd", result.get(idx++));
//                data.put("iosCpnId", result.get(idx++));
//                data.put("andrdPnId", result.get(idx++));
//                data.put("andrdCardIntfInttMms", result.get(idx++));
//                data.put("andrdLngtrIntfInttMms", result.get(idx++));
//                data.put("andrdPnMaxSvngAmt", result.get(idx++));
//                data.put("andrdCardId", result.get(idx++));
//                data.put("andrdAllCardEventTpCd", result.get(idx++));
//                data.put("andrdCpnId", result.get(idx++));
//                data.put("mobVodUrlAddr", result.get(idx++));
//                
//				productList.add(data);
//				
//			}
//		}
    	
		return result;
    }
    
    /**
     * 기획전 조회 공통
     * @param key
     * @param expoMdaTpCdVal
     * @return
     */
    private List<String> getSpecialPlanList(String key, String expoMdaTpCdVal){
    	
    	List<String> keys = Arrays.asList(key, expoMdaTpCdVal.toLowerCase());
        List<String> result = productRedisTemplate.execute(getScript("getSpecialPlanList"), keys, new Object[] {});
        
//        List<LinkedHashMap<String, String>> specialPlanList = new ArrayList<LinkedHashMap<String, String>>();
//        
//        int size = result.size();
//        int idx = 0;
//        if(size > 23) {
//            while (idx < size) {
//            	
//            	LinkedHashMap<String, String> data = new LinkedHashMap<String, String>();
//            	
//            	data.put("bnrImgLcClsfCd", result.get(idx++));
//            	data.put("mcCtntFlNm", result.get(idx++));
//            	data.put("masterAltCnn", result.get(idx++));
//            	data.put("spdpCmmt", result.get(idx++));
//            	data.put("mcCtntPtNm", result.get(idx++));
//            	data.put("bgClrVal", result.get(idx++));
//            	data.put("spdpBnrClsfCd", result.get(idx++));
//            	data.put("ecCtntFlNm", result.get(idx++));
//            	data.put("spdpId", result.get(idx++));
//            	data.put("bnrSubTpcNm", result.get(idx++));
//            	data.put("topCtntClsfCd", result.get(idx++));
//            	data.put("ecCtntPtNm", result.get(idx++));
//            	data.put("altCnn", result.get(idx++));
//            	data.put("dlgPrdExpoYn", result.get(idx++));
//            	data.put("ctntFlNm", result.get(idx++));
//            	data.put("spdpNm", result.get(idx++));
//            	data.put("bnrMainTpcNm", result.get(idx++));
//            	data.put("dpPrfrRn", result.get(idx++));
//            	data.put("ctntPtNm", result.get(idx++));
//            	data.put("tpcLcClsfCd", result.get(idx++));
//            	data.put("dpYn", result.get(idx++));
//            	data.put("dpBgnDtm", result.get(idx++));
//            	data.put("dpClDtm", result.get(idx++));
//            	data.put("expoMmrClsfCd", result.get(idx++));
//            	
//            	specialPlanList.add(data);
//            	
//            }
//        }
        
        return result;
    	
    }
    
    private DefaultRedisScript<List> getScript(String luascriptFileName){
    	return null; // (DefaultRedisScript<List>) luaScriptManager.get(luascriptFileName);
    }
    
    /**
     * 노출회원유형 value
     * @param expoMmrClsfCd
     * @return
     */
    private String getExpoMmrClsfCdVal(String expoMmrClsfCd) {
    	
    	String expoMmrClsfCdVal = "";
		
		switch (expoMmrClsfCd) {
		case "001":
			expoMmrClsfCdVal = "gen";
			break;
		case "002":
			expoMmrClsfCdVal = "emp";
			break;
		case "003":
			expoMmrClsfCdVal = "1.5";
			break;
		case "099":
			expoMmrClsfCdVal = "max";
			break;
		}
		
		return expoMmrClsfCdVal;
    	
    }
    
    /**
     * 노출매체구분 value
     * @param expoMdaTpCd
     * @return
     */
    private String getExpoMdaTpCdVal(String expoMdaTpCd) {
    	
    	String expoMdaTpCdVal = "";
    	
    	switch (expoMdaTpCd) {
		case "004":
			expoMdaTpCdVal = "EC";
			break;
		case "005":
			expoMdaTpCdVal = "MC";
			break;
		default:
			expoMdaTpCdVal = "APP";
			break;
		}
    	
    	return expoMdaTpCdVal;
    	
    }
	
}
