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
import javax.validation.Valid;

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
import com.kth.nkshop.emtc.cstord.api.service.AllianceAddressService;
import com.kth.nkshop.emtc.domain.alliance.AllianceModifyAddrRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSearchAddrRVO;
import com.kth.nkshop.emtc.domain.cst.address.AllianceModifyAddrSVO;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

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
@RequestMapping(value = "/address")
public class AllianceAddressController extends DefaultAPIController {
    private static final Logger logger = LoggerFactory.getLogger(AllianceAddressController.class);
    
    @Autowired
    private AllianceAddressService addressService;
    
    /**
     * <pre>
     * 1. 개요 : 배송지 조회 처리 API
     * 2. 처리내용 : 주문번호를 이용하여 고객의 배송지를 조회한다.
     * </pre>
     * 
     * @Methoe Name : getReceiverAddress
     * @param version
     * @param orderNo
     * @param goodsCode
     * @param goodsdtCode
     * @return rvo
     */
    @ApiOperation(value = "제휴사 주문 배송지 조회", notes = "제휴사 주문 배송지 조회 합니다.", response = AllianceSearchAddrRVO.class)
    @ApiResponses({
        @ApiResponse(code = 200, message = "배송지 조회에 성공하였습니다.", response = AllianceSearchAddrRVO.class)
    })
    @RequestMapping(value = "/api/{version}/getAddress", method = RequestMethod.GET)
    @ResponseBody
    public AllianceSearchAddrRVO getReceiverAddress(
              @PathVariable("version") String version
            , @RequestParam(value = "orderNo", required = false) String ordId
            , @RequestParam(value = "goodsCode", required = false) String prdId
            , @RequestParam(value = "goodsdtCode", required = false) String untPrdId
            , @RequestParam(value = "gu", required = false, defaultValue="101") String gu
            ) throws RestException {
        AllianceSearchAddrRVO rvo = new AllianceSearchAddrRVO();
        
        if(CommonUtil.nvl(ordId).contentEquals("")) {
            rvo.setCode("204");
            rvo.setResult("fail");
            rvo.setMessage("배송지 조회에 필요한 주문번호가 없습니다.");
        } else {
            
            if(CommonUtil.nvl(prdId).contentEquals("") && CommonUtil.nvl(untPrdId).contentEquals("")) {
                rvo.setCode("204");
                rvo.setResult("fail");
                rvo.setMessage("배송지 조회에 필요한 상품정보가 없습니다.");
            } else {
                try {
                    rvo = addressService.getReceiverAddress(ordId, prdId, untPrdId, gu);
                    
                    if(!CommonUtil.nvl(rvo).contentEquals("")) {
                        return rvo;
                    } else {
                        rvo.setCode("204");
                        rvo.setResult("fail");
                        rvo.setMessage("배송지 정보가 없습니다.");
                        return rvo;
                    }
                } catch(Exception e) {
                    logger.info("Error : 배송지 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
                    rvo.setCode("999");
                    rvo.setResult("fail");
                    rvo.setMessage("배송지 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
                }
            }
        }
        
        return rvo;
    }
    
    /**
     * <pre>
     * 1. 개요 : 배송지 변경 처리 API
     * 2. 처리내용 : 주문번호 및 변경할 주소 정보를 이용하여 배송지 정보를 변경한다.
     * </pre>
     * 
     * @Methoe Name : chgAddress
     * @param version
     * @param orderNo
     * @param svo
     * @return rvo
     */
    @ApiOperation(value = "제휴사 주문 배송지 변경", notes = "제휴사 주문 배송지 변경 합니다.", response = AllianceModifyAddrRVO.class)
    @ApiResponses({
        @ApiResponse(code = 200, message = "배송지 변경에 성공하였습니다.", response = AllianceModifyAddrRVO.class)
    })
    @RequestMapping(value = "/api/{version}/chgAddress", method = RequestMethod.POST)
    @ResponseBody
    public AllianceModifyAddrRVO chgAddress(
              HttpServletRequest req
            , @PathVariable("version") String version
            , @RequestParam(value = "orderNo", required = false) String ordId
            , @RequestBody AllianceModifyAddrSVO svo
            ) throws RestException {
        AllianceModifyAddrRVO rvo = new AllianceModifyAddrRVO();
        
        if(CommonUtil.nvl(ordId).contentEquals("")) {
            rvo.setCode("204");
            rvo.setResult("fail");
            rvo.setMessage("배송지 변경에 필요한 주문번호가 없습니다.");
        } else {
            if(!CommonUtil.nvl(rvo).contentEquals("")) {
                try {
                    rvo = addressService.updateReceiverAddress(ordId, svo, req);
                } catch(Exception e) {
                    rvo.setCode("999");
                    rvo.setResult("fail");
                    rvo.setMessage("주소변경 과정에서 오류가 발생되었습니다. - " + e.toString());
                }
            } else {
                rvo.setCode("204");
                rvo.setResult("fail");
                rvo.setMessage("배송지 변경에 필요한 주소정보가 없습니다.");
            }
        }
        
        return rvo;
    }
    
}
