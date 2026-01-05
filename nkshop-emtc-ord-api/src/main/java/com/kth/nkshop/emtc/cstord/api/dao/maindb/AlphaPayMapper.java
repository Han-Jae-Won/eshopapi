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

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.alphaPay.*;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.ord.order.BankCodeVO;
import com.kth.nkshop.emtc.domain.ord.order.CardCodeVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderCustomerJoinSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.*;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 알파페이 mapper
 *
 * @author hwoh
 * @since 2023. 04. 27.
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
public interface AlphaPayMapper {
    /**
     * 고객정보 조회
     * @param vo
     * @return
     */
    AlphaPayCstInfoVO selectOneCstInfo(AlphaPayCstInfoVO vo);

    /**
     * 알파페이 고객정보 조회
     * @param vo
     * @return
     */
    AlphaPayCstCtlVO selectOneAlphaPayCstInfo(AlphaPayCstCtlVO vo);

    int mergeAlphaPayCstInfo(AlphaPayCstCtlVO vo);

    /**
     * 대표결제수단 조회
     * @param vo
     * @return
     */
    AlphaPayMnsCtlVO selectOneAlphaPayMnsInfo(AlphaPayMnsCtlVO vo);

    /**
     * 배송지 조회
     * @param vo
     * @return
     */
    List<CustomerDeliveryAddressDetailRVO> selectListQuickPayDlvrAddr(CustomerDeliveryAddressSVO svo);

    /* 사용가능 쿠폰목록 조회 */

    /* 적립금 조회 */
    SavePointSummaryRVO selectOneQuickPaySavePoint(SavePointSummarySVO svo);

    /* 알파포인트 조회 */
    AlphaPointSummaryRVO selectOneQuickPayAlphaPoint(AlphaPointSummarySVO svo);

    /**
     * 간편결제 사용여부 변경
     * @param vo
     * @return
     */
    int updatePrmptPayUseYn(AlphaPayCstCtlVO vo);

    /**
     * 생체인증 사용여부 변경
     * @param vo
     * @return
     */
    int updateBioCrtfUseYn(AlphaPayCstCtlVO vo);

    /**
     * 알파페이 탈퇴
     * @param vo
     * @return
     */
    void updateAlphaPayCstInfo(AlphaPayCstCtlVO vo);

    /**
     * 대표결제수단 저장
     * @param vo
     * @return
     */
    int mergeAlphaPayMnsInfo(AlphaPayMnsCtlVO vo);

    /**
     * 대표결제수단 삭제
     * @param vo
     * @return
     */
    int deleteAlphaPayMnsInfo(AlphaPayMnsCtlVO vo);

    /**
     * 현금영수증 발급 설정
     * @param vo
     * @return
     */
    int updateCashReceipt(AlphaPayCstCtlVO vo);

    /**
     * AS-IS 알파페이 가입자 여부 조회
     * @param vo
     * @return
     */
    AlphaPayCustomerInfoRVO getAlphaPayCtl(AlphaPaySchMemSVO vo);

    /**
     * AS-IS 토스 카드코드 매핑리스트
     * @param vo
     * @return
     */
    List<Map<String, String>> getCardCode();

    /**
     * AS-IS 토스 은행코드 매핑리스트
     * @param vo
     * @return
     */
    List<Map<String, String>> getBankCode();

    /**
     * AS-IS 알파페이 키 조회
     * @param vo
     * @return
     */
    AlphaPayGetKeyRVO getAlphaPayKey(AlphaPayGetKeySVO svo);

    /**
     * MID로 SecretKey 조회
     * @param vo
     * @return
     */

    Map<String, String> getShopInfoForMid(String mid);
}
