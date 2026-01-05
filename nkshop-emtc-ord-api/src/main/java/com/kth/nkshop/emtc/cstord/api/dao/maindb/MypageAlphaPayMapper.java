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

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayCtlSVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayCustomerInfoRVO;

/**
 * [class 설명]
 *
 * @author heomh
 * @since 2021. 09. 27.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2021. 09. 27.    heomh        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface MypageAlphaPayMapper {
    /* 알파페이 결제 관리 명세서 조회 */
	AlphaPayCustomerInfoRVO getAlphaPayCtl(String cstId);
    
    AlphaPayCustomerInfoRVO searchCustomer(String cstId);
    
    int insertAlphaPayCtl(AlphaPayCtlSVO svo);
    
    int updateAlphaPayCtl(AlphaPayCtlSVO svo);
    
    AlphaPayCustomerInfoRVO getAlphaPayCtltoWpay(String wpayCstKey);
    
    // 알파페이 등록 정보 조회 (알파페이 탈퇴회원제외)
    AlphaPayCustomerInfoRVO selectAlphaPayRegisterInfo(String cstId);
}
