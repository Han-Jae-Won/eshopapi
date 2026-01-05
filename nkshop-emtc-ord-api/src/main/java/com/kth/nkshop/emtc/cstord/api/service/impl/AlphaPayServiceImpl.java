package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.util.*;

import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.AlphaPayMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.PgMidInfoMapper;
import com.kth.nkshop.emtc.domain.alphaPay.*;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.ord.order.*;
import com.kth.nkshop.emtc.domain.ord.tossPay.TossPayPaymentsRVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.OrderPgRestException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.TempOrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.AddressService;
import com.kth.nkshop.emtc.cstord.api.service.AlphaPayService;
import com.kth.nkshop.emtc.cstord.api.service.MypageAlphaPayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.address.DlvMsgHsrSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.BankMasterRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.BankMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CardMasterRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CardMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

@Service
public class AlphaPayServiceImpl implements AlphaPayService {
	private static final Logger LOG = LoggerFactory.getLogger(AlphaPayServiceImpl.class);

	@Autowired
	private RestUtil restUtil;

	/* Api 호출 URL */
	@Value("${emtc.gateway.url}")
	private String gatewayUrl;

	@Value("${api.display.url}")
	private String apiDspUrl;

	@Autowired
	protected OrderMapper orderMapper;

	@Autowired
	protected AlphaPayMapper alphaPayMapper;

	@Autowired
	private PgMidInfoMapper pgMidInfoMapper;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@Autowired
	private MypageAlphaPayService alphaPayService;

	@Autowired
	private AddressService addressService;

	@Autowired
	private TempOrderMapper tempOrderMapper;


	@Override
	public boolean getQuickPayPossibleYN(TempOrderMastSVO svo, Integer tmpOrdeSeq) throws RestException {
		boolean addrResult = true;

		// K쇼핑 회원체크
		if (StringUtil.isEmpty(svo .getCstId())) {
			return false;
		}

		// 기본배송지 존재(기본배송지가 없으면 최근등록한 배송지순)
		/*CustomerDeliveryAddressSVO customerDeliveryAddressSVO = new CustomerDeliveryAddressSVO();
		customerDeliveryAddressSVO.setCstId(svo.getCstId());

		CustomerDeliveryAddressDetailRVO defualtAddr = addressService.findBasicDeliveryAddressDetail(customerDeliveryAddressSVO);
		if(defualtAddr == null) {
			DlvMsgHsrSVO dlvMsgHsrSVO = new DlvMsgHsrSVO();

			dlvMsgHsrSVO.setCstId(svo.getCstId());

			CustomerDeliveryAddressDetailRVO recentAddr = addressService.findPaymentAddressDetail(dlvMsgHsrSVO);
			if (recentAddr == null) {
				addrResult = false;
			}
		}

		if (!addrResult) {
			return false;
		}*/

		// 퀵결제 대상 주문/상품 가능
		// 상담상품/E쿠폰/해외배송상품/선물하기/환금성상품/제3자정보제공동의필요상품/새벽배송상품 제외
		OrderSheetSVO ssvo = new OrderSheetSVO();
		ssvo.setCstId(svo.getCstId());
		ssvo.setTmpOrdSeq(tmpOrdeSeq);
		List<OrderSheetProductRVO> orderSheetProductList = tempOrderMapper.selectTempOrderList(ssvo);
		if (orderSheetProductList.isEmpty()) {
			return false;
		}

		// 새벽배송 상품 조회
		CommCodeVO ccvo = new CommCodeVO();
		ccvo.setCodeGrpId("OASIS_EMDLV_PRD");
		List<CommCodeVO> oasisPrdList = orderMapper.selectBOCodeInfo(ccvo);

		List<String> prdList = new ArrayList<>();

		for (OrderSheetProductRVO productRVO : orderSheetProductList) {
			//해외배송상품 포함 여부 셋팅
			if (CodeConstants.YN_Y.equals(productRVO.getOssDrctPrchYn())) {
				return false;
			}

			// 환금성 상품
			if (("75".equals(productRVO.getPrdLclsId()) && "01".equals(productRVO.getPrdMclsId())) || "90".equals(productRVO.getPrdLclsId())) {
				return false;
			}
			// 제 3자 정보제공동의 필요상품
			if (StringUtil.isNotEmpty(productRVO.getN3pInfoPrvsClsfCd()) && !"00".equals(productRVO.getN3pInfoPrvsClsfCd())) {
				return false;
			}

			// 알파페이 결제수단 가능여부 체크
			if (CodeConstants.YN_N.equals(productRVO.getGfYn())) {
				prdList.add(productRVO.getDpPrdId());
			}
		}

		// 새벽배송 상품인지 체크
		if (oasisPrdList != null && oasisPrdList.size() > 0) {
			for (CommCodeVO code : oasisPrdList) {

				LOG.info(">>>>>>>새벽배송여부 상품:{}", code.getCode());

				if (prdList.contains(code.getCode())) {
					return false;
				}
			}
		}

		/*ProductPaymentPSSRVO pssRvo = tempOrderMapper.selectProductPssPayment(tmpOrdeSeq);// 결제 가능 수단 리스트
		String inicisPssYN = tempOrderMapper.selectInicisAlphaPayPssYN(); // 알파페이 결제 가능한지 조회(이니시스 장애시 대응)

		// 알파페이 카드 , 알파페이 현금이 있는경우만 퀵결제 가능
		if (pssRvo == null || (CodeConstants.YN_N.equals(pssRvo.getCtlAll()) && CodeConstants.YN_N.equals(pssRvo.getCtlAlphaPayCard())) || CodeConstants.YN_N.equals(inicisPssYN)) {
			return false;
		}*/

		/* 알파페이 결제 가능한지 조회 */
		String alphaPayPssYN = tempOrderMapper.selectAlphaPayPssYN(); // 알파페이 결제 가능한지 조회(알파페이 장애시 대응)
		if (CodeConstants.YN_N.equals(alphaPayPssYN)) {
			return false;
		}

		/* 퀵결제 사용 동의여부 조회 */
		AlphaPayCstCtlVO alphaPayCstCtlSVO = new AlphaPayCstCtlVO();
		alphaPayCstCtlSVO.setCstId(svo.getCstId());
		AlphaPayCstCtlVO alphaPayCstCtlRVO = alphaPayMapper.selectOneAlphaPayCstInfo(alphaPayCstCtlSVO);
		/*String prmptPayUseYn = "N";*/

		if(alphaPayCstCtlRVO != null) {
			String wtwYn = alphaPayCstCtlRVO.getWtwYn();

			if("N".equalsIgnoreCase(wtwYn)) {
				/*prmptPayUseYn = alphaPayCstCtlRVO.getPrmptPayUseYn();

				if(!"Y".equalsIgnoreCase(prmptPayUseYn)) {
					*//* 브랜드페이 퀵결제 사용여부가 Y가 아니라면 퀵결제창 사용불가 *//*
					return false;
				}*/

				/* 알파페이에 카드를 등록하였는지 조회 */
				AlphaPayCommonSVO alphaPayCommonSVO = new AlphaPayCommonSVO();
				alphaPayCommonSVO.setCustomerKey(svo.getCstId());
				AlphaPayMethodRVO alphaPayMethodRVO = this.methodsSecretKey(alphaPayCommonSVO);

				if(alphaPayMethodRVO != null) {
					List<AlphaPayCardRVO> alphaPayCardRVO = alphaPayMethodRVO.getCards();
					List<AlphaPayBankAccountRVO> alphaPayBankAccountRVO = alphaPayMethodRVO.getAccounts();

					if((alphaPayCardRVO == null || alphaPayCardRVO.size() == 0) && (alphaPayBankAccountRVO == null || alphaPayBankAccountRVO.size() == 0)) {
						/* 알파페이에 등록된 결제수단이 하나도 없는 경우 퀵결제창 사용 불가 */
						return false;
					}
				} else {
					return false;
				}
			} else {
				return false;
			}
		} else {
			return false;
		}

		// 단일상품주문만 가능(복수상품 X)
		if (prdList.stream().distinct().count() > 1) {
			return false;
		}

		OrderSheetProductRVO orderSheetProductRVO = orderSheetProductList.get(0);
		if ("Y".equals(orderSheetProductRVO.getEcpnPrdYn()) || CodeConstants.PRD_SP_TP_CD_10.equals(orderSheetProductRVO.getPrdSpTpCd())) {
			return false;
		}

		return true;
	}

	@Override
	public QuickAlphaPayInfoRVO getQuickPayPossibleInfo(TempOrderMastSVO svo) throws RestException {
		QuickAlphaPayInfoRVO quickRVO = new QuickAlphaPayInfoRVO();
		quickRVO.setTempVal(svo);
		String cstId = svo.getCstId();
		String ordMdaTpCd = svo.getOrdMdaTpCd();

		/* 배송지목록 조회 */
		CustomerDeliveryAddressSVO customerDeliveryAddressSVO = new CustomerDeliveryAddressSVO();
		customerDeliveryAddressSVO.setCstId(cstId);
		List<CustomerDeliveryAddressDetailRVO> addrListRVO = alphaPayMapper.selectListQuickPayDlvrAddr(customerDeliveryAddressSVO);

		if(addrListRVO == null || addrListRVO.size() == 0) {
			addrListRVO = new ArrayList<CustomerDeliveryAddressDetailRVO>();
		}

		/* 기본배송지목록 조회 */
		customerDeliveryAddressSVO.setBasicAddrYn("Y");
		CustomerDeliveryAddressDetailRVO defaultAddrRVO = new CustomerDeliveryAddressDetailRVO();
		List<CustomerDeliveryAddressDetailRVO> defaultAddrList = alphaPayMapper.selectListQuickPayDlvrAddr(customerDeliveryAddressSVO);

		if(defaultAddrList != null && defaultAddrList.size() > 0) {
			defaultAddrRVO = defaultAddrList.get(0);
		}

		/* 브랜드페이 결제수단 목록 조회 */
		AlphaPayCommonSVO alphaPayCommonSVO = new AlphaPayCommonSVO();
		alphaPayCommonSVO.setCustomerKey(cstId);
		List<Map<String, Object>> alphaPayMethodList = this.orderByMnsListOrder(alphaPayCommonSVO);

		if(alphaPayMethodList == null || alphaPayMethodList.size() == 0) {
			alphaPayMethodList = new ArrayList<Map<String, Object>>();
		}

		/* 쿠폰목록 조회 */
		OrderSheetSVO orderSheetSVO = new OrderSheetSVO();
		orderSheetSVO.setCstId(cstId);
		orderSheetSVO.setOrdMdaTpCd(ordMdaTpCd);
		List<OrderCouponRVO> orderCouponRVO = tempOrderMapper.getTempOrderCouponList(orderSheetSVO);

		if(orderCouponRVO == null || orderCouponRVO.size() == 0) {
			orderCouponRVO = new ArrayList<OrderCouponRVO>();
		}

		/* 적립금 조회 */
		SavePointSummarySVO savePointSummarySVO = new SavePointSummarySVO();
		savePointSummarySVO.setCustId(cstId);
		SavePointSummaryRVO savePointSummaryRVO = alphaPayMapper.selectOneQuickPaySavePoint(savePointSummarySVO);

		/* 알파포인트 조회 */
		AlphaPointSummarySVO alphaPointSummarySVO = new AlphaPointSummarySVO();
		alphaPointSummarySVO.setCstId(cstId);
		AlphaPointSummaryRVO alphaPointSummaryRVO = alphaPayMapper.selectOneQuickPayAlphaPoint(alphaPointSummarySVO);

		List<Map<String, String>> cardCodeList = alphaPayMapper.getCardCode();

		quickRVO.setCstId(svo.getCstId());
		quickRVO.setQuickPayPssYn(true);
		quickRVO.setAddrList(addrListRVO);
		quickRVO.setDefaultAddr(defaultAddrRVO);
		quickRVO.setAlphaPayMethod(alphaPayMethodList);
		quickRVO.setOrderCoupon(orderCouponRVO);
		quickRVO.setSavePoint(savePointSummaryRVO);
		quickRVO.setAlphaPoint(alphaPointSummaryRVO);
		quickRVO.setCardCodeList(cardCodeList);

		return quickRVO;
	}

	@Override
	public OrderAlphaPayPayInfosRVO getAlphaPayList(AlphaPayPayinfosSVO svo) throws RestException {
		OrderAlphaPayPayInfosRVO rvo = new OrderAlphaPayPayInfosRVO();

		String wpayUserKey = null;

		AlphaPaySchMemSVO memsvo = new AlphaPaySchMemSVO();
		memsvo.setUserId(svo.getCstId());
		AlphaPayCustomerInfoRVO memrvo = alphaPayService.searchAlphaPayUserInfo(memsvo);

		// 알파페이 등록회원이고, 다음에도 사용되도록 체크된 결제수단이 알파페이 인경우
		if(memrvo != null && StringUtil.isNotEmpty(memrvo.getWpayCstKey())) {
			wpayUserKey = memrvo.getWpayCstKey();
			rvo.setPrmptPayUseYn(memrvo.getPrmptPayUseYn()); // 퀵결제 사용여부

			AlphaPayPayinfosSVO paysvo = new AlphaPayPayinfosSVO();
			paysvo.setWpayUserKey(memrvo.getWpayCstKey());
			AlphaPayPayinfosRVO payrvo = alphaPayService.searchPayInfos(paysvo);

			if (payrvo != null && "0000".equals(payrvo.getResultCode())) {
				if (payrvo != null && payrvo.getPayList() != null && !payrvo.getPayList().isEmpty()) {
					for (AlphaPayPayinfoRVO payInfo : payrvo.getPayList()) {
						payInfo.setPayMethod("01".equals(payInfo.getPayMethod()) ? PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD : PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK);

						// 카드/계좌이체 코드값 K쇼핑코드로 변경
						if (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(payInfo.getPayMethod())) { //카드
							String cardCode = payInfo.getBankCardCode();
							if("16".equals(cardCode)) {//NH
								cardCode = "41";
							} else if ("17".equals(cardCode)) { // 하나(외환)카드
								cardCode = "01";
							}


							// K쇼핑 카드코드로 셋팅
							CardMasterSVO cardMasterSVO = new CardMasterSVO();
							cardMasterSVO.setPgCoid("20");
							cardMasterSVO.setPgCoCardCoCdVal(cardCode);

							CardMasterRVO cardMasterRVO = orderMapper.selectCardMaster(cardMasterSVO);
							if(StringUtil.isNotEmpty(cardMasterRVO) && StringUtil.isNotEmpty(cardMasterRVO.getCrcCtlId())){
								payInfo.setKshopBankcardCode(cardMasterRVO.getCrcCtlId());

								String cardName = cardMasterRVO.getCardCoNm() + "카드";
								if ("1".equals(payInfo.getCheckFlg())) {
									cardName += "(체크)";
								}
								payInfo.setKshopCardName(cardName);
							}
						} else if (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(payInfo.getPayMethod())) { //계좌이체
							BankMasterSVO bankMasterSVO = new BankMasterSVO();
							bankMasterSVO.setPgCoid("20");
							bankMasterSVO.setPgCoBnCdVal(payInfo.getBankCardCode());


							// K쇼핑 은행코드로 셋팅
							BankMasterRVO bankMasterRVO = orderMapper.selectBankMaster(bankMasterSVO);
							if(StringUtil.isNotEmpty(bankMasterRVO) && StringUtil.isNotEmpty(bankMasterRVO.getBnId())){
								payInfo.setKshopBankcardCode(bankMasterRVO.getBnId());
								payInfo.setKshopCardName(bankMasterRVO.getBnNm());
							}
						}
					}

					rvo.setPayList(payrvo.getPayList());

		    		/*
					 	카드 정렬 우선순위
						1순위 : 대표결제수단(알파페이 등록된 카드/계좌 중 설정된 1건)
					 	2순위 : 최근 등록한 카드
					 	3순위 : 최근 등록한 계좌 순
					*/

					Collections.sort(rvo.getPayList(), new Comparator<AlphaPayPayinfoRVO>() {
						@Override
						public int compare(AlphaPayPayinfoRVO o1, AlphaPayPayinfoRVO o2) {
							if (CodeConstants.YN_Y.equals(o2.getMajYn())) {
								return 1;
							} else if (CodeConstants.YN_Y.equals(o1.getMajYn())) {
								return -1;
							} else {
								if (Integer.parseInt(o1.getPayMethod()) < Integer.parseInt(o2.getPayMethod())) {
									return -1;
								} else if (Integer.parseInt(o1.getPayMethod()) > Integer.parseInt(o2.getPayMethod())) {
									return 1;
								} else {
									return 0;
								}
							}


						}
					});
				}
			}
		}

		rvo.setWpayUserKey(wpayUserKey);


		return rvo;
	}

	@Override
	public AlphaPayPayReqApplRVO alphaPayResultTrans(AlphaPayTransSVO alphaPayTransSVO) throws RestException {
		AlphaPayPayReqApplRVO alphaPayTransRVO = null;

		try {
			RestResponse<AlphaPayPayReqApplRVO> restResponse = (RestResponse<AlphaPayPayReqApplRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/alphaPay/payreqappl", alphaPayTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				alphaPayTransRVO = objectMapper.convertValue(restResponse.getData(), AlphaPayPayReqApplRVO.class);

				if(CodeConstants.INI_APPROVE_RESULT_CODE_SUCCESS.equals(alphaPayTransRVO.getResultCode())){
					alphaPayTransRVO.setPayState(true);
				}else{
					alphaPayTransRVO.setPayState(false);
				}
				alphaPayTransRVO.setPayMessage(alphaPayTransRVO.getResultMsg());
			} else {
				throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파페이 승인 통신 에러");
			}
		} catch (Exception e) {
			LOG.error("알파페이  승인 오류 : ", e);
			throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
		return alphaPayTransRVO;
	}

	/* 브랜드페이 미동의 약관 조회 */
	@Override
	public List<AlphaPayTermsRVO> terms(AlphaPayTermsSVO svo) {
		List<AlphaPayTermsRVO> rvo = new ArrayList<>();
		String url = gatewayUrl + "/order/alphaPay/terms";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), List.class);
		} catch (RestException re) {
			StackTraceElement[] stes = re.getStackTrace();
			LOG.error("브랜드페이 미동의약관조회 오류 | RestException");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		} catch (Exception e) {
			StackTraceElement[] stes = e.getStackTrace();
			LOG.error("브랜드페이 미동의약관조회 오류 | Exception");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		}

		return rvo;
	}

	/* (06-10 수정전) 브랜드페이 약관동의 및 알파페이 회원가입 */
	/*@Override
	public AlphaPayCstCtlVO termsAgree(AlphaPayAgreeSVO svo) throws RestException {
		AlphaPayCstInfoVO alphaPayCstInfoSVO = new AlphaPayCstInfoVO();
		AlphaPayCstCtlVO alphaPayCstCtlSVO = new AlphaPayCstCtlVO();

		String customerKey = svo.getCustomerKey();

		// 고객정보 조회
		alphaPayCstInfoSVO.setCstId(customerKey);
		AlphaPayCstInfoVO alphaPayCstInfoVO = alphaPayMapper.selectOneCstInfo(alphaPayCstInfoSVO);
		String telno = alphaPayCstInfoVO.getTelno();

		AlphaPayAccessTokenRVO alphaPayAccessTokenRVO = getAccessToken(svo);

		// 알파페이 회원정보 저장
		alphaPayCstCtlSVO.setCstId(customerKey);
		alphaPayCstCtlSVO.setAccsTokenVal(alphaPayAccessTokenRVO.getAccessToken());
		alphaPayCstCtlSVO.setMblTelno(telno);
		alphaPayCstCtlSVO.setInstprId(customerKey);
		alphaPayCstCtlSVO.setMdfprId(customerKey);

		return mergeBrndPayCtl(alphaPayCstCtlSVO);
	}*/

	@Override
	public AlphaPayAccessTokenRVO getAccessToken(AlphaPayAgreeSVO svo) {
		AlphaPayAccessTokenSVO alphaPayAccessTokenSVO = new AlphaPayAccessTokenSVO();
		String customerKey = svo.getCustomerKey();

		/* 브랜드페이 약관동의 (AccessToken 발급을 위한 임시 인증 코드 발급) */
		AlphaPayAgreeRVO alphaPayAgreeRVO = agree(svo);

		/* AccessToken 발급 */
		alphaPayAccessTokenSVO.setCustomerKey(customerKey);
		alphaPayAccessTokenSVO.setGrantType("AuthorizationCode");
		alphaPayAccessTokenSVO.setCode(alphaPayAgreeRVO.getCode());

		return accessToken(alphaPayAccessTokenSVO);
	}

	/* 브랜드페이 약관동의 */
	@Override
	public AlphaPayAgreeRVO agree(AlphaPayAgreeSVO svo) {
		AlphaPayAgreeRVO rvo = new AlphaPayAgreeRVO();

		String url = gatewayUrl + "/order/alphaPay/terms/agree";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayAgreeRVO.class);

		} catch (RestException re) {
			StackTraceElement[] stes = re.getStackTrace();
			LOG.error("브랜드페이 약관동의 오류 | RestException");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		} catch (Exception e) {
			StackTraceElement[] stes = e.getStackTrace();
			LOG.error("브랜드페이 약관동의 오류 | Exception");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		}

		return rvo;
	}

	/* 브랜드페이 AccessToken 발급 */
	@Override
	public AlphaPayAccessTokenRVO accessToken(AlphaPayAccessTokenSVO svo) {
		AlphaPayAccessTokenRVO rvo = new AlphaPayAccessTokenRVO();
		String url = gatewayUrl + "/order/alphaPay/authorizations/accessToken";
		String customerKey = svo.getCustomerKey();
		String mid = svo.getMid();

		if(customerKey == null || "".equals(customerKey)) {
			customerKey = SessionUtil.getCstId();
		}

		if(mid != null && !"".equals(mid)) {
			Map<String, String> shopInfo = alphaPayMapper.getShopInfoForMid(mid);
			String secretKey = shopInfo.get("SECRET_KEY");

			svo.setSecretKey(secretKey);
		}

		svo.setCustomerKey(customerKey);
		svo.setGrantType("AuthorizationCode");

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayAccessTokenRVO.class);
		} catch (RestException re) {
			StackTraceElement[] stes = re.getStackTrace();
			LOG.error("브랜드페이 AccessToken발급 오류 | RestException");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		} catch (Exception e) {
			StackTraceElement[] stes = e.getStackTrace();
			LOG.error("브랜드페이 AccessToken발급 오류 | Exception");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		}

		return rvo;
	}

	/* 알파페이 가입 */
	@Override
	public AlphaPayCstCtlVO mergeBrndPayCtl(AlphaPayCstCtlVO svo) {
		AlphaPayCstCtlVO rvo = new AlphaPayCstCtlVO();

		String customerKey = svo.getCstId();

		/* 알파페이 회원정보 저장 */
		svo.setInstprId(customerKey);
		svo.setMdfprId(customerKey);

		int rstMg = alphaPayMapper.mergeAlphaPayCstInfo(svo);

		if(rstMg > 0) {
			rvo = alphaPayMapper.selectOneAlphaPayCstInfo(svo);
		}

		return rvo;
	}

	/* SecretKey를 이용한 결제수단 조회 */
	@Override
	public AlphaPayMethodRVO methodsSecretKey(AlphaPayCommonSVO svo) {
		AlphaPayMethodRVO methodRVO = new AlphaPayMethodRVO();
		String url = gatewayUrl + "/order/alphaPay/payments/methods/secretKey";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			methodRVO = objectMapper.convertValue(restRes.getData(), AlphaPayMethodRVO.class);
		} catch (RestException re) {
			StackTraceElement[] stes = re.getStackTrace();
			LOG.error("알파페이 결제수단 조회 오류 | RestException");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		} catch (Exception e) {
			StackTraceElement[] stes = e.getStackTrace();
			LOG.error("알파페이 결제수단 조회 오류 | Exception");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		}

		return methodRVO;
	}

	/* 결제승인 */
	public AlphaPayPaymentRVO paymentConfirm(AlphaPayPaymentSVO svo) throws RestException {
		AlphaPayPaymentRVO rvo = new AlphaPayPaymentRVO();
		AlphaPayCstInfoVO alphaPayCstInfoSVO = new AlphaPayCstInfoVO();
		String url = gatewayUrl + "/order/alphaPay/payments/confirm";

		MypageOrderPayRVO pay = new MypageOrderPayRVO();
		pay.setPgCoId("80");
		pay.setMid(svo.getMid());

		String tossShopKey = pgMidInfoMapper.selectShopKey(pay);
		String[] tossShopKeyArr = tossShopKey.split(":");
		String secretKey = tossShopKeyArr[1] + ":";
		svo.setSecretKey("Basic " + Base64.getEncoder().encodeToString(secretKey.getBytes()));

		/* 고객정보 조회 */
		alphaPayCstInfoSVO.setCstId(svo.getCustomerKey());
		AlphaPayCstInfoVO cstVo = alphaPayMapper.selectOneCstInfo(alphaPayCstInfoSVO);
		rvo.setCstId(cstVo.getCstId());
		rvo.setCstNm(cstVo.getCstNm());

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayPaymentRVO.class);
			rvo.setMid(pay.getMid());
			rvo.setMId(pay.getMid());
			if(StringUtils.isEmpty(rvo.getCode()))
				throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파페이 결제 승인 에러");
		}catch (OrderPgRestException e) {
			LOG.error("알파페이 페이 결제 승인 오류 : ", e);
			throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		} catch (Exception e) {
			LOG.error("알파페이 페이 결제 승인 오류 : ", e);
			throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}

		return rvo;
	}

	/* 결제취소 */
	public AlphaPayPaymentRVO paymentCancel(AlphaPayCancleSVO svo) {
		AlphaPayPaymentRVO rvo = new AlphaPayPaymentRVO();
		String url = gatewayUrl + "/order/alphaPay/payments/cancel";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayPaymentRVO.class);
		} catch (RestException re) {
			StackTraceElement[] stes = re.getStackTrace();
			LOG.error("알파페이 결제취소 오류 | RestException");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		} catch (Exception e) {
			StackTraceElement[] stes = e.getStackTrace();
			LOG.error("알파페이 결제취소 오류 | Exception");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		}

		return rvo;
	}

	/* 대표 결제수단 저장 */
	@Override
	public AlphaPayMnsCtlVO mnsSave(AlphaPayMnsCtlVO svo) {
		AlphaPayMnsCtlVO rvo = new AlphaPayMnsCtlVO();
		svo.setInstprId(svo.getCstId());
		svo.setMdfprId(svo.getCstId());
		String prfrExpoYn = svo.getPrfrExpoYn();

		/* 대표결제수단을 신규등록 및 변경하는 경우 (Y인 경우) */
		if ("Y".equals(prfrExpoYn)) {
			alphaPayMapper.mergeAlphaPayMnsInfo(svo);

			/* 등록/변경된 사용자의 대표결제수단 rvo 반환 */
			rvo = alphaPayMapper.selectOneAlphaPayMnsInfo(svo);
		} else {
			/* 대표결제수단을 해지하는 경우 테이블에서 삭제 */
			alphaPayMapper.deleteAlphaPayMnsInfo(svo);

			/* cstId만 담아 rvo 반환 */
			rvo.setCstId(svo.getCstId());
		}

		return rvo;
	}

	/* 대표결제수단 조회 */
	@Override
	public AlphaPayMnsCtlVO mnsInfo(AlphaPayMnsCtlVO svo) {
		AlphaPayMnsCtlVO rvo = alphaPayMapper.selectOneAlphaPayMnsInfo(svo);

		return rvo;
	}

	/* 마이페이지 대표결제수단 상위 정렬 후 반환 */
	@Override
	public AlphaPayMethodRVO orderByMnsList(AlphaPayCommonSVO svo) throws RestException {
		AlphaPayMethodRVO alphaPayMethodRVO = this.methodsSecretKey(svo);
		String cstId = svo.getCustomerKey();

		/* 대표 결제수단 조회 */
		AlphaPayMnsCtlVO alphaPayMnsCtlVO = new AlphaPayMnsCtlVO();
		alphaPayMnsCtlVO.setCstId(cstId);
		AlphaPayMnsCtlVO mns = mnsInfo(alphaPayMnsCtlVO);

		String methodKey = "";
		String prfrExpoYn = "";
		String payMnsClsCd = "";

		// 대표 결제수단이 존재하는 경우
		if (mns != null) {
			methodKey = mns.getPayMnsIdNm();
			prfrExpoYn = mns.getPrfrExpoYn();
			payMnsClsCd = mns.getPayMnsClsCd();
		}

		/* 모든 결제수단 조회 */
		List<AlphaPayCardRVO> alphaPayCardRVO = alphaPayMethodRVO.getCards();
		List<AlphaPayBankAccountRVO> alphaPayBankAccountRVO = alphaPayMethodRVO.getAccounts();

		/* methodType set */
		for (AlphaPayCardRVO payCardRVO : alphaPayCardRVO) {
			payCardRVO.setPayMnsClsCd("C");
		}
		for (AlphaPayBankAccountRVO payAccountRVO : alphaPayBankAccountRVO) {
			payAccountRVO.setPayMnsClsCd("A");
		}

		/* 새 List에 대표결제수단을 상위로 */
		List<AlphaPayCardRVO> cardsVO = new ArrayList<>();
		List<AlphaPayBankAccountRVO> accountVO = new ArrayList<>();

		/* 대표 결제수단이 C인 경우 CARD */
		if ("C".equals(payMnsClsCd)) {
			for (AlphaPayCardRVO payCardRVO : alphaPayCardRVO) {
				if (methodKey.equals(payCardRVO.getMethodKey())) {

					payCardRVO.setPrfrExpoYn(prfrExpoYn);
					cardsVO.add(0, payCardRVO);
				} else {
					cardsVO.add(payCardRVO);
				}
			}

			alphaPayMethodRVO.setCards(cardsVO);

		} else if ("A".equals(payMnsClsCd)) {
			/* 대표 결제수단이 A인 경우 ACCOUNT */
			for (AlphaPayBankAccountRVO payAccountRVO : alphaPayBankAccountRVO) {
				if (methodKey.equals(payAccountRVO.getMethodKey())) {

					payAccountRVO.setPrfrExpoYn(prfrExpoYn);
					accountVO.add(0, payAccountRVO);
				} else {
					accountVO.add(payAccountRVO);
				}
			}

			alphaPayMethodRVO.setAccounts(accountVO);
		}

		return alphaPayMethodRVO;
	}

	/* 주문서 대표결제수단 상위 정렬 후 반환 */
	@Override
	public List<Map<String, Object>> orderByMnsListOrder(AlphaPayCommonSVO svo) {
		List<Map<String, Object>> list = new ArrayList<>();
		String alphaPayPssYN = tempOrderMapper.selectAlphaPayPssYN();

		if("Y".equalsIgnoreCase(alphaPayPssYN)) {
			/* 등록 결제수단 목록 조회 */
			AlphaPayMethodRVO alphaPayMethodRVO = this.methodsSecretKey(svo);
			String cstId = svo.getCustomerKey();
			String payMnsIdNm = "";

			/* 알파페이 사용자 정보 조회 */
			AlphaPayCstCtlVO cstCtlSVO = new AlphaPayCstCtlVO();
			cstCtlSVO.setCstId(cstId);
			AlphaPayCstCtlVO cstCtlRVO = alphaPayMapper.selectOneAlphaPayCstInfo(cstCtlSVO);
			String cashRcpIseYn = "";
			String cashRcpIseUpurTpCd = "";
			String mblTelno = "";
			String brno = "";

			/* 현금영수증 발급 유형에 따른 저장정보 분류 */
			if(cstCtlRVO != null) {
				cashRcpIseYn = cstCtlRVO.getCashRcpIseYn();
				cashRcpIseUpurTpCd = cstCtlRVO.getCashRcpIseUpurTpCd();

				if("1".equals(cashRcpIseUpurTpCd)) {
					/* 소득공제 : 휴대폰번호 */
					mblTelno = cstCtlRVO.getMblTelno();
				} else if("2".equals(cashRcpIseUpurTpCd)) {
					/* 지출증빙 : 사업자번호 */
					brno = cstCtlRVO.getBrno();
				}
			}

			/* 대표 결제수단 조회 */
			AlphaPayMnsCtlVO alphaPayMnsCtlVO = new AlphaPayMnsCtlVO();
			alphaPayMnsCtlVO.setCstId(cstId);
			AlphaPayMnsCtlVO mns = mnsInfo(alphaPayMnsCtlVO);

			/* 대표결제수단이 존재하는 경우 대표결제수단의 id 추출 */
			if(mns != null) {
				payMnsIdNm = mns.getPayMnsIdNm();
			}

			/* 결제수단 목록 추출 */
			List<AlphaPayCardRVO> alphaPayCardRVO = new ArrayList<>();
			List<AlphaPayBankAccountRVO> alphaPayBankAccountRVO = new ArrayList<>();

			if(alphaPayMethodRVO != null) {
				alphaPayCardRVO = alphaPayMethodRVO.getCards();
				alphaPayBankAccountRVO = alphaPayMethodRVO.getAccounts();
			}

			/* 카드혜택 조회 */
			AlphaPayCardPromotionRVO promotion = this.promotionCards(svo);
			/* 할인정보 */
			List<AlphaPayDiscountCardsVO> discountCards = new ArrayList<>();
			/* 무이자할부정보 */
			List<AlphaPayInterestFreeCardsVO> interestFreeCards = new ArrayList<>();
			/* 카드포인트정보 */
			List<AlphaPayPointCardsVO> pointCards = new ArrayList<>();
			/* 카드 마스터 코드 정보 */
			List<Map<String, String>> cardCodeList = alphaPayMapper.getCardCode();
			/* 카드 마스터 코드 정보 */
			List<Map<String, String>> bankCodeList = alphaPayMapper.getBankCode();

			if(promotion != null) {
				discountCards = promotion.getDiscountCards();
				interestFreeCards = promotion.getInterestFreeCards();
				pointCards = promotion.getPointCards();
			}

			if(alphaPayCardRVO != null && alphaPayCardRVO.size() > 0) {
				/* 결제수단 : 카드 */
				for(AlphaPayCardRVO rvo : alphaPayCardRVO) {
					Map<String, Object> map = new HashMap<>();
					String id = rvo.getId();
					String methodKey = rvo.getMethodKey();
					String alias = rvo.getAlias();
					String cardName = rvo.getCardName();
					String cardNumber = rvo.getCardNumber();
					String issuerCode = rvo.getIssuerCode();
					String acquirerCode = rvo.getAcquirerCode();
					String ownerType = rvo.getOwnerType();
					String cardType = rvo.getCardType();
					int installmentMinimumAmount = rvo.getInstallmentMinimumAmount();
					String registeredAt = rvo.getRegisteredAt();
					String status = rvo.getStatus();
					String icon = rvo.getIcon();
					String iconUrl = rvo.getIconUrl();
					String cardImgUrl = rvo.getCardImgUrl();
					AlphaPayColorVO color = rvo.getColor();

					map.put("id", id);
					map.put("methodKey", methodKey);
					map.put("alias", alias);
					map.put("cardName", cardName);
					map.put("cardNumber", cardNumber);
					map.put("issuerCode", issuerCode);
					map.put("acquirerCode", acquirerCode);
					map.put("ownerType", ownerType);
					map.put("cardType", cardType);
					map.put("installmentMinimumAmount", installmentMinimumAmount);
					map.put("registeredAt", registeredAt);
					map.put("status", status);
					map.put("icon", icon);
					map.put("iconUrl", iconUrl);
					map.put("cardImgUrl", cardImgUrl);
					map.put("color", color);
					map.put("payMnsClsCd", "C");

					if("신용".equals(cardType)) {
						/* 카드할인 정보 */
						if(discountCards != null && discountCards.size() > 0) {
							for(AlphaPayDiscountCardsVO vo : discountCards) {
								String discountCardCode = vo.getCompanyCode();
								if(acquirerCode.equals(discountCardCode)) {
									map.put("discountInfo", vo);
								}
							}
						}

						/* 무이자할부 정보 */
						if(interestFreeCards != null && interestFreeCards.size() > 0) {
							for(AlphaPayInterestFreeCardsVO vo : interestFreeCards) {
								String interestFreeCardCode = vo.getCompanyCode();
								if(acquirerCode.equals(interestFreeCardCode)) {
									map.put("interestFreeInfo", vo);
								}
							}
						}

						/* 카드포인트 정보 */
						if(pointCards != null && pointCards.size() > 0) {
							for(AlphaPayPointCardsVO vo : pointCards) {
								String pointCardCode = vo.getCompanyCode();
								if(acquirerCode.equals(pointCardCode)) {
									map.put("pointInfo", vo);
								}
							}
						}
					}

					/* 카드 마스터 코드 */
					if(cardCodeList != null && cardCodeList.size() > 0) {
						for(Map<String, String> cardCode : cardCodeList) {
							String crcCtlId = cardCode.get("CRC_CTL_ID");
							String pgCoCardCoCdVal = cardCode.get("PG_CO_CARD_CO_CD_VAL");

							if(acquirerCode.equals(pgCoCardCoCdVal)) {
								map.put("crcCtlId", crcCtlId);
							}
							
							// 우리독자카드 대응 
							if ("W1".equals(acquirerCode)) {
								map.put("crcCtlId", "033");
							}
						}
					}

					/* 대표결제수단 추가 */
					if(payMnsIdNm.equals(methodKey)) {
						map.put("prfrExpoYn", "Y");
						list.add(0, map);
					} else {
						map.put("prfrExpoYn", "N");
						list.add(map);
					}
				}
			}

			if(alphaPayBankAccountRVO != null && alphaPayBankAccountRVO.size() > 0) {
				/* 결제수단 : 계좌 */
				for(AlphaPayBankAccountRVO rvo : alphaPayBankAccountRVO) {
					Map<String, Object> map = new HashMap<>();
					String id = rvo.getId();
					String methodKey = rvo.getMethodKey();
					String accountName  = rvo.getAccountName();
					String accountNumber  = rvo.getAccountNumber();
					String alias = rvo.getAlias();
					String bankCode  = rvo.getBankCode();
					String icon = rvo.getIcon();
					String iconUrl = rvo.getIconUrl();
					String registeredAt = rvo.getRegisteredAt();
					String status = rvo.getStatus();
					AlphaPayColorVO color = rvo.getColor();

					map.put("id", id);
					map.put("methodKey", methodKey);
					map.put("alias", alias);
					map.put("accountName", accountName);
					map.put("accountNumber", accountNumber);
					map.put("bankCode", bankCode);
					map.put("icon", icon);
					map.put("iconUrl", iconUrl);
					map.put("registeredAt", registeredAt);
					map.put("status", status);
					map.put("color", color);
					map.put("payMnsClsCd", "A");
					map.put("cashRcpIseYn", cashRcpIseYn);
					map.put("cashRcpIseUpurTpCd", cashRcpIseUpurTpCd);
					map.put("mblTelno", mblTelno);
					map.put("brno", brno);

					/* 계좌 마스터 코드 */
					if(bankCodeList != null && bankCodeList.size() > 0) {
						for(Map<String, String> bankCodeInfo : bankCodeList) {
							String bnId = bankCodeInfo.get("BN_ID");
							String pgCoBnCdVal = bankCodeInfo.get("PG_CO_BN_CD_VAL");

							if(bankCode.equals(pgCoBnCdVal)) {
								map.put("bnId", bnId);
							}
						}
					}

					/* 대표결제수단 추가 */
					if(payMnsIdNm.equals(methodKey)) {
						map.put("prfrExpoYn", "Y");
						list.add(0, map);
					} else {
						map.put("prfrExpoYn", "N");
						list.add(map);
					}
				}
			}
		}

		return list;
	}

	/* 원터치 결제 사용 여부 변경 */
	@Override
	public AlphaPayCstCtlVO toggleOneTouchPay(AlphaPayCstCtlVO svo) {
		AlphaPayCstCtlVO rvo = new AlphaPayCstCtlVO();
		svo.setMdfprId(svo.getCstId());

		int rstMg = alphaPayMapper.updatePrmptPayUseYn(svo);

		if (rstMg > 0) {
			rvo = alphaPayMapper.selectOneAlphaPayCstInfo(svo);
		}

		return rvo;
	}

	/* 생체인증 사용 여부 변경 */
	@Override
	public AlphaPayCstCtlVO bioCrtfUseYn(AlphaPayCstCtlVO svo) {
		AlphaPayCstCtlVO rvo = new AlphaPayCstCtlVO();
		svo.setMdfprId(svo.getCstId());

		int rstMg = alphaPayMapper.updateBioCrtfUseYn(svo);

		if (rstMg > 0) {
			rvo = alphaPayMapper.selectOneAlphaPayCstInfo(svo);
		}

		return rvo;
	}

	/* 회원 탈퇴 처리 */
	@Override
	public AlphaPayWithdrawRVO customerRemove(AlphaPayCommonSVO svo) {
		/* AccessToken 발급 */
		String cstId = svo.getCustomerKey();
		String[] scope = {"REGISTER"};
		String[] termsId = {"1","2","3","4"};

		AlphaPayAgreeSVO alphaPayAgreeSVO = new AlphaPayAgreeSVO();
		alphaPayAgreeSVO.setCustomerKey(cstId);
		alphaPayAgreeSVO.setScope(Arrays.asList(scope));
		alphaPayAgreeSVO.setTermsId(Arrays.asList(termsId));
		AlphaPayAccessTokenRVO alphaPayAccessTokenRVO = getAccessToken(alphaPayAgreeSVO);

		/* AccessToken svo Setting */
		svo.setAccessToken(alphaPayAccessTokenRVO.getAccessToken());

		AlphaPayWithdrawRVO rvo = new AlphaPayWithdrawRVO();
		String url = gatewayUrl + "/order/alphaPay/customers/remove";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayWithdrawRVO.class);

			// 브랜드페이 회원 탈퇴 성공 시 알파페이 테이블 업데이트 및 대표결제수단 삭제
			if (rvo.isSuccess()) {
				AlphaPayCstCtlVO alphaPayCstCtlSVO = new AlphaPayCstCtlVO();
				AlphaPayMnsCtlVO alphaPayMnsCtlSVO = new AlphaPayMnsCtlVO();

				alphaPayCstCtlSVO.setCstId(cstId);
				alphaPayMnsCtlSVO.setCstId(cstId);
				alphaPayMapper.updateAlphaPayCstInfo(alphaPayCstCtlSVO);
				alphaPayMapper.deleteAlphaPayMnsInfo(alphaPayMnsCtlSVO);
			}
		} catch (RestException re) {
			StackTraceElement[] stes = re.getStackTrace();
			LOG.error("브랜드페이 회원 탈퇴처리 오류 | RestException");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		} catch (Exception e) {
			StackTraceElement[] stes = e.getStackTrace();
			LOG.error("브랜드페이 회원 탈퇴처리 오류 | Exception");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		}

		return rvo;
	}

	/* 카드 결제수단 삭제 */
	@Override
	public AlphaPayCardRVO cardRemove(AlphaPayCommonSVO svo) {
		AlphaPayMnsCtlVO alphaPayMnsCtlSVO = new AlphaPayMnsCtlVO();
		String cstId = svo.getCustomerKey();

		/* 대표 결제수단 조회 */
		alphaPayMnsCtlSVO.setCstId(cstId);
		AlphaPayMnsCtlVO mns = alphaPayMapper.selectOneAlphaPayMnsInfo(alphaPayMnsCtlSVO);

		/* 삭제하려는 결제수단의 methodKey와 대표결제수단의 methodKey가 같은 경우 */
		if (mns != null && svo.getMethodKey().equals(mns.getPayMnsIdNm())) {
			// 대표 결제수단 삭제
			alphaPayMapper.deleteAlphaPayMnsInfo(alphaPayMnsCtlSVO);
		}

		/* AccessToken 발급 */
		String[] scope = {"REGISTER"};
		String[] termsId = {"1","2","3","4"};

		AlphaPayAgreeSVO alphaPayAgreeSVO = new AlphaPayAgreeSVO();
		alphaPayAgreeSVO.setCustomerKey(cstId);
		alphaPayAgreeSVO.setScope(Arrays.asList(scope));
		alphaPayAgreeSVO.setTermsId(Arrays.asList(termsId));
		AlphaPayAccessTokenRVO alphaPayAccessTokenRVO = getAccessToken(alphaPayAgreeSVO);

		/* AccessToken svo Setting */
		svo.setAccessToken(alphaPayAccessTokenRVO.getAccessToken());

		/* 브랜드페이 해당 카드 결제수단 삭제 */
		AlphaPayCardRVO rvo = new AlphaPayCardRVO();
		String url = gatewayUrl + "/order/alphaPay/payments/methods/card/remove";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayCardRVO.class);
		} catch (RestException re) {
			StackTraceElement[] stes = re.getStackTrace();
			LOG.error("카드 삭제처리 오류 | RestException");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		} catch (Exception e) {
			StackTraceElement[] stes = e.getStackTrace();
			LOG.error("카드 삭제처리 오류 | Exception");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		}

		return rvo;
	}

	/* 계좌 결제수단 삭제 */
	@Override
	public AlphaPayBankAccountRVO accountRemove(AlphaPayCommonSVO svo) {
		AlphaPayMnsCtlVO alphaPayMnsCtlSVO = new AlphaPayMnsCtlVO();
		String cstId = svo.getCustomerKey();

		/* 대표 결제수단 조회 */
		alphaPayMnsCtlSVO.setCstId(cstId);
		AlphaPayMnsCtlVO mns = alphaPayMapper.selectOneAlphaPayMnsInfo(alphaPayMnsCtlSVO);

		/* 삭제하려는 결제수단의 methodKey와 대표결제수단의 methodKey가 같은 경우 */
		if (mns != null && svo.getMethodKey().equals(mns.getPayMnsIdNm())) {
			// 대표 결제수단 삭제
			alphaPayMapper.deleteAlphaPayMnsInfo(alphaPayMnsCtlSVO);
		}

		/* AccessToken 발급 */
		String[] scope = {"REGISTER"};
		String[] termsId = {"1","2","3","4"};

		AlphaPayAgreeSVO alphaPayAgreeSVO = new AlphaPayAgreeSVO();
		alphaPayAgreeSVO.setCustomerKey(cstId);
		alphaPayAgreeSVO.setScope(Arrays.asList(scope));
		alphaPayAgreeSVO.setTermsId(Arrays.asList(termsId));
		AlphaPayAccessTokenRVO alphaPayAccessTokenRVO = getAccessToken(alphaPayAgreeSVO);

		/* AccessToken svo Setting */
		svo.setAccessToken(alphaPayAccessTokenRVO.getAccessToken());

		/* 브랜드페이 해당 계좌 결제수단 삭제 */
		AlphaPayBankAccountRVO rvo = new AlphaPayBankAccountRVO();
		String url = gatewayUrl + "/order/alphaPay/payments/methods/account/remove";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayBankAccountRVO.class);
		} catch (RestException re) {
			StackTraceElement[] stes = re.getStackTrace();
			LOG.error("계좌 삭제처리 오류 | RestException");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		} catch (Exception e) {
			StackTraceElement[] stes = e.getStackTrace();
			LOG.error("계좌 삭제처리 오류 | Exception");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		}

		return rvo;
	}

	/* 카드 혜택 조회 */
	@Override
	public AlphaPayCardPromotionRVO promotionCards(AlphaPayCommonSVO svo) {
		AlphaPayCardPromotionRVO rvo = new AlphaPayCardPromotionRVO();
		String url = gatewayUrl + "/order/alphaPay/promotions/card";

		try {
			ResponseEntity response = restUtil.sendPOSTRestFul(url, svo, RestResponse.class);
			RestResponse restRes = objectMapper.convertValue(response.getBody(), RestResponse.class);

			rvo = objectMapper.convertValue(restRes.getData(), AlphaPayCardPromotionRVO.class);
		} catch (RestException re) {
			StackTraceElement[] stes = re.getStackTrace();
			LOG.error("카드혜택 조회 오류 | RestException");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		} catch (Exception e) {
			StackTraceElement[] stes = e.getStackTrace();
			LOG.error("카드혜택 조회 오류 | Exception");
			for(StackTraceElement str : stes) {
				LOG.error(StringUtil.defaultString(str));
			};
		}

		return rvo;
	}

	/* 현금영수증 발급 설정 */
	@Override
	public AlphaPayCstCtlVO saveCashReceipt(AlphaPayCstCtlVO svo) {
		AlphaPayCstCtlVO rvo = new AlphaPayCstCtlVO();
		svo.setMdfprId(svo.getCstId());

		String cashRcpIseYn = svo.getCashRcpIseYn();
		String telNo = svo.getMblTelno();
		
		if ("Y".equals(cashRcpIseYn) && StringUtil.isNotEmpty(telNo) && "1".equals(svo.getCashRcpIseUpurTpCd()) && telNo.contains("*")) {
        	// KSHOPSR-16601 알파페이 > 현금영수증 소득공제인데 휴대폰번호에 마스킹 되어있으면 기존 정보 조회 
			AlphaPayCstCtlVO cstInfo = alphaPayMapper.selectOneAlphaPayCstInfo(svo);
			svo.setMblTelno(cstInfo.getMblTelno());
		}
		
		// 현금영수증 발급 설정 취소
		if ( "N".equals(cashRcpIseYn) && "".equals(telNo)) {
			// 고객 정보 조회
			AlphaPayCstInfoVO userSVO = new AlphaPayCstInfoVO();
			userSVO.setCstId(svo.getCstId());
			AlphaPayCstInfoVO userInfo = alphaPayMapper.selectOneCstInfo(userSVO);

			// 고객 정보(??telNo를 조회를 안하는데..뭐징..)
			telNo = userInfo.getTelno();
			svo.setMblTelno(telNo);
		}

		int rstMg = alphaPayMapper.updateCashReceipt(svo);

		if(rstMg > 0) {
			rvo = alphaPayMapper.selectOneAlphaPayCstInfo(svo);
		}

		return rvo;
	}

	/* 알파페이 키 조회 */
	@Override
	public AlphaPayGetKeyRVO getAlphaPayKey(AlphaPayGetKeySVO svo) {
		return alphaPayMapper.getAlphaPayKey(svo);
	}

	/* 알파페이 키 조회 */
	@Override
	public Map<String, String> getAlphaPayKeyForMid(String mid) {
		return alphaPayMapper.getShopInfoForMid(mid);
	}

	/* 기존 알파페이 회원 조회 */
	@Override
	public AlphaPayCustomerInfoRVO getAlphaPayCtl(AlphaPaySchMemSVO svo) {
		AlphaPayCustomerInfoRVO rvo = null;
		String alphaPayPssYN = tempOrderMapper.selectAlphaPayPssYN();

		if("Y".equals(alphaPayPssYN)) {
			rvo = alphaPayMapper.getAlphaPayCtl(svo);
		}

		// rvo가 null인 경우 cstId만 담아서 rvo 반환
		if (rvo == null) {
			rvo = new AlphaPayCustomerInfoRVO();

			rvo.setCstId(svo.getUserId());
			rvo.setWtwYn("Y");
		}

		return rvo;
	}

	/* 브랜드페이 회원 조회 */
	@Override
	public AlphaPayCstCtlVO getBrandPayCtl(AlphaPayCstCtlVO svo) {
		String alphaPayPssYN = tempOrderMapper.selectAlphaPayPssYN();
		AlphaPayCstCtlVO rvo = null;

		if("Y".equals(alphaPayPssYN)) {
			rvo = alphaPayMapper.selectOneAlphaPayCstInfo(svo);
		}

		if (rvo == null) {
			rvo = new AlphaPayCstCtlVO();

			rvo.setCstId(svo.getCstId());
			rvo.setWtwYn("Y");
			rvo.setClusAgrmYn("N");
		}

		return rvo;
	}

	/* 알파페이 장애여부 조회 */
	@Override
	public String getAlphaPayPssYN(String svo) {
		String rvo = tempOrderMapper.selectAlphaPayPssYN();

		if (rvo == null) {
			rvo = "Y";
		}

		return rvo;
	}

	/* 알파페이 중복거래체크 */
	@Override
	public String dupOrderChk(String orderId) {
		String result = "Y";
		Map<String, String> rvo = tempOrderMapper.selectDupOrderYn(orderId);

		if (rvo == null) {
			result = "N";
		} else {
			LOG.info("### rvo : {}", rvo);
			String ordId = rvo.get("ORD_ID");
			String ordSeq = rvo.get("ORD_SEQ");
			String ordStsCd = rvo.get("ORD_STS_CD");

			LOG.info("### ordId : {}", ordId);
			LOG.info("### ordSeq : {}", ordSeq);
			LOG.info("### ordStsCd : {}", ordStsCd);
		}

		return result;
	}
}
