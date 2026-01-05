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

import com.kth.nkshop.emtc.domain.alliance.AllianceOrderLinkDetailRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceOrderLinkHistoryRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceOrderLinkRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceOrderLinkSVO;
import com.kth.nkshop.emtc.domain.dsp.board.*;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquirySVO;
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
public interface AllianceOrderDspDbMapper {

    /**
     *
     * @param svo
     * @return
     */
    List<AllianceOrderLinkRVO> getOrderLink(AllianceOrderLinkSVO svo);

    /**
     *
     * @param svo
     * @return
     */
    AllianceOrderLinkDetailRVO getOrderLinkDetail(AllianceOrderLinkSVO svo);

    /**
     *
     * @param svo
     * @return
     */
    List<AllianceOrderLinkHistoryRVO> getOrderLinkHistoryList(AllianceOrderLinkSVO svo);

}