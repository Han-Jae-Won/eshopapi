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

package com.kth.nkshop.emtc.dsp.api.dao.maindb;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;
import com.kth.nkshop.emtc.domain.dsp.event.ApplicationEventRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventPromotionBannerSVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventSVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventWinnerDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventWinnerRVO;
import com.kth.nkshop.emtc.domain.dsp.event.NoticeEventRVO;
import com.kth.nkshop.emtc.domain.dsp.event.SurveyEventRVO;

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

@Mapper
@Repository
public interface EventMainDbMapper {

    /**
     * @param svo
     * @return
     */
    List<EventRVO> selectEventList(EventSVO svo);

    /**
     * @param svo
     * @return
     */
    EventDetailRVO selectEventDetail(EventSVO svo);

    /**
     * @param svo
     * @return
     */
    NoticeEventRVO selectNoticeEvent(EventSVO svo);

    /**
     * @param svo
     * @return
     */
    ApplicationEventRVO selectApplicationEvent(EventSVO svo);

    /**
     * @param svo
     * @return
     */
    SurveyEventRVO selectSurveyEvent(EventSVO svo);

    /**
     * @param svo
     * @return
     */
    List<EventWinnerRVO> selectEventWinnerList(EventSVO svo);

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

}
