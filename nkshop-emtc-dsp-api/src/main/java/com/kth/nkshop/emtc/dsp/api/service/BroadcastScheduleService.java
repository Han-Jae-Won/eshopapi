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

import java.time.LocalDateTime;
import java.util.List;

import javax.validation.Valid;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.BroadcastScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.CurrentTvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvPlusScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvPlusScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;

/**
 * 방송편성 API 서비스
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
public interface BroadcastScheduleService {

	/**
	 * TV쇼핑 편성 목록 개수 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 20.
	 * @param searchDate 검색 기준 일자
	 * @return
	 */
	int getTvshoppingScheduleCount(String searchDate);

	/**
	 * TV쇼핑 편성 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 20.
	 * @param searchStartDate 검색시작일자
	 * @param searchEndDate 검색종료일자
	 * @param clientMediaType 클라이언트 기기 매체
	 * @param now 현재 시각
	 * @param sessionCstClsfCd 세션에서 가져온 회원유형코드. 이 값을 생략하면 일반회원으로 간주함
	 * @return
	 * @throws RestException 
	 */
	List<BroadcastScheduleWithProductRVO> getTvshoppingScheduleList(String searchStartDate, String searchEndDate,
			ClientMediaType clientMediaType, LocalDateTime now, String cstId, String sessionCstClsfCd) throws RestException;

    /**
     * @param svo
     * @return
     */
    int getTvShoppingScheduleCount(@Valid TvshoppingScheduleSVO svo);

    /**
     * @param svo
     * @return
     */
    List<TvshoppingScheduleWithProductRVO> getTvShoppingScheduleList(TvshoppingScheduleSVO svo);
    
    
    TvshoppingScheduleWithProductRVO getCurrentTvShoppingScheduleProduct(TvshoppingScheduleSVO svo);
    
    TvshoppingScheduleWithProductRVO getCertainCurrentTvShoppingScheduleProduct(TvshoppingScheduleSVO svo);
    
    /**
     * @param svo
     * @return
     */
    int getTvPlusScheduleCount(@Valid TvPlusScheduleSVO svo);

    /**
     * @param svo
     * @return
     */
    List<TvPlusScheduleWithProductRVO> getTvPlusScheduleList(@Valid TvPlusScheduleSVO svo);
    
    /**
     * 
     * @param svo
     * @return
     */
    TvPlusScheduleWithProductRVO getCurrentTvPlusScheduleProduct(TvPlusScheduleSVO svo);
    
    List<TvshoppingScheduleWithProductRVO> getTvShoppingScheduleListForActionBar(TvshoppingScheduleSVO svo);
    
    /**
     * @param svo
     * @return
     */
    int getTvShoppingScheduleCountForActionBar(@Valid TvshoppingScheduleSVO svo);
    
    List<ProductSummaryRVO> onAirTvShoppingProductList(String brdSchdId);
    
    String getOnAirToolTip(TvshoppingScheduleSVO svo);

    List<TvshoppingScheduleWithProductRVO> getScheduleTvShoppingScheduleList(TvshoppingScheduleSVO svo);

    List<TvPlusScheduleWithProductRVO> getScheduleTvPlusScheduleList(@Valid TvPlusScheduleSVO svo);

}
