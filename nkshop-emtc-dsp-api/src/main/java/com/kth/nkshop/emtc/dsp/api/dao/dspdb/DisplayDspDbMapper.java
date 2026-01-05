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

package com.kth.nkshop.emtc.dsp.api.dao.dspdb;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryProductSVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupSVO;
import com.kth.nkshop.emtc.domain.dsp.display.MainBannerRVO;
import com.kth.nkshop.emtc.domain.dsp.display.TimeDealRVO;
import com.kth.nkshop.emtc.domain.dsp.display.TimeDealSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerBrandRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentListWIthoutTemplateSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerExpoRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSpecialPlanRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2018. 12. 20.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 20.    JoHyunChul        최초작성
 *      </pre>
 */

@Mapper
@Repository
public interface DisplayDspDbMapper {
    /**
     * @param svo
     * @return
     */
    DisplayCategoryRVO getDisplayCategoryInfo(DisplayCategorySVO svo);
    
    /**
     * @param svo
     * @return
     */
    List<DisplayCategoryRVO> getAllLevelDisplayCategoryList(DisplayCategorySVO svo);
    
    /**
     * @param svo
     * @return
     */
    List<DisplayCategoryRVO> getChildDisplayCategoryList(DisplayCategorySVO svo);
    
    /**
     * @param svo
     * @return
     */
    int getDisplayCategoryProductListTotalCnt(DisplayCategoryProductSVO svo);
    
    /**
     * @param svo
     * @return
     */
    List<String> getDisplayCategoryProductList(DisplayCategoryProductSVO svo);
    /**
     * @param categoryId
     * @return
     */
    DisplayTemplateRVO getCategoryTemplate(DisplayTemplateSVO svo);

    /**
     * @param svo
     * @return
     */
    DisplayCornerRVO getCategoryCorner(DisplayCornerSVO svo);
    
    List<String> getDisplayCornerContentIds(DisplayCornerContentSVO svo);
    List<DisplayCornerSpecialPlanRVO> getDisplayCornerSpecialPlanList(DisplayCornerContentSVO svo);
    List<DisplayCornerBrandRVO> getDIsplayCornerBrandList(DisplayCornerContentSVO svo);
    List<DisplayCornerContentRVO> getDisplayCornerContentList(DisplayCornerContentSVO svo);

    /**
     * @param svo
     * @return
     */
    List<DisplayCategoryRVO> getNotDisplayCategory(DisplayCategorySVO svo);

    /**
     * @param popupSvo
     * @return
     */
    List<DisplayPopupRVO> getDisplayPopupList(DisplayPopupSVO popupSvo);

    /**
     * @param popupSvo
     * @return
     */
    List<DisplayPopupRVO> getCombineDisplayPopupList(DisplayPopupSVO popupSvo);
    
    /**
     * 기획전카테고리 조회
     * @author goldfish
     * @since 2019. 7. 19.
     * @param svo
     * @return
     */
    List<DisplayCategoryRVO> getSpdpCategoryRelatedContent(DisplayCategorySVO svo);
    
    /**
     * 이벤트카테고리 조회
     * @author goldfish
     * @since 2019. 7. 19.
     * @param svo
     * @return
     */
    List<DisplayCategoryRVO> getEventCategoryRelatedContent(DisplayCategorySVO svo);

    /**
     * 템플릿 없이 카테고리에 직접 연결된 전시구좌 컨텐츠 조회
     * 
     * @param svo
     * @return
     * @author removealot
     * @since 2019. 7. 10.
     */
	DisplayCornerRVO selectDisplayCornerContentListWIthoutTemplate(DisplayCornerContentListWIthoutTemplateSVO svo);
	
	/**
	 * 카테고리에 연결된 딜상품 목록 조회
	 * @author goldfish
	 * @since 2019. 7. 22.
	 * @param categorySvo
	 * @return
	 */
	List<String> selectDealprdByCategory(DisplayCategorySVO categorySvo);
    
    /**
     * 메인 배너 조회
     * @author soom1021
     * @since 2019. 8. 22.
     * @return
     */
    MainBannerRVO selectMainBanner();
    
    /**
     * 카테고리명으로 카테고리 조회하기
     * @author soom1021
     * @since 2019. 10. 30.
     * @param svo
     * @return
     */
    List<DisplayCategoryRVO> getCategoryByName(DisplayCategorySVO svo);
    
    /**
     * 타임딜 정보 조회
     * @author KJK
     * @since 2021. 3. 9.
     * @param svo
     * @return
     */
    TimeDealRVO getTimeDealInfo(TimeDealSVO svo);
    
    /**
     * 구좌노출정보 조회
     * @author KJK
     * @since 2021. 6. 21.
     * @param svo
     * @return
     */
    List<DisplayCornerExpoRVO> getDisplayCornerExpo(DisplayCornerContentSVO svo);
}
