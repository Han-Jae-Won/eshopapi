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

import java.math.BigDecimal;
import java.util.List;

import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.common.PromotionSystemConfigDateRVO;
import com.kth.nkshop.emtc.domain.ord.order.BankCodeVO;
import com.kth.nkshop.emtc.domain.ord.order.CardCodeVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderCustomerJoinSVO;

/**
 * 주문 mapper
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
public interface OrderMapper {
    
    /**
     * 공통코드조회
     * @param svo
     * @return
     */
    List<CommCodeVO> selectCommCode(String codeGrpId);
    
    
    /**
     * 신규 주문번호 조회
     * 
     * @return
     */
    String getNewOrderId();

    /**
     * 신용카드 관리 ID 정보 조회
     * @return
     */
    List<CardCodeVO> selectCardCdInfo();

    /**
     * 은행코드 관리 ID 정보 조회
     * @return
     */
    List<BankCodeVO> selectBankCdInfo();


    /**
     * PG사 카드 코드 조회
     *
     * @param pgMidInfoRVO
     * @return
     */
    String selectPgCardCode(PgMidInfoRVO pgMidInfoRVO);

    CardMasterRVO selectCardMaster(CardMasterSVO cardMasterSVO);
    BankMasterRVO selectBankMaster(BankMasterSVO bankMasterSVO);

    /**
     * pg 카드 코드 조회
     * @param pgBankCodeSVO
     * @return
     */
    String selectPgBankCode(PgBankCodeSVO pgBankCodeSVO);

    /**
     * PG사 은행 코드 조회
     *
     * @param pgMidInfoRVO
     * @return
     */
    String selectPgBankdCode(PgMidInfoRVO pgMidInfoRVO);
    
    /**
     * @param orderCustomerJoinSVO
     */
    void insertJoinCustomerMtr(OrderCustomerJoinSVO orderCustomerJoinSVO);
    /**
     * @param orderCustomerJoinSVO
     */
    void insertJoinCustomerDtl(OrderCustomerJoinSVO orderCustomerJoinSVO);
    /**
     * @param orderCustomerJoinSVO
     */
    void insertJoinCustomerEtcDtl(OrderCustomerJoinSVO orderCustomerJoinSVO);
    /**
     * @param orderCustomerJoinSVO
     */
    void insertJoinCustomerTelno(OrderCustomerJoinSVO orderCustomerJoinSVO);

    BigDecimal selectOrderCheckAmt(PayTransVO payTransVO);
    
    /**
     * TV HUB 은행사 코드 
     * 
     * @param 
     * @return 
     * @exception
     */
    String selectTvHubBankCode(PgBankCodeSVO pgBankCodeSVO);
    
    /**
     * BO코드 조회
     * 
     * @param 
     * @return 
     * @exception
     */
    List<CommCodeVO> selectBOCodeInfo(CommCodeVO svo);
    
    /**
     * confing code 조회 
     * 
     * @param 
     * @return 
     * @exception
     */
    List<CommCodeVO> selectConfigCode(String codeGrpId);
    
    
    /**
     * config code 조회(DATE)
     * 
     * @param code
     * @return
     */
    PromotionSystemConfigDateRVO selectDateSystemConfig(String code);
    
    /**
     * KSHOPSR-15148 휴일 알림톡 메시지
     * @param prdList
     * @return
     */
    List<DlvCsHolidayMessageRVO> selectDlvCsHolidayMessage(@Param("prdList") List<String> prdList);

    List<CommCodeVO> selectDisplayConfigCode(String codeGrpId);

}
