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

import com.kth.nkshop.emtc.domain.ord.dealer.DealerSharRtarDeliveryRVO;
import com.kth.nkshop.emtc.domain.ord.dealer.DealerSharRtarDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.dealer.PayPostVO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * [class 설명] 
 *
 * @author yhmoon76
 * @since 2018.12.18
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018.12.18    yhmoon76        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface DealerDeliveryMapper {

    List<DealerSharRtarDeliveryRVO> selectDealerSharRtarDeliveryList(DealerSharRtarDeliverySVO dealerSharRtarDeliverySVO);

    List<DealerSharRtarDeliveryRVO> selectDealerSharRtarDelivery();

    PayPostVO selectPostByJibun(Map<String, Object> params);

    PayPostVO selectPostByRoad(Map<String, Object> params);

    String getBdcode(Map<String, Object> params);
}
