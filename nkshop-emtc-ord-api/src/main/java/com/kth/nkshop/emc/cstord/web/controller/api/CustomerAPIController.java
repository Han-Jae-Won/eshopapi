/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emc.cstord.web.controller.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.common.encrypt.PayboocAes256Cipher;
import com.kth.nkshop.emc.common.auth.TokenService;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.CipherException;
import com.kth.nkshop.emc.common.exception.CustomAuthenticationException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.RestUnwatchedException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.AuthService;
import com.kth.nkshop.emc.cstord.web.service.EmailService;
import com.kth.nkshop.emc.cstord.web.service.SnsAuthService;
import com.kth.nkshop.emc.cstord.web.service.impl.CustomerLnServiceImpl;
import com.kth.nkshop.emc.cstord.web.service.impl.CustomerServiceImpl;
import com.kth.nkshop.emtc.domain.appCard.AppCardBaseSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardCustomerRVO;
import com.kth.nkshop.emtc.domain.common.AllianceBridgeDetailSVO;
import com.kth.nkshop.emtc.domain.common.LoginLogRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.AuthRVO;
import com.kth.nkshop.emtc.domain.cst.auth.AuthSVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.customer.*;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerInfoUpdateSVO;
import com.kth.nkshop.emtc.domain.cust.alliance.PayboocJoinSVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.product.RecentProductSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserIdAvaliableSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserPasswordResetSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.DspCommCodeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.codec.DecoderException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import static com.kth.nkshop.emc.common.util.CodeConstants.HEADER_CURRENT_CHANNEL;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;
import static net.logstash.logback.encoder.org.apache.commons.lang3.ObjectUtils.isEmpty;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
` * 2019.02.08    yhmoon76        최초작성
 *      </pre>
 * @since 2019.02.08
 */
@RestController("OrdCustomerAPIController")
@RequestMapping(value = "/web/api/customer")
@Api(value = "/web/api/customer", description = "고객API")
public class CustomerAPIController extends DefaultAPIController {

	private static final Logger LOG = LoggerFactory.getLogger(CustomerAPIController.class);
	private static final Logger loginLOG =
			LoggerFactory.getLogger("login.CustomerAPIController");
	
	@Autowired
	private CustomerServiceImpl customerService;

	@Autowired
	private CustomerLnServiceImpl customerLnService;

	@Autowired
	private MessageSource messageSource;

	@Autowired
	private SnsAuthService snsAuthService;

	@Autowired
	private EmailService emailService;

	@Autowired
	protected Aes256Cipher aes256Cipher;

	@Autowired
	private AuthService authService;

	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private TokenService tokenService;

	@Autowired
	StaticUrlManager staticUrlManager;

	@Autowired
	private PayboocAes256Cipher payboocAes256Cipher;

	@Autowired
	private ObjectMapper objectMapper;

    @Value("${web.domain}")
	private String webDomain;

	@Value("${web.mobile.domain}")
	private String mobileDomain;

	private static final String SNS_TP_NAVER = "01";
	private static final String SNS_TP_FACEBOOK = "02";
	private static final String SNS_TP_KAKAOTALK = "03";
	private static final String SNS_TP_APPLE = "04";
	private static final String SNS_TP_APP_CARD = "05";
	private static final String SNS_TP_PAYBOOC = "06";

	// 인증 구분 ( 웹, SNS )
	private static final String WEB = "00";
	private static final String SNS = "01";

    private static final long FIVE_MINUTES = 5 * 60 * 1000;

	/*기존 ID 체크*/
	@ApiOperation(value = "ID 사용 가능 여부", notes = "ID 사용 가능 여부를 조회합니다.")
	@RequestMapping(value = "/existMemIdCheck/{webId}")
	@ApiResponses({
			@ApiResponse(code = 200, message = "ID 사용 가능 여부")
	})
	@ResponseBody
	public RestResponse<?> existMemIdCheck(@PathVariable(value="webId") String webId) throws RestException{

		List<CustomerRVO> 	customerRVO = customerService.searchCustomerList(webId);
		GiftiShowUserIdAvaliableSVO dupCheckSvo = new GiftiShowUserIdAvaliableSVO();
		dupCheckSvo.setUserId(webId);
		Boolean dupCheckRvo = customerService.idAvailableCheck(dupCheckSvo);

		RestResponse<?> 	restResponse = new RestResponse<List<CustomerRVO>>();

		if(customerRVO != null && customerRVO.size() > 0 || !dupCheckRvo) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("이미 사용 중인 아이디입니다.");
		}else{
			restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
			restResponse.setResultMessage("사용할 수 있는 아이디입니다.");
		}

		return restResponse;
	}

	/*기존 Email 체크*/
	@ApiOperation(value = "이메일 사용 가능 여부", notes = "이메일 사용 가능 여부를 조회합니다.")
	@RequestMapping(value = "/existEmailCheck/{email}")
	@ApiResponses({
			@ApiResponse(code = 200, message = "이메일 사용 가능 여부")
	})
	@ResponseBody
	public RestResponse<?> existEmailCheck(@PathVariable(value="email") String email) throws RestException{

		List<CustomerRVO> 	customerRVO = customerService.searchCustomerEmailList(email);
		RestResponse<?> 	restResponse = new RestResponse<List<CustomerRVO>>();

		if(customerRVO != null && customerRVO.size() > 0) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("이미 사용 중인 Email입니다.");
		}else{
			restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
			restResponse.setResultMessage("사용할 수 있는 Email입니다.");
		}

		return restResponse;
	}

	/*기존 핸드폰번호 체크*/
	@ApiOperation(value = "핸드폰번호 사용 가능 여부", notes = "핸드폰 번호 사용 가능 여부를 조회합니다.")
	@RequestMapping(value = "/findPhoneNo/{phoneNo}")
	@ApiResponses({
			@ApiResponse(code = 200, message = "핸드폰 번호 사용 가능 여부")
	})
	@ResponseBody
	public RestResponse<String> findPhoneNo(@PathVariable(value="phoneNo") String phoneNo) throws RestException{

		List<CustomerFindRVO> 	customerRVO = customerService.findPhoneNo(phoneNo);
		RestResponse<String> 	restResponse = new RestResponse<String>();
		String              hiddenId = "";
		String              dormantId = "";
		String				snsText = "";
		String				loginText = "";

		if(customerRVO != null && customerRVO.size() > 0) {

			/**
			 * 기존 핸드폰 번호 노출 순서
			 * 1. webMmrId
			 * 2. loginNo
			 * 3. sns : (1)naver, (2)kakao
			 */
			for (CustomerFindRVO rvo : customerRVO) {
				// 일반 회원
				if (!StringUtils.isEmpty(rvo.getWebMmrId()) && !"Y".equals(rvo.getAsIsSnsJoinYn())) {
					dormantId = rvo.getWebMmrId();
				}
				// 로그인번호 가입 회원
				if (StringUtils.isEmpty(rvo.getWebMmrId()) && !"Y".equals(rvo.getAsIsSnsJoinYn())
						&& (!StringUtils.isEmpty(rvo.getLoginNoYn()) && "Y".equals(rvo.getAsIsSnsJoinYn()))) {
					loginText = "로그인번호";
				}
				// sns 가입 회원
				if ((StringUtils.isEmpty(rvo.getWebMmrId()) || "Y".equals(rvo.getAsIsSnsJoinYn()))
						&& (StringUtils.isEmpty(rvo.getLoginNoYn()) || !"Y".equals(rvo.getAsIsSnsJoinYn()))) {
					if (!StringUtils.isEmpty(rvo.getSnsTpCd())) {
						switch (rvo.getSnsTpCd()) {
							case "01" :
								snsText = "naver";
								break;
							case "03" :
								if (StringUtils.isEmpty(snsText) || !"naver".equals(snsText) || !"apple".equals(snsText)) {
									snsText = "kakao";
								}
							case "04" :
								if (StringUtils.isEmpty(snsText) || !"naver".equals(snsText) || !"kakao".equals(snsText)) {
									snsText = "apple";
								}
								break;
						}
					}
				}
			}

			// 기존 휴대폰 여부 체크 로직
			if (!StringUtils.isEmpty(dormantId)) {
				if (dormantId.length() > 3) {
					hiddenId   = dormantId.substring(0, (dormantId.length() - 3)) + "***";
				}
			} else if (!StringUtils.isEmpty(loginText)) {
				hiddenId = loginText;
			} else if (!StringUtils.isEmpty(snsText)) {
				hiddenId = snsText;
			}

			if (!StringUtils.isEmpty(hiddenId)) {
				restResponse.setResultCode(HttpStatus.OK.toString());
				restResponse.setResultMessage("가입된 핸드폰 번호입니다.");
				restResponse.setData(hiddenId);
			} else {
				restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
				restResponse.setResultMessage("사용할 수 있는 핸드폰번호입니다.");
			}

			/*
			 * if (dormantId.length() > 3) { hiddenId = dormantId.substring(0,
			 * (dormantId.length() - 3)) + "***";
			 *
			 * restResponse.setResultCode(HttpStatus.OK.toString());
			 * restResponse.setResultMessage("가입된 핸드폰 번호입니다.");
			 * restResponse.setData(hiddenId); } else {
			 * restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
			 * restResponse.setResultMessage("사용할 수 있는 핸드폰번호입니다."); }
			 */
		}else{
			restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
			restResponse.setResultMessage("사용할 수 있는 핸드폰번호입니다.");
		}

		return restResponse;
	}

	/*캡차 체크*/
	@ApiOperation(value = "보안문자 일치 여부", notes = "보안분자 일치 여부를 조회합니다.", response = boolean.class)
	@RequestMapping(value = "/verifyCaptcha/{captch}")
	@ApiResponses({
			@ApiResponse(code = 200, message = "보안문자 일치 여부")
	})
	@ResponseBody
	public boolean verifyCaptcha(@PathVariable(value="captch") String captch, HttpServletRequest request) throws RestException{
		boolean bResult     = false;
		if (!StringUtils.isEmpty(captch)){
			bResult = captch.equals((String) request.getSession().getAttribute("captcha"));
			if(bResult){
				return bResult;
			}else {
				throw new RestException("보안문자가 일치하지 않습니다. 개인정보보호를 위해 다시 확인 후 입력해 주세요.");
			}
		}else {
			throw new RestException("보안문자가 일치하지 않습니다. 개인정보보호를 위해 다시 확인 후 입력해 주세요.");
		}
	}

	/*기존 사용자 정보로 주문한 이력 있는지 체크*/
	@ApiOperation(value = "기존 사용자 주문 이력 조회", notes = "기존 사용자 정보로 주문한 이력이 있는지 조회합니다.", response = CustomerFindRVO[].class)
	@RequestMapping(value = "/findCustomerId", method = RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "결과목록", response = CustomerFindRVO[].class)
	})
	@ResponseBody
	public List<CustomerFindRVO> findCustomerId(@Valid @RequestBody CustomerFindSVO customerFindSVO) throws RestException{

		List<CustomerFindRVO> result = customerService.findCustomerId(customerFindSVO);
		List<CustomerFindRVO> result2 = new ArrayList<>();

		// 중복 제외 하나만을 고르기 위한 로직
		if (result != null && result.size() > 1) {
			String cstId = "";
			int webMmrIdIndex = -1;
			int loginNoIndex = -1;
			int snsIndex = -1;

			for (int i=0 ; i < result.size() ; i++) {
				if (!cstId.equals(result.get(i).getCustId())) {
					// 일반 회원
					if (!StringUtils.isEmpty(result.get(i).getWebMmrId()) && !"Y".equals(result.get(i).getAsIsSnsJoinYn())) {
						webMmrIdIndex = i;
					}
					// 로그인번호 가입 회원
					if (StringUtils.isEmpty(result.get(i).getWebMmrId()) && !"Y".equals(result.get(i).getAsIsSnsJoinYn())
							&& (!StringUtils.isEmpty(result.get(i).getLoginNoYn()) && "Y".equals(result.get(i).getAsIsSnsJoinYn()))) {
						loginNoIndex = i;
					}
					// sns 가입 회원
					if ((StringUtils.isEmpty(result.get(i).getWebMmrId()) || "Y".equals(result.get(i).getAsIsSnsJoinYn()))
							&& (StringUtils.isEmpty(result.get(i).getLoginNoYn()) || !"Y".equals(result.get(i).getAsIsSnsJoinYn()))) {
						if (!StringUtils.isEmpty(result.get(i).getSnsTpCd())) {
							switch (result.get(i).getSnsTpCd()) {
								case "01" :
									snsIndex = i;
									break;
								case "03" :
									if (snsIndex < 0) {
										snsIndex = i;
									}
									break;
							}
						}
					}
					cstId = result.get(i).getCustId();
				}
			}

			// 기존 휴대폰 여부 체크 로직
			if (webMmrIdIndex > -1) {
				result2.add(result.get(webMmrIdIndex));
			} else if (loginNoIndex > -1) {
				result2.add(result.get(loginNoIndex));
			} else if (snsIndex > -1) {
				result2.add(result.get(snsIndex));
			}

			return result2;
		} else {
			return result;
		}
	}

	/*기존 사용자 정보로 주문한 이력 있는지 체크(회원탈퇴한 인원도 추가)*/
	@ApiOperation(value = "기존 사용자 주문 이력 조회(탈퇴회원 포함)", notes = "탈퇴한 회원도 포함하여 기존 사용자 정보로 주문한 이력이 있는지 조회합니다.", response = CustomerFindRVO[].class)
	@RequestMapping(value = "/findCustomerIdForWithdrawal", method = RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "결과목록", response = CustomerFindRVO[].class)
	})
	@ResponseBody
	public List<CustomerFindRVO> findCustomerIdForWithdrawal(@Valid @RequestBody CustomerFindSVO customerFindSVO) throws RestException{

		List<CustomerFindRVO> result = Optional.ofNullable(customerService.findCustomerIdForWithdrawal(customerFindSVO)).orElse(new ArrayList<>());
		List<CustomerFindRVO> result2 = new ArrayList<>();

		// 중복 제외 하나만을 고르기 위한 로직
		if (result.size() > 1) {
			String cstId = "";
			int webMmrIdIndex = -1;
			int loginNoIndex = -1;
			int snsIndex = -1;

			try {
				for (int i=0 ; i < result.size() ; i++) {
					if (!cstId.equals(result.get(i).getCustId())) {
						// 일반 회원
						if (!StringUtils.isEmpty(result.get(i).getWebMmrId()) && !"Y".equals(result.get(i).getAsIsSnsJoinYn())) {
							webMmrIdIndex = i;
						}
						// 로그인번호 가입 회원
						if (StringUtils.isEmpty(result.get(i).getWebMmrId()) && !"Y".equals(result.get(i).getAsIsSnsJoinYn())
								&& (!StringUtils.isEmpty(result.get(i).getLoginNoYn()) && "Y".equals(result.get(i).getAsIsSnsJoinYn()))) {
							loginNoIndex = i;
						}
						// sns 가입 회원
						if ((StringUtils.isEmpty(result.get(i).getWebMmrId()) || "Y".equals(result.get(i).getAsIsSnsJoinYn()))
								&& (StringUtils.isEmpty(result.get(i).getLoginNoYn()) || !"Y".equals(result.get(i).getAsIsSnsJoinYn()))) {
							if (!StringUtils.isEmpty(result.get(i).getSnsTpCd())) {
								switch (result.get(i).getSnsTpCd()) {
									case "01" :
										snsIndex = i;
										break;
									case "03" :
										if (snsIndex < 0) {
											snsIndex = i;
										}
										break;
									case "04" :
										snsIndex = i;
										break;
								}
							}
						}
						cstId = result.get(i).getCustId();
					}
				}
			} catch (Exception e) {
				LOG.error("findCustomerIdForWithdrawal logic ERROR : {}", e.getMessage());
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
			}

			// 기존 휴대폰 여부 체크 로직
			if (webMmrIdIndex > -1) {
				result2.add(result.get(webMmrIdIndex));
			} else if (loginNoIndex > -1) {
				result2.add(result.get(loginNoIndex));
			} else if (snsIndex > -1) {
				result2.add(result.get(snsIndex));
			}

			for(CustomerFindRVO v : result2) {
				if(!StringUtils.isEmpty(v.getWebMmrId())) {
					try {
						v.setWebMmrId(CommonUtil.markStarToPartofId(v.getWebMmrId()));
					}catch(Exception e){
						LOG.error("WebMmrId encrypt error:"+v.getWebMmrId());
					}
				}

				if(!StringUtils.isEmpty(v.getCustId())) {
					v.setCustId("");
				}
			}

			return result2;
		} else {

			for(CustomerFindRVO v : result) {
				try {
					v.setWebMmrId(CommonUtil.markStarToPartofId(v.getWebMmrId()));
				}catch(Exception e){
					LOG.error("WebMmrId encrypt error:"+v.getWebMmrId());
				}

				if(!StringUtils.isEmpty(v.getCustId())) {
					v.setCustId("");
				}
			}

			return result;
		}
	}

	/*기존 사용자 정보로 주문한 이력 있는지 체크*/
	@ApiOperation(value = "회원가입", notes = "고객 회원가입을 처리합니다.", response = Boolean.class)
	@RequestMapping(value = "/join", method = RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "회원가입 완료 여부", response = Boolean.class)
	})
	@ResponseBody
	public Boolean join(@Valid @RequestBody CustomerJoinSVO customerJoinSVO, HttpServletRequest req, HttpServletResponse res, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException, UnsupportedEncodingException{

		boolean bJoin       = false;

		// CI 및 4대정보가 있는가?
		if(!StringUtil.isEmpty(SessionUtil.getApCi()) &&
				!StringUtil.isEmpty(customerJoinSVO.getCustNm()) &&
				!StringUtil.isEmpty(customerJoinSVO.getBirDate()) &&
				!StringUtil.isEmpty(customerJoinSVO.getGnrTpCd()) &&
				!StringUtil.isEmpty(customerJoinSVO.getPhoneNo())) {
			SessionUtil.setSaId(StringUtil.isEmpty(customerJoinSVO.getSaid()) ? "" : customerJoinSVO.getSaid()); // NKSHOPEMC-54-new
			if( !StringUtils.isEmpty( customerJoinSVO.getSaid())) {
				if( customerJoinSVO.getSaid().indexOf("\"") > -1) {
					customerJoinSVO.setSaid(  StringUtils.replace( customerJoinSVO.getSaid(), "\"", ""));
				}
			}

			// KSHOPSR-10980 계정관리 취약점 개선
			RestResponse<?> restResponse = customerService.validPassword(customerJoinSVO.getWebMmrId(), customerJoinSVO.getPassword());
			if(!HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				throw new RestException(restResponse.getResultCode(), restResponse.getResultMessage());
			}
			customerJoinSVO.setServiceChannel(channel);
			customerJoinSVO.setAppKind(DeviceUtil.getAppKind(req));
			customerJoinSVO.setDeviceType(DeviceUtil.getDeviceDetail(req));
			String  strCstId    = customerService.joinCustomer(customerJoinSVO);
			LOG.info(">>>>> join retrun cstId ({})" , strCstId);
			LOG.info(">>>>> join bzetCode ({})" , customerJoinSVO.getBzetCode());

			// 정상 사용자 세션 생성하기 ----------------------------------------------- [S]
			CustomerSnsLinkRVO  rvo = new CustomerSnsLinkRVO();

			if (!StringUtils.isEmpty(strCstId)) {
				rvo.setCstId(strCstId);
				rvo.setBzetCode(customerJoinSVO.getBzetCode()); // 제휴 코드 셋
				// 로그인 처리
				snsAuthService.createLoginInfo(res, rvo);
				// 회원 장바구니 동기화
				snsAuthService.modifySwitchMembers();
				bJoin   = true;
			}

			if (bJoin){
				try {
					// 알림 톡 전송
					customerService.sendJoinSms(customerJoinSVO);

					// 회원 가입 메일 전송
					if(StringUtil.isNotEmpty(customerJoinSVO.getEmail())) {
						emailService.sendMailByJoin(customerJoinSVO);

						// 개인정보 수집 출처 안내 메일 전송
						emailService.sendPersnlInfoCllctNoty(customerJoinSVO);
					}
				} catch (Exception e) {
					LOG.error("SEND EMAIL ERROR : {}", e.getMessage());
				}
			}
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST.toString(), "회원정보를 모두 입력해주세요.");
		}

		return bJoin;
	}

	/*SNS 회원가입*/
	@ApiOperation(value = "SNS 회원가입", notes = "고객 SNS 회원가입을 처리합니다.", response = CustomerSnsLinkRVO[].class)
	@RequestMapping(value = "/joinBySns", method = RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "SNS 회원가입 완료 여부", response = CustomerSnsLinkRVO[].class)
	})
	@ResponseBody
	public RestResponse<CustomerSnsLinkRVO> joinBySns(@Valid @RequestBody CustomerSNSJoinSVO customerSNSJoinSVO,
													  HttpServletResponse res, HttpServletRequest req, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException, UnsupportedEncodingException{
		boolean bJoin       = false;
		CustomerJoinSVO customerJoinSVO = new CustomerJoinSVO();
		RestResponse<CustomerSnsLinkRVO> response = new RestResponse<>();

		//customerSNSJoinSVO.setPhoneNo(SessionUtil.getCstPhone());
		LOG.info("joinBySns svo ===> "+ customerSNSJoinSVO.toString());

		// CI 및 4대정보가 있는가?
		if(!StringUtil.isEmpty(SessionUtil.getApCi()) &&
				!StringUtil.isEmpty(customerSNSJoinSVO.getCustNm()) &&
				!StringUtil.isEmpty(customerSNSJoinSVO.getBirDate()) &&
				!StringUtil.isEmpty(customerSNSJoinSVO.getGnrTpCd()) &&
				!StringUtil.isEmpty(customerSNSJoinSVO.getPhoneNo())) {
			customerSNSJoinSVO.setServiceChannel(channel);
			customerSNSJoinSVO.setAppKind(DeviceUtil.getAppKind(req));
			customerSNSJoinSVO.setDeviceType(DeviceUtil.getDeviceDetail(req));
			String  strCstId    = customerService.joinSNSCustomer(customerSNSJoinSVO);
			CustomerSnsLinkRVO  rvo = new CustomerSnsLinkRVO();

			LOG.info(">>>>> joinBySns retrun cstId ({})" , strCstId);
			LOG.info(">>>>> joinBySns bzetCode ({})" , customerJoinSVO.getBzetCode());

			if (!StringUtils.isEmpty(strCstId)) {
				rvo.setCstId(strCstId);
				rvo.setBzetCode(customerJoinSVO.getBzetCode()); // 제휴 코드 셋
				rvo.setSnsTpCd(customerSNSJoinSVO.getSnsTpCd());
				// 로그인 처리
				snsAuthService.createLoginInfo(res, rvo);
				// 회원 장바구니 동기화
				snsAuthService.modifySwitchMembers();

				/* 앱카드 가입인 경우 로그인과 동시에, 앱카드 자동로그인이 유지되게 authToken 발급 */
				if( SNS_TP_APP_CARD.equals(rvo.getSnsTpCd())) {
					AppCardBaseSVO acSvo = new AppCardBaseSVO();
					acSvo.setToken(customerSNSJoinSVO.getToken());
					acSvo.setTransNo(customerSNSJoinSVO.getTransNo());
					acSvo.setStoreUserNo(rvo.getCstId());
					AppCardCustomerRVO acRvo = snsAuthService.authPass(acSvo);
					LOG.info(">>>>> joinBySns authToken = " + acRvo.getAuthToken());

					if(acRvo != null) {
						// Auth Token 발행
						rvo.setAuthToken(acRvo.getAuthToken());
					}
				}

				BeanUtils.copyProperties(customerSNSJoinSVO, customerJoinSVO);
				customerJoinSVO.setCustId(strCstId);
				response = new RestResponse<>(rvo, HttpStatus.OK.toString(), "회원가입이 완료되었습니다.");
				bJoin   = true;
			}
		}

		if (bJoin){
			try {
				// 알림 톡 전송
				customerService.sendSnsJoinSms(customerJoinSVO);

				// 회원 가입 메일 전송
				if(StringUtil.isNotEmpty(customerJoinSVO.getEmail())) {
					emailService.sendMailBySnsJoin(customerJoinSVO);

					// 개인정보 수집 출처 안내 메일 전송
					LOG.info(">>>>> joinBySns 개인정보 수집 출처 안내 메일 전송 snsTpCd ({})" , customerJoinSVO.getSnsTpCd());
					emailService.sendPersnlInfoCllctNoty(customerJoinSVO);
				}
			} catch (Exception e) {
				LOG.error("SEND EMAIL ERROR : {}", e.getMessage());
			}
		}

		LOG.info(">>>>> joinBySns response = " + response.getData().toString());
		return response;
	}

	/*일반 회원 통합하기*/
	@ApiOperation(value = "일반회원 통합", notes = "일반회원 통합을 처리합니다.", response = Boolean.class)
	@RequestMapping(value = "/combineJoin", method = RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "일반회원 통합 완료 여부", response = Boolean.class)
	})
	@ResponseBody
	public Boolean combineJoin(@Valid @RequestBody CustomerJoinSVO customerJoinSVO) throws RestException{
		return customerService.combineJoin(customerJoinSVO);
	}

	/*SNS 회원 통합하기*/
	@ApiOperation(value = "SNS 회원 통합", notes = "SNS 회원 통합을 처리합니다.", response = Boolean.class)
	@RequestMapping(value = "/combineJoinSns", method = RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "SNS 회원 통합 완료 여부", response = Boolean.class)
	})
	@ResponseBody
	public Boolean combineJoinSns(@Valid @RequestBody CustomerSNSJoinSVO svo) throws RestException{
		return customerService.combineJoinSns(svo);
	}



	/*SMS 인증문자 발송*/
	@ApiOperation(value = "SMS 인증문자 발송", notes = "SMS 인증문자를 발송합니다.", response = Boolean.class)
	@RequestMapping(value = "/msgSend/{phoneNo}", method=RequestMethod.GET)
	@ApiResponses({
			@ApiResponse(code = 200, message = "SMS 인증문자 발송 완료여부", response = Boolean.class)
	})
	@ResponseBody
	public Boolean msgSend(@PathVariable(value="phoneNo") String phoneNo) throws RestException{

		return customerService.msgSend(phoneNo);
	}

	/*SMS 인증문자 발송*/
	@ApiOperation(value = "SMS 인증문자 발송", notes = "SMS 인증문자를 발송합니다.", response = RestResponse.class)
	@RequestMapping(value = "/msgSendNew/{phoneNo}/{useLmtTpCd}", method=RequestMethod.GET)
	@ApiResponses({
			@ApiResponse(code = 200, message = "SMS 인증문자 발송 완료여부", response = RestResponse.class)
	})
	@ResponseBody
	public RestResponse<?> msgSendNew(@PathVariable(value="phoneNo") String phoneNo, @PathVariable(value="useLmtTpCd") String useLmtTpCd, HttpServletRequest request) throws RestException{

		LOG.info("msgSendNew START getAllSessionData : {}", SessionUtil.getAllSessionDataString());
		String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));
		// 테스트용
//        if (activeProfile.contentEquals("local")
//                || activeProfile.contentEquals("dev")
//                || activeProfile.contentEquals("tb")
//                ) {
//        	RestResponse<?> restResponse2 = new RestResponse<CustomerUseLmtRVO>();
//
//        	String randNum = String.valueOf(new SecureRandom().nextInt(900000) + 100000);
//            SessionUtil.setSmsAuthNum(randNum);
//            SessionUtil.setSmsAuthPhone(phoneNo);
//            SessionUtil.setSmsAuthCnt("0");
//            LOG.info("SessionUtil.getSmsAuthCnt() : "+SessionUtil.getSmsAuthCnt());
//            restResponse2.setResultCode(HttpStatus.BAD_REQUEST.toString());
//            restResponse2.setResultMessage("테스트용 입니다. 임시로 "+randNum+"을 입력하시면 인증됩니다.");
//            return restResponse2;
//        }

		CustomerUseLmtSVO svo = new CustomerUseLmtSVO();
    	/*String clientIp = request.getHeader("ns-client-ip");
    	if (!org.springframework.util.StringUtils.hasText(clientIp)) {
            clientIp = request.getHeader("x-forwarded-for");
        }
        if (!org.springframework.util.StringUtils.hasText(clientIp)) {
            clientIp = request.getRemoteAddr();
        }*/
		String clientIp = DeviceUtil.getClntIp(request);
		
		//KSHOPSR-19147 - SMS 재전송 제한 정책 제한코드 추가(12)되어 12인 경우, 세션에 있는 고객번호로 제한되도록 추가함
		if(StringUtil.isNotEmpty(useLmtTpCd) && "12".equals(useLmtTpCd)) {
			svo.setUseLmtId(StringUtil.isEmpty(SessionUtil.getWebCstid()) ? SessionUtil.getSnsCstId() : SessionUtil.getWebCstid());
		} else {
			svo.setUseLmtId(clientIp);
		}
		svo.setUseLmtTpCd(useLmtTpCd);
		CustomerUseLmtRVO rvo = customerService.searchCustomerUseLmt(svo);
		RestResponse<CustomerUseLmtRVO> restResponse = new RestResponse<>();
		restResponse.setData(rvo);

		LOG.info("msgSendNew restResponse ::: {}", restResponse.getData().toString());

		if("0".equals(rvo.getUseLmtYn())) {
			
			LOG.info("msgSendNew 세션 CstPhone 확인 : {}", SessionUtil.getCstPhone());
			//KSHOPSR-19147 - 현재 세션내에 핸드폰번호가 존재할 경우, 해당번호로 전송되도록 값변경
			if(!StringUtil.isEmpty(SessionUtil.getCstPhone()) ) {
				phoneNo = SessionUtil.getCstPhone();
			}
			
			boolean res = false;
//    		if(useLmtTpCd.equals("09")) {
			res = customerService.msgSend(phoneNo);
/*    		} else {
    			res = customerService.msgSendNotiTalk(phoneNo);
    		}*/

			if(res) {
				//KSHOPSR-19147 - 문자발송이 성공했을 경우 전송한 시점에 시작시간을 세션에 저장함
				SessionUtil.setSmsOtpTryCnt("0");
				Timestamp nowTimestamp   = new Timestamp(System.currentTimeMillis());
				SessionUtil.setSmsOtpStartTime(String.valueOf(nowTimestamp));
				LOG.info("msgSendNew send ok getAllSessionData : {}", SessionUtil.getAllSessionDataString());

                //KSHOPSR-19147 - smsAuth OTP 인증값을 다시 null로 초기화함
                SessionUtil.setOtpVfyCmplYn(null);
				
				restResponse.setResultCode(HttpStatus.OK.toString());
			} else {
				restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
				restResponse.setResultMessage("잠시 후 다시 시도해 주세요.");
			}
		} else {
			restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
			restResponse.setResultMessage(rvo.getMessage());
		}
		return restResponse;
	}

	/*앱다운로드 URL SMS 발송*/
	@ApiOperation(value = "앱다운로드 URL SMS 발송", notes = "SMS로 앱다운로드 URL을 발송합니다.", response = Boolean.class)
	@RequestMapping(value = "/msgAppDown/{phoneNo}", method=RequestMethod.GET)
	@ApiResponses({
			@ApiResponse(code = 200, message = "앱다운로드 URL 발송 완료 여부", response = Boolean.class)
	})
	@ResponseBody
	public Boolean msgAppDown(@PathVariable(value="phoneNo") String phoneNo) throws RestException, DecoderException, CipherException{
		String pNo = CipherUtil.decrypt(phoneNo);
		return customerService.msgAppDown(pNo);
	}

	/*SMS 인증 문자 확인*/
	@ApiOperation(value = "SMS 인증 문자 확인", notes = "SMS 인증 문자를 확인합니다.")
	@RequestMapping(value = "/smsAuth/{authNum}", method=RequestMethod.GET)
	@ApiResponses({
			@ApiResponse(code = 200, message = "인증번호 일치 여부")
	})
	@ResponseBody
	public Map<String, Object> smsAuth(@PathVariable(value="authNum") String authNum, HttpServletResponse response) throws RestException, Exception{
		HashMap<String, Object> resultMap = new HashMap<>();
		if (CommonUtil.nvl(authNum).contentEquals("")) {
			throw new RestException(HttpStatus.BAD_REQUEST, "시스템 에러가 발생했습니다.\\n잠시 후 다시 시도 해 주세요.");
		}
		LOG.info("##SMS smsAuth Integer.parseInt(StringUtil.defaultString(SessionUtil.getSmsAuthCnt(), \"0\")) : "+Integer.parseInt(StringUtil.defaultString(SessionUtil.getSmsAuthCnt(), "0")));
		
        //KSHOPSR-19147 - 10분간 5회 초과 발송 제한을 위한 체크 및 처리
		String strOptTryCnt = StringUtil.isNotEmpty(SessionUtil.getSmsOtpTryCnt())?SessionUtil.getSmsOtpTryCnt():"0";
		int smsTryCnt = Integer.parseInt(strOptTryCnt);
		if(smsTryCnt >= 5) {
			LOG.error("##SMS smsAuth Error : 인증번호 입력 횟수를 초과하였습니다. 인증번호를 재요청해주세요.");
        	throw new RestException(HttpStatus.BAD_REQUEST, "인증번호 입력 횟수를 초과하였습니다. 인증번호를 재요청해주세요.");
		}
		
		if(Integer.parseInt(StringUtil.defaultString(SessionUtil.getSmsAuthCnt(), "0")) < 5) {
			if(SessionUtil.getCheckSmsAuth(SessionUtil.getSmsAuthPhone(), authNum)) {
				
				//KSHOPSR-19147 - 인증문자 확인 시점에 세션에 저장한 시작시간과 현재시간 비교 후 지난경우 에러 처리
				if(StringUtil.isNotEmpty(SessionUtil.getSmsOtpStartTime())) {
					Timestamp nowTimestamp = new Timestamp(System.currentTimeMillis());
					Timestamp saveTimestamp = Timestamp.valueOf(SessionUtil.getSmsOtpStartTime());
					
					// LOG.info("##SMS smsAuth 비교 시간 체크 session time : {} 지금 시간 : {} ", saveTimestamp, nowTimestamp);
			        long difftime = nowTimestamp.getTime() - saveTimestamp.getTime();
			        if (difftime > FIVE_MINUTES) {
			        	LOG.error("##SMS smsAuth Error : 인증 시간을 초과하였습니다. 인증번호를 재요청해주세요.");
			        	throw new RestException(HttpStatus.BAD_REQUEST, "인증 시간을 초과하였습니다. 인증번호를 재요청해주세요.");
			        }
				}
				
				//KSHOPSR-19147 - APP 로그인 > 점유인증 요청 후 문자확인 성공 > APP 인증 이력 저장
				if(StringUtil.isNotEmpty(SessionUtil.getInputAppUuid())){
					AppUUIDAuthSVO appUUIDAuthSVO = new AppUUIDAuthSVO();
					appUUIDAuthSVO.setCstUuidVal(SessionUtil.getInputAppUuid());
					appUUIDAuthSVO.setWebMmrId(SessionUtil.getWebCstid());
					appUUIDAuthSVO.setCstId(StringUtil.isEmpty(SessionUtil.getWebCstid()) ? SessionUtil.getSnsCstId() : SessionUtil.getWebCstid());
					appUUIDAuthSVO.setAuthType(SessionUtil.getInputAuthType());
					appUUIDAuthSVO.setSnsUserId(SessionUtil.getSnsLoginId());
					appUUIDAuthSVO.setSnsTpCd(SessionUtil.getAuthSnsTpCd());
					OrderUtil.setLoginInfo(appUUIDAuthSVO);
                    
                    //입력받은 세션 APPUUID, AUTHTYPE 제거
					SessionUtil.removeInputAppUuid();
					SessionUtil.removeInputAuthType();
					//화면노출용 제거
					CommonUtil.removeCookie(response, "phoneNum");
					
					LOG.info("##SMS smsAuth APP 로그인 > 점유인증 요청 후 문자확인 성공 > APP 인증 이력 저장");
	                customerService.insertAppUUIDAuthInfo(appUUIDAuthSVO);
				}
                
                //KSHOPSR-19147 - smsAuth OTP 인증 완료가 됐을 경우 세션값 세팅
                SessionUtil.setOtpVfyCmplYn("Y");
                LOG.info("smsAuth getAllSessionData : {}", SessionUtil.getAllSessionDataString());
				
				SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
				Calendar c1 = Calendar.getInstance();
				String cno = CipherUtil.encrypt(sdf.format(c1.getTime())+"1");
				resultMap.put("cno", cno);
				return resultMap;
			}else {
				smsTryCnt++;
				SessionUtil.setSmsOtpTryCnt(Integer.toString(smsTryCnt));
				throw new RestException(HttpStatus.BAD_REQUEST, "입력하신 인증번호가 일치하지 않습니다. 확인 후 다시 입력해 주세요.");
			}
		} else {
			smsTryCnt++;
			SessionUtil.setSmsOtpTryCnt(Integer.toString(smsTryCnt));
			throw new RestException(HttpStatus.BAD_REQUEST, "인증번호 오류 횟수를 초과하였습니다. 인증번호를 재요청해주세요.");
		}
	}


	/*SMS 인증 문자 확인*/
	@ApiOperation(value = "SMS 인증 문자 확인", notes = "SMS 인증 문자를 확인합니다.")
	@RequestMapping(value = "/smsCfrm/{cno}", method=RequestMethod.GET)
	@ApiResponses({
			@ApiResponse(code = 200, message = "인증번호 일치 여부")
	})
	@ResponseBody
	public Map<String, Object> smsCfrm(@PathVariable(value="cno") String cno) throws RestException, Exception{
		HashMap<String, Object> resultMap = new HashMap<>();
		if (CommonUtil.nvl(cno).contentEquals("")) {
			throw new RestException(HttpStatus.BAD_REQUEST, "시스템 에러가 발생했습니다.\\n잠시 후 다시 시도 해 주세요.");
		}

		String rst = CipherUtil.decrypt(cno);
		cno = rst.substring(rst.length() - 1, rst.length());
		if(cno.equals("1")) {
			resultMap.put("cno", "1");
			return resultMap;
		}else {
			throw new RestException(HttpStatus.BAD_REQUEST, "입력하신 인증번호가 일치하지 않습니다. 확인 후 다시 입력해 주세요.");
		}
	}

	/*회원 탈퇴*/
	@ApiOperation(value = "회원탈퇴", notes = "회원 탈퇴를 처리합니다.", response = Boolean.class)
	@RequestMapping(value = "/withdrawalSave", method=RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "회원탈퇴 완료여부", response = Boolean.class)
	})
	@ResponseBody
	public Boolean withdrawalSave(@Valid @RequestBody CustomerDeleteSVO customerDeleteSVO) throws RestException{
		// KSHOPSR-4670 보안성검토 파라미터 위변조 취약점 대응
		customerDeleteSVO.setCustId(SessionUtil.getCstId());

		return customerService.withdrawalSave(customerDeleteSVO);
	}

	/*기존 사용자 패스워드를 변경합니다.*/
	@ApiOperation(value = "비밀번호 변경", notes = "기존 사용자 비밀번호를 변경합니다.")
	@RequestMapping(value = "/updatePassword", method = RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "비밀번호 변경 결과")
	})
	@ResponseBody
	public RestResponse<?> updatePassword(@RequestBody CustomerPasswordChangeSVO customerPCSVO
			,HttpServletRequest  request, HttpServletResponse response ) throws RestException{

		customerPCSVO.setCstId(SessionUtil.getCstId());
		customerPCSVO.setWebMmrId(SessionUtil.getCstWebId());
		customerPCSVO.setPhoneNo(SessionUtil.getCstPhone());

		// 회원 검증
		CustomerFindCstIdSVO cfciSvo = new CustomerFindCstIdSVO();
		cfciSvo.setCstId(customerPCSVO.getCstId());
		CustomerRVO cstResult = customerService.findCustomer(cfciSvo);
		RestResponse<?> restResponse = new RestResponse<CustomerUseLmtRVO>();
		// 전화번호, webId 비교
		if (cstResult != null) {
			if (StringUtils.isEmpty(customerPCSVO.getPhoneNo()) || !cstResult.getPhoneNo().equals(customerPCSVO.getPhoneNo())
					|| StringUtils.isEmpty(customerPCSVO.getWebMmrId()) || !cstResult.getWebMmrId().equals(customerPCSVO.getWebMmrId())) {
				restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
				restResponse.setResultMessage("잘못된 회원 정보입니다.");
				return restResponse;
			}
		} else {
			restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
			restResponse.setResultMessage("회원 정보가 존재하지 않습니다.");
			return restResponse;
		}

		// KSHOPSR-4841 비밀번호 유효성 체크
		restResponse = customerService.validPassword(customerPCSVO.getWebMmrId(), customerPCSVO.getNewPassword());
		if(!HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
			return restResponse;
		}

		// KSHOPSR-8739 비밀번호 변경 프로모션
		customerPCSVO.setEmYn(SessionUtil.getEmYn());

		return  customerService.updatePassword(customerPCSVO, request, response);
	}

	/*기존 사용자 셋탑 패스워드를 변경합니다.*/
	@ApiOperation(value = "셋탑 비밀번호 변경", notes = "기존 사용자 셋탑 비밀번호를 변경합니다.")
	@RequestMapping(value = "/updateSaPassword", method = RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "셋탑 비밀번호 변경 결과")
	})
	@ResponseBody
	public RestResponse<?> updateSaPassword(@Valid @RequestBody CustomerSettopPasswordSVO customerSPSVO) throws RestException{
		// 회원 검증
		CustomerFindCstIdSVO cfciSvo = new CustomerFindCstIdSVO();
		cfciSvo.setCstId(customerSPSVO.getCstId());
		CustomerRVO cstResult = customerService.findCustomer(cfciSvo);
		// 전화번호, webId 비교
		if (cstResult != null) {
			if(!StringUtils.isEmpty(customerSPSVO.getCrtfTelNo())){
				if (StringUtils.isEmpty(customerSPSVO.getCrtfTelNo()) || !cstResult.getCrtfTelNo().equals(customerSPSVO.getCrtfTelNo())
						|| StringUtils.isEmpty(customerSPSVO.getWebMmrId()) || !cstResult.getWebMmrId().equals(customerSPSVO.getWebMmrId())) {
					return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "잘못된 회원 정보입니다.");
				}
			}else{
				if (StringUtils.isEmpty(customerSPSVO.getPhoneNo()) || !cstResult.getPhoneNo().equals(customerSPSVO.getPhoneNo())
						|| StringUtils.isEmpty(customerSPSVO.getWebMmrId()) || !cstResult.getWebMmrId().equals(customerSPSVO.getWebMmrId())) {
					return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "잘못된 회원 정보입니다.");
				}
			}
		} else {
			return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "회원 정보가 존재하지 않습니다.");
		}

		return  customerService.updateSaPassword(customerSPSVO);
	}

	/*패스워드를 리셋합니다.*/
	@ApiOperation(value = "비밀번호 초기화", notes = "비밀번호를 초기화합니다.")
	@RequestMapping(value = "/resetPassword", method = RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "비밀번호 초기화 결과")
	})
	@ResponseBody
	public RestResponse<?> resetPassword(@Valid @RequestBody CustomerPasswordResetSVO svo) throws RestException{

		if (SessionUtil.getCheckSmsAuth(svo.getPhoneNo(), svo.getAuthNum())){
			// 회원 검증
			CustomerFindCstIdSVO cfciSvo = new CustomerFindCstIdSVO();
			cfciSvo.setCstId(svo.getCstId());
			CustomerRVO cstResult = customerService.findCustomer(cfciSvo);
			// 전화번호, webId 비교
			if (cstResult != null) {
				if (StringUtils.isEmpty(svo.getPhoneNo()) || !cstResult.getPhoneNo().equals(svo.getPhoneNo())
						|| StringUtils.isEmpty(svo.getWebMmrId()) || !cstResult.getWebMmrId().equals(svo.getWebMmrId())) {
					return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "잘못된 회원 정보입니다.");
				}
			} else {
				return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "회원 정보가 존재하지 않습니다.");
			}

			// 세션 인증 받은 문자 삭제
			SessionUtil.removeSmsAuthNum();

			// KSHOPSR-4841 비밀번호 유효성 체크
			RestResponse<?> restResponse = customerService.validPassword(svo.getWebMmrId(), svo.getNewPassword());
			if(!HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				return restResponse;
			}

			// KSHOPSR-8739 비밀번호 변경 프로모션
			svo.setEmYn(cstResult.getEmYn());

			return  customerService.resetPassword(svo);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
		}
	}

	/*패스워드를 리셋합니다.*/
	@ApiOperation(value = "비밀번호 초기화", notes = "비밀번호를 초기화합니다.")
	@RequestMapping(value = "/newResetPassword", method = RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "비밀번호 초기화 결과")
	})
	@ResponseBody
	public RestResponse<?> newResetPassword(@Valid @RequestBody CustomerPasswordResetSVO svo) throws RestException{
		// 세션에 휴대폰번호(본인인증) 정보가 있을 경우
		if (SessionUtil.getCrtftelno() != null &&
				svo.getWebMmrId() != null) {
			// 회원 검증
			CustomerFindCstIdSVO cfciSvo = new CustomerFindCstIdSVO();
			// 로그인 세션에서 검사
			if(SessionUtil.getCstId() != null) {
				cfciSvo.setCstId(SessionUtil.getCstId());
			} else {
				// 통합에서 대표회원 ID가 있었을 경우 검사
				if(SessionUtil.getGuestCstId() != null) {
					cfciSvo.setCstId(SessionUtil.getGuestCstId());
				} else {
					cfciSvo.setCstId(SessionUtil.getApCstId());
				}
			}

			if(isEmpty(cfciSvo.getCstId())) {
				return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
			}

			CustomerRVO cstResult = customerService.findCustomer(cfciSvo);
			// 전화번호, webId 비교
			if (cstResult != null) {
				if(cstResult.getUmmrYn().equals(YN_Y)) {
					if (!cstResult.getCrtfTelNo().equals(SessionUtil.getCrtftelno())
							|| !cstResult.getWebMmrId().equals(svo.getWebMmrId())) {
						return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "잘못된 회원 정보입니다. (1)");
					}
				} else {
					if (!cstResult.getPhoneNo().equals(SessionUtil.getCrtftelno())
							|| !cstResult.getWebMmrId().equals(svo.getWebMmrId())) {
						return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "잘못된 회원 정보입니다. (2)");
					}
				}
			} else {
				return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "회원 정보가 존재하지 않습니다.");
			}

			// KSHOPSR-4841 비밀번호 유효성 체크
			RestResponse<?> restResponse = customerService.validPassword(svo.getWebMmrId(), svo.getNewPassword());
			if(!HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				return restResponse;
			}

			// KSHOPSR-7674 [보안성검토] 이전 패스워드 재사용 - 이전 패스워드 동일여부 체크
			CustomerPasswordSVO customerPasswordSVO     = new CustomerPasswordSVO();
			customerPasswordSVO.setWebMmrId(svo.getWebMmrId());
			customerPasswordSVO.setPassword(svo.getNewPassword());	// 변경될 비밀번호

			if (customerService.verifyPassword(customerPasswordSVO)) {
				return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "이전 비밀번호와 동일한 비밀번호는 사용할 수 없습니다.");
			}

			// KSHOPSR-8739 비밀번호 변경 프로모션
			svo.setEmYn(cstResult.getEmYn());

			return  customerService.resetPassword(svo);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
		}
	}

	/*비밀번호를 30일뒤 변경*/
	@ApiOperation(value = "비밀번호 30일 뒤 변경", notes = "비밀번호 변경 알림 시 30일 뒤 다시 알림으로 처리합니다.")
	@RequestMapping(value = "/noChangePassword", method=RequestMethod.GET)
	@ApiResponses({
			@ApiResponse(code = 200, message = "처리결과")
	})
	@ResponseBody
	public RestResponse<?> noChangePassword(HttpServletRequest  request, HttpServletResponse response ) throws RestException{
		CustomerSVO customerSVO = new CustomerSVO();

        LOG.info("noChangePassword START getAllSessionData : {}", SessionUtil.getAllSessionDataString());
		//KSHOPSR-19147 - cstId 가 없는 경우, webCstid 로 대체하여 체크하도록 함.
        customerSVO.setCstId( StringUtil.isEmpty(SessionUtil.getCstId()) ? SessionUtil.getWebCstid() : SessionUtil.getCstId());
		customerSVO.setWebMmrId(SessionUtil.getCstWebId());
		return customerService.noChangePassword(customerSVO, request, response);
	}

	/* 비밀번호 30일뒤로 변경 NEW (로그인 시키지 않음) */
	@ApiOperation(value = "비밀번호 30일 뒤 변경NEW (로그인 시키지 않음)", notes = "비밀번호 변경 알림 시 30일 뒤 다시 알림으로 처리합니다.")
	@RequestMapping(value = "/changePasswordModifyDtm", method=RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "처리결과")
	})
	@ResponseBody
	public RestResponse<Boolean> changePasswordModifyDtm() throws RestException{
		CustomerSVO svo = new CustomerSVO();
		if(!isEmpty(SessionUtil.getCstId())) {
			svo.setCstId(SessionUtil.getCstId());
			svo.setWebMmrId(SessionUtil.getCstWebId());
		} else {
			throw new RestException("고객정보가 입력되지 않았습니다.");
		}
		CommonUtil.setSystemId(svo);
		return customerService.changePasswordModifyDtm(svo);
	}

	/*비밀번호 확인*/
	@ApiOperation(value = "비밀번호 확인", notes = "회원 비밀번호 일치 여부를 확인합니다.")
	@RequestMapping(value = "/verifyPassword", method=RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "비밀번호 확인 결과")
	})
	@ResponseBody
	public Map<String, Object> verifyPassword( @RequestBody CustomerPasswordSVO customerPasswordSVO,HttpServletRequest request) throws RestException{

		//회원정보 수정, 배송지 관리 페이지에서 진입시 캡챠 확인 추가
    	/*
    	if (request.getHeader("REFERER").contains("modifyCustInfo") || request.getHeader("REFERER").contains("deliveryAddress")) {
	    	boolean bResult     = false;
	        if (!StringUtils.isEmpty(customerPasswordSVO.getCaptchaAnswer())){
	            bResult = customerPasswordSVO.getCaptchaAnswer().equals(request.getSession().getAttribute("captcha").toString());
	            if(!bResult){
	            	throw new RestException("보안문자가 일치하지 않습니다. 개인정보보호를 위해 다시 확인 후 입력해 주세요.");
	            }
	        }else {
	        	throw new RestException("보안문자가 일치하지 않습니다. 개인정보보호를 위해 다시 확인 후 입력해 주세요.");
	        }
    	}
    	*/

		customerPasswordSVO.setCstId(SessionUtil.getCstId());
		customerPasswordSVO.setWebMmrId(SessionUtil.getCstWebId());

		HashMap<String, Object> resultMap = new HashMap<>();
		String  strErrCnt               = "";
		String  strAbleLoginDate        = "";
		int nErrCnt = 0;

		LOG.info("아이폰 확인 verifyPassword session cstId ====> " + SessionUtil.getCstId());


		// 고객정보조회
		if(!StringUtils.isEmpty(SessionUtil.getCstId()) && customerPasswordSVO.getCstId().equals(SessionUtil.getCstId())) {
			CustomerRVO cstInfo = customerService.searchCustomerByCstId(SessionUtil.getCstId());

			if(null != cstInfo) {
				strAbleLoginDate = customerService.isLockCutomer(cstInfo);

				if (StringUtil.isEmpty(strAbleLoginDate)) {
					nErrCnt =  customerService.checkPassword(customerPasswordSVO);
					LOG.info("--------------------------nErrCnt------------->" + nErrCnt);

					// 비밀번호 오류가 10회인 경우
					if(nErrCnt >= 10) {
						strAbleLoginDate = DateUtil.addDateFromNow(Calendar.MINUTE, 30, "hh시 mm분");
						resultMap.put("loginLimit", strAbleLoginDate);
						resultMap.put("result", "402");
						resultMap.put("errCnt", nErrCnt);

						return resultMap;
					}

					resultMap.put("errCnt", nErrCnt);
					resultMap.put("result", "200");
				} else {
					// 10번 이상인 경우 30분 뒤 로그인 처리
					strErrCnt = strAbleLoginDate;
					resultMap.put("loginLimit", strAbleLoginDate);
					resultMap.put("result", "402");

					return resultMap;
				}

				try {
					Boolean flag = customerService.verifyPassword(customerPasswordSVO);

					if (flag && (CommonUtil.nvl(request.getHeader("REFERER")).contains("modifyCustInfo") || CommonUtil.nvl(request.getHeader("REFERER")).contains("deliveryAddress"))) {
						SessionUtil.setModifyCustYn("Y");
					}

					LOG.info("ModifyCustYn = " + SessionUtil.getModifyCustYn());
					if(customerService.verifyPassword(customerPasswordSVO)) {
						// 비밀번호 인증 여부 Y로 변경
						SessionUtil.setPwLoginAuthYn("Y");
						resultMap.put("result", "000");
					}else {
						resultMap.put("result", "200");
					}
				} catch (Exception e) {
					LOG.info("verifyPassword Customer information does not match");
					resultMap.put("result", "200");
				}
			}else {
				LOG.info("custInfo null");
				resultMap.put("result", "200");
			}
		}else {
			LOG.info("SessionUtil.getCstId empty");
			resultMap.put("result", "200");
		}

		return resultMap;

	}

	/*비밀번호 검증 및 에러카운트 업데이트*/
	@ApiOperation(value = "비밀번호 검증 및 에러카운트 업데이트", notes = "비밀번호 검증 및 에러카운트 업데이트를 처리합니다.")
	@RequestMapping(value = "/checkPassword", method=RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "처리결과")
	})
	@ResponseBody
	public Map<String, Object> checkPassword(@Valid @RequestBody CustomerPasswordSVO customerPasswordSVO,HttpServletRequest request) throws RestException{
		String  strErrCnt               = "";
		String  strAbleLoginDate        = "";
		int     nErrCnt                 = 0;
		Map<String, Object> resultMap   = new HashMap<>();

		CustomerRVO     rvo = customerService.searchCustomerByCstId(customerPasswordSVO.getCstId());
		strAbleLoginDate = customerService.isLockCutomer(rvo);

		if (!CommonUtil.nvl(SessionUtil.getPrinfoSprnYn()).contentEquals("") && SessionUtil.getPrinfoSprnYn().equalsIgnoreCase("Y")) {
			LOG.info("SessionUtil.getPrinfoSprnYn())------------->" + SessionUtil.getPrinfoSprnYn());
			customerPasswordSVO.setPrInfoSprnYn("Y");
		}

		if (StringUtil.isEmpty(strAbleLoginDate)) {
			if ("Y".equals(customerPasswordSVO.getCaptchaYn())) {
				if (customerPasswordSVO.getCaptchaAnswer().equals((String) request.getSession().getAttribute("captcha"))) {
					nErrCnt =  customerService.checkPassword(customerPasswordSVO);
					resultMap.put("errCnt", nErrCnt);
					LOG.info("--------------------------nErrCnt1------------->" + nErrCnt);
					resultMap.put("result", "200");
				} else {
					// 보안 문자가 일치하지 않음.
					resultMap.put("noCapcha", "Y");
					resultMap.put("result", "401");
				}
			} else {
				nErrCnt =  customerService.checkPassword(customerPasswordSVO);
				LOG.info("--------------------------nErrCnt2------------->" + nErrCnt);
				resultMap.put("errCnt", nErrCnt);
				resultMap.put("result", "200");
			}
		} else {
			// 10번 이상인 경우 30분 뒤 로그인 처리
			strErrCnt = strAbleLoginDate;
			resultMap.put("loginLimit", strAbleLoginDate);
			resultMap.put("result", "402");
		}


		return resultMap;
	}

	/*회원 이름 변경*/
	@ApiOperation(value = "회원 이름 변경", notes = "회원 이름을 변경합니다.")
	@RequestMapping(value = "/auth/updateCstName", method=RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "회원이름변경 결과")
	})
	@ResponseBody
	public RestResponse<?> updateCstName(@Valid @RequestBody CustomerInfoUpdateSVO customerChnageNameSVO) throws RestException{
		if(StringUtil.isEmpty(SessionUtil.getCstWebId())) {
			return new RestResponse<>(HttpStatus.UNAUTHORIZED.toString(), "로그인 후 이용해 주세요.");
		}

		CustomerRVO custRVO = customerService.searchCustomerByCstId(SessionUtil.getCstId());

		// 핸드폰 번호 성별 생년월일
		if (customerChnageNameSVO.getCstName().equals(custRVO.getCustNm()) ||
				customerChnageNameSVO.getCstEngName().equals(custRVO.getCustEngNm())) {

			SessionUtil.setCstNm(custRVO.getCustNm());
			SessionUtil.setCstPhone(custRVO.getPhoneNo());
			SessionUtil.setCrtftelno(custRVO.getCrtfTelNo());
			SessionUtil.setBirthdate(custRVO.getBirDate());
			
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "변경 전/후 고객명이 동일합니다.");
		} else if ((customerChnageNameSVO.getPhoneNo().equals(custRVO.getPhoneNo()) || customerChnageNameSVO.getPhoneNo().equals(custRVO.getCrtfTelNo()))
				&& customerChnageNameSVO.getBirthDay().equals(custRVO.getBirDate())
				&& customerChnageNameSVO.getGender().equals(custRVO.getGnrTpCd())) {

			return customerService.updateCstName(customerChnageNameSVO, custRVO);
		} else {

			SessionUtil.setCstNm(custRVO.getCustNm());
			SessionUtil.setCstPhone(custRVO.getPhoneNo());
			SessionUtil.setCrtftelno(custRVO.getCrtfTelNo());
			SessionUtil.setBirthdate(custRVO.getBirDate());

//			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "본인인증 정보와 일치하지 않습니다. \\n 휴대폰번호가 다를 경우 고객센터(1899-2211)로 문의 바랍니다.");
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "본인인증 정보와 일치하지 않습니다. \n 휴대폰번호가 다를 경우 고객센터(1899-2211)로 문의 바랍니다.");
		}
	}

	/* 고객 CI 등록 및 업데이트*/
	@ApiOperation(value = "고객 CI 등록 및 업데이트", notes = "고객 CI 등록 및 업데이트를 처리합니다.")
	@RequestMapping(value = "/auth/updateIpinCiNo", method=RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "처리결과")
	})
	@ResponseBody
	public RestResponse<?> updateIpinCiNo(@Valid @RequestBody CustomerSVO customerSVO) throws RestException{
		if(StringUtil.isEmpty(customerSVO.getCstId()) || StringUtil.isEmpty(SessionUtil.getCstWebId())) {
			return new RestResponse<>(HttpStatus.UNAUTHORIZED.toString(), "로그인 후 이용해 주세요.");
		}

		if(StringUtil.isEmpty(SessionUtil.getApCi())) {
			return new RestResponse<>(HttpStatus.UNAUTHORIZED.toString(), "본인인증에 실패 하였습니다.");
		}

		// 1. 인증된 정보로 기존 회원이 맞는지 확인
		CustomerRVO custRVO = customerService.searchCustomer(SessionUtil.getCstWebId());

		if ((customerSVO.getCustNm().equals(custRVO.getCustNm()) ||
				customerSVO.getCustEngNm().equals(custRVO.getCustEngNm()))
				&& customerSVO.getPhoneNo().equals(custRVO.getPhoneNo())
				&& customerSVO.getBirthDay().equals(custRVO.getBirDate())
				&& customerSVO.getGender().equals(custRVO.getGnrTpCd())) {

			customerSVO.setIpinCiNo(SessionUtil.getApCi());

			return customerService.updateIpinCiNo(customerSVO);
		} else {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "가입정보와 인증받은 정보가 다릅니다. 가입정보를 다시 확인해 주세요.");
		}
	}

	/*TV 셋탑 아이디 갱신*/
	@ApiOperation(value = "TV 셋탑 ID 갱신", notes = "TV 셋탑 ID를 갱신합니다")
	@RequestMapping(value = "/mergeSaid", method=RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "갱신 결과")
	})
	@ResponseBody
	public RestResponse<?> mergeSaid(@RequestBody SaidUpdateSVO svo) throws RestException{


		if( !StringUtils.isEmpty( svo.getSaid())) {
			if( svo.getSaid().indexOf("\"") > -1) {
				svo.setSaid(  StringUtils.replace( svo.getSaid(), "\"", ""));
			}
		}

		return customerService.mergeSaid(svo);

	}

	@ApiOperation(value = "최근본 상품리스트 등록", notes = "최근본 상품리스트 등록 API")
	@PostMapping(value = "/auth/addRecentProductList")
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> addRecentProductList(@RequestBody List<RecentProductSVO> recentProductSVOList) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();

		if(customerService.addRecentProduct(SessionUtil.getCstId(), recentProductSVOList)) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResult(HttpStatus.OK, messageSource);
		}else {
			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}

		return restResponse;
	}

	@ApiOperation(value = "휴면 회원 복원", notes = "휴면 회원 복원")
	@RequestMapping(value = "/restoreCustomerInfo", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> restoreCustomerInfo(@RequestBody CustomerRestoreSVO cstRestoreSVO, HttpServletResponse response) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();

		restResponse = customerService.restoreCustomerInfo(cstRestoreSVO);

		if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResult(HttpStatus.OK, messageSource);
			SessionUtil.removePrinfoSprnYn();
			LOG.debug(">>>>> restoreCustomerInfo removePrinfoSprnYn - {}", SessionUtil.getPrinfoSprnYn());

			// 휴면 계정 정상 복원 시 만료시간 30분짜리 랜덤 토큰 생성
			String guid = CommonUtil.guid();
			String rndTkn = jwtUtil.mkRndTkn(guid);
			LOG.info("############ loginPage call guid ({}) rndTkn ({})", guid, rndTkn);

			tokenService.writeRndTkn(guid, rndTkn); // 랜덤 토큰 redis 저장

			try {
				CommonUtil.setCookie(response, "rndTkn", rndTkn, -1); // 랜덤 토큰 쿠키 저장
			} catch (UnsupportedEncodingException e) {
				LOG.warn(e.getMessage(), e);
			}

		}

        /*
        if(customerService.restoreCustomerInfo(cstRestoreSVO)) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResult(HttpStatus.OK, messageSource);
            SessionUtil.removePrinfoSprnYn();
            LOG.debug(">>>>> restoreCustomerInfo removePrinfoSprnYn - {}", SessionUtil.getPrinfoSprnYn());
        }else {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }*/

		return restResponse;
	}


	/**
	 * 로그인번호 - 회원가입 처리
	 *
	 * @author goldfish
	 * @since 2019. 9. 27.
	 * @param customerLoginNoSVO
	 * @param request
	 * @param response
	 * @return
	 * @throws RestException
	 */
	@RequestMapping(value = "/loginNoInsert", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public CustomerLoginNoRVO loginNoInsert( @Valid @RequestBody CustomerLoginNoSVO customerLoginNoSVO
			,HttpServletRequest  request, HttpServletResponse response ) throws RestException {

		CustomerLoginNoRVO customerLoginNoRVO = customerLnService.joinCustomerLoginNo(customerLoginNoSVO);

		try {
			if( "Y".equals(StringUtil.null2void(customerLoginNoSVO.getAutoLogin())) ) {
				CommonUtil.setCookie(response, "lnAutoLogin", "Y", -1);
			}else {
				CommonUtil.setCookie(response, "lnAutoLogin", "N", -1);
			}
		} catch (UnsupportedEncodingException e) {
			LOG.warn(e.getMessage(), e);
		}

		return customerLoginNoRVO;
	}


	/**
	 * 로그인번호 - 로그인번호 업데이트
	 *
	 * @author goldfish
	 * @since 2019. 9. 27.
	 * @param customerLoginNoSVO
	 * @param request
	 * @param response
	 * @return
	 * @throws RestException
	 */
	@RequestMapping(value = "/loginNoUpdate", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public CustomerLoginNoRVO loginNoUpdate( @Valid @RequestBody CustomerLoginNoSVO customerLoginNoSVO
			,HttpServletRequest  request, HttpServletResponse response ) throws RestException {

		//customerLoginNoSVO.setCustId(StringUtil.null2void(SessionUtil.getCstId())); // 세션에 안 담김

		CustomerLoginNoRVO searchCstInfo = new CustomerLoginNoRVO();

		searchCstInfo = customerLnService.searchLoginNoCustomerInfo(customerLoginNoSVO);

		CustomerLoginNoRVO customerLoginNoRVO = new CustomerLoginNoRVO();

		if( !customerLoginNoSVO.getLoginNo().equals(StringUtil.null2void(searchCstInfo.getLoginNo())) ) {
			customerLoginNoRVO.setErrCode("1003");
			return customerLoginNoRVO;
		}else {
			customerLoginNoRVO.setErrCode("0000");
			customerLoginNoRVO.setPmode(customerLoginNoSVO.getPmode());

			if( "loginNoUpdate".equals(StringUtil.null2void(customerLoginNoRVO.getPmode())) ) {
				customerLoginNoSVO.setLoginNo("");
				customerLoginNoRVO = customerLnService.loginNoUpdate(customerLoginNoSVO);
			}
		}

		return customerLoginNoRVO;
	}

	/**
	 * 비밀번호 강제업데이트 회원 조회
	 * @author soom1021
	 * @since 2019. 11. 27.
	 * @param svo
	 * @param request
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "비밀번호 강제업데이트 회원 조회", notes = "비밀번호 강제 업데이트 회원 조회")
	@RequestMapping(value = "/searchBlockCustomer", method = RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "결과목록")
	})
	@ResponseBody
	public RestResponse<?> searchBlockCustomer(@Valid @RequestBody CustomerSVO svo, HttpServletRequest request) throws RestException{
		return customerService.searchBlockCustomer(svo);
	}

	/**
	 * 닉네임 등록/수정
	 * @author heomh
	 * @since 2020. 03. 10
	 * @param svo
	 * @param request
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "닉네임 등록/수정", notes = "닉네임 등록/수정")
	@RequestMapping(value = "/insertCustomerNickName", method = RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "처리결과")
	})
	@ResponseBody
	public RestResponse<?> insertCustomerNickName(@Valid @RequestBody CustomerNickNameSVO svo, HttpServletRequest request) throws RestException{
		if(StringUtils.isNotBlank(SessionUtil.getCstId())) {
			svo.setCstId(SessionUtil.getCstId());
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "로그인이 필요한 서비스 입니다.");
		}
		return customerService.insertCustomerNickName(svo);
	}

	/**
	 * 닉네임 체크
	 * @author heomh
	 * @since 2020. 03. 10
	 * @param ncknmNm
	 * @param request
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "닉네임 체크", notes = "닉네임 체크")
	@RequestMapping(value = "/checkNickName/{ncknmNm}", method = RequestMethod.GET)
	@ApiResponses({
			@ApiResponse(code = 200, message = "처리결과")
	})
	@ResponseBody
	public RestResponse<?> checkNickName(@PathVariable(value="ncknmNm") String ncknmNm, HttpServletRequest request) throws RestException{
		CustomerNickNameSVO svo = new CustomerNickNameSVO();
		if(StringUtils.isNotBlank(ncknmNm)) {
			svo.setNcknmNm(ncknmNm);
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "닉네임을 입력해 주세요.");
		}
		if(StringUtils.isNotBlank(SessionUtil.getCstId())) {
			svo.setCstId(SessionUtil.getCstId());
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "로그인이 필요한 서비스 입니다.");
		}
		return customerService.checkNickName(svo);
	}

	/**
	 * 마케팅 정보수집 동의여부 저장
	 * @author KJH
	 * @since 2020. 08. 18
	 * @param svo
	 * @param request
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "마케팅 정보수집 동의여부 저장", notes = "마케팅 정보수집 동의여부 저장")
	@RequestMapping(value = "/updateCustomerMktAgree", method = RequestMethod.POST)
	@ApiResponses({
			@ApiResponse(code = 200, message = "처리결과")
	})
	@ResponseBody
	public RestResponse<?> updateCustomerMktAgree(@Valid @RequestBody CustomerMktAgreeSVO svo, HttpServletRequest request) throws RestException{
		if(StringUtils.isNotBlank(SessionUtil.getCstId())) {
			svo.setCstId(SessionUtil.getCstId());
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "로그인이 필요한 서비스 입니다.");
		}
		return customerService.updateCustomerMktAgree(svo);
	}

	@RequestMapping(value = "/updateNickName", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> updateNickName(@RequestBody CustomerNickNameSVO svo) throws RestException{
		if(StringUtils.isNotBlank(SessionUtil.getCstId())) {
			svo.setCstId(SessionUtil.getCstId());
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "로그인이 필요한 서비스 입니다.");
		}

		return customerService.updateNickName(svo);
	}

	/**
	 * 닉네임 삭제
	 * @author heomh
	 * @since 2020. 03. 10
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@RequestMapping(value = "/deleteNickName", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> deleteNickName(@RequestBody CustomerNickNameSVO svo) throws RestException{
		if(StringUtils.isNotBlank(SessionUtil.getCstId())) {
			svo.setCstId(SessionUtil.getCstId());
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "로그인이 필요한 서비스 입니다.");
		}

		return customerService.deleteNickName(svo);
	}

	/**
	 * 이메일 수정
	 * @author heomh
	 * @since 2020. 03. 10
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@RequestMapping(value = "/updateEmailAddr", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> updateEmailAddr(@RequestBody CustomerChangeEmailSVO svo) throws RestException{

		if(StringUtils.isNotBlank(SessionUtil.getCstId())) {
			svo.setCustId(SessionUtil.getCstId());
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "로그인이 필요한 서비스 입니다.");
		}

		RestResponse<?> restResponse = customerService.updateEmailAddr(svo);

		if("200".equals(restResponse.getResultCode())){
			SessionUtil.setCstEmail(svo.getChangeEmail());

			customerService.searchPushEmailYn(svo);
		}

		return restResponse;
	}

	/**
	 * 휴면방지기간 설정
	 * @author jhn
	 * @since 2020. 11. 04
	 * @param customerSVO
	 * @return
	 * @throws RestException
	 */
	@RequestMapping(value = "/updateChangeDormandy", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> updateChangeDormandy(@Valid @RequestBody CustomerSVO customerSVO) throws RestException{
		if(StringUtils.isNotBlank(SessionUtil.getCstId())) {
			customerSVO.setCstId(SessionUtil.getCstId());
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "로그인이 필요한 서비스 입니다.");
		}
		return customerService.updateChangeDormandy(customerSVO);
	}

	/*휴면 회원 관련 세션 저장 내용 초기화 - reStorePrinfoYN, prinfoSprnStorYn*/
	@RequestMapping(value = "/removeDormantSnsFlag", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> removeDormantSnsFlag(HttpServletRequest request) throws RestException{

		LOG.debug(">>>>> removeDormantSnsFlag reStorePrinfoYN ===> {}", SessionUtil.getReStorePrinfoYN());
		LOG.debug(">>>>> removeDormantSnsFlag prinfoSprnStorYn ===> {}", SessionUtil.getPrinfoSprnYn());

		SessionUtil.removeReStorePrinfoYN();
		SessionUtil.removePrinfoSprnYn();

		RestResponse<?> restResponse = new RestResponse<>();
		restResponse.setResultCode(HttpStatus.OK.toString());
		return restResponse;
	}

	/**
	 * tv회원 분리 보관 대상 확인
	 * @author jhn
	 * @since 2020. 12. 08
	 * @param customerFindSVO
	 * @return
	 * @throws RestException
	 */
	@RequestMapping(value = "/findCustomerTvMemDormantCheck", method = RequestMethod.POST)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> findCustomerTvMemDormantCheck(@Valid @RequestBody CustomerFindSVO customerFindSVO) throws RestException{
		//List<CustomerFindRVO> result = customerService.findCustomerIdForWithdrawal(customerFindSVO);
		try {
			List<CustomerFindRVO> result = customerService.findCustomerTvMemDormantCheck(customerFindSVO);
			//List<CustomerFindRVO> result2 = new ArrayList<>();
			RestResponse<?> restResponse = new RestResponse<List<CustomerFindRVO>>();

			LOG.info("findCustomerTvMemDormantCheck 값 ====> " + result.size());

			if(result != null) {
				if(result.size() > 1) {
					//2개 이상일 경우
					restResponse.setResultMessage("{'code':2}");
				}else {
					//1개 경우
					String cstId = "";
					cstId = result.get(0).getCustId();
					restResponse.setResultMessage("{'cst_id': " + cstId + ", 'code':1}");
				}

				restResponse.setResultCode(HttpStatus.OK.toString());

			}else {
				//일치하는 사람이 없을 경우
				restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
				restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			}

			return restResponse;

		}catch (Exception e) {
			//LOG.error("findCustomerTvMemDormantCheck logic ERROR : {}", e.getMessage());
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}
	}

	/**
	 * 개인통관고유부호 변경
	 * @author jhn
	 * @since 2020. 12
	 * @param customerSVO
	 * @return
	 * @throws RestException
	 */
	@RequestMapping(value = "/upadteChangeUniPassNum", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> upadteChangeUniPassNum(@Valid @RequestBody CustomerSVO customerSVO) throws RestException{
		if(StringUtils.isNotBlank(SessionUtil.getCstId())) {
			customerSVO.setCstId(SessionUtil.getCstId());
			String indvIhrtCuclMark = customerSVO.getIndvIhrtCuclMark();
			LOG.info("개인통관고유부호값  원본 indvIhrtCuclMark : " + indvIhrtCuclMark);

			customerSVO.setIndvIhrtCuclMark(indvIhrtCuclMark.toUpperCase());
			LOG.info("개인통관고유부호값  대문자 변환 indvIhrtCuclMark : " + customerSVO.getIndvIhrtCuclMark());
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "로그인이 필요한 서비스 입니다.");
		}
		return customerService.upadteChangeUniPassNum(customerSVO);
	}

	/**
	 * 개인통관고유부호 삭제
	 * @author jhn
	 * @since 2020. 12
	 * @param customerSVO
	 * @return
	 * @throws RestException
	 */
	@RequestMapping(value = "/deleteChangeUniPassNum", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> deleteChangeUniPassNum(@Valid @RequestBody CustomerSVO customerSVO) throws RestException{
		if(StringUtils.isNotBlank(SessionUtil.getCstId())) {
			customerSVO.setCstId(SessionUtil.getCstId());
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "로그인이 필요한 서비스 입니다.");
		}
		return customerService.deleteChangeUniPassNum(customerSVO);
	}

	/**
	 * 개인통관고유부호 유효성 검사
	 * @author jhn
	 * @since 2020. 12
	 * @param custNm
	 * @param request
	 * @return
	 * @throws RestException
	 */
	@ApiOperation(value = "개인통관고유부호 유효성 검사", notes = "개인통관고유부호 유효성 검사")
	@RequestMapping(value = "/uniPassNumCheck/{indvIhrtCuclMark}/{custNm}/{custPhone}", method = RequestMethod.GET)
	@ApiResponses({@ApiResponse(code = 200, message = "처리결과")})
	@ResponseBody
	public RestResponse<?> uniPassNumCheck(@PathVariable(value="indvIhrtCuclMark") String indvIhrtCuclMark
			, @PathVariable(value="custNm") String custNm
			, @PathVariable(value="custPhone") String custPhone
			, HttpServletRequest request) throws RestException{
		CustomerSVO svo = new CustomerSVO();
		if(StringUtils.isNotBlank(indvIhrtCuclMark) && StringUtils.isNotBlank(custNm)) {
			svo.setIndvIhrtCuclMark(indvIhrtCuclMark);
			svo.setCustNm(custNm);
			svo.setCustPhone(custPhone);
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "개인통관고유부호를 입력해 주세요.");
		}

		if(StringUtils.isNotBlank(SessionUtil.getCstId())) {
			svo.setCstId(SessionUtil.getCstId());
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "로그인이 필요한 서비스 입니다.");
		}

		return customerService.uniPassNumCheck(svo);
	}

	/**
	 * tv 비밀번호 설정
	 * @author jhn
	 * @since 2021. 01
	 * @param customerSPSVO
	 * @return
	 * @throws RestException
	 */
	@RequestMapping(value = "/updateTvMobilePassword", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> updateTvMobilePassword(@Valid @RequestBody CustomerSettopPasswordSVO customerSPSVO) throws RestException{
		RestResponse<?> restResponse = new RestResponse<>();
		if( !StringUtils.isEmpty( customerSPSVO.getSaid())) {
			if( customerSPSVO.getSaid().indexOf("\"") > -1) {
				customerSPSVO.setSaid(  StringUtils.replace( customerSPSVO.getSaid(), "\"", ""));
			}
		}else {
			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			restResponse.setResultMessage("셋탑박스 ID가 존재하지 않습니다.\n잠시 후 이용해 주세요.");
			return restResponse;
		}
		LOG.info("cstid : " + customerSPSVO.getCstId() + "/ said : " + customerSPSVO.getSaid());
		String said   = StringUtil.null2void(aes256Cipher.decrypt(customerSPSVO.getSaid()) !=null ? aes256Cipher.decrypt(customerSPSVO.getSaid()) : customerSPSVO.getSaid());
		customerSPSVO.setSaid(said);
		LOG.info("said 복호화 거친 : " + said);
		restResponse = customerService.updateTvMobilePassword(customerSPSVO);

		return restResponse;
	}

	@ApiOperation(value = " TV 회원 인증", notes = " TV 회원 인증")
	@RequestMapping(value = "/searchCustomerTv", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<CustomerTvRVO> searchCustomerTv(@RequestBody CustomerTvSVO   svo) throws RestException {
		RestResponse<CustomerTvRVO> res = new RestResponse<>();
		CustomerTvRVO rvo = new CustomerTvRVO();
		res.setResultCode(HttpStatus.OK.toString());
		res.setResultMessage("정상적으로 조회되었습니다.");

		if(isEmpty(SessionUtil.getApCi())) {
			throw new RestUnwatchedException("500", "CI를 찾을 수 없습니다.");
		}

		List<CustomerRVO> rvos = customerService.searchCustomerTv(svo);

		// CI가 일치하는 통합계정이 있는지 확인
		CustomerRVO intgRvo = rvos.stream()
				.filter(o -> "Y".equals(o.getUmmrYn()))
				.filter(o -> SessionUtil.getApCi().equals(o.getIpinCiNo()))
				.findFirst()
				.orElse(null);

		// 없다면, 통합계정은 모두 필터링
		if(isEmpty(intgRvo)) {
			rvos = rvos.stream()
					.filter(o -> "N".equals(o.getUmmrYn()))
					.collect(Collectors.toList());
		} else {
			// 있다면, 통합계정만 비교에 사용
			rvos.clear();
			rvos.add(intgRvo);
		}
        
        /* TV 회원 인증의 경우의 수
        주문취소 , 배송지 추가 > cstId / 간편가입(비회원) > cstId=null / 주문 > cstId or cstId=null
        주문취소 , 배송지 추가, 간편가입(비회원), 주문 > said, redirect_url

         * 식별자로 회원 정보 조회
        조회된 고객 번호가 없음 - (공통) 신규 가입 화면 이동 - 가입 완료(주문서 이동-로그인, 그외 X) resultCdoe 404
                                                    - 배송지추가/변경, 주문취소 - 유효하지 않은 URL 알럿  
        조회된 고객 번호 있음 - 넘어온 고객 번호 있음 - (주문-회원), 배송지추가, 주문취소 링크
                                                                                          - 일치 - 로그인 - 주문서/배송지/주문취소 이동 ex) resultCode 10
                                                                                          - 불일치 - 유효하지 않은 URL 알럿 ex)  resultCode 20
                                                 - 넘어온 고객 번호 없음 - (주문-비회원), 고객 등록 링크
                                                                                          - 조회된 고개 1개 - TV비밀번호 유무 - 있음 - TVA 회원명 안내 이동 ex) resultCode 30
                                                                                                                                                           - 없음 - TV 비밀번호 설정 이동 ex) resultCode 40
                                                                                          - 조회된 고객 n개 - said 일치 > 알럿 ex) resultCode 60
                                                                                                                         - 임직원 존재 > 가장 최근 주문한 고객 - TV비밀번호 유무 - 이후 동일
                                                                                                                         - 우선순위 별로 찾은 고객 없을때 > 가장 최근에 회원 가입한 고객으로 맞춰? ex) resultCode 50 
        */

		if (svo == null) svo = new CustomerTvSVO();

		if (rvos == null || rvos.size() == 0) { // 조회된 고객 번호가 없음 > (공통) 신규 가입 화면 이동
			if(svo.getRedirect_url() != null && (svo.getRedirect_url().contains("deliveryAddress") || svo.getRedirect_url().contains("orderDetail"))) { // 배송지 , 주문 취소 일떄
				rvo.setResult("20");
			}else {
				if(svo.getRedirect_url() != null && svo.getRedirect_url().contains("orderSheet")){ // 주문서
					// 넘어온 고객번호가 없는경우 가입
					if(svo.getCstId() == null || svo.getCstId().equalsIgnoreCase("null") || svo.getCstId().equalsIgnoreCase("")) {
						rvo.setResult("404-1"); // 404
					}else {
						rvo.setResult("20"); // 20
					}
				}
				else {
					rvo.setResult("404"); // 404
				}
			}
			rvo.setCstId(svo.getCstId());
			rvo.setSaid(svo.getSaid());
		}else{ // 조회된 고객 번호 있음
			LOG.info(">>>>> 1");
			// 넘어 온 고객 번호가 없음 - (주문-비회원) / 고객등록
			if(svo.getCstId() == null || svo.getCstId().equalsIgnoreCase("null") || svo.getCstId().equalsIgnoreCase("")) {
				LOG.info(">>>>> 2");
				if(rvos.size() == 1) {
					LOG.info(">>>>> 3");
					svo.setCstId(rvos.get(0).getCustId());
					//svo.setSaid(rvos.get(0).getSaid());
					LOG.info(">>>>> :: CstId: {}, Said: {} ", svo.getCstId(), svo.getSaid());
					if(StringUtil.null2void(rvos.get(0).getSaidWtwYn()).equals("")) { // said 불일치
						if(customerService.searchTvPwCnt(svo) > 0) { // TV 비밀번호 유
							if(svo.getRedirect_url() != null && svo.getRedirect_url().contains("orderSheet")) { // 주문서 - 알럿 없이 - 로그인 - 홈
								rvo.setResult("30-4");
								LOG.info(">>>>> 4-4");
							}else { // 고객 등록 > 알럿 : " " - 로그인 홈
								rvo.setResult("30-3"); // 알럿 : 로그인 되었... 기존 비밀번호(4자리)를 입력... , 로그인 > 홈? 이거 문의!
								LOG.info(">>>>> 4-1");
							}
						}else {
							rvo.setResult("40"); // TV 비밀번호 설정 - insert
						}
						LOG.info(">>>>> 5");
					}else{
						if(customerService.searchTvPwCnt(svo) > 0) { // TV 비밀번호 유
							if(StringUtil.null2void(rvos.get(0).getSaidWtwYn()).equals("Y")) { // said 일치 - 해지 상태
								rvo.setResult("30-1"); // 알럿 : 로그인 되었... 기존 비밀번호(4자리)를 입력... , 로그인 > 홈(해지 > 미해지로 변경)
							}else {
								rvo.setResult("30-2"); // 알럿 : 이미 K쇼핑 회원.. 즐.. > 로그인 > 홈
							}
							LOG.info(">>>>> 4");
						}else { // TV 비밀번호 무
							rvo.setResult("40"); // TV 비밀번호 설정 - update , 해지상태 > 비해지로 변경 , 비 해지는 유지 < 무조건 해지상태 N으로 변경하면 됨
							LOG.info(">>>>> 5-1");
						}
					}

					rvo.setCstId(svo.getCstId());
					rvo.setSaid(svo.getSaid());

				}else { // 조회된 고객이 n개 일때 찾은 cstId를 기억해야 함
					LOG.info(">>>>> 6");
					rvo.setResult("50"); // n개의 고객이 조회 되었지만, 우선순위 조건에 맞는 고객이 없을 경우
					rvo.setCstId(svo.getCstId());
					rvo.setSaid(svo.getSaid());
					LOG.info(">>>>> :: CstId: {}, Said: {} ", svo.getCstId(), svo.getSaid());
					int findCstCnt = 0;

					for(int i=0; i < rvos.size(); i++) {

						if(!StringUtil.null2void(rvos.get(i).getSaidWtwYn()).equals("")) { // 우선 순위 매칭 > said 일치 경우
							LOG.info(">>>>> 7");
							svo.setCstId(rvos.get(i).getCustId());
							LOG.info(">>>>> :: CstId: {}, Said: {} ", svo.getCstId(), svo.getSaid());
							if(customerService.searchTvPwCnt(svo) > 0) { // TV 비밀번호 유
								if(StringUtil.null2void(rvos.get(i).getSaidWtwYn()).equals("Y")) { // said 일치 - 해지 상태
									rvo.setResult("30-1"); // 알럿 : 로그인 되었... 기존 비밀번호(4자리)를 입력... , 로그인 > 홈(해지 > 미해지로 변경)
								}else {
									rvo.setResult("30-2"); // 알럿 : 이미 K쇼핑 회원.. 즐.. > 로그인 > 홈
								}
								LOG.info(">>>>> 4");
							}else { // TV 비밀번호 무
								rvo.setResult("40"); // TV 비밀번호 설정 - update , 해지상태 > 비해지로 변경 , 비 해지는 유지 < 무조건 해지상태 N으로 변경하면 됨
								LOG.info(">>>>> 5-1");
							}
							rvo.setCstId(svo.getCstId());
							rvo.setSaid(svo.getSaid());
							findCstCnt++;
							break;
						}
					}

					if(findCstCnt < 1) {
						for(int i=0; i < rvos.size(); i++) {
							LOG.info(">>>>> 10");
							if(rvos.get(i).getEmYn() != null && rvos.get(i).getEmYn().equalsIgnoreCase("Y")) { // 임직원 있나? > TV 비밀번호 설정
								LOG.info(">>>>> 11");
								svo.setCstId(rvos.get(i).getCustId());
								//svo.setSaid(rvos.get(i).getSaid());
								LOG.info(">>>>> :: CstId: {}, Said: {} ", svo.getCstId(), svo.getSaid());
								if(customerService.searchTvPwCnt(svo) > 0) { // TV 비밀번호 유 - 임직원 , said불일치 > 로그인 시키면서 입력 받은 said로 셋탑 등록(mergeSaid)
									if(svo.getRedirect_url() != null && svo.getRedirect_url().contains("orderSheet")) { // 주문서 - 알럿 없이 - 로그인 - 홈
										rvo.setResult("30-4");
										LOG.info(">>>>> 4-4");
									}else { // 고객 등록 > 알럿 : " " - 로그인 홈
										rvo.setResult("30-3"); // 알럿 : 로그인 되었... 기존 비밀번호(4자리)를 입력... , 로그인 > 홈? 이거 문의!
										LOG.info(">>>>> 4");
									}
								}else { // TV 비밀번호 무
									rvo.setResult("40"); // TV 비밀번호 설정 - update , 해지상태 > 비해지로 변경 , 비 해지는 유지 < 무조건 해지상태 N으로 변경하면 됨
									LOG.info(">>>>> 5-1");
								}

								rvo.setCstId(svo.getCstId());
								rvo.setSaid(svo.getSaid());
								findCstCnt++;
								break;
							}
						}
					}

					if(findCstCnt < 1) { // 가장 최근 셋탑 아이디 등록일 > TV 비밀번호 설정
						LOG.info(">>>>> 14");
						Date ori = null;
						for(int i=0; i < rvos.size(); i++) {

							if(rvos.get(i).getRcntOrdDtm() != null && i == 0) { //yyyyMMddHHmmss
								LOG.info(">>>>> 15");
								ori = DateUtil.getDate(rvos.get(i).getRcntOrdDtm(), "yyyyMMddHHmmss");
								svo.setCstId(rvos.get(i).getCustId());
								//svo.setSaid(rvos.get(i).getSaid());
								LOG.info(">>>>> :: CstId: {}, Said: {} ", svo.getCstId(), svo.getSaid());
								findCstCnt++;
							}

							if(rvos.get(i).getRcntOrdDtm() != null && i > 0) {
								LOG.info(">>>>> 16");
								if(ori != null && ori.before(DateUtil.getDate(rvos.get(i).getRcntOrdDtm(), "yyyyMMddHHmmss")  )){ // ori 보다 이후 날짜 일때만 실행
									svo.setCstId(rvos.get(i).getCustId());
									//svo.setSaid(rvos.get(i).getSaid());
									LOG.info(">>>>> :: CstId: {}, Said: {} ", svo.getCstId(), svo.getSaid());
									findCstCnt++;
								}
								if(ori == null) {
									ori = DateUtil.getDate(rvos.get(i).getRcntOrdDtm(), "yyyyMMddHHmmss");
									svo.setCstId(rvos.get(i).getCustId());
									LOG.info(">>>>> :: CstId: {}, Said: {} ", svo.getCstId(), svo.getSaid());
									findCstCnt++;
								}
							}

						}

						if(findCstCnt > 0) {
							LOG.info(">>>>> 17");

							if(customerService.searchTvPwCnt(svo) > 0) { // TV 비밀번호 유 - 가장 최근 셋탑 아이디 등록일  , said불일치 > 로그인 시키면서 입력 받은 said로 셋탑 등록(mergeSaid)
								if(svo.getRedirect_url() != null && svo.getRedirect_url().contains("orderSheet")) { // 주문서 - 알럿 없이 - 로그인 - 홈
									rvo.setResult("30-4");
									LOG.info(">>>>> 4-4");
								}else { // 고객 등록 > 알럿 : " " - 로그인 홈
									rvo.setResult("30-3"); // 알럿 : 로그인 되었... 기존 비밀번호(4자리)를 입력... , 로그인 > 홈? 이거 문의!
									LOG.info(">>>>> 4");
								}
							}else { // TV 비밀번호 무
								rvo.setResult("40"); // TV 비밀번호 설정 - update , 해지상태 > 비해지로 변경 , 비 해지는 유지 < 무조건 해지상태 N으로 변경하면 됨
								LOG.info(">>>>> 5-1");
							}

							rvo.setCstId(svo.getCstId());
							rvo.setSaid(svo.getSaid());
							LOG.info(">>>>> :: CstId: {}, Said: {} ", svo.getCstId(), svo.getSaid());
						}
					}

					if(findCstCnt < 1) { // 가장 최근 가입 고객 찾기 > TV 비밀번호 설정  instDtm
						LOG.info(">>>>> 23");
						Date ori = null;
						for(int i=0; i < rvos.size(); i++) {

							if(rvos.get(i).getInstDtm() != null && i == 0) { // Date type
								LOG.info(">>>>> 24");
								ori = rvos.get(i).getInstDtm();
								svo.setCstId(rvos.get(i).getCustId());
								//svo.setSaid(rvos.get(i).getSaid());
								LOG.info(">>>>> :: CstId: {}, Said: {} ", svo.getCstId(), svo.getSaid());
								findCstCnt++;
							}

							if(rvos.get(i).getInstDtm() != null && i > 0) {
								LOG.info(">>>>> 25");
								if(ori != null && ori.before(rvos.get(i).getInstDtm() )){ // ori 보다 이후 날짜 일때만 실행
									svo.setCstId(rvos.get(i).getCustId());
									//svo.setSaid(rvos.get(i).getSaid());
									LOG.info(">>>>> :: CstId: {}, Said: {} ", svo.getCstId(), svo.getSaid());
									findCstCnt++;
								}
								if(ori == null) {
									ori = rvos.get(i).getInstDtm();
									svo.setCstId(rvos.get(i).getCustId());
									LOG.info(">>>>> :: CstId: {}, Said: {} ", svo.getCstId(), svo.getSaid());
									findCstCnt++;
								}
							}

						}

						if(findCstCnt > 0) {
							LOG.info(">>>>> 26");
							if(customerService.searchTvPwCnt(svo) > 0) { // TV 비밀번호 유 - 가장 최근 가입 고객  , said불일치 > 로그인 시키면서 입력 받은 said로 셋탑 등록(mergeSaid)
								if(svo.getRedirect_url() != null && svo.getRedirect_url().contains("orderSheet")) { // 주문서 - 알럿 없이 - 로그인 - 홈
									rvo.setResult("30-4");
									LOG.info(">>>>> 4-4");
								}else { // 고객 등록 > 알럿 : " " - 로그인 홈
									rvo.setResult("30-3"); // 알럿 : 로그인 되었... 기존 비밀번호(4자리)를 입력... , 로그인 > 홈? 이거 문의!
									LOG.info(">>>>> 4");
								}
							}else { // TV 비밀번호 무
								rvo.setResult("40"); // TV 비밀번호 설정 - update , 해지상태 > 비해지로 변경 , 비 해지는 유지 < 무조건 해지상태 N으로 변경하면 됨
								LOG.info(">>>>> 5-1");
							}

							rvo.setCstId(svo.getCstId());
							rvo.setSaid(svo.getSaid());
							LOG.info(">>>>> :: CstId: {}, Said: {} ", svo.getCstId(), svo.getSaid());
						}
					}

				}

			}else { // 넘어 온 고객 번호가 있음 - (주문-회원), 배송지추가, 주문취소

				int findCstCnt = 0;
				LOG.info(">>>>> 20");
				for(int i=0; i < rvos.size(); i++) {
					if(svo.getCstId().equalsIgnoreCase(rvos.get(i).getCustId())) { // 일치 - 로그인 - 주문서 이동, 배송지 이동, 주문취소 이동
						LOG.info(">>>>> 21");
						rvo.setResult("10");
						findCstCnt++;
						break;
					}
				}

				if(findCstCnt < 1) {
					LOG.info(">>>>> 22");
					rvo.setResult("20"); // 불일치 - 유효하지 않은 URL 알럿
				}

				rvo.setCstId(svo.getCstId());
				rvo.setSaid(svo.getSaid());
				LOG.info(">>>>> :: CstId: {}, Said: {} ", svo.getCstId(), svo.getSaid());
			}
		}

		rvo.setCustNm(svo.getCustNm());

		SessionUtil.setCstId(rvo.getCstId());
		SessionUtil.setCstNm(rvo.getCustNm());
		SessionUtil.setSaId(rvo.getSaid());

		res.setData(rvo);

		return res;
	}

	@ApiOperation(value = " TV 회원 cstId 조회", notes = " TV 회원 cstId 조회")
	@RequestMapping(value = "/searchCustomerTvCstId", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public Map<String, Object> searchCustomerTvCstId(@RequestBody CustomerTvSVO   svo) throws RestException {

		Map<String, Object> resultMap   = new HashMap<>();
		List<CustomerRVO> rvos = customerService.searchCustomerTv(svo);
		if (svo == null) svo = new CustomerTvSVO();
		String orginSaid = svo.getSaid();

		if (rvos == null || rvos.size() == 0) {
			resultMap.put("result", HttpStatus.NOT_FOUND); // 404
		}else{ // 조회된 고객 번호 있음
			if(svo.getCstId() == null || svo.getCstId().equalsIgnoreCase("null") || svo.getCstId().equalsIgnoreCase("")) {
				for(int i=0; i < rvos.size(); i++) {
					String svoCstId = "";
					String svoSaid = "";
					svo.setCstId(rvos.get(i).getCustId());
					svo.setSaid(rvos.get(i).getSaid());

					svoCstId = svo.getCstId();
					svoSaid = svo.getSaid();
					LOG.info("svoCstId : " +  svoCstId + " / svoSaid : " + svoSaid);
					if(rvos.size() > 1) {
						resultMap.put("cstId", svo.getCstId());
					}else {
						if(orginSaid.equals(svoSaid)) {
							resultMap.put("cstId", svo.getCstId());
						}
					}

				}

				LOG.info(">>>>> :: CstId: {}, Said: {} , orginSaid {}", svo.getCstId(), svo.getSaid(), orginSaid);
			}

		}
		return resultMap;
	}

	@ApiOperation(value = "회원 이용 불능 조건 조회", notes = "탈퇴, 통합 흡수 계정 체크")
	@RequestMapping(value = "/searchInvldCustomer", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public Map<String, Object> searchInvldCustomer(HttpServletRequest request) throws RestException {

		Map<String, Object> resultMap   = new HashMap<>();
		resultMap.put("resultCode", "200");

		if(SessionUtil.getCstId() != null) {
			CustomerSVO svo = new CustomerSVO();
			svo.setCstId(SessionUtil.getCstId());

			CustomerRVO rvo = customerService.searchInvldCustomer(svo);

			if (rvo != null) {
				if(StringUtil.null2void(rvo.getWtwYn()).equals("Y")) { // 탈퇴 회원
					resultMap.put("resultCode", "404");
				}
				if(StringUtil.null2void(rvo.getIsInvldAccnt()).equals("Y")) { // 흡수된 계정 인가?
					resultMap.put("resultCode", "404");
				}

				LOG.info(">>>>> :: CstId: {}, WtwYn: {}, isInvldAccnt: {} ", rvo.getCustId(), rvo.getWtwYn(), rvo.getIsInvldAccnt());
			}
		}

		return resultMap;
	}

	@ApiOperation(value = "15세이상여부 조회", notes = "고객ID를 이용한 회원나이가 만 15세 이상인지 조회합니다.")
	@RequestMapping(value = "/chkAge15", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<Boolean> chkAge15(HttpServletRequest request) throws RestException {

		RestResponse<Boolean> 	restResponse = new RestResponse<>();

		if(SessionUtil.getCstId() == null || SessionUtil.getCstId().isEmpty()) {

			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
			restResponse.setData(false);

			return restResponse;

		}

		CustomerSVO svo = new CustomerSVO();
		svo.setCstId(SessionUtil.getCstId());

		return customerService.chkAge15(svo);
	}

	@ApiOperation(value = "고객 (최근/당월) 등급 조회", notes = "고객 (최근/당월) 등급 조회합니다, stdYymmYn(TM-당월, 미설정-최근)")
	@RequestMapping(value = "/searchCstLevel")
	@ResponseBody
	public CustomerRVO  searchCstLevel(@Valid @RequestBody CustomerSVO  customerSVO, HttpServletRequest request) throws RestException {

		// 세션에 들어간,  제휴 등급 관련 결과/메시지 초기화
		SessionUtil.removeBzetApiCode();
		SessionUtil.removeBzetApiMsg();

		LOG.info(">>>>> 제휴 등급 세션 결과/메시지 초기화 cstId ({})  BzetApiCode ({}) BzetApiMsg ({})" , SessionUtil.getCstId(), SessionUtil.getBzetApiCode(), SessionUtil.getBzetApiMsg());

		CustomerRVO rvo = null;
		// 세션에 있는 고객 ID를 가져옴
		if(SessionUtil.getCstId() != null && !SessionUtil.getCstId().isEmpty()) {
			customerSVO.setCstId(SessionUtil.getCstId());
			rvo = customerService.searchCstLevel(customerSVO);
			// 고객명 마스킹 처리
			if(rvo != null && StringUtil.isNotEmpty(rvo.getCustNm())) rvo.setCustNm(StringUtil.getMaskingCstNm(rvo.getCustNm()));
		}else {
			LOG.info(">>>>> :: cstId is null in Session");
		}

		return rvo;
	}

	@ApiOperation(value = "고객 다음달 예상 등급 조회", notes = "고객 다음달 예상 등급 조회")
	@RequestMapping(value = "/searchFrcCstLevel")
	@ResponseBody
	public CustomerRVO  searchFrcCstLevel(@Valid @RequestBody CustomerSVO  customerSVO, HttpServletRequest request) throws RestException {

		CustomerRVO rvo = null;

		// 세션에 있는 고객 ID를 가져옴
		if(SessionUtil.getCstId() != null && !SessionUtil.getCstId().isEmpty()) {
			customerSVO.setCstId(SessionUtil.getCstId());
			rvo = customerService.searchFrcCstLevel(customerSVO);
		}else {
			LOG.info(">>>>> :: cstId is null in Session");
		}

		return rvo;
	}


	@ApiOperation(value = "인증토큰갱신", notes = "알파기버전")
	@PostMapping(value = "/chklogin", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public RestResponse<AuthRVO>  chklogin(@Valid @RequestBody AuthSVO authSvo) throws RestException {

		RestResponse<AuthRVO> restResponse = new RestResponse<>();
		AuthRVO authRVO;

		LOG.info(">>>>> chkLogin param :::: {}",authSvo);

		try{
			authRVO = authService.authenticate(authSvo.getNkat(), authSvo.getNkrt(), authSvo.getAutoLogin());

			/*ksohpsr-3862, 4267*/
			if(jwtUtil.getUserId(authRVO.getNkrt())!=null){

				authRVO.setEncCstId(aes256Cipher.encrypt(jwtUtil.getUserId(authRVO.getNkrt())));
				boolean emYn = customerService.checkEmployee(jwtUtil.getUserId((authRVO.getNkrt())));

				if(emYn)	{	authRVO.setEmYn("Y");	}
				else 		{	authRVO.setEmYn("N");	}
			}

			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(authRVO);

		} catch (CustomAuthenticationException e) {
			restResponse.setResultCode(HttpStatus.FORBIDDEN.toString());
			restResponse.setResultMessage("인증 실패했습니다.");

		} catch (Exception e) {
			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			restResponse.setResultMessage("오류가 발생했습니다.");
		}

		return restResponse;
	}

	@ApiOperation(value = "고객 등급 조회", notes = "고객 등급이 실버 이상인지 확인한다.")
	@RequestMapping(value = "/chkCstLevel", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<Boolean> chkCstLevel(HttpServletRequest request) throws RestException {

		RestResponse<Boolean> 	restResponse = new RestResponse<>();

		CustomerRVO rvo = null;
		boolean chkCst = false;

		restResponse.setResultCode(HttpStatus.OK.toString());
		restResponse.setResultMessage("정상적으로 처리되었습니다.");

		// 세션에 있는 고객 ID를 가져옴
		if(SessionUtil.getCstId() != null && !SessionUtil.getCstId().isEmpty()) {
			CustomerSVO  customerSVO = new CustomerSVO();
			customerSVO.setCstId(SessionUtil.getCstId());
			rvo = customerService.searchCstLevel(customerSVO);
			if(rvo != null) {
				if("111".equals(rvo.getCustLevelTpCd()) || "121".equals(rvo.getCustLevelTpCd())) {
					chkCst = true;
				}
			}
			restResponse.setData(chkCst);
		}else {
			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
			restResponse.setData(false);

			return restResponse;
		}

		return restResponse;
	}

	/**
	 * KT 그룹 제3자 정보 동의 등록 및 수정
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@RequestMapping(value = "/mdyKtGrp3rdInfAg", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public RestResponse<?> mdyKtGrp3rdInfAg(@RequestBody CustomerSVO svo) throws RestException{
		if(StringUtils.isNotBlank(svo.getCstId())) {
			String ci = customerService.searchCi(svo);

			if(StringUtils.isNotBlank(ci)) {
				svo.setIpinCiNo(ci);
			}else{
				throw new RestException(HttpStatus.BAD_REQUEST, "본인인증이 필요한 서비스 입니다.");
			}
		}else{
			throw new RestException(HttpStatus.BAD_REQUEST, "로그인이 필요한 서비스 입니다.");
		}

		if(StringUtils.isNotBlank(SessionUtil.getCstId()) && StringUtils.isNotBlank(svo.getIpinCiNo())  ) {
			String webId   = SessionUtil.getCstWebId();

			if (webId.equals(SessionUtil.getCstId())) {
				svo.setWebMmrId(SessionUtil.getCstId());
			}else {
				svo.setWebMmrId(webId);
			}
			svo.setCstId(SessionUtil.getCstId());
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "로그인이 필요한 서비스 입니다.");
		}
		return customerService.mdyKtGrp3rdInfAg(svo);
	}

	/**
	 * KT 그룹 제3자 정보 동의 상세 정보 조회
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@RequestMapping(value = "/searchKtGrp3rdInfAg", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public CustomerKtGrp3rdInfAgRVO searchKtGrp3rdInfAg(@RequestBody CustomerSVO svo) throws RestException{

		CustomerKtGrp3rdInfAgRVO rvo = null;

		LOG.info(">>>>> ipinCiNo : {}", svo.getIpinCiNo());

		if(StringUtils.isNotBlank(svo.getIpinCiNo())) {
			rvo = customerService.searchKtGrp3rdInfAg(svo.getIpinCiNo());
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "고객 CI 정보가 없습니다");
		}
		return rvo;
	}

	/**
	 * 생년월일 변경
	 * */
	@ApiOperation(value = "생년월일 변경", notes = "생년월일 변경")
	@RequestMapping(value = "/updateBirthDay", method = RequestMethod.POST)
	@ApiResponses({@ApiResponse(code = 200, message = "처리결과")})
	@ResponseBody
	public RestResponse<?> updateBirthDay(@RequestBody CustomerChangeBirthDaySVO customerCBSVO
			,HttpServletRequest  request, HttpServletResponse response ) throws RestException{

		LOG.info(">>>>> custId : {}, birDate : {}", SessionUtil.getCstId(), customerCBSVO.getBirDate());

		if(StringUtils.isNotBlank(SessionUtil.getCstId())) {
			customerCBSVO.setCustId(SessionUtil.getCstId());
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "로그인이 필요한 서비스 입니다.");
		}

		if(StringUtils.isBlank(customerCBSVO.getBirDate())) {
			throw new RestException(HttpStatus.BAD_REQUEST, "생년월일 정보가 없습니다.");
		}

		return  customerService.updateBirthDay(customerCBSVO, request, response);
	}

	/**
	 * 로그인 서버 로그 저장
	 */
	@RequestMapping(value = "/loginLogInsert", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public RestResponse<?> loginLogInsert(@RequestBody  LoginLogRVO lgnLog) throws RestException{
		RestResponse<?> restResponse = new RestResponse<String>();
		try {
			/* 로그인 성공 정보 별도 로그로 저장 */
			loginLOG.info("{}", lgnLog);

			restResponse.setResultCode(HttpStatus.OK.toString());
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}
		return restResponse;
	}

	/*기존 사용자 아이디를 변경합니다.*/
	@RequestMapping(value = "/updateWebMmrId", method = RequestMethod.POST)
	@ResponseBody
	public RestResponse<?> updateWebMmrId(@RequestBody CustomerChangeWebMmrIdSVO customerWMISVO
			,HttpServletRequest  request, HttpServletResponse response ) throws RestException{
		CustomerFindCstIdSVO cfciSvo = new CustomerFindCstIdSVO();
		cfciSvo.setCstId(customerWMISVO.getCstId());
		CustomerRVO cstResult = customerService.findCustomer(cfciSvo);
		RestResponse<?> restResponse = new RestResponse<CustomerUseLmtRVO>();
		// 전화번호, webId 비교
		if (cstResult == null) {
			restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
			restResponse.setResultMessage("회원 정보가 존재하지 않습니다.");
			return restResponse;
		}
		return customerService.updateWebMmrId(customerWMISVO, request, response);
	}

	/*기존 사용자 Email을 변경합니다.*/
	@RequestMapping(value = "/updateEmail", method = RequestMethod.POST)
	@ResponseBody
	public RestResponse<?> updateEmail(@RequestBody CustomerAuthEmailSVO customerEmailSVO
			,HttpServletRequest  request, HttpServletResponse response ) throws RestException{
		CustomerFindCstIdSVO cfciSvo = new CustomerFindCstIdSVO();
		cfciSvo.setCstId(customerEmailSVO.getCustId());
		CustomerRVO cstResult = customerService.findCustomer(cfciSvo);
		RestResponse<?> restResponse = new RestResponse<CustomerUseLmtRVO>();
		// 전화번호, webId 비교
		if (cstResult == null) {
			restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
			restResponse.setResultMessage("회원 정보가 존재하지 않습니다.");
			return restResponse;
		}
		return customerService.updateEmail(customerEmailSVO, request, response);
	}

	/*회원가입 sms 메시지 전송*/
	@RequestMapping(value = "/sendJoinSms", method = RequestMethod.POST)
	@ResponseBody
	public RestResponse<?> sendJoinSms(@Valid @RequestBody CustomerJoinSVO svo) throws RestException{
		return customerService.sendJoinSms(svo);
	}

	/*SNS 회원가입*/
	@RequestMapping(value = "/joinByAlliance", method = RequestMethod.POST)
	@ResponseBody
	public boolean joinByAlliance(@Valid @RequestBody PayboocJoinSVO svo, HttpServletRequest req, HttpServletResponse res, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException, UnsupportedEncodingException{
		boolean bJoin       = false;
		CustomerJoinSVO customerJoinSVO = new CustomerJoinSVO();

		//customerSNSJoinSVO.setPhoneNo(SessionUtil.getCstPhone());
		LOG.info("joinByAlliance svo ===> "+ svo.toString());

		CustomerSnsLinkRVO  rvo = new CustomerSnsLinkRVO();
		try {
			if (staticUrlManager.getPayboocWithCode().equals(svo.getWithCode())) {
				AllianceBridgeDetailSVO detailInfo = new AllianceBridgeDetailSVO();
				if (StringUtil.isNotEmpty(svo.getUserInfo())) {
					detailInfo = objectMapper.readValue(svo.getUserInfo(), AllianceBridgeDetailSVO.class);
				}

				// 복호화 처리
				AllianceBridgeDetailSVO decryptInfo = new AllianceBridgeDetailSVO();
				decryptInfo.setWithUserNo(payboocAes256Cipher.decrypt(detailInfo.getWithUserNo()));
				decryptInfo.setPhoneNo(payboocAes256Cipher.decrypt(detailInfo.getPhoneNo()));
				decryptInfo.setTarget(payboocAes256Cipher.decrypt(detailInfo.getTarget()));
				decryptInfo.setBirthday(payboocAes256Cipher.decrypt(detailInfo.getBirthday()));
				decryptInfo.setName(payboocAes256Cipher.decrypt(detailInfo.getName()));
				decryptInfo.setGender(payboocAes256Cipher.decrypt(detailInfo.getGender()));

				LOG.info(">>>>>>>>페이북 복호화 decryptInfo:{}", decryptInfo);

				rvo.setSnsUsrId(decryptInfo.getWithUserNo());
				rvo.setDsyUsrNm(decryptInfo.getName());
				rvo.setBirthday(decryptInfo.getBirthday());
				rvo.setPhoneNo(decryptInfo.getPhoneNo());
				rvo.setSnsTpCd(SNS_TP_PAYBOOC);
			}
		} catch (Exception e) {
			LOG.error("alliance decrypt ERROR : {}", e.getMessage());
		}

		CustomerFindSVO customerFindSVO = new CustomerFindSVO();
		// 정보 확인
		boolean joinInfo = true;
		customerFindSVO.setSnsTpCd(rvo.getSnsTpCd());

		// 이름 체크
		if(StringUtil.isEmpty(rvo.getDsyUsrNm())) {
			joinInfo = false;
		} else {
			if(Pattern.matches("^[가-힣]*$", rvo.getDsyUsrNm())) {
				customerFindSVO.setCustNm(rvo.getDsyUsrNm());
			} else if(Pattern.matches("^[a-zA-Z]*$", rvo.getDsyUsrNm())) {
				if(rvo.getDsyUsrNm().length() > 20) {
					joinInfo = false;
				} else {
					customerFindSVO.setCustNm(rvo.getDsyUsrNm());
					customerFindSVO.setCustEngNm(rvo.getDsyUsrNm());
				}
			} else {
				joinInfo = false;
			}
		}
		// 전화번호 체크
		if(StringUtil.isEmpty(rvo.getPhoneNo())) {
			joinInfo = false;
		} else {
			// 정합성 체크
			if(rvo.getPhoneNo().length() < 10 && rvo.getPhoneNo().length() > 11) {
				joinInfo = false;
			}
			customerFindSVO.setPhoneNo(rvo.getPhoneNo());
		}
		// 생년월일 체크
		if(StringUtil.isEmpty(rvo.getBirthday())) {
			joinInfo = false;
		} else {
			String birthday = rvo.getBirthday().replaceAll("[^0-9]","");
			if(birthday.length() == 8) {
				try {
					SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
					sdf.setLenient(false);
					sdf.parse(birthday);
				} catch(Exception e) {
					joinInfo = false;
				}
				// 회원가입 파라미터가 유효한 경우 14세 체크
				if(joinInfo) {
					int birthYear = Integer.parseInt(rvo.getBirthday().substring(0,4));
					int birthMonth = Integer.parseInt(rvo.getBirthday().substring(4,6));
					int birthDay = Integer.parseInt(rvo.getBirthday().substring(6));
					if(DateUtil.getAge(birthYear, birthMonth, birthDay) < 14) joinInfo = false;
				}
				customerFindSVO.setBirDate(birthday);
			} else {
				joinInfo = false;
			}
		}

		customerFindSVO.setGnrTpCd("9");

		if(StringUtil.isNotEmpty(rvo.getSnsUsrId())) {
			customerFindSVO.setSnsUsrId(rvo.getSnsUsrId());
		}

		// 고객 정보로 가입이력 확인
		if(joinInfo) {
			List<CustomerFindRVO> result = customerService.findCustomerIdForWithdrawal(customerFindSVO);
			LOG.info("result size : {}", result.size());

			// 기존 가입 이력 없음.
			if (result == null || result.size() == 0) {
				CustomerSNSJoinSVO customerSNSJoinSVO = new CustomerSNSJoinSVO();

				BeanUtils.copyProperties(customerFindSVO, customerSNSJoinSVO);
				customerSNSJoinSVO.setSnsUsrId(rvo.getSnsUsrId());
				customerSNSJoinSVO.setCustJoinAgreementYn(CodeConstants.YN_Y);

				// 마지막 약관이 맞춤상품 추천
				customerSNSJoinSVO.setRmdPrdRcvYn("N");
				customerSNSJoinSVO.setServiceChannel(channel);
				customerSNSJoinSVO.setAppKind(DeviceUtil.getAppKind(req));
				customerSNSJoinSVO.setDeviceType(DeviceUtil.getDeviceDetail(req));

				String  strCstId    = customerService.joinSNSCustomer(customerSNSJoinSVO);
				CustomerSnsLinkRVO  snsRvo = new CustomerSnsLinkRVO();

				LOG.info(">>>>> joinByAlliance retrun cstId ({})" , strCstId);

				if (StringUtil.isNotEmpty(strCstId)) {
					snsRvo.setCstId(strCstId);
					snsRvo.setBzetCode(customerJoinSVO.getBzetCode()); // 제휴 코드 셋
					snsRvo.setSnsTpCd(customerSNSJoinSVO.getSnsTpCd());
					// 로그인 처리
					snsAuthService.createLoginInfo(res, snsRvo);

					BeanUtils.copyProperties(customerSNSJoinSVO, customerJoinSVO);
					customerJoinSVO.setCustId(strCstId);
					bJoin   = true;
				}

				if (bJoin){
					try {
						// 알림 톡 전송
						customerService.sendSnsJoinSms(customerJoinSVO);
					} catch (Exception e) {
						LOG.error("SEND SMS ERROR : {}", e.getMessage());
					}
				}
			} else {
				throw new RestUnwatchedException(HttpStatus.GONE, "회원 탈퇴 후 30일 이후 가입하실 수 있습니다.");
			}
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "회원가입에 필요한 파라미터가 누락되었습니다.");
		}

		return bJoin;
	}

	/*회원 탈퇴*/
	@RequestMapping(value = "/withdrawalSaveByAlliance", method=RequestMethod.POST)
	@ResponseBody
	public Boolean withdrawalSaveByAlliance(@Valid @RequestBody CustomerDeleteSVO customerDeleteSVO) throws RestException{
		// KSHOPSR-4670 보안성검토 파라미터 위변조 취약점 대응
		customerDeleteSVO.setCustId(SessionUtil.getCstId());

		return customerService.withdrawalSaveByAlliance(customerDeleteSVO);
	}

	/* 추가인증 후 로그인정보 반환 */
	@RequestMapping(value = "/reIntegrationLoginCheck", method=RequestMethod.GET)
	public RestResponse<CustomerIntegrationCheckRVO> integrationCheck() throws IOException {
		RestResponse<CustomerIntegrationCheckRVO> res;
		if(isEmpty(SessionUtil.getLoginCheckInfo())) {
			throw new RestException("저장 된 로그인 확인 정보가 없습니다.");
		}
        
        LOG.info("reIntegrationLoginCheck START getAllSessionData : {}", SessionUtil.getAllSessionDataString());
        //KSHOPSR-19147 - smsAuth OTP 값이 존재하고 인증이 안됐을 경우 에러가 나도록 추가
        if(StringUtil.isEmpty(SessionUtil.getOtpVfyCmplYn()) || !"Y".equals(SessionUtil.getOtpVfyCmplYn())){
            throw new RestException("OTP 인증 완료 오류가 발생하였습니다. ");
        }

		try {
			res = objectMapper.readValue(SessionUtil.getLoginCheckInfo(), RestResponse.class);
		} catch (Exception e) {
			LOG.error("로그인 확인 정보 직렬화 중 오류가 발생했습니다 ::: {}", e.getMessage());
			throw new RestException("로그인 확인 정보 직렬화 중 오류가 발생했습니다.");
		}
		return res;
	}

	/* 로그인 시 통합여부 체크 */
	@RequestMapping(value = "/integrationLoginCheck", method=RequestMethod.POST)
	@ResponseBody
	public RestResponse<CustomerIntegrationCheckRVO> integrationCheck(@Valid @RequestBody CustomerIntegrationCheckSVO svo, BindingResult bindingResult, HttpServletRequest request, HttpServletResponse response) throws RestException{
		Enumeration<String> headerNames = request.getHeaderNames();
		RestResponse<CustomerIntegrationCheckRVO> res = new RestResponse<>();
		checkValidation(bindingResult);
		
		LOG.info("integrationCheck START");

		if(svo.getReqCaptcha() != null && svo.getReqCaptcha().equals("Y") && !isEmpty(request.getSession().getAttribute("captcha"))) {
			// 캡차 여부가 Y일 경우 캡차확인
			if (!svo.getCaptchaAnswer().equals(request.getSession().getAttribute("captcha"))) {
				// 실패로그 기록
				customerService.writeLoginLog(svo.getWebMmrId(), svo.getAutoLogin(), "N");
				// 보안 문자가 일치하지 않음.
				throw new RestException(HttpStatus.UNAUTHORIZED, "14", "인증에 실패했습니다.");
			} else {
				res = customerService.integrationLoginCheck(svo);

				if(res != null) {
					if(res.getResultCode().equals(HttpStatus.OK.toString())) {
						CustomerIntegrationCheckRVO rvo = objectMapper.convertValue(res.getData(), CustomerIntegrationCheckRVO.class);

						if(rvo != null) {
							// 회원 유형 중 하나라도 존재하며, 인증에 통과 한 경우
							if(!rvo.getIntegrationCheckTpCd().equals("03") && rvo.getUserWrongCnt() == 0) {
								// 캡차 비교여부 삭제
								request.getSession().removeAttribute("captcha");
							}
						}
					} else {
						CustomerIntegrationCheckRVO rvo = Optional.ofNullable(objectMapper.convertValue(res.getData(), CustomerIntegrationCheckRVO.class)).orElse(new CustomerIntegrationCheckRVO());
						rvo.setCaptchaYn("Y");
						res.setData(rvo);
					}
				}
			}
			// 캡차 확인할 필요가 없는 경우
		} else {
			res = customerService.integrationLoginCheck(svo);
		}

		// 조회 결과가 NULL이 아닌 경우
		if(res != null) {
			// 요청이 정상적으로 처리 된 경우
			CustomerIntegrationCheckRVO rvo = Optional.ofNullable(objectMapper.convertValue(res.getData(), CustomerIntegrationCheckRVO.class)).orElse(new CustomerIntegrationCheckRVO());
			if(res.getResultCode().equals(HttpStatus.OK.toString())) {
				customerService.writeLoginLog(svo.getWebMmrId(), svo.getAutoLogin(), "Y");
				// 기쇼 인증이 통과되었을 경우, CI Session 저장
				if(rvo.getGiftishowMemberAuthPassYn().equals(YN_Y) && !isEmpty(rvo.getCi())) {
					SessionUtil.setGftCi(rvo.getCi());
				}
			} else {
				// Akakami에 실패정보가 전달되야 하기에, ResultCode로 에러를 반환하는 대신 HttpStatus 에러를 반환한다.
				if(res.getResultCode().equals("13") || res.getResultCode().equals("11")) {
					// 실패로그 기록
					customerService.writeLoginLog(svo.getWebMmrId(), svo.getAutoLogin(), "N");
					throw new RestException(HttpStatus.UNAUTHORIZED, res.getResultCode(), res.getResultMessage());
				}
				if(res.getResultCode().equals("12")) {
					// 실패로그 기록
					customerService.writeLoginLog(svo.getWebMmrId(), svo.getAutoLogin(), "N");
					throw new RestException(HttpStatus.UNAUTHORIZED, res.getResultCode(), rvo.getWtwDate());
				}
				// 기쇼 인증이 통과되었을 경우, CI Session 저장
				if(rvo.getUserWrongCnt() <= 10) {
					// 실패로그 기록
					customerService.writeLoginLog(svo.getWebMmrId(), svo.getAutoLogin(), "N");
					throw new RestException(HttpStatus.UNAUTHORIZED, rvo.getUserWrongCnt() + "", "인증에 실패했습니다.");
				}
			}

			// 캡차여부가 없는데, 오류횟수가 5보다 높은 경우
			if(isEmpty(svo.getCaptchaAnswer()) && request.getSession().getAttribute("captcha") != null && rvo.getUserWrongCnt() > 5) {
				customerService.writeLoginLog(svo.getWebMmrId(), svo.getAutoLogin(), "N");
				throw new RestException(HttpStatus.UNAUTHORIZED, "정상적이지 않은 로그인 시도입니다.");
			}

            // 중복 케이스 아카마이 검증 생략
            if(YN_Y.equals(rvo.getGiftishowMemberAuthPassYn()) && YN_Y.equals(rvo.getAlphaMemberAuthPassYn())) {
                return res;
            }

			// Akamai APR 검증
			try {
				// APP 환경에서 로그인 한 경우 UUID 값 검증을 먼저 수행 후 추가 인증이 필요한 경우 Akamai APR 검증
				if ("APP".equals(DeviceUtil.isAPP(request))) {
					String uuid = getUUID(request);
					
					LOG.info("integrationCheck [APP-UUID 체크 전] :: svo.getWebMmrId : {}", svo.getWebMmrId());
					//KSHOPSR-19147 -로그인 전 회원정보 체크용 세션 추가
	            	SessionUtil.setInputWebCstId(svo.getWebMmrId());
	            	
					if (!isEmpty(uuid)) {
						LOG.info("integrationCheck [APP로그인UUID검증-WEB회원]");
						AppUUIDAuthSVO appUUIDAuthSVO = new AppUUIDAuthSVO();

						appUUIDAuthSVO.setWebMmrId(svo.getWebMmrId());
                        appUUIDAuthSVO.setCstId(rvo.getCstId());
						appUUIDAuthSVO.setAuthType(WEB);
						appUUIDAuthSVO.setCstUuidVal(uuid);
						OrderUtil.setLoginInfo(appUUIDAuthSVO);

						//LOG.info("[APP 로그인 검증 값] :: 로그인 계정 : {} , 로그인 유형 : {} , UUID 값 : {}", appUUIDAuthSVO.getSnsUserId(), appUUIDAuthSVO.getAuthType(), appUUIDAuthSVO.getCstUuidVal());

						boolean akamaiCheckRequired = false;

						try {
							if (customerService.checkRequireAuthByAppUUID(appUUIDAuthSVO)) {
								LOG.info("integrationCheck [APP로그인검증결과-UUID일치]");
							} else {
								LOG.info("integrationCheck [APP로그인검증결과-UUID불일치, 추가인증진행]");
								akamaiCheckRequired = true;
							}
							if(akamaiCheckRequired) {
								
				            	//KSHOPSR-19147 -로그인 전 앱 UUID, AUTHTYPE 값 세팅
				            	SessionUtil.setInputAppUuid(uuid);
				            	SessionUtil.setInputAuthType(WEB); //DB에 추가 전 체크로직용
				            	LOG.info("integrationCheck [APP로그인 검증] :: session inputAppUuid : {} ", SessionUtil.getInputAppUuid());
				            	
								SessionUtil.setLoginCheckInfo(objectMapper.writeValueAsString(res));
								SessionUtil.setCstWebId(svo.getWebMmrId());
                                SessionUtil.setWebCstid(rvo.getCstId());
								SessionUtil.setCstPhone(rvo.getAddCrtfPhoneNo());
								
								//점유인증 화면에서 보여줘야 하는 핸드폰 번호 쿠키로 적재
								CommonUtil.setCookie(response, "phoneNum", StringUtil.getMaskingCPNum(SessionUtil.getCstPhone()), -1);
								
								response.sendRedirect(getStaticUrl(request) + "/loginCertified");
								LOG.info("integrationCheck [APP로그인 검증 END] sendRedirect 세팅 후 END");
							}
						} catch (Exception e) {
							LOG.error("integrationCheck APP UUID 검증 중 오류가 발생했습니다. ::: {}", e.getMessage());
						}
					}
				} else {
					/******
	            	* KSHOPSR-19147 - 기존 소스 부분 주석 처리. 웹인경우 무조건 아카마이 인증을 타도록 함
					if(!isEmpty(request.getHeader("akamai-user-risk"))) {
						String akamai = request.getHeader("akamai-user-risk");

						Pattern statusPattern = Pattern.compile("status=(\\d+)");
						Matcher statusMatcher = statusPattern.matcher(akamai);

						Pattern scorePattern = Pattern.compile("score=(\\d+)");
						Matcher scoreMatcher = scorePattern.matcher(akamai);

						if (scoreMatcher.find() && statusMatcher.find()) {
							int score = Integer.parseInt(scoreMatcher.group(1));
							int status = Integer.parseInt(statusMatcher.group(1));
							boolean akamaiCheckRequired = false;
							switch(status) {
								case 0: if(score > 20) akamaiCheckRequired = true; break;	// 아카마이 로그인 이력 기반 검증
								case 2: if(score > 20) akamaiCheckRequired = true; break;	// 아카마이 로그인 이력이 없어 디바이스/네트워크/위치 정보 기반 검증
								case 3: if(score > 20) akamaiCheckRequired = true; break;	// 로그인 이력 + 세션 정보 조합 기반 검증 (로그인 이력 불 충분)
								case 4: if(score > 20) akamaiCheckRequired = true; break;	// 아카마이 로그인 이력 사용 불가로 디바이스/네트워크/위치 정보 기반 검증
							}
							if(akamaiCheckRequired) {
								SessionUtil.setLoginCheckInfo(objectMapper.writeValueAsString(res));
								SessionUtil.setCstWebId(svo.getWebMmrId());
								SessionUtil.setCstPhone(rvo.getAddCrtfPhoneNo());
								response.sendRedirect(getStaticUrl(request) + "/customer/addCrtf");
							}
						}
					}
					***/
					LOG.info("integrationCheck [WEB로그인 검증 01] :: svo.getWebMmrId : {}, svo.getUuid() :{} ", svo.getWebMmrId(), svo.getUuid());
	            	//KSHOPSR-19147 -로그인 전 회원정보 체크용 세션 추가
	            	SessionUtil.setInputWebCstId(svo.getUuid());
	            	LOG.info("integrationCheck [WEB로그인 검증 02] :: session inputWebCstId : {} ", SessionUtil.getInputWebCstId());
	            	
	            	//기존 데이터 세팅 부분
	            	SessionUtil.setLoginCheckInfo(objectMapper.writeValueAsString(res));
					SessionUtil.setCstWebId(svo.getWebMmrId());
					SessionUtil.setCstPhone(rvo.getAddCrtfPhoneNo());
					
					//점유인증 화면에서 보여줘야 하는 핸드폰 번호 쿠키로 적재
					CommonUtil.setCookie(response, "phoneNum", StringUtil.getMaskingCPNum(SessionUtil.getCstPhone()), -1);
					
					response.sendRedirect(getStaticUrl(request) + "/loginCertified");
					LOG.info("integrationCheck [WEB로그인 검증 END] sendRedirect 세팅 후 END");
				}
			} catch (Exception e) {
				LOG.error("Akamai APR 검증 중 오류가 발생했습니다. ::: {}", e.getMessage());
			}
		}

        //KSHOPSR-19147 - 로그인 처리 후, OTP 인증 완료 여부값을 초기화함
        SessionUtil.setOtpVfyCmplYn(null);
        LOG.info("integrationCheck getAllSessionData : {}", SessionUtil.getAllSessionDataString());

		return res;
	}

	/* 본인인증 시 로그인 정보로 통합여부 체크 (로그인 결과 알파 혹은 기쇼/알파 모두 인증 성공일 경우)*/
	@RequestMapping(value = "/integrationLoginMergeCheck", method=RequestMethod.POST)
	@ResponseBody
	public RestResponse<CustomerIntegrationCheckRVO> integrationLoginMergeCheck(@RequestBody @Valid CustomerIntegrationLoginCheckSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);
		return customerService.integrationLoginMergeCheck(svo);
	}

	/* 본인인증 시 통합여부 체크 */
	@RequestMapping(value = "/integrationMergeCheck", method=RequestMethod.POST)
	@ResponseBody
	public RestResponse<CustomerIntegrationCheckRVO> integrationMergeCheck(@RequestBody @Valid CustomerFindSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);
		return customerService.integrationMergeCheck(svo);
	}

	/**
	 * 회원 통합 대상 조회
	 * @return
	 * @throws RestException
	 */
	@RequestMapping(value = "/integrationAvailableList", method = RequestMethod.POST)
	@ResponseBody
	public RestResponse<CustomerIntegrationInfoRVO> getIntegrationAvailableList(@RequestBody @Valid CustomerFindSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);
		return customerService.makeIntegratedInfoList(svo);
	}

	/**
	 * 회원 통합
	 * @return
	 * @throws RestException
	 */
	@RequestMapping(value = "/memberIntegration", method = RequestMethod.POST)
	@ResponseBody
	public RestResponse<String> memberIntegration(@RequestBody @Valid MemberIntegrationSVO svo, HttpServletRequest req, BindingResult bindingResult, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException{
		checkValidation(bindingResult);
		svo.setServiceChannel(channel);
		svo.setAppKind(DeviceUtil.getAppKind(req));
		svo.setDeviceType(DeviceUtil.getDeviceDetail(req));
		return customerService.memberIntegration(svo);
	}

	/* 통합회원 재인증 */
	@RequestMapping(value = "/reAuth", method=RequestMethod.POST)
	@ResponseBody
	public RestResponse<Boolean> reAuth(@RequestBody @Valid CustomerFindSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);
		return customerService.reAuth(svo);
	}

	/**
	 * 성인인증 여부 체크
	 * @return
	 * @throws RestException
	 */
	@RequestMapping(value = "/adultAuthCheck", method = RequestMethod.GET)
	@ResponseBody
	public RestResponse<Boolean> adultAuthCheck() throws RestException{
		return customerService.adultAuthCheck();
	}

	/**
	 * 기프티쇼 패스워드 재설정
	 * @param svo
	 * @param bindingResult
	 * @return
	 * @throws RestException
	 */
	@RequestMapping(value = "/giftishow/pwdChange", method = RequestMethod.POST)
	@ResponseBody
	public RestResponse<Boolean> pwdChange(@Valid @RequestBody GiftiShowUserPasswordResetSVO svo, BindingResult bindingResult) throws RestException {
		checkValidation(bindingResult);
		return customerService.pwdChange(svo);
	}

	/* 로그인 시, 4대정보가 없는 SNS회원, 4대정보 업데이트 */
	@RequestMapping(value = "/updatePersonalInfo", method=RequestMethod.GET)
	@ResponseBody
	public RestResponse<Void> updatePersonalInfo() throws RestException{
		RestResponse<Void> res = new RestResponse<>();
		res.setResultCode(HttpStatus.OK.toString());
		res.setResultMessage("정상적으로 처리되었습니다.");

		if(SessionUtil.getSnsLoginId() != null && SessionUtil.getSnsCstId() != null) {
			if(SessionUtil.getCstNm() != null &&
					SessionUtil.getGnrTpCd() != null &&
					SessionUtil.getCstPhone() != null &&
					SessionUtil.getBirthdate() != null) {
				CustomerSVO svo = new CustomerSVO();
				svo.setCstId(SessionUtil.getSnsCstId());
				svo.setCustNm(SessionUtil.getCstNm());
				svo.setGender(SessionUtil.getGnrTpCd());
				svo.setBirthDay(SessionUtil.getBirthdate());
				svo.setPhoneNo(SessionUtil.getCstPhone());

				if(!customerService.updatePersonalInfo(svo)) {
					throw new RestException("회원정보 수정 중 오류가 발생했습니다.");
				}
			} else {
				throw new RestException("회원정보가 누락 되었습니다.");
			}
		} else{
			throw new RestException("회원ID가 유효하지 않습니다.");
		}

		return res;
	}

	/* 아이디 찾기 후, 선택한 ID 세션에 저장 */
	@RequestMapping(value = "/saveFindIdInfo", method=RequestMethod.POST)
	@ResponseBody
	public RestResponse<Void> saveFindIdInfo(@RequestBody CustomerFindIdSVO svo) throws RestException {
		RestResponse<Void> res = new RestResponse<>();
		res.setResultCode(HttpStatus.OK.toString());
		res.setResultMessage("정상적으로 처리되었습니다.");

		if(svo != null) {
			SessionUtil.setCstWebId(svo.getCstWebId());
			SessionUtil.setGuestCstId(svo.getCstId());
		} else{
			throw new RestException("회원ID가 유효하지 않습니다.");
		}

		return res;
	}

	@ApiOperation(value = "전시공통정보관리 조회 ", notes = "전시공통정보관리에서 전시정보를 조회한다.", response = Boolean.class)
	@RequestMapping(value = "/getDspCommInfoDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "전시공통정보관리 조회" , response = Boolean.class)
	})
	@ResponseBody
	public RestResponse<?> getDspCommInfoDetail(@RequestBody DspCommCodeVO svo) throws RestException{
		if(isEmpty(svo.getClsCdId())) throw new RestException("분류코드 ID 는 필수 값입니다.");
		if(isEmpty(svo.getCdGrpId())) throw new RestException("코드그룹 ID 는 필수 값입니다.");
		if(isEmpty(svo.getCdVal())) throw new RestException("정보 ID 는 필수 값입니다.");

		return customerService.getCommInfoDetail(svo.getClsCdId(),svo.getCdGrpId(),svo.getCdVal());
	}

	@ApiOperation(value = "전시공통정보관리 HTML 조회  ", notes = "전시공통정보관리에서 HTML 전시정보를 조회한다.", response = Boolean.class)
	@RequestMapping(value = "/getDspCommInfoDetailhtml", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "전시공통정보관리 HTML 조회" , response = Boolean.class)
	})
	@ResponseBody
	public RestResponse<?> getDspCommInfoDetailhtml(@RequestBody DspCommCodeVO svo) throws RestException{
		RestResponse<CommInfoRVO> res = new RestResponse<>();
		if(isEmpty(svo.getClsCdId())) throw new RestException("분류코드 ID 는 필수 값입니다.");
		if(isEmpty(svo.getCdGrpId())) throw new RestException("코드그룹 ID 는 필수 값입니다.");
		if(isEmpty(svo.getCdVal())) throw new RestException("정보 ID 는 필수 값입니다.");
		CommInfoRVO result = customerService.getCommInfoWithHtml(svo.getClsCdId(),svo.getCdGrpId(),svo.getCdVal());

		res.setResultCode(HttpStatus.OK.toString());
		res.setResultMessage("SUCCES");
		res.setData(result);
		return res;
	}

	@ApiOperation(value = "최근 3개월 주문실적 조회 ", notes = "최근 3개월 주문실적 내역을 조회한다.", response = Boolean.class)
	@RequestMapping(value = "/orders/recent-performance", method = RequestMethod.GET, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "최근 3개월 주문실적 조회" , response = Boolean.class)
	})
	@ResponseBody
	public RestResponse<CustomerOrdRcntRcrdRVO> getRecentOrderPerformance() throws RestException {
		if(isEmpty(SessionUtil.getCstId())) throw new RestException("회원ID는 필수 값입니다.");

		return customerService.getRecentOrderPerformance(SessionUtil.getCstId());
	}

	@ApiOperation(value = "패스워드 암호화", notes = "평문 패스워드를 암호화한다.", response = String.class)
	@RequestMapping(value = "/getEncryptedPassword", method = RequestMethod.GET, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "암호화 된 패스워드 조회" , response = String.class)
	})
	@ResponseBody
	public RestResponse<String> getEncryptedPassword(@RequestParam String password) throws RestException {
		RestResponse<String> res = new RestResponse<>();
		if(isEmpty(password)) throw new RestException("패스워드는 필수 값입니다.");

		res.setResultCode(HttpStatus.OK.toString());
		res.setResultMessage("암호화에 성공했습니다.");
		res.setData(aes256Cipher.encrypt(password));

		return res;
	}

	@ApiOperation(value = "기프티쇼 이용약관 동의 대상 조회", notes = "기프티쇼 이용약관 동의 대상을 조회한다.", response = Boolean.class)
	@RequestMapping(value = "/giftiShowTermsTarget", method = RequestMethod.GET, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
			@ApiResponse(code = 200, message = "기프티쇼 이용약관 동의 대상 조회" , response = Boolean.class)
	})
	@ResponseBody
	public RestResponse<HashMap<String, Object>> giftiShowTermsTarget() throws RestException {
		LOG.info(">>>>> join retrun SessionUtil.getDlgCstId() ({})" , SessionUtil.getDlgCstId());
		LOG.info(">>>>> join retrun SessionUtil.getCstId() ({})" , SessionUtil.getCstId());
		if(isEmpty(SessionUtil.getCstId())) throw new RestException("회원ID는 필수 값입니다.");

		HashMap<String, Object> result = new HashMap<String, Object>();

		try {
			// 기프티쇼 이용 약관 (필수)
			result.put("gsUseTerms",customerService.getClauseListByTerms("301", "99"));
			result.put("dlgCstId",customerService.giftiShowTermsTarget(SessionUtil.getCstId()).getData());
		} catch (Exception e) {
			return new RestResponse<HashMap<String, Object>>(result,"FAIL","기프티쇼 이용약관 동의 대상 조회 중 오류가 발생했습니다.");
		}
		return new RestResponse<HashMap<String, Object>>(result,"SUCCESS","SUCCESS");
	}

	@ApiOperation(value = "기프티쇼 이용약관 동의", notes = "기프티쇼 이용약관 동의를 저장한다.", response = Boolean.class)
	@RequestMapping(value = "/giftiShowTermsAgree", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "기프티쇼 이용약관 동의") })
	@ResponseBody
	public RestResponse<String> giftiShowTermsAgree(HttpServletRequest  request, HttpServletResponse response ) throws RestException {
		if(isEmpty(SessionUtil.getCstId())) throw new RestException("회원ID는 필수 값입니다.");

		return customerService.giftiShowTermsAgree(SessionUtil.getCstId());
	}

	@ApiOperation(value = "주문거절 고객 체크", notes = "주문거절 고객 체크", response = Boolean.class)
	@RequestMapping(value = "/orderLimitCustomerChk", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "주문거절 고객 체크") })
	@ResponseBody
	public RestResponse<Boolean> orderLimitCustomerChk() throws RestException {
		if(isEmpty(SessionUtil.getCstId())) throw new RestException("회원ID는 필수 값입니다.");

		CustomerSVO svo = new CustomerSVO();
		svo.setCstId(SessionUtil.getCstId());

		RestResponse<Boolean> res = new RestResponse<>();
		res.setResultCode(HttpStatus.OK.toString());
		res.setResultMessage("정상적으로 조회되었습니다.");
		res.setData(customerService.orderLimitCustomerChk(svo));

		return res;
	}

	/**
	 * RequestHeader에서 UserAgent 내 UUID 값을 추출합니다.
	 * @param request
	 * @return
	 */
	public String getUUID(HttpServletRequest request)  {
		String userAgent = request.getHeader("user-agent");
		String uuid = null;

		if (userAgent != null) {
			for (String part : userAgent.split(";")) {
				part = part.trim();
				if (part.startsWith("uuid=")) {
					uuid = part.substring("uuid=".length());
					break;
				}
			}
		}
		return uuid;
	}

	public String getStaticUrl(HttpServletRequest req) {
		String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));
		String device = DeviceUtil.getDeviceTypeByOrigin(req);	// 오리진으로 디바이스 환경 판단

		if (activeProfile.contentEquals("local")) {
			return "http://" +req.getServerName() + ":3000/custord";
		} else {
			if(device.equals("EC")) {
				return webDomain + "/custord";
			} else {
				return mobileDomain + "/custord";
			}
		}
	}
}

