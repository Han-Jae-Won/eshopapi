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

package com.kth.nkshop.emc.dsp.web.service;

import java.util.List;

import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveNotificationRVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveNotificationSVO;

/**
 * 방송 알림 서비스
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
public interface BroadcastNotificationService {
	
	/**
	 * 방송상품 알림 조회 
	 * 
	 * @param svo
	 * @return
	 * @author removealot
	 * @since 2019. 4. 9.
	 */
	RestResponse<BroadcastNotificationRVO> searchBroadcastNtfcDetail(BroadcastNotificationDetailSVO svo);
	
	/**
	 * 방송상품 알림 등록
	 * 
	 * @param svo
	 * @return
	 * @author removealot
	 * @since 2019. 4. 3.
	 */
    RestResponse<?> addBroadcastNtfc(BroadcastNotificationSaveSVO svo);

    /**
     * 방송상품 알림 삭제
     * 
     * @param svo
     * @return
     * @author removealot
     * @since 2019. 4. 3.
     */
	RestResponse<?> removeBroadcastNtfc(@Valid BroadcastNotificationRemoveSVO svo);
	
	/**
	 * 모바일라이브 알림 등록
	 * 
	 * @param svo
	 * @return
	 * @author removealot
	 * @since 2019. 4. 3.
	 */
    RestResponse<?> addMobileLiveNtfc(BroadcastNotificationSaveSVO svo);

    /**
     * 모바일라이브 알림 삭제
     * 
     * @param svo
     * @return
     * @author removealot
     * @since 2019. 4. 3.
     */
	RestResponse<?> removeMobileLiveNtfc(@Valid BroadcastNotificationRemoveSVO svo);

	/**
     * 모바일라이브 알림 여부 조회
     * 
     * @param svo
     * @return
     * @author removealot
     * @since 2019. 4. 3.
     */
	RestResponse<List<MobileLiveNotificationRVO>> getMobileLiveNotificationList(MobileLiveNotificationSVO svo);

	/**
     * 모바일라이브 전체알림 여부 조회
     * 
     * @param svo
     * @return
     * @author removealot
     * @since 2019. 4. 3.
     */
	RestResponse<MobileLiveNotificationRVO> getMobileLiveNotificationAllYn(MobileLiveNotificationSVO svo);

	/**
	 * PGM 알림 여부 조회
	 *
	 * @param svo
	 * @return
	 * @author minsung.lee
	 * @since 2024. 8. 2.
	 */
	RestResponse<BroadcastNotificationRVO> getPgmNotification(BroadcastNotificationDetailSVO svo);
}
