package com.kth.nkshop.emc.dsp.web.service.impl;

import com.kth.nkshop.emc.common.exception.CustomException;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.datacache.web.cst.RecentProductMgmt;
import com.kth.nkshop.emc.dsp.web.service.RecentProductService;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.RecentProductSVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service("DspRecentProductServiceImpl")
@RequiredArgsConstructor
@Slf4j
public class RecentProductServiceImpl implements RecentProductService {
    final StaticUrlManager staticUrlManager;
    final DspData dspData;
    final DspApi dspApi;
    final RecentProductMgmt recentProductMgmt;

    public List<String> getRecentProduct(RecentProductSVO recentProductSVO) throws CustomException {
        List<String> resultList = new ArrayList<>();

        final Date today = new Date();

        try {
            List<String> recentProducts = recentProductMgmt.getRecentProductList(recentProductSVO);
            if (CollectionUtils.isNotEmpty(recentProducts)) {
                for(final String entry : recentProducts){
                    String[] entryToken = entry.split("\\|");       // "상품ID | 등록일시" 형태로 되어 있음
                    final String prdId = entryToken[0];
                    final String addedDate = entryToken[1];
                    final ProductSummaryRVO product = dspData.getProductSummaryInfo(prdId, StringUtils.isEmpty(recentProductSVO.getExpoMmrClsfCd()) ? "001" : recentProductSVO.getExpoMmrClsfCd(), recentProductSVO.getGradeExpoMmrClsfCd());
                    if(product == null) {
                        log.warn("상품[" + prdId + "/" + recentProductSVO.getExpoMmrClsfCd() + "] 요약 정보 없음");
                        continue;
                    }

                    String saleStatus = "";
                    if(product.getStockQty().intValue() == 0) {
                        saleStatus = "sold_out"; //매진
                    } else {
                        if (product.getSlStsCd().equals("11")) {
                            saleStatus = "end"; //판매중단
                        } else if (product.getSlStsCd().equals("19")) {
                            saleStatus = "sale_end"; //판매종료
                        } else if (! product.getWhlOrdMdaYn().equals("Y") && product.getOrdMdaTpCdVal().equals("61|62")) {
                            saleStatus = "end"; //판매중단
                        } else if (! product.getWhlSlMdaYn().equals("Y") && product.getSlMdaTpCdVal().equals("61|65")) {
                            saleStatus = "end"; //판매중단
                        } else if (product.getSlBgnDtm() == null || today.compareTo(product.getSlBgnDtm()) == -1) {
                            saleStatus = "end"; //판매중단
                        } else if ( product.getSlClDtm() == null && today.compareTo(product.getSlClDtm()) == 1) {
                            saleStatus = "end"; //판매중단
                        }
                    }

                    final java.math.BigDecimal ecLsDsnPc = product.getPriceSummary().getEcLsDsnPc();
                    final java.math.BigDecimal mcLsDsnPc = product.getPriceSummary().getMcLsDsnPc();
                    final java.math.BigDecimal andrdLsDsnPc = product.getPriceSummary().getAndrdLsDsnPc();
                    final java.math.BigDecimal iosLsDsnPc = product.getPriceSummary().getIosLsDsnPc();
                    final boolean hasEcLsDsnPc = ecLsDsnPc != null && ecLsDsnPc.intValue() > 0;
                    String imgUrl = staticUrlManager.urlImg(product.getPrdImgFlNm());

                    String price = "";
                    if(hasEcLsDsnPc){
                        price = "MC".equals(recentProductSVO.getDevice()) ? String.valueOf(mcLsDsnPc.intValue()) :
                                "ANDROID".equals(recentProductSVO.getDevice()) ? String.valueOf(andrdLsDsnPc.intValue()) :
                                        "IOS".equals(recentProductSVO.getDevice()) ? String.valueOf(iosLsDsnPc.intValue()) :
                                                String.valueOf(ecLsDsnPc.intValue());
                    }else{
                        price = "상담상품";
                    }
                    resultList.add(product.getDpPrdId()+"|"+addedDate+"|"+imgUrl+"|"+product.getPrdNm()+"|"+price+"|"+saleStatus);
                }
            }
        } catch (Exception e) {
            log.warn("최근 본 상품 조회 중 오류", e);
        }
        return resultList;
    }

    public List<String> getRecentProductNew(RecentProductSVO recentProductSVO) {
        List<String> resultList = new ArrayList<>();

        try{
            final  List<String> recentProducts = recentProductMgmt.getRecentProductListNew(recentProductSVO);
            if(CollectionUtils.isEmpty(recentProducts)){return resultList;}

            final Map<String, String> addedDateByPrdId = new LinkedHashMap<>();
            List<String> prdIdList = new ArrayList<>();
            for (final String entry : recentProducts) {
                if (entry == null) continue;
                final String[] token = entry.split("\\|");
                if (token.length > 1) {
                    final String prdId = token[0];
                    final String addedDate = token[1];
                    prdIdList.add(token[0]); // 상품번호 셋팅
                    addedDateByPrdId.putIfAbsent(prdId, addedDate);
                }
            }

            final List<ProductSummaryRVO> product = dspData.getProductSummaryInfoNew(prdIdList, StringUtils.isEmpty(recentProductSVO.getExpoMmrClsfCd()) ? "001" : recentProductSVO.getExpoMmrClsfCd(), recentProductSVO.getGradeExpoMmrClsfCd() );

            for(ProductSummaryRVO item : product){
                // 매체별 가격
                final java.math.BigDecimal ecLsDsnPc = item.getPriceSummary().getEcLsDsnPc();
                final java.math.BigDecimal mcLsDsnPc = item.getPriceSummary().getMcLsDsnPc();
                final java.math.BigDecimal andrdLsDsnPc = item.getPriceSummary().getAndrdLsDsnPc();
                final java.math.BigDecimal iosLsDsnPc = item.getPriceSummary().getIosLsDsnPc();

                // 매체별 할인율
                final java.math.BigDecimal ecDsnRt = item.getPriceSummary().getEcDsnRt();
                final java.math.BigDecimal mcDsnRt = item.getPriceSummary().getMcDsnRt();
                final java.math.BigDecimal andrdDsnRt = item.getPriceSummary().getAndrdDsnRt();
                final java.math.BigDecimal iosDsnRt = item.getPriceSummary().getIosDsnRt();

                // E 쿠폰 상품 가격
                final java.math.BigDecimal ecMktSlPc  = item.getPriceSummary().getEcMktSlPc();
                final java.math.BigDecimal mcMktSlPc  = item.getPriceSummary().getMcMktSlPc();
                final java.math.BigDecimal andrdMktSlPc  = item.getPriceSummary().getAndrdMktSlPc();
                final java.math.BigDecimal iosMktSlPc  = item.getPriceSummary().getIosMktSlPc();

                String shippingNoticeMsg = "";
                if(StringUtil.equals("N", item.getFreeDlvYn())){
                    shippingNoticeMsg = "배송비 별도";
                }else if(StringUtil.equals("Y", item.getInslDlvYn())){
                    shippingNoticeMsg = "설치비 별도";
                }

                final boolean hasEcLsDsnPc = ecLsDsnPc != null && ecLsDsnPc.intValue() > 0;
                String imgUrl = staticUrlManager.urlImg(item.getPrdImgFlNm());

                String discountRate = "";
                String price = "";
                String itgbPrdTpCd = item.getItgbPrdTpCd();

                if ("Y".equals(item.getEcpnPrdYn())) {
                    price = "MC".equals(recentProductSVO.getDevice()) ? String.valueOf(mcLsDsnPc.intValue()) :
                            "ANDROID".equals(recentProductSVO.getDevice()) ? String.valueOf(andrdLsDsnPc.intValue()) :
                                    "IOS".equals(recentProductSVO.getDevice()) ? String.valueOf(iosLsDsnPc.intValue()) :
                                            String.valueOf(ecLsDsnPc.intValue());
                    discountRate = "MC".equals(recentProductSVO.getDevice()) ? String.valueOf(mcDsnRt.intValue()) :
                            "ANDROID".equals(recentProductSVO.getDevice()) ? String.valueOf(andrdDsnRt.intValue()) :
                                    "IOS".equals(recentProductSVO.getDevice()) ? String.valueOf(iosDsnRt.intValue()) :
                                            String.valueOf(ecDsnRt.intValue());
                } else if (hasEcLsDsnPc && (StringUtil.equals("N", item.getEcpnPrdYn()) || StringUtils.isEmpty(item.getEcpnPrdYn()))) {
                    price = "MC".equals(recentProductSVO.getDevice()) ? String.valueOf(mcLsDsnPc.intValue()) :
                            "ANDROID".equals(recentProductSVO.getDevice()) ? String.valueOf(andrdLsDsnPc.intValue()) :
                                    "IOS".equals(recentProductSVO.getDevice()) ? String.valueOf(iosLsDsnPc.intValue()) :
                                            String.valueOf(ecLsDsnPc.intValue());
                    discountRate = "MC".equals(recentProductSVO.getDevice()) ? String.valueOf(mcDsnRt.intValue()) :
                            "ANDROID".equals(recentProductSVO.getDevice()) ? String.valueOf(andrdDsnRt.intValue()) :
                                    "IOS".equals(recentProductSVO.getDevice()) ? String.valueOf(iosDsnRt.intValue()) :
                                            String.valueOf(ecDsnRt.intValue());
                }

                final String addedDate = addedDateByPrdId.getOrDefault(
                        item.getPrdId(),
                        addedDateByPrdId.getOrDefault(item.getDpPrdId(), "")
                );

                String saleStatus = StringUtil.defaultString(item.getSaleStatus());
                resultList.add(
                        item.getDpPrdId()+"|"
                        + addedDate + "|"
                        + imgUrl +"|"
                        + item.getPrdNm() + "|"
                        + price + "|"
                        + saleStatus + "|"
                        + discountRate + "|"
                        + shippingNoticeMsg + "|"
                        + itgbPrdTpCd + "|"
                        + (StringUtil.isNull(item.getEcpnPrdYn()) ? "N" : item.getEcpnPrdYn()) + "|"
                        + item.getAdltPrdYn()
                );
            }
        } catch (Exception e) {
            log.warn("최근 본 상품 조회 중 오류", e);
        }
        return resultList;
    }

    public List<String> getNoUserRecentProductSummary(RecentProductSVO recentProductSVO) {
        List<String> resultList = new ArrayList<>();
        try {
            if (CollectionUtils.isNotEmpty(recentProductSVO.getRecentPrdId())) {

                final List<ProductSummaryRVO> product = dspData.getProductSummaryInfoNew(recentProductSVO.getRecentPrdId(), StringUtils.isEmpty(recentProductSVO.getExpoMmrClsfCd()) ? "001" : recentProductSVO.getExpoMmrClsfCd(), recentProductSVO.getGradeExpoMmrClsfCd() );

                for(ProductSummaryRVO item : product) {

                    // 매체별 가격
                    final java.math.BigDecimal ecLsDsnPc = item.getPriceSummary().getEcLsDsnPc();
                    final java.math.BigDecimal mcLsDsnPc = item.getPriceSummary().getMcLsDsnPc();
                    final java.math.BigDecimal andrdLsDsnPc = item.getPriceSummary().getAndrdLsDsnPc();
                    final java.math.BigDecimal iosLsDsnPc = item.getPriceSummary().getIosLsDsnPc();

                    // 매체별 할인율
                    final java.math.BigDecimal ecDsnRt = item.getPriceSummary().getEcDsnRt();
                    final java.math.BigDecimal mcDsnRt = item.getPriceSummary().getMcDsnRt();
                    final java.math.BigDecimal andrdDsnRt = item.getPriceSummary().getAndrdDsnRt();
                    final java.math.BigDecimal iosDsnRt = item.getPriceSummary().getIosDsnRt();

                    // E 쿠폰 상품 가격
                    final java.math.BigDecimal ecMktSlPc = item.getPriceSummary().getEcMktSlPc();
                    final java.math.BigDecimal mcMktSlPc = item.getPriceSummary().getMcMktSlPc();
                    final java.math.BigDecimal andrdMktSlPc = item.getPriceSummary().getAndrdMktSlPc();
                    final java.math.BigDecimal iosMktSlPc = item.getPriceSummary().getIosMktSlPc();

                    String shippingNoticeMsg = "";
                    if (StringUtil.equals("N", item.getFreeDlvYn())) {
                        shippingNoticeMsg = "배송비 별도";
                    } else if (StringUtil.equals("Y", item.getInslDlvYn())) {
                        shippingNoticeMsg = "설치비 별도";
                    }

                    final boolean hasEcLsDsnPc = ecLsDsnPc != null && ecLsDsnPc.intValue() > 0;
                    String imgUrl = staticUrlManager.urlImg(item.getPrdImgFlNm());

                    String discountRate = "";
                    String price = "";
                    String itgbPrdTpCd = item.getItgbPrdTpCd();

                    if ("Y".equals(item.getEcpnPrdYn())) {
                        price = "MC".equals(recentProductSVO.getDevice()) ? String.valueOf(mcLsDsnPc.intValue()) :
                                "ANDROID".equals(recentProductSVO.getDevice()) ? String.valueOf(andrdLsDsnPc.intValue()) :
                                        "IOS".equals(recentProductSVO.getDevice()) ? String.valueOf(iosLsDsnPc.intValue()) :
                                                String.valueOf(ecLsDsnPc.intValue());
                        discountRate = "MC".equals(recentProductSVO.getDevice()) ? String.valueOf(mcDsnRt.intValue()) :
                                "ANDROID".equals(recentProductSVO.getDevice()) ? String.valueOf(andrdDsnRt.intValue()) :
                                        "IOS".equals(recentProductSVO.getDevice()) ? String.valueOf(iosDsnRt.intValue()) :
                                                String.valueOf(ecDsnRt.intValue());
                    } else if (hasEcLsDsnPc && (StringUtil.equals("N", item.getEcpnPrdYn()) || StringUtils.isEmpty(item.getEcpnPrdYn()))) {
                        price = "MC".equals(recentProductSVO.getDevice()) ? String.valueOf(mcLsDsnPc.intValue()) :
                                "ANDROID".equals(recentProductSVO.getDevice()) ? String.valueOf(andrdLsDsnPc.intValue()) :
                                        "IOS".equals(recentProductSVO.getDevice()) ? String.valueOf(iosLsDsnPc.intValue()) :
                                                String.valueOf(ecLsDsnPc.intValue());
                        discountRate = "MC".equals(recentProductSVO.getDevice()) ? String.valueOf(mcDsnRt.intValue()) :
                                "ANDROID".equals(recentProductSVO.getDevice()) ? String.valueOf(andrdDsnRt.intValue()) :
                                        "IOS".equals(recentProductSVO.getDevice()) ? String.valueOf(iosDsnRt.intValue()) :
                                                String.valueOf(ecDsnRt.intValue());
                    }

                    String saleStatus = StringUtil.defaultString(item.getSaleStatus());
                    resultList.add(
                            item.getDpPrdId() + "|"
                            + recentProductSVO.getAddDate() + "|"
                            + imgUrl + "|"
                            + item.getPrdNm() + "|"
                            + price + "|"
                            + saleStatus + "|"
                            + discountRate + "|"
                            + shippingNoticeMsg + "|"
                            + itgbPrdTpCd  + "|"
                            + (StringUtil.isNull(item.getEcpnPrdYn()) ? "N" : item.getEcpnPrdYn()) + "|"
                            + item.getAdltPrdYn()
                    );
                }
            }
        } catch (Exception e) {
            log.warn("최근 본 상품 조회 중 오류", e);
        }
        return resultList;
    }
}
