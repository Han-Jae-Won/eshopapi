package com.kth.nkshop.emc.cstord.web.service.impl;

import static com.kth.nkshop.emc.cstord.web.util.ServletUtil.getOriginHeader;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.KCBService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.KCBOtpCheckRVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBOtpCheckSVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBSmsSendRVO;
import com.kth.nkshop.emtc.domain.cst.auth.KCBSmsSendSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import static net.logstash.logback.encoder.org.apache.commons.lang3.ObjectUtils.isEmpty;

/**
 * KCB API 호출용 서비스
 *
 * @author jungmo
 * @version 1.0
 * @see <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 6. 14.        jungmo      최초 생성
 * </pre>
 * @since 25. 6. 14.
 */
@Service
@Log4j2
public class KCBServiceImpl implements KCBService {

    @Autowired
    CustomerService customerService;

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public RestResponse<KCBSmsSendRVO> smsSend(KCBSmsSendSVO svo) throws RestException {
        RestResponse<KCBSmsSendRVO> rvo = null;

        try {
            rvo = ((ResponseEntity<RestResponse<KCBSmsSendRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/kcb/smsSend", svo, RestResponse.class, getOriginHeader())).getBody();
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
    public RestResponse<KCBOtpCheckRVO> otpCheck(KCBOtpCheckSVO svo) throws RestException {
        RestResponse<KCBOtpCheckRVO> res = null;

        /**
         * 본인인증이면 인증완료여부 초기화
         * > 아이디 찾기에서 본인인증 성공 -> 실패 후 비밀번호 재설정의 본인인증이 생략되는 케이스 방지
         */
        if(svo.getRqstCausCd() == null || svo.getRqstCausCd().equals("00")) {
            SessionUtil.setSelfCertificationYn(null);
            SessionUtil.setGuestCstId(null);
        }

        try {
            res = ((ResponseEntity<RestResponse<KCBOtpCheckRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/kcb/otpCheck", svo, RestResponse.class, getOriginHeader())).getBody();

            if(res != null) {
                if(res.getResultCode().equals("200")) {
                    String json = objectMapper.writeValueAsString(res.getData());
                    Map<String, String> map = objectMapper.readValue(json, new TypeReference<Map<String, String>>() {});

                    if(map != null) {
                        // 인증에 성공했을 경우, Session에 CI 저장 (본인인증 후, 필요시점까지만)
                        if(!isEmpty(map.get("ci"))) {
                            // 본인인증 인 경우 인증 후 세션 업데이트
                            if(svo.getRqstCausCd() == null || svo.getRqstCausCd().equals("00")) {
                                SessionUtil.setApCi(map.get("ci"));
                                SessionUtil.setSelfCertificationYn("Y");
                                SessionUtil.setCstNm(map.get("userName"));
                                SessionUtil.setCrtftelno(map.get("userPhone"));
                                SessionUtil.setBirthdate(map.get("birthDate"));

                                if(map.get("sexCd").equals("M")) {
                                    SessionUtil.setGnrTpCd("1");
                                } else {
                                    SessionUtil.setGnrTpCd("2");
                                }
                            }
                            if(SessionUtil.getCstId() != null) {
                                CustomerRVO custRVO = customerService.searchCustomerByCstId(SessionUtil.getCstId());

                                String gnrTpCd = "";

                                if(map.get("sexCd").equals("M")) {
                                    gnrTpCd = "1";
                                } else {
                                    gnrTpCd = "2";
                                }

                                // 페이북은 성별이 9로 저장되므로 패스 (탈퇴시에도 9로 변경됨)
                                if ((map.get("userName").equals(custRVO.getCustNm()) ||
                                        map.get("userName").equals(custRVO.getCustEngNm()))
                                        && map.get("userPhone").equals(custRVO.getPhoneNo())
                                        && map.get("birthDate").equals(custRVO.getBirDate())
                                        && (custRVO.getGnrTpCd().equals("9") || gnrTpCd.equals(custRVO.getGnrTpCd()))) {
                                    // 생년월일 파싱
                                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
                                    LocalDate birthDate = LocalDate.parse(map.get("birthDate"), formatter);

                                    // 오늘 날짜
                                    LocalDate today = LocalDate.now();

                                    // 나이 계산
                                    int age = Period.between(birthDate, today).getYears();

                                    // 19세 이상이면 성인인증여부 갱신
                                    if(age >= 19) {
                                        // 성인 인증 여부 갱신
                                        if(!customerService.updateAdultYn(SessionUtil.getCstId())) {
                                            throw new RestException("성인인증 중 오류가 발생했습니다.");
                                        }
                                    }
                                } else {
                                    // 성인인증 인 경우 인증정보가 다르면 인증 실패
                                    if(svo.getRqstCausCd() != null && svo.getRqstCausCd().equals("01")) {
                                        throw new RestException("인증정보가 기존 회원정보와 일치하지 않습니다.");
                                    }
                                }
                            }
                        }
                    }
                    
                    /* KSHOPSR-19077 KCB인증 개인정보 노출 수정 */
                    KCBOtpCheckRVO kcbOtpChkRVO = new KCBOtpCheckRVO();
                    kcbOtpChkRVO.setRsltCd(map.get("rsltCd"));
                    kcbOtpChkRVO.setRsltMsg(map.get("rsltMsg"));
                    res.setData(kcbOtpChkRVO);
                }
            }
        }catch (RestException e) {
            throw e;
        }catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return res;
    }
}
