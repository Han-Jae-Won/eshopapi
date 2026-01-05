package com.kth.nkshop.emtc.cstord.api.service;

import java.security.NoSuchAlgorithmException;

import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.EncoderException;
import com.kth.nkshop.emc.common.exception.CipherException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.KMCCheckAuthNumberSVO;
import com.kth.nkshop.emtc.domain.cst.auth.KMCRVO;
import com.kth.nkshop.emtc.domain.cst.auth.KMCReRequestAuthSVO;
import com.kth.nkshop.emtc.domain.cst.auth.KMCRequestAuthSVO;

public interface KMCAuthService {

	/**
	 * 핸드폰 본인 인증을 요청한다.
	 * @param encValue Gateway 암호화를 이용한 암호화값.
	 * @return 본인 인증 결과값.
	 * @throws DecoderException
	 * @throws CipherException
	 * @throws EncoderException
	 * @throws NoSuchAlgorithmException
	 */
    RestResponse<KMCRVO> phoneAuth(KMCRequestAuthSVO kmcRequestAuthSVO) throws RestException, NoSuchAlgorithmException, CipherException, EncoderException;

	/**
	 * SMS 인증키 확인을 요청한다.
	 * @param encValue Gateway 암호화를 이용한 암호화값.
	 * @return SMS 인증 결과값.
	 * @throws CipherException
	 * @throws DecoderException
	 * @throws EncoderException
	 * @throws NoSuchAlgorithmException
	 */
    RestResponse<KMCRVO> smsAuth(KMCCheckAuthNumberSVO kmcCheckAuthNumberSVO) throws RestException, DecoderException,
			CipherException, NoSuchAlgorithmException, EncoderException;

	/**
	 * SMS 인증 재전송을 요청한다.
	 * @param encValue Gateway 암호화를 이용한 암호화값.
	 * @return SMS 인증 결과값.
	 * @throws CipherException
	 * @throws DecoderException
	 * @throws EncoderException
	 * @throws NoSuchAlgorithmException
	 */
    RestResponse<KMCRVO> smsRetry(KMCReRequestAuthSVO kmcReRequestAuthSVO) throws RestException, DecoderException,
			CipherException, NoSuchAlgorithmException, EncoderException;

}
