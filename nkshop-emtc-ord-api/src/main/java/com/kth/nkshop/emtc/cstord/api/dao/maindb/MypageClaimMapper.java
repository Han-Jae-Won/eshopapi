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

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.kth.nkshop.emtc.domain.cst.mypage.order.*;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliverySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimDetailRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimExchangeProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimExchangeRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimExchangeSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimTotalCountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimTotalCountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimExchangeCancelRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimExchangeCancelSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimExchangeCancelDlvpPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimExchangeCancelBscSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimExchangePreOrdOrdStockRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderProductSVO;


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
public interface MypageClaimMapper {
    
    /* 취소완료, 교환신청, 교환완료, 반품신청, 반품완료 총 건수 */
    MypageClaimTotalCountRVO getClaimTotalStatusCount(MypageClaimTotalCountSVO mypageClaimTotalCountSVO);
    
    /* 교환 상세 */
    List<MypageClaimDetailRVO> getClaimExchangeDetail(MypageClaimDetailSVO mypageClaimDetailSVO);
    
    /* 취소 상세 */
    List<MypageClaimDetailRVO> getClaimCancelDetail(MypageClaimDetailSVO mypageClaimDetailSVO);
    
    /* 반품 상세 */
    List<MypageClaimDetailRVO> getClaimReturnDetail(MypageClaimDetailSVO mypageClaimDetailSVO);
    
    /* 배송비 조회를 위한 상품정보 조회 */
    List<MypageOrderProductRVO> getPrdtInfo(ChangeDeliverySVO changeDeliverySVO);
    
    /* 교환 가능 주문상태 조회 */
    String getClaimPssYn(MypageClaimExchangeProductSVO productSVO);
    
    /* 교환(주문)가능수량 조회 */
    int getMaxOrdPssQty(String newUntPrdId);
    
    /* 신규주문번호생성 조회 */
    String getCreateOrderId();
    
    /* 주문기본마스터 생성 */
    int insertOrderMaster(MypageClaimExchangeSVO mypageClaimExchangeSVO);
    
    /* 주문/회수 일련번호 생성 조회 */
    MypageClaimExchangeRVO getCreateExnRtnOrdSeq(String newOrdId);
    
    /* 주문기본상세 생성(교환주문/회수주문) */
    int insertOrderDetail(MypageClaimExchangeProductSVO mypageClaimExchangeListSVO);
    
    /* 교환 시 원주문에 반품수량 추가 */
    int updateReturnQty(MypageClaimExchangeProductSVO mypageClaimExchangeListSVO);
    
    /* 주문상품상세에 교환횟수 추가 */
    int updateExnTms(MypageClaimExchangeProductSVO mypageClaimExchangeListSVO);
    
    /* 상품재고상세 생성(주문) */
    int insertOrdOrdStockD(MypageClaimExchangeProductSVO mypageClaimExchangeListSVO);
    
    /* 주문배송비 상세 생성 */
    int insertOrdOrdDlvfD(MypageClaimExchangeProductSVO mypageClaimExchangeListSVO);
    
    /* CS처리주문번호 채번*/
    String selectCsHngPayNo();
    
    int updateDlvfCsHngPayNo(String ordId, String csHngPayNo);
    
    int updatePayCsHngPayNo(String payId, String csHngPayNo);
    
    /* 고객 배송테이블에 최종사용일시 업데이트 */
    int updateOrdCstDlvAddrD(MypageClaimExchangeProductSVO mypageClaimExchangeListSVO);
    
    /* 교환 임시주문데이터 삭제 */
    int deleteTempOrderDetail(MypageClaimExchangeSVO svo);
    
    /* 교환 임시주문데이터 저장 */
    int insertTempOrderDetail(MypageClaimExchangeProductSVO productSVO);

    /* 교환 임시주문데이터 조회 */
	List<OrderProductSVO> seleteTempOrderDetail(int tmpOrdSeq);
	
	/* 취소/교환/반품 리스트 수정 */
	/* 취소 전체 건수 */
    int selectCancelListCnt(MypageClaimListSVO svo);
    
    /* 취소 주문 목록 */
    List<MypageClaimListRVO> selectCancelList(MypageClaimListSVO svo);
    
    /* 취소 주문 상품 목록 */
    List<MypageOrderProductRVO> selectCancelProductList(MypageClaimListRVO svo);

    /* 취소 주문 사은품 상품 목록 */
    List<MypageOrderProductRVO> selectCancelDetailGfList(MypageClaimListRVO svo);

    /* 반품 주문 사은품 상품 목록 */
    List<MypageOrderProductRVO> selectReturnDetailGfList(MypageClaimListRVO svo);

    /* 출고전취소 사은품 상품 목록 */
    List<MypageOrderProductRVO> selectDeliveryBeforeGfList(MypageClaimListRVO svo);

    /* 교환 전체 건수 */
    int selectExchangeListCnt(MypageClaimListSVO svo);
    
    /* 교환 주문 목록 */
    List<MypageClaimListRVO> selectExchangeList(MypageClaimListSVO svo);
    
    /* 교환 주문 상품 목록 */
    List<MypageOrderProductRVO> selectExchangeProductList(MypageClaimListRVO svo);
    
    /* 반품 전체 건수 */
    int selectReturnListCnt(MypageClaimListSVO svo);
    
    /* 반품 주문 목록 */
    List<MypageClaimListRVO> selectReturnList(MypageClaimListSVO svo);
    
    /* 반품 주문 상품 목록 */
    List<MypageOrderProductRVO> selectReturnProductList(MypageClaimListRVO svo);
    
    /* 고객배송주소상세 조회 */
    OrderDeliverySVO selectOrdCstDlvAddrDetail(OrderDeliverySVO svo);
    
    /* 신규등록배송지기본배송지여부 */
    String selectCstDlvBscAddrYn(OrderDeliverySVO svo);
    
    /* 고객배송주소상세 생성 */
    int insertOrdCstDlvAddrDetail(OrderDeliverySVO svo);
    
    /* 원주문 사은품 상품 목록 */
    List<MypageOrderProductRVO> selectGiftProductList(MypageOrderProductRVO svo);
    
    /**
     * 교환 배송비 조회
     * 
     * @param svo
     * @return
     */ 
    BigDecimal selectExnDeliveryAmt(MypageClaimExchangeProductSVO svo);

    Map<String, Object> selectPrdDlrInfo(Map<String, Object> paramMap);

    Map<String, Object> getExchangePssYn(Map<String, Object> paramMap);

    Integer selectClaimListCnt(MypageClaimListSVO svo);

    List<MypageClaimListRVO> selectClaimList(MypageClaimListSVO svo);

    List<MypageOrderProductRVO> selectClaimProductList(MypageOrderClaimListSVO svo);

    List<MypageOrderProductRVO> selectProductListByOrdIds(List<String> svo);

    // KT멤버십 프로모션
    Map<String, Object> selectKtMembersEventChk(Map<String, Object> paramMap);

    // 반품신청 정보조회
    List<MypageOrderReturnRVO> selectOrderReturnList (MypageOrderClaimSVO svo);

    // 반품취소시 직전주문상세 업데이트(반품수량 원복)
    int updateRtnOrdOrdBscD(Map<String, Object> paramMap);

    // 반품취소시 원주문 상품 업데이트 (반품취소)
    int updateOrdOrdPrdD(Map<String, Object> paramMap);

    // 반품취소시 배송비 조회
    List<Map<String, Object>> selectOrdOrdDlvfDList(Map<String, Object> paramMap);

    // 반품취소 배송비 생성
    int insertRtnCancelOrdOrdDlvfD(Map<String, Object> paramMap);

    // 교환 취소 대상 리스트 조회
    List<MypageClaimExchangeCancelRVO> selectExchCanList (MypageClaimExchangeCancelSVO svo);

    // 출고전취소 주문상세 수정
    void updateShipCanBscD(Map<String, Object> paramMap);

    // 교환취소 주문상세 수정
    void updateExchCanBscD(MypageClaimExchangeCancelBscSVO svo);

    MypageClaimExchangeCancelRVO selectExchDlvfCan(Map<String, Object> paramMap);

    //상품재고정보 조회(이전 재고 정보)
    MypageClaimExchangePreOrdOrdStockRVO selectPreOrdOrdStockD(Map<String, Object> paramMap);

    // 상품재고상세 생성
    int insertExchabgeCancelOrdOrdStockD(MypageClaimExchangeProductSVO svo);

    // 교환배송비결제내역을 조회
    List<MypageClaimExchangeCancelDlvpPayRVO> selectRtnCnlDlvpPayList (MypageClaimExchangeCancelSVO svo);

    // E쿠폰상품 예약주문취소에 대한 상태값 업데이트
    int updateEcpnCancelBeforeDispatch (MypageOrderProductRVO svo);

    //E쿠폰예약주문 예약발송시간조회
    String selectBkgDstDtm (MypageOrderProductRVO svo);

    //기프티쇼상품마스터테이블을 조회
    Map<String, Object> selectEmcGftsPrdM(String prdId);
}
