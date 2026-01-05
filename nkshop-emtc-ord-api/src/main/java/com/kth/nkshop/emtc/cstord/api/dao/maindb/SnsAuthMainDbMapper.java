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

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.appCard.AppCardCustomerRVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkSVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkSaveSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLogoutSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdInfoYnSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginAppSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO;

/**
 * [class 설명]
 *
 * @author JoHyunChul
 * @since 2019. 1. 9.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 9.    JoHyunChul        최초작성
 *      </pre>
 */

@Mapper
@Repository
public interface SnsAuthMainDbMapper {
    CustomerSnsLinkRVO getCustomerSnsLink(CustomerSnsLinkSVO svo);
	CustomerSnsLinkRVO getCustomerIntgSnsLink(CustomerSnsLinkSVO svo);
    List<CustomerSnsLinkRVO> getListCustomerSnsLink(CustomerSnsLinkSVO svo);
    void insertCustomerSnsLink(CustomerSnsLinkSaveSVO saveSvo);
    void updateCustomerSnsLink(CustomerSnsLinkSaveSVO saveSvo);
    int deleteCustomerSnsLink(SocialLogoutSVO svo);
	int deleteKTMebersLink(CustomerSnsLinkSaveSVO svo);
    void updateCustomerSnsLinkBySnsId(CustomerSnsLinkSaveSVO saveSvo);
	int updateSnsSecPwdInfo(SnsSecPwdInfoYnSVO svo);
	int updateSnsSecPwd(SnsSecPwdSVO svo);
	List<SnsSecPwdRVO> getSnsSecPwdInfo(String cstId);
	int delCstAppCrdLnk(SocialLogoutSVO svo);
	int clsCstAppCrdLnk(SocialLogoutSVO svo);
	void insertAppCrdLnk(CustomerSnsLinkSaveSVO saveSvo);
	void updateAppCrdLnk(CustomerSnsLinkSaveSVO saveSvo);
	AppCardCustomerRVO getAppCrdInfo(CustomerSnsLinkSVO svo);
	List<CustomerSnsLinkRVO> findCustomerByAppCrd(SocialLoginAppSVO svo);
	CustomerSnsLinkRVO getAllianceCustomerSnsLink(SocialLoginRVO svo);
	CustomerSnsLinkRVO getCustomerSnsLinkForAlliance(CustomerSnsLinkSVO svo);
	int getCrtfCnt(SocialLoginSVO svo);
	String findKtMembersId(String cstId);
}
