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

package com.kth.nkshop.emtc.dsp.api.service.impl;

import static com.kth.nkshop.emc.common.util.CodeConstants.*;
import static java.util.stream.Collectors.toList;


import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.SearchAddrRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryProductSVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupAllRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupImageRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupSVO;
import com.kth.nkshop.emtc.domain.dsp.display.MainBannerRVO;
import com.kth.nkshop.emtc.domain.dsp.display.TimeDealRVO;
import com.kth.nkshop.emtc.domain.dsp.display.TimeDealSVO;
import com.kth.nkshop.emtc.domain.dsp.display.WishAndBasketProductRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlSVO;
import com.kth.nkshop.emtc.domain.dsp.product.BestProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.CategoryWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.CornerItemWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.PriceBestForGiftWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.product.TimeDealWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerBrandRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentListWIthoutTemplateSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerExpoRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerProductRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSpecialPlanRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlBrdSchdSecondListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlPrdRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlSchdInfoListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlSchdSecondListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.request.MlSchdListSVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.DisplayDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.CommInfoMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.DisplayMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.FCCMapper;
import com.kth.nkshop.emtc.dsp.api.service.BroadcastScheduleService;
import com.kth.nkshop.emtc.dsp.api.service.DisplayService;
import com.kth.nkshop.emtc.dsp.api.service.ProductService;
import com.kth.nkshop.emtc.dsp.api.service.SpecialplanService;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2018. 12. 19.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 19.    JoHyunChul        최초작성
 *      </pre>
 */

@Service
public class DisplayServiceImpl implements DisplayService {
	private static final Logger LOG = LoggerFactory.getLogger(DisplayServiceImpl.class);
	
    private static final String CRN_ITM_CLSF_PRD = "001";// 상품
    private static final String CRN_ITM_CLSF_SPDP = "002";// 기획전
    // "003": 이미지배너
    // "004": 텍스트배너
    private static final String CRN_ITM_CLSF_HTML = "005";// HTML
    private static final String CRN_ITM_CLSF_BEST = "006";// 베스트 상품
    private static final String CRN_ITM_CLSF_BRND = "007";// 없는데?
    
    private static final String CRN_ITM_CLSF_THEME = "008"; // 테마상품. 필요 없을수 있음.
    
    private static final String CRN_ITM_CLSF_TVSHOPPING = "010"; // TV쇼핑
    private static final String CRN_ITM_CLSF_RECOMMENDATION = "011"; // 추천
    private static final String CRN_ITM_CLSF_TIMEDEAL = "012"; // 타임딜
    private static final String CRN_ITM_CLSF_MOBILELIVE = "013"; // 모바일라이브

    private static final long MAIN_DP_CTGR_DEPTH = 4;

    @Value("${dsp.category.giftshow.root.ctgrCdId}")
    private String giftshowRootCtgrCdId;
    
    @Autowired
    ProductService productService;
    
    @Autowired
    SpecialplanService specialplanService;
    
    @Autowired
    private BroadcastScheduleService broadcastScheduleService;
    
    @Autowired
    DisplayDspDbMapper displayDspDbMapper;
    
    @Autowired
    DisplayMainDbMapper displayMainDbMapper;
    
    @Autowired
    CommInfoMainDbMapper commInfoMainDbMapper;
    
    @Value("${emtc.gateway.url}")
    private String emtcGWUrl;
    
    @Value("${api.mobilelive.url}")
    private String mlApiUrl;
    
    private String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));

    @Autowired
    private RestUtil restUtil;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Autowired
    private FCCMapper fccMapper;

    
    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getDisplayTemplate(com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO)
    */
    @Override
    public DisplayTemplateRVO getDisplayTemplate(DisplayTemplateSVO svo) throws RestException {
//        return displayDspDbMapper.getDisplayTemplate(svo);
        DisplayTemplateRVO templateRvo =  displayDspDbMapper.getCategoryTemplate(svo);
        
        if(null == templateRvo) {
            return null;
        }
        
        for(DisplayCornerRVO corner : templateRvo.getDisplayCornerList()) {
            for(DisplayCornerTargetRVO item : corner.getDisplayCornerTargetList()) {
                DisplayCornerContentSVO contentsSvo = new DisplayCornerContentSVO();
                contentsSvo.setTmplNo(corner.getTmplNo());
                contentsSvo.setDpCrnNo(corner.getDpCrnNo());
                contentsSvo.setDpCrnItmNo(item.getDpCrnItmNo());
                contentsSvo.setCrnItmClsfCd(item.getCrnItmClsfCd());
                contentsSvo.setCtgrCdId(svo.getCtgrCdId());
                contentsSvo.setItmDpCunt(item.getItmDpCunt());
                if(CRN_ITM_CLSF_PRD.equals(item.getCrnItmClsfCd())) {
                    List<String> productIds = displayDspDbMapper.getDisplayCornerContentIds(contentsSvo);
                    ProductSummarySVO productSvo = new ProductSummarySVO();
                    productSvo.setPrdIds(productIds);
                    List<ProductSummaryRVO> products = productService.getProductSummaryList(productSvo);
                    item.setProducts(products);
                } else if(CRN_ITM_CLSF_SPDP.equals(item.getCrnItmClsfCd())) {
                    List<String> specialplanIds = displayDspDbMapper.getDisplayCornerContentIds(contentsSvo);
                    if(!specialplanIds.isEmpty()) {
                        SpecialplanListSVO specialplanSvo = new SpecialplanListSVO();
                        specialplanSvo.setSpecialplanIds(specialplanIds);
                        List<SpecialplanListWithProductRVO> specialplanList = specialplanService.getSpecialplanListWithProducts(specialplanSvo);
                        item.setSpecialPlans(specialplanList);
                    }
                } else {
                    List<DisplayCornerContentRVO> contents = displayDspDbMapper.getDisplayCornerContentList(contentsSvo);
                    item.setContents(contents);
                }
            }
        }
        //사용안함
        return templateRvo;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getDisplayCorner(com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSVO)
     */
    @Override
    public DisplayCornerRVO getDisplayCorner(DisplayCornerSVO svo) throws RestException {
//        return displayDspDbMapper.getDisplayCorner(svo);
//        return displayMainDbMapper.getDisplayCorner(svo);
    	return null;
        //DisplayTestController
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getDisplayCornerContentList(com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO)
     */
    @Override
    public PagingVO<DisplayCornerContentRVO> getDisplayCornerContentList(DisplayCornerContentSVO svo) throws RestException {
        if(CRN_ITM_CLSF_PRD.equals(svo.getCrnItmClsfCd()) 
                || CRN_ITM_CLSF_SPDP.equals(svo.getCrnItmClsfCd()) 
                || CRN_ITM_CLSF_BRND.equals(svo.getCrnItmClsfCd())) {
            
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "요청하신 구좌아이템유형은 다른 API를 이용해주세요.");
        }
        
//        PagingVO<DisplayCornerContentRVO> pagingVo = new PagingVO<>(svo, displayMainDbMapper.getDisplayCornerContentListTotalCnt(svo));
//        pagingVo.setList(displayMainDbMapper.getDisplayCornerContentList(svo));
//        return pagingVo;
        return null;
        //DisplayTestController
    }

    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getDisplayCornerProductList(com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO)
     */
    @Override
    public PagingVO<DisplayCornerProductRVO> getDisplayCornerProductList(DisplayCornerContentSVO svo) throws RestException {
//        PagingVO<DisplayCornerProductRVO> pagingVo = new PagingVO<>(svo, displayMainDbMapper.getDisplayCornerProductListTotalCnt(svo));
//        List<DisplayCornerProductRVO> rvoList = displayMainDbMapper.getDisplayCornerProductList(svo);
        
        // 할인가격세팅
        /*
        for(DisplayCornerProductRVO rvo : rvoList) {
            ProductPriceChangeRVO priceRvo = new ProductPriceChangeRVO();
            priceRvo.setPrsPc(rvo.getPrsPc());
            priceRvo.setPrsVatAmt(rvo.getPrsVatAmt());
            priceRvo.setSlPc(rvo.getSlPc());
            priceRvo.setSlVatAmt(rvo.getSlVatAmt());
            priceRvo.setArsDsnAmt(rvo.getArsDsnAmt());
            priceRvo.setLmsmDsnAmt(rvo.getLmsmDsnAmt());
            
            EventOfferSVO eventOfferSvo = new EventOfferSVO();
            eventOfferSvo.setPrdId(rvo.getPrdId());
            eventOfferSvo.setExpoListYn("Y");
            eventOfferSvo.setArsYn("N");
            
            long resultPrice = productService.calculateDiscountPrice(priceRvo, eventOfferSvo).getResultPrice();
            rvo.setDspPc(resultPrice);
        }
        */
        
//        pagingVo.setList(rvoList);
//        return pagingVo;
        return null;
        //webcontroller없음(apicontroller-/getDpPrd)
    }
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getDisplayCornerSpecialPlanList(com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO)
     */
    @Override
    public PagingVO<DisplayCornerSpecialPlanRVO> getDisplayCornerSpecialPlanList(DisplayCornerContentSVO svo) throws RestException {
        if(!CRN_ITM_CLSF_SPDP.equals(svo.getCrnItmClsfCd())) {
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "구좌아이템유형이 기획전이 아닙니다.");
        }

//        PagingVO<DisplayCornerSpecialPlanRVO> pagingVo = new PagingVO<>(svo, displayMainDbMapper.getDisplayCornerSpecialPlanListTotalCnt(svo));
//        pagingVo.setList(displayMainDbMapper.getDisplayCornerSpecialPlanList(svo));
//        return pagingVo;
        return null;
        //DisplayTestController
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getDIsplayCornerBrandList(com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO)
     */
    @Override
    public PagingVO<DisplayCornerBrandRVO> getDIsplayCornerBrandList(DisplayCornerContentSVO svo) throws RestException {
        if(!CRN_ITM_CLSF_BRND.equals(svo.getCrnItmClsfCd())) {
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "구좌아이템유형이 브랜드가 아닙니다.");
        }
        
//        PagingVO<DisplayCornerBrandRVO> pagingVo = new PagingVO<>(svo, displayMainDbMapper.getDIsplayCornerBrandListTotalCnt(svo));
//        pagingVo.setList(displayMainDbMapper.getDIsplayCornerBrandList(svo));
//        return pagingVo;
        return null;
        //DisplayTestController
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getAllLevelDisplayCategoryList(com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO)
     */
    @Override
    public List<DisplayCategoryRVO> getAllLevelDisplayCategoryList(DisplayCategorySVO svo) {
        svo.setCtgrDepthDg(MAIN_DP_CTGR_DEPTH);
        return displayMainDbMapper.getAllLevelDisplayCategoryList(svo);
        //return displayDspDbMapper.getAllLevelDisplayCategoryList(svo);
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getRootDisplayCategoryList(com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO)
     */
    @Override
    public List<DisplayCategoryRVO> getRootDisplayCategoryList(DisplayCategorySVO svo) {
        return displayMainDbMapper.getRootDisplayCategoryList(svo, giftshowRootCtgrCdId);
    }
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getDisplayCategoryWithChild(com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO)
     */
    @Override
    public DisplayCategoryRVO getDisplayCategoryWithChild(DisplayCategorySVO svo) {
    	DisplayCategoryRVO category = new DisplayCategoryRVO();
        category = displayDspDbMapper.getDisplayCategoryInfo(svo);
        svo.setUseYn(YN_Y);
        svo.setDpYn(YN_Y);
        svo.setLwstCtgrYn(category.getLwstCtgrYn());
        List<DisplayCategoryRVO> childCategoryList = displayDspDbMapper.getChildDisplayCategoryList(svo);
        category.setChildList(childCategoryList);
        
        return category;
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getChildDisplayCategoryList(com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO)
     */
    @Override
    public List<DisplayCategoryRVO> getChildDisplayCategoryList(DisplayCategorySVO svo) {
    	return displayDspDbMapper.getChildDisplayCategoryList(svo);
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getDisplayCategoryProductList(com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryProductSVO)
     */
    @Override
    public PagingVO<ProductSummaryRVO> getDisplayCategoryProductList(DisplayCategoryProductSVO svo)  throws RestException {
//      List<String> productIds = displayDspDbMapper.getDisplayCategoryProductList(svo);
    	
    	svo.setExpoMmrClsfCd(StringUtil.isEmpty(svo.getExpoMmrClsfCd()) ? EXPO_MMR_CLSF_CD_001 : svo.getExpoMmrClsfCd());
        PagingVO<ProductSummaryRVO> products = new PagingVO<>(svo, displayDspDbMapper.getDisplayCategoryProductListTotalCnt(svo));
        
        CategoryWithProductSVO categorySvo = new CategoryWithProductSVO();
        categorySvo.setCtgrCdId(svo.getCtgrCdId());
        categorySvo.setCstId(svo.getCstId());
        categorySvo.setExpoMmrClsfCd(svo.getSessionCstClsfCd());
        categorySvo.setSrcngMdaTpCd(svo.getSrcngMdaTpCd());
        // set paging value
        if(svo.getCurrentPage() != 0) {
        	categorySvo.setCurrentPage(svo.getCurrentPage());
        } else {
        	categorySvo.setCurrentPage(1);
        }
        categorySvo.setRowsPerList(svo.getRowsPerList());
        categorySvo.setRowsPerPage(10);
        categorySvo.setPrdListType("category");
        List<ProductSummaryRVO> productList = productService.getCategoryProductSummaryList(categorySvo);
        products.setList(productList);
//        if(!productIds.isEmpty()) {
//            ProductSummarySVO productSvo = new ProductSummarySVO();
//            productSvo.setCstId(svo.getCstId());
//            productSvo.setExpoMmrClsfCd(svo.getSessionCstClsfCd());
//            productSvo.setPrdIds(productIds);
//            
//            products = productService.getProductSummaryList(productSvo);
//        }   
        return products;
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getDisplayCategoryProductList(com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryProductSVO)
     */
    @Override
    public PagingVO<ProductSummaryRVO> getDisplayCategoryTvProductList(DisplayCategoryProductSVO svo)  throws RestException {
//        List<String> productIds = displayDspDbMapper.getDisplayCategoryProductList(svo);
//        List<ProductSummaryRVO> products = new ArrayList<>();
//        
//        if(!productIds.isEmpty()) {
//            ProductSummarySVO productSvo = new ProductSummarySVO();
//            productSvo.setCstId(svo.getCstId());
//            productSvo.setExpoMmrClsfCd(svo.getSessionCstClsfCd());
//            productSvo.setPrdIds(productIds);
//            
//            products = productService.getProductSummaryList(productSvo);
//        }
//        
//        PagingVO<ProductSummaryRVO> pagingVo = new PagingVO<>(svo, displayDspDbMapper.getDisplayCategoryProductListTotalCnt(svo));
//        pagingVo.setList(products);
    	svo.setExpoMmrClsfCd(StringUtil.isEmpty(svo.getExpoMmrClsfCd()) ? EXPO_MMR_CLSF_CD_001 : svo.getExpoMmrClsfCd());
        PagingVO<ProductSummaryRVO> products = new PagingVO<>(svo, displayDspDbMapper.getDisplayCategoryProductListTotalCnt(svo));
        
        CategoryWithProductSVO categorySvo = new CategoryWithProductSVO();
        categorySvo.setCtgrCdId(svo.getCtgrCdId());
        categorySvo.setCstId(svo.getCstId());
        categorySvo.setExpoMmrClsfCd(svo.getSessionCstClsfCd());
        categorySvo.setSrcngMdaTpCd(svo.getSrcngMdaTpCd());
        // set paging value
        if(svo.getCurrentPage() != 0) {
        	categorySvo.setCurrentPage(svo.getCurrentPage());
        } else {
        	categorySvo.setCurrentPage(1);
        }
        categorySvo.setRowsPerList(svo.getRowsPerList());
        categorySvo.setRowsPerPage(10);
        categorySvo.setPrdListType("category");
        List<ProductSummaryRVO> productList = productService.getCategoryProductSummaryList(categorySvo);
        products.setList(productList);
        
        return products;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getShortUrl(com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlSVO)
     */
    @Override
    @SuppressWarnings({"unchecked"})
    public ShortUrlRVO getShortUrl(ShortUrlSVO shortUrlSVO) throws RestException {
        ShortUrlRVO shortUrlRVO = new ShortUrlRVO();

        /*Random random = new Random();
        boolean isNaverOrNot = random.nextBoolean();
        
        if(shortUrlSVO.getTarget() != null && shortUrlSVO.getTarget().equals("NAVER")) {
            isNaverOrNot = true;
        }else if(shortUrlSVO.getTarget() != null && shortUrlSVO.getTarget().equals("FIREBASE")) {
            isNaverOrNot = false;
        }
        
        isNaverOrNot = true;
        
        RestResponse<SearchAddrRVO> responseResult = new RestResponse<SearchAddrRVO>();
        
        if(isNaverOrNot) {
            responseResult =  (RestResponse<SearchAddrRVO>) restUtil.sendPOSTRestFul(
                emtcGWUrl + "/display/getShortUrlNaver", shortUrlSVO, RestResponse.class,
                restUtil.getHeader()).getBody();
        }else {
            responseResult =  (RestResponse<SearchAddrRVO>) restUtil.sendPOSTRestFul(
                    emtcGWUrl + "/display/getShortUrlFirebase", shortUrlSVO, RestResponse.class,
                    restUtil.getHeader()).getBody();
        }*/
        
        RestResponse<SearchAddrRVO> responseResult =  (RestResponse<SearchAddrRVO>) restUtil.sendPOSTRestFul(
                emtcGWUrl + "/display/getShortUrl", shortUrlSVO, RestResponse.class,
                restUtil.getHeader()).getBody();
        
        if(responseResult.getResultCode().equals(HttpStatus.OK.toString())) {
            shortUrlRVO = objectMapper.convertValue(responseResult.getData(), ShortUrlRVO.class);
        }else {
            throw new RestException(responseResult.getResultCode(), responseResult.getResultMessage());
        }
        
        return shortUrlRVO;
    }

     /** 
     * 대카테고리 조회페이지로 노출할 템플릿 및 하위데이터들을 조회한다. 
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getCategoryTemplate(DisplayTemplateSVO)
     */
    @Override
    @SuppressWarnings({"unchecked"})
    public DisplayTemplateRVO getCategoryTemplate(DisplayTemplateSVO templateSvo) throws RestException {
        DisplayTemplateRVO templateRvo = displayDspDbMapper.getCategoryTemplate(templateSvo);
        
        if(templateRvo != null) {
        	if(templateRvo.getTmplNo().equals("62")) {
        		LOG.debug(templateRvo.getTmplNm() + " 진입");
        	}
	        for(DisplayCornerRVO corner : templateRvo.getDisplayCornerList()) { // 구좌별 loop
	            for(DisplayCornerTargetRVO item : corner.getDisplayCornerTargetList()) { // 구좌 내 아이템별 loop
	                DisplayCornerContentSVO contentsSvo = new DisplayCornerContentSVO(); // 구좌 내 아이템별 필요한 정보 조회를 위한 파라메터 설정
	                contentsSvo.setTmplNo(corner.getTmplNo());
	                contentsSvo.setDpCrnNo(corner.getDpCrnNo());
	                contentsSvo.setDpCrnItmNo(item.getDpCrnItmNo());
	                contentsSvo.setCrnItmClsfCd(item.getCrnItmClsfCd());
	                contentsSvo.setCtgrCdId(templateSvo.getCtgrCdId());
	                contentsSvo.setItmDpCunt(item.getItmDpCunt());
	                contentsSvo.setExpoMdaTpCd(templateSvo.getExpoMdaTpCd());
	                contentsSvo.setDisplayDate(templateSvo.getDisplayDate());
	                
	                if(CRN_ITM_CLSF_PRD.equals(item.getCrnItmClsfCd())) { // "001" 상품
	                	List<DisplayCornerExpoRVO> cornerExpos = displayDspDbMapper.getDisplayCornerExpo(contentsSvo);
	                	
	                	for(DisplayCornerExpoRVO cornerExpo : cornerExpos) {
	                		if(cornerExpo.getCrnExpoInfoCd().equals("001001") && cornerExpo.getUseYn().equals("Y")) {
	                			item.setBadgeExpoFlag(true);
	                		}else if(cornerExpo.getCrnExpoInfoCd().equals("001002") && cornerExpo.getUseYn().equals("Y")) {
	                			item.setProdBuyCountExpoFlag(true);
	                		}
	                	}
	                	
	                	List<String> productIds = displayDspDbMapper.getDisplayCornerContentIds(contentsSvo);
	                    if(!productIds.isEmpty()) {
//	                        ProductSummarySVO productSvo = new ProductSummarySVO();
//	                        productSvo.setCstId(templateSvo.getCstId());
//	                        productSvo.setExpoMmrClsfCd(templateSvo.getSessionCstClsfCd());
//	                        productSvo.setPrdIds(productIds);
	                    	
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
	                        
	                        List<ProductSummaryRVO> products = productService.getCornerItemProductSummaryList(cornerItemSvo);
	                        item.setProducts(products);
	                    }
	                } else if(CRN_ITM_CLSF_SPDP.equals(item.getCrnItmClsfCd())) { // "002" 기획전
	                    List<String> specialplanIds = displayDspDbMapper.getDisplayCornerContentIds(contentsSvo);
	                    if(!specialplanIds.isEmpty()) {
	                        SpecialplanListSVO specialplanSvo = new SpecialplanListSVO();
	                        specialplanSvo.setSpecialplanIds(specialplanIds);
	                        List<SpecialplanListWithProductRVO> specialplanList = specialplanService.getSpecialplanListWithProducts(specialplanSvo);
	                        item.setSpecialPlans(specialplanList);
	                    }
	                } else if(CRN_ITM_CLSF_BEST.equals(item.getCrnItmClsfCd())) { // "006" 베스트
	                    BestProductSVO bestProductSvo = new BestProductSVO();
	                    // set paging value
	                    bestProductSvo.setCurrentPage(templateSvo.getCurrentPage() != 0 ? templateSvo.getCurrentPage() : 1);
	                    bestProductSvo.setRowsPerList(templateSvo.getRowsPerList() != 0 ? templateSvo.getRowsPerList() : 100);
	                    bestProductSvo.setRowsPerPage(10);
	                    // set parameter value
	                    bestProductSvo.setCstId(templateSvo.getCstId());
                        
	                    if(templateSvo.getCtgrCdId() != null && !templateSvo.getCtgrCdId().equals("589") && !templateSvo.getCtgrCdId().equals("549")) {
	                    	bestProductSvo.setCtgrCdId(templateSvo.getCtgrCdId());
	                    }
	                    
	                    // KSHOPSR-12486 베스트 상품 노출 구좌 상품 노출 개선
                        if("589".equals(templateSvo.getCtgrCdId())) {
                            bestProductSvo.setRowsPerList(templateSvo.getRowsPerList() != 0 ? templateSvo.getRowsPerList() : 30);
                            bestProductSvo.setCtgrCdId("01");
                            bestProductSvo.setBroadcast(true);
                        }

	                    bestProductSvo.setExpoMmrClsfCd(templateSvo.getExpoMmrClsfCd());

	                    PagingVO<ProductSummaryRVO> productsPaging = productService.getBestProductSummaryList(bestProductSvo);
	                    if(productsPaging != null) {
	                    	item.setProducts(productsPaging.getList());
	                    }
	                } else if (CRN_ITM_CLSF_THEME.equals(item.getCrnItmClsfCd())) { // "008" 테마상품
	                	List<DisplayCornerExpoRVO> cornerExpos = displayDspDbMapper.getDisplayCornerExpo(contentsSvo);
	                	
	                	for(DisplayCornerExpoRVO cornerExpo : cornerExpos) {
	                		if(cornerExpo.getCrnExpoInfoCd().equals("008001") && cornerExpo.getUseYn().equals("Y")) {
	                			item.setPrdExpoInfoVal01(true);
	                		}else if(cornerExpo.getCrnExpoInfoCd().equals("008002") && cornerExpo.getUseYn().equals("Y")) {
	                			item.setPrdExpoInfoVal02(true);
	                		}
	                	}
	                	
	                	List<DisplayCornerContentRVO> contents = displayDspDbMapper.getDisplayCornerContentList(contentsSvo);
	                    item.setContents(contents);
	                } else if(CRN_ITM_CLSF_TVSHOPPING.equals(item.getCrnItmClsfCd())){ // "010" TV쇼핑
	                	SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
	                	
	                	// 임시 편성 날짜 하드코딩
	                	//Calendar cal = Calendar.getInstance();
	            		//cal.set(2021, 1, 8, 16, 0, 0);
	            		//cal.set(Calendar.MILLISECOND, 0);
	            		//Date tempdate = cal.getTime();
	                	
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
	                    //tvshoppingSvo.setSearchDate(sdf.format(tempdate));
	                    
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
	                    
	                } else if (CRN_ITM_CLSF_RECOMMENDATION.equals(item.getCrnItmClsfCd())) { // "011" 추천
	                	List<DisplayCornerExpoRVO> cornerExpos = displayDspDbMapper.getDisplayCornerExpo(contentsSvo);
	                	
	                	for(DisplayCornerExpoRVO cornerExpo : cornerExpos) {
	                		if(cornerExpo.getUseYn().equals("Y")) {
	                			item.setPrdExpoInfoVal(cornerExpo.getCrnExpoInfoLwstCdVal());
	                		}
	                		
	                		if(cornerExpo.getCrnExpoInfoCd().equals("011001") && cornerExpo.getCrnExpoInfoLwstCdVal().equals("012") && cornerExpo.getUseYn().equals("Y")) {
	                			PriceBestForGiftWithProductSVO priceBestForGiftWithProductSVO = new PriceBestForGiftWithProductSVO();
		                		priceBestForGiftWithProductSVO.setCstId(templateSvo.getCstId());
		                		priceBestForGiftWithProductSVO.setExpoMmrClsfCd(templateSvo.getExpoMmrClsfCd());
		                		priceBestForGiftWithProductSVO.setExpoMdaTpCd(templateSvo.getExpoMdaTpCd());
		                		priceBestForGiftWithProductSVO.setPrdListType("priceBestForGift");
		                		priceBestForGiftWithProductSVO.setItmDpCunt(1000);
		                		
		                		List<ProductSummaryRVO> products = productService.getPriceBestForGiftProductSummaryList(priceBestForGiftWithProductSVO);
		                		
		                		item.setProducts(products);
	                		}
	                	}
	                	/*
	                	String recommendType = item.getPrdExpoInfoVal(); // 추천 노출 유형
	                	LOG.debug("[getCategoryTemplate] CRN_ITM_CLSF_RECOMMENDATION 진입 / 노출유형:  " + recommendType);
	                	// 가격대 별 베스트 상품
	                	if(recommendType.equals("012")) {
	                		
	                		PriceBestForGiftWithProductSVO priceBestForGiftWithProductSVO = new PriceBestForGiftWithProductSVO();
	                		priceBestForGiftWithProductSVO.setCstId(templateSvo.getCstId());
	                		priceBestForGiftWithProductSVO.setExpoMmrClsfCd(templateSvo.getExpoMmrClsfCd());
	                		priceBestForGiftWithProductSVO.setExpoMdaTpCd(templateSvo.getExpoMdaTpCd());
	                		priceBestForGiftWithProductSVO.setPrdListType("priceBestForGift");
	                		priceBestForGiftWithProductSVO.setItmDpCunt(1000);
	                		
	                		List<ProductSummaryRVO> products = productService.getPriceBestForGiftProductSummaryList(priceBestForGiftWithProductSVO);
	                		
	                		item.setProducts(products);
	                		
	                	}
	                	*/
	                } else if (CRN_ITM_CLSF_TIMEDEAL.equals(item.getCrnItmClsfCd())) { // "012" 타임딜
	                	
	                	List<DisplayCornerExpoRVO> cornerExpos = displayDspDbMapper.getDisplayCornerExpo(contentsSvo);
	                	
	                	for(DisplayCornerExpoRVO cornerExpo : cornerExpos) {
		                	if(cornerExpo.getCrnExpoInfoCd().equals("012001")) {
		                		LOG.debug("[getCategoryTemplate] CRN_ITM_CLSF_TIMEDEAL 진입");
			                	String tmdlExpoClsfCd = cornerExpo.getCrnExpoInfoLwstCdVal(); // 타임딜 노출 유형
			                	String crnItmExpoClsfCd = item.getCrnItmExpoClsfCd(); // 구좌 아이템 노출 유형
			                	
			                	LOG.debug("[getCategoryTemplate] CRN_ITM_CLSF_TIMEDEAL / tmdlExpoClsfCd : "+ tmdlExpoClsfCd + " crnItmExpoClsfCd : "+crnItmExpoClsfCd);
			                	
			                	// SVO 세팅
			                	TimeDealSVO timeDealSvo = new TimeDealSVO();
			                	TimeDealRVO timeDealRvo = null;
			                	List<ProductSummaryRVO> products = null;
			                	
			            		timeDealSvo.setTmdlExpoClsfCd(tmdlExpoClsfCd);
			            		timeDealSvo.setCrnItmExpoClsfCd(crnItmExpoClsfCd);
			            		timeDealSvo.setExpoMmrClsfCd(templateSvo.getExpoMmrClsfCd());
			            		timeDealSvo.setExpoMdaTpCd(templateSvo.getExpoMdaTpCd());
		
		                		timeDealRvo = getTimeDealInfo(timeDealSvo);
		                		
		                		// 타임딜 마스터 데이터가 존재할 경우 상품데이터를 조회
		                		if(timeDealRvo != null) {
			            	        // 마스터 데이터에 연결된 컨텐츠(상품) 정보 조회
		                			LOG.debug("[getCategoryTemplate] CRN_ITM_CLSF_TIMEDEAL / 상품정보 진입");
			            			TimeDealWithProductSVO timeDealWithProductSVO = new TimeDealWithProductSVO();
			            			timeDealWithProductSVO.setCstId(templateSvo.getCstId());
			            			timeDealWithProductSVO.setExpoMmrClsfCd(templateSvo.getExpoMmrClsfCd());
			            			timeDealWithProductSVO.setExpoMdaTpCd(templateSvo.getExpoMdaTpCd());
			            			timeDealWithProductSVO.setTmdlNo(timeDealRvo.getTmdlNo());
			            			timeDealWithProductSVO.setItmDpCunt(item.getItmDpCunt());
			            			timeDealWithProductSVO.setTmdlExpoClsfCd(timeDealRvo.getTmdlExpoClsfCd());
			            			timeDealWithProductSVO.setPrdListType("timeDeal");
			            			
			            			products = productService.getTimeDealProductSummaryList(timeDealWithProductSVO);
		
			            			timeDealRvo.setProductList(products);
			            			
		            	        }else {
		            	        	timeDealRvo = new TimeDealRVO(); // 마스터 데이터가 없는 경우 오류방지를 위해 비어있는 객체를 리턴
		            	        }
		                		item.setTimeDeal(timeDealRvo);
		                		
		                		// 더보기 링크가 구좌 컨텐츠에 추가되는 관계로 컨텐츠 리스트를 넘겨주는 로직 추가
		                		List<DisplayCornerContentRVO> contents = displayDspDbMapper.getDisplayCornerContentList(contentsSvo);
			                    item.setContents(contents);
		                	}
	                	}
	                } else if (CRN_ITM_CLSF_MOBILELIVE.equals(item.getCrnItmClsfCd())) { // "013" 모바일라이브
	                	String crnItmExpoClsfCd = item.getCrnItmExpoClsfCd(); // 구좌 아이템 노출 유형
	                	
	                	if(crnItmExpoClsfCd.equals("037")) { // 037 모바일라이브 생방송(홈)
                            LOG.debug("[getCategoryTemplate] CRN_ITM_CLSF_MOBILELIVE / 037 모바일라이브 생방송(홈) (캐시 적용 후 사용하지 않음) " + templateSvo.getDeviceDetail());
	                	    // 캐시 적용 후 사용하지 않음
	                	    /*
	                		MlSchdListSVO schdSvo = new MlSchdListSVO();
	                		schdSvo.setClientMediaType(templateSvo.getDeviceDetail());
	                		schdSvo.setCstClsfCd(templateSvo.getExpoMmrClsfCd());
	                		schdSvo.setTemplateType("1");
	                		
	                		RestResponse<MlSchdInfoListRVO> restResponse = (RestResponse<MlSchdInfoListRVO>) restUtil.sendPOSTRestFul
	                				( mlApiUrl + "/2.0/getCurrentBroadcastSchdSecInfo",schdSvo, RestResponse.class,
	                		                restUtil.getHeader()).getBody();
	                		
	                		MlSchdInfoListRVO liveMlSchdInfo = objectMapper.convertValue(restResponse.getData(), MlSchdInfoListRVO.class);
	                		
	                		if(liveMlSchdInfo != null) {
		                		List<String> prdIdList = liveMlSchdInfo.getPrdList().stream()
		                				.map(MlPrdRVO::getPrdId)
		                				.distinct()
		                				.sorted()
		                				.collect(toList());
		                		
		                		List<ProductSummaryRVO> products = null;
		                		
		                		ProductSummarySVO productSvo = new ProductSummarySVO();
		                		productSvo.setCstId(templateSvo.getCstId());
		                		productSvo.setExpoMmrClsfCd(templateSvo.getSessionCstClsfCd());
		                		productSvo.setPrdIds(prdIdList);
		                		
		                		products = productService.getProductSummaryInfoList(productSvo);
		                		
		                		try {
			                		LOG.info(objectMapper.writeValueAsString(liveMlSchdInfo)); 
								} catch (JsonProcessingException e1) {
                                    LOG.warn(e1.getMessage(), e1);
								}
		                		
		                		item.setLiveMlSchdInfo(liveMlSchdInfo);
		                		item.setProducts(products);
	                		}
	                		*/
	                	} else if(crnItmExpoClsfCd.equals("038")) { // 038 모바일라이브 생방송
                            LOG.debug("[getCategoryTemplate] CRN_ITM_CLSF_MOBILELIVE / 038 모바일라이브 생방송 (캐시 적용 후 사용하지 않음) " + templateSvo.getDeviceDetail());
	                	    // 캐시 적용 후 사용하지 않음
	                	    /*
	                		// 라이브가 없을 경우 시간 관계 없이 다음방송 정보를 전달
	                		MlSchdListSVO schdSvo = new MlSchdListSVO();
	                		schdSvo.setClientMediaType(templateSvo.getDeviceDetail());
	                		schdSvo.setCstClsfCd(templateSvo.getExpoMmrClsfCd());
	                		schdSvo.setTemplateType("2");
	                		
	                		RestResponse<MlSchdInfoListRVO> restResponse = (RestResponse<MlSchdInfoListRVO>) restUtil.sendPOSTRestFul
	                				( mlApiUrl + "/2.0/getCurrentBroadcastSchdSecInfo",schdSvo, RestResponse.class,
	                		                restUtil.getHeader()).getBody();
	                		
	                		MlSchdInfoListRVO liveMlSchdInfo = objectMapper.convertValue(restResponse.getData(), MlSchdInfoListRVO.class);
	                		
	                		if(liveMlSchdInfo != null) {
		                		List<String> prdIdList = liveMlSchdInfo.getPrdList().stream()
		                				.map(MlPrdRVO::getPrdId)
		                				.distinct()
		                				.sorted()
		                				.collect(toList());
		                		
		                		List<ProductSummaryRVO> products = null;
		                		
		                		ProductSummarySVO productSvo = new ProductSummarySVO();
		                		productSvo.setCstId(templateSvo.getCstId());
		                		productSvo.setExpoMmrClsfCd(templateSvo.getSessionCstClsfCd());
		                		productSvo.setPrdIds(prdIdList);
		                		
		                		products = productService.getProductSummaryInfoList(productSvo);
		                		
		                		try {
		                			LOG.info("편성정보");
		                			LOG.info(objectMapper.writeValueAsString(liveMlSchdInfo)); 
								} catch (JsonProcessingException e1) {
                                    LOG.warn(e1.getMessage(), e1);
								}
		                		
		                		item.setLiveMlSchdInfo(liveMlSchdInfo);
		                		item.setProducts(products);
	                		}
	                		*/
	                	}else if(crnItmExpoClsfCd.equals("039")) { // 039 모바일라이브 예정방송
                            LOG.debug("[getCategoryTemplate] CRN_ITM_CLSF_MOBILELIVE / 039 모바일라이브 예정방송 (캐시 적용 후 사용하지 않음) " + templateSvo.getDeviceDetail());
                            // 캐시 적용 후 사용하지 않음	                	    
	                	    /*
	                		MlSchdListSVO schdSvo = new MlSchdListSVO();
	                		schdSvo.setClientMediaType(templateSvo.getDeviceDetail());
	                		schdSvo.setCstClsfCd(templateSvo.getExpoMmrClsfCd());
	                		schdSvo.setSearchType("next");
	                		
	                		RestResponse<MlBrdSchdSecondListRVO> restResponse = (RestResponse<MlBrdSchdSecondListRVO>) restUtil.sendPOSTRestFul
	                				( mlApiUrl + "/2.0/getBroadcastSchdList",schdSvo, RestResponse.class,
	                		                restUtil.getHeader()).getBody();
	                		
	                		MlBrdSchdSecondListRVO mlBrdSchdSecondList = objectMapper.convertValue(restResponse.getData(), MlBrdSchdSecondListRVO.class);
	                		
	                		List<MlSchdInfoListRVO> nextMlSchdInfoList = new ArrayList<MlSchdInfoListRVO>();
	                		
	                		List<MlSchdSecondListRVO> schdList = mlBrdSchdSecondList.getSchdList();
	                		
							ProductSummarySVO productSvo = new ProductSummarySVO();
	                		productSvo.setCstId(templateSvo.getCstId());
	                		productSvo.setExpoMmrClsfCd(templateSvo.getSessionCstClsfCd());
	                		
	                		for (MlSchdSecondListRVO mlSchdSecond : schdList) {
	                			List<MlSchdInfoListRVO> MlSchdInfoList =  mlSchdSecond.getItemList();
	                			for(MlSchdInfoListRVO mlSchdInfo : MlSchdInfoList) {
	                				ProductSummaryRVO dpProductInfo = null;
									
									productSvo.setPrdId(mlSchdInfo.getDlgPrdId());
									List<ProductSummaryRVO> productSummaryList = productService.getProductSummaryInfoList(productSvo);
									if(null != productSummaryList && productSummaryList.size() > 0) {
								        dpProductInfo = productSummaryList.get(0);
								    }
									mlSchdInfo.setDpPrdInfo(dpProductInfo);
	                				
	                				nextMlSchdInfoList.add(mlSchdInfo);
	                				
	                				if(nextMlSchdInfoList.size() >= 3) {
	                					break;
	                				}
	                			}
	                		}
	                		
	                		try {
	                			LOG.info("편성정보");
	                			LOG.info(objectMapper.writeValueAsString(nextMlSchdInfoList)); 
							} catch (JsonProcessingException e1) {
                                LOG.warn(e1.getMessage(), e1);
							}
	                		
	                		item.setNextMlSchdInfoList(nextMlSchdInfoList);
	                		*/
	                		
	                	}else if(crnItmExpoClsfCd.equals("040")) { // 040 세로형(중)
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
								
								try {
									LOG.info("편성정보");
									LOG.info(objectMapper.writeValueAsString(vodMlSchdInfoList)); 
								} catch (JsonProcessingException e1) {
									LOG.warn(e1.getMessage(), e1);
								}
							}
							
							item.setNextMlSchdInfoList(vodMlSchdInfoList);
	                	}
	                } else { // "003" 이미지, "004" 텍스트, "005" HTML, "007" 브랜드, "008" 테마상품(1번아이템, 2번은 상품으로 등록됨)
	                    List<DisplayCornerContentRVO> contents = displayDspDbMapper.getDisplayCornerContentList(contentsSvo);
	                    item.setContents(contents);
	                }
	            }
	        }
        }
        
        return templateRvo;
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getCategoryCorner(com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSVO)
     */
    @Override
    public DisplayCornerRVO getCategoryCorner(DisplayCornerSVO cornerSvo) throws RestException {
        DisplayCornerRVO cornerRvo = displayDspDbMapper.getCategoryCorner(cornerSvo);
        
        for(DisplayCornerTargetRVO item : cornerRvo.getDisplayCornerTargetList()) {
            DisplayCornerContentSVO contentsSvo = new DisplayCornerContentSVO();
            contentsSvo.setTmplNo(cornerRvo.getTmplNo());
            contentsSvo.setDpCrnNo(cornerRvo.getDpCrnNo());
            contentsSvo.setDpCrnItmNo(item.getDpCrnItmNo());
            contentsSvo.setCrnItmClsfCd(item.getCrnItmClsfCd());
            contentsSvo.setCtgrCdId(cornerSvo.getCtgrCdId());
            contentsSvo.setItmDpCunt(item.getItmDpCunt());
            
            if(CRN_ITM_CLSF_PRD.equals(item.getCrnItmClsfCd())) { // "001" 상품
                List<String> productIds = displayDspDbMapper.getDisplayCornerContentIds(contentsSvo);
                if(!productIds.isEmpty()) {
//                    ProductSummarySVO productSvo = new ProductSummarySVO();
//                    productSvo.setCstId(cornerSvo.getCstId());
//                    productSvo.setExpoMmrClsfCd(cornerSvo.getSessionCstClsfCd());
//                    productSvo.setPrdIds(productIds);
                	CornerItemWithProductSVO cornerItemSvo = new CornerItemWithProductSVO();
	                cornerItemSvo.setTmplNo(cornerRvo.getTmplNo());
	                cornerItemSvo.setDpCrnNo(cornerRvo.getDpCrnNo());
	                cornerItemSvo.setDpCrnItmNo(item.getDpCrnItmNo());
	                cornerItemSvo.setCrnItmClsfCd(item.getCrnItmClsfCd());
	                cornerItemSvo.setCtgrCdId(cornerSvo.getCtgrCdId());
	                cornerItemSvo.setItmDpCunt(item.getItmDpCunt());
                    cornerItemSvo.setCstId(cornerSvo.getCstId());
                    cornerItemSvo.setExpoMmrClsfCd(cornerSvo.getExpoMmrClsfCd());
                    cornerItemSvo.setPrdListType("cornerItem");
                    List<ProductSummaryRVO> products = productService.getCornerItemProductSummaryList(cornerItemSvo);
                    item.setProducts(products);
                }
            } else if(CRN_ITM_CLSF_SPDP.equals(item.getCrnItmClsfCd())) { // "002" 기획전
                List<String> specialplanIds = displayDspDbMapper.getDisplayCornerContentIds(contentsSvo);
                if(!specialplanIds.isEmpty()) {
                    SpecialplanListSVO specialplanSvo = new SpecialplanListSVO();
                    specialplanSvo.setSpecialplanIds(specialplanIds);
                    List<SpecialplanListWithProductRVO> specialplanList = specialplanService.getSpecialplanListWithProducts(specialplanSvo);
                    item.setSpecialPlans(specialplanList);
                }
            } else if(CRN_ITM_CLSF_BRND.equals(item.getCrnItmClsfCd())) { // "007" 브랜드
                List<DisplayCornerBrandRVO> brands = displayDspDbMapper.getDIsplayCornerBrandList(contentsSvo);
                item.setBrands(brands);
            } else if(CRN_ITM_CLSF_BEST.equals(item.getCrnItmClsfCd())) { // "006" 베스트
                BestProductSVO bestProductSvo = new BestProductSVO();
                // set paging value
                bestProductSvo.setCurrentPage(1);
                bestProductSvo.setRowsPerList(20);
                bestProductSvo.setRowsPerPage(10);
                // set parameter value
                bestProductSvo.setCstId(cornerSvo.getCstId());
            	bestProductSvo.setExpoMmrClsfCd(cornerSvo.getExpoMmrClsfCd());

                PagingVO<ProductSummaryRVO> productsPaging = productService.getBestProductSummaryList(bestProductSvo);
                item.setProducts(productsPaging.getList());
            } else { // "003" 이미지, "004" 텍스트, "005" HTML
                List<DisplayCornerContentRVO> contents = displayDspDbMapper.getDisplayCornerContentList(contentsSvo);
                if(CRN_ITM_CLSF_HTML.equals(item.getCrnItmClsfCd())) { // "005" HTML
                	for(DisplayCornerContentRVO ele : contents) {
            			ele.setEcCtntHtmlCnn(StringUtil.unEscapeString(ele.getEcCtntHtmlCnn()));
            			ele.setMcCtntHtmlCnn(StringUtil.unEscapeString(ele.getMcCtntHtmlCnn()));
                	}
                }else {
                	for(DisplayCornerContentRVO ele : contents) {
            			ele.setEcLnkUrlAddr(StringUtil.unEscapeString(ele.getEcLnkUrlAddr()));
            			ele.setMcLnkUrlAddr(StringUtil.unEscapeString(ele.getMcLnkUrlAddr()));
                	}
                }
                item.setContents(contents);
            }
        }
        return cornerRvo;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getNotDisplayCategory(com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO)
     */
    @Override
    public List<DisplayCategoryRVO> getNotDisplayCategory(DisplayCategorySVO svo) throws RestException {
//        return displayMainDbMapper.getNotDisplayCategory(svo);
        return displayDspDbMapper.getNotDisplayCategory(svo);
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getDisplayPopupList(com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupSVO)
     */
    @Override
    public List<DisplayPopupAllRVO> getDisplayPopupList(DisplayPopupSVO popupSvo) {
    	List<DisplayPopupAllRVO> popupList = displayMainDbMapper.getDisplayPopupAllianceList(popupSvo);
    	        
    	for(DisplayPopupAllRVO ele : popupList) {
            if(ele.getPopCtntClsfCd().equals(POP_CTNT_CLSF_CD_001)) {
                ele.setCtntHtmlCnn(StringUtil.unEscapeString(ele.getCtntHtmlCnn()));
            }
    	}
        return popupList;
    }

    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getCombineDisplayPopupList(com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupSVO)
    */
   @Override
   public List<DisplayPopupRVO> getCombineDisplayPopupList(DisplayPopupSVO popupSvo){
	   	List<DisplayPopupRVO> displayPopupList = displayDspDbMapper.getDisplayPopupList(popupSvo);
	   	List<DisplayPopupRVO> imagePopupList = new ArrayList<DisplayPopupRVO>();
	   	List<DisplayPopupRVO> emImagePopupList = new ArrayList<DisplayPopupRVO>();
	   	List<DisplayPopupRVO> combineDisplayPopupList = new ArrayList<DisplayPopupRVO>();
	   	
	    for(DisplayPopupRVO ele : displayPopupList) {
	    	if(ele.getPopCtntClsfCd().equals(POP_CTNT_CLSF_CD_001)) { // 팝업컨텐츠유형 : HTML
	    		ele.setCtntHtmlCnn(StringUtil.unEscapeString(ele.getCtntHtmlCnn()));
	    	}
	    	
	    	if(ele.getPopCtntClsfCd().equals(POP_CTNT_CLSF_CD_002)) { // 팝업컨텐츠유형 : 이미지
	    		ListIterator<DisplayPopupImageRVO> iter = ele.getImageList().listIterator();
	    		while(iter.hasNext()) {
	    			DisplayPopupImageRVO image = iter.next();
	    			if(StringUtil.isEmpty(image.getDpBgnDtm())) {
	    				iter.remove();
	    			}
	    		}
	    	}
	    	
	    	if(ele.getPopExpoChnlTpCd().equals("01")) { // 일반팝업
	    		if(ele.getPopCtntClsfCd().equals(POP_CTNT_CLSF_CD_002)) { // 팝업컨텐츠유형 : 이미지
	    			imagePopupList.add(ele);
	    		}else {
	    			combineDisplayPopupList.add(ele);
	    		}
	    	}else if(ele.getPopExpoChnlTpCd().equals("05")) { // 임직원팝업
	    		if(ele.getPopCtntClsfCd().equals(POP_CTNT_CLSF_CD_002)) { // 팝업컨텐츠유형 : 이미지
	    			emImagePopupList.add(ele);
	    		}else {
	    			combineDisplayPopupList.add(ele);
	    		}
	    	}else {
	    		combineDisplayPopupList.add(ele);
	    	}
	    }
	    
	    // 일반 이미지 팝업
	    if(imagePopupList.size() > 0) {
	    	List<DisplayPopupImageRVO> popImageList = new ArrayList<>();
	    	for(DisplayPopupRVO popup : imagePopupList) {
	    		popImageList.addAll(popup.getImageList());
	    	}
	    	imagePopupList.get(0).setImageList(popImageList);
	    	combineDisplayPopupList.add(imagePopupList.get(0));
	    }
	    
	    // 임직원 이미지 팝업
	    if(emImagePopupList.size() > 0) {
	    	List<DisplayPopupImageRVO> emPopImageList = new ArrayList<>();
	    	for(DisplayPopupRVO popup : emImagePopupList) {
	    		emPopImageList.addAll(popup.getImageList());
	    	}
	    	emImagePopupList.get(0).setImageList(emPopImageList);
	    	combineDisplayPopupList.add(emImagePopupList.get(0));
	    }
	    return combineDisplayPopupList;
   }
   
   /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getCombineDisplayPopupList(com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupSVO)
    */
   @Override
   public List<DisplayPopupAllRVO> getCombineDisplayPopupAllList(DisplayPopupSVO popupSvo) {
        List<DisplayPopupAllRVO> displayPopupList = displayMainDbMapper.getDisplayPopupAllList(popupSvo);
        List<DisplayPopupAllRVO> combineDisplayPopupList = new ArrayList<DisplayPopupAllRVO>();
        CommInfoRVO commInfoRVO = commInfoMainDbMapper.commInfoDetail("BASE","BASE_GNB","homeId");
        if(commInfoRVO != null) {
          commInfoRVO.setUsrDfnt1Val("/?gnbMenuId="+commInfoRVO.getUsrDfnt1Val());
          commInfoRVO.setUsrDfnt2Val("/?gnbMenuId="+commInfoRVO.getUsrDfnt2Val());
        }
        for(DisplayPopupAllRVO ele : displayPopupList) {
            if(ele.getPopCtntClsfCd().equals(POP_CTNT_CLSF_CD_001)) { // 팝업컨텐츠유형 : HTML
                ele.setCtntHtmlCnn(StringUtil.unEscapeString(ele.getCtntHtmlCnn()));
            }
            ele.setCommInfoRVO(commInfoRVO);
            combineDisplayPopupList.add(ele);
        }
        if(!StringUtil.isEmpty(popupSvo.getAllCoId())){
          List<DisplayPopupAllRVO> popupList = displayMainDbMapper.getDisplayPopupAllianceList(popupSvo);
          for(DisplayPopupAllRVO ele : popupList) {
              if(ele.getPopCtntClsfCd().equals(POP_CTNT_CLSF_CD_001)) {
                  ele.setCtntHtmlCnn(StringUtil.unEscapeString(ele.getCtntHtmlCnn()));
              }
              combineDisplayPopupList.add(ele);
          }
        }
        return combineDisplayPopupList;
   }
   /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.dsp.api.service.DisplayService#getDisplayPreviewPopupList(com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupSVO)
    */
   @Override
   public DisplayPopupAllRVO getDisplayPreviewPopupList(DisplayPopupSVO popupSvo) {
       DisplayPopupAllRVO popup= displayMainDbMapper.getDisplayPreviewPopup(popupSvo);
       CommInfoRVO commInfoRVO = commInfoMainDbMapper.commInfoDetail("BASE","BASE_GNB","homeId");
       if(commInfoRVO != null) {
         commInfoRVO.setUsrDfnt1Val("/?gnbMenuId="+commInfoRVO.getUsrDfnt1Val());
         commInfoRVO.setUsrDfnt2Val("/?gnbMenuId="+commInfoRVO.getUsrDfnt2Val());
       }
       if(popup != null) {
         if(popup.getPopCtntClsfCd().equals(POP_CTNT_CLSF_CD_001)) {
           popup.setCtntHtmlCnn(StringUtil.unEscapeString(popup.getCtntHtmlCnn()));
         }
         popup.setCommInfoRVO(commInfoRVO);
       }
       return popup;
   }

    @Override
    public List<DisplayCornerContentRVO> getCornerItemContent(DisplayCornerContentSVO contentsSvo) {
    	return displayDspDbMapper.getDisplayCornerContentList(contentsSvo);
    }
    
    @Override
    public List<DisplayCategoryRVO> getCategoryRelatedContent(DisplayCategorySVO svo) throws RestException {
    	List<DisplayCategoryRVO> categoryList = null;
    	
    	if(svo.getStoreClsfCd().equals(STORE_CLSF_CD_003)) {
    		categoryList = displayDspDbMapper.getSpdpCategoryRelatedContent(svo);
    	}else if(svo.getStoreClsfCd().equals(STORE_CLSF_CD_004)) {
    		categoryList = displayDspDbMapper.getEventCategoryRelatedContent(svo);
    	}
    	return categoryList;
    }
    
    @Override
    public DisplayCornerRVO getDisplayCornerContentListWIthoutTemplate(DisplayCornerContentListWIthoutTemplateSVO svo) {
    	DisplayCornerRVO corner = displayDspDbMapper.selectDisplayCornerContentListWIthoutTemplate(svo);
    	List<DisplayCornerTargetRVO> targetList = null;
    	if ( corner != null ) {
    		targetList = corner.getDisplayCornerTargetList();
    	}
    	if(targetList != null && targetList.size() > 0) {
    		for (DisplayCornerTargetRVO target : targetList) {
        		final int displayLimit = (int) target.getItmDpCunt();
    			List<DisplayCornerContentRVO> contentsList = target.getContents();
    			
    			if(displayLimit < contentsList.size()) {
    				List<DisplayCornerContentRVO> newbie = contentsList.subList(0, displayLimit);
    				// 길이 조절한 리스트로 교체
    				target.setContents(newbie);
    			}else {
    				target.setContents(contentsList);
    			}
        	}
    	}
    	return corner;
    }
    
    @Override
    public List<ProductSummaryRVO> getDealprdByCategory(DisplayCategoryProductSVO categorySvo) {

		CategoryWithProductSVO categoryProductSvo = new CategoryWithProductSVO();
    	categoryProductSvo.setCtgrCdId(categorySvo.getCtgrCdId());
    	categoryProductSvo.setExpoMmrClsfCd(categorySvo.getExpoMmrClsfCd());
    	categoryProductSvo.setSrcngMdaTpCd(categorySvo.getSrcngMdaTpCd());
        // set paging value
        if(categorySvo.getCurrentPage() != 0) {
        	categoryProductSvo.setCurrentPage(categorySvo.getCurrentPage());
        } else {
        	categoryProductSvo.setCurrentPage(1);
        }
        categoryProductSvo.setRowsPerList(categorySvo.getRowsPerList());
        categoryProductSvo.setRowsPerPage(10);
        categoryProductSvo.setPrdListType("childCategory");
        categoryProductSvo.setPkprdClsfCds(categorySvo.getPkprdCllsfCds());

    	return productService.getCategoryProductSummaryList(categoryProductSvo);
    }
    
    @Override
    public MainBannerRVO getMainBanner() {
    	return displayDspDbMapper.selectMainBanner();
    }
    
    @Override
    public DisplayCategoryRVO getCategoryByName(DisplayCategorySVO displayCategorySVO) {
    	List<DisplayCategoryRVO> result = displayDspDbMapper.getCategoryByName(displayCategorySVO);
    	DisplayCategoryRVO rvo = null;
    	
    	if (result != null) {
    		rvo = result.get(0);
    	}
    	
    	return rvo;
    }

    @Override
    public String getAgreePopExpireDay() {
        return fccMapper.searchSystemConfig("EMC_AGREE_POP_EXPIRE_DAY");
    }
    
    @Override
    public WishAndBasketProductRVO getWishAndBasketProduct(DisplayTemplateSVO templateSvo) {
    	return displayMainDbMapper.getWishAndBasketProduct(templateSvo);
    }
    
    @Override
    public TimeDealRVO getTimeDealInfo(TimeDealSVO timeDealSvo) {
    	return displayDspDbMapper.getTimeDealInfo(timeDealSvo);
    }
    
    @Override
    public List<DisplayCornerExpoRVO> getDisplayCornerExpo(DisplayCornerContentSVO svo) {
    	return displayDspDbMapper.getDisplayCornerExpo(svo);
    }
}
