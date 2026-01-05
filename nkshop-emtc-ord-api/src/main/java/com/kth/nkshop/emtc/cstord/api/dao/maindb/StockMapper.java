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

package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.ord.orderPay.OrderStockSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StkoDlvArrDateSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockFunCallSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockOrdSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockSVO;

/**
 * 재고 처리 mapper
 *
 * @author Dorothy
 * @since 2019. 1. 21.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 21.    Dorothy        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface StockMapper {

	StockRVO getStockPrdInfo (String prdId);    // 조회 시 사용하는 상품코드 : DP_PRD_ID
	
	/**
	 * 재고조회 함수 호출 
	 * @param svo
	 * @return
	 */
    StockRVO getStockFunCallInfo (StockFunCallSVO svo);    // 조회 시 사용하는 상품코드 : PrdId, untSeq, stockOrdClsfCd

    List<StockRVO> getDirectPrdOrdPssQty (StockSVO svo);

    List<StockRVO> getConsignmentPrdOrdPssQty (StockSVO svo);

    List<StockRVO> getNormalPrdOrdPssQty (StockSVO svo);

    /**
     * 주문재고 상세 저장
     *
     * @param svo
     */
    void insertOrdStockDetail(StockOrdSVO svo);

    int updateOrdStockDetail(StockOrdSVO svo);

    int deleteOrdStockDetail(StockOrdSVO svo);

    String checkFulSplyPlan(StkoDlvArrDateSVO sdVO);

    String checkFulPrdMaxStkoDd3040(StkoDlvArrDateSVO sdVO);

    String checkFulPrdMaxStkoDd1020(StkoDlvArrDateSVO sdVO);

    String checkFulDlrHdy(StkoDlvArrDateSVO sdVO);
    
    void selectSpFulOrdDlvArrDay(Map<String, Object> paramMap);
    
    
    List<StockRVO> getTvshoppingDirectPrdOrdPssQty (StockSVO svo);

    List<StockRVO> getTvshoppingConsignmentPrdOrdPssQty (StockSVO svo);

    List<StockRVO> getTvshoppingNormalPrdOrdPssQty (StockSVO svo);

    /**
     * 해당 주문건으로 상담수량이 잡혀있는지 조회
     * 
     * @param 
     * @return 
     * @exception
     */
    int selectOrderCounselQty (StockOrdSVO svo);
    
    /**
     * 재고체크 - EMC_ORD_STOCK_T 재고 테이블 조회(동일상품인경우 sum(ordQty))
     * 
     * @param 
     * @return 
     * @exception
     */
    List<OrderStockSVO> selectOrderStockCheckList (int tmpOrdSeq);

    /**
     * 상품의 전시상품코드, 판매순위 및 하위상품 포함 여부 조회 2021-10-15 by Andrew Kim
     * @param paramMap
     * @return
     */
    List<Map<String, Object>> getDetailPrdInfo(Map<String, Object> paramMap);
}
