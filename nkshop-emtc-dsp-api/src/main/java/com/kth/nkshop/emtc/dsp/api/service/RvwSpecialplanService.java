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

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 리뷰기획전 API Service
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
	RvwSpecialplanRVO getRvwSpecialplanDetail(@Valid RvwSpecialplanSVO svo);

	/**
	 * 리뷰기획전 인기방송 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO spdpId, expoMmrClsfCd, replayExpoCont
	 * @return List<RvwProductRVO>
	 * @throws 
	 */
	List<RvwProductRVO> getPgmVodList(@Valid RvwSpecialplanSVO svo);

	/**
	 * 편성 정보 목록 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO spdpId, expoMmrClsfCd, replayExpoCont
	 * @return List<RvwPgmRVO>
	 * @throws
	 */
	List<RvwPgmRVO> getPgmList(@Valid RvwSpecialplanSVO svo);

	/**
	 * 편성 상품 목록 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO brdSchdId, expoMmrClsfCd
	 * @return List<RvwProductRVO>
	 * @throws
	 */
	List<RvwProductRVO> getPgmProductList(@Valid RvwSpecialplanSVO svo);

	/**
	 * 리뷰 목록 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanCmntSVO brdSchdId, expoMmrClsfCd
	 * @return PagingVO<RvwSpecialplanCmntRVO>
	 * @throws
	 */
	PagingVO<RvwSpecialplanCmntRVO> getRvwCmntList(@Valid RvwSpecialplanCmntSVO svo);

	/**
	 * 리뷰 등록
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanCmntSVO
	 * @return RestResponse
	 * @throws
	 */
	RestResponse<RvwPromotionRVO> regRvwCmnt(@Valid RvwSpecialplanCmntSVO svo);

	/**
	 * 리뷰 수정
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanCmntSVO
	 * @return RestResponse
	 * @throws
	 */
	RestResponse<?> modifyRvwCmnt(@Valid RvwSpecialplanCmntSVO svo);

	/**
	 * 리뷰 삭제
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanCmntSVO
	 * @return boolean
	 * @throws
	 */
	boolean removeRvwCmnt(@Valid RvwSpecialplanCmntSVO svo);

	/**
	 * 리뷰기획전 상세 조회 (방송프로그램ID 조건으로 조회)
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO brdPgmId
	 * @return RvwSpecialplanRVO
	 * @throws
	 */
	RvwSpecialplanRVO getRvwSpecialplanDetailByPgmId(@Valid RvwSpecialplanSVO svo);
	
	/**
	 * 리뷰기획전 추천상품 조회
	 *
	 * @author
	 * @since 2025.02.06.
	 * @param RvwSpecialplanCtntCtlSVO
	 * @return RvwSpecialplanCtntWithProductRVO
	 * @throws
	 */
	RvwSpecialplanCtntWithProductRVO getRvwSpecialplanCtnt(@Valid RvwSpecialplanCtntCtlSVO svo);

	/**
	 * 리뷰기획전 상세정보 조회 신규 생성
	 *
	 * @author
	 * @since 2025.05.29.
	 * @param RvwSpecialplanSVO
	 * @return RvwSpecialplanRVO
	 * @throws
	 */
	List<RvwSpecialplanRVO> selectRvwSpecialplanDetailList(@Valid RvwSpecialplanSVO svo);


	/**
	 * 리뷰 목록 조회 (답글리스트 포함)
	 *
	 * @author
	 * @since 2025. 7. 3.
	 * @param RvwSpecialplanCmntSVO brdSchdId, expoMmrClsfCd
	 * @return PagingVO<RvwSpecialplanCmntRVO>
	 * @throws
	 */
	PagingVO<RvwSpecialplanCmntRVO> getPgmRvwList(@Valid RvwSpecialplanCmntSVO svo);


	/**
	 * 리뷰 등록
	 *
	 * @author
	 * @since  2025. 7. 3.
	 * @param RvwSpecialplanCmntSVO
	 * @return RestResponse
	 * @throws
	 */
	RestResponse<RvwPromotionRVO> regPgmRvw(@Valid RvwSpecialplanCmntSVO svo) throws RestException;

}
