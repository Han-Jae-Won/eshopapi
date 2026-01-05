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
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.cst.message.SMSTemplateRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderProductSVO;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2019. 2. 25.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 2. 25.    pecman        최초작성
 *      </pre>
 */

@Mapper
@Repository
public interface MessageMapper {

    /**
     * SMS 템플릿을 가져온다.
     * @param mailGWSVO
     * @return
     */
	SMSTemplateRVO getSmsTemplate(String smsKnd);
	
	/**
     * SMS 전송용 모바일 상품명.
     * @param prdId
     * @return
     */
	String getMobilePrdNmBySms(String prdId);
	
	/**
	 * 고객명 조회  
	 * @param cstId
	 * @return
	 */
	String getCstName(String cstId);
	
	/**
     * SMS 전송용 배송예정일.
     * @param ordId
     * @return
     */
	OrderProductSVO getDlvArrDtmByAlim(String ordId);
	
	/**
	 * 설치/배송 상품 여부 확인
	 * @param prdId
	 * @return
	 */
	Map<String, Object> getInstallPrdInfo(String prdId);
}
