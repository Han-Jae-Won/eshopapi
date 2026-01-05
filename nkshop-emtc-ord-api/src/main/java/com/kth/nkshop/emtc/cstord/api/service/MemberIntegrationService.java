package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerIntegrationCheckRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerIntegrationCheckSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerIntegrationLoginCheckSVO;
import com.kth.nkshop.emtc.domain.cst.customer.MemberIntegrationSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowAddressRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowDefaultSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowLogSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMappingStatusChangeSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowOnetoOneRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserFindIdSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserIdAvaliableSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserIntegrationTargetUserSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserJoinOutRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserLoginFailInitSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserMappingSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserPasswordResetSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserSVO;

/**
 * KT알파쇼핑,기프티쇼 회원통합 서비스 인터페이스
 *
 * @author jungmo
 * @version 1.0
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 6. 17.        jungmo      최초 생성
 * </pre>
 * @since 25. 6. 17.
 */
public interface MemberIntegrationService {

    /**
     * 회원 통합
     * > 신규 또는 미통합 회원을 통합회원으로 전환한다.
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<String> memberIntegration(MemberIntegrationSVO svo) throws RestException;

    /**
     * 로그인 시 회원통합 인증 확인
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<CustomerIntegrationCheckRVO> integrationLoginCheck(CustomerIntegrationCheckSVO svo) throws RestException;

    /**
     *  본인인증 후 로그인 정보 교차 검증
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<CustomerIntegrationCheckRVO> integrationLoginMergeCheck(CustomerIntegrationLoginCheckSVO svo) throws RestException;

    /**
     * 본인인증 후 회원통합 인증 확인
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<CustomerIntegrationCheckRVO> integrationMergeCheck(CustomerFindSVO svo) throws RestException;

    /**
     * 통합회원 재인증
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<Boolean> reAuth(CustomerFindSVO svo) throws RestException;

    /**
     * 아이디/비밀번호 로그인 인증
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<GiftiShowUserRVO> giftiShowLoginAuth(GiftiShowUserSVO svo) throws RestException;

    /**
     * 로그인 실패 횟수 초기화 처리
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<Boolean> giftiShowLoginFailCntInit(GiftiShowUserLoginFailInitSVO svo) throws RestException;

    /**
     * 아이디 찾기
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<String> giftiShowFindId(GiftiShowUserFindIdSVO svo) throws RestException;

    /**
     * 비밀번호 재 설정
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<Boolean> giftiShowPwdChange(GiftiShowUserPasswordResetSVO svo) throws RestException;

    /**
     * 아이디 사용 가능 여부 조회
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<Boolean> giftiShowIdAvailableCheck(GiftiShowUserIdAvaliableSVO svo) throws RestException;


    /**
     * 통합대상 회원 정보 목록 조회
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<GiftiShowUserRVO> giftiShowIntegratedInfoList(GiftiShowUserIntegrationTargetUserSVO svo) throws RestException;

    /**
     * 주소록 조회
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<GiftiShowAddressRVO> giftiShowAddrList(GiftiShowDefaultSVO svo) throws RestException;

    /**
     * 1:1 문의 내역 조회
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<GiftiShowOnetoOneRVO> giftiShowOneToOneList(GiftiShowDefaultSVO svo) throws RestException;

    /**
     * 통합 고객정보 목록 연동
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<Void> giftiShowUserMappingInfo(GiftiShowUserMappingSVO svo) throws RestException;

    /**
     * 통합 고객 탈퇴/탈퇴취소 연동
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<Void> giftiShowUserMappingStateChange(GiftiShowMappingStatusChangeSVO svo) throws RestException;

    /**
     * 통합 포인트 이관
     * @param pay
     * @throws RestException
     */
    void integrateAndTransferPoints(MypageOrderPayRVO pay) throws RestException;

    /**
     * 기프티쇼 가입 가능 여부 조회
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<GiftiShowUserJoinOutRVO> giftiShowUserJoinOut(GiftiShowUserIntegrationTargetUserSVO svo) throws RestException;

    /**
     * 기쇼 오류 로그 저장
     * @param logSVO
     * @param errorMessage
     */
    void insertGftsErrorLog(GiftiShowLogSVO logSVO, String errorMessage);
}