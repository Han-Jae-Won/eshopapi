package com.kth.nkshop.emtc.cstord.api.service;

import java.util.List;
import java.util.Map;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.ord.order.*;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderInfoRVO;
import com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderChangeCstIdSVO;
import com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderSearchRVO;
import com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderSearchSVO;

public interface TempOrderService {
    /**
     * 주문서 진입전 임시 주문서에 상품 등록하기
     *
     * @param tempOrderMastSVO
     * @return
     * @throws RestException
     */
    Integer addTempOrder(TempOrderMastSVO tempOrderMastSVO) throws RestException;

    /**
     * 기 생성한 임시 주문을 삭제하고 꾸미기 데이터 적용한 임시 주문을 신규 등록
     *
     * @param tempOrderMastSVO
     * @return
     * @throws RestException
     */
    Integer addTempOrderGiftishow(TempOrderMastSVO tempOrderMastSVO) throws RestException;

    /**
     * 주문서에서 비회원이 로그인시 회원 아이디로 변경 처리
     * @param tempOrderMastSVO
     * @return
     * @throws RestException
     */
    boolean modifyTempOrderChangeCstId(TempOrderChangeCstIdSVO tempOrderMastSVO) throws RestException;

    /**
     * 주문 제한 상품 초과 여부 체크 데이타
     * @param ordSvo
     * @return
     * @throws RestException
     */
    OrderLimitProductRVO getOrderLimitProduct (OrderLimitProductSVO ordSvo) throws RestException;

    /**
     * 주문서 페이지 데이타 조회
     *
     * @param orderSheetSVO
     * @return
     * @throws RestException
     */
    OrderSheetRVO getTempOrder(OrderSheetSVO orderSheetSVO) throws RestException;


    /**
     * 주문서 금액 데이타 조회
     *
     * @param orderSheetSVO
     * @return
     * @throws RestException
     */
    OrderSheetRVO findOrderSheetAmt(OrderSheetSVO orderSheetSVO) throws RestException;

    /**
     * 할인 정보 저장
     *
     * @param addVo
     * @return
     * @throws RestException
     */
    Boolean createTempOrderDscInfo(OrderSheetRVO addVo) throws RestException;
    
    /**
     * 할인 적용된 장바구니 상품리스트
     * 
     * @param ordTempList
     * @param orderSVO
     * @return
     * @throws RestException 
     */
    List<TempOrderSearchRVO> getTempOrderPrdListIncDscAmt (TempOrderSearchSVO ordSvo) throws RestException;
    
    /**
     * 적용된 쿠폰 저장
     * 
     * @param saveCpnVo
     * @return
     * @throws RestException 
     */
    Boolean insertTempOrderCouponInfo(TempOrderCouponSVO saveCpnVo) throws RestException;

    List<String> findOrderPrdIds(int tmpOrdSeq) throws RestException;

    /**
     * 주문서 할부 개월수 조회
     * @param orderInttMmsSVO
     * @return
     * @throws RestException
     */
    List<OrderInttMmsCardCodeRVO> findOrderInttMms(OrderInttMmsSVO orderInttMmsSVO) throws RestException;
    
    Boolean checkIndvIhrtCuclMark(TempOrderSaveSVO svo) throws RestException;

	void getProductPrice(EmcOrderBasicDetailRVO svo) throws RestException;

	int selectTempPresentOrderYn(String tmpOrdSeq) throws RestException;

    PresentOrderInfoRVO selectTmpPresentOrderInfo(String tmpOrdSeq) throws RestException;

    CustomerDeliveryAddressDetailRVO selectTmpOrderDelivery(int tmpOrdSeq) throws RestException;
    
    /**
	 * 사용가능한 중복 쿠폰 조회 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	OrderSheetRVO applyDupCouponList(TempOrderSelectCouponSVO svo) throws RestException;
    /**
     * 상품 별 적용 가능한 쿠폰 = 소유 쿠폰 리스트 - 제외 쿠폰 리스트 
     */
    ProductWithRelevantInfoRVO getCpnInfoByPrd(ProductSVO svo) throws RestException;
    
    /**
     * 쿠폰 금액 위변조 체크 
     * 
     * @param 
     * @return 
     * @exception
     */
    List<TempOrderCouponRVO> getMyCouponUsePossibleCheck(TempOrderCouponSVO svo) throws RestException;

    /**
     * 임직원 리셀링방지를 위한 주문제한수량 체크 
     * 
     * @param 
     * @return 
     * @exception
     */
	OrderLimitProductRVO getExempOrderLimitProduct(OrderLimitProductSVO ordSvo) throws RestException;

	/**
	 * KSHOPSR-9229 주문서페이지 옵션변경처리
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	boolean modifyPrdOption(TempOrderSVO svo) throws RestException;
	
	/**
	 * KSHOPSR-14637 기존 함수를 공통으로 사용하도록 인터페이스에 추가
	 * @param rvo
	 * @return
	 */
	List<String> getProductPaymentPSSList(ProductPaymentPSSRVO rvo);

    String getReOrderSheetType(TempOrderSVO svo) throws RestException;

    boolean checkPLCYWebMmbrId(TempOrderMastSVO tempOrderMastSVO);
}
