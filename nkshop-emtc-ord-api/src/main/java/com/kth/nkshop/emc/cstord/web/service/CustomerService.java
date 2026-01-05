/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emc.cstord.web.service;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginAppSVO;
import com.kth.nkshop.emtc.domain.cst.customer.*;
import com.kth.nkshop.emtc.domain.cst.mail.MailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerInfoUpdateSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerRMRKRVO;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.product.RecentProductSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionPasswordCmpnRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanBzetRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanBzetSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentListWIthoutTemplateSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserIdAvaliableSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserIntegrationTargetUserSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserPasswordResetSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserRVO;

/**
 * [class 설명]
 *
 * @author jojosale99
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.05    jojosale99        최초작성
 *      </pre>
 * @since 2019.03.05
 */
public interface CustomerService {

    /**
     * @param customerSvo
     * @return
     * @throws RestException 
     */
    RestResponse<CustomerRVO> getCustomer(CustomerFindCstIdSVO customerSvo) throws RestException;

    /**
     * @param webId
     * @return
     * @throws RestException
     */
    CustomerRVO searchCustomer(String webId) throws RestException;

    /**
     * @param webId
     * @return
     * @throws RestException
     */
    CustomerRVO searchCustomer2(String webId) throws RestException;

    /**
     * @param phoneNO
     * @return
     */
    Boolean msgSend(String phoneNO) throws RestException;

    /**
     * @param phoneNO
     * @return
     */
    Boolean msgSendNotiTalk(String phoneNO) throws RestException;

    /**
     * @param customerFindSVO
     * @return
     * @throws RestException
     */
    List<CustomerFindRVO> findCustomerId(CustomerFindSVO customerFindSVO) throws RestException;

    /**
     * @param customerFindSVO
     * @return
     * @throws RestException
     */
    List<CustomerFindRVO> findCustomerIdForWithdrawal(CustomerFindSVO customerFindSVO) throws RestException;

    /**
     * 통합회원정보 조회 By CI (탈퇴포함)
     * @param customerFindSVO
     * @return
     * @throws RestException
     */
    List<CustomerFindRVO> findCustomerByCiForWithdrawal(CustomerFindSVO customerFindSVO) throws RestException;

    /**
     * 통합회원정보 조회 By CI
     * @param customerFindSVO
     * @return
     * @throws RestException
     */
    CustomerFindRVO findCustomerByCi(CustomerFindSVO customerFindSVO) throws RestException;

    /**
     * @param customerJoinSVO
     * @return
     * @throws RestException
     */
    String joinCustomer(@Valid CustomerJoinSVO customerJoinSVO) throws RestException;

    /**
     * @param customerDeleteSVO
     * @return
     */
    Boolean withdrawalSave(@Valid CustomerDeleteSVO customerDeleteSVO) throws RestException;

    /**
     * @return
     */
    List<CustomerRMRKRVO> searchCustomerRMRK() throws RestException;

    /**
     * @param a
     * @return
     * @throws RestException
     */
    List<CustomerFindRVO> idMasking(List<CustomerFindRVO> a);

    /**
     * @param listRvo
     * @return
     */
    Boolean checkWtw(List<CustomerFindRVO> listRvo);

    /**
     * @param customerPCSVO
     * @return
     * @throws RestException
     */
    RestResponse<?> updatePassword(@Valid CustomerPasswordChangeSVO customerPCSVO, HttpServletRequest request, HttpServletResponse response)
            throws RestException;

    /**
     * @param customerPCSVO
     * @return
     * @throws RestException
     */
    RestResponse<?> updateSaPassword(@Valid CustomerSettopPasswordSVO customerSPSVO)
            throws RestException;

    /**
     * @param customerRVO
     * @return
     * @throws RestException
     */
    RestResponse<?> noChangePassword(CustomerSVO customerSVO, HttpServletRequest request, HttpServletResponse response) throws RestException;

    RestResponse<Boolean> changePasswordModifyDtm(CustomerSVO customerSVO) throws RestException;

    /**
     * @param customerPCSVO
     * @return
     * @throws RestException
     */
    RestResponse<?> resetPassword(@Valid CustomerPasswordResetSVO customerPCSVO)
            throws RestException;

    /**
     * @param customerJoinSVO
     * @return
     * @throws RestException
     */
    Boolean combineJoin(@Valid CustomerJoinSVO customerJoinSVO) throws RestException;

    /**
     * @param svo
     * @return
     * @throws RestException
     */
    Map<String, List<ClauseRVO>> getClauseList(@Valid ClauseListSVO svo) throws RestException;

    /**
     * @param svo
     * @return
     * @throws RestException
     */
    Map<String, List<ClauseRVO>> getClauseListByTerms() throws RestException;

    /**
     * @param clusDtlClsfCd
     * @param dmTpCd
     * @return
     * @throws RestException
     */
    Map<String, List<ClauseRVO>> getClauseListByTerms(String clusDtlClsfCd, String dmTpCd) throws RestException;

    /**
     * @return
     * @throws RestException
     */
    Map<String, List<ClauseRVO>> getClauseListByInfo() throws RestException;

    /**
     * @param customerPasswordSVO
     * @return
     * @throws RestException
     */
    Boolean verifyPassword(CustomerPasswordSVO customerPasswordSVO) throws RestException;

    /**
     *
     * @param cstId
     * @param recentProductSVOList
     * @return
     * @throws RestException
     */
    boolean addRecentProduct(String cstId, List<RecentProductSVO> recentProductSVOList) throws RestException;

    /**
     * @param customerChnageNameSVO
     * @return
     * @throws RestException
     */
    RestResponse<?> updateCstName(@Valid CustomerInfoUpdateSVO customerChnageNameSVO, CustomerRVO custRVO) throws RestException;

    /**
     * @param CustomerSVO
     * @return
     * @throws RestException
     */
    RestResponse<?> updateIpinCiNo(@Valid CustomerSVO customerSVO) throws RestException;

    /**
     * @param cstRestoreSVO
     * @return
     * @throws RestException
     */
    RestResponse<?> restoreCustomerInfo(CustomerRestoreSVO cstRestoreSVO) throws RestException;

    /**
     * @param webId
     * @return
     * @throws RestException
     */
    CustomerRVO searchCustomerByCstId(String cstId) throws RestException;
    CustomerRVO searchCustomerByCstId(CustomerSnsLinkRVO rvo) throws RestException;

    /**
     * @param customerJoinSVO
     * @return
     * @throws RestException
     */
    String joinSNSCustomer(@Valid CustomerSNSJoinSVO customerJoinSVO) throws RestException;

    /**
     * @param svo
     * @return
     * @throws RestException
     */
    int checkPassword(CustomerPasswordSVO svo) throws RestException;

    /**
     * @param rvo
     * @return
     */
    String isLockCutomer(CustomerRVO rvo) throws RestException;

    /**
     * @param customerFindSVO
     * @return
     * @throws RestException
     */
    List<CustomerFindRVO> findCustomerTvMemDormantCheck(CustomerFindSVO customerFindSVO) throws RestException;



    /**
     * @param cstId
     * @return
     */
    boolean updateAdultYn(String cstId) throws RestException;

	List<CustomerRVO> searchCustomerList(String webId) throws RestException;

	List<CustomerRVO> searchCustomerListByWebId(String webId) throws RestException;

	Boolean msgAppDown(String phoneNo) throws RestException;

	RestResponse<?> mergeSaid(@Valid SaidUpdateSVO svo) throws RestException;

	CustomerRVO findCustomer(CustomerFindCstIdSVO svo) throws RestException;

	List<CustomerFindRVO> findPhoneNo(String phoneNo) throws RestException;

	Boolean combineJoinSns(@Valid CustomerSNSJoinSVO svo) throws RestException;

	RestResponse<?> searchBlockCustomer(CustomerSVO svo) throws RestException;

	RestResponse<?> insertCustomerNickName(CustomerNickNameSVO svo) throws RestException;

	RestResponse<?> checkNickName(CustomerNickNameSVO svo) throws RestException;

	CustomerUseLmtRVO searchCustomerUseLmt(CustomerUseLmtSVO svo) throws RestException;

	CustomerAuthEmailRVO searchEmailAuthCustomer(CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException;

	RestResponse<?> updateCustEmailAuthYn(CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException;

	RestResponse<?> updateUseEmailAuthYn(CustomerAuthEmailSVO customerAuthEmailSVO) throws RestException;

	RestResponse<?> updateCustIDChange(CustomerAuthEmailSVO svo) throws RestException;

	RestResponse<?> updateCustEmailChange(CustomerAuthEmailSVO svo) throws RestException;

	RestResponse<?> updateNickName(CustomerNickNameSVO svo) throws RestException;

	List<CustomerRVO> searchCustomerEmailList(String email) throws RestException;

	RestResponse<?> deleteNickName(CustomerNickNameSVO svo) throws RestException;

	CustomerRVO checkDupCustomMailAuth(String email) throws RestException;

	CustomerRVO getEmailAuthInfo(MailSVO mailSVO) throws RestException;

	RestResponse<?> upadteChangeUniPassNum(CustomerSVO svo) throws RestException;

	RestResponse<?> deleteChangeUniPassNum(CustomerSVO svo) throws RestException;

	RestResponse<?> uniPassNumCheck(CustomerSVO svo) throws RestException;

	RestResponse<?> updateTvMobilePassword(CustomerSettopPasswordSVO customerSPSVO) throws RestException;

    List<CustomerRVO> searchCustomerTv(CustomerTvSVO   customerTvSVO) throws RestException;

    int searchTvPwCnt(CustomerTvSVO svo) throws RestException;

    CustomerRVO searchInvldCustomer(CustomerSVO svo) throws RestException;

    RestResponse<?> chkAge15(CustomerSVO cstId) throws RestException;

    CustomerRVO searchCstLevel(CustomerSVO svo) throws RestException;

    CustomerRVO searchFrcCstLevel(CustomerSVO svo) throws RestException;

    boolean checkEmployee(String cstId) throws RestException;

    RestResponse<?> validPassword(String webMmrId, String password);

    CustomerKtGrp3rdInfAgRVO searchKtGrp3rdInfAg(String ipinCiNo) throws RestException;

    CustomerRVO searchBzetCstLvl(CustomerSVO svo) throws RestException;

    boolean insertBzetCstGdD(CustomerSVO svo) throws RestException;

    SpecialplanBzetRVO provideBzetGrade(SpecialplanBzetSVO svo) throws RestException;

    public DisplayCornerRVO getLayerBanner(DisplayCornerContentListWIthoutTemplateSVO svo) throws RestException;

    CustomerRVO searchAppCrdErrYN(CustomerSVO svo) throws RestException;

    PromotionPasswordCmpnRVO getPromotionPasswordCmpnInfo() throws RestException;

    boolean hasCoupon(ProvideCouponSVO svo);

    List<CustomerRVO> searchDLGCustomerList(String cstId) throws RestException;

    /**
     * @param CustomerChangeBirthDaySVO
     * @return
     * @throws RestException
     */
    RestResponse<?> updateBirthDay(@Valid CustomerChangeBirthDaySVO customerCBSVO, HttpServletRequest request, HttpServletResponse response)
            throws RestException;

    RestResponse<?> updateWebMmrId(@Valid CustomerChangeWebMmrIdSVO customerWMISVO, HttpServletRequest request, HttpServletResponse response)  throws RestException;

    RestResponse<?> updateEmail(@Valid CustomerAuthEmailSVO customerEmailSVO, HttpServletRequest request, HttpServletResponse response)  throws RestException;

    RestResponse<?>  sendJoinSms(CustomerJoinSVO svo) throws RestException;

    RestResponse<?>  sendSnsJoinSms(CustomerJoinSVO svo) throws RestException;

    Boolean withdrawalSaveByAlliance(@Valid CustomerDeleteSVO customerDeleteSVO) throws RestException;
    
    Boolean orderLimitCustomerChk(CustomerSVO svo) throws RestException;

    RestResponse<CustomerIntegrationCheckRVO> integrationLoginCheck(CustomerIntegrationCheckSVO svo) throws RestException;

    RestResponse<CustomerIntegrationCheckRVO> integrationLoginMergeCheck(CustomerIntegrationLoginCheckSVO svo) throws RestException;

    RestResponse<CustomerIntegrationCheckRVO> integrationMergeCheck(CustomerFindSVO svo) throws RestException;

    RestResponse<Boolean> reAuth(CustomerFindSVO svo) throws RestException;

    List<GiftiShowUserRVO> getIntegratedInfoList(GiftiShowUserIntegrationTargetUserSVO svo) throws RestException;

    Boolean idAvailableCheck(GiftiShowUserIdAvaliableSVO svo) throws RestException;

    RestResponse<CustomerIntegrationInfoRVO> makeIntegratedInfoList(CustomerFindSVO svo) throws RestException;

    RestResponse<String> memberIntegration(MemberIntegrationSVO svo) throws RestException;

    RestResponse<Boolean> adultAuthCheck() throws RestException;

    RestResponse<Boolean> pwdChange(GiftiShowUserPasswordResetSVO svo) throws RestException;

    RestResponse<CommInfoRVO> commInfoDetail(String clsCdId, String cdGrpId, String cdVal) throws RestException;

    CustomerSnsLinkRVO getCustomerSnsLink(SocialLoginAppSVO svo) throws RestException;

    Boolean updatePersonalInfo(CustomerSVO svo) throws RestException;

    RestResponse<CommInfoRVO> getCommInfoDetail(String clsCdId, String cdGrpId, String cdVal) throws RestException;

    RestResponse<CustomerOrdRcntRcrdRVO> getRecentOrderPerformance(String cstId) throws RestException;

    /**
     * APP 로그인 디바이스 UUID 검증
     * @param svo
     * @return
     * @throws RestException
     */
    Boolean checkRequireAuthByAppUUID(AppUUIDAuthSVO svo) throws RestException;

    /**
     * 추가 인증 완료 APP 로그인 디바이스 UUID 저장
     *
     * @param svo
     * @return
     * @throws RestException
     */
    boolean insertAppUUIDAuthInfo(AppUUIDAuthSVO svo) throws RestException;

    /**
     * 전시공통 약관 html 불러오기
     *
     * @param svo
     * @return
     * @throws RestException
     */
    CommInfoRVO getCommInfoWithHtml(String clsCdId, String cdGrpId, String cdVal)throws RestException;

    /**
     * 기프티쇼 이용약관 동의 대상 조회
     *
     * @param dlgCstId
     * @return
     * @throws RestException
     */
    RestResponse<String> giftiShowTermsTarget(String dlgCstId) throws RestException;

    /**
     * 기프티쇼 이용약관 동의
     *
     * @param cstId
     * @return
     * @throws RestException
     */
    RestResponse<String> giftiShowTermsAgree(String cstId) throws RestException;

    /**
     * 로그인 로그 등록
     * @param webMmrId
     * @param autoLogin
     * @param successYn
     */
    void writeLoginLog(String webMmrId, String autoLogin, String successYn);
}