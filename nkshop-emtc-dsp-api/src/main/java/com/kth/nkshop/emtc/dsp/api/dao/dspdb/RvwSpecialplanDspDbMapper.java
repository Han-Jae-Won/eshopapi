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

import com.kth.nkshop.emtc.domain.dsp.display.DspPgmRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.*;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 리뷰기획전 SQL Mapper
 *
 * @author minsung.lee
 * @since 2024. 7. 28.
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2024. 7. 28.   minsung.lee  최초 생성
 * </pre>
 */
@Mapper
@Repository
public interface RvwSpecialplanDspDbMapper {
	RvwSpecialplanRVO selectRvwSpecialplanDetail(RvwSpecialplanSVO svo);
	List<RvwProductRVO> selectPgmVodList(RvwSpecialplanSVO svo);
	List<RvwPgmRVO> selectPgmList(RvwSpecialplanSVO svo);
	List<RvwProductRVO> selectPgmProductList(RvwSpecialplanSVO svo);
	RvwSpecialplanRVO selectRvwSpecialplanDetailByPgmId(RvwSpecialplanSVO svo);
	RvwPromotionRVO selectRvwSpecialplanEventInfo(RvwSpecialplanCmntSVO svo);
	List<RvwSpecialplanCtntCtlRVO> selectRvwSpecialplanCtnt(RvwSpecialplanCtntCtlSVO svo);
	List<RvwSpecialplanRVO> selectRvwSpecialplanDetailList(RvwSpecialplanSVO svo);
	List<DspPgmRVO> selectDspPgmList(RvwSpecialplanSVO svo);

	RvwPromotionRVO selectPgmRvwEventInfo(RvwSpecialplanCmntSVO svo);
}
