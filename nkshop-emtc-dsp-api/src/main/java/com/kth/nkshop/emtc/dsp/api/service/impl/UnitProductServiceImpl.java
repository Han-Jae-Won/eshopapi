/**
 * [KShopping] version [1.0.0]
 *
 *  Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 *  This is a proprietary software of kth corp, and you may not use this file except in
 *  compliance with license agreement with kth corp. Any redistribution or use of this
 *  software, with or without modification shall be strictly prohibited without prior written
 *  approval of kth corp, and the copyright notice above does not evidence any actual or
 *  intended publication of such software.
 *
 */

package com.kth.nkshop.emtc.dsp.api.service.impl;

import java.math.BigDecimal;
import java.util.List;

import com.kth.nkshop.emtc.domain.dsp.product.OptionCountRVO;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockParentRVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.UnitProductMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.ProductService;
import com.kth.nkshop.emtc.dsp.api.service.UnitProductService;

/**
 * 상품 옵션 서비스 구체화 클래스
 *
 * @author removealot
 * @since 2019. 3. 8.
 * @version
 * @see
 *
 *      <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 3. 8.   removealot  최초 생성
 *      </pre>
 */
@Service
public class UnitProductServiceImpl implements UnitProductService {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(UnitProductServiceImpl.class);
	@Autowired
	private ProductService productService;
	@Autowired
	private UnitProductMainDbMapper unitMapper;
	

	@Override
	public List<UnitProductWithStockParentRVO> getUnitProductListWithStock(UnitProductListSVO svo) {
		
		List<UnitProductWithStockParentRVO> unitProductList = null;
		String prdId = StringUtils.defaultIfBlank(svo.getPrdId(), svo.getDpPrdId());
		String dpPrdIdYn = StringUtils.defaultIfBlank(svo.getDpPrdIdYn(), "Y");
		
		// 전시상품 조회 여부
		if("Y".equals(dpPrdIdYn)) {
			svo.setDpPrdId(prdId);
			// 전시 상품코드 조회
			ProductMasterRVO masterRVO = productService.getDisplayProductIdInfo(prdId);
			if(masterRVO != null) {
				svo.setDpPrdId(masterRVO.getDpPrdId());
			}
		} else {
			svo.setPrdId(prdId);
		}
		
		ProductMasterRVO productRvo = productService.getProductMaster(prdId);
		svo.setWhNo(productRvo.getWhNo());

		StockRVO stockPrdInfo = unitMapper.getStockPrdInfo(prdId);
        if (stockPrdInfo == null) {
        	return unitProductList;
        }
        svo.setSplyPlanId(StringUtils.defaultString(stockPrdInfo.getSplyPlanId(), ""));
        
        // KSHOPSR-1970 EMC 상품 단품 옵션 전시 노출 기준 적용
        String srcngMdaTpCd = stockPrdInfo.getSrcngMdaTpCd();
        String etcUntValYN = unitMapper.getEtcUntValYN(svo.getPrdId());

        /* 2021.10.08 매입유형 혼합편성 체계 관련 수정
        if(CodeConstants.PRS_WAY_TP_CD_11.equals(stockPrdInfo.getPrsWayTpCd())
        		|| CodeConstants.PRS_WAY_TP_CD_13.equals(stockPrdInfo.getPrsWayTpCd())
        		|| CodeConstants.PRS_WAY_TP_CD_21.equals(stockPrdInfo.getPrsWayTpCd())){
        	//직매입/위탁입고(특약/위수탁)

        	// 방송중이면
        	if (stockPrdInfo != null && !StringUtils.isEmpty(stockPrdInfo.getBrdSchdId()) && CodeConstants.YN_Y.equals(stockPrdInfo.getSplyPlanExiyn())) {
        		svo.setOrdQtyTpCd(CodeConstants.ORD_QTY_TP_CD_2);
        		unitProductList = unitMapper.getDirectOrConsignmentProductList(svo);
        	}
        	else {
        		svo.setOrdQtyTpCd(CodeConstants.ORD_QTY_TP_CD_1);
        		if("61".equals(srcngMdaTpCd) && "Y".equals(etcUntValYN)) {
                    unitProductList = unitMapper.getDirectProductListWithEct(svo);
        		}else {
                    unitProductList = unitMapper.getDirectProductList(svo);
        		}
        	}
        	try {
        		LOG.info("UnitProductServiceImpl 직매입/위탁입고 prdId : {}, stockPrdInfo : {}, prdStockList.size : {},  svo : {}, stockPrdInfo : {}, unitProductList : {}",stockPrdInfo.getPrdId(), stockPrdInfo.toString(), unitProductList.size(), svo.toString(), stockPrdInfo.toString(), unitProductList.toString());
			} catch (Exception e) {
				// TODO: handle exception
			}
        }
        else if (CodeConstants.PRS_WAY_TP_CD_22.equals(stockPrdInfo.getPrsWayTpCd())) {
        	// 위탁판매상품 : 공급계획수량이 판매가능수량
        	if(stockPrdInfo != null && !StringUtils.isEmpty(stockPrdInfo.getBrdSchdId())){
        		if(!CodeConstants.YN_Y.equals(stockPrdInfo.getSplyPlanExiyn())){
        			return unitProductList;
        		}
        		// 방송중인 상품
        		svo.setOrdQtyTpCd(CodeConstants.ORD_QTY_TP_CD_2);
        		unitProductList = unitMapper.getConsignmentProductList(svo);
        	}
        	else {
        		//방송중이지 않은 상품
        		svo.setOrdQtyTpCd(CodeConstants.ORD_QTY_TP_CD_3);
        		if("61".equals(srcngMdaTpCd) && "Y".equals(etcUntValYN)) {
                    unitProductList = unitMapper.getNormalProductListWithEct(svo);
        		}else {
                    unitProductList = unitMapper.getNormalProductList(svo);
        		}
        	}
        	try {
        		LOG.info("UnitProductServiceImpl 위탁판매상품 prdId : {}, stockPrdInfo : {}, prdStockList.size : {},  svo : {}, stockPrdInfo : {}, unitProductList : {}",stockPrdInfo.getPrdId(), stockPrdInfo.toString(), unitProductList.size(), svo.toString(), stockPrdInfo.toString(), unitProductList.toString());
			} catch (Exception e) {
				// TODO: handle exception
			}
        }*/
        // 2021.10.08 매입유형 혼합편성 체계 관련 수정 전시 상품 기준 대표상품명 및 전체 주문가능 건수 조회
        // 위에서 셋팅함
        //svo.setDpPrdId(prdId);
        if("61".equals(srcngMdaTpCd) && "Y".equals(etcUntValYN)) {
        	unitProductList = unitMapper.getUntProductEtcList(svo);
        } else {
        	unitProductList = unitMapper.getUntProductList(svo);
        }
		
		LOG.debug("UnitProductServiceImpl 판매상품 prdId : {}, stockPrdInfo : {}, prdStockList.size : {},  svo : {}, stockPrdInfo : {}, unitProductList : {}",stockPrdInfo.getPrdId(), stockPrdInfo.toString(), unitProductList.size(), svo.toString(), stockPrdInfo.toString(), unitProductList.toString());
        
        if (CollectionUtils.isEmpty(unitProductList)) {
        	return unitProductList;
        }
        
        // KSHOPSR-1970 EMC 상품 단품 옵션 전시 노출 기준 적용
        if("61".equals(srcngMdaTpCd) && "Y".equals(etcUntValYN)) {
            for(UnitProductWithStockParentRVO stockParent : unitProductList){
                for(UnitProductWithStockRVO unit : stockParent.getUnitList()){
                    StringBuilder untDtlNm = new StringBuilder();
                    if(StringUtils.isNotEmpty(unit.getUntDtlNm1()) && !"단일상품".equals(unit.getUntDtlNm1()) && !"없음".equals(unit.getUntDtlNm1())) {
                        untDtlNm.append(unit.getUntDtlNm1()).append("/");
                    }
                    if(StringUtils.isNotEmpty(unit.getUntDtlNm2()) && !"단일상품".equals(unit.getUntDtlNm2()) && !"없음".equals(unit.getUntDtlNm2())) {
                        untDtlNm.append(unit.getUntDtlNm2()).append("/");
                    }
                    if(StringUtils.isNotEmpty(unit.getUntDtlNm3()) && !"단일상품".equals(unit.getUntDtlNm3()) && !"없음".equals(unit.getUntDtlNm3())) {
                        untDtlNm.append(unit.getUntDtlNm3()).append("/");
                    }
                    if(StringUtils.isNotEmpty(unit.getUntDtlNm4()) && !"단일상품".equals(unit.getUntDtlNm4()) && !"없음".equals(unit.getUntDtlNm4())) {
                        untDtlNm.append(unit.getUntDtlNm4()).append("/");
                    }
                    if(StringUtils.isNotEmpty(unit.getEtcUntVal())) {
                        if(!StringUtils.removeEnd(untDtlNm.toString(), "/").equals(unit.getEtcUntVal())) {
                            untDtlNm.append(unit.getEtcUntVal());
                        }
                    }
                    
                    if(StringUtils.isEmpty(StringUtils.removeEnd(untDtlNm.toString(), "/"))) {
                    	unit.setUntDtlNm(productRvo.getPrdNm());
                    }else{
                    	unit.setUntDtlNm(StringUtils.removeEnd(untDtlNm.toString(), "/"));
                    }
                    unit.setMaxDepthIdx(new BigDecimal(1));
                    unit.setCrtDepthIdx(new BigDecimal(1));
                }
            }
            return unitProductList;
        }
		
		// [NKSHOPB2C-22842] 판매중단 포함 전체 옵션 수 조회
		OptionCountRVO totalOptionCount = unitMapper.getTotalOptionCount(svo.getDpPrdId());
        
        //2020.05.28 NKSHOPEMC-3 단일옵션이 아닌경우 옵션 노출되도록 수정 
        String singleYN = unitMapper.getSingleOptionYN(svo.getDpPrdId());
		
		for(UnitProductWithStockParentRVO stockParent : unitProductList){
			BigDecimal maxIdx = getMaxDepthCnt(stockParent.getUnitList(), singleYN, svo.getDpPrdId());
			cleanUnitList(stockParent.getUnitList(), maxIdx);
			cleanAppendEmptyOptionConditional(stockParent, totalOptionCount);
			if (stockParent.getUnitList() != null) {
				for (UnitProductWithStockRVO stock :  stockParent.getUnitList()) {
					cleanAppendEmptyOptionConditional(stock, totalOptionCount);
				}
			}
		}
		
		return unitProductList;
	}
	
	@Override
	public String getSingleOptionYN(String prdId) {
		return unitMapper.getSingleOptionYN(prdId);
	}

	@Override
	public String getFirstUnitProduct(String prdId){
		return unitMapper.getFirstUnitProduct(prdId);
	}

	private void cleanUnitList(List<UnitProductWithStockRVO> stockList, BigDecimal maxIdx){
		for(UnitProductWithStockRVO unit : stockList){
			if (maxIdx.compareTo(unit.getCrtDepthIdx()) <= 0 && !"".equals(StringUtils.defaultString(unit.getUntSeq(),""))){
				unit.setChildren(null);
			}
			else {
				unit.setUntSeq("");
				cleanUnitList(unit.getChildren(), maxIdx);
			}
		}
	}

	/**
	 * 일시적 단일 옵션 여부 판단
	 */
	private boolean isTemporarySingleOption(Integer totalCount, int currentCount) {
	    if (totalCount == null || totalCount == 0) {
	        return false;
	    }

	    // 전체 2개 이상, 현재 1개 → 일시적 단일
	    return totalCount >= 2 && currentCount == 1;
	}

	/**
	 * 조건부 평탄화 (Parent용)
	 */
	private void cleanAppendEmptyOptionConditional(UnitProductWithStockParentRVO stockParent, OptionCountRVO totalOptionCount) {
	    if (stockParent == null || stockParent.getUnitList() == null) {
	        return;
	    }

	    int currentDepth1Count = stockParent.getUnitList().size();
	    Integer totalDepth1Count = totalOptionCount != null ? totalOptionCount.getTotalDepth1Cnt() : null;

	    // 일시적 단일 옵션 체크
	    if (isTemporarySingleOption(totalDepth1Count, currentDepth1Count)) {
	        return;
	    }

	    // 기존 평탄화 로직 실행
	    cleanAppendEmptyOption(stockParent);
	}
	
	private void cleanAppendEmptyOption(UnitProductWithStockRVO stockParent) {
		do {
			if (stockParent.getChildren() == null
					|| stockParent.getChildren().size() > 1 
					|| stockParent.getChildren().get(0) == null 
					|| StringUtils.isNotEmpty(stockParent.getChildren().get(0).getUntSeq())) {
				return;
			}
			stockParent.setChildren(stockParent.getChildren().get(0).getChildren());
		}
		while (stockParent.getChildren() != null && !CollectionUtils.isEmpty(stockParent.getChildren()) && stockParent.getChildren().get(0) != null);
	}

	/**
	 * 조건부 평탄화 (Child용)
	 */
	private void cleanAppendEmptyOptionConditional(UnitProductWithStockRVO stock, OptionCountRVO totalOptionCount) {
	    if (stock == null || stock.getChildren() == null) {
	        return;
	    }

	    int currentDepth2Count = stock.getChildren().size();
	    Integer totalDepth2Count = totalOptionCount != null ? totalOptionCount.getTotalDepth2Cnt() : null;

	    // 일시적 단일 옵션 체크
	    if (isTemporarySingleOption(totalDepth2Count, currentDepth2Count)) {
	        return;
	    }

	    // 기존 평탄화 로직 실행
	    cleanAppendEmptyOption(stock);
	}
	
	private void cleanAppendEmptyOption(UnitProductWithStockParentRVO stockParent) {
		do {
			if (stockParent.getUnitList() == null
					|| stockParent.getUnitList().size() > 1 
					|| stockParent.getUnitList().get(0) == null 
					|| StringUtils.isNotEmpty(stockParent.getUnitList().get(0).getUntSeq())) {
				return;
			}
			stockParent.setUnitList(stockParent.getUnitList().get(0).getChildren());
		}
		while (stockParent.getUnitList() != null && !CollectionUtils.isEmpty(stockParent.getUnitList()) && stockParent.getUnitList().get(0) != null);
	}
	
	private BigDecimal getMaxDepthCnt(List<UnitProductWithStockRVO> stockList, String singleOptionYN, String prdId) {
		BigDecimal maxIdx = new BigDecimal(0);
		//2020.05.28 NKSHOPEMC-3 단일옵션이 아닌경우 옵션 노출되도록 수정 
		if ("N".equals(singleOptionYN) && stockList.size() < 2 && stockList.get(0).getChildren().size() < 2) {
			maxIdx = unitMapper.getOptionIndex(prdId);
		} else {
			for(UnitProductWithStockRVO unit : stockList){
				if (maxIdx.compareTo(unit.getMaxDepthIdx()) < 0) {
					maxIdx = unit.getMaxDepthIdx();
				}
			}
		}
		return maxIdx;
	}
}
