package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emtc.domain.ord.order.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.OrderPgRestException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.CustomerMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderPayMapper;
import com.kth.nkshop.emtc.cstord.api.service.AppCardPayService;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayPayReqApplRVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayPayinfoRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardCustomerRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListDetailRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayCancelRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayCancelSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayTransRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayTransSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardTIDRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardTIDSVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CardMasterRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CardMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;

@Service
public class AppCardPayServiceImpl implements AppCardPayService{
	private static final Logger LOG = LoggerFactory.getLogger(AppCardPayServiceImpl.class);
	
	@Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    @Autowired
	private ObjectMapper objectMapper;
    
    @Autowired
	private OrderMapper orderMapper;
	
	@Autowired
	private OrderPayMapper orderPayMapper;
	
	@Override
    public AppCardListRVO getPayCardList(AppCardListSVO svo) throws RestException {
		AppCardListRVO rvo = new AppCardListRVO();
		
        try {
        	// 간편결제 카드사 목록 조회 호출  
            RestResponse<AppCardListRVO> cardResponse = (RestResponse<AppCardListRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/appCardPay/getCardList", svo, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(cardResponse.getResultCode())) {
            	AppCardListRVO cardRVO = objectMapper.convertValue(cardResponse.getData(), AppCardListRVO.class);
            	
            	if (cardRVO != null && cardRVO.getCardList() != null && cardRVO.getCardList().size() > 0) {
            		rvo.setCardList(getKshopCardCode(cardRVO.getCardList()));
            		rvo.setAppCardUrl(cardRVO.getAppCardUrl());
            	}
            	
            	// 기등록된 간편결제 카드사 목록조회 svo 
            	AppCardCustomerRVO customerRVO = orderPayMapper.selectAppCardUserInfo(svo.getCstId());
                
            	if (customerRVO == null) {
            		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "간편결제 카드 목록 조회가 실패되었습니다.[고객정보조회오류]");
            	}
        	
            	if (StringUtil.isNotEmpty(customerRVO.getCi())) {
        			svo.setUserType("1");
            		svo.setCi(customerRVO.getCi());
        		} else {
        			svo.setUserType("2"); // 회원조회 1:ci, 2:로그인 회원번호(이름, 전화번호, 생년월일)
                    svo.setUserName(customerRVO.getName());
                    svo.setPhoneNo(customerRVO.getPhoneNo());
                    svo.setBirthDate(customerRVO.getBirthDate());
        		}
        	    
            	if(StringUtil.isNotEmpty(customerRVO.getCi()) || StringUtil.isNotEmpty(customerRVO.getBirthDate())) {
	            	// 기등록된 간편결제 카드사 목록 조회 호출 
	                RestResponse<AppCardListRVO> regCardResponse = (RestResponse<AppCardListRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/appCardPay/getPayCardList", svo, RestResponse.class, restUtil.getHeader()).getBody();
	    			if (HttpStatus.OK.toString().equals(regCardResponse.getResultCode())) {
	    				AppCardListRVO payCardRVO = objectMapper.convertValue(regCardResponse.getData(), AppCardListRVO.class);
	    				
	    				if (payCardRVO != null && payCardRVO.getCardList() != null && payCardRVO.getCardList().size() > 0) {
	    					// 최초 앱카드 로그인한 경우 30분동안 인증없이 결제 가능함  
	    					// 등록된 카드가 모두 원클릭 설정이 N인데 가맹점 회원기준 원클릭설정(oneClickOnOff)이 ON인경우 최초 로그인후 30분 체크가 된 고객
	    					int cardCnt = 0;
	    					String firstLoginYN = CodeConstants.YN_N;
	    					for (AppCardListDetailRVO cardInfo : payCardRVO.getCardList()) {
	    						if (cardInfo.getIsOneclick().equals(CodeConstants.YN_N)) {
	    							cardCnt += 1;
	    						}
	    					}
	    					
	    					LOG.info(">>>>>>>>>>>>>>payCardRVO.getCardList().size():{}, cardCnt:{}", payCardRVO.getCardList().size() , cardCnt);
	    					if (payCardRVO.getCardList().size() == cardCnt && "ON".equals(payCardRVO.getOneclickOnOff())) {
	    						firstLoginYN = CodeConstants.YN_Y;
	    					}
	    					
	    					rvo.setOneclickOnOff(payCardRVO.getOneclickOnOff());
	    					rvo.setUiType(payCardRVO.getUiType());
	    					rvo.setToken(payCardRVO.getToken());
	    					rvo.setTransNo(payCardRVO.getTransNo());
	    					rvo.setFirstLoginYN(firstLoginYN);
	       					rvo.setRegCardList(getKshopCardCode(payCardRVO.getCardList()));
	    				}
	    			} 
            	}
            }
        
        } catch (Exception e) {
        	LOG.error(">>>간편결제 카드 목록조회 에러:{}", e);
        	throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "간편결제 카드 목록 조회가 실패되었습니다.");
		}
        
        return rvo;
    }
	
	@Override
	public AppCardTIDRVO getMakeTID(TempOrderSaveSVO tempOrderSaveSVO, PgMidInfoRVO pgMidInfoRVO) throws RestException {
		AppCardTIDSVO tidSVO = new AppCardTIDSVO();
		AppCardTIDRVO tidRVO = new AppCardTIDRVO();
		
		// CI 조회 
		AppCardCustomerRVO dbRVO = Optional.ofNullable(orderPayMapper.selectAppCardUserInfo(tempOrderSaveSVO.getCstId())).orElse(new AppCardCustomerRVO());
		if (StringUtil.isNotEmpty(dbRVO.getCi())) {
			tidSVO.setCi(dbRVO.getCi()); 
		}

		//기프티쇼 주문서일 경우에만..타 주문서는 e쿠폰 상품 주문 불가
		String requestType = "T"; //유형상품 - 일반 상품
		if (CommonConstants.ORDER_SHEET_TYPE_E.equals(tempOrderSaveSVO.getOrderSheetType())) {
			requestType = "S"; //-- 기프티쇼 상품
		}
		tidSVO.setGoodsType(requestType);

		tidSVO.setAmount(tempOrderSaveSVO.getRlTotalOrdAmt().toString());
		tidSVO.setOrderNo(tempOrderSaveSVO.getOrdId());
		tidSVO.setGoodsName(StringUtils.replaceAll(tempOrderSaveSVO.getDlgPrdNm(), "[^ㄱ-ㅎㅏ-ㅣ가-힣a-zA-Z0-9]", ""));

		//b2c 7:이니시스 신규 추가
		// PG구분 (1: KICC, 2: 이니시스,3: KCP, 4: 나이스페이먼츠, 5: 스마트로, 6: 토스페이먼츠)
		// KSHOPSR-9777 [PG교체] TV리모컨 결제, 앱카드 MID 발급 연동 규격 변경 (1: KICC, 6: 토스페이먼츠) 추가
		switch(pgMidInfoRVO.getPgCoId()) {
			case PgConstants.PAY_PG_KICC : 
				tidSVO.setPgType("1");
				tidSVO.setMid(pgMidInfoRVO.getMid());
				break;
			case PgConstants.PAY_PG_INICIS :
			case PgConstants.PAY_PG_NEW_INICIS_AP:		//이니시스 신규 추가
				tidSVO.setPgType("2");
				tidSVO.setMid(pgMidInfoRVO.getMid());
				break;
			case PgConstants.PAY_PG_KCP :
				tidSVO.setPgType("3");
				tidSVO.setSiteKey(pgMidInfoRVO.getShopKey());
				tidSVO.setSiteCode(pgMidInfoRVO.getMid());
				break;
			case PgConstants.PAY_PG_SMILEPAY :
				tidSVO.setPgType("5");
				tidSVO.setMid(pgMidInfoRVO.getMid());
				break;
			case PgConstants.PAY_PG_TOSS :
				tidSVO.setPgType("6");
				tidSVO.setMid(pgMidInfoRVO.getMid());
				break;
			default:
				throw new RestException(HttpStatus.NO_CONTENT, "PG정보가 존재하지 않습니다.");
		}
		
		// 할부타입 (1: 일반,2: 무이자,3: 청구할인5%일반, 4: 청구할인5%무이자, 5: 청구할인7-10%일반, 6: 청구할인7-10%무이자, 7: 문화비일반, 8: 문화비무이자)
		if (CodeConstants.YN_Y.equals(tempOrderSaveSVO.getPgMidInfoSVO().getIntfYn())) {
			// 무이자 
			// 청구할인 존재 
			switch (tempOrderSaveSVO.getPgMidInfoSVO().getClaimDsnRt()) {
				case 5 :
					tidSVO.setInstType("4");
					break;
				case 7 :
					tidSVO.setInstType("6");
					break;
				case 10 :
					tidSVO.setInstType("8");
					break;
				default:
					tidSVO.setInstType("2");
					break;
			}
		} else {
			// 일반 
			// 청구할인 존재
			switch (tempOrderSaveSVO.getPgMidInfoSVO().getClaimDsnRt()) {
				case 5 :
					tidSVO.setInstType("3");
					break;
				case 7 :
					tidSVO.setInstType("5");
					break;
				case 10 :
					tidSVO.setInstType("7");
					break;
				default:
					tidSVO.setInstType("1");
					break;
			}
		}
		
		// 할부개월수 
		String inttMms = StringUtils.defaultString(Integer.toString(tempOrderSaveSVO.getPgMidInfoSVO().getInttMms()), "00");
		if (inttMms.length() < 2) {
			inttMms = String.format("%02d", Integer.parseInt(inttMms));
		}
		
		tidSVO.setInstallment(inttMms);
		// 카드코드
		tidSVO.setCardCode(pgMidInfoRVO.getCardCode());
		
		tidSVO.setIsOneclick(tempOrderSaveSVO.getPgMidInfoSVO().getIsOneClick());
		tidSVO.setStoreUserNo(tempOrderSaveSVO.getCstId());
		tidSVO.setUserName(dbRVO.getName());
		tidSVO.setPayType(tempOrderSaveSVO.getPgMidInfoSVO().getCardPayType()); // 결제카드구분 (0: 기존카드, 1: 신규카드)
		tidSVO.setAcntId(tempOrderSaveSVO.getPgMidInfoSVO().getAcntId()); // 간편결제계정ID
		tidSVO.setUserNo(tempOrderSaveSVO.getPgMidInfoSVO().getUserNo()); //간편결제계정번호
		
		try {
			
			//String requestUrl = "/order/appCardPay/getMakeTID";
			//KSHOPSR-14637 - 퀵결제 주문으로 호출한 앱카드 결제인 경우, 신규 getRequestTID 를 호출하도록 변경함.
			// 주문서페이지도 getMakeTID -> getRequestTID로 변경 
			//if( !StringUtil.isEmpty(tempOrderSaveSVO.getQuickOrderYN()) && "Y".equals(tempOrderSaveSVO.getQuickOrderYN()) ) {
				String requestUrl = "/order/appCardPay/getRequestTID";
			//}
			
			// TID 발급 조회 API 호출 
			RestResponse<AppCardTIDRVO> response = (RestResponse<AppCardTIDRVO>) restUtil.sendPOSTRestFul(gatewayUrl + requestUrl, tidSVO, RestResponse.class, restUtil.getHeader()).getBody();
			if (HttpStatus.OK.toString().equals(response.getResultCode())) {
				tidRVO = objectMapper.convertValue(response.getData(), AppCardTIDRVO.class);
				tidRVO.setCardCode(tidSVO.getCardCode());
				tidRVO.setInstallment(tidSVO.getInstallment());
				tidRVO.setInstType(tidSVO.getInstType());
			}
			
		} catch (Exception e) {
			LOG.error(">>>간편결제 카드 목록조회 에러:{}", e);
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "간편결제 카드 목록 조회가 실패되었습니다.");
		}
		
		return tidRVO;
	}
	
	@Override
	public AppCardPayTransRVO appCardPayAuthResult(AppCardPayTransSVO appCardPayTransSVO) throws RestException {
		AppCardPayTransRVO appCardPayTransRVO = null;
		try {
            RestResponse<AppCardPayTransRVO> restResponse = (RestResponse<AppCardPayTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/appCardPay/appCardPayAuthResult", appCardPayTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	appCardPayTransRVO = objectMapper.convertValue(restResponse.getData(), AppCardPayTransRVO.class);
            	
            	LOG.info(">>>>>인증결과 appCardPayTransRVO :{}", appCardPayTransRVO.toString());
            	if (appCardPayTransRVO != null && StringUtil.isNotEmpty(appCardPayTransRVO.getCi())) {
            		// 기존 앱회원 인증 테이블(EMC_CST_TVPAY_LINK_X)에 데이터 존재하는지 조회 없는경우 INSERT, 있는경우 CI비교 
            		AppCardCustomerRVO dbRVO = orderPayMapper.selectAppCardUserInfo(appCardPayTransSVO.getCstId());
            		
            		appCardPayTransRVO.setCstId(appCardPayTransSVO.getCstId());
            		appCardPayTransRVO.setApltCardLinkTpCd("PAY");
            		
            		if (dbRVO == null || StringUtil.isEmpty(dbRVO.getCi()) || (dbRVO != null && StringUtil.isNotEmpty(dbRVO.getCi()) && !appCardPayTransRVO.getCi().equals(dbRVO.getCi()))) {
        				// CI 저장 
            			appCardPayTransRVO.setInstprId(appCardPayTransSVO.getInstprId());
            			orderPayMapper.mergeAppCardUserInfo(appCardPayTransRVO);
            		} 
            	} 
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "앱카드 인증완료 오류");
            }
        } catch (Exception e) {
            LOG.error("앱카드 인증완료 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        
        return appCardPayTransRVO;
	}
	
	@Override
	public AppCardPayTransRVO appCardPayReturnTrans(AppCardPayTransSVO appCardPayTransSVO) throws RestException {
		AppCardPayTransRVO appCardPayTransRVO = null;
		
		try {
			RestResponse<AppCardPayTransRVO> restResponse = (RestResponse<AppCardPayTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/appCardPay/appCardPayReturnTrans", appCardPayTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				appCardPayTransRVO = objectMapper.convertValue(restResponse.getData(), AppCardPayTransRVO.class);
				appCardPayTransRVO.setPayState(true);
			} else {
				appCardPayTransRVO = new AppCardPayTransRVO();
				appCardPayTransRVO.setPayState(false);
				//throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "앱카드 결제 승인 오류");
			}
			appCardPayTransRVO.setPayMessage(restResponse.getResultMessage());
		} catch (Exception e) {
			LOG.error("앱카드 결제  승인 오류 : ", e);
			throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
		return appCardPayTransRVO;
		
	}

	@Override
	public AppCardPayCancelRVO appCardPayCancel(AppCardPayCancelSVO appCardPayTransSVO) throws RestException {
		AppCardPayCancelRVO appCardPayCancelRVO = null;
		
		try {
			RestResponse<AppCardPayCancelRVO> restResponse = (RestResponse<AppCardPayCancelRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/appCardPay/appCardPayCancel", appCardPayTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				appCardPayCancelRVO = objectMapper.convertValue(restResponse.getData(), AppCardPayCancelRVO.class);
				appCardPayCancelRVO.setResultCode(restResponse.getResultCode());
			} else {
				appCardPayCancelRVO = new AppCardPayCancelRVO();
				appCardPayCancelRVO.setResultCode(restResponse.getResultCode());
				appCardPayCancelRVO.setResultMessage(restResponse.getResultMessage());
			}
		} catch (Exception e) {
			LOG.error("앱카드 결제  취소 오류 : ", e);
			throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
		return appCardPayCancelRVO;
		
	}

	@Override
	public boolean deletePayCard(AppCardListSVO svo) throws RestException {
		boolean result = false;
		
		try {
			RestResponse<AppCardPayCancelRVO> restResponse = (RestResponse<AppCardPayCancelRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/appCardPay/deletePayCard", svo, RestResponse.class, restUtil.getHeader()).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				result = true;
			}
		} catch (Exception e) {
			LOG.error("앱카드 삭제 오류 : ", e);
			throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
		return result;
		
	}

	/**
	 * K쇼핑 카드코드 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	private List<AppCardListDetailRVO> getKshopCardCode(List<AppCardListDetailRVO> cardList) {
		for (AppCardListDetailRVO cardInfo : cardList) {
			// K쇼핑 카드코드로 셋팅 
            CardMasterSVO cardMasterSVO = new CardMasterSVO();
            cardMasterSVO.setPgCoid("50");
            cardMasterSVO.setPgCoCardCoCdVal(cardInfo.getCardCode());

            CardMasterRVO cardMasterRVO = orderMapper.selectCardMaster(cardMasterSVO);
            if(StringUtil.isNotEmpty(cardMasterRVO) && StringUtil.isNotEmpty(cardMasterRVO.getCrcCtlId())){
            	cardInfo.setKshopCardCode(cardMasterRVO.getCrcCtlId());
            }
        }
		
		return cardList;
	}

}
