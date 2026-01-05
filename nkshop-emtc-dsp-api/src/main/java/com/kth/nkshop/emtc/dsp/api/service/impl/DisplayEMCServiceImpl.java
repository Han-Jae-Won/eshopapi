package com.kth.nkshop.emtc.dsp.api.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.dsp.web.service.impl.DspApi;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.display.*;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwProductRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanSVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.DisplayEmcDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.RvwSpecialplanDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.CommInfoMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.DisplayEMCMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.model.DspCrnEnum;
import com.kth.nkshop.emtc.dsp.api.model.GradeExpoMmrClsfCdEnum;
import com.kth.nkshop.emtc.dsp.api.service.BroadcastScheduleService;
import com.kth.nkshop.emtc.dsp.api.service.CrnDataService;
import com.kth.nkshop.emtc.dsp.api.service.CrnProcService;
import com.kth.nkshop.emtc.dsp.api.service.CrnProcServiceFactory;
import com.kth.nkshop.emtc.dsp.api.service.DisplayEMCService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

import static com.kth.nkshop.emc.common.util.CodeConstants.YN_N;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;

@Service("DspApiDisplayEmcServiceImpl")
@RequiredArgsConstructor
public class DisplayEMCServiceImpl implements DisplayEMCService {
    private static final Logger log = LoggerFactory.getLogger(DisplayEMCServiceImpl.class);

    private final DisplayEMCMainDbMapper displayEMCMainDbMapper;
    private final DisplayEmcDspDbMapper displayEmcDspDbMapper;
    private final CommInfoMainDbMapper commInfoMainDbMapper;
    private final RvwSpecialplanDspDbMapper rvwSpecialplanDspDbMapper;
    private final BroadcastScheduleService broadcastScheduleService;
    private final DspApi dspApi;
    private final CrnProcServiceFactory crnProcServiceFactory;
    private final CrnDataService crnDataService;

    @Value("${dsp.category.giftshow.root.ctgrCdId}")
    private String giftshowRootCtgrCdId;

    @Override
    public List<GnbRVO> getGnbList(String dmTpCd, String expoChnlTpCd) {
        List<GnbRVO> gnbList = displayEMCMainDbMapper.getGnbList(dmTpCd, expoChnlTpCd);
        if (gnbList == null) {
            log.warn("GNB 리스트가 존재하지 않습니다. dmTpCd={}, expoChnlTpCd={}", dmTpCd, expoChnlTpCd);
            return Collections.emptyList();
        }

        String homeId;

        // 홈 ID 및 스케줄 ID 조회
        if ("10".equals(dmTpCd)) {
            homeId = getCdValNmOrNull("alpha");
        } else {
            homeId = getCdValNmOrNull("giftshow");
        }

        // GNB 항목에 isHome  플래그 설정
        for (GnbRVO gnb : gnbList) {
            String menuId = gnb.getGnbMenuId();
            gnb.setIsHome(menuId != null && menuId.equals(homeId));
        }

        return gnbList;
    }

    @Override
    public List<GnbRVO> getGnbInfo(GnbSVO gnbSVO) {
        List<GnbRVO> gnbList = displayEMCMainDbMapper.getGnbInfo(gnbSVO);
        if (gnbList == null) {
            log.warn("GNB 리스트가 존재하지 않습니다.");
            return Collections.emptyList();
        }

        // GNB 항목에 isHome  플래그 설정
        for (GnbRVO gnb : gnbList) {
            String menuId = gnb.getGnbMenuId();
            String dmTpCd = gnb.getDmTpCd();
            String homeId;
            // 홈 ID 및 스케줄 ID 조회
            if ("10".equals(dmTpCd)) {
                homeId = getCdValNmOrNull("alpha");
            } else {
                homeId = getCdValNmOrNull("giftshow");
            }
            gnb.setIsHome(menuId != null && menuId.equals(homeId));
        }

        return gnbList;
    }

    @Override
    public DspPageRVO getDspPageInfo(DspPageSVO dspPageSVO) {
        String dpPageId = dspPageSVO.getDpPageId();
        DspPageRVO dspPageRVO = displayEMCMainDbMapper.getDspPageInfo(dpPageId);

        //수정: 페이지 정보 조회 시 조회 결과가 없다면 exception을 뱉지말고 response로 응답
        if(dspPageRVO == null) {
            return null;
        }
        List<DspPageCrnRVO> dspPageCrnRVOList = displayEMCMainDbMapper.getDspPageCrnList(dspPageSVO);
        if(dspPageCrnRVOList != null) {
            dspPageRVO.setDspPageCrnList(dspPageCrnRVOList);
        }
        return dspPageRVO;
    }

    /**
     * 공통코드 값 가져오기
     */
    private String getCdValNmOrNull(String domain) {
        CommInfoRVO info = commInfoMainDbMapper.commInfoDetail("BASE", "BASE_GNB", "homeId");

        if(info != null) {
            if("alpha".equals(domain)) {
                return info.getUsrDfnt1Val();
            }
            else if("giftshow".equals(domain)) {
                return info.getUsrDfnt2Val();
            }
            return null;
        }
        return null;
    }


    @Override
    public DspCrnMasterRVO getCrnInfo(DspCrnSVO dspCrnSVO) throws RestException {
        String dpPageCrnId = dspCrnSVO.getDpPageCrnId();
        String cstClsfCd = dspCrnSVO.getCstClsfCd();

        //cstClsfCd를 통해 emYn set
        dspCrnSVO.setEmYn(getEmYnFromCstClsfCd(cstClsfCd));

        // 1. 통합 구좌 정보 조회 (마스터 + 상세 한 번에)
        DspCrnDetailRVO dpPageCrnDtl = displayEMCMainDbMapper.selectCrnDetailInfo(dspCrnSVO);

        if (dpPageCrnDtl == null) {
            log.warn("전시 구좌 정보가 존재하지 않습니다. dpPageCrnId: {}", dpPageCrnId);
            return null;
        }

        DspCrnMasterRVO responseModel = new DspCrnMasterRVO();

        // HTML TEMPLATE 디코딩 처리
        if (dpPageCrnDtl.getCtntHtmlCnn() != null) {
            String decodedHtml = StringUtil.unEscapeString(dpPageCrnDtl.getCtntHtmlCnn());
            dpPageCrnDtl.setCtntHtmlCnn(decodedHtml);
        }

        // 뱃지 정보 조회를 위한 dpCrnNo 세팅
        dspCrnSVO.setDpCrnNo(dpPageCrnDtl.getDpCrnNo());
        if(DspCrnEnum.PGM_PRD_GRP.equals(DspCrnEnum.lookup(dpPageCrnDtl.getDpCrnNo())) &&
            "10".equals(dpPageCrnDtl.getRvwSpdpPrdCrnClsfCd())) { //PGM 상품 그룹 - 세로 1단 선택 시
            dspCrnSVO.setDpCrnNo(DspCrnEnum.PRD_VRT_ONE_COL.getDpCrnNo());
        }

        responseModel.setDtlInfo(dpPageCrnDtl);
        responseModel.setDpCrnNo(dpPageCrnDtl.getDpCrnNo());
        responseModel.setPreview(false);
        String dpCrnNo = dpPageCrnDtl.getDpCrnNo();

        // 새로운 패턴으로 처리할 구좌들
        if(DspCrnEnum.PGM.equals(DspCrnEnum.lookup(dpCrnNo))
                || DspCrnEnum.PGM_GRP.equals(DspCrnEnum.lookup(dpCrnNo))
                || DspCrnEnum.SHORT_FORM_LIST.equals(DspCrnEnum.lookup(dpCrnNo))
                || DspCrnEnum.SHORT_FORM_FULL.equals(DspCrnEnum.lookup(dpCrnNo))
                || DspCrnEnum.IMG_AND_PRD_SET.equals(DspCrnEnum.lookup(dpCrnNo))) {
            CrnProcService procService = crnProcServiceFactory.getService(dpCrnNo);
            if(procService != null) {
                procService.processData(dpPageCrnId, dspCrnSVO, responseModel);
            }
        } else {
            //4. 구좌 - 상품, 상품노출기준 - 기획전 선택일 시
            if("40".equals(dpPageCrnDtl.getPrdExpoStdCd())) {
                crnDataService.setDspCrnPrdListBySpdp(dpPageCrnDtl.getPrdExpoStdTrtId(), responseModel, dspCrnSVO);
                DspCrnCtntRVO themeInfo = displayEMCMainDbMapper.selectDpPageCnrCtnt(dpPageCrnId, "10",responseModel.isPreview());
                if (themeInfo != null) {
                    responseModel.setThemeInfo(themeInfo);
                }
            } else {
                // 3. 구좌 상세 아키텍처별 데이터 설정
                crnDataService.setDspCrnDtlArcModels(dpPageCrnId, dspCrnSVO, responseModel);
            }
        }

        return responseModel;
    }

    @Override
    public List<DspPgmRVO> getCrnPgmDetail(DspPgmSVO dspPgmSVO) {
        RvwSpecialplanSVO rvwSpecialplanSVO = new RvwSpecialplanSVO();
        rvwSpecialplanSVO.setType(dspPgmSVO.getType());
        rvwSpecialplanSVO.setPgmId(dspPgmSVO.getPgmId());
        rvwSpecialplanSVO.setReplayExpoCont(dspPgmSVO.getReplayExpoCont());
        rvwSpecialplanSVO.setCstId(dspPgmSVO.getCstId());
        rvwSpecialplanSVO.setExpoMmrClsfCd(dspPgmSVO.getCstClsfCd());

        if(dspPgmSVO.getReplayExpoCont() == 0) {
            // 상품 노출개수랑은 다른의미 2그룹 디폴트호출
            rvwSpecialplanSVO.setReplayExpoCont(2);
        }

        List<DspPgmRVO> dspPgmList = rvwSpecialplanDspDbMapper.selectDspPgmList(rvwSpecialplanSVO);

        if (dspPgmList != null && !dspPgmList.isEmpty()) {
            for (DspPgmRVO rvo : dspPgmList) {
                // 날짜 포맷팅
                rvo.setDspBrdBgnDtm(rvo.getBrdBgnDtmMM() + "월 " + Integer.parseInt(rvo.getBrdBgnDtmDD()) + "일");

                // 각 PGM의 상품 목록 조회
                rvwSpecialplanSVO.setBrdSchdId(rvo.getBrdSchdId());
                String gradeExpoMmrClsfCd = GradeExpoMmrClsfCdEnum.toEnum(dspPgmSVO.getCstGdTpCd(), dspPgmSVO.getCstClsfCd()).getCode();
                rvwSpecialplanSVO.setGradeExpoMmrClsfCd(gradeExpoMmrClsfCd);

                List<RvwProductRVO> productList = rvwSpecialplanDspDbMapper.selectPgmProductList(rvwSpecialplanSVO);
                rvo.setPgmProductList(productList);
            }
        }
        return dspPgmList;
    }

    @Override
    public List<RvwProductRVO> getCrnPgmVodList(DspCrnSVO dspCrnSVO) {
        // 회원 등급 처리
        String cstGdTpCd = dspCrnSVO.getCstGdTpCd();
        String cstClsfCd = dspCrnSVO.getCstClsfCd();

        String gradeExpoMmrClsfCd = GradeExpoMmrClsfCdEnum.toEnum(cstGdTpCd, cstClsfCd).getCode();

        return displayEmcDspDbMapper.selectCrnPgmVodList(dspCrnSVO.getBrdPgmId(), cstClsfCd, gradeExpoMmrClsfCd);
    }

    @Override
    public DspPageRVO getDspPreviewPageInfo(String dpPageId) {
        DspPageRVO dspPageRVO = displayEMCMainDbMapper.getDspPageInfo(dpPageId);
        if (dspPageRVO == null) {
            log.warn("전시 페이지 정보가 존재하지 않습니다. dpPageId: {}", dpPageId);
            return null;
        }
        dspPageRVO.setDspPageCrnList(displayEMCMainDbMapper.getDspPreviewPageCrnList(dpPageId));
        return dspPageRVO;
    }

    @Override
    public DspCrnMasterRVO getPreviewCrnDetailInfo(String dpPageCrnId) throws RestException {
        DspCrnSVO dspCrnSVO = new DspCrnSVO();
        dspCrnSVO.setDpPageCrnId(dpPageCrnId);
        dspCrnSVO.setCstId("");
        dspCrnSVO.setCstGdTpCd("240");
        dspCrnSVO.setCstClsfCd("001");
        dspCrnSVO.setExpoChnlTpCd("30");
        dspCrnSVO.setEmYn("N");
        dspCrnSVO.setKtmYn("N");
        dspCrnSVO.setPaybookYn("N");
        // 1. 통합 구좌 정보 조회 (마스터 + 상세 한 번에)
        DspCrnDetailRVO dpPageCrnDtl = displayEMCMainDbMapper.selectPreviewCrnDetailInfo(dpPageCrnId);

        if (dpPageCrnDtl == null) {
            log.warn("전시 구좌 정보가 존재하지 않습니다. dpPageCrnId: {}", dpPageCrnId);
            return null;
        }

        DspCrnMasterRVO responseModel = new DspCrnMasterRVO();

        // HTML TEMPLATE 디코딩 처리
        if (dpPageCrnDtl.getCtntHtmlCnn() != null) {
            String decodedHtml = StringUtil.unEscapeString(dpPageCrnDtl.getCtntHtmlCnn());
            dpPageCrnDtl.setCtntHtmlCnn(decodedHtml);
        }
        // 뱃지 정보 조회를 위한 dpCrnNo 세팅
        dspCrnSVO.setDpCrnNo(dpPageCrnDtl.getDpCrnNo());

        responseModel.setDtlInfo(dpPageCrnDtl);
        responseModel.setDpCrnNo(dpPageCrnDtl.getDpCrnNo());
        responseModel.setPreview(true);
        String dpCrnNo = dpPageCrnDtl.getDpCrnNo();

        // 새로운 패턴으로 처리할 구좌들
        if(DspCrnEnum.PGM.equals(DspCrnEnum.lookup(dpCrnNo))
                || DspCrnEnum.PGM_GRP.equals(DspCrnEnum.lookup(dpCrnNo))
                || DspCrnEnum.SHORT_FORM_LIST.equals(DspCrnEnum.lookup(dpCrnNo))
                || DspCrnEnum.SHORT_FORM_FULL.equals(DspCrnEnum.lookup(dpCrnNo))
                || DspCrnEnum.IMG_AND_PRD_SET.equals(DspCrnEnum.lookup(dpCrnNo))) {
            CrnProcService procService = crnProcServiceFactory.getService(dpCrnNo);
            if(procService != null) {
                procService.processData(dpPageCrnId, dspCrnSVO, responseModel);
            }
        } else {
            //4. 구좌 - 상품, 상품노출기준 - 기획전 선택일 시
            if("40".equals(dpPageCrnDtl.getPrdExpoStdCd())) {
                crnDataService.setDspCrnPrdListBySpdp(dpPageCrnDtl.getPrdExpoStdTrtId(), responseModel, dspCrnSVO);
                DspCrnCtntRVO themeInfo = displayEMCMainDbMapper.selectDpPageCnrCtnt(dpPageCrnId, "10", responseModel.isPreview());
                if (themeInfo != null) {
                    responseModel.setThemeInfo(themeInfo);
                }
            } else {
                // 3. 구좌 상세 아키텍처별 데이터 설정
                crnDataService.setDspCrnDtlArcModels(dpPageCrnId, dspCrnSVO, responseModel);
            }
        }

        return responseModel;
    }

    @Override
    public String getDmTpCdByCtgrCdId(String ctgrCdId) throws RestException {
        return displayEmcDspDbMapper.getDmTpCdByCtgrCdId(ctgrCdId, giftshowRootCtgrCdId);
    }

    @Override
    public List<CategoryRVO> getSubCategories(String ctgrCdId) throws RestException {
        return displayEmcDspDbMapper.getSubCategories(ctgrCdId);
    }

    /**
     * cstClsfCd를 통해 EmYn을 가져오는 함수
     * @param cstClsfCd
     * @return
     */
    private String getEmYnFromCstClsfCd(String cstClsfCd) {
        if("002".equals(cstClsfCd) || "099".equals(cstClsfCd)) {
            return YN_Y;
        }
        else return YN_N;
    }


}