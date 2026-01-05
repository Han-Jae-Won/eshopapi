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

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.*;

import java.util.List;

/**
 * 리뷰 기획전 Service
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
public interface RvwSpecialplanService {

	/**
	 * 리뷰기획전 상세 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO spdpId, expoMdaTpCd, expoMmrClsfCd
	 * @return RvwSpecialplanRVO
	 * @throws 
	 */
	RestResponse<RvwSpecialplanRVO> getRvwSpecialplanDetail(RvwSpecialplanSVO svo);

	/**
	 * 리뷰기획전 인기방송 목록 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO spdpId, expoMmrClsfCd, replayExpoCont
	 * @return List<RvwProductRVO>
	 * @throws
	 */
	RestResponse<List<RvwProductRVO>> getPgmVodList(RvwSpecialplanSVO svo);

	/**
	 * 편성 정보 목록 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO spdpId, type
	 * @return List<RvwPgmRVO>
	 * @throws
	 */
	RestResponse<List<RvwPgmRVO>> getPgmList(RvwSpecialplanSVO svo);
	
	/**
	 * 편성 상품 목록 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO brdSchdId, expoMmrClsfCd
	 * @return List<RvwProductRVO>
	 * @throws
	 */
	RestResponse<List<RvwProductRVO>> getPgmProductList(RvwSpecialplanSVO svo);

	/**
	 * 리뷰 목록 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanCmntSVO
	 * @return PagingVO<RvwSpecialplanCmntRVO>
	 * @throws
	 */
	RestResponse<PagingVO<RvwSpecialplanCmntRVO>> getRvwCmntList(RvwSpecialplanCmntSVO svo);

	/**
	 * 리뷰 등록
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanCmntSVO
	 * @return RestResponse
	 * @throws
	 */
	RestResponse<RvwPromotionRVO> regRvwCmnt(RvwSpecialplanCmntSVO svo) throws RestException;

	/**
	 * 리뷰 수정
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanCmntSVO
	 * @return RestResponse
	 * @throws
	 */
	RestResponse<?> modifyRvwCmnt(RvwSpecialplanCmntSVO svo) throws RestException;

	/**
	 * 리뷰 삭제
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanCmntSVO
	 * @return RestResponse
	 * @throws
	 */
	RestResponse<?> removeRvwCmnt(RvwSpecialplanCmntSVO svo) throws RestException;
	
	/**
	 * 리뷰기획전 추천상품 조회
	 *
	 * @author
	 * @since 2025.02.06.
	 * @param RvwSpecialplanCtntCtlSVO
	 * @return RestResponse
	 * @throws
	 */
	RestResponse<RvwSpecialplanCtntWithProductRVO> getRvwSpecialplanCtnt(RvwSpecialplanCtntCtlSVO svo) throws RestException;
}
