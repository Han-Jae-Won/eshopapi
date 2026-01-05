package com.kth.nkshop.emc.cstord.web.controller.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.encrypt.Sha256AlphaPayEncrypt;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.service.AkamaiService;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.SnsAuthService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginAppSVO;
import com.kth.nkshop.emtc.domain.cst.customer.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.logstash.logback.encoder.org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.http.HttpStatus;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.kth.nkshop.emc.common.util.CodeConstants.YN_N;
import static com.kth.nkshop.emc.common.util.StringUtil.isEmpty;

/**
 * 아카마이 계정도용 방어 엔드포인트
 *
 * @author jungmo
 * @version 1.0
 * @see <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 8. 4.        jungmo      최초 생성
 * </pre>
 * @since 25. 8. 4.
 */
@RestController
@RequestMapping(value = "/web/api/akamai")
@Api(value = "/web/api/akamai", description = "아카마이")
@ApiResponses({
        @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class)
})
@RequiredArgsConstructor
@Slf4j
public class AkamaiAPIController {
    private final RedisTemplate<String, String> redisTemplate;
    private final RedisMessageListenerContainer redisMessageListenerContainer;
    private final AkamaiService akamaiService;
    private final CustomerService customerService;
    private final SnsAuthService snsAuthService;
    private static final Logger loginLOG =
            LoggerFactory.getLogger("login.AkamaiAPIController");

    @Value("${redis.akamai.timeout}")
    private int redisTimeout;

    @Value("${redis.akamai.key.prefix}")
    private String keyPrefix;

    private final String SESSION_PREFIX = "spring.session.emc:sessions:";

    // 인증 구분 ( 웹, SNS )
    private static final String WEB = "00";
    private static final String SNS = "01";

    @Value("${web.domain}")
    private String webDomain;

    @Value("${web.mobile.domain}")
    private String mobileDomain;
    
    @Value("${alphapay.seed.key}")
    private String g_SEEDKEY;

    @Value("${alphapay.seed.iv}")
    private String g_SEEDIV;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * SNS 콜백 요청 후, SNS_USR_ID를 키로 아카마이 스코어를 처리한다.
     * @return
     */
    @RequestMapping(value = "/sns/authentication", method = RequestMethod.POST)
    public RestResponse<String> snsAuthentication(@RequestBody AkamaiSNSSVO svo, HttpServletRequest request, HttpServletResponse response) {
        RestResponse<String> res = new RestResponse<>();
        res.setResultCode(HttpStatus.OK.toString());
        res.setResultMessage("정상적으로 처리되었습니다.");
        res.setData("SUCCESS");
        Enumeration<String> headerNames = Optional.ofNullable(request.getHeaderNames()).orElse(Collections.emptyEnumeration());
        log.info("=================================================================================================");
        log.info("=========================snsAuthentication SNS_authentication ====================================");
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            String headerValue = request.getHeader(headerName);
            log.info(headerName + " : " + headerValue);
        }
        log.info("=========================snsAuthentication SNS_authentication ===================================");
        log.info("=================================================================================================");
        // SNS 로그인 로그 기록
        customerService.writeLoginLog(svo.getUuid(), "Y", "Y");

        // Akamai APR 검증
        try {
            if ("APP".equals(DeviceUtil.isAPP(request))) {
                String appUUID = getAppUUID(request);
                if (!ObjectUtils.isEmpty(appUUID)) {
                    //SessionUtil.setAppuuid(appUUID); // Akamai URL 인증 시 Session에 저장된 값으로 인증 완료 처리
                    log.info("snsAuthentication [APP로그인UUID검증-SNS회원]");
                    AppUUIDAuthSVO appUUIDAuthSVO = new AppUUIDAuthSVO();

                    String snsCstId = SessionUtil.getSnsCstId();
                    String snsTpCd = SessionUtil.getAuthSnsTpCd();

                    appUUIDAuthSVO.setSnsUserId(svo.getUuid());
                    appUUIDAuthSVO.setCstId(snsCstId);
                    appUUIDAuthSVO.setSnsTpCd(snsTpCd);
                    appUUIDAuthSVO.setAuthType(SNS);
                    appUUIDAuthSVO.setCstUuidVal(appUUID);
                    OrderUtil.setLoginInfo(appUUIDAuthSVO);

                    //log.info("[APP 로그인 검증 값] :: 로그인 계정 : {} , 로그인 유형 : {} , UUID 값 : {}", appUUIDAuthSVO.getSnsUserId(), appUUIDAuthSVO.getAuthType(), appUUIDAuthSVO.getCstUuidVal());

                    boolean akamaiCheckRequired = false;

                    try {
                        if (customerService.checkRequireAuthByAppUUID(appUUIDAuthSVO)) {
                            log.info("snsAuthentication [APP로그인검증완료-UUID일치]");
                        } else {
                            log.info("snsAuthentication [APP로그인검증실패-UUID불일치, 추가인증진행]");
                            akamaiCheckRequired = true;
                        }
                        if(akamaiCheckRequired) {
                            SessionUtil.setSnsLoginId(svo.getUuid());
                            SessionUtil.setSnsCstId(snsCstId);
                            SessionUtil.setAuthSnsTpCd(snsTpCd);
                            
			            	//KSHOPSR-19147 -로그인 전 앱 UUID 값 세팅
                            SessionUtil.setInputAppUuid(appUUID);
			            	SessionUtil.setInputAuthType(SNS); //DB에 추가 전 체크로직용
			            	log.info("snsAuthentication [APP로그인 검증] :: SNS session inputAppUuid : {} ", SessionUtil.getInputAppUuid());
                            
                            //점유인증 화면에서 보여줘야 하는 핸드폰 번호 쿠키로 적재
        					CommonUtil.setCookie(response, "phoneNum", StringUtil.getMaskingCPNum(SessionUtil.getCstPhone()), -1);
                            response.sendRedirect(getStaticUrl(request) + "/loginCertified");
                            
                        }
                    } catch (Exception e) {
                        log.error("snsAuthentication APP UUID 검증 중 오류가 발생했습니다. ::: {}", e.getMessage());
                    }
                }
            } else {
                if(!ObjectUtils.isEmpty(request.getHeader("akamai-user-risk"))) {
                    String akamai = request.getHeader("akamai-user-risk");

                    Pattern statusPattern = Pattern.compile("status=(\\d+)");
                    Matcher statusMatcher = statusPattern.matcher(akamai);

                    Pattern scorePattern = Pattern.compile("score=(\\d+)");
                    Matcher scoreMatcher = scorePattern.matcher(akamai);

                    if (scoreMatcher.find() && statusMatcher.find()) {
                        int score = Integer.parseInt(scoreMatcher.group(1));
                        int status = Integer.parseInt(statusMatcher.group(1));
                        boolean akamaiCheckRequired = false;
                        switch(status) {
                            case 0: if(score > 20) akamaiCheckRequired = true; break;	// 아카마이 로그인 이력 기반 검증
                            case 2: if(score > 20) akamaiCheckRequired = true; break;	// 아카마이 로그인 이력이 없어 디바이스/네트워크/위치 정보 기반 검증
                            case 3: if(score > 20) akamaiCheckRequired = true; break;	// 로그인 이력 + 세션 정보 조합 기반 검증 (로그인 이력 불 충분)
                            case 4: if(score > 20) akamaiCheckRequired = true; break;	// 아카마이 로그인 이력 사용 불가로 디바이스/네트워크/위치 정보 기반 검증
                        }
                        if(akamaiCheckRequired) {
                            SessionUtil.setSnsLoginId(svo.getUuid());
                            
                            //KSHOPSR-19147 - 점유인증 화면에서 보여줘야 하는 핸드폰 번호 쿠키로 적재, url 주소 변경
        					CommonUtil.setCookie(response, "phoneNum", StringUtil.getMaskingCPNum(SessionUtil.getCstPhone()), -1);
                            response.sendRedirect(getStaticUrl(request) + "/loginCertified");
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("snsAuthentication Akamai APR 검증 중 오류가 발생했습니다. ::: {}", e.getMessage());
        }

        return res;
    }

    /**
     * 아카마이 추가 인증 > URL 인증
     * 1. 사용자 요청 -> 문자 URL 발송 및 Redis에 세션ID 저장
     * @return
     */
    @RequestMapping(value = "/url/send", method = RequestMethod.GET)
    @ApiOperation(value = "아카마이 추가 인증 > URL 인증 > 문자발송, 세션저장", notes = "추가 인증 페이지에서 URL 인증 클릭 시, 인증 문자를 발송하고, 인증 키를 레디스에 저장합니다.")
    public RestResponse<Void> sendAuthUrl(HttpServletRequest request) throws RestException {
        RestResponse<Void> response = new RestResponse<>();
        response.setResultCode(HttpStatus.OK.toString());
        response.setResultMessage("SMS가 발송 되었습니다;");

        String phoneNo = SessionUtil.getCstPhone();
        String procId = DeviceUtil.getDevice(request);

        String uuid = "";

        String nksid = CommonUtil.getCookie(request, "nksid");

        if(nksid == null || isEmpty(nksid)) {
            throw new RestException("세션이 존재하지 않습니다.");
        }

        if(SessionUtil.getSnsLoginId() != null) {
            uuid = SessionUtil.getSnsLoginId();
        }
        else if(SessionUtil.getCstWebId() != null) {
            uuid = SessionUtil.getCstWebId();
        }

        if(uuid == null || isEmpty(uuid)) {
            throw new RestException("UUID 생성 중 오류가 발생했습니다.");
        }

        // 세션에 키 저장
        SessionUtil.setUrlauthid(uuid);

        // APP 환경인 경우 세션에 APP UUID 저장
        if ("APP".equals(DeviceUtil.isAPP(request))) {
            String appUUID = getAppUUID(request);
            SessionUtil.setAppuuid(appUUID); // Akamai URL 인증 시 Session에 저장된 값으로 인증 완료 처리
            String webCstId = SessionUtil.getWebCstid();
            SessionUtil.setWebCstid(webCstId);
        }

        // 문자 발송 (유효시간 지정)
        try {
            String redisChannel = keyPrefix + uuid;
            redisTemplate.opsForValue().set(redisChannel, "WAIT", Duration.ofSeconds(redisTimeout));
            //NKSID 전달하기 전에 SHA256으로 암호화하여 전달하도록 함.
            String encNksid = Sha256AlphaPayEncrypt.seedEncrypt(nksid, g_SEEDKEY, g_SEEDIV);
            akamaiService.msgSend(phoneNo, encNksid, procId);

            response.setResultCode(HttpStatus.OK.toString());
            response.setResultMessage("SMS가 발송 되었습니다;");
        } catch (Exception e) {
            log.error("추가 인증 URL 문자 발송 중 오류가 발생했습니다 ::: {}", e.getMessage());
            response.setResultCode(HttpStatus.OK.toString());
            response.setResultMessage("추가 인증 URL 문자 발송 중 오류가 발생했습니다;");
        }
        return response;
    }

    /**
     * 아카마이 추가 인증 > URL 인증
     * 2. SSE 응답 대기
     * @return
     */
    @RequestMapping(value = "/url/watch", method = RequestMethod.GET)
    @ApiOperation(value = "아카마이 추가 인증 > URL 인증 > SSE 응답 대기", notes = "추가 인증 페이지에서 URL 인증 클릭 시, 사용자의 인증을 기다립니다.")
    public Flux<ServerSentEvent<String>> watch() throws RestException {
        if(isEmpty(SessionUtil.getUrlAuthId())) {
            throw new RestException("인증 요청에 실패했습니다.");
        }
        String redisChannel = keyPrefix + SessionUtil.getUrlAuthId();
        log.info("===========================================================================================");
        log.info("redisChannel Pub ::: {}", redisChannel);
        log.info("===========================================================================================");

        String authId = SessionUtil.getUrlAuthId();
        if (authId == null || authId.isEmpty()) {
            throw new RestException("인증 요청에 실패했습니다.");
        }

        return Flux.create(emitter -> {
            // 중복 처리 방지 플래그
            AtomicBoolean completed = new AtomicBoolean(false);

            MessageListener listener = (message, pattern) -> {
                String channel = new String(message.getChannel(), StandardCharsets.UTF_8);
                String msg = new String(message.getBody(), StandardCharsets.UTF_8);
                log.info("MESSAGE ::: channel={} message={}", channel, msg);

                if (channel.equals(redisChannel) && "SUCCESS".equals(msg)) {
                    if (completed.compareAndSet(false, true)) {
                        emitter.next(ServerSentEvent.builder("SUCCESS").build());
                        emitter.complete();
                    }
                }
            };

            try {
                // RedisMessageListenerContainer에 리스너 등록
                redisMessageListenerContainer.addMessageListener(listener, new ChannelTopic(redisChannel));
                log.info("REDIS CHANNEL SUBSCRIBE ::: {}", redisChannel);

                // 구독 시작 뒤 Redis Key 최신값을 조회한다.
                String stateAfterSubscribe = redisTemplate.opsForValue().get(redisChannel);

                // 이미 SUCCESS인 경우 인증 성공 처리 후 즉시 종료
                if ("SUCCESS".equals(stateAfterSubscribe)) {
                    if (completed.compareAndSet(false, true)) {
                        emitter.next(ServerSentEvent.builder("SUCCESS").build());
                        emitter.complete();
                        return; // 즉시 종료
                    }
                }

                // 타임아웃 설정
                Disposable timeout = Mono.delay(Duration.ofSeconds(redisTimeout))
                        .subscribe(aLong -> {
                            emitter.next(ServerSentEvent.builder("인증 시간이 초과되었습니다.")
                                    .event("error")
                                    .build());
                            emitter.complete();
                        });

                // 스트림 종료 시 리스너 및 타임아웃 정리
                emitter.onDispose(() -> {
                    redisMessageListenerContainer.removeMessageListener(listener);
                    timeout.dispose();
                    log.info("SSE 구독 종료됨: {}", redisChannel);
                });
            } catch (Exception e) {
                log.error("Redis Sub 구독 중 오류 발생 ::: {}", e.getMessage());
                if (completed.compareAndSet(false, true)) {
                    emitter.error(e);
                }
            }
        });
    }

    /**
     * 아카마이 추가 인증 > UUID 획득
     * 2.5. 사용자가 문자 URL 클릭 시, 토큰에서 uuid 획득
     * @param svo
     * @return
     */
    @RequestMapping(value = "/url/getAuthKey", method = RequestMethod.POST)
    @ApiOperation(value = "아카마이 추가 인증 > URL 인증 > 인증키 획득", notes = "사용자가 인증 URL을 클릭 시, 맵핑 된 토큰에서 인증키를 추출합니다.")
    public RestResponse<AkamaiURLSVO> getUuid(HttpServletRequest request, @Valid @RequestBody AkamaiURLSVO svo) {
        RestResponse<AkamaiURLSVO> response = new RestResponse<>();
        response.setResultCode(HttpStatus.OK.toString());
        response.setResultMessage("정상 처리 되었습니다;");

        String decUuid = "";
        try {
        	if(StringUtil.isNotEmpty(svo.getUuid())) {
        		decUuid =  URLDecoder.decode(svo.getUuid(), "UTF-8");
        	}
		} catch (Exception e) {
			log.error("getAuthKey 디코딩 오류 발생 ::: {}", e.getMessage());
		}
        // NKSID 값을 SHA256으로 디코딩하고, BASE64로 디코딩하여 sessionKey 생성
        byte[] decodedBytes = Base64.getDecoder().decode(Sha256AlphaPayEncrypt.seedDecrypt(decUuid, g_SEEDKEY, g_SEEDIV));
        String sessionKey = new String(decodedBytes);

        Object sessionObj = redisTemplate.opsForHash().entries(SESSION_PREFIX + sessionKey);

        AkamaiURLSVO rvo = new AkamaiURLSVO();
        // 세션이 존재하면 검증 시작
        if (sessionObj instanceof LinkedHashMap) {
            LinkedHashMap<String, Object> sessionData = (LinkedHashMap<String, Object>) sessionObj;

            // Session 정보중 webId/snsId가 있는지 확인
            Object cstObj;
            Object cstIdObj;
            Object snsTpCdObj = null;
            if(sessionData.get("sessionAttr:SNSLOGINTYPE") != null && sessionData.get("sessionAttr:SNSLOGINTYPE") != "") {
                cstObj = sessionData.get("sessionAttr:SNSLOGINID");
                rvo.setAuthType(SNS);
                cstIdObj = sessionData.get("sessionAttr:SNSCSTID");
                snsTpCdObj = sessionData.get("sessionAttr:AUTHSNSTPCD");
            } else {
                cstObj = sessionData.get("sessionAttr:CSTWEBID");
                rvo.setAuthType(WEB);
                cstIdObj = sessionData.get("sessionAttr:WEBCSTID");
            }

            /**
             * Session 데이터에 APPUUID가 있는 경우 URL로 추가 인증 완료 시 고객 APP 인증 이력을 저장하기 위해
             * 인증 URL 문자 발송 시 파라미터에 APP UUID 및 추가 인증 사용자 정보를 실어서 보낸다.
             */
            if(sessionData.get("sessionAttr:APPUUID") != null && sessionData.get("sessionAttr:APPUUID") != "") {
                Object appUUIDObj = sessionData.get("sessionAttr:APPUUID");
                if (appUUIDObj != null && cstIdObj != null) {
                    String appUUIDStr = (String) appUUIDObj;
                    String cstIdStr = (String) cstIdObj;
                    if (!isEmpty(appUUIDStr) && !isEmpty(cstIdStr)) {
                        String appUUID = appUUIDStr.substring(7);
                        rvo.setAppUUID(appUUID);

                        String cstId = cstIdStr.substring(7);
                        rvo.setCstId(cstId);
                    }
                    if (SNS.equals(rvo.getAuthType()) && snsTpCdObj != null) {
                        String snsTpCdStr = (String) snsTpCdObj;
                        String snsTpCd = snsTpCdStr.substring(7);   // sns 가입 유형
                        rvo.setSnsTpCd(snsTpCd);
                    } else {
                        log.error("SNS 회원 추가 인증 정보 중 SNS가입유형이 존재하지 않습니다.");
                    }
                } else {
                    log.error("APP 로그인 UUID 추출 Error ::: APP UUID 추출에 실패했습니다.");
                    response.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
                    response.setResultMessage("APP UUID 추출에 실패했습니다.");
                }
            }

            if (cstObj != null) {

                String raw = (String) cstObj;
                if(!isEmpty(raw)) {
                    String uuid = raw.substring(7);

                    rvo.setUuid(uuid);
                    response.setData(rvo); // UUID(회원아이디)와 인증 유형(SNS/WEB)을 담은 데이터
                    //response.setData(uuid);
                } else {
                    log.error("Redis Sub Error ::: 인증토큰이 유효하지 않습니다.");
                    response.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
                    response.setResultMessage("인증키 추출에 실패하였습니다.");
                }
            } else {
                log.error("Redis Sub Error ::: 인증토큰이 유효하지 않습니다.");
                response.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
                response.setResultMessage("인증키 추출에 실패하였습니다.");
            }
        } else {
            log.error("Redis Sub Error ::: 인증토큰이 유효하지 않습니다.");
            response.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            response.setResultMessage("인증키 추출에 실패하였습니다.");
        }
        return response;
    }

    /**
     * 아카마이 추가 인증 > URL 인증
     * 3. 사용자가 문자 URL 클릭 시 호출되는 인증 확정 API
     * @param svo
     * @return
     */
    @RequestMapping(value = "/url/confirm", method = RequestMethod.POST)
    @ApiOperation(value = "아카마이 추가 인증 > URL 인증 > 인증 확인", notes = "사용자가 인증 URL을 클릭 시, 맵핑 된 REDIS 키의 상태를 성공으로 변경합니다.")
    public RestResponse<Void> confirmAuth(HttpServletRequest req, @Valid @RequestBody AkamaiURLSVO svo) {
        RestResponse<Void> response = new RestResponse<>();
        response.setResultCode(HttpStatus.OK.toString());
        response.setResultMessage("인증 되었습니다;");

        String uuid = svo.getUuid();

        String key = keyPrefix + uuid;

        String state = redisTemplate.opsForValue().get(key);

        if(state == null) {
            response.setResultCode("9991");
            response.setResultMessage("만료 된 인증 요청입니다.");
            return response;
        }

        if(state.equals("SUCCESS")) {
            response.setResultCode("9992");
            response.setResultMessage("이미 처리 된 요청입니다.");
            return response;
        }

        try {
            redisTemplate.opsForValue().set(key, "SUCCESS", Duration.ofSeconds(redisTimeout)); // Redis Key 최신화
            redisTemplate.convertAndSend(key, "SUCCESS"); // SSE 측에 SUCCESS 메시지 발행
        } catch (Exception e) {
            log.error("Redis Sub Error ::: {}", e.getMessage());
            response.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            response.setResultMessage("인증이 실패하였습니다.");
        }

        // APP 환경인 경우 고객웹회원 새로운 디바이스 로그인 > 아카마이 URL 추가 인증 완료된 상태 > APP 인증 이력 저장
        // 파라미터에 AppUUID가 포함되었는지 확인, URL 인증이 정상 처리된 경우만 APP 인증 이력 저장
        if (!isEmpty(svo.getAppUUID()) && HttpStatus.OK.toString().equals(response.getResultCode())) {
            AppUUIDAuthSVO appUUIDAuthSVO = new AppUUIDAuthSVO();

            appUUIDAuthSVO.setCstUuidVal(svo.getAppUUID());
            appUUIDAuthSVO.setAuthType(svo.getAuthType());
            if (SNS.equals(svo.getAuthType())) {
                appUUIDAuthSVO.setSnsUserId(svo.getUuid());
                appUUIDAuthSVO.setSnsTpCd(svo.getSnsTpCd());
                appUUIDAuthSVO.setCstId(svo.getCstId());
            } else if (WEB.equals(svo.getAuthType())) {
                appUUIDAuthSVO.setWebMmrId(svo.getUuid());
                appUUIDAuthSVO.setCstId(svo.getCstId());
            }
            OrderUtil.setLoginInfo(appUUIDAuthSVO);

            try {
                log.info("APP 환경 고객웹회원 새로운 디바이스 로그인 > 아카마이 URL 인증 완료된 상태 > APP 인증 이력 저장");
                customerService.insertAppUUIDAuthInfo(appUUIDAuthSVO);
            } catch (RestException e) {
                log.error("[고객APP인증이력저장실패] :: {}", e.getMessage());
            }
        }

        return response;
    }

    /**
     * 아카마이 추가 인증 > 생일 인증
     * @return
     */
    @RequestMapping(value = "/birthday/confirm", method = RequestMethod.POST)
    @ApiOperation(value = "아카마이 추가 인증 > 생일 인증", notes = "생일 정보로 추가 인증을 진행합니다.")
    public RestResponse<Void> birthdayAuth(HttpServletRequest req, @Valid @RequestBody AkamaiBirthSVO svo) throws RestException {
        RestResponse<Void> res = new RestResponse<>();
        res.setResultCode(HttpStatus.OK.toString());
        res.setResultMessage("추가 인증에 성공했습니다.");

        CustomerUseLmtSVO lmtSvo = new CustomerUseLmtSVO();
        String clientIp = DeviceUtil.getClntIp(req);
        lmtSvo.setUseLmtId(clientIp);
        lmtSvo.setUseLmtTpCd("07");
        // SMS 발송 제한 검사
        CustomerUseLmtRVO rvo = customerService.searchCustomerUseLmt(lmtSvo);

        if("0".equals(rvo.getUseLmtYn())) {
            if(svo.getAuthType().equals(WEB)) {
                log.info("WEB 회원");
                // 임의로 회원정보를 변경하여 생일 우회 인증 방지 -> Session 정보와 파라미터 id 비교
                if (!svo.getWebMmrId().equals(SessionUtil.getCstWebId())) {
                    throw new RestException(HttpStatus.BAD_REQUEST, "비정상적인 접근입니다.");
                }
                CustomerRVO customerRVO;
                try {
                    customerRVO = customerService.searchCustomer(svo.getWebMmrId());
                } catch (Exception e) {
                    log.error("아카마이 추가 인증 > 회원 정보 조회 중 오류가 발생했습니다. ::: {}", e.getMessage());
                    throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "추가 인증에 실패했습니다.");
                }

                if(customerRVO != null && customerRVO.getBirDate() != null) {
                    String birDate = customerRVO.getBirDate();
                    String month = birDate.substring(4, 6);
                    String day = birDate.substring(6, 8);

                    log.info("Ori month ::: {}", month);
                    log.info("Svo month ::: {}", svo.getBirthMonth());

                    log.info("Ori day ::: {}", day);
                    log.info("Svo day ::: {}", svo.getBirthDay());

                    // 생일 미일치
                    if(!month.equals(svo.getBirthMonth()) || !day.equals(svo.getBirthDay())) {
                        throw new RestException(HttpStatus.UNAUTHORIZED, "추가 인증에 실패했습니다.");
                    }
                } else {
                    log.error("아카마이 추가 인증 > 회원정보가 유효하지 않습니다.");
                    throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "추가 인증에 실패했습니다.");
                }
                // APP 환경 고객웹회원 새로운 디바이스 로그인 > 아카마이 생일 추가 인증 완료된 상태 > APP 인증 이력 저장
                if ("APP".equals(DeviceUtil.isAPP(req))) {
                    String uuid = getAppUUID(req);
                    if (!isEmpty(uuid)) {
                        AppUUIDAuthSVO appUUIDAuthSVO = new AppUUIDAuthSVO();

                        appUUIDAuthSVO.setWebMmrId(svo.getWebMmrId());
                        appUUIDAuthSVO.setCstId(SessionUtil.getWebCstid());
                        appUUIDAuthSVO.setAuthType(WEB);
                        appUUIDAuthSVO.setCstUuidVal(uuid);
                        OrderUtil.setLoginInfo(appUUIDAuthSVO);

                        try {
                            log.info("APP 환경 고객웹회원 새로운 디바이스 로그인 > 아카마이 생일 인증 완료된 상태 > APP 인증 이력 저장");
                            customerService.insertAppUUIDAuthInfo(appUUIDAuthSVO);
                        } catch (RestException e) {
                            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "고객 APP 인증이력 저장에 실패했습니다.");
                        }
                    }  else {
                        throw new RestException("유효하지 않은 APP UUID 입니다.");
                    }
                }
            } else if(svo.getAuthType().equals(SNS)) {
                log.info("SNS 회원");
                // 임의로 회원정보를 변경하여 생일 우회 인증 방지 -> Session 정보와 파라미터 id 비교
                if (!svo.getSnsUserId().equals(SessionUtil.getSnsLoginId())) {
                    throw new RestException(HttpStatus.BAD_REQUEST, "비정상적인 접근입니다.");
                }
                SocialLoginAppSVO socialLoginSVO = new SocialLoginAppSVO();
                socialLoginSVO.setSnsUsrId(svo.getSnsUserId());
                socialLoginSVO.setSnsTpCd(svo.getSnsTpCd());
                socialLoginSVO.setPrinfoSprnStorYn(YN_N);
                CustomerSnsLinkRVO resultRvo;

                if(isEmpty(svo.getAuthType())) {
                    throw new RestException(HttpStatus.BAD_REQUEST, "SNS 유형은 필수 값입니다.");
                }

                try {
                    resultRvo = snsAuthService.getCustomerSnsLink(socialLoginSVO);
                } catch (Exception e) {
                    log.error("아카마이 추가 인증 정보 조회 중 오류가 발생했습니다. ::: {}", e.getMessage());
                    throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "추가 인증에 실패했습니다.");
                }

                if(resultRvo != null && resultRvo.getBirthday() != null) {
                    String birDate = resultRvo.getBirthday();
                    String month = birDate.substring(4, 6);
                    String day = birDate.substring(6, 8);

                    // 생일 미일치
                    if(!month.equals(svo.getBirthMonth()) || !day.equals(svo.getBirthDay())) {
                        throw new RestException(HttpStatus.UNAUTHORIZED, "추가 인증에 실패했습니다.");
                    }
                } else {
                    log.error("아카마이 추가 인증 > 회원정보가 유효하지 않습니다.");
                    throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "추가 인증에 실패했습니다.");
                }
                // APP 환경 고객SNS회원 새로운 디바이스 로그인 > 아카마이 인증 완료된 상태 > APP 인증 이력 저장
                if ("APP".equals(DeviceUtil.isAPP(req))) {
                    String uuid = getAppUUID(req);
                    if (!isEmpty(uuid)) {
                        AppUUIDAuthSVO appUUIDAuthSVO = new AppUUIDAuthSVO();

                        appUUIDAuthSVO.setSnsUserId(svo.getSnsUserId());
                        appUUIDAuthSVO.setSnsTpCd(SessionUtil.getAuthSnsTpCd());
                        appUUIDAuthSVO.setCstId(SessionUtil.getSnsCstId());
                        appUUIDAuthSVO.setAuthType(SNS);
                        appUUIDAuthSVO.setCstUuidVal(uuid);
                        OrderUtil.setLoginInfo(appUUIDAuthSVO);

                        try {
                            log.info("APP 환경 고객SNS회원 새로운 디바이스 로그인 > 아카마이 생일 인증 완료된 상태 > APP 인증 이력 저장");
                            customerService.insertAppUUIDAuthInfo(appUUIDAuthSVO);
                        } catch (RestException e) {
                            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "고객 APP 인증이력 저장에 실패했습니다.");
                        }
                    } else {
                        throw new RestException("유효하지 않은 APP UUID 입니다.");
                    }
                }
            } else {
                throw new RestException("유효하지 않은 추가 인증 타입입니다.");
            }
        } else {
            throw new RestException(HttpStatus.BAD_REQUEST, "5분 동안 인증이 제한됩니다.");
        }
        
        return res;
    }

    /**
     * RequestHeader에서 UserAgent 내 UUID 값을 추출합니다.
     * APP 환경에서 로그인 한 경우 APP 고유 UUID를 추출하는 함수.
     * @param request
     * @return
     */
    public String getAppUUID(HttpServletRequest request)  {
        String userAgent = request.getHeader("user-agent");
        String uuid = null;

        if (userAgent != null) {
            for (String part : userAgent.split(";")) {
                part = part.trim();
                if (part.startsWith("uuid=")) {
                    uuid = part.substring("uuid=".length());
                    break;
                }
            }
        }
        return uuid;
    }

    public String getStaticUrl(HttpServletRequest req) {
        String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));
        String device = DeviceUtil.getDeviceTypeByOrigin(req);

        if (activeProfile.contentEquals("local")) {
            return "http://" +req.getServerName() + ":3000/custord"; //포트 필요없어질 시 제거
        } else {
            if(device.equals("EC")) {
                return webDomain + "/custord";
            } else {
                return mobileDomain + "/custord";
            }
        }
    }
}
