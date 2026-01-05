package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.appCard.AppCardListRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayCancelRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayCancelSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayTransRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayTransSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardTIDRVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;

public interface AppCardPayService {
	/**
	 * 간편결제 카드사, 기등록된 카드사 목록 조회 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	AppCardListRVO getPayCardList(AppCardListSVO svo) throws RestException;
	
	/**
	 * 간편결제거래번호(TID)발급요청
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	AppCardTIDRVO getMakeTID(TempOrderSaveSVO tempOrderSaveSVO, PgMidInfoRVO pgMidInfoRVO) throws RestException;
	
	/**
	 * 앱카드 결제 인증완료
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	AppCardPayTransRVO appCardPayAuthResult(AppCardPayTransSVO appCardPayTransSVO) throws RestException;
	
	/**
	 * 앱카드 결제 승인요청
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	AppCardPayTransRVO appCardPayReturnTrans(AppCardPayTransSVO appCardPayTransSVO) throws RestException;
	
	/**
	 * 앱카드 결제 취소 요청
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	AppCardPayCancelRVO appCardPayCancel(AppCardPayCancelSVO appCardPayTransSVO) throws RestException;

	/**
	 * 앱카드 삭제
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	boolean deletePayCard(AppCardListSVO svo) throws RestException;
}
