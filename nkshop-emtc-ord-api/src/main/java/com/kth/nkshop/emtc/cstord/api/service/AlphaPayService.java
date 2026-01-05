package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.alphaPay.*;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderMastSVO;

import java.util.List;
import java.util.Map;

public interface AlphaPayService {
	/**
	 * 퀵결제 가능여부 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	boolean getQuickPayPossibleYN(TempOrderMastSVO svo, Integer tmpOrdeSeq) throws RestException;

	/**
	 * 퀵결제 알파페이 정보 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	QuickAlphaPayInfoRVO getQuickPayPossibleInfo(TempOrderMastSVO svo) throws RestException;

	/**
	 * 알파페이 결제수단 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	OrderAlphaPayPayInfosRVO getAlphaPayList(AlphaPayPayinfosSVO svo) throws RestException;

	/**
	 * 알파페이 승인 요청
	 *
	 * @param
	 * @return
	 * @exception
	 */
	AlphaPayPayReqApplRVO alphaPayResultTrans(AlphaPayTransSVO alphaPayTransSVO) throws RestException;

	/* BrandPay */
	/**
	 * 미동의 약관조회
	 */
	List<AlphaPayTermsRVO> terms(AlphaPayTermsSVO svo) throws RestException;

	/**
	 * (06-10 수정전) 알파페이 회원가입
	 */
	//AlphaPayCstCtlVO termsAgree(AlphaPayAgreeSVO svo) throws RestException;

	/**
	 * 브랜드페이 AccessToken 발급
	 */
	AlphaPayAccessTokenRVO getAccessToken(AlphaPayAgreeSVO svo) throws RestException;

	/**
	 * 브랜드페이 약관동의
	 */
	AlphaPayAgreeRVO agree(AlphaPayAgreeSVO svo) throws RestException;

	/**
	 * 브랜드페이 AccessToken 발급 API
	 */
	AlphaPayAccessTokenRVO accessToken(AlphaPayAccessTokenSVO svo) throws RestException;

	/**
	 * 알파페이 회원가입
	 */
	AlphaPayCstCtlVO mergeBrndPayCtl(AlphaPayCstCtlVO svo) throws RestException;

	/**
	 * SecretKey를 이용한 결제수단 조회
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
	 */
	AlphaPayMnsCtlVO mnsSave(AlphaPayMnsCtlVO svo) throws RestException;

	/**
	 * 대표 결제수단 조회
	 */
	AlphaPayMnsCtlVO mnsInfo(AlphaPayMnsCtlVO svo) throws RestException;

	/* 대표결제수단 상위로 정렬 */
	AlphaPayMethodRVO orderByMnsList(AlphaPayCommonSVO svo) throws RestException;

	/* 주문서 대표결제수단 상위 정렬 후 반환 */
	List<Map<String, Object>> orderByMnsListOrder(AlphaPayCommonSVO svo) throws RestException;

	/**
	 * 원터치 결제 사용 여부 변경
	 */
	AlphaPayCstCtlVO toggleOneTouchPay(AlphaPayCstCtlVO svo) throws RestException;

	/**
	 * 생체인증 사용 여부 변경
	 */
	AlphaPayCstCtlVO bioCrtfUseYn(AlphaPayCstCtlVO svo) throws RestException;

	/**
	 * 회원 탈퇴 처리
	 */
	AlphaPayWithdrawRVO customerRemove(AlphaPayCommonSVO svo) throws RestException;

	/**
	 * 카드 결제수단 삭제
	 */
	AlphaPayCardRVO cardRemove(AlphaPayCommonSVO svo) throws RestException;

	/**
	 * 계좌 결제수단 삭제
	 */
	AlphaPayBankAccountRVO accountRemove(AlphaPayCommonSVO svo) throws RestException;


	/**
	 * 카드 혜택 조회
	 */
	AlphaPayCardPromotionRVO promotionCards(AlphaPayCommonSVO svo) throws RestException;

	/**
	 * 현금영수증 발급 설정
	 */
	AlphaPayCstCtlVO saveCashReceipt(AlphaPayCstCtlVO svo) throws RestException;

	/* 알파페이 키 조회 */
	AlphaPayGetKeyRVO getAlphaPayKey(AlphaPayGetKeySVO svo) throws RestException;

	/* 알파페이 Mid로 키 조회 */
	Map<String, String> getAlphaPayKeyForMid(String mid) throws RestException;

	/**
	 * 기존 알파페이 회원 조회
	 */
	AlphaPayCustomerInfoRVO getAlphaPayCtl(AlphaPaySchMemSVO svo) throws RestException;

	/**
	 * 브랜드페이 회원 조회
	 */
	AlphaPayCstCtlVO getBrandPayCtl(AlphaPayCstCtlVO svo) throws RestException;

	/**
	 * 알파페이 장애상태 조회
	 */
	String getAlphaPayPssYN(String svo) throws RestException;

	/**
	 * 알파페이 중복거래체크
	 */
	String dupOrderChk(String orderId) throws RestException;
}
