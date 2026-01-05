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

package com.kth.nkshop.emtc.dsp.api.service.impl;

import java.util.ArrayList;
import java.util.List;
import javax.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.ecoupon.EcouponRVO;
import com.kth.nkshop.emtc.domain.dsp.ecoupon.EcouponSVO;
import com.kth.nkshop.emtc.dsp.api.service.EcouponService;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 1. 22.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 22.    JoHyunChul        최초작성
 *      </pre>
 */

@Service
public class EcouponServiceImpl implements EcouponService {
    private static final Logger LOG = LoggerFactory.getLogger(EcouponServiceImpl.class);
    
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;
    
    @Autowired
    private RestUtil restUtil;
    
    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.dsp.api.service.EcouponService#getEcouponList(com.kth.nkshop.emtc.domain.dsp.ecoupon.EcouponSVO)
    */
    @SuppressWarnings("unchecked")
    @Override
    public List<EcouponRVO> getEcouponList(@Valid EcouponSVO svo) throws RestException {
        List<EcouponRVO> rvoList = new ArrayList<>();
        RestResponse<List<EcouponRVO>> restResponse = new RestResponse<>();
        
        try {
            String url = gatewayUrl + "/ecouponProduct/getEcouponList";
            restResponse = (RestResponse<List<EcouponRVO>>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();
            rvoList = restResponse.getData();
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        
        return rvoList;
    }

    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.dsp.api.service.EcouponService#checkEcouponSaleState(com.kth.nkshop.emtc.domain.dsp.ecoupon.EcouponSVO)
    */
    @Override
    public boolean checkEcouponSaleState(@Valid EcouponSVO svo) throws RestException {
        boolean result = false;
        RestResponse<?> restResponse = new RestResponse<>();
        
        try {
            if(StringUtil.isEmptyOrWhitespace(svo.getGoodsId())) {
                throw new RestException(HttpStatus.BAD_REQUEST, "상품ID는 필수값입니다.");
            }
            String url = gatewayUrl + "/ecouponProduct/checkEcouponSaleState";
            restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();
            
            if("200".equals(restResponse.getResultCode())) {
                result = true;
            }
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return result;
    }

}
