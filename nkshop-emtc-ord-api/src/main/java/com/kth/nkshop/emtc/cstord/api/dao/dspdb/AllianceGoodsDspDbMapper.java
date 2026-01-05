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

package com.kth.nkshop.emtc.cstord.api.dao.dspdb;

import com.kth.nkshop.emtc.domain.alliance.PromotionHistoryVO;
import com.kth.nkshop.emtc.domain.alliance.SalePriceHistoryVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionRVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * [class 설명] 
 *
 * @author sehun
 * @since 2019. 5. 27.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 27.    sehun        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface AllianceGoodsDspDbMapper {

    /**
     * 제휴 ARS 자동할인 제외 이력 등록 여부 조회
     * @param allianceCd
     * @param productId
     * @return int
     */
    int isExistsArsExceptProductHistory(
            @Param("allianceCd") String allianceCd, @Param("productId") String productId);

    SalePriceHistoryVO selectLastSalePriceHistory(
            @Param("allianceCd") String allianceCd, @Param("productId") String productId, @Param("orderDate") String orderDate);

    SalePriceHistoryVO selectLastSalePrice(@Param("productId") String productId, @Param("orderDate") String orderDate, @Param("salePrice") BigDecimal salePrice);

    PromotionHistoryVO selectLastPromotionHistory(
            @Param("allianceCd") String allianceCd, @Param("productId") String productId, @Param("orderDate") String orderDate);

    SalePriceHistoryVO selectLastSalePriceHistoryForTams(
            @Param("allianceCd") String allianceCd, @Param("productId") String productId, @Param("orderDate") String orderDate);

    PromotionHistoryVO selectLastPromotionHistoryForTams(
            @Param("allianceCd") String allianceCd, @Param("productId") String productId, @Param("orderDate") String orderDate);
    
    PromotionRVO selectPromotionByHistory(@Param("intgEventId") String intgEventId);

    String isValidPromotion(@Param("orderDate") String orderDate, @Param("intgEventId") String intgEventId);

    boolean isOnAirProduct(@Param("prdId") String prdId);

}
