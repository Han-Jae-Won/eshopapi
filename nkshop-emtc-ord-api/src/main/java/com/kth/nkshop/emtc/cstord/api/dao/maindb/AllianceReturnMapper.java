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
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimProductSVO;

/**
 * [class 설명] 
 *
 * @author seo9093
 * @since 2019. 5. 3.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 3.    seo9093        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface AllianceReturnMapper {
    
    int selectReturnAbleClaimCnt(@Param("orderNo") String orderNo, @Param("orderGSeq") String orderGSeq, @Param("goodsCode") String goodsCode, @Param("allianceCancelNo") String allianceCancelNo);
    
    String selectReturnReceiver(@Param("custNo") String custNo, @Param("receiverSeq") String receiverSeq);
    
    int selectReturnNoCnt(@Param("orderNo") String orderNo, @Param("orderGSeq") String orderGSeq, @Param("allianceCancelNo") String allianceCancelNo);

	String selectAllianceMdaCd(MypageOrderClaimProductSVO cnlPrd);
    
}
