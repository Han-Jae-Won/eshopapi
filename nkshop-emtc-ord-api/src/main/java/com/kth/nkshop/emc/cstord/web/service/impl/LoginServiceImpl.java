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

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.LoginService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.common.TooltipRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

/**
 * [class 설명]
 *
 * @author leewo
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2022.06.15    leewo        최초작성
 *      </pre>
 * @since 2022.06.15
 */

@Service("CstLoginServiceImpl")
public class LoginServiceImpl implements LoginService{
	
	@Autowired
    private RestUtil restUtil;
	
	@Value("${api.dsp.url}")
    private String dspApiUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

	@Cacheable(value = "getTooltipList", key = "#svo.getTltpTpCd()", cacheManager="ehcacheManager")
	@Override
	public List<TooltipRVO> getTooltipList(TooltipRVO svo) throws ViewException {
    	
		List<TooltipRVO> tooltipList = null;
        try {
            @SuppressWarnings("unchecked")
            RestResponse<List<TooltipRVO>> restResponse = ((ResponseEntity<RestResponse<List<TooltipRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/code/getTooltip", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                tooltipList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<TooltipRVO>>() {});
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return tooltipList;
            } else {
                throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "로그인 툴팁 조회가 실패되었습니다.");
            }
        } catch (Exception e) {
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        
        return tooltipList;
	}
	
}
