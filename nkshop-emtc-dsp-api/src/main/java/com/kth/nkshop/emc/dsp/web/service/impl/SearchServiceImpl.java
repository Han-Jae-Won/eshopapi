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

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.dsp.web.service.SearchService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.board.FaqListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.search.AutoCompleteEntity;
import com.kth.nkshop.emtc.domain.dsp.search.AutoCompleteSVO;
import com.kth.nkshop.emtc.domain.dsp.search.PersonKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.search.PersonKeywordSVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchDspPageRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchDspPageSVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchQckSrchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchQckSrchSVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchEventRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchPromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchSVO;
import com.kth.nkshop.emtc.domain.dsp.search.SpecialKeywordEntity;
import com.kth.nkshop.emtc.domain.dsp.search.TrendKeywordRVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * [class 설명]
 *
 * @author JoHyunChul
 * @since 2019. 3. 20.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 3. 20.    JoHyunChul        최초작성
 *      </pre>
 */

@Service("DspSearchServiceImpl")
public class SearchServiceImpl implements SearchService {
    private static final Logger LOG = LoggerFactory.getLogger(SearchServiceImpl.class);

    @Autowired
    private RestUtil restUtil;

    @Value("${api.dsp.url}")
    private String dspApiUrl;

    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
      * [메소드 설명]
      * [params 설명]
      * [return 설명]
      * [throws 설명]
      * @see com.kth.nkshop.emc.dsp.web.service.SearchService#getRiseKeywordList()
      */
    @SuppressWarnings("unchecked")
    @Override
    public List<TrendKeywordRVO> getTrendKeywordList() {
    	List<TrendKeywordRVO> trdKwdList = new ArrayList<>();
    	try {
    		
    		RestResponse<List<TrendKeywordRVO>> response = (RestResponse<List<TrendKeywordRVO>>) sendPostSearch("trendKeyword", null);
    		
    		if(HttpStatus.OK.toString().equals(response.getResultCode()))
    			trdKwdList = objectMapper.convertValue(response.getData(), ArrayList.class);

    		LOG.debug("trendKeywordList: {}", trdKwdList);
    		
    	} catch (Exception e) {
    		LOG.error("getTrendKeywordList: {}", e.toString());
    	}
    	
    	return trdKwdList;
      }
      
    @SuppressWarnings("unchecked")
    @Override
    public List<PersonKeywordRVO> getPersonKeywordList(PersonKeywordSVO svo) {
    	
    	List<PersonKeywordRVO> psKwdList = new ArrayList<>();
    	try {
    		
    		RestResponse<List<PersonKeywordRVO>> response = (RestResponse<List<PersonKeywordRVO>>) sendPostSearch("personKeyword", svo);
    		if(HttpStatus.OK.toString().equals(response.getResultCode())) 
    			psKwdList = objectMapper.convertValue(response.getData(), ArrayList.class);
			  
    		LOG.debug("personKeywordList: {}", psKwdList);
    		
    	} catch (Exception e) {
    		LOG.error("getPersonKeywordList: {}", e.toString());
    	}
    	
    	return psKwdList;
    }
    
	@SuppressWarnings("unchecked")
    @Override
    public List<ProductSummaryRVO> getRecommendKeywordGoodsList(SearchSVO svo) {
		
    	List<ProductSummaryRVO> recmmdKwdGdsList = new ArrayList<ProductSummaryRVO>();
    	
    	try {
    		
    		RestResponse<List<String>> recmmdResponse = (RestResponse<List<String>>) sendPostSearch("recommendKeywordGoods", svo);
    		
    		if(HttpStatus.OK.toString().equals(recmmdResponse.getResultCode())) {
    			
				/* 키워드 추천상품ID 리스트 */
    			List<String> recmmdPrdIdList = objectMapper.convertValue(recmmdResponse.getData(), ArrayList.class);
    			
    			ProductSummarySVO prdSVO = new ProductSummarySVO();
    			prdSVO.setExpoMmrClsfCd(svo.getSessionCstClsfCd());
    			prdSVO.setPrdIds(recmmdPrdIdList);
    			
    			LOG.debug("recommendKeywordGoodsId List: {}", recmmdPrdIdList);
    			
    			RestResponse<List<ProductSummaryRVO>> prdResponse = (RestResponse<List<ProductSummaryRVO>>) 
    					restUtil.sendPOSTRestFul(new StringBuffer(dspApiUrl).append("/product/getProductSummaryInfoList").toString()
    							, prdSVO
    							, RestResponse.class
    							, restUtil.getHeader()).getBody();
    			
    			if(HttpStatus.OK.toString().equals(prdResponse.getResultCode())) {
    				
    				List<ProductSummaryRVO> gdsList = objectMapper.convertValue(prdResponse.getData(), objectMapper.getTypeFactory().constructCollectionType(ArrayList.class, ProductSummaryRVO.class));
    				
					/* 검색엔진 prdId 기준 재정렬 */
    				for (String prdId : recmmdPrdIdList) 
    					for (ProductSummaryRVO rvo : gdsList) 
    						if(prdId.equals(rvo.getDpPrdId())) {
    							recmmdKwdGdsList.add(rvo);
    							break;
    						}
    				
    				
    			}
    			
    			LOG.debug("recommendKeywordGoodsList: {}", recmmdKwdGdsList);
    		}
    		
    	} catch (Exception e) {
    		LOG.error("getRecommendKeywordGoodsList: {}", e.toString());
    	}
    	return recmmdKwdGdsList;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.SearchService#getAutoCompleteKeyword(java.lang.String)
     */
    @SuppressWarnings("unchecked")
    @Override
    public AutoCompleteEntity getAutoCompleteKeyword(String query) {
    	
        AutoCompleteEntity entity = new AutoCompleteEntity();
        entity.setQuery(query);

        try {
        	
            RestResponse<AutoCompleteEntity> response = (RestResponse<AutoCompleteEntity>) sendPostSearch("autoCompleteKeyword", query);
            
            if(HttpStatus.OK.toString().equals(response.getResultCode())) 
            	entity = objectMapper.convertValue(response.getData(), AutoCompleteEntity.class);
            
        } catch (Exception e) {
        	LOG.error("getAutoCompleteKeyword: {}" ,e.toString());
        }

        return entity;
    }
    
    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.SearchService#getAutoCompleteKeywordSpecialPlan(java.lang.String)
     */
    @SuppressWarnings("unchecked")
    @Override
    public List<SpecialKeywordEntity> getAutoCompleteKeywordSpecialPlan(String query, String mda) {
    	
    	List<SpecialKeywordEntity> specialList = new ArrayList<>();
    	AutoCompleteSVO autoSvo = new AutoCompleteSVO();
    	autoSvo.setQuery(query);
    	autoSvo.setMda(mda);
    	autoSvo.setMmrClsfCd(SessionUtil.getCstClsfCd());
    	autoSvo.setEmYn(SessionUtil.getEmYn());

        try {
            RestResponse<List<SpecialKeywordEntity>> response = (RestResponse<List<SpecialKeywordEntity>>) sendPostSearch("autoCompleteKeywordSpecialPlan", autoSvo);
            
            if(HttpStatus.OK.toString().equals(response.getResultCode())) 
            	specialList = objectMapper.convertValue(response.getData(), ArrayList.class);
            
        } catch (Exception e) {
        	LOG.error("getAutoCompleteKeywordSpecialPlan: {}", e.toString());
        }

        return specialList;
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.SearchService#search(com.kth.nkshop.emtc.domain.dsp.search.SearchSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public SearchRVO search(SearchSVO svo) {
        SearchRVO rvo = new SearchRVO();
        try {
            RestResponse<SearchRVO> response = (RestResponse<SearchRVO>) sendPostSearch("search", svo);
            
            if(HttpStatus.OK.toString().equals(response.getResultCode())) 
                rvo = objectMapper.convertValue(response.getData(), SearchRVO.class);
            
        } catch(Exception e) {
            LOG.debug("search: {}", e.toString());
        }
        return rvo;
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.SearchService#search(com.kth.nkshop.emtc.domain.dsp.search.SearchSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public List<SearchPromotionRVO> getPromotionList(SearchSVO svo) {
    	List<SearchPromotionRVO> resultMap = new ArrayList<>();
        try {
        	
            RestResponse<List<SearchPromotionRVO>> response = (RestResponse<List<SearchPromotionRVO>>) sendPostSearch("promo", svo);
            
            if(HttpStatus.OK.toString().equals(response.getResultCode())) 
                resultMap = objectMapper.convertValue(response.getData(),  new TypeReference<List<SearchPromotionRVO>>() {});
            
        } catch(Exception e) {
            LOG.error("getPromotionList: {}", e.toString());
        }
        return resultMap;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.SearchService#search(com.kth.nkshop.emtc.domain.dsp.search.SearchSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public List<SearchEventRVO> getEvent(SearchSVO svo) {
    	List<SearchEventRVO> resultMap = new ArrayList<>();
        try {
        	
            RestResponse<List<SearchEventRVO>> response = (RestResponse<List<SearchEventRVO>>) sendPostSearch("event", svo);
            
            if(HttpStatus.OK.toString().equals(response.getResultCode())) 
                resultMap = objectMapper.convertValue(response.getData(), new TypeReference<List<SearchEventRVO>>() {});
            
        } catch(Exception e) {
            LOG.error("getEvent: {}", e.toString());
        }
        return resultMap;
    }
    
    @SuppressWarnings("unchecked")
    @Override
    public SearchRVO getBarText(){
        SearchRVO rvo = new SearchRVO();
        try {
        	
            RestResponse<SearchRVO> response = (RestResponse<SearchRVO>) sendPostSearch("searchBarText", null);
            
            if(HttpStatus.OK.toString().equals(response.getResultCode())) 
                rvo = objectMapper.convertValue(response.getData(), SearchRVO.class);
            
        } catch(Exception e) {
            LOG.error("getBarText: " + e.toString());
        }
        
        return rvo;
    }
    
    private RestResponse<?> sendPostSearch(String mapper, Object param) throws Exception{
    	return (RestResponse<?>) restUtil.sendPOSTRestFul(new StringBuffer(dspApiUrl).append("/search/").append(mapper).toString()
    													, param
    													, RestResponse.class
    													, restUtil.getHeader()).getBody();
    }

	@Override
	public PagingVO<FaqRVO> getFaqList(FaqListSVO svo) throws ViewException {
        PagingVO<FaqRVO> faqList = new PagingVO<FaqRVO>();
        try {
            @SuppressWarnings("unchecked")
            RestResponse<PagingVO<FaqRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<FaqRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/board/getFaqList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                faqList = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<FaqRVO>>() {});
                return faqList;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                faqList.setList(null);
                faqList.setTotalCnt(0);
                return faqList;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "FAQ 목록 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
	}

    @Override
    public RestResponse<SchQckSrchRVO> getSchQckSrchInfo(SchQckSrchSVO schQckSrchSVO) throws RestException {
        RestResponse<SchQckSrchRVO> restResponse = null;
        try {
            restResponse = ((ResponseEntity<RestResponse<SchQckSrchRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/schQckSrch/getSchQckSrchInfo", schQckSrchSVO, RestResponse.class, restUtil.getHeader())).getBody();
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return restResponse;
    }

    @Override
    public RestResponse<List<SchDspPageRVO>> getSchDspPageList(SchDspPageSVO schDspPageSVO) throws RestException {
        RestResponse<List<SchDspPageRVO>> restResponse = null;
        try {
            restResponse = ((ResponseEntity<RestResponse<List<SchDspPageRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/schDspPage/getSchDspPageList", schDspPageSVO, RestResponse.class, restUtil.getHeader())).getBody();
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return restResponse;
    }
    
}
