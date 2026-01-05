package com.kth.nkshop.emc.cstord.web.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.JwtUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.UserInfoService;
import com.kth.nkshop.emc.cstord.web.service.AllianceBridgeService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import javax.servlet.http.HttpServletResponse;
import java.io.UnsupportedEncodingException;

/**
 * 제휴 브릿지 서비스
 *
 * @author jungmo
 * @version 1.0
 * @see <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 8. 15.        jungmo      최초 생성
 * </pre>
 * @since 25. 8. 15.
 */
@Service
@Slf4j
public class AllianceBridgeServiceImpl implements AllianceBridgeService {

    @Autowired
    private RestUtil restUtil;

    @Autowired
    private JwtUtil jwtUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String custordApiUrl;

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /* Api 호출 URL */
    @Value("${api.dsp.url}")
    private String dspApiUrl;

    @Override
    public void createLoginInfo(HttpServletResponse res, CustomerSnsLinkRVO rvo) throws UnsupportedEncodingException, RestException {
        Long        now         = System.currentTimeMillis();
        String[]    arrAuth     = {"USER"};
        CustomerRVO customerRVO = new CustomerRVO();

        try {
            CustomerFindCstIdSVO customerSVO         = new CustomerFindCstIdSVO();
            customerSVO.setCstId(rvo.getCstId());

            RestResponse<CustomerRVO> restResponse = ((ResponseEntity<RestResponse<CustomerRVO>>) restUtil.sendPOSTRestFul(custordApiUrl + "/customer/searchCustomerByCstId", customerSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                customerRVO = objectMapper.convertValue(restResponse.getData(), CustomerRVO.class);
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

        String webMmrId = rvo.getCstId();
        String cstNm = (StringUtils.isEmpty(customerRVO.getCustNm())) ? customerRVO.getCustEngNm() : customerRVO.getCustNm();

        String refreshToken = jwtUtil.makeRefreshToken(rvo.getCstId(), arrAuth, cstNm, webMmrId, customerRVO.getCngMblEchTelNo(), rvo.getSnsTpCd(), true, "", "", "", rvo.getUmmrYn());
        String accessToken = jwtUtil.makeAccessToken(refreshToken, "");

        CommonUtil.setCookie(res, "nkat", accessToken, -1);
        CommonUtil.setCookie(res, "nkrt", refreshToken, -1);
        CommonUtil.setCookie(res, "autoLogin", "Y", -1);
        CommonUtil.setCookie(res, "tokenRefreshFlag", "Y", -1);

        SessionUtil.setCstNm(customerRVO.getCustNm());
        SessionUtil.setCstGdTpCd(customerRVO.getCustLevelTpCd());
        SessionUtil.setCstId(rvo.getCstId());
        SessionUtil.setCstWebId(webMmrId);
        SessionUtil.setCstCertYn(customerRVO.getCustCertYn());
        SessionUtil.setCstClsfCd(customerRVO.getCstClsfCd());
        SessionUtil.setCstPhone(customerRVO.getPhoneNo());
        SessionUtil.setSmsRcvYn(customerRVO.getSmsReceiveYn());
        SessionUtil.setExempTpCd(customerRVO.getExempTpCd());
        SessionUtil.setEmYn(customerRVO.getEmYn());
        SessionUtil.setCstPstnTpCd(customerRVO.getCustPositionTpCd());
        SessionUtil.setCstEmail(customerRVO.getCustEmail());
        SessionUtil.setAdltCrtfYn(customerRVO.getAdltCrtfYn());
        SessionUtil.setAdltCrtfDtm(customerRVO.getAdltCrtfDtm());
        SessionUtil.setCustDormantTpCd(customerRVO.getCustDormantTpCd());

        log.info(">>>>> cst_id ({}) , CstGdTpCd ({})", SessionUtil.getCstId() , SessionUtil.getCstGdTpCd());

        log.info(">>>>> createLoginInfo webMmrId({}), cstId ({}), asIsSnsJoinYn ({}), fitCollYn ({})", customerRVO.getWebMmrId(), rvo.getCstId(), customerRVO.getAsIsSnsJoinYn(), rvo.getFitCollYn());
        /* WebId가 없는 경우는 sns 회원 가입 or 핏콜 서비스 이용 시 앱카드로 로그인 */
        if (StringUtils.isEmpty(customerRVO.getWebMmrId()) || rvo.getCstId().equals(customerRVO.getWebMmrId())
                || (!StringUtils.isEmpty(customerRVO.getAsIsSnsJoinYn()) && "Y".equals(customerRVO.getAsIsSnsJoinYn()))
                || (!StringUtils.isEmpty(rvo.getFitCollYn()) && rvo.getFitCollYn().equalsIgnoreCase("Y"))) {
            SessionUtil.setSnsJoinYn("Y");
            SessionUtil.setSnsLoginYn("Y");
            setLoginType(rvo.getSnsTpCd());
        }
        log.info(">>>>> createLoginInfo Session snsLoginYn ({}), Session snsTpCd ({})", SessionUtil.getSnsLoginYn(), SessionUtil.getSnsTpcd());

        if(!StringUtils.isEmpty(customerRVO.getCstClsfCd())) {
            if(CodeConstants.EXPO_MMR_CLSF_CD_003.equals(customerRVO.getCstClsfCd()) && CodeConstants.YN_Y.equals(customerRVO.getEmYn())) {
                SessionUtil.setCstClsfCd("099");	// 노출회원유형 : 임직원 + 15요금제회원
            }else {
                SessionUtil.setCstClsfCd(customerRVO.getCstClsfCd());
            }
        } else {
            SessionUtil.setCstClsfCd("001");
        }
        SessionUtil.setLoginNoYn(customerRVO.getLoginNoYn());

        if (SessionUtil.getCheckAdltCrtf()) {
            SessionUtil.setAdltCrtfFlag("Y");
        } else {
            SessionUtil.setAdltCrtfFlag("N");
        }

        /* 마케팅 수신동의 여부 */
        SessionUtil.setMktAgreeYn(customerRVO.getMktAgreeYn());

        /* KSHOPSR-1654 GA 적용 */
        SessionUtil.setJnDate(DateUtil.format(customerRVO.getInstDtm(),"yyyyMMdd"));
        // 고객등록매체
        SessionUtil.setInstMda(customerRVO.getInstprId());
        // 고객최근접속일
        SessionUtil.setRcntCnncDtm(customerRVO.getRcntCnncDtm());
        // 고객로그인여부
        SessionUtil.setLgnYn("Y");
        // 고객연령대
        SessionUtil.setAgrde(customerRVO.getBirDate());
        // 고객성별
        SessionUtil.setGnrTpCd(customerRVO.getGnrTpCd());
        // 고객등급명
        SessionUtil.setCstGdTpCdNm(customerRVO.getCustLevelTpNm());

        // 제휴 등급 관련 - sns 로그인쪽 넣음
        SessionUtil.setAllBzetNm(customerRVO.getAllBzetNm());
        SessionUtil.setBzetLvYn(customerRVO.getBzetLvYn());
        SessionUtil.setBzetLvClDtmYn(customerRVO.getBzetLvClDtmYn());
        SessionUtil.setCstGdApDate(customerRVO.getCstGdApDate() != null ? DateUtil.format(customerRVO.getCstGdApDate(),"yyyyMMddHHmmss") : "");  // 고객등급적용일자

        // 고객ID(암호화)
        SessionUtil.setEncCstId(passwordEncoder.encode(customerRVO.getCustId()));

        // 맞춤형추천상품혜택 수신여부
        SessionUtil.setRmdPrdRcvYn(customerRVO.getRmdPrdRcvYn());

        /* KSHOPSR-10190 이메일 수신동의여부 추가 */
        SessionUtil.setEmailRcvYn(customerRVO.getGdncEmailRcvYn());
        SessionUtil.setPushEmailYn(customerRVO.getPushEmailYn());
        SessionUtil.setTelRcvYn(customerRVO.getTelRcvYn());

        try {
            // 로그인 이력 추가
            userInfoService.insertCustomerLoginHistory(rvo.getCstId());
        } catch (Exception e) {
            log.error("Login History {}",e.getMessage());
        }
    }

    @Override
    public void setLoginType(String snsLoginType) {
        if (!StringUtils.isEmpty(snsLoginType)) {
            SessionUtil.setSnsLoginType(snsLoginType);
            SessionUtil.setSnsTpcd(snsLoginType);
        }
    }
}
