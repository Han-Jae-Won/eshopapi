package com.kth.nkshop.emc.cstord.web.service.impl;

import static com.kth.nkshop.emc.cstord.web.util.ServletUtil.getOriginHeader;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.kth.nkshop.emtc.domain.alphaPay.*;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonConstants;
import com.kth.nkshop.emc.common.util.PgConstants;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.service.AlphaPayService;
import com.kth.nkshop.emc.cstord.web.service.OrderSheetService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.order.OrderInttMmsCardCodeRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderInttMmsSVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetProductRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliveryGiftPrdSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliveryPrdSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoSVO;


@Service("OrdAlphaPayServiceImpl")
public class AlphaPayServiceImpl implements AlphaPayService {

	private static final Logger LOG = LoggerFactory.getLogger(AlphaPayServiceImpl.class);

	@Autowired
	private RestUtil restUtil;

	@Value("${api.custord.url}")
	private String ordApiUrl;

	@Autowired
	private OrderSheetService orderSheetService;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Override
	public OrderAlphaPayPayInfosRVO getAlphaPayList(OrderAlphaPayPayInfosSVO svo) throws RestException {
		OrderAlphaPayPayInfosRVO payrvo = null;

		try {
			RestResponse<OrderAlphaPayPayInfosRVO> restResponse = ((ResponseEntity<RestResponse<OrderAlphaPayPayInfosRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/alphaPay/getAlphaPayList", svo, RestResponse.class, restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				payrvo = objectMapper.convertValue(restResponse.getData(), OrderAlphaPayPayInfosRVO.class);

				if (payrvo != null && StringUtil.isNotEmpty(payrvo.getWpayUserKey())) {
					// 카드 할부 개월수 조회
					List<String> cardCodeList = new ArrayList<String>();

					if (payrvo.getPayList() != null && payrvo.getPayList().size() > 0) {
						for (AlphaPayPayinfoRVO payInfo : payrvo.getPayList()) {
							if (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(payInfo.getPayMethod())) {
								cardCodeList.add(payInfo.getKshopBankcardCode());
							}
						}

						List<OrderInttMmsCardCodeRVO> inttMmsList = null;

						// 카드코드 리스트로 조회
						if (cardCodeList != null && cardCodeList.size() > 0) {
							OrderInttMmsSVO inttMms = new OrderInttMmsSVO();
							inttMms.setTmpOrdSeq(svo.getTmpOrdSeq()); // 임시주문번호
							inttMms.setCardCodeList(cardCodeList); // 카드코드
							inttMms.setSlMdaTpCd(svo.getSlMdaTpCd());// 매체코드
							inttMms.setRlTotalOrdAmt(svo.getRlTotalOrdAmt());// 실결제금액
							inttMms.setInttMmsPayType("ALPHAPAY");
							inttMmsList = orderSheetService.findOrderInttMms(inttMms);
							LOG.info(">>>>>>>>>>>>inttMmsList:{}", inttMmsList.size());
						}

						// 알파페이 결제 정보 하위에 할부개월수 셋팅
						if (inttMmsList != null && inttMmsList.size() > 0) {
							for (AlphaPayPayinfoRVO payInfo : payrvo.getPayList()) {
								if (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(payInfo.getPayMethod())) {
									for (OrderInttMmsCardCodeRVO inttMms : inttMmsList) {
										if (payInfo.getKshopBankcardCode().equals(inttMms.getCardCode())) {
											payInfo.setInttMmsList(inttMms.getOrderInttMmsDetailList());
										}
									}
								}
							}
						}
					}
				}
			} else {
				throw new RestException(restResponse.getResultCode(), restResponse.getResultMessage());
			}
		} catch (ResourceAccessException e) {
			LOG.error(e.toString());

			if (e.getCause() instanceof RestException) {
				throw (RestException) e.getCause();
			} else {
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
			}
		} catch (Exception e) {
			LOG.error(e.toString());

			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}

		return payrvo;
	}

	@Override
	public TempOrderSaveSVO getQuickPayInfo(OrderSheetSVO svo, boolean checkLogin) throws RestException {
		// 주문 상품 조회
		svo.setQuickPayAccessYN(CodeConstants.YN_Y); //퀵결제에서 접근
        OrderSheetRVO orderSheetRVO = orderSheetService.getOrderSheet(svo, checkLogin, null);

        // 쿠폰 선 적용
        orderSheetService.setAutoCouponAmt(orderSheetRVO, svo.getTmpOrdSeq());

		// 쿠폰 선 적용후에 쿠폰 할인금액 계산하여 최종 결제금액 노출
        BigDecimal rlTotalOrdAmt = orderSheetRVO.getRlTotalOrdAmt().subtract(orderSheetRVO.getTotalPromoCouponAmt());

		// 주문 인증전 createTempOrderAndSearchPg 호출을 위한 param setting
    	TempOrderSaveSVO tmpSvo = new TempOrderSaveSVO();

    	List<TempOrderDeliverySVO> deliveryList = new ArrayList<TempOrderDeliverySVO>();
    	List<TempOrderDeliveryPrdSVO> productList = new ArrayList<TempOrderDeliveryPrdSVO>();
    	List<TempOrderDeliveryGiftPrdSVO> giftProductList = null;
    	TempOrderDeliverySVO dsvo = new TempOrderDeliverySVO();
    	PgMidInfoSVO pgsvo = new PgMidInfoSVO();
		CustomerDeliveryAddressDetailRVO adrs = orderSheetRVO.getAddress();

		if(adrs == null) {
			adrs = new CustomerDeliveryAddressDetailRVO();
		}

    	dsvo.setCstDlvAddrId(adrs.getCstDlvAddrId());
    	dsvo.setRnmBscAddr(adrs.getDlvBscAddr());
    	dsvo.setRnmDtlAddr(adrs.getRnmDtlAddr());
    	dsvo.setSafetyHdlvAddrYn(CodeConstants.YN_N);
    	dsvo.setBscAddrYn(adrs.getBscAddrYn());
    	dsvo.setDlvpSavYn(CodeConstants.YN_N);
    	dsvo.setDeliveryFee(orderSheetRVO.getTotalDeliveryFee().toString());

    	// 상품
    	for (OrderSheetProductRVO prd : orderSheetRVO.getOrderSameProductList()) {
    		giftProductList = new ArrayList<TempOrderDeliveryGiftPrdSVO>();
    		for (OrderSheetProductRVO giftPrd : prd.getSubPrdList()) {
    			TempOrderDeliveryGiftPrdSVO giftPsvo = new TempOrderDeliveryGiftPrdSVO();
    			giftPsvo.setTmpOrdSeq(giftPrd.getTmpOrdSeq());
    			giftPsvo.setTmpOrdDtlSeq(giftPrd.getTmpOrdDtlSeq());
    			giftPsvo.setPrdId(giftPrd.getPrdId());
    			giftPsvo.setUntPrdId(giftPrd.getUntPrdId());
    			giftPsvo.setUntSeq(giftPrd.getUntSeq());
    			giftPsvo.setOrdQty(giftPrd.getOrdQty());
    			giftPsvo.setWhNo(giftPrd.getWhNo());
    			giftPsvo.setOrdQtyTpCd(giftPrd.getOrdQtyTpCd());
    			giftProductList.add(giftPsvo);
        	}
        	TempOrderDeliveryPrdSVO psvo = new TempOrderDeliveryPrdSVO();

    		psvo.setTmpOrdSeq(prd.getTmpOrdSeq());
    		psvo.setTmpOrdDtlSeq(prd.getTmpOrdDtlSeq());
    		psvo.setPrdId(prd.getPrdId());
    		psvo.setUntPrdId(prd.getUntPrdId());
    		psvo.setUntSeq(prd.getUntSeq());
    		psvo.setOrdUntAmt(prd.getOrdUntAmt());
    		psvo.setOrdQty(prd.getOrdQty());
    		psvo.setWhNo(prd.getWhNo());
    		psvo.setPrdNm(prd.getPrdNm());
    		psvo.setUntDtlNm(prd.getUntDtlNm());
    		psvo.setDlvfPlcyClsfNm(prd.getDlvfPlcyClsfNm());
    		psvo.setOrdQtyTpCd(prd.getOrdQtyTpCd());
    		psvo.setGiftProductList(giftProductList);
    		productList.add(psvo);
    	}

    	dsvo.setProductList(productList);
    	deliveryList.add(dsvo);

    	int claimDsnRt = 0;
    	if (orderSheetRVO.getMinimBillingDiscount().compareTo(BigDecimal.ZERO) > 0) {
    		claimDsnRt = orderSheetRVO.getMinimBillingDiscount().intValue();
    	}
    	pgsvo.setClaimDsnRt(claimDsnRt);
    	pgsvo.setBillingDsnEventId(orderSheetRVO.getBillingDsnEventId());
    	pgsvo.setLngtrIntfYn(CodeConstants.YN_N);
    	pgsvo.setIsPayMnsSave(CodeConstants.YN_N);
    	pgsvo.setSysTpCd("20");

    	tmpSvo.setDeliveryList(deliveryList);
    	tmpSvo.setPgMidInfoSVO(pgsvo);
    	tmpSvo.setRlTotalOrdAmt(rlTotalOrdAmt);
    	tmpSvo.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_G);
    	tmpSvo.setCstId(svo.getCstId());
    	tmpSvo.setOrdMdaTpCd(orderSheetRVO.getOrdMdaTpCd());
    	tmpSvo.setAcpWayTpCd(svo.getAcpWapTpCd()); // 접수방법구분코드 전화 01, 모바일 03, 인터넷 04, ARS 05, TVAPP 06, 오픈마켓 07, 기타 99
    	tmpSvo.setOrderType(CommonConstants.ORDER_TYPE_OD);
    	tmpSvo.setOrdId(orderSheetRVO.getOrdId());
    	tmpSvo.setTmpOrdSeq(svo.getTmpOrdSeq());
    	tmpSvo.setDlgPrdNm(orderSheetRVO.getDlgPrdNm());
    	tmpSvo.setNonCstNm(SessionUtil.getCstNm());
    	tmpSvo.setNonCstPhoneNo(orderSheetRVO.getCustInfoTelNo());
    	tmpSvo.setNonCstEmail(SessionUtil.getCstEmail());
    	tmpSvo.setOrderSheetRVO(orderSheetRVO);

    	return tmpSvo;
	}

	public List<AlphaPayTermsRVO> terms(AlphaPayTermsSVO svo) {
		List<AlphaPayTermsRVO> rvo = new ArrayList<>();
		String url = ordApiUrl + "/alphaPay/terms";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), List.class);
		} catch (RestException re) {
			LOG.error("알파페이 미동의약관 조회 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("알파페이 미동의약관 조회 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	@Override
	public AlphaPayAgreeRVO agree(AlphaPayAgreeSVO svo) {
		AlphaPayAgreeRVO rvo = new AlphaPayAgreeRVO();
		String url = ordApiUrl + "/alphaPay/terms/agree";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayAgreeRVO.class);
		} catch (RestException re) {
			LOG.error("알파페이 약관동의 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("알파페이 약관동의 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	@Override
	public AlphaPayCstCtlVO customerJoin(AlphaPayCstCtlVO svo) {
		AlphaPayCstCtlVO rvo = new AlphaPayCstCtlVO();
		String url = ordApiUrl + "/alphaPay/customerJoin";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayCstCtlVO.class);
		} catch (RestException re) {
			LOG.error("브랜드페이 회원가입 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("브랜드페이 회원가입 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	public AlphaPayAccessTokenRVO accessToken(AlphaPayAccessTokenSVO svo) {
		AlphaPayAccessTokenRVO rvo = new AlphaPayAccessTokenRVO();
		String url = ordApiUrl + "/alphaPay/authorizations/accessToken";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class, getOriginHeader()); // 250915 emtc.cstord.api SessionUtil 사용으로 헤더 적용
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayAccessTokenRVO.class);
		} catch (RestException re) {
			LOG.error("브랜드페이 AccessToken 발급 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("브랜드페이 AccessToken 발급 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	public AlphaPayMethodRVO methodsSecretKey(AlphaPayCommonSVO svo) {
		AlphaPayMethodRVO rvo = new AlphaPayMethodRVO();
		String url = ordApiUrl + "/alphaPay/payments/methods/secretKey";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayMethodRVO.class);
		} catch (RestException re) {
			LOG.error("브랜드페이 결제수단 조회 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("브랜드페이 결제수단 조회 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	public AlphaPayPaymentRVO paymentConfirm(AlphaPayPaymentSVO svo) {
		AlphaPayPaymentRVO rvo = new AlphaPayPaymentRVO();
		String url = ordApiUrl + "/alphaPay/payments/confirm";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayPaymentRVO.class);
		} catch (RestException re) {
			LOG.error("브랜드페이 결제승인 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("브랜드페이 결제승인 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	public AlphaPayPaymentRVO paymentCancel(AlphaPayCancleSVO svo) {
		AlphaPayPaymentRVO rvo = new AlphaPayPaymentRVO();
		String url = ordApiUrl + "/alphaPay/payments/cancel";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayPaymentRVO.class);
		} catch (RestException re) {
			LOG.error("브랜드페이 결제취소 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("브랜드페이 결제취소 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	@Override
	public AlphaPayMnsCtlVO mnsSave(AlphaPayMnsCtlVO svo) {
		AlphaPayMnsCtlVO rvo = new AlphaPayMnsCtlVO();
		String url = ordApiUrl + "/alphaPay/mns/save";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = Optional.ofNullable(objectMapper.convertValue(response.getBody(), RestResponse.class)).orElse(new RestResponse());

			rvo = Optional.ofNullable(objectMapper.convertValue(restRes.getData(), AlphaPayMnsCtlVO.class)).orElse(new AlphaPayMnsCtlVO());
		} catch (RestException re) {
			LOG.error("알파페이 대표결제수단 저장 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("알파페이 대표결제수단 저장 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	public AlphaPayMnsCtlVO mnsInfo(AlphaPayMnsCtlVO svo) {
		AlphaPayMnsCtlVO rvo = new AlphaPayMnsCtlVO();
		String url = ordApiUrl + "/alphaPay/mns";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayMnsCtlVO.class);
		} catch (RestException re) {
			LOG.error("알파페이 대표결제수단 조회 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("알파페이 대표결제수단 조회 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	@Override
	public AlphaPayCstCtlVO toggleOneTouchPay(AlphaPayCstCtlVO svo) {
		AlphaPayCstCtlVO rvo = new AlphaPayCstCtlVO();
		String url = ordApiUrl + "/alphaPay/toggleOneTouchPay";
		String sessionCstId = SessionUtil.getCstId();
		String cstId = svo.getCstId();

		try {
			if(sessionCstId != null && sessionCstId.equals(cstId)) {
				ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
				RestResponse restRes = Optional.ofNullable(objectMapper.convertValue(response.getBody(), RestResponse.class)).orElse(new RestResponse());

				rvo = Optional.ofNullable(objectMapper.convertValue(restRes.getData(), AlphaPayCstCtlVO.class)).orElse(new AlphaPayCstCtlVO());
			} else {
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			}
		} catch (RestException re) {
			LOG.error("브랜드페이 원터치결제 설정변경 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("브랜드페이 원터치결제 설정변경 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	@Override
	public AlphaPayCstCtlVO bioCrtfUseYn(AlphaPayCstCtlVO svo) {
		AlphaPayCstCtlVO rvo = new AlphaPayCstCtlVO();
		String url = ordApiUrl + "/alphaPay/bioCrtfUseYn";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayCstCtlVO.class);
		} catch (RestException re) {
			LOG.error("브랜드페이 생체인증 설정변경 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("브랜드페이 생체인증 설정변경 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	@Override
	public AlphaPayWithdrawRVO customerRemove(AlphaPayCommonSVO svo) {
		AlphaPayWithdrawRVO rvo = new AlphaPayWithdrawRVO();
		String url = ordApiUrl + "/alphaPay/customers/remove";
		String sessionCstId = SessionUtil.getCstId();
		String cstId = svo.getCustomerKey();

		try {
			if(sessionCstId != null && sessionCstId.equals(cstId)) {
				ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
				RestResponse restRes = Optional.ofNullable(objectMapper.convertValue(response.getBody(), RestResponse.class)).orElse(new RestResponse());

				rvo = Optional.ofNullable(objectMapper.convertValue(restRes.getData(), AlphaPayWithdrawRVO.class)).orElse(new AlphaPayWithdrawRVO());
			} else {
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			}
		} catch (RestException re) {
			LOG.error("브랜드페이 회원탈퇴 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("브랜드페이 회원탈퇴 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	@Override
	public AlphaPayCardRVO cardRemove(AlphaPayCommonSVO svo) {
		AlphaPayCardRVO rvo = new AlphaPayCardRVO();
		String url = ordApiUrl + "/alphaPay/payments/methods/card/remove";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayCardRVO.class);
		} catch (RestException re) {
			LOG.error("브랜드페이 카드삭제 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("브랜드페이 카드삭제 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	@Override
	public AlphaPayBankAccountRVO accountRemove(AlphaPayCommonSVO svo) {
		AlphaPayBankAccountRVO rvo = new AlphaPayBankAccountRVO();
		String url = ordApiUrl + "/alphaPay/payments/methods/account/remove";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = Optional.ofNullable(objectMapper.convertValue(response.getBody(), RestResponse.class)).orElse(new RestResponse());

			rvo = Optional.ofNullable(objectMapper.convertValue(restRes.getData(), AlphaPayBankAccountRVO.class)).orElse(new AlphaPayBankAccountRVO());
		} catch (RestException re) {
			LOG.error("브랜드페이 계좌삭제 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("브랜드페이 계좌삭제 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	@Override
	public AlphaPayCardPromotionRVO promotionCards(AlphaPayCommonSVO svo) {
		AlphaPayCardPromotionRVO rvo = new AlphaPayCardPromotionRVO();
		String url = ordApiUrl + "/alphaPay/promotions/card";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayCardPromotionRVO.class);
		} catch (RestException re) {
			LOG.error("카드혜택 조회 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("카드혜택 조회 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	@Override
	public AlphaPayCstCtlVO saveCashReceipt(AlphaPayCstCtlVO svo) {
		AlphaPayCstCtlVO rvo = new AlphaPayCstCtlVO();
		String url = ordApiUrl + "/alphaPay/saveCashReceipt";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = Optional.ofNullable(objectMapper.convertValue(response.getBody(), RestResponse.class)).orElse(new RestResponse());

			rvo = Optional.ofNullable(objectMapper.convertValue(restRes.getData(), AlphaPayCstCtlVO.class)).orElse(new AlphaPayCstCtlVO());
		} catch (RestException re) {
			LOG.error("현금영수증 발급설정 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("현금영수증 발급설정 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	@Override
	public AlphaPayGetKeyRVO getAlphaPayKey(AlphaPayGetKeySVO svo) {
		AlphaPayGetKeyRVO rvo = new AlphaPayGetKeyRVO();
		String url = ordApiUrl + "/alphaPay/getAlphaPayKey";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayGetKeyRVO.class);
		} catch (RestException re) {
			LOG.error("브랜드페이 키 조회 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("브랜드페이 키 조회 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	@Override
	public Map<String, String> getAlphaPayKeyForMid(String mid) {
		Map<String, String> rvo = new HashMap<>();
		String url = ordApiUrl + "/alphaPay/getAlphaPayKeyForMid";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, mid, RestResponse.class);
			RestResponse restRes = Optional.ofNullable(objectMapper.convertValue(response.getBody(), RestResponse.class)).orElse(new RestResponse());

			rvo = Optional.ofNullable((Map<String, String>) objectMapper.convertValue(restRes.getData(), Map.class)).orElse(new HashMap<>());
		} catch (RestException re) {
			LOG.error("브랜드페이 Mid로 키 조회 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("브랜드페이 Mid로 키 조회 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	@Override
	public AlphaPayCustomerInfoRVO getAlphaPayCtl(AlphaPaySchMemSVO svo) {
		AlphaPayCustomerInfoRVO rvo = new AlphaPayCustomerInfoRVO();
		String url = ordApiUrl + "/alphaPay/getAlphaPayCtl";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayCustomerInfoRVO.class);
		} catch (RestException re) {
			LOG.error("기존알파페이 회원조회 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("기존알파페이 회원조회 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	@Override
	public AlphaPayCstCtlVO getBrandPayCtl(AlphaPayCstCtlVO svo) {
		AlphaPayCstCtlVO rvo = new AlphaPayCstCtlVO();
		String url = ordApiUrl + "/alphaPay/getBrandPayCtl";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = Optional.ofNullable(objectMapper.convertValue(response.getBody(), RestResponse.class)).orElse(new RestResponse());

			rvo = Optional.ofNullable(objectMapper.convertValue(restRes.getData(), AlphaPayCstCtlVO.class)).orElse(new AlphaPayCstCtlVO());
		} catch (RestException re) {
			LOG.error("브랜드페이 회원조회 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("브랜드페이 회원조회 오류 | Exception : {}", e.getMessage());
		}

		return rvo;
	}

	@Override
	public String dupOrderChk(String orderId) {
		String dupYn = "";
		String url = ordApiUrl + "/alphaPay/dupOrderChk";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, orderId, RestResponse.class);
			RestResponse restRes = Optional.ofNullable(objectMapper.convertValue(response.getBody(), RestResponse.class)).orElse(new RestResponse());

			dupYn = Optional.ofNullable(objectMapper.convertValue(restRes.getData(), String.class)).orElse("");
		} catch (RestException re) {
			LOG.error("중복거래체크 오류 | RestException : {}", re.getMessage());
		} catch (Exception e) {
			LOG.error("중복거래체크 오류 | Exception : {}", e.getMessage());
		}

		return dupYn;
	}
}
