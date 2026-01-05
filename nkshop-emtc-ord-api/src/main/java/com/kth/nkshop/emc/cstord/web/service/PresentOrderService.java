package com.kth.nkshop.emc.cstord.web.service;

import java.util.List;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliveryDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoRVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentCardImageRVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentCardImageSVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentCardThemeRVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentCardThemeSVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderInfoRVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderPrdSVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderSVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderSummaryRVO;

public interface PresentOrderService {
	/**
	 * 선물주문 조회 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	PresentOrderInfoRVO getPresentOrderInfo(PresentOrderSVO svo) throws RestException;

	/**
	 * 배송지 입력시 배송가능한 주소인지 확인 - 추가배송비가 존재하거나, 배송불가지역 조회 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	RestResponse<?> checkPossibleDelivery(ChangeDeliveryDetailSVO deliverySVO) throws RestException;

	/**
	 * 선물 수락 처리 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	RestResponse<?> accept(PresentOrderDeliverySVO deliverySVO) throws RestException;
	
	/**
	 * 선물 거절 처리
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	RestResponse<?> refusal(MypageOrderClaimSVO svo) throws RestException;

	/**
	 * 상품 옵션정보 조회 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	ProductWithRelevantInfoRVO getProductInfo(ProductSVO svo) throws RestException;
	
	/**
	 * 상품 옵션정보 조회 - 배송비 정책 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	DeliveryFeeInfoRVO getDeliveryFeeInfo (ProductSVO svo) throws RestException;
	
	/**
	 * 선물하기 상품 판매 가능상태 조회 (옵션변경버튼 노출/미노출)
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	List<ProductWithRelevantInfoRVO> getPresentPrdStatus(ProductSVO svo) throws RestException;
	
	/**
	 * 선물하기 옵션 변경 처리 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	RestResponse<?> changeUntPrd(PresentOrderPrdSVO svo) throws RestException;

	/**
	 * 알림톡 재전송
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	int resendSms(PresentOrderSVO svo) throws RestException;
	
	/**
	 * 선물주문요약조회(사은품)
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	PresentOrderSummaryRVO getPresentOrderSummaryInfo(PresentOrderSVO svo) throws RestException;

	/**
	 * 선물하기 카드 테마 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	List<PresentCardThemeRVO> getPresentCardThemeList(PresentCardThemeSVO svo) throws RestException;

	/**
	 * 선물하기 카드 이미지 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	List<PresentCardImageRVO> getPresentCardImgList(PresentCardImageSVO svo) throws RestException;

	/**
     * 선물 하기 short url 조회 
     * 
     * @param 
     * @return 
     * @exception
     */
    String getPresentShortUrl(String ordId) throws RestException;

	/**
	 * SMS 템플릿 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	RestResponse<?> getSmsTemplate(PresentOrderSVO svo) throws RestException;

	/**
	 * 점유인증시 선물상태및 수신자 전화번호 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	PresentOrderInfoRVO getAuthPhoneNumber(PresentOrderSVO svo) throws RestException;
}
