package com.kth.nkshop.emc.dsp.web.controller.api;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.dsp.web.service.VodService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.ProductVodEncodingSVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController("DspVodApiController")
@RequestMapping(value = "/web/api")
@Api(value = "/web/vod", description = "vod API")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class VodApiController extends DefaultAPIController {

	@Autowired
	VodService vodService;
	
	@ApiOperation(value = "동영상 인코딩 결과 수신", notes = "동영상 인코딩 결과 수신", response = RestResponse.class)
	@RequestMapping(value = "/vod/vod-encoding-result", method = RequestMethod.POST)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RestResponse.class) })
	@ResponseBody
	public RestResponse<?> vodIncodingResult(@Valid @ModelAttribute("req") ProductVodEncodingSVO productVodEncodingSVO, BindingResult bindingResult) throws RestException {
		
		checkValidation(bindingResult);
		RestResponse<?> restResponse = vodService.vodIncodingResult(productVodEncodingSVO);
		
		return restResponse;
	}
}
