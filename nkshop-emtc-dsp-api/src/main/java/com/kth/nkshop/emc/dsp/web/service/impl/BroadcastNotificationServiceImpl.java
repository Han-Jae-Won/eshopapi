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

package com.kth.nkshop.emc.dsp.web.service.impl;

import java.util.List;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

//jochul86co@stash.kthcorp.com/scm/nextkshop/nkshop-emc.git
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.datacache.web.dsp.CustomerDataMgmt;
import com.kth.nkshop.emc.dsp.web.service.BroadcastNotificationService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveNotificationRVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveNotificationSVO;

/**
 * 방송 알림 서비스 구체화 클래스
 *
 * @author removealot
 * @since 2019. 4. 3.
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 4. 3.   removealot  최초 생성
 * </pre>
 */
@Service("DspBroadcastNotificationServiceImpl")
public class BroadcastNotificationServiceImpl implements BroadcastNotificationService {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(BroadcastNotificationServiceImpl.class);

	@Autowired
    private MessageSource messageSource;
	
	@Autowired
	private RestUtil restUtil;
	
	@Autowired
	private CustomerDataMgmt customerDataMgmt;
	
	/** 전시 API URL */
	@Value("${api.dsp.url}")
	private String dspApiUrl;
	/** 전시 API URL */
	@Value("${api.custord.url}")
	private String custordApiUrl;
	/** 전시 API URL */
	@Value("${api.mobilelive.url}")
	private String mobileliveApiUrl;
	
	/**
	 * {@inheritDoc}
	 *
	 * @author removealot
	 * @since 2019. 4. 9.
	 * @param svo
	 * @return
	 */
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<BroadcastNotificationRVO> searchBroadcastNtfcDetail(BroadcastNotificationDetailSVO svo) {
		RestResponse<BroadcastNotificationRVO> restResp = null;
		try {
			restResp = (RestResponse<BroadcastNotificationRVO>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/broadcastNotification/searchBroadcastNtfcDetail", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		return restResp;
	}

	/**
	 * {@inheritDoc}
	 *
	 * @author removealot
	 * @since 2019. 4. 3.
	 * @param svo
	 * @return
	 */
    @Override
    public RestResponse<?> addBroadcastNtfc(BroadcastNotificationSaveSVO svo) {
		RestResponse<?> restResp = null;
		try {
			restResp = (RestResponse<?>) restUtil
					.sendPOSTRestFul(custordApiUrl + "/mypage/addBroadcastNtfc", svo, RestResponse.class, restUtil.getHeader()).getBody();
			
			if(restResp.getResultCode().equals(HttpStatus.OK.toString())) {
				svo.setBrdNtfcCtlSeq(restResp.getData().toString());
				customerDataMgmt.addBroadcastNtfc(svo);
				SessionUtil.setSmsRcvYn("Y");
			}
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		return restResp;
    }
    
    /**
     * {@inheritDoc}
     *
     * @author removealot
     * @since 2019. 4. 3.
     * @param svo
     * @return
     */
    @Override
    public RestResponse<?> removeBroadcastNtfc(BroadcastNotificationRemoveSVO broadcastNotificationRemoveSVO) {
    	RestResponse<?> restResp = null;
    	try {
    		restResp = (RestResponse<?>) restUtil
    				.sendPOSTRestFul(dspApiUrl + "/broadcastNotification/removeBroadcastNtfc", broadcastNotificationRemoveSVO, RestResponse.class, restUtil.getHeader()).getBody();
    		
    		if(restResp.getResultCode().equals(HttpStatus.OK.toString())) {
				customerDataMgmt.delBroadcastNtfc(broadcastNotificationRemoveSVO);
			}
    	} catch (Exception e) {
    		return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
    	}
    	return restResp;
    }

	@Override
	public RestResponse<?> addMobileLiveNtfc(BroadcastNotificationSaveSVO svo) {
		RestResponse<?> restResp = null;
		try {
			restResp = (RestResponse<?>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/broadcastNotification/addMobileLiveNtfc", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		return restResp;
	}

	@Override
	public RestResponse<?> removeMobileLiveNtfc(@Valid BroadcastNotificationRemoveSVO broadcastNotificationRemoveSVO) {
		RestResponse<?> restResp = null;
    	try {
    		restResp = (RestResponse<?>) restUtil
    				.sendPOSTRestFul(dspApiUrl + "/broadcastNotification/removeMobileLiveNtfc", broadcastNotificationRemoveSVO, RestResponse.class, restUtil.getHeader()).getBody();
    	} catch (Exception e) {
    		return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
    	}
    	return restResp;
	}

	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<List<MobileLiveNotificationRVO>> getMobileLiveNotificationList(MobileLiveNotificationSVO svo) {
		RestResponse<List<MobileLiveNotificationRVO>> restResp = null;
    	try {
    		restResp = (RestResponse<List<MobileLiveNotificationRVO>>) restUtil
    				.sendPOSTRestFul(mobileliveApiUrl + "/getMobileLiveNotificationList", svo, RestResponse.class, restUtil.getHeader()).getBody();
    	} catch (Exception e) {
    		return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
    	}
    	return restResp;
	}

	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<MobileLiveNotificationRVO> getMobileLiveNotificationAllYn(MobileLiveNotificationSVO svo) {
		RestResponse<MobileLiveNotificationRVO> restResp = null;
    	try {
    		restResp = (RestResponse<MobileLiveNotificationRVO>) restUtil
    				.sendPOSTRestFul(mobileliveApiUrl + "/getMobileLiveNotificationAllYn", svo, RestResponse.class, restUtil.getHeader()).getBody();
    	} catch (Exception e) {
    		return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
    	}
    	return restResp;
	}

	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<BroadcastNotificationRVO> getPgmNotification(BroadcastNotificationDetailSVO svo) {
		RestResponse<BroadcastNotificationRVO> restResp = null;
		try {
			restResp = (RestResponse<BroadcastNotificationRVO>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/broadcastNotification/getPgmNotification", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		return restResp;
	}
}
