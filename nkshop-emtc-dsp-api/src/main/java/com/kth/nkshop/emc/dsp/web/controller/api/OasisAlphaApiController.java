package com.kth.nkshop.emc.dsp.web.controller.api;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.encrypt.OasisAlphaEncrypt;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.dsp.web.service.OasisAlphaService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaSVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController("DspOasisAlphaApiController")
@RequestMapping(value = "/web/api/oasisAlpha")
@Api(value = "/web/api/oasisAlpha", description = "오아시스알파 API")
@ApiResponses({ @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class) })
public class OasisAlphaApiController extends DefaultAPIController{
	/* Logger */
	private static final Logger LOG = LoggerFactory.getLogger(OasisAlphaApiController.class);
	
	@Value("${oasisAlpha.url}")
	private String oasisAlphaUrl;
	
	@Autowired
	private OasisAlphaService oasisAlphaService;
	
	@Autowired
	protected Aes256Cipher aes256Cipher;
	
	private static final ObjectMapper objectMapper = new ObjectMapper()
			.setSerializationInclusion(Include.NON_NULL).configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	
	@ApiOperation(value = "오아시스알파 회원여부 조회", notes = "오아시스알파 회원여부 조회", response = Boolean.class)
	@RequestMapping(value = "/checkOasisAlphaJoinYn", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<OasisAlphaRVO> checkOasisAlphaJoinYn(HttpServletRequest request) throws RestException {
		RestResponse<OasisAlphaRVO> response = new RestResponse<OasisAlphaRVO>();
		
		if(StringUtils.isNotBlank(SessionUtil.getCstId())) {
			String cstId = SessionUtil.getCstId();
			String cstNm = SessionUtil.getCstNm();
			String cstPhone = SessionUtil.getCstPhone();
			String encCstId = OasisAlphaEncrypt.encrypt(cstId);
			
			// 오아시스알파 회원 여부 조회
			OasisAlphaSVO oasisAlphaSVO = new OasisAlphaSVO();
			oasisAlphaSVO.setUserKey(encCstId);
			oasisAlphaSVO.setName(cstNm);
			oasisAlphaSVO.setPhone(cstPhone);
			
			LOG.info("checkOasisAlphaJoinYn cstId: {} | encCstId: {} | decCstId: {} ", cstId, encCstId, OasisAlphaEncrypt.decrypt(encCstId));
			
			response = oasisAlphaService.checkOasisAlphaJoinYn(oasisAlphaSVO);
			LOG.info("checkOasisAlphaJoinYn response : {} ", response);
			
			OasisAlphaRVO oasisAlphaRVO =  new OasisAlphaRVO();
			if (HttpStatus.OK.toString().equals(response.getResultCode())) {
				oasisAlphaRVO = objectMapper.convertValue(response.getData(), OasisAlphaRVO.class);
			}
			
			String userYn = oasisAlphaRVO.getUserYn();
			LOG.info("checkOasisAlphaJoinYn userYn : " + userYn);
			
			if("N".equals(userYn)) {
				try {
					// 오아시스알파 회원가입 페이지 URL 생성
					String jsonParam = new ObjectMapper().writeValueAsString(oasisAlphaSVO);
					jsonParam = OasisAlphaEncrypt.encrypt(jsonParam);
					
					String url = new StringBuffer(oasisAlphaUrl).append("/alpha/join?userSource=KTALPHA&encInfo=").append(URLEncoder.encode(jsonParam, "UTF-8")).toString();
					oasisAlphaRVO.setJoinUrl(url);
					
					LOG.info("checkOasisAlphaJoinYn url : " + url);
					
					response.setData(oasisAlphaRVO);
				} catch (UnsupportedEncodingException e) {
					LOG.error("오아시스알파 고객번호 인코딩 오류 : {}", e);
				} catch (Exception e) {
					LOG.error("오아시스알파 고객번호 인코딩 오류 : {}", e);
				}
			}
		}else {
			response.setResultCode("201");
			response.setResultMessage("로그인이 필요한 서비스 입니다.");
		}
		return response;
	}
}
