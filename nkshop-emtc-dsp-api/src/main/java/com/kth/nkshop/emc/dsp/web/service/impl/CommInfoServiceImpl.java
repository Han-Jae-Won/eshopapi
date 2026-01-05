package com.kth.nkshop.emc.dsp.web.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.dsp.web.service.CommInfoService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoSVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service("DspCommInfoServiceImpl")
@RequiredArgsConstructor
public class CommInfoServiceImpl implements CommInfoService {
    @Autowired
    private RestUtil restUtil;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${file.download.path}")
    private String fileDownloadPath;

    /**
     * 전시 API URL
     */
    @Value("${api.dsp.url}")
    private String dspApiUrl;

    @Override
    @SuppressWarnings("unchecked")
    public RestResponse<CommInfoRVO> commInfoDetail(String clsCdId, String cdGrpId, String cdVal) throws RestException {
        RestResponse<CommInfoRVO> restResp = null;
        StringBuilder url = new StringBuilder(dspApiUrl);
        url.append("/commInfo/commInfoDetail");
        url.append("?clsCdId=").append(clsCdId);
        url.append("&cdGrpId=").append(cdGrpId);
        url.append("&cdVal=").append(cdVal);

        try {
            restResp = (RestResponse<CommInfoRVO>) restUtil
                    .sendGETRestFul(url.toString(), RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return restResp;
    }

    @Override
    public RestResponse<List<CommInfoRVO>> commInfoList(CommInfoSVO svo) throws RestException {
        ParameterizedTypeReference<RestResponse<List<CommInfoRVO>>> typeRef =
                new ParameterizedTypeReference<RestResponse<List<CommInfoRVO>>>() {
                };

        try {
            RestResponse<List<CommInfoRVO>> restResp =
                    restUtil.sendPOSTRestFul(dspApiUrl + "/commInfo/commInfoList", svo, typeRef, restUtil.getHeader());

            if (restResp == null) {
                return new RestResponse<>(
                        Collections.emptyList(),
                        String.valueOf(HttpStatus.OK.value()),
                        "데이터가 없습니다"
                );
            }

            return restResp;
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
    }

    /**
     * CSV 파일 내용을 읽어서 반환
     * DSP API의 CommInfoAPIController를 호출합니다.
     */
    @Override
    public List<String> readCsvFile(String filePath, String fileName) throws RestException {
        List<String> csvLines = new ArrayList<>();

        try {
            // 파일 시스템 경로 구성
            String fullPath = fileDownloadPath + filePath.replace("/d2/", "/") + fileName;

            log.info("GiftishowServiceImpl.readCsvFile fullPath = {}", fullPath);

            File csvFile = new File(fullPath);
            if (!csvFile.exists()) {
                throw new RestException(HttpStatus.NOT_FOUND, "CSV 파일을 찾을 수 없습니다: " + fullPath);
            }

            if (!csvFile.isFile()) {
                throw new RestException(HttpStatus.BAD_REQUEST, "파일이 아닙니다: " + fullPath);
            }

            // CSV 파일 읽기
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(new FileInputStream(csvFile), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    csvLines.add(line);
                }
            }

            log.info("GiftishowServiceImpl.readCsvFile 파일 읽기 완료. 총 {} 줄", csvLines.size());

        } catch (RestException e) {
            throw e;
        } catch (Exception e) {
            log.error("CSV 파일 읽기 실패 filePath={}, fileName={}", filePath, fileName, e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "CSV 파일 읽기 실패: " + e.getMessage());
        }

        return csvLines;
    }
}
