package com.kth.nkshop.emtc.dsp.api.dao.maindb;

import com.kth.nkshop.emtc.domain.dsp.search.SchDspPageRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SchInfoSVO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface SchDspPageMainDbMapper {
    List<SchDspPageRVO> getSchDspPageList(SchInfoSVO schInfoSVO);
}
