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
package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.impl.DealerDeliveryServiceImpl;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.dealer.DealerSharRtarDeliveryRVO;
import com.kth.nkshop.emtc.domain.ord.dealer.DealerSharRtarDeliverySVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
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
@RestController
@RequestMapping(value = "/dealerDelivery")
@Api(value = "/dealerDelivery", description = "협력사 배송지")
@ApiResponses({
        @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class)
})
public class DealerDeliveryController extends DefaultAPIController {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(DealerDeliveryController.class);

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private DealerDeliveryServiceImpl dealerDeliveryService;

    /**
     * @param dealerSharRtarDeliverySVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "출고지/회수지 정보조회", notes = "출고지/회수지 정보 조회 합니다.", response = DealerSharRtarDeliveryRVO[].class)
    @RequestMapping(value = "/dealerSharRtarDeliveryList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "출고지/회수지 정보조회", response = DealerSharRtarDeliveryRVO[].class)
    })
    @ResponseBody
    public RestResponse<List<DealerSharRtarDeliveryRVO>> dealerSharRtarDeliveryList(@Valid @RequestBody DealerSharRtarDeliverySVO dealerSharRtarDeliverySVO) throws RestException {
        List<DealerSharRtarDeliveryRVO> rvos = null;
        if ("Y".equals(dealerSharRtarDeliverySVO.getAllYn())) {
            if (dealerSharRtarDeliverySVO.getEndRow() == 0) {
                throw new RestException("400", "endRow 는 0 보다 큰값이어야 합니다.");
            } else if (dealerSharRtarDeliverySVO.getStartRow() >= dealerSharRtarDeliverySVO.getEndRow()) {
                throw new RestException("400", "endRow 는 startRow 보다 큰값이어야 합니다.");
            }
            rvos = dealerDeliveryService.findDealerSharRtarDeliveryList(dealerSharRtarDeliverySVO);
        } else {
            rvos = dealerDeliveryService.findDealerSharRtarDelivery();
        }
        if (rvos == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvos, HttpStatus.OK, messageSource);
        }
    }
}
