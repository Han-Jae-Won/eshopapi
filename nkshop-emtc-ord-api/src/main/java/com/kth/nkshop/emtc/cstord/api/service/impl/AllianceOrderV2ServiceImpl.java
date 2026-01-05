/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in compliance
 * with license agreement with kth corp. Any redistribution or use of this software, with or without
 * modification shall be strictly prohibited without prior written approval of kth corp, and the
 * copyright notice above does not evidence any actual or intended publication of such software.
 */
package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.kth.nkshop.emtc.cstord.api.dao.dspdb.AllianceGoodsDspDbMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.*;
import com.kth.nkshop.emtc.domain.alliance.*;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.alliance.util.CodeConstants;
import com.kth.nkshop.emc.common.alliance.util.ConvertUtil;
import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.service.AllianceCsService;
import com.kth.nkshop.emtc.cstord.api.service.AllianceOrderService;
import com.kth.nkshop.emtc.cstord.api.service.AllianceOrderV2Service;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GiftPromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeProductSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderProductSVO;

/**
 * [class 설명]
 *
 * @author seo9093
 * @version 1.0.0
 * @see
 * 
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.05.10    seo9093        최초작성
 *      </pre>
 * 
 * @since 2019.05.10
 */
@Service
public class AllianceOrderV2ServiceImpl implements AllianceOrderV2Service {
    
    /* Logger */
    private static final Logger logger = LoggerFactory.getLogger(AllianceOrderV2Service.class);
    
    @Autowired
    private AllianceOrderMapper orderMapper;
    
    @Autowired
    private AllianceMemberMapper memberMapper;
    
    @Autowired
    private AllianceGoodsMapper goodsMapper;
    
    @Autowired
    private AllianceCsService csService;
    
    @Autowired
    private DeliveryFeeMapper deliveryFeeMapper;
    
    @Autowired
    protected StockMapper stockMapper;

    @Autowired
    private AllianceGoodsDspDbMapper goodsDspDbMapper;

    @Autowired
    private OrderPayMapper orderPayMapper;
    
    @Autowired
    private RestUtil restUtil;
    
    @Value("${api.display.url}")
    private String apiDpUrl;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public AllianceCancelDoFlagRVO getTorderdtDoFlag(String ordId, String ordSeq) throws RestException {
        AllianceCancelDoFlagRVO rvo = new AllianceCancelDoFlagRVO();
        
        try {
            rvo = orderMapper.getTorderdtDoFlag(ordId, ordSeq);
            if( !CommonUtil.nvl(rvo).contentEquals("")){
                rvo.setCode("200");
                rvo.setResult("success");
                rvo.setMessage("주문진행상태 조회에 성공하였습니다.");
            }else{
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                rvo.setCode("999");
                rvo.setResult("fail");
                rvo.setMessage("조회된 주문이 없습니다.");
            }
        } catch(Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            logger.error("Error : 주문진행상태 조회 과정에서 오류가 발생되었습니다. ordId : "+ordId);
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("조회된 주문이 없습니다.");
        }
        
        return rvo;
    }
    
    /**
     * ord_ord_bsc_d 항목 추가나 변경 필요할때 참고사항
     * !!!! 공통 변수 추가시 : localName 변수 참고(현지 고객명)
     * !!!! 주문번호당(ex : 장바구니 안에 상품 여러개 일때) 변수 추가시 : CrncyExrt 변수 참고(통화 환율)
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public AllianceOrderRVO insertOrder(
            AllianceOrderRequestSVO orderRequest
            , HttpServletRequest req
            , HttpServletResponse res
            ) throws RestException {
        AllianceOrderRVO rvo = new AllianceOrderRVO();
        
        String alliance = orderRequest.getAlliance();
        String mediaCode = "";    // 미디어코드 정보 / MDA_CD / EC01 - 인터넷 ,EC02 - 혜택존 ,MC01 - 모바일, TV01 - Skylife ,TV02 - OllehTV ,TV05 - 티브로드 ,TV08 - 리빙TV ,TV09 - 오늘의쇼핑 ,TV10 - CJ헬로비전
        if("AUCTION".equals(alliance)) {
            mediaCode = CodeConstants.CODE_AUCTION_MEDIACODE;
        } else if("GMARKET".equals(alliance)) {
            mediaCode = CodeConstants.CODE_GMARKET_MEDIACODE;
        } else if("11ST".equals(alliance)) {
            mediaCode = CodeConstants.CODE_11ST_MEDIACODE;
        } else if("COUPANG".equals(alliance)) {
            mediaCode = CodeConstants.CODE_COUPANG_MEDIACODE;
        } else if("WMP".equals(alliance)) {
        	mediaCode = CodeConstants.CODE_WEMAKEPRICE_MEDIACODE;
        } else if("LOTTEON".equals(alliance)) {
        	mediaCode = CodeConstants.CODE_LOTTEON_MEDIACODE;
        } else if("NAVER".equals(alliance)) {
        	mediaCode = CodeConstants.CODE_CAFE24_NAVER_MEDIACODE; // 카페24 - 네이버스토어
        } else if("KAKAO".equals(alliance)) {
        	mediaCode = CodeConstants.CODE_CAFE24_CACAO_MEDIACODE; // 카페24 - 카카오톡스토어
        } else if("QUEENIT".equals(alliance) || "QUEENIT_API".equals(alliance)) { //QUEENIT_API : 퀸잇 직접 연동 추가
        	mediaCode = CodeConstants.CODE_CAFE24_QUEENIT_MEDIACODE; // 카페24 - 퀸잇
        } else if("INTERPARK".equals(alliance)) {
            mediaCode = CodeConstants.CODE_INTERPARK_MEDIACODE;
        } else if("KDEAL".equals(alliance)) {
            mediaCode = CodeConstants.CODE_KDEAL_MEDIACODE;
        } else if("TMON".equals(alliance)) {
            mediaCode = CodeConstants.CODE_TMON_MEDIACODE;
        } else if("SSG".equals(alliance)) {
            mediaCode = CodeConstants.CODE_SSG_MEDIACODE;
        } else if("HALFCLUB".equals(alliance)) {//240425 하프클럽추가
            mediaCode = CodeConstants.CODE_HALFCLUB_MEDIACODE;
        } else if("FSPLUS".equals(alliance)) {//240425 패션플러스추가
            mediaCode = CodeConstants.CODE_FSPLUS_MEDIACODE;
        } else if ("NAVER_DIR".equals(alliance)) {// 241120 네이버직연동 추가
            mediaCode = CodeConstants.CODE_NAVER_DIR_MEDIACODE;
        } else if("MADLAN".equals(alliance)) {
                mediaCode = CodeConstants.CODE_MADLAN_MEDIACODE;
        /* cafe24 해외몰 추가 start **/
	    } else if("SHOPIFY".equals(alliance)) {
	    	mediaCode = CodeConstants.CODE_CAFE24_SHOPIFY_MEDIACODE; // 카페24 - 쇼피 싱가폴
	    } else if("SHOPIFYMY".equals(alliance)) {
	    	mediaCode = CodeConstants.CODE_CAFE24_SHOPIFYMY_MEDIACODE; // 카페24 - 쇼피 말레이시아
        } else if("SHOPIFYTW".equals(alliance)) {
            mediaCode = CodeConstants.CODE_CAFE24_SHOPIFYTW_MEDIACODE; // 카페24 - 쇼피 대만
        } else if("TMALLGL".equals(alliance)) {
	    	mediaCode = CodeConstants.CODE_CAFE24_TMALLGL_MEDIACODE; // 카페24 - 티몰
        } else if("LAZADASG".equals(alliance)) {
            mediaCode = CodeConstants.CODE_CAFE24_LAZADASG_MEDIACODE; // 카페24 - 라자다 싱가폴
        } else if("LAZADAMY".equals(alliance)) {
            mediaCode = CodeConstants.CODE_CAFE24_LAZADAMY_MEDIACODE; // 카페24 - 라자다 말레이시아
        /* cafe24 해외몰 추가 end **/
        } else {
	        mediaCode = CodeConstants.CODE_CUSTOMER_ALLIANCE_MEDIACODE;
	    }
        int allianceOrderCnt = 0;
        int orderCnt = 0;
        
        if(!CommonUtil.nvl(orderRequest).contentEquals("")) {
            //STEP 1-1 중복 주문 체크
            //중복주문 방어
        	//[KSHOPSR-7277] 카페24의 경우 제휴주문번호가 마켓번호로 들어오므로 중복체크 하지 않는다
        	if("SHOPIFY".equals(alliance) || "SHOPIFYMY".equals(alliance)
        		|| "SHOPIFYTW".equals(alliance) || "TMALLGL".equals(alliance)
        		|| "LAZADASG".equals(alliance) || "LAZADAMY".equals(alliance)
        		|| "NAVER".equals(alliance) || "KAKAO".equals(alliance) || "QUEENIT".equals(alliance)) {
        		logger.info("::::::::: 카페24는 중복주문 체크하지않고 주문 프로세스 계속 진행 : ");
    	    }else {
	            for(AlliancePaySelectGoodsSVO svo : orderRequest.getOrderList()) {
	                allianceOrderCnt = orderMapper.selectEmcAllCoOrdNoX(mediaCode, svo.getOrderNo());
	                if(allianceOrderCnt > 0) {
	                    orderCnt = orderMapper.selectOrderCnt(svo.getGoodsCode(), svo.getOrderNo());
	                    //중복 주문입력 api 호출이 되었으며 k쇼핑에 주문이력이 없을경우(주문등록 배치잡이 동시에 찌를경우 대비)
	                    if(orderCnt == 0) {
	                        rvo.setCode("999");
	                        rvo.setResult("fail");
	                        rvo.setMessage("중복 주문API 호출입니다.");
	                        return rvo;
	                    }
	                }else {
	                    allianceOrderCnt = orderMapper.insertEmcAllCoOrdNoX(mediaCode, svo.getOrderNo());
	                }
	            }
            }
            
            // 주문정보가 있을 경우 주문정보 입력 시작
            // 1. 주문정보 입력을 위한 요청 parameter 세팅 처리
            List<AlliancePaySelectGoodsSVO> goodsList = new ArrayList<AlliancePaySelectGoodsSVO>();
            goodsList = orderRequest.getOrderList();    // 객체에 주문하고자 하는 상품 리스트 세팅
            String payMethod = orderRequest.getPayMethod();
            
            String allianceOrderNo = orderRequest.getAllianceOrderNo();
            
            logger.info("name : " + orderRequest.getName());
            logger.info("alliance : " + orderRequest.getAlliance());
            logger.info("allianceOrderNo : " + orderRequest.getAllianceOrderNo());
            logger.info("addr : " + orderRequest.getAddr());
            logger.info("addr1 : " + orderRequest.getAddr1());
            logger.info("addr2 : " + orderRequest.getAddr2());
            logger.info("addr3 : " + orderRequest.getAddr3());
//          logger.info("bldName : " + orderRequest.getBldName());
            logger.info("postNo : " + orderRequest.getPostNo());
//          logger.info("code info : " + messageSource.getMessage("code.customer.mediaType", null, Locale.KOREA));

            //STEP 1-2 중복 주문 기존 주문 리턴
            // 중복주문 방어로직 
            for(int i=0; i < goodsList.size(); i++) {
                // 라자다 주문건일때 주문금액을 해외판매가격으로 설정
                if(CodeConstants.CODE_CAFE24_LAZADASG_MEDIACODE.equals(mediaCode) ||
                        CodeConstants.CODE_CAFE24_LAZADAMY_MEDIACODE.equals(mediaCode)) {
                    String ossSlPc = orderMapper.selectOssSlPc(goodsList.get(i).getGoodsCode(), goodsList.get(i).getCurrency());
                    if(StringUtils.isNotEmpty(ossSlPc)){
                        goodsList.get(i).setOrdAmt(ossSlPc);
                    }
                }

                // 2018.01.19 by Andrew Kim
                // 기 주문이 발생된 건에 대해서는 다시 인입되는 경우를 막아야 하므로 torderdt 테이블을 확인하여 주문이 이미 들어왔는지 확인
                // 이미 들어온 주문건이 다시 인입되었다면 fail로 결과 return
                String gOrderNo = "";
                gOrderNo = goodsList.get(i).getOrderNo();
                if(!CommonUtil.nvl(gOrderNo).contentEquals("")) {
                    
                    Map<String, Object> orderYnMap = new HashMap<String, Object>();
                    orderYnMap = orderMapper.getOrderYn(gOrderNo, goodsList.get(i).getGoodsCode());
                    
                    // 기존 주문이 있다면 다시 주문이 되지 않도록 처리 (이미 무통장 주문 건으로 입력된 주문은 제외)
                    if(null != orderYnMap && orderYnMap.size() > 0) {
                        if(orderYnMap.get("orderNo") != null && orderYnMap.get("orderNo") != "" ) {
                            if("10".equals(orderYnMap.get("ordStatusCode"))
                                    || "90".equals(orderYnMap.get("ordStatusCode"))){
                                logger.info("::::::::: 무통장 입금 및 취소 주문 프로세스 계속 진행 : ");
                            }else {
                                logger.info("::::::::: double order order_no : "+orderYnMap.get("orderNo"));
                                /////////////// 2018.01.23 메이드인헤븐 강치성대리요청 
                                // 중복주문인 경우 기존 주문내역을 받을 수 있으면 처리가능하다고해서 기존주문내역조회해서 리턴값에 추가
                                String orderDetail = "";
                                String orderNo = String.valueOf(orderYnMap.get("orderNo"));
                                
                                if(!CommonUtil.nvl(orderNo).contentEquals("")) {
                                    List<Map<String, Object>> orderDtList = new ArrayList<Map<String, Object>>();
                                    List<String> orderDtInfoList = new ArrayList<String>();
                                    
                                    orderDtList = orderMapper.getOrderDtList(orderNo);
                                    if(null != orderDtList && 0 < orderDtList.size()) {
                                        for(int j=0; j < orderDtList.size(); j++) {
                                            String goodsCode = "";
                                            String goodsdtCode = "";
                                            String orderGseq = "";
                                            String delyType = "";
                                            String directYn = "";
                                            String orderQty = "";
                                            String gmarketOrderNo = "";
                                            String orderMakeYn = "";
                                            String installYn = "";
                                            goodsCode = String.valueOf(orderDtList.get(j).get("goodsCode"));
                                            goodsdtCode = String.valueOf(orderDtList.get(j).get("goodsdtCode"));
                                            orderGseq = String.valueOf(orderDtList.get(j).get("orderGseq"));
                                            delyType = String.valueOf(orderDtList.get(j).get("delyType"));
                                            directYn = String.valueOf(orderDtList.get(j).get("directYn"));
                                            orderQty = String.valueOf(orderDtList.get(j).get("orderQty"));
                                            gmarketOrderNo = String.valueOf(orderDtList.get(j).get("gmarketOrderNo"));
                                            orderMakeYn = String.valueOf(orderDtList.get(j).get("orderMakeYn"));
                                            installYn = String.valueOf(orderDtList.get(j).get("installYn"));
                                            
                                            for(int k=0; k < goodsList.size(); k++) {
                                                logger.info("k : "+k);
                                                // 같은 상품(상품코드와 단품코드 동일) 여러개가 장바구니에 담길 경우 구분하기위해서 주문수량도 추가 (부분취소 할 때 상품코드와 단품코드가 같으므로 구분이 안되므로) 
                                                logger.info("goodsCode:"+goodsCode+" , goodsList.get(k).getGoodsCode():"+goodsList.get(k).getGoodsCode()+" , goodsdtCode:"+goodsdtCode+" , goodsList.get(k).getGoodsdtCode():"+goodsList.get(k).getGoodsdtCode());
                                                logger.info("orderQty:"+orderQty+" , goodsList.get(k).getOrderQty():"+goodsList.get(k).getOrderQty()+" , gmarketOrderNo:"+gmarketOrderNo+" , goodsList.get(k).getOrderNo():"+goodsList.get(k).getOrderNo());
                                                if(goodsCode.equals(goodsList.get(k).getGoodsCode()) && goodsdtCode.equals(goodsList.get(k).getGoodsdtCode()) && orderQty.equals(Integer.toString(goodsList.get(k).getOrderQty())) && gmarketOrderNo.equals(goodsList.get(k).getOrderNo())) {
                                                    logger.debug("logger.debug=======goodsCode : "+goodsCode+" , goodsdtCode : "+goodsdtCode+" , orderQty : "+orderQty+" , goodsList.get(i).getOrderQty : "+Integer.toString(goodsList.get(k).getOrderQty()));
//                                                    orderDtInfoList.add(goodsList.get(k).getOrderNo() + "|"  + goodsList.get(k).getGoodsCode() + "|" + goodsList.get(k).getGoodsdtCode().replace(goodsList.get(k).getGoodsCode().substring(0, 6), "") + "|" + orderGseq + "|" + delyType + "|" + directYn + "|" + orderQty + "|" + orderMakeYn + "|" + installYn);
                                                    orderDtInfoList.add(goodsList.get(k).getOrderNo() 
	                                                    		+ "|"  + goodsList.get(k).getGoodsCode() 
	                                                    		+ "|" + goodsList.get(k).getGoodsdtCode().replace(goodsList.get(k).getGoodsCode(), "") /* 20210329 상품이 7자리로 변경됨에 따라 substring 제거(굳이 필요없음) 제거 */
	                                                    		+ "|" + orderGseq 
	                                                    		+ "|" + delyType 
	                                                    		+ "|" + directYn 
	                                                    		+ "|" + orderQty 
	                                                    		+ "|" + orderMakeYn 
	                                                    		+ "|" + installYn);
                                                }
                                            }
                                        }
                                    }
                                    
                                    List<String> tmpOrderDtInfoList = new ArrayList<String>(new HashSet<String>(orderDtInfoList));
                                    
                                    orderDetail = tmpOrderDtInfoList.toString();
                                    orderDetail = orderDetail.replace("[", "");
                                    orderDetail = orderDetail.replace("]", "");
                                }
                                rvo.setOrderDetail(orderDetail);
                                rvo.setAllianceOrderNo(orderRequest.getAllianceOrderNo());
                                rvo.setOrderNo(String.valueOf(orderYnMap.get("orderNo")));
                                
                                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                rvo.setCode("444");
                                rvo.setResult("success");
                                rvo.setMessage("이미 주문 처리된 건입니다. 동일 주문에 대해서는 재주문 입력이 불가합니다.");
                                
                                return rvo;
                            }
                        }
                    }
                }
            }
    
            // eBay2.0의 무통장 주문 건의 경우 '접수(10)'로 주문이 입력되어 있음. 입금완료 시 동일 주문이 신규 주문 건으로 넘어옴.
            // 이 경우 기 입력된 주문 정보에서 상태 코드값만 변경
            List<AlliancePaySelectGoodsSVO> orderList = orderRequest.getOrderList();
            
            // 케이딜의 경우 orderList 반복 처리가 필요
            if("KDEAL".equals(alliance)) {
                int virtualProcSuccessCnt = 0;
                
                for(int i = 0; i < orderList.size(); i++) {
                    String gOrderNo = orderList.get(i).getOrderNo();
                    String prdId = orderList.get(i).getGoodsCode();
                    Map<String, Object> orderStsMap = orderMapper.getOrderYn(gOrderNo, prdId);
                    
                    //STEP 1-4 무통장 주문이 입금완료가 된경우 입금 완료 처리
                    if (orderStsMap != null) {
                        String ordStatusCode = (String) orderStsMap.get("ordStatusCode");
                        if ("10".equals(ordStatusCode) && "CARD".equals(orderRequest.getPayMethod())) {
                            String orderDetail;
                            List<String> orderDtInfoList = new ArrayList<>();
                
                            String custNo = MapUtils.getString(orderStsMap, "custNo");
                            String orderNo = MapUtils.getString(orderStsMap, "orderNo");
                            List<Map<String, Object>> orderDtList = orderMapper.getOrderDtList(orderNo);
                
                            orderStsMap.replace("ordStatusCode", "20"); // 주문상태: '접수' -> '결제완료'
                            orderMapper.updateOrderStatus(orderStsMap);

                            // 사은품 주문상태: '접수' -> '결제완료'
                            if("Y".equals(orderStsMap.get("gfInclYn"))){
                                orderMapper.updateGiftOrderStatus(orderStsMap);
                            }
                
                            orderMapper.updatePayComplete(orderStsMap); // '결제상태: 접수' -> '완료'
                
                            if (null != orderDtList && 0 < orderDtList.size()) {
                                for (Map<String, Object> stringObjectMap : orderDtList) {
                                    String goodsCode = MapUtils.getString(stringObjectMap, "goodsCode");
                                    String goodsdtCode = MapUtils.getString(stringObjectMap, "goodsdtCode");
                                    String orderGseq = MapUtils.getString(stringObjectMap, "orderGseq");
                                    String delyType = MapUtils.getString(stringObjectMap, "delyType");
                                    String directYn = MapUtils.getString(stringObjectMap, "directYn");
                                    String orderQty = MapUtils.getString(stringObjectMap, "orderQty");
                                    String gmarketOrderNo = MapUtils.getString(stringObjectMap, "gmarketOrderNo");
                                    String orderMakeYn = MapUtils.getString(stringObjectMap, "orderMakeYn");
                                    String installYn = MapUtils.getString(stringObjectMap, "installYn");
                        
                                    for (AlliancePaySelectGoodsSVO alliancePaySelectGoodsSVO : goodsList) {
                                        // 같은 상품(상품코드와 단품코드 동일) 여러개가 장바구니에 담길 경우 구분하기위해서 주문수량도 추가 (부분취소 할 때 상품코드와 단품코드가 같으므로 구분이 안되므로)
                                        if (goodsCode.equals(alliancePaySelectGoodsSVO.getGoodsCode()) && goodsdtCode.equals(alliancePaySelectGoodsSVO.getGoodsdtCode()) && orderQty.equals(Integer.toString(alliancePaySelectGoodsSVO.getOrderQty())) && gmarketOrderNo.equals(alliancePaySelectGoodsSVO.getOrderNo())) {
                                            logger.debug("logger.debug=======goodsCode: {}, goodsdtCode: {}, orderQty: {},  svo.orderQty: {}", goodsCode, goodsdtCode, orderQty, alliancePaySelectGoodsSVO.getOrderQty());
//                                                orderDtInfoList.add(alliancePaySelectGoodsSVO.getOrderNo() + "|" + alliancePaySelectGoodsSVO.getGoodsCode() + "|" + alliancePaySelectGoodsSVO.getGoodsdtCode().replace(alliancePaySelectGoodsSVO.getGoodsCode().substring(0, 6), "") + "|" + orderGseq + "|" + delyType + "|" + directYn + "|" + orderQty + "|" + orderMakeYn + "|" + installYn);
                                            orderDtInfoList.add(alliancePaySelectGoodsSVO.getOrderNo() 
                                                    + "|" + alliancePaySelectGoodsSVO.getGoodsCode() 
                                                    + "|" + alliancePaySelectGoodsSVO.getGoodsdtCode().replace(alliancePaySelectGoodsSVO.getGoodsCode(), "")  /* 20210329 상품이 7자리로 변경됨에 따라 substring 제거(굳이 필요없음) */
                                                    + "|" + orderGseq 
                                                    + "|" + delyType
                                                    + "|" + directYn 
                                                    + "|" + orderQty
                                                    + "|" + orderMakeYn
                                                    + "|" + installYn);
                                        }
                                    }
                                }
                            }
                
                            List<String> tmpOrderDtInfoList = new ArrayList<>(new HashSet<>(orderDtInfoList));
                
                            orderDetail = tmpOrderDtInfoList.toString();
                            orderDetail = orderDetail.replace("[", "");
                            orderDetail = orderDetail.replace("]", "");
                
                            rvo.setOrderDetail(orderDetail);
                            rvo.setAllianceOrderNo(orderRequest.getAllianceOrderNo());
                            rvo.setCustNo(custNo);
                            rvo.setOrderNo(String.valueOf(orderStsMap.get("orderNo")));
                
                            rvo.setCode("445");
                            rvo.setResult("success");
                            rvo.setMessage("무통장 주문 건을 신규 주문 건으로 변경하였습니다.");
                            
                            virtualProcSuccessCnt++;
                        } else if("90".equals(ordStatusCode)) { //무통장 입금건이 판매자 취소 되었을경우
                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();

                            rvo.setCode("999");
                            rvo.setResult("fail");
                            rvo.setMessage("무통장 입금되었으나 K쇼핑 취소된 주문입니다.");

                            return rvo;
                        }
                    } 
                }
                
                if(virtualProcSuccessCnt == orderList.size()) {
                    return rvo;
                }
                
            }else {
                String gOrderNo = orderList.get(0).getOrderNo();
                String prdId = orderList.get(0).getGoodsCode();
                Map<String, Object> orderStsMap = orderMapper.getOrderYn(gOrderNo, prdId);
                
                //STEP 1-4 무통장 주문이 입금완료가 된경우 입금 완료 처리
                if (orderStsMap != null) {
                    String ordStatusCode = (String) orderStsMap.get("ordStatusCode");
                    if ("10".equals(ordStatusCode) && "CARD".equals(orderRequest.getPayMethod())) {
                        String orderDetail;
                        List<String> orderDtInfoList = new ArrayList<>();
            
                        String custNo = MapUtils.getString(orderStsMap, "custNo");
                        String orderNo = MapUtils.getString(orderStsMap, "orderNo");
                        List<Map<String, Object>> orderDtList = orderMapper.getOrderDtList(orderNo);
            
                        orderStsMap.replace("ordStatusCode", "20"); // 주문상태: '접수' -> '결제완료'
                        orderMapper.updateOrderStatus(orderStsMap);

                        // 사은품 주문상태: '접수' -> '결제완료'
                        if("Y".equals(orderStsMap.get("gfInclYn"))){
                            orderMapper.updateGiftOrderStatus(orderStsMap);
                        }
            
                        orderMapper.updatePayComplete(orderStsMap); // '결제상태: 접수' -> '완료'
            
                        if (null != orderDtList && 0 < orderDtList.size()) {
                            for (Map<String, Object> stringObjectMap : orderDtList) {
                                String goodsCode = MapUtils.getString(stringObjectMap, "goodsCode");
                                String goodsdtCode = MapUtils.getString(stringObjectMap, "goodsdtCode");
                                String orderGseq = MapUtils.getString(stringObjectMap, "orderGseq");
                                String delyType = MapUtils.getString(stringObjectMap, "delyType");
                                String directYn = MapUtils.getString(stringObjectMap, "directYn");
                                String orderQty = MapUtils.getString(stringObjectMap, "orderQty");
                                String gmarketOrderNo = MapUtils.getString(stringObjectMap, "gmarketOrderNo");
                                String orderMakeYn = MapUtils.getString(stringObjectMap, "orderMakeYn");
                                String installYn = MapUtils.getString(stringObjectMap, "installYn");
                    
                                for (AlliancePaySelectGoodsSVO alliancePaySelectGoodsSVO : goodsList) {
                                    // 같은 상품(상품코드와 단품코드 동일) 여러개가 장바구니에 담길 경우 구분하기위해서 주문수량도 추가 (부분취소 할 때 상품코드와 단품코드가 같으므로 구분이 안되므로)
                                    if (goodsCode.equals(alliancePaySelectGoodsSVO.getGoodsCode()) && goodsdtCode.equals(alliancePaySelectGoodsSVO.getGoodsdtCode()) && orderQty.equals(Integer.toString(alliancePaySelectGoodsSVO.getOrderQty())) && gmarketOrderNo.equals(alliancePaySelectGoodsSVO.getOrderNo())) {
                                        logger.debug("logger.debug=======goodsCode: {}, goodsdtCode: {}, orderQty: {},  svo.orderQty: {}", goodsCode, goodsdtCode, orderQty, alliancePaySelectGoodsSVO.getOrderQty());
//                                            orderDtInfoList.add(alliancePaySelectGoodsSVO.getOrderNo() + "|" + alliancePaySelectGoodsSVO.getGoodsCode() + "|" + alliancePaySelectGoodsSVO.getGoodsdtCode().replace(alliancePaySelectGoodsSVO.getGoodsCode().substring(0, 6), "") + "|" + orderGseq + "|" + delyType + "|" + directYn + "|" + orderQty + "|" + orderMakeYn + "|" + installYn);
                                        orderDtInfoList.add(alliancePaySelectGoodsSVO.getOrderNo() 
                                                + "|" + alliancePaySelectGoodsSVO.getGoodsCode() 
                                                + "|" + alliancePaySelectGoodsSVO.getGoodsdtCode().replace(alliancePaySelectGoodsSVO.getGoodsCode(), "")  /* 20210329 상품이 7자리로 변경됨에 따라 substring 제거(굳이 필요없음) */
                                                + "|" + orderGseq 
                                                + "|" + delyType
                                                + "|" + directYn 
                                                + "|" + orderQty
                                                + "|" + orderMakeYn
                                                + "|" + installYn);
                                    }
                                }
                            }
                        }
            
                        List<String> tmpOrderDtInfoList = new ArrayList<>(new HashSet<>(orderDtInfoList));
            
                        orderDetail = tmpOrderDtInfoList.toString();
                        orderDetail = orderDetail.replace("[", "");
                        orderDetail = orderDetail.replace("]", "");
            
                        rvo.setOrderDetail(orderDetail);
                        rvo.setAllianceOrderNo(orderRequest.getAllianceOrderNo());
                        rvo.setCustNo(custNo);
                        rvo.setOrderNo(String.valueOf(orderStsMap.get("orderNo")));
            
                        rvo.setCode("445");
                        rvo.setResult("success");
                        rvo.setMessage("무통장 주문 건을 신규 주문 건으로 변경하였습니다.");
            
                        return rvo;
                    } else if("90".equals(ordStatusCode)) { //무통장 입금건이 판매자 취소 되었을경우
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();

                        rvo.setCode("999");
                        rvo.setResult("fail");
                        rvo.setMessage("무통장 입금되었으나 K쇼핑 취소된 주문입니다.");

                        return rvo;
                    }
                } 
            }
            
            //STEP 1-3 옵션,사은품 판매 여부 체크
            // 1. 상품 옵션, 사은품 판매 상태 및 재고 체크
            for(AlliancePaySelectGoodsSVO list:goodsList) {
                //본품 재고 체크
                if(orderMapper.selectOptionCount(list.getGoodsdtCode()) > 0) {
                    if(null != list.getGifts() && list.getGifts().size() > 0) {
                        for(PaySelectGiftVO giftList:list.getGifts()) {
                            //사은품 재고 체크
                            if(orderMapper.selectOptionCount(giftList.getGiftGoodsdtCode()) < 1) { //사은품 재고 없거나 판매중이 아닐경우
                                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                
                                Map<String, Object> content = new HashMap<String, Object>();
                                content.put("content", "사은품이 품절이나 판매중지 되었습니다.");
                                failCsInsert(content, "", "", alliance, allianceOrderNo, "", 0, orderRequest, req, res);
                                
                                rvo.setCode("423");
                                rvo.setResult("fail");
                                rvo.setMessage("사은품이 품절이나 판매중지 되었습니다.");
                                
                                return rvo;
                            }
                        }
                    }
                } else { //본품 옵션이 재고가 없거나 판매중이 아닐경우
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    
                    Map<String, Object> content = new HashMap<String, Object>();
                    content.put("content", "해당 옵션이 품절이나 판매중지 되었습니다.");
                    failCsInsert(content, "", "", alliance, allianceOrderNo, "", 0, orderRequest, req, res);
                    
                    rvo.setCode("423");
                    rvo.setResult("fail");
                    rvo.setMessage("해당 옵션이 품절이나 판매중지 되었습니다.");

                    return rvo;
                }

                // 방송중판매 상품만 해당됨
                if (!goodsDspDbMapper.isOnAirProduct(list.getGoodsCode())) {
                    rvo.setCode("437");
                    rvo.setResult("fail");
                    rvo.setMessage("방송중에만 구매가 가능한 상품입니다.(방송전30분~방송종료후30분)");

                    return rvo;
                }
            }
            
            // 2. 회원정보 생성 처리 진행
            // 회원 이름 뒤에 날짜 붙이기위해 날짜 정보 생성
            String dTime = DateUtil.getMemberTime();
            
            Map<String, Object> customerMap = new HashMap<String, Object>();
            Map<String, Object> resourceMap = new HashMap<String, Object>();
            
            String custName = "";
            if("AUCTION".equals(alliance)) {
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_AUCTION_NAME + dTime;
            } else if("GMARKET".equals(alliance)) {
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_GMARKET_NAME + dTime;
            } else if("11ST".equals(alliance)) {
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_11ST_NAME + dTime;
            } else if("WMP".equals(alliance)) {
            	custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_WEMAKEPRICE_NAME + dTime;
            } else if("LOTTEON".equals(alliance)) {
            	custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_LOTTEON_NAME + dTime;
            } else if("NAVER".equals(alliance)) {
            	custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_CAFE24_NAVER_NAME + dTime; // 카페24 - 네이버스토어
            } else if("KAKAO".equals(alliance)) {
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_CAFE24_CACAO_NAME + dTime; // 카페24 - 카카오톡스토어
            } else if("QUEENIT".equals(alliance) || "QUEENIT_API".equals(alliance)) { //QUEENIT_API : 퀸잇 직접연동 추가
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_CAFE24_QUEENIT_NAME + dTime; // 카페24 - 퀸잇
            } else if("INTERPARK".equals(alliance)){
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_INTERPARK_NAME + dTime;
            } else if("KDEAL".equals(alliance)){
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_KDEAL_NAME + dTime;
            } else if("TMON".equals(alliance)){
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_TMON_NAME + dTime;
            } else if("SSG".equals(alliance)) {
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_SSG_NAME + dTime;
            } else if("HALFCLUB".equals(alliance)) {
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_HALFCLUB_NAME + dTime;
            } else if("FSPLUS".equals(alliance)) {
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_FSPLUS_NAME + dTime;
            } else if ("NAVER_DIR".equals(alliance)) {
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_NAVER_DIR_NAME + dTime;
            }else if("MADLAN".equals(alliance)){
                    custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_MADLAN_NAME + dTime;
            /* cafe24 해외몰 추가 start **/
            } else if("SHOPIFY".equals(alliance)) {
            	custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_CAFE24_SHOPIFY_NAME + dTime; // 카페24 - 쇼피 싱가폴
            } else if("SHOPIFYMY".equals(alliance)) {
            	custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_CAFE24_SHOPIFYMY_NAME + dTime; // 카페24 - 쇼피 말레이시아
            } else if("SHOPIFYTW".equals(alliance)) {
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_CAFE24_SHOPIFYTW_NAME + dTime; // 카페24 - 쇼피 대만
            } else if("TMALLGL".equals(alliance)) {
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_CAFE24_TMALLGL_NAME + dTime; // 카페24 - 티몰
            } else if("LAZADASG".equals(alliance)) {
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_CAFE24_LAZADASG_NAME + dTime; // 카페24 - 라자다 싱가폴
            } else if("LAZADAMY".equals(alliance)) {
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_CAFE24_LAZADAMY_NAME + dTime; // 카페24 - 라자다 말레이시아
            /* cafe24 해외몰 추가 end **/
            } else {
                custName = CodeConstants.CODE_CUSTOMER_NONMEMBER_COUPANG_NAME + dTime;
            }
            
            String mediaType = CodeConstants.CODE_CUSTOMER_MEDIATYPE;
            String custGb = CodeConstants.CODE_CUSTOMER_NONMEMBER_CUSTGB;    // 회원 구분 코드 - 10:회원, 00:비회원 / 정상적으로 회원 가입을 진행하는 사람은 무조건 회원
            String membGb = CodeConstants.CODE_CUSTOMER_MEMBGB;    // 회원 등급 코드 - 기본 140(일반회원) / 회원 등급은 최초 가입시는 일반회원
            String custWarning = CodeConstants.CODE_CUSTOMER_CUSTWARNING;    // 고객구분[C004] - 1001:신규, 2001:일반, 3002:주문주의고객, 3003:주문거절고객, 5001:자주이용고객
            String dmYn = CodeConstants.CODE_CUSTOMER_DMYN;    // DM 수신동의
            String country = CodeConstants.CODE_CUSTOMER_COUNTRY;    // 국적 / 기본 대한민국
            String custRegiAgreeYn = CodeConstants.CODE_CUSTOMER_NONMEMBER_CUSTREGIAGREEYN;    //고객가입동의여부 
            String custPositionCode = CodeConstants.CODE_CUSTOMER_NONMEMBER_CUSTPOSITIONCODE;    //고객지위코드 ( 00:임시고객, 10:전화고객, 20:인증고객, 30:회원, 40:제휴고객)
            String smsYn = CodeConstants.CODE_CUSTOMER_NONMEMBER_SMSYN;    // 문자 수신 유무 기본값
            String emailYn = CodeConstants.CODE_CUSTOMER_NONMEMBER_EMAILYN;    // 메일 수신 유무 기본값
            String orderMedia = CodeConstants.CODE_CUSTOMER_ALLIANCE_ORDERMEDIA;    // 제휴회원용 orderMedia 정보
            String custGender = CodeConstants.CODE_CUSTOMER_NONMEMBER_CUSTGENDER;
            
            String postNo = CodeConstants.CODE_CUSTOMER_REGI_POSTNO;
            String postSeq = CodeConstants.CODE_CUSTOMER_REGI_POSTSEQ;
            
            resourceMap.put("custName", custName);
            resourceMap.put("mediaType", mediaType);
            resourceMap.put("custGb", custGb);
            resourceMap.put("membGb", membGb);
            resourceMap.put("custWarning", custWarning);
            resourceMap.put("dmYn", dmYn);
            resourceMap.put("country", country);
            resourceMap.put("custRegiAgreeYn", custRegiAgreeYn);
            resourceMap.put("custPositionCode", custPositionCode);
            resourceMap.put("smsYn", smsYn);
            resourceMap.put("emailYn", emailYn);
            resourceMap.put("orderMedia", orderMedia);
            resourceMap.put("custGender", custGender);
            resourceMap.put("mediaCode", mediaCode);
            resourceMap.put("postNo", postNo);
            resourceMap.put("postSeq", postSeq);
            
            try {
                //STEP 1-5 고객정보 저장
                customerMap = insertAllianceMember(mediaType, orderRequest, req, res, resourceMap);
                
                if(null != customerMap && 0 < customerMap.size()) {
                    // 3. 고객번호가 있을 경우 주문정보 입력 진행
                    if("200".equals(String.valueOf(customerMap.get("code"))) && !CommonUtil.nvl(String.valueOf(customerMap.get("custNo"))).contentEquals("")) {
                        String custNo = "";
                        
                        custNo = String.valueOf(customerMap.get("custNo"));
                        
                        AllianceOrderRVO orderResultMap = new AllianceOrderRVO();
                        orderRequest.setJewelryEntpCode(CodeConstants.JEWELRY_ENTPCODE);
                        
                        //STEP 1-6 주문 프로세스 STEP2 진입
                        orderResultMap = orderSave(orderMedia, mediaCode, custNo, orderRequest, mediaType, payMethod, alliance, allianceOrderNo, req, res);
                        
                        if(!CommonUtil.nvl(orderResultMap).contentEquals("")) {
                            rvo = orderResultMap;
                            String orderDetail = "";
                            
                            // 주문번호로 각 주문한 상품의 순번을 가져와서 return 해야 한다.
                            String orderNo = String.valueOf(rvo.getOrderNo());
                            
                            if(!CommonUtil.nvl(orderNo).contentEquals("")) {
                                List<Map<String, Object>> orderDtList = new ArrayList<Map<String, Object>>();
                                List<String> orderDtInfoList = new ArrayList<String>();
                                
                              //STEP 1-7 주문 리턴 정보 추출
                                orderDtList = orderMapper.getOrderDtList(orderNo);
                                
                                if(null != orderDtList && 0 < orderDtList.size()) {
                                    for(int i=0; i < orderDtList.size(); i++) {
                                        String goodsCode = "";
                                        String goodsdtCode = "";
                                        String orderGseq = "";
                                        String delyType = "";
                                        String directYn = "";
                                        String orderQty = "";
                                        String gmarketOrderNo = "";
                                        String orderMakeYn = "";
                                        String installYn = "";
                                        goodsCode = String.valueOf(orderDtList.get(i).get("goodsCode"));
                                        goodsdtCode = String.valueOf(orderDtList.get(i).get("goodsdtCode"));
                                        orderGseq = String.valueOf(orderDtList.get(i).get("orderGseq"));
                                        delyType = String.valueOf(orderDtList.get(i).get("delyType"));
                                        directYn = String.valueOf(orderDtList.get(i).get("directYn"));
                                        orderQty = String.valueOf(orderDtList.get(i).get("orderQty"));
                                        gmarketOrderNo = String.valueOf(orderDtList.get(i).get("gmarketOrderNo"));
                                        orderMakeYn = String.valueOf(orderDtList.get(i).get("orderMakeYn"));
                                        installYn = String.valueOf(orderDtList.get(i).get("installYn"));
                                        
                                        for(int j=0; j < goodsList.size(); j++) {
                                            
                                            //if(goodsCode.equals(goodsList.get(j).getGoodsCode()) && goodsdtCode.equals(goodsList.get(j).getGoodsdtCode())) {
                                            // 같은 상품(상품코드와 단품코드 동일) 여러개가 장바구니에 담길 경우 구분하기위해서 주문수량도 추가 (부분취소 할 때 상품코드와 단품코드가 같으므로 구분이 안되므로) 
                                            if(goodsCode.equals(goodsList.get(j).getGoodsCode()) && goodsdtCode.equals(goodsList.get(j).getGoodsdtCode()) && orderQty.equals(Integer.toString(goodsList.get(j).getOrderQty())) && gmarketOrderNo.equals(goodsList.get(j).getOrderNo())) {
                                                logger.debug("logger.debug=======goodsCode : "+goodsCode+" , goodsdtCode : "+goodsdtCode+" , orderQty : "+orderQty+" , goodsList.get(i).getOrderQty : "+Integer.toString(goodsList.get(j).getOrderQty()));
//                                                orderDtInfoList.add(goodsList.get(j).getOrderNo() + "|"  + goodsList.get(j).getGoodsCode() + "|" + goodsList.get(j).getGoodsdtCode().replace(goodsList.get(j).getGoodsCode().substring(0, 6), "") + "|" + orderGseq + "|" + delyType + "|" + directYn + "|" + orderQty + "|" + orderMakeYn + "|" + installYn);
                                                orderDtInfoList.add(goodsList.get(j).getOrderNo() 
                                                		+ "|"  + goodsList.get(j).getGoodsCode() 
                                                		+ "|" + goodsList.get(j).getGoodsdtCode().replace(goodsList.get(j).getGoodsCode(), "") /* 20210329 상품이 7자리로 변경됨에 따라 substring 제거(굳이 필요없음) */
                                                		+ "|" + orderGseq 
                                                		+ "|" + delyType
                                                		+ "|" + directYn 
                                                		+ "|" + orderQty 
                                                		+ "|" + orderMakeYn 
                                                		+ "|" + installYn);
                                            }
                                        }
                                    }
                                }
                                
                                List<String> tmpOrderDtInfoList = new ArrayList<String>(new HashSet<String>(orderDtInfoList));
                                
                                orderDetail = tmpOrderDtInfoList.toString();
                                orderDetail = orderDetail.replace("[", "");
                                orderDetail = orderDetail.replace("]", "");
                            }
                            rvo.setOrderDetail(orderDetail);
                            rvo.setAllianceOrderNo(orderRequest.getAllianceOrderNo());
                        }
                    } else {
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        rvo.setCode("500");
                        rvo.setResult("fail");
                        rvo.setMessage("제휴회원 고객번호 생성을 실패하였습니다.");
                        return rvo;
                    }
                }
            } catch(Exception e) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                logger.error("Error : 제휴주문 생성 과정에서 에서 오류가 발생되었습니다. - " + e.toString());
                
                rvo.setCode("500");
                rvo.setResult("fail");
                rvo.setMessage("제휴주문 생성 과정에서 에서 오류가 발생되었습니다. - " + e.toString());
            }
        }
        
        return rvo;
    }
    
    public Map<String, Object> insertAllianceMember(
            String mediaType
            , AllianceOrderRequestSVO orderRequest
            , HttpServletRequest req
            , HttpServletResponse res
            , Map<String, Object> resourceMap) {
        Map<String, Object> resultMap = new HashMap<String, Object>();
        
        // 제휴회원정보 생성을 위한 기본값 세팅
        String custNo = "";
        String custGb = String.valueOf(resourceMap.get("custGb"));    // 회원 구분 코드 - 10:회원, 00:비회원 / 정상적으로 회원 가입을 진행하는 사람은 무조건 회원
        String membGb = String.valueOf(resourceMap.get("membGb"));    // 회원 등급 코드 - 기본 40(일반회원) / 회원 등급은 최초 가입시는 일반회원
        String custWarning = String.valueOf(resourceMap.get("custWarning"));    // 고객구분[C004] - 1001:신규, 2001:일반, 3002:주문주의고객, 3003:주문거절고객, 5001:자주이용고객
        String dmYn = String.valueOf(resourceMap.get("dmYn"));    // DM 수신동의
        String country = String.valueOf(resourceMap.get("country"));    // 국적 / 기본 대한민국
        String custRegiAgreeYn = String.valueOf(resourceMap.get("custRegiAgreeYn"));    //고객가입동의여부 
        //String custPositionCode = String.valueOf(resourceMap.get("custPositionCode"));    //고객지위코드 ( 00:임시고객, 10:전화고객, 20:인증고객, 30:회원, 40:제휴고객)
        String smsYn = String.valueOf(resourceMap.get("smsYn"));    // 문자 수신 유무 기본값
        String emailYn = String.valueOf(resourceMap.get("emailYn"));    // 메일 수신 유무 기본값
        String orderMedia = String.valueOf(resourceMap.get("orderMedia"));    // 제휴회원용 orderMedia 정보
        
        String custName = String.valueOf(resourceMap.get("custName"));
        String custBirth = "";
        String custGender = String.valueOf(resourceMap.get("custGender"));
        String memId = "";
        String password = "";
        String custHp = "";
        String custTel = "";
        String receiverHp = "";    // 수신자 핸드폰번호
        if(null != orderRequest) {
            custHp = orderRequest.getPhoneNo1() + orderRequest.getPhoneNo2() + orderRequest.getPhoneNo3();
            custTel = orderRequest.getPhoneNo1() + orderRequest.getPhoneNo2() + orderRequest.getPhoneNo3();
            receiverHp = orderRequest.getReceiverPhone1() + orderRequest.getReceiverPhone2() + orderRequest.getReceiverPhone3();
        }
        String custEmail = "";
        
        String receiveMethod = "07";    // 접수방법 / ACP_WAY_TP_CD / 01 - 전화, 03 - 모바일, 04 - 인터넷, 05 - ARS, 06 - TV APP, 07 - 오픈마켓, 08 - 보는ARS, 09 -간편결제, 99 - 기타
        //String mediaType = (String) customer.get("mediaType");    // 입력매체정보 / INSERT_ID, MODIFY_ID에 들어가는 값 / WEB - 인터넷, MOB - 모바일웹, APP - 모바일앱, LOOKARS - 보는ARS, ARS - 전화ARS, TVA - TV앱
        String mediaCode = String.valueOf(resourceMap.get("mediaCode"));    // 미디어코드 정보 / TCODE의 CODE_LGROUP = 'B019' / EC01 - 인터넷 ,EC02 - 혜택존 ,MC01 - 모바일, TV01 - Skylife ,TV02 - OllehTV ,TV05 - 티브로드 ,TV08 - 리빙TV ,TV09 - 오늘의쇼핑 ,TV10 - CJ헬로비전
        String channelCode = "C01";    // 채널코드 정보 / TCODE의 CODE_LGROUP = 'B017' / C01 - 일반편성, S01 - OllehTV(Seg01), S02 - OllehTV(Seg02)
        String selectAddr = "1";    // 주소유형 / 1 - 입력주소, 2 - 도로명주소, 3 - 지번주소
        
        String postNo = String.valueOf(resourceMap.get("postNo"));
        String postSeq = String.valueOf(resourceMap.get("postSeq"));
        String baseAddr = "";
        String inputAddr1 = "";
        String inputAddr2 = "";
        if(CommonUtil.nvl(inputAddr2).contentEquals("")) { inputAddr2 = ""; }
        
        String inputAddr = "";
        String fullAddr = "";
        
        String insertResult = "";
        
        String alliance = "";
        String allianceOrderNo = "";
        if(null != orderRequest) {
            alliance = orderRequest.getAlliance();
            allianceOrderNo = orderRequest.getAllianceOrderNo();
        }
        
        // 1. 고객번호 생성
        try {
            custNo = memberMapper.getCustNo();
        } catch(Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            logger.error("Error : " + e.toString());
            Map<String, Object> content = new HashMap<String, Object>();
            content.put("content", "Error : " + e.toString());
            failCsInsert(content, "", "", alliance, allianceOrderNo, "", 0, orderRequest, req, res);
            
            resultMap.put("code", "501");
            resultMap.put("result", "fail");
            resultMap.put("message", "고객번호 생성이 되지 않았습니다.");
            resultMap.put("custNo", "");
            return resultMap;
        }
        
        // 고객번호가 생성된 경우 ORD_CST_M, ORD_CST_D 테이블에 정보 입력
        if(!CommonUtil.nvl(custNo).contentEquals("")) {
            String membNo = "";
            
            Map<String, Object> insertCustomerMap = new HashMap<String, Object>();
            insertCustomerMap.put("custNo", custNo);
            insertCustomerMap.put("memId", memId);
            insertCustomerMap.put("password", password);
            insertCustomerMap.put("membNo", membNo);
            insertCustomerMap.put("custName", custName);
            insertCustomerMap.put("sex", custGender);
            insertCustomerMap.put("custEmail", custEmail);
            insertCustomerMap.put("orderMedia", orderMedia);
            
            // 생일정보 유무 / 생일정보가 있을 경우 생일이 있는 것으로 없을 경우 없는 것으로 yn값 세팅
            String birthDayYn = "";
            if(!CommonUtil.nvl(custBirth).contentEquals("")) {
                birthDayYn = "Y";
            } else {
                birthDayYn = "N";
            }
            
            insertCustomerMap.put("birthDayYn", birthDayYn);
            insertCustomerMap.put("custBirth", custBirth);
            insertCustomerMap.put("country", country);
            insertCustomerMap.put("insertId", mediaType);
            insertCustomerMap.put("modifyId", mediaType);
            //insertCustomerMap.put("custPositionCode", custPositionCode);
            
            try {
                memberMapper.insertTcustomer(insertCustomerMap);
                memberMapper.insertTcustomerD(insertCustomerMap);
                insertResult ="success";
            } catch(Exception e) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                logger.error("Error : " + e.toString());
                Map<String, Object> content = new HashMap<String, Object>();
                content.put("content", "Error : " + e.toString());
                failCsInsert(content, "", "", alliance, allianceOrderNo, "", 0, orderRequest, req, res);
                
                insertResult = "fail";
                resultMap.put("code", "503");
                resultMap.put("result", "fail");
                resultMap.put("message", "ORD_CST_M or ORD_CST_D 테이블 입력에 실패하였습니다.");
                resultMap.put("custNo", "");
                return resultMap;
            }
            
            
            // ORD_CST_M, ORD_CST_D테이블 입력에 성공한 경우 ORD_CST_ETC_D,ORD_CST_ORD_PRST_S 테이블에 정보 입력
            if(!CommonUtil.nvl(insertResult).contentEquals("") && !"fail".equals(insertResult)) {
                //String membNo = "";
                
                try {
                    //membNo = memberMapper.getMembNo();
                    
                    //if(!StringUtil.isEmptyOrWhitespace(membNo)) {
                        try {
                            // ORD_CST_ETC_D,ORD_CST_ORD_PRST_S 정보 입력용 객체 생성
                            Map<String, Object> insertCustSystemMap = new HashMap<String, Object>();    // ORD_CST_ETC_D,ORD_CST_ORD_PRST_S 테이블 입력용 객체 생성
                            insertCustSystemMap.put("custNo", custNo);
                            insertCustSystemMap.put("custGb", custGb);
                            insertCustSystemMap.put("membGb", membGb);
                            insertCustSystemMap.put("custWarning", custWarning);
                            insertCustSystemMap.put("birthDay", custBirth);
                            insertCustSystemMap.put("dmYn", dmYn);
                            insertCustSystemMap.put("modifyId", mediaType);    // insertId, modifyId 값의 경우 API로 데이트를 전달받아 입력하는 방식이므로 UI에서 매체별로 설정하여 보내줘야 함.
                            insertCustSystemMap.put("orderMedia", orderMedia);
                            insertCustSystemMap.put("custRegiAgreeYn", custRegiAgreeYn);
                            insertCustSystemMap.put("receiveMethod", receiveMethod);
                            insertCustSystemMap.put("smsYn", smsYn);
                            insertCustSystemMap.put("emailYn", emailYn);
                            memberMapper.insertTcustsystem(insertCustSystemMap);
                            memberMapper.insertTcustsystem2(insertCustSystemMap);
                            insertResult = "success";
                        } catch(Exception e) {
                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                            logger.error("Error : " + e.toString());
                            Map<String, Object> content = new HashMap<String, Object>();
                            content.put("content", "Error : " + e.toString());
                            failCsInsert(content, "", "", alliance, allianceOrderNo, "", 0, orderRequest, req, res);
                            
                            insertResult = "fail";
                            resultMap.put("code", "502");
                            resultMap.put("result", "fail");
                            resultMap.put("message", "ORD_CST_ETC_D or ORD_CST_ORD_PRST_S 테이블 입력에 실패하였습니다.");
                            resultMap.put("custNo", "");
                            return resultMap;
                        }
                        
                        
                        // ORD_CST_D 테이블 입력에 성공한 경우 ORD_CST_DLV_ADDR_D 테이블에 정보 입력
                        if(!CommonUtil.nvl(insertResult).contentEquals("") && !"fail".equals(insertResult)) {
                            Map<String, Object> insertReceiverMap = new HashMap<String, Object>();
                            insertReceiverMap.put("custNo", custNo);
                            
                            // 기본 배송지 존재유무 확인
                            //boolean chkDefaultReceiver = false;
                            int chkCnt = 0;
                            chkCnt = memberMapper.chkReceiver(insertReceiverMap);
                            logger.info("기본 배송지 존재 갯수 확인 결과 : " + chkCnt);
                            
                            if(chkCnt > 0) {
                                try {
                                    insertReceiverMap.put("defaultYn", "N");
                                    insertReceiverMap.put("useYn", "N");
                                    //insertReceiverMap.put("receiverGb", "10");
                                    memberMapper.updateReceiver(insertReceiverMap);
                                    insertResult = "success";
                                } catch(Exception e) {
                                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                    Map<String, Object> content = new HashMap<String, Object>();
                                    content.put("content", "Error : " + e.toString());
                                    failCsInsert(content, "", "", alliance, allianceOrderNo, "", 0, orderRequest, req, res);
                                    
                                    insertResult = "fail";
                                    resultMap.put("code", "504");
                                    resultMap.put("result", "fail");
                                    resultMap.put("message", "기본 배송지 정보 변경에 실패하였습니다.");
                                }
                                logger.info("기본 배송지 정보 업데이트 완료");
                            }
                            
                            // 기본 배송지가 없을 경우 신규 기본 배송지 입력 - 최초 가입 시점에는 주소를 받지 않으므로 임시주소를 생성하여 입력
                            String receiverSeq = "";
                            
                            try {
                                receiverSeq = memberMapper.getReceiverSeq(custNo);
                            } catch(Exception e) {
                                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                Map<String, Object> content = new HashMap<String, Object>();
                                content.put("content", "Error : " + e.toString());
                                failCsInsert(content, "", "", alliance, allianceOrderNo, "", 0, orderRequest, req, res);
                                
                                resultMap.put("code", "505");
                                resultMap.put("result", "fail");
                                resultMap.put("message", "배송지 일련번호 생성에 실패하였습니다.");
                            }
                            logger.info("배송지 seq 생성 완료 : " + receiverSeq);
                            
                            // 배송지 seq 값이 생성된 경우 신규 기본 배송지 정보 입력
                            if(!CommonUtil.nvl(receiverSeq).contentEquals("")) {
                                try {
                                    insertReceiverMap.put("custName", custName);
                                    insertReceiverMap.put("defaultYn", "Y");
                                    insertReceiverMap.put("useYn", "Y");
                                    //insertReceiverMap.put("receiverGb", "00");
                                    insertReceiverMap.put("receiverSeq", receiverSeq);
                                    insertReceiverMap.put("insertId", mediaType);
                                    insertReceiverMap.put("modifyId", mediaType);

                                    String custTel1 = "";
                                    String custTel2 = "";
                                    String custTel3 = "";
                                    if(!CommonUtil.nvl(custTel).contentEquals("")) {
                                        
                                        if(custTel.length() == 9) {
                                            custTel1 = custTel.substring(0, 2);
                                            custTel2 = custTel.substring(2, 5);
                                            custTel3 = custTel.substring(5, 9);
                                        } else if(custTel.length() == 10) {
                                            custTel1 = custTel.substring(0, 3);
                                            custTel2 = custTel.substring(3, 6);
                                            custTel3 = custTel.substring(6, 10);
                                        } else if(custTel.length() ==  11) {
                                            custTel1 = custTel.substring(0, 3);
                                            custTel2 = custTel.substring(3, 7);
                                            custTel3 = custTel.substring(7, 11);
                                        } else if(custTel.length() ==  12) {
                                            custTel1 = custTel.substring(0, 4);
                                            custTel2 = custTel.substring(4, 8);
                                            custTel3 = custTel.substring(8, 12);
                                        }
                                        
                                    }
                                    insertReceiverMap.put("custTel", custTel);
                                    insertReceiverMap.put("custTel1", custTel1);
                                    insertReceiverMap.put("custTel2", custTel2);
                                    insertReceiverMap.put("custTel3", custTel3);
                                    
                                    String custHp1 = "";
                                    String custHp2 = "";
                                    String custHp3 = "";
                                    if(!CommonUtil.nvl(custHp).contentEquals("")) {
                                        
                                        if(custHp.length() == 10) {
                                            custHp1 = custHp.substring(0, 3);
                                            custHp2 = custHp.substring(3, 6);
                                            custHp3 = custHp.substring(6, 10);
                                        } else if(custHp.length() == 11) {
                                            custHp1 = custHp.substring(0, 3);
                                            custHp2 = custHp.substring(3, 7);
                                            custHp3 = custHp.substring(7, 11);
                                        } else if(custHp.length() ==  12) {
                                            custHp1 = custHp.substring(0, 4);
                                            custHp2 = custHp.substring(4, 8);
                                            custHp3 = custHp.substring(8, 12);
                                        }
                                        
                                    }
                                    insertReceiverMap.put("custHp", custHp);
                                    insertReceiverMap.put("custHp1", custHp1);
                                    insertReceiverMap.put("custHp2", custHp2);
                                    insertReceiverMap.put("custHp3", custHp3);
                                    
                                    insertReceiverMap.put("postNo", postNo);
                                    insertReceiverMap.put("postSeq", postSeq);
                                    insertReceiverMap.put("inputAddr", inputAddr);
                                    insertReceiverMap.put("fullAddr", fullAddr);
                                    insertReceiverMap.put("selectAddr", selectAddr);
                                    
                                    // 우편번호가 빈 값이 아니고 우편번호값이 999999 또는 999998 이 아니면 실제 입력된 값으로 세팅
                                    // 우편번호가 999999 또는 999998 인 경우에는 빈 값으로 세팅
                                    if(!CommonUtil.nvl(postNo).contentEquals("")) {
                                        if(!("999999").equals(postNo) || !("999998").equals(postNo)) {
                                            // 지번인지, 도로명인지 구분하여 값 세팅
                                            if(!CommonUtil.nvl(selectAddr).contentEquals("") && ("1").equals(selectAddr)) {
                                                // selectAddr 이 1이면 도로명, 아니면 지번
                                                insertReceiverMap.put("roadPostNo", postNo);
                                                insertReceiverMap.put("roadPostSeq", postSeq);
                                                insertReceiverMap.put("roadPostAddr", inputAddr);
                                                insertReceiverMap.put("stdPostNo", "");
                                                insertReceiverMap.put("stdPostSeq", "");
                                                insertReceiverMap.put("stdPostAddr", "");
                                            } else {
                                                insertReceiverMap.put("roadPostNo", "");
                                                insertReceiverMap.put("roadPostSeq", "");
                                                insertReceiverMap.put("receiverRoadPostAddr", "");
                                                insertReceiverMap.put("receiverStdPost", postNo);
                                                insertReceiverMap.put("receiverStdPostSeq", postSeq);
                                                insertReceiverMap.put("receiverStdPostAddr", inputAddr);
                                            }
                                        } else {
                                            // 모든 주소값을 빈 값으로...
                                            insertReceiverMap.put("receiverRoadPost", "");
                                            insertReceiverMap.put("receiverRoadPostSeq", "");
                                            insertReceiverMap.put("roadPostAddr", "");
                                            insertReceiverMap.put("stdPostNo", postNo);
                                            insertReceiverMap.put("stdPostSeq", postSeq);
                                            insertReceiverMap.put("stdPostAddr", inputAddr);
                                        }
                                    }
                                    
                                    memberMapper.insertReceiver(insertReceiverMap);
                                    insertResult = "success";
                                    logger.info("배송지 정보 입력 완료");
                                } catch(Exception e) {
                                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                    Map<String, Object> content = new HashMap<String, Object>();
                                    content.put("content", "Error : " + e.toString());
                                    failCsInsert(content, "", "", alliance, allianceOrderNo, "", 0, orderRequest, req, res);
                                    
                                    insertResult = "fail";
                                    resultMap.put("code", "506");
                                    resultMap.put("result", "fail");
                                    resultMap.put("message", "배송지 정보 입력에 실패하였습니다.");
                                }
                                
                                // 배송지 입력까지 성공한 경우 관련 회원정보를 담아 return
                                resultMap.put("code", "200");
                                resultMap.put("result", "success");
                                resultMap.put("message", "회원정보 생성에 성공하였습니다.");
                                resultMap.put("custNo", custNo);
                                
                            } else {
                                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                resultMap.put("code", "507");
                                resultMap.put("result", "fail");
                                resultMap.put("message", "배송지 일련번호가 없습니다.");
                            }
                        }
                    /*} else {
                        Map<String, Object> errorMap = new HashMap<String, Object>();
                        Map<String, Object> content = new HashMap<String, Object>();
                        content.put("content", "MembNo 생성에 실패하였습니다.");
                        errorMap = failCsInsert(content, "", "", alliance, allianceOrderNo, "", 0, orderRequest, req, res);
                        
                        resultMap.put("code", "508");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "MembNo 생성에 실패하였습니다.");
                        resultMap.put("custNo", "");
                        return resultMap;
                    }*/
                } catch(Exception e) {
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    logger.error("Error : " + e.toString());
                    Map<String, Object> content = new HashMap<String, Object>();
                    content.put("content", "MembNo 생성에 실패하였습니다." + e.toString());
                    failCsInsert(content, "", "", alliance, allianceOrderNo, "", 0, orderRequest, req, res);
                    
                    resultMap.put("code", "508");
                    resultMap.put("result", "fail");
                    resultMap.put("message", "MembNo 생성에 실패하였습니다.");
                    resultMap.put("custNo", "");
                    return resultMap;
                }
            }
        } else {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            Map<String, Object> content = new HashMap<String, Object>();
            content.put("content", "고객번호 생성에 실패하였습니다.");
            failCsInsert(content, "", "", alliance, allianceOrderNo, "", 0, orderRequest, req, res);
            
            insertResult = "fail";
            resultMap.put("code", "501");
            resultMap.put("result", "fail");
            resultMap.put("message", "고객번호 생성에 실패하였습니다.");
            resultMap.put("custNo", "");
            return resultMap;
        }

        return resultMap;
    }
    
    public Map<String, Object> failCsInsert(Map<String, Object> infoMap, String orderNo, String custNo, String alliance, String allianceOrderNo, String goodsName, double goodsPrice, AllianceOrderRequestSVO orderRequest, HttpServletRequest req, HttpServletResponse res) {
        Map<String, Object> resultMap = new HashMap<String, Object>();
        AllianceSaveCsSVO chgReq = new AllianceSaveCsSVO();
        AllianceSaveCsRVO result = new AllianceSaveCsRVO();
        
        if(null != infoMap && 0 < infoMap.size()) {
            StringBuilder contentSb = new StringBuilder();
            String content = "";    // 주문실패 사유
            content = String.valueOf(infoMap.get("content"));
            contentSb.append("[응대 불필요]");
            // G마켓 주문번호
            contentSb.append("[제휴몰 주문번호] : ").append(allianceOrderNo);
            
            // 상품명
            contentSb.append("[주문 상품명] : ").append(goodsName);
            
            // 상품가격
            if(0 < goodsPrice) {
                contentSb.append("[주문 상품 가격] : ").append(goodsPrice);
            } else {
                contentSb.append("[주문 상품 가격] : ");
            }
            
            // 주문 실패 사유
            contentSb.append("[주문 실패 사유] : ").append(content);
            
            // G 마켓 주문자명 및 주문자 전화번호
            if(null != orderRequest) {
                contentSb.append("[제휴몰 주문자명] : ").append(orderRequest.getName());
                contentSb.append("[제휴몰 주문자 전화번호] : ").append(orderRequest.getPhoneNo1()).append("-").append(orderRequest.getPhoneNo2()).append("-").append(orderRequest.getPhoneNo3());
            } else {
                contentSb.append("[제휴몰 주문자명] : ");
                contentSb.append("[제휴몰 주문자 전화번호] : ");
            }
            
            chgReq.setChangeContent(contentSb.toString());
            chgReq.setOrdMdaTpCd(alliance);
            chgReq.setOrdId(allianceOrderNo);
            String srGu = "93";
            if(!CommonUtil.nvl(alliance).contentEquals("")){
                if(alliance.equals("GMARKET")){
                    srGu = "93";
                }else if(alliance.equals("11ST")){
                    srGu = "193";
                }else if(alliance.equals("AUCTION")){
                    srGu = "293";
                }else if(alliance.equals("COUPANG")){
                    srGu = "394";
                }else if(alliance.equals("WMP")){
                    srGu = "494";
                }else if(alliance.equals("LOTTEON")){
                    srGu = "593"; //주문실패
                }else if(alliance.equals("CAFE24") || alliance.equals("NAVER")
                		|| alliance.equals("KAKAO") || alliance.equals("QUEENIT")
                		/* cafe24 해외몰 추가 start **/
                		|| alliance.equals("SHOPIFY") || alliance.equals("SHOPIFYMY") || alliance.equals("SHOPIFYTW")
                        || alliance.equals("TMALLGL")
                        || alliance.equals("LAZADASG") || alliance.equals("LAZADAMY")
                        ){
                		/* cafe24 해외몰 추가 end **/
                	srGu = "693";
                }else if(alliance.equals("INTERPARK")) {
                    srGu = "793";
                }else if(alliance.equals("KDEAL")) {
                    srGu = "1191";
                }else if(alliance.equals("TMON")) {
                    srGu = "833";   //주문실패
                }else if(alliance.equals("SSG")) {
                    srGu = "993";   //주문실패
                }else if(alliance.equals("QUEENIT_API")) { //QUEENIT_API : 퀸잇 직접연동 추가
                    srGu = "1091";   //주문실패
                }else if(alliance.equals("FSPLUS")){
                	srGu = "1291"; //주문실패
                }else if(alliance.equals("HALFCLUB")){
                	srGu = "1391"; //주문실패
                }else if (alliance.equals("NAVER_DIR")) {
					srGu = "1491"; // 주문실패
				}else if(alliance.equals("MADLAN")) {
                    srGu = "1591";
                }
            }
            //result = csService.insertCsInfo(orderNo, custNo, srGu, "", null, chgReq, req);
            
            if("693".equals(srGu)){
            	// 사업팀의 요청으로 카페24 주문정보 인입 실패시 실패 CS를 남기지 않습니다. 2021-05-12 MOBDXDEV-196
            	result.setCode("200");
            	result.setResult("success");
            	result.setMessage("카페24 주문정보 인입 실패시 실패 CS를 남기지 않습니다.");
            	logger.info("요청으로 카페24[{}] 주문정보 인입 실패시 실패 CS를 남기지 않습니다. 주문번호[{}] 구매자번호[{}] 실패사유 : {}", alliance, orderNo, custNo, chgReq);
            }else {
            	result = csService.insertCsInfo(orderNo, custNo, srGu, "", null, chgReq, req);
            }
        } else {
            logger.error("Error : CS 정보 입력 과정에서 오류가 발생되었습니다.");
        }
        resultMap.put("code", result.getCode());
        resultMap.put("result", result.getResult());
        resultMap.put("message", result.getMessage());
        
        return resultMap;
    }
    
    @SuppressWarnings("unchecked")
    public AllianceOrderRVO orderSave(String orderMedia, String mediaCode, String custNo, AllianceOrderRequestSVO orderRequest, String mediaType, String payMethod, String alliance, String allianceOrderNo, HttpServletRequest req, HttpServletResponse res) throws RestException, CloneNotSupportedException {
    	logger.info("##### orderSave Start : {} / {}", alliance, allianceOrderNo);
    	AllianceOrderRVO rvo = new AllianceOrderRVO();
        
        AlliancePayPurchaseVO purchase = new AlliancePayPurchaseVO();
        
        List<AlliancePaySelectGoodsSVO> goodsList = new ArrayList<AlliancePaySelectGoodsSVO>();
        goodsList = orderRequest.getOrderList();
        
        String custPhoneNo = "";
        String receiverPhoneNo = "";
        String deliveryMessage = "";    // 배송메시지
        
        custPhoneNo = orderRequest.getPhoneNo1() + orderRequest.getPhoneNo2() + orderRequest.getPhoneNo3();
        receiverPhoneNo = orderRequest.getReceiverPhone1() + orderRequest.getReceiverPhone2() + orderRequest.getReceiverPhone3();
        deliveryMessage = orderRequest.getDeliveryMessage(); 
        
        // 주문시점에는 배송지에 실제 물건을 배송받을 사람의 전화번호를 넣어야 한다.
        purchase.setOrderMedia(orderMedia);
        purchase.setMediaCode(mediaCode);

        if((orderRequest.getPhoneNo1() == null || orderRequest.getPhoneNo1().length() == 0)
                && (orderRequest.getReceiverPhone1() == null || orderRequest.getReceiverPhone1().length() == 0)) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            rvo.setCode("513");
            rvo.setResult("fail");
            rvo.setMessage("연락처 정보가 없습니다.");

            return rvo;
        }
        
        if ("62".equals(orderMedia)) {
            if("MC51".equals(mediaCode)
            		|| "MC52".equals(mediaCode) 
            		|| "MC53".equals(mediaCode) 
            		|| "MC54".equals(mediaCode) 
            		|| CodeConstants.CODE_WEMAKEPRICE_MEDIACODE.equals(mediaCode) 
            		|| CodeConstants.CODE_LOTTEON_MEDIACODE.equals(mediaCode)
            		|| CodeConstants.CODE_CAFE24_NAVER_MEDIACODE.equals(mediaCode)
            		|| CodeConstants.CODE_CAFE24_CACAO_MEDIACODE.equals(mediaCode)
            		|| CodeConstants.CODE_INTERPARK_MEDIACODE.equals(mediaCode)
            		|| CodeConstants.CODE_KDEAL_MEDIACODE.equals(mediaCode)
            		|| CodeConstants.CODE_TMON_MEDIACODE.equals(mediaCode)
            		|| CodeConstants.CODE_SSG_MEDIACODE.equals(mediaCode)
            		|| CodeConstants.CODE_HALFCLUB_MEDIACODE.equals(mediaCode)
            		|| CodeConstants.CODE_FSPLUS_MEDIACODE.equals(mediaCode)
              		 /* cafe24 해외몰 추가 start **/
               		|| CodeConstants.CODE_CAFE24_SHOPIFY_MEDIACODE.equals(mediaCode)
                    || CodeConstants.CODE_CAFE24_SHOPIFYMY_MEDIACODE.equals(mediaCode)
                    || CodeConstants.CODE_CAFE24_SHOPIFYTW_MEDIACODE.equals(mediaCode)
               		|| CodeConstants.CODE_CAFE24_TMALLGL_MEDIACODE.equals(mediaCode)
                    || CodeConstants.CODE_CAFE24_LAZADASG_MEDIACODE.equals(mediaCode)
                    || CodeConstants.CODE_CAFE24_LAZADAMY_MEDIACODE.equals(mediaCode)
               		 /* cafe24 해외몰 추가 end **/
                    || CodeConstants.CODE_CAFE24_QUEENIT_MEDIACODE.equals(mediaCode)
                    || CodeConstants.CODE_MADLAN_MEDIACODE.equals(mediaCode)
            		) {
                purchase.setMediaGb(CodeConstants.MOBILE_ALLIANCE_MEDIA_GB);
                purchase.setOrderId(CodeConstants.MOBILE_ALLIANCE_ID);
            } else {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                logger.error("{}", "잘못된 요청입니다.[" + orderMedia + ", [" + mediaCode + "]");
                Map<String, Object> content = new HashMap<String, Object>();
                content.put("content", "잘못된 요청입니다.[" + orderMedia + ", [" + mediaCode + "]");
                failCsInsert(content, "", custNo, alliance, allianceOrderNo, "", 0, orderRequest, req, res);
                
                rvo.setCode("420");
                rvo.setResult("fail");
                rvo.setMessage("잘못된 요청입니다.[" + orderMedia + ", [" + mediaCode + "]");
                return rvo;
            }
        } else {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            logger.error("{}", "잘못된 요청입니다.[" + orderMedia + ", [" + mediaCode + "]");
            Map<String, Object> content = new HashMap<String, Object>();
            content.put("content", "잘못된 요청입니다.[" + orderMedia + ", [" + mediaCode + "]");
            failCsInsert(content, "", custNo, alliance, allianceOrderNo, "", 0, orderRequest, req, res);
            
            rvo.setCode("420");
            rvo.setResult("fail");
            rvo.setMessage("잘못된 요청입니다.[" + orderMedia + ", [" + mediaCode + "]");
            return rvo;
        }
        
        AlliancePayMemberRVO member =  new AlliancePayMemberRVO();
        
        try {
            //STEP 2-1 고객 정보 추출
            member = memberMapper.selectPayMemberBaseInfo(custNo);
        } catch(Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            logger.error("Error : 회원정보를 가져오는 과정에서 오류가 발생되었습니다. - " + e.toString());
            Map<String, Object> content = new HashMap<String, Object>();
            content.put("content", "Error : 회원정보를 가져오는 과정에서 오류가 발생되었습니다. - " + e.toString());
            failCsInsert(content, "", custNo, alliance, allianceOrderNo, "", 0, orderRequest, req, res);
            
            rvo.setCode("510");
            rvo.setResult("fail");
            rvo.setMessage("회원정보를 가져오는 과정에서 오류가 발생되었습니다." + e.toString());
            return rvo;
        }
        
        AlliancePayPurchaseRequestRVO inputRequest = null;
        
        String membGb = "XX"; // 회원 등급
        //int usableSaveamt = 0; // 사용가능한 적립금

        String goodsCode = ""; // 상품코드
        String dpPrdId = ""; // 전시상품 코드
        double goodsMarginRate = 0; // 상품 마진율
        double goodsMarginMinPrice = 0;    // 상품 마진율 적용시 최소 이익금액 2016-12-27 by Andrew Kim
        //double membGbDcRate = 0; // 회원등급별 할인율
        //double membGbSaveamtRate = 0; // 회원등급별 추가 적립율

        //int useabelCouponCount = 0; // 현 주문에 사용가능한 쿠폰 수
        //int useableDoubleCouponCount = 0;    // 현 주문에 사용가능한 중복 쿠폰 수

        List<AlliancePayOrderGoodsInfoRVO> orderGoodsList = new ArrayList<AlliancePayOrderGoodsInfoRVO>();
        //List<Map<String, Object>> entpGoodsList = new ArrayList<Map<String, Object>>();    // 업체별로 상품담기
        AlliancePayOrderGoodsInfoRVO orderGoods = null;

        // 사은품 프로모션
        List<PayGiftGoodsVO> goodsPromo10 = new ArrayList<PayGiftGoodsVO>();
        // 가격할인 프로모션
        PayPromoVO goodsPromo30 = new PayPromoVO();
        // 그외 프로모션
        List<PayPromoVO> goodsPromoList = null;

        //STEP 2-2 배송지 정보 설정
        if (null != member) {
            membGb = member.getMembGb();

            inputRequest = new AlliancePayPurchaseRequestRVO();
            inputRequest.setCustName(member.getCustName());
            inputRequest.setCustTel1(orderRequest.getPhoneNo1());
            inputRequest.setCustTel2(orderRequest.getPhoneNo2());
            inputRequest.setCustTel3(orderRequest.getPhoneNo3());
            inputRequest.setBuyerTel(inputRequest.getCustTel1() + inputRequest.getCustTel2() + inputRequest.getCustTel3());
            inputRequest.setReceiverHp1(orderRequest.getPhoneNo1());
            inputRequest.setReceiverHp2(orderRequest.getPhoneNo2());
            inputRequest.setReceiverHp3(orderRequest.getPhoneNo3());
            inputRequest.setEmail(member.getEmailAddr());
            inputRequest.setSinglePaymentYn("N");
            inputRequest.setBankExpireDate(CodeConstants.CODE_CUSTOMER_BANKEXPIREDATE);
            inputRequest.setBuyername(member.getCustName());
            inputRequest.setMemId(member.getMemId());
            
            inputRequest.setInputPost(CommonUtil.nvl(member.getReceiverPost()).contentEquals("") ? "" : member.getReceiverPost());
            inputRequest.setInputPostSeq(CommonUtil.nvl(member.getReceiverPostSeq()).contentEquals("") ? "" : member.getReceiverPostSeq());
            inputRequest.setInputAddr(CommonUtil.nvl(member.getReceiverBase()).contentEquals("") ? "" : member.getReceiverBase());
            inputRequest.setInputCustAreaGb(CommonUtil.nvl(member.getReceiverCustAreaGb()).contentEquals("") ? "" : member.getReceiverCustAreaGb());
            inputRequest.setInputDetail(CommonUtil.nvl(member.getReceiverPostAddr()).contentEquals("") ? "" : member.getReceiverPostAddr());
            
            inputRequest.setJibunPost(CommonUtil.nvl(member.getReceiverStdPost()).contentEquals("") ? "" : member.getReceiverStdPost());
            inputRequest.setJibunPostSeq(CommonUtil.nvl(member.getReceiverStdPostSeq()).contentEquals("") ? "" : member.getReceiverStdPostSeq());
            inputRequest.setJibunAddr(CommonUtil.nvl(member.getReceiverStdBase()).contentEquals("") ? "" : member.getReceiverStdBase());
            inputRequest.setJibunCustAreaGb(CommonUtil.nvl(member.getReceiverStdCustAreaGb()).contentEquals("") ? "" : member.getReceiverStdCustAreaGb());
            inputRequest.setJibunDetail(CommonUtil.nvl(member.getReceiverStdPostAddr()).contentEquals("") ? "" : member.getReceiverStdPostAddr());
            
            inputRequest.setRoadPost(CommonUtil.nvl(member.getReceiverRoadPost()).contentEquals("") ? "" : member.getReceiverRoadPost());
            inputRequest.setRoadPostSeq(CommonUtil.nvl(member.getReceiverRoadPostSeq()).contentEquals("") ? "" : member.getReceiverRoadPostSeq());
            inputRequest.setRoadAddr(CommonUtil.nvl(member.getReceiverRoadBase()).contentEquals("") ? "" : member.getReceiverRoadBase());
            inputRequest.setRoadCustAreaGb(CommonUtil.nvl(member.getReceiverRoadCustAreaGb()).contentEquals("") ? "" : member.getReceiverRoadCustAreaGb());
            inputRequest.setRoadDetail(CommonUtil.nvl(member.getReceiverRoadPostAddr()).contentEquals("") ? "" : member.getReceiverRoadPostAddr());
            
            String selectAddr = member.getSelectAddr();
            // 받는사람 이름은 입력받은 이름으로 넣어준다.
            inputRequest.setReceiverName(orderRequest.getName());
            
            // 회원 기본정보 확인 내용중 우편번호가 있으면서 999999, 999998 이 아닌 경우에는 회원정보에서 가져온 주소 사용
            // 우편번호가 없거나 999999, 999998인 경우에는 입력받은 주소로 사용
            if("999999".equals(member.getReceiverPost()) || "999998".equals(member.getReceiverPost())) {
                // 회원정보의 우편번호가 999999, 999998인 경우 입력받은 주소 정보로 주소정제 서버에 확인하여 정보를 가져와 세팅
                inputRequest.setInputPost("");
                inputRequest.setInputPostSeq("");
                inputRequest.setInputAddr("");
                inputRequest.setInputCustAreaGb("");
                inputRequest.setInputDetail("");
                inputRequest.setSelectAddr("1");
                inputRequest.setCustName(member.getCustName());
                inputRequest.setCustTel1(orderRequest.getPhoneNo1());
                inputRequest.setCustTel2(orderRequest.getPhoneNo2());
                inputRequest.setCustTel3(orderRequest.getPhoneNo3());
                inputRequest.setBuyerTel(inputRequest.getCustTel1() + inputRequest.getCustTel2() + inputRequest.getCustTel3());
                inputRequest.setReceiverHp1(orderRequest.getPhoneNo1());
                inputRequest.setReceiverHp2(orderRequest.getPhoneNo2());
                inputRequest.setReceiverHp3(orderRequest.getPhoneNo3());
                
                if(!custPhoneNo.equals(receiverPhoneNo)) {
                    inputRequest.setReceiverHp1(orderRequest.getReceiverPhone1());
                    inputRequest.setReceiverHp2(orderRequest.getReceiverPhone2());
                    inputRequest.setReceiverHp3(orderRequest.getReceiverPhone3());
                }
                
                inputRequest.setEmail(member.getEmailAddr());
                inputRequest.setSinglePaymentYn("N");
                inputRequest.setBankExpireDate(CodeConstants.CODE_CUSTOMER_BANKEXPIREDATE);
                inputRequest.setBuyername(member.getCustName());
                inputRequest.setMemId(member.getMemId());
                inputRequest.setReceiverName(orderRequest.getName());    // 배송을 받는 사람 이름은 입력받은 이름으로 넣어준다.
                
                String addr = orderRequest.getAddr1();
                String postNo = orderRequest.getPostNo();
                
                if(!CommonUtil.nvl(postNo).contentEquals("")) {
                    if(postNo.contains("-")) {
                        postNo = postNo.replace("-", "");
                    }
                }
                
                Map<String, Object> addressMap = new HashMap<String, Object>();
                if(!CommonUtil.nvl(addr).contentEquals("")) {
            
                    AllianceAddrZipRVO postMap = new AllianceAddrZipRVO();
                    String dong = "";
                    
                    //STEP 2-3 우편번호 조회 (도서산간,제주 여부 이곳에서 가져옴)
                    postMap = memberMapper.getRecentPostSeqForPostNo(postNo);
                    
                    // 2018.04.10  주소정제서버 타지않도록 변경 
                    // selectAddr 은 무조건 1(입력주소) 로 세팅한다.(제휴사에서 넘어오는주소로는 도로명인지 지번인지 알 수 없으므로)
                    String postCustAreaGb = "";
                    String postSelectAddr = "1";    // 입력주소
                    if(!CommonUtil.nvl(postMap).contentEquals("")) {
                        //String postSeq = String.valueOf(postMap.getZipNoSeq());
                        postCustAreaGb = String.valueOf(postMap.getDlvArTpCd());
                    } else {
                        postCustAreaGb = "10";//우편번호 조회가 되지 않으면  10세팅(2019-11-06)
                    }
                    
                    // 2018.04.23 
                    // 동주소 :  경기도 화성시 동탄반석로 279(석우동, 동탄 예당마을 우미린제일풍경채) 상세주소 : 101동 101호 
                    // 위처럼 들어올 때 우리회사에서는 건물번호 가 상세주소에 저장되는데 타사(오픈마켓) 중에 건물번호가 동주소에 있는경우가 있어서 
                    // 결론은 ....receiver_post_Seq_addr 에 들어가는주소가너무길어서 scm에 넘길때 제대로 안된다함 그래서 괄호부분을 들어내서 상세주소로 옮김
                    // 동주소 : 경기도 화성시 동탄반석로 279   상세주소 : 101동 101호(석우동, 동탄 예당마을 우미린제일풍경채)
                    String seqAddr = orderRequest.getAddr2();
                    String detailAddr = orderRequest.getAddr3();
                    String detailAddrVal = orderRequest.getAddr3();
                    String tempAddr = "";
                    if(seqAddr.indexOf("(")> -1 && seqAddr.indexOf(")")> -1){
                        int index1 = seqAddr.indexOf("(", 1);
                        int index2 = seqAddr.lastIndexOf(")");
                        tempAddr = seqAddr.substring(index1, index2+1);
                        seqAddr = seqAddr.substring(0, index1);
                        detailAddr = detailAddrVal + tempAddr;
                    }
                    
                    inputRequest.setInputPost(orderRequest.getPostNo());
                    //inputRequest.setInputPostSeq(postSeq);
                    inputRequest.setInputAddr(detailAddrVal);
                    inputRequest.setInputPostSeqAddr(seqAddr);
                    inputRequest.setInputCustAreaGb(postCustAreaGb);
                    
                    inputRequest.setInputDetail(detailAddr);
                    
                    inputRequest.setFullAddr(addr);
                    inputRequest.setSelectAddr(postSelectAddr);
                    
                }else{
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    rvo.setCode("513");
                    rvo.setResult("fail");
                    rvo.setMessage("주소정보가 없습니다.");
                    
                    return rvo;
                }
            }
            
            // 주문서 입력용 정보 생성
            // 최초 현금영수증 소득공제로 세팅
            inputRequest.setCashReceiptReqeustGb("1"); //최초 주문/결제 진입시 Default로 소득공제로 선택 
            inputRequest.setCashReceiptReqeustNo(member.getReceiverHp1() + member.getReceiverHp2() + member.getReceiverHp3());
            
            // 주문할 상품의 상태 확인
            List<AlliancePaySelectGoodsSVO> tmpOrderList = new ArrayList<AlliancePaySelectGoodsSVO>();
            AlliancePaySelectGoodsSVO tmpOg = null;
            
            for (AlliancePaySelectGoodsSVO og : goodsList) {
                goodsCode = og.getGoodsCode();
                String goodsName = "";    // 상품명
                double goodsPrice = 0;
                
                //STEP 2-4 금액시퀀스 추출 (G마켓은 제휴사에서 제공한 SEQ를 활용하고 나머지 제휴사는 최신 SEQ를 가져옴)
                // goodspriceseq 값이 없을 경우 (11번가는 goodspriceseq를 주지 않음) DB에서 상품코드로 goodspriceseq값 확인하여 사용 2017-12-01
                // 쿠팡의 경우는 tgoodsprice 가 변경되어도 다른값이 같이 안바뀌면 가격시퀀스정보는 변경되지않는다 그래서 쿠팡의 경우는 무조건 goodsPriceSeq를 따로조회해서 처리한다. 2018-06-21 
                if(CommonUtil.nvl(og.getGoodsPriceSeq()).contentEquals("") || alliance.equals("COUPANG")) {
                    String goodsPriceSeq = "";
                    Map<String, Object> goodsPriceMap = new HashMap<String, Object>();
                    
                    SalePriceHistoryVO lastPriceHistory = goodsDspDbMapper.selectLastSalePriceHistory(alliance, og.getDpPrdId(), orderRequest.getAllOrdDate());

                    // 혼합상품중 하위상품일때
                    if (lastPriceHistory != null && goodsCode != null && !goodsCode.equals(og.getDpPrdId())){
                        lastPriceHistory = goodsDspDbMapper.selectLastSalePrice(goodsCode, orderRequest.getAllOrdDate(), lastPriceHistory.getSlPc());
                    }

                    PromotionHistoryVO lastPromotionHistory = goodsDspDbMapper.selectLastPromotionHistory(alliance, og.getDpPrdId(), orderRequest.getAllOrdDate());
                    
                    //TAMS 관리 제휴사인 경우 TAMS 테이블 기준으로 가격, 할인 정보 재조회
					if (alliance.equals("HALFCLUB") || alliance.equals("FSPLUS") || alliance.equals("NAVER_DIR")) {
						lastPriceHistory = goodsDspDbMapper.selectLastSalePriceHistoryForTams(alliance,
							og.getDpPrdId(), orderRequest.getAllOrdDate());

						lastPromotionHistory = goodsDspDbMapper.selectLastPromotionHistoryForTams(alliance,
							og.getDpPrdId(), orderRequest.getAllOrdDate());
					}
					
					
                    if (lastPriceHistory != null && lastPromotionHistory != null){
                        logger.info("{} last sale price history exists", ConvertUtil.objectToJson(lastPriceHistory));
                        goodsPriceMap.put("goodsPriceSeq", lastPriceHistory.getPrdPcSeq());

                        if (CodeConstants.CODE_AUCTION_MEDIACODE.equals(mediaCode) || CodeConstants.CODE_GMARKET_MEDIACODE.equals(mediaCode)){
                            if (!"Y".equals(goodsDspDbMapper.isValidPromotion(orderRequest.getAllOrdDate(), lastPromotionHistory.getPmtNo()))){
                                logger.info("이베이 프로모션 종료됨 할인 제외 처리, 주문번호 : {}", orderRequest.getAllianceOrderNo());
                                lastPromotionHistory.setPmtNo(null);
                                lastPromotionHistory.setDsnAmt(new BigDecimal("0"));
                                lastPromotionHistory.setArsDsnAmt(new BigDecimal("0"));
                            }
                        }

                        og.setLastSalePrice(lastPriceHistory);
                        og.setLastPromotion(lastPromotionHistory);
                    } else {
                        logger.info("{} last sale price history not exists", og.getDpPrdId());
                        goodsPriceMap = orderMapper.getGoodsPriceInfo(goodsCode, "");
                    }

                    logger.info("001. price map size : " + goodsPriceMap.size());
                    
                    if(null != goodsPriceMap && 0 < goodsPriceMap.size()) {
                    	logger.info("002. price map size : " + goodsPriceMap.size());
                        goodsPriceSeq = String.valueOf(goodsPriceMap.get("goodsPriceSeq"));
                        
                        // goodspriceseq 확인을 위한 정보가 있고 goodspriceseq 값이 있을 경우 해당값 세팅
                        if(!CommonUtil.nvl(goodsPriceSeq).contentEquals("")) {
                            og.setGoodsPriceSeq(goodsPriceSeq);
                        } else {
                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                            logger.error("Error : 상품 가격의 일련번호가 없습니다.");
                            Map<String, Object> content = new HashMap<String, Object>();
                            content.put("content", "Error : 상품 가격의 일련번호가 없습니다.");
                            failCsInsert(content, "", custNo, alliance, allianceOrderNo, "", 0, orderRequest, req, res);
                            
                            rvo.setCode("513");
                            rvo.setResult("fail");
                            rvo.setMessage("상품 가격의 일련번호가 없습니다.");
                            return rvo;
                        }
                    } else {
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        logger.error("Error : 상품 가격의 일련번호 확인에 필요한 상품정보가 없습니다.");
                        Map<String, Object> content = new HashMap<String, Object>();
                        content.put("content", "Error : 상품 가격의 일련번호 확인에 필요한 상품정보가 없습니다.");
                        failCsInsert(content, "", custNo, alliance, allianceOrderNo, "", 0, orderRequest, req, res);
                        
                        rvo.setCode("513");
                        rvo.setResult("fail");
                        rvo.setMessage("상품 가격의 일련번호 확인에 필요한 상품정보가 없습니다.");
                        return rvo;
                    }
                }
                
                //유효성 체크 위해 조회
                logger.info("003. goodspriceseq : " + og.getGoodsPriceSeq());
                AlliancePayGoodsRVO goods = goodsMapper.selectPayGoods(orderMedia, mediaCode, membGb, og.getGoodsCode(), member.getEmYn(), purchase.getMediaGb(), "", og.getGoodsPriceSeq());
                if (null != goods) {
                    goodsName = goods.getMobileGoodsName();
                    goodsPrice = goods.getSalePrice();

                    tmpOrderList.add(og);

                    int orderQty = 0;
                    orderQty = og.getOrderQty();
                    
                    if(orderQty < goods.getOrderMinQty()) {
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        Map<String, Object> content = new HashMap<String, Object>();
                        content.put("content", "본 상품의 최소구매수량은 " + goods.getOrderMinQty() + "개 입니다.");
                        failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                        
                        rvo.setCode("421");
                        rvo.setResult("fail");
                        rvo.setMessage("본 상품의 최소구매수량은 " + goods.getOrderMinQty() + "개 입니다.");
                        return rvo;
                    }
                    
                } else {
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    logger.error("{}", "판매중인 상품이 아닙니다.[" + goodsCode + "]");
                    Map<String, Object> content = new HashMap<String, Object>();
                    content.put("content", "판매중인 상품이 아닙니다.[" + goodsCode + "]");
                    failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                    
                    rvo.setCode("423");
                    rvo.setResult("fail");
                    rvo.setMessage("판매중인 상품이 아닙니다.");
                    return rvo;
                }
            }
            
            goodsList = new ArrayList<AlliancePaySelectGoodsSVO>();
            goodsList = tmpOrderList;
            
            // 주문 관련 테이블에 저장할 상품정보 생성
            for (AlliancePaySelectGoodsSVO og : goodsList) {
                goodsPromo10 = new ArrayList<PayGiftGoodsVO>();
                goodsPromo30 = new PayPromoVO();
                
                dpPrdId = og.getDpPrdId();
                goodsCode = og.getGoodsCode();
                String goodsName = "";
                double goodsPrice = 0;
                
                if (null != og.getGifts() && 0 < og.getGifts().size()) {
                    og.setGiftListCount(og.getGifts().size());
                }
                
                /* 상품 정보 조회 */
                AlliancePayGoodsRVO goods = goodsMapper.selectPayGoods(orderMedia, mediaCode, membGb, og.getGoodsCode(), member.getEmYn(), purchase.getMediaGb(), "", og.getGoodsPriceSeq());
                
                if (null != goods) {
                    
                    goodsName = goods.getMobileGoodsName();
                    goodsPrice = goods.getSalePrice();
                    
                    if ("Y".equals(goods.getOrderMediaSaleYn())) {//WHL_ORD_MDA_YN전체주문매체여부 
                        if ("N".equals(goods.getSaleDurYn())) {//SL_BGN_DTM ~ SL_CL_DTM판매기간미포함
                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                            logger.error("{}", goods.getMobileGoodsName() + "은 판매중인 상품이 아닙니다.[" + goodsCode + "]");
                            Map<String, Object> content = new HashMap<String, Object>();
                            content.put("content", goods.getMobileGoodsName() + "은 판매중인 상품이 아닙니다.[" + goodsCode + "]");
                            failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                            
                            rvo.setCode("423");
                            rvo.setResult("fail");
                            rvo.setMessage(goods.getMobileGoodsName() + "은 판매중인 상품이 아닙니다.");
                            return rvo;
                        }
                        
                        og.setTotalOrderQty(getCalGoodsSumOrderqty(og, goodsList));
                        
                        String shipOrderMsg = "";
                        if ("A".equals(goods.getShipCostFlag())) {//DLVF_PLCY_CLSF_CD배송비정책유형코드
                            if (0 < goods.getAddOrdCostAmt()) {//ISMN_DLVF도서산간배송비
                                shipOrderMsg = "";
                            } else {
                                shipOrderMsg = "무료배송";
                            }
                        } else if ("B".equals(goods.getShipCostFlag())) {
                            shipOrderMsg = "";
                        } else {
                            shipOrderMsg = "";
                        }
                        goods.setShipOrderMsg(shipOrderMsg);
                        goods.setNorestMonths(StringUtil.getNorestAllotMonthsNumber(goods.getNorestAllotMonths()));
                        
                        String entpMasterCode = orderMapper.selectEntpMasterCode(goods.getEntpCode());
                        goods.setEntpMasterCode(entpMasterCode);
                        
                        purchase.setJewelryGoodsYN("Y");
                        purchase.setEcouponMhowsGoodsYN("Y");
                        
                        PayGoodsdtVO goodsdt = goodsMapper.selectPayGoodsdtByGoodsCode(goodsCode, og.getGoodsdtCode(), goods.getStockChkPlace());
                        
                        //STEP 2-6 가격할인정보 설정 및, 여러 조건에 의해 판매 가능 여부 체크함(매체 판매 가능여부, 판매종료등등..)
                        if (null != goodsdt) {
                            orderGoods = new AlliancePayOrderGoodsInfoRVO();
                            /* cafe24 해외몰 추가 start **/
                            //해외몰 (쇼피)의 경우 영세로 인입 - 정책으로 설정됨 (https://wiki.kthcorp.com/pages/viewpage.action?pageId=67833262)
                            if(CodeConstants.CODE_CAFE24_SHOPIFY_MEDIACODE.equals(mediaCode)||CodeConstants.CODE_CAFE24_SHOPIFYMY_MEDIACODE.equals(mediaCode)||CodeConstants.CODE_CAFE24_SHOPIFYTW_MEDIACODE.equals(mediaCode)
                                ||CodeConstants.CODE_CAFE24_TMALLGL_MEDIACODE.equals(mediaCode)
                                ||CodeConstants.CODE_CAFE24_LAZADASG_MEDIACODE.equals(mediaCode)||CodeConstants.CODE_CAFE24_LAZADAMY_MEDIACODE.equals(mediaCode)
                            ) {
                            	// 해외몰 직매입 위수탁의 경우 금액을 별도로 책정함
                            	if(goods.getBuyDivCode().equals("00")||goods.getBuyDivCode().equals("20")){ //00:직매입 , 20: 위수탁
                            		if(StringUtils.isEmpty(og.getOrdAmt())){
                                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                        logger.error("{}", goods.getMobileGoodsName() + "에 대한 주문 금액이 입력되지 않았습니다.(쇼피 티몰 직매입/위수탁의 경우 필수)[" + goodsCode + "]");
                                        Map<String, Object> content = new HashMap<String, Object>();
                                        content.put("content", goods.getMobileGoodsName() + "에 대한 주문 금액이 입력되지 않았습니다.[" + goodsCode + "]");
                                        failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                                        
                                        rvo.setCode("513");
                                        rvo.setResult("fail");
                                        rvo.setMessage(goods.getMobileGoodsName() + "에 대한 주문 금액이 입력되지 않았습니다.(쇼피 티몰 직매입/위수탁의 경우 필수)");
                                        return rvo;
                            		}
                            	}
                            	double exchangeRate = 0;
                            	
                            	//전일 환율 조회
	                			exchangeRate = goodsMapper.selectDirectExchangeRate(og.getCurrency()); 
	                				
	                			if(exchangeRate <= 0) {
	                                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
	                                logger.error("{} 에 대한 환율정보가 확인되지 않습니다. 상품 코드 : {}, 통화구분코드 : {}", goods.getMobileGoodsName(), goodsCode, og.getCurrency());
	                                Map<String, Object> content = new HashMap<String, Object>();
	                                content.put("content", goods.getMobileGoodsName() + "에 대한 환율정보가 확인되지 않습니다.[" + goodsCode + "]" + "통화구분코드 : " + og.getCurrency());
	                                failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
	                                
	                                rvo.setCode("513");
	                                rvo.setResult("fail");
	                                rvo.setMessage(goods.getMobileGoodsName() + "에 대한 환율정보가 확인되지 않습니다.[" + goodsCode + "]");
	                                return rvo;
	                			}

	                    		/* 입금 금액에 환율을 곱한 값을 사용 */
	                			orderGoods.setCrncyExrt(exchangeRate); //통화 환율
	                			orderGoods.setCrncyTpCd(og.getCurrency()); //국가의 통화구분 코드
	                			orderGoods.setFncyPayAmt(Double.parseDouble(og.getOrdAmt())); //제휴사 결제금액
	                			orderGoods.setPrsClsfCd(goods.getBuyDivCode());// 매입유형코드(00:직매입, 10:특약매입, 20:위수탁")
                            	
                            	goods.setTaxYn("2");
                            }
                            /* cafe24 해외몰 추가 end **/
                            
                            // 대표(전시)상품코드 추가 : https://jira.ktalpha.com/browse/MOBDXDEV-327
                            if(StringUtils.isNotEmpty(og.getDpPrdId())) {
                            	orderGoods.setDpPrdId(og.getDpPrdId()); //대표상품코드
                            } else { //대표 상품코드가 넘어오지 않은경우 하위 상품코드를 세팅
                            	orderGoods.setDpPrdId(og.getGoodsCode()); //하위 상품코드
                            }
                            
                            orderGoods.setGoods(goods);
                            orderGoods.setTotalOrderQty(og.getTotalOrderQty());
                            
                            // gmarket 주문번호가 입력될 수 있도록 세팅해준다.
                            orderGoods.setGmarketOrderNo(og.getOrderNo());
                            //SHOP구분코드(10:방송,20:온라인)
                            orderGoods.setShpTpCd(og.getShpTpCd());
                            //주문수량코드(1:실재고수량 2:공급계획수량 3:주문가능수량)
                            orderGoods.setOrdQtyTpCd(goodsdt.getOrdQtyTpCd());
                            //공급계획ID
                            orderGoods.setSplyPlanId(com.kth.nkshop.emc.common.util.StringUtil.defaultString(goodsdt.getSplyPlanId(),""));
                            //공급계획상세일련번호
                            orderGoods.setSplyPlanDtlSeq(com.kth.nkshop.emc.common.util.StringUtil.defaultString(goodsdt.getSplyPlanDtlSeq(),""));
                            
                            if (0 < goodsdt.getOrderAbleCount()) {
                                if (og.getOrderQty() <= goodsdt.getOrderAbleCount()) {
                                    if("00".equals(goodsdt.getSaleGb())){//SL_STS_CD-판매상태코드
                                        orderGoods.setOrderQty(og.getOrderQty());
                                        orderGoods.setGoodsdtCode(goodsdt.getGoodsdtCode());
                                        orderGoods.setGoodsdtInfo(goodsdt.getGoodsdtInfo());
                                        
                                        // 상품의 마진율 계산
                                        goodsMarginRate = orderMapper.selectPayGoodsMarginRate(goodsCode);
                                        
                                        goodsMarginMinPrice = (goods.getSalePrice() * goodsMarginRate) / 100;    // 상품의 판매가와 마진율을 곱하여 최소 마진 금액을 확인한다. - 프로모션 적용시 이 금액보다 작으면 해당 프로모션은 적용 대상에서 제외한다. 2016-12-27 by Andrew Kim
                                        goodsMarginMinPrice = goods.getSalePrice() - goodsMarginMinPrice;
                                        orderGoods.setGoodsMarginRate(goodsMarginRate);
                                        
                                        // 상품의 가격정보조회 - saleMedia를 찾기 위한 조회
                                        String saleMedia = "";
                                        Map<String, Object> goodsPriceMap = new HashMap<String, Object>();

                                        if (og.getLastSalePrice() != null && og.getLastPromotion() != null){
                                            logger.info("{} last sale price history 2 exists", og.getDpPrdId());
                                            goodsPriceMap.put("salePrice", og.getLastSalePrice().getSlPc());
                                            goodsPriceMap.put("buyCost", og.getLastSalePrice().getPrsCost());
                                        } else {
                                            logger.info("{} last sale price history 2 not exists", og.getDpPrdId());
                                            goodsPriceMap = orderMapper.getGoodsPriceInfo(goodsCode, og.getGoodsPriceSeq());    // 상품 가격 조회 시 상품 가격의 일련번호가 있을 경우에는 해당 일련번호를 함께 사용하여 조회하도록 수정 2020-04-20 by Andrew Kim
                                        }

                                        orderGoods.setBuyCost(new BigDecimal(goodsPriceMap.get("buyCost").toString()).doubleValue());

                                        // saleMedia는 매체에 따라 설정을 해주어야 한다. - 2017-02-18 by Andrew Kim
                                        if("EC01".equals(mediaCode)) {
                                            saleMedia = "61";
                                        } else if("MC01".equals(mediaCode) || "MC04".equals(mediaCode) || "MC06".equals(mediaCode)) {
                                            saleMedia = "65";
                                        } else if("MC51".equals(mediaCode) 
                                        		|| "MC52".equals(mediaCode) 
                                        		|| "MC53".equals(mediaCode) 
                                        		|| "MC54".equals(mediaCode) 
                                        		|| CodeConstants.CODE_WEMAKEPRICE_MEDIACODE.equals(mediaCode) 
                                        		|| CodeConstants.CODE_LOTTEON_MEDIACODE.equals(mediaCode)
                                        		|| CodeConstants.CODE_CAFE24_NAVER_MEDIACODE.equals(mediaCode) 
                                        		|| CodeConstants.CODE_CAFE24_CACAO_MEDIACODE.equals(mediaCode)
                                        		|| CodeConstants.CODE_INTERPARK_MEDIACODE.equals(mediaCode)
                                        		|| CodeConstants.CODE_KDEAL_MEDIACODE.equals(mediaCode)
                                        		|| CodeConstants.CODE_TMON_MEDIACODE.equals(mediaCode)
                                        		|| CodeConstants.CODE_SSG_MEDIACODE.equals(mediaCode)
                                        		|| CodeConstants.CODE_HALFCLUB_MEDIACODE.equals(mediaCode)
                                        		|| CodeConstants.CODE_FSPLUS_MEDIACODE.equals(mediaCode)
                                                || CodeConstants.CODE_MADLAN_MEDIACODE.equals(mediaCode)
                                          		 /* cafe24 해외몰 추가 start **/
                                           		|| CodeConstants.CODE_CAFE24_SHOPIFY_MEDIACODE.equals(mediaCode)
                                                || CodeConstants.CODE_CAFE24_SHOPIFYMY_MEDIACODE.equals(mediaCode)
                                                || CodeConstants.CODE_CAFE24_SHOPIFYTW_MEDIACODE.equals(mediaCode)
                                           		|| CodeConstants.CODE_CAFE24_TMALLGL_MEDIACODE.equals(mediaCode)
                                                || CodeConstants.CODE_CAFE24_LAZADASG_MEDIACODE.equals(mediaCode)
                                                || CodeConstants.CODE_CAFE24_LAZADAMY_MEDIACODE.equals(mediaCode)
                                           		 /* cafe24 해외몰 추가 end **/
                                                || CodeConstants.CODE_CAFE24_QUEENIT_MEDIACODE.equals(mediaCode)
                                           		) {
                                            saleMedia = "65";
                                        } else {
                                            saleMedia = "02";
                                        }
                                        
                                        PromotionTargetSVO promotionTargetSVO = new PromotionTargetSVO();
                                        PromotionResponse promotionResponse = new PromotionResponse();
                                        
                                        //https://jira.ktalpha.com/browse/MOBDXDEV-327 대표 상품 코드로 프로모션 조회 
                                        if(StringUtils.isEmpty(dpPrdId)){
                                        	//대표상품 코드가 없으면 prdId로 조회
                                        	promotionTargetSVO.setPrdId(goodsdt.getGoodsCode());
                                        } else {
                                        	promotionTargetSVO.setPrdId(dpPrdId); //대표 상품 코드로 프로모션 정보 조회
                                        }
                                        
                                        promotionTargetSVO.setSlMdaTpCd(saleMedia);
                                        promotionTargetSVO.setMdaCd(mediaCode);
                                    	if("CAFE24".equals(alliance) 
                                    			|| "NAVER".equals(alliance) 
                                    			|| "KAKAO".equals(alliance)
                                    			|| "QUEENIT".equals(alliance)
	                                   			 /* cafe24 해외몰 추가 start **/
	                                   			|| "SHOPIFY".equals(alliance)
                                                || "SHOPIFYMY".equals(alliance)
                                                || "SHOPIFYTW".equals(alliance)
	                                   			|| "TMALLGL".equals(alliance)
                                                || "LAZADASG".equals(alliance)
                                                || "LAZADAMY".equals(alliance)
	                                   			 /* cafe24 해외몰 추가 end **/
                                    			) {
                                    		promotionTargetSVO.setMdaCd(CodeConstants.CODE_MEDIACODE_NONE); // 카페24 - 프로모션 조회시 매체코드별 프로모션 없음으로 'NONE' 처리한다.
                                    	}

                                    	// 방송상품 ARS 자동할인 제외
                                        if(com.kth.nkshop.emc.common.util.CodeConstants.SRCNG_MDA_TP_CD_01.equals(goods.getSrcngMdaTpCd())
                                            && this.isExistsArsExceptProductHistory(mediaCode, goodsCode, alliance)){
                                            promotionTargetSVO.setArsDsnYn("N");
                                        }
                                        logger.info("### ARS 자동할인 여부 : " + promotionTargetSVO.getArsDsnYn());

                                        RestResponse<PromotionResponse> responseResult = new RestResponse<PromotionResponse>();
                                        responseResult = (RestResponse<PromotionResponse>) restUtil.sendPOSTRestFul(
                                                apiDpUrl + "/api/promotion/getPromotion", promotionTargetSVO, RestResponse.class,
                                                restUtil.getHeader()).getBody();
                                        promotionResponse = objectMapper.convertValue(responseResult.getData(), PromotionResponse.class);
                                        logger.info("프로모션 조회 >>> {}", ConvertUtil.objectToJson(promotionResponse));

                                        try {
                                            if (og.getLastSalePrice() != null && og.getLastPromotion() != null){
                                                logger.info("### Order Price Check ### {},{},{},{},{},{},{},{},{},{},{},{},{},{},{}", alliance, orderRequest.getAllOrdDate(), og.getDpPrdId(), goodsCode,
                                                        og.getLastSalePrice().getPrdPcSeq(), og.getLastSalePrice().getSlPc(), og.getLastSalePrice().getLinkDtm(),
                                                        og.getLastPromotion().getPmtNo(), og.getLastPromotion().getArsDsnAmt(), og.getLastPromotion().getDsnAmt(), og.getLastPromotion().getLinkDtm(),
                                                        promotionResponse.getTargetRvo().getPrdPcSeq(), promotionResponse.getTargetRvo().getSlPc(),
                                                        promotionResponse.getArsDiscount() == null ? ",0" : promotionResponse.getArsDiscount().getIntgEventId() + "," + promotionResponse.getArsDiscount().getOfrAmt(),
                                                        promotionResponse.getDiscountPrice() == null ? ",0" : promotionResponse.getDiscountPrice().getIntgEventId() + "," + promotionResponse.getDiscountPrice().getOfrAmt()
                                                );
                                            }
                                        } catch (Exception e){
                                            logger.info("### ERROR Order Price Check ###");
                                        }
                                        
                                        goodsPromoList = new ArrayList<PayPromoVO>();
                                        BigDecimal salePrice = new BigDecimal(goodsPriceMap.get("salePrice").toString());
                                        PayPromoVO payPromoVO = new PayPromoVO();

                                        /* cafe24 해외몰 추가 start **/
                                        //쇼피 티몰 직매입과 위수탁의 경우 프로모션을 사용하지 않고 제휴사에서 직접 결제한 금액을 이용
                                        if("SHOPIFY".equals(alliance) || "SHOPIFYMY".equals(alliance) || "SHOPIFYTW".equals(alliance) || "TMALLGL".equals(alliance) || "LAZADASG".equals(alliance) || "LAZADAMY".equals(alliance)) {
                                        	//직매입, 위수탁의 경우 k쇼핑 프로모션 활용하지 않음
                                        	if(goods.getBuyDivCode().equals("00")||goods.getBuyDivCode().equals("20")) { //00:직매입 , 20: 위수탁
	                                        	promotionResponse.setArsDiscount(null);
	                                        	promotionResponse.setDiscountPrice(null);
	                                        	promotionResponse.setDuplicateDiscountPriceList(null);
                                        	}
                                        }
                                        /* cafe24 해외몰 추가 end **/

                                        if (og.getLastSalePrice() != null && og.getLastPromotion() != null){
                                            logger.info("{} last promotion history exists", ConvertUtil.objectToJson(og.getLastPromotion()));
                                            /*
                                             * (원판매액 - ars할인액) 기준으로 가격할인, 중복할인 적용
                                             */
                                            orderGoods.getGoods().setArsDcAmt(0);
                                            //ARS할인 프로모션
                                            if (og.getLastPromotion().getArsDsnAmt().intValue() > 0){
                                                //2021.1027 매입유형 추가 / 직매입일경우 당사부담 100%
                                                PromotionRVO promotionArsDsn = goodsDspDbMapper.selectPromotionByHistory("299912319999M");
                                                promotionArsDsn.setShopBrnAmt(og.getLastSalePrice().getShopArsDsnAmt());
                                                promotionArsDsn.setDlrBrnAmt(og.getLastSalePrice().getDlrArsDsnAmt());
                                                promotionArsDsn.setOfrAmt(og.getLastPromotion().getArsDsnAmt());

                                                payPromoVO = this.getApplyPromotionList(promotionArsDsn, salePrice, goodsCode, "ARS할인 프로모션",goods.getBuyDivCode());

                                                if(null != payPromoVO) {
                                                    goodsPromoList.add(payPromoVO);
                                                    salePrice = salePrice.subtract(new BigDecimal(String.valueOf(payPromoVO.getDoAmt())));
                                                    orderGoods.getGoods().setArsDcAmt(payPromoVO.getDoAmt());
                                                }
                                            }
//                                            PromotionRVO promotionArsDsn = null;
//                                            if(promotionResponse.getArsDiscount() != null) {
//                                                promotionArsDsn = promotionResponse.getArsDiscount();
//                                                if(promotionArsDsn.getOfrAmt().intValue() > 0) {
//
//                                                    //2021.1027 매입유형 추가 / 직매입일경우 당사부담 100%
//                                                    payPromoVO = this.getApplyPromotionList(promotionArsDsn, salePrice, goodsCode, "ARS할인 프로모션",goods.getBuyDivCode());
//
//                                                    if(null != payPromoVO) {
//                                                        tempPayPromoVO2 = payPromoVO;
//                                                        goodsPromoList.add(payPromoVO);
//                                                        salePrice = salePrice.subtract(new BigDecimal(String.valueOf(payPromoVO.getDoAmt())));
//                                                        orderGoods.getGoods().setArsDcAmt(payPromoVO.getDoAmt());
//                                                    }
//                                                }
//                                            }

                                            //가격할인 프로모션

                                            if ( StringUtil.isNotEmpty(og.getLastPromotion().getPmtNo()) && !"299912319999M".equals(og.getLastPromotion().getPmtNo())){
                                                PromotionRVO promotionDsn = goodsDspDbMapper.selectPromotionByHistory(og.getLastPromotion().getPmtNo());
                                                if(promotionDsn.getOfrAmt().intValue() > 0) {
                                                    //2021.1027 매입유형 추가 / 직매입일경우 당사부담 100%
                                                    payPromoVO = this.getApplyPromotionList(promotionDsn, salePrice, goodsCode, "가격할인 프로모션",goods.getBuyDivCode());

                                                    if(null != payPromoVO) {
                                                        goodsPromoList.add(payPromoVO);
                                                    }
                                                }
                                            }

//                                            PromotionRVO promotionDsn = null;
//                                            if(promotionResponse.getDiscountPrice() != null) {
//                                                promotionDsn = promotionResponse.getDiscountPrice();
//                                                if(promotionDsn.getOfrAmt().intValue() > 0) {
//                                                    //2021.1027 매입유형 추가 / 직매입일경우 당사부담 100%
//                                                    payPromoVO = this.getApplyPromotionList(promotionDsn, salePrice, goodsCode, "가격할인 프로모션",goods.getBuyDivCode());
//
//                                                    if(null != payPromoVO) {
//                                                        tempPayPromoVO3 = payPromoVO;
//                                                        goodsPromoList.add(payPromoVO);
//                                                    }
//                                                }
//                                            }
                                        } else {
                                            logger.info("{} last sale price history not exists", og.getDpPrdId());

                                            /*
                                             * (원판매액 - ars할인액) 기준으로 가격할인, 중복할인 적용
                                             */
                                            orderGoods.getGoods().setArsDcAmt(0);
                                            //ARS할인 프로모션
                                            PromotionRVO promotionArsDsn = null;
                                            if(promotionResponse != null && promotionResponse.getArsDiscount() != null) {
                                                promotionArsDsn = promotionResponse.getArsDiscount();
                                                if(promotionArsDsn.getOfrAmt().intValue() > 0) {

                                                    //2021.1027 매입유형 추가 / 직매입일경우 당사부담 100%
                                                    payPromoVO = this.getApplyPromotionList(promotionArsDsn, salePrice, goodsCode, "ARS할인 프로모션",goods.getBuyDivCode());

                                                    if(null != payPromoVO) {
                                                        goodsPromoList.add(payPromoVO);
                                                        salePrice = salePrice.subtract(new BigDecimal(String.valueOf(payPromoVO.getDoAmt())));
                                                        orderGoods.getGoods().setArsDcAmt(payPromoVO.getDoAmt());
                                                    }
                                                }
                                            }

                                            //가격할인 프로모션
                                            PromotionRVO promotionDsn = null;
                                            List<PromotionRVO> promotionDsnList = null;
                                            if(promotionResponse != null && promotionResponse.getDiscountPrice() != null) {
                                                promotionDsn = promotionResponse.getDiscountPrice();
                                                if(promotionDsn.getOfrAmt().intValue() > 0) {
                                                    //2021.1027 매입유형 추가 / 직매입일경우 당사부담 100%
                                                    payPromoVO = this.getApplyPromotionList(promotionDsn, salePrice, goodsCode, "가격할인 프로모션",goods.getBuyDivCode());

                                                    if(null != payPromoVO) {
                                                        goodsPromoList.add(payPromoVO);
                                                    }
                                                }
                                            }else {
                                                if(promotionResponse != null && promotionResponse.getDiscountPriceList() != null && promotionResponse.getDiscountPriceList().size() > 0) {
                                                    promotionDsnList = promotionResponse.getDiscountPriceList();
                                                    for(PromotionRVO vo:promotionDsnList) {
                                                        if(vo.getOfrAmt().intValue() > 0) {
                                                            //2021.1027 매입유형 추가 / 직매입일경우 당사부담 100%
                                                            payPromoVO = this.getApplyPromotionList(vo, salePrice, goodsCode, "가격할인 리스트 프로모션",goods.getBuyDivCode());

                                                            if(null != payPromoVO) {
                                                                goodsPromoList.add(payPromoVO);
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            //가격중복할인 프로모션
                                            PromotionRVO promotionDupDsn = null;
                                            List<PromotionRVO> promotionDupDsnList = null;
                                            if(promotionResponse != null && promotionResponse.getDuplicateDiscountPrice() != null) {
                                                promotionDupDsn = promotionResponse.getDuplicateDiscountPrice();
                                                if(promotionDupDsn.getOfrAmt().intValue() > 0) {
                                                    //2021.1027 매입유형 추가 / 직매입일경우 당사부담 100%
                                                    payPromoVO = this.getApplyPromotionList(promotionDupDsn, salePrice, goodsCode, "가격중복할인 프로모션",goods.getBuyDivCode());

                                                    if(null != payPromoVO) {
                                                        goodsPromoList.add(payPromoVO);
                                                    }
                                                }
                                            }else {
                                                if(promotionResponse != null && promotionResponse.getDuplicateDiscountPriceList() != null && promotionResponse.getDuplicateDiscountPriceList().size() > 0) {
                                                    promotionDupDsnList = promotionResponse.getDuplicateDiscountPriceList();
                                                    for(PromotionRVO vo:promotionDupDsnList) {
                                                        if(vo.getOfrAmt().intValue() > 0) {
                                                            //2021.1027 매입유형 추가 / 직매입일경우 당사부담 100%
                                                            payPromoVO = this.getApplyPromotionList(vo, salePrice, goodsCode, "가격중복할인리스트 프로모션",goods.getBuyDivCode());

                                                            if(null != payPromoVO) {
                                                                goodsPromoList.add(payPromoVO);
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // 해외몰의 경우 사은품은 제외한다.
                                        if(!mediaCode.equals(CodeConstants.CODE_CAFE24_SHOPIFY_MEDIACODE)
                                                && !mediaCode.equals(CodeConstants.CODE_CAFE24_SHOPIFYMY_MEDIACODE)
                                                && !mediaCode.equals(CodeConstants.CODE_CAFE24_SHOPIFYTW_MEDIACODE)
                                                && !mediaCode.equals(CodeConstants.CODE_CAFE24_LAZADASG_MEDIACODE)
                                                && !mediaCode.equals(CodeConstants.CODE_CAFE24_LAZADAMY_MEDIACODE)
                                                && !mediaCode.equals(CodeConstants.CODE_CAFE24_TMALLGL_MEDIACODE)){
                                            //사은품
                                            List<GiftPromotionRVO> promotionGiftList = null;
                                            if(promotionResponse != null && promotionResponse.getGiftPromotionList() != null && promotionResponse.getGiftPromotionList().size() > 0) {
                                                promotionGiftList = promotionResponse.getGiftPromotionList();
                                                for(GiftPromotionRVO vo:promotionGiftList) {
                                                    payPromoVO = new PayPromoVO();
                                                    payPromoVO.setPromoNo(vo.getIntgEventId());
                                                    payPromoVO.setPromoName(vo.getIntgEventNm());
                                                    payPromoVO.setPromoBdate(vo.getIntgEventBgnDtm().toString());
                                                    payPromoVO.setPromoEdate(vo.getIntgEventClDtm().toString());
                                                    payPromoVO.setMinMarginRate(vo.getStdMagnRt().doubleValue());
                                                    payPromoVO.setMarginRateYn(vo.getStdMagnRt().doubleValue() > 0?"Y":"N");

                                                    payPromoVO.setLimitYn(vo.getLmtdQtyYn());
                                                    payPromoVO.setLimitQty((int)vo.getLmtdQty());

                                                    //vo.getGfPaymTpCd();//사은품지급코드(10   전체제공),(20   사은품선택)

                                                    payPromoVO.setDoType("10");

                                                    logger.info("사은품 프로모션 >>> " + ConvertUtil.objectToJson(payPromoVO));

                                                    goodsPromoList.add(payPromoVO);
                                                }
                                            }

                                            //추가구성품
                                            List<GiftPromotionRVO> promotionAddCompList = null;
                                            if(promotionResponse != null && promotionResponse.getAddComponentsList() != null && promotionResponse.getAddComponentsList().size() > 0) {
                                                promotionAddCompList = promotionResponse.getAddComponentsList();
                                                for(GiftPromotionRVO vo:promotionAddCompList) {
                                                    payPromoVO = new PayPromoVO();
                                                    payPromoVO.setPromoNo(vo.getIntgEventId());
                                                    payPromoVO.setPromoName(vo.getIntgEventNm());
                                                    payPromoVO.setPromoBdate(vo.getIntgEventBgnDtm().toString());
                                                    payPromoVO.setPromoEdate(vo.getIntgEventClDtm().toString());
                                                    payPromoVO.setMinMarginRate(vo.getStdMagnRt().doubleValue());
                                                    payPromoVO.setMarginRateYn(vo.getStdMagnRt().doubleValue() > 0?"Y":"N");

                                                    payPromoVO.setLimitYn(vo.getLmtdQtyYn());
                                                    payPromoVO.setLimitQty((int)vo.getLmtdQty());

                                                    payPromoVO.setDoType("90");

                                                    logger.info("추가구성품 프로모션 >>> " + ConvertUtil.objectToJson(payPromoVO));

                                                    goodsPromoList.add(payPromoVO);
                                                }
                                            }
                                        }

                                        if (null != goodsPromoList) {
                                            logger.info("### goodsPromoList {}", ConvertUtil.objectToJson(goodsPromoList));

                                            PayPromoVO po = null;
                                            for (int i = 0; i < goodsPromoList.size(); i++) {
                                                po = new PayPromoVO();
                                                po = goodsPromoList.get(i);
                                                
                                                //10사은품90추가구성품
                                                if ("10".equals(po.getDoType()) || "90".equals(po.getDoType())) {
                                                    // 쿠팡의 경우 사은품 프로모션이 있는 상품이 주문에 들어올 경우 판매자 인입취소한다
                                                	//2020.08.20 위메프도 마찬가지로 사은품 있는 상품 연동 안함 
                                                    if((alliance.equals("COUPANG") || alliance.equals("WMP")) && ("10".equals(po.getDoType()) || "90".equals(po.getDoType()))) {
                                                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                                        logger.error("{}", "사은품이 있는 상품은 주문할 수 없습니다.");
                                                        Map<String, Object> content = new HashMap<String, Object>();
                                                        content.put("content", "사은품이 있는 상품은 주문할 수 없습니다.");
                                                        failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                                                        
                                                        rvo.setCode("436");
                                                        rvo.setResult("fail");
                                                        rvo.setMessage("사은품이 있는 상품은 주문할 수 없습니다.");
                                                        return rvo;
                                                    }
                                                    
                                                    List<PayGiftGoodsVO> giftList = goodsMapper.selectPayGiftGoodsByPromoNo(po.getPromoNo(),goodsCode);

                                                    if (null != giftList) {
                                                        if (0 < og.getGiftListCount()) {
                                                            for (PayGiftGoodsVO gf : giftList) {
                                                                // G마켓에서는 프로모션 번호와 프로모션의 일련번호가 오지 않으므로 주문 단계에서 확인하여 넣어주어야 한다.
                                                                String giftGoodsCode = "";
                                                                String giftPromoNo = "";
                                                                String giftPromoSeq = "";
                                                                
                                                                giftGoodsCode = gf.getGiftGoodsCode();
                                                                giftPromoNo = gf.getPromoNo();
                                                                giftPromoSeq = gf.getPromoSeq();
                                                                
                                                                for (PaySelectGiftVO psgf : og.getGifts()) {
                                                                    // 인입받은 사은품의 상품정보와 DB에서 확인한 상품의 정보가 동일할 경우 인입받은 상품의 사은품 프로모션 정보로 DB에서 확인한 프로모션 정보를 넣어준다.
                                                                    if(giftGoodsCode.equals(psgf.getGiftGoodsCode())) {
                                                                        if(CommonUtil.nvl(psgf.getPromoNo()).contentEquals("")) {
                                                                            psgf.setPromoNo(giftPromoNo);
                                                                            psgf.setPromoSeq(giftPromoSeq);
                                                                        }
                                                                    }

                                                                    if(gf.getPromoNo().equals(psgf.getPromoNo())) {
                                                                        if (gf.getGiftGoodsCode().equals(psgf.getGiftGoodsCode())) {
                                                                            PayGoodsdtVO giftdt = goodsMapper.selectPayGoodsdtByGoodsCode(gf.getGiftGoodsCode(), psgf.getGiftGoodsdtCode(), gf.getStockChkPlace());
                                                                            
                                                                            if (null != giftdt) {
                                                                                if (0 < giftdt.getOrderAbleCount()) {
                                                                                    if (giftdt.getOrderAbleCount() >= og.getOrderQty()) {
                                                                                        //2015.09.14 단품의 판매구분 체크
                                                                                        if("00".equals(giftdt.getSaleGb())){
                                                                                            logger.info("선택사은품psgf >> {}", psgf.getGiftGoodsdtCode() );
                                                                                            logger.info("선택사은품giftdt >> {}", giftdt.getGoodsdtCode() );
                                                                                            gf.setSelectGiftGoodsdtCode(psgf.getGiftGoodsdtCode());//선택사은품
                                                                                            gf.setSelectGiftGoodsdtInfo(giftdt.getGoodsdtInfo());
                                                                                            gf.setAppType(po.getAppType());
                                                                                            gf.setDoType(po.getDoType());
                                                                                            gf.setValidDays(po.getValidDays());
                                                                                            gf.setOwnProcCost(po.getOwnProcCost());
                                                                                            gf.setEntpProcCost(po.getEntpProcCost());
                                                                                            
                                                                                            //2017.01.06 사은품 한정수량 체크
                                                                                            gf.setLimitYn(po.getLimitYn()); //프로모션 한정수량 제한여부
                                                                                            gf.setLimitQty(po.getLimitQty()); //프로모션 한정수량
                                                                                            
                                                                                            //주문수량코드(1:실재고수량 2:공급계획수량 3:주문가능수량)
                                                                                            gf.setOrdQtyTpCd(giftdt.getOrdQtyTpCd());
                                                                                            //공급계획ID
                                                                                            gf.setSplyPlanId(com.kth.nkshop.emc.common.util.StringUtil.defaultString(giftdt.getSplyPlanId(),""));
                                                                                            //공급계획상세일련번호
                                                                                            gf.setSplyPlanDtlSeq(com.kth.nkshop.emc.common.util.StringUtil.defaultString(giftdt.getSplyPlanDtlSeq(),""));
                                                                                            
                                                                                            goodsPromo10.add(gf);

                                                                                        }else{
                                                                                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                                                                            logger.error("{}", "[사은품] " + giftdt.getGoodsdtInfo() + " 단품은 판매종료 되었습니다.");
                                                                                            Map<String, Object> content = new HashMap<String, Object>();
                                                                                            content.put("content", "[사은품] " + giftdt.getGoodsdtInfo() + " 단품은 판매종료 되었습니다.");
                                                                                            failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                                                                                            
                                                                                            rvo.setCode("424");
                                                                                            rvo.setResult("fail");
                                                                                            rvo.setMessage("[사은품] " + giftdt.getGoodsdtInfo() +  " 단품은 판매종료 되었습니다.");
                                                                                            return rvo;
                                                                                        }
                                                                                    } else {
                                                                                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                                                                        logger.error("{}", "[사은품] "+ gf.getGiftGoodsName() + " 남은 수량을 초과 하였습니다. [남은수량 : " + giftdt.getOrderAbleCount() + ", 주문수량" + og.getOrderQty() + "]");
                                                                                        Map<String, Object> content = new HashMap<String, Object>();
                                                                                        content.put("content", "[사은품] "+ gf.getGiftGoodsName() + " 남은 수량을 초과 하였습니다. [남은수량 : " + giftdt.getOrderAbleCount() + ", 주문수량" + og.getOrderQty() + "]");
                                                                                        failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                                                                                        
                                                                                        rvo.setCode("425");
                                                                                        rvo.setResult("fail");
                                                                                        rvo.setMessage("[사은품] " + gf.getGiftGoodsName() + " 남은 수량을 초과 하였습니다.(남은수량 : " + giftdt.getOrderAbleCount() + ")");
                                                                                        return rvo;
                                                                                    }
                                                                                } else {
                                                                                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                                                                    logger.error("{}", "[사은품] " + gf.getGiftGoodsName() + " 매진되었습니다. [" + gf.getGiftGoodsCode() + "]");
                                                                                    Map<String, Object> content = new HashMap<String, Object>();
                                                                                    content.put("content", "[사은품] " + gf.getGiftGoodsName() + " 매진되었습니다. [" + gf.getGiftGoodsCode() + "]");
                                                                                    failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                                                                                    
                                                                                    rvo.setCode("426");
                                                                                    rvo.setResult("fail");
                                                                                    rvo.setMessage("[사은품] " + gf.getGiftGoodsName() + " 매진되었습니다.");
                                                                                    return rvo;
                                                                                }
                                                                            } else {
                                                                                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                                                                logger.error("{}", "[사은품] " + gf.getGiftGoodsName() + "의 단품이 없습니다.[" + gf.getGiftGoodsCode()+ "]");
                                                                                Map<String, Object> content = new HashMap<String, Object>();
                                                                                content.put("content", "[사은품] " + gf.getGiftGoodsName() + "의 단품이 없습니다.[" + gf.getGiftGoodsCode()+ "]");
                                                                                failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                                                                                
                                                                                rvo.setCode("427");
                                                                                rvo.setResult("fail");
                                                                                rvo.setMessage("[사은품] " + gf.getGiftGoodsName() + "의 단품이 없습니다.");
                                                                                return rvo;
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }

                                                        } else {
                                                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                                            logger.error("{}", goods.getMobileGoodsName() + " 사은품을 선택해 주세요.[" + goodsCode + "]");
                                                            Map<String, Object> content = new HashMap<String, Object>();
                                                            content.put("content", "[사은품] " + goods.getMobileGoodsName() + " 사은품을 선택해 주세요.[" + goodsCode + "]");
                                                            failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                                                            
                                                            rvo.setCode("428");
                                                            rvo.setResult("fail");
                                                            rvo.setMessage(goods.getMobileGoodsName() + "의 사은품을 선택해 주세요. 1-5");
                                                            return rvo;
                                                        }
                                                    } else {
                                                        if (0 < og.getGiftListCount()) {
                                                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                                            logger.error("{}", goods.getMobileGoodsName() + " 사은품이 없습니다.[" + goodsCode + "]");
                                                            Map<String, Object> content = new HashMap<String, Object>();
                                                            content.put("content", goods.getMobileGoodsName() + " 사은품이 없습니다.[" + goodsCode + "]");
                                                            failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                                                            
                                                            rvo.setCode("429");
                                                            rvo.setResult("fail");
                                                            rvo.setMessage(goods.getMobileGoodsName() + " 사은품이 없습니다.[" + goodsCode + "]");
                                                            return rvo;
                                                        }
                                                    }
                                                    
                                                    goodsPromoList.remove(i);
                                                    i--;
                                                } else if("30".equals(po.getDoType())) {
                                                	goodsPromo30 = po;
                                                	
                                                    // 가격할인
//                                                    if ("N".equals(po.getFirstOrderYn())) {
//                                                        // 가격할인 프로모션을 적용한 금액이 최소 마진금액보다 작으면 적용 제외 2016-12-27 by Andrew Kim
//                                                        // 가격할인 프로모션의 경우 정액, 정률 두가지 방식으로 적용이 가능하므로 두가지 경우를 모두 고려하여 적용할 프로모션을 확인
//                                                        double priceDcApplyAmt = 0; // 프로모션 적용한 금액
//                                                        double promoMarginRate = 0;    // 프로모션의 마진율 (할인 후 마진율 - 계산식 : 할인 후 마진율 = (판매가 - 할인금액 - 매입가) / 판매가 * 100) 소수점2자리 반올림
//                                                        // 적용 방식에 따라 금액인지 비율인지를 확안하여 계산되어야 한다.
//                                                        priceDcApplyAmt = goods.getSalePrice() - po.getDoAmt();    // 금액 할인인 경우에는 상품의 판매가에서 가격할인 금액을 빼준 금액이 할인이 적용된 금액
//                                                        promoMarginRate = Math.round( (int)(((goods.getSalePrice() - po.getDoAmt() - goods.getBuyPrice()) / (goods.getSalePrice() - po.getDoAmt())) * 10000) / 100.0);    // 20191202 기준 마진율 계산식 변경
//                                                        
//                                                        // 상품이 남겨야 하는 최소 마진 금액이 가격할인이 적용된 금액보다 큰 경우 해당 프로모션은 적용 제외
//                                                        if(!"N".equals(po.getMarginRateYn())) {
//                                                            if(po.getMinMarginRate() > promoMarginRate) {
//                                                                logger.info("==========================================상품의 마진율 : " + orderGoods.getGoodsMarginRate());
//                                                                logger.info("==========================================프로모션의 마진율 : " + promoMarginRate);
//                                                                logger.info("==========================================상품의 최소마진금액 : " + goodsMarginMinPrice);
//                                                                logger.info("==========================================가격할인이 적용된 금액 : " + priceDcApplyAmt);
//                                                            } else {
//                                                                logger.info("==========================================상품의 마진율 : " + orderGoods.getGoodsMarginRate());
//                                                                logger.info("==========================================프로모션의 마진율 : " + promoMarginRate);
//                                                                if(po.getDoAmt() > goodsPromo30.getDoAmt()) {
//                                                                    goodsPromo30 = po;
//                                                                }
//                                                            }
//                                                        } else {
//                                                            // 프로모션 적용 금액이 상품의 판매가격보다 클 경우에는 해당 프로모션은 skip 한다. 2017-06-15 by Andrew Kim
//                                                            /*if(po.getDoAmt() > goods.getSalePrice()) {
//                                                                
//                                                            } else */if(!(po.getDoAmt() > goods.getSalePrice()) && po.getDoAmt() > goodsPromo30.getDoAmt()) {
//                                                                goodsPromo30 = po;
//                                                            }
//                                                        }
//                                                        
//                                                        logger.debug("=================================================================프로모션 금액이 판매가보다 큰 경우 테스트11");
//                                                        // 프로모션 적용 최소 금액이 있을 경우 상품가격이 이 가격보다 작을 경우 프로모션 제외
//                                                        if(po.getMinSalePrice() > 0) {
//                                                            if(po.getMinSalePrice() > goods.getSalePrice()) {
//                                                                goodsPromo30 = null;
//                                                            }
//                                                        }
//                                                        
//                                                        logger.debug("=================================================================프로모션 금액이 판매가보다 큰 경우 테스트111");
//                                                        // 프로모션 적용 최대 금액이 있을 경우 상품가격이 이 가격보다 크면 프로모션 제외
//                                                        if(po.getMaxSalePrice() > 0) {
//                                                            if(po.getMaxSalePrice() < goods.getSalePrice()) {
//                                                                goodsPromo30 = null;
//                                                            }
//                                                        }
//                                                        logger.debug("=================================================================프로모션 금액이 판매가보다 큰 경우 테스트1111");
////                                                      }
//                                                    } else {
//                                                        // 가격할인 프로모션을 적용한 금액이 최소 마진금액보다 작으면 적용 제외 2016-12-27 by Andrew Kim
//                                                        // 가격할인 프로모션의 경우 정액, 정률 두가지 방식으로 적용이 가능하므로 두가지 경우를 모두 고려하여 적용할 프로모션을 확인
//                                                        double priceDcApplyAmt = 0; // 프로모션 적용한 금액
//                                                        double promoMarginRate = 0;    // 프로모션의 마진율 (할인 후 마진율 - 계산식 : 할인 후 마진율 = (판매가 - 할인금액 - 매입가) / 판매가 * 100) 소수점2자리 반올림
//
//                                                        priceDcApplyAmt = goods.getSalePrice() - po.getDoAmt();    // 금액 할인인 경우에는 상품의 판매가에서 가격할인 금액을 빼준 금액이 할인이 적용된 금액
//                                                        promoMarginRate = Math.round( (int)(((goods.getSalePrice() - po.getDoAmt() - goods.getBuyPrice()) / (goods.getSalePrice() - po.getDoAmt())) * 10000) / 100.0);    // 20191202 기준 마진율 계산식 변경
//                                                        
//                                                        // 상품이 남겨야 하는 최소 마진 금액이 가격할인이 적용된 금액보다 큰 경우 해당 프로모션은 적용 제외
//                                                        // 프로모션에 기본 마진율을 적용할지 유무가 선택되지 않은 경우에는 무조건 프로모션 적용
//                                                        if(!"N".equals(po.getMarginRateYn())) {
//
//                                                            if(po.getMinMarginRate() > promoMarginRate) {
//                                                                logger.info("==========================================상품의 마진율 : " + orderGoods.getGoodsMarginRate());
//                                                                logger.info("==========================================프로모션의 마진율 : " + promoMarginRate);
//                                                                logger.info("==========================================상품의 최소마진금액 : " + goodsMarginMinPrice);
//                                                                logger.info("==========================================가격할인이 적용된 금액 : " + priceDcApplyAmt);
//                                                            } else {
//                                                                logger.info("==========================================상품의 마진율 : " + orderGoods.getGoodsMarginRate());
//                                                                logger.info("==========================================프로모션의 마진율 : " + promoMarginRate);
//                                                                logger.info("==========================================상품의 최소마진금액 : " + goodsMarginMinPrice);
//                                                                logger.info("==========================================가격할인이 적용된 금액 : " + priceDcApplyAmt);
//                                                                if (po.getDoAmt() > goodsPromo30.getDoAmt()) {
//                                                                    goodsPromo30 = po;
//                                                                }
//                                                            }
//                                                        } else {
//                                                            // 프로모션 적용 금액이 상품의 판매가격보다 클 경우에는 해당 프로모션은 skip 한다. 2017-06-15 by Andrew Kim
//                                                            /*if(po.getDoAmt() > goods.getSalePrice()) {
//                                                                
//                                                            } else */if (!(po.getDoAmt() > goods.getSalePrice()) && po.getDoAmt() > goodsPromo30.getDoAmt()) {
//                                                                goodsPromo30 = po;
//                                                            }
//                                                        }
//                                                        
//                                                        // 프로모션 적용 최소 금액이 있을 경우 상품가격이 이 가격보다 작을 경우 프로모션 제외
//                                                        if(po.getMinSalePrice() > 0) {
//                                                            if(po.getMinSalePrice() > goods.getSalePrice()) {
//                                                                goodsPromo30 = null;
//                                                            }
//                                                        }
//                                                        
//                                                        // 프로모션 적용 최대 금액이 있을 경우 상품가격이 이 가격보다 크면 프로모션 제외
//                                                        if(po.getMaxSalePrice() > 0) {
//                                                            if(po.getMaxSalePrice() < goods.getSalePrice()) {
//                                                                goodsPromo30 = null;
//                                                            }
//                                                        }
//                                                    }
                                                        
                                                    logger.debug("=================================================================프로모션 금액이 판매가보다 큰 경우 테스트11111");
                                                    goodsPromoList.remove(i);
                                                    i--;
                                                    logger.debug("=================================================================프로모션 금액이 판매가보다 큰 경우 테스트111111");
                                                }
                                            }
                                        }
                                        
                                        if (null != goodsPromo10 && 0 < goodsPromo10.size()) {
                                            // 중복된 사은품 하나로 합치는 로직 추가 - 2016-12-17 by Andrew Kim
                                            //List<PayGiftGoodsVO> realGoodsPromo10 = new ArrayList<PayGiftGoodsVO>(new HashSet<PayGiftGoodsVO>(goodsPromo10));
                                            orderGoods.setGoodsPromo10(goodsPromo10);
                                            //logger.info("realGoodsPromo10 >> {}",ConvertUtil.objectToJson(realGoodsPromo10));
                                            logger.info("goodsPromo10 >> {}",ConvertUtil.objectToJson(goodsPromo10));
                                        }
                                        
                                        if (null != goodsPromo30 && !CommonUtil.nvl(goodsPromo30.getPromoNo()).contentEquals("")) {
                                            orderGoods.setGoodsPromo30(goodsPromo30);
                                        }
                                        
                                        if (null != goodsPromoList && 0 < goodsPromoList.size()) {
                                            orderGoods.setGoodsPromoList(goodsPromoList);
                                        }
                                        
                                        // 당사부담할인(2차할인) - 11번가는 1차+2차할인이 같이 내려와 예외처리
                                        // 제휴사마다 정책이 틀리기 때문에 예외 사항이 있으면 추가해야 할듯
                                        orderGoods.setShopBrnExAmt(og.getShopBrnExAmt());
                                        orderGoods.setTotalShopBrnExAmt(og.getShopBrnExAmt());
                                        
                                        if("MC53".equals(mediaCode)) { // 11번가
                                        	if (null != goodsPromo30 && !CommonUtil.nvl(goodsPromo30.getPromoNo()).contentEquals("")) {
                                        		double shopBrnExAmt = og.getShopBrnExAmt() - ((goodsPromo30.getOwnProcCost() + goodsPromo30.getEntpProcCost())*og.getOrderQty());
                                        		
                                        		logger.info("ShopBrnExAmt : "+og.getShopBrnExAmt());
                                        		logger.info("OwnProcCost : "+goodsPromo30.getOwnProcCost());
                                        		logger.info("EntpProcCost : "+goodsPromo30.getEntpProcCost());
                                        		logger.info("계산된 shopBrnExAmt : "+shopBrnExAmt);
                                        		
                                        		if(shopBrnExAmt > 0) {
	                                        		orderGoods.setShopBrnExAmt(shopBrnExAmt);
	                                        		orderGoods.setTotalShopBrnExAmt(shopBrnExAmt);
                                        		} else {
                                        			orderGoods.setShopBrnExAmt(0);
                                        			orderGoods.setTotalShopBrnExAmt(0);
                                        		}
                                        	}
                                        }
                                        
                                        orderGoodsList.add(orderGoods);
                                    } else {
                                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                        logger.error("{}", goodsdt.getGoodsdtInfo() + " 단품은 판매종료 되었습니다.");
                                        Map<String, Object> content = new HashMap<String, Object>();
                                        content.put("content", goodsdt.getGoodsdtInfo() + " 단품은 판매종료 되었습니다.");
                                        failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                                        
                                        rvo.setCode("430");
                                        rvo.setResult("fail");
                                        rvo.setMessage(goodsdt.getGoodsdtInfo() + " 단품은 판매종료 되었습니다.");
                                        return rvo;
                                    }
                                } else {
                                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                    logger.error("{}", goods.getMobileGoodsName() + "의 단품 판매가능한 수량이 없습니다.[" + goodsCode + ", " + og.getGoodsdtCode() + "]");
                                    Map<String, Object> content = new HashMap<String, Object>();
                                    
                                    rvo.setCode("431");
                                    rvo.setResult("fail");
                                    if("없음".equals(goodsdt.getGoodsdtInfo())) {
                                        rvo.setMessage("[" + goods.getMobileGoodsName() + "]의 구매가능한 수량이 없습니다.");
                                        content = new HashMap<String, Object>();
                                        content.put("content", "[" + goods.getMobileGoodsName() + "]의 구매가능한 수량이 없습니다.");
                                        failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                                    } else {
                                        rvo.setMessage("[" + goods.getMobileGoodsName() + "-" + goodsdt.getGoodsdtInfo() + "]의 구매가능한 수량이 없습니다.");
                                        content = new HashMap<String, Object>();
                                        content.put("content", "[" + goods.getMobileGoodsName() + "-" + goodsdt.getGoodsdtInfo() + "]의 구매가능한 수량이 없습니다.");
                                        failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                                    }
                                    return rvo;
                                }
                            } else {
                                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                logger.error("{}", goods.getMobileGoodsName() + "의 단품 판매가능한 수량이 없습니다.[" + goodsCode + ", " + og.getGoodsdtCode() + "]");
                                Map<String, Object> content = new HashMap<String, Object>();
                                
                                rvo.setCode("432");
                                rvo.setResult("fail");
                                if("없음".equals(goodsdt.getGoodsdtInfo())) {
                                    rvo.setMessage("[" + goods.getMobileGoodsName() + "]의 구매가능한 수량이 없습니다.");
                                    content = new HashMap<String, Object>();
                                    content.put("content", goods.getMobileGoodsName() + "의 단품 판매가능한 수량이 없습니다.[" + goodsCode + ", " + og.getGoodsdtCode() + "]");
                                    failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                                } else {
                                    rvo.setMessage("[" + goods.getMobileGoodsName() + "-" + goodsdt.getGoodsdtInfo() + "]의 구매가능한 수량이 없습니다.");
                                    content = new HashMap<String, Object>();
                                    content.put("content", "[" + goods.getMobileGoodsName() + "-" + goodsdt.getGoodsdtInfo() + "]의 구매가능한 수량이 없습니다.");
                                    failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                                }
                                return rvo;
                            }
                        } else {
                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                            logger.error("{}", goods.getMobileGoodsName() + "의 단품정보가 없습니다.[" + goodsCode + ", " + og.getGoodsdtCode() + "]");
                            Map<String, Object> content = new HashMap<String, Object>();
                            content.put("content", goods.getMobileGoodsName() + "의 단품정보가 없습니다.[" + goodsCode + ", " + og.getGoodsdtCode() + "]");
                            failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                            
                            rvo.setCode("433");
                            rvo.setResult("fail");
                            rvo.setMessage(goods.getMobileGoodsName() + "의 단품정보가 없습니다.");
                            return rvo;
                        }
                    } else {
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        logger.error("{}", "현재 매체에서 판매가 불가능한 상품입니다.[" + orderMedia + ", " + goodsCode + "]");
                        Map<String, Object> content = new HashMap<String, Object>();
                        content.put("content", "현재 매체에서 판매가 불가능한 상품입니다.[" + orderMedia + ", " + goodsCode + "]");
                        failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                        
                        rvo.setCode("434");
                        rvo.setResult("fail");
                        rvo.setMessage("현재 매체에서 판매가 불가능한 상품입니다.[" + orderMedia + ", " + goodsCode + "]");
                        return rvo;
                    }
                } else {
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    logger.error("{}", "판매중인 상품이 아닙니다.[" + goodsCode + "]");
                    Map<String, Object> content = new HashMap<String, Object>();
                    content.put("content", "판매중인 상품이 아닙니다.[" + goodsCode + "]");
                    failCsInsert(content, "", custNo, alliance, allianceOrderNo, goodsName, goodsPrice, orderRequest, req, res);
                    
                    rvo.setCode("435");
                    rvo.setResult("fail");
                    rvo.setMessage("판매중단된 상품입니다.");
                    return rvo;
                }
            }
            
            purchase.setMember(member); // 주문자 정보
            purchase.setOrderList(orderGoodsList); // 주문 상품정보
            
            orderGoodsDcAmt(purchase, inputRequest.getNonMemberYn()); // 할인금액 셋팅

            setOrderGoodsDcAmt(purchase, inputRequest); // 상품별 할인금액 셋팅

// 20200316 개발 당시 유형 체크한 이유에 대한 히스토리 관리 안됨
// 상품 유형체크가 불필요하다고 판단되어 제거함(Exception 발생 조건 외 로직에 대해서 아무 의미 없음)
//            inviGoodsTypeCheck(purchase); // 상품유형 체크
            String custAreaGb = "10";
            
            custAreaGb = inputRequest.getInputCustAreaGb();

            if (CommonUtil.nvl(custAreaGb).contentEquals("")) {
                custAreaGb = "10";
            }
            
            String addr2 = orderRequest.getAddr2();
            
            //STEP 2-7 도서산간 배송 가능 여부 체크
            if(!"10".equals(custAreaGb)){ //도서산간 배송지일 경우 도서산간/제주 배송제외 체크 진행
                for(AlliancePayOrderGoodsInfoRVO orList:purchase.getOrderList()) {
                    ProductMasterRVO productRvo = goodsMapper.selectDlvArTpCd(orList.getGoods().getGoodsCode());
                    
                    if("20".equals(custAreaGb) && "Y".equals(productRvo.getIsmnArDlvImpssYn())) {
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        logger.error("{}",orList.getGoods().getGoodsCode() + "는 도서산간 배송 불가 상품입니다.");
                        Map<String, Object> content = new HashMap<String, Object>();
                        content.put("content", orList.getGoods().getGoodsCode()+"는 도서산간 배송 불가 상품입니다.");
                        failCsInsert(content, "", custNo, alliance, allianceOrderNo, "", 0, orderRequest, req, res);
                        
                        rvo.setCode("512");
                        rvo.setResult("fail");
                        rvo.setMessage("도서산간 배송 불가 상품이 존재합니다.");
                        return rvo;
                    }

                    if("30".equals(custAreaGb) && "Y".equals(productRvo.getJejuArDlvImpssYn())) {
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        logger.error("{}",orList.getGoods().getGoodsCode() + "는 제주 배송 불가 상품입니다.");
                        Map<String, Object> content = new HashMap<String, Object>();
                        content.put("content", orList.getGoods().getGoodsCode()+"는 제주 배송 불가 상품입니다.");
                        failCsInsert(content, "", custNo, alliance, allianceOrderNo, "", 0, orderRequest, req, res);
                        
                        rvo.setCode("512");
                        rvo.setResult("fail");
                        rvo.setMessage("제주 배송 불가 상품이 존재합니다.");
                        return rvo;
                    }
                }
            }
            
            if("10".equals(custAreaGb) 
            		|| alliance.equals("11ST") 
            		|| alliance.equals("WMP")
            		|| alliance.equals("NAVER") 
            		|| alliance.equals("KAKAO")
            		|| alliance.equals("QUEENIT")
            		|| alliance.equals("QUEENIT_API")// QUEENIT_API : 퀸잇 직접연동 추가
            		|| alliance.equals("CAFE24")// 네이버(카페24), 카카오(카페24), 퀸잇(카페24), 카페24
                    || alliance.equals("INTERPARK") 
                    || alliance.equals("KDEAL")
                    || alliance.equals("TMON")
                    || alliance.equals("SSG")
                    || alliance.equals("HALFCLUB")
                    || alliance.equals("FSPLUS")
                    || alliance.equals("NAVER_DIR")
	           		/* cafe24 해외몰 추가 start **/
	           		||alliance.equals("SHOPIFY")
                    ||alliance.equals("SHOPIFYMY")
                    ||alliance.equals("SHOPIFYTW")
	           		||alliance.equals("TMALLGL")
                    ||alliance.equals("LAZADASG")
                    ||alliance.equals("LAZADAMY")
	           		/* cafe24 해외몰 추가 end **/ 
	          ) { // 인터파크 추가
                purchase.setTotalShipCost(orderTotalShipCost(purchase, custAreaGb, "N", addr2)); // 총 배송비
                
                /* cafe24 해외몰 추가 start **/
                //해외 매체의 경우 배송비가 존재하면 판매자 취소 진행한다.
                if(alliance.equals("SHOPIFY")||alliance.equals("SHOPIFYMY")||alliance.equals("SHOPIFYTW")||alliance.equals("TMALLGL")||alliance.equals("LAZADASG")||alliance.equals("LAZADAMY")) {
                	if(purchase.getTotalShipCost() > 0) { //총배송비
                		TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                		logger.error("{} 주문의 경우 무료배송만 주문 가능합니다.[ 배송비 : {}]", alliance, purchase.getTotalShipCost());
                		//해외 몰의 경우 cs생성하지 않음 cs인입부분 제거
                		
                		rvo.setCode("512");
                		rvo.setResult("fail");
                		rvo.setMessage("해외 제휴사의 경우 무료배송 상품만 주문 가능합니다.");
                		return rvo;
                	}
                }
                /* cafe24 해외몰 추가 end **/
            } else if("30".equals(custAreaGb) && alliance.equals("LOTTEON")) {
            	purchase.setTotalShipCost(orderTotalShipCost(purchase, custAreaGb, "N", addr2)); // 제주 총 배송비
            } else {
                /* 10 : 일반 지역
                 * 20 : 도서산간
                 * 30 : 제주
                 * 도서산산/제주 배송비와 일반 배송비 비교후 추가 금액 있는 경우 주문 취소
                 */
                AlliancePayPurchaseVO tmpPurchase = new AlliancePayPurchaseVO();
                purchase.setTotalShipCost(orderTotalShipCost(purchase, custAreaGb, "N", addr2)); // 총 배송비
                tmpPurchase.setTotalShipCost(orderTotalShipCost(purchase, "10", "N", addr2));    // 비교용 배송비
                
                // 총 배송비와 비교용 배송비가 다를 경우 주문 불가
                if(purchase.getTotalShipCost() != tmpPurchase.getTotalShipCost()) {
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    logger.error("{}", "복수배송비가 책정되어있어 주문이 불가합니다.[ 기본배송비 : " + purchase.getTotalShipCost() + " - 복수배송비 : " + tmpPurchase.getTotalShipCost() + "]");
                    Map<String, Object> content = new HashMap<String, Object>();
                    content.put("content", "복수배송비가 책정되어있어 주문이 불가합니다.[기본배송비 : " + purchase.getTotalShipCost() + " - 복수배송비 : " + tmpPurchase.getTotalShipCost() + "]");
                    failCsInsert(content, "", custNo, alliance, allianceOrderNo, "", 0, orderRequest, req, res);
                    
                    rvo.setCode("512");
                    rvo.setResult("fail");
                    rvo.setMessage("복수배송비가 책정되어있어 주문이 불가합니다.");
                    return rvo;
                }
            }
            
            //STEP 2-9 (판매가+배송비) - 프로모션 - 2차할인 정보 비교 후 유효성 체크
            double orderPrice = purchase.getSalePrice() + purchase.getTotalShipCost() - purchase.getPromo3090TotalPrice() - purchase.getPromo70TotalPrice() - purchase.getTotalShopBrnExAmt();
            logger.info("salePrice > "+purchase.getSalePrice() + ", TotalShipCost > "+purchase.getTotalShipCost()+", Promo3090TotalPrice >"+purchase.getPromo3090TotalPrice()+", Promo70TotalPrice > "+purchase.getPromo70TotalPrice()+", totalShopBrnExAmt(2차할인 총가격) > "+purchase.getTotalShopBrnExAmt());
            if(orderPrice <= 0){
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                rvo.setCode("435");
                rvo.setResult("fail");
                rvo.setMessage("주문금액이 0보다 작습니다.");
                return rvo;
            }
            
            purchase.setOrderPrice(orderPrice);
            
            /* cafe24 해외몰 추가 start **/
            if(CodeConstants.CODE_CAFE24_SHOPIFY_MEDIACODE.equals(mediaCode)||CodeConstants.CODE_CAFE24_SHOPIFYMY_MEDIACODE.equals(mediaCode)||CodeConstants.CODE_CAFE24_SHOPIFYTW_MEDIACODE.equals(mediaCode)
                    ||CodeConstants.CODE_CAFE24_TMALLGL_MEDIACODE.equals(mediaCode)
                    ||CodeConstants.CODE_CAFE24_LAZADASG_MEDIACODE.equals(mediaCode)||CodeConstants.CODE_CAFE24_LAZADAMY_MEDIACODE.equals(mediaCode)) {
            	// 해외몰 직매입 위수탁의 경우 금액을 별도로 책정함
            	if(orderGoods.getPrsClsfCd().equals("00")||orderGoods.getPrsClsfCd().equals("20")){ //00:직매입 , 20: 위수탁
            		purchase.setOrderPrice(purchase.getSalePriceGloval());
            	}
            }
            /* cafe24 해외몰 추가 end **/
            
            double useableOpoint = 0;
            purchase.setUseableOpoint(useableOpoint);

            String orderNo = orderMapper.selectPayOrderNo();
            purchase.setOrderNo(orderNo);
            
            logger.info("=============== 주문 정보 셋팅 ===========================");
            orderSetting(purchase); // 주문 정보 셋팅
            logger.info("=============== 주문 수량 잡기 ===========================");
            calStockCheck(purchase); // 주문 수량 잡기
            
            try {
                String orderDate = StringUtil.getLocalDateTime("yyyyMMddHHmmss");
                purchase.setOrderDate(new Timestamp(StringUtil.toDate(orderDate, "yyyyMMddHHmmss").getTime()));
            } catch (Exception e) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                logger.error("{}", "주문시간 변경에 실패 하였습니다.");
                Map<String, Object> content = new HashMap<String, Object>();
                content.put("content", "주문시간 변경에 실패 하였습니다.");
                failCsInsert(content, orderNo, custNo, alliance, allianceOrderNo, "", 0, orderRequest, req, res);
            }
            
            Map<String, Object> finalSaveMap = new HashMap<String, Object>();
            
          //STEP 2-10 STEP3로 진입
            finalSaveMap = finalSave(inputRequest, purchase, mediaType, payMethod, alliance, allianceOrderNo, orderRequest, req, res);
            
            if(null != finalSaveMap && 0 < finalSaveMap.size()) {
                // 주문정보 저장 결과값이 있을 경우 해당 값을 세팅하여 return 처리
                rvo.setCode(finalSaveMap.get("code").toString());
                rvo.setResult(finalSaveMap.get("result").toString());
                rvo.setMessage(finalSaveMap.get("message").toString());
                if(finalSaveMap.containsKey("orderNo")) {
                    rvo.setOrderNo(finalSaveMap.get("orderNo").toString());
                }else {
                    rvo.setOrderNo("");
                }
                if(finalSaveMap.containsKey("custNo")) {
                    rvo.setCustNo(finalSaveMap.get("custNo").toString());
                }else {
                    rvo.setCustNo("");
                }
            }
        } else {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            logger.error("Error : 회원정보가 없습니다.");
            Map<String, Object> content = new HashMap<String, Object>();
            content.put("content", "Error : 회원정보가 없습니다.");
            failCsInsert(content, "", custNo, alliance, allianceOrderNo, "", 0, orderRequest, req, res);
        }
        
        return rvo;
    }
    
    int getCalGoodsSumOrderqty(AlliancePaySelectGoodsSVO goods, List<AlliancePaySelectGoodsSVO> defalutGoods) {
        int totalOrderQty = 0;
        
        for(AlliancePaySelectGoodsSVO og : defalutGoods){
            if(goods.getGoodsCode().equals(og.getGoodsCode())){
                totalOrderQty += og.getOrderQty();
            }
        }
        
        return totalOrderQty;
    }

    double orderTotalShipCost(AlliancePayPurchaseVO data, String custAreaGb,
                              String singlePaymentYn, String addr2) throws RestException {
        if (null != data && null != data.getOrderList()
                && 0 < data.getOrderList().size()) {
            if (null != data.getMember() && !CommonUtil.nvl(data.getMember().getCustNo()).contentEquals("")) {
                String entpCode = "";
                List<AlliancePayOrderGoodsInfoRVO> lists = data.getOrderList();
                List<DeliveryFeeProductSVO> productSVOList = new ArrayList<DeliveryFeeProductSVO>();
                DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO();
                deliveryFeeSVO.setZipNo(data.getMember().getReceiverPost());
                deliveryFeeSVO.setDlvBscAddr(addr2);//상세주소가 제외된 주소

                for (AlliancePayOrderGoodsInfoRVO og : lists) {
                    DeliveryFeeProductSVO productSVO = new DeliveryFeeProductSVO();

                    double salePrice = 0;
                    salePrice = og.getGoods().getSalePrice() - og.getGoods().getPromoDcAmt();//ARS할인까지포함
                    BigDecimal ordAmt = new BigDecimal(String.valueOf(salePrice));

                    productSVO.setPrdId(og.getGoods().getGoodsCode());
                    productSVO.setOrdAmt(ordAmt.multiply(new BigDecimal(og.getOrderQty())));
                    productSVO.setOrdQty(og.getOrderQty());

                    productSVOList.add(productSVO);
                }
                deliveryFeeSVO.setProductSVOList(productSVOList);

                /*
                 * emc배송비 로직 같다 붙인거
                 */
                BigDecimal totalDeliveryFee = BigDecimal.valueOf(0);//전체 배송비
                List<PayOrderShipCostVO> orderShipCostList = new ArrayList<PayOrderShipCostVO>();

                if (deliveryFeeSVO != null && deliveryFeeSVO.getProductSVOList() != null && deliveryFeeSVO.getProductSVOList().size() > 0) {
                    deliveryFeeSVO.setDlvArTpCd(StringUtils.defaultString(custAreaGb,"10")); //메소드 호출시 지역 구분 입력함(배송비 검증시 필요하기에 'custAreaGb'수정시 영향도 분석 필요)

                    List<DeliveryFeeRVO> deliveryFeeRVOS = deliveryFeeMapper.selectDeliveryFeeList(deliveryFeeSVO);//하나의 배송지의 배송비 가져 오기
                    PayOrderShipCostVO orderShipCost = null;

                    List<String> containsDlrIdList = new ArrayList<String>();  //중복제거를 위한 string list
                    for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS){
                        if ((deliveryFeeRVO.getRowspan() < 2 || deliveryFeeRVO.getRowspan() == deliveryFeeRVO.getRowRn()) && deliveryFeeRVO.getSubSumDlvf().compareTo(BigDecimal.ZERO) > 0) {
                            logger.info("### 배송비 dlrId : " + deliveryFeeRVO.getDlrId());

                            // 개별배송비('C') 인경우 업체코드가 동일하면 row 합치기
                            orderShipCost = new PayOrderShipCostVO();
                            orderShipCost.setShpfeeCode("20");
                            orderShipCost.setDelyType(deliveryFeeRVO.getDlvPnpTpCd());
                            orderShipCost.setEntpCode(deliveryFeeRVO.getDlrId());

                            if ("C".equals(deliveryFeeRVO.getDlvfPlcyClsfCd())) {
                                if(!containsDlrIdList.contains(deliveryFeeRVO.getDlrId())) {
                                    containsDlrIdList.add(deliveryFeeRVO.getDlrId());

                                    orderShipCost.setShpfeeCost(deliveryFeeRVO.getTotalDlvf().doubleValue());
                                    orderShipCostList.add(orderShipCost);

                                    // 전체 배송비 더하기
                                    totalDeliveryFee = totalDeliveryFee.add(deliveryFeeRVO.getTotalDlvf());
                                }
                            } else {
                                orderShipCost.setShpfeeCost(deliveryFeeRVO.getSubSumDlvf().doubleValue());
                                orderShipCostList.add(orderShipCost);

                                // 전체 배송비 더하기
                                totalDeliveryFee = totalDeliveryFee.add(deliveryFeeRVO.getSubSumDlvf());
                            }

                        }
                    }
                }

                data.setOrderShipCostList(orderShipCostList);

                logger.info("### 배송비 totalDeliveryFee : " + totalDeliveryFee.doubleValue());

                return totalDeliveryFee.doubleValue();

            } else {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                throw new RestException("주문자 정보가 없습니다.");
            }
        } else {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            throw new RestException("주문내역이 없습니다.");
        }
    }
    
    void orderSetting(AlliancePayPurchaseVO data) throws RestException {
        if (null != data && null != data.getOrderList()
                && 0 < data.getOrderList().size()) {
            PayOrderSettingVO orderSetting = new PayOrderSettingVO();
            List<AlliancePayOrderGoodsInfoRVO> lists = data.getOrderList(); // 주문 상품 목록
            List<PayOrderGoodsVO> ogvList = new ArrayList<PayOrderGoodsVO>(); // 주문기본목록
            List<PayOrderdtVO> odvList = new ArrayList<PayOrderdtVO>(); // 주문 상세목록

            PayOrderGoodsVO ogv = null; // 주문 기본 정보
            PayOrderdtVO odv = null; // 주문 상세 정보
            String orderNo = data.getOrderNo(); // 주문 번호
            String custNo = data.getMember().getCustNo();
            String orderGSeq = "0";

            for (AlliancePayOrderGoodsInfoRVO og : lists) {
                String gfPrdtOrdSeq = "";
                orderGSeq = StringUtil.increaseLpad(orderGSeq, 3, "0");
                gfPrdtOrdSeq = orderGSeq;
                og.setOrderGSeq(orderGSeq);
                ogv = new PayOrderGoodsVO();
                ogv.setOrderNo(orderNo); // 주문번호
                ogv.setOrderGSeq(orderGSeq); // 주문 순번
                ogv.setCustNo(custNo); // 고객번호
                ogv.setOrderGb("10");
                ogv.setSetYn(og.getGoods().getSetYn());
                ogv.setGoodsCode(og.getGoods().getGoodsCode());
                ogv.setOrderQty(og.getOrderQty());
                ogv.setSalePrice(og.getGoods().getSalePrice());
                ogv.setNorestAllotMonths(og.getGoods().getNorestAllotMonths());
                ogv.setShipCostCode(og.getGoods().getShipCostCode());
                
                ogvList.add(ogv);
                
                    String goodsSelectNo = orderMapper.selectGoodsSelectNo();
                    odv = new PayOrderdtVO();
                    odv.setOrderNo(orderNo);
                    odv.setOrderGSeq(orderGSeq);
                    odv.setOrderGb("10");
                    odv.setDoFlag("10");
                    odv.setGoodsGb("10");

                    odv.setMediaGb(data.getMediaGb());
                    odv.setMediaCode(data.getMediaCode());

                    odv.setGoodsCode(og.getGoods().getGoodsCode());
                    odv.setGoodsdtCode(og.getGoodsdtCode());
                    odv.setGoodsdtInfo(og.getGoodsdtInfo());
                    odv.setSalePrice(og.getGoods().getSalePrice());
                    odv.setOrderQty(og.getOrderQty());
                    odv.setSyslast(og.getOrderQty());

                    odv.setMdCode(og.getGoods().getMdCode());
                    odv.setWhCode(og.getGoods().getWhCode());
                    odv.setSaleYn("Y");
                    odv.setDelyType(og.getGoods().getDelyType());
                    //2016.04.28 직배송 프로세스 변경
                    //PRD_PRD_M 테이블의 DLV_MTD_TP_CD 값이 2 인 경우 DLV_CO_ID 사용 , 아닌경우 DEFAULT값("10") 저장
                    if("2".equals(og.getGoods().getDirectShipYn())){
                        odv.setDelyGb(og.getGoods().getCompanyDelyGb());
                    }else{
                        odv.setDelyGb("10");
                    }
                    
                    odv.setCustDelyFlag("0");
                    odv.setSingleDueGb("00");
                    odv.setDirectYn(og.getGoods().getDirectShipYn());

                    //odv.setSlipYn("Y");미사용
                    odv.setStockChkPlace(og.getGoods().getStockChkPlace());

                    odv.setBuyPrice(og.getGoods().getBuyPrice());
                    odv.setBuyCost(og.getBuyCost());
                    odv.setReservDelyYn(og.getGoods().getReservGoodsYn());

                    odv.setBuyMed(og.getGoods().getBuyMed());

                    odv.setReservGoodsYn(og.getGoods().getReservGoodsYn());
                    odv.setReservGoodsDate(og.getGoods().getReservOutDate());

                    odv.setPackYn("N");
                    odv.setAnonyYn("N");
                    odv.setHappyCardYn("N");
                    odv.setReceiptYn("N");
                    odv.setMobileGoodsName(og.getGoods().getMobileGoodsName());
                    
                    odv.setGmarketOrderNo(og.getGmarketOrderNo());    // torderdt 테이블에 입력할 gmarket 주문번호 세팅
                    
                    
                    //E쿠폰 상품코드(엠하우스)
                    odv.setPartnershipGoodsCode(og.getGoods().getPartnershipGoodsCode());
                    
                    //2016.07.26 실시간 가격변동 
                    odv.setSaleMedia(og.getGoods().getSaleMedia());
                    odv.setGoodspriceseq(og.getGoods().getGoodspriceseq());
                    odv.setOrderMedia(data.getOrderMedia());
                    odv.setTvaOnlyYn(og.getGoods().getTvaOnlyYn());
                    
                    if(null == og.getGoodsPromo10()) {
                        odv.setGfInclYn("N");
                        odv.setGfYn("N");
                    }else {
                        odv.setGfInclYn("Y");
                        odv.setGfYn("N");
                    }
                    
                    odv.setShpTpCd(og.getShpTpCd());//SHOP구분코드
                    odv.setOrdQtyTpCd(og.getOrdQtyTpCd());//주문수량코드
                    
                    odv.setPrsClsfCd(og.getGoods().getBuyDivCode());
                    
                    odv.setGoodsSelectNo(goodsSelectNo);//상품선택시퀀스
                    
                    odv.setSplyPlanId(og.getSplyPlanId());//공급계획ID
                    odv.setSplyPlanDtlSeq(og.getSplyPlanDtlSeq());//공급계획상세일련번호
                    
                    odvList.add(odv);

                List<PayGiftGoodsVO> plists = og.getGoodsPromo10(); // 사은품 목록
                if (null != plists && 0 < plists.size()) {
                    for (PayGiftGoodsVO gg : plists) {
                        goodsSelectNo = orderMapper.selectGoodsSelectNo();
                        orderGSeq = StringUtil.increaseLpad(orderGSeq, 3, "0");
                        odv = new PayOrderdtVO();
                        odv.setOrderNo(orderNo);
                        odv.setOrderGSeq(orderGSeq);
                        odv.setOrderGb("10");
                        odv.setDoFlag("10");
                        odv.setGoodsGb("30");
                        odv.setMediaGb(data.getMediaGb());
                        odv.setMediaCode(data.getMediaCode());
                        odv.setGoodsCode(gg.getGiftGoodsCode());
                        odv.setGoodsdtCode(gg.getSelectGiftGoodsdtCode());
                        odv.setGoodsdtInfo(gg.getSelectGiftGoodsdtInfo());
                        odv.setOrderQty(og.getOrderQty());
                        odv.setSyslast(og.getOrderQty());
                        odv.setMdCode(gg.getMdCode());
                        odv.setWhCode(gg.getWhCode());
                        odv.setSaleYn("N");
                        odv.setDelyType(gg.getDelyType());
                        
                        //2016.04.28 직배송 프로세스 변경
                        //PRD_PRD_M 테이블의 DLV_MTD_TP_CD 값이 2 인 경우 DLV_CO_ID 사용 , 아닌경우 DEFAULT값("10") 저장
                        if("2".equals(gg.getDirectShipYn())){
                            odv.setDelyGb(gg.getCompanyDelyGb());
                        }else{
                            odv.setDelyGb("10");
                        }
                        
                        //odv.setCustDelyFlag("0");미사용
                        //odv.setSingleDueGb("00");미사용
                        //odv.setSaveamtGb("90");미사용
                        //odv.setSlipYn("Y");미사용
                        odv.setStockChkPlace(gg.getStockChkPlace());
                        odv.setDirectYn(gg.getDirectShipYn());
                        odv.setBuyPrice(gg.getBuyPrice());

                        odv.setVatRate(og.getGoods().getBuyVatRate());
                        odv.setBuyMed(gg.getBuyMed());
                        odv.setReservGoodsYn(gg.getReservGoodsYn());
                        odv.setReservGoodsDate(gg.getReservOutDate());

                        odv.setPackYn("N");
                        odv.setAnonyYn("N");
                        odv.setHappyCardYn("N");
                        odv.setReceiptYn("N");
                        odv.setMobileGoodsName(og.getGoods().getMobileGoodsName());
                        
                        //2015.03.05 상품의 사은품 사후 배송건 
                        if("Y".equals(gg.getMaingoodsDeliveryEndYn())){
                            odv.setGiftDeliveryTermDay(gg.getGiftDeliveryTermDay());
                            odv.setMaingoodsDeliveryEndYn(gg.getMaingoodsDeliveryEndYn());
                        }
                        
                        //2016.07.26 실시간 가격변동 
                        odv.setSaleMedia(gg.getSaleMedia());
                        odv.setGoodspriceseq(gg.getGoodspriceseq());
                        odv.setOrderMedia(data.getOrderMedia());
                        
                        //2017.01.06 사은품 한정수량 체크
                        odv.setLimitYn(gg.getLimitYn());
                        odv.setLimitQty(gg.getLimitQty());
                        odv.setPromoNo(gg.getPromoNo());
                        
                        odv.setGfInclYn("N");
                        odv.setGfYn("Y");
                        odv.setGfPrdtOrdId(orderNo);
                        odv.setGfPrdtOrdSeq(gfPrdtOrdSeq);
                        
                        odv.setShpTpCd(og.getShpTpCd());//SHOP구분코드
                        odv.setOrdQtyTpCd(gg.getOrdQtyTpCd());//주문수량코드
                        
                        odv.setGoodsSelectNo(goodsSelectNo);//상품선택시퀀스
                        
                        odv.setSplyPlanId(gg.getSplyPlanId());//공급계획ID
                        odv.setSplyPlanDtlSeq(gg.getSplyPlanDtlSeq());//공급계획상세일련번호
                        //odv.setPrsClsfCd(og.getGoods().getBuyDivCode());//사은품 매입유형 -> 기존 개발된 내용 : 사은품의 매입유형이 본품의 매입유형을 사용하고 있어 매출액 데이터 오류 발생됨.
                        // 사은품의 경우 사은품의 상품코드로 매입유형을 확인하여 사용하도록 수정 2020-03-31 by Andrew Kim
                        String gfPrsClsfCd = "";
                        gfPrsClsfCd = orderMapper.selectGfPrsClsfCd(gg.getGiftGoodsCode());
                        if(null != gfPrsClsfCd && !"".equals(gfPrsClsfCd)) {
                        	odv.setPrsClsfCd(gfPrsClsfCd);
                        } else {
                        	odv.setPrsClsfCd(og.getGoods().getBuyDivCode());    // 만약 매입유형코드가 없을 경우에는 본품의 매입유형 코드값으로 기본값 세팅 2020-03-31 by Andrew Kim
                        }
                        
                        // 사은품의 매출액 계산을 위해 사은품의 매입 원가를 확인한다.  2020-04-06 by Andrew Kim
                        double gfBuyCost = 0;
                        Map<String, Object> buyCostMap = new HashMap<String, Object>();
                        
                        if(null != gg.getGiftGoodsCode() && !"".equals(gg.getGiftGoodsCode())) {
                        	try {
                        		buyCostMap = orderMapper.selectGfBuyCost(gg.getGiftGoodsCode(), gg.getGoodspriceseq());
                        	} catch(Exception e) {
                        		logger.error("ERROR : " + e.toString());
                        	}
                        
	                        if(null != buyCostMap && 0 < buyCostMap.size()) {
	                        	gfBuyCost = Double.parseDouble(buyCostMap.get("PRS_COST").toString());
	                        	if(gfBuyCost > 0) {
	                        		odv.setBuyCost(gfBuyCost);
	                        	} else {
	                        		odv.setBuyCost(0);
	                        	}
	                        }
                        }
                        
                        odvList.add(odv);
                    }
                }
            }

            if (null != odvList && null != ogvList && 0 < odvList.size() && 0 < ogvList.size()) {
                orderSetting.setOdvList(odvList);
                orderSetting.setOgvList(ogvList);

                data.setOrderSetting(orderSetting);
            } else {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                logger.error("{}", "주문상품 정보가 없습니다.");
                throw new RestException("주문내역이 없습니다.");
            }
        } else {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            throw new RestException("주문내역이 없습니다.");
        }
    }
    
    void orderGoodsDcAmt(AlliancePayPurchaseVO data, String nonMemberYn) {
        if (null != data && null != data.getOrderList()
                && 0 < data.getOrderList().size()) {
            List<AlliancePayOrderGoodsInfoRVO> lists = data.getOrderList();
            double dcAmt = 0;

            double promo3090TotalPrice = 0;
            double promo70TotalPrice = 0;
            
            double arsDcTotalPrice = 0;    // 매체할인 총합 금액 표시용

            double couponTotalPrice = 0;
            
            double doubleCouponTotalPrice = 0;    // 중복쿠폰

            double salePrice = 0;
            double totalShopBrnExAmt = 0;			// 총 2차할인가격
            
            /* cafe24 해외몰 추가 start **/
            double salePriceGloval = 0; //해외몰 판매가 설정
            /* cafe24 해외몰 추가 end **/
            
            // 비회원이 아닌 경우만 가격할인 적용 - 비회원인 경우 가격할인 적용하지 않음
            if(!("Y").equals(nonMemberYn)) {
                for (AlliancePayOrderGoodsInfoRVO og : lists) {
    
                    // 가격할인 프로모션
                    if (null != og.getGoodsPromo30()) {
                        dcAmt = 0;
                        dcAmt = StringUtil.modAmt(dcAmt+ og.getGoodsPromo30().getDoAmt());
    
                        dcAmt = StringUtil.modAmt(dcAmt * og.getOrderQty());
                        og.setPromo3090Amt(StringUtil.modAmt(og.getPromo3090Amt() + dcAmt));
                    }
    
                    // ARS 할인
                    if (0 < og.getGoods().getArsDcAmt()) {
                        dcAmt = 0;
                        dcAmt = StringUtil.modAmt(dcAmt + og.getGoods().getArsDcAmt());
    
                        dcAmt = StringUtil.modAmt(dcAmt * og.getOrderQty());
                        og.setArsDcAmt(dcAmt);    // 매체 할인 금액을 별도로 내보내기 위해...
                        og.setPromo3090Amt(StringUtil.modAmt(og.getPromo3090Amt() + dcAmt));
                    }
    
                    promo3090TotalPrice += og.getPromo3090Amt();
                    promo70TotalPrice += og.getPromo70Amt();
                    couponTotalPrice += og.getCouponAmt();
                    doubleCouponTotalPrice += og.getDoubleCouponAmt();
                    arsDcTotalPrice += og.getArsDcAmt();
                    totalShopBrnExAmt += og.getTotalShopBrnExAmt();
    
                    salePrice += og.getGoods().getSalePrice() * og.getOrderQty();
                    /* cafe24 해외몰 추가 start **/
                    salePriceGloval +=  StringUtil.modAmt(og.getFncyPayAmt() * og.getCrncyExrt());
                    /* cafe24 해외몰 추가 end **/
                }
            }
            
            data.setPromo3090TotalPrice(promo3090TotalPrice);
            data.setPromo70TotalPrice(promo70TotalPrice);
            data.setArsDcTotalPrice(arsDcTotalPrice);    // 매체할인 총합 금액 추가 - 2016-12-12 by Andrew Kim
            data.setSalePrice(salePrice);
            data.setCouponTotalPrice(couponTotalPrice);
            data.setDoubleCouponTotalPrice(doubleCouponTotalPrice);    // 중복쿠폰 할인금액 추가 2017-01-19 by Andrew Kim
            data.setTotalShopBrnExAmt(totalShopBrnExAmt);    // 2차할인 총 금액 추가
            /* cafe24 해외몰 추가 start **/
            data.setSalePriceGloval(salePriceGloval); //해외몰 주문 금액
            /* cafe24 해외몰 추가 end **/
        } else {
            logger.error("Error : 주문데이터가 없습니다.");
        }
    }
    
    void setOrderGoodsDcAmt(AlliancePayPurchaseVO data, AlliancePayPurchaseRequestRVO input) throws CloneNotSupportedException {
        if (null != data && null != data.getOrderList() && 0 < data.getOrderList().size()) {
            List<AlliancePayOrderGoodsInfoRVO> lists = data.getOrderList();

            double dcAmt = 0;
            double dcAmtGoods = 0;
            double dcAmtMemb = 0; // 회원등급별 할인이 없으므로 0이다.

            // 비회원이 아닌 경우에만 할인 적용 - 비회원인 경우에는 모든 할인이 적용되지 않는다.
            if(!("Y").equals(input.getNonMemberYn())) {
                for (AlliancePayOrderGoodsInfoRVO og : lists) {
                    AlliancePayGoodsRVO tmpOg = new AlliancePayGoodsRVO();
                    tmpOg = (AlliancePayGoodsRVO) og.getGoods().clone();
                    
                    dcAmt = 0;
                    dcAmtGoods = 0;
                    dcAmtMemb = 0; // 회원등급별 할인이 없으므로 0이다.
                    tmpOg.setDcAmtGoods(0);
    
                    // 가격할인 프로모션
                    if (null != og.getGoodsPromo30()) {
                        dcAmt = 0;
                        dcAmt = StringUtil.modAmt(dcAmt + og.getGoodsPromo30().getDoAmt());
                        dcAmtGoods = StringUtil.modAmt(dcAmtGoods + dcAmt);
    
                        dcAmt = StringUtil.modAmt(dcAmt * og.getOrderQty());
                        tmpOg.setDcAmtGoods(StringUtil.modAmt(tmpOg.getDcAmtGoods() + dcAmt));
                    }
    
                    // ARS 할인
                    if (0 < tmpOg.getArsDcAmt()) {
                        dcAmt = 0;
                        dcAmt = StringUtil.modAmt(dcAmt + tmpOg.getArsDcAmt());
                        dcAmtGoods = StringUtil.modAmt(dcAmtGoods + dcAmt);
    
                        dcAmt = StringUtil.modAmt(dcAmt * og.getOrderQty());
                        tmpOg.setDcAmtGoods(StringUtil.modAmt(tmpOg.getDcAmtGoods() + dcAmt));
                    }
    
                    // 상품 1개 샀을때 할인 금액
                    tmpOg.setDcAmtBase(StringUtil.modAmt(dcAmtGoods + dcAmtMemb));
                    tmpOg.setPromoDcAmt(StringUtil.modAmt(dcAmtGoods + dcAmtMemb));//배송비계산시 필요
                    // 상품 수량 포함된 최종 할인금액
                    tmpOg.setDcAmtGoodsMemb(StringUtil.modAmt(tmpOg.getDcAmtGoods() + tmpOg.getDcAmtMemb()));
                    // 상품 수량 포함된 최종 할인 금액
                    tmpOg.setDcAmt(tmpOg.getDcAmtGoodsMemb());
                    //
                    tmpOg.setDcAmtDiv(StringUtil.modAmt(tmpOg.getDcAmt() - tmpOg.getDcAmtGoodsMemb()));
    
                    if(0 < tmpOg.getSalePrice()) {
                        double orgTotAmt = StringUtil.modAmt(tmpOg.getSalePrice() * og.getOrderQty());
                        tmpOg.setDcRateGoods(StringUtil.modAmt(tmpOg.getDcAmtGoods() / orgTotAmt * 100, 4, 2));
                        tmpOg.setDcRateGoodsMemb(StringUtil.modAmt(tmpOg.getDcAmtGoodsMemb() / orgTotAmt * 100, 4, 2));
                        tmpOg.setDcRateDiv(StringUtil.modAmt(tmpOg.getDcAmtDiv() / orgTotAmt * 100, 4, 2));
                        tmpOg.setDcRate(StringUtil.modAmt(tmpOg.getDcAmt() / orgTotAmt * 100, 4, 2));
                    }
                    og.setGoods(tmpOg);
                }
            }
        } else {
            logger.error("Error : 주문데이터가 없습니다.");
        }
    }
    
    void inviGoodsTypeCheck(AlliancePayPurchaseVO data) throws RestException {
        if (null != data && null != data.getOrderList()
                && 0 < data.getOrderList().size()) {
            List<AlliancePayOrderGoodsInfoRVO> lists = data.getOrderList();
            String inviGoodsType = "";
            String ecouponDivCode = "";
            String partnershipGoodsCode = "";
            
            for (AlliancePayOrderGoodsInfoRVO og : lists) {
                if ("".equals(inviGoodsType)) {
                    inviGoodsType = og.getGoods().getInviGoodsType();
                } else {
                    if (!inviGoodsType.equals(og.getGoods().getInviGoodsType())) {
                        throw new RestException("상품유형이 다릅니다.");
                    }
                }
                
                //2016.01.28 E쿠폰인경우 E쿠폰 종류 (E쿠폰주문인경우 단독주문)
                if ("20".equals(inviGoodsType) && "".equals(ecouponDivCode)) {
                    ecouponDivCode = og.getGoods().getEcouponDivCode();
                    partnershipGoodsCode = og.getGoods().getPartnershipGoodsCode();
                } 
            }
            data.setInviGoodsType(inviGoodsType);
            data.setEcouponDivCode(ecouponDivCode);
            data.setPartnershipGoodsCode(partnershipGoodsCode);
        } else {
            throw new RestException("주문데이타가 없습니다.");
        }
    }
    
    void calStockCheck(AlliancePayPurchaseVO data) throws RestException {
        try{
            List<PayOrderdtVO> odvList = data.getOrderSetting().getOdvList();
            List<PayOrderStockVO> stockInList = new ArrayList<PayOrderStockVO>();
            
            PayOrderStockVO si = null;
            
            for (PayOrderdtVO odt : odvList) {
                si = new PayOrderStockVO();
                si.setGoodsCode(odt.getGoodsCode());
                si.setGoodsdtCode(odt.getGoodsdtCode());
                si.setGoodsdtInfo(odt.getGoodsdtInfo());
                si.setOrderNo(odt.getOrderNo());
                si.setOrderGSeq(odt.getOrderGSeq());
                si.setGoodsSelectNo(odt.getGoodsSelectNo());
                si.setCounselQty(odt.getOrderQty());
                si.setDelyType(odt.getDelyType());
                si.setStockChkPlace(odt.getStockChkPlace());
                si.setDelyGb(odt.getDelyGb());
                si.setWhCode(odt.getWhCode());
                si.setCustNo(odt.getCustNo());
                si.setReceiverSeq(odt.getReceiverSeq());
                if ("30".equals(odt.getGoodsGb())) { //사은품
                    si.setSelectFlag("1");
                } else {
                    si.setSelectFlag("2");
                }
                si.setInsertId(data.getOrderId());
                si.setMediaCode(data.getMediaCode());
                si.setMediaGb(data.getMediaGb());

                stockInList.add(si);
                
            }
            data.setStockInList(stockInList);

        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            throw new RestException(e.getMessage());
        }
    }
    
    //주문정보 최종 저장 - 제휴사로부터 넘어온 주문정보를 최종 입력처리한다.
    public Map<String, Object> finalSave(AlliancePayPurchaseRequestRVO input, AlliancePayPurchaseVO order, String mediaType, String payMethod, String alliance, String allianceOrderNo, AllianceOrderRequestSVO orderRequest, HttpServletRequest req, HttpServletResponse res) {
        logger.info("=============== finalSave START =================");
        Map<String, Object> resultMap = new HashMap<String, Object>();
        
        Timestamp orderDate = order.getOrderDate();
        AlliancePayMemberRVO member = order.getMember();
        String orderNo = order.getOrderNo();
        
        // 배송 메시지 세팅
        input.setShipMsg(orderRequest.getDeliveryMessage());
        input.setLocalName(orderRequest.getLocalName()); //2021.09.07 해외몰 현지 고객명 추가 (localName)
        
        String orderGoodsName = "";
        if (1 < order.getOrderList().size()) {
            AlliancePayOrderGoodsInfoRVO cg = order.getOrderList().get(0);
            orderGoodsName = cg.getGoods().getMobileGoodsName() + "외 " + (order.getOrderList().size() - 1) + "건";
        } else {
            AlliancePayOrderGoodsInfoRVO cg = order.getOrderList().get(0);
            orderGoodsName = cg.getGoods().getMobileGoodsName();
        }
        
        String goodsType = order.getInviGoodsType();
        double usesaveamt = input.getUseSaveamt();
        
        PayOrderReceiptsVO receipts = null;
        boolean isPresent = false;
        
        List<PayOrderReceiptsVO> orderReceiptsList = new ArrayList<PayOrderReceiptsVO>();
        String orderMedia = order.getOrderMedia();
        String mediaCode = order.getMediaCode();
        String insertId = mediaType;
        String modifyId = mediaType;
        
        String pgType = "";
        if("GMARKET".equals(alliance)) {
            pgType = CodeConstants.CODE_GMARKET_PG;
        } else if("AUCTION".equals(alliance)) {
            pgType = CodeConstants.CODE_AUCTION_PG;
        } else if("11ST".equals(alliance)) {
            pgType = CodeConstants.CODE_11ST_PG;
        } else if("COUPANG".equals(alliance)) {
            pgType = CodeConstants.CODE_COUPANG_PG;
        } else if("WMP".equals(alliance)){
        	pgType = CodeConstants.CODE_WEMAKEPRICE_PG;
        }else if("LOTTEON".equals(alliance)){
        	pgType = CodeConstants.CODE_LOTTEON_PG;
        }else if("CAFE24".equals(alliance) 
        		|| "NAVER".equals(alliance) 
        		|| "KAKAO".equals(alliance)
        		|| "QUEENIT".equals(alliance)
	       		 /* cafe24 해외몰 추가 start **/
	       		||"SHOPIFY".equals(alliance)
                ||"SHOPIFYMY".equals(alliance)
                ||"SHOPIFYTW".equals(alliance)
	       		||"TMALLGL".equals(alliance)
                ||"LAZADASG".equals(alliance)
                ||"LAZADAMY".equals(alliance)
	       		 /* cafe24 해외몰 추가 end **/
       	) {
        	pgType = CodeConstants.CODE_CAFE24_PG;
        }else if("INTERPARK".equals(alliance)) {
            pgType = CodeConstants.CODE_INTERPARK_PG;
        }else if("KDEAL".equals(alliance)) {
            pgType = CodeConstants.CODE_KDEAL_PG;
        }else if("TMON".equals(alliance)) {
            pgType = CodeConstants.CODE_TMON_PG;
        }else if("SSG".equals(alliance)) {
            pgType = CodeConstants.CODE_SSG_PG;
        }else if("QUEENIT_API".equals(alliance)) {
            pgType = CodeConstants.CODE_QUEENIT_PG;
        }else if("HALFCLUB".equals(alliance)) {
            pgType = CodeConstants.CODE_HALFCLUB_PG;            
        }else if("FSPLUS".equals(alliance)) {
            pgType = CodeConstants.CODE_FSPLUS_PG;
        }else if ("NAVER_DIR".equals(alliance)) {
			pgType = CodeConstants.CODE_NAVERDIR_PG;
		}else if("MADLAN".equals(alliance)) {
            pgType = CodeConstants.CODE_MADLAN_PG;
        }
        
        
        // 결제 금액이 있을 경우 주문정보 입력용 데이터 생성
        if(0 < order.getOrderPrice()) {
            // Gmarket인 경우
            if("98".equals(pgType)) {
                if("CARD".equals(payMethod)) {
                    // 카드 결제인 경우 값 세팅
                    receipts = settingCardOrderReceipts(input, order, member, orderNo, orderDate, insertId, pgType);
                    orderReceiptsList.add(receipts);
                } else if("VBANK".equals(payMethod)){
                    // 무통장 입금인 경우 값 세팅
                    input.setPayMethod("4"); // 접수 상태로 만들기 위해서 셋팅(3200라인 참조)
                    receipts = settingVBankOrderReceipts(input, order, member, orderNo, orderDate, insertId, pgType);
                    orderReceiptsList.add(receipts);
                } else if("HP".equals(payMethod)) {
                    // 핸드폰 결제인 경우 값 세팅
                    receipts = settingHppOrderReceipts(input, order, member, orderNo, orderDate, insertId, pgType);
                    orderReceiptsList.add(receipts);
                } else {
                    // 실시간 계좌이체인 경우 값 세팅
                    receipts = settingDirectBankOrderReceipts(input, order, member, orderNo, orderDate, insertId, pgType);
                    orderReceiptsList.add(receipts);
                }
            }
        }else{
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            resultMap.put("code" ,"999");
            resultMap.put("result", "fail");
            resultMap.put("message", "주문 연계정보 저장 과정에서 오류가 발생되었습니다.");
            return resultMap;
        }
        
        List<PayReceiverVO> receiverList = null;
        PayReceiverVO receiver = new PayReceiverVO();
        receiverList = settingReceiver(input, member, insertId);
        
        for(PayReceiverVO rc : receiverList) {
            if("INSERT".equals(rc.getActionType())) {
                receiver = rc;
                break;
            }
        }
        
        //STEP 3-1 주문 마스터 정보 셋팅
        PayOrdermVO orderm = settingOrderm(input, member, orderNo, order, "", insertId);
        orderm.setIpAddr("");

        //STEP 3-2 주문상품 기본및 상세 정보 셋팅(settingOrderGoods:사은품)
        /** ord_ord_bsc_d 테이블 세팅!!!*/
        /** ord_ord_bsc_d 테이블 세팅!!!*/
        /** ord_ord_bsc_d 테이블 세팅!!!*/
        /** ord_ord_bsc_d 테이블 세팅!!!*/
        settingOrderdt(member, input, order, isPresent,"",null,"", insertId);
        settingOrderGoods(member, input, order, orderDate);

        //STEP 3-3 주문 상품정보
        List<PayOrderGoodsVO> orderGoodsList = order.getOrderSetting().getOgvList();

        //STEP 3-4 주문 상품 상세 정보
        List<PayOrderdtVO> orderdtList = order.getOrderSetting().getOdvList();

        //STEP 3-5 주문에 적용된 프로모션 정보
        Map<String, Object> promoMap = settingOrderPromo(orderGoodsList, order.getOrderList(), input.getSinglePaymentYn(),null);

        List<PayOrderPromoVO> orderPromoList = (List<PayOrderPromoVO>) promoMap.get("orderPromoList");
        
        // 제휴사의 경우 일시불 할인은 적용하지 않으므로 빼준다. 후불,무통장만 있음
        if(null != orderPromoList) {
            for(int i=0; i < orderPromoList.size(); i++) {
                if("70".equals(orderPromoList.get(i).getDoType())) {
                    orderPromoList.remove(i);
                    i--;
                }
            }
        }

        List<PayOrderPromoVO> burdenPromoList = (List<PayOrderPromoVO>) promoMap.get("burdenPromoList");
        
        PayCustSystemVO custSystem = settingCustSystem(member, orderDate);
        
        List<PayOrderShipCostVO> orderShipCostList = settingOrderShipCost(order.getOrderShipCostList(), orderNo, receiver, insertId);
        
        Map<String, Object> orderErrorMap = new HashMap<String, Object>();
        
        //STEP 3-6 STEP4로 진입, 각종 주문 관련 테이블 저장 (최최종이야 머야..)
        orderErrorMap = insertOrder(orderReceiptsList, receiverList, orderm, orderGoodsList, orderdtList,
                orderPromoList, burdenPromoList, custSystem, orderShipCostList,
                order.getOrderId(), member.getCustNo(),
                orderDate, orderNo, input);
        
        // 주문정보 입력 과정에서 오류가 발생된 경우 해당 오류관련 정보 return
        if(null != orderErrorMap && 0 < orderErrorMap.size()) {
            String resultCode = "";
            resultCode = String.valueOf(orderErrorMap.get("code"));
            if(!"200".equals(resultCode)) {
                return orderErrorMap;
            }
        }

        resultMap.put("code", "200");
        resultMap.put("result", "success");
        resultMap.put("message", "주문정보 입력에 성공하였습니다.");
        resultMap.put("custNo", member.getCustNo());
        resultMap.put("orderNo", orderNo);
        
        return resultMap;
    }
    public PayOrderReceiptsVO settingVBankOrderReceipts(AlliancePayPurchaseRequestRVO input, AlliancePayPurchaseVO order, AlliancePayMemberRVO member, String orderNo, Timestamp orderDate, String insertId, String pgType) {
        PayOrderReceiptsVO receipts = new PayOrderReceiptsVO();
        receipts.setOrderNo(orderNo);
        receipts.setDoFlag("10");
        receipts.setQuestAmt(order.getOrderPrice());
        receipts.setRepayPbAmt(order.getOrderPrice());
        receipts.setCustNo(member.getCustNo());
        receipts.setDepositor(member.getCustName());
        if(("Y").equals(input.getNonMemberYn())) {
            receipts.setDepositor(input.getBuyerName1());
        } else if(("비회원").equals(member.getCustName())) {
            receipts.setDepositor(input.getBuyerName1());
        }
        receipts.setSettleGb("11");    // 제휴(이베이) 무통장 주문이나 (PG사 없는) 결제 취소를 위해 외상매출로 설정
//        receipts.setOkDate(orderDate);
        receipts.setOkDate(null);
        receipts.setOkErrorCode("0000");
        receipts.setRemark2V("");
        receipts.setEndYn("Y");
        receipts.setReceiptDate(receipts.getOkDate());
        receipts.setReceiptPlanDate(orderDate);
        receipts.setReceiptAmt(order.getOrderPrice());
        receipts.setRemark("");
        receipts.setVanComp(pgType);
        receipts.setPayboxIdentifiant("");
        receipts.setCodDelyYn("N");
        receipts.setDivideYn("N");
        receipts.setSaveamtUseFlag("0");
        receipts.setOkNo("");
        receipts.setCardName("");
        receipts.setCardBankCode("");
        receipts.setCardNo("");
        receipts.setNorestYn("");
        receipts.setPayMonth(0);
        receipts.setOkMed("100");
        receipts.setPartialCancelYn("");
        receipts.setEndYn("Y");
        receipts.setProtxTxauthno("");
        receipts.setInsertId(insertId);
        receipts.setProcId(insertId);

        if(null == receipts.getOkDate() || "".equals(receipts.getOkDate().toString()) || Integer.parseInt(receipts.getDoFlag()) > 10) {
            receipts.setOkDate(orderDate);
            if(!receipts.getSettleGb().equals("03") ){
                receipts.setReceiptDate( orderDate );
            }
        }

        return receipts;
    }
    public PayOrderReceiptsVO settingCardOrderReceipts(AlliancePayPurchaseRequestRVO input, AlliancePayPurchaseVO order, AlliancePayMemberRVO member, String orderNo, Timestamp orderDate, String insertId, String pgType) {
        PayOrderReceiptsVO receipts = new PayOrderReceiptsVO();
        receipts.setOrderNo(orderNo);
        receipts.setDoFlag("90");
        receipts.setCustNo(member.getCustNo());
        receipts.setDepositor(member.getCustName());
        if(("Y").equals(input.getNonMemberYn())) {
            receipts.setDepositor(input.getBuyerName1());
        } else if(("비회원").equals(member.getCustName())) {
            receipts.setDepositor(input.getBuyerName1());
        }
        receipts.setSettleGb("11");    // 제휴사 매출의 경우 결제수단을 넣지 않고 무조건 외상매출로 입력
        receipts.setOkDate(orderDate);
        receipts.setOkErrorCode("0000");
        receipts.setRemark2V("");
        receipts.setEndYn("Y");
        receipts.setReceiptDate(receipts.getOkDate());
        receipts.setRemark("");
        receipts.setVanComp(pgType);
        receipts.setPayboxIdentifiant("");
        receipts.setCodDelyYn("N");
        receipts.setDivideYn("N");
        receipts.setSaveamtUseFlag("0");
        receipts.setOkNo("");
        receipts.setCardName("");
        receipts.setCardBankCode("");
        receipts.setCardNo("");
        receipts.setNorestYn("");
        receipts.setPayMonth(1);
        receipts.setOkMed("100");
        receipts.setPartialCancelYn("");
        receipts.setEndYn("Y");
        receipts.setProtxTxauthno("");
        receipts.setInsertId(insertId);
        receipts.setProcId(insertId);
        receipts.setQuestAmt(order.getOrderPrice());   // CLAIM_AMT 청구금액 
        receipts.setReceiptAmt(order.getOrderPrice()); // PAYI_AMT 입금금액
        receipts.setRepayPbAmt(order.getOrderPrice()); // RFN_PSS_AMT 환불가능금액

        if(null == receipts.getOkDate() || "".equals(receipts.getOkDate().toString()) || Integer.parseInt(receipts.getDoFlag()) > 10) {
            receipts.setOkDate(orderDate);
            if(!receipts.getSettleGb().equals("03") ){
                receipts.setReceiptDate( orderDate );
            }
        }

        return receipts;
    }
    
    /**
     * <pre>
     * 1. 개요 : 핸드폰 및 실시간 계좌이체 데이터 setting Service
     * 2. 처리내용 : DB에 입력할 핸드폰 및 실시간 계좌이체 데이터를 세팅한다.
     * </pre>
     * 
     * @Methoe Name : settingHppOrderReceipts
     * @param input
     * @param member
     * @param orderNo
     * @param orderDate
     * @param insertId
     * @param pgType
     * @return
     * @throws Exception
     */
    public PayOrderReceiptsVO settingHppOrderReceipts(AlliancePayPurchaseRequestRVO input, AlliancePayPurchaseVO order, AlliancePayMemberRVO member, String orderNo, Timestamp orderDate, String insertId, String pgType) {
        PayOrderReceiptsVO receipts = new PayOrderReceiptsVO();
        receipts.setOrderNo(orderNo);
        receipts.setSettleGb("11");
        receipts.setDoFlag("90");
        receipts.setCardNo("");
        receipts.setOkNo("");

        receipts.setQuestAmt(order.getOrderPrice());
        receipts.setRepayPbAmt(order.getOrderPrice());
        receipts.setReceiptAmt(order.getOrderPrice());
        receipts.setOkDate(orderDate);

        receipts.setRemark2V("");
        receipts.setRemark("");
        receipts.setPayboxIdentifiant("");
        receipts.setVanComp(pgType);

        receipts.setCardBankCode("");
        receipts.setCardName("핸드폰");
        receipts.setNorestYn("N");
        receipts.setPayMonth(0);
        receipts.setOkMed("000");
        receipts.setPartialCancelYn("N");
        receipts.setEndYn("Y");

        receipts.setCodDelyYn("N");
        receipts.setDivideYn("N");

        receipts.setInsertId(insertId);
        receipts.setProcId(insertId);

        if(null == receipts.getOkDate() || "".equals(receipts.getOkDate().toString()) || Integer.parseInt(receipts.getDoFlag()) > 10) {
            receipts.setOkDate(orderDate);
            if(!receipts.getSettleGb().equals("03") ){
                receipts.setReceiptDate( orderDate );
            }
        }
        return receipts;
    }
    
    /**
     * <pre>
     * 1. 개요 : 무통장 입금 데이터 setting Service
     * 2. 처리내용 : DB에 입력할 무통장 입금 데이터를 세팅한다.
     * </pre>
     * 
     * @Methoe Name : settingDirectBankOrderReceipts
     * @param input
     * @param member
     * @param orderNo
     * @param orderDate
     * @param insertId
     * @param pgType
     * @return
     * @throws Exception
     */
    public PayOrderReceiptsVO settingDirectBankOrderReceipts(AlliancePayPurchaseRequestRVO input, AlliancePayPurchaseVO order, AlliancePayMemberRVO member, String orderNo, Timestamp orderDate, String insertId, String pgType) {
        PayOrderReceiptsVO receipts = new PayOrderReceiptsVO();
        receipts.setOrderNo(orderNo);
        receipts.setDoFlag("90");
        receipts.setQuestAmt(order.getOrderPrice());
        receipts.setRepayPbAmt(order.getOrderPrice());
        receipts.setCustNo(member.getCustNo());
        receipts.setDepositor(member.getCustName());
        if(("Y").equals(input.getNonMemberYn())) {
            receipts.setDepositor(input.getBuyerName1());
        } else if(("비회원").equals(member.getCustName())) {
            receipts.setDepositor(input.getBuyerName1());
        }
        receipts.setSettleGb("11");
        receipts.setOkDate(orderDate);
        receipts.setOkErrorCode("0000");
        receipts.setRemark2V("");
        receipts.setEndYn("Y");
        receipts.setReceiptDate(null);
        receipts.setReceiptAmt(0);
        receipts.setRemark("");
        receipts.setVanComp(pgType);
        receipts.setPayboxIdentifiant("");
        receipts.setCodDelyYn("N");
        receipts.setDivideYn("N");
        receipts.setSaveamtUseFlag("N");
        receipts.setOkNo("");
        receipts.setProtxTxauthno("");
        receipts.setCardBankCode("");
        receipts.setCardName("");
        receipts.setReceiptPlanDate(orderDate);
        receipts.setNorestYn("N");
        receipts.setPayMonth(0);
        receipts.setOkMed("10");
        receipts.setPartialCancelYn("Y");
        receipts.setInsertId(insertId);
        receipts.setProcId(insertId);

        return receipts;
    }
    
    List<PayReceiverVO> settingReceiver(AlliancePayPurchaseRequestRVO input, AlliancePayMemberRVO member, String insertId) {
        List<PayReceiverVO> receiverList = new ArrayList<PayReceiverVO>();
        PayReceiverVO receiver = null;
        Boolean isBeforeAddr = false;
        String receiverSeq = memberMapper.getReceiverSeq(member.getCustNo());
        input.setNewReceiverSeq(receiverSeq);
        
        receiver = new PayReceiverVO();
         receiver.setReceiverSeq(receiverSeq);
         receiver.setActionType("INSERT");
         receiver.setDefaultYn("N");
         receiver.setUseYn("Y");
         receiver.setRoadAddrYn("N");
         receiver.setDefaultGu(input.getAddrCheck());
         
        // 공통 입력 부분
            receiver.setCustNo(member.getCustNo());
            receiver.setReceiver(input.getReceiverName());
            receiver.setReceiver1(input.getReceiverName());

            // 입력주소
            receiver.setReceiverPost(input.getInputPost());
            receiver.setReceiverPostSeq(input.getInputPostSeq());
            receiver.setReceiverPostAddr(input.getInputDetail());
            receiver.setReceiverPostSeqAddr(input.getInputPostSeqAddr());
            
            // 지번주소
            if(!CommonUtil.nvl(input.getJibunPost()).contentEquals("")
                    && !"999999".equals(input.getJibunPost())
                    && !"999998".equals(input.getJibunPost())
                    && !CommonUtil.nvl(input.getJibunPostSeq()).contentEquals("")
                    && !CommonUtil.nvl(input.getJibunDetail()).contentEquals("")){

                receiver.setReceiverStdPost(input.getJibunPost());
                receiver.setReceiverStdPostSeq(input.getJibunPostSeq());
                receiver.setReceiverStdPostAddr(input.getJibunDetail());
                receiver.setReceiverStdPostSeqAddr(input.getJibunPostSeqAddr());
            } else {
                receiver.setReceiverStdPost(null);
                receiver.setReceiverStdPostSeq(null);
                receiver.setReceiverStdPostAddr(null);
                receiver.setReceiverStdPostSeqAddr(null);
            }

            // 도로명
            if(!CommonUtil.nvl(input.getRoadPost()).contentEquals("")
                    && !"999999".equals(input.getRoadPost())
                    && !"999998".equals(input.getRoadPost())
                    && !CommonUtil.nvl(input.getRoadPostSeq()).contentEquals("")
                    && !CommonUtil.nvl(input.getRoadDetail()).contentEquals("")){

                receiver.setReceiverRoadPost(input.getRoadPost());
                receiver.setReceiverRoadPostSeq(input.getRoadPostSeq());
                receiver.setReceiverRoadPostAddr(input.getRoadDetail());
                receiver.setReceiverRoadPostSeqAddr(input.getRoadPostSeqAddr());
            } else {
                receiver.setReceiverRoadPost(null);
                receiver.setReceiverRoadPostSeq(null);
                receiver.setReceiverRoadPostAddr(null);
                receiver.setReceiverRoadPostSeqAddr(null);
            }
            
            // 배송지로 선택한 값
            receiver.setSelectAddr(input.getSelectAddr());

            // 전체주소
            receiver.setFullAddr(input.getFullAddr());

            // 전화번호
            if(!CommonUtil.nvl(input.getReceiverDdd()).contentEquals("")
                    && !CommonUtil.nvl(input.getReceiverTel1()).contentEquals("")
                    && !CommonUtil.nvl(input.getReceiverTel2()).contentEquals("")){

                receiver.setTel(input.getReceiverDdd() + input.getReceiverTel1() + input.getReceiverTel2());
                receiver.setReceiverDdd(input.getReceiverDdd());
                receiver.setReceiverTel1(input.getReceiverTel1());
                receiver.setReceiverTel2(input.getReceiverTel2());
            } else if(!CommonUtil.nvl(input.getReceiverHp1()).contentEquals("")
                    && !CommonUtil.nvl(input.getReceiverHp2()).contentEquals("")
                    && !CommonUtil.nvl(input.getReceiverHp3()).contentEquals("")) {
                receiver.setTel(input.getReceiverHp1() + input.getReceiverHp2() + input.getReceiverHp3());
                receiver.setReceiverDdd(input.getReceiverHp1());
                receiver.setReceiverTel1(input.getReceiverHp2());
                receiver.setReceiverTel2(input.getReceiverHp3());
            } else {
                receiver.setTel("");
                receiver.setReceiverDdd("");
                receiver.setReceiverTel1("");
                receiver.setReceiverTel2("");
            }

            // 휴대전화 번호
            receiver.setReceiverHp(input.getReceiverHp1() + input.getReceiverHp2() + input.getReceiverHp3());
            receiver.setReceiverHp1(input.getReceiverHp1());
            receiver.setReceiverHp2(input.getReceiverHp2());
            receiver.setReceiverHp3(input.getReceiverHp3());
        
            receiver.setValidTelYn("Y");
            receiver.setSmartOrderYn("N");

            receiver.setInsertId(insertId);
            receiver.setModifyId(insertId);
            
            if(!isBeforeAddr){
                receiverList.add(receiver);
            }

            return receiverList;
    }
    
    PayOrdermVO settingOrderm(AlliancePayPurchaseRequestRVO input, AlliancePayMemberRVO member, String orderNo, AlliancePayPurchaseVO order, String remoteIp, String insertId) {
        PayOrdermVO orderm = new PayOrdermVO();
        orderm.setOrderNo(orderNo);
        orderm.setCustNo(member.getCustNo());
        orderm.setMembGb(member.getMembGb());
        orderm.setOrderDate(order.getOrderDate());
        orderm.setOrderMedia(order.getOrderMedia());
        orderm.setInsertId(insertId);
        orderm.setIpAddr(remoteIp);
        orderm.setSenderName(input.getCustName());
        if(("Y").equals(input.getNonMemberYn())) {
            orderm.setSenderName(input.getBuyerName1());
        } else if(("비회원").equals(member.getCustName())) {
            orderm.setSenderName(input.getBuyerName1());
        } else {
            orderm.setSenderName(member.getCustName());
        }
        orderm.setChannel("");
        orderm.setChannelId("");

        return orderm;
    }
    
    void settingOrderdt(AlliancePayMemberRVO member, AlliancePayPurchaseRequestRVO input, AlliancePayPurchaseVO order, boolean isPresent, String salesCateCode,HttpServletRequest request, String ktgroupCategory, String insertId) {
        List<PayOrderdtVO> orderdtList = order.getOrderSetting().getOdvList();
        List<AlliancePayOrderGoodsInfoRVO> orderInfoList = order.getOrderList();
        String custNo = member.getCustNo();
        String orderDtDoFlag = "20";
        
        //가상계좌인경우 접수단계
        if("4".equals(input.getPayMethod())) {
            orderDtDoFlag = "10";
        }
        
        for(PayOrderdtVO dt : orderdtList) {

            dt.setCustNo(custNo);
            dt.setLocalName(input.getLocalName()); //2021.09.07 해외몰 현지 고객명 추가 (localName)
            dt.setReceiverSeq(input.getNewReceiverSeq());
            dt.setMediaGb(order.getMediaGb());
            
            dt.setMediaCode(order.getMediaCode());
            
            if(null != input.getChooseDelyDate()) {
                try {
                    DateFormat formatter;
                    formatter = new SimpleDateFormat("yyyy-MM-dd");
                     // you can change format of date
                    
                    Date date = formatter.parse(input.getChooseDelyDate());
                    
                    Timestamp timeStampDate = new Timestamp(date.getTime());
                    dt.setDelyHopeDate(timeStampDate);
                    dt.setDelyHopeYn("Y");    // 지정배송일이 있을 경우 지정배송일 유무값을 1로 변경해준다.
                } catch(Exception e) {
                    e.toString();
                }
            }
            
            //VC 매체코드인경우 mediaGb는 "05"로 수정
            if(order.getMediaCode().indexOf("VC") > -1){
                 dt.setMediaGb("05");
            }
            
            dt.setLastProcId(insertId);
            dt.setOrderDate(order.getOrderDate());
            dt.setLastProcId(insertId);

            // 사은품인 경우 아래 내용이 주석 처리되어 있어 사은품의 주문 상태가 접수로만 입력되는 오류 발생
            // 주석 제거 처리 2020-04-22 by Andrew Kim
            if("30".equals(dt.getGoodsGb())) {
                // 사은품
                dt.setCustDelyFlag("0");
                dt.setSingleDueGb("00");
                dt.setSaveamtGb("90");
                dt.setSlipYn("Y");
                dt.setDoFlag(orderDtDoFlag);

            } else {
            	
                for(AlliancePayOrderGoodsInfoRVO ogi : orderInfoList) {
                	
                    String goodsCode = ogi.getGoods().getGoodsCode();
                    String goodsdtCode = ogi.getGoodsdtCode();
                    int tmpOrderQty = ogi.getOrderQty();
                    if(goodsCode.equals(dt.getGoodsCode()) && goodsdtCode.equals(dt.getGoodsdtCode()) && tmpOrderQty == dt.getOrderQty() && ogi.getOrderGSeq().equals(dt.getOrderGSeq())) {
                        AlliancePayGoodsRVO goods = ogi.getGoods();

                        int orderQty =  dt.getOrderQty();
                        double dcAmt = goods.getDcAmt();
                        logger.info("dcAmt11-->"+dcAmt);
                        double dcRate = goods.getDcRate();
                        double orderAmt = StringUtil.modAmt(goods.getSalePrice() * orderQty);
                        if(ogi.getShopBrnExAmt() > 0) { // 2차할인
                        	logger.info("ogi.getShopBrnExAmt()-->"+ogi.getShopBrnExAmt());
                        	dcAmt = goods.getDcAmt() + ogi.getShopBrnExAmt();		// 2차할인 가격 할인가에 +
                        	dcRate = StringUtil.modAmt(dcAmt / orderAmt * 100, 4, 2);	// 2차할인을 더한 할인가로 할인율 구한다. 소수점 버림
                        }
                        double rsaleAmt = StringUtil.modAmt((orderAmt - dcAmt), 3);
                        //double oneAmt = StringUtil.modAmt(rsaleAmt / orderQty);//2개이상주문시 한개 기준으로 계산하면 부가세가 안맞음(반올림차이로 몇원차이남)
                        double rateAmt = StringUtil.modAmt(rsaleAmt / ((goods.getBuyVatRate() / 100) + 1));
                        double rsaleNet = StringUtil.modAmt((rsaleAmt -  StringUtil.modAmt(rsaleAmt - rateAmt)), 3);
                        if("1".equals(goods.getTaxYn())) {//과세일경우만
                            rsaleNet = StringUtil.modAmt(rsaleAmt / 1.1);
                        }
                        double rsaleVat = 0;
                        if(!"0".equals(goods.getTaxYn())){//TXTN_CLSF_CD(0:면세,1:과세,2:영세,X:없음)
                            rsaleVat = StringUtil.modAmt(( rsaleAmt - ( rsaleAmt - ( rsaleAmt - rateAmt ))), 3);
                        }
                        
                        logger.info("orderQty-->"+orderQty);
                        logger.info("dcAmt22-->"+dcAmt);
                        logger.info("dcRate-->"+dcRate);
                        logger.info("orderAmt-->"+orderAmt);
                        logger.info("rsaleAmt-->"+rsaleAmt);
                        logger.info("rateAmt-->"+rateAmt);
                        logger.info("rsaleNet-->"+rsaleNet);
                        
                        dt.setDoFlag(orderDtDoFlag);
                        dt.setSalePrice(goods.getSalePrice()); //SL_PC 
                        dt.setDcRateGoods(goods.getDcRateGoodsMemb());
                        dt.setDcAmtGoods(goods.getDcAmtGoods());
                        dt.setDcAmtMemb(goods.getDcAmtMemb());
                        dt.setDcAmtDiv(goods.getDcAmtDiv());
                        dt.setDcAmtCard(goods.getDcAmtCard());
                        dt.setSyslastDcGoods(goods.getDcAmtGoods());
                        dt.setSyslastDcMemb(goods.getDcAmtMemb());
                        dt.setSyslastDcDiv(goods.getDcAmtDiv());
                        dt.setSyslastDcCard(goods.getDcAmtCard());
                        dt.setMsg(input.getShipMsg());
                        dt.setSaveamt(goods.getSaveamt());
                        dt.setSaveamtGb((goods.getSaveamt() > 0) ? "00" : "90");
                        dt.setECouponEndDate(goods.getECouponEndDate());
                        dt.setExnPssYn(goods.getExnPssYn());//교환가능여부
                        dt.setRtnPssYn(goods.getRtnPssYn());//반품가능여부
                        dt.setDpPrdId(ogi.getDpPrdId()); //대표(전시)상품코드 추가 : https://jira.ktalpha.com/browse/MOBDXDEV-327
                        
                        /* cafe24 해외몰 추가 start **/
                        /* ########### 카페24 해외몰 직매입 영향 받는 항목(ORD_ORD_BSC_D 데이터 세팅)############### */
                        if(null != ogi.getPrsClsfCd()
                                && ( ogi.getPrsClsfCd().equals("00") || ogi.getPrsClsfCd().equals("20") )
                        		&& ( order.getMediaCode().equals("GL01") || order.getMediaCode().equals("GL02") || order.getMediaCode().equals("GL03") || order.getMediaCode().equals("GL04") || order.getMediaCode().equals("GL05") || order.getMediaCode().equals("GL06") )){//쇼피다, 티몰, 라자다 직매입일때 금액 설정
                        	
                            double ordAmt = StringUtil.modAmt(ogi.getFncyPayAmt() * ogi.getCrncyExrt() ); //구매금액 소숫점 첫째자리 반올림
                            
                            dt.setVatRate(0);    	//과세율(TXTN_RT)  //영세로 표기해야 하지만 현재 영세로 가져올수 없는 조건임
                            dt.setOrderAmt(ordAmt);	//주문금액 ORD_AMT
                            dt.setDcRate(0);		//할인율(DSN_RT)
                            dt.setDcAmt(0);			//할인금액(DSN_AMT) 
                            dt.setRsaleNet(ordAmt);	//매출공급금액(SLS_SPLY_AMT)
                            dt.setSyslastNet(ordAmt);//실제주문순금액(RL_ORD_NAMT), 총잔여순금액(TOTAL_RM_NAMT) 
                            dt.setRsaleVat(0);		//실제주문부가세금액(RL_ORD_VAT_AMT) 
                            dt.setRsaleAmt(ordAmt);	//실제주문금액(RL_ORD_AMT) 
                            dt.setSyslastDc(0);		//총잔여할인금액(TOTAL_RM_DSN_AMT) 
                            dt.setSyslastVat(0);	//총잔여부가세금액( TOTAL_RM_VAT_AMT) 
                            dt.setSyslastAmt(ordAmt); //총잔여금액(TOTAL_RM_AMT) 
                            dt.setCrncyTpCd(ogi.getCrncyTpCd()); //통화 국가코드
                            dt.setFncyPayAmt(ogi.getFncyPayAmt()); //고객이 외화로 결제한 금액
                            dt.setCrncyExrt(ogi.getCrncyExrt()); //통화 환율
                        } else { //국내몰
                        	dt.setVatRate(goods.getBuyVatRate());	//과세율(TXTN_RT)
                        	dt.setOrderAmt(orderAmt); 				//주문금액 ORD_AMT
                        	dt.setDcRate(dcRate);					//할인율(DSN_RT)
                        	dt.setDcAmt(dcAmt);						//할인금액(DSN_AMT) 
                        	dt.setRsaleNet(rsaleNet);				//매출공급금액(SLS_SPLY_AMT) 직매입일시 해당 값만을 사용 
                        	dt.setSyslastNet(rsaleNet);				//실제주문순금액(RL_ORD_NAMT), 총잔여순금액(TOTAL_RM_NAMT) 
                        	dt.setRsaleVat(rsaleVat);				//실제주문부가세금액(RL_ORD_VAT_AMT) 
                        	dt.setRsaleAmt(rsaleAmt);				//실제주문금액(RL_ORD_AMT) 
                        	dt.setSyslastDc(dcAmt);					//총잔여할인금액(TOTAL_RM_DSN_AMT) 
                        	dt.setSyslastVat(rsaleVat);				//총잔여부가세금액( TOTAL_RM_VAT_AMT) 
                        	dt.setSyslastAmt(rsaleAmt);				//총잔여금액(TOTAL_RM_AMT) 
                        }
                        
                        // 증정일 경우
                        if(isPresent) {
                            dt.setSingleDueGb("08");
                        } else {
                            dt.setSingleDueGb("00");
                        }

                        if("30".equals(dt.getGoodsGb())) {
                    		dt.setCustDelyFlag("0");
                            dt.setSingleDueGb("00");
                            dt.setSaveamtGb("90");
                            dt.setSlipYn("Y");
                            dt.setDoFlag(orderDtDoFlag);
                    	}
                        
                        break;
                    }
                }
            }
        }
        order.getOrderSetting().setOdvList(orderdtList);
    }
    
    void settingOrderGoods(AlliancePayMemberRVO member, AlliancePayPurchaseRequestRVO input, AlliancePayPurchaseVO order, Timestamp orderDate) {
        List<PayOrderGoodsVO> orderGoodsList = order.getOrderSetting().getOgvList();
        List<AlliancePayOrderGoodsInfoRVO> orderInfoList = order.getOrderList();

        String hp = input.getReceiverHp1() + input.getReceiverHp2() + input.getReceiverHp3();
        String inviGoodsType = order.getInviGoodsType();
        for(PayOrderGoodsVO ogv : orderGoodsList) {
            for(AlliancePayOrderGoodsInfoRVO dt : orderInfoList) {
                if(ogv.getOrderGSeq().equals(dt.getOrderGSeq())) {
                    double dcAmt = dt.getGoods().getDcAmt();
                    double dcRate = dt.getGoods().getDcRate();
                    if(dt.getShopBrnExAmt() > 0) { // 2차할인
                    	logger.info("settingOrderGoods dt.getShopBrnExAmt()-->"+dt.getShopBrnExAmt());
                    	dcAmt = dt.getGoods().getDcAmt() + dt.getShopBrnExAmt();		// 2차할인 가격 할인가에 +
                    	dcRate = StringUtil.modAmt(dcAmt / (dt.getGoods().getSalePrice()*ogv.getOrderQty()) * 100, 4, 2);	// 2차할인을 더한 할인가로 할인율 구한다. 소수점 버림
                    }
                    ogv.setDcRate(dcRate);
                    ogv.setDcAmt(dcAmt);
                    ogv.setDcAmtGoods(dt.getGoods().getDcAmtGoods());
                    ogv.setDcAmtMemb(dt.getGoods().getDcAmtMemb());
                    ogv.setDcAmtDiv(dt.getGoods().getDcAmtDiv());
                    ogv.setDcAmtCard(dt.getGoods().getDcAmtCard());
                    ogv.setOrderDate(orderDate);
                    
                    //2016.06.24 실시간 가격 변동
                    ogv.setSaleMedia(dt.getGoods().getSaleMedia());
                    ogv.setGoodspriceseq(dt.getGoods().getGoodspriceseq());
                    
                    if (!"00".equals(inviGoodsType)) {
                        ogv.setCounselTel(hp);
                    }
                    
                    //2016.03.11 E쿠폰 받는사람 이름 
                    if("20".equals(inviGoodsType)){
                        ogv.setCounselName(input.getReceiverName());
                    }
                    
                    // 상담상품인 경우 상담 신청자 이름 - 2016-12-13 by Andrew Kim
                    if("10".equals(inviGoodsType)) {
                        ogv.setCounselName(input.getReceiverName());
                    }
                    break;
                }
            }
        }
        order.getOrderSetting().setOgvList(orderGoodsList);
    }
    
    Map<String, Object> settingOrderPromo(List<PayOrderGoodsVO> orderGoodsList, List<AlliancePayOrderGoodsInfoRVO> orderInfoList, String singlePaymentYn,HttpServletRequest  request) {
        List<PayOrderPromoVO> orderPromoList = new ArrayList<PayOrderPromoVO>();
        List<PayOrderPromoVO> burdenPromoList = new ArrayList<PayOrderPromoVO>();
        PayOrderPromoVO orderPromo = null;
        List<PayGiftGoodsVO> giftList = null;

        for(PayOrderGoodsVO og : orderGoodsList) {
            for(AlliancePayOrderGoodsInfoRVO g : orderInfoList) {
                if(og.getOrderGSeq().equals(g.getOrderGSeq())) {
                    // 사은품
                    if(null != g.getGoodsPromo10() && 0 < g.getGoodsPromo10().size()) {
                        giftList = g.getGoodsPromo10();
                        for(PayGiftGoodsVO gi : giftList) {
                            orderPromo = new PayOrderPromoVO();
                            orderPromo.setPromoNo(gi.getPromoNo());
                            orderPromo.setAppType(gi.getAppType());
                            orderPromo.setDoType(gi.getDoType());
                            orderPromo.setOrderNo(og.getOrderNo());
                            orderPromo.setOrderGSeq(og.getOrderGSeq());
                            orderPromo.setValidDays(gi.getValidDays());
                            orderPromo.setProcAmt((gi.getOwnProcCost() + gi.getEntpProcCost()) * g.getOrderQty());
                            orderPromo.setProcCost(gi.getOwnProcCost() + gi.getEntpProcCost());
                            orderPromo.setOwnProcCost(gi.getOwnProcCost());
                            orderPromo.setEntpProcCost(gi.getEntpProcCost());
                            orderPromo.setEntpCode(CommonUtil.nvl(gi.getEntpCode()).contentEquals("") ? "" : gi.getEntpCode());
                            
                            orderPromoList.add(orderPromo);
                        }
                    }

                    // 가격할인
                    if(null != g.getGoodsPromo30()) {
                        orderPromo = setOrderPromo(g.getGoodsPromo30(), og.getOrderNo(), og.getOrderGSeq(), g.getOrderQty());
                        orderPromoList.add(orderPromo);
                    }

                    if(null != g.getGoodsPromoList() && 0 < g.getGoodsPromoList().size()) {
                        for(PayPromoVO promo : g.getGoodsPromoList()) {
                            if(!"50".equals(promo.getDoType()) && !"60".equals(promo.getDoType())) {
                                orderPromoList.add(setOrderPromo(promo, og.getOrderNo(),  og.getOrderGSeq(), g.getOrderQty()));
                            }
                        }
                    }
                    
                    // 당사부담할인 데이터 셋팅(2차할인)
                    if(g.getShopBrnExAmt() > 0) {
                    	
                    	int shopBrnExAmt = 0;
                    	
                    	// 2차할인 데이터는 합산으로 내려옴.
                    	// 신규 주문 인입이라 나머지 상관없이 갯수로 나누어 할인액 셋팅.
                    	if(g.getOrderQty() > 1) {
                    		shopBrnExAmt = (int) (g.getShopBrnExAmt() / g.getOrderQty());
                    	} else {
                    		shopBrnExAmt = (int) g.getShopBrnExAmt();
                    	}
                    	
                        orderPromo = new PayOrderPromoVO();
                        orderPromo.setDoType("30");	// 가격할인
                        orderPromo.setPromoNo("299912315000M"); // 2차할인프로모션 지정 코드
                        orderPromo.setOrderNo(og.getOrderNo());
                        orderPromo.setOrderGSeq(og.getOrderGSeq());
                        orderPromo.setOwnProcCost(shopBrnExAmt);
                        orderPromo.setProcAmt(g.getShopBrnExAmt());
                        orderPromo.setProcCost(shopBrnExAmt);
                        
                    	burdenPromoList.add(orderPromo);
                    }
                }
            }
        }

        Map<String, Object> promoMap = new HashMap<String, Object>();
        if(1 > orderPromoList.size() ){
            orderPromoList = null;
        }

        promoMap.put("orderPromoList", orderPromoList);
        promoMap.put("burdenPromoList", burdenPromoList);
        promoMap.put("lotteryPromoCustList", null);
        promoMap.put("couponIssieList", null);

        return promoMap;
    }
    
    PayOrderPromoVO setOrderPromo(PayPromoVO promo, String orderNo, String orderGSeq, int orderQty) {
        PayOrderPromoVO orderPromo = new PayOrderPromoVO();
        orderPromo = new PayOrderPromoVO();
        orderPromo.setPromoNo(promo.getPromoNo());
        orderPromo.setAppType(promo.getAppType());
        orderPromo.setDoType(promo.getDoType());
        orderPromo.setOrderNo(orderNo);
        orderPromo.setOrderGSeq(orderGSeq);
        orderPromo.setValidDays(promo.getValidDays());
        

        /** 할인금액의 당사부담, 협력업체 부담 계산 필요 없으므로 제거 2020-04-20 by Andrew Kim
        if("20".equals(promo.getDoType()) && "2".equals(promo.getAmtRateFlag())) {
            promo.setOwnProcCost(SPPaymentUtil.modAmt(promo.getDoAmt() * (100 - promo.getEntpProcCost()) / 100, SPConstants.MODE_FLOOR));
            promo.setEntpProcCost(promo.getDoAmt() - promo.getOwnProcCost() );
        }
        **/

        orderPromo.setProcAmt((promo.getOwnProcCost() + promo.getEntpProcCost()) * orderQty);
        orderPromo.setProcCost(promo.getOwnProcCost() + promo.getEntpProcCost());
        orderPromo.setOwnProcCost(promo.getOwnProcCost());
        orderPromo.setEntpProcCost(promo.getEntpProcCost());
        orderPromo.setEntpCode(CommonUtil.nvl(promo.getEntpCode()).contentEquals("") ? "" : promo.getEntpCode());

        return orderPromo;
    }
    
    PayCustSystemVO settingCustSystem(AlliancePayMemberRVO member, Timestamp orderDate) {
        PayCustSystemVO custSystem = new PayCustSystemVO();

        custSystem.setCustGb(member.getCustGb());
        custSystem.setMembGb(member.getMembGb());
        custSystem.setCustNo(member.getCustNo());

        if("Y".equals(member.getFirstOrderYn())) {
            custSystem.setFirstMsaleGb("02");
            custSystem.setFirstOrderDate(orderDate);
        }

        custSystem.setModifyDate(orderDate);
        return custSystem;
    }
    
    List<PayOrderShipCostVO> settingOrderShipCost(List<PayOrderShipCostVO> orderShipCostList, String orderNo, PayReceiverVO receiver, String insertId) {
        List<PayOrderShipCostVO> orderShipList = new ArrayList<PayOrderShipCostVO>();
        for (PayOrderShipCostVO osc : orderShipCostList) {
            osc.setOrderNo(orderNo);
            osc.setReceiverSeq(receiver.getReceiverSeq());
            osc.setType("10");
            osc.setInsertId(insertId);
            orderShipList.add(osc);
        }
        return orderShipList;
    }
    
    Map<String, Object> insertOrder(List<PayOrderReceiptsVO> orderReceiptsList,
            List<PayReceiverVO> receiverList,
            PayOrdermVO orderm,
            List<PayOrderGoodsVO> orderGoodsList,
            List<PayOrderdtVO> orderdtList,
            List<PayOrderPromoVO> orderPromoList,
            List<PayOrderPromoVO> burdenPromoList,
            PayCustSystemVO custSystem,
            List<PayOrderShipCostVO> orderShipCostList,
            String insertId,
            String custNo,
            Timestamp orderDate,
            String orderNo,
            AlliancePayPurchaseRequestRVO input) {
        
        logger.info("==================== insertOrder START =====================");
        Map<String, Object> resultMap = new HashMap<String, Object>();
        try {
            int executeCount = 0;

            //STEP 4-1 주문 진입시 INSERT했던 고객 정보 마지막 단계에서 날짜 현행화
            // 구매일 업데이트
            if (null != custSystem) {
                logger.debug("{}", "======== ORD_CST_ORD_PRST_S UPDATE START ==========");
                custSystem.setModifyId(insertId);
                executeCount = memberMapper.updatePayFirstOrderDate(custNo, orderDate, orderm.getOrderMedia(), insertId);
                if(1 > executeCount) {
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    logger.error("{}", "사용자 구매일 저장 오류");
                    resultMap.put("code", "440");
                    resultMap.put("result", "fail");
                    resultMap.put("message", "사용자 구매일 저장 오류");
                    return resultMap;
                }
                logger.debug("{}", "======== ORD_CST_ORD_PRST_S UPDATE END   ==========");
            }
            
            //STEP 4-2 배송지 정보 저장
            // 배송지 저장
            if (null != receiverList && 0 < receiverList.size()) {
                logger.debug("{}", "======== ORD_CST_DLV_ADDR_D INSERT START ==========");
                for (PayReceiverVO receiver : receiverList) {
                    receiver.setInsertId(insertId);
                    receiver.setModifyId(insertId);

                    logger.debug("receiver insert : {}", ConvertUtil.objectToJson(receiver));
                    // 새로 들어온 주소를 기본 배송지로 선택한 경우 기존의 기본 배송지는 기타 배송지로 변경이 되어야 함    
                    // 기존의 기본 배송지 존재유무 확인
                    // 사용자가 입력하고자 하는 주소가 기본 배송지인 경우에만 기존의 기본 배송지 정보를 기타 배송지로 변경 2017-04-14 by Andrew Kim
                    if("defaultAddr".equals(receiver.getDefaultGu()) || "Y".equals(receiver.getDefaultYn())) {
                        List<Map<String, Object>> chkDefaultReceiverCntList = new ArrayList<Map<String, Object>>();
                        
                        try {
                            Map<String, Object> defaultReceiverSelectMap = new HashMap<String, Object>();
                            defaultReceiverSelectMap.put("custNo", receiver.getCustNo());
                            
                            chkDefaultReceiverCntList = memberMapper.getDefaultReceiverCntList(defaultReceiverSelectMap);
                            
                            // 기존의 기본 배송지가 있을 경우 기존 기본 배송지 정보를 기타 배송지로 업데이트
                            if(0 < chkDefaultReceiverCntList.size()) {
                                for(int i=0; i < chkDefaultReceiverCntList.size(); i++) {
                                    try {
                                        Map<String, Object> receiverUpdateMap = new HashMap<String, Object>();
                                        receiverUpdateMap.put("receiverSeq", chkDefaultReceiverCntList.get(i).get("receiverSeq"));
                                        receiverUpdateMap.put("custNo", receiver.getCustNo());
                                        
                                        memberMapper.updateDefaultReceiverStatus(receiverUpdateMap);
                                    } catch(Exception e) {
                                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                        logger.error("{}", "기존 배송지를 기타 배송지로 변경하는 과정에서 오류가 발생되었습니다.");
                                        resultMap.put("code", "514");
                                        resultMap.put("result", "fail");
                                        resultMap.put("message", "배송지 정보 변경 오류");
                                        return resultMap;
                                    }
                                }
                            }
                        } catch(Exception e) {
                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                            logger.error("{}", "기본 배송지 유무 확인 오류");
                            resultMap.put("code", "515");
                            resultMap.put("result", "fail");
                            resultMap.put("message", "기본 배송지 유무 확인 오류");
                            return resultMap;
                        }
                    }
                    
                    executeCount = memberMapper.insertPayReceiver(receiver);
                    if(1 > executeCount) {
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        logger.error("{}", "배송지 정보 저장 오류");
                        resultMap.put("code", "516");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "배송지 정보 저장 오류");
                        return resultMap;
                    }
                }
                logger.debug("{}", "======== ORD_CST_DLV_ADDR_D INSERT END   ==========");
            }

            //STEP 4-3 주문 마스터 정보 저장
            if (null != orderm) {
                logger.debug("{}", "======== ORD_ORD_BSC_M INSERT START ==========");
                orderm.setOrderNo(orderNo);
                orderm.setCustNo(custNo);
                orderm.setOrderDate(orderDate);
                orderm.setInsertId(insertId);
                String firstOrderDate = memberMapper.selectPayFirstOrderDate(custNo);
                
                executeCount = orderMapper.insertPayOrderm(orderm);
                if(1 > executeCount) {
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    logger.error("{}", "주문 마스터 저장 오류");
                    resultMap.put("code", "441");
                    resultMap.put("result", "fail");
                    resultMap.put("message", "주문 마스터 정보 저장 오류");
                    return resultMap;
                }
                logger.debug("{}", "======== ORD_ORD_BSC_M INSERT END   ==========");
                
                if("".equals(firstOrderDate) || firstOrderDate== null){
                    Map<String,Object> param = new HashMap<String,Object>();
                    param.put("cust_no", custNo);
                    param.put("first_order_date",orderDate);
                    param.put("first_msale_gb","02");
                    param.put("modify_id",insertId);
                    orderMapper.updateFirstOrderDate(param); 
                }
                
                // 최종 주문일을 항상 남기도록 처리 추가 - 2017-05-17 by Andrew Kim
                Map<String, Object> updateMap = new HashMap<String, Object>();
                updateMap.put("custNo", custNo);
                updateMap.put("last_order_date", orderDate);
                updateMap.put("modify_id", insertId);
                
                orderMapper.updateLastOrderDate(updateMap);
                
            }
            else {
                orderm = new PayOrdermVO();
            }

            //STEP 4-4 주문 상품 기본정보 저장
            if (null != orderGoodsList && 0 < orderGoodsList.size()) {
                logger.debug("{}", "======== ORD_ORD_PRD_D INSERT START ==========");
                for (PayOrderGoodsVO og : orderGoodsList) {
                    og.setOrderNo(orderNo);
                    og.setCustNo(custNo);
                    og.setOrderDate(orderDate);
                    og.setInsertId(insertId);
                    
                    // 상품코드로 상품 마스터 테이블에 있는 해당 상품의 배송비 일련번호 조회하여 주문상품 기본정보 저장 시 사용 2020-05-14 by Andrew Kim
                    if(null != og.getGoodsCode() && !"".equals(og.getGoodsCode())) {
                    	String dlvfSeq = orderMapper.getDlvfSeq(og.getGoodsCode());
                    	if(null != dlvfSeq && !"".equals(dlvfSeq)) {
                    		og.setDlvfSeq(dlvfSeq);
                    	}
                    }
                    
                 // ORD_ORD_PRD_D 테이블 insert
                    executeCount = orderMapper.insertPayOrderGoods(og);
                    if(1 > executeCount) {
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        logger.error("{}", "주문 기본 저장 오류");
                        resultMap.put("code", "442");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "주문 기본 상품정보 정보 저장 오류");
                        return resultMap;
                    }
                }
                logger.debug("{}", "======== ORD_ORD_PRD_D INSERT END   ==========");
            }

            //STEP 4-5 주문 상품 상세정보 저장
            List<PayOrderStockVO> stockUList = new ArrayList<PayOrderStockVO>();
            if (null != orderdtList && 0 < orderdtList.size()) {
                logger.debug("{}", "======== ORD_ORD_BSC_D INSERT START ==========");

                int cnt = 0;

                PayOrderStockVO stockU = null;
                for (PayOrderdtVO dt : orderdtList) {
                    //배송예정일,출고예정일
                    OrderProductSVO orderProductSVO = new OrderProductSVO();
                    orderProductSVO = orderMapper.getStkoDlv(dt.getGoodsCode());
                    try {
                        DateFormat formatter;
                        formatter = new SimpleDateFormat("yyyy-MM-dd");
                        Date date = formatter.parse(setStkoDlvArrDate(orderProductSVO,true));
                        Timestamp timeStampDate = new Timestamp(date.getTime());                        
                        dt.setDelyHopeDate(timeStampDate);//배송예정일
                        
                        date = formatter.parse(setStkoDlvArrDate(orderProductSVO,false));
                        timeStampDate = new Timestamp(date.getTime());
                        dt.setStkoArrDate(timeStampDate);//출고예정일
                        
                    } catch(Exception e) {
                        e.toString();
                    }
                    
                    if(null != input) {
                        if("Y".equals(input.getChooseDelyDateYn()) && null != input.getChooseDelyDate()) {
                            dt.setDelyHopeYn("Y");
                            try {
                                DateFormat formatter;
                                formatter = new SimpleDateFormat("yyyy-MM-dd");
                                Date date = formatter.parse(input.getChooseDelyDate());
                                Timestamp timeStampDate = new Timestamp(date.getTime());
                                
                                dt.setDelyHopeDate(timeStampDate);
                            } catch(Exception e) {
                                e.toString();
                            }
                        }
                    }
                    dt.setOrderNo(orderNo);
                    dt.setCustNo(custNo);
                    dt.setOrderDate(orderDate);
                    dt.setLastProcId(insertId);
                    
                 // MD 사용자 아이디 저장을 위한 조회 처리 추가 2020-12-18 by Andrew Kim
                    if(StringUtils.isNotEmpty(dt.getGoodsCode())) {
                    	String mdUsrId = "";
                    	Map<String, Object> paramMap = new HashMap<String, Object>();
                    	paramMap.put("prdId", dt.getGoodsCode());
                    	
                    	mdUsrId = orderMapper.selectMdUsrId(paramMap);
                    	
                    	if(null != mdUsrId && !"".equals(mdUsrId)) {
                    		dt.setMdUsrId(mdUsrId);
                    	}
                    }
                    
                    // ORD_ORD_BSC_D 테이블 INSERT
                    executeCount = orderMapper.insertPayOrderdt(dt);
                    
                    if(1 > executeCount) {
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        logger.error("{}", "주문상세 저장 오류");
                        resultMap.put("code", "443");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "주문 상세정보 저장 오류");
                        return resultMap;
                    }

                    stockU = new PayOrderStockVO();
                    stockU.setGoodsCode(dt.getGoodsCode());
                    stockU.setGoodsdtCode(dt.getGoodsdtCode());
                    stockU.setDoFlag(dt.getDoFlag());
                    stockU.setOrderQty(dt.getOrderQty());
                    stockU.setWhCode(dt.getWhCode());
                    stockU.setModifyId(insertId);
                    stockU.setOrderNo(orderNo);
                    stockU.setOrderGSeq(dt.getOrderGSeq());
                    stockU.setInsertDate(orderDate);
                    stockU.setOrdQtyTpCd(dt.getOrdQtyTpCd());
                    stockU.setGoodsSelectNo(dt.getGoodsSelectNo());
                    stockUList.add(stockU);
                }
                logger.debug("{}", "======== ORD_ORD_BSC_D INSERT END   ==========");
            }

            //STEP 4-6 결제 수단 정보
            if (null != orderReceiptsList && 0 < orderReceiptsList.size()) {
                logger.debug("{}", "======== ORD_ORD_PAY_D INSERT START ==========");
                for (PayOrderReceiptsVO ors : orderReceiptsList) {
                    if(CommonUtil.nvl(ors.getReceiptNo()).contentEquals("")) {
                        String receiptsNo = orderMapper.selectPayReceiptsNo();
                        ors.setReceiptNo(receiptsNo);
                    }
                    ors.setOrderNo(orderNo);
                    ors.setCustNo(custNo);
                    ors.setProcDate(orderDate);
                    ors.setProcId(insertId);

                    if (null == ors.getOkDate() && 10 < Integer.parseInt(ors.getDoFlag())) {
                        ors.setOkDate(orderDate);
                        if (!"03".equals(ors.getSettleGb())) {
                            ors.setReceiptDate(orderDate);
                        }
                    }

                    if (null == ors.getOkDate() && 10 == Integer.parseInt(ors.getDoFlag())) {
                        ors.setOkDate(orderDate);
                        if (!"03".equals(ors.getSettleGb())) {
                            ors.setReceiptDate(orderDate);
                        }
                    }

                    // ORD_ORD_PAY_D insert
                    executeCount = orderMapper.insertPayOrderreceipts(ors);
                    if(1 > executeCount) {
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        logger.error("{}", "결제수단 저장 오류");
                        resultMap.put("code", "445");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "결제수단 저장 오류");
                        return resultMap;
                    }
                }
                logger.debug("{}", "======== ORD_ORD_PAY_D INSERT END   ==========");
            }

            logger.debug("{}", "======== ORD_ORD_STOCK_D INSERT START ==========");
            PayCounselVO counsel = new PayCounselVO();
            counsel.setOrderNo(orderm.getOrderNo());
            orderMapper.deletePayCounselByOrderNo(counsel);
            for(PayOrderStockVO stock :  stockUList){
                //if ( stock.getPreoutGb().equals("00") ) {//PreoutGb 미이관  전체데이터 00
                    executeCount = orderMapper.insertOrdStockDetail(stock);
                    if (1 > executeCount){
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        logger.error("{}", "ORD_ORD_STOCK_D Insert Error");
                        resultMap.put("code", "446");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "주문수량 저장 오류");
                        return resultMap;
                    }
            }
            logger.debug("{}", "======== ORD_ORD_STOCK_D INSERT END   ==========");

            //STEP 4-7 프로모션 정보 저장 (ORD_ORD_DSN_D)
            if (null != orderPromoList && 0 < orderPromoList.size()) {
                logger.debug("{}", "======== ORD_ORD_DSN_D INSERT START ==========");
                for (PayOrderPromoVO promo : orderPromoList) {
                    promo.setSeq(orderMapper.selectPayOrderPromoSeq());
                    promo.setInsertDate(orderDate);
                    promo.setInsertId(insertId);
                    
                    // ORD_ORD_DSN_D insert
                    executeCount = orderMapper.insertPayOrderPromo(promo);

                    if(1 > executeCount) {
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        logger.error("{}", "프로모션 저장 오류");
                        resultMap.put("code", "448");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "프로모션 정보 저장 오류");
                        return resultMap;
                    }

                    // 사은품/추가구성품 일경우 당사부담금/협력사부담금 업데이트
                    if ("10".equals(promo.getDoType()) || "90".equals(promo.getDoType())) {
                        orderPayMapper.updateDiscountGift(orderNo);
                    }
                }
                logger.debug("{}", "======== ORD_ORD_DSN_D INSERT END   ==========");
            }

            // 당사 부담 할인(2차 할인) 정보 저장
            if (null != burdenPromoList && 0 < burdenPromoList.size()) {
                logger.debug("{}", "======== ORD_ORD_DSN_D 2차할인 INSERT START ==========");
                for (PayOrderPromoVO promo : burdenPromoList) {
                    promo.setSeq(orderMapper.selectPayOrderPromoSeq());
                    promo.setInsertDate(orderDate);
                    promo.setInsertId(insertId);
                    
                    // ORD_ORD_DSN_D insert
                    executeCount = orderMapper.insertShopBrnPromo(promo);
                    
                    if(1 > executeCount) {
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        logger.error("{}", "당사 부담 2차 할인 프로모션 저장 오류");
                        resultMap.put("code", "448");
                        resultMap.put("result", "fail");
                        resultMap.put("message", "당사 부담 2차 할인 프로모션 정보 저장 오류");
                        return resultMap;
                    }
                }
                logger.debug("{}", "======== ORD_ORD_DSN_D 2차할인 INSERT END   ==========");
            }
            
            //STEP 4-8 배송비 저장 (ORD_ORD_DLVF_D)
            logger.debug("배송비 : {}", ConvertUtil.objectToJson(orderShipCostList));
            if (null != orderShipCostList && 0 < orderShipCostList.size()) {
                logger.debug("{}", "======== ORD_ORD_DLVF_D INSERT START ==========");
                for (PayOrderShipCostVO orderShipcost : orderShipCostList) {
                    orderShipcost.setSeq(orderMapper.selectPayOrderShipSeq(orderNo));
                    orderShipcost.setCustNo(custNo);
                    if(orderShipcost.getShpfeeCost() > 0) {//배송비 0인 데이터는 생성하면 안됨
                        executeCount = orderMapper.insertPayOrderShipCost(orderShipcost);
                        if(1 > executeCount) {
                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                            logger.error("{}", "배송비정보 저장 오류");
                            resultMap.put("code", "449");
                            resultMap.put("result", "fail");
                            resultMap.put("message", "배송비정보 저장 오류");
                            return resultMap;
                        }
                    }
                }
                logger.debug("{}", "======== ORD_ORD_DLVF_D INSERT END   ==========");
            }

        } catch(Exception up) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            resultMap.put("code", "999");
            resultMap.put("result", "fail");
            resultMap.put("message", "주문정보 저장 과정에서 오류가 발생되었습니다.");
            return resultMap;
        }
        
        return resultMap;
    }
    
    @Override
    public Map<String, Object> getCustNoForOrderNo(String orderNo) throws RestException {
        Map<String, Object> resultMap = new HashMap<String, Object>();
        String resultString = "";
        String result = "";
        
        if(null != orderNo && !"".equals(orderNo)) {
            
            try {
                resultString = orderMapper.getCustNoForOrderNo(orderNo);
            } catch(Exception e) {
                logger.error("Error getCustNoForOrderNo : " + e.toString());
                result = "fail";
                resultMap.put("code", "999");
                resultMap.put("result", result);
                resultMap.put("message", "주문번호에 해당하는 고객번호를 가져오는 과정에서 오류가 발생되었습니다." + e.toString());
                resultMap.put("custNo", "");
            }
            
            if(null != resultString && !"".equals(resultString)) {
                result = "success";
                resultMap.put("code", "200");
                resultMap.put("result", result);
                resultMap.put("message", "주문에 해당하는 고객번호가 확인되었습니다.");
                resultMap.put("custNo", resultString);
            } else {
                result = "fail";
                resultMap.put("code", "509");
                resultMap.put("result", result);
                resultMap.put("message", "주문번호에 해당하는 고객번호가 없습니다.");
                resultMap.put("custNo", "");
            }
        }
        
        return resultMap;
    }
    
    @Override
    public List<Map<String, Object>> getOrderGoodsName(String orderNo) throws RestException {
        List<Map<String, Object>> resultMap = new ArrayList<Map<String, Object>>();
        
        try {
            resultMap = orderMapper.getOrderGoodsName(orderNo);
        } catch(Exception e) {
            logger.error("Error getOrderGoodsName : " + e.toString());
        }
        
        return resultMap;
    }
    
    @Override
    public int getShipCnt(String orderNo) throws RestException{
        int shipCnt = 0;
        try {
            
            shipCnt = orderMapper.getShipCnt(orderNo);
            
        } catch(Exception e) {
            logger.error("Error : 배송정보 조회 과정에서 오류가 발생되었습니다.");
        }
        return shipCnt;
    }
    
    @Override
    public Map<String, Object> getReceiverSeqInfo(String custNo, String orderNo) throws RestException {
        Map<String, Object> resultMap = new HashMap<String, Object>();
        
        if(null != custNo && null != orderNo && !("").equals(custNo) && !("").equals(orderNo)) {
            try {
                resultMap = Optional.ofNullable(orderMapper.getReceiverSeqInfo(custNo, orderNo)).orElse(new HashMap<String, Object>());
                
                if(0 < resultMap.size()) {
                    resultMap.put("code",  "200");
                    resultMap.put("result", "success");
                    resultMap.put("message", "receiverSeq값을 가져오는데 성공하였습니다.");
                } else {
                    resultMap.put("code", "505");
                    resultMap.put("result", "fail");
                    resultMap.put("message", "receiverSeq값을 가져오는데 실패하였습니다.");
                    resultMap.put("custNo", "");
                }
            } catch(Exception e) {
                resultMap.put("code", "505");
                resultMap.put("result", "fail");
                resultMap.put("message", "receiverSeq값을 가져오는데 과정에서 오류가 발생되었습니다.");
                resultMap.put("custNo", "");
            }
        }
        
        return resultMap;
    }
    
    //예정배송일
    public String setStkoDlvArrDate(OrderProductSVO orderProductSVO, Boolean calcDlvDayYn) {
        String rtnDay = "";
        int term = calcDlvDayYn?2:1;
        Map<String, Object> paramMap = new HashMap<String, Object>();
        paramMap.put("UNT_PRD_ID", orderProductSVO.getUntPrdId());
        paramMap.put("ORD_QTY", orderProductSVO.getOrdQty());
        paramMap.put("DLV_YN", calcDlvDayYn?"Y":"N");
        
        stockMapper.selectSpFulOrdDlvArrDay(paramMap);
        
        rtnDay = com.kth.nkshop.emc.common.util.StringUtil.isNotEmpty(paramMap.get("RETURN_DTM"))?paramMap.get("RETURN_DTM").toString():DateUtil.getBetweenToday(term);
        
        return rtnDay;
    }
    
    public PayPromoVO getApplyPromotionList(PromotionRVO vo, BigDecimal PsalePrice, String goodsCode, String type, String BuyDivCode) {
        PayPromoVO payPromoVO = new PayPromoVO();
        payPromoVO.setPromoNo(vo.getIntgEventId());
        payPromoVO.setPromoName(vo.getIntgEventNm());
        payPromoVO.setPromoBdate(vo.getIntgEventBgnDtm().toString());
        payPromoVO.setPromoEdate(vo.getIntgEventClDtm().toString());
        payPromoVO.setMinMarginRate(vo.getStdMagnRt().doubleValue());
        payPromoVO.setMarginRateYn(vo.getStdMagnRt().doubleValue() > 0?"Y":"N");
        
        payPromoVO.setDoType(vo.getOfrClsClsfCd());
        payPromoVO.setEntpCode(vo.getDlrId());
        
        String feeRtAmntTpCd = vo.getFeeRtAmntTpCd();
        BigDecimal dsnPrc = BigDecimal.ZERO;//할인금액
        BigDecimal shopBrnAmt = BigDecimal.ZERO;//당사부담금
        BigDecimal dlrBrnAmt = BigDecimal.ZERO;//협력사부담금
        BigDecimal doAmt = vo.getOfrAmt();//프로모션 정율또는정액
        BigDecimal salePrice = new BigDecimal(PsalePrice.toString());//판매금액
        
        //FEE_RT_AMNT_TP_CD(1:정액,2:정율)
        //null 들어올시 방어코드 
        if(null == feeRtAmntTpCd || "".equals(feeRtAmntTpCd)) {
            feeRtAmntTpCd = orderMapper.selectFeeRtAmntTpCd(vo.getIntgEventId().toString(), goodsCode);
        }
        
        //할인금액
        if("1".equals(feeRtAmntTpCd)) {//정액
            dsnPrc = dsnPrc.add(doAmt);
        }else if("2".equals(feeRtAmntTpCd)) {//정율
            dsnPrc = dsnPrc.add(salePrice.multiply(doAmt).divide(new BigDecimal(100), -1, BigDecimal.ROUND_DOWN));
        }
        
        //계산된 할인금액이 최대할인금액보다 클경우 최대할인금액으로 변경(최대할인금액이 0이상일 경우)
        if(vo.getMaxDsnAmt().doubleValue() < dsnPrc.doubleValue() && vo.getMaxDsnAmt().doubleValue() > 0) {
            dsnPrc = new BigDecimal(vo.getMaxDsnAmt().doubleValue());
        }
        
        //당사부담,협력사부담
        if("1".equals(feeRtAmntTpCd)) {
            shopBrnAmt = new BigDecimal(vo.getShopBrnAmt().doubleValue());
            dlrBrnAmt = new BigDecimal(vo.getDlrBrnAmt().doubleValue());
        }else if("2".equals(feeRtAmntTpCd)) {
            shopBrnAmt = dsnPrc.multiply(vo.getShopBrnAmt()).divide(new BigDecimal(100), 0, BigDecimal.ROUND_HALF_UP);
            dlrBrnAmt = dsnPrc.multiply(vo.getDlrBrnAmt()).divide(new BigDecimal(100), 0, BigDecimal.ROUND_HALF_UP);
        }
        
        payPromoVO.setDoAmt(dsnPrc.doubleValue());
        
        if (StringUtils.isNotEmpty(BuyDivCode) && BuyDivCode.equals("00")) {
			// 직매입인경우 당사부당금 100%로 처리한다. 
			payPromoVO.setOwnProcCost((shopBrnAmt.add(dlrBrnAmt)).doubleValue());
			payPromoVO.setEntpProcCost(0);
		} else {
			payPromoVO.setOwnProcCost(shopBrnAmt.doubleValue());
			payPromoVO.setEntpProcCost(dlrBrnAmt.doubleValue());
		}
        
        logger.info("프로모션 타입 >>> {}",type);
        logger.info("프로모션 >>> {}",ConvertUtil.objectToJson(payPromoVO));

        if (null == feeRtAmntTpCd || "".equals(feeRtAmntTpCd) || payPromoVO.getDoAmt() == 0) {
            return null;
        }
        
        return payPromoVO;
    }

    protected boolean isExistsArsExceptProductHistory(String mediaCode, String productId) {
        return isExistsArsExceptProductHistory(mediaCode, productId, null);
    }

    protected boolean isExistsArsExceptProductHistory(String mediaCode, String productId, String allianceCd) {

    	if (!allianceCd.equals("NAVER_DIR")) {
    		
	        switch (mediaCode){
	            case CodeConstants.CODE_AUCTION_MEDIACODE :
	                allianceCd = "AUCTION2";
	                break;
	            case CodeConstants.CODE_GMARKET_MEDIACODE :
	                allianceCd = "GMARKET2";
	                break;
	            case CodeConstants.CODE_11ST_MEDIACODE :
	                allianceCd = "TMALL";
	                break;
	            case CodeConstants.CODE_COUPANG_MEDIACODE :
	                allianceCd = "COUPANG";
	                break;
	            case CodeConstants.CODE_WEMAKEPRICE_MEDIACODE :
	                allianceCd = "WMP";
	                break;
	            case CodeConstants.CODE_LOTTEON_MEDIACODE :
	                allianceCd = "LOTTEON";
	                break;
	            case CodeConstants.CODE_CAFE24_NAVER_MEDIACODE :
	                allianceCd = "CAFE24";
	                break;
	            case CodeConstants.CODE_CAFE24_CACAO_MEDIACODE :
	                allianceCd = "CAFE24";
	                break;
	            case CodeConstants.CODE_INTERPARK_MEDIACODE :
	                allianceCd = "INTERPARK";
	                break;
	            case CodeConstants.CODE_KDEAL_MEDIACODE :
	                allianceCd = "KDEAL";
	                break;
	            case CodeConstants.CODE_TMON_MEDIACODE :
	                allianceCd = "TMON";
	                break;
	            case CodeConstants.CODE_SSG_MEDIACODE :
	                allianceCd = "SSG";
	                break;
	            case CodeConstants.CODE_HALFCLUB_MEDIACODE :
	                allianceCd = "HALFCLUB";
	                break;
	            case CodeConstants.CODE_FSPLUS_MEDIACODE :
	                allianceCd = "FSPLUS";
	                break;
	            case CodeConstants.CODE_CAFE24_QUEENIT_MEDIACODE :
	                // 2023.05.16
	                // 퀸잇 직접연동 추가 CAFE24와 동일한 MEDIACODE 사용으로 인한 분기처리 추가
	                if(!StringUtil.isEmpty(allianceCd) && allianceCd.equals("QUEENIT_API")){
	                    allianceCd = "QUNIT_API";
	                } else {
	                    allianceCd = "CAFE24";
	                }
	                break;
                case CodeConstants.CODE_MADLAN_MEDIACODE :
                    allianceCd = "MADLAN";
                    break;
	            default :
	                break;
	        }
    	}

        if(allianceCd == null){
            return false;
        }

        if("HALFCLUB".equals(allianceCd) || "FSPLUS".equals(allianceCd) || "NAVER_DIR".equals(allianceCd)){
            return true;
        }

        return goodsDspDbMapper.isExistsArsExceptProductHistory(allianceCd, productId) > 0 ? true : false;
    }

}