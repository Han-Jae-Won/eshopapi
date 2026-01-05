package com.kth.nkshop.emtc.dsp.api.service.impl;


import com.kth.nkshop.emtc.domain.dsp.search.SchQckSrchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchQckSrchSVO;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.SchQckSrchMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.SchQckSrchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SchQckSrchServiceImpl implements SchQckSrchService {

    private final SchQckSrchMainDbMapper schQckSrchMainDbMapper;

    @Override
    public SchQckSrchRVO getSchQckSrchInfo(SchQckSrchSVO schQckSrchSVO) {
        return schQckSrchMainDbMapper.getSchQckSrchInfo(schQckSrchSVO);
    }
}

