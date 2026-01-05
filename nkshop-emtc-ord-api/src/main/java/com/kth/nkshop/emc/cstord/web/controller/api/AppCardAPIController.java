package com.kth.nkshop.emc.cstord.web.controller.api;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.kth.nkshop.emc.common.controller.DefaultWebAPIController;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.service.SnsAuthService;
import com.kth.nkshop.emtc.domain.appCard.AppCardBaseSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardCustomerRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginAppSVO;

@RestController("OrdAppCardAPIController")
@RequestMapping(value = "/web/api/appCrd")
@Api(value = "/web/api/appCrd", description = "앱카드 인증정보 API")
public class AppCardAPIController extends DefaultWebAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(AppCardAPIController.class);

    private static final String SNS_TP_APP_CARD = "05";
    
	@Autowired
    private SnsAuthService snsAuthService;

    @ApiOperation(value = "앱카드 인증정보 확인", notes = "앱카드 인증정보를 확인합니다")
	@RequestMapping(value = "/appCrdLinkChk")
    @ApiResponses({
            @ApiResponse(code = 200, message = "인증정보 확인 결과")
    })
	@ResponseBody
    public RestResponse<?> appCrdLinkChk(HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, String> reqMap) throws ViewException, IOException {

		String transNo = reqMap.get("transNo");
		String token = reqMap.get("token");
		String fitCollYn = reqMap.get("fitCollYn");
		String cardCode = reqMap.get("cardCode");
		String redirectUrl = reqMap.get("redirectUrl");
		String lnkTpCd = reqMap.get("lnkTpCd");		
		
		// redirectUrl
		if(StringUtil.isNotEmpty(redirectUrl)) {
			redirectUrl = redirectUrl + "&fitCollYn=" + fitCollYn + "&cardCode=" + cardCode;
		}

        LOG.info(">>>>> appCrdLinkChk transNo ({}) token ({}) fitCollYn ({}) cardCode ({}) redirectUrl ({}) lnkTpCd ({})", transNo, token, fitCollYn, cardCode, redirectUrl, lnkTpCd);
        
        AppCardBaseSVO acSvo = new AppCardBaseSVO();
        acSvo.setToken(token);
        acSvo.setTransNo(transNo);
        
        // 앱카드 인증 결과 조회
        AppCardCustomerRVO acRvo = snsAuthService.reqAuthData(acSvo);
        acRvo.setToken(token);
        acRvo.setTransNo(transNo);
        acRvo.setLnkTpCd(lnkTpCd);
        
        // 앱카드 인증 결과 조회 성공
        if(StringUtil.isNotEmpty(acRvo) && StringUtil.isNotEmpty(acRvo.getDi())){
        	LOG.info(">>>>> appCrdLinkChk ReqAuthData ({})", acRvo.toString());
        	boolean isLogin = checkLogin();
        	
        	SocialLoginAppSVO svo = new SocialLoginAppSVO();
        	svo.setCi(acRvo.getCi());
        	svo.setDi(acRvo.getDi());
        	svo.setSnsUsrId(acRvo.getDi());
            svo.setBirthDay(acRvo.getBirthDate());
            if(acRvo.getGender().equalsIgnoreCase("M")) {
            	svo.setGender("1");
            } else {
            	svo.setGender("2");
            } 
            svo.setNation(acRvo.getNation());
            svo.setDsyUsrNm(acRvo.getName());
            svo.setPhoneNo(acRvo.getPhoneNo());
        	svo.setEmail(acRvo.getEmail());
            svo.setTransNo(transNo);
            svo.setToken(token);
            svo.setSnsTpCd(SNS_TP_APP_CARD);
            svo.setLnkTpCd(lnkTpCd);
            // 휴면계정 확인
            svo.setPrinfoSprnStorYn("Y");
        	
            try {
            	String alertMsg = "";
            	
	            // 앱카드 회원 여부 확인 (SnsUsrId)
	            CustomerSnsLinkRVO appCrdSnsIdRvo = snsAuthService.getCustomerSnsLink(svo);
	            
	            // 앱카드 회원
	            if(StringUtil.isNotEmpty(appCrdSnsIdRvo.getCstId())) {
	            	// 휴면계정
	            	if(appCrdSnsIdRvo.getPrinfoSprnStorYn().equalsIgnoreCase("Y")) {
	            		LOG.info(">>>>> appCrdLinkChk 휴면계정 : di ({}), DB cstId ({})", svo.getDi(), appCrdSnsIdRvo.getCstId());
            			alertMsg = "회원님의 계정은 휴면 상태로 전환되었습니다.\n계정 복원 후 이용해주세요.";
	            		return new RestResponse<>("prInfoSprnStor", alertMsg);
	            		
	            	// 비휴면계정
	            	} else {
	            		// 로그인 
		            	if(isLogin) {
		            		// 세션 CSTID 공백
		            		if(StringUtil.isEmpty(SessionUtil.getCstId())) {
	            				LOG.info(">>>>> appCrdLinkChk 로그인 앱카드 연동 회원 CSTID 불일치 : di ({}), Session cstId (isEmpty), DB cstId ({})", svo.getDi(), appCrdSnsIdRvo.getCstId());
		            			alertMsg = "로그인 정보와 앱카드 인증 정보가 일치하지 않습니다.";
			            		return new RestResponse<>("Err", alertMsg);
			            		
		            		// 세션 CSTID와 DB CSTID 불일치
		            		} else if(StringUtil.isNotEmpty(SessionUtil.getCstId()) && !SessionUtil.getCstId().equals(appCrdSnsIdRvo.getCstId())) {
	            				LOG.info(">>>>> appCrdLinkChk 로그인 앱카드 연동 회원 CSTID 불일치 : di ({}), Session cstId ({}), DB cstId ({})", 
		            						svo.getDi(), SessionUtil.getCstId(), appCrdSnsIdRvo.getCstId());
		            			alertMsg = "로그인 정보와 앱카드 인증 정보가 일치하지 않습니다.";
			            		return new RestResponse<>("Err", alertMsg);
			            		
	            			// 세션 CSTID와 DB CSTID 일치
		            		} else {
		            			LOG.info(">>>>> appCrdLinkChk 로그인 앱카드 연동 회원 CSTID 일치 : di ({}), cstId ({})", svo.getDi(), appCrdSnsIdRvo.getCstId());
			            		if(( (StringUtil.isEmpty(SessionUtil.getSnsLoginYn()) || StringUtil.isEmpty(SessionUtil.getSnsTpcd()))	
			            					|| ( (StringUtil.isNotEmpty(SessionUtil.getSnsLoginYn()) && StringUtil.isNotEmpty(SessionUtil.getSnsTpcd())) 
			            						&& SessionUtil.getSnsLoginYn().equalsIgnoreCase("Y") && !SessionUtil.getSnsTpcd().equalsIgnoreCase(SNS_TP_APP_CARD)))	
			            				&& ( StringUtil.isEmpty(SessionUtil.getAppCrdLinkYn()) 
			            					||  (StringUtil.isNotEmpty(SessionUtil.getAppCrdLinkYn()) && !SessionUtil.getAppCrdLinkYn().equalsIgnoreCase("Y"))) ) {
			            			LOG.info(">>>>> appCrdLinkChk 앱카드로 로그인 되지 않은 경우 : Session snsLoginYn ({}), Session snsTpCd ({}), Session appCrdLinkYn ({})", 
			            					SessionUtil.getSnsLoginYn(), SessionUtil.getSnsTpcd(), SessionUtil.getAppCrdLinkYn());
			            			// 앱카드 연동 세션 생성
			            			SessionUtil.setAppCrdLinkYn("Y");
			            		}
			            		return new RestResponse<>(HttpStatus.OK, "orderSheet");
		            		}            			
		            		
		                // 비로그인 : 앱카드 로그인 처리
		            	} else {
		            		LOG.info(">>>>> appCrdLinkChk 비로그인 앱카드 회원 > 앱카드 로그인 처리 : di ({}), cstId ({})", svo.getDi(), appCrdSnsIdRvo.getCstId());	            		
		                    appCrdSnsIdRvo.setTransNo(transNo);
		                    appCrdSnsIdRvo.setToken(token);
		                    appCrdSnsIdRvo.setLnkTpCd(lnkTpCd);
		                    appCrdSnsIdRvo.setFitCollYn("Y");

		            		RestResponse<CustomerSnsLinkRVO> restResponse = new RestResponse<CustomerSnsLinkRVO>();
		            		restResponse.setData(appCrdSnsIdRvo);
		                    restResponse.setResult(HttpStatus.OK, "appCrdLogin");
		            		
		                    return restResponse;
		            	}
	            	}	            	
	            
	            // 앱카드 비회원
	            } else {
	            	// 앱카드 고객식별자로 회원 조회
	            	List<CustomerSnsLinkRVO> appCrdCstRvos = snsAuthService.findCustomerByAppCrd(svo);

	            	// 비회원
	            	if(appCrdCstRvos.size() == 0) {
	            		// 로그인 : alert 노출
		            	if(isLogin) {
		            		LOG.info(">>>>> appCrdLinkChk 로그인 비회원 >  error : di ({}), Session cstId ({})", svo.getDi(), SessionUtil.getCstId());
		            		alertMsg = "로그인 정보와 앱카드 인증 정보가 일치하지 않습니다.";
		            		return new RestResponse<>("Err", alertMsg);
		            	
	            		// 비로그인 : 앱카드 회원가입 이동
		            	} else {
		            		LOG.info(">>>>> appCrdLinkChk 비로그인 비회원 > 앱카드 회원가입 이동 : di ({})", svo.getDi());
		            		CustomerSnsLinkRVO snsRvo = new CustomerSnsLinkRVO();
		            		snsRvo.setCi(acRvo.getCi());
		            		snsRvo.setDi(acRvo.getDi());
		            		snsRvo.setSnsUsrId(acRvo.getDi());
		            		snsRvo.setBirthday(acRvo.getBirthDate());
		            		
		            		snsRvo.setGender(acRvo.getGender());
		            		snsRvo.setNation(acRvo.getNation());
		            		snsRvo.setDsyUsrNm(acRvo.getName());
		            		snsRvo.setPhoneNo(acRvo.getPhoneNo());
		            		snsRvo.setEmail(acRvo.getEmail());
		            		snsRvo.setTransNo(transNo);
		            		snsRvo.setToken(token);
		            		snsRvo.setSnsTpCd(SNS_TP_APP_CARD);
		            		snsRvo.setLnkTpCd(lnkTpCd);
		            		snsRvo.setFitCollYn(fitCollYn);

		            		RestResponse<CustomerSnsLinkRVO> restResponse = new RestResponse<CustomerSnsLinkRVO>();
		            		restResponse.setData(snsRvo);
		                    restResponse.setResult(HttpStatus.OK, "appCardJoin");
		            		
		                    return restResponse;
		            	}
	            	
	            	// 회원으로 가입 되어있고 SnsUrsId와 DI 불일치 
	            	} else {
	            		boolean prinfoSprnStorYn = false;
	            		boolean sessionCstIdChk = false;
                    	int appCrdIndex = -1;
                    	int webMmrIdIndex = -1;
                    	int snsIndex = -1;
                    	for (int i=0 ; i < appCrdCstRvos.size() ; i++) {
                    		// 휴면계정 확인
                    		if (StringUtil.isNotEmpty(appCrdCstRvos.get(i).getPrinfoSprnStorYn()) && appCrdCstRvos.get(i).getPrinfoSprnStorYn().equals("Y")) {
                    			prinfoSprnStorYn = true;
                				break;
                			}
                    		
                    		// 연동된 앱카드 확인
                			if (StringUtil.isNotEmpty(appCrdCstRvos.get(i).getSnsTpCd()) && appCrdCstRvos.get(i).getSnsTpCd().equals(SNS_TP_APP_CARD)) {
                				appCrdIndex = i;
                				break;
                			}
                			// 세션 CSTID 확인
                			if(isLogin && StringUtil.isNotEmpty(SessionUtil.getCstId()) && SessionUtil.getCstId().equals(appCrdCstRvos.get(i).getCstId())) {
                				sessionCstIdChk = true;
                			}
                			// 일반 회원
                			if (!StringUtils.isEmpty(appCrdCstRvos.get(i).getWebMmrId()) && !"Y".equals(appCrdCstRvos.get(i).getAsIsSnsJoinYn())) {
                				webMmrIdIndex = i;
                			}
                			// SNS 회원
                			if ((StringUtils.isEmpty(appCrdCstRvos.get(i).getWebMmrId()) || "Y".equals(appCrdCstRvos.get(i).getAsIsSnsJoinYn()))
                					&& (StringUtils.isEmpty(appCrdCstRvos.get(i).getLoginNoYn()) || !"Y".equals(appCrdCstRvos.get(i).getAsIsSnsJoinYn()))
                					&& !StringUtils.isEmpty(appCrdCstRvos.get(i).getSnsTpCd())) {
                				switch (appCrdCstRvos.get(i).getSnsTpCd()) {
                					case "01" :
                						if (snsIndex < 0) {
                							snsIndex = i;
                						}
                						break;
                					case "03" :
                						if (snsIndex < 0) {
                							snsIndex = i;
                						}
                						break;
                					case "04" :
                						if (snsIndex < 0) {
                							snsIndex = i;
                						}
                						break;
                				}
                			}
                    	}
	            		
                    	// 휴면계정
                    	if(prinfoSprnStorYn) {
    	            		LOG.info(">>>>> appCrdLinkChk 휴면계정 : di ({}), DB cstId ({})", svo.getDi(), appCrdCstRvos.get(0).getCstId());
                			alertMsg = "회원님의 계정은 휴면 상태로 전환되었습니다.\n계정 복원 후 이용해주세요.";
    	            		return new RestResponse<>("prInfoSprnStor", alertMsg);
    	            		
    	            	// 비휴면계정
    	            	} else {
	                    	// 타앱카드와 연동된 경우
	                    	if(appCrdIndex > -1) {
	                    		LOG.info(">>>>> appCrdLinkChk DI 불일치 고객식별자 일치 타앱카드 연동 > error : di ({}), cstId({})", svo.getDi(), appCrdCstRvos.get(appCrdIndex).getCstId());
	                			alertMsg = "다른 앱카드로 연동되어있습니다.\n앱카드 인증을 다시 확인해주세요.";
	                			return new RestResponse<>("Err", alertMsg);
	                    		
	                   		// 앱카드와 미연동된 경우
	                    	} else {
	                    		// 로그인
	    		            	if(isLogin) {
	    		            		// 세션 CSTID 공백
	    		            		if(StringUtil.isEmpty(SessionUtil.getCstId())) {
	   		            				LOG.info(">>>>> appCrdLinkChk 로그인 앱카드 연동 회원 CSTID 불일치 : di ({}), Session cstId (isEmpty), DB cstId ({})", svo.getDi(), appCrdCstRvos.get(0).getCstId());
	    		            			alertMsg = "로그인 정보와 앱카드 인증 정보가 일치하지 않습니다.";
	    			            		return new RestResponse<>("Err", alertMsg);
	   			            		// 세션 CSTID와 DB CSTID 불일치
	    		            		} else if (!sessionCstIdChk) {
	    		            			LOG.info(">>>>> appCrdLinkChk 로그인 앱카드 연동 회원 CSTID 불일치 : di ({}), Session cstId ({}), DB cstId ({})", 
	    		            					svo.getDi(), SessionUtil.getCstId(), appCrdCstRvos.get(0).getCstId());
	    		            			alertMsg = "로그인 정보와 앱카드 인증 정보가 일치하지 않습니다.";
	    			            		return new RestResponse<>("Err", alertMsg);
	    		            		
	    	            			// 세션 CSTID와 DB CSTID 일치
	    		            		} else {
	    		            			// 로그인번호 회원
	    			            		if(StringUtil.isNotEmpty(SessionUtil.getLoginNoYn()) && SessionUtil.getLoginNoYn().equalsIgnoreCase("Y")) {
	    			            			LOG.info(">>>>> appCrdLinkChk 로그인 로그인번호 회원 > error : di ({}), Session cstId({})", svo.getDi(), SessionUtil.getCstId());
	    		                			alertMsg = "로그인번호로 로그인하셨습니다.\n일반회원이나 SNS회원으로 로그인해주세요.";
	    		                			return new RestResponse<>("Err", alertMsg);
	    		                			
	    	                			// SNS 회원
	    			            		} else if(StringUtil.isNotEmpty(SessionUtil.getSnsLoginYn()) && SessionUtil.getSnsLoginYn().equalsIgnoreCase("Y")) {
			                				LOG.info(">>>>> appCrdLinkChk 앱카드 비연동 SNS회원 > 앱카드 연동 이동 : di ({}), Session cstId({}), snsTpCd ({})", svo.getDi(), SessionUtil.getCstId(), SessionUtil.getSnsTpcd());
			                				
			                				svo.setSnsTpCd(SessionUtil.getSnsTpcd());
			                				svo.setCstJnTp("sns");
			                				
			                				RestResponse<SocialLoginAppSVO> restResponse = new RestResponse<SocialLoginAppSVO>();
			    		            		restResponse.setData(svo);
			    		                    restResponse.setResult(HttpStatus.OK, "appCrdLink");
			    		                    return restResponse;	                				
	    			            		
	    			            		// 일반 회원 로그인
	    			            		} else {
				            				LOG.info(">>>>> appCrdLinkChk 앱카드 비연동 일반회원 > 앱카드 연동 이동 : di ({}), Session cstId ({})", svo.getDi(), SessionUtil.getCstId());
				            				svo.setSnsTpCd("");
			                				svo.setCstJnTp("gnr");
			                				
			                				RestResponse<SocialLoginAppSVO> restResponse = new RestResponse<SocialLoginAppSVO>();
			    		            		restResponse.setData(svo);
			    		            		restResponse.setResult(HttpStatus.OK, "appCrdLink");
			    		                    return restResponse;
	    			            		}
	    		            		}	            		
	    		            	
	    		            	// 비로그인	
	    		            	} else {
	    	                    	// 일반 회원
	    	                		if (webMmrIdIndex > -1) {
			            				LOG.info(">>>>> appCrdLinkChk 비로그인 앱카드 비연동 일반회원 > 앱카드 연동 이동 : di ({}), cstId ({})", svo.getDi(), appCrdCstRvos.get(webMmrIdIndex).getCstId());
			            				svo.setSnsTpCd("");
		                				svo.setCstJnTp("gnr");

		                				RestResponse<SocialLoginAppSVO> restResponse = new RestResponse<SocialLoginAppSVO>();
		    		            		restResponse.setData(svo);
		    		            		restResponse.setResult(HttpStatus.OK, "appCrdLink");
		    		                    return restResponse;
	    	                			
	    	                		// SNS 회원
	    	                		} else if (snsIndex > -1) {
		                				LOG.info(">>>>> appCrdLinkChk 비로그인 앱카드 비연동 SNS회원 > 앱카드 연동 이동 : di ({}), DB snsTpCd ({}), snsUsrId({})", svo.getDi(), appCrdCstRvos.get(snsIndex).getSnsTpCd(),
		       		            				appCrdCstRvos.get(snsIndex).getSnsUsrId());
		                				svo.setSnsTpCd(appCrdCstRvos.get(snsIndex).getSnsTpCd());
		                				svo.setCstJnTp("sns");
		                				
		                				RestResponse<SocialLoginAppSVO> restResponse = new RestResponse<SocialLoginAppSVO>();
		    		            		restResponse.setData(svo);
		    		                    restResponse.setResult(HttpStatus.OK, "appCrdLink");
		    		                    return restResponse;
		    		                    
	    	                		} else {
	    	                			LOG.info(">>>>> appCrdLinkChk 비로그인 일반/SNS회원이 아닌 경우 : 앱카드 인증 di ({}), DB cstId({})", svo.getDi(), appCrdCstRvos.get(0).getCstId());
	    	                			alertMsg = "일반회원과 SNS회원만 이용 가능합니다.";
	    	                			return new RestResponse<>("Err", alertMsg);
	    	                		}
	    		            	}
	                    	}
		            	}
	            	}
	            }
	            
            } catch (Exception e) {
                throw new ViewException(e.getMessage());
            }
            
        // 앱카드 인증 결과 조회 실패
        } else {
        	String alertMsg = "앱카드 인증 결과 조회 실패하였습니다.";
        	return new RestResponse<>("Err", alertMsg);
        }
    }
}
