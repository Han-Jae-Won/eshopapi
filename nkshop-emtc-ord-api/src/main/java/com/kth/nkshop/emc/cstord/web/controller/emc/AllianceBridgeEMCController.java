package com.kth.nkshop.emc.cstord.web.controller.emc;

/**
 * 페이북 제휴 관리 컨트롤러
 *
 * @author jungmo
 * @version 1.0
 * @see <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 8. 12.        jungmo      최초 생성
 * </pre>
 * @since 25. 8. 12.
 */

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.PayboocAes256Cipher;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.AllianceBridgeService;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.ProductService;
import com.kth.nkshop.emtc.domain.common.AllianceBridgeDetailSVO;
import com.kth.nkshop.emtc.domain.common.AllianceBridgeSVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginAppSVO;
import com.kth.nkshop.emtc.domain.cst.customer.PayboocInitRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/web/emc/bridge")
@Slf4j
public class AllianceBridgeEMCController {

    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    private PayboocAes256Cipher payboocAes256Cipher;

    @Autowired
    private ObjectMapper objectMapper;


    @Autowired
    private CustomerService customerService;

    @Autowired
    private AllianceBridgeService allianceBridgeService;

    private static final String CLS_CD = "ALNC";    // 분류 코드

    private static final String GRP_ID = "ALNC_PAYBOOC"; // 그룹ID

    private static final String BSC_INFO_ID = "payboocSpdpId";   // 기본 정보 ID

    private static final String SNS_TP_APP_PAYBOOC = "06";

    @RequestMapping(value = "/paybooc", method = RequestMethod.POST)
    public RestResponse<PayboocInitRVO> bridge(HttpServletResponse response, @Valid @RequestBody AllianceBridgeSVO svo) throws RestException {
        RestResponse<PayboocInitRVO> res = new RestResponse<>();
        res.setResultCode(HttpStatus.OK.toString());
        res.setResultMessage("정상적으로 처리되었습니다.");

        PayboocInitRVO rvo = new PayboocInitRVO();
        String redirectUrl = "";

        String spdpId = null;

        log.info("====================> 페이북 Bridge SVO ::: {}", svo);

        log.info("페이북코드 ::: {}", staticUrlManager.getPayboocWithCode());

        // 페이북인경우
        if (staticUrlManager.getPayboocWithCode().equals(svo.getAllianceCode())) {
            try {
                RestResponse<CommInfoRVO> codeRES = customerService.getCommInfoDetail(CLS_CD,GRP_ID,BSC_INFO_ID);

                if(codeRES != null && codeRES.getResultCode().equals(HttpStatus.OK.toString())) {
                    CommInfoRVO codeRVO = objectMapper.convertValue(codeRES.getData(), CommInfoRVO.class);

                    spdpId = codeRVO.getUsrDfnt1Val();
                }
                rvo.setSpdpId(spdpId);

                String replaceStr = null;
                if (StringUtil.isNotEmpty(svo.getUserInfo())) {
                    replaceStr = svo.getUserInfo().replaceAll("&quot;", "\\\"");
                }

                AllianceBridgeDetailSVO detailInfo = null;
                if (StringUtil.isNotEmpty(replaceStr)) {
                    detailInfo = objectMapper.readValue(replaceStr, AllianceBridgeDetailSVO.class);
                }

                if (StringUtil.isEmpty(detailInfo)) {
                    throw new RestException(HttpStatus.BAD_REQUEST, "KT알파쇼핑 연결이 원할하지 않습니다.");
                }

                // 복호화 처리
                AllianceBridgeDetailSVO decryptInfo = new AllianceBridgeDetailSVO();
                decryptInfo.setWithUserNo(payboocAes256Cipher.decrypt(detailInfo.getWithUserNo()));
                decryptInfo.setPhoneNo(payboocAes256Cipher.decrypt(detailInfo.getPhoneNo()));
                decryptInfo.setTarget(payboocAes256Cipher.decrypt(detailInfo.getTarget()));
                decryptInfo.setPrdId(payboocAes256Cipher.decrypt(detailInfo.getPrdId()));
                decryptInfo.setBirthday(payboocAes256Cipher.decrypt(detailInfo.getBirthday()));
                decryptInfo.setName(payboocAes256Cipher.decrypt(detailInfo.getName()));
                decryptInfo.setGender(payboocAes256Cipher.decrypt(detailInfo.getGender()));

                log.info(">>>>>>>>페이북 복호화 decryptInfo:{}", decryptInfo);
                // 회원조회
                SocialLoginAppSVO snsSVO = new SocialLoginAppSVO();
                snsSVO.setSnsTpCd(SNS_TP_APP_PAYBOOC);
                snsSVO.setSnsUsrId(decryptInfo.getWithUserNo());
                CustomerSnsLinkRVO snsRVO = customerService.getCustomerSnsLink(snsSVO);

                if (snsRVO != null && StringUtil.isNotEmpty(snsRVO.getCstId())) {
                    allianceBridgeService.createLoginInfo(response, snsRVO);
                }else{
                    // 가입된 회원이 없으면 고객정보넘기기
                    rvo.setUserInfo(replaceStr);
                }

                rvo.setAllianceCode(svo.getAllianceCode());
                if ("PRD".equals(decryptInfo.getTarget())) {
                    // 이동할 위치가 상품상세
                    CommonUtil.setCookie(response, "PAYBOOCMONEYPAYYN", "Y", -1);
                    redirectUrl = "/display/alliance/product/"+decryptInfo.getPrdId();
                } else if ("PLAN".equals(decryptInfo.getTarget())){
                    // 이동할 위치가 기획전
                    redirectUrl = "/display/specialplan/alliance/detail?spdpId="+spdpId;
                }

                if (StringUtil.isEmpty(redirectUrl)) {
                    throw new RestException(HttpStatus.BAD_REQUEST, "KT알파쇼핑 연결이 원할하지 않습니다.");
                }

                CommonUtil.setCookie(response, "ALLIANCECODE", svo.getAllianceCode(), -1);

                rvo.setTarget(decryptInfo.getTarget());
                rvo.setRedirectUrl(redirectUrl);

            } catch(Exception e) {
                log.error("페이북 브릿지 페이지 에러:{} ", e.getMessage());
                throw new RestException(HttpStatus.BAD_REQUEST, "KT알파쇼핑 연결이 원할하지 않습니다.");
            }
        }

        if (StringUtil.isEmpty(redirectUrl)) {
            log.error("페이북 브릿지 페이지 에러 - redirectUrl empty");
            throw new RestException(HttpStatus.BAD_REQUEST, "KT알파쇼핑 연결이 원할하지 않습니다.");
        }

        res.setData(rvo);

        return res;
    }
}
