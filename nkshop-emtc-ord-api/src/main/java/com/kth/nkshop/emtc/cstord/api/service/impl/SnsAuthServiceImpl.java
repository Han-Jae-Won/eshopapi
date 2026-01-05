/**
 * [KShopping] version [1.0.0]
 *
 *  Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 *  This is a proprietary software of kth corp, and you may not use this file except in
 *  compliance with license agreement with kth corp. Any redistribution or use of this
 *  software, with or without modification shall be strictly prohibited without prior written
 *  approval of kth corp, and the copyright notice above does not evidence any actual or
 *  intended publication of such software.
 *
 */

package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.validation.Valid;

import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.domain.cst.auth.AppleLoginSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindSVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.SnsAuthMainDbMapper;
import com.kth.nkshop.emtc.cstord.api.service.SnsAuthService;
import com.kth.nkshop.emtc.domain.appCard.AppCardAddrRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardAddrSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardBaseSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardCustomerRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListDetailRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListSVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkSVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkSaveSVO;
import com.kth.nkshop.emtc.domain.cst.auth.FacebookLoginSVO;
import com.kth.nkshop.emtc.domain.cst.auth.KakaoLoginSVO;
import com.kth.nkshop.emtc.domain.cst.auth.NaverLoginSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdInfoYnSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginAppSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLogoutSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRestoreRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRestoreSVO;

import static com.kth.nkshop.emc.common.util.CodeConstants.YN_N;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;
import static com.kth.nkshop.emc.common.util.StringUtil.isEmpty;

/**
 * [class 설명]
 *
 * @author JoHyunChul
 * @since 2019. 1. 8.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 8.    JoHyunChul        최초작성
 *      </pre>
 */

@Service
public class SnsAuthServiceImpl implements SnsAuthService {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(SnsAuthServiceImpl.class);

    private static final String SNS_TP_NAVER = "01";
    private static final String SNS_TP_FACEBOOK = "02";
    private static final String SNS_TP_KAKAOTALK = "03";
    private static final String SNS_TP_APPLE = "04";
    private static final String SNS_TP_APPCRD = "05";
    private static final String SNS_TP_PAYBOOC = "06";
    
    // GW url 주소
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    @Autowired
    private RestUtil restUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private SnsAuthMainDbMapper snsAuthMainDbMapper;

    @Autowired
    private CustomerServiceImpl customerService;

    private final ObjectMapper objectMapper = new ObjectMapper();

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.SnsAuthService#socialLogin(com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public SocialLoginRVO socialLogin(@Valid SocialLoginSVO svo) throws RestException {
        SocialLoginRVO socialLoginRvo = getSnsInfo(svo);

        socialLoginRvo.setCstId(svo.getCstId());
        socialLoginRvo.setSnsTpCd(svo.getSnsTpCd());

        if("Y".equals(svo.getLoginYn())) {
            snsInfoChkAndMerge(socialLoginRvo);
        } else {
            snsInfoChkAndUpdate(socialLoginRvo);
        }

        return socialLoginRvo;
    }

    /**
     * @param socialLoginRvo
     * @return
     */
    private boolean snsInfoChkAndMerge(SocialLoginRVO socialLoginRvo) throws RestException {
        CustomerSnsLinkSVO svo = new CustomerSnsLinkSVO();
        CustomerSnsLinkRVO customerSnsLinkRvo = new CustomerSnsLinkRVO();
        svo.setSnsTpCd(socialLoginRvo.getSnsTpCd());

        svo.setCstId(socialLoginRvo.getCstId());
        svo.setSnsUsrId("");
        customerSnsLinkRvo = snsAuthMainDbMapper.getCustomerSnsLink(svo);
        String snsUsrId = "";
        if(null != customerSnsLinkRvo) {
            snsUsrId = customerSnsLinkRvo.getSnsUsrId();
        }

        svo.setCstId("");
        svo.setSnsUsrId(socialLoginRvo.getProviderUserId());
        String cstId = "";
        customerSnsLinkRvo = snsAuthMainDbMapper.getCustomerSnsLink(svo);
        if(null != customerSnsLinkRvo) {
            cstId = customerSnsLinkRvo.getCstId();
        }

        if(isEmpty(cstId) && isEmpty(snsUsrId)) {
            CustomerSnsLinkSaveSVO saveSvo = new CustomerSnsLinkSaveSVO();
            saveSvo.setCstId(socialLoginRvo.getCstId());
            saveSvo.setSnsTpCd(socialLoginRvo.getSnsTpCd());
            saveSvo.setSnsUsrId(socialLoginRvo.getProviderUserId());
            saveSvo.setDsyUsrNm(String.valueOf(socialLoginRvo.getNickName()));
            saveSvo.setPrflAddrVal(String.valueOf(socialLoginRvo.getProfileImage()));
            saveSvo.setImgAddrVal(String.valueOf(socialLoginRvo.getThumbnailImage()));
            saveSvo.setAccsTokenVal(socialLoginRvo.getAccessToken());
            saveSvo.setUpdTokenVal(socialLoginRvo.getRefreshToken());
            if(!SNS_TP_FACEBOOK.equals(socialLoginRvo.getSnsTpCd())) {
                if(isEmpty(socialLoginRvo.getExpireTime())) {
                    saveSvo.setAccsTokenExprTimeVal("0");
                } else {
                    saveSvo.setAccsTokenExprTimeVal(socialLoginRvo.getExpireTime());
                }
            } else {
                saveSvo.setAccsTokenExprTimeVal(socialLoginRvo.getExpireTime());
            }
            saveSvo.setInstprId(socialLoginRvo.getInstprId());
            saveSvo.setMdfprId(socialLoginRvo.getMdfprId());

            snsAuthMainDbMapper.insertCustomerSnsLink(saveSvo);
            return true;
        }
        // 소셜 정보를 다른 사람이 사용
        else if(StringUtil.isNotEmpty(cstId) && !cstId.equals(socialLoginRvo.getCstId())) {
            throw new RestException(HttpStatus.BAD_REQUEST,
                    "해당 인증 정보는 이미 다른 아이디에 등록되어 있습니다. 현재 아이디로 연결하시려면 다른 아이디 연결을 해제해주세요.");
           /* throw new RestException(HttpStatus.BAD_REQUEST,
                    "요청하신 소셜 계정은 이미 다른 KT알파 쇼핑 ID에 등록되어 있습니다. 지금 로그인 하신 KT알파 쇼핑 ID로 연결을 원하시면 다른 ID에서 SNS계정연결을 해제해주세요.");*/
        }
        // 다른 소셜 정보가 있음
        else if(StringUtil.isNotEmpty(snsUsrId) && !snsUsrId.equals(socialLoginRvo.getProviderUserId())) {
            throw new RestException(HttpStatus.BAD_REQUEST,
                    "이미 등록한 소셜 계정이 있습니다. 소셜 계정 삭제 후 이용이 가능합니다.");
        }
        else if(cstId.equals(socialLoginRvo.getCstId()) && snsUsrId.equals(socialLoginRvo.getProviderUserId())) {
            throw new RestException(HttpStatus.BAD_REQUEST,
                    "이미 등록된 소셜 계정입니다.");
        }
        return false;
    }

    /**
     * @param socialLoginRvo
     * @return
     */
    private boolean snsInfoChkAndUpdate(SocialLoginRVO socialLoginRvo) {
        CustomerSnsLinkSVO svo = new CustomerSnsLinkSVO();
        CustomerSnsLinkRVO customerSnsLinkRvo = new CustomerSnsLinkRVO();
        svo.setSnsTpCd(socialLoginRvo.getSnsTpCd());
        svo.setCstId(socialLoginRvo.getCstId());
        svo.setSnsUsrId(socialLoginRvo.getProviderUserId());
        customerSnsLinkRvo = snsAuthMainDbMapper.getCustomerSnsLink(svo);

        if(null != customerSnsLinkRvo) {
            CustomerSnsLinkSaveSVO saveSvo = new CustomerSnsLinkSaveSVO();
            saveSvo.setCstId(socialLoginRvo.getCstId());
            saveSvo.setSnsTpCd(socialLoginRvo.getSnsTpCd());
            saveSvo.setSnsUsrId(socialLoginRvo.getProviderUserId());
            saveSvo.setDsyUsrNm(customerSnsLinkRvo.getDsyUsrNm());
            saveSvo.setPrflAddrVal(socialLoginRvo.getProfileImage());
            saveSvo.setImgAddrVal(socialLoginRvo.getThumbnailImage());
            saveSvo.setAccsTokenVal(socialLoginRvo.getAccessToken());
            saveSvo.setUpdTokenVal(socialLoginRvo.getRefreshToken());
            if(!SNS_TP_FACEBOOK.equals(socialLoginRvo.getSnsTpCd())) {
                if(isEmpty(socialLoginRvo.getExpireTime())) {
                    saveSvo.setAccsTokenExprTimeVal("0");
                } else {
                    saveSvo.setAccsTokenExprTimeVal(socialLoginRvo.getExpireTime());
                }
            } else {
                saveSvo.setAccsTokenExprTimeVal(socialLoginRvo.getExpireTime());
            }
            saveSvo.setMdfprId(socialLoginRvo.getCstId());

            snsAuthMainDbMapper.updateCustomerSnsLink(saveSvo);
            return true;
        }

        return false;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.SnsAuthService#socialLogout(com.kth.nkshop.emtc.domain.cst.auth.SocialLogoutSVO)
     */
    @Override
    public boolean socialLogout(SocialLogoutSVO svo) {
    	// KSHOPSR-8946 비밀번호 재설정시 앱카드 회원 초기화 되지 않아 sns타입이 없는 경우에도 앱카드 계정연결 삭제 처리 추가

        LOG.info(">>>>> SnsAuthServiceImpl socialLogout svo - {}", svo);

    	if(isEmpty(svo.getSnsTpCd())) {
    		boolean appResult = snsAuthMainDbMapper.clsCstAppCrdLnk(svo)  > 0;
    		boolean snsResult = snsAuthMainDbMapper.deleteCustomerSnsLink(svo) > 0;

            LOG.info(">>>>> SnsAuthServiceImpl socialLogout isEmpty appResult - {}", appResult);
            LOG.info(">>>>> SnsAuthServiceImpl socialLogout isEmpty snsResult - {}", snsResult);

    		return appResult && snsResult;
    	}
        if(svo.getSnsTpCd().equals("05")) {
            boolean appResult = snsAuthMainDbMapper.clsCstAppCrdLnk(svo)  > 0;
            boolean snsResult = snsAuthMainDbMapper.deleteCustomerSnsLink(svo) > 0;

            LOG.info(">>>>> SnsAuthServiceImpl socialLogout 05 appResult - {}", appResult);
            LOG.info(">>>>> SnsAuthServiceImpl socialLogout 05 snsResult - {}", snsResult);

//            return appResult && snsResult;
            return snsResult;
        }

        boolean snsResult = snsAuthMainDbMapper.deleteCustomerSnsLink(svo) > 0;
        LOG.info(">>>>> SnsAuthServiceImpl socialLogout else snsResult - {}", snsResult);
        
        return snsResult;
    }


    public SocialLoginRVO getSnsInfo(SocialLoginSVO svo)  throws RestException {
        SocialLoginRVO socialLoginRvo = new SocialLoginRVO();
        RestResponse<SocialLoginRVO> restResponse = new RestResponse<SocialLoginRVO>();

        // 네이버
        if(SNS_TP_NAVER.equals(svo.getSnsTpCd())) {
            NaverLoginSVO naverSvo = new NaverLoginSVO();
            naverSvo.setCode(svo.getCode());
            naverSvo.setAtTk(svo.getAtTk());
            naverSvo.setRtTk(svo.getRtTk());
            naverSvo.setRedirectUri(svo.getRedirectUrl());
            // ASIS, TOBE 구분값
            naverSvo.setEnv("TOBE");

            LOG.info(">>>>> 네이버 getSnsInfo code - {}", svo.getCode());
            LOG.info(">>>>> 네이버 getSnsInfo atTk : {}" , svo.getAtTk());
            LOG.info(">>>>> 네이버 getSnsInfo rtTk : {}" , svo.getRtTk());

            if(!StringUtil.isEmptyOrWhitespace(svo.getCode()) ||
                    ((!StringUtil.isEmptyOrWhitespace(svo.getAtTk()) && !StringUtil.isEmptyOrWhitespace(svo.getRtTk())))) {
                // 네이버 Token 조회 GW 실행
                try {
                    restResponse = (RestResponse<SocialLoginRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/snsAuth/naver/getNaverInfo", naverSvo, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
                    socialLoginRvo = objectMapper.convertValue(restResponse.getData(), SocialLoginRVO.class);
                } catch (Exception e) {
                    LOG.error("NAVER 연동 로그인 에러 : {}", e);
                    throw e;
                }
            }
        }
        // 페이스북
        else if(SNS_TP_FACEBOOK.equals(svo.getSnsTpCd())) {
            FacebookLoginSVO facebookSvo = new FacebookLoginSVO();
            facebookSvo.setCode(svo.getCode());
            facebookSvo.setRedirectUri(svo.getRedirectUrl());

            if(!StringUtil.isEmptyOrWhitespace(svo.getCode())) {
                // 페이스북 Token 조회 GW 실행
                try {
                    restResponse = (RestResponse<SocialLoginRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/snsAuth/facebook/getFacebookInfo", facebookSvo, RestResponse.class, restUtil.getHeader()).getBody();
                    socialLoginRvo = objectMapper.convertValue(restResponse.getData(), SocialLoginRVO.class);
                } catch (Exception e) {
                    LOG.info("getRedirectUrl" + svo.getRedirectUrl());
                    LOG.error("FACEBOOK 연동 로그인 에러 : {}", e);
                    throw e;
                }
            }
        }
        // 카카오톡
        else if(SNS_TP_KAKAOTALK.equals(svo.getSnsTpCd())) {
            KakaoLoginSVO kakaoSvo = new KakaoLoginSVO();
            kakaoSvo.setCode(svo.getCode());
            kakaoSvo.setAtTk(svo.getAtTk());
            kakaoSvo.setRtTk(svo.getRtTk());
            kakaoSvo.setRedirectUri(svo.getRedirectUrl());

            LOG.info(">>>>> 카카오 getSnsInfo code - {}", svo.getCode());
            LOG.info(">>>>> 카카오 getSnsInfo atTk : {}" , svo.getAtTk());
            LOG.info(">>>>> 카카오 getSnsInfo rtTk : {}" , svo.getRtTk());

            if(!StringUtil.isEmptyOrWhitespace(svo.getCode()) ||
                    ((!StringUtil.isEmptyOrWhitespace(svo.getAtTk()) && !StringUtil.isEmptyOrWhitespace(svo.getRtTk())))) {
                // 카카오 Token 조회 GW 실행
                try {
                    restResponse = (RestResponse<SocialLoginRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/snsAuth/kakao/getKakaoInfo", kakaoSvo, RestResponse.class, restUtil.getHeader()).getBody();
                    socialLoginRvo = objectMapper.convertValue(restResponse.getData(), SocialLoginRVO.class);
                } catch (Exception e) {
                    LOG.error("KAKAO 연동 로그인 에러 : {}", e);
                    throw e;
                }
            }
        }
        // 애플
        else if(SNS_TP_APPLE.equals(svo.getSnsTpCd())) {
            AppleLoginSVO appleSvo = new AppleLoginSVO();
            appleSvo.setCode(svo.getCode());
            appleSvo.setClientSecret(svo.getClientSecret());
            appleSvo.setRedirectUri(svo.getRedirectUrl());

            LOG.info(">>>>> 애플 getSnsInfo code - {}", svo.getCode());
            LOG.info(">>>>> 애플 getSnsInfo clientSecret : {}" , svo.getClientSecret());
            LOG.info(">>>>> 애플 getSnsInfo redirectUri : {}" , svo.getRedirectUrl());

            if(!StringUtil.isEmptyOrWhitespace(svo.getCode()) ||
                    ((!StringUtil.isEmptyOrWhitespace(svo.getAtTk()) && !StringUtil.isEmptyOrWhitespace(svo.getRtTk())))) {
                // 카카오 Token 조회 GW 실행
                try {
                    restResponse = (RestResponse<SocialLoginRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/snsAuth/apple/getAppleInfo", appleSvo, RestResponse.class, restUtil.getHeader()).getBody();
                    socialLoginRvo = objectMapper.convertValue(restResponse.getData(), SocialLoginRVO.class);
                } catch (Exception e) {
                    LOG.error("APPLE 연동 로그인 에러 : {}", e);
                    throw e;
                }
            }
        }
        socialLoginRvo.setSnsTpCd(svo.getSnsTpCd());

        return socialLoginRvo;
    }

    @Override
    public SocialLoginRVO mergeSocialLoginInfo(SocialLoginSVO svo) throws RestException {

        SocialLoginRVO socialLoginRvo = new SocialLoginRVO();

        LOG.info(">>>>> mergeSocialLoginInfo svo : {} " , svo);
        LOG.info(">>>>> mergeSocialLoginInfo svo.getSnsUsrId() : {} " , svo.getSnsUsrId());
        LOG.info(">>>>> mergeSocialLoginInfo StringUtil.isNotEmpty(svo.getSnsUsrId()) : {} " , StringUtil.isNotEmpty(svo.getSnsUsrId()));

        socialLoginRvo = (StringUtil.isNotEmpty(svo.getSnsUsrId())) ? setLoginSVotoRVo(svo) : getSnsInfo(svo);
        socialLoginRvo.setInstprId(svo.getInstprId());
        socialLoginRvo.setMdfprId(svo.getMdfprId());

        LOG.info(">>>>> mergeSocialLoginInfo socialLoginRvo : {} " , socialLoginRvo);
        LOG.info(">>>>> mergeSocialLoginInfo intgPsYn : {} " , svo.getIntgPsYn());

        // 통합 프로세스에서, 미가입 SNS 처리가 필요한 경우 기존 프로세스와 달리 Insert/Update 처리
        if(!isEmpty(svo.getIntgPsYn()) && svo.getIntgPsYn().equals(YN_Y) && !isEmpty(SessionUtil.getSnsUser())) {
            try {
                // SNS 로그인 시도 -> SNS 계정정보 없음 -> 4대정보 없음 -> 본인인증 -> 통합회원 존재 AND 다른 SNS 정보 보유 시 업데이트
                SocialLoginRVO snsUser = objectMapper.readValue(SessionUtil.getSnsUser(), SocialLoginRVO.class);

                // SNS 회원 정보를 조회하고, 존재하면 해당 SNS_ID를 조회된 SNS_ID로 업데이트한다.
                CustomerSnsLinkRVO customerSnsLinkRvo = null;
                CustomerSnsLinkSVO cslSvo = new CustomerSnsLinkSVO();
                cslSvo.setCstId(svo.getCstId());
                cslSvo.setSnsTpCd(snsUser.getSnsTpCd());
                cslSvo.setSnsUsrId("");
                customerSnsLinkRvo = snsAuthMainDbMapper.getCustomerIntgSnsLink(cslSvo);

                // 기존에 등록된 sns 계정이라면 토큰 업데이트를 진행한다.
                if (customerSnsLinkRvo != null) {
                    CustomerSnsLinkSaveSVO saveSvo = new CustomerSnsLinkSaveSVO();

                    saveSvo.setCstId(svo.getCstId());
                    saveSvo.setSnsTpCd(snsUser.getSnsTpCd());
                    saveSvo.setSnsUsrId(snsUser.getProviderUserId());
                    saveSvo.setPrflAddrVal(snsUser.getProfileImage());
                    saveSvo.setImgAddrVal(snsUser.getThumbnailImage());
                    saveSvo.setAccsTokenVal(snsUser.getAccessToken());
                    saveSvo.setUpdTokenVal(snsUser.getRefreshToken());
                    saveSvo.setAccsTokenExprTimeVal(snsUser.getExpireTime());
                    CommonUtil.setSystemId(saveSvo);

                    // 기존 SNS 정보, 로그인정보로 업데이트
                    LOG.info("[mergeSocialLoginInfo] 중복 SNS 연동정보 업데이트 ::: {}", saveSvo);
                    snsAuthMainDbMapper.updateCustomerSnsLink(saveSvo);
                } else {
                    // 신규 등록
                    LOG.info("[mergeSocialLoginInfo] SNS 연동정보 신규등록 ::: {}", snsUser);
                    snsUser.setCstId(svo.getCstId());
                    CommonUtil.setSystemId(snsUser);
                    insertSnsLoginInfo(snsUser);
                }
                // 사용한 SNS USER 정보 삭제
                SessionUtil.setSnsUser(null);
                return snsUser;
            } catch(Exception e) {
                LOG.error("[mergeSocialLoginInfo] SNS 미가입 계정 연동처리 오류 ::: {}", e);
            }
        }
        
        //snsInfoMerge(svo, socialLoginRvo);
        // 이메일정보가 있으면 셋팅을 해주고 이메일이 있을때 조건 추가
        if(snsInfoMerge(svo, socialLoginRvo) && !StringUtils.isEmpty(svo.getEmail())) {
            socialLoginRvo.setSendMailYn(true); // 계정 연결시 문제없이 insert나 update 되었을때 셋팅
        }
        
        return socialLoginRvo;
    }

    /**
     * 통합전환 시 SNS 로그인정보 신규등록
     * @param socialLoginRvo
     * @return
     * @throws RestException
     */
    @Override
    public SocialLoginRVO insertSnsLoginInfo(SocialLoginRVO socialLoginRvo) throws RestException {

        LOG.info("[insertSnsLoginInfo] rvo : {} " , socialLoginRvo);
        LOG.info("[insertSnsLoginInfo] rvo.getSnsUsrId() : {} " , socialLoginRvo.getProviderUserId());
        LOG.info("[insertSnsLoginInfo] StringUtil.isNotEmpty(rvo.getSnsUsrId()) : {} " , StringUtil.isNotEmpty(socialLoginRvo.getProviderUserId()));

        CustomerSnsLinkSaveSVO saveSvo = new CustomerSnsLinkSaveSVO();
        
        try {
            String cstId        = socialLoginRvo.getCstId();

            // SNS 요청시 로그인 전이라면 해당 정보를 임시로 저장한다.
            saveSvo.setCstId(cstId);
            saveSvo.setSnsTpCd(socialLoginRvo.getSnsTpCd());
            saveSvo.setSnsUsrId(socialLoginRvo.getProviderUserId());
            saveSvo.setDsyUsrNm(String.valueOf(socialLoginRvo.getNickName()));
            saveSvo.setPrflAddrVal(String.valueOf(socialLoginRvo.getProfileImage()));
            saveSvo.setImgAddrVal(String.valueOf(socialLoginRvo.getThumbnailImage()));
            saveSvo.setAccsTokenVal(socialLoginRvo.getAccessToken());
            saveSvo.setUpdTokenVal(socialLoginRvo.getRefreshToken());
            saveSvo.setAccsTokenExprTimeVal(socialLoginRvo.getExpireTime());
            CommonUtil.setSystemId(saveSvo);

            // SNS 회원가입여부 주입
            saveSvo.setSnsMmrJnYn(Optional.ofNullable(socialLoginRvo.getSnsMmrJnYn()).orElse("N"));

            LOG.info("[insertSnsLoginInfo] SNS 로그인정보 등록 : {}", saveSvo);

            snsAuthMainDbMapper.insertCustomerSnsLink(saveSvo);
        } catch(Exception e) {
            LOG.error("[insertSnsLoginInfo] SNS 로그인정보 등록 중 Error : {} " , e.getMessage());
            throw new RestException("SNS 로그인 정보 등록 중 오류가 발생했습니다.");
        }

        // 앱카드 인경우 추가로 insert
        if(socialLoginRvo.getSnsTpCd().equals(SNS_TP_APPCRD)) {
            LOG.info("[insertSnsLoginInfo] 앱 카드 로그인, 회원가입, 추가값 등록 : {}", socialLoginRvo.getProviderUserId());
            try {
                saveSvo.setAuthToken(socialLoginRvo.getAuthToken());
                saveSvo.setCi(socialLoginRvo.getCi());
                saveSvo.setDi(socialLoginRvo.getDi());
                saveSvo.setNation(socialLoginRvo.getNation());
                saveSvo.setToken(socialLoginRvo.getToken());
                saveSvo.setDsyUsrNm(socialLoginRvo.getNickName());

                saveSvo.setPhoneNo(socialLoginRvo.getPhoneNo());
                saveSvo.setEmail(socialLoginRvo.getEmail());
                saveSvo.setBirthday(socialLoginRvo.getBirthday());
                saveSvo.setLnkTpCd(isEmpty(socialLoginRvo.getLnkTpCd()) ? "LINK" : socialLoginRvo.getLnkTpCd());

                LOG.info("[insertSnsLoginInfo] 인증 토큰 갱신(insertSnsInfo) StoreUserNo({}) authToken({})" , socialLoginRvo.getStoreUserNo(), socialLoginRvo.getAuthToken());

                snsAuthMainDbMapper.insertAppCrdLnk(saveSvo);
            } catch (Exception e) {
                LOG.error("[insertSnsLoginInfo] 앱 카드 로그인, 회원가입, 토큰인증 결과 통보 에러 : {}", e);
            }
        }

        return socialLoginRvo;
    }

    public SocialLoginRVO setLoginSVotoRVo(SocialLoginSVO svo) {
        SocialLoginRVO rvo = new SocialLoginRVO();

        rvo.setAccessToken(svo.getAccsTokenVal());
        rvo.setCstId(svo.getCstId());
        rvo.setExpireTime(svo.getAccsTokenExprTimeVal());
        rvo.setNickName(svo.getDsyUsrNm());
        rvo.setProfileImage(svo.getPrflAddrVal());
        rvo.setProviderUserId(svo.getSnsUsrId());
        rvo.setRefreshToken(svo.getUpdTokenVal());
        rvo.setSnsTpCd(svo.getSnsTpCd());
        rvo.setThumbnailImage(svo.getImgAddrVal());
        
        // 앱카드 추가
        rvo.setCi(svo.getCi());
        rvo.setDi(svo.getDi());
        rvo.setToken(svo.getToken());
        rvo.setAuthToken(svo.getAuthToken());
        rvo.setTransNo(svo.getTransNo());
        //rvo.setNation(svo.getNation());
        //rvo.setPhoneNo(svo.getPhoneNo());
        if(!StringUtils.isEmpty(svo.getEmail())) {
        	rvo.setEmail(svo.getEmail());
        }
        rvo.setBirthday(svo.getBirthday());
        //rvo.setGender(svo.getGender());
        rvo.setLnkTpCd(svo.getLnkTpCd());

        rvo.setSnsMmrJnYn(svo.getSnsMmrJnYn());
        
        /* authPass 실행
        if( SNS_TP_APPCRD.equals(rvo.getSnsTpCd()) &&  svo.getLnkTpCd().equals("JOIN")) {
            try {
                AppCardBaseSVO acSvo = new AppCardBaseSVO();
                acSvo.setToken(rvo.getToken());
                acSvo.setTransNo(rvo.getTransNo());
                acSvo.setStoreUserNo(rvo.getCstId());
                
                AppCardCustomerRVO acRvo = authPass(acSvo);
                rvo.setAuthToken(acRvo.getAuthToken());
            } catch (Exception e) {
                LOG.error(">>> 로그인, 회원가입 , 토큰 인증 결과 통보 에러:{}", e);
            }
        }*/
        
        return rvo;
    }


    /**
     * @param socialLoginRvo
     * @return
     */
    private boolean snsInfoMerge(SocialLoginSVO reqSvo, SocialLoginRVO socialLoginRvo) throws RestException {
        LOG.info(">>>>> snsInfoMerge reqSvo : {} " , reqSvo);
        LOG.info(">>>>> snsInfoMerge socialLoginRvo : {} " , socialLoginRvo);

        CustomerSnsLinkSVO  svo                 = new CustomerSnsLinkSVO();
        CustomerSnsLinkRVO  customerSnsLinkRvo  = new CustomerSnsLinkRVO();
        String              snsUsrId            = "";
        String              cstId               = "";


        svo.setSnsTpCd(socialLoginRvo.getSnsTpCd());

        socialLoginRvo.setInstprId(reqSvo.getInstprId());
        socialLoginRvo.setMdfprId(reqSvo.getMdfprId());
        
        if(socialLoginRvo.getSnsTpCd().equals(SNS_TP_APPCRD)) {
            socialLoginRvo.setStoreUserNo(reqSvo.getCstId());
            socialLoginRvo.setLnkTpCd( StringUtil.isNotEmpty(socialLoginRvo.getLnkTpCd()) ? socialLoginRvo.getLnkTpCd() : reqSvo.getLnkTpCd());
        }
        
        LOG.info(">>>>> snsInfoMerge reqSvo : LnkTpCd ({})  StoreUserNo ({}) authToken({}) di({})" , reqSvo.getLnkTpCd(), reqSvo.getCstId(), reqSvo.getAuthToken(), reqSvo.getDi());
        LOG.info(">>>>> snsInfoMerge socialLoginRvo : LnkTpCd ({}) StoreUserNo ({}) authToken({}) di({})" , socialLoginRvo.getLnkTpCd(), socialLoginRvo.getStoreUserNo(), socialLoginRvo.getAuthToken(), socialLoginRvo.getDi());
        
        
        // 해당 사용자가 사용중인 sns 고유 계정을 가져온다.
        if (StringUtil.isNotEmpty(socialLoginRvo.getCstId())) {
            svo.setCstId(socialLoginRvo.getCstId());
            svo.setSnsUsrId("");
            customerSnsLinkRvo = snsAuthMainDbMapper.getCustomerSnsLink(svo);
            if(null != customerSnsLinkRvo) {
                snsUsrId = customerSnsLinkRvo.getSnsUsrId();
            }
        }

        // 현재 고유SNS 계정으로 등록된 cstId 가져온다.
        svo.setCstId("");
        svo.setSnsUsrId(socialLoginRvo.getProviderUserId());
        customerSnsLinkRvo = snsAuthMainDbMapper.getCustomerSnsLink(svo);
        if(null != customerSnsLinkRvo) {
            cstId = customerSnsLinkRvo.getCstId();
        }

        LOG.info(">>>>> snsInfoMerge cstId : {} " , cstId);
        LOG.info(">>>>> snsInfoMerge snsUsrId : {} " , snsUsrId);
        LOG.info(">>>>> snsInfoMerge reqSvo.getCstId() : {} " , reqSvo.getCstId());
        LOG.info(">>>>> snsInfoMerge reqSvo.getSessionApCi() : {} " , reqSvo.getSessionApCi());
        LOG.info(">>>>> snsInfoMerge socialLoginRvo.getSnsTpCd() : {} " , socialLoginRvo.getSnsTpCd());
        LOG.info(">>>>> snsInfoMerge socialLoginRvo.getCstId() : {} " , socialLoginRvo.getCstId());
        LOG.info(">>>>> snsInfoMerge socialLoginRvo.getProviderUserId() : {} " , socialLoginRvo.getProviderUserId());
        LOG.info(">>>>> snsInfoMerge snsUsrId : {} " , snsUsrId);




        /*
         *  비로그인 상태
         *    - snsid만 넘기는 경우 cstId 임시값으로 해서 snsId 해당 정보를 저장한다.
         *    - snsId 계정을 가지고 로그인 또는 회원 가입을 진행한 경우 update
         *  로그인 된 상태
         *      - snsId 가 이미 존재하는 경우 업데이트
         *      - 없는 경우는 insert
         *
         * reqSvo cstId 가 있는 경우
         *  cstId 가 같이 넘어오거나 그렇지 않은 경우

        */

        if(isEmpty(cstId) && isEmpty(snsUsrId)) {
            SocialLoginSVO ciSvo = new SocialLoginSVO();

            if (StringUtil.isNotEmpty(reqSvo.getCstId())) {
                socialLoginRvo.setCstId(reqSvo.getCstId());
                ciSvo.setCstId(reqSvo.getCstId());
            }else{
                ciSvo.setCstId(SessionUtil.getCstId());
            }

            // 애플 로그인 체크
            if(!SNS_TP_APPLE.equals(socialLoginRvo.getSnsTpCd()) && !SNS_TP_PAYBOOC.equals(socialLoginRvo.getSnsTpCd())) {
                // 애플 로그인 연결이 아닐 때만 CI체크
                if(snsAuthMainDbMapper.getCrtfCnt(ciSvo) == 0) {
                    throw new RestException(HttpStatus.BAD_REQUEST, "E004"); // 고객인증상세 정보 없음
                }else{
                    ciSvo.setSessionApCi(SessionUtil.getApCi());
                    if(snsAuthMainDbMapper.getCrtfCnt(ciSvo) > 0) {
                        return insertSnsInfo(socialLoginRvo);
                    }else{
                        throw new RestException(HttpStatus.BAD_REQUEST, "E005"); // 계정 정보가 일치하지 않아 연동할 수 없습니다.
                    }
                }
            }else{
                return insertSnsInfo(socialLoginRvo);
            }
        }
        // 소셜 정보를 다른 사람이 사용
        else if(StringUtil.isNotEmpty(cstId) && !cstId.equals(socialLoginRvo.getCstId())) {
            throw new RestException(HttpStatus.BAD_REQUEST,
                    "E001");
//            throw new RestException(HttpStatus.BAD_REQUEST,
//                    "해당 인증 정보는 이미 다른 아이디에 등록되어 있습니다. 현재 아이디로 연결하시려면 다른 아이디 연결을 해제해주세요.");
            /*throw new RestException(HttpStatus.BAD_REQUEST,
                    "요청하신 소셜 계정은 이미 다른 KT알파 쇼핑 ID에 등록되어 있습니다. 지금 로그인 하신 KT알파 쇼핑 ID로 연결을 원하시면 다른 ID에서 SNS계정연결을 해제해주세요.");*/
        }
        // 다른 소셜 정보가 있음

        else if(StringUtil.isNotEmpty(snsUsrId) && !snsUsrId.equals(socialLoginRvo.getProviderUserId()))     {
            throw new RestException(HttpStatus.BAD_REQUEST,
                    "E002");
//            throw new RestException(HttpStatus.BAD_REQUEST,
//                    "이미 등록한 소셜 계정이 있습니다. 소셜 계정 삭제 후 이용이 가능합니다.");
        }
        else if(cstId.equals(socialLoginRvo.getCstId()) && snsUsrId.equals(socialLoginRvo.getProviderUserId())) {
            throw new RestException(HttpStatus.BAD_REQUEST,
                    "E003");
//            throw new RestException(HttpStatus.BAD_REQUEST,
//                    "이미 등록된 소셜 계정입니다.");
        }
        // snsId 연동 이후 로그인 한 경우 cstId 업데이트
        // snsId 가 기존의 snsId 와 동일하다면
        else if (customerSnsLinkRvo != null && customerSnsLinkRvo.getSnsUsrId().equals(socialLoginRvo.getProviderUserId())
                && customerSnsLinkRvo.getCstId().equals(socialLoginRvo.getCstId())
                && customerSnsLinkRvo.getSnsTpCd().equals(socialLoginRvo.getSnsTpCd())) {
            socialLoginRvo.setCstId(reqSvo.getCstId());
            return updateSnsInfo(socialLoginRvo);
        }

        return false;
    }

    private boolean updateSnsInfo(SocialLoginRVO socialLoginRvo) {
        CustomerSnsLinkSaveSVO saveSvo = new CustomerSnsLinkSaveSVO();

        saveSvo.setCstId(socialLoginRvo.getCstId());
        saveSvo.setSnsTpCd(socialLoginRvo.getSnsTpCd());
        saveSvo.setSnsUsrId(socialLoginRvo.getProviderUserId());
        saveSvo.setPrflAddrVal(socialLoginRvo.getProfileImage());
        saveSvo.setImgAddrVal(socialLoginRvo.getThumbnailImage());
        saveSvo.setAccsTokenVal(socialLoginRvo.getAccessToken());
        saveSvo.setUpdTokenVal(socialLoginRvo.getRefreshToken());
        if(!SNS_TP_FACEBOOK.equals(socialLoginRvo.getSnsTpCd())) {
            if(isEmpty(socialLoginRvo.getExpireTime())) {
                saveSvo.setAccsTokenExprTimeVal("0");
            } else {
                saveSvo.setAccsTokenExprTimeVal(socialLoginRvo.getExpireTime());
            }
        } else {
            saveSvo.setAccsTokenExprTimeVal(socialLoginRvo.getExpireTime());
        }
        CommonUtil.setSystemId(saveSvo);

        if (isEmpty(socialLoginRvo.getCstId())) {
            snsAuthMainDbMapper.updateCustomerSnsLinkBySnsId(saveSvo);
        } else {
            snsAuthMainDbMapper.updateCustomerSnsLink(saveSvo);
        }
        return true;
    }

    private boolean insertSnsInfo(SocialLoginRVO socialLoginRvo) {
        CustomerSnsLinkSaveSVO saveSvo = new CustomerSnsLinkSaveSVO();

        String cstId        = socialLoginRvo.getCstId();

        // SNS 요청시 로그인 전이라면 해당 정보를 임시로 저장한다.
        saveSvo.setCstId(cstId);
        saveSvo.setSnsTpCd(socialLoginRvo.getSnsTpCd());
        saveSvo.setSnsUsrId(socialLoginRvo.getProviderUserId());
        saveSvo.setDsyUsrNm(String.valueOf(socialLoginRvo.getNickName()));
        saveSvo.setPrflAddrVal(String.valueOf(socialLoginRvo.getProfileImage()));
        saveSvo.setImgAddrVal(String.valueOf(socialLoginRvo.getThumbnailImage()));
        saveSvo.setAccsTokenVal(socialLoginRvo.getAccessToken());
        saveSvo.setUpdTokenVal(socialLoginRvo.getRefreshToken());
        if(!SNS_TP_FACEBOOK.equals(socialLoginRvo.getSnsTpCd())) {
            if(isEmpty(socialLoginRvo.getExpireTime())) {
                saveSvo.setAccsTokenExprTimeVal("0");
            } else {
                saveSvo.setAccsTokenExprTimeVal(socialLoginRvo.getExpireTime());
            }
        } else {
            saveSvo.setAccsTokenExprTimeVal(socialLoginRvo.getExpireTime());
        }
        saveSvo.setInstprId(socialLoginRvo.getInstprId());
        saveSvo.setMdfprId(socialLoginRvo.getMdfprId());

        // SNS 회원가입여부 주입
        saveSvo.setSnsMmrJnYn(Optional.ofNullable(socialLoginRvo.getSnsMmrJnYn()).orElse("N"));

        snsAuthMainDbMapper.insertCustomerSnsLink(saveSvo);
        
        // 앱카드 인경우 추가로 insert
        if(socialLoginRvo.getSnsTpCd().equals(SNS_TP_APPCRD)) {
            LOG.info("앱 카드 로그인, 회원가입, 추가값 등록 : {}", socialLoginRvo.getProviderUserId());
            try {                
                saveSvo.setAuthToken(socialLoginRvo.getAuthToken());
                saveSvo.setCi(socialLoginRvo.getCi());
                saveSvo.setDi(socialLoginRvo.getDi());
                saveSvo.setNation(socialLoginRvo.getNation());
                saveSvo.setToken(socialLoginRvo.getToken());
                saveSvo.setDsyUsrNm(socialLoginRvo.getNickName());
                
                saveSvo.setPhoneNo(socialLoginRvo.getPhoneNo());
                saveSvo.setEmail(socialLoginRvo.getEmail());
                saveSvo.setBirthday(socialLoginRvo.getBirthday());
                saveSvo.setLnkTpCd(isEmpty(socialLoginRvo.getLnkTpCd()) ? "LINK" : socialLoginRvo.getLnkTpCd());
                
                LOG.info(">>>>> 인증 토큰 갱신(insertSnsInfo) StoreUserNo({}) authToken({})" , socialLoginRvo.getStoreUserNo(), socialLoginRvo.getAuthToken());

                snsAuthMainDbMapper.insertAppCrdLnk(saveSvo);
            } catch (Exception e) {
                LOG.error("앱 카드 로그인, 회원가입, 토큰인증 결과 통보 에러 : {}", e);
            }
        }
        
        // TOBE 2차 비밀번호 미사용 20251114
        // 2차 비밀번호 값 있으면 가져와서 업데이트 - 애플로그인은 2차 비밀번호를 사용하지 않음
//        SnsSecPwdRVO	rvo 		= getSnsSecPwdInfo(cstId);
//        if (rvo != null && !StringUtils.isEmpty(rvo.getSecPwdUseFlag())
//        		&& "1".equals(rvo.getSecPwdUseFlag()) && !SNS_TP_APPLE.equals(socialLoginRvo.getSnsTpCd()) ) {
//        	SnsSecPwdSVO svo = new SnsSecPwdSVO();
//        	svo.setCstId(cstId);
//        	svo.setSecPwdUseFlag("1");
//        	svo.setSecPwd(rvo.getSecPwd());
//        	svo.setInstprId(socialLoginRvo.getInstprId());
//        	svo.setMdfprId(socialLoginRvo.getMdfprId());
//        	svo.setInsertYn("Y");
//        	svo.setSecPwdInfoYn(rvo.getSecPwdInfoYn());
//        	svo.setLinkUpdateYn("Y");
//        	snsAuthMainDbMapper.updateSnsSecPwd(svo);
//        }
        
        return true;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.SnsAuthService#getSocialLoginInfo(com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO)
     */
    @Override
    public CustomerSnsLinkRVO getSocialLoginInfo(SocialLoginSVO svo) throws RestException {
        SocialLoginRVO      socialLoginRvo      = new SocialLoginRVO();
        CustomerSnsLinkRVO  customerSnsLinkRvo  = new CustomerSnsLinkRVO();
        String newJoinNeedYn = "N";

        // sns code를 사용하여 sns id를 가져온다.
        socialLoginRvo      = getSnsInfo(svo);
        
        LOG.info("[getSocialLoginInfo] socialLoginRvo nick name {}", socialLoginRvo.getNickName());
        LOG.info("[getSocialLoginInfo] socialLoginRvo email {}", socialLoginRvo.getEmail());
        LOG.info("[getSocialLoginInfo] socialLoginRvo birthday {}", socialLoginRvo.getBirthday());
        LOG.info("[getSocialLoginInfo] socialLoginRvo birthyear {}", socialLoginRvo.getBirthyear());
        LOG.info("[getSocialLoginInfo] socialLoginRvo gender {}", socialLoginRvo.getGender());

        String gnrTpCd = socialLoginRvo.getGender();
        String phoneNo = socialLoginRvo.getPhoneNo();
        String cstNm = socialLoginRvo.getNickName();
        String ci = socialLoginRvo.getCi();
        
        // sns id로 현재 등록된 사용자 정보를 가져온다.

        customerSnsLinkRvo  = getCustomerSnsLink(socialLoginRvo);

        // 미통합 SNS 계정정보가 없을 경우, 통합 후 연동을 위해 세션에 저장
        if(isEmpty(customerSnsLinkRvo)) {
            try {
                newJoinNeedYn = "Y";

                LOG.info("[getSocialLoginInfo] setSnsUser ::: {}", socialLoginRvo);
                SessionUtil.setSnsUser(objectMapper.writeValueAsString(socialLoginRvo));
            } catch (Exception e) {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "SNS 유저 정보 저장 중 오류가 발생했습니다.");
            }
        } else {
            LOG.info("[getSocialLoginInfo] NotNull customerSnsLinkRvo ::: {}", customerSnsLinkRvo);
        }

        // 등록된 고객정보가 없지만, SNS에서 조회된 CI와 전화번호가 있는 경우
        if(isEmpty(customerSnsLinkRvo) && !isEmpty(socialLoginRvo.getCi()) && (!isEmpty(socialLoginRvo.getPhoneNo()) || !isEmpty(socialLoginRvo.getMobile()))) {
            // CI와 휴대폰번호가 있을 경우 통합 계정존재여부 확인
            CustomerFindSVO customerFindSVO = new CustomerFindSVO();
            customerFindSVO.setCi(socialLoginRvo.getCi());
            CustomerFindRVO intgUserInfo = customerService.findCustomerByCi(customerFindSVO);
            String snsUsrId = socialLoginRvo.getProviderUserId();
            
            // 통합유저 정보가 있을 경우
            if(!isEmpty(intgUserInfo)) {
                /* 카카오 싱크 추가 */
                if(StringUtil.isNotEmpty(socialLoginRvo.getPhoneNo())) {
                    if(socialLoginRvo.getSnsTpCd().equals(SNS_TP_KAKAOTALK)) {
                        int phoneStart = socialLoginRvo.getPhoneNo().indexOf("10");

                        if(phoneStart < 0) {
                            socialLoginRvo.setPhoneNo("");
                        } else {
                            // 국가 번호가 같이 넘어오는 전화번호의 경우
                            if(phoneStart > 2) {
                                // 국가 번호 82(대한민국) 존재여부 확인
                                if(socialLoginRvo.getPhoneNo().indexOf("+82") >= 0) {
                                    phoneNo = "0"+socialLoginRvo.getPhoneNo().substring(phoneStart).replaceAll("[^0-9]","");
                                    socialLoginRvo.setPhoneNo(phoneNo);
                                } else {
                                    socialLoginRvo.setPhoneNo("");
                                }
                            } else {
                                phoneNo = "0"+socialLoginRvo.getPhoneNo().substring(phoneStart).replaceAll("[^0-9]","");
                                socialLoginRvo.setPhoneNo(phoneNo);
                            }
                        }
                    }
                }

                if(SNS_TP_NAVER.equals(socialLoginRvo.getSnsTpCd())) {
                    if(!isEmpty(socialLoginRvo) && !isEmpty(socialLoginRvo.getGender())) {
                        if(socialLoginRvo.getGender().equals("M")) {
                            gnrTpCd = "1";
                        } else {
                            gnrTpCd = "2";
                        }
                    }
                    if(!isEmpty(socialLoginRvo) && !isEmpty(socialLoginRvo.getMobile())) {
                        phoneNo = socialLoginRvo.getMobile().replaceAll("[^0-9]", "");
                        socialLoginRvo.setMobile(socialLoginRvo.getMobile().replaceAll("[^0-9]", ""));
                    }
                }

                if(SNS_TP_KAKAOTALK.equals(socialLoginRvo.getSnsTpCd())) {
                    if(!isEmpty(socialLoginRvo) && !isEmpty(socialLoginRvo.getGender())) {
                        if(socialLoginRvo.getGender().equals("male")) {
                            gnrTpCd = "1";
                        } else {
                            gnrTpCd = "2";
                        }
                    }
                }

                if(SNS_TP_APPCRD.equals(socialLoginRvo.getSnsTpCd())) {
                    if(!isEmpty(socialLoginRvo) && !isEmpty(socialLoginRvo.getGender())) {
                        if(socialLoginRvo.getGender().equals("M")) {
                            gnrTpCd = "1";
                        } else {
                            gnrTpCd = "2";
                        }
                    }
                }

                String birth = socialLoginRvo.getBirthday().replaceAll("[^0-9]", "");

                String birthYear = "";
                String birthMonth = "";
                String birthDay = "";

                if (birth.length() == 8) {
                    birthYear = birth.substring(0, 4);
                    birthMonth = birth.substring(4, 6);
                    birthDay = birth.substring(6);
                } else if (birth.length() == 6) {
                    birthYear = birth.substring(0, 2);
                    birthMonth = birth.substring(2, 4);
                    birthDay = birth.substring(4);
                } else if (birth.length() == 4) {
                    birthMonth = birth.substring(0, 2);
                    birthDay = birth.substring(2);
                    if (socialLoginRvo.getBirthyear() != null && !socialLoginRvo.getBirthyear().isEmpty()) {
                        birthYear = socialLoginRvo.getBirthyear();
                    } else {
                        birthMonth = "";
                        birthDay = "";
                    }
                }

                birth = birthYear + birthMonth + birthDay;

                String intgBirDate = intgUserInfo.getBirDate().substring(0, 10).replace("-", "");

                LOG.info("[getSocialLoginInfo] ci ::: {}", ci);
                LOG.info("[getSocialLoginInfo] cstNm ::: {}", cstNm);
                LOG.info("[getSocialLoginInfo] gnrTpCd ::: {}", gnrTpCd);
                LOG.info("[getSocialLoginInfo] phoneNo ::: {}", phoneNo);
                LOG.info("[getSocialLoginInfo] birth ::: {}", birth);

                // 모든정보가 있을 경우만 비교, 일부정보가 없으면 본인인증 후 비교
                if(!isEmpty(ci) &&
                   !isEmpty(cstNm) &&
                   !isEmpty(phoneNo) &&
                   !isEmpty(birth) &&
                   !isEmpty(gnrTpCd)) {
                    // 통합 계정이 존재하고, 인증정보가 동일할 경우
                    if(!isEmpty(intgUserInfo) &&
                            intgUserInfo.getUmmrYn().equals(YN_Y) &&
                            intgUserInfo.getCustNm().equals(cstNm) &&
                            intgUserInfo.getCrtfTelNo().equals(phoneNo) &&
                            intgBirDate.equals(birth) &&
                            intgUserInfo.getGnrTpCd().equals(gnrTpCd)) {
                        // SNS 회원 정보를 조회하고, 존재하면 해당 SNS_ID를 조회된 SNS_ID로 업데이트한다.
                        socialLoginRvo.setCstId(intgUserInfo.getCustId());
                        socialLoginRvo.setProviderUserId(null);
                        customerSnsLinkRvo = getCustomerSnsLink(socialLoginRvo);
                    } else {
                        // 인증정보 불일치일 경우 저장한 SNS 유저정보 삭제
                        LOG.info("[getSocialLoginInfo] 인증정보 불일치 cstNm ::: {}", intgUserInfo.getCustNm());
                        LOG.info("[getSocialLoginInfo] 인증정보 불일치 gnrTpCd ::: {}", intgUserInfo.getGnrTpCd());
                        LOG.info("[getSocialLoginInfo] 인증정보 불일치 phoneNo ::: {}", intgUserInfo.getCrtfTelNo());
                        LOG.info("[getSocialLoginInfo] 인증정보 불일치 birth ::: {}", intgBirDate);
                        SessionUtil.setSnsUser(null);
                        newJoinNeedYn = "N";
                    }
                    socialLoginRvo.setProviderUserId(snsUsrId);
                }
            }
        }
        
        // 미통합 SNS 계정이 있을 경우, SNS 인증정보를 우선으로 사용(NULL이여도)
        if(customerSnsLinkRvo != null && customerSnsLinkRvo.getUmmrYn().equals(YN_N)) {
            customerSnsLinkRvo.setCi(socialLoginRvo.getCi());
            customerSnsLinkRvo.setEmail(socialLoginRvo.getEmail());
            customerSnsLinkRvo.setCstNm(socialLoginRvo.getNickName());
            customerSnsLinkRvo.setBirthday(socialLoginRvo.getBirthday());
            customerSnsLinkRvo.setGender(socialLoginRvo.getGender());

            // 네이버 카카오, 보정처리 추가
            if(StringUtil.isNotEmpty(socialLoginRvo.getPhoneNo())) {
                if(socialLoginRvo.getSnsTpCd().equals("03")) {
                    int phoneStart = socialLoginRvo.getPhoneNo().indexOf("10");

                    if(phoneStart < 0) {
                        customerSnsLinkRvo.setPhoneNo("");
                    } else {
                        // 국가 번호가 같이 넘어오는 전화번호의 경우
                        if(phoneStart > 2) {
                            // 국가 번호 82(대한민국) 존재여부 확인
                            if(socialLoginRvo.getPhoneNo().indexOf("+82") >= 0) {
                                phoneNo = "0"+socialLoginRvo.getPhoneNo().substring(phoneStart).replaceAll("[^0-9]","");
                                customerSnsLinkRvo.setPhoneNo(String.valueOf(phoneNo));
                            } else {
                                customerSnsLinkRvo.setPhoneNo("");
                            }
                        } else {
                            phoneNo = "0"+socialLoginRvo.getPhoneNo().substring(phoneStart).replaceAll("[^0-9]","");
                            customerSnsLinkRvo.setPhoneNo(String.valueOf(phoneNo));
                        }
                    }
                } else {
                    customerSnsLinkRvo.setPhoneNo(String.valueOf(socialLoginRvo.getPhoneNo()));
                }
            }

            if(SNS_TP_NAVER.equals(socialLoginRvo.getSnsTpCd())) {
                customerSnsLinkRvo.setBirthyear(socialLoginRvo.getBirthyear());
                // 휴대폰번호에 하이픈이 있으면 제거
                if(!isEmpty(socialLoginRvo) && !isEmpty(socialLoginRvo.getMobile())) {
                    customerSnsLinkRvo.setMobile(socialLoginRvo.getMobile().replaceAll("[^0-9]", ""));
                }
            }
        }

        if(SNS_TP_KAKAOTALK.equals(socialLoginRvo.getSnsTpCd()) || SNS_TP_NAVER.equals(socialLoginRvo.getSnsTpCd())) {
            if(socialLoginRvo.getTerms() != null && customerSnsLinkRvo != null) {
                customerSnsLinkRvo.setServiceTerms(socialLoginRvo.getTerms());
                // 마지막 약관이 맞춤상품 추천
                if(StringUtil.isNotEmpty(customerSnsLinkRvo.getServiceTerms().get("terms_b2c_05")) && (boolean)customerSnsLinkRvo.getServiceTerms().get("terms_b2c_05") == true) {
                    customerSnsLinkRvo.setRmdPrdRcvYn("Y");
                } else {
                    customerSnsLinkRvo.setRmdPrdRcvYn("N");
                }
                LOG.info("rmdPrdRcvYn : {}", customerSnsLinkRvo.getRmdPrdRcvYn());
            }
        }
        
        LOG.info(">>>>> svo getPrinfoSprnStorYn() {}", svo.getPrinfoSprnStorYn());
        
        /* 복원 대상 이라면, 복원 시킴 */
        if (customerSnsLinkRvo != null && !CommonUtil.nvl(svo.getPrinfoSprnStorYn()).contentEquals("") && svo.getPrinfoSprnStorYn().equalsIgnoreCase("Y") && !CommonUtil.nvl(customerSnsLinkRvo.getPrinfoSprnStorYn()).contentEquals("") ) {
            if(svo.getPrinfoSprnStorYn().equalsIgnoreCase(customerSnsLinkRvo.getPrinfoSprnStorYn())) {
                CustomerRestoreSVO cstRestoreSVO = new CustomerRestoreSVO();
                cstRestoreSVO.setMdfprId(svo.getMdfprId());
                cstRestoreSVO.setInstprId(svo.getInstprId());
                cstRestoreSVO.setCstId(customerSnsLinkRvo.getCstId());
                
                int bscAddrCnt  = customerService.searchBscAddrYCnt(cstRestoreSVO);
                if(bscAddrCnt > 1) { // 기본 배송지가 2개 이상 > 가장 최근거(CST_DLV_ADDR_ID가 제일 큰거)의 사용여부 Y 업데이트하고 나머지 것들은 기본배송지 N으로 업데이트
                    CustomerRestoreRVO maxDlvAddrIdRvo = customerService.maxDlvAddrId(cstRestoreSVO);
                    cstRestoreSVO.setManyBscAddrY("Y");
                    cstRestoreSVO.setCstDlvAddrId(maxDlvAddrIdRvo.getCstDlvAddrId());
                }
                
                customerService.restoreCustomerInfo(cstRestoreSVO);
                customerSnsLinkRvo.setPrinfoSprnStorYn("N");
                customerSnsLinkRvo.setReStorePrinfoYN("Y");
                LOG.debug(">>>>> getSocialLoginInfo restoreCustomerInfo - OK");
            }
        }

        // 기존에 등록된 sns 계정이라면 토큰 업데이트를 진행한다.
        if (customerSnsLinkRvo != null) {
            updateSnsInfo(socialLoginRvo);      
            customerSnsLinkRvo.setSnsLinkYn("Y");         
        } else {
            customerSnsLinkRvo  = new CustomerSnsLinkRVO();

            customerSnsLinkRvo.setSnsTpCd(socialLoginRvo.getSnsTpCd());
            customerSnsLinkRvo.setSnsUsrId(socialLoginRvo.getProviderUserId());
            customerSnsLinkRvo.setDsyUsrNm(String.valueOf(socialLoginRvo.getNickName()));
            customerSnsLinkRvo.setPrflAddrVal(String.valueOf(socialLoginRvo.getProfileImage()));
            customerSnsLinkRvo.setImgAddrVal(String.valueOf(socialLoginRvo.getThumbnailImage()));
            customerSnsLinkRvo.setAccsTokenVal(socialLoginRvo.getAccessToken());
            customerSnsLinkRvo.setUpdTokenVal(socialLoginRvo.getRefreshToken());
            
            customerSnsLinkRvo.setEmail(socialLoginRvo.getEmail());
            customerSnsLinkRvo.setBirthday(socialLoginRvo.getBirthday());
            customerSnsLinkRvo.setGender(socialLoginRvo.getGender());
            customerSnsLinkRvo.setCi(socialLoginRvo.getCi());
            
            /* 카카오 싱크 추가 */
            if(StringUtil.isNotEmpty(socialLoginRvo.getPhoneNo())) {
            	if(socialLoginRvo.getSnsTpCd().equals("03")) {
            		int phoneStart = socialLoginRvo.getPhoneNo().indexOf("10");
            		
            		if(phoneStart < 0) {
            			customerSnsLinkRvo.setPhoneNo("");
            		} else {
            			// 국가 번호가 같이 넘어오는 전화번호의 경우
            			if(phoneStart > 2) {
            				// 국가 번호 82(대한민국) 존재여부 확인
            				if(socialLoginRvo.getPhoneNo().indexOf("+82") >= 0) {
            					phoneNo = "0"+socialLoginRvo.getPhoneNo().substring(phoneStart).replaceAll("[^0-9]","");
                            	customerSnsLinkRvo.setPhoneNo(String.valueOf(phoneNo));
            				} else {
            					customerSnsLinkRvo.setPhoneNo("");
            				}
            			} else {
	            			phoneNo = "0"+socialLoginRvo.getPhoneNo().substring(phoneStart).replaceAll("[^0-9]","");
	                    	customerSnsLinkRvo.setPhoneNo(String.valueOf(phoneNo));
            			}
            		}
            	} else {
            		customerSnsLinkRvo.setPhoneNo(String.valueOf(socialLoginRvo.getPhoneNo()));
            	}
            }

            if(SNS_TP_NAVER.equals(socialLoginRvo.getSnsTpCd())) {
                customerSnsLinkRvo.setBirthyear(socialLoginRvo.getBirthyear());
                // 휴대폰번호에 하이픈이 있으면 제거
                // 휴대폰번호에 하이픈이 있으면 제거
                if(!isEmpty(socialLoginRvo) && !isEmpty(socialLoginRvo.getMobile())) {
                    customerSnsLinkRvo.setMobile(socialLoginRvo.getMobile().replaceAll("[^0-9]", ""));
                }
                if(socialLoginRvo.getTerms() != null) {
                    customerSnsLinkRvo.setServiceTerms(socialLoginRvo.getTerms());
                }
            }

            if(SNS_TP_KAKAOTALK.equals(socialLoginRvo.getSnsTpCd()) || SNS_TP_NAVER.equals(socialLoginRvo.getSnsTpCd())) {
                if(socialLoginRvo.getTerms() != null) {
                    customerSnsLinkRvo.setServiceTerms(socialLoginRvo.getTerms());
                    // 마지막 약관이 맞춤상품 추천
                    if(StringUtil.isNotEmpty(customerSnsLinkRvo.getServiceTerms().get("terms_b2c_05")) && (boolean)customerSnsLinkRvo.getServiceTerms().get("terms_b2c_05") == true) {
                        customerSnsLinkRvo.setRmdPrdRcvYn("Y");
                    } else {
                        customerSnsLinkRvo.setRmdPrdRcvYn("N");
                    }
                    LOG.info("rmdPrdRcvYn : {}", customerSnsLinkRvo.getRmdPrdRcvYn());
                }
            }
            
            if(!SNS_TP_FACEBOOK.equals(socialLoginRvo.getSnsTpCd())) {
                if(isEmpty(socialLoginRvo.getExpireTime())) {
                    customerSnsLinkRvo.setAccsTokenExprTimeVal("0");
                } else {
                    customerSnsLinkRvo.setAccsTokenExprTimeVal(socialLoginRvo.getExpireTime());
                }
            } else {
                customerSnsLinkRvo.setAccsTokenExprTimeVal(socialLoginRvo.getExpireTime());
            }
        }

        if(!isEmpty(customerSnsLinkRvo)) {
            customerSnsLinkRvo.setNewJoinNeedYn(newJoinNeedYn);
        }

        return customerSnsLinkRvo;
    }
    
    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.SnsAuthService#getSocialLoginInfo(com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO)
     */
    @Override
    public CustomerSnsLinkRVO getSocialLoginInfoApp(SocialLoginAppSVO svo) throws RestException {
    	SocialLoginRVO      socialLoginRvo      = new SocialLoginRVO();
    	CustomerSnsLinkRVO  customerSnsLinkRvo  = new CustomerSnsLinkRVO();
        String newJoinNeedYn = "N";
    	
    	// sns code를 사용하여 sns id를 가져온다.
    	//socialLoginRvo      = getSnsInfo(svo);

        LOG.info("[getSocialLoginInfoApp] SocialLoginAppSVO DsyUsrNm {}", svo.getDsyUsrNm());
        LOG.info("[getSocialLoginInfoApp] SocialLoginAppSVO email {}", svo.getEmail());
        LOG.info("[getSocialLoginInfoApp] SocialLoginAppSVO birthday {}", svo.getBirthDay());
        LOG.info("[getSocialLoginInfoApp] SocialLoginAppSVO gender {}", svo.getGender());
        
        LOG.info("[getSocialLoginInfoApp]socialLoginRvo getPhoneNo {}", svo.getPhoneNo());
        LOG.info("[getSocialLoginInfoApp] socialLoginRvo getPhoneNumber {}", svo.getPhoneNumber());
        LOG.info("[getSocialLoginInfoApp] socialLoginRvo nation {}", svo.getNation());
        LOG.info("[getSocialLoginInfoApp]socialLoginRvo ci {}", svo.getCi());
        LOG.info("[getSocialLoginInfoApp]socialLoginRvo di {}", svo.getDi());
        
    	// 기존에 getSnsInfo 호출하던 정보를 APP에서 받아온다. 
    	BeanUtils.copyProperties(svo, socialLoginRvo);
    	socialLoginRvo.setProviderUserId(svo.getSnsUsrId());
    	socialLoginRvo.setNickName(svo.getDsyUsrNm());
    	
    	socialLoginRvo.setAccessToken(svo.getAccsTokenVal());
    	socialLoginRvo.setRefreshToken(svo.getUpdTokenVal());
    	socialLoginRvo.setExpireTime(svo.getAccsTokenExprTimeVal());
    	
    	socialLoginRvo.setEmail(svo.getEmail());
    	socialLoginRvo.setGender(svo.getGender());
    	socialLoginRvo.setBirthday(svo.getBirthDay());
    	
    	
    	//카카오싱크 정보 추가
    	if(StringUtil.isNotEmpty(svo.getUsrNm())) {
    		socialLoginRvo.setNickName(svo.getUsrNm());
    	}
    	if(StringUtil.isNotEmpty(svo.getBirthYear())) {
    		socialLoginRvo.setBirthday(svo.getBirthYear() + svo.getBirthDay());
    	}
    	if(StringUtil.isNotEmpty(svo.getPhoneNumber())) {
    		socialLoginRvo.setPhoneNo(svo.getPhoneNumber());
    	}
    	
    	if(svo.getTerms() != null && svo.getTerms().size() > 0) {
    		socialLoginRvo.setTerms(svo.getTerms());
    	}
        
    	// 앱카드 추가
    	socialLoginRvo.setDi(svo.getSnsUsrId());
    	if(StringUtil.isNotEmpty(svo.getPhoneNo())) {
    		socialLoginRvo.setPhoneNo(svo.getPhoneNo());
    	}
        socialLoginRvo.setNation(svo.getNation());
        socialLoginRvo.setCi(svo.getCi());
        socialLoginRvo.setToken(svo.getToken());
        socialLoginRvo.setAuthToken(svo.getAuthToken());
        socialLoginRvo.setLnkTpCd(svo.getLnkTpCd());
        
    	// sns id로 현재 등록된 사용자 정보를 가져온다.
    	customerSnsLinkRvo  = getCustomerSnsLink(socialLoginRvo);

        // 미통합 SNS 계정정보가 없을 경우, 통합 후 연동을 위해 세션에 저장
        if(isEmpty(customerSnsLinkRvo)) {
            try {
                newJoinNeedYn = "Y";

                LOG.info("[getSocialLoginInfoApp] setSnsUser ::: {}", socialLoginRvo);
                SessionUtil.setSnsUser(objectMapper.writeValueAsString(socialLoginRvo));
            } catch (Exception e) {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "SNS 유저 정보 저장 중 오류가 발생했습니다.");
            }
        } else {
            LOG.info("[getSocialLoginInfoApp] NotNull customerSnsLinkRvo ::: {}", customerSnsLinkRvo);
        }

        String gnrTpCd = socialLoginRvo.getGender();
        String phoneNo = socialLoginRvo.getPhoneNo();
        String cstNm = socialLoginRvo.getNickName();
        String ci = socialLoginRvo.getCi();

        // 등록된 고객정보가 없지만, SNS에서 조회된 CI와 전화번호가 있는 경우
        if(isEmpty(customerSnsLinkRvo) && !isEmpty(socialLoginRvo.getCi()) && (!isEmpty(socialLoginRvo.getPhoneNo()) || !isEmpty(socialLoginRvo.getMobile()))) {
            // CI와 휴대폰번호가 있을 경우 통합 계정존재여부 확인
            CustomerFindSVO customerFindSVO = new CustomerFindSVO();
            customerFindSVO.setCi(socialLoginRvo.getCi());
            CustomerFindRVO intgUserInfo = customerService.findCustomerByCi(customerFindSVO);
            String snsUsrId = socialLoginRvo.getProviderUserId();

            // 통합유저 정보가 있을 경우
            if(!isEmpty(intgUserInfo)) {
                /* 카카오 싱크 추가 */
                if(StringUtil.isNotEmpty(socialLoginRvo.getPhoneNo())) {
                    if(socialLoginRvo.getSnsTpCd().equals(SNS_TP_KAKAOTALK)) {
                        int phoneStart = socialLoginRvo.getPhoneNo().indexOf("10");

                        if(phoneStart < 0) {
                            socialLoginRvo.setPhoneNo("");
                        } else {
                            // 국가 번호가 같이 넘어오는 전화번호의 경우
                            if(phoneStart > 2) {
                                // 국가 번호 82(대한민국) 존재여부 확인
                                if(socialLoginRvo.getPhoneNo().indexOf("+82") >= 0) {
                                    phoneNo = "0"+socialLoginRvo.getPhoneNo().substring(phoneStart).replaceAll("[^0-9]","");
                                    socialLoginRvo.setPhoneNo(phoneNo);
                                } else {
                                    socialLoginRvo.setPhoneNo("");
                                }
                            } else {
                                phoneNo = "0"+socialLoginRvo.getPhoneNo().substring(phoneStart).replaceAll("[^0-9]","");
                                socialLoginRvo.setPhoneNo(phoneNo);
                            }
                        }
                    }
                }

                if(SNS_TP_NAVER.equals(socialLoginRvo.getSnsTpCd())) {
                    if(!isEmpty(socialLoginRvo) && !isEmpty(socialLoginRvo.getGender())) {
                        if(socialLoginRvo.getGender().equals("M")) {
                            gnrTpCd = "1";
                        } else {
                            gnrTpCd = "2";
                        }
                    }
                    if(!isEmpty(socialLoginRvo) && !isEmpty(socialLoginRvo.getMobile())) {
                        phoneNo = socialLoginRvo.getMobile().replaceAll("[^0-9]", "");
                        socialLoginRvo.setMobile(socialLoginRvo.getMobile().replaceAll("[^0-9]", ""));
                    }
                }

                if(SNS_TP_KAKAOTALK.equals(socialLoginRvo.getSnsTpCd())) {
                    if(!isEmpty(socialLoginRvo) && !isEmpty(socialLoginRvo.getGender())) {
                        if(socialLoginRvo.getGender().equals("male")) {
                            gnrTpCd = "1";
                        } else {
                            gnrTpCd = "2";
                        }
                    }
                }

                if(SNS_TP_APPCRD.equals(socialLoginRvo.getSnsTpCd())) {
                    if(!isEmpty(socialLoginRvo) && !isEmpty(socialLoginRvo.getGender())) {
                        if(socialLoginRvo.getGender().equals("M")) {
                            gnrTpCd = "1";
                        } else {
                            gnrTpCd = "2";
                        }
                    }
                }

                String birth = socialLoginRvo.getBirthday().replaceAll("[^0-9]", "");

                String birthYear = "";
                String birthMonth = "";
                String birthDay = "";

                if (birth.length() == 8) {
                    birthYear = birth.substring(0, 4);
                    birthMonth = birth.substring(4, 6);
                    birthDay = birth.substring(6);
                } else if (birth.length() == 6) {
                    birthYear = birth.substring(0, 2);
                    birthMonth = birth.substring(2, 4);
                    birthDay = birth.substring(4);
                } else if (birth.length() == 4) {
                    birthMonth = birth.substring(0, 2);
                    birthDay = birth.substring(2);
                    if (socialLoginRvo.getBirthyear() != null && !socialLoginRvo.getBirthyear().isEmpty()) {
                        birthYear = socialLoginRvo.getBirthyear();
                    } else {
                        birthMonth = "";
                        birthDay = "";
                    }
                }

                birth = birthYear + birthMonth + birthDay;

                String intgBirDate = intgUserInfo.getBirDate().substring(0, 10).replace("-", "");

                LOG.info("[getSocialLoginInfoApp] ci ::: {}", ci);
                LOG.info("[getSocialLoginInfoApp] cstNm ::: {}", cstNm);
                LOG.info("[getSocialLoginInfoApp] gnrTpCd ::: {}", gnrTpCd);
                LOG.info("[getSocialLoginInfoApp] phoneNo ::: {}", phoneNo);
                LOG.info("[getSocialLoginInfoApp] birth ::: {}", birth);

                // 모든정보가 있을 경우만 비교, 일부정보가 없으면 본인인증 후 비교
                if(!isEmpty(ci) &&
                        !isEmpty(cstNm) &&
                        !isEmpty(phoneNo) &&
                        !isEmpty(birth) &&
                        !isEmpty(gnrTpCd)) {
                    // 통합 계정이 존재하고, 인증정보가 동일할 경우
                    if(!isEmpty(intgUserInfo) &&
                            intgUserInfo.getUmmrYn().equals(YN_Y) &&
                            intgUserInfo.getCustNm().equals(cstNm) &&
                            intgUserInfo.getCrtfTelNo().equals(phoneNo) &&
                            intgBirDate.equals(birth) &&
                            intgUserInfo.getGnrTpCd().equals(gnrTpCd)) {
                        // SNS 회원 정보를 조회하고, 존재하면 해당 SNS_ID를 조회된 SNS_ID로 업데이트한다.
                        socialLoginRvo.setCstId(intgUserInfo.getCustId());
                        socialLoginRvo.setProviderUserId(null);
                        customerSnsLinkRvo = getCustomerSnsLink(socialLoginRvo);
                    } else {
                        // 인증정보 불일치일 경우 저장한 SNS 유저정보 삭제
                        LOG.info("[getSocialLoginInfoApp] 인증정보 불일치 cstNm ::: {}", intgUserInfo.getCustNm());
                        LOG.info("[getSocialLoginInfoApp] 인증정보 불일치 gnrTpCd ::: {}", intgUserInfo.getGnrTpCd());
                        LOG.info("[getSocialLoginInfoApp] 인증정보 불일치 phoneNo ::: {}", intgUserInfo.getCrtfTelNo());
                        LOG.info("[getSocialLoginInfoApp] 인증정보 불일치 birth ::: {}", intgBirDate);
                        SessionUtil.setSnsUser(null);
                        newJoinNeedYn = "N";
                    }
                    socialLoginRvo.setProviderUserId(snsUsrId);
                }
            }
        }
    	
    	/* 복원 대상 이라면, 복원 시킴 */
        if (customerSnsLinkRvo != null && !CommonUtil.nvl(svo.getPrinfoSprnStorYn()).contentEquals("") && svo.getPrinfoSprnStorYn().equalsIgnoreCase("Y") && !CommonUtil.nvl(customerSnsLinkRvo.getPrinfoSprnStorYn()).contentEquals("") ) {
            if(svo.getPrinfoSprnStorYn().equalsIgnoreCase(customerSnsLinkRvo.getPrinfoSprnStorYn())) {
                CustomerRestoreSVO cstRestoreSVO = new CustomerRestoreSVO();
                cstRestoreSVO.setMdfprId(svo.getMdfprId());
                cstRestoreSVO.setInstprId(svo.getInstprId());
                cstRestoreSVO.setCstId(customerSnsLinkRvo.getCstId());
                int bscAddrCnt  = customerService.searchBscAddrYCnt(cstRestoreSVO);
                if(bscAddrCnt > 1) { // 기본 배송지가 2개 이상 > 가장 최근거(CST_DLV_ADDR_ID가 제일 큰거)의 사용여부 Y 업데이트하고 나머지 것들은 기본배송지 N으로 업데이트
                    CustomerRestoreRVO maxDlvAddrIdRvo = customerService.maxDlvAddrId(cstRestoreSVO);
                    cstRestoreSVO.setManyBscAddrY("Y");
                    cstRestoreSVO.setCstDlvAddrId(maxDlvAddrIdRvo.getCstDlvAddrId());
                }
                customerService.restoreCustomerInfo(cstRestoreSVO);
                customerSnsLinkRvo.setPrinfoSprnStorYn("N");
                customerSnsLinkRvo.setReStorePrinfoYN("Y");
                LOG.debug(">>>>> getSocialLoginInfo restoreCustomerInfo - OK");
            }
        }
        
    	// 기존에 등록된 sns 계정이라면 토큰 업데이트를 진행한다.
    	if (customerSnsLinkRvo != null) {
    		updateSnsInfo(socialLoginRvo);
    		customerSnsLinkRvo.setSnsLinkYn("Y");
    		
    		// 앱카드 추가
    		if(socialLoginRvo.getSnsTpCd().equals(SNS_TP_APPCRD)) {
    		    CustomerSnsLinkSaveSVO saveSvo = new CustomerSnsLinkSaveSVO();
                saveSvo.setAuthToken(svo.getAuthToken());
                saveSvo.setCstId(customerSnsLinkRvo.getCstId());
                CommonUtil.setSystemId(saveSvo);
                LOG.info(">>>>> 인증 토큰 갱신(updateSnsInfo) StoreUserNo({}) authToken({})" , saveSvo.getCstId(), saveSvo.getAuthToken());
    		    snsAuthMainDbMapper.updateAppCrdLnk(saveSvo);
    		}
    		
    	} else {
    		customerSnsLinkRvo  = new CustomerSnsLinkRVO();
    		
    		customerSnsLinkRvo.setSnsTpCd(socialLoginRvo.getSnsTpCd());
    		customerSnsLinkRvo.setSnsUsrId(socialLoginRvo.getProviderUserId());
    		customerSnsLinkRvo.setDsyUsrNm(String.valueOf(socialLoginRvo.getNickName()));
    		customerSnsLinkRvo.setPrflAddrVal(String.valueOf(socialLoginRvo.getProfileImage()));
    		customerSnsLinkRvo.setImgAddrVal(String.valueOf(socialLoginRvo.getThumbnailImage()));
    		customerSnsLinkRvo.setAccsTokenVal(socialLoginRvo.getAccessToken());
    		customerSnsLinkRvo.setUpdTokenVal(socialLoginRvo.getRefreshToken());
    		
    		// 앱카드 추가
            if(socialLoginRvo.getSnsTpCd().equals(SNS_TP_APPCRD)) {
                customerSnsLinkRvo.setPhoneNo(socialLoginRvo.getPhoneNo());
                
                customerSnsLinkRvo.setNation(socialLoginRvo.getNation());
                customerSnsLinkRvo.setCi(socialLoginRvo.getCi());
                customerSnsLinkRvo.setDi(socialLoginRvo.getDi());
                customerSnsLinkRvo.setToken(socialLoginRvo.getToken());
                customerSnsLinkRvo.setAuthToken(socialLoginRvo.getAuthToken());
                customerSnsLinkRvo.setNation(socialLoginRvo.getNation());
                customerSnsLinkRvo.setLnkTpCd(socialLoginRvo.getLnkTpCd());
            }
    		
    		if(!SNS_TP_FACEBOOK.equals(socialLoginRvo.getSnsTpCd())) {
    			if(isEmpty(socialLoginRvo.getExpireTime())) {
    				customerSnsLinkRvo.setAccsTokenExprTimeVal("0");
    			} else {
    				customerSnsLinkRvo.setAccsTokenExprTimeVal(socialLoginRvo.getExpireTime());
    			}
    		} else {
    			customerSnsLinkRvo.setAccsTokenExprTimeVal(socialLoginRvo.getExpireTime());
    		}
    		
            customerSnsLinkRvo.setEmail(socialLoginRvo.getEmail());
            customerSnsLinkRvo.setBirthday(socialLoginRvo.getBirthday());
            customerSnsLinkRvo.setGender(socialLoginRvo.getGender());
            
            // 카카오싱크 휴대폰번호
            if(StringUtil.isNotEmpty(socialLoginRvo.getPhoneNo())) {
            	if(socialLoginRvo.getSnsTpCd().equals("03")) {
            		int phoneStart = socialLoginRvo.getPhoneNo().indexOf("10");
            		
            		if(phoneStart < 0) {
            			customerSnsLinkRvo.setPhoneNo("");
            		} else {
            			// 국가 번호가 같이 넘어오는 전화번호의 경우
            			if(phoneStart > 2) {
            				// 국가 번호 82(대한민국) 존재여부 확인
            				if(socialLoginRvo.getPhoneNo().indexOf("+82") >= 0) {
            					phoneNo = "0"+socialLoginRvo.getPhoneNo().substring(phoneStart).replaceAll("[^0-9]","");
                            	customerSnsLinkRvo.setPhoneNo(String.valueOf(phoneNo));
            				} else {
            					customerSnsLinkRvo.setPhoneNo("");
            				}
            			} else {
	            			phoneNo = "0"+socialLoginRvo.getPhoneNo().substring(phoneStart).replaceAll("[^0-9]","");
	                    	customerSnsLinkRvo.setPhoneNo(String.valueOf(phoneNo));
            			}
            		}
            	} else {
            		customerSnsLinkRvo.setPhoneNo(String.valueOf(socialLoginRvo.getPhoneNo()));
            	}
            }
            
            // 카카오싱크 약관동의여부
            if(socialLoginRvo.getTerms() != null && socialLoginRvo.getTerms().size() > 0) {
            	customerSnsLinkRvo.setServiceTerms(socialLoginRvo.getTerms());
            }
    		
    	}

        if(!isEmpty(customerSnsLinkRvo)) {
            customerSnsLinkRvo.setNewJoinNeedYn(newJoinNeedYn);
        }
    	
    	return customerSnsLinkRvo;
    }

    @Override
    public CustomerSnsLinkRVO getCustomerSnsLink(SocialLoginRVO socialLoginRvo) {

        CustomerSnsLinkSVO  svo                 = new CustomerSnsLinkSVO();

        svo.setCstId(socialLoginRvo.getCstId());
        svo.setSnsUsrId(socialLoginRvo.getProviderUserId());
        svo.setSnsTpCd(socialLoginRvo.getSnsTpCd());
        svo.setPrinfoSprnStorYn(socialLoginRvo.getPrinfoSprnStorYn());

        BeanUtils.copyProperties(socialLoginRvo, svo);

        return snsAuthMainDbMapper.getCustomerSnsLink(svo);
    }

    @Override
    public List<CustomerSnsLinkRVO> getCustomerSnsLinkByCstId(CustomerSnsLinkSVO  svo) {
        return snsAuthMainDbMapper.getListCustomerSnsLink(svo);
    }

    private boolean insertSnsInfoByToken(SocialLoginSVO socialLoginSvo) {
        CustomerSnsLinkSaveSVO saveSvo = new CustomerSnsLinkSaveSVO();

        saveSvo.setCstId(socialLoginSvo.getCstId());
        saveSvo.setSnsTpCd(socialLoginSvo.getSnsTpCd());
        saveSvo.setSnsUsrId(socialLoginSvo.getSnsUsrId());
        saveSvo.setPrflAddrVal(socialLoginSvo.getPrflAddrVal());
        saveSvo.setImgAddrVal(socialLoginSvo.getImgAddrVal());
        saveSvo.setAccsTokenVal(socialLoginSvo.getAccsTokenVal());
        saveSvo.setUpdTokenVal(socialLoginSvo.getUpdTokenVal());
        if(!SNS_TP_FACEBOOK.equals(socialLoginSvo.getSnsTpCd())) {
            if(isEmpty(socialLoginSvo.getAccsTokenExprTimeVal())) {
                saveSvo.setAccsTokenExprTimeVal("0");
            } else {
                saveSvo.setAccsTokenExprTimeVal(socialLoginSvo.getAccsTokenExprTimeVal());
            }
        } else {
            saveSvo.setAccsTokenExprTimeVal(socialLoginSvo.getAccsTokenExprTimeVal());
        }

        saveSvo.setInstprId(socialLoginSvo.getInstprId());
        saveSvo.setMdfprId(socialLoginSvo.getMdfprId());


        snsAuthMainDbMapper.insertCustomerSnsLink(saveSvo);
        return true;
    }

	@Override
	public boolean setSnsSecPwdInfoYn(SnsSecPwdInfoYnSVO svo) {
		// SNS 2차 비밀번호 정보 안내 변경
		return (snsAuthMainDbMapper.updateSnsSecPwdInfo(svo) > 0);
	}
	
	@Override
	public boolean setSnsSecPwd(SnsSecPwdSVO svo) {
		// SNS 2차 비밀번호 변경
		SnsSecPwdRVO	rvo = new SnsSecPwdRVO();
		
		rvo = getSnsSecPwdInfo(svo.getCstId());
		
		if (rvo != null){

            if (StringUtils.isEmpty(rvo.getSecPwd())) {
                svo.setInsertYn("Y");
            }
            
            svo.setSecPwd(passwordEncoder.encode(svo.getSecPwd()));
            
    
            return (snsAuthMainDbMapper.updateSnsSecPwd(svo) > 0);
        } else {
            return false;
        }
	}

	@Override
	public boolean verifySnsSecPwd(SnsSecPwdSVO svo) {
		SnsSecPwdRVO	rvo 		= getSnsSecPwdInfo(svo.getCstId());
        boolean     	bResult     = false;
        SnsSecPwdSVO    secPwSvo    = new SnsSecPwdSVO();
		
		if (!StringUtils.isEmpty(rvo.getSecPwd())) {
			bResult	= passwordEncoder.matches(svo.getSecPwd(), rvo.getSecPwd());
        }
        
        // 2차 비밀번호 사용 여부가 일치하지 않은경우 2차 비밀번호 사용여부 변경
        if(bResult && !rvo.getSecPwdUseFlag().equals(svo.getSecPwdUseFlag())) {
            BeanUtils.copyProperties(svo, secPwSvo);
            setSnsSecPwd(secPwSvo);
        }
		return bResult;
    }

	@Override
	public SnsSecPwdRVO getSnsSecPwdInfo(String cstId) {
		
		SnsSecPwdRVO	    rvo     = new SnsSecPwdRVO();
         List<SnsSecPwdRVO>	listRvo = new ArrayList<>();
         String				snsTpCd = "";
		
		if (!StringUtils.isEmpty(cstId)) {
            listRvo = snsAuthMainDbMapper.getSnsSecPwdInfo(cstId);

            if (listRvo != null && listRvo.size() > 0){

                if (listRvo.size() > 1 ){
                	
                	
                    rvo 	= listRvo.get(0); 
                    snsTpCd = rvo.getSnsTpCd();
                    String secPwdInfoYn = "N";

                    for (SnsSecPwdRVO snsRvo : listRvo){
                    	
                        if ("1".equals(snsRvo.getSecPwdUseFlag())){
                            BeanUtils.copyProperties(snsRvo, rvo);
                            rvo.setSnsTpCd(snsTpCd);
                        }
                        
                        if ("Y".equals(snsRvo.getSecPwdInfoYn())){
                        	//rvo.setSecPwdInfoYn("Y");
                        	secPwdInfoYn = "Y";
                        }
                    }
                    
                    rvo.setSecPwdInfoYn(secPwdInfoYn);
                    
                } else {
                    rvo = listRvo.get(0);
                }
            }
		}
		
		return rvo;
	}
    
    @Override
    public AppCardCustomerRVO reqTransNo(AppCardBaseSVO svo) throws RestException {
        
        AppCardCustomerRVO rvo = new AppCardCustomerRVO();
        
        try {
            
            // 인증 거래번호 발급 요청  
            RestResponse<AppCardCustomerRVO> response = (RestResponse<AppCardCustomerRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/cust/appCard/reqTransNo", svo, RestResponse.class, restUtil.getHeader()).getBody();
            
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                rvo = objectMapper.convertValue(response.getData(), AppCardCustomerRVO.class);
            }
        
        } catch (Exception e) {
            LOG.error(">>> 인증 거래번호 발급 요청 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "인증 거래번호 발급 요청이 실패 하였습니다.");
        }
        
        return rvo;
    }
    
    @Override
    public AppCardCustomerRVO reqAuthData(AppCardBaseSVO svo) throws RestException {
        
        AppCardCustomerRVO rvo = new AppCardCustomerRVO();
        
        try {
            
            // 인증 결과 조회  
            RestResponse<AppCardCustomerRVO> response = (RestResponse<AppCardCustomerRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/cust/appCard/reqAuthData", svo, RestResponse.class, restUtil.getHeader()).getBody();
            
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                rvo = objectMapper.convertValue(response.getData(), AppCardCustomerRVO.class);
            }
        
        } catch (Exception e) {
            LOG.error(">>> 인증 결과 조회 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "인증 결과 조회에 실패 하였습니다.");
        }
        
        return rvo;
    }
    
    @Override
    public AppCardCustomerRVO authPass(AppCardBaseSVO svo) throws RestException {
        
        AppCardCustomerRVO rvo = new AppCardCustomerRVO();
        
        try {
            
            // 로그인, 회원가입 , 토큰 인증 결과 통보  
            RestResponse<AppCardCustomerRVO> response = (RestResponse<AppCardCustomerRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/cust/appCard/authPass", svo, RestResponse.class, restUtil.getHeader()).getBody();
            
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                rvo = objectMapper.convertValue(response.getData(), AppCardCustomerRVO.class);
            }
        
        } catch (Exception e) {
            LOG.error(">>> 로그인, 회원가입 , 토큰 인증 결과 통보 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "로그인, 회원가입 , 토큰 인증 결과 통보에 실패 하였습니다.");
        }
        
        return rvo;
    }
    
    @Override
    public AppCardCustomerRVO reqAuthTokenData(AppCardBaseSVO svo) throws RestException {
        
        AppCardCustomerRVO rvo = new AppCardCustomerRVO();
        
        try {
            
            // 토큰 인증 요청  
            RestResponse<AppCardCustomerRVO> response = (RestResponse<AppCardCustomerRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/cust/appCard/reqAuthTokenData", svo, RestResponse.class, restUtil.getHeader()).getBody();
            
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                rvo = objectMapper.convertValue(response.getData(), AppCardCustomerRVO.class);
            }
        
        } catch (Exception e) {
            LOG.error(">>> 토큰 인증 요청 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "토큰 인증 요청이 실패 하였습니다.");
        }
        
        return rvo;
    }
    
	@SuppressWarnings("unchecked")
	@Override
	public AppCardAddrRVO appCrdAddrFind(AppCardAddrSVO svo) throws RestException {
		AppCardAddrRVO rvo = new AppCardAddrRVO();
		
		try {
			
			// 주소 조회
            RestResponse<AppCardAddrRVO> response = (RestResponse<AppCardAddrRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/cust/appCard/addrFind", svo, RestResponse.class, restUtil.getHeader()).getBody();
            
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                rvo = objectMapper.convertValue(response.getData(), AppCardAddrRVO.class);
            }
        
        } catch (Exception e) {
            LOG.error(">>> 주소 조회 에러:{}", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "주소 조회가 실패 하였습니다.");
        }
		
		return rvo;
	}
    
    @Override
    public AppCardCustomerRVO getAppCrdInfo(CustomerSnsLinkSVO  svo) {
        return snsAuthMainDbMapper.getAppCrdInfo(svo);
    }
    
    @Override
    public List<CustomerSnsLinkRVO> findCustomerByAppCrd(SocialLoginAppSVO svo) {
        return snsAuthMainDbMapper.findCustomerByAppCrd(svo);
    }

	@Override
	public CustomerSnsLinkRVO getAllianceCustomerSnsLink(SocialLoginRVO socialLoginRvo) {
		// TODO Auto-generated method stub
		CustomerSnsLinkRVO alliaceLinkRVO = snsAuthMainDbMapper.getAllianceCustomerSnsLink(socialLoginRvo);
		
		if(alliaceLinkRVO != null) {
			CustomerSnsLinkSVO  svo                 = new CustomerSnsLinkSVO();
	        svo.setCstId(alliaceLinkRVO.getCstId());
	        svo.setSnsUsrId(socialLoginRvo.getProviderUserId());
	        svo.setSnsTpCd(socialLoginRvo.getSnsTpCd());

	        //BeanUtils.copyProperties(socialLoginRvo, svo);

	        return snsAuthMainDbMapper.getCustomerSnsLinkForAlliance(svo);
		} else {
			return alliaceLinkRVO;
		}
	}
}
