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

package com.kth.nkshop.emtc.dsp.api.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.dsp.gdas.GdasCstShtfRequest;
import com.kth.nkshop.emtc.domain.dsp.gdas.GdasRmdRequest;
import com.kth.nkshop.emtc.domain.dsp.product.*;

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
public interface ProductService {
	/**
	 * prdId에 대응하는 전시상품ID 조회
	 * 
	 * @param prdId
	 * @return
	 * @author removealot
	 * @since 2019. 7. 16.
	 */
	String getDisplayProductId(String prdId);
	
	/**
     * prdId에 대응하는 전시상품ID 조회 및 상태정보 조회
     * DP_PRD_ID : 전시상품ID
     * SL_STS_CD : 상태코드 00 진행, 11 판매중단, 19 폐기/판매종료, 99 판매 준비중
     * SL_BGN_DTM : 판매 시작 일자
     * SL_CL_DTM : 판매 종료 일자
	 * 
	 * @param prdId
	 * @return
	 * @since 2022. 6. 22.
	 */
	ProductMasterRVO getDisplayProductIdInfo(String prdId);
	
	/**
	 * prdIds에 대응하는 전시상품ID 조회
	 * 
	 * @param prdIds
	 * @return
	 * @author removealot
	 * @since 2019. 7. 16.
	 */
	String[] getDisplayProductIds(String[] prdIds);
	
	/**
	 * 상품마스터 테이블만 조회<br>
	 * 상품ID외에 어떤 조건도 없음.
	 * 
	 * @author removealot
	 * @since 2019. 3. 14.
	 * @param prdId 상품ID
	 * @return
	 */
	ProductMasterRVO getProductMaster(String prdId);

	/**
	 * 상품 조회<br>
	 * 
	 * @author removealot
	 * @since 2019. 2. 13.
	 * @param prdId 상품ID
	 * @param untPrdIds 속성상품ID 목록. 팩상품 구성상품일 때 필요
	 * @param clientMediaType 클라이언트 기기 매체
	 * @param now 현재 시각
	 * @param cstId 고객ID
	 * @param sessionCstClsfCd 세션에서 가져온 회원유형코드. 이 값을 생략하면 일반회원으로 간주함
	 * @param productQueryType 상품 조회 유형
	 * @param allCoId 제휴사아이디
	 * @return
	 * @throws RestException
	 */
	ProductWithRelevantInfoRVO getProduct(String prdId, String[] untPrdIds, ClientMediaType clientMediaType,
			LocalDateTime now, ProductQueryType productQueryType, ProductSVO svo)
			throws RestException;

	ProductMetaRVO getProductMeta(ProductMetaSVO svo);
	
	/**
	 * 상품 최소정보 목록 조회<br>
	 * 조회 항목: 상품마스터, 상품명, 가격, 옵션+재고, 이미지, 판매상태, 프로모션
	 * 
	 * @param prdIdList
	 * @param clientMediaType
	 * @param imageSelectionType
	 * @param now
	 * @param sessionCstClsfCd
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 17.
	 */
	List<ProductWithRelevantInfoRVO> getProductMinimalList(List<String> prdIdList, ClientMediaType clientMediaType,
			ImageSelectionType imageSelectionType, LocalDateTime now, String sessionCstClsfCd, String cstId) throws RestException;

	/**
	 * 상품 최소정보 목록 조회<br>
	 * 조회 항목: 상품마스터, 상품명, 가격, 옵션+재고, 이미지, 판매상태, 프로모션
	 * 
	 * @author removealot
	 * @param prdIdList 상품ID 목록
	 * @param clientMediaType 클라이언트 기기 매체
	 * @param imageSelectionType 이미지 선택 유형
	 * @param now 현재 시각
	 * @param sessionCstClsfCd 세션에서 가져온 회원유형코드. 이 값을 생략하면 일반회원으로 간주함
	 * @param cstId 세션에서 가져온 회원아이디
	 * @since 2019. 2. 19.
	 * @return
	 * @throws RestException
	 */
	List<ProductWithRelevantInfoRVO> getProductMinimalList(String[] prdIdList, ClientMediaType clientMediaType,
			ImageSelectionType imageSelectionType, LocalDateTime now, String sessionCstClsfCd, String cstId) throws RestException;

	/**
	 * 상품 이미지 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 18.
	 * @param prdId
	 * @param clientMediaType 클라이언트 기기 매체
	 * @param imageSelectionType 이미지 선택 유형
	 * @return
	 */
	List<ProductImageDetailRVO> getProductImageList(String prdId, ClientMediaType clientMediaType,
			ImageSelectionType imageSelectionType);

	/**
	 * 방송 관련 정보 설정
	 * 
	 * @author removealot
	 * @param rvo
	 * @param clientMediaType
	 * @param now
	 * @param sessionCstClsfCd 세션에서 가져온 회원유형코드. 이 값을 생략하면 일반회원으로 간주함
	 * @return
	 * @throws RestException
	 * @since 2019. 2. 13.
	 */
	void loadBroadcastSchedule(ProductWithRelevantInfoRVO rvo, ClientMediaType clientMediaType, LocalDateTime now,
			String sessionCstClsfCd, String cstId) throws RestException;

	/**
	 * 상품 기술서 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 1. 11.
	 * @param svo
	 * @return
	 */
	List<ProductManualDetailRVO> getProductManualList(String prdId, ClientMediaType clientMediaType);

	/**
	 * 상품 상세설명 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 18.
	 * @param prdId
	 * @param clientMediaType
	 * @return
	 */
	ProductManualDetailRVO getProductManual(String prdId, ClientMediaType clientMediaType);

	/**
	 * 상품 검색어 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param prdId 상품ID
	 * @param prdIds 상품ID 목록. 있으면 prdId는 무시됨.
	 * @return
	 */
	List<ProductSearchwordDetailRVO> getProductSearchwordList(String prdId, String[] prdIds);

	/**
	 * 찜 등록 상태 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param prdId 상품ID
	 * @param cstId 로그인 회원ID
	 * @return 찜 등록된 상품이면 true
	 */
	boolean isResisteredWishlist(String prdId, String cstId);

	/**
	 * 상품 옵션 조회 후 rvo에 할당
	 * 
	 * @author removealot
	 * @return TODO
	 * @since 2019. 3. 14.
	 * @param prdId
	 * @param untPrdIds
	 * @return
	 */
	List<UnitProductWithStockRVO> getUnitList(String prdId, String[] untPrdIds);

	/**
	 * 프로모션 조회 후 rvo에 할당
	 * 
	 * @author removealot
	 * @since 2019. 3. 14.
	 * @param rvo
	 * @param clientMediaType
	 * @param packComponent
	 * @param pricesOnly true면 가격정보만 설정함.
	 * @param sessionCstClsfCd 세션에서 가져온 회원유형코드. 이 값을 생략하면 일반회원으로 간주함
	 * @param allCoId 제휴사아이디
	 * @throws RestException
	 */
	void loadPromotion(SuperProduct rvo, ClientMediaType clientMediaType, ProductQueryType productQueryType, boolean pricesOnly,
			String sessionCstClsfCd, String cstId) throws RestException;

	void loadPromotion(SuperProduct rvo, ClientMediaType clientMediaType, ProductQueryType productQueryType, boolean pricesOnly,
			String sessionCstClsfCd, String cstId, String allCoId, String ordMdaTpCd, String slMdaTpCd, String deviceType, String mdaCd, String cstGdTpCd, String payboocYn, String serviceChannel, String appKind) throws RestException;
	
	/**
	 * 상품평
	 */
	PagingVO<GoodsAssessmentRVO> getGoodsAssessmentList(GoodsAssessmentListSVO svo);

	GoodsAssessmentRVO getGoodsAssessment(GoodsAssessmentSVO svo);

	ProductEvaluationScoreRVO getProductEvaluationScore(ProductEvaluationScoreSVO svo);
	
	List<ProductEvaluationScoreRVO> getProductEvaluationRatioScoreList(ProductEvaluationScoreSVO svo);
	
	ProductEvaluationScoreRVO getMaxEvaluationRatioScoreCnt(ProductEvaluationScoreSVO svo);

	boolean saveGoodsAssessment(GoodsAssessmentSaveSVO svo);

	boolean modifyGoodsAssessment(GoodsAssessmentModifySVO svo);

	Integer getGoodsAssessmentCount(GoodsAssessmentListSVO svo);

	boolean removeGoodsAssessment(GoodsAssessmentRemoveSVO svo);

	/**
	 * 상품문의
	 */
	PagingVO<ProductInquiryRVO> getProductInquiryList(ProductInquirySVO svo);

	int getProductInquiryCnt(ProductInquirySVO svo);

	String getApplySaleMediaType(String prdId, String slMdaTpCd);

	/**
	 * 요약테이블조회
	 */
	List<ProductSummaryRVO> getProductSummaryList(ProductSummarySVO productSvo);

    /**
     * 상품평 정보 포함한 상품 요약 정보 목록 조회
     */
    List<ProductSummaryRVO> getProductSummaryListByPrdIds(ProductSummarySVO productSvo);
    
    /**
     * 요약테이블조회
     */
    List<ProductSummaryRVO> getProductSummaryInfoList(ProductSummarySVO productSvo);

	/**
	 * 추천상품 Top12 조회
	 * 
	 * @return
	 */
	List<ProductSummaryRVO> getRecommendProductList();

	/**
	 * 방송알림 sequence 세팅
	 * 
	 * @param cstId
	 * @param product
	 */
	void adjustBroadcastNotificationContorllerSequence(String cstId, ProductWithRelevantInfoRVO product);

	/**
	 * 베스트100 상품조회
	 * 
	 * @return
	 */
	PagingVO<ProductWithRelevantInfoRVO> getBestProductList(BestProductSVO svo) throws RestException;

	/**
     * @param svo
     * @return
     * @throws RestException
     */
    PagingVO<ProductSummaryRVO> getBestProductSummaryList(BestProductSVO svo) throws RestException;

	/**
     * @param svo
     * @return
     * @throws RestException
     */
    PagingVO<ProductSummaryRVO> getBestProductSummaryListForSix(CategoryWithProductSVO svo) throws RestException;
	
	/**
	 * 함께 본 상품 목록 조회
	 * 
	 * @author goldfish
	 * @since 2019. 4. 15.
	 * @param svo
	 * @return
	 */
	List<ProductWithRelevantInfoRVO> getInquiryPrdRmdList(RecommendproductSVO svo) throws RestException;

	/**
	 * 함께 구매한 상품 목록 조회
	 * 
	 * @author goldfish
	 * @since 2019. 4. 15.
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	List<ProductWithRelevantInfoRVO> getPurchasePrdRmdList(RecommendproductSVO svo) throws RestException;
	
	/**
     * 요약테이블 상품 조회(중소카테고리)
     * @author goldfish
     * @since 2019. 6. 14.
     * @param svo
     * @return
     */
	List<ProductSummaryRVO> getCategoryProductSummaryList(CategoryWithProductSVO svo);
	
	/**
     * 요약테이블 상품 조회(상품구좌)
     * @author goldfish
     * @since 2019. 6. 14.
     * @param svo
     * @return
     */
	List<ProductSummaryRVO> getCornerItemProductSummaryList(CornerItemWithProductSVO svo);
	
	
	/**
     * 요약테이블 상품 조회(타임딜)
     * @author KJK
     * @since 2021. 3. 8.
     * @param svo
     * @return
     */
	List<ProductSummaryRVO> getTimeDealProductSummaryList(TimeDealWithProductSVO svo);
	
	/**
     * 요약테이블 상품 조회(가격대 베스트 선물하기)
     * @author KJK
     * @since 2021. 3. 8.
     * @param svo
     * @return
     */
	List<ProductSummaryRVO> getPriceBestForGiftProductSummaryList(PriceBestForGiftWithProductSVO svo);
	
	/**
     * 요약테이블 상품 조회(기획전연결상품)
     * @author goldfish
     * @since 2019. 6. 14.
     * @param svo
     * @return
     */
	List<ProductSummaryRVO> getSpecialplanProductSummaryList(SpecialplanWithProductSVO svo);

	/**
	 * 상품 오등록신고 데이터 생성
	 * 
	 * @param svo
	 * @return
	 * @author removealot
	 * @since 2019. 6. 26.
	 */
	boolean addFaultRegistrationReport(ProductFaultregistrationReportSVO svo);
	
	/**
	 * 상품 안전인증정보 조회
	 * 
	 * @author mega
	 * @since 2019. 8. 9.
	 * @param prdId
	 * @param clientMediaType
	 * @return
	 */
	List<ProductSafetyCertificationRVO> getProductSafetyInfo(ProductSafetyCertificationSVO svo);
	
	/**
     * 상품 주문건수 조회
     * @author 
     * @since 2020. 2. 17.
     * @param svo
     * @return
     */
    List<ProductSummaryRVO> getOrderCountList(ProductSummarySVO svo);
    
    /**
     * 상품 주문건수 조회
     * @author 
     * @since 2020. 12. 10.
     * @param svo
     * @return
     */
    ProductSummaryRVO getOrderCount(ProductSummarySVO svo);
    
    /**
     * 팩상품 주문건수 조회
     * @author 
     * @since 2020. 12. 10.
     * @param svo
     * @return
     */
    ProductSummaryRVO getPackOrderCount(ProductSummarySVO svo);

    /**
     * 상품평 중복건수 조회
     * @author Administrator
     * @since 2020. 5. 21.
     * @param svo
     * @return
     */
    int getGoodsAssessmentCnt(GoodsAssessmentSaveSVO svo);
    
    /**
     * 비대면 상품 목록 조회
     * 
     * @param svo
     * @return
     * @throws RestException
     */
    List<ProductSummaryRVO> getNftfProductList(String prdId, String[] untPrdIds, ClientMediaType clientMediaType,
            LocalDateTime now, ProductQueryType productQueryType, NftfProductListSVO svo)
            throws RestException;
    
    /**
     * KSHOPSR-2205 선물하기 - 상품의 판매상태 조회
     * 
     * @param 
     * @return 
     * @exception
     */
    List<ProductWithRelevantInfoRVO> getPresentPrdStatus(ProductSVO svo, LocalDateTime now) throws RestException;
    
    /**
	 * 하위상품 상품 옵션 조회 후 rvo에 할당
	 * 
	 * @author removealot
	 * @return TODO
	 * @since 2019. 3. 14.
	 * @param prdId
	 * @param untPrdIds
	 * @return
	 */
	List<UnitProductWithStockRVO> getUnitListWithPrdId(String prdId, String[] untPrdIds);

    /**
     * 상품평 신고 등록
     * 
     * @param 
     * @return 
     * @exception
     */
	boolean addGdasReport(@Valid GoodsAssessmentReportSVO svo);

    /**
     * 상품평 신고 삭제
     * 
     * @param 
     * @return 
     * @exception
     */
	boolean removeGdasReport(@Valid GoodsAssessmentReportSVO svo);
	
	boolean addGdasCstShtf(GdasCstShtfRequest req);
	boolean removeGdasCstShtf(GdasCstShtfRequest req);


	boolean addGdasRmd(GdasRmdRequest req);
	boolean removeGdasRmd(GdasRmdRequest req);

	List<ProductEvaluationItemMasterRVO> getProductEvaluationItemList(ProductEvaluationItemSVO req);

	int getGdasIntegratedCunt(String prdId);

	/**
	 * 요약테이블조회
	 */
	List<ProductSummaryRVO> getProductSummaryListUseLimit(ProductSummarySVO productSvo, String dspCnt);
	
	List<ProductCategoryRVO> getProductCategoryInfo(ProductSummarySVO productSvo);
	
	List<ProductSummaryRVO> getRecommendProductSummaryList(ProductSummarySVO productSvo);
	
	List<ProductSummaryByRecommendCateRVO> getRecommendCateProductSummaryList(ProductSummarySVO productSvo);
	
	/**
     * 요약테이블 상품 조회(리뷰기획전 추천상품 연결상품)
     * @author 
     * @since 2025.02.06.
     * @param svo
     * @return
     */
	List<ProductSummaryRVO> getRvwSpecialplanProductSummaryList(RvwSpecialplanCtntWithProductSVO svo);

    ProductRmRVO getRmProductInfo(String prdId);
	
	List<ProductSummaryRVO> getBuzzniRecommendProductSummaryList(ProductSummarySVO productSvo);

	 Map<String, ProductDetailNewBannerRVO> getProductListBadge(ProductListBadgeSVO productListBadgeSVO);

}
