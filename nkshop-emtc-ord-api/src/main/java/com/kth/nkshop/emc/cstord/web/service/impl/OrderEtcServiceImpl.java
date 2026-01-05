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

package com.kth.nkshop.emc.cstord.web.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.OrderEtcService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerUnReceivedReportRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerUnReceivedReportSVO;

/**
 * [class 설명] 
 *
 * @author sehun
 * @since 2019. 3. 29.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 3. 29.    sehun        최초작성
 *      </pre>
 */
@Service("OrdOrderEtcServiceImpl")
public class OrderEtcServiceImpl implements OrderEtcService {
    @Autowired
    private RestUtil restUtil;
    
    /*Api 호출 URL*/
    @Value("${api.custord.url}")
    private String ordApiUrl;
    
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(OrderEtcServiceImpl.class);
    
    private final ObjectMapper objectMapper = new ObjectMapper();

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.OrderEtcService#getDeliveryAddrList(com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO)
     */
    @Override
    public PagingVO<CustomerDeliveryAddressDetailRVO> getDeliveryAddrList(CustomerDeliveryAddressSVO svo) throws ViewException {
        PagingVO<CustomerDeliveryAddressDetailRVO> pagingRvo = new PagingVO<CustomerDeliveryAddressDetailRVO>();
        try {
            @SuppressWarnings("unchecked")
            RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/address/deliveryAddresstList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                pagingRvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<CustomerDeliveryAddressDetailRVO>>(){});
                return pagingRvo;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                pagingRvo.setList(null);
                pagingRvo.setTotalCnt(0);
                return pagingRvo;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "나의 배송지 목록 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.OrderEtcService#delDeliveryAddr(com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRemoveSVO)
     */
    @Override
    public Boolean delDeliveryAddr(CustomerDeliveryAddressDetailRemoveSVO svo) throws ViewException {
        boolean status = false;
        
        try {
            @SuppressWarnings("unchecked")
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/address/deliveryAddresstDetailRemove", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return status;
    }

    @Override
    public CustomerUnReceivedReportRVO setUnReceivedReport(CustomerUnReceivedReportSVO svo) throws ViewException {
    	CustomerUnReceivedReportRVO rvo = null;
    	CommonUtil.setSystemId(svo);

    	try {
    		RestResponse<CustomerUnReceivedReportRVO> restResponse = ((ResponseEntity<RestResponse<CustomerUnReceivedReportRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/unReceived/report", svo, RestResponse.class, restUtil.getHeader())).getBody();
    		if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
    			rvo = objectMapper.convertValue(restResponse.getData(), CustomerUnReceivedReportRVO.class);
    		} else {
    			throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "미수령신고시 오류가 발생했습니다.");
    		}
    	} catch (Exception e) {
    		throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
    	}
    	return rvo;
    }

}
