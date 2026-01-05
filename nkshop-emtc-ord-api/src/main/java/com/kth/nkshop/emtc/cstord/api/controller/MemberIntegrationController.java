package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.MemberIntegrationService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerIntegrationCheckRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerIntegrationCheckSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerIntegrationLoginCheckSVO;
import com.kth.nkshop.emtc.domain.cst.customer.MemberIntegrationSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowAddressRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowDefaultSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMappingStatusChangeSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowOnetoOneRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserFindIdSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserIdAvaliableSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserIntegrationTargetUserSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserJoinOutRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserMappingSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserPasswordResetSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserRVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * KT알파쇼핑,기프티쇼 회원통합 컨트롤러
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
@RestController
@RequestMapping(value = "/api/memberIntegration")
@Api(value = "/api/memberIntegration", description = "회원통합")
@Slf4j
public class MemberIntegrationController {

    @Autowired
    MemberIntegrationService memberIntegrationService;

    /**
     * 회원 통합
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원 통합", notes = "회원통합을 처리합니다.",  response = RestResponse.class)
    @RequestMapping(value = "/", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "회원통합결과",  response = RestResponse.class)})
    @ResponseBody
    public RestResponse<String> memberIntegration(@Valid @RequestBody MemberIntegrationSVO svo) throws RestException{
        return memberIntegrationService.memberIntegration(svo);
    }

    /**
     *  회원통합 인증 확인
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원통합 인증 확인", notes = "회원통합 인증을 확인합니다.", response = CustomerIntegrationCheckRVO.class)
    @RequestMapping(value = "/integrationLoginCheck", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "회원통합 인증 확인 결과", response = CustomerIntegrationCheckRVO.class)})
    @ResponseBody
    public RestResponse<CustomerIntegrationCheckRVO> integrationLoginCheck(@Valid @RequestBody CustomerIntegrationCheckSVO svo) throws RestException {
        return memberIntegrationService.integrationLoginCheck(svo);
    }

    /**
     *  본인인증 후 로그인 정보 교차 검증
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "본인인증 후 로그인 정보 교차 검증", notes = "본인인증 후 로그인 정보를 교차 검증합니다.", response = CustomerIntegrationCheckRVO.class)
    @RequestMapping(value = "/integrationLoginMergeCheck", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "본인인증 후 로그인 정보 교차 검증", response = CustomerIntegrationCheckRVO.class)})
    @ResponseBody
    public RestResponse<CustomerIntegrationCheckRVO> integrationLoginMergeCheck(@Valid @RequestBody CustomerIntegrationLoginCheckSVO svo) throws RestException {
        return memberIntegrationService.integrationLoginMergeCheck(svo);
    }

    /**
     *  본인인증 후 회원통합 인증 확인
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "본인인증 후 회원통합 인증 확인", notes = "본인인증 후 회원통합 인증 확인을 합니다.", response = CustomerIntegrationCheckRVO.class)
    @RequestMapping(value = "/integrationMergeCheck", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "본인인증 후 회원통합 인증 확인 결과", response = CustomerIntegrationCheckRVO.class)})
    @ResponseBody
    public RestResponse<CustomerIntegrationCheckRVO> integrationMergeCheck(@Valid @RequestBody CustomerFindSVO svo) throws RestException {
        return memberIntegrationService.integrationMergeCheck(svo);
    }

    /**
     * 회원 통합
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "통합회원 재인증", notes = "통합회원 재인증을 처리합니다.", response = Boolean.class)
    @RequestMapping(value = "/reAuth", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "통합회원 재인증 결과", response = Boolean.class)})
    @ResponseBody
    public RestResponse<Boolean> reAuth(@Valid @RequestBody CustomerFindSVO svo) throws RestException{
        return memberIntegrationService.reAuth(svo);
    }

    /**
     * 아이디 중복 체크
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "아이디 중복 체크", notes = "아이디 중복 체크를 합니다.", response = RestResponse.class)
    @RequestMapping(value = "/idDuplicateCheck", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "아이디 중복 체크", response = RestResponse.class)})
    @ResponseBody
    public RestResponse<String> idDuplicateCheck(@Valid @RequestBody GiftiShowUserFindIdSVO svo) throws RestException {
        return memberIntegrationService.giftiShowFindId(svo);
    }

    /**
     * 비밀번호 재설정
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "비밀번호 재설정", notes = "비밀번호 재설정을 합니다.", response = Boolean.class)
    @RequestMapping(value = "/pwdChange", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "비밀번호 재설정 결과", response = Boolean.class)})
    @ResponseBody
    public RestResponse<Boolean> pwdChange(@Valid @RequestBody GiftiShowUserPasswordResetSVO svo) throws RestException {
        return memberIntegrationService.giftiShowPwdChange(svo);
    }

    /**
     * 아이디 사용 가능여부 체크
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "아이디 사용 가능여부 체크", notes = "아이디 사용 가능여부를 체크합니다.", response = Boolean.class)
    @RequestMapping(value = "/idAvailableCheck", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "아이디 사용 가능여부", response = Boolean.class)})
    @ResponseBody
    public RestResponse<Boolean> idAvailableCheck(@Valid @RequestBody GiftiShowUserIdAvaliableSVO svo) throws RestException {
        return memberIntegrationService.giftiShowIdAvailableCheck(svo);
    }

    /**
     * 통합대상 회원 정보 목록 조회
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "통합대상 회원 정보 목록 조회", notes = "통합대상 회원 정보 목록을 조회합니다.", response = GiftiShowUserRVO.class)
    @RequestMapping(value = "/integratedInfoList", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "통합대상 회원 정보 목록 조회결과", response = GiftiShowUserRVO.class)})
    @ResponseBody
    public RestResponse<GiftiShowUserRVO> giftiShowIntegratedInfoList(@Valid @RequestBody GiftiShowUserIntegrationTargetUserSVO svo) throws RestException {
        return memberIntegrationService.giftiShowIntegratedInfoList(svo);
    }

    /**
     * 주소록 조회
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "주소록 조회", notes = "주소록을 조회합니다", response = GiftiShowAddressRVO.class)
    @RequestMapping(value = "/addrList", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "주소록 조회결과", response = GiftiShowAddressRVO.class)})
    @ResponseBody
    public RestResponse<GiftiShowAddressRVO> giftiShowAddrList(@Valid @RequestBody GiftiShowDefaultSVO svo) throws RestException {
        return memberIntegrationService.giftiShowAddrList(svo);
    }

    /**
     * 1:1 문의 내역 조회
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "1:1 문의 내역 조회", notes = "1:1 문의 내역을 조회합니다.", response = GiftiShowOnetoOneRVO.class)
    @RequestMapping(value = "/oneToOneList", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "1:1 문의 내역 조회결과", response = GiftiShowOnetoOneRVO.class)})
    @ResponseBody
    public RestResponse<GiftiShowOnetoOneRVO> giftiShowOneToOneList(@Valid @RequestBody GiftiShowDefaultSVO svo) throws RestException {
        return memberIntegrationService.giftiShowOneToOneList(svo);
    }

    /**
     * 통합 고객정보 목록 연동
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "통합 고객정보 목록 연동", notes = "통합 고객정보 목록을 연동합니다.", response = RestResponse.class)
    @RequestMapping(value = "/userMappingInfo", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "통합 고객정보 목록 연동결과", response = RestResponse.class)})
    @ResponseBody
    public RestResponse<Void> giftiShowUserMappingInfo(@Valid @RequestBody GiftiShowUserMappingSVO svo) throws RestException {
        return memberIntegrationService.giftiShowUserMappingInfo(svo);
    }

    /**
     * 통합 고객 탈퇴/탈퇴취소 연동
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "통합 고객 탈퇴/탈퇴취소 연동", notes = "통합 고객 탈퇴/탈퇴취소를 연동합니다.", response = RestResponse.class)
    @RequestMapping(value = "/userMappingStateChange", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "통합 고객 탈퇴/탈퇴취소 연동결과", response = RestResponse.class)})
    @ResponseBody
    public RestResponse<Void> giftiShowUserMappingStateChange(@Valid @RequestBody GiftiShowMappingStatusChangeSVO svo) throws RestException {
        return memberIntegrationService.giftiShowUserMappingStateChange(svo);
    }

    /**
     * 기프티쇼 가입 가능 여부 조회
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "기프티쇼 가입 가능 여부 조회", notes = "기프티쇼 가입 가능 여부를 조회합니다.", response = RestResponse.class)
    @RequestMapping(value = "/userJoinOut", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "기프티쇼 가입 가능 여부 및 탈퇴일자", response = RestResponse.class)})
    @ResponseBody
    public RestResponse<GiftiShowUserJoinOutRVO> giftiShowUserJoinOut(@Valid @RequestBody GiftiShowUserIntegrationTargetUserSVO svo) throws RestException {
        return memberIntegrationService.giftiShowUserJoinOut(svo);
    }
}
