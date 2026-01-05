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

import com.kth.nkshop.emtc.cstord.api.service.AllianceChangeV2Service;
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
import com.kth.nkshop.emc.common.alliance.util.ConvertUtil;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emtc.cstord.api.service.AllianceChangeService;
import com.kth.nkshop.emtc.domain.alliance.AllianceCsOrderSVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSaveCsRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSaveCsSVO;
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
@RequestMapping(value = "/change")
public class AllianceChangeController extends DefaultAPIController{
    private static final Logger logger = LoggerFactory.getLogger(AllianceChangeController.class);
    
    @Autowired
    private AllianceChangeService changeService;

    @Autowired
    private AllianceChangeV2Service changeV2Service;
    
    /**
     * <pre>
     * 1. 개요 : 교환 처리 API
     * 2. 처리내용 : 주문번호, 상품정보 및 CS 요청 내용을 이용하여 교환 신청을 진행한다.
     * </pre>
     * 
     * @Methoe Name : change
     * @param version
     * @param ordId
     * @param alliance
     * @return rvo
     */
    @ApiOperation(value = "교환/환불요청  API", notes = "교환/환불요청  API", response = AllianceSaveCsRVO.class)
    @ApiResponses({
        @ApiResponse(code = 200, message = "교환/환불요청에 성공하였습니다.", response = AllianceSaveCsRVO.class)
    })
    @RequestMapping(value = "/api/{version}/change", method = RequestMethod.POST)
    @ResponseBody
    public AllianceSaveCsRVO change(
            HttpServletRequest req
            , @PathVariable("version") String version
            , @RequestParam(value = "orderNo", required = true) String ordId
            , @RequestParam(value = "alliance", required = false, defaultValue="GMARKET") String alliance
            , @Valid @RequestBody AllianceSaveCsSVO svo
            ) throws RestException {
        AllianceSaveCsRVO rvo = new AllianceSaveCsRVO();
        
        logger.debug("/change 교환/환불요청 시작 >>> " + ConvertUtil.objectToJson(svo));
        logger.debug("/change orderNo >>> " + ordId);
        logger.debug("/change alliance >>> " + alliance);
        List<AllianceCsOrderSVO> orderList = new ArrayList<AllianceCsOrderSVO>();
        if(!CommonUtil.nvl(ordId).contentEquals("")) {
            if(!CommonUtil.nvl(svo).contentEquals("")) {
                if("1.0".equals(version)) {
                    try {
                        orderList = svo.getOrderList();
                        rvo = changeService.insertChange(ordId, alliance, orderList, svo, req);
                    } catch(Exception e) {
                        logger.error("Error : " + e.toString());
                        rvo.setCode("999");
                        rvo.setResult("fail");
                        rvo.setMessage("Error : 교환/환불 신청 과정에서 오류가 발생 되었습니다. - " + e.toString());
                    }
                } else if("2.0".equals(version)) {
                    try {
                        rvo = changeV2Service.insertChange(ordId, alliance, svo.getOrderList(), svo, req);
                    } catch(Exception e) {
                        logger.error("Error : " + e.toString());
                        rvo.setCode("999");
                        rvo.setResult("fail");
                        rvo.setMessage("Error : 교환/환불 신청 과정에서 오류가 발생 되었습니다. - " + e.toString());
                    }
                } else {
                    logger.info("API 버전 정보가 잘못되었습니다.");
                    rvo.setCode("300");
                    rvo.setResult("fail");
                    rvo.setMessage("API 버전 정보가 잘못되었습니다.");
                }
            } else {
                rvo.setCode("204");
                rvo.setResult("fail");
                rvo.setMessage("교환 신청에 필요한 정보가 없습니다.");
            }
        } else {
            rvo.setCode("204");
            rvo.setResult("fail");
            rvo.setMessage("주문번호가 없습니다.");
        }
        logger.debug("/change 교환/환불요청 끝 >>> " + ConvertUtil.objectToJson(rvo));
        
        return rvo;
    }
    
}
