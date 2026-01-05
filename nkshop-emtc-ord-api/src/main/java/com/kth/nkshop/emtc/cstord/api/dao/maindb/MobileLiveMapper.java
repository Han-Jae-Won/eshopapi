/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */

package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import java.util.List;

import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveSalesInformationRVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveSalesInformationSVO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveCstOrdSVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveOrdPrdRVO;

/**
 * [class 설명] 
 *
 * @author choijinu
 * @since 2019. 9. 24.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 9. 24.    choijinu        최초작성
 *      </pre>
 */

@Mapper
@Repository
public interface MobileLiveMapper {

    /**
     * SMS 템플릿을 가져온다.
     * @param mailGWSVO
     * @return
     */
    List<MobileLiveOrdPrdRVO> selectCustomerOrder(MobileLiveCstOrdSVO svo);

    /**
     * 분당 판매정보 조회
     * @param svo
     * @return
     */
    List<MobileLiveSalesInformationRVO> selectSalesInformationPerMinute(MobileLiveSalesInformationSVO svo);
}
