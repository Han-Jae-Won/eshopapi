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

package com.kth.nkshop.emc.dsp.web.service;

import java.util.List;

import com.kth.nkshop.emc.common.exception.CustomException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emtc.domain.dsp.display.GnbRVO;
import com.kth.nkshop.emtc.domain.common.DisplayTopDrawRVO;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryProductSVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupAllRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupSVO;
import com.kth.nkshop.emtc.domain.dsp.display.MainBannerRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.FooterRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerBrandRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentListWIthoutTemplateSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSpecialPlanRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2018. 12. 24.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 24.    JoHyunChul        최초작성
 *      </pre>
 */

public interface DisplayService {
    RestResponse<DisplayTemplateRVO> getDisplayTemplate(DisplayTemplateSVO svo) throws ViewException;
    DisplayCornerRVO getDisplayCorner(DisplayCornerSVO svo) throws RestException;
    
    /**
     * 전시 구좌 컨텐츠 목록 조회
     * 
     * @param svo
     * @return
     * @throws RestException
     * @author removealot
     * @since 2019. 5. 30.
     */
    RestResponse<List<DisplayCornerContentRVO>> getDisplayCornerContentList(DisplayCornerContentSVO svo) throws RestException;
    
    /**
     * 템플릿 없이 카테고리에 직접 연결된 전시구좌 컨텐츠 조회
     * 
     * @param svo
     * @return
     * @author removealot
     * @since 2019. 7. 10.
     */
    RestResponse<DisplayCornerRVO> getDisplayCornerContentListWIthoutTemplate(DisplayCornerContentListWIthoutTemplateSVO svo);
    
    List<DisplayCornerSpecialPlanRVO> getDisplayCornerSpecialPlanList(DisplayCornerContentSVO svo);
    List<DisplayCornerBrandRVO> getDIsplayCornerBrandList(DisplayCornerContentSVO svo);
    
    
    /**
     * 템플릿 전시구좌 조회
     * @param templateSvo
     * @return
     */
    DisplayTemplateRVO getCategoryTemplate(DisplayTemplateSVO templateSvo);
    /**
     * 하위카테고리 조회
     * @param svo
     * @return
     */
    DisplayCategoryRVO getDisplayCategoryWithChild(DisplayCategorySVO svo);
    /**
     * 하위카테고리 조회
     * @param svo
     * @return
     */
    List<DisplayCategoryRVO> getChildDisplayCategory(DisplayCategorySVO svo);
    /**
     * 전시구좌 화면
     * @param cornerSvo
     * @return
     */
    DisplayCornerRVO getCategoryCorner(DisplayCornerSVO cornerSvo);
    /**
     * 카테고리 상품 조회
     * @param svo
     * @return
     */
    PagingVO<ProductSummaryRVO> getDisplayCategoryProductList(DisplayCategoryProductSVO displayCategoryProductSVO);
    /**
     * 카테고리 TV상품 조회
     * @param svo
     * @return
     */
    PagingVO<ProductSummaryRVO> getDisplayCategoryTvProductList(DisplayCategoryProductSVO displayCategoryProductSVO);
    

    /**
     * 매장카테고리 조회
     * @param categorySvo
     * @return
     */
    List<DisplayCategoryRVO> getNotDisplayCategoryList(DisplayCategorySVO categorySvo) throws RestException;

    /**
     * 푸터정보 조회
     * @return
     */
    FooterRVO getFooterInfo();
	
    /**
	 * 단축 URL 생성 API 호출
	 * 
	 * @param svo
	 * @return
	 * @author removealot
	 * @since 2019. 5. 28.
	 */
	RestResponse<ShortUrlRVO> getShortUrl(ShortUrlSVO svo);
	/**
     * 전시팝업목록 조회
     * @param popupSvo
     * @return
     */
    RestResponse<List<DisplayPopupAllRVO>> getDisplayPopupList(DisplayPopupSVO popupSvo);
	/**
     * 통합전시팝업목록 조회
     * @param popupSvo
     * @return
     */
    RestResponse<List<DisplayPopupAllRVO>> getCombineDisplayPopupList(DisplayPopupSVO popupSvo);
    /**
     * 미리보기팝업 조회
     * @param popupSvo
     * @return
     */
    RestResponse<DisplayPopupAllRVO> getDisplayPreviewPopupList(DisplayPopupSVO popupSvo);
    /**
    /**
     * 헤더 오늘의 키워드 조회
     * @author goldfish
     * @since 2019. 6. 14.
     * @param contentsSvo
     * @return
     */
    RestResponse<List<DisplayCornerContentRVO>> getCornerItemContent(DisplayCornerContentSVO contentsSvo);
    /**
     * 기획전,이벤트카테고리조회: 기획전,이벤트에 연결된 카테고리만 조회
     * @author goldfish
     * @since 2019. 6. 21.
     * @param categorySvo
     * @return
     */
    List<DisplayCategoryRVO> getCategoryRelatedContent(DisplayCategorySVO categorySvo);
    
    /**
     * 대카테고리에 연결된 딜상품 목록 조회
     * @author goldfish
     * @since 2019. 7. 22.
     * @param svo
     * @return
     */
    List<ProductSummaryRVO> getDealprdByCategory(DisplayCategoryProductSVO categorySvo);
    
    // 사용하지 않는 것은 제거
    // DisplayTemplateRVO getCategoryTemplateRedis(DisplayTemplateSVO displayTemplateSVO) throws CustomException;

    DisplayTemplateRVO getCategoryTemplateMysql(DisplayTemplateSVO displayTemplateSVO) throws CustomException;
    List<DisplayCategoryRVO> getSpdpCategoryMysql(DisplayCategorySVO displayCategorySVO) throws CustomException;
    
    /**
     * 메인 배너 조회
     * @author soom1021
     * @since 2019. 9. 9.
     * @return
     */
    public RestResponse<MainBannerRVO> getMainBanner();
    
    /**
     * 카테고리명으로 카테고리 조회하기
     * @author soom1021
     * @since 2019. 10. 30.
     * @param displayCategorySVO
     * @return
     */
    RestResponse<DisplayCategoryRVO> getCategoryByName(DisplayCategorySVO displayCategorySVO);
    
    String getAgreePopExpireDay() throws RestException;

    String getAlphagiUrl();
    
    
    /**
     * 모바일라이브 툴팁 메시지 조회
     * 
     * @return
     */
    public List<String> getMlTooltip();

    /**
     * 헤더 GNB 색상 정보
     *
     * @return
     */
    public DisplayTopDrawRVO getTopDrawInfo();
}