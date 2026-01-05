package com.kth.nkshop.emtc.dsp.api.service;

import com.kth.nkshop.emtc.dsp.api.model.DspCrnEnum;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Slf4j
@Component
@RequiredArgsConstructor
public class CrnProcServiceFactory {

    private final List<CrnProcService> procServices;
    private final Map<String, CrnProcService> serviceMap = new HashMap<>();

    @PostConstruct
    public void init() {
        procServices.forEach(service -> {
            DspCrnEnum crnType = service.getSupportedCrnType();
            serviceMap.put(crnType.getDpCrnNo(), service);
            log.info("구좌 처리 서비스 등록: {} -> {}", crnType, service.getClass().getSimpleName());
        });
    }

    public CrnProcService getService(String dpCrnNo) {
        return serviceMap.get(dpCrnNo);
    }
}