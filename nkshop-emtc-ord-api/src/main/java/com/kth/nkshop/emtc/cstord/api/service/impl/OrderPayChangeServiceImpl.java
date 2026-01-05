package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.kth.nkshop.emtc.domain.ord.orderPay.*;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.exception.OrderErrorCodeException;
import com.kth.nkshop.emc.common.exception.OrderPgRestException;
import com.kth.nkshop.emc.common.exception.OrderRestException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonConstants;
import com.kth.nkshop.emc.common.util.PgConstants;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageOrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.MessageService;
import com.kth.nkshop.emtc.cstord.api.service.MypageOrderService;
import com.kth.nkshop.emtc.cstord.api.service.MypagePayService;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimPayChangeMasterSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.approve.KiccCommonAprvTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;

@Service
public class OrderPayChangeServiceImpl extends OrderPayServiceAbstract {

    /* Logger */
	private static final Logger orderLog = LoggerFactory.getLogger("order.OrderPayChangeServiceImpl");
	private static final Logger LOG = LoggerFactory.getLogger(OrderPayChangeServiceImpl.class);

    @Autowired
    private MypageOrderService mypageOrderService;

    @Autowired
    private MypagePayService mypagePayService;
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
	private MypageOrderMapper mypageOrderMapper;
    
    @Value("${toss.vbank.mid}")
    private String tossVbankMid;
    
    @Value("${kicc.vbank.mid}")
    private String kiccVBankMid;
    
    @Override
    public void insertTempOrderEct(TempOrderSaveSVO tempOrderSaveSVO) throws RestException {
        //결제 수단 변경에서는 결제 데이터 조회 및 결제 변경 가능상태인지 조회
    	MypageOrderDetailSVO modsvo = new MypageOrderDetailSVO();
    	modsvo.setCstId(tempOrderSaveSVO.getCstId());
    	modsvo.setOrdId(tempOrderSaveSVO.getOrdId());
    	modsvo.setOrderPayCtlType("payChange");
    	List<MypageOrderPayRVO> payList = mypageOrderMapper.selectOrderPay(modsvo);
    	
    	
    	if (payList == null || payList.size() < 1) {
    		throw new RestException(HttpStatus.BAD_REQUEST,"결제 수단이 존재 하지 않습니다.");
    	}
    	
    	// 최대 변경 2번까지 가능 
    	int chgCnt = mypageOrderMapper.selectChangeOrderPayVBankCnt(modsvo.getOrdId());
    	
    	if (chgCnt >= 2) {
    		throw new RestException(HttpStatus.BAD_REQUEST,"최대 2번까지 변경 가능합니다.");
    	}
    	
    	for(MypageOrderPayRVO payInfo : payList) {
        	if (!PgConstants.PAY_MNS_CTL_ID_POINTMONEY.equals(payInfo.getPayMnsCtlId()) && !PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT.equals(payInfo.getPayMnsCtlId())) {
        		if(CodeConstants.YN_Y.equals(payInfo.getCnlYn())){
                    throw new RestException(HttpStatus.BAD_REQUEST,"취소된 결제 입니다.");
                }

                if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payInfo.getPayMnsCtlId())){// 결제가 무통장일 경우
                   if(!CodeConstants.PAY_STS_CD_10.equals(payInfo.getPayStsCd())){
                       throw new RestException(HttpStatus.BAD_REQUEST,"변경할수 없는 결제 상태 입니다.");
                   }
                }
                
                // TVPAY결제건은 변경불가 
                if (PgConstants.PAY_PG_TVHUB.equals(payInfo.getPgCoId())) {
                	throw new RestException(HttpStatus.BAD_REQUEST,"변경할수 없는 주문입니다.");
                }
                
                tempOrderSaveSVO.setRlTotalOrdAmt(payInfo.getRfnPssAmt());
            }
        }
    	
    	// 고객정보 조회 
    	MypageOrderRVO cstInfo = mypageOrderMapper.selectOrderDetail(modsvo);
    	
    	if (cstInfo == null) {
    		throw new RestException(HttpStatus.BAD_REQUEST,"주문정보가 없습니다.");
    	}
    	
    	tempOrderSaveSVO.setNonCstNm(cstInfo.getCstNm());
    	tempOrderSaveSVO.setNonCstEmail(cstInfo.getCstEmail());
    	tempOrderSaveSVO.setNonCstPhoneNo(cstInfo.getCstPhoneNo());
    	tempOrderSaveSVO.setOrdMdaTpCd(cstInfo.getOrdMdaTpCd());
    }

    @Override
    public OrderMasterSVO getOrderData(PayTransVO payTransVO) throws RestException {
    	LOG.info(">>>>>>>>>>>>결제승인 데이터 getOrderData:{}", payTransVO.toString());
    	// MID 셋팅 (스마트로는 인증완료시 MID들어옴) 
    	if (PgConstants.PAY_PG_KICC.equals(payTransVO.getPgCoId())) {
    		if (PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payTransVO.getPayMnsCtlId())) {
    			payTransVO.setMid(kiccVBankMid);
    			((KiccCommonAprvTransSVO) payTransVO).setMallId(kiccVBankMid);
    			
    		}
    	} else if (PgConstants.PAY_PG_TOSS.equals(payTransVO.getPgCoId())) {
    		if (PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payTransVO.getPayMnsCtlId())) {
    			payTransVO.setMid(tossVbankMid);
    		}
    	} 
    	payTransVO.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_CH);
    	
    	if (StringUtil.isEmpty(payTransVO.getMid())) {
    		throw new RestException(HttpStatus.NOT_FOUND.toString(), "결제 수단이 없습니다.");
    	}
    	
    	MypageOrderDetailSVO svo = new MypageOrderDetailSVO();
        svo.setCstId(payTransVO.getCstId());
        svo.setOrdId(payTransVO.getOrdId());
        svo.setOrderPayCtlType("payChange");

        MypageOrderRVO mypageOrderRVO = mypageOrderService.getOrderDetail(svo);

        if(mypageOrderRVO.getPayList() == null) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "이전 결제 수단이 존재 하지 않습니다.");
        }
        
        // 최대 변경 2번까지 가능 
    	int chgCnt = mypageOrderMapper.selectChangeOrderPayVBankCnt(payTransVO.getOrdId());
    	
    	if (chgCnt > 2) {
    		throw new RestException(HttpStatus.BAD_REQUEST,"최대 2번까지 변경 가능합니다.");
    	}
    	
    	BigDecimal rlOrdAmt = BigDecimal.ZERO;
        for (MypageOrderPayRVO payInfo : mypageOrderRVO.getPayList()) {
        	if (!PgConstants.PAY_MNS_CTL_ID_POINTMONEY.equals(payInfo.getPayMnsCtlId()) && !PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT.equals(payInfo.getPayMnsCtlId())) {
        		if(CodeConstants.YN_Y.equals(payInfo.getCnlYn())){
                    throw new RestException(HttpStatus.BAD_REQUEST,"취소된 결제 입니다.");
                }

                if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payInfo.getPayMnsCtlId())){// 결제가 무통장일 경우
                   if(!CodeConstants.PAY_STS_CD_10.equals(payInfo.getPayStsCd())){
                       throw new RestException(HttpStatus.BAD_REQUEST,"변경할수 없는 결제 상태 입니다.");
                   }
                }
                
                // TVPAY결제건은 변경불가 
                if (PgConstants.PAY_PG_TVHUB.equals(payInfo.getPgCoId())) {
                	throw new RestException(HttpStatus.BAD_REQUEST,"변경할수 없는 주문입니다.");
                }
                
                // 결제변경전 payID 
        		payTransVO.setOrgPayId(payInfo.getPayId());
        		rlOrdAmt = rlOrdAmt.add(payInfo.getRfnPssAmt());
        	}
        }
        
        // 결제 금액 위변조 확인 (PG에서 들어온 금액과 DB에서 조회한 금액 일치하는지 확인(KICC는 응답으로 금액이 안들어와서 확인불가)
        LOG.info("[결제금액 위변조 체크] 결제변경 주문번호:{}, pg사:{}, pg응답금액:{}, DB에서 계산한 금액:{}", payTransVO.getOrdId(), payTransVO.getPgCoId(), payTransVO.getPgTotalOrdAmt(), rlOrdAmt);
        if (payTransVO.getPgTotalOrdAmt() != null && payTransVO.getPgTotalOrdAmt().compareTo(BigDecimal.ZERO) > 0) {
        	if (payTransVO.getPgTotalOrdAmt().compareTo(rlOrdAmt) != 0) {
        		throw new RestException(HttpStatus.BAD_REQUEST,"결제금액이 일치하지 않습니다.");
        	}
        }
        
        MypageClaimPayChangeMasterSVO orderMasterSVO = new MypageClaimPayChangeMasterSVO();
        orderMasterSVO.setOrdId(payTransVO.getOrdId());
        orderMasterSVO.setCstId(payTransVO.getCstId());
        orderMasterSVO.setOrdMdaTpCd(payTransVO.getOrdMdaTpCd());
        orderMasterSVO.setIpAddr(payTransVO.getIpAddr());
        orderMasterSVO.setNonCstNm(mypageOrderRVO.getCstNm());
        orderMasterSVO.setInstprId(payTransVO.getInstprId());
        orderMasterSVO.setMdfprId(payTransVO.getMdfprId());
        orderMasterSVO.setMypageOrderRVO(mypageOrderRVO);
        
        // 결제 로그 테이블 저장 및 알림톡 전송시 필요한 데이터(상품정보)
        List<OrderDeliverySVO> orderDeliveryList = new ArrayList<OrderDeliverySVO>();
        OrderDeliverySVO orderDeliverySVO = new OrderDeliverySVO();

        List<OrderProductSVO> orderProductList = new ArrayList<>();
        try{
            BeanUtils.copyProperties(orderDeliverySVO, mypageOrderRVO.getProductList().get(0));

            if(mypageOrderRVO.getProductList() != null && mypageOrderRVO.getProductList().size() > 0){
                OrderProductSVO productSVO = null;
                for(MypageOrderProductRVO mypageOrderProductRVO: mypageOrderRVO.getProductList()){
                    productSVO = new OrderProductSVO();
                    BeanUtils.copyProperties(productSVO, mypageOrderProductRVO);
                    orderProductList.add(productSVO);
                }
                orderDeliverySVO.setOrderProductList(orderProductList);
            }

        }catch (IllegalAccessException | InvocationTargetException e){
        	orderLog.info("결제 수단 변경 오류 : ",e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "결제 수단 변경 오류");
        }

        orderDeliveryList.add(orderDeliverySVO);
        orderMasterSVO.setOrderDeliveryList(orderDeliveryList);
        
        return orderMasterSVO;
    }

    @Override
    public void orderReceipt(OrderMasterSVO orderMasterSVO, PayTransVO payTransVO) throws RestException {
		//2020-01-21 할인 테이블에 청구 할인 삭제
		/*OrderDiscountSVO deleteBillingDiscount = new OrderDiscountSVO();
		deleteBillingDiscount.setOrgOrdId(orderMasterSVO.getOrdId());

		orderPayMapper.deleteBillingDiscount(deleteBillingDiscount);

		if(StringUtils.isNotEmpty(payTransVO.getBillingDsnEventId())) {// 청구 할인 이벤트 아이디가 있으면
			OrderDiscountSVO billingDiscount = new OrderDiscountSVO();
			billingDiscount.setOrgOrdId(orderMasterSVO.getOrdId());
			billingDiscount.setIntgEventId(payTransVO.getBillingDsnEventId());
			billingDiscount.setInstprId(orderMasterSVO.getInstprId());
			billingDiscount.setMdfprId(orderMasterSVO.getMdfprId());

			orderPayMapper.insertBillingDiscount(billingDiscount);
		}*/
    }

    @Override
    public OrderMasterSVO orderComplete(PayTransVO payTransVO, OrderMasterSVO orderMasterSVO) throws RestException {
        MypageClaimPayChangeMasterSVO svo = (MypageClaimPayChangeMasterSVO)orderMasterSVO;
        MypageOrderRVO mypageOrderRVO = svo.getMypageOrderRVO();
        PayTransVO rvo = null;
        
    	try{
    		rvo = super.pgResultTrans(payTransVO, orderMasterSVO);
    	}catch (OrderPgRestException e) { //NKSHOPEMC-491 결제데이터 누락된 주문생성 오류 수정 - 기존로직에서 최대한 영향 없이 진행하려고 신규Exception생성 
        	orderLog.info("payChangeComplete OrderPgRestException custId : {},  cstIfyVal : {}, e : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
        	throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "주문이 정상적으로 처리되지 않았습니다.");
        }catch (RestException e){
            if(rvo != null) {
                orderLog.info("payChangeComplete RestException custId : {},  cstIfyVal : {}, rvo : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), rvo.toString(), e);
                throw new OrderRestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getPayMessage());
            }else{
                orderLog.info("payChangeComplete RestException custId : {},  cstIfyVal : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
                throw new OrderRestException(HttpStatus.INTERNAL_SERVER_ERROR, "주문이 정상적으로 처리되지 않았습니다.");
            }
        }catch(Exception e){
        	if(rvo != null) {
                orderLog.info("payChangeComplete RestException custId : {},  cstIfyVal : {}, rvo : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), rvo.toString(), e);
                throw new OrderRestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getPayMessage());
            }else{
                orderLog.info("payChangeComplete RestException custId : {},  cstIfyVal : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
                throw new OrderRestException(HttpStatus.INTERNAL_SERVER_ERROR, "주문이 정상적으로 처리되지 않았습니다.");
            }
        }
    	
    	if(!rvo.isPayState()){//pg 연동은 잘 됐으나 오류 값이 리턴 됐을 경우 모두 rollback 한다.
    		orderLog.info("payChangeComplete PayState custId : {},  cstIfyVal : {}, rvo : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), rvo.toString());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getPayMessage());
        }
        
    	orderMasterSVO.setPayTransVO(rvo);
    	
        /*if (PgConstants.PAY_MNS_CTL_ID_CARD.equals(payTransVO.getPayMnsCtlId())) {
        	orderPayMapper.updateOrderProduct(orderMasterSVO.getOrdId());
        }*/
    	
    	//결제취소
        List<OrderPaySVO> payCancelList = new ArrayList<OrderPaySVO>();
        if (mypageOrderRVO.getPayList().size() > 0) {
        	// 재결제 trId값
        	payCancelList = setPayCancel(orderMasterSVO, mypageOrderRVO.getPayList());
        }
        
        //영수증 처리
        boolean isCashMethod = false;
    	for (MypageOrderPayRVO pay : mypageOrderRVO.getPayList()) {
			// 가상계좌 or 카드
    	   if (PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pay.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_CARD.equals(pay.getPayMnsCtlId()) ) {
    		   isCashMethod = true;
    			break;
    		}
    	}
    	
    	if (isCashMethod) {
	        try {
	        	mypageOrderService.setPayChangeCashReceipts(mypageOrderRVO.getPayList(), payTransVO, orderMasterSVO);
	        }catch(Exception e) {
	        	orderLog.debug("setPayChangeCashReceipts 영수증처리 실패 custId : {},  ordId : {}", svo.getCstId(), svo.getOrdId(), e);
		    }
    	}
        
        // 알림톡 전송 
        try {
        	if (payCancelList != null) {
        		SMSSendSVO<OrderMasterSVO> smsPresentSVO = new SMSSendSVO<>();
            	smsPresentSVO.setCustId(orderMasterSVO.getCstId());
            	smsPresentSVO.setData(orderMasterSVO);
            	smsPresentSVO.setSmsKnd("pay_change_bank");
            	messageService.sendSms(smsPresentSVO);
            }
        } catch (Exception e) {
        	LOG.error("결제 변경 알림톡 전송 오류:{}", e);
        }
        

        orderMasterSVO.setPayTransVO(rvo);

        return orderMasterSVO;
    }


    private List<OrderPaySVO> setPayCancel(OrderMasterSVO orderMasterSVO, List<MypageOrderPayRVO> prePayList) throws RestException{
    	List<OrderPaySVO> payCancelList = new ArrayList<>();
    	try {
	    	// 기존 주문건 취소 
	        for (MypageOrderPayRVO pay : prePayList) {
	        	if (PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pay.getPayMnsCtlId())) {
	        		orderLog.info(">>>>>결제취소 데이터:{}", pay.toString());
	            	
	            	pay.setOrgPayId(pay.getPayId());
	                pay.setBlanceAmt(pay.getClaimAmt());
	                pay.setCancelRefundYn(CodeConstants.YN_N); // 환불계좌정보 (2차때는 휴대폰결제로 인해 수정필요)
	                
	                // 결제변경 1차는 무통장->무통장 이어서 ORD_ORD_PAY_D UPDATE만 필요함 (2차 결제변경시 추가 필요)
	                OrderPaySVO insertOrderPaySVO = new OrderPaySVO();
	                insertOrderPaySVO.setPayCnlRsnCd("203");
	                insertOrderPaySVO.setOrgOrdId(pay.getOrdId());
	                insertOrderPaySVO.setCstId(pay.getCstId());
	                insertOrderPaySVO.setClaimAmt(pay.getClaimAmt().toString());
	                
	                OrderPaySVO updateOrderPaySVO = new OrderPaySVO();
	                updateOrderPaySVO.setPayId(pay.getOrgPayId());
	                updateOrderPaySVO.setRfnPssAmt("0");
	                updateOrderPaySVO.setPayCnlRsnCd("203");
	                updateOrderPaySVO.setMdfprId(pay.getMdfprId());
	                updateOrderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_22);//결제상태코드
	            
	                PayCancelTransRVO payCancelTransRVO = null;
	                
	                switch (pay.getPgCoId()) {
	                    case PgConstants.PAY_PG_SMILEPAY:
	                        payCancelTransRVO = mypagePayService.smilePayCancel(pay, insertOrderPaySVO, updateOrderPaySVO);
	                        break;
	                    case PgConstants.PAY_PG_KICC:
	                        payCancelTransRVO = mypagePayService.kiccPayCancel(pay, insertOrderPaySVO, updateOrderPaySVO);
	                        break;
	                    case PgConstants.PAY_PG_TOSS:
	                        payCancelTransRVO = mypagePayService.tossPayCancel(pay, insertOrderPaySVO, updateOrderPaySVO);
	                        break;
	                    default:
	                        orderLog.debug("setPayCancel  custId : {},  결제 PG가 없네요.",pay.getCstId());
	                        throw new RestException(HttpStatus.NOT_FOUND.toString(), "결제 PG가 없네요.");
                	}
                
	                if(!PgConstants.PAY_MNS_CTL_ID_POINTMONEY.equals(pay.getPayMnsCtlId())
	                		&& !PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT.equals(pay.getPayMnsCtlId())
	                        && !PgConstants.PAY_MNS_CTL_ID_ALLIANCE.equals(pay.getPayMnsCtlId())
	                        ) {
	                    pgLogService.insertPgLog(pay, insertOrderPaySVO, payCancelTransRVO);
	                }
	                
	                payCancelList.add(insertOrderPaySVO);
                }
	        }
    	} catch (Exception e) {
    		// 결제변경시 결제는 성공되었으나, 원결제 취소시 오류가 난경우 재결제건 취소 처리 
        	MypageOrderPayRVO newPay = new MypageOrderPayRVO();
        	newPay.setPgCoId(orderMasterSVO.getOrderPaySVO().getPgCoId());
        	newPay.setMid(orderMasterSVO.getOrderPaySVO().getMid());
        	newPay.setPayMnsCtlId(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId());
        	newPay.setTrstIdVal(orderMasterSVO.getOrderPaySVO().getTrstIdVal());
        	newPay.setBlanceAmt(new BigDecimal(orderMasterSVO.getOrderPaySVO().getClaimAmt()));
        	newPay.setClaimAmt(new BigDecimal(orderMasterSVO.getOrderPaySVO().getClaimAmt()));
        	newPay.setPayCnlRsnCd("999"); // 취소사유코드- 999:시스템취소
        	newPay.setCancelType("rePayError"); 
        	newPay.setRfnPssAmt(new BigDecimal(orderMasterSVO.getOrderPaySVO().getRfnPssAmt()));
        	newPay.setPayId(orderMasterSVO.getOrderPaySVO().getPayId());
        	newPay.setOrgOrdId(orderMasterSVO.getOrdId());
        	newPay.setCstId(orderMasterSVO.getCstId());
        	newPay.setPayMnsId(orderMasterSVO.getOrderPaySVO().getPayMnsId());
        	newPay.setPayMnsIdNm(orderMasterSVO.getOrderPaySVO().getPayMnsIdNm());
        	newPay.setPayMnsIdNo(orderMasterSVO.getOrderPaySVO().getPayMnsIdNo());
        	newPay.setInstprId(orderMasterSVO.getInstprId());
        	newPay.setMdfprId(orderMasterSVO.getMdfprId());
        	LOG.info(">>>>>>>newPay 결제 취소:{}", newPay.toString());
        	setOrdSuccessCancel(newPay);
        	
        	// 재결제건 rollback처리 
        	throw new RestException(HttpStatus.NOT_FOUND.toString(), "원결제 취소시 오류가 발생하였습니다.");
        } 
        
        return payCancelList;
    }
    
    private void setOrdSuccessCancel(MypageOrderPayRVO pay) throws RestException {
    	LOG.info(">>>재결제 성공했으나 원주문 취소 request:{}", pay.toString());
    	PayCancelTransRVO payCancelTransRVO = null;
        
    	OrderPaySVO insertOrderPaySVO = new OrderPaySVO();
    	insertOrderPaySVO.setPayCnlRsnCd(pay.getPayCnlRsnCd());
    	insertOrderPaySVO.setClaimAmt(pay.getClaimAmt().toString());
    	
    	OrderPaySVO updateOrderPaySVO = new OrderPaySVO();
    	switch (pay.getPgCoId()) {
            case PgConstants.PAY_PG_SMILEPAY:
                payCancelTransRVO = mypagePayService.smilePayCancel(pay, insertOrderPaySVO, updateOrderPaySVO);
                break;
            case PgConstants.PAY_PG_KICC:
                payCancelTransRVO = mypagePayService.kiccPayCancel(pay, insertOrderPaySVO, updateOrderPaySVO);
                break;
            case PgConstants.PAY_PG_TOSS:
                payCancelTransRVO = mypagePayService.tossPayCancel(pay, insertOrderPaySVO, updateOrderPaySVO);
                break;
            default:
                orderLog.debug("setPayCancel  custId : {},  결제 PG가 없네요.",pay.getCstId());
                throw new RestException(HttpStatus.NOT_FOUND.toString(), "결제 PG가 없네요.");
    	}
    	
    	if(!PgConstants.PAY_MNS_CTL_ID_POINTMONEY.equals(pay.getPayMnsCtlId())
        		&& !PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT.equals(pay.getPayMnsCtlId())
                && !PgConstants.PAY_MNS_CTL_ID_ALLIANCE.equals(pay.getPayMnsCtlId())
                ) {
            pgLogService.insertPgLog(pay, insertOrderPaySVO, payCancelTransRVO);
        }
    }
}
