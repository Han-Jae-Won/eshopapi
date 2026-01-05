package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.alphaPay.*;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;


/**
* 주문서페이지에서 사용하는 알파페이
*
* @author mih
* @since 2022. 4. 7.
* @version 1.0.0
* @see
*
* <pre>
* << 개정이력(Modification information) >>
*
* 수정일                          수정자               수정내용
* ------------- --------- ------------
* 2022. 4. 7.      mih    최초작성
* </pre>
*/

public interface AlphaPayService {
	/**
	 * 주문서 페이지에서 알파페이 결제수단 리스트 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	OrderAlphaPayPayInfosRVO getAlphaPayList(OrderAlphaPayPayInfosSVO svo) throws RestException;

	/**
	 * 퀵결제 인증시 필요한 정보 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	TempOrderSaveSVO getQuickPayInfo(OrderSheetSVO svo, boolean checkLogin) throws RestException;

	/**
	 * 미동의 약관 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	List<AlphaPayTermsRVO> terms(AlphaPayTermsSVO svo) throws RestException;

	/**
	 * 약관동의
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayAgreeRVO agree(AlphaPayAgreeSVO svo) throws RestException;

	/**
	 * 브랜드페이 회원가입
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayCstCtlVO customerJoin(AlphaPayCstCtlVO svo) throws RestException;

	/**
	 * AccessToken 발급
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayAccessTokenRVO accessToken(AlphaPayAccessTokenSVO svo) throws RestException;

	/**
	 * SecretKey를 이용한 결제수단 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayMethodRVO methodsSecretKey(AlphaPayCommonSVO svo) throws RestException;

	/**
	 * 결제승인
	 */
	AlphaPayPaymentRVO paymentConfirm(AlphaPayPaymentSVO svo) throws RestException;

	/**
	 * 결제취소
	 */
	AlphaPayPaymentRVO paymentCancel(AlphaPayCancleSVO svo) throws RestException;

	/**
	 * 대표 결제수단 저장
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayMnsCtlVO mnsSave(AlphaPayMnsCtlVO svo) throws RestException;

	/**
	 * 대표 결제수단 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayMnsCtlVO mnsInfo(AlphaPayMnsCtlVO svo) throws RestException;

	/**
	 * 원터치 결제 사용 여부 변경
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayCstCtlVO toggleOneTouchPay(AlphaPayCstCtlVO svo) throws RestException;

	/**
	 * 생체인증 사용 여부 변경
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayCstCtlVO bioCrtfUseYn(AlphaPayCstCtlVO svo) throws RestException;

	/**
	 * 회원 탈퇴 처리
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayWithdrawRVO customerRemove(AlphaPayCommonSVO svo) throws RestException;

	/**
	 * 카드 결제수단 삭제
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayCardRVO cardRemove(AlphaPayCommonSVO svo) throws RestException;

	/**
	 * 계좌 결제수단 삭제
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayBankAccountRVO accountRemove(AlphaPayCommonSVO svo) throws RestException;

	/**
	 * 카드 혜택 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayCardPromotionRVO promotionCards(AlphaPayCommonSVO svo) throws RestException;

	/**
	 * 현금영수증 발급 설정
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayCstCtlVO saveCashReceipt(AlphaPayCstCtlVO svo) throws RestException;

	/**
	 * 알파페이 키 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayGetKeyRVO getAlphaPayKey(AlphaPayGetKeySVO svo) throws RestException;

	/**
	 * 알파페이 Mid로 키 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	Map<String, String> getAlphaPayKeyForMid(String mid) throws RestException;

	/**
	 * 기존 알파페이 가입자 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayCustomerInfoRVO getAlphaPayCtl(AlphaPaySchMemSVO svo) throws RestException;

	/**
	 * 브랜드페이 회원 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayCstCtlVO getBrandPayCtl(AlphaPayCstCtlVO svo) throws RestException;

	/**
	 * 중복거래체크
	 *
	 * @param
	 * @return
	 * @exception
	 */
	String dupOrderChk(String orderId) throws RestException;
}
