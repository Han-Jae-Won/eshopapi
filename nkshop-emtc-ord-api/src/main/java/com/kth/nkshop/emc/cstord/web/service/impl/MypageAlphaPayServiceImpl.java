/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emc.cstord.web.service.impl;

import java.net.URLEncoder;

import com.kth.nkshop.emtc.domain.alphaPay.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.encrypt.Sha256AlphaPayEncrypt;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.service.MypageAlphaPayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;

/**
 * [class 설명]
 *
 * @author choijinu
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.21.    choijinu        최초작성
 *      </pre>
 *
 * @since 2019.03.21.
 */
@Service("CstMypageAlphaPayServiceImpl")
public class MypageAlphaPayServiceImpl implements MypageAlphaPayService {

	private static final Logger LOG = LoggerFactory.getLogger(MypageAlphaPayServiceImpl.class);

	@Autowired
	private RestUtil restUtil;

	/* Api 호출 URL */
	@Value("${api.custord.url}")
	private String ordApiUrl;

	@Value("${web.mobile.domain}")
	private String mobileDomain;

	/* Alpha Pay */
	@Value("${alphapay.mid}")
    private String alphapay_mid;

    @Value("${alphapay.seed.key}")
    private String g_SEEDKEY;

    @Value("${alphapay.seed.iv}")
    private String g_SEEDIV;

    @Value("${alphapay.hash.key}")
    private String g_HASHKEY;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Override
	public AlphaPayCustomerInfoRVO searchAlphaPayUserInfo(AlphaPaySchMemSVO svo) throws RestException{
		AlphaPayCustomerInfoRVO rvo = new AlphaPayCustomerInfoRVO();

        try {
            RestResponse<AlphaPayCustomerInfoRVO> restResponse = ((ResponseEntity<RestResponse<AlphaPayCustomerInfoRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/pay/searchAlphaPayUserInfo", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), AlphaPayCustomerInfoRVO.class);
                LOG.debug("rvo : "+rvo.toString());
                LOG.debug("rvo.getWpayCstKey : "+rvo.getWpayCstKey());
                if("".equals(StringUtil.defaultString(rvo.getWpayCstKey()))){
                	this.createSignature(rvo, svo,  "memReg");
                } else {
                	this.createSignature(rvo, svo, svo.getSignatureType());
                }
                LOG.debug("rvo : "+rvo.toString());
                LOG.debug("rvo.getWpayCstKey : "+rvo.getWpayCstKey());
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return rvo;
	}

	@Override
	public AlphaPayPayinfosRVO searchPayInfos(String wpayUserKey, String payMethod) throws RestException {
		AlphaPayPayinfosRVO rvo = new AlphaPayPayinfosRVO();

        try {
        	AlphaPayPayinfosSVO svo = new AlphaPayPayinfosSVO();
        	svo.setWpayUserKey(wpayUserKey);
        	svo.setPayMethod(payMethod);

            RestResponse<AlphaPayPayinfosRVO> restResponse = ((ResponseEntity<RestResponse<AlphaPayPayinfosRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/pay/searchPayInfos", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), AlphaPayPayinfosRVO.class);
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return rvo;
	}

	/* signature 생성 */
	public void createSignature(AlphaPayCustomerInfoRVO rvo, AlphaPaySchMemSVO svo, String type) {
		rvo.setMid(alphapay_mid);
		String ci = "";
		String tempOrdSeq = StringUtil.isNotEmpty(svo.getTempOrdSeq()) ? "?tempOrdSeq="+svo.getTempOrdSeq() :"";
		String payMethod = StringUtil.isNotEmpty(svo.getPayMethod()) ? "&payMethod="+svo.getPayMethod() :"";
		String orderType = StringUtil.isNotEmpty(svo.getOrderType()) ? "&orderType="+svo.getOrderType() :"";
		String memReturnUrl = mobileDomain+"/custord/mc/mypage/pay/memRegReturnUrl"+tempOrdSeq+payMethod+orderType;
		String cardReturnUrl = mobileDomain+"/custord/mc/mypage/pay/payRegReturnUrl"+tempOrdSeq+orderType;
		String accReturnUrl = mobileDomain+"/custord/mc/mypage/pay/payRegReturnUrl"+tempOrdSeq+orderType;
		String chgPwReturnUrl = mobileDomain+"/custord/mc/mypage/pay/chgPwReturnUrl";
		String authPwReturnUrl = mobileDomain+"/custord/mc/mypage/pay/authPwReturnUrl"+tempOrdSeq+orderType;
		String authPwWithDrawalReturnUrl = mobileDomain+"/custord/mc/mypage/pay/authPwWithdrawalReturnUrl";
		String memCardReturnUrl = "";
		String memAccReturnUrl = "";

		String signature = "";
		// 회원가입 signature및 seed암호화
		if("memReg".equals(type)) {
			String userId = rvo.getCstId();
			String reqType = "N";
			String userNm = rvo.getUserNm();
			String hNum = rvo.getHNum();
			String hCorp = "";
			String birthDay = rvo.getBirthDay();
			String socialNo2 = "";
			String frnrYn = "";
			String payUrl = "";
			try {
				//-------------------------------------------------------
				// 2. 암호화 대상 필드 Seed 암호화
				//-------------------------------------------------------
				userId = Sha256AlphaPayEncrypt.seedEncrypt(rvo.getCstId(), g_SEEDKEY, g_SEEDIV);
				if(!StringUtil.isEmpty(rvo.getWpayCiNo())) {
					ci = Sha256AlphaPayEncrypt.seedEncrypt(rvo.getWpayCiNo(), g_SEEDKEY, g_SEEDIV);
				}
				if(!StringUtil.isEmpty(hNum)) {
					hNum = Sha256AlphaPayEncrypt.seedEncrypt(hNum, g_SEEDKEY, g_SEEDIV);
				}
				if(!StringUtil.isEmpty(birthDay)) {
					birthDay = Sha256AlphaPayEncrypt.seedEncrypt(birthDay, g_SEEDKEY, g_SEEDIV);
				}
			} catch(Exception e) {
				LOG.warn("{}", e.toString());
			}

			try {
				userNm = URLEncoder.encode(userNm, "UTF-8");
				memReturnUrl = URLEncoder.encode(memReturnUrl, "UTF-8");
				//-------------------------------------------------------
				// 3. 위변조 방지체크를 위한 signature 생성
				//   (순서주의:연동규약서 참고)
				//-------------------------------------------------------
				String srcStr = "mid="+rvo.getMid();
				srcStr = srcStr + "&userId="+userId;
				srcStr = srcStr + "&ci="+ci;
				srcStr = srcStr + "&reqType="+reqType;
				srcStr = srcStr + "&userNm="+userNm;
				srcStr = srcStr + "&hNum="+hNum;
				srcStr = srcStr + "&hCorp="+hCorp;
				srcStr = srcStr + "&birthDay="+birthDay;
				srcStr = srcStr + "&socialNo2="+socialNo2;
				srcStr = srcStr + "&frnrYn="+frnrYn;
				srcStr = srcStr + "&returnUrl="+memReturnUrl;
				srcStr = srcStr + "&payUrl="+payUrl;
				srcStr = srcStr + "&hashKey="+g_HASHKEY;
				signature = Sha256AlphaPayEncrypt.encrypteSHA256(srcStr);

				LOG.info("memReturnUrl >>srcStr:{}, signature:{}", srcStr,signature );

				rvo.setCstId(userId);
				rvo.setWpayCiNo(ci);
				rvo.setReqType(reqType);
				rvo.setUserNm(userNm);
				rvo.setHNum(hNum);
				rvo.setHCorp(hCorp);
				rvo.setBirthDay(birthDay);
				rvo.setSocialNo2(socialNo2);
				rvo.setFrnrYn(frnrYn);
				rvo.setReturnUrl(memReturnUrl);
				rvo.setPayUrl(payUrl);
				rvo.setSignature(signature);
			} catch(Exception e) {
				LOG.warn("{}", e.toString());
			}

			if(StringUtil.isNotEmpty(tempOrdSeq) && StringUtil.isEmpty(payMethod)) {
				memCardReturnUrl = mobileDomain+"/custord/mc/mypage/pay/memRegReturnUrl"+tempOrdSeq+"&payMethod="+CodeConstants.ALPHA_PAY_PAY_METHOD_CARD+orderType;
				try {

//					userNm = URLEncoder.encode(userNm, "UTF-8");
					memCardReturnUrl = URLEncoder.encode(memCardReturnUrl, "UTF-8");
					//-------------------------------------------------------
					// 3. 위변조 방지체크를 위한 signature 생성
					//   (순서주의:연동규약서 참고)
					//-------------------------------------------------------
					String srcStr = "mid="+rvo.getMid();
					srcStr = srcStr + "&userId="+userId;
					srcStr = srcStr + "&ci="+ci;
					srcStr = srcStr + "&reqType="+reqType;
					srcStr = srcStr + "&userNm="+userNm;
					srcStr = srcStr + "&hNum="+hNum;
					srcStr = srcStr + "&hCorp="+hCorp;
					srcStr = srcStr + "&birthDay="+birthDay;
					srcStr = srcStr + "&socialNo2="+socialNo2;
					srcStr = srcStr + "&frnrYn="+frnrYn;
					srcStr = srcStr + "&returnUrl="+memCardReturnUrl;
					srcStr = srcStr + "&payUrl="+payUrl;
					srcStr = srcStr + "&hashKey="+g_HASHKEY;
					signature = Sha256AlphaPayEncrypt.encrypteSHA256(srcStr);

					LOG.info("memCardReturnUrl >>srcStr:{}, signature:{}", srcStr,signature );

					rvo.setCstId(userId);
					rvo.setWpayCiNo(ci);
					rvo.setReqType(reqType);
					rvo.setUserNm(userNm);
					rvo.setHNum(hNum);
					rvo.setHCorp(hCorp);
					rvo.setBirthDay(birthDay);
					rvo.setSocialNo2(socialNo2);
					rvo.setFrnrYn(frnrYn);
					rvo.setMemCardReturnUrl(memCardReturnUrl);
					rvo.setPayUrl(payUrl);
					rvo.setMemCardRegSignature(signature);
				} catch(Exception e) {
					LOG.warn("{}", e.toString());
				}
				memAccReturnUrl = mobileDomain+"/custord/mc/mypage/pay/memRegReturnUrl"+tempOrdSeq+"&payMethod="+CodeConstants.ALPHA_PAY_PAY_METHOD_BANK+orderType;
				try {
//					userNm = URLEncoder.encode(userNm, "UTF-8");
					memAccReturnUrl = URLEncoder.encode(memAccReturnUrl, "UTF-8");
					//-------------------------------------------------------
					// 3. 위변조 방지체크를 위한 signature 생성
					//   (순서주의:연동규약서 참고)
					//-------------------------------------------------------
					String srcStr = "mid="+rvo.getMid();
					srcStr = srcStr + "&userId="+userId;
					srcStr = srcStr + "&ci="+ci;
					srcStr = srcStr + "&reqType="+reqType;
					srcStr = srcStr + "&userNm="+userNm;
					srcStr = srcStr + "&hNum="+hNum;
					srcStr = srcStr + "&hCorp="+hCorp;
					srcStr = srcStr + "&birthDay="+birthDay;
					srcStr = srcStr + "&socialNo2="+socialNo2;
					srcStr = srcStr + "&frnrYn="+frnrYn;
					srcStr = srcStr + "&returnUrl="+memAccReturnUrl;
					srcStr = srcStr + "&payUrl="+payUrl;
					srcStr = srcStr + "&hashKey="+g_HASHKEY;
					signature = Sha256AlphaPayEncrypt.encrypteSHA256(srcStr);

					LOG.info("memAccReturnUrl >>srcStr:{}, signature:{}", srcStr,signature );

					rvo.setCstId(userId);
					rvo.setWpayCiNo(ci);
					rvo.setReqType(reqType);
					rvo.setUserNm(userNm);
					rvo.setHNum(hNum);
					rvo.setHCorp(hCorp);
					rvo.setBirthDay(birthDay);
					rvo.setSocialNo2(socialNo2);
					rvo.setFrnrYn(frnrYn);
					rvo.setMemAccReturnUrl(memAccReturnUrl);
					rvo.setPayUrl(payUrl);
					rvo.setMemAccRegSignature(signature);
				} catch(Exception e) {
					LOG.warn("{}", e.toString());
				}
			}
		}
		else {
			String wpayUserKey = "";
			rvo.setWpayUserKey(rvo.getWpayCstKey());	// 암호화하지 않은 WPAY고객키 (결제수단 조회시 필요)
			try {
				//-------------------------------------------------------
				// 2. 암호화 대상 필드 Seed 암호화
				//-------------------------------------------------------
				wpayUserKey = Sha256AlphaPayEncrypt.seedEncrypt(rvo.getWpayCstKey(), g_SEEDKEY, g_SEEDIV);
				if(!StringUtil.isEmpty(rvo.getWpayCiNo())) {
					ci = Sha256AlphaPayEncrypt.seedEncrypt(rvo.getWpayCiNo(), g_SEEDKEY, g_SEEDIV);
				}
			} catch(Exception e) {
				LOG.warn("{}", e.toString());
			}
			LOG.debug("wpayUserKey : "+wpayUserKey);
			// 결제정보 등록 signature및 seed암호화
			if("mnsList".equals(type) || "cardReg".equals(type)) {

				// 카드 등록
				try {
					cardReturnUrl = URLEncoder.encode(cardReturnUrl, "UTF-8");
					//-------------------------------------------------------
					// 3. 위변조 방지체크를 위한 signature 생성
					//   (순서주의:연동규약서 참고)
					//-------------------------------------------------------
					String srcStr = "mid="+rvo.getMid();
					srcStr = srcStr + "&wpayUserKey="+wpayUserKey;
					srcStr = srcStr + "&ci="+ci;
					srcStr = srcStr + "&returnUrl="+cardReturnUrl;
					srcStr = srcStr + "&hashKey="+g_HASHKEY;
					signature = Sha256AlphaPayEncrypt.encrypteSHA256(srcStr);

					rvo.setWpayCstKey(wpayUserKey);
					rvo.setWpayCiNo(ci);
					rvo.setCardReturnUrl(cardReturnUrl);
					rvo.setCardRegSignature(signature);
				} catch(Exception e) {
					LOG.warn("{}", e.toString());
				}
			}

			if("mnsList".equals(type) || "accReg".equals(type)){

				// 계좌 등록
				try {
					accReturnUrl = URLEncoder.encode(accReturnUrl, "UTF-8");
					//-------------------------------------------------------
					// 3. 위변조 방지체크를 위한 signature 생성
					//   (순서주의:연동규약서 참고)
					//-------------------------------------------------------
					String srcStr = "mid="+rvo.getMid();
					srcStr = srcStr + "&wpayUserKey="+wpayUserKey;
					srcStr = srcStr + "&ci="+ci;
					srcStr = srcStr + "&returnUrl="+accReturnUrl;
					srcStr = srcStr + "&hashKey="+g_HASHKEY;
					signature = Sha256AlphaPayEncrypt.encrypteSHA256(srcStr);

					rvo.setWpayCstKey(wpayUserKey);
					rvo.setWpayCiNo(ci);
					rvo.setAccReturnUrl(accReturnUrl);
					rvo.setAccRegSignature(signature);
				} catch(Exception e) {
					LOG.warn("{}", e.toString());
				}
			}

			if("alphaPayMain".equals(type) || "resetPw".equals(type)){
				// 간편결제 비밀번호 재설정 signature및 seed암호화
				try {
					chgPwReturnUrl = URLEncoder.encode(chgPwReturnUrl, "UTF-8");
					//-------------------------------------------------------
					// 3. 위변조 방지체크를 위한 signature 생성
					//   (순서주의:연동규약서 참고)
					//-------------------------------------------------------
					String srcStr = "mid="+rvo.getMid();
					srcStr = srcStr + "&wpayUserKey="+wpayUserKey;
					srcStr = srcStr + "&ci="+ci;
					srcStr = srcStr + "&returnUrl="+chgPwReturnUrl;
					srcStr = srcStr + "&hashKey="+g_HASHKEY;
					signature = Sha256AlphaPayEncrypt.encrypteSHA256(srcStr);

					rvo.setWpayCstKey(wpayUserKey);
					rvo.setWpayCiNo(ci);
					rvo.setReturnUrl(chgPwReturnUrl);
					rvo.setSignature(signature);
				} catch(Exception e) {
					LOG.warn("{}", e.toString());
				}
			}

			// 회원탈퇴 간편비밀번호 인증 signature및 seed암호화
			if("alphaPayMain".equals(type) || "withdrawal".equals(type)){
				try {
					authPwReturnUrl = URLEncoder.encode(authPwWithDrawalReturnUrl, "UTF-8");
					//-------------------------------------------------------
					// 3. 위변조 방지체크를 위한 signature 생성
					//   (순서주의:연동규약서 참고)
					//-------------------------------------------------------
					String srcStr = "mid="+rvo.getMid();
					srcStr = srcStr + "&wpayUserKey="+wpayUserKey;
					srcStr = srcStr + "&ci="+ci;
					srcStr = srcStr + "&returnUrl="+authPwReturnUrl;
					srcStr = srcStr + "&hashKey="+g_HASHKEY;
					signature = Sha256AlphaPayEncrypt.encrypteSHA256(srcStr);

					rvo.setWpayCstKey(wpayUserKey);
					rvo.setWpayCiNo(ci);
					rvo.setWdReturnUrl(authPwReturnUrl);
					rvo.setWdSignature(signature);
				} catch(Exception e) {
					LOG.warn("{}", e.toString());
				}
			}
		}
		LOG.debug("signature : "+rvo.toString());
	}

	@Override
	public RestResponse<?> saveAlphaPayCtl(AlphaPayCtlSVO svo) throws RestException {
		// TODO Auto-generated method stub
		RestResponse<?> restResp = null;

        CommonUtil.setSystemId(svo);

        try {
            restResp = (RestResponse<?>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/pay/saveAlphaPayCtl", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch(Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return restResp;
	}

	@Override
	public RestResponse<?> delPayInfo(AlphaPayCtlSVO svo) throws RestException {
		// TODO Auto-generated method stub
		RestResponse<?> restResp = null;

        CommonUtil.setSystemId(svo);

        try {
            restResp = (RestResponse<?>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/pay/delPayInfo", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch(Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return restResp;
	}

	@Override
	public RestResponse<?> withdrawal(AlphaPayCtlSVO svo) throws RestException {
		// TODO Auto-generated method stub
		RestResponse<?> restResp = null;

        CommonUtil.setSystemId(svo);

        try {
            restResp = (RestResponse<?>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/pay/withdrawal", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch(Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return restResp;
	}

	@Override
	public RestResponse<?> setReqPay(AlphaPayMajSVO svo) throws RestException {
		// TODO Auto-generated method stub
		RestResponse<?> restResp = null;

        try {
            restResp = (RestResponse<?>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/pay/setReqPay", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch(Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return restResp;
	}

	@Override
	public RestResponse<?> regAlphaPayCtl(AlphaPayCtlSVO svo) throws RestException {
		// TODO Auto-generated method stub
		RestResponse<?> restResp = null;

        CommonUtil.setSystemId(svo);

        try {
            restResp = (RestResponse<?>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/pay/regAlphaPayCtl", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch(Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return restResp;
	}

	/* BrandPay */

	// 알파페이 가입 여부 확인
	@Override
	public AlphaPayCstCtlVO selectAlphaPayUserInfo(AlphaPayCstCtlVO svo) throws Exception {
		AlphaPayCstCtlVO rvo = new AlphaPayCstCtlVO();
		String url = ordApiUrl + "/mypage/pay/alphaPayUserInfo";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayCstCtlVO.class);
		} catch (Exception e) {
			LOG.error("알파페이 가입자 조회 오류 >>>>: {}", e.getMessage());
		}

		return rvo;
	}

	// 결제수단 조회
	@Override
	public AlphaPayMethodRVO orderByMnsList(AlphaPayCommonSVO mnsSVO) throws Exception {
		AlphaPayMethodRVO rvo = new AlphaPayMethodRVO();
		String url = ordApiUrl + "/alphaPay/orderByMnsList";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, mnsSVO, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayMethodRVO.class);
		} catch (Exception e) {
			LOG.error("알파페이 결제수단 조회 오류 >>>>: {}", e.getMessage());
		}

		return rvo;
	}

	// 장애대응
	@Override
	public String getAlphaPayPssYN(String svo) throws Exception {
		String rvo = "";
		String url = ordApiUrl + "/alphaPay/getAlphaPayPssYN";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), String.class);
		} catch (Exception e) {
			LOG.error("알파페이 장애상태 조회 오류 >>>>: {}", e.getMessage());
		}

		return rvo;
	}
}
