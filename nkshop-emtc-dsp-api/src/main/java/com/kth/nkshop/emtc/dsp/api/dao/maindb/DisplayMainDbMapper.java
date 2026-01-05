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

package com.kth.nkshop.emtc.dsp.api.dao.maindb;

import java.util.List;

import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryBannerRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayPrdCountByCtgrRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.GftsPopularBrndRVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryProductRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryProductSVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupAllRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupSVO;
import com.kth.nkshop.emtc.domain.dsp.display.WishAndBasketProductRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerBrandRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO;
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
public interface DisplayMainDbMapper {
    DisplayTemplateRVO getDisplayTempalte(DisplayTemplateSVO svo);
    DisplayCornerRVO getDisplayCorner(DisplayCornerSVO svo);
    
    int getDisplayCornerContentListTotalCnt(DisplayCornerContentSVO svo);
    List<DisplayCornerContentRVO> getDisplayCornerContentList(DisplayCornerContentSVO svo);
    
    int getDisplayCornerProductListTotalCnt(DisplayCornerContentSVO svo);
    List<DisplayCornerProductRVO> getDisplayCornerProductList(DisplayCornerContentSVO svo);
    
    int getDisplayCornerSpecialPlanListTotalCnt(DisplayCornerContentSVO svo);
    List<DisplayCornerSpecialPlanRVO> getDisplayCornerSpecialPlanList(DisplayCornerContentSVO svo);
    
    int getDIsplayCornerBrandListTotalCnt(DisplayCornerContentSVO svo);
    List<DisplayCornerBrandRVO> getDIsplayCornerBrandList(DisplayCornerContentSVO svo);

    List<DisplayCategoryRVO> getAllLevelDisplayCategoryList(DisplayCategorySVO svo);
    List<DisplayCategoryRVO> getRootDisplayCategoryList(@Param("svo") DisplayCategorySVO svo, @Param("giftshowRootCtgrCdId") String giftshowRootCtgrCdId);
    List<DisplayCategoryRVO> getChildDisplayCategoryList(DisplayCategorySVO svo);

    int getDisplayCategoryProductListTotalCnt(DisplayCategoryProductSVO svo);
    List<DisplayCategoryProductRVO> getDisplayCategoryProductList(DisplayCategoryProductSVO svo);
    
    
    /**
     * @param categoryId
     * @return
     */
    DisplayTemplateRVO getCategoryTemplate(DisplayTemplateSVO svo);
    /**
     * @param contentsSvo
     * @return
     */
    List<String> getDisplayCornerProducts(DisplayCornerContentSVO contentsSvo);
    /**
     * @param svo
     * @return
     */
    List<DisplayCategoryRVO> getNotDisplayCategory(DisplayCategorySVO svo);
    /**
     * @param svo
     * @return
     */
    List<DisplayCornerRVO> getCategoryCorner(DisplayTemplateSVO svo);
    
    WishAndBasketProductRVO getWishAndBasketProduct(DisplayTemplateSVO svo);

    List<DisplayCategoryBannerRVO> get1DepthCategoryBannerList(@Param("ctgrCdId") String ctgrCdId, @Param("expoChnlTpCd") String expoChnlTpCd);

    List<DisplayPrdCountByCtgrRVO> selectPrdCountByCtgr(List<String> ctgrCdIdList);
    List<GftsPopularBrndRVO> selectGiftshowBrandInfoList(List<String> brndIdList);
    List<DisplayPopupAllRVO> getDisplayPopupAllList(DisplayPopupSVO svo);
    List<DisplayPopupAllRVO> getDisplayPopupAllianceList(DisplayPopupSVO svo);
    DisplayPopupAllRVO getDisplayPreviewPopup(DisplayPopupSVO svo);
}
