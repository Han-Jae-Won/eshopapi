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

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.alliance.AlliancePayGoodsRVO;
import com.kth.nkshop.emtc.domain.alliance.PayGiftGoodsVO;
import com.kth.nkshop.emtc.domain.alliance.PayGoodsdtVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMasterRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockSVO;

/**
 * [class 설명] 
 *
 * @author seo9093
 * @since 2019. 5. 10.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 10.    seo9093        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface AllianceGoodsMapper {
    
    AlliancePayGoodsRVO selectPayGoods(@Param("orderMedia") String orderMedia, @Param("mediaCode") String mediaCode, @Param("membGb") String membGb, @Param("prdId") String prdId, @Param("emYn") String emYn, @Param("mediaGb") String mediaGb, @Param("nonMemberYn") String nonMemberYn, @Param("prdPcSeq") String prdPcSeq);
    
    PayGoodsdtVO selectPayGoodsdtByGoodsCode(@Param("prdId") String prdId, @Param("untPrdId") String untPrdId, @Param("stockChkPlace") String stockChkPlace);
    
    List<PayGiftGoodsVO> selectPayGiftGoodsByPromoNo(@Param("promoNo") String promoNo,@Param("goodsCode") String goodsCode);
    
    StockRVO getStockPrdInfo(@Param("prdId") String prdId);
    
    List<StockRVO> getDirectPrdOrdPssQty (StockSVO svo);

    List<StockRVO> getConsignmentPrdOrdPssQty (StockSVO svo);

    List<StockRVO> getNormalPrdOrdPssQty (StockSVO svo);

    ProductMasterRVO selectDlvArTpCd(String prdId);

    /** 환율 조회 */
	double selectDirectExchangeRate(String currency);
	
}
