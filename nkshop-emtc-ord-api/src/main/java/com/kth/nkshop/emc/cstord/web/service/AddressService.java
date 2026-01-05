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

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailAddSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailModifySVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.address.DlvMsgHsrRVO;
import com.kth.nkshop.emtc.domain.cst.address.DlvMsgHsrSVO;
import com.kth.nkshop.emtc.domain.cst.address.DlvMsgHsrAddSVO;
import com.kth.nkshop.emtc.domain.cst.address.OrderDeliveryAddressModifySVO;
import com.kth.nkshop.emtc.domain.cst.address.SearchAddrRVO;
import com.kth.nkshop.emtc.domain.cst.address.SearchAddrSVO;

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

    CustomerDeliveryAddressDetailRVO findDeliveryAddressDetail(CustomerDeliveryAddressDetailSVO customerDeliveryAddressDetailSVO) throws RestException;

    CustomerDeliveryAddressDetailRVO findBasicDeliveryAddressDetail(CustomerDeliveryAddressSVO deliveryAddressSVO) throws RestException;

    RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>> findUserDeliveryAddressList(CustomerDeliveryAddressSVO customerDeliveryAddressSVO) throws RestException;

    RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>> findDeliveryAddresstList(CustomerDeliveryAddressSVO customerDeliveryAddressSVO) throws RestException;

    boolean addDeliveryAddresstDetail(CustomerDeliveryAddressDetailAddSVO customerDeliveryAddressDetailAddSVO) throws RestException;

    boolean modifyDeliveryAddresstDetail(CustomerDeliveryAddressDetailModifySVO customerDeliveryAddressDetailModifySVO) throws RestException;

    boolean modifyOrderDeliveryAddress(OrderDeliveryAddressModifySVO orderDeliveryAddressModifySVO) throws RestException;

    boolean removeDeliveryAddresstDetail(CustomerDeliveryAddressDetailRemoveSVO customerDeliveryAddressDetailRemoveSVO) throws RestException;

    /**
     * @param searchAddrSVO
     * @return
     * @throws RestException
     */
    SearchAddrRVO getSearchAddress(SearchAddrSVO searchAddrSVO) throws RestException;
    
    /**
     * 배송메시지 조회
     *
     * @param DlvMsgHsrRVO
     * @return
     * @throws RestException
     */
    PagingVO<DlvMsgHsrRVO> getDlvMsgHsr(DlvMsgHsrSVO dlvMsgHsrSVO) throws RestException;
    
    /**
     * 배송메시지 조회
     *
     * @param DlvMsgHsrRVO
     * @return
     * @throws RestException
     */
    PagingVO<DlvMsgHsrRVO> getDlvMsgHsrList(DlvMsgHsrSVO dlvMsgHsrSVO) throws RestException;
    
    /**
     * 배송메시지 저장
     *
     * @param dlvMsgHsrAddSVO
     * @return
     * @throws RestException
     */
    boolean addDlvMsgHsr(DlvMsgHsrAddSVO dlvMsgHsrAddSVO) throws RestException;
    
    /**
     * @param svo
     * @return
     * @throws RestException
     */
    PagingVO<CustomerDeliveryAddressDetailRVO> deliveryAddresstList(CustomerDeliveryAddressSVO svo)
            throws RestException;

    /**
     * 주문 배송메시지 변경 
     * 
     * @param 
     * @return 
     * @exception
     */
    boolean updateOrderDlvMsg(DlvMsgHsrAddSVO dlvMsgHsrAddSVO) throws RestException;
    
    
    CustomerDeliveryAddressDetailRVO getMyDeliveryAddInsWithCustInfoTelNo(CustomerDeliveryAddressSVO deliveryAddressSVO) throws RestException;
}
