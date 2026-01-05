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
package com.kth.nkshop.emc.cstord.web.service.impl;

import com.kth.nkshop.emc.common.util.StringUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.cstord.web.service.AddressService;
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
@Service("OrdAddressServiceImpl")
public class AddressServiceImpl implements AddressService {
    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String cstApiUrl;

    @Value("${api.custord.url}")
    private String ordApiUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(AddressServiceImpl.class);
    
    @Override
    public CustomerDeliveryAddressDetailRVO findDeliveryAddressDetail(CustomerDeliveryAddressDetailSVO customerDeliveryAddressDetailSVO) throws RestException{
        CustomerDeliveryAddressDetailRVO customerDeliveryAddressDetailRVO = new CustomerDeliveryAddressDetailRVO();

        try {
            RestResponse<CustomerDeliveryAddressDetailRVO> restResponse = ((ResponseEntity<RestResponse<CustomerDeliveryAddressDetailRVO>>) restUtil.sendPOSTRestFul(cstApiUrl + "/address/deliveryAddressDetail", customerDeliveryAddressDetailSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                customerDeliveryAddressDetailRVO = objectMapper.convertValue(restResponse.getData(), CustomerDeliveryAddressDetailRVO.class);
            }
        } catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw e;
            }
        }
        return customerDeliveryAddressDetailRVO;
    }

    @Override
    public CustomerDeliveryAddressDetailRVO findBasicDeliveryAddressDetail(CustomerDeliveryAddressSVO deliveryAddressSVO) throws RestException{
        CustomerDeliveryAddressDetailRVO customerDeliveryAddressDetailRVO = new CustomerDeliveryAddressDetailRVO();

        try {
            RestResponse<CustomerDeliveryAddressDetailRVO> restResponse = ((ResponseEntity<RestResponse<CustomerDeliveryAddressDetailRVO>>) restUtil.sendPOSTRestFul(cstApiUrl + "/address/basicDeliveryAddressDetail", deliveryAddressSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                customerDeliveryAddressDetailRVO = objectMapper.convertValue(restResponse.getData(), CustomerDeliveryAddressDetailRVO.class);
            }
        } catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw e;
            }
        }
        return customerDeliveryAddressDetailRVO;
    }
    
    @Override
    public RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>> findUserDeliveryAddressList(CustomerDeliveryAddressSVO customerDeliveryAddressSVO) throws RestException {
        try {
            RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>>>)  restUtil.sendPOSTRestFul(ordApiUrl + "/address/userDeliveryAddressList", customerDeliveryAddressSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                return restResponse;
            }
        } catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw e;
            }
        }
        return new RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>>();
    }


    @Override
    public RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>> findDeliveryAddresstList(CustomerDeliveryAddressSVO customerDeliveryAddressSVO) throws RestException {
        try {
            RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>>>)  restUtil.sendPOSTRestFul(ordApiUrl + "/address/deliveryAddresstList", customerDeliveryAddressSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                return restResponse;
            }
        } catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw e;
            }
        }
        return new RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>>();
    }

    @Override
    public boolean addDeliveryAddresstDetail(CustomerDeliveryAddressDetailAddSVO customerDeliveryAddressDetailAddSVO) throws RestException {
        Boolean status = false;

        CommonUtil.setSystemId(customerDeliveryAddressDetailAddSVO);

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(cstApiUrl + "/address/deliveryAddresstDetailAdd", customerDeliveryAddressDetailAddSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
                if("EC".equals(customerDeliveryAddressDetailAddSVO.getMdaType())) {
                	SessionUtil.setModifyCustYn("Y");
                }
            }
        } catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw e;
            }
        }
        return status;
    }

    @Override
    public boolean modifyDeliveryAddresstDetail(CustomerDeliveryAddressDetailModifySVO customerDeliveryAddressDetailModifySVO) throws RestException {
        Boolean status = false;
        customerDeliveryAddressDetailModifySVO.setWebMmrId(SessionUtil.getCstWebId());
        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(cstApiUrl + "/address/deliveryAddresstDetailModify", customerDeliveryAddressDetailModifySVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
                if("EC".equals(customerDeliveryAddressDetailModifySVO.getMdaType())) {
                	SessionUtil.setModifyCustYn("Y");
                }
            }
        } catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw e;
            }
        }
        return status;
    }

    @Override
    public boolean modifyOrderDeliveryAddress(OrderDeliveryAddressModifySVO orderDeliveryAddressModifySVO) throws RestException {
        Boolean status = false;

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(cstApiUrl + "/address/orderDeliveryAddresstModify", orderDeliveryAddressModifySVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
            }
        } catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw e;
            }
        }
        return status;
    }

    @Override
    public boolean removeDeliveryAddresstDetail(CustomerDeliveryAddressDetailRemoveSVO customerDeliveryAddressDetailRemoveSVO) throws RestException{
        Boolean status = false;

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/address/deliveryAddresstDetailRemove", customerDeliveryAddressDetailRemoveSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
                if("EC".equals(customerDeliveryAddressDetailRemoveSVO.getMdaType())) {
                	SessionUtil.setModifyCustYn("Y");
                }
            }
        } catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw e;
            }
        }
        return status;
    }

    /**
     * @param searchAddrSVO
     * @return
     */
    @Override
    public SearchAddrRVO getSearchAddress(SearchAddrSVO searchAddrSVO) throws RestException{
        SearchAddrRVO searchAddrRVO = new SearchAddrRVO();

        try {
            RestResponse<SearchAddrRVO> restResponse = ((ResponseEntity<RestResponse<SearchAddrRVO>>) restUtil.sendPOSTRestFul(cstApiUrl + "/address/searchAddress", searchAddrSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                searchAddrRVO = objectMapper.convertValue(restResponse.getData(), SearchAddrRVO.class);
            }
        } catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw e;
            }
        }
        return searchAddrRVO;
    }
    
    @Override
    public PagingVO<DlvMsgHsrRVO> getDlvMsgHsr(DlvMsgHsrSVO svo) throws RestException {
        PagingVO<DlvMsgHsrRVO> listResult = new PagingVO<DlvMsgHsrRVO>();

        if (svo.getCurrentPage() == 0) {
        	svo.setCurrentPage(1);
            svo.setRowsPerList(10);
            svo.setRowsPerPage(10);
        }

        try {
            RestResponse<PagingVO<DlvMsgHsrRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<DlvMsgHsrRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/address/getDlvMsgHsr", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                listResult = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<DlvMsgHsrRVO>>(){});
                
                LOG.info("listResult TotalCnt : ", listResult.getTotalCnt());
                
                LOG.info("listResult DlvMsgCnn : ", listResult.getList().get(0).getDlvMsgCnn());
                
            } else {
                listResult.setTotalCnt(0);
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return listResult;
    }
    
    @Override
    public PagingVO<DlvMsgHsrRVO> getDlvMsgHsrList(DlvMsgHsrSVO svo) throws RestException {
        PagingVO<DlvMsgHsrRVO> listResult = new PagingVO<DlvMsgHsrRVO>();

        if (svo.getCurrentPage() == 0) {
        	svo.setCurrentPage(1);
            svo.setRowsPerList(10);
            svo.setRowsPerPage(10);
        }

        try {
            RestResponse<PagingVO<DlvMsgHsrRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<DlvMsgHsrRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/address/getDlvMsgHsrList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                listResult = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<DlvMsgHsrRVO>>(){});
                
                LOG.info("listResult TotalCnt : ", listResult.getTotalCnt());
                
                LOG.info("listResult DlvMsgCnn : ", listResult.getList().get(0).getDlvMsgCnn());
                
            } else {
                listResult.setTotalCnt(0);
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return listResult;
    }
    
    @Override
    public boolean addDlvMsgHsr(DlvMsgHsrAddSVO dlvMsgHsrAddSVO) throws RestException {
        Boolean status = false;

        CommonUtil.setSystemId(dlvMsgHsrAddSVO);

        try {
            if(!StringUtil.isEmptyOrWhitespace(dlvMsgHsrAddSVO.getDlvMsgCnn())) {
                RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(cstApiUrl + "/address/dlvMsgHsrAdd", dlvMsgHsrAddSVO, RestResponse.class, restUtil.getHeader())).getBody();
                if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                    status = true;
                    SessionUtil.setModifyCustYn("Y");
                }
            }
        } catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw e;
            }
        }
        return status;
    }
    
    @Override
    public PagingVO<CustomerDeliveryAddressDetailRVO> deliveryAddresstList(CustomerDeliveryAddressSVO svo) throws RestException {
        PagingVO<CustomerDeliveryAddressDetailRVO> listResult = new PagingVO<CustomerDeliveryAddressDetailRVO>();

        if (svo.getCurrentPage() == 0) {
        	svo.setCurrentPage(1);
            svo.setRowsPerList(10);
            svo.setRowsPerPage(10);
        }

        try {
            RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/address/latelyAddresstList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                listResult = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<CustomerDeliveryAddressDetailRVO>>(){});
            } else {
                listResult.setTotalCnt(0);
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return listResult;
    }
    
    @Override
    public boolean updateOrderDlvMsg(DlvMsgHsrAddSVO dlvMsgHsrAddSVO) throws RestException {
        Boolean status = false;

        CommonUtil.setSystemId(dlvMsgHsrAddSVO);

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(cstApiUrl + "/address/updateOrderDlvMsg", dlvMsgHsrAddSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
                SessionUtil.setModifyCustYn("Y");
            }
        } catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw e;
            }
        }
        return status;
    }
    
    
    @Override
    public CustomerDeliveryAddressDetailRVO getMyDeliveryAddInsWithCustInfoTelNo(CustomerDeliveryAddressSVO deliveryAddressSVO) throws RestException{
        CustomerDeliveryAddressDetailRVO customerDeliveryAddressDetailRVO = new CustomerDeliveryAddressDetailRVO();

        try {
            RestResponse<CustomerDeliveryAddressDetailRVO> restResponse = ((ResponseEntity<RestResponse<CustomerDeliveryAddressDetailRVO>>) restUtil.sendPOSTRestFul(cstApiUrl + "/address/getMyDeliveryAddInsWithCustInfoTelNo", deliveryAddressSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                customerDeliveryAddressDetailRVO = objectMapper.convertValue(restResponse.getData(), CustomerDeliveryAddressDetailRVO.class);
            }
        } catch (ResourceAccessException e){
            if(e.getCause() instanceof RestException){
                throw (RestException)e.getCause();
            }else{
                throw e;
            }
        }
        return customerDeliveryAddressDetailRVO;
    }
}
