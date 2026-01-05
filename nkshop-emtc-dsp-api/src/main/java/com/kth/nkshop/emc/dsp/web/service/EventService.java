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

import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.event.AttendenceEventRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventPromotionBannerSVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventSVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventWinnerDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventWinnerRVO;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 5. 7.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 7.    JoHyunChul        최초작성
 *      </pre>
 */

public interface EventService {

    /**
     * @param eventSvo
     * @return
     */
    RestResponse<PagingVO<EventRVO>> getEventList(EventSVO eventSvo);

    /**
     * @param eventSvo
     * @return
     */
    RestResponse<EventDetailRVO> getEventDetail(EventSVO eventSvo);

    /**
     * 이번달 출석체크이벤트조회(로그인상태면 출석목록도 조회)
     * @author goldfish
     * @since 2019. 7. 16.
     * @param eventSvo
     * @return
     */
    RestResponse<AttendenceEventRVO> getAttendanceEventDetail(EventSVO eventSvo);
    
    /**
     * @param eventSvo
     * @return
     */
    RestResponse<PagingVO<EventWinnerRVO>> getEventWinnerList(EventSVO eventSvo);

    /**
     * @param eventSvo
     * @return
     */
    RestResponse<EventWinnerDetailRVO> getEventWinnerDetail(EventSVO eventSvo);

    /**
     * 프로모션 배너 목록 조회
     * 
     * @param svo
     * @return
     * @author removealot
     * @since 2019. 5. 24.
     */
    RestResponse<List<EventRVO>> getPromotionBannerList(EventPromotionBannerSVO svo);
    
    /**
     * 이벤트 : 나의 당첨여부 확인
     * @author goldfish
     * @since 2019. 7. 29.
     * @param svo
     * @return
     */
    RestResponse<Boolean> checkMyEventWin(EventSVO svo);
    
    /**
     * 메인 : 출석체크 이벤트 존재 여부 조회
     * @author goldfish
     * @since 2019. 8. 2.
     * @return
     */
    RestResponse<String> getAttendenceEvent(EventSVO svo);
    
    
}
