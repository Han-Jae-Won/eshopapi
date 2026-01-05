package com.kth.nkshop.emc.dsp.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryBannerRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryEmcRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryMainRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryMainSVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryMainTabInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoAddInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.GftsPopularBrndRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspCrnMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspPageRVO;
import com.kth.nkshop.emtc.domain.dsp.display.GnbRVO;
import com.kth.nkshop.emtc.domain.dsp.display.*;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanCmntRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanCmntSVO;
import com.kth.nkshop.emtc.domain.dsp.search.BuzzniRecommendRVO;
import com.kth.nkshop.emtc.domain.dsp.search.ProductSearchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.ProductSearchSVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface DisplayEMCService {
    List<GnbRVO> getGnbList(String dmTpCd, String deviceTp) throws RestException;
    List<GnbRVO> getGnbInfo(GnbSVO gnbSVO) throws RestException;
    RestResponse<DspPageRVO> getDspPageInfo(String dpPageId,String deviceTp, String from, String clntIp) throws RestException;
    RestResponse<DspCrnMasterRVO> getCrnInfo(String dpPageCrnId, String deviceTp, String allCoId, String from, Boolean broadcastRefresh) throws RestException;
    RestResponse<DspCrnMasterRVO> getPreviewCrnDetailInfo(String dpPageCrnId) throws RestException;

    DisplayCategoryMainTabInfoRVO categoryMainTabInfo(HttpServletRequest request, DisplayCategoryMainSVO displayCategoryMainSVO) throws RestException;
    List<ProductSummaryRVO> getRankingProductSummary(HttpServletRequest request, DisplayCategoryMainSVO displayCategoryMainSVO) throws RestException;
    List<CommInfoAddInfoRVO> getCategoryMainBannerList() throws RestException;

    DisplayCategoryEmcRVO displayCategoryTemplate(HttpServletRequest request, DisplayTemplateSVO templateSvo) throws RestException;
    List<DisplayCategoryBannerRVO> getCategoryBannerList(String deviceTp, DisplayTemplateSVO templateSVO) throws RestException;
    PagingVO<ProductSummaryRVO> getBestProductSummary(HttpServletRequest request, DisplayTemplateSVO templateSvo) throws RestException;
    ProductSearchRVO buzzniSearch(String ctgrCdId, SearchSVO searchSvo, ProductSearchSVO buzzniSearchSvo, HttpServletRequest request);

    List<DspPgmRVO> getCrnPgmDetail(DspPgmSVO dspPgmSVO, String deviceTp) throws RestException;

    PagingVO<RvwSpecialplanCmntRVO> getPgmRvwList(RvwSpecialplanCmntSVO rvwSpecialplanCmntSVO) throws RestException;

    List<GftsPopularBrndRVO> getGiftshowPopularBrandList() throws RestException;

    List<GftsPopularBrndRVO> getGiftshowBrandInfoList(String ctgrCdId) throws RestException;

    PagingVO<ProductSummaryRVO> getCrnBestProductSummary(HttpServletRequest request, DisplayTemplateSVO templateSvo) throws RestException;

    RestResponse<DspBroadcastRVO> getBroadCastInfo(DspBroadcastSVO dspBroadcastSVO, String deviceTp, Boolean broadcastRefresh) throws RestException;

    RestResponse<BuzzniRecommendRVO> getBuzzniRecommendProductList(ProductSearchSVO svo) throws RestException;

    void cachePutAllCategoryMethods() throws RestException;
}
