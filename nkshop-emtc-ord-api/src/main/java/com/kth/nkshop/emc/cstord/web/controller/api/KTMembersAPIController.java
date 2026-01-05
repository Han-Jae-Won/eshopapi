package com.kth.nkshop.emc.cstord.web.controller.api;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.cstord.web.service.KTMembersApiService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.ktm.KtMembersApiRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * KT 멤버스 WEB API 컨트롤러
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
@RestController
@RequestMapping(value = "/web/api/ktm")
@Api(value = "/web/api/ktm", description = "KT멤버스API")
public class KTMembersAPIController {

    @Autowired
    private KTMembersApiService ktMembersApiService;

    /**
     * KT 멤버스 제휴 등록
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "KT 멤버스 제휴 등록", notes = "KT 멤버스 제휴 등록합니다.", response = Boolean.class)
    @RequestMapping(value = "/auth/registKTMembersBzetInfo", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "제휴 등록 결과", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<Boolean> registKTMembersBzetInfo() throws RestException {
        return ktMembersApiService.registKTMembersBzetInfo();
    }

    /**
     * KT 멤버스 제휴 해지
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "KT 멤버스 제휴 해지", notes = "KT 멤버스 제휴 해지합니다.", response = Boolean.class)
    @RequestMapping(value = "/auth/withdrawKTMembersBzetInfo", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "제휴 해지 결과", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<Boolean> withdrawKTMembersBzetInfo() throws RestException {
        return ktMembersApiService.withdrawKTMembersBzetInfo();
    }

    /**
     * KT 멤버스 인앱 제휴 연동
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "KT 멤버스 인앱 제휴 연동", notes = "KT 멤버스 인앱 제휴 연동합니다.", response = RestResponse.class)
    @RequestMapping(value = "/ktMembersInAppLink", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "KT 멤버스 인앱 제휴 연동 결과", response = RestResponse.class)
    })
    public RestResponse<Void> ktMembersInAppLink(@RequestBody KtMembersApiRequest.AuthByMbrId svo) throws RestException {
        return ktMembersApiService.ktMembersInAppLink(svo);
    }
}
