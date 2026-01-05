package com.kth.nkshop.emc.dsp.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoSVO;

import java.util.List;

public interface CommInfoService {
    RestResponse<CommInfoRVO> commInfoDetail(String clsCdId, String cdGrpId, String cdVal) throws RestException;

    RestResponse<List<CommInfoRVO>> commInfoList(CommInfoSVO svo) throws RestException;

    /**
     * CSV 파일 내용을 읽어서 반환
     * @param filePath 파일 경로
     * @param fileName 파일명
     * @return CSV 파일 내용 (줄 단위 리스트)
     */
    List<String> readCsvFile(String filePath, String fileName) throws RestException;
}
