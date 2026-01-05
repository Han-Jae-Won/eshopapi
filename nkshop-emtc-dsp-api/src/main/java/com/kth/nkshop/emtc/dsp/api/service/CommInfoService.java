package com.kth.nkshop.emtc.dsp.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoSVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.GftsPopularBrndRVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CommInfoService {
    CommInfoRVO commInfoDetail(String clsCdId, String cdGrpId, String cdVal) throws RestException;

    List<GftsPopularBrndRVO> getGiftshowPopularBrandList(@Param("clsCdId") String clsCdId, @Param("cdGrpId") String cdGrpId);

    List<CommInfoRVO> commInfoList(CommInfoSVO svo);
}
