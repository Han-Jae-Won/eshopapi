package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.cst.auth.OasisAlphaLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.OasisAlphaLinkSVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaSVO;

public interface OasisAlphaService {
	
	/**
	 * 오아시스알파 연동 해제
	 * 
	 * @param OasisAlphaLinkSVO
     * @return OasisAlphaLinkRVO
     * @throws RestException
	 * */
	OasisAlphaLinkRVO deleteOasisAlphaLink(OasisAlphaLinkSVO oasisAlphaLinkSVO) throws RestException;
	
	/**
	 * GW 오아시스알파 회원 여부 조회 
	 * 
	 * @param OasisAlphaSVO
     * @return OasisAlphaRVO
     * @throws RestException
	 * */
	OasisAlphaRVO checkOasisAlphaJoinYn(OasisAlphaSVO oasisAlphaSVO) throws RestException;
	
	/**
	 * GW 오아시스알파 회원 연동 해제 
	 * 
	 * @param OasisAlphaSVO
     * @return OasisAlphaRVO
     * @throws RestException
	 * */
	OasisAlphaRVO clearOasisAlphaJoin(OasisAlphaSVO oasisAlphaSVO) throws RestException;
	
	/**
	 * 오아시스알파 로그인 연동
	 * 
	 * @param OasisAlphaSVO
     * @return OasisAlphaRVO
     * @throws RestException
	 * */
	boolean joinOasisAlpha(OasisAlphaLinkSVO oasisAlphaLinkSVO) throws RestException;
}
