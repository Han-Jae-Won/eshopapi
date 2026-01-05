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

import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoSVO;

/**
 * [class 설명]
 *
 * @author choijinu
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.19    choijinu        최초작성
 *      </pre>
 * @since 2019.03.19
 */
@Mapper
@Repository
public interface PgMidInfoMapper {
    /* PG사ID조회 */
    String getPgCoId(PgMidInfoSVO pgMidInfoSVO);
    
    /* PG사ID조회 */
    PgMidInfoRVO getPgMid(@Param("SVO")PgMidInfoSVO pgMidInfoSVO, @Param("pgCoId")String pgCoId, @Param("ordMdaTpCd")String ordMdaTpCd, @Param("orderSheetType")String orderSheetType);

    /**
     * 입금 만료일
     * @return
     */
    String selectVBankExpDate();

    String selectShopKey(MypageOrderPayRVO pay);

    String selectShopKeyNoIntfYn(MypageOrderPayRVO pay);

    String getGiftiShowPgCoId(int tmpOrdSeq);
}
