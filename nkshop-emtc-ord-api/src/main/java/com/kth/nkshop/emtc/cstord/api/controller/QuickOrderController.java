package com.kth.nkshop.emtc.cstord.api.controller;

import javax.validation.Valid;

import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.QuickOrderService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.quickOrder.QuickOrderInfoRVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/api/quickOrder")
@Api(value = "/quickOrder", description = "퀵주문서")
public class QuickOrderController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(QuickOrderController.class);

	@Autowired
    private QuickOrderService quickOrderService;

	@ApiOperation(value = "퀵주문서 정보 조회", notes = "퀵주문서 정보 조회", response = Map.class)
	@RequestMapping(value = "/info", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
		@ApiResponse(code = 200, message = "퀵주문서 정보 조회", response = Map.class)
	})
	@ResponseBody
	/**
	 * TODO : 요청 구조체 
	 */
	public RestResponse<QuickOrderInfoRVO> getQuickOrderInfo(@Valid @RequestBody Map<String, Object> requestMap, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);
		QuickOrderInfoRVO rvo = quickOrderService.getQuickOrderInfo(requestMap);
		RestResponse<QuickOrderInfoRVO> restResponse = new RestResponse<QuickOrderInfoRVO>();

		if(rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		}else{
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "퀵주문서 마스킹 해제된 배송지 목록조회", notes = "퀵주문서 마스킹 해제된 배송지 목록조회을 조회합니다.", response = CustomerDeliveryAddressDetailRVO.class, responseContainer = "List")
	@RequestMapping(value = "/quickPayDlvrAddr", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "퀵주문서 마스킹 해제된 배송지 목록조회", response = CustomerDeliveryAddressDetailRVO.class, responseContainer = "List")
	})
	@ResponseBody
	/**
	 * TODO : 요청 구조체
	 */
	public RestResponse<List<CustomerDeliveryAddressDetailRVO>> quickPayDlvrAddr(@Valid @RequestBody Map<String, Object> requestMap) throws RestException{
		List<CustomerDeliveryAddressDetailRVO> rvo = null;

		rvo = quickOrderService.quickPayDlvrAddr(requestMap);

		RestResponse<List<CustomerDeliveryAddressDetailRVO>> restResponse = new RestResponse<List<CustomerDeliveryAddressDetailRVO>>();

		if(rvo != null && rvo.size() > 0) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		}else{
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("조회 결과가 없습니다.");
		}

		return restResponse;
	}
}
