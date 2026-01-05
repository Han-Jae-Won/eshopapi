package com.kth.nkshop.emtc.dsp.api.service;

import com.kth.nkshop.emtc.domain.dsp.display.DpPageCnrPrdRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DpPageCrnPrdGrpRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspCrnCpnRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspCrnCtntRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspCrnDtlArcRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspCrnMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspCrnSVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspPageCrnRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspPageSVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackProductImageRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductCompListRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.DisplayEmcDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.DisplayEMCMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.model.DspCrnEnum;
import com.kth.nkshop.emtc.dsp.api.model.GradeExpoMmrClsfCdEnum;
import com.kth.nkshop.emtc.dsp.api.model.ProductSummarySVO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CrnDataService {
    private static final Logger log = LoggerFactory.getLogger(CrnDataService.class);

    private final DisplayEMCMainDbMapper displayEMCMainDbMapper;
    private final DisplayEmcDspDbMapper displayEmcDspDbMapper;

    // ===== 상품 관련 메서드들 =====

    /**
     * 상품 상세 조회
     */
    public List<ProductSummaryRVO> getProductSummaryList(List<DpPageCnrPrdRVO> prdList, DspCrnSVO dspCrnSVO) {
        String cstId = dspCrnSVO.getCstId();
        String cstGdTpCd = dspCrnSVO.getCstGdTpCd();
        String cstClsfCd = dspCrnSVO.getCstClsfCd();

        String gradeExpoMmrClsfCd = GradeExpoMmrClsfCdEnum.toEnum(cstGdTpCd, cstClsfCd).getCode();
        boolean activeOnly = !DspCrnEnum.DISCOUNT_HOME.equals(DspCrnEnum.lookup(dspCrnSVO.getDpCrnNo()))
                && !DspCrnEnum.DISCOUNT_SPDP.equals(DspCrnEnum.lookup(dspCrnSVO.getDpCrnNo()))
                && !DspCrnEnum.PAYBOOC_DISCOUNT_SPDP.equals(DspCrnEnum.lookup(dspCrnSVO.getDpCrnNo()));

        ProductSummarySVO productSummarySVO = new ProductSummarySVO(prdList, cstId, gradeExpoMmrClsfCd, cstClsfCd, activeOnly);

        return  displayEmcDspDbMapper.getProductSummaryList(productSummarySVO);
    }

    /**
     * 상품 요약 정보 병합
     */
    public void mergeProductSummaries(List<DpPageCnrPrdRVO> prdList, List<ProductSummaryRVO> summaryList) {
        Map<String, ProductSummaryRVO> summaryMap = summaryList.stream()
                .collect(Collectors.toMap(ProductSummaryRVO::getDpPrdId, Function.identity(), (a, b) -> a));

        prdList.removeIf(prd -> summaryMap.get(prd.getPrdId()) == null);

        prdList.forEach(prd -> {
            ProductSummaryRVO summary = summaryMap.get(prd.getPrdId());
            summary.setPrdId(prd.getPrdId());
            if (!StringUtils.isBlank(summary.getPkprdId())) {
                List<PackProductImageRVO> pkprdImgList = displayEmcDspDbMapper.getPkprdImgList(summary.getPkprdId());
                if (CollectionUtils.isNotEmpty(pkprdImgList)) {
                    summary.setPkprdImgList(pkprdImgList);
                }
            }
            prd.setPrdSummary(summary);
        });
    }

    /**
     * 상품그룹 목록에 요약 정보 추가
     */
    public void makePrdGrpListWithSummary(List<DpPageCrnPrdGrpRVO> prdGrpList, DspCrnSVO dspCrnSVO) {
        if (CollectionUtils.isEmpty(prdGrpList)) {
            return;
        }

        // 1. 모든 prdGrp의 prdList를 하나로 합치기
        List<DpPageCnrPrdRVO> allPrdList = prdGrpList.stream()
                .filter(prdGrp -> CollectionUtils.isNotEmpty(prdGrp.getPrdList()))
                .flatMap(prdGrp -> prdGrp.getPrdList().stream())
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(allPrdList)) {
            return;
        }

        // 2. 전체 상품에 대해 쿼리 한 번만 실행
        List<ProductSummaryRVO> allPrdSummaryList = getProductSummaryList(allPrdList, dspCrnSVO);

        // 3. 상품 ID를 키로 하는 Map 생성 (빠른 조회를 위해)
        Map<String, ProductSummaryRVO> summaryMap = allPrdSummaryList.stream()
                .collect(Collectors.toMap(ProductSummaryRVO::getDpPrdId, Function.identity(), (a, b) -> a));

        // 4. 각 그룹별로 해당하는 summary 정보 매핑
        prdGrpList.forEach(prdGrp -> {
            List<DpPageCnrPrdRVO> prdList = prdGrp.getPrdList();
            if (CollectionUtils.isEmpty(prdList)) {
                return;
            }

            // 해당 그룹의 상품들에 대한 summary만 필터링
            List<ProductSummaryRVO> prdSummaryList = prdList.stream()
                    .map(prd -> summaryMap.get(prd.getPrdId()))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            mergeProductSummaries(prdList, prdSummaryList);
        });
    }

    /**
     * 기획전 기반 상품 목록 설정
     */
    public void setDspCrnPrdListBySpdp(String spdpId, DspCrnMasterRVO responseModel, DspCrnSVO dspCrnSVO) {
        DspPageSVO dspPageSVO = DspPageSVO.forSpdp(spdpId, dspCrnSVO);

        List<DspPageCrnRVO> crnList = displayEMCMainDbMapper.getDspPageCrnList(dspPageSVO);
        Integer prdExpoCont = responseModel.getDtlInfo().getPrdExpoCont();

        int prdCount = 0;
        Set<String> prdIdSet = new HashSet<>();
        List<DpPageCnrPrdRVO> spdpPrdList = new ArrayList<>();

        for (DspPageCrnRVO crn : crnList) {
            int remainCount = prdExpoCont != null ? prdExpoCont - prdCount : Integer.MAX_VALUE;
            if (remainCount <= 0) break;

            List<DpPageCnrPrdRVO> prdList = displayEMCMainDbMapper.selectDpPageCrnPrdListForSpdp(crn.getDpPageCrnId());
            prdList.removeIf(prd -> prdIdSet.contains(prd.getPrdId()));
            if (CollectionUtils.isEmpty(prdList)) {
                continue;
            }

            List<ProductSummaryRVO> prdSummaryList = getProductSummaryList(prdList, dspCrnSVO);
            if (CollectionUtils.isEmpty(prdSummaryList)) continue;

            mergeProductSummaries(prdList, prdSummaryList);
            spdpPrdList.addAll(prdList);
            prdCount += prdList.size();
            prdList.forEach(prd -> prdIdSet.add(prd.getPrdId()));
        }

        if (prdExpoCont != null && spdpPrdList.size() > prdExpoCont) {
            responseModel.setPrdList(spdpPrdList.subList(0, prdExpoCont));
        } else {
            responseModel.setPrdList(spdpPrdList);
        }
    }

    // ===== 아키텍처 관련 메서드들 =====

    /**
     * 구좌 상세 아키텍처별 데이터 설정
     */
    public void setDspCrnDtlArcModels(String dpPageCrnId, DspCrnSVO dspCrnSVO, DspCrnMasterRVO responseModel) {
        List<DspCrnDtlArcRVO> dpCnrDtlArcList = displayEMCMainDbMapper.selectDpCrnDtlArcList(responseModel.getDpCrnNo());

        if (dpCnrDtlArcList == null || dpCnrDtlArcList.isEmpty()) {
            return;
        }

        responseModel.setDpCnrDtlArcList(dpCnrDtlArcList);

        for (DspCrnDtlArcRVO arc : dpCnrDtlArcList) {
            loadDataByArchitecture(dpPageCrnId, arc.getDpCrnDtlArcVal(), dspCrnSVO, responseModel);
        }
    }

    /**
     * 아키텍처별 데이터 로드
     */
    private void loadDataByArchitecture(String dpPageCrnId, String arcVal, DspCrnSVO dspCrnSVO, DspCrnMasterRVO responseModel) {
        try {
            boolean isPreview = responseModel.isPreview();
            switch (arcVal) {
                case "01": // 테마
                    DspCrnCtntRVO themeInfo = displayEMCMainDbMapper.selectDpPageCnrCtnt(dpPageCrnId, "10", isPreview);
                    if (themeInfo != null) {
                        responseModel.setThemeInfo(themeInfo);
                    }
                    break;

                case "02": // 상품 목록
                    List<DpPageCnrPrdRVO> prdList = displayEMCMainDbMapper.selectDpPageCnrPrdList(
                            dpPageCrnId, responseModel.getDtlInfo().getPrdExpoCont(), isPreview);

                    if (CollectionUtils.isEmpty(prdList)) return;

                    List<ProductSummaryRVO> prdSummaryList = getProductSummaryList(prdList, dspCrnSVO);
                    if (CollectionUtils.isEmpty(prdSummaryList)) prdSummaryList = new ArrayList<>();

                    mergeProductSummaries(prdList, prdSummaryList);
                    responseModel.setPrdList(prdList);
                    break;

                case "03": // 카테고리/상품그룹
                    List<DpPageCrnPrdGrpRVO> prdGrpList = displayEMCMainDbMapper.selectDpPageCnrPrdGrpList(
                            dpPageCrnId, responseModel.getDtlInfo().getPrdExpoCont(), isPreview);
                    if (CollectionUtils.isEmpty(prdGrpList)) return;

                    makePrdGrpListWithSummary(prdGrpList, dspCrnSVO);
                    responseModel.setPrdGrpList(prdGrpList);
                    break;

                case "04": // 이미지 목록
                    List<DspCrnCtntRVO> ctntList = displayEMCMainDbMapper.selectDpPageCnrCtntList(dpPageCrnId, "20", isPreview);
                    if (ctntList != null) {
                        responseModel.setDpPageCnrCtntList(ctntList);
                    }
                    break;

                case "05": // 이미지/상품그룹
                    List<DpPageCrnPrdGrpRVO> imgPrdGrpList = displayEMCMainDbMapper.selectDpPageCnrPrdGrpList(
                            dpPageCrnId, null, isPreview);
                    if (imgPrdGrpList != null) {
                        makePrdGrpListWithSummary(imgPrdGrpList, dspCrnSVO);
                        responseModel.setImgPrdGrpList(imgPrdGrpList);
                    }
                    break;

                case "06": // 아이콘 배너 목록
                    List<DspCrnCtntRVO> iconBnrList = displayEMCMainDbMapper.selectDpPageCnrCtntList(dpPageCrnId, "30", isPreview);
                    if (iconBnrList != null) {
                        responseModel.setIconBnrList(iconBnrList);
                    }
                    break;

                case "07": // 동영상 URL 목록
                    List<DspCrnCtntRVO> urlList = displayEMCMainDbMapper.selectDpPageCnrCtntList(dpPageCrnId, "50", isPreview);
                    if (urlList != null) {
                        responseModel.setUrlList(urlList);
                    }
                    break;

                case "08": // 쿠폰 목록
                    List<DspCrnCpnRVO> cpnList = displayEMCMainDbMapper.selectDpCrnCpnList(dpPageCrnId, dspCrnSVO.getCstId(), isPreview);
                    if (cpnList != null) {
                        responseModel.setCpnList(cpnList);
                    }
                    break;

                case "09": // 이미지/동영상 목록
                    List<DspCrnCtntRVO> imgVideoList = displayEMCMainDbMapper.selectDpPageCnrCtntList(dpPageCrnId, "40", isPreview);
                    if (imgVideoList != null) {
                        responseModel.setImgVideoList(imgVideoList);
                    }
                    break;
                case "10": //유의사항 html 목록
                    List<DspCrnCtntRVO> cautionList = displayEMCMainDbMapper.selectDpPageCnrCtntList(dpPageCrnId, "60", isPreview);
                    if (cautionList != null) {
                        responseModel.setDpPageCnrCtntList(cautionList);
                    }
                default:
                    log.debug("지원하지 않는 아키텍처 타입: {}", arcVal);
                    break;
            }
        } catch (Exception e) {
            log.error("아키텍처 타입 {} 데이터 로드 중 오류: {}", arcVal, e.getMessage(), e);
        }
    }

}