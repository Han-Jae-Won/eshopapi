package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.appCard.AppCardListRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListSVO;

public interface AppCardPayService {
	/**
	 * 앱 카드 리스트 조회 (간편결제 카드사, 기등록된 카드사)
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	AppCardListRVO getPayCardList(AppCardListSVO svo) throws RestException;
	
	/**
	 * 앱 카드 삭제 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	boolean deletePayCard(AppCardListSVO svo) throws RestException;
	
}
