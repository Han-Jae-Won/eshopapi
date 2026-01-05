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
package com.kth.nkshop.emtc.cstord.api.service;

import java.util.List;
import java.util.Map;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.address.AllianceModifyAddrRVO;
import com.kth.nkshop.emtc.domain.cst.address.AllianceModifyAddrSVO;
import com.kth.nkshop.emtc.domain.cst.address.AllianceSearchAddrRVO;
import com.kth.nkshop.emtc.domain.cst.address.AllianceSearchAddrSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailAddSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailModifySVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.address.DlvMsgHsrAddSVO;
import com.kth.nkshop.emtc.domain.cst.address.DlvMsgHsrRVO;
import com.kth.nkshop.emtc.domain.cst.address.DlvMsgHsrSVO;
import com.kth.nkshop.emtc.domain.cst.address.OrderDeliveryAddressModifySVO;
import com.kth.nkshop.emtc.domain.cst.address.SearchAddrRVO;
import com.kth.nkshop.emtc.domain.cst.address.SearchAddrSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;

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
public interface AddressService {

    CustomerDeliveryAddressDetailRVO findDeliveryAddressDetail(CustomerDeliveryAddressDetailSVO customerDeliveryAddressDetailSVO);

    CustomerDeliveryAddressDetailRVO findPaymentAddressDetail(DlvMsgHsrSVO dlvMsgHsrSVO);
    
    CustomerDeliveryAddressDetailRVO findDeliveryAddressDetail(CustomerDeliveryAddressDetailModifySVO customerDeliveryAddressDetailModifySVO);

    CustomerDeliveryAddressDetailRVO findBasicDeliveryAddressDetail(CustomerDeliveryAddressSVO customerDeliveryAddressSVO);

    PagingVO<CustomerDeliveryAddressDetailRVO> findUserDeliveryAddressList(CustomerDeliveryAddressSVO customerDeliveryAddressSVO) throws RestException;

    PagingVO<CustomerDeliveryAddressDetailRVO> findDeliveryAddresstList(CustomerDeliveryAddressSVO customerDeliveryAddressSVO) throws RestException;

    PagingVO<CustomerDeliveryAddressDetailRVO> findLatelyAddresstList(CustomerDeliveryAddressSVO customerDeliveryAddressSVO) throws RestException;
    
    boolean addDeliveryAddresstDetail(CustomerDeliveryAddressDetailAddSVO customerDeliveryAddressDetailAddSVO);

    boolean modifyDeliveryAddresstDetail(CustomerDeliveryAddressDetailModifySVO customerDeliveryAddressDetailModifySVO) throws RestException;

    boolean modifyOrderDeliveryAddress(OrderDeliveryAddressModifySVO orderDeliveryAddressModifySVO) throws RestException;

    boolean removeDeliveryAddresstDetail(CustomerDeliveryAddressDetailRemoveSVO customerDeliveryAddressDetailRemoveSVO);
    
    SearchAddrRVO getSearchAddress(SearchAddrSVO searchAddrSVO) throws RestException;
    
    /* 제휴사 주문 배송지 조회 */
    AllianceSearchAddrRVO getAllianceDlvInfo(AllianceSearchAddrSVO allianceSearchAddrSVO);
    
    /* 제휴사 주문 배송지 변경 */
    AllianceModifyAddrRVO modifyAllianceDlvInfo(String orderNo, AllianceModifyAddrSVO allianceModifyAddrSVO) throws RestException;
    
    /* 배송메시지 등록 */
    boolean addDlvMsgHsr(DlvMsgHsrAddSVO dlvMsgHsrAddSVO);
    
    /* 배송메시지 조회 */
    PagingVO<DlvMsgHsrRVO> searchDlvMsgHsr(DlvMsgHsrSVO dlvMsgHsrSVO) throws RestException;
    
    /* 배송메시지 목록 조회 */
    PagingVO<DlvMsgHsrRVO> searchDlvMsgHsrList(DlvMsgHsrSVO dlvMsgHsrSVO) throws RestException;
    
    /**
     * 주문 배송메시지 변경
     * 
     * @param 
     * @return 
     * @exception
     */
    boolean updateOrderDlvMsg(DlvMsgHsrAddSVO dlvMsgHsrAddSVO);
    
    CustomerDeliveryAddressDetailRVO getMyDeliveryAddInsWithCustInfoTelNo(CustomerDeliveryAddressSVO customerDeliveryAddressSVO);

 // 고객 전화번호 조회 추가 2021-01-18 by Andrew Kim
    String getTelno(Map<String, Object> paramMap);
}
