package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.kth.nkshop.emc.common.util.*;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.exception.OrderPgRestException;
import com.kth.nkshop.emc.common.exception.OrderRestException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.PresentOrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.DeliveryFeeService;
import com.kth.nkshop.emtc.cstord.api.service.MessageService;
import com.kth.nkshop.emtc.cstord.api.service.PresentOrderService;
import com.kth.nkshop.emtc.cstord.api.service.PromotionService;
import com.kth.nkshop.emtc.cstord.api.service.StockService;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerReceptionRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerReceptionSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerTelNoSVO;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionOrdPmtAcpXSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliverFeeSumRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeProductSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryRVO;
import com.kth.nkshop.emtc.domain.ord.order.CustPayMeansSVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderLimitProductRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderLimitProductSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderCouponRVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliveryGiftPrdSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliveryPrdSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDiscountSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderPointSaveRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderProductSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderStockSVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderInfoRVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderMappingSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockOrdSVO;



@Service
public class OrderPayGeneralServiceImpl extends OrderPayServiceAbstract  {

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(OrderPayGeneralServiceImpl.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.OrderPayGeneralServiceImpl");

    @Autowired
    private DeliveryFeeService deliveryFeeService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private PromotionService promotionService;

    @Autowired
    private StockService stockService;

    @Autowired
    private PresentOrderService presentOrderService;
    
    @Autowired
    private PresentOrderMapper presentOrderMapper;
    
    @Override
    public void insertTempOrderEct(TempOrderSaveSVO tempOrderSaveSVO) throws RestException {

        int delDeliveryCnt = tempOrderMapper.deleteTmpOrderDelivery(tempOrderSaveSVO);
        int delDeliveryFeeCnt = tempOrderMapper.deleteTmpOrderDeliveryFee(tempOrderSaveSVO);
        int delDeliveryProductCnt = tempOrderMapper.deleteTmpOrderDeliveryProduct(tempOrderSaveSVO);

        orderLog.debug("insertTempOrderEct custId : {}  cstIfyVal : {}  delDeliveryCnt : {}, delDeliveryFeeCnt : {}, delDeliveryProductCnt : {}, ",tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getCstIfyVal(),
                delDeliveryCnt, delDeliveryFeeCnt, delDeliveryProductCnt );

        /**
         * KSHOPSR-2400 배송지별 상품 복수배송지 처리
         * 1.임시주문서는 수량 1개당 1개의 row 생성 ex) 하나의 unt_prd_id 에 3개의 수량을 주문하면 1개의 수량으로 3개의 row data 생성
         * 2.요청사항은 복수개 수량일시 1개의 row로 보여주게 요청 ex) 3개의 수량 주문 후 여러곳으로 배송 클릭시  0/3 표현
         * 3.복수배송지 상품을 가져와 배송지별 상품테이블 (EMC_ORD_DLVP_PRD_T)에 데이터 생성시에 1개의 row에 복수의 수량으로 데이터가 생기는 문제가 발생
         * 4.배송지별 상품데이터를 임시주문데이터와 마찬가지로 수량당 1개의 row 데이터를 생성해야 하는데 화면에서 가져온 배송지별 상품테이블 데이터를 분리시 tmp_ord_dtl_seq를 매핑할수 없음
         * 5.그래서 아래 쿼리에서 해당 임시주문번호의 전체 상품을 가져와 unt_prd_id를 비교하여 tmp_ord_dtl_seq를 매핑하여 수량별 데이터 생성
         * 6.쿼리는 쿠폰 적용된 상품을 기준으로 sort 함 - 쿠폰 적용된 상품을 배송지 1번부터 매핑시키기 위해.
         */
        List<TempOrderCouponRVO> allTempOrdList = orderPayMapper.selectAllTempOrdList(tempOrderSaveSVO.getTmpOrdSeq());
//        List<TempOrderCouponRVO> allTempStkList = new ArrayList<>();
//        allTempStkList.addAll(allTempOrdList);
//        LOG.info("allTempStkList=========> {}", allTempStkList);

        //배송비 관련 객체 선언
        List<DeliveryFeeSVO> deliveryFeeList = new ArrayList<>();
        DeliveryFeeSVO deliveryFee;
        List<DeliveryFeeProductSVO> deliveryFeeProductList;
        DeliveryFeeProductSVO deliveryFeeProductSVO;
        PresentOrderMappingSVO presentOrder = null;

        //임시 테이블 배송지 및 배송지별 상품 저장
        for (TempOrderDeliverySVO tempOrderDeliverySVO : tempOrderSaveSVO.getDeliveryList()){
        	
        	if(CommonConstants.ORDER_SHEET_TYPE_G.equals(tempOrderSaveSVO.getOrderSheetType()) 
        			&& StringUtil.isEmpty(tempOrderSaveSVO.getCstId()) 
        			&& StringUtil.isEmpty(tempOrderDeliverySVO.getRnmZipNo()) ) {
        		orderLog.info("##비회원 일반상품 주문시 주소누락 PG cstId : {}, cstIfyVal : {}", tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getCstIfyVal());
                throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
        	}
        	
        	deliveryFee = new DeliveryFeeSVO();
            deliveryFee.setDeliveryId(tempOrderDeliverySVO.getDeliveryId());
            deliveryFee.setCstDlvAddrId(tempOrderDeliverySVO.getCstDlvAddrId());

            // KSHOPSR-2205 선물하기 - 임시배송지 등록시 '999998'로 처리
            if (StringUtil.isNotEmpty(tempOrderSaveSVO.getOrderType()) && CommonConstants.ORDER_TYPE_PRESENT.equals(tempOrderSaveSVO.getOrderType())) {
            	deliveryFee.setZipNo(CodeConstants.PRESENT_ORDER_POST_NO);
            	tempOrderDeliverySVO.setRnmZipNo(CodeConstants.PRESENT_ORDER_POST_NO);
            	tempOrderDeliverySVO.setLnmZipNo(CodeConstants.PRESENT_ORDER_POST_NO);
            	tempOrderDeliverySVO.setDlvAddrTpCd(CodeConstants.PRESENT_ADDR_TP_CD);

            	// 선물하기 선택된 카드 이미지 Seq, 선물메시지
            	presentOrder = new PresentOrderMappingSVO();
            	presentOrder.setOrdId(tempOrderSaveSVO.getOrdId());
            	presentOrder.setTmpOrdSeq(tempOrderSaveSVO.getTmpOrdSeq());
            	presentOrder.setGfImgId(tempOrderDeliverySVO.getPresentSelectImgSeq());
            	presentOrder.setGfMsgCnn(tempOrderDeliverySVO.getDlvMsgCnn());
            	presentOrder.setSndrNm(tempOrderSaveSVO.getChSndrNm());
            	presentOrder.setAcprNm(tempOrderDeliverySVO.getCngNm());
            	presentOrder.setCstMblTelNo(tempOrderDeliverySVO.getSctCstPhone()); //고객휴대폰번호
            	presentOrder.setCngTelNo(tempOrderDeliverySVO.getCngMblIfyTelno() + tempOrderDeliverySVO.getCngMblTelofTelNo() + tempOrderDeliverySVO.getCngMblEchTelNo());//수취인전화번호
            	presentOrder.setPresentSendType(tempOrderDeliverySVO.getPresentSendType()); // 선물 전송 타입 (01:문자, 02:카카오톡)
            	presentOrder.setMdfprId(tempOrderSaveSVO.getMdfprId());
            } else {
            	deliveryFee.setZipNo(tempOrderDeliverySVO.getLnmZipNo());
            	tempOrderDeliverySVO.setDlvAddrTpCd("199");
            }

            String cstId = StringUtils.isEmpty(tempOrderSaveSVO.getCstId())?tempOrderSaveSVO.getCstIfyVal():tempOrderSaveSVO.getCstId();
            String newDlvpYn = StringUtils.isEmpty(tempOrderDeliverySVO.getCstDlvAddrId())?"Y":"N";

            tempOrderDeliverySVO.setTmpOrdSeq(tempOrderSaveSVO.getTmpOrdSeq());
            tempOrderDeliverySVO.setCstId(cstId);
            tempOrderDeliverySVO.setInstprId(cstId);
            tempOrderDeliverySVO.setNewDlvpYn(newDlvpYn);
            
            //배송지 저장
            tempOrderMapper.insertTmpOrderDelivery(tempOrderDeliverySVO);
            deliveryFee.setTmpOrdDlvpSeq(tempOrderDeliverySVO.getTmpOrdDlvpSeq());
            
            // KSHOPSR-2205 선물하기 - 선택된 카드, 선물메시지 update(pg연동전 처리해야 pg승인이후에는 선택된카드값을 알수없음)
            if (presentOrder != null) {
            	presentOrderMapper.updatePresentOrderInfo(presentOrder);
            }

            deliveryFeeProductList = new ArrayList<>();
            for (TempOrderDeliveryPrdSVO tempOrderDeliveryPrdSVO: tempOrderDeliverySVO.getProductList()){
                deliveryFeeProductSVO = new DeliveryFeeProductSVO();
                deliveryFeeProductSVO.setOrdAmt(tempOrderDeliveryPrdSVO.getOrdUntAmt().multiply(BigDecimal.valueOf(tempOrderDeliveryPrdSVO.getOrdQty())));
                deliveryFeeProductSVO.setOrdQty(tempOrderDeliveryPrdSVO.getOrdQty());
                deliveryFeeProductSVO.setUntSeq(tempOrderDeliveryPrdSVO.getUntSeq());
                deliveryFeeProductSVO.setPrdId(tempOrderDeliveryPrdSVO.getPrdId());

                tempOrderDeliveryPrdSVO.setTmpOrdDlvpSeq(tempOrderDeliverySVO.getTmpOrdDlvpSeq());

                //KSHOPSR-2400 임시주문서(emc_ord_bsc_dtl_t)처럼 수량별로 데이터 저장
                int size = tempOrderDeliveryPrdSVO.getOrdQty();
                for (int i = 0; i < size; i++) {
                    //상품 저장
                    for (TempOrderCouponRVO allPrd : allTempOrdList) {
                        if (allPrd.getUntPrdId().equals(tempOrderDeliveryPrdSVO.getUntPrdId())) {   //전체 임시주문데이터와 맞는 상품인지 확인
                            tempOrderDeliveryPrdSVO.setOrdQty(1);   //수량별이기 때문에 무조건 수량 1개
                            tempOrderDeliveryPrdSVO.setTmpOrdDtlSeq(allPrd.getTmpOrdDtlSeq()); //tmp_ord_dtl_seq 셋팅
                            allTempOrdList.remove(allPrd);  //셋팅한 데이터 삭제
                            break;
                        }
                    }
                    tempOrderMapper.insertTmpOrderDeliverProduct(tempOrderDeliveryPrdSVO);
                }

                deliveryFeeProductList.add(deliveryFeeProductSVO);
            }
            deliveryFee.setProductSVOList(deliveryFeeProductList);
            deliveryFeeList.add(deliveryFee);
        }
        
        if (allTempOrdList.size() != 0) {
            throw new RestException(HttpStatus.BAD_REQUEST, "설정한 수량을 확인해 주세요. 총 주문 수량과 배송지 별 설정 수량이 일치하지 않습니다.");
        }

        //todo 배송비 쿠폰 적용을 어떻게 해야 하나요?
        //임시 테이블 배송비 저장
        //BigDecimal rlTotalDlvfAmt = BigDecimal.ZERO;
        
        DeliverFeeSumRVO deliverFeeSumRVO = deliveryFeeService.findDeliveryFeeSumList(deliveryFeeList);
        TempOrderDeliveryFeeSVO tempOrderDeliveryFeeSVO = null;
        
        Map<String,BigDecimal> containsPrdIdMap = new HashMap<>();  //중복제거를 위한 string list
        List<String> containsDlrIdList = new ArrayList<>();  //중복제거를 위한 string list
        List<DeliveryFeeRVO> sameDlrIdDeliveryList = new ArrayList<>();
        
        
        // KSHOPSR-10310 수량단위 (동일상품 옵션여러개 주문인경우  쿼리에서 TOTAL_DLVF값 오류로 인해 SUB_SUM_DLVF을 넣도록 수정)
        // KSHOPSR-17108 동일업체 배송비 합치기(E,D,C) 
        for(DeliveryRVO delivery : deliverFeeSumRVO.getDeliveryRVOList()){
        	for (DeliveryFeeRVO deliveryFeeRVO : delivery.getDeliveryFeeList()){
                if ((deliveryFeeRVO.getRowspan() < 2 || deliveryFeeRVO.getRowspan() == deliveryFeeRVO.getRowRn()) && deliveryFeeRVO.getSubSumDlvf().compareTo(BigDecimal.ZERO) > 0) {
                	if ("E".equals(deliveryFeeRVO.getDlvfPlcyClsfCd()) || "D".equals(deliveryFeeRVO.getDlvfPlcyClsfCd()) || "C".equals(deliveryFeeRVO.getDlvfPlcyClsfCd())) {
                		if(!containsPrdIdMap.containsKey(deliveryFeeRVO.getDlrId()+"|"+delivery.getTmpOrdDlvpSeq())) {
                			containsPrdIdMap.put(deliveryFeeRVO.getDlrId()+"|"+delivery.getTmpOrdDlvpSeq(),deliveryFeeRVO.getSubSumDlvf());
                		} else {
                			BigDecimal subSumDlvf = containsPrdIdMap.get(deliveryFeeRVO.getDlrId()+"|"+delivery.getTmpOrdDlvpSeq());
                			containsPrdIdMap.put(deliveryFeeRVO.getDlrId()+"|"+delivery.getTmpOrdDlvpSeq(),subSumDlvf.add(deliveryFeeRVO.getSubSumDlvf()));
                		}
                	} 
               }
            }
        }
        
        for(DeliveryRVO delivery : deliverFeeSumRVO.getDeliveryRVOList()){
        	for (DeliveryFeeRVO deliveryFeeRVO : delivery.getDeliveryFeeList()){
        		DeliveryFeeRVO copyDeliveryFeeRVO = new DeliveryFeeRVO();
        		
        		try {
					BeanUtils.copyProperties(copyDeliveryFeeRVO, deliveryFeeRVO);
				} catch (Exception e) {
					LOG.error(">>배송비 insert 데이터가공 오류 ");
				}
        		
                if ((copyDeliveryFeeRVO.getRowspan() < 2 || copyDeliveryFeeRVO.getRowspan() == copyDeliveryFeeRVO.getRowRn()) && copyDeliveryFeeRVO.getSubSumDlvf().compareTo(BigDecimal.ZERO) > 0) {
                	// KSHOPSR-3366 개별배송비('C') 인경우 업체코드가 동일하면 row 합치기 
                	// KSHOPSR-8353 수량단뒤('E')인경우 업체코드가 동일하면 row 합치기
                	// KSHOPSR-10310 배송비 금액 등록 오류 수정(개별/수량 배송인경우 totalDlvf값을 subSumdlvf값으로)
                	if ("C".equals(copyDeliveryFeeRVO.getDlvfPlcyClsfCd()) || "E".equals(copyDeliveryFeeRVO.getDlvfPlcyClsfCd()) || "D".equals(copyDeliveryFeeRVO.getDlvfPlcyClsfCd())) {
                		if(!containsDlrIdList.contains(copyDeliveryFeeRVO.getDlrId()+"|"+delivery.getTmpOrdDlvpSeq())) {
                    		containsDlrIdList.add(copyDeliveryFeeRVO.getDlrId()+"|"+delivery.getTmpOrdDlvpSeq());
                    		copyDeliveryFeeRVO.setTmpOrdDlvpSeq(delivery.getTmpOrdDlvpSeq());
                    		// 수량단위인경우 배송비는 계산된 값으로 사용하도록 수정
                    		/*if ("E".equals(copyDeliveryFeeRVO.getDlvfPlcyClsfCd()) && StringUtil.isNotEmpty(containsPrdIdMap)) {
                    			copyDeliveryFeeRVO.setSubSumDlvf(containsPrdIdMap.get(copyDeliveryFeeRVO.getDlrId()+"|"+delivery.getTmpOrdDlvpSeq()));
                    		} else {
                    			copyDeliveryFeeRVO.setSubSumDlvf(copyDeliveryFeeRVO.getTotalDlvf());
                    		}*/
                    		
                    		// KSHOPSR-10310 수량단위 (동일상품 옵션여러개 주문인경우  쿼리에서 TOTAL_DLVF값 오류로 인해 SUB_SUM_DLVF을 넣도록 수정)
                    		// KSHOPSR-17108 동일업체 배송비 합치기 
                    		if (StringUtil.isNotEmpty(containsPrdIdMap)) {
                    			BigDecimal calcVal = containsPrdIdMap.get(copyDeliveryFeeRVO.getDlrId() + "|" + delivery.getTmpOrdDlvpSeq());
                    			if (calcVal != null) {
                        			copyDeliveryFeeRVO.setSubSumDlvf(calcVal);
                        		} else {
                    				copyDeliveryFeeRVO.setSubSumDlvf(copyDeliveryFeeRVO.getTotalDlvf());
                    			}
                    		} else {
                    			copyDeliveryFeeRVO.setSubSumDlvf(copyDeliveryFeeRVO.getTotalDlvf());
                    		}
                    		
                    		sameDlrIdDeliveryList.add(copyDeliveryFeeRVO);
                    	}
            		} else {
            			copyDeliveryFeeRVO.setTmpOrdDlvpSeq(delivery.getTmpOrdDlvpSeq());
                		sameDlrIdDeliveryList.add(copyDeliveryFeeRVO);
                	}
               }
            }
        }
    	
        LOG.info(">>>>>delivery6 sameDlrIdDeliveryList:{}", sameDlrIdDeliveryList);
        
        if (sameDlrIdDeliveryList != null && sameDlrIdDeliveryList.size() > 0) {
        	for (DeliveryFeeRVO deliveryFeeRVO : sameDlrIdDeliveryList) {
        		tempOrderDeliveryFeeSVO= new TempOrderDeliveryFeeSVO();
                tempOrderDeliveryFeeSVO.setTmpOrdSeq(tempOrderSaveSVO.getTmpOrdSeq());
                tempOrderDeliveryFeeSVO.setTmpOrdDlvpSeq(deliveryFeeRVO.getTmpOrdDlvpSeq());
                tempOrderDeliveryFeeSVO.setDlrId(deliveryFeeRVO.getDlrId());
                tempOrderDeliveryFeeSVO.setDlvPnpTpCd(deliveryFeeRVO.getDlvPnpTpCd());
                tempOrderDeliveryFeeSVO.setDlvfAmt(deliveryFeeRVO.getSubSumDlvf());
                tempOrderDeliveryFeeSVO.setInstprId(tempOrderSaveSVO.getInstprId());
                tempOrderDeliveryFeeSVO.setMdfprId(tempOrderSaveSVO.getMdfprId());
                tempOrderMapper.insertTmpOrderDeliveryFee(tempOrderDeliveryFeeSVO);
            }
        } 
        
        /*for(DeliveryRVO delivery : deliverFeeSumRVO.getDeliveryRVOList()){
            for (DeliveryFeeRVO deliveryFeeRVO : delivery.getDeliveryFeeList()){
                if ((deliveryFeeRVO.getRowspan() < 2 || deliveryFeeRVO.getRowspan() == deliveryFeeRVO.getRowRn()) && deliveryFeeRVO.getSubSumDlvf().compareTo(BigDecimal.ZERO) > 0) {
                    tempOrderDeliveryFeeSVO= new TempOrderDeliveryFeeSVO();
                    tempOrderDeliveryFeeSVO.setTmpOrdSeq(tempOrderSaveSVO.getTmpOrdSeq());
                    tempOrderDeliveryFeeSVO.setTmpOrdDlvpSeq(delivery.getTmpOrdDlvpSeq());
                    tempOrderDeliveryFeeSVO.setDlrId(deliveryFeeRVO.getDlrId());
                    tempOrderDeliveryFeeSVO.setDlvPnpTpCd(deliveryFeeRVO.getDlvPnpTpCd());
                    tempOrderDeliveryFeeSVO.setDlvfAmt(deliveryFeeRVO.getSubSumDlvf());
                    tempOrderDeliveryFeeSVO.setInstprId(tempOrderSaveSVO.getInstprId());
                    tempOrderDeliveryFeeSVO.setMdfprId(tempOrderSaveSVO.getMdfprId());
                    tempOrderMapper.insertTmpOrderDeliveryFee(tempOrderDeliveryFeeSVO);
                    
                    rlTotalDlvfAmt = rlTotalDlvfAmt.add(deliveryFeeRVO.getSubSumDlvf());
                }
            }
        }*/

        //결제 수단 저장
        LOG.info(">>>>>>>>결제수단 저장 값 ->> 결제수단 저장여부값 : {}, 결제수단관리 ID:{},은행코드:{},카드코드:{}", tempOrderSaveSVO.getPgMidInfoSVO().getIsPayMnsSave(), tempOrderSaveSVO.getPgMidInfoSVO().getPayMnsCtlId(),tempOrderSaveSVO.getPgMidInfoSVO().getBnId(),tempOrderSaveSVO.getPgMidInfoSVO().getCrcCtlId());
        if(StringUtils.isNotEmpty(tempOrderSaveSVO.getCstId()) && tempOrderSaveSVO.getPgMidInfoSVO() != null && "Y".equals(tempOrderSaveSVO.getPgMidInfoSVO().getIsPayMnsSave())){
            CustPayMeansSVO CustPayMeansSVO = new CustPayMeansSVO();
            CustPayMeansSVO.setCstId(tempOrderSaveSVO.getCstId());
            CustPayMeansSVO.setPayMnsCtlId(tempOrderSaveSVO.getPgMidInfoSVO().getPayMnsCtlId());//결제수단관리ID
            CustPayMeansSVO.setBnId(tempOrderSaveSVO.getPgMidInfoSVO().getBnId());//은행ID
            CustPayMeansSVO.setCrcCtlId(tempOrderSaveSVO.getPgMidInfoSVO().getCrcCtlId());//카드ID
            CustPayMeansSVO.setInstprId(tempOrderSaveSVO.getInstprId());
            CustPayMeansSVO.setMdfprId(tempOrderSaveSVO.getMdfprId());
            tempOrderMapper.insertCustPayMeans(CustPayMeansSVO);
        }
        
        //2020.06.18 NKSHOPEMC-454 재고선점방식 변경 - 상담수량 입력
        for(TempOrderDeliverySVO tempOrderDeliverySVO : tempOrderSaveSVO.getDeliveryList()) {
    		for(TempOrderDeliveryPrdSVO product : tempOrderDeliverySVO.getProductList()) {
	    		StockOrdSVO stockOrdSVO = new StockOrdSVO();
	    		stockOrdSVO.setPrdId(product.getPrdId());
	            stockOrdSVO.setUntPrdId(product.getUntPrdId());
	            stockOrdSVO.setWhNo(product.getWhNo());
	            stockOrdSVO.setOrdQtyTpCd(product.getOrdQtyTpCd());
	            stockOrdSVO.setOrdId(tempOrderSaveSVO.getOrdId());
	            stockOrdSVO.setOrdSeq(StringUtils.leftPad(String.valueOf(product.getTmpOrdDtlSeq()), 3, "0"));
	            stockOrdSVO.setOrdQty(product.getOrdQty());
	            stockOrdSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_100);
	            stockOrdSVO.setPrdChcSeq(tempOrderMapper.selectPrdChcSeq());
	            stockOrdSVO.setInstprId(product.getInstprId());
	            stockOrdSVO.setMdfprId(product.getMdfprId());
	            stockMapper.insertOrdStockDetail(stockOrdSVO);
	            
	            //사은품이 존재하는경우 사은품 정보도 상담수량 입력
	            if (product.getGiftProductList() != null && product.getGiftProductList().size() > 0) {
	            	for(TempOrderDeliveryGiftPrdSVO giftProduct : product.getGiftProductList()) {
		            	StockOrdSVO stockOrdGiftSVO = new StockOrdSVO();
		            	stockOrdGiftSVO.setPrdId(giftProduct.getPrdId());
		            	stockOrdGiftSVO.setUntPrdId(giftProduct.getUntPrdId());
			            stockOrdGiftSVO.setWhNo(giftProduct.getWhNo());
			            stockOrdGiftSVO.setOrdQtyTpCd(giftProduct.getOrdQtyTpCd());
			            stockOrdGiftSVO.setOrdId(tempOrderSaveSVO.getOrdId());
			            stockOrdGiftSVO.setOrdSeq(StringUtils.leftPad(String.valueOf(product.getTmpOrdDtlSeq()), 3, "0"));
			            stockOrdGiftSVO.setOrdQty(giftProduct.getOrdQty());
			            stockOrdGiftSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_100);
			            stockOrdGiftSVO.setPrdChcSeq(tempOrderMapper.selectPrdChcSeq());
			            stockOrdGiftSVO.setInstprId(product.getInstprId());
			            stockOrdGiftSVO.setMdfprId(product.getMdfprId());
			            stockMapper.insertOrdStockDetail(stockOrdGiftSVO);
		            }
	            }
	        }
    	}
        
        // 총 배송비 셋팅(네이버페이 금액계산때문에 넣어뒀지만 현재는 사용하지 않음) 
        //tempOrderSaveSVO.setRlTotalDlvfAmt(rlTotalDlvfAmt);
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
        orderMasterSVO.setQuickOrderYN(payTransVO.getQuickOrderYN()); // 퀵결제 주문 여부 

        
        //배송지 + 상품 + 할인 프로모션 + 배송비
        List<OrderDeliverySVO> orderDeliveryList = Optional.ofNullable(orderPayMapper.selectOrderDeliveryList(payTransVO.getTmpOrdSeq())).orElse(new ArrayList<>());
        LOG.info(">>>>>>>>>>>>orderDeliveryList:{}", orderDeliveryList);
        
        if(orderDeliveryList.size() > 0) {
            OrderDeliverySVO orderDeliverySVO = orderDeliveryList.get(0);
            if(StringUtil.isEmpty(payTransVO.getCstId())){
                if(CodeConstants.YN_Y.equals(orderDeliverySVO.getLoginYn())){
                    orderLog.info("##세션 비회원, 임시테이블 회원 PG cstId : {}, PG cstIfyVal : {}, cstId : {}", payTransVO.getCstId(), payTransVO.getCstIfyVal(), orderDeliveryList.get(0).getCstId());
                    throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
                }
            }else{
                if(StringUtil.isEmpty(orderDeliverySVO.getCstId())){
                    orderLog.info("##세션 회원, 임시테이블 비회원 PG cstId : {}, PG cstIfyVal : {}, cstId : {}", payTransVO.getCstId(), payTransVO.getCstIfyVal(), orderDeliveryList.get(0).getCstId());
                    throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
                }else if (!payTransVO.getCstId().equals(orderDeliverySVO.getCstId())){
                    orderLog.info("##세션 임시테이블 회원 아이디 불일치 PG cstId : {}, PG cstIfyVal : {}, cstId : {}", payTransVO.getCstId(), payTransVO.getCstIfyVal(), orderDeliveryList.get(0).getCstId());
                    throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다. 다시 시도해 주시기 바랍니다.");
                }
            }
            
            // 임직원여부 셋팅 (세션값을 쓰려고 했으나, pg callback api 마다 셋팅해줘야 해서 db에서 조회하는걸로 처리)
            orderMasterSVO.setExempYn(orderDeliverySVO.getExempYn());
        }
        
        List<OrderStockSVO> orderLimitPrdList = orderPayMapper.selectSamePrdQty(payTransVO.getTmpOrdSeq());
        
        for(OrderStockSVO limitPrd : orderLimitPrdList) {
        	// KSHOPSR-8609 주문가능수량 체크 개선
     		if(CodeConstants.YN_Y.equals(limitPrd.getOrdLmtPrdYn())){
     			OrderLimitProductSVO limitSVO = new OrderLimitProductSVO();
     			limitSVO.setCstId(payTransVO.getCstId());
     			limitSVO.setPrdId(limitPrd.getDpPrdId());
     			limitSVO.setOrdQty(limitPrd.getOrdQty());
     			OrderLimitProductRVO limitRVO = tempOrderMapper.getOrderLimitProduct(limitSVO);
     			if (limitRVO != null) {
     				boolean isOrdLmtOver = limitRVO.getOrdLmtQty() >= limitRVO.getTotalOrdQty() + limitSVO.getOrdQty();
     	
     				if (!isOrdLmtOver) {
     					String error = String.format("일정 기간 내 %s개까지 구매 가능한 상품입니다.",limitRVO.getOrdLmtQty());
     					orderLog.error("getOrderData prdId : {}, message : {}", limitSVO.getPrdId(), error);
     		            throw new RestException(HttpStatus.BAD_REQUEST, error);
     				}
     			}
     	
     		}
     					
     		// KSHOPSR-9558 임직원 리셀링 방지를 위한 주문제한수량 체크 (임직원 주문 제한 상품인경우)
     		if(CodeConstants.YN_Y.equals(limitPrd.getExempOrdLmtPrdYn()) && CodeConstants.YN_Y.equals(orderMasterSVO.getExempYn())){
     			OrderLimitProductSVO exempLimitSVO = new OrderLimitProductSVO();
     	    	exempLimitSVO.setCstId(payTransVO.getCstId());
     	    	exempLimitSVO.setPrdId(limitPrd.getDpPrdId());
     	    	
     	        OrderLimitProductRVO exempLimitRVO = tempOrderMapper.getExempOrderLimitProduct(exempLimitSVO);
     	        LOG.info(">>>주문저장시점에서 임직원 리셀링 방지 체크 기 주문건수:{}, 요청한 주문수량:{}, 제한수량:{}", exempLimitRVO.getTotalOrdQty(), limitPrd.getOrdQty(),exempLimitRVO.getExempOrdLmtQty());
     	     	if(exempLimitRVO.getTotalOrdQty() + limitPrd.getOrdQty() > exempLimitRVO.getExempOrdLmtQty()){
     	     		String error = String.format("일정 기간 내 %s개까지 구매 가능한 상품입니다.", exempLimitRVO.getExempOrdLmtQty());
     	     		orderLog.error("getOrderData prdId : {}, message : {}", exempLimitSVO.getPrdId(), error);
     	             throw new RestException(HttpStatus.BAD_REQUEST, error);
     	         }
     	     }
        }
        
        //        금액 계산
        BigDecimal supAmt = BigDecimal.ZERO;         //순금액
        BigDecimal vatAmt = BigDecimal.ZERO;         //부가세 금액
        
        List<String> usedCouponList = new ArrayList<String>();
        for(OrderDeliverySVO delivery : orderDeliveryList){
        	// KSHOPSR-1861 주문자명 변경
            orderMasterSVO.setChSndrNm(delivery.getSndrNm());
            
            //주문상품 목록 형식 데이터 변경
            delivery.setOrderProductList( changeRowData(delivery.getOrderProductList()) );
            if(delivery.getOrderProductList() != null && delivery.getOrderProductList().size() > 0) {
                for (OrderProductSVO product : delivery.getOrderProductList()) {	       	
                    product.setOrdStsCd(CodeConstants.ORD_STS_10); //주문상태 10:접수 : 결제가 완료되면 CASE에 따라 update
                    product.setDlvMsgTpCd(delivery.getDlvMsgTpCd());
                    product.setDlvMsgCnn(delivery.getDlvMsgCnn());
                    if(!"Y".equals(product.getGfYn())) {
                        product.setOrgOrdId(product.getOrdId());  //원주문ID는 주문생성시 동일하게
                        product.setRmQty(product.getOrdQty());  //잔여수량은 주문수량으로
                        product.setOrdAmt(product.getSlPc().multiply(BigDecimal.valueOf(product.getOrdQty())));//주문금액
                        BigDecimal dsnAmt = BigDecimal.valueOf(0);
                        BigDecimal pnAlwnAmt = BigDecimal.valueOf(0);
                        BigDecimal couponAmt = BigDecimal.valueOf(0);
                        if (product.getOrderDiscountList() != null && product.getOrderDiscountList().size() > 0) {
                        	List<OrderDiscountSVO> removeCouponList = new ArrayList<OrderDiscountSVO>();
                        	
                        	// 중복 적립금 입력 제거 처리 추가 2020-11-10 by Andrew Kim
//                            List<OrderDiscountSVO> promoList = new ArrayList<OrderDiscountSVO>();
//                            promoList = product.getOrderDiscountList();
//                            
//                            List<OrderDiscountSVO> realPromoList = new ArrayList<OrderDiscountSVO>(new HashSet<OrderDiscountSVO>(promoList));    // 동일한 정보가 들어가 있는 프로모션에 대한 중복 제거 처리  2020-11-10 by Andrew Kim
//                            product.setOrderDiscountList(realPromoList);    // 중복 제거한 프로모션 리스트를 상품의 프로모션 리스트로 다시 세팅  2020-11-10 by Andrew Kim                       	
                        	
                            List<String> containsIntgEventId = new ArrayList<String>();
                            
                            for (OrderDiscountSVO discount : product.getOrderDiscountList()) {
                                
                                LOG.info("getOrderData discount >>>>>>> discount : {}, ofrClsClsfCd : {}, containsIntgEventId : {}", discount, discount.getOfrClsClsfCd(), containsIntgEventId);
                                if (!containsIntgEventId.contains(discount.getIntgEventId()) || !CodeConstants.OFR_CLS_CLSF_CD_20.equals(discount.getOfrClsClsfCd())) {

                                	if(CodeConstants.OFR_CLS_CLSF_CD_50.equals(discount.getOfrClsClsfCd())) {
                                    	discount.setTotalDsnAmt(discount.getDsnAmt());
	                                }else {
	                                    	discount.setTotalDsnAmt(discount.getDsnAmt().multiply(BigDecimal.valueOf(product.getOrdQty())));
	                                }
    
                                	//당사 공급사 부담금 계산  당사 0 공급사 0 이면 계산하지 않는다. 데이타 오류거나 사은품
                                    // 당사/업체 부담금 소수점 자리수 처리 수정 - 기존 : 소수점 1자리 / 변경 : 소수점 없도록 처리 -> 원복이 필요할 경우 scale을 0 에서 1 로 변경하면 됨. 2022-06-15 by Andrew Kim
                                	if(discount.getShopBrnExAmt().compareTo(BigDecimal.ZERO) > 0 || discount.getDlrBrnExAmt().compareTo(BigDecimal.ZERO) > 0 ) {
                                		// 수수료율액 구분코드값이 정액인 경우에는 계산을 하지 않고 있는 값을 그대로 사용하고 정률인 경우에만 산식으로 계산하도록 수정 처리 추가 2020-04-20 by Andrew Kim
                                		if("2".equals(discount.getFeeRtAmntTpCd())) {
    	                                    discount.setShopBrnExAmt(
    	                                            (
    	                                                    discount.getDsnAmt().multiply(
    	                                                            discount.getShopBrnExAmt().divide(discount.getShopBrnExAmt().add(discount.getDlrBrnExAmt()), 1, BigDecimal.ROUND_HALF_UP)
    	                                                    ).multiply(BigDecimal.valueOf(100))
    	                                            ).divide(BigDecimal.valueOf(100), 0, BigDecimal.ROUND_HALF_UP));
                                		}
                                        discount.setDlrBrnExAmt(discount.getDsnAmt().subtract(discount.getShopBrnExAmt()));
                            		
                                        if (CodeConstants.PRS_CLSF_CD_00.equals(product.getPrsClsfCd())) {
                                			// 직매입인경우 당사부당금 100%로 처리한다. 
                                			discount.setShopBrnExAmt(discount.getShopBrnExAmt().add(discount.getDlrBrnExAmt()));
                                			discount.setDlrBrnExAmt(BigDecimal.valueOf(0));
                                		} 
                                	}
    
                                    discount.setDlrId(product.getDlrId());
                                    
                                    // 적립금 부여는 할인금액에서 제외한다.
                                    if(CodeConstants.OFR_CLS_CLSF_CD_20.equals(discount.getOfrClsClsfCd())) {
                                    	pnAlwnAmt = pnAlwnAmt.add(discount.getDsnAmt());
                                    }else if(CodeConstants.OFR_CLS_CLSF_CD_50.equals(discount.getOfrClsClsfCd())) {
                                        //쿠폰은 하나의 상품에만 적용시킨다.
                                    	if(usedCouponList.contains(discount.getCpnId()+"|"+discount.getCpnIseSeq())) {
                                    		removeCouponList.add(discount);
                                    	}else {
                                    		couponAmt = couponAmt.add(discount.getDsnAmt());
                                    		usedCouponList.add(discount.getCpnId()+"|"+discount.getCpnIseSeq());
                                    	}
                                    }else {
                                        	dsnAmt = dsnAmt.add(discount.getDsnAmt());
                                    }
                                    containsIntgEventId.add(discount.getIntgEventId());
                                }
                            }
                            //적용된 쿠폰은 삭제한다.(쿠폰은 하나의 상품에만 적용됨.)
                            for (OrderDiscountSVO discount : removeCouponList) {
                            	product.getOrderDiscountList().remove(discount);
                            }
                        }
                        product.setPnAlwnAmt(pnAlwnAmt.toString());

                        product.setDsnAmt(dsnAmt.multiply(BigDecimal.valueOf(product.getOrdQty())).add(couponAmt));//할인금액
                        product.setTotalRmDsnAmt(dsnAmt.multiply(BigDecimal.valueOf(product.getOrdQty())).add(couponAmt)); //총잔여 할인금액

                        supAmt = product.getOrdAmt().subtract(product.getDsnAmt())
                                .divide((product.getTxtnRt().add(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(100))),BigDecimal.ROUND_HALF_UP
                                );
                        orderLog.debug("AMTordId : {} , supAmt : {}",product.getOrdId(),supAmt);
                        vatAmt = product.getOrdAmt().subtract(product.getDsnAmt()).subtract(supAmt);
                        orderLog.debug("AMTordId : {} , supAmt : {}",product.getOrdId(),vatAmt);

                        product.setRlOrdVatAmt(vatAmt);//실제주문부가세금액
                        product.setTotalRmVatAmt(product.getRlOrdVatAmt());//총잔여부가세금액

                        product.setRlOrdNamt(supAmt);//실제주문순금액
                        product.setTotalRmNamt(product.getRlOrdNamt());//총잔여순금액

                        product.setDsnRt((dsnAmt.multiply(BigDecimal.valueOf(product.getOrdQty())).add(couponAmt)).multiply(BigDecimal.valueOf(100)).divide(product.getSlPc().multiply(BigDecimal.valueOf(product.getOrdQty())), 2, BigDecimal.ROUND_HALF_UP));//할인율
                        product.setRlOrdAmt(product.getSlPc().subtract(dsnAmt).multiply(BigDecimal.valueOf(product.getOrdQty())).subtract(couponAmt));//실제주문금액

//                        product.setSlsSplyAmt();//매출공급금액
                    }
                }
            }

        }

        // NKSHOPEMC-454 상담수량 로직변경 - PG연결후 재고체크 
    	// 내가 잡은 상담수량은 제외하고 재고체크가 진행되어야 함
        // PG창에서 5분이상 경과시 배치로 재고테이블이 삭제되거나,재고조회함수(BO에서 몇분안에 있는 데이터만 조회) 호출시상담수량이 안잡혀 재고가 풀리게 되면 다른사용자가  주문완료하여 재고가 0이 되버린 상태임(내가 잡은 상담수량이 재고조회 함수 조회시 반영되지 않은 상태가 되버림)
        // 재고수량 조회후 내가 주문한 상담수량만큼 재고수량을 +해서 재고체크를 진행하려고 해도 위와 같은 케이스에선 실제 재고가 0이 되어버렸기 때문에 -재고가 발생됨 
        // 그래서 재고체크하기전에 내가 잡은 상담수량을 삭제후에 재고체크후 재고가 존재하는경우 orderReceipt()에서 재고수량(120)으로 insert처리 
	    StockOrdSVO stockSVO = new StockOrdSVO();
	    stockSVO.setOrdId(payTransVO.getOrdId());
	    stockSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_100);
        stockMapper.deleteOrdStockDetail(stockSVO);
        
        //재고 체크
        List<OrderStockSVO> orderCheckStockList = stockMapper.selectOrderStockCheckList(payTransVO.getTmpOrdSeq());
        for(OrderStockSVO stock : orderCheckStockList) {
        	stockService.getOrderStockCheck(stock);
		}
        
        //재고 가져오기
        List<OrderDeliverySVO> orderStockList = orderPayMapper.selectOrderDlvStockList(payTransVO.getTmpOrdSeq());
        
        List<OrderStockSVO> changeStockList = new ArrayList<>();
        for (OrderDeliverySVO delivery : orderStockList) {
            //상품재고 목록 형식 데이터 변경
            changeStockList.addAll( changeStockRowData(delivery.getOrderStockList()) );
        }

        //재고 넣기
        try {
            for (OrderDeliverySVO delivery : orderDeliveryList) {
                if (delivery.getOrderProductList() != null && delivery.getOrderProductList().size() > 0) {
//                    delivery.setOrderProductList(setOrderStock(orderStockList, delivery));
                    delivery.setOrderProductList(setOrderStock(changeStockList, delivery));
                }

            }
        }catch (IllegalAccessException | InvocationTargetException e){
        	LOG.debug("getOrderData 재고 세팅 에러  cstId : {}", payTransVO.getCstId(), e);
            throw new RestException(HttpStatus.BAD_REQUEST, "주문이 정상적으로 처리되지 않았습니다.");
        }

        orderMasterSVO.setOrderDeliveryList(orderDeliveryList);
        
        return orderMasterSVO;
    }

    /**
     * 상품에 재고 세팅
     * 대표 상품 기준의 상품을 상품 기준으로 재고 분할 하는 기능
     *
     * @param orderStockList
     * @param delivery
     * @return
     * @throws IllegalAccessException
     * @throws InvocationTargetException
     */
    private List<OrderProductSVO> setOrderStock(List<OrderStockSVO> orderStockList, OrderDeliverySVO delivery) throws IllegalAccessException, InvocationTargetException {
        List<OrderProductSVO> orderProductList = new ArrayList<>();
        OrderStockSVO setTmpStock;
        OrderProductSVO setTmpProduct;

        for (OrderProductSVO product : delivery.getOrderProductList()) {
            LOG.debug("product =============> {},  {},  {}" ,delivery.getTmpOrdSeq(),product.getTmpOrdDtlSeq(),product.getOrdQty());
            for (OrderStockSVO stock : orderStockList) {
                LOG.debug("delivery.getTmpOrdSeq() : {}, product.getTmpOrdDtlSeq() : {}, product.getOrdQty() : {}, stock.getOrdQty() : {}" ,delivery.getTmpOrdSeq() ,product.getTmpOrdDtlSeq(),product.getOrdQty(), stock.getOrdQty());
                if (delivery.getTmpOrdSeq() == stock.getTmpOrdSeq() && product.getTmpOrdDtlSeq() == stock.getTmpOrdDtlSeq()) {
//                    LOG.info(stock.toString());
//                    LOG.info("stock : " + stock.getOrdQty());
//                    LOG.info("product : " + product.getOrdQty());
                    if (product.getOrdQty() == stock.getOrdQty()) {
                        setTmpStock = new OrderStockSVO();
                        BeanUtils.copyProperties(setTmpStock, stock);
                        product.setOrderStock(setTmpStock);
                        orderProductList.add(product);
                        LOG.debug("stock1 =============> {},  {},  {}, {}" ,stock.getTmpOrdSeq(),stock.getTmpOrdDtlSeq(),stock.getOrdQty(), product.getOrderStock() == null ? null : product.getOrderStock().getOrdQtyTpCd());
                        stock.setOrdQty(0);

                        break;
                    } else if (product.getOrdQty() < stock.getOrdQty()) {
                        setTmpStock = new OrderStockSVO();
                        BeanUtils.copyProperties(setTmpStock, stock);
                        setTmpStock.setOrdQty(product.getOrdQty());
                        product.setOrderStock(setTmpStock);
                        orderProductList.add(product);
                        stock.setOrdQty(stock.getOrdQty() - product.getOrdQty());
                        LOG.debug("stock2 =============> {},  {},  {}, {}" ,stock.getTmpOrdSeq(),stock.getTmpOrdDtlSeq(),stock.getOrdQty(), product.getOrderStock() == null ? null : product.getOrderStock().getOrdQtyTpCd());
                        break;
                    }else if (product.getOrdQty() > stock.getOrdQty()) {
                        setTmpStock = new OrderStockSVO();
                        setTmpProduct = new OrderProductSVO();

                        BeanUtils.copyProperties(setTmpStock, stock);
                        BeanUtils.copyProperties(setTmpProduct, product);

                        setTmpProduct.setOrderStock(setTmpStock);
                        setTmpProduct.setOrdQty(stock.getOrdQty());
                        orderProductList.add(setTmpProduct);

                        product.setOrdQty(product.getOrdQty() - stock.getOrdQty());
//                      상품을 하나더 만들어야 한다.
                        LOG.debug("stock3 =============> {},  {},  {}, {}" ,stock.getTmpOrdSeq(),stock.getTmpOrdDtlSeq(),stock.getOrdQty(), product.getOrderStock() == null ? null: product.getOrderStock().getOrdQtyTpCd());
                        stock.setOrdQty(0);
                    }
                }
            }
        }
        
        //KSHOPSR-1513 ORD_ORD_BSC_D insert시 ord_seq를 int형으로 ++ 하고 그에 맞게 GF_PRDT_ORD_SEQ를 셋팅하는데. 재고 셋팅 후 tmp_ord_dtl_seq 정렬로 오지 않기 때문에 GF_PRDT_ORD_SEQ까지 틀어져서 다시 정렬함
//        Collections.sort(orderProductList, (OrderProductSVO o1, OrderProductSVO o2) -> o1.getTmpOrdDtlSeq() -o2.getTmpOrdDtlSeq());

        return orderProductList;
    }


    @Override
    public void orderReceipt(OrderMasterSVO orderMasterSVO, PayTransVO payTransVO) throws RestException {
    	
    	boolean nonCstYN = false;

        if(StringUtils.isEmpty(orderMasterSVO.getCstId())){
        	nonCstYN = true;
            orderMasterSVO.setCstId(createCstId(orderMasterSVO, payTransVO));
        }
        LOG.info("orderMasterSVO =============> {}", orderMasterSVO);

        //KSHOPSR-2889 간헐적 발생하는 ord_ord_bsc_m pk 오류. 조회 후 존재하지 않으면 수행한다
        //String ordIdExistsYn = orderPayMapper.getOrderIdExistsFromMaster(orderMasterSVO.getOrdId());

        //if (CodeConstants.YN_N.equals(ordIdExistsYn)) {
            orderPayMapper.insertOrderMaster(orderMasterSVO);

        int ordSeq = 1;
        String upperOrdSeq = "";

        // KSHOPSR-2205 선물하기
        // 선물하기 주문인지 조회
        String orderType = CommonConstants.ORDER_TYPE_OD;
        PresentOrderInfoRVO existPresentInfo = presentOrderMapper.selectExistPresentOrd(payTransVO);
        if (StringUtil.isNotEmpty(existPresentInfo)) {
        	orderType = CommonConstants.ORDER_TYPE_PRESENT;
        	orderMasterSVO.setPresentSendType(existPresentInfo.getPresentSendType()); // 선물 전송 타입 (01:문자, 02:카카오톡) 
        }
        orderMasterSVO.setOrderType(orderType);

        for(OrderDeliverySVO delivery: orderMasterSVO.getOrderDeliveryList()){
            String cstDlvAddrId = "";
            LOG.info(">>>>>>>>>> deliversy : {}, {}, {}", delivery.getNewDlvpYn(), delivery.getDlvpSavYn(), delivery.getBscAddrYn());
            delivery.setCstId(orderMasterSVO.getCstId());
            if(CodeConstants.YN_Y.equals(delivery.getNewDlvpYn())) {
                delivery.setInstprId(orderMasterSVO.getInstprId());
                delivery.setMdfprId(orderMasterSVO.getMdfprId());
                
                Map<String, Object> insertMap = new HashMap<String, Object>();
                insertMap.put("cstId", delivery.getCstId());
                insertMap.put("telNo", delivery.getCngMblTelno());
                insertMap.put("instprId", orderMasterSVO.getInstprId());
                insertMap.put("mdfprId", orderMasterSVO.getMdfprId());

                    if(CodeConstants.YN_N.equals(delivery.getDlvpSavYn())) {
                        delivery.setUseYn(CodeConstants.YN_N);
                    }

                    if(CodeConstants.YN_Y.equals(delivery.getBscAddrYn())) {

                        if (!nonCstYN) {

                            //KSHOPSR-1760 회원일경우 신규배송지 + 기본배송지로 설정시 전화번호 이력 테이블 삭제후 추가
                            try {
                                LOG.info("insertMap =====> {}", insertMap);
                                orderPayMapper.deleteOrdCstTelnoH(insertMap);
                                orderPayMapper.insertOrdCstTelnoH(insertMap);
                            } catch(Exception e) {
                                LOG.error("General receipt deleteOrdCstTelnoH error : " + e.toString());
                            }
                        }
                        orderPayMapper.updateCstDlvBscAddrYn(insertMap);
                    }

                    //KSHOPSR-1867 주문서에서 저장버튼 체크시 회원테이블(기본배송지)에 insert
                    if (CodeConstants.YN_Y.equals(payTransVO.getIndvIhrtCuclMarkUseYn())) { //저장여부 Y일때만 저장
                        delivery.setIndvIhrtCuclMark(payTransVO.getIndvIhrtCuclMark());
                    }
                    delivery.setIndvIhrtCuclMarkUseYn(payTransVO.getIndvIhrtCuclMarkUseYn());   //저장여부 상태는 항상 저장

                    //비회원일 경우 기본주소여부를 Y로 세팅함.
                    if(nonCstYN) {
                        delivery.setBscAddrYn(CodeConstants.YN_Y);
                        delivery.setUseYn(CodeConstants.YN_Y);
                        delivery.setDlvpSavYn(CodeConstants.YN_Y);
                    }

                // KSHOPSR-2205 선물하기
                if (CommonConstants.ORDER_TYPE_PRESENT.equals(orderMasterSVO.getOrderType())) {
                	delivery.setDlvAddrTpCd(CodeConstants.PRESENT_ADDR_TP_CD); //선물하기 구분
                }

                orderPayMapper.insertOrderDelivery(delivery);
                
                // 비회원인 경우 전화번호 이력 테이블 입력 추가 2020-10-27 by Andrew Kim
                if(nonCstYN) {
                	// KSHOPPSR-13819 createCstId()에서 전화번호 이력테이블에 insert처리 하고 있음 
                	/*try {
                	    orderPayMapper.insertOrdCstTelnoH(insertMap);
                	} catch(Exception e) {
                		LOG.error("General receipt insertOrdCstTelnoH error : " + e.toString());
                	}*/
                	
 
                	// 비회원 주문 시 고객 주문 집계 테이블 데이터 입력 추가 2020-10-28 by Andrew Kim
                	Map<String, Object> prstMap = new HashMap<String, Object>();
                	prstMap.put("cstId", delivery.getCstId());
                	prstMap.put("instprId", orderMasterSVO.getInstprId());
                	prstMap.put("mdfprId", orderMasterSVO.getMdfprId());
                	
                	int orderQty = 0;
            		BigDecimal orderAmt = new BigDecimal(0);
                	List<OrderProductSVO> orderProductList = delivery.getOrderProductList();
                	
                	if(null != orderProductList && 0 < orderProductList.size()) {
                		for(int i = 0; i < orderProductList.size();  i++) {
                			orderQty = orderQty + orderProductList.get(i).getOrdQty();
                			orderAmt = orderAmt.add(orderProductList.get(i).getRlOrdAmt());
                			
                			LOG.info("=====orderQty : " + orderQty + "========orderAmt : " + orderAmt);
                		}
                		
                		prstMap.put("ordQty", orderQty);
                		prstMap.put("ordAmt", orderAmt);
                	} else {
                		prstMap.put("ordQty", 0);
                		prstMap.put("ordAmt", 0);
                	}
                	prstMap.put("ordQty", orderQty);
            		prstMap.put("ordAmt", orderAmt);
            		
            		int dlvfAmt = 0;
            		List<OrderDeliveryFeeSVO> deliveryFeeList = delivery.getOrderDeliveryFeeList();

            		if(null != deliveryFeeList && 0 < deliveryFeeList.size()) {
            			for(int i = 0; i < deliveryFeeList.size(); i++) {
            				dlvfAmt += Integer.parseInt(deliveryFeeList.get(i).getDlvfAmt());
            			}
            		}
            		prstMap.put("dlvfAmt", dlvfAmt);
                	 
                	if("EC".equals(orderMasterSVO.getInstprId())) {
                		prstMap.put("intSlsTpCd", "02");
                		prstMap.put("rcntCnncMdaTpCd", "61");
                	} else {
                		prstMap.put("intSlsTpCd", "03");
                		prstMap.put("rcntCnncMdaTpCd", "62");
                	}
                	
                    try {
                        orderPayMapper.insertOrdCstOrdPrstS(prstMap);
                    } catch(Exception e) {
                    	LOG.error("General receipt insertOrdCstOrdPrstS error : " + e.toString());
                    }
                }

                    cstDlvAddrId = orderMasterSVO.getCstId()+delivery.getDlvAddrSeq();
                }else{
                    cstDlvAddrId = delivery.getCstDlvAddrId();

                    //KSHOPSR-1867 주문서에서 개인통관부호 회원정보(기본배송지) update
                    if (CodeConstants.YN_Y.equals(payTransVO.getIndvIhrtCuclMarkUseYn())) { //저장여부가 Y일때만 저장
                        delivery.setIndvIhrtCuclMark(payTransVO.getIndvIhrtCuclMark());
                    }
                    delivery.setMdfprId(orderMasterSVO.getMdfprId());
                    delivery.setIndvIhrtCuclMarkUseYn(payTransVO.getIndvIhrtCuclMarkUseYn());   //저장여부는 항상 저장하여 주문서에 checked 또는 non-checked 표현 해준다
                    orderPayMapper.updateIndvIhrtCuclMarkAndYn(delivery);
                }

                for(OrderProductSVO product: delivery.getOrderProductList()){
                    if(!"Y".equals(product.getGfYn())){
                        upperOrdSeq = StringUtils.leftPad(String.valueOf(ordSeq),3,'0');
                    }else{
                        product.setGfPrdtOrdSeq(upperOrdSeq);
                    }
                    product.setCstDlvAddrId(cstDlvAddrId);//고객배송주소ID
                    product.setInstprId(orderMasterSVO.getInstprId());//등록자
                    product.setMdfprId(orderMasterSVO.getMdfprId());//수정자
                    product.setOrdSeq(StringUtils.leftPad(String.valueOf(ordSeq++),3,'0'));//주문일련번호
                    product.setCstId(orderMasterSVO.getCstId());//고객ID
                    product.setOrdQtyTpCd(product.getOrderStock().getOrdQtyTpCd()); //주문수량구분코드
                    product.setAcpWayTpCd(orderMasterSVO.getAcpWayTpCd()); //접수방법구분코드
                    //product.setPrdChcSeq("001");
                    product.setStkoClsfTpCd("110");//출고유형구분코드 일반추하로 하드 코드 확인 필요
//                product.setPnTrtTpCd(StringUtils.isBlank(payTransVO.getCstIfyVal())?"00":"90"); //적립금대상구분코드 회원:00 비회원:90 적립금부여일경우만 들어가야할 것 같지만 일단 BO기준으로 넣음.
                    product.setPnTrtTpCd(nonCstYN?"90":"00");
                    product.setPnAlwnAmt(nonCstYN?"0":product.getPnAlwnAmt());  //KSHOPSR-978 비회원 주문건 주문상세 테이블에 0 입력

                    /*
                    if(!CodeConstants.YN_Y.equals(SessionUtil.getUmmryn())) {       //미통합회원 적립금 없음 처리
                        product.setPnTrtTpCd("00");
                        product.setPnAlwnAmt("0");
                    }
                     */

                    product.setPayCmpDateCd(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payTransVO.getPayMnsCtlId())?"1":"0");
                    //KSHOPSR-1406
                    /*
                     * KSHOPSR-7225:2022.08.09:배송예정일적용.
                     */
                    product.setStkoArrDate(super.setStkoDlvArrDate(product,false)); //출고예정일자
                    //출고예정일자를 조회하지 못할경우 DateUtil에서 오류
                    if (StringUtil.isEmpty(product.getStkoArrDate())) {
                        product.setDlvArrDtm(product.getStkoArrDate());
                    } else {
                        //product.setDlvArrDtm(DateUtil.addDate(Calendar.DATE, DateUtil.parse(product.getStkoArrDate(), "yyyy-MM-dd"), 1, "yyyy-MM-dd"));     //배송예정일시 (출고예정일 + 1)
                        product.setDlvArrDtm(super.setStkoDlvArrDate(product,true)); 	//배송예정일시
                    }

                    //TODO 출고예정일자
                    //TODO 배송예정일시
                    //TODO 매출공급금액
                    if(!"Y".equals(product.getGfYn())){
                        if(CodeConstants.PRS_CLSF_CD_00.equals(product.getPrsClsfCd())) {
                            product.setSlsSplyAmt(product.getRlOrdNamt());
                            orderLog.debug("AMTordId : {} , prsClsfCd : {}, slsSplyAmt : {}",product.getOrdId(),product.getPrsClsfCd(),product.getSlsSplyAmt());
                        }else if(CodeConstants.PRS_CLSF_CD_10.equals(product.getPrsClsfCd())) {
                            product.setSlsSplyAmt(product.getRlOrdNamt().subtract( product.getPrsCost().multiply(BigDecimal.valueOf(product.getOrdQty()))));
                            orderLog.debug("AMTordId : {} , prsClsfCd : {}, slsSplyAmt : {}, rlOrdNamt : {}, prsCost : {} , ordQty : {}",product.getOrdId(),product.getPrsClsfCd(),product.getSlsSplyAmt(),product.getRlOrdNamt(),product.getPrsCost(), product.getOrdQty());
                        }else if(CodeConstants.PRS_CLSF_CD_20.equals(product.getPrsClsfCd())) {
//                        ROUND( ( 실제주문금액- (매입가격(PRS_PC) * 주문수량) )/1 .1, 0)
	                	product.setSlsSplyAmt(
                                (product.getRlOrdAmt().subtract(
	                	            product.getPrsPc().multiply(BigDecimal.valueOf(product.getOrdQty()))
                                )
                                ).divide(BigDecimal.valueOf(1.1),BigDecimal.ROUND_HALF_UP)
                        );
                        orderLog.debug("AMTordId : {} , prsClsfCd : {}, slsSplyAmt : {}, rlOrdAmt : {}, prsPc : {}, ordQty : {}, ",product.getOrdId(),product.getPrsClsfCd(),product.getSlsSplyAmt(),product.getRlOrdAmt() ,product.getPrsPc() ,product.getOrdQty());
	                }
                } else {
                    //사은품 매출공급액 *수량
                    product.setSlsSplyAmt(product.getSlsSplyAmt().multiply(BigDecimal.valueOf(product.getOrdQty())));
                }
                
//             // 회원인 경우 상품 구매 시 입력되는 적립금 지급 대상 금액 재계산 처리 추가 - 쿠폰 적용 시 적립금 지급 대상 금액에 오류가 발생하는 경우 대응 2021-02-24 by Andrew Kim
//                for(OrderDiscountSVO discount: product.getOrderDiscountList()){
//                	// 적립금 지급 프로모션인 경우 상품의 적립금 지급 대상 금액 재계산
//                	if(CodeConstants.OFR_CLS_CLSF_CD_20.equals(discount.getOfrClsClsfCd())) {
//                		// 회원이면서 사은품이 아닌 경우
//                		if(null != product.getCstId() && !"".equals(product.getCstId()) && "N".equals(product.getGfYn())) {
//                			BigDecimal ofrAmt = BigDecimal.valueOf(0);
//                            BigDecimal pnAlwnAmt = BigDecimal.valueOf(0);
//                            BigDecimal rlOrdAmt = BigDecimal.valueOf(0);
//
//                            rlOrdAmt = product.getRlOrdAmt();
//                            ofrAmt = discount.getOfrAmt();
//
//                            // 적립금 지급 방식이 정률인 경우에는 계산하여 입력하고 정액인 경우에는 그대로 입력
//                            if("2".equals(discount.getFeeRtAmntTpCd())) {
//                            	 //pnAlwnAmt = ordAmt.multiply(ofrAmt);
//                            	pnAlwnAmt = rlOrdAmt.multiply(ofrAmt.divide(BigDecimal.valueOf(100)));
//                            	pnAlwnAmt = pnAlwnAmt.setScale(0, RoundingMode.HALF_EVEN);    // 소수점 이하가 발생하면 반올림 처리
//                            } else {
//                            	pnAlwnAmt = ofrAmt;
//                            }
//
//                         // 적립금 지급 대상 금액 계산된 값으로 세팅
//                            // 계산된 적립금이 최대 지급액보다 클 경우 최대 지급액이 지급되도록 수정 2021-03-15 by Andrew Kim
//                            BigDecimal maxSvngAmt = BigDecimal.valueOf(0);
//                            try {
//                            	maxSvngAmt = mypageOrderMapper.getMaxSvngAmt(discount.getIntgEventId());
//                            } catch(Exception e) {
//                            }
//
//                            if(maxSvngAmt.compareTo(BigDecimal.valueOf(0)) > 0) {
//	                            if(pnAlwnAmt.compareTo(maxSvngAmt) > 0) {
//	                            	pnAlwnAmt = maxSvngAmt;
//	                            }
//                            }
//
//                            product.setPnAlwnAmt(String.valueOf(pnAlwnAmt));
//                            discount.setDsnAmt(pnAlwnAmt);
//                            discount.setTotalDsnAmt(pnAlwnAmt.multiply(BigDecimal.valueOf(product.getOrdQty())));
//                		}
//                	}
//                }

                //KSHOPSR-1867 개인통관부호 셋팅
                if (CodeConstants.YN_Y.equals(product.getOssDrctPrchYn())) {
                    product.setIndvIhrtCuclMark(payTransVO.getIndvIhrtCuclMark());
                }

                //상품 기본 저장
                product.setPrdChcSeq(tempOrderMapper.selectPrdChcSeq());
                // KSHOPSR-446 MCN 실적확인을 위한 매출분기기준 및 BI항목 적용
                if(!"".equals(StringUtil.defaultString(product.getAllCoId()))) {
            		if(product.getAllCoId().length() < 6) {
            			// TVAPP에서 들어오는경우 url에 mcnshpcd가 중복되게 들어옴 그래서 max2자리인데 중복되어서 총 4자리게 됨
            			product.setShpTpCd(product.getAllCoId().substring(0,2));
            			product.setAllCoId("");
            		} else {
            			if(!product.getMdaCd().contains("EC") && !product.getMdaCd().contains("MC")) {
                			product.setAllCoId("");    // 매체코드가 EC또는 MC를 포함하지 않은 경우 제휴사 코드 빈값 세팅
                		}
                	}
                }
                
                // MD 사용자 아이디 저장을 위한 조회 처리 추가 2020-12-18 by Andrew Kim
                if(StringUtils.isNotEmpty(product.getPrdId())) {
                	String mdUsrId = "";
                	Map<String, Object> paramMap = new HashMap<String, Object>();
                	paramMap.put("prdId", product.getPrdId());
                	
                	mdUsrId = orderPayMapper.selectMdUsrId(paramMap);
                	
                	if(null != mdUsrId && !"".equals(mdUsrId)) {
                		product.setMdUsrId(mdUsrId);
                	}
                }
                
                // KSHOPSR-2205 선물하기
                product.setGiftYn(CodeConstants.YN_N);
                if (CommonConstants.ORDER_TYPE_PRESENT.equals(orderMasterSVO.getOrderType())) {
                	product.setGiftYn(CodeConstants.YN_Y); // 선물하기 여부
                }

                // KSHOPSR-4553 배송메시지 중 '(최근)' 문자열 제거
                if(product.getDlvMsgCnn() != null && product.getDlvMsgCnn().startsWith("(최근) ")) {
                    product.setDlvMsgCnn(product.getDlvMsgCnn().substring(5));
                }
                
                
                if ("Y".equals(product.getGfYn())) {
                	OrderDiscountSVO gfPromoInfo = orderPayMapper.selectGiftPromotionInfo(product.getGfPmtId());
                	
                	if (StringUtil.isNotEmpty(gfPromoInfo)) {
                		product.setOfrPrvsPntmTpCd(gfPromoInfo.getOfrPrvsPntmTpCd());
                		product.setOfrPrvsPntmAftDdCunt(gfPromoInfo.getOfrPrvsPntmAftDdCunt());
                		
                    	// 사은품 프로모션 오퍼제공시점 구분코드가 15(배송완료)인경우에만 출고예정일, 배송예정일 계산  
                    	if (StringUtil.isNotEmpty(gfPromoInfo) && StringUtil.isNotEmpty(gfPromoInfo.getOfrPrvsPntmTpCd()) && "15".equals(gfPromoInfo.getOfrPrvsPntmTpCd())) {
                    		// 주문상품의 출고예정일자 조회 
                    		OrderProductSVO result = delivery.getOrderProductList().stream()
                    										.filter(prd -> prd.getOrdId().equals(product.getGfPrdtOrdId()) && prd.getOrdSeq().equals(product.getGfPrdtOrdSeq()))
                    										.findAny()
                    										.orElse(null);
                    		
                    		if (StringUtil.isNotEmpty(result) && StringUtil.isNotEmpty(result.getDlvArrDtm())) {
                    			// 사은품 출고예정일자 
                        		String giftStkoArrDate = "";
                        		String giftDlvArrDate = "";
                        		Map<String,Object> giftDlvArrMap = new HashMap<String,Object>();
                        		giftDlvArrMap.put("DLV_YN", "N");
                        		giftDlvArrMap.put("UNT_PRD_ID", product.getUntPrdId());
                        		giftDlvArrMap.put("STKO_ARR_DATE", result.getDlvArrDtm());
                        		giftDlvArrMap.put("OFR_PRVS_PNTM_AFT_DD_CUNT", product.getOfrPrvsPntmAftDdCunt());
                        		giftDlvArrMap.put("CALC_DAY", 1);
                        		
                        		giftDlvArrMap = orderPayMapper.selectOrdDlvArrDayWithWokDay(giftDlvArrMap);
                        		if (giftDlvArrMap != null && giftDlvArrMap.get("DLV_ARR_DTM") != null) {
                        			giftStkoArrDate = StringUtil.defaultString(giftDlvArrMap.get("DLV_ARR_DTM")); 
    							} else {
    								giftStkoArrDate = DateUtil.addDate(Calendar.DATE, DateUtil.parse(result.getDlvArrDtm(), "yyyy-MM-dd"), product.getOfrPrvsPntmAftDdCunt(), "yyyy-MM-dd"); 
    							}
                        		
                        		product.setStkoArrDate(giftStkoArrDate);
                        		
                        		// 사은품 배송예정일자 
                        		giftDlvArrMap.put("DLV_YN", "Y");
                        		giftDlvArrMap.put("UNT_PRD_ID", product.getUntPrdId());
                        		giftDlvArrMap.put("STKO_ARR_DATE", giftStkoArrDate);
                        		giftDlvArrMap.put("OFR_PRVS_PNTM_AFT_DD_CUNT", 0);
                        		giftDlvArrMap.put("CALC_DAY", 1);
                        		giftDlvArrMap = orderPayMapper.selectOrdDlvArrDayWithWokDay(giftDlvArrMap);
                        				
                        		if (giftDlvArrMap != null && giftDlvArrMap.get("DLV_ARR_DTM") != null) {
                        			giftDlvArrDate = (String) giftDlvArrMap.get("DLV_ARR_DTM");
    							} else {
    								giftDlvArrDate = DateUtil.addDate(Calendar.DATE, DateUtil.parse(giftStkoArrDate, "yyyy-MM-dd"), 1, "yyyy-MM-dd");  
    							}
                        		
                        		product.setDlvArrDtm(giftDlvArrDate);
                    		}
                    	}
                	}
                }
                
                orderPayMapper.insertOrderBaseProduct(product);
                
                if(StringUtils.isNotEmpty(product.getAllCoUsrId())){
                    orderPayMapper.insertOrderAllCtlX(product);
                }
                
                
                
                //상품  저장
                if(!"Y".equals(product.getGfYn())) {    // 주문한 상품의 유형이 사은품인 경우에는 ORD_ORD_PRD_D 테이블에 입력하지 않도록 조건 추가 2020-02-17 by Andrew Kim
                	orderPayMapper.insertOrderProduct(product);
                }

                    //할인 저장
                    // 중복 적립금 입력 제거 처리 추가 2020-11-10 by Andrew Kim
//                List<OrderDiscountSVO> promoList = new ArrayList<OrderDiscountSVO>();
//                promoList = product.getOrderDiscountList();
//
//                List<OrderDiscountSVO> realPromoList = new ArrayList<OrderDiscountSVO>(new HashSet<OrderDiscountSVO>(promoList));    // 동일한 정보가 들어가 있는 프로모션에 대한 중복 제거 처리  2020-11-10 by Andrew Kim
                
                List<String> containsIntgEventId = new ArrayList<String>();
                
                // KSHOPSR-15340 주문금액 기준 할인금액 미일치건 개선 (할인 테이블 저장시점에 한번더 결제금액 체크)
                if(!"Y".equals(product.getGfYn())) {
                	BigDecimal tmpAmt = orderMapper.selectOrderCheckAmt(payTransVO);
                    if (payTransVO.getRlTotalOrdAmt().compareTo(BigDecimal.ZERO) > 0 && payTransVO.getRlTotalOrdAmt().compareTo(tmpAmt) != 0) {	
                		orderLog.info("[결제금액 위변조 체크 error] orderReceipt 주문번호:{}, 결제요청금액:{}, DB에서 계산한 금액:{}", payTransVO.getOrdId(), payTransVO.getRlTotalOrdAmt(), tmpAmt);
                        throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "주문 정보가 변경되어 정상적으로 처리되지 않았습니다.");
                    }
                }
                
                // KSHOPSR-16998 주문 사은품 중복 생성 개선 (사은품/추가구성품)
                Set<String> giftPromokey = new HashSet<>();
                List<OrderDiscountSVO> filterDiscountList = new ArrayList<>();
                
                Optional.ofNullable(product.getOrderDiscountList())
                		.orElse(Collections.emptyList())
		                .forEach(discount -> {
		                    if ("10".equals(discount.getOfrClsClsfCd()) || "90".equals(discount.getOfrClsClsfCd())) {
		                        String promoKey = discount.getTmpOrdSeq() + "" + discount.getTmpOrdDtlSeq()+ "" + (discount.getIntgEventId() != null ? discount.getIntgEventId() : "");
		                        if (giftPromokey.add(promoKey)) {
		                        	filterDiscountList.add(discount);
		                        } 
		                    } else {
		                    	filterDiscountList.add(discount);
		                    }
		                });
                product.setOrderDiscountList(filterDiscountList);
                
                for(OrderDiscountSVO discount: product.getOrderDiscountList()){
                //for(OrderDiscountSVO discount: realPromoList){
                    LOG.info("orderReceipt discount >>>>>>> discount : {}, ofrClsClsfCd : {}, containsIntgEventId : {}", discount, discount.getOfrClsClsfCd(), containsIntgEventId);
                    if (!containsIntgEventId.contains(discount.getIntgEventId()) || !CodeConstants.OFR_CLS_CLSF_CD_20.equals(discount.getOfrClsClsfCd())) {
                        if(CodeConstants.YN_Y.equals(discount.getLmtdQtyYn())) {
                            //제한 수량 프로모션인 경우 등록
                            PromotionOrdPmtAcpXSVO ordPmtAcpXSVO = new PromotionOrdPmtAcpXSVO();
                            ordPmtAcpXSVO.setIntgEventId(discount.getIntgEventId());
                            ordPmtAcpXSVO.setOrdId(product.getOrdId());
                            ordPmtAcpXSVO.setPrdChcSeq(product.getPrdChcSeq());
                            ordPmtAcpXSVO.setOrdSeq(product.getOrdSeq());
                            ordPmtAcpXSVO.setOrdQty(product.getOrdQty());
                            ordPmtAcpXSVO.setInstprId(orderMasterSVO.getInstprId());
                            ordPmtAcpXSVO.setMdfprId(orderMasterSVO.getMdfprId());

                            promotionService.insertOrdPmtAcpX(ordPmtAcpXSVO);
                        }
                        discount.setInstprId(orderMasterSVO.getInstprId());
                        discount.setMdfprId(orderMasterSVO.getMdfprId());
                        discount.setOrgOrdId(product.getOrdId());
                        discount.setOrgOrdSeq(product.getOrdSeq());
                        discount.setPrdId(product.getPrdId());

                        // 할인상세 입력 시 프로모션 아이디 값이 null로 들어가는 부분에 대해 null이 입력되지 않도록 대응 추가 2022-06-15 by Andrew Kim
                        if(null != discount) {
                            if(null != discount.getIntgEventId() && !"".equals(discount.getIntgEventId()) && 0 < discount.getIntgEventId().length()) {
                        	    if(discount.getIntgEventId().contains("null")) {
                                    discount.setIntgEventId("");
                                }
                            }
                        }

                        // 할인정보 저장 시 쿠폰인 경우 쿠폰의 할인 금액이 0원보다 큰 경우에만 할인상세 입력 처리 2021-02-09 by Andrew Kim
                        if(CodeConstants.OFR_CLS_CLSF_CD_50.equals(discount.getOfrClsClsfCd())) {
                        	if(discount.getDsnAmt().compareTo(BigDecimal.ZERO) > 0) {
                        	    // 쿠폰 입력 대상 정보의 프로모션 아이디 값에 텍스트로 null이 들어가 있는 경우 프로모션 아이디값이 빈 값으로 입력되도록 수정 2022-09-20 by Andrew Kim
                        	    if(null != discount.getIntgEventId() && !"".equals(discount.getIntgEventId()) && 0 < discount.getIntgEventId().length()) {
                        	        if(discount.getIntgEventId().contains("null")) {
                        	            discount.setIntgEventId("");
                                    }
                                }
                                orderPayMapper.insertDiscount(discount);
                        	} 
                        } else if(CodeConstants.OFR_CLS_CLSF_CD_20.equals(discount.getOfrClsClsfCd())) { 
                            //2021.06.21 KSHOPSR-3777 구매적립금 기준금액 적용
                            if(product.getRlOrdAmt().subtract(discount.getApStdAmt()).compareTo(BigDecimal.ZERO) > 0){
                        		orderPayMapper.insertDiscount(discount);
                        	}
                        } else {
                        	orderPayMapper.insertDiscount(discount);
                        }
                        
                        //적립금 부여 상세 저장
                        //통합회원만 적립금 지급
                       if(CodeConstants.OFR_CLS_CLSF_CD_20.equals(discount.getOfrClsClsfCd())) {
                    	   //2021.06.21 KSHOPSR-3777 구매적립금 기준금액 적용
                    	   if(product.getRlOrdAmt().subtract(discount.getApStdAmt()).compareTo(BigDecimal.ZERO) > 0){
                    		   
                    		   OrderPointSaveRVO orderPointSaveRVO = new OrderPointSaveRVO();
	                            orderPointSaveRVO.setCstId(orderMasterSVO.getCstId());
	                            orderPointSaveRVO.setOrdId(product.getOrdId());
	                            orderPointSaveRVO.setOrdSeq(product.getOrdSeq());
	                          
	                            orderPointSaveRVO.setPnAmt(discount.getTotalDsnAmt());
	                            orderPointSaveRVO.setPnAlwnRmAmt(discount.getTotalDsnAmt());
	                            orderPointSaveRVO.setPnHngSttCnn(discount.getCpnId());
	                            orderPointSaveRVO.setTktNo(discount.getCpnId());
	                            orderPointSaveRVO.setPnUseDdCunt(discount.getPnUseDdCunt());
	                            orderPointSaveRVO.setIntgEventId(discount.getIntgEventId());
	                            orderPointSaveRVO.setInstprId(orderMasterSVO.getInstprId());
	                            orderPointSaveRVO.setMdfprId(orderMasterSVO.getMdfprId());
	    
	                            orderPayMapper.insertSavePointDetail(orderPointSaveRVO);
	                            //적립금 마스터에 저장
	                            orderPayMapper.insertSavePointDetailM(orderPointSaveRVO);
	                            
                    	   }
                    	   //2021.06.21 KSHOPSR-3777 구매적립금 기준금액 적용 end
                       }

                        
                        
                        //쿠폰 사용처리 - 쿠폰 사용 금액이 0원 이상인 경우에만 쿠폰 사용 처리 2021-02-16 by Andrew Kim
                        if(CodeConstants.OFR_CLS_CLSF_CD_50.equals(discount.getOfrClsClsfCd())) {
                        	if(discount.getDsnAmt().compareTo(BigDecimal.ZERO) > 0) {
                        	    discount.setIseCstId(orderMasterSVO.getCstId());
                                orderPayMapper.updateCouponUseYn(discount);
                        	}
                        }
                        containsIntgEventId.add(discount.getIntgEventId());
                    }
                }
                try {
                    StockOrdSVO stockOrdSVO = new StockOrdSVO();

                    BeanUtils.copyProperties(stockOrdSVO, product.getOrderStock());

                    stockOrdSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_120);
                    stockOrdSVO.setOrdSeq(product.getOrdSeq());
                    stockOrdSVO.setWhNo(product.getWhNo());
                    stockOrdSVO.setPrdChcSeq(product.getPrdChcSeq());
                    stockMapper.insertOrdStockDetail(stockOrdSVO);
                }catch (ReflectiveOperationException e){
                    String cstIfyVal = "";
                    if(orderMasterSVO != null && orderMasterSVO.getPayTransVO() != null && orderMasterSVO.getPayTransVO().getCstIfyVal() != null){
                        cstIfyVal = orderMasterSVO.getPayTransVO().getCstIfyVal();
                    }
                    orderLog.info("orderReceipt insertOrdStockDetail custId : {},  cstIfyVal : {}, 재고 설정 변경 오류 : ",orderMasterSVO.getCstId(), cstIfyVal, e);
                    throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "주문이 정상적으로 처리되지 않았습니다.");
                }
            }
            for(OrderDeliveryFeeSVO deliveryFee: delivery.getOrderDeliveryFeeList()){
                deliveryFee.setInstprId(orderMasterSVO.getInstprId());
                deliveryFee.setMdfprId(orderMasterSVO.getMdfprId());
                deliveryFee.setOrdId(orderMasterSVO.getOrdId());
                deliveryFee.setCstDlvAddrId(cstDlvAddrId);
                //배송비 저장
                orderPayMapper.insertOrderDeliveryFee(deliveryFee);
            }

            // KSHOPSR-2205 선물하기 - 주문매핑테이블 상태  UPDATE
            if (CommonConstants.ORDER_TYPE_PRESENT.equals(orderMasterSVO.getOrderType())) {
            	PresentOrderMappingSVO presentOrd = new PresentOrderMappingSVO();
            	presentOrd.setTmpOrdSeq(payTransVO.getTmpOrdSeq());
            	presentOrd.setOrdId(orderMasterSVO.getOrdId());
            	presentOrd.setGfStsCd(CodeConstants.PRESENT_ORD_STS_CD_10);
            	presentOrd.setMdfprId(orderMasterSVO.getMdfprId());

            	// 대기 주문상태로 UPDATE
            	presentOrderMapper.updatePresentOrderInfo(presentOrd);
            }
        }

            orderPayMapper.updateDiscountGift(orderMasterSVO.getOrdId());

            //재고 상태 변경
//        StockOrdSVO stockOrdSVO = new StockOrdSVO();
//        stockOrdSVO.setOrdId(payTransVO.getOrdId());
//        stockOrdSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_100);
//        stockMapper.deleteOrdStockDetail(stockOrdSVO);
//        } else {
//            LOG.info("orderReceipt order id - existsYn : {}, order id : {}", ordIdExistsYn, orderMasterSVO.getOrdId());
//        }

    }

    @Override
    public OrderMasterSVO orderComplete(PayTransVO payTransVO, OrderMasterSVO orderMasterSVO) throws RestException {
        PayTransVO rvo = null;
        // 적립금 결제
        if(payTransVO.getUsePssPnAmt() != null && payTransVO.getUsePssPnAmt().compareTo(BigDecimal.ZERO) > 0) {
            // KSHOPSR-4976 주문 데이터 저장 시 적립금 사용 가능 금액 체크
            BigDecimal usePssPnAmt = tempOrderMapper.selectUsePssPnAmt(orderMasterSVO.getCstId());
            LOG.info("check pn amt -> 적립금 사용 예정 금액 : {}, 적립금 사용 가능 금액 : {}", payTransVO.getUsePssPnAmt(), usePssPnAmt);

            if(payTransVO.getUsePssPnAmt().compareTo(usePssPnAmt) > 0) {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "적립금 사용 가능 금액이 부족합니다.");
            }

            super.orderPointUsePay(payTransVO, orderMasterSVO);
        }

        // 알파포인트 결제
        if (payTransVO.getUseAlphaPnAmt() != null && payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
        	super.orderAlphaPointUsePay(payTransVO, orderMasterSVO);
        }

        LOG.info(">>>>>>>>>포인트로만 결제 여부 >>>>>>>>:{}", payTransVO.getOnlyPointYN());
        LOG.info(">>>>>>>>>적립금 결제금액 >>>>>>>>:{}", payTransVO.getUsePssPnAmt());
        LOG.info(">>>>>>>>>알파포인트 결제금액 >>>>>>>>:{}", payTransVO.getUseAlphaPnAmt());
        
        //PG 결제
        if(CodeConstants.YN_N.equals(payTransVO.getOnlyPointYN())) {
            try{
            	// 앱결제페이인경우 승인처리 별도로 처리 (PG사 구분이 아니기때문에)
            	if (PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(payTransVO.getPayMnsCtlId())) {
            		rvo = super.appPayResultTrans(payTransVO, orderMasterSVO);
            	} else {
            		rvo = super.pgResultTrans(payTransVO, orderMasterSVO);
            	}
                rvo.setUsePssPnAmt(payTransVO.getUsePssPnAmt());
                rvo.setUseAlphaPnAmt(payTransVO.getUseAlphaPnAmt());
                
                //2020-01-21 할인 테이블에 청구 할인 등록
                if(StringUtil.isNotEmpty(payTransVO.getBillingDsnEventId())) {// 청구 할인 이벤트 아이디가 있으면
                    OrderDiscountSVO billingDiscount = new OrderDiscountSVO();
                    billingDiscount.setOrgOrdId(orderMasterSVO.getOrdId());
                    billingDiscount.setIntgEventId(payTransVO.getBillingDsnEventId());
                    billingDiscount.setInstprId(orderMasterSVO.getInstprId());
                    billingDiscount.setMdfprId(orderMasterSVO.getMdfprId());
                    orderPayMapper.insertBillingDiscount(billingDiscount);
                }
            }catch (OrderPgRestException e) { //NKSHOPEMC-491 결제데이터 누락된 주문생성 오류 수정 - 기존로직에서 최대한 영향 없이 진행하려고 신규Exception생성 
            	orderLog.info("orderComplete OrderPgRestException custId : {},  cstIfyVal : {}, e : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);

                //b2c 알파 포인트 취소 연동
                if (payTransVO.getUseAlphaPnAmt() != null && payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
                    super.orderAlphaPointUsePayCancel(payTransVO, orderMasterSVO);
                }

                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "주문이 정상적으로 처리되지 않았습니다.");
            }catch (RestException e){

                //b2c 알파 포인트 취소 연동
                if (payTransVO.getUseAlphaPnAmt() != null && payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
                    super.orderAlphaPointUsePayCancel(payTransVO, orderMasterSVO);
                }

                if(rvo != null) {
                    orderLog.info("orderComplete RestException custId : {},  cstIfyVal : {}, rvo : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), rvo.toString(), e);
                    throw new OrderRestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getPayMessage());
                }else{
                    orderLog.info("orderComplete RestException custId : {},  cstIfyVal : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
                    throw new OrderRestException(HttpStatus.INTERNAL_SERVER_ERROR, "주문이 정상적으로 처리되지 않았습니다.");
                }
            }catch(Exception e){
                //b2c 알파 포인트 취소 연동
                if (payTransVO.getUseAlphaPnAmt() != null && payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
                    super.orderAlphaPointUsePayCancel(payTransVO, orderMasterSVO);
                }

                if(rvo != null) {
                    orderLog.info("orderComplete RestException custId : {},  cstIfyVal : {}, rvo : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), rvo.toString(), e);
                    throw new OrderRestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getPayMessage());
                }else{
                    orderLog.info("orderComplete RestException custId : {},  cstIfyVal : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
                    throw new OrderRestException(HttpStatus.INTERNAL_SERVER_ERROR, "주문이 정상적으로 처리되지 않았습니다.");
                }
            }

            //pg 연동은 잘 됐으나 오류 값이 리턴 됐을 경우 모두 rollback 한다.
            if (!rvo.isPayState()) {
                orderLog.info("orderComplete PayState custId : {},  cstIfyVal : {}, rvo : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), rvo.toString());
                //b2c 알파 포인트 취소 연동
                if (payTransVO.getUseAlphaPnAmt() != null && payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
                    super.orderAlphaPointUsePayCancel(payTransVO, orderMasterSVO);
                }

                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getPayMessage());
            }
            orderMasterSVO.setPayTransVO(rvo);
        }else {
        	orderMasterSVO.setPayTransVO(payTransVO);
        }
        orderLog.info("ordercomplete added kpay for cashreceipts : {}", payTransVO);
        
        //영수증 처리
        //현금영수증 k뱅크 추가 2020.03.09
        // KSHOPSR-3206 네이버페이 현금영수증 추가 
        // 알파포인트 현금영수증 추가
        // 'Payco', '카카오페이' 현금 영수증 추가
        if (PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payTransVO.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_BANK.equals(payTransVO.getPayMnsCtlId())
                || PgConstants.PAY_MNS_CTL_ID_KPAY.equals(payTransVO.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_NAVERPAY.equals(payTransVO.getPayMnsCtlId())
                || PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(payTransVO.getPayMnsCtlId())
                || PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK.equals(payTransVO.getPayMnsCtlId())||PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK.equals(payTransVO.getPayMnsCtlId())|| PgConstants.PAY_MNS_CTL_ID_TOSS_POINT.equals(payTransVO.getPayMnsCtlId())
                || payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
            //KSHOPSR-1867 해외배송상품일경우에는현금영수증 정보 등록하지 못함. 해외배송상품은 장바구니 넣고 복수주문 불가
            if (!CodeConstants.YN_Y.equals(orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getOssDrctPrchYn())) {
                insertCashReceiptsList(payTransVO, orderMasterSVO);
            }
        }

        //결제 완료 치기
        if (!PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payTransVO.getPayMnsCtlId())) {
            try {
                orderPayMapper.updateOrderProduct(payTransVO.getOrdId());
            }catch (Exception e){
                orderLog.error("updateOrderStatus error custId : {},  cstIfyVal : {} ",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
            }
        }

        //장바구니 삭제 처리
        try {
            String activeProfile = StringUtils.defaultString(System.getProperty("spring.profiles.active"));

            if(!"local".equals(activeProfile)
                    && !"dev".equals(activeProfile)
                    && !"tb".equals(activeProfile)
            ) {
                orderPayMapper.deleteBasket(payTransVO.getOrdId());
            }
        }catch (Exception e){
            orderLog.error("deleteBasket error custId : {},  cstIfyVal : {} ",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
        }
        //고객별 주문실적 집계 프로시저는
        /*for(OrderDeliverySVO delivery: orderMasterSVO.getOrderDeliveryList()) {
            for(OrderProductSVO product: delivery.getOrderProductList()){
                try{
                    SpOrdCstOrdPrstSVO vo = new SpOrdCstOrdPrstSVO();
                    vo.setCstId(product.getCstId());
                    vo.setOrdId(product.getOrdId());
                    vo.setOrdSeq(product.getOrdSeq());
                    vo.setOrdCnlSeq("");
                    vo.setOrdTyp("1");
                    vo.setSlsTpCd("61".equals(orderMasterSVO.getOrdMdaTpCd()) ? "02" : "03");
                    vo.setUserId(orderMasterSVO.getInstprId());

                    mypageOrderMapper.callSpOrdCstOrdPrstS(vo);
                    if (vo.getRCode() != 0) {
                        LOG.info("주문-고객별 주문실적 집계 프로시져 오류 : {}", vo.toString());
                    }
                }catch (Exception e){
                    LOG.info("주문-고객별 주문실적 집계 프로시져 오류 : ", e);
                }
            }
        }*/

        //TODO 결제완료시 쿠폰발급.
        if(StringUtils.isNotBlank(payTransVO.getCstId())) {
        	super.getDownload1415CouponList(payTransVO, orderMasterSVO);
        }

        // 결제 완료 시점에 고객 전화번호를 전화번호 이력 테이블에 저장 2022-04-18 by Andrew Kim
        String phoneNo = "";
        String telNo = "";
        CustomerReceptionSVO customerSVO = new CustomerReceptionSVO();
        customerSVO.setCstId(orderMasterSVO.getCstId());
        CustomerReceptionRVO customerRVO = customerMapper.getCustomerReceptionForMessage(customerSVO);
        phoneNo = StringUtils.isBlank(orderMasterSVO.getNonCstPhoneNo())?customerRVO.getPhoneNo():orderMasterSVO.getNonCstPhoneNo();

        // 고객번호와 전화번호로 전화번호 이력 테이블에 동일한 전화번호 있는지 확인
        Map<String, Object> telNoMap = new HashMap<String, Object>();
        telNoMap.put("cstId",  orderMasterSVO.getCstId());
        telNoMap.put("telNo", phoneNo);

        telNo = customerMapper.getCstPhoneFromTelnoH(telNoMap);

        if(null != telNo && !"".equals(telNo) && 0 < telNo.length()) {

        } else {
            // 고객번호와 전화번호로 확인하여 동일한 전화번호 등록되어 있지 않을 경우 전화번호 이력 테이블에 전화번호 입력 처리
            CustomerTelNoSVO telnoSVO = new CustomerTelNoSVO();
            telnoSVO.setCustId(orderMasterSVO.getCstId());
            telnoSVO.setPhoneNo(phoneNo);
            telnoSVO.setInstprId(orderMasterSVO.getInstprId());
            telnoSVO.setMdfprId(orderMasterSVO.getMdfprId());

            customerMapper.insertJoinCustomerTelno(telnoSVO);
        }
        
        // 새벽배송 상품인경우 알림톡 전송시 배송예정일 표시제외 템플릿 
        String oasisPrdYn = CodeConstants.YN_N;
        CommCodeVO ccvo = new CommCodeVO();
		ccvo.setCodeGrpId("OASIS_EMDLV_PRD");
		List<CommCodeVO> oasisPrdList = orderMapper.selectBOCodeInfo(ccvo);
		if (oasisPrdList != null && oasisPrdList.size() > 0) {
    		for (CommCodeVO oasisPrd : oasisPrdList) {
    			for(OrderDeliverySVO delivery: orderMasterSVO.getOrderDeliveryList()) {
    				if (delivery.getOrderProductList() != null && delivery.getOrderProductList().size() > 0) {
						for(OrderProductSVO product: delivery.getOrderProductList()){
		    				if (oasisPrd.getCode().equals(product.getDpPrdId())) {
		    					oasisPrdYn = CodeConstants.YN_Y;
		    					break;
		    				}
	    	            }
    				}
    	        }
    		}
    	}
		orderMasterSVO.setOasisPrdYn(oasisPrdYn);

        try {
        	// KSHOPSR-2205 선물하기 - 선물하기 주문인경우 수령인에 선물도착안내 SMS 또는 알림톡 전송
            if (CommonConstants.ORDER_TYPE_PRESENT.equals(orderMasterSVO.getOrderType())) {
            	List<OrderDeliverySVO> orderDeliveryList = orderMasterSVO.getOrderDeliveryList();

        		// 선물수락자 정보 - 선물하기는 복수배송지 지원안함
        		for (OrderDeliverySVO delivery : orderDeliveryList) {
        			orderMasterSVO.setPresentSendPhoneNo(delivery.getCngMblTelno());
        			orderMasterSVO.setPresentReceiverNm(delivery.getCngNm());
        		}
        		
        		// 주문자에게 선물도착 알림톡/SMS
            	SMSSendSVO<OrderMasterSVO> smsPresentSVO = new SMSSendSVO<>();
            	smsPresentSVO.setCustId(orderMasterSVO.getCstId());
            	smsPresentSVO.setData(orderMasterSVO);
            	smsPresentSVO.setSmsKnd("order_present_complete");
            	messageService.sendSms(smsPresentSVO);

            	if ("01".equals(orderMasterSVO.getPresentSendType())) { // 선물하기 전송 타입이 문자인경우
            		// 선물조회 URL
                	String presentShortUrl = presentOrderService.getPresentShortUrl(orderMasterSVO.getOrdId());
                	orderMasterSVO.setPresentShortUrl(presentShortUrl);
                	
                	// 선물 수락자에서 선물도착 알림톡/SMS
                	SMSSendSVO<OrderMasterSVO> sendPresentSVO = new SMSSendSVO<>();
            		sendPresentSVO.setCustId(orderMasterSVO.getCstId());
            		sendPresentSVO.setData(orderMasterSVO);
            		sendPresentSVO.setPresentSendYN("Y");
            		sendPresentSVO.setSmsKnd("order_present_send");
                	messageService.sendSms(sendPresentSVO);
            	}
            } else {
            	  //SMS 또는 알림톡
                SMSSendSVO<OrderMasterSVO> smsSVO = new SMSSendSVO<>();
                smsSVO.setCustId(orderMasterSVO.getCstId());
                smsSVO.setData(orderMasterSVO);
                smsSVO.setSmsKnd("order_complete");
                messageService.sendSms(smsSVO);

                // 제휴 마케팅 문자/알림톡 발송 대상 여부 확인 후 제휴 마케팅 문자/알림톡 발송 처리 추가 2022-03-21 by Andrew Kim
                /**List<Map<String, Object>> chkList = new ArrayList<Map<String, Object>>();

                try {
                    // 제휴 마케팅 정보 확인
                    chkList = promotionService.chkAllianceMktYn();

                    // 제휴 마케팅 정보가 있을 경우 마케팅 문자 발송 처리 추가
                    if(null != chkList && 0 < chkList.size()) {
                        for(int i=0; i < chkList.size(); i++) {
                            Map<String, Object> paramMap = new HashMap<String, Object>();
                            paramMap.put("cstId", String.valueOf(orderMasterSVO.getCstId()));
                            paramMap.put("allMktgId", String.valueOf(chkList.get(i).get("ALL_MKTG_ID")));
                            paramMap.put("dplcDstPhbtMmsCunt", Integer.parseInt(String.valueOf(chkList.get(i).get("DPLC_DST_PHBT_MMS_CUNT"))));

                            List<Map<String, Object>> allMktCstList = new ArrayList<Map<String, Object>>();

                            // 제휴 마케팅 문자/알림톡 발송 대상자 조회
                            allMktCstList = orderPayMapper.selectAllianceMktCstInfo(paramMap);

                            // 제휴 마케팅 문자/알림톡 발송 대상자인 경우 문자/알림톡 발송 추가
                            if(null != allMktCstList && 0 < allMktCstList.size()) {
                                for(int j=0; j < allMktCstList.size(); j++) {
                                    SMSSendSVO<OrderMasterSVO> allSmsSVO = new SMSSendSVO<>();
                                    allSmsSVO.setCustId(orderMasterSVO.getCstId());
                                    allSmsSVO.setData(orderMasterSVO);
                                    allSmsSVO.setMsgTmplSeq(String.valueOf(chkList.get(i).get("MSG_TMPL_SEQ")));
                                    //allSmsSVO.setAllMktLinkUrl(String.valueOf(chkList.get(i).get("LNK_URL_ADDR")));
                                    allSmsSVO.setCallBack(String.valueOf(chkList.get(i).get("CLBK_TELNO")));
                                    allSmsSVO.setSmsKnd("all_mkt");
                                    messageService.sendSms(allSmsSVO);
                                    
                                    // 이력 테이블에 입력 처리 추가 2022-04-04 by Andrew Kim
                                    Map<String, Object> insertMap = new HashMap<String, Object>();
                                    insertMap.put("cstId", orderMasterSVO.getCstId());
                                    insertMap.put("rcvMblTelNo", allMktCstList.get(j).get("CNG_MBL_TELNO"));
                                    insertMap.put("allMktgId", String.valueOf(chkList.get(i).get("ALL_MKTG_ID")));
                                    insertMap.put("instprId", orderMasterSVO.getInstprId());
                                    
                                    orderPayMapper.insertAllMktgSmsHistory(insertMap);
                                }
                            }
                        }
                    }
                } catch(Exception e) {
                    LOG.error("=====Error : " + e.toString());
                }**/
            }
            
            // 제휴 마케팅 문자/알림톡 발송 대상 여부 확인 후 제휴 마케팅 문자/알림톡 발송 처리 추가 2022-03-21 by Andrew Kim
            List<Map<String, Object>> chkList = new ArrayList<Map<String, Object>>();

            try {
                // 제휴 마케팅 정보 확인
                chkList = promotionService.chkAllianceMktYn();

                // 제휴 마케팅 정보가 있을 경우 마케팅 문자 발송 처리 추가
                if(null != chkList && 0 < chkList.size()) {
                    for(int i=0; i < chkList.size(); i++) {
                        // 스케줄 타입을 확인하여 0인 경우만 즉시 발송에 해당, 1인 경우는 예약 발송 2022-04-06 by Andrew Kim
                        if(null != chkList.get(i).get("SCHEDULE_TYPE") && !"".equals(chkList.get(i).get("SCHEDULE_TYPE"))) {
                            //if("0".equals(chkList.get(i).get("SCHEDULE_TYPE"))) {
                                Map<String, Object> paramMap = new HashMap<String, Object>();
                                paramMap.put("cstId", String.valueOf(orderMasterSVO.getCstId()));
                                paramMap.put("allMktgId", String.valueOf(chkList.get(i).get("ALL_MKTG_ID")));
                                paramMap.put("dplcDstPhbtMmsCunt", Integer.parseInt(String.valueOf(chkList.get(i).get("DPLC_DST_PHBT_MMS_CUNT"))));

                                List<Map<String, Object>> allMktCstList = new ArrayList<Map<String, Object>>();

                                // 제휴 마케팅 문자/알림톡 발송 대상자 조회
                                allMktCstList = orderPayMapper.selectAllianceMktCstInfo(paramMap);

                                // 제휴 마케팅 문자/알림톡 발송 대상자인 경우 문자/알림톡 발송 추가
                                if(null != allMktCstList && 0 < allMktCstList.size()) {
                                    for(int j=0; j < allMktCstList.size(); j++) {
                                        SMSSendSVO<OrderMasterSVO> allSmsSVO = new SMSSendSVO<>();
                                        allSmsSVO.setCustId(orderMasterSVO.getCstId());
                                        allSmsSVO.setData(orderMasterSVO);
                                        allSmsSVO.setMsgTmplSeq(String.valueOf(chkList.get(i).get("MSG_TMPL_SEQ")));
                                        //allSmsSVO.setAllMktLinkUrl(String.valueOf(chkList.get(i).get("LNK_URL_ADDR")));
                                        allSmsSVO.setCallBack(String.valueOf(chkList.get(i).get("CLBK_TELNO")));
                                        allSmsSVO.setSmsKnd("all_mkt");
                                        allSmsSVO.setScheduleType(String.valueOf(chkList.get(i).get("SCHEDULE_TYPE")));    // 마케팅 문자 발송을 위한 스케줄 유형 추가 2023-02-10 by Andrew Kim
                                        allSmsSVO.setSendDate(String.valueOf(chkList.get(i).get("SEND_DATE")));    // 마케팅 문자 발송을 위한 스케줄 유형 추가 2023-02-10 by Andrew Kim
                                        messageService.sendSms(allSmsSVO);

                                        // 이력 테이블에 입력 처리 추가 2022-04-04 by Andrew Kim
                                        Map<String, Object> insertMap = new HashMap<String, Object>();
                                        insertMap.put("cstId", orderMasterSVO.getCstId());
                                        insertMap.put("rcvMblTelNo", allMktCstList.get(j).get("CNG_MBL_TELNO"));
                                        insertMap.put("allMktgId", String.valueOf(chkList.get(i).get("ALL_MKTG_ID")));
                                        insertMap.put("instprId", orderMasterSVO.getInstprId());

                                        insertMap.put("instDtm", String.valueOf(chkList.get(i).get("SEND_DATE")));    // 입력 일자를 SEND_DATE로 들어가도록 수정

                                        orderPayMapper.insertAllMktgSmsHistory(insertMap);
                                    }
                                }
                            //} else {
                                // 스케줄 타입이 1인 경우는 예약 발송이므로 예약 발송 시간을 세팅하여 발송 처리 필요 2022-04-06 by Andrew Kim
                            //}
                        }
                    }
                }
            } catch(Exception e) {
                LOG.error("=====Error : " + e.toString());
            }

        } catch (Exception e) {
        	LOG.error("SEND SMS ERROR custId : {}, cstIfyVal : {} :", payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
        }

        //메일전송.
        super.sendEmail(payTransVO, orderMasterSVO);

        return orderMasterSVO;
    }
    
    /**
     * 1-1 복수 쿠폰 적용으로 인해 단건 처리된 데이터를 처리한다 
     * 쿠폰이 적용되지 않은 상품은 sum 하여 처리 한다. 
     * ex- 총 3개 주문중 1개의 쿠폰이 적용되면 1개의 row sum한 1개의 row 총2개
     * 대상 상품 건을 저장 형식으로 변경 시킨 후 이 후 로직 수행
     * changeRowData - changeStockRowData는 쌍으로 같이 수정되어야 함. 데이터 row 갯수가 맞아야함
     */
    public List<OrderProductSVO> changeRowData(List<OrderProductSVO> productList) throws RestException {
        
        List<String> containsPrdList = new ArrayList<String>();  //중복제거를 위한 string list. vo list는 contains가 안됨
        List<String> containsStkGfDtlSeqList = new ArrayList<String>();
        List<OrderProductSVO> samePrdList = new ArrayList<>();
        
        for(OrderProductSVO prd : productList){
            try {
                OrderProductSVO sameProduct = new OrderProductSVO();
                String couponYn = "N";
                
                BeanUtils.copyProperties(sameProduct, prd);
                
                for (OrderDiscountSVO dsc : prd.getOrderDiscountList()) {
                    //ofrClsClsfCd : 50 쿠폰 -> 쿠폰 적용된 상품은 단일 저장
                    if(CodeConstants.OFR_CLS_CLSF_CD_50.equals(dsc.getOfrClsClsfCd())) {
                        couponYn = "Y";
                        break;
                    }
                }

                // 할인정보(쿠폰적용)가 없으면 합침. 할인정보가 존재하면 단일개씩 저장 
                if (CodeConstants.YN_N.equals(couponYn)) {
                    int ordQty  =   0;
                        
                    if (!CodeConstants.YN_Y.equals(prd.getGfYn())) {
                    
                        for(OrderProductSVO samePrd : productList){
                            String sameCouponYn = "N";
                            
                            for (OrderDiscountSVO sameDsc : samePrd.getOrderDiscountList()) {
                                //ofrClsClsfCd : 50 쿠폰 -> 비교대상이 되는 상품이 쿠폰적용 상품일 경우에는 이미 단일 등록 시켰기때문에 제외 함
                                if(CodeConstants.OFR_CLS_CLSF_CD_50.equals(sameDsc.getOfrClsClsfCd())) {
                                    sameCouponYn = "Y";
                                    break;
                                }
                            }
                            
                            //비교할 상품이 같은 상품이고 쿠폰정보가 없는 상품만 sum
                            if (prd.getUntPrdId().equals(samePrd.getUntPrdId()) && CodeConstants.YN_N.equals(sameCouponYn)) {
                                ordQty  +=  prd.getOrdQty();
                            }
                        }
                        sameProduct.setOrdQty(ordQty);
                        
                        //중복된 상품은 합쳤기 때문에 담지 않음
                        if (!containsPrdList.contains(prd.getUntPrdId())) {
                            containsPrdList.add(prd.getUntPrdId());
                            samePrdList.add(sameProduct);
                            
                            //사은품이 포함된 상품만 사은품 관련 로직 수행
                            if (CodeConstants.YN_Y.equals(prd.getGfInclYn())) {
                            
                                //상품 담을때 그에 맞는 사은품 담고 수량은 상품 수량 넣으면 됨. 상품 수량과 사은품 수량은 비례 함.
                                List<String> containsStkGfList = new ArrayList<String>();   //사은품은 상품 마다 생성되기 때문에 상품이 담길때마다 사은품 contains 초기화
                                
                                for(OrderProductSVO gfStk : productList){
                                    OrderProductSVO ordGfStk = new OrderProductSVO();
                                    
                                    BeanUtils.copyProperties(ordGfStk, gfStk);
                                    if (CodeConstants.YN_Y.equals(gfStk.getGfYn()) && prd.getTmpOrdDtlSeq() == gfStk.getUpperTmpOrdDtlSeq()) {  //사은품이면서 본품에 해당하는 사은품일 경우에만
                                        ordGfStk.setOrdQty(ordQty);
                                        if (!containsStkGfList.contains(gfStk.getUntPrdId()) && !containsStkGfDtlSeqList.contains(Integer.toString(gfStk.getTmpOrdDtlSeq()))) {
                                            containsStkGfDtlSeqList.add(Integer.toString(gfStk.getTmpOrdDtlSeq())); //옵션이 여러개일 경우 같은 tmpOrdDtlSeq의 사은품이 생기게 됨. setOrderStock 실행시 데이터가 잘못 생성됨
                                            containsStkGfList.add(gfStk.getUntPrdId());
                                            samePrdList.add(ordGfStk);
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    samePrdList.add(sameProduct);
                    
                    //사은품이 포함된 상품만 사은품 관련 로직 수행
                    if (CodeConstants.YN_Y.equals(prd.getGfInclYn())) {
                    
                        List<String> containsStkGfList = new ArrayList<String>();
                        
                        for(OrderProductSVO gfStk : productList){
                            OrderProductSVO ordGfStk = new OrderProductSVO();
                            
                            BeanUtils.copyProperties(ordGfStk, gfStk);
                            if (CodeConstants.YN_Y.equals(gfStk.getGfYn()) && prd.getTmpOrdDtlSeq() == gfStk.getUpperTmpOrdDtlSeq()) {  //사은품이면서 본품에 해당하는 사은품일 경우에만
                                if (!containsStkGfList.contains(gfStk.getUntPrdId()) && !containsStkGfDtlSeqList.contains(Integer.toString(gfStk.getTmpOrdDtlSeq()))) {
                                    containsStkGfDtlSeqList.add(Integer.toString(gfStk.getTmpOrdDtlSeq())); //옵션이 여러개일 경우 같은 tmpOrdDtlSeq의 사은품이 생기게 됨. setOrderStock 실행시 데이터가 잘못 생성됨
                                    containsStkGfList.add(gfStk.getUntPrdId());
                                    samePrdList.add(ordGfStk);
                                }
                            }
                        }
                    }
                }
            
            } catch (ReflectiveOperationException e) {
                orderLog.info("orderReceipt ordId : {}, ordSeq : {},동일상품 동일옵션 주문 합치기 오류 : ", prd.getOrdId(), prd.getOrdSeq(), e);
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "주문이 정상적으로 처리되지 않았습니다.");
            }
        }
        return samePrdList;
    }
    
    /**
     * 1-2 복수 쿠폰 적용으로 인해 단건 처리된 데이터를 처리한다 
     * 임시 재고 리스트를 주문 데이터와 같은 형태의 데이터로 변경한다 - 맞지 않으면 재고 셋팅(setOrderStock) 할때 수량이 틀려진다.
     * 대상 상품 건을 저장 형식으로 변경 시킨 후 이 후 로직 수행
     */
    private List<OrderStockSVO> changeStockRowData(List<OrderStockSVO> stockList) throws RestException {
        
        List<String> containsStkList = new ArrayList<String>();  //중복제거를 위한 string list. vo list는 contains가 안됨
        List<String> containsStkGfDtlSeqList = new ArrayList<String>();
        List<OrderStockSVO> sameStkList = new ArrayList<>();

        //1-2 복수쿠폰적용 이후 주문데이터를 합친 데이터와 임시테이블 재고테이블 데이터 갯수가 맞지 않아 아래 재고넣기 수행시 ordQty 셋팅이 잘못 됨. 주문데이터와 같이 맞춰준다
        //위에 데이터 나눈것과 row 갯수가 맞아야 한다. 다르다면 수정해야 함. 위 아래 꼭 같이 수정해야함. (1-1)        
        for(OrderStockSVO stk : stockList){
            
            try {
                OrderStockSVO ordStk = new OrderStockSVO();
                
                BeanUtils.copyProperties(ordStk, stk);
                
                if (stk.getOfrClsClsfCd() == null || StringUtils.isEmpty(stk.getOfrClsClsfCd())) {
                    int stkOrdQty  =   0;
                    if (!CodeConstants.YN_Y.equals(stk.getGfYn())) {
                        for(OrderStockSVO sameStk : stockList){
                            if (stk.getUntPrdId().equals(sameStk.getUntPrdId()) && (sameStk.getOfrClsClsfCd() == null || StringUtils.isEmpty(sameStk.getOfrClsClsfCd()))) {
                                stkOrdQty  +=  stk.getOrdQty();
                            }
                        }
                        
                        ordStk.setOrdQty(stkOrdQty);
                        
                        //중복된 상품은 합쳤기 때문에 담지 않음
                        if (!containsStkList.contains(stk.getUntPrdId())) {
                            containsStkList.add(stk.getUntPrdId());
                            sameStkList.add(ordStk);
                            
                            //사은품이 포함된 상품만 사은품 관련 로직 수행
                            if (CodeConstants.YN_Y.equals(stk.getGfInclYn())) {
                            
                                //상품 담을때 그에 맞는 사은품 담고 수량은 상품 수량 넣으면 됨. 상품 수량과 사은품 수량은 비례 함.
                                List<String> containsStkGfList = new ArrayList<String>();   //사은품은 상품 마다 생성되기 때문에 상품이 담길때마다 사은품 contains 초기화
                                
                                for(OrderStockSVO gfStk : stockList){
                                    OrderStockSVO ordGfStk = new OrderStockSVO();
                                    
                                    BeanUtils.copyProperties(ordGfStk, gfStk);
                                    if (CodeConstants.YN_Y.equals(gfStk.getGfYn()) && stk.getTmpOrdDtlSeq() == gfStk.getUpperTmpOrdDtlSeq()) {  //사은품이면서 본품에 해당하는 사은품일 경우에만
                                        ordGfStk.setOrdQty(stkOrdQty);
                                        if (!containsStkGfList.contains(gfStk.getUntPrdId()) && !containsStkGfDtlSeqList.contains(Integer.toString(gfStk.getTmpOrdDtlSeq()))) {
                                            containsStkGfDtlSeqList.add(Integer.toString(gfStk.getTmpOrdDtlSeq())); //옵션이 여러개일 경우 사은품도 여러개, 같은 tmpOrdDtlSeq의 사은품이 생기게 됨. setOrderStock 실행시 데이터가 잘못 생성됨
                                            containsStkGfList.add(gfStk.getUntPrdId());
                                            sameStkList.add(ordGfStk);
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    //쿠폰있으면 단일 저장
                    sameStkList.add(ordStk);
                    
                    //사은품이 포함된 상품만 사은품 관련 로직 수행
                    if (CodeConstants.YN_Y.equals(stk.getGfInclYn())) {
                        List<String> containsStkGfList = new ArrayList<String>();
                        
                        for(OrderStockSVO gfStk : stockList){
                            OrderStockSVO ordGfStk = new OrderStockSVO();
                            
                            BeanUtils.copyProperties(ordGfStk, gfStk);
                            if (CodeConstants.YN_Y.equals(gfStk.getGfYn()) && stk.getTmpOrdDtlSeq() == gfStk.getUpperTmpOrdDtlSeq()) {  //사은품이면서 본품에 해당하는 사은품일 경우에만
                                if (!containsStkGfList.contains(gfStk.getUntPrdId()) && !containsStkGfDtlSeqList.contains(Integer.toString(gfStk.getTmpOrdDtlSeq()))) {
                                    containsStkGfDtlSeqList.add(Integer.toString(gfStk.getTmpOrdDtlSeq())); //옵션이 여러개일 경우 사은품도 여러개, 같은 tmpOrdDtlSeq의 사은품이 생기게 됨. setOrderStock 실행시 데이터가 잘못 생성됨
                                    containsStkGfList.add(gfStk.getUntPrdId());
                                    sameStkList.add(ordGfStk);
                                }
                            }
                        }
                    }
                }
                
            
            } catch (ReflectiveOperationException e) {
                orderLog.info("orderReceipt tmpOrdSeq : {}, tmpOrdDtlSeq : {},재고 동일상품 동일옵션 주문 합치기 오류 : ", stk.getTmpOrdSeq(), stk.getTmpOrdDtlSeq(), e);
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "주문이 정상적으로 처리되지 않았습니다.");
            }
            
        }
        return sameStkList;
    }
}
