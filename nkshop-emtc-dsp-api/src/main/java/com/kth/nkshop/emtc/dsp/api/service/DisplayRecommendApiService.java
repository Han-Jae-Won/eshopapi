package com.kth.nkshop.emtc.dsp.api.service;

import java.util.List;
import java.util.Map;

import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;

public interface DisplayRecommendApiService {
	
	public List<Map<String, Object>> getRecommendGnbPrdIds(String ctgrCdId, String tmplNo, String dpCrnNo, int currentPage, int rowsPerPage);
}
