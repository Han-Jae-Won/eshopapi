package com.kth.nkshop.emc.cstord.web.controller.api;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.encrypt.OasisAlphaEncrypt;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.cstord.web.service.OasisAlphaService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.OasisAlphaLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.OasisAlphaLinkSVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaJoinSVO;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController("OrdOasisAlphaAPIController")
@RequestMapping(value = "/web/api/oasisAlpha")
public class OasisAlphaAPIController extends DefaultAPIController {

//	private static final Logger LOG = LoggerFactory.getLogger(OasisAlphaAPIController.class);
//	
//	@Autowired
//    private OasisAlphaService oasisAlphaService;
//	
//	@RequestMapping(value = "/deleteOasisAlphaLink", method=RequestMethod.POST)
//    @ResponseBody
//    public OasisAlphaLinkRVO deleteOasisAlphaLink(@RequestBody OasisAlphaLinkSVO oasisAlphaLinkSVO
//    								,HttpServletRequest  request, HttpServletResponse response ) throws RestException{
//		
//		LOG.info(">>>>> deleteOasisAlphaLink svo : {}", oasisAlphaLinkSVO.toString());
//		
//		oasisAlphaLinkSVO.setCstLinkKey(OasisAlphaEncrypt.encrypt(oasisAlphaLinkSVO.getCstId()));
//    	CommonUtil.setMcSystemId(oasisAlphaLinkSVO);
//        return oasisAlphaService.deleteOasisAlphaLink(oasisAlphaLinkSVO); 
//    }
//
//	@ApiOperation(value = "오아시스알파 로그인 연동", notes = "오아시스알파 로그인 연동 내역 저장", response = Boolean.class)
//	@RequestMapping(value = "/joinOasisAlpha", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
//	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
//	@ResponseBody
//	public RestResponse<OasisAlphaLinkRVO> joinOasisAlpha(@RequestBody OasisAlphaJoinSVO oasisAlphaJoinSVO) throws RestException {
//		RestResponse<OasisAlphaLinkRVO> response = new RestResponse<OasisAlphaLinkRVO>();
//		
//		LOG.info(">>>>> joinOasisAlpha svo : {}", oasisAlphaJoinSVO.toString());
//		
//		if(StringUtils.isBlank(oasisAlphaJoinSVO.getUserKey())) {
//			response.setResultCode("2001");
//			response.setResultMessage("userKey(회원고유번호)는 필수입니다.");
//			return response;
//		}
//		
//		if(StringUtils.isBlank(oasisAlphaJoinSVO.getUserYn())) {
//			response.setResultCode("2002");
//			response.setResultMessage("userYn(가입여부)는 필수입니다.");
//			return response;
//		}
//		
//		if(StringUtils.isBlank(oasisAlphaJoinSVO.getLgnLinkTpCd())) {
//			response.setResultCode("2003");
//			response.setResultMessage("lgnLinkTpCd(로그인연동구분코드)는 필수입니다.");
//			return response;
//		}
//		
//		OasisAlphaLinkSVO oasisAlphaLinkSVO = new OasisAlphaLinkSVO();
//		
//		String userKey = oasisAlphaJoinSVO.getUserKey();
//		String cstId = OasisAlphaEncrypt.decrypt(userKey);
//		
//		oasisAlphaLinkSVO.setCstLinkKey(userKey);
//		oasisAlphaLinkSVO.setCstId(cstId);
//		oasisAlphaLinkSVO.setLgnLinkYn(oasisAlphaJoinSVO.getUserYn());
//		oasisAlphaLinkSVO.setLgnLinkTpCd(oasisAlphaJoinSVO.getLgnLinkTpCd());
//		
//		response = oasisAlphaService.joinOasisAlpha(oasisAlphaLinkSVO);
//		return response;
//	}
}
