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

package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayCustomerInfoRVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransRVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ExempSectionDiscountRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ExempSectionDiscountSVO;
import com.kth.nkshop.emtc.domain.ord.order.*;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderCouponRVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderPromoVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderInfoRVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderMappingSVO;
import com.kth.nkshop.emtc.domain.ord.tempOrder.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 임시주문서 생성 mapper
 *
 * @author Dorothy
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 21.    Dorothy        최초작성
 *      </pre>
 * @since 2019. 1. 21.
 */
@Mapper
@Repository
public interface TempOrderMapper {

    /**
     * 주문요청 상품정보 조회
     *
     * @param tempOrderSVOS
     * @return
     */
    List<EmcOrderBasicDetailRVO> selectTempOrderPrdInfo(List<TempOrderSVO> tempOrderSVOS);

    /**
     * 상품 가격 조회
     *
     * @param rvo
     * @return
     */
    ProductPriceRVO selectOrderPrdPriceInfo(EmcOrderBasicDetailRVO emcOrderBasicDetailRVO);

    /**
     * 임시 주문서 > 사용가능한 쿠폰 조회
     * @param svo
     * @return
     */
    List<OrderCouponRVO> getTempOrderCouponList(OrderSheetSVO orderSheetSVO);

    /**
     * 임시 주문서 > 사용가능한 쿠폰 조회
     * @param svo
     * @return
     */
    List<OrderCouponRVO> getRemoveCouponList(@Param("cstId") String cstId, @Param("params") List<String> params);

    /**
     * 임시주문일련번호 가져 오기
     *
     * @return
     */
    int selectTempOrderSeq();

    /**
     * 주문ID 발번
     *
     * @return
     */
    String selectOrdId();

    /**
     * 상품일련번호 발번
     *
     * @return
     */
    String selectPrdChcSeq();

    /**
     * 기프티쇼 주문서 가주문 재생성시 사용
     * @param emcOrderBasicDetailRVO
     * @return
     */
    int insertReTempOrderDetail(EmcOrderBasicDetailRVO emcOrderBasicDetailRVO);

    int insertTempOrderDetail(EmcOrderBasicDetailRVO emcOrderBasicDetailRVO);

    /**
     * 주문 제한 상품 초과 여부 체크 데이타
     *
     * @param svo
     * @return
     */
    OrderLimitProductRVO getOrderLimitProduct(OrderLimitProductSVO svo);

    /**
     * 임시주문 차감 재고 정보 저장
     *
     * @param svo
     */
    void insertTmpOrdStock(TempOrderStockVO svo);

    /**
     * 주문서에서 비회원이 로그인시 회원 아이디로 변경 처리
     * @param svo
     */
    int updateTempOrderChangeCstId(TempOrderChangeCstIdSVO svo);

    List<OrderSheetProductRVO> selectTempOrderList(OrderSheetSVO orderSheetSVO);

    /**
     * 가능 결제 수단 조회
     *
     * @param tmpOrdSeq
     * @return
     */
    ProductPaymentPSSRVO selectProductPssPayment(int tmpOrdSeq);

    /**
     * 고객의 저장한 결제수단 조회
     *
     * @param tmpOrdSeq
     * @return
     */
    OrderCstPayMnsRVO selectCustomerPayMns(@Param("cstId")String cstId, @Param("payMnsCtlIds")List<String> payMnsCtlIds, String alphaPayOpenDate);

    /**
     * 상품가격할인 정보 임시주문 할인 저장
     *
     * @param vo
     */
    int insertTmpOrdDsc(List<TempOrderPromoVO> list);


    /**
     * 임시주문서 배송지 정보 생성
     *
     * @param svo
     */
    void insertTmpOrderDelivery(TempOrderDeliverySVO svo);

    /**
     *  임시주문서 배송지 상품 등록
     *
     * @param svo
     */
    void insertTmpOrderDeliverProduct(TempOrderDeliveryPrdSVO svo);


    /**
     *  임시주문서 배송비 등록
     *
     * @param svo
     */
    void insertTmpOrderDeliveryFee(TempOrderDeliveryFeeSVO svo);


    /**
     *  결제 정보 저장
     *
     * @param svo
     */
    void insertCustPayMeans(CustPayMeansSVO svo);

    /**
     * 주문기본상세 임시 데이타 삭제
     * @param tempOrderMastSVO
     * @return
     */
    int deleteTmpOrderProduct(TempOrderMastSVO tempOrderMastSVO);

    /**
     * 주문재고임시 데이타 삭제
     * @param tempOrderMastSVO
     * @return
     */
    int deleteTmpOrderStock(TempOrderMastSVO tempOrderMastSVO);

    /**
     * 주문할인임시 삭제
     * @param tempOrderMastSVO
     * @return
     */
    int deleteTmpOrderDiscount(TempOrderSaveSVO tempOrderSaveSVO);

    /**
     * 주문배송지임시 데이타 삭제
     * @param tempOrderMastSVO
     * @return
     */
    int deleteTmpOrderDelivery(TempOrderSaveSVO tempOrderMastSVO);

    /**
     * 주문배송비임시 삭제
     * @param tempOrderMastSVO
     * @return
     */
    int deleteTmpOrderDeliveryFee(TempOrderSaveSVO tempOrderMastSVO);

    /**
     * 주문배송지상품임시 삭제
     * @param tempOrderMastSVO
     * @return
     */
    int deleteTmpOrderDeliveryProduct(TempOrderSaveSVO tempOrderMastSVO);

    /**
     * 임시 주문서 상품 목록 조회: 임시주문 할인 가격 포함
     * @param svo
     * @return
     */
    List<TempOrderSearchRVO> selectTempOrderPrdListIncDscAmt(TempOrderSearchSVO svo);

    /**
     * 임시주문서 할인 전체 삭제
     *
     * @param svo
     */
    void deleteTmpOrdDsnAll(TempOrderSearchSVO svo);

    List<String> selectOrderPrdIds(int tmpOrdSeq);

    List<OrderInttMmsCardCodeRVO> selectOrderInttMms(OrderInttMmsSVO orderInttMmsSVO);

    /**
     * 주문페이지 정보제공동의(사은품)
     * @param prdIdList
     * @return
     */
    List<TempOrderInfoPrvsAgreeVO> selectInfoPrvsAgree(@Param("dpPrdIdList") List<String> dpPrdIdList);

    /**
     * 협력사 이름 조회
     *
     * @return
     */
    String selectEntpName(String dlrId);

    /**
     * 상품별 쿠폰 적용금액 조회
     *
     * @return
     */
    List<TempOrderCouponAmtProductRVO> selecCouponAmtPrdList(int tmpOrdSeq);

    /**
     * 적립금 사용비율
     *
     * @return
     */
    String selectSaveamtUseRate();

    /**
     * 판매가 종료된 상품 갯수 조회.
     *
     * @param prdIdList
     * @return
     */
    int selectNoSaleProduct(@Param("prdIdList") List<String> prdIdList);

    /**
     * 임시 주문서 주소별 배송 상품 정책 체크 (도서산간, 제주)
     * @param tmpOrdSeq
     * @return
     */
    List<TempOrderDlvImpssYnRVO> selectDlvImpssYn(@Param("tmpOrdSeq") int tmpOrdSeq);

    /**
     * 리턴 값이 0 이면 방송중인 상품을 구매 할수 없음
     *
     * @param prdIdList
     * @return
     */
    int selectBroadcastScheduleCnt(@Param("prdId") String prdId);

    /**
     * 사용 가능 적립금
     *
     * @param cstId
     * @return
     */
    BigDecimal selectUsePssPnAmt(@Param("cstId") String cstId);

    /**
     * 임시주문서 체류시간 업데이트
     * @param tmpOrdSeq
     * @return
     */
    void updateTempOrderTimeoutBsc(@Param("tmpOrdSeq") int tmpOrdSeq);

    /**
     * 임시주문서 재고체크 시간 업데이트
     * @param ordId
     * @return
     */
    void updateTempOrderTimeoutStock(@Param("ordId") String ordId);

    /**
     * 임직원 구간할인정보 리스트 조회
     *
     * @author mega
     * @since 2019. 10. 22.
     * @param svo
     * @return
     */
    List<ExempSectionDiscountRVO> getExempDiscountInfoList(ExempSectionDiscountSVO svo);

    /**
     * 주문결재상세 조회
     *
     * @author mega
     * @since 2019. 10. 22.
     * @param svo
     * @return
     */
    List<OrderPayMnsRVO> getOrdPayMnsList(OrderPayMnsSVO svo);

    /**
     * KSHOPSR-1861 주문자명 변경
     *
     * @param
     * @return
     * @exception
     */
    int updateSndrNm(TempOrderSaveSVO tempOrderMastSVO);

    /**
     * 선물하기 주문 여부 확인
     * @author Andrew Kim
     * @since 2021-07-07
     * @param paramMap
     * @return
     */
    int selectTempPresentOrderYn(String tmpOrdSeq);

    /**
     * KSHOPSR-2205 선물하기 - 임시주문 저장
     *
     * @param
     * @return
     * @exception
     */
    void insertTempPresentOrder(PresentOrderMappingSVO presentOrder);

    /**
     * 임시주문 꾸미기 정보 저장
     *
     * @param
     * @return
     * @exception
     */
    void insertTempGiftiDecoOrder(GiftiOrderMappingSVO giftiOrder);

    /**
     * 임시주문 꾸미기 정보 조회
     * @param ordId
     * @return
     */
    Map<String, Object> selectTempGiftiTmplInfo(String ordId);

    /**
     * 상품가격 조회  - 전시상품ID기준(마진률계산은 전시상품ID기준으로)
     *
     * @param
     * @return
     * @exception
     */
    ProductPriceRVO selectOrderDpPrdPriceInfo(EmcOrderBasicDetailRVO emcOrderBasicDetailRVO);

    /**
     * 판매우선순위에 따라 조회된  상품정보 조회
     *
     * @param
     * @return
     * @exception
     */
    EmcOrderBasicDetailRVO selectStockPrdInfo(String prdId);

    /**
     * 임시 할인 상세에 쿠폰 아이디와 쿠폰 발급 일련번호가 모두 동일한 쿠폰이 있는지 조회 처리 추가 2021-11-22 by Andrew Kim
     * @param tempOrderPromoVO
     * @return
     */
    int selectTmpOrdCpnCnt(TempOrderPromoVO tempOrderPromoVO);

    /**
     * 선물하기 주문 여부 확인
     * @author minsung.lee
     * @since 2022-01-20
     * @param tmpOrdSeq
     * @return
     */
    PresentOrderInfoRVO selectTmpPresentOrderInfo(String tmpOrdSeq);

    /**
     * 임시 주문서 배송지 정보 조회
     * @author minsung.lee
     * @since 2022-01-22
     * @param tmpOrdSeq
     * @return
     */
    CustomerDeliveryAddressDetailRVO selectTmpOrderDelivery(int tmpOrdSeq);

    /**
     * KSHOPSR-5808 상품별 적용가능 보유 쿠폰 조회
     *
     * @param TempOrderMyCouponSVO
     * @return OrderCouponRVO
     */
    List<OrderCouponRVO> getTempOrderMyCouponList(TempOrderMyCouponSVO tempOrderMyCouponSVO);

    List<OrderSheetProductRVO> couponPrdInfoList(TempOrderSelectCouponSVO svo);

    /**
     * 알파페이 인증 완료시 필요한 데이터 조회
     *
     * @param
     * @return
     * @exception
     */
    AlphaPayTransRVO selectAlphaPayReqAuth(AlphaPayTransSVO svo);

    /**
     * 알파페이 인증 완료시 필요한 데이터 주문 번호로 조회
     *
     */
    AlphaPayTransRVO selectAlphaPayReqAuthByOrdId(String ordId);
    /**
     * 알파페이 인증 완료시 필요한 데이터 저장
     *
     * @param
     * @return
     * @exception
     */
    int insertAlphaPayReqAuth(TempOrderSaveSVO svo);

    /**
     * 알파페이 결제 가능여부(이니시스장애대응)
     *
     * @param
     * @return
     * @exception
     */
    String selectInicisAlphaPayPssYN();

    /**
     * 알파페이 결제 가능여부
     *
     * @param
     * @return
     * @exception
     */
    String selectAlphaPayPssYN();

    /**
     * 마이페이지에 설정된 알파페이 현금영수증 정보 조회
     *
     * @param
     * @return
     * @exception
     */
    AlphaPayCustomerInfoRVO selectAlphaPayCashReceipt(String cstId);

    /**
     * 보유 쿠폰 조회
     * @param svo
     * @return
     */
    List<OrderCouponRVO> getTempOrderCouponList(ProductSVO  svo);

    /**
     * 쿠폰 사용 가능한지 조회 (쿠폰금액 위변조체크시 필요)
     *
     * @param
     * @return
     * @exception
     */
    TempOrderCouponRVO selectMyCouponUsePossibleCheck(TempOrderMyCouponSVO svo);

    /**
     * 임직원 리셀링방지를 위한 주문제한수량 체크
     *
     * @param
     * @return
     * @exception
     */
    OrderLimitProductRVO getExempOrderLimitProduct(OrderLimitProductSVO svo);

    /**
     * 알파페이 중복거래체크
     *
     * @param
     * @return
     * @exception
     */
    Map<String, String> selectDupOrderYn(String orderId);
    
    /**
     * 주문서페이지 옵션변경처리(임시주문테이블 상품속성ID변경)
     * @param svo
     * @return
     */
    int updateOrdDtlPrdUntSeq(TempOrderSVO svo);

    /**
     * 주문서페이지 옵션변경처리(임시재고테이블 상품속성ID변경)
     * @param svo
     * @return
     */
    int updateOrdStockPrdUntSeq(TempOrderSVO svo);
    
    /**
     * KSHOPSR-13397 무형상품 제3자 정보제공동의 대상 복수 협력사 노출
     * @param prdId
     * @return
     */
    TempOrderInfoPrvsAgreeVO selectConsultingInfoPrvsAgree(String prdId);

    /**
     * KSHOPSR-15725 주문서페이지 결제수단 프로모션 관리
     * @return
     */
    List<OrderPayMnsBenefitRVO> selectOrderPayMnsBenefitList();

    /**
     * KSHOPSR-16965 통관번호 마스킹 처리
     * @return
     */
    String selectUserIndvIhrtCuclMark(@Param("cstId") String cstId);


    MypageOrderRVO selectTmpOrdSeq(String ordId);

    String selectReOrderSheetType(String tmpOrdSeq);

    Map<String, Object> selectGiftiShowDefaultImg(String cstId);

    int selectCurrTempOrderSeq(String ordId);

    String selectWebMmbrId(String cstId);
}

