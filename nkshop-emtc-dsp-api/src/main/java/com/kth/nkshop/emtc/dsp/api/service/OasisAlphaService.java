package com.kth.nkshop.emtc.dsp.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaBroadcastInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaProductInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaSVO;

public interface OasisAlphaService {

	RestResponse<OasisAlphaBroadcastInfoRVO> getOasisAlphaBroadcastInfo() throws RestException;

	RestResponse<OasisAlphaProductInfoRVO> getOasisAlphaProductInfo(OasisAlphaSVO oasisAlphaSVO) throws RestException;

	RestResponse<OasisAlphaRVO> checkOasisAlphaJoinYn(OasisAlphaSVO oasisAlphaSVO) throws RestException;

}
