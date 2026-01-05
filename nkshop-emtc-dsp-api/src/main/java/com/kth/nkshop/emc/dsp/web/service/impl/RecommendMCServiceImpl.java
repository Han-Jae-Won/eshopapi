package com.kth.nkshop.emc.dsp.web.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.dsp.web.service.RecommendMCService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryByRecommendCateRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayRecommendGnbSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;

@Service("DspRecommendMCServiceImpl")
public class RecommendMCServiceImpl implements RecommendMCService {
	private static final Logger LOG = LoggerFactory.getLogger(RecommendMCServiceImpl.class);
	
	@Autowired
    private DspData dspData;

	@Autowired
	private RestUtil restUtil;
	
	/** 전시 API URL */
	@Value("${api.dsp.url}")
	private String dspApiUrl;
	
	private static final ObjectMapper objectMapper = new ObjectMapper();
	
	/**
	 * 추천GNB.상품목록조회.
	 * 
	 * @param templateSvo
	 * @return
	 */
	@Override
	public DisplayTemplateRVO getCategoryTemplate(DisplayTemplateSVO templateSvo) {
		DisplayTemplateRVO templateRvo = null;//new DisplayTemplateRVO();
		
		//템플릿.정보조회.
		try {
            templateRvo = dspData.getCategoryTemplate(templateSvo);
        } catch (Exception e) {
            LOG.warn(e.getMessage(), e); return templateRvo;
        }
		
		//
		if(templateRvo != null) {
			int count = 0;
			for(DisplayCornerRVO corner : templateRvo.getDisplayCornerList()) {
				LOG.info("getDpCrnNm={},dpCrnRelmId={}", corner.getDpCrnNm(), corner.getDpCrnRelmId());
	            for(DisplayCornerTargetRVO item : corner.getDisplayCornerTargetList()) {
	            	//LOG.info("#####item{}={}", ++count, item);
	            	if(item != null && item.getCrnItmClsfCd() != null) {
	            		/*
	            		 * TODO:신규추천API.개발완료.후.추가작업.
	            		 * item=구좌.상품.정보.(CRN_ITM_CLSF_CD_013 OR 900)
	            		 */
	            		//추천구좌.이면.
	            		if(CodeConstants.CRN_ITM_CLSF_CD_101.equals(item.getCrnItmClsfCd())) {
	            			//데이터조회.페이징.설정.
	            			int rowsPerPage = (int)item.getItmDpCunt();
	            			templateSvo.setCurrentPage(1);
	            			templateSvo.setRowsPerPage(rowsPerPage);
	            			
	            			//신규추천GNB:상품목록조회.
	            			this.getGnbRecommendProduct(templateSvo, item);
	            		}
	            	}
	            }
			}
		}
		
		
		return templateRvo;
	}
	
	
	/**
	 * 추천GNB.더보기.상품목록조회.
	 * 
	 * @param params
	 * @return
	 */
	@Override
	public DisplayCornerTargetRVO getGnbRecommendProductMore(DisplayRecommendGnbSVO recommendGnbSvo) {
		DisplayTemplateSVO templateSvo = new DisplayTemplateSVO();
		DisplayCornerTargetRVO item = new DisplayCornerTargetRVO();
		
		//조회.갯수.
		int currentPage = recommendGnbSvo.getCurrentPage();
		int rowsPerPage = recommendGnbSvo.getRowsPerPage();
		
		//데이터조회.페이징.설정.
		if(currentPage == 0) {
			templateSvo.setCurrentPage(1);
		}else {
			templateSvo.setCurrentPage(currentPage);
		}
		templateSvo.setRowsPerPage( rowsPerPage );
		
		//추천데이터.조회.파라미터.
		templateSvo.setCtgrCdId(recommendGnbSvo.getCtgrCdId());
		templateSvo.setTmplNo(recommendGnbSvo.getTmplNo());
		item.setDpCrnNo(recommendGnbSvo.getDpCrnNo());
		
		//신규추천GNB:상품목록조회.
		this.getGnbRecommendProduct(templateSvo, item);
    	
    	return item;
	}
	
	/**
	 * 신규추천GNB.상품정보조회.
	 * 
	 * @param templateSvo
	 * @param item
	 * @throws Exception
	 */
	private void getGnbRecommendProduct(DisplayTemplateSVO templateSvo, DisplayCornerTargetRVO item) {
		try {
			//
	    	List<ProductSummaryRVO> productList = dspData.getGnbRecommendProduct(templateSvo, item);
	    	item.setProducts(productList);
		}catch (Exception e) {
			LOG.error("#####ERROR={}", e.getMessage());
		}
	}
	

	/**
	 * 추천(Daisy).키워드추천.상품목록조회.
	 * (KSHOPSR-7050:2022.08.22:키워드추천.로직변경)
	 * @param templateSvo
	 * @return
	 */
	@Override
	public DisplayTemplateRVO getRecommendDaisyKeywordPrds(DisplayRecommendGnbSVO recommendGnbSvo) {
		DisplayTemplateRVO templateRvo = null;//new DisplayTemplateRVO();
		
		//템플릿.정보조회.
		try {
            templateRvo = dspData.getDaisyKeywordPrds(recommendGnbSvo);
        } catch (Exception e) {
            LOG.warn(e.getMessage(), e); return templateRvo;
        }
		
		return templateRvo;
	}

	@Override
	public DisplayCornerTargetRVO getRecommendPagingProduct(Map<String, String> svo) {
		DisplayCornerTargetRVO item = new DisplayCornerTargetRVO();
		
    	String ctgrCdId         = MapUtils.getString(svo , "ctgrCdId");
    	String tmplNo           = MapUtils.getString(svo , "tmplNo");
    	String dpCrnNo          = MapUtils.getString(svo , "dpCrnNo");
    	String dpCrnItmNo       = MapUtils.getString(svo , "dpCrnItmNo");
    	String prdExpoInfoVal   = MapUtils.getString(svo , "prdExpoInfoVal");
    	String ctgrId           = MapUtils.getString(svo , "ctgrId");
    	Long offset             = MapUtils.getLong(svo   , "offset", 0L);                // default : 0
    	Long limit              = MapUtils.getLong(svo   , "limit", 10L);                // default : 10
		
    	List<ProductSummaryRVO> productList = dspData.getTmplPagingProduct(ctgrCdId, tmplNo, dpCrnNo, dpCrnItmNo, prdExpoInfoVal, ctgrId, offset, limit);
		item.setProducts(productList);
    	return item;
	}
	
	@Override
	public List<ProductSummaryRVO> getRecommendProductSummaryList(ProductSummarySVO svo) throws RestException {
		List<ProductSummaryRVO> recommendProductList = null;
        try {
            RestResponse<List<ProductSummaryRVO>> restResponse = ((ResponseEntity<RestResponse<List<ProductSummaryRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/getRecommendProductSummaryList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	recommendProductList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<ProductSummaryRVO>>() {});
            	
            	if (recommendProductList != null && CollectionUtils.isNotEmpty(recommendProductList) && StringUtil.isNotEmpty(svo.getCstId())) {
            		dspData.updateRecommendCustInfo(svo.getCstId(), recommendProductList);
                }
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return recommendProductList;
	}


	@Override
	public List<ProductSummaryByRecommendCateRVO> getRecommendCateProductSummaryList(ProductSummarySVO svo)
			throws RestException {
		List<ProductSummaryByRecommendCateRVO> recommendProductList = null;
        try {
            RestResponse<List<ProductSummaryByRecommendCateRVO>> restResponse = ((ResponseEntity<RestResponse<List<ProductSummaryByRecommendCateRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/getRecommendCateProductSummaryList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	recommendProductList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<ProductSummaryByRecommendCateRVO>>() {});
            	
            	if (recommendProductList != null && CollectionUtils.isNotEmpty(recommendProductList) && StringUtil.isNotEmpty(svo.getCstId())) {
            		for(ProductSummaryByRecommendCateRVO cate:recommendProductList) {
            			dspData.updateRecommendCustInfo(svo.getCstId(), cate.getProductList());
            		}
                }
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return recommendProductList;
	}

	@Override
	public List<ProductSummaryRVO> getBuzzniRecommendProductSummaryList(ProductSummarySVO svo) throws RestException {
		List<ProductSummaryRVO> recommendProductList = null;
		try {
//			RestResponse<List<ProductSummaryRVO>> restResponse = ((ResponseEntity<RestResponse<List<ProductSummaryRVO>>>) restUtil.sendPOSTRestFul("http://www-l.kshop.co.kr:9012/display/api/product/getBuzzniRecommendProductSummaryList", svo, RestResponse.class, restUtil.getHeader())).getBody();
			RestResponse<List<ProductSummaryRVO>> restResponse = ((ResponseEntity<RestResponse<List<ProductSummaryRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/getBuzzniRecommendProductSummaryList", svo, RestResponse.class, restUtil.getHeader())).getBody();

			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				recommendProductList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<ProductSummaryRVO>>() {});

				if (recommendProductList != null && CollectionUtils.isNotEmpty(recommendProductList) && StringUtil.isNotEmpty(svo.getCstId())) {
					dspData.updateRecommendCustInfo(svo.getCstId(), recommendProductList);
				}
			}
		} catch (ResourceAccessException e) {
			if (e.getCause() instanceof RestException) {
				throw (RestException) e.getCause();
			} else {
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}
		return recommendProductList;
	}
}
