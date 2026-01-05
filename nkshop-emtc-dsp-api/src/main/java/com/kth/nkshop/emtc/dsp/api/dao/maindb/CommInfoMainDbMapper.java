package com.kth.nkshop.emtc.dsp.api.dao.maindb;

import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.GftsPopularBrndRVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CommInfoMainDbMapper {
    CommInfoRVO commInfoDetail(@Param("clsCdId") String clsCdId,
                               @Param("cdGrpId") String cdGrpId,
                               @Param("cdVal") String cdVal);

    List<GftsPopularBrndRVO> getGiftshowPopularBrandList(@Param("clsCdId") String clsCdId, @Param("cdGrpId") String cdGrpId);

    List<CommInfoRVO> commInfoList(@Param("clsCdId") String clsCdId, @Param("cdGrpId") String cdGrpId);
}
