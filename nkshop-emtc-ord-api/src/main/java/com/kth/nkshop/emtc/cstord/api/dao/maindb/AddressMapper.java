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
package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.cst.address.AllianceSearchAddrRVO;
import com.kth.nkshop.emtc.domain.cst.address.AllianceSearchAddrSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailAddSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailModifySVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.address.DlvMsgHsrRVO;
import com.kth.nkshop.emtc.domain.cst.address.DlvMsgHsrSVO;
import com.kth.nkshop.emtc.domain.cst.address.DlvMsgHsrAddSVO;
import com.kth.nkshop.emtc.domain.cst.address.OrderDetailAddressIdSVO;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018.12.17    yhmoon76        최초작성
 *      </pre>
 * @since 2018.12.17
 */
@Mapper
@Repository
public interface AddressMapper {
    CustomerDeliveryAddressDetailRVO selectDeliveryAddressDetail(CustomerDeliveryAddressDetailSVO customerDeliveryAddressDetailSVO);

    CustomerDeliveryAddressDetailRVO selectBasicDeliveryAddressDetail(CustomerDeliveryAddressSVO customerDeliveryAddressSVO);

    int selectDeliveryAddressCnt(CustomerDeliveryAddressSVO customerDeliveryAddressSVO);
    
    List<CustomerDeliveryAddressDetailRVO> selectDeliveryAddresstList(CustomerDeliveryAddressSVO customerDeliveryAddressSVO);

    int insertDeliveryAddresstDetail(CustomerDeliveryAddressDetailAddSVO customerDeliveryAddressDetailAddSVO);

    int updateOrderDeliveryAddress(OrderDetailAddressIdSVO orderDetailAddressIdSVO);

    int deleteDeliveryAddresstDetail(CustomerDeliveryAddressDetailRemoveSVO customerDeliveryAddressDetailRemoveSVO);
    
    /* 제휴사 주문 배송지 조회 */
    AllianceSearchAddrRVO getAllianceDlvInfo(AllianceSearchAddrSVO allianceSearchAddrSVO);
    
    /* 제휴사 배송지 변경 시 고객ID조회 */
    String getAllianceCustId(String orderNo);
    
    /* 기존의 기본이 아닌 배송지를 사용안함으로 변경 */
    int modifyReceiverNotUse(Map<String, Object> insertAddrMap);
    
    /* 제휴사 주문 배송지 변경(등록) */
    int modifyAllianceDlvInfo(Map<String, Object> insertAddrMap);

	void deleteBasicDeliveryAddress(CustomerDeliveryAddressDetailAddSVO svo);

	void deleteIntegrationDeliveryAddress(CustomerDeliveryAddressDetailAddSVO svo);

	/* 기본주소여부 수정 */
	int modifyBscAddrYnUse(CustomerDeliveryAddressDetailModifySVO customerDeliveryAddressDetailModifySVO);
	
	/* 배송메시지 조회 */
	int getDlvMsgHsrCnt(DlvMsgHsrSVO dlvMsgHsrSVO);
	
	/* 배송메시지 조회 */
	List<DlvMsgHsrRVO> getDlvMsgHsrExceptList(DlvMsgHsrSVO dlvMsgHsrSVO);
	
	/* 배송메시지 조회 */
	List<DlvMsgHsrRVO> getDlvMsgHsrList(DlvMsgHsrSVO dlvMsgHsrSVO);

	/* 최근 배송메시지 조회 */
	String getRecentDlvMsgHsr(String cstId);
	
	/* 배송메시지 등록 */
	int insertDlvMsgHsr(DlvMsgHsrAddSVO dlvMsgHsrAddSVO);
	
	/* 최근배송지 조회 */
	CustomerDeliveryAddressDetailRVO selectPaymentAddressDetail(DlvMsgHsrSVO dlvMsgHsrSVO);
	
	List<CustomerDeliveryAddressDetailRVO> getLatelyAddresstList(CustomerDeliveryAddressSVO customerDeliveryAddressSVO);

	int updateOrderDlvMsg(DlvMsgHsrAddSVO dlvMsgHsrAddSVO);
	
	CustomerDeliveryAddressDetailRVO selectCustInfoTelNo(CustomerDeliveryAddressSVO customerDeliveryAddressSVO);
	
	// 고객 전화번호 조회 추가 2021-01-18 by Andrew Kim
	String getTelno(Map<String, Object> paramMap);
}	
