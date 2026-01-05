/**
 * [KShopping] version [1.0.0]
 *
 *  Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 *  This is a proprietary software of kth corp, and you may not use this file except in
 *  compliance with license agreement with kth corp. Any redistribution or use of this
 *  software, with or without modification shall be strictly prohibited without prior written
 *  approval of kth corp, and the copyright notice above does not evidence any actual or
 *  intended publication of such software.
 *
 */

package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import com.kth.nkshop.emtc.domain.cst.customer.*;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerInfoUpdateSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerRMRKRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerRMRKSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * [class 설명]
 *
 * @author pecman
 * @since 2018. 12. 27.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 27.    pecman        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface CustomerMapper {
    CustomerRVO searchCustomer(CustomerSVO customerSVO);
    List<CustomerRVO> searchCustomerList(CustomerSVO customerSVO);
    List<CustomerRVO> searchCustomerListByWebId(CustomerSVO customerSVO);
    CustomerReceptionRVO searchCustomerReception(CustomerReceptionSVO customerSVO);
    CustomerReceptionRVO getCustomerReceptionForMessage(CustomerReceptionSVO customerSVO);
    int updateCustomerToken(CustomerTokenSaveSVO customerTokenSaveSVO);
    CustomerTokenRVO searchCustomerToken(CustomerTokenSVO customerTokenSVO);

    /**
     * @param customerJoinSVO
     */
    void insertJoinCustomerMtr(CustomerJoinSVO customerJoinSVO);
    /**
     * @param customerJoinSVO
     */
    void insertJoinCustomerDtl(CustomerJoinSVO customerJoinSVO);
    /**
     * @param customerJoinSVO
     */
    void insertJoinCustomerEtcDtl(CustomerJoinSVO customerJoinSVO);
    /**
     * @param customerPCSVO
     */
    void updatePassword(CustomerPasswordChangeSVO customerPCSVO);
    /**
     * @param customerJoinSVO
     */
    /**
     * @param customerFindSVO
     * @return
     */
    List<CustomerFindRVO> findCustomerId(@Valid CustomerFindSVO customerFindSVO);
    /**
     * @param customerFindSVO
     * @return
     */
    List<CustomerFindRVO> findCustomerIdForWithdrawal(@Valid CustomerFindSVO customerFindSVO);

	/**
	 * 통합회원정보 조회 by CI (탈퇴포함)
	 * @param customerFindSVO
	 * @return
	 */
	List<CustomerFindRVO> findCustomerByCiForWithdrawal(CustomerFindSVO customerFindSVO);

	/**
	 * 통합회원정보 조회 by CI
	 * @param customerFindSVO
	 * @return
	 */
	CustomerFindRVO findCustomerByCi(CustomerFindSVO customerFindSVO);
    /**
     * @param customerFindSVO
     * @return
     */
    List<CustomerFindRVO> findCustomerTvMemDormantCheck(@Valid CustomerFindSVO customerFindSVO);
    /**
     * @param customerFindSVO
     * @return
     */
    List<CustomerFindRVO> findCustomerIdForWithdrawalForSns(@Valid CustomerFindSVO customerFindSVO);
    /**
     * @param custTelSVO
     */
    void insertJoinCustomerTelno(CustomerTelNoSVO custTelSVO);
    /**
     * @param custTelSVO
     */
    void deleteCustomerTelno(CustomerTelNoSVO custTelSVO);
    /**
     * @param svo
     */
    void updateErrCnt(@Valid CustomerPwdErrSVO svo);
    /**
     * @param svo
     * @return
     */
    int deleteCustomerInfo(@Valid CustomerDeleteSVO svo);
    /**
     * @param svo
     * @return
     */
    List<CustomerRVO> searchDLGCustomerList(String dlgCstId);

    /**
     * @param customerRMRKSVO
     * @return
     */
    List<CustomerRMRKRVO> searchCustomerRMRK(@Valid CustomerRMRKSVO customerRMRKSVO);

	/**
	 * 비밀번호 변경일자 갱신
	 * @param customerSVO
	 * @return
	 */
	int updatePasswordModifyDtm(CustomerSVO customerSVO);
    /**
     * @param customerSVO
     * @return
     */
    int updatePassword(CustomerSVO customerSVO);
    /**
     * 셋탑 ID 해지 철회.
     * @param saidupdateSVO
     * @return
     */
    int updateSaWtwYn(SaidUpdateSVO saidupdateSVO);
    /**
     * @param customerSVO
     * @return
     */
    int updateSaPassword(CustomerSettopPasswordSVO customerSPSVO);
    /**
     * @param customerSVO
     * @return
     */
    int noChangePassword(CustomerSVO customerSVO);
    /**
     * @param svo
     * @return
     */
    int updatePassword(CustomerPasswordResetSVO svo);
    /**
     * @param customerJoinSVO
     */
    void updateJoinCustomerMtr(@Valid CustomerJoinSVO customerJoinSVO);
    /**
     * @param customerJoinSVO
     */
    void updateJoinCustomerDtl(@Valid CustomerJoinSVO customerJoinSVO);
    /**
     * @return
     */
    List<CustomerGradeRVO> searchCustomerGrade();
    /**
     * @param svo
     * @return
     */
    int getOrderCount(CustomerDeleteSVO svo);
    /**
     * @param svo
     * @return
     */
    int getCounselCount(CustomerDeleteSVO svo);
    /**
     * @param svo
     * @return
     */
    int getCstSCount(CustomerDeleteSVO svo);

    CustomerGradeStandardRVO searchGradeStandard(GradeBenefitSVO svo);
    /**
     * @return
     */
    CustomerGradeStandardRVO searchGradeStandardAll();
    /**
     * @param customerChnageNameSVO
     * @return
     */
    int updateCstName(CustomerInfoUpdateSVO customerChnageNameSVO);
    /**
     * @param customerChnageNameSVO
     * @return
     */
    int updateIpinCiNo(CustomerSVO customerSVO);
    /**
     * @param cstRestoreSVO
     * @return
     */
    int updateOrdCstOrdPrstS(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     */
    void deleteOrdCstOrdPrstSB(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     * @return
     */
    int updateOrdCstCrtfD(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     */
    void deleteOrdCstCrtfDB(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     * @return
     */
    int updateOrdCstCrcDB(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     */
    void deleteOrdCstCrcDB(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     * @return
     */
    int updateOrdCstRfnAcnD(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     */
    void deleteOrdCstRfnAcnDB(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     * @return
     */
    int updateOrdCstTelnoH(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     */
    void deleteOrdCstTelnoHB(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     * @return
     */
    int updateOrdCstDlvAddrD(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     */
    void deleteOrdCstDlvAddrDB(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     * @return
     */
    int updateOrdCstEtcD(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     */
    void deleteOrdCstEtcDB(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     * @return
     */
    int updateOrdCstD(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     */
    void deleteOrdCstDB(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     * @return
     */
    int updateOrdCstM(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     */
    void deleteOrdCstMB(CustomerRestoreSVO cstRestoreSVO);

    /**
     * @param cstRestoreSVO
     * @return
     */
    int srcSelectOrdCstM(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param svo
     * @return
     */
    CustomerRVO searchCustomerByCstId(@Valid CustomerFindCstIdSVO svo);

	/**
	 * @param cstId
	 * @return
	 */
	CustomerRVO searchDlgCstIdByCstId(String cstId);

    /**
     * @param customerFindCstIdSVO
     * @return
     */
    int updateAdultYn(@Valid CustomerFindCstIdSVO customerFindCstIdSVO);

	void insertSettopBoxId(CustomerJoinSVO customerJoinSVO);
    /**
     * @param svo
     * @return
     */
    CustomerRVO selectSettopInfo(@Valid CustomerSettopPasswordSVO customerSPSVO);
	void updateSaid(@Valid SaidUpdateSVO svo);
	String getSaidPwd(@Valid SaidUpdateSVO svo);
	List<SaidUpdateRVO> getSaidList(@Valid SaidUpdateSVO svo);
	CustomerRVO findCustomer(@Valid CustomerFindCstIdSVO svo);
	List<CustomerFindRVO> findPhoneNo(@Valid String phoneNo);

	/**
	 * 로그인 이력 저장
	 * @author soom1021
	 * @since 2019. 10. 23.
	 * @param customerLoginHistorySVO
	 */
	int insertCustomerLoginHistory(CustomerLoginHistorySVO customerLoginHistorySVO);

	/**
	 * 비밀번호 강제업데이트 회원 조회
	 * @author soom1021
	 * @since 2019. 11. 27.
	 * @param customerSVO
	 * @return
	 */
	int searchBlockCustomer(CustomerSVO customerSVO);

	/**
	 * 이메일인증이력 처리여부 조회
	 * @author taeyong
	 * @since 2025. 07. 11.
	 * @param svo
	 * @return
	 */
	int searchPushEmailYn(CustomerChangeEmailSVO svo);

	/**
	 * 비밀번호 강제업데이트 완료
	 * @author soom1021
	 * @since 2019. 11. 27.
	 * @param customerSVO
	 * @return
	 */
	int updateBlockCustomer(CustomerSVO customerSVO);

	/**
	 * 비밀번호 에러 횟수 조회
	 * @author soom1021
	 * @since 2019. 11. 29.
	 * @param customerSVO
	 * @return
	 */
	Integer searchCustomerPwdErrCnt(CustomerSVO customerSVO);

	/**
	 * 고객 최종 접속 이력 저장
	 * @author soulers
	 * @since 2020. 03. 03.
	 * @param customerLoginHistorySVO
	 */
	int updateCustomerRcntCnnc(CustomerLoginHistorySVO customerLoginHistorySVO);

	/**
	 * 고객사용제한관리 조회
	 * @author heomh
	 * @since 2020. 03. 13
	 * @param customerUseLmtSVO
	 * @return CustomerUseLmtRVO
	 */
	CustomerUseLmtRVO getCustomerUseLmtCtl(CustomerUseLmtSVO customerUseLmtSVO);

	/**
	 * 고객사용제한관리 등록
	 * @author heomh
	 * @since 2020. 03. 13
	 * @param customerUseLmtSVO
	 * @return
	 */
	int insertCustomerUseLmtCtl(CustomerUseLmtSVO customerUseLmtSVO);

	/**
	 * 고객사용제한관리 수정
	 * @author heomh
	 * @since 2020. 03. 13
	 * @param customerUseLmtSVO
	 * @return
	 */
	int updateCustomerUseLmtCtl(CustomerUseLmtSVO customerUseLmtSVO);

	/**
	 * 고객사용제한관리 초기화
	 * @author heomh
	 * @since 2020. 03. 13
	 * @param customerUseLmtSVO
	 * @return
	 */
	int updateCustomerUseLmtCtlReset(CustomerUseLmtSVO customerUseLmtSVO);

	/**
	 * 닉네임 등록 여부 체크
	 * @author heomh
	 * @since 2020. 03. 12.
	 * @param CustomerNickNameSVO
	 */
	Integer searchCustomerNickName(CustomerNickNameSVO customerNickNameSVO);

	/**
	 * 닉네임 등록 수정
	 * @author heomh
	 * @since 2020. 03. 10.
	 * @param CustomerNickNameSVO
	 * @return
	 */
	int insertCustomerNickName(CustomerNickNameSVO customerNickNameSVO);

	/**
	 * 닉네임 삭제
	 * @author heomh
	 * @since 2020. 03. 10.
	 * @param CustomerNickNameSVO
	 * @return
	 */
	int deleteCustomerNickName(CustomerNickNameSVO customerNickNameSVO);

	/**
	 * 가입자 아이디(이메일) 조회
	 * @author 김형태
	 * @since 2020. 07. 07
	 * @param customerUseLmtSVO
	 * @return CustomerUseLmtRVO
	 */
	CustomerRVO getCustomerEmail(String email);

	/**
	 * 이메일 인증 정보 조회
	 * @author 김형태
	 * @since 2020. 07. 07
	 * @param customerUseLmtSVO
	 * @return CustomerUseLmtRVO
	 */
	CustomerAuthEmailRVO searchEmailAuthCustomer(CustomerAuthEmailSVO customerAuthEmailSVO);

	/**
	 * 이메일 인증 저장
	 * @author heomh
	 * @since 2020. 07. 09
	 * @param customerUseLmtSVO
	 * @return CustomerUseLmtRVO
	 */
	int insertCustomerMailAuth(CustomerAuthEmailSVO customerAuthEmailSVO);

	/**
	 * 이메일 인증 저장
	 *
	 * @param
	 * @return
	 * @exception
	 */
	int updateCustEmailAuthYn(CustomerAuthEmailSVO customerAuthEmailSVO);

	/**
	 * 이메일 인증 저장
	 *
	 * @param
	 * @return
	 * @exception
	 */
	int updateUseEmailAuthYn(CustomerAuthEmailSVO customerAuthEmailSVO);

	/**
	 * WebMmrId 변경
	 *
	 * @param
	 * @return
	 * @exception
	 */
	int updateCustIDChange(CustomerAuthEmailSVO customerAuthEmailSVO);

	/**
	 * 이메일 변경
	 *
	 * @param
	 * @return
	 * @exception
	 */
	int updateCustEmailChange(CustomerAuthEmailSVO customerAuthEmailSVO);

	/**
	 * 이메일 인증 코드 무효화
	 *
	 * @param
	 * @return
	 * @exception
	 */
	int deleteCustAuthCode(CustomerAuthEmailSVO customerAuthEmailSVO);

	/**
	 * 이메일 인증 코드 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	List<CustomerRVO> searchCustomerEmailList(CustomerSVO customerSVO);

	/**
	 * 이메일 변경
	 *
	 * @param
	 * @return
	 * @exception
	 */
	int updateEmailAddr(CustomerChangeEmailSVO customerChangeEmailSVO);

	/**
	 * 고객 탈퇴여부 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
	CustomerRVO selectCustomerWithDrawYN(String cstId);

	String selectNewCustomer(EventValidationSVO customerSVO);

    /**
     * 마케팅정보수집동의여부 업데이트
     *
     * @param
     * @return
     * @exception
     */
    int updateCustomerMktAgree(CustomerMktAgreeSVO svo);

	/**
	 * 맞춤형광고 설정
	 *
	 * @param
	 * @return
	 * @exception
	 */
	int updateCustomAdConfirm(CustomerAuthEmailSVO customerChangeEmailSVO);

	/**
	 * KT그룹 마케팅 동의 설정
	 *
	 * @param
	 * @return
	 * @exception
	 */
	int updateKTgroupAdConfirm(CustomerAuthEmailSVO customerChangeEmailSVO);


	CustomerRVO getEmailAuthInfo(CustomerAuthEmailSVO svo);
	
	/**
	 * 휴면방지기간 설정
	 *
	 * @param
	 * @return
	 * @exception
	 */
	int updateChangeDormandy(CustomerSVO customerSVO);
	
	/**
     * SNS 휴면고객 대상 복원 시 2차 비밀번호 안내 받고(Y), 사용 안함 설정(0) , 패스워드(null)
     *
     * @param
     * @return
     * @exception
     */
    int initSnsSecPwdForDormant(CustomerRestoreSVO cstRestoreSVO);
    
    /**
     * @param cstRestoreSVO
     * @return
     */
    int updateOrdEcpnOrdD(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     */
    void deleteOrdEcpnOrdD(CustomerRestoreSVO cstRestoreSVO);
    /**
     * @param cstRestoreSVO
     * @return
     */
    int updateOrdCstDlvAddrD_1(CustomerRestoreSVO cstRestoreSVO);
    
    int updateOrdCstDlvAddrD_2(CustomerRestoreSVO cstRestoreSVO);
    /**
	 * tv회원의 최근 비밀번호
	 *
	 * @param
	 * @return
	 * @exception
	 */
	String latestTvPwdCstM(CustomerRestoreSVO cstRestoreSVO);
	
	/**
	 * tv회원의 복원
	 *
	 * @param
	 * @return
	 * @exception
	 */
	void updateTvCstM(CustomerRestoreSVO cstRestoreSVO);
	
	/**
	 * tv회원의 복원-신규가입
	 *
	 * @param
	 * @return
	 * @exception
	 */
	void insertStboxEnr(CustomerRestoreSVO cstRestoreSVO);
	
	/**
	 * tv회원의 복원-회원 인원 수 체크
	 *
	 * @param
	 * @return
	 * @exception
	 */
	int rowCheckTvM(CustomerRestoreSVO cstRestoreSVO);

	/**
	 * 개인통관고유부호 설정
	 *
	 * @param
	 * @return
	 * @exception
	 */
	int upadteChangeUniPassNum(@Valid CustomerSVO customerSVO);
	
	/**
	 * 개인통관고유부호 삭제 설정
	 *
	 * @param
	 * @return
	 * @exception
	 */
	int deleteChangeUniPassNum(@Valid CustomerSVO customerSVO);
	
    List<CustomerRestoreRVO> searchDuplSnsUsridList(CustomerRestoreSVO cstRestoreSVO);
    
    Integer searchBscAddrYCnt(CustomerRestoreSVO  cstRestoreSVO);
    
    CustomerRestoreRVO maxDlvAddrId(CustomerRestoreSVO cstRestoreSVO);
    
    Integer destroyCstInfoCnt(CustomerRestoreSVO  cstRestoreSVO);
    
	int updateTvMobileStboxId(@Valid CustomerSettopPasswordSVO customerSPSVO);
	int updateTvMobilePassword(@Valid CustomerSettopPasswordSVO customerSPSVO);
	int updateTvPwd(@Valid CustomerSettopPasswordSVO customerSPSVO);
	CustomerRVO findTvMobilePassword(@Valid CustomerSettopPasswordSVO customerSPSVO);
	
    List<CustomerRVO> searchCustomerTv(@Valid CustomerTvSVO  customerTvSVO);
    
    Integer searchTvPwCnt(CustomerTvSVO  customerTvSVO);
    
    CustomerRVO searchInvldCustomer(CustomerSVO customerSVO);

	String selectBirDate(String cstId);

    /**
	 * OTT VOD 시청여부 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
    int selectOttVodPlay(EventValidationSVO svo);

	int updateRmdPrdRcvConfirm(CustomerAuthEmailSVO svo);
	
	 CustomerRVO checkIdentiDormantCustomer(CustomerRestoreSVO cstRestoreSVO);
	 
	 int getCustOrderCount(EventValidationSVO customerSVO);
	    
	 int selectFirstBuy(EventValidationSVO customerSVO);
	    
	 String selectSmsReciveAgree(EventValidationSVO customerSVO);
	    
	 CustomerFindRVO selectCustomerById(String cstId);
	 
	 void insertRestoreCustomerHistory(CustomerRestoreHistorySVO customerRestoreHistorySVO);
	 
	 CustomerRVO searchCstLevel(CustomerSVO customerSVO);
     
	 List<CustomerRVO> searchFrcCstLevel(CustomerSVO customerSVO);
	 
	 int updateEmailUnsubscribe(CustomerAuthEmailSVO svo);

	 String getCstPhone(String cstId);    // 전화번호 가져오기 추가 2022-04-07 by Andrew Kim

	 String getCstPhoneFromTelnoH(Map<String, Object> paramMap);
	 
	int customerOrderCnt(CustomerWithProductSVO customerWithProductSVO);

	CustomerRVO searchBzetCstLvl(CustomerSVO customerSVO);
	
	int insertBzetCstGdD(CustomerSVO customerSVO);
	
	/**
	 * 이메일 인증실패 건수 저장
	 *
	 * @param
	 * @return
	 * @exception
	 */
	int updateUseEmailAuthFailCnt(CustomerAuthEmailSVO customerAuthEmailSVO);

	int isChangePassword(String cstId);
	
	/**
	 * 생년월일 변경
	 *
	 * @param CustomerChangeBirthDaySVO
	 * @return int
	 * @exception
	 */
	int updateBirthDay(CustomerChangeBirthDaySVO customerCBSVO);
	
	void updateWebMmrId(CustomerChangeWebMmrIdSVO customerWMISVO);
	
	String selectRmdPrdRcvConfirm(EventValidationSVO customerSVO);
	
	CustomerRVO searchCustomerByCstIdForOrderLimitChk(CustomerSVO svo);

	List<String> searchSnsLinkList(String cstId);

	CustomerRVO searchCurrentCstGrade(CustomerSVO svo);

	int getSnsJoinYn(CustomerSVO svo);

	int getBzetJoinYn(CustomerSVO svo);

	int withdrawKTMembersBzetInfo(CustomerSVO svo);

	int updateCstGdTpCd(CustomerSVO svo);

	int upsertBzetCstGdD(CustomerSVO svo);

	String searchUserCi(String cstId);

	String searchCi(String cstId);

	int updatePersonalInfo(CustomerSVO svo);

	int updateAddrPhoneNo(CustomerSVO svo);

	List<CustomerOrdRcntRcrdRVO> getRecentOrderPerformance(String cstId);

    /**
     * APP 환경 로그인 시 로그인 기기와 로그인 회원 간 인증 정보를 UUID 기반으로 조회
     * @param svo
     * @return
     */
    String getAppUUIDAuthStatus (AppUUIDAuthSVO svo);

    /**
     * App 환경 UUID 정보가 없을 경우 APP UUID 인증 정보 기입
     * 추가 인증 완료 시 해당 신규 인증 정보 저장
     */
    int insertAppUUIDAuthInfo(AppUUIDAuthSVO svo);

    /**
     * 웹 로그인 정보로 cstId 조회
     * @param svo AppUUIDAuthSVO
     * @return
     */
    String findCstIdByAppLoginedWebMmrId(AppUUIDAuthSVO svo);

    /**
     * SNS 로그인 정보로 cstId 조회
     * @param svo AppUUIDAuthSVO
     * @return
     */
    String findCstIdByAppLoginedSnsUserId(AppUUIDAuthSVO svo);

    /**
     * 대표고객번호로 인증이력 테이블 내 UUID 저장 개수 체크
     */
    int getAppUUIDCntByCstId(String cstId);

    /**
     * 고객 App 인증 이력 테이블 내 등록일자가 가장 오래된 app UUID 제거 (UUID 3개 초과 시)
     * 삭제 시 가장 최근 인증 이력 2개만 남기고 나머지 인증 이력 삭제
     */
    int deleteOldestAppUUIDByCstId(String cstId);

	String giftiShowTermsTarget(String cstId);

	int giftiShowTermsAgree(CustomerSVO svo);
}
