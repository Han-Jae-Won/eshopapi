package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.KTMembersService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.ktm.KTMRVO;
import com.kth.nkshop.emtc.domain.cst.ktm.KtMembersApiRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * KT멤버스 API 제공
 *
 * @author jungmo
 * @since 25. 5. 25.
 * @version 1.0
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 5. 25.        jungmo      최초 생성
 * </pre>
 */
@RestController
@RequestMapping(value = "/api/ktm")
@Api(value = "/api/ktm", description = "KT멤버스")
@Slf4j
public class KTMembersController {
    @Autowired
    private KTMembersService ktmService;

    /**
     * KT 멤버스 제휴정보 연동
     *
     * @return
     * @throws RestException
     */
    @ResponseBody
    @RequestMapping(value = "/registKTMembersBzetInfo", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "요청 성공")})
    public RestResponse<Boolean> registKTMembersBzetInfo() throws RestException {
        return ktmService.registKTMembersBzetInfo();
    }

    /**
     * KT 멤버스 제휴정보 연동 해지
     *
     * @return
     * @throws RestException
     */
    @ResponseBody
    @RequestMapping(value = "/withdrawKTMembersBzetInfo", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "요청 성공")})
    public RestResponse<Boolean> withdrawKTMembersBzetInfo() throws RestException {
        return ktmService.withdrawKTMembersBzetInfo();
    }

    /**
     *  KT 멤버스 인앱 연동
     */
    @ResponseBody
    @RequestMapping(value = "/ktMembersInAppLink", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "요청 성공")})
    public RestResponse<Void> ktMembersInAppLink(@RequestBody KtMembersApiRequest.AuthByMbrId kmcSVO) throws RestException {
        return ktmService.ktMembersInAppLink(kmcSVO);
    }
    /**
     * KT 가상고객번호 조회 (IPIN)
     *
     * @param kmcSVO
     * @return
     * @throws RestException
     */
    @ResponseBody
    @RequestMapping(value = "/getVirNumberByIpin", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "요청 성공")})
    public RestResponse<KTMRVO> getVirNumberByIpin(@RequestBody KtMembersApiRequest.AuthByIpin kmcSVO) throws RestException {
        try {
            KTMRVO ktmRVO = ktmService.getVirNumberByIpin(kmcSVO);

            RestResponse<KTMRVO> restResponse = new RestResponse<KTMRVO>();
            restResponse.setResultCode("200");
            restResponse.setResultMessage("요청이 성공했습니다.");
            restResponse.setData(ktmRVO);

            return restResponse;
        } catch (RestException e) {
            log.error("KT 멤버십 API 호출 중 오류가 발생했습니다. ::: {}",e.getMessage());
            throw new RestException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            log.error("KT 멤버십 API 호출 중 오류가 발생했습니다. ::: {}",e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오류가 발생했습니다.");
        }
    }

    /**
     * KT 프로필정보 조회 (MbrId)
     *
     * @param kmcSVO
     * @return
     * @throws RestException
     */
    @ResponseBody
    @RequestMapping(value = "/getOwnerInfoByMbrId", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "요청 성공")})
    public RestResponse<KTMRVO> getOwnerInfoByMbrId(@RequestBody KtMembersApiRequest.AuthByMbrId kmcSVO) throws RestException {
        try {
            KTMRVO ktmRVO = ktmService.getOwnerInfoByMbrId(kmcSVO);

            RestResponse<KTMRVO> restResponse = new RestResponse<KTMRVO>();
            restResponse.setResultCode("200");
            restResponse.setResultMessage("요청이 성공했습니다.");
            restResponse.setData(ktmRVO);

            return restResponse;
        } catch (RestException e) {
            log.error("KT 멤버십 API 호출 중 오류가 발생했습니다. ::: {}",e.getMessage());
            throw new RestException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            log.error("KT 멤버십 API 호출 중 오류가 발생했습니다. ::: {}",e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오류가 발생했습니다.");
        }
    }

    /**
     * KT 프로필정보 조회 (CredentialId)
     *
     * @param kmcSVO
     * @return
     * @throws RestException
     */
    @ResponseBody
    @RequestMapping(value = "/getOwnerInfoByCredentialId", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "요청 성공")})
    public RestResponse<KTMRVO> getOwnerInfoByCredentialId(@RequestBody KtMembersApiRequest.AuthByCredentialId kmcSVO) throws RestException {
        try {
            KTMRVO ktmRVO = ktmService.getOwnerInfoByCredentialId(kmcSVO);

            RestResponse<KTMRVO> restResponse = new RestResponse<KTMRVO>();
            restResponse.setResultCode("200");
            restResponse.setResultMessage("요청이 성공했습니다.");
            restResponse.setData(ktmRVO);

            return restResponse;
        } catch (RestException e) {
            log.error("KT 멤버십 API 호출 중 오류가 발생했습니다. ::: {}",e.getMessage());
            throw new RestException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            log.error("KT 멤버십 API 호출 중 오류가 발생했습니다. ::: {}",e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오류가 발생했습니다.");
        }
    }

    /**
     * KT 멤버십 포인트 조회
     *
     * @param kmcSVO
     * @return
     * @throws RestException
     */
    @ResponseBody
    @RequestMapping(value = "/getPointBalance", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "요청 성공")})
    public RestResponse<KTMRVO> getPointBalance(@RequestBody KtMembersApiRequest.FindPoint kmcSVO) throws RestException {
        try {
            KTMRVO ktmRVO = ktmService.getPointBalance(kmcSVO);

            RestResponse<KTMRVO> restResponse = new RestResponse<KTMRVO>();
            restResponse.setResultCode("200");
            restResponse.setResultMessage("요청이 성공했습니다.");
            restResponse.setData(ktmRVO);

            return restResponse;
        } catch (RestException e) {
            log.error("KT 멤버십 API 호출 중 오류가 발생했습니다. ::: {}",e.getMessage());
            throw new RestException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            log.error("KT 멤버십 API 호출 중 오류가 발생했습니다. ::: {}",e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오류가 발생했습니다.");
        }
    }

    /**
     * KT 멤버십 포인트 사용
     *
     * @param kmcSVO
     * @return
     * @throws RestException
     */
    @ResponseBody
    @RequestMapping(value = "/usePoints", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "요청 성공")})
    public RestResponse<KTMRVO> usePoints(@RequestBody KtMembersApiRequest.UsePoint kmcSVO) throws RestException {
        KTMRVO ktmRVO = new KTMRVO();
        try {
            ktmRVO = ktmService.usePoints(kmcSVO);

            RestResponse<KTMRVO> restResponse = new RestResponse<KTMRVO>();
            restResponse.setResultCode("200");
            restResponse.setResultMessage("요청이 성공했습니다.");
            restResponse.setData(ktmRVO);

            return restResponse;
        } catch (RestException e) {
            log.error("KT 멤버십 API 호출 중 오류가 발생했습니다. ::: {}",e.getMessage());
            throw new RestException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            log.error("KT 멤버십 API 호출 중 오류가 발생했습니다. ::: {}",e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오류가 발생했습니다.");
        }
    }

    /**
     * KT 멤버십 포인트 사용 취소
     *
     * @param kmcSVO
     * @return
     * @throws RestException
     */
    @ResponseBody
    @RequestMapping(value = "/cancelPointUsage", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "요청 성공")})
    public RestResponse<KTMRVO> cancelPointUsage(@RequestBody KtMembersApiRequest.CancelPoint kmcSVO) throws RestException {
        KTMRVO ktmRVO = new KTMRVO();
        try {
            ktmRVO = ktmService.cancelPointUsage(kmcSVO);

            RestResponse<KTMRVO> restResponse = new RestResponse<KTMRVO>();
            restResponse.setResultCode("200");
            restResponse.setResultMessage("요청이 성공했습니다.");
            restResponse.setData(ktmRVO);

            return restResponse;
        } catch (RestException e) {
            log.error("KT 멤버십 API 호출 중 오류가 발생했습니다. ::: {}",e.getMessage());
            throw new RestException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            log.error("KT 멤버십 API 호출 중 오류가 발생했습니다. ::: {}",e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오류가 발생했습니다.");
        }
    }
}
