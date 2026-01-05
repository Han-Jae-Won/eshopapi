package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.CustomerMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.KTMembersMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MessageMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.SnsAuthMainDbMapper;
import com.kth.nkshop.emtc.cstord.api.service.KTMembersService;
import com.kth.nkshop.emtc.cstord.api.service.PromotionService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkSaveSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.ktm.KTMRVO;
import com.kth.nkshop.emtc.domain.cst.ktm.KTMSVO;
import com.kth.nkshop.emtc.domain.cst.ktm.KTMembersCode;
import com.kth.nkshop.emtc.domain.cst.ktm.KtMembersApiRequest;
import com.kth.nkshop.emtc.domain.cst.message.SMSTemplateRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static com.kth.nkshop.emc.common.util.CodeConstants.BZET_VIP_CD;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_N;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;
import static com.kth.nkshop.emc.common.util.StringUtil.isEmpty;

/**
 * KT멤버스 서비스
 *
 * @author jungmo
 * @since 25. 5. 25.
 * @version 1.0
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 5. 25.        jungmo      최초 생성
 * </pre>
 */
@Service
@Slf4j
public class KTMembersServiceImpl implements KTMembersService {

    private final static String KTMBS_SMS_TEMPLATE_CODE = "1182";

    @Autowired
    private PromotionService promotionService;

    @Autowired
    private KTMembersMapper ktMembersMapper;

    @Autowired
    private CustomerMapper customerMapper;

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private SnsAuthMainDbMapper snsAuthMainDbMapper;

    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    @Autowired
    private RestUtil restUtil;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    /* Api 호출 URL */
    @Value("${api.bo.url}")
    private String boApiUrl;

    // 로얄티 암호화 키
    @Value("${ktmembers.encryptkey}")
    private String enCryptKey;

    // 로얄티 암호화 IV
    @Value("${ktmembers.encryptiv}")
    private String enCryptIv;

    @Value("${ktm.bzet}")
    private String ktmBzetCode;

    // Loyalty에서 부여한 System 코드(Lower Case)
    private static final String SYSTEM_CD = "ktagw";

    // Loyalty에서 제공한 상품 코드
    private static final String POINT_PD_CD = "GIFTSHOW01";

    // 고객인증타입 ( KT알파쇼핑은 N )
    private static final String AUTH_YN = "N";

    // 주문자와 고객과의 관계코드 ( KT알파쇼핑은 1 )
    private static final String CUST_RELN_CD = "1";

    // SAID 사용/사용 취소 시 필수값
    private static final String SAID = "";

    // CI로 가상주민번호 조회
    public static final String CI_SEARCH = "1";

    // MBR_ID로 가상주민번호 조회
    public static final String MBRID_SEARCH = "1";

    // 휴대폰번호로 가상주민번호 조회
    public static final String MDN_SEARCH = "T";

    // 멤버스 SNS 유형코드
    public static final String KTM_SNS_TP_CD = "07";


    /**
     * KT 멤버스 제휴연동
     * @param req
     * @return
     * @throws RestException
     */
    public RestResponse<Void> ktMembersInAppLink(KtMembersApiRequest.AuthByMbrId req) throws RestException {
        RestResponse<Void> res = new RestResponse<>();
        res.setResultCode(HttpStatus.OK.toString());
        res.setResultMessage("정상적으로 KT 멤버스 통합 연동이 완료되었습니다.");

        // CI가 없는 경우
        if(isEmpty(SessionUtil.getApCi())) {
            throw new RestException("인증 정보가 존재하지 않습니다.");
        }

        // KT 멤버스 회원ID가 없는 경우
        if(isEmpty(req.getMbrId())) {
            throw new RestException("KT 멤버스 고객ID는 필수 값 입니다..");
        }

        try {
            CustomerFindSVO customerFindSVO = new CustomerFindSVO();
            customerFindSVO.setCi(SessionUtil.getApCi());
            customerFindSVO.setKtBzetCode(ktmBzetCode);
            CustomerFindRVO rvo = customerMapper.findCustomerByCi(customerFindSVO);

            if(rvo != null) {
                CustomerSnsLinkSaveSVO saveSvo = new CustomerSnsLinkSaveSVO();

                // SNS 요청시 로그인 전이라면 해당 정보를 임시로 저장한다.
                saveSvo.setCstId(rvo.getCustId());
                saveSvo.setSnsTpCd(KTM_SNS_TP_CD);
                saveSvo.setSnsUsrId(req.getMbrId());

                // SNS 회원가입여부
                saveSvo.setSnsMmrJnYn("N");

                CommonUtil.setSystemId(saveSvo);

                try {
                    snsAuthMainDbMapper.insertCustomerSnsLink(saveSvo);
                } catch(Exception e) {
                    throw new RestException("기가입된 회원정보 입니다.");
                }

                /**
                 * KT 맴버스 회원여부 조회
                 */
                try{
                    KTMRVO result = getVirNumberByIpin(new KtMembersApiRequest.AuthByIpin(customerFindSVO.getCi()));
                    // KT가상주민번호 조회 성공 시 memberId로 KT가상주민번호 주입
                    if("0000".equals(result.getResultCode())) {
                        KTMRVO.AuthInfo authInfo = result.getAuthInfo();

                        KtMembersApiRequest.AuthByMbrId ktmReq = new KtMembersApiRequest.AuthByMbrId();
                        ktmReq.setMbrId(authInfo.getPartyidtfVirNumber());
                        KTMRVO ktRes = getOwnerInfoByMbrId(ktmReq);

                        if(ktRes != null && ktRes.getResultCode().equals("0000")) {
                            CustomerSVO svo = new CustomerSVO();
                            svo.setCstId(rvo.getCustId());

                            // KT 멤버십 최초 연동여부 조회
                            boolean ktmLinkYn = customerMapper.getBzetJoinYn(svo) > 0;

                            // 현재 등급 정보 조회
                            CustomerRVO gdRvo = customerMapper.searchCurrentCstGrade(svo);

                            // 제휴 등록, 갱신
                            svo.setBzetCode(ktmBzetCode);
                            svo.setBzetGdTpCd(BZET_VIP_CD);
                            svo.setMmsCunt("999");
                            CommonUtil.setSystemId(svo);

                            int cnt = customerMapper.upsertBzetCstGdD(svo);

                            if(cnt > 0) {
                                // 현재 등급 정보 재조회
                                CustomerRVO gradeRvo = customerMapper.searchCurrentCstGrade(svo);

                                // 통합회원만 등급 갱신
                                if(rvo.getUmmrYn().equals("Y")) {
                                    // KT 제휴 등급이 기존 등급보다 높은 경우 등급 갱신
                                    if(Integer.parseInt(svo.getBzetGdTpCd()) < Integer.parseInt(gdRvo.getCstGdTpCd())) {

                                        customerMapper.updateCstGdTpCd(svo);

                                        SessionUtil.setCstGdTpCd(svo.getBzetGdTpCd());
                                        //고객등급구분코드  200 : VVIP    210 : VIP    220 : 골드    230 : 실버    240 : WELCOME

                                        String cstGdTpCdNm = "WELCOME";
                                        switch (svo.getBzetGdTpCd()) {
                                            case "200":
                                                cstGdTpCdNm = "VVIP";
                                                break;
                                            case "210":
                                                cstGdTpCdNm = "VIP";
                                                break;
                                            case "220":
                                                cstGdTpCdNm = "GOLD";
                                                break;
                                            case "230":
                                                cstGdTpCdNm = "SILVER";
                                                break;
                                            case "240":
                                                cstGdTpCdNm = "WELCOME";
                                                break;
                                            default:
                                                break;
                                        }

                                        // 세션의 회원등급 갱신
                                        SessionUtil.setCstGdTpCd(svo.getBzetGdTpCd());
                                        SessionUtil.setCstGdTpCdNm(cstGdTpCdNm);
                                    }

                                    // 제휴정보 세션에 등록
                                    SessionUtil.setAllBzetNm(gradeRvo.getAllBzetNm());
                                    SessionUtil.setBzetLvYn(gradeRvo.getBzetLvYn());
                                }
                            }

                            try {
                                // 최초 연동일 경우, KT 연동 알림톡 발송, 가입 프로모션 지급
                                if(!ktmLinkYn) {
                                    try {
                                        // KT 가입 프로모션 지급
                                        ProvideCouponSVO pcSvo = new ProvideCouponSVO();
                                        pcSvo.setIseCstId(rvo.getCustId());
                                        pcSvo.setEmYn(rvo.getEmYn());
                                        pcSvo.setCstGdTpCd(svo.getBzetGdTpCd());
                                        pcSvo.setCstPstnClsCd(rvo.getCstPstnClsCd());
                                        CommonUtil.setSystemId(pcSvo);

                                        promotionService.provideGradeCoupon(pcSvo);
                                    } catch (Exception e) {
                                        log.error("KT 가입 프로모션 지급 중 오류가 발생했습니다. ::: {}", e.getMessage());
                                        throw new RestException(e.getMessage());
                                    }
                                    this.sendKtMbsLinkSms(gdRvo);
                                }
                            } catch (Exception e) {
                                log.error("KT 멤버십 연동 메시지 발송 중 오류가 발생했습니다. ::: {}", e.getMessage());
                                throw new RestException(e.getMessage());
                            }
                        }
                    }
                } catch (Exception e) {
                    log.error(e.getMessage());
                    throw new RestException("KT 멤버십 회원여부 조회 중 오류가 발생했습니다. ::: {}",e.getMessage());
                }
            } else {
                throw new RestException("통합 회원 정보를 찾을 수 없습니다.");
            }
        } catch(Exception e) {
            log.error("KT 멤버스 통합 연동 중 오류가 발생했습니다. ::: {}", e.getMessage());
            throw new RestException("KT 멤버스 통합 연동 중 오류가 발생했습니다.");
        }

        return res;
    }

    /**
     * KT 멤버십 회원 가상주민번호 조회 (IPIN)
     * @param req
     * IPIN_CI 고객CI
     * @return
     */
    @SuppressWarnings("unchecked")
    @Override
    public KTMRVO getVirNumberByIpin(KtMembersApiRequest.AuthByIpin req) throws RestException {
        KTMRVO rvo = null;
        KTMSVO.AuthByIpin svo = new KTMSVO.AuthByIpin();

        if(Objects.isNull(req.getIpinCi())) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "[ipinCi] CI는 필수 값입니다.");
        }

        // KT 멤버십 gateway 호출
        // 회원CI로 멤버십 조회
        if(!StringUtils.isEmpty(req.getIpinCi())) {
            svo.setIpinCi(req.getIpinCi());
            svo.setActionType(CI_SEARCH);
        }

        try {
            RestResponse<KTMRVO> restResponse = (RestResponse<KTMRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/cust/ktm/getCustomerIdentificationInfoRestJson", svo, RestResponse.class, restUtil.getHeader()).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), KTMRVO.class);
        } catch (Exception e) {
            log.error("[KT 가상주민번호 조회  (IPIN) Gateway 호출 오류 ===== ] {}", e.getMessage());
        }
        return rvo;
    }


    /**
     * KT 회원 프로필 정보 조회 (MbrId)
     * @param req
     * @return
     */
    public KTMRVO getOwnerInfoByMbrId(KtMembersApiRequest.AuthByMbrId req) throws RestException {
        KTMRVO rvo = new KTMRVO();
        KTMSVO.FindPoint svo = new KTMSVO.FindPoint();

        try {
            // 서버 IP저장
            svo.setSystemCd(SYSTEM_CD);                     // 로얄티에서 부여한 System 코드
            svo.setEndUserIp(this.getIpAddress());          // 서버IP
            svo.setMemberId(this.aesEncryptEcbBase64(req.getMbrId()));
            svo.setMemberType(this.aesEncryptEcbBase64(MBRID_SEARCH));

        } catch (Exception e) {
            log.error("[KT 고객 프로필 조회 (MbrId)  - 파라미터 파싱 중 오류 발생 ===== ] {}", e.getMessage());
            rvo.setResultCode(KTMembersCode.EXCEPTION.getCode());			        // 응답코드값
            rvo.setResultMsg(KTMembersCode.PARSE_EXCEPTION.getMessage());           // 응답메시지내용
            rvo.setSuccess(false);
        }

        try {
            RestResponse<KTMRVO> restResponse = (RestResponse<KTMRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/cust/ktm/getOwnerContactInfoByMbrIdRestJson", svo, RestResponse.class, restUtil.getHeader()).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), KTMRVO.class);
        } catch (Exception e) {
            log.error("[KT 고객 프로필 조회 (MbrId)  Gateway 호출 오류 ===== ] {}", e.getMessage());
            rvo.setResultCode(KTMembersCode.GW_EXCEPTION.getCode());			        // 응답코드값
            rvo.setResultMsg(KTMembersCode.GW_EXCEPTION.getMessage());                  // 응답메시지내용
            rvo.setSuccess(false);
        }
        return rvo;
    }

    /**
     * KT 멤버십 회원 프로필 조회 (CredentialId)
     * @param req
     * CREDENTIAL_ID KT CI
     * @return
     */
    @SuppressWarnings("unchecked")
    @Override
    public KTMRVO getOwnerInfoByCredentialId(KtMembersApiRequest.AuthByCredentialId req) throws RestException {
        KTMRVO rvo = null;
        KTMSVO.AuthByCredentialId svo = new KTMSVO.AuthByCredentialId();

        if(Objects.isNull(req.getCredentialId())) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "[CI] CredentialId는 필수 값입니다.");
        }

        // KT 멤버십 gateway 호출
        // 회원CI로 멤버십 조회
        if(!StringUtils.isEmpty(req.getCredentialId())) {
            svo.setCredentialId(req.getCredentialId());
        }

        try {
            RestResponse<KTMRVO> restResponse = (RestResponse<KTMRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/cust/ktm/getOwnerContactInfoByCredentialIdRestJson", svo, RestResponse.class, restUtil.getHeader()).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), KTMRVO.class);
        } catch (Exception e) {
            log.error("KT 고객 프로필 조회 (CredentialId)  Gateway 호출 오류 ===== ] {}", e.getMessage());
        }
        return rvo;
    }

    /**
     * 사용가능한 KT 멤버십 포인트 조회
     * @param req
     * IPIN_CI 고객CI
     * @return
     * @throws Exception
     */
    @SuppressWarnings("unchecked")
    @Override
    public KTMRVO getPointBalance(KtMembersApiRequest.FindPoint req) throws RestException {
        KTMRVO rvo = new KTMRVO();
        KTMSVO.FindPoint svo = new KTMSVO.FindPoint();

        if(Objects.isNull(req.getIpinCi())) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "[IpinCi] CI는 필수 값입니다.");
        }
        if(Objects.isNull(req.getCrtfTelNo())) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"[crtfTelNo] 인증 휴대폰번호는 필수 값입니다.");
        }
        String mbrId = "";
        try {
            // 서버 IP저장
            svo.setSystemCd(SYSTEM_CD);                     // 로얄티에서 부여한 System 코드
            svo.setEndUserIp(this.getIpAddress());          // 서버IP
            // 회원CI로 멤버십 조회
            if(!StringUtils.isEmpty(req.getIpinCi())) {
                KTMRVO result = getVirNumberByIpin(new KtMembersApiRequest.AuthByIpin(req.getIpinCi()));
                // KT가상주민번호 조회 성공 시 memberId로 KT가상주민번호 주입
                if("0000".equals(result.getResultCode())) {
                    KTMRVO.AuthInfo authInfo = result.getAuthInfo();
                    svo.setMemberId(this.aesEncryptEcbBase64(authInfo.getPartyidtfVirNumber())); /* KT가상주민번호 */
                    svo.setMemberType(this.aesEncryptEcbBase64(CI_SEARCH));
                    mbrId = authInfo.getPartyidtfVirNumber();
                } else {
                    rvo.setResultCode(result.getResultCode());			 // 응답코드값
                    rvo.setResultMsg(result.getResultMsg());          // 응답메시지내용
                    rvo.setSuccess(false);
                    return rvo;
                }
            } else {
                throw new RestException("[KT 멤버십 포인트 조회  - CI가 없음 ]");
            }
        } catch (Exception e) {
            log.error("[KT 멤버십 포인트 조회  - 파라미터 파싱 중 오류 발생 ===== ] {}", e.getMessage());
            rvo.setResultCode(KTMembersCode.EXCEPTION.getCode());			        // 응답코드값
            rvo.setResultMsg(KTMembersCode.PARSE_EXCEPTION.getMessage());           // 응답메시지내용
            rvo.setSuccess(false);
            return rvo;
        }

        try {
            RestResponse<KTMRVO> restResponse = (RestResponse<KTMRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/cust/ktm/srchCustInfoSvc", svo, RestResponse.class, restUtil.getHeader()).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), KTMRVO.class);

            // 인증 시 저장을 위한 memberId
            if(!mbrId.equals("")) {
                rvo.setMemberId(mbrId);
            }
        } catch (Exception e) {
            log.error("[KT 멤버십 포인트 조회  Gateway 호출 오류 ===== ] {}", e.getMessage());
            rvo.setResultCode(KTMembersCode.GW_EXCEPTION.getCode());			        // 응답코드값
            rvo.setResultMsg(KTMembersCode.GW_EXCEPTION.getMessage());                  // 응답메시지내용
            rvo.setSuccess(false);
        }
        return rvo;
    }

    /**
     * KT 멤버십 포인트 사용
     * @param req
     * IPIN_CI 고객CI
     * REQ_POINT 사용 포인트
     * @return
     * @throws Exception
     */
    @SuppressWarnings("unchecked")
    @Override
    public KTMRVO usePoints(KtMembersApiRequest.UsePoint req) throws RestException {
        KTMRVO rvo = new KTMRVO();
        KTMSVO.UsePoint svo = new KTMSVO.UsePoint();
        HashMap<String, String> logReqMap = new HashMap<>();
        HashMap<String, String> logResMap = new HashMap<>();

        if(Objects.isNull(req.getCstId())) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "[cstId] 고객ID는 필수 값입니다.");
        }
        if(Objects.isNull(req.getIpinCi())) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "[IpinCi] CI는 필수 값입니다.");
        }
        if(Objects.isNull(req.getCrtfTelNo())) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"[crtfTelNo] 인증 휴대폰번호는 필수 값입니다.");
        }
        if(Objects.isNull(req.getOrdPoint())) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"[ordPoint] 사용포인트는 필수 값입니다.");
        }
        if(Objects.isNull(req.getCoorpCoOrdNo())) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"[coorpCoOrdNo] 제휴사 주문번호는 필수 값입니다.");
        }

        CommonUtil.setSystemId(req);

        try {
            // 서버 IP저장
            svo.setSystemCd(SYSTEM_CD);                         // 로얄티에서 부여한 System 코드
            svo.setEndUserIp(this.getIpAddress());              // 서버IP
            svo.setSaId(SAID);                                  // SAID
            svo.setAuthYn(this.aesEncryptEcbBase64(AUTH_YN));   // 인증여부
            svo.setPointPdCd(POINT_PD_CD);                      // 상품코드
            svo.setCustRelnCd(CUST_RELN_CD);                    // 주문자와 고객과의 관계코드
            svo.setOrdPoint(req.getOrdPoint());                 // 사용포인트
            svo.setCoorpCoOrdNo(req.getCoorpCoOrdNo());         // 포인트 사용 근거 주문번호

            // 회원CI로 멤버십 조회
            if(!StringUtils.isEmpty(req.getIpinCi())) {
                KTMRVO result = getVirNumberByIpin(new KtMembersApiRequest.AuthByIpin(req.getIpinCi()));
                // KT가상주민번호 조회 성공 시 memberId로 KT가상주민번호 주입
                if("0000".equals(result.getResultCode())) {
                    KTMRVO.AuthInfo authInfo = result.getAuthInfo();
                    svo.setMemberId(this.aesEncryptEcbBase64(authInfo.getPartyidtfVirNumber())); /* KT가상주민번호 */
                    svo.setMemberType(this.aesEncryptEcbBase64(CI_SEARCH));
                    // KT가상주민번호 조회 실패 시 memberId로 휴대폰번호 주입
                } else {
                    svo.setMemberId(this.aesEncryptEcbBase64(req.getCrtfTelNo()));
                    svo.setMemberType(this.aesEncryptEcbBase64(MDN_SEARCH));
                }
            }
            // 휴대폰 번호로 멤버십 조회
            else if(!StringUtils.isEmpty(req.getCrtfTelNo())) {
                svo.setMemberId(this.aesEncryptEcbBase64(req.getCrtfTelNo()));
                svo.setMemberType(this.aesEncryptEcbBase64(MDN_SEARCH));
            }
        } catch (Exception e) {
            log.error("[KT 멤버십 포인트 조회  - 파라미터 파싱 중 오류 발생 ===== ] {}", e.getMessage());
            rvo.setResultCode(KTMembersCode.EXCEPTION.getCode());			        // 응답코드값
            rvo.setResultMsg(KTMembersCode.PARSE_EXCEPTION.getMessage());           // 응답메시지내용
            rvo.setSuccess(false);
        }

        try{
            //요청전문 저장
            logReqMap.put("apiCdVal","23403");								// pointUsePrcSvc 포인트 사용
            logReqMap.put("instprId", req.getInstprId());					// 등록자ID
            logReqMap.put("mdfprId", req.getMdfprId());						// 수정자ID
            logReqMap.put("cstId", req.getCstId());			                // 고객ID
            logReqMap.put("ordId", req.getCoorpCoOrdNo());		            // 주문ID
            logReqMap.put("reqsTrnsMsgCnn",svo.toString());					// 요청전문내용
            logReqMap.put("reqsAmt",req.getOrdPoint());		                // 요청금액

            // KT Members 통신 요청 로그 저장
            ktMembersMapper.insertKtMembersL(logReqMap);
        } catch (Exception e) {
            log.error("[KT 멤버십 포인트 사용  - KT Members GW 요청전문 저장 중 오류 발생 ===== ] {}", e.getMessage());
            rvo.setResultCode(KTMembersCode.EXCEPTION.getCode());			        // 응답코드값
            rvo.setResultMsg(KTMembersCode.PARSE_EXCEPTION.getMessage());           // 응답메시지내용
            rvo.setSuccess(false);
            return rvo;
        }

        try {
            RestResponse<KTMRVO> restResponse = (RestResponse<KTMRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/cust/ktm/pointUsePrcSvc", svo, RestResponse.class, restUtil.getHeader()).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), KTMRVO.class);
        } catch (Exception e) {
            log.error("[KT 멤버십 포인트 사용  Gateway 호출 오류 ===== ] {}", e.getMessage());
            rvo.setResultCode(KTMembersCode.GW_EXCEPTION.getCode());			        // 응답코드값
            rvo.setResultMsg(KTMembersCode.GW_EXCEPTION.getMessage());                  // 응답메시지내용
            rvo.setSuccess(false);
        }

        try{
            logResMap.put("ktmLogNo",logReqMap.get("ktmLogNo").toString());				// KT멤버스로그번호
            // 응답결과가 KT Members Exception 일 경우
            if(rvo.getResultCode().equals(KTMembersCode.EXCEPTION.getCode())) {
                logResMap.put("ansCdVal",KTMembersCode.EXCEPTION.getCode());			// 응답코드값
                logResMap.put("ansMsgCnn",KTMembersCode.EXCEPTION.getMessage());		// 응답메시지내용
                // 응답결과가 KT Members Gateway Exception 일 경우
            } else if(rvo.getResultCode().equals(KTMembersCode.GW_EXCEPTION.getCode())){
                logResMap.put("ansCdVal",KTMembersCode.GW_EXCEPTION.getCode());			// 응답코드값
                logResMap.put("ansMsgCnn",KTMembersCode.GW_EXCEPTION.getMessage());		// 응답메시지내용
                // 응답결과가 정상일 경우
            } else {
                logResMap.put("trstIdVal",rvo.getResRVO().getTrId());				    // 트랜잭션ID값
                logResMap.put("ansTrnsMsgCnn",rvo.getResRVO().getResInfo());		    // 응답전문내용
                logResMap.put("ansCdVal",rvo.getResRVO().getResCd());				    // 응답코드값
                logResMap.put("ansMsgCnn",rvo.getResRVO().getResMsg());				    // 응답메시지내용
            }

            // KT Members 통신 응답 로그 저장
            ktMembersMapper.updateKtMembersL(logResMap);
        } catch (Exception e) {
            log.error("[KT 멤버십 포인트 사용  - KT Members GW 응답전문 저장 중 오류 발생 ===== ] {}", e.getMessage());
        }

        return rvo;
    }

    /**
     * KT 멤버십 포인트 사용 취소
     * @param req
     * ordId: KT 로얄티 주문번호
     * @return
     */
    @Override
    public KTMRVO cancelPointUsage(KtMembersApiRequest.CancelPoint req) throws RestException {
        KTMRVO rvo = new KTMRVO();
        KTMSVO.CancelPoint svo = new KTMSVO.CancelPoint();
        HashMap<String, String> logReqMap = new HashMap<>();
        HashMap<String, String> logResMap = new HashMap<>();

        if(Objects.isNull(req.getCstId())) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "[cstId] 고객ID는 필수 값입니다.");
        }
        if(Objects.isNull(req.getOrdNo())) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "[ordNo] 로열티 주문번호는 필수 값입니다.");
        }
        if(Objects.isNull(req.getCoorpCoOrdNo())) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "[coorpCoOrdNo] 원주문번호는 필수 값입니다.");
        }

        CommonUtil.setSystemId(req);

        try {
            svo.setSystemCd(SYSTEM_CD);                             // 로얄티에서 부여한 System 코드
            svo.setEndUserIp(this.getIpAddress());                  // 서버IP
            svo.setOrdNo(req.getOrdNo());	                        // 로얄티에서 받은 원주문번호
        } catch (Exception e) {
            rvo.setResultCode(KTMembersCode.EXCEPTION.getCode());			        // 응답코드값
            rvo.setResultMsg(KTMembersCode.PARSE_EXCEPTION.getMessage());           // 응답메시지내용
            rvo.setSuccess(false);
        }

        try{
            //요청전문 저장
            logReqMap.put("apiCdVal","23404");								// pointCancelPrcSvc  포인트 사용 취소
            logReqMap.put("instprId", req.getInstprId());					// 등록자ID
            logReqMap.put("mdfprId", req.getMdfprId());						// 수정자ID
            logReqMap.put("cstId", req.getCstId());			                // 고객ID
            logReqMap.put("ordId",req.getCoorpCoOrdNo());				    // 원주문ID
            logReqMap.put("reqsTrnsMsgCnn",req.toString());					// 요청전문내용
            logReqMap.put("reqsAmt","");									// 요청금액

            // KT Members 통신 요청 로그 저장
            ktMembersMapper.insertKtMembersL(logReqMap);
        } catch (Exception e) {
            log.error("[KT 멤버십 포인트 사용 취소 - KT Members GW 요청전문 저장 중 오류 발생 ===== ] {}", e.getMessage());
            rvo.setResultCode(KTMembersCode.EXCEPTION.getCode());			        // 응답코드값
            rvo.setResultMsg(KTMembersCode.PARSE_EXCEPTION.getMessage());           // 응답메시지내용
            rvo.setSuccess(false);
            return rvo;
        }

        try {
            RestResponse<KTMRVO> restResponse = (RestResponse<KTMRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/cust/ktm/pointCancelPrcSvc", svo, RestResponse.class, restUtil.getHeader()).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), KTMRVO.class);
        } catch (Exception e) {
            log.error("[KT 멤버십 포인트 사용 취소  Gateway 호출 오류 ===== ] {}", e.getMessage());
            rvo.setResultCode(KTMembersCode.GW_EXCEPTION.getCode());			        // 응답코드값
            rvo.setResultMsg(KTMembersCode.GW_EXCEPTION.getMessage());                  // 응답메시지내용
            rvo.setSuccess(false);
        }

        try {
            logResMap.put("ktmLogNo",logReqMap.get("ktmLogNo").toString());				// KT멤버스로그번호
            // 응답결과가 KT Members Exception 일 경우
            if(rvo.getResultCode().equals(KTMembersCode.EXCEPTION.getCode())) {
                logResMap.put("ansCdVal",KTMembersCode.EXCEPTION.getCode());			// 응답코드값
                logResMap.put("ansMsgCnn",KTMembersCode.EXCEPTION.getMessage());		// 응답메시지내용
                // 응답결과가 KT Members Gateway Exception 일 경우
            } else if(rvo.getResultCode().equals(KTMembersCode.GW_EXCEPTION.getCode())){
                logResMap.put("ansCdVal",KTMembersCode.GW_EXCEPTION.getCode());			// 응답코드값
                logResMap.put("ansMsgCnn",KTMembersCode.GW_EXCEPTION.getMessage());		// 응답메시지내용
                // 응답결과가 정상일 경우
            } else {
                logResMap.put("trstIdVal",rvo.getResRVO().getTrId());				    // 트랜잭션ID값
                logResMap.put("ansTrnsMsgCnn",rvo.getResRVO().getResInfo());		    // 응답전문내용
                logResMap.put("ansCdVal",rvo.getResRVO().getResCd());				    // 응답코드값
                logResMap.put("ansMsgCnn",rvo.getResRVO().getResMsg());				    // 응답메시지내용
            }

            // KT Members 통신 응답 로그 저장
            ktMembersMapper.updateKtMembersL(logResMap);
        } catch (Exception e) {
            log.error("[KT 멤버십 포인트 사용  - KT Members GW 응답전문 저장 중 오류 발생 ===== ] {}", e.getMessage());
        }

        return rvo;
    }

    /**
     * 전달받은 평문을 AES 방식으로 암호화한다.
     *
     * @param plainText
     * @return
     * @throws Exception
     */
    private String aesEncryptEcbBase64(String plainText) throws Exception {
        // UTF-8 인코딩된 key/iv 바이트 배열로 변환
        byte[] keyBytes = enCryptKey.getBytes(StandardCharsets.UTF_8);
        byte[] ivBytes = enCryptIv.getBytes(StandardCharsets.UTF_8);

        // 키 길이 확인 (AES-256은 32바이트)
        if (keyBytes.length != 32) {
            throw new IllegalArgumentException("Key must be 32 bytes for AES-256.");
        }
        if (ivBytes.length != 16) {
            throw new IllegalArgumentException("IV must be 16 bytes.");
        }

        // SecretKeySpec과 IvParameterSpec 생성
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);

        // Cipher 객체 초기화
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);

        // 암호화 수행
        byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        // Base64 인코딩하여 문자열로 반환
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    /**
     * 서버의 IP정보를 조회한다.
     *
     * @return
     */
    private String getIpAddress() {
        String ip = "";
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (!addr.isLinkLocalAddress() && !addr.isLoopbackAddress() && addr instanceof Inet4Address) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (SocketException e) {
            log.error("KT Members.getIpAddress Error ::: {}", e.getMessage());
            ip = "000.000.000.000";
        }

        if(ip.equals("")) {
            log.error("KT Members.getIpAddress Error ::: {}", "유효한 IP를 조회하지 못했습니다.");
            ip = "000.000.000.000";
        }

        return ip;
    }

    /**
     * KT 멤버스 제휴연동
     * - KT 멤버스 회원일 경우 제휴 정보를 등록한다.
     * @return
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public RestResponse<Boolean> registKTMembersBzetInfo() throws RestException {
        RestResponse<Boolean> res = new RestResponse<>();
        try {
            String cstGdTpCd = SessionUtil.getCstGdTpCd();
            String ci = "";
            String phone = SessionUtil.getCstPhone();
            String cstId = SessionUtil.getCstId();

            // CI 정보 조회
            ci = customerMapper.searchUserCi(cstId);

            // CI와 Phone 가 둘다 없거나, 고객ID가 없는 경우
            if((ci == null && phone == null) || cstId == null) {
                res.setResultCode("9001");
                res.setResultMessage("KT 멤버스 제휴 연동 중 오류가 발생했습니다.");
                res.setData(false);
            }

            KtMembersApiRequest.FindPoint kmcSVO = new KtMembersApiRequest.FindPoint();
            kmcSVO.setIpinCi(ci);
            kmcSVO.setCrtfTelNo(phone);

            KTMRVO ktmRVO = getPointBalance(kmcSVO);
            log.info("ktmRVO :: {}",ktmRVO);
            log.info("ktmRVO.getMemberId() :: {}",ktmRVO.getMemberId());
            // KT 멤버스 제휴 정보가 존재할 경우
            if(ktmRVO != null) {
                res.setResultCode(ktmRVO.getResultCode());
                res.setResultMessage(ktmRVO.getResultMsg());

                if(ktmRVO.getResultCode().equals("0000")) {
                    // 세션에 KT 멤버스 인증여부 등록
                    SessionUtil.setKtmYn(YN_Y);
                    // 제휴 등록, 갱신
                    CustomerSVO svo = new CustomerSVO();
                    svo.setCstId(cstId);
                    svo.setBzetCode(ktmBzetCode);
                    svo.setBzetGdTpCd(BZET_VIP_CD);
                    svo.setMmsCunt("999");
                    CommonUtil.setSystemId(svo);

                    // KT 멤버십 최초 연동여부 조회
                    boolean ktmLinkYn = customerMapper.getBzetJoinYn(svo) > 0;

                    int cnt = customerMapper.upsertBzetCstGdD(svo);

                    if(cnt > 0) {
                        res.setData(true);

                        // 현재 등급 정보 조회
                        CustomerRVO rvo = customerMapper.searchCurrentCstGrade(svo);

                        // 통합회원만 등급 갱신
                        if(rvo.getUmmrYn().equals("Y")) {
                            // KT 제휴 등급이 기존 등급보다 높은 경우 등급 갱신
                            if(Integer.parseInt(svo.getBzetGdTpCd()) < Integer.parseInt(cstGdTpCd)) {

                                customerMapper.updateCstGdTpCd(svo);

                                SessionUtil.setCstGdTpCd(svo.getBzetGdTpCd());
                                //고객등급구분코드  200 : VVIP    210 : VIP    220 : 골드    230 : 실버    240 : WELCOME

                                String cstGdTpCdNm = "WELCOME";
                                switch (svo.getBzetGdTpCd()) {
                                    case "200":
                                        cstGdTpCdNm = "VVIP";
                                        break;
                                    case "210":
                                        cstGdTpCdNm = "VIP";
                                        break;
                                    case "220":
                                        cstGdTpCdNm = "GOLD";
                                        break;
                                    case "230":
                                        cstGdTpCdNm = "SILVER";
                                        break;
                                    case "240":
                                        cstGdTpCdNm = "WELCOME";
                                        break;
                                    default:
                                        break;
                                }

                                // 세션의 회원등급 갱신
                                SessionUtil.setCstGdTpCd(svo.getBzetGdTpCd());
                                SessionUtil.setCstGdTpCdNm(cstGdTpCdNm);
                            }

                            try {
                                CustomerSnsLinkSaveSVO saveSvo = new CustomerSnsLinkSaveSVO();
                                // SNS 요청시 로그인 전이라면 해당 정보를 임시로 저장한다.
                                saveSvo.setCstId(rvo.getCustId());
                                saveSvo.setSnsTpCd(KTM_SNS_TP_CD);
                                saveSvo.setSnsUsrId(ktmRVO.getMemberId());

                                // SNS 회원가입여부
                                saveSvo.setSnsMmrJnYn("N");
                                CommonUtil.setSystemId(saveSvo);
                                // 중복 가입되어 있는 KT 멤버십 연결 제거
                                snsAuthMainDbMapper.deleteKTMebersLink(saveSvo);
                                // 07 케이스 저장
                                snsAuthMainDbMapper.insertCustomerSnsLink(saveSvo);

                                // 최초 연동일 경우, KT 연동 알림톡 발송, 가입 프로모션 지급
                                if(!ktmLinkYn) {
                                    try {
                                        // KT 가입 프로모션 지급
                                        ProvideCouponSVO pcSvo = new ProvideCouponSVO();
                                        pcSvo.setIseCstId(rvo.getCustId());
                                        pcSvo.setEmYn(rvo.getEmYn());
                                        pcSvo.setCstGdTpCd(svo.getBzetGdTpCd());
                                        pcSvo.setCstPstnClsCd(rvo.getCustPositionClsCd());
                                        CommonUtil.setSystemId(pcSvo);

                                        promotionService.provideGradeCoupon(pcSvo);
                                    } catch (Exception e) {
                                        log.error("KT 가입 프로모션 지급 중 오류가 발생했습니다. ::: {}", e.getMessage());
                                        throw new RestException(e.getMessage());
                                    }
                                    // 기존 소스
                                    CommonUtil.setSystemId(rvo);
                                    this.sendKtMbsLinkSms(rvo);
                                }
                            } catch (Exception e) {
                                log.error("KT 멤버십 연동 메시지 발송 중 오류가 발생했습니다. ::: {}", e.getMessage());
                                throw new RestException(e.getMessage());
                            }

                            // 제휴정보 세션에 등록
                            SessionUtil.setAllBzetNm(rvo.getAllBzetNm());
                            SessionUtil.setBzetLvYn(rvo.getBzetLvYn());
                        }
                    } else {
                        res.setData(false);
                    }
                } else {
                    res.setData(false);
                }
            } else {
                res.setResultCode("9002");
                res.setResultMessage("KT 멤버스 제휴 연동 중 오류가 발생했습니다.");
                res.setData(false);
            }
        } catch (Exception e) {
            log.error("KT 멤버십 제휴 연동 중 오류가 발생했습니다. ::: {}",e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오류가 발생했습니다.");
        }

        return res;
    }

    /**
     * KT 멤버스 제휴연동 해지
     * - KT 멤버스 회원이 FO에서 수동 해지
     * @return
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public RestResponse<Boolean> withdrawKTMembersBzetInfo() throws RestException {
        RestResponse<Boolean> res = new RestResponse<>();
        res.setResultCode("0000");
        res.setResultMessage("정상적으로 해지되었습니다.");
        res.setData(true);


        try {
            String cstId = SessionUtil.getCstId();

            // 고객ID가 없는 경우
            if(cstId == null) {
                res.setResultCode("9001");
                res.setResultMessage("KT 멤버스 제휴 해지 중 오류가 발생했습니다.");
                res.setData(false);
                return res;
            }

            CustomerSVO svo = new CustomerSVO();
            svo.setCstId(cstId);
            svo.setBzetCode(ktmBzetCode);
            CommonUtil.setSystemId(svo);

            customerMapper.withdrawKTMembersBzetInfo(svo);

            // 현재 등급 정보 조회
            CustomerRVO rvo = customerMapper.searchCurrentCstGrade(svo);

            // 통합회원만 등급 갱신
            if(rvo.getUmmrYn().equals("Y")) {
                // 회원 등급 정보 갱신
                svo.setBzetGdTpCd(rvo.getCstGdTpCd());
                customerMapper.updateCstGdTpCd(svo);

                //고객등급구분코드  200 : VVIP    210 : VIP    220 : 골드    230 : 실버    240 : WELCOME
                String cstGdTpCdNm = "WELCOME";
                switch (rvo.getCstGdTpCd()) {
                    case "200":
                        cstGdTpCdNm = "VVIP";
                        break;
                    case "210":
                        cstGdTpCdNm = "VIP";
                        break;
                    case "220":
                        cstGdTpCdNm = "GOLD";
                        break;
                    case "230":
                        cstGdTpCdNm = "SILVER";
                        break;
                    case "240":
                        cstGdTpCdNm = "WELCOME";
                        break;
                    default:
                        break;
                }
                // 세션의 회원등급 갱신
                SessionUtil.setCstGdTpCd(rvo.getCstGdTpCd());
                SessionUtil.setCstGdTpCdNm(cstGdTpCdNm);
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "회원정보를 찾을 수 없습니다.");
            }
            // 세션에 KT 멤버스 여부 업데이트
            SessionUtil.setKtmYn(YN_N);

            // 제휴정보가 있을 경우 세션 업데이트, 없으면 기존 제휴정보 삭제
            if(rvo.getAllBzetNm() != null && !rvo.getAllBzetNm().isEmpty()) {
                SessionUtil.setAllBzetNm(rvo.getAllBzetNm());
                SessionUtil.setBzetLvYn(rvo.getBzetLvYn());
            } else {
                SessionUtil.setAllBzetNm(null);
                SessionUtil.setBzetLvYn(null);
            }
            String mbrId = snsAuthMainDbMapper.findKtMembersId(cstId);

            // 가입되어 있는 KT 멤버십 정보가 있다면 삭제
            if(mbrId != null) {
                CustomerSnsLinkSaveSVO dSvo = new CustomerSnsLinkSaveSVO();
                dSvo.setSnsUsrId(mbrId);
                snsAuthMainDbMapper.deleteKTMebersLink(dSvo);
            }

        } catch (Exception e) {
            log.error("KT 멤버십 제휴 연동 해지 중 오류가 발생했습니다. ::: {}",e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오류가 발생했습니다.");
        }

        return res;
    }

    /**
     * KT 멤버십 최초 연동 시 알림톡 발송
     * @param rvo
     * @return
     * @throws RestException
     */
    @SuppressWarnings("unchecked")
    public Boolean sendKtMbsLinkSms(CustomerRVO rvo) throws RestException {
        boolean                         status      = false;
        Map<String, Object> resultMap;

        try {
            SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate(KTMBS_SMS_TEMPLATE_CODE);
            String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
            MultiValueMap<String, Object> msgTmplSendParamMap = new LinkedMultiValueMap<String, Object>();
            msgTmplSendParamMap.add("INSTPR_ID", 		rvo.getInstprId());
            msgTmplSendParamMap.add("MDFPR_ID", 		rvo.getMdfprId());
            msgTmplSendParamMap.add("PHONE", 			rvo.getCrtfTelNo());
            msgTmplSendParamMap.add("MSG_TMPL_SEQ", 	KTMBS_SMS_TEMPLATE_CODE);
            msgTmplSendParamMap.add("MSG_TMPL_NM", 	"KT멤버십회원 수집출처고지");
            msgTmplSendParamMap.add("MSG", 				template);
            msgTmplSendParamMap.add("FAILED_MSG",		template); //알림톡 발송실패시 SMS발송 메세지.

            resultMap = restTemplate.postForObject(boApiUrl + "/message/workMsgSend", msgTmplSendParamMap, Map.class);

            if (resultMap != null && resultMap.get("success") != null && "true".equals(resultMap.get("success").toString())) {
                status = true;
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return status;
    }
}
