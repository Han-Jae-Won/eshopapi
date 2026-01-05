package com.kth.nkshop.emc.cstord.web.controller.emc;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.cstord.web.service.KTMembersApiService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 제휴 인입 케이스 처리 컨트롤러
 *
 * @author jungmo
 * @version 1.0
 * @see <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 7. 30.        jungmo      최초 생성
 * </pre>
 * @since 25. 7. 30.
 */
@RestController
@RequestMapping("/web/emc/bzet")
@Api(value = "/web/emc/bzet", description = "KT멤버십 연동 처리")
@Slf4j
public class BzetEMCController {

    @Autowired
    private KTMembersApiService ktMembersApiService;

    @ApiOperation(value = "KT멤버십 계정 연동 정보 조회", notes = "KT멤버십 계정 연동 정보를 조회합니다", response = CustomerSnsLinkRVO.class)
    @RequestMapping(value = "/ktMembersLoginChack")
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과", response = CustomerSnsLinkRVO.class)})
    public RestResponse<CustomerSnsLinkRVO> ktMembersLoginChack(
            HttpServletRequest request, HttpServletResponse response,
            @RequestParam(value = "emcParam", required = true, defaultValue = "false") String emcParam,
            @RequestParam(value = "redirectUrl", required = true, defaultValue = "false") String redirectUrl
    ) throws RestException {
        return ktMembersApiService.getKtMembersLinkInfo(request, response, emcParam, redirectUrl);
    }
}
