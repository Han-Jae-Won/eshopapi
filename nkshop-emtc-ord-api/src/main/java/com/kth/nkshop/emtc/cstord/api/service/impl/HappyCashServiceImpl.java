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

package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.service.HappyCashService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashBalanceRVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashBalanceSVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashCancelNetRVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashCancelNetSVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashCancelRVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashCancelSVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashHistoryRVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashHistorySVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashInfoRVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashInfoSVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashPaymentRVO;
import com.kth.nkshop.emtc.domain.ord.happycash.HappyCashPaymentSVO;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 1. 24.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 24.    JoHyunChul        최초작성
 *      </pre>
 */

@Service
public class HappyCashServiceImpl implements HappyCashService {
    private static final Logger LOG = LoggerFactory.getLogger(HappyCashServiceImpl.class);
    
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;
    
    @Autowired
    private RestUtil restUtil;
    
    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.cstord.api.service.HappyCashService#balance(com.kth.nkshop.emtc.domain.ord.happycash.HappyCashBalanceSVO)
    */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<HappyCashBalanceRVO> balance(HappyCashBalanceSVO svo) throws RestException {
        RestResponse<HappyCashBalanceRVO> restResponse = new RestResponse<>();
        
        try {
            String url = gatewayUrl + "/happyCash/balance";
            restResponse = (RestResponse<HappyCashBalanceRVO>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return restResponse;
    }

    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.cstord.api.service.HappyCashService#payment(com.kth.nkshop.emtc.domain.ord.happycash.HappyCashPaymentSVO)
    */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<HappyCashPaymentRVO> payment(HappyCashPaymentSVO svo) throws RestException {
        RestResponse<HappyCashPaymentRVO> restResponse = new RestResponse<>();
        
        try {
            String url = gatewayUrl + "/happyCash/payment";
            restResponse = (RestResponse<HappyCashPaymentRVO>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return restResponse;
    }

    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.cstord.api.service.HappyCashService#cancel(com.kth.nkshop.emtc.domain.ord.happycash.HappyCashCancelSVO)
    */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<HappyCashCancelRVO> cancel(HappyCashCancelSVO svo) throws RestException {
        RestResponse<HappyCashCancelRVO> restResponse = new RestResponse<>();
        
        try {
            String url = gatewayUrl + "/happyCash/cancel";
            restResponse = (RestResponse<HappyCashCancelRVO>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return restResponse;
    }

    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.cstord.api.service.HappyCashService#cancelNet(com.kth.nkshop.emtc.domain.ord.happycash.HappyCashCancelNetSVO)
    */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<HappyCashCancelNetRVO> cancelNet(HappyCashCancelNetSVO svo) throws RestException {
        RestResponse<HappyCashCancelNetRVO> restResponse = new RestResponse<>();
        
        try {
            String url = gatewayUrl + "/happyCash/cancelNet";
            restResponse = (RestResponse<HappyCashCancelNetRVO>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return restResponse;
    }

    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.cstord.api.service.HappyCashService#info(com.kth.nkshop.emtc.domain.ord.happycash.HappyCashInfoSVO)
    */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<HappyCashInfoRVO> info(HappyCashInfoSVO svo) throws RestException {
        RestResponse<HappyCashInfoRVO> restResponse = new RestResponse<>();
        
        try {
            String url = gatewayUrl + "/happyCash/info";
            restResponse = (RestResponse<HappyCashInfoRVO>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return restResponse;
    }

    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.cstord.api.service.HappyCashService#histories(com.kth.nkshop.emtc.domain.ord.happycash.HappyCashHistorySVO)
    */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<HappyCashHistoryRVO>> histories(HappyCashHistorySVO svo) throws RestException {
        RestResponse<List<HappyCashHistoryRVO>> restResponse = new RestResponse<>();
        
        try {
            String url = gatewayUrl + "/happyCash/histories";
            restResponse = (RestResponse<List<HappyCashHistoryRVO>>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return restResponse;
    }

}
