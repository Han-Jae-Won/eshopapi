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

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.kth.nkshop.emc.common.alliance.util.CodeConstants;
import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emtc.cstord.api.service.AllianceECouponOrderService;
import com.kth.nkshop.emtc.cstord.api.service.AllianceOrderCreateService;
import com.kth.nkshop.emtc.domain.alliance.*;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayPayinfosSVO;
import com.kth.nkshop.emtc.domain.alphaPay.OrderAlphaPayPayInfosRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointRVO;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import com.kth.nkshop.emc.common.alliance.util.ConvertUtil;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.AllianceOrderService;
import com.kth.nkshop.emtc.cstord.api.service.AllianceOrderV2Service;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * [class 설명]
 *
 * @author seo9093
 * @since 2019. 5. 3.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 3.    seo9093        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/order")
public class AllianceOrderController{
    private static final Logger logger = LoggerFactory.getLogger(AllianceOrderController.class);

    @Autowired
    private AllianceOrderService allianceOrderService;

    @Autowired
    private AllianceOrderV2Service allianceOrderV2Service;

    @Autowired
    private AllianceECouponOrderService allianceECouponOrderService;

    @Autowired
    private AllianceOrderCreateService allianceOrderCreateService;

    @RequestMapping(value = "/api/deploy", method = RequestMethod.GET)
    @ResponseBody
    public RestResponse<String> deploy() {
        RestResponse<String> restResponse = new RestResponse<>();
        restResponse.setResult(HttpStatus.OK, "20251210");
        return restResponse;
    }

    /**
     * <pre>
     * 1. 개요 : 주문정보 입력 처리 API
     * 2. 처리내용 : 제휴몰 주문정보를 입력처리한다.
     * </pre>
     *
     * @Methoe Name : insertOrder
     * @param req
     * @param res
     * @param version
     * @param oDataList
     * @return
     */
    @ApiOperation(value = "주문정보 입력  API",
            notes = "주문정보 입력  API"
    )
    @ApiResponses(value = {
            @ApiResponse(code = 200,
                    message = "주문정보 입력에 성공하였습니다."),
    }
    )
    @Deprecated
    @RequestMapping(value = "/api/{version}/insertOrder", method = RequestMethod.POST)
    @ResponseBody
    public AllianceOrderRVO insertOrder(
            HttpServletRequest req
            , HttpServletResponse res
            , @PathVariable("version") String version
            , @Valid @RequestBody AllianceOrderRequestSVO oDataList
    ) throws RestException {
        AllianceOrderRVO rvo = new AllianceOrderRVO();

        logger.error("에러아님 전문 확인용/insertOrder 시작 >>> {}", ConvertUtil.objectToJson(oDataList));

        if(!"".equals(version) && null != version) {
            if("1.0".equals(version)) {
                try {
                    rvo = allianceOrderService.insertOrder(oDataList, req, res);
                } catch(Exception e) {
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    logger.error("Error : 주문정보 입력 과정에서 오류가 발생되었습니다. - " + e.toString());
                    rvo.setCode("204");
                    rvo.setResult("fail");
                    rvo.setMessage("주문정보 입력에 실패하였습니다. - " + e.toString());
                    //resultMap.put("info", null);
                }
            } else if("2.0".equals(version)) {
                try {
                    rvo = allianceOrderV2Service.insertOrder(oDataList, req, res);
                } catch(Exception e) {
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    logger.error("Error : 주문정보 입력 과정에서 오류가 발생되었습니다. - " + e.toString());
                    rvo.setCode("204");
                    rvo.setResult("fail");
                    rvo.setMessage("주문정보 입력에 실패하였습니다. - " + e.toString());
                    //resultMap.put("info", null);
                }
            } else {
                logger.info("API 버전 정보가 잘못되었습니다.");
                rvo.setCode("300");
                rvo.setResult("fail");
                rvo.setMessage("API 버전 정보가 잘못되었습니다.");
                //resultMap.put("info", null);
            }
        } else {
            logger.info("API 버전 정보가 없습니다.");
            rvo.setCode("301");
            rvo.setResult("fail");
            rvo.setMessage("API 버전 정보가 없습니다.");
            //resultMap.put("info", null);
        }

        logger.debug("/insertOrder 완료 >>> " + ConvertUtil.objectToJson(rvo));

        return rvo;
    }


    @ApiOperation(value = "이쿠폰 주문정보 입력  API",
            notes = "이쿠폰 주문정보 입력  API"
    )
    @ApiResponses(value = {
            @ApiResponse(code = 200,
                    message = "주문정보 입력에 성공하였습니다."),
    }
    )
    @RequestMapping(value = "/api/{version}/insertECouponOrder", method = RequestMethod.POST)
    @ResponseBody
    public AllianceOrderRVO insertECouponOrder(
            HttpServletRequest req
            , HttpServletResponse res
            , @PathVariable("version") String version
            , @Valid @RequestBody AllianceOrderRequestSVO oDataList
    ) throws RestException {
        AllianceOrderRVO rvo = new AllianceOrderRVO();

        logger.error("에러아님 전문 확인용/insertECouponOrder 시작 >>> {}", ConvertUtil.objectToJson(oDataList));

        if (!"".equals(version) && null != version) {
            if ("1.0".equals(version)) {
                try {
                    rvo = allianceECouponOrderService.insertECouponOrder(oDataList, req, res);
                } catch(Exception e) {
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    logger.error("Error : 주문정보 입력 과정에서 오류가 발생되었습니다. - " + e.toString());
                    rvo.setCode("204");
                    rvo.setResult("fail");
                    rvo.setMessage("주문정보 입력에 실패하였습니다. - " + e.toString());
                    //resultMap.put("info", null);
                }
            } else {
                logger.info("API 버전 정보가 잘못되었습니다.");
                rvo.setCode("300");
                rvo.setResult("fail");
                rvo.setMessage("API 버전 정보가 잘못되었습니다.");
                //resultMap.put("info", null);
            }
        } else {
            logger.info("API 버전 정보가 없습니다.");
            rvo.setCode("301");
            rvo.setResult("fail");
            rvo.setMessage("API 버전 정보가 없습니다.");
            //resultMap.put("info", null);
        }

        logger.debug("/insertECouponOrder 완료 >>> " + ConvertUtil.objectToJson(rvo));

        return rvo;
    }

    /**
     * <pre>
     * 1. 개요 : 주문정보 입력 처리 API
     * 2. 처리내용 : 제휴몰 주문접수 -> 주문결제완료 처리한다.
     * </pre>
     *
     * @Methoe Name : paymentOrder
     * @return
     */
    @RequestMapping(value = "/api/orders/{orderId}/{orderSeq}/payment/complete", method = RequestMethod.PATCH)
    @ResponseBody
    public RestResponse<AllianceOrderCreateRVO> paymentOrder (
            @PathVariable("orderId") String orderId,
            @PathVariable("orderSeq") String orderSeq) throws RestException {
        RestResponse<AllianceOrderCreateRVO> restResponse = new RestResponse<>();

        logger.error("전문 확인용 payment/complete 시작 >>> {}, {}", orderId, orderSeq);

        AllianceOrderCreateRVO paymentResult = allianceOrderCreateService.paymentOrder(orderId, orderSeq);

        if ("success".equals(paymentResult.getResult())) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(paymentResult);
        } else {
            restResponse.setResultCode(paymentResult.getCode());
            restResponse.setResultMessage(paymentResult.getMessage());
        }

        return restResponse;
    }

    /**
     * <pre>
     * 1. 개요 : 주문정보 입력 처리 API
     * 2. 처리내용 : 제휴몰 주문정보를 입력처리한다.
     * </pre>
     *
     * @Methoe Name : createOrder
     * @param orderRequest
     * @return
     */
    @RequestMapping(value = "/api/orders", method = RequestMethod.POST)
    @ResponseBody
    public RestResponse<AllianceOrderCreateRVO> createOrder (@RequestBody AllianceOrderCreateSVO orderRequest, HttpServletRequest request) {
        RestResponse<AllianceOrderCreateRVO> restResponse = new RestResponse<>();

        logger.error("전문 확인용 /orders 시작 >>> {}", ConvertUtil.objectToJson(orderRequest));

        AllianceOrderCreateRVO createOrderResult = allianceOrderCreateService.createOrder(orderRequest, request);
        if ("success".equals(createOrderResult.getResult())) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(createOrderResult);
        } else {
            restResponse.setResultCode(createOrderResult.getCode());
            restResponse.setResultMessage(createOrderResult.getMessage());
            if ("409".equals(createOrderResult.getCode())) {
                restResponse.setData(createOrderResult);
            }
        }

        return restResponse;
    }

    @RequestMapping(value = "/api/orders/{orderId}/{orderSeq}/status", method = RequestMethod.GET)
    @ResponseBody
    public RestResponse<Map<String, String>> getOrderStatus(
            @PathVariable("orderId") String orderId,
            @PathVariable("orderSeq") String orderSeq
    ){
        RestResponse<Map<String, String>> restResponse = new RestResponse();

        String status = allianceOrderService.selectOrderStatus(orderId, orderSeq);

        if (StringUtil.isEmpty(status)) {
            restResponse.setResult(HttpStatus.NOT_FOUND, "주문이 없습니다.");
        } else {
            restResponse.setResult(HttpStatus.OK, "정상적으로 처리되었습니다.");
            restResponse.setData(new HashMap<String, String>() {{put("status", status);}});
        }

        return restResponse;
    }
}
