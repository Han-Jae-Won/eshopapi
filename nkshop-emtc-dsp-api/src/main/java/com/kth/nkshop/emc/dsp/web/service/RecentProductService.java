package com.kth.nkshop.emc.dsp.web.service;

import com.kth.nkshop.emc.common.exception.CustomException;
import com.kth.nkshop.emtc.domain.dsp.product.RecentProductSVO;

import java.util.List;

public interface RecentProductService {
    List<String> getRecentProduct(RecentProductSVO recentProductSVO) throws CustomException;
    List<String> getRecentProductNew(RecentProductSVO recentProductSVO) throws CustomException;
    List<String> getNoUserRecentProductSummary (RecentProductSVO recentProductSVO);
}
