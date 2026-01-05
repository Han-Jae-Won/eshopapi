package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.PgConstants;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.service.MessageService;
import com.kth.nkshop.emtc.cstord.api.service.StockService;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliveryPrdSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderPaySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderProductSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderStockSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockOrdSVO;

@Service
public class OrderPayConsultingServiceImpl extends OrderPayServiceAbstract  {
	
	@Autowired
    private MessageService messageService;
	
    @Autowired
    private StockService stockService;

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(OrderPayConsultingServiceImpl.class);
 
    @Override
    public void insertTempOrderEct(TempOrderSaveSVO tempOrderSaveSVO) throws RestException {

        if(tempOrderSaveSVO.getDeliveryList() != null && tempOrderSaveSVO.getDeliveryList().size() > 0){
            TempOrderDeliverySVO tempOrderDeliverySVO = tempOrderSaveSVO.getDeliveryList().get(0);
            tempOrderDeliverySVO.setNewDlvpYn("N");
            tempOrderDeliverySVO.setSafetyHdlvAddrYn("N");
            tempOrderDeliverySVO.setBscAddrYn("N");
            tempOrderDeliverySVO.setDlvpSavYn("N");
            tempOrderMapper.insertTmpOrderDelivery(tempOrderSaveSVO.getDeliveryList().get(0));

            if(tempOrderDeliverySVO.getProductList() != null && tempOrderDeliverySVO.getProductList().size() > 0){
                TempOrderDeliveryPrdSVO tempOrderDeliveryPrdSVO = tempOrderDeliverySVO.getProductList().get(0);
                tempOrderDeliveryPrdSVO.setOrdUntAmt(BigDecimal.ZERO);
                tempOrderDeliveryPrdSVO.setOrdQty(tempOrderDeliveryPrdSVO.getOrdQty());

                tempOrderDeliveryPrdSVO.setTmpOrdDlvpSeq(tempOrderDeliverySVO.getTmpOrdDlvpSeq());
                //상품 저장
                tempOrderMapper.insertTmpOrderDeliverProduct(tempOrderDeliveryPrdSVO);

            }
        }else{
        	LOG.info("insertTempOrderEct cstId : {} cstIfyVal : {}", tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getCstIfyVal());
            throw new RestException(HttpStatus.NOT_FOUND.toString(), "상담 신청 정보가 없습니다.");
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
    		}
        }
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

        //배송지 + 상품 + 할인 프로모션 + 배송비
        List<OrderDeliverySVO> orderDeliveryList = orderPayMapper.selectOrderDeliveryList(payTransVO.getTmpOrdSeq());

        for(OrderDeliverySVO delivery : orderDeliveryList) {
        	// KSHOPSR-1861 주문자명 변경
            orderMasterSVO.setChSndrNm(delivery.getSndrNm());
            
            if (delivery.getOrderProductList() != null && delivery.getOrderProductList().size() > 0) {
                for (OrderProductSVO product : delivery.getOrderProductList()) {
                    product.setOrdStsCd(CodeConstants.ORD_STS_10); //주문상태 10:접수 : 결제가 완료되면 CASE에 따라 update
                    product.setDlvMsgTpCd(delivery.getDlvMsgTpCd());
                    product.setDlvMsgCnn(delivery.getDlvMsgCnn());
                    product.setRmQty(product.getOrdQty());  //잔여수량은 주문수량으로

                    product.setOrgOrdId(product.getOrdId());  //원주문ID는 주문생성시 동일하게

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
        List<OrderStockSVO> orderStockList = orderPayMapper.selectOrderStockList(payTransVO.getTmpOrdSeq());

        if(orderDeliveryList != null
                && orderDeliveryList.size() > 0
                && orderDeliveryList.get(0) != null
                && orderDeliveryList.get(0).getOrderProductList() != null
                && orderDeliveryList.get(0).getOrderProductList().size() > 0
                && orderStockList != null
                && orderStockList.size() > 0
        ){
            orderDeliveryList.get(0).getOrderProductList().get(0).setOrderStock(orderStockList.get(0));
        }



        orderMasterSVO.setOrderDeliveryList(orderDeliveryList);
        return orderMasterSVO;
    }

    @Override
    public void orderReceipt(OrderMasterSVO orderMasterSVO, PayTransVO payTransVO) throws RestException {
        boolean nonCstYN = false;
        
        if(StringUtils.isEmpty(orderMasterSVO.getCstId())){//todo 상담상품도 만들어야 할지??
            nonCstYN = true;
            orderMasterSVO.setCstId(createCstId(orderMasterSVO, payTransVO));
        }

//        orderMasterSVO.setSndrNm();
        orderPayMapper.insertOrderMaster(orderMasterSVO);

        int ordSeq = 1;
        String upperOrdSeq = "";
        for(OrderDeliverySVO delivery: orderMasterSVO.getOrderDeliveryList()){
            
            // KSHOPSR-1745 집계테이블 미반영 KSHOPSR-1643 비회원 주문데이터 저장시 전화번호 이력테이블 동기화
            delivery.setCstId(orderMasterSVO.getCstId());
            
            Map<String, Object> insertMap = new HashMap<String, Object>();
            insertMap.put("cstId", delivery.getCstId());
            insertMap.put("telNo", delivery.getCngMblTelno());
            insertMap.put("instprId", orderMasterSVO.getInstprId());
            insertMap.put("mdfprId", orderMasterSVO.getMdfprId());
            
            if(nonCstYN) {
            LOG.info(">>>>>>>>>> Consulting insertMap", insertMap);
                try {
                    orderPayMapper.insertOrdCstTelnoH(insertMap);
                } catch(Exception e) {
                    LOG.error("Consulting receipt insertOrdCstTelnoH error : " + e.toString());
                }
                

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
                    LOG.error("Consulting receipt insertOrdCstOrdPrstS error : " + e.toString());
                }
            }
            
            for(OrderProductSVO product: delivery.getOrderProductList()){
                if(!"Y".equals(product.getGfYn())){
                    upperOrdSeq = StringUtils.leftPad(String.valueOf(ordSeq),3,'0');
                }else{
                    product.setGfPrdtOrdSeq(upperOrdSeq);
                }
                product.setCstDlvAddrId(StringUtils.defaultString(delivery.getCstDlvAddrId(), orderMasterSVO.getCstId()+"00001"));//고객배송주소ID
                product.setInstprId(orderMasterSVO.getInstprId());//등록자
                product.setMdfprId(orderMasterSVO.getMdfprId());//수정자
                product.setOrdSeq(StringUtils.leftPad(String.valueOf(ordSeq++),3,'0'));//주문일련번호
                product.setCstId(orderMasterSVO.getCstId());//고객ID

                product.setRcvrNm(delivery.getCngNm());
                product.setCnselTelno(delivery.getCngMblTelno());
                product.setAcpWayTpCd(orderMasterSVO.getAcpWayTpCd()); //접수방법구분코드
                product.setOrdQtyTpCd(product.getOrderStock().getOrdQtyTpCd()); //주문수량구분코드
                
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
                    product.setDlvArrDtm(super.setStkoDlvArrDate(product,true));  //배송예정일시
                }
                
                //상품 기본 저장
                if(!product.getMdaCd().contains("EC") && !product.getMdaCd().contains("MC")) {
                	product.setAllCoId("");    // 매체코드가 EC또는 MC를 포함하지 않은 경우 제휴사 코드 빈값 세팅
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
                orderPayMapper.insertOrderBaseProduct(product);
                
                //상품  저장
                // 상품의 사은품 여부값이 Y인 경우 주문상품 상세 테이블에 저장되지 않도록 처리 추가 2020-03-05 by Andrew Kim
                if(!"Y".equals(product.getGfYn())) {
                    orderPayMapper.insertOrderProduct(product);
                }
                
                //결제 기본 정보로 세팅.
                OrderPaySVO orderPaySVO = new OrderPaySVO();
                orderPaySVO.setCstId(orderMasterSVO.getCstId());//고객ID
                orderPaySVO.setOrgOrdId(orderMasterSVO.getOrdId());//원주문ID
                orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_GIFT);//결제수단관리ID 증정
                orderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_90);//결제상태코드

                orderPaySVO.setOwnNm(payTransVO.getNonCstNm());//주문자

                orderPaySVO.setIntfYn("N");//무이자여부
                orderPaySVO.setApvDtm("");//승인일시
                orderPaySVO.setClaimAmt("0");//청구금액
                orderPaySVO.setPayiAmt("0");//입금금액
                orderPaySVO.setPayiDtm("");//입금일시
                orderPaySVO.setRfnPssAmt("0");//환불가능금액
                orderPaySVO.setCnlYn("N");//취소여부
                orderPaySVO.setParCnlPssYn("N");//부분취소가능여부
                orderPaySVO.setClaimDsnRt("0");//청구할인율
                orderPaySVO.setOldDataYn("N");//기존데이터여부
                orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                orderPaySVO.setPayId(orderPayMapper.selectPayId());
                
                orderPayMapper.insertOrderPay(orderPaySVO);
                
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
                    LOG.error("orderReceipt insertOrdStockDetail custId : {},  cstIfyVal : {}, 재고수량 입력 오류 : ",orderMasterSVO.getCstId(), cstIfyVal, e);
                    throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
                }
            }
        }
        
        //재고 상태 변경
//        StockOrdSVO stockOrdSVO = new StockOrdSVO();
//        stockOrdSVO.setOrdId(payTransVO.getOrdId());
//        stockOrdSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_100);
//        stockMapper.deleteOrdStockDetail(stockOrdSVO);
    }

    @Override
    public OrderMasterSVO orderComplete(PayTransVO payTransVO, OrderMasterSVO orderMasterSVO) throws RestException {
        orderPayMapper.updateOrderProduct(payTransVO.getOrdId());
        
        //2020.06.18 NKSHOPEMC-454 재고선점방식 변경 
        //재고 상태 변경
        //StockOrdSVO stockOrdSVO = new StockOrdSVO();
        //stockOrdSVO.setMdfprId(payTransVO.getMdfprId());
        //stockOrdSVO.setOrdId(payTransVO.getOrdId());
        //stockOrdSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_120);
        //stockMapper.updateOrdStockDetail(stockOrdSVO);
        
        //결제완료시 쿠폰발급.
        if(StringUtils.isNotBlank(payTransVO.getCstId())) {
        	super.getDownload1415CouponList(payTransVO, orderMasterSVO);
        }
        
        try {
	        //SMS 또는 알림톡
	        SMSSendSVO<OrderMasterSVO> smsSVO = new SMSSendSVO<>();
	        smsSVO.setCustId(orderMasterSVO.getCstId());
	        smsSVO.setData(orderMasterSVO);
	        smsSVO.setSmsKnd("order_complete_consulting");
	        messageService.sendSms(smsSVO);
	    }catch(Exception e) {
	    	LOG.error("SEND SMS ERROR cstId : {}", orderMasterSVO.getCstId(), e);
	    }
        
        //메일전송.
        super.sendEmail(payTransVO, orderMasterSVO);

        return orderMasterSVO;
    }
}
