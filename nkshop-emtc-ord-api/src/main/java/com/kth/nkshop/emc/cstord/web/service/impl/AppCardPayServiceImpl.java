package com.kth.nkshop.emc.cstord.web.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.PgConstants;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.AppCardPayService;
import com.kth.nkshop.emc.cstord.web.service.OrderSheetService;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayPayinfoRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListDetailRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardListSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardTIDRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardTIDSVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderInttMmsCardCodeRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderInttMmsSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;

@Service("OrdAppCardPayServiceImpl")
public class AppCardPayServiceImpl implements AppCardPayService{
	private static final Logger LOG = LoggerFactory.getLogger(AppCardPayServiceImpl.class);
	
	@Autowired
	private RestUtil restUtil;
	
	@Autowired
	private OrderSheetService orderSheetService;
	
	@Autowired
	private ObjectMapper objectMapper;
	
	@Value("${api.custord.url}")
    private String ordApiUrl;
	
	@Override
	public AppCardListRVO getPayCardList(AppCardListSVO svo) throws RestException {
		svo.setMethodType("SMART_PAY");
		
		AppCardListRVO rvo = null;
		try {
			RestResponse<AppCardListRVO> restResponse = ((ResponseEntity<RestResponse<AppCardListRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/appCardPay/getPayCardList", svo, RestResponse.class, restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				rvo = objectMapper.convertValue(restResponse.getData(), AppCardListRVO.class);
				
				// 카드 할부 개월수 조회
				List<String> cardCodeList = new ArrayList<String>();
				
				if (rvo.getRegCardList() != null && rvo.getRegCardList().size() > 0) {
					for (AppCardListDetailRVO payInfo : rvo.getRegCardList()) {
						LOG.info(">>>>>>>>>>payInfo:{}", payInfo);
						cardCodeList.add(payInfo.getKshopCardCode());
					}
					
					List<OrderInttMmsCardCodeRVO> inttMmsList = null;
					
					// 카드코드 리스트로 조회 
					if (cardCodeList != null && cardCodeList.size() > 0) {
						OrderInttMmsSVO inttMms = new OrderInttMmsSVO();
						inttMms.setTmpOrdSeq(svo.getTmpOrdSeq()); // 임시주문번호
						inttMms.setCardCodeList(cardCodeList); // 카드코드 
						inttMms.setSlMdaTpCd(svo.getSlMdaTpCd());// 매체코드
						inttMms.setRlTotalOrdAmt(svo.getRlTotalOrdAmt());// 실결제금액 
						inttMms.setInttMmsPayType("APPCARD");
						inttMms.setServiceChannel(svo.getServiceChannel());
						inttMms.setAppKind(svo.getAppKind());
						inttMms.setDeviceType(svo.getDeviceType());
						inttMmsList = orderSheetService.findOrderInttMms(inttMms);
						LOG.info(">>>>>>>>>>>>inttMmsList:{}", inttMmsList.size());
					}
					
					// 결제 정보 하위에 할부개월수 셋팅 
					if (inttMmsList != null && inttMmsList.size() > 0) {
						for (AppCardListDetailRVO payInfo : rvo.getRegCardList()) {
							for (OrderInttMmsCardCodeRVO inttMms : inttMmsList) {
								LOG.info(">>>>>>>>>>>K쇼핑 카드 코드 : {}, 할부개월수 카드코드:{}",payInfo.getKshopCardCode(), inttMms.getCardCode() ); 
								if (payInfo.getKshopCardCode().equals(inttMms.getCardCode())) {
									payInfo.setInttMmsList(inttMms.getOrderInttMmsDetailList());
								}
							}
							
						}
					}
				}
			} 
		} catch (Exception e) {
			LOG.error(">>>간편결제 카드 목록조회 에러:{}", e);
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(),"간편결제 카드 목록 조회가 실패되었습니다.");
		}
		
		return rvo;
	} 
	
	@Override
	public boolean deletePayCard(AppCardListSVO svo) throws RestException {
		
		LOG.info(">>>>>>>>>>>>>>>>>앱카드삭제 param:{}", svo.toString());
		boolean result = false;
		
		try {
			RestResponse<AppCardListRVO> restResponse = ((ResponseEntity<RestResponse<AppCardListRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/appCardPay/deletePayCard", svo, RestResponse.class, restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				result = true;
			} 
		} catch (Exception e) {
			LOG.error(">>>간편결제 카드 삭제 에러:{}", e);
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(),"간편결제 카드 삭제가 실패되었습니다.");
		}
		
		return result;
	}
}
