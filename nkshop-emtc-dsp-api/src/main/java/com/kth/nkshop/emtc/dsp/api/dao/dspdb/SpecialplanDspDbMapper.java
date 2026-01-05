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

import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanContentsSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanDetailContentsWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanDetailWithContentsRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterWithTopContentsRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterWithUnitRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanTopContentsWithProductRVO;

/**
 * 기획전 전시 db sql 매퍼
 *
 * @author removealot
 * @since 2019. 1. 25.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 1. 25.  removealot  최초 생성
 * </pre>
 */
@Mapper
@Repository
public interface SpecialplanDspDbMapper {
	/**
	 * 카테고리별 기획전 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 1. 25.
	 * @param svo
	 * @return
	 */
	List<SpecialplanMasterWithUnitRVO> selectSpecialplanList(SpecialplanListSVO svo);
	
	/**
	 * 기획전 한 건 조회
	 * 
	 * @author removealot
	 * @since 2019. 1. 25.
	 * @param svo
	 * @return
	 */
	List<SpecialplanMasterWithTopContentsRVO> selectSpecialplan(SpecialplanMasterSVO svo);
	
	/**
	 * 
	 * 
	 * @author removealot
	 * @since 2019. 1. 25.
	 * @param svo
	 * @return
	 */
	List<SpecialplanDetailContentsWithProductRVO> selectSpecialplanContentsList(SpecialplanContentsSVO svo);

    /**
     * @param svo
     * @return
     */
    List<SpecialplanListWithProductRVO> selectSpecialplanListByCategory(SpecialplanListSVO svo);

    /**
     * @param svo
     * @return
     */
    SpecialplanTopContentsWithProductRVO selectSpecialplanTopContents(SpecialplanMasterSVO svo);

    /**
     * @param svo
     * @return
     */
    List<SpecialplanDetailWithContentsRVO> selectSpecialplanContents(SpecialplanContentsSVO svo);
//    SpecialplanDetailWithContentsRVO selectSpecialplanContents(SpecialplanContentsSVO svo);
    
    /**
     * @author soom1021
     * @since 2019. 10. 25.
     * @param svo
     * @return
     */
    List<SpecialplanListWithProductRVO> selectSpecialplanListForSearch(SpecialplanListSVO svo);

	/**
	 * @author minsung.lee
	 * @since 2024. 7. 22.
	 * @param svo
	 * @return
	 */
	boolean isRvwSpecialplan(String spdpId);

	/**
	 * @author minsung.lee
	 * @since 2024. 7. 22.
	 * @param svo
	 * @return
	 */
	boolean isReadySpecialplan(String spdpId);
}
