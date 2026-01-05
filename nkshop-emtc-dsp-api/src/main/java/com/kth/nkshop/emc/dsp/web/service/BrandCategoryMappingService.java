package com.kth.nkshop.emc.dsp.web.service;

import com.kth.nkshop.emc.common.exception.RestException;

import java.util.Map;

public interface BrandCategoryMappingService {
    Map<String, String> readBrandCategoryMappingCsv(int keyIndex, int valueIndex) throws RestException;
    Map<String, String> readBrandCategoryMappingCsvCachePut(int keyIndex, int valueIndex) throws RestException;
}
