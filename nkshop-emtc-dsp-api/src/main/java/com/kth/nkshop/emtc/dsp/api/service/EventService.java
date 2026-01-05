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

package com.kth.nkshop.emtc.dsp.api.service;

import java.util.List;

import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.survey.SurveyInfoSVO;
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
     * @param svo
     * @return
     */
    PagingVO<EventRVO> getEventList(EventSVO svo);

    /**
     * @param svo
     * @return
     */
    EventDetailRVO getEventDetail(EventSVO svo);

    /**
     * 이번달 출석체크이벤트조회(로그인상태면 출석목록도 조회)
     * @author goldfish
     * @since 2019. 7. 16.
     * @param svo
     * @return
     */
    AttendenceEventRVO getAttendanceEventDetail(EventSVO svo);
    
    /**
     * @param svo
     * @return
     */
    PagingVO<EventWinnerRVO> getEventWinnerList(EventSVO svo);

    /**
     * @param svo
     * @return
     */
    EventWinnerDetailRVO getEventWinnerDetail(EventSVO svo);
    
    /**
     * 프로모션배너 목록조회
     * @author goldfish
     * @since 2019. 5. 23.
     * @param intgEventIds
     * @return
     */
    List<EventRVO> getPromotionBannerList(EventPromotionBannerSVO svo);
    
    /**
     * 나의 당첨여부 확인
     * @author goldfish
     * @since 2019. 7. 29.
     * @param svo
     * @return
     */
    Boolean checkMyEventWin(EventSVO svo);
    
    /**
     * 메인 : 출석체크 이벤트 존재 여부 조회
     * @author goldfish
     * @since 2019. 8. 2.
     * @return
     */
    String getAttendenceEvent(EventSVO svo);

    /**
     * @author soom1021
     * @since 2019. 10. 25.
     * @param svo
     * @return
     */
    public List<EventRVO> selectEventListForSearch(EventPromotionBannerSVO svo);
    
    public boolean insertSurvey(SurveyInfoSVO svo);
}
