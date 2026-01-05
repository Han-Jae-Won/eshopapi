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
package com.kth.nkshop.emc.dsp.web.controller.api;

import static com.kth.nkshop.emc.common.util.CodeConstants.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.dsp.web.service.CustomerService;
import com.kth.nkshop.emc.dsp.web.service.DisplayService;
import com.kth.nkshop.emc.dsp.web.service.EventService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventPromotionBannerSVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventRVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventSVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 클래스에 대한 상세 설명
 *
 * @author removealot
 * @since 2019. 5. 24.
 * @version
 * @see
 *
 *      <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 5. 24.  removealot  최초 생성
 *      </pre>
 */
@RestController("DspEventAPIController")
@RequestMapping(value = "/web/api")
@Api(value = "/web/api", description = "상품API")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class EventAPIController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(ProductAPIController.class);
	
	@Value("${event.category.attendence}")
	private String attendenceCtgrCdId;
	
	@SuppressWarnings("unused")
	@Autowired
	private MessageSource messageSource;
	@Autowired
	private EventService eventService;
	@Autowired
	private DisplayService displayService;
	@Autowired
	private CustomerService customerService;
	
	private static final ObjectMapper objectMapper = new ObjectMapper()
			.setSerializationInclusion(Include.NON_NULL).configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

	@ApiOperation(value = "프로모션 배너 조회", notes = "프로모션 배너를 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/event/getPromotionBannerList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = EventRVO.class) })
	public RestResponse<List<EventRVO>> getPromotionBannerList(@RequestBody EventPromotionBannerSVO svo, HttpServletRequest request)
			throws RestException {
		LOG.info("svo : {}", svo);
		switch (DeviceUtil.getDevice(request)) {
			case EC:
				svo.setExpoMdaTpCd(EXPO_MDA_TP_CD_004);
				break;
			case MC:
			case APP:
				svo.setExpoMdaTpCd(EXPO_MDA_TP_CD_005);
				break;
			default:
				break;
		}

		RestResponse<List<EventRVO>> rvoList = eventService.getPromotionBannerList(svo);
		return rvoList;
	}
	
	
	@ApiOperation(value = "이벤트 카테고리 조회", notes = "이벤트 카테고리를 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/event/getEventCategoryList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = EventRVO.class) })
	public RestResponse<List<DisplayCategoryRVO>> getEventCategoryList(HttpServletRequest request)
			throws RestException {
		
		// 기획전카테고리 정보조회 : 출석체크는 제외하고 조회한다.
		DisplayCategorySVO categorySvo = new DisplayCategorySVO();
	    categorySvo.setStoreClsfCd("004");      // 이벤트
	    switch (DeviceUtil.getDevice(request)) {
			case EC:
				categorySvo.setExpoMdaTpCd(EXPO_MDA_TP_CD_004);
				break;
			case MC:
				categorySvo.setExpoMdaTpCd(EXPO_MDA_TP_CD_005);
				break;
			case APP:
				categorySvo.setExpoMdaTpCd(EXPO_MDA_TP_CD_006);
				break;
			default:
				break;
		}
	    
		RestResponse<List<DisplayCategoryRVO>> categoryRvoList = new RestResponse<List<DisplayCategoryRVO>>();
		List<DisplayCategoryRVO> categoryRvo = displayService.getCategoryRelatedContent(categorySvo);
		if (categoryRvo != null && categoryRvo.size() > 0) {
			categoryRvoList.setResultCode(HttpStatus.OK.toString());
			categoryRvoList.setResultMessage("정상적으로 처리되었습니다.");
			categoryRvoList.setData(categoryRvo);
		} else {
			categoryRvoList.setResultCode(HttpStatus.NOT_FOUND.toString());
			categoryRvoList.setResultMessage("컨텐츠정보가 존재하지 않습니다.");
		}
		
		return categoryRvoList;
	}
	
	@ApiOperation(value = "출석체크 이벤트 조회", notes = "출석체크 이벤트를 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/event/getAttendenceEvent", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = EventRVO.class) })
	public RestResponse<Map<String, Object>> getAttendenceEvent()throws RestException {

		RestResponse<Map<String, Object>> restResponse = new RestResponse<>();
		Map<String, Object> map = new HashMap<String, Object>();
		
		//출석체크 이벤트 존재하는지 조회 :있으면 이벤트번호 반환
		EventSVO svo = new EventSVO();
		svo.setCtgrCdId(attendenceCtgrCdId);		//출석체크 카테고리ID
		RestResponse<String> attendence = eventService.getAttendenceEvent(svo);
		map.put("attendence", attendence.getData());
		map.put("ctgrCdId", attendenceCtgrCdId);
		
		// 고객정보조회
        if(StringUtils.isNotBlank(SessionUtil.getCstWebId())) {
        	CustomerFindCstIdSVO customerSvo = new CustomerFindCstIdSVO();
            customerSvo.setCstId(SessionUtil.getCstId());
            
            RestResponse<CustomerRVO> customerResponse = customerService.getCustomer(customerSvo);
            if(HttpStatus.OK.toString().equals(customerResponse.getResultCode())) {           	
            	CustomerRVO customeRespRvo = 
                      objectMapper.convertValue(customerResponse.getData(), CustomerRVO.class);
            	switch (customeRespRvo.getCustLevelTpCd()) {
				case "100":
					customeRespRvo.setCustLevelTpCdClass("grade05");
					break;
				case "110":
					customeRespRvo.setCustLevelTpCdClass("grade04");
					break;
				case "120":
					customeRespRvo.setCustLevelTpCdClass("grade03");
					break;
				case "130":
					customeRespRvo.setCustLevelTpCdClass("grade02");
					break;
				case "140":
					customeRespRvo.setCustLevelTpCdClass("grade01");
					break;
				default:
					break;
				}
                map.put("customer", customeRespRvo);
                
                // 고객등급 캠페인 조회
//                GradeBenefitSVO gradeBenefitSvo = new GradeBenefitSVO();
//                gradeBenefitSvo.setCstGdTpCd(customer.getCustLevelTpCd());
//                gradeBenefitSvo.setCstId(customer.getCustId());
//                
//                RestResponse<GradeBenefitRVO> gradeBenefitResponse = promotionService.getCustomerGradeBenefit(gradeBenefitSvo);
//                if(HttpStatus.OK.toString().equals(gradeBenefitResponse.getResultCode())) {
//                    GradeBenefitRVO gradeBenefit = 
//                            objectMapper.convertValue(gradeBenefitResponse.getData(), GradeBenefitRVO.class);
//                    mv.addObject("gradeBenefit", gradeBenefit);
//                }
            }
        }
		
		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(map);
		return restResponse;
	}
	
	@ApiOperation(value = "이벤트 : 나의 당첨여부 확인", notes = "이벤트 나의 당첨여부를 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/event/checkMyEventWin", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	public RestResponse<Boolean> checkMyEventWin(@RequestBody EventSVO svo)
			throws RestException {
		RestResponse<Boolean> restResponse = new RestResponse<>();
		
		if (StringUtils.isNotBlank(SessionUtil.getCstId())) {
			svo.setCstId(SessionUtil.getCstId());
		}else {
			restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
//		svo.setCstId("1234353423");
		
		RestResponse<Boolean> winYn = eventService.checkMyEventWin(svo);
//		if (categoryRvo != null && categoryRvo.size() > 0) {
//			restResponse.setResultCode(HttpStatus.OK.toString());
//			restResponse.setResultMessage("정상적으로 처리되었습니다.");
//		} else {
//			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
//			restResponse.setResultMessage("컨텐츠정보가 존재하지 않습니다.");
//		}
		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");
		restResponse.setData(winYn.getData());
		return restResponse;
	}
}
