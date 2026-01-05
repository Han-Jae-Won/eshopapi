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

package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailAddSVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.cst.address.CustomerUnReceivedReportRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerUnReceivedReportSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRMDKSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliveryDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponApplyNmRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponApplyNmSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponDownListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.SaveECouponLogSVO;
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
 * @author pecman
 * @since 2018. 12. 27.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 27.    pecman        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface MypageMapper {
    /* 적립금 합계 조회(사용가능 적립금, 예상 적립금, 오늘 소멸예정 적립금, 이번달 소멸예정 적립금) */
    SavePointSummaryRVO getSummarySavePoint(SavePointSummarySVO savePointSummarySVO);

    /* 적립/사용 내역 조회 */
    List<SavePointRVO> getSavePointList(SavePointSVO savePointSVO);

    /* 소멸예정 내역 조회 */
    List<SavePointRVO> getExtiExpePointList(SavePointSVO savePointSVO);

    /* 이용권 정보 조회 */
    VoucherUseInfoRVO getVoucherInfo(VoucherUseInfoSVO voucherUseInfoSVO);

    /* 이용권발급고객상세 수정  */
    int updateVoucherDetail(VoucherUseInfoRVO voucherUseInfoRVO);

    /* 이용권정보 쿠폰제공상세 테이블에 저장  */
    int insertCouponDetail(VoucherUseInfoRVO voucherUseInfoRVO);

    /* 이용권정보 고객적립금부여사용상세 테이블에 저장  */
    int insertSavePointDetail(VoucherUseInfoRVO voucherUseInfoRVO);

    /* 이용권정보 고객적립금마스터 테이블에 저장  */
    int updateSavePointMaster(VoucherUseInfoRVO voucherUseInfoRVO);

    /* 회원 이용권 사용목록 조회 */
    List<VoucherUseListRVO> getVoucherUseList(VoucherUseListSVO voucherUseListSVO);

    /*고객명 변경*/
    int updateCustomerName(CustomerNameChangeSVO cstNameChangeSVO);

    /**
     * @param cstInfoUpdateSVO
     */
    void updateCustomerInfo(@Valid CustomerInfoUpdateSVO cstInfoUpdateSVO);

    /**
     * @param rmdkVO
     */
    void deleteCustomerRmdk(CustomerRMDKSVO rmdkVO);

    int getCustomerRmdkSequence(CustomerRMDKSVO rmdkVO);

    /**
     * @param tempRmdkVO
     */
    void insertCustomerRmdk(CustomerRMDKSVO tempRmdkVO);

    /* 회원 쿠폰목록 조회 */
    List<CouponListRVO> getCouponList(CouponListSVO couponListSVO);

    /* E쿠폰현황 목록 조회 */
    List<ECouponStatusListRVO> getECouponStsList(ECouponStatusListSVO eCouponStatusListSVO);

    /* E쿠폰주문상세 저장 */
    int insertECouponOrderDetail(ResendECouponSVO resendECouponSVO);

    /* E쿠폰발송이력 저장 */
    int insertECouponSendHistory(SaveECouponLogSVO saveECouponLogSVO);

    /**
     * @param cstInfoUpdateSVO
     */
    void updateCustomerEtc(@Valid CustomerInfoUpdateSVO cstInfoUpdateSVO);

    /**
     * @param savePointSVO
     */
    int getSavePointListCnt(SavePointSVO savePointSVO);

    /**
     * @param voucherUseListSVO
     * @return
     */
    int getVoucherUseListCnt(VoucherUseListSVO voucherUseListSVO);

    /* 안심택배함 팝업 시/도 목록 조회 */
    List<SafePostCityListRVO> getSafePostCityList();

    /* 안심택배함 팝업 시/군/구 목록 조회 */
    List<SafePostSiGuGunListRVO> getSafePostSiGuGunList(SafePostSiGuGunListSVO safePostSiGuGunListSVO);

    /* 안심택배함 팝업 목록 카운트 */
    int getSafePostListCnt(SafePostListSVO safePostListSVO);

    /* 안심택배함 팝업 목록 조회 */
    List<SafePostListRVO> getSafePostList(SafePostListSVO safePostListSVO);

    /* 기본주소 고객배송아이디 조회 */
    String getBscCstDlvAddrId(ChangeDeliveryDetailSVO svo);

    /* 기존 기본고객주소 삭제 */
    int deleteBscAddr(ChangeDeliveryDetailSVO svo);

    /* 배송정보 등록 */
    int insertCstDlvAddrInfo(ChangeDeliveryDetailSVO svo);

    /* 주문배송정보 변경 */
    int changeOrderDeliveryInfo(ChangeDeliveryDetailSVO svo);

    /**
     * @param savePointSVO
     * @return
     */
    int getExtiExpePointListCnt(SavePointSVO savePointSVO);

    /**
     * @param svo
     * @return
     */
    List<CouponListRVO> getDownloadCouponList(CouponDownListSVO svo);

    /**
     * @param couponListSVO
     * @return
     */
    int getCouponListCnt(CouponListSVO couponListSVO);

    /**
     * @param couponListSVO
     * @return
     */
    int getCouponListDuplCnt(CouponListSVO couponListSVO);

    /**
     * @param couponApplyNmSVO
     * @return
     */
    List<CouponApplyNmRVO> getCouponApplyNameBySCLS(CouponApplyNmSVO couponApplyNmSVO);

    /**
     * @param couponApplyNmSVO
     * @return
     */
    List<CouponApplyNmRVO> getCouponApplyNameByCTGR(CouponApplyNmSVO couponApplyNmSVO);

    /**
     * @param couponApplyNmSVO
     * @return
     */
    List<CouponApplyNmRVO> getCouponApplyNameByBrand(CouponApplyNmSVO couponApplyNmSVO);

	List<CouponApplyNmRVO> getCouponApplyName(CouponApplyNmSVO couponApplyNmSVO);

	CustomerNickNameRVO getCustomerNickName(CustomerNickNameSVO svo);

	void updateDeliveryAddressDetailMblTelno(@Valid CustomerInfoUpdateSVO cstInfoUpdateSVO);

    void updateDlvAddrBscAddrTelno(@Valid CustomerInfoUpdateSVO cstInfoUpdateSVO);

    void updateDlvAddrBscAddrDel(@Valid CustomerInfoUpdateSVO cstInfoUpdateSVO);

    int selectInsertDeliveryAddresstDetail(CustomerDeliveryAddressDetailAddSVO customerDeliveryAddressDetailAddSVO);

	void updateCustomerMblTelno(@Valid CustomerInfoUpdateSVO cstInfoUpdateSVO);

    void updateCrtfTelno(@Valid CustomerInfoUpdateSVO cstInfoUpdateSVO);

	void updateCustomerAddPhoneNo(@Valid CustomerInfoUpdateSVO cstInfoUpdateSVO);

	int getOrderCount(Map<String, Object> paramMap);

	List<SavePointRVO> getGdasPointInfo(SavePointInfoSVO savePointInfoSVO);
	
	/**
	 * 배송 미수령 신고 - 배송상태 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	List<CustomerUnReceivedReportRVO> selectDeliveryStatusList(CustomerUnReceivedReportSVO svo);
	
	/**
	 * 알림톡/SMS로 들어온 주문정보 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	CustomerUnReceivedReportRVO selectViewOrderInfo(CustomerUnReceivedReportSVO svo);
	
	/**
	 * 배송수령 관리 상태값 UPDATE
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	int updateFulDlvRciptCtlM(CustomerUnReceivedReportRVO rvo);
	
	/**
	 * 해당 주문건으로  미수령신고건 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	int selectUnReceivedReportCount(CustomerUnReceivedReportRVO rvo);
	
	/**
	 * 배송수령 히스토리 등록 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	int insertFulDlvRciptStsChgHistory(CustomerUnReceivedReportRVO rvo);
	
	/**
	 * 방송상품 알림
	 */
	BroadcastNotificationSaveSVO selectbroadcastNtfcAlreadyAddYn(@Param("cstId") String cstId, @Param("prdId") String prdId);

    /**
     * PGM 방송 알림 등록 체크
     */
    BroadcastNotificationSaveSVO selectPgmNtfcAlreadyAddYn(@Param("cstId") String cstId, @Param("brdPgmId") String brdPgmId);
	
	String selectBrdNtfCSeq(@Param("cstId") String cstId);
	
	/**
	 * 방송알림 등록
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	int insertBroadcastNtfc(BroadcastNotificationSaveSVO svo);
	
	/**
	 * 방송알림 수정
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	int updateBroadcastNtfc(BroadcastNotificationSaveSVO svo);
}
