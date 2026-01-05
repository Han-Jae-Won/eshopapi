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
package com.kth.nkshop.emc.cstord.web.service.impl;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.DealerDeliveryTestService;
import com.kth.nkshop.emtc.domain.ord.dealer.DealerSharRtarDeliveryRVO;
import com.kth.nkshop.emtc.domain.ord.dealer.DealerSharRtarDeliverySVO;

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
 * 2018.12.21    yhmoon76        최초작성
 *      </pre>
 * @since 2018.12.21
 */
@Service
public class DealerDeliveryTestServiceImpl implements DealerDeliveryTestService {
    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    @Override
    public List<DealerSharRtarDeliveryRVO> findDealerSharRtarDeliveryList(DealerSharRtarDeliverySVO dealerSharRtarDeliverySVO) throws RestException {
        List<DealerSharRtarDeliveryRVO> dealerSharRtarDeliveryRVOList = null;

        try {
            dealerSharRtarDeliveryRVOList = ((ResponseEntity<List<DealerSharRtarDeliveryRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/dealerDelivery/dealerSharRtarDeliveryList", dealerSharRtarDeliverySVO, ArrayList.class, restUtil.getHeader())).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw e;
            }
        }
        return dealerSharRtarDeliveryRVOList;
    }
}
