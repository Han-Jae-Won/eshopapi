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

import com.kth.nkshop.emtc.domain.dsp.product.PackproductMasterMetaRVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackGoodsAssessmentListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductMasterWithComponentsRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquirySVO;

/**
 * 팩상품 전시 db sql 매퍼
 *
 * @author removealot
 * @since 2019. 2. 7.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 2. 7.   removealot  최초 생성
 * </pre>
 */
@Mapper
@Repository
public interface PackproductDspDbMapper {
	
	/**
	 * 팩상품 마스터 테이블에서 상품아이디 조건으로 개수 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 7.
	 * @param svo
	 * @return
	 */
	int selectPackproductCount(PackproductSVO svo);

	/**
	 * 팩상품 기본정보(=구조) 조회
	 * 
	 * @param pkprdId 팩상품ID
	 * @param expoMmrClsfCd 회원유형구분 (MMR_CLSF_CD)
	 * @param clientMediaType 기기 유형(EC, MC, APP)
	 * @return
	 * @author removealot
	 * @since 2019. 5. 24.
	 */
	PackproductMasterWithComponentsRVO selectPackproduct(@Param("pkprdId")  String pkprdId, @Param("expoMmrClsfCd") String expoMmrClsfCd, @Param("clientMediaType") String clientMediaType, @Param("gradeExpoMmrClsfCd") String gradeExpoMmrClsfCd);

	PackproductMasterMetaRVO selectPackproductMeta(@Param("pkprdId")  String pkprdId);

	String selectCheapestCompoProduct(@Param("pkprdId")  String pkprdId, @Param("expoMmrClsfCd") String expoMmrClsfCd, @Param("clientMediaType") String clientMediaType);

	/**
	 * 특정 팩상품의 구성상품ID 목록 조회
	 * 
	 * @param pkprdId
	 * @param excludePrdId
	 * @return
	 * @author removealot
	 * @since 2019. 4. 4.
	 */
	List<String> selectProductIdListByPackproductId(@Param("pkprdId") String pkprdId, @Param("excludePrdId") String excludePrdId);
	
	/**
	 * 팩상품에 들어있는 전체상품의 상품평 목록 조회
	 * @author goldfish
	 * @since 2019. 4. 29.
	 * @param svo
	 * @return
	 */
	int getPackGoodsAssessmentListTotalCnt(PackGoodsAssessmentListSVO svo);
	
	/**
	 * 팩상품에 들어있는 전체상품의 상품평 개수 조회
	 * @author goldfish
	 * @since 2019. 4. 29.
	 * @param svo
	 * @return
	 */
	List<GoodsAssessmentRVO> getPackGoodsAssessmentList(PackGoodsAssessmentListSVO svo);
	
	/**
	 * 팩상품 > 구성상품의 평점 목록 조회
	 * @author goldfish
	 * @since 2019. 5. 2.
	 * @param svo
	 * @return
	 */
	List<ProductEvaluationScoreRVO> selectPackprdEvalScr(ProductEvaluationScoreSVO svo);
	
	/**
	 * 팩상품 전체 구성상품의 평점별 평점율 목록 조회
	 * @author YSA
	 * @since 2022. 8. 2.
	 * @param svo
	 * @return
	 */
	List<GoodsAssessmentRVO> getPackEvaluationRatioScoreList(PackGoodsAssessmentListSVO svo);
	
	/**
	 * 팩상품 전체 구성상품의 최대 평점율의 평점 개수 조회
	 * @author YSA
	 * @since 2022. 8. 2.
	 * @param svo
	 * @return
	 */
	GoodsAssessmentRVO getMaxPackEvaluationScoreCnt(PackGoodsAssessmentListSVO svo);
	
	/**
	 * 팩상품상세 메인 탭 > 상품문의 개수
	 * @author goldfish
	 * @since 2019. 5. 3.
	 * @param svo
	 * @return
	 */
	int selectPackproductInquiryCnt(ProductInquirySVO svo);
	
	/**
	 * 팩상품문의 목록 조회
	 * @author goldfish
	 * @since 2019. 5. 3.
	 * @param svo
	 * @return
	 */
	List<ProductInquiryRVO> selectPackproductInquiryList(ProductInquirySVO svo);
}
