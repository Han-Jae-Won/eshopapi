/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emc.cstord.web.service;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.cstord.web.dto.SrClsDto;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerReceptionRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerReceptionSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.*;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.changeDelivery.ChangeDeliveryInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponApplyNmRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponApplyNmSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponDownListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.mobilePhoneAddress.MobilePhoneAddressRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.mobilePhoneAddress.MobilePhoneAddressSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerInfoUpdateSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostCityListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostSiGuGunListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostSiGuGunListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.EntryEventRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EntryEventSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryDeleteSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryProductRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryProductSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySaveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.BestProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentModifySVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanSVO;
import com.kth.nkshop.emtc.domain.ord.order.PgBankCodeVO;

/**
 * [class 설명]
 *
 * @author theonesangdy
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.08    theonesangdy        최초작성
 *      </pre>
 * @since 2019.03.08
 */
public interface MypageService {
    /**
     * 방송알림 리스트 조회
     * @param BroadcastNotificationSVO
     * @return
     * @throws ViewException
     */
    PagingVO<BroadcastNotificationRVO> getBroadcastNtfcList(BroadcastNotificationSVO broadcastNtfcSvo) throws ViewException;
    
    /**
     * 고객 연락처 수신여부 조회
     * @param CustomerReceptionSVO
     * @return
     * @throws ViewException
     */
    CustomerReceptionRVO getCustomerReception(CustomerReceptionSVO customerSvo) throws ViewException;
    
    /**
     * E쿠폰현황 리스트 조회
     * @param eCouponStatusListSVO
     * @return
     * @throws RestException
     */
    List<ECouponStatusListRVO> getECouponStsList(ECouponStatusListSVO eCouponStatusListSVO) throws RestException;
    
    /**
     * E쿠폰 재전송
     * @param resendECouponSVO
     * @return
     * @throws RestException
     */
    ResendECouponRVO resendECoupon(ResendECouponSVO resendECouponSVO) throws RestException;
    
    /**
     * 베스트 상품 목록 조회
     * @param BestProductSVO
     * @return
     * @throws ViewException
     */
    PagingVO<ProductSummaryRVO> getBestProductSummary(BestProductSVO svo) throws RestException;
    
    /**
     * 찜한 상품 리스트 조회
     * @param eCouponStatusListSVO
     * @return
     * @throws ViewException
     */
    PagingVO<WishProductRVO> wishProductList(WishProductSVO svo) throws RestException;
    
    /**
     * 찜한 상품 리스트 조회
     * @param WishProductSVO
     * @return
     * @throws RestException
     */
    PagingVO<WishProductRVO> wishList(WishProductSVO svo) throws RestException;

    /**
     * 찜 목록 카운트 조회
     *
     * @param svo
     * @return
     * @throws RestException
     */
    Integer searchWishProductCount(WishProductSVO svo) throws RestException;

    /**
     * 찜한 상품 삭제
     * @param eCouponStatusListSVO
     * @return
     * @throws ViewException
     */
    RestResponse<?> delWishProduct(WishProductRemoveSVO svo) throws RestException;
    
    /**
     * @param customerInfoUpdateSVO
     * @return
     */
    Boolean updateCustInfo(@Valid CustomerInfoUpdateSVO customerInfoUpdateSVO) throws RestException;

    /**
     * @param couponListSVO
     * @return
     * @throws RestException
     */
    RestResponse<PagingVO<CouponListRVO>> getCouponList(CouponListSVO couponListSVO) throws RestException;

    /**
     * @param sort
     * @return
     * @throws RestException
     */
    RestResponse<PagingVO<CouponListRVO>> getExpireCouponList(CouponListSVO couponListSVO) throws RestException;

    /**
     * @author soom1021
     * @since 2019. 10. 23.
     * @return
     * @throws RestException
     * mc 마이페이지 영역에서 사용 (전체 100/소멸예정 200)
     */
    int getCouponCount(String tab) throws RestException;
    
    /**
     * @param sort
     * @return
     * @throws RestException
     */
    RestResponse<PagingVO<CouponListRVO>> getHaveCouponList(CouponListSVO couponListSVO) throws RestException;

    /**
     * @param savePointSummarySVO
     * @return
     * @throws RestException
     */
    SavePointSummaryRVO getSummarySavePoint(SavePointSummarySVO savePointSummarySVO)
            throws RestException;

    /**
     * @param savePointSVO
     * @return
     * @throws RestException
     */
    RestResponse<PagingVO<SavePointRVO>> getSavePointList(SavePointSVO savePointSVO) throws RestException;

    /**
     * @param voucherUseListSVO
     * @return
     * @throws RestException
     * @throws ViewException 
     */
    RestResponse<PagingVO<VoucherUseListRVO>> getVoucherUseList(VoucherUseListSVO voucherUseListSVO)
            throws RestException, ViewException;

    /**
     * @param voucherUseInfoSVO
     * @return
     * @throws ViewException 
     */
    Boolean useVoucher(@Valid VoucherUseInfoSVO voucherUseInfoSVO) throws RestException;
    
    /**
     * @param BroadcastNotificationSVO
     * @return
     * @throws ViewException 
     */
    TvshoppingScheduleWithProductRVO getNextBroadcastProduct(TvshoppingScheduleSVO svo) throws ViewException;
    
    /**
     * @param BroadcastNotificationSVO
     * @return
     */
    ProductSummaryRVO getProductSummaryInfo(ProductSummarySVO productSvo) throws ViewException;
    
    /**
     * @param BroadcastNotificationSVO
     * @return
     * @throws ViewException 
     */
    RestResponse<?> addBroadcastNtfc(BroadcastNotificationSaveSVO saveSvo) throws RestException;
    
    /**
     * @param BroadcastNotificationSVO
     * @return
     * @throws ViewException 
     */
    RestResponse<BroadcastNotificationRVO> updateBroadcastForm(BroadcastNotificationDetailSVO detailSvo) throws ViewException;
    
    /**
     * @param BroadcastNotificationSVO
     * @return
     * @throws ViewException 
     */
    RestResponse<?> updateBroadcastNtfc(BroadcastNotificationSaveSVO saveSvo) throws RestException;
    
    /**
     * @param BroadcastNotificationRemoveSVO
     * @return
     * @throws ViewException 
     */
    RestResponse<?> delBroadcastNtfc(BroadcastNotificationRemoveSVO svo) throws RestException;

    /**
     * @param svo
     * @return
     * @throws RestException
     */
    PagingVO<CustomerDeliveryAddressDetailRVO> deliveryAddresstList(CustomerDeliveryAddressSVO svo)
            throws RestException;
    
    /**
     * @param PersonalInquirySaveSVO
     * @return
     * @throws ViewException
     */
    RestResponse<?> addPersonalInquiry(PersonalInquirySaveSVO svo) throws RestException;
    
    /**
     * @param PersonalInquiryProductSVO
     * @return
     * @throws ViewException
     */
    PagingVO<PersonalInquiryProductRVO> getOrderProductList(PersonalInquiryProductSVO svo) throws ViewException;
    
    /**
     * @param CustomerFindCstIdSVO
     * @return
     * @throws ViewException
     */
    CustomerRVO searchCustomer(CustomerFindCstIdSVO svo) throws ViewException;
    
    /**
     * @param PersonalInquirySVO
     * @return
     * @throws ViewException
     */
    PersonalInquiryRVO getInquiryCount(PersonalInquirySVO svo) throws ViewException;
    
    /**
     * @param PersonalInquirySVO
     * @return
     * @throws ViewException
     */
    PagingVO<PersonalInquiryRVO> getPersonalInquiryList(PersonalInquirySVO svo) throws ViewException;
    
    /**
     * @param ProductInquirySVO
     * @return
     * @throws ViewException
     */
    PagingVO<ProductInquiryRVO> getProductInquiryList(ProductInquirySVO svo) throws ViewException;
    
    /**
     * @param PersonalInquirySVO
     * @return
     * @throws ViewException
     */
    RestResponse<?> delInquiry(PersonalInquiryDeleteSVO svo) throws ViewException;
    
    /**
     * @param PersonalInquirySVO
     * @return
     * @throws ViewException
     */
    MypageOrderRVO getOrderDetailSvo(MypageOrderDetailSVO svo) throws ViewException;
     
    /** 안심택배함 팝업 시/도 목록 조회
     * @return
     * @throws RestException
     */
    List<SafePostCityListRVO> getSafePostCityList() throws RestException;
    
    /**
     * 안심택배함 팝업 시/군/구 목록 조회
     * @param safePostSiGuGunListSVO
     * @return
     * @throws RestException
     */
    List<SafePostSiGuGunListRVO> getSafePostSiGuGunList(SafePostSiGuGunListSVO safePostSiGuGunListSVO) throws RestException;
    
    /**
     * 안심택배함 팝업 목록 조회
     * @param safePostSiGuGunListSVO
     * @return
     * @throws RestException
     */
    PagingVO<SafePostListRVO> getSafePostList(SafePostListSVO safePostListSVO) throws RestException;
    
    /**
     * 주문배송정보 변경
     * @param changeDeliverySVO
     * @return
     * @throws RestException
     */
    Map<String, Object> changeOrderDeliveryInfo(ChangeDeliverySVO changeDeliverySVO) throws RestException;
    
    /**
     * 회원 상품평 대상 목록 조회
     * @param eCouponStatusListSVO
     * @return
     * @throws RestException
     */
    PagingVO<AssessmentProductRVO> getGoodsAssessmentList(AssessmentProductSVO svo) throws RestException;

    /**
     * 상품평 평가항목 목록 조회
     * @param ProductEvaluationItemSVO
     * @return
     * @throws RestException
     */
    List<ProductEvaluationItemMasterRVO> getProductEvaluationItemList(ProductEvaluationItemSVO svo) throws RestException;
    
    /**
     * 회원 상품평 작성 목록 조회
     * @param eCouponStatusListSVO
     * @return
     * @throws RestException
     */
    PagingVO<GoodsAssessmentRVO> getCompleteGoodsAssessmentList(GoodsAssessmentListSVO assessmentSvo) throws RestException;
    
    /**
     * 회원 상품평 삭제
     * @param eCouponStatusListSVO
     * @return
     * @throws ViewException
     */
    RestResponse<?> delGoodsAssessment(GoodsAssessmentRemoveSVO svo) throws RestException;
    
    /**
     * 회원 상품평 수정
     * @param eCouponStatusListSVO
     * @return
     * @throws ViewException
     */
    RestResponse<?> updateGoodsAssessment(GoodsAssessmentModifySVO svo) throws RestException;
    
    /**
     * 상품평 상세 조회
     * @param MypageOrderDetailSVO
     * @return
     * @throws RestException
     */
    GoodsAssessmentRVO updateGoodsAssessmentForm(GoodsAssessmentSVO svo) throws RestException;
    /**
     * 상품평 등록
     * @param MypageOrderDetailSVO
     * @return
     * @throws ViewException
     */
    RestResponse<?> addGoodsAssessment(GoodsAssessmentSaveSVO svo) throws RestException;
    
    /**
     * 환불계좌 리스트 조회
     * @param MypageOrderDetailSVO
     * @return
     * @throws ViewException
     */
    PagingVO<RefundAccountRVO> getRefundAccountList(RefundAccountSVO svo) throws ViewException;
    
    /**
     * 은행 리스트 조회
     * @param 
     * @return
     * @throws ViewException
     */
    List<PgBankCodeVO> getBankList() throws ViewException;
    
    /**
     * 환불계좌 등록
     * @param 
     * @return
     * @throws ViewException
     */
    RestResponse<?> addRefundAccount(RefundAccountSaveSVO svo) throws RestException;
    
    /**
     * 환불계좌 삭제
     * @param 
     * @return
     * @throws ViewException
     */
    RestResponse<?> delRefundAccount(RefundAccountRemoveSVO svo) throws RestException;
    
    /**
     * 환불계좌 수정
     * @param 
     * @return
     * @throws ViewException
     */
    RestResponse<?> updateRefundAccount(RefundAccountSaveSVO svo) throws RestException;

    /**
     * @param svo
     * @return
     * @throws RestException
     */
    List<CouponListRVO> getDownloadCouponList(CouponDownListSVO svo) throws RestException;

    /**
     * @param svo
     * @return
     */
    Boolean provideCouponList(@Valid List<ProvideCouponSVO> svo) throws RestException;

    /**
     * @param svo
     * @return
     * @throws RestException
     */
    List<CouponApplyNmRVO> getCouponApplyName(CouponApplyNmSVO svo) throws RestException;
    
    
    /**
     * @param
     * @return
     * @throws RestException
     */
    ChangeDeliveryInfoRVO getChangeDeliveryInfo() throws RestException;
    
    /**
     * 참여한 이벤트
     * @author soom1021
     * @since 2019. 8. 6.
     * @param svo
     * @return
     * @throws ViewException
     */
    PagingVO<EntryEventRVO> getEntryEventList(EntryEventSVO svo) throws ViewException;

    /**
     * 환불계좌 마스킹
     * @author soom1021
     * @since 2019. 10. 22.
     * @param listRvo
     * @return
     */
    public List<RefundAccountRVO> refundAccountMasking(List<RefundAccountRVO> listRvo);
    
    /**
     * 전화번호 마스킹
     * @author soom1021
     * @since 2019. 10. 22.
     * @param email
     * @return
     */
    public String phoneNoMasking(String email);
    
    /**
     * 이메일 마스킹
     * @author soom1021
     * @since 2019. 10. 22.
     * @param email
     * @return
     */
    public String emailMasking(String email);
    
    /**
     * 닉네임 조회
     * @param svo
     * @return
     * @throws RestException
     */
    CustomerNickNameRVO getCustomerNickName(CustomerNickNameSVO svo) throws RestException;
    
    /**
     * @param customerInfoUpdateSVO
     * @return
     */
    RestResponse<?> updateCustMblTelno(@Valid CustomerInfoUpdateSVO customerInfoUpdateSVO, CustomerRVO custRVO) throws RestException;

    /**
     * @param customerInfoUpdateSVO
     * @return
     */
    Boolean updateSmsReceive(@Valid CustomerInfoUpdateSVO customerInfoUpdateSVO) throws RestException;

    /**
     * 고객 결제 건수 조회
     * @author Andrew Kim
     * @since 2021. 06.15
     * @param orderCountSVO
     * @return OrderCountRVO
     */
    OrderCountRVO getOrderCount(OrderCountSVO orderCountSVO) throws RestException;
    
    /**
     * 
     * @param savePointSVO
     * @return
     */
	 Boolean getGdasPointInfo(SavePointInfoSVO savePointInfoSVO) throws RestException;
	
	 /**
     * 
     * @param EventValidationSVO
     * @return
     */
	 RestResponse<?> getGdasOngoingPromotionList(EventValidationSVO svo) throws RestException;
	 RestResponse<?> getGdasPromotionPntList(EventValidationSVO svo) throws RestException;

	 /**
	  * 
	  * @param EventValidationSVO
	  * @return
	  */
	 RestResponse<?> provideReward(EventValidationSVO svo) throws RestException;
	 
	 /**
     * 
     * @param GoodsAssessmentSaveSVO
     * @return
     */
	 Boolean chkGdasCnn(GoodsAssessmentSaveSVO svo) throws RestException;
	 
	 /**
	  * 
	  * @param GoodsAssessmentSaveSVO
	  * @return
	  */
	 Map<String, Object> chkBadWordGdasCnn(GoodsAssessmentSaveSVO svo) throws RestException;
	 
    /**
     * 
     * @param customerSVO
     * @return
     */
    CustomerRVO getNStnMxRwd(String cstId) throws RestException;
    
    /**
     * @param svo
     * @return
     */
    PagingVO<TvshoppingScheduleWithProductRVO> getTvshoppingScheduleListForActionBar(TvshoppingScheduleSVO svo) throws ViewException;
    
    /**
     * @param brdSchdId
     * @return
     */
    List<ProductSummaryRVO> onAirTvShoppingProductList(String brdSchdId) throws ViewException;
    
    /**
     * @param svo
     * @return
     */
    String getOnAirToolTip(TvshoppingScheduleSVO svo);
    
    /**
     * 비회원 환불계좌 삭제
     * @param 
     * @return
     * @throws ViewException
     */
    RestResponse<?> nonCstRemoveRefundAccount(RefundAccountRemoveSVO svo) throws RestException;
    
    /**
     * 1:1문의 sr분류 List
     * @param 
     * @return
     * @throws RestException
     */
    RestResponse<?> getSrList() throws RestException;

    /**
     * 회원 사용가능 적립금
     * @param 
     * @return
     * @throws RestException
     */
	RestResponse<?> getUsePssPnAmt(SavePointSummarySVO svo) throws RestException;

    /**
     * 기획PGM 상세정보 조회
     * @param
     * @return
     * @throws ViewException
     */
    RestResponse<List<BroadcastNotificationRVO>> getSpecialplanDetailList(BroadcastNotificationDetailSVO svo) throws RestException;

    /**
     * 연락처관리 그룹 목록조회
     * @param
     * @return
     * @throws RestException
     */
    PagingVO<MobilePhoneAddressRVO> selectCustomerAddressBookGroupList(MobilePhoneAddressSVO svo) throws RestException;
    /**
     * 연락처관리 그룹 등록,수정
     * @param
     * @return
     * @throws RestException
     */
    RestResponse<?> upsertCustomerAddressBookGroup(List<MobilePhoneAddressSVO> svo) throws RestException;
    /**
     * 연락처관리 그룹 삭제
     * @param
     * @return
     * @throws RestException
     */
    RestResponse<?> deleteCustomerAddressBookGroup(MobilePhoneAddressSVO svo) throws RestException;
    /**
     * 연락처관리 상세 조회
     * @param
     * @return
     * @throws RestException
     */
    PagingVO<MobilePhoneAddressRVO> selectCustomerAddressBookDetailList(MobilePhoneAddressSVO svo) throws RestException;
    /**
     * 연락처관리 상세 추가
     * @param
     * @return
     * @throws RestException
     */

    RestResponse<?> insertCustomerAddressBookDetail(List<MobilePhoneAddressSVO> svo) throws RestException;
    /**
     * 연락처관리 상세 수정
     * @param
     * @return
     * @throws RestException
     */
     RestResponse<?> updateCustomerAddressBookDetail(List<MobilePhoneAddressSVO> svoList) throws RestException;
    /**
     * 연락처관리 상세 삭제
     * @param
     * @return
     * @throws RestException
     */
    RestResponse<?> deleteCustomerAddressBookDetail(List<MobilePhoneAddressSVO> svoList) throws RestException;

    /**
     * 상품평 적립 프로모션 내역 조회
     * @param
     * @return
     * @throws RestException
     */
    RestResponse<?> provideGdasPoint(SavePointInfoSVO savePointInfoSVO) throws RestException;

}
