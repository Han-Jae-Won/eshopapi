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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.SurveyService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.survey.SurveyInfoSVO;

/**
 * [class 설명] 
 *
 * @author leewo
 * @since 2021.09.07
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2021.09.07    leewo        최초작성
 *      </pre>
 */
@Service("CstSurveyServiceImpl")
public class SurveyServiceImpl implements SurveyService{
	
	/* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;
    
    @Value("${api.dsp.url}")
    private String dspApiUrl;
    
    @Autowired
    private RestUtil restUtil;
    
    @Autowired
    private MessageSource messageSource;

	@Override
	public RestResponse<?> surveyInfoInsert(SurveyInfoSVO svo) throws RestException {
		RestResponse<?> restResp = new RestResponse<>();
		CommonUtil.setMcSystemId(svo);
		
		try {
			restResp = (RestResponse<?>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/event/surveyInsert", svo, RestResponse.class, restUtil.getHeader())
					.getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
	    
	    return restResp;
	}

}
