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

package com.kth.nkshop.emtc.dsp.api.dao.dspdb;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO;

/**
 * [class 설명] 
 *
 * @author sehun
 * @since 2019. 5. 28.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 28.    sehun        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface BroadcastNotificationDspDbMapper {

    BroadcastNotificationSaveSVO selectbroadcastNtfcAlreadyAddYn(@Param("cstId") String cstId, @Param("prdId") String prdId);
    
    int selectBroadcastNtfcCnt(BroadcastNotificationSVO svo);

    List<BroadcastNotificationRVO> selectBroadcastNtfc(BroadcastNotificationSVO svo);

    BroadcastNotificationRVO selectBroadcastNtfcDetail(BroadcastNotificationDetailSVO svo);
}
