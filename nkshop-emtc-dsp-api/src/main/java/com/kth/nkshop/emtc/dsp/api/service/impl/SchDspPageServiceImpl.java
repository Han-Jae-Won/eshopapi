package com.kth.nkshop.emtc.dsp.api.service.impl;


import com.kth.nkshop.emtc.domain.dsp.search.SchDspPageRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchInfoSVO;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.SchDspPageMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.SchDspPageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SchDspPageServiceImpl implements SchDspPageService {
    private final SchDspPageMainDbMapper schDspPageMainDbMapper;

    @Override
    public List<SchDspPageRVO> getSchDspPageList(SchInfoSVO schInfoSVO) {
        List<String> dmTpCds = schInfoSVO.getDmTpCds();
        List<SchDspPageRVO> result = new ArrayList<>();
        
        // 재조회용 공통 DTO 생성 (dpYn, pageClsfCd는 쿼리에 하드코딩되어 있으므로 dmTpCds만 설정)
        SchInfoSVO retrySVO = new SchInfoSVO();
        
        if (dmTpCds != null && dmTpCds.size() == 1 && dmTpCds.contains("99")) {
            // 1. dmTpCds가 ["99"]만 들어오면 먼저 ["99", "10"]으로 조회
            retrySVO.setDmTpCds(Arrays.asList("99", "10"));
            result = schDspPageMainDbMapper.getSchDspPageList(retrySVO);
            
            // 없으면 ["20"]만으로 재조회
            if (result == null || result.isEmpty()) {
                retrySVO.setDmTpCds(Arrays.asList("20"));
                result = schDspPageMainDbMapper.getSchDspPageList(retrySVO);
            }
        } else if (dmTpCds != null && dmTpCds.size() == 2 && dmTpCds.contains("99") && dmTpCds.contains("10")) {
            // 2. dmTpCds가 ["99", "10"]으로 들어오면 ["99", "10"]으로 조회
            result = schDspPageMainDbMapper.getSchDspPageList(schInfoSVO);
            // 없으면 ["20"]만으로 재조회
            if (result == null || result.isEmpty()) {
                retrySVO.setDmTpCds(Arrays.asList("20"));
                result = schDspPageMainDbMapper.getSchDspPageList(retrySVO);
            }
        } else if (dmTpCds != null && dmTpCds.size() == 2 && dmTpCds.contains("99") && dmTpCds.contains("20")) {
            // 3. dmTpCds가 ["99", "20"]으로 들어오면 ["99", "20"]으로 조회
            result = schDspPageMainDbMapper.getSchDspPageList(schInfoSVO);
            
            // 없으면 ["10"]만으로 재조회
            if (result == null || result.isEmpty()) {
                retrySVO.setDmTpCds(Arrays.asList("10"));
                result = schDspPageMainDbMapper.getSchDspPageList(retrySVO);
            }
        } else {
            // 그 외의 경우는 원래대로 조회
            result = schDspPageMainDbMapper.getSchDspPageList(schInfoSVO);
        }
        
        return result;
    }
}

