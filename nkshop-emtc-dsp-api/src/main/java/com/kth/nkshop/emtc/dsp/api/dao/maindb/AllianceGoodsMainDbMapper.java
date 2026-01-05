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
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import com.kth.nkshop.emtc.domain.alliance.AllianceBroadCastScheduleInfoRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSearchGoodsAbleQtyRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSearchGoodsEnteuserRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSearchGoodsInfoRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockSVO;

/**
 * [class 설명] 
 *
 * @author seo9093
 * @since 2019. 5. 3.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 3.    seo9093        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface AllianceGoodsMainDbMapper {
    
    List<AllianceSearchGoodsInfoRVO> getGoodsInfo(@Param("prdId") String prdId);
    
    List<AllianceSearchGoodsAbleQtyRVO> getOrderAbleQty(@Param("prdId") String prdId);
    
    List<AllianceSearchGoodsEnteuserRVO> getEntpuserAll(@Param("startRow") String startRow, @Param("endRow") String endRow);
    
    List<AllianceSearchGoodsEnteuserRVO> getEntpuserDay();
    
    List<AllianceSearchGoodsEnteuserRVO> getEntpuserByCode(@Param("dlrId") String dlrId, @Param("entpManSeq") String entpManSeq);

    List<AllianceSearchGoodsEnteuserRVO> selectShippingReturnCenterDayList ();

    List<AllianceSearchGoodsEnteuserRVO> selectShippingReturnCenterList (
            @Param("dlrId") String dlrId, @Param("sharCrrSeq") String sharCrrSeq, @Param("rtarCrrSeq") String rtarCrrSeq);
    
    List<AllianceBroadCastScheduleInfoRVO> getBroadCastSchedule(Map<String, Object> selectMap);
    
    StockRVO getStockPrdInfo(@Param("prdId") String prdId);
    
    List<StockRVO> getDirectPrdOrdPssQty (StockSVO svo);

    List<StockRVO> getConsignmentPrdOrdPssQty (StockSVO svo);

    List<StockRVO> getNormalPrdOrdPssQty (StockSVO svo);
    
    String selectFeeRtAmntTpCd(@Param("intgEventId") String intgEventId, @Param("prdId") String prdId);

	List<AllianceSearchGoodsAbleQtyRVO> newGetOrderAbleQty(@Param("prdId") String prdId);
}
