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
import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwProductRVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.BroadcastScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.CurrentTvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvPlusScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvPlusScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductSVO;

/**
 * 팩상품 전시 db sql 매퍼
 *
 * @author removealot
 * @since 2019. 2. 7.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 2. 7.   removealot  최초 생성
 * </pre>
 */
@Mapper
@Repository
public interface BroadcastScheduleDspDbMapper {

    /**
     * @param svo
     * @return
     */
    int selectTvShoppingScheduleCount(TvshoppingScheduleSVO svo);

    /**
     * @param svo
     * @return
     */
    List<TvshoppingScheduleWithProductRVO> selectTvShoppingScheduleList(TvshoppingScheduleSVO svo);
    
    /**
     * 
     * @param svo
     * @return
     */
    TvshoppingScheduleWithProductRVO selectCurrentTvShoppingScheduleProduct(TvshoppingScheduleSVO svo);
    
    /**
     * 
     * @param svo
     * @return
     */
    TvshoppingScheduleWithProductRVO selectCertainCurrentTvShoppingScheduleProduct(TvshoppingScheduleSVO svo);
    
    /**
     * @param svo
     * @return
     */
    int selectTvPlusScheduleCount(@Valid TvPlusScheduleSVO svo);

    /**
     * @param svo
     * @return
     */
    List<TvPlusScheduleWithProductRVO> selectTvPlusScheduleList(@Valid TvPlusScheduleSVO svo);
    
    /**
     * @param svo
     * @return
     */
    TvPlusScheduleWithProductRVO selectCurrentTvPlusScheduleList(@Valid TvPlusScheduleSVO svo);
    
    /**
     * @param svo
     * @return
     */
    List<TvshoppingScheduleWithProductRVO> selectTvShoppingScheduleListForActionBar(TvshoppingScheduleSVO svo);
    
    /**
     * @param svo
     * @return
     */
    int selectTvShoppingScheduleCountForActionBar(TvshoppingScheduleSVO svo);

    List<RvwProductRVO> selectScheduleShorFormVodList(List<String> allBrdSchdIds);
}
