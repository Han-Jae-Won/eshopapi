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
package com.kth.nkshop.emc.cstord.web.controller.api;

import java.util.ArrayList;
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

import com.kth.nkshop.emc.common.controller.DefaultWebAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.cstord.web.service.RmValidationService;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationRVO;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationSVO;
import com.kth.nkshop.emtc.domain.ord.rm.SaveEcpnLimitVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 클래스에 대한 상세 설명
 *
 * @author goodbug
 * @since 2025. 6. 11.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일             수정자     수정내용
 * ----------         ------   -------------------
 * 2025. 6. 11.      goodbug   최초 생성
 * </pre>
 */
@RestController("RmValidationAPIController")
@RequestMapping(value = "/web/api/rm")
@Api(value = "/web/api/rm", description = "고객")
@ApiResponses({
        @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class)
})
public class RmValidationAPIController extends DefaultWebAPIController {
	
	private static final Logger LOG = LoggerFactory.getLogger(RmValidationAPIController.class);
	
	 @Autowired
	 private RmValidationService rmValidationService;
	 
	 /**
	  * 
	  * 메소드에 대한 상세 설명
	  * 
	  * {
		    "prdId":"244134",   필수(상품id)
		    "ordQty":3,         필수(주문총수량)
		    "ordAmt":300000,    필수(주문총금액)
		    "mblTelnoList":["01011112222","01033334444","01055556666"]  옵션(수신자전화번호는 주문에서만 입력)
		}
	  * 
	  * @param prdIds : 상품ID로 여러개의경우 :로 구분하여 전달
	  * @return
	  * @throws RestException
	  */
     @ApiOperation(value = "RM검증", notes = "상품의RM을 검증한다.", response = RmValidationRVO[].class)
	 @RequestMapping(value = "/rmValidation")
     @ApiResponses({
             @ApiResponse(code = 200, message = "결과목록", response = RmValidationRVO[].class)
     })
	 @ResponseBody
	 public List<RmValidationRVO> getRmValidationResult(@Valid @RequestBody RmValidationSVO svo) throws RestException {
		LOG.info("svo : {}", svo);
		 
		//checkLogin();
		//svo.setCstId(SessionUtil.getCstId());

		List<RmValidationRVO> rvo = rmValidationService.getRmValidationResult(svo);
		return rvo;
	 }
     
     @ApiOperation(value = "계정당구매제한일자입력", notes = "상품의RM을 검증을 위해 계정당구매제한 일자를 저장한다.", response =Boolean.class)
     @RequestMapping(value = "/insertAccntEcpnPrchLmtX", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
     @ApiResponses({
         @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
     })
     @ResponseBody
	 public Boolean insertAccntEcpnPrchLmtX(@Valid @RequestBody SaveEcpnLimitVO svo) throws RestException {
		LOG.info("svo : {}", svo);
		 
		//checkLogin();
		//svo.setCstId(SessionUtil.getCstId());
		svo.setInstprId("EC");
		svo.setMdfprId("EC");
		Boolean status = rmValidationService.insertAccntEcpnPrchLmtX(svo);
		return status;
	 }
     
     @ApiOperation(value = "동일번호구매제한일자입력", notes = "상품의RM을 검증을 위해 동일번호당구매제한 일자를 저장한다.", response =Boolean.class)
     @RequestMapping(value = "/insertMblEcpnPrchLmtX", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
     @ApiResponses({
         @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
     })
     @ResponseBody
	 public Boolean insertMblEcpnPrchLmtX(@Valid @RequestBody SaveEcpnLimitVO svo) throws RestException {
		LOG.info("svo : {}", svo);
		 
		//checkLogin();
		//svo.setCstId(SessionUtil.getCstId());
		svo.setInstprId("EC");
		svo.setMdfprId("EC");
		List<String> mblTelno = new ArrayList<String>();
		mblTelno.add("01000000001");
		mblTelno.add("01000000002");
		mblTelno.add("01000000003");
		mblTelno.add("01000000004");
		mblTelno.add("01000000005");
		mblTelno.add("01000000006");
		mblTelno.add("01000000007");
		mblTelno.add("01000000008");
		mblTelno.add("01000000009");
		svo.setMblTelnoList(mblTelno);
		Boolean status = rmValidationService.insertMblEcpnPrchLmtX(svo);
		return status;
	 }

}
