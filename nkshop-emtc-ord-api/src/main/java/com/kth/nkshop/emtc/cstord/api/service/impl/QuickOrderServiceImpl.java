package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.util.*;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.AlphaPayMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.QuickOrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.TempOrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.QuickOrderService;
import com.kth.nkshop.emtc.cstord.api.service.TempOrderService;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderCstPayMnsRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetProductRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetSVO;
import com.kth.nkshop.emtc.domain.ord.order.ProductPaymentPSSRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.domain.ord.quickOrder.QuickOrderInfoRVO;


@Service
public class QuickOrderServiceImpl implements QuickOrderService {
	private static final Logger LOG = LoggerFactory.getLogger(QuickOrderServiceImpl.class);

	@Autowired
	private TempOrderMapper tempOrderMapper;
	
	@Autowired
	private AlphaPayMapper alphaPayMapper;
	
	@Autowired
	protected OrderMapper orderMapper;
	
	@Autowired
	protected QuickOrderMapper quickOrderMapper;
	
	@Autowired
	private TempOrderService tempOrderService;
	
	private final ObjectMapper objectMapper = new ObjectMapper();

	@Override
	public QuickOrderInfoRVO getQuickOrderInfo(@Valid Map<String, Object> requestMap) {
		
		QuickOrderInfoRVO quickOrderInfoRVO = new QuickOrderInfoRVO();
		
		ProductPaymentPSSRVO ProductPaymentPSSRVO = objectMapper.convertValue(requestMap.get("productPaymentPSSRVO"), ProductPaymentPSSRVO.class);

		String cstId = requestMap.get("cstId").toString();
		
		//해당 함수 priavate => public 로 변경되어야 함
		List<String> pssList = tempOrderService.getProductPaymentPSSList(ProductPaymentPSSRVO);
        if(pssList.size() > 0) {
        	quickOrderInfoRVO.setCstPayMns(tempOrderMapper.selectCustomerPayMns(cstId, pssList, null));
        } else {
        	quickOrderInfoRVO.setCstPayMns(new OrderCstPayMnsRVO() );
        }
        
        /* 배송지목록 조회 */
		CustomerDeliveryAddressSVO customerDeliveryAddressSVO = new CustomerDeliveryAddressSVO();
		customerDeliveryAddressSVO.setCstId(cstId);
		List<CustomerDeliveryAddressDetailRVO> addrListRVO = alphaPayMapper.selectListQuickPayDlvrAddr(customerDeliveryAddressSVO);

		if(addrListRVO == null || addrListRVO.size() == 0) {
			addrListRVO = new ArrayList<CustomerDeliveryAddressDetailRVO>();
		}
		quickOrderInfoRVO.setAddrList(addrListRVO);
		
		/* 적립금 조회 */
		SavePointSummarySVO savePointSummarySVO = new SavePointSummarySVO();
		savePointSummarySVO.setCustId(cstId);
		SavePointSummaryRVO savePointSummaryRVO = alphaPayMapper.selectOneQuickPaySavePoint(savePointSummarySVO);
		quickOrderInfoRVO.setSavePoint(savePointSummaryRVO);

		/* 알파포인트 조회 */
//		AlphaPointSummarySVO alphaPointSummarySVO = new AlphaPointSummarySVO();
//		alphaPointSummarySVO.setCstId(cstId);
//		AlphaPointSummaryRVO alphaPointSummaryRVO = alphaPayMapper.selectOneQuickPayAlphaPoint(alphaPointSummarySVO);
//		quickOrderInfoRVO.setAlphaPoint(alphaPointSummaryRVO);
		
		quickOrderInfoRVO.setQuickOrderPossible(this.getQuickOrderPossibleYN(cstId, requestMap.get("tmpOrdSeq").toString(), addrListRVO));
		LOG.info("퀵결제 가능 여부 setQuickOrderPossible :{}", quickOrderInfoRVO.isQuickOrderPossible());
		//20250410 요건추가 - 배송지가 20건이상인 경우 주문서로 이동하도록 함
//		getQuickOrderPossibleYN 안에서 체크 (위치 수정)
//		if(addrListRVO.size() >= 20) {
//			quickOrderInfoRVO.setQuickOrderPossible(false);
//		}
		
		quickOrderInfoRVO.setOrderPayMnsBenefitList(tempOrderMapper.selectOrderPayMnsBenefitList());
		
		//앱카드 인증정보 정보 존재 여부 확인
		List<Map> appCardAuthInfoList = quickOrderMapper.selectAppCardAuthInfo(cstId);
		if(appCardAuthInfoList == null || appCardAuthInfoList.size() == 0) {
			quickOrderInfoRVO.setAppCardAuth(false);
		} else {
			quickOrderInfoRVO.setAppCardAuth(true);
		}
		
		return quickOrderInfoRVO;
		
	}
	
	/** 퀵결제 대상 주문/상품 가능
	 * - e쿠폰상품, 상담상품, 해외배송상품, 환금성 상품, 선물하기주문, 제3자 제공동의상품 제외
	 * - 새벽배송 제외 로직은 기존대로 넣도록 함.
	 * @param cstId
	 * @param tmpOrdSeq
	 * @return
	 * @throws RestException
	 */
	private boolean getQuickOrderPossibleYN(String cstId, String tmpOrdSeq, List<CustomerDeliveryAddressDetailRVO> addrListRVO) {

		// K쇼핑 회원체크
		if (StringUtil.isEmpty(cstId)) {
			return false;
		}
		// 전시공통관리 퀵결제 여부
		String appCardShowYn = quickOrderMapper.selectAppCardShowYn();
		if(StringUtil.isEmpty(appCardShowYn) || "N".equals(appCardShowYn) ) {
			return false;
		}

		OrderSheetSVO ssvo = new OrderSheetSVO();
		ssvo.setCstId(cstId);
		ssvo.setTmpOrdSeq(Integer.valueOf(tmpOrdSeq));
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
			//해외배송상품
			if (CodeConstants.YN_Y.equals(productRVO.getOssDrctPrchYn())) {
				return false;
			}

			// 환금성 상품
			if (("75".equals(productRVO.getPrdLclsId()) && "01".equals(productRVO.getPrdMclsId())) || "90".equals(productRVO.getPrdLclsId())) {
				return false;
			}
			// 제3자 정보제공동의 필요상품
			if (StringUtil.isNotEmpty(productRVO.getN3pInfoPrvsClsfCd()) && !"00".equals(productRVO.getN3pInfoPrvsClsfCd())) {
				return false;
			}
		}

		// 새벽배송 상품인지 체크
		if (oasisPrdList != null && oasisPrdList.size() > 0) {
			for (CommCodeVO code : oasisPrdList) {
				LOG.info("새벽배송여부 상품:{}", code.getCode());
				if (prdList.contains(code.getCode())) {
					return false;
				}
			}
		}

		OrderSheetProductRVO orderSheetProductRVO = orderSheetProductList.get(0);
		//E쿠폰 상품 또는 상담상품
//		if ("Y".equals(orderSheetProductRVO.getEcpnPrdYn()) || CodeConstants.PRD_SP_TP_CD_10.equals(orderSheetProductRVO.getPrdSpTpCd())) {
		// E쿠폰 상품도 퀵결제 가능으로 변경 2025.08.11
		if (CodeConstants.PRD_SP_TP_CD_10.equals(orderSheetProductRVO.getPrdSpTpCd())) {
			return false;
		}
		//20250410 요건추가 - 배송지가 20건이상인 경우 주문서로 이동하도록 함
		// 20250811 배송지가 없을 경우 주문서로 이동, E쿠폰은 제외
		boolean isEmptyAddrList = addrListRVO.size() == 0;
		boolean isTooManyAddr = addrListRVO.size() >= 20;
		// E쿠폰 여부
		boolean isEcpn = "Y".equals(orderSheetProductRVO.getEcpnPrdYn());

		if((isEmptyAddrList || isTooManyAddr) && !isEcpn) {
			return false;
		}

		return true;
	}

	/**
	 * 마스킹 없는 배송지 목록 조회
	 * @param requestMap
	 * @return
	 */
	@Override
	public List<CustomerDeliveryAddressDetailRVO> quickPayDlvrAddr(@Valid Map<String, Object> requestMap){
		/* 배송지목록 조회 */
		CustomerDeliveryAddressSVO customerDeliveryAddressSVO = new CustomerDeliveryAddressSVO();
		customerDeliveryAddressSVO.setCstId(requestMap.get("cstId").toString());
		List<CustomerDeliveryAddressDetailRVO> addrListRVO = alphaPayMapper.selectListQuickPayDlvrAddr(customerDeliveryAddressSVO);
		return addrListRVO;
	}


}
