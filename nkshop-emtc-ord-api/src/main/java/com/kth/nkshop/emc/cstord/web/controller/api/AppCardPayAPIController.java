package com.kth.nkshop.emc.cstord.web.controller.api;

import javax.servlet.http.HttpServletRequest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultWebAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.cstord.web.service.AppCardPayService;
import com.kth.nkshop.emtc.domain.appCard.AppCardListRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListSVO;

import static com.kth.nkshop.emc.common.util.CodeConstants.HEADER_CURRENT_CHANNEL;

@RestController("OrdAppCardPayAPIController")
@RequestMapping(value = "/web/api/appCardPay")
@Api(value = "/web/api/appCardPay", description = "앱카드 API")
public class AppCardPayAPIController extends DefaultWebAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(AppCardPayAPIController.class);
	
	@Autowired
    private AppCardPayService appCardPayService;
	
	/**
	 * 앱 카드 리스트 조회 (간편결제 카드사, 기등록된 카드사)
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
    @ApiOperation(value = "앱 카드 리스트 조회", notes = "앱 카드 리스트를 조회합니다(간편결제 카드사, 기등록된 카드사)", response = AppCardListRVO.class)
	@RequestMapping(value = "/getPayCardList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록")
    })
	@ResponseBody
	public AppCardListRVO getCardList(HttpServletRequest request,@RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException{
		AppCardListSVO svo = new AppCardListSVO();
		svo.setCstId(SessionUtil.getCstId());
		svo.setServiceChannel(channel);
		svo.setAppKind(DeviceUtil.getAppKind(request));
		svo.setDeviceType(DeviceUtil.getDeviceDetail(request));
		return appCardPayService.getPayCardList(svo);
	} 
	
	/**
	 * 앱카드 삭제
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
    @ApiOperation(value = "앱카드 삭제", notes = "앱카드 삭제를 처리합니다.")
	@RequestMapping(value = "/deletePayCard", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "삭제 완료 여부")
    })
	@ResponseBody
	public boolean deletePayCard(@RequestBody AppCardListSVO svo) throws RestException{
		svo.setCstId(SessionUtil.getCstId());
		return appCardPayService.deletePayCard(svo);
	}
}
