package com.kth.nkshop.emtc.dsp.api.dao.dspdbwritable;

import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Mapper
@Repository
public interface MobileLiveBroadcastNotificationHistoryWritableMapper {

    int insertAddHistory(@Param("mlBrdNtfcHngClsfCd") String mlBrdNtfcHngClsfCd, @Param("instprId") String instprId, @Param("vo")  BroadcastNotificationSaveSVO vo);
    int insertRemoveHistory(@Param("mlBrdNtfcHngClsfCd") String mlBrdNtfcHngClsfCd, @Param("instprId") String instprId, @Param("vo") BroadcastNotificationRemoveSVO vo);

}
