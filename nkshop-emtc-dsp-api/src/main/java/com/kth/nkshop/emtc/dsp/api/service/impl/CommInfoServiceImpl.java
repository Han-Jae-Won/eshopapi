package com.kth.nkshop.emtc.dsp.api.service.impl;


import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoSVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.GftsPopularBrndRVO;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.CommInfoMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.CommInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommInfoServiceImpl implements CommInfoService {
    @Autowired
    private CommInfoMainDbMapper commInfoMainDbMapper;

    @Override
    public CommInfoRVO commInfoDetail(String clsCdId, String cdGrpId, String cdVal) {
        return commInfoMainDbMapper.commInfoDetail(clsCdId, cdGrpId, cdVal);
    }

    @Override
    public List<GftsPopularBrndRVO> getGiftshowPopularBrandList(String clsCdId, String cdGrpId) {
        return commInfoMainDbMapper.getGiftshowPopularBrandList(clsCdId, cdGrpId);
    }

    @Override
    public List<CommInfoRVO> commInfoList(CommInfoSVO svo) {
        return commInfoMainDbMapper.commInfoList(svo.getClsCdId(), svo.getCdGrpId());
    }
}

