package com.kth.nkshop.emtc.dsp.api.service.impl;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoAddInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspCrnMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspCrnPgmRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspCrnSVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspPageImgRVO;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.DisplayEMCMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.model.DspCrnEnum;
import com.kth.nkshop.emtc.dsp.api.service.CommInfoService;
import com.kth.nkshop.emtc.dsp.api.service.CrnProcService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class PgmDataProcImpl implements CrnProcService {

    private final DisplayEMCMainDbMapper displayEMCMainDbMapper;
    private final CommInfoService commInfoService;

    private static final String CLS_CD_ID = "BASE";
    private static final String CD_GRP_ID = "BASE_PGM";

    @Override
    public DspCrnEnum getSupportedCrnType() {
        return DspCrnEnum.PGM; // "0028"
    }

    @Override
    public void processData(String dpPageCrnId, DspCrnSVO dspCrnSVO, DspCrnMasterRVO responseModel) throws RestException {
        //PGM 목록 추가
        List<DspCrnPgmRVO> dspCrnPgmList = displayEMCMainDbMapper.selectDspPageIdList(dspCrnSVO);

        if (CollectionUtils.isNotEmpty(dspCrnPgmList)) {
            for (DspCrnPgmRVO rvo : dspCrnPgmList) {
                String clsCdId = CLS_CD_ID;
                String cdGrpId = CD_GRP_ID;
                String cdVal = rvo.getDpPageId();

                // 공통정보 조회 및 null 체크
                try {
                    CommInfoRVO commInfoDetail = commInfoService.commInfoDetail(clsCdId, cdGrpId, cdVal);
                    if (commInfoDetail != null) {
                        // (PGM 명)
                        String dpPageNm = commInfoDetail.getCdValNm();
                        rvo.setDpPageNm(StringUtils.hasText(dpPageNm) ? dpPageNm : "");
                        // (기획전 PAGE ID)
                        String pgmDpPageId = commInfoDetail.getCdVal();
                        rvo.setPgmDpPageId(StringUtils.hasText(pgmDpPageId) ? pgmDpPageId : "");

                        // 추가정보1
                        List<CommInfoAddInfoRVO> addInfoList = commInfoDetail.getAddInfoList();
                        if (CollectionUtils.isNotEmpty(addInfoList)) {
                            List<CommInfoAddInfoRVO> filteredList = addInfoList.stream()
                                    .filter(item -> "0".equals(item.getAddInfoId()))
                                    .collect(Collectors.toList());
                            rvo.setCommInfoAddInfoRVOList(filteredList);
                        }
                    }
                } catch (Exception e) {
                    log.warn("공통정보 조회 실패 - dpPageId: {}, error: {}", rvo.getDpPageId(), e.getMessage());
                }

                // 기획PGM대표이미지 조회
                try {
                    DspPageImgRVO dlgImg = displayEMCMainDbMapper.selectDspPageImgList(rvo.getDpPageId(), "30");
                    rvo.setDlgImg(dlgImg);
                } catch (Exception e) {
                    log.warn("대표이미지 조회 실패 - dpPageId: {}, error: {}", rvo.getDpPageId(), e.getMessage());
                }
            }
        }

        responseModel.setDspCrnPgmList(dspCrnPgmList);
    }
}