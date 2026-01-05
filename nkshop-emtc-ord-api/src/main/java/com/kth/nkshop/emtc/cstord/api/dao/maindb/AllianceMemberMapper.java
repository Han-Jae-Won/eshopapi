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

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import com.kth.nkshop.emtc.domain.alliance.AllianceAddrZipRVO;
import com.kth.nkshop.emtc.domain.alliance.AlliancePayMemberRVO;
import com.kth.nkshop.emtc.domain.alliance.PayReceiverVO;

/**
 * [class 설명] 
 *
 * @author seo9093
 * @since 2019. 5. 10.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 10.    seo9093        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface AllianceMemberMapper {
    
    String getReceiverSeq(@Param("cstId") String cstId);
    
    AllianceAddrZipRVO getRecentPostSeqForPostNo(@Param("postNo") String postNo);
    
    void modifyAllianceDlvInfo(Map<String, Object> insertMap);
    
    String getCustNo();
    
    int insertTcustsystem(Map<String, Object> insertCustSystemMap);
    
    int insertTcustsystem2(Map<String, Object> insertCustSystemMap);
    
    int insertTcustomer(Map<String, Object> insertCustomerMap);
    
    int insertTcustomerD(Map<String, Object> insertCustomerMap);
    
    int chkReceiver(Map<String, Object> insertReceiverMap);
    
    int updateReceiver(Map<String, Object> insertReceiverMap);
    
    int insertReceiver(Map<String, Object> insertReceiverMap);
    
    AlliancePayMemberRVO selectPayMemberBaseInfo(@Param("cstId") String cstId);
    
    int updatePayFirstOrderDate(@Param("cstId") String cstId, @Param("orderDate") Timestamp orderDate, @Param("orderMedia") String orderMedia, @Param("modifyId") String modifyId);
    
    List<Map<String, Object>> getDefaultReceiverCntList(Map<String, Object> defaultReceiverSelectMap);
    
    int updateDefaultReceiverStatus(Map<String, Object> receiverUpdateMap);
    
    int insertPayReceiver(PayReceiverVO receiver);
    
    String selectPayFirstOrderDate(@Param("cstId") String cstId);
    
    Map<String, Object> getReceiverHp(@Param("cstId") String cstId);
    
}
