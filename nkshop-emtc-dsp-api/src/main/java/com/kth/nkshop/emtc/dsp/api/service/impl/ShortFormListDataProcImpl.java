package com.kth.nkshop.emtc.dsp.api.service.impl;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.display.DpPageCnrPrdRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspCrnMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspCrnSVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwProductRVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.DisplayEmcDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.model.DspCrnEnum;
import com.kth.nkshop.emtc.dsp.api.model.GradeExpoMmrClsfCdEnum;
import com.kth.nkshop.emtc.dsp.api.service.CrnDataService;
import com.kth.nkshop.emtc.dsp.api.service.CrnProcService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;

@Slf4j
@Component
@RequiredArgsConstructor
public class ShortFormListDataProcImpl implements CrnProcService {

    private final DisplayEmcDspDbMapper displayEmcDspDbMapper;
    private final CrnDataService crnDataService;

    @Override
    public DspCrnEnum getSupportedCrnType() {
        return DspCrnEnum.SHORT_FORM_LIST; // "0012"
    }

    @Override
    public void processData(String dpPageCrnId, DspCrnSVO dspCrnSVO, DspCrnMasterRVO responseModel) throws RestException {
        // 구좌 상세 아키텍처별 데이터 설정
        crnDataService.setDspCrnDtlArcModels(dpPageCrnId, dspCrnSVO, responseModel);

        // 숏폼 등록방식 정보 추출
        String vodInstTpCd = responseModel.getDtlInfo().getVodInstTpCd();
        String vodInstTpTrtVal = responseModel.getDtlInfo().getVodInstTpTrtVal();

        // 회원 등급 처리
        String cstGdTpCd = dspCrnSVO.getCstGdTpCd();
        String cstClsfCd = dspCrnSVO.getCstClsfCd();
        String gradeExpoMmrClsfCd = GradeExpoMmrClsfCdEnum.toEnum(cstGdTpCd, cstClsfCd).getCode();

        List<RvwProductRVO> vodProductList = new ArrayList<>();

        if ("10".equals(vodInstTpCd)) {
            // 프로그램 코드 방식
            vodProductList = displayEmcDspDbMapper.selectCrnPgmVodList(
                    vodInstTpTrtVal, cstClsfCd, gradeExpoMmrClsfCd
            );

        } else if ("20".equals(vodInstTpCd)) {
            // 상품 코드 방식
            List<DpPageCnrPrdRVO> prdList = responseModel.getPrdList();
            if (CollectionUtils.isNotEmpty(prdList)) {
                // 상품 코드 목록 추출
                List<String> productCodes = prdList.stream()
                        .filter(prd -> Objects.nonNull(prd.getPrdId()))
                        .map(DpPageCnrPrdRVO::getPrdId)
                        .collect(Collectors.toList());

                if (!productCodes.isEmpty()) {
                    vodProductList = displayEmcDspDbMapper.selectCrnPrdVodList(
                            productCodes, cstClsfCd, gradeExpoMmrClsfCd
                    );

                    // Java에서 dpPrfrRn 순으로 재정렬
                    Map<String, Integer> priorityMap = prdList.stream()
                            .filter(prd -> Objects.nonNull(prd.getPrdId()) && Objects.nonNull(prd.getDpPrfrRn()))
                            .collect(Collectors.toMap(
                                    DpPageCnrPrdRVO::getPrdId,
                                    DpPageCnrPrdRVO::getDpPrfrRn
                            ));

                    vodProductList = vodProductList.stream()
                            .sorted(Comparator.comparing(product ->
                                    priorityMap.getOrDefault(product.getPrdId(), Integer.MAX_VALUE)
                            ))
                            .collect(Collectors.toList());

                }
            }

        } else if ("30".equals(vodInstTpCd)) {
            // URL 직접 입력 방식
        }

        // VOD+상품 목록을 응답 모델에 설정
        responseModel.setVodProductList(vodProductList);
    }
}