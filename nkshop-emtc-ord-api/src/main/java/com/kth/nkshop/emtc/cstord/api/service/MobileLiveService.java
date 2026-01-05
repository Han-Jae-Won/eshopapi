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

package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveCstOrdRVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveCstOrdSVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveSalesInformationRVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveSalesInformationSVO;

import java.util.List;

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

public interface MobileLiveService {

    /**
     * 
     * @param svo
     * @return
     * @throws RestException
     */
	MobileLiveCstOrdRVO getCustomerOrder(MobileLiveCstOrdSVO svo) throws RestException;

    /**
     * 분당 판매정보 조회
     *
     * @param svo
     * @return
     * @throws RestException
     */
    List<MobileLiveSalesInformationRVO> getSalesInformationPerMinute(MobileLiveSalesInformationSVO svo) throws RestException;
}
