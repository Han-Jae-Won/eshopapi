package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.auth.TokenService;
import com.kth.nkshop.emc.common.encrypt.Sha512PasswordEncoder;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.RestUnwatchedException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.service.impl.PromotionServiceImpl;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.AddressMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.CustomerMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.GiftiShowMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.KtVoucherMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MemberIntegrationMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.SnsAuthMainDbMapper;
import com.kth.nkshop.emtc.cstord.api.service.*;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailAddSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkSVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkSaveSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLogoutSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerBzetInfo;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerIntegrationCheckRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerIntegrationCheckSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerIntegrationLoginCheckSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerIntegrationTargetRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerJoinSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerPasswordChangeSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerPasswordSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerPwdErrSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.customer.GSCustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.MemberIntegrationSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.mobilePhoneAddress.MobilePhoneAddressSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerInfoUpdateSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.IntegrationOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySaveSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowAddressRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowDefaultSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowIntegrationUser;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowLogSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMappingStatusChangeSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowOnetoOneRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserFindIdSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserIdAvaliableSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserIntegrationTargetUserSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserJoinOutRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserLoginFailInitSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserMappingSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserPasswordResetSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserSVO;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderPaySVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.groovy.util.SystemUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.net.InetAddress;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.kth.nkshop.emc.common.alliance.util.StringUtil.byteCut;
import static com.kth.nkshop.emc.common.util.CodeConstants.*;
import static com.kth.nkshop.emc.common.util.StringUtil.getMaskingCstNm;
import static com.kth.nkshop.emc.common.util.StringUtil.getMaskingWebMmrId;
import static com.kth.nkshop.emc.common.util.StringUtil.isEmpty;
import static com.kth.nkshop.emc.cstord.web.util.LoginUtil.clearLoginSession;

/**
 * KT알파쇼핑,기프티쇼 회원통합 서비스
 *
 * @author jungmo
 * @version 1.0
 * @see <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 6. 17.        jungmo      최초 생성
 * </pre>
 * @since 25. 6. 17.
 */
@Service
@Slf4j
public class MemberIntegrationServiceImpl implements MemberIntegrationService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    @Value("${itgt.bzet}")
    private String itgtBzet;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private MypageAlphaService mypageAlphaService;

    @Autowired
    private MypageService mypageService;

    @Autowired
    private MemberIntegrationService memberIntegrationService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private SnsAuthService snsAuthService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CustomerMapper customerMapper;

    @Autowired
    private GiftiShowMapper giftishowMapper;

    @Autowired
    private MemberIntegrationMapper memberIntegrationMapper;

    @Autowired
    private KtVoucherMapper ktVoucherMapper;

    @Autowired
    protected Aes256Cipher aes256Cipher;

    public <T> T convert(T linkedHashMap, Class<T> targetClass) {
        return objectMapper.convertValue(linkedHashMap, targetClass);
    }

    // KT멤버십 SNS유형코드
    public static final String KTM_SNS_TP_CD = "07";

    // 신규생성
    public static final String NEW = "00";
    // 알파
    public static final String ALPHA = "01";
    // 기쇼
    public static final String GIFTISHOW = "02";
    // 흡수
    public static final String CONSUME = "03";


    // 기프티쇼 로그인 인증 에러 코드 ( 비밀번호 10회 오류 )
    public static final String LOGIN_LOCK = "0045";

    // 통합회원
    public static final String INTEGRATION_M = "00";
    // 기쇼회원
    public static final String GIFTISHOW_M = "01";
    // 알파회원
    public static final String ALPHA_M = "02";
    // 미가입
    public static final String NO_M = "03";

    // 알파 회원
    private static final String DM_TP_CD_AP = "10";

    // 기쇼 회원
    private static final String DM_TP_CD_GS = "20";

    // SR진행상태코드
    private static final String ACP = "100";    // 접수
    private static final String PGS = "200";    // 진행
    private static final String CMP = "900";    // 완료

    // 기프티쇼문의유형
    private static final String USE = "10";     // 사용
    private static final String PAY = "11";     // 결제
    private static final String DST = "13";     // 발송

    // SR 분류코드
    private static final String LCLS = "13";    // 대분류
    private static final String MCLS = "72";    // 중분류

    // 알파 맵핑 소분류코드
    private static final String A_USE = "01";   // 알파 사용
    private static final String A_PAY = "02";   // 알파 결제
    private static final String A_DST = "03";   // 알파 발송

    // SR 처리일련번호
    private static final String QUESTION = "100";   // 등록
    private static final String ANSWER = "101";     // 완료

    // SR 처리상태코드
    private static final String HNG_ACP = "10"; // 접수
    private static final String HNG_HNG = "20"; // 처리
    private static final String HNG_CMP = "40"; // 완료

    // 기쇼로그관련
    private final String LINK_CLSF_VAL = "INTG"; // 연동 유형 값 (통합)
    private final String API_CD_VAL = "G1009"; // API 코드
    private final String API_EXE_TP_VAL = "FO_INTG";    // API 실행 구분 값 (FO_통합)
    
    // 통합오류코드 (공통코드 관리 enum으로 이관 필요)
    private final String INVALID_PHONENO    = "600";    // 유효하지 않은 기프티쇼 휴대폰번호
    private final String NOTFOUND_CI    = "601";        // CI 조회 실패

    @Autowired
    private MypagePayServiceImpl mypagePayService;

    @Autowired
    private PromotionServiceImpl promotionService;

    @Autowired
    private SnsAuthMainDbMapper snsAuthMainDbMapper;

    @Autowired
    private AddressMapper addressMapper;

    /**
     * 회원통합 인증 확인
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<CustomerIntegrationCheckRVO> integrationLoginCheck(CustomerIntegrationCheckSVO svo) throws RestException {
        RestResponse<CustomerIntegrationCheckRVO> res = new RestResponse<>();

        log.info("integrationCheck start");

        clearLoginSession();

        // 기본값 설정
        res.setResultCode(HttpStatus.UNAUTHORIZED.toString());
        res.setResultMessage("인증에 실패했습니다.");

        try {
            log.info("integrationCheck svo: {},{},{}", svo.getWebMmrId(), svo.getAutoLogin(), svo.getAutoLogin());
        } catch (Exception e) {
            // ignore case
        }

        GiftiShowUserLoginFailInitSVO initSVO = new GiftiShowUserLoginFailInitSVO();
        CustomerIntegrationCheckRVO rvo = new CustomerIntegrationCheckRVO();
        CustomerPasswordSVO passwordCkSVO = new CustomerPasswordSVO();
        CustomerPwdErrSVO passwordInitSVO = new CustomerPwdErrSVO();
        GiftiShowUserSVO gftAuthSVO = new GiftiShowUserSVO();
        AlphaPointSummarySVO alphaPointSVO = new AlphaPointSummarySVO();
        SavePointSummarySVO savePointSVO = new SavePointSummarySVO();
        GiftiShowUserRVO gftAuthRVO = null;
        RestResponse<GiftiShowUserRVO> gftAuthRes = null;
        GSCustomerRVO gsUserInfo = new GSCustomerRVO();
        int nonIntgWtwCnt = 0;  // 미통합탈퇴회원 수

        

        // 비밀번호 업데이트 모델에 회원ID 주입
        initSVO.setUserId(svo.getWebMmrId());

        // 비밀번호 검증 모델에 필수값 주입
        BeanUtils.copyProperties(svo, passwordCkSVO);
        passwordCkSVO.setUmmrYn("Y");

        // 에러카운트 업데이트를 위한 등록자, 수정자 주입
        CommonUtil.setSystemId(passwordInitSVO);
        CommonUtil.setSystemId(passwordCkSVO);

        // 1. 통합/미통합 회원정보 조회
        CustomerSVO customerSVO = new CustomerSVO();
        customerSVO.setWebMmrId(svo.getWebMmrId());
        customerSVO.setWtwYn("Y");  // 탈퇴한 회원도 조회
        CustomerRVO userInfo = customerMapper.searchCustomer(customerSVO);

        // 1.1 통합/미통합 회원정보가 있을 경우, 오류횟수 검사
        if(userInfo != null) {
            // 1.1.0 탈퇴 회원인 경우
            if (userInfo.getWtwYn().equals(YN_Y)) {
                if(userInfo.getUmmrYn().equals(YN_Y)) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy년 MM월 dd일");
                    String dateStr = sdf.format(userInfo.getWtwDate());

                    res.setResultMessage(dateStr); // 탈퇴일자 주입
                    res.setResultCode("12");
                    return res;
                } else {
                    nonIntgWtwCnt++;
                }
            }
            // 1.1.1 로그인 제한 여부 확인
            // 비밀번호 오류가 10회인 경우, 비밀번호 재설정 이후 로그인 가능
            if (userInfo.getPwdErrCnt() >= 10) {
                res.setResultCode("11");
                res.setResultMessage("비밀번호 재설정 후 로그인 가능합니다.");
                return res;
            }

            // 1.1.2 회원이 통합회원인가?
            if (userInfo.getUmmrYn().equals("Y")) {
                // 1.1.2.1 통합 회원 비밀번호 검증
                log.info("통합 비밀번호 검증 ::: ");
                boolean alphaIntegrationCheck = customerService.verifyPassword(passwordCkSVO);

                // 기쇼 회원 첫 로그인 일 경우, SHA512로 PW 업데이트
                if(userInfo.getPassword().length() != 128) {
                    CustomerPasswordChangeSVO customerPCSVO = new CustomerPasswordChangeSVO();
                    customerPCSVO.setWebMmrId(svo.getWebMmrId());
                    customerPCSVO.setPassword(svo.getPassword());
                    customerPCSVO.setNewPassword(svo.getPassword());
                    CommonUtil.setSystemId(customerPCSVO);
                    customerService.changePassword(customerPCSVO);
                }

                BeanUtils.copyProperties(passwordCkSVO, passwordInitSVO);

                // 1.1.2.2. 통합회원 인증 성공
                if (alphaIntegrationCheck) {
                    log.info("통합 비밀번호 검증 성공 ::: ");
                    // 에러 카운트 초기화, 성공여부 저장
                    giftiShowLoginFailCntInit(initSVO);

                    passwordInitSVO.setInitYn("Y");
                    customerService.updatePasswordErrCnt(passwordInitSVO);
                    rvo.setUserWrongCnt(0);
                    rvo.setIntegrationCheckTpCd(INTEGRATION_M);
                    rvo.setIntegrationCheckTpNm("통합회원");
                    rvo.setIntegrationMemberAuthPassYn("Y");
                    rvo.setAuthPhoneNo(userInfo.getCrtfTelNo());
                    rvo.setCstNm(userInfo.getCustNm());
                    rvo.setPassUpdateYn(userInfo.getPassUpdateYn());
                    rvo.setJoinDtm(userInfo.getMmrInstDtm());
                    rvo.setCiExistsYn(YN_Y);
                    rvo.setCstId(userInfo.getCustId()); // 인증성공 통합회원 cstId 반환
                    SessionUtil.setWebCstid(userInfo.getCustId());
                    // 비밀번호 변경을 위해 필요한 값, 세션에 세팅
                    if (userInfo.getPassUpdateYn() != null && userInfo.getPassUpdateYn().equals("Y")) {
                        SessionUtil.setCstId(userInfo.getCustId());
                        SessionUtil.setCstWebId(userInfo.getWebMmrId());
                        SessionUtil.setCstPhone(userInfo.getPhoneNo());
                        SessionUtil.setEmYn(userInfo.getEmYn());
                    }

                    // 인증 휴대전화번호가 없을 경우 재인증을 위해 유저정보 저장 (다른사람이 사용한 통합 시 번호사용)
                    if (userInfo.getCrtfTelNo() == null || userInfo.getCrtfTelNo().isEmpty()) {
                        rvo.setAddCrtfPhoneNo(userInfo.getPhoneNo());
                        try {
                            SessionUtil.setApUser(objectMapper.writeValueAsString(userInfo));
                        } catch (Exception e) {
                            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파 유저 정보 저장 중 오류가 발생했습니다.");
                        }
                    } else {
                        rvo.setAddCrtfPhoneNo(userInfo.getCrtfTelNo());
                    }

                    res.setResultCode(HttpStatus.OK.toString());
                    res.setResultMessage("정상적으로 처리되었습니다.");
                    // 1.1.2.3 통합회원 인증 실패 (통합계정이 존재하는데 인증이 실패한것이므로 종료처리)
                } else {
                    log.info("통합 비밀번호 검증 실패 ::: ");
                    passwordInitSVO.setInitYn("N");
                    int alphaErrorCnt = customerService.updatePasswordErrCnt(passwordInitSVO);

                    // 9회 오류였을 경우, 10회째 시도가 실패했으므로 계정잠금 처리
                    if(userInfo.getPwdErrCnt() == 9) {
                        res.setResultCode("11");
                        res.setResultMessage("비밀번호 재설정 후 로그인 가능합니다.");
                        return res;
                    } else {
                        rvo.setUserWrongCnt(alphaErrorCnt);
                        rvo.setIntegrationCheckTpCd(INTEGRATION_M);
                        rvo.setIntegrationCheckTpNm("통합회원");
                    }
                }
                // 1.1.3 회원이 미통합회원인가? (기쇼, 미통합 인증)
            } else {
                BeanUtils.copyProperties(passwordCkSVO, passwordInitSVO);

                gftAuthSVO.setUserId(svo.getWebMmrId());
                gftAuthSVO.setUserPassword(svo.getPassword());
                // 1.1.3.1 기프티쇼 회원 인증 검사
                gftAuthRes = giftiShowLoginAuth(gftAuthSVO);

                // 1.1.3.2 기프티쇼 회원 인증 성공 (조회 한 ID 존재)
                if (gftAuthRes != null && gftAuthRes.getData() != null) {
                    gftAuthRVO = convert(gftAuthRes.getData(), GiftiShowUserRVO.class);
                    gftAuthRVO.setUserAuthCiCheckYn("N");
                    /* 1.1.3.2.1 기프티쇼 인증에 성공 했을 경우 */
                    if (gftAuthRVO.getUserWrongCnt().equals("0")) {
                        // 에러 카운트 초기화, 성공여부 저장
                        passwordInitSVO.setInitYn("Y");
                        customerService.updatePasswordErrCnt(passwordInitSVO);
                        rvo.setUserWrongCnt(0);
                        rvo.setIntegrationCheckTpCd(GIFTISHOW_M);
                        rvo.setIntegrationCheckTpNm("기쇼회원");
                        rvo.setGiftishowMemberAuthPassYn("Y");
                        rvo.setCi(gftAuthRVO.getUserAuthCi());
                        rvo.setCstNm(gftAuthRVO.getUserName());
                        rvo.setJoinDtm(gftAuthRVO.getUserInstDt() + gftAuthRVO.getUserInstTm());
                        rvo.setAddCrtfPhoneNo(gftAuthRVO.getUserMdn());

                        // 기쇼 번호가 규격에 안맞을 경우, 방어처리
                        if(isEmpty(gftAuthRVO.getUserMdn()) &&
                                gftAuthRVO.getUserMdn().length() != 10 &&
                                gftAuthRVO.getUserMdn().length() != 11) {
                            gftAuthRVO.setUserMdn("");
                        }

                        // 기쇼는 CI 수집여부에 따라 본인인증 처리
                        if(gftAuthRVO.getUserAuthCiCheckYn() != null
                                && gftAuthRVO.getUserAuthCiCheckYn().equals("Y")
                                && !isEmpty(gftAuthRVO.getUserAuthCi())
                                && !isEmpty(gftAuthRVO.getUserName())
                                && !isEmpty(gftAuthRVO.getUserBirthday())
                                && !isEmpty(gftAuthRVO.getUserSex())
                                && !isEmpty(gftAuthRVO.getUserMdn())) {
                            rvo.setCiExistsYn(YN_Y);
                            // IntegrationMergeCheck에서 해당 값 비교
                            SessionUtil.setCstNm(gftAuthRVO.getUserName());
                            SessionUtil.setGnrTpCd(gftAuthRVO.getUserSex().equals("M") ? "1" : "2");
                            SessionUtil.setBirthdate(gftAuthRVO.getUserBirthday());
                            SessionUtil.setCrtftelno(gftAuthRVO.getUserMdn());
                        } else {
                            rvo.setCiExistsYn(YN_N);
                        }

                        if(gftAuthRVO.getUserAuthCi() != null) {
                            SessionUtil.setApCi(gftAuthRVO.getUserAuthCi());
                        }
                        gsUserInfo.setCustNm(gftAuthRVO.getUserName());
                        if(gftAuthRVO.getUserName() != null && gftAuthRVO.getUserName().matches("^[A-Za-z ]+$")) {
                            gsUserInfo.setCustEngNm(gftAuthRVO.getUserName());
                        }
                        gsUserInfo.setBirDate(gftAuthRVO.getUserBirthday());
                        if(gftAuthRVO.getUserSex() != null) {
                            gsUserInfo.setGnrTpCd(gftAuthRVO.getUserSex().equals("M") ? "1" : "2");
                        }
                        gsUserInfo.setPhoneNo(gftAuthRVO.getUserMdn());
                        rvo.setGsUserInfo(gsUserInfo);

                        res.setResultCode(HttpStatus.OK.toString());
                        res.setResultMessage("정상적으로 처리되었습니다.");

                        /**
                         *  로그인 인증에 통과 한 계정정보는 세션에 임시 저장한다.
                         *  저장한 정보는 추후, 통합전환 로직에서 사용한 뒤 삭제한다.
                         */
                        try {
                            log.info("[integrationLoginCheck] GftUser-1 ::: {}", gftAuthRVO);
                            SessionUtil.setGftUser(objectMapper.writeValueAsString(gftAuthRVO));
                        } catch (Exception e) {
                            throw new RestException("기프티쇼 유저 정보 저장 중 오류가 발생했습니다.");
                        }
                    } else if (gftAuthRVO.getUserWrongCnt().equals("10")) {
                        passwordInitSVO.setInitYn("N");
                        customerService.updatePasswordErrCnt(passwordInitSVO);

                        res.setResultCode("11");
                        res.setResultMessage("비밀번호 재설정 후 로그인 가능합니다.");
                        return res;
                    } else {
                        // 기쇼는 실패횟수 자동 업데이트됨
                        rvo.setUserWrongCnt(Integer.parseInt(gftAuthRVO.getUserWrongCnt()));
                        rvo.setIntegrationCheckTpCd(GIFTISHOW_M);
                        rvo.setIntegrationCheckTpNm("기쇼회원");
                    }

                    // 1.1.3.2.2 기프티쇼 회원 인증과 관계없이 알파 회원 검증 진행

                    passwordCkSVO.setUmmrYn(YN_N);

                    // 기쇼 인증에 통과했을 경우
                    if(rvo.getGiftishowMemberAuthPassYn().equals(YN_Y)) {
                        // 1.1.3.2.2.1. 알파 회원 비밀번호 검증 (탈퇴회원까지 포함)
                        passwordCkSVO.setWtwYn(YN_N);
                        boolean alphaNoIntegrationCheck = customerService.verifyPassword(passwordCkSVO);

                        BeanUtils.copyProperties(passwordCkSVO, passwordInitSVO);
                        // 알파 탈퇴회원이 정보가 없는 경우
                        if(nonIntgWtwCnt < 1 ) {
                            // 1.1.3.2.2.2. 알파 회원 인증 성공
                            if (alphaNoIntegrationCheck) {
                                // 에러 카운트 초기화, 성공여부 저장
                                giftiShowLoginFailCntInit(initSVO);

                                passwordInitSVO.setInitYn("Y");
                                customerService.updatePasswordErrCnt(passwordInitSVO);
                                rvo.setUserWrongCnt(0);
                                rvo.setCstNm(userInfo.getCustNm());
                                rvo.setJoinDtm(userInfo.getMmrInstDtm());
                                // 타입이 없을 경우만 알파회원 타입으로 지정
                                if (isEmpty(rvo.getIntegrationCheckTpCd())) {
                                    rvo.setIntegrationCheckTpCd(ALPHA_M);
                                    rvo.setIntegrationCheckTpNm("알파회원");
                                    rvo.setPassUpdateYn(userInfo.getPassUpdateYn());
                                    rvo.setAddCrtfPhoneNo(userInfo.getPhoneNo());
                                }
                                // 비밀번호 변경을 위해 필요한 값, 세션에 세팅
                                if (userInfo.getPassUpdateYn() != null && userInfo.getPassUpdateYn().equals("Y")) {
                                    SessionUtil.setCstId(userInfo.getCustId());
                                    SessionUtil.setCstWebId(userInfo.getWebMmrId());
                                    SessionUtil.setCstPhone(userInfo.getPhoneNo());
                                    SessionUtil.setEmYn(userInfo.getEmYn());
                                }

                                // 보유 알파포인트 조회 (ASIS 포인트)
                                alphaPointSVO.setCstId(userInfo.getCustId());
                                AlphaPointSummaryRVO alphaPointRVO = mypageAlphaService.getSummaryAlphaPoint(alphaPointSVO);

                                // 보유 적립금 조회
                                savePointSVO.setCustId(userInfo.getCustId());
                                SavePointSummaryRVO savePointRVO = mypageService.getSummarySavePoint(savePointSVO);

                                // 보유 알파포인트, 적립금 주입
                                if (alphaPointRVO != null) {
                                    rvo.setAlphaPoint((CommonUtil.nvl(alphaPointRVO.getUsePssApnAmt(), "0")));
                                }
                                if (savePointRVO != null) {
                                    rvo.setSavePoint((CommonUtil.nvl(savePointRVO.getUsePssPnAmt(), "0")));
                                }
                                rvo.setAlphaMemberAuthPassYn("Y");
                                rvo.setPassUpdateYn(userInfo.getPassUpdateYn());

                                res.setResultCode(HttpStatus.OK.toString());
                                res.setResultMessage("정상적으로 처리되었습니다.");

                                /**
                                 *  로그인 인증에 통과 한 계정정보는 세션에 임시 저장한다.
                                 *  저장한 정보는 추후, 통합전환 로직에서 사용한 뒤 삭제한다.
                                 */
                                try {
                                    log.info("[integrationLoginCheck] ApUser-1 ::: {}", userInfo);
                                    SessionUtil.setApUser(objectMapper.writeValueAsString(userInfo));
                                } catch (Exception e) {
                                    throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파 유저 정보 저장 중 오류가 발생했습니다.");
                                }

                                // 1.1.3.2.2.3 기쇼/알파 회원 모두 인증 실패 인 경우
                            } else {
                                // 기쇼는 실패횟수 자동 업데이트됨, 알파 패스워드 실패횟수 Update
                                passwordInitSVO.setInitYn("N");
                                passwordInitSVO.setUmmrYn("N");
                                rvo.setUserWrongCnt(0);
                                rvo.setIntegrationCheckTpCd(GIFTISHOW_M);
                                rvo.setIntegrationCheckTpNm("기쇼회원");
                            }
                        }
                    } else {
                        // 1.1.3.2.2.1. 알파 회원 비밀번호 검증
                        passwordCkSVO.setWtwYn(YN_Y);
                        boolean alphaNoIntegrationCheck = customerService.verifyPassword(passwordCkSVO);

                        // 1.1.3.2.2.2. 알파 회원 인증 성공 > 탈퇴이기에 오류 반환
                        if (alphaNoIntegrationCheck) {
                            if(nonIntgWtwCnt < 1) {
                                // 에러 카운트 초기화, 성공여부 저장
                                giftiShowLoginFailCntInit(initSVO);

                                passwordInitSVO.setInitYn("Y");
                                customerService.updatePasswordErrCnt(passwordInitSVO);
                                rvo.setUserWrongCnt(0);
                                rvo.setCstNm(userInfo.getCustNm());
                                rvo.setJoinDtm(userInfo.getMmrInstDtm());
                                // 타입이 없을 경우만 알파회원 타입으로 지정
                                if (isEmpty(rvo.getIntegrationCheckTpCd())) {
                                    rvo.setIntegrationCheckTpCd(ALPHA_M);
                                    rvo.setIntegrationCheckTpNm("알파회원");
                                    rvo.setPassUpdateYn(userInfo.getPassUpdateYn());
                                    rvo.setAddCrtfPhoneNo(userInfo.getPhoneNo());
                                }
                                // 비밀번호 변경을 위해 필요한 값, 세션에 세팅
                                if (userInfo.getPassUpdateYn() != null && userInfo.getPassUpdateYn().equals("Y")) {
                                    SessionUtil.setCstId(userInfo.getCustId());
                                    SessionUtil.setCstWebId(userInfo.getWebMmrId());
                                    SessionUtil.setCstPhone(userInfo.getPhoneNo());
                                    SessionUtil.setEmYn(userInfo.getEmYn());
                                }

                                // 보유 알파포인트 조회 (ASIS 포인트)
                                alphaPointSVO.setCstId(userInfo.getCustId());
                                AlphaPointSummaryRVO alphaPointRVO = mypageAlphaService.getSummaryAlphaPoint(alphaPointSVO);

                                // 보유 적립금 조회
                                savePointSVO.setCustId(userInfo.getCustId());
                                SavePointSummaryRVO savePointRVO = mypageService.getSummarySavePoint(savePointSVO);

                                // 보유 알파포인트, 적립금 주입
                                if (alphaPointRVO != null) {
                                    rvo.setAlphaPoint((CommonUtil.nvl(alphaPointRVO.getUsePssApnAmt(), "0")));
                                }
                                if (savePointRVO != null) {
                                    rvo.setSavePoint((CommonUtil.nvl(savePointRVO.getUsePssPnAmt(), "0")));
                                }
                                rvo.setAlphaMemberAuthPassYn("Y");
                                rvo.setCstId(userInfo.getCustId()); // 인증성공 알파회원 cstId 반환
                                SessionUtil.setWebCstid(userInfo.getCustId());
                                rvo.setPassUpdateYn(userInfo.getPassUpdateYn());

                                res.setResultCode(HttpStatus.OK.toString());
                                res.setResultMessage("정상적으로 처리되었습니다.");

                                /**
                                 *  로그인 인증에 통과 한 계정정보는 세션에 임시 저장한다.
                                 *  저장한 정보는 추후, 통합전환 로직에서 사용한 뒤 삭제한다.
                                 */
                                try {
                                    log.info("[integrationLoginCheck] ApUser-2 ::: {}", userInfo);
                                    SessionUtil.setApUser(objectMapper.writeValueAsString(userInfo));
                                } catch (Exception e) {
                                    throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파 유저 정보 저장 중 오류가 발생했습니다.");
                                }
                            } else {
                                SimpleDateFormat sdf = new SimpleDateFormat("yyyy년 MM월 dd일");
                                String dateStr = sdf.format(userInfo.getWtwDate());

                                res.setResultMessage(dateStr); // 탈퇴일자 주입
                                res.setResultCode("12");
                            }
                        } else {
                            if(nonIntgWtwCnt < 1) {
                                // 9회 오류였을 경우, 10회째 시도가 실패했으므로 계정잠금 처리
                                passwordInitSVO.setInitYn("N");
                                int alphaErrorCnt = customerService.updatePasswordErrCnt(passwordInitSVO);

                                if(userInfo.getPwdErrCnt() == 9) {
                                    res.setResultCode("11");
                                    res.setResultMessage("비밀번호 재설정 후 로그인 가능합니다.");
                                    return res;
                                } else {
                                    // 2.3.3.1 알파 패스워드 실패횟수 Update
                                    passwordInitSVO.setInitYn("N");
                                    passwordInitSVO.setUmmrYn("N");
                                    rvo.setUserWrongCnt(alphaErrorCnt);
                                    rvo.setIntegrationCheckTpCd(ALPHA_M);
                                    rvo.setIntegrationCheckTpNm("알파회원");
                                }
                            } else {
                                // 인증에 실패했기에 오류 반환
                                res.setResultMessage("가입정보를 찾을 수 없습니다."); // 미가입 에러 코드 주입
                                res.setResultCode("13");
                                res.setData(rvo);
                            }
                        }
                        res.setData(rvo);

                        return res;
                    }
                    // 1.1.3.3 기프티쇼 회원 인증 실패 (조회 한 ID 미존재) OR 5회이상 로그인 실패로 계정 잠김 등
                } else {
                    // 1.1.3.3.1 10회 이상 로그인 실패했을 경우
                    if (gftAuthRes != null && gftAuthRes.getResultCode().equals(LOGIN_LOCK)) {
                        res.setResultCode("11");
                        res.setResultMessage("비밀번호 재설정 후 로그인 가능합니다.");
                        return res;
                        // 1.1.3.3.2. 미통합 회원 비밀번호 검증
                    } else {
                        if(nonIntgWtwCnt < 1) {
                            passwordCkSVO.setUmmrYn("N");

                            // 1.1.3.3.2.1 미통합 회원 비밀번호 검증
                            boolean alphaNoIntegrationCheck = customerService.verifyPassword(passwordCkSVO);

                            BeanUtils.copyProperties(passwordCkSVO, passwordInitSVO);

                            // 1.1.3.3.2.2. 미통합된 회원 인 경우
                            if (alphaNoIntegrationCheck) {
                                // 에러 카운트 초기화, 성공여부 저장
                                giftiShowLoginFailCntInit(initSVO);
                                passwordInitSVO.setInitYn("Y");
                                customerService.updatePasswordErrCnt(passwordInitSVO);
                                rvo.setUserWrongCnt(0);
                                rvo.setIntegrationCheckTpCd(ALPHA_M);
                                rvo.setIntegrationCheckTpNm("알파회원");
                                rvo.setAlphaMemberAuthPassYn("Y");
                                rvo.setCstId(userInfo.getCustId()); // 인증성공 미통합회원 cstId 반환
                                SessionUtil.setWebCstid(userInfo.getCustId());
                                rvo.setCstNm(userInfo.getCustNm());
                                rvo.setPassUpdateYn(userInfo.getPassUpdateYn());
                                rvo.setAddCrtfPhoneNo(userInfo.getPhoneNo());
                                rvo.setJoinDtm(userInfo.getMmrInstDtm());
                                // 비밀번호 변경을 위해 필요한 값, 세션에 세팅
                                if (userInfo.getPassUpdateYn() != null && userInfo.getPassUpdateYn().equals("Y")) {
                                    SessionUtil.setCstId(userInfo.getCustId());
                                    SessionUtil.setCstWebId(userInfo.getWebMmrId());
                                    SessionUtil.setCstPhone(userInfo.getPhoneNo());
                                    SessionUtil.setEmYn(userInfo.getEmYn());
                                }

                                // 보유 알파포인트 조회 (ASIS 포인트)
                                alphaPointSVO.setCstId(userInfo.getCustId());
                                AlphaPointSummaryRVO alphaPointRVO = mypageAlphaService.getSummaryAlphaPoint(alphaPointSVO);

                                // 보유 적립금 조회
                                savePointSVO.setCustId(userInfo.getCustId());
                                SavePointSummaryRVO savePointRVO = mypageService.getSummarySavePoint(savePointSVO);

                                // 보유 알파포인트, 적립금 주입
                                if (alphaPointRVO != null) {
                                    rvo.setAlphaPoint((CommonUtil.nvl(alphaPointRVO.getUsePssApnAmt(), "0")));
                                }
                                if (savePointRVO != null) {
                                    rvo.setSavePoint((CommonUtil.nvl(savePointRVO.getUsePssPnAmt(), "0")));
                                }

                                res.setResultCode(HttpStatus.OK.toString());
                                res.setResultMessage("정상적으로 처리되었습니다.");

                                /**
                                 *  로그인 인증에 통과 한 계정정보는 세션에 임시 저장한다.
                                 *  저장한 정보는 추후, 통합전환 로직에서 사용한 뒤 삭제한다.
                                 */
                                try {
                                    log.info("[integrationLoginCheck] ApUser-3 ::: {}", userInfo);
                                    SessionUtil.setApUser(objectMapper.writeValueAsString(userInfo));
                                } catch (Exception e) {
                                    throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파 유저 정보 저장 중 오류가 발생했습니다.");
                                }

                                // 1.1.3.3.2.3 기쇼 회원이 아니고, 알파 회원 인증 실패 시
                            } else {
                                // 9회 오류였을 경우, 10회째 시도가 실패했으므로 계정잠금 처리
                                passwordInitSVO.setInitYn("N");
                                int alphaErrorCnt = customerService.updatePasswordErrCnt(passwordInitSVO);

                                if(userInfo.getPwdErrCnt() == 9) {
                                    res.setResultCode("11");
                                    res.setResultMessage("비밀번호 재설정 후 로그인 가능합니다.");
                                    return res;
                                } else {
                                    // 2.3.3.1 알파 패스워드 실패횟수 Update
                                    passwordInitSVO.setInitYn("N");
                                    passwordInitSVO.setUmmrYn("N");
                                    rvo.setUserWrongCnt(alphaErrorCnt);
                                    rvo.setIntegrationCheckTpCd(ALPHA_M);
                                    rvo.setIntegrationCheckTpNm("알파회원");
                                }
                            }
                        } else {
                            // 1.1.3.2.2.1. 알파 회원 비밀번호 검증
                            passwordCkSVO.setUmmrYn(YN_N);
                            passwordCkSVO.setWtwYn(YN_Y);
                            boolean alphaNoIntegrationCheck = customerService.verifyPassword(passwordCkSVO);

                            // 1.1.3.2.2.2. 알파 회원 인증 성공
                            if (alphaNoIntegrationCheck) {
                                SimpleDateFormat sdf = new SimpleDateFormat("yyyy년 MM월 dd일");
                                String dateStr = sdf.format(userInfo.getWtwDate());

                                res.setResultMessage(dateStr); // 탈퇴일자 주입
                                res.setResultCode("12");
                                return res;
                            } else {
                                res.setResultMessage("가입정보를 찾을 수 없습니다."); // 미가입 에러 코드 주입
                                res.setResultCode("13");
                                res.setData(rvo);
                                return res;
                            }
                        }
                    }
                }
            }
            // 1.2 통합/미통합 회원정보가 없는가?
        } else {
            gftAuthSVO.setUserId(svo.getWebMmrId());
            gftAuthSVO.setUserPassword(svo.getPassword());
            // 1.2.1 기프티쇼 회원 인증 검사
            gftAuthRes = giftiShowLoginAuth(gftAuthSVO);

            // 1.2.2 기프티쇼 회원 인증 성공 (조회 한 ID 존재)
            if (gftAuthRes != null && gftAuthRes.getData() != null) {
                gftAuthRVO = convert(gftAuthRes.getData(), GiftiShowUserRVO.class);
                gftAuthRVO.setUserAuthCiCheckYn("N");
                /* 1.2.2.1 기프티쇼 인증에 성공 했을 경우 */
                if (gftAuthRVO.getUserWrongCnt().equals("0")) {
                	// 에러 카운트 초기화, 성공여부 저장
                    passwordInitSVO.setInitYn("Y");
                    customerService.updatePasswordErrCnt(passwordInitSVO);
                    rvo.setUserWrongCnt(0);
                    rvo.setIntegrationCheckTpCd(GIFTISHOW_M);
                    rvo.setIntegrationCheckTpNm("기쇼회원");
                    rvo.setGiftishowMemberAuthPassYn("Y");
                    rvo.setCstNm(gftAuthRVO.getUserName());
                    rvo.setJoinDtm(gftAuthRVO.getUserInstDt() + gftAuthRVO.getUserInstTm());
                    rvo.setAddCrtfPhoneNo(gftAuthRVO.getUserMdn());
                    
                    // 기쇼 번호가 규격에 안맞을 경우, 방어처리
                    if(isEmpty(gftAuthRVO.getUserMdn()) &&
                            gftAuthRVO.getUserMdn().length() != 10 &&
                            gftAuthRVO.getUserMdn().length() != 11) {
                        gftAuthRVO.setUserMdn("");
                    }

                    // 기쇼는 CI 수집여부에 따라 본인인증 처리
                    if(gftAuthRVO.getUserAuthCiCheckYn() != null
                            && gftAuthRVO.getUserAuthCiCheckYn().equals("Y")
                            && !isEmpty(gftAuthRVO.getUserAuthCi())
                            && !isEmpty(gftAuthRVO.getUserName())
                            && !isEmpty(gftAuthRVO.getUserBirthday())
                            && !isEmpty(gftAuthRVO.getUserSex())
                            && !isEmpty(gftAuthRVO.getUserMdn())) {
                        // IntegrationMergeCheck에서 해당 값 비교
                        SessionUtil.setCstNm(gftAuthRVO.getUserName());
                        SessionUtil.setGnrTpCd(gftAuthRVO.getUserSex().equals("M") ? "1" : "2");
                        SessionUtil.setBirthdate(gftAuthRVO.getUserBirthday());
                        SessionUtil.setCrtftelno(gftAuthRVO.getUserMdn());
                        rvo.setCiExistsYn(YN_Y);
                    } else {
                        rvo.setCiExistsYn(YN_N);
                    }

                    if(gftAuthRVO.getUserAuthCi() != null) {
                        SessionUtil.setApCi(gftAuthRVO.getUserAuthCi());
                    }
                    gsUserInfo.setCustNm(gftAuthRVO.getUserName());
                    if(gftAuthRVO.getUserName() != null && gftAuthRVO.getUserName().matches("^[A-Za-z ]+$")) {
                        gsUserInfo.setCustEngNm(gftAuthRVO.getUserName());
                    }
                    gsUserInfo.setBirDate(gftAuthRVO.getUserBirthday());
                    if(gftAuthRVO.getUserSex() != null) {
                        gsUserInfo.setGnrTpCd(gftAuthRVO.getUserSex().equals("M") ? "1" : "2");
                    }
                    gsUserInfo.setPhoneNo(gftAuthRVO.getUserMdn());
                    rvo.setGsUserInfo(gsUserInfo);

                    res.setResultCode(HttpStatus.OK.toString());
                    res.setResultMessage("정상적으로 처리되었습니다.");

                    /**
                     *  로그인 인증에 통과 한 계정정보는 세션에 임시 저장한다.
                     *  저장한 정보는 추후, 통합전환 로직에서 사용한 뒤 삭제한다.
                     */
                    try{
                        log.info("[integrationLoginCheck] GftUser-2 ::: {}", gftAuthRVO);
                        SessionUtil.setGftUser(objectMapper.writeValueAsString(gftAuthRVO));
                    } catch (Exception e) {
                        throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "기프티쇼 유저 정보 저장 중 오류가 발생했습니다.");
                    }

                    // 1.2.2.2 기프티쇼 회원 인증 실패
                } else if (gftAuthRVO.getUserWrongCnt().equals("10")) {
                    passwordInitSVO.setInitYn("N");
                    customerService.updatePasswordErrCnt(passwordInitSVO);

                    res.setResultCode("11");
                    res.setResultMessage("비밀번호 재설정 후 로그인 가능합니다.");
                    return res;
                } else {
                    // 기쇼는 실패횟수 자동 업데이트됨
                    rvo.setUserWrongCnt(Integer.parseInt(gftAuthRVO.getUserWrongCnt()));
                    rvo.setIntegrationCheckTpCd(GIFTISHOW_M);
                    rvo.setIntegrationCheckTpNm("기쇼회원");
                }
                // 1.2.3 기프티쇼 회원 인증 실패 (조회 한 ID 미존재) OR 10회이상 로그인 실패로 계정 잠김 등
            } else {
                // 1.2.3.1 10회 이상 로그인 실패했을 경우
                if (gftAuthRes != null && gftAuthRes.getResultCode().equals(LOGIN_LOCK)) {
                    res.setResultCode("11");
                    res.setResultMessage("비밀번호 재설정 후 로그인 가능합니다.");
                    return res;
                    // 1.2.3.2 통합/알파/기쇼 모두 미 해당일 경우
                } else {
                    res.setResultMessage("가입정보를 찾을 수 없습니다."); // 미가입 에러 코드 주입
                    res.setResultCode("13");
                    res.setData(rvo);
                    return res;
                }
            }
        }

        res.setData(rvo);

        log.info("integrationCheck end");

        return res;
    }

    /**
     * 로그인 결과와 본인인증 결과를 교차검증
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<CustomerIntegrationCheckRVO> integrationLoginMergeCheck(CustomerIntegrationLoginCheckSVO svo) throws RestException {
        RestResponse<CustomerIntegrationCheckRVO> res = new RestResponse<>();
        CustomerIntegrationCheckRVO rvo = new CustomerIntegrationCheckRVO();
        CustomerIntegrationTargetRVO targetRVO = new CustomerIntegrationTargetRVO();
        boolean giftishowCiEqual = false;
        boolean  alphaCiEqual = false;
        boolean giftishowPhoneEqual = false;
        boolean  alphaPhoneEqual = false;
        String authType = "";   // 인증유형, 00: 기쇼, 01: 알파, 02: 대상없음
        GiftiShowUserRVO gsRvo = null;
        CustomerRVO apRvo = null;

        log.info("[CustomerIntegrationLoginCheck] start");

        log.info("[CustomerIntegrationLoginCheck] svo: {}", svo);

        res.setResultCode(HttpStatus.OK.toString());
        res.setResultMessage("정상적으로 조회되었습니다.");

        // 마스킹 한 유저이름 저장
        rvo.setCstNm(getMaskingCstNm(svo.getCustNm()));

        // CI가 세션에 없을 경우 정상적인 흐름이 아니므로 오류를 반환한다. (본인인증 시 세션에 CI 생성됨)
        if(isEmpty(SessionUtil.getApCi())) {
            throw new RestUnwatchedException(NOTFOUND_CI);
        }

        try {
            // 알파 & 기쇼 인증 유저 정보가 있을 경우
            if (SessionUtil.getApUser() != null && SessionUtil.getGftUser() != null) {
                gsRvo = objectMapper.readValue(SessionUtil.getGftUser(), GiftiShowUserRVO.class);
                apRvo = objectMapper.readValue(SessionUtil.getApUser(), CustomerRVO.class);

                // 기쇼 CI 및 휴대전화번호 일치하는가?
                if (gsRvo.getUserAuthCi().equals(SessionUtil.getApCi()) && gsRvo.getUserMdn().equals(svo.getPhoneNo())) {
                    giftishowCiEqual = true;
                }

                // 알파 4대정보가 일치하는가?
                if (apRvo.getCustNm().equals(svo.getCustNm()) &&
                        apRvo.getBirDate().equals(svo.getBirDate()) &&
                        apRvo.getGnrTpCd().equals(svo.getGnrTpCd()) &&
                        apRvo.getPhoneNo().equals(svo.getPhoneNo())) {
                    alphaCiEqual = true;
                }

                // 기쇼 & 알파 모두 인증정보 일치하면 알파 선택
                if (giftishowCiEqual && alphaCiEqual) {
                    authType = "00";
                    // 알파만 일치하면 알파 선택
                } else if (alphaCiEqual) {
                    authType = "00";
                    SessionUtil.removeGftUser();
                    // 기쇼만 일치하면 기쇼 선택
                } else if (giftishowCiEqual) {
                    authType = "01";
                    SessionUtil.removeApUser();
                    // 모두 인증 실패인 경우
                } else {
                    // 기쇼 휴대폰번호가 일치하는가?
                    if (gsRvo.getUserMdn().equals(svo.getPhoneNo())) {
                        giftishowPhoneEqual = true;
                    }
                    // 알파 휴대폰번호가 일치하는가?
                    if (apRvo.getPhoneNo().equals(svo.getPhoneNo())) {
                        alphaPhoneEqual = true;
                    }

                    // 기쇼 & 알파 모두 휴대전화번호 일치하면 알파 선택
                    if (giftishowPhoneEqual && alphaPhoneEqual) {
                        authType = "00";
                        // 알파만 일치하면 알파 선택
                    } else if (alphaPhoneEqual) {
                        authType = "00";
                        SessionUtil.removeGftUser();
                        // 기쇼만 일치하면 기쇼 선택
                    } else if (giftishowPhoneEqual) {
                        authType = "01";
                        SessionUtil.removeApUser();
                        // 모두 인증 실패인 경우
                    } else {
                        authType = "02";
                        SessionUtil.removeApUser();
                        SessionUtil.removeGftUser();
                    }
                }
            // 알파만 인증정보 일치
            } else if (SessionUtil.getApUser() != null) {
                apRvo = objectMapper.readValue(SessionUtil.getApUser(), CustomerRVO.class);
                // 알파 4대정보가 일치하는가?
                if (apRvo.getCustNm().equals(svo.getCustNm()) &&
                        apRvo.getBirDate().equals(svo.getBirDate()) &&
                        apRvo.getGnrTpCd().equals(svo.getGnrTpCd()) &&
                        apRvo.getPhoneNo().equals(svo.getPhoneNo())) {
                    authType = "00";
                } else {
                    authType = "02";
                }
            // 기쇼만 인증정보 일치
            } else if (SessionUtil.getGftUser() != null) {
                gsRvo = objectMapper.readValue(SessionUtil.getGftUser(), GiftiShowUserRVO.class);
                // 기쇼 CI 및 휴대전화번호 일치하는가?
                if (gsRvo.getUserAuthCi().equals(SessionUtil.getApCi()) && gsRvo.getUserMdn().equals(svo.getPhoneNo())) {
                    authType = "01";
                } else {
                    authType = "02";
                }
                // 알파 인증 유저가 있을 경우

            } else {
                throw new RestException(HttpStatus.BAD_REQUEST, "로그인 가능한 회원정보가 없습니다.");
            }

            String userTpCd = "1";

            switch (authType) {
                case "00":
                    rvo.setIntegrationCheckTpNm("알파회원");
                    rvo.setIntegrationCheckTpCd(ALPHA_M);
                    rvo.setAlphaMemberAuthPassYn("Y");
                    targetRVO.setJoinDtm(apRvo.getMmrInstDtm());
                    targetRVO.setWebMmrId(apRvo.getWebMmrId());
                    targetRVO.setChannel("1");  // 알파
                    // SNS 가입정보가 있을 경우 SNS 회원으로 설정
                    if (!isEmpty(apRvo.getSnsTpCd())) {
                        switch (apRvo.getSnsTpCd()) {
                            case "01":
                                userTpCd = "2";
                                break;    // 네이버
                            //case "02": userTpCd = "3";break;    // 페이스북
                            case "03":
                                userTpCd = "4";
                                break;   // 카카오
                            case "04":
                                userTpCd = "5";
                                break;   // 애플
                            case "05":
                                userTpCd = "6";
                                break;   // 앱카드
                            case "06":
                                userTpCd = "7";
                                break;   // 페이북
                        }
                    }
                    targetRVO.setUserTpCd(userTpCd);
                    rvo.getTargets().add(targetRVO);
                    break;
                case "01":
                    rvo.setIntegrationCheckTpNm("기쇼회원");
                    rvo.setIntegrationCheckTpCd(GIFTISHOW_M);
                    rvo.setGiftishowMemberAuthPassYn("Y");
                    targetRVO.setWebMmrId(getMaskingWebMmrId(gsRvo.getUserId()));
                    targetRVO.setJoinDtm(gsRvo.getUserInstDt() + gsRvo.getUserInstTm());
                    targetRVO.setChannel("2");  // 기쇼
                    // SNS 가입정보가 있을 경우 SNS 회원으로 설정
                    if (!isEmpty(gsRvo.getUserType())) {
                        switch (gsRvo.getUserType()) {
                            case "2":
                                userTpCd = "4";
                                break;    // 카카오
                            case "3":
                                userTpCd = "2";
                                break;    // 네이버
                            case "4":
                                userTpCd = "3";
                                break;    // 페이스북
                            case "5":
                                userTpCd = "5";
                                break;    // 애플
                        }
                    }
                    targetRVO.setUserTpCd(userTpCd);
                    rvo.getTargets().add(targetRVO);
                    break;
                case "02":
                    // 미가입자면 기쇼/알파 세션정보 삭제
                    SessionUtil.removeApUser();
                    SessionUtil.removeGftUser();
                    break;
                default:
                    throw new RestException(HttpStatus.BAD_REQUEST, "로그인 가능한 회원정보가 없습니다.");
            }

            res.setData(rvo);

        } catch(Exception e) {
            log.error("[CustomerIntegrationLoginCheck] ::: {}", e.getMessage());
            throw new RestException(HttpStatus.BAD_REQUEST, "로그인 통합 체크 중 오류가 발생했습니다.");
        }

        if(rvo.getGiftishowMemberAuthPassYn().equals(YN_Y) && !isEmpty(gsRvo)) {
            // 기쇼 4대정보 혹은 CI가 없는가?
            // 그럴 경우 체크가 필요
            boolean gsCheck = isEmpty(gsRvo.getUserAuthCiCheckYn())
                    || gsRvo.getUserAuthCiCheckYn().equals("N")
                    || isEmpty(gsRvo.getUserAuthCi())
                    || isEmpty(gsRvo.getUserName())
                    || isEmpty(gsRvo.getUserBirthday())
                    || isEmpty(gsRvo.getUserSex())
                    || isEmpty(gsRvo.getUserMdn());

            // 미통합 기쇼회원의 휴대폰번호가 본인인증 휴대폰번호와 일치하지 않는 경우
            if(gsCheck &&
               !gsRvo.getUserMdn().equals("01000000000") &&
               !gsRvo.getUserMdn().equals(SessionUtil.getCrtftelno())) {
                log.error("[CustomerIntegrationLoginCheck] 미통합 기쇼회원의 휴대폰번호가 일치하지 않습니다. ::: crtfTelNo {} , gsRvo ::: {}",SessionUtil.getCrtftelno(), gsRvo);
                throw new RestUnwatchedException(INVALID_PHONENO);
            }
        }

        // 통합 회원정보 조회
        CustomerFindSVO customerFindSVO = new CustomerFindSVO();
        customerFindSVO.setCi(SessionUtil.getApCi());
        List<CustomerFindRVO> mRvo = customerService.findCustomerByCiForWithdrawal(customerFindSVO);

        for (CustomerFindRVO mergeRvo : mRvo) {
            // 탈퇴 한지 30일 이전인 통합 회원일 경우
            if (mergeRvo.getWtwYn().equals(YN_Y) && mergeRvo.getReJoinYn().equals(YN_N)) {
                throw new RestUnwatchedException(HttpStatus.GONE, "회원 탈퇴 후 30일 이후 가입하실 수 있습니다.");
            } else {
                // 통합회원이 조회 된 경우
                rvo.setIntegrationCheckTpNm("통합회원");
                rvo.setIntegrationCheckTpCd(INTEGRATION_M);
                rvo.setIntegrationMemberAuthPassYn("Y");
                targetRVO.setWebMmrId(getMaskingWebMmrId(mergeRvo.getWebMmrId()));
                targetRVO.setJoinDtm(mergeRvo.getMmrInstDtm());
                targetRVO.setChannel("1");  // 알파
                // SNS 가입정보가 있을 경우 SNS 회원으로 설정
                String userTpCd = "1";
                if (!isEmpty(mergeRvo.getSnsTpCd())) {
                    switch (mergeRvo.getSnsTpCd()) {
                        case "01":
                            userTpCd = "2";
                            break;    // 네이버
                        //case "02": userTpCd = "3";break;  // 페이스북
                        case "03":
                            userTpCd = "4";
                            break;   // 카카오
                        case "04":
                            userTpCd = "5";
                            break;   // 애플
                        case "05":
                            userTpCd = "6";
                            break;   // 앱카드
                        case "06":
                            userTpCd = "7";
                            break;   // 페이북
                    }
                }
                targetRVO.setUserTpCd(userTpCd);

                rvo.getTargets().add(targetRVO);
            }
            res.setData(rvo);
            return res;
        }

        return res;
    }

    /**
     * 본인인증 후 회원통합 인증 확인
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<CustomerIntegrationCheckRVO> integrationMergeCheck(CustomerFindSVO svo) throws RestException {
        RestResponse<CustomerIntegrationCheckRVO> res = new RestResponse<>();
        CustomerIntegrationCheckRVO rvo = new CustomerIntegrationCheckRVO();
        SavePointSummarySVO savePointSVO = new SavePointSummarySVO();
        AlphaPointSummarySVO alphaPointSVO = new AlphaPointSummarySVO();
        GiftiShowUserIntegrationTargetUserSVO gsSvo = new GiftiShowUserIntegrationTargetUserSVO();
        GiftiShowUserRVO gsSRvo = null;
        CustomerRVO apSRvo = null;
        String nonIntgAlphaWtwDate = "";    // 탈퇴한 알파계정의 탈퇴일자

        log.info("[integrationMergeCheck] start");

        log.info("[integrationMergeCheck] svo: {}", svo);

        // 본인인증 여부 삭제(ID찾기/PW재설정 에서 중복사용 방지)
        SessionUtil.setSelfCertificationYn(null);

        // 통합전환 정보 캐시 삭제가 필요할 경우 실행
        if(!isEmpty(svo.getNoCache()) && svo.getNoCache()) {
            SessionUtil.removeIntegrationInfo();
        }

        res.setResultCode(HttpStatus.OK.toString());
        res.setResultMessage("정상적으로 조회되었습니다.");
        // CI가 세션에 없을 경우 정상적인 흐름이 아니므로 오류를 반환한다. (본인인증 시 세션에 CI 생성됨)
        if(isEmpty(SessionUtil.getApCi())) {
            throw new RestUnwatchedException(NOTFOUND_CI);
        }

        // 인증정보가 일치하지 않는 경우 (SNS로그인 제외 - SNS는 인증정보 다를 수 있고, 그럴 경우 새로 본인인증한 정보로 사용)
        if(isEmpty(SessionUtil.getSnsLoginId())) {
            if(isEmpty(SessionUtil.getCstNm()) || !svo.getCustNm().equals(SessionUtil.getCstNm())
                    || isEmpty(SessionUtil.getCrtftelno()) || !svo.getPhoneNo().equals(SessionUtil.getCrtftelno())
                    || isEmpty(SessionUtil.getBirthdate()) || !svo.getBirDate().equals(SessionUtil.getBirthdate())
                    || isEmpty(SessionUtil.getGnrTpCd()) || !svo.getGnrTpCd().equals(SessionUtil.getGnrTpCd())) {
                throw new RestException(HttpStatus.BAD_REQUEST, "인증정보가 일치하지 않습니다.");
            }
        }

        // 웹회원ID가 있을 경우, Session에 저장 ( 이후 비밀번호 재설정 캐싱 )
        if(!isEmpty(svo.getWebMmrId())) {
            SessionUtil.setCstWebId(svo.getWebMmrId());
        }

        // 유저이름 저장
        rvo.setCstNm(svo.getCustNm());

        try {
            // 1. 통합 회원정보 조회
            CustomerFindSVO customerFindSVO = new CustomerFindSVO();
            customerFindSVO.setCi(SessionUtil.getApCi());
            List<CustomerFindRVO> mRvo = customerService.findCustomerByCiForWithdrawal(customerFindSVO);

            for (CustomerFindRVO mergeRvo : mRvo) {
                // 비밀번호 재설정에서 대상 검증하는 경우, 웹 회원 ID가 동일한 Target만 사용
                if (isEmpty(svo.getWebMmrId()) || (svo.getWebMmrId() != null && svo.getWebMmrId().equals(mergeRvo.getWebMmrId()))) {
                    // 탈퇴 한 회원정보가 있고, 신규가입일 경우 오류 처리 (SNS)
                    if (mergeRvo.getWtwYn().equals("Y")) {
                        // 탈퇴 허용여부가 N이면 예외처리
                        // 아이디 찾기 / 비밀번호 재설정 등에서는 탈퇴회원정보는 제외 위해 사용
                        if (isEmpty(svo.getWtwExcludeYn()) && SessionUtil.getApUser() == null && SessionUtil.getGftUser() == null) {
                            throw new RestException(HttpStatus.GONE, "30:" + mergeRvo.getWtwDate());
                        }
                    } else {
//                        // SNS 로그인 시도 -> SNS 계정정보 없음 -> 4대정보 없음 -> 본인인증 -> 통합회원 존재 AND 다른 SNS 정보 보유 시 업데이트
//                        if(!isEmpty(SessionUtil.getSnsUser())) {
//                            SocialLoginRVO snsUser = objectMapper.readValue(SessionUtil.getSnsUser(), SocialLoginRVO.class);
//
//                            // SNS 회원 정보를 조회하고, 존재하면 해당 SNS_ID를 조회된 SNS_ID로 업데이트한다.
//                            CustomerSnsLinkRVO customerSnsLinkRvo = null;
//                            CustomerSnsLinkSVO cslSvo = new CustomerSnsLinkSVO();
//                            cslSvo.setCstId(mergeRvo.getCustId());
//                            cslSvo.setSnsTpCd(snsUser.getSnsTpCd());
//                            cslSvo.setSnsUsrId("");
//                            customerSnsLinkRvo = snsAuthMainDbMapper.getCustomerIntgSnsLink(cslSvo);
//
//                            // 기존에 등록된 sns 계정이라면 토큰 업데이트를 진행한다.
//                            if (customerSnsLinkRvo != null) {
//                                CustomerSnsLinkSaveSVO saveSvo = new CustomerSnsLinkSaveSVO();
//
//                                saveSvo.setCstId(mergeRvo.getCustId());
//                                saveSvo.setSnsTpCd(snsUser.getSnsTpCd());
//                                saveSvo.setSnsUsrId(snsUser.getProviderUserId());
//                                saveSvo.setPrflAddrVal(snsUser.getProfileImage());
//                                saveSvo.setImgAddrVal(snsUser.getThumbnailImage());
//                                saveSvo.setAccsTokenVal(snsUser.getAccessToken());
//                                saveSvo.setUpdTokenVal(snsUser.getRefreshToken());
//                                saveSvo.setAccsTokenExprTimeVal(snsUser.getExpireTime());
//                                CommonUtil.setSystemId(saveSvo);
//
//                                // 기존 SNS 정보, 로그인정보로 업데이트
//                                log.info("[integrationMergeCheck] 중복 SNS 연동정보 업데이트 ::: {}", saveSvo);
//                                snsAuthMainDbMapper.updateCustomerSnsLink(saveSvo);
//                            } else {
//                                // 신규 등록
//                                log.info("[integrationMergeCheck] SNS 연동정보 신규등록 ::: {}", snsUser);
//                                snsUser.setCstId(mergeRvo.getCustId());
//                                CommonUtil.setSystemId(snsUser);
//                                snsAuthService.insertSnsLoginInfo(snsUser);
//                            }
//                        }
                        // 통합회원이 조회 된 경우
                        rvo.setIntegrationCheckTpNm("통합회원");
                        rvo.setIntegrationCheckTpCd(INTEGRATION_M);
                        rvo.setIntegrationMemberAuthPassYn("Y");
                        CustomerIntegrationTargetRVO targetRVO = new CustomerIntegrationTargetRVO();
                        targetRVO.setWebMmrId(mergeRvo.getWebMmrId());
                        targetRVO.setJoinDtm(mergeRvo.getMmrInstDtm());
                        targetRVO.setChannel("1");  // 알파
                        targetRVO.setUmmrYn(YN_Y);

                        CustomerSVO cSVO = new CustomerSVO();
                        cSVO.setCstId(mergeRvo.getCustId());
                        cSVO.setSnsTpCd(KTM_SNS_TP_CD);
                        rvo.setDlgKtmYn(customerMapper.getSnsJoinYn(cSVO) > 0);

                        // T2M 본인인증 시, 일치하는 CST_ID가 있는 경우
                        if(svo.getTvCstId() != null && svo.getTvCstId().equals(mergeRvo.getCustId())) {
                            rvo.setTvCstEeqYn("Y");
                        }

                        // SNS 가입정보가 있을 경우 SNS 회원으로 설정
                        String userTpCd = "1";
                        if (!isEmpty(mergeRvo.getSnsTpCd())) {
                            switch (mergeRvo.getSnsTpCd()) {
                                case "01":
                                    userTpCd = "2";
                                    break;    // 네이버
                                //case "02": userTpCd = "3";break;    // 페이스북
                                case "03":
                                    userTpCd = "4";
                                    break;   // 카카오
                                case "04":
                                    userTpCd = "5";
                                    break;   // 애플
                                case "05":
                                    userTpCd = "6";
                                    break;   // 앱카드
                                //case "06": userTpCd = "7"; break;   // 페이북
                            }
                        }
                        targetRVO.setUserTpCd(userTpCd);
                        targetRVO.setCstId(mergeRvo.getCustId());
                        targetRVO.setSnsLinkTpCd(customerService.searchSnsLinkList(mergeRvo.getCustId()));

                        // 통합회원의 CST_ID 저장 ( SNS 병합 시 사용 )
                        SessionUtil.setCstId(mergeRvo.getCustId());
                        SessionUtil.setDlgCstId(mergeRvo.getCustId());

                        rvo.getTargets().add(targetRVO);

                        res.setData(rvo);
                        // 조회제한여부가 없으면 통합회원을 찾았을 경우 바로 반환 (아이디 찾기에서는 Y)
                        if (isEmpty(svo.getSchLmtYn()) || !svo.getSchLmtYn().equals("N")) {
                            if (SessionUtil.getGftUser() != null) {
                                try {
                                    gsSRvo = objectMapper.readValue(SessionUtil.getGftUser(), GiftiShowUserRVO.class);
                                    if(!isEmpty(gsSRvo)) {
                                        // 기쇼 4대정보 혹은 CI가 없는가?
                                        // 그럴 경우 체크가 필요
                                        boolean gsCheck = isEmpty(gsSRvo.getUserAuthCiCheckYn())
                                                || gsSRvo.getUserAuthCiCheckYn().equals("N")
                                                || isEmpty(gsSRvo.getUserAuthCi())
                                                || isEmpty(gsSRvo.getUserName())
                                                || isEmpty(gsSRvo.getUserBirthday())
                                                || isEmpty(gsSRvo.getUserSex())
                                                || isEmpty(gsSRvo.getUserMdn());

                                        // 미통합 기쇼회원의 휴대폰번호가 본인인증 휴대폰번호와 일치하지 않는 경우
                                        if(gsCheck &&
                                          !gsSRvo.getUserMdn().equals("01000000000") &&
                                          !gsSRvo.getUserMdn().equals(SessionUtil.getCrtftelno())) {
                                            log.error("[integrationMergeCheck] 미통합 기쇼회원의 휴대폰번호가 일치하지 않습니다. ::: crtfTelNo {} , gsSRvo ::: {}",SessionUtil.getCrtftelno(), gsSRvo);
                                            throw new RestUnwatchedException(INVALID_PHONENO);
                                        }
                                    }

                                }
                                catch (RestException e) {
                                    throw e;
                                }
                                catch (Exception e) {
                                    log.error("[integrationMergeCheck] NonIntegration GiftishowLogin Error ::: {}", e);
                                    throw new RestException(HttpStatus.BAD_REQUEST, "미통합 기프티쇼 로그인 확인 중 오류가 발생했습니다.");
                                }
                            }

                            return res;
                        }
                    }
                }
            }
        }
        catch (RestException e) {
            throw e;
        }
        catch (Exception e) {
            log.error("[integrationMergeCheck] Integration AlphaSearch Error ::: {}", e);
            throw new RestException(HttpStatus.BAD_REQUEST, "통합 알파 조회 중 오류가 발생했습니다.");
        }

        try {
            // 2. 기프티쇼 회원 조회
            gsSvo.setUserMdn(svo.getPhoneNo());
            gsSvo.setUserAuthCi(SessionUtil.getApCi());

            RestResponse<GiftiShowUserRVO> gsRvoRes =  giftiShowIntegratedInfoList(gsSvo);

            // 2.1 기프티쇼 조회 성공
            if(gsRvoRes != null && gsRvoRes.getResultCode().equals("0000")) {
                List<GiftiShowUserRVO> gsList = (List<GiftiShowUserRVO>) objectMapper.convertValue(gsRvoRes.getDataList(), List.class);

                // 2.1.1 기프티쇼 회원정보가 있는 경우
                if(!gsList.isEmpty()) {
                    for (int i = 0; i < gsList.size(); i++) {
                        GiftiShowUserRVO gsRvo = objectMapper.convertValue(gsList.get(i), GiftiShowUserRVO.class);
                        // 비밀번호 재설정에서 대상 검증하는 경우, 웹 회원 ID가 동일하고 상태가 정지가 아닌 Target만 사용
                        if(isEmpty(svo.getWebMmrId()) || (svo.getWebMmrId() != null && svo.getWebMmrId().equals(gsRvo.getUserId()) && gsRvo.getUserStatus().equals("1"))) {
                            // 첫 사이클에 rvo에 기쇼회원여부 저장
                            if(!rvo.getGiftishowMemberAuthPassYn().equals("Y")) {
                                rvo.setIntegrationCheckTpNm("기쇼회원");
                                rvo.setIntegrationCheckTpCd(GIFTISHOW_M);
                                rvo.setGiftishowMemberAuthPassYn("Y");
                                SessionUtil.setGsCstId(gsRvo.getUserId());
                            }
                            CustomerIntegrationTargetRVO targetRVO = new CustomerIntegrationTargetRVO();
                            targetRVO.setWebMmrId(gsRvo.getUserId());
                            targetRVO.setJoinDtm(gsRvo.getUserInstDt() + gsRvo.getUserInstTm());
                            targetRVO.setChannel("2");  // 기쇼
                            targetRVO.setUmmrYn(YN_N);
                            // SNS 가입정보가 있을 경우 SNS 회원으로 설정
                            String userTpCd = "1";
                            if(!isEmpty(gsRvo.getUserType())) {
                                switch(gsRvo.getUserType()) {
                                    case "2": userTpCd = "4"; break;    // 카카오
                                    case "3": userTpCd = "2"; break;    // 네이버
                                    case "4": userTpCd = "3"; break;    // 페이스북
                                    case "5": userTpCd = "5"; break;    // 애플
                                }
                            }
                            targetRVO.setUserTpCd(userTpCd);
                            targetRVO.setCstId(gsRvo.getUserNo());

                            // 아이디 찾기에서 온 요청이면, 기쇼도 SNS 정보 표시
                            if (!isEmpty(svo.getSchLmtYn()) && svo.getSchLmtYn().equals("N")) {
                                if(!isEmpty(targetRVO.getUserTpCd().equals("1"))) {
                                    List<String> snsLinkTpCd = new ArrayList<>();
                                    switch(targetRVO.getUserTpCd()) {
                                        case "4": snsLinkTpCd.add("03"); break;   // 카카오
                                        case "2": snsLinkTpCd.add("01"); break;   // 네이버
                                        case "5": snsLinkTpCd.add("04"); break;   // 애플
                                    }
                                    targetRVO.setSnsLinkTpCd(snsLinkTpCd);
                                }
                            }

                            rvo.getTargets().add(targetRVO);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("[integrationMergeCheck] NonIntegration GiftishowSearch Error ::: {}", e);
            throw new RestException(HttpStatus.BAD_REQUEST, "미통합 기프티쇼 조회 중 오류가 발생했습니다.");
        }

        // 2.2 기쇼 로그인 인증정보 존재
         if (SessionUtil.getGftUser() != null) {
             try {
                 gsSRvo = objectMapper.readValue(SessionUtil.getGftUser(), GiftiShowUserRVO.class);

                 List<CustomerIntegrationTargetRVO> targets = rvo.getTargets();
                 GiftiShowUserRVO finalGsSRvo = gsSRvo;
                 boolean exist = targets.stream().anyMatch(user -> user.getCstId().equals(finalGsSRvo.getUserId()));

                 // 로그인 한 정보가 타겟에 없을 경우만 추가
                 if(!exist) {
                     // 첫 사이클에 rvo에 기쇼회원여부 저장 (윗 단계에서 했을 경우 미실행)
                     if(!rvo.getGiftishowMemberAuthPassYn().equals("Y")) {
                         rvo.setIntegrationCheckTpNm("기쇼회원");
                         rvo.setIntegrationCheckTpCd(GIFTISHOW_M);
                         rvo.setGiftishowMemberAuthPassYn("Y");
                         SessionUtil.setGsCstId(gsSRvo.getUserId());
                     }
                     CustomerIntegrationTargetRVO targetRVO = new CustomerIntegrationTargetRVO();
                     targetRVO.setWebMmrId(gsSRvo.getUserId());
                     targetRVO.setJoinDtm(gsSRvo.getUserInstDt() + gsSRvo.getUserInstTm());
                     targetRVO.setChannel("2");  // 기쇼
                     targetRVO.setUmmrYn(YN_N);
                     // SNS 가입정보가 있을 경우 SNS 회원으로 설정
                     String userTpCd = "1";
                     if(!isEmpty(gsSRvo.getUserType())) {
                         switch(gsSRvo.getUserType()) {
                             case "2": userTpCd = "4"; break;    // 카카오
                             case "3": userTpCd = "2"; break;    // 네이버
                             case "4": userTpCd = "3"; break;    // 페이스북
                             case "5": userTpCd = "5"; break;    // 애플
                         }
                     }
                     targetRVO.setUserTpCd(userTpCd);
                     targetRVO.setCstId(gsSRvo.getUserNo());

                     // 아이디 찾기에서 온 요청이면, 기쇼도 SNS 정보 표시
                     if (!isEmpty(svo.getSchLmtYn()) && svo.getSchLmtYn().equals("N")) {
                         if(!isEmpty(targetRVO.getUserTpCd().equals("1"))) {
                             List<String> snsLinkTpCd = new ArrayList<>();
                             switch(targetRVO.getUserTpCd()) {
                                 case "4": snsLinkTpCd.add("03"); break;   // 카카오
                                 case "2": snsLinkTpCd.add("01"); break;   // 네이버
                                 case "5": snsLinkTpCd.add("04"); break;   // 애플
                             }
                             targetRVO.setSnsLinkTpCd(snsLinkTpCd);
                         }
                     }

                     rvo.getTargets().add(targetRVO);
                 }
             } catch (Exception e) {
                 log.error("[integrationMergeCheck] NonIntegration GiftishowLogin Error ::: {}", e);
                 throw new RestException(HttpStatus.BAD_REQUEST, "미통합 기프티쇼 로그인 확인 중 오류가 발생했습니다.");
             }
         }

        // 3. 비통합 알파 회원 조회
        try {
            svo.setUmmrYn(YN_N);
            svo.setNoIdCheck(YN_Y); // TV, 전화 회원도 포함
            List<CustomerFindRVO> apRvoList = customerService.findCustomerIdForWithdrawal(svo);
            if(apRvoList != null && !apRvoList.isEmpty()) {
                // 아이디 찾기에서 조회한 경우, 유효한 아이디만 반환
                if(svo.getSchLmtYn() != null && svo.getSchLmtYn().equals("N")) {
                    apRvoList = apRvoList.stream().filter(obj -> !obj.getUmmrYn().equals("Y") && !isEmpty(obj.getWebMmrId())).collect(Collectors.toList());
                } else {
                    // 일반 통합프로세스에서 호출 한 경우 TV, 전화까지 포함
                    apRvoList = apRvoList.stream().filter(obj -> !obj.getUmmrYn().equals("Y")).collect(Collectors.toList());
                }
            }

            // 3.1 비통합 알파회원 조회 성공
            if(apRvoList != null && !apRvoList.isEmpty()) {

                CustomerIntegrationTargetRVO targetRVO = null;

                for (CustomerFindRVO apRvo: apRvoList) {
                    targetRVO = new CustomerIntegrationTargetRVO();

                    // 비밀번호 재설정에서 대상 검증하는 경우, 웹 회원 ID가 동일한 Target만 사용
                    if(isEmpty(svo.getWebMmrId()) || (svo.getWebMmrId() != null && svo.getWebMmrId().equals(apRvo.getWebMmrId()))) {
                        // 미탈퇴 인 경우만 추가
                        if (apRvo.getWtwYn().equals(YN_N)){
                            // 첫 사이클에 rvo에 미통합 알파 회원여부 저장
                            if(!rvo.getAlphaMemberAuthPassYn().equals(YN_Y)) {
                                rvo.setAlphaMemberAuthPassYn(YN_Y);
                                // 3.1.1 미통합 알파회원 정보만 존재하는 경우
                                if(isEmpty(rvo.getIntegrationCheckTpCd())) {
                                    // 3.1.2 미통합 알파회원 정보만 존재하는 경우
                                    rvo.setIntegrationCheckTpNm("알파회원");
                                    rvo.setIntegrationCheckTpCd(ALPHA_M);
                                }
                                SessionUtil.setApCstId(apRvo.getCustId());
                            }
                            targetRVO.setWebMmrId(apRvo.getWebMmrId());
                            targetRVO.setJoinDtm(apRvo.getMmrInstDtm());
                            targetRVO.setChannel("1");  // 알파

                            // T2M 본인인증 시, 일치하는 CST_ID가 있는 경우
                            if(svo.getTvCstId() != null && svo.getTvCstId().equals(apRvo.getCustId())) {
                                rvo.setTvCstEeqYn("Y");
                            }

                            // SNS 가입정보가 있을 경우 SNS 회원으로 설정
                            String userTpCd = "1";
                            targetRVO.setUmmrYn(YN_N);
                            if(!isEmpty(apRvo.getSnsTpCd())) {
                                switch(apRvo.getSnsTpCd()) {
                                    case "01": userTpCd = "2";break;    // 네이버
                                    //case "02": userTpCd = "3";break;    // 페이스북
                                    case "03": userTpCd = "4"; break;   // 카카오
                                    case "04": userTpCd = "5"; break;   // 애플
                                    case "05": userTpCd = "6"; break;   // 앱카드
                                    //case "06": userTpCd = "7"; break;   // 페이북
                                }
                            }
                            targetRVO.setUserTpCd(userTpCd);
                            targetRVO.setCstId(apRvo.getCustId());
                            targetRVO.setSnsLinkTpCd(customerService.searchSnsLinkList(apRvo.getCustId()));
                            // 보유 알파포인트 조회 (ASIS 포인트)
                            alphaPointSVO.setCstId(apRvo.getCustId());
                            AlphaPointSummaryRVO alphaPointRVO = mypageAlphaService.getSummaryAlphaPoint(alphaPointSVO);

                            // 보유 적립금 조회
                            savePointSVO.setCustId(apRvo.getCustId());
                            SavePointSummaryRVO savePointRVO = mypageService.getSummarySavePoint(savePointSVO);

                            // 보유 알파포인트, 적립금 주입
                            if (alphaPointRVO != null) {
                                rvo.setAlphaPoint(rvo.getAlphaPoint() + CommonUtil.nvl(alphaPointRVO.getUsePssApnAmt(), "0"));
                            }
                            if (savePointRVO != null) {
                                rvo.setSavePoint(rvo.getSavePoint() + CommonUtil.nvl(savePointRVO.getUsePssPnAmt(), "0"));
                            }

                            rvo.getTargets().add(targetRVO);
                        } else {
                            // 알파 탈퇴 회원 존재여부 저장
                            // 탈퇴 한 회원정보가 있고, 신규가입일 경우 오류 처리 (SNS)
                            if (isEmpty(svo.getWtwExcludeYn()) && SessionUtil.getApUser() == null && SessionUtil.getGftUser() == null) {
                                nonIntgAlphaWtwDate = apRvo.getWtwDate();
                            }
                        }
                    }
                }

                // 정상 회원정보가 없을 경우 알파 정보 초기화
                if(isEmpty(targetRVO)) {
                    if(rvo.getIntegrationCheckTpCd().equals(ALPHA_M)) {
                        rvo.setIntegrationCheckTpNm("");
                        rvo.setIntegrationCheckTpCd("");
                    }
                    rvo.setAlphaMemberAuthPassYn("N");
                }
            }
        } catch(Exception e) {
            log.error("[integrationMergeCheck] NonIntegration AlphaSearch Error ::: {}", e);
            throw new RestException(HttpStatus.BAD_REQUEST, "미통합 알파 조회 중 오류가 발생했습니다.");
        }

        // 알파 로그인 정보 존재
        if (SessionUtil.getApUser() != null) {
            try {
                apSRvo = objectMapper.readValue(SessionUtil.getApUser(), CustomerRVO.class);

                List<CustomerIntegrationTargetRVO> targets = rvo.getTargets();
                CustomerRVO finalApSRvo = apSRvo;
                boolean exist = targets.stream().anyMatch(user -> user.getCstId().equals(finalApSRvo.getCustId()));

                // 로그인 한 정보가 타겟에 없을 경우만 추가
                if(!exist) {
                    CustomerIntegrationTargetRVO targetRVO = new CustomerIntegrationTargetRVO();
                    // 첫 사이클에 rvo에 알파회원여부 저장 (윗 단계에서 했을 경우 미실행)
                    if(!rvo.getAlphaMemberAuthPassYn().equals("Y")) {
                        rvo.setAlphaMemberAuthPassYn("Y");
                        // 3.1.1 미통합 알파회원 정보만 존재하는 경우
                        if(isEmpty(rvo.getIntegrationCheckTpCd())) {
                            // 3.1.2 미통합 알파회원 정보만 존재하는 경우
                            rvo.setIntegrationCheckTpNm("알파회원");
                            rvo.setIntegrationCheckTpCd(ALPHA_M);
                        }
                        SessionUtil.setApCstId(apSRvo.getCustId());
                    }
                    targetRVO.setWebMmrId(apSRvo.getWebMmrId());
                    targetRVO.setJoinDtm(apSRvo.getMmrInstDtm());
                    targetRVO.setChannel("1");  // 알파
                    targetRVO.setUmmrYn(apSRvo.getUmmrYn());
                    // SNS 가입정보가 있을 경우 SNS 회원으로 설정
                    String userTpCd = "1";
                    if(!isEmpty(apSRvo.getSnsTpCd())) {
                        switch(apSRvo.getSnsTpCd()) {
                            case "01": userTpCd = "2";break;    // 네이버
                            //case "02": userTpCd = "3";break;    // 페이스북
                            case "03": userTpCd = "4"; break;   // 카카오
                            case "04": userTpCd = "5"; break;   // 애플
                            case "05": userTpCd = "6"; break;   // 앱카드
                            //case "06": userTpCd = "7"; break;   // 페이북
                        }
                    }
                    targetRVO.setUserTpCd(userTpCd);
                    targetRVO.setCstId(apSRvo.getCustId());
                    targetRVO.setSnsLinkTpCd(customerService.searchSnsLinkList(apSRvo.getCustId()));

                    rvo.getTargets().add(targetRVO);
                }
            } catch (Exception e) {
                log.error("[integrationMergeCheck] NonIntegration AlphaLogin Error ::: {}", e);
                throw new RestException(HttpStatus.BAD_REQUEST, "미통합 알파 로그인 확인 중 오류가 발생했습니다.");
            }
        }

        if(rvo.getGiftishowMemberAuthPassYn().equals(YN_Y) && !isEmpty(gsSRvo)) {
            // 기쇼 4대정보 혹은 CI가 없는가?
            // 그럴 경우 체크가 필요
            boolean gsCheck = isEmpty(gsSRvo.getUserAuthCiCheckYn())
                    || gsSRvo.getUserAuthCiCheckYn().equals("N")
                    || isEmpty(gsSRvo.getUserAuthCi())
                    || isEmpty(gsSRvo.getUserName())
                    || isEmpty(gsSRvo.getUserBirthday())
                    || isEmpty(gsSRvo.getUserSex())
                    || isEmpty(gsSRvo.getUserMdn());

            // 미통합 기쇼회원의 휴대폰번호가 본인인증 휴대폰번호와 일치하지 않는 경우
            if(gsCheck &&
               !gsSRvo.getUserMdn().equals("01000000000") &&
               !gsSRvo.getUserMdn().equals(SessionUtil.getCrtftelno())) {
                log.error("[integrationMergeCheck] 미통합 기쇼회원의 휴대폰번호가 일치하지 않습니다. ::: crtfTelNo {} , gsSRvo ::: {}",SessionUtil.getCrtftelno(), gsSRvo);
                throw new RestUnwatchedException(INVALID_PHONENO);
            }
        }

        // 통합대상이 없을 경우
        if(rvo.getTargets().isEmpty()) {
            // 기쇼 계정이 없을 경우 가입 가능여부 조회
            RestResponse<GiftiShowUserJoinOutRVO> gsJoinRvoRes =  giftiShowUserJoinOut(gsSvo);

            // 기쇼 계정 가입 불가능인 경우
            if(gsJoinRvoRes.getResultCode().equals(HttpStatus.GONE.toString())) {
                GiftiShowUserJoinOutRVO gsJoinOutRvo = objectMapper.convertValue(gsJoinRvoRes.getData(), GiftiShowUserJoinOutRVO.class);
                throw new RestException(HttpStatus.GONE, "90:" + gsJoinOutRvo.getJoinOutDt());
            }
            // 알파 계정 가입 불가능인 경우
            if(!isEmpty(nonIntgAlphaWtwDate)) {
                throw new RestException(HttpStatus.GONE, "30:" + nonIntgAlphaWtwDate);
            }
            // 그 외 케이스 무시
        }

        log.info("[integrationMergeCheck] end");

        res.setData(rvo);

        return res;
    }

    /**
     * 통합회원 재인증
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public RestResponse<Boolean> reAuth(CustomerFindSVO svo) throws RestException {
        CustomerRVO apRvo = null;
        RestResponse<Boolean> res = new RestResponse<>();
        res.setResultCode(HttpStatus.OK.toString());
        res.setResultMessage("인증정보 재등록이 성공했습니다.");
        res.setData(Boolean.TRUE);
        
        // 시스템 정보 주입
        CommonUtil.setSystemId(svo);

        // 로그인 인증에 통과한 통합 회원정보 세션에서 조회
        if(SessionUtil.getApUser() != null) {
            try {
                apRvo = objectMapper.readValue(SessionUtil.getApUser(), CustomerRVO.class);
            } catch(Exception e) {
                log.info("REAUTH ERROR ::: 로그인 유저정보 변환 중 오류가 발생했습니다.");
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "로그인 유저정보 변환 중 오류가 발생했습니다.");
            }

            if(SessionUtil.getApCi() != null) {
                // 인증 정보가 일치하지 않을 경우
                if(!apRvo.getIpinCiNo().equals(SessionUtil.getApCi())) {
                    log.info("REAUTH ERROR ::: 인증정보가 일치하지 않아 갱신에 실패했습니다.");
                    throw new RestException(HttpStatus.BAD_REQUEST, "인증정보가 일치하지 않아 갱신에 실패했습니다.");
                } else {
                    // 인증전화번호 갱신 및 세션에서 인증정보 삭제
                    log.info("REAUTH INFO ::: 갱신 시작");
                    HashMap<String, Object> reqMap = new HashMap<>();
                    reqMap.put("CRTF_TELNO", svo.getPhoneNo());
                    reqMap.put("CST_ID", apRvo.getCustId());
                    reqMap.put("MDFPR_ID", svo.getMdfprId());

                    memberIntegrationMapper.updateDupCrtfPhoneNo(reqMap);

                    memberIntegrationMapper.updateCrtfPhoneNo(reqMap);

                    // 고객인증상세 IPIN_CI번호 다르면 간편 로그인 연결 삭제 START
                    SocialLoginSVO socialLoginSVO = new SocialLoginSVO();
                    socialLoginSVO.setSessionApCi(SessionUtil.getApCi());
                    socialLoginSVO.setCstId(apRvo.getCustId());
                    if(snsAuthMainDbMapper.getCrtfCnt(socialLoginSVO) == 0) {
                        SocialLogoutSVO socialLogoutSVO = new SocialLogoutSVO();
                        socialLogoutSVO.setCstId(apRvo.getCustId());
                        socialLogoutSVO.setDelType("ALL");

                        CustomerSnsLinkSVO customerSnsLinkSVO = new CustomerSnsLinkSVO();
                        customerSnsLinkSVO.setCstId(apRvo.getCustId());
                        List<CustomerSnsLinkRVO> customerSnsLinkList = snsAuthMainDbMapper.getListCustomerSnsLink(customerSnsLinkSVO);

                        // 앱카드로 최초가입했는지 여부 판단
                        boolean appCrdExists = customerSnsLinkList.stream().anyMatch(link -> "Y".equals(link.getSnsMmrJnYn()) && "05".equals(link.getSnsTpCd()));

                        snsAuthMainDbMapper.deleteCustomerSnsLink(socialLogoutSVO);

                        // 앱카드로 최초가입 안 했을 경우만 삭제
                        if(!appCrdExists) {
                            snsAuthMainDbMapper.clsCstAppCrdLnk(socialLogoutSVO); // 앱카드 계정 연결 해지
                        }

                        // 고객인증 정보 삭제
                        SessionUtil.removeSelfCertificationYn();
                        SessionUtil.removeApUser();
                        SessionUtil.removeApCI();
                    }

                    log.info("REAUTH INFO ::: 갱신 종료");
                }
            } else {
                log.info("REAUTH ERROR ::: CI 정보를 찾지 못했습니다.");
                throw new RestException(HttpStatus.BAD_REQUEST, "CI 정보를 찾지 못했습니다.");
            }
        } else {
            log.info("REAUTH ERROR ::: 통합 회원정보를 찾지 못했습니다.");
            throw new RestException(HttpStatus.BAD_REQUEST, "통합 회원정보를 찾지 못했습니다.");
        }

        return res;
    }

    /**
     * 아이디/비밀번호 로그인 인증
     * @param svo
     * @return
     * @throws RestException
     */
    public RestResponse<GiftiShowUserRVO> giftiShowLoginAuth(GiftiShowUserSVO svo) throws RestException {
        RestResponse<GiftiShowUserRVO> rvo = null;
        // UserID가 없을 경우
        if(isEmpty(svo.getUserId())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원ID는 필수 값입니다.");
        }
        // UserPassword가 없을 경우
        if(isEmpty(svo.getUserPassword())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원 비밀번호는 필수 값입니다.");
        }

        String url = gatewayUrl + "/giftishow/user/loginAuth";

        log.info("giftiShowLoginAuth url ::: {}", url);

        Sha512PasswordEncoder encoder = new Sha512PasswordEncoder();

        // 1. 패스워드 SHA256 암호화 (소문자로)
        String encPwd = encoder.encode256(svo.getUserPassword()).toLowerCase();

        svo.setUserPassword(encPwd);

        log.info("giftiShowLoginAuth body ::: {}", svo);

        try {
            // 2. 로그인 인증 호출
            rvo = (RestResponse<GiftiShowUserRVO>) restTemplate.postForObject(url, svo, RestResponse.class);

            if(rvo != null) {
                log.info("giftiShowLoginAuth responseCode ::: {}", rvo.getResultCode());
                log.info("giftiShowLoginAuth responseMessage ::: {}", rvo.getResultMessage());

//                if(res.getData() != null) {
//                    res = convert(res.getData(), GiftiShowUserRVO.class);
//                }
            }
        } catch (Exception e) {
            log.error("giftiShowLoginAuth Error ::: {}", e.getMessage());
        }

        return rvo;
    }

    /**
     * 로그인 실패 횟수 초기화 처리
     * @param svo
     * @return
     * @throws RestException
     */
    public RestResponse<Boolean> giftiShowLoginFailCntInit(GiftiShowUserLoginFailInitSVO svo) throws RestException {
        RestResponse<Boolean> rvo = null;

        // UserID가 없을 경우
        if(isEmpty(svo.getUserId())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원ID는 필수 값입니다.");
        }

        String url = gatewayUrl + "/giftishow/user/loginFailCntInit";

        log.info("giftiShowLoginFailCntInit url ::: {}", url);

        log.info("giftiShowLoginFailCntInit body ::: {}", svo);

        try {
            // 2. 로그인 실패 횟수 초기화 처리 호출
            rvo = restTemplate.postForObject(url, svo, RestResponse.class);

            if(rvo != null) {
                log.info("giftiShowLoginFailCntInit responseCode ::: {}", rvo.getResultCode());
                log.info("giftiShowLoginFailCntInit responseMessage ::: {}", rvo.getResultMessage());

                // 0000 : 정상처리
                if(rvo.getResultCode().equals("0000")) {
                    rvo.setData(Boolean.TRUE);
                } else {
                    rvo.setData(Boolean.FALSE);
                }
            }
        } catch (Exception e) {
            log.error("giftiShowLoginFailCntInit Error ::: {}", e.getMessage());
        }

        return rvo;
    }

    /**
     * 아이디 찾기
     * @param svo
     * @return
     * @throws RestException
     */
    public RestResponse<String> giftiShowFindId(GiftiShowUserFindIdSVO svo) throws RestException {
        RestResponse<String> rvo = null;

        // UserName이 없을 경우
        if(isEmpty(svo.getUserName())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원명은 필수 값입니다.");
        }
        // userMdn 없을 경우
        if(isEmpty(svo.getUserMdn())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "휴대전화번호는 필수 값입니다.");
        }

        String url = gatewayUrl + "/giftishow/user/idFind";

        log.info("GiftiShowUserFindIdSVO url ::: {}", url);

        log.info("GiftiShowUserFindIdSVO body ::: {}", svo.toString());

        try {
            // 2. 아이디 찾기 호출
            rvo = restTemplate.postForObject(url, svo, RestResponse.class);

            if(rvo != null) {
                log.info("GiftiShowUserFindIdSVO responseCode ::: {}", rvo.getResultCode());
                log.info("GiftiShowUserFindIdSVO responseMessage ::: {}", rvo.getResultMessage());
            }
        } catch (Exception e) {
            log.error("GiftiShowUserFindIdSVO Error ::: {}", e.getMessage());
        }

        return rvo;
    }

    /**
     * 비밀번호 재 설정
     * @param svo
     * @return
     * @throws RestException
     */
    public RestResponse<Boolean> giftiShowPwdChange(GiftiShowUserPasswordResetSVO svo) throws RestException {
        CustomerPwdErrSVO passwordInitSVO = new CustomerPwdErrSVO();
        RestResponse<Boolean> rvo = null;

        // UserID가 없을 경우
        if(isEmpty(svo.getUserId())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원ID는 필수 값입니다.");
        }
        // UserName이 없을 경우
        if(isEmpty(svo.getUserName())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원명은 필수 값입니다.");
        }
        if(SessionUtil.getCstNm() == null || !SessionUtil.getCstNm().equals(svo.getUserName())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원명이 일치하지 않습니다.");
        }
        // userMdn 없을 경우
        if(isEmpty(svo.getUserMdn())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "휴대전화번호는 필수 값입니다.");
        }
        if(SessionUtil.getCrtftelno() == null || !SessionUtil.getCrtftelno().equals(svo.getUserMdn())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "휴대전화번호가 일치하지 않습니다.");
        }
        // newUserPassword 없을 경우
        if(isEmpty(svo.getNewUserPassword())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "변경할 비밀번호는 필수 값입니다.");
        }

        if(isEmpty(SessionUtil.getGsCstId())) {
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원ID가 유효하지 않습니다.");
        }

        if(!svo.getUserId().equals(SessionUtil.getGsCstId())) {
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원ID가 일치하지 않습니다.");
        }

        String url = gatewayUrl + "/giftishow/user/pwdChange";

        log.info("giftiShowPwdChange url ::: {}", url);

        Sha512PasswordEncoder encoder = new Sha512PasswordEncoder();

        // 1. 패스워드 SHA256 암호화
        String encPwd = encoder.encode256(svo.getNewUserPassword()).toLowerCase();

        svo.setNewUserPassword(encPwd);

        log.info("giftiShowPwdChange body ::: {}", svo);


        try {
            // 2. 비밀번호 재 설정 호출
            rvo = restTemplate.postForObject(url, svo, RestResponse.class);

            if(rvo != null) {
                log.info("giftiShowPwdChange responseCode ::: {}", rvo.getResultCode());
                log.info("giftiShowPwdChange responseMessage ::: {}", rvo.getResultMessage());

                // 0000 : 정상처리
                if(rvo.getResultCode().equals("0000")) {
                    rvo.setData(true);

                    // 동일한 ID의 알파계정도 초기화
                    passwordInitSVO.setWebMmrId(svo.getUserId());
                    passwordInitSVO.setInitYn("Y");
                    CommonUtil.setSystemId(passwordInitSVO);
                    customerMapper.updateErrCnt(passwordInitSVO);
                } else {
                    rvo.setData(false);
                }
            }
        } catch (Exception e) {
            log.error("giftiShowPwdChange Error ::: {}", e.getMessage());
        }

        return rvo;
    }

    /**
     * 아이디 사용 가능 여부 조회
     * @param svo
     * @return
     * @throws RestException
     */
    public RestResponse<Boolean> giftiShowIdAvailableCheck(GiftiShowUserIdAvaliableSVO svo) throws RestException {
        RestResponse<Boolean> rvo = null;

        // UserID가 없을 경우
        if(isEmpty(svo.getUserId())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원ID는 필수 값입니다.");
        }

        String url = gatewayUrl + "/giftishow/user/idAvailableCheck";

        log.info("giftiShowIdAvaliableCheck url ::: {}", url);

        log.info("giftiShowIdAvaliableCheck body ::: {}", svo);

        try {
            // 2. 아이디 사용 가능 여부 조회 호출
            rvo = restTemplate.postForObject(url, svo, RestResponse.class);

            if(rvo != null) {
                log.info("giftiShowIdAvaliableCheck responseCode ::: {}", rvo.getResultCode());
                log.info("giftiShowIdAvaliableCheck responseMessage ::: {}", rvo.getResultMessage());

                // 0000 : 정상처리
                if(rvo.getResultCode().equals("0000")) {
                    rvo.setData(Boolean.TRUE);
                } else {
                    rvo.setData(Boolean.FALSE);
                }
            }
        } catch (Exception e) {
            log.error("giftiShowIdAvaliableCheck Error ::: {}", e.getMessage());
        }

        return rvo;
    }

    /**
     * 통합대상 회원 정보 목록 조회
     * @param svo
     * @return
     * @throws RestException
     */
    public RestResponse<GiftiShowUserRVO> giftiShowIntegratedInfoList(GiftiShowUserIntegrationTargetUserSVO svo) throws RestException {
        RestResponse<GiftiShowUserRVO> rvo = null;
        // CI가 없을 경우
        if(isEmpty(svo.getUserAuthCi())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원 CI는 필수 값입니다.");
        }
        // userMdn 없을 경우
        if(isEmpty(svo.getUserMdn())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "휴대전화번호는 필수 값입니다.");
        }

        String url = gatewayUrl + "/giftishow/user/integratedInfoList";

        log.info("[giftiShowIntegratedInfoList] url ::: {}", url);

        log.info("[giftiShowIntegratedInfoList] body ::: {}", svo);

        try {
            // 1. 통합대상 회원 정보 목록 조회 호출
            rvo = (RestResponse<GiftiShowUserRVO>) restTemplate.postForObject(url, svo, RestResponse.class);

            if(rvo != null) {
                log.info("[giftiShowIntegratedInfoList] responseCode ::: {}", rvo.getResultCode());
                log.info("[giftiShowIntegratedInfoList] responseMessage ::: {}", rvo.getResultMessage());
            }
        } catch (Exception e) {
            log.error("[giftiShowIntegratedInfoList] Error ::: {}", e.getMessage());
        }

        return rvo;
    }

    /**
     * 주소록 조회
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<GiftiShowAddressRVO> giftiShowAddrList(GiftiShowDefaultSVO svo) throws RestException {
        RestResponse<GiftiShowAddressRVO> rvo = null;
        
        // UserNo가 없을 경우
        if(isEmpty(svo.getUserNo())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원번호는 필수 값입니다.");
        }

        String url = gatewayUrl + "/giftishow/user/addrList";

        log.info("giftiShowAddrList url ::: {}", url);

        log.info("giftiShowAddrList body ::: {}", svo);

        try {
            // 1. 통합대상 회원 정보 목록 조회 호출
            rvo = (RestResponse<GiftiShowAddressRVO>) restTemplate.postForObject(url, svo, RestResponse.class);

            if(rvo != null) {
                log.info("giftiShowAddrList responseCode ::: {}", rvo.getResultCode());
                log.info("giftiShowAddrList responseMessage ::: {}", rvo.getResultMessage());
            }
        } catch (Exception e) {
            log.error("giftiShowAddrList Error ::: {}", e.getMessage());
        }

        return rvo;
    }

    /**
     * 1:1 문의 내역 조회
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<GiftiShowOnetoOneRVO> giftiShowOneToOneList(GiftiShowDefaultSVO svo) throws RestException {
        RestResponse<GiftiShowOnetoOneRVO> rvo = null;

        // UserNo가 없을 경우
        if(isEmpty(svo.getUserNo())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원번호는 필수 값입니다.");
        }

        String url = gatewayUrl + "/giftishow/user/oneToOneList";

        log.info("giftiShowOneToOneList url ::: {}", url);

        log.info("giftiShowOneToOneList body ::: {}", svo);

        try {
            // 1. 통합대상 회원 정보 목록 조회 호출
            rvo = (RestResponse<GiftiShowOnetoOneRVO>) restTemplate.postForObject(url, svo, RestResponse.class);

            if(rvo != null) {
                log.info("giftiShowOneToOneList responseCode ::: {}", rvo.getResultCode());
                log.info("giftiShowOneToOneList responseMessage ::: {}", rvo.getResultMessage());
            }
        } catch (Exception e) {
            log.error("giftiShowOneToOneList Error ::: {}", e.getMessage());
        }

        return rvo;
    }

    /**
     * 통합 고객정보 목록 연동
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<Void> giftiShowUserMappingInfo(GiftiShowUserMappingSVO svo) throws RestException {
        RestResponse<Void> rvo = null;

        // intgUserNo가 없을 경우
        if(isEmpty(svo.getIntgUserNo())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "대표회원번호는 필수 값입니다.");
        }

        // userAuthCi 없을 경우
        if(isEmpty(svo.getUserAuthCi())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "User CI는 필수 값입니다.");
        }

        // userName이 없을 경우
        if(isEmpty(svo.getUserName())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원명은 필수 값입니다.");
        }

        // userSex 없을 경우
        if(isEmpty(svo.getUserSex())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원성별은 필수 값입니다.");
        }

        // userBirthday 없을 경우
        if(isEmpty(svo.getUserBirthday())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원생년월일은 필수 값입니다.");
        }

        // userMdn 없을 경우
        if(isEmpty(svo.getUserMdn())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "휴대폰번호 필수 값입니다.");
        }

        // 회원 리스트가 없을 경우
        if(isEmpty(svo.getUserList()) || svo.getUserList().size() == 0){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원목록은 필수 값입니다.");
        }

        String url = gatewayUrl + "/giftishow/user/userMappingInfo";

        log.info("giftiShowUserMappingInfo url ::: {}", url);

        log.info("giftiShowUserMappingInfo body ::: {}", svo);

        try {
            // 1. 통합대상 회원 정보 목록 조회 호출
            rvo = (RestResponse<Void>) restTemplate.postForObject(url, svo, RestResponse.class);

            if(rvo != null) {
                log.info("giftiShowUserMappingInfo responseCode ::: {}", rvo.getResultCode());
                log.info("giftiShowUserMappingInfo responseMessage ::: {}", rvo.getResultMessage());
            }
        } catch (Exception e) {
            log.error("giftiShowUserMappingInfo Error ::: {}", e.getMessage());
        }

        return rvo;
    }

    /**
     * 통합 고객 탈퇴/탈퇴취소 연동
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<Void> giftiShowUserMappingStateChange(GiftiShowMappingStatusChangeSVO svo) throws RestException {
        RestResponse<Void> rvo = null;

        // intgUserNo가 없을 경우
        if(isEmpty(svo.getIntgUserNo())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "대표회원번호는 필수 값입니다.");
        }

        // userStatus가 없을 경우
        if(isEmpty(svo.getUserStatus())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원상태는 필수 값입니다.");
        }

        String url = gatewayUrl + "/giftishow/user/userMappingStateChange";

        log.info("giftiShowUserMappingStateChange url ::: {}", url);

        log.info("giftiShowUserMappingStateChange body ::: {}", svo);

        try {
            // 1. 통합대상 회원 정보 목록 조회 호출
            rvo = (RestResponse<Void>) restTemplate.postForObject(url, svo, RestResponse.class);

            if(rvo != null) {
                log.info("giftiShowUserMappingStateChange responseCode ::: {}", rvo.getResultCode());
                log.info("giftiShowUserMappingStateChange responseMessage ::: {}", rvo.getResultMessage());
            }
        } catch (Exception e) {
            log.error("giftiShowUserMappingStateChange Error ::: {}", e.getMessage());
        }

        return rvo;
    }

    /**
     * 기프티쇼 가입 가능 여부 조회
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<GiftiShowUserJoinOutRVO> giftiShowUserJoinOut(GiftiShowUserIntegrationTargetUserSVO svo) throws RestException {
        RestResponse<GiftiShowUserJoinOutRVO> rvo = null;
        // CI가 없을 경우
        if(isEmpty(svo.getUserAuthCi())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원 CI는 필수 값입니다.");
        }
        // userMdn 없을 경우
        if(isEmpty(svo.getUserMdn())){
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "휴대전화번호는 필수 값입니다.");
        }

        String url = gatewayUrl + "/giftishow/user/userJoinOut";

        log.info("giftiShowUserJoinOut url ::: {}", url);

        log.info("giftiShowUserJoinOut body ::: {}", svo);

        try {
            // 1. 기프티쇼 가입 가능 여부 조회 호출
            rvo = (RestResponse<GiftiShowUserJoinOutRVO>) restTemplate.postForObject(url, svo, RestResponse.class);

            if(rvo != null) {
                log.info("giftiShowUserJoinOut responseCode ::: {}", rvo.getResultCode());
                log.info("giftiShowUserJoinOut responseMessage ::: {}", rvo.getResultMessage());
            }
        } catch (Exception e) {
            log.error("giftiShowUserJoinOut Error ::: {}", e.getMessage());
        }

        return rvo;
    }

    /**
     * 회원 통합
     * > 신규 또는 미통합 회원을 통합회원으로 전환/흡수 한다.
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public RestResponse<String> memberIntegration(MemberIntegrationSVO svo) throws RestException {
        CustomerJoinSVO joinSvo = new CustomerJoinSVO();
        GiftiShowUserMappingSVO mpIfSvo = new GiftiShowUserMappingSVO();
        List<GiftiShowIntegrationUser> userList = new ArrayList<>();
        RestResponse<String> res = new RestResponse<>();
        res.setResultCode(HttpStatus.OK.toString());
        res.setResultMessage("회원 통합이 정상적으로 수행되었습니다.");
        res.setData("");

        Map<String, Object> ocmMap = new HashMap<>();
        Map<String, Object> bzetMap = new HashMap<>();
        List<GiftiShowUserRVO> gsList = new ArrayList<>();
        List<CustomerFindRVO> apList = new ArrayList<>();
        CustomerFindRVO newApRvo = new CustomerFindRVO();
        CustomerRVO apRvo = null;
        GiftiShowUserRVO gsRvo = null;
        String gsMergeDlgId = "";   // 기쇼 연동용 대표계정ID (신규로 대표계정이 생성될 경우, 기쇼UserNo가 주입됨)

        CustomerFindRVO apUser = null;

        // 시스템 정보 주입
        CommonUtil.setSystemId(svo);

        log.info("[memberIntegration] SVO ::: {}", svo);

        // 세션에 저장 한 CI 등록
        if(SessionUtil.getApCi() != null) {
            svo.setCi(SessionUtil.getApCi());
        } else {
            throw new RestUnwatchedException(NOTFOUND_CI);
        }

        log.info("[memberIntegration] CI ::: {}", svo.getCi());
        // 통합 대표회원 존재여부
        boolean dlgMergeMemberExist = false;
        // 기프티쇼 대표회원 존재여부
        boolean dlgGiftishowMemberExist = false;
        // 알파 대표회원 존재여부
        boolean dlgAlphaMemberExist = false;


        // 통합 유형이 없는 경우
        if(isEmpty(svo.getIntegrationType())) {
            log.error("[memberIntegration] 통합유형은 필수 값입니다. ::: {}", svo.toString());
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "통합유형은 필수 값입니다.");
        }

        try {
            // 알파 로그인 회원이 통합회원으로 선택되었는지 체크
            if(SessionUtil.getApUser() != null) {
                apRvo = objectMapper.readValue(SessionUtil.getApUser(), CustomerRVO.class);
                log.info("[memberIntegration][Check] apUser ::: {}", apRvo);

                apUser = new CustomerFindRVO();
                BeanUtils.copyProperties(apRvo, apUser);
                // 알파 로그인 회원 정보와 선택된 통합 대표회원ID가 같음
                if(apRvo.getCustId().equals(svo.getDlgCstId())) {
                    gsMergeDlgId = svo.getDlgCstId();
                    dlgAlphaMemberExist = true;
                }
            }

            // 기쇼 로그인 회원이 통합회원으로 선택되었는지 체크
            if(SessionUtil.getGftUser() != null) {
                gsRvo = objectMapper.readValue(SessionUtil.getGftUser(), GiftiShowUserRVO.class);
                log.info("[memberIntegration][Check] gftUser ::: {}", gsRvo);

                // 기쇼 4대정보 및 CI가 유효할 경우 기쇼정보 사용, 아니면 본인인증 정보 사용
                if(gsRvo.getUserAuthCiCheckYn() == null
                        || gsRvo.getUserAuthCiCheckYn().equals("N")
                        || isEmpty(gsRvo.getUserAuthCi())
                        || isEmpty(gsRvo.getUserName())
                        || isEmpty(gsRvo.getUserBirthday())
                        || isEmpty(gsRvo.getUserSex())
                        || isEmpty(gsRvo.getUserMdn())) {
                    // 본인인증에서 얻은 유저정보 사용
                    gsRvo.setUserName(SessionUtil.getCstNm());
                    if(!isEmpty(SessionUtil.getCrtftelno())) {
                        gsRvo.setUserMdn(SessionUtil.getCrtftelno());
                    } else if(!isEmpty(svo.getPhoneNo())) {
                        gsRvo.setUserMdn(svo.getPhoneNo());
                    } else {
                        log.error("[memberIntegration][Check] gftUser 휴대폰번호를 찾을 수 없습니다. ::: {}", gsRvo);
                        throw new RestException("휴대폰번호를 찾을 수 없습니다.");
                    }
                    gsRvo.setUserMdn(SessionUtil.getCrtftelno());
                    gsRvo.setUserBirthday(SessionUtil.getBirthdate());
                    gsRvo.setUserSex(SessionUtil.getGnrTpCd().equals("1") ? "M" : "F");
                    log.info("[memberIntegration][Check] gftUser update to selfAuthInfo ::: {}", gsRvo);
                }
                
                // 휴대전화번호 초기화 고객일 경우, 본인인증번호로 주입
                if(gsRvo.getUserMdn().equals("01000000000")) {
                    log.info("[memberIntegration][Check] gsRvo PhoneNo-01000000000 to crtfTelNo");
                    gsRvo.setUserMdn(SessionUtil.getCrtftelno());
                }

                gsList.add(gsRvo);

                // 기쇼 로그인 회원 정보와 선택된 통합 대표회원ID가 같음
                if(gsRvo.getUserNo().equals(svo.getDlgCstId())) {
                    gsMergeDlgId = gsRvo.getUserNo();
                    dlgGiftishowMemberExist = true;
                    svo.setCustNm(gsRvo.getUserName());
                    // 영문일 경우
                    if(gsRvo.getUserName().matches(".*[A-Za-z].*")) {
                        svo.setCustEngNm(gsRvo.getUserName());
                    }
                    svo.setPhoneNo(gsRvo.getUserMdn());
                    svo.setBirDate(gsRvo.getUserBirthday());
                    svo.setCi(gsRvo.getUserAuthCi());
                    if(gsRvo.getUserSex().equals("M")) {
                        svo.setGnrTpCd("1");
                    } else {
                        svo.setGnrTpCd("2");
                    }
                    svo.setEmail(gsRvo.getUserEmail());
                    svo.setLgnAlphaId(gsRvo.getUserId());
                    svo.setLgnAlphaPw(gsRvo.getUserPassword());
                }
            }
        } catch (Exception e) {
            log.error("[memberIntegration] 로그인 회원정보 맵핑에 실패했습니다. ::: {}", e.getMessage());
            throw new RestException("로그인 회원정보 맵핑에 실패했습니다.");
        }

        // 1. 통합 회원정보 조회
        CustomerFindSVO customerFindSvo = new CustomerFindSVO();
        customerFindSvo.setCi(svo.getCi());
        CustomerFindRVO mergeRvo = null;

        try {
            mergeRvo = customerService.findCustomerByCi(customerFindSvo);
        } catch (Exception e) {
            log.error("[memberIntegration] 통합계정 조회 중 오류가 발생했습니다 ::: {}",e.getMessage());
            throw new RestException("통합계정 조회 중 오류가 발생했습니다.");
        }

        // 통합유형이 흡수일 경우 통합ID 존재여부 재검증
        if(mergeRvo != null && !isEmpty(mergeRvo) && svo.getIntegrationType().equals(CONSUME)) {
            svo.setDlgCstId(mergeRvo.getCustId());
            dlgMergeMemberExist = true;
        }

        // 통합유형이 흡수가 아닌데, 통합회원이 존재하는 경우
        if(!svo.getIntegrationType().equals(CONSUME) && mergeRvo != null) {
            log.error("[memberIntegration] 기통합 정보가 존재합니다. ::: {}", mergeRvo);
            throw new RestException("9997", "기통합 정보가 존재합니다.");
        }

        // 2. 기프티쇼 회원정보 목록 조회
        GiftiShowUserIntegrationTargetUserSVO gsSvo = new GiftiShowUserIntegrationTargetUserSVO();
        gsSvo.setUserMdn(svo.getPhoneNo());
        gsSvo.setUserAuthCi(svo.getCi());

        RestResponse<GiftiShowUserRVO> gsRvoRes =  giftiShowIntegratedInfoList(gsSvo);

        if(gsRvoRes != null && gsRvoRes.getResultCode().equals("0000")) {
            List<GiftiShowUserRVO> gsResult = (List<GiftiShowUserRVO>) objectMapper.convertValue(gsRvoRes.getDataList(), List.class);
            if(gsResult != null) {
                // 흡수가 아닐 때만, 통합 리스트에 기쇼정보 추가 (흡수회원 기쇼정보는 위에서 저장했음)
                if(!svo.getIntegrationType().equals(CONSUME)) {
                    for (int i = 0; i < gsResult.size(); i++) {
                        GiftiShowUserRVO gs = objectMapper.convertValue(gsResult.get(i), GiftiShowUserRVO.class);
                        // 기쇼 4대정보 및 CI가 유효할 경우 기쇼정보 사용, 아니면 본인인증 정보 사용
                        log.info("[memberIntegration] gs ::: {}", gs);
                        if(gs.getUserAuthCiCheckYn() == null
                                || gs.getUserAuthCiCheckYn().equals("N")
                                || isEmpty(gs.getUserAuthCi())
                                || isEmpty(gs.getUserName())
                                || isEmpty(gs.getUserBirthday())
                                || isEmpty(gs.getUserSex())
                                || isEmpty(gs.getUserMdn())) {
                            // 본인인증에서 얻은 유저정보 사용
                            gs.setUserName(SessionUtil.getCstNm());
                            if(!isEmpty(SessionUtil.getCrtftelno())) {
                                gs.setUserMdn(SessionUtil.getCrtftelno());
                            } else if(!isEmpty(svo.getPhoneNo())) {
                                gs.setUserMdn(svo.getPhoneNo());
                            } else {
                                log.error("[memberIntegration] gs 휴대폰번호를 찾을 수 없습니다. ::: {}", gsRvo);
                                throw new RestException("휴대폰번호를 찾을 수 없습니다.");
                            }
                            gs.setUserBirthday(SessionUtil.getBirthdate());
                            gs.setUserSex(SessionUtil.getGnrTpCd().equals("1") ? "M" : "F");
                            log.info("[memberIntegration] gs update to selfAuthInfo ::: {}", gs);
                        }

                        // 휴대전화번호 초기화 고객일 경우, 본인인증번호로 주입
                        if(gs.getUserMdn().equals("01000000000")) {
                            log.info("[memberIntegration] gs PhoneNo-01000000000 to crtfTelNo");
                            gs.setUserMdn(SessionUtil.getCrtftelno());
                        }

                        // 통합유형이 기쇼일 경우 기쇼ID 존재여부 재검증
                        if(gs.getUserStatus().equals("1")) {
                            if(svo.getIntegrationType().equals(GIFTISHOW) && gs.getUserNo().equals(svo.getDlgCstId())) {
                                // 로그인 아이디로 기쇼가 쓰인게 아닐 경우 gsList에 추가
                                if(!dlgGiftishowMemberExist) {
                                    gsList.add(gs);
                                }
                                gsMergeDlgId = gs.getUserNo();
                                dlgGiftishowMemberExist = true;
                                svo.setCustNm(gs.getUserName());
                                // 영문일 경우
                                if(gs.getUserName().matches(".*[A-Za-z].*")) {
                                    svo.setCustEngNm(gs.getUserName());
                                }
                                svo.setPhoneNo(gs.getUserMdn());
                                svo.setBirDate(gs.getUserBirthday());
                                if(gs.getUserSex().equals("M")) {
                                    svo.setGnrTpCd("1");
                                } else {
                                    svo.setGnrTpCd("2");
                                }
                                svo.setEmail(gs.getUserEmail());
                                svo.setCi(gs.getUserAuthCi());
                                svo.setLgnAlphaId(gs.getUserId());
                                svo.setLgnAlphaPw(gs.getUserPassword());
                            } else {
                                // 로그인 기쇼 유저정보와 같은 정보가 있을 경우, 리스트에 없을경우만 추가
                                if(gsRvo != null) {
                                    if(!gs.getUserNo().equals(gsRvo.getUserNo())) {
                                        gsList.add(gs);
                                    }
                                } else {
                                    gsList.add(gs);
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. 비통합 알파 회원 조회
        svo.setUmmrYn(YN_N);
        svo.setNoIdCheck(YN_Y);
        List<CustomerFindRVO> apRvoList = Optional.ofNullable(customerService.findCustomerIdForWithdrawal(svo)).orElse(new ArrayList<>());
        // 흡수가 아닐 때만, 조회 된 미통합 알파정보 통합대상에 추가
        if(!svo.getIntegrationType().equals(CONSUME)) {
            if(!apRvoList.isEmpty()) {
                apRvoList = apRvoList.stream().filter(obj -> !obj.getUmmrYn().equals("Y") && !obj.getWtwYn().equals("Y")).collect(Collectors.toList());
            }
        } else {
            apRvoList.clear();
        }
        // 로그인 알파 계정 정보가 있을 경우
        if(apUser != null) {
            CustomerFindRVO finalApUser = apUser;
            // 미통합회원 목록에 알파 로그인수단이 없을 경우
            if((apRvoList.isEmpty()) || apRvoList.stream().noneMatch(obj -> obj.getCustId().equals(finalApUser.getCustId()))) {
                apList.add(apUser);
                // 흡수통합이고 대표계정과 흡수계정이 다를 경우, 통합대상에 User 추가
                if(svo.getDlgCstId() == null || !svo.getDlgCstId().equals(apUser.getCustId()) && svo.getIntegrationType().equals(CONSUME)) {
                    apRvoList.add(apUser);
                }
            }
            // 로그인 알파 계정이 흡수 계정일 경우 흡수 목록에 추가
            else if(svo.getDlgCstId() == null || !svo.getDlgCstId().equals(apUser.getCustId())) {
                apList.add(apUser);
                boolean exist = apRvoList.stream().anyMatch(user -> user.getCustId().equals(finalApUser.getCustId()));
                if(!exist) {
                    apRvoList.add(apUser);
                }
            }
        }

        if(svo.getIntegrationType().equals(ALPHA)) {
            for (int i = 0; i < apRvoList.size(); i++) {
                apList.add(apRvoList.get(i));
                // 통합유형이 알파일 경우 알파ID 존재여부 재검증
                if(apRvoList.get(i).getCustId().equals(svo.getDlgCstId())) {
                    gsMergeDlgId = svo.getDlgCstId();
                    dlgAlphaMemberExist = true;
                    apRvoList.remove(i);
                    break;
                }
            }
        }

        log.info("[memberIntegration] integrationType ::: {}", svo.getIntegrationType());
        log.info("[memberIntegration] dlgMergeMemberExist ::: {}", dlgMergeMemberExist);
        log.info("[memberIntegration] dlgGiftishowMemberExist ::: {}", dlgGiftishowMemberExist);
        log.info("[memberIntegration] dlgAlphaMemberExist ::: {}", dlgAlphaMemberExist);

        switch(svo.getIntegrationType()) {
            case NEW:  // 신규생성
                log.info("[memberIntegration][NEW] 신규 통합 시작");
                // 아이디 중복 검사
                List<CustomerRVO> idDup = customerService.searchCustomerList(svo.getLgnAlphaId());
                GiftiShowUserIdAvaliableSVO dupCheckSvo = new GiftiShowUserIdAvaliableSVO();
                dupCheckSvo.setUserId(svo.getLgnAlphaId());
                Boolean dupCheckRvo = giftiShowIdAvailableCheck(dupCheckSvo).getData();
                log.info("[memberIntegration][NEW] 신규통합 > 아이디 중복검사 TRUE/FALSE ::: {}", idDup.isEmpty());

                if(!idDup.isEmpty() || !dupCheckRvo) {
                    throw new RestException(HttpStatus.BAD_REQUEST.toString(),"중복 ID가 사용되었습니다.");
                }

                joinSvo.setCustNm(svo.getCustNm());
                joinSvo.setCustEngNm(svo.getCustEngNm());
                joinSvo.setGnrTpCd(svo.getGnrTpCd());
                joinSvo.setBirDate(svo.getBirDate());
                joinSvo.setPhoneNo(svo.getPhoneNo());
                joinSvo.setCi(svo.getCi());
                joinSvo.setWebMmrId(svo.getLgnAlphaId());
                joinSvo.setPassword(svo.getLgnAlphaPw());
                joinSvo.setRmdPrdRcvYn("N");
                joinSvo.setLofoTpCd(svo.getLofoTpCd());
                joinSvo.setJoinType(NEW);
                joinSvo.setServiceChannel(svo.getServiceChannel());
                joinSvo.setAppKind(svo.getAppKind());
                joinSvo.setDeviceType(svo.getDeviceType());
                CommonUtil.setSystemId(joinSvo);

                // 신규 알파 회원 계정 생성
                customerService.joinCustomer(joinSvo);
                log.info("[memberIntegration][NEW] 신규통합 > 신규 회원 생성 ::: {}", joinSvo.getCustId());
                svo.setDlgCstId(joinSvo.getCustId());

                // 신규 계정 생성 후, 기프티쇼 연동을 위해 AP List에 생성 계정정보 추가
                newApRvo.setCustId(joinSvo.getCustId());
                apList.add(newApRvo);

                mergeProcess(svo, apRvoList);

                // -------------------------------------------
                // 기쇼회원통합 이력저장
                // -------------------------------------------
                ocmMap.put("DLG_CST_ID", svo.getDlgCstId());
                ocmMap.put("INSTPR_ID", svo.getInstprId());
                ocmMap.put("MDFPR_ID", svo.getMdfprId());

                for (GiftiShowUserRVO gs : gsList) {
                    ocmMap.put("GFTS_CST_ID", gs.getUserNo());
                    memberIntegrationMapper.insertOrdCstGftsIntgH(ocmMap);
                    log.info("[memberIntegration][NEW] 신규통합 > 기쇼회원통합 이력 저장 GFTS_CST_ID ::: {}", gs.getUserNo());
                }

                integrationBzetGdTpCdUpdate(ocmMap,bzetMap,svo);

                mpIfSvo.setIntgUserNo(joinSvo.getCustId());
                log.info("[memberIntegration][NEW] 신규 통합 종료");
                break;
            case ALPHA:  // 알파로 통합
                if(svo.getDlgCstId() != null && svo.getDlgType().equals(ALPHA)) {
                    if(dlgAlphaMemberExist) {
                        log.info("[memberIntegration][ALPHA] 통합 시작");
                        log.info("[memberIntegration][ALPHA] 알파통합 > 통합로직 시작");
                        mergeProcess(svo, apRvoList);
                        log.info("[memberIntegration][ALPHA] 알파통합 > 통합로직 종료");

                        HashMap<String, Object> updateSvo = new HashMap<>();
                        updateSvo.put("CST_ID", svo.getDlgCstId());
                        updateSvo.put("CST_NM", svo.getCustNm());
                        updateSvo.put("CST_ENGL_NM", svo.getCustEngNm());
                        updateSvo.put("DTBR", svo.getBirDate());
                        updateSvo.put("GNR_TP_CD", svo.getGnrTpCd());
                        updateSvo.put("CNG_MBL_TELNO", svo.getPhoneNo());
                        updateSvo.put("CI", svo.getCi());
                        updateSvo.put("MDFPR_ID", svo.getMdfprId());
                        updateSvo.put("INSTPR_ID", svo.getInstprId());

                        // 대표회원 고객 마스터 정보 업데이트
                        memberIntegrationMapper.updateOrdCstMPslInfo(updateSvo);
                        log.info("[memberIntegration][ALPHA] 알파통합 > 대표회원 고객 마스터 정보 업데이트");

                        // 대표회원 기본 배송지정보 정보 업데이트
                        memberIntegrationMapper.updateOrdCstDlvAddrDPslInfo(updateSvo);
                        log.info("[memberIntegration][ALPHA] 알파통합 > 대표회원 기본 배송지정보 정보 업데이트");

                        // 대표회원 인증 정보 업데이트
                        memberIntegrationMapper.updateIpinCiNo(updateSvo);
                        log.info("[memberIntegration][ALPHA] 알파통합 > 대표회원 인증 정보 업데이트");

                        // -------------------------------------------
                        // 기쇼회원통합 이력저장
                        // -------------------------------------------
                        ocmMap.put("DLG_CST_ID", svo.getDlgCstId());
                        ocmMap.put("INSTPR_ID", svo.getInstprId());
                        ocmMap.put("MDFPR_ID", svo.getMdfprId());

                        for (GiftiShowUserRVO gs : gsList) {
                            ocmMap.put("GFTS_CST_ID", gs.getUserNo());
                            memberIntegrationMapper.insertOrdCstGftsIntgH(ocmMap);
                            log.info("[memberIntegration][ALPHA] 알파통합 > 기쇼회원통합 이력 저장 GFTS_CST_ID ::: {}", gs.getUserNo());
                        }

                        integrationBzetGdTpCdUpdate(ocmMap,bzetMap,svo);

                        mpIfSvo.setIntgUserNo(svo.getDlgCstId());

                        log.info("[memberIntegration][ALPHA] 통합 종료");
                    } else {
                        log.error("[memberIntegration][ALPHA] 통합 대상이 존재하지 않습니다. ::: {}", mergeRvo.toString());
                        throw new RestException("9996", "통합 대상이 존재하지 않습니다.");
                    }
                } else {
                    log.error("[memberIntegration][ALPHA] KT알파 대표회원ID가 존재하지 않습니다. ::: {}", mergeRvo.toString());
                    throw new RestException(HttpStatus.BAD_REQUEST.toString(), "KT알파 대표회원ID가 존재하지 않습니다.");
                }
                break;
            case GIFTISHOW :  // 기쇼로 통합
                if(svo.getDlgCstId() != null && svo.getDlgType().equals(GIFTISHOW)) {
                    if(dlgGiftishowMemberExist) {
                        log.info("[memberIntegration][GIFTISHOW] 통합 시작");
                        HashMap<String, Object> updateSvo = new HashMap<>();
                        updateSvo.put("WEB_MMR_ID", svo.getLgnAlphaId());
                        updateSvo.put("MDFPR_ID", svo.getMdfprId());
                        // 알파의 중복 계정이 있다면 WEB_MMR_ID를 비식별 처리한다. (본인것이 아닌 중복ID가 있을 경우 기쇼로 통합 불가)
                        memberIntegrationMapper.updateDupId(updateSvo);
                        log.info("[memberIntegration][GIFTISHOW] 기쇼통합 > 중복 WEB_ID 비식별처리 WEB_MMR_ID ::: {}", svo.getLgnAlphaId());
                        joinSvo.setCustNm(svo.getCustNm());
                        joinSvo.setCustEngNm(svo.getCustEngNm());
                        joinSvo.setGnrTpCd(svo.getGnrTpCd());
                        joinSvo.setBirDate(svo.getBirDate());
                        joinSvo.setPhoneNo(svo.getPhoneNo());
                        joinSvo.setCi(svo.getCi());
                        joinSvo.setWebMmrId(svo.getLgnAlphaId());
                        joinSvo.setPassword(svo.getLgnAlphaPw());
                        joinSvo.setRmdPrdRcvYn("N");
                        joinSvo.setLofoTpCd(svo.getLofoTpCd());
                        joinSvo.setCustEmail(svo.getEmail());
                        joinSvo.setJoinType(GIFTISHOW);
                        CommonUtil.setSystemId(joinSvo);

                        // 신규 기쇼 회원 계정 생성
                        log.info("[memberIntegration][GIFTISHOW] 기쇼통합 > 대표회원 ::: {}", svo.getDlgCstId());
                        customerService.joinCustomer(joinSvo);
                        log.info("[memberIntegration][GIFTISHOW] 기쇼통합 > 신규 회원 생성 ::: {}", joinSvo.getCustId());

                        // 신규 계정 생성 후 대표고객ID를 주입한다.
                        svo.setDlgCstId(joinSvo.getCustId());

                        // 신규 계정 생성 후, 기프티쇼 연동을 위해 AP List에 생성 계정정보 추가
                        newApRvo.setCustId(joinSvo.getCustId());
                        apList.add(newApRvo);

                        log.info("[memberIntegration][GIFTISHOW] 기쇼통합 > 통합로직 시작");
                        mergeProcess(svo, apRvoList);
                        log.info("[memberIntegration][GIFTISHOW] 기쇼통합 > 통합로직 종료");

                        // -------------------------------------------
                        // 기쇼회원통합 이력저장
                        // -------------------------------------------
                        ocmMap.put("DLG_CST_ID", svo.getDlgCstId());
                        ocmMap.put("INSTPR_ID", svo.getInstprId());
                        ocmMap.put("MDFPR_ID", svo.getMdfprId());

                        for (GiftiShowUserRVO gs : gsList) {
                            ocmMap.put("GFTS_CST_ID", gs.getUserNo());
                            memberIntegrationMapper.insertOrdCstGftsIntgH(ocmMap);
                            log.info("[memberIntegration][GIFTISHOW] 기쇼통합 > 기쇼회원통합 이력 저장 GFTS_CST_ID ::: {}", gs.getUserNo());
                        }

                        integrationBzetGdTpCdUpdate(ocmMap,bzetMap,svo);

                        // 기쇼 제공용 통합 대표회원ID 저장
                        mpIfSvo.setIntgUserNo(joinSvo.getCustId());

                        log.info("[memberIntegration][GIFTISHOW] 통합 종료");
                    } else {
                        log.error("[memberIntegration][GIFTISHOW] 통합 대상이 존재하지 않습니다. ::: {}", mergeRvo.toString());
                        throw new RestException("9996", "통합 대상이 존재하지 않습니다.");
                    }
                } else {
                    log.error("[memberIntegration][GIFTISHOW] 기프티쇼 대표회원ID가 존재하지 않습니다. ::: {}", mergeRvo.toString());
                    throw new RestException(HttpStatus.BAD_REQUEST.toString(), "기프티쇼 대표회원ID가 존재하지 않습니다.");
                }
                break;
            case CONSUME :  // 통합계정에 흡수
                log.info("[memberIntegration][CONSUME] 통합 시작");
                mergeProcess(svo, apRvoList);
                log.info("[memberIntegration][CONSUME] 통합 종료");

                HashMap<String, Object> updateSvo = new HashMap<>();
                updateSvo.put("CST_ID", svo.getDlgCstId());
                updateSvo.put("CST_NM", svo.getCustNm());
                updateSvo.put("CST_ENGL_NM", svo.getCustEngNm());
                updateSvo.put("DTBR", svo.getBirDate());
                updateSvo.put("GNR_TP_CD", svo.getGnrTpCd());
                updateSvo.put("CNG_MBL_TELNO", svo.getPhoneNo());
                updateSvo.put("CI", svo.getCi());
                updateSvo.put("MDFPR_ID", svo.getMdfprId());
                updateSvo.put("INSTPR_ID", svo.getInstprId());

                // 대표회원 고객 마스터 정보 업데이트
                memberIntegrationMapper.updateOrdCstMPslInfo(updateSvo);
                log.info("[memberIntegration][CONSUME] 알파통합 > 대표회원 고객 마스터 정보 업데이트");

                // 대표회원 기본 배송지정보 정보 업데이트
                memberIntegrationMapper.updateOrdCstDlvAddrDPslInfo(updateSvo);
                log.info("[memberIntegration][CONSUME] 알파통합 > 대표회원 기본 배송지정보 정보 업데이트");

                // 대표회원 인증 정보 업데이트
                memberIntegrationMapper.updateIpinCiNo(updateSvo);
                log.info("[memberIntegration][CONSUME] 알파통합 > 대표회원 인증 정보 업데이트");

                for (GiftiShowUserRVO gs : gsList) {
                    boolean gsExists = memberIntegrationMapper.selectIntegratedMemberCnt(gs.getUserNo()) > 0;

                    if(gsExists) {
                        log.error("[memberIntegration][CONSUME] 이미 통합 된 회원을 흡수할 수 없습니다. ::: {}", gs.getUserNo());
                        throw new RestException(HttpStatus.BAD_REQUEST.toString(), "이미 통합 된 회원을 흡수할 수 없습니다.");
                    }

                    ocmMap.put("GFTS_CST_ID", gs.getUserNo());
                    ocmMap.put("DLG_CST_ID", svo.getDlgCstId());
                    ocmMap.put("INSTPR_ID", svo.getInstprId());
                    ocmMap.put("MDFPR_ID", svo.getMdfprId());
                    memberIntegrationMapper.insertOrdCstGftsIntgH(ocmMap);
                    log.info("[memberIntegration][CONSUME] 알파통합 > 기쇼회원통합 이력 저장 GFTS_CST_ID ::: {}", gs.getUserNo());
                }
                break;
            default:   // 존재하지 않는 유형
                log.error("[memberIntegration][UNKNOWN] 유효하지 않은 통합 유형입니다. ::: {}", svo.getIntegrationType());
                throw new RestException(HttpStatus.BAD_REQUEST.toString(), "유효하지 않은 통합 유형입니다.");
        }

        // 응답 데이터에 통합대표회원번호 전달
        res.setData(svo.getDlgCstId());

        // 통합회원의 CST_ID 저장 ( SNS 병합 시 사용 )
        SessionUtil.setDlgCstId(svo.getDlgCstId());
        SessionUtil.setCstId(svo.getDlgCstId());

            // 기쇼 회원정보가 있을 경우, 주소록, 환불계좌, 1:1 문의 이관 후 통합연동 진행
            try {
                for (GiftiShowUserRVO gs : gsList) {
                    try {
                        // 주소록 이관
                        GiftiShowDefaultSVO addrSvo = new GiftiShowDefaultSVO();
                        addrSvo.setUserNo(gs.getUserNo());
                        // 주소록 정보 조회
                        RestResponse<GiftiShowAddressRVO> addr = giftiShowAddrList(addrSvo);

                        // 주소록 정보가 있을 경우
                        if(addr.getResultCode().equals("0000")) {
                            List<HashMap<String, String>> addrList = (List<HashMap<String, String>>) objectMapper.convertValue(addr.getDataList(), List.class);
                            List<MobilePhoneAddressSVO> addrDtlList = new ArrayList<>();
                            Map<String, String> grpMap = addrList.stream()
                                    .filter(map -> map.get("grpNo") != null) // null만 걸러냄
                                    .map(map -> {
                                        String key = map.get("grpNo");
                                        String value = map.get("grpName") != null ? map.get("grpName") : "";
                                        if (key.isEmpty()) {
                                            value = "0"; // key가 "" 또는 공백이면 value를 "0"으로 설정
                                        }
                                        Map<String, String> newMap = new HashMap<>();
                                        newMap.put("key", key);
                                        newMap.put("value", value);
                                        return newMap;
                                    })
                                    .collect(Collectors.toMap(
                                            m -> m.get("key"),
                                            m -> m.get("value"),
                                            (existing, replacement) -> existing
                                    ));
                            Map<String, Integer> grpMapping = new HashMap<>();   // 기쇼 그룹번호, 알파 그룹번호 맵핑
                            // 그룹 정보 순회하면서 등록
                            for (Map.Entry<String, String> entry : grpMap.entrySet()) {
                                String key = entry.getKey();
                                String value = entry.getValue();

                                if(!key.isEmpty()) {
                                    MobilePhoneAddressSVO grpSvo = new MobilePhoneAddressSVO();
                                    grpSvo.setCstId(svo.getDlgCstId());
                                    grpSvo.setAddrbkGrpNm(value);
                                    CommonUtil.setSystemId(grpSvo);
                                    try{
                                        // 주소록 그룹 등록
                                        memberIntegrationMapper.insertCustomerAddressBookGroup(grpSvo);
                                    } catch (Exception e) {
                                        throw new RestException(e.getMessage());
                                    }
                                    // 맵핑정보 저장 (기쇼 그룹번호 KEY, 알파 그룹번호 VALUE)
                                    grpMapping.put(key, grpSvo.getAddrbkGrpSeq());
                                } else {
                                    // 맵핑정보 저장 (기쇼 그룹번호 KEY, 알파 그룹번호 VALUE)
                                    grpMapping.put(key, Integer.valueOf(value));
                                }
                            }
                            for (HashMap<String, String> map : addrList) {
                                GiftiShowAddressRVO addrRvo = objectMapper.convertValue(map, GiftiShowAddressRVO.class);
                                MobilePhoneAddressSVO addrDtlSvo = new MobilePhoneAddressSVO();
                                addrDtlSvo.setCstId(svo.getDlgCstId());
                                addrDtlSvo.setAddrbkGrpSeq(grpMapping.get(addrRvo.getGrpNo()));
                                addrDtlSvo.setAddrbkDtlNm(addrRvo.getAddrName());
                                addrDtlSvo.setMblTelno(addrRvo.getAddrPhone());
                                CommonUtil.setSystemId(addrDtlSvo);
                                addrDtlList.add(addrDtlSvo);
                            }
                            // 주소록 상세 등록
                            memberIntegrationMapper.insertCustomerAddressBookDetail(svo.getDlgCstId(),addrDtlList);
                        }
                    } catch(Exception e) {
                        log.error("[memberIntegration] 통합 전환 > 기프티쇼 주소록 정보 이관 중 오류가 발생했습니다 ::: {}", e.getMessage());
                        throw new RestException("주소록 정보 이관 중 오류가 발생했습니다.");
                    }

                    // 1:1 문의 이관
                    try {
                        GiftiShowDefaultSVO oneToOneSvo = new GiftiShowDefaultSVO();
                        oneToOneSvo.setUserNo(gs.getUserNo());
                        RestResponse<GiftiShowOnetoOneRVO> oneToOnes = giftiShowOneToOneList(oneToOneSvo);

                        // 1:1 문의 정보가 있을 경우
                        if(oneToOnes.getResultCode().equals("0000")) {
                            DateTimeFormatter regDtmFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
                            LocalDateTime regDtm;
                            List<PersonalInquirySaveSVO> personalInquirySaveSVOList = new ArrayList<>();    // DB 저장용 리스트
                            List<HashMap<String, String>> oneToOneList = (List<HashMap<String, String>>) objectMapper.convertValue(oneToOnes.getDataList(), List.class);

                            Set<String> validTypes = new HashSet<>(Arrays.asList(USE, PAY, DST));

                            List<HashMap<String, String>> filteredOnetoOne = oneToOneList.stream()
                                    .filter(map -> validTypes.contains(map.get("reqType")))
                                    .collect(Collectors.toList());

                            for(HashMap<String, String> map : filteredOnetoOne) {
                                PersonalInquirySaveSVO personalInquirySaveSVO = new PersonalInquirySaveSVO();
                                String srId = memberIntegrationMapper.getSrIdSequenceNo();
                                personalInquirySaveSVO.setSrId(srId);
                                personalInquirySaveSVO.setDelYn(YN_N);   // 삭제여부
                                personalInquirySaveSVO.setDpYn(YN_Y);    // 전시여부
                                personalInquirySaveSVO.setCstId(svo.getDlgCstId());
                                personalInquirySaveSVO.setLdinTpCd("1");    // 인입구분코드 1: ON , 2: OUT, 3: 기타
                                personalInquirySaveSVO.setSrLclsId(LCLS);   // 대분류
                                personalInquirySaveSVO.setSrMclsId(MCLS);   // 중분류

                                if(!map.get("phoneNo").isEmpty()) {
                                    // 문의자 휴대전화번호
                                    personalInquirySaveSVO.setCstTelno(map.get("phoneNo"));

                                    String digits = map.get("phoneNo").replaceAll("\\D", "");

                                    String first = "";
                                    String middle = "";
                                    String last = "";

                                    if (digits.length() == 11) {
                                        first = digits.substring(0, 3);
                                        middle = digits.substring(3, 7);
                                        last = digits.substring(7);
                                    } else if (digits.length() == 10) {
                                        first = digits.substring(0, 3);
                                        middle = digits.substring(3, 6);
                                        last = digits.substring(6);
                                    } else {
                                        throw new RestException("올바르지 않은 휴대폰 번호 형식입니다.");
                                    }

                                    // 나눠서 저장
                                    personalInquirySaveSVO.setCstArTelno(first);
                                    personalInquirySaveSVO.setCstTelofTelno(middle);
                                    personalInquirySaveSVO.setCstEchTelno(last);

                                    // 문의자 SMS 수신여부
                                    personalInquirySaveSVO.setSmsReqsYn("Y");
                                } else {
                                    personalInquirySaveSVO.setSmsReqsYn("N");
                                }

                                if(!map.get("email").isEmpty()) {
                                    // 문의자 이메일
                                    personalInquirySaveSVO.setEmailAddr(map.get("email"));
                                    // 문의자 Email 수신여부
                                    personalInquirySaveSVO.setEmailReqsYn("Y");
                                } else {
                                    personalInquirySaveSVO.setEmailReqsYn("N");
                                }

                                // 소분류 주입
                                if(map.get("reqType").equals(USE)) personalInquirySaveSVO.setSrSclsId(A_USE);   // 사용
                                if(map.get("reqType").equals(PAY)) personalInquirySaveSVO.setSrSclsId(A_PAY);   // 결제
                                if(map.get("reqType").equals(DST)) personalInquirySaveSVO.setSrSclsId(A_DST);   // 발송

                                if(map.get("statusDesc").equals("처리")) {
                                    personalInquirySaveSVO.setSrPgsStsCd(CMP);
                                } else {
                                    personalInquirySaveSVO.setSrPgsStsCd(ACP);
                                }

                                // 미처리인데, 응답자가 있을 경우 접수로 변경
                                if(personalInquirySaveSVO.getSrPgsStsCd().equals(ACP) && !map.get("replyContentInputId").isEmpty()) {
                                    personalInquirySaveSVO.setSrPgsStsCd(PGS);
                                }

                                CommonUtil.setSystemId(personalInquirySaveSVO);

                                memberIntegrationMapper.insertPersonalInquiryMaster(personalInquirySaveSVO);

                                personalInquirySaveSVO.setSrHngStsCd(HNG_ACP);
                                personalInquirySaveSVO.setSrHngSeq(QUESTION);
                                personalInquirySaveSVO.setSrHngSttCnn(byteCut(map.get("content"),4000));
                                personalInquirySaveSVO.setSrHngTpcNm(map.get("title"));

                                regDtm = LocalDateTime.parse(map.get("regDate") + map.get("regTime"), regDtmFormatter);
                                personalInquirySaveSVO.setSrHngDtm(regDtm);

                                memberIntegrationMapper.insertPersonalInquiryDetail(personalInquirySaveSVO);

                                // 답변이 있을 경우, 답변도 등록
                                if(!map.get("replyContentInputId").isEmpty()) {
                                    // 완료 상태 주입
                                    if(personalInquirySaveSVO.getSrPgsStsCd().equals(CMP)) {
                                        personalInquirySaveSVO.setSrHngStsCd(HNG_CMP);
                                    } else {
                                        // 완료 상태가 아니면 처리로 주입
                                        personalInquirySaveSVO.setSrHngStsCd(HNG_HNG);
                                    }
                                    personalInquirySaveSVO.setSrHngSeq(ANSWER);
                                    personalInquirySaveSVO.setSrHngSttCnn(map.get("replyContent"));

                                    if(!map.get("replyContentDate").isEmpty() && !map.get("replyContentTime").isEmpty()) {
                                        regDtm = LocalDateTime.parse(map.get("regDate") + map.get("regTime"), regDtmFormatter);
                                    } else {
                                        regDtm = LocalDateTime.now();
                                    }
                                    personalInquirySaveSVO.setSrHngDtm(regDtm);

                                    memberIntegrationMapper.insertPersonalInquiryDetail(personalInquirySaveSVO);
                                }
                            }
                        }
                    } catch(Exception e) {
                        log.error("[memberIntegration] 통합 전환 > 기프티쇼 1:1 문의 정보 이관 중 오류가 발생했습니다 ::: {}", e.getMessage());
                        throw new RestException("1:1 문의 정보 이관 중 오류가 발생했습니다.");
                    }

                    try {
                        // 환불계좌 정보가 있을 경우
                        if(!gs.getUserBankId().isEmpty()) {
                            // 현재 조회중인 회원이, 대표회원(기쇼)인 경우
                            String bscAcnYn = "";
                            if(gs.getUserNo().equals(gsMergeDlgId)) {
                                bscAcnYn = "Y";
                            } else {
                                bscAcnYn = "N";
                            }

                            RefundAccountSaveSVO refundAccountSaveSVO = new RefundAccountSaveSVO();
                            refundAccountSaveSVO.setCstId(svo.getDlgCstId());
                            refundAccountSaveSVO.setAcnNo(aes256Cipher.encrypt(gs.getUserAccountNum())); /*환불계좌 암호화처리*/
                            refundAccountSaveSVO.setBnId("0" + gs.getUserBankId()); // 기쇼에서는 2자리 BK_ID 반환하므로 보정
                            refundAccountSaveSVO.setAcchNm(gs.getUserAccountName());
                            refundAccountSaveSVO.setBscAcnYn(bscAcnYn);
                            refundAccountSaveSVO.setSelfAcnYn("N");
                            refundAccountSaveSVO.setUseYn("Y");	//사용여부
                            CommonUtil.setSystemId(refundAccountSaveSVO);

                            memberIntegrationMapper.insertRefundAccount(refundAccountSaveSVO);
                        }
                    } catch(Exception e) {
                        log.error("[memberIntegration] 통합 전환 > 환불계좌 이관 중 오류가 발생했습니다 ::: {}", e.getMessage());
                        throw new RestException("환불계좌 이관 중 오류가 발생했습니다.");
                    }
                }
            } catch (Exception e) {
                log.error("[memberIntegration] 통합 전환 중 오류가 발생했습니다 ::: {}", e.getMessage());
                throw new RestException("통합 전환 중 오류가 발생했습니다.");
            }

            try {
                String rmdPrdRcvYn = "";    // 맞춤형 상품 혜택 수신여부
                String nghtSmsRcvYn = "N";  // 야간광고 수신여부
                
                // 맞춤형 상품/혜택 동의 여부 체크
                if(gsList != null && !gsList.isEmpty()) {
                    rmdPrdRcvYn = "N";
                }

                // 광고성 SMS / 이메일 수신 동의 여부 체크
                boolean gsSmsRcvYn = true;
                boolean gsEmailRcvYn = true;
                if(gsList != null && !gsList.isEmpty()) {
                    gsSmsRcvYn = gsList.stream()
                            .allMatch(item -> "Y".equals(item.getUserSmsYn()));
                    gsEmailRcvYn = gsList.stream()
                            .allMatch(item -> "Y".equals(item.getUserEmailYn()));
                }

                /**
                 * 기쇼 통합 정보가 있을 경우, 약관 정보 업데이트
                 * - 새통합 아이디 선택 시, 기쇼의 SMS/이메일 동의여부가 N이면 업데이트
                 * - 알파로 통합 선택 시, 기쇼의 SMS/이메일 동의여부가 N이면 업데이트
                 * - 흡수 통합 시, 약관 정보는 통합하지 않음
                 *
                 * - 맞춤형 상품/혜택 동의
                 *    → 기프티쇼 통합 대상 계정 있는 경우 "N" 으로 등록
                 *    → 기프티쇼 통합 대상 계정 없는 경우 대표 계정의 동의여부 정보로 등록
                 *
                 * - 광고성 SMS/이메일 수신 동의
                 *    → 타 도메인 통합 계정이 없는 경우 대표 계정의 동의여부 정보로 등록
                 *    → 타 도메인 통합 계정의 동의여부 모두 "Y" 인 경우 대표 계정의 동의여부 정보로 등록
                 *    → 타 도메인 통합 계정의 동의여부 "N" 이 하나라도 있는 경우 "N" 으로 등록
                 *
                 * - 야간 광고성 SMS/이메일 수신 동의
                 *    → 기프티쇼 통합 대상 계정 있는 경우 "N" 으로 등록
                 *    → 기프티쇼 통합 대상 계정 없는 경우 대표 계정의 동의여부 정보로 등록
                 */
                if(!rmdPrdRcvYn.isEmpty()) {
                    CustomerInfoUpdateSVO cstInfoUpdateSVO = new CustomerInfoUpdateSVO();
                    cstInfoUpdateSVO.setCstId(svo.getDlgCstId());
                    cstInfoUpdateSVO.setRmdPrdRcvYn(rmdPrdRcvYn);           // 맞춤형 상품 혜택 수신여부
                    if(!gsSmsRcvYn) cstInfoUpdateSVO.setSmsYn(YN_N);        // 광고성 SMS 수신여부
                    if(!gsEmailRcvYn) cstInfoUpdateSVO.setEmailYn(YN_N);    // 광고성 Email 수신여부
                    cstInfoUpdateSVO.setNghtSmsRcvYn(nghtSmsRcvYn);         // 야간광고 수신여부
                    CommonUtil.setSystemId(cstInfoUpdateSVO);
                    memberIntegrationMapper.updateCustomerEtc(cstInfoUpdateSVO);
                }
            } catch (Exception e) {
                log.error("[memberIntegration] 전환 > 약관정보 이관 중 오류가 발생했습니다 ::: {}", e.getMessage());
                throw new RestException("약관정보 이관 중 오류가 발생했습니다.");
            }

            // 기프티쇼 연동 로그 적재
            GiftiShowLogSVO logSVO = new GiftiShowLogSVO();

             try {
                 String gftsLogNo = giftishowMapper.selectLogNo();

                 logSVO.setGftsLogNo(gftsLogNo);							        // 기프티쇼 로그 번호
                 logSVO.setLinkClsfVal(LINK_CLSF_VAL);   // 연동유형값
                 logSVO.setApiCdVal(API_CD_VAL);									// API 코드값
                 logSVO.setApiExeTpVal(API_EXE_TP_VAL);	// API 실행구분값
                 logSVO.setCstId(svo.getDlgCstId());					            // 고객ID
                 CommonUtil.setSystemId(logSVO);
             } catch(Exception e) {
                 log.error("[memberIntegration] 기프티쇼 통합 연동 오류 ::: {}", e.getMessage());
                 throw new RestException(HttpStatus.BAD_REQUEST.toString(), "기프티쇼 통합 연동 중 오류가 발생했습니다.");
             }

            // 기프티쇼 통합 작업 시작
            try {
                // 기프티쇼에 통합 전환 정보 연동
                mpIfSvo.setIntgUserNo(svo.getDlgCstId());
                mpIfSvo.setUserName(svo.getCustNm());
                mpIfSvo.setUserAuthCi(svo.getCi());
                mpIfSvo.setUserSex(svo.getGnrTpCd().equals("1") ? "M" : "W");
                mpIfSvo.setUserBirthday(svo.getBirDate());
                mpIfSvo.setUserMdn(svo.getPhoneNo());

                // 최초통합여부 선택 (흡수면 N, 일반 케이스는 Y)
                if(svo.getIntegrationType().equals(CONSUME)) {
                    mpIfSvo.setFirstIntgYn(YN_N);
                } else {
                    mpIfSvo.setFirstIntgYn(YN_Y);
                }

                // 알파 흡수 & 통합 정보 추가
                for (CustomerFindRVO ap : apList) {
                    GiftiShowIntegrationUser user = new GiftiShowIntegrationUser();
                    user.setUserNo(ap.getCustId());
                    user.setDmTpCd(DM_TP_CD_AP);
                    if(!gsMergeDlgId.isEmpty()) {
                        user.setDlgYn(ap.getCustId().equals(gsMergeDlgId) ? "Y" : "N");
                    } else {
                        user.setDlgYn(ap.getCustId().equals(svo.getDlgCstId()) ? "Y" : "N");
                    }
                    userList.add(user);
                }

                // 기쇼 흡수 & 통합 정보 추가
                for (GiftiShowUserRVO gs : gsList) {
                    GiftiShowIntegrationUser user = new GiftiShowIntegrationUser();
                    user.setUserNo(gs.getUserNo());
                    user.setDmTpCd(DM_TP_CD_GS);
                    if(!gsMergeDlgId.isEmpty()) {
                        user.setDlgYn(gs.getUserNo().equals(gsMergeDlgId) ? "Y" : "N");
                    } else {
                        user.setDlgYn(gs.getUserNo().equals(svo.getDlgCstId()) ? "Y" : "N");
                    }
                    userList.add(user);
                }

                mpIfSvo.setUserList(userList);

                log.info("[memberIntegration] 기쇼 통합 연동 SVO ::: mpIfSvo ::: {}", mpIfSvo);

                logSVO.setReqsTrnsMsgCnn(objectMapper.writeValueAsString(mpIfSvo));

                RestResponse<Void> rvo = Optional.ofNullable(giftiShowUserMappingInfo(mpIfSvo)).orElse(new RestResponse<>());

                logSVO.setAnsCdVal(rvo.getResultCode());
                logSVO.setAnsMsgCnn(rvo.getResultMessage());
                // 기프티쇼 연동 로그 저장
                giftishowMapper.insertGiftiShowL(logSVO);
            } catch(Exception e) {
                log.error("[memberIntegration] 기프티쇼 통합 연동 오류 ::: {}", e.getMessage());
                memberIntegrationService.insertGftsErrorLog(logSVO, e.getMessage());
                throw new RestException(HttpStatus.BAD_REQUEST.toString(), "기프티쇼 통합 연동 중 오류가 발생했습니다.");
            }

            try {
                // 포인트 이관 오류 시 롤백하지 않고, 후에 보정처리
                MypageOrderPayRVO pointSVO = new MypageOrderPayRVO();
                pointSVO.setCstId(svo.getDlgCstId());
                memberIntegrationService.integrateAndTransferPoints(pointSVO);
            } catch(Exception e) {
                log.error("[memberIntegration] 알파포인트 포인트 이관 중 오류가 발생했습니다. ::: {}", e.getMessage());
            }

             try {
                 // 통합전환 프로모션 지급 (흡수에서도 호출되지만 이미 받았을 경우 무시됨)
                 CustomerSVO pSvo = new CustomerSVO();
                 pSvo.setCstId(svo.getDlgCstId());
                 CustomerRVO pRvo = customerMapper.searchCurrentCstGrade(pSvo);

                 CustomerFindSVO customerFindSVO = new CustomerFindSVO();
                 customerFindSVO.setCi(SessionUtil.getApCi());
                 CustomerFindRVO rvo = customerMapper.findCustomerByCi(customerFindSVO);

                 ProvideCouponSVO pcSvo = new ProvideCouponSVO();
                 pcSvo.setIseCstId(rvo.getCustId());
                 pcSvo.setEmYn(rvo.getEmYn());
                 pcSvo.setCstGdTpCd(pRvo.getCstGdTpCd());
                 pcSvo.setCstPstnClsCd(rvo.getCstPstnClsCd());
                 CommonUtil.setSystemId(pcSvo);

                 promotionService.provideGradeCoupon(pcSvo);
             } catch(Exception e) {
                 log.error("[memberIntegration] 통합 프로모션 지급 중 오류가 발생했습니다. ::: {}", e);
             }

        return res;
    }


    /**
     * 대표로 선택 된 계정에 비통합 계정정보를 통합시킨다.
     * @param svo
     * @param apRvoList
     */
    public void mergeProcess(MemberIntegrationSVO svo, List<CustomerFindRVO> apRvoList) throws RestException {
        try {

            String dlgCstId = svo.getDlgCstId();
            String cstId = "";

            List<String> cstIdList = new ArrayList<String>();

            Map<String, Object> ocmMap = new HashMap<String, Object>();
            Map<String, Object> tcMap = new HashMap<String, Object>(); //TV회원고객정보
            Map<String, Object> emcMap = new HashMap<String, Object>(); //EMC회원고객정보
            Map<String, Object> mblMap = new HashMap<String, Object>(); //모바일간편로그인회원고객정보
            Map<String, Object> bzetMap = new HashMap<String, Object>(); //임직원과 통합되는 제휴회원정보

            Map<String, Object> checkMap = new HashMap<String, Object>();
            Map<String, Object> webMMrInfoMap = new HashMap<String, Object>();
            Map<String, Object> mblTelLgnUseInfoMap = new HashMap<String, Object>();
            Map<String, Object> drmnGdTpCdInfoMap = new HashMap<String, Object>();

            //---------------------------------
            // IP 조회(최근접속이력생성을 위한)
            //---------------------------------
            String localIp = "";
            InetAddress local;
            try {
                local = InetAddress.getLocalHost();
                localIp = local.getHostAddress();
            } catch (Exception e) {
                localIp = "";
            }
            //---------------------------------

            // ===============================================================
            //  대표회원의 WEB회원정보 조회하기
            // ===============================================================
            ocmMap.put("CST_ID", dlgCstId);

            Map<String, Object> dlgCstInfo = memberIntegrationMapper.selectOrdCstDWebTvYn(ocmMap); // 대표회원의 고객정보(웹회원관련정보/모바일간편로그인정보/TV회원정보)  조회

            String dlgCstWebMmrIdUseYn = (String) dlgCstInfo.get("WEB_MMR_ID_USE_YN");                // 대표회원의 WEB회원ID사용여부
            int dlgCstStboxCnt = Integer.parseInt(dlgCstInfo.get("STBOX_CNT").toString());    // 대표회원의 셋탑박스건수(0이상이면 TV회원)
            String dlgCstMblTelLgnUseYn = (String) dlgCstInfo.get("MBL_TEL_LGN_USE_YN");                // 대표회원의 모바일간편로그인사용여부

            String dlgCstPntnClsChgYn = "N";                                                        // 대표회원의 고객지위분류변경여부
            String newDlgCstPntnClsCd = (String) dlgCstInfo.get("CST_PSTN_CLS_CD");                // 대표회원의 고객지위분류코드(new) 10:전화회원 30:EMC회원 40:TV회원
            // ---------------------------------------------------------------
            String cstWebMmrIdUseYn = "";        // 흡수회원의 WEB회원ID사용여부
            int cstStboxCnt = 0;        // 흡수회원의 WEB회원여부
            String cstMblTelLgnUseYn = "";        // 흡수회원의 모바일간편로그인사용여부


            Map<String, Object> cstInfo = new HashMap<String, Object>();    // 흡수회원의 고객정보(웹회원관련정보/모바일간편로그인정보/TV회원정보)

            for (int i = 0; i < apRvoList.size(); i++) {
                cstId = (String) apRvoList.get(i).getCustId();
                cstIdList.add(cstId);
            }

            cstIdList.add(dlgCstId);

            checkMap.put("CST_ID_ALL", cstIdList); // 대표회원/흡수회원 전체 CST_ID

            // 통합회원중 웹회원이 있을 경우, 간편(모바일) 로그인정보는 옮겨오지 않는다.
            // 전체중 웹회원 체크
            webMMrInfoMap = memberIntegrationMapper.selectCntWebMmrInfo(checkMap);
            int webMMrYCnt = Integer.parseInt(webMMrInfoMap.get("WEB_MMR_Y_CNT").toString());

            // 전체중 간편로그인 회원 체크(모바일로그인)
            mblTelLgnUseInfoMap = memberIntegrationMapper.selectCntMblTelLgnUseY(checkMap);
            int mblTelLgnYCnt = Integer.parseInt(mblTelLgnUseInfoMap.get("MBL_TEL_LGN_Y_CNT").toString());


            for (int i = 0; i < apRvoList.size(); i++) {

                CustomerFindRVO row = apRvoList.get(i);
                Map<String, Object> rowData = new HashMap<>();
                cstId = (String) row.getCustId();

                ocmMap.put("CST_ID", cstId);        //ocmMap:고객통합처리대상
                ocmMap.put("DLG_CST_ID", dlgCstId);
                ocmMap.put("CST_INTG_YN", YN_Y);
                ocmMap.put("INSTPR_ID", svo.getInstprId());
                ocmMap.put("MDFPR_ID", svo.getMdfprId());

                rowData.put("CST_ID", cstId);
                rowData.put("CST_INTG_YN", YN_Y);
                rowData.put("INSTPR_ID", svo.getInstprId());
                rowData.put("MDFPR_ID", svo.getMdfprId());

                // ===============================================================
                //  흡수되는 회원의 고객정보 조회하기
                // ===============================================================
                cstInfo = memberIntegrationMapper.selectOrdCstDWebTvYn(rowData);  //흡수회원의 고객정보(웹회원관련정보/모바일간편로그인정보/TV회원정보)
                cstInfo.put("INSTPR_ID", svo.getInstprId());
                cstInfo.put("MDFPR_ID", svo.getMdfprId());

                cstWebMmrIdUseYn = (String) cstInfo.get("WEB_MMR_ID_USE_YN");                  // 흡수회원의 WEB회원ID사용여부
                cstStboxCnt = Integer.parseInt(cstInfo.get("STBOX_CNT").toString());           // 흡수회원의 셋탑박스건수(0이상이면 TV회원)
                cstMblTelLgnUseYn = (String) cstInfo.get("MBL_TEL_LGN_USE_YN");                // 흡수회원의 모바일간편로그인사용여부

                // ===============================================================
                //  1. TV회원정보통합
                // ===============================================================
                tcMap = new HashMap<String, Object>(); //처리할 TV회원정보

                tcMap.put("DLG_CST_ID", dlgCstId);
                tcMap.put("CST_ID", cstId);
                tcMap.put("INSTPR_ID", svo.getInstprId());
                tcMap.put("MDFPR_ID", svo.getMdfprId());

                if (cstStboxCnt > 0) {
                    // 1-1) 대표회원/흡수회원 모두 TV회원인 경우(대표회원의 STBOX_ID갯수>0 & 흡수회원의 STBOX_ID갯수>0)
                    if (dlgCstStboxCnt > 0) {
                        tcMap.put("TV_MMR_JN_DTM", (String) cstInfo.get("TV_MMR_JN_DTM"));
                        memberIntegrationMapper.updateOrdCstDTvMmrJnDtm(tcMap); //통합회원/흡수회원의 TV회원가입일자 중 오래된 날짜 반영

                    } else {// 1-2)흡수회원이 TV회원인 경우 (대표회원의 STBOX_ID갯수=0 & 흡수회원의 STBOX_ID갯수>0)
                        tcMap.put("STBOX_ID", (String) cstInfo.get("STBOX_ID"));
                        tcMap.put("TV_MMR_JN_DTM", (String) cstInfo.get("TV_MMR_JN_DTM"));
                        tcMap.put("TV_MMR_INFLX_PT_TP_CD", (String) cstInfo.get("TV_MMR_INFLX_PT_TP_CD"));

                        memberIntegrationMapper.updateOrdCstDTvMmrInfo(tcMap); //통합회원의 TV회원정보반영

                        //통합대상회원 중 웹회원 or 모바일간편로그인회원이 없는 경우에만 TV회원으로 고객지위변경
                        //예:대표회원(WEB회원) + 흡수회원(TV회원)인 경우 고객지위는 변경X
                        if (webMMrYCnt == 0 && mblTelLgnYCnt == 0) {
                            dlgCstPntnClsChgYn = "Y";    //대표회원의 고객지위분류변경여부
                            newDlgCstPntnClsCd = "40";    //대표회원의 고객지위분류코드(new) 10:전화회원 30:EMC회원 40:TV회원
                        }
                    }
                    //흡수회원의 셋탑박스정보를 대표회원으로 이관
                    memberIntegrationMapper.insertOrdCstTcM(tcMap);
                    //흡수회원의 셋탑박스정보를 통합에 의한 탈퇴처리
                    memberIntegrationMapper.updateOrdCstTcM(tcMap);
                }
                // 1-3) 대표회원이 TV회원인 경우(대표회원의 STBOX_ID갯수>0 & 흡수회원의 STBOX_ID갯수=0) => ORD_CST_D 수정X
                // 1-4) 둘다 TV회원이 아닌 경우(대표회원의 STBOX_ID갯수=0 & 흡수회원의 STBOX_ID갯수=0)  => ORD_CST_D 수정X

                // ===============================================================
                //  2. 웹회원 처리
                // ===============================================================
                emcMap = new HashMap<String, Object>(); //처리할 EMC회원정보

                emcMap.put("DLG_CST_ID", dlgCstId);
                emcMap.put("CST_ID", cstId);
                emcMap.put("INSTPR_ID", svo.getInstprId());
                emcMap.put("MDFPR_ID", svo.getMdfprId());
                if (("Y").equals(cstWebMmrIdUseYn)) {
                    // 2-1)둘다 EMC회원인 경우(대표회원 WEB_MMR_ID_USE_YN =Y & 흡수회원 WEB_MMR_ID_USE_YN =Y)
                    if (("Y").equals(dlgCstWebMmrIdUseYn)) {
                        emcMap.put("WEB_MMR_INST_DTM", (String) cstInfo.get("WEB_MMR_INST_DTM"));        /*WEB회원가입일자*/
                        memberIntegrationMapper.updateOrdCstDWebMMrInstDtm(emcMap); //통합회원의 가입일자를 통합회원/흡수회원의 웹회원가입일자 중 오래된 날짜 반영


                    } else { // 2-2)흡수회원이 EMC회원인 경우(대표회원 WEB_MMR_ID_USE_YN =N & 흡수회원 WEB_MMR_ID_USE_YN =Y)
                        emcMap.put("WEB_MMR_ID", (String) cstInfo.get("WEB_MMR_ID"));                /*WEB회원ID*/
                        emcMap.put("WEB_MMR_PWD", (String) cstInfo.get("WEB_MMR_PWD"));            /*WEB회원비밀번호*/
                        emcMap.put("WEB_MMR_ENCPT_HINT_CNN", (String) cstInfo.get("WEB_MMR_ENCPT_HINT_CNN"));    /*WEB회원암호힌트내용*/
                        emcMap.put("WEB_MMR_ENCPT_ANSW_CNN", (String) cstInfo.get("WEB_MMR_ENCPT_ANSW_CNN"));    /*WEB회원암호답내용*/
                        emcMap.put("WEB_MMR_INST_DTM", (String) cstInfo.get("WEB_MMR_INST_DTM"));        /*WEB회원가입일자*/
                        emcMap.put("WEB_MMR_PWD_CHG_DATE", (String) cstInfo.get("WEB_MMR_PWD_CHG_DATE"));    /*WEB회원비밀번호변경일자*/

                        memberIntegrationMapper.updateOrdCstDWebMMrInfo(emcMap); //통합회원의 EMC회원정보반영

                        dlgCstPntnClsChgYn = "Y";    //대표회원의 고객지위분류변경여부
                        newDlgCstPntnClsCd = "30";    //대표회원의 고객지위분류코드(new) 10:전화회원 30:EMC회원 40:TV회원
                    }
                    //흡수회원의 WEB회원ID사용여부를 N으로 수정
                    log.info("[memberIntegrationMapper][mergeProcess] 마스킹 전 흡수고객 CST_ID ::: {}, WEB_MMR_ID",row.getCustId(), row.getWebMmrId());
                    memberIntegrationMapper.updateOrdCstDWebMMrIdUseYn(emcMap);

                    //220726 추가
                    //흡수회원이 EMC회원인 경우 흡수회원의 SNS연동내역을 대표회원의 SNS연동내역으로 변경
                    //ordCstIntgHMapper.insertEmcCstSnsLinkX(emcMap);
                    log.info("[memberIntegrationMapper][mergeProcess] 흡수고객 SNS 연동정보 흡수 ::: {}", row);
                    memberIntegrationMapper.updateEmcCstSnsLinkX(emcMap);
                }
                // 2-3)대표회원이 EMC회원인 경우(대표회원 WEB_MMR_ID_USE_YN =Y & 흡수회원 WEB_MMR_ID_USE_YN =N) => ORD_CST_D 수정X
                // 2-4)둘다 EMC회원이 아닌 경우 (대표회원 WEB_MMR_ID_USE_YN =N & 흡수회원 WEB_MMR_ID_USE_YN =N) => ORD_CST_D 수정X


                // ===============================================================
                //  3. 모바일 간편로그인 처리
                // ===============================================================
                mblMap = new HashMap<String, Object>(); //처리할 모바일간편로그인 관련정보

                mblMap.put("DLG_CST_ID", dlgCstId);
                mblMap.put("CST_ID", cstId);
                mblMap.put("INSTPR_ID", svo.getInstprId());
                mblMap.put("MDFPR_ID", svo.getMdfprId());
                if (("Y").equals(cstMblTelLgnUseYn)) {
                    // 3-1)둘다 모바일간편로그인 회원인 경우(대표회원 MBL_TEL_LGN_USE_YN =Y & 흡수회원 MBL_TEL_LGN_USE_YN =Y)
                    if (("Y").equals(dlgCstMblTelLgnUseYn)) {
                        mblMap.put("MBL_TEL_LGN_JN_DTM", (String) cstInfo.get("MBL_TEL_LGN_JN_DTM"));        /*모바일간편로그인 가입일자*/
                        memberIntegrationMapper.updateOrdCstDMblTelLgnJnDtm(mblMap); //통합회원/흡수회원의 모바일간편로그인 가입일자 중 오래된 날짜 반영

                    } else { // 3-2)흡수회원이 모바일간편로그인 회원인 경우(대표회원 MBL_TEL_LGN_USE_YN =N & 흡수회원 MBL_TEL_LGN_USE_YN =Y)
                        //3-2-1) 대표회원이 WEB회원인 경우(WEB_MMR_ID_USE_YN =Y) 대표회원의 정보수정X
                        //3-2-2) 대표회원이 WEB회원이  아닌경우 (WEB_MMR_ID_USE_YN = N) 흡수회원의 모바일간편로그인정보를 대표회원을 이관
                        if (!("Y").equals(dlgCstWebMmrIdUseYn)) {

                            mblMap.put("MBL_TEL_LGN_USE_YN", "Y");
                            mblMap.put("MBL_TEL_LGN_PWD", (String) cstInfo.get("MBL_TEL_LGN_PWD"));            /*모바일간편로그인 비밀번호*/
                            mblMap.put("MBL_TEL_LGN_JN_DTM", (String) cstInfo.get("MBL_TEL_LGN_JN_DTM"));            /*모바일간편로그인 가입일시*/
                            mblMap.put("MBL_TEL_LGN_JN_INSTPR_ID", (String) cstInfo.get("MBL_TEL_LGN_JN_INSTPR_ID"));    /*모바일간편로그인 등록자ID*/

                            memberIntegrationMapper.updateOrdCstDMblTelLgnInfo(mblMap); //통합회원의 모바일간편로그인 회원정보반영

                            dlgCstPntnClsChgYn = "Y";    //대표회원의 고객지위분류변경여부
                            newDlgCstPntnClsCd = "30";    //대표회원의 고객지위분류코드(new) 10:전화회원 30:EMC회원 40:TV회원
                        }

                    }
                    //흡수회원의 모바일간편로그인 사용여부 N으로 수정
                    mblMap.put("MBL_TEL_LGN_USE_YN", "N");
                    mblMap.put("MBL_TEL_LGN_PWD", "");
                    mblMap.put("MBL_TEL_LGN_JN_DTM", "");
                    mblMap.put("MBL_TEL_LGN_JN_INSTPR_ID", "");
                    memberIntegrationMapper.updateOrdCstDMblTelLgnYn(mblMap);
                } else {
                    //3-3)대표회원이 모바일간편로그인 가입한 경우(대표회원 MBL_TEL_LGN_USE_YN=Y & 흡수회원 MBL_TEL_LGN_USE_YN=N)
                    if (("Y").equals(dlgCstMblTelLgnUseYn)) {
                        //3-3-1) 흡수회원이 WEB회원인 경우(WEB_MMR_ID_USE_YN =Y) 대표회원의 모바일간편로그인사용여부를 N으로 수정
                        if (("Y").equals(cstWebMmrIdUseYn)) {
                            mblMap.put("MBL_TEL_LGN_USE_YN", "N");
                            mblMap.put("MBL_TEL_LGN_PWD", "");    /*모바일간편로그인 비밀번호*/
                            mblMap.put("MBL_TEL_LGN_JN_DTM", "");    /*모바일간편로그인 가입일시*/
                            mblMap.put("MBL_TEL_LGN_JN_INSTPR_ID", "");    /*모바일간편로그인 등록자ID*/

                            memberIntegrationMapper.updateOrdCstDMblTelLgnInfo(mblMap); //통합회원의 모바일간편로그인 회원정보 N으로 수정
                        }
                        //3-3-2) 흡수회원이 WEB회원이 아닌 경우(WEB_MMR_ID_USE_YN =N) 대표회원정보 수정X
                    }

                }
                // 3-4)둘다 모바일간편로그인 가입하지 않은 경우 (대표회원 MBL_TEL_LGN_USE_YN=N & 흡수회원 MBL_TEL_LGN_USE_YN=N) 고객정보수정X

                // ===============================================================
                // (추가)임직원여부 처리
                // 대표회원은 일반회원이고 흡수회원이 임직원인 경우 대표회원의 임직원여부 수정(N->Y)
                // ===============================================================
                if ("N".equals((String) dlgCstInfo.get("EXEMP_YN"))        //대표회원은 임직원이 아니고
                        && "Y".equals((String) cstInfo.get("EXEMP_YN"))    //흡수회원은 임직원인 경우
                ) {
                    //대표회원의 임직원여부수정
                    memberIntegrationMapper.updateOrdCstDExempInfo(ocmMap);
                }
                // ===============================================================
                // (추가)제휴VIP회원 처리
                // 대표회원은 일반회원이고 흡수회원이 제휴골드회원인 경우 제휴업체고객등급상세에 대표회원번호 반영
                // ===============================================================
                if ("N".equals((String) dlgCstInfo.get("CST_LINK_BZET_YN"))        //대표회원은 제휴VIP회원이 아니고
                        && "Y".equals((String) cstInfo.get("CST_LINK_BZET_YN"))    //흡수회원은 제휴VIP회원 인 경우
                        && "N".equals((String) dlgCstInfo.get("EXEMP_YN"))    //단, 대표회원이 임직원이 아닌 경우에만 적용가능
                ) {
                    //대표회원의 제휴VIP회원 반영
                    memberIntegrationMapper.updateAllBzetCstGdD(ocmMap);
                }
                // ===============================================================
                // (추가)임직원회원과 제휴VIP회원 통합처리
                // 임직원회원과 제휴VIP회원 통합시 제휴VIP회원 혜택중단(CL_DTM=sysdate 처리)
                // ===============================================================
                bzetMap = new HashMap<String, Object>(); //임직원과 통합되는 제휴회원정보
                bzetMap.put("INSTPR_ID", svo.getInstprId());
                bzetMap.put("MDFPR_ID", svo.getMdfprId());
                //대표회원(임직원) & 흡수회원(제휴VIP회원)인 경우
                // 20251202 NKSHOPB2C-22800 임직원 통합 시 제휴종료 주석처리
/*                if ("Y".equals((String) dlgCstInfo.get("EXEMP_YN")) && "N".equals((String) cstInfo.get("EXEMP_YN"))
                        && "N".equals((String) dlgCstInfo.get("CST_LINK_BZET_YN")) && "Y".equals((String) cstInfo.get("CST_LINK_BZET_YN"))) {
                    bzetMap.put("CST_ID", cstId);
                    //흡수회원의 제휴VIP회원 혜택중단(CL_DTM=sysdate)
                    memberIntegrationMapper.updateAllBzetCstClDtm(bzetMap);
                } else if ("N".equals((String) dlgCstInfo.get("EXEMP_YN")) && "Y".equals((String) cstInfo.get("EXEMP_YN")) //대표회원(제휴VIP회원) & 흡수회원(임직원)인 경우
                        && "Y".equals((String) dlgCstInfo.get("CST_LINK_BZET_YN")) && "N".equals((String) cstInfo.get("CST_LINK_BZET_YN"))) {
                    bzetMap.put("CST_ID", dlgCstId);
                    //대표회원의 제휴VIP회원 혜택중단(CL_DTM=sysdate)
                    memberIntegrationMapper.updateAllBzetCstClDtm(bzetMap);
                }*/

                // ===============================================================
                // 4. 환불계좌 흡수 처리
                // ===============================================================
                RefundAccountSVO rfSSvo = new RefundAccountSVO();
                RefundAccountSaveSVO rfISvo = new RefundAccountSaveSVO();
                // 저장용 초기값 세팅
                rfISvo.setCstId(svo.getDlgCstId());
                CommonUtil.setSystemId(rfISvo);
                rfISvo.setUseYn("Y");

                rfSSvo.setCstId(cstId);
                List<RefundAccountRVO> rfRvo = memberIntegrationMapper.selectRefundAccount(rfSSvo);
                
                // 흡수계정에 환불계좌가 있을 경우 대표계정에 흡수처리
                if(rfRvo != null && !rfRvo.isEmpty()) {
                    rfSSvo.setCstId(dlgCstId);
                    rfSSvo.setBscAcnYn(YN_Y);
                    List<RefundAccountRVO> dlgRfRvo = memberIntegrationMapper.selectRefundAccount(rfSSvo);

                    boolean bscAcnYn = false;

                    // 대표계정에 환불계좌 정보가 있을 경우 (기회원, 혹은 흡수계정의 환불계좌 흡수한 경우)
                    if(dlgRfRvo != null && !dlgRfRvo.isEmpty()) {
                        bscAcnYn = true;
                    } else {
                        bscAcnYn = false;
                    }
                    // 순회하면서 대표계정에 환불계좌 이관
                    for(RefundAccountRVO rf : rfRvo) {
                        rfISvo.setAcnNo(rf.getAcnNo());
                        rfISvo.setBnId(rf.getBnId());
                        rfISvo.setAcchNm(rf.getAcchNm());
                        rfISvo.setBscAcnYn(bscAcnYn && rf.getBscAcnYn().equals("Y") ? YN_Y : YN_N);
                        rfISvo.setSelfAcnYn(rf.getSelfAcnYn());
                        // 대표계정에 환불계좌 등록
                        memberIntegrationMapper.insertRefundAccount(rfISvo);
                    }
                    // 흡수계정의 환불계좌 미사용 처리
                    memberIntegrationMapper.deleteRefundAccount(cstId);
                }

                // ===============================================================
                // 5. 대표고객의 지위변경처리
                // ===============================================================
                if (("Y").equals(dlgCstPntnClsChgYn)) {
                    ocmMap.put("CST_PSTN_TP_CD", "10");    // 회원
                    ocmMap.put("CST_PSTN_CLS_CD", newDlgCstPntnClsCd);
                    memberIntegrationMapper.updateOrdCstEtcDCstPstnCd(ocmMap);
                }

                // ===============================================================
                //  6. 흡수계정의 배송지정보 이관
                // ===============================================================
                // 흡수고객의 1년이내 사용이력이 있는 배송지 정보 조회
                // 20251117 흡수고객 배송지 이관정보가  BO 조회기준과 일치하지 않아 주석처리
/*                List<CustomerDeliveryAddressDetailRVO> addrList = memberIntegrationMapper.selectDeliveryAddresstList(cstId);
                CustomerDeliveryAddressDetailAddSVO addrSvo = new CustomerDeliveryAddressDetailAddSVO();
                addrSvo.setMdfprId(svo.getMdfprId());
                addrSvo.setInstprId(svo.getInstprId());

                if(!addrList.isEmpty()) {
                    for(CustomerDeliveryAddressDetailRVO addr : addrList) {
                        // 최근사용일자가 NULL이면 통과
                        if(isEmpty(addr.getLsUseDtm())) {
                            continue;
                        }

                        addrSvo.setCstId(cstId);
                        addrSvo.setDlgCstId(dlgCstId);
                        addrSvo.setCstDlvAddrId(addr.getCstDlvAddrId());
                        int result = memberIntegrationMapper.insertDeliveryAddresstDetail(addrSvo);

                        // 등록이 되었을 경우 흡수카운트 추가
                        if(result > 0) addrCnt++;
                    }
                }*/

                // ===============================================================
                //  7. 통합여부, 이력, 배송지변경
                // ===============================================================
                // 흡수고객 통합여부 변경
                memberIntegrationMapper.updateOrdCstEtcD(ocmMap);
                // 고객 통합 이력
                memberIntegrationMapper.insertOrdCstIntgH(ocmMap);

                // ===============================================================
                //  8. 통합고객처리(대표고객ID 업데이트)
                //  예시)
                //  고객ID  / 대표고객ID
                //  A      /  A
                //  B      /  A
                //  C      /  C
                //  고객 A(흡수) 와 고객 C(대표)를 통합할 경우 A에 속한 B의 대표고객ID도 C로 수정조치
                //  고객ID  / 대표고객ID
                //  A      /  A -> C
                //  B      /  A -> C
                //  C      /  C
                // ===============================================================
                // 대표고객은 제외
                if (!dlgCstId.equals(cstId)) {

                    // 이전 통합된 고객도 다시 통합 되기에...
                    ocmMap.put("OLD_DLG_CST_ID", cstId);
                    List<Map<String, Object>> list = memberIntegrationMapper.selectOrdCstDlgcstId(ocmMap); //흡수회원의 고객ID를 대표고객ID로 가지고 있는 고객리스트추출

                    // 고객 통합 대상 추출
                    for (int iCnt = 0; iCnt < list.size(); iCnt++) {

                        ocmMap = new HashMap<String, Object>();
                        ocmMap = list.get(iCnt);

                        ocmMap.put("CST_INTG_YN", "Y");
                        ocmMap.put("DLG_CST_ID", dlgCstId);

                        ocmMap.put("INSTPR_ID", svo.getInstprId());
                        ocmMap.put("MDFPR_ID", svo.getMdfprId());

                        // 고객 통합(대표고객번호 변경)
                        memberIntegrationMapper.updateOrdCstMDlgCstId(ocmMap);
                    }
                }

                // -------------------------------------------
                // 9. 고유회원통합 이력저장
                // -------------------------------------------
                memberIntegrationMapper.insertOrdCstUmmrIntgH(ocmMap);

                // -------------------------------------------
                // 10. 흡수회원의 NTKT 세션 삭제
                // -------------------------------------------
                tokenService.deleteRefreshToken(cstId);
            }

            // 고객배송지 기본주소여부 변경
            // (대표고객의 기본주소를 제외한 나머지 통합고객의 기본주소여부를 'N'으로 업데이트
            memberIntegrationMapper.updateOrdCstDlvAddrD02(ocmMap);

            // 새 아이디 생성 케이스인 경우,
/*            // 흡수 한 기본 배송지 중 가장 최근 로그인 한 정보로 기본배송지 업데이트
            CustomerDeliveryAddressDetailAddSVO dlvSvo = new CustomerDeliveryAddressDetailAddSVO();
            dlvSvo.setCstId(svo.getDlgCstId());
            dlvSvo.setMdfprId(svo.getMdfprId());


            if(svo.getIntegrationType().equals(NEW)) {
                List<CustomerDeliveryAddressDetailRVO> addrList = memberIntegrationMapper.selectDeliveryAddresstList(svo.getDlgCstId());
                if(!addrList.isEmpty()) {
                    // 기존 기본배송지는 사용여부 "N" 처리
                    addressMapper.deleteIntegrationDeliveryAddress(dlvSvo);

                    // 가장 최근에 사용한 기본배송지 사용여부 업데이트
                    String recentlyUseAddrId = addrList.get(0).getCstDlvAddrId();
                    if (dlgCstId != null) {
                        dlvSvo.setCstId(addrList.get(0).getCstId());
                        dlvSvo.setCstDlvAddrId(recentlyUseAddrId);
                        memberIntegrationMapper.updateAddrBscUseYn(dlvSvo);
                    }
                } else {
                    // 고객배송지 기본주소여부 변경
                    // (대표고객의 기본주소를 제외한 나머지 통합고객의 기본주소여부를 'N'으로 업데이트
                    memberIntegrationMapper.updateOrdCstDlvAddrD02(ocmMap);
                }
            } else {
                // 고객배송지 기본주소여부 변경
                // (대표고객의 기본주소를 제외한 나머지 통합고객의 기본주소여부를 'N'으로 업데이트
                memberIntegrationMapper.updateOrdCstDlvAddrD02(ocmMap);
            }*/

            // -------------------------------------------
            // 11. 고유회원통합 이력저장 (대표계정의 정보)
            // 흡수회원 케이스는 제외
            // -------------------------------------------
            ocmMap.put("CST_INTG_YN", "Y");
            ocmMap.put("DLG_CST_ID", dlgCstId);
            ocmMap.put("CST_ID", dlgCstId);
            ocmMap.put("INSTPR_ID", svo.getInstprId());
            ocmMap.put("MDFPR_ID", svo.getMdfprId());

            if(!svo.getIntegrationType().equals(CONSUME)) {
                memberIntegrationMapper.insertOrdCstUmmrIntgH(ocmMap);
            }

            // -------------------------------------------
            // 12.중복 인증전화번호 삭제
            // -------------------------------------------
            ocmMap.put("CRTF_TELNO", svo.getPhoneNo());
            memberIntegrationMapper.updateDupCrtfPhoneNo(ocmMap);

            // -------------------------------------------
            // 13.대표회원 통합 여부 설정
            // -------------------------------------------
            ocmMap.put("UMMR_YN", "Y");
            ocmMap.put("CRTF_TELNO", svo.getPhoneNo());
            memberIntegrationMapper.updateOrdCstEtcD(ocmMap);

            // -------------------------------------------
            // 14. SNS 연동이 필요한 데이터가 있을 경우
            // -------------------------------------------

            // 등록된 고객정보가 없지만, SNS에서 조회된 CI와 전화번호가 있는 경우
//            if(!isEmpty(SessionUtil.getSnsUser())) {
//                SocialLoginRVO snsUser = objectMapper.readValue(SessionUtil.getSnsUser(), SocialLoginRVO.class);
//
//                // SNS 회원 정보를 조회하고, 존재하면 해당 SNS_ID를 조회된 SNS_ID로 업데이트한다.
//                CustomerSnsLinkRVO customerSnsLinkRvo = new CustomerSnsLinkRVO();
//                CustomerSnsLinkSVO cslSvo = new CustomerSnsLinkSVO();
//                cslSvo.setCstId(svo.getDlgCstId());
//                cslSvo.setSnsTpCd(snsUser.getSnsTpCd());
//                cslSvo.setSnsUsrId("");
//                customerSnsLinkRvo = snsAuthMainDbMapper.getCustomerIntgSnsLink(cslSvo);
//
//                // 기존에 등록된 sns 계정이라면 토큰 업데이트를 진행한다.
//                if (customerSnsLinkRvo != null) {
//                    CustomerSnsLinkSaveSVO saveSvo = new CustomerSnsLinkSaveSVO();
//
//                    saveSvo.setCstId(svo.getDlgCstId());
//                    saveSvo.setSnsTpCd(snsUser.getSnsTpCd());
//                    saveSvo.setSnsUsrId(snsUser.getProviderUserId());
//                    saveSvo.setPrflAddrVal(snsUser.getProfileImage());
//                    saveSvo.setImgAddrVal(snsUser.getThumbnailImage());
//                    saveSvo.setAccsTokenVal(snsUser.getAccessToken());
//                    saveSvo.setUpdTokenVal(snsUser.getRefreshToken());
//                    saveSvo.setAccsTokenExprTimeVal(snsUser.getExpireTime());
//                    saveSvo.setMdfprId(svo.getMdfprId());
//
//                    // 기존 SNS 정보, 로그인정보로 업데이트
//                    log.info("[memberIntegrationMapper][mergeProcess] 중복 SNS 연동정보 업데이트 ::: {}", saveSvo);
//                    snsAuthMainDbMapper.updateCustomerSnsLink(saveSvo);
//                } else {
//                    // 신규 등록
//                    log.info("[memberIntegrationMapper][mergeProcess] SNS 연동정보 신규등록 ::: {}", snsUser);
//                    snsUser.setCstId(svo.getDlgCstId());
//                    snsUser.setInstprId(svo.getInstprId());
//                    snsUser.setMdfprId(svo.getMdfprId());
//                    snsAuthService.insertSnsLoginInfo(snsUser);
//                }
//            }

            // -------------------------------------------
            // 14.대표회원의 최근접속이력생성
            // -------------------------------------------
            ocmMap.put("CNNC_MDA_TP_CD", "11");
            ocmMap.put("CNNC_IP_ADDR", localIp);
            memberIntegrationMapper.saveOrdCstCnncH(ocmMap);

            // -------------------------------------------
            // 15.대표회원의 최종접속일시 업데이트 추가
            // -------------------------------------------
            memberIntegrationMapper.updateOrdCstOrdPrstS(ocmMap);
            
        } catch (Exception e) {
            log.error("[memberIntegration] mergeProcess ::: e ", e);
            throw new RestException("통합 전환 중 오류가 발생했습니다.");
        }
    }

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public void integrateAndTransferPoints(MypageOrderPayRVO pay) {
        try {
            // 보유 알파포인트 조회
            AlphaPointSummarySVO alphaSVO = new AlphaPointSummarySVO();
            alphaSVO.setCstId(pay.getCstId());
            AlphaPointSummaryRVO rvo = mypageAlphaService.getIntgTargetAlphaPoint(alphaSVO);

            // 보유한 알파포인트가 있을 경우 전환
            if(rvo != null && Integer.valueOf(rvo.getUsePssApnAmt()) > 0) {
                CommonUtil.setSystemId(pay);
                pay.setBlanceAmt(new BigDecimal(rvo.getUsePssApnAmt()));

                // (구)알파포인트 전환
                KtVoucherSVO ktVoucherSVO = mypagePayService.oldPointExpire(pay, new OrderPaySVO());
                log.info("(구)알파포인트 전환 ktVoucherSVO: {} ", ktVoucherSVO.toString());

                String apnUseSttSeq = ktVoucherSVO.getApnUseSttSeq();
                // (구)알파포인트 유효종료일자 조회
                String maxVldClDate = ktVoucherMapper.selectVldClDate(apnUseSttSeq);
                log.info("(구)알파포인트 유효종료일자 maxVldClDate: {} ", maxVldClDate);

                IntegrationOrderPayRVO payRVO = new IntegrationOrderPayRVO();
                BeanUtils.copyProperties(pay, payRVO);

                // (신)알파포인트 적립
                mypagePayService.convertOldPointsToNew(payRVO, maxVldClDate);
            }
        } catch(Exception e) {
            log.error("알파포인트 이관 중 오류가 발생했습니다. ::: ", e.getMessage());
        }
    }

    /**
     * 통합 제휴등급 부여
     */
    private void integrationBzetGdTpCdUpdate(Map<String, Object> ocmMap,Map<String, Object> bzetMap, MemberIntegrationSVO svo) {
        // -------------------------------------------
        // 회원등급 VIP 갱신
        // -------------------------------------------
        // 포맷 지정
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

        ocmMap.put("ALL_BZET_ID", itgtBzet);
        CustomerBzetInfo bzetInfo = memberIntegrationMapper.selectOrdCstLinkBzetCdM(ocmMap);

        if(!isEmpty(bzetInfo)) {
            // 제휴업체 정보가 있을 경우, 통합전환 제휴등급 부여
            bzetMap.put("cstId", svo.getDlgCstId());
            bzetMap.put("bzetCode", itgtBzet);
            bzetMap.put("cstGdTpCd", BZET_VIP_CD);
            bzetMap.put("endDate", "20260228235959");
            bzetMap.put("instprId",svo.getInstprId());
            bzetMap.put("mdfprId", svo.getMdfprId());
            memberIntegrationMapper.insertBzetCstInfo(bzetMap);
            log.info("memberIntegration 알파통합 > 회원등급 VIP 갱신 CST_ID ::: {}", svo.getDlgCstId());

            CustomerSVO customerSVO = new CustomerSVO();
            customerSVO.setCstId(svo.getDlgCstId());
            customerSVO.setBzetGdTpCd(BZET_VIP_CD);
            CommonUtil.setSystemId(customerSVO);

            customerMapper.updateCstGdTpCd(customerSVO);
        }
    }

    /**
     * 기쇼 오류 로그 저장
     * @param logSVO
     * @param errorMessage
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public void insertGftsErrorLog(GiftiShowLogSVO logSVO, String errorMessage) {
        String gftsLogNo = giftishowMapper.selectLogNo();

        logSVO.setGftsLogNo(gftsLogNo);							        // 기프티쇼 로그 번호
        logSVO.setAnsCdVal("9999");
        logSVO.setAnsMsgCnn(errorMessage);
        giftishowMapper.insertGiftiShowL(logSVO);
    }
}
