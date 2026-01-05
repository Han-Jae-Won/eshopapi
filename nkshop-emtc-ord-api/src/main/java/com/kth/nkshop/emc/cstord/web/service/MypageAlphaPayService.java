package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.alphaPay.*;
import com.kth.nkshop.emtc.domain.common.RestResponse;

public interface MypageAlphaPayService {

	// 회원 상태 조회
	AlphaPayCustomerInfoRVO searchAlphaPayUserInfo(AlphaPaySchMemSVO svo) throws RestException;

	// 결제 수단 조회
	AlphaPayPayinfosRVO searchPayInfos(String wpayUserKey, String payMethod) throws RestException;

	// 알파페이 결제정보 수정
	RestResponse<?> saveAlphaPayCtl(AlphaPayCtlSVO svo) throws RestException;

	// 알파페이 결제정보 삭제
	RestResponse<?> delPayInfo(AlphaPayCtlSVO svo) throws RestException;

	// 알파페이 해지
	RestResponse<?> withdrawal(AlphaPayCtlSVO svo) throws RestException;

	// 대표 결제 수단 설정/해지
	RestResponse<?> setReqPay(AlphaPayMajSVO svo) throws RestException;

	// 알파페이 결제정보 등록
	RestResponse<?> regAlphaPayCtl(AlphaPayCtlSVO svo) throws RestException;

	/* BrandPay */
	// 알파페이 가입 여부 확인
	AlphaPayCstCtlVO selectAlphaPayUserInfo(AlphaPayCstCtlVO svo) throws Exception;

	// 결제수단 조회
	AlphaPayMethodRVO orderByMnsList(AlphaPayCommonSVO mnsSVO) throws Exception;

	// 알파페이 장애대응
	String getAlphaPayPssYN(String svo) throws Exception;
}
