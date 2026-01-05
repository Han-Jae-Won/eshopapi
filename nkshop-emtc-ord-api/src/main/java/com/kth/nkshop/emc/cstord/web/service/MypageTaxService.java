package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.BusinessInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.BusinessInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.DealSttOrdBscInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.TaxSVO;

public interface MypageTaxService {
	/**
     * 사업자 번호로 정보 조회 
     * 
     * @param 
     * @return 
     * @exception
     */
    BusinessInfoRVO getBusinessInfo(BusinessInfoSVO svo) throws RestException;
    
    /**
     * 사업자 정보 등록 
     * 
     * @param 
     * @return 
     * @exception
     */
    boolean insertBusinessInfo(BusinessInfoSVO svo) throws RestException;
    
    /**
     * 사업자 정보 수정 
     * 
     * @param 
     * @return 
     * @exception
     */
    boolean updateBusinessInfo(BusinessInfoSVO svo) throws RestException;
    
    /**
     * 거래증빙 서류 신청/조회 리스트 조회
     * @param MypageOrderSVO
     * @return
     * @throws RestException
     */
    PagingVO<MypageOrderRVO> getOrderTaxList(MypageOrderSVO svo) throws RestException;

    /**
     * 세금계산서 신청 처리 
     * 
     * @param 
     * @return 
     * @exception
     */
    boolean insertTax(TaxSVO svo) throws RestException;
    
    /**
     * 상세주문내역 조회
     * @param 
     * @return
     * @throws RestException
     */
    DealSttOrdBscInfoRVO getDealSttInfo(MypageOrderDetailSVO svo) throws ViewException;
}
