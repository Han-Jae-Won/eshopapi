package com.kth.nkshop.emc.cstord.web.service.impl;

import static com.kth.nkshop.emc.cstord.web.util.ServletUtil.getOriginHeader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.KTMembersApiService;
import com.kth.nkshop.emc.cstord.web.service.SnsAuthService;
import com.kth.nkshop.emc.cstord.web.util.KTMembersUtil;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginAppSVO;
import com.kth.nkshop.emtc.domain.cst.ktm.KTMRVO;
import com.kth.nkshop.emtc.domain.cst.ktm.KTMembersInAppRVO;
import com.kth.nkshop.emtc.domain.cst.ktm.KtMembersApiRequest;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

import static com.kth.nkshop.emc.common.util.StringUtil.isEmpty;

/**
 * KT 멤버스 제휴 연동 / 연동 해지 서비스
 *
 * @author jungmo
 * @version 1.0
 * @see <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 7. 25.        jungmo      최초 생성
 * </pre>
 * @since 25. 7. 25.
 */
@Service
@Slf4j
public class KTMembersApiServiceImpl implements KTMembersApiService {

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    @Autowired
    private SnsAuthService snsAuthService;

    @Autowired
    private KTMembersUtil ktMembersUtil;

    private static final String KTMEMBERS_SNS_TP_CD = "07";

    @Value("${ktmembers.inapp.alliancecode}")
    private String alliancecode;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CustomerService customerService;

    private static final String CLS_CD = "ALNC";    // 분류 코드

    private static final String GRP_ID = "ALNC_KT_MB"; // 그룹ID

    private static final String BSC_INFO_ID = "ktmSpdpId";   // 기본 정보 ID

    @Override
    public RestResponse<Boolean> registKTMembersBzetInfo() throws RestException {
        RestResponse<Boolean> rvo;
        try {
            rvo = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/ktm/registKTMembersBzetInfo", null, RestResponse.class, getOriginHeader())).getBody();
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
    public RestResponse<Boolean> withdrawKTMembersBzetInfo() throws RestException {
        RestResponse<Boolean> rvo;
        try {
            rvo = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/ktm/withdrawKTMembersBzetInfo", null, RestResponse.class, getOriginHeader())).getBody();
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
    public RestResponse<CustomerSnsLinkRVO> getKtMembersLinkInfo(HttpServletRequest request, HttpServletResponse response, String emcParam, String redirectUrl) throws RestException {
        RestResponse<CustomerSnsLinkRVO> res = new RestResponse<CustomerSnsLinkRVO>();
        KTMembersInAppRVO paramSvo = new KTMembersInAppRVO();
        CustomerSnsLinkRVO rvo  = null;
        res.setResultCode(HttpStatus.OK.toString());
        res.setResultMessage("정상적으로 처리되었습니다.");

        /**
         * KT 인입 파라미터 복호화
         */
        try {
            String encryptTxt = emcParam.replace(" ", "+");
            String decrypts = ktMembersUtil.decrypt(encryptTxt);
            log.info("[getKtMembersLinkInfo] decrypts: {}",decrypts);

            if(!isEmpty(decrypts)) {
                try {
                    String[] pairs = decrypts.split("&");
                    Map<String, String> paramMap = new HashMap<>();

                    for (String pair : pairs) {
                        String[] keyValue = pair.split("=", 2);
                        if (keyValue.length == 2) {
                            String key = URLDecoder.decode(keyValue[0], "UTF-8");
                            String value = URLDecoder.decode(keyValue[1], "UTF-8");
                            paramMap.put(key, value);
                        }
                    }

                    paramSvo.setCreditId(paramMap.get("kt_credtid"));
                    // 회원정보 수정의 KT멤버십 연동과 동기화를 위해 첫자리는 제거
                    paramSvo.setMbrId(paramMap.get("kt_mbrid").substring(1));
                    paramSvo.setExpTime(paramMap.get("expTime"));

                } catch(Exception e) {
                    throw new RestException(e.getMessage());
                }
            } else {
                throw new RestException("KT 멤버십 복호화 결과가 없습니다.");
            }
        } catch (Exception e) {
            log.error("[getKtMembersLinkInfo] KTMembership decrypt Error ::: {}", e);
            throw new RestException("[getKtMembersLinkInfo] KT 멤버십 파라미터 복호화 중 오류가 발생했습니다. ::: {}",e.getMessage());
        }

        /**
         * KT 맴버스 회원정보 등록확인
         */
        try{
            // 조회 결과가 있을 경우, KT알파에 등록되어있는지 확인
            SocialLoginAppSVO socialLoginRVO = new SocialLoginAppSVO();
            socialLoginRVO.setSnsTpCd(KTMEMBERS_SNS_TP_CD);
            socialLoginRVO.setSnsUsrId(paramSvo.getMbrId());
            rvo = snsAuthService.getCustomerSnsLink(socialLoginRVO);

            if(rvo != null && rvo.getCstId() != null) {
                log.info("[getKtMembersLinkInfo] cstInfo exists ::: {}", rvo);

                // CI가 있을 경우, 세션에 저장 -> 이 후 통합회원 검증 시 사용
                if(!isEmpty(rvo.getCi())) {
                    SessionUtil.setApCi(rvo.getCi());
                }

                rvo.setSnsUsrId(paramSvo.getMbrId());
                rvo.setSnsTpCd(null);

                snsAuthService.createLoginInfo(response, rvo);
            } else {
                // KT 멤버스 미가입 회원이면 SNS_ID 만 반환
                rvo = new CustomerSnsLinkRVO();
                rvo.setSnsUsrId(paramSvo.getMbrId());
            }
        } catch (Exception e) {
            log.error("[getKtMembersLinkInfo] KTMembership findMember Error ::: {}", e);
            throw new RestException("KT 멤버십 회원여부 조회 중 오류가 발생했습니다. ::: {}",e.getMessage());
        }

        try {
            // CommonUtil.setCookie(response, "ALLIANCECODE", alliancecode, -1);

            RestResponse<CommInfoRVO> codeRES = customerService.getCommInfoDetail(CLS_CD,GRP_ID,BSC_INFO_ID);

            if(codeRES != null && codeRES.getResultCode().equals(HttpStatus.OK.toString())) {
                CommInfoRVO codeRVO = objectMapper.convertValue(codeRES.getData(), CommInfoRVO.class);

                rvo.setSpdpId(codeRVO.getUsrDfnt1Val());
            }
        }  catch (Exception e) {
            log.error("[getKtMembersLinkInfo] KTMembership find findBzetCode Error ::: {}", e);
            throw new RestException("KT 멤버십 제휴코드 등록 중 오류가 발생했습니다. ::: {}",e.getMessage());
        }

        res.setData(rvo);

        return res;
    }

    /**
     * KT 멤버십 계정 연동
     * @param svo
     * @return
     * @throws RestException
     */
    public RestResponse<Void> ktMembersInAppLink(KtMembersApiRequest.AuthByMbrId svo) throws RestException {
        RestResponse<Void> res;
        try {
            res = ((ResponseEntity<RestResponse<Void>>) restUtil.sendPOSTRestFul(ordApiUrl + "/ktm/ktMembersInAppLink" ,svo, RestResponse.class, getOriginHeader())).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return res;
    }

    @Override
    public RestResponse<KTMRVO> getOwnerInfoByMbrId(KtMembersApiRequest.AuthByMbrId req) throws RestException {
        RestResponse<KTMRVO> res;
        try {
            res = ((ResponseEntity<RestResponse<KTMRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/ktm/getOwnerInfoByMbrId", req, RestResponse.class, getOriginHeader())).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return res;
    }
}
