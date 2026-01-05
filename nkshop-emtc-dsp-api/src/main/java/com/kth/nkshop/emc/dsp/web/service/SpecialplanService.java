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
import java.util.Map;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.specialplan.*;

/**
 * 기획전 서비스
 *
 * @author removealot
 * @since 2019. 4. 4.
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 4. 4.   removealot  최초 생성
 * </pre>
 */
public interface SpecialplanService {

	/**
	 * 카테고리나 상품과 연관된 기획전 목록 조회
	 * 
	 * @param svo
	 * @return
	 * @author removealot
	 * @since 2019. 4. 4.
	 */
	RestResponse<PagingVO<SpecialplanMasterWithUnitRVO>> getSpecialplanList(SpecialplanListSVO svo);

    /**
     * @param specialplanMasterSvo
     * @return
     */
    RestResponse<SpecialplanMasterWithTopContentsRVO> getSpecialplan(SpecialplanMasterSVO specialplanMasterSvo);

    /**
     * @param specialplanContentsSvo
     * @return
     */
    RestResponse<SpecialplanDetailWithContentsRVO> getSpecialplanDetail(SpecialplanContentsSVO specialplanContentsSvo);

    /**
     * @param specialplanListSvo
     * @return
     */
    RestResponse<List<SpecialplanListWithProductRVO>> getSpecialplanListWithProducts(SpecialplanListSVO specialplanListSvo);
    
    /**
     * @param specialplanListSvo
     * @return
     */
    RestResponse<List<SpecialplanListWithProductRVO>> getSpecialplanListWithProductsForBest(SpecialplanListSVO specialplanListSvo);

    /**
     * @param specialplanMasterSvo
     * @return
     */
    RestResponse<SpecialplanTopContentsWithProductRVO> getSpecialplanTopContents(SpecialplanMasterSVO specialplanMasterSvo);

    /**
     * @param specialplanContentsSvo
     * @return
     */
    RestResponse<List<SpecialplanDetailWithContentsRVO>> getSpecialplanContents(SpecialplanContentsSVO specialplanContentsSvo);
//    RestResponse<SpecialplanDetailWithContentsRVO> getSpecialplanContents(SpecialplanContentsSVO specialplanContentsSvo);

    RestResponse<SpecialplanBzetRVO> provideBzetGrade(SpecialplanBzetSVO svo);

    boolean isRvwSpecialplan(String spdpId);

    boolean isReadySpecialplan(String spdpId);
}
