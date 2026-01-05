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

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.dsp.product.BestProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentImageDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentModifySVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductImageDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductManualDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSafetyCertificationRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSafetyCertificationSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSearchwordDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithBroadcastScheduleRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.product.RecommendproductSVO;

/**
 * Product 전시 db 매퍼
 *
 * @author removealot
 * @since 2019. 5. 24.
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 5. 24.   removealot  최초 생성
 * </pre>
 */
@Mapper
@Repository
public interface ProductDspDbMapper {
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
	ProductWithRelevantInfoRVO selectProduct(
			@Param("prdId") String prdId, 
			@Param("ordMdaTpCd") String ordMdaTpCd, 
			@Param("slMdaTpCd") String slMdaTpCd,
			@Param("imgSzClsfCds") String[] imgSzClsfCds, 
			@Param("untPrdIds") String[] untPrdIds,
			@Param("previewYN") String previewYN,
			@Param("packPrdYN") String packPrdYN);
	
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
	List<ProductWithRelevantInfoRVO> selectProductMinimalList(@Param("prdIds") String[] prdIds, @Param("imgSzClsfCds") String[] imgSzClsfCds, @Param("orderBy") String orderBy);
	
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
	
	/**
     * 작성한 상품평 전체수 조회
     * 
     * @author sehun
     * @since 2019. 5. 27.
     * @param GoodsAssessmentListSVO
     * @return
     */
	int getGoodsAssessmentListTotalCnt(GoodsAssessmentListSVO svo);
	
	/**
     * 작성한 상품평 전체수 조회
     * 
     * @author sehun
     * @since 2019. 5. 27.
     * @param GoodsAssessmentListSVO
     * @return
     */
	List<GoodsAssessmentRVO> getGoodsAssessmentList(GoodsAssessmentListSVO svo);
	
	/**
	 * 상품평 한 건 조회
	 * 
	 * @param svo
	 * @return
	 * @author removealot
	 * @since 2019. 6. 24.
	 */
	GoodsAssessmentRVO getGoodsAssessment(GoodsAssessmentSVO svo);
	
	/**
	 * 상품평 평균 평점 조회
	 * 
	 * @param svo
	 * @return
	 * @author removealot
	 * @since 2019. 6. 24.
	 */
	ProductEvaluationScoreRVO getProductEvaluationScore(ProductEvaluationScoreSVO svo);
	
    List<String> getSaleMediaType(String prdId);
	
	/**
     * 상품평 이미지 업로드 파일 최신번호 조회
     * 
     * @param svo
     * @return
     * @author removealot
     * @since 2019. 6. 24.
     */
	int findGoodsAssessmentImageNo(GoodsAssessmentModifySVO svo);
	
	List<GoodsAssessmentImageDetailRVO> getGoodsAssessmentImageList(GoodsAssessmentRVO svo);
	
	List<GoodsAssessmentRVO> selectGfProductList(GoodsAssessmentRVO svo);
	/**
     * 상품문의 개수조회
     * 
     * @param svo
     * @return
     * @author sehun
     * @since 2019. 8. 12.
     */
	int getProductInquiryListTotalCnt(ProductInquirySVO svo);

	/**
     * 상품문의 목록조회
     * 
     * @param svo
     * @return
     * @author sehun
     * @since 2019. 8. 12.
     */
    List<ProductInquiryRVO> getProductInquiryList(ProductInquirySVO svo);
	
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
     * prdId에 대응하는 전시상품ID 조회
     * 
     * @param prdId
     * @return
     * @author removealot
     * @since 2019. 7. 16.
     */
    String selectDisplayProductId(@Param("prdId") String prdId);
    
    /**
     * prdId에 대응하는 전시상품ID 조회 및 상태정보 조회
     * DP_PRD_ID : 전시상품ID
     * SL_STS_CD : 상태코드 00 진행, 11 판매중단, 19 폐기/판매종료, 99 판매 준비중
     * SL_BGN_DTM : 판매 시작 일자
     * SL_CL_DTM : 판매 종료 일자
     * 
     * @param prdId
     * @return
     * @author 
     * @since 2020. 6. 22.
     */    
    ProductMasterRVO selectDisplayProductIdInfo(@Param("prdId") String prdId);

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
	List<ProductSafetyCertificationRVO> getProductSafetyInfo(ProductSafetyCertificationSVO svo);
	
	/**
     * 비대면 상품 목록 조회
     */
    List<ProductWithRelevantInfoRVO> getNftfProductList(
            @Param("prdId") String prdId, 
            @Param("ordMdaTpCd") String ordMdaTpCd, 
            @Param("slMdaTpCd") String slMdaTpCd,
            @Param("imgSzClsfCds") String[] imgSzClsfCds);
    
    /**
     * 비대면 상품 ID 조회
     */
    List<String> getNftfProductIdList(@Param("prdId") String prdId);
    
    /**
     * 편성비대면 상품 ID 조회
     */
    List<String> getSchdNftfProductIdList(@Param("prdId") String prdId);
    
    /**
     * 함께 방송하는 상품 방송스케줄 조회
     * 
     * @author removealot
     * @since 2019. 2. 13.
     * @param prdId 방송대상인 상품ID
     * @param brdSchdId 방송스케줄 ID
     * @return
     */
    List<ProductWithBroadcastScheduleRVO> selectNtftBroadcastScheduleList(@Param("prdId") String prdId);
	
	List<String> getNftfBrdProductIdList(@Param("brdSchdId") String brdSchdId);
	
	List<String> getBrdSchIdByNftfProductIdList(@Param("brdSchdId") String brdSchdId);
}
