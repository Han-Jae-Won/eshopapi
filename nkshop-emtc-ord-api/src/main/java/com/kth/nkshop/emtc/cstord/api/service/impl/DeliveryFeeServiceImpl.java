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

import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.DeliveryFeeMapper;
import com.kth.nkshop.emtc.cstord.api.service.DeliveryFeeService;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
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
 * 2019.02.25    yhmoon76        최초작성
 *      </pre>
 * @since 2019.02.25
 */
@Service
public class DeliveryFeeServiceImpl implements DeliveryFeeService {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(DeliveryFeeServiceImpl.class);

    @Autowired
    private DeliveryFeeMapper deliveryFeeMapper;

    @Override
    public DeliveryFeeInfoRVO selectDeliveryFeeInfo(DeliveryFeeInfoSVO deliveryFeeInfoSVO) {
        return deliveryFeeMapper.selectDeliveryFeeInfo(deliveryFeeInfoSVO);
    }

    @Override
    public List<DeliveryFeeInfoRVO> selectDeliveryFeeInfoList(List<DeliveryFeeInfoSVO> deliveryFeeInfoSVOList) {
        List<DeliveryFeeInfoRVO> resultList = new ArrayList<>();

        for (DeliveryFeeInfoSVO deliveryFeeInfoSVO : deliveryFeeInfoSVOList) {
            DeliveryFeeInfoRVO result = selectDeliveryFeeInfo(deliveryFeeInfoSVO);
            if (result != null) {
                resultList.add(result);
            }
        }

        return resultList;
    }

    @Override
    public DeliverFeeSumRVO findDeliveryFeeSumList(List<DeliveryFeeSVO> deliveryList) {
        DeliverFeeSumRVO deliverFeeSumRVO = new DeliverFeeSumRVO();
        List<DeliveryRVO> deliveryRVOS = new ArrayList<>();

        BigDecimal totalDeliveryFee = BigDecimal.valueOf(0);//전체 배송비
        BigDecimal subDeliveryFee = null;//배송지별 전체 배송비
        DeliveryRVO deliveryRVO = null;
        LOG.info("===== deliveryList size : " + deliveryList.size());
        for(DeliveryFeeSVO deliveryFeeSVO: deliveryList) {//배송지 목록
            subDeliveryFee = BigDecimal.valueOf(0);
            deliveryRVO = new DeliveryRVO();
            deliveryRVO.setTmpOrdDlvpSeq(deliveryFeeSVO.getTmpOrdDlvpSeq());

            if (deliveryFeeSVO.getProductSVOList() != null && deliveryFeeSVO.getProductSVOList().size() > 0) {
            	String dlvArTpCd = null;
            	
            	if (StringUtil.isEmpty(deliveryFeeSVO.getGiftYn()) || (StringUtil.isNotEmpty(deliveryFeeSVO.getGiftYn()) && !CodeConstants.YN_Y.equals(deliveryFeeSVO.getGiftYn()))) {
            		// KSHOPSR-1162 제주도/도서산간 지역 추가 배송비 미부과  
                	dlvArTpCd = deliveryFeeMapper.selectDlvArTpCd(deliveryFeeSVO);
                	
                	if (StringUtil.isEmpty(dlvArTpCd)) {
                		dlvArTpCd = deliveryFeeMapper.selectRnmDlvArTpCd(deliveryFeeSVO);
                	}
            	}
            	
            	deliveryFeeSVO.setDlvArTpCd(StringUtils.defaultString(dlvArTpCd,"10"));
            	LOG.info(">>>>>>>>>선물주문여부:{}, dlvArTpCd:{}, deliveryFeeSVO.getDlvArTpCd:{}", deliveryFeeSVO.getGiftYn(), dlvArTpCd, deliveryFeeSVO.getDlvArTpCd());

                // query 내용 수정. 매입방법이 직매입이거나 배송유형이 직택배/센터배송인 경우 업체코드를 kth 코드(100001) 로 넣도록 변경  2020-03-27 by Andrew Kim
                // query 내부에서 CASE ~ WHEN 으로 DLR_ID값을 유형에 맞게 대응하도록 수정 
                List<DeliveryFeeRVO> deliveryFeeRVOS = deliveryFeeMapper.selectDeliveryFeeList(deliveryFeeSVO);//하나의 배송지의 배송비 가져 오기

                // 현재 query에서 배송비 계산 시 도서산간, 제주도의 경우 sub sum dlvf 를 모두 sum 한 후 기본 배송비와 더하도록 되어 있어
                // query에서 배송지의 기본 배송비, 도서산간 배송비, 제주도 배송비를 모두 받아온 후 로직에서 업체코드 동일 여부와 배송비 정책에 따라
                // 다시 계산하여 세팅하도록 변경 처리 2022-02-14 by Andrew Kim
                // KSHOPSR-3059 start
                /**
                if(null != deliveryFeeRVOS && 0 < deliveryFeeRVOS.size()) {
                    for(int i=0; i < deliveryFeeRVOS.size(); i++) {
                        int basicDlvf = 0;
                        int dlvf = 0;
                        int ismnDlvf = 0;
                        int jejuDlvf = 0;
                        String deliveryPolicy = deliveryFeeRVOS.get(i).getDlvfPlcyClsfCd();

                        
                        basicDlvf = Integer.parseInt(StringUtils.defaultString(String.valueOf(deliveryFeeRVOS.get(i).getBasicDlvf()), "0"));    // 기본 배송비
                        dlvf = Integer.parseInt(StringUtils.defaultString(String.valueOf(deliveryFeeRVOS.get(i).getDlvf()), "0"));    // 배송비
                        ismnDlvf = Integer.parseInt(StringUtils.defaultString(String.valueOf(deliveryFeeRVOS.get(i).getIsmnDlvf()), "0"));    // 도서산간 배송비
                        jejuDlvf = Integer.parseInt(StringUtils.defaultString(String.valueOf(deliveryFeeRVOS.get(i).getJejuArDlvf()), "0"));    // 제주도 배송비

                        if(null != dlvArTpCd && !"".equals(dlvArTpCd)) {
                            if("20".equals(dlvArTpCd)) {
                            	if(!"C".equals(deliveryPolicy) || !"E".equals(deliveryPolicy)) {
                                    deliveryFeeRVOS.get(i).setSubSumDlvf(new BigDecimal(dlvf + ismnDlvf));    // 배송비 유형이 C 또는 E 가 아닌 경우에는 배송비와 제주도, 도서산간 금액을 합산하여 개별 배송비 항목에 세팅 2022-02-15 by Andrew Kim
                            	} else {
                            		deliveryFeeRVOS.get(i).setSubSumDlvf(new BigDecimal(dlvf));    // 배송비 유형이 C 또는 E 인 경우 이미 배송비에 제주도, 도서산간 추가 금액이 합산되어 있어 배송비를 바로 개별 배송비 항목에 세팅 2022-02-15 by Andrew Kim
                            	}
                            } else if("30".equals(dlvArTpCd)) {
                            	if(!"C".equals(deliveryPolicy) || !"E".equals(deliveryPolicy)) {
                                    deliveryFeeRVOS.get(i).setSubSumDlvf(new BigDecimal(dlvf + jejuDlvf));    // 배송비 유형이 C 또는 E 가 아닌 경우에는 배송비와 제주도, 도서산간 금액을 합산하여 개별 배송비 항목에 세팅 2022-02-15 by Andrew Kim
                            	} else {
                            		deliveryFeeRVOS.get(i).setSubSumDlvf(new BigDecimal(dlvf));    // 배송비 유형이 C 또는 E 인 경우 이미 배송비에 제주도, 도서산간 추가 금액이 합산되어 있어 배송비를 바로 개별 배송비 항목에 세팅 2022-02-15 by Andrew Kim
                            	}
                            } else {
                                deliveryFeeRVOS.get(i).setSubSumDlvf(new BigDecimal(dlvf));
                            }
                        } else {
                            deliveryFeeRVOS.get(i).setSubSumDlvf(new BigDecimal(dlvf));
                        }
                    }
                }
                **/
                // KSHOPSR-3059 end

                deliveryRVO.setDeliveryFeeList(deliveryFeeRVOS);

                for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {//배송비 리스트 가져 오기  todo 여기 확인 필요 계산
                    if (deliveryFeeRVO.getRowspan() < 2 || deliveryFeeRVO.getRowspan() == deliveryFeeRVO.getRowRn()) {
                        subDeliveryFee = subDeliveryFee.add(deliveryFeeRVO.getSubSumDlvf());//배송지별 전체 배송비 더하기
                    }
                }
                deliveryRVO.setSubDeliveryFee(subDeliveryFee);
            }
            deliveryRVO.setDeliveryId(deliveryFeeSVO.getDeliveryId());
            deliveryRVOS.add(deliveryRVO);

            totalDeliveryFee = totalDeliveryFee.add(subDeliveryFee);//전체 배송비에 배송지별 총합 더하기
        }

        deliverFeeSumRVO.setTotalDeliveryFee(totalDeliveryFee);
        deliverFeeSumRVO.setDeliveryRVOList(deliveryRVOS);
        return deliverFeeSumRVO;
    }

    @Override
    public List<DeliveryFeeRVO> findDeliveryFeeList(DeliveryFeeSVO deliveryFeeSVO) {
        List<DeliveryFeeRVO> deliveryFeeRVOS = new ArrayList<>();
        if (deliveryFeeSVO.getProductSVOList() != null && deliveryFeeSVO.getProductSVOList().size() > 0) {
        	// KSHOPSR-1162 제주도/도서산간 지역 추가 배송비 미부과  
        	String dlvArTpCd = deliveryFeeMapper.selectDlvArTpCd(deliveryFeeSVO);
        	
        	if (StringUtil.isEmpty(dlvArTpCd)) {
        		dlvArTpCd = deliveryFeeMapper.selectRnmDlvArTpCd(deliveryFeeSVO);
        	}
        	
        	deliveryFeeSVO.setDlvArTpCd(StringUtils.defaultString(dlvArTpCd,"10"));
            
            deliveryFeeRVOS = deliveryFeeMapper.selectDeliveryFeeList(deliveryFeeSVO);
        }
        return deliveryFeeRVOS;
    }
}
