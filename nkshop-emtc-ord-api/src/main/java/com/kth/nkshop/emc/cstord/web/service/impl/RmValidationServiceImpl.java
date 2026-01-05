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

import java.util.List;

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
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.RmValidationService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationRVO;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationSVO;
import com.kth.nkshop.emtc.domain.ord.rm.SaveEcpnLimitVO;
/**
 * 클래스에 대한 상세 설명
 *
 * @author xxxx팀 lenovo
 * @since 2025. 6. 11.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일             수정자     수정내용
 * ----------         ------   -------------------
 * 2025. 6. 11.      lenovo   최초 생성
 * </pre>
 */
@Service("RmValidationServiceImpl")
public class RmValidationServiceImpl implements RmValidationService {
	
	private static final Logger LOG = LoggerFactory.getLogger(RmValidationServiceImpl.class);
	
	@Autowired
	private RestUtil restUtil;
	/* Api 호출 URL */
	@Value("${api.custord.url}")
	private String ordApiUrl;
	
	private final ObjectMapper objectMapper = new ObjectMapper();
	
	@Override
	public List<RmValidationRVO> getRmValidationResult(RmValidationSVO svo) throws RestException {
		List<RmValidationRVO> rvo = null;
		try {
			RestResponse<List<RmValidationRVO>> restResponse = ((ResponseEntity<RestResponse<List<RmValidationRVO>>>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/rm/rmValidation", svo, RestResponse.class,
							restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<RmValidationRVO>>() {
				});
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}

		return rvo;
	}
	
	@Override
	public Boolean insertAccntEcpnPrchLmtX(SaveEcpnLimitVO svo) throws RestException {
		boolean status = false;
		try {
			RestResponse<List<RmValidationRVO>> restResponse = ((ResponseEntity<RestResponse<List<RmValidationRVO>>>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/rm/insertAccntEcpnPrchLmtX", svo, RestResponse.class,
							restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				status = true;
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}

		return status;
	}
	
	@Override
	public Boolean insertMblEcpnPrchLmtX(SaveEcpnLimitVO svo) throws RestException {
		boolean status = false;
		try {
			RestResponse<List<RmValidationRVO>> restResponse = ((ResponseEntity<RestResponse<List<RmValidationRVO>>>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/rm/insertMblEcpnPrchLmtX", svo, RestResponse.class,
							restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				status = true;
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}

		return status;
	}

}
