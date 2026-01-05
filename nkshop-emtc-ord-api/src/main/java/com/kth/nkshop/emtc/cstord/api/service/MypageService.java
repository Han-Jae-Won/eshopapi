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

package com.kth.nkshop.emtc.cstord.api.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerUnReceivedReportRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerUnReceivedReportSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliverySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.OrderCountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.OrderCountSVO;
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
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.*;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerInfoUpdateSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerNameChangeSVO;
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
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseListSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO;

/**
 * [class 설명] 
 *
 * @author theonesangdy
 * @since 2019. 01. 31.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 01. 31.    theonesangdy        최초작성
 *      </pre>
 */

public interface MypageService {

    /**
     * 
     * @param savePointSVO
     * @return
     */
    SavePointSummaryRVO getSummarySavePoint(SavePointSummarySVO savePointSummarySVO);
    
    /**
     * 
     * @param savePointSVO
     * @return
     */
    PagingVO<SavePointRVO> getSavePointList(SavePointSVO savePointSVO);
    
    /**
     * 이용권 정보 조회
     * @param voucherUseInfoSVO
     * @return
     */
    VoucherUseInfoRVO getVoucherInfo(VoucherUseInfoSVO voucherUseInfoSVO);
    
    /**
     * 이용권 사용
     * @param voucherUseInfoSVO
     * @return
     * @throws RestException 
     */
    boolean useVoucher(VoucherUseInfoRVO voucherUseInfoRVO) throws RestException;
    
    /**
     * 회원 이용권 사용목록 조회
     * @param voucherUseListSVO
     * @return
     */
    PagingVO<VoucherUseListRVO> getVoucherUseList(VoucherUseListSVO voucherUseListSVO);

    /**
     * @param cstNameChangeSVO 
     * @return
     * @throws RestException 
     */
    int updateCustomerName(CustomerNameChangeSVO cstNameChangeSVO) throws RestException;

    /**
     * @param cstInfoUpdateSVO
     * @return
     * @throws RestException 
     */
    boolean updateCustomerInfo(CustomerInfoUpdateSVO cstInfoUpdateSVO) throws RestException;
    
    /**
     * 회원 쿠폰목록 조회
     * @param couponListSVO
     * @return
     */
    PagingVO<CouponListRVO> getCouponList(CouponListSVO couponListSVO);
    
    /**
     * 회원 쿠폰목록 개수 조회
     * @param couponListSVO
     * @return
     */
    String getCouponListCnt(CouponListSVO couponListSVO);
    
    /**
     * E쿠폰현황 목록 조회
     * @param eCouponStatusListSVO
     * @return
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
     * 상세주문내역 e쿠폰 재전송
     * @param resendECouponSVO
     * @return
     * @throws RestException
     */
    ResendECouponRVO orderDetailResendECoupon(OrderDetailResendECouponSVO resendECouponSVO) throws RestException;
    
    /**
     * 안심택배함 팝업 시/도 목록 조회
     * @return
     */
    List<SafePostCityListRVO> getSafePostCityList();
    
    /**
     * 안심택배함 팝업 시/군/구 목록 조회
     * @param safePostSiGuGunListSVO
     * @return
     */
    List<SafePostSiGuGunListRVO> getSafePostSiGuGunList(SafePostSiGuGunListSVO safePostSiGuGunListSVO);
    
    /**
     * 안심택배함 팝업 목록 조회
     * @param safePostListSVO
     * @return
     */
    PagingVO<SafePostListRVO> getSafePostList(SafePostListSVO safePostListSVO);
    
    /**
     * 주문배송정보 변경
     * @param changeDeliverySVO
     * @return
     */
    Map<String, Object> changeOrderDeliveryInfo(ChangeDeliverySVO changeDeliverySVO);

    /**
     * @param svo
     * @return
     */
    List<CouponListRVO> getDownloadCouponList(CouponDownListSVO svo);

    /**
     * @param couponApplyNmSVO
     * @return
     */
    List<CouponApplyNmRVO> getCouponApplyName(@Valid CouponApplyNmSVO couponApplyNmSVO);
    
    /**
     * @param
     * @return
     */
    ChangeDeliveryInfoRVO getChangeDeliveryInfo();
    
    /**
     * 닉네임 조회
     */
    CustomerNickNameRVO getCustomerNickName(CustomerNickNameSVO svo);
    
    /**
     * @param cstInfoUpdateSVO
     * @return
     * @throws RestException 
     */
    boolean updateCustomerMblTelno(CustomerInfoUpdateSVO cstInfoUpdateSVO) throws RestException;
    
    /**
     * @param cstInfoUpdateSVO
     * @return
     * @throws RestException 
     */
    boolean updateSmsReceive(CustomerInfoUpdateSVO cstInfoUpdateSVO) throws RestException;

    /**
     * 고객 결제 정보 조회
     * @author Andrew Kim
     * @since 2021. 06. 15
     * @param orderCountSVO
     * @return
     * @throws RestException
     */
    OrderCountRVO getOrderCount(OrderCountSVO orderCountSVO) throws RestException;
    
    /**
     * 
     * @param savePointSVO
     * @return
     */
    List<SavePointRVO> getGdasPointInfo(SavePointInfoSVO savePointInfoSVO) throws RestException;
    
    /**
     * 
     * @param customerSVO
     * @return
     */
    CustomerRVO getNStnMxRwd(CustomerSVO customerSVO) throws RestException;
    
    /**
     * 배송 미수령 신고 
     * 
     * @param 
     * @return 
     * @exception
     */
    CustomerUnReceivedReportRVO setUnReceivedReport(CustomerUnReceivedReportSVO svo) throws RestException;
    
    /**
     * 기존에 방송알림에 등록된 상품인지 체크
     * @author goldfish
     * @since 2019. 2. 20.
     * @param cstId
     * @param prdId
     * @return
     * @throws RestException
     */
	BroadcastNotificationSaveSVO findbroadcastNtfcAlreadyAddYn(String cstId, String prdId) throws RestException;

    /**
     * 기존에 방송알림에 등록된 PGM인지 체크
     * @author minsung.lee
     * @since 2024. 8. 2.
     * @param cstId
     * @param prdId
     * @return
     * @throws RestException
     */
    BroadcastNotificationSaveSVO findPgmNtfcAlreadyAddYn(String cstId, String brdPgmId) throws RestException;
    
    /**
     * 방송상품 알림 등록
     * @author goldfish
     * @since 2019. 2. 20.
     * @param svo
     * @return
     * @throws RestException
     */
	String addBroadcastNtfc(BroadcastNotificationSaveSVO svo) throws RestException;
	
	/**
     * 방송상품 알림 수정
     * @author goldfish
     * @since 2019. 2. 20.
     * @param svo
     * @return
     * @throws RestException
     */
    int modifyBroadcastNtfc(BroadcastNotificationSaveSVO svo) throws RestException;
    
    /**
     * @param cstInfoUpdateSVO
     * @return
     * @throws RestException 
     */
    boolean updateSmsReceive(CustomerInfoUpdateSVO cstInfoUpdateSVO, CustomerRVO cstRvo) throws RestException;

    BigDecimal getUsePssPnAmt(SavePointSummarySVO savePointSummarySVO)throws RestException;;

    /**
     * @param ciSvo
     * @return
     * @throws RestException
     */
    int getCrtfCnt(SocialLoginSVO ciSvo) throws RestException;
}
