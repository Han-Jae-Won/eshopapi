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

import com.kth.nkshop.emtc.domain.alliance.AllianceOrderLinkHistoryRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceOrderLinkRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceOrderLinkSVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * [class 설명]
 *
 * @author JoHyunChul
 * @since 2019. 5. 20.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 20.    JoHyunChul        최초작성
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

}