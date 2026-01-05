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

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackGoodsAssessmentListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMetaRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMetaSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;

/**
 * 팩상품 API 서비스
 *
 * @author removealot
 * @since 2019. 1. 28.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 1. 28.  removealot  최초 생성
 * </pre>
 */
public interface PackproductService {

	/**
	 * 팩상품인지 확인
	 * 
	 * @author removealot
	 * @since 2019. 2. 7.
	 * @param svo
	 * @return 팩상품이면(팩상품마스터 테이블에 있는 상품아이디이면) true, 아니면 false
	 */
	boolean isPack(PackproductSVO svo);

	ProductMetaRVO getPackproductMetaInfo(ProductMetaSVO metaSvo);

	/**
	 * 팩상품 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 19.
	 * @param pkprdId 팩상품ID
	 * @param clientMediaType 클라이언트 기기 매체
	 * @param now 현재 시각
	 * @param cstId 고객아이디
	 * @param sessionCstClsfCd 세션에서 가져온 회원유형코드. 이 값을 생략하면 일반회원으로 간주함
	 * @param allCoId 제휴사아이디
	 * @return
	 * @throws RestException 
	 */
	PackproductRVO getPackproduct(ClientMediaType clientMediaType, LocalDateTime now, PackproductSVO svo) throws RestException;

	/**
	 * 특정 팩상품의 구성상품정보 목록 조회
	 * 
	 * @param pkprdId
	 * @param excludePrdId
	 * @param sessionCstClsfCd 세션에서 가져온 회원유형코드. 이 값을 생략하면 일반회원으로 간주함
	 * @return
	 * @author removealot
	 * @throws RestException
	 * @since 2019. 4. 4.
	 */
	List<ProductWithRelevantInfoRVO> getProductListByPackproductId(String pkprdId, String excludePrdId,
			ClientMediaType clientMediaType, LocalDateTime now, String sessionCstClsfCd, String cstId) throws RestException;

	/**
	 * 특정 팩상품의 구성상품ID 목록 조회
	 * 
	 * @param pkprdId
	 * @param excludePrdId
	 * @return
	 * @author removealot
	 * @since 2019. 4. 4.
	 */
	List<String> getProductIdListByPackproductId(String pkprdId, String excludePrdId);	
	
	/**
	 * 팩상품에 들어있는 전체상품의 상품평 목록 조회
	 * @author goldfish
	 * @since 2019. 4. 29.
	 * @param svo
	 * @return
	 */
	PagingVO<GoodsAssessmentRVO> getPackGoodsAssessmentList(PackGoodsAssessmentListSVO svo);
	
	/**
	 * 팩상품에 들어있는 전체상품의 상품평 개수 조회
	 * @author goldfish
	 * @since 2019. 4. 29.
	 * @param svo
	 * @return
	 */
	Integer getPackGoodsAssessmentCount(PackGoodsAssessmentListSVO svo);
	
	/**
	 * 팩상품 > 구성상품의 평점 목록 조회
	 * @author goldfish
	 * @since 2019. 5. 2.
	 * @param svo
	 * @return
	 */
	List<ProductEvaluationScoreRVO> getPackprdEvalScr(ProductEvaluationScoreSVO svo);
	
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
	 * 팩상품 > 상품문의 목록 조회
	 * @author goldfish
	 * @since 2019. 4. 29.
	 * @param svo
	 * @return
	 */
	PagingVO<ProductInquiryRVO> getPackproductInquiryList(ProductInquirySVO svo);
	
	/**
	 * 팩상품 > 상품문의 목록 개수 조회
	 * @author goldfish
	 * @since 2019. 4. 29.
	 * @param svo
	 * @return
	 */
	Integer getPackproductInquiryCnt(ProductInquirySVO svo);
}
