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

package com.kth.nkshop.emtc.cstord.api.service;

import java.util.List;
import javax.validation.Valid;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.cst.customer.*;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerInfoUpdateSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerRMRKRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerRMRKSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionPasswordCmpnRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO;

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

public interface CustomerService {

    /**
     *
     * @param customerSVO
     * @return
     */
    CustomerRVO searchCustomer(CustomerSVO customerSVO);

    /**
     *
     * @param customerSVO
     * @return
     */
    CustomerRVO searchCustomer(String webId);

    /**
     *
     * @param CustomerReceptionSVO
     * @return
     */
    CustomerReceptionRVO searchCustomerReception(CustomerReceptionSVO customerSVO);

    /**
     *
     * @param customerTokenSaveSVO
     * @return
     */
    int updateCustomerToken(CustomerTokenSaveSVO customerTokenSaveSVO);

    /**
     *
     * @param customerTokenSVO
     * @return
     */
    CustomerTokenRVO searchCustomerToken(CustomerTokenSVO customerTokenSVO);

    /**
     * @param customerJoinSVO
     * @return
     * @throws RestException
     */
    boolean joinCustomer(CustomerJoinSVO customerJoinSVO) throws RestException;

    /**
     * @param customerPasswordSVO
     * @return
     */
    boolean verifyPassword(CustomerPasswordSVO customerPasswordSVO);

    /**
     * @param customerPasswordSVO
     * @return
     * @throws RestException
     */
    public boolean changePassword(CustomerPasswordChangeSVO customerPCSVO) throws RestException;

    /**
     * @param customerPasswordSVO
     * @return
     * @throws RestException
     */
    public boolean changeSaPassword(CustomerSettopPasswordSVO customerSPSVO) throws RestException;

    /**
     * @param customerPasswordSVO
     * @return
     */
    public List<CustomerFindRVO> findCustomerId(@Valid CustomerFindSVO customerFindSVO);

    /**
     * @param customerFindSVO
     * @return
     */
    public List<CustomerFindRVO> findCustomerIdForWithdrawal(@Valid CustomerFindSVO customerFindSVO);

    /**
     * 통합회원정보 조회 By CI (탈퇴포함)
     * @param customerFindSVO
     * @return
     */
    public List<CustomerFindRVO> findCustomerByCiForWithdrawal(CustomerFindSVO customerFindSVO);

    /**
     * 통합회원정보 조회 By CI
     * @param customerFindSVO
     * @return
     */
    public CustomerFindRVO findCustomerByCi(CustomerFindSVO customerFindSVO);

    /**
     * @param customerPasswordSVO
     * @return
     */
    public List<CustomerFindRVO> findCustomerTvMemDormantCheck(@Valid CustomerFindSVO customerFindSVO);
    
    /**
     * @param customerPasswordSVO
     * @return
     */
    public List<CustomerFindRVO> findCustomerIdForWithdrawalForSns(@Valid CustomerFindSVO customerFindSVO);
    
    /**
     * @param custId
     * @param webMmrId
     * @param phoneNo
     */
    /*
    void insertCustomerTelno(String custId, String webMmrId, String phoneNo);
    */
    public void insertCustomerTelno(CustomerTelNoSVO custTelSVO);

    /**
     * @param cstId
     */
    void deleteCustomerTelno(String cstId);

    /**
     * @param customerSVO
     * @return
     */
    int updatePasswordErrCnt(@Valid CustomerPwdErrSVO svo);

    /**
     * 비밀번호 변경일자 최신화
     * @param svo
     * @return
     * @throws RestException
     */
    boolean updatePasswordModifyDtm(CustomerSVO svo);

    /**
     * @param svo
     * @return
     */
    Boolean deleteCustomerInfo(@Valid CustomerDeleteSVO svo) throws RestException;

    /**
     * @param customerRMRKSVO
     * @return
     */
    List<CustomerRMRKRVO> searchCustomerRMRK(@Valid CustomerRMRKSVO customerRMRKSVO);

    /**
     * @param customerSVO
     * @return
     */
    boolean noChangePassword(@Valid CustomerSVO customerSVO);

    /**
     * @param svo
     * @return
     */
    boolean resetPassword(@Valid CustomerPasswordResetSVO svo);

    /**
     * @param customerJoinSVO
     * @return
     * @throws RestException
     */
    boolean combineJoin(@Valid CustomerJoinSVO customerJoinSVO) throws RestException;

    /**
     * @param customerChnageNameSVO
     * @return
     */
    boolean updateCstName(CustomerInfoUpdateSVO customerChnageNameSVO);

    /**
     * @param CustomerSVO
     * @return
     */
    boolean updateIpinCiNo(CustomerSVO customerSVO);
    
    /**
     * @param cstRestoreSVO
     * @return
     */
    boolean restoreCustomerInfo(CustomerRestoreSVO cstRestoreSVO);

    /**
     * @param cstRestoreSVO
     * @return
     */
    boolean isRestoreCustomer(CustomerRestoreSVO cstRestoreSVO);

    /**
     * @param svo
     * @return
     */
    CustomerRVO searchCustomerByCstId(@Valid CustomerFindCstIdSVO svo);

    /**
     * @param cstId
     * @return
     */
    String searchDlgCstIdByCstId(String cstId);

    /**
     * @param customerPasswordSVO
     * @return
     */
    int checkPassword(CustomerPasswordSVO customerPasswordSVO);

    /**
     * @param customerFindCstIdSVO
     * @return
     */
    boolean updateAdultYn(@Valid CustomerFindCstIdSVO customerFindCstIdSVO);

	List<CustomerRVO> searchCustomerList(String webId);
	
	List<CustomerRVO> searchCustomerListByWebId(String webId);

	boolean mergeSaid(@Valid SaidUpdateSVO svo);

	CustomerRVO findCustomer(@Valid CustomerFindCstIdSVO svo);

	public boolean insertCustomerLoginHistory(CustomerLoginHistorySVO svo);

	public String searchBlockCustomer(CustomerSVO customerSVO);

	public boolean updateBlockCustomer(CustomerSVO customerSVO);

	int searchCustomerPwdErrCnt(CustomerSVO customerSVO);

	public boolean updateCustomerRcntCnnc(CustomerLoginHistorySVO svo);

	CustomerNickNameRVO insertCustomerNickName(CustomerNickNameSVO customerNickNameSVO);

	CustomerNickNameRVO checkNickName(CustomerNickNameSVO customerNickNameSVO);

	/**
	 * 사용자 제한 체크
	 * @param customerUseLmtSVO
	 * @return CustomerUseLmtRVO
	 */
	CustomerUseLmtRVO customerUseLmtCheck(CustomerUseLmtSVO customerUseLmtSVO);

	boolean checkNewCustomer(EventValidationSVO customerSVO);

	CustomerRVO searchCustomerEmail(String email);

	CustomerAuthEmailRVO searchEmailAuthCustomer(CustomerAuthEmailSVO customerAuthEmailSVO);

	boolean insertCustomerMailAuth(CustomerAuthEmailSVO customerAuthEmailSVO);

	boolean updateCustEmailAuthYn(CustomerAuthEmailSVO customerAuthEmailSVO);

	boolean updateUseEmailAuthYn(CustomerAuthEmailSVO customerAuthEmailSVO);

	boolean updateCustIDChange(CustomerAuthEmailSVO customerAuthEmailSVO);

	boolean updateCustEmailChange(CustomerAuthEmailSVO customerAuthEmailSVO);

	boolean deleteCustAuthCode(CustomerAuthEmailSVO customerAuthEmailSVO);

	List<CustomerRVO> searchCustomerEmailList(String email);

	CustomerNickNameRVO updateNickName(CustomerNickNameSVO customerNickNameSVO);

	CustomerNickNameRVO deleteNickName(CustomerNickNameSVO customerNickNameSVO);

	boolean updateEmailAddr(CustomerChangeEmailSVO customerChangeEmailSVO);

    String searchPushEmailYn(CustomerChangeEmailSVO customerChangeEmailSVO);

	boolean updateCustomAdConfirm(CustomerAuthEmailSVO customerChangeEmailSVO);

    boolean updateKTgroupAdConfirm(CustomerAuthEmailSVO svo);
    
    boolean updateRmdPrdRcvConfirm(CustomerAuthEmailSVO svo);


        CustomerRVO getEmailAuthInfo(CustomerAuthEmailSVO customerChangeEmailSVO);
	
	/* 휴면방지기간 설정  */
	boolean updateChangeDormandy(CustomerSVO customerSVO);
	
	/* 개인통관고유부호 설정  */
	boolean upadteChangeUniPassNum(CustomerSVO customerSVO);
	
	boolean deleteChangeUniPassNum(CustomerSVO customerSVO);
	
	CustomerRVO uniPassNumCheck(CustomerSVO customerSVO) throws RestException;
	
    List<CustomerRestoreRVO> searchDuplSnsUsridList(CustomerRestoreSVO cstRestoreSVO);
    
    int searchBscAddrYCnt(CustomerRestoreSVO cstRestoreSVO);
    
    CustomerRestoreRVO maxDlvAddrId(CustomerRestoreSVO cstRestoreSVO);
    
    int destroyCstInfoCnt(CustomerRestoreSVO cstRestoreSVO);
    
    public boolean updateTvMobilePassword(CustomerSettopPasswordSVO customerSPSVO) throws RestException;
    
    public List<CustomerRVO> searchCustomerTv(@Valid CustomerTvSVO customerTvSVO);
    
    int searchTvPwCnt(CustomerTvSVO customerTvSVO);
    
   CustomerRVO searchInvldCustomer(CustomerSVO customerSVO);

    boolean chkAge15(String cstId);

    boolean ottVodPlayYn(EventValidationSVO customerSVO);

   CustomerRVO checkIdentiDormantCustomer(CustomerRestoreSVO cstRestoreSVO);
   
   boolean checkFirstBuy(EventValidationSVO customerSVO);
   
   boolean checkSmsAgree(EventValidationSVO customerSVO);
   
   CustomerRVO searchCstLevel(CustomerSVO customerSVO);
   
   List<CustomerRVO> searchFrcCstLevel(CustomerSVO customerSVO);

   boolean checkEmployee(String cstId);
   
   boolean updateEmailUnsubscribe(@Valid CustomerAuthEmailSVO svo); 

   boolean orderHistoryCheck(@Valid CustomerWithProductSVO svo);

   CustomerRVO searchBzetCstLvl(CustomerSVO customerSVO);
   
   boolean insertBzetCstGdD(CustomerSVO svo);
   
   boolean updateUseEmailAuthFailCnt(CustomerAuthEmailSVO customerAuthEmailSVO);
   
   CustomerRVO searchAppCrdErrYN(CustomerSVO customerSVO);

    PromotionPasswordCmpnRVO getPromotionPasswordCmpnInfo();

    boolean isChangePassword(String cstId);

    boolean provideCouponPasswordCmpn(ProvideCouponSVO svo);
    
    List<CustomerRVO> searchDLGCustomerList(CustomerSVO customerSVO);
    
    /**
    *
    * @param CustomerChangeBirthDaySVO
    * @return boolean
    */
    boolean updateBirthDay(CustomerChangeBirthDaySVO customerCBSVO);
    
    boolean changeWebMmrId(CustomerChangeWebMmrIdSVO customerWMISVO);
    
    boolean checkRecommandPrdBnfAgree(EventValidationSVO customerSVO);
    
    boolean checkOrderLimitCustomer(CustomerSVO svo);

    List<String> searchSnsLinkList(String cstId);

    void updatePersonalInfo(CustomerSVO svo) throws RestException;

    List<CustomerOrdRcntRcrdRVO> getRecentOrderPerformance(String cstId) throws RestException;

    /**
     * APP 환경 로그인 시 UUID 값을 검사하고 추가 인증 필요 여부를 반환합니다
     * @param svo
     * @return
     * @throws RestException
     */
    boolean checkRequireAuthByAppUUID(AppUUIDAuthSVO svo) throws RestException;

    /**
     * 추가 인증이 완료된 신규 디바이스 APP 로그인의 UUID 인증 정보를 서버에 저장합니다.
     *
     * @param svo
     * @return
     * @throws RestException
     */
    int insertNewAppUUIDAuth(AppUUIDAuthSVO svo) throws RestException;

    /**
     * @param ciSvo
     * @return
     * @throws RestException
     */
    int getCrtfCnt(SocialLoginSVO ciSvo) throws RestException;

    /**
     * 기프티쇼 이용약관 동의 대상 조회
     *
     * @param svo
     * @return
     * @throws RestException
     */
    String giftiShowTermsTarget(String cstId) throws RestException;

    /**
     * 기프티쇼 이용약관 동의
     *
     * @param svo
     * @return
     * @throws RestException
     */
    public boolean giftiShowTermsAgree(CustomerSVO svo);
}
