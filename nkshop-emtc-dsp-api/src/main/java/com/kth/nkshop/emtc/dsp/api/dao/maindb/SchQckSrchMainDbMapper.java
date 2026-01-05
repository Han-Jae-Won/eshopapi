package com.kth.nkshop.emtc.dsp.api.dao.maindb;

import com.kth.nkshop.emtc.domain.dsp.search.SchQckSrchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchQckSrchSVO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface SchQckSrchMainDbMapper {
    SchQckSrchRVO getSchQckSrchInfo(SchQckSrchSVO searchQckSrchSVO);
}
