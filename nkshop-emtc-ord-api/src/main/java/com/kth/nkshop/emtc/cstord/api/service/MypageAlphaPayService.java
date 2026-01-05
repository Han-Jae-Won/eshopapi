package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.alphaPay.*;

public interface MypageAlphaPayService {
	/**
	 * 알파페이 회원정보 확인
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	AlphaPayCustomerInfoRVO searchAlphaPayUserInfo(AlphaPaySchMemSVO svo) throws RestException;
	
	/**
	 * 알파페이 결제정보 리스트 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	AlphaPayPayinfosRVO searchPayInfos(AlphaPayPayinfosSVO svo) throws RestException;
	
	/**
	 * 알파페이 회원서비스 해지
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	boolean withdrawal(AlphaPayCtlSVO svo) throws RestException;
	
	/**
     * 결제정보 삭제
     * 
     * @param AlphaPayCtlSVO
     * @return 
     * @throws RestException
     */
    boolean delPayInfo(AlphaPayCtlSVO svo) throws RestException;
    
    /**
     * 결제 승인 요청
     * 
     * @param AlphaPayPayReqApplSVO
     * @return AlphaPayPayReqApplRVO
     * @throws RestException
     */
    AlphaPayPayReqApplRVO payReqAppl(AlphaPayPayReqApplSVO alphaPayPayReqApplSVO) throws RestException;
    
    /*  주 결제수단 설정 */
    boolean setReqPay(AlphaPayMajSVO alphaPayMajSVO) throws RestException;
    
    /* 알파페이 결제정보 관리 수정 */
    boolean updateAlphaPayCtl(AlphaPayCtlSVO svo) throws RestException;
    
    /* 알파페이 결제정보 관리 등록 */
    boolean insertAlphaPayCtl(AlphaPayCtlSVO svo) throws RestException;


	/* BrandPay */

	/**
	 * 알파페이 가입 여부 확인
	 */
	AlphaPayCstCtlVO selectAlphaPayUserInfo(AlphaPayCstCtlVO svo) throws RestException;
}
