/**
 * [KShopping] version [1.0.0]
 *
 *  Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 *  This is a proprietary software of kth corp, and you may not use this file except in
 *  compliance with license agreement with kth corp. Any redistribution or use of this
 *  software, with or without modification shall be strictly prohibited without prior written
 *  approval of kth corp, and the copyright notice above does not evidence any actual or
 *  intended publication of such software.
 *
 */
package com.kth.nkshop.emc.dsp.web.service.impl;

import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_004;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_005;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_006;
import static com.kth.nkshop.emc.common.util.CodeConstants.ORD_MDA_CD_MOB;
import static com.kth.nkshop.emc.common.util.CodeConstants.ORD_MDA_CD_WEB;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_61;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_65;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;
import static java.util.stream.Collectors.toList;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PromotionSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerTargetRVO;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;

/**
 * EC/MC 컨트롤러용 공통 메서드 모음.
 *
 * @author removealot
 * @since 2019. 5. 3.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 5. 3.  removealot  최초 생성
 * </pre>
 */
@Component
@Slf4j
public class DisplayCommonPresentation {
    /** VOD 호스트 */
    private static String vodHost;
    /** TOBE 이미지 호스트 */
    private static String imageHost;
    /** ASIS 이미지 호스트 */
    private static String asisImageHost;
    
    /** 상품 수식어유형값 : 머릿말 */
    private static final String MDFR_CLSF_VAL_PRE = "PRE";
    /** 상품 수식어유형값 : 꼬릿말 */
    private static final String MDFR_CLSF_VAL_AFT = "AFT";
    
    private final static Logger LOG = LoggerFactory.getLogger(DisplayCommonPresentation.class);
    
    @Value("${vod.product.root.path}")
    private void setVodHost(String vodHost) {
        DisplayCommonPresentation.vodHost = vodHost+"/skytshop";
    }
    
    @Value("${img.root.path[0]}") // TODO removealot: [0] 이거 빼야 하는데 에러나서 일단 넣어둠. 안책임한테 확인할 것
    private void setImageHost(String imageHost) {
        DisplayCommonPresentation.imageHost = imageHost;
    }
    
    @Value("${img.root.asis.domain}")
    private void setAsisImageHost(String asisImageHost) {
        DisplayCommonPresentation.asisImageHost = asisImageHost;
    }
    
    /**
     * 주문매체, 판매매체 체크
     * @author goldfish
     * @since 2019. 10. 16.
     * @param productList
     */
    public static List<ProductSummaryRVO> displayPrdListMediaCheck(String expoMdaTpCd, List<ProductSummaryRVO> productList) {
        List<ProductSummaryRVO> tempList = new ArrayList<ProductSummaryRVO>();
        if(productList != null && productList.size() > 0) {
            
            for(ProductSummaryRVO ele : productList) {
                List<String> ordMdaTpCdList = new ArrayList<>();
                List<String> slMdaTpCdList = new ArrayList<>();
                if(ele.getOrdMdaTpCdVal() != null && ele.getOrdMdaTpCdVal().length() > 0) {
                    ordMdaTpCdList = Arrays.asList(ele.getOrdMdaTpCdVal().split("\\|"));
                }
                if(ele.getSlMdaTpCdVal() != null && ele.getSlMdaTpCdVal().length() > 0) {
                    slMdaTpCdList = Arrays.asList(ele.getSlMdaTpCdVal().split("\\|"));
                }
                
                if(ele.getWhlOrdMdaYn().equals(YN_Y)) {         //전체 주문매체
                    if(ele.getWhlSlMdaYn().equals(YN_Y)) {      //&& 전체 판매매체
                        tempList.add(ele);
                        continue;
                    }else {                                     //전체 주문매체 && !전체 판매매체
                        switch (expoMdaTpCd) {
                        case EXPO_MDA_TP_CD_004:
                            if(slMdaTpCdList.contains(SL_MDA_TP_CD_61)) {
                                tempList.add(ele);
                            }   
                            break;
                        case EXPO_MDA_TP_CD_005:
                        case EXPO_MDA_TP_CD_006:
                            if(slMdaTpCdList.contains(SL_MDA_TP_CD_65)) {
                                tempList.add(ele);
                            }
                            break;
                        default:
                            break;
                        }
                        continue;
                    }
                }else {                                         //!전체 주문매체
                    if(ele.getWhlSlMdaYn().equals(YN_Y)) {      //&& 전체 판매매체
                        switch (expoMdaTpCd) {
                        case EXPO_MDA_TP_CD_004:
                            if(ordMdaTpCdList.contains(ORD_MDA_CD_WEB)) {
                                tempList.add(ele);
                            }   
                            break;
                        case EXPO_MDA_TP_CD_005:
                        case EXPO_MDA_TP_CD_006:
                            if(ordMdaTpCdList.contains(ORD_MDA_CD_MOB)) {
                                tempList.add(ele);
                            }
                            break;
                        default:
                            break;
                        }
                        continue;
                    }else {                                     //!전체 주문매체  && !전체 판매매체
                        switch (expoMdaTpCd) {
                        case EXPO_MDA_TP_CD_004:
                            if(ordMdaTpCdList.contains(ORD_MDA_CD_WEB) && slMdaTpCdList.contains(SL_MDA_TP_CD_61)) {
                                tempList.add(ele);
                            }   
                            break;
                        case EXPO_MDA_TP_CD_005:
                        case EXPO_MDA_TP_CD_006:
                            if(ordMdaTpCdList.contains(ORD_MDA_CD_MOB) && slMdaTpCdList.contains(SL_MDA_TP_CD_65)) {
                                tempList.add(ele);
                            }
                            break;
                        default:
                            break;
                        }
                    }
                    continue;
                }
            }
        }
        return tempList;
    }
    
    public static List<ProductSummaryRVO> displayPrdListRectImgCheck(List<ProductSummaryRVO> productList, long dpCnt) {
        List<ProductSummaryRVO> tempList = new ArrayList<ProductSummaryRVO>();
        int totCnt = 0;
        
        for(ProductSummaryRVO ele : productList) {
            if(StringUtil.isNotEmpty(ele.getRectPrdImgFlNm())) {
                LOG.info("displayPrdListRectImgCheck=> prdId : "+ele.getPrdId()+" prdNm: "+ ele.getPrdNm() +" imgFlNm : "+ele.getRectPrdImgFlNm() +" dpCnt : "+dpCnt);
                if(totCnt >= dpCnt) {
                    break;
                }
                ele.setCtntTpcNm(StringUtil.unEscapeString(ele.getCtntTpcNm()));
                tempList.add(ele);
                totCnt++;
            }else {
                LOG.info("no imgFlNm prd=> prdId : "+ele.getPrdId()+" prdNm: "+ ele.getPrdNm() +" imgFlNm : "+ele.getRectPrdImgFlNm() +" totCnt : "+totCnt);
            }
        }
        return tempList;
    }
    
    
    
    public static List<ProductSummaryRVO> dpCntCheck(DisplayCornerTargetRVO productList, long dpCnt) {
        int totCnt = 0;
        //if("main".equals(flag)) {
            List<ProductSummaryRVO> tempList = new ArrayList<ProductSummaryRVO>();
            for(ProductSummaryRVO ele : productList.getProducts()) {
                //LOG.info("dpCntCheck=> prdId : "+ele.getPrdId()+" prdNm: "+ ele.getPrdNm() +" imgFlNm : "+ele.getRectPrdImgFlNm() );
                //LOG.info("dpCntCheck=> totCnt : "+totCnt+" dpCnt: "+ dpCnt);
                if(totCnt >= dpCnt) {
                    break;
                }
                tempList.add(ele);
                totCnt++;
            }
            return tempList;
        //}
    }
    
    public static List<ProductSummaryRVO> dpBadgeCheck(DisplayCornerTargetRVO productList, int dpBadgeCnt) {
        return dpBadgeCheck(productList.getProducts(), dpBadgeCnt);
    }

    public static List<ProductSummaryRVO> dpBadgeCheck(List<ProductSummaryRVO> productList, int dpBadgeCnt) {
        return CollectionUtils.isEmpty(productList)
                ? productList
                : productList.stream().map(prod -> dpBadgeCheck(prod, dpBadgeCnt)).collect(toList());
    }
    
    /* 구좌별 노출 뱃지 개수 조건 체크 및 계산
     * 배지노출 우선순위 1.TV상품 2.무이자 3.적립금 4.즉시할인 5.청구할인 6.무료배송 7.쿠폰
     * ex) 노출뱃수 개수(dpBadgeCnt) == 1
     *     TV상품이 노출되는 경우 -> TV상품 뱃지 노출
     *     이외의 뱃지가 노출되는 코드값은 모두 비노출 조건값으로 강제 변경함 
     */
    // TODO 정리 필요. 상품 정보를 변경하기 때문에 이후 처리 과정에서 참조하는 경우 오류가 발생할 수 있음
    // 2021.09.28 순서변경 : 1.TV상품 2.적립금 3.청구할인 4.쿠폰 5.무료배송 6.무이자 7.즉시할인  
    // 2023.06.19 순서변경 : 1.TV상품 2.적립금 3.청구할인 4.무료배송 5.무이자 6.쿠폰 7.즉시할인
    public static ProductSummaryRVO dpBadgeCheck(ProductSummaryRVO product, int dpBadgeCnt) {

        try {
            BigDecimal zero = BigDecimal.ZERO;
            BigDecimal one  = BigDecimal.ONE;
            PromotionSummaryRVO promo = product.getPromotionSummary();
     
            int dpTotCnt = 0;
            
            HttpServletRequest req  = CommonUtil.getHttpServletRequest();
            String deviceType       = DeviceUtil.getDeviceDetail(req); // EC, MC, IOS, ANDROID
            
            // 1. TV상품 : 노출조건 product.srcngMdaTpCd eq '01'
            if("01".equals(product.getSrcngMdaTpCd())){
                if(dpBadgeCnt > dpTotCnt) {
                    dpTotCnt++;
                }else {
                    product.setSrcngMdaTpCd("");
                }
            }
            // 2. 적립금 : 노출조건 product.promotionSummary.mcPnMaxSvngAmt > 0
            if ( promo.getIosPnMaxSvngAmt().compareTo(zero) > 0 || promo.getAndrdPnMaxSvngAmt().compareTo(zero) > 0 || promo.getMcPnMaxSvngAmt().compareTo(zero) > 0) {
                if(dpBadgeCnt > dpTotCnt) {
                	if(CodeConstants.IOS.equals(deviceType) && promo.getIosPnMaxSvngAmt().compareTo(zero) > 0) {
                        dpTotCnt++;
                    }else if(CodeConstants.ANDROID.equals(deviceType) && promo.getAndrdPnMaxSvngAmt().compareTo(zero) > 0) {
                        dpTotCnt++;
                    }else if(CodeConstants.MC.equals(deviceType) && promo.getMcPnMaxSvngAmt().compareTo(zero) > 0) {
                        dpTotCnt++;
                    }
                }else {
                    //IOS, Android, web이 가격이 서로 다를수 있으니 각각 처리해준다.
                    if(promo.getIosPnMaxSvngAmt().compareTo(zero) > 0) {
                        promo.setIosPnMaxSvngAmt(zero);
                    }
                    if(promo.getAndrdPnMaxSvngAmt().compareTo(zero) > 0) {
                        promo.setAndrdPnMaxSvngAmt(zero);
                    }
                    if(promo.getMcPnMaxSvngAmt().compareTo(zero) > 0) {
                        promo.setMcPnMaxSvngAmt(zero);
                    }
                }
            }
            // 3. 청구할인 : 노출조건 product.promotionSummary.mcAllCardEventTpCd eq '30'
            if ( "30".equals(promo.getIosAllCardEventTpCd()) || "30".equals(promo.getAndrdAllCardEventTpCd()) || "30".equals(promo.getMcAllCardEventTpCd())) {
            	String allianceCode = CommonUtil.getCookie(req, SessionUtil.ALLIANCECODE);
            	if (StringUtils.isNotEmpty(allianceCode) && !CodeConstants.CARD_CODE_BC.equals(promo.getMcCardId())) {
                	if("30".equals(promo.getIosAllCardEventTpCd())) {
                        promo.setIosAllCardEventTpCd("");
                    }
                    if("30".equals(promo.getAndrdAllCardEventTpCd())) {
                        promo.setAndrdAllCardEventTpCd("");
                    }
                    if("30".equals(promo.getMcAllCardEventTpCd())) {
                        promo.setMcAllCardEventTpCd("");
                    }
                } else {
                	if(dpBadgeCnt > dpTotCnt) {
                        if(CodeConstants.IOS.equals(deviceType) && "30".equals(promo.getIosAllCardEventTpCd())) {
                            dpTotCnt++;
                        }else if(CodeConstants.ANDROID.equals(deviceType) && "30".equals(promo.getAndrdAllCardEventTpCd())) {
                            dpTotCnt++;
                        }else if(CodeConstants.MC.equals(deviceType) && "30".equals(promo.getMcAllCardEventTpCd())) {
                            dpTotCnt++;
                        }
                    }else {
                        if("30".equals(promo.getIosAllCardEventTpCd())) {
                            promo.setIosAllCardEventTpCd("");
                        }
                        if("30".equals(promo.getAndrdAllCardEventTpCd())) {
                            promo.setAndrdAllCardEventTpCd("");
                        }
                        if("30".equals(promo.getMcAllCardEventTpCd())) {
                            promo.setMcAllCardEventTpCd("");
                        }
                    }
                }
            }
            // 5. 무료배송 : 노출조건 product.dlvf eq 0
            if (product.getDlvf().compareTo(zero) == 0) {
                if(dpBadgeCnt > dpTotCnt) {
                    dpTotCnt++;
                }else {
                    product.setDlvf(one);
                }
            }
            // 6. 무이자 : 노출조건 product.promotionSummary.mcLngtrIntfInttMms > 0 or product.promotionSummary.mcCardIntfInttMms > 0
            if (promo.getIosLngtrIntfInttMms() > 0 || promo.getAndrdLngtrIntfInttMms() > 0 || promo.getMcLngtrIntfInttMms() > 0
                || promo.getIosCardIntfInttMms() > 0 || promo.getAndrdCardIntfInttMms() > 0 ||promo.getMcCardIntfInttMms() > 0 ) {
                if(dpBadgeCnt > dpTotCnt) {
                    if(CodeConstants.IOS.equals(deviceType) && (promo.getIosLngtrIntfInttMms() > 0 || promo.getIosCardIntfInttMms() > 0 )) {
                        dpTotCnt++;
                    }else if(CodeConstants.ANDROID.equals(deviceType) && (promo.getAndrdLngtrIntfInttMms() > 0 || promo.getAndrdCardIntfInttMms() > 0 )) {
                        dpTotCnt++;
                    }else if(CodeConstants.MC.equals(deviceType) && (promo.getMcLngtrIntfInttMms() > 0 || promo.getMcCardIntfInttMms() > 0 )) {
                        dpTotCnt++;
                    }
                }else {
                    //IOS, Android, web이 가격이 서로 다를수 있으니 각각 처리해준다.
                    if(promo.getIosLngtrIntfInttMms() > 0 || promo.getIosCardIntfInttMms() > 0 ) {
                        promo.setIosLngtrIntfInttMms(0);
                        promo.setIosCardIntfInttMms(0);
                    }
                    if(promo.getAndrdLngtrIntfInttMms() > 0 || promo.getAndrdCardIntfInttMms() > 0 ) {
                        promo.setAndrdLngtrIntfInttMms(0);
                        promo.setAndrdCardIntfInttMms(0);
                    }
                    if(promo.getMcLngtrIntfInttMms() > 0  || promo.getMcCardIntfInttMms() > 0 ) {
                        promo.setMcLngtrIntfInttMms(0);
                        promo.setMcCardIntfInttMms(0);
                    }
                }
            }
            /* KSHOPSR-9523 [EMC] 무이자할부 정책 기준 변경 적용 노출 순서 변경 [tv상품 -> 적립금 -> 청구할인 -> 무료배송 -> 무이자 -> 쿠폰] */
            // 4. 쿠폰 : 노출조건  product.promotionSummary.mcCpnId != ''
            if ( !"".equals(StringUtil.makeSafe(promo.getIosCpnId())) || !"".equals(StringUtil.makeSafe(promo.getAndrdCpnId())) || !"".equals(StringUtil.makeSafe(promo.getMcCpnId())) ) {
                if(dpBadgeCnt > dpTotCnt) {
                    if(CodeConstants.IOS.equals(deviceType) && !"".equals(StringUtil.makeSafe(promo.getIosCpnId()))) {
                        dpTotCnt++;
                    }else if(CodeConstants.ANDROID.equals(deviceType) && !"".equals(StringUtil.makeSafe(promo.getAndrdCpnId()))) {
                        dpTotCnt++;
                    }else if(CodeConstants.MC.equals(deviceType) && !"".equals(StringUtil.makeSafe(promo.getMcCpnId()))) {
                        dpTotCnt++;
                    }
                }else {
                    //IOS, Android, web이 가격이 서로 다를수 있으니 각각 처리해준다.
                    if(!"".equals(StringUtil.makeSafe(promo.getIosCpnId()))) {
                        promo.setIosCpnId("");
                    }
                    if(!"".equals(StringUtil.makeSafe(promo.getAndrdCpnId()))) {
                        promo.setAndrdCpnId("");
                    }
                    if(!"".equals(StringUtil.makeSafe(promo.getMcCpnId()))) {
                        promo.setMcCpnId("");
                    }
                }
            }
            // 7. 즉시할인 : 노출조건 product.promotionSummary.mcAllCardEventTpCd eq '20'
            if ("20".equals(promo.getIosAllCardEventTpCd()) || "20".equals(promo.getAndrdAllCardEventTpCd()) || "20".equals(promo.getMcAllCardEventTpCd())) {
                if(dpBadgeCnt > dpTotCnt) {
                    if(CodeConstants.IOS.equals(deviceType) && "20".equals(promo.getIosAllCardEventTpCd())) {
                        dpTotCnt++;
                    }else if(CodeConstants.ANDROID.equals(deviceType) && "20".equals(promo.getAndrdAllCardEventTpCd())) {
                        dpTotCnt++;
                    }else if(CodeConstants.MC.equals(deviceType) && "20".equals(promo.getMcAllCardEventTpCd())) {
                        dpTotCnt++;
                    }
                }else {
                    //IOS, Android, web이 가격이 서로 다를수 있으니 각각 처리해준다.
                    if("20".equals(promo.getIosAllCardEventTpCd())) {
                        promo.setIosAllCardEventTpCd("");
                    }
                    if("20".equals(promo.getAndrdAllCardEventTpCd())) {
                        promo.setAndrdAllCardEventTpCd("");
                    }
                    if("20".equals(promo.getMcAllCardEventTpCd())) {
                        promo.setMcAllCardEventTpCd("");
                    }
                }
                
            }
        } catch (Exception e) {
            LOG.error("badge check error - product = " + product, e);
        }

        return product;
    }
    
}
