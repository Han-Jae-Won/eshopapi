package com.kth.nkshop.emc.dsp.web.service.impl;

import static com.kth.nkshop.emc.common.util.CodeConstants.ANDROID;
import static com.kth.nkshop.emc.common.util.CodeConstants.EC;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_005;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_006;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MMR_CLSF_CD_002;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MMR_CLSF_CD_003;
import static com.kth.nkshop.emc.common.util.CodeConstants.MC;
import static com.kth.nkshop.emc.common.util.CodeConstants.ORD_MDA_CD_MOB;
import static com.kth.nkshop.emc.common.util.CodeConstants.ORD_MDA_CD_WEB;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_61;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_65;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;
import static com.kth.nkshop.emc.dsp.web.config.XRedisConfig.*;
import static com.kth.nkshop.emtc.domain.dsp.product.SaleStatus.YOU_SHALL_NOT_PASS;
import static java.math.BigDecimal.ZERO;
import static java.util.Comparator.comparing;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

import java.math.BigDecimal;
import java.net.URLDecoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.servlet.http.HttpServletRequest;

import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.datacache.web.cst.RecentProductMgmt;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.display.DpPageCnrPrdRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DpPageCrnPrdGrpRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspCrnMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspPgmRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.FooterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDetailBasicRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDetailInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMetaRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductRedirectRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSearchwordDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwPgmRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwProductRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanCtntCtlSVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanCtntWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoRVO;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.lang3.time.StopWatch;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.tvapp.util.WebUtil;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.domain.common.DaisyRecommendationResponse;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderStatusRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.display.DaisyRecommendationCtgrRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DaisyRecommendationRVO;
import com.kth.nkshop.emtc.domain.dsp.display.TimeDealRVO;
import com.kth.nkshop.emtc.domain.dsp.product.BestProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductPriceSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductPromotionSupport;
import com.kth.nkshop.emtc.domain.dsp.product.ProductPromotionSupport.CardDiscountSupport;
import com.kth.nkshop.emtc.domain.dsp.product.ProductQueryType;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.product.RecentProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.SaleStatus;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanContentsSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanDetailWithContentsRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanTopContentsWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayRecommendGnbSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveNotificationRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlBrdStatusRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlSchdInfoListRVO;

import lombok.extern.slf4j.Slf4j;
import net.logstash.logback.encoder.org.apache.commons.lang3.RegExUtils;

@Slf4j
@Component
public class DspData {
    
    @Autowired
    private DspApi dspApi;
    
    @Autowired
    private DspAdm dspAdm;
    
    @Autowired
    private RecentProductMgmt recentProductMgmt;
    
    @Autowired
    private DspData self;
    
    @Value("${img.root.path[0]:}")
    private String imageHost;
    
    @Value("${dsp.crn.tvshopping.schdCnt:3}")
    private int tvShoppingSchdCnt;
    
    @Autowired
    StaticUrlManager staticUrlManager;
    
    private ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
    private SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyyMMddHHmmss");
    
    private Date parseDateTime(String dateTime) {
        Date result = null;
        try {
            result = dateTimeFormat.parse(dateTime);            
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result;
    }
    
    private Long parseDateTimeLong(String dateTime, long defaultValue) {
        Date date = parseDateTime(dateTime);
        return date == null ? defaultValue : date.getTime();
    }
    
    private Long parseDateTimeLong(String dateTime) {
        return parseDateTimeLong(dateTime, 0);
    }
    
    private Date parseDate(String date) {
        Date result = null;
        try {
            result = dateFormat.parse(date);            
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result;
    }
    
    private Long parseDateLong(String dateTime, long defaultValue) {
        Date date = parseDate(dateTime);
        return date == null ? defaultValue : date.getTime();
    }
    
    private Long parseDateLong(String dateTime) {
        return parseDateLong(dateTime, 0);
    }
    
    private String ymd(Long time) {
        return dateFormat.format(new Date(time));
    }
    
    private String today() {
        return ymd(System.currentTimeMillis());
    }
    
    private String yesterday() {
        return ymd(System.currentTimeMillis() - 86400000L);
    }
    
    public <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Map<Object, Boolean> seen = new ConcurrentHashMap<>(); 
        return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null; 
    }
    
    // dateTimeFormat.parse(sch.getBrdClDtm())
    
    
    public List<DisplayCategoryRVO> getAllDisplayCategory(DisplayCategorySVO svo) throws RestException {
        log.debug("# getAllDisplayCategory DisplayCategorySVO={}", svo);
        return dspApi.getAllDisplayCategory();
    }

    public List<DisplayCategoryRVO> getRootCategoryList() throws RestException {
        return dspApi.getRootCategoryList();
    }
    
    public List<DisplayCategoryRVO> getGnbMenuList(DisplayCategorySVO svo) throws RestException {
        log.debug("# getGnbMenuList DisplayCategorySVO={}", svo);
        return dspApi.getGnbMenuList(String.valueOf(svo.getExpoMdaTpCd()));
    }

    public FooterRVO getFooterInfo() throws RestException {
        return dspApi.getFooterInfo();
    }
    
    public DisplayCornerRVO getDisplayCornerContentListWIthoutTemplate(String ctgrCdId, String expoMdaTpCd) {
        DisplayCornerRVO rvo = null;
        try {
            rvo = dspApi.getDisplayCornerContentListWIthoutTemplate(ctgrCdId, expoMdaTpCd);            
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return rvo;
    }
    
    // template 안에서 상품을 찾는다.
    private List<ProductSummaryRVO> findTemplateProduct(DisplayTemplateRVO rvo, String ... cnrItemClsfCd) {
        List<ProductSummaryRVO> result = new ArrayList<>();
        if (rvo == null || rvo.getDisplayCornerList() == null) {
            return result;
        }
        rvo.getDisplayCornerList().stream()
            .flatMap(cnr -> Optional.ofNullable(cnr.getDisplayCornerTargetList()).map(Collection::stream).orElseGet(Stream::empty))
            .filter(target -> StringUtils.isAllBlank(cnrItemClsfCd) || StringUtils.equalsAny(target.getCrnItmClsfCd(), cnrItemClsfCd))
            .forEach(target -> {
                // 1. DisplayTemplateRVO.displayCornerList[].displayCornerTargetList[].product[]
                result.addAll(Optional
                        .ofNullable(target.getProducts())
                        .orElseGet(ArrayList<ProductSummaryRVO>::new));
                // 2. DisplayTemplateRVO.displayCornerList[].displayCornerTargetList[].specialPlans[].productList[]
                result.addAll(Optional.ofNullable(target.getSpecialPlans()).map(Collection::stream).orElseGet(Stream::empty)
                        .flatMap(prd -> Optional.ofNullable(prd.getProductList()).map(Collection::stream).orElseGet(Stream::empty))
                        .collect(toList()));
                // 3. DisplayTemplateRVO.displayCornerList[].displayCornerTargetList[].liveBroadcastCurrent.productList[]
                result.addAll(Optional
                        .ofNullable(target.getLiveBroadcastCurrent())
                        .map(bc -> bc.getProductList())
                        .orElseGet(ArrayList<ProductSummaryRVO>::new));
                // 4. DisplayTemplateRVO.displayCornerList[].displayCornerTargetList[].liveBroadcastNext.productList[]
                result.addAll(Optional
                        .ofNullable(target.getLiveBroadcastNext())
                        .map(bc -> bc.getProductList())
                        .orElseGet(ArrayList<ProductSummaryRVO>::new));
                // 5. DisplayTemplateRVO.displayCornerList[].displayCornerTargetList[].timeDeal.productList[]
                result.addAll(Optional
                        .ofNullable(target.getTimeDeal())
                        .map(td -> td.getProductList())
                        .orElseGet(ArrayList<ProductSummaryRVO>::new));
        });
        return result;
    }
    
    private HttpServletRequest req() {
        if (RequestContextHolder.getRequestAttributes() == null) {
            return null;
        }
        return CommonUtil.getHttpServletRequest();
    }
    
    private String pid() {
        return StringUtils.defaultString(CommonUtil.getPCID(req()));
    }
    
    private String urlDecode(String val) {
        try {
            val = val == null ? null : URLDecoder.decode(val, "UTF-8");    
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return val;
    }
    
    private String cookie(String name) {
        return urlDecode(CommonUtil.getCookie(req(), name));
    }
    
    public String cstId() {
        return SessionUtil.getCstId();
    }
    
    public String cstAgrde() {
        String cstAgrde = SessionUtil.getAgrde();
        // 0,1,2,3,4 -> 0,10,20,30,40 ...
        if (StringUtils.isNumeric(cstAgrde) && !StringUtils.equals(cstAgrde, "0")) {
            cstAgrde = cstAgrde + "0";
        }
        return cstAgrde;
    }
    
    public String cstGnrTpCd() {
        return SessionUtil.getGnrTpCd();
    }
    
    private String daisyAge() {
        return isLogin() ? cstAgrde() : "ALL";        
    }
    
    private String daisyGender() {
        return isLogin() ? cstGnrTpCd() : "ALL";
    }
    
    public boolean isMale() {
        return StringUtils.equals(cstGnrTpCd(), "1");
    }
    
    public boolean isFemale() {
        return StringUtils.equals(cstGnrTpCd(), "2");
    }
    
    public String genderPrefix() {
        return isMale() ? "mle" : "fmle";    // 디폴트 여성
    }
    
    public boolean isLogin() {
        return StringUtils.isNotBlank(SessionUtil.getCstId());
    }
    
    public boolean isEm() {
        String emYn         = SessionUtil.getEmYn();
        String cstClsfCd    = SessionUtil.getCstClsfCd() ;
        return isLogin() && (StringUtils.equals(emYn, YN_Y) || StringUtils.equals(cstClsfCd, EXPO_MMR_CLSF_CD_002));
    }
    
    public boolean is15() {
        return isLogin() && StringUtils.equals(SessionUtil.getCstClsfCd(), EXPO_MMR_CLSF_CD_003);
    }
    
    private String sessionCstClsfCd() {
        return SessionUtil.getCstClsfCd();
    }
    
    private String cstClsfCd() {
        return StringUtils.defaultIfBlank(sessionCstClsfCd(), "001");
    }
    
    public String expoMdaTpCd(String expoMdaTpCd) {
        return StringUtils.equals(device(), "APP")
                ? EXPO_MDA_TP_CD_006
                : expoMdaTpCd;
    }
    
    public String expoMmrClsfCd() {
        return isLogin()
                ? (isEm() && is15()) ? "099" : SessionUtil.getCstClsfCd()
                : "001";
    }
 
    private String clientMediaType() {
        return StringUtils.equals(deviceDetail(), EC) ? EC : MC;
    }
    
    public String device() {
        return DeviceUtil.getDevice(req());
    }
    
    public String deviceDetail() {
        return DeviceUtil.getDeviceDetail(req());
    }

    public String ordMdaTpCd() {
        return StringUtils.equals(deviceDetail(), EC) ? ORD_MDA_CD_WEB  : ORD_MDA_CD_MOB;
    }
    
    public String slMdaTpCd() {
        return StringUtils.equals(deviceDetail(), EC) ? SL_MDA_TP_CD_61 : SL_MDA_TP_CD_65;
    }
    
    public String withCode() {
        return SessionUtil.getWithCode();        
    }

    private String daisyClientType() {
        String device = device();
        return StringUtils.equals(device, "APP") ?  "MA" : StringUtils.equals(device, "MC") ? "MW" : "EC";
    }
    
    public String remoteAddr() {
        return DeviceUtil.getClntIp(req());
    }
   
    @SuppressWarnings("unchecked")
    private void updateTimeDealCornerTarget(List<DisplayCornerTargetRVO> targetList) {
        if (CollectionUtils.isEmpty(targetList)) {
            return;
        }
        StopWatch sw            = StopWatch.createStarted();
        // 각종 파라미터
        String cstId            = SessionUtil.getCstId();
        String sessionCstClsfCd = SessionUtil.getCstClsfCd();
        HttpServletRequest req  = CommonUtil.getHttpServletRequest();
        String deviceType       = DeviceUtil.getDeviceDetail(req); // EC, MC, IOS, ANDROID
        String deviceTypeField  = StringUtils.equals(deviceType, ANDROID) ? "andrd" : StringUtils.lowerCase(deviceType);
        String clientMediaType  = StringUtils.equals(deviceType, EC) ? EC : MC;
        String ordMdaTpCd       = StringUtils.equals(deviceType, EC) ? ORD_MDA_CD_WEB  : ORD_MDA_CD_MOB;
        String slMdaTpCd        = StringUtils.equals(deviceType, EC) ? SL_MDA_TP_CD_61 : CodeConstants.SL_MDA_TP_CD_65;
        // 타임딜 스트림
        targetList.stream()
            .filter(t -> t.getTimeDeal() != null && ObjectUtils.allNotNull(t.getTimeDeal().getTmdlNo(), t.getTimeDeal().getProductList()))
            .peek(t -> t.setProducts(t.getTimeDeal().getProductList())) // productList 세팅
            .map(t -> t.getTimeDeal())
            .forEach(tmdl -> {
                String tmdlNo = tmdl.getTmdlNo();
                // 타임딜 상품아이디 추출
                List<String> prdIds = tmdl.getProductList().stream()
                        .map(prd -> StringUtils.defaultIfBlank(prd.getPrdId(), prd.getDpPrdId()))
                        .collect(Collectors.toList());
                Map<String, BigDecimal> stockQtyMap = ordPssQtyToStockQtyMap(prdIds);
                // 상품 가격 조회 (cache)
                Map<String, Map<String, Object>> priceMap = dspApi.timeDealProductPriceMap(tmdlNo, prdIds, sessionCstClsfCd, deviceType, clientMediaType, ordMdaTpCd, slMdaTpCd);
                // 상품 가격 없으면 무시, 비동기 cachePut 처리하고 그냥 리턴
                if (MapUtils.isEmpty(priceMap)) {
                    dspAdm.timeDealProductPriceMapCachePutAsync(tmdlNo, prdIds, cstId, sessionCstClsfCd, deviceType, clientMediaType, ordMdaTpCd, slMdaTpCd);
                }
                tmdl.getProductList().stream().forEach(prd -> {
                    String prdId = StringUtils.defaultIfBlank(prd.getPrdId(), prd.getDpPrdId());
                    // 상품 가격 캐시 있는 경우 가격 적용
                    if (MapUtils.isNotEmpty(priceMap)) {
                        Map<String, Object> price   = MapUtils.getMap(priceMap, prdId);
                        Number originalPrice        = MapUtils.getNumber(price, "originalPrice" , -1);
                        Number lowestPrice          = MapUtils.getNumber(price, "lowestPrice"   , -1);
                        Number discountRate         = MapUtils.getNumber(price, "discountRate"  , -1);
                        if (lowestPrice.intValue() >= 0 && originalPrice.intValue() >= 0 && discountRate.intValue() >= 0) {
                            Map<String, Object> psm = objectMapper.convertValue(prd.getPriceSummary(), new TypeReference<Map<String, Object>>(){});
                            psm.put(deviceTypeField + "SlPc"    , originalPrice);
                            psm.put(deviceTypeField + "LsDsnPc" , lowestPrice);
                            psm.put(deviceTypeField + "DsnRt"   , discountRate);
                            prd.setPriceSummary(objectMapper.convertValue(psm, ProductPriceSummaryRVO.class));                                
                        }                        
                    }
                    // 상품 재고 캐시 있는 경우 재고 적용
                    if (MapUtils.isNotEmpty(stockQtyMap)) {
                        prd.setStockQty(stockQtyMap.get(prdId));
                    }
                    // 뱃지 적용
                    DisplayCommonPresentation.dpBadgeCheck(prd, 3);
                });
            });
        
        // 페이북인경우 팩상품, E쿠폰상품, 상담상품, 성인상품 제외 처리 
		String allianceCode = CommonUtil.getCookie(req, SessionUtil.ALLIANCECODE);
    	if (StringUtils.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
    		if(targetList != null) {
    			for (DisplayCornerTargetRVO target : targetList) {
    				TimeDealRVO timeDealRvo = target.getTimeDeal();
    				if(timeDealRvo.getProductList() != null) {
    					List<ProductSummaryRVO> tempList = new ArrayList<ProductSummaryRVO>();
    					for(ProductSummaryRVO product : timeDealRvo.getProductList()) {
    						if (CodeConstants.YN_N.equals(product.getAdltPrdYn())
    								&& "00".equals(product.getPrdClsfCd()) 
    								&& CodeConstants.YN_Y.equals(product.getPayboocPrdShowYn())
    						) {
    							tempList.add(product);
    						}
    					}
    		
    					timeDealRvo.setProductList(tempList);
    					target.setTimeDeal(timeDealRvo);
    				}
    			}
			}
    	}
    	
        log.debug("# updateTimeDealProductPrice = {}ms", sw.getTime());
    }
    
    private void updateProductCornerTarget(List<DisplayCornerTargetRVO> targetList) {
        if (CollectionUtils.isNotEmpty(targetList)) {
            // 022 : 세로형(소-연관상품) badge 4
            targetList.stream().filter(t -> StringUtils.equals(t.getCrnItmExpoClsfCd(), "022"))
                .forEach(t -> DisplayCommonPresentation.dpBadgeCheck(t.getProducts(), 4));
        }
    }

    private void updateUnitSpecialPlanCornerTarget(String expoMdaTpCd, List<DisplayCornerTargetRVO> targetList) {
        if (CollectionUtils.isEmpty(targetList)) {
            return;
        }
        String age      = isLogin() ? cstAgrde()   : "ALL";
        String gender   = isLogin() ? cstGnrTpCd() : "ALL";
        targetList.stream().filter(t -> CollectionUtils.isNotEmpty(t.getContentIds())).forEach(t -> {
            List<String> spdpIds = t.getContentIds();
            spdpIds.stream().forEach(spdpId -> {
                SpecialplanContentsSVO spSvo = new SpecialplanContentsSVO();
                spSvo.setSpdpId(spdpId);
                spSvo.setExpoMdaTpCd(expoMdaTpCd(expoMdaTpCd));
                spSvo.setClientMediaType(clientMediaType());
                spSvo.setExpoMmrClsfCd(expoMmrClsfCd());
                spSvo.setSessionCstClsfCd(cstClsfCd());
                spSvo.setCstId(cstId());
                List<SpecialplanDetailWithContentsRVO> spdpList = getSpecialplanContents(spSvo);
                if (CollectionUtils.isEmpty(spdpList)) {
                    return;
                }
                // 화면 작업을 위해 추천 카테고리 형태로 맞춘다.
                int[] ctgrRank = {0};
                List<DaisyRecommendationRVO> goods = new ArrayList<>();
                List<DaisyRecommendationCtgrRVO> ctgrList = spdpList.stream().map(spdp -> {
                    DaisyRecommendationCtgrRVO ctgr     = new DaisyRecommendationCtgrRVO();
                    List<ProductSummaryRVO> products    = Optional.of(spdp.getProductList()).orElseGet(ArrayList::new);
                    // 카테고리
                    ctgr.setCtgrCdId(spdp.getSpdpDtlNo());
                    ctgr.setCtgrNm(spdp.getSpdpDtlNm());
                    ctgr.setCtgrNcnmNm(spdp.getSpdpDtlNm());
                    ctgr.setRank(String.valueOf(++ctgrRank[0]));
                    // 카테고리 아이콘 - 여성 기준
                    ctgr.setIconImgId(spdp.getFmleIconImgId());
                    ctgr.setIconImgPtNm(spdp.getFmleIconImgPtNm());
                    ctgr.setIconImgFlNm(spdp.getFmleIconImgFlNm());
                    // 상품
                    int[] prdRank = {0};
                    List<DaisyRecommendationRVO> ctgrGoods = products.stream()
                            .map(p -> {
                                DaisyRecommendationRVO rvo = new DaisyRecommendationRVO();
                                rvo.setCtgrCdId(ctgr.getCtgrCdId());
                                rvo.setGoodsCode(p.getDpPrdId());
                                rvo.setRank(String.valueOf(++prdRank[0]));
                                rvo.setNo(prdRank[0]);
                                rvo.setProductSummaryInfo(p);
                                // badge 2 처리
                                DisplayCommonPresentation.dpBadgeCheck(p, 2);
                                return rvo;
                            })
                            .collect(toList());
                    goods.addAll(ctgrGoods);
                    ctgr.setPrdCnt(ctgrGoods.size());
                    return ctgr;
                })
                .collect(toList());
                t.setRecommendCtgrList(ctgrList);
                t.setRecommendGoodsList(goods);
                t.setCstGnrTpCd(gender);
                t.setCstAgrde(age);
            });
        });
    }

    private void updateTvShoppingCornerTarget(List<DisplayCornerTargetRVO> targetList) {
        if (CollectionUtils.isEmpty(targetList)) {
            return;
        }
        Map<String, List<DisplayCornerTargetRVO>> targetMap = targetList.stream().collect(groupingBy(DisplayCornerTargetRVO::getCrnItmExpoClsfCd));
        updateTvShoppingCornerTargetForDefault(         targetMap.get("011"));    // 011 방송중(홈) - 기존호환, 확인필요
        updateTvShoppingCornerTargetForDefault(         targetMap.get("055"));    // 055 방송중(홈)
        updateTvShoppingCornerTargetForCurrent(         targetMap.get("056"));    // 056 방송중(TV쇼핑)
        updateTvShoppingCornerTargetForCurrentTvPlus(   targetMap.get("057"));    // 057 방송중(TV플러스)
        updateTvShoppingCornerTargetForNotiTopN(        targetMap.get("058"));    // 058 방송알림TOP(TV쇼핑)
        updateTvShoppingCornerTargetForPrev(            targetMap.get("059"));    // 059 이전방송(TV쇼핑)
        updateTvShoppingCornerTargetForNext(            targetMap.get("060"));    // 060 미리구매혜택(TV쇼핑)
    }
    
    private void updateTvShoppingCornerTargetForDefault(List<DisplayCornerTargetRVO> targetList, String type, Integer[] range, int filter, int defaultDpCnt, int forceDpCnt) {
        if (CollectionUtils.isEmpty(targetList)) {
            return;
        }
        targetList.stream().forEach(t -> {
            int dpCnt = forceDpCnt > -1
                    ? forceDpCnt
                    : t.getItmDpCunt() > 0 ? (int)t.getItmDpCunt() : defaultDpCnt;
            Map<Integer, List<TvshoppingScheduleWithProductRVO>> schListMap = getPrevNextTvShoppingScheduleMap(type, range, filter, dpCnt);
            t.setLiveBroadcastListPrev(ObjectUtils.defaultIfNull(schListMap.get(-1), new ArrayList<>()));
            t.setLiveBroadcastListCurrent(ObjectUtils.defaultIfNull(schListMap.get(0), new ArrayList<>()));
            t.setLiveBroadcastListNext(ObjectUtils.defaultIfNull(schListMap.get(1), new ArrayList<>()));                    
        });
    }
    
    private void reverseBroadcastListPrev(List<DisplayCornerTargetRVO> targetList) {
        if (CollectionUtils.isEmpty(targetList)) {
            return;
        }
        targetList.stream()
            .filter(t -> Objects.nonNull(t.getLiveBroadcastListPrev()))
            .forEach(t -> Collections.reverse(t.getLiveBroadcastListPrev()));
    }
    
    private void trimBroadcastListNext(List<DisplayCornerTargetRVO> targetList, int multiple) {
        if (CollectionUtils.isEmpty(targetList) || multiple <= 0) {
            return;
        }
        targetList.stream()
            .filter(t -> Objects.nonNull(t.getLiveBroadcastListNext())) 
            .filter(t -> CollectionUtils.size(t.getLiveBroadcastListNext()) >= multiple)
            .forEach(t -> {
                List<TvshoppingScheduleWithProductRVO> list = t.getLiveBroadcastListNext();
                t.setLiveBroadcastListNext(list.subList(0, list.size() - list.size() % multiple));
            });
    }
    
    private void updateTvShoppingCornerTargetForDefault(List<DisplayCornerTargetRVO> targetList, String type, Integer[] range, int filter, int defaultDpCnt) {
        updateTvShoppingCornerTargetForDefault(targetList, type, range, filter, defaultDpCnt,  -1);
    }

    // 055 방송중(홈)
    private void updateTvShoppingCornerTargetForDefault(List<DisplayCornerTargetRVO> targetList) {
        updateTvShoppingCornerTargetForDefault(targetList, "1", new Integer[] {-1, 0, 1}, 0, tvShoppingSchdCnt, tvShoppingSchdCnt);
    }
    
    // 056 방송중(TV쇼핑)
    private void updateTvShoppingCornerTargetForCurrent(List<DisplayCornerTargetRVO> targetList) {
        updateTvShoppingCornerTargetForDefault(targetList, "1", new Integer[] {0, 1}, 0, 1);
    }
    
    // 057 방송중(TV플러스)
    private void updateTvShoppingCornerTargetForCurrentTvPlus(List<DisplayCornerTargetRVO> targetList) {
        updateTvShoppingCornerTargetForDefault(targetList, "2", new Integer[] {0, 1}, 0, 1);
    }
    
    // 058 방송알림TOP(TV쇼핑)
    private void updateTvShoppingCornerTargetForNotiTopN(List<DisplayCornerTargetRVO> targetList) {
        if (CollectionUtils.isEmpty(targetList)) {
            return;
        }
        try {
            // 실 데이터
            List<ProductSummaryRVO> products = self.getNtfcBestProducts(yesterday(), expoMmrClsfCd());
            // 테스트 데이터
            // products = Optional.ofNullable(getBestProductSummaryList("70000003", EXPO_MDA_TP_CD_005, 1, 10, 10)).map(p -> p.getList()).orElse(null);
            if (CollectionUtils.isNotEmpty(products)) {
                targetList.stream().forEach(t -> t.setProducts(products));
            }
            
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
    }
    
    // 059 이전방송(TV쇼핑)
    private void updateTvShoppingCornerTargetForPrev(List<DisplayCornerTargetRVO> targetList) {
        updateTvShoppingCornerTargetForDefault(targetList, "1", new Integer[] {-1, 0}, -1, 6);
        reverseBroadcastListPrev(targetList);
    }
    
    // 060 미리구매혜택(TV쇼핑)
    private void updateTvShoppingCornerTargetForNext(List<DisplayCornerTargetRVO> targetList) {
        updateTvShoppingCornerTargetForDefault(targetList, "1", new Integer[] {0, 1}, 1, 9);
        trimBroadcastListNext(targetList, 3);   // 화면에서 3의 배수가 아니면 정렬 오류가 생기는 문제가 있어 3의 배수로 자른다. (화면 문제 해결후 제거 필요)
    }
    
    private void updateRecommendCornerTarget(DisplayTemplateSVO svo, List<DisplayCornerTargetRVO> targetList) {
        if (CollectionUtils.isEmpty(targetList)) {
            return;
        }
        Map<String, List<DisplayCornerTargetRVO>> targetMap = targetList.stream()
                .filter(t -> Objects.nonNull(t.getPrdExpoInfoVal()))
                .collect(groupingBy(t -> t.getPrdExpoInfoVal()));
        updateRecommendCornerTargetForPersonal(svo  , targetMap.get("001")  , "001");   // 001 - 일반형 개인화 추천
        updateRecommendCornerTargetForGoods(svo     , targetMap.get("002")  , "002");   // 002 - 일반형 사용 기반 추천
        updateRecommendCornerTargetForProfile(svo   , targetMap.get("003")  , "003");   // 003 - 일반형 프로필 기반 추천
        updateRecommendCornerTargetForKeyword(svo   , targetMap.get("004")  , "004");   // 004 - 일반형 키워드 추천
        updateRecommendCornerTargetForCategory(svo  , targetMap.get("011"));            // 011 - 유닛형 카테고리 추천
        updateRecommendCornerTargetForBest(svo      , targetMap.get("012"));            // 012 - 유닛형 베스트 추천
        updateRecommendCornerTargetForTVBest(svo    , targetMap.get("013"));            // 013 - 유닛형 베스트 추천 (TV쇼핑)
    }
    
    
    // prdExpoInfoVal, command, loginReq, orderReq, types, zone, cnt
    private Object[][] drMetaArr = {
            {"001", "D_PICKS_PERSONAL"  , true  , true  , Arrays.asList("2", "1")   , "01"  , 11},
            {"002", "D_PICKS_GOODS"     , false , false , Arrays.asList("1")        , "02"  , 11},
            {"003", "D_PICKS_PROFILE"   , true  , true  , Arrays.asList("2")        , "03"  , 11},
            {"004", "D_PICKS_GOODS_SRCH", false , false , Arrays.asList("1")        , "10"  , 11}
    };
    
    private Map<String, Map<String, Object>> drMeta = Stream.of(drMetaArr).collect(toMap(
            arr -> (String)arr[0],
            arr -> ImmutableMap.<String, Object>builder()
                    .put("command"      , arr[1])
                    .put("loginReq"     , arr[2])
                    .put("orderReq"     , arr[3])
                    .put("types"        , arr[4])
                    .put("zone"         , arr[5])
                    .put("cnt"          , arr[6])
                    .build()
            ));
    
    private Map<String, Object> drMeta(String prdExpoInfoVal) {
        return drMeta.get(prdExpoInfoVal);
    }
    
    private boolean drMetaExist(String prdExpoInfoVal) {
        return drMeta.containsKey(prdExpoInfoVal);
    }
    
    private String drMetaVal(String prdExpoInfoVal, String key) {
        return MapUtils.getString(drMeta(prdExpoInfoVal), key);
    }
    
    private int drMetaIntVal(String prdExpoInfoVal, String key, int defaultValue) {
        return MapUtils.getIntValue(drMeta(prdExpoInfoVal), key, defaultValue);
    }
    
    private boolean drMetaBooleanVal(String prdExpoInfoVal, String key, boolean defaultValue) {
        return MapUtils.getBooleanValue(drMeta(prdExpoInfoVal), key, defaultValue);
    }
    
    @SuppressWarnings("unchecked")
    private List<String> drMetaAsList(String prdExpoInfoVal, String key) {
        return (List<String>)MapUtils.getObject(drMeta(prdExpoInfoVal), key);
    }
    
    private Map<String, Object> daisyParams(String prdExpoInfoVal) {
        Map<String, Object> params = null;
        if (StringUtils.equals(prdExpoInfoVal, "001")) {
            params = ImmutableMap.<String, Object>builder()
                    .put("uid", SessionUtil.getCstId())
                    .build();
        } else if (StringUtils.equals(prdExpoInfoVal, "002")) {
            String recentPrdId = getRecentPrdId();
            String[] wishAndBasket = getWishAndBasketPrdId();
            // 최근조회|장바구니|찜하기|빈값
            params = ImmutableMap.<String, Object>builder()
                    .put("goods", StringUtils.join(new String[] {
                            StringUtils.defaultString(recentPrdId)      ,   // 최근조회
                            StringUtils.defaultString(wishAndBasket[1]) ,   // 장바구니
                            StringUtils.defaultString(wishAndBasket[0]) ,   // 찜하기
                            ""                                          ,   // 빈값
                            }, '|'))
                    .build();
        } else if (StringUtils.equals(prdExpoInfoVal, "003")) {
            params = ImmutableMap.<String, Object>builder()
                        .put("uid"      , cstId())
                        .put("gender"   , daisyGender())
                        .put("age"      , daisyAge())
                        .build();
        } else if (StringUtils.equals(prdExpoInfoVal, "004")) {
            String keyword = cookie("recentKeyword");
            if (keyword != null) {
                params = ImmutableMap.<String, Object>builder()
                        .put("word", keyword)
                        .build();
            }
        }
        return params;
    }
    
    private List<ProductSummaryRVO> getRecommendProduct(List<String> prdIds, int cnt) {
        if (CollectionUtils.isEmpty(prdIds)) {
            return new ArrayList<>();
        }
        List<ProductSummaryRVO> products = null;
        try {
            final Map<String, ProductSummaryRVO> prodInfoMap = dspApi.getProductSummaryInfoList(expoMmrClsfCd(), prdIds).stream()
                    .map(prod -> DisplayCommonPresentation.dpBadgeCheck(prod, 2))
                    .collect(toMap(ProductSummaryRVO::getDpPrdId, identity()));
            products = prdIds.stream()
                    .map(prdId -> prodInfoMap.get(prdId))
                    .filter(Objects::nonNull)
                    .limit(cnt)
                    .collect(toList());            
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return Optional.ofNullable(products).orElseGet(ArrayList::new);
    }
    
    /**
     * 상품 목록을 페이징 처리하여 반환 
     * */
    private List<ProductSummaryRVO> getRecommendPagingProduct(List<String> prdIds, int offset, int cnt) {
        if (CollectionUtils.isEmpty(prdIds)) {
            return new ArrayList<>();
        }
        List<ProductSummaryRVO> products = null;
        try {
            final Map<String, ProductSummaryRVO> prodInfoMap = dspApi.getProductSummaryInfoList(expoMmrClsfCd(), prdIds).stream()
                    .map(prod -> DisplayCommonPresentation.dpBadgeCheck(prod, 2))
                    .collect(toMap(ProductSummaryRVO::getDpPrdId, identity()));
            products = prdIds.stream()
                    .map(prdId -> prodInfoMap.get(prdId))
                    .filter(Objects::nonNull)
                    .skip(offset)
                    .limit(cnt)
                    .collect(toList());            
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return Optional.ofNullable(products).orElseGet(ArrayList::new);
    }
    
    @SuppressWarnings("unchecked")
    private List<ProductSummaryRVO> getDaisyRecommendProduct(String prdExpoInfoVal, Integer orderCnt) {
        
        boolean loginReq    = drMetaBooleanVal(prdExpoInfoVal, "loginReq", false);
        if (loginReq && !isLogin()) {
            return null;
        }
        
        String command      = drMetaVal(prdExpoInfoVal          , "command");
        String zone         = drMetaVal(prdExpoInfoVal          , "zone");
        int cnt             = drMetaIntVal(prdExpoInfoVal       , "cnt", 11);

        boolean orderReq    = drMetaBooleanVal(prdExpoInfoVal   , "orderReq", false);
        // orderCnt            = ObjectUtils.defaultIfNull(orderCnt, checkOrderCount());
        // List<String> types  = (orderReq && orderCnt > 0) ? drMetaAsList(prdExpoInfoVal, "types") : Arrays.asList("1");

        // KSHOPSR-7818 :: 검색 기준을 조회기준으로 고정
        // 구매기준(2) 로 조회시 데이터가 없는 경우 발생하여 조회기준(1) 로 고정
        // orderCnt            = ObjectUtils.defaultIfNull(orderCnt, checkOrderCount());
        // List<String> types  = (orderReq && orderCnt > 0) ? drMetaAsList(prdExpoInfoVal, "types") : Arrays.asList("1") /* 1:조회기준 */;
        List<String> types = Arrays.asList("1");

        final Map<String, Object> addParams = daisyParams(prdExpoInfoVal);
        if (addParams == null) {
            return null;
        }
        List<String> prdIds = types.stream()
                .map(type -> {
                    List<Map<String, Object>> goods = null;
                    try {
                        Map<String, Object> result = dspApi.pickGoodsList(command, type, pid(), zone, daisyClientType(), addParams);
                        goods = (List<Map<String, Object>>) MapUtils.getObject(result, "goods");
                    } catch (Exception e) {
                        log.warn(e.getMessage(), e);
                    }
                    return goods;
                })
                .filter(CollectionUtils::isNotEmpty)
                .findFirst().map(Collection::stream).orElseGet(Stream::empty)
                .map(m -> MapUtils.getString(m, "goods_code"))
                .limit(cnt + 3)
                .collect(toList());
        return getRecommendProduct(prdIds, cnt);     
    }
    
    /**
     * 페이징 처리된 daisy 상품 코드 데이터 조회
     * */
    @SuppressWarnings("unchecked")
    private List<ProductSummaryRVO> getDaisyRecommendPagingProduct(String prdExpoInfoVal, Integer orderCnt, long offset, long limit) {
    	
    	boolean loginReq    = drMetaBooleanVal(prdExpoInfoVal, "loginReq", false);
    	if (loginReq && !isLogin()) {
    		return null;
    	}
    	
    	String command      = drMetaVal(prdExpoInfoVal          , "command");
    	String zone         = drMetaVal(prdExpoInfoVal          , "zone");
        int cnt             = drMetaIntVal(prdExpoInfoVal       , "cnt", 11);

    	boolean orderReq    = drMetaBooleanVal(prdExpoInfoVal   , "orderReq", false);
    	orderCnt            = ObjectUtils.defaultIfNull(orderCnt, checkOrderCount());
    	List<String> types  = (orderReq && orderCnt > 0) ? drMetaAsList(prdExpoInfoVal, "types") : Arrays.asList("1");
    	
    	final Map<String, Object> addParams = daisyParams(prdExpoInfoVal);
    	if (addParams == null) {
    		return null;
    	}
    	List<String> prdIds = types.stream()
    			.map(type -> {
    				List<Map<String, Object>> goods = null;
    				try {
    					Map<String, Object> result = dspApi.pickGoodsList(command, type, pid(), zone, daisyClientType(), addParams);
    					goods = (List<Map<String, Object>>) MapUtils.getObject(result, "goods");
    				} catch (Exception e) {
    					log.warn(e.getMessage(), e);
    				}
    				return goods;
    			})
    			.filter(CollectionUtils::isNotEmpty)
    			.findFirst().map(Collection::stream).orElseGet(Stream::empty)
    			.map(m -> MapUtils.getString(m, "goods_code"))
                .limit(cnt + 3)
    			.collect(toList());
        return getRecommendPagingProduct(prdIds, (int)offset, (int)limit);
    }
    
    // 일반형 개인화 추천 - 001
    private void updateRecommendCornerTargetForPersonal(DisplayTemplateSVO svo, List<DisplayCornerTargetRVO> targetList, String prdExpoInfoVal) {
        if (CollectionUtils.isEmpty(targetList)) {
            return;
        }
        final List<ProductSummaryRVO> products = getDaisyRecommendProduct(prdExpoInfoVal, svo.getOrderCnt());
        targetList.stream().forEach(t -> {
            t.setPrdExpoInfoVal01(true);
            t.setProducts(products);
        });
    }
    
    // 일반형 사용 기반 추천 002
    private void updateRecommendCornerTargetForGoods(DisplayTemplateSVO svo, List<DisplayCornerTargetRVO> targetList, String prdExpoInfoVal) {
        if (CollectionUtils.isEmpty(targetList)) {
            return;
        }
        final List<ProductSummaryRVO> products = getDaisyRecommendProduct(prdExpoInfoVal, svo.getOrderCnt());
        targetList.stream().forEach(t -> {
            t.setPrdExpoInfoVal02(true);
            t.setProducts(products);
        });
    }
    
    // 일반형 프로필 기반 추천 003
    private void updateRecommendCornerTargetForProfile(DisplayTemplateSVO svo, List<DisplayCornerTargetRVO> targetList, String prdExpoInfoVal) {
        if (CollectionUtils.isEmpty(targetList)) {
            return;
        }
        final List<ProductSummaryRVO> products = getDaisyRecommendProduct(prdExpoInfoVal, svo.getOrderCnt());
        targetList.stream().forEach(t -> {
            // 하위 호환 (정리 후 삭제 필요)
            t.setPrdExpoInfoVal03(true);
            t.setProducts(products);
            t.setCstGnrTpCd(daisyGender());
            t.setCstAgrde(daisyAge());
        });
    }
    
    // 일반형 키워드 추천 - 004
    private void updateRecommendCornerTargetForKeyword(DisplayTemplateSVO svo, List<DisplayCornerTargetRVO> targetList, String prdExpoInfoVal) {
        if (CollectionUtils.isEmpty(targetList)) {
            return;
        }
        // 키워드 확인, 없으면 리턴
        final String keyword = cookie("recentKeyword") == null ? svo.getKeyword() : cookie("recentKeyword");
        log.info("#####keyword={}", keyword);
        if (StringUtils.isBlank(keyword)) {
            return;
        }
        final List<ProductSummaryRVO> products = getDaisyRecommendProduct(prdExpoInfoVal, svo.getOrderCnt());
        targetList.stream().forEach(t -> {
            t.setProducts(products);
            t.setKeyword(keyword);
        });
    }
    
    // 유닛형 카테고리 추천 - 011
    private void updateRecommendCornerTargetForCategory(DisplayTemplateSVO svo, List<DisplayCornerTargetRVO> targetList) {
        if (CollectionUtils.isEmpty(targetList)) {
            return;
        }
        targetList.stream().forEach(t -> {
            try {
                DaisyRecommendationResponse rsp = self.getRecommendCtgrGoodsList(expoMmrClsfCd(), daisyAge(), daisyGender(), t.getItmDpCunt());
                t.setRecommendCtgrList(rsp.getCtgrList());
                t.setRecommendGoodsList(rsp.getGoods());
                t.setCstGnrTpCd(daisyGender());
                t.setCstAgrde(daisyAge());
            } catch (Exception e) {
                log.warn(e.getMessage(), e);
            }
        });
    }
    
    private Map<String, String> priceCtgrNms = ImmutableMap.<String, String>builder()
            .put("001", "1만원 미만")
            .put("002", "1-2만원대")
            .put("003", "3-4만원대")
            .put("004", "5만원 이상")
            .build();    
    
    // 유닛형 베스트 추천 - 012
    private void updateRecommendCornerTargetForBest(DisplayTemplateSVO svo, List<DisplayCornerTargetRVO> targetList) {
        if (CollectionUtils.isEmpty(targetList)) {
            return;
        }
        targetList.stream().filter(t -> CollectionUtils.isNotEmpty(t.getProducts())).forEach(t -> {
            Map<String, List<ProductSummaryRVO>> prodPriceGroup = t.getProducts().stream().collect(Collectors.groupingBy(p -> p.getPriceGroup(), TreeMap::new, toList()));
            int[] ctgrRank = {0};
            List<DaisyRecommendationRVO> goods = new ArrayList<>();
            List<DaisyRecommendationCtgrRVO> ctgrList = prodPriceGroup.entrySet().stream().map(entry -> {
                List<ProductSummaryRVO> products = Optional.of(entry.getValue()).orElseGet(ArrayList::new);
                DaisyRecommendationCtgrRVO ctgr = new DaisyRecommendationCtgrRVO();
                // 카테고리
                ctgr.setCtgrCdId(entry.getKey());
                ctgr.setCtgrNm(priceCtgrNms.get(entry.getKey()));
                ctgr.setCtgrNcnmNm(entry.getKey());
                ctgr.setRank(String.valueOf(++ctgrRank[0]));
                // 상품
                int[] prdRank = {0};
                List<DaisyRecommendationRVO> ctgrGoods = products.stream()
                        .map(p -> {
                            DaisyRecommendationRVO rvo = new DaisyRecommendationRVO();
                            rvo.setCtgrCdId(ctgr.getCtgrCdId());
                            rvo.setGoodsCode(p.getDpPrdId());
                            rvo.setRank(String.valueOf(++prdRank[0]));
                            rvo.setNo(prdRank[0]);
                            rvo.setProductSummaryInfo(p);
                            DisplayCommonPresentation.dpBadgeCheck(p, 2);
                            return rvo;
                        })
                        .limit(t.getItmDpCunt())    // cms 설정만큼 제한
                        .collect(toList());
                goods.addAll(ctgrGoods);
                ctgr.setPrdCnt(ctgrGoods.size());
                return ctgr;
            })
            .collect(toList());
            t.setRecommendCtgrList(ctgrList);
            t.setRecommendGoodsList(goods);
            t.setCstGnrTpCd(daisyGender());
            t.setCstAgrde(daisyAge());
        });
    }
    
    private DaisyRecommendationCtgrRVO toCtgr(String ctgrCdId, int ctgrRank, Map<String, Object> ctgrInfo) {
        DaisyRecommendationCtgrRVO ctgr = new DaisyRecommendationCtgrRVO();
        ctgr.setCtgrCdId(ctgrCdId);
        ctgr.setRank(String.valueOf(ctgrRank));
        ctgr.setCtgrNm(MapUtils.getString(ctgrInfo, "ctgrNcnmNm", MapUtils.getString(ctgrInfo, "ctgrNm", ctgr.getCtgrNm())));
        ctgr.setCtgrNcnmNm(MapUtils.getString(ctgrInfo, "ctgrNcnmNm"));
        ctgr.setIconImgId(MapUtils.getString(ctgrInfo, genderPrefix() + "IconImgId"));
        ctgr.setIconImgPtNm(MapUtils.getString(ctgrInfo, genderPrefix() + "IconImgPtNm"));
        ctgr.setIconImgFlNm(MapUtils.getString(ctgrInfo, genderPrefix() + "IconImgFlNm"));
        return ctgr;
    }
    
    private List<DaisyRecommendationRVO> toCtgrGoods(String ctgrCdId, List<ProductSummaryRVO> products, long limit) {
        int[] prdRank = {0};
        return Optional.ofNullable(products).map(Collection::stream).orElseGet(Stream::empty)
                .map(p -> {
                    DaisyRecommendationRVO rvo = new DaisyRecommendationRVO();
                    rvo.setCtgrCdId(ctgrCdId);
                    rvo.setGoodsCode(p.getDpPrdId());
                    rvo.setRank(String.valueOf(++prdRank[0]));
                    rvo.setNo(prdRank[0]);
                    rvo.setProductSummaryInfo(p);
                    DisplayCommonPresentation.dpBadgeCheck(p, 2);
                    return rvo;
                })
                .limit(limit)
                .collect(toList());
    }

    // 유닛형 베스트 추천 (TV쇼핑) - 013
    private void updateRecommendCornerTargetForTVBest(DisplayTemplateSVO svo, List<DisplayCornerTargetRVO> targetList) {
        if (CollectionUtils.isEmpty(targetList)) {
            return;
        }
        // 최대 dpCnt 계산
        int maxDpCnt = targetList.stream().map(t -> t.getItmDpCunt()).filter(Objects::nonNull).map(Long::intValue).max(Long::compare).orElse(20);
        // 카테고리 정보 조회
        Map<String, Map<String, Object>> ctgrMap = categoryDpMap(true);
        if (MapUtils.isEmpty(ctgrMap)) {
            return;
        }
        // 상품 카테고리 그룹핑
        Map<String, List<ProductSummaryRVO>> ctgrProducts = ctgrMap.keySet().stream().collect(
                LinkedHashMap::new,
                (m, v) -> m.put(v, Optional.ofNullable(getBestProductSummaryList(v, true, svo.getExpoMdaTpCd(), null,null, 1, maxDpCnt + 5, 10)).map(vo -> vo.getList()).orElseGet(ArrayList::new)),
                LinkedHashMap::putAll);
        // 성별 정보
        String age          = isLogin() ? cstAgrde()   : "ALL";
        String gender       = isLogin() ? cstGnrTpCd() : "ALL";
        targetList.stream().forEach(t -> {
            int[] ctgrRank = {0};
            List<DaisyRecommendationRVO> goods = new ArrayList<>();
            List<DaisyRecommendationCtgrRVO> ctgrList = ctgrMap.entrySet().stream()
                    .map(entry -> {
                        String ctgrCdId                     = entry.getKey();
                        Map<String, Object> ctgrInfo        = entry.getValue();
                        List<ProductSummaryRVO> products    = ctgrProducts.get(ctgrCdId);
                        // 카테고리
                        DaisyRecommendationCtgrRVO ctgr     = toCtgr(ctgrCdId, 0, ctgrInfo);    // ctgr rank 는 filter 후 처리
                        // 상품
                        List<DaisyRecommendationRVO> ctgrGoods = toCtgrGoods(ctgrCdId, products, t.getItmDpCunt());
                        goods.addAll(ctgrGoods);
                        // 카테고리 상품 수
                        ctgr.setPrdCnt(ctgrGoods.size());
                        return ctgr;      
                    })
                    .filter(ctgr -> ctgr.getPrdCnt() > 0)
                    .peek(ctgr -> ctgr.setRank(String.valueOf(++ctgrRank[0])))
                    .collect(toList());
            t.setRecommendCtgrList(ctgrList);
            t.setRecommendGoodsList(goods);
            t.setCstGnrTpCd(gender);
            t.setCstAgrde(age);
        });
    }
    
    private MlSchdInfoListRVO normalizeDigit(MlSchdInfoListRVO schd) {
        if (schd == null) {
            return schd;
        }
        Pattern nonDigitPattern = Pattern.compile("[\\D]");
        schd.setBrdTime(RegExUtils.removeAll(schd.getBrdTime(), nonDigitPattern));
        schd.setBrdBgnDtm(RegExUtils.removeAll(schd.getBrdBgnDtm(), nonDigitPattern));
        schd.setBrdClDtm(RegExUtils.removeAll(schd.getBrdClDtm(), nonDigitPattern));
        schd.setBrdBgnDtm(schd.getBrdBgnDtm() + schd.getBrdTime() + "00");
        return schd;
    }
    
    private List<MlSchdInfoListRVO> normalizeDigit(List<MlSchdInfoListRVO> schdList) {
        if (CollectionUtils.isEmpty(schdList)) {
            return schdList;
        }
        schdList.stream().forEach(this::normalizeDigit);
        return schdList;
    }
    
    private void updateMobileLiveCornerTarget(List<DisplayCornerTargetRVO> targetList) {
        if (CollectionUtils.isEmpty(targetList)) {
            log.debug("targetList is empty");
            return;
        }
        String cstId                = cstId();
        String cstClsfCd            = cstClsfCd();
        String clientMediaType      = clientMediaType();
        MlSchdInfoListRVO[] liveSch = {null};
        List<MlSchdInfoListRVO> allSchdList = new ArrayList<>();
        int nextCount = 3;
        // 모바일 라이브 편성표 기반 생방송/예정방송/새로형 구좌 처리
        targetList.stream().forEach(item -> {
            String expoCd = item.getCrnItmExpoClsfCd();
            log.info("expoCd = " + expoCd);
            try {
                if (StringUtils.equalsAny(expoCd, "037", "038")) {
                    // 모바일라이브 생방송(홈:037, ML:038)
                    MlSchdInfoListRVO sch = getCurrentMLBSchedule(cstId, cstClsfCd, clientMediaType, 5, StringUtils.equals(expoCd, "037") ? 30 : -1);
                    if (sch == null) {
                        return;
                    }
                    item.setLiveMlSchdInfo(sch);
                    item.setProducts(dspApi.getMLBScheduleProductList(sch.getBrdSchdId(), cstClsfCd, clientMediaType, sch.getPrdList()));
                    DisplayCommonPresentation.dpBadgeCheck(item.getProducts(), 2);
                    allSchdList.add(sch);
                    liveSch[0] = sch;
                } else if (StringUtils.equals(expoCd, "039")) {
                    // 모바일라이브 예정방송 (039)
                    List<MlSchdInfoListRVO> schList = getNextMLBScheduleList(cstId, cstClsfCd, clientMediaType, 5, nextCount + 1);
                    Optional.ofNullable(schList).map(Collection::stream).orElseGet(Stream::empty).forEach(sch -> {
                        try {
                            sch.setDpPrdInfo(Optional.ofNullable(dspApi.getMLBScheduleProductList(sch.getBrdSchdId(), cstClsfCd, clientMediaType, sch.getPrdList()))
                                    .map(Collection::stream).orElseGet(Stream::empty)
                                    .findFirst().orElse(null));
                            DisplayCommonPresentation.dpBadgeCheck(sch.getDpPrdInfo(), 2);
                        } catch (Exception e) {
                            log.warn(e.getMessage(), e);
                        }
                    });
                    item.setNextMlSchdInfoList(schList);
                    if (CollectionUtils.isNotEmpty(item.getNextMlSchdInfoList())) {
                        allSchdList.addAll(item.getNextMlSchdInfoList());
                    }
                } else if (StringUtils.equals(expoCd, "040")) {
                    // 모바일라이브 세로형 중 (040) - date 형식만 변환
                    Optional.ofNullable(item.getNextMlSchdInfoList()).map(Collection::stream).orElseGet(Stream::empty).forEach(sch -> {
                        log.debug("모바일라이브 세로형 중(040) - " + sch);
                        normalizeDigit(sch);
                        if(sch.getDpPrdInfo() != null)
                            DisplayCommonPresentation.dpBadgeCheck(sch.getDpPrdInfo(), 2);
                    });
                }
            } catch (Exception e) {
                log.warn("모바일라이브-구좌 처리 중 오류  targetList = " + targetList, e);
            }
        });
        // 생방송 구좌, 예정방송 구좌(039) 간 종속성 처리 - 생방송 구좌 생방 아닌 예정 표시인 경우 예정 구좌와 중복 제거
        targetList.stream().filter(item -> StringUtils.equals(item.getCrnItmExpoClsfCd(), "039") && Objects.nonNull(item.getNextMlSchdInfoList())).forEach(item -> {
            item.setNextMlSchdInfoList(item.getNextMlSchdInfoList().stream()
                    .filter(n -> {
                        if (Objects.nonNull(liveSch[0])) {  // 생방송/예정 방송구좌 중복제거
                            return !StringUtils.equals(liveSch[0].getBrdSchdId(), n.getBrdSchdId());
                        } else {
                            return true;
                        }
                    })
                    .limit(nextCount)
                    .collect(toList()));
        });
        // 로그인 아니거나 스케줄 없으면 리턴
        if (StringUtils.isBlank(cstId) || CollectionUtils.isEmpty(allSchdList)) {
            return;
        }
        // 알림받기 정보 조회, 없으면 리턴
        Map<String, MobileLiveNotificationRVO> notiMap = getMLNotiMap(cstId, allSchdList);
        if (MapUtils.isEmpty(notiMap)) {
            return;
        }
        // 전체 알림받기 조회 (알림받기 구좌 존재하는 경우)
        MobileLiveNotificationRVO notiAllInfo = targetList.stream().anyMatch(t -> StringUtils.equals(t.getCrnItmExpoClsfCd(), "041")) // 모바일라이브 알림받기 (041)
                ? getMLNotiAll(cstId)
                : null;
        targetList.stream().forEach(item -> {
            String expoCd = item.getCrnItmExpoClsfCd();
            if (StringUtils.equalsAny(expoCd, "037", "038")) {
                // 모바일라이브 생방송 (홈:037, ML:038)
                MlSchdInfoListRVO sch = item.getLiveMlSchdInfo();
                MobileLiveNotificationRVO notiInfo = notiMap.get(sch.getBrdSchdId());
                if (sch != null && notiInfo != null) {
                    sch.setSchdSeq(notiInfo.getSchdSeq());
                    sch.setMlNtfcYn(notiInfo.getMlNtfcYn());
                    sch.setBrdNtfcCtlSeq(notiInfo.getBrdNtfcCtlSeq());
                }
            } else if (StringUtils.equals(expoCd, "039")) {
                // 모바일라이브 예정방송 (039)
                List<MlSchdInfoListRVO> schdList = item.getNextMlSchdInfoList();
                Optional.ofNullable(schdList).map(Collection::stream).orElseGet(Stream::empty).forEach(sch -> {
                    MobileLiveNotificationRVO notiInfo = notiMap.get(sch.getBrdSchdId());
                    sch.setMlNtfcYn(notiInfo.getMlNtfcYn());
                    sch.setBrdNtfcCtlSeq(notiInfo.getBrdNtfcCtlSeq());
                });
            } else if (StringUtils.equals(expoCd, "041") && notiAllInfo!= null) {
                // 모바일라이브 알림받기 (041)
                item.setSchdSeq(notiAllInfo.getSchdSeq());
                item.setMlNtfcYn(notiAllInfo.getMlNtfcYn());
                item.setBrdNtfcCtlSeq(notiAllInfo.getBrdNtfcCtlSeq());
            }
        });                
    }
    
    private void updateCornerTarget(DisplayTemplateSVO svo, DisplayTemplateRVO rvo) {
        Map<String, List<DisplayCornerTargetRVO>> targetMap = rvo.getDisplayCornerList().stream()
                .flatMap(cnr -> Optional.ofNullable(cnr.getDisplayCornerTargetList()).map(Collection::stream).orElseGet(Stream::empty))
                .filter(cnr -> cnr.getCrnItmClsfCd() != null)
                .collect(groupingBy(DisplayCornerTargetRVO::getCrnItmClsfCd));
        String expoMdaTpCd = svo.getExpoMdaTpCd();
        // 상품구좌
        updateProductCornerTarget(targetMap.get("001"));
        // 기획전 (유닛형)
        updateUnitSpecialPlanCornerTarget(expoMdaTpCd, targetMap.get("009"));
        // tv쇼핑 구좌
        updateTvShoppingCornerTarget(targetMap.get("010"));
        // 추천 구좌
        updateRecommendCornerTarget(svo, targetMap.get("011"));
        // 타임딜
        updateTimeDealCornerTarget(targetMap.get("012"));
        // mobile live 구좌
        updateMobileLiveCornerTarget(targetMap.get("013"));
    }

    private List<ProductSummaryRVO> updateProductCustInfo(String cstId, List<ProductSummaryRVO> productList) {
        // 로그인 상태, 상품이 존재하는 경우만 처리
        if (StringUtils.isBlank(cstId) || CollectionUtils.isEmpty(productList)) {
            return productList;
        }
        // 상품아이디 추출 
        List<String> prdIds = productList.stream()
                .filter(Objects::nonNull)   // 널인 경우가 있음 (정상적인 상황은 아님)
                .map(prd -> StringUtils.defaultIfBlank(prd.getPrdId(), prd.getDpPrdId()))
                .filter(Objects::nonNull)   // 널인 경우가 있음 (정상적인 상황은 아님)
                .distinct()
                .collect(toList());
        // 상품아이디 발견된 경우만 처리
        if (CollectionUtils.isEmpty(prdIds)) {
            return productList;
        }
        // wishRegistered, brdNtfcCtlSeq 업데이트
        try {
            Map<String, Map<String, String>> custInfos = dspApi.getRedisCustInfo(cstId, prdIds);
            productList.stream().forEach(prd -> {
                String prdId = StringUtils.defaultString(prd.getPrdId(), prd.getDpPrdId());
                @SuppressWarnings("unchecked")
                Map<String, String> custInfo = MapUtils.getMap(custInfos, prdId);
                if (MapUtils.isNotEmpty(custInfo)) {
                    prd.setWishRegistered(BooleanUtils.toBoolean(MapUtils.getString(custInfo, "wishRegistered")));
                    prd.setBrdNtfcCtlSeq(MapUtils.getString(custInfo, "brdNtfcCtlSeq", ""));
                }
            });
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return productList;
    }

    private List<RvwProductRVO> updateRvwProductCustInfo(String cstId, List<RvwProductRVO> productList) {
        // 로그인 상태, 상품이 존재하는 경우만 처리
        if (StringUtils.isBlank(cstId) || CollectionUtils.isEmpty(productList)) {
            return productList;
        }
        // 상품아이디 추출
        List<String> prdIds = productList.stream()
                .filter(Objects::nonNull)   // 널인 경우가 있음 (정상적인 상황은 아님)
                .map(RvwProductRVO::getPrdId)
                .filter(Objects::nonNull)   // 널인 경우가 있음 (정상적인 상황은 아님)
                .distinct()
                .collect(toList());
        // 상품아이디 발견된 경우만 처리
        if (CollectionUtils.isEmpty(prdIds)) {
            return productList;
        }
        // wishRegistered 업데이트
        try {
            Map<String, Map<String, String>> custInfos = dspApi.getRedisCustInfo(cstId, prdIds);
            productList.stream().forEach(prd -> {
                String prdId = prd.getPrdId();
                @SuppressWarnings("unchecked")
                Map<String, String> custInfo = MapUtils.getMap(custInfos, prdId);
                if (MapUtils.isNotEmpty(custInfo)) {
                    prd.setWishRegistered(BooleanUtils.toBoolean(MapUtils.getString(custInfo, "wishRegistered")));
                }
            });
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return productList;
    }

    public DisplayTemplateRVO getCategoryTemplate(DisplayTemplateSVO svo) throws RestException {
        log.debug("-- getCategoryTemplate cookie[recentPrdId] = {}", cookie("recentPrdId"));
        DisplayTemplateRVO rvo = dspApi.getCategoryTemplate(svo.getCtgrCdId(), svo.getTmplNo(), svo.getTmplClsfCd(), svo.getExpoMdaTpCd(), svo.getExpoMmrClsfCd(), svo.getRowsPerList());
        updateCornerTarget(svo, rvo);
        String cstId = svo.getCstId();
        if (StringUtils.isNotBlank(cstId)) {
            updateProductCustInfo(cstId, findTemplateProduct(rvo));
        }
        return rvo;
    }
    
    public DisplayTemplateRVO categoryTemplate(String ctgrCdId, String tmplNo) {
        DisplayTemplateRVO rvo = null;
        try {
            rvo = dspApi.categoryTemplate(ctgrCdId, tmplNo);
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return rvo;
    }
    
    public Map<String, Map<String, Object>> displayCategoryDpMap(String storeClsfCd, String ctgrDepthDg, String groupBy) {
        Map<String, Map<String, Object>> result = null;
        try {
            result = dspApi.getDisplayCategoryDpMap(storeClsfCd, ctgrDepthDg, groupBy);
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return Optional.ofNullable(result).orElseGet(LinkedHashMap::new);
    }
    
    public Map<String, Map<String, Object>> categoryDpMap(boolean allCtgrExist) {
        Map<String, Map<String, Object>> ctgrDpMap = displayCategoryDpMap("001", "1", "ctgrCdId");
        if (MapUtils.isEmpty(ctgrDpMap) || !allCtgrExist) {
            return ctgrDpMap;
        }
        List<Map<String, Object>> ctgrList = ctgrDpMap.values().stream()
                .sorted(comparing(m -> MapUtils.getInteger(m, "rank", Integer.MIN_VALUE)))
                .collect(toList());
        ctgrList.add(0, ImmutableMap.<String, Object>builder()
                .put("rank"     , MapUtils.getInteger(ctgrList.get(0), "rank") - 1)
                .put("ctgrCdId" , "ALL")
                .put("ctgrNm"   , "전체")
                .build());
        return ctgrList.stream().collect(
                LinkedHashMap::new,
                (m, v) -> m.put(MapUtils.getString(v, "ctgrCdId"), v),
                LinkedHashMap::putAll);
    }
    
    public Map<String, String> topCategoryMap() {
        return displayCategoryDpMap("001", "3", "ctgrCdId").entrySet().stream().collect(
                LinkedHashMap::new,
                (m, v) -> m.put(v.getKey(), MapUtils.getString(v.getValue(), "topCtgrCdId")),
                LinkedHashMap::putAll)                
        ;
    }
    
    public DisplayCornerRVO corner(String ctgrCdId, String tmplNo, String dpCrnNo) {
        List<DisplayCornerRVO> corners = Optional
                .ofNullable(categoryTemplate(ctgrCdId, tmplNo))
                .orElseGet(DisplayTemplateRVO::new)
                .getDisplayCornerList();
        return Optional.ofNullable(corners).map(Collection::stream).orElseGet(Stream::empty)
                .filter(c -> StringUtils.equals(c.getDpCrnNo(), dpCrnNo))
                .findFirst()
                .orElse(null);
    }
    
    public DisplayCornerTargetRVO cornerTarget(String ctgrCdId, String tmplNo, String dpCrnNo, String dpCrnItmNo) {
        List<DisplayCornerTargetRVO> targets = Optional
                .ofNullable(corner(ctgrCdId, tmplNo, dpCrnNo))
                .orElseGet(DisplayCornerRVO::new)
                .getDisplayCornerTargetList();
        return Optional.ofNullable(targets).map(Collection::stream).orElseGet(Stream::empty)
                .filter(t -> StringUtils.equals(t.getDpCrnItmNo(), dpCrnItmNo))
                .findFirst()
                .orElse(null);
    }

    public List<?> getTmplProduct(String ctgrCdId, String tmplNo, String dpCrnNo, String dpCrnItmNo, String prdExpoInfoVal, String ctgrId, long offset, long limit) {
        // 구좌 아이템 찾기
        DisplayCornerTargetRVO target   = cornerTarget(ctgrCdId, tmplNo, dpCrnNo, dpCrnItmNo); 
        // 구좌 찾지 못한는 경우 디폴트 011(추천)
        String crnItmClsfCd             = target == null ? "011" : target.getCrnItmClsfCd();
        // 구좌 찾지 못하는 경우 디폴트 10
        long dpCnt                      = target == null ? 10L : target.getItmDpCunt(); 
        // 결과 상품 리스트
        List<?> result                  = null;
        // 추천 구좌
        if (StringUtils.equals(crnItmClsfCd, "011")) {
            if (drMetaExist(prdExpoInfoVal)) {
                result = getDaisyRecommendProduct(prdExpoInfoVal, null);
            } else if (StringUtils.equals(prdExpoInfoVal, "011")) {
                try {
                    DaisyRecommendationResponse rsp = getRecommendCtgrGoodsList(expoMmrClsfCd(), daisyAge(), daisyGender(), dpCnt);
                    result = Optional.ofNullable(rsp.getGoods()).map(Collection::stream).orElseGet(Stream::empty)
                            .filter(g -> StringUtils.equals(g.getCtgrCdId(), ctgrId))
                            .collect(toList());
                } catch (Exception e) {
                    log.warn(e.getMessage(), e);
                }

            } else if (StringUtils.equals(prdExpoInfoVal, "012")) {
                // TODO 현재 요구사항 없음, 향후 구현 필요
            } else {
                // 정의된 추천 아닌 경우 - 일반형 사용기반 추천
                result = getDaisyRecommendProduct("002", null);
            }
        // 추천 구좌 아닌 경우 - 일반형 사용기반 추천
        } else {
            result = getDaisyRecommendProduct("002", null);
            Collections.shuffle(result);
        }
        return Optional.ofNullable(result).map(Collection::stream).orElseGet(Stream::empty)
                .skip(offset)
                .limit(limit)
                .collect(toList());
    }
    
    public List<ProductSummaryRVO> getTmplPagingProduct(String ctgrCdId, String tmplNo, String dpCrnNo, String dpCrnItmNo, String prdExpoInfoVal, String ctgrId, long offset, long limit) {
    	// 구좌 아이템 찾기
    	DisplayCornerTargetRVO target   = cornerTarget(ctgrCdId, tmplNo, dpCrnNo, dpCrnItmNo);
    	// 구좌 찾지 못한는 경우 디폴트 011(추천)
    	String crnItmClsfCd             = target == null ? "011" : target.getCrnItmClsfCd();
    	// 결과 상품 리스트
    	List<ProductSummaryRVO> result                  = null;
    	// 추천 구좌
    	if (StringUtils.equals(crnItmClsfCd, "011")) { // 전시구좌아이템유형코드
    		if (drMetaExist(prdExpoInfoVal)) {
    			result = getDaisyRecommendPagingProduct(prdExpoInfoVal, null, offset, limit);
    		}
    	}
    	
    	result = Optional.ofNullable(result).map(Collection::stream).orElseGet(Stream::empty).collect(toList());
    	
    	return result;
    }

    public List<DisplayCornerRVO> getTmplCorners(String expoMdaTpCd, String ctgrCdId, String tmplNo, String dpCrnNo, int orderCnt) {
        
        DisplayTemplateSVO svo = new DisplayTemplateSVO();
        svo.setCstId(cstId());
        svo.setExpoMmrClsfCd(expoMmrClsfCd());
        svo.setSessionCstClsfCd(cstClsfCd());
        svo.setExpoMdaTpCd(expoMdaTpCd(expoMdaTpCd));
        svo.setDeviceDetail(deviceDetail());
        svo.setOrderCnt(orderCnt);
        svo.setCstGnrTpCd(cstGnrTpCd());
        svo.setCstAgrde(cstAgrde());
        svo.setRowsPerList(100);
        
        DisplayTemplateRVO rvo = null;
        try {
            rvo = dspApi.getCategoryTemplate(ctgrCdId, tmplNo, svo.getTmplClsfCd(), expoMdaTpCd(expoMdaTpCd), expoMmrClsfCd(), svo.getRowsPerList());
            updateCornerTarget(svo, rvo);
            String cstId = svo.getCstId();
            if (StringUtils.isNotBlank(cstId)) {
                updateProductCustInfo(cstId, findTemplateProduct(rvo));
            }            
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        List<DisplayCornerRVO> corners = Optional.ofNullable(rvo).orElseGet(DisplayTemplateRVO::new).getDisplayCornerList();
        return Optional.ofNullable(corners).map(Collection::stream).orElseGet(Stream::empty)
                .filter(c -> StringUtils.equals(c.getDpCrnNo(), dpCrnNo))   // 일단 필터링 처리, TODO 최적화 필요
                .collect(toList());
    }
   
    
    public int checkOrderCount() {
        if (!isLogin()) {
            return -1;
        }
        int totalCnt = NumberUtils.toInt(cookie("orderCountForRecommned"), -1);
        if (totalCnt > -1) {
            return totalCnt;
        }
        try {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MONTH , -3);
            MypageOrderStatusRVO rvo = dspApi.getOrderCount(cstId(), dateFormat.format(cal.getTime()), dateFormat.format(new Date()));
            totalCnt = Optional.ofNullable(rvo).map(r -> NumberUtils.toInt(r.getTotalCnt(), -1)).orElse(-1);
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return totalCnt;
    }
    
    public Map<String, BigDecimal> ordPssQtyToStockQtyMap(List<String> prdIds) {
        return Optional.ofNullable(prdIds).map(Collection::stream).orElseGet(Stream::empty).distinct().collect(
                LinkedHashMap::new,
                (map, prdId) -> map.put(prdId, getStockQty(prdId)),
                LinkedHashMap::putAll);
    }
    
    private BigDecimal getStockQty(String prdId) {
        return getProductOrdPssQty(prdId, 1) > 0 ? BigDecimal.ONE : BigDecimal.ZERO;
    }
    
    public Integer getProductOrdPssQty(String prdId, Integer defaultValue) {
        Integer result = null;
        try {
            result = dspApi.getProductOrdPssQty(prdId);    
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return Optional.ofNullable(result).orElse(defaultValue);
    }
    
    @SuppressWarnings("unchecked")
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_30M
    , condition    = CACHE_ON_CONDITION
    , cacheNames   = KEY_REC_CTRG_PRD
    , key          = "{ #expoMmrClsfCd, #age, #gender, #cnt }")    
    public DaisyRecommendationResponse getRecommendCtgrGoodsList(String expoMmrClsfCd, String age, String gender, Long cnt) throws RestException {
        log.info("# getRecommendCtgrGoodsList expoMmrClsfCd={}, age={}, gender={}, cnt={}", expoMmrClsfCd, age, gender, cnt);
        // 카테고리별 추천 상품 결과
        DaisyRecommendationResponse goodsListWithCtgr = dspApi.pickGoodsListWithCtgr("D_PICKS_PROFILE_CTGR", "1", "pid", "09", "MW", age, gender, cnt + 20); // + 20개 (임의)
        // 예외 처리
        String resultCode = goodsListWithCtgr.getResultCode();
        if (goodsListWithCtgr == null || !StringUtils.equals(resultCode, "0000")) {
            String errMsg = goodsListWithCtgr == null ? "goodsListWithCtgr is null" : resultCode;
            throw new RestException("Daisy API Error : " + errMsg);
        }
        // 유니크 상품코드 추출
        List<DaisyRecommendationRVO> goods = goodsListWithCtgr.getGoods();
        List<String> prdIds = goods.stream()
                .map(g -> g.getGoodsCode())
                .distinct()
                .collect(toList());
        log.info("# getRecommendCtgrGoodsList daisy return prdIds = {}", prdIds);
        // 상품정보 디비 조회
        Map<String, ProductSummaryRVO> prodInfoMap = dspApi.getProductSummaryInfoList(expoMmrClsfCd, prdIds).stream()
                .map(prod -> DisplayCommonPresentation.dpBadgeCheck(prod, 2))
                .collect(toMap(ProductSummaryRVO::getDpPrdId, identity()));
        // 상품정보 그룹핑
        Map<String, List<DaisyRecommendationRVO>> ctgrGoodsMap = goods.stream()
                .filter(g -> prodInfoMap.containsKey(g.getGoodsCode()))
                .peek(g -> g.setProductSummaryInfo(prodInfoMap.get(g.getGoodsCode())))
                .collect(groupingBy(DaisyRecommendationRVO::getCtgrCdId, LinkedHashMap::new, collectingAndThen(toList(), goodsList -> {
                    int[] rank = {0};
                    return goodsList.stream()
                            .peek(g -> g.setRank(String.valueOf(++rank[0])))
                            .peek(g -> g.setNo(rank[0]))
                            .limit(cnt)
                            .collect(toList());
                }))); // downstream 에서 cnt 만큼 제한
        // 카테고리 재구성
        Map<String, Map<String, Object>> ctgrMap = categoryDpMap(false);
        String genderPrefix = isMale() ? "mle" : "fmle";    // 디폴트 여성
        goodsListWithCtgr.setCtgrList(goodsListWithCtgr.getCtgrList().stream()
                .filter(ctgr -> ctgrGoodsMap.containsKey(ctgr.getCtgrCdId()))
                .map(ctgr -> {
                    Map<String, Object> ctgrInfo = MapUtils.getMap(ctgrMap, ctgr.getCtgrCdId());
                    ctgr.setCtgrNm(MapUtils.getString(ctgrInfo, "ctgrNcnmNm", MapUtils.getString(ctgrInfo, "ctgrNm", ctgr.getCtgrNm())));
                    ctgr.setCtgrNcnmNm(MapUtils.getString(ctgrInfo, "ctgrNcnmNm"));
                    ctgr.setIconImgId(MapUtils.getString(ctgrInfo, genderPrefix + "IconImgId"));
                    ctgr.setIconImgPtNm(MapUtils.getString(ctgrInfo, genderPrefix + "IconImgPtNm"));
                    ctgr.setIconImgFlNm(MapUtils.getString(ctgrInfo, genderPrefix + "IconImgFlNm"));
                    ctgr.setPrdCnt(CollectionUtils.size(ctgrGoodsMap.get(ctgr.getCtgrCdId())));
                    return ctgr;
                })
                .collect(toList()));
        
        // 상품 재구성
        goodsListWithCtgr.setGoods(ctgrGoodsMap.values().stream()
                .flatMap(List::stream)
                .collect(toList()));        
        
        return goodsListWithCtgr;
    }
    
    @SuppressWarnings("unchecked")
    public List<ProductSummaryRVO> getRecommendKeywordGoodsList(String keyword, int cnt) throws RestException {
        log.debug("# getRecommendKeywordGoodsList keyword={}, cnt={}", keyword, cnt);
        Map<String, Object> result = dspApi.pickGoodsList("D_PICKS_GOODS_SRCH", "1", pid(), "10", daisyClientType(), ImmutableMap.<String, Object>builder().put("word", keyword).build());
        List<Map<String, Object>> goods = (List<Map<String, Object>>) MapUtils.getObject(result, "goods");
        List<String> prdIds = Optional.ofNullable(goods).map(Collection::stream).orElseGet(Stream::empty)
                .map(m -> MapUtils.getString(m, "goods_code"))
                .limit(cnt + 3) /// +3 여분, 조회 API 개선 없이는 DB 조회 성능 문제 때문에 크게 늘릴 수 없음
                .collect(toList());
        log.debug("# getRecommendKeywordGoodsList keyword={}, cnt={}, prdIds={}", keyword, cnt, prdIds);
        if (CollectionUtils.isEmpty(prdIds)) {
            return new ArrayList<>();
        }
        // 상품정보 디비 조회
        Map<String, ProductSummaryRVO> prodInfoMap = dspApi.getProductSummaryInfoList(expoMmrClsfCd(), prdIds).stream()
                .map(prod -> DisplayCommonPresentation.dpBadgeCheck(prod, 2))
                .collect(toMap(ProductSummaryRVO::getDpPrdId, identity()));
        if (MapUtils.isEmpty(prodInfoMap)) {
            return new ArrayList<>();
        }
        // 상품 재구성
        return prdIds.stream()
                .map(prdId -> prodInfoMap.get(prdId))
                .filter(Objects::nonNull)
                .map(prod -> DisplayCommonPresentation.dpBadgeCheck(prod, 2))
                .filter(Objects::nonNull)
                .limit(cnt)
                .collect(toList());
    }

    
    // best
    public PagingVO<ProductSummaryRVO> getBestProductSummaryList(String ctgrCdId, boolean isBroadcast, String expoMdaTpCd, BigDecimal minPrice, BigDecimal maxPrice, int currentPage, int rowsPerList, int rowsPerPage) {
        PagingVO<ProductSummaryRVO> result = null;
        try {
            ctgrCdId = StringUtils.defaultIfBlank(ctgrCdId, "ALL");
            result = dspApi.getBestProductSummaryList(ctgrCdId, isBroadcast ? "1" : "0", expoMmrClsfCd(), SessionUtil.getCstGdTpCd(), expoMdaTpCd, minPrice, maxPrice, currentPage, rowsPerList, rowsPerPage);
            if (result != null && CollectionUtils.isNotEmpty(result.getList())) {
                updateProductCustInfo(cstId(), result.getList());
                result.setList(DisplayCommonPresentation.displayPrdListMediaCheck(expoMdaTpCd, result.getList()));
            }
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result;
    }
    
    public PagingVO<ProductSummaryRVO> getBestProductSummaryList(BestProductSVO svo) {
        return getBestProductSummaryList(svo.getCtgrCdId(), svo.isBroadcast(), svo.getExpoMdaTpCd(), svo.getMinPrice(), svo.getMaxPrice(), svo.getCurrentPage(), svo.getRowsPerList(), svo.getRowsPerPage());
    }
    
    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_30M
             , condition    = CACHE_ON_CONDITION
             , cacheNames   = KEY_PRD_NTFC_BEST
             , key          = "{ #ymd, #expoMmrClsfCd }")
    public List<ProductSummaryRVO> getNtfcBestProducts(String ymd, String expoMmrClsfCd) throws Exception {
        int addDay  = -6;
        int topN    = 10;
            return Optional.ofNullable(dspApi.getNtfcBestProductSummaryList(ymd, addDay, topN + 3, expoMmrClsfCd())).map(Collection::stream).orElseGet(Stream::empty)
                // .filter(p -> getProductOrdPssQty(p.getDpPrdId(), 1) > 0)    // 디폴트 재고 있는 것으로. 일단 적용하지 않음(EMC_DP_PRD_M.STOCK_QTY 에 의존)
                .limit(topN)
                .collect(toList());
    }
    
    public Map<Integer, List<TvshoppingScheduleWithProductRVO>> getPrevNextTvShoppingScheduleMap(String type, Integer[] range, int filter, int dpCnt) {
        long curTime = System.currentTimeMillis();
        Set<String> schSet = new HashSet<String>();
        return Stream.<Integer>of(range)        // 어제(-1), 오늘(0), 내일(1)
                .map(i -> {
                    List<TvshoppingScheduleWithProductRVO> list = null;
                    try {
                        list = dspApi.getTvShoppingSchedulePagingList(type, ymd(curTime + (i * 86400000L)), cstClsfCd(), clientMediaType());
                    } catch (Exception e) {
                        log.warn(e.getMessage(), e);
                    }
                    return Optional.ofNullable(list).orElseGet(ArrayList::new);
                })
                .flatMap(Collection::stream)
                // 날짜 경계 sch 중복 제거
                .filter(sch -> schSet.add(sch.getBrdSchdId()))
                // 재고 처리
                .peek(sch -> Optional.ofNullable(sch.getProductList()).map(Collection::stream).orElseGet(Stream::empty).forEach(p -> p.setStockQty(getStockQty(p.getDpPrdId()))))
                // 방송 상태 처리
                .peek(sch -> {
                    try {
                        // state 설정
                        if (sch.getBrdClDtm().getTime() < curTime) {            // 이전
                            sch.setState(-1);
                        } else if (sch.getBrdBgnDtm().getTime() > curTime) {    // 이후
                            sch.setState(1);
                        } else {                                                // 현재
                            sch.setState(0);
                        }
                        // stateSel 설정
                        sch.setStateSel(sch.getBrdBgnDtm().getTime() <= curTime && curTime < sch.getBrdClDtm().getTime() + 3600000 ? 0 : sch.getState());
                        // brdingSel 설정
                        sch.setBrdingSel(sch.getStateSel() == 0);
                        // onair 설정
                        sch.setOnair(sch.getState() == 0);
                    } catch (Exception e) {
                        log.warn(e.getMessage(), e);
                    }
                })
                // 상품 상태 처리
                .peek(sch -> {
                    // 상품판매 상태 : 일시품절(0), 구매(1), 방송중구매(2), 상담신청(3), 방송중상담(4)
                    String prdSlStsCd = "0", delegateSlStsCd = "0"; // 일시품절에서 시작
                    Predicate<ProductSummaryRVO> onAirSell   = p -> StringUtils.equals(p.getOnAirSlYn(), "Y");
                    Predicate<ProductSummaryRVO> stockExist  = p -> Optional.ofNullable(p.getStockQty()).orElse(ZERO).compareTo(ZERO) > 0;
                    Predicate<ProductSummaryRVO> brdingSell  = p -> sch.isBrdingSel();
                    Predicate<ProductSummaryRVO> nowSellable = stockExist.and(onAirSell.negate().or(onAirSell.and(brdingSell)));
                    List<ProductSummaryRVO> products = sch.getProductList();
                    // 재고가 하나라도 있는 경우 처리 (재고가 하나도 없으면 일시품절)
                    if (CollectionUtils.isNotEmpty(products) && products.stream().anyMatch(stockExist)) {
                        ProductSummaryRVO delegate = products.get(0);
                        boolean isItgbPrd = StringUtils.equals(delegate.getItgbPrdTpCd(), "10");
                        prdSlStsCd = isItgbPrd                                                  // 상담상품 여부
                                ? onAirSell.and(brdingSell.negate()).test(delegate) ? "4" : "3" // 4:방송중상담, 3:상담신청
                                : products.stream().anyMatch(nowSellable) ? "1" : "2";          // 2:방송중구매, 1:구매
                        delegateSlStsCd = isItgbPrd
                                ? prdSlStsCd                                                    // 상담상품인 경우 prdSlStsCd 와 동일
                                : nowSellable.test(delegate) ? "1" : "2";                       // 상담상품 아닌 경우 대표상품 기준 처리
                    }
                    sch.setPrdSlStsCd(prdSlStsCd);
                    sch.setDelegateSlStsCd(delegateSlStsCd);
                })
                // filter = -1 (Prev) : 전체상품 기준 일시품절, 방송중구매/상담 제외 = 구매, 상담신청
                .filter(sch -> filter != -1 || StringUtils.equalsAny(sch.getPrdSlStsCd(), "1", "3"))
                // filter =  1 (Next) : 대표상품 기준 일시품절, 방송중구매/상담 제외 = 구매, 상담신청
                .filter(sch -> filter != 1 || StringUtils.equalsAny(sch.getDelegateSlStsCd(), "1", "3"))
                // 상품 DP 처리
                //.peek(sch -> DisplayCommonPresentation.dpBadgeCheck(sch.getProductList(), 3))
                // 그룹핑
                .collect(groupingBy(sch -> sch.getState(), LinkedHashMap::new, collectingAndThen(toList(), schList -> schList.size() > dpCnt
                        ? schList.get(0).getState() == -1
                            ? schList.subList(schList.size() - dpCnt, schList.size())
                            : schList.subList(0, dpCnt)
                        : schList)));
    }
    
    public List<ProductSummaryRVO> getBroadcastScheduleProductList(String type, String date, String brdSchdId, String cstClsfCd, Long offset, Long limit) throws Exception {
        type = StringUtils.defaultIfBlank(type, "1");
        date = StringUtils.defaultIfBlank(date, today());
        return Optional.ofNullable(dspApi.getTvShoppingSchedulePagingList(type, date, cstClsfCd, "MC")).map(Collection::stream).orElseGet(Stream::empty)
                    .filter(sch -> StringUtils.isBlank(brdSchdId) || StringUtils.equals(brdSchdId, sch.getBrdSchdId()))
                    .flatMap(sch -> sch.getProductList().stream())
                    .skip(ObjectUtils.defaultIfNull(offset, 0L))
                    .limit(ObjectUtils.defaultIfNull(limit, 10L))
                    .collect(toList());
    }
    
    public List<ProductWithRelevantInfoRVO> getBroadcastScheduleProductDtlList(String brdSchdId, List<String> prdIds) {
        List<ProductWithRelevantInfoRVO> productList = null;        
        try {
            productList = dspApi.getBroadcastScheduleProductDtlList(today(), brdSchdId, prdIds, cstId(), SessionUtil.getCstClsfCd(), deviceDetail(), clientMediaType(), ordMdaTpCd(), slMdaTpCd());
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return Optional.ofNullable(productList).map(Collection::stream).orElseGet(Stream::empty)
                .peek(p -> {
                    // 로깅
                    if (!p.isSellable()) {
                        log.debug("product logging: sellable: {}", false);
                        log.debug("product logging: sale status: {}", p.getSaleStatus());
                        log.debug("product logging: sale status formal description: {}", p.getSaleStatus().getDescription());
                        log.debug("product logging: sale status actual description: {}", p.getSaleStatusDescription());
                    }                    
                })
                .peek(p -> ProductCommonPresentation.setRealTrueActualSaleStatusDescription(p))
                .peek(p -> ProductCommonPresentation.decideImageHost(p.getThumbnailList()))
                .map(p -> ProductCommonPresentation.cloneLimitedRVO(p))
                .collect(toList());
    }
    
    public List<MlSchdInfoListRVO> getMLBroadcastSchdSecList(String date, String cstClsfCd) throws Exception {
        return dspApi.getMLBScheduleList(date, cstClsfCd, "MC");
    }
   
    private Map<String, MobileLiveNotificationRVO> getMLNotiMap(String cstId, List<MlSchdInfoListRVO> schdInfoList) {
        Map<String, MobileLiveNotificationRVO> result = null;
        List<String> schdList = schdInfoList.stream().map(sch -> sch.getBrdSchdId()).distinct().collect(toList());
        try {
            result = Optional.ofNullable(dspApi.getMobileLiveNotificationList(cstId, schdList)).map(Collection::stream).orElseGet(Stream::empty)
                    .collect(toMap(m -> m.getSchdSeq(), Function.identity(), (a, b) -> a, LinkedHashMap::new));
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return Optional.ofNullable(result).orElseGet(HashMap::new);
    }
    
    private MobileLiveNotificationRVO getMLNotiAll(String cstId) {
        MobileLiveNotificationRVO result = null;
        try {
            result = dspApi.getMobileLiveNotificationAllYn(cstId);            
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result;
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_1S
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_ML_BROADCAST_STATUS_INFO
            , key          = "{ #brdSchdId, #dummySecond}")
    public Map<String, Object> getMLBroadcastStatus(String brdSchdId, int dummySecond) {
        MlBrdStatusRVO rvo = null;
        long current = System.currentTimeMillis();
        try {
            log.debug("ML방송상태 :: API 호출 - BRD_SCHD_ID = " + brdSchdId);
            rvo = dspApi.getMLBroadcastStatusInfo(brdSchdId);
        } catch (Exception e) {
            log.warn("ML방송상태 조회 중 오류", e);
        }
        rvo = Optional.ofNullable(rvo).orElseGet(() -> {
            MlBrdStatusRVO status = new MlBrdStatusRVO();
            status.setBrdStatus("UNKNOWN");
            status.setStreamStatus("UNKNOWN");
            status.setBrdBgnDtm(0);
            status.setBrdClDtm(0);
            return status;
        });
        if (StringUtils.equals(rvo.getBrdStatus(), "READY")) {
            // 편성 시작 이후 READY : 1분 후 재시도 요청
            rvo.setBrdBgnDtm(rvo.getBrdBgnDtm() < current ? current + 60000 : rvo.getBrdBgnDtm());  
        } else if (StringUtils.equals(rvo.getBrdStatus(), "ON")) {
            // 편성 시작 이후 ON : 원래 편성시간, 결국 아무것도 하지 않음 (주석처리)
            // rvo.setBrdBgnDtm(rvo.getBrdBgnDtm() < current ? current : rvo.getBrdBgnDtm());  
        }
        return ImmutableMap.<String, Object>builder()
                .put("brdSchdId"    , StringUtils.defaultString(rvo.getBrdSchdId()))
                .put("brdStatus"    , StringUtils.defaultString(rvo.getBrdStatus()))
                .put("streamStatus" , StringUtils.defaultString(rvo.getStreamStatus()))
                .put("brdBgnDtm"    , dateTimeFormat.format(rvo.getBrdBgnDtm()))
                .put("brdClDtm"     , dateTimeFormat.format(rvo.getBrdClDtm()))
                .put("errorCode"    , StringUtils.defaultString(rvo.getErrorCode()))
                .put("errorMsg"     , StringUtils.defaultString(rvo.getErrorMsg()))
                .build();
    }
    
    public MlSchdInfoListRVO getCurrentMLBSchedule(String cstId, String cstClsfCd, String clientMediaType, int days, int marginMinutes) throws Exception {
        Long curTime = System.currentTimeMillis();
        return IntStream.range(0, days).mapToObj(i -> {
            try {
                String dt = dateFormat.format(curTime + (86400000L * i));
                return dspApi.getMLBScheduleList(dt, cstClsfCd, clientMediaType).stream()
                        .filter(sch -> {
                            long begin  = parseDateTimeLong(sch.getBrdBgnDtm());
                            long end    = parseDateTimeLong(sch.getBrdClDtm());
                            // 임시, 위치 조정 필요
                            if (begin <= curTime && curTime <= end) {
                                sch.setBrdStatus("ON");
                            }
                            return curTime <= end && (marginMinutes < 0 || begin <= curTime + (marginMinutes * 60000L));
                        })
                        .findFirst()
                        .orElse(null);
            } catch (Exception e) {
                log.warn(e.getMessage(), e);
                return null;
            }
        }).filter(Objects::nonNull).findFirst().orElse(null);
    }

    public List<MlSchdInfoListRVO> getNextMLBScheduleList(String cstId, String cstClsfCd, String clientMediaType, int days, int count) throws Exception {
        Long curTime = System.currentTimeMillis();
        return IntStream.range(0, days).mapToObj(i -> {
            try {
                String dt = dateFormat.format(curTime + (86400000L * i));
                return dspApi.getMLBScheduleList(dt, cstClsfCd, clientMediaType).stream()
                        .filter(sch -> parseDateTimeLong(sch.getBrdBgnDtm()) > curTime)
                        .limit(count)
                        .collect(toList());
            } catch (Exception e) {
                log.warn(e.getMessage(), e);
                return null;
            }
        }).flatMap(l -> l.stream()).limit(count).collect(toList());
    }

    public Map<String, Object> mlNow() {
        MlSchdInfoListRVO selected = null;
        boolean nowOn   = false;        
        int days        = 15;
        int count       = 3;
        try {
            Long curTime = System.currentTimeMillis();
            // 현재 on + 이전 편성
            List<MlSchdInfoListRVO> schdList = IntStream.range(0, days).mapToObj(i -> {
                try {
                    String dt = dateFormat.format(curTime - (86400000L * i));
                    return dspApi.getMLBScheduleList(dt, "001", "MC").stream()
                            .sorted(comparing(MlSchdInfoListRVO::getBrdBgnDtm).reversed())
                            // begin 이 현재 기준 이전
                            .filter(sch -> parseDateTimeLong(sch.getBrdBgnDtm()) <= curTime)
                            // end 가 현재 기준 이후(현재 on) 또는 mlPctrPlayUrlAddr 이 존재 (방송 종료 후 vod 생성 완료)
                            .filter(sch -> parseDateTimeLong(sch.getBrdClDtm()) > curTime || StringUtils.isNotBlank(sch.getMlPctrPlayUrlAddr()))
                            .limit(count)
                            .collect(toList());
                } catch (Exception e) {
                    log.warn(e.getMessage(), e);
                    return null;
                }
            }).filter(Objects::nonNull).flatMap(l -> l.stream()).limit(count).collect(toList());
            // 현재 on 찾기
            selected = schdList.stream().filter(sch -> parseDateTimeLong(sch.getBrdClDtm()) > curTime).findFirst().orElse(null);
            if (selected == null) {
                // 현재 on 아님, 이전 vod 랜덤 선택
                if (CollectionUtils.isNotEmpty(schdList)) {
                    int randIndex = RandomUtils.nextInt(0, CollectionUtils.size(schdList));
                    selected = schdList.get(randIndex);
                }
            } else {
                // 현재 on
                nowOn = true;
            }
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return ImmutableMap.<String, Object>builder()
                .put("mlOnYn"           , nowOn ? "Y" : "N")
                .put("mlOnBrdSchdId"    , selected == null ? "" : StringUtils.defaultString(selected.getBrdSchdId()))
                .put("mlOnPlayUrlAddr"  , selected == null ? "" : StringUtils.defaultString((nowOn ? selected.getPctrPlayUrlAddr() : selected.getMlPctrPlayUrlAddr())))
                .build();
    }
    
    public boolean videoPlayable(HttpServletRequest request) {
        if (request == null) {
            return false;
        }
        // connectionType = W or L ( W:wifi, L:LTE/5G )
        // agreeYn = Y or N ( 영상재생 동의여부 )
        String connectionType   = request.getHeader("kshop-connection-type");
        String agreeYn          = request.getHeader("kshop-agree-yn");
        // 정책
        return StringUtils.equalsIgnoreCase(connectionType, "W") || StringUtils.equalsIgnoreCase(agreeYn, "Y");
    }

    
    // product
    
    // 로그인 무관 가장 최근 본 상품
    public String getRecentPrdId() {
        if (!isLogin()) {
            return cookie("recentPrdId");
        }
        String recentPrId = null;
        try {
            RecentProductSVO svo = new RecentProductSVO();
            svo.setCstId(cstId());
            svo.setDevice(device());            
            List<String> recentProducts = recentProductMgmt.getRecentProductIdList(svo);
            if (CollectionUtils.isNotEmpty(recentProducts)) {
                String recentPrd = recentProducts.get(0); //최근 본 상품 중 첫번째만 추출
                recentPrId = recentPrd; // StringUtils.split(recentPrd, "|")[0];
            }
        } catch (Exception e) {
            log.warn("최근 본 상품 조회 중 오류", e);
        }
        return recentPrId;
    }
    
    public String[] getWishAndBasketPrdId() {
        if (!isLogin()) {
            return new String[] {null, null};
        }
        String wishPrdId = null, basketPrdId = null;
        try {
            Map<String, Object> result = dspApi.getWishAndBasketProduct(cstId());
            wishPrdId = MapUtils.getString(result, "wishProductId", "");
            basketPrdId = MapUtils.getString(result, "basketProductId", "");
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return new String[] {wishPrdId, basketPrdId};
    }
    
    public Map<String, Object> getWishlistMap(String cstId, List<String> prdIds) throws RestException {
        return dspApi.getWishlistMap(cstId, prdIds);
    }

    @Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_5M
            , condition    = CACHE_ON_CONDITION
            , cacheNames   = KEY_B2C_MISC_PROD_EVAL_SCORE
            , key          = "{ #pkprdId}")
    public Map<String, Object> getProductEvalScr(String pkprdId, List<String> prdIds) throws RestException {
        return dspApi.getProductEvalScr(prdIds);
    }
    
    public Map<String, Object> getGdasCount(List<String> prdIds, String pkprdId) {
        Map<String, Object> cnt = null;
        try {
            cnt = dspApi.getGdasCount(prdIds, pkprdId);
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return Optional.ofNullable(cnt).orElse(ImmutableMap.<String, Object>builder()
                .put("totalCnt", 0)
                .put("photoCnt", 0)                
                .build());
    }
    
    public List<Map<String, Object>> getProductSearchwordList(List<String> prdIds, int limit) {
        List<Map<String, Object>> list = null;
        try {
            list = Optional.ofNullable(dspApi.getProductSearchwordList(prdIds)).map(Collection::stream).orElseGet(Stream::empty)
                    .filter(distinctByKey(m -> MapUtils.getString(m, "srwrVal")))
                    .limit(limit)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return ObjectUtils.defaultIfNull(list, Lists.newLinkedList());
    }

    public List<ProductSearchwordDetailRVO> getProductSearchwordList2(List<String> prdIds, int limit) {
        List<ProductSearchwordDetailRVO> list = null;
        try {
            list = Optional.ofNullable(dspApi.getProductSearchwordList2(prdIds)).map(Collection::stream).orElseGet(Stream::empty)
                    .filter(distinctByKey(ProductSearchwordDetailRVO::getSrwrVal))
                    .limit(limit)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("getProductSearchwordList2 error: {}", e.getMessage(), e);
        }
        return ObjectUtils.defaultIfNull(list, Lists.newLinkedList());
    }
    
    public Map<String, Object> getPrdInqyModel(String pkprdId, String prdId, int currentPage, boolean chkMyQna, boolean chkAnswer) {
        int totalInqyCount = 0;
        PagingVO<ProductInquiryRVO> packInquiryModel = new PagingVO<ProductInquiryRVO>();
        try {
            totalInqyCount      = dspApi.getPrdInqyCnt(pkprdId, "Y");
            String cstId        = chkMyQna ? SessionUtil.getCstId() : "";
            String srPgsStsCd   = chkAnswer ? "02" : "";
            String reqPkprdId   = StringUtils.isAllBlank(prdId) ? pkprdId : null;
            packInquiryModel    = Optional.ofNullable(dspApi.getPrdInqy(reqPkprdId, prdId, cstId, srPgsStsCd, currentPage, 10, 10)).orElseGet(PagingVO::new);
            Optional.ofNullable(packInquiryModel.getList()).map(Collection::stream).orElseGet(Stream::empty).forEach(rvo -> {
                rvo.setWebMmrId(ProductCommonPresentation.markStarToPartofId(rvo.getWebMmrId()));
                rvo.setCngMblTelnoStr(ProductCommonPresentation.markMaskedUserInformation(rvo.getWebMmrId(), rvo.getCngMblTelno()));
            });
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return ImmutableMap.<String, Object>builder()
                .put("totalInqyCount"   , totalInqyCount)
                .put("packInquiryModel" , packInquiryModel)
                .put("chkMyQna"         , chkMyQna)
                .put("chkAnswer"        , chkAnswer)
                .build();
    }

    /**
     * 팩상품 문의 모델 조회 - REST API용
     * 기존 getPrdInqyModel()과 동일한 로직이지만 PackproductInquiryRVO 직접 반환
     */
    public ProductDetailInquiryRVO getPackProductInquiryRVO(String pkprdId, String prdId, int currentPage, boolean hideSecret, boolean chkAnswer) {
        ProductDetailInquiryRVO rvo = new ProductDetailInquiryRVO();

        int totalInqyCount = 0;
        PagingVO<ProductInquiryRVO> packInquiryModel = new PagingVO<>();

        try {
            totalInqyCount      = dspApi.getPrdInqyCnt(pkprdId, "Y");
            String cstId        = SessionUtil.getCstId();
            String dpYn        = hideSecret ? "Y" : null;
            String srPgsStsCd   = chkAnswer ? "02" : "";
            String reqPkprdId   = StringUtils.isAllBlank(prdId) ? pkprdId : null;
            packInquiryModel    = Optional.ofNullable(dspApi.getNewPrdInqy(reqPkprdId, prdId, cstId, srPgsStsCd, currentPage, 10, 10, dpYn, "Y")).orElseGet(PagingVO::new);

            // 개인정보 마스킹 처리
            Optional.ofNullable(packInquiryModel.getList())
                    .map(Collection::stream)
                    .orElseGet(Stream::empty)
                    .forEach(inquiryRvo -> {
                        inquiryRvo.setWebMmrId(ProductCommonPresentation.markStarToPartofId(inquiryRvo.getWebMmrId()));
                        inquiryRvo.setCngMblTelno(ProductCommonPresentation.markMaskedToTelno(inquiryRvo.getCngMblTelno()));
                        inquiryRvo.setCngMblTelnoStr(ProductCommonPresentation.markMaskedUserInformation(inquiryRvo.getWebMmrId(), inquiryRvo.getCngMblTelno()));
                    });
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }

        // RVO 설정
        rvo.setTotalInqyCount(totalInqyCount);
        rvo.setInquiryList(packInquiryModel);
        rvo.setChkAnswer(chkAnswer);
        rvo.setChkHideSecret(hideSecret);

        return rvo;
    }

    public PackproductRVO getPackproduct(String pkprdId) {
        PackproductRVO rvo = null;
        try {
            rvo = dspApi.getPackproduct(today(), pkprdId, cstId(), SessionUtil.getCstClsfCd(), deviceDetail(), clientMediaType(),
                    ordMdaTpCd(), slMdaTpCd(), withCode(), remoteAddr(), SessionUtil.getCstGdTpCd());
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return rvo;
    }

    private Map<String, Object> getDeliveryFeeInfo(String prdId) {
        Map<String, Object> info = null;
        try {
            RestResponse<DeliveryFeeInfoRVO> res = dspApi.getDeliveryFeeInfo(prdId);
            info = objectMapper.convertValue( res.getData(), new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return info;
    }

    public Map<String, Object> getPackproductDetailModelMap(String pkprdId) {

        PackproductRVO ppm = getPackproduct(pkprdId);
        // 팩 상품 존재 여부 확인
        if (ppm == null) {
            log.debug("no packproduct data. pkprdId = " + pkprdId);
            return null;
        }
        // 팩 상품 상태 확인
        SaleStatus saleStatus = ppm.getSaleStatus();
        List<ProductWithRelevantInfoRVO> productList = ppm.getProductList();
        if (saleStatus.equals(YOU_SHALL_NOT_PASS) || CollectionUtils.isEmpty(productList)) {
            return null;
        }
        // 팩 대표상품 확인
        if (!ppm.isDelegateExist()) {
            log.debug("no delegate exists. pkprdId = " + pkprdId);
            return null;
        }
        // 프로모션, 배송비 정책 설정
        List<ProductPromotionSupport> promotionSupportList  = new LinkedList<>();
        List<Map<String, Object>> deliveryFeeList           = new LinkedList<>();
        productList.stream()
            .peek(prod -> {
                ProductPromotionSupport pps = new ProductPromotionSupport(prod.getPromotion(), prod.getOriginalPrice());
                // 카드할인 할인가 정렬
                List<CardDiscountSupport> cdsList = pps.getCardDiscountSupportList();
                if (CollectionUtils.isNotEmpty(cdsList)) {
                    pps.setCardDiscountSupportList(cdsList.stream().sorted(comparing(CardDiscountSupport::getEstimatedDiscountPrice)).collect(toList()));
                }
                promotionSupportList.add(pps);
            })
            .forEach(prod -> deliveryFeeList.add(getDeliveryFeeInfo(prod.getPrdId())));
        // 프로모션, 배송비 정책 리스트 위치 재조정 (대표상품은 0번으로) - 파악 불가능한 ASIS 호환은 일단 제거
        /*
        promotionSupportList.add(0, promotionSupportList.remove(delegateIdx));
        deliveryFeeList.add(0, deliveryFeeList.remove(delegateIdx));
        */
        ppm.setSaleStatusDescription(ppm.getSaleStatus().getDescription());
        // 상품상세 배너
        DisplayCornerRVO cornerRvo      = getDisplayCornerContentListWIthoutTemplate("868", EXPO_MDA_TP_CD_005);
        // 기타
        boolean existGdasPromotionYn    = productList.stream().map(prod -> prod.getPromotion()).anyMatch(promo -> StringUtils.equals(promo.getExistGdasPromotionYn(), YN_Y));
        // sessionStorage "pd" 용 packProductModel
        PackproductRVO pd               = null;
        // 상품 데이터 보정
        try {
            ProductCommonPresentation.adjustProduct(ppm.getPoop(), ProductQueryType.PRODUCT_OF_PACKPRODUCT);
            productList.forEach(prod -> ProductCommonPresentation.adjustProduct(prod, ProductQueryType.PACKCOMPONENT));
            pd = ProductCommonPresentation.cloneLimitedRVO(ppm);
        } catch (Exception e) {
            log.warn("상품 데이터 보정 중 오류1", e);
        }
        Map<String, Object> model = Maps.newLinkedHashMap();
        model.put("existGdasPromotionYn", existGdasPromotionYn);
        model.put("ppm"                 , ppm);
        model.put("pd"                  , pd);
        model.put("pkprdId"             , pkprdId);
        model.put("delegate"            , ppm.getDelegate());
        model.put("imageHost"           , imageHost);
        model.put("innerCircle"         , isEm());
        model.put("promotionSupportList", promotionSupportList);
        model.put("deliveryFeeList"     , deliveryFeeList);
        model.put("slMdaTpCd"           , slMdaTpCd());
        model.put("ordMdaTpCd"          , ordMdaTpCd());
        model.put("allCoId"             , withCode());
        model.put("mdaCd"               , "");
        model.put("cornerRvo"           , cornerRvo);
        return model;
    }

    // specialplan
    
    public List<SpecialplanListWithProductRVO> getSpecialplanListWithProducts(SpecialplanListSVO svo) {
        List<SpecialplanListWithProductRVO> result = null;
        try {
            result = dspApi.getSpecialplanListWithProducts(svo.getCtgrCdId(), svo.getExpoMdaTpCd(), svo.getExpoMmrClsfCd(), svo.getCurrentPage(), svo.getRowsPerList(), svo.getRowsPerPage(), svo.getAllCoId());
            if (CollectionUtils.isNotEmpty(result)) {
                List<ProductSummaryRVO> productList = result.stream()
                        .flatMap(plan -> Optional.ofNullable(plan.getProductList()).map(Collection::stream).orElseGet(Stream::empty))
                        .collect(toList());
                updateProductCustInfo(svo.getCstId(), productList);
            }
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result;
    }
    
    public SpecialplanTopContentsWithProductRVO getSpecialplanTopContents(SpecialplanMasterSVO svo) {
        SpecialplanTopContentsWithProductRVO result = null;
        try {
            result = dspApi.getSpecialplanTopContents(svo.getSpdpId(), svo.getExpoMdaTpCd(), svo.getExpoMmrClsfCd());
            if (result != null) {
                updateProductCustInfo(svo.getCstId(), result.getProductList());
            }
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result;
    }
    
    public List<SpecialplanDetailWithContentsRVO> getSpecialplanContents(SpecialplanContentsSVO svo) {
        List<SpecialplanDetailWithContentsRVO> result = null;
        try {
            result = dspApi.getSpecialplanContents(svo.getSpdpId(), svo.getSessionCstClsfCd(), svo.getClientMediaType(), svo.getExpoMdaTpCd(), svo.getExpoMmrClsfCd());
            if (CollectionUtils.isNotEmpty(result)) {
                List<ProductSummaryRVO> productList = result.stream()
                        .flatMap(planDetail -> Optional.ofNullable(planDetail.getProductList()).map(Collection::stream).orElseGet(Stream::empty))
                        .collect(toList());
                updateProductCustInfo(svo.getCstId(), productList);
            }
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result;
    }
    
    /**
     * <pre>
     * 	신규추천GNB.
     * </pre>
     * @return
     */
    @SuppressWarnings("unchecked")
    public List<ProductSummaryRVO> getGnbRecommendProduct(DisplayTemplateSVO templateSvo, DisplayCornerTargetRVO item) {
        //
    	int cnt = 10;
    	List<String> prdIds = null;
    	List<Map<String, Object>> goods = null;
    	try {
    		//추천데이터.조회.파라미터.
			String ctgrCdId = templateSvo.getCtgrCdId();
			String tmplNo = templateSvo.getTmplNo();
			String dpCrnNo = item.getDpCrnNo();
			int currentPage = templateSvo.getCurrentPage();
			int rowsPerPage = templateSvo.getRowsPerPage();
			
			if(templateSvo.getRowsPerPage() > 0) {
				cnt = templateSvo.getRowsPerPage();
			}
	    	
	    	//추천데이터.조회.
    		List<Map<String, Object>> result = dspApi.getRecommendGnbPrdIds(ctgrCdId, tmplNo, dpCrnNo, currentPage, rowsPerPage);
    		
    		//추천데이터.더보기.존재여부.확인.
    		int nextCurrentPage = currentPage + 1;
    		List<Map<String, Object>> moreResult = dspApi.getRecommendGnbPrdIds(ctgrCdId, tmplNo, dpCrnNo, nextCurrentPage, rowsPerPage);
    		item.setProductsMoreCnt(moreResult.size());
    		
    		List<String> types  = Arrays.asList("1");
    		prdIds = types.stream().map(type -> result).filter(CollectionUtils::isNotEmpty)
    				.findFirst().map(Collection::stream).orElseGet(Stream::empty)
    				.map(m -> MapUtils.getString(m, "PRD_ID"))
    				.limit(cnt)
    				.collect(toList());
    	}catch (Exception e) {
			log.error("#####ERROR={}", e.getMessage() );
		}
    	
        return getRecommendProduct(prdIds, cnt);        
    }
    
    /**
     * 추천(Daisy).키워드추천상품.목록조회.
     *  - KSHOPSR-7050:2022.08.22:키워드추천.로직변경
     * @param recommendGnbSvo
     * @return
     * @throws RestException
     */
    public DisplayTemplateRVO getDaisyKeywordPrds(DisplayRecommendGnbSVO recommendGnbSvo) throws RestException {
        log.debug("-- getDaisyKeywordPrds cookie[recentKeyword] = {}", cookie("recentKeyword"));

    	/* parameter.setting */
    	DisplayTemplateSVO svo = new DisplayTemplateSVO();
    	svo.setCtgrCdId(recommendGnbSvo.getCtgrCdId());
    	svo.setStoreClsfCd(recommendGnbSvo.getStoreClsfCd());
    	svo.setTmplNo(recommendGnbSvo.getTmplNo());
    	svo.setTmplClsfCd(recommendGnbSvo.getTmplClsfCd());
    	svo.setKeyword(recommendGnbSvo.getKeyword());
    	DisplayTemplateRVO rvo = dspApi.getCategoryTemplate(svo.getCtgrCdId(), svo.getTmplNo(), svo.getTmplClsfCd(), svo.getExpoMdaTpCd(), svo.getExpoMmrClsfCd(), svo.getRowsPerList());
        //구좌목록.필터
        this.setNewCornerList(recommendGnbSvo, rvo, CodeConstants.CRN_ITM_CLSF_CD_011, "004");	//추천(Daisy) > 키워드.추천상품.
        //updateCornerTarget(svo, rvo);
        
        return rvo;
    }
    
    /**
     * 구좌목록.필터.
     *  - 구좌목록에서 타겟을 제외한 나머지 삭제.
     *  - KSHOPSR-7050:2022.08.22:키워드추천.로직변경
     * @param rvo
     * @param targetItmClsf
     * @param targetExpoClsf
     */
    private void setNewCornerList(DisplayRecommendGnbSVO recommendGnbSvo, DisplayTemplateRVO rvo, String targetItmClsf, String targetExpoClsf) {
    	try {
    		//
            log.info("#####rvo.getDisplayCornerList().size()={}", rvo.getDisplayCornerList().size());
            List<DisplayCornerRVO> newDspCornerList = new ArrayList<DisplayCornerRVO>();
            for(DisplayCornerRVO corner : rvo.getDisplayCornerList()) {
            	List<DisplayCornerTargetRVO> newDspCornerTargetList = new ArrayList<DisplayCornerTargetRVO>();
            	for(DisplayCornerTargetRVO item : corner.getDisplayCornerTargetList()) {
            		if(item != null && item.getCrnItmClsfCd() != null) {
            			if(targetItmClsf.equals(item.getCrnItmClsfCd()) && item.getPrdExpoInfoVal().equals(targetExpoClsf) ) {
            				//해당.구좌만.선택.
            				if(corner.getDpCrnNo().equals(recommendGnbSvo.getDpCrnNo())) {
            					//Daisy.list.
            					List<ProductSummaryRVO> resultProducts = (List<ProductSummaryRVO>)getRecommendKeywordProduct(recommendGnbSvo);
            					//paging.
            					List<ProductSummaryRVO> products = Optional.ofNullable(resultProducts).map(Collection::stream).orElseGet(Stream::empty)
            			                .skip(recommendGnbSvo.getOffset())
            			                .limit(recommendGnbSvo.getLimit())
            			                .collect(toList());
            					
                				if(products == null) {
                					products = new ArrayList<ProductSummaryRVO>();
                				}
            					item.setProducts(products);
            					
            					//더보기.체크.
            					int prdMoreCnt = 0;
            					int resultPrdCnt = resultProducts.size();
            					long currentPrdCnt = recommendGnbSvo.getOffset() + recommendGnbSvo.getLimit();
            					if(currentPrdCnt < resultPrdCnt) {
            						prdMoreCnt = 1;
            					}
            					item.setProductsMoreCnt(prdMoreCnt);
            					log.info("#####resultPrdCnt,currentPrdCnt,prdMoreCnt={},{},{}", resultPrdCnt,currentPrdCnt,prdMoreCnt);
            					
            					newDspCornerTargetList.add(item);
            				}
            			}
            		}
            	}
            	
            	if(newDspCornerTargetList.size() > 0) {
            		newDspCornerList.add(corner);
            	}
            }
            log.info("#####newDspCornerList.size()={}", newDspCornerList.size());
            rvo.setDisplayCornerList(newDspCornerList);
    	}catch (Exception e) {
			log.error(e.getMessage());
		}
    }
    
    public List<?> getRecommendKeywordProduct(DisplayRecommendGnbSVO recommendGnbSvo) {
    	//
    	String prdExpoInfoVal = recommendGnbSvo.getPrdExpoInfoVal();
    	String keyword = recommendGnbSvo.getKeyword();
    	Integer orderCnt = null;
    	
        //키워드체크.
        if (keyword == null || keyword.equals("")) {
            return null;
        }
        
    	// 결과 상품 리스트
        boolean loginReq    = drMetaBooleanVal(prdExpoInfoVal, "loginReq", false);
        if (loginReq && !isLogin()) {
            return null;
        }
        
        String command      = drMetaVal(prdExpoInfoVal          , "command");
        String zone         = drMetaVal(prdExpoInfoVal          , "zone");
        int cnt             = drMetaIntVal(prdExpoInfoVal       , "cnt", 11);

        boolean orderReq    = drMetaBooleanVal(prdExpoInfoVal   , "orderReq", false);
        orderCnt            = ObjectUtils.defaultIfNull(orderCnt, checkOrderCount());
        List<String> types  = (orderReq && orderCnt > 0) ? drMetaAsList(prdExpoInfoVal, "types") : Arrays.asList("1");
        
        final Map<String, Object> addParams = new HashMap<String, Object>();
        addParams.put("word", keyword);
        
        List<String> prdIds = types.stream()
                .map(type -> {
                    List<Map<String, Object>> goods = null;
                    try {
                        Map<String, Object> result = dspApi.pickGoodsList(command, type, pid(), zone, daisyClientType(), addParams);
                        goods = (List<Map<String, Object>>) MapUtils.getObject(result, "goods");
                    } catch (Exception e) {
                        log.warn(e.getMessage(), e);
                    }
                    return goods;
                })
                .filter(CollectionUtils::isNotEmpty)
                .findFirst().map(Collection::stream).orElseGet(Stream::empty)
                .map(m -> MapUtils.getString(m, "goods_code"))
                .limit(cnt + 3)
                .collect(toList());        
        return getRecommendProduct(prdIds, cnt);
    }

    public TvshoppingScheduleWithProductRVO getCurrentBroadcastProduct(TvshoppingScheduleSVO tvshoppingScheduleSVO) throws RestException{
        List<TvshoppingScheduleWithProductRVO> tvshoppingScheduleWithProductRVOList = null;

        tvshoppingScheduleWithProductRVOList = dspApi.getTvShoppingSchedulePagingList("1", tvshoppingScheduleSVO.getSearchDate(), tvshoppingScheduleSVO.getSessionCstClsfCd(), tvshoppingScheduleSVO.getClientMediaType());
        if(tvshoppingScheduleWithProductRVOList != null){
            for(TvshoppingScheduleWithProductRVO entry : tvshoppingScheduleWithProductRVOList){
                if(entry.isOnair()) {
                    log.debug("ON-AIR 방송 편성 찾음 - searchDate = " + tvshoppingScheduleSVO.getSearchDate() + ", brdSchdId = " + entry.getBrdSchdId());
                    return entry;
                }
            }
        }
        log.debug("ON-AIR 방송 없음 - searchDate = " + tvshoppingScheduleSVO.getSearchDate());
        return null;
    }

    public TvshoppingScheduleWithProductRVO getCurrentBroadcastInfo(TvshoppingScheduleSVO tvshoppingScheduleSVO) throws RestException{
    	long currentTime = System.currentTimeMillis();
        List<TvshoppingScheduleWithProductRVO> tvshoppingScheduleWithProductRVOList = null;
        
        tvshoppingScheduleWithProductRVOList = dspApi.getTvShoppingSchedulePagingList("1", tvshoppingScheduleSVO.getSearchDate(), tvshoppingScheduleSVO.getSessionCstClsfCd(), tvshoppingScheduleSVO.getClientMediaType());
        if(tvshoppingScheduleWithProductRVOList != null){
            for(TvshoppingScheduleWithProductRVO entry : tvshoppingScheduleWithProductRVOList) {
                if(entry.getBrdBgnDtm().getTime() <= currentTime && entry.getBrdClDtm().getTime() >= currentTime) {
                    log.info("getCurrentBroadcastInfo ON-AIR 방송 편성 찾음 - searchDate = " + tvshoppingScheduleSVO.getSearchDate() + ", brdSchdId = " + entry.getBrdSchdId());
                    return entry;
                }
            }
        }
        log.info("getCurrentBroadcastInfo ON-AIR 방송 없음 - searchDate = " + tvshoppingScheduleSVO.getSearchDate());
        return null;
    }

    /**
     * 상품 정보 조회  (redis productInfo 에 저장되던 데이터와 유사)
     * @param dpPrdId 전시상품ID
     * @param expoMmrClsfCd 노출회원구분코드
     * @return 조회된 상품 정보
     */
    public ProductSummaryRVO getProductSummaryInfo(String dpPrdId, String expoMmrClsfCd, String gradeExpoMmrClsfCd){
        try {
            ProductSummaryRVO result = dspApi.getProductSummaryInfo(dpPrdId, expoMmrClsfCd, gradeExpoMmrClsfCd);
            if(result != null)
                return result;
        }catch (Exception e){
            log.error("error while getProductSummaryInfo - " + dpPrdId + "/" + expoMmrClsfCd, e);
        }
        return null;
    }

    /**
     * 상품 정보 조회  (redis productInfo 에 저장되던 데이터와 유사)
     * @param dpPrdId 전시상품ID
     * @param expoMmrClsfCd 노출회원구분코드
     * @return 조회된 상품 정보
     */
    public List<ProductSummaryRVO> getProductSummaryInfoNew(List<String> dpPrdIds, String expoMmrClsfCd, String gradeExpoMmrClsfCd){
        try {
            List<ProductSummaryRVO> result = dspApi.getProductSummaryInfoNew(dpPrdIds, expoMmrClsfCd, gradeExpoMmrClsfCd);
            if(result != null)
                return result;
        }catch (Exception e){
            log.error("error while getProductSummaryInfoNew - " + dpPrdIds + "/" + expoMmrClsfCd, e);
        }
        return new ArrayList<>();
    }

    /**
     * 리뷰기획전 상세 조회
     *
     * @author minsung.lee
     * @since 2024. 7. 29.
     * @param SpecialplanMasterSVO spdpId, expoMdaTpCd, expoMmrClsfCd, rvwSpdpDtlId, isPreview
     * @return RvwSpecialplanRVO
     * @throws
     */
    public RvwSpecialplanRVO getRvwSpecialplanDetail(RvwSpecialplanSVO svo) {
        RvwSpecialplanRVO result = null;
        try {
            result = dspApi.getRvwSpecialplanDetail(svo.getSpdpId(), svo.getExpoMdaTpCd(), svo.getExpoMmrClsfCd(), svo.getRvwSpdpDtlId(), svo.getIsPreview());
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result;
    }

    /**
     * 리뷰기획전 인기방송 조회
     *
     * @author minsung.lee
     * @since 2024. 7. 29.
     * @param SpecialplanMasterSVO spdpId, expoMmrClsfCd, replayExpoCont
     * @return List<RvwProductRVO>
     * @throws
     */
    public List<RvwProductRVO> getPgmVodList(RvwSpecialplanSVO svo) {
        List<RvwProductRVO> result = null;
        try {
            result = dspApi.getPgmVodList(svo.getSpdpId(), svo.getExpoMmrClsfCd(), svo.getReplayExpoCont());
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result;
    }

    /**
     * 편성 정보 목록 조회
     *
     * @author minsung.lee
     * @since 2024. 7. 29.
     * @param SpecialplanMasterSVO spdpId, type, replayExpoCont
     * @return List<RvwPgmRVO>
     * @throws
     */
    public List<RvwPgmRVO> getPgmList(RvwSpecialplanSVO svo) {
        List<RvwPgmRVO> result = null;
        try {
            result = dspApi.getPgmList(svo.getSpdpId(), svo.getType(), svo.getReplayExpoCont());
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result;
    }

    /**
     * 편성 상품 목록 조회
     *
     * @author minsung.lee
     * @since 2024. 7. 29.
     * @param SpecialplanMasterSVO brdSchdId, expoMmrClsfCd, replayExpoCont
     * @return List<RvwProductRVO>
     * @throws
     */
    public List<RvwProductRVO> getPgmProductList(RvwSpecialplanSVO svo) {
        List<RvwProductRVO> result = null;
        try {
            result = dspApi.getPgmProductList(svo.getBrdSchdId(), svo.getExpoMmrClsfCd());
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result;
    }
    
    /**
     * 리뷰기획전 추천상품 조회
     *
     * @author
	 * @since 2025.02.06.
	 * @param RvwSpecialplanCtntCtlSVO
     * @return RvwSpecialplanRVO
     * @throws
     */
    public RvwSpecialplanCtntWithProductRVO getRvwSpecialplanCtnt(RvwSpecialplanCtntCtlSVO svo) {
    	RvwSpecialplanCtntWithProductRVO result = null;
        try {
            result = dspApi.getRvwSpecialplanCtnt(svo);
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        }
        return result;
    }
    
    public List<ProductSummaryRVO> updateRecommendCustInfo(String cstId, List<ProductSummaryRVO> productList){
        return updateProductCustInfo(cstId, productList);
    }

    // ====================================== to-be ====================================== //

    public ProductDetailBasicRVO getPackproductDetailModel(String pkprdId, HttpServletRequest request, boolean isLogin) {
        try {
            // 1. 팩상품 기본 정보 조회 및 유효성 검증
            PackproductRVO ppm = validateAndGetPackproduct(pkprdId);
            if (ppm == null) {
                return null;
            }

            // 1-1. 구성상품 중 성인상품 체크
            List<ProductWithRelevantInfoRVO> productList = ppm.getProductList();
            boolean hasAdultProduct = productList.stream()
                .anyMatch(product -> YN_Y.equals(product.getAdltPrdYn()));

            if (hasAdultProduct) {
                String redirectType = getAdultProductRedirectType(isLogin);
                if (redirectType != null) {
                    return createPackAdultRedirectRVO(pkprdId, redirectType, request);
                }
            }

            // 2. 프로모션 및 배송비 정책 처리
            List<ProductPromotionSupport> promotionSupportList = processPromotionSupport(ppm.getProductList());
            List<DeliveryFeeInfoRVO> deliveryFeeList = processDeliveryFeeInfo(ppm.getProductList());

            // 3. 상품 데이터 보정
            PackproductRVO pd = null;
            pd = adjustProductData(ppm, pd);

            // 4. 기타 정보 조회
            boolean existGdasPromotionYn = checkGdasPromotionExists(ppm.getProductList());

            // 5. ProductDetailBasicRVO 생성 및 반환
            ProductDetailBasicRVO detailRVO = new ProductDetailBasicRVO();

            // 기본 정보 설정
            detailRVO.setPpm(ppm);
            detailRVO.setInnerCircle(isEm());
            detailRVO.setSlMdaTpCd(slMdaTpCd());
            detailRVO.setOrdMdaTpCd(ordMdaTpCd());
            detailRVO.setAllCoId(withCode());
            detailRVO.setMdaCd("");
            detailRVO.setPkprdId(pkprdId);
            detailRVO.setExistGdasPromotionYn(existGdasPromotionYn);
            detailRVO.setPackPd(pd);

            detailRVO.setPromotionSupportList(promotionSupportList);
            detailRVO.setDeliveryFeeList(deliveryFeeList);

            // 대표상품 설정
            detailRVO.setProductModel(ppm.getDelegate());

            // 카테고리 정보 설정
            ProductWithRelevantInfoRVO delegate = ppm.getDelegate();
            detailRVO.setCategory(delegate.getCategory());
            detailRVO.setCategoryM(delegate.getCategoryM());

            // 프로모션/배송비 정보 설정 (대표상품 기준)
            int delegateIndex = ppm.getDelegateIndex();
            if (!promotionSupportList.isEmpty() && delegateIndex < promotionSupportList.size()) {
                detailRVO.setPromotionSupport(promotionSupportList.get(delegateIndex));
            }

            if (!deliveryFeeList.isEmpty() && delegateIndex < deliveryFeeList.size()) {
                detailRVO.setDeliveryFeeModel(deliveryFeeList.get(delegateIndex));
            }

            return detailRVO;

        } catch (Exception e) {
            log.error("팩상품 상세 정보 조회 중 오류 발생. pkprdId: {}", pkprdId, e);
            return null;
        }
    }

    private StringBuffer createRedirectParams(HttpServletRequest request) {
        Map<String, String[]> paramMap = request.getParameterMap();
        StringBuffer sbParams = new StringBuffer();
        for (String key : paramMap.keySet()) {
            for (int i = 0; i < paramMap.get(key).length; i++) {
                sbParams.append(StringUtils.isEmpty(sbParams) ? "?" : "&");
                sbParams.append(String.format("%s=%s", key, paramMap.get(key)[i]));
            }
        }
        return sbParams;
    }

    private ProductDetailBasicRVO createPackAdultRedirectRVO(String pkprdId, String redirectType, HttpServletRequest request) {
        StringBuffer sbParams = createRedirectParams(request);
        ProductDetailBasicRVO basicRvo = new ProductDetailBasicRVO();
        ProductRedirectRVO redirectRvo = new ProductRedirectRVO();
        redirectRvo.setNeedRedirect(true);
        redirectRvo.setRedirectType(redirectType);
        redirectRvo.setRedirectId(pkprdId);
        redirectRvo.setRedirectParams(sbParams.toString());
        basicRvo.setRedirectInfo(redirectRvo);
        return basicRvo;
    }

    // 성인상품 리다이렉트 타입 결정 (기존과 동일)
    private String getAdultProductRedirectType(boolean isLogin) {
        if (!isLogin) {
            return "login";
        }
        if (!SessionUtil.getCheckAdltCrtf()) {
            return "adult";
        }
        return null;
    }

    private List<DeliveryFeeInfoRVO> processDeliveryFeeInfo(List<ProductWithRelevantInfoRVO> productList) {
        List<String> prdIds = productList.stream()
                .map(ProductWithRelevantInfoRVO::getPrdId)
                .collect(toList());

        try {
            List<DeliveryFeeInfoRVO> deliveryFeeInfoList = dspApi.getDeliveryFeeInfoListForPack(prdIds);

            if (deliveryFeeInfoList == null) {
                return productList.stream()
                        .map(prod -> new DeliveryFeeInfoRVO())
                        .collect(toList());
            }

            return deliveryFeeInfoList;

        } catch (Exception e) {
            log.warn("배송비 정보 일괄 조회 중 오류 발생. prdIds: {}", prdIds, e);
            return productList.stream()
                    .map(prod -> new DeliveryFeeInfoRVO())
                    .collect(toList());
        }
    }

    private List<ProductPromotionSupport> processPromotionSupport(List<ProductWithRelevantInfoRVO> productList) {
        return productList.stream()
                .map(this::createProductPromotionSupport)
                .collect(toList());
    }

    private ProductPromotionSupport createProductPromotionSupport(ProductWithRelevantInfoRVO prod) {
        ProductPromotionSupport pps = new ProductPromotionSupport(prod.getPromotion(), prod.getOriginalPrice());

        // 카드할인 할인가 정렬
        List<CardDiscountSupport> cdsList = pps.getCardDiscountSupportList();
        if (CollectionUtils.isNotEmpty(cdsList)) {
            List<CardDiscountSupport> sortedCdsList = cdsList.stream()
                    .sorted(comparing(CardDiscountSupport::getEstimatedDiscountPrice))
                    .collect(toList());
            pps.setCardDiscountSupportList(sortedCdsList);
        }

        return pps;
    }

    private boolean checkGdasPromotionExists(List<ProductWithRelevantInfoRVO> productList) {
        return productList.stream()
                .map(ProductWithRelevantInfoRVO::getPromotion)
                .anyMatch(promo -> StringUtils.equals(promo.getExistGdasPromotionYn(), YN_Y));
    }

    private PackproductRVO validateAndGetPackproduct(String pkprdId) {
        PackproductRVO ppm = getPackproduct(pkprdId);

        if (ppm == null) {
            log.debug("팩상품 데이터가 존재하지 않습니다. pkprdId: {}", pkprdId);
            return null;
        }

        SaleStatus saleStatus = ppm.getSaleStatus();
        List<ProductWithRelevantInfoRVO> productList = ppm.getProductList();

        if (saleStatus.equals(YOU_SHALL_NOT_PASS) || CollectionUtils.isEmpty(productList)) {
            log.debug("팩상품 판매 상태가 유효하지 않습니다. pkprdId: {}, status: {}", pkprdId, saleStatus);
            return null;
        }

        if (!ppm.isDelegateExist()) {
            log.debug("팩상품 대표상품이 존재하지 않습니다. pkprdId: {}", pkprdId);
            return null;
        }

        return ppm;
    }

    private PackproductRVO adjustProductData(PackproductRVO ppm, PackproductRVO pd) {
        try {
            ProductCommonPresentation.adjustProduct(ppm.getPoop(), ProductQueryType.PRODUCT_OF_PACKPRODUCT);
            ppm.getProductList().forEach(prod ->
                    ProductCommonPresentation.adjustProduct(prod, ProductQueryType.PACKCOMPONENT)
            );
            pd = ProductCommonPresentation.cloneLimitedRVO(ppm);
            // setSaleStatusDescription 설정
            ppm.setSaleStatusDescription(ppm.getSaleStatus().getDescription());

        } catch (Exception e) {
            log.warn("상품 데이터 보정 중 오류 발생", e);
            throw new RuntimeException("상품 데이터 보정 실패", e);
        }
        return pd;
    }

    /**
     * 구좌 내 상품 좋아요 정보 업데이트
     * @param dspCrnMasterRVO
     */
    public void updateCrnProductWishRegistered(DspCrnMasterRVO dspCrnMasterRVO) {
        String cstId = StringUtils.defaultString(SessionUtil.getCstId(), "");
        if (StringUtils.isNotEmpty(cstId)) {
            // 1. 단일 상품 목록
            collectProductSummary(dspCrnMasterRVO.getPrdList())
                    .ifPresent(list -> updateProductCustInfo(cstId, list));

            // 2. 그룹 상품 목록
            collectGroupedProductSummary(dspCrnMasterRVO.getPrdGrpList())
                    .ifPresent(list -> updateProductCustInfo(cstId, list));

            // 3. 이미지 그룹 상품 목록
            collectGroupedProductSummary(dspCrnMasterRVO.getImgPrdGrpList())
                    .ifPresent(list -> updateProductCustInfo(cstId, list));
        }
    }

    private Optional<List<ProductSummaryRVO>> collectProductSummary(List<DpPageCnrPrdRVO> prdList) {
        if (CollectionUtils.isEmpty(prdList)) return Optional.empty();
        return Optional.of(
                prdList.stream()
                        .map(DpPageCnrPrdRVO::getPrdSummary)
                        .collect(Collectors.toList())
        );
    }

    private Optional<List<ProductSummaryRVO>> collectGroupedProductSummary(List<? extends DpPageCrnPrdGrpRVO> prdGroupList) {
        if (CollectionUtils.isEmpty(prdGroupList)) return Optional.empty();

        return Optional.of(
                prdGroupList.stream()
                        .filter(grp -> CollectionUtils.isNotEmpty(grp.getPrdList()))
                        .flatMap(grp -> grp.getPrdList().stream())
                        .map(DpPageCnrPrdRVO::getPrdSummary)
                        .collect(Collectors.toList())
        );
    }

    /**
     * TV쇼핑 상품 좋아요 정보 업데이트
     * @param rvos
     */
    public void updateTvShoppingProductWishRegistered(List<TvshoppingScheduleWithProductRVO> rvos) {
        String cstId = StringUtils.defaultString(SessionUtil.getCstId(), "");
        if (StringUtils.isNotEmpty(cstId)) {
            if(CollectionUtils.isNotEmpty(rvos)) {
                rvos.forEach((rvo) -> {
                    List<ProductSummaryRVO> productList = rvo.getProductList();
                    if (CollectionUtils.isNotEmpty(productList)) {
                        updateProductCustInfo(cstId, productList);
                    }
                });
            }
        }
    }


    /**
     * PGM 상품 좋아요 정보 업데이트
     * @param rvos
     */
    public void updatePgmProductWishRegistered(List<DspPgmRVO> rvos) {
        String cstId = StringUtils.defaultString(SessionUtil.getCstId(), "");
        if (StringUtils.isNotEmpty(cstId)) {
            if(CollectionUtils.isNotEmpty(rvos)) {
                rvos.forEach((rvo) -> {
                    List<RvwProductRVO> productList = rvo.getPgmProductList();
                    if (CollectionUtils.isNotEmpty(productList)) {
                        updateRvwProductCustInfo(cstId, productList);
                    }
                });
            }
        }
    }

}
