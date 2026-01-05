package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.service.ProductService;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.*;
import com.kth.nkshop.emtc.cstord.api.service.*;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerReceptionRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerReceptionSVO;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendRVO;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendSVO;
import com.kth.nkshop.emtc.domain.cst.message.SMSTemplateRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliveryDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderProductRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockParentRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeProductSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponCouponDetailRVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.RequestEcouponSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderProductSVO;
import com.kth.nkshop.emtc.domain.ord.present.*;
import com.kth.nkshop.emtc.domain.ord.stock.StockOrdSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockSVO;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class PresentOrderServiceImpl implements PresentOrderService {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(PresentOrderServiceImpl.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.PresentOrderServiceImpl");
    
    @Autowired
    protected Aes256Cipher aes256Cipher;
    
    @Autowired
    private MessageSource messageSource;
    
    @Autowired
    private MypageOrderService mypageOrderService;
    
    @Autowired
    private DeliveryFeeServiceImpl deliveryFeeService;

    @Autowired
    private StockService stockService;
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private ShortUrlService shortUrlService;
    
    @Autowired
    private EcouponService ecouponService;
    
    @Autowired
    private PresentOrderMapper presentOrderMapper;
    
    @Autowired
    private MypageOrderMapper mypageOrderMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private MypageMapper mypageMapper;
    
    @Autowired
    private AddressMapper addressMapper;
    
    @Autowired
    private StockMapper stockMapper;
    
    @Autowired
    private TempOrderMapper tempOrderMapper;

	@Autowired
	private MessageMapper messageMapper;

	@Autowired
	private CustomerMapper customerMapper;

	@Autowired
	private ProductService productService;

    @Value("${present.main.url}")
    private String presentMainUrl;

    @Override
    public PresentOrderInfoRVO getPresentOrderInfo(PresentOrderSVO svo)throws RestException{
    	// 선물 상태 조회 
    	PresentOrderInfoRVO presentInfo = presentOrderMapper.selectPresentOrdStatusInfo(svo.getOrdId());
    	
    	if (presentInfo == null) {
    		throw new RestException(HttpStatus.BAD_REQUEST, "선물하기 주문이 존재하지 않습니다.");
    	}
    	
    	// 선물 수락 전 / 수락완료 
    	if (CodeConstants.PRESENT_ORD_STS_CD_10.equals(presentInfo.getPresentStsCd())
    		|| CodeConstants.PRESENT_ORD_STS_CD_20.equals(presentInfo.getPresentStsCd())) {
    		
    		PresentOrderInfoRVO orderInfo = getPresentOrderDetail(svo.getOrdId());
    		
    		if (orderInfo.isEcouponPrdYN()) {
            	// E쿠폰 유효기간 조회 
    			 RequestEcouponSVO requestEcouponSVO = new RequestEcouponSVO();
                 requestEcouponSVO.setPhoneNo(orderInfo.getCngMblTelno());
                 requestEcouponSVO.setPayId(orderInfo.getPayId());
                 requestEcouponSVO.setOrdId(svo.getOrdId());
                 
                 try {
                	 EcouponCouponDetailRVO limitInfo =  ecouponService.getCouponInfo(requestEcouponSVO);
                     orderInfo.setEcouponLimitDate(limitInfo.getLimitDate());
                     orderInfo.setEcouponLimitDay(limitInfo.getLimitDay());
                 } catch(Exception e) {
                	 LOG.error("E쿠폰 유효기간 조회 오류 - 주문번호 : {}, 오류메시지:{}" , presentInfo.getOrdId(), e.getMessage());
                 }
                 
            } else {
    			// 일반상품 
        		orderInfo.setDlvMsgList(orderMapper.selectCommCode("DLV_MSG_TP_CD"));
            	
            	if (CodeConstants.PRESENT_ORD_STS_CD_10.equals(presentInfo.getPresentStsCd())) {
            		// 선물 수락 요일
            		// KSHOPSR-9508 [4월 시청자위원회] 선물하기 선물수락기한 기준 변경 / 선물하기 수락일 임박 문자·알림톡 생성 적용 (기존 5일에서 7일로 변경)
            		Date acceptDate = DateUtil.addDate(orderInfo.getOrderDate(),7);
            		orderInfo.setAcceptDate(DateUtil.format(acceptDate,"MM/dd"));
        			
            		String acceptDay = DateUtil.getDayOfTheWeek(acceptDate);
            		orderInfo.setAcceptDay(acceptDay);
            	}

            	if (CodeConstants.PRESENT_ORD_STS_CD_20.equals(presentInfo.getPresentStsCd())) {
            		// 배송예정일 조회 
            		//String deliveryDate = presentOrderMapper.selectDlvArrDtm(svo.getOrdId());
            		//orderInfo.setDeliveryDate(deliveryDate);
            		
            		//KSHOPSR-8466 선물하기, 주문시점이 아닌 수락시점으로 배송예정일 계산 
    				OrderProductSVO dlvOrdInfo = messageMapper.getDlvArrDtmByAlim(svo.getOrdId());
    				
    				Map<String, Object> paramMap = new HashMap<String, Object>();
    		    	paramMap.put("UNT_PRD_ID", dlvOrdInfo.getUntPrdId());
    		    	paramMap.put("ORD_QTY", dlvOrdInfo.getOrdQty());
    		    	paramMap.put("BRD_BGN_DT", DateUtil.format(orderInfo.getMdfDtm(), "yyyy-MM-dd"));
    		    	paramMap.put("IN_DLV_YN", "X");
    		    	
    		    	stockMapper.selectSpFulOrdDlvArrDay(paramMap);
    		    	
    		    	String rtnDay = paramMap.get("RETURN_DTM").toString();
    		    	if(StringUtil.isNotEmpty(rtnDay)) {
    		    		try {
    		    			orderInfo.setDeliveryDate(DateUtil.getStringToDate(rtnDay.replaceAll("-", ""), "MM/dd"));
    		    		} catch (Exception e) {
    		    			LOG.debug("배송 예정일 변환 실패");
    		    		}
    		    	}
            	}
    		}
    		
        	return orderInfo;
    	} 
    	
        return presentInfo;
    }
    
    @Override
    public boolean checkPossibleDelivery (ChangeDeliveryDetailSVO deliverySVO) throws RestException {
        List<DeliveryFeeProductSVO> deliveryFeeProductSVOS = new ArrayList<>();

        boolean ismnArImpss = false;
        boolean jejuArImpss = false;
        String dlvArTpCd = null;

        MypageOrderDetailSVO odSvo = new MypageOrderDetailSVO();
        odSvo.setOrdId(deliverySVO.getOrdId());
        List<MypageOrderProductRVO> prdRvos = mypageOrderMapper.selectOrderProduct(odSvo);
       
        List<DeliveryFeeRVO> deliveryFeeRVOS = new ArrayList<>();
        LOG.info(">>>>>>>>>>>>>>>>>>고객ID:{}", deliverySVO.getCstDlvAddrId());
        
        /* 배송지 변경 전 배송비 조회 */
        DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO(); //배송 주소 세팅
        deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(deliverySVO.getCstDlvAddrId()));
        for (MypageOrderProductRVO prd : prdRvos) {
        	LOG.info(">>>>>>>>>>>>>>>>>>prd:{}", prd.getCstDlvAddrId());
           
            if (deliverySVO.getCstDlvAddrId().equals(prd.getCstDlvAddrId())) {
                DeliveryFeeProductSVO deliveryFeeProductSVO = new DeliveryFeeProductSVO();
                deliveryFeeProductSVO.setPrdId(prd.getPrdId());
                deliveryFeeProductSVO.setUntSeq(prd.getUntSeq());
                deliveryFeeProductSVO.setOrdQty(prd.getRmQty());
                deliveryFeeProductSVO.setOrdAmt(prd.getTotalRmAmt());
                deliveryFeeProductSVOS.add(deliveryFeeProductSVO);
            } else {
            	throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"입력한 주소 ID값이 다릅니다.");
            }
            
            // 도서산간 불가 상품이 포함되었는지 확인
            if ("Y".equals(prd.getIsmnArDlvImpssYn())) {
            	ismnArImpss = true;
            }
            
            // 제주 불가 상품이 포함되었는지 확인
            if ("Y".equals(prd.getJejuArDlvImpssYn())) {
            	jejuArImpss = true;
            }
        }
        
        deliveryFeeSVO.setProductSVOList(deliveryFeeProductSVOS);
        BigDecimal bfTotalDlvf = BigDecimal.ZERO; //이전 전체 배송비
        deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO); //배송비 조회
        LOG.info(">>>>>>>>>>>배송지 조회 set : {}", deliveryFeeRVOS.toString());
        for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
            if (deliveryFeeRVO.getRowspan() > 1 && deliveryFeeRVO.getRowRn() == deliveryFeeRVO.getRowspan()){
                bfTotalDlvf = bfTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
            }
            if (deliveryFeeRVO.getRowspan() <= 1){
                bfTotalDlvf = bfTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
            }
        }
        LOG.info(">>>>>>>>>>>주소 변경전 배송비 : {}", bfTotalDlvf);

        /* 배송지 변경 후 배송비 조회 */
        deliveryFeeSVO = new DeliveryFeeSVO(); //배송 주소 세팅
        deliveryFeeSVO.setZipNo(deliverySVO.getRnmZipNo());
        deliveryFeeSVO.setProductSVOList(deliveryFeeProductSVOS);
        BigDecimal afTotalDlvf = BigDecimal.ZERO; //변경할 전체 배송비
        deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO); //배송비 조회
        for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
            if (deliveryFeeRVO.getRowspan() > 1 && deliveryFeeRVO.getRowRn() ==deliveryFeeRVO.getRowspan()){
                afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
            }
            if (deliveryFeeRVO.getRowspan() <= 1){
                afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
            }
            
            dlvArTpCd = deliveryFeeRVO.getDlvArTpCd();
        }
        LOG.info(">>>>>>>>>>>주소 변경후  배송비 : {}", afTotalDlvf);
        
        // 도서산간/제주도 배송불가 체크
        LOG.info(">>>>>>>>>>>도서산간배송불가여부: {}", ismnArImpss);
        LOG.info(">>>>>>>>>>>제주도 배송불가여부 : {}", jejuArImpss);
        LOG.info(">>>>>>>>>>>배송지역 : {}", dlvArTpCd);
        
        if (("20".equals(dlvArTpCd) && ismnArImpss) || "30".equals(dlvArTpCd) && jejuArImpss) {
        	throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"해당 지역은 배송이 불가합니다.");
       
        }
        
        if(bfTotalDlvf.compareTo(afTotalDlvf) != 0){ //이전 배송비와 변경할 배송비 비교
        	throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"추가 배송비가 발생하는 지역은 배송이 불가합니다.");
        }
        
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean accept(PresentOrderDeliverySVO deliverySVO) throws RestException {
        boolean result = false;
        
        // 시스템ID set
 		if ("005".equals(deliverySVO.getMdaTpCd())) {
 			CommonUtil.setMcSystemId(deliverySVO);
 		} else {
 			CommonUtil.setEcSystemId(deliverySVO);
 		}
 		
 		// 배송가능한 배송지인지 확인 
 		checkPossibleDelivery(deliverySVO);
        
        // 선물하기 상태값 update
        PresentOrderMappingSVO presentOrd = new PresentOrderMappingSVO();
    	presentOrd.setOrdId(deliverySVO.getOrdId());
    	presentOrd.setGfStsCd(CodeConstants.PRESENT_ORD_STS_CD_20);
    	presentOrd.setMdfprId(deliverySVO.getMdfprId());
    	
    	// 2023-12-18 카카오톡 전송인경우 선물 맵(gift_ord_map_x) 테이블에 번호 저장  
		if (!StringUtil.isEmpty(deliverySVO.getPresentSendType()) && "02".equals(deliverySVO.getPresentSendType())) {
			String cngTelNo = deliverySVO.getCngMblIfyTelno()+""+deliverySVO.getCngMblTelofTelNo()+""+deliverySVO.getCngMblEchTelNo();
			presentOrd.setCngTelNo(cngTelNo);
		}
    	
    	
    	CustomerDeliveryAddressDetailSVO dSvo = new CustomerDeliveryAddressDetailSVO();
    	dSvo.setCstDlvAddrId(deliverySVO.getCstDlvAddrId());
    	CustomerDeliveryAddressDetailRVO dRvo = addressMapper.selectDeliveryAddressDetail(dSvo);
    	
    	if (StringUtil.isNotEmpty(dRvo)) {
    		// 선물 하기 - 수락 상태로 UPDATE
        	if(presentOrderMapper.updatePresentOrderInfo(presentOrd) > 0) {
        		deliverySVO.setCngNm(dRvo.getCngNm());
        		deliverySVO.setUseYn("N");
        		deliverySVO.setBscAddrYn("N");
        		deliverySVO.setDlvAddrTpCd(CodeConstants.PRESENT_ADDR_TP_CD);
        		deliverySVO.setClaimDiv("10"); // 클래임구분(10:일반, 30:반품, 40:교환, 90:취소)
        		
        		// 카카오톡 전송인경우 입력받은 휴대폰 번호 저장  
        		if (StringUtil.isEmpty(deliverySVO.getPresentSendType()) || "01".equals(deliverySVO.getPresentSendType())) {
        			deliverySVO.setCngMblTelno(dRvo.getCngMblTelno());
            		deliverySVO.setCngMblIfyTelno(dRvo.getCngMblIfyTelno());
            		deliverySVO.setCngMblTelofTelNo(dRvo.getCngMblTelofTelNo());
            		deliverySVO.setCngMblEchTelNo(dRvo.getCngMblEchTelNo());
        		}
        		
        		// 기존주소에 upate하지 않고 insert를 하는이유는 뭘까... 
        		if(mypageMapper.insertCstDlvAddrInfo(deliverySVO) > 0) { //배송정보 등록
                	deliverySVO.setNewCstDlvAddrId(deliverySVO.getCstId() + "" + deliverySVO.getDlvAddrSeq()); //변경할 고객배송아이디
                }
        		
        		LOG.info("deliverySVO.dlvMsgTpCd>>>>>>>>>>>>>>>:{}", deliverySVO.getDlvMsgTpCd());
                
                if(mypageMapper.changeOrderDeliveryInfo(deliverySVO) > 0) { //주문상세에 배송지아이디 변경
                	mypageOrderMapper.updateCstDlvAddrInfo(deliverySVO); //배송비상세에 배송지아이디 변경
                	
                	try {
                		// 알림톡 전송하기 위한 데이터 조회 
                		PresentOrderInfoRVO orderInfo = getPresentOrderDetail(deliverySVO.getOrdId());
                		
                		// 배송예정일 조회 
                		//String deliveryDate = presentOrderMapper.selectDlvArrDtm(deliverySVO.getOrdId());
                		//orderInfo.setDeliveryDate(deliveryDate);
                		
                		//KSHOPSR-8466 선물하기, 주문시점이 아닌 수락시점으로 배송예정일 계산 
        				OrderProductSVO dlvOrdInfo = messageMapper.getDlvArrDtmByAlim(deliverySVO.getOrdId());
        				
        				Map<String, Object> paramMap = new HashMap<String, Object>();
        		    	paramMap.put("UNT_PRD_ID", dlvOrdInfo.getUntPrdId());
        		    	paramMap.put("ORD_QTY", dlvOrdInfo.getOrdQty());
        		    	paramMap.put("BRD_BGN_DT", DateUtil.getToday("yyyy-MM-dd"));
        		    	paramMap.put("IN_DLV_YN", "X");
        		    	
        		    	stockMapper.selectSpFulOrdDlvArrDay(paramMap);
        		    	
        		    	String rtnDay = paramMap.get("RETURN_DTM").toString();
        		    	LOG.info(">>>도착예정일:{}", rtnDay);
        		    	if(StringUtil.isNotEmpty(rtnDay)) {
        		    		try {
        		    			orderInfo.setDeliveryDate(DateUtil.getStringToDate(rtnDay.replaceAll("-", ""), "MM월dd일"));
        		    		} catch (Exception e) {
        		    			LOG.debug("배송 예정일 변환 실패");
        		    		}
        		    	}
                		
                		orderInfo.setInstprId(deliverySVO.getInstprId());
                		orderInfo.setMdfprId(deliverySVO.getMdfprId());
                		
                		// 알림톡 전송  - 주문자
                		SMSSendSVO<PresentOrderInfoRVO> smsPresentSVO = new SMSSendSVO<>();
                    	smsPresentSVO.setCustId(deliverySVO.getCstId());
                    	smsPresentSVO.setData(orderInfo);
                    	smsPresentSVO.setSmsKnd("order_present_accept");
                    	messageService.sendSms(smsPresentSVO);
                    	
                    	// 알림톡 전송  - 수령인
                    	smsPresentSVO.setSmsKnd("order_present_accept_receiver");
                    	smsPresentSVO.setPresentSendYN("Y");
                    	messageService.sendSms(smsPresentSVO);
                    	
                	} catch (Exception e) {
                		LOG.error("PRESENT ACCEPT SEND SMS ERROR : {}", e.getMessage());
                	}
                	
                	
                	result = true;
                }
        	}
    	}
    	
    	// result가 true가 아니면 rollback 처리 하기 위해서 Exception으로 처리 
    	if (!result) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"정상적으로 처리되지 않았습니다.");
    	}
    	
        return result;
    }
    
    
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean refusal(MypageOrderClaimSVO svo) throws RestException {
        // 선물 거절할 상품 조회
    	List<MypageOrderClaimProductSVO> cancelPrdList = presentOrderMapper.selectCancelPrdList(svo.getOrdId());
    	
    	if (cancelPrdList == null || cancelPrdList.size() < 1) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"취소할 상품이 존재하지 않습니다.");
    	}
    	
    	svo.setGfStsCd(CodeConstants.PRESENT_ORD_STS_CD_90);
    	svo.setProductList(cancelPrdList);
    	
    	return mypageOrderService.setOrderCancel(svo);
    	
    }

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean changeUntPrd(PresentOrderPrdSVO svo) throws RestException {
		// 사용자가 임의로 상품코드 변경하여 옵션 변경하는 경우 방어 처리
		boolean isValidate = false;
		MypageOrderDetailSVO mypageSvo = new MypageOrderDetailSVO();
		mypageSvo.setOrdId(svo.getOrdId());

		List<MypageOrderProductRVO> prdRvos = mypageOrderMapper.selectOrderProduct(mypageSvo);
		for(MypageOrderProductRVO rvo : prdRvos) {
			if(svo.getPrdId().equals(rvo.getPrdId())) {
				isValidate = true;
				break;
			}
		}

		if(!isValidate) {
			throw new RestException(HttpStatus.BAD_REQUEST, "잘못된 상품정보 입니다.");
		}

    	// 시스템ID set
 		if ("005".equals(svo.getMdaTpCd())) {
 			CommonUtil.setMcSystemId(svo);
 		} else {
 			CommonUtil.setEcSystemId(svo);
 		}
    	
 		// 취소 재고 INSERT 
    	MypageOrderClaimProductSVO claimSVO = new MypageOrderClaimProductSVO();
    	claimSVO.setOrdId(svo.getOrdId());
    	claimSVO.setOrdSeq(svo.getOrdSeq());
    	claimSVO.setInstprId(svo.getInstprId());
    	claimSVO.setCnlQty(svo.getOrdQty());
    	claimSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_130);
    	
		// ORD_ORD_STOCK_D[주문재고상세] 취소수량 insert
		mypageOrderMapper.insertOrderStockDetail(claimSVO);
		
		// 재고 체크 
		StockSVO stockVo = new StockSVO();     
		//stockVo.setDpPrdId(StringUtil.isEmpty(svo.getDpPrdId()) ? svo.getPrdId() : svo.getDpPrdId());
		stockVo.setUntSeq(svo.getUntSeq());
		
		// 선물하기옵션 변경과 마이페이지 옵션변경 분기처리(선물하기인경우는 상품코드로 조회, 마이페이지인경우는 통합전시상품으로 조회)
		// KSHOPSR-14207 마이페이지 옵션변경도 주문상품코드로 조회하도록 수정 (매입유형이 변경되었을때 이슈발생)
		//if (StringUtil.isNotEmpty(svo.getCallType()) && "PRESENT".equals(svo.getCallType())) {
			// 매입유형 혼합편성체계에서 교환 주문인 경우 재고 조회 시 전시상품코드가 아닌 상품코드로 조회가 되어야 해서 구분 코드 추가 2021-10-26 by Andrew Kim
			stockVo.setExchangeYn("YY");
            stockVo.setDpPrdId(svo.getPrdId());
		//} 
		
		List<StockRVO> prdUntStockList = stockService.getProductOrdPssQty(stockVo);
        if (prdUntStockList == null || prdUntStockList.isEmpty()) {
             throw new RestException(HttpStatus.BAD_REQUEST,"해당 상품은 품절되었습니다. 최대한 빠른 시일 내에 찾아 뵙겠습니다.");
        
        }

		//주문가능 재고 와 주문수량 체크
		StockRVO orderStockRVO = null;
		for (StockRVO stockRvo : prdUntStockList) {//리스트중 가능 수량 확인
			if(stockRvo.getMaxOrdPssQty() >=  svo.getOrdQty()){
				orderStockRVO =  stockRvo;
				break;
			}
		}
		if(orderStockRVO == null || orderStockRVO.getMaxOrdPssQty() < svo.getOrdQty()){
			throw new RestException(HttpStatus.BAD_REQUEST, "해당 상품은 품절되었습니다. 최대한 빠른 시일 내에 찾아 뵙겠습니다.");
		}
		
		LOG.info(">>>>>주문재고 확인용 로그(마이페이지>옵션변경) - 주문번호:{}, 선택된 재고 데이터:{}", svo.getOrdId(), orderStockRVO.toString());
    	
		// 상담수량 -100으로 
    	svo.setPrdChcSeq(tempOrderMapper.selectPrdChcSeq());
    	
        StockOrdSVO stockOrdSVO = new StockOrdSVO();
		stockOrdSVO.setPrdId(orderStockRVO.getPrdId());
        stockOrdSVO.setUntPrdId(orderStockRVO.getUntPrdId());
        stockOrdSVO.setWhNo(orderStockRVO.getWhNo());
        stockOrdSVO.setOrdQtyTpCd(orderStockRVO.getOrdQtyTpCd());
        stockOrdSVO.setOrdId(svo.getOrdId());
        stockOrdSVO.setOrdSeq(svo.getOrdSeq());
        stockOrdSVO.setOrdQty(svo.getOrdQty());
        stockOrdSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_100);
        stockOrdSVO.setPrdChcSeq(svo.getPrdChcSeq());
        stockOrdSVO.setInstprId(svo.getInstprId());
        stockOrdSVO.setMdfprId(svo.getMdfprId());
        stockMapper.insertOrdStockDetail(stockOrdSVO);
        
        // 주문처리시 사용하는 소스 그대로 가져옴(OrderPayGeneralServiceImpl.java)
        svo.setStkoArrDate(setStkoDlvArrDate(svo,false)); //KSHOPSR-1406 출고예정일자
        
		//출고예정일자를 조회하지 못할경우 DateUtil에서 오류 
        if (StringUtil.isEmpty(svo.getStkoArrDate())) {
        	svo.setDlvArrDtm(svo.getStkoArrDate());
        } else {
        	svo.setDlvArrDtm(setStkoDlvArrDate(svo,true));     
        }
        
        // KSHOPSR-11663 옵션변경시 주문수량 구분코드 업데이트 
        svo.setOrdQtyTpCd(orderStockRVO.getOrdQtyTpCd());
        
        // KSHOPSR-14207 상품코드, 옵션코드, 창고코드, 공급계획ID, 공급계획순번도 UPDATE 
        svo.setPrdId(orderStockRVO.getPrdId());
        svo.setUntPrdId(orderStockRVO.getUntPrdId());
        svo.setSplyPlanId(orderStockRVO.getSplyPlanId());
        svo.setSplyPlanDtlSeq(orderStockRVO.getSplyPlanDtlSeq());
        svo.setWhNo(orderStockRVO.getWhNo());
        
        // 주문상세테이블에 옵션정보 변경 
        presentOrderMapper.updateOrdBscUntPrdId(svo);
        
        // 주문상품 옵션정보 변경 
        presentOrderMapper.updateOrdOrdPrdId(svo);
        
		// 재고 120으로 insert
        stockOrdSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_120);
        stockMapper.insertOrdStockDetail(stockOrdSVO);
        
		// 재고 100 삭제 
        stockOrdSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_100);
        stockMapper.deleteOrdStockDetail(stockOrdSVO);
		
	
    	return true;
    }
    
    @Override
    public int resendSms(PresentOrderSVO svo) throws RestException {
    	// 시스템ID set
 		if ("005".equals(svo.getMdaTpCd())) {
 			CommonUtil.setMcSystemId(svo);
 		} else {
 			CommonUtil.setEcSystemId(svo);
 		}
    	
    	// 주문정보(재발송건) 조회 
    	PresentOrderInfoRVO rvo = presentOrderMapper.selectPresentResendInfo(svo);
    	
    	// 주문건이 없는경우 오류 
    	if (StringUtil.isEmpty(rvo)) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"선물 주문이 존재하지 않습니다.");
    	}
    	
    	// 주문건이 수락건인경우 전송 불가
    	if (!CodeConstants.PRESENT_ORD_STS_CD_10.equals(rvo.getPresentStsCd())) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"재전송이 불가능한 선물 주문건입니다.");
    	}
    	
    	// 알림톡/SMS 재전송 건수가 3회 이상인경우 재전송 안됨
    	if (rvo.getReDstCnt() >= 3) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"알림톡은 최대 3회까지 전송 가능합니다.");
    	}
    	
    	// 선물조회 URL 
    	String presentShortUrl = getPresentShortUrl(svo.getOrdId());
    	rvo.setPresentShortUrl(presentShortUrl);
    	
		// 알림톡 재전송
    	rvo.setInstprId(svo.getInstprId());
    	rvo.setMdfprId(svo.getMdfprId());
    	
		SMSSendSVO<PresentOrderInfoRVO> smsPresentSVO = new SMSSendSVO<>();
    	smsPresentSVO.setCustId(rvo.getCstId());
    	smsPresentSVO.setData(rvo);
    	smsPresentSVO.setSmsKnd("order_present_resend");
    	smsPresentSVO.setPresentSendYN("Y");
    	messageService.sendSms(smsPresentSVO);
    	
    	// 알림톡 전송이 성공이면 알림톡 count update
    	int cnt = rvo.getReDstCnt() + 1;
    	svo.setReDstCnt(cnt);
    	int resentCount = presentOrderMapper.updatePresentSmsCount(svo);
    	
    	if (resentCount > 0) {
    		return cnt;
    	}
    	
    	return 0;
    	
    }
    
    @Override
    public PresentOrderSummaryRVO getPresentOrderSummaryInfo(PresentOrderSVO svo) throws RestException {
    	List<PresentPrdRVO> giftList = null;
		List<PresentPrdRVO> addComponentList = null;
		
    	// 주문수량 조회 
    	PresentOrderSummaryRVO rvo =  presentOrderMapper.selectPresentSummaryOrderInfo(svo);
    	
    	// 주문 사은품 정보 조회 
    	List<PresentPrdRVO> ordGiftList = presentOrderMapper.selectPresentGiftList(svo);
    	
    	if (CollectionUtils.isNotEmpty(ordGiftList)) {
    		giftList = new ArrayList<PresentPrdRVO>();
    		addComponentList = new ArrayList<PresentPrdRVO>();
    		
    		// 사은품과 추가구성품 분리 
    		for (PresentPrdRVO giftRVO : ordGiftList) {
    			if (CodeConstants.PRD_CLSF_CD_30.equals(giftRVO.getPrdClsfCd())) {
    				addComponentList.add(giftRVO);
    			} else if (CodeConstants.PRD_CLSF_CD_10.equals(giftRVO.getPrdClsfCd())) {
    				giftList.add(giftRVO);
    			}
    		}
        	
    		if (CollectionUtils.isNotEmpty(giftList)) {
    			rvo.setGiftList(giftList);
    		}
    		if (CollectionUtils.isNotEmpty(addComponentList)) {
    			rvo.setAddComponentList(addComponentList);
    		}
    	}
    	
    	return rvo;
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
	private void addGiftList(PresentPrdListRVO rvo, List<PresentPrdListRVO> list) {
		for (PresentPrdListRVO o : list) {
			if (o.getOrdId().equals(rvo.getGfPrdtOrdId()) && o.getOrdSeq().equals(rvo.getGfPrdtOrdSeq())) {
				if (o.getGiftPrdList() == null) {
					o.setGiftPrdList(new ArrayList<>());
				}
				o.getGiftPrdList().add(rvo);
			}
		}
	}
	
	/**
	 * 출고 예정일자 조회 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
    protected String setStkoDlvArrDate(PresentOrderPrdSVO orderProductSVO, Boolean calcDlvDayYn) {
    	String rtnDay = "";
    	Map<String, Object> paramMap = new HashMap<String, Object>();
    	paramMap.put("UNT_PRD_ID", orderProductSVO.getUntPrdId());
    	paramMap.put("ORD_QTY", orderProductSVO.getOrdQty());
	   	paramMap.put("IN_DLV_YN", calcDlvDayYn?"Y":"N");	//KSHOPSR-7225:2022.08.09:배송예정일적용.
    	
    	stockMapper.selectSpFulOrdDlvArrDay(paramMap);
    	
    	rtnDay = paramMap.get("RETURN_DTM").toString();
    	return rtnDay;
    }
    
    private PresentOrderInfoRVO getPresentOrderDetail(String ordId) throws RestException {
    	// 알림톡 전송을 위한 데이터 조회 
		PresentOrderInfoRVO orderInfo = presentOrderMapper.selectPresentOrderInfo(ordId);
		
		if (StringUtil.isEmpty(orderInfo)) {
    		throw new RestException(HttpStatus.BAD_REQUEST, "선물하기 주문이 존재하지 않습니다.");
    	}
		
		// 상품 정보
    	List<PresentPrdListRVO> prdList = orderInfo.getPrdList();
    	boolean ecouponPrdYN = false;
    	
    	if (prdList != null && prdList.size() > 0) {
    		// 상품 정보 계층형 구조로 변경
			List<PresentPrdListRVO> hierarchical = new ArrayList<>();

			for (PresentPrdListRVO prd : prdList) {

				// 상품옵션여부 조회
				String changeOptionPssYn = CodeConstants.YN_N;

				if(CodeConstants.YN_N.equals(prd.getGfYn())){
					UnitProductListSVO updSVO = new UnitProductListSVO();
					updSVO.setDpPrdId(prd.getPrdId());
					updSVO.setPackproduct(false);
					List<UnitProductWithStockParentRVO> prdChangeOptionList = productService.findOptionList(updSVO);

					if (prdChangeOptionList != null && prdChangeOptionList.size() > 0) {

						for (UnitProductWithStockParentRVO unt : prdChangeOptionList) {

							if (unt.getUnitList() != null && unt.getUnitList().size() > 1) {
								changeOptionPssYn = CodeConstants.YN_Y;
								break;
							}
						}
					}
					prd.setChangeOptionPssYn(changeOptionPssYn);
				}else{
					prd.setChangeOptionPssYn(changeOptionPssYn);
				}

				if (!"Y".equals(prd.getGfYn())) {
					prd.setGiftPrdList(new ArrayList<>());
					hierarchical.add(prd);
				} else {
					addGiftList(prd, hierarchical);
				}
				
				orderInfo.setOrderDate(prd.getOrderDate());
				
				// 상품이 E쿠폰인지 확인 
				if ("Y".equals(prd.getEcouponPrdYN())) {
					ecouponPrdYN = true;
				}
			}
			
			orderInfo.setPrdList(new ArrayList<>());
			for (PresentPrdListRVO prd : hierarchical) {
				if (orderInfo.getOrdId().equals(prd.getOrdId())) {
					orderInfo.getPrdList().add(prd);
				}
			}
			
			orderInfo.setEcouponPrdYN(ecouponPrdYN);
		}

    	// E쿠폰이고 취소가 안된경우  PAYID값 조회
    	if (orderInfo.isEcouponPrdYN() && CodeConstants.PRESENT_ORD_STS_CD_20.equals(orderInfo.getPresentStsCd())) {
    		List<String> payIdList = presentOrderMapper.selectPayId(ordId);
    		
    		if (payIdList != null && payIdList.size() > 0) {
    			orderInfo.setPayId(payIdList.get(0).toString());
    		}
    	}
		
    	
		return orderInfo;
    }
    
    /**
     * 선물하기 short url 생성
     * 
     * @param 
     * @return 
     * @exception
     */
    public String getPresentShortUrl(String ordId) throws RestException{
    	StringBuilder url = new StringBuilder();
    	String gf = aes256Cipher.encryptUrlSafe(ordId);
    	
    	if (StringUtil.isEmpty(gf)) {
    		throw new RestException(HttpStatus.BAD_REQUEST, "선물하기 short url 생성이 실패되었습니다.");
    	}
    	
		ShortUrlSVO shortUrlSvo = new ShortUrlSVO();
    	url.append(presentMainUrl);
    	url.append("?gf=").append(gf);
    	
    	shortUrlSvo.setUrl(url.toString());
    	
    	// 카카오톡 전송인경우 shortUrl로 보내면 링크오류 발생
    	PresentOrderInfoRVO presentInfo = presentOrderMapper.selectPresentOrdStatusInfo(ordId);
    	
    	String presentUrl = null;
    	
    	if (presentInfo != null) {
    		if("02".equals(presentInfo.getPresentSendType())) {
    			presentUrl = shortUrlSvo.getUrl();
    		} else {
    			ShortUrlRVO shortUrlRvo = shortUrlService.getShortUrl(shortUrlSvo);

    	    	LOG.info(">>>>>>>>>>>>>>short url>>>>>>>>>:{}", shortUrlRvo.getUrl());
    	    	
    	    	if (StringUtil.isEmpty(shortUrlRvo)) {
    	    		throw new RestException(HttpStatus.BAD_REQUEST, "선물하기 short url 생성이 실패되었습니다.");
    	    	}
    	    	
    	    	presentUrl = shortUrlRvo.getUrl();
    		}
    		
    	}
    	
    	return presentUrl;
    }

	public List<PresentCardThemeRVO> getPresentCardThemeList(PresentCardThemeSVO svo) throws RestException {
		return presentOrderMapper.selectPresentCardThemeList(svo);
	}


	public List<PresentCardImageRVO> getPresentCardImgList(PresentCardImageSVO svo) throws RestException {
    	return presentOrderMapper.selectPresentCardImgList(svo);
    }

	public SMSSendRVO getSmsTemplate(PresentOrderSVO svo) throws RestException {
		// 주문정보 조회
		PresentOrderInfoRVO rvo = presentOrderMapper.selectPresentResendInfo(svo);

		// 사용자 정보 조회
		CustomerReceptionSVO customerSVO = new CustomerReceptionSVO();
		customerSVO.setCstId(svo.getCstId());
		CustomerReceptionRVO customerRVO = customerMapper.getCustomerReceptionForMessage(customerSVO);

		// 주문건이 없는경우 오류
		if (StringUtil.isEmpty(rvo) || StringUtil.isEmpty(svo.getCstId()) || !svo.getCstId().equals(rvo.getCstId())) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"선물 주문이 존재하지 않습니다.");
		}

		// 선물 수신자 전화번호
		String phoneNo = "";
		if(rvo != null) {
			phoneNo = rvo.getCngMblTelno();
		}

		// 선물 발신자 전화번호 4자리
		String phoneEchNo = "";
		if(customerRVO != null) {
			phoneEchNo = customerRVO.getPhoneEchNo();
		}

		// 선물조회 URL
		String presentShortUrl = getPresentShortUrl(svo.getOrdId());
		rvo.setPresentShortUrl(presentShortUrl);

		String smsKind = "";
		if(rvo.isEcouponPrdYN()) {
			smsKind = "0496";
		} else {
			smsKind = "0392";
		}

		SMSTemplateRVO sMSTemplateRVO = messageMapper.getSmsTemplate(smsKind);

		// 주문자
		String DATA15 = rvo.getOrderNm();

		// 수령인
		String DATA6 = rvo.getCngNm();

		// 주문자 휴대폰번호 끝 4자리
		String DATA7 = phoneEchNo;

		// 선물URL
		String DATA8 = rvo.getPresentShortUrl();

		// 선물수락기간
		Date acceptDate = DateUtil.addDate(rvo.getOrderDate(),7);
		String DATA5 = DateUtil.format(acceptDate,"yyyy-MM-dd");

		// 주문번호
		String DATA9 = svo.getOrdId();

		String smsMsg = "";
		if(rvo.isEcouponPrdYN()) {
			smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA6$", DATA6).replace("$DATA7$", DATA7).replace("$DATA8$", DATA8).replace("$DATA9$", DATA9);
		} else {
			smsMsg = sMSTemplateRVO.getDstMsgTmplCnn().replace("$DATA15$", DATA15).replace("$DATA6$", DATA6).replace("$DATA7$", DATA7).replace("$DATA8$", DATA8).replace("$DATA5$", DATA5).replace("$DATA9$", DATA9);
		}

		SMSSendRVO smsRVO = new SMSSendRVO();
		smsRVO.setPhoneNo(phoneNo);
		smsRVO.setSmsMsg(smsMsg);

		return smsRVO;
	}



	@Override
	public PresentOrderInfoRVO getAuthPhoneNumber(PresentOrderSVO svo)throws RestException{
		// 선물 상태 조회
		PresentOrderInfoRVO presentInfo = presentOrderMapper.selectAuthPhoneNumber(svo.getOrdId());

		if (presentInfo == null) {
			throw new RestException(HttpStatus.BAD_REQUEST, "선물하기 주문이 존재하지 않습니다.");
		}
		return presentInfo;
	}
}
