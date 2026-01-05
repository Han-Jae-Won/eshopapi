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

import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimPayChangeSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.*;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetProductRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderPaySVO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliveryDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.SpFulInvcStsCnlVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.SaveECouponLogSVO;
import com.kth.nkshop.emtc.domain.ord.order.ProductPaymentPSSRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderCashRcpSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderSVO;

/**
 * 클래스에 대한 상세 설명
 *
 * @author choijinu
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.21.    choijinu        최초작성
 *      </pre>
 * @since 2019.03.21.
 */
@Mapper
@Repository
public interface MypageOrderMapper {

    /**
     * @param svo
     * @return
     */
	int selectOrderListCnt(MypageOrderSVO svo);
	
    /**
     * @param svo
     * @return
     */
	List<MypageOrderRVO> selectOrderList(MypageOrderSVO svo);

    /**
     * 상품 상태 이력 리스트
     * @param svo
     * @return
     */
    List<MypageOrderProductRVO> selectOrderStatusHistory(MypageOrderDetailSVO svo);

    /**
     * @param svo
     * @return
     */
    List<MypageOrderProductRVO> selectOrderProduct(MypageOrderDetailSVO svo);
    
    /**
     * 취소/반품/교환 포함
     * @param svo
     * @return
     */
    List<MypageOrderProductRVO> selectOrderDetialProduct(MypageOrderDetailSVO svo);

    /**
     * @param svo
     * @return
     */
    MypageOrderRVO selectOrderDetail(MypageOrderDetailSVO svo);
    
    /**
     * @param svo
     * @return
     */
    MypageOrderRVO selectAllianceTotalDlvfAmt(MypageOrderDetailSVO svo);
    
    /**
     * @param svo
     * @return
     */
    List<MypageOrderRVO> selectClaimDetailList(MypageOrderDetailSVO svo);

    /**
     * @param svo
     * @return
     */
    List<MypageOrderDlvRVO> selectOrderDlv(MypageOrderDetailSVO svo);

    /**
     * @param svo
     * @return
     */
    List<MypageOrderDlvRVO> selectGiftiOrderDlv(MypageOrderDetailSVO svo);


    /**
     * 취소/반품/교환 포함
     * @param svo
     * @return
     */
    List<MypageOrderDlvRVO> selectOrderDetailDlv(MypageOrderDetailSVO svo);
    
    /**
     * @param ordId
     * @return
     */
    List<MypageOrderDsnRVO> selectOrderDsn(String ordId);

    /**
     * @param svo
     * @return
     */
    List<MypageOrderPayRVO> selectOrderPay(MypageOrderDetailSVO svo);

    /**
     * @param svo
     * @return
     */
    List<OrderSheetProductRVO> selectOrderPayChangePrdIdList(MypageClaimPayChangeSVO svo);

    /**
     * @param svo
     * @return
     */
    MypageOrderStatusRVO selectOrderStatusCount(MypageOrderStatusSVO svo);
    
    /**
     * @param csTpCd
     * @return
     */
    List<MypageCodeRVO> selectClaimReasonCode(String csTpCd);
    
    /**
     * 주문ID 채번
     * @param
     * @return
     */
    String selectCliamOrdId();
    
    /**
     * 주문 출고전취소/반품 주문기본마스터 생성
     * @param svo
     * @return
     */
    void insertOrderClaimMaster(MypageOrderClaimSVO svo);
    
    /**
     * 주문일련번호채번
     * @param claimOrdId
     * @return
     */
    String selectClaimOrdSeq(String claimOrdId);
    
    /**
     * 주문 출고전취소/반품 주문기본상세 생성
     * @param svo
     * @return
     */
    void insertOrderClaimDetail(MypageOrderClaimProductSVO svo);

    /**
     * E-쿠폰 반품에 의한 취소 시 반품 데이터 생성
     * @param svo
     */
    void insertEcpnOrderClaimDetail(MypageOrderClaimProductSVO svo);

    /**
     * 주문 출고전취소 주문기본상세 생성
     * @param svo
     * @return
     */
    void insertOrderCancelClaimDetail(MypageOrderClaimProductSVO svo);
    
    /**
     * 주문 출고전취소/반품 주문기본상세 생성
     * 제휴 해외몰 마지막 수량 반올림에 대한 예외처리 진행
     * @param svo
     * @return
     */
	void insertOrderClaimLastQtyDetail(MypageOrderClaimProductSVO allRtnSvo);

    /**
     * 주문 출고전취소 주문기본상세 생성
     * 제휴 해외몰 마지막 수량 반올림에 대한 예외처리 진행
     * @param svo
     * @return
     */
    void insertOrderCancelClaimLastQtyDetail(MypageOrderClaimProductSVO allRtnSvo);
    
    /**
     * 주문 출고전취소/반품 주문기본상세 주문상태 수정
     * @param svo
     * @return
     */
    void updateOrderClaimDetail(MypageOrderClaimProductSVO svo);
    
    /**
     * 반품배송비 상세 생성
     * @param svo
     * @return
     */
    void insertOrderDlvfDetail(MypageOrderClaimProductSVO svo);
    
    /**
     * 주문취소 - 출고전취소 사은품 생성
     * @param svo
     * @return
     */
    void insertGiftCancel(MypageOrderProductRVO svo);
    
    /**
     * 주문취소 - 사은품 취소
     * @param svo
     * @return
     */
    void updateGiftCancel(MypageOrderClaimProductSVO svo);
    
    /**
     * 주문취소 - 쿠폰조회
     * @param svo
     * @return
     */
    List<MypageOrderCouponRVO> selectOrderProductCouponList(MypageOrderClaimProductSVO svo);
    
    /**
     * 주문취소 - 쿠폰취소
     * @param svo
     * @return
     */
    void updateOrderCouponCancel(MypageOrderCouponRVO svo);
    
    /**
     * 주문취소 - 쿠폰재생성
     * @param svo
     * @return
     */
    void insertOrderCouponCancel(MypageOrderCouponRVO svo);
    
    /**
     * 주문취소 - 적립금
     * @param svo
     * @return
     */
    List<MypageOrderPnRVO> selectOrderPnList(MypageOrderClaimProductSVO svo);

    /**
     * 적립금부여사용일련번호 채번
     * @param 
     * @return
     */
    String getPnAlwnSttSeq();
    
    /**
     * 적립금 부여취소 insert
     * @param svo
     * @return
     */
    void insertOrderPnCancel(MypageOrderPnRVO svo);
    
    /**
     * 적립금 부여취소 update
     * @param svo
     * @return
     */
    void updateOrderPnCancel(MypageOrderPnRVO svo);
    
    /**
     * 적립사용목록
     * @param svo
     * @return
     */
    List<MypageOrderUsePnRVO> selectUsePnList(MypageOrderRVO svo);
    
    /**
     * 적립금 전체취소시 ord_ord_bsc_d  PN_TRT_TP_CD 컬럼 업데이트 
     * @param svo
     * @return  
     */
    void updateOrdBscPnCancel(MypageOrderPnRVO svo);
    
    /**
     * 
     * @param svo
     * @return
     */ 
    void updateOrdeCstPnMaster(MypageOrderPnRVO svo);
    
    String selectOrdCnlSeq(MypageOrderClaimProductSVO svo);
    
    /**
     * ORD_ORD_CNL_H[주문취소이력] insert
     * 
     * @param svo
     * @return
     */ 
    void insertOrderCancelHistory(MypageOrderClaimProductSVO svo);
    
    /**
     * ORD_ORD_BSC_D[주문기본상세] update
     * 
     * @param svo
     * @return
     */ 
    void updateOrderBaseDetail(MypageOrderClaimProductSVO svo);
    
    /**
     * ORD_ORD_PRD_D[주문상품상세] 취소수량 update
     * 
     * @param svo
     * @return
     */ 
    void updateOrderProductDetail(MypageOrderClaimProductSVO svo);
    
    /**
     * ORD_ORD_STOCK_D[주문재고상세] insert
     * 
     * @param svo
     * @return
     */ 
    void insertOrderStockDetail(MypageOrderClaimProductSVO svo);
    
    /**
     * 반품 배송비 조회
     * 
     * @param svo
     * @return
     */ 
    BigDecimal selectRtnDeliveryAmt(MypageOrderClaimProductSVO svo);
    
    /**
     * 상담수정 update
     * 
     * @param svo
     * @return
     */ 
    void updateCounselModify(MypageOrderClaimProductSVO svo);

    /**
     * @param orderSvo
     * @return
     */
    SimpleOrderStatusRVO selectOrderStatusForUpgrade(MypageOrderStatusSVO orderSvo);

    /**
     * @param svo
     */
    void insertEcpnOrderDetail(MypageOrderClaimProductSVO svo);

    /**
     * @param saveECouponLogSVO
     */
    void insertEcpnSendHistory(SaveECouponLogSVO saveECouponLogSVO);
    
    /**
     * @param svo
     */
    void updateEcpnOrderDetail(MypageOrderClaimProductSVO svo);
    
    /**
     * @param svo
     * @return
     */
    MypageOrderRVO selectGuestOrder(GuestOrderSVO svo);
    
    /**
     * @param svo
     * @return
     */
	void updateOrderPayDetail(MypageOrderClaimProductSVO cnlPrd);
	
    /**
     * 가능 결제 수단 조회
     *
     * @param svo
     * @return
     */
    ProductPaymentPSSRVO selectProductPssPayment(MypageOrderDetailSVO svo);
    
    /**
     * ORD_RFN_INFO_D[환불정보상세] insert
     *
     * @param svo
     * @return
     */
    void insertRefundInfoDetail(MypageOrderRefundSVO svo);
    
    /**
     * ORD_RFN_HNG_D[환불처리상세] insert
     *
     * @param svo
     * @return
     */
    void insertRefundHngDetail(MypageOrderRefundSVO svo);
    
    String selectOrderReceiptsGoodsName(MypageOrderCashReceiptSVO svo);

    String selectOrderReceiptsCardGoodsName(MypageOrderCashReceiptSVO svo);
    
    MypageOrderInfoReceiptRVO selectReceiptPrice(MypageOrderCashReceiptSVO svo);
    
    List<MypageOrderInfoReceiptRVO> selectAllOrderReceipts(MypageOrderCashReceiptSVO svo);
    
    int selectCashReceiptCount(MypageOrderCashReceiptSVO svo); //쿼리 확인
    
    int selectNaverCashReceiptCount(MypageOrderCashReceiptSVO svo); //네이버페이 현금 영수증 확인
    
    List<MypageOrderInfoReceiptRVO> selectOrderCashReceipt(MypageOrderCashReceiptSVO svo);
    
    List<MypageOrderInfoReceiptRVO> selectOrderNaverCashReceipt(MypageOrderCashReceiptSVO svo);
    
    int selectDoFlag80(MypageOrderCashReceiptSVO svo);
    
    int selectProcYn5(MypageOrderCashReceiptSVO svo);
    
    List<MypageOrderInfoReceiptRVO> selectPrintCashReceipt(MypageOrderCashReceiptSVO svo);
    
    int updateCashReceipts(MypageOrderInfoReceiptRVO svo);
    
    int insertPayCashReceipts(MypageOrderInfoReceiptRVO svo);
    
    List<OrderDeliveryFeeSVO> selectOrderDeliveryFeeList(MypageOrderClaimSVO svo);
    
    int insertOrderDeliveryFeeCancel(OrderDeliveryFeeSVO svo);
    
    SpFulInvcStsCnlVO callSpFulInvcStsCnl(SpFulInvcStsCnlVO vo);
    
    /**
     * FUL_INVC_M[운송장마스터] update
     * 
     * @param svo
     * @return
     */ 
    void updateFulInvcMaster(MypageOrderClaimProductSVO svo);
    
    int updateCstDlvAddrInfo(ChangeDeliveryDetailSVO svo);
    
    SpOrdCstOrdPrstSVO callSpOrdCstOrdPrstS(SpOrdCstOrdPrstSVO vo);
    
    List<Map<String, Object>> getDlrInfo(String prdId);    // 상품코드로 상품의 매입유형과 배송방식코드 확인하기 위한 query 추가 2020-04-14 by Andrew Kim
    
    String getSrId();    // SR 데이터 입력용 SR ID 생성을 위한 query 추가 2020-05-20 by Andrew Kim
    
    void insertOrdSrM(MypageOrderReturnSrmRVO srmRvo);
    
    void insertOrdSrD(MypageOrderReturnSrdRVO srdRvo);
    
    void updateOrdBscCsInfo(Map<String, Object> updateMap);
    
    List<BigDecimal> selectOrderDetialProductDlvfAmt(String ordId);
    
    /**
     * KSHOPSR-1001 예상적립금 지급일자 조회 
     * 주문 적립금 프로모션 리스트 조회 
     * 
     * @param 
     * @return 
     * @exception
     */
    List<MypageOrderDsnRVO> selectOrderPnAlwnList(String ordId);
    
    /**
     * KSHOPSR-1177 E쿠폰 반품시 반품접수수량에도 수량 update
     * 
     * @param 
     * @return 
     * @exception
     */
    void updateEcouponOrderProductDetail(MypageOrderClaimProductSVO svo);
    
    /**
     * KSHOPSR-1750- 현금영수증 부분취소 관련 ORD_CASH_RCP_ISE_REQS_D
     *
     * @param svo
     * @return
     */
    void insertPayCashReceiptsForPartCancel(OrderCashRcpSVO svo);
    
    
    /**
     * KSHOPSR-1750- 취소후 재등록을 위한 단건 조회
     *
     * @param svo
     * @return
     */
    MypageOrderInfoReceiptRVO selectOrderCashReceiptOneResult(MypageOrderCashReceiptSVO svo);
    
    //개인통관부호 변경
    int updateIndvIhrtCuclMark(MypageOrderDetailSVO svo);

    /**
     * ORD_ORD_PRD_D[주문상품상세] 취소수량 update
     *
     * @param svo
     * @return
     */
    void updateGfOrderMapX(String ordId);

    // 2021-02-08 주문의 진행 단계 조회 - 출하지시부터 배송지 변경 차단 목적 추가 by Andrew Kim
    String selectOrdStsCd(String ordId);

    Map<String, Object> getRefundInfo(Map<String, Object> reqMap);

    BigDecimal getMaxSvngAmt(String intgEventId);

    List<OrderDeliveryFeeSVO> selectTotalOrderDeliveryFeeList(MypageOrderClaimSVO svo);
    
    String selectOrderButtonYn(String ordId);

    // 출고 전 취소 접수 시 취소 배송비 입력 여부 판단을 위한 정보 조회 추가 2021-06-23 by Andrew Kim
    List<Map<String, Object>> selectCancelPrdInfo(Map<String, Object> paramMap);

    // 남아있는 환불 금액 조회 (현금성결제)
    MypageOrderInfoReceiptRVO selectRmCashAmt(String ordId);
    // 상품별 잔여 금액 조회
    List<MypageOrderInfoReceiptRVO> selectPrdRmAmtList(String ordId);
    //네이버페이 현금영수증 배치 돌았는지 확인 
    int selectNaverPayCashBatchCnt(MypageOrderCashReceiptSVO svo); //쿼리 확인
    // 현금영수증 번호 변경 
    int updateInfoCashReceipt(MypageOrderInfoReceiptRVO svo);
    
    // 현금영수증 번호 변경시 동일번호로 들어온 경우 발급 안되게 처리 
    int selectEqualsCashInfo(MypageOrderInfoReceiptRVO svo);
    OrderPaySVO selectPointSummary(String ordId);
    
    // 무통장입금변경건 횟수 조회 (최대 2회 체크시 필요)
    int selectChangeOrderPayVBankCnt(String ordId);

    // TV리모컨결제 이전PG존재여부(이니시스/kcp)
    int selectPrevTvPayPg(MypageOrderPayRVO pay);
    
    /**
     *  EMC CS코드 세분화 조회
     * @return
     */
    List<MypagePrdClaimCodeList> selectClaimReasonCodeDetailList(MypageOrderClaimCodeSVO svo);
    
    // 현금영수증 등록 된 번호 조회(휴대폰번호 조회)
    String selectOrderCashReceiptOne(MypageOrderCashReceiptSVO svo);

    List<MypageFailSmsRVO> getFailSMSList(MypageOrderSVO svo);

    int getFailSMSListCnt(MypageOrderSVO svo);

    int updateReserveDate(MypageECouponDateSVO svo);

    /**
     *  기프티쇼 상품 발송 실패 엑셀다운로드 리스트 조회
     * @return
     */
    List<MypageFailSmsRVO> getFailSMSExcelList(MypageOrderDetailSVO svo);


    /**
     *  merchantData 조회
     * @return
     */
    MypageOrderRVO selectWpayLinkCnn(String tmpOrdId);

    /**
     * 적립금 유효기간 만료여부조회
     * @param mypageOrderReturnRVO
     * @return  int
     */
    String getSaveamtExpireYn(MypageOrderReturnRVO mypageOrderReturnRVO);

    /**
     * 부여취소 데이터를 조회
     * @param paramMap
     * @return  List<Map<String, Object>>
     */
    List<Map<String, Object>> selectOrdPnCntChkRtnList(Map<String, Object> paramMap);

    /**
     * 원건(부여건)의 처리상태를 조회
     * @param paramMap
     * @return  Map<String, Object>
     */
    Map<String, Object> getOrdCstPnMHngYn(Map<String, Object> paramMap);

    /**
     * AS-IS 적립금부여내역 업데이트
     * @param paramMap
     * @param
     * @return  int
     */
    int updateOrdCstPnAlwnXHngYn(Map<String, Object> paramMap);

    /**
     * AS-IS 데이터 주문상세 적립금대상 구분코드 업데이트
     * @param paramMap
     * @param
     * @return  int
     */
    int updateOrdOrdBscDPnTrtTpCdAsIs(Map<String, Object> paramMap);

    /**
     * 적립금부여사용상세 UPDATE
     * @param paramMap
     * @return
     */
    int updateOrdCstPnAlwnUseD(Map<String, Object> paramMap);

    /**
     * 반품/교환 상품 배송 현황 조회
     * @param svo
     * @return
     */
    List<MypageOrderDeliveryStatusInfoRVO> getOrderDeliveryStatusInfo(MypageOrderDeliveryStatusInfoSVO svo);

    /**
     * 배송사 정보 조회 (택배사명, 운송장 번호)
     * @param svo
     * @return
     */
    MypageOrderDeliveryCompanyInfoRVO getOrderDeliveryCompanyInfo(MypageOrderDeliveryStatusInfoSVO svo);

    /**
     * 교환 배송 조회 전 주문유형과 일치하는 주문일련번호 조회
     * @param svo
     * @return
     */
    MypageOrderDeliveryStatusInfoSVO getOrderExchangeOrdSeq(MypageOrderDeliveryStatusInfoSVO svo);
}
