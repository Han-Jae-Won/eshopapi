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

package com.kth.nkshop.emtc.dsp.api.service;

import java.util.List;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryProductSVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupAllRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupSVO;
import com.kth.nkshop.emtc.domain.dsp.display.MainBannerRVO;
import com.kth.nkshop.emtc.domain.dsp.display.TimeDealRVO;
import com.kth.nkshop.emtc.domain.dsp.display.TimeDealSVO;
import com.kth.nkshop.emtc.domain.dsp.display.WishAndBasketProductRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerBrandRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentListWIthoutTemplateSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerExpoRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerProductRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSpecialPlanRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;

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

public interface DisplayService {
    // 전시 템플릿,구좌
    DisplayTemplateRVO getDisplayTemplate(DisplayTemplateSVO svo) throws RestException;
    DisplayCornerRVO getDisplayCorner(DisplayCornerSVO svo) throws RestException;
    PagingVO<DisplayCornerContentRVO> getDisplayCornerContentList(DisplayCornerContentSVO svo) throws RestException;
    PagingVO<DisplayCornerProductRVO> getDisplayCornerProductList(DisplayCornerContentSVO svo) throws RestException;
    PagingVO<DisplayCornerSpecialPlanRVO> getDisplayCornerSpecialPlanList(DisplayCornerContentSVO svo) throws RestException;
    PagingVO<DisplayCornerBrandRVO> getDIsplayCornerBrandList(DisplayCornerContentSVO svo) throws RestException;

    // 전시카테고리
    List<DisplayCategoryRVO> getAllLevelDisplayCategoryList(DisplayCategorySVO svo);
    List<DisplayCategoryRVO> getRootDisplayCategoryList(DisplayCategorySVO svo);
    DisplayCategoryRVO getDisplayCategoryWithChild(DisplayCategorySVO svo);
    List<DisplayCategoryRVO> getChildDisplayCategoryList(DisplayCategorySVO svo);
    PagingVO<ProductSummaryRVO> getDisplayCategoryProductList(DisplayCategoryProductSVO svo) throws RestException;
    PagingVO<ProductSummaryRVO> getDisplayCategoryTvProductList(DisplayCategoryProductSVO svo) throws RestException;
    
    ShortUrlRVO getShortUrl(ShortUrlSVO shortUrlSVO) throws RestException;
    
    
    /**
     * 카테고리 템플릿 조회
     * @param categoryId
     * @return
     */
    DisplayTemplateRVO getCategoryTemplate(DisplayTemplateSVO templateSvo) throws RestException;
    /**
     * @param cornerSvo
     * @return
     */
    DisplayCornerRVO getCategoryCorner(DisplayCornerSVO cornerSvo) throws RestException;
    /**
     * 비정형 카테고리 조회
     * @param svo
     * @return
     */
    List<DisplayCategoryRVO> getNotDisplayCategory(DisplayCategorySVO svo) throws RestException;
    /**
     * @param popupSvo
     * @return
     */
    List<DisplayPopupAllRVO> getDisplayPopupList(DisplayPopupSVO popupSvo);
    /**
     * @param popupSvo
     * @return
     */
    List<DisplayPopupRVO> getCombineDisplayPopupList(DisplayPopupSVO popupSvo);
    /**
     * @param popupSvo
     * @return
     */
    DisplayPopupAllRVO getDisplayPreviewPopupList(DisplayPopupSVO popupSvo);
    /**
     * @param popupSvo
     * @return
     */
    List<DisplayPopupAllRVO> getCombineDisplayPopupAllList(DisplayPopupSVO popupSvo);
    /**
     * 헤더 오늘의키워드 조회
     * @author goldfish
     * @since 2019. 6. 14.
     * @param cornerContentSvo
     * @return
     */
    List<DisplayCornerContentRVO> getCornerItemContent(DisplayCornerContentSVO contentsSvo);
    /**
     * 기획전,이벤트카테고리조회
     * @author goldfish
     * @since 2019. 6. 21.
     * @param svo
     * @return
     * @throws RestException
     */
    List<DisplayCategoryRVO> getCategoryRelatedContent(DisplayCategorySVO svo) throws RestException;
    
    /**
     * 템플릿 없이 카테고리에 직접 연결된 전시구좌 컨텐츠 조회
     * 
     * @param svo
     * @return
     * @author removealot
     * @since 2019. 7. 9.
     */
	DisplayCornerRVO getDisplayCornerContentListWIthoutTemplate(DisplayCornerContentListWIthoutTemplateSVO svo);
	
	/**
	 * 대카테고리에 연결된 딜상품 목록 조회
	 * @author goldfish
	 * @since 2019. 7. 22.
	 * @param categorySvo
	 * @return
	 */
	List<ProductSummaryRVO> getDealprdByCategory(DisplayCategoryProductSVO categorySvo);
    
	/**
	 * 메인 배너 조회
	 * @author soom1021
	 * @since 2019. 8. 22.
	 * @return
	 */
    MainBannerRVO getMainBanner();
    
    /**
     * 카테고리명으로 카테고리 조회하기
     * @author soom1021
     * @since 2019. 10. 30.
     * @param displayCategorySVO
     * @return
     */
    DisplayCategoryRVO getCategoryByName(DisplayCategorySVO displayCategorySVO);

    /**
     * 마케팅 동의팝업 미노출일수 조회
     * @author KJH
     * @since 2020. 10. 19.
     * @return
     */
    String getAgreePopExpireDay();
    
    /**
     * 상품추천용 찜/장바구니 상품 한개씩 조회
     * @author KJK
     * @since 2021. 2. 23.
     * @return
     */
    WishAndBasketProductRVO getWishAndBasketProduct(DisplayTemplateSVO templateSvo);
    
    /**
     * 타임딜 정보 조회
     * @author KJK
     * @since 2021. 2. 23.
     * @return
     */
    TimeDealRVO getTimeDealInfo(TimeDealSVO timeDealSvo);
    
    /**
     * 구좌노출정보 조회
     * @author KJK
     * @since 2021. 6. 21.
     * @return
     */
    List<DisplayCornerExpoRVO> getDisplayCornerExpo(DisplayCornerContentSVO svo);
}
