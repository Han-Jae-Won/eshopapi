package com.kth.nkshop.emtc.dsp.api.model;

import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO;
import lombok.Data;

import java.util.AbstractMap;
import java.util.List;
import java.util.Map;

@Data
public class MobileLiveNtfcResult {
    RestResponse<String> result;
    List<Map.Entry<String, Object>> history;

    public MobileLiveNtfcResult(RestResponse<String> result){
        this.result = result;
    }
    public MobileLiveNtfcResult(RestResponse<String> result, List<Map.Entry<String, Object>> svo){
        history = svo;
        this.result = result;
    }
}
