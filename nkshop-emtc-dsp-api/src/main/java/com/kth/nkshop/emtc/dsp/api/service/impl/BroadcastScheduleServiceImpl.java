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

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.validation.Valid;

import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwProductRVO;
import com.kth.nkshop.emtc.dsp.api.model.GradeExpoMmrClsfCdEnum;
import com.kth.nkshop.emtc.dsp.api.service.RvwSpecialplanService;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.BroadcastScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvPlusScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvPlusScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.product.ImageSelectionType;
import com.kth.nkshop.emtc.domain.dsp.product.ProductQueryType;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.BroadcastScheduleDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.ProductDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.BroadcastScheduleMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.BroadcastScheduleService;
import com.kth.nkshop.emtc.dsp.api.service.CodeService;
import com.kth.nkshop.emtc.dsp.api.service.ProductService;

/**
 * 방송편성 API 서비스
 *
 * @author removealot
 * @since 2019. 2. 18.
 * @version
 * @see
 *
 *      <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 2. 18.   removealot  최초 생성
 *      </pre>
 */
@Service
public class BroadcastScheduleServiceImpl implements BroadcastScheduleService {
	private static final Logger LOG = LoggerFactory.getLogger(BroadcastScheduleServiceImpl.class);
	@Autowired
	private ProductService productService;
	@Autowired
	private BroadcastScheduleMainDbMapper mainDbMapper;
	@Autowired
	private BroadcastScheduleDspDbMapper dspDbMapper;
	@Autowired
    private ProductDspDbMapper productDspDbMapper;
	@Autowired
	private CodeService boCodeService;
    @Autowired
    private RvwSpecialplanService rvwSpecialplanService;

	@Override
	public int getTvshoppingScheduleCount(String searchDate) {
		return mainDbMapper.selectTvshoppingScheduleCount(searchDate);
	}

	@Override
	public List<BroadcastScheduleWithProductRVO> getTvshoppingScheduleList(String searchStartDate, String searchEndDate,
			ClientMediaType clientMediaType, LocalDateTime now, String cstId, String sessionCstClsfCd) throws RestException {
		List<BroadcastScheduleWithProductRVO> scheduleList = mainDbMapper.selectTvshoppingScheduleList(searchStartDate, searchEndDate,
				ProductCommonBusiness.chooseImageSizeClassificationCodes(clientMediaType, ImageSelectionType.FULL),
				ProductCommonBusiness.chooseOrderMediaTypeCode(clientMediaType));
		adjustProductAfterDbRead(clientMediaType, now, scheduleList, cstId, sessionCstClsfCd);
		return scheduleList;
	}

	/**
	 * TV편성표-상품 조회 후 처리
	 * 
	 * @author removealot
	 * @since 2019. 2. 20.
	 * @param clientMediaType
	 * @param now
	 * @param scheduleList
	 * @param sessionCstClsfCd 세션에서 가져온 회원유형코드. 이 값을 생략하면 일반회원으로 간주함
	 * @throws RestException
	 */
	private void adjustProductAfterDbRead(ClientMediaType clientMediaType, LocalDateTime now,
			List<BroadcastScheduleWithProductRVO> scheduleList, String cstId, String sessionCstClsfCd) throws RestException {
		for (BroadcastScheduleWithProductRVO schedule : scheduleList) {
			adjustProductAfterDbRead(clientMediaType, now, schedule, cstId, sessionCstClsfCd);
		}
	}

	/**
	 * TV편성표-상품 조회 후 처리
	 * 
	 * @author removealot
	 * @since 2019. 2. 21.
	 * @param clientMediaType
	 * @param now
	 * @param schedule
	 * @throws RestException
	 */
	private void adjustProductAfterDbRead(ClientMediaType clientMediaType, LocalDateTime now,
			BroadcastScheduleWithProductRVO schedule, String cstId, String sessionCstClsfCd) throws RestException {
		if (schedule == null) {
			LOG.info("schedule is not exists");
			return;
		}
		List<ProductWithRelevantInfoRVO> productList = schedule.getProductList();
		// 조회한 상품의 기본 가격, 판매 상태 설정
		for (ProductWithRelevantInfoRVO product : productList) {
			// 옵션+재고 조회
			product.setUnitList(productService.getUnitList(product.getPrdId(), null));
			// 판매가격, 할인금액, 무이자 설정
			productService.loadPromotion(product, clientMediaType, ProductQueryType.PRODUCT, false, sessionCstClsfCd, cstId);
			// 구매 상태 설정
			ProductCommonBusiness.decideSaleStatus(product, now, null);
			// 상품명 설정
			ProductCommonBusiness.overrideProductName(product);
			if (cstId != null) {
                // 방송 알림 설정 조회
			    productService.adjustBroadcastNotificationContorllerSequence(cstId, product);
            }
		}
	}
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BroadcastScheduleService#getTvShoppingScheduleCount(com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO)
     */
    @Override
    public int getTvShoppingScheduleCount(TvshoppingScheduleSVO svo) {
        return dspDbMapper.selectTvShoppingScheduleCount(svo);
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BroadcastScheduleService#getTvShoppingScheduleList(com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO)
     */
    @Override
    public List<TvshoppingScheduleWithProductRVO> getTvShoppingScheduleList(TvshoppingScheduleSVO svo) {
        List<TvshoppingScheduleWithProductRVO> scheduleList = dspDbMapper.selectTvShoppingScheduleList(svo);
        
        String cstId = svo.getCstId();
        String sessionCstClsfCd = svo.getSessionCstClsfCd();
        String gradeExpoMmrClsfCd = GradeExpoMmrClsfCdEnum.toEnum(svo.getCstGdTpCd(), svo.getSessionCstClsfCd()).getCode();

    	LocalDateTime now = LocalDateTime.now();

        List<String> allBrdSchdIds = scheduleList.stream()
                .map(TvshoppingScheduleWithProductRVO::getBrdSchdId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        List<ProductSummaryRVO> productAllList = getProductSummaryRVOS(null, "TVSHOP", cstId, sessionCstClsfCd, gradeExpoMmrClsfCd, allBrdSchdIds);
        List<ProductSummaryRVO> allBrdPrdList = getProductSummaryRVOS("nftfBrdProduct", "NFTFPRODUCT", cstId, sessionCstClsfCd, gradeExpoMmrClsfCd, allBrdSchdIds);
        List<ProductSummaryRVO> allPrdList = getProductSummaryRVOS("brdSchIdByNftfProduct", "NFTFPRODUCT", cstId, sessionCstClsfCd, gradeExpoMmrClsfCd, allBrdSchdIds);

        Map<String, List<ProductSummaryRVO>> allProductMap = productAllList.stream()
                .collect(Collectors.groupingBy(ProductSummaryRVO::getBrdSchdId));

        Map<String, List<ProductSummaryRVO>> allBrdPrdMap = allBrdPrdList.stream()
                .collect(Collectors.groupingBy(ProductSummaryRVO::getBrdSchdId));

        Map<String, List<ProductSummaryRVO>> allPrdMap = allPrdList.stream()
                .collect(Collectors.groupingBy(ProductSummaryRVO::getBrdSchdId));

        for(TvshoppingScheduleWithProductRVO schedule : scheduleList) {
            List<ProductSummaryRVO> productList = allProductMap.get(schedule.getBrdSchdId());

            // 2020-06-22 BroadcastMgmt에 추가됐던 내용 반영
            // 방송 중 구매 30분 후를 위한 변수 추가(2020_06_22)
            // KSHOPSR-11806 방송중판매상품 판매가능 여부 방송종료 +1시간 기준으로 변경
            Calendar cal = Calendar.getInstance();
            cal.setTime(schedule.getBrdClDtm());
            cal.add(Calendar.MINUTE, 60);
            int stateSel = CommonUtil.checkDateInt(schedule.getBrdBgnDtm(), cal.getTime());
            schedule.setStateSel(stateSel);
            if(stateSel == 0) {
                schedule.setBrdingSel(true);
            }else {
                schedule.setBrdingSel(false);
            }

            if(CollectionUtils.isNotEmpty(productList)) {
                for(int i = 0; i < productList.size(); i++) {
                	LocalDateTime saleBeginTime = convertToLocalDateTimeViaInstant(productList.get(i).getSlBgnDtm());
                	LocalDateTime saleCloseTime = convertToLocalDateTimeViaInstant(productList.get(i).getSlClDtm());
            		// 판매종료시간이 null이면 9999-12-31 23:59로 간주한다.
            		if (saleCloseTime == null) {
            			saleCloseTime = LocalDateTime.of(9999, 12, 31, 23, 59);
            		}
            		// 판매시작시간이 null이거나 판매시간이 아니면(현재 시각이 판매시작시간 전 이거나 판매종료시간 후 이면)
            		if (saleBeginTime == null || now.isBefore(saleBeginTime) || now.isAfter(saleCloseTime)) {
            			productList.get(i).setSlClYn("Y");
            		}
            		
            		/* KSHOPSR-16492 mobVodUrlAddr을 vodUrlAddr로 변경 */
                    // clientMediaType 제거 항시 추가
                    productList.get(i).setMobVodUrlAddr(schedule.getVodUrlAddr());
                }
            }
            
            /* 함께 방송하는 상품에 추가되는 연관상품 조회 */
            List<ProductSummaryRVO> brdPrdList = allBrdPrdMap.get(schedule.getBrdSchdId());

            if(CollectionUtils.isNotEmpty(brdPrdList)) {
                for(ProductSummaryRVO brdProdRvo: brdPrdList) {
                    if(this.checkProductBroadcast(brdProdRvo)) {
                    	productList.add(brdProdRvo);
                    }
                }
            }
            
            /* 함께 구매하면 좋은 상품 조회 */
            List<ProductSummaryRVO> prdList = allPrdMap.get(schedule.getBrdSchdId());
            List<ProductSummaryRVO> nftfPrdList = new ArrayList<>();

            // 판매중단 제외 처리
            if (prdList != null && prdList.size() > 0) {
                for(ProductSummaryRVO prdRvo : prdList) {
                	if(this.checkProductBroadcast(prdRvo)) {
                        nftfPrdList.add(prdRvo);
                    }
                }
            }

            schedule.setProductList(productList);
            schedule.setNftfProductList(nftfPrdList);
       }
        
        return scheduleList;
    }

    private List<ProductSummaryRVO> getProductSummaryRVOS(String from, String orderBy, String cstId, String sessionCstClsfCd, String gradeExpoMmrClsfCd, List<String> allBrdSchdIds) {
        ProductSummarySVO productSvo = new ProductSummarySVO();
        productSvo.setFrom(from);
        productSvo.setOrderBy(orderBy);
        productSvo.setCstId(cstId);
        productSvo.setExpoMmrClsfCd(sessionCstClsfCd);
        productSvo.setGradeExpoMmrClsfCd(gradeExpoMmrClsfCd);
        productSvo.setBrdSchdIds(allBrdSchdIds);

        return productService.getProductSummaryList(productSvo);
    }

    @Override
    public TvshoppingScheduleWithProductRVO getCurrentTvShoppingScheduleProduct(TvshoppingScheduleSVO svo) {
    	TvshoppingScheduleWithProductRVO schedule = dspDbMapper.selectCurrentTvShoppingScheduleProduct(svo);

    	if(schedule == null) {
    		return null;
    	}
        ProductSummarySVO productSvo = new ProductSummarySVO();
        productSvo.setCstId(svo.getCstId());
        productSvo.setExpoMmrClsfCd(svo.getSessionCstClsfCd());
        productSvo.setBrdSchdId(schedule.getBrdSchdId());
        
        List<ProductSummaryRVO> productList = productService.getProductSummaryList(productSvo);
        if(CollectionUtils.isNotEmpty(productList) && svo.getCstId() != null) {
            for(int i = 0; i < productList.size(); i++) {
                String brdSeq = productDspDbMapper.selectBroadcastNotificationControlSequence(svo.getCstId(), productList.get(i).getDpPrdId());
                if(brdSeq != null) {
                    productList.get(i).setBrdNtfcCtlSeq(brdSeq);
                }
            }
        }
        
        schedule.setProductList(productList);
        
        return schedule;
    }
    
    @Override
    public TvshoppingScheduleWithProductRVO getCertainCurrentTvShoppingScheduleProduct(TvshoppingScheduleSVO svo) {
        TvshoppingScheduleWithProductRVO schedule = dspDbMapper.selectCertainCurrentTvShoppingScheduleProduct(svo);

        if(schedule == null) {
            return null;
        }
        ProductSummarySVO productSvo = new ProductSummarySVO();
        productSvo.setCstId(svo.getCstId());
        productSvo.setExpoMmrClsfCd(svo.getSessionCstClsfCd());
        productSvo.setBrdSchdId(schedule.getBrdSchdId());
        
        List<ProductSummaryRVO> productList = productService.getProductSummaryList(productSvo);
        if(CollectionUtils.isNotEmpty(productList) && svo.getCstId() != null) {
            for(int i = 0; i < productList.size(); i++) {
                String brdSeq = productDspDbMapper.selectBroadcastNotificationControlSequence(svo.getCstId(), productList.get(i).getDpPrdId());
                if(brdSeq != null) {
                    productList.get(i).setBrdNtfcCtlSeq(brdSeq);
                }
            }
        }
        
        schedule.setProductList(productList);
        
        return schedule;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BroadcastScheduleService#getTvPlusScheduleCount(com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvPlusScheduleSVO)
     */
    @Override
    public int getTvPlusScheduleCount(@Valid TvPlusScheduleSVO svo) {
        return dspDbMapper.selectTvPlusScheduleCount(svo);
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BroadcastScheduleService#getTvPlusScheduleList(com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvPlusScheduleSVO)
     */
    @Override
    public List<TvPlusScheduleWithProductRVO> getTvPlusScheduleList(@Valid TvPlusScheduleSVO svo) {
        List<TvPlusScheduleWithProductRVO> scheduleList = dspDbMapper.selectTvPlusScheduleList(svo);
        
        LocalDateTime now = LocalDateTime.now();

        List<String> allBrdSchdIds = scheduleList.stream()
                .map(TvshoppingScheduleWithProductRVO::getBrdSchdId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        List<ProductSummaryRVO> productAllList = getProductSummaryRVOS("plus", null, svo.getCstId(), svo.getSessionCstClsfCd(), GradeExpoMmrClsfCdEnum.toEnum(svo.getCstGdTpCd(), svo.getSessionCstClsfCd()).getCode(), allBrdSchdIds);

        Map<String, List<ProductSummaryRVO>> allProductMap = productAllList.stream()
                .collect(Collectors.groupingBy(ProductSummaryRVO::getBrdSchdId));

        for(TvPlusScheduleWithProductRVO schedule : scheduleList) {
            List<ProductSummaryRVO> productList = allProductMap.get(schedule.getBrdSchdId());

            // 2020-06-22 BroadcastMgmt에 추가됐던 내용 반영
            // 방송 중 구매 30분 후를 위한 변수 추가(2020_06_22)
            // KSHOPSR-11806 방송중판매상품 판매가능 여부 방송종료 +1시간 기준으로 변경
            Calendar cal = Calendar.getInstance();
            cal.setTime(schedule.getBrdClDtm());
            cal.add(Calendar.MINUTE, 60);
            int stateSel = CommonUtil.checkDateInt(schedule.getBrdBgnDtm(), cal.getTime());
            schedule.setStateSel(stateSel);
            if(stateSel == 0) {
                schedule.setBrdingSel(true);
            }else {
                schedule.setBrdingSel(false);
            }

            if(CollectionUtils.isNotEmpty(productList)) {
            	for(int i = 0; i < productList.size(); i++) {
                	LocalDateTime saleBeginTime = convertToLocalDateTimeViaInstant(productList.get(i).getSlBgnDtm());
                	LocalDateTime saleCloseTime = convertToLocalDateTimeViaInstant(productList.get(i).getSlClDtm());
            		// 판매종료시간이 null이면 9999-12-31 23:59로 간주한다.
            		if (saleCloseTime == null) {
            			saleCloseTime = LocalDateTime.of(9999, 12, 31, 23, 59);
            		}
            		// 판매시작시간이 null이거나 판매시간이 아니면(현재 시각이 판매시작시간 전 이거나 판매종료시간 후 이면)
            		if (saleBeginTime == null || now.isBefore(saleBeginTime) || now.isAfter(saleCloseTime)) {
            			productList.get(i).setSlClYn("Y");
            		}
            	}
            }
            schedule.setProductList(productList);
        }
        
        return scheduleList;
    }

	@Override
	public TvPlusScheduleWithProductRVO getCurrentTvPlusScheduleProduct(TvPlusScheduleSVO svo) {
		
		TvPlusScheduleWithProductRVO schedule = dspDbMapper.selectCurrentTvPlusScheduleList(svo);
		
		if(schedule == null) {
			return null;
		}
		
		ProductSummarySVO productSvo = new ProductSummarySVO();
        productSvo.setCstId(svo.getCstId());
        productSvo.setExpoMmrClsfCd(svo.getSessionCstClsfCd());
        productSvo.setBrdSchdId(schedule.getBrdSchdId());
        productSvo.setFrom("plus");
        
        schedule.setProductList(productService.getProductSummaryList(productSvo));
        
		return schedule;
	}
	
	/**
     * 편성표 상품용 유효체크 로직
     * @param productSummaryRVO
     * @return
     */
    boolean checkProductBroadcast(ProductSummaryRVO productSummaryRVO) {
    	
    	boolean tbResult = true;
    	
    	if(productSummaryRVO.getDpPrdId() == null || productSummaryRVO.getDpPrdId().equals("")) {
    		return false;
    	}
    	
    	Date startDate = productSummaryRVO.getSlBgnDtm();
    	Date endDate = productSummaryRVO.getSlClDtm();
    	Date nowDate = new Date();
    	
    	//판매기간 체크
    	if(startDate != null && endDate != null) {
	    	if(!((startDate.compareTo(nowDate) == -1 || startDate.compareTo(nowDate) == 0) 
	    			&& (endDate.compareTo(nowDate) == 1 || endDate.compareTo(nowDate) == 0))) {
	    		return false;
	    	}
    	}
    	
    	if(!"00".equals(productSummaryRVO.getSlStsCd())) {
    		return false;
    	}
    	
    	if(productSummaryRVO.getPrdClsfCd() != null && !productSummaryRVO.getPrdClsfCd().equals("00") && !productSummaryRVO.getPrdClsfCd().equals("50")) {
    		return false;
    	}
    	
    	return tbResult;
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BroadcastScheduleService#getTvShoppingScheduleListForActionBar(com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO)
     */
    @Override
    public List<TvshoppingScheduleWithProductRVO> getTvShoppingScheduleListForActionBar(TvshoppingScheduleSVO svo) {
        List<TvshoppingScheduleWithProductRVO> scheduleList = dspDbMapper.selectTvShoppingScheduleListForActionBar(svo);
        /*
        String cstId = svo.getCstId();
        String sessionCstClsfCd = svo.getSessionCstClsfCd();
        String gradeExpoMmrClsfCd = svo.getGradeExpoMmrClsfCd();
        
        CommCodeVO commCodeVo = new CommCodeVO();
        commCodeVo.setCode("DSP_CNT");
        commCodeVo.setCodeGrpId("EMC_BC_PROD_DSP_CNT");
        List<CommCodeVO> commCodeRVO = boCodeService.getBOCodeInfo(commCodeVo);
        LOG.info("commCodeRVO getUsrDfnt1Val >>>> : " + commCodeRVO.get(0).getUsrDfnt1Val());

        List<String> allBrdSchdIds = scheduleList.stream()
                .map(TvshoppingScheduleWithProductRVO::getBrdSchdId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        List<ProductSummaryRVO> productAllList = getProductSummaryRVOS(null, "TVSHOP", cstId, sessionCstClsfCd, gradeExpoMmrClsfCd, allBrdSchdIds);

        List<ProductSummaryRVO> allBrdPrdList = getProductSummaryRVOS("nftfBrdProduct", "NFTFPRODUCT", cstId, sessionCstClsfCd, gradeExpoMmrClsfCd, allBrdSchdIds);

        Map<String, List<ProductSummaryRVO>> allProductMap = productAllList.stream()
                .collect(Collectors.groupingBy(ProductSummaryRVO::getBrdSchdId));

        Map<String, List<ProductSummaryRVO>> allBrdPrdMap = allBrdPrdList.stream()
                .collect(Collectors.groupingBy(ProductSummaryRVO::getBrdSchdId));

        for(TvshoppingScheduleWithProductRVO schedule : scheduleList) {
            List<ProductSummaryRVO> productList = allProductMap.getOrDefault(schedule.getBrdSchdId(), new ArrayList<>());

            List<ProductSummaryRVO> brdPrdList = allBrdPrdMap.getOrDefault(schedule.getBrdSchdId(), new ArrayList<>());
            LOG.info("getTvShoppingScheduleListForActionBar brdPrdList >>>> : " + brdPrdList);

            if(CollectionUtils.isNotEmpty(brdPrdList)) {
                int brdAddCount = 0;
	            for(ProductSummaryRVO brdProdRvo: brdPrdList) {
                    if(this.checkProductBroadcast(brdProdRvo) && brdAddCount < Integer.parseInt(commCodeRVO.get(0).getUsrDfnt1Val())) {
                        productList.add(brdProdRvo);
                        brdAddCount++;
                    }
	            }
	        }
	        
	        schedule.setProductList(productList);
        }*/
        return scheduleList;
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BroadcastScheduleService#getTvShoppingScheduleCount(com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO)
     */
    @Override
    public int getTvShoppingScheduleCountForActionBar(TvshoppingScheduleSVO svo) {
        return dspDbMapper.selectTvShoppingScheduleCountForActionBar(svo);
    }

	@Override
	public List<ProductSummaryRVO> onAirTvShoppingProductList(String brdSchdId) {
		
		/* 함께 방송하는 상품 제한 카운트 조회 */
        CommCodeVO commCodeVo = new CommCodeVO();
        commCodeVo.setCode("DSP_CNT");
        commCodeVo.setCodeGrpId("EMC_BC_PROD_DSP_CNT");
        List<CommCodeVO> commCodeRVO = boCodeService.getBOCodeInfo(commCodeVo);

        ProductSummarySVO productSvo = new ProductSummarySVO();
        productSvo.setBrdSchdId(brdSchdId);
        productSvo.setOrderBy("TVSHOP");
        
        List<ProductSummaryRVO> productList = productService.getProductSummaryList(productSvo);

        /* 함께 방송하는 상품에 추가되는 연관상품 조회 */
        List<String> brdPrdIds = productDspDbMapper.getNftfBrdProductIdList(brdSchdId);
        ProductSummarySVO brdNftfProductSvo = new ProductSummarySVO();
        brdNftfProductSvo.setPrdIds(brdPrdIds);
        brdNftfProductSvo.setOrderBy("PRDIDS"); // prdIds 순서대로 정렬
        List<ProductSummaryRVO> brdPrdList = productService.getProductSummaryListUseLimit(brdNftfProductSvo, commCodeRVO.get(0).getUsrDfnt1Val());

        if(CollectionUtils.isNotEmpty(brdPrdList)) {
            for(ProductSummaryRVO brdProdRvo: brdPrdList) {
                productList.add(brdProdRvo);
            }
        }
        
		return productList;
	}
	
	@Override
	public String getOnAirToolTip(TvshoppingScheduleSVO svo) {
		String toolTip = "";
		
		List<TvshoppingScheduleWithProductRVO> scheduleList = dspDbMapper.selectTvShoppingScheduleListForActionBar(svo);
		
		if(CollectionUtils.isNotEmpty(scheduleList)) {
			ProductSummarySVO productSvo = new ProductSummarySVO();
	        productSvo.setBrdSchdId(scheduleList.get(0).getBrdSchdId());
	        productSvo.setOrderBy("TVSHOP");
	        
	        List<ProductSummaryRVO> productList = productService.getProductSummaryList(productSvo);
	        if(CollectionUtils.isNotEmpty(productList)) {
		        if(productList.get(0).getOnAirSlYn().equals("Y")) {
		        	toolTip = "오직! 방송 중에만 구매할 수 있어요";
		        } else {
		        	toolTip = "지금 방송 중 상품보기";
		        }
	        }
		}
		return toolTip;
	}
	
	/**
	 * java.util.Date -> java.time.LocalDateTime
	 * 
	 * @author removealot
	 * @since 2019. 1. 11.
	 * @param dateToConvert 변경할 날짜
	 * @return
	 */
	private static LocalDateTime convertToLocalDateTimeViaInstant(Date dateToConvert) {
		if (dateToConvert == null) {
			return null;
		}
		return dateToConvert.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
	}

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     *
     * @see com.kth.nkshop.emtc.dsp.api.service.BroadcastScheduleService#getScheduleTvShoppingScheduleList(com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO)
     */
    @Override
    public List<TvshoppingScheduleWithProductRVO> getScheduleTvShoppingScheduleList(TvshoppingScheduleSVO svo) {
        List<TvshoppingScheduleWithProductRVO> scheduleList = dspDbMapper.selectTvShoppingScheduleList(svo);

        String cstId = svo.getCstId();
        String sessionCstClsfCd = svo.getSessionCstClsfCd();
        String gradeExpoMmrClsfCd = GradeExpoMmrClsfCdEnum.toEnum(svo.getCstGdTpCd(), svo.getSessionCstClsfCd()).getCode();

    	LocalDateTime now = LocalDateTime.now();

        List<String> allBrdSchdIds = scheduleList.stream()
                .map(TvshoppingScheduleWithProductRVO::getBrdSchdId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 숏폼 리스트 조회
        List<RvwProductRVO> shortFormList = dspDbMapper.selectScheduleShorFormVodList(allBrdSchdIds);

        // BRD_SCHD_ID 별로 그룹핑
        Map<String, List<RvwProductRVO>> shortFormMap = shortFormList.stream()
                .collect(Collectors.groupingBy(RvwProductRVO::getBrdSchdId));

        List<ProductSummaryRVO> productAllList = getProductSummaryRVOS(null, "TVSHOP", cstId, sessionCstClsfCd, gradeExpoMmrClsfCd, allBrdSchdIds);
        List<ProductSummaryRVO> allBrdPrdList = getProductSummaryRVOS("nftfBrdProduct", "NFTFPRODUCT", cstId, sessionCstClsfCd, gradeExpoMmrClsfCd, allBrdSchdIds);
        List<ProductSummaryRVO> allPrdList = getProductSummaryRVOS("brdSchIdByNftfProduct", "NFTFPRODUCT", cstId, sessionCstClsfCd, gradeExpoMmrClsfCd, allBrdSchdIds);

        Map<String, List<ProductSummaryRVO>> allProductMap = productAllList.stream()
                .collect(Collectors.groupingBy(ProductSummaryRVO::getBrdSchdId));

        Map<String, List<ProductSummaryRVO>> allBrdPrdMap = allBrdPrdList.stream()
                .collect(Collectors.groupingBy(ProductSummaryRVO::getBrdSchdId));

        Map<String, List<ProductSummaryRVO>> allPrdMap = allPrdList.stream()
                .collect(Collectors.groupingBy(ProductSummaryRVO::getBrdSchdId));

        for(TvshoppingScheduleWithProductRVO schedule : scheduleList) {

            List<ProductSummaryRVO> productList = allProductMap.get(schedule.getBrdSchdId());

            if(CollectionUtils.isNotEmpty(productList)) {
                for(int i = 0; i < productList.size(); i++) {
                	LocalDateTime saleBeginTime = convertToLocalDateTimeViaInstant(productList.get(i).getSlBgnDtm());
                	LocalDateTime saleCloseTime = convertToLocalDateTimeViaInstant(productList.get(i).getSlClDtm());
            		// 판매종료시간이 null이면 9999-12-31 23:59로 간주한다.
            		if (saleCloseTime == null) {
            			saleCloseTime = LocalDateTime.of(9999, 12, 31, 23, 59);
            		}
            		// 판매시작시간이 null이거나 판매시간이 아니면(현재 시각이 판매시작시간 전 이거나 판매종료시간 후 이면)
            		if (saleBeginTime == null || now.isBefore(saleBeginTime) || now.isAfter(saleCloseTime)) {
            			productList.get(i).setSlClYn("Y");
            		}

            		/* KSHOPSR-16492 mobVodUrlAddr을 vodUrlAddr로 변경 */
                    // clientMediaType 제거 항시 추가
                    productList.get(i).setMobVodUrlAddr(schedule.getVodUrlAddr());
                }
            }

            /* 함께 방송하는 상품에 추가되는 연관상품 조회 */
            List<ProductSummaryRVO> brdPrdList = allBrdPrdMap.get(schedule.getBrdSchdId());

            if(CollectionUtils.isNotEmpty(brdPrdList)) {
                for(ProductSummaryRVO brdProdRvo: brdPrdList) {
                    if(this.checkProductBroadcast(brdProdRvo)) {
                    	productList.add(brdProdRvo);
                    }
                }
            }

            /* 함께 구매하면 좋은 상품 조회 */
            List<ProductSummaryRVO> prdList = allPrdMap.get(schedule.getBrdSchdId());

            List<ProductSummaryRVO> nftfPrdList = new ArrayList<ProductSummaryRVO>();
            // 판매중단 제외 처리
            if (prdList != null && prdList.size() > 0) {
                for(ProductSummaryRVO prdRvo : prdList) {
                	if(this.checkProductBroadcast(prdRvo)) {
                        nftfPrdList.add(prdRvo);
                    }
                }
            }

            // 2020-06-22 BroadcastMgmt에 추가됐던 내용 반영
            // 방송 중 구매 30분 후를 위한 변수 추가(2020_06_22)
            // KSHOPSR-11806 방송중판매상품 판매가능 여부 방송종료 +1시간 기준으로 변경
            Calendar cal = Calendar.getInstance();
            cal.setTime(schedule.getBrdClDtm());
            cal.add(Calendar.MINUTE, 60);
            int stateSel = CommonUtil.checkDateInt(schedule.getBrdBgnDtm(), cal.getTime());
            schedule.setStateSel(stateSel);
            if(stateSel == 0) {
                schedule.setBrdingSel(true);
            }else {
                schedule.setBrdingSel(false);
            }

            schedule.setProductList(productList);
            schedule.setNftfProductList(nftfPrdList);
            // 숏폼 리스트 설정
            schedule.setVodProductList(shortFormMap.getOrDefault(schedule.getBrdSchdId(), new ArrayList<>()));
            // 방송타입추가
            schedule.setBrdChannelType("tv");
       }

        return scheduleList;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.BroadcastScheduleService#getScheduleTvPlusScheduleList(com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvPlusScheduleSVO)
     */
    @Override
    public List<TvPlusScheduleWithProductRVO> getScheduleTvPlusScheduleList(@Valid TvPlusScheduleSVO svo) {
        List<TvPlusScheduleWithProductRVO> scheduleList = dspDbMapper.selectTvPlusScheduleList(svo);

        LocalDateTime now = LocalDateTime.now();

        List<String> allBrdSchdIds = scheduleList.stream()
                .map(TvPlusScheduleWithProductRVO::getBrdSchdId)
                .filter(Objects::nonNull)  // null 체크
                .collect(Collectors.toList());

        // 숏폼 리스트 조회
        List<RvwProductRVO> shortFormList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(allBrdSchdIds)) {
            shortFormList = dspDbMapper.selectScheduleShorFormVodList(allBrdSchdIds);
        }

        // BRD_SCHD_ID 별로 그룹핑
        Map<String, List<RvwProductRVO>> shortFormMap = shortFormList.stream()
                .collect(Collectors.groupingBy(RvwProductRVO::getBrdSchdId));

        List<ProductSummaryRVO> productAllList = getProductSummaryRVOS("plus", null, svo.getCstId(), svo.getSessionCstClsfCd(), GradeExpoMmrClsfCdEnum.toEnum(svo.getCstGdTpCd(), svo.getSessionCstClsfCd()).getCode(), allBrdSchdIds);

        Map<String, List<ProductSummaryRVO>> allProductMap = productAllList.stream()
                .collect(Collectors.groupingBy(ProductSummaryRVO::getBrdSchdId));

        for(TvPlusScheduleWithProductRVO schedule : scheduleList) {
            List<ProductSummaryRVO> productList = allProductMap.get(schedule.getBrdSchdId());

            // 숏폼 리스트 설정
            List<RvwProductRVO> scheduleShortFormList = shortFormMap.getOrDefault(
                    schedule.getBrdSchdId(),
                    new ArrayList<>()
            );
            schedule.setVodProductList(scheduleShortFormList);

            // 방송타입추가
            schedule.setBrdChannelType("tvPlus");

            // 2020-06-22 BroadcastMgmt에 추가됐던 내용 반영
            // 방송 중 구매 30분 후를 위한 변수 추가(2020_06_22)
            // KSHOPSR-11806 방송중판매상품 판매가능 여부 방송종료 +1시간 기준으로 변경
            Calendar cal = Calendar.getInstance();
            cal.setTime(schedule.getBrdClDtm());
            cal.add(Calendar.MINUTE, 60);
            int stateSel = CommonUtil.checkDateInt(schedule.getBrdBgnDtm(), cal.getTime());
            schedule.setStateSel(stateSel);
            if(stateSel == 0) {
                schedule.setBrdingSel(true);
            }else {
                schedule.setBrdingSel(false);
            }

            if(CollectionUtils.isNotEmpty(productList)) {
            	for(int i = 0; i < productList.size(); i++) {
                	LocalDateTime saleBeginTime = convertToLocalDateTimeViaInstant(productList.get(i).getSlBgnDtm());
                	LocalDateTime saleCloseTime = convertToLocalDateTimeViaInstant(productList.get(i).getSlClDtm());
            		// 판매종료시간이 null이면 9999-12-31 23:59로 간주한다.
            		if (saleCloseTime == null) {
            			saleCloseTime = LocalDateTime.of(9999, 12, 31, 23, 59);
            		}
            		// 판매시작시간이 null이거나 판매시간이 아니면(현재 시각이 판매시작시간 전 이거나 판매종료시간 후 이면)
            		if (saleBeginTime == null || now.isBefore(saleBeginTime) || now.isAfter(saleCloseTime)) {
            			productList.get(i).setSlClYn("Y");
            		}
            	}
            }
            schedule.setProductList(productList);
        }

        return scheduleList;
    }
}