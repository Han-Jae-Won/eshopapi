package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.OrderErrorCodeException;
import com.kth.nkshop.emc.common.exception.OrderRestException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.*;
import com.kth.nkshop.emtc.cstord.api.service.*;
import com.kth.nkshop.emtc.domain.alphaPay.*;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayTransRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayTransSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardTIDRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailAddSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.mail.MailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionOrdPmtAcpXSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowLogSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPointRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPointSVO;
import com.kth.nkshop.emtc.domain.ord.inicis.InicisBankTransRVO;
import com.kth.nkshop.emtc.domain.ord.inicis.InicisCardTransRVO;
import com.kth.nkshop.emtc.domain.ord.inicis.InicisCellphoneTransRVO;
import com.kth.nkshop.emtc.domain.ord.inicis.InicisVbankTransRVO;
import com.kth.nkshop.emtc.domain.ord.inicis.ec.InicisTransECSVO;
import com.kth.nkshop.emtc.domain.ord.inicis.mc.InicisTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.*;
import com.kth.nkshop.emtc.domain.ord.inipay.ec.IniPayTransECSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.mc.IniPayTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.*;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.approve.KiccCommonAprvTransRVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.approve.KiccCommonAprvTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccAcntTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccAprvTransRVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccCardTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccSPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayDetailTransRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.*;
import com.kth.nkshop.emtc.domain.ord.orderPay.*;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationRVO;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationSVO;
import com.kth.nkshop.emtc.domain.ord.rm.SaveEcpnLimitVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.*;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.*;
import com.kth.nkshop.emtc.domain.ord.stock.StockOrdSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.TossPayPaymentsRVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayPaymentsApprovalSVO;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.kth.nkshop.emc.common.util.StringUtil.defaultString;
import com.kth.nkshop.emtc.cstord.api.service.CustomerService;

public abstract class OrderPayServiceAbstract implements OrderPayService {

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(OrderPayServiceAbstract.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.OrderPayServiceAbstract");

    @Autowired
    protected Aes256Cipher aes256Cipher;

    @Autowired
    protected OrderMapper orderMapper;

    @Autowired
    protected StockMapper stockMapper;

    @Autowired
    protected TempOrderMapper tempOrderMapper;

    @Autowired
    protected OrderPayMapper orderPayMapper;

    @Autowired
	SimpleMypageMapper simpleMypageMapper;

    @Autowired
    private AddressServiceImpl addressService;

    @Autowired
    protected PgLogService pgLogService;

    @Autowired
    private PgMidInfoServiceImpl pgMidInfoService;

    @Autowired
    private IniPayService iniPayService;

    @Autowired
    private InicisService inicisService;

    @Autowired
    private KcpPayService kcpPayService;

    @Autowired
    private SmilePayService smilePayService;

    @Autowired
    private MailService mailService;

    @Autowired
    private PromotionService promotionService;

    @Autowired
    private StockService stockService;

    @Autowired
    protected CustomerMapper customerMapper;

    @Autowired
    private NaverPayService naverPayService;

    @Autowired
    private KtVoucherMapper ktVoucherMapper;

    @Autowired
    private AlphaPayService alphaPayService;

	@Autowired
	private MypageAlphaPayMapper mypageAlphaPayMapper;

	@Autowired
	private AppCardPayService appCardPayService;

    @Autowired
    private KiccPayService kiccPayService;

    @Autowired
    private TossPayService tossPayService;
    
    @Autowired
    private PgLogMapper pgLogMapper;

    @Value("${brandpay.payments.mid}")
    private String brandpayMid;

    @Autowired
    GiftiShowGiftBoxService giftiShowGiftBoxService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private AsyncOrderAfterProcessService asyncService;

    @Autowired
    private RmValidationService rmValidationService;

    @Autowired
    private GiftishowAlphaPointApiService giftishowAlphaPointApiService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public PgMidInfoRVO createTempOrderAndSearchPg(TempOrderSaveSVO tempOrderSaveSVO) throws RestException {
        orderLog.info("createTempOrderAndSearchPg param custId : {},  cstIfyVal : {}, tempOrderSaveSVO : {}",tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getCstIfyVal(), tempOrderSaveSVO.toString());

        if(CommonConstants.ORDER_SHEET_TYPE_G.equals(tempOrderSaveSVO.getOrderSheetType())
                || CommonConstants.ORDER_SHEET_TYPE_E.equals(tempOrderSaveSVO.getOrderSheetType())
                || CommonConstants.ORDER_SHEET_TYPE_AP.equals(tempOrderSaveSVO.getOrderSheetType())
        ) {

        	List<String> untPrdIdList = new ArrayList<String>();
        	int totalOrdQty = 0;
        	for(TempOrderDeliverySVO tempOrderDeliverySVO : tempOrderSaveSVO.getDeliveryList()) {
        		for(TempOrderDeliveryPrdSVO tempOrderDeliveryPrdSVO : tempOrderDeliverySVO.getProductList()) {
        			totalOrdQty += tempOrderDeliveryPrdSVO.getOrdQty();
        			untPrdIdList.add(tempOrderDeliveryPrdSVO.getPrdId()+tempOrderDeliveryPrdSVO.getUntSeq());

        			// KSHOPSR-573 네이버페이 상품 갯수 전달시 사은품 갯수까지 포함해서 전달
        			if (tempOrderDeliveryPrdSVO.getGiftProductList() != null && tempOrderDeliveryPrdSVO.getGiftProductList().size() > 0) {
        				for (TempOrderDeliveryGiftPrdSVO tempGiftPrd : tempOrderDeliveryPrdSVO.getGiftProductList()) {
            				totalOrdQty += tempGiftPrd.getOrdQty();
            			}
        			}

        		}
        	}

        	// KSHOPSR-573 네이버페이 검수시 클라이언트에서 입력받은 수량 변조체크 필요
        	tempOrderSaveSVO.setTotalOrdQty(totalOrdQty);

        	if(untPrdIdList.isEmpty()){
                throw new RestException(HttpStatus.BAD_REQUEST, "배송지별 상품 수량에 오류가 있습니다.");
            }

        	if(tempOrderMapper.selectNoSaleProduct(untPrdIdList) > 0) {
        		throw new RestException(HttpStatus.BAD_REQUEST, "판매가 종료된 상품은 구매할 수 없습니다.");
        	}

            if (CodeConstants.YN_N.equals(StringUtils.defaultIfEmpty(tempOrderSaveSVO.getExempYn(), "N")) && BigDecimal.ZERO.compareTo(tempOrderSaveSVO.getUsePssPnAmt()) != 0) {
                String stSaveamtUseRate = StringUtils.defaultIfEmpty(tempOrderMapper.selectSaveamtUseRate(), "0");
                int saveamtUseRate = Integer.parseInt(stSaveamtUseRate);
                if (tempOrderSaveSVO.getUsePssPnAmt().divide(tempOrderSaveSVO.getRlTotalOrdAmt().add(tempOrderSaveSVO.getUsePssPnAmt()).add(tempOrderSaveSVO.getUseAlphaPnAmt()), 2, BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(100)).compareTo(BigDecimal.valueOf(saveamtUseRate)) > 0) {
                    throw new RestException(HttpStatus.BAD_REQUEST, String.format("적립금은 %s%% 이상 사용할수 없습니다.", stSaveamtUseRate));
                }
            }
        }
        
        // KSHOPSR-10581 주문서 결제하기 중복 클릭 방어 처리(중복주문인경우 ALERT처리)
        if (!CommonConstants.ORDER_SHEET_TYPE_EX.equals(tempOrderSaveSVO.getOrderSheetType()) && !CommonConstants.ORDER_SHEET_TYPE_CH.equals(tempOrderSaveSVO.getOrderSheetType())) {
        	String ordIdExistsYn = orderPayMapper.getOrderIdExistsFromMaster(tempOrderSaveSVO.getOrdId());
            if (CodeConstants.YN_Y.equals(ordIdExistsYn)) {
            	throw new RestException(HttpStatus.BAD_REQUEST, "이미 완료된 주문입니다.");
            }
        }
        
        // KSHOPSR-10464 결제 승인 위변조 방어 로직 추가(알파포인트, 적립금 사용가능한 범위인지 확인)
        if (CommonConstants.ORDER_SHEET_TYPE_G.equals(tempOrderSaveSVO.getOrderSheetType())
                || CommonConstants.ORDER_SHEET_TYPE_E.equals(tempOrderSaveSVO.getOrderSheetType())
                || CommonConstants.ORDER_SHEET_TYPE_AP.equals(tempOrderSaveSVO.getOrderSheetType())
        ) {
        	// 적립금 확인 
        	if (tempOrderSaveSVO.getUsePssPnAmt().compareTo(BigDecimal.ZERO) > 0) {
        		BigDecimal usePssPnAmt = tempOrderMapper.selectUsePssPnAmt(tempOrderSaveSVO.getCstId());
                orderLog.info("[결제금액 위변조 체크] 결제하기 클릭시 적립금 확인 -> 주문번호:{}, 적립금 사용 예정 금액 : {}, 적립금 사용 가능 금액 : {}", tempOrderSaveSVO.getOrdId(), tempOrderSaveSVO.getUsePssPnAmt(), usePssPnAmt);
                if(usePssPnAmt == null || usePssPnAmt.compareTo(BigDecimal.ZERO) <= 0 || tempOrderSaveSVO.getUsePssPnAmt().compareTo(usePssPnAmt) > 0) {
                	orderLog.error("[결제금액 위변조 체크] 결제하기 클릭시 error -> 적립금 사용금액 오류");
                    throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "적립금 사용 가능 금액이 부족합니다.");
                }
        	}

            /* 알파 포인트 체크 로직 삭제 b2c 알파 포인트 사용 제한 없음
            // 알파포인트 확인
        	if (tempOrderSaveSVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
        		BigDecimal usePssAlphaPnAmt = ktVoucherMapper.selectApnRmAmt(tempOrderSaveSVO.getCstId());
        		orderLog.info("[결제금액 위변조 체크] 결제하기 클릭시 알파표인트 확인 -> 주문번호:{}, 알파포인트 사용 예정 금액 : {}, 알파포인트 사용 가능 금액 : {}", tempOrderSaveSVO.getOrdId(), tempOrderSaveSVO.getUseAlphaPnAmt(), usePssAlphaPnAmt);
            	if (usePssAlphaPnAmt == null || usePssAlphaPnAmt.compareTo(BigDecimal.ZERO) <= 0 || tempOrderSaveSVO.getUseAlphaPnAmt().compareTo(usePssAlphaPnAmt) > 0) {
            		orderLog.error("[결제금액 위변조 체크] 결제하기 클릭시 error -> 알파포인트 사용금액 오류");
            		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "결제하실수 있는 알파포인트 총액은 " + usePssAlphaPnAmt + "입니다.");
            	}
        	}

             */
        }

        // TKSHOPSR-360 탈퇴회원 체크
        if (StringUtil.isNotEmpty(tempOrderSaveSVO.getCstId())) {
        	CustomerRVO customer = customerMapper.selectCustomerWithDrawYN(tempOrderSaveSVO.getCstId());
            if ("Y".equals(customer.getWtwYn()) && customer.getWtwDate() != null) {
            	throw new OrderErrorCodeException(CodeConstants.WITHDRAW_ERR_CD, "탈퇴고객입니다.");
            }
        }
        
        // 결제변경이 아닌경우에만 재고체크 
        if (!CommonConstants.ORDER_SHEET_TYPE_CH.equals(tempOrderSaveSVO.getOrderSheetType())) {
            //2020.06.18 NKSHOPEMC-454 재고선점방식 변경 - 재고 체크
            //이미 해당 주문번호로 상담수량이 잡혀있는경우 삭제
            //재고가 1건인 상품인경우 주문서페이지에서 결제하기 클릭후 PG사 팝업 닫음, 주문서 페이지 새로고침, 결제하기 선택시 해당주문건은 이미 상담수량이 잡혀있으므로 재고가0이됨, 내가 잡은 수량인데도 주문가능재고가 없다라는 오류가 발생됨
        	StockOrdSVO svo = new StockOrdSVO();
            svo.setOrdId(tempOrderSaveSVO.getOrdId());
            svo.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_100);
            int resultCnt = stockMapper.selectOrderCounselQty(svo);

            if (resultCnt >= 1) {
            	StockOrdSVO stockOrdSVO = new StockOrdSVO();
                stockOrdSVO.setOrdId(tempOrderSaveSVO.getOrdId());
                stockOrdSVO.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_100);
                stockMapper.deleteOrdStockDetail(stockOrdSVO);
            }

            //재고 체크
            List<OrderStockSVO> orderCheckStockList = stockMapper.selectOrderStockCheckList(tempOrderSaveSVO.getTmpOrdSeq());
            for(OrderStockSVO stock : orderCheckStockList) {
            	// KSHOPSR-11663 예약판매 프로세스 개선 - 교환인경우 재고조회시  FN_GET_ORD_PSS_QTY 주문유형코드 파라미터 추가
            	stock.setStockOrdClsfCd(tempOrderSaveSVO.getStockOrdClsfCd());
            	
    			stockService.getOrderStockCheck(stock);
    		}
        }
        
        PgMidInfoRVO pgMidInfoRVO = null;

        insertTempOrderEct(tempOrderSaveSVO);

        //도서산간 지역 배송 불가 상품 체크
        if(CommonConstants.ORDER_SHEET_TYPE_G.equals(tempOrderSaveSVO.getOrderSheetType())){
            List<TempOrderDlvImpssYnRVO> impssYnRVOList = tempOrderMapper.selectDlvImpssYn(tempOrderSaveSVO.getTmpOrdSeq());
            if(impssYnRVOList != null && impssYnRVOList.size() > 0){
                for(TempOrderDlvImpssYnRVO tempOrderDlvImpssYnRVO : impssYnRVOList){
                    if(CodeConstants.YN_N.equals(tempOrderDlvImpssYnRVO.getIsDlvImpssYn())){
                        if("20".equals(tempOrderDlvImpssYnRVO.getDlvArTpCd())){
                            String error = String.format("%s 은(는) 도서산간 지역 배송 불가 상품입니다.",tempOrderDlvImpssYnRVO.getPrdNm());
                            throw new RestException(HttpStatus.BAD_REQUEST, error);
                        }else if("30".equals(tempOrderDlvImpssYnRVO.getDlvArTpCd())){
                            String error = String.format("%s 은(는) 제주 지역 배송 불가 상품입니다.",tempOrderDlvImpssYnRVO.getPrdNm());
                            throw new RestException(HttpStatus.BAD_REQUEST, error);
                        }
                    }
                }
            }
        }





        /*
        //E쿠폰 상품 RM 처리
            + E쿠폰 한개 상품만 들어온다.
            + 한개 상품에 여러명의 수신자로 들어오기 때문에.. RM체크시 받는사람 별로 체크가 아니고 한개상품의 총 갯수, 총 금액으로 RM판단 한다.

            체크 사항
            1. 나에게 주문하기로 상품 상세페이지에서 수량을 선택 하고 주문서 진입 케이스 : 정상
              + 상품 1건에 ordQty가 4건으로 들어옴
            2. 꾸미기 이후 수량 변경 후 주문서 진입 케이스 : 정상
              + 상품 1건에 ordQty가 4건
            3. 최종 주문시 체크 : 정상
              + dpPrdId가 상품 리스트에 존재 :  기프티쇼 주문서에 (배송지 + 상품 리스트) 는 1개 존재  하드 코딩 가능한 영역  => 이게 오류시 주문데이터가 잘못 처리되어 넘어옴..
                    ==> 해당 프로세스에서 처리 해줘야 하는 항목
                ,  rlTotalOrdAmt : 총 주문금액 존재 , ordQty : 4건
         */

        if(CommonConstants.ORDER_SHEET_TYPE_E.equals(tempOrderSaveSVO.getOrderSheetType())) {

            String dpPrdId = "";
            int totalOrdQty = 0;
            float totalOrdAmt = 0;

            try {
                dpPrdId = tempOrderSaveSVO.getDeliveryList().get(0).getProductList().get(0).getDpPrdId();

                //totalOrdQty = tempOrderSaveSVO.getTotalOrdQty();
                //totalOrdQty = tempOrderSaveSVO.getDeliveryList().get(0).getProductList().get(0).getOrdQty();
                totalOrdQty = tempOrderSaveSVO.getTotalOrdQty();
                totalOrdAmt = tempOrderSaveSVO.getDeliveryList().get(0).getProductList().get(0).getOrdUntAmt().floatValue();
            } catch(Exception e) {
                throw new RestException(HttpStatus.BAD_REQUEST, "처리 중 오류가 발생 했습니다.(RM)");
            }

            RmValidationSVO rmValidationSVO = new RmValidationSVO();
            rmValidationSVO.setCstId(tempOrderSaveSVO.getCstId());
            rmValidationSVO.setPrdId(dpPrdId);
            rmValidationSVO.setOrdQty(totalOrdQty);
            rmValidationSVO.setOrdAmt(totalOrdAmt);

            List<String> mblTelNo = new ArrayList<String>();
            for(TempOrderDeliverySVO receiver : tempOrderSaveSVO.getDeliveryList()) {
                mblTelNo.add(receiver.getCngMblTelno());
            }
            rmValidationSVO.setMblTelnoList(mblTelNo);
            List<RmValidationRVO> rmList = rmValidationService.getRmValidationResult(rmValidationSVO);
            if (rmList != null && rmList.size() > 0) {
                if (!"0000".equals(rmList.get(0).getRsltCd())) {
                    orderLog.info("exempOrderLimitProduct custId : {},  cstIfyVal : {}, prdId : {}, message : {}", tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getCstIfyVal(), dpPrdId, "RM관리로 인해 주문이 불가합니다.");
                    String error = rmList.get(0).getRsltMsg();
                    throw new RestException(HttpStatus.BAD_REQUEST, error);
                }
            }
        }


        // KSHOPSR-10464 결제 승인 위변조 방어 로직 추가(최종 결제 금액 확인)
        if (CommonConstants.ORDER_SHEET_TYPE_G.equals(tempOrderSaveSVO.getOrderSheetType())
                || CommonConstants.ORDER_SHEET_TYPE_E.equals(tempOrderSaveSVO.getOrderSheetType())
                || CommonConstants.ORDER_SHEET_TYPE_AP.equals(tempOrderSaveSVO.getOrderSheetType())
        ) {
        	// 최종 결제 금액 확인
        	PayTransVO payTransVO = new PayTransVO();
        	payTransVO.setTmpOrdSeq(tempOrderSaveSVO.getTmpOrdSeq());
        	payTransVO.setUsePssPnAmt(tempOrderSaveSVO.getUsePssPnAmt());
        	payTransVO.setUseAlphaPnAmt(tempOrderSaveSVO.getUseAlphaPnAmt());
        	BigDecimal tmpAmt = orderMapper.selectOrderCheckAmt(payTransVO);
        	
        	orderLog.info("[결제금액 위변조 체크] 결제하기 클릭시 최종가격확인 -> 주문번호:{}, 서버로들어온 금액 : {}, DB조회금액 : {}", tempOrderSaveSVO.getOrdId(), tempOrderSaveSVO.getRlTotalOrdAmt(), tmpAmt);
        	if (tempOrderSaveSVO.getRlTotalOrdAmt().compareTo(tmpAmt) != 0) {
        		orderLog.error("[결제금액 위변조 체크] 결제하기 클릭시 error -> 화면에서 전달받은가격(rlTotalOrdAmt)과  DB조회가격이 다른경우");
        		throw new RestException(HttpStatus.NOT_FOUND.toString(), "주문 정보가 변경되어 정상적으로 처리되지 않았습니다.");
        	}
        }
        
        //pg 가져오기
        if (CommonConstants.ORDER_SHEET_TYPE_E.equals(tempOrderSaveSVO.getOrderSheetType())
                || CommonConstants.ORDER_SHEET_TYPE_G.equals(tempOrderSaveSVO.getOrderSheetType())
                || CommonConstants.ORDER_SHEET_TYPE_EX.equals(tempOrderSaveSVO.getOrderSheetType())
                || CommonConstants.ORDER_SHEET_TYPE_CH.equals(tempOrderSaveSVO.getOrderSheetType())
                || CommonConstants.ORDER_SHEET_TYPE_AP.equals(tempOrderSaveSVO.getOrderSheetType())
        ) {
        	if(tempOrderSaveSVO.getRlTotalOrdAmt().compareTo(BigDecimal.ZERO) > 0) {
                try {

                    pgMidInfoRVO = pgMidInfoService.getPgMidInfo(tempOrderSaveSVO);

                    if (CommonConstants.ORDER_SHEET_TYPE_E.equals(tempOrderSaveSVO.getOrderSheetType())) {
                        if (pgMidInfoRVO == null || pgMidInfoRVO.getPgCoId() == null || (!PgConstants.PAY_PG_KICC.equals(pgMidInfoRVO.getPgCoId()) && !PgConstants.PAY_PG_NEW_INICIS_AP.equals(pgMidInfoRVO.getPgCoId()))) {
                            throw new IllegalArgumentException("기프티쇼 주문인 경우, PG CoId는 KICC 또는 이니시스만 가능 ");
                        }
                    }

                    pgMidInfoRVO.setOnlyPointYN("N");

                    // 앱카드 빠른 결제 인경우만 결제인증에 필요한 TID발급 호출
                    if (PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(pgMidInfoRVO.getPayMnsCtlId())) {
                        AppCardTIDRVO appCardTidRVO = appCardPayService.getMakeTID(tempOrderSaveSVO, pgMidInfoRVO);

                        if (appCardTidRVO == null || StringUtil.isEmpty(appCardTidRVO.getTid())) {
                            throw new RestException(HttpStatus.NOT_FOUND.toString(), "앱카드 TID 발급 실패");
                        }
                        pgMidInfoRVO.setAppCardTidInfo(appCardTidRVO);
                    }
                } catch (IllegalArgumentException ia) {
                    LOG.info("기프티쇼 주문서 PG 세팅 오류", ia);
                    throw new RestException(CodeConstants.GIFTISHOWORDERSHEET_ILLEGAL_PG_ERR_CD, CodeConstants.GIFTISHOWORDERSHEET_ILLEGAL_PG_ERR_MSG);
                } catch(RestException re) {
                    throw new RestException(HttpStatus.NOT_FOUND.toString(), re.getErrorMsg());
                } catch (Exception e) {
                    LOG.info("PG 세팅 오류", e);
                    orderLog.error("createTempOrderAndSearchPg  custId : {}  cstIfyVal : {}  PG 배분오류: {}", tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getCstIfyVal(),e);
                    throw new RestException(HttpStatus.NOT_FOUND.toString(), "주문이 정상적으로 처리되지 않았습니다.");
                }
            }else{
                pgMidInfoRVO = new PgMidInfoRVO();
                pgMidInfoRVO.setOrdId(tempOrderSaveSVO.getOrdId());
                pgMidInfoRVO.setOnlyPointYN("Y");

                // 적립금만 사용
                if (tempOrderSaveSVO.getUsePssPnAmt().compareTo(BigDecimal.ZERO) > 0 && tempOrderSaveSVO.getUsePssPnAmt().compareTo(tempOrderSaveSVO.getRlTotalOrdAmt()) == 0) {
                	pgMidInfoRVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_POINTMONEY);
                }

                // 알파포인트만 사용
                if (tempOrderSaveSVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0 && tempOrderSaveSVO.getUseAlphaPnAmt().compareTo(tempOrderSaveSVO.getRlTotalOrdAmt()) == 0) {
                	pgMidInfoRVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT);
                }

            }
        }else{
            pgMidInfoRVO = new PgMidInfoRVO();
            pgMidInfoRVO.setOrdId(tempOrderSaveSVO.getOrdId());
        }

        //무통장일 경우 PAY_ID를 먼저 채번하여 PG인증시 ORD_ID로 이용한다. BO에서 무통장일때는 PAY_ID를 사용한다고 함.
        /*
         * if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pgMidInfoRVO.getPayMnsCtlId())) {
         * pgMidInfoRVO.setPayId(orderPayMapper.selectPayId()); }
         */
        
        // 결제변경이 아닌경우에만 merchantData처리  
        if (CommonConstants.ORDER_SHEET_TYPE_CH.equals(tempOrderSaveSVO.getOrderSheetType())) {
        	pgMidInfoRVO.setBuyerName(tempOrderSaveSVO.getNonCstNm());
        	pgMidInfoRVO.setBuyerTel(tempOrderSaveSVO.getNonCstPhoneNo());
        	
        	try {
        		if(StringUtil.isNotEmpty(tempOrderSaveSVO.getNonCstNm())) {
            		pgMidInfoRVO.setNonCstNmEuckr(URLEncoder.encode(tempOrderSaveSVO.getNonCstNm(), "EUC-KR"));
                }
                if(StringUtil.isNotEmpty(tempOrderSaveSVO.getDlgPrdNm())) {
                	pgMidInfoRVO.setPrdNmEuckr(URLEncoder.encode(tempOrderSaveSVO.getDlgPrdNm(), "EUC-KR"));
                }

                String merchantData = getMerchantData(tempOrderSaveSVO, pgMidInfoRVO);
                pgMidInfoRVO.setMerchantData(aes256Cipher.encrypt(merchantData));

                MypageOrderRVO myPageOrderRvo =tempOrderMapper.selectTmpOrdSeq(tempOrderSaveSVO.getOrdId());
                pgMidInfoRVO.setTmpOrdSeq(myPageOrderRvo.getTmpOrdSeq());
                tempOrderSaveSVO.setTmpOrdSeq(myPageOrderRvo.getTmpOrdSeq());
                tempOrderSaveSVO.setMdfprId(myPageOrderRvo.getMdfprId());
                tempOrderSaveSVO.setInstprId(myPageOrderRvo.getInstprId());
                tempOrderSaveSVO.setMerchantData(merchantData);

                tempOrderMapper.insertAlphaPayReqAuth(tempOrderSaveSVO);

			} catch (UnsupportedEncodingException e) {
				LOG.error("이름 or 상품평 인코딩 오류:{}", e);
			}
        } else {
            // b2c 기프티쇼 주문일때는 sndr변경 하지 않는다 (꾸미기 데이터)
        	// KSHOPSR-1861 주문자명 변경(EMC_ORD_BSC_DTL_T.sndr_nm값 변경)
            if (!CommonConstants.ORDER_SHEET_TYPE_E.equals(tempOrderSaveSVO.getOrderSheetType())) {
                if (tempOrderSaveSVO.getChSndrNm()!= null && !tempOrderSaveSVO.getChSndrNm().isEmpty()) {
                    tempOrderMapper.updateSndrNm(tempOrderSaveSVO);
                }
            }

            // KSHOPSR-16965 통관번호 마스킹처리로 서버단에서 기본 통관번호 불러오는 작업 추가
            String inputIndvIhrtCuclMark = tempOrderSaveSVO.getIndvIhrtCuclMark();
            if (StringUtils.isNotBlank(inputIndvIhrtCuclMark) && inputIndvIhrtCuclMark.contains("*")) {
                String userMark = tempOrderMapper.selectUserIndvIhrtCuclMark(tempOrderSaveSVO.getCstId());
                if (StringUtils.isNotBlank(userMark)) {
                    tempOrderSaveSVO.setIndvIhrtCuclMark(userMark);
                }
            }

            String merchantData = getMerchantData(tempOrderSaveSVO, pgMidInfoRVO);

            orderLog.info("createTempOrderAndSearchPg merchantData custId : {},  cstIfyVal : {},  : {}",tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getCstIfyVal(), merchantData);

            // 알파페이인경우 , pg사가 스마트로 인경우, 앱카드 빠른결제인경우 merchantData 데이터 저장
            // 이니시스 추가 b2c
            // 모든 결제 수단 데이터 저장용으로 사용한다..
//            if (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(pgMidInfoRVO.getPayMnsCtlId())
//            		|| PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(pgMidInfoRVO.getPayMnsCtlId())
//            		|| PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(pgMidInfoRVO.getPayMnsCtlId())
//            		|| PgConstants.PAY_PG_SMILEPAY.equals(pgMidInfoRVO.getPgCoId())
//                    || PgConstants.PAY_PG_KICC.equals(pgMidInfoRVO.getPgCoId())
//                    || PgConstants.PAY_PG_TOSS.equals(pgMidInfoRVO.getPgCoId())
//                    || PgConstants.PAY_PG_NAVERPAY.equals(pgMidInfoRVO.getPgCoId())
//                    || PgConstants.PAY_PG_NEW_INICIS_AP.equals(pgMidInfoRVO.getPgCoId())
//            	) {
            tempOrderSaveSVO.setMerchantData(merchantData);

            tempOrderMapper.insertAlphaPayReqAuth(tempOrderSaveSVO);
//            }

            pgMidInfoRVO.setMerchantData(aes256Cipher.encrypt(merchantData));
        }
        
        orderLog.info("createTempOrderAndSearchPg return pgMidInfoRVO  custId : {},  cstIfyVal : {}, pgMidInfoRVO : {}",tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getCstIfyVal(), pgMidInfoRVO.toString());

        return pgMidInfoRVO;
    }

    public String getMerchantData(TempOrderSaveSVO tempOrderSaveSVO, PgMidInfoRVO pgMidInfoRVO) {
        return String.format("tmpOrdSeq=%s^payMnsCtlId=%s^pgCoId=%s^orderSheetType=%s^ordId=%s^rlTotalOrdAmt=%s^ordMdaTpCd=%s^acpWayTpCd=%s^nonCstNm=%s^nonCstPhoneNo=%s^nonCstEmail=%s^usePssPnAmt=%s^cashRcpApplNoTpCd=%s^crypApplNo=%s^mid=%s^payId=%s^claimDsnRt=%s^shopKey=%s^ipAddr=%s^nmcomp=%s^banksett=%s^noacct=%s^billingDsnEventId=%s^refreshToken=%s^indvIhrtCuclMarkUseYn=%s^indvIhrtCuclMark=%s^crcCtlId=%s^useAlphaPnAmt=%s^onlyPointYN=%s^quickOrderYN=%s^tid=%s^reqToken=%s^installment=%s^instType=%s^cardCode=%s^signKey=%s^ktPromoDsnSeq=%s^ktPromoDsnAmt=%s"
                ,tempOrderSaveSVO.getTmpOrdSeq()
                ,pgMidInfoRVO.getPayMnsCtlId()
                ,pgMidInfoRVO.getPgCoId()
                ,tempOrderSaveSVO.getOrderSheetType()
                ,tempOrderSaveSVO.getOrdId()
                ,tempOrderSaveSVO.getRlTotalOrdAmt() == null ? BigDecimal.ZERO : tempOrderSaveSVO.getRlTotalOrdAmt()
                ,tempOrderSaveSVO.getOrdMdaTpCd()
                ,tempOrderSaveSVO.getAcpWayTpCd()
                ,tempOrderSaveSVO.getNonCstNm()
                ,tempOrderSaveSVO.getNonCstPhoneNo()
                ,tempOrderSaveSVO.getNonCstEmail()
                ,tempOrderSaveSVO.getUsePssPnAmt() == null ? BigDecimal.ZERO : tempOrderSaveSVO.getUsePssPnAmt()
                ,tempOrderSaveSVO.getCashRcpApplNoTpCd()
                ,tempOrderSaveSVO.getCrypApplNo()
                ,pgMidInfoRVO.getMid()
                ,pgMidInfoRVO.getPayId()
                ,tempOrderSaveSVO.getPgMidInfoSVO() != null ? tempOrderSaveSVO.getPgMidInfoSVO().getClaimDsnRt() : "0"
                ,pgMidInfoRVO.getShopKey()
                ,tempOrderSaveSVO.getIpAddr()
                ,tempOrderSaveSVO.getAccountCheckSVO()!=null?tempOrderSaveSVO.getAccountCheckSVO().getNmcomp():""
                ,tempOrderSaveSVO.getAccountCheckSVO()!=null?tempOrderSaveSVO.getAccountCheckSVO().getBanksett():""
                ,tempOrderSaveSVO.getAccountCheckSVO()!=null?tempOrderSaveSVO.getAccountCheckSVO().getNoacct():""
                //2020-01-21 청구 할인 pg 에 전달 billingDsnEventId
                ,tempOrderSaveSVO.getPgMidInfoSVO() != null && tempOrderSaveSVO.getPgMidInfoSVO().getBillingDsnEventId() != null ? tempOrderSaveSVO.getPgMidInfoSVO().getBillingDsnEventId() : ""
                ,tempOrderSaveSVO.getRefreshToken()
                ,tempOrderSaveSVO.getIndvIhrtCuclMarkUseYn() != null ? tempOrderSaveSVO.getIndvIhrtCuclMarkUseYn() : ""
                ,tempOrderSaveSVO.getIndvIhrtCuclMark() != null ? tempOrderSaveSVO.getIndvIhrtCuclMark() : ""
                ,pgMidInfoRVO.getCrcCtlId() != null ? pgMidInfoRVO.getCrcCtlId() : ""
                ,tempOrderSaveSVO.getUseAlphaPnAmt() == null ? BigDecimal.ZERO : tempOrderSaveSVO.getUseAlphaPnAmt()
                ,StringUtils.defaultString(pgMidInfoRVO.getOnlyPointYN(), "N")
                ,StringUtils.defaultString(tempOrderSaveSVO.getQuickOrderYN(), "N")
                // 앱카드 승인에 필요한 param
                ,pgMidInfoRVO.getAppCardTidInfo()!= null && StringUtil.isNotEmpty(pgMidInfoRVO.getAppCardTidInfo().getTid())?pgMidInfoRVO.getAppCardTidInfo().getTid():""
                ,pgMidInfoRVO.getAppCardTidInfo()!= null && StringUtil.isNotEmpty(pgMidInfoRVO.getAppCardTidInfo().getReqToken())?pgMidInfoRVO.getAppCardTidInfo().getReqToken():""
                ,pgMidInfoRVO.getAppCardTidInfo()!= null && StringUtil.isNotEmpty(pgMidInfoRVO.getAppCardTidInfo().getInstallment())?pgMidInfoRVO.getAppCardTidInfo().getInstallment():""
                ,pgMidInfoRVO.getAppCardTidInfo()!= null && StringUtil.isNotEmpty(pgMidInfoRVO.getAppCardTidInfo().getInstType())?pgMidInfoRVO.getAppCardTidInfo().getInstType():""
                ,pgMidInfoRVO.getAppCardTidInfo()!= null && StringUtil.isNotEmpty(pgMidInfoRVO.getAppCardTidInfo().getCardCode())?pgMidInfoRVO.getAppCardTidInfo().getCardCode():""
                ,StringUtils.defaultString(pgMidInfoRVO.getSignKey(), "")
                ,StringUtils.defaultString(tempOrderSaveSVO.getKtPromoIntgEventId(), "")      //b2c KT PROMOTION 으로 등급할인 받았을때 값 셋팅
                ,StringUtils.defaultString(tempOrderSaveSVO.getTotalKtPromoDsnAmt() == 0 ? "0" : String.valueOf(tempOrderSaveSVO.getTotalKtPromoDsnAmt()), "")      //b2c KT PROMOTION 으로 등급할인 받았을때 값 셋팅

        );
    }

    public abstract void insertTempOrderEct(TempOrderSaveSVO tempOrderSaveSVO) throws RestException;


    @Override
    @Transactional(rollbackFor = Throwable.class, noRollbackFor = OrderRestException.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public OrderMasterSVO createOrder(PayTransVO payTransVO)throws RestException{
        orderLog.debug("createOrder param custId : {},  cstIfyVal : {}, payTransVO : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), payTransVO.toString());
        //주문 데이타 가공
        LOG.debug("payTransVO : {}", payTransVO.toString());
        OrderMasterSVO orderMasterSVO= getOrderData(payTransVO);

        //데이타 주문테이블 저장
        try{
            orderReceipt(orderMasterSVO, payTransVO);
        }catch(DataIntegrityViolationException e){
            LOG.error("DataIntegrityViolationException : {}",e.getMessage());
            
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly(); 
            return orderMasterSVO;
        }


       //데이타 주문 테이블 주문 완료 변경 ( PG 승인)
        OrderMasterSVO masterSVO = orderComplete(payTransVO , orderMasterSVO);
        orderLog.debug("createOrder return custId : {},  cstIfyVal : {}, masterSVO : {}",payTransVO.getCstId(), payTransVO.getCstIfyVal(), masterSVO.toString());

        //주문완료(PG승인)시  후처리 프로세스가 있으면 처리 한다. - 현재는 기프티쇼 비동기 처리만 있다.
        if(orderMasterSVO.getAfterProcessTpCd()!=null &&  !"".equals(orderMasterSVO.getAfterProcessTpCd())){

            switch(orderMasterSVO.getAfterProcessTpCd()) {
                case CodeConstants.AFTER_PROCESS_TP_CD_10:
                    asyncService.asyncEcpnAfterProcessTp10(masterSVO.getOrdId());
                    break;
                case CodeConstants.AFTER_PROCESS_TP_CD_20:
                    orderLog.info("예약 발송 - 배치 처리!! {}",orderMasterSVO.getAfterProcessTpCd());

                default:
                    orderLog.info("미등록 후처리 프로세스!! {}",orderMasterSVO.getAfterProcessTpCd());

            }//-- end of switch


        }






        return masterSVO;
    }

    /**
     * 주문할 데이타 만들기
     * @return
     * @throws RestException
     */
    public abstract OrderMasterSVO getOrderData(PayTransVO payTransVO) throws RestException;

    /**
     * 주문할 데이타 주문 테이블에 접수 상태로 저장
     * @return
     * @throws RestException
     */
    public abstract void orderReceipt(OrderMasterSVO orderMasterSVO,PayTransVO payTransVO) throws RestException;

    protected String createCstId(OrderMasterSVO orderMasterSVO, PayTransVO payTransVO){
        OrderCustomerJoinSVO orderCustomerJoinSVO = new OrderCustomerJoinSVO();

        // 비회원 가입을 위한 기본값 세팅
        orderCustomerJoinSVO.setCustNm("비회원");		// ORD_CST_M
        orderCustomerJoinSVO.setGnrTpCd("9");		// ORD_CST_M
        orderCustomerJoinSVO.setBryTpCd("1");		// ORD_CST_M
        orderCustomerJoinSVO.setNptTpCd("0082");	// ORD_CST_M
        orderCustomerJoinSVO.setCustEmail(payTransVO.getNonCstEmail());

        orderCustomerJoinSVO.setCstPstnTpCd("00");	// ORD_CST_ETC_D
        orderCustomerJoinSVO.setCstGdTpCd("140");	// ORD_CST_ETC_D
        orderCustomerJoinSVO.setCstTpCd("1001");	// ORD_CST_ETC_D
        orderCustomerJoinSVO.setCstPstnClsCd("00");	// ORD_CST_ETC_D

        orderCustomerJoinSVO.setCstInstMdaCd("30"); 	// ORD_CST_ETC_D
        orderCustomerJoinSVO.setCstInstClsfCd("31"); 	// ORD_CST_ETC_D

        orderCustomerJoinSVO.setAcpWayTpCd(payTransVO.getAcpWayTpCd());	// ORD_CST_ETC_D

        /* 현재 달이 홀수면 1 짝수달이면 2로 SQ_ORD_CST_M_01 / SQ_ORD_CST_M_02 시쿼스명*/
        orderCustomerJoinSVO.setCalendarSq((DateUtil.getNowMonth() % 2 == 0) ? "2" : "1");
        // 고객가입동의여부 및 정보동의여부
        orderCustomerJoinSVO.setCustJoinAgreementYn("Y");	// ORD_CST_ETC_D

        if (CommonUtil.nvl(orderCustomerJoinSVO.getInstprId()).contentEquals("")) {
            orderCustomerJoinSVO.setInstprId(orderMasterSVO.getInstprId());
        }

        if (CommonUtil.nvl(orderCustomerJoinSVO.getMdfprId()).contentEquals("")) {
            orderCustomerJoinSVO.setMdfprId(orderMasterSVO.getMdfprId());
        }

        orderCustomerJoinSVO.setPhoneNo(orderMasterSVO.getNonCstPhoneNo());	// ORD_CST_TELNO_H

        // ORD_CST_M
        orderMapper.insertJoinCustomerMtr(orderCustomerJoinSVO);
        // ORD_CST_D
        orderMapper.insertJoinCustomerDtl(orderCustomerJoinSVO);
        // ORD_CST_ETC_D
        orderMapper.insertJoinCustomerEtcDtl(orderCustomerJoinSVO);
        // ORD_CST_TELNO_H
        orderMapper.insertJoinCustomerTelno(orderCustomerJoinSVO);

        if(!CommonConstants.ORDER_SHEET_TYPE_G.equals(payTransVO.getOrderSheetType())){
        	CustomerDeliveryAddressDetailAddSVO custAddrSVO = new CustomerDeliveryAddressDetailAddSVO();
            String phoneNo      = orderCustomerJoinSVO.getPhoneNo();


            custAddrSVO.setInputZipNo("999998");
            custAddrSVO.setLnmZipNo("999998");
            custAddrSVO.setRnmZipNo("999998");
            custAddrSVO.setZipNo("999998");
            custAddrSVO.setCstId(orderCustomerJoinSVO.getCustId());
            custAddrSVO.setUseYn("Y");
            custAddrSVO.setBscAddrYn("Y");
            custAddrSVO.setDlvAddrTpCd("100");
            custAddrSVO.setCngMblTelno(orderCustomerJoinSVO.getPhoneNo());
            custAddrSVO.setInstprId(orderCustomerJoinSVO.getInstprId());
            custAddrSVO.setMdfprId(orderCustomerJoinSVO.getMdfprId());
            custAddrSVO.setSafetyHdlvAddrYn("N");
            custAddrSVO.setSafetyHdlvUseYn("N");
            custAddrSVO.setAddrChcClsfCd("1");


            if (phoneNo.length() == 10) { // 전체 10자리 휴대폰 번호일 경우
                custAddrSVO.setCngMblIfyTelno(phoneNo.substring(0, 3));
                custAddrSVO.setCngMblTelofTelNo(phoneNo.substring(3, 6));
                custAddrSVO.setCngMblEchTelNo(phoneNo.substring(6, 10));
            }
            else if (phoneNo.length() > 10){ // 전체 11자리 휴대폰 번호일 경우
                custAddrSVO.setCngMblIfyTelno(phoneNo.substring(0, 3));
                custAddrSVO.setCngMblTelofTelNo(phoneNo.substring(3, 7));
                custAddrSVO.setCngMblEchTelNo(phoneNo.substring(7, 11));
            }

            if (CommonUtil.nvl(orderCustomerJoinSVO.getCustNm()).contentEquals("")) {
                custAddrSVO.setCngNm(orderCustomerJoinSVO.getCustEngNm());
            } else {
                custAddrSVO.setCngNm(orderCustomerJoinSVO.getCustNm());
            }

            addressService.addDeliveryAddresstDetail(custAddrSVO);
        }

        if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payTransVO.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(payTransVO.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_BANK.equals(payTransVO.getPayMnsCtlId())){
        	if(StringUtil.isNotEmpty(payTransVO.getNmcomp()) && StringUtil.isNotEmpty(payTransVO.getBanksett()) && StringUtil.isNotEmpty(payTransVO.getNoacct())) {
        		RefundAccountSaveSVO svo = new RefundAccountSaveSVO();
        		svo.setCstId(orderCustomerJoinSVO.getCustId());
        		svo.setAcnNo(aes256Cipher.encrypt(payTransVO.getNoacct())); /*환불계좌 암호화처리*/
        		svo.setBnId(payTransVO.getBanksett());
        		svo.setAcchNm(payTransVO.getNmcomp());
        		svo.setBscAcnYn("Y");
        		svo.setSelfAcnYn("N");
        		svo.setUseYn("Y");	//사용여부
        		svo.setInstprId(payTransVO.getInstprId());
        		svo.setMdfprId(payTransVO.getMdfprId());
        		simpleMypageMapper.insertRefundAccount(svo);
        	}
        }

        return orderCustomerJoinSVO.getCustId();
    }

    /**
     * 주문할 데이타 접수 상태에서 주문 상태로 변경
     * @return
     * @throws RestException
     */
    public abstract OrderMasterSVO orderComplete(PayTransVO payTransVO, OrderMasterSVO orderMasterSVO) throws RestException;

    /**
     * 적립금 결제 처리
     *
     * @param svo
     * @param orderMasterSVO
     * @throws RestException
     */
    protected void orderPointUsePay(PayTransVO svo, OrderMasterSVO orderMasterSVO) throws RestException{
        //적립금 결제 처리
        if(svo.getUsePssPnAmt() != null && svo.getUsePssPnAmt().compareTo(BigDecimal.ZERO) > 0) {
            OrderPaySVO usePssPnorderPaySVO = new OrderPaySVO();
            usePssPnorderPaySVO.setCstId(orderMasterSVO.getCstId());//고객ID
            usePssPnorderPaySVO.setOrgOrdId(orderMasterSVO.getOrdId());//원주문ID
            usePssPnorderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_POINTMONEY);//결제수단관리ID 적립금
            usePssPnorderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_90);//결제상태코드 적립금결제는 90


            usePssPnorderPaySVO.setPgCoId("");//적립금 TODO 적립금은?
            usePssPnorderPaySVO.setPayMnsId("");//결제수단ID TODO 적립금은?
            usePssPnorderPaySVO.setPayMnsIdNm("적립금");//결제수단ID명 TODO 적립금은?
            usePssPnorderPaySVO.setPayMnsIdNo("");//결제수단ID번호  TODO 적립금은?
            usePssPnorderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//주문자

            usePssPnorderPaySVO.setIntfYn("N");//무이자여부
            usePssPnorderPaySVO.setClaimAmt(String.valueOf(svo.getUsePssPnAmt()));//청구금액
            usePssPnorderPaySVO.setPayiAmt(String.valueOf(svo.getUsePssPnAmt()));//입금금액
            usePssPnorderPaySVO.setRfnPssAmt(String.valueOf(svo.getUsePssPnAmt()));//환불가능금액
            usePssPnorderPaySVO.setParCnlPssYn("Y");//부분취소가능여부
            usePssPnorderPaySVO.setOldDataYn("N");//기존데이터여부
            usePssPnorderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
            usePssPnorderPaySVO.setInstprId(orderMasterSVO.getInstprId());
            usePssPnorderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());
            usePssPnorderPaySVO.setApvDtm(DateUtil.getToday("yyyyMMddHHmmss"));//승인일시

            // PAY_ID 채번.
            usePssPnorderPaySVO.setPayId(orderPayMapper.selectPayId());

            orderPayMapper.insertOrderPay(usePssPnorderPaySVO);

            //적립금 사용 처리
            OrderPointUseRVO orderPointUseRVO = new OrderPointUseRVO();
            orderPointUseRVO.setCstId(orderMasterSVO.getCstId());
            orderPointUseRVO.setPnHngClsfCd(CodeConstants.PN_HNG_CLSF_CD_200);// 사용
            orderPointUseRVO.setPnIadTpCd(CodeConstants.PN_IAD_TP_CD_200);//감소
            orderPointUseRVO.setExtintRvrtYn(CodeConstants.YN_N);
            orderPointUseRVO.setDlryYn(CodeConstants.YN_N);
            orderPointUseRVO.setUseAmt(svo.getUsePssPnAmt());
            orderPointUseRVO.setOrdId(orderMasterSVO.getOrdId());
            orderPointUseRVO.setPayId(usePssPnorderPaySVO.getPayId());
            orderPointUseRVO.setInstprId(orderMasterSVO.getInstprId());
            orderPointUseRVO.setMdfprId(orderMasterSVO.getMdfprId());
            orderPayMapper.insertOrderCstPointUse(orderPointUseRVO);

            //적립금 마스터 테이블 업데이트
            orderPayMapper.updateOrderCstPointUseM(orderPointUseRVO);

            //svo.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_POINTMONEY);

            if (CodeConstants.YN_Y.equals(svo.getOnlyPointYN())) {
            	orderMasterSVO.setOrderPaySVO(usePssPnorderPaySVO);
            }
        }
    }

    protected PayTransVO pgResultTrans(PayTransVO svo, OrderMasterSVO orderMasterSVO) throws RestException{

        OrderPaySVO orderPaySVO = new OrderPaySVO();
        orderPaySVO.setCstId(orderMasterSVO.getCstId());//고객ID
        orderPaySVO.setOrgOrdId(orderMasterSVO.getOrdId());//원주문ID
        orderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_20);//결제상태코드
        orderPaySVO.setPgCoId(svo.getPgCoId());//PG사ID
        if(StringUtils.isNotEmpty(svo.getOrgPayId())){
            orderPaySVO.setOrgPayId(svo.getOrgPayId());
        }

        LOG.debug("## pgResultTrans - PayTransVO : {}", svo.toString());
        LOG.debug("## pgResultTrans - OrderMasterSVO : {}", orderMasterSVO.toString());

        String kshopCardCode = defaultString(svo.getCrcCtlId());

        PayTransVO rvo = null;
        switch (svo.getPgCoId()){
            case PgConstants.PAY_PG_KCP :// todo KCP
                switch (svo.getPayMnsCtlId()){
                    case PgConstants.PAY_MNS_CTL_ID_CARD://카드
                    case PgConstants.PAY_MNS_CTL_ID_PAYCO: // PAYCO 추가 2021-11-25 by Andrew Kim
                    {
                        KcpPayCardTransRVO kcpPayCardTransRVO = kcpPayService.cardResultTrans((KcpPayTransSVO) svo);
                        orderLog.info("pgResultTrans custId : {}, cstIfyVal : {},  kcpPayCardTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), kcpPayCardTransRVO.toString());

                        if(PgConstants.PAY_MNS_CTL_ID_CARD.equals(svo.getPayMnsCtlId())) {
                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_CARD);//결제수단관리ID
                        } else if(PgConstants.PAY_MNS_CTL_ID_PAYCO.equals(svo.getPayMnsCtlId())) {
                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_PAYCO);
                        }

                        //TODO 2020-01-06 카드코드
                        String cardCode = kcpPayCardTransRVO.getCardCd();
                        if("CCAM".equals(cardCode)) {//롯데아멕스카드
                        	cardCode = "CCLO";
                        } else if("CCSG".equals(cardCode)) {//신세계한미
                        	cardCode = "CCCT";
                        //TODO KSHOPSR-2092 카드 결제 UI 개선 - 우리카드 추가 및 카드 결제 안내문구 개선
                        } else if("CCBC".equals(cardCode)) {//비씨카드
                        	if(CodeConstants.CARD_CODE_WR.equals(kshopCardCode)) {//우리카드
                        		cardCode = "CCPH";
                        	}
                        }

                        CardMasterRVO cardMasterRVO = this.getCardMaster(svo.getPgCoId(), cardCode);
                        orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId());//결제수단ID
                        orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm());//결제수단ID명

                        orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(kcpPayCardTransRVO.getCardNo()));//결제수단ID번호
                        orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                        orderPaySVO.setInttMms(kcpPayCardTransRVO.getQuota());
                        orderPaySVO.setIntfYn(StringUtils.defaultIfEmpty(kcpPayCardTransRVO.getNoinf(),"N"));//무이자여부
                        orderPaySVO.setApvNo(kcpPayCardTransRVO.getAppNo());//승인번호
                        orderPaySVO.setApvDtm(kcpPayCardTransRVO.getAppTime());//승인일시
                        orderPaySVO.setMid(svo.getMid());//MID    todo
                        orderPaySVO.setTrstIdVal(kcpPayCardTransRVO.getTno());//트랜잭션ID값
                        orderPaySVO.setClaimAmt(kcpPayCardTransRVO.getAmount());//청구금액
                        orderPaySVO.setPayiAmt(kcpPayCardTransRVO.getAmount()); //입금금액
                        orderPaySVO.setPayiDtm(kcpPayCardTransRVO.getAppTime()); // 입금일시
                        orderPaySVO.setRfnPssAmt(kcpPayCardTransRVO.getAmount());//청구금액
                        orderPaySVO.setParCnlPssYn(kcpPayCardTransRVO.getPartcancYn());//부분취소가능여부
                        orderPaySVO.setClaimDsnRt(StringUtils.defaultString(svo.getClaimDsnRt(),"0"));//청구 할인율
                        orderPaySVO.setOldDataYn("N");//기존데이터여부
                        if(CodeConstants.ORD_MDA_CD_WEB.equals(svo.getOrdMdaTpCd())) {
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                        }else {
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                        }
                        orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                        orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                        orderPaySVO.setResultCd(kcpPayCardTransRVO.getMresCd());
                        orderPaySVO.setResultMsg(kcpPayCardTransRVO.getMresMsg());
                        orderPaySVO.setRmk(kcpPayCardTransRVO.getMresMsg());

                        rvo = kcpPayCardTransRVO;
                        rvo.setTrstIdVal(kcpPayCardTransRVO.getTno());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                    }
                    break;
                    case PgConstants.PAY_MNS_CTL_ID_VBANK://무통장
                    {
                        orderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_10);//결제상태코드

                        KcpPayVbankTransRVO kcpPayVbankTransRVO = kcpPayService.vbankResultTrans((KcpPayTransSVO) svo);
                        orderLog.info("pgResultTrans custId : {}, cstIfyVal : {},  kcpPayVbankTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), kcpPayVbankTransRVO.toString());

                        orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_VBANK);//결제수단관리ID

                        BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(), kcpPayVbankTransRVO.getBankcode());
                        orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                        orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명

                        orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(kcpPayVbankTransRVO.getAccount()));//결제수단ID번호
                        orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                        orderPaySVO.setInttMms("0");
                        orderPaySVO.setMid(svo.getMid());//MID
                        orderPaySVO.setTrstIdVal(kcpPayVbankTransRVO.getTno());//트랜잭션ID값
                        orderPaySVO.setClaimAmt(kcpPayVbankTransRVO.getAmount());//청구금액
                        orderPaySVO.setRfnPssAmt(kcpPayVbankTransRVO.getAmount());//청구금액
                        orderPaySVO.setParCnlPssYn("N");
                        orderPaySVO.setIntfYn("N");
                        orderPaySVO.setPayiArrDate(kcpPayVbankTransRVO.getVaDate());
                        orderPaySVO.setOldDataYn("N");//기존데이터여부
                        if(CodeConstants.ORD_MDA_CD_WEB.equals(svo.getOrdMdaTpCd())) {
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                        }else {
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                        }
                        orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                        orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                        orderPaySVO.setResultCd(kcpPayVbankTransRVO.getMresCd());
                        orderPaySVO.setResultMsg(kcpPayVbankTransRVO.getMresMsg());
                        orderPaySVO.setRmk(kcpPayVbankTransRVO.getMresMsg());

                        rvo = kcpPayVbankTransRVO;
                        rvo.setTrstIdVal(kcpPayVbankTransRVO.getTno());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                    }
                    break;
                    case PgConstants.PAY_MNS_CTL_ID_CELLPHONE://휴대폰
                    {
                        KcpPayCellphoneTransRVO kcpPayCellphoneTransRVO = kcpPayService.cellphoneResultTrans((KcpPayTransSVO) svo);
                        orderLog.info("pgResultTrans custId : {}, cstIfyVal : {},  kcpPayCellphoneTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), kcpPayCellphoneTransRVO.toString());

                        orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_CELLPHONE);//결제수단관리ID

                        orderPaySVO.setPayMnsId("10");//결제수단ID TODO ??
                        orderPaySVO.setPayMnsIdNm("휴대폰");//결제수단ID명 TODO

                        orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(kcpPayCellphoneTransRVO.getMobileNo()));//결제수단ID번호
                        orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                        orderPaySVO.setApvDtm(kcpPayCellphoneTransRVO.getAppTime());//승인일시
                        orderPaySVO.setMid(svo.getMid());//MID
                        orderPaySVO.setTrstIdVal(kcpPayCellphoneTransRVO.getTno());//트랜잭션ID값
                        orderPaySVO.setClaimAmt(kcpPayCellphoneTransRVO.getAmount());//청구금액
                        orderPaySVO.setPayiAmt(kcpPayCellphoneTransRVO.getAmount()); //입금금액
                        orderPaySVO.setPayiDtm(kcpPayCellphoneTransRVO.getAppTime()); // 입금일시
                        orderPaySVO.setRfnPssAmt(kcpPayCellphoneTransRVO.getAmount());//청구금액
                        orderPaySVO.setParCnlPssYn("N");
                        orderPaySVO.setIntfYn("N");
                        orderPaySVO.setOldDataYn("N");//기존데이터여부
                        if(CodeConstants.ORD_MDA_CD_WEB.equals(svo.getOrdMdaTpCd())) {
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                        }else {
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                        }
                        orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                        orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                        orderPaySVO.setResultCd(kcpPayCellphoneTransRVO.getMresCd());
                        orderPaySVO.setResultMsg(kcpPayCellphoneTransRVO.getMresMsg());
                        orderPaySVO.setRmk(kcpPayCellphoneTransRVO.getMresMsg());

                        rvo = kcpPayCellphoneTransRVO;
                        rvo.setTrstIdVal(kcpPayCellphoneTransRVO.getTno());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                    }
                    break;
                    case PgConstants.PAY_MNS_CTL_ID_BANK://실시간이체
                    {
                        KcpPayBankTransRVO kcpPayBankTransRVO = kcpPayService.bankResultTrans((KcpPayTransSVO) svo);
                        orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  kcpPayCellphoneTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), kcpPayBankTransRVO.toString());

                        orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_BANK);//결제수단관리ID

                        BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(),kcpPayBankTransRVO.getBankCode());
                        orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                        orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명

//                            orderPaySVO.setPayMnsIdNo(kcpPayBankTransRVO.getAccount());//결제수단ID번호
                        orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                        orderPaySVO.setApvDtm(kcpPayBankTransRVO.getAppTime());//승인일시
                        orderPaySVO.setMid(svo.getMid());//MID
                        orderPaySVO.setTrstIdVal(kcpPayBankTransRVO.getTno());//트랜잭션ID값
                        orderPaySVO.setClaimAmt(kcpPayBankTransRVO.getAmount());//청구금액
                        orderPaySVO.setPayiAmt(kcpPayBankTransRVO.getAmount()); //입금금액
                        orderPaySVO.setPayiDtm(kcpPayBankTransRVO.getAppTime()); // 입금일시
                        orderPaySVO.setRfnPssAmt(kcpPayBankTransRVO.getAmount());//청구금액
                        orderPaySVO.setParCnlPssYn("N");
                        orderPaySVO.setIntfYn("N");
                        orderPaySVO.setOldDataYn("N");//기존데이터여부
                        if(CodeConstants.ORD_MDA_CD_WEB.equals(svo.getOrdMdaTpCd())) {
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                        }else {
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                        }
                        orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                        orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                        orderPaySVO.setResultCd(kcpPayBankTransRVO.getMresCd());
                        orderPaySVO.setResultMsg(kcpPayBankTransRVO.getMresMsg());
                        orderPaySVO.setRmk(kcpPayBankTransRVO.getMresMsg());

                        rvo = kcpPayBankTransRVO;
                        rvo.setTrstIdVal(kcpPayBankTransRVO.getTno());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                    }
                    break;
                    default:
                        orderLog.info("pgResultTrans PAY_PG_KCP custId : {},  cstIfyVal : {}, 결제 수단이 없네요.",svo.getCstId(), svo.getCstIfyVal());
                        throw new RestException(HttpStatus.NOT_FOUND.toString(), "결제 수단이 없네요.");
                }
                break;
            case PgConstants.PAY_PG_SMILEPAY : //todo SMILEPAY
                switch (svo.getPayMnsCtlId()){
                    case PgConstants.PAY_MNS_CTL_ID_CARD://카드
                    {
                    	String cardCode = "";

                        if(svo instanceof SmilePayCardTransECSVO) { //EC
                            SmilePayCardTransECSVO smilePayCardTransECSVO= (SmilePayCardTransECSVO) svo;
                            SmilePayCardTransECRVO smilePayCardTransECRVO = smilePayService.cardECResultTrans((SmilePayCardTransECSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  smilePayCardTransECRVO : {}",svo.getCstId(), smilePayCardTransECRVO.toString());

                            // 2020-01-13 스마트로에서 카드코드가 37로 들어올 경우 국민(체크카드)로 변경 처리 추가 by Andrew Kim
                            cardCode = smilePayCardTransECRVO.getAppCardCode();

                            if("37".equals(cardCode)) {
                            	//cardCode = "02";
                            	smilePayCardTransECRVO.setAppCardCode("02");
                            //TODO KSHOPSR-2092 카드 결제 UI 개선 - 우리카드 추가 및 카드 결제 안내문구 개선
                            } else if("01".equals(cardCode)) {//비씨카드
                            	if(CodeConstants.CARD_CODE_WR.equals(kshopCardCode)) {//우리카드
                            		smilePayCardTransECRVO.setAppCardCode("15");
                            	}
                            }

                            CardMasterSVO cardMasterSVO = new CardMasterSVO();
                            cardMasterSVO.setPgCoid(svo.getPgCoId());
                            cardMasterSVO.setPgCoCardCoCdVal(smilePayCardTransECRVO.getAppCardCode());
                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_CARD);//결제수단관리ID

                            CardMasterRVO cardMasterRVO = this.getCardMaster(svo.getPgCoId(), smilePayCardTransECRVO.getAppCardCode());
                            orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(smilePayCardTransECRVO.getCardNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                            orderPaySVO.setInttMms(smilePayCardTransECSVO.getCardQuota());
                            orderPaySVO.setIntfYn("2".equals(smilePayCardTransECSVO.getCardInterest()) ? "Y":"N");//무이자여부
                            orderPaySVO.setApvNo(smilePayCardTransECRVO.getAuthCode());//승인번호
                            orderPaySVO.setApvDtm("20"+smilePayCardTransECRVO.getAuthDate());//승인일시
                            orderPaySVO.setMid(svo.getMid());//MID    todo
                            orderPaySVO.setTrstIdVal(smilePayCardTransECRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(smilePayCardTransECRVO.getAmt());//청구금액
                            orderPaySVO.setPayiAmt(smilePayCardTransECRVO.getAmt()); //입금금액
                            orderPaySVO.setPayiDtm("20"+smilePayCardTransECRVO.getAuthDate()); // 입금일시
                            orderPaySVO.setRfnPssAmt(smilePayCardTransECRVO.getAmt());//청구금액
                            orderPaySVO.setParCnlPssYn("Y");//부분취소가능여부
                            orderPaySVO.setClaimDsnRt(StringUtils.defaultString(svo.getClaimDsnRt(),"0"));//청구 할인율
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(smilePayCardTransECRVO.getResultCode());
                            orderPaySVO.setResultMsg(smilePayCardTransECRVO.getResultMsg());
                            orderPaySVO.setRmk(smilePayCardTransECRVO.getResultMsg());

                            rvo = smilePayCardTransECRVO;
                            rvo.setTrstIdVal(smilePayCardTransECRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim

                        }else if(svo instanceof SmilePayCardTransMCSVO) { //MC
                            SmilePayCardTransMCSVO smilePayCardTransMCSVO= (SmilePayCardTransMCSVO) svo;
                            SmilePayCardTransMCRVO smilePayCardTransMCRVO = smilePayService.cardMCResultTrans((SmilePayCardTransMCSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  smilePayCardTransMCRVO : {}",svo.getCstId(), svo.getCstIfyVal(), smilePayCardTransMCRVO.toString());

                            // 2020-01-13 스마트로에서 카드사 코드 37로 인입될 경우 국민(체크카드)로 변경 처리 추가 by Andrew Kim
                            cardCode = smilePayCardTransMCRVO.getCardCode();

                            if("37".equals(cardCode)) {
                            	smilePayCardTransMCRVO.setCardCode("02");
                            //TODO KSHOPSR-2092 카드 결제 UI 개선 - 우리카드 추가 및 카드 결제 안내문구 개선
                            } else if("01".equals(cardCode)) {//비씨카드
                            	if(CodeConstants.CARD_CODE_WR.equals(kshopCardCode)) {//우리카드
                            		smilePayCardTransMCRVO.setCardCode("15");
                            	}
                            }

                            CardMasterSVO cardMasterSVO = new CardMasterSVO();
                            cardMasterSVO.setPgCoid(svo.getPgCoId());
                            cardMasterSVO.setPgCoCardCoCdVal(smilePayCardTransMCRVO.getCardCode());
                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_CARD);//결제수단관리ID

                            CardMasterRVO cardMasterRVO = this.getCardMaster(svo.getPgCoId(), smilePayCardTransMCRVO.getCardCode());
                            orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(smilePayCardTransMCRVO.getCardNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                            orderPaySVO.setInttMms(smilePayCardTransMCSVO.getCardQuota());
                            orderPaySVO.setIntfYn("2".equals(smilePayCardTransMCSVO.getCardInterest()) ? "Y":"N");//무이자여부
                            orderPaySVO.setApvNo(smilePayCardTransMCRVO.getAuthCode());//승인번호
                            orderPaySVO.setApvDtm("20"+smilePayCardTransMCRVO.getAuthDate());//승인일시
                            orderPaySVO.setMid(svo.getMid());//MID    todo
                            orderPaySVO.setTrstIdVal(smilePayCardTransMCRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(smilePayCardTransMCRVO.getAmt());//청구금액
                            orderPaySVO.setPayiAmt(smilePayCardTransMCRVO.getAmt()); //입금금액
                            orderPaySVO.setPayiDtm("20"+smilePayCardTransMCRVO.getAuthDate()); // 입금일시
                            orderPaySVO.setRfnPssAmt(smilePayCardTransMCRVO.getAmt());//청구금액
                            orderPaySVO.setParCnlPssYn("Y");//부분취소가능여부
                            orderPaySVO.setClaimDsnRt(StringUtils.defaultString(svo.getClaimDsnRt(),"0"));//청구 할인율
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(smilePayCardTransMCRVO.getResultCode());
                            orderPaySVO.setResultMsg(smilePayCardTransMCRVO.getResultMsg());
                            orderPaySVO.setRmk(smilePayCardTransMCRVO.getResultMsg());

                            rvo = smilePayCardTransMCRVO;
                            rvo.setTrstIdVal(smilePayCardTransMCRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }

                    }
                    break;
                    case PgConstants.PAY_MNS_CTL_ID_VBANK: //현금(무통장)
                    {
                        orderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_10);//결제상태코드

                        if(svo instanceof SmilePayVbankTransECSVO) { //EC
                            SmilePayVbankTransECRVO smilePayVbankTransECRVO = smilePayService.vbankECResultTrans((SmilePayVbankTransECSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  smilePayVbankTransECRVO : {}",svo.getCstId(), svo.getCstIfyVal(), smilePayVbankTransECRVO.toString());

                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_VBANK);//결제수단관리ID

                            BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(),smilePayVbankTransECRVO.getVbankBankCode());

                            orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명
                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(smilePayVbankTransECRVO.getVbankNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                            orderPaySVO.setInttMms("0");
                            orderPaySVO.setApvNo(smilePayVbankTransECRVO.getAuthCode());//승인번호
                            orderPaySVO.setMid(svo.getMid());//MID    todo
                            orderPaySVO.setTrstIdVal(smilePayVbankTransECRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(smilePayVbankTransECRVO.getAmt());//청구금액
                            orderPaySVO.setRfnPssAmt(smilePayVbankTransECRVO.getAmt());//청구금액
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setPayiArrDate(smilePayVbankTransECRVO.getVbankExpDate());
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(smilePayVbankTransECRVO.getResultCode());
                            orderPaySVO.setResultMsg(smilePayVbankTransECRVO.getResultMsg());
                            orderPaySVO.setRmk(smilePayVbankTransECRVO.getResultMsg());

                            rvo = smilePayVbankTransECRVO;
                            rvo.setTrstIdVal(smilePayVbankTransECRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }else if(svo instanceof SmilePayVbankTransMCSVO) {
                            SmilePayVbankTransMCRVO smilePayVbankTransMCRVO = smilePayService.vbankMCResultTrans((SmilePayVbankTransMCSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  smilePayVbankTransMCRVO : {}",svo.getCstId(), svo.getCstIfyVal(), smilePayVbankTransMCRVO.toString());

                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_VBANK);//결제수단관리ID

                            BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(),smilePayVbankTransMCRVO.getVbankBankCode());
                            orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(smilePayVbankTransMCRVO.getVbankNum()));//무통장계좌
                            orderPaySVO.setPayMnsIdNm(smilePayVbankTransMCRVO.getVbankBankName()); //무통장입금은행
                            orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                            orderPaySVO.setInttMms("0");
                            orderPaySVO.setApvNo(smilePayVbankTransMCRVO.getAuthCode());//승인번호
                            orderPaySVO.setMid(svo.getMid());//MID    todo
                            orderPaySVO.setTrstIdVal(smilePayVbankTransMCRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(smilePayVbankTransMCRVO.getAmt());//청구금액
                            orderPaySVO.setRfnPssAmt(smilePayVbankTransMCRVO.getAmt());//청구금액
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setPayiArrDate(smilePayVbankTransMCRVO.getVbankExpDate());
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(smilePayVbankTransMCRVO.getResultCode());
                            orderPaySVO.setResultMsg(smilePayVbankTransMCRVO.getResultMsg());
                            orderPaySVO.setRmk(smilePayVbankTransMCRVO.getResultMsg());

                            rvo = smilePayVbankTransMCRVO;
                            rvo.setTrstIdVal(smilePayVbankTransMCRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }

                    }
                    break;
                    case PgConstants.PAY_MNS_CTL_ID_CELLPHONE://휴대폰
                    {
                        if(svo instanceof SmilePayCellphoneTransECSVO) {
                            SmilePayCellphoneTransECRVO smilePayCellphoneTransECRVO = smilePayService.cellphoneECResultTrans((SmilePayCellphoneTransECSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  smilePayCellphoneTransECRVO : {}",svo.getCstId(), svo.getCstIfyVal(), smilePayCellphoneTransECRVO.toString());

                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_CELLPHONE);//결제수단관리ID

                            orderPaySVO.setPayMnsId("10");//결제수단ID TODO ??
                            orderPaySVO.setPayMnsIdNm("휴대폰");//결제수단ID명 TODO

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(smilePayCellphoneTransECRVO.getCpNo()));//결제수단ID번호
                            orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                            orderPaySVO.setApvNo(smilePayCellphoneTransECRVO.getAuthCode());//승인번호
                            orderPaySVO.setApvDtm("20"+smilePayCellphoneTransECRVO.getAuthDate());//승인일시
                            orderPaySVO.setMid(svo.getMid());//MID    todo
                            orderPaySVO.setTrstIdVal(smilePayCellphoneTransECRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(smilePayCellphoneTransECRVO.getAmt());//청구금액
                            orderPaySVO.setPayiAmt(smilePayCellphoneTransECRVO.getAmt()); //입금금액
                            orderPaySVO.setPayiDtm("20"+smilePayCellphoneTransECRVO.getAuthDate()); // 입금일시
                            orderPaySVO.setRfnPssAmt(smilePayCellphoneTransECRVO.getAmt());//청구금액
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(smilePayCellphoneTransECRVO.getResultCode());
                            orderPaySVO.setResultMsg(smilePayCellphoneTransECRVO.getResultMsg());
                            orderPaySVO.setRmk(smilePayCellphoneTransECRVO.getResultMsg());

                            rvo = smilePayCellphoneTransECRVO;
                            rvo.setTrstIdVal(smilePayCellphoneTransECRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }else if (svo instanceof SmilePayCellphoneTransMCSVO) {
                            SmilePayCellphoneTransMCRVO smilePayCellphoneTransMCRVO = smilePayService.cellphoneMCResultTrans((SmilePayCellphoneTransMCSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  smilePayCellphoneTransMCRVO : {}",svo.getCstId(), svo.getCstIfyVal(), smilePayCellphoneTransMCRVO.toString());

                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_CELLPHONE);//결제수단관리ID

                            orderPaySVO.setPayMnsId("10");//결제수단ID TODO ??
                            orderPaySVO.setPayMnsIdNm("휴대폰");//결제수단ID명 TODO

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(smilePayCellphoneTransMCRVO.getCpNo()));//결제수단ID번호
                            orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                            orderPaySVO.setApvNo(smilePayCellphoneTransMCRVO.getAuthCode());//승인번호
                            orderPaySVO.setApvDtm("20"+smilePayCellphoneTransMCRVO.getAuthDate());//승인일시
                            orderPaySVO.setMid(svo.getMid());//MID    todo
                            orderPaySVO.setTrstIdVal(smilePayCellphoneTransMCRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(smilePayCellphoneTransMCRVO.getAmt());//청구금액
                            orderPaySVO.setPayiAmt(smilePayCellphoneTransMCRVO.getAmt()); //입금금액
                            orderPaySVO.setPayiDtm("20"+smilePayCellphoneTransMCRVO.getAuthDate()); // 입금일시
                            orderPaySVO.setRfnPssAmt(smilePayCellphoneTransMCRVO.getAmt());//청구금액
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(smilePayCellphoneTransMCRVO.getResultCode());
                            orderPaySVO.setResultMsg(smilePayCellphoneTransMCRVO.getResultMsg());
                            orderPaySVO.setRmk(smilePayCellphoneTransMCRVO.getResultMsg());

                            rvo = smilePayCellphoneTransMCRVO;
                            rvo.setTrstIdVal(smilePayCellphoneTransMCRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }

                    }
                    break;
                    case PgConstants.PAY_MNS_CTL_ID_BANK://실시간이체
                    {
                        if(svo instanceof SmilePayBankTransECSVO) {
                            SmilePayBankTransECRVO smilePayBankTransECRVO = smilePayService.bankECResultTrans((SmilePayBankTransECSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  smilePayBankTransECRVO : {}",svo.getCstId(), svo.getCstIfyVal(), smilePayBankTransECRVO.toString());

                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_BANK);//결제수단관리ID

                            if(StringUtils.isNotEmpty(smilePayBankTransECRVO.getBankCode())) {
                                BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(), smilePayBankTransECRVO.getBankCode());
                                orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                                orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명
                            }

                            orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                            orderPaySVO.setApvNo(smilePayBankTransECRVO.getAuthCode());//승인번호
                            orderPaySVO.setApvDtm("20"+smilePayBankTransECRVO.getAuthDate());//승인일시
                            orderPaySVO.setMid(svo.getMid());//MID    todo
                            orderPaySVO.setTrstIdVal(smilePayBankTransECRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(smilePayBankTransECRVO.getAmt());//청구금액
                            orderPaySVO.setPayiAmt(smilePayBankTransECRVO.getAmt()); //입금금액
                            orderPaySVO.setPayiDtm("20"+smilePayBankTransECRVO.getAuthDate()); // 입금일시
                            orderPaySVO.setRfnPssAmt(smilePayBankTransECRVO.getAmt());//청구금액
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(smilePayBankTransECRVO.getResultCode());
                            orderPaySVO.setResultMsg(smilePayBankTransECRVO.getResultMsg());
                            orderPaySVO.setRmk(smilePayBankTransECRVO.getResultMsg());

                            rvo = smilePayBankTransECRVO;
                            rvo.setTrstIdVal(smilePayBankTransECRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }else if(svo instanceof SmilePayBankTransMCSVO) {
                            SmilePayBankTransMCRVO smilePayBankTransMCRVO = smilePayService.bankMCResultTrans((SmilePayBankTransMCSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  smilePayBankTransMCRVO : {}",svo.getCstId(), svo.getCstIfyVal(), smilePayBankTransMCRVO.toString());

                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_BANK);//결제수단관리ID

                            BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(),smilePayBankTransMCRVO.getBankCode());
                            orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명

                            orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                            orderPaySVO.setApvNo(smilePayBankTransMCRVO.getAuthCode());//승인번호
                            orderPaySVO.setApvDtm("20"+smilePayBankTransMCRVO.getAuthDate());//승인일시
                            orderPaySVO.setMid(svo.getMid());//MID    todo
                            orderPaySVO.setTrstIdVal(smilePayBankTransMCRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(smilePayBankTransMCRVO.getAmt());//청구금액
                            orderPaySVO.setPayiAmt(smilePayBankTransMCRVO.getAmt()); //입금금액
                            orderPaySVO.setPayiDtm("20"+smilePayBankTransMCRVO.getAuthDate()); // 입금일시
                            orderPaySVO.setRfnPssAmt(smilePayBankTransMCRVO.getAmt());//청구금액
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(smilePayBankTransMCRVO.getResultCode());
                            orderPaySVO.setResultMsg(smilePayBankTransMCRVO.getResultMsg());
                            orderPaySVO.setRmk(smilePayBankTransMCRVO.getResultMsg());

                            rvo = smilePayBankTransMCRVO;
                            rvo.setTrstIdVal(smilePayBankTransMCRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }

                    }
                    break;
                    default:
                        orderLog.info("pgResultTrans PAY_PG_SMILEPAY custId : {},  cstIfyVal : {}, 결제 수단이 없네요.",svo.getCstId(), svo.getCstIfyVal());
                        throw new RestException(HttpStatus.NOT_FOUND.toString(), "결제 수단이 없네요.");
                }
                break;
            case PgConstants.PAY_PG_NAVERPAY :  //네이버 페이
            	NaverPayDetailTransRVO naverPayTransRVO = naverPayService.resultTrans((NaverPayTransSVO) svo);

            	// 네이버페이 승인완료후 전송받은 결제금액이 가맹점의 상품금액과 일치하는지 확인
            	if (naverPayTransRVO.isPayState()) {
            		LOG.info("가맹점 결제금액:{}, 네이버페이 결제금액:{}",svo.getRlTotalOrdAmt(),naverPayTransRVO.getTotalPayAmount());

            		if (svo.getRlTotalOrdAmt().compareTo(naverPayTransRVO.getTotalPayAmount()) != 0) {
            			LOG.error("네이버페이 승인완료후 전달받은 결제금액과 가맹점의 결제금액 불일치 >>>>>>> 가맹점 결제금액 : {}, 네이버페이 전달받은 결제금액:{}", svo.getRlTotalOrdAmt(),naverPayTransRVO.getTotalPayAmount());
            			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "결제금액 오류입니다.");
            		}
            	}

            	LOG.info("네이버페이 결과값>>>>:{}", naverPayTransRVO.toString());
            	orderPaySVO.setPayMnsCtlId(svo.getPayMnsCtlId());
            	orderPaySVO.setNaverpayPrimaryPayMeans(StringUtils.isBlank(naverPayTransRVO.getPrimaryPayMeans()) ? "" : naverPayTransRVO.getPrimaryPayMeans());

            	if ("CARD".equals(naverPayTransRVO.getPrimaryPayMeans())) { //카드
            		CardMasterRVO cardMasterRVO = this.getCardMaster(svo.getPgCoId(), naverPayTransRVO.getCardCorpCode());

            		orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(naverPayTransRVO.getCardNo())); //카드번호
            		orderPaySVO.setInttMms(naverPayTransRVO.getCardInstCount());
                    orderPaySVO.setIntfYn("N");//무이자여부
                    orderPaySVO.setParCnlPssYn("Y");//부분취소가능여부

                    orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId()); // 카드코드
                	orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm()); // 카드코드명

                	orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                	orderPaySVO.setApvNo(naverPayTransRVO.getCardAuthNo());//승인번호

                } else if ("BANK".equals(naverPayTransRVO.getPrimaryPayMeans())){ // BANK : 계좌이체
                	BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(),naverPayTransRVO.getBankCorpCode());

            		orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(naverPayTransRVO.getBankAccountNo())); //계좌번호
            		orderPaySVO.setInttMms("0");
                    orderPaySVO.setIntfYn("N");//무이자여부
                    orderPaySVO.setParCnlPssYn("N");//부분취소가능여부

                    orderPaySVO.setPayMnsId(bankMasterRVO.getBnId()); // 은행코드
                	orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm()); // 은행코드명

                	orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                	orderPaySVO.setApvNo(naverPayTransRVO.getCardAuthNo());//승인번호
                } else { //only 네이버페이 포인트
                	orderPaySVO.setInttMms("0");
                    orderPaySVO.setIntfYn("N");//무이자여부
                    orderPaySVO.setParCnlPssYn("N");//부분취소가능여부
                }

            	orderPaySVO.setApvDtm(naverPayTransRVO.getTradeConfirmYmdt());//승인일시
            	orderPaySVO.setTrstIdVal(naverPayTransRVO.getPaymentId());//트랜잭션ID값
                orderPaySVO.setClaimAmt(naverPayTransRVO.getTotalPayAmount().toString());//총 결제금액
                orderPaySVO.setPayiAmt(naverPayTransRVO.getTotalPayAmount().toString()); //입금금액
                orderPaySVO.setPayiDtm(naverPayTransRVO.getTradeConfirmYmdt()); // 입금일시
                orderPaySVO.setRfnPssAmt(naverPayTransRVO.getTotalPayAmount().toString());//청구금액
                orderPaySVO.setPayPointAmt(naverPayTransRVO.getNpointPayAmount()); //네이버포인트금액
                orderPaySVO.setNaverPayAmt(naverPayTransRVO.getPrimaryPayAmount()); //주 결제 수단 금액(총 결제금액 - 네이버페이 포인트금액)

                orderPaySVO.setClaimDsnRt(StringUtils.defaultString(svo.getClaimDsnRt(),"0"));//청구 할인율
                orderPaySVO.setOldDataYn("N");//기존데이터여부
                if(CodeConstants.ORD_MDA_CD_WEB.equals(svo.getOrdMdaTpCd())) {
                    orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                }else {
                    orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                }
                orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                orderPaySVO.setResultCd(naverPayTransRVO.getResultCode());
                orderPaySVO.setResultMsg(naverPayTransRVO.getPayMessage());
                orderPaySVO.setRmk(naverPayTransRVO.getPayMessage());

                rvo = naverPayTransRVO;
                // KSHOPSR-10923 네이버페이 수수료 이슈 대응 -> ORD_NAVERPAY_L.PG_LOG_NO 먼저 채번하여 ORD_ORD_PAY_D.CARD_LOG_NO 저장
                orderPaySVO.setCardLogNo(pgLogMapper.selectNaverPgLogNo());
                
                rvo.setTrstIdVal(naverPayTransRVO.getPaymentId());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim

            	break;
            case PgConstants.PAY_PG_KICC:
                //kicc
                orderPaySVO.setPayMnsCtlId(svo.getPayMnsCtlId());//결제수단관리ID

                if(PgConstants.PAY_MNS_CTL_ID_CARD.equals(svo.getPayMnsCtlId())
                        || PgConstants.PAY_MNS_CTL_ID_SAMSUNG.equals(svo.getPayMnsCtlId())) {

                    KiccCardTransSVO kiccSvo = (KiccCardTransSVO) svo;
                    // 상품명 세팅
                    kiccSvo.getDirectOrderInfo().setGoodsName(getKiccGoodsName(orderMasterSVO));
                    // 고객연락처 세팅
                    if(!orderMasterSVO.getNonCstPhoneNo().isEmpty()){
                        kiccSvo.getDirectOrderInfo().setCustomerContactNo1(orderMasterSVO.getNonCstPhoneNo());
                    }

                    KiccAprvTransRVO kiccAprvTransRVO = kiccPayService.cardResultTrans(kiccSvo);
                    LOG.info("KICC CARD 승인 REUQEST 결과 : {}", kiccAprvTransRVO);
                    kiccAprvTransRVO.setPayState(false);
                    kiccAprvTransRVO.setPayMessage(kiccAprvTransRVO.getResMsg());
                    if (kiccAprvTransRVO.getResCd().equals("0000")) {
                        orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  kiccAprvTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), kiccAprvTransRVO.toString());
                        orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(kiccAprvTransRVO.getCardNo()));//결제수단ID 번호
                        if(PgConstants.PAY_MNS_CTL_ID_CARD.equals(svo.getPayMnsCtlId())) {
                            CardMasterRVO cardMasterRVO = this.getCardMaster(svo.getPgCoId(), ((KiccCardTransSVO) svo).getDirectCardInfo().getCardCd());
                            orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm());//결제수단ID명
                            boolean isDefault = StringUtils.isEmpty(kiccAprvTransRVO.getFreeInstallmentTypeCode());
                            orderPaySVO.setIntfYn(isDefault?"N":"Y"); // 무이자여부
                            if("00".equals(kiccAprvTransRVO.getFreeInstallmentTypeCode())) {
                                /* 00: 일반 할부 , 02: 무이자 할부 */
                                orderPaySVO.setIntfYn("N");
                            }
                            orderPaySVO.setParCnlPssYn("Y");
                        } else {
                            orderPaySVO.setPayMnsId("32");//결제수단ID
                            orderPaySVO.setPayMnsIdNm("삼성페이");//결제수단ID명
                            boolean isDefault = StringUtils.isEmpty(kiccAprvTransRVO.getFreeInstallmentTypeCode());
                            orderPaySVO.setIntfYn(isDefault?"N":"Y"); // 무이자여부
                            if("00".equals(kiccAprvTransRVO.getFreeInstallmentTypeCode())) {
                                /* 00: 일반 할부 , 02: 무이자 할부 */
                                orderPaySVO.setIntfYn("N");
                            }
                            orderPaySVO.setParCnlPssYn(StringUtils.isNotEmpty(kiccAprvTransRVO.getPartCancelUsed())?kiccAprvTransRVO.getPartCancelUsed():"N"); // 부분취소 여부 없을 경우 N Default
                        }
                        orderPaySVO.setInttMms(kiccAprvTransRVO.getInstallmentMonth()); // 할부개월
                        orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                        orderPaySVO.setMid(((KiccCardTransSVO) svo).getMid());//MID
                        orderPaySVO.setClaimDsnRt(StringUtils.defaultString(svo.getClaimDsnRt(), "0"));//청구 할인율
                        orderPaySVO.setOldDataYn("N");//기존데이터여부
                        orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                        orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                        orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());
                        orderPaySVO.setTrstIdVal(kiccAprvTransRVO.getPgCno());
                        orderPaySVO.setClaimAmt(kiccAprvTransRVO.getAmount().toString());//청구금액
                        orderPaySVO.setRfnPssAmt(kiccAprvTransRVO.getAmount().toString());//청구금액
                        orderPaySVO.setPayiAmt(kiccAprvTransRVO.getAmount().toString());//입금금액
                        orderPaySVO.setPayiDtm(kiccAprvTransRVO.getTransactionDate()); // 입금일시
                        orderPaySVO.setApvNo(kiccAprvTransRVO.getApprovalNo());//결제 수단의 승인번호 *
                        orderPaySVO.setApvDtm(kiccAprvTransRVO.getTransactionDate());//승인일시
                        orderPaySVO.setResultCd(kiccAprvTransRVO.getResCd());
                        orderPaySVO.setResultMsg(kiccAprvTransRVO.getResMsg());
                        orderPaySVO.setRmk(kiccAprvTransRVO.getResMsg());
                        kiccAprvTransRVO.setPayState(true);
                    }
                    rvo = kiccAprvTransRVO;
                    rvo.setTrstIdVal(kiccAprvTransRVO.getPgCno());
                } else if(PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(svo.getPayMnsCtlId())) {
                    KiccCommonAprvTransRVO kiccCommonAprvTransRVO = kiccPayService.mobResultTrans((KiccCommonAprvTransSVO) svo);
                    orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  iniPayCardTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), kiccCommonAprvTransRVO.toString());
                    kiccCommonAprvTransRVO.setPayState(false);
                    kiccCommonAprvTransRVO.setPayMessage(kiccCommonAprvTransRVO.getResMsg());
                    LOG.info("KICC 휴대폰 승인 REUQEST 결과 : {}", kiccCommonAprvTransRVO);
                    if (kiccCommonAprvTransRVO.getResCd().equals("0000")) {
                        orderPaySVO.setMid(((KiccCommonAprvTransSVO) svo).getMid());//MID
                        orderPaySVO.setPayMnsId("10");//결제수단ID
                        orderPaySVO.setPayMnsIdNm("휴대폰");//결제수단ID명

                        orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(kiccCommonAprvTransRVO.getPaymentInfo().getMobInfo().getMobileNo()));//결제수단ID번호
                        orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                        orderPaySVO.setInttMms("0");
                        orderPaySVO.setApvNo(kiccCommonAprvTransRVO.getPgCno());//승인번호
                        orderPaySVO.setApvDtm(kiccCommonAprvTransRVO.getTransactionDate());//승인일자
                        orderPaySVO.setTrstIdVal(kiccCommonAprvTransRVO.getPgCno());//트랜잭션ID값
                        orderPaySVO.setClaimAmt(kiccCommonAprvTransRVO.getAmount().toString());//청구금액
                        orderPaySVO.setRfnPssAmt(kiccCommonAprvTransRVO.getAmount().toString());//청구금액
                        orderPaySVO.setPayiAmt(kiccCommonAprvTransRVO.getAmount().toString());//입금금액
                        orderPaySVO.setPayiArrDate(kiccCommonAprvTransRVO.getTransactionDate());
                        orderPaySVO.setParCnlPssYn("N");
                        orderPaySVO.setIntfYn("N");
                        orderPaySVO.setOldDataYn("N");//기존데이터여부
                        orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                        orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                        orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                        orderPaySVO.setResultCd(kiccCommonAprvTransRVO.getResCd());
                        orderPaySVO.setResultMsg(kiccCommonAprvTransRVO.getResMsg());
                        orderPaySVO.setRmk(kiccCommonAprvTransRVO.getResMsg());
                        kiccCommonAprvTransRVO.setPayState(true);

                    }

                    rvo = kiccCommonAprvTransRVO;
                    rvo.setTrstIdVal(kiccCommonAprvTransRVO.getPgCno());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                } else if(PgConstants.PAY_MNS_CTL_ID_KAKAO.equals(svo.getPayMnsCtlId())
                        || PgConstants.PAY_MNS_CTL_ID_PAYCO.equals(svo.getPayMnsCtlId())) {
                    KiccSPayTransSVO kiccSPayTransSVO = (KiccSPayTransSVO) svo;
                    // 상품명 세팅
                    kiccSPayTransSVO.getDirectOrderInfo().setGoodsName(getKiccGoodsName(orderMasterSVO));
                    // 고객연락처 세팅
                    if(!orderMasterSVO.getNonCstPhoneNo().isEmpty()){
                        kiccSPayTransSVO.getDirectOrderInfo().setCustomerContactNo1(orderMasterSVO.getNonCstPhoneNo());
                    }
                    KiccAprvTransRVO kiccAprvTransRVO = kiccPayService.sPayResultTrans(kiccSPayTransSVO);
                    kiccAprvTransRVO.setPayState(false);
                    String msg = null;
                    if (StringUtils.isNotEmpty(kiccAprvTransRVO.getResMsg())){
                        List<String> msgList = Arrays.asList(kiccAprvTransRVO.getResMsg().split("]"));
                        msg = msgList.size()>1 ? msgList.get(msgList.size()-1) :msgList.get(0);
                        msg = msg.replace("[","");
                    }
                    kiccAprvTransRVO.setPayMessage(msg);
                    LOG.info("KICC 간편결제 sPayResult 결과 : {}", kiccAprvTransRVO);
                    if (kiccAprvTransRVO.getResCd().equals("0000")) {

                        orderPaySVO.setMid(((KiccSPayTransSVO) svo).getMid());//MID
                        orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                        orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                        orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());
                        if(!StringUtils.isEmpty(kiccAprvTransRVO.getCardNo())) {
                            /* 카드 결제*/
                            CardMasterRVO cardMasterRVO = this.getCardMaster(svo.getPgCoId(), kiccAprvTransRVO.getAcquirerCode());
                            orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm());//결제수단ID명
                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(kiccAprvTransRVO.getCardNo()));

                            if((PgConstants.PAY_MNS_CTL_ID_KAKAO.equals(svo.getPayMnsCtlId()))) {
                                svo.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_KAKAO);
                                orderPaySVO.setParCnlPssYn("Y");
                            } else {
                                svo.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_PAYCO);
                            }
                        }else {
                            if((PgConstants.PAY_MNS_CTL_ID_KAKAO.equals(svo.getPayMnsCtlId()))) {
                                svo.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK);
                            } else {
                                svo.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK);
                            }
                        }
                        if((PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK.equals(svo.getPayMnsCtlId()))) {
                            BigDecimal multiPntAmount = StringUtils.isEmpty(kiccAprvTransRVO.getMultiPntAmount())?BigDecimal.ZERO : new BigDecimal(kiccAprvTransRVO.getMultiPntAmount());
                            BigDecimal multiCponAmount = StringUtils.isEmpty(kiccAprvTransRVO.getMultiCponAmount())?BigDecimal.ZERO : new BigDecimal(kiccAprvTransRVO.getMultiCponAmount());
                            orderPaySVO.setNotCashClsfPointAmt(multiPntAmount.add(multiCponAmount));
                            orderPaySVO.setCashRcpAmt(BigDecimal.ZERO); // 총승인금액 - 비현금유형포인트금액 -> 0원으로 정책 변경 by mjseo
                            orderPaySVO.setParCnlPssYn("Y");
                        } else if((PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK.equals(svo.getPayMnsCtlId()))){
                            // 현금 영수증 대상 금액만 확인
                            BigDecimal cashAmount = StringUtils.isEmpty(kiccAprvTransRVO.getCashAmount())?BigDecimal.ZERO : new BigDecimal(kiccAprvTransRVO.getCashAmount());
                            orderPaySVO.setNotCashClsfPointAmt(BigDecimal.ZERO);
                            orderPaySVO.setCashRcpAmt(cashAmount);
                            orderPaySVO.setParCnlPssYn("Y");
                        }

                        orderPaySVO.setPayMnsCtlId(svo.getPayMnsCtlId());
                        orderPaySVO.setApvNo(kiccAprvTransRVO.getApprovalNo()); //승인번호
                        orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                        orderPaySVO.setInttMms(kiccAprvTransRVO.getInstallmentMonth()); //할부개월수
                        boolean isDefault = StringUtils.isEmpty(kiccAprvTransRVO.getFreeInstallmentTypeCode());
                        orderPaySVO.setIntfYn(isDefault?"N":"Y"); // 무이자여부
                        if("00".equals(kiccAprvTransRVO.getFreeInstallmentTypeCode())) {
                            /* 00: 일반 할부 , 02: 무이자 할부 */
                            orderPaySVO.setIntfYn("N");
                        }

                        orderPaySVO.setApvNo(kiccAprvTransRVO.getApprovalNo());//승인번호
                        orderPaySVO.setApvDtm(kiccAprvTransRVO.getTransactionDate());//승인일시
                        orderPaySVO.setMid(((KiccSPayTransSVO) svo).getMid());//MID
                        orderPaySVO.setTrstIdVal(kiccAprvTransRVO.getPgCno());//트랜잭션ID값
                        orderPaySVO.setClaimAmt(kiccAprvTransRVO.getAmount().toString());//청구금액
                        orderPaySVO.setRfnPssAmt(kiccAprvTransRVO.getAmount().toString());//청구금액
                        orderPaySVO.setPayiAmt(kiccAprvTransRVO.getAmount().toString());//청구금액
                        orderPaySVO.setOldDataYn("N");//기존데이터여부
                        orderPaySVO.setResultCd(kiccAprvTransRVO.getResCd());
                        orderPaySVO.setResultMsg(kiccAprvTransRVO.getResMsg());
                        orderPaySVO.setRmk(kiccAprvTransRVO.getResMsg());
                        if(StringUtils.isEmpty(orderPaySVO.getParCnlPssYn()))orderPaySVO.setParCnlPssYn(StringUtils.isNotEmpty(kiccAprvTransRVO.getPartCancelUsed())?kiccAprvTransRVO.getPartCancelUsed():"N"); // 부분취소 여부 없을 경우 N Default
                        kiccAprvTransRVO.setPayState(true);
                    }
                    rvo = kiccAprvTransRVO;
                } else if(PgConstants.PAY_MNS_CTL_ID_BANK.equals(svo.getPayMnsCtlId())) {
                    KiccAcntTransSVO kiccAcntTransSVO = (KiccAcntTransSVO) svo;

                    // 상품명 세팅
                    kiccAcntTransSVO.getDirectOrderInfo().setGoodsName(getKiccGoodsName(orderMasterSVO));
                    // 고객연락처 세팅
                    if(!orderMasterSVO.getNonCstPhoneNo().isEmpty()){
                        kiccAcntTransSVO.getDirectOrderInfo().setCustomerContactNo1(orderMasterSVO.getNonCstPhoneNo());
                    }

                    KiccAprvTransRVO kiccAprvTransRVO = kiccPayService.acntResultTrans(kiccAcntTransSVO);
                    kiccAprvTransRVO.setPayState(false);
                    kiccAprvTransRVO.setPayMessage(kiccAprvTransRVO.getResMsg());
                    LOG.info("KICC 실시긴 승인 Request 결과 : {}", kiccAprvTransRVO);
                    if (kiccAprvTransRVO.getResCd().equals("0000")) {

                        LOG.debug("#### kiccAprvTransRVO : {} ", kiccAprvTransRVO);
                        BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(), kiccAprvTransRVO.getBankCode());
                        orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                        orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명
                        //orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(kiccAprvTransRVO));//결제수단ID번호
                        orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                        orderPaySVO.setInttMms("0");
                        orderPaySVO.setApvNo(kiccAprvTransRVO.getApprovalNo());//승인번호
                        orderPaySVO.setApvDtm(kiccAprvTransRVO.getTransactionDate());//승인일시
                        orderPaySVO.setMid((kiccAcntTransSVO).getMid());//MID
                        orderPaySVO.setTrstIdVal(kiccAprvTransRVO.getPgCno());//트랜잭션ID값
                        orderPaySVO.setClaimAmt(kiccAprvTransRVO.getAmount().toString());//청구금액
                        orderPaySVO.setPayiAmt(kiccAprvTransRVO.getAmount().toString()); //입금금액
                        orderPaySVO.setPayiDtm(kiccAprvTransRVO.getTransactionDate()); // 입금일시
                        orderPaySVO.setRfnPssAmt(kiccAprvTransRVO.getAmount().toString());//청구금액
                        orderPaySVO.setParCnlPssYn("N");
                        orderPaySVO.setIntfYn("N");
                        orderPaySVO.setOldDataYn("N");//기존데이터여부
                        orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                        orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                        orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                        orderPaySVO.setResultCd(kiccAprvTransRVO.getResCd());
                        orderPaySVO.setResultMsg(kiccAprvTransRVO.getResMsg());
                        orderPaySVO.setRmk(kiccAprvTransRVO.getResMsg());
                        kiccAprvTransRVO.setPayState(true);
                    }

                    rvo = kiccAprvTransRVO;
                    rvo.setTrstIdVal(kiccAprvTransRVO.getPgCno());
                } else if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(svo.getPayMnsCtlId())) {  //현금(무통장)
                    orderPaySVO.setOrgOrdId(svo.getOrdId()); // 가상계좌의 경우 payId로 되어 있어 ordId로 변경해준다.
                    orderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_10);//결제상태코드
                    KiccCommonAprvTransRVO kiccCommonAprvTransRVO = kiccPayService.vAcctResultTrans((KiccCommonAprvTransSVO) svo);
                    LOG.info("KICC 가상계좌 채변 Request 결과 : {}", kiccCommonAprvTransRVO);
                    kiccCommonAprvTransRVO.setPayState(false);
                    kiccCommonAprvTransRVO.setPayMessage(kiccCommonAprvTransRVO.getResMsg());
                    if (kiccCommonAprvTransRVO.getResCd().equals("0000")) {
                        svo.setPayId(kiccCommonAprvTransRVO.getShopOrderNo());
                        BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(), kiccCommonAprvTransRVO.getPaymentInfo().getVirtualAccountInfo().getBankCode());
                        orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                        orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명

                        orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(kiccCommonAprvTransRVO.getPaymentInfo().getVirtualAccountInfo().getAccountNo()));//결제수단ID번호
                        orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                        orderPaySVO.setInttMms("0");
                        orderPaySVO.setApvNo(kiccCommonAprvTransRVO.getPgCno());//승인번호
                        orderPaySVO.setMid(((KiccCommonAprvTransSVO) svo).getMid());//MID
                        orderPaySVO.setTrstIdVal(kiccCommonAprvTransRVO.getPgCno());//트랜잭션ID값
                        orderPaySVO.setClaimAmt(kiccCommonAprvTransRVO.getAmount().toString());//청구금액
                        orderPaySVO.setRfnPssAmt(kiccCommonAprvTransRVO.getAmount().toString());//청구금액
                        orderPaySVO.setPayiArrDate(kiccCommonAprvTransRVO.getPaymentInfo().getVirtualAccountInfo().getExpiryDate()); //입금예정날짜
                        orderPaySVO.setParCnlPssYn("N");
                        orderPaySVO.setIntfYn("N");
                        orderPaySVO.setOldDataYn("N");//기존데이터여부
                        orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                        orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                        orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                        orderPaySVO.setResultCd(kiccCommonAprvTransRVO.getResCd());
                        orderPaySVO.setResultMsg(kiccCommonAprvTransRVO.getResMsg());
                        orderPaySVO.setRmk(kiccCommonAprvTransRVO.getResMsg());
                        kiccCommonAprvTransRVO.setPayState(true);
                    }
                    rvo = kiccCommonAprvTransRVO;
                    rvo.setTrstIdVal(kiccCommonAprvTransRVO.getPgCno());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                }
                break;
            case PgConstants.PAY_PG_TOSS :
                if(svo instanceof TossPayPaymentsApprovalSVO) {
                    TossPayPaymentsRVO tossPayPaymentsRVO = tossPayService.tossPayResultTrans((TossPayPaymentsApprovalSVO) svo);
                    orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  tossPayPaymentsRVO : {}",svo.getCstId(), svo.getCstIfyVal(), tossPayPaymentsRVO.toString());
                    tossPayPaymentsRVO.setPayState(false);
                    tossPayPaymentsRVO.setPayMessage(tossPayPaymentsRVO.getMessage());
                    if("0000".equals(tossPayPaymentsRVO.getCode())) {
                        tossPayPaymentsRVO.setPayState(true);
                        if(PgConstants.PAY_MNS_CTL_ID_CARD.equals(svo.getPayMnsCtlId())) {
                            if("W1".equalsIgnoreCase(tossPayPaymentsRVO.getCard().getAcquirerCode())) tossPayPaymentsRVO.getCard().setAcquirerCode("33"); //신규 우리 카드사 예외처리
                            CardMasterRVO cardMasterRVO = this.getCardMaster(svo.getPgCoId(), tossPayPaymentsRVO.getCard().getAcquirerCode());
                            orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm());//결제수단ID명
                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(tossPayPaymentsRVO.getCard().getNumber()));//결제수단ID 번호
                            orderPaySVO.setInttMms(tossPayPaymentsRVO.getCard().getInstallmentPlanMonths().toString()); //할부개월수

                            Boolean isFree = false;
                            if (StringUtils.isNotEmpty(tossPayPaymentsRVO.getCard().getInterestPayer()))
                                isFree = !tossPayPaymentsRVO.getCard().getInterestPayer().equalsIgnoreCase("BUYER");
                            orderPaySVO.setIntfYn("N");   //무이자할부여부 Default
                            if(isFree)orderPaySVO.setIntfYn("Y"); //무이자

                            orderPaySVO.setParCnlPssYn("Y");
                            orderPaySVO.setClaimAmt(tossPayPaymentsRVO.getTotalAmount().toString());//청구금액
                            orderPaySVO.setClaimDsnRt(StringUtils.defaultString(svo.getClaimDsnRt(),"0"));      // 청구 할인율
                            orderPaySVO.setPayiAmt(tossPayPaymentsRVO.getTotalAmount().toString());//청구금액
                            orderPaySVO.setRfnPssAmt(tossPayPaymentsRVO.getTotalAmount().toString());//환불가능금액
                            tossPayPaymentsRVO.setApprovedAt(transTossTime(tossPayPaymentsRVO.getApprovedAt())); //변환해서 다시 세팅
                            orderPaySVO.setApvDtm(tossPayPaymentsRVO.getApprovedAt());//승인일시
                        } else if(PgConstants.PAY_MNS_CTL_ID_BANK.equals(svo.getPayMnsCtlId())) {
                            BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(), tossPayPaymentsRVO.getTransfer().getBankCode());
                            orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명
                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(tossPayPaymentsRVO.getOrderId())); // 계좌이체의 경우 계좌번호가 없어서 주문번호로 대체
                            orderPaySVO.setInttMms("0");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setParCnlPssYn("N");//부분취소가능여부
                            orderPaySVO.setClaimAmt(tossPayPaymentsRVO.getTotalAmount().toString());//청구금액
                            orderPaySVO.setPayiAmt(tossPayPaymentsRVO.getBalanceAmount().toString()); //입금금액
                            orderPaySVO.setRfnPssAmt(tossPayPaymentsRVO.getTotalAmount().toString());//청구금액
                            tossPayPaymentsRVO.setApprovedAt(transTossTime(tossPayPaymentsRVO.getApprovedAt())); //변환해서 다시 세팅
                            orderPaySVO.setApvDtm(tossPayPaymentsRVO.getApprovedAt());//승인일시
                        } else if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(svo.getPayMnsCtlId())) {
                            BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(), tossPayPaymentsRVO.getVirtualAccount().getBankCode());
                            orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명
                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(tossPayPaymentsRVO.getVirtualAccount().getAccountNumber()));//결제수단ID번호
                            orderPaySVO.setPayId(tossPayPaymentsRVO.getOrderId());
                            orderPaySVO.setInttMms("0");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setParCnlPssYn("N");//부분취소가능여부
                            orderPaySVO.setClaimAmt(tossPayPaymentsRVO.getTotalAmount().toString());//청구금액
                            orderPaySVO.setRfnPssAmt(tossPayPaymentsRVO.getTotalAmount().toString());//환불가능금액
                            tossPayPaymentsRVO.setRequestedAt(transTossTime(tossPayPaymentsRVO.getRequestedAt())); //변환해서 다시 세팅
                            orderPaySVO.setApvDtm(tossPayPaymentsRVO.getRequestedAt());//승인일시
                            orderPaySVO.setPayiArrDate(transTossTime(tossPayPaymentsRVO.getVirtualAccount().getDueDate())); //입금날짜
                            orderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_10);//결제상태코드
                        } else {
                            Boolean isPartialCancelable = StringUtils.isNotEmpty(tossPayPaymentsRVO.getIsPartialCancelable())?Boolean.valueOf(tossPayPaymentsRVO.getIsPartialCancelable()): false;
                            orderPaySVO.setParCnlPssYn(isPartialCancelable?"Y":"N");
                            if(null != tossPayPaymentsRVO.getCard()) {
                                LOG.debug("#### tosspay card : {} ", tossPayPaymentsRVO.getCard());
                                /* 토스페이에서 카드 사용 시 */
                                if("W1".equalsIgnoreCase(tossPayPaymentsRVO.getCard().getAcquirerCode())) tossPayPaymentsRVO.getCard().setAcquirerCode("33"); //신규 우리 카드사 예외처리
                                CardMasterRVO cardMasterRVO = this.getCardMaster(svo.getPgCoId(), tossPayPaymentsRVO.getCard().getAcquirerCode());
                                orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId());//결제수단ID
                                orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm());//결제수단ID명
                                orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(tossPayPaymentsRVO.getCard().getNumber()));//결제수단ID 번호
                                orderPaySVO.setInttMms(tossPayPaymentsRVO.getCard().getInstallmentPlanMonths().toString()); //할부개월수
                                Boolean isFree = false;
                                    if (StringUtils.isNotEmpty(tossPayPaymentsRVO.getCard().getInterestPayer()))
                                        isFree = !tossPayPaymentsRVO.getCard().getInterestPayer().equalsIgnoreCase("BUYER");
                                orderPaySVO.setIntfYn("N");   //무이자할부여부 Default
                                if(isFree)orderPaySVO.setIntfYn("Y"); //무이자
                            } else {
                                /* 토스페이 토스뱅크 사용시 */
                                svo.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_TOSS_POINT);
                                orderPaySVO.setInttMms("0");
                                orderPaySVO.setIntfYn("N");
                            }
                            orderPaySVO.setPayMnsCtlId(svo.getPayMnsCtlId());
                            orderPaySVO.setClaimAmt(tossPayPaymentsRVO.getTotalAmount().toString());//청구금액
                            orderPaySVO.setPayiAmt(tossPayPaymentsRVO.getTotalAmount().toString());//청구금액
                            orderPaySVO.setRfnPssAmt(tossPayPaymentsRVO.getTotalAmount().toString());//환불가능금액
                            if(null != tossPayPaymentsRVO.getEasyPay().getAmount()) {
                                orderPaySVO.setCashRcpAmt(BigDecimal.ZERO);
                            }
                            if(null != tossPayPaymentsRVO.getEasyPay().getDiscountAmount()) {
                                orderPaySVO.setNotCashClsfPointAmt(new BigDecimal(tossPayPaymentsRVO.getEasyPay().getDiscountAmount()));
                            }
                            tossPayPaymentsRVO.setApprovedAt(transTossTime(tossPayPaymentsRVO.getApprovedAt())); //변환해서 다시 세팅
                            orderPaySVO.setApvDtm(tossPayPaymentsRVO.getApprovedAt());//승인일시
                        }
                        if(StringUtils.isNotEmpty(svo.getPayId())) orderPaySVO.setPayId(svo.getPayId());
                        orderPaySVO.setPayMnsCtlId(svo.getPayMnsCtlId());//결제수단관리ID
                        orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명
                        if (Objects.nonNull(tossPayPaymentsRVO.getCard()))
                            orderPaySVO.setApvNo(tossPayPaymentsRVO.getCard().getApproveNo());//승인번호 있는 경우만 Set 2023-06-23
                        orderPaySVO.setMid(((TossPayPaymentsApprovalSVO) svo).getMid());//MID
                        orderPaySVO.setTrstIdVal(tossPayPaymentsRVO.getPaymentKey());//트랜잭션ID값
                        orderPaySVO.setOldDataYn("N");//기존데이터여부
                        orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                        orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                        orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());
                        orderPaySVO.setResultCd(TossConstants.TOSS_RESULT_SUCCESS);
                        orderPaySVO.setResultMsg(tossPayPaymentsRVO.getStatus());
                        orderPaySVO.setRmk(tossPayPaymentsRVO.getStatus());
                    }
                    rvo = tossPayPaymentsRVO;
                    rvo.setTrstIdVal(tossPayPaymentsRVO.getPaymentKey());
                } else if (svo instanceof AlphaPayPaymentSVO) {
                    AlphaPayPaymentRVO pvo = this.alphaPayService.paymentConfirm((AlphaPayPaymentSVO)svo);

                    DateTimeFormatter inputFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
                    DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
                    LocalDateTime approvedAt = Objects.nonNull(pvo.getApprovedAt())?LocalDateTime.parse(pvo.getApprovedAt(), inputFormatter):LocalDateTime.now();
                    LocalDateTime requestedAt = Objects.nonNull(pvo.getRequestedAt())?LocalDateTime.parse(pvo.getRequestedAt(), inputFormatter):LocalDateTime.now();
                    String approvedAtFmt = approvedAt.format(outputFormatter);
                    String requestedAtFmt = requestedAt.format(outputFormatter);

                    pvo.setApprovedAt(approvedAtFmt);
                    pvo.setRequestedAt(requestedAtFmt);

                    pvo.setPayState(false);
                    pvo.setPayMessage(pvo.getMessage());
                    if("0000".equals(pvo.getCode())) {
                        pvo.setPayState(true);
                        switch (svo.getPayMnsCtlId()) {
                            case PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD://카드
                            case PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK://계좌
                            {
                                AlphaPayCardPaymentVO cardVo = pvo.getCard();
                                AlphaPayTransPaymentVO bankVo = pvo.getTransfer();

                                orderPaySVO.setPayMnsCtlId(svo.getPayMnsCtlId()); // 결제수단관리ID

                                /* 각 PG별 카드사코드 / 은행코드를 KT 알파용 카드사코드 / 은행코드로 변경 */
                                if (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(svo.getPayMnsCtlId())) {
                                    if ("W1".equalsIgnoreCase(cardVo.getAcquirerCode()))
                                        cardVo.setAcquirerCode("33"); //신규 우리 카드사 예외처리
                                    CardMasterRVO cardMasterRVO = this.getCardMaster("80", cardVo.getAcquirerCode()); // jira-381 mc 변경된 농협 카드코드 전송 2020-07-30
                                    orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId());//결제수단ID
                                    orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm());//결제수단ID명
                                    /* 카드번호는 마스킹된 카드번호를 채울 수 있으나 계좌는 채울 수 없음 */
                                    orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(cardVo.getNumber()));  // 카드/계좌번호
                                    Boolean isFree = false;
                                    if (StringUtils.isNotEmpty(cardVo.getInterestPayer()))
                                        isFree = !cardVo.getInterestPayer().equalsIgnoreCase("BUYER");
                                    orderPaySVO.setIntfYn("N");   //무이자할부여부 Default
                                    if (isFree) orderPaySVO.setIntfYn("Y"); //무이자
                                    orderPaySVO.setInttMms(defaultString(cardVo.getInstallmentPlanMonths()));   // 할부개월수(00:일시불)
                                    orderPaySVO.setApvNo(cardVo.getApproveNo());                                // 승인번호
                                } else {
                                    BankMasterRVO bankMasterRVO = this.getBankMaster("80", bankVo.getBankCode());
                                    orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                                    orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명
                                    orderPaySVO.setIntfYn("N");                 // 무이자여부(Y/N)
                                    orderPaySVO.setInttMms("0");   // 할부개월수(00:일시불)
                                }

                                String parCnlPssYn = "N";
                                if ("true".equalsIgnoreCase(pvo.getIsPartialCancelable())) {
                                    parCnlPssYn = "Y";
                                }

                                /* 고객이름으로 대체 */
                                orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());                                       // 소유주명
                                orderPaySVO.setApvDtm(pvo.getApprovedAt());                                 // 승인일시
                                orderPaySVO.setMid(pvo.getMId());                                           // MID
                                orderPaySVO.setTrstIdVal(pvo.getPaymentKey());                              // 트랜잭션ID값
                                orderPaySVO.setClaimAmt(defaultString(pvo.getTotalAmount()));                 // 청구금액
                                orderPaySVO.setPayiAmt(defaultString(pvo.getTotalAmount()));                // 입금금액
                                orderPaySVO.setRfnPssAmt(defaultString(pvo.getTotalAmount()));            // 취소가능금액
                                orderPaySVO.setParCnlPssYn(parCnlPssYn);                                            // 부분취소가능여부
                                orderPaySVO.setClaimDsnRt(StringUtils.defaultString(svo.getClaimDsnRt(), "0"));      // 청구 할인율
                                orderPaySVO.setOldDataYn("N");                                                              // 기존데이터여부
                                orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);                                  // 처리시스템구분코드
                                orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                                orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                                orderPaySVO.setResultCd("0000");
                                orderPaySVO.setResultMsg("DONE");
                                orderPaySVO.setRmk("DONE");
                            }
                            break;
                            default:
                                orderLog.info("pgResultTrans ALPHAPAY custId : {},  cstIfyVal : {}, 결제 수단이 없네요.", svo.getCstId(), svo.getCstIfyVal());
                                throw new RestException(HttpStatus.NOT_FOUND.toString(), "ALPHAPAY 결제 수단이 없네요.");
                        }
                    }
                    rvo = pvo;
                    rvo.setTrstIdVal(pvo.getPaymentKey());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                }
                break;
            case PgConstants.PAY_PG_NEW_INICIS_AP:
                //svo.set
                if(svo instanceof InicisTransECSVO) {
                    switch (svo.getPayMnsCtlId()) {
                        case PgConstants.PAY_MNS_CTL_ID_CARD://카드
                        case PgConstants.PAY_MNS_CTL_ID_SAMSUNG://삼성페이
                        case PgConstants.PAY_MNS_CTL_ID_TOSS: //토스 추가 2021-11-24 by Andrew Kim
                        case PgConstants.PAY_MNS_CTL_ID_PAYCO: //페이코페이 추가 b2c
                        {
                            InicisCardTransRVO inicisCardTransRVO = inicisService.cardECResultTrans((InicisTransECSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  inicisCardTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), inicisCardTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(svo.getPayMnsCtlId());//결제수단관리ID

                            //TODO 2020-01-06 카드코드
                            String cardCode = inicisCardTransRVO.getCardCode();
                            if("16".equals(cardCode)) {//NH
                                cardCode = "41";
                                //TODO KSHOPSR-2092 카드 결제 UI 개선 - 우리카드 추가 및 카드 결제 안내문구 개선
                            } /*else if("11".equals(cardCode)) {//비씨카드
                                if(CodeConstants.CARD_CODE_WR.equals(kshopCardCode)) {//우리카드
                                    cardCode = "44";
                                }
                            }*/

                            if(PgConstants.PAY_MNS_CTL_ID_PAYCO.equals(svo.getPayMnsCtlId())) {      //페이코 일때, 카드넘버의 자릿수로 페이코(카드.포인트) 구분 , 페이코 포인트의 경우에는 "cardNum":"****"
                                if(StringUtils.isEmpty(inicisCardTransRVO.getCardNum()) || inicisCardTransRVO.getCardNum().length() < 16) {
                                    orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK);
                                }
                            }

                            CardMasterRVO cardMasterRVO = this.getCardMaster(svo.getPgCoId(), cardCode);
                            orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(inicisCardTransRVO.getCardNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(inicisCardTransRVO.getBuyerName());//소유주명
                            orderPaySVO.setInttMms(inicisCardTransRVO.getCardQuota());

                            if("0".equals(inicisCardTransRVO.getCardInterest()) || "".equals(inicisCardTransRVO.getCardInterest())) {
                                // 기존 무이자 할부 판단 필드의 값이 없거나 0 인 경우 신규로 추가된 EventCode 필드를 다시 한 번 더 확인하여 무이자 여부 판단 2021-06-10 by Andrew Kim
                                boolean interestYn = isInterestYn(inicisCardTransRVO.getEventCode());
                                if(interestYn) {
                                    orderPaySVO.setIntfYn("Y");
                                } else {
                                    orderPaySVO.setIntfYn("N");
                                }
                            } else {
                                orderPaySVO.setIntfYn("Y");    // 기존 무이자 할부 판단 필드의 값이 1인 경우에는 무조건 무이자로 세팅 2021-06-10 by Andrew Kim
                            }
                            //orderPaySVO.setIntfYn("1".equals(iniPayCardTransRVO.getCardInterest()) ? "Y" : "N");//무이자여부

                            orderPaySVO.setApvNo(inicisCardTransRVO.getApplNum());//승인번호
                            orderPaySVO.setApvDtm(inicisCardTransRVO.getApplDate()+inicisCardTransRVO.getApplTime());//승인일시
                            orderPaySVO.setMid(((InicisTransECSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(inicisCardTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(inicisCardTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setPayiAmt(inicisCardTransRVO.getTotPrice()); //입금금액
                            orderPaySVO.setPayiDtm(inicisCardTransRVO.getApplDate()+inicisCardTransRVO.getApplTime()); // 입금일시
                            orderPaySVO.setRfnPssAmt(inicisCardTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setParCnlPssYn("1".equals(inicisCardTransRVO.getCardPrtcCode()) ? "Y" : "N");//부분취소가능여부
                            orderPaySVO.setClaimDsnRt(StringUtils.defaultString(svo.getClaimDsnRt(),"0"));//청구 할인율
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(inicisCardTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(inicisCardTransRVO.getResultMsg());
                            orderPaySVO.setRmk(inicisCardTransRVO.getResultMsg());

                            rvo = inicisCardTransRVO;
                            rvo.setTrstIdVal(inicisCardTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }
                        break;
                        case PgConstants.PAY_MNS_CTL_ID_VBANK://무통장
                        {

                            orderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_10);//결제상태코드

                            InicisVbankTransRVO inicisVbankTransRVO = inicisService.vbankECResultTrans((InicisTransECSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  inicisVbankTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), inicisVbankTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_VBANK);//결제수단관리ID

                            BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(),inicisVbankTransRVO.getVactBankCode());
                            orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(inicisVbankTransRVO.getVactNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(inicisVbankTransRVO.getBuyerName());//소유주명
                            orderPaySVO.setInttMms("0");
                            orderPaySVO.setApvNo(inicisVbankTransRVO.getApplNum());//승인번호
                            orderPaySVO.setMid(((InicisTransECSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(inicisVbankTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(inicisVbankTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setRfnPssAmt(inicisVbankTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setPayiArrDate(inicisVbankTransRVO.getVactDate() + inicisVbankTransRVO.getVactTime());
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(inicisVbankTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(inicisVbankTransRVO.getResultMsg());
                            orderPaySVO.setRmk(inicisVbankTransRVO.getResultMsg());

                            rvo = inicisVbankTransRVO;
                            rvo.setTrstIdVal(inicisVbankTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }
                        break;
                        case PgConstants.PAY_MNS_CTL_ID_CELLPHONE://휴대폰
                            InicisCellphoneTransRVO inicisCellphoneTransRVO = inicisService.cellphoneECResultTrans((InicisTransECSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  inicisCellphoneTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), inicisCellphoneTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_CELLPHONE);//결제수단관리ID

                            orderPaySVO.setPayMnsId("10");//결제수단ID TODO ??
                            orderPaySVO.setPayMnsIdNm("휴대폰");//결제수단ID명 TODO

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(inicisCellphoneTransRVO.getHppNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(inicisCellphoneTransRVO.getBuyerName());//소유주명
                            orderPaySVO.setInttMms("0");
                            orderPaySVO.setApvNo(inicisCellphoneTransRVO.getApplNum());//승인번호
                            orderPaySVO.setApvDtm(inicisCellphoneTransRVO.getApplDate()+inicisCellphoneTransRVO.getApplTime());//승인일시
                            orderPaySVO.setMid(((InicisTransECSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(inicisCellphoneTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(inicisCellphoneTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setPayiAmt(inicisCellphoneTransRVO.getTotPrice()); //입금금액
                            orderPaySVO.setPayiDtm(inicisCellphoneTransRVO.getApplDate()+inicisCellphoneTransRVO.getApplTime()); // 입금일시
                            orderPaySVO.setRfnPssAmt(inicisCellphoneTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(inicisCellphoneTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(inicisCellphoneTransRVO.getResultMsg());
                            orderPaySVO.setRmk(inicisCellphoneTransRVO.getResultMsg());

                            rvo = inicisCellphoneTransRVO;
                            rvo.setTrstIdVal(inicisCellphoneTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                            break;
                        case PgConstants.PAY_MNS_CTL_ID_BANK:
                        {
                            InicisBankTransRVO inicisBankTransRVO = inicisService.bankECResultTrans((InicisTransECSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  inicisBankTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), inicisBankTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(svo.getPayMnsCtlId());//결제수단관리ID

                            BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(),inicisBankTransRVO.getAcctBankCode());
                            orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(inicisBankTransRVO.getAcctNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(inicisBankTransRVO.getAcctName());//소유주명
                            orderPaySVO.setInttMms("0");
                            orderPaySVO.setApvNo(inicisBankTransRVO.getApplNum());//승인번호
                            orderPaySVO.setApvDtm(inicisBankTransRVO.getApplDate()+inicisBankTransRVO.getApplTime());//승인일시
                            orderPaySVO.setMid(((InicisTransECSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(inicisBankTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(inicisBankTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setPayiAmt(inicisBankTransRVO.getTotPrice()); //입금금액
                            orderPaySVO.setPayiDtm(inicisBankTransRVO.getApplDate()+inicisBankTransRVO.getApplTime()); // 입금일시
                            orderPaySVO.setRfnPssAmt(inicisBankTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(inicisBankTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(inicisBankTransRVO.getResultMsg());
                            orderPaySVO.setRmk(inicisBankTransRVO.getResultMsg());

                            rvo = inicisBankTransRVO;
                            rvo.setTrstIdVal(inicisBankTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }
                        break;
                        default:
                            orderLog.info("pgResultTrans PAY_PG_INICIS custId : {},  cstIfyVal : {}, 결제 수단이 없네요.",svo.getCstId(), svo.getCstIfyVal());
                            throw new RestException(HttpStatus.NOT_FOUND.toString(), "결제 수단이 없네요.");
                    }
                }else if (svo instanceof InicisTransMCSVO){
                    switch (svo.getPayMnsCtlId()) {
                        case PgConstants.PAY_MNS_CTL_ID_KAKAO://카카오
                        case PgConstants.PAY_MNS_CTL_ID_SAMSUNG://삼성페이
                        case PgConstants.PAY_MNS_CTL_ID_TOSS://토스 추가 2021-11-24 by Andrew Kim
                        case PgConstants.PAY_MNS_CTL_ID_PAYCO: //페이코페이 추가 b2c
                        {
                            InicisCardTransRVO inicisCardTransRVO = inicisService.cardMCResultTrans((InicisTransMCSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  inicisCardTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), inicisCardTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(svo.getPayMnsCtlId());//결제수단관리ID

                            if(PgConstants.PAY_MNS_CTL_ID_PAYCO.equals(svo.getPayMnsCtlId())) {      //페이코 일때, 카드넘버의 자릿수로 페이코(카드.포인트) 구분 , 페이코 포인트의 경우에는 "cardNum":"****"
                                if(StringUtils.isEmpty(inicisCardTransRVO.getCardNum()) || inicisCardTransRVO.getCardNum().length() < 16) {
                                    orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK);
                                }
                            }
                            CardMasterRVO cardMasterRVO = this.getCardMaster(svo.getPgCoId(),inicisCardTransRVO.getCardCode());
                            orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(inicisCardTransRVO.getCardNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(inicisCardTransRVO.getBuyerName());//소유주명
                            orderPaySVO.setInttMms(inicisCardTransRVO.getCardQuota());

                            if("0".equals(inicisCardTransRVO.getCardInterest()) || "".equals(inicisCardTransRVO.getCardInterest())) {
                                // 기존 무이자 할부 판단 필드의 값이 없거나 0 인 경우 신규로 추가된 EventCode 필드를 다시 한 번 더 확인하여 무이자 여부 판단 2021-06-10 by Andrew Kim
                                boolean interestYn = isInterestYn(inicisCardTransRVO.getEventCode());
                                if(interestYn) {
                                    orderPaySVO.setIntfYn("Y");
                                } else {
                                    orderPaySVO.setIntfYn("N");
                                }
                            } else {
                                orderPaySVO.setIntfYn("Y");    // 기존 무이자 할부 판단 필드의 값이 1인 경우에는 무조건 무이자로 세팅 2021-06-10 by Andrew Kim
                            }
                            //orderPaySVO.setIntfYn("1".equals(iniPayCardTransRVO.getCardInterest()) ? "Y" : "N");//무이자여부

                            orderPaySVO.setApvNo(inicisCardTransRVO.getApplNum());//승인번호
                            orderPaySVO.setApvDtm(inicisCardTransRVO.getApplDate()+inicisCardTransRVO.getApplTime());//승인일시
                            orderPaySVO.setMid(((InicisTransMCSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(inicisCardTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(inicisCardTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setPayiAmt(inicisCardTransRVO.getTotPrice()); //입금금액
                            orderPaySVO.setPayiDtm(inicisCardTransRVO.getApplDate()+inicisCardTransRVO.getApplTime()); // 입금일시
                            orderPaySVO.setRfnPssAmt(inicisCardTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setParCnlPssYn("1".equals(inicisCardTransRVO.getCardPrtcCode()) ? "Y" : "N");//부분취소가능여부
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(inicisCardTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(inicisCardTransRVO.getResultMsg());
                            orderPaySVO.setRmk(inicisCardTransRVO.getResultMsg());

                            rvo = inicisCardTransRVO;
                            rvo.setTrstIdVal(inicisCardTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }
                        break;
                        case PgConstants.PAY_MNS_CTL_ID_KPAY://K페이
                        case PgConstants.PAY_MNS_CTL_ID_BANK:
                        {
                            InicisBankTransRVO inicisBankTransRVO = inicisService.bankMCResultTrans((InicisTransMCSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  inicisBankTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), inicisBankTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(svo.getPayMnsCtlId());//결제수단관리ID

                            BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(),inicisBankTransRVO.getAcctBankCode());
                            orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(inicisBankTransRVO.getAcctNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(inicisBankTransRVO.getAcctName());//소유주명
                            orderPaySVO.setInttMms("0");
                            orderPaySVO.setApvNo(inicisBankTransRVO.getApplNum());//승인번호
                            orderPaySVO.setApvDtm(inicisBankTransRVO.getApplDate()+inicisBankTransRVO.getApplTime());//승인일시
                            orderPaySVO.setMid(((InicisTransMCSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(inicisBankTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(inicisBankTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setPayiAmt(inicisBankTransRVO.getTotPrice()); //입금금액
                            orderPaySVO.setPayiDtm(inicisBankTransRVO.getApplDate()+inicisBankTransRVO.getApplTime()); // 입금일시
                            orderPaySVO.setRfnPssAmt(inicisBankTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(inicisBankTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(inicisBankTransRVO.getResultMsg());
                            orderPaySVO.setRmk(inicisBankTransRVO.getResultMsg());

                            rvo = inicisBankTransRVO;
                            rvo.setTrstIdVal(inicisBankTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }
                        break;
                        case PgConstants.PAY_MNS_CTL_ID_CELLPHONE:
                        {
                            InicisCellphoneTransRVO inicisCellphoneTransRVO = inicisService.cellphoneMCResultTrans((InicisTransMCSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  inicisCellphoneTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), inicisCellphoneTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_CELLPHONE);//결제수단관리ID

                            orderPaySVO.setPayMnsId("10");//결제수단ID TODO ??
                            orderPaySVO.setPayMnsIdNm("휴대폰");//결제수단ID명 TODO

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(inicisCellphoneTransRVO.getHppNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(inicisCellphoneTransRVO.getBuyerName());//소유주명
                            orderPaySVO.setInttMms("0");
                            orderPaySVO.setApvNo(inicisCellphoneTransRVO.getApplNum());//승인번호
                            orderPaySVO.setApvDtm(inicisCellphoneTransRVO.getApplDate()+inicisCellphoneTransRVO.getApplTime());//승인일시
                            orderPaySVO.setMid(((InicisTransMCSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(inicisCellphoneTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(inicisCellphoneTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setPayiAmt(inicisCellphoneTransRVO.getTotPrice()); //입금금액
                            orderPaySVO.setPayiDtm(inicisCellphoneTransRVO.getApplDate()+inicisCellphoneTransRVO.getApplTime()); // 입금일시
                            orderPaySVO.setRfnPssAmt(inicisCellphoneTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(inicisCellphoneTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(inicisCellphoneTransRVO.getResultMsg());
                            orderPaySVO.setRmk(inicisCellphoneTransRVO.getResultMsg());

                            rvo = inicisCellphoneTransRVO;
                            rvo.setTrstIdVal(inicisCellphoneTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }
                        break;
                        case PgConstants.PAY_MNS_CTL_ID_VBANK:
                        {
                            orderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_10);//결제상태코드

                            InicisVbankTransRVO inicisVbankTransRVO = inicisService.vbankMCResultTrans((InicisTransMCSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  inicisVbankTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), inicisVbankTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_VBANK);//결제수단관리ID

                            BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(),inicisVbankTransRVO.getVactBankCode());
                            orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(inicisVbankTransRVO.getVactNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(inicisVbankTransRVO.getBuyerName());//소유주명
                            orderPaySVO.setInttMms("0");
                            orderPaySVO.setApvNo(inicisVbankTransRVO.getApplNum());//승인번호
                            orderPaySVO.setMid(((InicisTransMCSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(inicisVbankTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(inicisVbankTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setRfnPssAmt(inicisVbankTransRVO.getTotPrice());
                            orderPaySVO.setPayiArrDate(inicisVbankTransRVO.getVactDate() + inicisVbankTransRVO.getVactTime());
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(inicisVbankTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(inicisVbankTransRVO.getResultMsg());
                            orderPaySVO.setRmk(inicisVbankTransRVO.getResultMsg());

                            rvo = inicisVbankTransRVO;
                            rvo.setTrstIdVal(inicisVbankTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }
                        break;
                        default:
                            InicisCardTransRVO inicisCardTransRVO = inicisService.cardMCResultTrans((InicisTransMCSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  inicisCardTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), inicisCardTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_CARD);//결제수단관리ID


                            //TODO 2020-01-06 카드코드 변경
                            String cardCode = inicisCardTransRVO.getCardCode();
                            if("16".equals(cardCode)) {//NH
                                cardCode = "41";
                                //TODO KSHOPSR-2092 카드 결제 UI 개선 - 우리카드 추가 및 카드 결제 안내문구 개선
                            } /*else if("11".equals(cardCode)) {//비씨카드
                                if(CodeConstants.CARD_CODE_WR.equals(kshopCardCode)) {//우리카드
                                    cardCode = "44";
                                }
                            }*/


                            CardMasterRVO cardMasterRVO = this.getCardMaster(svo.getPgCoId(), cardCode);    //jira-381 mc 변경된 농협 카드코드 전송 2020-07-30
                            orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(inicisCardTransRVO.getCardNum()));//결제수단ID번호

                            orderPaySVO.setOwnNm(inicisCardTransRVO.getBuyerName());//소유주명
                            orderPaySVO.setInttMms(inicisCardTransRVO.getCardQuota());

                            if("0".equals(inicisCardTransRVO.getCardInterest()) || "".equals(inicisCardTransRVO.getCardInterest())) {
                                // 기존 무이자 할부 판단 필드의 값이 없거나 0 인 경우 신규로 추가된 EventCode 필드를 다시 한 번 더 확인하여 무이자 여부 판단 2021-06-10 by Andrew Kim
                                boolean interestYn = isInterestYn(inicisCardTransRVO.getEventCode());
                                if(interestYn) {
                                    orderPaySVO.setIntfYn("Y");
                                } else {
                                    orderPaySVO.setIntfYn("N");
                                }
                            } else {
                                orderPaySVO.setIntfYn("Y");    // 기존 무이자 할부 판단 필드의 값이 1인 경우에는 무조건 무이자로 세팅 2021-06-10 by Andrew Kim
                            }
                            //orderPaySVO.setIntfYn("1".equals(iniPayCardTransRVO.getCardInterest()) ? "Y" : "N");//무이자여부
                            orderPaySVO.setApvNo(inicisCardTransRVO.getApplNum());//승인번호
                            orderPaySVO.setApvDtm(inicisCardTransRVO.getApplDate()+inicisCardTransRVO.getApplTime());//승인일시
                            orderPaySVO.setMid(((InicisTransMCSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(inicisCardTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(inicisCardTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setPayiAmt(inicisCardTransRVO.getTotPrice()); //입금금액
                            orderPaySVO.setPayiDtm(inicisCardTransRVO.getApplDate()+inicisCardTransRVO.getApplTime()); // 입금일시
                            orderPaySVO.setRfnPssAmt(inicisCardTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setParCnlPssYn("1".equals(inicisCardTransRVO.getCardPrtcCode()) ? "Y":"N");//부분취소가능여부
                            orderPaySVO.setClaimDsnRt(StringUtils.defaultString(svo.getClaimDsnRt(),"0"));//청구 할인율
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(inicisCardTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(inicisCardTransRVO.getResultMsg());
                            orderPaySVO.setRmk(inicisCardTransRVO.getResultMsg());

                            rvo = inicisCardTransRVO;
                            rvo.setTrstIdVal(inicisCardTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                            //결제 접수 처리
                            break;
                    }
                }

            default:// 이니시스
                if(svo instanceof IniPayTransECSVO) {
                    switch (svo.getPayMnsCtlId()) {
                        case PgConstants.PAY_MNS_CTL_ID_CARD://카드
                        case PgConstants.PAY_MNS_CTL_ID_KAKAO://카카오
                        case PgConstants.PAY_MNS_CTL_ID_SAMSUNG://삼성페이
                        case PgConstants.PAY_MNS_CTL_ID_TOSS: //토스 추가 2021-11-24 by Andrew Kim
                        {
                            IniPayCardTransRVO iniPayCardTransRVO = iniPayService.cardECResultTrans((IniPayTransECSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  iniPayCardTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), iniPayCardTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(svo.getPayMnsCtlId());//결제수단관리ID

                           //TODO 2020-01-06 카드코드
                            String cardCode = iniPayCardTransRVO.getCardCode();
                            if("16".equals(cardCode)) {//NH
                            	cardCode = "41";
                            //TODO KSHOPSR-2092 카드 결제 UI 개선 - 우리카드 추가 및 카드 결제 안내문구 개선
                            } else if("11".equals(cardCode)) {//비씨카드
                            	if(CodeConstants.CARD_CODE_WR.equals(kshopCardCode)) {//우리카드
                            		cardCode = "44";
                            	}
                            }

                            CardMasterRVO cardMasterRVO = this.getCardMaster(svo.getPgCoId(), cardCode);
                            orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(iniPayCardTransRVO.getCardNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(iniPayCardTransRVO.getBuyerName());//소유주명
                            orderPaySVO.setInttMms(iniPayCardTransRVO.getCardQuota());

                            if("0".equals(iniPayCardTransRVO.getCardInterest()) || "".equals(iniPayCardTransRVO.getCardInterest())) {
                                // 기존 무이자 할부 판단 필드의 값이 없거나 0 인 경우 신규로 추가된 EventCode 필드를 다시 한 번 더 확인하여 무이자 여부 판단 2021-06-10 by Andrew Kim
                                boolean interestYn = isInterestYn(iniPayCardTransRVO.getEventCode());
                                if(interestYn) {
                                    orderPaySVO.setIntfYn("Y");
                                } else {
                                    orderPaySVO.setIntfYn("N");
                                }
                            } else {
                                orderPaySVO.setIntfYn("Y");    // 기존 무이자 할부 판단 필드의 값이 1인 경우에는 무조건 무이자로 세팅 2021-06-10 by Andrew Kim
                            }
                            //orderPaySVO.setIntfYn("1".equals(iniPayCardTransRVO.getCardInterest()) ? "Y" : "N");//무이자여부

                            orderPaySVO.setApvNo(iniPayCardTransRVO.getApplNum());//승인번호
                            orderPaySVO.setApvDtm(iniPayCardTransRVO.getApplDate()+iniPayCardTransRVO.getApplTime());//승인일시
                            orderPaySVO.setMid(((IniPayTransECSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(iniPayCardTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(iniPayCardTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setPayiAmt(iniPayCardTransRVO.getTotPrice()); //입금금액
                            orderPaySVO.setPayiDtm(iniPayCardTransRVO.getApplDate()+iniPayCardTransRVO.getApplTime()); // 입금일시
                            orderPaySVO.setRfnPssAmt(iniPayCardTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setParCnlPssYn("1".equals(iniPayCardTransRVO.getCardPrtcCode()) ? "Y" : "N");//부분취소가능여부
                            orderPaySVO.setClaimDsnRt(StringUtils.defaultString(svo.getClaimDsnRt(),"0"));//청구 할인율
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(iniPayCardTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(iniPayCardTransRVO.getResultMsg());
                            orderPaySVO.setRmk(iniPayCardTransRVO.getResultMsg());

                            rvo = iniPayCardTransRVO;
                            rvo.setTrstIdVal(iniPayCardTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }
                        break;
                        case PgConstants.PAY_MNS_CTL_ID_VBANK://무통장
                        {

                            orderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_10);//결제상태코드

                            IniPayVbankTransRVO iniPayVbankTransRVO = iniPayService.vbankECResultTrans((IniPayTransECSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  iniPayVbankTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), iniPayVbankTransRVO.toString());


                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_VBANK);//결제수단관리ID

                            BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(),iniPayVbankTransRVO.getVactBankCode());
                            orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(iniPayVbankTransRVO.getVactNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(iniPayVbankTransRVO.getBuyerName());//소유주명
                            orderPaySVO.setInttMms("0");
                            orderPaySVO.setApvNo(iniPayVbankTransRVO.getApplNum());//승인번호
                            orderPaySVO.setMid(((IniPayTransECSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(iniPayVbankTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(iniPayVbankTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setRfnPssAmt(iniPayVbankTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setPayiArrDate(iniPayVbankTransRVO.getVactDate() + iniPayVbankTransRVO.getVactTime());
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(iniPayVbankTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(iniPayVbankTransRVO.getResultMsg());
                            orderPaySVO.setRmk(iniPayVbankTransRVO.getResultMsg());

                            rvo = iniPayVbankTransRVO;
                            rvo.setTrstIdVal(iniPayVbankTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }
                        break;
                        case PgConstants.PAY_MNS_CTL_ID_CELLPHONE://휴대폰
                            IniPayCellphoneTransRVO iniPayCellphoneTransRVO = iniPayService.cellphoneECResultTrans((IniPayTransECSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  iniPayCellphoneTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), iniPayCellphoneTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_CELLPHONE);//결제수단관리ID

                            orderPaySVO.setPayMnsId("10");//결제수단ID TODO ??
                            orderPaySVO.setPayMnsIdNm("휴대폰");//결제수단ID명 TODO

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(iniPayCellphoneTransRVO.getHppNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(iniPayCellphoneTransRVO.getBuyerName());//소유주명
                            orderPaySVO.setInttMms("0");
                            orderPaySVO.setApvNo(iniPayCellphoneTransRVO.getApplNum());//승인번호
                            orderPaySVO.setApvDtm(iniPayCellphoneTransRVO.getApplDate()+iniPayCellphoneTransRVO.getApplTime());//승인일시
                            orderPaySVO.setMid(((IniPayTransECSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(iniPayCellphoneTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(iniPayCellphoneTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setPayiAmt(iniPayCellphoneTransRVO.getTotPrice()); //입금금액
                            orderPaySVO.setPayiDtm(iniPayCellphoneTransRVO.getApplDate()+iniPayCellphoneTransRVO.getApplTime()); // 입금일시
                            orderPaySVO.setRfnPssAmt(iniPayCellphoneTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(iniPayCellphoneTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(iniPayCellphoneTransRVO.getResultMsg());
                            orderPaySVO.setRmk(iniPayCellphoneTransRVO.getResultMsg());

                            rvo = iniPayCellphoneTransRVO;
                            rvo.setTrstIdVal(iniPayCellphoneTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                            break;
                        case PgConstants.PAY_MNS_CTL_ID_KPAY://K페이
                        case PgConstants.PAY_MNS_CTL_ID_BANK:
                        {
                            IniPayBankTransRVO iniPayBankTransRVO = iniPayService.bankECResultTrans((IniPayTransECSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  iniPayBankTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), iniPayBankTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(svo.getPayMnsCtlId());//결제수단관리ID

                            BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(),iniPayBankTransRVO.getAcctBankCode());
                            orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(iniPayBankTransRVO.getAcctNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(iniPayBankTransRVO.getAcctName());//소유주명
                            orderPaySVO.setInttMms("0");
                            orderPaySVO.setApvNo(iniPayBankTransRVO.getApplNum());//승인번호
                            orderPaySVO.setApvDtm(iniPayBankTransRVO.getApplDate()+iniPayBankTransRVO.getApplTime());//승인일시
                            orderPaySVO.setMid(((IniPayTransECSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(iniPayBankTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(iniPayBankTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setPayiAmt(iniPayBankTransRVO.getTotPrice()); //입금금액
                            orderPaySVO.setPayiDtm(iniPayBankTransRVO.getApplDate()+iniPayBankTransRVO.getApplTime()); // 입금일시
                            orderPaySVO.setRfnPssAmt(iniPayBankTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(iniPayBankTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(iniPayBankTransRVO.getResultMsg());
                            orderPaySVO.setRmk(iniPayBankTransRVO.getResultMsg());

                            rvo = iniPayBankTransRVO;
                            rvo.setTrstIdVal(iniPayBankTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }
                        break;
                        default:
                            orderLog.info("pgResultTrans PAY_PG_KCP custId : {},  cstIfyVal : {}, 결제 수단이 없네요.",svo.getCstId(), svo.getCstIfyVal());
                            throw new RestException(HttpStatus.NOT_FOUND.toString(), "결제 수단이 없네요.");
                    }
                }else if (svo instanceof IniPayTransMCSVO){
                    switch (svo.getPayMnsCtlId()) {
                        case PgConstants.PAY_MNS_CTL_ID_KAKAO://카카오
                        case PgConstants.PAY_MNS_CTL_ID_SAMSUNG://삼성페이
                        case PgConstants.PAY_MNS_CTL_ID_TOSS://토스 추가 2021-11-24 by Andrew Kim
                        {
                            IniPayCardTransRVO iniPayCardTransRVO = iniPayService.cardMCResultTrans((IniPayTransMCSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  iniPayCardTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), iniPayCardTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(svo.getPayMnsCtlId());//결제수단관리ID

                            CardMasterRVO cardMasterRVO = this.getCardMaster(svo.getPgCoId(),iniPayCardTransRVO.getCardCode());
                            orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(iniPayCardTransRVO.getCardNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(iniPayCardTransRVO.getBuyerName());//소유주명
                            orderPaySVO.setInttMms(iniPayCardTransRVO.getCardQuota());

                            if("0".equals(iniPayCardTransRVO.getCardInterest()) || "".equals(iniPayCardTransRVO.getCardInterest())) {
                                // 기존 무이자 할부 판단 필드의 값이 없거나 0 인 경우 신규로 추가된 EventCode 필드를 다시 한 번 더 확인하여 무이자 여부 판단 2021-06-10 by Andrew Kim
                                boolean interestYn = isInterestYn(iniPayCardTransRVO.getEventCode());
                                if(interestYn) {
                                    orderPaySVO.setIntfYn("Y");
                                } else {
                                    orderPaySVO.setIntfYn("N");
                                }
                            } else {
                                orderPaySVO.setIntfYn("Y");    // 기존 무이자 할부 판단 필드의 값이 1인 경우에는 무조건 무이자로 세팅 2021-06-10 by Andrew Kim
                            }
                            //orderPaySVO.setIntfYn("1".equals(iniPayCardTransRVO.getCardInterest()) ? "Y" : "N");//무이자여부

                            orderPaySVO.setApvNo(iniPayCardTransRVO.getApplNum());//승인번호
                            orderPaySVO.setApvDtm(iniPayCardTransRVO.getApplDate()+iniPayCardTransRVO.getApplTime());//승인일시
                            orderPaySVO.setMid(((IniPayTransMCSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(iniPayCardTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(iniPayCardTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setPayiAmt(iniPayCardTransRVO.getTotPrice()); //입금금액
                            orderPaySVO.setPayiDtm(iniPayCardTransRVO.getApplDate()+iniPayCardTransRVO.getApplTime()); // 입금일시
                            orderPaySVO.setRfnPssAmt(iniPayCardTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setParCnlPssYn("1".equals(iniPayCardTransRVO.getCardPrtcCode()) ? "Y" : "N");//부분취소가능여부
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(iniPayCardTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(iniPayCardTransRVO.getResultMsg());
                            orderPaySVO.setRmk(iniPayCardTransRVO.getResultMsg());

                            rvo = iniPayCardTransRVO;
                            rvo.setTrstIdVal(iniPayCardTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }
                        break;
                        case PgConstants.PAY_MNS_CTL_ID_KPAY://K페이
                        case PgConstants.PAY_MNS_CTL_ID_BANK:
                        {
                            IniPayBankTransRVO iniPayBankTransRVO = iniPayService.bankMCResultTrans((IniPayTransMCSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  iniPayBankTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), iniPayBankTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(svo.getPayMnsCtlId());//결제수단관리ID

                            BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(),iniPayBankTransRVO.getAcctBankCode());
                            orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(iniPayBankTransRVO.getAcctNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(iniPayBankTransRVO.getAcctName());//소유주명
                            orderPaySVO.setInttMms("0");
                            orderPaySVO.setApvNo(iniPayBankTransRVO.getApplNum());//승인번호
                            orderPaySVO.setApvDtm(iniPayBankTransRVO.getApplDate()+iniPayBankTransRVO.getApplTime());//승인일시
                            orderPaySVO.setMid(((IniPayTransMCSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(iniPayBankTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(iniPayBankTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setPayiAmt(iniPayBankTransRVO.getTotPrice()); //입금금액
                            orderPaySVO.setPayiDtm(iniPayBankTransRVO.getApplDate()+iniPayBankTransRVO.getApplTime()); // 입금일시
                            orderPaySVO.setRfnPssAmt(iniPayBankTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(iniPayBankTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(iniPayBankTransRVO.getResultMsg());
                            orderPaySVO.setRmk(iniPayBankTransRVO.getResultMsg());

                            rvo = iniPayBankTransRVO;
                            rvo.setTrstIdVal(iniPayBankTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }
                        break;
                        case PgConstants.PAY_MNS_CTL_ID_CELLPHONE:
                        {
                            IniPayCellphoneTransRVO iniPayCellphoneTransRVO = iniPayService.cellphoneMCResultTrans((IniPayTransMCSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  iniPayCellphoneTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), iniPayCellphoneTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_CELLPHONE);//결제수단관리ID

                            orderPaySVO.setPayMnsId("10");//결제수단ID TODO ??
                            orderPaySVO.setPayMnsIdNm("휴대폰");//결제수단ID명 TODO

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(iniPayCellphoneTransRVO.getHppNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(iniPayCellphoneTransRVO.getBuyerName());//소유주명
                            orderPaySVO.setInttMms("0");
                            orderPaySVO.setApvNo(iniPayCellphoneTransRVO.getApplNum());//승인번호
                            orderPaySVO.setApvDtm(iniPayCellphoneTransRVO.getApplDate()+iniPayCellphoneTransRVO.getApplTime());//승인일시
                            orderPaySVO.setMid(((IniPayTransMCSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(iniPayCellphoneTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(iniPayCellphoneTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setPayiAmt(iniPayCellphoneTransRVO.getTotPrice()); //입금금액
                            orderPaySVO.setPayiDtm(iniPayCellphoneTransRVO.getApplDate()+iniPayCellphoneTransRVO.getApplTime()); // 입금일시
                            orderPaySVO.setRfnPssAmt(iniPayCellphoneTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(iniPayCellphoneTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(iniPayCellphoneTransRVO.getResultMsg());
                            orderPaySVO.setRmk(iniPayCellphoneTransRVO.getResultMsg());

                            rvo = iniPayCellphoneTransRVO;
                            rvo.setTrstIdVal(iniPayCellphoneTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }
                        break;
                        case PgConstants.PAY_MNS_CTL_ID_VBANK:
                        {
                            orderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_10);//결제상태코드

                            IniPayVbankTransRVO iniPayVbankTransRVO = iniPayService.vbankMCResultTrans((IniPayTransMCSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  iniPayVbankTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), iniPayVbankTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_VBANK);//결제수단관리ID

                            BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(),iniPayVbankTransRVO.getVactBankCode());
                            orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(iniPayVbankTransRVO.getVactNum()));//결제수단ID번호
                            orderPaySVO.setOwnNm(iniPayVbankTransRVO.getBuyerName());//소유주명
                            orderPaySVO.setInttMms("0");
                            orderPaySVO.setApvNo(iniPayVbankTransRVO.getApplNum());//승인번호
                            orderPaySVO.setMid(((IniPayTransMCSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(iniPayVbankTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(iniPayVbankTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setRfnPssAmt(iniPayVbankTransRVO.getTotPrice());
                            orderPaySVO.setPayiArrDate(iniPayVbankTransRVO.getVactDate() + iniPayVbankTransRVO.getVactTime());
                            orderPaySVO.setParCnlPssYn("N");
                            orderPaySVO.setIntfYn("N");
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(iniPayVbankTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(iniPayVbankTransRVO.getResultMsg());
                            orderPaySVO.setRmk(iniPayVbankTransRVO.getResultMsg());

                            rvo = iniPayVbankTransRVO;
                            rvo.setTrstIdVal(iniPayVbankTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                        }
                        break;
                        default:
                            IniPayCardTransRVO iniPayCardTransRVO = iniPayService.cardMCResultTrans((IniPayTransMCSVO) svo);
                            orderLog.info("pgResultTrans custId : {},  cstIfyVal : {},  iniPayCardTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), iniPayCardTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_CARD);//결제수단관리ID


                            //TODO 2020-01-06 카드코드 변경
                            String cardCode = iniPayCardTransRVO.getCardCode();
                            if("16".equals(cardCode)) {//NH
                            	cardCode = "41";
                            //TODO KSHOPSR-2092 카드 결제 UI 개선 - 우리카드 추가 및 카드 결제 안내문구 개선
                            } else if("11".equals(cardCode)) {//비씨카드
                            	if(CodeConstants.CARD_CODE_WR.equals(kshopCardCode)) {//우리카드
                            		cardCode = "44";
                            	}
                            }


                            CardMasterRVO cardMasterRVO = this.getCardMaster(svo.getPgCoId(), cardCode);    //jira-381 mc 변경된 농협 카드코드 전송 2020-07-30
                            orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId());//결제수단ID
                            orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm());//결제수단ID명

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(iniPayCardTransRVO.getCardNum()));//결제수단ID번호

                            orderPaySVO.setOwnNm(iniPayCardTransRVO.getBuyerName());//소유주명
                            orderPaySVO.setInttMms(iniPayCardTransRVO.getCardQuota());

                            if("0".equals(iniPayCardTransRVO.getCardInterest()) || "".equals(iniPayCardTransRVO.getCardInterest())) {
                                // 기존 무이자 할부 판단 필드의 값이 없거나 0 인 경우 신규로 추가된 EventCode 필드를 다시 한 번 더 확인하여 무이자 여부 판단 2021-06-10 by Andrew Kim
                                boolean interestYn = isInterestYn(iniPayCardTransRVO.getEventCode());
                                if(interestYn) {
                                    orderPaySVO.setIntfYn("Y");
                                } else {
                                    orderPaySVO.setIntfYn("N");
                                }
                            } else {
                                orderPaySVO.setIntfYn("Y");    // 기존 무이자 할부 판단 필드의 값이 1인 경우에는 무조건 무이자로 세팅 2021-06-10 by Andrew Kim
                            }
                            //orderPaySVO.setIntfYn("1".equals(iniPayCardTransRVO.getCardInterest()) ? "Y" : "N");//무이자여부
                            orderPaySVO.setApvNo(iniPayCardTransRVO.getApplNum());//승인번호
                            orderPaySVO.setApvDtm(iniPayCardTransRVO.getApplDate()+iniPayCardTransRVO.getApplTime());//승인일시
                            orderPaySVO.setMid(((IniPayTransMCSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(iniPayCardTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(iniPayCardTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setPayiAmt(iniPayCardTransRVO.getTotPrice()); //입금금액
                            orderPaySVO.setPayiDtm(iniPayCardTransRVO.getApplDate()+iniPayCardTransRVO.getApplTime()); // 입금일시
                            orderPaySVO.setRfnPssAmt(iniPayCardTransRVO.getTotPrice());//청구금액
                            orderPaySVO.setParCnlPssYn("1".equals(iniPayCardTransRVO.getCardPrtcCode()) ? "Y":"N");//부분취소가능여부
                            orderPaySVO.setClaimDsnRt(StringUtils.defaultString(svo.getClaimDsnRt(),"0"));//청구 할인율
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(iniPayCardTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(iniPayCardTransRVO.getResultMsg());
                            orderPaySVO.setRmk(iniPayCardTransRVO.getResultMsg());

                            rvo = iniPayCardTransRVO;
                            rvo.setTrstIdVal(iniPayCardTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim
                            //결제 접수 처리
                            break;
                    }
                } else if (svo instanceof AlphaPayTransSVO){
                	switch (svo.getPayMnsCtlId()) {
	                    case PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD://카드
	                    case PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK://계좌
	                    {
	                    	AlphaPayPayReqApplRVO alphaPayTransRVO = alphaPayService.alphaPayResultTrans((AlphaPayTransSVO) svo);
                            orderLog.info("alphaPayResultTrans custId : {},  cstIfyVal : {},  AlphaPayTransSVO : {}", svo.getCstId(), svo.getCstIfyVal(), alphaPayTransRVO.toString());

                            orderPaySVO.setPayMnsCtlId(svo.getPayMnsCtlId()); // 결제수단관리ID

                            // 카드코드 변경
                            String cardCode = alphaPayTransRVO.getBankCardCode();
                            if (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(svo.getPayMnsCtlId())) {
                                if("16".equals(cardCode)) { // NH
                                	cardCode = "41";
                                //TODO KSHOPSR-2092 카드 결제 UI 개선 - 우리카드 추가 및 카드 결제 안내문구 개선
                                } else if("11".equals(cardCode)) { // 비씨카드
                                	if(CodeConstants.CARD_CODE_WR.equals(kshopCardCode)) { // 우리카드
                                		cardCode = "44";
                                	}
                                }

                                CardMasterRVO cardMasterRVO = this.getCardMaster(svo.getPgCoId(), cardCode); // jira-381 mc 변경된 농협 카드코드 전송 2020-07-30
                                orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId());//결제수단ID
                                orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm());//결제수단ID명
                            } else {
                            	BankMasterRVO bankMasterRVO = this.getBankMaster(svo.getPgCoId(),cardCode);
                                orderPaySVO.setPayMnsId(bankMasterRVO.getBnId());//결제수단ID
                                orderPaySVO.setPayMnsIdNm(bankMasterRVO.getBnNm());//결제수단ID명
                            }

                            orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(alphaPayTransRVO.getBankCardNo()));//카드/계좌번호

                            orderPaySVO.setOwnNm(alphaPayTransRVO.getBuyerName());//소유주명
                            orderPaySVO.setInttMms(alphaPayTransRVO.getCardQuota()); //할부개월수(00:일시불)
                            orderPaySVO.setIntfYn(alphaPayTransRVO.getCardInterest()); // 무이자여부(Y/N)
                            orderPaySVO.setApvNo(alphaPayTransRVO.getApplNum());//승인번호
                            orderPaySVO.setApvDtm(alphaPayTransRVO.getApplDate());//승인일시
                            orderPaySVO.setMid(((AlphaPayTransSVO) svo).getMid());//MID
                            orderPaySVO.setTrstIdVal(alphaPayTransRVO.getTid());//트랜잭션ID값
                            orderPaySVO.setClaimAmt(alphaPayTransRVO.getApplPrice());//청구금액
                            orderPaySVO.setPayiAmt(alphaPayTransRVO.getApplPrice()); //입금금액
                            orderPaySVO.setPayiDtm(alphaPayTransRVO.getApplDate()); // 입금일시
                            orderPaySVO.setRfnPssAmt(alphaPayTransRVO.getApplPrice());//청구금액
                            orderPaySVO.setParCnlPssYn("1".equals(alphaPayTransRVO.getPartCancelCode()) ? "Y":"N");//부분취소가능여부
                            orderPaySVO.setClaimDsnRt(StringUtils.defaultString(svo.getClaimDsnRt(),"0"));//청구 할인율
                            orderPaySVO.setOldDataYn("N");//기존데이터여부
                            orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
                            orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
                            orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

                            orderPaySVO.setResultCd(alphaPayTransRVO.getResultCode());
                            orderPaySVO.setResultMsg(alphaPayTransRVO.getResultMsg());
                            orderPaySVO.setRmk(alphaPayTransRVO.getResultMsg());

                            rvo = alphaPayTransRVO;
                            rvo.setTrstIdVal(alphaPayTransRVO.getTid());    // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim

	                    }
	                    break;
	                    default:
                            orderLog.info("pgResultTrans ALPHAPAY custId : {},  cstIfyVal : {}, 결제 수단이 없네요.",svo.getCstId(), svo.getCstIfyVal());
                            throw new RestException(HttpStatus.NOT_FOUND.toString(), "ALPHAPAY 결제 수단이 없네요.");
                	}
                }

                orderLog.info("========================================== Cancel Data =========================================================");
                orderLog.info("========================================== Cancel Data =========================================================");
                IniPayCancelTransSVO iniPayCancelTransSVO = new IniPayCancelTransSVO() ;
                iniPayCancelTransSVO.setOldtid(orderPaySVO.getTrstIdVal());
                iniPayCancelTransSVO.setCurrency("WON");
                iniPayCancelTransSVO.setPrice(orderPaySVO.getClaimAmt());
                iniPayCancelTransSVO.setConfirmPrice("0");
                orderLog.info("return rvo; custId : {},  iniPayCancelTransSVO : {}",orderMasterSVO.getCstId(), iniPayCancelTransSVO.toString());
                orderLog.info("===========================================================================================================");
                orderLog.info("===========================================================================================================");
                break;
        }

        // 무통장일 경우 인증전에(createTempOrderAndSearchPg) PAY_ID를 먼저 채번하여 PG인증시 ORD_ID로 이용한다.
        // BO에서 무통장일때는 PAY_ID를 사용한다고 함.
        // E쿠폰일때도 먼저 E쿠폰을 전송하기 때문에 전송시 필요한 PAY_ID를 먼저 채번한다.
        // KSHOPSR-10571 무통장 입금 미반영건 오류 수정 (무통장일시 PG사가 토스가 아닌경우에만 진행 )
        if((!PgConstants.PAY_PG_TOSS.equals(svo.getPgCoId()) && PgConstants.PAY_MNS_CTL_ID_VBANK.equals(svo.getPayMnsCtlId()))
                || CommonConstants.ORDER_SHEET_TYPE_E.equals(svo.getOrderSheetType())
                || CommonConstants.ORDER_SHEET_TYPE_AP.equals(svo.getOrderSheetType())
        ) {
            orderPaySVO.setPayId(svo.getPayId());
        }else if(StringUtils.isEmpty(orderPaySVO.getPayId())){
            orderPaySVO.setPayId(orderPayMapper.selectPayId());
            svo.setPayId(orderPaySVO.getPayId());
        }

        if(rvo.isPayState()){
        	orderPayMapper.insertOrderPay(orderPaySVO);
        }
        pgLogService.insertPgLog(orderPaySVO, orderMasterSVO);

        if(rvo != null){
            rvo.setTmpOrdSeq(svo.getTmpOrdSeq());
            rvo.setOrdId(orderMasterSVO.getOrdId());
            rvo.setOrderSheetType(svo.getOrderSheetType());
            rvo.setPayMnsCtlId(svo.getPayMnsCtlId());
            rvo.setPgCoId(svo.getPgCoId());
            rvo.setPayId(orderPaySVO.getPayId());
            rvo.setApvNo(orderPaySVO.getApvNo());
            rvo.setApvDtm(orderPaySVO.getApvDtm());
        }
        orderMasterSVO.setOrderPaySVO(orderPaySVO);

        rvo.setTrstIdVal(orderPaySVO.getTrstIdVal());
        orderLog.info("pgResultTrans End custId : {},  cstIfyVal : {},  PayTransVO : {}",orderMasterSVO.getCstId(), svo.getCstIfyVal(), rvo.toString());
        return rvo;
    }

    protected void insertAccntEcpnPrchLmtX(PayTransVO payTransVO, OrderMasterSVO orderMasterSVO)  {

        try {
            SaveEcpnLimitVO vo = new SaveEcpnLimitVO();
            vo.setCstId(payTransVO.getCstId());
            vo.setPrdId(orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdId());
            vo.setInstprId(payTransVO.getInstprId());
            vo.setMdfprId(payTransVO.getMdfprId());
            List<String> mblTelNo = new ArrayList<String>();
            for(OrderDeliverySVO receiver : orderMasterSVO.getOrderDeliveryList()) {
                mblTelNo.add(receiver.getCngMblTelno());
            }
            vo.setMblTelnoList(mblTelNo);
            rmValidationService.insertEcpnPrchLmtX(vo);
        } catch(Exception e) {
            LOG.error("orderComplete insertEcpnPrchLmtX error : {}  continue 처리", e.getMessage() );
        }

    }

    protected void insertCashReceiptsList(PayTransVO payTransVO, OrderMasterSVO orderMasterSVO)  {
        try {
            //AS-IS 무통장입금/실시간계좌이체인경우만 저장(무통자입금/실시간계좌이체 복합결제는 안됨)
            LOG.info("==========cashReceiptList 결제수단 =====:" + payTransVO.getPayMnsCtlId());

            BigDecimal allCashReceiptsAmt = BigDecimal.ZERO;
            List<OrderCashRcpSVO> orderCashRcpList = new ArrayList<OrderCashRcpSVO>();
            int cnt = 0;
            int allPrdCnt = 0;

            for (OrderDeliverySVO orderDeliverySVO : orderMasterSVO.getOrderDeliveryList()) {
            	allPrdCnt = allPrdCnt + orderDeliverySVO.getOrderProductList().size();
            }
            
            //KSHOPSR-16601 - 알파페이 현금영수증 처리를 위해 추가, 마스킹데이터가 그대로 올라온 경우에 대한 처리
            if(PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(payTransVO.getPayMnsCtlId())){
            	if (StringUtil.isNotEmpty(payTransVO.getCrypApplNo()) && payTransVO.getCrypApplNo().contains("*")) {
            		
            		AlphaPayCustomerInfoRVO alphaPayCustomerInfo = tempOrderMapper.selectAlphaPayCashReceipt(orderMasterSVO.getCstId());
            		
            		if(alphaPayCustomerInfo != null) {
            			if( payTransVO.getCashRcpApplNoTpCd().equals(alphaPayCustomerInfo.getCashRcpIseUpurTpCd()) && CodeConstants.YN_Y.equals(alphaPayCustomerInfo.getCashRcpIseYn()) ) {
            				payTransVO.setCrypApplNo(alphaPayCustomerInfo.getCashRcpApplNo());
            			} else if ("1".equals(payTransVO.getCashRcpApplNoTpCd()) ) {
            				payTransVO.setCrypApplNo( orderMasterSVO.getNonCstPhoneNo());
            			} 
            		} else {
            			payTransVO.setCrypApplNo( orderMasterSVO.getNonCstPhoneNo());
            		}
            	}
            }

            // 현금성 결제금액
            BigDecimal cashTotalAmt = BigDecimal.ZERO;
            String payId = null;

            if (PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payTransVO.getPayMnsCtlId())
            		|| PgConstants.PAY_MNS_CTL_ID_BANK.equals(payTransVO.getPayMnsCtlId())
                    || PgConstants.PAY_MNS_CTL_ID_KPAY.equals(payTransVO.getPayMnsCtlId())
                    || PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(payTransVO.getPayMnsCtlId())
            ) {
            	cashTotalAmt = payTransVO.getRlTotalOrdAmt().add(payTransVO.getUseAlphaPnAmt());
            	payId = payTransVO.getPayId();
            }else if (PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK.equals(payTransVO.getPayMnsCtlId())){ // 페이코 유상 포인트 2023-05-26 mjseo
                    if(Objects.isNull(orderMasterSVO.getOrderPaySVO().getCashRcpAmt())) orderMasterSVO.getOrderPaySVO().setCashRcpAmt(BigDecimal.ZERO);
                    cashTotalAmt = orderMasterSVO.getOrderPaySVO().getCashRcpAmt().add(payTransVO.getUseAlphaPnAmt());
                    payId = payTransVO.getPayId();
            }else if(PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK.equals(payTransVO.getPayMnsCtlId())
                    || PgConstants.PAY_MNS_CTL_ID_TOSS_POINT.equals(payTransVO.getPayMnsCtlId())) { // 카카오페이, Toss 페이 정책 변경으로 분리 2023-06-01 mjseo
                if (Objects.isNull(orderMasterSVO.getOrderPaySVO().getCashRcpAmt()))
                    orderMasterSVO.getOrderPaySVO().setCashRcpAmt(BigDecimal.ZERO);
                cashTotalAmt = StringUtils.isNotEmpty(orderMasterSVO.getOrderPaySVO().getClaimAmt())?new BigDecimal(orderMasterSVO.getOrderPaySVO().getClaimAmt()):BigDecimal.ZERO;
                cashTotalAmt = cashTotalAmt.add(payTransVO.getUseAlphaPnAmt());
                cashTotalAmt = cashTotalAmt.subtract(Objects.isNull(orderMasterSVO.getOrderPaySVO().getNotCashClsfPointAmt())?BigDecimal.ZERO:orderMasterSVO.getOrderPaySVO().getNotCashClsfPointAmt());
                payId = payTransVO.getPayId();
            }
            else if (PgConstants.PAY_MNS_CTL_ID_NAVERPAY.equals(payTransVO.getPayMnsCtlId())) {
            	// 알파포인트 사용인경우 알파포인트 금액으로 기존 현금영수증 테이블에 입력
        		if (payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
        			cashTotalAmt = payTransVO.getUseAlphaPnAmt();
                	payId = payTransVO.getAlphaPayId();
        		} else {
        			cashTotalAmt = payTransVO.getRlTotalOrdAmt();
                	payId = payTransVO.getPayId();
        		}

            } else {
            	cashTotalAmt = payTransVO.getUseAlphaPnAmt();
            	payId = payTransVO.getAlphaPayId(); // 영수증 조회시 payId가 같은걸로 노출되는데 주문시 알파포인트, 카드 결제하면 카드에 대한 payID로 현금영수증데이터가 insert되어서 알파포인트에 대한 payID 별도 처리
            }

            // 충주문금액의합
            BigDecimal rlTotalOrdAmt = payTransVO.getRlTotalOrdAmt().add(payTransVO.getUseAlphaPnAmt()).add(payTransVO.getUsePssPnAmt());

            for (OrderDeliverySVO orderDeliverySVO : orderMasterSVO.getOrderDeliveryList()) {

                for (OrderDeliveryFeeSVO orderDeliveryFeeSVO : orderDeliverySVO.getOrderDeliveryFeeList()) {
                    OrderCashRcpSVO orderCashRcpSVO = new OrderCashRcpSVO();
                    orderCashRcpSVO.setCstId(orderMasterSVO.getCstId());
                    orderCashRcpSVO.setOrdId(orderMasterSVO.getOrdId());

                    //orderCashRcpSVO.setCashRcpApplNoTpCd(payTransVO.getCashRcpApplNoTpCd());
                    //현금영수증 발급구분(1:소득공제, 2: 지출증빙, 3:미발행)
                    if ("1".equals(payTransVO.getCashRcpApplNoTpCd())) {
                        orderCashRcpSVO.setCashRcpApplNoTpCd("1"); //소득공제
                        orderCashRcpSVO.setCrypApplNo(aes256Cipher.encrypt(payTransVO.getCrypApplNo()));
                        orderCashRcpSVO.setCashRcpIseUpurTpCd("0");
                    } else if ("2".equals(payTransVO.getCashRcpApplNoTpCd())) {
                        orderCashRcpSVO.setCashRcpApplNoTpCd("3"); //지출증빙
                        orderCashRcpSVO.setCrypApplNo(aes256Cipher.encrypt(payTransVO.getCrypApplNo()));
                        orderCashRcpSVO.setCashRcpIseUpurTpCd("1");
                    } else {
                        orderCashRcpSVO.setCashRcpApplNoTpCd("1"); //소득공제
                        orderCashRcpSVO.setCrypApplNo(aes256Cipher.encrypt("0100001234")); //자진발급
                        orderCashRcpSVO.setCashRcpIseUpurTpCd("0");
                    }

                    LOG.info("dlvfAmt:{}, cashTotalAmt:{}, rlTotalOrdAmt:{}" ,orderDeliveryFeeSVO.getDlvfAmt(),cashTotalAmt,rlTotalOrdAmt);

                    BigDecimal reqsAmt = BigDecimal.valueOf(Integer.parseInt(orderDeliveryFeeSVO.getDlvfAmt()))
                    					.multiply(cashTotalAmt)
                    					.divide(rlTotalOrdAmt, 0, BigDecimal.ROUND_HALF_UP);

                    LOG.info("주문배송비 reqsAmt:{}" ,reqsAmt);

                    BigDecimal vatAmt = reqsAmt.divide(BigDecimal.valueOf(1.1),BigDecimal.ROUND_HALF_UP);

                    orderCashRcpSVO.setCashRcpIseCnlTpCd("1");
                    orderCashRcpSVO.setCashRcpHngStsCd("0");
                    orderCashRcpSVO.setReqsAmt(reqsAmt.toString());
                    orderCashRcpSVO.setInstprId(payTransVO.getInstprId());
                    orderCashRcpSVO.setMdfprId(payTransVO.getMdfprId());
                    if(orderMasterSVO.getOrderPaySVO() != null) {// 적립금 결제일 경우는 없음
                        orderCashRcpSVO.setDealNo(orderMasterSVO.getOrderPaySVO().getTrstIdVal());
                        orderCashRcpSVO.setMid(orderMasterSVO.getOrderPaySVO().getMid());
                    }
                    orderCashRcpSVO.setOrdSeq("000");
                    orderCashRcpSVO.setPayId(payId);
                    orderCashRcpSVO.setPgCoId(payTransVO.getPgCoId());
                    orderCashRcpSVO.setDlrId(orderDeliveryFeeSVO.getDlrId());
                    orderCashRcpSVO.setVatAmt(reqsAmt.subtract(vatAmt).toString());
                    orderCashRcpSVO.setPrsClsfCd("20");
                    orderCashRcpSVO.setPrdNm("주문배송비");

                    // 현금영수증 발행된 금액이 맞는지 비교하기 위함.
                    allCashReceiptsAmt = allCashReceiptsAmt.add(reqsAmt);

                    orderCashRcpList.add(orderCashRcpSVO);
                }

                for (OrderProductSVO orderProductSVO : orderDeliverySVO.getOrderProductList()) {
                	cnt++;
                	if(BigDecimal.ZERO.compareTo(orderProductSVO.getRlOrdAmt()) < 0) {
                		OrderCashRcpSVO orderCashRcpSVO = new OrderCashRcpSVO();
                        orderCashRcpSVO.setCstId(orderMasterSVO.getCstId());
                        orderCashRcpSVO.setOrdId(orderMasterSVO.getOrdId());

                        //orderCashRcpSVO.setCashRcpApplNoTpCd(payTransVO.getCashRcpApplNoTpCd());
                        //현금영수증 발급구분(1:소득공제, 2: 지출증빙, 3:미발행)
                        if ("1".equals(payTransVO.getCashRcpApplNoTpCd())) {
                            orderCashRcpSVO.setCashRcpApplNoTpCd("1");
                            orderCashRcpSVO.setCrypApplNo(aes256Cipher.encrypt(payTransVO.getCrypApplNo()));
                            orderCashRcpSVO.setCashRcpIseUpurTpCd("0");
                        } else if ("2".equals(payTransVO.getCashRcpApplNoTpCd())) {
                            orderCashRcpSVO.setCashRcpApplNoTpCd("3");
                            orderCashRcpSVO.setCrypApplNo(aes256Cipher.encrypt(payTransVO.getCrypApplNo()));
                            orderCashRcpSVO.setCashRcpIseUpurTpCd("1");
                        } else {
                            orderCashRcpSVO.setCashRcpApplNoTpCd("1");
                            orderCashRcpSVO.setCrypApplNo(aes256Cipher.encrypt("0100001234")); //자진발급
                            orderCashRcpSVO.setCashRcpIseUpurTpCd("0");
                        }

//                        BigDecimal reqsAmt = orderProductSVO.getRlOrdAmt().multiply(payTransVO.getRlTotalOrdAmt())
//            					.divide(payTransVO.getRlTotalOrdAmt().add(payTransVO.getUsePssPnAmt()), 0, BigDecimal.ROUND_HALF_UP);

                        BigDecimal reqsAmt = orderProductSVO.getRlOrdAmt().multiply(cashTotalAmt).divide(rlTotalOrdAmt, 0, BigDecimal.ROUND_HALF_UP);
                        LOG.info("상품별 현금영수증 reqsAmt:{}" ,reqsAmt);

                        BigDecimal vatAmt = reqsAmt.divide((orderProductSVO.getTxtnRt().add(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(100))),BigDecimal.ROUND_HALF_UP);

                        orderCashRcpSVO.setCashRcpIseCnlTpCd("1");
                        orderCashRcpSVO.setCashRcpHngStsCd("0");
                        orderCashRcpSVO.setReqsAmt(reqsAmt.toString());
                        orderCashRcpSVO.setInstprId(payTransVO.getInstprId());
                        orderCashRcpSVO.setMdfprId(payTransVO.getMdfprId());
                        if(orderMasterSVO.getOrderPaySVO() != null) {// 적립금 결제일 경우는 없음
                            orderCashRcpSVO.setDealNo(orderMasterSVO.getOrderPaySVO().getTrstIdVal());
                            orderCashRcpSVO.setMid(orderMasterSVO.getOrderPaySVO().getMid());
                        }
                        orderCashRcpSVO.setOrdSeq(orderProductSVO.getOrdSeq());
                        orderCashRcpSVO.setPayId(payId);
                        orderCashRcpSVO.setPgCoId(payTransVO.getPgCoId());
                        orderCashRcpSVO.setDlrId(orderProductSVO.getDlrId());
                        orderCashRcpSVO.setVatAmt(reqsAmt.subtract(vatAmt).toString());
                        orderCashRcpSVO.setPrdNm(orderProductSVO.getPrdNm());
                        orderCashRcpSVO.setPrsClsfCd(orderProductSVO.getPrsClsfCd());

                        // 현금영수증 발행된 금액이 맞는지 비교하기 위함.
                        allCashReceiptsAmt = allCashReceiptsAmt.add(reqsAmt);

                        if(allPrdCnt == cnt) {
                        	if(allCashReceiptsAmt.compareTo(cashTotalAmt) != 0) {
                        		orderCashRcpSVO.setReqsAmt(reqsAmt.add(cashTotalAmt.subtract(allCashReceiptsAmt)).toString());
                        		LOG.info("## 현금영수증 발행금액 상이해 보정 : allPrdCnt->{}, cnt->{} cstId->{}, ordId->{}, allCashReceiptsAmt->{}, cashTotalAmt->{}"
                        				,allPrdCnt, cnt, orderMasterSVO.getCstId(), orderMasterSVO.getOrdId(), allCashReceiptsAmt, cashTotalAmt);
                        	}
                        }

                        orderCashRcpList.add(orderCashRcpSVO);
                	}
                }
            }


            // KSHOPSR-3206 네이버페이 현금영수증 추가
        	if (PgConstants.PAY_MNS_CTL_ID_NAVERPAY.equals(payTransVO.getPayMnsCtlId())) {
        		if (orderCashRcpList == null || orderCashRcpList.size() < 1) {
        			orderLog.error("네이버페이 현금영수증 등록시 오류 , orderCashRcpList null");
        		}

    			OrderCashRcpSVO ordNaverCashSVO = new OrderCashRcpSVO();
    			BeanUtils.copyProperties(ordNaverCashSVO, orderCashRcpList.get(0));

        		if ("3".equals(ordNaverCashSVO.getCashRcpApplNoTpCd())) { // 지출증빙용인경우 1로 변경
        			ordNaverCashSVO.setCashRcpApplNoTpCd("1");
        		} else {
        			ordNaverCashSVO.setCashRcpApplNoTpCd("0"); // 소득공제용인경우 0으로 변경
        		}
        		orderPayMapper.insertNaverPayCashReceipts(ordNaverCashSVO);

        		// 알파포인트 사용인경우 알파포인트 금액으로 기존 현금영수증 테이블에 입력
        		if (payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
        			for (OrderCashRcpSVO orderCashRcpSVO : orderCashRcpList) {
        				orderPayMapper.insertPayCashReceipts(orderCashRcpSVO);
        			}
        		}

        	} else {
        		for (OrderCashRcpSVO orderCashRcpSVO : orderCashRcpList) {
        			orderPayMapper.insertPayCashReceipts(orderCashRcpSVO);
        		}
        	}

        	// 알파페이 계좌결제인경우 입력된 정보로 현금영수증 정보 UPDATE
            if (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(payTransVO.getPayMnsCtlId())) {
            	AlphaPayCtlSVO ctlSvo = new AlphaPayCtlSVO();
            	ctlSvo.setCstId(orderMasterSVO.getCstId());
            	ctlSvo.setMdfprId(payTransVO.getMdfprId());
            	if ("1".equals(payTransVO.getCashRcpApplNoTpCd()) || "2".equals(payTransVO.getCashRcpApplNoTpCd())) {
            		ctlSvo.setCashRcpIseYn(CodeConstants.YN_Y);
            		ctlSvo.setCashRcpIseUpurTpCd(payTransVO.getCashRcpApplNoTpCd());

            		if ("1".equals(payTransVO.getCashRcpApplNoTpCd())) {
            			ctlSvo.setMblTelno(payTransVO.getCrypApplNo());
            		} else {
            			ctlSvo.setBrno(payTransVO.getCrypApplNo());
            		}
                } else {
                	ctlSvo.setCashRcpIseYn(CodeConstants.YN_N);
                	ctlSvo.setCashRcpIseUpurTpCd("0");
                }

    		    // 알파페이 결제관리 명세 조회
    			mypageAlphaPayMapper.updateAlphaPayCtl(ctlSvo);
    		}
        }catch (Exception e){
            orderLog.error("insertCashReceiptsList error custId : {},  cstIfyVal : {} ",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
        }
    }

    /**
     * 교환배송비 실시간 계좌이체 결제시 현금영수증 처리
     * 기존 insertCashReceiptsList과 차이
     * - insertCashReceiptsList과 데이터 셋(orderMasterSVO) 차이가 많아 같은 로직을 수행하기 어려움
     * - 교환배송비 결제시 주문처럼 임시배송비(EMC_ORD_DLVF_T)테이블에 데이터를 넣지 않아 getOrderDeliveryFeeList가 없음.
     * - 기존 현금영수증 처리는 productlist의 상품 결제 금액 까지 처리함. 교환에는 해당 정보들이 필요하지 않아 productlist에 없는 정보들이 많아 오류가 발생함
     * - 교환은 ord_seq 별로 이루어 지기 때문에 for문 처리 필요 없음.
     * payTransVO 기준으로 배송비만 현금 영수증 데이터 생성
     * @param payTransVO
     * @param orderMasterSVO
     */
    protected void insertCashReceiptsListForExchange (PayTransVO payTransVO, OrderMasterSVO orderMasterSVO) {
        try {
            //교환배송비 현금영수증 결제는 실시간 계좌 이체만 가능 payTransVO.getPayMnsCtlId() = 12
            LOG.info("==========insertCashReceiptsListForExchange 결제수단 =====:" + payTransVO.getPayMnsCtlId());

            OrderCashRcpSVO orderCashRcpSVO = new OrderCashRcpSVO();
            orderCashRcpSVO.setCstId(orderMasterSVO.getCstId());
            orderCashRcpSVO.setOrdId(orderMasterSVO.getOrdId());

            //orderCashRcpSVO.setCashRcpApplNoTpCd(payTransVO.getCashRcpApplNoTpCd());
            //현금영수증 발급구분(1:소득공제, 2: 지출증빙, 3:미발행)
            if ("1".equals(payTransVO.getCashRcpApplNoTpCd())) {
                orderCashRcpSVO.setCashRcpApplNoTpCd("1"); //핸드폰
                orderCashRcpSVO.setCrypApplNo(aes256Cipher.encrypt(payTransVO.getCrypApplNo()));
                orderCashRcpSVO.setCashRcpIseUpurTpCd("0");
            } else if ("2".equals(payTransVO.getCashRcpApplNoTpCd())) {
                orderCashRcpSVO.setCashRcpApplNoTpCd("3"); //핸드폰
                orderCashRcpSVO.setCrypApplNo(aes256Cipher.encrypt(payTransVO.getCrypApplNo()));
                orderCashRcpSVO.setCashRcpIseUpurTpCd("1");
            } else {
                orderCashRcpSVO.setCashRcpApplNoTpCd("1"); //핸드폰
                orderCashRcpSVO.setCrypApplNo(aes256Cipher.encrypt("0100001234")); //자진발급
                orderCashRcpSVO.setCashRcpIseUpurTpCd("0");
            }

            BigDecimal reqsAmt = payTransVO.getRlTotalOrdAmt();

            BigDecimal vatAmt = reqsAmt.divide(BigDecimal.valueOf(1.1),BigDecimal.ROUND_HALF_UP);

            orderCashRcpSVO.setCashRcpIseCnlTpCd("1");
            orderCashRcpSVO.setCashRcpHngStsCd("0");
            orderCashRcpSVO.setReqsAmt(reqsAmt.toString());
            orderCashRcpSVO.setInstprId(payTransVO.getInstprId());
            orderCashRcpSVO.setMdfprId(payTransVO.getMdfprId());
            if(orderMasterSVO.getOrderPaySVO() != null) {// 적립금 결제일 경우는 없음
                orderCashRcpSVO.setDealNo(orderMasterSVO.getOrderPaySVO().getTrstIdVal());
                orderCashRcpSVO.setMid(orderMasterSVO.getOrderPaySVO().getMid());
            }
            orderCashRcpSVO.setOrdSeq("000");
            orderCashRcpSVO.setPayId(payTransVO.getPayId());
            orderCashRcpSVO.setPgCoId(payTransVO.getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0 ? null : payTransVO.getPgCoId());
            orderCashRcpSVO.setDlrId(orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getDlrId());
            orderCashRcpSVO.setVatAmt(reqsAmt.subtract(vatAmt).toString());
            orderCashRcpSVO.setPrsClsfCd("20");
            orderCashRcpSVO.setPrdNm("교환배송비");

            orderPayMapper.insertPayCashReceipts(orderCashRcpSVO);

        }catch (Exception e){
            orderLog.error("insertCashReceiptsListForExchange error custId : {},  cstIfyVal : {} ",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
        }
    }


    protected void getDownload1415CouponList(PayTransVO payTransVO,OrderMasterSVO orderMasterSVO) {
        try {
            ArrayList<OrderProductSVO> prdVOList = new ArrayList<>();

            for(OrderDeliverySVO orderDeliverySVO : orderMasterSVO.getOrderDeliveryList()) {
                prdVOList.addAll(orderDeliverySVO.getOrderProductList());
            }
            LOG.debug("YPSTYLE : {}", prdVOList.size());
            if(prdVOList != null && prdVOList.size() > 0) {
                for(OrderProductSVO prdVO : prdVOList) {
                    PromotionTargetSVO targetSvo = new PromotionTargetSVO();
                    targetSvo.setPrdId(prdVO.getDpPrdId()); // 프로모션은 전시상품ID기준으로 조회
                    targetSvo.setOrdQty(prdVO.getOrdQty());
                    targetSvo.setSlMdaTpCd(OrderUtil.getSlMediaType(orderMasterSVO.getOrdMdaTpCd()));

                    //주문완료시 다운 가능한 쿠폰.
                    List<CouponRVO> coupon14List = promotionService.getDownload14CouponList(targetSvo);

                    if(coupon14List != null && coupon14List.size() > 0) {
                        for(CouponRVO couponVO : coupon14List) {
                        	//실 주문 금액이 적용가능금액 보다 클때만 쿠폰이 다운로드된다.
                        	if(prdVO.getRlOrdAmt().compareTo(couponVO.getApStdAmt()) > 0) {
	                            if(CodeConstants.YN_Y.equals(couponVO.getLmtdQtyYn())) {
	                                PromotionOrdPmtAcpXSVO ordPmtAcpXSVO = new PromotionOrdPmtAcpXSVO();
	                                ordPmtAcpXSVO.setIntgEventId(couponVO.getIntgEventId());
	                                ordPmtAcpXSVO.setOrdId(prdVO.getOrdId());
	                                ordPmtAcpXSVO.setPrdChcSeq(prdVO.getPrdChcSeq());
	                                ordPmtAcpXSVO.setOrdSeq(prdVO.getOrdSeq());
	                                ordPmtAcpXSVO.setOrdQty(prdVO.getOrdQty());
	                                ordPmtAcpXSVO.setInstprId(orderMasterSVO.getInstprId());
	                                ordPmtAcpXSVO.setMdfprId(orderMasterSVO.getMdfprId());

	                                promotionService.insertOrdPmtAcpX(ordPmtAcpXSVO);
	                            }
	                            ProvideCouponSVO provideCouponVO = new ProvideCouponSVO();
	                            provideCouponVO.setIntgEventId(couponVO.getIntgEventId());
	                            provideCouponVO.setCpnId(couponVO.getCpnId());
	                            provideCouponVO.setIseCstId(orderMasterSVO.getCstId());
	                            provideCouponVO.setCpnCnvStsCd(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payTransVO.getPayMnsCtlId())?"10":"20");
	                            provideCouponVO.setCpnPrvsOrdId(prdVO.getOrdId());
	                            provideCouponVO.setCpnPrvsOrdSeq(prdVO.getOrdSeq());
	                            provideCouponVO.setInstprId(orderMasterSVO.getInstprId());
	                            provideCouponVO.setMdfprId(orderMasterSVO.getMdfprId());
	                            promotionService.provideCoupon(provideCouponVO);
                        	}
                        }
                    }

                    //배송완료시 다운 가능한 쿠폰.
                    List<CouponRVO> coupon15List = promotionService.getDownload15CouponList(targetSvo);

                    if(coupon15List != null && coupon15List.size() > 0) {
                        for(CouponRVO couponVO : coupon15List) {
                        	//실 주문 금액이 적용가능금액 보다 클때만 쿠폰이 다운로드된다.
                        	if(prdVO.getRlOrdAmt().compareTo(couponVO.getApStdAmt()) > 0) {
	                            if(CodeConstants.YN_Y.equals(couponVO.getLmtdQtyYn())) {
	                                PromotionOrdPmtAcpXSVO ordPmtAcpXSVO = new PromotionOrdPmtAcpXSVO();
	                                ordPmtAcpXSVO.setIntgEventId(couponVO.getIntgEventId());
	                                ordPmtAcpXSVO.setOrdId(prdVO.getOrdId());
	                                ordPmtAcpXSVO.setPrdChcSeq(prdVO.getPrdChcSeq());
	                                ordPmtAcpXSVO.setOrdSeq(prdVO.getOrdSeq());
	                                ordPmtAcpXSVO.setOrdQty(prdVO.getOrdQty());
	                                ordPmtAcpXSVO.setInstprId(orderMasterSVO.getInstprId());
	                                ordPmtAcpXSVO.setMdfprId(orderMasterSVO.getMdfprId());

	                                promotionService.insertOrdPmtAcpX(ordPmtAcpXSVO);
	                            }
	                            ProvideCouponSVO provideCouponVO = new ProvideCouponSVO();
	                            provideCouponVO.setIntgEventId(couponVO.getIntgEventId());
	                            provideCouponVO.setCpnId(couponVO.getCpnId());
	                            provideCouponVO.setIseCstId(orderMasterSVO.getCstId());
	                            provideCouponVO.setCpnCnvStsCd("10"); // 전환대기 상태로 인서트 후 배치로 전환완료.
	                            provideCouponVO.setInstprId(orderMasterSVO.getInstprId());
	                            provideCouponVO.setMdfprId(orderMasterSVO.getMdfprId());
	                            promotionService.provideCoupon(provideCouponVO);
                        	}
                        }
                    }
                }
            }
        }catch(Exception e) {
            orderLog.error("getDownload1415CouponList ERROR custId : {},  cstIfyVal : {}, ",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
            LOG.error("getDownload1415CouponList ERROR : {}", e.getMessage());
        }
    }

    protected String setStkoDlvArrDate(OrderProductSVO orderProductSVO, Boolean calcDlvDayYn) {
    	String rtnDay = "";
//    	int term = calcDlvDayYn?2:1;
    	Map<String, Object> paramMap = new HashMap<String, Object>();
    	paramMap.put("UNT_PRD_ID", orderProductSVO.getUntPrdId());
    	paramMap.put("ORD_QTY", orderProductSVO.getOrdQty());
    	paramMap.put("IN_DLV_YN", calcDlvDayYn?"Y":"N");	//KSHOPSR-7225:2022.08.09:배송예정일적용.

        LOG.debug("## setStkoDlvArrDate - orderProductSVO.getUntPrdId() : {}", orderProductSVO.getUntPrdId());
        LOG.debug("## setStkoDlvArrDate - orderProductSVO.getOrdQty() : {}", orderProductSVO.getOrdQty());
        LOG.debug("## setStkoDlvArrDate - orderProductSVO.getStockOrdClsfCd() : {}", orderProductSVO.getStockOrdClsfCd());

    	// KSHOPSR-11663 예약판매 프로세스 개선 - 교환인경우 재고조회시  FN_GET_ORD_PSS_QTY 주문유형코드 파라미터 추가
    	paramMap.put("STOCK_ORD_CLSF_CD", orderProductSVO.getStockOrdClsfCd());
    	
//    	paramMap.put("IN_DLV_YN", "N");  //KSHOPSR-1406

    	stockMapper.selectSpFulOrdDlvArrDay(paramMap);

//    	rtnDay = StringUtil.isNotEmpty(paramMap.get("RETURN_DTM"))?paramMap.get("RETURN_DTM").toString():DateUtil.getBetweenToday(term);
    	rtnDay = paramMap.get("RETURN_DTM").toString();
    	return rtnDay;
    }

    protected void sendEmail(PayTransVO payTransVO, OrderMasterSVO orderMasterSVO){
        try {
            MailSVO<OrderMasterSVO> mailSVO = new MailSVO<OrderMasterSVO>();

            // KSHOPSR-2205 선물하기
            if (CommonConstants.ORDER_TYPE_PRESENT.equals(orderMasterSVO.getOrderType())) {
            	mailSVO.setMailKnd("021");
            } else {
            	mailSVO.setMailKnd("008");
            }
            
            if (payTransVO.getMailStaticVO() != null) {            	
            	mailSVO.setStaticInfo(payTransVO.getMailStaticVO());
            }
            else {
            	orderLog.info("sendEmail PayTransVO is null!! : {}", payTransVO);
            }
            
            // 비회원
            if(payTransVO.getCstIfyVal() != null && StringUtil.isNotEmpty(payTransVO.getCstIfyVal())) {
                mailSVO.setCustId(payTransVO.getCstIfyVal());
                mailSVO.setWebMmrId(payTransVO.getNonCstPhoneNo());
                mailSVO.setCustEmail(payTransVO.getNonCstEmail());
                mailSVO.setCustName(payTransVO.getNonCstNm());
            }else {
                // 회원
                mailSVO.setCustId(payTransVO.getCstId());
                mailSVO.setWebMmrId(payTransVO.getCstWebId());
                mailSVO.setCustEmail(payTransVO.getCstEmail());
                mailSVO.setCustName(payTransVO.getCstNm());
            }

            mailSVO.setData(orderMasterSVO);
            mailService.sendMail(mailSVO);
        }catch(Exception e) {
            orderLog.error("sendEmail custId : {},  cstIfyVal : {},  ",payTransVO.getCstId(), payTransVO.getCstIfyVal(), e);
        }
    }


    private BankMasterRVO getBankMaster(String pgCoid, String pgCoBnCdVal){
        BankMasterSVO bankMasterSVO = new BankMasterSVO();
        bankMasterSVO.setPgCoid(pgCoid);
        bankMasterSVO.setPgCoBnCdVal(pgCoBnCdVal);

        BankMasterRVO bankMasterRVO = orderMapper.selectBankMaster(bankMasterSVO);
        if(bankMasterRVO == null){
            bankMasterRVO = new BankMasterRVO();
            bankMasterRVO.setBnId("");
            bankMasterRVO.setBnNm("");
        }

        return bankMasterRVO;
    }

    private CardMasterRVO getCardMaster(String pgCoid, String pgCoCardCoCdVal){
        CardMasterSVO cardMasterSVO = new CardMasterSVO();
        cardMasterSVO.setPgCoid(pgCoid);
        cardMasterSVO.setPgCoCardCoCdVal(pgCoCardCoCdVal);

        CardMasterRVO cardMasterRVO = orderMapper.selectCardMaster(cardMasterSVO);
        if(cardMasterRVO == null){
            cardMasterRVO = new CardMasterRVO();
            cardMasterRVO.setCardCoNm("");
            cardMasterRVO.setCrcCtlId("");
        }
        return cardMasterRVO;
    }

    @Override
    public BigDecimal getOrderCheckAmt(PayTransVO payTransVO) throws RestException {
        return orderMapper.selectOrderCheckAmt(payTransVO);
    }

    /**
     * eventCode 값을 통한 무이자 할부 여부 판단 처리 2021-06-10 by Andrew Kim
     * @param eventCode
     * @return
     */
    public boolean isInterestYn(String eventCode) {
        String[] NO_INTEREST_CODE = {"1", "A1", "A2", "A3", "A4", "B4", "C0", "C1", "C2"};

        if(eventCode == null || eventCode.equals("")) {
            return false;
        }


        boolean result = false;
        result = Arrays.stream(NO_INTEREST_CODE).anyMatch(eventCode::equals);

        return result;
    }

    /**
     * 알파포인트 결제 취소
     * [메소드설명]
     * @param
     * @return
     * @exception
     */
    public void orderAlphaPointUsePayCancel(PayTransVO pay, OrderMasterSVO orderMasterSVO) throws RestException{
        LOG.info("알파포인트 취소 시작 PayTransVO : {} OrderMasterSVO : {}", pay, orderMasterSVO);

        try {
            Map<String, Object> param = new HashMap<String, Object>();
            param.put("ORD_ID", orderMasterSVO.getOrdId());
            param.put("PAY_MNS_CTL_ID", PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT);

            //alphaPayId = 알파포인트 payId 로  ord_ord_pay_d 에서 승인번호 조회
            if(pay != null && pay.getAlphaPayId() != null && !pay.getAlphaPayId().equals("")) {
                LOG.info("알파포인트 payId로 조회해서 취소 PayTransVO : {} OrderMasterSVO : {}", pay, orderMasterSVO);
                param.put("PAY_ID", pay.getAlphaPayId());
            }

            String alphaPointApvNo = orderPayMapper.selectAlphaPointApvNo(param);
            if(alphaPointApvNo == null || alphaPointApvNo.equals("")) {
                LOG.info("알파포인트 승인번호 조회 실패!! PayTransVO : {} OrderMasterSVO : {}", pay, orderMasterSVO);
                return;
            }

            // 포인트 차감 취소 param 객체 생성
            GiftiShowPointSVO.PointUseCancelParam pointUseCancelParam = new GiftiShowPointSVO.PointUseCancelParam();
            // 포인트 차감 취소 response 객체
            RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();
            GiftiShowPointRVO giftiShowPointRVO = new GiftiShowPointRVO();

            // 대표 고객 아이디 조회
            String dlgCstId = customerService.searchDlgCstIdByCstId(orderMasterSVO.getCstId());
            int ecpnPrdCnt = orderPayMapper.selectEcpnPrdCnt(orderMasterSVO.getOrdId());

            pointUseCancelParam.setUser_id(dlgCstId);
            pointUseCancelParam.setCancel_amount(String.valueOf(pay.getUseAlphaPnAmt()));
            pointUseCancelParam.setLog_idx(alphaPointApvNo);
            pointUseCancelParam.setPay_id(orderMasterSVO.getOrdId());
            // 로그용
            pointUseCancelParam.setLoggingOrdId(orderMasterSVO.getOrdId());
            pointUseCancelParam.setLoggingInstprId(pay.getInstprId());
            pointUseCancelParam.setLoggingApiExeTpVal("FO_ORDER_CANCEL");              //포인트결제  	FO_ORDER,FO_CLAIM,BO_ORDER,BO_CLAIM
            pointUseCancelParam.setLoggingLinkClsfVal("POINT");                 //연동유형값  	POINT,POS,MBS,PRI (결제내역연동)
            pointUseCancelParam.setRequest_info2(ecpnPrdCnt > 0? "G":"K");

            // 포인트 전체 취소 (포인트 차감 취소) G3006 API 호출
            restResponse = giftishowAlphaPointApiService.pointUseCancel(pointUseCancelParam);
            giftiShowPointRVO = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

            if (!"0000".equals(giftiShowPointRVO.getResCode())) { // 0000 이 아니면 실패
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "포인트 취소 호출 오류 코드:" + giftiShowPointRVO.getResCode() + ", 오류메시지:" + giftiShowPointRVO.getResMsg());
            }

            LOG.info("알파포인트 취소 정상 종료");

        } catch(Exception e) {
            LOG.error(">>>>>>>>>>>>>>>>>>>>>>>>>>>>  알파포인트 취소 비정상 종료");
        }


    }

    /**
     * 알파포인트 결제
     * [메소드설명]
     * @param
     * @return
     * @exception
     */
    public void orderAlphaPointUsePay(PayTransVO svo, OrderMasterSVO orderMasterSVO) throws RestException{
        /*알파 포인트 체크 로직 삭제 b2c 알파 포인트 사용 제한 없음*/
        // 사용 가능 알파포인트 조회
        /*
    	BigDecimal usePssAlphaPnAmt = ktVoucherMapper.selectApnRmAmt(orderMasterSVO.getCstId());
    	if (usePssAlphaPnAmt == null || usePssAlphaPnAmt.compareTo(BigDecimal.ZERO) <= 0 || usePssAlphaPnAmt.compareTo(svo.getUseAlphaPnAmt()) < 0) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "결제하실수 있는 알파포인트 총액은 " + usePssAlphaPnAmt + "입니다.");
    	}
        */

        String dlgCstId = customerService.searchDlgCstIdByCstId(orderMasterSVO.getCstId());
        int ecpnPrdCnt = orderPayMapper.selectEcpnPrdCnt(orderMasterSVO.getOrdId());

        OrderPaySVO usePssPnorderPaySVO = new OrderPaySVO();
		usePssPnorderPaySVO.setCstId(orderMasterSVO.getCstId());//고객ID
		usePssPnorderPaySVO.setOrgOrdId(orderMasterSVO.getOrdId());//원주문ID
		usePssPnorderPaySVO.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT);//결제수단관리ID 알파포인트
		usePssPnorderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_90);//결제상태코드 적립금결제는 90

		usePssPnorderPaySVO.setPgCoId("");//적립금
		usePssPnorderPaySVO.setPayMnsId("");//결제수단ID
		usePssPnorderPaySVO.setPayMnsIdNm("");//결제수단ID명
		usePssPnorderPaySVO.setPayMnsIdNo("");//결제수단ID번호
		usePssPnorderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//주문자

		usePssPnorderPaySVO.setIntfYn(CodeConstants.YN_N);//무이자여부
		usePssPnorderPaySVO.setClaimAmt(String.valueOf(svo.getUseAlphaPnAmt()));//청구금액
		usePssPnorderPaySVO.setPayiAmt(String.valueOf(svo.getUseAlphaPnAmt()));//입금금액
		usePssPnorderPaySVO.setRfnPssAmt(String.valueOf(svo.getUseAlphaPnAmt()));//환불가능금액
		usePssPnorderPaySVO.setParCnlPssYn(CodeConstants.YN_Y);//부분취소가능여부
		usePssPnorderPaySVO.setOldDataYn(CodeConstants.YN_N);//기존데이터여부
		usePssPnorderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_EC);//처리시스템구분코드
		usePssPnorderPaySVO.setInstprId(orderMasterSVO.getInstprId());
		usePssPnorderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

		// PAY_ID 채번.
		usePssPnorderPaySVO.setPayId(orderPayMapper.selectPayId());
		svo.setAlphaPayId(usePssPnorderPaySVO.getPayId()); // 현금영수증 등록시 필요
		usePssPnorderPaySVO.setApvDtm(DateUtil.getToday("yyyyMMddHHmmss"));//승인일시

        //알파 포인트 사용 처리 후 log_idx와 같이 인서트 처리로 변경 b2c
		//orderPayMapper.insertOrderPay(usePssPnorderPaySVO);


        /**
         * b2c 알파 포인트 사용 처리
         */
        // 포인트시스템 포인트 사용 (0105)
        GiftiShowPointSVO.PointUseParam pointUseParam = new GiftiShowPointSVO.PointUseParam();
        GiftiShowPointRVO pointUseRVO = new GiftiShowPointRVO();
        GiftiShowLogSVO pointUseLogMap = new GiftiShowLogSVO();

        // 포인트시스템 포인트 사용 (0105) param 설정
        pointUseParam.setUser_id(dlgCstId);
        pointUseParam.setUse_amount(String.valueOf(svo.getUseAlphaPnAmt()));
        pointUseParam.setRequest_info1(orderMasterSVO.getOrdId());
//        pointUseParam.setRequest_info1(usePssPnorderPaySVO.getPayId());
        pointUseParam.setRequest_info2(ecpnPrdCnt > 0? "G":"K");
        pointUseParam.setMemo("사용 완료");


        // log Insert 포인트시스템 포인트 사용 (0105) param
//        pointUseLogMap.setGftsLogNo(giftiShowGiftBoxService.selectLogNo());							// 기프티쇼 로그 번호
        pointUseLogMap.setLinkClsfVal(pointUseParam.getLoggingLinkClsfVal());		// 연동유형값
        pointUseLogMap.setApiCdVal("G3005");											// API 코드값
        pointUseLogMap.setApiExeTpVal("FO_ORDER");								// API 실행구분값
        pointUseLogMap.setCstId(orderMasterSVO.getCstId());									// 고객ID
        pointUseLogMap.setOrdId(orderMasterSVO.getOrdId());
//        pointUseLogMap.setEcpnPinNo(svo.getPinNo());								// E쿠폰PIN번호
        pointUseLogMap.setTrstIdVal(usePssPnorderPaySVO.getPayId());									// 트랜잭션ID값
        pointUseLogMap.setReqsAmt(String.valueOf(svo.getUseAlphaPnAmt()));							// 요청금액
        pointUseLogMap.setReqsTrnsMsgCnn(svo.toString());							// 요청전문내용
        pointUseLogMap.setInstprId(orderMasterSVO.getInstprId());						// 등록자ID
        pointUseLogMap.setMdfprId(orderMasterSVO.getMdfprId());							// 수정자ID

        GiftiShowPointRVO pointRvo = giftiShowGiftBoxService.pointUse(pointUseParam, pointUseLogMap);

        if(!"0000".equals(pointRvo.getResCode())){
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파포인트 사용배부 호출 오류 코드:" + pointRvo.getResCode() +", 오류메시지:" + pointRvo.getResMsg()) ;
        }

//        usePssPnorderPaySVO.setTrstIdVal(defaultString(pointRvo.getLogIdx()));
        usePssPnorderPaySVO.setApvNo(defaultString(pointRvo.getLogIdx()));
        orderPayMapper.insertOrderPay(usePssPnorderPaySVO);
		if (CodeConstants.YN_Y.equals(svo.getOnlyPointYN())) {
        	orderMasterSVO.setOrderPaySVO(usePssPnorderPaySVO);
        }
	}

    @Override
    public AlphaPayTransRVO getAlphaPayReqAuthInfo(AlphaPayTransSVO svo) throws RestException {
    	AlphaPayTransRVO rvo = tempOrderMapper.selectAlphaPayReqAuth(svo);

    	if (rvo != null) {
    		rvo.setExistOrderCnt(orderPayMapper.selectExistAlphaPayOrderCnt(svo.getTmpOrdSeq()));
    	}

    	return rvo;
    }

    protected PayTransVO appPayResultTrans(PayTransVO svo, OrderMasterSVO orderMasterSVO) throws RestException{
    	PayTransVO rvo = new PayTransVO();
        OrderPaySVO orderPaySVO = new OrderPaySVO();
        orderPaySVO.setCstId(orderMasterSVO.getCstId());//고객ID
        orderPaySVO.setOrgOrdId(orderMasterSVO.getOrdId());//원주문ID
        orderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_20);//결제상태코드
        orderPaySVO.setPgCoId(svo.getPgCoId());//PG사ID
        if(StringUtils.isNotEmpty(svo.getOrgPayId())){
            orderPaySVO.setOrgPayId(svo.getOrgPayId());
        }
        orderPaySVO.setPayMnsCtlId(svo.getPayMnsCtlId());
        orderPaySVO.setMid(svo.getMid());//MID
        orderPaySVO.setOwnNm(orderMasterSVO.getNonCstNm());//소유주명

        orderPaySVO.setPayId(orderPayMapper.selectPayId());
        svo.setPayId(orderPaySVO.getPayId());

        LOG.debug("## appPayResultTrans - PayTransVO : {}", svo.toString());
        LOG.debug("## appPayResultTrans - OrderMasterSVO : {}", orderMasterSVO.toString());

        // 앱결제 승인요청
        AppCardPayTransRVO appCardPayTransRVO = appCardPayService.appCardPayReturnTrans((AppCardPayTransSVO) svo);
        orderLog.info("appPayResultTrans custId : {}, cstIfyVal : {},  appCardPayTransRVO : {}",svo.getCstId(), svo.getCstIfyVal(), appCardPayTransRVO.toString());

        if (appCardPayTransRVO.isPayState()) {
        	String cardCode = appCardPayTransRVO.getCardCode();

        	// 우리카드 처리
            String kshopCardCode = defaultString(svo.getCrcCtlId());
            if("2050".equals(cardCode)) {//비씨카드
 				if(CodeConstants.CARD_CODE_WR.equals(kshopCardCode)) {//우리카드
 					cardCode = "44";
 				}
 			}

        	CardMasterRVO cardMasterRVO = this.getCardMaster("50", cardCode); // 티비허브 카드사 코드 조회
        	orderPaySVO.setPayMnsId(cardMasterRVO.getCrcCtlId());//결제수단ID
        	orderPaySVO.setPayMnsIdNm(cardMasterRVO.getCardCoNm());//결제수단ID명
        	orderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(appCardPayTransRVO.getCardNum()));//결제수단ID번호
        	orderPaySVO.setInttMms(appCardPayTransRVO.getInstallment());

        	String intfYN = CodeConstants.YN_N;
        	if (appCardPayTransRVO.getInstType() != null) {
        		switch(appCardPayTransRVO.getInstType()) {
        			case "2":
        			case "4":
        			case "6":
        			case "8":
        				intfYN = CodeConstants.YN_Y;
        				break;
        			default :
        				break;
        		}
        	}
        	orderPaySVO.setIntfYn(intfYN);//무이자여부
        	orderPaySVO.setApvNo(appCardPayTransRVO.getApprovalNo());//승인번호
        	orderPaySVO.setApvDtm(appCardPayTransRVO.getApprovalDate());//승인일시

        	orderPaySVO.setTrstIdVal(appCardPayTransRVO.getPgTno());//PG거래번호
        	orderPaySVO.setTvPayTrstIdVal(appCardPayTransRVO.getTid()); // 티비허브 거래번호
        	orderPaySVO.setClaimAmt(appCardPayTransRVO.getAmount());//청구금액
        	orderPaySVO.setPayiAmt(appCardPayTransRVO.getAmount()); //입금금액
        	orderPaySVO.setPayiDtm(appCardPayTransRVO.getApprovalDate()); // 입금일시
        	orderPaySVO.setRfnPssAmt(appCardPayTransRVO.getAmount());//청구금액
        	orderPaySVO.setParCnlPssYn(CodeConstants.YN_Y);//부분취소가능여부
        	orderPaySVO.setClaimDsnRt(StringUtils.defaultString(svo.getClaimDsnRt(),"0"));//청구 할인율
        	orderPaySVO.setOldDataYn("N");//기존데이터여부
        	orderPaySVO.setHngSysTpCd(CodeConstants.HNG_SYS_TP_CD_MC);//처리시스템구분코드
        	orderPaySVO.setInstprId(orderMasterSVO.getInstprId());
        	orderPaySVO.setMdfprId(orderMasterSVO.getMdfprId());

        	orderPaySVO.setResultCd(appCardPayTransRVO.getResultCode());
        	orderPaySVO.setResultMsg(appCardPayTransRVO.getPayMessage());
        	orderPaySVO.setRmk(appCardPayTransRVO.getPayMessage());

        	orderPayMapper.insertOrderPay(orderPaySVO);
        }

        // 앱카드 로그
        pgLogService.insertPgLog(orderPaySVO, orderMasterSVO);

        rvo = appCardPayTransRVO;
        rvo.setTmpOrdSeq(svo.getTmpOrdSeq());
        rvo.setOrdId(orderMasterSVO.getOrdId());
        rvo.setOrderSheetType(svo.getOrderSheetType());
        rvo.setPayMnsCtlId(svo.getPayMnsCtlId());
        rvo.setPgCoId(svo.getPgCoId());
        rvo.setPayId(orderPaySVO.getPayId());
        rvo.setTrstIdVal(orderPaySVO.getTrstIdVal());  // E-쿠폰 발송 실패 시 바로 결제 취소 처리를 하기 위해 트랜잭션 아이디값 세팅 추가 2021-11-22 by Andrew Kim

        orderMasterSVO.setOrderPaySVO(orderPaySVO);

        orderLog.info("appPayResultTrans End custId : {},  cstIfyVal : {},  PayTransVO : {}",orderMasterSVO.getCstId(), svo.getCstIfyVal(), rvo.toString());
        return rvo;
    }
    /* 토스 시간 변환 */
    private String transTossTime(String time) {
        DateTimeFormatter inputFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
        LocalDateTime transTime = LocalDateTime.parse(time, inputFormatter);
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return transTime.format(outputFormatter);
    }

    /*
     * 상품명 byte 크기 체크 및 길이설정
     */
    private  String kiccPrdNmLengthLimit(String goodsName,int prdListSize){
        String as = "";
        int limitByte = 34;
        if(prdListSize > 1) limitByte=27;
        if(goodsName.getBytes().length >limitByte) {
            for( char c : goodsName.toCharArray()){
                as+=String.valueOf(c);
                if(as.getBytes().length>limitByte){
                    as = as.substring(0,as.length()-1);
                    break;
                }
            }
            as = as+"...";
        }
        if(prdListSize > 1) as = String.format("%s 외 %s",as,(prdListSize-1));
        if(StringUtils.isEmpty(as)) as = goodsName;
        return as;
    }

    /*
     * EMC 상품명 설정
     */
    private String getKiccGoodsName(OrderMasterSVO orderMasterSVO){
        List<OrderProductSVO> productList = null;
        String goodsName = "";
        if (!orderMasterSVO.getOrderDeliveryList().isEmpty()) {
            productList = orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList();
        }
        if (Objects.nonNull(productList)) {
            String payPrdNm = productList.get(0).getPrdNm();
            goodsName = this.kiccPrdNmLengthLimit(StringUtil.unEscapeString(payPrdNm), productList.size());
        }
        return goodsName;
    }

}
