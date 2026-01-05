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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.annotation.IntegrityConstraint;
import com.kth.nkshop.emc.common.exception.OrderErrorCodeException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.*;
import com.kth.nkshop.emtc.cstord.api.service.*;
import com.kth.nkshop.emtc.domain.common.MhowsResult;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.address.DlvMsgHsrRVO;
import com.kth.nkshop.emtc.domain.cst.address.DlvMsgHsrSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.ktm.KTMRVO;
import com.kth.nkshop.emtc.domain.cst.ktm.KtMembersApiRequest;
import com.kth.nkshop.emtc.domain.cst.mail.MailSVO;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliveryDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.SpFulInvcStsCnlVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.SaveECouponLogSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.*;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.TaxRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.TaxSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardRVO;
import com.kth.nkshop.emtc.domain.giftishow.*;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeProductSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.CancelPayCdetSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponCancelSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.ResendEcouponSVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayCheckBodyTransRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.*;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderMappingSVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

/**
 * 클래스에 대한 상세 설명
 *
 * @author choijinu
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.21.    choijinu        최초작성
 *      </pre>
 *
 * @since 2019.03.21.
 */
@Service
public class MypageOrderServiceImpl implements MypageOrderService {

	private static final Logger LOG = LoggerFactory.getLogger(MypageOrderServiceImpl.class);
	private static final Logger orderLog = LoggerFactory.getLogger("order.MypageOrderServiceImpl");

	@Value("${mhows.mdcode}")
    private String mdcode;

	@Value("${mhows.alphapoint.mdcode}")
	private String alphaPointMdcode;

	@Value("${emtc.gateway.url}")
//	@Value("http://211.45.143.12:8180/emtcgw")
	private String gatewayUrl;

	@Autowired
	private Aes256Cipher cipher;

	@Autowired
    private MypageMapper mypageMapper;

	@Autowired
	private MypageOrderMapper mypageOrderMapper;

	@Autowired
	private MypageClaimMapper mypageClaimMapper;

	@Autowired
	private OrderPayMapper orderPayMapper;

	@Autowired
	private DeliveryFeeMapper deliveryFeeMapper;

	@Autowired
    private TempOrderMapper tempOrderMapper;

	@Autowired
	private DeliveryFeeServiceImpl deliveryFeeService;

	@Autowired
	private SimpleMypageServiceImpl simpleMypageService;

	@Autowired
	private MypagePayServiceImpl mypagePayService;

    @Autowired
    private MailService mailService;

    @Autowired
    private MessageService messageService;

	@Autowired
	private OrderMapper orderMapper;

	@Autowired
    private PgMidInfoMapper pgMidInfoMapper;

	@Autowired
	private RestUtil restUtil;

	@Autowired
    private AddressService addressService;

    @Autowired
    protected PresentOrderMapper presentOrderMapper;

    @Autowired
    private NaverPayService naverPayService;

	@Autowired
	private MypageTaxMapper mypageTaxMapper;

	@Autowired
	private GiftishowAlphaPointApiService giftishowAlphaPointApiService;

	@Autowired
	private GiftiShowAlphaPointMapper giftiShowAlphaPointMapper;

	@Autowired
	private EcouponService ecouponService;

	@Autowired
	private KTMembersService ktmService;

	@Autowired
	private GiftiShowGiftBoxService giftiShowGiftBoxService;

	@Autowired
	protected Aes256Cipher aes256Cipher;

	// 페이북 머니 전용 MID 
	@Value("${paybooc.kicc.mid}")
    private String payboocKiccMid;
    
    @Value("${paybooc.toss.mid}")
    private String payboocTossMid;
    
    @Value("${paybooc.smatro.mid}")
    private String payboocSmatroMid;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Autowired
	protected CustomerMapper customerMapper;

	@Autowired
	private GiftiShowMapper giftiShowMapper;

	/**
	 * 주문/배송조회 건수 조회
	 */
	@Override
	public MypageOrderStatusRVO searchOrderCount(MypageOrderStatusSVO svo) throws RestException {
		return mypageOrderMapper.selectOrderStatusCount(svo);
	}

	/**
	 * 수령인 목록을 받아 대표 수령인 정보와 전체 인원 수로 요약된 텍스트를 생성합니다.
	 * @param productList 원본 상품 목록 (수령인 정보 포함)
	 * @return "김알* 010-****-1234 외 29명" 형태의 요약 텍스트
	 */
	private String createRecipientSummaryText(List<MypageOrderProductRVO> productList, String isApp) {
		if (productList == null || productList.isEmpty()) {
			return "";
		}

		// 1. 첫 번째 수령인 정보와 전체 인원 수를 가져온다.
		MypageOrderProductRVO firstRecipient = productList.get(0);
		int totalCount = productList.size();
		String name = firstRecipient.getRcvrNm();
		String phone = firstRecipient.getCnselTelno();

		// 2. 이름 마스킹 (예: 김알파 -> 김알*)
		String maskedName = "";
		if (name != null && name.length() > 1) {
			maskedName = name.substring(0, name.length() - 1) + "*";
		} else {
			maskedName = name; // 이름이 1글자이거나 null이면 그대로 사용
		}

		if ("APP".equals(isApp) ){
			maskedName = name;
		}

		// 3. 전화번호 마스킹 (예: 01012345678 -> 010-****-5678)
		String maskedPhone = "";
		if (phone != null && phone.matches("^\\d{10,11}$")) {
			// 정규식을 사용해 숫자 이외의 문자를 제거하고, 길이에 따라 마스킹
			String digitsOnly = phone.replaceAll("\\D", "");
			if (digitsOnly.length() == 11) {
				maskedPhone = digitsOnly.substring(0, 3) + "-****-" + digitsOnly.substring(7);
			} else if (digitsOnly.length() == 10) {
				maskedPhone = digitsOnly.substring(0, 3) + "-***-" + digitsOnly.substring(6);
			} else {
				maskedPhone = phone; // 길이가 안 맞으면 일단 그대로 보여줌
			}

			if ("APP".equals(isApp) ){
				if (phone.length() == 11) {
					maskedPhone = phone.replaceAll("(\\d{3})(\\d{4})(\\d{4})", "$1-$2-$3");
				} else if (phone.length() == 10) {
					maskedPhone = phone.replaceAll("(\\d{2,3})(\\d{3,4})(\\d{4})", "$1-$2-$3");
				} else {
					maskedPhone = phone; // 예상 외 길이는 그대로
				}
			}
		} else {
			maskedPhone = "번호없음";
		}

		// 4. 최종 텍스트 조합
		StringBuilder summary = new StringBuilder();
		summary.append(maskedName).append(" ").append(maskedPhone);

		if (totalCount > 1) {
			summary.append(" 외 ").append(totalCount - 1).append("명");
		}

		return summary.toString();
	}

	/**
	 * 주문/배송조회 리스트 조회
	 */
	@Override
	public PagingVO<MypageOrderRVO> searchOrderList(MypageOrderSVO svo) throws RestException {
		svo.setOldGiftYn(svo.getArrOrdType() == null || svo.getArrOrdType().isEmpty() || svo.getArrOrdType().contains("02"));

		PagingVO<MypageOrderRVO> pagingVo = new PagingVO<>(svo, mypageOrderMapper.selectOrderListCnt(svo));
		List<MypageOrderRVO> mypageOrderRVO = mypageOrderMapper.selectOrderList(svo);

		for (MypageOrderRVO rvo : mypageOrderRVO) {
			MypageOrderDetailSVO detailSvo = new MypageOrderDetailSVO();
			detailSvo.setOrdId(rvo.getOrdId());
			detailSvo.setSchOrdType(rvo.getOrdType());

			//조회주문유형코드 리스트
			List<String> arrOrdTypee = new ArrayList<>();
			arrOrdTypee.add(rvo.getOrdType());
			detailSvo.setArrOrdType(arrOrdTypee);
			detailSvo.setCstId(svo.getCstId());
			detailSvo.setSchOrderType(rvo.getOrderType());

			List<MypageOrderDlvRVO> dlvRvos = mypageOrderMapper.selectOrderDlv(detailSvo);
			List<MypageOrderProductRVO> prdRvos = mypageOrderMapper.selectOrderProduct(detailSvo);
			List<MypageOrderProductRVO> statusHistory = mypageOrderMapper.selectOrderStatusHistory(detailSvo);

			List<MypageOrderProductRVO> hierarchical = new ArrayList<>();// 계층형 구조로 변경

			for (MypageOrderProductRVO prd : prdRvos) {
				if (!"Y".equals(prd.getGfYn())) {
					hierarchical.add(prd);
				} else {
					addGiftList(prd, hierarchical, "orderList", "");
				}
			}

			rvo.setEcpnAllFailYn("N"); // 기프티쇼전체발송실패여부
			if (!"OLDGIFT".equals(rvo.getOrderType()) && "02".equals(rvo.getOrdType()) && !hierarchical.isEmpty()) {
				LOG.debug("### searchOrderList 기프티쇼 createRecipientSummaryText 실행 직전");
				rvo.setEcpnRecipientDisplayText(createRecipientSummaryText(hierarchical, svo.getIsApp()));
				LOG.debug("### searchOrderList 기프티쇼 createRecipientSummaryText 실행 : {}", rvo.getEcpnRecipientDisplayText());

				// 전체 발송 실패인지 체크
				boolean allNinety = hierarchical.stream().allMatch(item -> "90".equals(item.getEcpnDstStsCd()));
				LOG.debug("### searchOrderList 기프티쇼 전체 발송 실패인지 체크 : {}", allNinety);
				rvo.setEcpnAllFailYn(allNinety ? "Y" : "N");

				MypageOrderProductRVO firstItem = hierarchical.stream()
						.filter(item -> item.getEcpnRcvrNm() != null && !item.getEcpnRcvrNm().isEmpty()) // rcvrNm이 null/"" 아닌 것
						.findFirst()
						.orElse(null);

//				LOG.debug("### searchOrderList 기프티쇼 firstItem : {}", firstItem);

				String ecpnRcvrNm = "";
				String ecpnCnselTelno = "";

				if (firstItem != null) {
					ecpnRcvrNm = firstItem.getRcvrNm();
					ecpnCnselTelno = firstItem.getCnselTelno();

					LOG.debug("### searchOrderList 기프티쇼 firstItem.getRcvrNm : {}", firstItem.getRcvrNm());
					LOG.debug("### searchOrderList 기프티쇼 firstItem.getCnselTelno : {}", firstItem.getCnselTelno());
				}else{
					ecpnCnselTelno = hierarchical.get(0).getCnselTelno();

					LOG.debug("### searchOrderList 기프티쇼 hierarchical.get(0).getCnselTelno() : {}", hierarchical.get(0).getCnselTelno());
				}

				LOG.debug("### searchOrderList 기프티쇼 ecpnCnselTelno : {}", ecpnCnselTelno);

				if (ecpnCnselTelno.length() == 11) {
					ecpnCnselTelno = ecpnCnselTelno.replaceAll("(\\d{3})(\\d{4})(\\d{4})", "$1-$2-$3");
				} else if (ecpnCnselTelno.length() == 10) {
					ecpnCnselTelno = ecpnCnselTelno.replaceAll("(\\d{2,3})(\\d{3,4})(\\d{4})", "$1-$2-$3");
				}

				rvo.setEcpnCnselTelno(ecpnCnselTelno);
				rvo.setEcpnRcvrNm(ecpnRcvrNm);
				rvo.setEcpnTotalCnt(hierarchical.size());


				int totalOrdQty = hierarchical.stream()
						.mapToInt(MypageOrderProductRVO::getOrdQty)
						.sum();

				int totalRmQty = hierarchical.stream()
						.mapToInt(MypageOrderProductRVO::getRmQty)
						.sum();

				LOG.debug("### searchOrderList 기프티쇼 totalOrdQty : {}", totalOrdQty);
				LOG.debug("### searchOrderList 기프티쇼 totalRmQty : {}", totalRmQty);

				//전부 다 배송완료
				boolean all80 = hierarchical.stream().allMatch(p -> "80".equals(p.getOrdStsCd()));

				LOG.debug("### searchOrderList 기프티쇼 전부 다 배송완료 all80 : {}", all80);

//				boolean all90or70or71 = hierarchical.stream()
//						.allMatch(p -> {
//							String code = p.getOrdStsCd();
//							return "90".equals(code) || "70".equals(code) || "71".equals(code);
//						});

				if (totalOrdQty == totalRmQty || totalRmQty == 0) {
					// 1. 첫 번째 상품을 가져온다.
					MypageOrderProductRVO firstProduct = hierarchical.get(0);

					// 2. 전체 주문의 상태 이력(statusHistory)을 첫 번째 상품의 ordSeqList에 모두 넣는다.
					firstProduct.setOrdSeqList(statusHistory);

					if(all80 && totalRmQty == 0){
						firstProduct.setOrdStsCdNm("구매완료2");
					}

					// 3. 최종 상품 리스트에는 이 첫 번째 상품 하나만 담아서 설정한다.
					//    (Collections.singletonList()는 아이템이 하나인 리스트를 만드는 효율적인 방법)
					rvo.setProductList(Collections.singletonList(firstProduct));
				} else {
//					int index = -1;
//					for (int i = 0; i < hierarchical.size(); i++) {
//						MypageOrderProductRVO item = hierarchical.get(i);
//						if (item.getOrdQty() == item.getRmQty()) {
//							index = i;
//							break;
//						}
//					}
//
//					MypageOrderProductRVO firstProduct = hierarchical.get(index);

//					LOG.debug("### searchOrderList 기프티쇼 findFirst hierarchical : {}", hierarchical);

					LOG.debug("### searchOrderList 기프티쇼 firstProduct 실행 직전");
					MypageOrderProductRVO firstProduct = hierarchical.stream()
							.filter(item -> item.getOrdQty() == item.getRmQty())
							.findFirst()
							.orElse(hierarchical.isEmpty() ? null : hierarchical.get(0));

//					LOG.debug("### searchOrderList 기프티쇼 firstProduct : {}", firstProduct);

					if (firstProduct != null) {
						firstProduct.setOrdSeqList(statusHistory);
						rvo.setProductList(Collections.singletonList(firstProduct));
					}
					LOG.debug("### searchOrderList 기프티쇼 firstProduct 실행");

//					LOG.debug("### searchOrderList 기프티쇼 statusHistory : {}", statusHistory);
//					LOG.debug("### searchOrderList 기프티쇼 ProductList : {}", rvo.getProductList());

					// 3. 최종 상품 리스트에는 이 첫 번째 상품 하나만 담아서 설정한다.
					//    (Collections.singletonList()는 아이템이 하나인 리스트를 만드는 효율적인 방법)
//					firstProduct.setOrdSeqList(statusHistory);
//					rvo.setProductList(Collections.singletonList(firstProduct));
				}



			} else {
				rvo.setEcpnRecipientDisplayText(""); // 빈 값으로 초기화
				// 주문 타입이 '02'가 아닌 다른 모든 경우 (기존 로직)
				if (!hierarchical.isEmpty()) {
					Map<String, List<MypageOrderProductRVO>> historyMap =
							statusHistory.stream()
									.filter(h -> h.getOrgOrdId() != null && h.getOrgOrdSeq() != null)
									.collect(Collectors.groupingBy(
											h -> h.getOrgOrdId() + "_" + h.getOrgOrdSeq()
									));

					// 각 prd 에 맞는 이력만 꺼내서 세팅
					for (MypageOrderProductRVO prd : hierarchical) {
						String key = prd.getOrdId() + "_" + prd.getOrdSeq();
						List<MypageOrderProductRVO> list =
								historyMap.getOrDefault(key, Collections.emptyList());
						prd.setOrdSeqList(list);
					}
				}
				rvo.setProductList(hierarchical); // 원래의 상품 리스트를 설정
			}

			// 상담 상품 일 때 상담번호와 이름 기준으로 상품리스트 분리
			if ("03".equals(rvo.getOrdType())) {
				Map<String, List<MypageOrderProductRVO>> groupedMap = new HashMap<>();

				for (MypageOrderProductRVO cnselPrd : prdRvos) {
					String tel = cnselPrd.getCnselTelno() != null ? cnselPrd.getCnselTelno() : "";
					String name = cnselPrd.getRcvrNm() != null ? cnselPrd.getRcvrNm() : "";
					String key = tel + "_" + name;

					groupedMap.computeIfAbsent(key, k -> new ArrayList<>()).add(cnselPrd);
				}

				rvo.setCnselProductMapList(groupedMap);
			}
			
			//KSHOPSR-10820 휴대폰 결제 출고 전 취소접수 개선
			List<MypageOrderPayRVO> payList = mypageOrderMapper.selectOrderPay(detailSvo);
			String currentMonthCellPhoneYn = "N";
			
			if(payList != null && payList.size() > 0) {
				for(MypageOrderPayRVO pay : payList) {
					// 휴대폰 결재인 경우 
					if(StringUtil.isNotEmpty(pay.getPayMnsCtlId()) && PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(pay.getPayMnsCtlId()) && pay.getRfnPssAmt().compareTo(BigDecimal.ZERO) != 0) {
						// 당월 결제의 경우 출고전 취소 불가
						if (DateUtil.format(new Date(),"yyyyMM").equals(DateUtil.format(pay.getApvDtm(),"yyyyMM"))){
							currentMonthCellPhoneYn = "Y";
						}
					}
					if (pay.getPayMnsIdNo() != null) {
						pay.setPayMnsIdNo(cipher.decrypt(pay.getPayMnsIdNo()));
					}					
				}
			}
					
			
			
			
			
			rvo.setCurrentMonthCellPhoneYn(currentMonthCellPhoneYn);


			rvo.setDlvList(dlvRvos);
			rvo.setPayList(payList);
		}

		pagingVo.setList(mypageOrderRVO);
		return pagingVo;
	}

	/**
	 * <pre>
	 *     상품 계층형 model 만들기 (상품 level)
	 *     부모 객체 찾아 하위에 담기
	 *     사은품
	 * </pre>
	 *
	 * @param rvo
	 * @param list
	 */
	private void addGiftList(MypageOrderProductRVO rvo, List<MypageOrderProductRVO> list, String schPageName, String ordClsfCd) {
		for (MypageOrderProductRVO o : list) {
			LOG.trace(o.getOrdId() + "=" + rvo.getGfPrdtOrdId());
			LOG.trace(o.getOrdSeq() + "=" + rvo.getGfPrdtOrdSeq());
			LOG.trace(o.getOrgOrdId() + "=" + rvo.getGfPrdtOrdId());
			LOG.trace(o.getOrgOrdSeq() + "=" + rvo.getGfPrdtOrdSeq());

			// 출고전 취소 상세
			if("cancelDetail".equals(schPageName) && "70".equals(ordClsfCd)) {
				if (o.getOrgOrdId().equals(rvo.getGfPrdtOrdId()) && o.getOrgOrdSeq().equals(rvo.getGfPrdtOrdSeq())) {
					if (o.getGfList() == null) {
						o.setGfList(new ArrayList<>());
					}
					o.getGfList().add(rvo);
				}
			}else{
				if (o.getOrdId().equals(rvo.getGfPrdtOrdId()) && o.getOrdSeq().equals(rvo.getGfPrdtOrdSeq())) {
					if (o.getGfList() == null) {
						o.setGfList(new ArrayList<>());
					}
					o.getGfList().add(rvo);
				}
			}
		}
	}

	/**
	 * <pre>
	 *     상품 계층형 model 만들기 (상품 level)
	 *     부모 객체 찾아 하위에 담기
	 *     사은품
	 * </pre>
	 *
	 * @param rvo
	 * @param list
	 */
	private void addCnlGiftList(MypageOrderProductRVO rvo, List<MypageOrderProductRVO> list) {
		for (MypageOrderProductRVO o : list) {
			LOG.trace(o.getOrdId() + "=" + rvo.getGfPrdtOrdId());
			LOG.trace(o.getOrdSeq() + "=" + rvo.getGfPrdtOrdSeq());
			if (o.getOrdId().equals(rvo.getGfPrdtOrdId()) && o.getOrdCnlSeq().equals(rvo.getOrdCnlSeq()) && o.getOrdSeq().equals(rvo.getGfPrdtOrdSeq())) {
				if (o.getGfList() == null) {
					o.setGfList(new ArrayList<>());
				}
				o.getGfList().add(rvo);
			}
		}
	}

	/**
	 * 상세주문내역 조회
	 */
	@Override
	public MypageOrderRVO getOrderDetail(MypageOrderDetailSVO svo) throws RestException {
		// 주문 정보
		MypageOrderRVO rvo = mypageOrderMapper.selectOrderDetail(svo);
		
		if(rvo == null) {
			throw new RestException(HttpStatus.BAD_REQUEST, "주문정보가 없습니다.");
		}
		
		// 결제 혜택정보
		rvo.setOrderPayMnsBenefitList(tempOrderMapper.selectOrderPayMnsBenefitList());

//		if (rvo.getClaimOrdCnt() > 0) {
//			rvo.setClaimOrdList(mypageOrderMapper.selectClaimDetailList(svo));
//		}
//		LOG.info("getOrderDetail rvo ====> {}", rvo);
//		svo.setSchOrdType(null)		;

		//버튼 노출 여부
//		String ButtonYn = mypageOrderMapper.selectOrderButtonYn(svo);

		svo.setSchOrdType(rvo.getOrdType());
		svo.setSchOrderType(rvo.getOrderType());

		LOG.info("### ProductList 쿼리 실행 직전 SVO: {}", svo);
		LOG.info("### 전달되는 schOrdType 값: {}", svo.getSchOrdType());

		// 상품 정보
		List<MypageOrderProductRVO> prdList = mypageOrderMapper.selectOrderDetialProduct(svo);
		boolean allSameAddr = true;

		//상세주문내역 기프티쇼
		rvo.setEcpnAllFailYn("N"); // 기프티쇼전체발송실패여부
		if(!"OLDGIFT".equals(rvo.getOrderType()) && (("02".equals(rvo.getOrdType()) && "orderDetail".equals(svo.getSchPageName())) || ("02".equals(rvo.getOrdType()) && "cancelRequest".equals(svo.getSchPageName())))){
			if("02".equals(rvo.getOrdType()) && "orderDetail".equals(svo.getSchPageName())){
				// 전체 발송 실패인지 체크
				boolean allNinety = prdList.stream().allMatch(item -> "90".equals(item.getEcpnDstStsCd()));
				rvo.setEcpnAllFailYn(allNinety ? "Y" : "N");
			}

			// 신규 기쇼상품 여부
			ResendEcouponSVO reSVO = new ResendEcouponSVO();

			if (rvo.getOrdId() != null) {
				Map<String,String> param = new HashMap<String,String>();
				param.put("ordId", rvo.getOrdId());
				int prdCnt = giftiShowMapper.selectGftsPrdCountByOrdId(param);
				if (prdCnt == 0) {
					reSVO.setGftsMstPrdYn("N");
				}
				else {
					reSVO.setGftsMstPrdYn("Y");
				}
			} else {
				reSVO.setGftsMstPrdYn("N");
			}

			for (MypageOrderProductRVO prd : prdList) {
				// ECPN_DST_STS_CD(E쿠폰발송상태코드) 00: 발송요청, 90: 발송실패, 20: 예약주문, 62: 발송전취소
				// if(!prd.getEcpnDstStsCd().equals("90") && !prd.getEcpnDstStsCd().equals("00") && !prd.getEcpnDstStsCd().equals("20") && !prd.getEcpnDstStsCd().equals("62")){
				// ECPN_DST_STS_CD(E쿠폰발송상태코드) 10: 재발송, 40: 발송완료, 45: 사용취소
				if(prd.getEcpnDstStsCd().equals("10") || prd.getEcpnDstStsCd().equals("40") || prd.getEcpnDstStsCd().equals("45")){				
					//상품권 상세조회 - 단일상품권상세정보(0451)
//					if("Y".equals(reSVO.getGftsMstPrdYn())){

						GiftiShowMBSCouponSVO giftiShowMBSCouponSVO = new GiftiShowMBSCouponSVO();
						giftiShowMBSCouponSVO.setTr_id(prd.getEcpnTrId());
					   // giftiShowMBSCouponSVO.setTr_id("25091103619906900101");

						MyCouponVO res =  giftiShowGiftBoxService.getCouponInfo(giftiShowMBSCouponSVO);
						LOG.info("### 상품권 상세조회 - 단일상품권상세정보(0451) res 값: {}", res);

						if(res != null) {
							// pinStatusCd 01: 발행, 03: 반품, 06: 재발행 -> 사용가능
							// pinStatusCd 04:관리폐기 -> 사용불가
							// pinStatusCd 02:교환(사용완료) -> 교환완료
							// pinStatusCd 08, 11:기간만료 -> 기간만료
							// pinStatusCd 07:구매취소 -> 구매취소
							// pinStatusCd 05:환불 -> 환불완료
							if (StringUtil.isNotEmpty(res.getPinStatusCd())) {
								prd.setEcpnDstStsCd(res.getPinStatusCd());

								if(res.getPinStatusCd().equals("01") || res.getPinStatusCd().equals("03") || res.getPinStatusCd().equals("06")) {
									if (StringUtil.isNotEmpty(res.getLimitEndDate())) {
										DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");

										LocalDate endDate = LocalDate.parse(res.getLimitEndDate(), formatter); // 문자열 → LocalDate
										LocalDate today = LocalDate.now(); // 오늘 날짜

										if (!today.isAfter(endDate) && prd.getResendCouponCnt() < 2) {
											prd.setResendCouponPssYn("Y");
										}
									}
								}
							}else{
								prd.setEcpnDstStsCd("999"); // 확인 불가
							}
						}else{
							prd.setEcpnDstStsCd("999"); // 확인 불가
						}
//					} else {
//						reSVO.setTrId(prd.getEcpnTrId());
//
//						RestResponse<?> restResponse = new RestResponse<>();
//
//						/* E쿠폰 상태값 조회 게이트웨이 API 호출 */
//						restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul( gatewayUrl + "/ecouponOrder/getEcouponStatus", reSVO, RestResponse.class, restUtil.getHeader()).getBody();
//						MhowsResult statusResult = new MhowsResult();
//						statusResult = objectMapper.convertValue(restResponse.getData(), MhowsResult.class);
//
//						LOG.info(">>>>>>>>>>>>>>>>>>MypageOrderServiceImpl getOrderDetail statusResult:{}", statusResult);
//
//						if(statusResult != null) {
//							if("0".equals(statusResult.getStatusCode())){
//								prd.setEcpnDstStsCd("01");
//
//								if (prd.getResendCouponCnt() < 2) {
//									prd.setResendCouponPssYn("Y");
//								}
//							}else{
//								prd.setEcpnDstStsCd("999"); // 확인 불가
//							}
//						} else {
//							prd.setEcpnDstStsCd("999"); // 확인 불가
//						}
//					}
				}
			}
		}

		// 반품 상세
		// 반품 상세 상품 합치기
		if("returnDetail".equals(svo.getSchPageName())) {
			List<String> claimOrdSeqList = prdList.stream()
					.map(MypageOrderProductRVO::getOrdSeq) // getOrdSeq() 값을 꺼냄
					.collect(Collectors.toList());
			svo.setClaimOrdSeqList(claimOrdSeqList);

			// 반품 상품중에 주문상태가 제일 진행 되지 않은 상태가져오기
			String minOrdStsCd = prdList.stream()
					.map(MypageOrderProductRVO::getOrdStsCd)
					.min(String::compareTo)
					.orElse(null);

			// 반품 상품중에 주문상태가 제일 진행 되지 않은 상태 데이터들
			MypageOrderProductRVO baseData = prdList.stream()
					.filter(o -> o.getOrdStsCd().equals(minOrdStsCd))
					.findFirst()
					.orElse(null);

			// 반품 상품 데이터 수량 합치기(사은품이 아닌 것들만 합치기)
			int totalOrdQty = prdList.stream()
					.filter(o -> "N".equals(o.getGfYn()))
					.mapToInt(MypageOrderProductRVO::getOrdQty)
					.sum();

			// 반품 상품 데이터 주문금액 합치기(사은품이 아닌 것들만 합치기)
			BigDecimal totalOrdAmt = prdList.stream()
					.filter(o -> "N".equals(o.getGfYn()))
					.map(MypageOrderProductRVO::getOrdAmt)          // BigDecimal 반환
					.filter(Objects::nonNull)                        // 혹시 null 값 있으면 걸러주기
					.reduce(BigDecimal.ZERO, BigDecimal::add);      // 0부터 모두 더하기

			// 반품 상품 데이터 할인금액 합치기(사은품이 아닌 것들만 합치기)
			BigDecimal totalDsnAmt = prdList.stream()
					.filter(o -> "N".equals(o.getGfYn()))
					.map(MypageOrderProductRVO::getDsnAmt)          // BigDecimal 반환
					.filter(Objects::nonNull)                        // 혹시 null 값 있으면 걸러주기
					.reduce(BigDecimal.ZERO, BigDecimal::add);      // 0부터 모두 더하기

			// 반품 취소 가능 여부 체크
			// OrdStsCd: 56(회수운송장출력)
			// ordStsCdChk true면 반품 취소 불가
			boolean ordStsCdChk = prdList.stream().anyMatch(o -> Integer.parseInt(o.getOrdStsCd()) > 56);

			// 반품 취소 가능 여부 체크
			// 선환불여부 Y가 하나라도 있으면 반품 취소 불가
			// preRfnYnChk true면 반품 취소 불가
			boolean preRfnYnChk = prdList.stream().anyMatch(o -> "Y".equals(o.getPreRfnYn()));

			// 반품 취소 가능 여부 체크
			//사은품포함여부
			// gfInclYnChk true면 반품 취소 불가
			boolean gfInclYnChk = prdList.stream().anyMatch(o -> "Y".equals(o.getGfInclYn()));

			// 상품회수지가 전부 같은지 체크
			allSameAddr = prdList.stream()
					.map(MypageOrderProductRVO::getCstDlvAddrId) // 배송지 ID 추출
					.filter(Objects::nonNull) // null 값 제외 (필요시)
					.collect(Collectors.toSet()) // 중복 제거
					.size() <= 1; // 하나 이하이면 모두 같음

			// 반품 사은품
			Map<String, List<String>> ordSeqMap = prdList.stream()
					.filter(p -> "Y".equals(p.getGfInclYn())) // GfInclYn == 'Y' 인 것만
					.collect(Collectors.groupingBy(
							MypageOrderProductRVO::getOrdId, // key: ordId
							Collectors.mapping(MypageOrderProductRVO::getOrdSeq, Collectors.toList()) // value: List<ordSeq>
					));

			if (baseData != null) {
				// 복사해서 사용 (그냥 baseData 쓰면 원본이 변할 수 있음)
				MypageOrderProductRVO newData = new MypageOrderProductRVO();
				BeanUtils.copyProperties(baseData, newData); // org.springframework.beans.BeanUtils
				newData.setOrdQty(totalOrdQty);
				newData.setOrdAmt(totalOrdAmt);
				newData.setDsnAmt(totalDsnAmt);
				newData.setReturnCancelYn(ordStsCdChk || preRfnYnChk || gfInclYnChk ? "N" : "Y");
				newData.setCstDlvChgPssYn(!allSameAddr ? "N" : "Y");

				// prdList를 새로 만든 리스트로 대체
				prdList = new ArrayList<>();
				prdList.add(newData);
			}

			for (Map.Entry<String, List<String>> entry : ordSeqMap.entrySet()) {
				String ordId = entry.getKey();
				List<String> ordSeqList = entry.getValue();

				MypageClaimListRVO mypageClaimListRVO = new MypageClaimListRVO();
				mypageClaimListRVO.setOrdId(ordId);
				mypageClaimListRVO.setOrdSeqList(ordSeqList);

				// 반품 주문 사은품 상품 목록
				List<MypageOrderProductRVO> gfList = mypageClaimMapper.selectReturnDetailGfList(mypageClaimListRVO);

				if (gfList != null && !gfList.isEmpty()) {
					prdList.addAll(gfList);
				}
			}
		}

		// 출고전 취소 상세
		// 출고전 취소 상세 상품 합치기
		if("cancelDetail".equals(svo.getSchPageName()) && "70".equals(svo.getOrdClsfCd())) {
			Optional<MypageOrderProductRVO> match = prdList.stream()
					.filter(p -> svo.getClaimOrdId().equals(p.getOrdId()) && svo.getClaimOrdSeq().equals(p.getOrdSeq()))
					.findFirst();

			String orgOrdId = match.get().getOrgOrdId();
			String orgOrdSeq = match.get().getOrgOrdSeq();

			// 출고전 취소 상품중에 주문상태가 제일 진행 되지 않은 상태가져오기
			String minOrdStsCd = prdList.stream()
					.filter(o -> orgOrdId.equals(o.getOrgOrdId()))
					.filter(o -> orgOrdSeq.equals(o.getOrgOrdSeq()))
					.map(MypageOrderProductRVO::getOrdStsCd)
					.min(String::compareTo)
					.orElse(null);

			// 출고전 취소 상품중에 주문상태가 제일 진행 되지 않은 상태 데이터들
			MypageOrderProductRVO baseData = prdList.stream()
					.filter(o -> orgOrdId.equals(o.getOrgOrdId()))
					.filter(o -> orgOrdSeq.equals(o.getOrgOrdSeq()))
					.filter(o -> o.getOrdStsCd().equals(minOrdStsCd))
					.findFirst()
					.orElse(null);

			// 출고전 취소 상품 데이터 수량 합치기(사은품이 아닌 것들만 합치기)
			int totalOrdQty = prdList.stream()
					.filter(o -> orgOrdId.equals(o.getOrgOrdId()))
					.filter(o -> orgOrdSeq.equals(o.getOrgOrdSeq()))
					.filter(o -> "N".equals(o.getGfYn()))
					.mapToInt(MypageOrderProductRVO::getOrdQty)
					.sum();

			// 출고전 취소 상품 데이터 주문금액 합치기(사은품이 아닌 것들만 합치기)
			BigDecimal totalOrdAmt = prdList.stream()
					.filter(o -> orgOrdId.equals(o.getOrgOrdId()))
					.filter(o -> orgOrdSeq.equals(o.getOrgOrdSeq()))
					.filter(o -> "N".equals(o.getGfYn()))
					.map(MypageOrderProductRVO::getOrdAmt)          // BigDecimal 반환
					.filter(Objects::nonNull)                        // 혹시 null 값 있으면 걸러주기
					.reduce(BigDecimal.ZERO, BigDecimal::add);      // 0부터 모두 더하기

			// 출고전 취소 상품 데이터 할인금액 합치기(사은품이 아닌 것들만 합치기)
			BigDecimal totalDsnAmt = prdList.stream()
					.filter(o -> orgOrdId.equals(o.getOrgOrdId()))
					.filter(o -> orgOrdSeq.equals(o.getOrgOrdSeq()))
					.filter(o -> "N".equals(o.getGfYn()))
					.map(MypageOrderProductRVO::getDsnAmt)          // BigDecimal 반환
					.filter(Objects::nonNull)                        // 혹시 null 값 있으면 걸러주기
					.reduce(BigDecimal.ZERO, BigDecimal::add);      // 0부터 모두 더하기

			if (baseData != null) {
				// 복사해서 사용 (그냥 baseData 쓰면 원본이 변할 수 있음)
				MypageOrderProductRVO newData = new MypageOrderProductRVO();
				BeanUtils.copyProperties(baseData, newData); // org.springframework.beans.BeanUtils
				newData.setOrdQty(totalOrdQty);
				newData.setOrdAmt(totalOrdAmt);
				newData.setDsnAmt(totalDsnAmt);
//				newData.setReturnCancelYn(ordStsCdChk || preRfnYnChk || gfInclYnChk ? "N" : "Y");
//				newData.setCstDlvChgPssYn(!allSameAddr ? "N" : "Y");

				// prdList를 새로 만든 리스트로 대체
				prdList = new ArrayList<>();
				prdList.add(newData);

				// 출고전 취소 사은품
				// 출고전 취소는 GF_PRDT_ORD_ID가 원주문 번호가 들어가 있음
				// 반품은 반품 주문번호가 들어 있는데....
				if("Y".equals(baseData.getGfInclYn())){
					MypageClaimListRVO mypageClaimListRVO = new MypageClaimListRVO();
					mypageClaimListRVO.setOrdId(orgOrdId);
					mypageClaimListRVO.setOrdSeq(orgOrdSeq);

					// 출고전 취소 사은품 상품 목록
					List<MypageOrderProductRVO> gfList = mypageClaimMapper.selectDeliveryBeforeGfList(mypageClaimListRVO);

					if (gfList != null && !gfList.isEmpty()) {
						prdList.addAll(gfList);
					}
				}
			}
		}


//		if("exchangeDetail".equals(svo.getSchPageName())){
//			Map<String, MypageOrderProductRVO> uniqueMap = new LinkedHashMap<>();
//			for (MypageOrderProductRVO p : prdList) {
//				String key = p.getOrdId() + "-" + p.getOrdSeq();
//				uniqueMap.putIfAbsent(key, p); // 이미 있으면 넣지 않음
//			}
//
//			List<MypageOrderProductRVO> deduplicated = new ArrayList<>(uniqueMap.values());
//
//			prdList = deduplicated;
//		}

		// 상품 정보 계층형 구조로 변경
		List<MypageOrderProductRVO> hierarchical = new ArrayList<>();

		int ordQty = 0;

		//		returnRequest
//		"returnRequest".equals(svo.getSchPageName())
//		product.oneWeekPassed !== "Y"
//		product.ordStsCd === "80"
//		product.rmQty > 0
//		product.rtnPssYn === "Y"

		for (MypageOrderProductRVO prd : prdList) {
			if("returnRequest".equals(svo.getSchPageName())){ // 반품신청일 때
				if(!"Y".equals(prd.getOneWeekPassed())
						&& "80".equals(prd.getOrdStsCd())
						&& prd.getRmQty() > 0
						&& "Y".equals(prd.getRtnPssYn())
						&& !"Y".equals(prd.getGfInclYn())
						&& !"Y".equals(prd.getGfYn())){
					hierarchical.add(prd);
				}
			}else{
				ordQty = ordQty + prd.getRmQty();
				
				// KSHOPSR-19053  주문취소신청페이지인경우 주소 제거 및 이름 마스킹 처리 
				if("cancelRequest".equals(svo.getSchPageName())) {
					prd.setCstDlvAddrInfo(null);
					prd.setCngNm(StringUtil.getMaskingCstNm(prd.getCngNm()));
				}
				
				if (!"Y".equals(prd.getGfYn())) {
					prd.setGfList(new ArrayList<>());
					hierarchical.add(prd);
				} else {
					addGiftList(prd, hierarchical, svo.getSchPageName(), svo.getOrdClsfCd());
				}
			}
		}
		
		rvo.setTotalOrdQty(ordQty);

        if (rvo.getClaimOrdCnt() > 0) {
            rvo.setClaimOrdList(mypageOrderMapper.selectClaimDetailList(svo));

			for (MypageOrderRVO claimOrd : rvo.getClaimOrdList()) {
				LOG.info(">>>>>>>>>>>>>orderDetail ClaimOrdList claimOrd PayMnsIdNo :{}", claimOrd.getExhDlvfPayMnsIdNo());

				if (claimOrd.getExhDlvfPayMnsIdNo() != null) {
					claimOrd.setExhDlvfPayMnsIdNo(cipher.decrypt(claimOrd.getExhDlvfPayMnsIdNo()));
				}
			}
        }
        LOG.info("getOrderDetail rvo ====> {}", rvo);

//        svo.setSchOrdType(Collections.singletonList(svo.getSchOrdType().get(0)));
//
//        //버튼 노출 여부
//        String ButtonYn = mypageOrderMapper.selectOrderButtonYn(svo);

//        String ordTypeForButton = svo.getSchOrdType() != null && !svo.getSchOrdType().isEmpty() ? svo.getSchOrdType() : null;
        String ButtonYn = mypageOrderMapper.selectOrderButtonYn(svo.getOrdId());


		rvo.setProductList(new ArrayList<>());

		for (MypageOrderProductRVO prd : hierarchical) {
			if (rvo.getOrdId().equals(prd.getOrdId())
					|| "cancelDetail".equals(svo.getSchPageName()) && svo.getClaimOrdId().equals(prd.getOrdId())
					|| "returnDetail".equals(svo.getSchPageName()) && svo.getClaimOrdId().equals(prd.getOrdId())
					|| "exchangeDetail".equals(svo.getSchPageName()) && svo.getClaimOrdId().equals(prd.getOrdId())) {
				rvo.getProductList().add(prd);


				if (prd.getOrdCnlQty() > 0 || "70".equals(prd.getOrdClsfCd())) {
					for (MypageOrderRVO claimOrd : rvo.getClaimOrdList()) {
						if (claimOrd.getOrdId().equals(prd.getOrdId())) {
							MypageClaimListRVO mypageClaimListRVO = new MypageClaimListRVO();
							mypageClaimListRVO.setOrdId(claimOrd.getOrdId());
							mypageClaimListRVO.setOrdType(rvo.getOrdType());
							mypageClaimListRVO.setSchPageName(svo.getSchPageName());
							mypageClaimListRVO.setClaimOrdSeq(svo.getClaimOrdSeq());
							mypageClaimListRVO.setOrdCnlSeq(svo.getOrdCnlSeq());

							if ("70".equals(prd.getOrdClsfCd())) {
								claimOrd.setProductList(hierarchical);
							}else{
								List<MypageOrderProductRVO> cnlPrdList = mypageClaimMapper.selectCancelProductList(mypageClaimListRVO);
								if("cancelDetail".equals(svo.getSchPageName())){
									// 상세 취소 내역 사은품 조회 및 추가
									List<MypageOrderProductRVO> gfList = mypageClaimMapper.selectCancelDetailGfList(mypageClaimListRVO);

									if (gfList != null && !gfList.isEmpty()) {
										cnlPrdList.addAll(gfList);
									}
								}

								List<MypageOrderProductRVO> cnlHierarchical = new ArrayList<>(); // 계층형 구조로 변경

								for (MypageOrderProductRVO cnlPrd : cnlPrdList) {
									if (!"Y".equals(cnlPrd.getGfYn())) {
										cnlHierarchical.add(cnlPrd);
									} else {
										addCnlGiftList(cnlPrd, cnlHierarchical);
									}
								}

								claimOrd.setProductList(cnlHierarchical);
							}
						}
					}
				}
			} else {
				for (MypageOrderRVO claimOrd : rvo.getClaimOrdList()) {
					if (claimOrd.getOrdId().equals(prd.getOrdId())) {
						if (claimOrd.getProductList() == null) {
							claimOrd.setProductList(new ArrayList<>());
						}
						claimOrd.getProductList().add(prd);
					}
				}
			}
		}
		// 상품평 등록 위한 단일(ordSeq) 상품 정보
		if (svo.getOrdSeq() != null) {
			MypageOrderProductRVO prdRvo = new MypageOrderProductRVO();
			for (MypageOrderProductRVO prd : hierarchical) {
				if (svo.getOrdSeq().equals(prd.getOrdSeq()) && svo.getOrdId().equals(prd.getOrdId())) {
					prdRvo = prd;
				}
			}

			hierarchical = new ArrayList<>();
			hierarchical.add(prdRvo);

			// 출고전취소 처리
			if ("30".equals(prdRvo.getOrdStsCd())) {
				rvo.setPartCnlPssYn("N");
				rvo.setDlvBgnYn("Y");
			}

			rvo.setProductList(hierarchical);
		}else {
			for (MypageOrderProductRVO prd : hierarchical) {
				// 출고전취소 처리
				if ("30".equals(prd.getOrdStsCd())) {
//					rvo.setPartCnlPssYn("N");
					rvo.setDlvBgnYn("Y");
				}
			}
		}

		List<MypageOrderProductRVO> statusHistory = mypageOrderMapper.selectOrderStatusHistory(svo);

		if (!hierarchical.isEmpty()) {
			Map<String, List<MypageOrderProductRVO>> historyMap =
					statusHistory.stream()
							.filter(h -> h.getOrgOrdId() != null && h.getOrgOrdSeq() != null)
							.collect(Collectors.groupingBy(
									h -> h.getOrgOrdId() + "_" + h.getOrgOrdSeq()
							));

			// 2) 각 prd 에 맞는 이력만 꺼내서 세팅
			for (MypageOrderProductRVO prd : hierarchical) {
				String key = prd.getOrdId() + "_" + prd.getOrdSeq();
				List<MypageOrderProductRVO> list =
						historyMap.getOrDefault(key, Collections.emptyList());
				prd.setOrdSeqList(list);
			}
		}

		// 배송지 정보
		List<MypageOrderDlvRVO> dlvList = new ArrayList<MypageOrderDlvRVO>();
		// 할인 정보
		List<MypageOrderDsnRVO> dsnList = new ArrayList<MypageOrderDsnRVO>();
		// 결재 정보
		List<MypageOrderPayRVO> payList = new ArrayList<MypageOrderPayRVO>();
		// 적립금 사용 정보
		List<MypageOrderUsePnRVO> usePnList = new ArrayList<MypageOrderUsePnRVO>();
		//네이버페이 현금영수증인지 카드인지 구분
		NaverPayTransSVO naverPayTransSVO = new NaverPayTransSVO();

		rvo.setDlvList(new ArrayList<MypageOrderDlvRVO>());
		rvo.setDsnList(new ArrayList<MypageOrderDsnRVO>());
		rvo.setPayList(new ArrayList<MypageOrderPayRVO>());



		if ("01".equals(rvo.getOrdType())) {
			dlvList = mypageOrderMapper.selectOrderDlv(svo);

			if (rvo.getClaimOrdCnt() > 0) {
				List<MypageOrderDlvRVO> claimDlvList = mypageOrderMapper.selectOrderDetailDlv(svo);

				if ("returnDetail".equals(svo.getSchPageName())) {
					for (MypageOrderDlvRVO claimDlv : claimDlvList) {
						claimDlv.setCstDlvChgPssYn(!allSameAddr ? "N" : "Y");
					}
				}
//				if("exchangeDetail".equals(svo.getSchPageName())){
//					Map<String, MypageOrderDlvRVO> uniqueMap = new LinkedHashMap<>();
//					for (MypageOrderDlvRVO d : claimDlvList) {
//						String key = d.getOrdId() + "-" + d.getOrdClsfCd();
//						uniqueMap.putIfAbsent(key, d); // 이미 있으면 넣지 않음
//					}
//
//					List<MypageOrderDlvRVO> deduplicated = new ArrayList<>(uniqueMap.values());
//
//					claimDlvList = deduplicated;
//				}

				rvo.setClaimDlvList(claimDlvList);
			}

			rvo.setAreaCode(orderMapper.selectCommCode("AREA_CODE"));//일반전화번호 국번
			rvo.setMobilePrefix(orderMapper.selectCommCode("MOBILE_PREFIX"));//핸드폰 전화번호 국번
			rvo.setDlvMsgCd(orderMapper.selectCommCode("DLV_MSG_TP_CD"));//배송메시지 선택

			// >>>>>>>>>>>>>> KSHOPSR-1273 마이페이지 배송지 변경 형상 통일 START >>>>>>>>>>>>>>
			// 사용자가 입력한 배송메시지 추가
			DlvMsgHsrSVO msgsvo = new DlvMsgHsrSVO();
			msgsvo.setCstId(svo.getCstId());
			// KSHOPSR-1028 최대 등록 건수 20개 -> 최대 노출 20개
			msgsvo.setCurrentPage(1);
			msgsvo.setRowsPerList(20);
			msgsvo.setRowsPerPage(10);

			PagingVO<DlvMsgHsrRVO> dlvMsgHsrList = addressService.searchDlvMsgHsrList(msgsvo);

			if (dlvMsgHsrList != null && dlvMsgHsrList.getTotalCnt() > 0) {
				rvo.setDlvMsgHsrMessage(dlvMsgHsrList);
			}

			// 기본배송지 set
			// KSHOPSR-19053 주문취소 인경우 주소 정보는 불필요하여 제외처리
            CustomerDeliveryAddressSVO customerDeliveryAddressSVO = new CustomerDeliveryAddressSVO();
            customerDeliveryAddressSVO.setCstId(svo.getCstId());
            CustomerDeliveryAddressDetailRVO basicAddress = addressService.findBasicDeliveryAddressDetail(customerDeliveryAddressSVO);
            rvo.setAddress(basicAddress);

            DlvMsgHsrSVO dlvMsgHsrSVO = new DlvMsgHsrSVO();
            dlvMsgHsrSVO.setCstId(svo.getCstId());
            CustomerDeliveryAddressDetailRVO recentAddress = addressService.findPaymentAddressDetail(dlvMsgHsrSVO);

            // 기본배송지가 없는경우 최근배송지 조회
            if (rvo.getAddress() == null) {
                rvo.setAddress(recentAddress);
            }

            // dlvList 최근배송지, 기본배송지 여부 셋팅
            for (MypageOrderDlvRVO dlv : dlvList) {
                if (basicAddress != null) {
                    if (basicAddress.getCstDlvAddrId().equals(dlv.getCstDlvAddrId())) {
                        dlv.setIsDefault("Y");
                    } else {
                        dlv.setIsDefault("N");
                    }
                } else {
                    dlv.setIsDefault("N");
                }

                if (recentAddress != null && "N".equals(dlv.getIsDefault())) {
                    if (recentAddress.getCstDlvAddrId().equals(dlv.getCstDlvAddrId())) {
                        dlv.setIsRecent("Y");
                    } else {
                        dlv.setIsRecent("N");
                    }
                } else {
                    dlv.setIsRecent("N");
                }
            }

            // 기본배송지 선택시 마지막으로 저장된 배송메시지 조회
            PagingVO<DlvMsgHsrRVO> dlvMsgHsrRVO = addressService.searchDlvMsgHsr(msgsvo);
            String dlvMsgSeq = null;
            String dlvMsgCnn = null;

            if (dlvMsgHsrRVO != null && dlvMsgHsrRVO.getTotalCnt() > 0) {
                dlvMsgSeq = dlvMsgHsrRVO.getList().get(0).getDlvMsgSeq();
                dlvMsgCnn = dlvMsgHsrRVO.getList().get(0).getDlvMsgCnn();
            }

            if (StringUtil.isNotEmpty(rvo.getAddress())) {
                rvo.getAddress().setDlvMsgSeq(dlvMsgSeq);
                rvo.getAddress().setDlvMsgCnn(dlvMsgCnn);
            }
			// >>>>>>>>>>>>>> KSHOPSR-1273 마이페이지 배송지 변경 형상 통일 END >>>>>>>>>>>>>>
		} else if ("02".equals(rvo.getOrdType())) {
			dlvList = mypageOrderMapper.selectGiftiOrderDlv(svo);
		}else{
			dlvList = mypageOrderMapper.selectOrderDlv(svo);
		}

		// 할인 정보
		dsnList = mypageOrderMapper.selectOrderDsn(rvo.getOrdId());

		BigDecimal totalFirstDsnAmt = BigDecimal.ZERO;

		for (MypageOrderDsnRVO dsn : dsnList) {
			if (dsn.getFirstDsnAmt() != null) {
				if(!"30".equals(dsn.getOfrClsClsfCd()) && !"40".equals(dsn.getOfrClsClsfCd()) && !"70".equals(dsn.getOfrClsClsfCd()) && !"80".equals(dsn.getOfrClsClsfCd())){
					totalFirstDsnAmt = totalFirstDsnAmt.add(dsn.getFirstDsnAmt());
				}
			}
		}
		//최초할인금액
		rvo.setTotalFirstDsnAmt(totalFirstDsnAmt);

		// 결재 정보
		payList = mypageOrderMapper.selectOrderPay(svo);
		
		// 적립금 사용 정보
		usePnList = mypageOrderMapper.selectUsePnList(rvo);

		//KSHOPSR-10820 휴대폰 결제 출고 전 취소접수 개선
		String currentMonthCellPhoneYn = "N";
		
		for (MypageOrderPayRVO pay : payList) {
			LOG.info(">>>>>>>>>>>>>orderDetail MID :{}", pay.getMid());
			
			if (pay.getPayMnsIdNo() != null) {
				pay.setPayMnsIdNo(cipher.decrypt(pay.getPayMnsIdNo()));
			}
			
			if ("02".equals(pay.getPayMnsCtlId()) && "10".equals(pay.getPayStsCd())) {
				rvo.setPartCnlPssYn("N");
			}
			
			if ("10".equals(pay.getPayMnsCtlId()) && pay.getRfnPssAmt().compareTo(BigDecimal.ZERO) != 0) {
				rvo.setPartCnlPssYn("N");
				// 당월 결제의 경우 출고전 취소 불가
				if (DateUtil.format(new Date(),"yyyyMM").equals(DateUtil.format(pay.getApvDtm(),"yyyyMM"))){
					currentMonthCellPhoneYn = "Y";
				}
			}
			
			// 결제방법 적립금 (사용)
			if ("05".equals(pay.getPayMnsCtlId())) {
				pay.setMdfDtm(usePnList.get(0).getInstDtm());
			}
			
			// 결제방법 적립금 (취소)
			if ("55".equals(pay.getPayMnsCtlId())) {
				pay.setMdfDtm(usePnList.get(1).getInstDtm());
			}
			
			if (ordQty > 1 && Integer.parseInt(pay.getPayMnsCtlId()) < 51 && "N".equals(pay.getParCnlPssYn()) && pay.getRfnPssAmt().compareTo(BigDecimal.ZERO) != 0) {
				rvo.setPartCnlPssYn("N");
			}
			
			/**
             * 영수증 조회 통장 (02) 계좌이체 (12) K뱅크페이 (33)일 경우에만 조회버튼 활성화
             * 결제 수단이 무통장 + 적립금 등 복수개일 경우가 생길수 있어서 for문에서 처리
             */
			//2021.05.04 수정
			if (!rvo.getOrdType().equals("02")) { //E쿠폰은 현금영수증 버튼 미노출 처리
				if ((PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pay.getPayMnsCtlId())) || (PgConstants.PAY_MNS_CTL_ID_BANK.equals(pay.getPayMnsCtlId()))
						|| (PgConstants.PAY_MNS_CTL_ID_KPAY.equals(pay.getPayMnsCtlId())) || (PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT.equals(pay.getPayMnsCtlId()))
						|| PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(pay.getPayMnsCtlId())
						|| PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK.equals(pay.getPayMnsCtlId())
						|| PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK.equals(pay.getPayMnsCtlId())
						|| PgConstants.PAY_MNS_CTL_ID_TOSS_POINT.equals(pay.getPayMnsCtlId())
				) {
					rvo.setReceiptsYn(ButtonYn);
				}
			}
			
			//2021.05.04 수정
            //네이버페이 계좌이체일 경우 영수증 조회 버튼
			//20210429 네이버페이 추가 (34) 현재 현금영수증만 구현. 카드결제까지 구현하게 되면 로그테이블에서 현금인지 카드인지 구분을 다시해야 함
            if (PgConstants.PAY_MNS_CTL_ID_NAVERPAY.equals(pay.getPayMnsCtlId())) {


            	//네이버페이 결제 후 현금영수증데이터는 배치로 작업되기 때문에 데이터가 있을때만 보여야 함.
				MypageOrderCashReceiptSVO rcpSvo = new MypageOrderCashReceiptSVO();
				rcpSvo.setCashRcpIseCnlTpCd("1");	//정상분
				rcpSvo.setCstId(svo.getCstId());
				rcpSvo.setOrdId(svo.getOrdId());

				int count = mypageOrderMapper.selectCashReceiptCount(rcpSvo);

            	if (count > 0) {
					rvo.setReceiptsYn(ButtonYn);

				}
            	//2021.05.20 네이버 페이 현금영수증 유무 api
            	else {
	            	naverPayTransSVO.setPaymentId(pay.getTrstIdVal());
	            	NaverPayCheckBodyTransRVO naverPayCheckBodyTransRVO = naverPayService.checkResultTrans(naverPayTransSVO);
	            	  if ("Success".equals(naverPayCheckBodyTransRVO.getResultCode())) {
						  // 0보다 크면 현금 영수증 버튼 노출
						  if (naverPayCheckBodyTransRVO.getTotalCashAmount().compareTo(BigDecimal.ZERO) > 0) {
							  rvo.setReceiptsYn(ButtonYn);
						  }
					  }

				}
            	//end

			}
            
            //카드영수증 버튼
            //KSHOPSR-3078 [EC] 삼성페이/카카오페이 영수증 추가
			// toss, payco 영수증 조회 추가 2021-12-16 by Andrew Kim
			if (PgConstants.PAY_MNS_CTL_ID_CARD.equals(pay.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_SAMSUNG.equals(pay.getPayMnsCtlId())
					|| PgConstants.PAY_MNS_CTL_ID_KAKAO.equals(pay.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_TOSS.equals(pay.getPayMnsCtlId())
					|| PgConstants.PAY_MNS_CTL_ID_PAYCO.equals(pay.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(pay.getPayMnsCtlId())
					|| PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(pay.getPayMnsCtlId())
			) {
				rvo.setReceiptsCardYn(ButtonYn);
			}
			
			// 페이북 머니 전용인경우 구분값 처리 (화면에서 카드번호 미노출 처리필요)
			if (payboocKiccMid.equals(pay.getMid()) || payboocTossMid.equals(pay.getMid()) || payboocSmatroMid.equals(pay.getMid())) {
				pay.setPayboocMoneyPayYn(CodeConstants.YN_Y);
			} 
			// TV에서 결제가 진행된 경우 결제 취소 시 TV_PAY_MID의 값을 사용하도록 수정  2020-03-26 by Andrew Kim
			// TV는 결제 시 PG사 MID값을 ORD_ORD_PAY_D 테이블의 MID컬럼이 아닌 TV_PAY_MID 컬럼에 저장하고 MID 컬럼에는 TV Hub MID값을 저장하므로
			// 변경하지 않고 결제 취소 시 결제 취소 에러 발생되므로 반드시 변경하여 처리되어야 함.
			// KSHOPSR-9776 리모컨 결제시 MID는 티비허브 MID로 저장되도록 변경됨-> MID로 결제취소 연동을 진행하고는 있지 않아서 주석 처리 
			//if("TVA".equals(pay.getInstprId()) && "50".equals(pay.getPgCoId())) {
			//	pay.setMid(pay.getTvPayMid());
			//}
			
			// KSHOPSR-19053 주문취소 인경우 이름 마스킹 처리
			if("cancelRequest".equals(svo.getSchPageName())) {
				pay.setCstNm(StringUtil.getMaskingCstNm(pay.getCstNm()));
				pay.setOwnNm(StringUtil.getMaskingCstNm(pay.getOwnNm()));
			}
		}
		
		// 결제변경 가능여부
		rvo.setPayChgPssYn(getChangePayPossibleYN(rvo.getOrdId(), payList) == true ? CodeConstants.YN_Y:CodeConstants.YN_N);
    	
		//KSHOPSR-10820 휴대폰 결제 출고 전 취소접수 개선
		rvo.setCurrentMonthCellPhoneYn(currentMonthCellPhoneYn);

		//구 기프티쇼
		if("OLDGIFT".equals(rvo.getOrderType())){
			rvo.setTotalFirstDsnAmt(rvo.getTotalRmDsnAmt());

			//구 기프티쇼 쿠폰
			if (rvo.getTotalRmDsnAmt().compareTo(BigDecimal.ZERO) > 0) {
				MypageOrderDsnRVO dsnRVO = new MypageOrderDsnRVO();
				dsnRVO.setDsnAmt(rvo.getTotalRmDsnAmt());
				dsnRVO.setFirstDsnAmt(rvo.getTotalRmDsnAmt());
				dsnRVO.setIntgEventNm("쿠폰할인");
				dsnRVO.setOfrClsClsfCd("50");

				dsnList.add(dsnRVO);
			}

			//구 기프티쇼 결제
			if (rvo.getDspAmt().compareTo(BigDecimal.ZERO) > 0) { // 총 결제금액
				if (rvo.getCardPayAmt().compareTo(BigDecimal.ZERO) > 0) { // 카드결제금액
					MypageOrderPayRVO payRVO = new MypageOrderPayRVO();
					payRVO.setClaimAmt(rvo.getCardPayAmt());
					payRVO.setPayMnsNm(rvo.getPayMnsNm());
					payRVO.setPayChgCnt(0);

					payList.add(payRVO);
				}

				if (rvo.getCtldPayAmt().compareTo(BigDecimal.ZERO) > 0) { // 컬쳐랜드결제금액
					MypageOrderPayRVO payRVO = new MypageOrderPayRVO();
					payRVO.setClaimAmt(rvo.getCtldPayAmt());
					payRVO.setPayMnsNm("컬쳐랜드");
					payRVO.setPayChgCnt(0);

					payList.add(payRVO);
				}

				if (rvo.getHpmnPayAmt().compareTo(BigDecimal.ZERO) > 0) { // 해피머니결제금액
					MypageOrderPayRVO payRVO = new MypageOrderPayRVO();
					payRVO.setClaimAmt(rvo.getHpmnPayAmt());
					payRVO.setPayMnsNm("해피머니");
					payRVO.setPayChgCnt(0);

					payList.add(payRVO);
				}

				if (rvo.getKtmPayAmt().compareTo(BigDecimal.ZERO) > 0) { // KT멤버십결제금액
					MypageOrderPayRVO payRVO = new MypageOrderPayRVO();
					payRVO.setClaimAmt(rvo.getKtmPayAmt());
					payRVO.setPayMnsNm("KT멤버십");
					payRVO.setPayChgCnt(0);

					payList.add(payRVO);
				}

				if (rvo.getPointPayAmt().compareTo(BigDecimal.ZERO) > 0) { // 포인트결제금액
					MypageOrderPayRVO payRVO = new MypageOrderPayRVO();
					payRVO.setClaimAmt(rvo.getPointPayAmt());
					payRVO.setPayMnsNm("알파포인트");
					payRVO.setPayChgCnt(0);

					payList.add(payRVO);
				}
			}
		}
		
        rvo.setDlvList(dlvList);
		rvo.setDsnList(dsnList);
		rvo.setPayList(payList);

		rvo.setVbankExpDate(getVbankExpDate());

		if (!"".equals(svo.getOrderPayCtlType())) {
			rvo.setCardCodeList(orderMapper.selectCardCdInfo());// 카드 리스트

			if ("payChange".equals(svo.getOrderPayCtlType())) {
				rvo.setProductPaymentPSS(mypageOrderMapper.selectProductPssPayment(svo));// 결제 가능 수단 리스트
				// 최소 청구 할인 가져 오기
//		        List<CardRVO> minimBillingDiscountList = OrderUtil.minimBillingDiscount(hierarchical);
				rvo.setMinimBillingDiscountList(new ArrayList<CardRVO>());
			}
		}

		BigDecimal usePssPnAmt = tempOrderMapper.selectUsePssPnAmt(svo.getCstId());

        if(usePssPnAmt == null || usePssPnAmt.compareTo(BigDecimal.ZERO) < 0){
            usePssPnAmt = BigDecimal.ZERO;
        }

		rvo.setUsePssPnAmt(usePssPnAmt);

		// KSHOPSR-1001 예상적립금 지급안내
		int ofrPrvsPntmAftDdCunt = 0;
		List<MypageOrderDsnRVO> pnAlwnList = mypageOrderMapper.selectOrderPnAlwnList(rvo.getOrdId());

		if (pnAlwnList != null && pnAlwnList.size() > 0) {
			for (MypageOrderDsnRVO pnAlwn : pnAlwnList) {
				if (ofrPrvsPntmAftDdCunt < pnAlwn.getOfrPrvsPntmAftDdCunt()) {
					ofrPrvsPntmAftDdCunt = pnAlwn.getOfrPrvsPntmAftDdCunt();
				}
			}
		}
		rvo.setOfrPrvsPntmAftDdCunt(ofrPrvsPntmAftDdCunt);

		// 환불계좌 조회 처리 추가 2021-03-11 by Andrew Kim
		RefundAccountRVO refundInfo = new RefundAccountRVO();

		Map<String, Object> reqMap = new HashMap<String, Object>();
		reqMap.put("ordId", svo.getOrdId());
		reqMap.put("cstId", svo.getCstId());

		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap = mypageOrderMapper.getRefundInfo(reqMap);

		if(null != resultMap && 0 < resultMap.size()) {
			LOG.info(">>>>>>>>>>>>>>>>>>>>rfninfo:{}", resultMap.get("RFN_ACN_NO") + " " + resultMap.get("RFN_ACCH_NM") + " " + resultMap.get("BN_NM"));
			refundInfo.setCstId(svo.getCstId());
			if(resultMap.containsKey("RFN_ACN_NO")) {
				refundInfo.setAcnNo(cipher.decrypt(String.valueOf(resultMap.get("RFN_ACN_NO"))));
			}
			if(resultMap.containsKey("RFN_ACCH_NM")) {
				refundInfo.setAcchNm(String.valueOf(resultMap.get("RFN_ACCH_NM")));
			}
			if(resultMap.containsKey("BN_NM")) {
				refundInfo.setBnNm(String.valueOf(resultMap.get("BN_NM")));
			}
			if(resultMap.containsKey("BN_ID")) {
				refundInfo.setBnId(String.valueOf(resultMap.get("BN_ID")));
			}
			MypageOrderRefundRVO rfnInfo = new MypageOrderRefundRVO();
			rfnInfo.setRefundAccount(refundInfo);
			rvo.setRefundInfo(rfnInfo);
		}

		return rvo;
	}

	private String getVbankExpDate() {
    	int VbankExpDate = Integer.parseInt(StringUtils.defaultString(pgMidInfoMapper.selectVBankExpDate(),"0"));
        return DateUtil.format(DateUtil.addDate(new Date(),VbankExpDate),"yyyy.MM.dd");
    }

	/**
	 * 주문/배송조회 상태별 주문건수 조회
	 *
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageOrderService#getOrderStatusCount(java.lang.String)
	 */
	@Override
	public MypageOrderStatusRVO getOrderStatusCount(MypageOrderStatusSVO svo) throws RestException {
		MypageOrderStatusRVO rvo = mypageOrderMapper.selectOrderStatusCount(svo);

		MypageOrderSVO mypageOrderSVO = new MypageOrderSVO();
		mypageOrderSVO.setCstId(svo.getCstId());
		mypageOrderSVO.setSchSttDt(svo.getSchSttDt());
		mypageOrderSVO.setSchEndDt(svo.getSchEndDt());
		mypageOrderSVO.setOldGiftYn(true);
		int totalCnt = mypageOrderMapper.selectOrderListCnt(mypageOrderSVO);

		rvo.setTotalCnt(Integer.toString(totalCnt));

		return rvo;
	}

	/**
	 * 취소/교환/반품 CS분류관리마스터 코드 조회(KSHOPSR-10600 반품은 별도로 처리함)
	 *
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageOrderService#getClaimReasonCode(java.lang.String)
	 */
	@Override
	public List<MypageCodeRVO> getClaimReasonCode(String csTpCd) throws RestException {
		List<MypageCodeRVO> rvo = mypageOrderMapper.selectClaimReasonCode(csTpCd);
		return rvo;
	}

	/**
	 * 취소/반품 환불금액 조회
	 *
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageOrderService#getOrderRefundAmt(com.kth.nkshop.emtc.domain.cst.mypage.MypageOrderClaimSVO)
	 */
	@Override
	public MypageOrderRefundRVO getOrderRefundAmt(MypageOrderClaimSVO svo) throws RestException {
		MypageOrderRefundRVO rvo = new MypageOrderRefundRVO();


		MypageOrderDetailSVO dtlSvo = new MypageOrderDetailSVO();
		dtlSvo.setOrdId(svo.getOrdId());
		dtlSvo.setCstId(svo.getCstId());
		
		if ("30".equals(svo.getCsTpCd())) {
			dtlSvo.setOrderPayCtlType("orderReturn");
		}

		if ("Y".equals(svo.getAlphaPointCancelYn())) {
			dtlSvo.setAlphaPointCancelYn("Y");
		}
		
		// 주문상세정보 조회
		MypageOrderRVO ordDetailInfo = getOrderDetail(dtlSvo);

		// 주문 상품 목록
		List<MypageOrderProductRVO> ordPrdInfoList = ordDetailInfo.getProductList();
		// 주문 상품할인 목록
		List<MypageOrderDsnRVO> ordDsnInfoList = ordDetailInfo.getDsnList();
		// 주문 결제상세 목록
		List<MypageOrderPayRVO> payInfoList = ordDetailInfo.getPayList();
		// 클레임 상품 목록
		List<MypageOrderClaimProductSVO> cnlPrdInfoList = svo.getProductList();
		// 결제취소 목록
		List<MypageOrderPayRVO> cnlPayInfoList = new ArrayList<MypageOrderPayRVO>();
		// 할인상세 목록
		List<MypageOrderDsnRVO> dsnInfoList = new ArrayList<MypageOrderDsnRVO>();

		// 주문금액
		BigDecimal ordAmt = BigDecimal.ZERO;
		// 차감금액
		BigDecimal dsnAmt = BigDecimal.ZERO;
		// 취소금액
		BigDecimal cnlAmt = BigDecimal.ZERO;
		// 반품배송비
		BigDecimal rtnDlvfAmt = BigDecimal.ZERO;
		// 총잔여금액
		BigDecimal totalRmAmt = BigDecimal.ZERO;
		// 총취소금액
		BigDecimal totalCnlAmt = BigDecimal.ZERO;
		// 총취소할인금액
		BigDecimal totalCnlDsnAmt = BigDecimal.ZERO;
		// 주문수량
		BigDecimal ordQty = BigDecimal.ZERO;
		// 잔여수량
		BigDecimal rmQty = BigDecimal.ZERO;
		// 취소수량
		BigDecimal cnlQty = BigDecimal.ZERO;

		SimpleDateFormat fm = new SimpleDateFormat("yyyyMMddHHmmss");

		for (MypageOrderProductRVO ordPrdInfo : ordPrdInfoList) {

			ordPrdInfo.setCnlAmt(BigDecimal.ZERO);

			for (MypageOrderClaimProductSVO cnlPrd : cnlPrdInfoList) {

				if (cnlPrd.getOrdSeq().equals(ordPrdInfo.getOrdSeq()) && cnlPrd.getOrdId().equals(ordPrdInfo.getOrdId()) && ordPrdInfo.getRmQty() > 0) {
					ordQty = BigDecimal.valueOf(ordPrdInfo.getOrdQty());
					rmQty = BigDecimal.valueOf(ordPrdInfo.getRmQty());
					cnlQty = BigDecimal.valueOf(cnlPrd.getCnlQty());
					totalRmAmt = ordPrdInfo.getTotalRmAmt();
					dsnAmt = BigDecimal.ZERO;

					ordAmt = ordAmt.add(ordPrdInfo.getOrdAmt().divide(ordQty, BigDecimal.ROUND_UP).multiply(cnlQty));

					// 할인정보리스트
					for (MypageOrderDsnRVO ordDsnInfo : ordDsnInfoList) {
						if (cnlPrd.getOrdSeq().equals(ordDsnInfo.getOrdSeq()) && ("30".equals(ordDsnInfo.getOfrClsClsfCd())
								|| "40".equals(ordDsnInfo.getOfrClsClsfCd()) || "50".equals(ordDsnInfo.getOfrClsClsfCd())
								|| "70".equals(ordDsnInfo.getOfrClsClsfCd()) || "80".equals(ordDsnInfo.getOfrClsClsfCd()))) {
							if ("50".equals(ordDsnInfo.getOfrClsClsfCd())) {
								if (rmQty.compareTo(cnlQty) == 0) {
									dsnAmt = dsnAmt.add(ordDsnInfo.getDsnAmt());
									ordDsnInfo.setTotalDsnAmt(ordDsnInfo.getDsnAmt());

									dsnInfoList.add(ordDsnInfo);
								}
							}else {
								dsnAmt = dsnAmt.add(ordDsnInfo.getDsnAmt().multiply(cnlQty));
								ordDsnInfo.setTotalDsnAmt(ordDsnInfo.getDsnAmt().multiply(cnlQty));

								dsnInfoList.add(ordDsnInfo);
							}
						}
					}

					totalCnlDsnAmt = totalCnlDsnAmt.add(dsnAmt);
					cnlAmt = totalRmAmt.divide(rmQty, BigDecimal.ROUND_UP).multiply(cnlQty).subtract(dsnAmt);

					// 배송비조회하기 위해 set
					ordPrdInfo.setCnlQty(cnlPrd.getCnlQty());
					ordPrdInfo.setCnlAmt(cnlAmt);
					ordPrdInfo.setDspAmt(ordPrdInfo.getDspAmt().divide(ordQty, BigDecimal.ROUND_UP).multiply(cnlQty));

					// 반품배송비
					if ("30".equals(svo.getCsTpCd()) || "25".equals(svo.getCsTpCd())) {
						// 배송지역구분코드 구하기
						DeliveryFeeSVO dlvfSVO = new DeliveryFeeSVO();

						List<DeliveryFeeProductSVO> productSVOList = new ArrayList<>();

						DeliveryFeeProductSVO dlvfPrdSVO = new DeliveryFeeProductSVO();
						dlvfPrdSVO.setPrdId(cnlPrd.getPrdId());

						productSVOList.add(dlvfPrdSVO);

						dlvfSVO.setProductSVOList(productSVOList);

						// 반품 배송비 계산(제주/도서산산 포함)
						if (!StringUtils.isEmpty(svo.getNewZipNo())) {
							dlvfSVO.setZipNo(svo.getNewZipNo());
							dlvfSVO.setDlvBscAddr(svo.getNewLnmBscAddr());
						}else if (!StringUtils.isEmpty(svo.getNewCstDlvAddrId())) {
							dlvfSVO.setCstDlvAddrId(svo.getNewCstDlvAddrId());
						}else {
							dlvfSVO.setCstDlvAddrId(ordPrdInfo.getCstDlvAddrId());
						}

						// KSHOPSR-1162 제주도/도서산간 지역 추가 배송비 미부과
		            	String dlvArTpCd = deliveryFeeMapper.selectDlvArTpCd(dlvfSVO);

		            	if (StringUtil.isEmpty(dlvArTpCd)) {
		            		dlvArTpCd = deliveryFeeMapper.selectRnmDlvArTpCd(dlvfSVO);
		            	}

		            	cnlPrd.setDlvArTpCd(StringUtils.defaultString(dlvArTpCd,"10"));

						/**
						 * 반품배송비 책정시 책임주체 업체일 경우 0원 셋팅 쿼리 수정(KSHOPSR-10600작업으로 삭제)
						 * ORD_CS_CLS_M -> CS_TP_CD = '91' (emc반품)
                         * 상품불만 → 파손/구성품누락 등 상품불량       912702
                         * 배송불만 → 배송지연/포장불량/배송 오류       912703
                         * 제공 내용(상품정보)와 다름                912706
						 */
						cnlPrd.setOrgOrdDtm(fm.format(ordDetailInfo.getOrdDtm()));
						
						// KSHOPSR-10600 고객반품접수코드 - CS분류코드에 따른 반품배송비 조회 
						BigDecimal rtnDeliveryAmt = mypageOrderMapper.selectRtnDeliveryAmt(cnlPrd);

						if (rtnDeliveryAmt != null) {
						    rtnDlvfAmt = rtnDlvfAmt.add(rtnDeliveryAmt.multiply(cnlQty).multiply(BigDecimal.valueOf(-1)));
							cnlPrd.setRtnDlvfAmt(rtnDeliveryAmt.multiply(cnlQty));
						}
					}
				}
			}
		}

		// 배송비 조회 목록
		List<DeliveryFeeSVO> deliveryFeeSVOS = new ArrayList<>();

		for (MypageOrderProductRVO ordPrdInfo : ordPrdInfoList) {
			if (ordPrdInfo.getRmQty()-ordPrdInfo.getCnlQty() > 0) {
				// 배송비조회 취소상품목록
				DeliveryFeeProductSVO deliveryFeeProductSVO = new DeliveryFeeProductSVO();
				deliveryFeeProductSVO.setPrdId(ordPrdInfo.getPrdId());
				deliveryFeeProductSVO.setUntSeq(ordPrdInfo.getUntSeq());
				deliveryFeeProductSVO.setOrdQty(ordPrdInfo.getRmQty()-ordPrdInfo.getCnlQty());
				deliveryFeeProductSVO.setOrdAmt(ordPrdInfo.getTotalRmAmt().subtract(ordPrdInfo.getCnlAmt()));

				// 배송비조회 배송지정보
				boolean flag = true;
				for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
					if (deliveryFeeSVO.getCstDlvAddrId().equals(ordPrdInfo.getCstDlvAddrId())) {
						List<DeliveryFeeProductSVO> temp = deliveryFeeSVO.getProductSVOList();
						temp.add(deliveryFeeProductSVO);
						deliveryFeeSVO.setProductSVOList(temp);

						flag = false;
						break;
					}
				}
				if (flag) {
					DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO(); // 배송 주소 세팅
					deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(ordPrdInfo.getCstDlvAddrId()));
					List<DeliveryFeeProductSVO> temp = new ArrayList<>();
					temp.add(deliveryFeeProductSVO);
					deliveryFeeSVO.setProductSVOList(temp);
					deliveryFeeSVOS.add(deliveryFeeSVO);
				}
			}
		}

		// 배송비
		BigDecimal afTotalDlvf = BigDecimal.ZERO; // 변경된 전체 배송비

		if (deliveryFeeSVOS.size() != 0) {
			for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
				deliveryFeeSVO.setOrgOrdDtm(fm.format(ordDetailInfo.getOrdDtm())); //원주문일시의 배송비데이터로 조회
				deliveryFeeSVO.setOrdId(ordDetailInfo.getOrdId());  //원주문번호로 배송비일련번호 조회
				List<DeliveryFeeRVO> deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO); // 배송비 조회
				for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
					if ((deliveryFeeRVO.getRowspan() < 2 || deliveryFeeRVO.getRowspan() == deliveryFeeRVO.getRowRn()) && deliveryFeeRVO.getSubSumDlvf().compareTo(BigDecimal.ZERO) > 0) {
						afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
					}
				}
			}
		}

		// 원주문 배송비와 비교
		if (ordDetailInfo.getTotalDlvfAmt().compareTo(afTotalDlvf) != 0) {
			rvo.setTotalDlvfAmt(ordDetailInfo.getTotalDlvfAmt().subtract(afTotalDlvf));
		} else {
			rvo.setTotalDlvfAmt(BigDecimal.ZERO);
		}
		
		// 반품배송비
		if ("30".equals(svo.getCsTpCd())) {
			// 조건부무료(조건부 부합) 상품 주문에 대해 BO 반품 시에는 (협력사 정산 완료 이슈 등 고려해) 조건부가 미달되더라도 별도 원 배송비를 차감하지 않고 있습니다.
			// EMC에서도 원주문 배송비 차감 제외 
			/*if (ordDetailInfo.getTotalDlvfAmt().compareTo(BigDecimal.ZERO) != 0) {
				rvo.setTotalDlvfAmt(ordDetailInfo.getTotalDlvfAmt());
			}else {
				rvo.setTotalDlvfAmt(BigDecimal.ZERO);
			}*/
			rvo.setTotalDlvfAmt(BigDecimal.ZERO);
			rvo.setRtnDlvfAmt(rtnDlvfAmt);
		}else if ("25".equals(svo.getCsTpCd())) {
			rvo.setTotalDlvfAmt(BigDecimal.ZERO);
			rvo.setRtnDlvfAmt(rtnDlvfAmt);
		}else {
			rvo.setRtnDlvfAmt(BigDecimal.ZERO);
		}

		// 결제상세 정렬 (정렬순서 : 실결제수단 -> 알파포인트 -> 적립금)
		Collections.sort(payInfoList, new Comparator<MypageOrderPayRVO>() {
			@Override
			public int compare(MypageOrderPayRVO o1, MypageOrderPayRVO o2) {
				if ("05".equals(o1.getPayMnsCtlId())) {
					return 1;
				}else if ("05".equals(o2.getPayMnsCtlId())) {
					return -1;
				}else if ("18".equals(o1.getPayMnsCtlId())) {
					return 1;
				}else if ("18".equals(o2.getPayMnsCtlId())) {
					return -1;
				}else {
					if (Integer.parseInt(o1.getPayMnsCtlId()) > Integer.parseInt(o2.getPayMnsCtlId())) {
						return 1;
					} else if (Integer.parseInt(o1.getPayMnsCtlId()) < Integer.parseInt(o2.getPayMnsCtlId())) {
						return -1;
					} else {
						return 0;
					}
				}
			}
		});
		
		LOG.info("주문번호:{}, 주문가격:{}, 할인가격:{}, 원주문배송비:{}, 반품배송비:{}", svo.getOrdId(), ordAmt, totalCnlDsnAmt,rvo.getTotalDlvfAmt(),rtnDlvfAmt);
		totalCnlAmt = ordAmt.subtract(totalCnlDsnAmt).add(rvo.getTotalDlvfAmt()).add(rtnDlvfAmt);
		

		BigDecimal totalReturnAmt = ordAmt.subtract(totalCnlDsnAmt).add(rvo.getTotalDlvfAmt()).add(rtnDlvfAmt);
		BigDecimal taxTotalReturnAmt = BigDecimal.ZERO;


		// 세금계산서 신청한 주문건인경우 환불 예정금액은 함수호출하여 조회(반품인경우만 체크)
		if ("Y".equals(ordDetailInfo.getTaxinvcYn()) && "30".equals(svo.getCsTpCd())) {
			String ordStr = "";

			for (MypageOrderClaimProductSVO cnlPrd : cnlPrdInfoList) {
				ordStr += (ordStr.length() > 0 ? " " : "") + cnlPrd.getOrdId() + "," + cnlPrd.getOrdSeq() + "," + cnlPrd.getCnlQty() + "," + cnlPrd.getRtnDlvfAmt();
			}

			if (StringUtil.isNotEmpty(ordStr)) {
				TaxSVO taxSvo = new TaxSVO();
				taxSvo.setOrderStr(ordStr);
				taxSvo.setRtnRfnGb("RTN");
				List<TaxRVO> taxRvoList = mypageTaxMapper.slectTaxRefundAmt(taxSvo);

				if (taxRvoList != null && taxRvoList.size() > 0) {
					for (TaxRVO tax : taxRvoList) {
						MypageOrderPayRVO payTaxInfo = new MypageOrderPayRVO();
						if ("0000".equals(tax.getResultCode()) && tax.getRfnAmt().compareTo(BigDecimal.ZERO) > 0 ) {
							taxTotalReturnAmt = taxTotalReturnAmt.add(tax.getRfnAmt());

							for (MypageOrderPayRVO payInfo : payInfoList) {
								if (payInfo.getPayMnsCtlId().equals(tax.getPayMnsCtlId())) {
									BeanUtils.copyProperties(payInfo, payTaxInfo);
								}
							}

							payTaxInfo.setCncrId(svo.getCstId());
							payTaxInfo.setInstprId(svo.getInstprId());
							payTaxInfo.setMdfprId(svo.getInstprId());
							payTaxInfo.setPayMnsCtlId(tax.getPayMnsCtlId());
							cnlPayInfoList.add(payTaxInfo);
						} else {
							throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "세금계산서 신청후 취소/반품 오류-주문번호:" + svo.getOrdId());
						}
					}

					// 환불예정금액과 결제취소 전체금액이 일치하지 않는경우 기존 계산된 전체취소금액으로 노출시킨다.
					if (taxTotalReturnAmt.compareTo(totalReturnAmt) == 0) {
						totalReturnAmt = taxTotalReturnAmt;
					}

					rvo.setTaxInvcOrderList(taxRvoList);
				}
			}
		} else {
			// 환불정보
			for (MypageOrderPayRVO payInfo : payInfoList) {

				if (totalCnlAmt.compareTo(BigDecimal.ZERO) == 0) {
					break;
				}

				if ("N".equals(payInfo.getCnlYn()) && payInfo.getRfnPssAmt().compareTo(BigDecimal.ZERO) > 0) {
					if ("02".equals(payInfo.getPayMnsCtlId())) {
						if ("10".equals(payInfo.getPayStsCd())) {
							if (payInfo.getClaimAmt().compareTo(totalCnlAmt) <= 0) {
								payInfo.setBlanceAmt(payInfo.getClaimAmt());
								payInfo.setRfnPssAmt(payInfo.getClaimAmt());
								totalCnlAmt = totalCnlAmt.subtract(payInfo.getClaimAmt());
							}else {
								throw new RestException(HttpStatus.BAD_REQUEST, "부분취소 불가 오류");
							}
						}else {
							if (payInfo.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
								payInfo.setBlanceAmt(payInfo.getRfnPssAmt());
								totalCnlAmt = totalCnlAmt.subtract(payInfo.getRfnPssAmt());
							} else if (payInfo.getRfnPssAmt().compareTo(totalCnlAmt) > 0) {
								payInfo.setBlanceAmt(totalCnlAmt);
								totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
							}
						}
					}else {
						if (payInfo.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
							payInfo.setBlanceAmt(payInfo.getRfnPssAmt());
							totalCnlAmt = totalCnlAmt.subtract(payInfo.getRfnPssAmt());
						} else if (payInfo.getRfnPssAmt().compareTo(totalCnlAmt) > 0 && ("Y".equals(payInfo.getParCnlPssYn()) || "30".equals(svo.getCsTpCd()))) {
							// 주문배송비가 존재하는 현금성 상품인경우 해당로직을 태우기 위해 반품인경우 추가 
							payInfo.setBlanceAmt(totalCnlAmt);
							totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
						} 
					}
				}
				
				if (payInfo.getBlanceAmt() != null && payInfo.getBlanceAmt().compareTo(BigDecimal.ZERO) > 0) {
					payInfo.setCncrId(svo.getCstId());
					payInfo.setInstprId(svo.getInstprId());
					payInfo.setMdfprId(svo.getInstprId());
					cnlPayInfoList.add(payInfo);
				}
			}
		}

		LOG.info("===============세금영수증 신청여부  :{}, 환불예정금액 : {}, 계산된 환불 예정금액 : {} ", ordDetailInfo.getTaxinvcYn(), taxTotalReturnAmt, totalReturnAmt);

		// 환불계좌정보 필요 여부 : 무통장입금, 핸드폰익월결제
		boolean flag = false;
		for (MypageOrderPayRVO cnlPayInfo : cnlPayInfoList) {
			if ("02".equals(cnlPayInfo.getPayMnsCtlId()) && !"10".equals(cnlPayInfo.getPayStsCd())) {
				flag = true;
				break;
			}
			if ("10".equals(cnlPayInfo.getPayMnsCtlId())) {
				// KSHOPSR-10820 휴대폰 결제 출고 전 취소접수 개선 당월만 체크하여 환불 계좌 노출로 인하여 익월 주문 취소 안되는 문제 수정
				//if (DateUtil.format(new Date(),"yyyyMM").equals(DateUtil.format(cnlPayInfo.getApvDtm(),"yyyyMM"))){
					flag = true;
					break;
				//}
			}
		}

		if (flag) {
			// 환불계좌정보 조회
			RefundAccountSVO refundAccountSVO = new RefundAccountSVO();
			refundAccountSVO.setCstId(ordDetailInfo.getCstId());
			refundAccountSVO.setCurrentPage(1);
			refundAccountSVO.setRowsPerPage(1);
			refundAccountSVO.setRowsPerList(1);

			PagingVO<RefundAccountRVO> pagingVO = simpleMypageService.findRefundAccount(refundAccountSVO);

			if (pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
				rvo.setRefundAccount(pagingVO.getList().get(0));
			}
		}

		rvo.setTaxInvcYn(ordDetailInfo.getTaxinvcYn());
		rvo.setOrdType(ordDetailInfo.getOrdType());
		rvo.setOrdAmt(ordAmt);
		rvo.setDsnAmt(totalCnlDsnAmt);
		rvo.setTotalRmAmt(totalReturnAmt);
		rvo.setDsnList(dsnInfoList);
		rvo.setPayList(cnlPayInfoList);

		return rvo;
	}

	/**
	 * 주문취소 처리
	 *
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageOrderService#setOrderCancel(com.kth.nkshop.emtc.domain.cst.mypage.MypageOrderClaimSVO)
	 */
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	@IntegrityConstraint(trstId = "'TRC010-'.concat(#svo.getOrdId()).concat(#svo.getCstId())")
	public boolean setOrderCancel(MypageOrderClaimSVO svo) throws RestException {
		if(StringUtil.isNotEmpty(svo.getEncodeAcnNo())){
			svo.setAcnNo(cipher.decrypt(svo.getEncodeAcnNo()));
		}

		// KSHOPSR-19053 예금주명 마스킹 검증 - 마스킹된 값이 전송된 경우 기존 환불정보에서 원본 조회
		if (StringUtil.isNotEmpty(svo.getAcchNm()) && svo.getAcchNm().contains("*")) {
			Map<String, Object> reqMap = new HashMap<>();
			reqMap.put("ordId", svo.getOrdId());
			reqMap.put("cstId", svo.getCstId());
			Map<String, Object> rfnInfo = mypageOrderMapper.getRefundInfo(reqMap);

			if (rfnInfo != null && rfnInfo.get("RFN_ACCH_NM") != null) {
				svo.setAcchNm((String) rfnInfo.get("RFN_ACCH_NM"));
			} else {
				throw new RestException(HttpStatus.BAD_REQUEST, "예금주명을 확인해 주세요.");
			}
		}

		MypageOrderDetailSVO dtlSvo = new MypageOrderDetailSVO();
		dtlSvo.setOrdId(svo.getOrdId());
		dtlSvo.setCstId(svo.getCstId());
		dtlSvo.setPayStsCd("20");

		// 주문상세정보 조회
		MypageOrderRVO ordDetail = getOrderDetail(dtlSvo);

		// 처리시스템구분코드
		String hngSysTpCs = "";

		// 접수방법구분코드
		String acpWayTpCd = "";

		// 매출구분코드
		String slsTpCd = "";

		// 적립금부여이력 기타내용
		String etcCnn = "";

		// 시스템ID set
		if ("005".equals(svo.getMdaTpCd())) {
			CommonUtil.setMcSystemId(svo);
			hngSysTpCs = CodeConstants.HNG_SYS_TP_CD_MC;
			acpWayTpCd = "03";
			slsTpCd = "03";
			etcCnn = "MOB Order cancel";
		} else {
			CommonUtil.setEcSystemId(svo);
			hngSysTpCs = CodeConstants.HNG_SYS_TP_CD_EC;
			acpWayTpCd = "04";
			slsTpCd = "02";
			etcCnn = "WEB Order cancel";
		}

		// 주문 상품 목록
		List<MypageOrderProductRVO> ordPrdList = ordDetail.getProductList();
		// 주문 상품할인 목록
		List<MypageOrderDsnRVO> dsnList = ordDetail.getDsnList();
		// 주문 결제상세 목록
		List<MypageOrderPayRVO> payList = new ArrayList<MypageOrderPayRVO>();
		// 결제취소 목록
		List<MypageOrderPayRVO> cnlPayList = new ArrayList<MypageOrderPayRVO>();
		// 주문 취소 목록
		List<MypageOrderClaimProductSVO> cnlPrdList = svo.getProductList();
		// 네이버페이 취소시 과세/면세 구분하기 위한 상품정보
		List<MypageOrderClaimProductSVO> naverPayCancelPrdList = new ArrayList<MypageOrderClaimProductSVO>();

		// 메일발송 - 주문 정보
		MypageOrderRVO orderCancelInfo = new MypageOrderRVO();
		// 메일발송 - 상품 목록
		List<MypageOrderProductRVO> orderCancelPrdList = new ArrayList<MypageOrderProductRVO>();
		// 메일발송 - 환불 정보
		MypageOrderRefundRVO refundInfo = getOrderRefundAmt(svo);
		// 메일발송 - 결제 취소 목록
		List<OrderPaySVO> payCancelList = new ArrayList<OrderPaySVO>();

		List<OrderCashRcpSVO> orderCashRcpList = new ArrayList<OrderCashRcpSVO>();

		// 출고전취소 주문ID
		String claimOrdId = "";

		// 주문금액
		BigDecimal ordAmt = BigDecimal.ZERO;
		// 차감금액
		BigDecimal cnlAmt = BigDecimal.ZERO;
		// 차감할인금액
		BigDecimal cnlDsnAmt = BigDecimal.ZERO;
		// 총잔여금액
		BigDecimal totalRmAmt = BigDecimal.ZERO;
		// 총취소금액
		BigDecimal totalCnlAmt = BigDecimal.ZERO;
		// 총취소할인금액
		BigDecimal totalCnlDsnAmt = BigDecimal.ZERO;
		// 취소수량
		BigDecimal cnlQty = BigDecimal.ZERO;
		// 잔여수량
		BigDecimal rmQty = BigDecimal.ZERO;
		// 반품배송비
		BigDecimal dlvfAmt = BigDecimal.ZERO;
		// 출고전취소 여부
		boolean dlvBgnCnlFlag = false;

		String goodName = "";
		int goodCnt = 0;
		int totRmQty = 0;

		SimpleDateFormat fm = new SimpleDateFormat("yyyyMMddHHmmss");
		
		// 출고전 취소 목록
		List<MypageOrderClaimProductSVO> dlvBgnCnlClaimPrdList = new ArrayList<MypageOrderClaimProductSVO>();
		// 취소 목록
		List<MypageOrderClaimProductSVO> cnlClaimPrdList = new ArrayList<MypageOrderClaimProductSVO>();
		
		// 문자 발송용 취소 목록
		List<MypageOrderProductRVO> orderDlvBgnCancelPrdList = new ArrayList<MypageOrderProductRVO>();
		List<MypageOrderProductRVO> orderClaimCancelPrdList = new ArrayList<MypageOrderProductRVO>();
		
		// KSHOPSR-11420 pg역환 개발(TV리모컨결제에 대한 방어 처리 추가)
		if (!getEmcCancelPssInfo(ordDetail.getPayList())) {
			throw new RestException(HttpStatus.BAD_REQUEST, "해당 주문은 취소 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
		}
		
		// KSHOPSR-13867 장바구니 주문중 세금계산서가 이미 신청된경우 부분취소/부분출고전취소 불가 처리 
		if (CodeConstants.YN_Y.equals(ordDetail.getTaxApplYn())) {
			throw new OrderErrorCodeException("AC003", "해당 주문은 고객세금계산서 신청건으로 취소 불가합니다.");
		}

		// E쿠폰 상품인 경우 기프티쇼상품마스터 테이블에서 취소가능 여부가 Y인 경우만 취소가능
		if(CodeConstants.YN_Y.equals(ordPrdList.get(0).getEcpnPrdYn())){
			// 기프티쇼상품마스터 테이블에서 취소가능 여부 조회
			String prdId = ordPrdList.get(0).getPrdId();
			Map<String, Object> emcGftsPrdMMap = mypageClaimMapper.selectEmcGftsPrdM(prdId);
			LOG.info("emcGftsPrdMMap >>>>>>>>>>>>>>> {}", emcGftsPrdMMap);

			// 취소가능여부가 Y인 경우에만 취소 (기존 주문건에 대해서 기프티쇼상품마스터 테이블에 없는 경우는 취소가능해야함)
			if(emcGftsPrdMMap != null && !"Y".equals(emcGftsPrdMMap.getOrDefault("CNL_PSS_YN", ""))){
				throw new RestException(HttpStatus.BAD_REQUEST, "해당 주문은 취소 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
			}
		}
		
		for (MypageOrderProductRVO ordPrd : ordPrdList) {
			totRmQty = totRmQty + ordPrd.getRmQty();
			for (MypageOrderClaimProductSVO cnlPrd : cnlPrdList) {

				if (cnlPrd.getOrdSeq().equals(ordPrd.getOrdSeq()) && cnlPrd.getOrdId().equals(ordPrd.getOrdId())) {
					//KSHOPSR-10918 출고전 취소 초과 접수 건 방어 처리 -> 잔여 수량이 1개 미만 인 경우 취소 불가 상태로 진행 안되도록 수정
					if(ordPrd.getRmQty() < 1) {
						throw new RestException(HttpStatus.BAD_REQUEST, "취소 불가 상태");
					}
					if("".equals(goodName)){
						goodName = ordPrd.getPrdNm();

						if(goodName.getBytes().length > 40){
							goodName = String.format("%s...",goodName.substring(0,13));
						}

						if(cnlPrdList.size() > 1) {
							goodName = String.format("%s 외 %s",goodName,String.valueOf((cnlPrdList.size()-1)));
						}
					}
					goodCnt += cnlPrd.getCnlQty();

					// 취소 가능상태인지 확인
					if ((!"10".equals(ordPrd.getOrdStsCd()) && !"20".equals(ordPrd.getOrdStsCd())
							&& !"25".equals(ordPrd.getOrdStsCd()) && !"30".equals(ordPrd.getOrdStsCd())) || ordPrd.getRmQty() < cnlPrd.getCnlQty() || ordPrd.getRmQty() < 1) {
						throw new RestException(HttpStatus.BAD_REQUEST, "취소 불가 상태");
					}

					// E쿠폰 상품의 취소 가능 여부 (1. E쿠폰상품, 2.결제완료, 3.예약주문 상태인 경우만 취소 가능)
					if(CodeConstants.YN_Y.equals(ordPrd.getEcpnPrdYn())){
//						if(("20".equals(ordPrd.getOrdStsCd()) && !"20".equals(ordPrd.getEcpnDstStsCd())) || !"20".equals(ordPrd.getOrdStsCd())){
						if( ("20".equals(ordPrd.getOrdStsCd()) &&
								!( "00".equals(ordPrd.getEcpnDstStsCd()) || "20".equals(ordPrd.getEcpnDstStsCd()) ) )){
//							throw new RestException(HttpStatus.BAD_REQUEST, "E쿠폰 상품은 예약주문 상태만 취소 할 수 있습니다.");
							throw new RestException(HttpStatus.BAD_REQUEST, "취소 불가 상태 입니다.");
						}
					}

					// E쿠폰 예약주문상태 10분전 상태만 취소가능
					if(CodeConstants.YN_Y.equals(ordPrd.getEcpnPrdYn()) && "20".equals(ordPrd.getEcpnDstStsCd())){
						// 예약주문시간
						String bkgDstDtm = mypageClaimMapper.selectBkgDstDtm(ordPrd);
						ordPrd.setBkgDstDtm(bkgDstDtm);		// 알림톡 예약발송일시에 필요
						// 현재시간
						String nowStr = DateUtil.getToday("yyyyMMddHHmmss");

						try {
							// Date 포맷
							Date bkgDstTime = StringUtil.toDate(bkgDstDtm,"yyyyMMddHHmmss");
							Date nowTime = StringUtil.toDate(nowStr, "yyyyMMddHHmmss");
							Calendar cal = Calendar.getInstance();
							cal.setTime(bkgDstTime);
							cal.add(Calendar.MINUTE, -10);
							Date tenMinutesAgo = cal.getTime();

							if (nowTime.before(tenMinutesAgo)) {
								// 예약취소 가능
							} else {
								throw new RestException(HttpStatus.BAD_REQUEST, "E쿠폰 예약시간 10분전에는 취소가 불가능 합니다.");
							}
						} catch (Exception e) {
							LOG.error("E쿠폰 예약구매 시간 체크 : {}", e.getMessage());
							throw new RestException(HttpStatus.BAD_REQUEST, "E쿠폰 예약시간 10분전에는 취소가 불가능 합니다.");
						}


					}

					cnlPrd.setAcpWayTpCd(acpWayTpCd);

					// 출고전취소
					if ("30".equals(ordPrd.getOrdStsCd())) {
						// 출고전취소 여부
						dlvBgnCnlFlag = true;

						//사은품 포함시 고객센터 안내
						if ("Y".equals(ordPrd.getGfInclYn())) {
							throw new RestException(HttpStatus.BAD_REQUEST, "사은품 포함시 출고전취소 불가");
						}
						
						//KSHOPSR-10820 휴대폰 결제 출고 전 취소접수 개선
						if (ordDetail.getPayList() != null && ordDetail.getPayList().size() > 0) {
							for(MypageOrderPayRVO pay:ordDetail.getPayList()) {
								// 휴대폰 결재인 경우 
								if(StringUtil.isNotEmpty(pay.getPayMnsCtlId()) && PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(pay.getPayMnsCtlId()) && pay.getRfnPssAmt().compareTo(BigDecimal.ZERO) != 0) {
									// 당월 결제의 경우 출고전 취소 불가
									if (DateUtil.format(new Date(),"yyyyMM").equals(DateUtil.format(pay.getApvDtm(),"yyyyMM"))){
										throw new RestException(HttpStatus.BAD_REQUEST, "당월 휴대폰 결제 출고전취소 불가");
									}
								}
								
								// KSHOPSR-15664 출고전 취소(휴대폰결제(전월), 무통장입금완료) 인경우 환불계좌가 없는경우 방어처리
								if(StringUtil.isNotEmpty(pay.getPayMnsCtlId()) && pay.getRfnPssAmt().compareTo(BigDecimal.ZERO) != 0
										&& (PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(pay.getPayMnsCtlId()) 
										|| (PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pay.getPayMnsCtlId()) && !CodeConstants.ORD_STS_10.equals(pay.getPayStsCd()))) 
								) {
									if (StringUtil.isEmpty(svo.getBnId()) || StringUtil.isEmpty(svo.getAcnNo()) || StringUtil.isEmpty(svo.getAcchNm())) {
										throw new RestException(HttpStatus.BAD_REQUEST, "환불계좌가 필요합니다.");
									}
								}
							}
						}

						// 출고전취소 주문기본마스터 신규 생성
						if ("".equals(claimOrdId)) {
							claimOrdId = mypageOrderMapper.selectCliamOrdId();
							svo.setClaimOrdId(claimOrdId);

							mypageOrderMapper.insertOrderClaimMaster(svo);
						}

						// 배송지역구분코드 구하기
						DeliveryFeeSVO dlvfSVO = new DeliveryFeeSVO();

						List<DeliveryFeeProductSVO> productSVOList = new ArrayList<>();

						DeliveryFeeProductSVO dlvfPrdSVO = new DeliveryFeeProductSVO();
						dlvfPrdSVO.setPrdId(cnlPrd.getPrdId());

						productSVOList.add(dlvfPrdSVO);

						dlvfSVO.setCstDlvAddrId(ordPrd.getCstDlvAddrId());
						dlvfSVO.setProductSVOList(productSVOList);

						// KSHOPSR-1162 제주도/도서산간 지역 추가 배송비 미부과
		            	String dlvArTpCd = deliveryFeeMapper.selectDlvArTpCd(dlvfSVO);

		            	if (StringUtil.isEmpty(dlvArTpCd)) {
		            		dlvArTpCd = deliveryFeeMapper.selectRnmDlvArTpCd(dlvfSVO);
		            	}

		            	cnlPrd.setDlvArTpCd(StringUtils.defaultString(dlvArTpCd,"10"));

						// 반품배송비 조회
						cnlPrd.setOrgOrdDtm(fm.format(ordDetail.getOrdDtm()));
						dlvfAmt = mypageOrderMapper.selectRtnDeliveryAmt(cnlPrd);

						// 출고전취소 주문기본상세 신규 생성
						cnlPrd.setClaimOrdId(claimOrdId);
						cnlPrd.setOrdClsfCd("70"); // 주문유형코드 "70:출고전취소"
						cnlPrd.setOrdStsCd("70"); // 주문상태코드 "70:출고전취소접수"
						cnlPrd.setInstprId(svo.getInstprId());

						// 할인정보리스트
						cnlQty = BigDecimal.valueOf(cnlPrd.getCnlQty());
						rmQty = BigDecimal.valueOf(ordPrd.getRmQty());
						totalRmAmt = ordPrd.getTotalRmAmt();

						ordAmt = ordPrd.getOrdAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), BigDecimal.ROUND_UP).multiply(cnlQty);

						for (MypageOrderDsnRVO dsn : dsnList) {
							if (cnlPrd.getOrdSeq().equals(dsn.getOrdSeq()) && ("30".equals(dsn.getOfrClsClsfCd())
									|| "40".equals(dsn.getOfrClsClsfCd()) || "50".equals(dsn.getOfrClsClsfCd())
									|| "70".equals(dsn.getOfrClsClsfCd()) || "80".equals(dsn.getOfrClsClsfCd()))) {
								if ("50".equals(dsn.getOfrClsClsfCd())) {
									if (rmQty.compareTo(cnlQty) == 0) {
										cnlDsnAmt = cnlDsnAmt.add(dsn.getDsnAmt());
									}
								}else {
									cnlDsnAmt = cnlDsnAmt.add(dsn.getDsnAmt().multiply(cnlQty));
								}
							}
						}

						cnlAmt = ordAmt.subtract(cnlDsnAmt);

						cnlPrd.setCnlAmt(cnlAmt);
						cnlPrd.setCnlDsnAmt(cnlDsnAmt);
						cnlPrd.setCstId(svo.getCstId());
						
						//KSHOPSR-10724 일부출고전취소접수를 포함한 전체주문취소처리시 주문취소건에 대한 환불미처리 개선
						//totalCnlAmt = totalCnlAmt.add(cnlAmt);
						//totalCnlDsnAmt = totalCnlDsnAmt.add(cnlDsnAmt);

						for (int i = 0; i < cnlQty.intValue(); i++) {
							cnlPrd.setClaimOrdSeq(mypageOrderMapper.selectClaimOrdSeq(claimOrdId));

							// ORD_ORD_BSC_D[주문기본상세] 출고전취소 주문기본상세 insert
							mypageOrderMapper.insertOrderClaimDetail(cnlPrd);

							if (dlvfAmt.compareTo(BigDecimal.ZERO) > 0) {
								cnlPrd.setDlvfOtkClsfCd("30");
								cnlPrd.setDlvfAmt(dlvfAmt.multiply(cnlQty));

								// 매입 유형이 직매입이거나 배송 유형이 직배송/센터배송인 경우 kth 코드로 세팅 추가 2020-04-14 by Andrew Kim
								List<Map<String, Object>> dlrInfo = new ArrayList<Map<String, Object>>();
								String prsClsfCd = "";    // 상품의 매입유형코드 - 00 : 직매입
								String dlvMtdTpCd = "";    // 상품의 배송방식코드 - 2 : 직배송 / 3 : 센터배송

								// 상품의 매입유형코드와 배송방식 구분코드값이 확인되지 않을 경우는 무조건 업체의 협력사 코드 입력
								// 매입유형코드와 배송방식 구분코드가 있을 경우 직매입 또는 직배송/센터배송인 경우에만 kth 코드 입력
								if(null != ordPrd.getPrdId() && !"".equals(ordPrd.getPrdId())) {
									dlrInfo = mypageOrderMapper.getDlrInfo(ordPrd.getPrdId());

									if(null != dlrInfo && 0 < dlrInfo.size()) {
										prsClsfCd = dlrInfo.get(0).get("PRS_CLSF_CD").toString();
										dlvMtdTpCd = dlrInfo.get(0).get("DLV_MTD_TP_CD").toString();

										if("00".equals(prsClsfCd)) {
											cnlPrd.setDlrId("100001");
										} else if("2".equals(dlvMtdTpCd) || "3".equals(dlvMtdTpCd)) {
											cnlPrd.setDlrId("100001");
										} else {
											cnlPrd.setDlrId(ordPrd.getDlrId());
										}
									} else {
										cnlPrd.setDlrId(ordPrd.getDlrId());
									}

								} else {
									cnlPrd.setDlrId(ordPrd.getDlrId());
								}

								cnlPrd.setDlvPnpTpCd(ordPrd.getDlvPnpTpCd());
								// ORD_ORD_DLVF_D[주문배송비상세] 반품배송비 insert
								// KSHOPSR-3248 출고전 취소 접수시 반붐배송비 데이터 미입력 처리
								//mypageOrderMapper.insertOrderDlvfDetail(cnlPrd);
							}
						}

						// ORD_ORD_BSC_D[주문기본상세] 원주문 주문기본상세 update
						mypageOrderMapper.updateOrderBaseDetail(cnlPrd);

						// FUL_INVC_M[운송장마스터] 출고전취소여부 update
						mypageOrderMapper.updateFulInvcMaster(cnlPrd);
						
						dlvBgnCnlClaimPrdList.add(cnlPrd);
						orderDlvBgnCancelPrdList.add(ordPrd);
					} else {

						//업체지시시 운송장 상태 변경 프로시저 호출
						if ("25".equals(ordPrd.getOrdStsCd())) {
							SpFulInvcStsCnlVO vo = new SpFulInvcStsCnlVO();
							vo.setOrdId(cnlPrd.getOrdId());
							vo.setOrdSeq(cnlPrd.getOrdSeq());
							vo.setOrdCnlQty(cnlPrd.getCnlQty());
							vo.setUserId(svo.getInstprId());

							mypageOrderMapper.callSpFulInvcStsCnl(vo);

							if (!"00000".equals(vo.getOutResultCode())) {
								throw new RestException(HttpStatus.BAD_REQUEST, "운송장 상태 변경 프로시저 오류");
							}
						}

						// 주문취소
						cnlPrd.setOrdClsfCd("10");

						// 전체취소
						if (cnlPrd.getCnlQty() == ordPrd.getRmQty()) {
							// 주문상태코드 "90"
							cnlPrd.setOrdStsCd("90");

							// 쿠폰
							List<MypageOrderCouponRVO> couponList = mypageOrderMapper.selectOrderProductCouponList(cnlPrd);

							if (couponList != null && couponList.size() > 0) {
								for (MypageOrderCouponRVO coupon : couponList) {
									coupon.setInstprId(svo.getInstprId());
									// 쿠폰 취소
									mypageOrderMapper.updateOrderCouponCancel(coupon);
									// 쿠폰 신규 생성
									mypageOrderMapper.insertOrderCouponCancel(coupon);
								}
							}
						}

						// E쿠폰 상품의 취소의 경우 출고전취소(62)로 상태값 업데이트
						if(CodeConstants.YN_Y.equals(ordPrd.getEcpnPrdYn())){
							ordPrd.setMdfprId(svo.getInstprId());
							ordPrd.setEcpnDstStsCd("62");
							mypageClaimMapper.updateEcpnCancelBeforeDispatch(ordPrd);
						}

						// 할인정보리스트
						cnlQty = BigDecimal.valueOf(cnlPrd.getCnlQty());
						rmQty = BigDecimal.valueOf(ordPrd.getRmQty());
						totalRmAmt = ordPrd.getTotalRmAmt();
						cnlDsnAmt = BigDecimal.ZERO;

						// 적립금 부여취소 처리
						List<MypageOrderPnRVO> pnList = mypageOrderMapper.selectOrderPnList(cnlPrd);

						if (pnList != null && pnList.size() > 0) {
							for (MypageOrderPnRVO pn : pnList) {
								// 100 : 부여, 110 : 부여취소
								if ("100".equals(pn.getPnHngClsfCd())) {
									BigDecimal pnAmt = BigDecimal.ZERO;

									// 1.ORD_CST_PN_ALWN_X 부여취소 insert
									pn.setNewPnAlwnSttSeq(mypageOrderMapper.getPnAlwnSttSeq());
									pn.setPnClsfCd(null);
									pn.setPnAlwnTpCd(null);
									pn.setPnExhsTpCd("9");
									pn.setPnHngClsfCd("110");
									pn.setPnIadTpCd("200");
									pn.setCnlPnAlwnRmAmt(BigDecimal.ZERO);
									pn.setInstprId(svo.getInstprId());
									pn.setEtc1Cnn(etcCnn);
									pn.setEtc2Cnn(etcCnn);

									if (rmQty.compareTo(cnlQty) != 0) {
										pnAmt = pn.getPnAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), BigDecimal.ROUND_UP).multiply(cnlQty);
										pn.setCnlPnAmt(pnAmt);
									}else {
										pn.setCnlPnAmt(pn.getPnAmt());
									}

									mypageOrderMapper.insertOrderPnCancel(pn);

									// 2.ORD_CST_PN_ALWN_X 원부여취소 update
									if (rmQty.compareTo(cnlQty) != 0) {
										pn.setPnExhsTpCd("0");
									}
									mypageOrderMapper.updateOrderPnCancel(pn);

            						// 3.ORD_CST_PN_M 업데이트
									mypageOrderMapper.updateOrdeCstPnMaster(pn);

									// 4.ORD_ORD_BSC_D 전체취소 - 적립금대상구분코드 90:비대상 update
									if (cnlPrd.getCnlQty() == ordPrd.getRmQty()) {
										mypageOrderMapper.updateOrdBscPnCancel(pn);
									}
								}
							}
						}

						ordAmt = ordPrd.getOrdAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), BigDecimal.ROUND_UP).multiply(cnlQty);

						for (MypageOrderDsnRVO dsn : dsnList) {
							if (cnlPrd.getOrdSeq().equals(dsn.getOrdSeq()) && ("30".equals(dsn.getOfrClsClsfCd())
									|| "40".equals(dsn.getOfrClsClsfCd()) || "50".equals(dsn.getOfrClsClsfCd())
									|| "70".equals(dsn.getOfrClsClsfCd()) || "80".equals(dsn.getOfrClsClsfCd()))) {
								if ("50".equals(dsn.getOfrClsClsfCd())) {
									if (rmQty.compareTo(cnlQty) == 0) {
										cnlDsnAmt = cnlDsnAmt.add(dsn.getDsnAmt());
									}
								}else {
									cnlDsnAmt = cnlDsnAmt.add(dsn.getDsnAmt().multiply(cnlQty));
								}
							}
						}

						cnlAmt = ordAmt.subtract(cnlDsnAmt);

						cnlPrd.setCnlAmt(cnlAmt);
						cnlPrd.setCnlDsnAmt(cnlDsnAmt);
						cnlPrd.setCstId(svo.getCstId());
						cnlPrd.setInstprId(svo.getInstprId());

						totalCnlAmt = totalCnlAmt.add(cnlAmt);
						totalCnlDsnAmt = totalCnlDsnAmt.add(cnlDsnAmt);

						// 배송비조회하기 위해 set
						ordPrd.setRmQty(ordPrd.getRmQty() - cnlPrd.getCnlQty());
						ordPrd.setTotalRmAmt(totalRmAmt.subtract(cnlAmt));

						cnlPrd.setOrdCnlSeq(mypageOrderMapper.selectOrdCnlSeq(cnlPrd));

						// ORD_ORD_CNL_H[주문취소이력] insert
						mypageOrderMapper.insertOrderCancelHistory(cnlPrd);

						// 고객별 주문실적 집계 프로시져 호출
//						try {
//							SpOrdCstOrdPrstSVO vo = new SpOrdCstOrdPrstSVO();
//							vo.setCstId(svo.getCstId());
//							vo.setOrdId(svo.getOrdId());
//							vo.setOrdSeq(cnlPrd.getOrdSeq());
//							vo.setOrdCnlSeq(cnlPrd.getOrdCnlSeq());
//							vo.setOrdTyp("2");
//							vo.setSlsTpCd(slsTpCd);
//							vo.setUserId(svo.getInstprId());
//
//							mypageOrderMapper.callSpOrdCstOrdPrstS(vo);
//
//							if (vo.getRCode() != 0) {
//								LOG.info("주문취소-고객별 주문실적 집계 프로시져 오류 : {}", vo.toString());
//							}
//						}catch(Exception e) {
//					    	LOG.error("주문취소-고객별 주문실적 집계 프로시져 오류 : {}", e.getMessage());
//					    }

						// ORD_ORD_BSC_D[주문기본상세] update
						mypageOrderMapper.updateOrderBaseDetail(cnlPrd);

						// 사은품포함여부
						if ("Y".equals(ordPrd.getGfInclYn())) {
							List<MypageOrderProductRVO> gfList = ordPrd.getGfList();
							MypageOrderClaimProductSVO gfCnlSvo = null;
							for (MypageOrderProductRVO gf : gfList) {
								// 사은품 출고전취소 주문기본상세 신규 생성
								gfCnlSvo = new MypageOrderClaimProductSVO();
								gfCnlSvo.setOrdId(gf.getOrdId());
								gfCnlSvo.setOrdSeq(gf.getOrdSeq());
								gfCnlSvo.setOrdClsfCd(cnlPrd.getOrdClsfCd());
								gfCnlSvo.setCnlQty(cnlPrd.getCnlQty());
								gfCnlSvo.setCnlAmt(BigDecimal.ZERO);
								gfCnlSvo.setCnlDsnAmt(BigDecimal.ZERO);
								gfCnlSvo.setCsClsCdVal(cnlPrd.getCsClsCdVal());
								gfCnlSvo.setAcpWayTpCd(acpWayTpCd);
								gfCnlSvo.setInstprId(svo.getInstprId());

								gfCnlSvo.setOrdCnlSeq(mypageOrderMapper.selectOrdCnlSeq(gfCnlSvo));

								//업체지시시 운송장 상태 변경 프로시저 호출
								if ("25".equals(ordPrd.getOrdStsCd())) {
									SpFulInvcStsCnlVO vo = new SpFulInvcStsCnlVO();
									vo.setOrdId(gf.getOrdId());
									vo.setOrdSeq(gf.getOrdSeq());
									vo.setOrdCnlQty(cnlPrd.getCnlQty());
									vo.setUserId(svo.getInstprId());

									mypageOrderMapper.callSpFulInvcStsCnl(vo);

									if (!"00000".equals(vo.getOutResultCode())) {
										throw new RestException(HttpStatus.BAD_REQUEST, "사은품 운송장 상태 변경 프로시저 오류");
									}
								}

								// ORD_ORD_CNL_H[주문취소이력] 사은품취소 insert
								mypageOrderMapper.insertOrderCancelHistory(gfCnlSvo);

								// 고객별 주문실적 집계 프로시져 호출
//								try {
//									SpOrdCstOrdPrstSVO vo = new SpOrdCstOrdPrstSVO();
//									vo.setCstId(svo.getCstId());
//									vo.setOrdId(svo.getOrdId());
//									vo.setOrdSeq(gfCnlSvo.getOrdSeq());
//									vo.setOrdCnlSeq(gfCnlSvo.getOrdCnlSeq());
//									vo.setOrdTyp("2");
//									vo.setSlsTpCd(slsTpCd);
//									vo.setUserId(svo.getInstprId());
//
//									mypageOrderMapper.callSpOrdCstOrdPrstS(vo);
//
//									if (vo.getRCode() != 0) {
//										LOG.info("주문취소(사은품)-고객별 주문실적 집계 프로시져 오류 : {}", vo.toString());
//									}
//								}catch(Exception e) {
//							    	LOG.error("주문취소(사은품)-고객별 주문실적 집계 프로시져 오류 : {}", e.getMessage());
//							    }

								// ORD_ORD_PRD_D[주문상품상세] 취소수량 update
								mypageOrderMapper.updateOrderProductDetail(gfCnlSvo);

								gfCnlSvo.setInvcId(gf.getInvcId());
								gfCnlSvo.setOrdStockHngTpCd("130");

								// ORD_ORD_STOCK_D[주문재고상세] 취소수량 insert
								mypageOrderMapper.insertOrderStockDetail(gfCnlSvo);
							}

							// ORD_ORD_BSC_D[주문기본상세] 사은품취소 update
							mypageOrderMapper.updateGiftCancel(cnlPrd);
						}

						// ORD_ORD_PRD_D[주문상품상세] 취소수량 update
						mypageOrderMapper.updateOrderProductDetail(cnlPrd);

						cnlPrd.setInvcId(ordPrd.getInvcId());
						cnlPrd.setOrdStockHngTpCd("130");

						// ORD_ORD_STOCK_D[주문재고상세] 취소수량 insert
						mypageOrderMapper.insertOrderStockDetail(cnlPrd);
						
						cnlClaimPrdList.add(cnlPrd);
						orderClaimCancelPrdList.add(ordPrd);
					}

					if (dlvBgnCnlFlag) {
						ordPrd.setOrdStsCdNm("주문취소중");
					}else {
						ordPrd.setOrdStsCdNm("주문취소");
					}

					// 과세구분코드
					cnlPrd.setTxtnClsfCd(ordPrd.getTxtnClsfCd());
					cnlPrd.setDlrId(ordPrd.getDlrId());
					orderCancelPrdList.add(ordPrd);
					naverPayCancelPrdList.add(cnlPrd);



				} else {
				    //KSHOPSR-1750 주문정보와 취소 주문정보가 같지 않는 정보를 담아 부분취소가 되지 않는 정보를 셋팅
				    OrderCashRcpSVO orderCashRcp = new OrderCashRcpSVO();

				    orderCashRcp.setOrdId(ordPrd.getOrdId());
				    orderCashRcp.setOrdSeq(ordPrd.getOrdSeq());
				    orderCashRcp.setCstId(svo.getCstId());

				    orderCashRcpList.add(orderCashRcp);

				}
			}
		}

		payList = ordDetail.getPayList();

		// 피싱 처리
		if (StringUtils.isNotEmpty(svo.getAcnNo()) && StringUtils.isNotEmpty(svo.getBnId())) {
			// KSHOPSR-9840 고액 환불 금액 조건 BO 연동
			List<CommCodeVO> commCodeVOList = orderMapper.selectConfigCode("CASH_REFUND_LIMIT_AMT");
			BigDecimal cashRefundLimitAmt = BigDecimal.ZERO;
			if(commCodeVOList != null && commCodeVOList.size() > 0) {
				cashRefundLimitAmt = new BigDecimal(commCodeVOList.get(0).getCode());
			}
			if (cashRefundLimitAmt.compareTo(BigDecimal.ZERO) > 0 && totalCnlAmt.compareTo(cashRefundLimitAmt) >= 0) {
				throw new OrderErrorCodeException("AC002","고액환불의 경우 금융사고 방지를 위해, 고객센터를 통한 환불 신청만 가능합니다.\n고객센터(1899-2211)로 연락주세요");
			}
		}


		// KSHOPSR-2205 선물하기 인경우 선물하기 매핑 테이블에 주문상태값 UPDATE
		if (CommonConstants.ORDER_TYPE_PRESENT.equals(ordDetail.getOrderType())) {
			PresentOrderMappingSVO presentOrd = new PresentOrderMappingSVO();
	    	presentOrd.setOrdId(svo.getOrdId());
	    	presentOrd.setGfStsCd(svo.getGfStsCd());
	    	presentOrd.setMdfprId(svo.getInstprId());

			presentOrderMapper.updatePresentOrderInfo(presentOrd);
		}


		MypageOrderRefundSVO rfnSVO = null;	//환불정보 등록 svo. 출고전 취소일때 뿐만 아니라 아닐경우에도 현금성 취소는 환불정보를 등록한다.

		//출고전취소일때 배송비/결제 처리 안함
		if (cnlClaimPrdList.size() > 0) {
			// 배송비 조회 목록
			List<DeliveryFeeSVO> deliveryFeeSVOS = new ArrayList<>();
			List<DeliveryFeeSVO> deliveryFeeTempSVOS = new ArrayList<>();

			//전체 주문을 구분하기 위한 전체 주문, 취소수량
			int totCnlQty = 0;
			int totOrdQty = 0;

			for (MypageOrderProductRVO ordPrd : ordPrdList) {
				totOrdQty = totOrdQty + ordPrd.getOrdQty();
				
				for(MypageOrderClaimProductSVO cnlPrd : cnlClaimPrdList) {
					// KSHOPSR-13009 해당 if문이 ordPrd.getRmQty까지 감싸져 있었음 
					// ordPrd.getRmQty까지 if문이 감싸진경우 개별배송비 상품 부분취소시 오류 발생 (상품 2개 주문후 1개 취소했는데 전체 상품 배송비가 취소됨, 개별배송비이므로 1개의 상품 배송비만 취소되어야함)
					if (cnlPrd.getOrdSeq().equals(ordPrd.getOrdSeq()) && cnlPrd.getOrdId().equals(ordPrd.getOrdId())) {
						totCnlQty = totCnlQty + ordPrd.getCnlQty();	
					}
					
					if (ordPrd.getRmQty() > 0) {
						// 배송비조회 취소상품목록
						DeliveryFeeProductSVO deliveryFeeProductSVO = new DeliveryFeeProductSVO();
						deliveryFeeProductSVO.setPrdId(ordPrd.getPrdId());
						deliveryFeeProductSVO.setUntSeq(ordPrd.getUntSeq());
						deliveryFeeProductSVO.setOrdQty(ordPrd.getRmQty());
						deliveryFeeProductSVO.setOrdAmt(ordPrd.getTotalRmAmt());
	
						// 배송비조회 배송지정보
						boolean flag = true;
						for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
							if (deliveryFeeSVO.getCstDlvAddrId().equals(ordPrd.getCstDlvAddrId())) {
								List<DeliveryFeeProductSVO> temp = deliveryFeeSVO.getProductSVOList();
								
								boolean isDuplicate = temp.stream().anyMatch(p -> StringUtils.equals(p.getPrdId(), ordPrd.getPrdId())&& StringUtils.equals(p.getUntSeq(), ordPrd.getUntSeq()));
								
								if (!isDuplicate) {
						            temp.add(deliveryFeeProductSVO);
						            deliveryFeeSVO.setProductSVOList(temp);
						        } 
								
								flag = false;
								break;
							}
						}
						
						if (flag) {
							DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO(); // 배송 주소 세팅
							deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(ordPrd.getCstDlvAddrId()));
							List<DeliveryFeeProductSVO> temp = new ArrayList<>();
							temp.add(deliveryFeeProductSVO);
							deliveryFeeSVO.setProductSVOList(temp);
							deliveryFeeSVOS.add(deliveryFeeSVO);
						}
					}
				}
			}

			// 배송비 조회
			BigDecimal afTotalDlvf = BigDecimal.ZERO; // 변경된 전체 배송비
			BigDecimal totalDlvfAmt = BigDecimal.ZERO; // 전체 배송비
			
			// KSHOPSR-17108 selectOrderDeliveryFeeList 쿼리 수정
			/** 
			기존 쿼리가 minus였는데 장바구니 상품 부분취소시 원배송비가 6000원만 조회되어 쿼리 수정 
			20250617036188979 00001 20240588025700109 10 433942 20 15000 (주문배송비)
			20250617036188979 00002 20240588025700109 10 436651 20 12000 (주문배송비)
			20250617036188979 00003 20240588025700109 20 433942 20 15000 (취소배송비)
			20250617036188979 00004 20240588025700109 20 436651 20 12000 (취소배송비)
			20250617036188979 00005 20240588025700109 10 433942 20 15000 (주문배송비)
			20250617036188979 00006 20240588025700109 10 436651 20 6000 (주문배송비)
			**/
			List<OrderDeliveryFeeSVO> orgDeliveryFeeSVOS = mypageOrderMapper.selectOrderDeliveryFeeList(svo);
			List<OrderDeliveryFeeSVO> afDeliveryFeeSVOS = new ArrayList<>();
			
			if (deliveryFeeSVOS.size() == 0) {
				/**
				 * KSHOPSR-2518 배송타입이 C 개별배송인 두개의 상품을 한 배송지에 주문후 전체 취일경우
				 * selectOrderDeliveryFeeList에서 minus쿼리로 하나의 배송비만 가져옴.
				 * 전체 취소일때는 전체배송비만 다시 가져오게 셋팅 함.
				 */
				// KSHOPSR-13009 배송비 취소 데이터 중복 등록 오류 수정 
				// 주문시 업체가 동일한경우 합쳐진 상태로 데이터 입력되도록 수정이 되었기 때문에 해당 작업 불필요  
				/*if (totCnlQty == totOrdQty) {
					orgDeliveryFeeSVOS = mypageOrderMapper.selectTotalOrderDeliveryFeeList(svo);
				}*/
				
				if (ordDetail.getTotalDlvfAmt().compareTo(BigDecimal.ZERO) != 0) {
					afTotalDlvf = ordDetail.getTotalDlvfAmt();

					// 전체 취소일 경우 배송비 취소
					totalCnlAmt = totalCnlAmt.add(afTotalDlvf);
					totalDlvfAmt = afTotalDlvf;
					
					
					// 출고 전 취소 접수건은 제외처리 
					List<Map<String, Object>> cancelPrdList = new ArrayList<Map<String, Object>>();
					Map<String, Object> paramMap = new HashMap<String, Object>();
					paramMap.put("ordId", svo.getOrdId());
					cancelPrdList = mypageOrderMapper.selectCancelPrdInfo(paramMap);    // 주문번호로 출고 전 취소 접수된 상품 정보 조회
					
					// 출고 전 취소 접수된 상품이 있을 경우 취소 배송비 입력 대상 정보와 주문번호, 협력사코드 비교하여 동일한 경우 취소 배송비 입력 제외 처리
					List<OrderDeliveryFeeSVO> cnPrdList = new ArrayList<>();
					if(null != cancelPrdList && 0 < cancelPrdList.size()) {
						for(int i = 0; i < cancelPrdList.size(); i++) {
							if (StringUtil.isNotEmpty(cancelPrdList.get(i).get("ORD_ID")) && StringUtil.isNotEmpty(cancelPrdList.get(i).get("DLR_ID"))) {
								OrderDeliveryFeeSVO cnPrd = new OrderDeliveryFeeSVO();
								cnPrd.setOrdId(cancelPrdList.get(i).get("ORD_ID").toString());
								cnPrd.setDlrId(cancelPrdList.get(i).get("DLR_ID").toString());
								cnPrdList.add(cnPrd);
							}
						}
						
						List<OrderDeliveryFeeSVO> nonMatchList = orgDeliveryFeeSVOS.stream().filter(o -> cnPrdList.stream().noneMatch(n-> {
							return o.getOrdId().equals(n.getOrdId()) && o.getDlrId().equals(n.getDlrId());
						})).collect(Collectors.toList());
						
						if (nonMatchList != null && nonMatchList.size() > 0) {
							for(OrderDeliveryFeeSVO nonMatchRVO : nonMatchList) {
								nonMatchRVO.setInstprId(svo.getInstprId());
								mypageOrderMapper.insertOrderDeliveryFeeCancel(nonMatchRVO);
							}
						}
					} else {
						for (OrderDeliveryFeeSVO orgDeliveryFeeSVO : orgDeliveryFeeSVOS) {
							orgDeliveryFeeSVO.setInstprId(svo.getInstprId());
							mypageOrderMapper.insertOrderDeliveryFeeCancel(orgDeliveryFeeSVO);
						}
					}
					
				}
			} else {
				OrderDeliveryFeeSVO deliveryFee = new OrderDeliveryFeeSVO();

				for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
					deliveryFeeSVO.setOrgOrdDtm(fm.format(ordDetail.getOrdDtm()));	//원주문일시의 배송비데이터로 조회
					deliveryFeeSVO.setOrdId(ordDetail.getOrdId());  //원주문번호로 배송비일련번호 조회
					List<DeliveryFeeRVO> deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO); // 배송비 조회
					
					for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {

						if ((deliveryFeeRVO.getRowspan() < 2 || deliveryFeeRVO.getRowspan() == deliveryFeeRVO.getRowRn()) && deliveryFeeRVO.getSubSumDlvf().compareTo(BigDecimal.ZERO) > 0) {
							afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());

							deliveryFee = new OrderDeliveryFeeSVO();
							deliveryFee.setOrdId(svo.getOrdId());
							deliveryFee.setCstDlvAddrId(deliveryFeeSVO.getCstDlvAddrId());
							deliveryFee.setDlrId(deliveryFeeRVO.getDlrId());
							deliveryFee.setDlvPnpTpCd(deliveryFeeRVO.getDlvPnpTpCd());
							deliveryFee.setDlvfAmt(deliveryFeeRVO.getSubSumDlvf().toString());
							deliveryFee.setInstprId(svo.getInstprId());
							deliveryFee.setMdfprId(svo.getInstprId());
							afDeliveryFeeSVOS.add(deliveryFee);
						}
					}
				}

				if (ordDetail.getTotalDlvfAmt().compareTo(afTotalDlvf) != 0) {
					/**
					 * KSHOPSR-2518 배송타입이 C 개별배송인 두개의 상품을 한 배송지에 주문후 부분 취소일경우
					 * selectOrderDeliveryFeeList에서 minus쿼리로 하나의 배송비만 가져옴.
					 * 첫 부분취소일경우 무조건 전체배송비를 가져온다는 전제하에 다시 조회.
					 *
					 * LOG.info("==============> totOrdQty : {}, totRmQty : {}",totOrdQty , totRmQty);
					 * if (totOrdQty == totRmQty) {
					 * 	orgDeliveryFeeSVOS = mypageOrderMapper.selectTotalOrderDeliveryFeeList(svo);
					 * }
					 *
					 * c타입이 섞인 같은 복수의 상품을 같은 배송지로 주문 후 부분취소시
					 * 배송지가 같아 취소 배송비 for (OrderDeliveryFeeSVO orgDlvfSVO : orgDeliveryFeeSVOS) { 아래에서 무조건 false
					 * 추후 컬럼 추가 및 재설계 필
					 */

					List<OrderDeliveryFeeSVO> newDlvfList = new ArrayList<>();
				    List<OrderDeliveryFeeSVO> cnlDlvfList = new ArrayList<>();
				    List<String> containsDlrIdList = new ArrayList<String>();  //중복을 합치기 위한 string list

					boolean isCheck = true;
					//신규부여 배송비
					for (OrderDeliveryFeeSVO afDlvfSVO : afDeliveryFeeSVOS) {
						
						isCheck = true;

						for (OrderDeliveryFeeSVO orgDlvfSVO : orgDeliveryFeeSVOS) {
							if (orgDlvfSVO.getCstDlvAddrId().equals(afDlvfSVO.getCstDlvAddrId())
								&& orgDlvfSVO.getDlrId().equals(afDlvfSVO.getDlrId())
								&& orgDlvfSVO.getDlvfAmt().compareTo(afDlvfSVO.getDlvfAmt()) == 0) {
								isCheck = false;
							}
						}
						
						if (isCheck) {
							if (!containsDlrIdList.contains(afDlvfSVO.getDlrId())) {
								containsDlrIdList.add(afDlvfSVO.getDlrId());
								
								// 기존 afDlvfSVO.dlvfAmt값이 변경되어 복사생성 
								OrderDeliveryFeeSVO copiedSVO = new OrderDeliveryFeeSVO();
								BeanUtils.copyProperties(afDlvfSVO, copiedSVO); 
								
								newDlvfList.add(copiedSVO);
							} else {
								for (OrderDeliveryFeeSVO newDlvFeeSVO : newDlvfList) {
									if (afDlvfSVO.getDlrId().equals(newDlvFeeSVO.getDlrId())) {
										int sameDlvfAmt = Integer.parseInt(newDlvFeeSVO.getDlvfAmt()) + Integer.parseInt(afDlvfSVO.getDlvfAmt());
										newDlvFeeSVO.setDlvfAmt(String.valueOf(sameDlvfAmt));
									}
								}
							}
						}
					}

					//취소 배송비
					for (OrderDeliveryFeeSVO orgDlvfSVO : orgDeliveryFeeSVOS) {
						
						isCheck = true;

						for (OrderDeliveryFeeSVO afDlvfSVO : afDeliveryFeeSVOS) {
							if (orgDlvfSVO.getCstDlvAddrId().equals(afDlvfSVO.getCstDlvAddrId())
								&& orgDlvfSVO.getDlrId().equals(afDlvfSVO.getDlrId())
								&& orgDlvfSVO.getDlvfAmt().compareTo(afDlvfSVO.getDlvfAmt()) == 0) {
								isCheck = false;
							}
						}
						
						if (isCheck) {
							cnlDlvfList.add(orgDlvfSVO);
						}
					}

					List<OrderDeliveryFeeSVO> newCnlDlvfList = new ArrayList<OrderDeliveryFeeSVO>();    // 출고 전 취소 접수된 건을 제외한 주문 상품의 취소 배송비 목록 추가 2021-06-23 by Andrew Kim
					BigDecimal newCnlDlvfAmt = new BigDecimal(0);

					for (OrderDeliveryFeeSVO cnlDlvfSVO : cnlDlvfList) {
						
						cnlDlvfSVO.setInstprId(svo.getInstprId());
						// 출고 전 취소 접수 시 취소 배송비 입력되는 오류 수정 2021-06-23 by Andrew Kim
						List<Map<String, Object>> cancelPrdList = new ArrayList<Map<String, Object>>();
						Map<String, Object> paramMap = new HashMap<String, Object>();
						paramMap.put("ordId", cnlDlvfSVO.getOrdId());

						cancelPrdList = mypageOrderMapper.selectCancelPrdInfo(paramMap);    // 주문번호로 출고 전 취소 접수된 상품 정보 조회

						// 출고 전 취소 접수된 상품이 있을 경우 취소 배송비 입력 대상 정보와 주문번호, 협력사코드 비교하여 동일한 경우 취소 배송비 입력 제외 처리
						if(null != cancelPrdList && 0 < cancelPrdList.size()) {
							for(int i = 0; i < cancelPrdList.size(); i++) {
								Map<String, Object> compareMap = new HashMap<String, Object>();
								compareMap = (Map<String, Object>) cancelPrdList.get(i);
								// 출고 전 취소 접수
								if(compareMap.get("ORD_ID").equals(cnlDlvfSVO.getOrdId()) && !compareMap.get("DLR_ID").equals(cnlDlvfSVO.getDlrId())) {
									// mypageOrderMapper.insertOrderDeliveryFeeCancel(cnlDlvfSVO);
									// 출고 전 취소 접수된 상품의 배송비가 아닌 경우 취소 배송비로 입력하기 위해 입력 대상 배송비 목록에 추가 2021-08-23 by Andrew Kim
									newCnlDlvfList.add(cnlDlvfSVO);
								} else {
									// KSHOPSR-4588 출고 전 취소 접수된 상품의 배송비인 경우 결제 취소 금액에서 빼주기 위해 제외 대상 금액으로 세팅 2021-08-23 by Andrew Kim
									BigDecimal tmpDlvfAmt = new BigDecimal(cnlDlvfSVO.getDlvfAmt().toString());
									newCnlDlvfAmt.add(tmpDlvfAmt);
								}
							}
						} else {
							newCnlDlvfList.add(cnlDlvfSVO);    // 출고 전 취소 접수 대상이 없을 경우에는 기존 확인된 취소 배송비 입력 처리 추가 2021-07-13 by Andrew Kim
						}
					}

					// 출고 전 취소 접수 대상건에 대한 배송비 제외 처리 이후 남은 건에 대한 취소 배송비 입력 진행 2021-06-23 by Andrew Kim
					if(null != newCnlDlvfList && 0 < newCnlDlvfList.size()) {
						for (OrderDeliveryFeeSVO newCnlDlvfSVO : newCnlDlvfList) {
							// ORD_ORD_DLVF_D[주문배송비상세] 배송비 취소 insert
							mypageOrderMapper.insertOrderDeliveryFeeCancel(newCnlDlvfSVO);
						}
					}

					for (OrderDeliveryFeeSVO newDlvfSVO : newDlvfList) {
						// ORD_ORD_DLVF_D[주문배송비상세] 배송비  insert
						orderPayMapper.insertOrderDeliveryFee(newDlvfSVO);
					}

					// KSHOPSR-4588 출고 전 취소 접수된 상품이 있고 배송비가 있을 경우 전체 취소 금액에서 출고 전 취소 접수된 상품의 배송비 제외 및 전체 배송비에서 출고 전 취소 상품의 배송비 제외 필요 2021-08-23 by Andrew Kim
					//totalCnlAmt = totalCnlAmt.subtract(afTotalDlvf.subtract(ordDetail.getTotalDlvfAmt()));
					//totalDlvfAmt = ordDetail.getTotalDlvfAmt().subtract(afTotalDlvf);
					totalCnlAmt = totalCnlAmt.subtract(afTotalDlvf.subtract(ordDetail.getTotalDlvfAmt())).subtract(newCnlDlvfAmt);
					totalDlvfAmt = ordDetail.getTotalDlvfAmt().subtract(afTotalDlvf).subtract(newCnlDlvfAmt);
				}
			}

			// 결제상세 정렬 (정렬순서 : 실결제수단 -> 알파포인트 -> 적립금)
			Collections.sort(payList, new Comparator<MypageOrderPayRVO>() {
				@Override
				public int compare(MypageOrderPayRVO o1, MypageOrderPayRVO o2) {
					if ("05".equals(o1.getPayMnsCtlId())) {
						return 1;
					}else if ("05".equals(o2.getPayMnsCtlId())) {
						return -1;
					}else if ("18".equals(o1.getPayMnsCtlId())) {
						return 1;
					}else if ("18".equals(o2.getPayMnsCtlId())) {
						return -1;
					}else {
						if (Integer.parseInt(o1.getPayMnsCtlId()) > Integer.parseInt(o2.getPayMnsCtlId())) {
							return 1;
						} else if (Integer.parseInt(o1.getPayMnsCtlId()) < Integer.parseInt(o2.getPayMnsCtlId())) {
							return -1;
						} else {
							return 0;
						}
					}
				}
			});



			// 현금영수증 취소 여부
			boolean isCashReceipts = false;
			// 결제취소
			for (MypageOrderPayRVO pay : payList) {

				if (totalCnlAmt.compareTo(BigDecimal.ZERO) == 0) {
					break;
				}

				if ("N".equals(pay.getCnlYn()) && pay.getRfnPssAmt().compareTo(BigDecimal.ZERO) > 0) {

					if ("02".equals(pay.getPayMnsCtlId())) {

						if ("10".equals(pay.getPayStsCd())) {

							if (pay.getClaimAmt().compareTo(totalCnlAmt) <= 0) {
								pay.setBlanceAmt(pay.getClaimAmt());
								pay.setRfnPssAmt(pay.getClaimAmt());
								totalCnlAmt = totalCnlAmt.subtract(pay.getClaimAmt());
							}else {
								throw new RestException(HttpStatus.BAD_REQUEST, "부분취소 불가 오류");
							}
						}else {
							if (StringUtils.isEmpty(svo.getAcnNo()) || StringUtils.isEmpty(svo.getBnId())) {
								throw new RestException(HttpStatus.BAD_REQUEST, "환불계좌정보 누락 오류");
							}

							if (pay.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
								pay.setBlanceAmt(pay.getRfnPssAmt());
								totalCnlAmt = totalCnlAmt.subtract(pay.getRfnPssAmt());
							} else if (pay.getRfnPssAmt().compareTo(totalCnlAmt) > 0) {
								pay.setBlanceAmt(totalCnlAmt);
								totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
							}
						}
					}else {

						// K뱅크 페이 결제 취소 불가인 경우 alert 처리 추가 2022-01-21 by Andrew Kim
						LOG.info("kbank info === " + pay.getPayMnsCtlId());
						if("33".equals(pay.getPayMnsCtlId())) {
							String today = DateUtil.getToday();

							// 현재 일자가 2022년 1월 29일 이후 일자이거나 2022년 2월 2일 이전 일자인 경우 alert 처리를 위해 exception throw 생성
							LOG.info("kbank date === " + today);
							if(null != today && (today.equals("2022-01-30") || today.equals("2022-01-31") || today.equals("2022-02-01"))) {
								throw new RestException(HttpStatus.BAD_REQUEST, "1월 30일부터 2월 1일까지는 K뱅크페이 결제 취소가 불가능합니다. 고객센터(1899-2211)로 문의해주세요.");
								//throw new OrderErrorCodeException("KPAYERR", "1월 30일부터 2월 1일까지는 K뱅크페이 결제 취소가 불가능합니다. 고객센터(1899-2211)로 문의해주세요.");
							} else {
								if (pay.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
									pay.setBlanceAmt(pay.getRfnPssAmt());
									totalCnlAmt = totalCnlAmt.subtract(pay.getRfnPssAmt());
								} else if (pay.getRfnPssAmt().compareTo(totalCnlAmt) > 0 && "Y".equals(pay.getParCnlPssYn())) {
									pay.setBlanceAmt(totalCnlAmt);
									totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
								}
							}

						} else {

							if (pay.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
								pay.setBlanceAmt(pay.getRfnPssAmt());
								totalCnlAmt = totalCnlAmt.subtract(pay.getRfnPssAmt());
							} else if (pay.getRfnPssAmt().compareTo(totalCnlAmt) > 0 && "Y".equals(pay.getParCnlPssYn())) {
								pay.setBlanceAmt(totalCnlAmt);
								totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
							}
						}
					}
				}

				if (pay.getBlanceAmt() != null && pay.getBlanceAmt().compareTo(BigDecimal.ZERO) > 0) {

					pay.setCncrId(svo.getCstId());
					pay.setInstprId(svo.getInstprId());
					pay.setMdfprId(svo.getInstprId());
					pay.setHngSysTpCd(hngSysTpCs);

					pay.setTotalDlvfAmt(totalDlvfAmt);
					pay.setNaverPayCancelPrdList(naverPayCancelPrdList);
					
					// 페이북 여부 
					pay.setPayboocYn(svo.getPayboocYn());
					cnlPayList.add(pay);
				}
			}


			//현금영수증 결제수단 확인
			for (MypageOrderPayRVO payInfo : payList) {
				if (PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payInfo.getPayMnsCtlId())
						|| PgConstants.PAY_MNS_CTL_ID_BANK.equals(payInfo.getPayMnsCtlId())
				        || PgConstants.PAY_MNS_CTL_ID_KPAY.equals(payInfo.getPayMnsCtlId())
				        || PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT.equals(payInfo.getPayMnsCtlId())
				        || PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(payInfo.getPayMnsCtlId())
				        || PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK.equals(payInfo.getPayMnsCtlId())
				        || PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK.equals(payInfo.getPayMnsCtlId())
				        || PgConstants.PAY_MNS_CTL_ID_TOSS_POINT.equals(payInfo.getPayMnsCtlId())
				    ) {
					isCashReceipts = true;
				}
			}

			if (cnlPayList.size() > 0 && totalCnlAmt.compareTo(BigDecimal.ZERO) == 0) {
				MypageOrderRefundSVO mypageOrderRefundSVO = null;
				if (!"".equals(svo.getAcnNo()) && !"".equals(svo.getBnId())) {
					mypageOrderRefundSVO = new MypageOrderRefundSVO();
					mypageOrderRefundSVO.setCstId(svo.getCstId());
					mypageOrderRefundSVO.setOrgOrdId(svo.getOrdId());
					mypageOrderRefundSVO.setPayMnsCtlId("52");
					mypageOrderRefundSVO.setCsClsCdVal(cnlPrdList.get(0).getCsClsCdVal());
					mypageOrderRefundSVO.setBnId(svo.getBnId());
					mypageOrderRefundSVO.setBnNm(svo.getBnNm());
					mypageOrderRefundSVO.setRfnAcnNo(cipher.encrypt(svo.getAcnNo()));
					mypageOrderRefundSVO.setAcchNm(svo.getAcchNm());
					mypageOrderRefundSVO.setInstprId(svo.getInstprId());
					mypageOrderRefundSVO.setMdfprId(svo.getInstprId());

					mypageOrderRefundSVO.setBuyerEmail(ordDetail.getCstEmail());
					mypageOrderRefundSVO.setBuyerTel(StringUtil.isNotEmpty(svo.getCstPhone())?svo.getCstPhone():ordDetail.getCstPhoneNo());
					mypageOrderRefundSVO.setGoodsName(goodName);
					mypageOrderRefundSVO.setGoodsCnt(String.valueOf(goodCnt));
				}
				
				payCancelList = mypagePayService.setPayCancel(cnlPayList, mypageOrderRefundSVO);
			} else {
				throw new RestException(HttpStatus.BAD_REQUEST, "환불 금액이  올바르지 않습니다.");
			}

			/**
			 *  결체취소매체연동(cancelPayCdet)
			 *  해당 업체가 결제 취소 후 결제 취소된 정보를 전달하기 위한 API (E쿠폰에만 해당)
			 */
			if(cnlPayList.size() > 0){
				// 매체연동 호출 (cancelPayCdet)
				this.cancelPayCdet(cnlPayList);
			}

			/**
			 * KT멤버십 프로모션 상품일 경우 KT멤버십포인트 사용취소
			 * */
			if(ordPrdList.size() > 0){
				for (MypageOrderClaimProductSVO cnlPrd : svo.getProductList()) {
					for (MypageOrderProductRVO ordPrd : ordPrdList) {
						if (cnlPrd.getOrdId().equals(ordPrd.getOrdId()) && cnlPrd.getOrdSeq().equals(ordPrd.getOrdSeq())) {
							this.ktMembersCancelPointUsage(ordPrd);
						}
					}
				}
			}

			// E쿠폰은 현금영수증 제외처리
			for (MypageOrderProductRVO ordPrd : ordPrdList) {
				if(CodeConstants.YN_Y.equals(ordPrd.getEcpnPrdYn())){
					isCashReceipts = false;
					break;
				}
			}

			//기존 발급 받은 현금영수증 취소 처리
			if (isCashReceipts) {
				// 네이버페이건은 제외 처리
				cancelCashReceipts(svo.getOrdId(), svo.getCstId(), svo.getInstprId(), "4", "1");

				// 부분취소인경우 현금영수증 재발급 처리
				if (totCnlQty == totRmQty) {
					LOG.info("전체취소여서 재발급 불필요. 주문번호:{}", svo.getOrdId());
				}else {
					List<OrderCashRcpSVO> orderReCashRcpList = new ArrayList<OrderCashRcpSVO>();
					String procYn = "0"; // 0:미처리,1:완료,2:응답대기중,3:승인오류, 9:처리전취소
					BigDecimal restCashAmt = BigDecimal.ZERO;
					BigDecimal totalAmt = BigDecimal.ZERO;
					BigDecimal totalPrdRmAmt = BigDecimal.ZERO; // 상품 총 남은금액
					BigDecimal prdVatRate = BigDecimal.ZERO; // 상품 부가세
					BigDecimal taxFreeAmt = BigDecimal.ZERO; // 과세금액
					BigDecimal allCashReceiptsAmt = BigDecimal.ZERO;
					int cnt = 0;

					// 잔여 현금 조회
					MypageOrderInfoReceiptRVO rmResult = mypageOrderMapper.selectRmCashAmt(svo.getOrdId());
					if (rmResult != null) {
						restCashAmt = rmResult.getSumRfnPssAmt();
						if ("10".equals(rmResult.getMinPayStsCd())) {
							procYn = "0"; // 미처리
						}
					}

					// 상품별 잔여 금액 조회
					List<MypageOrderInfoReceiptRVO> prdRmAmtList = mypageOrderMapper.selectPrdRmAmtList(svo.getOrdId());
					if (prdRmAmtList != null && prdRmAmtList.size() > 0) {
						// 주문 잔여금액
						totalAmt = totalAmt.add(prdRmAmtList.get(0).getTotalRmAmtSum());
					}

					// 기존 현금영수증 등록 내용 조회 (기존 현금영수증 등록번호 조회시 필요)
					MypageOrderCashReceiptSVO mrcpSvo = new MypageOrderCashReceiptSVO();
					mrcpSvo.setOrdId(svo.getOrdId());
					mrcpSvo.setOrdSeq("001");// 취소된 첫번째 상품 조회
					mrcpSvo.setCstId(svo.getCstId());

				    MypageOrderInfoReceiptRVO mrcpRvo = mypageOrderMapper.selectOrderCashReceiptOneResult(mrcpSvo);

				    LOG.info(">>>>>>>>>>현금영수증 잔여현금조회 restCashAmt :{}, 주문총 잔여금액:{}" , restCashAmt, totalAmt);
					// 2023-06-27 서민재 Point 성 금액 계산 추가
					OrderPaySVO pointSummaryVo = mypageOrderMapper.selectPointSummary(svo.getOrdId());
					if(pointSummaryVo.getNotCashClsfPointAmt().compareTo(BigDecimal.ZERO) !=0) restCashAmt=restCashAmt.subtract(pointSummaryVo.getNotCashClsfPointAmt());
					if(pointSummaryVo.getCashRcpAmt().compareTo(BigDecimal.ZERO)!=0) restCashAmt =pointSummaryVo.getCashRcpAmt();
					// 현금영수 금액 계산 시작
					if (restCashAmt.compareTo(BigDecimal.ZERO) > 0 && totalAmt.compareTo(BigDecimal.ZERO) > 0) {
						for (MypageOrderInfoReceiptRVO prdInfo : prdRmAmtList) {
							cnt++;
							BigDecimal reqsAmt = BigDecimal.ZERO;
							OrderCashRcpSVO orderCashRcpSVO = new OrderCashRcpSVO();

							totalPrdRmAmt = prdInfo.getTotalRmAmt();
							prdVatRate = prdInfo.getVatRt();

							if (totalPrdRmAmt.compareTo(BigDecimal.ZERO) == 0) {
								continue;
							}

							if (prdVatRate.compareTo(BigDecimal.ZERO) == 0) {
								taxFreeAmt = totalPrdRmAmt;
							} else {
								taxFreeAmt = BigDecimal.ZERO;
							}
							LOG.info(">>>>>>>>>>cnt:{}, listSize:{}", cnt, prdRmAmtList.size());
							LOG.info(">>>>>>>>>>현금영수증 총 상품 남음금액  totalPrdRmAmt:{}, 잔여현금조회 :{}, 주문총 잔여금액:{}" ,totalPrdRmAmt, restCashAmt, totalAmt);
							if (cnt == prdRmAmtList.size()) {
								reqsAmt = restCashAmt.subtract(allCashReceiptsAmt);
							} else {
								reqsAmt = totalPrdRmAmt.multiply(restCashAmt).divide(totalAmt, 0, BigDecimal.ROUND_HALF_UP);
								allCashReceiptsAmt = allCashReceiptsAmt.add(reqsAmt);
							}
							LOG.info("상품별 현금영수증 reqsAmt:{}" ,reqsAmt);

							orderCashRcpSVO.setCstId(svo.getCstId());
							orderCashRcpSVO.setOrdId(prdInfo.getOrdId());
							orderCashRcpSVO.setOrdSeq(prdInfo.getOrdSeq());

							orderCashRcpSVO.setCashRcpApplNoTpCd(mrcpRvo.getCashRcpApplNoTpCd());
							orderCashRcpSVO.setCrypApplNo(mrcpRvo.getCrypApplNo());
							orderCashRcpSVO.setCashRcpIseUpurTpCd(mrcpRvo.getCashRcpIseUpurTpCd());

							orderCashRcpSVO.setCashRcpIseCnlTpCd("1"); // 1:정상분, 2:취소분
		                    orderCashRcpSVO.setCashRcpHngStsCd(procYn); // 0: 미처리, 1:처리

		                    orderCashRcpSVO.setTrstIdVal(mrcpRvo.getTrstIdVal());
		                    orderCashRcpSVO.setInstprId(mrcpRvo.getInstprId());
		                    orderCashRcpSVO.setMdfprId(mrcpRvo.getMdfprId());
		                    orderCashRcpSVO.setDealNo(mrcpRvo.getDealNo());
		                    orderCashRcpSVO.setMid(mrcpRvo.getMid());

		                    orderCashRcpSVO.setPayId(mrcpRvo.getPayId());
		                    orderCashRcpSVO.setPgCoId(mrcpRvo.getPgCoId());
		                    orderCashRcpSVO.setDlrId(mrcpRvo.getDlrId());
		                    orderCashRcpSVO.setPrsClsfCd("20");
		                    orderCashRcpSVO.setPrdNm(prdInfo.getPrdNm());

		                    if (taxFreeAmt.compareTo(reqsAmt) > 0) {
		                    	taxFreeAmt = reqsAmt;
		                    }

	                        BigDecimal vatAmt = reqsAmt.subtract(taxFreeAmt).divide(BigDecimal.valueOf(1.1),BigDecimal.ROUND_HALF_UP);

		                    orderCashRcpSVO.setReqsAmt(reqsAmt.toString());
		                    orderCashRcpSVO.setVatAmt(reqsAmt.subtract(vatAmt).toString());

							orderReCashRcpList.add(orderCashRcpSVO);


						}
					}

					if (orderReCashRcpList != null && orderReCashRcpList.size() > 0) {
						for (OrderCashRcpSVO cashSVO : orderReCashRcpList) {
		        			orderPayMapper.insertPayCashReceipts(cashSVO);
		        		}
					}
				}


                //KSHOPSR-1750 부분 취소시 배송비가 존재할 경우 ord_seq가 default 000이기 때문에 복수의 배송비가 존재 한다면 문제가 됨.
			    //그래서 ord_seq추가 하는 방법으로 취소를 하지 않고 전체 취소후 다시 생성하는 방향으로 변경 (현금영수증 배송비 관련 데이터는 어느 상품의 배송비인지 모르기 때문)
				/*if (deliveryFeeSVOS.size() > 0) {	//부분취소
					// 잔여금액에 대해서 영수증 발급 처리
					LOG.info("잔여금액에 대해서 영수증 발급 처리 : {}, {}", svo.toString(), afTotalDlvf);
					//부분 취소되지 않은 주문 현금영수증 등록
					if (StringUtil.isNotEmpty(orderCashRcpList)) {
					    for (OrderCashRcpSVO orderCashRcpSVO : orderCashRcpList) {
				            mypageOrderMapper.insertPayCashReceiptsForPartCancel(orderCashRcpSVO);
	                    }
					}

					//부분 취소후 취소되지 않는 상품의 배송비가 존재하면 배송비 부분 다시 등록
					if (afTotalDlvf.intValue() > 0) {

					    MypageOrderCashReceiptSVO rcpSvo = new MypageOrderCashReceiptSVO();

					    rcpSvo.setOrdId(svo.getOrdId());
					    rcpSvo.setOrdSeq("000");// 배송비는 000
					    rcpSvo.setCstId(svo.getCstId());

					    MypageOrderInfoReceiptRVO rcpRvo = mypageOrderMapper.selectOrderCashReceiptOneResult(rcpSvo);
					    for (OrderDeliveryFeeSVO newDlvfSVO : afDeliveryFeeSVOS) {

					        OrderCashRcpSVO orderCashRcpDlvfSVO = new OrderCashRcpSVO();

					        orderCashRcpDlvfSVO.setCstId(rcpRvo.getCstId());
					        orderCashRcpDlvfSVO.setOrdId(rcpRvo.getOrdId());
					        orderCashRcpDlvfSVO.setOrdSeq("000");

					        orderCashRcpDlvfSVO.setCashRcpApplNoTpCd(rcpRvo.getCashRcpApplNoTpCd());
					        orderCashRcpDlvfSVO.setCrypApplNo(rcpRvo.getCrypApplNo());
					        orderCashRcpDlvfSVO.setCashRcpIseUpurTpCd(rcpRvo.getCashRcpIseUpurTpCd());

		                    BigDecimal reqsAmt = BigDecimal.valueOf(Integer.parseInt(newDlvfSVO.getDlvfAmt()));
		                    BigDecimal vatAmt = reqsAmt.divide(BigDecimal.valueOf(1.1),BigDecimal.ROUND_HALF_UP);

		                    orderCashRcpDlvfSVO.setReqsAmt(reqsAmt.toString());
		                    orderCashRcpDlvfSVO.setVatAmt(reqsAmt.subtract(vatAmt).toString());

		                    orderCashRcpDlvfSVO.setCashRcpIseCnlTpCd("1");
		                    orderCashRcpDlvfSVO.setCashRcpHngStsCd("0");

		                    orderCashRcpDlvfSVO.setTrstIdVal(rcpRvo.getTrstIdVal());
		                    orderCashRcpDlvfSVO.setInstprId(rcpRvo.getInstprId());
		                    orderCashRcpDlvfSVO.setMdfprId(rcpRvo.getMdfprId());
	                        orderCashRcpDlvfSVO.setDealNo(rcpRvo.getDealNo());
	                        orderCashRcpDlvfSVO.setMid(rcpRvo.getMid());

		                    orderCashRcpDlvfSVO.setPayId(rcpRvo.getPayId());
		                    orderCashRcpDlvfSVO.setPgCoId(rcpRvo.getPgCoId());
		                    orderCashRcpDlvfSVO.setDlrId(rcpRvo.getDlrId());
		                    orderCashRcpDlvfSVO.setPrsClsfCd("20");
		                    orderCashRcpDlvfSVO.setPrdNm(rcpRvo.getPrdNm());

	                        orderPayMapper.insertPayCashReceipts(orderCashRcpDlvfSVO);
					    }

					}

				}*/
			}

			try {
				//메일발송 취소완료 : 011
				MailSVO<MypageOrderRVO> mailSVO = new MailSVO<MypageOrderRVO>();
				mailSVO.setMailKnd("011");
				mailSVO.setStaticInfo(svo.getMailStaticVO());

		        mailSVO.setCustId(svo.getCstId());
		        mailSVO.setCustEmail(ordDetail.getCstEmail());
		        mailSVO.setCustName(ordDetail.getCstNm());

		        if ("".equals(claimOrdId)) {
		        	orderCancelInfo.setOrdId(svo.getOrdId());
		        }else {
		        	orderCancelInfo.setOrdId(claimOrdId);
		        }

				orderCancelInfo.setProductList(orderCancelPrdList);
				orderCancelInfo.setPayCancelList(payCancelList);
				orderCancelInfo.setRefundInfo(refundInfo);

		        mailSVO.setData(orderCancelInfo);

				mailService.sendMail(mailSVO);
			}catch(Exception e) {
		    	LOG.error("SEND EMAIL ERROR : {}", e.getMessage());
		    }

			try {
				// KSHOPSR-2205 선물하기 주문인경우 수령인에게도 SMS/알림톡 전송
		        if (CommonConstants.ORDER_TYPE_PRESENT.equals(ordDetail.getOrderType())) {
		        	// 선물하기는 복수배송지 지원안함 (주문자이름, 수령인이름, 수령인 번호)
	        		for (MypageOrderDlvRVO delivery : ordDetail.getDlvList()) {
	        			orderCancelInfo.setCstNm(delivery.getCngNm());
	        			orderCancelInfo.setCstPhoneNo(delivery.getCngMblTelno());
	        			orderCancelInfo.setSndrNm(ordDetail.getSndrNm());
	        		}

		        	// 선물거절
		        	if (CodeConstants.PRESENT_ORD_STS_CD_90.equals(svo.getGfStsCd())) {
		        		// 주문자
		        		SMSSendSVO<MypageOrderRVO> sms90SVO = new SMSSendSVO<>();
		        		sms90SVO.setInstprId(svo.getInstprId());
		        		sms90SVO.setMdfprId(svo.getInstprId());
		        		sms90SVO.setCustId(svo.getCstId());
		        		sms90SVO.setCustPhoneNum(StringUtil.isNotEmpty(svo.getCstPhone())?svo.getCstPhone():ordDetail.getCstPhoneNo());
		        		sms90SVO.setData(orderCancelInfo);
		        		sms90SVO.setSmsKnd("order_present_refusal");
				        messageService.sendSms(sms90SVO);
				        
				        // 수령인 SMS/알림톡
			        	SMSSendSVO<MypageOrderRVO> smsSVO = new SMSSendSVO<>();
				        smsSVO.setInstprId(svo.getInstprId());
				        smsSVO.setMdfprId(svo.getInstprId());
				        smsSVO.setCustId(svo.getCstId());
				        smsSVO.setData(orderCancelInfo);
				        smsSVO.setPresentSendYN("Y");
				        smsSVO.setSmsKnd("order_present_cancel_receiver");
				        messageService.sendSms(smsSVO);
		        	}

		        	// 주문자 취소
		        	if (CodeConstants.PRESENT_ORD_STS_CD_91.equals(svo.getGfStsCd())) {
		        		// 주문자 취소
		        		SMSSendSVO<MypageOrderRVO> sms91SVO = new SMSSendSVO<>();
		        		sms91SVO.setInstprId(svo.getInstprId());
				        sms91SVO.setMdfprId(svo.getInstprId());
				        sms91SVO.setCustId(svo.getCstId());
				        sms91SVO.setCustPhoneNum(StringUtil.isNotEmpty(svo.getCstPhone())?svo.getCstPhone():ordDetail.getCstPhoneNo());
				        
				        // 수령인 SMS/알림톡
				        SMSSendSVO<MypageOrderRVO> sms91ReSVO = new SMSSendSVO<>();
				        sms91ReSVO.setInstprId(svo.getInstprId());
				        sms91ReSVO.setMdfprId(svo.getInstprId());
				        sms91ReSVO.setCustId(svo.getCstId());
				        sms91ReSVO.setPresentSendYN("Y");
				        
				        // 취소
		        		if(orderClaimCancelPrdList.size() > 0) {
		        			orderCancelInfo.setProductList(orderClaimCancelPrdList);
		        			sms91SVO.setData(orderCancelInfo);
					        sms91SVO.setSmsKnd("order_present_cancel");
					        messageService.sendSms(sms91SVO);
					        
					        sms91ReSVO.setData(orderCancelInfo);
					        sms91ReSVO.setSmsKnd("order_present_cancel_receiver");
					        messageService.sendSms(sms91ReSVO);
		        		}
		        	}
		        } else {
					//SMS 또는 알림톡
			        SMSSendSVO<MypageOrderRVO> smsSVO = new SMSSendSVO<>();
			        //KSHOPSR-10273 TV리모컨 결제 건 취소 시 알림문자 수신자 데이터 변경 (EMC 주문취소시 고객명 수정)
			        orderCancelInfo.setSndrNm(ordDetail.getSndrNm());
			        smsSVO.setInstprId(svo.getInstprId());
			        smsSVO.setMdfprId(svo.getInstprId());
			        smsSVO.setCustId(svo.getCstId());
			        smsSVO.setCustPhoneNum(StringUtil.isNotEmpty(svo.getCstPhone())?svo.getCstPhone():ordDetail.getCstPhoneNo());

					// E쿠폰 예약구매 상품인 경우
					if(CodeConstants.YN_Y.equals(ordPrdList.get(0).getEcpnPrdYn()) && CodeConstants.YN_Y.equals(ordPrdList.get(0).getBkgDstYn())){
						// 발송예정일시
						DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
						LocalDateTime dateTime = LocalDateTime.parse(ordPrdList.get(0).getBkgDstDtm(), inputFormatter);

						// 원하는 출력 포맷 (yyyy.MM.dd HH:mm:ss)
						DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss");
						String formatted = dateTime.format(outputFormatter);

						orderCancelInfo.setBkgDstDtm(formatted);
						smsSVO.setSmsKnd("order_ecpn_cancel");
					}else {
						smsSVO.setSmsKnd("order_cancel");
					}
					smsSVO.setData(orderCancelInfo);
					messageService.sendSms(smsSVO);

				}
		    }catch(Exception e) {
		    	LOG.error("SEND SMS ERROR : {}", e.getMessage());
		    }

			//출고전 취소가 아닐때도 현금성 결제면 환불정보 등록함	02.현금(무통장) 10.휴대폰
			for (MypageOrderPayRVO cnlPay : payList) {
				if ("02".equals(cnlPay.getPayMnsCtlId()) || "10".equals(cnlPay.getPayMnsCtlId())) {
					rfnSVO = new MypageOrderRefundSVO();

					rfnSVO.setCstId(svo.getCstId());
					rfnSVO.setOrgOrdId(svo.getOrdId());
					rfnSVO.setCsClsCdVal(cnlPrdList.get(0).getCsClsCdVal());
					rfnSVO.setPayMnsCtlId(cnlPay.getPayMnsCtlId());
					rfnSVO.setInstprId(svo.getInstprId());
					rfnSVO.setMdfprId(svo.getInstprId());

					rfnSVO.setBnId(svo.getBnId());
					rfnSVO.setBnNm(svo.getBnNm());
					rfnSVO.setRfnAcnNo(cipher.encrypt(svo.getAcnNo()));
					rfnSVO.setAcchNm(svo.getAcchNm());

					//환불정보 등록 처리
					mypageOrderMapper.insertRefundInfoDetail(rfnSVO);
				}
			}

		} 
		
		if(dlvBgnCnlClaimPrdList.size() > 0) {
			
			try {
				// KSHOPSR-2205 선물하기 주문인경우 수령인에게도 SMS/알림톡 전송
		        if (CommonConstants.ORDER_TYPE_PRESENT.equals(ordDetail.getOrderType())) {
		        	// 선물하기는 복수배송지 지원안함 (주문자이름, 수령인이름, 수령인 번호)
	        		for (MypageOrderDlvRVO delivery : ordDetail.getDlvList()) {
	        			orderCancelInfo.setCstNm(delivery.getCngNm());
	        			orderCancelInfo.setCstPhoneNo(delivery.getCngMblTelno());
	        			orderCancelInfo.setSndrNm(ordDetail.getSndrNm());
	        		}

		        	// 주문자 취소
		        	if (CodeConstants.PRESENT_ORD_STS_CD_91.equals(svo.getGfStsCd())) {
		        		// 주문자 취소
		        		SMSSendSVO<MypageOrderRVO> sms91SVO = new SMSSendSVO<>();
		        		sms91SVO.setInstprId(svo.getInstprId());
				        sms91SVO.setMdfprId(svo.getInstprId());
				        sms91SVO.setCustId(svo.getCstId());
				        sms91SVO.setCustPhoneNum(StringUtil.isNotEmpty(svo.getCstPhone())?svo.getCstPhone():ordDetail.getCstPhoneNo());
				        
				        // 수령인 SMS/알림톡
				        SMSSendSVO<MypageOrderRVO> sms91ReSVO = new SMSSendSVO<>();
				        sms91ReSVO.setInstprId(svo.getInstprId());
				        sms91ReSVO.setMdfprId(svo.getInstprId());
				        sms91ReSVO.setCustId(svo.getCstId());
				        sms91ReSVO.setPresentSendYN("Y");
				        
				        // 출고전 취소 알림톡
		        		if(orderDlvBgnCancelPrdList.size() > 0) {
		        			orderCancelInfo.setProductList(orderDlvBgnCancelPrdList);
		        			sms91SVO.setData(orderCancelInfo);
		        			sms91SVO.setSmsKnd("order_present_delivery_cancel");
					        messageService.sendSms(sms91SVO);
					        
					        sms91ReSVO.setData(orderCancelInfo);
					        sms91ReSVO.setSmsKnd("order_present_delivery_cancel_receiver");
					        messageService.sendSms(sms91ReSVO);
		        		}
		        	}
		        }
		    }catch(Exception e) {
		    	LOG.error("SEND SMS ERROR : {}", e.getMessage());
		    }

			for (MypageOrderPayRVO cnlPay : payList) {
				// 환불된건도 payList에 포함 있어서 환불정보 등록시 payMnsCtlId가 null로 오류 발생함 
				// TODO 결제수단이 더 늘어날경우 해당 로직 수정 필요!(현재는 42가 마지막)
				if (Integer.valueOf(cnlPay.getPayMnsCtlId()) < 50) {
					rfnSVO = new MypageOrderRefundSVO();
					
					rfnSVO.setCstId(svo.getCstId());
					rfnSVO.setOrgOrdId(svo.getOrdId());
					rfnSVO.setCsClsCdVal(cnlPrdList.get(0).getCsClsCdVal());
					rfnSVO.setPayMnsCtlId(cnlPay.getPayMnsCtlId());
					rfnSVO.setInstprId(svo.getInstprId());
					rfnSVO.setMdfprId(svo.getInstprId());

					if ("02".equals(cnlPay.getPayMnsCtlId()) || "10".equals(cnlPay.getPayMnsCtlId())) {
						rfnSVO.setBnId(svo.getBnId());
						rfnSVO.setBnNm(svo.getBnNm());
						rfnSVO.setRfnAcnNo(cipher.encrypt(svo.getAcnNo()));
						rfnSVO.setAcchNm(svo.getAcchNm());
					}

					//환불정보 등록 처리
					mypageOrderMapper.insertRefundInfoDetail(rfnSVO);
				}
			}
		}

		return true;
	}

	/**
	 * 반품신청 처리
	 *
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageOrderService#setOrderCancel(com.kth.nkshop.emtc.domain.cst.mypage.MypageOrderClaimSVO)
	 */
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public boolean setOrderReturn(MypageOrderClaimSVO svo) throws RestException {
		if(StringUtil.isNotEmpty(svo.getEncodeAcnNo())){
			svo.setAcnNo(cipher.decrypt(svo.getEncodeAcnNo()));
		}

		MypageOrderDetailSVO dtlSvo = new MypageOrderDetailSVO();
		dtlSvo.setOrdId(svo.getOrdId());
		dtlSvo.setCstId(svo.getCstId());
		dtlSvo.setOrderPayCtlType("payChange");
		svo.setCsTpCd("30");

		// 주문상세정보 조회
		MypageOrderRVO ordDetail = getOrderDetail(dtlSvo);

		// 접수방법구분코드
		String acpWayTpCd = "";

		// 매출구분코드
		String slsTpCd = "";

		// 적립금부여이력 기타내용
		String etcCnn = "";

		// 시스템ID set
		if ("005".equals(svo.getMdaTpCd())) {
			CommonUtil.setMcSystemId(svo);
			acpWayTpCd = "03";
			slsTpCd = "03";
			etcCnn = "MOB Order claim";
		} else {
			CommonUtil.setEcSystemId(svo);
			acpWayTpCd = "04";
			slsTpCd = "02";
			etcCnn = "WEB Order claim";
		}

		// 주문 상품 목록
		List<MypageOrderProductRVO> ordPrdList = ordDetail.getProductList();
		// 클레임 상품 목록
		List<MypageOrderClaimProductSVO> cnlPrdList = svo.getProductList();
		// 할인상세 목록
		List<MypageOrderDsnRVO> dsnList = new ArrayList<MypageOrderDsnRVO>();

		// 메일발송 - 주문 정보
		MypageOrderRVO orderReturnInfo = new MypageOrderRVO();
		// 메일발송 - 상품 목록
		List<MypageOrderProductRVO> orderReturnPrdList = new ArrayList<MypageOrderProductRVO>();
		// 메일발송 - 환불 정보
		MypageOrderRefundRVO refundInfo = getOrderRefundAmt(svo);

		// 배송지변경 목록
		List<ChangeDeliveryDetailSVO> cstDlvAddrList = svo.getCstDlvAddrList();

		// 반품신청 주문ID
		String claimOrdId = "";

		// 반품신청 주문일련번호
		String claimOrdSeq = "";

		// 반품신청 고객배송주소ID
		String claimCstDlvAddrId = "";

		// 반품수량
		BigDecimal cnlQty = BigDecimal.ZERO;

		// 잔여수량
		BigDecimal rmQty = BigDecimal.ZERO;

		// 주문금액
		BigDecimal ordAmt = BigDecimal.ZERO;

		// 차감금액
		BigDecimal dsnAmt = BigDecimal.ZERO;

		// 총잔여금액
		BigDecimal totalRmAmt = BigDecimal.ZERO;

		// 총취소금액
		BigDecimal totalCnlAmt = BigDecimal.ZERO;

		// 취소금액
		BigDecimal cnlAmt = BigDecimal.ZERO;

		// 반품배송비
		BigDecimal dlvfAmt = BigDecimal.ZERO;

		SimpleDateFormat fm = new SimpleDateFormat("yyyyMMddHHmmss");

		// 반품신청 가능상태인지 확인
		if ("N".equals(ordDetail.getPartCnlPssYn())) {
			throw new RestException(HttpStatus.BAD_REQUEST, "반품신청 불가 상태");
		}
		
		// 배송지 변경 처리
		if (cstDlvAddrList != null) {
			for (ChangeDeliveryDetailSVO cstDlvAddr : cstDlvAddrList) {
				// KSHOPSR-19053 배송지 마스킹 검증 - 마스킹된 값이 전송된 경우 기존 배송지에서 원본 조회
				if (hasMaskedDeliveryFields(cstDlvAddr)) {
					restoreMaskedDeliveryFields(cstDlvAddr, svo.getCstId());
				}

				// 시스템ID set
	     		if ("005".equals(svo.getMdaTpCd())) {
	     			CommonUtil.setMcSystemId(cstDlvAddr);
	     		} else {
	     			CommonUtil.setEcSystemId(cstDlvAddr);
	     		}
	            cstDlvAddr.setCstId(svo.getCstId());
	            cstDlvAddr.setOrdId(svo.getOrdId());

				if(StringUtils.isEmpty(cstDlvAddr.getNewCstDlvAddrId())){
                    if("Y".equals(cstDlvAddr.getBscAddrYn())) {
                    	//기존 기본고객주소 삭제
                    	Map<String, Object> insertAddrMap = new HashMap<String, Object>();
                        insertAddrMap.put("cstId", cstDlvAddr.getCstId());
                        insertAddrMap.put("mdfprId", cstDlvAddr.getMdfprId());
    					orderPayMapper.updateCstDlvBscAddrYn(insertAddrMap);
                    }
                    if(mypageMapper.insertCstDlvAddrInfo(cstDlvAddr) > 0) { //배송정보 등록
                    	cstDlvAddr.setNewCstDlvAddrId(cstDlvAddr.getCstId() + "" + cstDlvAddr.getDlvAddrSeq()); //변경할 고객배송아이디

                    	for (MypageOrderClaimProductSVO cnlPrd : cnlPrdList) {
                    		cnlPrd.setCstDlvAddrId(cstDlvAddr.getNewCstDlvAddrId());

                    		claimCstDlvAddrId = cstDlvAddr.getNewCstDlvAddrId();
                    	}
                    }
                }else {
                	for (MypageOrderClaimProductSVO cnlPrd : cnlPrdList) {
                		cnlPrd.setCstDlvAddrId(cstDlvAddr.getNewCstDlvAddrId());

                		claimCstDlvAddrId = cstDlvAddr.getNewCstDlvAddrId();
                	}
                }
			}
		}
		
		// KSHOPSR-11420 pg역환 개발(TV리모컨결제에 대한 방어 처리 추가)
		if (!getEmcCancelPssInfo(ordDetail.getPayList())) {
			throw new RestException(HttpStatus.BAD_REQUEST, "해당 주문은 반품 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
		}
		
		for (MypageOrderProductRVO ordPrd : ordPrdList) {

			for (MypageOrderClaimProductSVO cnlPrd : cnlPrdList) {

				if (cnlPrd.getOrdId().equals(ordPrd.getOrdId()) && cnlPrd.getOrdSeq().equals(ordPrd.getOrdSeq())) {

					cnlPrd.setAcpWayTpCd(acpWayTpCd);
					
					// KSHOPSR-11285 pg역환 개발 (이니시스, KCP 취소/교환/환불 불가 처리)
					if(ordPrd.getRtnPssYn() == null || CodeConstants.YN_N.equals(ordPrd.getRtnPssYn())) {
						throw new RestException(HttpStatus.BAD_REQUEST, "해당 주문은 반품 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
					}

					// 반품신청 가능상태인지 확인
					if ((!"40".equals(ordPrd.getOrdStsCd()) && !"80".equals(ordPrd.getOrdStsCd())) || ordPrd.getRmQty() < cnlPrd.getCnlQty()) {
						throw new RestException(HttpStatus.BAD_REQUEST, "반품신청 불가 상태");
					}

					//사은품 포함시 고객센터 안내
					if ("Y".equals(ordPrd.getGfInclYn())) {
						//throw new RestException(HttpStatus.BAD_REQUEST, "사은품 포함시 반품신청 불가");
						// 사은품 포함된 상품에 대한 반품 신청 시 EXCEPTION이 아닌 SR 입력되도록 수정 2020-05-19 by Andrew Kim
						MypageOrderReturnSrmRVO srmRvo = new MypageOrderReturnSrmRVO();
						MypageOrderReturnSrdRVO srdRvo = new MypageOrderReturnSrdRVO();

						// 결제 취소 상품 정보 및 주문 상품 정보가 있을 경우 SR 생성 처리 진행
						if(null != cnlPrd && null != ordPrd) {
							Map<String, Object> returnSrMap = new HashMap<String, Object>();
							returnSrMap = getSrInfo(cnlPrd, ordPrd, ordDetail.getOrdMdaTpCd());

							if(null != returnSrMap && 0 < returnSrMap.size()) {
								srmRvo = (MypageOrderReturnSrmRVO) returnSrMap.get("srmRvo");
								srdRvo = (MypageOrderReturnSrdRVO) returnSrMap.get("srdRvo");

								// SR Master 입력용 데이터가 있을 경우 SR Master Table 입력 진행
								if(null != srmRvo) {
									String srId = "";    // SR 정보 입력에 필요한 ID
									srId = mypageOrderMapper.getSrId();

									// SR ID값이 있을 경우 입력값으로 추가
									if(null != srId && !"".equals(srId)) {
										srmRvo.setSrId(srId);
										srdRvo.setSrId(srId);

										try {
											mypageOrderMapper.insertOrdSrM(srmRvo);    // SR Master Table 입력

											try {
												mypageOrderMapper.insertOrdSrD(srdRvo);    // SR Detail Table 입력

												try {
													// 사은품 있는 상품 반품접수 SR정보 입력 시 원 주문 정보의 반품 사유 코드 입력 처리 추가 2020-06-17 by Andrew Kim
													Map<String, Object> updateMap = new HashMap<String, Object>();
													updateMap.put("rtnExnRsnVal", cnlPrd.getCsClsCdVal());
													updateMap.put("rtnExnRsnDtlCnn", cnlPrd.getCnlRsnDtlCnn());
													updateMap.put("ordId", cnlPrd.getOrdId());
													updateMap.put("ordSeq", cnlPrd.getOrdSeq());

													mypageOrderMapper.updateOrdBscCsInfo(updateMap);
												} catch(Exception e) {
													e.toString();
													orderLog.error("주문상세정보 테이블 정보 변경에 실패했습니다. - " + e.toString());
													throw new RestException(HttpStatus.BAD_REQUEST, "사은품 있는 상품에 대한 반품 접수 중 오류가 발생되었습니다. - 주문상세정보 테이블 정보 변경에 실패하였습니다.");
												}
											} catch(Exception e) {
												e.toString();
												orderLog.error("SR Detail 정보 입력에 실패했습니다. - " + e.toString());
												throw new RestException(HttpStatus.BAD_REQUEST, "사은품 있는 상품에 대한 반품 접수 중 오류가 발생되었습니다. - SR Detail 정보 입력에 실패하였습니다.");
											}
										} catch(Exception e) {
											e.toString();
											orderLog.error("SR Master 정보 입력에 실패했습니다. - " + e.toString());
											throw new RestException(HttpStatus.BAD_REQUEST, "사은품 있는 상품에 대한 반품 접수 중 오류가 발생되었습니다. - SR Master 정보 입력에 실패하였습니다.");
										}

										return true;
									}
								}
							}
						}
					}

					totalRmAmt = ordPrd.getTotalRmAmt();
					cnlQty = BigDecimal.valueOf(cnlPrd.getCnlQty());
					rmQty = BigDecimal.valueOf(ordPrd.getRmQty());
					dsnAmt = BigDecimal.ZERO;

					ordAmt = ordPrd.getOrdAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), BigDecimal.ROUND_UP).multiply(cnlQty);

					// 할인정보리스트
					for (MypageOrderDsnRVO ordDsn : ordDetail.getDsnList()) {
						if (cnlPrd.getOrdSeq().equals(ordDsn.getOrdSeq()) && ("30".equals(ordDsn.getOfrClsClsfCd())
								|| "40".equals(ordDsn.getOfrClsClsfCd()) || "50".equals(ordDsn.getOfrClsClsfCd())
								|| "70".equals(ordDsn.getOfrClsClsfCd()) || "80".equals(ordDsn.getOfrClsClsfCd()))) {
							if ("50".equals(ordDsn.getOfrClsClsfCd())) {
								if (rmQty.compareTo(cnlQty) == 0) {
									dsnAmt = dsnAmt.add(ordDsn.getDsnAmt());
									ordDsn.setTotalDsnAmt(ordDsn.getDsnAmt());

									dsnList.add(ordDsn);
								}
							}else {
								dsnAmt = dsnAmt.add(ordDsn.getDsnAmt().multiply(cnlQty));
								ordDsn.setTotalDsnAmt(ordDsn.getDsnAmt().multiply(cnlQty));

								dsnList.add(ordDsn);
							}
						}
					}

					cnlAmt = ordAmt.subtract(dsnAmt);
					totalCnlAmt = totalCnlAmt.add(cnlAmt);

					// 반품신청 주문기본마스터 신규 생성
					if ("".equals(claimOrdId)) {
						claimOrdId = mypageOrderMapper.selectCliamOrdId();
						svo.setClaimOrdId(claimOrdId);

						mypageOrderMapper.insertOrderClaimMaster(svo);
					}

					// 배송지역구분코드 구하기
					DeliveryFeeSVO dlvfSVO = new DeliveryFeeSVO();

					List<DeliveryFeeProductSVO> productSVOList = new ArrayList<>();

					DeliveryFeeProductSVO dlvfPrdSVO = new DeliveryFeeProductSVO();
					dlvfPrdSVO.setPrdId(cnlPrd.getPrdId());

					productSVOList.add(dlvfPrdSVO);

					dlvfSVO.setCstDlvAddrId(cnlPrd.getCstDlvAddrId());
					dlvfSVO.setProductSVOList(productSVOList);

					// KSHOPSR-1162 제주도/도서산간 지역 추가 배송비 미부과
	            	String dlvArTpCd = deliveryFeeMapper.selectDlvArTpCd(dlvfSVO);

	            	if (StringUtil.isEmpty(dlvArTpCd)) {
	            		dlvArTpCd = deliveryFeeMapper.selectRnmDlvArTpCd(dlvfSVO);
	            	}

	            	cnlPrd.setDlvArTpCd(StringUtils.defaultString(dlvArTpCd,"10"));

					// 반품배송비 조회
					cnlPrd.setOrgOrdDtm(fm.format(ordDetail.getOrdDtm()));
					dlvfAmt = mypageOrderMapper.selectRtnDeliveryAmt(cnlPrd);

					// 반품신청 주문기본상세 신규 생성
					cnlPrd.setClaimOrdId(claimOrdId);
					cnlPrd.setOrdClsfCd("30"); // 주문유형코드 "30:반품"
					cnlPrd.setOrdStsCd("10"); // 주문상태코드 "10:접수"
					cnlPrd.setInstprId(svo.getInstprId());
					cnlPrd.setCstId(svo.getCstId());

					/**
                     * 반품 등록할때 수량별로 나눠 등록하다보니 반품배송비에 반품수량을 곱하면 2개이상 반품시 반품배송비가 문제가 됨
                     * ex) 3개 반품시 각 로우에 반품 비용이 5000원이 아닌 15000원의 반품배송비가 들어가게됨
                     * cnlPrd.setDlvfAmt(dlvfAmt.multiply(cnlQty));
                     */
					cnlPrd.setDlvfAmt(dlvfAmt);

					//cnlPrd.setDlrId(ordPrd.getDlrId());
					// 매입 유형이 직매입이거나 배송 유형이 직배송/센터배송인 경우 kth 코드로 세팅 추가 2020-04-14 by Andrew Kim
					List<Map<String, Object>> dlrInfo = new ArrayList<Map<String, Object>>();
					String prsClsfCd = "";    // 상품의 매입유형코드 - 00 : 직매입
					String dlvMtdTpCd = "";    // 상품의 배송방식코드 - 2 : 직배송 / 3 : 센터배송

					// 상품의 매입유형코드와 배송방식 구분코드값이 확인되지 않을 경우는 무조건 업체의 협력사 코드 입력
					// 매입유형코드와 배송방식 구분코드가 있을 경우 직매입 또는 직배송/센터배송인 경우에만 kth 코드 입력
					if(null != ordPrd.getPrdId() && !"".equals(ordPrd.getPrdId())) {
						dlrInfo = mypageOrderMapper.getDlrInfo(ordPrd.getPrdId());

						if(null != dlrInfo && 0 < dlrInfo.size()) {
							prsClsfCd = dlrInfo.get(0).get("PRS_CLSF_CD").toString();
							dlvMtdTpCd = dlrInfo.get(0).get("DLV_MTD_TP_CD").toString();

							if("00".equals(prsClsfCd)) {
								cnlPrd.setDlrId("100001");
							} else if("2".equals(dlvMtdTpCd) || "3".equals(dlvMtdTpCd)) {
								cnlPrd.setDlrId("100001");
							} else {
								cnlPrd.setDlrId(ordPrd.getDlrId());
							}
						} else {
							cnlPrd.setDlrId(ordPrd.getDlrId());
						}

					} else {
						cnlPrd.setDlrId(ordPrd.getDlrId());
					}
					cnlPrd.setDlvPnpTpCd(ordPrd.getDlvPnpTpCd());

					// 적립금 부여 목록 조회
					List<MypageOrderPnRVO> pnList = mypageOrderMapper.selectOrderPnList(cnlPrd);

					// 적립금 부여취소 update
					if (pnList != null && pnList.size() > 0) {
						for (MypageOrderPnRVO pn : pnList) {
							// 100 : 부여, 110 : 부여취소
							if ("100".equals(pn.getPnHngClsfCd())) {
								BigDecimal pnAmt = BigDecimal.ZERO;

								pn.setPnExhsTpCd("9");
								pn.setInstprId(svo.getInstprId());

								if("N".equals(pn.getHngYn())) {
									// 1.ORD_CST_PN_ALWN_X 원부여취소 update
									if (rmQty.compareTo(cnlQty) != 0) {
										pnAmt = pn.getPnAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), BigDecimal.ROUND_UP).multiply(cnlQty);

										pn.setPnExhsTpCd("0");
										pn.setCnlPnAmt(pnAmt);
									}else {
										pn.setCnlPnAmt(pn.getPnAlwnRmAmt());
									}

									mypageOrderMapper.updateOrderPnCancel(pn);
								}else {
									pnAmt = pn.getPnAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), BigDecimal.ROUND_UP).multiply(cnlQty);

									pn.setCnlUsePssPnAmt(pnAmt);
								}

								// 2.ORD_CST_PN_M 업데이트
								mypageOrderMapper.updateOrdeCstPnMaster(pn);
							}
						}
					}

					for (int i = 0; i < cnlQty.intValue(); i++) {

						claimOrdSeq = mypageOrderMapper.selectClaimOrdSeq(claimOrdId);

						cnlPrd.setClaimOrdSeq(claimOrdSeq);

						// ORD_ORD_BSC_D[주문기본상세] 반품신청 주문기본상세 insert
						if (cnlPrd.getCstDlvAddrId() == null) {
							cnlPrd.setCstDlvAddrId(ordPrd.getCstDlvAddrId());
							cnlPrd.setDlvMsgTpCd(ordPrd.getDlvMsgTpCd());
							cnlPrd.setDlvMsgCnn(ordPrd.getDlvMsgCnn());

							claimCstDlvAddrId = ordPrd.getCstDlvAddrId();
						}else {
							claimCstDlvAddrId = cnlPrd.getCstDlvAddrId();
						}
						mypageOrderMapper.insertOrderClaimDetail(cnlPrd);

						if (dlvfAmt.compareTo(BigDecimal.ZERO) > 0) {
							cnlPrd.setDlvfOtkClsfCd("30");
							// ORD_ORD_DLVF_D[주문배송비상세] 반품배송비 insert
							mypageOrderMapper.insertOrderDlvfDetail(cnlPrd);

							// 환불금액 반품배송비 차감
							totalCnlAmt = totalCnlAmt.subtract(dlvfAmt);
						}

						// 적립금 부여취소 insert
						if (pnList != null && pnList.size() > 0) {
							for (MypageOrderPnRVO pn : pnList) {

							    /**
							     * KSHOPSR-979
							     * 복수개 주문 후 적립금 부여 취소시 1개만 취소 데이터가 쌓이고 그후 데이터가 생기지 않는 현상.
							     * pnHngClsfCd를 110으로 default 셋팅 하기 때문에 2번째 이후 for문 수행시 if ("100".equals(copyPn.getPnHngClsfCd()) 에 걸려 데이터 생성하지 못함
							     * beanUtils.copyProperties를 이용해 데이터를 새로 담아 해결
							     */
							    MypageOrderPnRVO copyPn = new MypageOrderPnRVO();
	                            BeanUtils.copyProperties(pn, copyPn);

								// 100 : 부여, 110 : 부여취소
								if ("100".equals(copyPn.getPnHngClsfCd())) {
									BigDecimal pnAmt = BigDecimal.ZERO;

									// 3.ORD_CST_PN_ALWN_X 부여취소 insert
									copyPn.setNewPnAlwnSttSeq(mypageOrderMapper.getPnAlwnSttSeq());
									copyPn.setClaimOrdId(claimOrdId);
									copyPn.setClaimOrdSeq(claimOrdSeq);
									copyPn.setPnHngClsfCd("110");
									copyPn.setPnIadTpCd("200");
									copyPn.setPnClsfCd("04");
									//copyPn.setPnAlwnTpCd("208");
									copyPn.setPnAlwnTpCd(pn.getPnAlwnTpCd());    // 적립금 부여 구분코드를 일괄 208 적용하지 않고 최초 입력된 코드가 들어갈 수 있도록 조회해온 값에서 가져와 사용하도록 수정 2021-08-11 by Andrew Kim
									copyPn.setPnExhsTpCd("9");
									copyPn.setInstprId(svo.getInstprId());
									copyPn.setEtc1Cnn(etcCnn);
									copyPn.setEtc2Cnn(etcCnn);

									pnAmt = copyPn.getPnAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), BigDecimal.ROUND_UP);

									copyPn.setCnlPnAmt(pnAmt);
									copyPn.setCnlPnAlwnRmAmt(BigDecimal.ZERO);

									if ("Y".equals(copyPn.getHngYn())) {
									    copyPn.setPnExhsTpCd("0");
									    copyPn.setCnlPnAlwnRmAmt(pnAmt);
									}

									mypageOrderMapper.insertOrderPnCancel(copyPn);
								}
							}
						}

						// 사은품포함여부
						if ("Y".equals(ordPrd.getGfInclYn())) {
							List<MypageOrderProductRVO> gfList = ordPrd.getGfList();

							for (MypageOrderProductRVO gf : gfList) {
								// 사은품 반품신청 주문기본상세 신규 생성
								gf.setClaimOrdId(cnlPrd.getClaimOrdId());
								gf.setClaimOrdSeq(cnlPrd.getClaimOrdSeq());
								gf.setCnlQty(1);
								gf.setInstprId(svo.getInstprId());
								gf.setOrdClsfCd(cnlPrd.getOrdClsfCd()); // 주문유형코드
								gf.setOrdStsCd(cnlPrd.getOrdStsCd()); // 주문상태코드
								gf.setCsClsCdVal(cnlPrd.getCsClsCdVal());
								gf.setCnlRsnDtlCnn(cnlPrd.getCnlRsnDtlCnn());
								gf.setAcpWayTpCd(acpWayTpCd);

								mypageOrderMapper.insertGiftCancel(gf);

								// ORD_ORD_PRD_D[주문상품상세] 반품접수수량 update
//								MypageOrderClaimProductSVO gfCnlPrd = null;
//								gfCnlPrd = new MypageOrderClaimProductSVO();
//								gfCnlPrd.setOrdId(gf.getOrdId());
//								gfCnlPrd.setOrdSeq(gf.getOrdSeq());
//								gfCnlPrd.setOrdClsfCd(cnlPrd.getOrdClsfCd());
//								gfCnlPrd.setCnlQty(gf.getCnlQty());
//								gfCnlPrd.setInstprId(svo.getInstprId());
//								mypageOrderMapper.updateOrderProductDetail(gfCnlPrd);

								// 고객별 주문실적 집계 프로시져 호출
//								try {
//									SpOrdCstOrdPrstSVO vo = new SpOrdCstOrdPrstSVO();
//									vo.setCstId(svo.getCstId());
//									vo.setOrdId(svo.getOrdId());
//									vo.setOrdSeq(gfCnlPrd.getOrdSeq());
//									vo.setOrdTyp("3");
//									vo.setSlsTpCd(slsTpCd);
//									vo.setUserId(svo.getInstprId());
//
//									mypageOrderMapper.callSpOrdCstOrdPrstS(vo);
//
//									if (vo.getRCode() != 0) {
//										LOG.info("반품접수(사은품)-고객별 주문실적 집계 프로시져 오류 : {}", vo.toString());
//									}
//								}catch(Exception e) {
//							    	LOG.error("반품접수(사은품)-고객별 주문실적 집계 프로시져 오류 : {}", e.getMessage());
//							    }
							}

							mypageOrderMapper.updateGiftCancel(cnlPrd);
						}
					}

					cnlPrd.setCnlQty(cnlQty.intValue());

					// ORD_ORD_BSC_D[주문기본상세] 원주문 주문기본상세 update
					mypageOrderMapper.updateOrderBaseDetail(cnlPrd);

					// ORD_ORD_PRD_D[주문상품상세] 반품접수수량 update
					mypageOrderMapper.updateOrderProductDetail(cnlPrd);

					// TODO JINU : 반품신청 재고 관리 여부 확인
					// ORD_ORD_STOCK_D[주문재고상세] 취소수량 insert ??
					// mypageOrderMapper.insertOrderStockDetail(cnlPrd);

					// TODO JINU : 환불정보 관리 여부 확인

					// 고객별 주문실적 집계 프로시져 호출
//					try {
//						SpOrdCstOrdPrstSVO vo = new SpOrdCstOrdPrstSVO();
//						vo.setCstId(svo.getCstId());
//						vo.setOrdId(svo.getOrdId());
//						vo.setOrdSeq(cnlPrd.getOrdSeq());
//						vo.setOrdTyp("3");
//						vo.setSlsTpCd(slsTpCd);
//						vo.setUserId(svo.getInstprId());
//
//						mypageOrderMapper.callSpOrdCstOrdPrstS(vo);
//
//						if (vo.getRCode() != 0) {
//							LOG.info("반품접수-고객별 주문실적 집계 프로시져 오류 : {}", vo.toString());
//						}
//					}catch(Exception e) {
//				    	LOG.error("반품접수-고객별 주문실적 집계 프로시져 오류 : {}", e.getMessage());
//				    }

					// 배송비조회하기 위해 set
					ordPrd.setRmQty(ordPrd.getRmQty() - cnlPrd.getCnlQty());
					ordPrd.setTotalRmAmt(totalRmAmt.subtract(cnlAmt));

					StringBuffer csClsCdVal = new StringBuffer();
					csClsCdVal = csClsCdVal.append(cnlPrd.getCsClsCdValNm());
					if (StringUtils.isNotEmpty(cnlPrd.getCnlRsnDtlCnn())) {
						csClsCdVal = csClsCdVal.append(" - ").append(cnlPrd.getCnlRsnDtlCnn());
					}
					ordPrd.setCsClsCdVal(csClsCdVal.toString());
					ordPrd.setOrdStsCdNm("반품신청");
					orderReturnPrdList.add(ordPrd);
				}
			}
		}

		// 배송비 조회 목록
		List<DeliveryFeeSVO> deliveryFeeSVOS = new ArrayList<>();

		for (MypageOrderProductRVO ordPrd : ordPrdList) {
			if (ordPrd.getRmQty() > 0) {
				// 배송비조회 취소상품목록
				DeliveryFeeProductSVO deliveryFeeProductSVO = new DeliveryFeeProductSVO();
				deliveryFeeProductSVO.setPrdId(ordPrd.getPrdId());
				deliveryFeeProductSVO.setUntSeq(ordPrd.getUntSeq());
				deliveryFeeProductSVO.setOrdQty(ordPrd.getRmQty());
				deliveryFeeProductSVO.setOrdAmt(ordPrd.getTotalRmAmt());

				// 배송비조회 배송지정보
				boolean flag = true;
				for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
					if (deliveryFeeSVO.getCstDlvAddrId().equals(ordPrd.getCstDlvAddrId())) {
						List<DeliveryFeeProductSVO> temp = deliveryFeeSVO.getProductSVOList();
						temp.add(deliveryFeeProductSVO);
						deliveryFeeSVO.setProductSVOList(temp);

						flag = false;
						break;
					}
				}
				if (flag) {
					DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO(); // 배송 주소 세팅
					deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(ordPrd.getCstDlvAddrId()));
					List<DeliveryFeeProductSVO> temp = new ArrayList<>();
					temp.add(deliveryFeeProductSVO);
					deliveryFeeSVO.setProductSVOList(temp);
					deliveryFeeSVOS.add(deliveryFeeSVO);
				}
			}
		}

		// 배송비
		BigDecimal afTotalDlvf = BigDecimal.ZERO; // 변경된 전체 배송비

		List<MypageOrderClaimProductSVO> orgDeliveryFeeSVOS = new ArrayList<>();

		MypageOrderClaimProductSVO deliveryFee = new MypageOrderClaimProductSVO();

		for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
			deliveryFeeSVO.setOrgOrdDtm(fm.format(ordDetail.getOrdDtm()));	//원주문일시의 배송비데이터로 조회
			deliveryFeeSVO.setOrdId(ordDetail.getOrdId());  //원주문번호로 배송비일련번호 조회
			List<DeliveryFeeRVO> deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO); // 배송비 조회
			for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
				if ((deliveryFeeRVO.getRowspan() < 2 || deliveryFeeRVO.getRowspan() == deliveryFeeRVO.getRowRn()) && deliveryFeeRVO.getSubSumDlvf().compareTo(BigDecimal.ZERO) > 0) {
					afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());

					deliveryFee = new MypageOrderClaimProductSVO();
					deliveryFee.setClaimOrdId(svo.getOrdId());
					deliveryFee.setCstDlvAddrId(deliveryFeeSVO.getCstDlvAddrId());
					deliveryFee.setDlvfOtkClsfCd("30");    // 반품 접수 시 배송비 유형을 주문으로 넣고 있는 오류 수정    2020-06-16 by Andrew Kim
					deliveryFee.setDlrId(deliveryFeeRVO.getDlrId());
					deliveryFee.setDlvPnpTpCd(deliveryFeeRVO.getDlvPnpTpCd());
					deliveryFee.setDlvfAmt(deliveryFeeRVO.getSubSumDlvf());
					deliveryFee.setInstprId(svo.getInstprId());
					orgDeliveryFeeSVOS.add(deliveryFee);
				}
			}
		}

		// 원주문 배송비와 비교
		if (ordDetail.getTotalDlvfAmt().compareTo(afTotalDlvf) != 0) {
			// KSHOPSR-3742 반품접수시 원주문번호로 주문배송비가 입력되는 오류 수정
			/*for (MypageOrderClaimProductSVO mypageOrderClaimProductSVO : orgDeliveryFeeSVOS) {
				// ORD_ORD_DLVF_D[주문배송비상세] 원주문 배송비  insert
				mypageOrderMapper.insertOrderDlvfDetail(mypageOrderClaimProductSVO);
			}*/

			// 환불금액 원주문배송비 차감
			totalCnlAmt = totalCnlAmt.subtract(afTotalDlvf.subtract(ordDetail.getTotalDlvfAmt()));
		}

		List<MypageOrderPayRVO> payList = new ArrayList<MypageOrderPayRVO>();

		// 세금계산서 신청후는 세금계산서 비용배부 호출하여 환불정보 등록
		if ("Y".equals(refundInfo.getTaxInvcYn())) {
			if (refundInfo.getTaxInvcOrderList() != null && refundInfo.getTaxInvcOrderList().size() > 0) {
				for (TaxRVO tax : refundInfo.getTaxInvcOrderList()) {
					MypageOrderPayRVO prvo = new MypageOrderPayRVO();

					if (!"0000".equals(tax.getResultCode())) {
						throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "세금계산서 비용배부 호출 오류- 주문번호:" + svo.getOrdId());
					}

					prvo.setPayMnsCtlId(tax.getPayMnsCtlId());
					payList.add(prvo);
				}
			}
		} else {
			payList = ordDetail.getPayList();
			// 결제상세 정렬 (정렬순서 : 실결제수단 -> 알파포인트 -> 적립금)
			Collections.sort(payList, new Comparator<MypageOrderPayRVO>() {
				@Override
				public int compare(MypageOrderPayRVO o1, MypageOrderPayRVO o2) {
					if ("05".equals(o1.getPayMnsCtlId())) {
						return 1;
					}else if ("05".equals(o2.getPayMnsCtlId())) {
						return -1;
					}else if ("18".equals(o1.getPayMnsCtlId())) {
						return 1;
					}else if ("18".equals(o2.getPayMnsCtlId())) {
						return -1;
					}else {
						if (Integer.parseInt(o1.getPayMnsCtlId()) > Integer.parseInt(o2.getPayMnsCtlId())) {
							return 1;
						} else if (Integer.parseInt(o1.getPayMnsCtlId()) < Integer.parseInt(o2.getPayMnsCtlId())) {
							return -1;
						} else {
							return 0;
						}
					}
				}
			});


		}

		//환불정보 등록 처리
		MypageOrderRefundSVO rfnSVO = null;
		for (MypageOrderPayRVO cnlPay : payList) {
			// 결제수단 코드가 01, 02, 05, 06, 08, 10, 11, 12, 13, 15, 17, 31, 32, 33 , 18, 37, 38, 39 인 경우에만 환불정보 등록 처리 필요
			// 51, 52, 55, 56, 99, 60, 61, 62, 63, 65, 67, 81, 82, 83은 환불관련 코드로 이미 결제취소, 환불, 반품 등이 완료된 경우에 들어가는 코드이며 해당 코드로는 결제수단 코드 조회 불가함 2020-05-06 by Andrew Kim
			// 결제수단 추가로 인한 분기 추가
			if("01".equals(cnlPay.getPayMnsCtlId()) || "02".equals(cnlPay.getPayMnsCtlId()) || "05".equals(cnlPay.getPayMnsCtlId()) || "06".equals(cnlPay.getPayMnsCtlId()) || "08".equals(cnlPay.getPayMnsCtlId())
					|| "10".equals(cnlPay.getPayMnsCtlId()) || "11".equals(cnlPay.getPayMnsCtlId()) || "12".equals(cnlPay.getPayMnsCtlId()) || "13".equals(cnlPay.getPayMnsCtlId()) || "15".equals(cnlPay.getPayMnsCtlId())
					|| "17".equals(cnlPay.getPayMnsCtlId()) || "31".equals(cnlPay.getPayMnsCtlId()) || "32".equals(cnlPay.getPayMnsCtlId()) || "33".equals(cnlPay.getPayMnsCtlId()) || "34".equals(cnlPay.getPayMnsCtlId())
					|| "18".equals(cnlPay.getPayMnsCtlId()) || "35".equals(cnlPay.getPayMnsCtlId()) || "36".equals(cnlPay.getPayMnsCtlId()) || "37".equals(cnlPay.getPayMnsCtlId()) || "38".equals(cnlPay.getPayMnsCtlId())
					|| "39".equals(cnlPay.getPayMnsCtlId())
					|| "40".equals(cnlPay.getPayMnsCtlId())|| "41".equals(cnlPay.getPayMnsCtlId())|| "42".equals(cnlPay.getPayMnsCtlId())

			){
				rfnSVO = new MypageOrderRefundSVO();
				rfnSVO.setCstId(svo.getCstId());
				rfnSVO.setOrgOrdId(svo.getOrdId());
				rfnSVO.setCsClsCdVal(cnlPrdList.get(0).getCsClsCdVal());
				rfnSVO.setPayMnsCtlId(cnlPay.getPayMnsCtlId());
				rfnSVO.setInstprId(svo.getInstprId());
				rfnSVO.setMdfprId(svo.getInstprId());

				if ("02".equals(cnlPay.getPayMnsCtlId()) || "10".equals(cnlPay.getPayMnsCtlId())) {
					rfnSVO.setBnId(svo.getBnId());
					rfnSVO.setBnNm(svo.getBnNm());
					rfnSVO.setRfnAcnNo(cipher.encrypt(svo.getAcnNo()));
					rfnSVO.setAcchNm(svo.getAcchNm());
				}

				//ORD_RFN_INFO_D[환불정보] 등록
		    	mypageOrderMapper.insertRefundInfoDetail(rfnSVO);
			}
		}
		
		final String emailCstDlvAddrId = claimCstDlvAddrId;
		
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
		    @Override
		    public void afterCommit() {
		        try {
		            //메일발송 반품신청 접수 : 014
					MailSVO<MypageOrderRVO> mailSVO = new MailSVO<MypageOrderRVO>();

					if (CommonConstants.ORDER_TYPE_PRESENT.equals(ordDetail.getOrderType())) {
						mailSVO.setMailKnd("023");
					}else {
						mailSVO.setMailKnd("014");
					}
					
					mailSVO.setStaticInfo(svo.getMailStaticVO());

			        mailSVO.setCustId(svo.getCstId());
			        mailSVO.setCustEmail(ordDetail.getCstEmail());
			        mailSVO.setCustName(ordDetail.getCstNm());

			        MypageOrderDetailSVO dlvSvo = new MypageOrderDetailSVO();
			        dlvSvo.setOrdId(svo.getClaimOrdId());
			        dlvSvo.setCstDlvAddrId(emailCstDlvAddrId);
			        
			        orderReturnInfo.setOrdId(svo.getClaimOrdId());
			        orderReturnInfo.setClaimDlvList(mypageOrderMapper.selectOrderDlv(dlvSvo));
			        orderReturnInfo.setProductList(orderReturnPrdList);
			        orderReturnInfo.setRefundInfo(refundInfo);
			        orderReturnInfo.setOrderType(ordDetail.getOrderType());

			        mailSVO.setData(orderReturnInfo);
			        
			        mailService.sendMail(mailSVO);
		        } catch (Exception e) {
		            LOG.error("SEND EMAIL ERROR : {}", e.getMessage());
		        }

		        try {
		        	 //SMS 또는 알림톡
			        SMSSendSVO<MypageOrderRVO> smsSVO = new SMSSendSVO<>();
			        smsSVO.setInstprId(svo.getInstprId());
			        smsSVO.setMdfprId(svo.getInstprId());
			        smsSVO.setCustId(svo.getCstId());
			        smsSVO.setCustPhoneNum(svo.getCstPhone());
			        smsSVO.setData(orderReturnInfo);
			        smsSVO.setSmsKnd("order_return");
			        messageService.sendSms(smsSVO);
		        } catch (Exception e) {
		            LOG.error("SEND SMS ERROR : {}", e.getMessage());
		        }
		    }
		});
		
		return true;
	}

	/**
	 * 상담수정 처리
	 *
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageOrderService#setOrderCancel(com.kth.nkshop.emtc.domain.cst.mypage.MypageOrderClaimSVO)
	 */
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public boolean setCounselModify(MypageOrderClaimSVO svo) throws RestException {
		// 클레임 상품 목록
		List<MypageOrderClaimProductSVO> cnlPrdList = svo.getProductList();

		// 시스템ID set
		if ("005".equals(svo.getMdaTpCd())) {
			CommonUtil.setMcSystemId(svo);
		} else {
			CommonUtil.setEcSystemId(svo);
		}

		for (MypageOrderClaimProductSVO cnlPrd : cnlPrdList) {
			cnlPrd.setInstprId(svo.getInstprId());
			// ORD_ORD_BSC_D[주문기본상세] 원주문 주문기본상세 update
			mypageOrderMapper.updateCounselModify(cnlPrd);
		}

		return true;
	}

	/**
	 * 상담취소 처리
	 *
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageOrderService#setOrderCancel(com.kth.nkshop.emtc.domain.cst.mypage.MypageOrderClaimSVO)
	 */
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public boolean setCounselCancel(MypageOrderClaimSVO svo) throws RestException {
		// 클레임 상품 목록
		List<MypageOrderClaimProductSVO> cnlPrdList = svo.getProductList();

		// 주문 정보
		MypageOrderDetailSVO orderDetailSvo = new MypageOrderDetailSVO();
		orderDetailSvo.setCstId(svo.getCstId());
		orderDetailSvo.setOrdId(svo.getOrdId());
		MypageOrderRVO orderDetail = mypageOrderMapper.selectOrderDetail(orderDetailSvo);

		List<MypageOrderProductRVO> ordPrdList = mypageOrderMapper.selectOrderProduct(orderDetailSvo);

		// 접수방법구분코드
		String acpWayTpCd = "";

		// 시스템ID set
		if ("005".equals(svo.getMdaTpCd())) {
			CommonUtil.setMcSystemId(svo);
			acpWayTpCd = "03";
		} else {
			CommonUtil.setEcSystemId(svo);
			acpWayTpCd = "04";
		}

		List<MypageOrderProductRVO> prdList = new ArrayList<>();

		for (MypageOrderProductRVO ordPrd : ordPrdList) {

			for (MypageOrderClaimProductSVO cnlPrd : cnlPrdList) {

				if (cnlPrd.getOrdId().equals(ordPrd.getOrdId()) && cnlPrd.getOrdSeq().equals(ordPrd.getOrdSeq()) && ordPrd.getRmQty() > 0) {
					cnlPrd.setInstprId(svo.getInstprId());
					cnlPrd.setOrdClsfCd("10"); // 주문유형코드 "10:일반주문"
					cnlPrd.setOrdStsCd("90"); // 주문상태코드 "90:취소"
					cnlPrd.setCnlAmt(BigDecimal.ZERO);
					cnlPrd.setCnlDsnAmt(BigDecimal.ZERO);
					cnlPrd.setAcpWayTpCd(acpWayTpCd);

					cnlPrd.setOrdCnlSeq(mypageOrderMapper.selectOrdCnlSeq(cnlPrd));

					// ORD_ORD_CNL_H[주문취소이력] insert
					mypageOrderMapper.insertOrderCancelHistory(cnlPrd);

					// ORD_ORD_BSC_D[주문기본상세] 원주문 주문기본상세 update
					mypageOrderMapper.updateOrderBaseDetail(cnlPrd);

					// ORD_ORD_PAY_D[주문결제상세] 원주문 주문결제상세 update
					mypageOrderMapper.updateOrderPayDetail(cnlPrd);

					// ORD_ORD_PRD_D[주문상품상세] 취소수량 update
					mypageOrderMapper.updateOrderProductDetail(cnlPrd);

					cnlPrd.setOrdStockHngTpCd("130");

					// ORD_ORD_STOCK_D[주문재고상세] 취소수량 insert
					mypageOrderMapper.insertOrderStockDetail(cnlPrd);

					MypageOrderProductRVO prd = new MypageOrderProductRVO();
					BeanUtils.copyProperties(cnlPrd, prd);
					prd.setOrdStsCdNm("상담취소");
					prdList.add(prd);
				}
			}
		}

		if (prdList.size() == 0) {
			throw new RestException(HttpStatus.BAD_REQUEST, "상담취소 불가 상태");
		}

		// 메일발송 - 주문 정보
		MypageOrderRVO orderCancelInfo = new MypageOrderRVO();
		// 메일발송 - 환불 정보
		MypageOrderRefundRVO refundInfo = new MypageOrderRefundRVO();

		refundInfo.setOrdAmt(BigDecimal.ZERO);
		refundInfo.setTotalRmAmt(BigDecimal.ZERO);
		refundInfo.setTotalDlvfAmt(BigDecimal.ZERO);

		try {
			//메일발송 취소완료 : 011
			MailSVO<MypageOrderRVO> mailSVO = new MailSVO<MypageOrderRVO>();
			mailSVO.setMailKnd("011");
			mailSVO.setStaticInfo(svo.getMailStaticVO());

	        mailSVO.setCustId(svo.getCstId());
	        mailSVO.setCustEmail(StringUtil.isNotEmpty(svo.getCstEmail())?svo.getCstEmail():orderDetail.getCstEmail());
	        mailSVO.setCustName(StringUtil.isNotEmpty(svo.getCstNm())?svo.getCstNm():orderDetail.getCstNm());

	        orderCancelInfo.setOrdType("03");
	        orderCancelInfo.setOrdId(svo.getOrdId());
	        orderCancelInfo.setProductList(prdList);
	        orderCancelInfo.setRefundInfo(refundInfo);

	        mailSVO.setData(orderCancelInfo);

			mailService.sendMail(mailSVO);
		}catch(Exception e) {
	    	LOG.error("SEND EMAIL ERROR : {}", e.getMessage());
	    }

		try {
	        //SMS 또는 알림톡
	        SMSSendSVO<MypageOrderRVO> smsSVO = new SMSSendSVO<>();
	        smsSVO.setInstprId(svo.getInstprId());
	        smsSVO.setMdfprId(svo.getInstprId());
	        smsSVO.setCustId(svo.getCstId());
	        smsSVO.setCustPhoneNum(StringUtil.isNotEmpty(svo.getCstPhone())?svo.getCstPhone():orderDetail.getCstPhoneNo());
	        smsSVO.setData(orderCancelInfo);
	        smsSVO.setSmsKnd("order_counsel_cancel");
	        messageService.sendSms(smsSVO);
	    }catch(Exception e) {
	    	LOG.error("SEND SMS ERROR : {}", e.getMessage());
	    }

		return true;
	}

	/**
	 * e쿠폰 반품신청 처리
	 *
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageOrderService#setOrderEcpnReturn(com.kth.nkshop.emtc.domain.cst.mypage.MypageOrderClaimSVO)
	 */

	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public RestResponse<?> setOrderEcpnReturn(MypageOrderClaimSVO svo) throws RestException {
		
		if(StringUtil.isNotEmpty(svo.getEncodeAcnNo())){
			svo.setAcnNo(cipher.decrypt(svo.getEncodeAcnNo()));
		}

		RestResponse<?> restResponse = new RestResponse<>();
		EcouponCancelSVO ecouponCancelSVO = new EcouponCancelSVO();

		// 주문 상품 목록
		MypageOrderDetailSVO detailSvo = new MypageOrderDetailSVO();
		detailSvo.setOrdId(svo.getOrdId());
		detailSvo.setSchOrdType("02");
		detailSvo.setPayStsCd("20");

		//조회주문유형코드 리스트
		List<String> arrOrdTypee = new ArrayList<>();
		arrOrdTypee.add("02");
		detailSvo.setArrOrdType(arrOrdTypee);

		List<MypageOrderProductRVO> prdRvos = mypageOrderMapper.selectOrderProduct(detailSvo);
		// 주문 결제상세 목록
		List<MypageOrderPayRVO> payList = mypageOrderMapper.selectOrderPay(detailSvo);
		// 결제취소 목록
		List<MypageOrderPayRVO> cnlPayList = new ArrayList<MypageOrderPayRVO>();

		// 메일발송 - 주문 정보
		MypageOrderRVO orderCancelInfo = new MypageOrderRVO();
		// 메일발송 - 상품 목록
		List<MypageOrderProductRVO> orderCancelPrdList = new ArrayList<MypageOrderProductRVO>();
		// 메일발송 - 환불 정보
		MypageOrderRefundRVO refundInfo = getOrderRefundAmt(svo);
		// 메일발송 - 결제 취소 목록
		List<OrderPaySVO> payCancelList = new ArrayList<OrderPaySVO>();

		// 반품신청 주문ID
		String claimOrdId = "";
		// 반품신청 주문일련번호
		String claimOrdSeq = "";
		// 반품수량
		BigDecimal cnlQty = BigDecimal.ZERO;
		// 총취소금액
		BigDecimal totalCnlAmt = BigDecimal.ZERO;
		// 처리시스템구분코드
		String hngSysTpCs = "";
		// 접수방법구분코드
		String acpWayTpCd = "";
		// 매출구분코드
		String slsTpCd = "";

		// 시스템ID set
		if ("005".equals(svo.getMdaTpCd())) {
			CommonUtil.setMcSystemId(svo);
			hngSysTpCs = CodeConstants.HNG_SYS_TP_CD_MC;
			acpWayTpCd = "03";
			slsTpCd = "03";
		} else {
			CommonUtil.setEcSystemId(svo);
			hngSysTpCs = CodeConstants.HNG_SYS_TP_CD_EC;
			acpWayTpCd = "04";
			slsTpCd = "02";
		}

		String orderType = null;
		
		// KSHOPSR-11420 pg역환 개발(TV리모컨결제에 대한 방어 처리 추가)
		if (!getEmcCancelPssInfo(payList)) {
			LOG.error("KSHOPSR-11420 pg역환 개발(TV리모컨결제에 대한 방어 처리 추가)");
			throw new RestException(HttpStatus.BAD_REQUEST, "해당 주문은 반품 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
		}

		boolean apnHngCancel = false; //알파포인트 포인트 취소 여부

		// 알파포인트 포인트충전 내역 목록
		Map<String, Object> apnHngMap = new HashMap<String, Object>();
		CustomerRVO customerRVO =  customerMapper.searchDlgCstIdByCstId(svo.getCstId());
		LOG.info("MypageOrderServiceImpl setOrderEcpnReturn customerRVO >>>>>>>>>>>>>>> {}", customerRVO);

		String dlgCstId = customerRVO.getDlgCstId();
		LOG.info("MypageOrderServiceImpl setOrderEcpnReturn dlgCstId >>>>>>>>>>>>>>> {}", dlgCstId);

		apnHngMap.put("cstId", dlgCstId);
		apnHngMap.put("ordId", svo.getOrdId());
		List<GiftiShowApnHngRVO> apnHngList = giftiShowAlphaPointMapper.selectApnHngList(apnHngMap);

		// 알파포인트 취소 성공 시 알파포인트 처리 상세에 저장 할 리스트
		List<GiftiShowApnHngRVO> ordApnHngDList = new ArrayList<GiftiShowApnHngRVO>();

		// e쿠폰 발행취소 성공 리스트
		List<EcouponCancelSVO> ecouponCancelSucessList = new ArrayList<EcouponCancelSVO>();

		// 알파포인트 취소 파라미터
		GiftiShowPointSVO.PointAddCancelParam pointAddCancelParam = new GiftiShowPointSVO.PointAddCancelParam();

		LOG.info("MypageOrderServiceImpl setOrderEcpnReturn apnHngList.size() >>>>>>>>>>>>>>> {}", apnHngList.size());

		if (apnHngList.size() > 0 && "Y".equals(svo.getAlphaPointCancelYn())) {
			int usePssAlphaPnAmt = 0; //사용 가능 알파포인트

			// 알파포인트 사용 가능 알파포인트 조회
			GiftiShowPointRVO resUsePssAlphaPnAmt = giftishowAlphaPointApiService.getUsePssAlphaPnAmt(svo.getCstId());
//			GiftiShowPointRVO rvo = new GiftiShowPointRVO();
//			rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

			if("0000".equals(resUsePssAlphaPnAmt.getResCode())) {
				if (resUsePssAlphaPnAmt.getBalancePoint() != null && !resUsePssAlphaPnAmt.getBalancePoint().isEmpty()) {
					usePssAlphaPnAmt = Integer.parseInt(resUsePssAlphaPnAmt.getBalancePoint());
				} else {
					usePssAlphaPnAmt = 0;
				}
			}

			LOG.info("MypageOrderServiceImpl setOrderEcpnReturn usePssAlphaPnAmt >>>>>>>>>>>>>>> {}", usePssAlphaPnAmt);

			if(usePssAlphaPnAmt > 0){
				//포인트 이력 조회
				//구매일로 부터 30일 이내만 취소가 가능하기 때문에 30일 이내 리스트만 조회
				LocalDate today = LocalDate.now();
				LocalDate before30Days = today.minusDays(30);
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");

				GiftiShowPointSVO.PointHistoryParam pointHistoryParam = new GiftiShowPointSVO.PointHistoryParam();
				pointHistoryParam.setUser_id(svo.getCstId());
				pointHistoryParam.setStart_dt(before30Days.format(formatter));
				pointHistoryParam.setEnd_dt(today.format(formatter));

				List<GiftiShowPointRVO.GSPointListVo> alphaPnHistoryList = null;
				GiftiShowPointRVO resHistoryList = giftishowAlphaPointApiService.getAlphaPnHistoryList(pointHistoryParam);
//				rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

				if("0000".equals(resHistoryList.getResCode())) {
					resHistoryList.setSuccess(true);
					alphaPnHistoryList = resHistoryList.getPointList();
				}

				if(alphaPnHistoryList != null){
					for (GiftiShowPointRVO.GSPointListVo gSPointListVo : alphaPnHistoryList) {
						//주문ID와 LOGID로 체크
						if(svo.getOrdId().equals(gSPointListVo.getRequestInfo1()) && apnHngList.get(0).getLogId().equals(gSPointListVo.getLogIdx())){
							//ActionType == 01 and ActionTypeDetail == 02
							//포인트 금액 == 잔여 금액
							if("01".equals(gSPointListVo.getActionType()) && "02".equals(gSPointListVo.getActionTypeDetail()) && gSPointListVo.getRemainAmount().equals(gSPointListVo.getPointValue())){
								apnHngCancel = true;
								break;
							}
						}
					}
				}else{
					LOG.error("포인트 취소 클릭 시 포인트 취소 오류 alphaPnHistoryList null");
					throw new RestException(HttpStatus.BAD_REQUEST, "해당 알파포인트를 취소 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
				}
			}else{
				LOG.error("포인트 취소 클릭 시 포인트 취소 오류 usePssAlphaPnAmt 0");
				throw new RestException(HttpStatus.BAD_REQUEST, "해당 알파포인트를 취소 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
			}

			// 검증했는데도 true가 아니면 에러
			if(!apnHngCancel){
				LOG.error("포인트 취소 클릭 시 포인트 취소 오류 검증했는데도 true가 아니면 에러");
				throw new RestException(HttpStatus.BAD_REQUEST, "해당 알파포인트를 취소 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
			}
		}

		LOG.info("MypageOrderServiceImpl setOrderEcpnReturn apnHngCancel >>>>>>>>>>>>>>> {}", apnHngCancel);
		LOG.info("MypageOrderServiceImpl setOrderEcpnReturn svo.getProductList() >>>>>>>>>>>>>>> {}", svo.getProductList());
		LOG.info("MypageOrderServiceImpl setOrderEcpnReturn prdRvos >>>>>>>>>>>>>>> {}", prdRvos);

		// 취소가능 여부 조회( 1건 이라도 취소 불가능이면 핀폐기 시키면 안되기 때문에)
		int cancelCnt = 0;

		if(!apnHngCancel){ // 알파포인트 충전 취소가 아닐 때만 체크
			
			// 기프티쇼상품마스터 테이블에서 취소가능 여부 조회
			String prdId = svo.getProductList().get(0).getPrdId();
			Map<String, Object> emcGftsPrdMMap = mypageClaimMapper.selectEmcGftsPrdM(prdId);
			LOG.info("emcGftsPrdMMap >>>>>>>>>>>>>>> {}", emcGftsPrdMMap);

			// 취소가능여부가 Y인 경우에만 취소 (기존 주문건에 대해서 기프티쇼상품마스터 테이블에 없는 경우는 취소가능해야함)
			if(emcGftsPrdMMap != null && !"Y".equals(emcGftsPrdMMap.getOrDefault("CNL_PSS_YN", ""))){
				throw new RestException(HttpStatus.BAD_REQUEST, "해당 주문은 취소 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
			}

			for (MypageOrderClaimProductSVO cnlPrd : svo.getProductList()) {
				EcouponCancelSVO cancelSVO = new EcouponCancelSVO();

				cancelSVO.setTrId(cnlPrd.getTrId());
				LOG.info("MypageOrderServiceImpl setOrderEcpnReturn cnlPrd.getTrId() >>>>>>>>>>>>>>> {}", cnlPrd.getTrId());

				ApiCouponStatusResponse apiCouponStatusResponse = null;
				apiCouponStatusResponse = giftiShowGiftBoxService.apiCouponStatus(cancelSVO);
				LOG.info("MypageOrderServiceImpl setOrderEcpnReturn apiCouponStatusResponse >>>>>>>>>>>>>>> {}", apiCouponStatusResponse);

				if("0".equals(apiCouponStatusResponse.getResult().getStatusCode())){
					cancelCnt++;
				}else{
					LOG.info("giftiShowGiftBoxService.apiCouponStatus >>>>>> {} : {}", apiCouponStatusResponse.getResult().getStatusCode(), apiCouponStatusResponse.getResult().getStatusText());
					throw new RestException(HttpStatus.BAD_REQUEST, "해당 주문은 취소 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
				}
			}

			LOG.info("MypageOrderServiceImpl setOrderEcpnReturn cancelCnt >>>>>>>>>>>>>>> {}", cancelCnt);
			LOG.info("MypageOrderServiceImpl setOrderEcpnReturn svo.getProductList().size() >>>>>>>>>>>>>>> {}", svo.getProductList().size());
			if(cancelCnt != svo.getProductList().size()){
				throw new RestException(HttpStatus.BAD_REQUEST, "해당 주문은 취소 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
			}
		}

		for (MypageOrderClaimProductSVO cnlPrd : svo.getProductList()) {
			for (MypageOrderProductRVO prd : prdRvos) {
				LOG.info("MypageOrderServiceImpl setOrderEcpnReturn prd >>>>>>>>>>>>>>> {}", prd);

				if (cnlPrd.getOrdId().equals(prd.getOrdId()) && cnlPrd.getOrdSeq().equals(prd.getOrdSeq())) {
					// KSHOPSR-11285 pg역환 개발 (이니시스, KCP 취소/교환/환불 불가 처리) --> 비교로직에 주문번호가 없어서 추가
					if(!apnHngCancel && (prd.getEcpnRtnPssYn() == null || CodeConstants.YN_N.equals(prd.getEcpnRtnPssYn()))) {
						throw new RestException(HttpStatus.BAD_REQUEST, "해당 E-쿠폰 주문은 반품 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
					}

					// 알파포인트 취소 가능 여부
					if(apnHngCancel && (prd.getApnRtnPssYn() == null || CodeConstants.YN_N.equals(prd.getApnRtnPssYn()))) {
						LOG.error("포인트 취소 클릭 시 포인트 취소 오류 알파포인트 취소 가능 여부");
						throw new RestException(HttpStatus.BAD_REQUEST, "해당 알파포인트를 취소 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
					}
					
					// KSHOPSR-19053 주문취소 신청 페이지 마스킹 적용 - 마스킹채로 전화번호가 올라온경우 조회된 전화번호로 교체 
					if (cnlPrd.getMblTelno() != null && cnlPrd.getMblTelno().contains("*")) {
						cnlPrd.setMblTelno(prd.getEcpnMblTelno());
					}
					
					if(apnHngCancel){
						for (GiftiShowApnHngRVO apnHngRVO : apnHngList) {
							LOG.info("MypageOrderServiceImpl setOrderEcpnReturn apnHngRVO >>>>>>>>>>>>>>> {}", apnHngRVO);
							LOG.info("MypageOrderServiceImpl setOrderEcpnReturn prd.getEcpnPinNo() >>>>>>>>>>>>>>> {}", prd.getEcpnPinNo());
							LOG.info("MypageOrderServiceImpl setOrderEcpnReturn apnHngRVO.getEcpnPinNo() >>>>>>>>>>>>>>> {}", apnHngRVO.getEcpnPinNo());
							if (prd.getEcpnPinNo().equals(apnHngRVO.getEcpnPinNo())) {
								// 알파포인트 상품권 전환 취소
								GiftiShowPOSBalanceCheckerSVO giftiShowPOSBalanceCheckerSVO = new GiftiShowPOSBalanceCheckerSVO();
								giftiShowPOSBalanceCheckerSVO.setPos_fun_type("03");
								giftiShowPOSBalanceCheckerSVO.setReceiver_chk_type("2");
								giftiShowPOSBalanceCheckerSVO.setNum_input_type("1");
								giftiShowPOSBalanceCheckerSVO.setPin_no(apnHngRVO.getEcpnPinNo());
								giftiShowPOSBalanceCheckerSVO.setRequest_amount(apnHngRVO.getVchrAmt());
								giftiShowPOSBalanceCheckerSVO.setCstId(svo.getCstId());
								giftiShowPOSBalanceCheckerSVO.setLoggingApiExeTpVal("FO_PAY2PNT");
								giftiShowPOSBalanceCheckerSVO.setApprovement_no(apnHngRVO.getTrstIdVal());
								giftiShowPOSBalanceCheckerSVO.setOrdId(svo.getOrdId());
								giftiShowPOSBalanceCheckerSVO.setPrdId(apnHngRVO.getPrdId());

								RestResponse<?> giftishowResponse = new RestResponse<>();

								try {
									giftishowResponse = giftishowAlphaPointApiService.blanceCheckerReturnRest(giftiShowPOSBalanceCheckerSVO);

									GiftiShowPOSBalanceCheckerRVO giftiShowPOSBalanceCheckerRVO = new GiftiShowPOSBalanceCheckerRVO();
									giftiShowPOSBalanceCheckerRVO = objectMapper.convertValue(giftishowResponse.getData(), GiftiShowPOSBalanceCheckerRVO.class);

									LOG.info("MypageOrderServiceImpl setOrderEcpnReturn giftiShowPOSBalanceCheckerRVO >>>>>>>>>>>>>>> {}", giftiShowPOSBalanceCheckerRVO);

									if(giftiShowPOSBalanceCheckerRVO != null) {
										if("0000".equals(giftiShowPOSBalanceCheckerRVO.getResCode())){
											GiftiShowApnHngRVO giftiShowApnHngRVO = new GiftiShowApnHngRVO();
											giftiShowApnHngRVO.setApnHngSeq(apnHngRVO.getApnHngSeq());
											giftiShowApnHngRVO.setEcpnPinNo(apnHngRVO.getEcpnPinNo());
											giftiShowApnHngRVO.setVchrAmt(apnHngRVO.getVchrAmt());
											giftiShowApnHngRVO.setPrdId(apnHngRVO.getPrdId());
											giftiShowApnHngRVO.setCstId(apnHngRVO.getCstId());
											giftiShowApnHngRVO.setOrdId(apnHngRVO.getOrdId());
											giftiShowApnHngRVO.setTrstIdVal(giftiShowPOSBalanceCheckerRVO.getApprvNo());
											giftiShowApnHngRVO.setResCode(giftiShowPOSBalanceCheckerRVO.getResCode());
											giftiShowApnHngRVO.setResMsg(giftiShowPOSBalanceCheckerRVO.getResMsg());
											giftiShowApnHngRVO.setInstprId(svo.getInstprId());
											giftiShowApnHngRVO.setMdfprId(svo.getMdfprId());

											ordApnHngDList.add(giftiShowApnHngRVO);
										}else{
											LOG.error("포인트 취소 클릭 시 포인트 취소 오류 알파포인트 상품권 전환 취소!");

											//TODO taeyong 임시
											// 주문 에러 로그 추가
											throw new RestException(HttpStatus.BAD_REQUEST, "해당 알파포인트를 취소 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
										}
									}else{
										LOG.error("포인트 취소 클릭 시 포인트 취소 오류 알파포인트 상품권 전환 취소!!");

										//TODO taeyong 임시
										// 주문 에러 로그 추가
										throw new RestException(HttpStatus.BAD_REQUEST, "해당 알파포인트를 취소 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
									}

								} catch (Exception e) {
									LOG.error("포인트 취소 클릭 시 포인트 취소 오류 알파포인트 상품권 전환 취소!!! {}",e.getMessage());

									//TODO taeyong 임시
									// 주문 에러 로그 추가
									throw new RestException(HttpStatus.BAD_REQUEST, "해당 알파포인트를 취소 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
								}
								break;
							}
						}
					}

					orderType = prd.getPresentStsCd();

					cnlPrd.setAcpWayTpCd(acpWayTpCd);

					try {
						// e쿠폰 발행취소
						BeanUtils.copyProperties(cnlPrd, ecouponCancelSVO);
						ecouponCancelSVO.setCstId(svo.getCstId());
						ecouponCancelSVO.setOrdId(svo.getOrdId());
						ecouponCancelSVO.setInstprId(svo.getInstprId());
						ecouponCancelSVO.setMdfprId(svo.getMdfprId());
						if(apnHngCancel){
							ecouponCancelSVO.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_AP);
						}

						//String url = gatewayUrl + "/ecouponOrder/cancelEcoupon";
						//restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(url, ecouponCancelSVO, RestResponse.class, restUtil.getHeader()).getBody();

						LOG.info("MypageOrderServiceImpl setOrderEcpnReturn ecouponCancelSVO >>>>>>>>>>>>>>> {}", ecouponCancelSVO);
						restResponse = ecouponService.cancelEcoupon(ecouponCancelSVO);
						LOG.info("MypageOrderServiceImpl setOrderEcpnReturn restResponse >>>>>>>>>>>>>>> {}", restResponse);
					} catch (ResourceAccessException e) {
						LOG.error("e쿠폰 발행취소 오류 ! {}",e.getMessage());

						// 포인트 취소 클릭 시 포인트 취소 실패시 원복
						if(apnHngCancel){
							giftishowAlphaPointApiService.pointAddCancelFailRestore(ordApnHngDList);
						}

						if (e.getCause() instanceof RestException) {
			            	throw (RestException) e.getCause();
			            } else {
			                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
			            }
			        } catch (Exception e) {
						LOG.error("e쿠폰 발행취소 오류 !! {}",e.getMessage());

						// 포인트 취소 클릭 시 포인트 취소 실패시 원복
						if(apnHngCancel){
							giftishowAlphaPointApiService.pointAddCancelFailRestore(ordApnHngDList);
						}

						throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
			        }

					/* E쿠폰연동로그 저장 */
					SaveECouponLogSVO saveECouponLogSVO = new SaveECouponLogSVO();
					BeanUtils.copyProperties(cnlPrd, saveECouponLogSVO);
					saveECouponLogSVO.setReqsTypeVal("couponCancel");
					if(apnHngCancel){
						saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + alphaPointMdcode + "&tr_id=" + cnlPrd.getTrId());
					}else{
						saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + mdcode + "&tr_id=" + cnlPrd.getTrId());
					}
					saveECouponLogSVO.setHngRslCdVal(restResponse.getResultCode());
					saveECouponLogSVO.setHngRslCnn(restResponse.getResultMessage());
					saveECouponLogSVO.setMblTelno(saveECouponLogSVO.getMblTelno().replaceAll("-", ""));
					saveECouponLogSVO.setInstprId(svo.getInstprId());

					// ORD_ECPN_LINK_L[쿠폰연동로그] insert
					mypageOrderMapper.insertEcpnSendHistory(saveECouponLogSVO);

					// e쿠폰 발행취소 성공시
					if ("200".equals(restResponse.getResultCode())) {
						ecouponCancelSucessList.add(ecouponCancelSVO);

						// 반품신청 주문기본마스터 신규 생성
						if ("".equals(claimOrdId)) {
							claimOrdId = mypageOrderMapper.selectCliamOrdId();
							svo.setClaimOrdId(claimOrdId);

							mypageOrderMapper.insertOrderClaimMaster(svo);
						}

						claimOrdSeq = mypageOrderMapper.selectClaimOrdSeq(claimOrdId);
						cnlQty = BigDecimal.valueOf(cnlPrd.getCnlQty());

						// 반품신청 주문기본상세 신규 생성
						cnlPrd.setClaimOrdId(claimOrdId);
						cnlPrd.setClaimOrdSeq(claimOrdSeq);
						cnlPrd.setOrdClsfCd("30"); // 주문유형코드 "30:반품"
						cnlPrd.setOrdStsCd("10"); // 주문상태코드 "10:접수,50:회수지시,60:회수확정"
						cnlPrd.setRfnTpCd("1");  // KSHOPSR-9115 E-쿠폰 상품 반품/환불 시 주문상세의 환불코드 누락되는 오류 수정
						cnlPrd.setInstprId(svo.getInstprId());

						for (int i = 0; i < cnlQty.intValue(); i++) {
							// ORD_ORD_BSC_D[주문기본상세] 반품신청 insert
							mypageOrderMapper.insertEcpnOrderClaimDetail(cnlPrd);    // E-쿠폰의 경우 반품 시 바로 결제 취소 처리되어 환불일자(RFN_HNG_DTM) 입력이 필요하여 분리 처리

					        // KSHOPSR-1514 E쿠폰 물류프로시저호출시 ORD_ORD_BSC_D.ORD_STS_CD 60으로 update됨
					        // ORD_ORD_BSC_D[주문기본상세] 50:회수지시 update
//							cnlPrd.setOrdStsCd("50"); // 주문상태코드 "10:접수,50:회수지시,60:회수확정"
//							mypageOrderMapper.updateOrderClaimDetail(cnlPrd);
//
//							// ORD_ORD_BSC_D[주문기본상세] 60:회수확정 update
//							cnlPrd.setOrdStsCd("60"); // 주문상태코드 "10:접수,50:회수지시,60:회수확정"
//							mypageOrderMapper.updateOrderClaimDetail(cnlPrd);

							// ORD_ECPN_ORD_D[E쿠폰주문상세] 반품신청 insert
							cnlPrd.setOrdStsCd("60");
							mypageOrderMapper.insertEcpnOrderDetail(cnlPrd);

							// ORD_ECPN_ORD_D[E쿠폰주문상세] 원주문 상태 update
							mypageOrderMapper.updateEcpnOrderDetail(cnlPrd);
						}

						cnlPrd.setCnlQty(cnlQty.intValue());

						// ORD_ORD_BSC_D[주문기본상세] 원주문 주문기본상세 update
						mypageOrderMapper.updateOrderBaseDetail(cnlPrd);

						// ORD_ORD_PRD_D[주문상품상세] 반품접수수량 update
						mypageOrderMapper.updateEcouponOrderProductDetail(cnlPrd);

						cnlPrd.setOrdStockHngTpCd("130");

						// ORD_ORD_STOCK_D[주문재고상세] 취소수량 insert
						mypageOrderMapper.insertOrderStockDetail(cnlPrd);

						// KSHOPSR-1514 E쿠폰 물류데이터 입력 오류 수정
						Map<String, Object> paramMap = new HashMap<String, Object>();
	                    paramMap.put("ORD_CLSF_CD", CodeConstants.ORD_CLSF_30);
	                    paramMap.put("USR_ID", cnlPrd.getInstprId());
	                    paramMap.put("ORD_ID", claimOrdId);

	                    orderPayMapper.exceEcouponInvcStatus(paramMap);

	                    int successCnt = Integer.parseInt(StringUtil.defaultString(paramMap.get("SUCCES_CNT"), "0"));
	                    if (StringUtil.isEmpty(paramMap.get("RESULT_CODE")) || !"00000".equals(paramMap.get("RESULT_CODE")) || successCnt <= 0) {
							LOG.error(">>>물류데이터결과코드:{}, 결과메시지:{}, 결과성공횟수:{}", paramMap.get("RESULT_CODE"), paramMap.get("RESULT_ARGUMENTS"), paramMap.get("SUCCES_CNT"));
	                    	throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "E쿠폰 반품 신청이 실패하였습니다.");
	                    }

						// 고객별 주문실적 집계 프로시져 호출
//						try {
//							SpOrdCstOrdPrstSVO vo = new SpOrdCstOrdPrstSVO();
//							vo.setCstId(svo.getCstId());
//							vo.setOrdId(svo.getOrdId());
//							vo.setOrdSeq(cnlPrd.getOrdSeq());
//							vo.setOrdTyp("3");
//							vo.setSlsTpCd(slsTpCd);
//							vo.setUserId(svo.getInstprId());
//
//							mypageOrderMapper.callSpOrdCstOrdPrstS(vo);
//
//							if (vo.getRCode() != 0) {
//								LOG.info("E쿠폰반품-고객별 주문실적 집계 프로시져 오류 : {}", vo.toString());
//							}
//						}catch(Exception e) {
//					    	LOG.error("E쿠폰반품-고객별 주문실적 집계 프로시져 오류 : {}", e.getMessage());
//					    }

						// 총취소금액
						totalCnlAmt = totalCnlAmt.add(prd.getTotalRmAmt());

						StringBuffer csClsCdVal = new StringBuffer();
						csClsCdVal = csClsCdVal.append(cnlPrd.getCsClsCdValNm());
						if (StringUtils.isNotEmpty(cnlPrd.getCnlRsnDtlCnn())) {
							csClsCdVal = csClsCdVal.append(" - ").append(cnlPrd.getCnlRsnDtlCnn());
						}
						prd.setCsClsCdVal(csClsCdVal.toString());
						prd.setCnlQty(cnlQty.intValue());
						prd.setOrdStsCdNm("반품완료");

						orderCancelPrdList.add(prd);
					} else {
						LOG.error("e쿠폰 발행취소 오류 restResponse.getResultCode() : {}", restResponse.getResultCode());

						// 포인트 취소 클릭 시 포인트 취소 실패시 원복
						if(apnHngCancel){
							giftishowAlphaPointApiService.pointAddCancelFailRestore(ordApnHngDList);
						}

						return restResponse;
					}
				}
			}
		}

		// KSHOPSR-2205 선물하기 인경우 선물하기 매핑 테이블에 주문상태값 UPDATE
		if (StringUtil.isNotEmpty(orderType)) {
			PresentOrderMappingSVO presentOrd = new PresentOrderMappingSVO();
	    	presentOrd.setOrdId(svo.getOrdId());
	    	presentOrd.setGfStsCd(svo.getGfStsCd());
	    	presentOrd.setMdfprId(svo.getInstprId());

			presentOrderMapper.updatePresentOrderInfo(presentOrd);
		}

		if (totalCnlAmt.compareTo(BigDecimal.ZERO) != 0 && cnlQty.compareTo(BigDecimal.ZERO) != 0) {
			Collections.sort(payList, new Comparator<MypageOrderPayRVO>() {
				@Override
				public int compare(MypageOrderPayRVO o1, MypageOrderPayRVO o2) {
					if ("05".equals(o1.getPayMnsCtlId())) {
						return 1;
					}else if ("05".equals(o2.getPayMnsCtlId())) {
						return -1;
					}else if ("18".equals(o1.getPayMnsCtlId())) {
						return 1;
					}else if ("18".equals(o2.getPayMnsCtlId())) {
						return -1;
					}else {
						if (Integer.parseInt(o1.getPayMnsCtlId()) > Integer.parseInt(o2.getPayMnsCtlId())) {
							return 1;
						} else if (Integer.parseInt(o1.getPayMnsCtlId()) < Integer.parseInt(o2.getPayMnsCtlId())) {
							return -1;
						} else {
							return 0;
						}
					}
				}
			});

			LOG.info("===============세금영수증 신청여부  :{}, 환불예정금액 : {}, 계산된 환불 예정금액 : {} ", refundInfo.getTaxInvcYn(), refundInfo.getTotalRmAmt(), totalCnlAmt);

			// 세금계산서 신청한 주문건인경우 환불 예정금액은 함수호출하여 조회
			if ("Y".equals(refundInfo.getTaxInvcYn())) {
				totalCnlAmt = refundInfo.getTotalRmAmt();

				if (refundInfo.getTaxInvcOrderList() != null && refundInfo.getTaxInvcOrderList().size() > 0) {
					for (TaxRVO tax : refundInfo.getTaxInvcOrderList()) {
						if ("05".equals(tax.getPayMnsCtlId())) {
							// 적립금 사용 취소 배부 프로시저 호출
							TaxSVO taxSvo = new TaxSVO();
							taxSvo.setCustId(svo.getCstId());
							taxSvo.setPayId(tax.getPayId());
							taxSvo.setPnAmt(tax.getRfnAmt());
							taxSvo.setPnAmt1(tax.getRfnAmt1());
							taxSvo.setPnAmt2(tax.getRfnAmt2());
							taxSvo.setPnAmt9(tax.getRfnAmt9());

							mypageTaxMapper.callSpCstPnUseCnlDlv(taxSvo);

							if (!"0000".equals(taxSvo.getResultCode())) {
								throw new RestException(taxSvo.getResultCode(), "E쿠폰 적립금 사용취소 배부 오류 :"+taxSvo.getResultMessage());
							}
						}
					}

				}
			}

			LOG.info("MypageOrderServiceImpl setOrderEcpnReturn payList >>>>>>>>>>>>>>> {}", payList);
			// 결제취소
			for (MypageOrderPayRVO pay : payList) {
				if (pay.getPayMnsIdNo() != null) {
					pay.setPayMnsIdNo(cipher.decrypt(pay.getPayMnsIdNo()));
				}
				if ("N".equals(pay.getCnlYn()) && pay.getRfnPssAmt().compareTo(BigDecimal.ZERO) > 0) {
					if (pay.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
						pay.setBlanceAmt(pay.getRfnPssAmt());
						totalCnlAmt = totalCnlAmt.subtract(pay.getRfnPssAmt());
					} else if (pay.getRfnPssAmt().compareTo(totalCnlAmt) > 0 && "Y".equals(pay.getParCnlPssYn())) {
						pay.setBlanceAmt(totalCnlAmt);
						totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
					}
				}

				if (pay.getBlanceAmt() != null && pay.getBlanceAmt().compareTo(BigDecimal.ZERO) != 0) {
					pay.setCncrId(svo.getCstId());
					pay.setInstprId(svo.getInstprId());
					pay.setMdfprId(svo.getInstprId());
					pay.setHngSysTpCd(hngSysTpCs);
					pay.setEcouponYn("Y");    // E-쿠폰 반품에 의한 결제 취소 시 결제취소 사유코드 구분 처리를 위해 추가 2021-11-09 by Andrew Kim / 취소 대상 금액이 있을 경우에만 세팅
					if(apnHngCancel){
						pay.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_AP);
					}
					cnlPayList.add(pay);
				}
			}

			if (cnlPayList.size() > 0 && totalCnlAmt.compareTo(BigDecimal.ZERO) == 0) {
				MypageOrderRefundSVO mypageOrderRefundSVO = null;
				if (!"".equals(svo.getAcnNo()) && !"".equals(svo.getBnId())) {
					mypageOrderRefundSVO = new MypageOrderRefundSVO();
					mypageOrderRefundSVO.setCstId(svo.getCstId());
					mypageOrderRefundSVO.setOrgOrdId(svo.getOrdId());
					mypageOrderRefundSVO.setPayMnsCtlId("52");
					mypageOrderRefundSVO.setCsClsCdVal(svo.getProductList().get(0).getCsClsCdVal());
					mypageOrderRefundSVO.setBnId(svo.getBnId());
					mypageOrderRefundSVO.setRfnAcnNo(cipher.encrypt(svo.getAcnNo()));
					mypageOrderRefundSVO.setInstprId(svo.getInstprId());
					mypageOrderRefundSVO.setMdfprId(svo.getInstprId());
				}

				LOG.info("MypageOrderServiceImpl setOrderEcpnReturn cnlPayList >>>>>>>>>>>>>>> {}", cnlPayList);
				LOG.info("MypageOrderServiceImpl setOrderEcpnReturn mypageOrderRefundSVO >>>>>>>>>>>>>>> {}", mypageOrderRefundSVO);
				payCancelList = mypagePayService.setPayCancel(cnlPayList, mypageOrderRefundSVO);
				LOG.info("MypageOrderServiceImpl setOrderEcpnReturn payCancelList >>>>>>>>>>>>>>> {}", payCancelList);

				// 알파포인트 충전 취소
				if(apnHngCancel){
					try {
						pointAddCancelParam.setUser_id(dlgCstId);
						pointAddCancelParam.setLoggingApiExeTpVal("FO_PNT2PAY");
						pointAddCancelParam.setAction_type("02");
						pointAddCancelParam.setAction_type_detail("03");
						pointAddCancelParam.setMemo("포인트 충전취소");
						pointAddCancelParam.setCancel_amount(apnHngList.get(0).getTotalVchrAmt());
						pointAddCancelParam.setRequest_info1(svo.getOrdId());
						pointAddCancelParam.setRequest_info2("");
						pointAddCancelParam.setLog_idx(apnHngList.get(0).getLogId());
						pointAddCancelParam.setOrdId(svo.getOrdId());
						pointAddCancelParam.setPrdId(apnHngList.get(0).getPrdId());

						LOG.info("MypageOrderServiceImpl setOrderEcpnReturn pointAddCancelParam >>>>>>>>>>>>>>> {}", pointAddCancelParam);

						GiftiShowPointRVO giftiShowPointRVO = new GiftiShowPointRVO();
						RestResponse<GiftiShowPointRVO> pointAddCancelResponse = new RestResponse<>();

						pointAddCancelResponse = giftishowAlphaPointApiService.pointAddCancelReturnRest(pointAddCancelParam, ordApnHngDList);
						LOG.info("MypageOrderServiceImpl setOrderEcpnReturn pointAddCancelResponse >>>>>>>>>>>>>>> {}", pointAddCancelResponse);
						giftiShowPointRVO = objectMapper.convertValue(pointAddCancelResponse.getData(), GiftiShowPointRVO.class);
						LOG.info("MypageOrderServiceImpl setOrderEcpnReturn giftiShowPointRVO >>>>>>>>>>>>>>> {}", giftiShowPointRVO);

						if(giftiShowPointRVO != null) {
							LOG.info("MypageOrderServiceImpl setOrderEcpnReturn giftiShowPointRVO.getResCode() >>>>>>>>>>>>>>> {}", giftiShowPointRVO.getResCode());
							if("0000".equals(giftiShowPointRVO.getResCode())){
								// 알파포인트 취소 성공 여부
								pointAddCancelParam.setPointAddCancelSuecssYn("Y");
							}else{
								LOG.error("포인트 취소 클릭 시 포인트 취소 오류 알파포인트 취소!");

								//TODO taeyong 임시
								// 주문 에러 로그 추가
							}
						}else{
							LOG.error("포인트 취소 클릭 시 포인트 취소 오류 알파포인트 취소!!");

							//TODO taeyong 임시
							// 주문 에러 로그 추가
						}
					} catch (Exception e) {
						LOG.error("포인트 취소 클릭 시 포인트 취소 오류 알파포인트 취소 !!! {}",e.getMessage());

						//TODO taeyong 임시
						// 주문 에러 로그 추가
					}
				}

				/**
				 *  결체취소매체연동(cancelPayCdet)
				 *  해당 업체가 결제 취소 후 결제 취소된 정보를 전달하기 위한 API (E쿠폰에만 해당)
				 */
				if(cnlPayList.size() > 0){
					// 매체연동 호출 (cancelPayCdet)
					this.cancelPayCdet(cnlPayList);
				}

				/**
				 * KT멤버십 프로모션 상품일 경우 KT멤버십포인트 사용취소
				 * */
				if(prdRvos.size() > 0){
					for (MypageOrderClaimProductSVO cnlPrd : svo.getProductList()) {
						for (MypageOrderProductRVO prd : prdRvos) {
							if (cnlPrd.getOrdId().equals(prd.getOrdId()) && cnlPrd.getOrdSeq().equals(prd.getOrdSeq())) {
								this.ktMembersCancelPointUsage(prd);
							}
						}
					}
				}

				// 알파포인트 포인트 취소 알림톡 발송
				if(apnHngCancel){
					String usePssAlphaPnAmt = "0";

					try {
						GiftiShowPointRVO resUsePssAlphaPnAmt = giftishowAlphaPointApiService.getUsePssAlphaPnAmt(svo.getCstId());

						LOG.info("MypageOrderServiceImpl setOrderEcpnReturn resUsePssAlphaPnAmt.getResCode() : {}", resUsePssAlphaPnAmt.getResCode());
						if("0000".equals(resUsePssAlphaPnAmt.getResCode())) {
							if (resUsePssAlphaPnAmt.getBalancePoint() != null && !resUsePssAlphaPnAmt.getBalancePoint().isEmpty()) {
								usePssAlphaPnAmt = resUsePssAlphaPnAmt.getBalancePoint();
							} else {
								usePssAlphaPnAmt = "0";
							}
						}

						LOG.info("MypageOrderServiceImpl setOrderEcpnReturn usePssAlphaPnAmt : {}", usePssAlphaPnAmt);

						orderCancelInfo.setUsePssAlphaPnAmt(usePssAlphaPnAmt);
						orderCancelInfo.setApplyAlphaPnAmt(apnHngList.get(0).getTotalVchrAmt());

						//SMS 또는 알림톡
						SMSSendSVO<MypageOrderRVO> smsSVO = new SMSSendSVO<>();
						smsSVO.setInstprId(svo.getInstprId());
						smsSVO.setMdfprId(svo.getInstprId());
						smsSVO.setCustId(svo.getCstId());
						smsSVO.setCustPhoneNum(svo.getCstPhone());
						smsSVO.setData(orderCancelInfo);
						smsSVO.setCustName(svo.getCstNm());
						smsSVO.setSmsKnd("alpha_point_charge_cancel");
						messageService.sendSms(smsSVO);
					}catch(Exception e) {
						LOG.error("SEND apnHngCancel SMS ERROR : {}", e.getMessage());
					}
				}

				// 알파포인트 포인트 취소가 아닐 때만 발송
				if(!apnHngCancel){
					try {
						//메일발송 E-쿠폰 구매취소 : 012
						MailSVO<MypageOrderRVO> mailSVO = new MailSVO<MypageOrderRVO>();
						mailSVO.setMailKnd("012");
						mailSVO.setStaticInfo(svo.getMailStaticVO());

						mailSVO.setCustId(svo.getCstId());
						mailSVO.setCustEmail(svo.getCstEmail());
						mailSVO.setCustName(svo.getCstNm());

						orderCancelInfo.setOrdId(claimOrdId);
						orderCancelInfo.setProductList(orderCancelPrdList);
						orderCancelInfo.setPayCancelList(payCancelList);
						orderCancelInfo.setRefundInfo(refundInfo);

						mailSVO.setData(orderCancelInfo);

						mailService.sendMail(mailSVO);
					}catch(Exception e) {
						LOG.error("SEND EMAIL ERROR : {}", e.getMessage());
					}

					try {
						//SMS 또는 알림톡
						SMSSendSVO<MypageOrderRVO> smsSVO = new SMSSendSVO<>();
						smsSVO.setInstprId(svo.getInstprId());
						smsSVO.setMdfprId(svo.getInstprId());
						smsSVO.setCustId(svo.getCstId());
						smsSVO.setCustPhoneNum(svo.getCstPhone());
						smsSVO.setData(orderCancelInfo);
						smsSVO.setSmsKnd("order_ecoupon_return");
						messageService.sendSms(smsSVO);
					}catch(Exception e) {
						LOG.error("SEND SMS ERROR : {}", e.getMessage());
					}

					try {
						// 선물하기 주문인경우 수령인에게도 SMS/알림톡 전송
						if (StringUtil.isNotEmpty(orderType)) {
							// 선물하기는 복수배송지 지원안함 (주문자이름, 수령인이름, 수령인 번호)
							for (MypageOrderProductRVO prd : prdRvos) {
								orderCancelInfo.setCstNm(prd.getRcvrNm());
								orderCancelInfo.setCstPhoneNo(prd.getCnselTelno());
								orderCancelInfo.setSndrNm(prd.getSndrNm());
							}

							// 수령인 SMS/알림톡
							SMSSendSVO<MypageOrderRVO> smsPresentSVO = new SMSSendSVO<>();
							smsPresentSVO.setInstprId(svo.getInstprId());
							smsPresentSVO.setMdfprId(svo.getInstprId());
							smsPresentSVO.setCustId(svo.getCstId());
							smsPresentSVO.setData(orderCancelInfo);
							smsPresentSVO.setPresentSendYN("Y");
							smsPresentSVO.setSmsKnd("order_present_cancel_receiver");
							messageService.sendSms(smsPresentSVO);
						} else {
							// KSHOPSR-4552 E쿠폰 일반 주문인경우 수령인에게도 SMS/알림톡 전송
							// 수신자 전화번호 기준으로 중복제거
							List<MypageOrderProductRVO> distinctPrd = orderCancelPrdList.stream()
									.collect(Collectors.toMap(
											MypageOrderProductRVO::getEcpnMblTelno,
											Function.identity(),
											(existion, replacement) -> existion)
									).values().stream().collect(Collectors.toList());
							// 중복제거된 수신자에게 취소 SMS/알림톡 전송
							for (MypageOrderProductRVO prd : distinctPrd) {
								
								orderCancelInfo.setCstNm(prd.getEcpnRcvrNm());
								orderCancelInfo.setCstPhoneNo(prd.getEcpnMblTelno().replaceAll("-",""));
								orderCancelInfo.setSndrNm(prd.getEcpnRcvrNm());

								SMSSendSVO<MypageOrderRVO> smsSVO = new SMSSendSVO<>();
								smsSVO.setInstprId(svo.getInstprId());
								smsSVO.setMdfprId(svo.getInstprId());
								smsSVO.setCustId(svo.getCstId());
								smsSVO.setCustPhoneNum(svo.getCstPhone());
								smsSVO.setData(orderCancelInfo);
								smsSVO.setSmsKnd("order_ecoupon_return_receiver");
								messageService.sendSms(smsSVO);
							}
						}

					}catch(Exception e) {
						LOG.error("SEND SMS ERROR : {}", e.getMessage());
					}
				}
			} else {
				LOG.error("환불 금액이  올바르지 않습니다.!");

				restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
				restResponse.setResultMessage("환불 금액이  올바르지 않습니다.");
			}
		}else {
			LOG.error("환불 금액이  올바르지 않습니다.!!");

			restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
			restResponse.setResultMessage("환불 금액이  올바르지 않습니다.");
		}

		return restResponse;
	}

	/**
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageOrderService#getOrderStatusForUpgrade(com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderStatusSVO)
	 */
	@Override
	public SimpleOrderStatusRVO getOrderStatusForUpgrade(MypageOrderStatusSVO orderSvo) {
		return mypageOrderMapper.selectOrderStatusForUpgrade(orderSvo);
	}

	/**
	 * 비회원 주문조회 로그인
	 *
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageOrderService#getOrderStatusForUpgrade(com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderStatusSVO)
	 */
	@Override
	public MypageOrderRVO getGuestOrder(GuestOrderSVO svo) throws RestException {
		return mypageOrderMapper.selectGuestOrder(svo);
	}

	/**
	 * 주문 영수증 조회
	 *
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageOrderService#getOrderReceipt(com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderCashReceiptSVO)
	 */
	@Override
	public MypageOrderCashReceiptRVO getOrderReceipt(MypageOrderCashReceiptSVO svo) throws RestException {
		MypageOrderCashReceiptRVO rvo = new MypageOrderCashReceiptRVO();

		//svo.setCashRcpIseCnlTpCd("1"); //CASH_RCP_ISE_CNL_TP_CD 정상분

		MypageOrderDetailSVO orderDetailSvo = new MypageOrderDetailSVO();
		orderDetailSvo.setCstId(svo.getCstId());
		orderDetailSvo.setOrdId(svo.getOrdId());
		MypageOrderRVO orderDetailRvo = mypageOrderMapper.selectOrderDetail(orderDetailSvo);
		LOG.info("===== svo : {}", svo);
		BeanUtils.copyProperties(orderDetailRvo, rvo);

		String changeYn = "N"; //현금영수증 변경 가능 여부

		int cashCount = 0; //현금영수증 건
		int receiptCount = 0; //결제건
		int settleCount = 0; //발급상태 정상여부
		BigDecimal allCashReceiptsAmt = BigDecimal.ZERO;
		int cnt = 0;

		List<MypageOrderInfoReceiptRVO> receiptlist = new ArrayList<MypageOrderInfoReceiptRVO>();
		List<MypageOrderInfoReceiptRVO> cashReceiptlist = new ArrayList<MypageOrderInfoReceiptRVO>();
		//네이버페이 현금영수증인지 카드인지 구분
		NaverPayTransSVO naverPayTransSVO = new NaverPayTransSVO();

		String goodsName = mypageOrderMapper.selectOrderReceiptsGoodsName(svo);

		String cardGoodsName = mypageOrderMapper.selectOrderReceiptsCardGoodsName(svo);

		//실결제금액 조회
		MypageOrderInfoReceiptRVO orPrice = mypageOrderMapper.selectReceiptPrice(svo);

		if(orPrice == null){
	    	throw new RestException(HttpStatus.BAD_REQUEST, "결제금액이 존재하지 않습니다");
		}

		List<MypageOrderInfoReceiptRVO> rList = mypageOrderMapper.selectAllOrderReceipts(svo);
		if(rList != null){
			//알파포인트 결제수단 체크
			int alphaMnsCtlCnt = 0;
			for(MypageOrderInfoReceiptRVO or : rList) {
				if("N".equals(or.getCnlYn())) {
				    //무통장, 실시간이체, K뱅크, 알파포인트
					if("18".equals(or.getPayMnsCtlId())) {
						alphaMnsCtlCnt++;
					}
				}
			}

			//현금영수증(E쿠폰주문인경우 조회 안함)
			if (!orderDetailRvo.getOrdType().equals("02")) {
				for(MypageOrderInfoReceiptRVO or : rList) {
					if("N".equals(or.getCnlYn())) {

						LOG.info(">>>>>결제수단:{}", or.getPayMnsCtlId());
					    //k뱅크페이 추가 (NKSHOPEMC-207), 네이버페이 추가
						if("02".equals(or.getPayMnsCtlId()) || "12".equals(or.getPayMnsCtlId()) || "33".equals(or.getPayMnsCtlId())
								|| "34".equals(or.getPayMnsCtlId()) || "18".equals(or.getPayMnsCtlId()) || "38".equals(or.getPayMnsCtlId())
								|| PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK.equals(or.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_TOSS_POINT.equals(or.getPayMnsCtlId())
								|| PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK.equals(or.getPayMnsCtlId()) // 신규결제수단 추가
						) {
							//현금영수증 조회 count(기존 현금영수증 데이터 제외 - 기존은 inicis/kcp 영수증 출력진행)
							int count = mypageOrderMapper.selectCashReceiptCount(svo);
							LOG.info(">>>>>>>>>>count:{}", count);

							// 네이버페이 현금영수증 건 조회 (배치돌고난뒤)
							int batchCount = mypageOrderMapper.selectNaverPayCashBatchCnt(svo);
							LOG.info(">>>>>>>>>>batchCount:{}", batchCount);

							LOG.info(">>>>>count:{}, batchCount:{}", count, batchCount);

							if ((count > 0 && ("02".equals(or.getPayMnsCtlId()) || "12".equals(or.getPayMnsCtlId()) || "33".equals(or.getPayMnsCtlId())
									|| "38".equals(or.getPayMnsCtlId()) || "18".equals(or.getPayMnsCtlId()))) || ("34".equals(or.getPayMnsCtlId()) && batchCount > 0)
									|| PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK.equals(or.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_TOSS_POINT.equals(or.getPayMnsCtlId())
									|| PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK.equals(or.getPayMnsCtlId()) // 신규결제수단 추가
							) {
								List<MypageOrderInfoReceiptRVO> cashList = mypageOrderMapper.selectOrderCashReceipt(svo);

								if(cashList != null){
									for(MypageOrderInfoReceiptRVO r : cashList) {

										//2가지로 결제시 현금영수증 중복 노출 안되게
										if(or.getPayId().equals(r.getPayId()) ) {

										    LOG.info("===== r.getCrypApplNo : {} cipher.decrypt : {}", r.getCrypApplNo(), cipher.decrypt(r.getCrypApplNo()));
											//암호화신청번호 복호화
											r.setCrypApplNo(cipher.decrypt(r.getCrypApplNo()));

											//주문건에 대해서만 list저장
											//if("1".equals(r.getCashRcpIseCnlTpCd())){
												//화면에 맞게 발급상태 처리 설정
												if("0".equals(r.getCashRcpHngStsCd())){ //미처리
													r.setCashRcpHngStsCdNm("발급대기");
												}else if("3".equals(r.getCashRcpHngStsCd())){ //승인오류
													r.setCashRcpHngStsCdNm("발급중");
												}else if("4".equals(r.getCashRcpHngStsCd())){ //전송전취소
													r.setCashRcpHngStsCdNm("발급취소");
												}else if("5".equals(r.getCashRcpHngStsCd())){ //발급완료
													r.setCashRcpHngStsCdNm("발급완료");
													if("0100001234".equals(r.getCrypApplNo()) || "Y".equals(r.getVolunIseCnvSnYn())){
														r.setCashRcpHngStsCdNm("발급완료(자진발급)");
													}
													r.setShowReceiptYn("Y");
												}else{
													settleCount++;
													r.setCashRcpHngStsCdNm("고객센터 문의");
												}

												//화면에 맞게 발급용도 설정
												if("3".equals(r.getCashRcpApplNoTpCd())){ //사업자번호
													r.setCashRcpApplNoTpCd("2");
												}else if("1".equals(r.getCashRcpApplNoTpCd())){ //휴대폰번호
													if("0100001234".equals(r.getCrypApplNo())){//자진발급인경우 CashRcpApplNoTpCd = 3으로
														r.setCashRcpApplNoTpCd("3");
													}else{
														r.setCashRcpApplNoTpCd("1");
													}
												}

												//화면에 맞게 결제수단 설정
												if("02".equals(or.getPayMnsCtlId())){
													if(alphaMnsCtlCnt > 0) {
														r.setPayMnsNm("무통장 입금 외");
													} else {
														r.setPayMnsNm("무통장 입금");
													}
												}else if("12".equals(or.getPayMnsCtlId())){
													if(alphaMnsCtlCnt > 0) {
														r.setPayMnsNm("실시간계좌이체 외");
													} else {
														r.setPayMnsNm("실시간계좌이체");
													}
												}else if("33".equals(or.getPayMnsCtlId())){
													if(alphaMnsCtlCnt > 0) {
														r.setPayMnsNm("K뱅크페이 외");
													} else {
														r.setPayMnsNm("K뱅크페이");
													}
		                                        }else if("34".equals(or.getPayMnsCtlId())){
													r.setPayMnsNm("네이버페이");
												}else if("18".equals(or.getPayMnsCtlId())){
													r.setPayMnsNm("알파포인트");
												}else if(PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK.equals(or.getPayMnsCtlId())){
													r.setPayMnsNm("페이코페이(계좌)");
												}else if(PgConstants.PAY_MNS_CTL_ID_TOSS_POINT.equals(or.getPayMnsCtlId())){
													r.setPayMnsNm("토스페이(계좌)");
												}else if(PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK.equals(or.getPayMnsCtlId())){
													r.setPayMnsNm("카카오페이(계좌)");
												}else if("38".equals(or.getPayMnsCtlId())){
													if(alphaMnsCtlCnt > 0) {
														r.setPayMnsNm("알파페이(계좌) 외");
													} else {
														r.setPayMnsNm("알파페이(계좌)");
													}
												}else{
													r.setPayMnsNm("고객센터 문의");
												}
												r.setPayMnsCtlId(or.getPayMnsCtlId());
												r.setCashRcpOrdMdaTpCd(r.getCashRcpOrdMdaTpCd());
												cashCount++;

												cashReceiptlist.add(r);
											}
										//}
									}
								}else{
									throw new RestException(HttpStatus.BAD_REQUEST, "영수증 내역이 없습니다");
								}
							}
							//2021.05.21 추가 네이버페이 현금 영수증 배치가 안돌았을 경우
							else if(batchCount == 0 && "34".equals(or.getPayMnsCtlId())) {
								LOG.info(">>>>>>>>>>네이버페이 현금영수증 배치 안돌았을때로 들어옴:{}", batchCount);
								naverPayTransSVO.setPaymentId(or.getTrstIdVal());
				            	NaverPayCheckBodyTransRVO naverPayCheckBodyTransRVO = naverPayService.checkResultTrans(naverPayTransSVO);
				            	  if ("Success".equals(naverPayCheckBodyTransRVO.getResultCode())) {
									  // 0보다 크면 현금 영수증 버튼 노출
									  if (naverPayCheckBodyTransRVO.getTotalCashAmount().compareTo(BigDecimal.ZERO) > 0) {

										  List<MypageOrderInfoReceiptRVO> cashList = mypageOrderMapper.selectOrderNaverCashReceipt(svo);


											if(cashList != null){
												for(MypageOrderInfoReceiptRVO r : cashList) {
													LOG.info("orPayId:{}, r.getPayId : {}", or.getPayId(), r.getPayId());

													//2가지로 결제시 현금영수증 중복 노출 안되게
													if(or.getPayId().equals(r.getPayId()) ) {
														 for(MypageOrderInfoReceiptDeliveryFeeRVO deliveryFee :r.getMypageOrderInfoReceiptDeliveryFeeList()) {
															 //KSHOPSR-3744 네이버페이 현금영수증 무료배송비 노출 오류 수정
															 if(deliveryFee.getDlvfAmt() != null) {
																 MypageOrderInfoReceiptRVO mypageOrderInfoReceiptRVO = new MypageOrderInfoReceiptRVO();
																 mypageOrderInfoReceiptRVO.setCrypApplNo(cipher.decrypt(r.getCrypApplNo()));
																 mypageOrderInfoReceiptRVO.setCashRcpHngStsCdNm("발급대기");
																 mypageOrderInfoReceiptRVO.setInstDtm(r.getInstDtm());

														         BigDecimal reqsAmt = deliveryFee.getDlvfAmt()
								                    					.multiply(naverPayCheckBodyTransRVO.getTotalCashAmount())
								                    					.divide(or.getClaimAmt(), 0, BigDecimal.ROUND_HALF_UP);

																 mypageOrderInfoReceiptRVO.setCashRcpReqsAmt(reqsAmt);
																 mypageOrderInfoReceiptRVO.setPrdNm("주문배송비");

																 if("1".equals(r.getCashRcpApplNoTpCd())){ //사업자번호
																	 mypageOrderInfoReceiptRVO.setCashRcpApplNoTpCd("2");
																 }else if("0".equals(r.getCashRcpApplNoTpCd())){ //휴대폰번호
																	 if("0100001234".equals(mypageOrderInfoReceiptRVO.getCrypApplNo())){//자진발급인경우 CashRcpApplNoTpCd = 3으로
																		 mypageOrderInfoReceiptRVO.setCashRcpApplNoTpCd("3");
																	 }else{
																		 mypageOrderInfoReceiptRVO.setCashRcpApplNoTpCd("1");
																	 }
																 }

																 mypageOrderInfoReceiptRVO.setPayMnsNm("네이버페이");
																 mypageOrderInfoReceiptRVO.setPayMnsCtlId(or.getPayMnsCtlId());
																 mypageOrderInfoReceiptRVO.setCashRcpOrdMdaTpCd(r.getCashRcpOrdMdaTpCd());
																 cashCount++;
																 allCashReceiptsAmt = allCashReceiptsAmt.add(reqsAmt);
																 cashReceiptlist.add(mypageOrderInfoReceiptRVO);
															 }
														  }


														  for(MypageOrderInfoReceiptProductRVO product : r.getMypageOrderInfoReceiptProductList()) {
															  cnt++;
															  MypageOrderInfoReceiptRVO mypageOrderInfoReceiptRVO = new MypageOrderInfoReceiptRVO();

															  BigDecimal reqsAmt = product.getCashRcpReqsAmt()
								                    					.multiply(naverPayCheckBodyTransRVO.getTotalCashAmount())
								                    					.divide(or.getClaimAmt(), 0, BigDecimal.ROUND_HALF_UP);

															  LOG.info("reqsAmt:{}", reqsAmt);

															  mypageOrderInfoReceiptRVO.setCashRcpReqsAmt(reqsAmt);
															  mypageOrderInfoReceiptRVO.setPrdNm(product.getPrdNm());

															  mypageOrderInfoReceiptRVO.setCrypApplNo(cipher.decrypt(r.getCrypApplNo()));
															  mypageOrderInfoReceiptRVO.setInstDtm(r.getInstDtm());

															  mypageOrderInfoReceiptRVO.setCashRcpHngStsCdNm("발급대기");

															  if("1".equals(r.getCashRcpApplNoTpCd())){ //사업자번호
																  mypageOrderInfoReceiptRVO.setCashRcpApplNoTpCd("2");
																}else if("0".equals(r.getCashRcpApplNoTpCd())){ //휴대폰번호
																	if("0100001234".equals(mypageOrderInfoReceiptRVO.getCrypApplNo())){//자진발급인경우 CashRcpApplNoTpCd = 3으로
																		mypageOrderInfoReceiptRVO.setCashRcpApplNoTpCd("3");
																	}else{
																		mypageOrderInfoReceiptRVO.setCashRcpApplNoTpCd("1");
																	}
																}

															  mypageOrderInfoReceiptRVO.setPayMnsNm("네이버페이");
															  mypageOrderInfoReceiptRVO.setPayMnsCtlId(or.getPayMnsCtlId());
															  mypageOrderInfoReceiptRVO.setCashRcpOrdMdaTpCd(r.getCashRcpOrdMdaTpCd());
															  cashCount++;
															  allCashReceiptsAmt = allCashReceiptsAmt.add(reqsAmt);

															  LOG.info(">>>> cnt:{}, listSize:{}, allCashReceiptsAmt:{}, naverPayCheckBodyTransRVO.getTotalCashAmount:{}", cnt, r.getMypageOrderInfoReceiptProductList().size(),allCashReceiptsAmt, naverPayCheckBodyTransRVO.getTotalCashAmount());
															  if(r.getMypageOrderInfoReceiptProductList().size() == cnt) {
																  if(allCashReceiptsAmt.compareTo(naverPayCheckBodyTransRVO.getTotalCashAmount()) != 0) {
																	  mypageOrderInfoReceiptRVO.setCashRcpReqsAmt(reqsAmt.add(naverPayCheckBodyTransRVO.getTotalCashAmount().subtract(allCashReceiptsAmt)));
																	  LOG.info("현금영수증 1원 처리 :{}",mypageOrderInfoReceiptRVO.getCashRcpReqsAmt());
																  }
															  }

															  cashReceiptlist.add(mypageOrderInfoReceiptRVO);
														  }



													}

												}
											}else{
												throw new RestException(HttpStatus.BAD_REQUEST, "영수증 내역이 없습니다");
											}


									  }
								  }
							}

							//end



							else{
								//기존현금영수증건
								or.setCashRcpHngStsCdNm("발급완료");

								//화면에 맞게 결제수단 설정
								if("02".equals(or.getPayMnsCtlId())){
									if(alphaMnsCtlCnt > 0) {
										or.setPayMnsNm("무통장 입금 외");
									} else {
										or.setPayMnsNm("무통장 입금");
									}
								}else if("12".equals(or.getPayMnsCtlId())){
									if(alphaMnsCtlCnt > 0) {
										or.setPayMnsNm("실시간계좌이체 외");
									} else {
										or.setPayMnsNm("실시간계좌이체");
									}
								}else if("33".equals(or.getPayMnsCtlId())){
									if(alphaMnsCtlCnt > 0) {
										or.setPayMnsNm("K뱅크페이 외");
									} else {
										or.setPayMnsNm("K뱅크페이");
									}
	                            }else if("34".equals(or.getPayMnsCtlId())){
									or.setPayMnsNm("네이버페이");
								}else if("18".equals(or.getPayMnsCtlId())){
									or.setPayMnsNm("알파포인트");
								}else if(PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK.equals(or.getPayMnsCtlId())){
									or.setPayMnsNm("페이코페이(계좌)");
								}else if(PgConstants.PAY_MNS_CTL_ID_TOSS_POINT.equals(or.getPayMnsCtlId())){
									or.setPayMnsNm("토스페이(계좌)");
								}else if(PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK.equals(or.getPayMnsCtlId())){
									or.setPayMnsNm("카카오페이(계좌)");
								}else if("38".equals(or.getPayMnsCtlId())){
									if(alphaMnsCtlCnt > 0) {
										or.setPayMnsNm("알파페이(계좌) 외");
									} else {
										or.setPayMnsNm("알파페이(계좌)");
									}
	                            }else{
									or.setPayMnsNm("고객센터 문의");
								}

								//환불한 리스트, 적립금 리스트 제외
								if("N".equals(or.getRfnYn()) && !"05".equals(or.getPayMnsCtlId())){
									if(or.getRfnPssAmt().compareTo(BigDecimal.ZERO) > 0){
										or.setCashRcpReqsAmt(or.getRfnPssAmt());//남은 환불금액 노출
									}else{
										or.setCashRcpReqsAmt(or.getPayAmt()); //남은 환불금액이 없는경우 실결제금액 노출
									}

									or.setPrdNm(goodsName); //상품명
									or.setPayMnsCtlId(or.getPayMnsCtlId());
									or.setShowReceiptYn("N");
									or.setCashRcpOrdMdaTpCd(or.getCashRcpOrdMdaTpCd());

									receiptCount++;
									receiptlist.add(or);
								}
							}
						}
					}
				}
			}

			//현금영수증 변경 노출 - 배송완료건수 조회
			int doFlag80Count = mypageOrderMapper.selectDoFlag80(svo);

			//현금영수증 변경 노출 - 현금영수증 발급완료건 조회
			int statusCount = mypageOrderMapper.selectProcYn5(svo);

			//정상분이 있는지 조회 (발급취소는 제외)
			MypageOrderCashReceiptSVO nsvo = new MypageOrderCashReceiptSVO();
			nsvo.setCstId(svo.getCstId());
			nsvo.setOrdId(svo.getOrdId());
			nsvo.setCashRcpIseCnlTpCd("1"); //CASH_RCP_ISE_CNL_TP_CD 정상분
			int noCancelCount = mypageOrderMapper.selectCashReceiptCount(nsvo);

			if(doFlag80Count < 1 && statusCount < 1 && settleCount < 1 && noCancelCount > 0){
				changeYn = "Y";
			}

			//신용카드/휴대폰
			for(MypageOrderInfoReceiptRVO or : rList) {
//				if(("01".equals(or.getPayMnsCtlId()) || "10".equals(or.getPayMnsCtlId()))){
				//KSHOPSR-3078 [EC] 삼성페이/카카오페이 영수증 추가
				if(("01".equals(or.getPayMnsCtlId())) || ("31".equals(or.getPayMnsCtlId())) || ("32".equals(or.getPayMnsCtlId())) || ("35".equals(or.getPayMnsCtlId())) || ("36".equals(or.getPayMnsCtlId())) || "37".equals(or.getPayMnsCtlId())|| "39".equals(or.getPayMnsCtlId())){	//휴대전화 제외
					if("N".equals(or.getCnlYn())) {
						if("01".equals(or.getPayMnsCtlId())){
							or.setPayMnsNm("신용카드");
							or.setPayMnsIdNo(cipher.decrypt(or.getPayMnsIdNo()));
						} else if("31".equals(or.getPayMnsCtlId())) {
							or.setPayMnsNm("카카오페이");
							or.setPayMnsIdNo(cipher.decrypt(or.getPayMnsIdNo()));
						} else if("32".equals(or.getPayMnsCtlId())) {
							or.setPayMnsNm("삼성페이");
							or.setPayMnsIdNo(cipher.decrypt(or.getPayMnsIdNo()));
						}  else if("35".equals(or.getPayMnsCtlId())) {
							or.setPayMnsNm("토스");
							or.setPayMnsIdNo(cipher.decrypt(or.getPayMnsIdNo()));
						} else if("36".equals(or.getPayMnsCtlId())) {
							or.setPayMnsNm("페이코");
							or.setPayMnsIdNo(cipher.decrypt(or.getPayMnsIdNo()));
						} else if("37".equals(or.getPayMnsCtlId())) {
							or.setPayMnsNm("알파페이(카드)");
							or.setPayMnsIdNo(cipher.decrypt(or.getPayMnsIdNo()));
						} else if("39".equals(or.getPayMnsCtlId())) {
							or.setPayMnsNm("앱카드");
							or.setPayMnsIdNo(cipher.decrypt(or.getPayMnsIdNo()));
						}


						//신용카드/휴대폰 결제는 발급완료로 처리
						or.setCashRcpHngStsCdNm("발급완료");

						//환불한 리스트, 적립금 리스트 제외
						if("N".equals(or.getRfnYn()) && !"05".equals(or.getPayMnsCtlId())){
							if(or.getRfnPssAmt().compareTo(BigDecimal.ZERO) > 0){
								or.setCashRcpReqsAmt(or.getRfnPssAmt());//남은 환불금액 노출
							}else{
								or.setCashRcpReqsAmt(or.getPayAmt()); //남은 환불금액이 없는경우 실결제금액 노출
								or.setPayStsCdNm("승인취소");
							}
							if(or.getCsHngPayNo() != null) {
								or.setPrdNm("교환배송비"); //상품명
							}else {
								or.setPrdNm(cardGoodsName); //상품명
							}
							or.setPayMnsCtlId(or.getPayMnsCtlId());
							or.setShowReceiptYn("N");
							or.setCashRcpOrdMdaTpCd(or.getCashRcpOrdMdaTpCd());

							receiptCount++;
							receiptlist.add(or);
						}
					}
				}
			}
		}else{
			throw new RestException(HttpStatus.BAD_REQUEST, "영수증 내역이 없습니다");
		}

		rvo.setReceiptList(receiptlist);
		rvo.setReceiptCount(receiptCount);
		rvo.setCashReceiptList(cashReceiptlist);
		rvo.setCashCount(cashCount);
		rvo.setOrdId(svo.getOrdId());
		rvo.setChangeYn(changeYn);
		LOG.info("===== rvo : {}", rvo);
		return rvo;
	}

	@Override
	public MypageOrderCashReceiptRVO showCashReceipt(MypageOrderCashReceiptSVO svo) throws RestException {
		MypageOrderCashReceiptRVO rvo = new MypageOrderCashReceiptRVO();

		//필수값 체크
		if (StringUtils.isEmpty(svo.getOrdId())
				|| StringUtils.isEmpty(svo.getOrdSeq())
				|| StringUtils.isEmpty(svo.getCashRcpIseCnlTpCd())
				|| StringUtils.isEmpty(svo.getCashRcpIseSeq())) {
			throw new RestException(HttpStatus.BAD_REQUEST, "현금영수증 조회시 필요한  필수 파라미터를 확인해 주세요.");
		}

		//현금영수증 조회
		List<MypageOrderInfoReceiptRVO> rList = mypageOrderMapper.selectPrintCashReceipt(svo);
		List<MypageOrderInfoReceiptRVO> resultList = new ArrayList<>();
		MypageOrderInfoReceiptRVO result = null;

		if("BO".equals(svo.getMediaType())){
			if("1".equals(svo.getCashRcpIseCnlTpCd())){
				result = new MypageOrderInfoReceiptRVO();
				result.setCashRcpIseCnlTpCd("1");
				result.setReceiptNm("승인전표");
				resultList.add(result);
			}else if("2".equals(svo.getCashRcpIseCnlTpCd())){
				result = new MypageOrderInfoReceiptRVO();
				result.setCashRcpIseCnlTpCd("2");
				result.setReceiptNm("취소전표");
				resultList.add(result);
			}
		}else{
			if(rList != null && 0 < rList.size()){
				for(MypageOrderInfoReceiptRVO or : rList){
					//취소전표
					if("2".equals(or.getCashRcpIseCnlTpCd())){
						result = new MypageOrderInfoReceiptRVO();
						result.setCashRcpIseCnlTpCd("2");
						result.setReceiptNm("취소전표");
						resultList.add(result);
					}
				}

				//승인전표는 무조건 노출되어야 함
				result = new MypageOrderInfoReceiptRVO();
				result.setCashRcpIseCnlTpCd("1");
				result.setReceiptNm("승인전표");
				resultList.add(result);
			}
		}

		rvo.setReceiptList(resultList);
		rvo.setReceiptCount(resultList.size());
		rvo.setOrdId(svo.getOrdId());
		rvo.setOrdSeq(svo.getOrdSeq());
		rvo.setCstId(svo.getCstId());
		rvo.setCashRcpIseSeq(svo.getCashRcpIseSeq());

		return rvo;
	}

	public MypageOrderInfoReceiptRVO showDetailCashReceipt(MypageOrderCashReceiptSVO svo) throws RestException{
		MypageOrderInfoReceiptRVO resultMap = new MypageOrderInfoReceiptRVO();

		//필수값 체크
		if (StringUtils.isEmpty(svo.getOrdId())
				|| StringUtils.isEmpty(svo.getOrdSeq())
				|| StringUtils.isEmpty(svo.getCashRcpIseCnlTpCd())
				|| StringUtils.isEmpty(svo.getCashRcpIseSeq())) {
			throw new RestException(HttpStatus.BAD_REQUEST, "현금영수증 조회시 필요한  필수 파라미터를 확인해 주세요.");
		}

		MypageOrderCashReceiptSVO orderReq = new MypageOrderCashReceiptSVO();
		orderReq.setOrdId(svo.getOrdId());
		orderReq.setCstId(svo.getCstId());
		orderReq.setOrdSeq(svo.getOrdSeq());
		orderReq.setCashRcpIseSeq(svo.getCashRcpIseSeq());
		orderReq.setCashRcpIseCnlTpCd(svo.getCashRcpIseCnlTpCd());

		List<MypageOrderInfoReceiptRVO> rList = mypageOrderMapper.selectPrintCashReceipt(orderReq);
		List<MypageOrderInfoReceiptRVO> resultList = new ArrayList<>();

		//주문건 조회
		if("1".equals(svo.getCashRcpIseCnlTpCd())){
			//현금영수증 조회

			int procCount = 0;
			int indexCount = 0;

			if(rList != null && 0 < rList.size()){
				//주문건 조회
				for(MypageOrderInfoReceiptRVO or : rList){
					if("1".equals(or.getCashRcpIseCnlTpCd())){
						or.setCashRcpIseCnlTpCdNm("승인");
						or.setCrypApplNo(cipher.decrypt(or.getCrypApplNo()));

						settingReceipts(or);
						resultList.add(or);

					    procCount ++;
					}
				}
			}

			//주문건 미존재, 취소건에서 주문건 데이터 추출
			if((resultList == null || resultList.size() == 0) && procCount < 1){
				MypageOrderCashReceiptSVO cancelReq = new MypageOrderCashReceiptSVO();
				cancelReq.setOrdId(svo.getOrdId());
				cancelReq.setCstId(svo.getCstId());
				cancelReq.setOrdSeq(svo.getOrdSeq());
				cancelReq.setCashRcpIseSeq(svo.getCashRcpIseSeq());
				cancelReq.setCashRcpIseCnlTpCd("2"); //취소건

				//현금영수증 조회
				List<MypageOrderInfoReceiptRVO> cList = mypageOrderMapper.selectPrintCashReceipt(cancelReq);

				if(cList != null && 0 < cList.size()){
					for(MypageOrderInfoReceiptRVO or : cList){
						//승인건은 무조건 한건만 조회되므로 한건만 처리
						if(indexCount == 0){
							or.setCashRcpIseCnlTpCd("1");
							or.setApvDtm(or.getOrgApvDate());
							or.setApvNo(or.getOrgApvNo());
							or.setReceiptNm("승인전표");
							or.setCashRcpIseCnlTpCdNm("승인");
							or.setCrypApplNo(cipher.decrypt(or.getCrypApplNo()));

							settingReceipts(or);
						    resultList.add(or);

						    indexCount ++;
						}
					}
				}else{
					resultMap.setDatas(resultList);

				    return resultMap;
				}
			}
		}else if("2".equals(svo.getCashRcpIseCnlTpCd())){
			//취소건 조회
			for(MypageOrderInfoReceiptRVO or : rList){
				or.setReceiptNm("취소전표");
				or.setMdfDtm(or.getCnlHngDtm());
				or.setCashRcpIseCnlTpCdNm("취소");
				or.setCrypApplNo(cipher.decrypt(or.getCrypApplNo()));

				settingReceipts(or);
			    resultList.add(or);
			}
		}else{
			resultMap.setDatas(resultList);

		    return resultMap;
		}

		resultMap.setDatas(resultList);

		return resultMap;
	}

	private MypageOrderInfoReceiptRVO settingReceipts(MypageOrderInfoReceiptRVO or){
		//or.setPayMnsNm("현금입금");

		//현금영수증 승인오류시 자진발급으로 노출
		if("1".equals(or.getVolunIseCnvSnYn())){
			or.setCrypApplNo("0100001234");
			or.setCashRcpIseUpurTpCdNm("소득공제용");
		}

		int price = or.getCashRcpReqsAmt().subtract(or.getCashRcpVatAmt()).intValue();

	    char[] questAmtArray = StringUtils.leftPad(String.valueOf(price), 10, ' ').toCharArray();
	    char[] vatAmtArray = StringUtils.leftPad(String.valueOf(or.getCashRcpVatAmt().intValue()), 10, ' ').toCharArray();
	    char[] totalAmtArray = StringUtils.leftPad(String.valueOf(or.getCashRcpReqsAmt().intValue()), 10, ' ').toCharArray();

	    or.setQuestAmtArray(questAmtArray);
	    or.setVatAmtArray(vatAmtArray);
	    or.setTotalAmtArray(totalAmtArray);

	    return or;
	}

	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public boolean modifyCashReceipt(MypageOrderCashReceiptSVO svo) throws RestException {
		boolean returnFlag = false;

		String instprId = "";

		//필수값 체크
		if (StringUtils.isEmpty(svo.getOrdId())) {
			throw new RestException(HttpStatus.BAD_REQUEST, "주문번호를 확인해 주세요.");
		}

		if (StringUtils.isEmpty(svo.getCashReceiptReqeustGb())
				|| (!"1".equals(svo.getCashReceiptReqeustGb()) && !"2".equals(svo.getCashReceiptReqeustGb()) && !"3".equals(svo.getCashReceiptReqeustGb()))) {
			throw new RestException(HttpStatus.BAD_REQUEST, "현금영수증 발급용도를 선택해 주세요.");
		}

		if (!"3".equals(svo.getCashReceiptReqeustGb()) && StringUtils.isEmpty(svo.getCashReceiptReqeustNo())) {
			throw new RestException(HttpStatus.BAD_REQUEST, "현금영수증 신청번호를 입력해 주세요.");
		}
		
		// KSHOPSR-16601 개인정보 마스킹 처리
		// 소득공제가 아닌데 신청번호에 마스킹이 되어있는경우 오류로 return 
		if (StringUtil.isNotEmpty(svo.getCashReceiptReqeustNo()) && svo.getCashReceiptReqeustNo().contains("*")) {
			// 기존 정보 조회 
			String orginPhNum = mypageOrderMapper.selectOrderCashReceiptOne(svo);
						
			if (!"1".equals(svo.getCashReceiptReqeustGb()) || StringUtil.isEmpty(orginPhNum)) {
				throw new RestException(HttpStatus.BAD_REQUEST, "현금영수증 신청번호를 확인해 주세요.");
			}
			
			svo.setCashReceiptReqeustNo(cipher.decrypt(orginPhNum));
		}
		
		// 기존에 발급받은 번호와 동일번호 인경우 return 처리
		MypageOrderInfoReceiptRVO mrvo = new MypageOrderInfoReceiptRVO();
		mrvo.setCstId(svo.getCstId());
		mrvo.setOrdId(svo.getOrdId());
		if("1".equals(svo.getCashReceiptReqeustGb())){
			mrvo.setCashRcpApplNoTpCd("1"); //핸드폰
			mrvo.setCrypApplNo(cipher.encrypt(svo.getCashReceiptReqeustNo()));
		}else if("2".equals(svo.getCashReceiptReqeustGb())){
			mrvo.setCashRcpApplNoTpCd("3"); //사업자번호
			mrvo.setCrypApplNo(cipher.encrypt(svo.getCashReceiptReqeustNo()));
		}else if("3".equals(svo.getCashReceiptReqeustGb())){
			mrvo.setCashRcpApplNoTpCd("1"); //핸드폰
			mrvo.setCrypApplNo(cipher.encrypt("0100001234")); //자진발급
		}
		int equalsCnt = mypageOrderMapper.selectEqualsCashInfo(mrvo);

		if (equalsCnt > 0) {
			throw new RestException(HttpStatus.BAD_REQUEST, "기존에 발급받은 현금영수증 신청번호와 동일번호 입니다.");
		}

		svo.setCashRcpIseCnlTpCd("1"); //주문건

		//배송완료건수 조회
		int doFlag80Count = mypageOrderMapper.selectDoFlag80(svo);
		//현금영수증 발급완료건 조회
		int statusCount = mypageOrderMapper.selectProcYn5(svo);

		if(doFlag80Count > 0 || statusCount > 0){
			throw new RestException(HttpStatus.BAD_REQUEST, "배송완료건이 존재하여 변경이 불가능합니다.");
		}

		//현금영수증 조회(현금영수증 취소후 재발급 처리)
		List<MypageOrderInfoReceiptRVO> receiptlist = new ArrayList<>();
		MypageOrderInfoReceiptRVO cashReceipt = null;
		List<MypageOrderInfoReceiptRVO> rList = mypageOrderMapper.selectOrderCashReceipt(svo);

		if(rList != null && rList.size() > 0){
			for(MypageOrderInfoReceiptRVO r : rList) {
				if("1".equals(r.getCashRcpIseCnlTpCd())){
					cashReceipt = new MypageOrderInfoReceiptRVO();
					BeanUtils.copyProperties(r, cashReceipt);

					if("1".equals(r.getCashRcpIseCnlTpCd())){
						//현금영수증 발급구분(1:소득공제, 2: 지출증빙, 3:미발행)
						if("1".equals(svo.getCashReceiptReqeustGb())){
							cashReceipt.setCashRcpApplNoTpCd("1"); //핸드폰
							cashReceipt.setCrypApplNo(cipher.encrypt(svo.getCashReceiptReqeustNo()));
							cashReceipt.setCashRcpIseUpurTpCd("0");
						}else if("2".equals(svo.getCashReceiptReqeustGb())){
							cashReceipt.setCashRcpApplNoTpCd("3"); //사업자번호
							cashReceipt.setCrypApplNo(cipher.encrypt(svo.getCashReceiptReqeustNo()));
							cashReceipt.setCashRcpIseUpurTpCd("1");
						}else if("3".equals(svo.getCashReceiptReqeustGb())){
							cashReceipt.setCashRcpApplNoTpCd("1"); //핸드폰
							cashReceipt.setCrypApplNo(cipher.encrypt("0100001234")); //자진발급
							cashReceipt.setCashRcpIseUpurTpCd("0");
						}

						CommonUtil.setEcSystemId(cashReceipt);

						instprId = cashReceipt.getInstprId();
					}

					receiptlist.add(cashReceipt);
				}
			}


			//기존 발급 받은 현금영수증 취소 처리
			// instprId 값이 없을 경우 처리 제외 2021-07-08 by Andrew Kim
			boolean result = false;
			if(null != instprId && !"".equals(instprId) && 0 < instprId.length()) {
				MypageOrderInfoReceiptRVO paramMap = new MypageOrderInfoReceiptRVO();
				paramMap.setOrdId(svo.getOrdId());
				paramMap.setCstId(svo.getCstId());
				paramMap.setInstprId(instprId);
				paramMap.setCashRcpIseCnlTpCd("2"); //현금영수증발급취소구분[CASH_RCP_ISE_CNL_TP_CD] 1:정상분,2:취소분
				paramMap.setCashRcpHngStsCd("4"); //현금영수증처리상태[CASH_RCP_HNG_STS_CD] 0:미처리, 1:전송대기, 2:응답대기중, 3:승인오류, 4:전송전취소, 5:전송/발급완료
				paramMap.setCashRcpCnlRsnTpCd("3"); //현금영수증취소사유구분코드[CASH_RCP_CNL_RSN_TP_CD] 1:거래취소, 2:오류발급, 3:기타
				int rowCnt = mypageOrderMapper.updateInfoCashReceipt(paramMap);

				if(rowCnt > 0){
					result = true;
				}
			} else {
				throw new RestException(HttpStatus.BAD_REQUEST, "현금영수증 변경 실패");
			}

			if(result) {
				//현금영수증 재발급
				if(insertCashReceipts(receiptlist)) {
					returnFlag = true;
				}else{
					throw new RestException(HttpStatus.BAD_REQUEST, "현금영수증 변경 실패");
				}
			} else {
				throw new RestException(HttpStatus.BAD_REQUEST, "현금영수증 변경 실패");
			}
		} else {
			// 기존 현금영수증 테이블에 정보가 없고 네이버페이 현금영수증 발급 대상 테이블에만 정보가 있을 경우 네이버페이 현금영수증 변경 불가 안내 처리 추가 2021-07-19 by Andrew Kim
			int naverCount = 0;
			naverCount = mypageOrderMapper.selectNaverCashReceiptCount(svo);

			if(0 < naverCount) {
				// 네이버페이 현금영수증 발급 대상 테이블에만 정보가 있을 경우 현금영수증 변경 불가 안내 처리
				throw new RestException(HttpStatus.BAD_REQUEST, "네이버페이는 현재 현금영수증 변경이 불가능합니다.");
			} else {
				throw new RestException(HttpStatus.BAD_REQUEST, "현금영수증 변경 실패");
			}
		}

		return returnFlag;
	}

	/**
	 * 현금영수증 취소 처리
	 * @param List<MypageOrderInfoReceiptRVO>
	 * @return
	 */
	public boolean cancelCashReceipts(String ordId, String cstId, String instprId, String cashRcpHngStsCd, String cashRcpCnlRsnTpCd) throws RestException{
		if (StringUtils.isEmpty(ordId) || StringUtils.isEmpty(cstId) || StringUtils.isEmpty(instprId)
				|| StringUtils.isEmpty(cashRcpHngStsCd) || StringUtils.isEmpty(cashRcpCnlRsnTpCd)) {
			throw new RestException(HttpStatus.BAD_REQUEST, "전달인자를 확인해 주세요. 전달인자는 모두 필수 입니다.");
		}

		MypageOrderInfoReceiptRVO paramMap = new MypageOrderInfoReceiptRVO();
		int rowCnt = 0;

		try {
			paramMap.setOrdId(ordId);
			paramMap.setCstId(cstId);
			paramMap.setInstprId(instprId);
			paramMap.setCashRcpIseCnlTpCd("2"); //현금영수증발급취소구분[CASH_RCP_ISE_CNL_TP_CD] 1:정상분,2:취소분
			paramMap.setCashRcpHngStsCd(cashRcpHngStsCd); //현금영수증처리상태[CASH_RCP_HNG_STS_CD] 0:미처리, 1:전송대기, 2:응답대기중, 3:승인오류, 4:전송전취소, 5:전송/발급완료
			paramMap.setCashRcpCnlRsnTpCd(cashRcpCnlRsnTpCd); //현금영수증취소사유구분코드[CASH_RCP_CNL_RSN_TP_CD] 1:거래취소, 2:오류발급, 3:기타
			rowCnt = mypageOrderMapper.updateCashReceipts(paramMap);

			if(rowCnt < 1){
				return false;
			}

		}catch (Exception e) {
			throw new RestException(HttpStatus.BAD_REQUEST, "현금영수증 취소 처리중 오류가 발생하였습니다.");
		}

		return true;
	}

	/**
	 * 현금영수증 저장
	 * @param List<MypageOrderInfoReceiptRVO>
	 * @return
	 */
	public boolean insertCashReceipts(List<MypageOrderInfoReceiptRVO> receiptlist) throws RestException{
		//DB저장
		if(receiptlist != null){
			int executeCount = 0;
			// 현금영수증
			for(MypageOrderInfoReceiptRVO cr : receiptlist){
				if(!StringUtils.isEmpty(cr.getCrypApplNo()) && ("1".equals(cr.getCashRcpApplNoTpCd()) || "2".equals(cr.getCashRcpApplNoTpCd()) || "3".equals(cr.getCashRcpApplNoTpCd()))) {
					executeCount = executeCount + mypageOrderMapper.insertPayCashReceipts(cr);
				}else{
					throw new RestException(HttpStatus.BAD_REQUEST, "현금영수증 저장시 필수값이 없습니다.");
				}
			}

			if(executeCount == 0) {
				throw new RestException(HttpStatus.BAD_REQUEST, "현금영수증 저장 오류입니다.");
			}else {
				return true;
			}
		}

		return false;
	}

	/**
	 * 현금영수증 결제수단 변경 처리
	 * @param List<MypageOrderPayRVO>
	 * @param PayTransVO
	 * @return
	 */
	public boolean setPayChangeCashReceipts(List<MypageOrderPayRVO> payList, PayTransVO payTransVO, OrderMasterSVO orderMasterSVO) throws RestException{
		boolean returnFlag = false;
		orderLog.info("setPayChangeCashReceipts 현금영수증 재발급 test_Log  payTransVO:{}", payTransVO);

		//현금영수증 조회(현금영수증 취소후 재발급 처리)
		List<MypageOrderInfoReceiptRVO> receiptlist = new ArrayList<>();
		MypageOrderInfoReceiptRVO cashReceipt = null;

		MypageOrderCashReceiptSVO svo = new MypageOrderCashReceiptSVO();
		svo.setCstId(payTransVO.getCstId());
		svo.setOrdId(payTransVO.getOrdId());
		svo.setCashRcpIseCnlTpCd("1"); //주문건
		List<MypageOrderInfoReceiptRVO> rList = mypageOrderMapper.selectOrderCashReceipt(svo);
		
		if(rList != null){
			//기존 발급 받은 현금영수증 취소 처리
			boolean result = cancelCashReceipts(svo.getOrdId(), svo.getCstId(), payTransVO.getInstprId(), "4", "1");

			if (result) {
				if (PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payTransVO.getPayMnsCtlId())) {
					for(MypageOrderInfoReceiptRVO r : rList) {
						if("1".equals(r.getCashRcpIseCnlTpCd())){
							cashReceipt = new MypageOrderInfoReceiptRVO();
							BeanUtils.copyProperties(r, cashReceipt);

							//신규 현금영수증 발급용도 및 번호 설정
							if ("1".equals(payTransVO.getCashRcpApplNoTpCd())) {
								cashReceipt.setCashRcpApplNoTpCd("1"); //핸드폰
								cashReceipt.setCrypApplNo(aes256Cipher.encrypt(payTransVO.getCrypApplNo())); // 핸드폰번호
								cashReceipt.setCashRcpIseUpurTpCd("0"); //소득공제
							} else if ("2".equals(payTransVO.getCashRcpApplNoTpCd())) {
								cashReceipt.setCashRcpApplNoTpCd("3"); //사업자번호
								cashReceipt.setCrypApplNo(aes256Cipher.encrypt(payTransVO.getCrypApplNo()));// 사업자등록번호
								cashReceipt.setCashRcpIseUpurTpCd("1"); //지출증빙
							} else {
								//미발행
								cashReceipt.setCashRcpApplNoTpCd("1"); //핸드폰
								cashReceipt.setCrypApplNo(aes256Cipher.encrypt("0100001234")); //자진발급
								cashReceipt.setCashRcpIseUpurTpCd("0");//소득공제
							}

							cashReceipt.setDealNo(orderMasterSVO.getOrderPaySVO().getTrstIdVal());
							cashReceipt.setPayId(orderMasterSVO.getOrderPaySVO().getPayId());
							cashReceipt.setPgCoId(orderMasterSVO.getOrderPaySVO().getPgCoId());
							cashReceipt.setMid(orderMasterSVO.getOrderPaySVO().getMid());
							cashReceipt.setInstprId(payTransVO.getInstprId());

							receiptlist.add(cashReceipt);
						}
					}

					//현금영수증 재발급
					if (insertCashReceipts(receiptlist)) {
						returnFlag = true;
					}
				}
			}
		}
		
		orderLog.info("setPayChangeCashReceipts 현금영수증 재발급  custId:{}, ordId:{}, 현금영수증 재발급 결과:{}",svo.getCstId(), svo.getOrdId(), returnFlag);
		return returnFlag;
	}

	/**
	 * SR 입력용 데이터 생성
	 * 2020-05-18 by Andrew Kim
	 * @param srmRvo
	 * @param srdRvo
	 * @return
	 */
	public Map<String, Object> getSrInfo(MypageOrderClaimProductSVO cnlPrd, MypageOrderProductRVO ordPrd, String ordMdaTpCd)  throws RestException {
		Map<String, Object> resultMap = new HashMap<String, Object>();
		MypageOrderReturnSrmRVO srmRvo = new MypageOrderReturnSrmRVO();
		MypageOrderReturnSrdRVO srdRvo = new MypageOrderReturnSrdRVO();

		if(null != cnlPrd) {
			String csClsCdVal = cnlPrd.getCsClsCdVal();
			
			srmRvo.setSrLclsId("13");    // TV/EC/MC 고객상담
			srmRvo.setSrMclsId("05");    // EC-반품
			
			if (StringUtil.isNotEmpty(csClsCdVal)) {
				// CS대분류 
				String csLclsId = csClsCdVal.substring(2,4);
				
				switch(csLclsId) {
				    case "12" :
				    	srmRvo.setSrSclsId("20");    // 고객변심
				    	break;
				    case "13" :
				    case "31" :
				    	srmRvo.setSrSclsId("22");    // 상품결함
				    	break;
				    case "32" :
				    case "33" :
				    case "34" :
				    case "35" :
				    	srmRvo.setSrSclsId("25");    // 색상,사이즈,디자인등 불만족
				    	break;
				    case "36" :
				    case "20" :
				    	srmRvo.setSrSclsId("23");    // 배송지연반품
				    	break;
				    default : 
				    	srmRvo.setSrSclsId("20");    // 고객변심
				    	break;
				}
			} else {
				srmRvo.setSrSclsId("20");    // 고객변심
			}

			// SR Master Table 입력용 데이터 생성
			String instprId = "";
			if(ordMdaTpCd.equals("61")) {
				instprId = "EC";
			} else {
				instprId = "MC";
			}

			srmRvo.setCstId(cnlPrd.getCstId());
			srmRvo.setOrdId(cnlPrd.getOrdId());
			srmRvo.setOrdSeq(cnlPrd.getOrdSeq());
			srmRvo.setCstTelNo(cnlPrd.getCnselTelno());
			srmRvo.setCstArTelNo(ordPrd.getCnselIfyTelno());
			srmRvo.setCstTelofTelNo(ordPrd.getCnselTelofTelno());
			srmRvo.setCstEchTelNo(ordPrd.getCnselEchTelno());
			srmRvo.setPrdId(cnlPrd.getPrdId());
			srmRvo.setPrdUntId(ordPrd.getUntPrdId());
			srmRvo.setSrPgsStsCd("100");
			srmRvo.setDlrTnrYn("N");
			srmRvo.setDspSrId(instprId);
			srmRvo.setOrdMdaTpCd(ordMdaTpCd);
			srmRvo.setInstprId(instprId);
			srmRvo.setMdfprId(instprId);

			// SR Detail Table 입력용 데이터 생성
			srdRvo.setSrHngSeq("100");
			srdRvo.setSrHngStsCd("10");
			srdRvo.setSrHngSttCnn("상담신청 내용 : " + cnlPrd.getCnlRsnDtlCnn() + "(반품신청 수량 : " + cnlPrd.getCnlQty() + " / 반품신청 상품코드 : " + cnlPrd.getPrdId() + " / 반품신청 상품일련번호 : " + cnlPrd.getOrdSeq() + ")");
			srdRvo.setSrHngTpcNm("사은품 있는 상품에 대한 반품 요청");
			srdRvo.setCnselTelNo(cnlPrd.getCnselTelno());
			srdRvo.setDspSrId(instprId);
			srdRvo.setInstprId(instprId);
			srdRvo.setMdfprId(instprId);

			resultMap.put("srmRvo", srmRvo);
			resultMap.put("srdRvo", srdRvo);
		} else {
			orderLog.info("getSrInfo - 사은품 있는 상품에 대한 반품 접수 중 오류가 발생되었습니다. - 반품 접수에 필요한 취소 데이터가 없습니다. ");
			throw new RestException(HttpStatus.BAD_REQUEST, "사은품 있는 상품에 대한 반품 접수 중 오류가 발생되었습니다. - 반품 접수에 필요한 취소 데이터가 없습니다.");
		}

		return resultMap;
	}


	@Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean modifyIndvIhrtCuclMark(MypageOrderDetailSVO svo) throws RestException {


        //필수값 체크
        if (StringUtils.isEmpty(svo.getOrdId())) {
            throw new RestException(HttpStatus.BAD_REQUEST, "주문번호를 확인해 주세요.");
        }

        if (StringUtils.isEmpty(svo.getCstId())) {
            throw new RestException(HttpStatus.BAD_REQUEST, "고객번호를 확인해 주세요.");
        }

        if (StringUtils.isEmpty(svo.getIndvIhrtCuclMark())) {
            throw new RestException(HttpStatus.BAD_REQUEST, "통관부호를 확인해 주세요.");
        }

        int rowCnt = 0;

        try {
            rowCnt = mypageOrderMapper.updateIndvIhrtCuclMark(svo);

            if(rowCnt < 1){
                return false;
            }

        }catch (Exception e) {
            throw new RestException(HttpStatus.BAD_REQUEST, "개인통관부호 변경 처리중 오류가 발생하였습니다.");
        }

        return true;
    }

	/**
	 * 주문취소 처리
	 *
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageOrderService#setOrderCancel(com.kth.nkshop.emtc.domain.cst.mypage.MypageOrderClaimSVO)
	 */
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public boolean setGiftOrderCancel(MypageOrderClaimSVO svo) throws RestException {
		MypageOrderDetailSVO dtlSvo = new MypageOrderDetailSVO();
		dtlSvo.setOrdId(svo.getOrdId());
		dtlSvo.setCstId(svo.getCstId());
		dtlSvo.setPayStsCd("20");

		// 주문상세정보 조회
		MypageOrderRVO ordDetail = getOrderDetail(dtlSvo);

		// 처리시스템구분코드
		String hngSysTpCs = "99";

		// 접수방법구분코드
		String acpWayTpCd = "99";

		// 적립금부여이력 기타내용
		String etcCnn = "Batch Order cancel";

		// 시스템ID set
		CommonUtil.setBatchSystemId(svo);


		// 주문 상품 목록
		List<MypageOrderProductRVO> ordPrdList = ordDetail.getProductList();
		// 주문 상품할인 목록
		List<MypageOrderDsnRVO> dsnList = ordDetail.getDsnList();
		// 주문 결제상세 목록
		List<MypageOrderPayRVO> payList = new ArrayList<MypageOrderPayRVO>();
		// 결제취소 목록
		List<MypageOrderPayRVO> cnlPayList = new ArrayList<MypageOrderPayRVO>();
		// 주문 취소 목록
		List<MypageOrderClaimProductSVO> cnlPrdList = new ArrayList<MypageOrderClaimProductSVO>();
		for(MypageOrderProductRVO prod:ordDetail.getProductList()) {
			MypageOrderClaimProductSVO cps = new MypageOrderClaimProductSVO();
			cps.setOrdId(prod.getOrdId());
			cps.setOrdSeq(prod.getOrdSeq());
			cps.setOrdStsCd(prod.getOrdStsCd());
			// gfInclYn
			cps.setPrdId(prod.getPrdId());
			cps.setCstDlvAddrId(prod.getCstDlvAddrId());
			cps.setCnlQty(prod.getOrdQty());
			cps.setCsClsCdVal("201201");

			cnlPrdList.add(cps);
		}
		if(cnlPrdList != null && cnlPrdList.size() > 0) {
			svo.setProductList(cnlPrdList);
		}

		// 네이버페이 취소시 과세/면세 구분하기 위한 상품정보
		List<MypageOrderClaimProductSVO> naverPayCancelPrdList = new ArrayList<MypageOrderClaimProductSVO>();

		// 메일발송 - 주문 정보
		MypageOrderRVO orderCancelInfo = new MypageOrderRVO();
		// 메일발송 - 상품 목록
		List<MypageOrderProductRVO> orderCancelPrdList = new ArrayList<MypageOrderProductRVO>();
		// 메일발송 - 환불 정보
		MypageOrderRefundRVO refundInfo = getOrderRefundAmt(svo);
		// 메일발송 - 결제 취소 목록
		List<OrderPaySVO> payCancelList = new ArrayList<OrderPaySVO>();

		List<OrderCashRcpSVO> orderCashRcpList = new ArrayList<OrderCashRcpSVO>();

		// 출고전취소 주문ID
		String claimOrdId = "";

		// 주문금액
		BigDecimal ordAmt = BigDecimal.ZERO;
		// 차감금액
		BigDecimal cnlAmt = BigDecimal.ZERO;
		// 차감할인금액
		BigDecimal cnlDsnAmt = BigDecimal.ZERO;
		// 총잔여금액
		BigDecimal totalRmAmt = BigDecimal.ZERO;
		// 총취소금액
		BigDecimal totalCnlAmt = BigDecimal.ZERO;
		// 총취소할인금액
		BigDecimal totalCnlDsnAmt = BigDecimal.ZERO;
		// 취소수량
		BigDecimal cnlQty = BigDecimal.ZERO;
		// 잔여수량
		BigDecimal rmQty = BigDecimal.ZERO;
		// 반품배송비
		BigDecimal dlvfAmt = BigDecimal.ZERO;
		// 출고전취소 여부
		boolean dlvBgnCnlFlag = false;

		String goodName = "";
		int goodCnt = 0;
		int totRmQty = 0;
		SimpleDateFormat fm = new SimpleDateFormat("yyyyMMddHHmmss");
		
		// KSHOPSR-11420 pg역환 개발(TV리모컨결제에 대한 방어 처리 추가)
		if (!getEmcCancelPssInfo(ordDetail.getPayList())) {
			throw new RestException(HttpStatus.BAD_REQUEST, "해당 주문은 취소 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
		}

		for (MypageOrderProductRVO ordPrd : ordPrdList) {
			LOG.info(">>>>>>>>>>>>>>>>>>>>ordPrd:{}", ordPrd.toString());
			totRmQty = totRmQty + ordPrd.getRmQty();
			for (MypageOrderClaimProductSVO cnlPrd : cnlPrdList) {
				if (cnlPrd.getOrdSeq().equals(ordPrd.getOrdSeq()) && cnlPrd.getOrdId().equals(ordPrd.getOrdId())) {
					if("".equals(goodName)){
						goodName = ordPrd.getPrdNm();
						if(goodName.getBytes().length > 40){
							goodName = String.format("%s...",goodName.substring(0,13));
						}

						if(cnlPrdList.size() > 1) {
							goodName = String.format("%s 외 %s",goodName,String.valueOf((cnlPrdList.size()-1)));
						}
					}
					goodCnt += cnlPrd.getCnlQty();

					// 취소 가능상태인지 확인
					if ((!"10".equals(ordPrd.getOrdStsCd()) && !"20".equals(ordPrd.getOrdStsCd())
							&& !"25".equals(ordPrd.getOrdStsCd()) && !"30".equals(ordPrd.getOrdStsCd())) || ordPrd.getRmQty() < cnlPrd.getCnlQty()) {
						throw new RestException(HttpStatus.BAD_REQUEST, "취소 불가 상태");
					}

					cnlPrd.setAcpWayTpCd(acpWayTpCd);

					// 출고전취소
					if ("30".equals(ordPrd.getOrdStsCd())) {
						// 출고전취소 여부
						dlvBgnCnlFlag = true;

						//사은품 포함시 고객센터 안내
						if ("Y".equals(ordPrd.getGfInclYn())) {
							throw new RestException(HttpStatus.BAD_REQUEST, "사은품 포함시 출고전취소 불가");
						}

						// 출고전취소 주문기본마스터 신규 생성
						if ("".equals(claimOrdId)) {
							claimOrdId = mypageOrderMapper.selectCliamOrdId();
							svo.setClaimOrdId(claimOrdId);

							mypageOrderMapper.insertOrderClaimMaster(svo);
						}

						// 배송지역구분코드 구하기
						DeliveryFeeSVO dlvfSVO = new DeliveryFeeSVO();

						List<DeliveryFeeProductSVO> productSVOList = new ArrayList<>();

						DeliveryFeeProductSVO dlvfPrdSVO = new DeliveryFeeProductSVO();
						dlvfPrdSVO.setPrdId(cnlPrd.getPrdId());

						productSVOList.add(dlvfPrdSVO);

						dlvfSVO.setCstDlvAddrId(ordPrd.getCstDlvAddrId());
						dlvfSVO.setProductSVOList(productSVOList);

						// KSHOPSR-1162 제주도/도서산간 지역 추가 배송비 미부과
		            	String dlvArTpCd = deliveryFeeMapper.selectDlvArTpCd(dlvfSVO);

		            	if (StringUtil.isEmpty(dlvArTpCd)) {
		            		dlvArTpCd = deliveryFeeMapper.selectRnmDlvArTpCd(dlvfSVO);
		            	}

		            	cnlPrd.setDlvArTpCd(StringUtils.defaultString(dlvArTpCd,"10"));

						// 반품배송비 조회
						cnlPrd.setOrgOrdDtm(fm.format(ordDetail.getOrdDtm()));
						dlvfAmt = mypageOrderMapper.selectRtnDeliveryAmt(cnlPrd);

						// 출고전취소 주문기본상세 신규 생성
						cnlPrd.setClaimOrdId(claimOrdId);
						cnlPrd.setOrdClsfCd("70"); // 주문유형코드 "70:출고전취소"
						cnlPrd.setOrdStsCd("70"); // 주문상태코드 "70:출고전취소접수"
						cnlPrd.setInstprId(svo.getInstprId());

						// 할인정보리스트
						cnlQty = BigDecimal.valueOf(cnlPrd.getCnlQty());
						rmQty = BigDecimal.valueOf(ordPrd.getRmQty());
						totalRmAmt = ordPrd.getTotalRmAmt();

						ordAmt = ordPrd.getOrdAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), BigDecimal.ROUND_UP).multiply(cnlQty);

						for (MypageOrderDsnRVO dsn : dsnList) {
							if (cnlPrd.getOrdSeq().equals(dsn.getOrdSeq()) && ("30".equals(dsn.getOfrClsClsfCd())
									|| "40".equals(dsn.getOfrClsClsfCd()) || "50".equals(dsn.getOfrClsClsfCd())
									|| "70".equals(dsn.getOfrClsClsfCd()) || "80".equals(dsn.getOfrClsClsfCd()))) {
								if ("50".equals(dsn.getOfrClsClsfCd())) {
									if (rmQty.compareTo(cnlQty) == 0) {
										cnlDsnAmt = cnlDsnAmt.add(dsn.getDsnAmt());
									}
								}else {
									cnlDsnAmt = cnlDsnAmt.add(dsn.getDsnAmt().multiply(cnlQty));
								}
							}
						}

						cnlAmt = ordAmt.subtract(cnlDsnAmt);

						cnlPrd.setCnlAmt(cnlAmt);
						cnlPrd.setCnlDsnAmt(cnlDsnAmt);
						cnlPrd.setCstId(svo.getCstId());

						totalCnlAmt = totalCnlAmt.add(cnlAmt);
						totalCnlDsnAmt = totalCnlDsnAmt.add(cnlDsnAmt);

						for (int i = 0; i < cnlQty.intValue(); i++) {
							cnlPrd.setClaimOrdSeq(mypageOrderMapper.selectClaimOrdSeq(claimOrdId));

							// ORD_ORD_BSC_D[주문기본상세] 출고전취소 주문기본상세 insert
							mypageOrderMapper.insertOrderClaimDetail(cnlPrd);

							if (dlvfAmt.compareTo(BigDecimal.ZERO) > 0) {
								cnlPrd.setDlvfOtkClsfCd("30");
								cnlPrd.setDlvfAmt(dlvfAmt.multiply(cnlQty));

								// 매입 유형이 직매입이거나 배송 유형이 직배송/센터배송인 경우 kth 코드로 세팅 추가 2020-04-14 by Andrew Kim
								List<Map<String, Object>> dlrInfo = new ArrayList<Map<String, Object>>();
								String prsClsfCd = "";    // 상품의 매입유형코드 - 00 : 직매입
								String dlvMtdTpCd = "";    // 상품의 배송방식코드 - 2 : 직배송 / 3 : 센터배송

								// 상품의 매입유형코드와 배송방식 구분코드값이 확인되지 않을 경우는 무조건 업체의 협력사 코드 입력
								// 매입유형코드와 배송방식 구분코드가 있을 경우 직매입 또는 직배송/센터배송인 경우에만 kth 코드 입력
								if(null != ordPrd.getPrdId() && !"".equals(ordPrd.getPrdId())) {
									dlrInfo = mypageOrderMapper.getDlrInfo(ordPrd.getPrdId());

									if(null != dlrInfo && 0 < dlrInfo.size()) {
										prsClsfCd = dlrInfo.get(0).get("PRS_CLSF_CD").toString();
										dlvMtdTpCd = dlrInfo.get(0).get("DLV_MTD_TP_CD").toString();

										if("00".equals(prsClsfCd)) {
											cnlPrd.setDlrId("100001");
										} else if("2".equals(dlvMtdTpCd) || "3".equals(dlvMtdTpCd)) {
											cnlPrd.setDlrId("100001");
										} else {
											cnlPrd.setDlrId(ordPrd.getDlrId());
										}
									} else {
										cnlPrd.setDlrId(ordPrd.getDlrId());
									}

								} else {
									cnlPrd.setDlrId(ordPrd.getDlrId());
								}

								cnlPrd.setDlvPnpTpCd(ordPrd.getDlvPnpTpCd());
								// ORD_ORD_DLVF_D[주문배송비상세] 반품배송비 insert
								//mypageOrderMapper.insertOrderDlvfDetail(cnlPrd);    // 선물하기 주문인 경우에도 출고 전 취소 접수 시 반품 배송비 입력 차단 처리 추가 2021-06-23 by Andrew Kim
							}
						}

						// ORD_ORD_BSC_D[주문기본상세] 원주문 주문기본상세 update
						mypageOrderMapper.updateOrderBaseDetail(cnlPrd);

						// FUL_INVC_M[운송장마스터] 출고전취소여부 update
						mypageOrderMapper.updateFulInvcMaster(cnlPrd);

					} else {

						//업체지시시 운송장 상태 변경 프로시저 호출
						if ("25".equals(ordPrd.getOrdStsCd())) {
							SpFulInvcStsCnlVO vo = new SpFulInvcStsCnlVO();
							vo.setOrdId(cnlPrd.getOrdId());
							vo.setOrdSeq(cnlPrd.getOrdSeq());
							vo.setOrdCnlQty(cnlPrd.getCnlQty());
							vo.setUserId(svo.getInstprId());

							mypageOrderMapper.callSpFulInvcStsCnl(vo);

							if (!"00000".equals(vo.getOutResultCode())) {
								throw new RestException(HttpStatus.BAD_REQUEST, "운송장 상태 변경 프로시저 오류");
							}
						}

						// 주문취소
						cnlPrd.setOrdClsfCd("10");
						// KSHOPSR-8137 선물하기 자동 취소 시 적립금 부여 취소 데이터 생성하지 않는 오류
						//고객ID 누락으로 인한 적립금 부여 취소 되지 않는 오류 수정
						cnlPrd.setCstId(svo.getCstId());

						// 전체취소
						if (cnlPrd.getCnlQty() == ordPrd.getRmQty()) {
							// 주문상태코드 "90"
							cnlPrd.setOrdStsCd("90");

							// 쿠폰
							List<MypageOrderCouponRVO> couponList = mypageOrderMapper.selectOrderProductCouponList(cnlPrd);

							if (couponList != null && couponList.size() > 0) {
								for (MypageOrderCouponRVO coupon : couponList) {
									coupon.setInstprId(svo.getInstprId());
									// 쿠폰 취소
									mypageOrderMapper.updateOrderCouponCancel(coupon);
									// 쿠폰 신규 생성
									mypageOrderMapper.insertOrderCouponCancel(coupon);
								}
							}
						}

						// 할인정보리스트
						cnlQty = BigDecimal.valueOf(cnlPrd.getCnlQty());
						rmQty = BigDecimal.valueOf(ordPrd.getRmQty());
						totalRmAmt = ordPrd.getTotalRmAmt();
						cnlDsnAmt = BigDecimal.ZERO;

						// 적립금 부여취소 처리
						List<MypageOrderPnRVO> pnList = mypageOrderMapper.selectOrderPnList(cnlPrd);

						if (pnList != null && pnList.size() > 0) {
							for (MypageOrderPnRVO pn : pnList) {
								// 100 : 부여, 110 : 부여취소
								if ("100".equals(pn.getPnHngClsfCd())) {
									BigDecimal pnAmt = BigDecimal.ZERO;

									// 1.ORD_CST_PN_ALWN_X 부여취소 insert
									pn.setNewPnAlwnSttSeq(mypageOrderMapper.getPnAlwnSttSeq());
									pn.setPnClsfCd(null);
									pn.setPnAlwnTpCd(null);
									pn.setPnExhsTpCd("9");
									pn.setPnHngClsfCd("110");
									pn.setPnIadTpCd("200");
									pn.setCnlPnAlwnRmAmt(BigDecimal.ZERO);
									pn.setInstprId(svo.getInstprId());
									pn.setEtc1Cnn(etcCnn);
									pn.setEtc2Cnn(etcCnn);

									if (rmQty.compareTo(cnlQty) != 0) {
										pnAmt = pn.getPnAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), BigDecimal.ROUND_UP).multiply(cnlQty);
										pn.setCnlPnAmt(pnAmt);
									}else {
										pn.setCnlPnAmt(pn.getPnAmt());
									}

									mypageOrderMapper.insertOrderPnCancel(pn);

									// 2.ORD_CST_PN_ALWN_X 원부여취소 update
									if (rmQty.compareTo(cnlQty) != 0) {
										pn.setPnExhsTpCd("0");
									}
									mypageOrderMapper.updateOrderPnCancel(pn);

            						// 3.ORD_CST_PN_M 업데이트
									mypageOrderMapper.updateOrdeCstPnMaster(pn);

									// 4.ORD_ORD_BSC_D 전체취소 - 적립금대상구분코드 90:비대상 update
									if (cnlPrd.getCnlQty() == ordPrd.getRmQty()) {
										mypageOrderMapper.updateOrdBscPnCancel(pn);
									}
								}
							}
						}

						ordAmt = ordPrd.getOrdAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), BigDecimal.ROUND_UP).multiply(cnlQty);

						for (MypageOrderDsnRVO dsn : dsnList) {
							if (cnlPrd.getOrdSeq().equals(dsn.getOrdSeq()) && ("30".equals(dsn.getOfrClsClsfCd())
									|| "40".equals(dsn.getOfrClsClsfCd()) || "50".equals(dsn.getOfrClsClsfCd())
									|| "70".equals(dsn.getOfrClsClsfCd()) || "80".equals(dsn.getOfrClsClsfCd()))) {
								if ("50".equals(dsn.getOfrClsClsfCd())) {
									if (rmQty.compareTo(cnlQty) == 0) {
										cnlDsnAmt = cnlDsnAmt.add(dsn.getDsnAmt());
									}
								}else {
									cnlDsnAmt = cnlDsnAmt.add(dsn.getDsnAmt().multiply(cnlQty));
								}
							}
						}

						cnlAmt = ordAmt.subtract(cnlDsnAmt);

						cnlPrd.setCnlAmt(cnlAmt);
						cnlPrd.setCnlDsnAmt(cnlDsnAmt);
						cnlPrd.setCstId(svo.getCstId());
						cnlPrd.setInstprId(svo.getInstprId());

						totalCnlAmt = totalCnlAmt.add(cnlAmt);
						totalCnlDsnAmt = totalCnlDsnAmt.add(cnlDsnAmt);

						// 배송비조회하기 위해 set
						ordPrd.setRmQty(ordPrd.getRmQty() - cnlPrd.getCnlQty());
						ordPrd.setTotalRmAmt(totalRmAmt.subtract(cnlAmt));

						cnlPrd.setOrdCnlSeq(mypageOrderMapper.selectOrdCnlSeq(cnlPrd));

						// ORD_ORD_CNL_H[주문취소이력] insert
						mypageOrderMapper.insertOrderCancelHistory(cnlPrd);

						// ORD_ORD_BSC_D[주문기본상세] update
						mypageOrderMapper.updateOrderBaseDetail(cnlPrd);

						// 사은품포함여부
						if ("Y".equals(ordPrd.getGfInclYn())) {
							List<MypageOrderProductRVO> gfList = ordPrd.getGfList();
							MypageOrderClaimProductSVO gfCnlSvo = null;
							for (MypageOrderProductRVO gf : gfList) {
								// 사은품 출고전취소 주문기본상세 신규 생성
								gfCnlSvo = new MypageOrderClaimProductSVO();
								gfCnlSvo.setOrdId(gf.getOrdId());
								gfCnlSvo.setOrdSeq(gf.getOrdSeq());
								gfCnlSvo.setOrdClsfCd(cnlPrd.getOrdClsfCd());
								gfCnlSvo.setCnlQty(cnlPrd.getCnlQty());
								gfCnlSvo.setCnlAmt(BigDecimal.ZERO);
								gfCnlSvo.setCnlDsnAmt(BigDecimal.ZERO);
								gfCnlSvo.setCsClsCdVal(cnlPrd.getCsClsCdVal());
								gfCnlSvo.setAcpWayTpCd(acpWayTpCd);
								gfCnlSvo.setInstprId(svo.getInstprId());

								gfCnlSvo.setOrdCnlSeq(mypageOrderMapper.selectOrdCnlSeq(gfCnlSvo));

								//업체지시시 운송장 상태 변경 프로시저 호출
								if ("25".equals(ordPrd.getOrdStsCd())) {
									SpFulInvcStsCnlVO vo = new SpFulInvcStsCnlVO();
									vo.setOrdId(gf.getOrdId());
									vo.setOrdSeq(gf.getOrdSeq());
									vo.setOrdCnlQty(cnlPrd.getCnlQty());
									vo.setUserId(svo.getInstprId());

									mypageOrderMapper.callSpFulInvcStsCnl(vo);

									if (!"00000".equals(vo.getOutResultCode())) {
										throw new RestException(HttpStatus.BAD_REQUEST, "사은품 운송장 상태 변경 프로시저 오류");
									}
								}

								// ORD_ORD_CNL_H[주문취소이력] 사은품취소 insert
								mypageOrderMapper.insertOrderCancelHistory(gfCnlSvo);

								// ORD_ORD_PRD_D[주문상품상세] 취소수량 update
								mypageOrderMapper.updateOrderProductDetail(gfCnlSvo);

								gfCnlSvo.setInvcId(gf.getInvcId());
								gfCnlSvo.setOrdStockHngTpCd("130");

								// ORD_ORD_STOCK_D[주문재고상세] 취소수량 insert
								mypageOrderMapper.insertOrderStockDetail(gfCnlSvo);
							}

							// ORD_ORD_BSC_D[주문기본상세] 사은품취소 update
							mypageOrderMapper.updateGiftCancel(cnlPrd);
						}

						// ORD_ORD_PRD_D[주문상품상세] 취소수량 update
						mypageOrderMapper.updateOrderProductDetail(cnlPrd);

						cnlPrd.setInvcId(ordPrd.getInvcId());
						cnlPrd.setOrdStockHngTpCd("130");

						// ORD_ORD_STOCK_D[주문재고상세] 취소수량 insert
						mypageOrderMapper.insertOrderStockDetail(cnlPrd);
					}

					if (dlvBgnCnlFlag) {
						ordPrd.setOrdStsCdNm("주문취소중");
					}else {
						ordPrd.setOrdStsCdNm("주문취소");
					}

					// 과세구분코드
					cnlPrd.setTxtnClsfCd(ordPrd.getTxtnClsfCd());
					LOG.info("=업체코드==:" + ordPrd.getDlrId());
					cnlPrd.setDlrId(ordPrd.getDlrId());
					orderCancelPrdList.add(ordPrd);
					naverPayCancelPrdList.add(cnlPrd);
				} else {
				    //KSHOPSR-1750 주문정보와 취소 주문정보가 같지 않는 정보를 담아 부분취소가 되지 않는 정보를 셋팅
				    OrderCashRcpSVO orderCashRcp = new OrderCashRcpSVO();

				    orderCashRcp.setOrdId(ordPrd.getOrdId());
				    orderCashRcp.setOrdSeq(ordPrd.getOrdSeq());
				    orderCashRcp.setCstId(svo.getCstId());

				    orderCashRcpList.add(orderCashRcp);

				}
			}
		}

		payList = ordDetail.getPayList();

		//출고전취소일때 배송비/결제 처리 안함
		if (!dlvBgnCnlFlag) {
			//전체 주문을 구분하기 위한 전체 주문, 취소수량
			int totCnlQty = 0;
			int totOrdQty = 0;

			// 배송비 조회 목록
			List<DeliveryFeeSVO> deliveryFeeSVOS = new ArrayList<>();
			for (MypageOrderProductRVO ordPrd : ordPrdList) {
				totCnlQty = totCnlQty + ordPrd.getCnlQty();
				totOrdQty = totOrdQty + ordPrd.getOrdQty();

				if (ordPrd.getRmQty() > 0) {
					// 배송비조회 취소상품목록
					DeliveryFeeProductSVO deliveryFeeProductSVO = new DeliveryFeeProductSVO();
					deliveryFeeProductSVO.setPrdId(ordPrd.getPrdId());
					deliveryFeeProductSVO.setUntSeq(ordPrd.getUntSeq());
					deliveryFeeProductSVO.setOrdQty(ordPrd.getRmQty());
					deliveryFeeProductSVO.setOrdAmt(ordPrd.getTotalRmAmt());

					// 배송비조회 배송지정보
					boolean flag = true;
					for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
						if (deliveryFeeSVO.getCstDlvAddrId().equals(ordPrd.getCstDlvAddrId())) {
							List<DeliveryFeeProductSVO> temp = deliveryFeeSVO.getProductSVOList();
							temp.add(deliveryFeeProductSVO);
							deliveryFeeSVO.setProductSVOList(temp);

							flag = false;
							break;
						}
					}
					if (flag) {
						DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO(); // 배송 주소 세팅
						deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(ordPrd.getCstDlvAddrId()));
						List<DeliveryFeeProductSVO> temp = new ArrayList<>();
						temp.add(deliveryFeeProductSVO);
						deliveryFeeSVO.setProductSVOList(temp);
						deliveryFeeSVOS.add(deliveryFeeSVO);
					}
				}
			}

			// 배송비 조회
			BigDecimal afTotalDlvf = BigDecimal.ZERO; // 변경된 전체 배송비
			BigDecimal totalDlvfAmt = BigDecimal.ZERO; // 전체 배송비

			List<OrderDeliveryFeeSVO> orgDeliveryFeeSVOS = mypageOrderMapper.selectOrderDeliveryFeeList(svo);
			List<OrderDeliveryFeeSVO> afDeliveryFeeSVOS = new ArrayList<>();
			if (deliveryFeeSVOS.size() == 0) {
				if (ordDetail.getTotalDlvfAmt().compareTo(BigDecimal.ZERO) != 0) {
					afTotalDlvf = ordDetail.getTotalDlvfAmt();

					// 전체 취소일 경우 배송비 취소
					totalCnlAmt = totalCnlAmt.add(afTotalDlvf);
					totalDlvfAmt = afTotalDlvf;

					for (OrderDeliveryFeeSVO orgDeliveryFeeSVO : orgDeliveryFeeSVOS) {
						orgDeliveryFeeSVO.setInstprId(svo.getInstprId());
						// ORD_ORD_DLVF_D[주문배송비상세] 배송비 취소 insert
						mypageOrderMapper.insertOrderDeliveryFeeCancel(orgDeliveryFeeSVO);
					}
				}
			} else {
				OrderDeliveryFeeSVO deliveryFee = new OrderDeliveryFeeSVO();
				for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
					deliveryFeeSVO.setOrgOrdDtm(fm.format(ordDetail.getOrdDtm()));	//원주문일시의 배송비데이터로 조회
					deliveryFeeSVO.setOrdId(ordDetail.getOrdId());  //원주문번호로 배송비일련번호 조회
					List<DeliveryFeeRVO> deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO); // 배송비 조회
					for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
						if ((deliveryFeeRVO.getRowspan() < 2 || deliveryFeeRVO.getRowspan() == deliveryFeeRVO.getRowRn()) && deliveryFeeRVO.getSubSumDlvf().compareTo(BigDecimal.ZERO) > 0) {
							afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());

							deliveryFee = new OrderDeliveryFeeSVO();
							deliveryFee.setOrdId(svo.getOrdId());
							deliveryFee.setCstDlvAddrId(deliveryFeeSVO.getCstDlvAddrId());
							deliveryFee.setDlrId(deliveryFeeRVO.getDlrId());
							deliveryFee.setDlvPnpTpCd(deliveryFeeRVO.getDlvPnpTpCd());
							deliveryFee.setDlvfAmt(deliveryFeeRVO.getSubSumDlvf().toString());
							deliveryFee.setInstprId(svo.getInstprId());
							deliveryFee.setMdfprId(svo.getInstprId());
							afDeliveryFeeSVOS.add(deliveryFee);
						}
					}
				}

				if (ordDetail.getTotalDlvfAmt().compareTo(afTotalDlvf) != 0) {

				    List<OrderDeliveryFeeSVO> newDlvfList = new ArrayList<>();
			        List<OrderDeliveryFeeSVO> cnlDlvfList = new ArrayList<>();

					boolean isCheck = true;
					//신규부여 배송비
					for (OrderDeliveryFeeSVO afDlvfSVO : afDeliveryFeeSVOS) {
						isCheck = true;

						for (OrderDeliveryFeeSVO orgDlvfSVO : orgDeliveryFeeSVOS) {
							if (orgDlvfSVO.getCstDlvAddrId().equals(afDlvfSVO.getCstDlvAddrId())
								&& orgDlvfSVO.getDlrId().equals(afDlvfSVO.getDlrId())
								&& orgDlvfSVO.getDlvfAmt().compareTo(afDlvfSVO.getDlvfAmt()) == 0) {
								isCheck = false;
							}
						}

						if (isCheck) {
							newDlvfList.add(afDlvfSVO);
						}
					}
					//취소 배송비
					for (OrderDeliveryFeeSVO orgDlvfSVO : orgDeliveryFeeSVOS) {
						isCheck = true;

						for (OrderDeliveryFeeSVO afDlvfSVO : afDeliveryFeeSVOS) {
							if (orgDlvfSVO.getCstDlvAddrId().equals(afDlvfSVO.getCstDlvAddrId())
								&& orgDlvfSVO.getDlrId().equals(afDlvfSVO.getDlrId())
								&& orgDlvfSVO.getDlvfAmt().compareTo(afDlvfSVO.getDlvfAmt()) == 0) {
								isCheck = false;
							}
						}

						if (isCheck) {
							cnlDlvfList.add(orgDlvfSVO);
						}
					}
					for (OrderDeliveryFeeSVO cnlDlvfSVO : cnlDlvfList) {
						cnlDlvfSVO.setInstprId(svo.getInstprId());
						// ORD_ORD_DLVF_D[주문배송비상세] 배송비 취소 insert
						mypageOrderMapper.insertOrderDeliveryFeeCancel(cnlDlvfSVO);
					}

					for (OrderDeliveryFeeSVO newDlvfSVO : newDlvfList) {
						// ORD_ORD_DLVF_D[주문배송비상세] 배송비  insert
						orderPayMapper.insertOrderDeliveryFee(newDlvfSVO);
					}

					totalCnlAmt = totalCnlAmt.subtract(afTotalDlvf.subtract(ordDetail.getTotalDlvfAmt()));
					totalDlvfAmt = ordDetail.getTotalDlvfAmt().subtract(afTotalDlvf);
				}
			}

			// 결제상세 정렬 (정렬순서 : 실결제수단 -> 알파포인트 -> 적립금)
			Collections.sort(payList, new Comparator<MypageOrderPayRVO>() {
				@Override
				public int compare(MypageOrderPayRVO o1, MypageOrderPayRVO o2) {
					if ("05".equals(o1.getPayMnsCtlId())) {
						return 1;
					}else if ("05".equals(o2.getPayMnsCtlId())) {
						return -1;
					}else if ("18".equals(o1.getPayMnsCtlId())) {
						return 1;
					}else if ("18".equals(o2.getPayMnsCtlId())) {
						return -1;
					}else {
						if (Integer.parseInt(o1.getPayMnsCtlId()) > Integer.parseInt(o2.getPayMnsCtlId())) {
							return 1;
						} else if (Integer.parseInt(o1.getPayMnsCtlId()) < Integer.parseInt(o2.getPayMnsCtlId())) {
							return -1;
						} else {
							return 0;
						}
					}
				}
			});

			// 현금영수증 취소 여부
			boolean isCashReceipts = false;

			// 결제취소
			for (MypageOrderPayRVO pay : payList) {

				if (totalCnlAmt.compareTo(BigDecimal.ZERO) == 0) {
					break;
				}

				if ("N".equals(pay.getCnlYn()) && pay.getRfnPssAmt().compareTo(BigDecimal.ZERO) > 0) {
					if ("02".equals(pay.getPayMnsCtlId())) {
						if ("10".equals(pay.getPayStsCd())) {
							if (pay.getClaimAmt().compareTo(totalCnlAmt) <= 0) {
								pay.setBlanceAmt(pay.getClaimAmt());
								pay.setRfnPssAmt(pay.getClaimAmt());
								totalCnlAmt = totalCnlAmt.subtract(pay.getClaimAmt());
							}else {
								throw new RestException(HttpStatus.BAD_REQUEST, "부분취소 불가 오류");
							}
						}else {
							if (StringUtils.isEmpty(svo.getAcnNo()) || StringUtils.isEmpty(svo.getBnId())) {
								throw new RestException(HttpStatus.BAD_REQUEST, "환불계좌정보 누락 오류");
							}

							if (pay.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
								pay.setBlanceAmt(pay.getRfnPssAmt());
								totalCnlAmt = totalCnlAmt.subtract(pay.getRfnPssAmt());
							} else if (pay.getRfnPssAmt().compareTo(totalCnlAmt) > 0) {
								pay.setBlanceAmt(totalCnlAmt);
								totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
							}
						}
					}else {
						if (pay.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
							pay.setBlanceAmt(pay.getRfnPssAmt());
							totalCnlAmt = totalCnlAmt.subtract(pay.getRfnPssAmt());
						} else if (pay.getRfnPssAmt().compareTo(totalCnlAmt) > 0 && "Y".equals(pay.getParCnlPssYn())) {
							pay.setBlanceAmt(totalCnlAmt);
							totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
						}
					}
				}

				if (pay.getBlanceAmt() != null && pay.getBlanceAmt().compareTo(BigDecimal.ZERO) > 0) {
					pay.setCncrId(svo.getCstId());
					pay.setInstprId(svo.getInstprId());
					pay.setMdfprId(svo.getInstprId());
					pay.setHngSysTpCd(hngSysTpCs);

					pay.setTotalDlvfAmt(totalDlvfAmt);
					pay.setNaverPayCancelPrdList(naverPayCancelPrdList);

					// KSHOPSR-3327 선물경과일 자동취소시구분값(PG취소실패시 rollback처리 안되도록 처리)
					pay.setPresentOrderYN("Y");
					cnlPayList.add(pay);
				}
			}

			//현금영수증 결제수단 확인
			for (MypageOrderPayRVO payInfo : payList) {
				if (PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payInfo.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_BANK.equals(payInfo.getPayMnsCtlId())
				        || PgConstants.PAY_MNS_CTL_ID_KPAY.equals(payInfo.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT.equals(payInfo.getPayMnsCtlId())
				        || PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK.equals(payInfo.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK.equals(payInfo.getPayMnsCtlId())
				        || PgConstants.PAY_MNS_CTL_ID_TOSS_POINT.equals(payInfo.getPayMnsCtlId())
				) {
					isCashReceipts = true;
				}
			}

			if (cnlPayList.size() > 0 && totalCnlAmt.compareTo(BigDecimal.ZERO) == 0) {
				MypageOrderRefundSVO mypageOrderRefundSVO = null;
				if (!"".equals(svo.getAcnNo()) && !"".equals(svo.getBnId())) {
					mypageOrderRefundSVO = new MypageOrderRefundSVO();
					mypageOrderRefundSVO.setCstId(svo.getCstId());
					mypageOrderRefundSVO.setOrgOrdId(svo.getOrdId());
					mypageOrderRefundSVO.setPayMnsCtlId("52");
					mypageOrderRefundSVO.setCsClsCdVal(cnlPrdList.get(0).getCsClsCdVal());
					mypageOrderRefundSVO.setBnId(svo.getBnId());
					mypageOrderRefundSVO.setBnNm(svo.getBnNm());
					mypageOrderRefundSVO.setRfnAcnNo(cipher.encrypt(svo.getAcnNo()));
					mypageOrderRefundSVO.setAcchNm(svo.getAcchNm());
					mypageOrderRefundSVO.setInstprId(svo.getInstprId());
					mypageOrderRefundSVO.setMdfprId(svo.getInstprId());

					mypageOrderRefundSVO.setBuyerEmail(ordDetail.getCstEmail());
					mypageOrderRefundSVO.setBuyerTel(StringUtil.isNotEmpty(svo.getCstPhone())?svo.getCstPhone():ordDetail.getCstPhoneNo());
					mypageOrderRefundSVO.setGoodsName(goodName);
					mypageOrderRefundSVO.setGoodsCnt(String.valueOf(goodCnt));
				}
				payCancelList = mypagePayService.setPayCancel(cnlPayList, mypageOrderRefundSVO);
			} else {
				throw new RestException(HttpStatus.BAD_REQUEST, "환불 금액이  올바르지 않습니다.");
			}

			//기존 발급 받은 현금영수증 취소 처리
			if (isCashReceipts) {
				// 네이버페이건은 제외 처리
				cancelCashReceipts(svo.getOrdId(), svo.getCstId(), svo.getInstprId(), "4", "1");

				// 부분취소인경우 현금영수증 재발급 처리
				if (totCnlQty == totRmQty) {
					LOG.info("전체취소여서 재발급 불필요. 주문번호:{}", svo.getOrdId());
				}else {
					List<OrderCashRcpSVO> orderReCashRcpList = new ArrayList<OrderCashRcpSVO>();
					String procYn = "0"; // 0:미처리,1:완료,2:응답대기중,3:승인오류, 9:처리전취소
					BigDecimal restCashAmt = BigDecimal.ZERO;
					BigDecimal totalAmt = BigDecimal.ZERO;
					BigDecimal totalPrdRmAmt = BigDecimal.ZERO; // 상품 총 남은금액
					BigDecimal prdVatRate = BigDecimal.ZERO; // 상품 부가세
					BigDecimal taxFreeAmt = BigDecimal.ZERO; // 과세금액
					BigDecimal allCashReceiptsAmt = BigDecimal.ZERO;
					int cnt = 0;

					// 잔여 현금 조회
					MypageOrderInfoReceiptRVO rmResult = mypageOrderMapper.selectRmCashAmt(svo.getOrdId());
					if (rmResult != null) {
						restCashAmt = rmResult.getSumRfnPssAmt();
						if ("10".equals(rmResult.getMinPayStsCd())) {
							procYn = "0"; // 미처리
						}
					}

					// 상품별 잔여 금액 조회
					List<MypageOrderInfoReceiptRVO> prdRmAmtList = mypageOrderMapper.selectPrdRmAmtList(svo.getOrdId());
					if (prdRmAmtList != null && prdRmAmtList.size() > 0) {
						// 주문 잔여금액
						totalAmt = totalAmt.add(prdRmAmtList.get(0).getTotalRmAmtSum());
					}

					// 기존 현금영수증 등록 내용 조회 (기존 현금영수증 등록번호 조회시 필요)
					MypageOrderCashReceiptSVO mrcpSvo = new MypageOrderCashReceiptSVO();
					mrcpSvo.setOrdId(svo.getOrdId());
					mrcpSvo.setOrdSeq("001");// 취소된 첫번째 상품 조회
					mrcpSvo.setCstId(svo.getCstId());

				    MypageOrderInfoReceiptRVO mrcpRvo = mypageOrderMapper.selectOrderCashReceiptOneResult(mrcpSvo);

				    LOG.info(">>>>>>>>>>현금영수증 잔여현금조회 restCashAmt :{}, 주문총 잔여금액:{}" , restCashAmt, totalAmt);

					if (restCashAmt.compareTo(BigDecimal.ZERO) > 0 && totalAmt.compareTo(BigDecimal.ZERO) > 0) {
						for (MypageOrderInfoReceiptRVO prdInfo : prdRmAmtList) {
							cnt++;
							BigDecimal reqsAmt = BigDecimal.ZERO;
							OrderCashRcpSVO orderCashRcpSVO = new OrderCashRcpSVO();

							totalPrdRmAmt = prdInfo.getTotalRmAmt();
							prdVatRate = prdInfo.getVatRt();

							if (totalPrdRmAmt.compareTo(BigDecimal.ZERO) == 0) {
								continue;
							}

							if (prdVatRate.compareTo(BigDecimal.ZERO) == 0) {
								taxFreeAmt = totalPrdRmAmt;
							} else {
								taxFreeAmt = BigDecimal.ZERO;
							}
							LOG.info(">>>>>>>>>>cnt:{}, listSize:{}", cnt, prdRmAmtList.size());
							LOG.info(">>>>>>>>>>현금영수증 총 상품 남음금액  totalPrdRmAmt:{}, 잔여현금조회 :{}, 주문총 잔여금액:{}" ,totalPrdRmAmt, restCashAmt, totalAmt);
							if (cnt == prdRmAmtList.size()) {
								reqsAmt = restCashAmt.subtract(allCashReceiptsAmt);
							} else {
								reqsAmt = totalPrdRmAmt.multiply(restCashAmt).divide(totalAmt, 0, BigDecimal.ROUND_HALF_UP);
								allCashReceiptsAmt = allCashReceiptsAmt.add(reqsAmt);
							}
							LOG.info("상품별 현금영수증 reqsAmt:{}" ,reqsAmt);

							orderCashRcpSVO.setCstId(svo.getCstId());
							orderCashRcpSVO.setOrdId(prdInfo.getOrdId());
							orderCashRcpSVO.setOrdSeq(prdInfo.getOrdSeq());

							orderCashRcpSVO.setCashRcpApplNoTpCd(mrcpRvo.getCashRcpApplNoTpCd());
							orderCashRcpSVO.setCrypApplNo(mrcpRvo.getCrypApplNo());
							orderCashRcpSVO.setCashRcpIseUpurTpCd(mrcpRvo.getCashRcpIseUpurTpCd());

							orderCashRcpSVO.setCashRcpIseCnlTpCd("1"); // 1:정상분, 2:취소분
		                    orderCashRcpSVO.setCashRcpHngStsCd(procYn); // 0: 미처리, 1:처리

		                    orderCashRcpSVO.setTrstIdVal(mrcpRvo.getTrstIdVal());
		                    orderCashRcpSVO.setInstprId(mrcpRvo.getInstprId());
		                    orderCashRcpSVO.setMdfprId(mrcpRvo.getMdfprId());
		                    orderCashRcpSVO.setDealNo(mrcpRvo.getDealNo());
		                    orderCashRcpSVO.setMid(mrcpRvo.getMid());

		                    orderCashRcpSVO.setPayId(mrcpRvo.getPayId());
		                    orderCashRcpSVO.setPgCoId(mrcpRvo.getPgCoId());
		                    orderCashRcpSVO.setDlrId(mrcpRvo.getDlrId());
		                    orderCashRcpSVO.setPrsClsfCd("20");
		                    orderCashRcpSVO.setPrdNm(prdInfo.getPrdNm());

		                    if (taxFreeAmt.compareTo(reqsAmt) > 0) {
		                    	taxFreeAmt = reqsAmt;
		                    }

	                        BigDecimal vatAmt = reqsAmt.subtract(taxFreeAmt).divide(BigDecimal.valueOf(1.1),BigDecimal.ROUND_HALF_UP);

		                    orderCashRcpSVO.setReqsAmt(reqsAmt.toString());
		                    orderCashRcpSVO.setVatAmt(reqsAmt.subtract(vatAmt).toString());

							orderReCashRcpList.add(orderCashRcpSVO);


						}
					}

					if (orderReCashRcpList != null && orderReCashRcpList.size() > 0) {
						for (OrderCashRcpSVO cashSVO : orderReCashRcpList) {
		        			orderPayMapper.insertPayCashReceipts(cashSVO);
		        		}
					}
				}

                //KSHOPSR-1750 부분 취소시 배송비가 존재할 경우 ord_seq가 default 000이기 때문에 복수의 배송비가 존재 한다면 문제가 됨.
			    //그래서 ord_seq추가 하는 방법으로 취소를 하지 않고 전체 취소후 다시 생성하는 방향으로 변경 (현금영수증 배송비 관련 데이터는 어느 상품의 배송비인지 모르기 때문)
				/*if (deliveryFeeSVOS.size() > 0) {	//부분취소
					// 잔여금액에 대해서 영수증 발급 처리
					LOG.info("잔여금액에 대해서 영수증 발급 처리 : {}, {}", svo.toString(), afTotalDlvf);
					//부분 취소되지 않은 주문 현금영수증 등록
					if (StringUtil.isNotEmpty(orderCashRcpList)) {
					    for (OrderCashRcpSVO orderCashRcpSVO : orderCashRcpList) {
				            mypageOrderMapper.insertPayCashReceiptsForPartCancel(orderCashRcpSVO);
	                    }
					}

					//부분 취소후 취소되지 않는 상품의 배송비가 존재하면 배송비 부분 다시 등록
					if (afTotalDlvf.intValue() > 0) {

					    MypageOrderCashReceiptSVO rcpSvo = new MypageOrderCashReceiptSVO();

					    rcpSvo.setOrdId(svo.getOrdId());
					    rcpSvo.setOrdSeq("000");// 배송비는 000
					    rcpSvo.setCstId(svo.getCstId());

					    MypageOrderInfoReceiptRVO rcpRvo = mypageOrderMapper.selectOrderCashReceiptOneResult(rcpSvo);
					    for (OrderDeliveryFeeSVO newDlvfSVO : afDeliveryFeeSVOS) {

					        OrderCashRcpSVO orderCashRcpDlvfSVO = new OrderCashRcpSVO();

					        orderCashRcpDlvfSVO.setCstId(rcpRvo.getCstId());
					        orderCashRcpDlvfSVO.setOrdId(rcpRvo.getOrdId());
					        orderCashRcpDlvfSVO.setOrdSeq("000");

					        orderCashRcpDlvfSVO.setCashRcpApplNoTpCd(rcpRvo.getCashRcpApplNoTpCd());
					        orderCashRcpDlvfSVO.setCrypApplNo(rcpRvo.getCrypApplNo());
					        orderCashRcpDlvfSVO.setCashRcpIseUpurTpCd(rcpRvo.getCashRcpIseUpurTpCd());

		                    BigDecimal reqsAmt = BigDecimal.valueOf(Integer.parseInt(newDlvfSVO.getDlvfAmt()));
		                    BigDecimal vatAmt = reqsAmt.divide(BigDecimal.valueOf(1.1),BigDecimal.ROUND_HALF_UP);

		                    orderCashRcpDlvfSVO.setReqsAmt(reqsAmt.toString());
		                    orderCashRcpDlvfSVO.setVatAmt(reqsAmt.subtract(vatAmt).toString());

		                    orderCashRcpDlvfSVO.setCashRcpIseCnlTpCd("1");
		                    orderCashRcpDlvfSVO.setCashRcpHngStsCd("0");

		                    orderCashRcpDlvfSVO.setTrstIdVal(rcpRvo.getTrstIdVal());
		                    orderCashRcpDlvfSVO.setInstprId(rcpRvo.getInstprId());
		                    orderCashRcpDlvfSVO.setMdfprId(rcpRvo.getMdfprId());
	                        orderCashRcpDlvfSVO.setDealNo(rcpRvo.getDealNo());
	                        orderCashRcpDlvfSVO.setMid(rcpRvo.getMid());

		                    orderCashRcpDlvfSVO.setPayId(rcpRvo.getPayId());
		                    orderCashRcpDlvfSVO.setPgCoId(rcpRvo.getPgCoId());
		                    orderCashRcpDlvfSVO.setDlrId(rcpRvo.getDlrId());
		                    orderCashRcpDlvfSVO.setPrsClsfCd("20");
		                    orderCashRcpDlvfSVO.setPrdNm(rcpRvo.getPrdNm());

	                        orderPayMapper.insertPayCashReceipts(orderCashRcpDlvfSVO);
					    }

					}

				}*/
			}

			//선물 주문 맵핑 테이블 상태 업데이트
			mypageOrderMapper.updateGfOrderMapX(svo.getOrdId());

			try {
				//메일발송 취소완료 : 011
				MailSVO<MypageOrderRVO> mailSVO = new MailSVO<MypageOrderRVO>();
				mailSVO.setMailKnd("011");
				mailSVO.setStaticInfo(svo.getMailStaticVO());
		        mailSVO.setCustId(svo.getCstId());
		        mailSVO.setCustEmail(ordDetail.getCstEmail());
		        mailSVO.setCustName(ordDetail.getCstNm());

				if ("".equals(claimOrdId)) {
		        	orderCancelInfo.setOrdId(svo.getOrdId());
		        }else {
		        	orderCancelInfo.setOrdId(claimOrdId);
		        }

				orderCancelInfo.setProductList(orderCancelPrdList);
				orderCancelInfo.setPayCancelList(payCancelList);
				orderCancelInfo.setRefundInfo(refundInfo);

		        mailSVO.setData(orderCancelInfo);
				mailService.sendMail(mailSVO);
			}catch(Exception e) {
		    	LOG.error("SEND EMAIL ERROR : {}", e.getMessage());
		    }

			try {
		        //SMS 또는 알림톡
		        SMSSendSVO<MypageOrderRVO> smsSVO = new SMSSendSVO<>();
		        smsSVO.setInstprId(svo.getInstprId());
		        smsSVO.setMdfprId(svo.getInstprId());
		        smsSVO.setCustId(svo.getCstId());
		        smsSVO.setCustPhoneNum(svo.getCstMblTelno());
		        smsSVO.setData(orderCancelInfo);
		        smsSVO.setSndrNm(svo.getSndrNm());
		        smsSVO.setAcprNm(svo.getAcprNm());
		        smsSVO.setSmsKnd("gf_rcv_accept_period_expire");
		        smsSVO.setPresentSendYN("Y");
		        messageService.sendSms(smsSVO);

		        smsSVO.setCustPhoneNum(svo.getCngTelno());
		        smsSVO.setData(orderCancelInfo);
		        smsSVO.setSmsKnd("gf_rcipt_accept_period_expire");
		        messageService.sendSms(smsSVO);
		    }catch(Exception e) {
		    	LOG.error("SEND SMS ERROR : {}", e.getMessage());
		    }
		}else {
			MypageOrderRefundSVO rfnSVO = null;

			for (MypageOrderPayRVO cnlPay : payList) {
				rfnSVO = new MypageOrderRefundSVO();
				rfnSVO.setCstId(svo.getCstId());
				rfnSVO.setOrgOrdId(svo.getOrdId());
				rfnSVO.setCsClsCdVal(cnlPrdList.get(0).getCsClsCdVal());
				rfnSVO.setPayMnsCtlId(cnlPay.getPayMnsCtlId());
				rfnSVO.setInstprId(svo.getInstprId());
				rfnSVO.setMdfprId(svo.getInstprId());

				if ("02".equals(cnlPay.getPayMnsCtlId()) || "10".equals(cnlPay.getPayMnsCtlId())) {
					rfnSVO.setBnId(svo.getBnId());
					rfnSVO.setBnNm(svo.getBnNm());
					rfnSVO.setRfnAcnNo(cipher.encrypt(svo.getAcnNo()));
					rfnSVO.setAcchNm(svo.getAcchNm());
				}

				//환불정보 등록 처리
				mypageOrderMapper.insertRefundInfoDetail(rfnSVO);
			}
		}

		return true;
	}
	
	private boolean getChangePayPossibleYN(String ordId, List<MypageOrderPayRVO> payList) throws RestException {
		
		// 결제변경 2번인경우 결제수단변경 미노출 처리 
		int chgCnt = mypageOrderMapper.selectChangeOrderPayVBankCnt(ordId);
    	
    	if (chgCnt >= 2) {
    		return false;
    	}
    	for(MypageOrderPayRVO payInfo : payList) {
    		// 결제변경건은 제외처리 
    		if (StringUtil.isEmpty(payInfo.getPayCnlRsnCd()) || !payInfo.getPayCnlRsnCd().equals("203")) {
    			if (!PgConstants.PAY_MNS_CTL_ID_POINTMONEY.equals(payInfo.getPayMnsCtlId()) && !PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT.equals(payInfo.getPayMnsCtlId())) {
            		if(CodeConstants.YN_Y.equals(payInfo.getCnlYn())){
                        return false;
                    }

                    if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payInfo.getPayMnsCtlId())){// 결제가 무통장일 경우
                       if(!CodeConstants.PAY_STS_CD_10.equals(payInfo.getPayStsCd())){
                    	   return false;
                       }
                    }
                    
                    // TVPAY결제건은 변경불가 
                    if (PgConstants.PAY_PG_TVHUB.equals(payInfo.getPgCoId())) {
                    	return false;
                    }
                }
    		}
        }
		
		return true;
	}

	@Override
	public boolean getEmcCancelPssInfo(List<MypageOrderPayRVO> payList) throws RestException {
		boolean emcCancelYn = true;
		
		if (payList == null || payList.size() < 1) {
			throw new RestException(HttpStatus.BAD_REQUEST, "주문정보가 없습니다.");
		}
		
		for (MypageOrderPayRVO pay : payList) {
			// KSHOPSR-11420 pg 역환 - 이니시스,KCP 인경우 취소/교환/반품 불가 처리 
			if (PgConstants.PAY_PG_INICIS.equals(pay.getPgCoId()) || PgConstants.PAY_PG_KCP.equals(pay.getPgCoId())) { 
				emcCancelYn = false;
				break;
			}
			
			// KSHOPSR-11420 pg 역환 - TV리모컨결제이고 이전PG사(이니시스/KCP)인경우 취소/교환/반품 불가 처리
			if (PgConstants.PAY_PG_TVHUB.equals(pay.getPgCoId())) {
				// 이전 PG사가 존재하는지 확인(이니시스/KCP)
				int prevPgCnt = mypageOrderMapper.selectPrevTvPayPg(pay);
				
				if (prevPgCnt > 0) {
					emcCancelYn = false;
					break;
				}
			}
		}
		
		LOG.info(">>>>>>>PG역환 EMC 주문/교환/환불 취소 가능여부:{}", emcCancelYn);
		
		return emcCancelYn;
	}
	
	@Override
	public List<MypagePrdClaimCodeList> getClaimReasonCodeDetailList(MypageOrderClaimCodeSVO svo) throws RestException {
		return mypageOrderMapper.selectClaimReasonCodeDetailList(svo);
	}

	@Override
	public PagingVO<MypageFailSmsRVO> getFailSMSList(MypageOrderSVO svo) throws RestException {
		PagingVO<MypageFailSmsRVO> pagingVo = new PagingVO<>(svo, mypageOrderMapper.getFailSMSListCnt(svo));
		List<MypageFailSmsRVO> failList = mypageOrderMapper.getFailSMSList(svo);

		if (failList == null) {
			throw new RestException(HttpStatus.BAD_REQUEST, "주문정보가 없습니다.");
		}

		pagingVo.setList(failList);
		return pagingVo;
	}

	@Override
	public boolean updateReserveDate(MypageECouponDateSVO svo) throws RestException {
		int affectedRows = mypageOrderMapper.updateReserveDate(svo);

		boolean isSuccess = (affectedRows > 0);

		// 알림톡 발송 //1127
		if(isSuccess){
			DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
			LocalDateTime dateTime = LocalDateTime.parse(svo.getBkgDstDtm(), inputFormatter);

			// 원하는 출력 포맷 (yyyy.MM.dd HH:mm:ss)
			DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss");
			String formatted = dateTime.format(outputFormatter);

			svo.setBkgDstDtm(formatted);

			//SMS 또는 알림톡(주문자 알림톡/SMS)
			SMSSendSVO<MypageECouponDateSVO> smsSVO = new SMSSendSVO<>();
			smsSVO.setInstprId(svo.getCstId());
			smsSVO.setMdfprId(svo.getCstId());
			smsSVO.setCustId(svo.getCstId());
			smsSVO.setCustName(svo.getCstNm());
			smsSVO.setData(svo);
			smsSVO.setSmsKnd("gift_reservation_change");
			messageService.sendSms(smsSVO);
		}

		return isSuccess;
	}

	@Override
	public List<MypageFailSmsRVO> getFailSMSExcelList(MypageOrderDetailSVO svo) throws RestException {
		return mypageOrderMapper.getFailSMSExcelList(svo);
	}

	@Override
	public List<MypageOrderInfoReceiptRVO> selectOrderCashReceipt(MypageOrderCashReceiptSVO svo) throws RestException {
		List<MypageOrderInfoReceiptRVO> rList = mypageOrderMapper.selectOrderCashReceipt(svo);
		rList.get(0).setCrypApplNo(cipher.decrypt(rList.get(0).getCrypApplNo()));
		return rList;
	}

	/**
	 * 결제취소 매체연동 (cancelPayCdet)
	 * E쿠폰에만 해당 사항
	 * */
	public void cancelPayCdet(List<MypageOrderPayRVO> payList) {
		/* 결제취소 이후 결제취소 매체연동(cancelPayCdet) */
		try {
			for (MypageOrderPayRVO pay : payList) {
				CancelPayCdetSVO cancelPayCdetSVO = new CancelPayCdetSVO();


				cancelPayCdetSVO.setPayCd(pay.getOrdId());							// 결제코드 (결제매체연동 regPayCdet 값이랑 같아야 한다)
				cancelPayCdetSVO.setPayStatusCd("02");								// 결제상태코드 01:결제, 02:취소
//				cancelPayCdetSVO.setTotalAmt(String.valueOf(pay.getClaimAmt()));	// 전체금액 (청구금액)
				cancelPayCdetSVO.setTotalAmt(String.valueOf(pay.getTotalSlPc()));	// 전체금액 (총판매금액)
				cancelPayCdetSVO.setCancelRstCd("9000");							// 취소결과코드
				cancelPayCdetSVO.setCancelAmt(String.valueOf(pay.getBlanceAmt()));	// 취소금액
				cancelPayCdetSVO.setInstprId(pay.getInstprId());
				cancelPayCdetSVO.setMdfprId(pay.getMdfprId());
				cancelPayCdetSVO.setCanlerAccNo(pay.getCstId());					// 취소자계정번호
				cancelPayCdetSVO.setOrdId(pay.getOrdId());
				cancelPayCdetSVO.setOrderSheetType(pay.getOrderSheetType());

				String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));
				LOG.info("MypageOrderServiceImpl cancelPayCdet activeProfile >>>>>>>>>>>>>>> {}", activeProfile);

				String mediaPayMeansCd = "";

				if(PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT.equals(pay.getPayMnsCtlId())){ //알파포인트
					mediaPayMeansCd = "09"; //매체결제수단코드 09:포인트(유상)
				}else if(PgConstants.PAY_MNS_CTL_ID_POINTMONEY.equals(pay.getPayMnsCtlId())){ //적립금
					if(activeProfile.equalsIgnoreCase("local")
							|| activeProfile.equalsIgnoreCase("dev")
							|| activeProfile.equalsIgnoreCase("tb")
							|| activeProfile.equalsIgnoreCase("stage")){
						mediaPayMeansCd = "18"; //매체결제수단코드 18:적립금
					}else{
						mediaPayMeansCd = "16"; //매체결제수단코드 16:적립금
					}
				}else{ // 나머지는 PG
					mediaPayMeansCd = "97"; //매체결제수단코드 97:PG결제
				}

				cancelPayCdetSVO.setMediaPayMeansCd(mediaPayMeansCd); //매체결제수단코드
				if("97".equals(mediaPayMeansCd)){// 매체결제수단코드 97:PG결제
					cancelPayCdetSVO.setCancelApprvNo(StringUtils.defaultString(pay.getApvNo(), ""));				// 취소승인번호
					cancelPayCdetSVO.setCancelDtm(DateUtil.getToday("yyyyMMddHHmmss"));	// 취소일시
//					cancelPayCdetSVO.setCancelResn("");								// 취소사유
				}

				// 알파포인트가 아닌경우는 PG결제로 판단
//				if( "18".equals(pay.getPayMnsCtlId()) ) {
//					cancelPayCdetSVO.setMediaPayMeansCd(mediaPayMeansCd);						// 매체결제수단코드 09:포인트(유상)
//				}else {
//					cancelPayCdetSVO.setMediaPayMeansCd(mediaPayMeansCd);						// 매체결제수단코드 97:PG결제
//					cancelPayCdetSVO.setCancelApprvNo(StringUtils.defaultString(pay.getApvNo(), ""));				// 취소승인번호
//					cancelPayCdetSVO.setCancelDtm(DateUtil.getToday("yyyyMMddHHmmss"));	// 취소일시
////					cancelPayCdetSVO.setCancelResn("");								// 취소사유
//				}

				LOG.info("주문취소 [결제취소매체연동 cancelPayCdet] PARAMS======>{}", cancelPayCdetSVO.toString());
				MhowsResult resultVo = ecouponService.cancelPayCdet(cancelPayCdetSVO);

			}
		} catch (RestException e) {
			LOG.error("@@결제취소 매체연동(cancelPayCdet) : payList {} , exception {}", payList, e);
		}
	}

	/**
	 * KT멤버십 프로모션 상품일 경우 KT멤버십포인트 사용취소
	 * */
	public void ktMembersCancelPointUsage(MypageOrderProductRVO prd) {
		try {
			Map<String, Object> KtMemberChk = new HashMap<>();
			KtMemberChk.put("ORG_ORD_ID", prd.getOrgOrdId());
			KtMemberChk.put("ORG_ORD_SEQ", prd.getOrgOrdSeq());
			Map<String, Object> ktMemberEvent = mypageClaimMapper.selectKtMembersEventChk(KtMemberChk);

			LOG.info("ktMemberEvent prd ====================> {}", prd);
			LOG.info("ktMemberEvent ORG_ORD_ID ====================> {}", prd.getOrgOrdId());
			// 제휴 주문번호가 있는 경우에만 KT멤버십포인트 사용취소 호출
			if( ktMemberEvent != null && !StringUtils.isEmpty((String) ktMemberEvent.get("ALL_ORD_NO")) ) {
				LOG.info("KT멤버십 프로모션 상품 체크");
				LOG.info("ktMemberEvent ====================> {}", ktMemberEvent);

				LOG.info("@@@@@@@@@@@@@@@@@@@@@@@@@   kt members promotion cancelPointUsage  @@@@@@@@@@@@@@@@@@@@@@@@@");
				KtMembersApiRequest.CancelPoint cancelPoint = new KtMembersApiRequest.CancelPoint();
				KTMRVO rvo = new KTMRVO();

				cancelPoint.setOrdNo((String) ktMemberEvent.get("ALL_ORD_NO"));
				cancelPoint.setCoorpCoOrdNo(prd.getOrgOrdId());
				cancelPoint.setCstId(prd.getCstId());

				rvo = ktmService.cancelPointUsage(cancelPoint);
//				if(!"0000".equals(rvo.getResultCode())) {
//					LOG.error("KT_MEMBERS_PROMOTION CANCEL POINT USAGE API FAIL!!");
//				}
			}
		} catch (Exception e) {
			LOG.error("KT멤버십 프로모션 FAIL ==========> {}", e);
		}

		LOG.info("KT멤버십 프로모션 처리 로직 END");
	}

	/**
	 * 반품신청 취소 처리
	 *
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 */
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public boolean saveOrderReturnCancel(MypageOrderClaimSVO svo) throws RestException {
//		List<MypageOrderClaimProductSVO> productSVOList = svo.getProductList();
		List<MypageOrderReturnRVO> returnRVOList = mypageClaimMapper.selectOrderReturnList(svo);

		Map<String, Object> returnParamMap = new HashMap<String, Object>();

		returnParamMap.put("INSTPR_ID", svo.getCstId());
		returnParamMap.put("MDFPR_ID", svo.getCstId());
		returnParamMap.put("ORD_CLSF_CD", "31"); // 주문유형코드(반품취소)

		returnParamMap.put("PROC_ID", svo.getCstId()); // 등록자ID
		returnParamMap.put("CS_HNG_PAY_NO", mypageClaimMapper.selectCsHngPayNo()); // CS처리결제번호(반품)
		// 반품취소 CALL_ID ??? 확인필요
//		HttpSession session = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest().getSession();
//		returnParamMap.put("RTN_EXN_CNL_CALL_ID", session.getAttribute("CALL_ID"));
//		returnParamMap.put("CNL_ACP_WAY_TP_CD", "01"); //전화		?? 왜 전화지?

		if(returnRVOList == null || returnRVOList.size() == 0){
			throw new RestException(HttpStatus.BAD_REQUEST, "반품신청된 상품이 없습니다.");
		}

		// 반품취소 가능 여부 판단.
		for (MypageOrderReturnRVO returnRVO : returnRVOList) {
			String gfYn = returnRVO.getGfYn();				// 사은품여부
			String preRfnYn = returnRVO.getPreRfnYn();		// 선환불여부
			String ordStsCd = returnRVO.getOrdStsCd();
			if (!"10".equals(ordStsCd) && !"20".equals(ordStsCd) && !"50".equals(ordStsCd) && !"56".equals(ordStsCd)) {
				throw new RestException(HttpStatus.BAD_REQUEST, "이미 취소된 자료입니다.");
			}
			// 선환불된 반품
			if (CodeConstants.YN_Y.equals(preRfnYn)){
				throw new RestException(HttpStatus.BAD_REQUEST, "해당 주문은 취소 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
			}
			// 사은품여부는 FO에서 반품 불가
			if (CodeConstants.YN_Y.equals(gfYn)){
				throw new RestException(HttpStatus.BAD_REQUEST, "해당 주문은 취소 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
			}
		}

		//1-1. 반품주문상세 업데이트(취소수량, 잔여수량)
		//1-2. 직전주문상세 업데이트(반품수량 원복)
		//1-3. 원주문상품상세 업데이트(반품취소수량 증가)
		//1-4. 회수지시 후 반품취소 시 물류 프로시저 호출
		//1-5. 취소 배송비 생성
		this.updateRtnCancel(returnRVOList, returnParamMap);
		//2. 적립금 처리
		this.saveAmtProc(returnRVOList, returnParamMap);
		//3. 선결제배송비 결제 취소 (FO에서 선결제 불가능)

		return true;
	}


	/**
	 * 1-1. 반품주문상세 업데이트(취소수량, 잔여수량)
	 * 1-2. 직전주문상세 업데이트(반품수량 원복)
	 * 1-3. 원주문상품상세 업데이트(반품취소수량 증가)
	 * 1-4. 회수지시 후 반품취소 시 물류 프로시저 호출
	 * 1-5. 취소 배송비 생성
	 * @param returnRVOList
	 * @param returnParamMap
	 * @throws RestException
	 */
	public void updateRtnCancel(List<MypageOrderReturnRVO> returnRVOList, Map<String, Object> returnParamMap) throws RestException{

		int result = 0;

		for (int i = 0; i < returnRVOList.size(); i++) {
			MypageOrderReturnRVO returnRVO = returnRVOList.get(i);

			Map<String, Object> paramMap = new HashMap<String, Object>();
			paramMap.put("ORD_ID", returnRVO.getOrdId());
			paramMap.put("ORD_SEQ", returnRVO.getOrdSeq());

			//1-1. 반품주문상세 업데이트(취소수량, 잔여수량)
			//1-2. 직전주문상세 업데이트(반품수량 원복)
			//1-3. 원주문상품상세 업데이트(반품취소수량 증가)
			this.updateRtnOrdOrdBscD(returnRVO, returnParamMap);

			String ordClsfCd = String.valueOf(returnParamMap.get("ORD_CLSF_CD"));

			if ("31".equals(ordClsfCd)) {
				//1-4. 회수지시 후 반품취소 시 물류 프로시저 호출
				SpFulInvcStsCnlVO vo = new SpFulInvcStsCnlVO();
				vo.setOrdId((String) paramMap.get("ORD_ID"));
				vo.setOrdSeq((String) paramMap.get("ORD_SEQ"));
				vo.setOrdCnlQty(returnRVO.getOrdQty());
				vo.setUserId(returnRVO.getCstId());

				mypageOrderMapper.callSpFulInvcStsCnl(vo);

				if (!"00000".equals(vo.getOutResultCode())) {
					throw new RestException(HttpStatus.BAD_REQUEST, "운송장 상태 변경 프로시저 오류");
				}
			}
			//1-5. 취소 배송비 생성
			List<String> ordSeqList = new ArrayList<String>();
			ordSeqList.add(String.valueOf(returnRVO.getOrdSeq()));
			paramMap.put("ordSeqList", ordSeqList);					// 무조건 1건이라 쿼리 수정하자
			paramMap.put("DLVF_OTK_CLSF_GB", "30");
			List<Map<String, Object>> ordOrdDlvfDList = mypageClaimMapper.selectOrdOrdDlvfDList(paramMap);
			Map<String, Object> ordOrdDlvfD = new HashMap<String, Object>();
			String dlvfOtkClsfCd = "";
			for (int j = 0; j < ordOrdDlvfDList.size(); j++) {
				Map<String, Object> tmpOrdOrdDlvfD = ordOrdDlvfDList.get(j);
				dlvfOtkClsfCd = String.valueOf(tmpOrdOrdDlvfD.get("DLVF_OTK_CLSF_CD"));
				if ("30".equals(dlvfOtkClsfCd))					// 반품
					ordOrdDlvfD = tmpOrdOrdDlvfD;
				else if ("32".equals(dlvfOtkClsfCd))			// 반품수동취소
					ordOrdDlvfD.clear();
			}
			if (ordOrdDlvfD.size() > 0) {
				ordOrdDlvfD.put("DLVF_OTK_CLSF_CD", "31");		// 반품취소
				ordOrdDlvfD.put("INSTPR_ID", returnParamMap.get("INSTPR_ID"));
				ordOrdDlvfD.put("MDFPR_ID", returnParamMap.get("MDFPR_ID"));
				result = mypageClaimMapper.insertRtnCancelOrdOrdDlvfD(ordOrdDlvfD);
				if (result < 1){
					throw new RestException(HttpStatus.BAD_REQUEST, "저장에 실패했습니다.");
//					throw BizRuntimeException.create("ord.warning.125", new String[] {"ORD_ORD_DLVF_D insert"});
				}
			}
		}
	}


	// 주문상세 업데이트
	public void updateRtnOrdOrdBscD(MypageOrderReturnRVO returnRVO, Map<String, Object> returnParamMap) throws RestException{
		int result = 0;
		Map<String, Object> paramMap = new HashMap<String, Object>();
		String ordClsfCd = String.valueOf(returnParamMap.get("ORD_CLSF_CD"));
		String ordStsCd = String.valueOf(returnRVO.getOrdStsCd());
		if ("31".equals(ordClsfCd)) { //반품취소

			paramMap.put("ORD_ID", returnRVO.getJbfOrdId());
			paramMap.put("ORD_SEQ", returnRVO.getJbfOrdSeq());
			paramMap.put("RTN_CNL_QTY", returnRVO.getOrdQty());

			//직전주문상세 업데이트(반품수량 원복)
			result = mypageClaimMapper.updateRtnOrdOrdBscD(paramMap);
			if (result < 1)
//				throw OrderBizRuntimeException.create("ord.warning.125", new String[] {"ORD_ORD_BSC_D update"});
				throw new RestException(HttpStatus.BAD_REQUEST, "");

			if (!"Y".equals(returnRVO.getGfYn())) {
				//원주문상품상세 업데이트(반품취소수량 증가)
				updateRtnOrdOrdPrdD(returnRVO, returnParamMap);
			}

			paramMap.clear();
			//반품주문주문상세 업데이트(주문상태 취소, 취소수량 증가, 총금액 초기화)
			paramMap.put("ORD_STS_CD", "90");
			paramMap.put("ORD_CNL_QTY", returnRVO.getOrdQty());
			paramMap.put("ORD_ID", returnRVO.getOrdId());
			paramMap.put("ORD_SEQ", returnRVO.getOrdSeq());
			paramMap.put("MDFPR_ID", returnParamMap.get("MDFPR_ID"));
//			paramMap.put("RTN_EXN_CNL_CALL_ID", returnParamMap.get("RTN_EXN_CNL_CALL_ID"));
//			paramMap.put("CNL_ACP_WAY_TP_CD", returnParamMap.get("CNL_ACP_WAY_TP_CD"));
			result = mypageClaimMapper.updateRtnOrdOrdBscD(paramMap);
		}
		if (result < 1){
//			throw OrderBizRuntimeException.create("ord.warning.125", new String[] {"ORD_ORD_BSC_D update"});
			throw new RestException(HttpStatus.BAD_REQUEST, "");
		}
	}

	// 원주문 상품 업데이트 (반품취소)
	public void updateRtnOrdOrdPrdD(MypageOrderReturnRVO returnRVO, Map<String, Object> returnParamMap) throws RestException{
		int result = 0;
		Map<String, Object> paramMap = new HashMap<String, Object>();
		String ordClsfCd = String.valueOf(returnParamMap.get("ORD_CLSF_CD"));
		if("31".equals(ordClsfCd)) { //반품취소
			paramMap.put("RTN_CNL_QTY", returnRVO.getOrdQty());
			paramMap.put("ORD_ID", returnRVO.getOrgOrdId());
			paramMap.put("ORD_SEQ", returnRVO.getOrgOrdSeq());
			result = mypageClaimMapper.updateOrdOrdPrdD(paramMap);
		}
		if (result < 1)
//			throw OrderBizRuntimeException.create("ord.warning.125", new String[] {"ORD_ORD_PRD_D update"});
			throw new RestException(HttpStatus.BAD_REQUEST, "저장에 실패했습니다.");
	}


	// 적립금 처리 (반품취소)
	public void saveAmtProc(List<MypageOrderReturnRVO> returnRVOList, Map<String, Object> returnParamMap) throws RestException{
		MypageOrderReturnRVO returnRVO = new MypageOrderReturnRVO();
		List<Map<String, Object>> orgSaveamtList = null; // 적립금부여리스트


		for (int i = 0; i < returnRVOList.size(); i++) {
			returnRVO = returnRVOList.get(i);

			// 반품취소 이고 적립금대상 또는 적립금완료 이면서 적립금 부여금액이 0보다 클 경우
			if (returnParamMap.get("ORD_CLSF_CD") != null && "31".equals(returnParamMap.get("ORD_CLSF_CD")) && returnRVO.getPnTrtTpCd() != null && ("00".equals(returnRVO.getPnTrtTpCd()) || "10".equals(returnRVO.getPnTrtTpCd()))
					&& Integer.parseInt(String.valueOf(returnRVO.getPnAlwnAmt())) > 0) {

				// 적립대상및 완료건만 처리(PN_TRT_TP_CD - 00:대상, 10:완료)

				// 적립금 유효기간 만료여부조회.
				String saveamtExpireYn = mypageOrderMapper.getSaveamtExpireYn(returnRVO);

				if ("N".equals(saveamtExpireYn)) {

					// 원 적립금부여건 조회
					Map<String, Object> searchSaveamtMap = new HashMap<String, Object>();
					searchSaveamtMap.put("CST_ID", returnRVO.getCstId());
					searchSaveamtMap.put("ORD_ID", returnRVO.getOrdId());
					searchSaveamtMap.put("ORD_SEQ", returnRVO.getOrdSeq());

					//부여취소 데이터를 조회한다
					orgSaveamtList = mypageOrderMapper.selectOrdPnCntChkRtnList(searchSaveamtMap);

					if (orgSaveamtList != null) {
						for (int h = 0; h < orgSaveamtList.size(); h++) {
							Map<String, Object> ordCstPnAlwnUseD = orgSaveamtList.get(h);
							//원건(부여건)의 처리상태를 조회한다
							Map<String, Object> hngYnMap = mypageOrderMapper.getOrdCstPnMHngYn(ordCstPnAlwnUseD);
							String hngYn = (String)hngYnMap.get("HNG_YN");
							String ordId = (String)hngYnMap.get("ORD_ID");
							String ordSeq = (String)hngYnMap.get("ORD_SEQ");

							if (hngYn.equals("Y") && ("000".equals(ordCstPnAlwnUseD.get("INT_ALWN_STT_SEQ").toString().substring(0, 3))) ) {//부여취소 건이 AS-IS 데이터 일시
								int pnAmt = Integer.parseInt(String.valueOf(hngYnMap.get("PN_AMT")));
								int cancelPnAmt = Integer.parseInt(String.valueOf(ordCstPnAlwnUseD.get("PN_AMT")));

								if(pnAmt == cancelPnAmt) {
									int result = 0;
									//1-1. 적립금 부여내역 업데이트  : (처리여부를 'N', 적립금부여잔여금액을 반품금액 만큼, 적립금소진구분코드(PN_EXHS_TP_CD)를 '0'으로 업데이트 한다 )
									Map<String, Object> updateSaveamtMap = new HashMap<String, Object>();
									updateSaveamtMap.put("CST_ID", ordCstPnAlwnUseD.get("CST_ID"));
									updateSaveamtMap.put("PN_ALWN_STT_SEQ", ordCstPnAlwnUseD.get("INT_ALWN_STT_SEQ"));//
									updateSaveamtMap.put("SAVE_AMT", Integer.parseInt(String.valueOf(ordCstPnAlwnUseD.get("PN_AMT"))));
									updateSaveamtMap.put("MDFPR_ID", returnParamMap.get("MDFPR_ID"));
									result = mypageOrderMapper.updateOrdCstPnAlwnXHngYn(updateSaveamtMap);
									if (result < 1)
//										throw OrderBizRuntimeException.create("ord.warning.125", new String[] {"updateOrdCstPnAlwnXHngYn update"});
										throw new RestException(HttpStatus.BAD_REQUEST, "적립금 저장에 실패했습니다.");

									//1-2. 적립금 마스터 업데이트  : 부여예정적립금액(ALWN_ARR_PN_AMT)을 반품금액만큼 업데이트
									// 적립금 마스터 업데이트 x 실제 적립금부여/사용 내역을 실시간반영하고 있지 x

									//1-3. 원 부여건 주문상세 업데이트 : 적립금대상구분코드(PN_TRT_TP_CD) -> 00
									Map<String, Object> updateOrdOrdBscDMap = new HashMap<String, Object>();
									updateOrdOrdBscDMap.put("ORD_ID", ordId);
									updateOrdOrdBscDMap.put("ORD_SEQ", ordSeq);
									updateOrdOrdBscDMap.put("MDFPR_ID", returnParamMap.get("MDFPR_ID"));
									result = mypageOrderMapper.updateOrdOrdBscDPnTrtTpCdAsIs(updateOrdOrdBscDMap);
								} else {
									int result = 0;
									// 2-1. 적립금 부여내역 업데이트 : (적립금부여잔여금액을 부여취소의 반품금액 만큼 더해준다)
									Map<String, Object> updateSaveamtMap = new HashMap<String, Object>();
									updateSaveamtMap.put("PN_EXHS_TP_CD", "0");//0	진행
									updateSaveamtMap.put("SAVE_AMT", Integer.parseInt(String.valueOf(ordCstPnAlwnUseD.get("PN_AMT"))));
									updateSaveamtMap.put("MDFPR_ID", returnParamMap.get("MDFPR_ID"));
									updateSaveamtMap.put("CST_ID", ordCstPnAlwnUseD.get("CST_ID"));
									updateSaveamtMap.put("PN_ALWN_STT_SEQ", ordCstPnAlwnUseD.get("INT_ALWN_STT_SEQ"));
									result = mypageOrderMapper.updateOrdCstPnAlwnUseD(updateSaveamtMap);
									if (result < 1)
//										throw OrderBizRuntimeException.create("ord.warning.125", new String[] {"updateOrdCstPnAlwnUseD update"});
										throw new RestException(HttpStatus.BAD_REQUEST, "적립금 저장에 실패했습니다.");
									// 2-2. 적립금 마스터 업데이트 : (전체부여적립금액, 사용가능 적립금엑을 부여취소의 반품금액 만큼 더해준다)
									// 적립금 마스터 업데이트 x 실제 적립금부여/사용 내역을 실시간반영하고 있지 x
								}

							}else {//부여취소 건이 TO-BE 데이터 일시
								int result = 0;

								//적립금 지급 전일시 기존 부여데이터 업데이트
								if (hngYn.equals("N")) {
									Map<String, Object> updateSaveamtMap = new HashMap<String, Object>();
									updateSaveamtMap.put("CST_ID", ordCstPnAlwnUseD.get("CST_ID"));
									updateSaveamtMap.put("PN_ALWN_STT_SEQ", ordCstPnAlwnUseD.get("INT_ALWN_STT_SEQ"));//
									updateSaveamtMap.put("PN_EXHS_TP_CD", "0");//0	진행
									updateSaveamtMap.put("SAVE_AMT", Integer.parseInt(String.valueOf(ordCstPnAlwnUseD.get("PN_AMT"))));
									updateSaveamtMap.put("MDFPR_ID", returnParamMap.get("MDFPR_ID"));

									result = mypageOrderMapper.updateOrdCstPnAlwnUseD(updateSaveamtMap);
									if (result < 1)
//										throw OrderBizRuntimeException.create("ord.warning.125", new String[] {"ORD_CST_PN_ALWN_X update"});
										throw new RestException(HttpStatus.BAD_REQUEST, "적립금 저장에 실패했습니다.");
								} else {//신규 부여취소 데이터 압데이트
									//적립금 부여 잔여금액이 0이고, 적립금 소진구분코드값이 '9'이면  적립금 지급 전에 반품접수건이 들어온거
									if(Integer.parseInt(String.valueOf(ordCstPnAlwnUseD.get("PN_ALWN_RM_AMT"))) == 0 && ordCstPnAlwnUseD.get("PN_EXHS_TP_CD").equals("9")) {
										Map<String, Object> updateSaveamtMap = new HashMap<String, Object>();
										updateSaveamtMap.put("CST_ID", ordCstPnAlwnUseD.get("CST_ID"));
										updateSaveamtMap.put("PN_ALWN_STT_SEQ", ordCstPnAlwnUseD.get("INT_ALWN_STT_SEQ"));//
										updateSaveamtMap.put("PN_EXHS_TP_CD", "0");//0	진행
										updateSaveamtMap.put("SAVE_AMT", Integer.parseInt(String.valueOf(ordCstPnAlwnUseD.get("PN_AMT"))));
										updateSaveamtMap.put("MDFPR_ID", returnParamMap.get("MDFPR_ID"));

										result = mypageOrderMapper.updateOrdCstPnAlwnUseD(updateSaveamtMap);
										if (result < 1)
//											throw OrderBizRuntimeException.create("ord.warning.125", new String[] {"ORD_CST_PN_ALWN_X update"});
											throw new RestException(HttpStatus.BAD_REQUEST, "적립금 저장에 실패했습니다.");
									}else {
										Map<String, Object> updateSaveamtMap = new HashMap<String, Object>();
										updateSaveamtMap.put("CST_ID", ordCstPnAlwnUseD.get("CST_ID"));
										updateSaveamtMap.put("PN_ALWN_STT_SEQ", ordCstPnAlwnUseD.get("PN_ALWN_STT_SEQ"));
										updateSaveamtMap.put("PN_EXHS_TP_CD", "9");//9	(-)부여
										updateSaveamtMap.put("SAVE_AMT", Integer.parseInt(String.valueOf(ordCstPnAlwnUseD.get("PN_ALWN_RM_AMT"))) * -1);
										updateSaveamtMap.put("MDFPR_ID", returnParamMap.get("MDFPR_ID"));

										result = mypageOrderMapper.updateOrdCstPnAlwnUseD(updateSaveamtMap);

										if (result < 1)
//											throw OrderBizRuntimeException.create("ord.warning.125", new String[] {"ORD_CST_PN_ALWN_X update"});
											throw new RestException(HttpStatus.BAD_REQUEST, "적립금 저장에 실패했습니다.");
									}
								}
							}
						}
					}
				}
			}
		}
	}

    /**
     * 반품상품 배송 조회
     * 조회된 결과 내 회수 완료 상태가 있을 경우 조건 비교하여 환불 완료인지 판단하여 리스트에 추가.
     *
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public MypageOrderDeliveryDetailsRVO getOrderReturnDeliveryInfo(MypageOrderDeliveryStatusInfoSVO svo) throws RestException {
        MypageOrderDeliveryDetailsRVO rvo = new MypageOrderDeliveryDetailsRVO();

        List<MypageOrderDeliveryStatusInfoRVO> dlvStatusInfo = mypageOrderMapper.getOrderDeliveryStatusInfo(svo);
        MypageOrderDeliveryCompanyInfoRVO dlvCompanyInfo = mypageOrderMapper.getOrderDeliveryCompanyInfo(svo);

        if (dlvStatusInfo != null && !dlvStatusInfo.isEmpty()) {
//            boolean isRefundComplete = dlvStatusInfo.stream()
//                    .anyMatch(item ->
//                            "30".equals(item.getOrdClsfCd()) &&
//                                    "60".equals(item.getOrdStsCd()) &&
//                                    ("1".equals(item.getRfnTpCd()) || "2".equals(item.getRfnTpCd()))
//                    );
//            if (isRefundComplete) {
//                MypageOrderDeliveryStatusInfoRVO newRow = new MypageOrderDeliveryStatusInfoRVO();
//                newRow.setOrdId(svo.getOrdId());
//                newRow.setOrdSeq(svo.getOrdSeq());
//                newRow.setOrdStsHsrSeq("99999");
//                newRow.setOrdClsfCd("30");
//                newRow.setOrdClsfCdNm("일반반품");
//                newRow.setOrdStsCd("00");
//                newRow.setOrdStsCdNm("환불완료");
//                newRow.setOrdStsDtm(dlvStatusInfo.get(0).getRfnHngDtm());
//                newRow.setRfnTpCd(dlvStatusInfo.get(0).getRfnTpCd());
//                newRow.setRfnHngDtm(dlvStatusInfo.get(0).getRfnHngDtm());
//
//                dlvStatusInfo.add(0, newRow);
//            }
        } else {
            throw new RestException(HttpStatus.BAD_REQUEST, "배송 이력 조회에 실패했습니다.");
        }

        rvo.setDeliveryCompanyInfo(dlvCompanyInfo);
        rvo.setDeliveryStatusInfo(dlvStatusInfo);

        return rvo;
    }

    /**
     * 교환 상품 배송 현황 조회
     * 파라미터로 조회 결과에 따라 교환 배송인지 교환 회수인지 구분하여 배송 현황 반환
     * 교환 배송 조회 -> 교환 배송 현황 반환
     * 교환 회수 조회 -> 교환 회수 현황 반환
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public MypageOrderDeliveryDetailsRVO getOrderExchangeDeliveryInfo(MypageOrderDeliveryStatusInfoSVO svo) throws RestException {
        MypageOrderDeliveryDetailsRVO rvo = new MypageOrderDeliveryDetailsRVO();
        LOG.info("svo: {}", svo);
        MypageOrderDeliveryStatusInfoSVO newSvo = mypageOrderMapper.getOrderExchangeOrdSeq(svo); // 주문유형(회수/배송)에 맞는 주문일련번호 설정
        LOG.info("newSvo: {}", newSvo);

        if (!Objects.equals(svo.getOrdId(), newSvo.getOrdId()) || !Objects.equals(svo.getOrdClsfCd(), newSvo.getOrdClsfCd())) {
            throw new RestException(HttpStatus.BAD_REQUEST, "조회 정보가 일치하지 않습니다.");
        }

        List<MypageOrderDeliveryStatusInfoRVO> dlvStatusInfo = mypageOrderMapper.getOrderDeliveryStatusInfo(newSvo);
        MypageOrderDeliveryCompanyInfoRVO dlvCompanyInfo = mypageOrderMapper.getOrderDeliveryCompanyInfo(newSvo);

        if (dlvStatusInfo == null || dlvStatusInfo.isEmpty()) {
            throw new RestException(HttpStatus.BAD_REQUEST, "배송 이력 조회에 실패했습니다.");
        }

        rvo.setDeliveryCompanyInfo(dlvCompanyInfo);
        rvo.setDeliveryStatusInfo(dlvStatusInfo);

        return rvo;
    }

	/**
	 * KSHOPSR-19053 배송지 마스킹 필드 존재 여부 확인
	 * @param svo 배송지 변경 정보
	 * @return 마스킹 필드 존재 여부
	 */
	private boolean hasMaskedDeliveryFields(ChangeDeliveryDetailSVO svo) {
		return (StringUtil.isNotEmpty(svo.getCngNm()) && svo.getCngNm().contains("*"))
			|| (StringUtil.isNotEmpty(svo.getCngMblTelno()) && svo.getCngMblTelno().contains("*"))
			|| (StringUtil.isNotEmpty(svo.getInputDtlAddr()) && svo.getInputDtlAddr().contains("*"))
			|| (StringUtil.isNotEmpty(svo.getRnmDtlAddr()) && svo.getRnmDtlAddr().contains("*"))
			|| (StringUtil.isNotEmpty(svo.getLnmDtlAddr()) && svo.getLnmDtlAddr().contains("*"));
	}

	/**
	 * KSHOPSR-19053 마스킹된 배송지 필드를 원본으로 복원
	 * @param svo 배송지 변경 정보
	 * @param cstId 고객ID
	 */
	private void restoreMaskedDeliveryFields(ChangeDeliveryDetailSVO svo, String cstId) throws RestException {
		if (StringUtil.isEmpty(svo.getCstDlvAddrId())) {
			throw new RestException(HttpStatus.BAD_REQUEST, "배송지 정보를 확인해 주세요.");
		}

		OrderDeliverySVO queryVo = new OrderDeliverySVO();
		queryVo.setCstDlvAddrId(svo.getCstDlvAddrId());
		queryVo.setCstId(cstId);
		OrderDeliverySVO original = mypageClaimMapper.selectOrdCstDlvAddrDetail(queryVo);

		if (original == null) {
			throw new RestException(HttpStatus.BAD_REQUEST, "배송지 정보를 확인해 주세요.");
		}

		if (StringUtil.isNotEmpty(svo.getCngNm()) && svo.getCngNm().contains("*")) {
			svo.setCngNm(original.getCngNm());
		}

		if (StringUtil.isNotEmpty(svo.getCngMblTelno()) && svo.getCngMblTelno().contains("*")) {
			svo.setCngMblTelno(original.getCngMblTelno());
			svo.setCngMblIfyTelno(original.getCngMblIfyTelno());
			svo.setCngMblTelofTelNo(original.getCngMblTelofTelNo());
			svo.setCngMblEchTelNo(original.getCngMblEchTelNo());
		}

		if ((StringUtil.isNotEmpty(svo.getInputDtlAddr()) && svo.getInputDtlAddr().contains("*"))
			|| (StringUtil.isNotEmpty(svo.getRnmDtlAddr()) && svo.getRnmDtlAddr().contains("*"))
			|| (StringUtil.isNotEmpty(svo.getLnmDtlAddr()) && svo.getLnmDtlAddr().contains("*"))) {
			svo.setInputZipNo(original.getRnmZipNo());
			svo.setInputBscAddr(original.getRnmBscAddr());
			svo.setInputDtlAddr(original.getRnmDtlAddr());
			svo.setRnmZipNo(original.getRnmZipNo());
			svo.setRnmBscAddr(original.getRnmBscAddr());
			svo.setRnmDtlAddr(original.getRnmDtlAddr());
			svo.setLnmZipNo(original.getLnmZipNo());
			svo.setLnmBscAddr(original.getLnmBscAddr());
			svo.setLnmDtlAddr(original.getLnmDtlAddr());
		}
	}
}
