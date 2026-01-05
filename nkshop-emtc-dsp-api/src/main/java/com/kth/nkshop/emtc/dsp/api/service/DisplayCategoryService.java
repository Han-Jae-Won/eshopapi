package com.kth.nkshop.emtc.dsp.api.service;

import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;

import java.util.List;

public interface DisplayCategoryService {
    List<DisplayCategoryRVO> getDisplayCategoryList(String ctgrCdId);
    List<DisplayCategoryRVO> getMenuDisplayCategoryList(String expoMdaTpCd);
}
