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

import java.util.ArrayList;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.alliance.*;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emtc.cstord.api.service.AllianceCsService;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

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
@RequestMapping(value = "/cs")
public class AllianceCsController extends DefaultAPIController{
    private static final Logger logger = LoggerFactory.getLogger(AllianceCsController.class);
    
    @Autowired
    private AllianceCsService csService;
    
    /**
     * <pre>
     * 1. 개요 : CS 정보 확인  API
     * 2. 처리내용 : 주문번호, 상품정보를 이용하여 CS 처리 상태를 조회한다.
     * </pre>
     * 
     * @Methoe Name : getCsInfo
     * @param version
     * @param ordId : 주문번호
     * @param prdId : 상품코드
     * @param allCsNo : 제휴CS번호
     * @param srId : K쇼핑CS번호
     * @return rvo
     */
    @ApiOperation(value = "CS 정보 확인  API", notes = "CS 정보 확인  API", response = AllianceCsRVO.class)
    @ApiResponses({
        @ApiResponse(code = 200, message = "CS정보 확인요청에 성공하였습니다.", response = AllianceCsRVO.class)
    })
    @Deprecated
    @RequestMapping(value = "/api/{version}/getCsInfo", method = RequestMethod.GET)
    @ResponseBody
    public AllianceCsRVO getCsInfo(
              @PathVariable("version") String version
            , @RequestParam(value = "orderNo", required = false) String ordId
            , @RequestParam(value = "goodsCode", required = false) String prdId
            , @RequestParam(value = "reqNo", required = false) String allCsNo
            , @RequestParam(value = "counselSeq", required = false) String srId
            ) throws RestException {
        AllianceCsRVO rvo = new AllianceCsRVO();
        
        // allCsNo와 srId 가 둘 중 하나는 있어야함 
        if(CommonUtil.nvl(allCsNo).contentEquals("") && CommonUtil.nvl(srId).contentEquals("")) {
            rvo.setCode("204");
            rvo.setResult("fail");
            rvo.setMessage("CS정보 확인에 필요한 요청번호가 없습니다.");
        } else {
            try {
                rvo = csService.getCsInfo(ordId, prdId, allCsNo, srId);
            } catch(Exception e) {
                rvo.setCode("999");
                rvo.setResult("fail");
                rvo.setMessage("Error : CS정보 확인 과정에서 오류가 발생되었습니다. - " + e.toString());
            }
        }
        
        return rvo;
    }
    
    /**
     * <pre>
     * 1. 개요 : CS 정보 입력 API
     * 2. 처리내용 : 주문번호, 구분값, 입력내용 및 요청번호를 이용하여 CS 정보를 입력한다.
     * </pre>
     * 
     * @Methoe Name : insertCsInfo
     * @param version
     * @param ordId
     * @param gubun
     * @param allCsNo
     * @return rvo
     */
    @ApiOperation(value = "CS 정보 입력  API", notes = "CS 정보 입력  API", response = AllianceSaveCsRVO.class)
    @ApiResponses({
        @ApiResponse(code = 200, message = "CS정보 입력처리에 성공하였습니다.", response = AllianceSaveCsRVO.class)
    })
    @Deprecated
    @RequestMapping(value = "/api/{version}/insertCsInfo", method = RequestMethod.POST)
    @ResponseBody
    public AllianceSaveCsRVO insertCsInfo(
            HttpServletRequest req
            , @PathVariable("version") String version
            , @RequestParam(value = "orderNo", required = true) String ordId
            , @RequestParam(value = "gu", required = true) String gubun
            , @RequestParam(value = "reqNo", required = true, defaultValue="") String allCsNo
            , @Valid @RequestBody AllianceSaveCsSVO svo
            ) throws RestException {
        AllianceSaveCsRVO rvo = new AllianceSaveCsRVO();
        String gu = gubun;
        List<AllianceCsOrderSVO> orderList = new ArrayList<AllianceCsOrderSVO>();
            try {
                orderList = svo.getOrderList();
                rvo = csService.insertCsInfo(ordId, "", gu, allCsNo, orderList, svo, req);
            } catch(Exception e) {
                logger.error("Error : " + e.toString());
                rvo.setCode("999");
                rvo.setResult("fail");
                rvo.setMessage("Error : CS정보 확인 과정에서 오류가 발생되었습니다. - " + e.toString());
            }
        
        return rvo;
    }

    @RequestMapping(value = "/api/inquiries/{srId}", method = RequestMethod.GET)
    @ResponseBody
    public RestResponse<AllianceSrRVO> getSrInfo(
            @PathVariable("srId") String srId
    ) throws RestException {
        RestResponse<AllianceSrRVO> restResponse = new RestResponse<>();

        AllianceSrRVO rvo = csService.getSrList(srId);

        restResponse.setResultCode(rvo.getCode());
        restResponse.setResultMessage(rvo.getMessage());
        restResponse.setData(rvo);

        return restResponse;
    }

    @RequestMapping(value = "/api/inquiries", method = RequestMethod.POST)
    @ResponseBody
    public RestResponse<AllianceSaveSrRVO> createSrInfo(
            HttpServletRequest request
            , @Valid @RequestBody AllianceSaveSrSVO svo
    ) throws RestException {
        RestResponse<AllianceSaveSrRVO> restResponse = new RestResponse<>();
        AllianceSaveSrRVO rvo = csService.createSrInfo(svo, request);

        restResponse.setResultCode(rvo.getCode());
        restResponse.setResultMessage(rvo.getMessage());
        restResponse.setData(rvo);

        return restResponse;
    }
    
}
