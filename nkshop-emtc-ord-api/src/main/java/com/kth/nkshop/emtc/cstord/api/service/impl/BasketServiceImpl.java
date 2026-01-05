/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.BasketMapper;
import com.kth.nkshop.emtc.cstord.api.service.BasketService;
import com.kth.nkshop.emtc.cstord.api.service.StockService;
import com.kth.nkshop.emtc.cstord.api.service.TempOrderService;
import com.kth.nkshop.emtc.domain.ord.basket.*;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeProductSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderLimitProductRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderLimitProductSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockSVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018.12.10    yhmoon76        최초작성
 *      </pre>
 * @since 2018.12.10
 */
@Service
public class BasketServiceImpl implements BasketService {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(BasketServiceImpl.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.BasketServiceImpl");

    @Autowired
    private BasketMapper basketMapper;

    @Autowired
    private DeliveryFeeServiceImpl deliveryFeeService;

    @Autowired
    private StockService stockService;

    @Autowired
    private TempOrderService tempOrderService;

    @Override
    public List<TempOrderSVO> findBasketOrderList(BasketSVO basketSVO) {
        return basketMapper.selectBasketOrderList(basketSVO);
    }

    @Override
    public List<BasketRVO> findBasketInfo(BasketSVO basketSVO) {
        return basketMapper.selectBasketList(basketSVO);
    }

    @Override
    public BasketCountRVO findBasketCount(BasketCountSVO basketCountSVO) {
        return basketMapper.findBasketCount(basketCountSVO);
    }

    @Override
    public BasketConditionSetRVO findBasketList(BasketSVO basketSVO) {
        //orderLog.info("findBasketList basketSVO : {}",basketSVO.toString());
        BasketConditionSetRVO basketConditionSetRVO = new BasketConditionSetRVO();
        List<BasketRVO> basketRVOS = basketMapper.selectBasketList(basketSVO);
        //LOG.info("findBasketList result : {}", basketRVOS);
        List<BasketRVO> basketHierarchical = new ArrayList<>();//계층형 구조로 변경
        for (BasketRVO rvo : basketRVOS) {
            if ("0".equals(rvo.getUpperBaskSeq())) {//마스트 상품일 경우 returnRVO 에 넣는다.
                basketHierarchical.add(rvo);
            } else {// 마스터가 아닌경우 returnRVO 에서 부모 찾아 담는다.
                addBasketList(rvo, basketHierarchical);
            }
        }

        List<BasketRVO> selling = new ArrayList<>();//진행
        List<BasketRVO> stopSelling = new ArrayList<>();//판매중단
        List<BasketRVO> endOfSale = new ArrayList<>();//폐기/판매종료

        for (BasketRVO rvo : basketHierarchical) {
            switch (rvo.getSlStsCd()) {
                case CodeConstants.SL_STS_CD_00:
                	// 해당상품의 모든 재고가 소진되거나 해당 옵션의 재고가 있는지 
                    if(rvo.getStockQty() > 0 && (rvo.getStockQty() >= rvo.getBaskQty() || rvo.getPrdStockRtmQty() > 0)){
                   		selling.add(rvo);
                    }else{
                    	stopSelling.add(rvo);
                    }
                    break;
                case CodeConstants.SL_STS_CD_11:
                    stopSelling.add(rvo);
                    break;
                case CodeConstants.SL_STS_CD_19:
                    endOfSale.add(rvo);
                default:
            }
            
            // KSHOPSR-16484 APP인경우 제휴사코드 제외 처리 
            if (basketSVO.isAppYN() && StringUtil.isNotEmpty(rvo.getAllCoId())) {
            	rvo.setAllCoId(null);
            }
        }
        
        // 선택된 옵션 처리
        if (selling != null && selling.size() > 0) {
        	for (BasketRVO basket : selling) {
        		StringBuilder selectUntDtlNm = new StringBuilder();
           	 	if(StringUtils.isNotEmpty(basket.getUntDtl1Nm()) && !"단일상품".equals(basket.getUntDtl1Nm()) && !"없음".equals(basket.getUntDtl1Nm())) {
           	 		selectUntDtlNm.append(basket.getUntDtl1Nm()).append(",");
                }
           	 
           	 	if(StringUtils.isNotEmpty(basket.getUntDtl2Nm()) && !"단일상품".equals(basket.getUntDtl2Nm()) && !"없음".equals(basket.getUntDtl2Nm())) {
           	 		selectUntDtlNm.append(basket.getUntDtl2Nm()).append(",");
                }
           	 
           	 	if(StringUtils.isNotEmpty(basket.getUntDtl3Nm()) && !"단일상품".equals(basket.getUntDtl3Nm()) && !"없음".equals(basket.getUntDtl3Nm())) {
           	 		selectUntDtlNm.append(basket.getUntDtl3Nm()).append(",");
                }
           	 
           	 	if(StringUtils.isNotEmpty(basket.getUntDtl4Nm()) && !"단일상품".equals(basket.getUntDtl4Nm()) && !"없음".equals(basket.getUntDtl4Nm())) {
           	 		selectUntDtlNm.append(basket.getUntDtl4Nm()).append(",");
                }
           	 
           	 	if(StringUtils.isNotEmpty(basket.getEtcUntVal())) {
                    if(!StringUtils.removeEnd(selectUntDtlNm.toString(), "/").equals(basket.getEtcUntVal())) {
                    	selectUntDtlNm.append(basket.getEtcUntVal());
                    }
                }
           	 
           	 	if(!StringUtils.isEmpty(StringUtils.removeEnd(selectUntDtlNm.toString(), ","))) {
           	 		basket.setSelectUntDtlNm(StringUtils.removeEnd(selectUntDtlNm.toString(), ","));
           	 	}
        	}
        }
        
        basketConditionSetRVO.setSellingList(selling);
        basketConditionSetRVO.setStopSellingList(stopSelling);
        basketConditionSetRVO.setEndOfSaleList(endOfSale);


        return basketConditionSetRVO;
    }

    private void setDeliveryFeeProduct(List<DeliveryFeeProductSVO> deliveryFeeProductSVOS, BasketRVO basketRVO) {
        DeliveryFeeProductSVO deliveryFeeProductSVO;
        deliveryFeeProductSVO = new DeliveryFeeProductSVO();

        deliveryFeeProductSVO.setPrdId(basketRVO.getPrdId());
        deliveryFeeProductSVO.setUntSeq(basketRVO.getUntSeq());
        deliveryFeeProductSVO.setOrdQty(basketRVO.getBaskQty());
        deliveryFeeProductSVO.setOrdAmt(basketRVO.getSlPc().multiply(BigDecimal.valueOf(basketRVO.getBaskQty())));
        deliveryFeeProductSVO.setPkprdDtlId(StringUtils.defaultString(basketRVO.getPkprdDtlId()));
        deliveryFeeProductSVO.setOrdNum(DateUtil.format(basketRVO.getMdfDtm(), "yyyyMMddHHmmss"));

        deliveryFeeProductSVOS.add(deliveryFeeProductSVO);
    }
    
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean mergeBasket(BasketAddSVO[] basketAddSVOs) throws RestException {
    	return true;
    }
    

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean addBasket(BasketAddSVO[] basketAddSVOs) throws RestException {
        boolean state = false;
        // promotionService.getCheckGiftPromotion(obj1, tempOrderMastSVO, obj1.getSubList());  사은품 체크 할 것인지 확인
        //장바구니 담을수 있는지 체크
        for (BasketAddSVO basketAddSVO : basketAddSVOs) {
        	basketAddSVO.setPkprdId("");
            basketAddSVO.setPkprdYn("N");
            basketAddSVO.setPkprdClsfCd(""); // 사용안함

            List<BasketRVO> searchBasketRVOS = getBasketListByProductId(basketAddSVO);// 상품 아이디로 장바구니 등록된 상품 목록 가져오기

            //BasketRVO selectedRVO = null;
            if (searchBasketRVOS != null && searchBasketRVOS.size() == 0) {
            	basketAddSVO.setJobGb("I");
            	for (BasketAddSVO s : basketAddSVO.getSubBasketAddSVOList()) {
            		s.setJobGb("I");
            	}
            }
            else {
	            //장바구니에 같은 구성 상품이 존재 하는지 체크 한다.            	
	            for (BasketRVO rvo : searchBasketRVOS) {
	                if ((rvo.getSubBasketList() == null || rvo.getSubBasketList().size() == 0) && "N".equals(rvo.getPkprdYn())) {// 하위 사은품이 없을경우
	                	// 본품
	                    basketAddSVO.setBaskSeq(rvo.getBaskSeq());
	                    basketAddSVO.setUpperBaskSeq(rvo.getUpperBaskSeq());
	                    basketAddSVO.setBaskQty(rvo.getBaskQty()+ basketAddSVO.getBaskQty());
	                    basketAddSVO.setJobGb("U");
	                    break;
	                }
	                else {
	                	// 본품
	                	basketAddSVO.setBaskSeq(rvo.getBaskSeq());
	                    basketAddSVO.setUpperBaskSeq(rvo.getUpperBaskSeq());
	                    basketAddSVO.setBaskQty(rvo.getBaskQty()+ basketAddSVO.getBaskQty());
	                    basketAddSVO.setJobGb("U");
	                    
	                	// sublist 중 동일하면 수량 +, 없으면 add
	                	boolean equal = false;
	                    for (BasketAddSVO s : basketAddSVO.getSubBasketAddSVOList()) {
	                    	equal = false;
	                        for (BasketRVO r : rvo.getSubBasketList()) {
	                        	LOG.info("s.getPrdId() {} = r.getPrdId() {}, s.getUntSeq() {} = r.getUntSeq() {}, s.getUntPrdId() {} = r.getUntPrdId() {}, s.getPkprdId() {} = r.getPkprdId() {}", s.getPrdId(), r.getPrdId(), s.getUntSeq(), r.getUntSeq(), s.getUntPrdId(), r.getUntPrdId(), s.getPkprdId(), r.getPkprdId());
	                            if (StringUtils.defaultString(s.getPrdId()).equals(StringUtils.defaultString(r.getPrdId()))
	                                    && StringUtils.defaultString(s.getUntSeq()).equals(StringUtils.defaultString(r.getUntSeq()))
	                                    && StringUtils.defaultString(s.getUntPrdId()).equals(StringUtils.defaultString(r.getUntPrdId()))
	                                    && StringUtils.defaultString(s.getPkprdId()).equals(StringUtils.defaultString(r.getPkprdId()))
	                            ) {
	                            	equal = true;
	                            	s.setBaskSeq(r.getBaskSeq());
	                            	s.setUpperBaskSeq(r.getUpperBaskSeq());
	                            	s.setBaskQty(r.getBaskQty()+ s.getBaskQty());
	                            	s.setJobGb("U");
	                            	break;
	                            }
	                        }
	                        if (!equal) {
	                        	s.setJobGb("I");
	                        }
	                    }
	                }
	            }
            }
            
            LOG.info("basketAddSVO {}", basketAddSVO);
            checkProduct(basketAddSVO, new ArrayList<BasketAddSVO>(Arrays.asList(basketAddSVOs)));//상품 유효성 체크
            
            basketAddSVO.setPkprdId("");
            basketAddSVO.setPkprdYn("N");
            basketAddSVO.setPkprdClsfCd("");
            
            if ("U".equals(basketAddSVO.getJobGb())) {
            	for (BasketAddSVO prdSvo : basketAddSVO.getSubBasketAddSVOList()) {
	            	if (basketAddSVO.getSubBasketAddSVOList() != null) {
	            		if ("I".equals(prdSvo.getJobGb())) {
	            			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "사은품/추가구성품 옵션을 상이하게 추가 할 수 없습니다. 기존 상품을 장바구니에서 삭제 후 추가하세요.");
	            		}
	            	}
            	}
            }
            
            if ("U".equals(basketAddSVO.getJobGb())) {
            	state = basketMapper.updateBasketProductQty(basketAddSVO) > 0;            	       	
            }
            else if ("I".equals(basketAddSVO.getJobGb())) {
            	state =  basketMapper.insertBasketProduct(basketAddSVO) > 0;            	       	
            }
            if (!state) {
            	throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "상품 등록 오류");
            }
            
            if (basketAddSVO.getSubBasketAddSVOList() != null) {
                for (BasketAddSVO prdSvo : basketAddSVO.getSubBasketAddSVOList()) {
                	if ("U".equals(prdSvo.getJobGb())) {
                		state = basketMapper.updateBasketProductQty(prdSvo) > 0;
                	}
                	else if ("I".equals(prdSvo.getJobGb())) {
                		prdSvo.setUpperBaskSeq(basketAddSVO.getBaskSeq());
	                    prdSvo.setPkprdDtlId(basketAddSVO.getPkprdDtlId());
                		state = basketMapper.insertBasketProduct(prdSvo) > 0;                		
                	}
                	if (!state) {
                    	throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "상품 등록 오류");
                    }
                }
            }
        }

        return state;
    }

    /**
     * 상품 등록
     *
     * @param svo
     * @return
     * @throws RestException
     */
    private boolean insertBasketProduct(BasketAddSVO svo) throws RestException {
        boolean state = basketMapper.insertBasketProduct(svo) > 0;

        if (!state) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "상품 등록 오류");
        } else {
            if (svo.getSubBasketAddSVOList() != null) {
                for (BasketAddSVO prdSvo : svo.getSubBasketAddSVOList()) {
                    prdSvo.setUpperBaskSeq(svo.getBaskSeq());
                    prdSvo.setPkprdDtlId(svo.getPkprdDtlId());
                    this.insertBasketProduct(prdSvo);
                }
            }
        }

        return state;
    }

    /**
     * 상품 등록시 동일구성 상품일경우 갯수 수정
     *
     * @param svo
     * @return
     * @throws RestException
     */
    private boolean updateBasketProductQty(BasketAddSVO svo) throws RestException {
        boolean state = basketMapper.updateBasketProductQty(svo) > 0;

        if (!state) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "상품 등록 오류");
        } else {
            if (svo.getSubBasketAddSVOList() != null) {
                for (BasketAddSVO prdSvo : svo.getSubBasketAddSVOList()) {
                    this.updateBasketProductQty(prdSvo);
                }
            }
        }

        return state;
    }

    /**
     * 장바구니 등록시 상품 유효성 체크
     * @param svo
     * @throws RestException
     */
    private void checkProduct(BasketAddSVO svo, List<BasketAddSVO> basketAddSVOs) throws RestException {
        //주문 수량
        int ordBaskQty = 0;
        for(BasketAddSVO qtyVO : basketAddSVOs){
            if(svo.getPrdId().equals(qtyVO.getPrdId())){
                ordBaskQty += qtyVO.getBaskQty();
                LOG.info("상품단위 {} : 주문 수량 합 {}, 주문 수량 {}", qtyVO.getPrdId(), ordBaskQty, qtyVO.getBaskQty());
            }
        }

        if ("N".equals(svo.getPkprdYn()) || !svo.getPrdId().equals(svo.getPkprdId())) {//팩상품의 팩 마스터 상품 제외처리
            BasketPrdCheckRVO rvo = basketMapper.selectBasketProductInfo(svo);
            //상품 조회
            //판매 상태 체크 PRD_PRD_M.PRD_SL_STS_CD OR PRD_UNT_PRD_D.SL_STS_CD 값이 00 인 상품
            //판매 기간 체크 PRD_PRD_M.SL_BGN_DTM, PRD_PRD_M.SL_CL_DTM 기간 체크
            //방송중 판매 여부 PRD_PRD_M.ONAIR_SL_YN 의 값이 Y 인경우 장바구니에 담기지 않고 바로구매만 가능하다.
            //상품 형태 구분코드 체크 PRD_PRD_M.PRD_SP_TP_CD 값이 00 이면서 PRD_PRD_M.ECPN_PRD_YN (E쿠폰상품여부) 가 N 인 값
            //전체판매매체여부 PRD_PRD_M.WHL_SL_MDA_YN 값이 Y 이거나 (SELECT 1 FROM PRD_PRD_CTL_CD_D WHERE CTL_TP_CD = '2' AND PRD_ID = BASK.PRD_ID AND DTL_CLSF_CD_VAL = '61') 데이타가 존재 하는지 체크 한다.
            //단독 주문 상품 제외

            if (rvo != null) {
                if (CodeConstants.YN_N.equals(rvo.getSlStsYn())) {
                    throw new RestException(HttpStatus.BAD_REQUEST, "판매 중인 상품이 존재 하지 않습니다.");
                }
                if(CodeConstants.YN_N.equals(rvo.getSlDtmYn())){
                    LOG.info("{} : 판매 기간이 아닙니다.", rvo.getPrdId());
                    throw new RestException(HttpStatus.BAD_REQUEST, "판매 기간이 아닙니다.");
                }
                if(CodeConstants.YN_N.equals(rvo.getDlvfYn())){
                    LOG.info("{} : 배송비 정책이 존재 하지 않습니다.", rvo.getPrdId());
                    throw new RestException(HttpStatus.BAD_REQUEST, "배송비 정책이 존재 하지 않습니다.");
                }
                if(StringUtils.isEmpty(rvo.getSlPc())){
                    LOG.info("{} :  상품 가격이 존재 하지 않습니다.", rvo.getPrdId());
                    throw new RestException(HttpStatus.BAD_REQUEST, "상품 가격이 존재 하지 않습니다.");
                }
                if (CodeConstants.YN_Y.equals(rvo.getOnairSlYn()) && CodeConstants.PRD_CLSF_CD_00.equals(rvo.getPrdClsfCd())) {
                    LOG.info("{} : 방송중 판매 상품은 장바구니에 담을수 없습니다.", rvo.getPrdId());
                    throw new RestException(HttpStatus.BAD_REQUEST, "바로구매만 가능한 상품입니다.");
                }
                if (CodeConstants.YN_Y.equals(rvo.getEcpnPrdYn())) {
                    LOG.info("{} : E쿠폰 상품은 장바구니에 담을수 없습니다.", rvo.getPrdId());
                    throw new RestException(HttpStatus.BAD_REQUEST, "E쿠폰 상품은 장바구니에 담을수 없습니다.");
                }

                if (rvo.getMinOrdQty() > ordBaskQty) {
                    LOG.info("주문 구매 수량 {}, 최소 주문 수량 {}", ordBaskQty, rvo.getMinOrdQty());
                    throw new RestException(HttpStatus.BAD_REQUEST, "최소  " + rvo.getMinOrdQty() + "개부터 구매 가능한 상품입니다.");
                }

                if (ordBaskQty > rvo.getMaxOrdQty() && rvo.getMaxOrdQty() != 0) {
                    LOG.info("{} : 주문 구매 수량 {}, 최대 주문 수량 {}", rvo.getPrdId(), ordBaskQty, rvo.getMaxOrdQty());
                    throw new RestException(HttpStatus.BAD_REQUEST, "최대 " + rvo.getMaxOrdQty() + "개까지 구매 가능한 상품입니다.");
                }

                if (CodeConstants.YN_Y.equals(rvo.getSngOrdYn())) {
                    LOG.info("{} : 단독 주문 상품입니다. 장바구니에 담을수 없습니다.", rvo.getPrdId());
                    throw new RestException(HttpStatus.BAD_REQUEST, "단독 주문 상품입니다. 장바구니에 담을수 없습니다.");
                }

                //주문 가능 수량 체크
                if(CodeConstants.YN_Y.equals(rvo.getOrdLmtPrdyn())){
                    if(StringUtils.isEmpty(svo.getCstId())){
                        throw new RestException(HttpStatus.BAD_REQUEST, "비회원이 구매불가한 상품 합니다.");
                    }

                    OrderLimitProductSVO orderLimitProductSVO = new OrderLimitProductSVO();
                    orderLimitProductSVO.setCstId(svo.getCstId());
                    orderLimitProductSVO.setPrdId(rvo.getDpPrdId());

                    OrderLimitProductRVO orderLimitProductRVO = tempOrderService.getOrderLimitProduct(orderLimitProductSVO);
                    if(orderLimitProductRVO.getTotalOrdQty() + ordBaskQty > orderLimitProductRVO.getOrdLmtQty()){
                    	String error = String.format("일정 기간 내 %s개까지 구매 가능한 상품입니다.", orderLimitProductRVO.getOrdLmtQty());
                        throw new RestException(HttpStatus.BAD_REQUEST, error);
                    }
                }
                
                // KSHOPSR-9558 임직원 리셀링 방지를 위한 주문제한수량 체크 (임직원 주문 제한 상품인경우)
                if (CodeConstants.YN_Y.equals(rvo.getExempOrdLmtPrdYn()) && CodeConstants.YN_Y.equals(svo.getEmYn())) {
    				OrderLimitProductSVO exempLimitSVO = new OrderLimitProductSVO();
    	        	exempLimitSVO.setCstId(svo.getCstId());
    	        	exempLimitSVO.setPrdId(rvo.getDpPrdId());
    	        	
    	            OrderLimitProductRVO exempLimitRVO = tempOrderService.getExempOrderLimitProduct(exempLimitSVO);
                	if(exempLimitRVO.getTotalOrdQty() + ordBaskQty > exempLimitRVO.getExempOrdLmtQty()){
                		String error = String.format("일정 기간 내 %s개까지 구매 가능한 상품입니다.", exempLimitRVO.getExempOrdLmtQty());
                		throw new RestException(HttpStatus.BAD_REQUEST, error);
                    }
                }

                if(CodeConstants.YN_Y.equals(rvo.getOrdLmtPrdyn()) && StringUtils.isEmpty(svo.getCstId())){
                    throw new RestException(HttpStatus.BAD_REQUEST, "비회원이 구매불가한 상품 합니다.");
                }

                if(CodeConstants.YN_Y.equals(rvo.getExempPrdYn()) && CodeConstants.YN_N.equals(svo.getEmYn())){
                    throw new RestException(HttpStatus.BAD_REQUEST, "임직원 상품입니다.");
                }

                //재고 체크
                StockSVO stockSVO = new StockSVO();
                stockSVO.setDpPrdId(rvo.getPrdId());
                stockSVO.setUntSeq(rvo.getUntSeq());

                List<StockRVO> stockList = stockService.getProductOrdPssQty(stockSVO);
                int maxOrdPssQty = 0;
                for (StockRVO stockRVO : stockList){
                    maxOrdPssQty += stockRVO.getMaxOrdPssQty();
                }

                if(maxOrdPssQty < svo.getBaskQty()){
                    LOG.info("{} : 주문가능 재고 수량이 없습니다.", rvo.getPrdId());
                    throw new RestException(HttpStatus.BAD_REQUEST, String.format("장바구니에 담겨있는 수량을 포함한 본 상품의 최대 구매수량은 %s개입니다.",maxOrdPssQty));
                }
            } else {
                throw new RestException(HttpStatus.BAD_REQUEST, "판매 중인 상품이 존재 하지 않습니다.");
            }
        }

        if (svo.getSubBasketAddSVOList() != null && svo.getSubBasketAddSVOList().size() > 0) {

            for (BasketAddSVO subSvo : svo.getSubBasketAddSVOList()) {
                checkProduct(subSvo, svo.getSubBasketAddSVOList());
            }
        }
    }

    /**
     * 동일 구성 상품인지 체크
     *
     * @param svo
     * @param rvo
     * @param pkBaskQty
     * @return
     */
    private boolean checkSameConfigurationProduct(BasketAddSVO svo, BasketRVO rvo) {
        boolean state = false;
        for (BasketAddSVO s : svo.getSubBasketAddSVOList()) {
        	state = false;
            for (BasketRVO r : rvo.getSubBasketList()) {
                if (StringUtils.defaultString(s.getPrdId()).equals(StringUtils.defaultString(r.getPrdId()))
                        && StringUtils.defaultString(s.getUntSeq()).equals(StringUtils.defaultString(r.getUntSeq()))
                        && StringUtils.defaultString(s.getUntPrdId()).equals(StringUtils.defaultString(r.getUntPrdId()))
                        && StringUtils.defaultString(s.getPkprdId()).equals(StringUtils.defaultString(r.getPkprdId()))
                ) {
                	
                    if (s.getSubBasketAddSVOList() != null && r.getSubBasketList() != null) {// 하위 리스트가 존재하면 재귀 호출 한다.
                        s.setBaskSeq(r.getBaskSeq());
                        s.setUpperBaskSeq(r.getUpperBaskSeq());
                        state = checkSameConfigurationProduct(s, r);
                    } else if (s.getSubBasketAddSVOList() == null && r.getSubBasketList() == null) {// 하위 리스트가 존재 하지 않으면 성공으로 리턴 한다.
                        s.setBaskSeq(r.getBaskSeq());
                        s.setUpperBaskSeq(r.getUpperBaskSeq());
                        state = true;
                    } else {// 둘중에 하나만 있을경우 실패 처리 한다.
                        state = false;
                    }
                }
            }
            if (!state) {// 동일 구성이 없을경우 실패 처리로 리턴 한다.
                return state;
            }
        }
        return state;
    }

    /**
     * <pre>
     *     상품 계층형 model 만들기
     * </pre>
     *
     * @param basketAddSVO
     * @return
     */
    private List<BasketRVO> getBasketListByProductId(BasketAddSVO basketAddSVO) {
        List<BasketRVO> prdChkList = basketMapper.selectBasketprdList(basketAddSVO);

        List<BasketRVO> returnRVO = new ArrayList<>();

        for (BasketRVO rvo : prdChkList) {
            if ("0".equals(rvo.getUpperBaskSeq())) {//마스트 상품일 경우 returnRVO 에 넣는다.
                returnRVO.add(rvo);
            } else {// 마스터가 아닌경우 returnRVO 에서 부모 찾아 담는다.
                addBasketList(rvo, returnRVO);
            }
        }

        return returnRVO;
    }

    /**
     * <pre>
     *     상품 계층형 model 만들기 (상품 level)
     *     부모 객체 찾아 하위에 담기
     * </pre>
     *
     * @param rvo
     * @param list
     */
    private void addBasketList(BasketRVO rvo, List<BasketRVO> list) {
        for (BasketRVO o : list) {
            if (o.getBaskSeq().equals(rvo.getUpperBaskSeq())) {
                if (o.getSubBasketList() == null) {
                    o.setSubBasketList(new ArrayList<>());
                }
                o.getSubBasketList().add(rvo);
            } else {
                if (o.getSubBasketList() != null) {
                    addBasketList(rvo, o.getSubBasketList());
                }
            }
        }
    }

    @Override
    public boolean modifyBasketQuantity(BasketQuantityModifySVO basketQuantityModifySVO) throws RestException {
    	List<BasketPrdCheckRVO> rvo = basketMapper.selectOrdCheckQty(basketQuantityModifySVO);
        
        for (BasketPrdCheckRVO prdRvo : rvo) {
            if(basketQuantityModifySVO.getBaskQty() > prdRvo.getStockQty()){
                LOG.info("modifyBasketQuantity 주문 구매 수량 {}, 남은 재고 수량 {}", basketQuantityModifySVO.getBaskQty(), prdRvo.getStockQty());
                throw new RestException(HttpStatus.BAD_REQUEST, String.format("%s의 선택하신 주문수량이 부족합니다.",prdRvo.getPrdNm()));
            }
            
        	if (prdRvo.getMinOrdQty() > basketQuantityModifySVO.getBaskQty()) {
                LOG.info("modifyBasketQuantity 주문 구매 수량 {}, 최소 주문 수량 {}", basketQuantityModifySVO.getBaskQty(), prdRvo.getMinOrdQty());
                throw new RestException(HttpStatus.BAD_REQUEST, "최소 " + prdRvo.getMinOrdQty() + "개부터 구매 가능한 상품입니다.");
            }

        	// KSHOPSR-16707 상품별 최대주문수량 미설정시 99개까지 변경 적용
        	if (0 >= prdRvo.getMaxOrdQty()) {
        		prdRvo.setMaxOrdQty(99);
        	}
            if (basketQuantityModifySVO.getBaskQty() > prdRvo.getMaxOrdQty() && prdRvo.getMaxOrdQty() != 0) {
                LOG.info("modifyBasketQuantity 주문 구매 수량 {}, 최대 주문 수량 {}", basketQuantityModifySVO.getBaskQty(), prdRvo.getMaxOrdQty());
                throw new RestException(HttpStatus.BAD_REQUEST, "최대 " + prdRvo.getMaxOrdQty() + "개까지 구매 가능한 상품입니다.");
            }
            
            if (prdRvo.getStockQty() <= 0) {
            	LOG.info("modifyBasket 주문 구매 수량 {}, 남은 재고 수량 {}", basketQuantityModifySVO.getBaskQty(), prdRvo.getStockQty());
                throw new RestException(HttpStatus.BAD_REQUEST, "해당 상품은 품절되었습니다. 최대한 빠른 시일 내에 찾아 뵙겠습니다.");
            }
        }

        if(CodeConstants.YN_Y.equals(basketQuantityModifySVO.getOrdLmtPrdYn())) {
	        OrderLimitProductSVO orderLimitProductSVO = new OrderLimitProductSVO();
	        orderLimitProductSVO.setCstId(basketQuantityModifySVO.getCstId());
	        orderLimitProductSVO.setPrdId(basketQuantityModifySVO.getPrdId());
	
	        OrderLimitProductRVO orderLimitProductRVO = tempOrderService.getOrderLimitProduct(orderLimitProductSVO);
	        if(basketQuantityModifySVO.getBaskQty() > orderLimitProductRVO.getOrdLmtQty()){
	        	String error = String.format("일정 기간 내 %s개까지 구매 가능한 상품입니다.", orderLimitProductRVO.getOrdLmtQty());
				throw new RestException(HttpStatus.BAD_REQUEST, error);
	        }
        }
        
        // KSHOPSR-9558 임직원 리셀링 방지를 위한 주문제한수량 체크 (임직원 주문 제한 상품인경우)
		if(CodeConstants.YN_Y.equals(basketQuantityModifySVO.getExempOrdLmtPrdYn()) && CodeConstants.YN_Y.equals(basketQuantityModifySVO.getEmYn())){
			OrderLimitProductSVO exempLimitSVO = new OrderLimitProductSVO();
        	exempLimitSVO.setCstId(basketQuantityModifySVO.getCstId());
        	exempLimitSVO.setPrdId(basketQuantityModifySVO.getDpPrdId());
        	
            OrderLimitProductRVO exempLimitRVO = tempOrderService.getExempOrderLimitProduct(exempLimitSVO);
         	if(exempLimitRVO.getTotalOrdQty() + basketQuantityModifySVO.getBaskQty() > exempLimitRVO.getExempOrdLmtQty()){
         		String error = String.format("일정 기간 내 %s개까지 구매 가능한 상품입니다.", exempLimitRVO.getExempOrdLmtQty());
         		orderLog.error("getOrderData prdId : {}, message : {}", exempLimitSVO.getPrdId(), error);
                 throw new RestException(HttpStatus.BAD_REQUEST, error);
             }
         }

        return basketMapper.updateBasketQuantity(basketQuantityModifySVO) > 0;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean modifyBasket(List<BasketModifySVO> basketModifySVOList) throws RestException {
        int resultCnt = 0;
        try {
            if (basketModifySVOList != null && basketModifySVOList.size() > 0) {

                for (BasketModifySVO basketModifySVO : basketModifySVOList) {

                    BasketQuantityModifySVO basketQuantityModifySVO = new BasketQuantityModifySVO();
                    basketQuantityModifySVO.setBaskSeq(basketModifySVO.getBaskSeq());
                    basketQuantityModifySVO.setUntPrdId(basketModifySVO.getUntPrdId());

                    List<BasketPrdCheckRVO> rvo = basketMapper.selectPrdOrdCheckQty(basketQuantityModifySVO);
                   
                    if(rvo != null){
                    	for (BasketPrdCheckRVO prdRvo : rvo) {
                    		if (prdRvo.getMinOrdQty() > basketModifySVO.getBaskQty()) {
                    			LOG.info("modifyBasket 주문 구매 수량 {}, 최소 주문 수량 {}", basketModifySVO.getBaskQty(), prdRvo.getMinOrdQty());
                                throw new RestException(HttpStatus.BAD_REQUEST, "최소 " + prdRvo.getMinOrdQty() + "개부터 구매 가능한 상품입니다.");
                            }

                            if (basketModifySVO.getBaskQty() > prdRvo.getMaxOrdQty() && prdRvo.getMaxOrdQty() != 0) {
                                LOG.info("modifyBasket 주문 구매 수량 {}, 최대 주문 수량 {}", basketModifySVO.getBaskQty(), prdRvo.getMaxOrdQty());
                                throw new RestException(HttpStatus.BAD_REQUEST, "최대 " + prdRvo.getMaxOrdQty() + "개까지 구매 가능한 상품입니다.");
                            }
                            
                            if (prdRvo.getStockQty() <= 0) {
                            	LOG.info("modifyBasket 주문 구매 수량 {}, 남은 재고 수량 {}", basketQuantityModifySVO.getBaskQty(), prdRvo.getStockQty());
                                throw new RestException(HttpStatus.BAD_REQUEST, "해당 상품은 품절되었습니다. 최대한 빠른 시일 내에 찾아 뵙겠습니다.");
                            }

                            if(basketQuantityModifySVO.getBaskQty() > prdRvo.getStockQty()){
                                LOG.info("modifyBasket 주문 구매 수량 {}, 남은 재고 수량 {}", basketQuantityModifySVO.getBaskQty(), prdRvo.getStockQty());
                                throw new RestException(HttpStatus.BAD_REQUEST, String.format("해당 상품 재고가 부족하여 최대 %s개 까지 구매 가능합니다.",prdRvo.getStockQty()));
                            }
                         }
                    }

                    if (basketModifySVO.getBaskQty() > 0) {
                        resultCnt += basketMapper.updateBasketPrdDetail(basketModifySVO);
                    } else {
                        resultCnt += basketMapper.deleteBasketPrdDetail(basketModifySVO);
                    }
                }
            }

            if (basketModifySVOList != null && basketModifySVOList.size() != resultCnt) {
                StringBuilder errMessage = new StringBuilder();
                errMessage.append("장바구니 수정처리시 오류, 수정 대상 : ").append(basketModifySVOList.size())
                        .append(" 수정 처리 : ").append(resultCnt);
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), errMessage.toString());
            }
        } catch (RestException e) {
            throw e;
        } catch (Exception e) {
            LOG.info("장바구니 수정 에러 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "장바구니 수정 에러 : " + e.getMessage());
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean removeBasket(BasketRemoveSVO basketRemoveSVO) {
        return basketMapper.deleteBasketPrd(basketRemoveSVO) > 0;
    }

    @Override
    public boolean modifyBasketKeepStore(BasketKeepStoreSVO basketKeepStoreSVO) {
        return basketMapper.updateBasketKeepStore(basketKeepStoreSVO) > 0;
    }

    @Override
    public boolean modifySwitchMembers(BasketSVO svo) {

        BasketSVO temp = new BasketSVO();
        temp.setCstIfyVal(svo.getCstIfyVal());

        List<BasketRVO> tempBasketRVOS = basketMapper.selectBasketList(temp);

        List<BasketRVO> basketHierarchical = new ArrayList<>();//계층형 구조로 변경
        for (BasketRVO rvo : tempBasketRVOS) {
            if ("0".equals(rvo.getUpperBaskSeq())) {//마스트 상품일 경우 returnRVO 에 넣는다.
                basketHierarchical.add(rvo);
            } else {// 마스터가 아닌경우 returnRVO 에서 부모 찾아 담는다.
                addBasketList(rvo, basketHierarchical);
            }
        }


        BasketAddSVO loginBasket = null;
        BasketModifySVO basketModifySVO = null;
        int isBasketCnt = 0;
        for (BasketRVO basketRVO : basketHierarchical){
            loginBasket = new BasketAddSVO();
            loginBasket.setCstId(svo.getCstId());
            loginBasket.setCstIfyVal(svo.getCstIfyVal());
            loginBasket.setPrdId(basketRVO.getPrdId());
            loginBasket.setUntSeq(basketRVO.getUntSeq());

            isBasketCnt = basketMapper.selectMemberIsBasket(loginBasket);

            if(isBasketCnt > 0){
                //cstId update
                basketModifySVO = new BasketModifySVO();
                basketModifySVO.setCstId(svo.getCstId());
                basketModifySVO.setCstIfyVal(svo.getCstIfyVal());
                basketModifySVO.setPrdId(basketRVO.getPrdId());
                basketModifySVO.setUntSeq(basketRVO.getUntSeq());
                basketMapper.updateBasketCstId(basketModifySVO);
                if(basketRVO != null && basketRVO.getSubBasketList() != null) {
                    for (BasketRVO subBasketRVO : basketRVO.getSubBasketList()) {
                        basketModifySVO = new BasketModifySVO();
                        basketModifySVO.setCstId(svo.getCstId());
                        basketModifySVO.setCstIfyVal(svo.getCstIfyVal());
                        basketModifySVO.setPrdId(subBasketRVO.getPrdId());
                        basketModifySVO.setUntSeq(subBasketRVO.getUntSeq());
                        basketMapper.updateBasketCstId(basketModifySVO);
                    }
                }
            }else{
                //baskCnt update
                //CstIfyValdelete
                basketRVO.setCstId(svo.getCstId());
                basketMapper.updateBasketQty(basketRVO);
                if(basketRVO != null && basketRVO.getSubBasketList() != null) {
                    for (BasketRVO subBasketRVO : basketRVO.getSubBasketList()) {
                        subBasketRVO.setCstId(svo.getCstId());
                        basketMapper.updateBasketQty(subBasketRVO);
                    }
                }
                basketModifySVO = new BasketModifySVO();
                basketModifySVO.setCstIfyVal(svo.getCstIfyVal());
                basketModifySVO.setBaskSeq(basketRVO.getBaskSeq());
                basketMapper.deleteHierarchicalBasketPrdDetail(basketModifySVO);
            }
        }
        return true;
    }
}
