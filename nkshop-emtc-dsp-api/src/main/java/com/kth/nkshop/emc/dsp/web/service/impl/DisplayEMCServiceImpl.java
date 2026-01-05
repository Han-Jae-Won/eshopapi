package com.kth.nkshop.emc.dsp.web.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.dsp.web.service.BrandCategoryMappingService;
import com.kth.nkshop.emc.dsp.web.service.BuzzniSearchService;
import com.kth.nkshop.emc.dsp.web.service.DisplayEMCService;
import com.kth.nkshop.emc.dsp.web.service.ProductService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryBannerRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryEmcRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryMainSVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryMainTabInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoAddInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.GftsPopularBrndRVO;
import com.kth.nkshop.emtc.domain.dsp.display.*;
import com.kth.nkshop.emtc.domain.dsp.product.BestProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductListBadgeSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDetailNewBannerRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwProductRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanCmntRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanCmntSVO;
import com.kth.nkshop.emtc.domain.dsp.search.*;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.DisplayMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.model.DspCrnEnum;
import com.kth.nkshop.emtc.dsp.api.model.GradeExpoMmrClsfCdEnum;
import com.kth.nkshop.emtc.dsp.api.service.CommInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_004;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_005;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_006;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MMR_CLSF_CD_003;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_N;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;

@Slf4j
@Service
@RequiredArgsConstructor
public class DisplayEMCServiceImpl implements DisplayEMCService {
    private final DspApi dspApi;
    private final MessageSource messageSource;
    private final ProductService productService;
    private final DspData dspData;
    private final DisplayMainDbMapper displayMainDbMapper;

    private final CommInfoService commInfoService;

    private final BuzzniSearchService buzzniSearchService;
    private final BrandCategoryMappingService brandCategoryMappingService;
    private final ObjectMapper objectMapper;
    private static final Logger LOG = LoggerFactory.getLogger(DisplayEMCServiceImpl.class);

	@Value("${dsp.category.giftshow.root.ctgrCdId}")
	private String giftshowRootCtgrCdId;

    @Autowired
    private RestUtil restUtil;

    @Value("${api.dsp.url}")
    private String dspApiUrl;

    @Value("${img.root.path[0]}")
    private String imgRootPath;

    private final ThreadLocal<Map<String, List<RvwProductRVO>>> vodCachePerRequest =
            ThreadLocal.withInitial(HashMap::new);


    @Override
    public List<GnbRVO> getGnbList(String dmTpCd, String deviceTp) throws RestException {
        return dspApi.getGnbList(dmTpCd, setExpoChnlTpCd(deviceTp));
    }

    @Override
    public List<GnbRVO> getGnbInfo(GnbSVO gnbSVO) throws RestException {
        return dspApi.getGnbInfo(gnbSVO);
    }

    @Override
    public RestResponse<DspPageRVO> getDspPageInfo(String dpPageId, String deviceTp, String from, String clntIp) throws RestException {
        try {
            DspPageSVO dspPageSVO = new DspPageSVO();
            dspPageSVO.setDpPageId(dpPageId);
            dspPageSVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());
            dspPageSVO.setEmYn(StringUtils.defaultString(SessionUtil.getEmYn(),"N"));
            dspPageSVO.setKtmYn(StringUtils.defaultString(SessionUtil.getKtmYn(),"N"));
            dspPageSVO.setPaybookYn("06".equals(SessionUtil.getSnsLoginType()) ? "Y" : "N");

            DspPageRVO dspPageRVO;
            if("GNB".equals(from))
                dspPageRVO = dspApi.getDspPageInfo(dspPageSVO);
            else {
                dspPageRVO = dspApi.getDspSpdpPageInfo(dspPageSVO);
            }

            if(dspPageRVO == null) {
                return new RestResponse<>(HttpStatus.NOT_FOUND, "DisplayEMCService: getPageInfo : null, 페이지 정보를 찾을 수 없습니다.");
            }

            //페이지 분류유형 코드 설정 (기획 PGM)
            if("20".equals(dspPageRVO.getTmplPageClsfCd())) {
                dspPageRVO.setPageClsfCd(dspPageRVO.getTmplPageClsfCd());
            }


            //1. 전시 기간 Val 710 Error
            String nowDate = DateUtil.getLocalDateTime("yyyyMMddHHmmss");
            if (nowDate.compareTo(dspPageRVO.getDpBgnDtm()) < 0 || nowDate.compareTo(dspPageRVO.getDpClDtm()) > 0) {
                return new RestResponse<>("710", "준비중이거나 종료된 기획전입니다.");
            }

            // 2. 노출매체 제한
            List<String> expoChnlTpCds = setExpoChnlTpCds(deviceTp);
            if(!expoChnlTpCds.contains(dspPageRVO.getExpoChnlTpCd())) {
                String possibleExpoChnls = getPossibleExpoChnls(dspPageRVO.getExpoChnlTpCd());
                return new RestResponse<>("711", possibleExpoChnls);
            }

            //3. 전시안함 제한
            if(YN_N.equals(dspPageRVO.getDpYn())) {
                return new RestResponse<>("400", "전시안함 처리된 페이지 입니다.");
            }

            //4. 접근 제한 - 901 Error
            boolean isLogin = StringUtils.isNotBlank(SessionUtil.getCstId());
            String cstGdTpCd = SessionUtil.getCstGdTpCd();
            String emYn = SessionUtil.getEmYn();
            String ktmYn = SessionUtil.getKtmYn();
            String paybookYn = "06".equals(SessionUtil.getSnsLoginType()) ? "Y" : "N";

            //노출유형이 전체가 아닐 때만 실행
            if(!dspPageRVO.getExpoTrtTpCd().equals("00")) {
                List<String> expoTrtTpCdList = dspPageRVO.getExpoTrtTpCdValList()
                        .stream().map(CommCodeVO::getCode).collect(Collectors.toList());

                String expoTrtTpCdVals = dspPageRVO.getExpoTrtTpCdValList()
                        .stream().map(CommCodeVO::getCodeNm).collect(Collectors.joining("/"));

                //로그인하지 않았는데 회원등급 걸려있을 때, 혹은 허용 회원등급에 해당하지 않을 때
                if ("10".equals(dspPageRVO.getExpoTrtTpCd())) {
                    if (!isLogin || (!expoTrtTpCdList.contains(cstGdTpCd))) {
                        return new RestResponse<>("901", expoTrtTpCdVals);
                    }
                }

                //회원 종류에 해당하지 않을 때
                if ("20".equals(dspPageRVO.getExpoTrtTpCd())) {
                    //임직원 제외인데 임직원일 때
                    if(CodeConstants.YN_Y.equals(dspPageRVO.getExempExptYn())) {
                        if (CodeConstants.YN_Y.equals(emYn)) {
                            return new RestResponse<>("902", "임직원 제외");
                        }
                    } else {
                        //임직원인데 임직원이 아닐 때
                        if ("10".equals(dspPageRVO.getExpoTrtTpCdValList().get(0).getCode()) && !StringUtils.equals(CodeConstants.YN_Y, emYn)) {
                            return new RestResponse<>("902", expoTrtTpCdVals);
                        }
                        //kt 가입 고객 전용인데 kt 가입 고객이 아닐 때
                        if ("20".equals(dspPageRVO.getExpoTrtTpCdValList().get(0).getCode()) && !StringUtils.equals(CodeConstants.YN_Y, ktmYn)) {
                            return new RestResponse<>("902", expoTrtTpCdVals);
                        }
                        //페이북 회원 전용인데 페이북 회원이 아닐 때
                        if ("30".equals(dspPageRVO.getExpoTrtTpCdValList().get(0).getCode()) && !StringUtils.equals(CodeConstants.YN_Y, paybookYn)) {
                            return new RestResponse<>("902", expoTrtTpCdVals);
                        }
                    }
                }
            }

            //deviceTp로 구좌 리스트를 필터링
            List<DspPageCrnRVO> filteredList = dspPageRVO.getDspPageCrnList().stream()
                    .filter(crn -> isExpoChnlAllowed(deviceTp, crn.getExpoChnlTpCd()))
                    .collect(Collectors.toList());
            dspPageRVO.setDspPageCrnList(filteredList); // 기존 리스트 교체

            //AB Test 구좌를 클라이언트 IP로 판별
            processABTestCrnList(clntIp, dspPageRVO);

            return new RestResponse<>(dspPageRVO, HttpStatus.OK, messageSource);
        } catch (RestException e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    private void processABTestCrnList (String clntIp, DspPageRVO dspPageRVO){
        String AorB = "A"; // 기본값

        if (clntIp != null && !clntIp.isEmpty()) {
            char lastChar = clntIp.charAt(clntIp.length() - 1);
            if (Character.isDigit(lastChar)) {
                int last = Character.getNumericValue(lastChar);
                AorB = (last % 2 == 1) ? "A" : "B";
            }
            // 마지막 블럭이 숫자가 아니면 그냥 기본값 유지
        }
        List<DspPageCrnRVO> filteredList = filterPageCrnList(dspPageRVO.getDspPageCrnList(), AorB).stream()
                .sorted(Comparator.comparingInt(crn -> crn.getDpPrfrRn() != null ? crn.getDpPrfrRn() : 999))
                .collect(Collectors.toList());

        dspPageRVO.setDspPageCrnList(filteredList);
    }

    private List<DspPageCrnRVO> filterPageCrnList (List <DspPageCrnRVO> pageCrnList, String AorB){
        List<DspPageCrnRVO> result = new ArrayList<>();
        Map<String, List<DspPageCrnRVO>> abTestGroups = new HashMap<>();

        if (pageCrnList == null) {
            return result;
        }

        for (DspPageCrnRVO item : pageCrnList) {
            if (YN_Y.equals(item.getAbtestCrnYn())) {
                String groupNo = item.getAbtestCrnGrpNo();
                abTestGroups.computeIfAbsent(groupNo, k -> new ArrayList<>()).add(item);
            } else {
                result.add(item);
            }
        }

        for (List<DspPageCrnRVO> group : abTestGroups.values()) {
            String resultCode = group.stream()
                    .map(DspPageCrnRVO::getAbtestRslStsCd)
                    .filter(Objects::nonNull)
                    .findFirst()
                    .orElse(null);

            if ("10".equals(resultCode) || "30".equals(resultCode)) {
                result.addAll(group.stream()
                        .filter(item -> "A".equals(item.getAbtestTpVal()))
                        .collect(Collectors.toList()));
            } else if ("20".equals(resultCode)) {
                result.addAll(group.stream()
                        .filter(item -> "B".equals(item.getAbtestTpVal()))
                        .collect(Collectors.toList()));
            } else {
                result.addAll(group.stream()
                        .filter(item -> AorB.equals(item.getAbtestTpVal()))
                        .collect(Collectors.toList()));
            }
        }

        return result;
    }

    @Override
    public RestResponse<DspCrnMasterRVO> getCrnInfo(String dpPageCrnId,
                                                    String deviceTp,
                                                    String allCoId,
                                                    String from,
                                                    Boolean broadcastRefresh) throws RestException {
        try {
            DspCrnSVO dspCrnSVO = new DspCrnSVO();
            dspCrnSVO.setDpPageCrnId(dpPageCrnId);
            dspCrnSVO.setCstGdTpCd(StringUtils.defaultString(SessionUtil.getCstGdTpCd(),"240"));
            dspCrnSVO.setCstClsfCd(StringUtils.defaultString(SessionUtil.getCstClsfCd(), "001"));
            dspCrnSVO.setCstId(StringUtils.defaultString(SessionUtil.getCstId(), ""));
            dspCrnSVO.setDeviceTp(deviceTp);
            dspCrnSVO.setAllCoId(allCoId);
            String ktmYn = StringUtils.defaultString(SessionUtil.getKtmYn(), "N");
            String paybookYn = "06".equals(SessionUtil.getSnsLoginType()) ? "Y" : "N";
            String emYn = StringUtils.defaultString(SessionUtil.getEmYn(), "N");
            String expoChnlTpCd = setExpoChnlTpCd(dspCrnSVO.getDeviceTp());

            // GNB 페이지 / 기획전 페이지 다른 캐시 처리
            DspCrnMasterRVO dspCrnMasterRVO;
            if("GNB".equals(from)) {
                dspCrnMasterRVO = dspApi.getCrnInfo(dspCrnSVO);
            } else {
                dspCrnMasterRVO = dspApi.getSpdpCrnInfo(dspCrnSVO);
            }

            if(dspCrnMasterRVO == null) {
                LOG.error("getCrnInfo - No data found for dpPageCrnId: {}", dpPageCrnId);
                return new RestResponse<>(new DspCrnMasterRVO(), HttpStatus.OK, messageSource);
            }

            //노출대상 체크
           if(!checkExpoCondition(dspCrnMasterRVO.getDtlInfo(), dspCrnSVO.getCstGdTpCd(), emYn, ktmYn, paybookYn)) {
               return new RestResponse<>(new DspCrnMasterRVO(), HttpStatus.OK, messageSource);
           }

            //상품 좋아요 정보를 업데이트
            //dspData.updateCrnProductWishRegistered(dspCrnMasterRVO);

            //온에어 구좌일때 편성표 목록을 redis 캐시로부터 받아옴
            String dpCrnNo = dspCrnMasterRVO.getDpCrnNo();
            
            // On Air (일반)
            if (DspCrnEnum.ON_AIR_CMN.equals(DspCrnEnum.lookup(dpCrnNo))
                    || DspCrnEnum.RECOMMEND_TV_ONAIR.equals(DspCrnEnum.lookup(dpCrnNo))
                    || DspCrnEnum.RECOMMEND_TV_PLUS.equals(DspCrnEnum.lookup(dpCrnNo))) {
                String rltmChnlClsfCd = dspCrnMasterRVO.getDtlInfo().getRltmChnlClsfCd();

                if ("10".equals(rltmChnlClsfCd) || DspCrnEnum.RECOMMEND_TV_ONAIR.equals(DspCrnEnum.lookup(dpCrnNo))) {
                    // TV 채널: tvScheduleList에 현재 방송 중인 것만
                    List<TvshoppingScheduleWithProductRVO> tvScheduleList = getOnAirCrnInfo("1", dspCrnSVO, broadcastRefresh);
                    List<TvshoppingScheduleWithProductRVO> resultList = new ArrayList<>();
                    if (tvScheduleList != null) {
                        for (TvshoppingScheduleWithProductRVO entry : tvScheduleList) {
                            if (entry.isOnair()) {
                                resultList.add(entry);
                                break;
                            }
                        }
                    }
                    dspCrnMasterRVO.setTvScheduleList(resultList);
                } else if ("20".equals(rltmChnlClsfCd) || DspCrnEnum.RECOMMEND_TV_PLUS.equals(DspCrnEnum.lookup(dpCrnNo))) {
                    // TV+ 채널: tvPlusScheduleList에 현재 방송 중인 것만
                    List<TvshoppingScheduleWithProductRVO> tvPlusScheduleList = getOnAirCrnInfo("2", dspCrnSVO, broadcastRefresh);
                    List<TvshoppingScheduleWithProductRVO> resultList = new ArrayList<>();
                    if (tvPlusScheduleList != null) {
                        for (TvshoppingScheduleWithProductRVO entry : tvPlusScheduleList) {
                            if (entry.isOnair()) {
                                resultList.add(entry);
                                break;
                            }
                        }
                    }
                    dspCrnMasterRVO.setTvPlusScheduleList(resultList);
                }
            }

            // On Air (탐색)
            if (DspCrnEnum.ON_AIR_DISC.equals(DspCrnEnum.lookup(dpCrnNo))) {
                dspCrnMasterRVO.setTvScheduleList(getOnAirCrnInfo("1", dspCrnSVO, broadcastRefresh));
                dspCrnMasterRVO.setTvPlusScheduleList(getOnAirCrnInfo("2", dspCrnSVO, broadcastRefresh));
            }

            //상품 세로 1단, 상품 가로 대 일 경우에만 뱃지 추가
            if(DspCrnEnum.PRD_VRT_ONE_COL.equals(DspCrnEnum.lookup(dpCrnNo))
                    || DspCrnEnum.PRD_WDTH_BIG.equals(DspCrnEnum.lookup(dpCrnNo))
            ) {
                setProductBadges(dspCrnMasterRVO, expoChnlTpCd, allCoId);
            }

            return new RestResponse<>(dspCrnMasterRVO, HttpStatus.OK, messageSource);
        } catch (RestException e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    private boolean checkExpoCondition(DspCrnDetailRVO dtlInfo, String cstGdTpCd, String emYn, String ktmYn, String paybookYn) {
        if(DspCrnEnum.PGM_GRP.equals(DspCrnEnum.lookup(dtlInfo.getDpCrnNo()))
                || DspCrnEnum.PGM_TAB.equals(DspCrnEnum.lookup(dtlInfo.getDpCrnNo()))
                || DspCrnEnum.PGM_RVW.equals(DspCrnEnum.lookup(dtlInfo.getDpCrnNo()))
                || DspCrnEnum.PGM_PRD_GRP.equals(DspCrnEnum.lookup(dtlInfo.getDpCrnNo()))
        ) {
            return true;
        }
            // 노출회원 제한
        String expoTrtTpCd = dtlInfo.getExpoTrtTpCd();
        //노출유형이 전체가 아닐 때만 실행
        if(!expoTrtTpCd.equals("00")) {
            List<String> expoTrtTpCdList = dtlInfo.getExpoTrtTpCdValList()
                    .stream().map(CommCodeVO::getCode).collect(Collectors.toList());

            //로그인하지 않았는데 회원등급 걸려있을 때, 혹은 허용 회원등급에 해당하지 않을 때
            if ("10".equals(expoTrtTpCd)) {
                boolean isLogin = StringUtils.isNotBlank(SessionUtil.getCstId());
                if (!isLogin || (!expoTrtTpCdList.contains(cstGdTpCd))) {
                    return false;
                }
            }

            //회원 종류에 해당하지 않을 때
            if ("20".equals(expoTrtTpCd)) {
                //임직원 제외인데 임직원일 때
                if (CodeConstants.YN_Y.equals(dtlInfo.getExempExptYn())) {
                    return !CodeConstants.YN_Y.equals(emYn);
                }  else {
                    //임직원인데 임직원이 아닐 때
                    if ("10".equals(expoTrtTpCdList.get(0)) && !StringUtils.equals(CodeConstants.YN_Y, emYn)) {
                        return false;
                    }
                    //kt 가입 고객 전용인데 kt 가입 고객이 아닐 때
                    if ("20".equals(expoTrtTpCdList.get(0)) && !StringUtils.equals(CodeConstants.YN_Y, ktmYn)) {
                        return false;
                    }
                    //페이북 회원 전용인데 페이북 회원이 아닐 때
                    if ("30".equals(expoTrtTpCdList.get(0)) && !StringUtils.equals(CodeConstants.YN_Y, paybookYn)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private void setProductBadges(DspCrnMasterRVO dspCrnMasterRVO, String expoChnlTpCd, String allCoId) throws RestException {
        if (dspCrnMasterRVO == null) return;

        List<ProductSummaryRVO> allSummaries = new ArrayList<>();

        String ctgrUseTpCd = dspCrnMasterRVO.getDtlInfo().getCtgrUseTpCd();
        if (StringUtils.isNotEmpty(ctgrUseTpCd) && !"00".equals(ctgrUseTpCd)) {
            // 상품 그룹일 때
            if(dspCrnMasterRVO.getPrdGrpList() == null) return;
            dspCrnMasterRVO.getPrdGrpList().forEach(grp ->
                    grp.getPrdList().forEach(prd ->
                            allSummaries.add(prd.getPrdSummary())
                    )
            );
        } else {
            // 상품 목록일 때
            if(dspCrnMasterRVO.getPrdList() == null) return;
            dspCrnMasterRVO.getPrdList().forEach(prd ->
                    allSummaries.add(prd.getPrdSummary())
            );
        }

        if (allSummaries.isEmpty()) return;

        // 상품 ID만 모아서 Badge 한 번에 조회
        List<String> prdIds = allSummaries.stream()
                .map(ProductSummaryRVO::getDpPrdId)
                .collect(Collectors.toList());

        ProductListBadgeSVO productListBadgeSVO = new ProductListBadgeSVO(prdIds,expoChnlTpCd,allCoId);
        Map<String, ProductDetailNewBannerRVO> badgeMap = productService.getProductListBadge(productListBadgeSVO);

        // 3. 조회 결과를 각 PrdSummary에 매핑
        allSummaries.forEach(summary ->
                summary.setBadge(badgeMap.get(summary.getDpPrdId()))
        );
    }


    @Override
    public List<DspPgmRVO> getCrnPgmDetail(DspPgmSVO dspPgmSVO, String deviceTp) throws RestException {
        try {
            dspPgmSVO.setCstGdTpCd(StringUtils.defaultString(SessionUtil.getCstGdTpCd(),"240"));
            dspPgmSVO.setDeviceTp(deviceTp);
            dspPgmSVO.setCstId(StringUtils.defaultString(SessionUtil.getCstId()));
            dspPgmSVO.setCstClsfCd(StringUtils.defaultString(SessionUtil.getCstClsfCd(), "001"));

            List<DspPgmRVO> dspPgmList =  dspApi.getCrnPgmDetail(dspPgmSVO);
            //dspData.updatePgmProductWishRegistered(dspPgmList);
            return dspPgmList;
        } catch (RestException e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    public PagingVO<RvwSpecialplanCmntRVO> getPgmRvwList(RvwSpecialplanCmntSVO rvwSpecialplanCmntSVO) throws RestException {
        rvwSpecialplanCmntSVO.setUsrId(SessionUtil.getCstId());
        rvwSpecialplanCmntSVO.setRowsPerPage(rvwSpecialplanCmntSVO.getRowsPerList());

        RestResponse<PagingVO<RvwSpecialplanCmntRVO>> restResp = null;
        try {
            restResp = (RestResponse<PagingVO<RvwSpecialplanCmntRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/rvwspecialplan/getPgmRvwList", rvwSpecialplanCmntSVO, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        PagingVO<RvwSpecialplanCmntRVO> rvwCmntModel;
        if (HttpStatus.OK.toString().equals(restResp.getResultCode())) {
            rvwCmntModel = objectMapper.convertValue(restResp.getData(), new TypeReference<PagingVO<RvwSpecialplanCmntRVO>>() {
            });

            List<RvwSpecialplanCmntRVO> list = rvwCmntModel.getList();
            if (!list.isEmpty()) {

                // 웹회원아이디(휴대폰번호) 비식별 처리
                for (RvwSpecialplanCmntRVO rvo : list) {
                    rvo.setUsrNm(StringUtil.getMaskUsrNm(rvo.getUsrNm(), rvo.getCngMblTelno()));
                    rvo.setCngMblTelno(null);
                    for(RvwSpecialplanCmntRVO rplyRvo : rvo.getPgmRvwReplyList()) {
                        rplyRvo.setUsrNm(StringUtil.getMaskUsrNm(rplyRvo.getUsrNm(), rplyRvo.getCngMblTelno()));
                        rplyRvo.setCngMblTelno(null);
                    }
                }

                // 리뷰 답글 등록 직후 리뷰 목록 조회하여 노출하는 경우
                if(rvwSpecialplanCmntSVO.getRowsPerList() > 10) {
                    rvwCmntModel.setCurrentPage(rvwSpecialplanCmntSVO.getRowsPerList() / 10);
                    rvwCmntModel.setRowsPerList(10);
                    rvwCmntModel.setRowsPerPage(10);
                }
            }

        } else {
            rvwCmntModel = new PagingVO<>();
            rvwCmntModel.setList(new ArrayList<>());

        }
        return rvwCmntModel;
    }

    private List<DisplayCategoryRVO> getCategoryTree(DisplayTemplateSVO templateSvo) throws RestException {
        List<DisplayCategoryRVO> displayCategoryRVOList = this.getAllDisplaycategory();

        List<DisplayCategoryRVO> sortedList = displayCategoryRVOList.stream().sorted(
                Comparator.comparingInt(DisplayCategoryRVO::getCtgrDepthDg)
                        .thenComparing(DisplayCategoryRVO::getDpPrfrRn))
                .collect(Collectors.toList());

        // 도메인구분코드가 없을경우(url로 카테고리상세 직접 접근 등) 전달받은 전시카테고리코트ID로 도메인구분코드 확인
        String realDmTpCd = StringUtils.isBlank(templateSvo.getDmTpCd())
                ? dspApi.getDmTpCdByCtgrCdId(templateSvo.getCtgrCdId())
                : templateSvo.getDmTpCd();

        List<DisplayCategoryRVO> tree = buildCategoryTree(sortedList, realDmTpCd);
        return tree;
    }

    private List<DisplayCategoryRVO> getAllDisplaycategory() throws RestException {

        String expoMmrClsfCd = StringUtils.isBlank(SessionUtil.getCstClsfCd()) ? "001" :  SessionUtil.getCstClsfCd();
        String cstGdTpCd = SessionUtil.getCstGdTpCd();
        String gradeExpoMmrClsfCd = GradeExpoMmrClsfCdEnum.toEnum(cstGdTpCd, expoMmrClsfCd).getCode();

        DisplayCategorySVO displayCategorySVO = new DisplayCategorySVO();
        displayCategorySVO.setExpoMmrClsfCd(gradeExpoMmrClsfCd);
        return dspData.getAllDisplayCategory(displayCategorySVO);
    }

    private List<DisplayCategoryBannerRVO> get1DepthCategoryMainBanner(String ctgrCdId, String expoChnlTpCd) {
        return displayMainDbMapper.get1DepthCategoryBannerList(ctgrCdId, expoChnlTpCd);
    }

    private RestResponse<PagingVO<ProductSummaryRVO>> getBestProduct(DisplayTemplateSVO svo, HttpServletRequest request) {
        int currentPage = svo.getCurrentPage() != 0 ? svo.getCurrentPage() : 1;
        // 베스트상품 조회
        BestProductSVO productSvo = new BestProductSVO();
        productSvo.setCurrentPage(currentPage);
        productSvo.setRowsPerList(svo.getRowsPerList());
        productSvo.setRowsPerPage(10);
        productSvo.setCtgrCdId("20".equals(svo.getDmTpCd()) ? giftshowRootCtgrCdId : svo.getCtgrCdId());
        productSvo.setExpoMdaTpCd(getExpoMdaTpCd(request));
        productSvo.setMinPrice(svo.getMinPrice());
        productSvo.setMaxPrice(svo.getMaxPrice());


        RestResponse<PagingVO<ProductSummaryRVO>> productResponse = productService.getBestProductSummary(productSvo);
        return productResponse;
    }


    @Override
    public DisplayCategoryEmcRVO displayCategoryTemplate(HttpServletRequest request, DisplayTemplateSVO templateSvo) throws RestException {
        List<DisplayCategoryRVO> tree = getCategoryTree(templateSvo);
        if (StringUtils.isBlank(templateSvo.getCtgrCdId())) {
            templateSvo.setCtgrCdId(tree.get(0).getCtgrCdId());
        }

        DisplayCategoryEmcRVO displayCategoryEmcRVO = new DisplayCategoryEmcRVO();
        displayCategoryEmcRVO.setCategoryTreeList(tree);
        return displayCategoryEmcRVO;
    }

    @Override
    public List<DisplayCategoryBannerRVO> getCategoryBannerList(String deviceTp, DisplayTemplateSVO templateSVO) throws RestException {
        return get1DepthCategoryMainBanner(templateSVO.getCtgrCdId(), setExpoChnlTpCd(deviceTp));
    }

    @Override
    public PagingVO<ProductSummaryRVO> getBestProductSummary(HttpServletRequest request, DisplayTemplateSVO templateSvo) throws RestException {
        RestResponse<PagingVO<ProductSummaryRVO>> bestProductResponse = getBestProduct(templateSvo, request);
        return bestProductResponse.getData();
    }

    @Override
    public ProductSearchRVO buzzniSearch(String ctgrCdId, SearchSVO searchSvo, ProductSearchSVO buzzniSearchSvo, HttpServletRequest request) {
        String allCategoryGiftshow = StringUtil.defaultString(request.getParameter("allCategoryGiftshow"), "N");
        ProductSearchSVO searchSVO = getSearchSVOToBuzzniSearch(ctgrCdId, searchSvo, buzzniSearchSvo, allCategoryGiftshow);

        // group1_code: 디바이스 유형
        String deviceId = DeviceUtil.getDeviceDetail(request);
        searchSVO.setUserGroup(deviceId);

        // group2_code: 고객유형
        String cstGdTpCd = SessionUtil.getCstGdTpCd();
        String gradeExpoMmrClsfCd = GradeExpoMmrClsfCdEnum.toEnum(cstGdTpCd, SessionUtil.getCstClsfCd()).getCode();
        searchSVO.setUserGroup2(gradeExpoMmrClsfCd);

        RestResponse<ProductSearchRVO> rvo = buzzniSearchService.search(searchSVO);

        ProductSearchRVO buzzniSearchRVO = new ProductSearchRVO();
        // searchRVO 가 아닌 productSearchRVO 로 하는이유는 추천 브랜드라는 값이 검색 결과에서 가져오기 때문
        if (Objects.isNull(rvo)) {
            return buzzniSearchRVO;
        }
        if(HttpStatus.OK.toString().equals(rvo.getResultCode())) {
            buzzniSearchRVO = objectMapper.convertValue(rvo.getData(), ProductSearchRVO.class);
        }
        return buzzniSearchRVO;
    }

    private ProductSearchSVO getSearchSVOToBuzzniSearch(String ctgrCdId, SearchSVO searchSvo, ProductSearchSVO productSearchSVO, String allCategoryGiftshow) {
        ProductSearchSVO buzzniSearchSvo = new ProductSearchSVO();

        // TV상품처리
        boolean isTvProduct = !(StringUtil.isEmpty(searchSvo.getOnAirSale()) || "N".equals(searchSvo.getOnAirSale()));
        int limit = productSearchSVO.getLimit() < 0 ? 20 : productSearchSVO.getLimit();
        int rowsPerList = 20;
        int rowsPerPage = 10;

        // 조회조건 셋팅시 불필요한 로직 제거
//        buzzniSearchSvo.setQuery(searchSvo.getQuery());
        buzzniSearchSvo.setRequeries(searchSvo.getOquery());
        buzzniSearchSvo.setTvProduct(isTvProduct);
        buzzniSearchSvo.setOrder(searchSvo.getSort());
        buzzniSearchSvo.setSort(searchSvo.getOrder());
        buzzniSearchSvo.setOffset(searchSvo.getFrom());
        buzzniSearchSvo.setCurrentPage(searchSvo.getFrom() + 1);
        buzzniSearchSvo.setLimit(limit);
        buzzniSearchSvo.setRowsPerList(rowsPerList);
        buzzniSearchSvo.setRowsPerPage(rowsPerPage);
        buzzniSearchSvo.setMainCategoryCodes("Y".equalsIgnoreCase(allCategoryGiftshow) ? giftshowRootCtgrCdId : ctgrCdId);
        buzzniSearchSvo.setBrands(searchSvo.getBrandName());
        buzzniSearchSvo.setAggregations(productSearchSVO.isAggregations());

        // 혜택/배송
        if (!StringUtils.isEmpty(searchSvo.getBenefits())) {
            String[]    benefitsList   = searchSvo.getBenefits().split(",");
            for (String benefit : benefitsList) {
                if("has_coupon_discount".equals(benefit)) {
                    buzzniSearchSvo.setHasCouponDiscount(true);
                }else if("has_no_interest".equals(benefit)) {
                    buzzniSearchSvo.setHasNoInterest(true);
                }else if("is_free_shipping".equals(benefit)) {
                    buzzniSearchSvo.setFreeShipping(true);
                }else if("has_reward".equals(benefit)) {
                    buzzniSearchSvo.setHasReward(true);
                }
            }
        }

        if (!StringUtils.isEmpty(searchSvo.getFilters())) {
            searchSvo.setFilters(searchSvo.getFilters().replace("%24", "$"));

            String[] filtersList = searchSvo.getFilters().split(",");

             for (String filter : filtersList) {
                // 가격
                 if (filter.startsWith("MC_SL_PC$btw")) {
                     String priceData = filter.substring("MC_SL_PC$btw$".length());
                     String[] price = priceData.split("\\$");
                     if (price.length >= 2) {
                         buzzniSearchSvo.setPriceMin(Integer.parseInt(price[0]));
                         buzzniSearchSvo.setPriceMax(Integer.parseInt(price[1]));
                     }
                 }
             }
        }

        // user_group
        if(!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
            // 노출회원유형 : 15요금제회원
            if(EXPO_MMR_CLSF_CD_003.equals(SessionUtil.getCstClsfCd())) {
                buzzniSearchSvo.setUserGroup("group1_code:mcLsDsnPcKT15");
            // 노출회원유형 : 임직원
            }else if(YN_Y.equals(SessionUtil.getEmYn())) {
                buzzniSearchSvo.setUserGroup("group1_code:mcLsDsnPcExemp");
            }else {
                buzzniSearchSvo.setUserGroup("group1_code:mcLsDsnPc");
            }
        } else {
            buzzniSearchSvo.setUserGroup("group1_code:mcLsDsnPc");
        }

        return buzzniSearchSvo;
    }

    private List<DisplayCategoryRVO> buildCategoryTree(List<DisplayCategoryRVO> flatList, String dmTpCd) {
        Map<String, DisplayCategoryRVO> idToNodeMap = new HashMap<>();
        List<DisplayCategoryRVO> rootNodes = new ArrayList<>();

        for (DisplayCategoryRVO node : flatList) {
            idToNodeMap.put(node.getCtgrCdId(), node);
        }

        // fixme getDmTpCdByCtgrCdId 통해 dmTpCd가 없을 경우 처리 필요

        for (DisplayCategoryRVO node : flatList) {
            String parentId = node.getUpperCtgrCdId();
            node.setDmTpCd(dmTpCd);

            if ("10".equals(dmTpCd)) {
                // KT알파
                if ("0".equals(parentId)) {
                    rootNodes.add(node);
                } else {
                    DisplayCategoryRVO parent = idToNodeMap.get(parentId);
                    if (parent != null) {
                        parent.getChildList().add(node);
                    } else if (!giftshowRootCtgrCdId.equals(parentId) && node.getCtgrDepthDg() == 1) {
                        rootNodes.add(node);
                    }
                }

            } else if ("20".equals(dmTpCd)) {
                // 기프티쇼
                if (giftshowRootCtgrCdId.equals(parentId)) {
                    rootNodes.add(node);
                } else {
                    DisplayCategoryRVO parent = idToNodeMap.get(parentId);
                    if (parent != null) {
                        parent.getChildList().add(node);
                    } else if (!"0".equals(parentId) && node.getCtgrDepthDg() == 2) {
                        rootNodes.add(node);
                    }
                }
            }

        }
        return rootNodes;
    }

    @Override
    public DisplayCategoryMainTabInfoRVO categoryMainTabInfo(HttpServletRequest request, DisplayCategoryMainSVO displayCategoryMainSVO) throws RestException {
        List<DisplayCategoryRVO> rootCategoryList = getRootCategoryList();
        List<DisplayCategoryRVO> alphaCategoryList = rootCategoryList.stream().filter(category -> "10".equals(category.getDmTpCd())).collect(Collectors.toList());
        List<DisplayCategoryRVO> giftShowCategoryList = rootCategoryList.stream().filter(category -> "20".equals(category.getDmTpCd())).collect(Collectors.toList());

        return new DisplayCategoryMainTabInfoRVO(alphaCategoryList, giftShowCategoryList);
    }

    private List<DisplayCategoryRVO> getRootCategoryList() throws RestException {
        return dspData.getRootCategoryList();
    }

    @Override
    public List<ProductSummaryRVO> getRankingProductSummary(HttpServletRequest request, DisplayCategoryMainSVO displayCategoryMainSVO) {
        String expoMdaTpCd = getExpoMdaTpCd(request);    // PC: 004(EC), MO: MC(005), APP: APP(006)

        BestProductSVO bestProductSVO = new BestProductSVO();
        if(bestProductSVO.getCurrentPage() == 0) {
            bestProductSVO.setCurrentPage(1);
        }
        bestProductSVO.setRowsPerList(10);
        bestProductSVO.setRowsPerPage(1);
        bestProductSVO.setExpoMdaTpCd(expoMdaTpCd);
        bestProductSVO.setCtgrCdId("01");

        RestResponse<PagingVO<ProductSummaryRVO>> response = productService.getBestProductSummary(bestProductSVO);
        List<ProductSummaryRVO> rankingProductList = response.getData().getList();
        return rankingProductList;
    }

    @Override
    public List<CommInfoAddInfoRVO> getCategoryMainBannerList() throws RestException {
        CommInfoRVO commInfoDetail = commInfoService.commInfoDetail("IMGS", "IMGS_BNR", "imgCtgrMainBnr");

        if (commInfoDetail == null || commInfoDetail.getAddInfoList().isEmpty()) {
            return new ArrayList<>();
        }

        return commInfoDetail.getAddInfoList();
    }

    private String getExpoMdaTpCd(HttpServletRequest request) {
        String deviceDetail = DeviceUtil.getDeviceDetail(request);

        if (Arrays.asList(CodeConstants.IOS, CodeConstants.ANDROID).contains(deviceDetail)) {
            return EXPO_MDA_TP_CD_006;  // APP
        }

        String expoMdaTpCd = "";
        if (CodeConstants.MC.equals(deviceDetail)) {
            expoMdaTpCd = EXPO_MDA_TP_CD_005;  // MC
        } else if (CodeConstants.EC.equals(deviceDetail)) {
            expoMdaTpCd =  EXPO_MDA_TP_CD_004;  // EC
        }
        return expoMdaTpCd;
    }

    @Override
    public List<GftsPopularBrndRVO> getGiftshowPopularBrandList() throws RestException {
        List<GftsPopularBrndRVO> gftsPopularBrndRVOList = commInfoService.getGiftshowPopularBrandList("BASE", "BASE_BRAND");
        setBrandLogoImage(gftsPopularBrndRVOList);

        return getCategoryMapByBrndId(gftsPopularBrndRVOList);
    }

    @Override
    public List<GftsPopularBrndRVO> getGiftshowBrandInfoList(String ctgrCdId) throws RestException {
        List<GftsPopularBrndRVO> responseList = new ArrayList<>();
        // 1. 카테고리 - 브랜드 매핑 엑셀파일 읽기
        Map<String, String> brandMapByKeyCtgrCdId = getBrandMapByCtgrCdId();

        List<String> ctgrCdIds = getSubCategories(ctgrCdId);

        ctgrCdIds.forEach(cd ->{
            String brndId = brandMapByKeyCtgrCdId.get(cd);

            GftsPopularBrndRVO gftsPopularBrndRVO = new GftsPopularBrndRVO();
            gftsPopularBrndRVO.setCtgrCdId(cd);
            gftsPopularBrndRVO.setCdVal(brndId);
            responseList.add(gftsPopularBrndRVO);
        });
        List<String> brndIdList = responseList.stream().map(GftsPopularBrndRVO::getCdVal).collect(Collectors.toList());

        // 2. 카테고리별 브랜드 정보안 다음, 브랜드로고 조회
        // 3. 조회한 브랜드 로고 셋팅
        List<GftsPopularBrndRVO> brndLogoImgList = displayMainDbMapper.selectGiftshowBrandInfoList(brndIdList);
        brndLogoImgList.forEach(brndInfo ->{
            responseList.forEach(gftsPopularBrndRVO -> {
                if (brndInfo.getCdVal().equals(gftsPopularBrndRVO.getCdVal())) {
                    gftsPopularBrndRVO.setBrndLogoAttFlId(brndInfo.getBrndLogoAttFlId());
                    gftsPopularBrndRVO.setFlNm(brndInfo.getFlNm());
                    gftsPopularBrndRVO.setFlMaskNm(brndInfo.getFlMaskNm());
                    gftsPopularBrndRVO.setUploadPathKey(brndInfo.getUploadPathKey());
                    gftsPopularBrndRVO.setEtc01(brndInfo.getEtc01());
                    gftsPopularBrndRVO.setBrandLogoImgUrl(getBrandLogoImage(brndInfo));
                }
            });
        });

        return responseList;
    }

    private List<String> getSubCategories(String ctgrCdId) throws RestException {
        List<CategoryRVO> subCategories = dspApi.getSubCategories(ctgrCdId);

        return subCategories.stream()
                .map(CategoryRVO::getCtgrCdId)
                .collect(Collectors.toList());
    }

    private String getBrandLogoImage(GftsPopularBrndRVO gftsPopularBrndRVO) {
        String brandLogoImgUrl =  "";
        if (StringUtils.isNotBlank(gftsPopularBrndRVO.getEtc01()) && StringUtils.isNotBlank(gftsPopularBrndRVO.getFlMaskNm())) {
            brandLogoImgUrl = imgRootPath + "/d2" + gftsPopularBrndRVO.getEtc01().replace("/image", "") + gftsPopularBrndRVO.getFlMaskNm();
        }
        return brandLogoImgUrl;
    }

    private void setBrandLogoImage(List<GftsPopularBrndRVO> gftsPopularBrndRVOList) {
        gftsPopularBrndRVOList.forEach(brandInfo -> {
            if (StringUtils.isNotBlank(brandInfo.getEtc01()) && StringUtils.isNotBlank(brandInfo.getFlMaskNm())) {
                String brandLogoImgUrl = imgRootPath + "/d2" + brandInfo.getEtc01().replace("/image", "") + brandInfo.getFlMaskNm();
                brandInfo.setBrandLogoImgUrl(brandLogoImgUrl);
            }
        });
    }

    private Map<String, String> getBrandMapByCtgrCdId() throws RestException{
        return brandCategoryMappingService.readBrandCategoryMappingCsv(1, 2);
    }

    private List<GftsPopularBrndRVO> getCategoryMapByBrndId(List<GftsPopularBrndRVO> gftsPopularBrndRVOList) throws RestException {
        Map<String, String> mappingMap = brandCategoryMappingService.readBrandCategoryMappingCsv(2, 1);

        // 브랜드의 카테고리코드ID 셋팅
        gftsPopularBrndRVOList.forEach(item -> item.setCtgrCdId(mappingMap.get(item.getCdVal())));

        return gftsPopularBrndRVOList.stream()
                .filter(item -> StringUtils.isNotBlank(item.getCtgrCdId()))
                .filter(distinctByKey(GftsPopularBrndRVO::getCtgrCdId))
                .collect(Collectors.toList());
    }

    private static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Set<Object> seen = ConcurrentHashMap.newKeySet();
        return t -> seen.add(keyExtractor.apply(t));
    }

    @Override
    public PagingVO<ProductSummaryRVO> getCrnBestProductSummary(HttpServletRequest request, DisplayTemplateSVO templateSvo) {
        RestResponse<PagingVO<ProductSummaryRVO>> bestProductResponse = getCrnBestProduct(templateSvo, request);
        return bestProductResponse.getData();
    }

    //구좌 랭킹때 사용 추후 개발예정 테스트용
    private RestResponse<PagingVO<ProductSummaryRVO>> getCrnBestProduct(DisplayTemplateSVO svo, HttpServletRequest request) {
        int currentPage = svo.getCurrentPage() != 0 ? svo.getCurrentPage() : 1;
        // 상품노출개수
        int prdExpoCont = svo.getPrdExpoCont() != null ? svo.getPrdExpoCont() : 5;

        // 베스트상품 조회
        BestProductSVO productSvo = new BestProductSVO();
        productSvo.setCurrentPage(currentPage);
        productSvo.setRowsPerList(prdExpoCont);
        productSvo.setRowsPerPage(prdExpoCont);
        productSvo.setExpoMdaTpCd(EXPO_MDA_TP_CD_004);
        productSvo.setCtgrCdId("giftishow".equals(svo.getTabType()) ? giftshowRootCtgrCdId : svo.getCtgrCdId());

        return productService.getBestProductSummary(productSvo);
    }

    @Override
    public RestResponse<DspBroadcastRVO> getBroadCastInfo(DspBroadcastSVO dspBroadcastSVO, String deviceTp, Boolean broadcastRefresh) throws RestException {
        try {
            vodCachePerRequest.remove();

            DspCrnSVO dspCrnSVO = new DspCrnSVO();
            dspCrnSVO.setCstId(StringUtils.defaultString(SessionUtil.getCstId(), ""));
            dspCrnSVO.setDeviceTp(deviceTp);
            dspCrnSVO.setDateValue(dspBroadcastSVO.getDateValue());
            dspCrnSVO.setCstClsfCd(StringUtils.defaultString(SessionUtil.getCstClsfCd(), "001"));
            dspCrnSVO.setCstGdTpCd(StringUtils.defaultString(SessionUtil.getCstGdTpCd(), "240"));

            DspBroadcastRVO dspBroadcastRVO = new DspBroadcastRVO();

            String broadcastType = dspBroadcastSVO.getBroadcastType();

            // TV 스케줄 설정
            if (!"tvPlus".equals(broadcastType)) {
                dspBroadcastRVO.setTvScheduleList(getScheduleOnAirInfo("1", dspCrnSVO, broadcastRefresh));
            }
            // TV Plus 스케줄 설정
            if (!"tv".equals(broadcastType)) {
                dspBroadcastRVO.setTvPlusScheduleList(getScheduleOnAirInfo("2", dspCrnSVO, broadcastRefresh));
            }

            return new RestResponse<>(dspBroadcastRVO, HttpStatus.OK, messageSource);

        } catch (RestException e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    public RestResponse<BuzzniRecommendRVO> getBuzzniRecommendProductList(ProductSearchSVO svo) throws RestException {
        return buzzniSearchService.getBuzzniRecommendProductList(svo);
    }

    @Override
    public RestResponse<DspCrnMasterRVO> getPreviewCrnDetailInfo(String dpPageCrnId) throws RestException {
        try {
            DspCrnSVO svo = new DspCrnSVO();
            svo.setCstClsfCd("001");
            RestResponse<DspCrnMasterRVO> restResp = (RestResponse<DspCrnMasterRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/display/preview/crn/" +dpPageCrnId, null, RestResponse.class, restUtil.getHeader()).getBody();
            DspCrnMasterRVO dspCrnMasterRVO = objectMapper.convertValue(restResp.getData(), DspCrnMasterRVO.class);
            //온에어, TV쇼핑 구좌일때 편성표 목록을 redis 캐시로부터 받아옴
            String dpCrnNo = dspCrnMasterRVO.getDpCrnNo();

            // On Air (일반)
            if (DspCrnEnum.ON_AIR_CMN.equals(DspCrnEnum.lookup(dpCrnNo))
            || DspCrnEnum.RECOMMEND_TV_ONAIR.equals(DspCrnEnum.lookup(dpCrnNo))
            || DspCrnEnum.RECOMMEND_TV_PLUS.equals(DspCrnEnum.lookup(dpCrnNo))) {
                String rltmChnlClsfCd = dspCrnMasterRVO.getDtlInfo().getRltmChnlClsfCd();

                if ("10".equals(rltmChnlClsfCd) || DspCrnEnum.RECOMMEND_TV_ONAIR.equals(DspCrnEnum.lookup(dpCrnNo))) {
                    // TV 채널: tvScheduleList에 현재 방송 중인 것만
                    List<TvshoppingScheduleWithProductRVO> tvScheduleList = getOnAirCrnInfo("1", svo, false);
                    List<TvshoppingScheduleWithProductRVO> resultList = new ArrayList<>();
                    if (tvScheduleList != null) {
                        for (TvshoppingScheduleWithProductRVO entry : tvScheduleList) {
                            if (entry.isOnair()) {
                                resultList.add(entry);
                                break;
                            }
                        }
                    }
                    dspCrnMasterRVO.setTvScheduleList(resultList);
                } else if ("20".equals(rltmChnlClsfCd) || DspCrnEnum.RECOMMEND_TV_PLUS.equals(DspCrnEnum.lookup(dpCrnNo))) {
                    // TV+ 채널: tvPlusScheduleList에 현재 방송 중인 것만
                    List<TvshoppingScheduleWithProductRVO> tvPlusScheduleList = getOnAirCrnInfo("2", svo, false);
                    List<TvshoppingScheduleWithProductRVO> resultList = new ArrayList<>();
                    if (tvPlusScheduleList != null) {
                        for (TvshoppingScheduleWithProductRVO entry : tvPlusScheduleList) {
                            if (entry.isOnair()) {
                                resultList.add(entry);
                                break;
                            }
                        }
                    }
                    dspCrnMasterRVO.setTvPlusScheduleList(resultList);
                }
            }

            // On Air (탐색)
            if (DspCrnEnum.ON_AIR_DISC.equals(DspCrnEnum.lookup(dpCrnNo))) {
                dspCrnMasterRVO.setTvScheduleList(getOnAirCrnInfo("1", svo, false));
                dspCrnMasterRVO.setTvPlusScheduleList(getOnAirCrnInfo("2", svo, false));
            }

            return new RestResponse<>(dspCrnMasterRVO, HttpStatus.OK, messageSource);
        } catch (RestException e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    private String setExpoChnlTpCd(String deviceTp) {
        if(CodeConstants.EC.equals(deviceTp)) {
            return CodeConstants.EXPO_CHNL_TP_CD_30;
        } else if(CodeConstants.MC.equals(deviceTp)) {
            return CodeConstants.EXPO_CHNL_TP_CD_40;
        }
        else if (CodeConstants.APP.equals(deviceTp)) {
            return CodeConstants.EXPO_CHNL_TP_CD_50;
        }

        return CodeConstants.EXPO_CHNL_TP_CD_30;
    }

    private List<String> setExpoChnlTpCds(String deviceTp) {
        List<String> codes = new ArrayList<>();
        codes.add(CodeConstants.EXPO_CHNL_TP_CD_00); // 채널 전체는 항상 포함

        if (deviceTp == null) {
            return codes;
        }

        switch (deviceTp) {
            case CodeConstants.EC:
                codes.add(CodeConstants.EXPO_CHNL_TP_CD_10); // Web 전체
                codes.add(CodeConstants.EXPO_CHNL_TP_CD_30); // PC Web
                break;
            case CodeConstants.MC:
                codes.add(CodeConstants.EXPO_CHNL_TP_CD_10); // Web 전체
                codes.add(CodeConstants.EXPO_CHNL_TP_CD_20); // MC
                codes.add(CodeConstants.EXPO_CHNL_TP_CD_40); // Mobile Web
                break;
            case CodeConstants.APP:
                codes.add(CodeConstants.EXPO_CHNL_TP_CD_20); // MC
                codes.add(CodeConstants.EXPO_CHNL_TP_CD_50); // APP
                break;
            default:
                break;
        }

        return codes;
    }

    /**
     * 주어진 deviceTp와 expoChnlTpCd가 허용되는 조합인지 판별
     */
    public boolean isExpoChnlAllowed(String deviceTp, String expoChnlTpCd) {

        if (CodeConstants.EXPO_CHNL_TP_CD_00.equals(expoChnlTpCd)) {
            return true;
        }

        List<String> allowedCodes = setExpoChnlTpCds(deviceTp);
        return allowedCodes.contains(expoChnlTpCd);
    }


    private String getPossibleExpoChnls(String expoChnlTpCd) {
        switch (expoChnlTpCd) {
            case CodeConstants.EXPO_CHNL_TP_CD_10:
                return "PC, 모바일 웹";
            case CodeConstants.EXPO_CHNL_TP_CD_20:
                return "모바일 웹, 앱(KT알파 쇼핑, 기프티쇼)";
            case CodeConstants.EXPO_CHNL_TP_CD_30:
                return "PC";
            case CodeConstants.EXPO_CHNL_TP_CD_40:
                return "모바일 웹";
            case CodeConstants.EXPO_CHNL_TP_CD_50:
                return "앱(KT알파 쇼핑, 기프티쇼)";
            default:
                return "";
        }
    }

    /**
     * 온에어 구좌 상품 상세 조회 (TV or TV Plus)
     */
    private List<TvshoppingScheduleWithProductRVO> getOnAirCrnInfo(String type, DspCrnSVO dspCrnSVO, Boolean broadcastRefresh) throws RestException {
        String cstClsfCd = dspCrnSVO.getCstClsfCd();

        String searchDate = dspCrnSVO.getDateValue();
        if(StringUtils.isEmpty(searchDate)) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
            searchDate = sdf.format(new Date());
        }

        List<TvshoppingScheduleWithProductRVO> rvos;

        // broadcastRefresh가 true이면 캐시 갱신, 아니면 일반 조회 (캐시 사용)
        if (Boolean.TRUE.equals(broadcastRefresh)) {
            // 캐시 갱신하면서 데이터 가져오기
            rvos = dspApi.getTvShoppingSchedulePagingListWithCacheRefresh(type, searchDate, cstClsfCd, dspCrnSVO.getCstGdTpCd());
        } else {
            // 일반 조회 (캐시 사용)
            rvos = dspApi.getTvShoppingSchedulePagingList(type, searchDate, cstClsfCd, dspCrnSVO.getCstGdTpCd());
        }

        //상품 좋아요 정보를 업데이트
        //dspData.updateTvShoppingProductWishRegistered(rvos);
        return rvos;
    }

    /**
     * 숏폼 프로그램코드 VOD리스트 조회
     */
    private List<RvwProductRVO> getCrnPgmVodInfo(DspCrnSVO dspCrnSVO) throws RestException {
        return dspApi.getCrnPgmVodList(dspCrnSVO);
    }

    /**
     * 편성표용 온에어 상품 상세 조회 (TV or TV Plus)
     */
    private List<TvshoppingScheduleWithProductRVO> getScheduleOnAirInfo(String type, DspCrnSVO dspCrnSVO, Boolean broadcastRefresh) throws RestException {
        String cstClsfCd = dspCrnSVO.getCstClsfCd();

        String searchDate = dspCrnSVO.getDateValue();
        if(StringUtils.isEmpty(searchDate)) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
            searchDate = sdf.format(new Date());
        }

        // 새로고침 버튼 클릭 시 캐시를 갱신, 아니면 일반 캐시된 데이터 사용
        if (Boolean.TRUE.equals(broadcastRefresh)) {
            return dspApi.getScheduleTvShoppingSchedulePagingListWithCacheRefresh(type, searchDate, cstClsfCd, dspCrnSVO.getCstGdTpCd());
        } else {
            return dspApi.getScheduleTvShoppingSchedulePagingList(type, searchDate, cstClsfCd, dspCrnSVO.getCstGdTpCd());
        }
    }

    @Override
    @Async
    public void cachePutAllCategoryMethods() throws RestException {
        dspApi.getAllDisplayCategoryCachePut();
        dspApi.getRootCategoryListCachePut();
        brandCategoryMappingService.readBrandCategoryMappingCsvCachePut(1, 2);
        brandCategoryMappingService.readBrandCategoryMappingCsvCachePut(2, 1);
    }
}
