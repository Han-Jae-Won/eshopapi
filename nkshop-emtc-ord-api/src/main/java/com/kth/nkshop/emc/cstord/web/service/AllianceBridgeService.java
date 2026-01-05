package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletResponse;
import java.io.UnsupportedEncodingException;

/**
 * 제휴 브릿지 서비스
 *
 * @author jungmo
 * @version 1.0
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 8. 15.        jungmo      최초 생성
 * </pre>
 * @since 25. 8. 15.
 */
public interface AllianceBridgeService {

    void setLoginType(String type);

    void createLoginInfo(HttpServletResponse res, CustomerSnsLinkRVO rvo) throws UnsupportedEncodingException, RestException;
}