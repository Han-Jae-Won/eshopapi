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
package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.ord.dealer.DealerSharRtarDeliveryRVO;
import com.kth.nkshop.emtc.domain.ord.dealer.DealerSharRtarDeliverySVO;
import java.util.List;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018.12.18    yhmoon76        최초작성
 *      </pre>
 * @since 2018.12.18
 */
public interface DealerDeliveryService {
    List<DealerSharRtarDeliveryRVO> findDealerSharRtarDeliveryList(DealerSharRtarDeliverySVO dealerSharRtarDeliverySVO) throws RestException;

    List<DealerSharRtarDeliveryRVO> findDealerSharRtarDelivery() throws RestException;
}
