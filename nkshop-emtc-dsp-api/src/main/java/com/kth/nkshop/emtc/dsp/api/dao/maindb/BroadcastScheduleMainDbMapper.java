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
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.BroadcastScheduleWithProductRVO;

/**
 * 방송편성 오라클 db 매퍼
 *
 * @author removealot
 * @since 2019. 2. 18.
 * @version
 * @see
 *
 *      <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 2. 18.   removealot  최초 생성
 *      </pre>
 */
@Mapper
@Repository
public interface BroadcastScheduleMainDbMapper {

	/**
	 * TV쇼핑 편성 목록 개수 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 20.
	 * @param searchDate 검색 기준 일자
	 * @param imgSzClsfCds 이미지사이즈유형코드 목록
	 * @return
	 */
	int selectTvshoppingScheduleCount(@Param("searchDate") String searchDate);

	/**
	 * TV쇼핑 편성 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 20.
	 * @param searchStartDate 검색 시작일
	 * @param searchEndDate 검색 종료일
	 * @param imgSzClsfCds TODO
	 * @param ordMdaTpCd 주문매체구분코드
	 * @return
	 */
	List<BroadcastScheduleWithProductRVO> selectTvshoppingScheduleList(@Param("searchStartDate") String searchStartDate,
			@Param("searchEndDate") String searchEndDate, String[] imgSzClsfCds, @Param("ordMdaTpCd") String ordMdaTpCd);
}