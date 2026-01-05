package com.kth.nkshop.emc.dsp.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlBrdRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlBrdSchdListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlBrdSchdSecondListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlBrdStatusRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlSchdInfoListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlWebPlayerBrdInfo;
import com.kth.nkshop.emtc.domain.mobilelive.request.MlBrdSVO;

public interface MobileLiveService {
	/**
	 * 방송편성 리스트 조회 - 1차개발
	 * 
	 * @param selectDate
	 * @return
	 * @throws RestException
	 */
	RestResponse<MlBrdSchdListRVO> getBroadcastSchdList(String cstClsfCd, String device) throws RestException;
	
	/**
	 * 방송편성 리스트 조회 - 2차개발
	 * 
	 * @param selectDate
	 * @return
	 * @throws RestException
	 */
	RestResponse<MlBrdSchdSecondListRVO> getBroadcastSchdSecList(String cstClsfCd, String device) throws RestException;
	
	/**
	 * 웹플레이어 - 현재 방송정보 조회 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	RestResponse<MlWebPlayerBrdInfo> getWebPlayerCurrentBroadcastInfo() throws RestException;
	
	/**
	 * 방송편성 정보 조회(brdSchdId로 조회)
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	RestResponse<MlSchdInfoListRVO> getBroadcastInfo(String cstClsfCd, String device, String brdSchdId, String cstId) throws RestException;

	/**
	 * 현재 방송편성 정보 조회(sysdate로 조회)
	 * 
	 * @return
	 * @throws RestException
	 */
	RestResponse<MlBrdRVO> getCurrentBroadcastInfo(String cstClsfCd, String device) throws RestException;

	/**
	 * 방송상태 조회
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	RestResponse<MlBrdStatusRVO> getBroadcastStatus(MlBrdSVO svo) throws RestException;
	
	/**
	 * 방송편성 정보 조회(prdId로 조회)
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	RestResponse<MlBrdRVO> getBroadcastInfoByPrdId(String cstClsfCd, String device, String prdId) throws RestException;
}
