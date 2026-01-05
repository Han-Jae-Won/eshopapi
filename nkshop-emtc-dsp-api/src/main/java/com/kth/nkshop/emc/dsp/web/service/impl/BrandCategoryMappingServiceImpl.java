package com.kth.nkshop.emc.dsp.web.service.impl;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.dsp.web.service.BrandCategoryMappingService;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.dsp.api.service.CommInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

import static com.kth.nkshop.emc.dsp.web.config.XRedisConfig.*;

@Service
@RequiredArgsConstructor
public class BrandCategoryMappingServiceImpl implements BrandCategoryMappingService {

    private final CommInfoService commInfoService;

    @Value("${file.download.path}")
    private String fileDownloadPath;

    @Override
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_60S
            , condition     = CACHE_ON_CONDITION
            , cacheNames    = KEY_B2C_DP_BRAND_CATEGORY_MAP
            , key           = "{ #keyIndex, #valueIndex }")
    public Map<String, String> readBrandCategoryMappingCsv(int keyIndex, int valueIndex) throws RestException {
        CommInfoRVO ctgrLinkInfo = commInfoService.commInfoDetail("BASE", "BASE_CTGR", "ctgrLink");
        String fullPath = getFullPath(ctgrLinkInfo);

        Map<String, String> mappingMap = new HashMap<>();

        try {
            File csvFile = new File(fullPath);
            if (!csvFile.exists()) {
                throw new RestException(HttpStatus.NOT_FOUND, "CSV 파일을 찾을 수 없습니다: " + fullPath);
            }

            if (!csvFile.isFile()) {
                throw new RestException(HttpStatus.BAD_REQUEST, "파일이 아닙니다: " + fullPath);
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(Files.newInputStream(Paths.get(fullPath)), StandardCharsets.UTF_8))) {
                String line;

                while ((line = br.readLine()) != null) {
                    String[] fields = line.split(",");

                    // fields[1]: ctgrCdId, fields[2]: brndId
                    if (fields.length > Math.max(keyIndex, valueIndex)) {
                        String key = fields[keyIndex];
                        String value = fields[valueIndex];
                        mappingMap.put(key, value);
                    }
                }
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return mappingMap;
    }

    private String getFullPath(CommInfoRVO ctgrLinkInfo) throws RestException {
        if (ctgrLinkInfo == null) {
            throw new RestException(HttpStatus.NOT_FOUND, "카테고리 링크 정보를 찾을 수 없습니다.");
        }

        if (ctgrLinkInfo.getAddInfoList() == null || ctgrLinkInfo.getAddInfoList().isEmpty()) {
            throw new RestException(HttpStatus.NOT_FOUND, "첨부 파일 정보가 없습니다.");
        }

        String attFlPtNm = ctgrLinkInfo.getAddInfoList().get(0).getAttFlPtNm();
        String attFlNm = ctgrLinkInfo.getAddInfoList().get(0).getAttFlNm();
        return fileDownloadPath + attFlPtNm.replace("/d2/", "/") + attFlNm;
    }

    @Override
    @CachePut(cacheManager = XREDIS_CACHE_MANAGER_TTL_60S
            , condition     = CACHE_ON_CONDITION
            , cacheNames    = KEY_B2C_DP_BRAND_CATEGORY_MAP
            , key           = "{ #keyIndex, #valueIndex }")
    public Map<String, String> readBrandCategoryMappingCsvCachePut(int keyIndex, int valueIndex) throws RestException {
        return readBrandCategoryMappingCsv(keyIndex, valueIndex);
    }
}
