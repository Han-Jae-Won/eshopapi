package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import java.util.List;

import com.kth.nkshop.emtc.domain.cst.mypage.order.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.cst.mypage.tax.BusinessInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.BusinessInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.DealSttOrdBscInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.DealSttOrdInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.DealSttPayInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.DealSttSellerInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.MypageDlvPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.TaxRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.TaxSVO;

	
@Mapper
@Repository
public interface MypageTaxMapper {
	/**
	 * 사업자 번호로 정보 조회 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	BusinessInfoRVO selectBusinessInfo(BusinessInfoSVO svo);
	
	/**
	 * 사업자 정보 등록 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	int insertBusinessInfo(BusinessInfoSVO svo);
	
	/**
	 * 사업자 정보 수정 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	int updateBusinessInfo(BusinessInfoSVO svo);
    
    /**
     * @param svo
     * @return
     */
	int selectOrderTaxListCnt(MypageOrderSVO svo);
	
    /**
     * @param svo
     * @return
     */
	List<MypageOrderRVO> selectOrderTaxList(MypageOrderSVO svo);
	
	/**
	 * 세금계산서 신청 처리 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	void callSpTaxAppl(TaxSVO svo);

	/**
	 * 환불예정금액 함수 호출 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	List<TaxRVO> slectTaxRefundAmt(TaxSVO svo);
	
	/**
	 * 세금계산서 신청후 적립금 사용취소 배부 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	void callSpCstPnUseCnlDlv(TaxSVO svo);
	
	/**
	 * 최종 배송완료일 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
    String selectOrderDlvComplteDate(String ordId);
    
    /**
	 * 거래내역서 - 주문정보 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
    DealSttOrdBscInfoRVO selectDealSttOrdBscInfo(MypageOrderDetailSVO svo);
    
    /**
	 * 거래내역서 - 판매자정보 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
    List<DealSttSellerInfoRVO> selectDealSttSellerInfo(String orgOrdId);
    
    /**
	 * 거래내역서 - 거래내역 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
    List<DealSttOrdInfoRVO> selectDealSttOrdInfo(String orgOrdId);
    
    /**
	 * 거래내역서 - 결제내역 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
    List<DealSttPayInfoRVO> selectDealSttPayInfo(String orgOrdId);
    
    List<MypageDlvPayRVO> selectOrderDlvPay(String orgOrdId);
    
    /**
     * KSHOPSR-5283 적격증빙2차 - 특별 적립금 사용내역 조회
     * @param orgOrdId
     * @return MypageOrderPnRVO
     */
    MypageOrderPnRVO selectOrderPnUse(@Param("orgOrdId") String orgOrdId, @Param("cstId") String cstId);
    
    /**
     * 주문번호로 주문상품조회 
     * @param svo
     * @return
     */
    List<MypageOrderProductRVO> selectOrderTaxPrdList(MypageOrderSVO svo);
}
