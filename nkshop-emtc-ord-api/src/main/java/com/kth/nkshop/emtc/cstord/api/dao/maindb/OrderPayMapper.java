package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.appCard.AppCardCustomerRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayTransRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderCouponRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderCashRcpSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDiscountSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderEcpnDetailVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderPaySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderPointSaveRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderPointUseRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderProductSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderStockSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgLogVO;

@Mapper
@Repository
public interface OrderPayMapper {
    /**
     * 임시 주문서 배송지 리스트 가져 오기
     * @param tmpOrdSeq
     * @return
     */
    List<OrderDeliverySVO> selectOrderDeliveryList(int tmpOrdSeq);

    List<OrderDeliverySVO> selectEcpnOrderDeliveryList(int tmpOrdSeq);

    /**
     * 임시 주문서 재고 가져 오기
     * @param tmpOrdSeq
     * @return
     */
    List<OrderStockSVO> selectOrderStockList(int tmpOrdSeq);
    
    /**
     * 임시 주문서 재고 가져 오기
     * @param tmpOrdSeq
     * @return
     */
    List<OrderDeliverySVO> selectOrderDlvStockList(int tmpOrdSeq);
    
    /**
     * 결제ID 발번
     *
     * @return
     */
    String selectPayId();

    /**
     * 주문기본마스터 저장
     *
     * @param orderMasterSVO
     * @return
     */
    int insertOrderMaster(OrderMasterSVO orderMasterSVO);

    /**
     * 배송지 저장
     * @param delivery
     * @return
     */
    int insertOrderDelivery(OrderDeliverySVO delivery);
    
    /**
     * 배송지 저장
     * @param delivery
     * @return
     */
    int updateCstDlvBscAddrYn(Map<String, Object> insertAddrMap);

    /**
     * 주문기본상세 저장
     *
     * @param product
     * @return
     */
    int insertOrderBaseProduct(OrderProductSVO product);

    /**
     * EP 주문 데이타 생성
     * @param product
     * @return
     */
    int insertOrderAllCtlX(OrderProductSVO product);

    /**
     * 주문상품상세 저장
     *
     * @param product
     * @return
     */
    int insertOrderProduct(OrderProductSVO product);

    /**
     * 주문할인상세 저장
     * @param discount
     * @return
     */
    int insertDiscount(OrderDiscountSVO discount);

    /**
     * 주문할인상세 청구 할인 저장
     * @param discount
     * @return
     */
    int insertBillingDiscount(OrderDiscountSVO discount);

    /**
     * 결제 수단 변경시 이전 청구 할인 삭제 처리
     * @param discount
     * @return
     */
    int deleteBillingDiscount(OrderDiscountSVO discount);

    /**
     * 주문배송비상세 저장
     * @param deliveryFee
     * @return
     */
    int insertOrderDeliveryFee(OrderDeliveryFeeSVO deliveryFee);

    /**
     * 사은품 분담금 update
     * @param ordId
     * @return
     */
    int updateDiscountGift(@Param("ordId") String ordId);

    /**
     * 결제 저장
     * @param orderPaySVO
     * @return
     */
    int insertOrderPay(OrderPaySVO orderPaySVO);


    /**
     * 원 결제 취소 관련 수정
     * @param orderPaySVO
     * @return
     */
    int updateOrderPay(OrderPaySVO orderPaySVO);

    /**
     * 현금영수증 저장.
     * @param orderCashRcpSVO
     * @return
     */
    int insertPayCashReceipts(OrderCashRcpSVO orderCashRcpSVO);

    /**
     * 적립금 사용 처리
     * @param orderPointUseRVO
     * @return
     */
    int insertOrderCstPointUse(OrderPointUseRVO orderPointUseRVO);

    /**
     * 적립금 사용 처리
     * @param orderPointUseRVO
     * @return
     */
    int updateOrderCstPointUseM(OrderPointUseRVO orderPointUseRVO);

    /**
     * E쿠폰 주문상세 저장.
     * @param orderEcpnDetailSVO
     * @return
     */
    int insertEcpntOrderDetail(OrderEcpnDetailVO orderEcpnDetailSVO);
    
    /**
     * 적립금부여사용 저장.
     * @param orderPointSaveRVO
     * @return
     */
    int insertSavePointDetail(OrderPointSaveRVO orderPointSaveRVO);

    int insertSavePointDetailM(OrderPointSaveRVO orderPointSaveRVO);

    /**
     * E쿠폰 주문상세 업데이트.
     * @param orderEcpnDetailSVO
     * @return
     */
    int updateEcpntOrderDetail(OrderEcpnDetailVO orderEcpnDetailSVO);
    
    /**
     * E쿠폰 발송대상 리스트 조회.
     * @param ordId
     * @return
     */
    List<OrderEcpnDetailVO> getECouponList(String ordId);

    /**
     * b2c E쿠폰 발송대상 리스트 조회.(기프티쇼 카드 배너 링크 아이디 포함)
     * @param ordId
     * @return
     */
    List<OrderEcpnDetailVO> getECouponListWithCardBanner(String ordId);

    /**
     * 쿠폰 사용 처리
     *
     * @param discount
     * @return
     */
    int updateCouponUseYn(OrderDiscountSVO discount);

    /**
     * 결제 완료 처리
     *
     * @param ordId
     * @return
     */
    int updateOrderProduct(String ordId);
    
    /**
     * 주문상태 업데이트
     *
     * @param ordId, ordStsCd
     * @return
     */
    int updateOrderStatus(String ordId, String ordStsCd);

    /**
     * 결제 완료 처리
     *
     * @param ordId
     * @return
     */
    int deleteBasket(String ordId);
    
    /**
     * E쿠폰 - 물류데이터 입력 
     * 
     * @param 
     * @return 
     * @exception
     */
    void exceEcouponInvcStatus(Map<String, Object> paramMap);
    
    /**
     * 회원 전화번호 이력 테이블 삭제 처리
     * 
     * @param 
     * @return 
     * @exception
     */
    void deleteOrdCstTelnoH(Map<String, Object> delMap);
    
    /**
     * 비회원 전화번호 이력 테이블 입력 처리
     * 
     * @param 
     * @return 
     * @exception
     */
    void insertOrdCstTelnoH(Map<String, Object> insertMap);
    
    /**
     * 비회원 고객 주문 정보 집계 테이블 입력 처리 
     * 
     * @param 
     * @return 
     * @exception
     */
    void insertOrdCstOrdPrstS(Map<String, Object> prstMap);
    
    
    /**
     * 네이버페이 상품수량 조회
     * 
     * @param 
     * @return 
     * @exception
     */
    int selectNaverPayOrderCnt(int tmpOrdSeq);
    
    /**
     * 네이버페이 - 무료배송 타입이 아닌 상품 갯수 조회  
     * 
     * @param 
     * @return 
     * @exception
     */
    int selectDlvfPlcyCdVAlCnt(List<String> prdList);
    
    /**
     * MD_USR_ID 저장을 위한 MD_USR_ID 조회 
     * @param paramMap
     * @return
     */
    String selectMdUsrId(Map<String, Object> paramMap);

    /**
     * 기본배송지 개인통관부호업데이트
     *
     * @param discount
     * @return
     */
    int updateIndvIhrtCuclMarkAndYn(OrderDeliverySVO delivery);

    List<Map<String, Object>> selectAllGiftishowRcvrList(int tmpOrdSeq);

    /**
     * 임시 주문서 모든 상품가져 오기
     * @param tmpOrdSeq
     * @return
     */
    List<TempOrderCouponRVO> selectAllTempOrdList(int tmpOrdSeq);


    /**
     * 주문번호 존재 여부 조회
     *
     * @param ord_id
     * @return
     */
    String getOrderIdExistsFromMaster(String ordId);
    
    /**
     * 네이버페이 현금영수증 저장
     * 
     * @param 
     * @return 
     * @exception
     */
    int insertNaverPayCashReceipts(OrderCashRcpSVO orderCashRcpSVO);

    List<Map<String, Object>> getPrdNmInfoList(int tmpOrdSeq);

    /**
     * 제휴 마케팅 문자 수신 대상자 조회
     * @Author Andrew Kim
     * @Date 2022-03-21
     * @return
     */
    List<Map<String, Object>> selectAllianceMktCstInfo(Map<String, Object> paramMap);
    
    /**
     * 제휴 마케팅 문자 발송 이력 저장
     * @Author Andrew Kim
     * @Date 2022-03-21
     * @param paramMap
     * @return
     */
    int insertAllMktgSmsHistory(Map<String, Object> paramMap);
    
    /**
     * 알파페이 완료 결제건 조회(인증완료시 returnUrl 중복인입 대응)
     * 
     * @param 
     * @return 
     * @exception
     */
    int selectExistAlphaPayOrderCnt(int tmpOrdSeq);
    
    /**
     * 앱카드 회원 정보 조회
     * 
     * @param 
     * @return 
     * @exception
     */
    AppCardCustomerRVO selectAppCardUserInfo(String cstId);

    /**
     * 앱카드 회원정보 저장(CI)
     * 
     * @param 
     * @return 
     * @exception
     */
    int mergeAppCardUserInfo(AppCardPayTransRVO svo);
    
    /**
     * 중복된 상품 수량 합치기(복수배송지인경우 수량이 각각 들어감)
     * 
     * @param 
     * @return 
     * @exception
     */
    List<OrderStockSVO> selectSamePrdQty(int tmpOrdSeq);
    
    /**
     * 사은품 프로모션 오퍼제공시점 조회
     * @param ordId
     * @return
     */
    OrderDiscountSVO selectGiftPromotionInfo(String intgEventId);
    
    /**
     * 사은품 출고예정일/배송예정일 계산 
     * @param paramMap
     * @return
     */
    Map<String, Object> selectOrdDlvArrDayWithWokDay(Map<String, Object> paramMap);

    //비동기 API 처리에서 ordId로 payId 조회 - 재처리시 사용
    List<Map<String, Object>> getPayInfoByOrdId(String ordId);

    //e쿠폰 MMS requestCoupon시 template_id, banner_id정보 조회
    List<Map<String, Object>> getGiftishowCardBanner();
    
    /**
     * E쿠폰상품 조회
     * @param ordId
     * @return
     */
    int selectEcpnPrdCnt(String ordId);


    /**
     * 50건 이상 대량발송 대상자 여부 조회
     * @param cstId
     * @return
     */
    int selectOrdCntOver50PerDay(Map<String, Object> paramMap);


    OrderEcpnDetailVO selectEcpnTemplate(String ordId);

    //고객 인증 정보 조회
    Map<String, Object> selectCstCrtfInfo(String cstId);

    /**
     * KT프로모션 할인 주문번호 저장
     * @param paramMap
     * @return
     */
    int updateOrdOrdDsnDKtOrdNo( Map<String, Object> paramMap);


    String selectOrdDsnSeq(Map<String, Object> paramMap);
    
    /**
     * 결제수단 명 노출 
     * @param payMnsCtlId
     * @return
     */
    OrderPaySVO selectPayMnsNm(String payMnsCtlId);


    String selectAlphaPointApvNo(Map<String, Object> param);

}