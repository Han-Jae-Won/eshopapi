package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.ktm.KTMRVO;
import com.kth.nkshop.emtc.domain.cst.ktm.KtMembersApiRequest;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * KT 멤버스 연동 / 연동 해지 서비스 인터페이스
 *
 * @author jungmo
 * @version 1.0
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 7. 25.        jungmo      최초 생성
 * </pre>
 * @since 25. 7. 25.
 */
public interface KTMembersApiService {

    /**
     * KT 멤버스 연동
     * @return
     */
    RestResponse<Boolean> registKTMembersBzetInfo() throws RestException;

    /**
     * KT 멤버스 연동 해지
     * @return
     */
    RestResponse<Boolean> withdrawKTMembersBzetInfo() throws RestException;

    /**
     * KT 멤버십 계정 연동 정보 조회
     */
    RestResponse<CustomerSnsLinkRVO> getKtMembersLinkInfo(HttpServletRequest request, HttpServletResponse response, String emcParam, String redirectUrl) throws RestException;

    /**
     * KT 멤버십 계정 연동
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<Void> ktMembersInAppLink(KtMembersApiRequest.AuthByMbrId svo) throws RestException;

    /**
     * KT 멤버스 회원정보 조회 (MmrId)
     * @return
     */
    RestResponse<KTMRVO> getOwnerInfoByMbrId(KtMembersApiRequest.AuthByMbrId req) throws RestException;
}