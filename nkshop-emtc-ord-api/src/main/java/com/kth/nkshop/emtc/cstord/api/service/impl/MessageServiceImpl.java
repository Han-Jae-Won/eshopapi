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

package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import com.kth.nkshop.emc.common.util.*;

import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageECouponDateSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMessageSendCallBackRVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.CustomerMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MessageMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderPayMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.StockMapper;
import com.kth.nkshop.emtc.cstord.api.service.CodeService;
import com.kth.nkshop.emtc.cstord.api.service.MessageService;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerReceptionRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerReceptionSVO;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendRVO;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendSVO;
import com.kth.nkshop.emtc.domain.cst.message.SMSTemplateRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDlvRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.DlvCsHolidayMessageRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDiscountSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderPaySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderProductSVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderInfoRVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentPrdListRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StkoDlvArrDateSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockFunCallSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2018. 12. 27.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 27.    pecman        최초작성
 *      </pre>
 */
@Service
public class MessageServiceImpl implements MessageService{
	
	private static final Logger LOG = LoggerFactory.getLogger(MessageServiceImpl.class);
	
	/* Api 호출 URL */
    @Value("${api.bo.url}")
    private String boApiUrl;
    
    @Value("${order.detail.url}")
    private String orderDetailUrl;
    
    @Value("${mypage.url}")
    private String mypageUrl;

	@Value("${product.url}")
	private String productUrl;
    
    @Autowired
    protected Aes256Cipher aes256Cipher;
    
	@Autowired
    private RestUtil restUtil;
	
	@Autowired
    private CustomerMapper customerMapper;
	
	@Autowired
	private MessageMapper messageMapper;
	
	@Autowired
    protected StockMapper stockMapper;
	
	@Autowired
	private OrderPayMapper orderPayMapper;
	
	@Autowired
	private CodeService codeService;
	
	@Autowired
	private RestTemplate restTemplate;

	private final ObjectMapper objectMapper = new ObjectMapper();
	
	@Override
    @SuppressWarnings({"unchecked"})
    public SMSSendRVO sendSms(SMSSendSVO<?> smsSVO) throws RestException{
		
		Map<String, Object> msgTmplSendParamMap   =   new HashMap<String, Object>();
		Map<Object, Object> resultMap             =   new HashMap<>();

		String smsKnd = smsSVO.getSmsKnd();
		String ordId = "";
		String custPhoneNo = "";    // 고객 전화번호 세팅을 위해 추가 2021-02-26 by Andrew Kim
		
		CustomerReceptionSVO customerSVO = new CustomerReceptionSVO();
		customerSVO.setCstId(smsSVO.getCustId());
		CustomerReceptionRVO customerRVO = customerMapper.getCustomerReceptionForMessage(customerSVO);
		
		// 기본배송지 전화번호가 있을 경우 orderMasterSVO의 고객 전화번호를 기본배송지 전화번호로 세팅 처리, 고객의 전화번호가 아닌 다른 전화번호로 발송되는 오류 대응 처리 2021-02-26 by Andrew Kim
		if(null != customerRVO) {
			if(null != customerRVO.getPhoneNo() && !"".equals(customerRVO.getPhoneNo()) && 0 < customerRVO.getPhoneNo().length()) {
				custPhoneNo = customerRVO.getPhoneNo();
			}
		}
		
		//ORD_INFO_RCV_TP_CD 0:수신거부 1:알림톡 수신허용 2:SMS수신허용
		// KSHOPSR-2205 선물하기 (선물하기 보내는사람이 수신거부여도 선물 받는사람에게는 전달해야 함)
		if(!"0".equals(customerRVO.getOrdInfoRcvTpCd()) || (StringUtil.isNotEmpty(smsSVO.getPresentSendYN()) && "Y".equals(smsSVO.getPresentSendYN())) || (StringUtil.isNotEmpty(customerRVO.getAdSmsRcvYn()) && "Y".equals(customerRVO.getAdSmsRcvYn()) && "all_mkt".equalsIgnoreCase(smsKnd))) {
			
			// 선물받는사람은 무조건 알림톡으로 전송되게 처리
			// 마케팅 알림의 경우 문자로 전송하기 위한 처리 추가
			if(!"all_mkt".equalsIgnoreCase(smsKnd) && ("1".equals(customerRVO.getOrdInfoRcvTpCd()) || (StringUtil.isNotEmpty(smsSVO.getPresentSendYN()) && "Y".equals(smsSVO.getPresentSendYN())))) {
				msgTmplSendParamMap.put("BSC_SN_TP_CD", "01");
				customerRVO.setOrdInfoRcvTpCd("1");
			}else {
				msgTmplSendParamMap.put("BSC_SN_TP_CD", "00");
				customerRVO.setOrdInfoRcvTpCd("2");
			}
			
			// 페이북 주문인경우 무조건 SMS으로 전송되게 처리 
			if (CodeConstants.YN_Y.equals(customerRVO.getPayboocYn())) {
				msgTmplSendParamMap.put("BSC_SN_TP_CD", "00");
				customerRVO.setOrdInfoRcvTpCd("2");
			}
			
			if("order_complete".equals(smsKnd)) {
				/**
				   --211
				   
				    안녕하세요 $DATA15$ 고객님!
                    주문해주신 상품의 결제가 완료되었습니다.
                    곧 상품을 빠르고 안전하게 배송해 드릴께요.
                    조금만 기다려 주세요^^
                    
                    ▶주문일자 : $DATA12$
                    ▶상품명 : $DATA2$
                    ▶결제금액 : $DATA3$
                    ▶배송지 : $DATA4$
                    
                    주문내역조회
                    https://m.kshop.co.kr/mypage/main
				   
				    안녕하세요 $DATA15$ 고객님!
                    주문해주신 상품의 결제가 완료되었습니다.
                    곧 상품을 빠르고 안전하게 배송해 드릴께요.
                    조금만 기다려 주세요^^
                    
                    ▶주문일자 : $DATA12$
                    ▶상품명 : $DATA2$
                    ▶결제금액 : $DATA3$
                    ▶배송지 : $DATA4$
                    
                    --212
                    
                    안녕하세요 $DATA15$ 고객님!
                    주문해주신 상품의 결제가 완료되었습니다.
                    곧 상품을 빠르고 안전하게 배송해 드릴께요.
                    조금만 기다려 주세요^^
                    
                    ▶주문일자 : $DATA12$
                    ▶상품명 : $DATA2$
                    ▶결제금액 : $DATA3$
                    ▶배송지 : $DATA4$
                    ▶배송예정일 : $DATA5$
                    
                    주문내역조회
                    https://m.kshop.co.kr/mypage/main
                    
                    
                    안녕하세요 $DATA15$ 고객님!
                    주문해주신 상품의 결제가 완료되었습니다.
                    곧 상품을 빠르고 안전하게 배송해 드릴께요.
                    조금만 기다려 주세요^^
                    
                    ▶주문일자 : $DATA12$
                    ▶상품명 : $DATA2$
                    ▶결제금액 : $DATA3$
                    ▶배송지 : $DATA4$
                    ▶배송예정일 : $DATA5$
                    
                    --218
                    안녕하세요 $DATA15$ 고객님!
                    고객님의 주문이 접수 완료되었습니다. 
                    바쁘시더라도 아래 계좌로 입금해 주시면 좋은 상품으로 
                    배송해 드리겠습니다^^ 
                    
                    ▶주문일자 : $DATA12$
                    ▶상품명 : $DATA2$
                    ▶은행명 : $DATA6$
                    ▶계좌번호 : $DATA7$
                    ▶입금금액 : $DATA8$
                    ▶입금기한 : $DATA9$
                    
                    주문내역조회
                    http://m.kshop.co.kr/mypage/main
                    
                    
                    
                    안녕하세요 $DATA15$ 고객님!
                    고객님의 주문이 접수 완료되었습니다. 
                    바쁘시더라도 아래 계좌로 입금해 주시면 좋은 상품으로 
                    배송해 드리겠습니다^^ 
                    
                    ▶주문일자 : $DATA12$
                    ▶상품명 : $DATA2$
                    ▶은행명 : $DATA6$
                    ▶계좌번호 : $DATA7$
                    ▶입금금액 : $DATA8$
                    ▶입금기한 : $DATA9$
                    
                    
                    // 설치/배송 상품
                   	안녕하세요 $DATA15$ 고객님!
					주문해주신 상품의 결제가 완료되었습니다.
					전문상담사가 연락드려 설치(배송) 관련 안내 예정입니다.
					조금만 기다려 주세요^^
					
					▶주문일자 : $DATA12$
					▶해피콜 : 3~5일 내 전화드려 희망설치일 협의 예정
					▶설치예정일 : 해피콜 시 협의된 희망설치일 (영업일 기준 최대 $DATA22$일 이내 설치 완료예정)
					▶상품명 : $DATA2$
					▶결제금액 : $DATA3$
					▶배송지 : $DATA4$
					
					주문내역조회
					http://me2.do/xi5l6E1P
					
					-- 853
					안녕하세요 $DATA15$ 고객님!
					주문해주신 상품의 결제가 완료되었습니다.
					곧 상품을 빠르고 안전하게 배송해 드릴께요.
					조금만 기다려 주세요^^
					▶주문일자 : $DATA12$
					▶상품명 : $DATA2$
					▶결제금액 : $DATA3$
					▶배송지 : $DATA4$
					▶배송예정일 : $DATA5$
					▶사은품 : $DATA23$ (본품 배송완료 후 $DATA24$일 이내 별도 배송됩니다)
						**/
				// 템플릿에 매칭할 데이터 만들기
				OrderMasterSVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), OrderMasterSVO.class);
				
				// 기본 배송지의 전화번호가 있을 경우에만 세팅 처리 2021-02-26 by Andrew Kim
				if(null != custPhoneNo && !"".equals(custPhoneNo)) {
				    orderMasterSVO.setNonCstPhoneNo(custPhoneNo);    // orderMasterSVO에 고객 전화번호를 기본배송지의 전화번호로 세팅 2021-02-26 by Andrew Kim 
				}
				
				String DATA15 = orderMasterSVO.getNonCstNm();
				ordId = orderMasterSVO.getOrdId();
				
				//배송예정일 추가 (KSHOPSR-1406 알림톡 배송예정일 출고예정일 +1 ~ 출고예정일 +2) -> KSHOPSR-1974 주문일 추가
				OrderProductSVO ordInfo = messageMapper.getDlvArrDtmByAlim(ordId);
				
				//KSHOPSR-9029 BO - EMC 주문완료 문자/알림톡 배송일자 상이함
				//알림톡 배송예정일 다시 조회
				Map<String, Object> paramMap = new HashMap<String, Object>();
		    	paramMap.put("UNT_PRD_ID", ordInfo.getUntPrdId());
		    	paramMap.put("ORD_QTY", ordInfo.getOrdQty());
		    	paramMap.put("IN_DLV_YN", "X");
		    	
		    	stockMapper.selectSpFulOrdDlvArrDay(paramMap);
		    	
		    	// KSHOPSR-11663 예약상품조회는 재고조회함수호출에서 나온결과값으로 사용
		    	StockFunCallSVO fnCallSVO = new StockFunCallSVO();
		    	fnCallSVO.setUntPrdId(ordInfo.getUntPrdId());
		    	StockRVO fnCallRVO = stockMapper.getStockFunCallInfo(fnCallSVO);
		    	
		    	String rtnDay = paramMap.get("RETURN_DTM").toString();
		    	if(StringUtil.isNotEmpty(rtnDay)) {
		    		try {
		    			ordInfo.setDlvArrDtm(DateUtil.getStringToDate(rtnDay.replaceAll("-", ""), "MM월dd일"));
		    		} catch (Exception e) {
		    			LOG.debug("배송 예정일 변환 실패");
		    		}
		    	}
		    	
				String DATA12 = ordInfo.getOrdDtm();
				
				// sms전송을 위한 모바일상품명 조회 (주문번호로 배송예정일과 한번에 가져오는 방식을 하려 했으나 취소 교환 반품 일시 코드값 전달 문제로 각기 나눔) jira-130, 160
				String prdId = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdId();
				
				String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
				if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
				    mobilePrdNm = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdNm();
				}

				// 상품의 설치/배송상품 여부 조회 추가 2022-02-23 by Andrew Kim
				// 상품의 주문제작 여부 조회 추가 2022-05-12 by Andrew Kim
				// 예약상품 여부, 발송시작일 정보 조회 추가 2023-01-05 by Andrew Kim
				String inslDlvYn = "N";
				String ordMkgYn = "N";
				String bkgPssYn = "N";    // 예약상품 여부
				
				// KSHOPSR-11663 예약상품조회는 재고조회함수호출에서 나온결과값으로 사용
				if (fnCallRVO != null) {
					bkgPssYn = StringUtil.defaultString(fnCallRVO.getBkgYn(), "N");
				}
				
				Map<String, Object> prdInfo = messageMapper.getInstallPrdInfo(prdId);

				try {
					if(prdInfo != null) {
						if("00".equals(prdInfo.get("PRD_CLSF_CD"))
								&& !"10".equals(prdInfo.get("PRD_SP_TP_CD"))
								&& "N".equals(prdInfo.get("ECPN_PRD_YN"))) {

							if("Y".equals(prdInfo.get("INSL_DLV_YN"))) { // 설치 배송 상품, 설치 배송 + 주문 제작 상품
								inslDlvYn = "Y";
							} else if("Y".equals(prdInfo.get("ORD_MKG_YN"))) { // 주문 제작 상품
								ordMkgYn = "Y";
							} /*else if("Y".equals(prdInfo.get("BKG_PSS_YN"))) { // 예약 상품
								bkgPssYn = "Y";
							}*/
						}
					}
				} catch(Exception e) {
					LOG.error("Error 설치/배송상품 여부 조회 중 오류가 발생 되었습니다. - : " + e.toString());
				}
				
				// 상품 list에 담기
				List<String> prdList = new ArrayList<>();
				for(OrderDeliverySVO delivery: orderMasterSVO.getOrderDeliveryList()){
					for(OrderProductSVO product: delivery.getOrderProductList()){
						if("N".equals(product.getGfYn()) && !prdList.contains(product.getPrdId())){
							prdList.add(product.getPrdId());
						}
					}
				}
				
				// 사은품 존재여부 
				for(OrderDeliverySVO delivery: orderMasterSVO.getOrderDeliveryList()){
					if (StringUtil.isEmpty(ordInfo.getGfDlvArrDtm())) {
						for(OrderProductSVO product: delivery.getOrderProductList()){
							
		                    if("Y".equals(product.getGfYn())){
		                    	// 사은품 프로모션 오퍼제공시점 구분코드가 15(배송완료)인경우에만 사은품 별도 배송 
		                    	if (StringUtil.isNotEmpty(product.getOfrPrvsPntmTpCd()) && "15".equals(product.getOfrPrvsPntmTpCd()) && StringUtil.isNotEmpty(product.getDlvArrDtm())) {
		                    		ordInfo.setGfPrdNm(product.getPrdNm());
		                    		
		                    		//사은품 배송예정일 조회
		                    		Map<String,Object> giftDlvArrMap = new HashMap<String,Object>();
		                    		giftDlvArrMap.put("UNT_PRD_ID", product.getUntPrdId());
		                    		giftDlvArrMap.put("STKO_ARR_DATE", product.getDlvArrDtm());
		                    		giftDlvArrMap.put("CALC_DAY", 1);
		                    		giftDlvArrMap.put("DLV_YN", "Y");
		                    		giftDlvArrMap.put("OFR_PRVS_PNTM_AFT_DD_CUNT", 0);
		                    		
		                    		giftDlvArrMap = orderPayMapper.selectOrdDlvArrDayWithWokDay(giftDlvArrMap);
									
									if (giftDlvArrMap != null && giftDlvArrMap.get("DLV_ARR_DTM") != null) {
										ordInfo.setGfDlvArrDtm(giftDlvArrMap.get("DLV_ARR_DTM").toString());
									} else {
										ordInfo.setGfDlvArrDtm(DateUtil.addDate(Calendar.DATE, DateUtil.parse(product.getStkoArrDate(), "yyyy-MM-dd"), 2, "yyyy-MM-dd"));
									}
									
									if(StringUtil.isNotEmpty(ordInfo.getGfDlvArrDtm())) {
							    		try {
							    			ordInfo.setGfDlvArrDtm(DateUtil.getStringToDate(ordInfo.getGfDlvArrDtm().replaceAll("-", ""), "MM월dd일"));
							    			break;
							    		} catch (Exception e) {
							    			LOG.error("사은품 배송 예정일 변환 실패-주문번호:{}", orderMasterSVO.getOrdId());
							    		}
							    	}
		                    	}
		                    }
						}
					}
				}
				
				String DATA1 = prdId;
				String DATA2 = mobilePrdNm + (orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().size()>1?"외 "+(orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().size()-1)+"건":"");
				String DATA3 = StringUtil.setComma(orderMasterSVO.getOrderPaySVO().getClaimAmt().toString());
				String DATA4 = orderMasterSVO.getOrderDeliveryList().get(0).getRnmBscAddr()
						+(orderMasterSVO.getOrderDeliveryList().size()>1?"외 "+(orderMasterSVO.getOrderDeliveryList().size()-1)+"곳":"");
				String DATA5 = ordInfo.getDlvArrDtm();
				String DATA23 = ordInfo.getGfPrdNm(); // 사은품명
				String DATA24 = ordInfo.getGfDlvArrDtm(); // 사은품 배송예정일
				
				// 예약 상품인 경우 날짜 설정 변경
				if("Y".equals(bkgPssYn)) {
					// 만약 메시지 발송일자가 예약 상품 발송일보다 이전이면 발송 예정일로 세팅, 이후면 기존 배송 예정일로 세팅
					try {
						Date today = new Date();
						SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
						Date sendDate = (Date) prdInfo.get("DST_ARR_DATE");

						int compare = 0;
						compare = today.compareTo(sendDate);

						// 배송 시작일이 오늘 날짜와 비교하여 이후이면 아직 배송 시작일이 도래하지 않았으므로 배송시작일 표시, 오늘 이전이면 이미 예약 배송 시작일이 지난 상태이므로 배송예정일로 표시
						if(compare < 0) {
							sdf = new SimpleDateFormat("MM월 dd일");
							DATA5 = sdf.format(sendDate);
						} else {
							bkgPssYn = "N";
						}
					} catch(Exception e) {
						LOG.error("Error : " + e.toString());
					}
				}
				
				// KSHOPSR-15148 연휴기간 알림톡/SMS 발송방식 개선
				DlvCsHolidayMessageRVO holidayMsgRVO = null;
				try {
					holidayMsgRVO = codeService.selectDlvCsHolidayMessage(prdList);
					
					if (holidayMsgRVO != null && holidayMsgRVO.isDlvHolidayMsgYn()) {
						DATA5 = holidayMsgRVO.getDlvMsgHolidaysPhrsCnn();
					}
				} catch (Exception e) {
					LOG.error("연휴기간 알림톡/SMS 메시지 조회 오류:{}", e.toString());
				}
				
				String DATA6 = orderMasterSVO.getOrderPaySVO().getPayMnsIdNm();
				String DATA7 = aes256Cipher.decrypt(orderMasterSVO.getOrderPaySVO().getPayMnsIdNo());
				String DATA8 = StringUtil.setComma(orderMasterSVO.getOrderPaySVO().getClaimAmt().toString());
				// KSHOPSR-7297 가상계좌 입금 주문 > 입금기한 표기 개선
				String DATA9 = "";
				try {
					DATA9 = DateUtil.getStringToDate(orderMasterSVO.getOrderPaySVO().getPayiArrDate(), "yyyy-MM-dd");
				} catch (ParseException e) {
					LOG.warn(e.getMessage(), e);
				}
				boolean vBankYN = PgConstants.PAY_MNS_CTL_ID_VBANK.equals(orderMasterSVO.getPayTransVO().getPayMnsCtlId()) ? true : false;
				String templateNo = "212";
				
				if(vBankYN) {
					templateNo = "218";
				} else {
					// 설치/배송 상품인 경우 템플릿 번호 변경 처리 추가 2022-02-24 by Andrew Kim
					if("Y".equals(inslDlvYn)) {
						templateNo = "832";
					}

					// 주문제작 상품인 경우 템플릿 번호 변경 처리 추가 2022-05-13
					if("Y".equals(ordMkgYn)) {
						templateNo = "635";
					}

					if("Y".equals(bkgPssYn)) {
						templateNo = "816";
					}

					// KSHOPSR-1406 배송예정일이 조회 되지 않으면 배송예정일이 없는 템플릿으로 변경
					// 새벽배송 상품인경우도 배송예정일 없는 템플릿으로 변경 
					if(StringUtil.isEmpty(DATA5) || (StringUtil.isNotEmpty(orderMasterSVO.getOasisPrdYn()) && "Y".equals(orderMasterSVO.getOasisPrdYn()))) {
						templateNo = "211";
					}
					
					// 사은품이 존재하는경우 
					if (StringUtil.isNotEmpty(ordInfo.getGfPrdNm()) && StringUtil.isNotEmpty(ordInfo.getGfDlvArrDtm())) {
						if (holidayMsgRVO != null && holidayMsgRVO.isDlvHolidayMsgYn()) {
							templateNo = "1035";
						} else {
							templateNo = "853";
						}
					}
				}
				
				// 페이북 주문건인경우 별도 템플릿으로 요청 
				if (CodeConstants.YN_Y.equals(customerRVO.getPayboocYn())) {
					if ("832".equals(templateNo)) {
						templateNo = "967";
						// 금액에 '원'추가 
						DATA3 = DATA3+"원";
					} else if ("635".equals(templateNo)) {
						templateNo = "968";
						// 금액에 '원'추가 
						DATA3 = DATA3+"원";
					} else if ("816".equals(templateNo)) {
						templateNo = "992";
						// 금액에 '원'추가 
						DATA3 = DATA3+"원";
					} else if ("211".equals(templateNo)) {
						templateNo = "963";
					} else if ("853".equals(templateNo)) {
						templateNo = "995";
					} else if ("212".equals(templateNo)) {
						templateNo = "964";
						// 금액에 '원'추가 
						DATA3 = DATA3+"원";
					} else if ("1035".equals(templateNo)) { // 페이북 연휴시 사은품 템플릿  
						templateNo = "1038";
					} else {
						templateNo = "964";
						// 금액에 '원'추가 
						DATA3 = DATA3+"원";
					}
				}
				
				// 템플릿 불러오기
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate(templateNo);
                String alimtalkMsgTmplCnn = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
                String dstMsgTmplCnn = sMSTemplateRVO.getDstMsgTmplCnn();
                
                String talkMsg = "";
                String smsMsg = "";

				if ("218".equals(templateNo)) {
					talkMsg = alimtalkMsgTmplCnn.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA6$", DATA6).replace("$DATA7$", DATA7).replace("$DATA8$", DATA8).replace("$DATA9$", DATA9);
					smsMsg = dstMsgTmplCnn.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA6$", DATA6).replace("$DATA7$", DATA7).replace("$DATA8$", DATA8).replace("$DATA9$", DATA9);
				} else if("832".equals(templateNo) || "967".equals(templateNo)) {
					//KSHOPSR-12295 설치배송 주문완료 알림톡 문구 변경
					StkoDlvArrDateSVO stkoSVO = new StkoDlvArrDateSVO();
					stkoSVO.setStdDay(DateUtil.getToday());
					stkoSVO.setPrdId(prdId);
					stkoSVO.setDlrId(orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getDlrId());
					String dlvArrDd = stockMapper.checkFulPrdMaxStkoDd3040(stkoSVO);
					if(StringUtil.isEmpty(dlvArrDd)) {
						dlvArrDd = stockMapper.checkFulPrdMaxStkoDd1020(stkoSVO);
					}
					if(StringUtil.isEmpty(dlvArrDd)) dlvArrDd = "2";
					
					// 설치/배송 상품인 경우 문자/알림톡 문구 세팅 처리 추가 2022-02-24 by Andrew Kim
					if (StringUtil.isNotEmpty(alimtalkMsgTmplCnn)) {
						talkMsg = alimtalkMsgTmplCnn.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA22$", dlvArrDd).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA4$", DATA4);
					}
                	smsMsg = dstMsgTmplCnn.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA22$", dlvArrDd).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA4$", DATA4);
				} else if("635".equals(templateNo) || "968".equals(templateNo)) {
					// 주문제작 상품인 경우 문자/알림톡 문구 세팅 처리 추가 2022-05-13
					if (StringUtil.isNotEmpty(alimtalkMsgTmplCnn)) {
						talkMsg = alimtalkMsgTmplCnn.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA4$", DATA4);
					}
					smsMsg = dstMsgTmplCnn.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA4$", DATA4).replace("$DATA1$", DATA1);
				} else if ("211".equals(templateNo) || "963".equals(templateNo)) {
					if (StringUtil.isNotEmpty(alimtalkMsgTmplCnn)) {
						talkMsg = alimtalkMsgTmplCnn.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA4$", DATA4);
					}
					smsMsg = dstMsgTmplCnn.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA4$", DATA4);
				} else if ("853".equals(templateNo) || "995".equals(templateNo)) {
					if (StringUtil.isNotEmpty(alimtalkMsgTmplCnn)) {
						talkMsg = alimtalkMsgTmplCnn.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3+"원").replace("$DATA4$", DATA4).replace("$DATA5$", DATA5).replace("$DATA23$", DATA23).replace("$DATA24$", DATA24);
					}
					smsMsg = dstMsgTmplCnn.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3+"원").replace("$DATA4$", DATA4).replace("$DATA5$", DATA5).replace("$DATA23$", DATA23).replace("$DATA24$", DATA24);
				} else if ("1035".equals(templateNo) || "1038".equals(templateNo)) {
					if (StringUtil.isNotEmpty(alimtalkMsgTmplCnn)) {
						talkMsg = alimtalkMsgTmplCnn.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3+"원").replace("$DATA4$", DATA4).replace("$DATA5$", DATA5).replace("$DATA23$", DATA23+" (본품 배송완료 후  별도 배송됩니다.)");
					}
					smsMsg = dstMsgTmplCnn.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3+"원").replace("$DATA4$", DATA4).replace("$DATA5$", DATA5).replace("$DATA23$", DATA23+" (본품 배송완료 후  별도 배송됩니다.)");
				} else {
					if (StringUtil.isNotEmpty(alimtalkMsgTmplCnn)) {
						talkMsg = alimtalkMsgTmplCnn.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA4$", DATA4).replace("$DATA5$", DATA5);
					}
                    smsMsg = dstMsgTmplCnn.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA4$", DATA4).replace("$DATA5$", DATA5);
                }
				
				msgTmplSendParamMap.put("INSTPR_ID", 		orderMasterSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		orderMasterSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			StringUtils.isBlank(orderMasterSVO.getNonCstPhoneNo())?customerRVO.getPhoneNo():orderMasterSVO.getNonCstPhoneNo());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	templateNo);
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				
				if (CodeConstants.YN_N.equals(customerRVO.getPayboocYn())) {
					if("635".equals(templateNo)) {
						msgTmplSendParamMap.put("URL_BUTTON_TXT",	"상품 상세보기");
						msgTmplSendParamMap.put("URL", 				productUrl + prdId);
						msgTmplSendParamMap.put("BTN_PARAM", 		productUrl + prdId);
					} else {
						msgTmplSendParamMap.put("URL_BUTTON_TXT",	"주문내역조회");
						msgTmplSendParamMap.put("URL", 				mypageUrl);
					}
				}
				
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.

			}else if("order_complete_ecoupon".equals(smsKnd)) {
				/**
				 안녕하세요 $DATA15$ 고객님!
				 고객님의 주문이 접수 완료되었습니다.
				 구매하신 E쿠폰은 $DATA21$ 님의 핸드폰으로 발송처리되었습니다.

				 ▶주문일자 : $DATA12$
				 ▶상품명 : $DATA2$
				 ▶결제금액 : $DATA3$

				 주문내역조회
				 http://me2.do/xi5l6E1P
				 */
				// 템플릿에 매칭할 데이터 만들기
				OrderMasterSVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), OrderMasterSVO.class);

				// 기본 배송지의 전화번호가 있을 경우에만 세팅 처리 2021-02-26 by Andrew Kim
				if(null != custPhoneNo && !"".equals(custPhoneNo)) {
					orderMasterSVO.setNonCstPhoneNo(custPhoneNo);    // orderMasterSVO에 고객 전화번호를 기본배송지의 전화번호로 세팅 2021-02-26 by Andrew Kim
				}

				String DATA15 = orderMasterSVO.getNonCstNm();
				String DATA21 = orderMasterSVO.getOrderDeliveryList().get(0).getCngNm();    //받는 사람
				ordId = orderMasterSVO.getOrdId();

				OrderProductSVO ordInfo = messageMapper.getDlvArrDtmByAlim(ordId);

				// KSHOPSR-12516 E쿠폰 템플릿 변수 변경
				String DATA12 = ordInfo.getOrdDtm();

				String prdId = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdId();

				String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));

				if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
					mobilePrdNm = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdNm();
				}

				String DATA2 = mobilePrdNm + (orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().size()>1?"외 "+(orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().size()-1)+"건":"");
				String DATA3 = StringUtil.setComma(orderMasterSVO.getOrderPaySVO().getClaimAmt().toString());

				// 템플릿 불러오기
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("1186");
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA21$", DATA21);

				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA21$", DATA21);

				msgTmplSendParamMap.put("INSTPR_ID", 		orderMasterSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		orderMasterSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			StringUtils.isBlank(orderMasterSVO.getNonCstPhoneNo())?customerRVO.getPhoneNo():orderMasterSVO.getNonCstPhoneNo());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"1186");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"주문내역조회");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			}else if("order_complete_ecoupon_multi".equals(smsKnd)) {		//b2c 추가
				/**
				 안녕하세요 $DATA15$ 고객님!
				 고객님의 주문이 접수 완료되었습니다.
				 구매하신 기프티쇼는 $DATA21$ 님 포함 $DATA29$명의 핸드폰으로 발송처리되었습니다.

				 ▶주문일자 : $DATA12$
				 ▶상품명 : $DATA2$
				 ▶결제금액 : $DATA3$원

				 주문내역조회
				 https://kshop.kr/cF
				 */
				// 템플릿에 매칭할 데이터 만들기
				OrderMasterSVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), OrderMasterSVO.class);

				// 기본 배송지의 전화번호가 있을 경우에만 세팅 처리 2021-02-26 by Andrew Kim
				if(null != custPhoneNo && !"".equals(custPhoneNo)) {
					orderMasterSVO.setNonCstPhoneNo(custPhoneNo);    // orderMasterSVO에 고객 전화번호를 기본배송지의 전화번호로 세팅 2021-02-26 by Andrew Kim
				}

				String DATA15 = orderMasterSVO.getNonCstNm();
				String DATA21 = orderMasterSVO.getOrderDeliveryList().get(0).getCngNm();    //받는 사람
				String DATA29 = String.valueOf(orderMasterSVO.getOrderDeliveryList().size());
				ordId = orderMasterSVO.getOrdId();

				OrderProductSVO ordInfo = messageMapper.getDlvArrDtmByAlim(ordId);

				// KSHOPSR-12516 E쿠폰 템플릿 변수 변경
				String DATA12 = ordInfo.getOrdDtm();

				String prdId = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdId();

				String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));

				if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
					mobilePrdNm = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdNm();
				}

				String DATA2 = mobilePrdNm + (orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().size()>1?"외 "+(orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().size()-1)+"건":"");
				String DATA3 = StringUtil.setComma(orderMasterSVO.getOrderPaySVO().getClaimAmt().toString());

				// 템플릿 불러오기
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("1208");
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA21$", DATA21).replace("$DATA29$", DATA29);

				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA21$", DATA21).replace("$DATA29$", DATA29);

				msgTmplSendParamMap.put("INSTPR_ID", 		orderMasterSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		orderMasterSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			StringUtils.isBlank(orderMasterSVO.getNonCstPhoneNo())?customerRVO.getPhoneNo():orderMasterSVO.getNonCstPhoneNo());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"1208");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"주문내역조회");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			} else if("order_complete_ecoupon_heavy_order".equals(smsKnd)) {		//b2c 추가
				/**
				 안녕하세요 $DATA15$ 고객님!

				 기프티쇼에서 $DATA28$ 번호로 $DATA25$에 인터넷 대량 문자(50통 이상)가 발송되었습니다.

				 ※ 번호도용이 의심되는 경우, 이용 중인 이동통신사의 휴대전화 번호도용 문자차단 부가서비스(무료)에 가입하여 피해를 예방할 수 있습니다.
				 */
				OrderMasterSVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), OrderMasterSVO.class);

				String DATA15 = orderMasterSVO.getNonCstNm();
				String DATA25= DateUtil.getToday("yyyy-MM-dd");

				String DATA28 = orderMasterSVO.getNonCstPhoneNo();
				try {
					DATA28 = DATA28.replaceAll("[^\\d]", "").replaceAll("(\\d{3})(\\d{4})(\\d{4})", "$1-$2-$3");
				} catch(Exception e){
					LOG.warn("{}", e);
				}

				ordId = orderMasterSVO.getOrdId();

				OrderProductSVO ordInfo = messageMapper.getDlvArrDtmByAlim(ordId);

				// 템플릿 불러오기
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("1178");
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA28$", DATA28).replace("$DATA25$", DATA25);

				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA28$", DATA28).replace("$DATA25$", DATA25);

				msgTmplSendParamMap.put("INSTPR_ID", 		orderMasterSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		orderMasterSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			StringUtils.isBlank(orderMasterSVO.getNonCstPhoneNo())?customerRVO.getPhoneNo():orderMasterSVO.getNonCstPhoneNo());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"1178");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				"");
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			} else if("order_bkg_complete_ecoupon".equals(smsKnd)) {		//b2c 추가
				/**
				 안녕하세요 $DATA15$ 고객님!
				 고객님의 주문이 접수 완료되었습니다.
				 구매하신 기프티쇼는 $DATA21$ 님의 핸드폰으로 발송할 예정입니다.

				 ▶주문일자 : $DATA12$
				 ▶상품명 : $DATA2$
				 ▶결제금액 : $DATA3$원
				 ▶발송예정일시 : $DATA25$

				 주문내역조회
				 https://kshop.kr/cF
				 */
				// 템플릿에 매칭할 데이터 만들기
				OrderMasterSVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), OrderMasterSVO.class);

				// 기본 배송지의 전화번호가 있을 경우에만 세팅 처리 2021-02-26 by Andrew Kim
				if(null != custPhoneNo && !"".equals(custPhoneNo)) {
					orderMasterSVO.setNonCstPhoneNo(custPhoneNo);    // orderMasterSVO에 고객 전화번호를 기본배송지의 전화번호로 세팅 2021-02-26 by Andrew Kim
				}

				String DATA15 = orderMasterSVO.getNonCstNm();
				String DATA21 = orderMasterSVO.getOrderDeliveryList().get(0).getCngNm();    //받는 사람
				ordId = orderMasterSVO.getOrdId();

				OrderProductSVO ordInfo = messageMapper.getDlvArrDtmByAlim(ordId);

				// KSHOPSR-12516 E쿠폰 템플릿 변수 변경
				String DATA12 = ordInfo.getOrdDtm();

				String prdId = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdId();

				String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));

				if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
					mobilePrdNm = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdNm();
				}

				String DATA2 = mobilePrdNm + (orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().size()>1?"외 "+(orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().size()-1)+"건":"");
				String DATA3 = StringUtil.setComma(orderMasterSVO.getOrderPaySVO().getClaimAmt().toString());

				String DATA25 = "";
				try {
					String dateString = orderMasterSVO.getGiftishowBkgDstDtm();
					SimpleDateFormat inputFormat = new SimpleDateFormat("yyyyMMddHHmmss");
					SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

					Date date = inputFormat.parse(dateString);
					DATA25 = outputFormat.format(date); // "2025.09.24 14:00" 형식으로 변환

				} catch (Exception e) {LOG.error("발송예정일자 날짜 변환 오류 - 기본값으로 셋틍"); DATA25 = orderMasterSVO.getGiftishowBkgDstDtm();}

				// 템플릿 불러오기
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("1125");
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA21$", DATA21).replace("$DATA25$", DATA25);

				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA21$", DATA21).replace("$DATA25$", DATA25);

				msgTmplSendParamMap.put("INSTPR_ID", 		orderMasterSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		orderMasterSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			StringUtils.isBlank(orderMasterSVO.getNonCstPhoneNo())?customerRVO.getPhoneNo():orderMasterSVO.getNonCstPhoneNo());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"1125");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"주문내역조회");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			} else if("order_bkg_complete_ecoupon_multi".equals(smsKnd)) {		//b2c 추가
				/**
				 안녕하세요 $DATA15$ 고객님!
				 고객님의 주문이 접수 완료되었습니다.
				 구매하신 기프티쇼는 $DATA21$ 님 포함 $DATA29$명의 핸드폰으로 발송할 예정입니다.

				 ▶주문일자 : $DATA12$
				 ▶상품명 : $DATA2$
				 ▶결제금액 : $DATA3$원
				 ▶발송예정일시 : $DATA25$

				 주문내역조회
				 https://kshop.kr/cF
				 */
				// 템플릿에 매칭할 데이터 만들기
				OrderMasterSVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), OrderMasterSVO.class);

				// 기본 배송지의 전화번호가 있을 경우에만 세팅 처리 2021-02-26 by Andrew Kim
				if(null != custPhoneNo && !"".equals(custPhoneNo)) {
					orderMasterSVO.setNonCstPhoneNo(custPhoneNo);    // orderMasterSVO에 고객 전화번호를 기본배송지의 전화번호로 세팅 2021-02-26 by Andrew Kim
				}

				String DATA15 = orderMasterSVO.getNonCstNm();
				String DATA21 = orderMasterSVO.getOrderDeliveryList().get(0).getCngNm();    //받는 사람
				String DATA29 = String.valueOf(orderMasterSVO.getOrderDeliveryList().size());
				ordId = orderMasterSVO.getOrdId();

				OrderProductSVO ordInfo = messageMapper.getDlvArrDtmByAlim(ordId);

				// KSHOPSR-12516 E쿠폰 템플릿 변수 변경
				String DATA12 = ordInfo.getOrdDtm();

				String prdId = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdId();

				String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));

				if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
					mobilePrdNm = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdNm();
				}

				String DATA2 = mobilePrdNm + (orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().size()>1?"외 "+(orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().size()-1)+"건":"");
				String DATA3 = StringUtil.setComma(orderMasterSVO.getOrderPaySVO().getClaimAmt().toString());

				String DATA25 = "";
				try {
					String dateString = orderMasterSVO.getGiftishowBkgDstDtm();
					SimpleDateFormat inputFormat = new SimpleDateFormat("yyyyMMddHHmmss");
					SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

					Date date = inputFormat.parse(dateString);
					DATA25 = outputFormat.format(date); // "2025.09.24 14:00" 형식으로 변환

				} catch (Exception e) {LOG.error("발송예정일자 날짜 변환 오류 - 기본값으로 셋틍"); DATA25 = orderMasterSVO.getGiftishowBkgDstDtm();}

				// 템플릿 불러오기
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("1207");
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA21$", DATA21).replace("$DATA25$", DATA25).replace("$DATA29$", DATA29);

				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA21$", DATA21).replace("$DATA25$", DATA25).replace("$DATA29$", DATA29);

				msgTmplSendParamMap.put("INSTPR_ID", 		orderMasterSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		orderMasterSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			StringUtils.isBlank(orderMasterSVO.getNonCstPhoneNo())?customerRVO.getPhoneNo():orderMasterSVO.getNonCstPhoneNo());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"1207");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"주문내역조회");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			}else if("order_complete_consulting".equals(smsKnd)) {
				/**
				 --215
                    안녕하세요 $DATA15$ 고객님!
                    고객님의 상담예약이 완료되었습니다.
                    빠른 시일내에 해피콜 드려 자세한 상담 도와드리겠습니다^^
                    
                    ▶상담예약일자 : $DATA12$
                    ▶상담상품명 :  $DATA2$
                    
                    주문내역조회
                    http://m.kshop.co.kr/mypage/main
                    
                    
                    안녕하세요 $DATA15$ 고객님!
                    고객님의 상담예약이 완료되었습니다.
                    빠른 시일내에 해피콜 드려 자세한 상담 도와드리겠습니다^^
                    
                    ▶상담예약일자 : $DATA12$
                    ▶상담상품명 :  $DATA2$
				 */
				// 템플릿에 매칭할 데이터 만들기
				OrderMasterSVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), OrderMasterSVO.class);
				
				// 기본 배송지의 전화번호가 있을 경우에만 세팅 처리 2021-02-26 by Andrew Kim
				if(null != custPhoneNo && !"".equals(custPhoneNo)) {
				    orderMasterSVO.setNonCstPhoneNo(custPhoneNo);    // orderMasterSVO에 고객 전화번호를 기본배송지의 전화번호로 세팅 2021-02-26 by Andrew Kim 
				}
				
				String DATA15 = orderMasterSVO.getNonCstNm();
                ordId = orderMasterSVO.getOrdId();
                
                OrderProductSVO ordInfo = messageMapper.getDlvArrDtmByAlim(ordId);
                
                String DATA12 = ordInfo.getOrdDtm();
				
				String prdId = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdId();
                
                String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
                
                LOG.info(">>>mobilePrdNm:{}", mobilePrdNm);
                
                if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
                    mobilePrdNm = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdNm();
                }
                
                String DATA2 = mobilePrdNm + (orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().size()>1?"외 "+(orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().size()-1)+"건":"");
				
				// 템플릿 불러오기
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("215");
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2);
				
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2);
				
				msgTmplSendParamMap.put("INSTPR_ID", 		orderMasterSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		orderMasterSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			StringUtils.isBlank(orderMasterSVO.getNonCstPhoneNo())?customerRVO.getPhoneNo():orderMasterSVO.getNonCstPhoneNo());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"215");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"주문내역조회");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			}else if("order_cancel".equals(smsKnd)) {
			    /**
			     --219
			        안녕하세요 $DATA15$ 고객님!
                    주문하신 상품의 입금이 되지 않아 주문이 취소되었어요.
                    다음에 더 좋은 상품으로 다시 찾아뵐께요^^
                    항상 저희 KT알파 쇼핑을 이용해 주셔서 감사합니다.
                    
                    ▶취소일자 : $DATA12$
                    ▶상품명 :  $DATA2$
                    
                    취소내역조회
                    http://m.kshop.co.kr/mypage/main
			     
                    
                    안녕하세요 $DATA15$ 고객님!
                    주문하신 상품의 입금이 되지 않아 주문이 취소되었어요.
                    다음에 더 좋은 상품으로 다시 찾아뵐께요^^
                    항상 저희 KT알파 쇼핑을 이용해 주셔서 감사합니다.
                    
                    ▶취소일자 : $DATA16$
                    ▶상품명 :  $DATA2$
                    
                 --222
                    안녕하세요 $DATA15$ 고객님!
                    요청하신 취소접수가 완료되었습니다.
                    카드사 취소는 영업일 기준 3~4일 내 처리될 예정입니다.
                    다음에 더 좋은 상품으로 다시 찾아뵐께요^^
                    항상 저희 KT알파 쇼핑을 이용해 주셔서 감사합니다.
                    
                    ▶취소일자 : $DATA16$
                    ▶상품명 : $DATA2$
                    ▶결제금액 : $DATA3$
                    ▶환불예정금액 : $DATA4$
                    ▶환불결제수단 : 신용카드
                    
                    취소내역조회
                    http://m.kshop.co.kr/mypage/main
                 
                 
                    
                    
                    안녕하세요 $DATA15$ 고객님!
                    요청하신 취소접수가 완료되었습니다.
                    카드사 취소는 영업일 기준 3~4일 내 처리될 예정입니다.
                    다음에 더 좋은 상품으로 다시 찾아뵐께요^^
                    항상 저희 KT알파 쇼핑을 이용해 주셔서 감사합니다.
                    
                    ▶취소일자 : $DATA16$
                    ▶상품명 : $DATA2$
                    ▶결제금액 : $DATA3$
                    ▶환불예정금액 : $DATA4$
                    ▶환불결제수단 : 신용카드
                    
                 --223
                    안녕하세요 $DATA15$ 고객님!
                    요청하신 취소접수가 완료되었습니다.
                    환불은 영업일 기준 3~4일 내 처리될 예정입니다.
                    다음에 더 좋은 상품으로 다시 찾아뵐께요^^
                    항상 저희 KT알파 쇼핑을 이용해 주셔서 감사합니다.
                    
                    ▶취소일자 : $DATA16$
                    ▶상품명 : $DATA2$
                    ▶결제금액 : $DATA3$
                    ▶환불예정금액 : $DATA4$
                    ▶환불결제수단 : 현금
                    
                    취소내역조회
                    http://m.kshop.co.kr/mypage/main
                 
                    
                    
                    안녕하세요 $DATA15$ 고객님!
                    요청하신 취소접수가 완료되었습니다.
                    환불은 영업일 기준 3~4일 내 처리될 예정입니다.
                    다음에 더 좋은 상품으로 다시 찾아뵐께요^^
                    항상 저희 KT알파 쇼핑을 이용해 주셔서 감사합니다.
                    
                    ▶취소일자 : $DATA16$
                    ▶상품명 : $DATA2$
                    ▶결제금액 : $DATA3$
                    ▶환불예정금액 : $DATA4$
                    ▶환불결제수단 : 현금
                    
                --271
                
                안녕하세요 $DATA15$ 고객님!
                요청하신 취소접수가 완료되었습니다.
                적립금 사용취소는 영업일 기준 3~4일내 
                처리될 예정입니다.
                다음에 더 좋은 상품으로 다시 찾아뵐께요^^
                항상 저희 KT알파 쇼핑을 이용해 주셔서 감사합니다.
                
                ▶취소일자 : $DATA16$
                ▶상품명 : $DATA2$
                ▶결제금액 : $DATA3$
                ▶환불예정금액 : $DATA4$
                ▶환불결제수단 : 적립금
                
                취소내역조회
                http://m.kshop.co.kr/mypage/main
                
                
                안녕하세요 $DATA15$ 고객님!
                요청하신 취소접수가 완료되었습니다.
                적립금 사용취소는 영업일 기준 3~4일내 
                처리될 예정입니다.
                다음에 더 좋은 상품으로 다시 찾아뵐께요^^
                항상 저희 KT알파 쇼핑을 이용해 주셔서 감사합니다.
                
                ▶취소일자 : $DATA16$
                ▶상품명 : $DATA2$
                ▶결제금액 : $DATA3$
                ▶환불예정금액 : $DATA4$
                ▶환불결제수단 : 적립금
 

                --118
                [KT알파 쇼핑 주문취소]

                주문이 취소되었습니다.
                보다 좋은 상품을 고객님께 제공해 드릴 수 있도록 더욱 노력하겠습니다.
                
                ▶상품명 : $DATA2$
                ▶주문번호 : $DATA1$
                
                KT알파 쇼핑 마이페이지
                https://m.kshop.co.kr/mypage/main
                
                
                [KT알파 쇼핑 주문취소]

                주문이 취소되었습니다.
                보다 좋은 상품을 고객님께 제공해 드릴 수 있도록 더욱 노력하겠습니다.
                
                ▶상품명 : $DATA2$
                ▶주문번호 : $DATA1$
			     **/
					
				// 템플릿에 매칭할 데이터 만들기
				MypageOrderRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), MypageOrderRVO.class);

				ordId = orderMasterSVO.getOrdId();
				String cstId = smsSVO.getCustId();
				
				//KSHOPSR-10273 TV리모컨 결제 건 취소 시 알림문자 수신자 데이터 변경 (EMC 주문취소시 고객명 수정)
				String DATA15 = orderMasterSVO.getSndrNm();
				/*if(null != orderMasterSVO.getPayCancelList().get(0).getOwnNm() && !"".equals(orderMasterSVO.getPayCancelList().get(0).getOwnNm())) {
			        DATA15 = orderMasterSVO.getPayCancelList().get(0).getOwnNm();
				} else {
					if(null != orderMasterSVO.getCstNm() && !"".equals(orderMasterSVO.getCstNm())) {
						DATA15 = orderMasterSVO.getCstNm();
					} else {
						if(null != smsSVO.getCustName() && !"".equals(smsSVO.getCustName())) {
							DATA15 = smsSVO.getCustName();
						} else {
							DATA15 = messageMapper.getCstName(cstId);
						}
					}
				}*/
				String DATA1 = orderMasterSVO.getOrdId();
				String DATA12 = DateUtil.getToday("yyyy-MM-dd");
				String DATA16 = DateUtil.getToday("yyyy-MM-dd");    //bo 왜 알림톡하고 sms 하고 취소일자 변수명 다르게 줬냐..
				
				String prdId = orderMasterSVO.getProductList().get(0).getPrdId();
                
                String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
                
                if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
                    mobilePrdNm = orderMasterSVO.getProductList().get(0).getPrdNm();
                }
                
                String DATA2 = mobilePrdNm + (orderMasterSVO.getProductList().size()>1?"외 "+orderMasterSVO.getProductList().size()+"건":"");
                
                //환불금액
                int claimAmt = 0;
                
                for (OrderPaySVO pay : orderMasterSVO.getPayCancelList()) {
                    claimAmt = claimAmt + Integer.parseInt(pay.getClaimAmt());
                }
                
                //결제 금액이 곧 환불 금액
                String DATA3 = StringUtil.setComma(String.valueOf(claimAmt));
                String DATA4 = StringUtil.setComma(String.valueOf(claimAmt));

                SMSTemplateRVO sMSTemplateRVO = new SMSTemplateRVO();
				String msgTmplSeq = "219";	//주문취소
				String template = "";
				String talkMsg = "";
				String smsMsg = "";

				if(null != orderMasterSVO.getPayCancelList()) {
					LOG.info("=====paycancellist : " + orderMasterSVO.getPayCancelList().size());
					if(1 < orderMasterSVO.getPayCancelList().size()) {
						msgTmplSeq = "262";    // 결제 취소 대상 목록이 2개 이상인 경우 복합 결제에 해당하므로 복합 결제 취소 템플릿 사용하도록 수정 2022-02-28 by Andrew Kim
					} else {
						// 결제 취소 대상 목록이 1개인 경우는 단일 결제에 해당하므로 각 결제수단에 해당하는 템플릿 사용 2022-02-28 by Andrew Kim
						for (OrderPaySVO pay : orderMasterSVO.getPayCancelList()) {
							if ("51".equals(pay.getPayMnsCtlId()) || PgConstants.RFN_FLAG_VAL_ALPHAPAY_CARD.equals(pay.getPayMnsCtlId()) || PgConstants.RFN_FLAG_VAL_APP_CARD.equals(pay.getPayMnsCtlId())) {	//카드주문취소 MSG_TMPL_SEQ=222
								msgTmplSeq = "222";
								break;
							}
							
							// KSHOPSR-9518 입금전인경우 270으로 발송 
							if ("52".equals(pay.getPayMnsCtlId()) && "10".equals(pay.getOrgPayStsCd())) {
								msgTmplSeq = "270";
								break;
							}
							
							if ("52".equals(pay.getPayMnsCtlId()) || "62".equals(pay.getPayMnsCtlId()) || PgConstants.RFN_FLAG_VAL_ALPHAPAY_BANK.equals(pay.getPayMnsCtlId())) {	//현금주문취소 MSG_TMPL_SEQ=223, 실시간 계좌이체 취소인 경우 처리 추가 2022-02-28 by Andrew Kim (무통장 미입금 취소의 경우 pay_mns_ctl_id 값이 22이므로 219 템플릿 사용됨)
								msgTmplSeq = "223";
								break;
							}
							//KSHOPSR-2243
							if ("55".equals(pay.getPayMnsCtlId())) {   //적립금 MSG_TMPL_SEQ=271
								msgTmplSeq = "271";
								break;
							}

							// KSHOPSR-6062 핸드폰 결제인 경우 복합결제취소 템플릿 사용하도록 수정 2022-02-08 by Andrew Kim
							if("60".equals(pay.getPayMnsCtlId())) {
								msgTmplSeq = "262";
								break;
							}

							//81 : 카카오 82 : 삼성페이 83 : k뱅크 84 : 네이버페이    MSG_TMPL_SEQ=118 (현재 템플릿이 없으므로 기존 템플릿으로 나중에 수정)
							if ("81".equals(pay.getPayMnsCtlId()) || "82".equals(pay.getPayMnsCtlId()) || "83".equals(pay.getPayMnsCtlId()) || "84".equals(pay.getPayMnsCtlId())
									|| "68".equals(pay.getPayMnsCtlId()) || "85".equals(pay.getPayMnsCtlId()) || "86".equals(pay.getPayMnsCtlId())
									|| "90".equals(pay.getPayMnsCtlId()) || "91".equals(pay.getPayMnsCtlId()) || "92".equals(pay.getPayMnsCtlId())
								) {
								msgTmplSeq = "118";
								break;
							}
						}
					}
				}
				
				// 페이북 주문건인경우 별도 템플릿으로 요청 
				if (CodeConstants.YN_Y.equals(customerRVO.getPayboocYn())) {
					if ("262".equals(msgTmplSeq)) {
						msgTmplSeq = "971";
					} else if ("222".equals(msgTmplSeq)) {
						msgTmplSeq = "969";
					} else if ("118".equals(msgTmplSeq)) {
						msgTmplSeq = "1001";
					} else {
						msgTmplSeq = "1001";
					}
					
					// 금액에 '원'추가 
					DATA3 = DATA3+"원";
					DATA4 = DATA4+"원";
				} 
				
				sMSTemplateRVO = messageMapper.getSmsTemplate(msgTmplSeq);
				template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				LOG.info("=====rvoinfo : " + sMSTemplateRVO.getDstMsgTmplCnn());
				LOG.info("=====templateinfo : " + template);
				
				if ("222".equals(msgTmplSeq) || "969".equals(msgTmplSeq)) {
					if (StringUtil.isNotEmpty(template)) {
						talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA16$", DATA16).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA4$", DATA4);
					}
	                smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA16$", DATA16).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA4$", DATA4);
				} else if ("223".equals(msgTmplSeq)) {
				    talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA16$", DATA16).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA4$", DATA4);
	                smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA16$", DATA16).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA4$", DATA4);
				} else if ("271".equals(msgTmplSeq)) {
                    talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA16$", DATA16).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA4$", DATA4);
                    smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA16$", DATA16).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA4$", DATA4);
                } else if ("118".equals(msgTmplSeq) || "1001".equals(msgTmplSeq)) {
                	if (StringUtil.isNotEmpty(template)) {
                		talkMsg = template.replace("$DATA2$", DATA2).replace("$DATA1$", DATA1);
                	}
                    smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA2$", DATA2).replace("$DATA1$", DATA1);
                } else if("262".equals(msgTmplSeq) || "971".equals(msgTmplSeq)) {
					// 핸드폰 결제 취소인 경우 데이터 치환 처리 추가 2022-02-08 by Andrew Kim
                	if (StringUtil.isNotEmpty(template)) {
                		talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA16$", DATA16).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA4$", DATA4);
                	}
					smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA16$", DATA16).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA4$", DATA4);
				} else if("270".equals(msgTmplSeq)) {
					talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA2$", DATA2).replace("$DATA16$", DATA16);
                    smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA2$", DATA2).replace("$DATA16$", DATA16);
				} else {
					if (StringUtil.isNotEmpty(template)) {
						talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA16$", DATA16).replace("$DATA2$", DATA2);
					}
	                smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2);
				}

				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			smsSVO.getCustPhoneNum());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	msgTmplSeq);
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"취소내역조회");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.

			}else if("order_counsel_cancel".equals(smsKnd)) {
			    /**
			    --272
			    안녕하세요 $DATA15$ 고객님!
                요청하신 취소접수가 완료되었습니다.
                다음에 더 좋은 상품으로 다시 찾아뵐께요^^
                항상 저희 KT알파 쇼핑을 이용해 주셔서 감사합니다.
                
                ▶취소일자 : $DATA16$
                ▶상담상품명 : $DATA2$
			    
                
                
                
                안녕하세요 $DATA15$ 고객님!
                요청하신 취소접수가 완료되었습니다.
                다음에 더 좋은 상품으로 다시 찾아뵐께요^^
                항상 저희 KT알파 쇼핑을 이용해 주셔서 감사합니다.
                
                ▶취소일자 : $DATA16$
                ▶상담상품명 : $DATA2$
                **/
				
				// 템플릿에 매칭할 데이터 만들기
				MypageOrderRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), MypageOrderRVO.class);
				String DATA16 = DateUtil.getToday("yyyy-MM-dd");
				
				ordId = orderMasterSVO.getOrdId();
                
                OrderProductSVO ordInfo = messageMapper.getDlvArrDtmByAlim(ordId);
                
                String DATA15 = ordInfo.getSndrNm();
                
				
				String prdId = orderMasterSVO.getProductList().get(0).getPrdId();
                
                String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
                
                if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
                    mobilePrdNm = orderMasterSVO.getProductList().get(0).getPrdNm();
                }
                
                String DATA2 = mobilePrdNm + (orderMasterSVO.getProductList().size()>1?"외 "+orderMasterSVO.getProductList().size()+"건":"");
				
				// 템플릿 불러오기
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("272");
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA16$", DATA16).replace("$DATA2$", DATA2);
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA16$", DATA16).replace("$DATA2$", DATA2);
				
				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			smsSVO.getCustPhoneNum());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"272");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"취소내역조회");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			}else if("order_ecoupon_return".equals(smsKnd)) {

			    /**
			     --234
			     
			        안녕하세요 $DATA15$ 고객님!
                    E쿠폰이 정상적으로 취소되었습니다.
                    
                    ▶상품명 : $DATA2$
                    ▶접수일자 : $DATA16$
                    
                    취소내역조회
                    http://m.kshop.co.kr/mypage/main
                    
                    
                    안녕하세요 $DATA15$ 고객님!
                    E쿠폰이 정상적으로 취소되었습니다.
                    
                    ▶상품명 : $DATA2$
                    ▶접수일자 : $DATA16$
			     */
				
				// 템플릿에 매칭할 데이터 만들기
				MypageOrderRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), MypageOrderRVO.class);
				
				ordId = orderMasterSVO.getOrdId();
                OrderProductSVO ordInfo = messageMapper.getDlvArrDtmByAlim(ordId);
                
                String DATA15 = ordInfo.getSndrNm();
				
				String prdId = orderMasterSVO.getProductList().get(0).getPrdId();
                
                String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
                
                if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
                    mobilePrdNm = orderMasterSVO.getProductList().get(0).getPrdNm();
                }
                
                String DATA2 = mobilePrdNm + (orderMasterSVO.getProductList().size()>1?"외 "+orderMasterSVO.getProductList().size()+"건":"");
				String DATA16 = DateUtil.getToday("yyyy-MM-dd");
				
				// 템플릿 불러오기
//				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("234");
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("1187");
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA2$", DATA2).replace("$DATA16$", DATA16);
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA2$", DATA2).replace("$DATA16$", DATA16);
				
				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			smsSVO.getCustPhoneNum());
//				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"234");
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"1187");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"취소내역조회");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			}else if("order_ecoupon_return_receiver".equals(smsKnd)) {
				/**
				 --506
				 $DATA6$님, $DATA15$님께서 보내신 e쿠폰 주문이 취소되었습니다.

				 ▶상품명 : $DATA2$
				 */

				// 수령인에게 선물취소안내는 알림톡 우선 처리
				msgTmplSendParamMap.put("BSC_SN_TP_CD", "01");
				customerRVO.setOrdInfoRcvTpCd("1");

				// 템플릿에 매칭할 데이터 만들기
				MypageOrderRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), MypageOrderRVO.class);

				ordId = orderMasterSVO.getOrdId();
				OrderProductSVO ordInfo = messageMapper.getDlvArrDtmByAlim(ordId);

				// 받는 사람
				String DATA6 = orderMasterSVO.getCstNm() != null ? orderMasterSVO.getCstNm() : "고객";

				// 보내는 사람
				String DATA15 = ordInfo.getSndrNm();

				// 상품명
				String prdId = orderMasterSVO.getProductList().get(0).getPrdId();
				String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
				if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
					mobilePrdNm = orderMasterSVO.getProductList().get(0).getPrdNm();
				}

				// 수신자 전화번호 기준으로 중복제거
				List<MypageOrderProductRVO> distinctPrdRvos = orderMasterSVO.getProductList().stream()
						.filter(item -> item.getCnselTelno().equals(orderMasterSVO.getCstPhoneNo()))
						.collect(Collectors.toList());

				String DATA2 = mobilePrdNm + (distinctPrdRvos.size() > 1 ? "외 "+ ( distinctPrdRvos.size() -1 ) + "건" : "");
//				String DATA2 = mobilePrdNm + (orderMasterSVO.getProductList().size() > 1 ? "외 "+orderMasterSVO.getProductList().size() + "건" : "");

				// 템플릿 불러오기
//				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("506");
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("1188");
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String talkMsg = template.replace("$DATA6$", DATA6).replace("$DATA15$", DATA15).replace("$DATA2$", DATA2);
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA6$", DATA6).replace("$DATA15$", DATA15).replace("$DATA2$", DATA2);

				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			orderMasterSVO.getCstPhoneNo());
//				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"506");
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"1188");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd()) ? talkMsg : smsMsg);
				msgTmplSendParamMap.put("URL", 				"");
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			}else if("order_exchange".equals(smsKnd)) {
			    /**
			     --217
			        안녕하세요 $DATA15$ 고객님!
                    요청하신 교환이 접수되었습니다.
                    상품 회수 후 신속히 교환해 드리겠습니다.
                    조금만 기다려 주세요^^
                    
                    ▶상품명 : $DATA2$
                    ▶접수일자 : $DATA16$
                    ▶교환방법 : 영업일기준 3일 내 방문예정
                    ▶방문지 : $DATA4$
                    
                    교환내역조회
                    http://m.kshop.co.kr/mypage/main

                    
                    안녕하세요 $DATA15$ 고객님!
                    요청하신 교환이 접수되었습니다.
                    상품 회수 후 신속히 교환해 드리겠습니다.
                    조금만 기다려 주세요^^
                    
                    ▶상품명 : $DATA2$
                    ▶접수일자 : $DATA16$
                    ▶교환방법 : 영업일기준 3일 내 방문예정
                    ▶방문지 : $DATA4$
			     */
				
				// 템플릿에 매칭할 데이터 만들기
				MypageOrderRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), MypageOrderRVO.class);
				
				ordId = orderMasterSVO.getOrdId();
                OrderProductSVO ordInfo = messageMapper.getDlvArrDtmByAlim(ordId);
                
                // 선물하기 반품인경우 수령인 이름, 수령인 번호로 전송 
                String DATA15 = null;
                String sendPhoneNo = null;
                
                if (CommonConstants.ORDER_TYPE_PRESENT.equals(orderMasterSVO.getOrderType())) {
                	for (MypageOrderDlvRVO dlv : orderMasterSVO.getClaimDlvList()) {
                		if ("40".equals(dlv.getOrdClsfCd())) { // 교환배송지에 대한 이름, 전화번호 전송 
                			DATA15 = dlv.getCngNm();
                        	sendPhoneNo = dlv.getCngMblTelno();
                        	
                        	break;
                		}
                	}
                	
                } else {
                	DATA15 = ordInfo.getSndrNm();
                	sendPhoneNo = StringUtils.isBlank(smsSVO.getCustPhoneNum())?customerRVO.getPhoneNo():smsSVO.getCustPhoneNum();
                }
                
                String prdId = orderMasterSVO.getProductList().get(0).getPrdId();
                
                String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
                
                if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
                    mobilePrdNm = orderMasterSVO.getProductList().get(0).getPrdNm();
                }
                
                String DATA2 = mobilePrdNm + (orderMasterSVO.getProductList().size()>1?"외 "+orderMasterSVO.getProductList().size()+"건":"");
				String DATA16 = DateUtil.getToday("yyyy-MM-dd");
				String DATA4 = "";
				
				if (CommonConstants.ORDER_TYPE_PRESENT.equals(orderMasterSVO.getOrderType())) {
					for(MypageOrderDlvRVO dlvVO : orderMasterSVO.getClaimDlvList()) {
						if ("40".equals(dlvVO.getOrdClsfCd())) { // 교환배송지에 대한 주소 로 전달
	        				DATA4 = dlvVO.getRnmBscAddr();
	        			}
	                }
				} else {
					for(MypageOrderDlvRVO dlvVO : orderMasterSVO.getClaimDlvList()) {
	        			if (orderMasterSVO.getProductList().get(0).getCstDlvAddrId().equals(dlvVO.getCstDlvAddrId())) {
	        				DATA4 = dlvVO.getRnmBscAddr();
	        			}
	                }
				}
				
				// KSHOPSR-15148 연휴기간 알림톡/SMS 발송방식 개선
				List<String> prdList = new ArrayList<>();
				for(MypageOrderProductRVO prd : orderMasterSVO.getProductList()) {
					if("N".equals(prd.getGfYn()) && !prdList.contains(prd.getPrdId())){
						prdList.add(prd.getPrdId());
					}
        		}
				
				// 교환 방법 
				String DATA14 = null;
				
				try {
					DlvCsHolidayMessageRVO holidayMsgRVO = codeService.selectDlvCsHolidayMessage(prdList);
					
					if (holidayMsgRVO != null) {
						DATA14 = holidayMsgRVO.getCsMsg();
					}
				} catch (Exception e) {
					LOG.error("연휴기간 알림톡/SMS 메시지 조회 오류:{}", e.toString());
				}
				
				if (StringUtil.isEmpty(DATA14)) {
					DATA14 = "영업일기준 3일 내 방문예정";
				}
				
				// 템플릿 불러오기
				String msgTmplSeq = "1025";	
				if (CodeConstants.YN_Y.equals(customerRVO.getPayboocYn())) {
					msgTmplSeq = "1028";
				} 
				
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate(msgTmplSeq);
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String talkMsg = "";
				if (StringUtil.isNotEmpty(template)) {
					talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA2$", DATA2).replace("$DATA16$", DATA16).replace("$DATA4$", DATA4).replace("$DATA14$", DATA14);
				}
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA2$", DATA2).replace("$DATA16$", DATA16).replace("$DATA4$", DATA4).replace("$DATA14$", DATA14);
				
				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			sendPhoneNo);
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	msgTmplSeq);
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"교환내역조회");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			}else if("order_return".equals(smsKnd)) {
                /**
                 --228
                    안녕하세요 $DATA15$ 고객님!
                    요청하신 반품이 접수되었습니다.
                    상품 회수 후 신속히 환불해 드리겠습니다.
                    
                    ▶상품명 : $DATA2$
                    ▶접수일자 : $DATA16$
                    ▶반품방법 : 영업일기준 3일 내 방문예정
                    ▶방문지 : $DATA4$
                    
                    반품내역조회
                    http://m.kshop.co.kr/mypage/main
                 
                 
                    안녕하세요 $DATA15$ 고객님!
                    요청하신 반품이 접수되었습니다.
                    상품 회수 후 신속히 환불해 드리겠습니다.
                    
                    ▶상품명 : $DATA2$
                    ▶접수일자 : $DATA16$
                    ▶반품방법 : 영업일기준 3일 내 방문예정
                    ▶방문지 : $DATA4$
                 */
				
				// 템플릿에 매칭할 데이터 만들기
				MypageOrderRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), MypageOrderRVO.class);
				
				ordId = orderMasterSVO.getOrdId();
                OrderProductSVO ordInfo = messageMapper.getDlvArrDtmByAlim(ordId);
                
                // 선물하기 반품인경우 수령인 이름, 수령인 번호로 전송 
                String DATA15 = null;
                String sendPhoneNo = null;
                if (CommonConstants.ORDER_TYPE_PRESENT.equals(orderMasterSVO.getOrderType())) {
                	DATA15 = orderMasterSVO.getClaimDlvList().get(0).getCngNm();
                	sendPhoneNo = orderMasterSVO.getClaimDlvList().get(0).getCngMblTelno();
                } else {
                	DATA15 = ordInfo.getSndrNm();
                	sendPhoneNo = smsSVO.getCustPhoneNum();
                }
                
				String prdId = orderMasterSVO.getProductList().get(0).getPrdId();
                
                String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
                
                if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
                    mobilePrdNm = orderMasterSVO.getProductList().get(0).getPrdNm();
                }
                
                String DATA2 = mobilePrdNm + (orderMasterSVO.getProductList().size()>1?"외 "+orderMasterSVO.getProductList().size()+"건":"");
				String DATA16 = DateUtil.getToday("yyyy-MM-dd");
				String DATA4 = orderMasterSVO.getClaimDlvList().get(0).getRnmBscAddr();
				
				
				// KSHOPSR-15148 연휴기간 알림톡/SMS 발송방식 개선
				List<String> prdList = new ArrayList<>();
				for(MypageOrderProductRVO prd : orderMasterSVO.getProductList()) {
					if("N".equals(prd.getGfYn()) && !prdList.contains(prd.getPrdId())){
						prdList.add(prd.getPrdId());
					}
        		}
				
				
				// 반품 방법
				String DATA14 = null;
				
				try { 
					DlvCsHolidayMessageRVO holidayMsgRVO = codeService.selectDlvCsHolidayMessage(prdList);
					
					if (holidayMsgRVO != null) {
						DATA14 = holidayMsgRVO.getCsMsg();
					}
				} catch (Exception e) {
					LOG.error("연휴기간 알림톡/SMS 메시지 조회 오류:{}", e.toString());
				}
				
				if (StringUtil.isEmpty(DATA14)) {
					DATA14 = "영업일기준 3일 내 방문예정";
				}
				
				// 템플릿 불러오기
				//String msgTmplSeq = "228";	
				String msgTmplSeq = "1023";	
				if (CodeConstants.YN_Y.equals(customerRVO.getPayboocYn())) {
					msgTmplSeq = "1026";
				} 
				
				// 템플릿 불러오기
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate(msgTmplSeq);
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String talkMsg = "";
				if (StringUtil.isNotEmpty(template)) {
					talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA2$", DATA2).replace("$DATA16$", DATA16).replace("$DATA4$", DATA4).replace("$DATA14$", DATA14);
				}
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA2$", DATA2).replace("$DATA16$", DATA16).replace("$DATA4$", DATA4).replace("$DATA14$", DATA14);
						
				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			sendPhoneNo);
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	msgTmplSeq);
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"반품내역조회");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.

			}else if("update_ktgroupad".equals(smsKnd)) {
				/**
				  382 KT그룹 마케팅 수신동의/거부
				  $DATA1$ KT그룹 맞춤형 광고 수신$DATA2$ 되었습니다.
				  DATA1 : xxxx년 xx월 xx일
				  DATA2 : 동의/거부
				 */

				Calendar cal = Calendar.getInstance();
				StringBuilder todayText = new StringBuilder("");
				todayText.append(Integer.toString(cal.get(Calendar.YEAR)));
				todayText.append("년 ");
				todayText.append(Integer.toString(cal.get(Calendar.MONTH)+1));
				todayText.append("월 ");
				todayText.append(Integer.toString(cal.get(Calendar.DAY_OF_MONTH)));
				todayText.append("일");

				String DATA2 = smsSVO.getData().equals("Y") ? "동의" : "거부" ;


				// 템플릿 불러오기
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("382");
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA1$", todayText).replace("$DATA2$", DATA2);;

				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			smsSVO.getCustPhoneNum());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"382");
				msgTmplSendParamMap.put("MSG", 				smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"회원정보수정");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			}else if("update_rmdPrdRcv".equals(smsKnd)) {
				/**
				  396 맞춤형 상품 혜택 안내 수신동의/거부
				  $DATA1$ KT그룹 맞춤형 광고 수신$DATA2$ 되었습니다.
				  DATA1 : xxxx년 xx월 xx일
				  DATA2 : 동의/거부
				 */
				Calendar cal = Calendar.getInstance();
				StringBuilder todayText = new StringBuilder("");
				todayText.append(Integer.toString(cal.get(Calendar.YEAR)));
				todayText.append("년 ");
				todayText.append(Integer.toString(cal.get(Calendar.MONTH)+1));
				todayText.append("월 ");
				todayText.append(Integer.toString(cal.get(Calendar.DAY_OF_MONTH)));
				todayText.append("일");
				
				String DATA2 = smsSVO.getData().equals("Y") ? "동의" : "거부" ;
				
				// 템플릿 불러오기
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("396");
				
				
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA1$", todayText).replace("$DATA2$", DATA2);;
				LOG.info("문자 발송 직전 ############################smsMsg ####" + smsMsg);
				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			smsSVO.getCustPhoneNum());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"396");
				msgTmplSendParamMap.put("MSG", 				smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"회원정보수정");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			} else if("order_present_complete".equalsIgnoreCase(smsKnd)) { // KSHOPSR-2205 선물하기 - 주문자 결제완료
				// 템플릿에 매칭할 데이터 만들기
				OrderMasterSVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), OrderMasterSVO.class);
				ordId = orderMasterSVO.getOrdId();
				
				//배송예정일 추가 (KSHOPSR-1406 알림톡 배송예정일 출고예정일 +1 ~ 출고예정일 +2) -> KSHOPSR-1974 주문일 추가
				OrderProductSVO ordInfo = messageMapper.getDlvArrDtmByAlim(ordId);
				
				// 주문자
				String DATA15 = orderMasterSVO.getChSndrNm();
				
				// 수령인 (DATA6)
				String DATA6 = orderMasterSVO.getPresentReceiverNm();
				
				// 주문일자(DATA1)
				String DATA1 = ordInfo.getOrdDtm();
				
				// 상품명(DATA2)
				// sms전송을 위한 모바일상품명 조회 (주문번호로 배송예정일과 한번에 가져오는 방식을 하려 했으나 취소 교환 반품 일시 코드값 전달 문제로 각기 나눔) jira-130, 160
				String prdId = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdId();
				
				String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
				if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
				    mobilePrdNm = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdNm();
				}
				String DATA2 = mobilePrdNm + (orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().size()>1?"외 "+(orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().size()-1)+"건":"");
				
				// 결제금액(DATA3)
				String DATA3 = StringUtil.setComma(orderMasterSVO.getOrderPaySVO().getClaimAmt().toString());
				
				// 선물수락기간(DATA5)
				// KSHOPSR-9508 [4월 시청자위원회] 선물하기 선물수락기한 기준 변경 / 선물하기 수락일 임박 문자·알림톡 생성 적용 (기존 5일에서 7일로 변경)
				Date acceptDate = DateUtil.addDate(DateUtil.getDate(ordInfo.getOrdDtm(), "yyyy-MM-dd"),7);
        		String DATA5 = DateUtil.format(acceptDate,"yyyy-MM-dd");
        		
        		SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("0391");
        		String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
        		 
                String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA6$", DATA6).replace("$DATA1$", DATA1).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA5$", DATA5);
                String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA6$", DATA6).replace("$DATA1$", DATA1).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA5$", DATA5);
                
				msgTmplSendParamMap.put("INSTPR_ID", 		orderMasterSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		orderMasterSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			customerRVO.getPhoneNo());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"0391");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"주문내역조회");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			} else if ("order_present_send".equalsIgnoreCase(smsKnd)) { // KSHOPSR-2205 선물하기 - 수령인에서 선물도착안내 
				// 수령인에게 선물도착안내는 무조건 SMS로만 처리 
				msgTmplSendParamMap.put("BSC_SN_TP_CD", "00");
				customerRVO.setOrdInfoRcvTpCd("2");
				
				// 템플릿에 매칭할 데이터 만들기
				OrderMasterSVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), OrderMasterSVO.class);
				ordId = orderMasterSVO.getOrdId();
				
				//배송예정일 추가 (KSHOPSR-1406 알림톡 배송예정일 출고예정일 +1 ~ 출고예정일 +2) -> KSHOPSR-1974 주문일 추가
				OrderProductSVO ordInfo = messageMapper.getDlvArrDtmByAlim(ordId);
				
				// 주문자
				String DATA15 = orderMasterSVO.getChSndrNm();
				
				// 수령인 (DATA6)
				String DATA6 = orderMasterSVO.getPresentReceiverNm();
				
				// 주문자 휴대폰번호 끝 4자리
				String DATA7 = customerRVO.getPhoneEchNo();
				
				// 선물URL
				String DATA8 = orderMasterSVO.getPresentShortUrl();
				
				// 선물수락기간(DATA5)
				// KSHOPSR-9508 [4월 시청자위원회] 선물하기 선물수락기한 기준 변경 / 선물하기 수락일 임박 문자·알림톡 생성 적용 (기존 5일에서 7일로 변경)
				Date acceptDate = DateUtil.addDate(DateUtil.getDate(ordInfo.getOrdDtm(), "yyyy-MM-dd"),7);
        		String DATA5 = DateUtil.format(acceptDate,"yyyy-MM-dd");
    			
        		// 주문번호
        		String DATA9 = ordId;
        				
        		SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("0392");
        		String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
        		 
                String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA6$", DATA6).replace("$DATA7$", DATA7).replace("$DATA8$", DATA8).replace("$DATA5$", DATA5).replace("$DATA9$", DATA9);
        		String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA6$", DATA6).replace("$DATA7$", DATA7).replace("$DATA8$", DATA8).replace("$DATA5$", DATA5).replace("$DATA9$", DATA9);
                
				msgTmplSendParamMap.put("INSTPR_ID", 		orderMasterSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		orderMasterSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			orderMasterSVO.getPresentSendPhoneNo());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"0392");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("BTN_PARAM", 				DATA8);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"선물 받으러 가기");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			} else if ("order_present_accept".equalsIgnoreCase(smsKnd)) { // KSHOPSR-2205 선물하기 - 수락(주문자)
				// 템플릿에 매칭할 데이터 만들기
				PresentOrderInfoRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), PresentOrderInfoRVO.class);
				
				ordId = orderMasterSVO.getOrdId();
				
				// 주문자(DATA15)
				String DATA15 = orderMasterSVO.getOrderNm();
				
				// 수령인(DATA6)
				String DATA6 = orderMasterSVO.getCngNm();
				
				// KSHOPSR-15148 연휴기간 알림톡/SMS 발송방식 개선
				List<String> prdList = new ArrayList<>();
				for(PresentPrdListRVO prd : orderMasterSVO.getPrdList()) {
					if("N".equals(prd.getGfYn()) && !prdList.contains(prd.getPrdId())){
						prdList.add(prd.getPrdId());
					}
        		}
				
				// 도착예정일 (DATA10)
				String DATA10 = orderMasterSVO.getDeliveryDate();
				
				try {
					DlvCsHolidayMessageRVO holidayMsgRVO = codeService.selectDlvCsHolidayMessage(prdList);
					
					if (holidayMsgRVO != null && holidayMsgRVO.isDlvHolidayMsgYn()) {
						DATA10 = holidayMsgRVO.getDlvMsgHolidaysPhrsCnn();
					}
				} catch (Exception e) {
					LOG.error("연휴기간 알림톡/SMS 메시지 조회 오류:{}", e.toString());
				}
				
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("0394");
        		String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
        		
        		String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA6$", DATA6).replace("$DATA10$", DATA10);
        		String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA6$", DATA6).replace("$DATA10$", DATA10);
				
        		msgTmplSendParamMap.put("INSTPR_ID", 		orderMasterSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		orderMasterSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			customerRVO.getPhoneNo());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"0394");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"주문내역조회");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
				
			} else if ("order_present_accept_receiver".equalsIgnoreCase(smsKnd)) { // KSHOPSR-2205 선물하기 - 수락(수령인)
				// 템플릿에 매칭할 데이터 만들기
				PresentOrderInfoRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), PresentOrderInfoRVO.class);
				
				ordId = orderMasterSVO.getOrdId();
				
				// 주문자(DATA15)
				String DATA15 = orderMasterSVO.getOrderNm();
				
				// 상품명(DATA2)
				// sms전송을 위한 모바일상품명 조회 (주문번호로 배송예정일과 한번에 가져오는 방식을 하려 했으나 취소 교환 반품 일시 코드값 전달 문제로 각기 나눔) jira-130, 160
				String prdId = orderMasterSVO.getPrdList().get(0).getPrdId();
				
				String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
				if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
				    mobilePrdNm = orderMasterSVO.getPrdList().get(0).getPrdNm();
				}
				String DATA2 = mobilePrdNm + (orderMasterSVO.getPrdList().size()>1?"외 "+(orderMasterSVO.getPrdList().size()-1)+"건":"");
				
				// 배송지 (DATA11)
				String DATA11 = orderMasterSVO.getBscAddr().concat(orderMasterSVO.getDtlAddr());
						
				// 주문번호 (DATA9)
				String DATA9 = ordId;
				
				// KSHOPSR-15148 연휴기간 알림톡/SMS 발송방식 개선
				List<String> prdList = new ArrayList<>();
				for(PresentPrdListRVO prd : orderMasterSVO.getPrdList()) {
					if("N".equals(prd.getGfYn()) && !prdList.contains(prd.getPrdId())){
						prdList.add(prd.getPrdId());
					}
        		}
				
				// 도착예정일 (DATA10)
				String DATA10 = orderMasterSVO.getDeliveryDate();
				
				try {
					DlvCsHolidayMessageRVO holidayMsgRVO = codeService.selectDlvCsHolidayMessage(prdList);
					
					if (holidayMsgRVO != null && holidayMsgRVO.isDlvHolidayMsgYn()) {
						DATA10 = holidayMsgRVO.getDlvMsgHolidaysPhrsCnn();
					}
				} catch (Exception e) {
					LOG.error("연휴기간 알림톡/SMS 메시지 조회 오류:{}", e.toString());
				}
				
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("0393");
        		String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
        		
        		String talkMsg = template.replace("$DATA15$", DATA15+"님").replace("$DATA2$", DATA2).replace("$DATA11$", DATA11).replace("$DATA9$", DATA9).replace("$DATA10$", DATA10);
        		String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA2$", DATA2).replace("$DATA11$", DATA11).replace("$DATA9$", DATA9).replace("$DATA10$", DATA10);
				
        		msgTmplSendParamMap.put("INSTPR_ID", 		orderMasterSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		orderMasterSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			orderMasterSVO.getCngMblTelno());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"0393");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			}else if ("order_present_resend".equalsIgnoreCase(smsKnd)) { // KSHOPSR-2205 선물하기 - 알림톡재전송
				// 수령인에게 선물도착안내는 무조건 SMS로만 처리 
				msgTmplSendParamMap.put("BSC_SN_TP_CD", "00");
				customerRVO.setOrdInfoRcvTpCd("2");
				
				// 템플릿에 매칭할 데이터 만들기
				PresentOrderInfoRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), PresentOrderInfoRVO.class);
				ordId = orderMasterSVO.getOrdId();
				
				// 주문자
				String DATA15 = orderMasterSVO.getOrderNm();
				
				// 수령인 (DATA6)
				String DATA6 = orderMasterSVO.getCngNm();
				
				// 주문자 휴대폰번호 끝 4자리
				String DATA7 = customerRVO.getPhoneEchNo();
				
				// 선물URL
				String DATA8 = orderMasterSVO.getPresentShortUrl();
				
				// 선물수락기간(DATA5)
				// KSHOPSR-9508 [4월 시청자위원회] 선물하기 선물수락기한 기준 변경 / 선물하기 수락일 임박 문자·알림톡 생성 적용 (기존 5일에서 7일로 변경)
				Date acceptDate = DateUtil.addDate(orderMasterSVO.getOrderDate(),7);
        		String DATA5 = DateUtil.format(acceptDate,"yyyy-MM-dd");
    			
        		// 주문번호
        		String DATA9 = ordId;
        				
        		SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("0392");
        		String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
        		 
                String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA6$", DATA6).replace("$DATA7$", DATA7).replace("$DATA8$", DATA8).replace("$DATA5$", DATA5).replace("$DATA9$", DATA9);
        		String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA6$", DATA6).replace("$DATA7$", DATA7).replace("$DATA8$", DATA8).replace("$DATA5$", DATA5).replace("$DATA9$", DATA9);
                
                msgTmplSendParamMap.put("INSTPR_ID", 		orderMasterSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		orderMasterSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			orderMasterSVO.getCngMblTelno());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"0392");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("BTN_PARAM", 				DATA8);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"선물 받으러 가기");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			}else if ("order_present_refusal".equalsIgnoreCase(smsKnd)) { // KSHOPSR-2205 선물하기 - 선물거절 
				// 템플릿에 매칭할 데이터 만들기
				MypageOrderRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), MypageOrderRVO.class);

				ordId = orderMasterSVO.getOrdId();
				
				// 주문자(DATA15)
				String DATA15 = orderMasterSVO.getSndrNm();
				
				// 수령인(DATA6)
				String DATA6 = orderMasterSVO.getCstNm();
				
				// 상품명(DATA2)
				String prdId = orderMasterSVO.getProductList().get(0).getPrdId();
                
                String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
                
                if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
                    mobilePrdNm = orderMasterSVO.getProductList().get(0).getPrdNm();
                }
                
                String DATA2 = mobilePrdNm + (orderMasterSVO.getProductList().size()>1?"외 "+orderMasterSVO.getProductList().size()+"건":"");
                
                // 환불금액(DATA17)
                int claimAmt = 0;
                for (OrderPaySVO pay : orderMasterSVO.getPayCancelList()) {
                    claimAmt = claimAmt + Integer.parseInt(pay.getClaimAmt());
                }
                String DATA17 = StringUtil.setComma(String.valueOf(claimAmt));

                // 결제금액(DATA3)
                String DATA3 = StringUtil.setComma(String.valueOf(claimAmt));
                
                String msgTmplSeq = "0398";
				String DATA18 = ""; //환불결제수단
				
				for (OrderPaySVO pay : orderMasterSVO.getPayCancelList()) {
					if ("51".equals(pay.getPayMnsCtlId()) || PgConstants.RFN_FLAG_VAL_ALPHAPAY_CARD.equals(pay.getPayMnsCtlId()) || PgConstants.RFN_FLAG_VAL_APP_CARD.equals(pay.getPayMnsCtlId())) {	//카드주문취소
						msgTmplSeq = "0398";
						DATA18 = pay.getPayMnsNm();
						break;
					}
					//KSHOPSR-2243
					if ("55".equals(pay.getPayMnsCtlId())) {   //적립금
                        msgTmplSeq = "0401";
                        DATA18 = pay.getPayMnsNm();
                        break;
                    }
					//81 : 카카오 82 : 삼성페이 83 : k뱅크 84 : 네이버페이   , 68:알파포인트, 88:알파페이(계좌) 
					if ("81".equals(pay.getPayMnsCtlId()) || "82".equals(pay.getPayMnsCtlId()) || "83".equals(pay.getPayMnsCtlId()) || "84".equals(pay.getPayMnsCtlId()) || "68".equals(pay.getPayMnsCtlId())
							|| "88".equals(pay.getPayMnsCtlId())
							|| "90".equals(pay.getPayMnsCtlId())|| "91".equals(pay.getPayMnsCtlId())|| "92".equals(pay.getPayMnsCtlId())

						) {
                        msgTmplSeq = "0400";
                        DATA18 = pay.getPayMnsNm();
                        break;
                    }
				}
				
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate(msgTmplSeq);
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				
				String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA6$", DATA6).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA17$", DATA17).replace("$DATA18$", DATA18);
	            String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA6$", DATA6).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA17$", DATA17).replace("$DATA18$", DATA18);
				
	            msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			smsSVO.getCustPhoneNum());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	msgTmplSeq);
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"취소내역조회");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			}else if ("order_present_cancel".equalsIgnoreCase(smsKnd)) { // KSHOPSR-2205 선물하기 - 주문자취소 
				// 템플릿에 매칭할 데이터 만들기
				MypageOrderRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), MypageOrderRVO.class);

				ordId = orderMasterSVO.getOrdId();
				
				// 주문자(DATA15)
				String DATA15 = orderMasterSVO.getSndrNm();
				
				// 취소일자
				String DATA19 = DateUtil.getToday("yyyy-MM-dd");
				
				// 상품명(DATA2)
				String prdId = orderMasterSVO.getProductList().get(0).getPrdId();
                
                String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
                
                if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
                    mobilePrdNm = orderMasterSVO.getProductList().get(0).getPrdNm();
                }
                
                String DATA2 = mobilePrdNm + (orderMasterSVO.getProductList().size()>1?"외 "+orderMasterSVO.getProductList().size()+"건":"");
                
                // 환불금액(DATA17)
                int claimAmt = 0;
                for (OrderPaySVO pay : orderMasterSVO.getPayCancelList()) {
                    claimAmt = claimAmt + Integer.parseInt(pay.getClaimAmt());
                }
                String DATA17 = StringUtil.setComma(String.valueOf(claimAmt));

                // 결제금액(DATA3)
                String DATA3 = StringUtil.setComma(String.valueOf(claimAmt));
                
                String msgTmplSeq = "0406";	//주문취소
				String DATA18 = ""; //환불결제수단
				
				for (OrderPaySVO pay : orderMasterSVO.getPayCancelList()) {
					if ("51".equals(pay.getPayMnsCtlId()) || PgConstants.RFN_FLAG_VAL_ALPHAPAY_CARD.equals(pay.getPayMnsCtlId()) || PgConstants.RFN_FLAG_VAL_APP_CARD.equals(pay.getPayMnsCtlId())) {	//카드주문취소 
						msgTmplSeq = "0406";
						DATA18 = pay.getPayMnsNm();
						break;
					}
					//KSHOPSR-2243
					if ("55".equals(pay.getPayMnsCtlId())) {   //적립금 
                        msgTmplSeq = "0409";
                        DATA18 = pay.getPayMnsNm();
                        break;
                    }
					//81 : 카카오 82 : 삼성페이 83 : k뱅크 84 : 네이버페이  , 88:알파페이(계좌) 
					if ("81".equals(pay.getPayMnsCtlId()) || "82".equals(pay.getPayMnsCtlId()) || "83".equals(pay.getPayMnsCtlId()) || "84".equals(pay.getPayMnsCtlId()) || "68".equals(pay.getPayMnsCtlId())
							|| "88".equals(pay.getPayMnsCtlId())|| "90".equals(pay.getPayMnsCtlId())|| "91".equals(pay.getPayMnsCtlId())|| "92".equals(pay.getPayMnsCtlId())
						) {
                        msgTmplSeq = "0407";
                        DATA18 = pay.getPayMnsNm(); 
                        break;
                    }
				}
				
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate(msgTmplSeq);
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String talkMsg = null;
				String smsMsg = null;
				
				if ("0406".equals(msgTmplSeq)) {
					talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA19$", DATA19).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA17$", DATA17);
		            smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA19$", DATA19).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA17$", DATA17);
				} else {
					talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA19$", DATA19).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA17$", DATA17).replace("$DATA18$", DATA18);
		            smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA19$", DATA19).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA17$", DATA17).replace("$DATA18$", DATA18);
				}
				 
				
				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			smsSVO.getCustPhoneNum());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	msgTmplSeq);
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"취소내역조회");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			}else if ("order_present_cancel_receiver".equalsIgnoreCase(smsKnd)) { // KSHOPSR-2205 선물하기 - 주문자취소 or 선물거절시 수령인에게 전달 
				// 템플릿에 매칭할 데이터 만들기
				MypageOrderRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), MypageOrderRVO.class);

				ordId = orderMasterSVO.getOrdId();
				
				// 주문자(DATA15)
				String DATA15 = orderMasterSVO.getSndrNm();
				
				// 수령인(DATA6)
				String DATA6 = orderMasterSVO.getCstNm();
				
				// 상품명(DATA2)
				String prdId = orderMasterSVO.getProductList().get(0).getPrdId();
                
                String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
                
                if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
                    mobilePrdNm = orderMasterSVO.getProductList().get(0).getPrdNm();
                }
                
                String DATA2 = mobilePrdNm + (orderMasterSVO.getProductList().size()>1?"외 "+orderMasterSVO.getProductList().size()+"건":"");
                
                SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("0410");
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				
				String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA2$", DATA2).replace("$DATA6$", DATA6);
	            String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA2$", DATA2).replace("$DATA6$", DATA6);
				
	            msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			orderMasterSVO.getCstPhoneNo());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"0410");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			}
			/* KSHOPSR-11880 선물하기 출고전취소 문자/알림톡 생성 및 연동 요청 (주문자) */
			else if ("order_present_delivery_cancel".equalsIgnoreCase(smsKnd)) {
				// 템플릿에 매칭할 데이터 만들기
				MypageOrderRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), MypageOrderRVO.class);

				ordId = orderMasterSVO.getOrdId();
				
				// 주문자(DATA15)
				String DATA15 = orderMasterSVO.getSndrNm();
				
				// 취소일자
				String DATA19 = DateUtil.getToday("yyyy-MM-dd");
				
				// 상품명(DATA2)
				String prdId = orderMasterSVO.getProductList().get(0).getPrdId();
                
                String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
                
                if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
                    mobilePrdNm = orderMasterSVO.getProductList().get(0).getPrdNm();
                }
                
                String DATA2 = mobilePrdNm + (orderMasterSVO.getProductList().size()>1?"외 "+orderMasterSVO.getProductList().size()+"건":"");
                
                SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("0863"); //선물_주문_출고전취소안내(주문자)
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				
				String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA19$", DATA19).replace("$DATA2$", DATA2);
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA19$", DATA19).replace("$DATA2$", DATA2);
				
				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			smsSVO.getCustPhoneNum());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"0863");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				//msgTmplSendParamMap.put("URL", 				mypageUrl);
				//msgTmplSendParamMap.put("URL_BUTTON_TXT",	"취소내역조회");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			}
			/* KSHOPSR-11880 선물하기 출고전취소 문자/알림톡 생성 및 연동 요청 (수령자) */
			else if ("order_present_delivery_cancel_receiver".equalsIgnoreCase(smsKnd)) {
				// 템플릿에 매칭할 데이터 만들기
				MypageOrderRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), MypageOrderRVO.class);

				ordId = orderMasterSVO.getOrdId();
				
				// 주문자(DATA15)
				String DATA15 = orderMasterSVO.getSndrNm();
				
				// 수령인(DATA6)
				String DATA6 = orderMasterSVO.getCstNm();
				
				// 상품명(DATA2)
				String prdId = orderMasterSVO.getProductList().get(0).getPrdId();
                
                String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
                
                if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
                    mobilePrdNm = orderMasterSVO.getProductList().get(0).getPrdNm();
                }
                
                String DATA2 = mobilePrdNm + (orderMasterSVO.getProductList().size()>1?"외 "+orderMasterSVO.getProductList().size()+"건":"");
                
                SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("0864"); //선물_주문_출고전취소안내(수령자)
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				
				String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA2$", DATA2).replace("$DATA6$", DATA6);
	            String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA2$", DATA2).replace("$DATA6$", DATA6);
				
	            msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			orderMasterSVO.getCstPhoneNo());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"0864");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			}else if("gf_rcv_accept_period_expire".equals(smsKnd)) {
				/**
				 --402	신용카드
					안녕하세요 $DATA15$ 고객님!
					선물 수락일이 경과되어 $DATA6$님께 보내신 선물이 취소되었습니다.

					카드사 취소는 3~5일 내 처리될 예정입니다..

					다음에 더 좋은 상품으로 다시 찾아뵐게요^^
					항상 저희 KT알파 쇼핑을 이용해 주셔서 감사합니다.

					▶상품명 : $DATA2$
					▶결제금액 : $DATA3$
					▶환불예정금액 : $DATA17$
					▶환불결제수단 : $DATA18$
					
				 --403	실시간계좌이체
					안녕하세요 $DATA15$ 고객님!
					선물 수락일이 경과되어 $DATA6$님께 보내신 선물이 취소되었습니다.

					환불은 영업일기준 2~3일 내 입금될 예정입니다.

					다음에 더 좋은 상품으로 다시 찾아뵐게요^^
					항상 저희 KT알파 쇼핑을 이용해 주셔서 감사합니다.

					▶상품명 : $DATA2$
					▶결제금액 : $DATA3$
					▶환불예정금액 : $DATA17$
					▶환불결제수단 : $DATA18$
					
				 --404	간편결제
					안녕하세요 $DATA15$ 고객님!
					선물 수락일이 경과되어 $DATA6$님께 보내신 선물이 취소되었습니다.

					결제 취소는 영업일기준 2~3일 내 처리될 예정입니다.

					다음에 더 좋은 상품으로 다시 찾아뵐게요^^
					항상 저희 KT알파 쇼핑을 이용해 주셔서 감사합니다.

					▶상품명 : $DATA2$
					▶결제금액 : $DATA3$
					▶환불예정금액 : $DATA17$
					▶환불결제수단 : $DATA18$
					
				--405	적립금
				
					안녕하세요 $DATA15$ 고객님!
					선물 수락일이 경과되어 $DATA6$님께 보내신 선물이 취소되었습니다.

					적립금 사용취소는 영업일 기준 3~4일내 처리될 예정입니다. 

					다음에 더 좋은 상품으로 다시 찾아뵐게요^^
					항상 저희 KT알파 쇼핑을 이용해 주셔서 감사합니다.

					▶상품명 : $DATA2$
					▶결제금액 : $DATA3$
					▶환불예정금액 : $DATA17$
					▶환불결제수단 : $DATA18$
				 **/
					
				// 템플릿에 매칭할 데이터 만들기
				MypageOrderRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), MypageOrderRVO.class);

				ordId = orderMasterSVO.getOrdId();
				
				String DATA15 = smsSVO.getSndrNm();
				String DATA6 = smsSVO.getAcprNm();
				
				String prdId = orderMasterSVO.getProductList().get(0).getPrdId();
				
				String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
				
				if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
					mobilePrdNm = orderMasterSVO.getProductList().get(0).getPrdNm();
				}
				
				String DATA2 = mobilePrdNm + (orderMasterSVO.getProductList().size()>1?"외 "+orderMasterSVO.getProductList().size()+"건":"");
				
				//환불금액
				int claimAmt = 0;
				
				for (OrderPaySVO pay : orderMasterSVO.getPayCancelList()) {
					claimAmt = claimAmt + Integer.parseInt(pay.getClaimAmt());
				}
				
				//결제 금액이 곧 환불 금액
				String DATA3 = StringUtil.setComma(String.valueOf(claimAmt));
				String DATA17 = StringUtil.setComma(String.valueOf(claimAmt));
				String DATA18 = "";

				SMSTemplateRVO sMSTemplateRVO = new SMSTemplateRVO();
				String msgTmplSeq = "402";	//주문취소
				String template = "";
				
				for (OrderPaySVO pay : orderMasterSVO.getPayCancelList()) {
					if ("51".equals(pay.getPayMnsCtlId()) || PgConstants.RFN_FLAG_VAL_ALPHAPAY_CARD.equals(pay.getPayMnsCtlId()) || PgConstants.RFN_FLAG_VAL_APP_CARD.equals(pay.getPayMnsCtlId())) {	//카드주문취소 MSG_TMPL_SEQ=222
						msgTmplSeq = "402";
						DATA18 = pay.getPayMnsNm();
						break;
					}
/*					if ("52".equals(pay.getPayMnsCtlId())) {	//현금주문취소 MSG_TMPL_SEQ=223
						msgTmplSeq = "403";
						DATA18 = pay.getPayMnsIdNm();
						break;
					}*/
					//KSHOPSR-2243
					if ("55".equals(pay.getPayMnsCtlId())) {   //적립금 MSG_TMPL_SEQ=271
						msgTmplSeq = "405";
						DATA18 = pay.getPayMnsNm();
						break;
					}
					//81 : 카카오 82 : 삼성페이 83 : k뱅크 84 : 네이버페이, 88:알파페이(계좌)    MSG_TMPL_SEQ=118 (현재 템플릿이 없으므로 기존 템플릿으로 나중에 수정)
					if ("81".equals(pay.getPayMnsCtlId()) || "82".equals(pay.getPayMnsCtlId()) || "83".equals(pay.getPayMnsCtlId()) || "84".equals(pay.getPayMnsCtlId()) || "68".equals(pay.getPayMnsCtlId())
							|| "88".equals(pay.getPayMnsCtlId())|| "90".equals(pay.getPayMnsCtlId())|| "91".equals(pay.getPayMnsCtlId())|| "92".equals(pay.getPayMnsCtlId())
						) {
						msgTmplSeq = "404";
						DATA18 = pay.getPayMnsNm();
						break;
					}
				}
				
				sMSTemplateRVO = messageMapper.getSmsTemplate(msgTmplSeq);
				template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				
				String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA6$", DATA6).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA17$", DATA17).replace("$DATA18$", DATA18);
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA6$", DATA6).replace("$DATA2$", DATA2).replace("$DATA3$", DATA3).replace("$DATA17$", DATA17).replace("$DATA18$", DATA18);
				
				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			smsSVO.getCustPhoneNum());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	msgTmplSeq);
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"취소내역조회");
				msgTmplSendParamMap.put("SCHEDULE_TYPE",	"1");
				msgTmplSendParamMap.put("SEND_DATE", new SimpleDateFormat("yyyyMMdd090000").format(new Date()));
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
				
			}else if("gf_rcipt_accept_period_expire".equals(smsKnd)) {
				/**
				 --411	수령인
					$DATA6$님, 선물 수락일이 경과되어 $DATA15$님께서 보내신 선물이 취소되었습니다.

					▶상품명 : $DATA2$
				 **/
					
				// 템플릿에 매칭할 데이터 만들기
				MypageOrderRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), MypageOrderRVO.class);

				ordId = orderMasterSVO.getOrdId();
				
				String prdId = orderMasterSVO.getProductList().get(0).getPrdId();
				
				String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
				
				if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
					mobilePrdNm = orderMasterSVO.getProductList().get(0).getPrdNm();
				}
				
				String DATA2 = mobilePrdNm + (orderMasterSVO.getProductList().size()>1?"외 "+orderMasterSVO.getProductList().size()+"건":"");
				
				SMSTemplateRVO sMSTemplateRVO = new SMSTemplateRVO();
				String msgTmplSeq = "411";	//주문취소
				String template = "";
				
				sMSTemplateRVO = messageMapper.getSmsTemplate(msgTmplSeq);
				template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				
				String talkMsg = template.replace("$DATA6$", smsSVO.getAcprNm()).replace("$DATA15$", smsSVO.getSndrNm()).replace("$DATA2$", DATA2);
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA6$", smsSVO.getAcprNm()).replace("$DATA15$", smsSVO.getSndrNm()).replace("$DATA2$", DATA2);
				
				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			smsSVO.getCustPhoneNum());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	msgTmplSeq);
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				"");
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"");
				msgTmplSendParamMap.put("SCHEDULE_TYPE",	"1");
				msgTmplSendParamMap.put("SEND_DATE", new SimpleDateFormat("yyyyMMdd090000").format(new Date()));
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			} else if ("order_present_ecoupon_send".equalsIgnoreCase(smsKnd)) { // E쿠폰 선물하기 - 수령인에서 선물도착안내 
				// 템플릿에 매칭할 데이터 만들기
				OrderMasterSVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), OrderMasterSVO.class);
				ordId = orderMasterSVO.getOrdId();
				
				// 주문자
				String DATA15 = orderMasterSVO.getChSndrNm();
				
				// 수령인 (DATA6)
				String DATA6 = orderMasterSVO.getPresentReceiverNm();
				
				// 주문자 휴대폰번호 끝 4자리
				String DATA7 = customerRVO.getPhoneEchNo();
				
				// 선물URL
				String DATA8 = orderMasterSVO.getPresentShortUrl();
				
        		// 주문번호
        		String DATA9 = ordId;
        				
        		SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("0496");
        		String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
        		 
                String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA6$", DATA6).replace("$DATA7$", DATA7).replace("$DATA8$", DATA8).replace("$DATA9$", DATA9);
        		String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA6$", DATA6).replace("$DATA7$", DATA7).replace("$DATA8$", DATA8).replace("$DATA9$", DATA9);
                
				msgTmplSendParamMap.put("INSTPR_ID", 		orderMasterSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		orderMasterSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			orderMasterSVO.getPresentSendPhoneNo());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ", 	"0496");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("BTN_PARAM", 				DATA8);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"선물 확인하러 가기");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			} else if("all_mkt".equalsIgnoreCase(smsKnd)) {    // 제휴 마케팅 문자 발송 추가 2022-03-21 by Andrew Kim
				// 제휴 마케팅 문자/알림톡 발송 데이터 생성
				OrderMasterSVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), OrderMasterSVO.class);

				String DATA15 = orderMasterSVO.getNonCstNm();    // 고객명
				//String linkUrl = smsSVO.getAllMktLinkUrl();    // 링크 주소
				String msgTmplSeq = "";    // 메시지 템플릿 번호
				// 메시지 템플릿 번호값이 있으면 해당 값 사용, 없으면 기본 값 사용
				if(null != smsSVO.getMsgTmplSeq() && !"".equals(smsSVO.getMsgTmplSeq())) {
					msgTmplSeq =  smsSVO.getMsgTmplSeq();
				} else {
					msgTmplSeq = "607";    // 마케팅 문자/알림톡 기본 메시지 템플릿 번호
				}

				String callBack = "";
				if(null != smsSVO.getCallBack() && !"".equals(smsSVO.getCallBack())) {
					callBack = smsSVO.getCallBack();
				} else {
					callBack = "1899-2211";
				}

				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate(msgTmplSeq);
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();

				String talkMsg = template;
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn();

				msgTmplSendParamMap.put("INSTPR_ID", orderMasterSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", orderMasterSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", StringUtils.isBlank(orderMasterSVO.getNonCstPhoneNo())?customerRVO.getPhoneNo():orderMasterSVO.getNonCstPhoneNo());
				msgTmplSendParamMap.put("MSG_TMPL_SEQ",	msgTmplSeq);
				msgTmplSendParamMap.put("MSG", "1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT", "");
				msgTmplSendParamMap.put("CALLBACK", callBack);
				msgTmplSendParamMap.put("FAILED_MSG", smsMsg); //알림톡 발송실패시 SMS발송 메세지.
				msgTmplSendParamMap.put("SCHEDULE_TYPE", smsSVO.getScheduleType());    // 마케팅 문자 발송을 위한 스케줄 유형 추가 2023-02-10 by Andrew Kim
				msgTmplSendParamMap.put("SEND_DATE", smsSVO.getSendDate());    // 마케팅 문자 발송을 위한 발송일자 추가 2023-02-10 by Andrew Kim
				msgTmplSendParamMap.put("DST_STD_REF_VAL", smsSVO.getCustId());    // 마케팅 문자 발송을 위한 고객아이디 추가 2023-02-13 by Andrew Kim
			} else if("update_rcvr_agrm".equals(smsKnd)) {				
				// 템플릿 불러오기
				String msgTmplSeq = "";
				if(null != smsSVO.getMsgTmplSeq() && !"".equals(smsSVO.getMsgTmplSeq())) {
					msgTmplSeq =  smsSVO.getMsgTmplSeq();
				}

//				LOG.info("MessageService.sendSms smsSVO.toString() : {}", smsSVO.toString());
				LOG.info("MessageService.sendSms msgTmplSeq : {}", msgTmplSeq);

				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate(msgTmplSeq);
				
				String talkMsg = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn();
				
				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			custPhoneNo);
				msgTmplSendParamMap.put("MSG_TMPL_SEQ",		msgTmplSeq);
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"마이쇼핑");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			} else if ("update_nght_rcvr_agrm".equals(smsKnd)) { 
				// 템플릿 불러오기
				String msgTmplSeq = "";
				if(null != smsSVO.getMsgTmplSeq() && !"".equals(smsSVO.getMsgTmplSeq())) {
					msgTmplSeq =  smsSVO.getMsgTmplSeq();
				}
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate(msgTmplSeq);
				
				String DATA1 = new SimpleDateFormat("yyyy.MM.dd HH:mm").format(new Date());
				String talkMsg = sMSTemplateRVO.getAlimtalkMsgTmplCnn().contains("$DATA1$") ? sMSTemplateRVO.getAlimtalkMsgTmplCnn().replace("$DATA1$", DATA1) : sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().contains("$DATA1$") ? sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA1$", DATA1) : sMSTemplateRVO.getDstMsgTmplCnn();
				
				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			custPhoneNo);
				msgTmplSendParamMap.put("MSG_TMPL_SEQ",		msgTmplSeq);
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"마이쇼핑");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			} else if ("pay_change_bank".equals(smsKnd)) { // 결제변경(무통장 -> 무통장)
				OrderMasterSVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), OrderMasterSVO.class);
				ordId = orderMasterSVO.getOrdId();
				
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("0693");
        		String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
        		
        		// 주문자
				String DATA15 = orderMasterSVO.getNonCstNm();
				
				// 주문일자
				OrderProductSVO ordInfo = messageMapper.getDlvArrDtmByAlim(ordId);
				String DATA12 = ordInfo.getOrdDtm();
				
				// 상품명
				String prdId = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdId();
				
				String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
				if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
				    mobilePrdNm = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdNm();
				}

				String DATA2 = mobilePrdNm + (orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().size()>1?"외 "+(orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().size()-1)+"건":"");
				
				String DATA6 = orderMasterSVO.getOrderPaySVO().getPayMnsIdNm();
				String DATA7 = aes256Cipher.decrypt(orderMasterSVO.getOrderPaySVO().getPayMnsIdNo());
				String DATA8 = StringUtil.setComma(orderMasterSVO.getOrderPaySVO().getClaimAmt().toString());
				String DATA9 = "";
				
				try {
					DATA9 = DateUtil.getStringToDate(orderMasterSVO.getOrderPaySVO().getPayiArrDate(), "yyyy-MM-dd");
				} catch (ParseException e) {
					LOG.warn(e.getMessage(), e);
				}
				
				LOG.info(">>DATA15:{}, DATA12:{}, DATA2:{}, DATA6:{}, DATA7:{}, DATA8:{}, DATA9:{}",DATA15,DATA12, DATA2,DATA6,DATA7,DATA8,DATA9);
                String talkMsg = template.replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA6$", DATA6).replace("$DATA7$", DATA7).replace("$DATA8$", DATA8).replace("$DATA9$", DATA9);
        		String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA12$", DATA12).replace("$DATA2$", DATA2).replace("$DATA6$", DATA6).replace("$DATA7$", DATA7).replace("$DATA8$", DATA8).replace("$DATA9$", DATA9);
             
				
				msgTmplSendParamMap.put("INSTPR_ID", 		orderMasterSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		orderMasterSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			custPhoneNo);
				msgTmplSendParamMap.put("MSG_TMPL_SEQ",		"0693");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("URL", 				mypageUrl);
				msgTmplSendParamMap.put("URL_BUTTON_TXT",	"마이쇼핑");
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg); //알림톡 발송실패시 SMS발송 메세지.
			} else if ("join".equals(smsKnd)) {	// 2024.04.19 추가 회원가입
				// 템플릿 불러오기
				String msgTmplSeq = "0072";	
				if (CodeConstants.YN_Y.equals(customerRVO.getPayboocYn())) {
					msgTmplSeq = "962";
				} 
				
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate(msgTmplSeq);
				
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
        		
				String Data1 = smsSVO.getCustName();
				String talkMsg = "";
				if (StringUtil.isNotEmpty(template)) {
					talkMsg = template.replace("$DATA1$", Data1);
				}
        		String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA1$", Data1);
				
        		msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			custPhoneNo);
				msgTmplSendParamMap.put("MSG_TMPL_SEQ",		msgTmplSeq);
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg);
			} else if ("alpha_point_charge".equals(smsKnd)) {	// 알파포인트 충전
				// 템플릿 불러오기
				String msgTmplSeq = "1176";

				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate(msgTmplSeq);

				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();

				OrderMasterSVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), OrderMasterSVO.class);

				String Data15 = orderMasterSVO.getNonCstNm();
				String Data12 = DateUtil.getToday("yyyy-MM-dd");
				String Data26 = orderMasterSVO.getApplyAlphaPnAmt();
				String Data27 = orderMasterSVO.getUsePssAlphaPnAmt();

				String talkMsg = template.replace("$DATA12$", Data12).replace("$DATA26$", Data26).replace("$DATA27$", Data27).replace("$DATA15$", Data15);
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA12$", Data12).replace("$DATA26$", Data26).replace("$DATA27$", Data27).replace("$DATA15$", Data15);

				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			custPhoneNo);
				msgTmplSendParamMap.put("MSG_TMPL_SEQ",		msgTmplSeq);
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg);
			} else if ("alpha_point_charge_cancel".equals(smsKnd)) {	// 알파포인트 충전 취소
				// 템플릿 불러오기
				String msgTmplSeq = "1177";

				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate(msgTmplSeq);

				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();

				MypageOrderRVO mypageOrderRVO = objectMapper.convertValue(smsSVO.getData(), MypageOrderRVO.class);

				String Data15 = smsSVO.getCustName();
				String Data16 = DateUtil.getToday("yyyy-MM-dd");
				String Data25 = mypageOrderRVO.getApplyAlphaPnAmt();
				String Data26 = mypageOrderRVO.getUsePssAlphaPnAmt();

				String talkMsg = template.replace("$DATA16$", Data16).replace("$DATA25$", Data25).replace("$DATA26$", Data26).replace("$DATA15$", Data15);
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA16$", Data16).replace("$DATA25$", Data25).replace("$DATA26$", Data26).replace("$DATA15$", Data15);

				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			custPhoneNo);
				msgTmplSendParamMap.put("MSG_TMPL_SEQ",		msgTmplSeq);
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg);
			} else if ("gift_reservation_change".equals(smsKnd)) {	// 기프티쇼예약변경
				// 템플릿 불러오기
				String msgTmplSeq = "1127";

				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate(msgTmplSeq);

				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();

				MypageECouponDateSVO mypageECouponDateSVO = objectMapper.convertValue(smsSVO.getData(), MypageECouponDateSVO.class);

				String Data15 = smsSVO.getCustName();
				String Data2 = mypageECouponDateSVO.getPrdNm();
				String Data16 = DateUtil.getToday("yyyy-MM-dd");
				String Data25 = mypageECouponDateSVO.getBkgDstDtm();

				String talkMsg = template.replace("$DATA2$", Data2).replace("$DATA16$", Data16).replace("$DATA25$", Data25).replace("$DATA15$", Data15);
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA2$", Data2).replace("$DATA16$", Data16).replace("$DATA25$", Data25).replace("$DATA15$", Data15);

				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			custPhoneNo);
				msgTmplSendParamMap.put("MSG_TMPL_SEQ",		msgTmplSeq);
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg);
			} else if ("mbs_msg_send_report_114".equals(smsKnd)) { // 250923 추가 MBS에서 전달한 수신결과리포트(E쿠폰 발송 결과)코드가 114인 경우
                // 템플릿 불러오기
                String msgTmplSeq = "1181";

                SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate(msgTmplSeq);

                String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();

                GiftiShowMessageSendCallBackRVO giftiShowMessageSendCallBackRVO = objectMapper.convertValue(smsSVO.getData(), GiftiShowMessageSendCallBackRVO.class);

                String senderTelNo = giftiShowMessageSendCallBackRVO.getSenderTelNo();

                String Data15 = giftiShowMessageSendCallBackRVO.getSenderNm();

                String talkMsg = template.replace("$DATA15$", Data15);
                String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", Data15);

                msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
                msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
                if (Objects.equals(senderTelNo, "") || senderTelNo.isEmpty()) {
                    LOG.info("[메시지 템플릿 1181 발송 번호] === {}", custPhoneNo); // 발송전화번호가 파라미터에 없을 경우
                    msgTmplSendParamMap.put("PHONE", 			custPhoneNo);   // 주문자 기본배송지 전화번호
                } else {
                    LOG.info("[메시지 템플릿 1181 발송 번호] === {}",senderTelNo); // 파라미터로 전달된 발송전화번호
                    msgTmplSendParamMap.put("PHONE", 			senderTelNo);
                }
                msgTmplSendParamMap.put("MSG_TMPL_SEQ",		msgTmplSeq);
                msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
                msgTmplSendParamMap.put("FAILED_MSG",		smsMsg);

            } else if ("order_ecpn_cancel".equals(smsKnd)){
				/**
				 안녕하세요 $DATA15$ 고객님!
				 구매하신 기프티쇼가 정상적으로 취소되었습니다.

				 ▶상품명 : $DATA2$
				 ▶접수일자 : $DATA16$
				 ▶발송예정일시 : $DATA25$
				 */

				// 수령인에게 선물취소안내는 알림톡 우선 처리
				msgTmplSendParamMap.put("BSC_SN_TP_CD", "01");
				customerRVO.setOrdInfoRcvTpCd("1");

				// 템플릿에 매칭할 데이터 만들기
				MypageOrderRVO orderMasterSVO = objectMapper.convertValue(smsSVO.getData(), MypageOrderRVO.class);

				ordId = orderMasterSVO.getOrdId();
				OrderProductSVO ordInfo = messageMapper.getDlvArrDtmByAlim(ordId);

				// 보내는 사람
				String DATA15 = ordInfo.getSndrNm();
				// 접수일자
				String DATA16 = DateUtil.getToday("yyyy-MM-dd");
				// 상품명
				String prdId = orderMasterSVO.getProductList().get(0).getPrdId();
				String mobilePrdNm = StringUtil.unEscapeString(messageMapper.getMobilePrdNmBySms(prdId));
				if (StringUtil.isEmpty(mobilePrdNm) || mobilePrdNm == null) {
					mobilePrdNm = orderMasterSVO.getProductList().get(0).getPrdNm();
				}
				String DATA2 = mobilePrdNm;
				// 발송예정일시
				String DATA25 = orderMasterSVO.getBkgDstDtm();
				// 템플릿 불러오기
				SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate("1126");
				String template = sMSTemplateRVO.getAlimtalkMsgTmplCnn();
				String talkMsg = template.replace("$DATA16$", DATA16).replace("$DATA15$", DATA15).replace("$DATA2$", DATA2).replace("$DATA25$", DATA25);
				String smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA16$", DATA16).replace("$DATA15$", DATA15).replace("$DATA2$", DATA2).replace("$DATA25$", DATA25);

				msgTmplSendParamMap.put("INSTPR_ID", 		smsSVO.getInstprId());
				msgTmplSendParamMap.put("MDFPR_ID", 		smsSVO.getMdfprId());
				msgTmplSendParamMap.put("PHONE", 			custPhoneNo);
				msgTmplSendParamMap.put("MSG_TMPL_SEQ",		"1126");
				msgTmplSendParamMap.put("MSG", 				"1".equals(customerRVO.getOrdInfoRcvTpCd())?talkMsg:smsMsg);
				msgTmplSendParamMap.put("FAILED_MSG",		smsMsg);
			}
			
			try {
	            //ResponseEntity<RestResponse<Map<String, Object>>> restResponse = ((ResponseEntity<RestResponse<Map<String, Object>>>) restUtil.sendPOSTRestFul(boApiUrl + "/message/msgSend", msgTmplSendParamMap, Map.class, restUtil.getHeader()));
	
	            HttpHeaders headers = new HttpHeaders();
	            headers.setContentType(MediaType.APPLICATION_JSON_UTF8);
	            
	            HttpEntity<Object> entity = new HttpEntity<Object>(headers);
	            
	            //KSHOPSR-2409
                msgTmplSendParamMap.put("DST_STD_TP_CD",    "00");/* 발송기준구분코드 00:주문번호,05:기타,04:임직원,03:협력사,02:고객단위,01:상품단위*/
				if("all_mkt".equalsIgnoreCase(smsKnd)) {

				} else {
					msgTmplSendParamMap.put("DST_STD_REF_VAL", ordId);
				}
			
	            MultiValueMap<String, Object> mvMap = new LinkedMultiValueMap<String, Object>();
	            Set<String> keySet = msgTmplSendParamMap.keySet();
	            for( String key : keySet ) {
	                mvMap.add(key, msgTmplSendParamMap.get(key));
	            }
	            restTemplate.setRequestFactory(getClientHttpRequestFactory());
	            resultMap = restTemplate.postForObject(boApiUrl + "/message/workMsgSend", mvMap, Map.class); // /msgSend /workMsgSend
	            
	            LOG.info("MessageService.sendSms msgTmplSendParamMap : {}", msgTmplSendParamMap.toString());
	            LOG.info("MessageService.sendSms resultMap : {}", resultMap.toString());
	            
	            if (resultMap != null && resultMap.get("success") != null && !"true".equals(resultMap.get("success").toString())) {
	            	LOG.error("ERROR - sendSms");
	            }else {
	            	LOG.debug("SUCCESS - sendSms");
	            }
	
	        } catch (ResourceAccessException e) {
	            if (e.getCause() instanceof RestException) {
	                throw (RestException) e.getCause();
	            } else {
	                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	            }
	        } catch (Exception e) {
	            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
	        }
		}
		
		
		return new SMSSendRVO();
	}

	private ClientHttpRequestFactory getClientHttpRequestFactory() {
	    HttpComponentsClientHttpRequestFactory clientHttpRequestFactory
	            = new HttpComponentsClientHttpRequestFactory();
	    clientHttpRequestFactory.setConnectTimeout(5000);
	    clientHttpRequestFactory.setConnectionRequestTimeout(5000);
	    return clientHttpRequestFactory;
	}
}
