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
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.alliance.AllianceCancelDoFlagRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceOrderdtVO;
import com.kth.nkshop.emtc.domain.alliance.PayCounselVO;
import com.kth.nkshop.emtc.domain.alliance.PayOrderGoodsVO;
import com.kth.nkshop.emtc.domain.alliance.PayOrderPromoVO;
import com.kth.nkshop.emtc.domain.alliance.PayOrderReceiptsVO;
import com.kth.nkshop.emtc.domain.alliance.PayOrderShipCostVO;
import com.kth.nkshop.emtc.domain.alliance.PayOrderStockVO;
import com.kth.nkshop.emtc.domain.alliance.PayOrderdtVO;
import com.kth.nkshop.emtc.domain.alliance.PayOrdermVO;
import com.kth.nkshop.emtc.domain.alliance.PayPromoVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderProductSVO;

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
public interface AllianceOrderMapper {
    
    String getCustNoForOrderNo(@Param("ordId") String ordId);
    
    void updateOrderReceiverSeq(@Param("ordId") String ordId, @Param("dlvAddrSeq")String dlvAddrSeq);
    
    void updateordershipCostReceiverSeq(@Param("ordId") String ordId, @Param("dlvAddrSeq")String dlvAddrSeq);
    
    AllianceCancelDoFlagRVO getTorderdtDoFlag(@Param("ordId") String ordId, @Param("ordSeq")String ordSeq);
    
    Map<String, Object> getOrderYn(@Param("gOrderNo") String gOrderNo, @Param("prdId")String prdId);
    
    List<Map<String, Object>> getOrderDtList(@Param("ordId") String ordId);
    
    Map<String, Object> getGoodsPriceInfo(@Param("prdId") String prdId, @Param("prdPcSeq") String prdPcSeq);

    String selectEntpMasterCode(@Param("entpCode") String entpCode);
    
    double selectPayGoodsMarginRate(@Param("prdId") String prdId);
    
    List<PayPromoVO> selectPayPromoList(@Param("prdId") String prdId, @Param("salePrice") int salePrice);
    
    String selectPayOrderNo();
    
    int insertPayOrderm(PayOrdermVO orderm);
    
    int updateFirstOrderDate(Map<String,Object> param);
    
    int updateLastOrderDate(Map<String,Object> updateMap);
    
    int insertPayOrderGoods(PayOrderGoodsVO og);
    
    int insertPayOrderdt(PayOrderdtVO dt);
    
    int insertPayOrderreceipts(PayOrderReceiptsVO ors);
    
    String selectPayReceiptsNo();
    
    int deletePayCounselByOrderNo(PayCounselVO counsel);
    
    int updatePayOrderStockRegister10(PayOrderStockVO stock);
    
    int updatePayOrderStockRegister20(PayOrderStockVO stock);
    
    int updatePayOrderStockEnd(PayOrderStockVO stock);
    
    String selectPayOrderPromoSeq();
    
    int insertPayOrderPromo(PayOrderPromoVO promo);

    int insertShopBrnPromo(PayOrderPromoVO promo);
    
    String selectPayOrderShipSeq(@Param("ordId") String ordId);
    
    int insertPayOrderShipCost(PayOrderShipCostVO orderShipcost);
    
    List<Map<String, Object>> getOrderGoodsName(@Param("ordId") String ordId);
    
    int getShipCnt(@Param("ordId") String ordId);
    
    Map<String, Object> getReceiverSeqInfo(@Param("cstId") String cstId, @Param("ordId") String ordId);
    
    //재고 상세등록
    int insertOrdStockDetail(PayOrderStockVO stock);
    
    OrderProductSVO getStkoDlv(@Param("prdId") String prdId);
    
    String selectFeeRtAmntTpCd(@Param("intgEventId") String intgEventId, @Param("prdId") String prdId);
    
    List<String> selectCanceldtOrderWSeq(@Param("ordId") String ordId);
    
    List<String> selectReturnClaimdtOrderWSeqNew(@Param("ordId") String ordId);
    
    String selectGoodsSelectNo();
    
    int selectCancelBeforeShipment(@Param("alliance") String alliance, @Param("ordId") String ordId);
    
    int insertEmcAllCoOrdNoX(@Param("mediaCode") String mediaCode, @Param("allianceOrderNo") String allianceOrderNo);
    
    int getOrderStatsCheck(@Param("ordId") String ordId);
    
    int selectEmcAllCoOrdNoX(@Param("mediaCode") String mediaCode, @Param("allianceOrderNo") String allianceOrderNo);
    
    int selectOrderCnt(@Param("prdId") String prdId, @Param("gOrderNo") String gOrderNo);
    
    String selectGfPrsClsfCd(String prdId);    // 사은품의 매입유형코드값을 가져오는 query 추가 2020-03-31 by Andrew Kim
    
    List<Map<String, Object>> selectDlvInfoList(String prdId);    // 매입유형코드 및 배송방식 유형코드 가져오는 query 추가 2020-04-06 by Andrew Kim
    
    Map<String, Object> selectGfBuyCost(String prdId, String prdPcSeq);    // 사은품의 매입원가 확인용 query 추가 2020-04-06 by Andrew Kim
    
    String getDlvfSeq(String prdId);    // 교환/반품 시 배송비 조회에 사용될 상품의 배송비 일련번호 조회 query 추가 2020-05-14 by Andrew Kim

    int selectOptionCount(String untPrdId);
    
    void updateOrderStatus(Map<String, Object> orderStsMap);
    
    void updatePayComplete(Map<String, Object> orderStsMap);
    
    String selectMdUsrId(Map<String,  Object> paramMap);

	List<AllianceOrderdtVO> selectRefundOrderList(String ordId);

    String selectOssSlPc(@Param("prdId") String prdId, @Param("crncyTpCd")String crncyTpCd);

    void updateGiftOrderStatus(Map<String, Object> orderStsMap);

    Map<String, Object> selectOrderSeqStatus(@Param("ordId") String ordId, @Param("ordSeq")String ordSeq);

    String selectOrderIdByAlliance (@Param("allCoOrdNo") String allCoOrdNo);

    List<Map<String, Object>> selectOrderDetailList (@Param("ordId") String ordId);

    String selectOrderStatus(@Param("ordId") String ordId, @Param("ordSeq")String ordSeq);
}