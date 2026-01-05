package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.ktm.KTMRVO;
import com.kth.nkshop.emtc.domain.cst.ktm.KtMembersApiRequest;

/**
 * KT 멤버스 서비스
 *
 * @author jungmo
 * @since 25. 5. 25.
 * @version 1.0
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 5. 25.        jungmo      최초 생성
 * </pre>
 */
public interface KTMembersService {

    /**
     * KT 멤버스 제휴 연동
     * @return
     */
    public RestResponse<Boolean> registKTMembersBzetInfo() throws RestException;

    /**
     * KT 멤버스 제휴 연동 해지
     * @return
     */
    public RestResponse<Boolean> withdrawKTMembersBzetInfo() throws RestException;

    /**
     * KT 멤버스 계정 연동
     * @return
     * @throws RestException
     */
    public RestResponse<Void> ktMembersInAppLink(KtMembersApiRequest.AuthByMbrId svo) throws RestException;
    /**
     * KT 가상주민번호 조회 (IPIN)
     * @param req
     * @return
     */
    public KTMRVO getVirNumberByIpin(KtMembersApiRequest.AuthByIpin req) throws RestException;

    /**
     * KT 회원 프로필 정보 조회 (MbrId)
     * @param req
     * @return
     */
    public KTMRVO getOwnerInfoByMbrId(KtMembersApiRequest.AuthByMbrId req) throws RestException;

    /**
     * KT 회원 프로필 정보 조회 (CredentialId)
     * @param req
     * @return
     */
    public KTMRVO getOwnerInfoByCredentialId(KtMembersApiRequest.AuthByCredentialId req) throws RestException;

    /**
     * 사용가능한 KT 멤버십 포인트 조회
     * @param req
     * @return
     */
    public KTMRVO getPointBalance(KtMembersApiRequest.FindPoint req) throws RestException;

    /**
     * KT 멤버십 포인트 사용
     * @param req
     * @return
     */
    public KTMRVO usePoints(KtMembersApiRequest.UsePoint req) throws RestException;

    /**
     * KT 멤버십 포인트 사용 취소
     * @param req
     * @return
     */
    public KTMRVO cancelPointUsage(KtMembersApiRequest.CancelPoint req) throws RestException;
}