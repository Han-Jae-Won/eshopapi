package com.kth.nkshop.emc.cstord.web.util;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.UUID;

import org.apache.commons.codec.binary.Hex;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.icert.comm.secu.IcertSecuManager;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.cst.auth.KMCAuthInfoRVO;

public class KMCUtil {

	private static Logger logger = LoggerFactory.getLogger(KMCUtil.class);

	public static final String EXTEND_VAR = "0000000000000000";

	public static final String certNumGen() {
		String uuid = UUID.randomUUID().toString();
		String certNum = DateUtil.toDateString(DateUtil.TYPE_TO_MILLI_COUNT);

		// Initialize an encryption key and an initial vector.
		MessageDigest digest;
		try {
			digest = MessageDigest.getInstance("SHA-256");

			byte[] salt = new byte[16];
			new SecureRandom().nextBytes(salt);
			digest.update(salt);

			byte[] bytes = digest.digest((uuid + certNum).getBytes(StandardCharsets.UTF_8));

			// MD5를 사용하던 이전코드 호환성(32자리 길이)을 위해 앞부분을 잘라 반환
			return Hex.encodeHexString(bytes).substring(0, 32).toUpperCase();
		}
		catch (NoSuchAlgorithmException e) {
			logger.error(e.getMessage());
		}
		return uuid;
	}
	
	/**
	 * KMC 본인인증을 위한 암호화 데이터 
	 * @param cpid KMC CP ID
	 * @param urlCode URL 코드
	 * @param authCode 인증방식 (M:모바일)
	 * @return
	 */
	public static String getKMCCert(String cpid, String urlCode, String authCode,String memId, String seqNo, String selectCustNo) {
		// KMC 암호화 모듈을 이용해서 암호화를 진행한다.
		StringBuilder sb = new StringBuilder();
		sb.append(cpid);
		sb.append("/");
		sb.append(urlCode);
		sb.append("/");
		sb.append(certNumGen());
		sb.append("/");
		sb.append(DateUtil.toDateString("yyyyMMddHHmmss"));
		sb.append("/");
		sb.append(authCode);
		sb.append("/");
		// birthDay
		sb.append("/");
		// gender
		sb.append("/");
		// name
		sb.append("/");
		// phoneNo
		sb.append("/");
		// phoneCorp
		sb.append("/");
		// nation
		sb.append("/");
		// plusInfo 추가 파라미터.
		sb.append(memId);
		sb.append(",");
		sb.append(seqNo);
		sb.append(",");
		sb.append(selectCustNo);
		
		sb.append("/");
		sb.append(KMCUtil.EXTEND_VAR);
		
		String encCert = encrypt(sb.toString());
		return encCert;
	}
	
	/**
	 * KMC의 암호화 알고리즘으로 암호화한다.
	 * 
	 * @param value 암호화 하려는 값.
	 */
	public static final String encrypt(String value) {
		// 01. 한국모바일인증(주) 암호화 모듈 선언
		IcertSecuManager seed = new IcertSecuManager();

		logger.debug("Cert Value:: {}", value);

		// 02. 1차 암호화 (tr_cert 데이터변수 조합 후 암호화)
		String encCert = seed.getEnc(value, "");
		logger.debug("KMC Enc Cert : {}", encCert);

		// 03. 1차 암호화 데이터에 대한 위변조 검증값 생성 (HMAC)
		String hmacMsg = seed.getMsg(encCert);
		logger.debug("Hmac Msg : {}", hmacMsg);

		// 04. 2차 암호화 (1차 암호화 데이터, HMAC 데이터, extendVar 조합 후 암호화)
		return seed.getEnc(encCert + "/" + hmacMsg + "/" + EXTEND_VAR, "");
	}

	/**
	 * KMC의 암호화 알고리즘으로 복호화한다.
	 * 
	 * @param key 복화화키.
	 * @param cert 암호화값.
	 * @return 복호화 값.
	 * @throws ForgeryException
	 * @throws CipherException
	 */
	public static final KMCAuthInfoRVO decrypt(String key, String value)
			throws ForgeryException {
		// 한국모바일인증(주) 암호화 모듈 선언
		IcertSecuManager seed = new IcertSecuManager();

		// 1차 복호화 (요청번호를 이용해 복호화)
		String modifiedValue = seed.getDec(value, key);
		logger.debug("08. cert: {}", modifiedValue);

		int inf1 = modifiedValue.indexOf("/", 0);
		int inf2 = modifiedValue.indexOf("/", inf1 + 1);

		// 암호화된 통합 파라미터
		String encPara = modifiedValue.substring(0, inf1);

		// 암호화된 통합 파라미터의 Hash값
		String encMsg1 = modifiedValue.substring(inf1 + 1, inf2);

		// 1차 복호화 데이터에 대한 위변조 검증값 검증
		// 암호화된 통합 파라미터의 Hash값 비교를 위한 Hash값
		String encMsg2 = seed.getMsg(encPara);
		if (!encMsg2.equals(encMsg1)) {
			throw new ForgeryException("KMC 암호화 값 위/변조가 발생.");
		}
		return parsing(seed, key, seed.getDec(encPara, key));
	}

	/**
	 * KMC에서 본인 인증값을 복호화한 값을 파싱한다.
	 * 
	 * @param key 복호화 키값.
	 * @param data KMC 라이브러리로 2차 복호화한 값.
	 * @return
	 */
	private static final KMCAuthInfoRVO parsing(IcertSecuManager seed,
			String key, String data) {
		logger.debug("parsing: {}", data);
		KMCAuthInfoRVO info = new KMCAuthInfoRVO();
		String[] tokens = data.split("/");
		for (int i = 0; i < tokens.length; i++) {
			String value = tokens[i];
			if (StringUtil.isEmpty(value)) {
				logger.debug("NULL Or isEmpty: {}", i);
				value = "";
			}
			logger.debug(value);
			switch (i) {
			case 1: // 요청일시
				info.setDate(value);
				break;
			case 2: // 연계정보(CI)
				info.setCiscrHash(seed.getDec(value, key));
				break;
			case 3: // 휴대폰번호
				info.setPhoneNo(value);
				break;
			case 4: // 이통사 (SKY:SKY텔레콤, KTF:KT, LGT:LG U+)
				info.setPhoneCorp(value);
				break;
			case 5: // 생년월일
				info.setBirthDay(value);
				break;
			case 6: // 성별 (1:남성 2:여성, 3:정보없음)
				if ("0".equals(value)) {
					info.setGender(1);
				}
				else if ("1".equalsIgnoreCase(value)) {
					info.setGender(2);
				}
				else {
					info.setGender(3);
				}
				break;
			case 7: // 내,외국인 구분 (0:내국인, 1:외국인)
				info.setNation(NumberUtils.toInt(value, 0));
				break;
			case 8: // 성명
				info.setName(value);
				break;
			case 9: // 인증결과값 (Y:성공, N:실패, F:오류)
				info.setResult(value);
				break;
			case 10: // 본인인증 방식 (M:휴대폰인증)
				info.setCertMet(value);
				break;
			case 11: // 이용자 IP주소정보
				info.setIp(value);
				break;
			case 12: // 14세 미만 성명 정보
				// 14세 미만의 이름이 있으면 이름을 변경한다.
				// if (value != null && "".equals(value)) {
				if (StringUtil.isNotEmpty(value)) {
					logger.debug("14세 미만의 이름이 있으면 이름을 변경");
					info.setName(value);
				}
				break;
			case 13: // 생년월일(14세 미만)
				// 14세 미만의 생일이 있으면 생일을 변경한다.
				if (StringUtil.isNotEmpty(value)) {
					logger.debug("14세 미만의 생일이 있으면 생일을 변경");
					info.setBirthDay(value);
				}
				break;
			case 14: // 14세 미만 성별 정보
				// 14세 미만의 성별이 있으면 성별을 변경한다.
				// 성별 (1:남성 2:여성, 3:정보없음)
				if (StringUtil.isNotEmpty(value)) {
					logger.debug("14세 미만의 성별이 있으면 성별을 변경");
					if ("0".equals(value)) {
						info.setGender(1);
					}
					else if ("1".equalsIgnoreCase(value)) {
						info.setGender(2);
					}
					else {
						info.setGender(3);
					}
				}
				break;
			case 15: // 14세 미만 내/외국인 정보
				// 14세 미만의 내/외국인 정보가 있으면 내/외국인 정보를 변경한다.
				if (StringUtil.isNotEmpty(value)) {
					logger.debug("14세 미만 내/외국인 정보를 변경");
					info.setNation(NumberUtils.toInt(value, 0));
				}
				break;
			case 16: // Member ID
				String[] plusinfo = value.split(", ");
				
				if (plusinfo.length > 0  && StringUtil.isNotEmpty(plusinfo[0])) {
					info.setPageFlag(plusinfo[0]);
				}
				if (plusinfo.length > 1  &&StringUtil.isNotEmpty(plusinfo[1])) {
					info.setCstId(plusinfo[1]);
				}
				if (plusinfo.length > 2  &&StringUtil.isNotEmpty(plusinfo[2])) {
					info.setCustInfo(plusinfo[2]);
				}
				
				break;
			case 17: // Unique한 식별자(웹사이트 기준)
				info.setDiscrHash(seed.getDec(value, key));
				break;
			default:
				logger.error("no case");
			}
		}
		logger.debug("INFO: {}", info.toString());
		return info;
	}
}