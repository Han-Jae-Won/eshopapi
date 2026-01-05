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

package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.alliance.util.CodeConstants;
import com.kth.nkshop.emc.common.alliance.util.ConvertUtil;
import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emtc.cstord.api.service.*;
import com.kth.nkshop.emtc.domain.alliance.*;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [class 설명]
 *
 * @author seo9093
 * @since 2019. 5. 10.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 10.    seo9093        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/claim")
public class AllianceClaimController extends DefaultAPIController {
    private static final Logger logger = LoggerFactory.getLogger(AllianceClaimController.class);

    @Autowired
    private AllianceClaimService allianceClaimService;

    /**
     * <pre>
     * 1. 개요 : 결제취소 처리 API
     * 2. 처리내용 : 주문번호와 구분자값 및 상품정보를 이용하여 결제취소, 반품 처리를 진행한다.
     * </pre>
     *
     * @Methoe Name : cancelOrder
     * @param request
     * @param claimRequest
     * @return
     */
    @RequestMapping(value = "/api/orders/{orderId}/cancel", method = RequestMethod.POST)
    public RestResponse<AllianceOrderClaimRVO> cancelOrder(
            @PathVariable("orderId") String orderId,
            HttpServletRequest request,
            @RequestBody AllianceOrderClaimSVO claimRequest
    ) throws RestException {
        logger.error("전문 확인용 /cancel 시작 >>> {}", ConvertUtil.objectToJson(claimRequest));

        RestResponse<AllianceOrderClaimRVO> restResponse = new RestResponse<>();
        AllianceOrderClaimRVO cancelResult = allianceClaimService.cancelOrder(orderId, claimRequest, request);

        if ("success".equals(cancelResult.getResult())) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(cancelResult);
        } else {
            restResponse.setResultCode(cancelResult.getCode());
            restResponse.setResultMessage(cancelResult.getMessage());
        }

        return restResponse;
    }

    @RequestMapping(value = "/api/orders/{orderId}/return", method = RequestMethod.POST)
    public RestResponse<AllianceOrderClaimRVO> returnOrder(
            @PathVariable("orderId") String orderId,
            HttpServletRequest request,
            @RequestBody AllianceOrderClaimSVO claimRequest
    ) throws RestException {
        logger.error("전문 확인용 /return 시작 >>> {}", ConvertUtil.objectToJson(claimRequest));

        RestResponse<AllianceOrderClaimRVO> restResponse = new RestResponse<>();

        AllianceOrderClaimRVO returnResult = allianceClaimService.returnOrder(orderId, claimRequest, request);

        if ("success".equals(returnResult.getResult())) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(returnResult);
        } else {
            restResponse.setResultCode(returnResult.getCode());
            restResponse.setResultMessage(returnResult.getMessage());
        }

        return restResponse;
    }

    @RequestMapping(value = "/api/orders/{orgOrdId}/{orgOrdSeq}/withdrawal", method = RequestMethod.PATCH)
    public RestResponse withdrawalReturn(
            @PathVariable("orgOrdId") String orgOrdId,
            @PathVariable("orgOrdSeq") String orgOrdSeq,
            @RequestParam(value = "allCoOrdNo", required = false) String allCoOrdNo
    ) {
        RestResponse restResponse = new RestResponse();

        AllianceCancelWithdrawalRVO rvo = allianceClaimService.withdrawalReturn(orgOrdId, orgOrdSeq, allCoOrdNo);

        restResponse.setResultCode(rvo.getCode());
        restResponse.setResultMessage(rvo.getMessage());

        return restResponse;
    }

}
