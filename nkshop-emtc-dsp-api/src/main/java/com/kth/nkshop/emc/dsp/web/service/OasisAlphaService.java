package com.kth.nkshop.emc.dsp.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaBroadcastInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaProductInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaSVO;

public interface OasisAlphaService {
	
	/**
	 * 오아시스알파 방송정보 조회
	 * 
	 * @param 
	 * @return OasisAlphaBroadcastInfoRVO
	 * @throws RestException
	 */
	RestResponse<OasisAlphaBroadcastInfoRVO> getOasisAlphaBroadcastInfo();
	
	/**
	 * 오아시스알파 상품정보 조회
	 * 
	 * @param OasisAlphaSVO
	 * @return OasisAlphaProductInfoRVO
	 * @throws RestException
	 */
	RestResponse<OasisAlphaProductInfoRVO> getOasisAlphaProductInfo(OasisAlphaSVO oasisAlphaSVO);
	
	/**
	 * 오아시스알파 회원여부 조회
	 * 
	 * @param OasisAlphaSVO
	 * @return OasisAlphaRVO
	 * @throws RestException
	 */
	RestResponse<OasisAlphaRVO> checkOasisAlphaJoinYn(OasisAlphaSVO OasisAlphaSVO) throws RestException;

}
