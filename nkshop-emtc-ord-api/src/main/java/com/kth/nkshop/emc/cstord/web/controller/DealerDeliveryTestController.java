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
package com.kth.nkshop.emc.cstord.web.controller;

import java.util.List;
import javax.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.cstord.web.service.impl.DealerDeliveryTestServiceImpl;
import com.kth.nkshop.emtc.domain.ord.dealer.DealerSharRtarDeliveryRVO;
import com.kth.nkshop.emtc.domain.ord.dealer.DealerSharRtarDeliverySVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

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
@RestController
@RequestMapping(value = "/dealerDelivery")
@Api(value = "/dealerDelivery", description = "협력사 배송지")
@ApiResponses({
        @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class)
})
public class DealerDeliveryTestController {
    /* Logger */
    //private static final Logger LOG = LoggerFactory.getLogger(BasketTestController.class);

    @Autowired
    private DealerDeliveryTestServiceImpl dealerDeliveryTestService;

    /**
     * @param dealerSharRtarDeliverySVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "출고지/회수지 정보조회", notes = "출고지/회수지 정보 조회 합니다.", response = DealerSharRtarDeliveryRVO[].class)
    @RequestMapping(value = "/api/dealerSharRtarDeliveryList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "출고지/회수지 정보조회", response = DealerSharRtarDeliveryRVO[].class)
    })
    @ResponseBody
    public List<DealerSharRtarDeliveryRVO> dealerSharRtarDeliveryList(@Valid @RequestBody DealerSharRtarDeliverySVO dealerSharRtarDeliverySVO) throws RestException {
        return dealerDeliveryTestService.findDealerSharRtarDeliveryList(dealerSharRtarDeliverySVO);
    }
}
