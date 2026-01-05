package com.kth.nkshop.emc.dsp.web.controller.api;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.dsp.web.service.BroadcastService;
import com.kth.nkshop.emc.dsp.web.service.impl.DspData;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkMessageSVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController("DspBroadcastAPIController")
@RequestMapping(value = "/web/api")
@Api(value = "/web/api", description = "방송 API 컨트롤러")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class BroadcastAPIController extends DefaultAPIController{
	
	private static final Logger LOG = LoggerFactory.getLogger(BroadcastAPIController.class);

	@Autowired
	BroadcastService broadcastService;
	
	@Autowired
	private DspData dspData;
	
	@ApiOperation(value = "방송상품 알림 조회", notes = "방송상품 알림 조회", response = Boolean.class)
	@RequestMapping(value = "/broadcast/auth/searchBroadcastNtfcDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	@RequestMapping(value = "/broadcastNotification/searchBroadcastNtfcDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "방송상품 알림 조회", response = BroadcastNotificationRVO.class) })
	@ResponseBody
	public RestResponse<TvshoppingScheduleWithProductRVO> getCurrentBroadcastProduct(@RequestParam(name = "dateValue") String dateValue)
			throws RestException {
		
		//TvshoppingScheduleWithProductRVO TvshoppingScheduleWithProductRVO = broadcastService.getCurrentBroadcastProduct();
		
		RestResponse<TvshoppingScheduleWithProductRVO> response = new RestResponse<TvshoppingScheduleWithProductRVO>();

		//response.setData(TvshoppingScheduleWithProductRVO);
		return response;
	}

    @RequestMapping(value = "/broadcast/productDtlList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    @SuppressWarnings("unchecked")
    public RestResponse<List<ProductWithRelevantInfoRVO>> getProductDtlList(HttpServletRequest request, @RequestBody Map<String, Object> svo) throws RestException {
        log.debug("/broadcast/productDtlList : {}", svo);
        String brdSchdId        = MapUtils.getString(svo, "brdSchdId");
        List<String> prdIds     = (List<String>)MapUtils.getObject(svo, "prdIds");
        List<ProductWithRelevantInfoRVO> list = dspData.getBroadcastScheduleProductDtlList(brdSchdId, prdIds);
        return new RestResponse<List<ProductWithRelevantInfoRVO>>(list, "200", "SUCCESS");
    }
    
    @RequestMapping(value = "/broadcast/getOnAirToolTip")
    public RestResponse<String> getOnAirToolTip(@RequestParam(name = "dateValue") String dateValue, HttpServletRequest request) throws RestException {
    	String toolTip = "";
    	TvshoppingScheduleSVO svo = new TvshoppingScheduleSVO();
        svo.setSearchDate(dateValue);
        svo.setClientMediaType("MC");
        if(!StringUtil.isEmpty(SessionUtil.getCstId())) {
            svo.setCstId(SessionUtil.getCstId());
        }
        if(!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
            svo.setSessionCstClsfCd(SessionUtil.getCstClsfCd());
        } else {
            svo.setSessionCstClsfCd("001");
        }
    	
        toolTip = broadcastService.getOnAirToolTip(svo);
        
        return new RestResponse<String>(toolTip, "200", "SUCCESS");
    }
    
    @RequestMapping(value = "/broadcast/getSmsRcvYnAndNghtSmsRcvYnUsingCstId")
    public RestResponse<CustomerRVO> getSmsRcvYnAndNghtSmsRcvYnUsingCstId(HttpServletRequest request) throws RestException {
    	CustomerRVO customerRVO = null;
    	
    	CustomerFindCstIdSVO customerSVO = new CustomerFindCstIdSVO();
    	customerSVO.setCstId(SessionUtil.getCstId());
		customerRVO = broadcastService.getCustomerInfoCstId(customerSVO);
    	
    	return new RestResponse<CustomerRVO>(customerRVO, "200", "SUCCESS");
    }
    
    @RequestMapping(value = "/liveTalk/liveTalkMessage")
    public RestResponse<?> liveTalkMessage(@Valid @RequestBody LiveTalkMessageSVO svo, HttpServletRequest request) throws RestException {
    	LOG.info(svo.toString());
    	RestResponse<?> restResponse = broadcastService.liveTalkMessage(svo);
		
    	return restResponse;
    }
    
    @RequestMapping(value = "/liveTalk/checkLiveTalkPrtcPss")
    public RestResponse<String> checkLiveTalkPrtcPss(@RequestBody LiveTalkSVO svo, HttpServletRequest request) throws RestException {
    	if (StringUtils.isBlank(svo.getBrdSchdId())) {
			throw new RestException("방송스케쥴 ID값 누락");
		}
    	
    	RestResponse<String> restResponse = broadcastService.checkLiveTalkPrtcPss(svo);
		
    	return restResponse;
    }
}
