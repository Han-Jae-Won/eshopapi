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
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.kth.nkshop.emtc.domain.dsp.etc.FooterRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.dsp.api.service.CodeService;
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
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.dsp.web.service.BroadcastService;
import com.kth.nkshop.emc.dsp.web.service.DisplayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupAllRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupSVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplaySmsShareSVO;
import com.kth.nkshop.emtc.domain.dsp.display.MainBannerRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlSVO;
import com.kth.nkshop.emtc.domain.dsp.event.EventRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 전시 API 컨트롤러
 *
 * @author removealot
 * @since 2019. 5. 29.
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 5. 29.   removealot  최초 생성
 * </pre>
 */
@RestController("DspDisplayAPIController")
@RequestMapping(value = "/web/api")
@Api(value = "/web/api", description = "상품API")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class DisplayAPIController extends DefaultAPIController {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(DisplayAPIController.class);
	
	public static final String DISPLAY_SHARE_SMS_PAGE_SPECAILPLAN = "specialplan";
    public static final String DISPLAY_SHARE_SMS_PAGE_EVENT = "event";
    
	/* Api 호출 URL */
    @Value("${web.domain}")
    private String webDomain;
    /* Api 호출 URL */
    @Value("${web.mobile.domain}")
    private String webMobileDomain;

	@SuppressWarnings("unused")
	@Autowired
	private MessageSource messageSource;
	@Autowired
	private DisplayService displayService;
	@Autowired
	BroadcastService broadcastService;
	@Autowired
	private CodeService codeService;
	
	private static final ObjectMapper objectMapper = new ObjectMapper()
			.setSerializationInclusion(Include.NON_NULL).configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

	@ApiOperation(value = "대표자명, 개인정보관리책임자명 조회", notes = "대표자명, 개인정보관리책임자명을 조회합니다.", response =Boolean.class)
	@RequestMapping(value = "display/getFooterInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과", response = FooterRVO.class) })
	@ResponseBody
	public RestResponse<FooterRVO> getFooterInfo() throws RestException {
		// emtc DisplayAPIController의 getFooterInfo 와 동일한 로직
		CommCodeVO commCodeVo = new CommCodeVO();
		commCodeVo.setCodeGrpId("CRR_FOOTER");

		List<CommCodeVO> rvoList = codeService.getBOCodeInfo(commCodeVo);
		FooterRVO rvo = new FooterRVO();

		if(null != rvoList && rvoList.size() > 0) {
			for(CommCodeVO vo : rvoList) {
				if("00".equals(vo.getCode())) rvo.setDlgtNm(vo.getUsrDfnt1Val());
				if("10".equals(vo.getCode())) rvo.setRspprNm(vo.getUsrDfnt1Val());
			}
			return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
		} else {
			rvo.setDlgtNm("-");
			rvo.setRspprNm("-");

			return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
		}
	}

	@ApiOperation(value = "단축url 생성", notes = "단축url을 생성합니다.")
	@RequestMapping(value = "/display/getShortUrl", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "단축url 생성") })
	@ResponseBody
	public RestResponse<ShortUrlRVO> getShortUrl(@RequestBody ShortUrlSVO shortUrlSVO) throws RestException {
		RestResponse<ShortUrlRVO> restResponse = displayService.getShortUrl(shortUrlSVO);
		return restResponse;
	}
	
	@ApiOperation(value = "전시팝업 목록 조회", notes = "전시팝업 목록을 조회합니다.")
    @RequestMapping(value = "/display/getDisplayPopupList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = EventRVO.class) })
    public RestResponse<List<DisplayPopupAllRVO>> getDisplayPopupList(@RequestBody DisplayPopupSVO popupSvo, HttpServletRequest request)
            throws RestException {
  	    popupSvo.setCstId(StringUtils.defaultString(SessionUtil.getCstId(), ""));
        popupSvo.setCstGdTpCd(StringUtils.defaultString(SessionUtil.getCstGdTpCd(),"240"));
        popupSvo.setCstClsfCd(StringUtils.defaultString(SessionUtil.getCstClsfCd(), "001"));
        popupSvo.setEmYn(StringUtils.defaultString(SessionUtil.getEmYn(),"N"));
        popupSvo.setKtmYn(StringUtils.defaultString(SessionUtil.getKtmYn(), "N"));
        popupSvo.setPaybookYn("06".equals(SessionUtil.getSnsLoginType()) ? "Y" : "N");
	    List<String> expoMdaTpCdList= new ArrayList<String>();
	    expoMdaTpCdList = setExpoChnlTpCds(DeviceUtil.getDevice(request));
        popupSvo.setExpoMdaTpCds(expoMdaTpCdList);
        switch (DeviceUtil.getDevice(request)) {
            case EC:
                popupSvo.setExpoMdaTpCd(EXPO_MDA_TP_CD_004);
                break;
            case MC:
                popupSvo.setExpoMdaTpCd(EXPO_MDA_TP_CD_005);
                break;
            case APP:
                popupSvo.setExpoMdaTpCd(EXPO_MDA_TP_CD_006);
                break;
            default:
                break;
        }
        
        RestResponse<List<DisplayPopupAllRVO>> popupList = displayService.getDisplayPopupList(popupSvo);
        return popupList;
    }
	
	@ApiOperation(value = "통합 전시팝업 목록 조회", notes = "통합 전시팝업 목록을 조회합니다.")
    @RequestMapping(value = "/display/getCombineDisplayPopupList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = EventRVO.class) })
    public RestResponse<List<DisplayPopupAllRVO>> getCombineDisplayPopupList(@RequestBody DisplayPopupSVO popupSvo, HttpServletRequest request)
            throws RestException {
        LOG.info("popupSvo : {}", popupSvo);
        popupSvo.setCstId(StringUtils.defaultString(SessionUtil.getCstId(), ""));
        popupSvo.setCstGdTpCd(StringUtils.defaultString(SessionUtil.getCstGdTpCd(),"240"));
        popupSvo.setCstClsfCd(StringUtils.defaultString(SessionUtil.getCstClsfCd(), "001"));
        popupSvo.setEmYn(StringUtils.defaultString(SessionUtil.getEmYn(),"N"));
        popupSvo.setKtmYn(StringUtils.defaultString(SessionUtil.getKtmYn(), "N"));
        popupSvo.setPaybookYn("06".equals(SessionUtil.getSnsLoginType()) ? "Y" : "N");
        List<String> expoMdaTpCdList= new ArrayList<String>();
        expoMdaTpCdList = setExpoChnlTpCds(DeviceUtil.getDevice(request));
        popupSvo.setExpoMdaTpCds(expoMdaTpCdList);
        switch (DeviceUtil.getDevice(request)) {
            case EC:
                popupSvo.setExpoMdaTpCd(EXPO_MDA_TP_CD_004);
                break;
            case MC:
                popupSvo.setExpoMdaTpCd(EXPO_MDA_TP_CD_005);
                break;
            case APP:
                popupSvo.setExpoMdaTpCd(EXPO_MDA_TP_CD_006);
                break;
            default:
                break;
        }
        RestResponse<List<DisplayPopupAllRVO>> popupList = displayService.getCombineDisplayPopupList(popupSvo);
        return popupList;
    }
	
	@ApiOperation(value = "전시팝업 목록 조회", notes = "전시팝업 목록을 조회합니다.")
    @RequestMapping(value = "/display/getDisplayPreviewPopupList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = EventRVO.class) })
    public RestResponse<DisplayPopupAllRVO> getDisplayPreviewPopupList(@RequestBody DisplayPopupSVO popupSvo, HttpServletRequest request)
            throws RestException {
//        popupSvo.setCstId(StringUtils.defaultString(SessionUtil.getCstId(), ""));
//        popupSvo.setCstGdTpCd(StringUtils.defaultString(SessionUtil.getCstGdTpCd(),"240"));
//        popupSvo.setCstClsfCd(StringUtils.defaultString(SessionUtil.getCstClsfCd(), "001"));
//        popupSvo.setEmYn(StringUtils.defaultString(SessionUtil.getEmYn(),"N"));
//        popupSvo.setKtmYn(StringUtils.defaultString(SessionUtil.getKtmYn(), "N"));
//        popupSvo.setPaybookYn("06".equals(SessionUtil.getSnsLoginType()) ? "Y" : "N");
//        List<String> expoMdaTpCdList= new ArrayList<String>();
//        expoMdaTpCdList = setExpoChnlTpCds(DeviceUtil.getDevice(request));
//        popupSvo.setExpoMdaTpCds(expoMdaTpCdList);
//        switch (DeviceUtil.getDevice(request)) {
//            case EC:
//                popupSvo.setExpoMdaTpCd(EXPO_MDA_TP_CD_004);
//                break;
//            case MC:
//                popupSvo.setExpoMdaTpCd(EXPO_MDA_TP_CD_005);
//                break;
//            case APP:
//                popupSvo.setExpoMdaTpCd(EXPO_MDA_TP_CD_006);
//                break;
//            default:
//                break;
//        }
        
        RestResponse<DisplayPopupAllRVO> popupList = displayService.getDisplayPreviewPopupList(popupSvo);
        return popupList;
    }
	
	@ApiOperation(value = "메인 배너 조회", notes = "메인 배너 조회", response = Boolean.class)
	@RequestMapping(value = "/display/getMainBanner", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = MainBannerRVO.class) })
	@ResponseBody
	public RestResponse<MainBannerRVO> getMainBanner(HttpServletRequest request) throws RestException {
		RestResponse<MainBannerRVO> rvo = displayService.getMainBanner();
		return rvo;
	}
	
	@ApiOperation(value = "기획전, 이벤트 공유 SMS 메시지 만들기", notes = "기획전, 이벤트 공유 SMS 메시지 만들기용 API", response = Boolean.class)
	@RequestMapping(value = "/display/generateDisplaySmsShareMessage", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = ProductWithRelevantInfoRVO.class) })
	@ResponseBody
	public RestResponse<String> generateDisplaySmsShareMessage(@RequestBody DisplaySmsShareSVO svo) throws RestException {
		if (StringUtils.isBlank(svo.getMessage()) && StringUtils.isBlank(svo.getUrl())) {
			throw new RestException("필수값 누락");
		}
		//
		RestResponse<String> resp = new RestResponse<>();
		
		ShortUrlSVO shortUrlSvo = new ShortUrlSVO();
		shortUrlSvo.setTarget("NAVER");
		shortUrlSvo.setUrl(svo.getUrl().replace(webDomain, webMobileDomain).replace("/ec/", "/mc/"));
		RestResponse<ShortUrlRVO> shortUrlRestResp = displayService.getShortUrl(shortUrlSvo);
		if (shortUrlRestResp == null) {
			resp.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
			return resp;
		}
		ShortUrlRVO shortUrlRvo = objectMapper.convertValue(shortUrlRestResp.getData(), ShortUrlRVO.class);
		String shortUrl = shortUrlRvo.getUrl();
		String message = "";

		if(svo.getPageGb().equals(DISPLAY_SHARE_SMS_PAGE_SPECAILPLAN)) {
			message = "[KT알파 쇼핑 기획전 공유]\n" + svo.getMessage() + "\n" + shortUrl;
		}else if(svo.getPageGb().equals(DISPLAY_SHARE_SMS_PAGE_EVENT)){
			message = "[KT알파 쇼핑 이벤트 공유]\n" + svo.getMessage() + "\n" + shortUrl;
		}
		resp.setData(message);
		resp.setResult(HttpStatus.OK, messageSource);
		return resp;
	}
			
	@ApiOperation(value = "카테고리명으로 카테고리 조회", notes = "카테고리명으로 카테고리 조회", response = DisplayCategoryRVO.class)
	@RequestMapping(value = "/display/getCategoryByName", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과", response = DisplayCategoryRVO.class) })
	@ResponseBody
	public RestResponse<DisplayCategoryRVO> getCategoryByName(@RequestBody DisplayCategorySVO displayCategorySVO) throws RestException {
		
		String ctgrNm = displayCategorySVO.getCtgrNm();
		
		if (!StringUtils.isEmpty(ctgrNm)) {
			String[] list = ctgrNm.split("\\$");
			
			displayCategorySVO.setCtgrNm(list[0]);
			
			if (list.length > 2) {
				displayCategorySVO.setCtgrNm(list[2]);
				displayCategorySVO.setCtgrNm2(list[1]);
				displayCategorySVO.setCtgrNm3(list[0]);
			} else if (list.length > 1) {
				displayCategorySVO.setCtgrNm(list[1]);
				displayCategorySVO.setCtgrNm2(list[0]);
			} else {
				displayCategorySVO.setCtgrNm(list[0]);
			}
		}
		
		RestResponse<DisplayCategoryRVO> rvo = displayService.getCategoryByName(displayCategorySVO);
		
		return rvo;
	}
	
	@ApiOperation(value = "SMS수신동의 여부 조회", notes = "SMS수신동의 여부 조회")
	@RequestMapping(value = "/display/getCustomerSmsRcvYn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과") })
	@ResponseBody
	public RestResponse<String> getCustomerSmsRcvYn(HttpServletRequest request) throws RestException {
		
		RestResponse<String> resp = new RestResponse<>();
		try {
			// 고객정보조회
			RestResponse<CustomerRVO> customerResponse = broadcastService.getCustomerInfo(SessionUtil.getCstWebId());
			
			if(HttpStatus.OK.toString().equals(customerResponse.getResultCode())) {
				CustomerRVO customer = objectMapper.convertValue(customerResponse.getData(), CustomerRVO.class);
				resp.setData(customer.getSmsReceiveYn());
				resp.setResult(HttpStatus.OK, messageSource);
			} else {
				resp.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
			}
		} catch (ViewException e) {
			// TODO Auto-generated catch block
			resp.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}

        return resp;
	}
	private List<String> setExpoChnlTpCds(String deviceTp) {
      List<String> codes = new ArrayList<>();
      codes.add(CodeConstants.EXPO_CHNL_TP_CD_00); // 채널 전체는 항상 포함

      if (deviceTp == null) {
          return codes;
      }

      switch (deviceTp) {
          case CodeConstants.EC:
              codes.add(CodeConstants.EXPO_CHNL_TP_CD_10); // Web 전체
              codes.add(CodeConstants.EXPO_CHNL_TP_CD_30); // PC Web
              break;
          case CodeConstants.MC:
              codes.add(CodeConstants.EXPO_CHNL_TP_CD_10); // Web 전체
              codes.add(CodeConstants.EXPO_CHNL_TP_CD_20); // MC
              codes.add(CodeConstants.EXPO_CHNL_TP_CD_40); // Mobile Web
              break;
          case CodeConstants.APP:
              codes.add(CodeConstants.EXPO_CHNL_TP_CD_20); // MC
              codes.add(CodeConstants.EXPO_CHNL_TP_CD_50); // APP
              break;
          default:
              break;
      }

      return codes;
  } 
}

