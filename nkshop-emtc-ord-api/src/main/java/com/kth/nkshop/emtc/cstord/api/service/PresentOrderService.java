package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliveryDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO;
import com.kth.nkshop.emtc.domain.ord.present.*;

import java.util.List;


/**
* 선물주문 조회 
*
* @author mih
* @since 2021. 1. 20.
* @version 1.0.0
* @see
*
* <pre>
* << 개정이력(Modification information) >>
*
* 수정일                          수정자               수정내용
* ------------- --------- ------------
* 2021. 1. 20.      mih    최초작성
* </pre>
*/

public interface PresentOrderService {
	/**
	 * 선물 정보 조회 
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
	boolean checkPossibleDelivery(ChangeDeliveryDetailSVO deliverySVO) throws RestException;
	
	/**
	 * 선물 수락 처리
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	boolean accept(PresentOrderDeliverySVO deliverySVO) throws RestException;
	
	/**
	 * 선물 거절 처리
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	boolean refusal(MypageOrderClaimSVO svo) throws RestException;

	/**
	 * 선물하기 옵션 변경 처리 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	boolean changeUntPrd(PresentOrderPrdSVO svo) throws RestException;
	
	/**
	 * 알림톡/SMS 재전송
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
	 * 선물하기 Short Url 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	String getPresentShortUrl(String ordId) throws RestException;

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
	 * SMS 템플릿 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	SMSSendRVO getSmsTemplate(PresentOrderSVO svo) throws RestException;

	/**
	 * 점유인증시 선물상태및 수신자 전화번호 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	PresentOrderInfoRVO getAuthPhoneNumber(PresentOrderSVO svo) throws RestException;
}
