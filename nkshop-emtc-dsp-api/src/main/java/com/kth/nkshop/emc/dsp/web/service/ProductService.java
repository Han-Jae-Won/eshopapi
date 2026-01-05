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

package com.kth.nkshop.emc.dsp.web.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerWithProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryDeleteSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySaveSVO;
import com.kth.nkshop.emtc.domain.dsp.gdas.GdasCstShtfRequest;
import com.kth.nkshop.emtc.domain.dsp.gdas.GdasRmdRequest;
import com.kth.nkshop.emtc.domain.dsp.product.*;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoSVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderLimitProductRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderLimitProductSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationRVO;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationSVO;

import javax.servlet.http.HttpServletRequest;

/**
 * [class 설명]
 *
 * @author JoHyunChul
 * @since 2018. 12. 14.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 14.    JoHyunChul        최초작성
 *      </pre>
 */

public interface ProductService {
	/**
	 * 상품 조회
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @throws JsonProcessingException
	 * @author removealot
	 * @since 2019. 3. 22.
	 */
	RestResponse<ProductWithRelevantInfoRVO> getProductInfo(ProductSVO svo) throws RestException;

	ProductMetaRVO getProductMetaInfo(ProductMetaSVO metaSVO) throws RestException;

	/**
	 * 상품 조회 List
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @throws JsonProcessingException
	 * @author removealot
	 * @since 2019. 3. 22.
	 */
	RestResponse<List<ProductWithRelevantInfoRVO>> getProductList(ProductSVO svo) throws RestException;
	
	/**
	 * 팩상품 조회
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 29.
	 */
	RestResponse<PackproductRVO> getPackproduct(PackproductSVO svo) throws RestException;
	
	/**
	 * 검색어 목록 조회
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 3. 22.
	 */
	RestResponse<List<ProductSearchwordDetailRVO>> getProductSearchwordList(SearchwordSVO svo) throws RestException;
	
	/**
	 * 상품 배송비 정책 조회
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 3. 26.
	 */
	RestResponse<DeliveryFeeInfoRVO> getDeliveryFeeInfo(DeliveryFeeInfoSVO svo) throws RestException;

	/**
	 * 상품 배송비 정책 조회(리스트)
	 *
	 * @param prdIds
	 * @return
	 * @throws RestException
	 * @author
	 * @since 2025. 6. 9
	 */
	RestResponse<List<DeliveryFeeInfoRVO>> getDeliveryFeeInfoList(List<String> prdIds) throws RestException;
	
	/**
	 * 회원정보 조회
	 * 
	 * @param svo
	 * @return
	 * @author removealot
	 * @throws RestException 
	 * @since 2019. 4. 9.
	 */
	RestResponse<CustomerRVO> searchCustomer(CustomerSVO svo) throws RestException;
	
	/**
	 * 찜 상품 여부 조회 
	 * 
	 * @author removealot
	 * @since 2019. 3. 21.
	 * @param svo
	 * @return
	 * @throws RestException 
	 */
	RestResponse<Boolean> getWishResistered(WishSVO svo) throws RestException;
	
	/**
	 * 찜 상품 등록
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 3. 22.
	 */
	RestResponse<?> addWishProduct(WishProductSaveSVO svo) throws Exception;
	
	/**
	 * 찜 상품 삭제
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 3. 22.
	 */
	RestResponse<?> removeWishProduct(WishProductRemoveSVO svo) throws RestException;

    /**
     * 팩 구성상품 정보 조회
     * 
     * @param svo
     * @return
     * @author removealot
     * @throws RestException 
     * @since 2019. 4. 4.
     */
	RestResponse<List<ProductWithRelevantInfoRVO>> getProductListByPackproductId(PackcomponentProductListSVO svo) throws RestException;

	/**
	 * 상품목록 : 최소정보 조회
	 * @author goldfish
	 * @since 2019. 4. 26.
	 * @param svo
	 * @return
	 * @throws RestException 
	 */
	RestResponse<List<ProductWithRelevantInfoRVO>> getProductMinimalList(ProductMinimalListSVO svo) throws RestException;
    
	/**
     * @return
	 * @throws RestException 
     */
    RestResponse<List<ProductInfoResponse>> getRecommendProduct() throws RestException;
    
    /**
     * 상품평점 조회
     * @author goldfish
     * @since 2019. 4. 8.
     * @param prdId
     * @return
     * @throws RestException 
     */
    RestResponse<ProductEvaluationScoreRVO> getProductEvaluationScore(ProductEvaluationScoreSVO svo) throws RestException;
    
    /**
     * 상품평 평점율 목록 조회
     * @author YSA
     * @since 2022. 8. 2.
     * @param prdId
     * @return
     * @throws RestException 
     */
    RestResponse<List<ProductEvaluationScoreRVO>> getProductEvaluationRatioScoreList(ProductEvaluationScoreSVO svo) throws RestException;
    
    /**
     * 상품평 최대 평점율의 평점 개수 조회
     * @author YSA
     * @since 2022. 8. 2.
     * @param prdId
     * @return
     * @throws RestException 
     */
    RestResponse<ProductEvaluationScoreRVO> getMaxEvaluationRatioScoreCnt(ProductEvaluationScoreSVO svo) throws RestException;
    
    /**
     * 팩상품 > 구성상품의 평점 목록 조회
     * @author goldfish
     * @since 2019. 5. 2.
     * @param svo
     * @return
     * @throws RestException 
     */
    RestResponse<List<ProductEvaluationScoreRVO>> getPackEvaluationScore(ProductEvaluationScoreSVO svo) throws RestException;
    
    /**
     * 팩상품에 들어있는 전체상품의 상품평 목록 조회
     * @author goldfish
     * @since 2019. 4. 29.
     * @param svo
     * @return
     * @throws RestException 
     */
    RestResponse<PagingVO<GoodsAssessmentRVO>> getPackProductReviewList(PackGoodsAssessmentListSVO svo) throws RestException;
    
    /**
     * 팩상품에 들어있는 전체상품의 상품평 개수 조회
     * @author goldfish
     * @since 2019. 4. 29.
     * @param svo
     * @return
     * @throws RestException 
     */
    RestResponse<Integer> getPackGdasCount(PackGoodsAssessmentListSVO svo) throws RestException;
    
    /**
     * 팩상품에 들어있는 전체상품의 
     * 상품평 평점율 목록 조회
     * @author YSA
     * @since 2022. 8. 2.
     * @param svo
     * @return
     * @throws RestException 
     */
    RestResponse<List<GoodsAssessmentRVO>> getPackEvaluationRatioScoreList(PackGoodsAssessmentListSVO svo) throws RestException;

	List<GoodsAssessmentRVO> getB2CPackEvaluationRatioScoreList(PackGoodsAssessmentListSVO svo);

    /**
     * 팩상품에 들어있는 전체상품의 
     * 상품평 팩상품 전체 구성상품의 최대 평점율의 평점 개수 조회
     * @author YSA
     * @since 2022. 8. 2.
     * @param svo
     * @return
     * @throws RestException 
     */
    RestResponse<GoodsAssessmentRVO> getMaxPackEvaluationScoreCnt(PackGoodsAssessmentListSVO svo) throws RestException;

	GoodsAssessmentRVO getB2CMaxPackEvaluationScoreCnt(PackGoodsAssessmentListSVO svo);

    /**
     * 상품평 목록 조회
     * @author goldfish
     * @since 2019. 4. 4.
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<PagingVO<GoodsAssessmentRVO>> getProductReviewList(GoodsAssessmentListSVO svo) throws RestException;
    
    /**
     * 상품평 개수 조회
     * @author goldfish
     * @since 2019. 4. 23.
     * @param svo
     * @return
     * @throws RestException 
     */
    RestResponse<Integer> getGdasCount(GoodsAssessmentListSVO svo) throws RestException;
    
    /**
     * 상품평 수정
     * @author goldfish
     * @since 2019. 4. 10.
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<?> modifyGdas(GoodsAssessmentModifySVO svo) throws RestException;
    
    /**
     * 상품평 삭제
     * 
     * @param svo
     * @return
     * @author removealot
     * @throws RestException 
     * @since 2019. 6. 25.
     */
    RestResponse<?> removeGdas(GoodsAssessmentRemoveSVO svo) throws RestException;
    
    /**
     * 상품상세 메인 탭 > 상품문의 개수
     * @author goldfish
     * @since 2019. 4. 11.
     * @param prdId
     * @return
     * @throws RestException 
     */
    RestResponse<Integer> getPrdInqyCnt(ProductInquirySVO svo) throws RestException;
    
    /**
     * 상품문의 목록 조회
     * @author goldfish
     * @since 2019. 4. 11.
     * @param svo
     * @return
     * @throws RestException 
     */
    RestResponse<PagingVO<ProductInquiryRVO>> getPrdInqy(ProductInquirySVO svo) throws RestException;
    
    /**
     * 상품문의 저장
     * @author goldfish
     * @since 2019. 4. 11.
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<?> addPersonalInquiry(PersonalInquirySaveSVO svo) throws RestException;
    
    /**
     * 상품문의 삭제
     * @author goldfish
     * @since 2019. 4. 12.
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<?> removePersonalInquiry(PersonalInquiryDeleteSVO svo) throws RestException;
    
    /**
     * 팩상품상세 메인 탭 > 상품문의 개수
     * @author goldfish
     * @since 2019. 4. 11.
     * @param prdId
     * @return
     * @throws RestException 
     */
    RestResponse<Integer> getPackprdInqyCnt(ProductInquirySVO svo) throws RestException;
    
    /**
     * 팩상품문의 목록 조회
     * @author goldfish
     * @since 2019. 4. 11.
     * @param svo
     * @return
     * @throws RestException 
     */
    RestResponse<PagingVO<ProductInquiryRVO>> getPackprdInqy(ProductInquirySVO svo) throws RestException;
    
    /**
     * 다른 고객이 함께 본 상품
     * @author goldfish
     * @since 2019. 4. 15.
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<List<ProductWithRelevantInfoRVO>> getInquiryPrdRmdList(RecommendproductSVO svo) throws RestException;
    
    /**
     * 다른 고객이 함께 구매한 상품
     * @author goldfish
     * @since 2019. 4. 15.
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<List<ProductWithRelevantInfoRVO>> getPurchasePrdRmdList(RecommendproductSVO svo) throws RestException;

    /**
     * 베스트 상품 조회
     * @param productSvo
     * @return
     */
    RestResponse<PagingVO<ProductWithRelevantInfoRVO>> getBestProduct(BestProductSVO productSvo);
    
    RestResponse<PagingVO<ProductSummaryRVO>> getBestProductSummary(BestProductSVO productSvo);
    
    /**
     * 최근본 상품 추가
     * @param recentProductSVO
     * @return
     * @throws RestException
     */
    boolean addRecentProduct(RecentProductSVO recentProductSVO) throws RestException;
    
    
    /**
     * 최근본 상품 조회
     * @param cstId
     * @return
     * @throws RestException
     */
    List<String> getRecentProduct(String device) throws RestException;
    
    /**
     * 상품 코드 목록으로 상품평 정보 포함한 가격 요약 정보 조회
     * @param svo
     * @return
     * @throws RestException
     */
    List<ProductSummaryRVO> getGdasScoreList(ProductSummarySVO svo) throws RestException;
    
    /**
     * 최근본상품 삭제
     * @param cstId
     * @param prdId
     * @return
     * @throws RestException
     */
    boolean deleteRecentProduct(String cstId, String prdId) throws RestException;

    /**
     * @param productSvo
     * @return
     */
    RestResponse<ProductSummaryRVO> getProductSummaryInfo(ProductSummarySVO productSvo);

    /**
     * 상품 공유 SMS 보내기
     * 
     * @param url
     * @param message
     * @param receiver
     * @param sender
     * @return
     * @throws RestException
     * @author removealot
     * @since 2019. 5. 28.
     */
	String sendSms(String url, String message, String receiver, String sender) throws RestException;

	/**
	 * SMS 메시지 만들기
	 * 
	 * @param originalUrl
	 * @param originalMessage
	 * @return
	 * @author removealot
	 * @since 2019. 5. 29.
	 */
	String generateSmsShareMessage(String originalUrl, String originalMessage);

	RestResponse<Boolean> addFaultRegistrationReport(ProductFaultregistrationReportSVO svo) throws RestException;
	
	/**
	 * 주문제한수량 체크
	 * 
	 * @author mega
	 * @since 2019. 8. 7.
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	public OrderLimitProductRVO getOrderLimitProduct(OrderLimitProductSVO svo) throws RestException;
	
	/**
	 * 팩상품 여부 조회
	 * 
	 * @author mega
	 * @since 2019. 8. 16.
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	RestResponse<Boolean> isPack(PackproductSVO svo) throws RestException;
	
	/**
	 * 전시 상품정보 조회
	 * 
	 * @author mega
	 * @since 2019. 9. 16.
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	public RestResponse<List<ProductSummaryRVO>> getDisplayProductInfo(CornerItemWithProductSVO svo) throws RestException;
	
	/**
     * 상품 주문 건수 조회
     *
     * @author 
     * @since 2020. 2. 17.
     * @param rvo
     * @return
     * @throws RestException
     */
    public RestResponse<List<ProductSummaryRVO>> getOrderCountList(ProductSummarySVO svo) throws RestException;
    
    /**
     * 상품별 주문 건수 조회
     *
     * @author 
     * @since 2020. 12. 10.
     * @param rvo
     * @return
     * @throws RestException
     */
    public RestResponse<ProductSummaryRVO> getOrderCount(ProductSummarySVO svo) throws RestException;
    
    /**
     * 캐쉬 삭제
     * @author 
     * @since 2020. 2. 17.
     * @param svo
     * @return
     */
    public RestResponse<List<ProductSummaryRVO>> removeOrderCountListCache(ProductSummarySVO svo);
    
    /**
     * 비대면 상품 목록 조회
     * 
     * @param svo
     * @return
     * @throws RestException
     */
    public RestResponse<List<ProductSummaryRVO>> getNftfProductList(NftfProductListSVO svo) throws RestException;
    
    /**
     * 연관 상품 목록 조회
     * 
     * @param svo
     * @return
     * @throws RestException
     */
    public List<ProductSummaryRVO> getPickGoodsList(PickGoodsListSVO svo) throws RestException;
    
    /**
     * 기타 공통코드 조회
     * 
     * @param svo
     * @return
     * @throws RestException
     */
    public List<CommCodeVO> getBOCodeList(CommCodeVO codeVo) throws ViewException;
    
    /**
     * 공통코드 조회
     * 
     * @param svo
     * @return
     * @throws RestException
     */
    public List<CommCodeVO> getCodeList(CommCodeVO codeVo) throws ViewException;
    
    /**
     * 상품평 신고 등록
     * 
     * @param svo
     * @return
     * @throws RestException
     */
    public RestResponse<?> addGdasReport(GoodsAssessmentReportSVO svo) throws RestException;
    
    /**
     * 상품평 신고 삭제
     * 
     * @param svo
     * @return
     * @throws RestException
     */
    public RestResponse<?> removeGdasReport(GoodsAssessmentReportSVO svo) throws RestException;
    
    public RestResponse<?> addGdasCstShtf(GdasCstShtfRequest svo) throws RestException;
    public RestResponse<?> removeGdasCstShtf(GdasCstShtfRequest svo) throws RestException;

	/**
	 * 상품평 도움이 됐어요
	 *
	 * @param GdasRmdRequest
	 * @return
	 * @throws RestException
	 */
    public RestResponse<?> addGdasRmd(GdasRmdRequest svo) throws RestException;
    public RestResponse<?> removeGdasRmd(GdasRmdRequest svo) throws RestException;
    public RestResponse<GoodsAssessmentRVO> getGdasDetail(GoodsAssessmentSVO svo) throws RestException;

	/**
	 * 상품평가항목 목록, 점수 조회
	 * @author YSA
	 * @since 2022. 8. 2.
	 * @param prdId
	 * @return
	 * @throws RestException
	 */
	RestResponse<List<ProductEvaluationItemMasterRVO>> getProductEvaluationItemList(ProductEvaluationItemSVO svo) throws RestException;

    /**
     * 상품 별 적용 가능한 쿠폰 = 소유 쿠폰 리스트 - 제외 쿠폰 리스트
     *
     * @param ProductSVO 
     * @return
     * @throws RestException
     */
    ProductWithRelevantInfoRVO  getCpnInfoByPrd(ProductSVO svo, ProductWithRelevantInfoRVO productModel) throws RestException;
    
    ProductWithRelevantInfoRVO  getCpnInfoByPrdForNLgn(ProductWithRelevantInfoRVO   svo);
    
    boolean orderHistoryCheck(CustomerWithProductSVO svo) throws RestException;

    RestResponse<Integer> getGdasIntgCunt(GoodsAssessmentListSVO svo) throws RestException;

	RestResponse<List<CouponRVO>> getGdasPromotionPntList(EventValidationSVO svo) throws RestException;
	
	/**
	 * 앱카드 노출 여부
	 * 
	 * @param CustomerSVO 
     * @return CustomerRVO
     * @throws RestException
	 * */
	CustomerRVO searchAppCrdErrYN(CustomerSVO svo) throws RestException;

	/**
	 * 고객등급조회
	 * 
	 * @param CustomerSVO 
     * @return CustomerRVO
     * @throws RestException
	 * */
	CustomerRVO searchCstLevel(CustomerSVO customerSVO) throws RestException;

	/**
	 * 최근본 상품 추가  Redis New Key 적용
	 * @param recentProductSVO
	 * @return
	 * @throws RestException
	 */
	boolean addRecentProductNew(RecentProductSVO recentProductSVO) throws RestException;

	/**
	 * 최근본 상품 조회 Redis New Key 적용
	 * @param cstId
	 * @return
	 * @throws RestException
	 */
	List<String> getRecentProductNew(String device) throws RestException;

	/**
	 * 최근본상품 삭제 Redis New Key 적용
	 * @param cstId
	 * @param prdId
	 * @return
	 * @throws RestException
	 */
	boolean deleteRecentProductNew(String cstId, String prdId) throws RestException;

	/**
	 * 최근본상품 삭제 Redis New Key 적용
	 * @param cstId
	 * @return
	 * @throws RestException
	 */
	boolean deleteRecentProductList(String cstId) throws RestException;

	ProductRmRVO getRmProductInfo(String prdId) throws RestException;

    List<RmValidationRVO> getRmValidationResult(RmValidationSVO rmSvo) throws RestException;

	ProductWithRelevantInfoRVO getCpnInfoByPrdEnhanced(ProductSVO svo, ProductWithRelevantInfoRVO productModel) throws RestException;

	BigDecimal getUsePssPnAmt(String cstId);

	List<CouponRVO> getGdasPromotionPntList2(EventValidationSVO svo);

	List<String> getNoUserRecentProductSummary(RecentProductSVO recentProductSVO, String device) throws RestException;

	/**
	 * 전시 구좌에서 사용하는 상품목록들의 뱃지 조회
	 */
	Map<String, ProductDetailNewBannerRVO> getProductListBadge(ProductListBadgeSVO productListBadgeSVO) throws RestException;

    ProductMetaRVO getPackproductMetaInfo(ProductMetaSVO svo, boolean isLogin, HttpServletRequest request) throws RestException;
}