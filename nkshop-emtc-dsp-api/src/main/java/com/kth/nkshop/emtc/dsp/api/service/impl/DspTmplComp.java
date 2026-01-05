package com.kth.nkshop.emtc.dsp.api.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.display.TimeDealRVO;
import com.kth.nkshop.emtc.domain.dsp.display.TimeDealSVO;
import com.kth.nkshop.emtc.domain.dsp.product.BestProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.CornerItemWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.PriceBestForGiftWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.product.TimeDealWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwProductRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerExpoRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlBrdSchdSecondListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlSchdInfoListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlSchdSecondListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.request.MlSchdListSVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.DisplayDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.DspDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.BroadcastScheduleService;
import com.kth.nkshop.emtc.dsp.api.service.ProductService;
import com.kth.nkshop.emtc.dsp.api.service.RvwSpecialplanService;
import com.kth.nkshop.emtc.dsp.api.service.SpecialplanService;

@Component
public class DspTmplComp {
    
    private Logger log = LoggerFactory.getLogger(getClass());

    @Value("${api.mobilelive.url}")
    private String mlApiUrl;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private SpecialplanService specialplanService;
    
    @Autowired
    private BroadcastScheduleService broadcastScheduleService;
    
    @Autowired
    private RvwSpecialplanService rvwSpecialplanService;
    
    @Autowired
    private DisplayDspDbMapper displayDspDbMapper;

    @Autowired
    private DspDspDbMapper dspMapper;
    
    @Autowired
    private RestUtil restUtil;
    
    private static final String DEL = ":";
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    private class ItemReq {
        private DisplayTemplateSVO      templateSvo;
        private DisplayCornerContentSVO contentsSvo;
        private DisplayCornerRVO        corner;
        private DisplayCornerTargetRVO  item;
        private Map<String, String>     cornerExpoMap;
        public ItemReq(DisplayTemplateSVO templateSvo, DisplayCornerContentSVO contentsSvo, DisplayCornerRVO corner, DisplayCornerTargetRVO item, Map<String, String> cornerExpoMap) {
            this.templateSvo = templateSvo;
            this.contentsSvo = contentsSvo;
            this.corner = corner;
            this.item = item;
            this.cornerExpoMap = cornerExpoMap;
        }
        public DisplayTemplateSVO template() {
            return templateSvo;
        }
        public DisplayCornerContentSVO contents() {
            return contentsSvo;
        }
        public DisplayCornerRVO corner() {
            return corner;
        }
        public DisplayCornerTargetRVO item() {
            return item;
        }
        public String key() {
            return new StringBuilder()
                    .append(templateSvo.getCtgrCdId())
                    .append(DEL).append(corner.getTmplNo())
                    .append(DEL).append(corner.getDpCrnNo())
                    .append(DEL).append(item.getDpCrnItmNo())
                    .toString();
        }
        // 카테고리:템플릿:코너:아이템:노출정보 (getCrnItmExpoClsfCd 는 화면처리, 여기에선 사용하지 않는다.)
        // TODO 기능 테스트 필요
        public String expoKey(String crnExpoInfoCd) {
            return new StringBuilder()
                    .append(templateSvo.getCtgrCdId())
                    .append(DEL).append(corner.getTmplNo())
                    .append(DEL).append(corner.getDpCrnNo())
                    .append(DEL).append(item.getDpCrnItmNo())
                    .append(DEL).append(crnExpoInfoCd)
                    .toString();
        }
        public boolean expoExist(String crnExpoInfoCd) {
            return Objects.nonNull(cornerExpoMap) && cornerExpoMap.containsKey(expoKey(crnExpoInfoCd));
        }
        public String expo(String crnExpoInfoCd) {
            return MapUtils.getString(cornerExpoMap, expoKey(crnExpoInfoCd));
        }
        public boolean expoEquals(String crnExpoInfoCd, String val) {
            return StringUtils.equals(expo(crnExpoInfoCd), val);
        }
        public Map<String, String> expoMap() {
            String key = key() + DEL;
            return Optional.ofNullable(cornerExpoMap).orElseGet(LinkedHashMap::new).entrySet().stream()
                    .filter(entry -> StringUtils.isNotBlank(entry.getKey()))
                    .filter(entry -> StringUtils.startsWith(entry.getKey(), key))
                    .collect(LinkedHashMap::new,
                            (m, entry) -> m.put(StringUtils.substringAfterLast(entry.getKey(), DEL), entry.getValue()),
                            LinkedHashMap::putAll);
        }
        public CornerItemWithProductSVO newCornerItemSvo() {
            CornerItemWithProductSVO cornerItemSvo = new CornerItemWithProductSVO();
            cornerItemSvo.setTmplNo(corner.getTmplNo());
            cornerItemSvo.setDpCrnNo(corner.getDpCrnNo());
            cornerItemSvo.setDpCrnItmNo(item.getDpCrnItmNo());
            cornerItemSvo.setCrnItmClsfCd(item.getCrnItmClsfCd());
            cornerItemSvo.setCtgrCdId(templateSvo.getCtgrCdId());
            cornerItemSvo.setItmDpCunt(item.getItmDpCunt());
            cornerItemSvo.setCstId(templateSvo.getCstId());
            cornerItemSvo.setExpoMmrClsfCd(templateSvo.getExpoMmrClsfCd());
            cornerItemSvo.setExpoMdaTpCd(templateSvo.getExpoMdaTpCd());
            cornerItemSvo.setDisplayDate(templateSvo.getDisplayDate());
            cornerItemSvo.setPrdListType("cornerItem");
            return cornerItemSvo;
        }
    }
    
    private DisplayCornerTargetRVO procItemProduct(ItemReq req) {
        DisplayCornerContentSVO contentsSvo = req.contents();
        DisplayCornerTargetRVO item = req.item();
        try {
            item.setPrdExpoInfoVal(req.expo("011002"));     // 상품 연결 추천 아이템 노출 정보
            item.setBadgeExpoFlag(req.expoExist("001001"));
            item.setProdBuyCountExpoFlag(req.expoExist("001002"));
            // 파라미터 : ctgrCdId, tmplNo, dpCrnNo, dpCrnItmNo, crnItmClsfCd(상품구좌 식별용), displayDate, itmDpCunt
            // 반복 호출이 아닌 템플릿 단위 일괄처리 가능하다.
            List<String> productIds = displayDspDbMapper.getDisplayCornerContentIds(contentsSvo);
            if(!productIds.isEmpty()) {
                List<ProductSummaryRVO> products = productService.getCornerItemProductSummaryList(req.newCornerItemSvo());
                
                // KSHOPSR-7876 대표상품 전시여부 'N'일 경우 미노출 처리
                // KSHOPSR-8660 +팔 수 없는 상품이 없는 팩상품도 미노출 처리됨 (ProductEtcDspDbMapper.getCategoryProductSummaryList)
                if(products != null && CollectionUtils.isNotEmpty(products)) {
                	ListIterator<ProductSummaryRVO> iter = products.listIterator();
                	while(iter.hasNext()) {
                		ProductSummaryRVO ele = iter.next();
                		String pkprdClsfCd = ele.getPkprdClsfCd();
                		if(pkprdClsfCd != null && !pkprdClsfCd.equals("")) {
                			if(StringUtils.equals(pkprdClsfCd, "40") && ele.getPrdId() == null) {
                				iter.remove();
                			}
                		}
                	}
                }
                
                item.setProducts(products);
            }
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return item;
    }

    private DisplayCornerTargetRVO procItemSpecialPlan(ItemReq req) {
        DisplayCornerContentSVO contentsSvo = req.contents();
        DisplayCornerTargetRVO item = req.item();
        try {
            List<String> specialplanIds = displayDspDbMapper.getDisplayCornerContentIds(contentsSvo);
            if(!specialplanIds.isEmpty()) {
                SpecialplanListSVO specialplanSvo = new SpecialplanListSVO();
                specialplanSvo.setSpecialplanIds(specialplanIds);
                item.setSpecialPlans(specialplanService.getSpecialplanListWithProducts(specialplanSvo));
            }
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return item;
    }

    private DisplayCornerTargetRVO procItemUnitSpecialPlan(ItemReq req) {
        DisplayCornerTargetRVO item = req.item();
        try {
            // TODO contentIds 일괄처리
            item.setContentIds(displayDspDbMapper.getDisplayCornerContentIds(req.contents()));
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return item;
    }

    private DisplayCornerTargetRVO procItemBest(ItemReq req) {
        DisplayTemplateSVO templateSvo = req.template();
        DisplayCornerTargetRVO item = req.item();
        try {
            BestProductSVO bestProductSvo = new BestProductSVO();
            // TODO 페이징 처리 이렇게 하는 이유 확인 필요
            bestProductSvo.setCurrentPage(templateSvo.getCurrentPage() != 0 ? templateSvo.getCurrentPage() : 1);
            bestProductSvo.setRowsPerList(templateSvo.getRowsPerList() != 0 ? templateSvo.getRowsPerList() : 100);
            bestProductSvo.setRowsPerPage(10);
            bestProductSvo.setCstId(templateSvo.getCstId());
            // TODO 왜 메인만 하드코딩 예외처리 하는지 점검 필요
            if(templateSvo.getCtgrCdId() != null && !templateSvo.getCtgrCdId().equals("589") && !templateSvo.getCtgrCdId().equals("549")) {
                bestProductSvo.setCtgrCdId(templateSvo.getCtgrCdId());
            }

            // KSHOPSR-12486 베스트 상품 노출 구좌 상품 노출 개선
            if("589".equals(templateSvo.getCtgrCdId())) {
                bestProductSvo.setRowsPerList(30);
                bestProductSvo.setCtgrCdId("01");
                bestProductSvo.setBroadcast(true);
            }
            
            bestProductSvo.setExpoMmrClsfCd(templateSvo.getExpoMmrClsfCd());
            PagingVO<ProductSummaryRVO> productsPaging = productService.getBestProductSummaryList(bestProductSvo);
            if(productsPaging != null) {
                item.setProducts(productsPaging.getList());
            }            
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return item;
    }
    
    private DisplayCornerTargetRVO procItemTheme(ItemReq req) {
        DisplayCornerTargetRVO item = req.item();
        DisplayCornerContentSVO contentsSvo = req.contents();
        try {
            // 하위 호환 TODO 삭제할 수 있으면 삭제 (화면 확인)
            item.setPrdExpoInfoVal01(req.expoExist("008001"));
            item.setPrdExpoInfoVal02(req.expoExist("008002"));
            item.setContents(displayDspDbMapper.getDisplayCornerContentList(contentsSvo));
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return item;
    }
    
    // TODO 이건 통으로 제거할 수 있음 확인 필요
    private DisplayCornerTargetRVO procItemTVShopping(ItemReq req) {
        DisplayTemplateSVO templateSvo = req.template();
        DisplayCornerTargetRVO item = req.item();
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
            // Live 방송 조회
            TvshoppingScheduleSVO tvshoppingSvo = new TvshoppingScheduleSVO();
            if(!StringUtil.isEmpty(templateSvo.getCstId())) {
                tvshoppingSvo.setCstId(templateSvo.getCstId());
            }
            if(!StringUtil.isEmpty(templateSvo.getExpoMmrClsfCd())) {
                tvshoppingSvo.setSessionCstClsfCd(templateSvo.getExpoMmrClsfCd());
            }
            tvshoppingSvo.setClientMediaType("MC");
            tvshoppingSvo.setSearchDate(sdf.format(new Date()));
            TvshoppingScheduleWithProductRVO liveTvShoppingCurrent = null;
            TvshoppingScheduleWithProductRVO liveTvShoppingNext = null;
            // 현재 방송정보
            tvshoppingSvo.setMode("now");
            liveTvShoppingCurrent = broadcastScheduleService.getCurrentTvShoppingScheduleProduct(tvshoppingSvo);
            // 다음 방송정보
            tvshoppingSvo.setMode("next");
            liveTvShoppingNext = broadcastScheduleService.getCurrentTvShoppingScheduleProduct(tvshoppingSvo);
            //현재 TV쇼핑이 없을 경우 이전방송으로 노출
            if(liveTvShoppingCurrent == null) {
                log.info("현재 방송 편성 없음");
                tvshoppingSvo.setCurrentPage(1);
                tvshoppingSvo.setRowsPerList(10);
                tvshoppingSvo.setRowsPerPage(1);
                // 개수 조회
                final int count = broadcastScheduleService.getTvShoppingScheduleCount(tvshoppingSvo);
                // 목록 조회
                List<TvshoppingScheduleWithProductRVO> rvo = broadcastScheduleService.getTvShoppingScheduleList(tvshoppingSvo);
                PagingVO<TvshoppingScheduleWithProductRVO> tvshoppingList = new PagingVO<>(tvshoppingSvo, count);
                tvshoppingList.setList(rvo);
                List<TvshoppingScheduleWithProductRVO> tempList = new ArrayList<>();
                if(tvshoppingList != null && tvshoppingList.getList() != null) {
                    for(int i = 0; i < tvshoppingList.getList().size(); i++) {
                        if(tvshoppingList.getList().get(i).getState() < 0) {
                            tempList.add(tvshoppingList.getList().get(i));
                        }else {
                            break;
                        }
                    }
                    if(!tempList.isEmpty()) {
                        Collections.reverse(tempList);
                        liveTvShoppingCurrent = tempList.get(0);
                    }
                }
            }
            // 데이터가 존재하지 않을 경우 오류 방지를 위해 비어있는 객체를 생성하여 보내 줌
            if(liveTvShoppingCurrent == null) {
                liveTvShoppingCurrent = new TvshoppingScheduleWithProductRVO();
            }
            if(liveTvShoppingNext == null) { 
                liveTvShoppingNext = new TvshoppingScheduleWithProductRVO();
            }
            item.setLiveBroadcastCurrent(liveTvShoppingCurrent);
            item.setLiveBroadcastNext(liveTvShoppingNext);
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return item;
    }
    
    private DisplayCornerTargetRVO procItemRecommend(ItemReq req) {
        DisplayTemplateSVO templateSvo = req.template();
        DisplayCornerTargetRVO item = req.item();
        // 현재 하나 정의됨 (RMD_EXPO_CLSF_CD 를 키로 조회되는 값)
        String expoInfoCd = "011001";
        try {
            item.setPrdExpoInfoVal(req.expo(expoInfoCd));
            if (req.expoEquals(expoInfoCd, "012")) {
                PriceBestForGiftWithProductSVO priceBestForGiftWithProductSVO = new PriceBestForGiftWithProductSVO();
                priceBestForGiftWithProductSVO.setCstId(templateSvo.getCstId());
                priceBestForGiftWithProductSVO.setExpoMmrClsfCd(templateSvo.getExpoMmrClsfCd());
                priceBestForGiftWithProductSVO.setExpoMdaTpCd(templateSvo.getExpoMdaTpCd());
                priceBestForGiftWithProductSVO.setPrdListType("priceBestForGift");
                priceBestForGiftWithProductSVO.setItmDpCunt(1000);
                List<ProductSummaryRVO> products = productService.getPriceBestForGiftProductSummaryList(priceBestForGiftWithProductSVO);
                item.setProducts(products);
            }
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return item;
    }
    
    private DisplayCornerTargetRVO procItemTimedeal(ItemReq req) {
        DisplayTemplateSVO templateSvo = req.template();
        DisplayCornerContentSVO contentsSvo = req.contents();
        DisplayCornerTargetRVO item = req.item();
        String crnItmExpoClsfCd = item.getCrnItmExpoClsfCd(); // 구좌 아이템 노출 유형
        // 현재 하나 정의됨 (TMDL_EXPO_CLSF_CD 를 키로 조회되는 값)
        String expoInfoCd = "012001";
        try {
            // SVO 세팅
            TimeDealSVO timeDealSvo = new TimeDealSVO();
            timeDealSvo.setTmdlExpoClsfCd(req.expo(expoInfoCd));
            timeDealSvo.setCrnItmExpoClsfCd(crnItmExpoClsfCd);
            timeDealSvo.setExpoMmrClsfCd(templateSvo.getExpoMmrClsfCd());
            timeDealSvo.setExpoMdaTpCd(templateSvo.getExpoMdaTpCd());
            TimeDealRVO timeDealRvo = displayDspDbMapper.getTimeDealInfo(timeDealSvo);
            log.info("timeDealSvo >>"+timeDealSvo);
            log.info("timeDealRvo1 >>"+timeDealRvo);
            // 타임딜 마스터 데이터가 존재할 경우 상품데이터를 조회
            if(timeDealRvo != null) {
                // 마스터 데이터에 연결된 컨텐츠(상품) 정보 조회
                TimeDealWithProductSVO timeDealWithProductSVO = new TimeDealWithProductSVO();
                timeDealWithProductSVO.setCstId(templateSvo.getCstId());
                timeDealWithProductSVO.setExpoMmrClsfCd(templateSvo.getExpoMmrClsfCd());
                timeDealWithProductSVO.setExpoMdaTpCd(templateSvo.getExpoMdaTpCd());
                timeDealWithProductSVO.setTmdlNo(timeDealRvo.getTmdlNo());
                timeDealWithProductSVO.setItmDpCunt(item.getItmDpCunt());
                timeDealWithProductSVO.setTmdlExpoClsfCd(timeDealRvo.getTmdlExpoClsfCd());
                timeDealWithProductSVO.setPrdListType("timeDeal");
                timeDealRvo.setProductList(productService.getTimeDealProductSummaryList(timeDealWithProductSVO));
                
                // KSHOPSR-7876 대표상품 전시여부 'N'일 경우 미노출 처리
                if(timeDealRvo.getProductList() != null && CollectionUtils.isNotEmpty(timeDealRvo.getProductList())) {
                	ListIterator<ProductSummaryRVO> iter = timeDealRvo.getProductList().listIterator();
                	while(iter.hasNext()) {
                		ProductSummaryRVO ele = iter.next();
                		String pkprdClsfCd = ele.getPkprdClsfCd();
                		if(pkprdClsfCd != null && !pkprdClsfCd.equals("")) {
                			if(StringUtils.equals(pkprdClsfCd, "40") && ele.getPrdId() == null) {
                				iter.remove();
                			}
                		}
                	}
                }
            }
            
            item.setTimeDeal(Optional.ofNullable(timeDealRvo).orElseGet(TimeDealRVO::new));
            // 더보기 링크가 구좌 컨텐츠에 추가되는 관계로 컨텐츠 리스트를 넘겨주는 로직 추가
            item.setContents(displayDspDbMapper.getDisplayCornerContentList(contentsSvo));            
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return item;
    }

    @SuppressWarnings("unchecked")
    private DisplayCornerTargetRVO procItemMobileLive(ItemReq req) {
        DisplayTemplateSVO templateSvo = req.template();
        DisplayCornerContentSVO contentsSvo = req.contents();
        DisplayCornerTargetRVO item = req.item();
        String crnItmExpoClsfCd = item.getCrnItmExpoClsfCd(); // 구좌 아이템 노출 유형 (모바일 라이브는 예외적으로 구좌 노출 구분 코드 사용하고 있다. (화면 관련), TODO 정리필요 (데이터 마이그레이션 선 작업 필요)
        try {
            
            if (StringUtils.equals(crnItmExpoClsfCd, "040")) {
                List<String> brdSchdIds = displayDspDbMapper.getDisplayCornerContentIds(contentsSvo);
                List<MlSchdInfoListRVO> vodMlSchdInfoList = new ArrayList<MlSchdInfoListRVO>();
                
                if(!brdSchdIds.isEmpty()) {
                    MlSchdListSVO schdSvo = new MlSchdListSVO();
                    schdSvo.setClientMediaType(templateSvo.getDeviceDetail());
                    schdSvo.setCstClsfCd(templateSvo.getExpoMmrClsfCd());
                    schdSvo.setSearchType("vod");
                    schdSvo.setBrdSchdIds(brdSchdIds);
                    
                    RestResponse<MlBrdSchdSecondListRVO> restResponse = (RestResponse<MlBrdSchdSecondListRVO>) restUtil.sendPOSTRestFul
                            ( mlApiUrl + "/2.0/getBroadcastSchdList",schdSvo, RestResponse.class,
                                    restUtil.getHeader()).getBody();
                    
                    MlBrdSchdSecondListRVO mlBrdSchdSecondList = objectMapper.convertValue(restResponse.getData(), MlBrdSchdSecondListRVO.class);
                    
                    
                    List<MlSchdInfoListRVO> tempMlSchdInfoList = new ArrayList<MlSchdInfoListRVO>();
                        
                    List<MlSchdSecondListRVO> schdList = mlBrdSchdSecondList.getSchdList();
                    
                    ProductSummarySVO productSvo = new ProductSummarySVO();
                    productSvo.setCstId(templateSvo.getCstId());
                    productSvo.setExpoMmrClsfCd(templateSvo.getSessionCstClsfCd());
                    
                    for (MlSchdSecondListRVO mlSchdSecond : schdList) {
                        List<MlSchdInfoListRVO> MlSchdInfoList =  mlSchdSecond.getItemList();
                        for(MlSchdInfoListRVO mlSchdInfo : MlSchdInfoList) {
                            ProductSummaryRVO dpProductInfo = null;
                            
                            if(mlSchdInfo.getDlgPrdId() != null && !mlSchdInfo.getDlgPrdId().equals("")) {
                                productSvo.setPrdId(mlSchdInfo.getDlgPrdId());
                                List<ProductSummaryRVO> productSummaryList = productService.getProductSummaryInfoList(productSvo);
                                if(null != productSummaryList && productSummaryList.size() > 0) {
                                    dpProductInfo = productSummaryList.get(0);
                                }
                                mlSchdInfo.setDpPrdInfo(dpProductInfo);
                            }
                            
                            tempMlSchdInfoList.add(mlSchdInfo);
                        }
                    }
                    
                    for(String brdSchdId : brdSchdIds) {
                        for(MlSchdInfoListRVO vodMlSchdInfo : tempMlSchdInfoList) {
                            if(vodMlSchdInfo.getBrdSchdId().equals(brdSchdId)) {
                                vodMlSchdInfoList.add(vodMlSchdInfo);
                            }
                        }
                    }

                }
                
                item.setNextMlSchdInfoList(vodMlSchdInfoList);                    
            }
            
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return item;
    }
    
    public DisplayTemplateRVO getCategoryTemplateSimple(String ctgrCdId, String tmplNo) {
        DisplayTemplateSVO svo = new DisplayTemplateSVO();
        svo.setCtgrCdId(ctgrCdId);
        svo.setTmplNo(tmplNo);
        return displayDspDbMapper.getCategoryTemplate(svo);
    }
    
    /* 기획PGM 구좌  추가*/
    private DisplayCornerTargetRVO procItemPGM(ItemReq req) {
        DisplayTemplateSVO templateSvo = req.template();
        DisplayCornerContentSVO contentsSvo = req.contents();
        DisplayCornerTargetRVO item = req.item();
        
        try {
        	contentsSvo.setCrnExpoInfoCd("201001");
        	log.info("PGM >>>>>>>>> contentsSvo : " + contentsSvo);
            List<DisplayCornerExpoRVO> contentIds = displayDspDbMapper.getDisplayCornerExpo(contentsSvo);
            
            if(!contentIds.isEmpty()) {
            	log.info("PGM>>>>>>>>> contentIds : " + contentIds);
            	RvwSpecialplanSVO rvwSpecialplanSVO = new RvwSpecialplanSVO();
            	rvwSpecialplanSVO.setSpdpId(contentIds.get(0).getCrnExpoInfoLwstCdVal());
            	rvwSpecialplanSVO.setExpoMmrClsfCd(templateSvo.getExpoMmrClsfCd());
            	rvwSpecialplanSVO.setReplayExpoCont(10);
            	
            	// 리뷰기획전 기본 정보 조회
            	RvwSpecialplanRVO rvwSpecialplanRVO = rvwSpecialplanService.getRvwSpecialplanDetail(rvwSpecialplanSVO);
            	
            	if(rvwSpecialplanRVO != null) {
            		log.info("PGM>>>>>>>>> rvwSpecialplanRVO : " + rvwSpecialplanRVO);
            		if("Y".equals(rvwSpecialplanRVO.getPrvYn())) {
            			rvwSpecialplanSVO.setReplayExpoCont(rvwSpecialplanRVO.getReplayExpoCont());
            			List<RvwProductRVO> pgmVodList = rvwSpecialplanService.getPgmVodList(rvwSpecialplanSVO);
            			log.info("PGM>>>>>>>>> pgmVodList : " + pgmVodList);
            			if(pgmVodList != null && pgmVodList.size() > 0) {
            				item.setPgmVodList(pgmVodList);
            			}
            		}
            	}
            }
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return item;
    }
    
    public DisplayTemplateRVO getCategoryTemplate(DisplayTemplateSVO templateSvo) throws RestException {
        
        // 파라미터 : tmplNo, ctgrCdId, displayDate
        DisplayTemplateRVO templateRvo = displayDspDbMapper.getCategoryTemplate(templateSvo);
        if (templateRvo == null) {
            return templateRvo;     // null 에 대한 예외처리 필요 (템플릿이 없다는건?)
        }
        // not null
        String ctgrCdId = templateSvo.getCtgrCdId();
        String tmplNo = templateRvo.getTmplNo();
        String expoMdaTpCd = templateSvo.getExpoMdaTpCd();
        Map<String, String> cornerExpoMap = dspMapper.selectDisplayCornerExpoMap(ctgrCdId, tmplNo);
        Map<String, Map<String, Object>> urlMap = dspMapper.selectDisplayCornerUrlMap(ctgrCdId, tmplNo, expoMdaTpCd);
        
        for(DisplayCornerRVO corner : templateRvo.getDisplayCornerList()) {
            String dpCrnNo = corner.getDpCrnNo();
            for(DisplayCornerTargetRVO item : corner.getDisplayCornerTargetList()) {
                
                String dpCrnItmNo = item.getDpCrnItmNo();
                String crnItmClsfCd = item.getCrnItmClsfCd();
 
                DisplayCornerContentSVO contentsSvo = new DisplayCornerContentSVO(); // 구좌 내 아이템별 필요한 정보 조회를 위한 파라메터 설정
                contentsSvo.setTmplNo(tmplNo);
                contentsSvo.setDpCrnNo(dpCrnNo);
                contentsSvo.setDpCrnItmNo(dpCrnItmNo);
                contentsSvo.setCrnItmClsfCd(crnItmClsfCd);
                contentsSvo.setCtgrCdId(ctgrCdId);
                contentsSvo.setItmDpCunt(item.getItmDpCunt());
                contentsSvo.setExpoMdaTpCd(templateSvo.getExpoMdaTpCd());
                contentsSvo.setDisplayDate(templateSvo.getDisplayDate());

                // item cnt 제한을 한번에 하려면 대개는 union 처리함.. 아직까지는... 
                ItemReq req = new ItemReq(templateSvo, contentsSvo, corner, item, cornerExpoMap);
                // crn_expo_d 설정
                item.setExpo(req.expoMap());
                if (StringUtils.equals(crnItmClsfCd         , "001")) {             // "001" 상품
                	/* KSHOPSR-14768 가로형(소-연동형) 추가 - TV쇼핑 랭킹으로 이동처리 */
                	String crnItmExpoClsfCd = item.getCrnItmExpoClsfCd();
                	if (StringUtils.equals(crnItmExpoClsfCd, "085")) { // 가로형(소-연동형)
                		procItemBestForTVShopping(req);
                	}else {
                		procItemProduct(req);
                	}
                } else if (StringUtils.equals(crnItmClsfCd  , "002")) {             // "002" 기획전
                    procItemSpecialPlan(req);                    
                } else if (StringUtils.equals(crnItmClsfCd  , "006")) {             // "006" 베스트
                    procItemBest(req);                    
                } else if (StringUtils.equals(crnItmClsfCd  , "008")) {             // "008" 테마상품
                    procItemTheme(req);
                } else if (StringUtils.equals(crnItmClsfCd  , "009")) {             // "009" 기획전(유닛형)
                    procItemUnitSpecialPlan(req);
                } else if (StringUtils.equals(crnItmClsfCd  , "010")) {             // "010" TV쇼핑
                    // procItemTVShopping(req);                    
                } else if (StringUtils.equals(crnItmClsfCd  , "011")) {             // "011" 추천
                    procItemRecommend(req);                    
                } else if (StringUtils.equals(crnItmClsfCd  , "012")) {             // "012" 타임딜
                    procItemTimedeal(req);                    
                } else if (StringUtils.equals(crnItmClsfCd  , "013")) {             // "013" 모바일라이브
                    procItemMobileLive(req);
                } else if (StringUtils.equals(crnItmClsfCd  , "014")) {             // "014" 기획PGM
                    procItemPGM(req);
                } else {                                                            // "003" 이미지, "004" 텍스트, "005" HTML, "007" 브랜드, "008" 테마상품(1번아이템, 2번은 상품으로 등록됨)
                	/* KSHOPSR-15093 이미지배너 -  빅배너라운드형 - 세로형 추가 */
                    log.debug("############## crnItmClsfCd : [{}], crnItmExpoClsfCd : [{}], expoExist : [{}]", crnItmClsfCd, item.getCrnItmExpoClsfCd(), req.expoExist("301001"));
                	if (StringUtils.equals(crnItmClsfCd, "003") && StringUtils.equals(item.getCrnItmExpoClsfCd(), "050") && req.expoExist("301001") ) { // "003 이미지" + "050 빅배너라운드형"
                		log.debug("############## expo : [{}]", req.expo("301001"));
                    	item.setPrdExpoInfoVal(req.expo("301001"));
                    }
                	
                    item.setContents(displayDspDbMapper.getDisplayCornerContentList(contentsSvo));
                }
                
                if(item.getProducts() != null) {
                	
                	item.getProducts().stream().forEach(prd ->{
                		/* KSHOPSR-6294 상품명 특수문자 치환 */
                		prd.setPrdNm(StringUtil.unEscapeString(prd.getPrdNm()));
                		prd.setMobPrdNm(StringUtil.unEscapeString(prd.getMobPrdNm()));
                		
                	});
                	
                }

                // url 처리 (공통), TODO 다른 것들도 공통 처리로 단순화
                Map<String, Object> urls = urlMap.get(req.key());
                item.setEcLnkUrlAddr(MapUtils.getString(urls, "ecLnkUrlAddr"));
                item.setEcMvFrameTpCd(MapUtils.getString(urls, "ecMvFrameTpCd"));
                item.setMcLnkUrlAddr(MapUtils.getString(urls, "mcLnkUrlAddr"));
                item.setMcMvFrameTpCd(MapUtils.getString(urls, "mcMvFrameTpCd"));
            }                
        }
        
        return templateRvo;
    }
    
	private DisplayCornerTargetRVO procItemBestForTVShopping(ItemReq req) {
		DisplayTemplateSVO templateSvo = req.template();
		DisplayCornerTargetRVO item = req.item();
		try {
			BestProductSVO bestProductSVO = new BestProductSVO();
			if(bestProductSVO.getCurrentPage() == 0) {
				bestProductSVO.setCurrentPage(1);
			}
			bestProductSVO.setRowsPerList(10);
			bestProductSVO.setRowsPerPage(1);
			bestProductSVO.setCstId(templateSvo.getCstId());
			bestProductSVO.setExpoMmrClsfCd(templateSvo.getExpoMmrClsfCd());
			bestProductSVO.setSessionCstClsfCd(templateSvo.getSessionCstClsfCd());
			bestProductSVO.setClientMediaType(templateSvo.getDeviceDetail());
			bestProductSVO.setExpoMdaTpCd(templateSvo.getExpoMdaTpCd());
			bestProductSVO.setCtgrCdId("01");
			
			PagingVO<ProductSummaryRVO> pagingVo = productService.getBestProductSummaryList(bestProductSVO);
			if (pagingVo != null && pagingVo.getList() != null && pagingVo.getList().size() > 0) {
				List<ProductSummaryRVO> products = pagingVo.getList();
				item.setProducts(products);
			}
		} catch (Exception e) {
			log.warn(e.getMessage(), e);
		}
		return item;
	}
    
}
