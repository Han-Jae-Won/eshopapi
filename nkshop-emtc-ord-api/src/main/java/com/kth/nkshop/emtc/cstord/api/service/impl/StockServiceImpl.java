/**
 * [KShopping] version [1.0.0]
 *
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 * This is a proprietary software of kth corp, and you may not use this file except in compliance
 * with license agreement with kth corp. Any redistribution or use of this software, with or without
 * modification shall be strictly prohibited without prior written approval of kth corp, and the
 * copyright notice above does not evidence any actual or intended publication of such software.
 *
 */

package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.StockMapper;
import com.kth.nkshop.emtc.cstord.api.service.StockService;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderStockSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockSVO;

/**
 * 재고처리 service 구현
 *
 * @author Dorothy
 * @since 2019.02.15
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 21.    Dorothy        최초작성
 *      </pre>
 */
@Service
public class StockServiceImpl implements StockService {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(StockServiceImpl.class);
	private static final Logger orderLog = LoggerFactory.getLogger("order.StockServiceImpl");

	@Autowired
	private StockMapper stockMapper;


	/**
	 * 전시상품 옵션 주문가능 재고 조회 : 상품별
	 *
	 * @param StockRVO
	 *           dpPrdId :전시상품ID
	 *           untSeq : 속성일련번호(OPTION)
	 *           pkprdYn : 팩상품 여부
	 *           pkprdId : 팩상품ID(팩상품여부 'Y' 일때)
	 *
	 * @return
	 * @throws RestException
	 */
	@Override
	public List<StockRVO> getProductOrdPssQty(StockSVO svo) throws RestException {
		List<StockRVO> prdStockList  = new ArrayList<>();
		StockRVO stockPrdInfo = null;

		if( StringUtils.isEmpty(svo.getDpPrdId()) ) {
			throw new RestException("400", "dpPrdId: 필수값입니다.");
		}
		//주문수량구분코드
		//1:실재고수량 2:공급계획수량 3:주문가능수량 TODO
		//String ordQtyTpCd = "";

		//상품 정보
        orderLog.info("==========dpPrdId : {}, untSeq:{}", svo.getDpPrdId(), svo.getUntSeq());

        try {
        	stockPrdInfo = Optional.ofNullable(stockMapper.getStockPrdInfo(svo.getDpPrdId())).orElse(new StockRVO());    // 전시상품아이디(DP_PRD_ID)로 상품정보 조회
        } catch(Exception e) {
            e.toString();
            orderLog.error("error : " + e.toString());
        }
        
        // KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리
		//svo.setSplyPlanId(StringUtil.defaultString(stockPrdInfo.getSplyPlanId(),""));
        
		orderLog.debug("StockServiceImpl svo : {} stockPrdInfo : {}", svo.toString(), stockPrdInfo.toString());
		//직매입/위탁입고(특약/위수탁)
        // 하위상품을 가지고 있는 통합전시상품이라면 재고 조회 시 직매입과 위수탁 모두 확인하여 리스트 생성 필요 2021-10-22 by Andrew Kim
        if("Y".equals(stockPrdInfo.getDpPrdCompYn())) {
        	// KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리 
            // 우선 직매입 재고 조회
            /*if (CodeConstants.PRS_WAY_TP_CD_11.equals(stockPrdInfo.getPrsWayTpCd()) || CodeConstants.PRS_WAY_TP_CD_13.equals(stockPrdInfo.getPrsWayTpCd()) || CodeConstants.PRS_WAY_TP_CD_21.equals(stockPrdInfo.getPrsWayTpCd())) {
                ordQtyTpCd = CodeConstants.ORD_QTY_TP_CD_1;
            } else if(CodeConstants.PRS_WAY_TP_CD_22.equals(stockPrdInfo.getPrsWayTpCd())) {
                if (!StringUtils.isEmpty(stockPrdInfo.getBrdSchdId())) {
                    ordQtyTpCd = CodeConstants.ORD_QTY_TP_CD_2;
                } else {
                    ordQtyTpCd = CodeConstants.ORD_QTY_TP_CD_3;
                }
            }*/
            
            svo.setPrsWayTpCd(stockPrdInfo.getPrsWayTpCd());

            List<StockRVO> directPrdStockList  = new ArrayList<>();
            directPrdStockList = stockMapper.getDirectPrdOrdPssQty(svo);
            
        	// KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리
            // 재고 조회 시 직매입인 경우라도 공급계획 아이디가 있을 경우에는 재고 유형을 공급수량(2)로 입력
            /*for(int i=0; i < directPrdStockList.size(); i++) {
            	if(null != directPrdStockList.get(i).getSplyPlanId() && !"".equals(directPrdStockList.get(i).getSplyPlanId())) {
            		directPrdStockList.get(i).setOrdQtyTpCd("2");
            	} else {
            		directPrdStockList.get(i).setOrdQtyTpCd("1");
            	}
            }*/

            if(null != directPrdStockList && 0 < directPrdStockList.size()) {
                for(int i=0; i < directPrdStockList.size(); i++) {
                    prdStockList.add(directPrdStockList.get(i));
                }
            }

            // 위수탁 중 방송 중 판매 재고 조회
            // 통합전시상품이라도 방송중인지 아닌지에 따라 재고 조회 구분 2021-10-25 by Andrew Kim
            // 방송중인 상품
            if (!StringUtils.isEmpty(stockPrdInfo.getBrdSchdId())) {
            	// KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리
            	//ordQtyTpCd = CodeConstants.ORD_QTY_TP_CD_2;
                //svo.setOrdQtyTpCd(ordQtyTpCd);

                List<StockRVO> broadcastPrdStockList = new ArrayList<>();
                broadcastPrdStockList = stockMapper.getConsignmentPrdOrdPssQty(svo);

                if (null != broadcastPrdStockList && 0 < broadcastPrdStockList.size()) {
                    for (int j = 0; j < broadcastPrdStockList.size(); j++) {
                        prdStockList.add(broadcastPrdStockList.get(j));
                    }
                }
            } else {
            	// KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리
                /*
            	// 방송중이 아닌 상품 재고 조회
                ordQtyTpCd = CodeConstants.ORD_QTY_TP_CD_3;
                svo.setOrdQtyTpCd(ordQtyTpCd);
				*/
            	
                List<StockRVO> noBroadcastPrdStockList = new ArrayList<>();
                noBroadcastPrdStockList = stockMapper.getNormalPrdOrdPssQty(svo);

                if (null != noBroadcastPrdStockList && 0 < noBroadcastPrdStockList.size()) {
                    for (int k = 0; k < noBroadcastPrdStockList.size(); k++) {
                        prdStockList.add(noBroadcastPrdStockList.get(k));
                    }
                }
            }

            if(null != prdStockList && 0 < prdStockList.size()) {
                // 상품코드 역순으로 정렬 2021-10-22 by Andrew Kim
                Comparator<StockRVO> comparator = new Comparator<StockRVO>() {
                    @Override
                    public int compare(StockRVO o1, StockRVO o2) {
                        int prdId1 = Integer.parseInt(o1.getPrdId().toString());
                        int prdId2 = Integer.parseInt(o2.getPrdId().toString());

                        if(prdId1 > prdId2) {
                            return -1;
                        } else if(prdId1 < prdId2) {
                            return 1;
                        } else {
                            return 0;
                        }
                    }
                };

                Collections.sort(prdStockList, comparator);    // 1. 상품코드가 큰 순서로 정렬 (판매 우선순위가 동일한 경우에는 상품코드가 큰 상품부터 재고 소진하므로) 2021-10-22 by Andrew Kim

                // 판매 우선순위로 정렬 2021-10-22 by Andrew Kim
                Comparator<StockRVO> comparator2 = new Comparator<StockRVO>() {
                    @Override
                    public int compare(StockRVO o1, StockRVO o2) {
                        int slPrfrRn1 = Integer.parseInt(o1.getSlPrfrRn().toString());
                        int slPrfrRn2 = Integer.parseInt(o2.getSlPrfrRn().toString());

                        if(slPrfrRn1 > slPrfrRn2) {
                            return 1;
                        } else if(slPrfrRn1 < slPrfrRn2) {
                            return -1;
                        } else {
                            return 0;
                        }
                    }
                };

                Collections.sort(prdStockList, comparator2);    // 2. 상품판매순위로 정렬 (판매 우선순위가 다른 경우에는 우선순위가 높은 상품부터 소진하므로) 2021-10-22 by Andrew Kim
            }

        } else {
            // 통합전시상품이 아닌 경우에는 기존 방식으로 재고 조회 2021-10-22 by Andrew Kim
            if (CodeConstants.PRS_WAY_TP_CD_11.equals(stockPrdInfo.getPrsWayTpCd()) || CodeConstants.PRS_WAY_TP_CD_13.equals(stockPrdInfo.getPrsWayTpCd()) || CodeConstants.PRS_WAY_TP_CD_21.equals(stockPrdInfo.getPrsWayTpCd())) {
            	
            	// KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리
                //ordQtyTpCd = CodeConstants.ORD_QTY_TP_CD_1;
                //svo.setOrdQtyTpCd(ordQtyTpCd);
                svo.setPrsWayTpCd(stockPrdInfo.getPrsWayTpCd());
                prdStockList = stockMapper.getDirectPrdOrdPssQty(svo);

                orderLog.info("StockServiceImpl 직매입/위탁입고 prdId : {}, stockPrdInfo : {}, prdStockList.size : {},  svo : {}, stockPrdInfo : {}, prdStockList : {}", stockPrdInfo.getPrdId(), stockPrdInfo.toString(), prdStockList.size(), svo.toString(), stockPrdInfo.toString(), prdStockList.toString());
		    
/*		}else if(CodeConstants.PRS_WAY_TP_CD_13.equals(stockPrdInfo.getPrsWayTpCd()) || CodeConstants.PRS_WAY_TP_CD_21.equals(stockPrdInfo.getPrsWayTpCd())){
			//직매입/위탁입고(특약/위수탁)


			ordQtyTpCd = CodeConstants.ORD_QTY_TP_CD_1;
			svo.setOrdQtyTpCd(ordQtyTpCd);
			svo.setPrsWayTpCd(stockPrdInfo.getPrsWayTpCd());

			prdStockList  = stockMapper.getDirectPrdOrdPssQty(svo);

			orderLog.debug("StockServiceImpl 직매입/위탁입고 prdId : {}, stockPrdInfo : {}, prdStockList.size  svo : {}  stockPrdInfo : {}",stockPrdInfo.getPrdId(), stockPrdInfo.toString(), prdStockList.size(), svo.toString(), stockPrdInfo.toString());

			// 방송중이고 실재고수량이 존재하지 않으면 공급계획수량을 조회한다.
			if (!StringUtils.isEmpty(stockPrdInfo.getBrdSchdId()) && CodeConstants.YN_Y.equals(stockPrdInfo.getSplyPlanExiyn())) {
				ordQtyTpCd = CodeConstants.ORD_QTY_TP_CD_2;
				svo.setOrdQtyTpCd(ordQtyTpCd);


				List<StockRVO> tempPrdStockList = stockMapper.getConsignmentPrdOrdPssQty(svo);
				if(tempPrdStockList != null && tempPrdStockList.size() > 0 ) {
					prdStockList.addAll(tempPrdStockList);
					orderLog.debug("StockServiceImpl 직매입/위탁입고 방송중 prdId : {}, stockPrdInfo : {}, prdStockList.size   svo : {}  stockPrdInfo : {}",stockPrdInfo.getPrdId(), stockPrdInfo.toString(), prdStockList.size(), svo.toString(), stockPrdInfo.toString());
				}
			}*/

            } else if (CodeConstants.PRS_WAY_TP_CD_22.equals(stockPrdInfo.getPrsWayTpCd())) {
                // 위탁판매상품 : 공급계획수량이 판매가능수량
                if (!StringUtils.isEmpty(stockPrdInfo.getBrdSchdId())) {
                    if (!CodeConstants.YN_Y.equals(stockPrdInfo.getSplyPlanExiyn())) {
                        throw new RestException(HttpStatus.BAD_REQUEST, String.format("재고 수량이 부족합니다."));
                    }

                    // 방송중인 상품
                    // KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리
                    //ordQtyTpCd = CodeConstants.ORD_QTY_TP_CD_2;
                    //svo.setOrdQtyTpCd(ordQtyTpCd);
                    prdStockList = stockMapper.getConsignmentPrdOrdPssQty(svo);
                    orderLog.info("StockServiceImpl 위탁판매상품 방송중 prdId : {}, stockPrdInfo : {}, prdStockList.size : {},   svo : {}, stockPrdInfo : {}, prdStockList : {}", stockPrdInfo.getPrdId(), stockPrdInfo.toString(), prdStockList.size(), svo.toString(), stockPrdInfo.toString(), prdStockList.toString());
                } else {
                    //방송중이지 않은 상품
                	// KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리
                    //ordQtyTpCd = CodeConstants.ORD_QTY_TP_CD_3;
                    //svo.setOrdQtyTpCd(ordQtyTpCd);
                	prdStockList = stockMapper.getNormalPrdOrdPssQty(svo);
                    orderLog.info("StockServiceImpl 위탁판매상품 prdId : {}, stockPrdInfo : {}, prdStockList.size : {},  svo : {}, stockPrdInfo : {}, prdStockList : {}", stockPrdInfo.getPrdId(), stockPrdInfo.toString(), prdStockList.size(), svo.toString(), stockPrdInfo.toString(), prdStockList.toString());
                }
            }
        }
        
		return prdStockList;
	}
	
	
	
	/**
     * tv 편성표 주문 재고 확인 화면(사용안함)
     *
     * @param StockRVO
     *           dpPrdId :전시상품ID
     *           untSeq : 속성일련번호(OPTION)
     *           pkprdYn : 팩상품 여부
     *           pkprdId : 팩상품ID(팩상품여부 'Y' 일때)
     *
     * @return
     * @throws RestException
     */
    @Override
    public List<StockRVO> getTvshoppingPssQtyList(StockSVO svo) throws RestException {
        List<StockRVO> prdStockList  = new ArrayList<>();
        StockRVO stockPrdInfo = null;

        if( StringUtils.isEmpty(svo.getDpPrdId()) ) {
            //throw new RestException("400", "dpPrdId: 필수값입니다.");
            return prdStockList;
        }
        //주문수량구분코드
        //1:실재고수량 2:공급계획수량 3:주문가능수량 TODO
        //String ordQtyTpCd = "";

        //상품 정보
        stockPrdInfo = Optional.ofNullable(stockMapper.getStockPrdInfo(svo.getDpPrdId())).orElse(new StockRVO());
        // KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리
        //svo.setSplyPlanId(StringUtil.defaultString(stockPrdInfo.getSplyPlanId(),""));
        
        orderLog.debug("StockServiceImpl svo : {} stockPrdInfo : {}", svo.toString(), stockPrdInfo.toString());
        //직매입/위탁입고(특약/위수탁)
        if(CodeConstants.PRS_WAY_TP_CD_11.equals(stockPrdInfo.getPrsWayTpCd()) || CodeConstants.PRS_WAY_TP_CD_13.equals(stockPrdInfo.getPrsWayTpCd()) || CodeConstants.PRS_WAY_TP_CD_21.equals(stockPrdInfo.getPrsWayTpCd())){
        	// KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리
            //ordQtyTpCd = CodeConstants.ORD_QTY_TP_CD_1;
            //svo.setOrdQtyTpCd(ordQtyTpCd);
            svo.setPrsWayTpCd(stockPrdInfo.getPrsWayTpCd());
            prdStockList  = stockMapper.getTvshoppingDirectPrdOrdPssQty(svo);
            
            orderLog.info("StockServiceImpl 직매입/위탁입고 prdId : {}, stockPrdInfo : {}, prdStockList.size : {},  svo : {}, stockPrdInfo : {}, prdStockList : {}",stockPrdInfo.getPrdId(), stockPrdInfo.toString(), prdStockList.size(), svo.toString(), stockPrdInfo.toString(), prdStockList.toString());

        }else if (CodeConstants.PRS_WAY_TP_CD_22.equals(stockPrdInfo.getPrsWayTpCd())) {
            // 위탁판매상품 : 공급계획수량이 판매가능수량
            if(!StringUtils.isEmpty(stockPrdInfo.getBrdSchdId())){
                if(!CodeConstants.YN_Y.equals(stockPrdInfo.getSplyPlanExiyn())){
                    stockPrdInfo.setUntPrdNm("위탁 방송중 상품의 재고 수량이 부족 합니다.");
                    prdStockList.add(stockPrdInfo);
                    return prdStockList;
//                    throw new RestException(HttpStatus.BAD_REQUEST, String.format("재고 수량이 부족합니다."));
                }

                // 방송중인 상품
                // KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리
                //ordQtyTpCd = CodeConstants.ORD_QTY_TP_CD_2;
                //svo.setOrdQtyTpCd(ordQtyTpCd);
                prdStockList  = stockMapper.getTvshoppingConsignmentPrdOrdPssQty(svo);
                orderLog.info("StockServiceImpl 위탁판매상품 방송중 prdId : {}, stockPrdInfo : {}, prdStockList.size : {},   svo : {}, stockPrdInfo : {}, prdStockList : {}",stockPrdInfo.getPrdId(), stockPrdInfo.toString(), prdStockList.size(), svo.toString(), stockPrdInfo.toString(), prdStockList.toString());
            }else{
                //방송중이지 않은 상품
            	// KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리
            	//ordQtyTpCd = CodeConstants.ORD_QTY_TP_CD_3;
                //svo.setOrdQtyTpCd(ordQtyTpCd);
            	prdStockList  = stockMapper.getTvshoppingNormalPrdOrdPssQty(svo);
                orderLog.info("StockServiceImpl 위탁판매상품 prdId : {}, stockPrdInfo : {}, prdStockList.size : {},  svo : {}, stockPrdInfo : {}, prdStockList : {}",stockPrdInfo.getPrdId(), stockPrdInfo.toString(), prdStockList.size(), svo.toString(), stockPrdInfo.toString(), prdStockList.toString());
            }
        }
        
        return prdStockList;
    }
    
    @Override
    public void getOrderStockCheck(OrderStockSVO product) throws RestException{
    	StockSVO stockVo = new StockSVO();            
        //stockVo.setDpPrdId(product.getPrdId());
        stockVo.setDpPrdId(product.getDpPrdId());    // 전시상품아이디(DP_PRD_ID)로 조회하도록 변경 2021-10-12 by Andrew Kim -> 기존 product.getPrdId()
        stockVo.setUntSeq(product.getUntSeq());
        stockVo.setStockOrdClsfCd(product.getStockOrdClsfCd()); // KSHOPSR-11663 예약판매 프로세스 개선 - 교환인경우 재고조회시  FN_GET_ORD_PSS_QTY 주문유형코드 파라미터 추가
                
        List<StockRVO> prdUntStockList = getProductOrdPssQty(stockVo);
        if (prdUntStockList == null || prdUntStockList.isEmpty()) {
            orderLog.error("addTempOrderProduct prdId : {}, message : {}", product.getPrdId(), "주문가능 재고가 없습니다.");
            throw new RestException(HttpStatus.BAD_REQUEST, "해당 상품은 품절되었습니다. 최대한 빠른 시일 내에 찾아 뵙겠습니다.");
        }

        // 주문가능 재고 와 주문수량 체크
        // 이 부분에서 리스트의 수량 중 고객의 구매 수량을 충족하는 목록 중 가장 우선순위 기준으로 확인
        StockRVO orderStockRVO = null;
        for (StockRVO stockRvo : prdUntStockList) {//리스트중 가능 수량 확인
            if(stockRvo.getMaxOrdPssQty() >=  product.getOrdQty()){
                orderStockRVO =  stockRvo;
                break;
            }
        }

        if(orderStockRVO == null || orderStockRVO.getMaxOrdPssQty() < product.getOrdQty()){
            orderLog.error("addTempOrderProduct prdId : {}, message : {}", product.getPrdId(), "주문가능 재고가 부족합니다.");
            throw new RestException(HttpStatus.BAD_REQUEST, "해당 상품은 품절되었습니다. 최대한 빠른 시일 내에 찾아 뵙겠습니다.");
        }
    }
}
