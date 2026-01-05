package com.kth.nkshop.emc.cstord.web.service.impl;

import static com.kth.nkshop.emc.common.util.CodeConstants.EC;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_006;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MMR_CLSF_CD_002;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MMR_CLSF_CD_003;
import static com.kth.nkshop.emc.common.util.CodeConstants.ORD_MDA_CD_MOB;
import static com.kth.nkshop.emc.common.util.CodeConstants.ORD_MDA_CD_WEB;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_61;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_65;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;
import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.toList;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.IntStream;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.google.common.collect.ImmutableMap;
import com.kth.nkshop.emc.common.tvapp.util.WebUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlSchdInfoListRVO;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class CstOrdData {

    @Autowired
    private CstOrdApi ordApi;

    @Autowired
    private CstOrdData self;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
    private SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyyMMddHHmmss");

    private Date parseDateTime(String dateTime) {
        Date result = null;
        try {
            result = dateTimeFormat.parse(dateTime);
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result;
    }

    private Long parseDateTimeLong(String dateTime, long defaultValue) {
        Date date = parseDateTime(dateTime);
        return date == null ? defaultValue : date.getTime();
    }

    private Long parseDateTimeLong(String dateTime) {
        return parseDateTimeLong(dateTime, 0);
    }

    public String cstId() {
        return SessionUtil.getCstId();
    }

    public Map<String, Object> mlNow() {
        MlSchdInfoListRVO selected = null;
        boolean nowOn   = false;
        int days        = 15;
        int count       = 3;

        try {
            Long curTime = System.currentTimeMillis();
            // 현재 on + 이전 편성
            List<MlSchdInfoListRVO> schdList = IntStream.range(0, days).mapToObj(i -> {
                try {
                    String dt = dateFormat.format(curTime - (86400000L * i));
                    return ordApi.getMLBScheduleList(dt, "001", "MC").stream()
                            .sorted(comparing(MlSchdInfoListRVO::getBrdBgnDtm).reversed())
                            // begin 이 현재 기준 이전
                            .filter(sch -> parseDateTimeLong(sch.getBrdBgnDtm()) <= curTime)
                            // end 가 현재 기준 이후(현재 on) 또는 mlPctrPlayUrlAddr 이 존재 (방송 종료 후 vod 생성 완료)
                            .filter(sch -> parseDateTimeLong(sch.getBrdClDtm()) > curTime || StringUtils.isNotBlank(sch.getMlPctrPlayUrlAddr()))
                            .limit(count)
                            .collect(toList());
                } catch (Exception e) {
                    log.warn(e.getMessage(), e);
                    return null;
                }
            }).filter(Objects::nonNull).flatMap(l -> l.stream()).limit(count).collect(toList());
            // 현재 on 찾기
            selected = schdList.stream().filter(sch -> parseDateTimeLong(sch.getBrdClDtm()) > curTime).findFirst().orElse(null);
            if (selected == null) {
                // 현재 on 아님, 이전 vod 랜덤 선택
                if (CollectionUtils.isNotEmpty(schdList)) {
                    int randIndex = RandomUtils.nextInt(0, CollectionUtils.size(schdList));
                    selected = schdList.get(randIndex);
                }
            } else {
                // 현재 on
                nowOn = true;
            }
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return ImmutableMap.<String, Object>builder()
                .put("mlOnYn"           , nowOn ? "Y" : "N")
                .put("mlOnBrdSchdId"    , selected == null ? "" : StringUtils.defaultString(selected.getBrdSchdId()))
                .put("mlOnPlayUrlAddr"  , selected == null ? "" : StringUtils.defaultString((nowOn ? selected.getPctrPlayUrlAddr() : selected.getMlPctrPlayUrlAddr())))
                .build();
    }

}
