package com.kth.nkshop.emc.cstord.web.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayCommonSVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayMethodRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliverFeeSumRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.AccountCheckSVO;
import com.kth.nkshop.emtc.domain.ord.order.*;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderInfoRVO;
import com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderChangeCstIdSVO;

import javax.servlet.http.HttpServletRequest;

public interface OrderSheetService {
    /**
     * 임시 주문서에 상품 저장
     *
     * @param tempOrderMastSVO
     * @return
     * @throws RestException
     */
    HashMap<String, Object> addTempOrder(TempOrderMastSVO tempOrderMastSVO) throws RestException;

    /**
     * 기 생성한 임시 주문을 삭제하고 꾸미기 데이터 적용한 임시 주문을 신규 등록 후 주문서 페이지로 이동한다.
     *
     * @param tempOrderMastSVO
     * @return
     * @throws RestException
     */
    HashMap<String, Object> addTempOrderGiftishow(TempOrderMastSVO tempOrderMastSVO) throws RestException;

    /**
     * 주문서 상품 조회
     *
     * @param orderSheetSVO
     * @return
     * @throws RestException
     */
    OrderSheetRVO getOrderSheet(OrderSheetSVO orderSheetSVO, Boolean isLogin, StaticUrlManager staticUrlManager) throws RestException;
    
    /**
     * 쿠폰 저장
     *
     * @param couponSVo, cpnList
     * @return
     * @throws RestException
     */
    boolean insertTempOrderCouponList(TempOrderCouponSVO couponSVo, List<TempOrderCouponRVO> cpnList) throws RestException;


    /**
     * 주문서에서 비회원이 로그인시 회원 아이디로 변경 처리
     * @param svo
     * @return
     * @throws RestException
     */
    boolean modifyTempOrderChangeCstId(TempOrderChangeCstIdSVO svo) throws RestException;

    /**
     * 주문서 금액 조회
     *
     * @param orderSheetSVO
     * @return
     * @throws RestException
     */
    OrderSheetRVO findOrderSheetAmt(OrderSheetSVO orderSheetSVO, Boolean isLogin, String isEc) throws RestException;

    /**
     * 배송비 조회
     *
     * @param deliveryFeeSVO
     * @return
     * @throws RestException
     */
    DeliverFeeSumRVO findDeliveryFeeSumList(DeliveryFeeSVO[] deliveryFeeSVO) throws RestException;


    /**
     * 주문서 할부 개월수 조회 (장기 무이자 프로모션)
     * @param orderInttMmsSVO
     * @return
     * @throws RestException
     */
    List<OrderInttMmsCardCodeRVO> findOrderInttMms(OrderInttMmsSVO orderInttMmsSVO) throws RestException;
    
    /**
     * 비회원 환불계좌 인증하기
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#accountCheck(com.kth.nkshop.emtc.domain.ord.inipay.AccountCheckSVO)
     */
    RestResponse<?> accountCheck(AccountCheckSVO accountCheckSVO, HttpServletRequest request) throws RestException;
    
    /**
     * 주문서 개인통관부호 조회
     *
     * @param CustomerSVO
     * @return
     * @throws RestException
     */
    RestResponse<?> checkIndvIhrtCuclMark(CustomerSVO svo) throws RestException;
    
    /**
     * 선물하기 임시주문서 생성
     * 
     * @param 
     * @return 
     * @exception
     */
    HashMap<String, Object> presentAddTempOrder(TempOrderMastSVO tempOrderMastSVO) throws RestException;

    /**
     * 임시주문서 선물하기 여부 
     *
     * @param
     * @return
     * @exception
     */
    boolean isPresentTempOrder(String tmpOrdSeq) throws RestException;

    /**
     * 임시주문서 선물하기 정보 조회 
     *
     * @param
     * @return
     * @exception
     */
    PresentOrderInfoRVO getTmpPresentOrderInfo(int tmpOrdSeq) throws RestException;

    /**
     * 임시주문서 배송지 정보 조회 
     *
     * @param
     * @return
     * @exception
     */
    CustomerDeliveryAddressDetailRVO getTmpOrderDelivery(int tmpOrdSeq) throws RestException;
    
    /**
     * 쿠폰 자동 적용 
     */
    void setAutoCouponAmt(OrderSheetRVO orderSheetRVO, int tmpOrdSeq) throws RestException;


    /**
     * 쿠폰 자동 적용 (DB 적재 없이)
     */
    void setOnlyAutoCouponAmt(OrderSheetRVO orderSheetRVO, int tmpOrdSeq) throws RestException;


    /**
     * 적용가능한 중복 쿠폰리스트 
     * 
     * @param 
     * @return 
     * @exception
     */
    OrderMyDupCouponListRVO applyDupCouponList(TempOrderSelectCouponSVO svo) throws RestException;
    
    /**
     * 주문서페이제어서 쿠폰선택 시 금액위변조 및 사용가능한 쿠폰인지 체크후 저장 처리 
     * 
     * @param 
     * @return 
     * @exception
     */
    boolean setMyCouponUsePossibleCheckSave(TempOrderCouponSVO couponSVo) throws RestException;

    /**
     * 주문서 대표결제수단 상위 정렬 후 반환
     *
     * @param
     * @return
     * @exception
     */
    List<Map<String, Object>> orderByMnsListOrder(AlphaPayCommonSVO svo) throws RestException;
    
    /**
     * KSHOPSR-9229 주문서페이지에서 옵션변경 처리
     * @param svo
     * @return
     * @throws RestException
     */
    boolean modifyPrdOption(TempOrderSVO svo) throws RestException;


    HashMap<String, Object> getReOrderSheetType(TempOrderSVO svo) throws RestException;
}
