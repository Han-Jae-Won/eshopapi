package com.kth.nkshop.emc.dsp.web.service;

import java.util.List;
import java.util.Map;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryByRecommendCateRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayRecommendGnbSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;

public interface RecommendMCService {
	
	/**
	 * 추천GNB.상품목록조회.
	 * 
	 * @param templateSvo
	 * @return
	 */
	public DisplayTemplateRVO getCategoryTemplate(DisplayTemplateSVO templateSvo);
	
	/**
	 * 추천GNB.더보기.상품목록조회.
	 * 
	 * @param params
	 * @return
	 */
	public DisplayCornerTargetRVO getGnbRecommendProductMore(DisplayRecommendGnbSVO recommendGnbSvo);
	
	public DisplayCornerTargetRVO getRecommendPagingProduct(Map<String, String> svo);
	
	/**
	 * 추천(Daisy).키워드추천.상품목록조회.
	 * (KSHOPSR-7050:2022.08.22:키워드추천.로직변경)
	 * @param templateSvo
	 * @return
	 */
	public DisplayTemplateRVO getRecommendDaisyKeywordPrds(DisplayRecommendGnbSVO recommendGnbSvo);
	
	public List<ProductSummaryRVO> getRecommendProductSummaryList(ProductSummarySVO svo) throws RestException;
	
	public List<ProductSummaryByRecommendCateRVO> getRecommendCateProductSummaryList(ProductSummarySVO svo) throws RestException;

	public List<ProductSummaryRVO> getBuzzniRecommendProductSummaryList(ProductSummarySVO svo) throws RestException;
}
