package com.kth.nkshop.emtc.dsp.api.dao.dspdb;

import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DisplayCategoryDspDbMapper {
    List<DisplayCategoryRVO> getDisplayCategoryList(@Param("ctgrCdId") String ctgrCdId);
    List<DisplayCategoryRVO>getMenuDisplayCategoryList(DisplayCategorySVO svo);
}
