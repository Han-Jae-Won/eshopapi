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

import com.kth.nkshop.emtc.domain.dsp.gdas.GdasCstShtfRequest;
import com.kth.nkshop.emtc.domain.dsp.gdas.GdasRmdRequest;
import com.kth.nkshop.emtc.domain.dsp.product.BestProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentImageDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentImageDetailSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentModifySVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentReportSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDetailBannerRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDetailNewBannerRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDetailNewBannerSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductFaultregistrationReportSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductImageDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductManualDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductPromotionSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductRmRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSafetyCertificationRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSafetyCertificationSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSearchwordDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithBroadcastScheduleRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.product.RecommendproductSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StkoDlvArrDateSVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * [class 설명]
 *
 * @author JoHyunChul
 * @since 2018. 12. 12.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 12.    JoHyunChul        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface ProductMainDbMapper {
	
	/**
	 * 상품마스터 테이블만 조회<br>
	 * 상품ID외에 어떤 조건도 없음.
	 * 
	 * @author removealot
	 * @since 2019. 3. 7.
	 * @param prdId 상품ID
	 * @return
	 */
	ProductMasterRVO selectProductMaster(@Param("prdId") String prdId);
	
	/**
	 * 상품 한 건 조회.
	 * 
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param prdId 상품ID
	 * @param ordMdaTpCd 주문매체코드
	 * @param slMdaTpCd 판매매체코드
	 * @param imgSzClsfCds 이미지사이즈유형코드 
	 * @param untPrdIds 속성상품ID 목록
	 * @return
	 */
	ProductWithRelevantInfoRVO selectProduct(@Param("prdId") String prdId, @Param("ordMdaTpCd") String ordMdaTpCd, @Param("slMdaTpCd") String slMdaTpCd,
			@Param("imgSzClsfCds") String[] imgSzClsfCds, @Param("untPrdIds") String[] untPrdIds);

	/**
	 * 상품 최소정보 목록 조회<br>
	 * <br>
	 * 조회 항목:
	 * <ul>
	 *   <li>상품ID</li>
	 *   <li>상품명</li>
	 *   <li>가격 목록</li>
	 *   <li>옵션 목록</li>
	 * </ul>
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param prdIds 상품ID 목록
	 * @param imgSzClsfCds 이미지사이즈유형코드 
	 * @return
	 */
	List<ProductWithRelevantInfoRVO> selectProductMinimalList(@Param("prdIds") String[] prdIds, @Param("imgSzClsfCds") String[] imgSzClsfCds);
	
	/**
	 * 상품 이미지 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param prdId 상품ID
	 * @param imgSzClsfCds 이미지사이즈유형코드
	 * @return
	 */
	List<ProductImageDetailRVO> selectProductImageList(@Param("prdId") String prdId, @Param("imgSzClsfCds") String[] imgSzClsfCds);

	/**
	 * 상품 상세설명 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param prdId 상품ID
	 * @param mnlArcCd 기술서항목코드
	 * @return
	 */
	ProductManualDetailRVO selectProductManual(@Param("prdId") String prdId, @Param("mnlArcCd") String mnlArcCd);

	/**
	 * 상품 기술서, 정보고시 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param prdId 상품ID
	 * @param mnlArcCd 기술서항목코드
	 * @return
	 */
	List<ProductManualDetailRVO> selectProductManualList(@Param("prdId") String prdId, @Param("mnlArcCd") String mnlArcCd);

	/**
	 * 검색어 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param prdId 상품ID, prdIds가 있을 경우 무시됨.
	 * @param prdIds 상품ID 목록
	 * @return
	 */
	List<ProductSearchwordDetailRVO> selectProductSearchwordList(@Param("prdId") String prdId, @Param("prdIds") String[] prdIds);

    /**
     * 배송예정일 조회 
     * @author leewo
     * @since 2020. 4. 16.
     * @param prdId, wrkTp
     * @return
     */
    String selectDeliveryDay(@Param("onairDate") String onairDate, @Param("prdId") String prdId, @Param("wrkTp") String wrkTp);
    
    void selectSpFulOrdDlvArrDay(Map<String, Object> paramMap);
	
	/**
	 * 방송스케줄 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 13.
	 * @param prdId 방송대상인 상품ID
	 * @param brdSchdId 방송스케줄 ID
	 * @return
	 */
	List<ProductWithBroadcastScheduleRVO> selectBroadcastScheduleList(@Param("prdId") String prdId, @Param("brdSchdId") String brdSchdId);

	/**
	 * 방송알림 개수 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param cstId 회원ID
	 * @param prdId 상품ID
	 * @return
	 */
	String selectBroadcastNotificationControlSequence(@Param("cstId") String cstId, @Param("prdId") String prdId);

	/**
	 * 찜 개수 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param prdId 상품ID
	 * @param cstId 회원ID
	 * @return
	 */
	int selectWishlistCount(@Param("prdId") String prdId, @Param("cstId") String cstId);
	
	void addGoodsAssessment(GoodsAssessmentSaveSVO svo);

	void modifyGoodsAssessment(GoodsAssessmentModifySVO svo);

	void deleteGoodsAssessmentImage(GoodsAssessmentImageDetailSaveSVO imgSvo);
	
	int findGoodsAssessmentImageNo(GoodsAssessmentModifySVO svo);
	
	List<GoodsAssessmentImageDetailRVO> getGoodsAssessmentImageList(GoodsAssessmentRVO svo);
	
	void saveGoodsAssessmentImageDetail(GoodsAssessmentImageDetailSaveSVO imgSvo);
	
	int removeGoodsAssessmentMaster(GoodsAssessmentSVO svo);
	
	int removeGoodsAssessmentImage(GoodsAssessmentSVO svo);

	/** 원래는 MySQL 이지만 테스트를 위해서 등록 */
	int getGoodsAssessmentListTotalCnt(GoodsAssessmentListSVO svo);
	
	/** 상품평마스터 삭제 */
	int removeGoodsAssessment(GoodsAssessmentRemoveSVO svo);

	/** 상품평가내역 목록 조회 */
	List<ProductEvaluationItemSummaryRVO> getGdasProductEvaluationItemList(ProductEvaluationItemSVO svo);
	
	List<GoodsAssessmentRVO> getGoodsAssessmentList(GoodsAssessmentListSVO svo);

	GoodsAssessmentRVO getGoodsAssessment(GoodsAssessmentSVO svo);

	void increaseInquiryCount(GoodsAssessmentSVO svo);

	ProductEvaluationScoreRVO getProductEvaluationScore(ProductEvaluationScoreSVO svo);
	
	List<ProductEvaluationScoreRVO> getProductEvaluationRatioScoreList(ProductEvaluationScoreSVO svo);

	ProductEvaluationScoreRVO getMaxEvaluationRatioScoreCnt(ProductEvaluationScoreSVO svo);

	void saveProductEvaluationScore(ProductEvaluationScoreSaveSVO prdEvalScrSaveSvo);
	
	void saveProductEvaluationScore2(ProductEvaluationScoreSaveSVO prdEvalScrSaveSvo);
	
	void removeProductEvaluationScore(ProductEvaluationScoreSaveSVO prdEvalScrSaveSvo);
	/** 상품평가내역 등록 */
	void insertProductEvaluationItemInfo(ProductEvaluationItemSVO svo);
	/** 상품평가내역 수정 */
	void updateProductEvaluationItemInfo(ProductEvaluationItemSVO svo);
	/** 상품평가항목점수집계 저장 */
	void saveProductEvaluationItemSummary(ProductEvaluationItemSVO svo);
	/** 유용한 점수 정산 */
	void setProductEvaluationRmdScore(GoodsAssessmentSaveSVO svo);
	
	int getProductInquiryListTotalCnt(ProductInquirySVO svo);

	List<ProductInquiryRVO> getProductInquiryList(ProductInquirySVO svo);

    List<String> getSaleMediaType(String prdId);
    
    /**
     * 함께 본 상품 목록 조회
     * @author goldfish
     * @since 2019. 4. 15.
     * @param svo
     * @return
     */
    List<String> getInquiryPrdRmdList(RecommendproductSVO svo);
    
    /**
     * 함께 구매한 상품 목록 조회
     * @author goldfish
     * @since 2019. 4. 15.
     * @param svo
     * @return
     */
    List<String> getPurchasePrdRmdList(RecommendproductSVO svo);

    // 베스트상품
    int getBestProductTotalCount();
    List<String> getBestProductPrdIds(BestProductSVO svo);
    int getCategoryBestProductTotalCount();
    List<String> getCategoryBestProductPrdIds(BestProductSVO svo);

    /**
     * 상품 오등록신고 데이터 등록
     * 
     * @param svo
     * @return
     * @author removealot
     * @since 2019. 6. 26.
     */
	int insertProductFaultRegistrationReportMaster(ProductFaultregistrationReportSVO svo);

	/**
	 * prdIds에 대응하는 전시상품ID 조회
	 * 
	 * @param prdIds
	 * @return
	 * @author removealot
	 * @since 2019. 7. 16.
	 */
	String[] selectDisplayProductIds(@Param("prdIds") String[] prdIds);
	
	/**
	 * 상품 안전인증정보 조회
	 * 
	 * @author mega
	 * @since 2019. 8. 9.
	 * @param svo
	 * @return
	 */
	ProductSafetyCertificationRVO getProductSafetyInfo(ProductSafetyCertificationSVO svo);
	
	/**
	 * 상품 주문 건수 조회
	 * 
     * @author 
     * @since 2020. 2. 17
     * @param svo
     * @return
     */
    List<ProductSummaryRVO> getOrderCountList(ProductSummarySVO svo);
    
    /**
	 * 상품 주문 건수 조회
	 * 
     * @author 
     * @since 2020. 12. 10
     * @param svo
     * @return
     */
    ProductSummaryRVO getOrderCount(ProductSummarySVO svo);
    
    /**
	 * 팩상품 주문 건수 조회
	 * 
     * @author 
     * @since 2020. 12. 10
     * @param svo
     * @return
     */
    ProductSummaryRVO getPackOrderCount(ProductSummarySVO svo);

    int getGoodsAssessmentCnt(GoodsAssessmentSaveSVO svo);
    
    List<ProductWithRelevantInfoRVO> selectProductStatus(ProductSVO svo);

	boolean addGdasReport(@Valid GoodsAssessmentReportSVO svo);

	boolean removeGdasReport(@Valid GoodsAssessmentReportSVO svo);

	int getGdasReportCnt(@Valid GoodsAssessmentReportSVO svo);

	void addGdasStsChgH(@Valid GoodsAssessmentModifySVO modifySvo);
	
	// 해당 상품평에 대해 고객 차단이 있는지 여부 확인
	int selectGdasCstShtf(GdasCstShtfRequest req);
	// 상품평 고객 차단 등록
	int insertGdasCstShtf(GdasCstShtfRequest req);
	// 상품평 고객 차단 삭제
	int deleteGdasCstShtf(GdasCstShtfRequest req);


	int selectGdaRmdCnt(GdasRmdRequest req);
	GoodsAssessmentRVO selectGdaRmdOrginScr(GdasRmdRequest req);
	int insertGdaRmd(GdasRmdRequest req);
	int deleteGdaRmd(GdasRmdRequest req);
	int updateRmdCunt(GdasRmdRequest req);
	int getGdasIntegratedCunt(@Param("prdId") String prdId);

	List<ProductEvaluationItemMasterRVO>getProductEvaluationItemList(ProductEvaluationItemSVO req);
	List<ProductEvaluationItemDetailRVO>getProductEvaluationItemDetailList(ProductEvaluationItemSVO req);

	List<ProductDetailBannerRVO> getProductDetailBanner(ProductPromotionSVO svo);
	List<ProductDetailNewBannerRVO> getProductDetailNewBanner(ProductDetailNewBannerSVO svo);

	List<ProductDetailNewBannerRVO> getProductBadgeList(ProductDetailNewBannerSVO svo);

	PromotionTargetRVO getPromotionTarget(PromotionTargetSVO svo);
	
	// 설치배송 상품 최대 배송일 조회(상품,업체)
    String checkFulPrdMaxStkoDd3040(StkoDlvArrDateSVO sdVO);

    // 설치배송 상품 최대 배송일 조회(소분류,대분류)
    String checkFulPrdMaxStkoDd1020(StkoDlvArrDateSVO sdVO);
    
    List<ProductCategoryRVO> getProductCategoryInfo(@Param("prdIds") List<String> prdIds);

	ProductRmRVO getRmProductInfo(String prdId, String clsCdId, String cdGrpId, String cdVal);

	boolean isPointUsable(@Param("prdId") String prdId);
}
