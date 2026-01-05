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
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.common.AbstractPagingSVOEntity;
import com.kth.nkshop.emtc.domain.dsp.product.BestProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.CategoryWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.CornerItemWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.PriceBestForGiftWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductPriceSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryByRecommendCateRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.product.RvwSpecialplanCtntWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.SpecialplanWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.TimeDealWithProductSVO;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2018. 12. 11.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 11.    JoHyunChul        최초작성
 *      </pre>
 */

@Mapper
@Repository
public interface ProductEtcDspDbMapper {
    List<GoodsAssessmentRVO> getGoodsAssessmentList(GoodsAssessmentListSVO svo);
    GoodsAssessmentRVO getGoodsAssessment(GoodsAssessmentSVO svo);
    ProductEvaluationScoreRVO getProductEvaluationScore(ProductEvaluationScoreSVO svo);
    /**
     * 추천상품 Top12 조회
     * @return
     */
    List<String> getRecommendProductIds();
    /**
     * 베스트상품 totalcount
     * @param svo
     * @return
     */
    int getBestProductTotalCount(BestProductSVO svo);
    /**
     * @param svo
     * @return
     */
    List<String> getBestProductPrdIds(AbstractPagingSVOEntity svo);
    /**
     * @return
     */
    int getCategoryBestProductTotalCount(BestProductSVO svo);
    /**
     * @param svo
     * @return
     */
    List<String> getCategoryBestProductPrdIds(BestProductSVO svo);
    /**
     * @param productSvo
     * @return
     */
    List<ProductPriceSummaryRVO> getProductPriceSummaryList(ProductSummarySVO productSvo);
    /**
     * @param productSvo
     * @return
     */
    List<ProductSummaryRVO> getProductSummaryList(ProductSummarySVO productSvo);
    /**
     * @param productSvo
     * @return
     */
    List<ProductSummaryRVO> getProductSummaryListByPrdIds(ProductSummarySVO productSvo);
	
    /**
     * @param productSvo
     * @return
     */
    List<ProductSummaryRVO> getProductSummaryInfoList(ProductSummarySVO productSvo);
    /**
     * @author goldfish
     * @since 2019. 6. 14.
     * @param svo
     * @return
     */
    List<ProductSummaryRVO> getCategoryProductSummaryList(CategoryWithProductSVO svo);
    /**
     * @author goldfish
     * @since 2019. 6. 14.
     * @param svo
     * @return
     */
    List<ProductSummaryRVO> getCategoryProductSummaryList(CornerItemWithProductSVO svo);
    
    /**
     * @author KJK
     * @since 2021. 3. 8.
     * @param svo
     * @return
     */
    List<ProductSummaryRVO> getCategoryProductSummaryList(TimeDealWithProductSVO svo);
    
    /**
     * @author KJK
     * @since 2021. 4. 22.
     * @param svo
     * @return
     */
    List<ProductSummaryRVO> getCategoryProductSummaryList(PriceBestForGiftWithProductSVO svo);
   
    /**
     * @author goldfish
     * @since 2019. 6. 14.
     * @param svo
     * @return
     */
    List<ProductSummaryRVO> getCategoryProductSummaryList(SpecialplanWithProductSVO svo);
    
    /**
     * @author
     * @since 2025.02.06.
     * @param svo
     * @return
     */
    List<ProductSummaryRVO> getCategoryProductSummaryList(RvwSpecialplanCtntWithProductSVO svo);

    /**
     * 신규추천GNB.상품코드조회.
     * @param svo
     * @return
     */
    List<Map<String, Object>> selectRecommendGnbPrdIds(Map<String, Object> svo);
    
    /**
     * @param productSvo
     * @return
     */
    List<ProductSummaryRVO> getProductSummaryListUseLimit(@Param("prdSvo") ProductSummarySVO productSvo, int dspCnt);
    
    String getProductSpecialPlanIds(@Param("prdId") String prdId);
    
    List<ProductSummaryRVO> getRecommendProductSummaryList(@Param("prdSvo") ProductSummarySVO productSvo);
    
    List<ProductSummaryByRecommendCateRVO> getRecommendCateProductSummaryList(@Param("prdSvo") ProductSummarySVO productSvo);
    
    ProductSummaryRVO getRecommendProductSummary(@Param("prdSvo") ProductSummarySVO productSvo);
    
    List<ProductSummaryRVO> getBuzzniRecommendProductSummaryList(@Param("prdSvo") ProductSummarySVO productSvo);
}
