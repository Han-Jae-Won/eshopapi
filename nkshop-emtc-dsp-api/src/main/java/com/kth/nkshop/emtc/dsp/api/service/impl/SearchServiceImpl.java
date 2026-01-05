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


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.util.TimeoutRestUtil;
import com.kth.nkshop.emtc.domain.dsp.event.EventPromotionBannerSVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductPriceSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.product.PromotionSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.search.AggregationEntity;
import com.kth.nkshop.emtc.domain.dsp.search.AutoCompleteEntity;
import com.kth.nkshop.emtc.domain.dsp.search.AutoCompleteSVO;
import com.kth.nkshop.emtc.domain.dsp.search.PersonKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.search.PersonKeywordSVO;
import com.kth.nkshop.emtc.domain.dsp.search.RangeFilterEntity;
import com.kth.nkshop.emtc.domain.dsp.search.SearchEventRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchPromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchSVO;
import com.kth.nkshop.emtc.domain.dsp.search.SpecialKeywordEntity;
import com.kth.nkshop.emtc.domain.dsp.search.StatsFilterEntity;
import com.kth.nkshop.emtc.domain.dsp.search.TermsFilterEntity;
import com.kth.nkshop.emtc.domain.dsp.search.TrendKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListWithProductRVO;
import com.kth.nkshop.emtc.dsp.api.service.EventService;
import com.kth.nkshop.emtc.dsp.api.service.ProductService;
import com.kth.nkshop.emtc.dsp.api.service.SearchService;
import com.kth.nkshop.emtc.dsp.api.service.SpecialplanService;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

/**
 * [class 설명]
 *
 * @author JoHyunChul
 * @since 2019. 3. 13.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 3. 13.    JoHyunChul        최초작성
 *      </pre>
 */

@Service
public class SearchServiceImpl implements SearchService {
    private static final Logger LOG = LoggerFactory.getLogger(SearchServiceImpl.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${emtc.daisy.url}")
    private String daisySearchUrl;

    @Value("${api.daisy.url}")
    private String daisyApiUrl;
    
    @Autowired
    private TimeoutRestUtil restUtil;

    @Autowired
    private ProductService productService;
    
    @Autowired
    private SpecialplanService specialplanService;

    @Autowired
    private EventService eventService;

    /**
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.dsp.api.service.SearchService#search(com.kth.nkshop.emtc.domain.dsp.search.SearchSVO)
    */
    @SuppressWarnings("unchecked")
    @Override
    public SearchRVO search(SearchSVO svo) throws RestException {
        SearchRVO   rvo         = new SearchRVO();
        boolean     isResearch  = false;
        int         nFrom       = 0;

        final boolean requestSaleBenefits = !StringUtils.isEmpty(svo.getBenefits()) &&  svo.getBenefits().toLowerCase().indexOf("sale") != -1;  // 청구할인
        final boolean requestOnAirProducts = "Y".equals(svo.getOnAirSale());    // TV상품검색

        try {
            StringBuilder sb = new StringBuilder();
            sb.append(daisySearchUrl);

            // KSHOPSR-7896 :: daisy 검색 보완 - TV상품검색시 소싱매체 지정 방송상품(01)
            if(requestOnAirProducts){
                svo.setSrcngMdaTpCd("01");
            }

            if (svo.getFrom() > 0){
                nFrom   = svo.getFrom() * svo.getSize();
                sb.append("?from=").append(nFrom);
            } else {
                sb.append("?from=").append(svo.getFrom());
            }
            sb.append("&size=").append(svo.getSize());

            if(StringUtil.isNotEmpty(svo.getQuery())) {
            	String query = URLEncoder.encode(svo.getQuery().replace(",", " "), "UTF-8");
                sb.append("&query=").append(query);
            }

            if(StringUtil.isNotEmpty(svo.getOquery())) {
            	String oquery = URLEncoder.encode(svo.getOquery().replace(",", " "), "UTF-8");
                sb.append("&oquery=").append(oquery);
                isResearch = true;
            }
            if(StringUtil.isNotEmpty(svo.getBrandName())) {
                sb.append("&brndNm=").append(svo.getBrandName());
                isResearch = true;
            }

            if(StringUtil.isNotEmpty(svo.getDlrId())) {
                sb.append("&dlrId=").append(svo.getDlrId());
                isResearch = true;
            }
            sb.append("&emc=").append(svo.getClientMediaType());

            if(StringUtil.isNotEmpty(svo.getSessionCstClsfCd())) {
                sb.append("&mmrClsfCd=").append(svo.getSessionCstClsfCd());
                isResearch = true;
            }
            if(StringUtil.isNotEmpty(svo.getCtgr())) {
            	String ctgr = URLEncoder.encode(svo.getCtgr(), "UTF-8");
                sb.append("&ctgr=").append(ctgr);
                isResearch = true;
            }
            if(StringUtil.isNotEmpty(svo.getOrigin())) {
                sb.append("&origin=").append(svo.getOrigin());
                isResearch = true;
            }
            if(StringUtil.isNotEmpty(svo.getSex())) {
                sb.append("&sex=").append(svo.getSex());
                isResearch = true;
            }
            if(StringUtil.isNotEmpty(svo.getFilters())) {
                sb.append("&filters=").append(svo.getFilters());
                isResearch = true;
            }
            if(StringUtil.isNotEmpty(svo.getBenefits())) {
                sb.append("&benefits=").append(svo.getBenefits());
                isResearch = true;
            }
            if(StringUtil.isNotEmpty(svo.getSort())) {
            	if("trending".equals(svo.getSort())) { //인기순
            		svo.setSort("BEST_PRD_CAl_SCR");
            	}else if("created_at_desc".equals(svo.getSort())) { //신상품순
            		svo.setSort("PRD_INST_DTM");
            	}else if("sale_price_asc".equals(svo.getSort())) { //낮은가격순
            		svo.setSort("LS_DSN_PC");
            		svo.setOrder("0");
            	}else if("sale_price_desc".equals(svo.getSort())) { //높은가격순
            		svo.setSort("LS_DSN_PC");
            		svo.setOrder("1");
            	}else if("review_score_desc".equals(svo.getSort())) { //상품평순
            		svo.setSort("GDAS_CUNT");
            	}
            	
                sb.append("&sort=").append(svo.getSort());
                isResearch = true;
            }
            if(StringUtil.isNotEmpty(svo.getOrder())) {
            	sb.append("&order=").append(svo.getOrder());
                isResearch = true;
            }
            if(StringUtil.isNotEmpty(svo.getMaterial())) {
                sb.append("&material=").append(svo.getMaterial());
                isResearch = true;
            }
            if(StringUtil.isNotEmpty(svo.getColor())) {
                sb.append("&color=").append(svo.getColor());
                isResearch = true;
            }
            if(StringUtil.isNotEmpty(svo.getType())) {
                sb.append("&type=").append(svo.getType());
                isResearch = true;
            }
            if(StringUtil.isNotEmpty(svo.getFeatures())) {
                sb.append("&features=").append(svo.getFeatures());
                isResearch = true;
            }
            if(StringUtil.isNotEmpty(svo.getMedia_flag())) {
                sb.append("&media_flag=").append(svo.getMedia_flag());
                isResearch = true;
            }
            if(StringUtil.isNotEmpty(svo.getEmployee_flag())) {
                sb.append("&employee_flag=").append(svo.getEmployee_flag());
                isResearch = true;
            }

            /* KSHOPSR-9512 검색결과 방송중판매상품 제외 */
            /* KSHOPSR-11602 검색API 호출 시 onAirSale 파라미터 삭제 */
//            sb.append("&onAirSale=");

            if(StringUtil.isNotEmpty(svo.getOnAirSale()) && !"N".equals(svo.getOnAirSale())) {
//                sb.append("&onAirSale=").append(svo.getOnAirSale());
                if(StringUtil.isNotEmpty(svo.getSrcngMdaTpCd())) {
                    sb.append("&srcngMdaTpCd=").append(svo.getSrcngMdaTpCd());
                    isResearch = true;
                }
            }
            
            // KSHOPSR-15519 임직원전용 상품 검색 노출
            if (StringUtil.isEmpty(svo.getExempPrdYn()) || "N".equals(svo.getExempPrdYn())) {
            	sb.append("&exempPrdYn=N");
            	isResearch = true;
            } 
            
            sb.append("&srchRslExpoYn=Y");
            
            if(StringUtil.isNotEmpty(svo.getUserIp())) {
            	sb.append("&userIp=").append(svo.getUserIp());
            }
            
            if(StringUtil.isNotEmpty(svo.getPcid())) {
            	sb.append("&pcid=").append(svo.getPcid());
            }
            
            if(StringUtil.isNotEmpty(svo.getCorrectExYn())) {
            	sb.append("&correctExYn=").append(svo.getCorrectExYn());
            }
            
            sb.append("&mediaNm=EMC");
            sb.append("&zone=").append(svo.getZone());
            
            LOG.info("daisy search url : {}", sb.toString());
            String responseText = (String) restUtil.sendGETRestFul(sb.toString(), String.class, restUtil.getHeader()).getBody();
            LOG.debug("result = {}", responseText);

            ObjectMapper objectMapper = new ObjectMapper();
            Map<String, Object> resultMap = objectMapper.readValue(responseText, new TypeReference<Map<String, Object>>() {});

            //rvo.setQuery(svo.getQuery());
            rvo.setQuery((String) resultMap.get("query"));
            rvo.setTotal((int) resultMap.get("total"));
            rvo.setTotalTv((int) resultMap.get("total-tv"));
            rvo.setTotalBest((int) resultMap.get("total-best"));
            if(isResearch) {
                rvo.setSearchInResult("Y");
            } else {
                rvo.setSearchInResult("N");
            }

            // 상품목록
            //this.getProductSummaryInfo(svo, rvo, resultMap);
            rvo.setProducts(setSearchListToModel(resultMap));
            
            rvo.setBestProducts(setSearchBestListToModel(resultMap));

            // 부가정보(추천검색어, 해쉬태그)
            rvo.setHashtags((List<String>) resultMap.get("hashtags"));
            rvo.setRecommends((List<String>) resultMap.get("recommends"));

            // 혜택
            rvo.setBenefits(this.getBenefits(resultMap));

            // 필터정보
            rvo.setAggregations(this.getAggregations(resultMap));
            
            // 오타처리여부
            rvo.setCorrectYn((String) resultMap.get("correctYn"));
            
            // 사용자 입력 겁색어
            rvo.setOrgQuery((String) resultMap.get("orgQuery"));
            
            if(rvo.getProducts() != null) {
            	
            	rvo.getProducts().stream().forEach(prd ->{
            		/* KSHOPSR-6403 상품명 특수문자 치환 */
            		prd.setPrdNm(StringUtil.unEscapeString(prd.getPrdNm()));
            		prd.setMobPrdNm(StringUtil.unEscapeString(prd.getMobPrdNm()));
            		
            	});
            }
            
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return rvo;
    }
    
    /**
     * 검색 결과 list
     * @author soom1021
     * @since 2019. 10. 24.
     * @param resultMap
     * @return
     */
    @SuppressWarnings("unchecked")
    private List<ProductSummaryRVO> setSearchListToModel(Map<String, Object> resultMap) {
    	List<ProductSummaryRVO> result =  new ArrayList<ProductSummaryRVO>();
        List<Map<String, Object>>   hits    = (List<Map<String, Object>>) resultMap.get("hits");
    	
        for(Map<String, Object> map : hits) {
            Map<String, Object> source = (Map<String, Object>) map.get("_source");
            
            ProductSummaryRVO product = new ProductSummaryRVO();
            ProductPriceSummaryRVO priceSummary = new ProductPriceSummaryRVO();
            PromotionSummaryRVO promotionSummary = new PromotionSummaryRVO();
            
            if (source.get("EC_PN_ID") != null) {
            	promotionSummary.setEcPnId((String) source.get("EC_PN_ID"));
            }
            if (source.get("EC_CARD_ID") != null) {
            	promotionSummary.setEcCardId((String) source.get("EC_CARD_ID"));
            }
            if (source.get("EC_SL_PC") != null) {
                priceSummary.setEcSlPc(new BigDecimal((double)source.get("EC_SL_PC")));
            }
            if (source.get("EC_LS_DSN_PC") != null) {
            	priceSummary.setEcLsDsnPc(new BigDecimal((double)source.get("EC_LS_DSN_PC")));
            }
            if (source.get("MC_ALL_CARD_EVENT_TP_CD") != null) {
            	promotionSummary.setMcAllCardEventTpCd((String) source.get("MC_ALL_CARD_EVENT_TP_CD"));
            }
            if (source.get("ITGB_PRD_TP_CD") != null) {
                product.setItgbPrdTpCd((String) source.get("ITGB_PRD_TP_CD"));
            }
            if (source.get("EC_LNGTR_INTF_INTT_MMS") != null) {
            	promotionSummary.setEcLngtrIntfInttMms((int) Math.round((double)source.get("EC_LNGTR_INTF_INTT_MMS")));
            }
            if (source.get("MC_CARD_INTF_INTT_MMS") != null) {
            	promotionSummary.setMcCardIntfInttMms((int) Math.round((double)source.get("MC_CARD_INTF_INTT_MMS")));
            }
            if (source.get("PRD_IMG_FL_NM") != null) {
                product.setPrdImgFlNm((String) source.get("PRD_IMG_FL_NM"));
            }
            if (source.get("EC_DSN_RT") != null) {
                priceSummary.setEcDsnRt(new BigDecimal((double)source.get("EC_DSN_RT")));
            }
            if (source.get("EC_PN_MAX_SVNG_AMT") != null) {
            	promotionSummary.setEcPnMaxSvngAmt(new BigDecimal((double)source.get("EC_PN_MAX_SVNG_AMT")));
            }
            if (source.get("EC_ALL_CARD_EVENT_TP_CD") != null) {
            	promotionSummary.setEcAllCardEventTpCd((String) source.get("EC_ALL_CARD_EVENT_TP_CD"));
            }
            if (source.get("MC_CARD_ID") != null) {
            	promotionSummary.setMcCardId((String) source.get("MC_CARD_ID"));
            }
            if (source.get("MC_DSN_RT") != null) {
            	priceSummary.setMcDsnRt(new BigDecimal((double)source.get("MC_DSN_RT")));
            }
            if (source.get("EC_CARD_INTF_INTT_MMS") != null) {
            	promotionSummary.setEcCardIntfInttMms((int) Math.round((double)source.get("EC_CARD_INTF_INTT_MMS")));
            }
            if (source.get("PRD_NM") != null) {
                product.setPrdNm((String) source.get("PRD_NM"));
            }
            if (source.get("ITGB_PRD_TP_CD") != null) {
                product.setItgbPrdTpCd((String) source.get("ITGB_PRD_TP_CD"));
            }
            if (source.get("MC_PN_MAX_SVNG_AMT") != null) {
            	promotionSummary.setMcPnMaxSvngAmt(new BigDecimal((double)source.get("MC_PN_MAX_SVNG_AMT")));
            }
            if (source.get("EC_CPN_ID") != null) {
            	promotionSummary.setEcCpnId((String) source.get("EC_CPN_ID"));
            }
            if (source.get("MC_CPN_ID") != null) {
            	promotionSummary.setMcCpnId((String) source.get("MC_CPN_ID"));
            }
            if (source.get("DP_PRD_ID") != null) {
                product.setDpPrdId((String) source.get("DP_PRD_ID"));
            }
            if (source.get("MOB_PRD_IMG_FL_NM") != null) {
                product.setMobPrdImgFlNm((String) source.get("MOB_PRD_IMG_FL_NM"));
            }
            if (source.get("MC_PN_ID") != null) {
            	promotionSummary.setMcPnId((String) source.get("MC_PN_ID"));
            }
            if (source.get("ADLT_PRD_YN") != null) {
                product.setAdltPrdYn((String) source.get("ADLT_PRD_YN"));
            }
            if (source.get("MC_LS_DSN_PC") != null) {
                priceSummary.setMcLsDsnPc(new BigDecimal((double)source.get("MC_LS_DSN_PC")));
            }
            if (source.get("DLVF") != null) {
                product.setDlvf(new BigDecimal((double)source.get("DLVF")));
            }
            if (source.get("MOB_PRD_NM") != null) {
                product.setMobPrdNm((String) source.get("MOB_PRD_NM"));
            }
            if (source.get("MC_LNGTR_INTF_INTT_MMS") != null) {
            	promotionSummary.setMcLngtrIntfInttMms((int) Math.round((double)source.get("MC_LNGTR_INTF_INTT_MMS")));
            }
            if (source.get("MC_SL_PC") != null) {
                priceSummary.setMcSlPc(new BigDecimal((double)source.get("MC_SL_PC")));
            }
            if (source.get("SRCNG_MDA_TP_CD") != null) {
                product.setSrcngMdaTpCd((String) source.get("SRCNG_MDA_TP_CD"));
            }
            if (source.get("GDAS_CUNT") != null) {
            	product.setGdasCunt(String.valueOf((int)source.get("GDAS_CUNT")));
            }
            if (source.get("GDAS_CAL_SCR") != null) {
            	long gdasCalScr = new BigDecimal((int)source.get("GDAS_CAL_SCR")).longValue();
            	product.setGdasCalScr(String.valueOf( (int)(gdasCalScr % 10) == 0 ? (int)(gdasCalScr / 10) : (int)(gdasCalScr / 10) + 1 ));
            }
            if (source.get("ONAIR_SL_YN") != null) {
                product.setOnAirSlYn((String) source.get("ONAIR_SL_YN"));
            }
            if (source.get("STOCK_YN") != null) {
                product.setStockYn((String) source.get("STOCK_YN"));
            }
            if (source.get("GDAS_SUM_SCR") != null) {
            	product.setGdasSumScr(String.valueOf((int)source.get("GDAS_SUM_SCR")));
            }
            
            product.setPriceSummary(priceSummary);
            product.setPromotionSummary(promotionSummary);
            result.add(product);
        }
    	
        return result;
    }
    
    /**
     * 검색 결과 list
     * @author soom1021
     * @since 2019. 10. 24.
     * @param resultMap
     * @return
     */
    @SuppressWarnings("unchecked")
    private List<ProductSummaryRVO> setSearchBestListToModel(Map<String, Object> resultMap) {
    	List<ProductSummaryRVO> result =  new ArrayList<ProductSummaryRVO>();
        List<Map<String, Object>>   hits    = (List<Map<String, Object>>) resultMap.get("hits-best");
    	
        for(Map<String, Object> map : hits) {
            Map<String, Object> source = (Map<String, Object>) map.get("_source");
            
            ProductSummaryRVO product = new ProductSummaryRVO();
            ProductPriceSummaryRVO priceSummary = new ProductPriceSummaryRVO();
            PromotionSummaryRVO promotionSummary = new PromotionSummaryRVO();
            
            if (source.get("EC_PN_ID") != null) {
            	promotionSummary.setEcPnId((String) source.get("EC_PN_ID"));
            }
            if (source.get("EC_CARD_ID") != null) {
            	promotionSummary.setEcCardId((String) source.get("EC_CARD_ID"));
            }
            if (source.get("EC_SL_PC") != null) {
                priceSummary.setEcSlPc(new BigDecimal((double)source.get("EC_SL_PC")));
            }
            if (source.get("EC_LS_DSN_PC") != null) {
            	priceSummary.setEcLsDsnPc(new BigDecimal((double)source.get("EC_LS_DSN_PC")));
            }
            if (source.get("MC_ALL_CARD_EVENT_TP_CD") != null) {
            	promotionSummary.setMcAllCardEventTpCd((String) source.get("MC_ALL_CARD_EVENT_TP_CD"));
            }
            if (source.get("ITGB_PRD_TP_CD") != null) {
                product.setItgbPrdTpCd((String) source.get("ITGB_PRD_TP_CD"));
            }
            if (source.get("EC_LNGTR_INTF_INTT_MMS") != null) {
            	promotionSummary.setEcLngtrIntfInttMms((int) Math.round((double)source.get("EC_LNGTR_INTF_INTT_MMS")));
            }
            if (source.get("MC_CARD_INTF_INTT_MMS") != null) {
            	promotionSummary.setMcCardIntfInttMms((int) Math.round((double)source.get("MC_CARD_INTF_INTT_MMS")));
            }
            if (source.get("PRD_IMG_FL_NM") != null) {
                product.setPrdImgFlNm((String) source.get("PRD_IMG_FL_NM"));
            }
            if (source.get("EC_DSN_RT") != null) {
                priceSummary.setEcDsnRt(new BigDecimal((double)source.get("EC_DSN_RT")));
            }
            if (source.get("EC_PN_MAX_SVNG_AMT") != null) {
            	promotionSummary.setEcPnMaxSvngAmt(new BigDecimal((double)source.get("EC_PN_MAX_SVNG_AMT")));
            }
            if (source.get("EC_ALL_CARD_EVENT_TP_CD") != null) {
            	promotionSummary.setEcAllCardEventTpCd((String) source.get("EC_ALL_CARD_EVENT_TP_CD"));
            }
            if (source.get("MC_CARD_ID") != null) {
            	promotionSummary.setMcCardId((String) source.get("MC_CARD_ID"));
            }
            if (source.get("MC_DSN_RT") != null) {
            	priceSummary.setMcDsnRt(new BigDecimal((double)source.get("MC_DSN_RT")));
            }
            if (source.get("EC_CARD_INTF_INTT_MMS") != null) {
            	promotionSummary.setEcCardIntfInttMms((int) Math.round((double)source.get("EC_CARD_INTF_INTT_MMS")));
            }
            if (source.get("PRD_NM") != null) {
                product.setPrdNm((String) source.get("PRD_NM"));
            }
            if (source.get("ITGB_PRD_TP_CD") != null) {
                product.setItgbPrdTpCd((String) source.get("ITGB_PRD_TP_CD"));
            }
            if (source.get("MC_PN_MAX_SVNG_AMT") != null) {
            	promotionSummary.setMcPnMaxSvngAmt(new BigDecimal((double)source.get("MC_PN_MAX_SVNG_AMT")));
            }
            if (source.get("EC_CPN_ID") != null) {
            	promotionSummary.setEcCpnId((String) source.get("EC_CPN_ID"));
            }
            if (source.get("MC_CPN_ID") != null) {
            	promotionSummary.setMcCpnId((String) source.get("MC_CPN_ID"));
            }
            if (source.get("DP_PRD_ID") != null) {
                product.setDpPrdId((String) source.get("DP_PRD_ID"));
            }
            if (source.get("MOB_PRD_IMG_FL_NM") != null) {
                product.setMobPrdImgFlNm((String) source.get("MOB_PRD_IMG_FL_NM"));
            }
            if (source.get("MC_PN_ID") != null) {
            	promotionSummary.setMcPnId((String) source.get("MC_PN_ID"));
            }
            if (source.get("ADLT_PRD_YN") != null) {
                product.setAdltPrdYn((String) source.get("ADLT_PRD_YN"));
            }
            if (source.get("MC_LS_DSN_PC") != null) {
                priceSummary.setMcLsDsnPc(new BigDecimal((double)source.get("MC_LS_DSN_PC")));
            }
            if (source.get("DLVF") != null) {
                product.setDlvf(new BigDecimal((double)source.get("DLVF")));
            }
            if (source.get("MOB_PRD_NM") != null) {
                product.setMobPrdNm((String) source.get("MOB_PRD_NM"));
            }
            if (source.get("MC_LNGTR_INTF_INTT_MMS") != null) {
            	promotionSummary.setMcLngtrIntfInttMms((int) Math.round((double)source.get("MC_LNGTR_INTF_INTT_MMS")));
            }
            if (source.get("MC_SL_PC") != null) {
                priceSummary.setMcSlPc(new BigDecimal((double)source.get("MC_SL_PC")));
            }
            if (source.get("SRCNG_MDA_TP_CD") != null) {
                product.setSrcngMdaTpCd((String) source.get("SRCNG_MDA_TP_CD"));
            }
            if (source.get("GDAS_CUNT") != null) {
            	product.setGdasCunt(String.valueOf((int)source.get("GDAS_CUNT")));
            }
            if (source.get("GDAS_CAL_SCR") != null) {
            	long gdasCalScr = new BigDecimal((int)source.get("GDAS_CAL_SCR")).longValue();
            	product.setGdasCalScr(String.valueOf( (int)(gdasCalScr % 10) == 0 ? (int)(gdasCalScr / 10) : (int)(gdasCalScr / 10) + 1 ));
            }
            if (source.get("ONAIR_SL_YN") != null) {
                product.setOnAirSlYn((String) source.get("ONAIR_SL_YN"));
            }
            if (source.get("STOCK_YN") != null) {
                product.setStockYn((String) source.get("STOCK_YN"));
            }
            if (source.get("GDAS_SUM_SCR") != null) {
            	product.setGdasSumScr(String.valueOf((int)source.get("GDAS_SUM_SCR")));
            }
            
            product.setPriceSummary(priceSummary);
            product.setPromotionSummary(promotionSummary);
            result.add(product);
        }
    	
        return result;
    }

    /**
     * @param resultMap
     * @return
     */
    @SuppressWarnings("unchecked")
    private void getProductSummaryInfo(SearchSVO svo, SearchRVO rvo, Map<String, Object> resultMap) throws RestException {
        List<String> prdIds = new ArrayList<>();
        List<Map<String, Object>>   hits    = (List<Map<String, Object>>) resultMap.get("hits");

        for(Map<String, Object> map : hits) {
            Map<String, Object> source = (Map<String, Object>) map.get("_source");
            prdIds.add((String) source.get("DP_PRD_ID"));
        }

        if(null != prdIds && prdIds.size() > 0) {
            ProductSummarySVO productSvo    = new ProductSummarySVO();

            productSvo.setCstId(svo.getCstId());
            productSvo.setExpoMmrClsfCd(svo.getSessionCstClsfCd());
            productSvo.setPrdIds(prdIds);
            
            
            // List<ProductSummaryRVO> list = productService.getProductSummaryList(productSvo);
            // rvo.setProducts(list);
            rvo.setProducts(reSortProdList(prdIds, productService.getProductSummaryList(productSvo)));
        }
    }
    
    private List<ProductSummaryRVO> reSortProdList(List<String> prdIds, List<ProductSummaryRVO> productSummaryList) {
    	
    	List<ProductSummaryRVO>		listProdRVO		= new ArrayList<ProductSummaryRVO>();
    	
    	if (null != prdIds && prdIds.size() > 0) {
    		for (String prdId : prdIds) {
    			for (ProductSummaryRVO rvo : productSummaryList) {
    				if (prdId.equals(rvo.getDpPrdId())) {
    					listProdRVO.add(rvo);
    					break;
    				}
    			}
    		}
    	}
    	
		return listProdRVO;
	}

	/**
     * @param resultMap
     * @return
     */
    @SuppressWarnings("unchecked")
    private AggregationEntity getAggregations(Map<String, Object> resultMap) {
        AggregationEntity entity = new AggregationEntity();
        Map<String, Object> aggregations = (Map<String, Object>) resultMap.get("aggregations");
        // TERMS 필터
        this.setTermsFilter(entity, aggregations);
        // RANGE 필터
        this.setRangeFilter(entity, aggregations);
        // STATS 필터
        this.setStatsFilter(entity, aggregations);

        return entity;
    }

     /**
     * @param entity
     * @param aggregations
     */
    private void setTermsFilter(AggregationEntity entity, Map<String, Object> aggregations) {
        // 카테고리 필터
        this.setCategoryTermsFilter(entity, aggregations);
        // 카테고리 외 필터
        entity.setType(this.setTermsFilterEntity(aggregations, "terms-TYPE"));
        entity.setColor(this.setTermsFilterEntity(aggregations, "terms-COLOR"));
        entity.setShoesSize(this.setTermsFilterEntity(aggregations, "terms-SHOE_SIZE"));
        entity.setKClothesSize(this.setTermsFilterEntity(aggregations, "terms-K_CLOTHES_SIZE"));
        entity.setFeatures(this.setTermsFilterEntity(aggregations, "terms-FEATURES"));
        entity.setBraSize(this.setTermsFilterEntity(aggregations, "terms-BRA_SIZE"));
        entity.setRelation(this.setTermsFilterEntity(aggregations, "terms-RELATION"));
        entity.setMaterial(this.setTermsFilterEntity(aggregations, "terms-MATERIAL"));
        entity.setSex(this.setTermsFilterEntity(aggregations, "terms-SEX"));
        entity.setBrandName(this.setTermsFilterEntity(aggregations, "terms-BRND_NM"));
        entity.setOrigin(this.setTermsFilterEntity(aggregations, "terms-ORIGIN"));
    }

    /**
     *
     */
    private void setCategoryTermsFilter(AggregationEntity entity, Map<String, Object> aggregations) {
        List<TermsFilterEntity> category = new ArrayList<>();
        List<Map<String, Object>> cateLargeMapList =
                objectMapper.convertValue(aggregations.get("terms-CTGR_LARGE_NM"), new TypeReference<List<Map<String, Object>>>() {});

        if(null != cateLargeMapList) {
            for(Map<String, Object> cateLargeMap : cateLargeMapList) {
                TermsFilterEntity cateLargeEntity = new TermsFilterEntity();
                cateLargeEntity.setKey((String) cateLargeMap.get("key"));
                cateLargeEntity.setCount((int) cateLargeMap.get("doc_count"));

                List<TermsFilterEntity> cateMediumList = new ArrayList<>();
                List<Map<String, Object>> cateMediumMapList =
                        objectMapper.convertValue(cateLargeMap.get("terms-CTGR_MEDIUM_NM"), new TypeReference<List<Map<String, Object>>>() {});
                for(Map<String, Object> cateMediumMap : cateMediumMapList) {
                    TermsFilterEntity cateMediumEntity = new TermsFilterEntity();
                    cateMediumEntity.setKey((String) cateMediumMap.get("key"));
                    cateMediumEntity.setCount((int) cateMediumMap.get("doc_count"));

                    List<TermsFilterEntity> cateSmallList = new ArrayList<>();
                    List<Map<String, Object>> cateSmallMapList =
                            objectMapper.convertValue(cateMediumMap.get("terms-CTGR_SMALL_NM"), new TypeReference<List<Map<String, Object>>>() {});
                    for(Map<String, Object> cateSmallMap : cateSmallMapList) {
                        TermsFilterEntity cateSmallEntity = new TermsFilterEntity();
                        cateSmallEntity.setKey((String) cateSmallMap.get("key"));
                        cateSmallEntity.setCount((int) cateSmallMap.get("doc_count"));

                        cateSmallList.add(cateSmallEntity);
                    }

                    cateMediumEntity.setEntityList(cateSmallList);
                    cateMediumList.add(cateMediumEntity);
                }

                cateLargeEntity.setEntityList(cateMediumList);
                category.add(cateLargeEntity);
            }
            entity.setCategory(category);
        }
    }

    /**
     * @param entity
     * @param aggregations
     * @param string
     */
    private List<TermsFilterEntity> setTermsFilterEntity(Map<String, Object> aggregations, String key) {
        List<TermsFilterEntity> entityList = new ArrayList<>();
        if(null != aggregations.get(key)) {
            List<Map<String, Object>> list =
                    objectMapper.convertValue(aggregations.get(key), new TypeReference<List<Map<String, Object>>>() {});
            for(Map<String, Object> map : list) {
                TermsFilterEntity entity = new TermsFilterEntity();
                
                entity.setKey(String.valueOf(map.get("key")));
                entity.setCount((int) map.get("doc_count"));
                entityList.add(entity);
            }
        }

        return entityList;
    }

        /**
     * @param entity
     * @param aggregations
     * @param string
     */
    private List<Map<String, Object>> getBenefits(Map<String, Object> resultMap) {
        List<Map<String, Object>> entityList = new ArrayList<>();

        if(null != resultMap.get("benefits")) {
            List<Map<String, Object>> list =
                    objectMapper.convertValue(resultMap.get("benefits"), new TypeReference<List<Map<String, Object>>>() {});
            for(Map<String, Object> map : list) {
                Map<String, Object> tempMap = new HashMap<>();

                tempMap.put("key",  map.get("key"));            // 무이자, 청구할인 ...
                tempMap.put("value",map.get("value"));          // interest, sale ...

                // 청구할인 숨기기
                if("sale".equals(map.get("value")))
                    continue;

                entityList.add(tempMap);
            }
        }

        return entityList;
    }

    /**
     * @param entity
     * @param aggregations
     */
    private void setRangeFilter(AggregationEntity entity, Map<String, Object> aggregations) {
        entity.setWClothesSize(this.setRangeFilterEntity(aggregations, "range-W_CLOTHES_SIZE"));
        entity.setWClothesSize2(this.setRangeFilterEntity(aggregations, "range2-W_CLOTHES_SIZE"));
        entity.setWPantsSize(this.setRangeFilterEntity(aggregations, "range-W_PANTS_SIZE"));
        entity.setWPantsSize2(this.setRangeFilterEntity(aggregations, "range2-W_PANTS_SIZE"));
        entity.setMClothesSize(this.setRangeFilterEntity(aggregations, "range-M_CLOTHES_SIZE"));
        entity.setMClothesSize2(this.setRangeFilterEntity(aggregations, "range2-M_CLOTHES_SIZE"));
        entity.setMPantsSize(this.setRangeFilterEntity(aggregations, "range-M_PANTS_SIZE"));
        entity.setMPantsSize2(this.setRangeFilterEntity(aggregations, "range2-M_PANTS_SIZE"));
        entity.setRangeW(this.setRangeFilterEntity(aggregations, "range-W"));
        entity.setRangeH(this.setRangeFilterEntity(aggregations, "range-H"));
        entity.setRangeD(this.setRangeFilterEntity(aggregations, "range-D"));
        entity.setRangeMl(this.setRangeFilterEntity(aggregations, "range-ML"));
        entity.setRangeEcSlPc(this.setRangeFilterEntity(aggregations, "range-EC_LS_DSN_PC"));
        entity.setRangeMcSlPc(this.setRangeFilterEntity(aggregations, "range-MC_LS_DSN_PC"));
    }

    /**
     * @param aggregations
     * @param string
     * @return
     */
    private List<RangeFilterEntity> setRangeFilterEntity(Map<String, Object> aggregations, String key) {
        List<RangeFilterEntity> entityList = new ArrayList<>();
        if(null != aggregations.get(key)) {
            List<Map<String, Object>> list =
                    objectMapper.convertValue(aggregations.get(key), new TypeReference<List<Map<String, Object>>>() {});
            for(Map<String, Object> map : list) {
                RangeFilterEntity entity = new RangeFilterEntity();
                entity.setKey((String) map.get("key"));
                entity.setCount((int) map.get("doc_count"));

                if (StringUtil.isNotEmpty(map.get("from"))){
                    entity.setFrom(new BigDecimal((double)map.get("from")));
                }

                if (StringUtil.isNotEmpty(map.get("to"))){
                    entity.setTo(new BigDecimal((double)map.get("to")));
                }
                entityList.add(entity);
            }
        }

        return entityList;
    }

    /**
     * @param entity
     * @param aggregations
     */
    private void setStatsFilter(AggregationEntity entity, Map<String, Object> aggregations) {
        entity.setStatsW(this.setStatsFilterEntity(aggregations, "stats-W"));
        entity.setStatsH(this.setStatsFilterEntity(aggregations, "stats-H"));
        entity.setStatsD(this.setStatsFilterEntity(aggregations, "stats-D"));
        entity.setStatsG(this.setStatsFilterEntity(aggregations, "stats-G"));
        entity.setStatsMl(this.setStatsFilterEntity(aggregations, "stats-ML"));
        entity.setStatsEcSlPc(this.setStatsFilterEntity(aggregations, "stats-EC_LS_DSN_PC"));
        entity.setStatsMcSlPc(this.setStatsFilterEntity(aggregations, "stats-MC_LS_DSN_PC"));
        entity.setStatsWclothesSize(this.setStatsFilterEntity(aggregations, "stats-W_CLOTHES_SIZE"));
        entity.setStatsWPantsSize(this.setStatsFilterEntity(aggregations, "stats-W_PANTS_SIZE"));
        entity.setStatsMclothesSize(this.setStatsFilterEntity(aggregations, "stats-M_CLOTHES_SIZE"));
        entity.setStatsMPantsSize(this.setStatsFilterEntity(aggregations, "stats-M_PANTS_SIZE"));
    }

    /**
     * @param aggregations
     * @param string
     * @return
     */
    private StatsFilterEntity setStatsFilterEntity(Map<String, Object> aggregations, String key) {
        StatsFilterEntity entity = new StatsFilterEntity();

        if(null != aggregations.get(key)) {
            Map<String, Object> map =
                    objectMapper.convertValue(aggregations.get(key), new TypeReference<Map<String, Object>>() {});
            entity.setCount((int) map.get("count"));
            if(null != map.get("min")) {
                entity.setMin(new BigDecimal((double)map.get("min")));
            }
            if(null != map.get("max")) {
                entity.setMax(new BigDecimal((double)map.get("max")));
            }
            if(null != map.get("avg")) {
                entity.setAvg(new BigDecimal((double)map.get("avg")));
            }
            if(null != map.get("sum")) {
                entity.setSum(new BigDecimal((double)map.get("sum")));
            }

            if(null != map.get("to")) {
                entity.setTo(new BigDecimal((double)map.get("to")));
            }

            if(null != map.get("from")) {
                entity.setFrom(new BigDecimal((double)map.get("from")));
            }

            if(null != map.get("doc_count")) {
                entity.setCount((int) map.get("doc_count"));
            }

            if(null != map.get("key")) {
                entity.setKey((String) map.get("key"));
            }
        }

        return entity;
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.SearchService#getTrendKeywordList()
     */
    @SuppressWarnings("unchecked")
    @Override
    public List<TrendKeywordRVO> getTrendKeywordList() throws RestException {
    	List<TrendKeywordRVO> trendList = new ArrayList<>();

        // local 환경 skip 처리
//        if("local".equals(System.getProperty("spring.profiles.active"))) {
//            return trendList;
//        }
        
        try {
            StringBuilder sb = new StringBuilder(daisySearchUrl);
            sb.append("/trend?trendTermTag=I");

            LOG.info("daisy trendkeyword url : " + sb.toString());            
            //String responseText = (String) restUtil.sendGETRestFul(sb.toString(), String.class, restUtil.getHeader()).getBody();
            Map<String, Object> response = (Map<String, Object>) restUtil.sendGETRestFul(sb.toString(), Map.class, restUtil.getHeader()).getBody();
            LOG.debug("result = {}", response.toString());

            List<Map<String, Object>> keywordList = (List<Map<String, Object>>) response.get("trendKeyword");
            for(Map<String, Object> keyword : keywordList) {
            	
            	int kwrdRnk = (int)keyword.get("kwrdRnk");
            	
            	if(kwrdRnk > 10) 
            		break;
            	
            	TrendKeywordRVO trendKeyword = new TrendKeywordRVO();
            	trendKeyword.setSeq((String)keyword.get("seq"));
        		trendKeyword.setKeywordName((String)keyword.get("kwrd"));
            	trendKeyword.setKeywordCount((int)keyword.get("kwrdCnt"));
            	trendKeyword.setKeywordRank(kwrdRnk);
            	trendKeyword.setKeywordStatus((String)keyword.get("kwrdStat"));
            	trendKeyword.setKeywordStatusCount((int)keyword.get("kwrdStatCnt"));
            	trendList.add(trendKeyword);
            }
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
			Date source = sdf.parse((String)response.get("endDate"));
			sdf.applyPattern("yyyy.MM.dd HH:mm");
            trendList.get(0).setUpdateTime(sdf.format(source));
            LOG.debug("trendList = {}", trendList.toString());
            
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return trendList;

    }
    
    @SuppressWarnings("unchecked")
    @Override
    public List<PersonKeywordRVO> getPersonKeywordList(PersonKeywordSVO svo) throws RestException {
    	
    	List<PersonKeywordRVO> personKeywordList = new ArrayList<PersonKeywordRVO>();

        // local 환경 skip 처리
        if("local".equals(System.getProperty("spring.profiles.active"))) {
            return personKeywordList;
        }
    	
    	try {
    		
    		String age = svo.getAge();
    		String genderCd = svo.getGenderCd();
    		
    		StringBuilder sb = new StringBuilder(daisyApiUrl)
			    		.append("/daisyApi/cx/bo/cxResultList.do?command=D_CX_PROFILE_SRCH&type=1&zone=CX_01")
			    		.append("&pid=").append(svo.getPcid())
			    		.append("&client=").append(svo.getClient())
			    		.append("&gender=").append(genderCd)
			    		.append("&age=").append(age);
    		
    		LOG.info("daisy personKeyword url : {}", sb.toString());
    		Map<String, Object> response = (Map<String, Object>) restUtil.sendGETRestFul(sb.toString(), Map.class, restUtil.getHeader()).getBody();
    		
    		LOG.debug("response: {}", response.toString());
    		
    		for (Map<String, String> map : (List<Map<String, String>>) response.get("result")) {

    			String rank = map.get("rank");
    			
    			if(10 < Integer.parseInt(rank))
    				break;
    			
    			PersonKeywordRVO rvo = new PersonKeywordRVO();
    			rvo.setRank(rank);
    			rvo.setWord(map.get("word"));
    			rvo.setAge(age);

    			String genderNm = "";
    			switch (genderCd) {
				case "1":	genderNm = "남성"; 	break;
				case "2": 	genderNm = "여성"; 	break;
				}
    			
    			rvo.setGenderNm(genderNm);
    			
    			personKeywordList.add(rvo);
			}
    		
    		LOG.debug("personKeywordList: {}", personKeywordList.toString());
    		
    	} catch(Exception e) {
    		LOG.debug(e.getMessage(), e);
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return personKeywordList;
    	
    }

    @SuppressWarnings("unchecked")
    @Override
    public AutoCompleteEntity getAutoCompleteKeyword(String query) throws RestException {
        AutoCompleteEntity entity = new AutoCompleteEntity();
        List<String> keywordList = new ArrayList<>();
        List<String> categoryList = new ArrayList<>();
        //return entity;

        // local 환경 skip 처리
        if("local".equals(System.getProperty("spring.profiles.active"))) {
            return entity;
        }

        try {
            StringBuilder sb = new StringBuilder();

            sb.append(daisySearchUrl).append("/sugg?query=").append(URLEncoder.encode(query, "UTF-8"));
            LOG.info("daisy autocomplete url : {}", sb.toString());
            Map<String, Object> response = (Map<String, Object>) restUtil.sendGETRestFul(sb.toString(), Map.class, restUtil.getHeader()).getBody();
            
            // 키워드
            List<Map<String, Object>> hits = (List<Map<String, Object>>) response.get("hits");
            for(Map<String, Object> map : hits) {
                Map<String, Object> source = (Map<String, Object>) map.get("_source");
                keywordList.add((String) source.get("keyword"));
            }

            // 카테고리
            Map<String, Object> aggregations = (Map<String, Object>) response.get("aggregations");
            List<Map<String, Object>> cateSmall = (List<Map<String, Object>>) aggregations.get("CTGR_SMALL_NM");
            if (cateSmall != null) {
                for(Map<String, Object> map : cateSmall) {
                    categoryList.add((String) map.get("key"));
                }
            }

            List<Map<String, Object>> cateMedium = (List<Map<String, Object>>) aggregations.get("CTGR_MEDIUM_NM");
            if (cateMedium != null) {
                for(Map<String, Object> map : cateMedium) {
                    categoryList.add((String) map.get("key"));
                }
            }


            List<Map<String, Object>> cateLarge = (List<Map<String, Object>>) aggregations.get("CTGR_LARGE_NM");
            if (cateLarge != null) {
                for(Map<String, Object> map : cateLarge) {
                    categoryList.add((String) map.get("key"));
                }
            }

            entity.setQuery(query);
            entity.setKeywordList(keywordList);
            entity.setCategoryList(categoryList);
        } catch(Exception e) {
            LOG.debug(e.getMessage(), e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return entity;

    }
    
    
    @SuppressWarnings("unchecked")
    @Override
    public List<SpecialKeywordEntity> getAutoCompleteKeywordSpecialPlan(AutoCompleteSVO svo) throws RestException {
    	List<SpecialKeywordEntity> specialList = new ArrayList<>();

        // local 환경 skip 처리
        if("local".equals(System.getProperty("spring.profiles.active"))) {
            return specialList;
        }
        
    	try {
	    	// 기획전 키워드 
	        StringBuilder sb = new StringBuilder();
	        
	        sb.append(daisySearchUrl).append("/suggPromo?query=").append(URLEncoder.encode(svo.getQuery(), "UTF-8"));
	        sb.append("&emc=").append(svo.getMda());
	        
	        if(StringUtil.isNotEmpty(svo.getMmrClsfCd())) {
                sb.append("&mmrClsfCd=").append(svo.getMmrClsfCd());
            } else {
            	sb.append("&mmrClsfCd=").append("001");
            }
	        
	        LOG.info("daisy spdp autocomplete url : {}", sb.toString());
	        Map<String, Object> response = (Map<String, Object>) restUtil.sendGETRestFul(sb.toString(), Map.class, restUtil.getHeader()).getBody();
	        LOG.info("spdp result = {}", response);
	        
	        List<Map<String, Object>> spHits = (List<Map<String, Object>>) response.get("hits");
	        for(Map<String, Object> map : spHits) {
	        	Map<String, Object> source = (Map<String, Object>) map.get("_source");
	        	SpecialKeywordEntity specialKeyword = new SpecialKeywordEntity();
	        	specialKeyword.setDpBgnDtm((String)source.get("DP_BGN_DTM"));
	        	specialKeyword.setExpoMmrClsfCd((String)source.get("EXPO_MMR_CLSF_CD"));
	        	specialKeyword.setExpoMdaTpCd((String)source.get("EXPO_MDA_TP_CD"));
	        	specialKeyword.setSpecialId((String)source.get("SPDP_ID"));
	        	specialKeyword.setSpecialName((String)source.get("SPDP_NM"));
	        	specialKeyword.setDpClDtm((String)source.get("DP_CL_DTM"));
	        	
	        	specialList.add(specialKeyword);
	        }
    	} catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

    	return specialList;
    }

    @Override
    public List<SearchPromotionRVO> searchPromotion(SearchSVO svo) throws RestException {
        String responseText = "";
        List<SearchPromotionRVO> result = new ArrayList<>();

        // local 환경 skip 처리
        if("local".equals(System.getProperty("spring.profiles.active"))) {
            return result;
        }

        try {
            StringBuilder sb = new StringBuilder();
            sb.append(daisySearchUrl).append("/promo").append("?query=");

            if(StringUtil.isNotEmpty(svo.getQuery())) {
            	String query = URLEncoder.encode(svo.getQuery().replace(",", " "), "UTF-8");
                sb.append(query);
            }
            //sb.append("?query=").append(svo.getQuery());
            sb.append("&from=").append(svo.getFrom());
            sb.append("&size=40");
            //sb.append("&size=").append(svo.getSize());
            sb.append("&emc=").append(svo.getClientMediaType());

            if(StringUtil.isNotEmpty(svo.getSessionCstClsfCd())) {
                sb.append("&mmrClsfCd=").append(svo.getSessionCstClsfCd());
            }

            LOG.info("daisy promo url : {}", sb.toString());
            responseText = (String) restUtil.sendGETRestFul(sb.toString(), String.class, restUtil.getHeader()).getBody();
            LOG.debug("result = {}", responseText);

            ObjectMapper objectMapper = new ObjectMapper();
            Map<String, Object> resultMap = objectMapper.readValue(responseText, new TypeReference<Map<String, Object>>() {});
            
            result = this.setSearchPromotionListToModel(resultMap, svo.getDevice());
            
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return result;
    }
    
    /**
     * 기획전 list
     * @author soom1021
     * @since 2019. 10. 25.
     * @param resultMap
     * @return
     * @throws RestException
     */
    @SuppressWarnings("unchecked")
    private List<SearchPromotionRVO> setSearchPromotionListToModel(Map<String, Object> resultMap, String device) throws RestException {
    	
    	List<SearchPromotionRVO> result =  new ArrayList<SearchPromotionRVO>();
        List<Map<String, Object>> hits = (List<Map<String, Object>>) resultMap.get("hits");
        List<String> spdpIds = new ArrayList<>();

    	// 현재 디바이스에 일치하는 기획전만 return
        if (hits.size() > 0) {
            for(Map<String, Object> map : hits) {
                Map<String, Object> source = (Map<String, Object>) map.get("_source");
                spdpIds.add((String) source.get("SPDP_ID"));
            }
            
            SpecialplanListSVO svo = new SpecialplanListSVO();
            svo.setSpecialplanIds(spdpIds);
            svo.setExpoMdaTpCd(device);
            
            List<SpecialplanListWithProductRVO> spdpList = specialplanService.selectSpecialplanListForSearch(svo);
            
    		for (SpecialplanListWithProductRVO rvo : spdpList) {
    	        for(Map<String, Object> map : hits) {
    	            Map<String, Object> source = (Map<String, Object>) map.get("_source");
    	            
    	            String spdpId = (String) source.get("SPDP_ID");
    	            
    	            if (rvo.getSpdpId().equals(spdpId)) {
    	            	
    	            	SearchPromotionRVO item = new SearchPromotionRVO();
		            	item.setSpdpId(spdpId);
		            	item.setEcCtntPtNm((String) source.get("EC_CTNT_PT_NM"));
		            	item.setEcCtntFlNm((String) source.get("EC_CTNT_FL_NM"));
		            	item.setMcCtntPtNm((String) source.get("MC_CTNT_PT_NM"));
		            	item.setMcCtntFlNm((String) source.get("MC_CTNT_FL_NM"));
		            	item.setAltCnn((String) source.get("ALT_CNN"));
		            	item.setBnrMainTpcNm((String) source.get("BNR_MAIN_TPC_NM"));
		            	item.setBnrSubTpcNm((String) source.get("BNR_SUB_TPC_NM"));
    	            	result.add(item);
    	            	
    	            }
    	        }
    		}
        }
        
        return result;
    }
    
    @Override
    public List<SearchEventRVO> searchEvent(SearchSVO svo) throws RestException {
        String responseText = "";
        List<SearchEventRVO> result = new ArrayList<>();

        try {
            StringBuilder sb = new StringBuilder();
            sb.append(daisySearchUrl).append("/event").append("?query=");

            if(StringUtil.isNotEmpty(svo.getQuery())) {
            	String query = URLEncoder.encode(svo.getQuery().replace(",", " "), "UTF-8");
                sb.append(query);
            }
            //sb.append("?query=").append(svo.getQuery());
            sb.append("&from=").append(svo.getFrom());
            sb.append("&size=40");
            //sb.append("&size=").append(svo.getSize());
            sb.append("&emc=").append(svo.getClientMediaType());

            if(StringUtil.isNotEmpty(svo.getSessionCstClsfCd())) {
                sb.append("&mmrClsfCd=").append(svo.getSessionCstClsfCd());
            }

            LOG.info("daisy event url : {}", sb.toString());
            responseText = (String) restUtil.sendGETRestFul(sb.toString(), String.class, restUtil.getHeader()).getBody();
            LOG.debug("result = {}", responseText);

            ObjectMapper objectMapper = new ObjectMapper();
            Map<String, Object> resultMap = objectMapper.readValue(responseText, new TypeReference<Map<String, Object>>() {});
            
            result = this.setSearchEventListToModel(resultMap, svo.getDevice());
            
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return result;
    }
    
    /**
     * 이벤트 list
     * @author soom1021
     * @since 2019. 10. 25.
     * @param resultMap
     * @return
     * @throws RestException
     */
    @SuppressWarnings("unchecked")
    private List<SearchEventRVO> setSearchEventListToModel(Map<String, Object> resultMap, String device) throws RestException {
    	List<SearchEventRVO> result =  new ArrayList<SearchEventRVO>();
        List<Map<String, Object>>   hits    = (List<Map<String, Object>>) resultMap.get("hits");
        List<String> eventNos = new ArrayList<>();

    	// 현재 디바이스에 일치하는 기획전만 return
        if (hits.size() > 0) {
            for(Map<String, Object> map : hits) {
                Map<String, Object> source = (Map<String, Object>) map.get("_source");
                eventNos.add((String) source.get("EVENT_NO"));
            }
            
            EventPromotionBannerSVO svo = new EventPromotionBannerSVO();
            svo.setEventNos(eventNos.toArray(new String[0]));
            svo.setExpoMdaTpCd(device);
            
            List<EventRVO> eventList = eventService.selectEventListForSearch(svo);
            
    		for (EventRVO rvo : eventList) {
    	        for(Map<String, Object> map : hits) {
    	            Map<String, Object> source = (Map<String, Object>) map.get("_source");
    	            if (rvo.getEventNo().equals(source.get("EVENT_NO"))) {
    	            	SearchEventRVO item = new SearchEventRVO();
    	            	if (source.get("INTG_EVENT_ID") != null) {
    		            	item.setIntgEventId((String) source.get("INTG_EVENT_ID"));
    	            	}
    	            	if (source.get("EC_CTNT_PT_NM") != null) {
    		            	item.setEcCtntPtNm((String) source.get("EC_CTNT_PT_NM"));
    	            	}
    	            	if (source.get("EC_CTNT_FL_NM") != null) {
    		            	item.setEcCtntFlNm((String) source.get("EC_CTNT_FL_NM"));
    	            	}
    	            	if (source.get("MC_CTNT_PT_NM") != null) {
    		            	item.setMcCtntPtNm((String) source.get("MC_CTNT_PT_NM"));
    	            	}
    	            	if (source.get("MC_CTNT_FL_NM") != null) {
    		            	item.setMcCtntFlNm((String) source.get("MC_CTNT_FL_NM"));
    	            	}
    	            	// KSHOPSR-1339 묶음배송 상품 화면 배너 링크 오류
    	            	if (source.get("EVENT_NO") != null) {
    	            		item.setEventNo((String) source.get("EVENT_NO"));
    	            	}
    	            	result.add(item);
    	            }
    	        }
    		}
        }
        
        return result;
    }

    @SuppressWarnings("unchecked")
    @Override
    public SearchRVO searchBarText() throws RestException {
        String responseText = "";
    	SearchRVO rvo = new SearchRVO();

    	// local 환경 skip 처리
        if("local".equals(System.getProperty("spring.profiles.active"))) {
            return rvo;
        }

        try {
            StringBuilder sb = new StringBuilder();
            sb.append(daisySearchUrl).append("/suggAnchor");

            LOG.info("daisy searchbartext url : {}", sb.toString());
            responseText = (String) restUtil.sendGETRestFul(sb.toString(), String.class, restUtil.getHeader()).getBody();
            LOG.debug("result = {}", responseText);

            ObjectMapper objectMapper = new ObjectMapper();
            Map<String, Object> resultMap = objectMapper.readValue(responseText, new TypeReference<Map<String, Object>>() {});
            List<Map<String, Object>> sbtList = (List<Map<String, Object>>) resultMap.get("suggAnchorList");

            int sbtListSize = sbtList.size();
            int randNum = 0;

            if (sbtListSize > 1) {
                randNum = new SecureRandom().nextInt(sbtListSize); // 난수
            } else if (sbtListSize < 1) {
                return rvo;
            }

            rvo.setAnchorText((String) sbtList.get(randNum).get("anchorText"));
            rvo.setActionType((String) sbtList.get(randNum).get("actionType"));
            rvo.setActionValue((String) sbtList.get(randNum).get("actionValue"));

        } catch(Exception e) {
            LOG.error(e.getMessage(), e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return rvo;
    }

	@SuppressWarnings("unchecked")
	@Override
	public List<String> getRecommendKeywordGoodsList(SearchSVO svo) throws RestException {
		
		List<String> recmmdKwdGoodsIdList = new ArrayList<String>();
    	
    	try {
    		
    		String device = svo.getDevice();
    		String client = "APP".equals(device) ? "MA" : ( "MC".equals(device) ? "MW" : "EC");
    		
    		StringBuilder sb = new StringBuilder(daisyApiUrl)
			    		.append("/daisyApi/picks/bo/pickGoodsList.do?command=D_PICKS_GOODS_SRCH&type=1&zone=10")
			    		.append("&pid=").append(svo.getPcid())
			    		.append("&client=").append(client)
			    		.append("&word=").append(URLEncoder.encode(svo.getQuery(), "UTF-8"));
    		
    		LOG.info("daisy recommendKeywordGoodsList url : {}", sb.toString());
    		Map<String, Object> response = (Map<String, Object>) restUtil.sendGETRestFul(sb.toString(), Map.class, restUtil.getHeader()).getBody();
    		LOG.debug("response: {}", response.toString());
    		
    		List<Map<String, Object>> goods = (List<Map<String, Object>>) MapUtils.getObject(response, "goods");
	        	recmmdKwdGoodsIdList = Optional.ofNullable(goods).map(Collection::stream).orElseGet(Stream::empty)
    	                .map(m -> MapUtils.getString(m, "goods_code"))
    	                .limit(10) 
    	                .collect(toList());
    		
    		LOG.debug("recommendKeywordGoodsList: {}", recmmdKwdGoodsIdList.toString());
    		
    	} catch(Exception e) {
    		LOG.debug(e.getMessage(), e);
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    	
    	return recmmdKwdGoodsIdList;
		
	}
}
