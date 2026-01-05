package com.kth.nkshop.emc.cstord.web.service.impl;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.cstord.web.service.AkamaiService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.util.Map;

/**
 * 아카마이 추가 인증 처리 서비스
 *
 * @author jungmo
 * @version 1.0
 * @see <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 8. 7.        jungmo      최초 생성
 * </pre>
 * @since 25. 8. 7.
 */
@Service
@Slf4j
public class AkamaiServiceImpl implements AkamaiService {

    @Autowired
    RestTemplate restTemplate;

    /* Api 호출 URL */
    @Value("${api.bo.url}")
    private String boApiUrl;

    @Value("${web.mobile.domain}")
    private String mobileDomain;
    
    /**
     * @param phoneNO
     * @return
     */
    @Override
    public Boolean msgSend(String phoneNO, String nksid, String procId) throws RestException {

        boolean status      = false;
        Map<String, Object> resultMap;

        log.info("msgSend start");

        if (CommonUtil.nvl(phoneNO).contentEquals("")) {
            return false;
        }

        try {
        	String encNksid = URLEncoder.encode(URLEncoder.encode(nksid, "UTF-8"), "UTF-8");
            MultiValueMap<String, Object> mvMap = new LinkedMultiValueMap<String, Object>();
            String url = mobileDomain + "/custord/customer/addCrtf/url/confirm?token=" + encNksid;
            
            String msg = "고객님의 소중한 정보를 보호하기 위해, 본인 확인을 진행합니다.\n" +
                    "안전한 서비스 이용을 위해 아래 링크를 눌러 주세요.\n" +
                    "\n" +
                    "(링크 유효시간 : 2분)\n" +
                    url + "\n" +
                    "\n" +
                    "※ 본인이 요청한 인증이 아니라면, 개인정보 보호를 위해 즉시 비밀번호를 변경해 주세요.";

            mvMap.add("BSC_SN_TP_CD",    "00");
            mvMap.add("MSG_TMPL_SEQ",    "1190");               // 인증 문자 메시지 템플릿
            mvMap.add("MSG_TMPL_NM",     "URL 인증 SMS 발송");
            mvMap.add("CALLBACK",        "18998869");
            mvMap.add("DST_STD_REF_VAL", "");
            mvMap.add("PHONE",           phoneNO);
            mvMap.add("MSG",             msg);
            mvMap.add("INSTPR_ID",       procId);
            mvMap.add("MDFPR_ID",        procId);

            log.info("msgSend REQ phoneNO : {} mvMap : {}", phoneNO, mvMap);

            resultMap = restTemplate.postForObject(boApiUrl + "/message/workMsgSend", mvMap, Map.class);

            log.info("msgSend RES phoneNO : {} resultMap : {}", phoneNO, resultMap != null ? resultMap.toString() : "null");

            log.info("msgSend end");
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return status;
    }
}
