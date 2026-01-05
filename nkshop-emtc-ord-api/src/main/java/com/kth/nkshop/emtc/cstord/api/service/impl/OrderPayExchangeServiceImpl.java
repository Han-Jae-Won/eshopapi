package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.kth.nkshop.emc.common.util.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.OrderPgRestException;
import com.kth.nkshop.emc.common.exception.OrderRestException;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.DeliveryFeeMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageClaimMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageOrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderPayMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.PresentOrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.MailService;
import com.kth.nkshop.emtc.cstord.api.service.MessageService;
import com.kth.nkshop.emtc.cstord.api.service.StockService;
import com.kth.nkshop.emtc.domain.cst.mail.MailSVO;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimExchangeProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimExchangeRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimExchangeSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeProductSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderProductSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockFunCallSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockSVO;

@Service
public class OrderPayExchangeServiceImpl extends OrderPayServiceAbstract {
	
	private static final Logger orderLog = LoggerFactory.getLogger("order.OrderPayExchangeServiceImpl");

	private static final Logger LOG = LoggerFactory.getLogger(OrderPayExchangeServiceImpl.class);
	
    @Autowired
    private MailService mailService;
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private StockService stockService;
    
	@Autowired
	private OrderPayMapper orderPayMapper;
    
    @Autowired
    private MypageOrderMapper mypageOrderMapper;

    @Autowired
    private MypageClaimMapper mypageClaimMapper;
    
	@Autowired
	private DeliveryFeeMapper deliveryFeeMapper;
	
	@Autowired
    private PresentOrderMapper presentOrderMapper;
	
	@Autowired
	private MypageOrderServiceImpl mypageOrderService;

    @Override
    public void insertTempOrderEct(TempOrderSaveSVO tempOrderSaveSVO) throws RestException {
        MypageClaimExchangeSVO svo = (MypageClaimExchangeSVO) tempOrderSaveSVO;
        
        // 시스템ID set
        if ("005".equals(svo.getMdaTpCd())) {
            CommonUtil.setMcSystemId(svo);
        } else {
            CommonUtil.setEcSystemId(svo);
        }
        
        List<MypageClaimExchangeProductSVO> exchangeList = svo.getExchangeList();
        
        
        // 주문 결제상세 목록
 		MypageOrderDetailSVO detailSvo = new MypageOrderDetailSVO();
 		detailSvo.setOrdId(svo.getOrdId());
 		List<MypageOrderPayRVO> payList = mypageOrderMapper.selectOrderPay(detailSvo);
 		
 		// KSHOPSR-11420 pg역환 개발(TV리모컨결제에 대한 방어 처리 추가)
		if (!mypageOrderService.getEmcCancelPssInfo(payList)) {
			throw new RestException(HttpStatus.BAD_REQUEST, "해당 주문은 교환 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
		}
		
		// 0.재고 및 교환가능여부 체크
		for (MypageClaimExchangeProductSVO productSVO : exchangeList) {
			String claimPssYn = mypageClaimMapper.getClaimPssYn(productSVO);
			if (claimPssYn == null || !CodeConstants.YN_Y.equals(claimPssYn)) {
				// KSHOPSR-11285 pg역환 개발 (이니시스, KCP 취소/교환/환불 불가 처리) 문구 변경
				throw new RestException(HttpStatus.BAD_REQUEST, "해당 주문은 교환 하실 수 없습니다. 고객센터(1899-2211)로 문의해 주세요.");
			}

			// 교환 접수 시 원주문의 주문번호/주문일련번호/주문수량을 확인하여 이미 교환접수가 진행된 상태인 경우 추가 교환접수 진행되지 않도록 방어코드 추가 2022-06-20 by Andrew Kim
			// 원 주문의 주문번호와 주문일련번호로 조회 시 교환 신청이 접수된 수량이 원 주문의 주문수량과 동일하거나 더 많을 경우 이미 교환 접수가 진행된 건으로 판단
			// 상품코드와 상품 단품의 일련번호는 교환 시 변경이 가능한 값이므로 판단 대상에서 제외
			String exchangePssYn = "";
			Map<String, Object> chkMap = new HashMap<String, Object>();
			Map<String, Object> paramMap = new HashMap<String, Object>();

			paramMap.put("orgOrdId", String.valueOf(productSVO.getOrdId()));
			paramMap.put("orgOrdSeq", String.valueOf(productSVO.getOrdSeq()));

			chkMap = mypageClaimMapper.getExchangePssYn(paramMap);

			if(null != chkMap && 0 < chkMap.size()) {
				exchangePssYn = String.valueOf(chkMap.get("PSS_YN"));

				if(null != exchangePssYn && !"".equals(exchangePssYn) && 0 < exchangePssYn.length() && "N".equals(exchangePssYn)) {
					throw new RestException(HttpStatus.BAD_REQUEST, "이미 교환 신청이 접수된 상품은 중복으로 교환 접수를 하실 수 없습니다.");
				}
			}
			
            StockSVO stockVo = new StockSVO();
            stockVo.setDpPrdId(productSVO.getPrdId());
            stockVo.setUntSeq(productSVO.getNewUntSeq());
            if (StringUtils.isEmpty(productSVO.getPkprdYn()) || ("N").equals(productSVO.getPkprdYn())) {
                stockVo.setPkprdYn("N");
            } else {
                stockVo.setPkprdYn("Y");
                stockVo.setPkprdId(productSVO.getPkprdId());
            }

            // 매입유형 혼합편성체계에서 교환 주문인 경우 재고 조회 시 전시상품코드가 아닌 상품코드로 조회가 되어야 해서 구분 코드 추가 2021-10-26 by Andrew Kim
			stockVo.setExchangeYn("YY");
			
			// KSHOPSR-11663 예약판매 프로세스 개선 - 교환인경우 재고조회시  FN_GET_ORD_PSS_QTY 주문유형코드 파라미터 추가
			stockVo.setStockOrdClsfCd(CodeConstants.ORD_CLSF_40);
        	

            List<StockRVO> prdUntStockList = stockService.getProductOrdPssQty(stockVo);
            if (prdUntStockList != null && !prdUntStockList.isEmpty()) {
            	boolean isStock = false;
            	
            	for (StockRVO stockRVO : prdUntStockList) {
        			if (stockRVO.getMaxOrdPssQty() > 0 && stockRVO.getMaxOrdPssQty() >=  productSVO.getNewUntQty()) {//KSHOPSR-1232 주문가능수량 체크는 실제주문수량으로 체크.  
        				productSVO.setSplyPlanId(stockRVO.getSplyPlanId());
            			productSVO.setSplyPlanDtlSeq(stockRVO.getSplyPlanDtlSeq());
            			isStock = true;
            			break;
            		}
            	}
            	
            	if (!isStock) {
            		orderLog.info("addTempOrderExchangeProduct custId : {}, ordId : {}, untPrdId : {}, message : {}", tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getOrdId(), productSVO.getNewUntPrdId(), "교환가능 재고가 없습니다.");
                    throw new RestException(HttpStatus.BAD_REQUEST, "교환 신청한 옵션의 재고 수량이 부족하여 교환신청이 정상적으로 처리되지 않았습니다.");
            	}
            }else {            	
                orderLog.info("addTempOrderExchangeProduct custId : {}, ordId : {}, untPrdId : {}, message : {}", tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getOrdId(), productSVO.getNewUntPrdId(), "교환가능 재고가 없습니다.");
                throw new RestException(HttpStatus.BAD_REQUEST, "교환 신청한 옵션의 재고 수량이 부족하여 교환신청이 정상적으로 처리되지 않았습니다.");
            }
		}
        
        mypageClaimMapper.deleteTempOrderDetail(svo);

        int tmpOrdSeq = tempOrderMapper.selectTempOrderSeq();
        tempOrderSaveSVO.setTmpOrdSeq(tmpOrdSeq);
		
		//임시 테이블 배송지 저장
        for (TempOrderDeliverySVO tempOrderDeliverySVO : svo.getDeliveryList()){
        	// KSHOPSR-19053 배송지 마스킹 검증 - 마스킹된 값이 전송된 경우 기존 배송지에서 원본 조회
        	if (hasMaskedTempDeliveryFields(tempOrderDeliverySVO)) {
        		restoreMaskedTempDeliveryFields(tempOrderDeliverySVO, svo.getCstId());
        	}

        	if (StringUtils.isEmpty(tempOrderDeliverySVO.getCstDlvAddrId())) {
                tempOrderDeliverySVO.setTmpOrdSeq(tempOrderSaveSVO.getTmpOrdSeq());
                tempOrderDeliverySVO.setCstId(svo.getCstId());
                tempOrderDeliverySVO.setInstprId(svo.getInstprId());
                tempOrderDeliverySVO.setNewDlvpYn(CodeConstants.YN_Y);
                
                //배송지 저장
                tempOrderMapper.insertTmpOrderDelivery(tempOrderDeliverySVO);
                
                for (MypageClaimExchangeProductSVO productSVO : exchangeList) {
        			if ("rtn".equals(tempOrderDeliverySVO.getDlvType())) {
        				productSVO.setRtnCstDlvAddrId("T"+tempOrderDeliverySVO.getTmpOrdDlvpSeq());
        	            productSVO.setRtnDlvMsgTpCd(tempOrderDeliverySVO.getDlvMsgTpCd());
        	            productSVO.setRtnDlvMsgCnn(tempOrderDeliverySVO.getDlvMsgCnn());
        			}else {
        				productSVO.setExnCstDlvAddrId("T"+tempOrderDeliverySVO.getTmpOrdDlvpSeq());
        				productSVO.setExnDlvMsgTpCd(tempOrderDeliverySVO.getDlvMsgTpCd());
        				productSVO.setExnDlvMsgCnn(tempOrderDeliverySVO.getDlvMsgCnn());
        			}
        		}
        	}else {
        		for (MypageClaimExchangeProductSVO productSVO : exchangeList) {
        			if ("rtn".equals(tempOrderDeliverySVO.getDlvType())) {
        				productSVO.setRtnCstDlvAddrId(tempOrderDeliverySVO.getCstDlvAddrId());
        	            productSVO.setRtnDlvMsgTpCd(tempOrderDeliverySVO.getDlvMsgTpCd());
        	            productSVO.setRtnDlvMsgCnn(tempOrderDeliverySVO.getDlvMsgCnn());
        			}else {
        				productSVO.setExnCstDlvAddrId(tempOrderDeliverySVO.getCstDlvAddrId());
        				productSVO.setExnDlvMsgTpCd(tempOrderDeliverySVO.getDlvMsgTpCd());
        				productSVO.setExnDlvMsgCnn(tempOrderDeliverySVO.getDlvMsgCnn());
        			}
        		}
        	}
        }
        
        for (MypageClaimExchangeProductSVO productSVO : exchangeList) {
            //교환주문 임시주문상세
            productSVO.setTmpOrdSeq(tmpOrdSeq);
            productSVO.setInstprId(svo.getInstprId());
            productSVO.setMdfprId(svo.getMdfprId());
            productSVO.setCstDlvAddrId(productSVO.getExnCstDlvAddrId());
            productSVO.setDlvMsgTpCd(productSVO.getExnDlvMsgTpCd());
            productSVO.setDlvMsgCnn(productSVO.getExnDlvMsgCnn());
            mypageClaimMapper.insertTempOrderDetail(productSVO);

            //교환회수 임시주문상세
            productSVO.setTmpOrdSeq(tmpOrdSeq);
            productSVO.setInstprId(svo.getInstprId());
            productSVO.setMdfprId(svo.getMdfprId());
            productSVO.setCstDlvAddrId(productSVO.getRtnCstDlvAddrId());
            productSVO.setDlvMsgTpCd(productSVO.getRtnDlvMsgTpCd());
            productSVO.setDlvMsgCnn(productSVO.getRtnDlvMsgCnn());
            mypageClaimMapper.insertTempOrderDetail(productSVO);
        }
    }

    public String getMerchantData(TempOrderSaveSVO tempOrderSaveSVO, PgMidInfoRVO pgMidInfoRVO) {
        return String.format("tmpOrdSeq=%s^payMnsCtlId=%s^pgCoId=%s^ordId=%s^cashRcpApplNoTpCd=%s^crypApplNo=%s^mid=%s^shopKey=%s^rlTotalOrdAmt=%s^acpWayTpCd=%s^useAlphaPnAmt=%s"
                , tempOrderSaveSVO.getTmpOrdSeq()
                , pgMidInfoRVO.getPayMnsCtlId()
                , pgMidInfoRVO.getPgCoId()
                , tempOrderSaveSVO.getOrdId()
                , tempOrderSaveSVO.getCashRcpApplNoTpCd()
                , tempOrderSaveSVO.getCrypApplNo()
                , pgMidInfoRVO.getMid()
                , pgMidInfoRVO.getShopKey()
                , tempOrderSaveSVO.getRlTotalOrdAmt()
                , tempOrderSaveSVO.getAcpWayTpCd()
                ,tempOrderSaveSVO.getUseAlphaPnAmt() == null ? BigDecimal.ZERO : tempOrderSaveSVO.getUseAlphaPnAmt()
        );
    }

    @Override
    public OrderMasterSVO getOrderData(PayTransVO payTransVO) throws RestException {
        OrderMasterSVO orderMasterSVO = new OrderMasterSVO();
        orderMasterSVO.setOrdId(payTransVO.getOrdId());
        orderMasterSVO.setCstId(payTransVO.getCstId());
        orderMasterSVO.setOrdMdaTpCd(payTransVO.getOrdMdaTpCd());
        orderMasterSVO.setIpAddr(payTransVO.getIpAddr());
        orderMasterSVO.setNonCstNm(payTransVO.getNonCstNm());
        orderMasterSVO.setNonCstPhoneNo(payTransVO.getNonCstPhoneNo());
        orderMasterSVO.setNonCstEmail(payTransVO.getNonCstEmail());
        orderMasterSVO.setAcpWayTpCd(payTransVO.getAcpWayTpCd());
        orderMasterSVO.setInstprId(payTransVO.getInstprId());
        orderMasterSVO.setMdfprId(payTransVO.getMdfprId());
        
        List<OrderDeliverySVO> orderDeliveryList = new ArrayList<OrderDeliverySVO>();
        OrderDeliverySVO orderDeliverySVO = new OrderDeliverySVO();
        orderDeliverySVO.setTmpOrdSeq(payTransVO.getTmpOrdSeq());
        
        List<OrderProductSVO> orderProductList = mypageClaimMapper.seleteTempOrderDetail(payTransVO.getTmpOrdSeq());
        orderDeliverySVO.setOrderProductList(orderProductList);
        orderDeliveryList.add(orderDeliverySVO);
        
        orderMasterSVO.setOrderDeliveryList(orderDeliveryList);
        
        return orderMasterSVO;
    }

    @Override
    public void orderReceipt(OrderMasterSVO orderMasterSVO, PayTransVO payTransVO) throws RestException {
    	BigDecimal totalDlvfAmt = BigDecimal.ZERO;
    			
    	MypageClaimExchangeRVO mypageClaimExchangeRVO = new MypageClaimExchangeRVO();
    	
    	MypageClaimExchangeSVO mypageClaimExchangeSVO = new MypageClaimExchangeSVO();
    	BeanUtils.copyProperties(orderMasterSVO, mypageClaimExchangeSVO);
    	
    	List<OrderDeliverySVO> orderDeliveryList = orderMasterSVO.getOrderDeliveryList();
    	List<MypageClaimExchangeProductSVO> exchangeList = new ArrayList<MypageClaimExchangeProductSVO>();
    	MypageClaimExchangeProductSVO exnPrd = new MypageClaimExchangeProductSVO();
    	
    	 // 선물하기 주문인지 조회 
        String orderType = CommonConstants.ORDER_TYPE_OD;
        int presentOrdCnt = presentOrderMapper.selectExchangePresentOrdCnt(payTransVO);
        if (presentOrdCnt > 0) {
        	orderType = CommonConstants.ORDER_TYPE_PRESENT;
        }
        orderMasterSVO.setOrderType(orderType);
        
    	if (orderDeliveryList.size() > 0) {
    		OrderDeliverySVO deliveryInfo = orderDeliveryList.get(0);
    		List<OrderProductSVO> prdList = deliveryInfo.getOrderProductList();
    		for (int i=0; i < prdList.size(); i++) {
    			OrderProductSVO prd = prdList.get(i);
    			
    			// 신규배송지 등록
    			if (StringUtils.startsWith(prd.getCstDlvAddrId(), "T")) {
    				deliveryInfo.setCstId(orderMasterSVO.getCstId());
    				deliveryInfo.setTmpOrdDlvpSeq(Integer.parseInt(prd.getCstDlvAddrId().substring(1, prd.getCstDlvAddrId().length())));
    				
    				if("Y".equals(mypageClaimMapper.selectCstDlvBscAddrYn(deliveryInfo))) {
    					//기존 기본고객주소 삭제
    					Map<String, Object> insertAddrMap = new HashMap<String, Object>();
                        insertAddrMap.put("cstId", orderMasterSVO.getCstId());
                        insertAddrMap.put("mdfprId", orderMasterSVO.getMdfprId());
    					orderPayMapper.updateCstDlvBscAddrYn(insertAddrMap);
    				}
    				
    				mypageClaimMapper.insertOrdCstDlvAddrDetail(deliveryInfo);
    				
    				prd.setNewCstDlvAddrId(prd.getCstId()+deliveryInfo.getDlvAddrSeq());
    			}
    			
    			if (i%2 == 0) {
    				exnPrd = new MypageClaimExchangeProductSVO();
    				BeanUtils.copyProperties(prd, exnPrd);
    				exnPrd.setOrdId(orderMasterSVO.getOrdId());
    				exnPrd.setNewUntPrdId(prd.getUntPrdId());
    				exnPrd.setNewUntQty(prd.getOrdQty());

    				/** 우선 제외 처리 2021-10-06 by Andrew Kim
    				if(null != prd) {
    					Map<String, Object> paramMap = new HashMap<String, Object>();
    					paramMap.put("prdId", prd.getPrdId());

    					Map<String, Object> resultMap = new HashMap<String, Object>();
    					resultMap = mypageClaimMapper.selectPrdDlrInfo(paramMap);

    					if(null != resultMap) {
							// KSHOPSR-4990 매입방법이 직매입이거나 배송유형이 직택배/센터배송인 경우 업체코드를 kth 코드(100001) 로 넣도록 변경 2021-10-06 by Andrew Kim
							if(resultMap.get("PRS_CLSF_CD").equals("00") || resultMap.get("DLV_MTD_TP_CD").equals("2") || resultMap.get("DLV_MTD_TP_CD").equals("3")) {
								exnPrd.setDlrId("100001");
							}
						}
					}
					 */
    				
    				if (StringUtil.isNotEmpty(prd.getNewCstDlvAddrId())) {
						exnPrd.setExnCstDlvAddrId(prd.getNewCstDlvAddrId());
					}else {
						exnPrd.setExnCstDlvAddrId(prd.getCstDlvAddrId());
					}
    				
    				//"색상,사이즈,디자인 등 불만족" 고객귀책 배송비 조회
    				if ("922701".equals(exnPrd.getRtnExnRsnVal())) {
	    				// 배송지역구분코드 구하기 
						DeliveryFeeSVO dlvfSVO = new DeliveryFeeSVO();
						
						List<DeliveryFeeProductSVO> productSVOList = new ArrayList<>();
						
						DeliveryFeeProductSVO dlvfPrdSVO = new DeliveryFeeProductSVO();
						dlvfPrdSVO.setPrdId(prd.getPrdId());
						
						productSVOList.add(dlvfPrdSVO);
						
						dlvfSVO.setProductSVOList(productSVOList);
						
						if (StringUtil.isNotEmpty(prd.getNewCstDlvAddrId())) {
							OrderDeliverySVO newDlvInfo = mypageClaimMapper.selectOrdCstDlvAddrDetail(deliveryInfo);
							dlvfSVO.setZipNo(newDlvInfo.getLnmZipNo());
							dlvfSVO.setDlvBscAddr(newDlvInfo.getLnmBscAddr());
						}else {
							dlvfSVO.setCstDlvAddrId(prd.getCstDlvAddrId());
						}
						
						// KSHOPSR-1162 제주도/도서산간 지역 추가 배송비 미부과  
		            	String dlvArTpCd = deliveryFeeMapper.selectDlvArTpCd(dlvfSVO);
		            	
		            	if (StringUtil.isEmpty(dlvArTpCd)) {
		            		dlvArTpCd = deliveryFeeMapper.selectRnmDlvArTpCd(dlvfSVO);
		            	}

		            	exnPrd.setDlvArTpCd(StringUtils.defaultString(dlvArTpCd,"10"));
	    				exnPrd.setDlvfAmt(mypageClaimMapper.selectExnDeliveryAmt(exnPrd));
    				}else {
    					exnPrd.setDlvfAmt(BigDecimal.ZERO);
    				}
    				
    				exnPrd.setExnDlvMsgTpCd(prd.getDlvMsgTpCd());
    				exnPrd.setExnDlvMsgCnn(prd.getDlvMsgCnn());
    			}else {
    				if (StringUtil.isNotEmpty(prd.getNewCstDlvAddrId())) {
    					exnPrd.setRtnCstDlvAddrId(prd.getNewCstDlvAddrId());
    				}else {
    					exnPrd.setRtnCstDlvAddrId(prd.getCstDlvAddrId());
    				}
    				
    				exnPrd.setRtnDlvMsgTpCd(prd.getDlvMsgTpCd());
    				exnPrd.setRtnDlvMsgCnn(prd.getDlvMsgCnn());
    				exchangeList.add(exnPrd);
    			}
    		}
    	}
    	
		// 1-1.신규주문번호생성 조회
		String newOrdId = mypageClaimMapper.getCreateOrderId(); // 2023-06-21 기존 채번으로 변경 by 서민재
		mypageClaimExchangeSVO.setNewOrdId(newOrdId); // 신규생성된 주문번호
		// 1-2.주문기본마스터 생성
		mypageClaimMapper.insertOrderMaster(mypageClaimExchangeSVO);

		for (MypageClaimExchangeProductSVO excSvo : exchangeList) {

			// 여기서 다시 한 번 교환 가능 여부 체크 처리 추가 2022-06-23 by Andrew Kim
			String exchangePssYn = "";
			Map<String, Object> chkMap = new HashMap<String, Object>();
			Map<String, Object> paramMap = new HashMap<String, Object>();

			paramMap.put("orgOrdId", String.valueOf(excSvo.getOrdId()));
			paramMap.put("orgOrdSeq", String.valueOf(excSvo.getOrdSeq()));

			chkMap = mypageClaimMapper.getExchangePssYn(paramMap);

			if(null != chkMap && 0 < chkMap.size()) {
				exchangePssYn = String.valueOf(chkMap.get("PSS_YN"));

				if(null != exchangePssYn && !"".equals(exchangePssYn) && 0 < exchangePssYn.length() && "N".equals(exchangePssYn)) {
					throw new RestException(HttpStatus.BAD_REQUEST, "이미 교환 신청이 접수된 상품은 중복으로 교환 접수를 하실 수 없습니다.");
				}
			}

			mypageClaimExchangeRVO = mypageClaimMapper.getCreateExnRtnOrdSeq(newOrdId);
			excSvo.setExnOrdSeq(mypageClaimExchangeRVO.getExnOrdSeq());// 교환주문 일련번호
			excSvo.setRtnOrdSeq(mypageClaimExchangeRVO.getRtnOrdSeq());// 회수주문 일련번호
			excSvo.setNewOrdId(newOrdId);
			excSvo.setAcpWayTpCd(orderMasterSVO.getAcpWayTpCd());
			
			OrderProductSVO orderProductSVO = new OrderProductSVO();
			orderProductSVO.setUntPrdId(excSvo.getNewUntPrdId());
			orderProductSVO.setOrdQty(1);
			
			//KSHOPSR-1406
			/*
             * KSHOPSR-7225:2022.08.09:배송예정일적용.
             */
			// KSHOPSR-11663 예약판매 프로세스 개선 - 교환인경우 재고조회시  FN_GET_ORD_PSS_QTY 주문유형코드 파라미터 추가
			orderProductSVO.setStockOrdClsfCd(CodeConstants.ORD_CLSF_40);
			excSvo.setStkoArrDate(super.setStkoDlvArrDate(orderProductSVO, false));
            //출고예정일자를 조회하지 못할경우 DateUtil에서 오류 
            if (StringUtil.isEmpty(excSvo.getStkoArrDate())) {
                excSvo.setDlvArrDtm(excSvo.getStkoArrDate());
            } else {
                //excSvo.setDlvArrDtm(DateUtil.addDate(Calendar.DATE, DateUtil.parse(excSvo.getStkoArrDate(), "yyyy-MM-dd"), 1, "yyyy-MM-dd"));     //배송예정일시 (출고예정일 + 1)
                excSvo.setDlvArrDtm(super.setStkoDlvArrDate(orderProductSVO, true));
            }
			
			// 2.주문상세 생성(교환주문/회수주문) - 2건생성
			mypageClaimMapper.insertOrderDetail(excSvo);

			/** 3.원주문상세에 잔여수량 및 잔여금액 업데이트 (우선 보류 - BO에서 처리안함) */
			// 3.교환 시 원주문에 반품수량 추가
			mypageClaimMapper.updateReturnQty(excSvo);

			// 4.주문상품상세 교환횟수 추가
			mypageClaimMapper.updateExnTms(excSvo);

			StockRVO stockPrdInfo = null;
			try {
				// KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리
				//stockPrdInfo = stockMapper.getStockPrdInfo(excSvo.getPrdId());    // 전시상품아이디(DP_PRD_ID)로 상품정보 조회
				StockFunCallSVO stockFunCallSVO = new StockFunCallSVO();
            	stockFunCallSVO.setUntPrdId(excSvo.getNewUntPrdId());
            	stockFunCallSVO.setStockOrdClsfCd(orderProductSVO.getStockOrdClsfCd());
                stockPrdInfo = stockMapper.getStockFunCallInfo(stockFunCallSVO);    // 재고조회 함수 호출 
			} catch(Exception e) {
				e.toString();
				orderLog.error("error : " + e.toString());
			}
			
			// KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리
			excSvo.setOrdQtyTpCd(stockPrdInfo.getOrdQtyTpCd());
			/*if (CodeConstants.PRS_WAY_TP_CD_11.equals(stockPrdInfo.getPrsWayTpCd()) || CodeConstants.PRS_WAY_TP_CD_13.equals(stockPrdInfo.getPrsWayTpCd()) || CodeConstants.PRS_WAY_TP_CD_21.equals(stockPrdInfo.getPrsWayTpCd())) {
				excSvo.setOrdQtyTpCd("1");
			} else if(CodeConstants.PRS_WAY_TP_CD_22.equals(stockPrdInfo.getPrsWayTpCd())) {
				if (stockPrdInfo != null && !org.springframework.util.StringUtils.isEmpty(stockPrdInfo.getBrdSchdId())) {
					excSvo.setOrdQtyTpCd("2");
				} else {
					excSvo.setOrdQtyTpCd("3");
				}
			}*/
			
			// 5.주문재고상세 생성(주문)
			mypageClaimMapper.insertOrdOrdStockD(excSvo);

			// 6.교환주문배송비상세 생성
			BigDecimal dlvfAmt = excSvo.getDlvfAmt();
			
			if (dlvfAmt.compareTo(BigDecimal.ZERO) > 0) {
				totalDlvfAmt = totalDlvfAmt.add(dlvfAmt);

				excSvo.setDlvfOtkClsfCd("40");
				excSvo.setDlvfAmt(dlvfAmt); // 교환주문배송비(제주/도서산간 포함)
				mypageClaimMapper.insertOrdOrdDlvfD(excSvo);
			}

			// 7.고객 배송테이블에 최종사용일시 업데이트
			mypageClaimMapper.updateOrdCstDlvAddrD(excSvo);
		}
		
		orderMasterSVO.setClaimOrdId(newOrdId);

		if (payTransVO.getRlTotalOrdAmt().compareTo(totalDlvfAmt) != 0) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "교환배송비 오류로 처리되지 않았습니다");
		}
    }

    @Override
    public OrderMasterSVO orderComplete(PayTransVO payTransVO, OrderMasterSVO orderMasterSVO) throws RestException {
        PayTransVO rvo = new PayTransVO();
        
        LOG.info("알파포인트 결제 금액:{}", payTransVO.getUseAlphaPnAmt());
        // 알파포인트 결제 
        if (payTransVO.getUseAlphaPnAmt() != null && payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
        	super.orderAlphaPointUsePay(payTransVO, orderMasterSVO);
        }
        
        if(payTransVO.getRlTotalOrdAmt() != null && payTransVO.getRlTotalOrdAmt().compareTo(BigDecimal.ZERO) > 0 && payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) <= 0) {
        	//결제 실패시 오류 및 롤백 처리
			try{
				rvo = super.pgResultTrans(payTransVO, orderMasterSVO);
			} catch (OrderPgRestException e) {
				if(rvo != null) {
					orderLog.info("payExchangeComplete OrderPgRestException custId : {},  cstIfyVal : {}, rvo : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), rvo.toString(), e);
				}else{
					orderLog.info("payExchangeComplete OrderPgRestException custId : {},  cstIfyVal : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
				}
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getPayMessage());
			} catch (RestException e) {
				if(rvo != null) {
					orderLog.info("payExchangeComplete Exception custId : {},  cstIfyVal : {}, rvo : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), rvo.toString(), e);
				}else{
					orderLog.info("payExchangeComplete Exception custId : {},  cstIfyVal : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
				}
				throw new OrderRestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getPayMessage());
			}

			//KSHOPSR-3246 결제 실패시 데이터 롤백
			if(!rvo.isPayState()){//pg 연동은 잘 됐으나 오류 값이 리턴 됐을 경우 모두 rollback 한다.
				orderLog.info("payExchangeComplete PayState custId : {},  cstIfyVal : {}, rvo : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), rvo.toString());
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getPayMessage());
			}

        	//ORD_ORD_DLVF_D,ORD_ORD_PAY_D - CS_HNG_PAY_NO 채번 후 업데이트
            String csHngPayNo = mypageClaimMapper.selectCsHngPayNo();
            mypageClaimMapper.updateDlvfCsHngPayNo(orderMasterSVO.getClaimOrdId(), csHngPayNo);
            mypageClaimMapper.updatePayCsHngPayNo(orderMasterSVO.getOrderPaySVO().getPayId(), csHngPayNo);

            orderMasterSVO.setPayTransVO(rvo);
        }
        
        //KSHOPSR-3001 교환배송비 실시간 계좌 이체일 경우 현금영수증 정보 등록
		if (PgConstants.PAY_MNS_CTL_ID_BANK.equals(payTransVO.getPayMnsCtlId()) || payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
			insertCashReceiptsListForExchange(payTransVO, orderMasterSVO);
		}
		
        //메일전송.
        sendExchangeEmail(payTransVO, orderMasterSVO);

        return orderMasterSVO;
    }
    
    protected void sendExchangeEmail(PayTransVO payTransVO, OrderMasterSVO orderMasterSVO){
        try {
    		// 메일발송 - 주문 정보
    		MypageOrderRVO orderExchangeInfo = new MypageOrderRVO();
    		
    		MypageOrderDetailSVO svo = new MypageOrderDetailSVO();
    		svo.setOrdId(orderMasterSVO.getOrdId());
    		svo.setClaimOrdId(orderMasterSVO.getClaimOrdId());
    		svo.setSchPageName("exchangeDetail");
    		
    		orderExchangeInfo.setOrdId(orderMasterSVO.getClaimOrdId());
    		orderExchangeInfo.setProductList(mypageOrderMapper.selectOrderDetialProduct(svo));
    		orderExchangeInfo.setClaimDlvList(mypageOrderMapper.selectOrderDetailDlv(svo));
    		orderExchangeInfo.setOrderPaySVO(orderMasterSVO.getOrderPaySVO());
    		orderExchangeInfo.setOrderType(orderMasterSVO.getOrderType());
			
    		try {
	            MailSVO<MypageOrderRVO> mailSVO = new MailSVO<MypageOrderRVO>();
	            
	            orderLog.info(">>>>주문타입>>>:{}", orderExchangeInfo.getOrderType());
	            if (CommonConstants.ORDER_TYPE_PRESENT.equals(orderExchangeInfo.getOrderType())) {
	            	mailSVO.setMailKnd("022");
		        } else {
	            	mailSVO.setMailKnd("013");
		        }
	            
	            mailSVO.setStaticInfo(payTransVO.getMailStaticVO());
	            if(payTransVO.getCstIfyVal() != null && StringUtil.isNotEmpty(payTransVO.getCstIfyVal())) {
	                mailSVO.setCustId(payTransVO.getCstIfyVal());
	                mailSVO.setWebMmrId(payTransVO.getNonCstPhoneNo());
	                mailSVO.setCustEmail(payTransVO.getNonCstEmail());
	                mailSVO.setCustName(payTransVO.getNonCstNm());
	            }else {
	                mailSVO.setCustId(payTransVO.getCstId());
	                mailSVO.setWebMmrId(payTransVO.getCstWebId());
	                mailSVO.setCustEmail(payTransVO.getCstEmail());
	                mailSVO.setCustName(payTransVO.getCstNm());
	            }
	            mailSVO.setData(orderExchangeInfo);
	            
	            mailService.sendMail(mailSVO);
	        }catch(Exception e) {
		    	orderLog.error("SEND EMAIL ERROR : {}", e.getMessage());
		    }
            
            try {
    	        //SMS 또는 알림톡
    	        SMSSendSVO<MypageOrderRVO> smsSVO = new SMSSendSVO<>();
    	        smsSVO.setInstprId(orderMasterSVO.getInstprId());
    	        smsSVO.setMdfprId(orderMasterSVO.getInstprId());
    	        smsSVO.setCustId(orderMasterSVO.getCstId());
    	        smsSVO.setCustPhoneNum(orderMasterSVO.getNonCstPhoneNo());
    	        smsSVO.setData(orderExchangeInfo);
    	        smsSVO.setSmsKnd("order_exchange");
    	        messageService.sendSms(smsSVO);
    	    }catch(Exception e) {
    	    	orderLog.error("SEND SMS ERROR : {}", e.getMessage());
    	    }
        }catch(Exception e) {
            orderLog.error("sendEmail custId : {},  cstIfyVal : {},  ",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
        }
    }

	/**
	 * KSHOPSR-19053 임시배송지 마스킹 필드 존재 여부 확인
	 * @param svo 임시배송지 정보
	 * @return 마스킹 필드 존재 여부
	 */
	private boolean hasMaskedTempDeliveryFields(TempOrderDeliverySVO svo) {
		return (StringUtil.isNotEmpty(svo.getCngNm()) && svo.getCngNm().contains("*"))
			|| (StringUtil.isNotEmpty(svo.getCngMblTelno()) && svo.getCngMblTelno().contains("*"))
			|| (StringUtil.isNotEmpty(svo.getRnmDtlAddr()) && svo.getRnmDtlAddr().contains("*"))
			|| (StringUtil.isNotEmpty(svo.getLnmDtlAddr()) && svo.getLnmDtlAddr().contains("*"));
	}

	/**
	 * KSHOPSR-19053 마스킹된 임시배송지 필드를 원본으로 복원
	 * @param svo 임시배송지 정보
	 * @param cstId 고객ID
	 */
	private void restoreMaskedTempDeliveryFields(TempOrderDeliverySVO svo, String cstId) throws RestException {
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

		if ((StringUtil.isNotEmpty(svo.getRnmDtlAddr()) && svo.getRnmDtlAddr().contains("*"))
			|| (StringUtil.isNotEmpty(svo.getLnmDtlAddr()) && svo.getLnmDtlAddr().contains("*"))) {
			svo.setRnmZipNo(original.getRnmZipNo());
			svo.setRnmBscAddr(original.getRnmBscAddr());
			svo.setRnmDtlAddr(original.getRnmDtlAddr());
			svo.setLnmZipNo(original.getLnmZipNo());
			svo.setLnmBscAddr(original.getLnmBscAddr());
			svo.setLnmDtlAddr(original.getLnmDtlAddr());
		}
	}
}
