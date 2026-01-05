package com.kth.nkshop.emc.cstord.web.service.impl;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import com.kth.nkshop.emtc.domain.ord.ecoupon.TestSendEcouponSVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.encrypt.Sha256AlphaPayEncrypt;
import com.kth.nkshop.emc.common.exception.OrderErrorCodeException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonConstants;
import com.kth.nkshop.emc.common.util.IniPayUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.PgConstants;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.service.OrderPayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliveryPrdSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoSVO;

// import groovy.util.logging.Commons;

@Service("OrdOrderPayServiceImpl")
public class OrderPayServiceImpl implements OrderPayService {

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(OrderSheetServiceImpl.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.OrderPayServiceImpl");

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;
    
    @Value("${alphapay.seed.key}")
    private String g_SEEDKEY;
    
    @Value("${alphapay.seed.iv}")
    private String g_SEEDIV;
    
    @Value("${alphapay.hash.key}")
    private String g_HASHKEY;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public PgMidInfoRVO createTempOrderAndSearchPg(TempOrderSaveSVO svos) throws RestException {
        PgMidInfoRVO result = new PgMidInfoRVO();
        try {
        	svos.setExempYn(SessionUtil.getEmYn()); //임직원 여부.

            if(CodeConstants.ORD_MDA_CD_MOB.equals(svos.getOrdMdaTpCd())) {
            	OrderUtil.setMcLoginInfo(svos);
                if(!svos.getDeliveryList().isEmpty()){
                    for(TempOrderDeliverySVO tempOrderDeliverySVO : svos.getDeliveryList()){
                        OrderUtil.setMcLoginInfo(tempOrderDeliverySVO);
                        if(tempOrderDeliverySVO.getProductList() != null && tempOrderDeliverySVO.getProductList().size() > 0){
                            for(TempOrderDeliveryPrdSVO tempOrderDeliveryPrdSVO : tempOrderDeliverySVO.getProductList()){
                                OrderUtil.setMcLoginInfo(tempOrderDeliveryPrdSVO);
                            }
                        }
                    }
                }
            }else {
            	OrderUtil.setLoginInfo(svos);
                if(!svos.getDeliveryList().isEmpty()){
                    for(TempOrderDeliverySVO tempOrderDeliverySVO : svos.getDeliveryList()){
                        OrderUtil.setLoginInfo(tempOrderDeliverySVO);
                        if(tempOrderDeliverySVO.getProductList() != null && tempOrderDeliverySVO.getProductList().size() > 0){
                            for(TempOrderDeliveryPrdSVO tempOrderDeliveryPrdSVO : tempOrderDeliverySVO.getProductList()){
                                OrderUtil.setLoginInfo(tempOrderDeliveryPrdSVO);
                            }
                        }
                    }
                }
            }

            svos.setIpAddr(StringUtil.getMaskingIp());
            
        	RestResponse<PgMidInfoRVO> restResponse = ((ResponseEntity<RestResponse<PgMidInfoRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/createTempOrderAndSearchPg", svos, RestResponse.class, restUtil.getHeaderWithUserAgent())).getBody();
            
            // KSHOPSR-360 탈퇴고객인경우 로그아웃 처리후 주문에러페이지로 이동
            if (CodeConstants.WITHDRAW_ERR_CD.equals(restResponse.getResultCode())) {
            	throw new OrderErrorCodeException(CodeConstants.WITHDRAW_ERR_CD, restResponse.getResultMessage());
            }
            
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                result = objectMapper.convertValue(restResponse.getData(), PgMidInfoRVO.class);
                
                if (!CommonConstants.ORDER_SHEET_TYPE_C.equals(svos.getOrderSheetType())) {
                	// 알파페이 인경우 signature생성
	                if (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(svos.getPgMidInfoSVO().getPayMnsCtlId())
	                	|| PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(svos.getPgMidInfoSVO().getPayMnsCtlId())) {
	                
	                	this.orderAlphaPayCreateSignature(svos, result);
	                }
                }
            	
            }
            
            if(StringUtil.isNotEmpty(svos.getNonCstNm())) {
            	result.setNonCstNmEuckr(URLEncoder.encode(svos.getNonCstNm(), "EUC-KR"));
            }
            if(StringUtil.isNotEmpty(svos.getPrdNm())) {
            	result.setPrdNmEuckr(URLEncoder.encode(svos.getPrdNm(), "EUC-KR"));
            }
        } catch (OrderErrorCodeException e) {
            throw new RestException(e.getErrorCode(), e.getErrorMsg());
        } catch (ResourceAccessException e) {
            LOG.error("PG 정보 조회 오류 : {}",e);
            orderLog.error("PG 정보 조회 오류 : {}",e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("PG 정보 조회 오류 : {}",e);
            orderLog.error("PG 정보 조회 오류 : {}",e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return result;
    }
    
    
    public void orderAlphaPayCreateSignature(TempOrderSaveSVO tempOrderSaveSVO, PgMidInfoRVO pgMidInfoRVO) throws Exception {
    	PgMidInfoSVO pgSvo = tempOrderSaveSVO.getPgMidInfoSVO();
    	LOG.info(">>>>>>>>pgSVO>:{}, tempOrderSaveSVO:{}", pgSvo.toString() , tempOrderSaveSVO.toString());
    	Map<String, String> alphaMap = new LinkedHashMap<String, String>();
    	String signature = "";
    	String cardQuota = StringUtils.defaultString(Integer.toString(pgSvo.getInttMms()), "00");
		if (cardQuota.length() < 2) {
			cardQuota = String.format("%02d", Integer.parseInt(cardQuota));
		}
		
		String flagPin = "Y";
		String cardCode = pgMidInfoRVO.getCardCode(); 
		if (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(pgSvo.getPayMnsCtlId())) {
			// 10만원 미만이면서 원터치 결제사용이 'Y'인경우 결제비밀번호 입력 없이 진행 
			if (tempOrderSaveSVO.getRlTotalOrdAmt().compareTo(new BigDecimal(100000)) < 0 && CodeConstants.YN_Y.equals(pgSvo.getPrmptPayUseYn())) {
				flagPin = "N";
			}
			
			// 카드코드 변경 (K쇼핑 DB에는 이니시스 NH카드가 41로 저장되어있지만 실제 연동시에는 16으로 전달해야 함)
			if("41".equals(cardCode)) {//NH
				cardCode = "16";
			 } 
		}
		
		// wpayUserKey 암호화 처리 
		if(StringUtil.isNotEmpty(pgSvo.getWpayUserKey())) {
			pgMidInfoRVO.setWpayUserKey(Sha256AlphaPayEncrypt.seedEncrypt(pgSvo.getWpayUserKey(), g_SEEDKEY, g_SEEDIV));
		}
		
		// wpayToken 암호화 처리 
		if(StringUtil.isNotEmpty(pgSvo.getWpayToken())) {
			pgMidInfoRVO.setWpayToken(Sha256AlphaPayEncrypt.seedEncrypt(pgSvo.getWpayToken(), g_SEEDKEY, g_SEEDIV));
		}
		
		pgMidInfoRVO.setPayMethod(PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(pgSvo.getPayMnsCtlId()) ? CodeConstants.ALPHA_PAY_PAY_METHOD_CARD:CodeConstants.ALPHA_PAY_PAY_METHOD_BANK);
		pgMidInfoRVO.setCardCode(cardCode);
		pgMidInfoRVO.setGoodsName(URLEncoder.encode(tempOrderSaveSVO.getDlgPrdNm(),"UTF-8"));
		pgMidInfoRVO.setGoodsPrice(String.valueOf(tempOrderSaveSVO.getRlTotalOrdAmt().intValue()));
		pgMidInfoRVO.setBuyerName(URLEncoder.encode(tempOrderSaveSVO.getNonCstNm(),"UTF-8"));
		pgMidInfoRVO.setBuyerTel(tempOrderSaveSVO.getNonCstPhoneNo());
		pgMidInfoRVO.setCardQuota(cardQuota);
		pgMidInfoRVO.setCardInterest(PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(pgSvo.getPayMnsCtlId()) ? pgSvo.getIntfYn() : "");
		pgMidInfoRVO.setCouponCode("");
		pgMidInfoRVO.setFlagPin(flagPin);
		pgMidInfoRVO.setFlagPinMsg(URLEncoder.encode("","UTF-8"));
		pgMidInfoRVO.setReturnUrl(URLEncoder.encode(pgMidInfoRVO.getReturnUrl(),"UTF-8"));
		
		
    	/*
    	String wpayUserKey = pgMidInfoRVO.getWpayUserKey();
    	String wpayToken = pgMidInfoRVO.getWpayToken();
		String ci = "";
		String payMethod = pgSvo.getPayMnsCtlId() == PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD ? CodeConstants.ALPHA_PAY_PAY_METHOD_CARD:CodeConstants.ALPHA_PAY_PAY_METHOD_BANK;
		String bankCardCode = pgMidInfoRVO.getCardCode();
		String oid = pgMidInfoRVO.getOrdId();
		String goodsName = tempOrderSaveSVO.getDlgPrdNm();
		String goodsPrice = String.valueOf(tempOrderSaveSVO.getRlTotalOrdAmt());
		String buyerName = tempOrderSaveSVO.getNonCstNm();
		String buyerTel = tempOrderSaveSVO.getNonCstPhoneNo();
		String buyerEmail = "";
		String cardInterest =  pgSvo.getPayMnsCtlId() == PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD ? pgSvo.getIntfYn() : "";
		String couponCode = "";
		String flagPin = pgSvo.getPayMnsCtlId() == PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD ? "" : CodeConstants.YN_Y;
		String flagPinMsg = "";
		String returnUrl = pgMidInfoRVO.getReturnUrl();
		*/
		
    	alphaMap.put("mid", pgMidInfoRVO.getMid());
    	alphaMap.put("wpayUserKey", pgMidInfoRVO.getWpayUserKey());
    	alphaMap.put("wpayToken", pgMidInfoRVO.getWpayToken());
    	alphaMap.put("ci", "");
    	alphaMap.put("payMethod", pgMidInfoRVO.getPayMethod());
    	alphaMap.put("bankCardCode", pgMidInfoRVO.getCardCode());
    	alphaMap.put("oid", pgMidInfoRVO.getOrdId());
    	alphaMap.put("goodsName", pgMidInfoRVO.getGoodsName());
    	alphaMap.put("goodsPrice", pgMidInfoRVO.getGoodsPrice());
    	alphaMap.put("buyerName", pgMidInfoRVO.getBuyerName());
    	alphaMap.put("buyerTel", pgMidInfoRVO.getBuyerTel());
    	alphaMap.put("buyerEmail", "");
    	alphaMap.put("cardQuota", pgMidInfoRVO.getCardQuota());
    	alphaMap.put("cardInterest", pgMidInfoRVO.getCardInterest());
    	alphaMap.put("couponCode", pgMidInfoRVO.getCouponCode());
    	alphaMap.put("flagPin", pgMidInfoRVO.getFlagPin());
    	alphaMap.put("flagPinMsg", pgMidInfoRVO.getFlagPinMsg());
    	alphaMap.put("returnUrl", pgMidInfoRVO.getReturnUrl());
    	alphaMap.put("hashKey", g_HASHKEY);
		
		// 위변조 방지체크를 위한 signature 생성
		String srcStr = this.calculateString(alphaMap);
		signature = Sha256AlphaPayEncrypt.encrypteSHA256(srcStr);
		
		pgMidInfoRVO.setSignature(signature);
		LOG.info(">>>>>>>>>>>>>주문 인증 위변조 srcStr:{}, signature:{}", srcStr , signature);
	}
    
    private String calculateString(Map<String, String> parameters) {
        StringBuffer stringToSign = new StringBuffer("");
        Map<String, String> sortedParamMap = new LinkedHashMap<String, String>();
        sortedParamMap.putAll(parameters);
        
        LOG.info(">>>>>>>param:{}", parameters.toString());
        Iterator<Entry<String, String>> pairs = sortedParamMap.entrySet().iterator();

        while(pairs.hasNext()) {
            Map.Entry<String, String> pair = pairs.next();
            stringToSign.append(((String)pair.getKey()).trim());
            stringToSign.append("=");
            stringToSign.append(StringUtil.defaultString(((String)pair.getValue()), ""));
            if (pairs.hasNext()) {
                stringToSign.append("&");
            }
        }

        return stringToSign.toString();
    }

    public Map<String, Object> ecpnTestMmsSend(TestSendEcouponSVO svo) throws RestException {


        Map<String, Object> result = new HashMap<String, Object>();

        try {
            RestResponse<Map<String, Object>> restResponse = ((ResponseEntity<RestResponse<Map<String, Object>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/orderPay/ecpnTestMmsSend", svo, RestResponse.class, restUtil.getHeaderWithUserAgent())).getBody();

            result = objectMapper.convertValue(restResponse.getData(), Map.class);

        } catch(Exception e) {
            // 기본 응답 반환
            result = new HashMap<>();
            result.put("resultCode", "9000");
            result.put("resultMessage", e.getMessage());

        }

        return result;


    }

}
