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

package com.kth.nkshop.emc.dsp.web.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.datacache.web.dsp.BroadcastMgmt;
import com.kth.nkshop.emc.dsp.web.service.BroadcastService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastKth.BroadcastKthRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastKth.BroadcastKthSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvPlusScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvPlusScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkMessageRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkMessageSVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionPgmSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockSVO;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 4. 3.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 4. 3.    JoHyunChul        최초작성
 *      </pre>
 */

@Service("DspBroadcastServiceImpl")
@RequiredArgsConstructor
public class BroadcastServiceImpl implements BroadcastService {
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /** 전시 API URL */
    @Value("${api.dsp.url}")
    private String dspApiUrl;
    /** 고객주문 API URL */
    @Value("${api.custord.url}")
    private String custordApiUrl;
    
    @Value("${redisdb.use.dsp}")
    private boolean isRedisDBUse;
    
    @Value("${redisdb.use.afterLogin}")
    private boolean isRedisDBUseAfterLogin;
    
    final private RestUtil restUtil;

    final private BroadcastMgmt broadcastMgmt;
    
    @SuppressWarnings("unused")
    private static final Logger LOG = LoggerFactory.getLogger(BroadcastServiceImpl.class);

    final DspApi dspApi;
    final DspData dspData;
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.BroadcastService#getCustomerInfo(java.lang.String)
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<CustomerRVO> getCustomerInfo(String cstWebId) throws ViewException {
        RestResponse<CustomerRVO> response = null;
        try {
            response = 
                    ((ResponseEntity<RestResponse<CustomerRVO>>) restUtil.sendGETRestFul(custordApiUrl + "/customer/search/"+cstWebId, RestResponse.class, restUtil.getHeader())).getBody();
        } catch(Exception e) {
            throw new ViewException(e.getMessage());
        }
        return response;
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @throws RestException 
     * @see com.kth.nkshop.emc.dsp.web.service.BroadcastService#getCustomerInfo(java.lang.String)
     */
    @SuppressWarnings("unchecked")
    @Override
    public CustomerRVO getCustomerInfoCstId(CustomerFindCstIdSVO customerSVO) {
    	CustomerRVO customerRVO = null;

    	RestResponse<CustomerRVO> response;
		try {
			response = ((ResponseEntity<RestResponse<CustomerRVO>>) restUtil.sendPOSTRestFul(custordApiUrl + "/customer/searchCustomerByCstId", customerSVO, RestResponse.class, restUtil.getHeader())).getBody();
			if(HttpStatus.OK.toString().equals(response.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				customerRVO = objectMapper.convertValue(response.getData(), new TypeReference<CustomerRVO>() {});
			}
		} catch (RestException e) {
			LOG.warn(e.getMessage(), e);
		}

        return customerRVO;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.BroadcastService#getTvshoppingScheduleList(com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public PagingVO<TvshoppingScheduleWithProductRVO> getTvshoppingScheduleList(TvshoppingScheduleSVO tvshoppingScheduleSVO) throws ViewException {

        PagingVO<TvshoppingScheduleWithProductRVO> tvshoppingScheduleWithProductRVOList = null;

        try {
            tvshoppingScheduleWithProductRVOList = dspApi.getTvShoppingSchedulePagedList("1", tvshoppingScheduleSVO.getSearchDate(), tvshoppingScheduleSVO.getSessionCstClsfCd(), tvshoppingScheduleSVO.getClientMediaType());
        } catch (RestException e) {
            LOG.error("편성 정보 불러 오는 중 오류", e);
            throw new ViewException(e.getMessage());
        }

        return tvshoppingScheduleWithProductRVOList;
        /*
        PagingVO<TvshoppingScheduleWithProductRVO> tvshoppingScheduleList = null;
        PagingVO<TvshoppingScheduleWithProductRVO> pagingVo = null;
        boolean isRedis = false;
		
		if(isRedisDBUse) {
			if(!isRedisDBUseAfterLogin) {
				if(tvshoppingScheduleSVO.getCstId() == null || tvshoppingScheduleSVO.getCstId().contentEquals("")) {
					isRedis = true;
				}
			}else {
				isRedis = true;
			}
		}
		
        if(isRedis) {
    		try {
    			tvshoppingScheduleWithProductRVOList = broadcastMgmt.getBroadcastTvshoppingList(tvshoppingScheduleSVO);
    		}catch(Exception e) {
    		}
        }
        
        if(tvshoppingScheduleWithProductRVOList != null && tvshoppingScheduleWithProductRVOList.size() != 0) {
        	pagingVo = new PagingVO<>(tvshoppingScheduleSVO, tvshoppingScheduleWithProductRVOList.size());
        	pagingVo.setList(tvshoppingScheduleWithProductRVOList);
        	tvshoppingScheduleList = new PagingVO<>(tvshoppingScheduleSVO, pagingVo.getTotalCnt());
        	tvshoppingScheduleList.setList(pagingVo.getList());
        	return tvshoppingScheduleList;
        }
        
        try {
            RestResponse<PagingVO<TvshoppingScheduleWithProductRVO>> response = 
                    ((ResponseEntity<RestResponse<PagingVO<TvshoppingScheduleWithProductRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastSchedule/getTvShoppingSchedulePagingList", tvshoppingScheduleSVO, RestResponse.class, restUtil.getHeader())).getBody();
            
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                pagingVo = objectMapper.convertValue(response.getData(), new TypeReference<PagingVO<TvshoppingScheduleWithProductRVO>>() {});
                
                tvshoppingScheduleList = new PagingVO<>(tvshoppingScheduleSVO, pagingVo.getTotalCnt());
                tvshoppingScheduleList.setList(pagingVo.getList());
            }
            
        } catch(Exception e) {
            throw new ViewException(e.getMessage());
        }
        return tvshoppingScheduleList;

         */
    }

    @SuppressWarnings("unchecked")
    @Override
    public PagingVO<TvPlusScheduleWithProductRVO> getTvPlusScheduleList(TvPlusScheduleSVO svo) throws ViewException {
        PagingVO<TvPlusScheduleWithProductRVO> tvPlusScheduleList = null;
        try {
            RestResponse<PagingVO<TvPlusScheduleWithProductRVO>> response = 
                    ((ResponseEntity<RestResponse<PagingVO<TvPlusScheduleWithProductRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastSchedule/getTvPlusSchedulePagingList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                PagingVO<TvPlusScheduleWithProductRVO> pagingVo = 
                        objectMapper.convertValue(response.getData(), new TypeReference<PagingVO<TvPlusScheduleWithProductRVO>>() {});
                tvPlusScheduleList = new PagingVO<>(svo, pagingVo.getTotalCnt());
                tvPlusScheduleList.setList(pagingVo.getList());
            }
        } catch(Exception e) {
            throw new ViewException(e.getMessage());
        }
        return tvPlusScheduleList;
    }

	@Override
	@SuppressWarnings("unchecked")
        public TvshoppingScheduleWithProductRVO getCurrentBroadcastProduct(TvshoppingScheduleSVO tvshoppingScheduleSVO) {

        try {
            return dspData.getCurrentBroadcastProduct(tvshoppingScheduleSVO);
        } catch (RestException e) {
            LOG.error("현재 방송 상품 조회 중 오류", e);
        }
        return null;

        /*
		tvshoppingScheduleSVO.setMode("now");

        TvshoppingScheduleWithProductRVO tvshoppingScheduleWithProductRVO = null;//new TvshoppingScheduleWithProductRVO();

		boolean isRedis = false;
		
		if(isRedisDBUse) {
			if(!isRedisDBUseAfterLogin) {
				if(tvshoppingScheduleSVO.getCstId() == null || tvshoppingScheduleSVO.getCstId().contentEquals("")) {
					isRedis = true;
				}
			}else {
				isRedis = true;
			}
		}
		
		if(isRedis) {
			try {
				tvshoppingScheduleWithProductRVO = broadcastMgmt.getBroadcastTvshoppingCurrent(tvshoppingScheduleSVO);
			}catch(Exception e) {
			}
		}

		if(tvshoppingScheduleWithProductRVO == null || tvshoppingScheduleWithProductRVO.getBrdSchdId() == null || tvshoppingScheduleWithProductRVO.getBrdSchdId().contentEquals("")) {
			try {
                RestResponse<TvshoppingScheduleWithProductRVO> response = new RestResponse<TvshoppingScheduleWithProductRVO>();
				response = ((ResponseEntity<RestResponse<TvshoppingScheduleWithProductRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastSchedule/getCurrentTvShoppingSchedule", tvshoppingScheduleSVO, RestResponse.class, restUtil.getHeader())).getBody();
				tvshoppingScheduleWithProductRVO = objectMapper.convertValue(response.getData(), new TypeReference<TvshoppingScheduleWithProductRVO>() {});
			} catch (RestException e) {
			}
		}

		return tvshoppingScheduleWithProductRVO;
         */
	}

	@Override
	@SuppressWarnings("unchecked")
        public TvshoppingScheduleWithProductRVO getCurrentBroadcastInfo(TvshoppingScheduleSVO tvshoppingScheduleSVO) {
        try {
            return dspData.getCurrentBroadcastInfo(tvshoppingScheduleSVO);
        } catch (RestException e) {
            LOG.error("현재 방송 정보 조회 중 오류", e);
        }
        return null;
	}
	
	@Override
    @SuppressWarnings("unchecked")
    public TvshoppingScheduleWithProductRVO getCertainCurrentBroadcastProduct(TvshoppingScheduleSVO tvshoppingScheduleSVO) {

        try {
            return dspData.getCurrentBroadcastProduct(tvshoppingScheduleSVO);
        } catch (RestException e) {
            LOG.error("현재 방송 상품 조회 중 오류", e);
        }
        return null;

        /*
        tvshoppingScheduleSVO.setMode("now");

        RestResponse<TvshoppingScheduleWithProductRVO> response = new RestResponse<TvshoppingScheduleWithProductRVO>();
        TvshoppingScheduleWithProductRVO tvshoppingScheduleWithProductRVO = null;//new TvshoppingScheduleWithProductRVO();

        boolean isRedis = false;
        
        if(isRedisDBUse) {
            if(!isRedisDBUseAfterLogin) {
                if(tvshoppingScheduleSVO.getCstId() == null || tvshoppingScheduleSVO.getCstId().contentEquals("")) {
                    isRedis = true;
                }
            }else {
                isRedis = true;
            }
        }
        
        if(isRedis) {
            try {
                tvshoppingScheduleWithProductRVO = broadcastMgmt.getBroadcastTvshoppingCurrent(tvshoppingScheduleSVO);
            }catch(Exception e) {
            }
        }

        if(tvshoppingScheduleWithProductRVO == null || tvshoppingScheduleWithProductRVO.getBrdSchdId() == null || tvshoppingScheduleWithProductRVO.getBrdSchdId().contentEquals("")) {
            try {
                response = ((ResponseEntity<RestResponse<TvshoppingScheduleWithProductRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastSchedule/getCertainCurrentTvShoppingSchedule", tvshoppingScheduleSVO, RestResponse.class, restUtil.getHeader())).getBody();
                tvshoppingScheduleWithProductRVO = objectMapper.convertValue(response.getData(), new TypeReference<TvshoppingScheduleWithProductRVO>() {});
            } catch (RestException e) {
            }
        }

        return tvshoppingScheduleWithProductRVO;

         */
    }
	
	@Override
	@SuppressWarnings("unchecked")
	public TvshoppingScheduleWithProductRVO getNextBroadcastProduct(TvshoppingScheduleSVO svo) {
		svo.setMode("next");
		RestResponse<TvshoppingScheduleWithProductRVO> response = new RestResponse<TvshoppingScheduleWithProductRVO>();
		TvshoppingScheduleWithProductRVO tvshoppingScheduleWithProductRVO = new TvshoppingScheduleWithProductRVO();
		try {
			response = ((ResponseEntity<RestResponse<TvshoppingScheduleWithProductRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastSchedule/getCurrentTvShoppingSchedule", svo, RestResponse.class, restUtil.getHeader())).getBody();
			tvshoppingScheduleWithProductRVO = objectMapper.convertValue(response.getData(), new TypeReference<TvshoppingScheduleWithProductRVO>() {});
		} catch (RestException e) {
			LOG.warn(e.getMessage(), e);
		}

		return tvshoppingScheduleWithProductRVO;
	}
	
	@Override
	@SuppressWarnings("unchecked")
	public TvPlusScheduleWithProductRVO getCurrentTvPlusProduct(TvPlusScheduleSVO svo) {
		svo.setMode("now");
		RestResponse<TvPlusScheduleWithProductRVO> response = new RestResponse<TvPlusScheduleWithProductRVO>();
		TvPlusScheduleWithProductRVO tvPlusScheduleWithProductRVO = new TvPlusScheduleWithProductRVO();
		try {
			response = ((ResponseEntity<RestResponse<TvPlusScheduleWithProductRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastSchedule/getCurrentTvPlusSchedule", svo, RestResponse.class, restUtil.getHeader())).getBody();
			tvPlusScheduleWithProductRVO = objectMapper.convertValue(response.getData(), new TypeReference<TvPlusScheduleWithProductRVO>() {});
		} catch (RestException e) {
			LOG.warn(e.getMessage(), e);
		}

		return tvPlusScheduleWithProductRVO;
	}
	
	@Override
	@SuppressWarnings("unchecked")
	public TvPlusScheduleWithProductRVO getNextTvPlusProduct(TvPlusScheduleSVO svo) {
		svo.setMode("next");
		RestResponse<TvPlusScheduleWithProductRVO> response = new RestResponse<TvPlusScheduleWithProductRVO>();
		TvPlusScheduleWithProductRVO tvPlusScheduleWithProductRVO = new TvPlusScheduleWithProductRVO();
		try {
			response = ((ResponseEntity<RestResponse<TvPlusScheduleWithProductRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastSchedule/getCurrentTvPlusSchedule", svo, RestResponse.class, restUtil.getHeader())).getBody();
			tvPlusScheduleWithProductRVO = objectMapper.convertValue(response.getData(), new TypeReference<TvPlusScheduleWithProductRVO>() {});
		} catch (RestException e) {
			LOG.warn(e.getMessage(), e);
		}

		return tvPlusScheduleWithProductRVO;
	}

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.BroadcastService#getBroadcastNtfcDetail(com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationDetailSVO)
     */
    @Override
    @SuppressWarnings("unchecked")
    public RestResponse<BroadcastNotificationRVO> getBroadcastNtfcDetail(BroadcastNotificationDetailSVO detailSvo) throws ViewException {
        RestResponse<BroadcastNotificationRVO> response = null;
        try {
            response = 
                    ((ResponseEntity<RestResponse<BroadcastNotificationRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastNotification/searchBroadcastNtfcDetail", detailSvo, RestResponse.class, restUtil.getHeader())).getBody();
        } catch(Exception e) {
            throw new ViewException(e.getMessage());
        }
        return response;
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.BroadcastService#getTvshoppingScheduleList(com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public PagingVO<TvshoppingScheduleWithProductRVO> getTvshoppingScheduleListForActionBar(TvshoppingScheduleSVO tvshoppingScheduleSVO) throws ViewException {
        PagingVO<TvshoppingScheduleWithProductRVO> tvshoppingScheduleList = null;
        PagingVO<TvshoppingScheduleWithProductRVO> pagingVo = null;
        long curTime = System.currentTimeMillis();
        
        try {
        	pagingVo = dspApi.getTvshoppingScheduleListForActionBar(tvshoppingScheduleSVO);
            if (!pagingVo.isEmpty()) {
                
                if(!CollectionUtils.isEmpty(pagingVo.getList())) {
                	List<TvshoppingScheduleWithProductRVO> schList = pagingVo.getList();
                	int index = 0;
                	for(TvshoppingScheduleWithProductRVO sch : schList) {
                		index++;
                		if(index == 1) {
                			//TvshoppingScheduleWithProductRVO sch = pagingVo.getList().get(0);
                        	if (sch.getBrdClDtm().getTime() < curTime) {            // 이전
                                sch.setState(-1);
                            } else if (sch.getBrdBgnDtm().getTime() > curTime) {    // 이후
                                sch.setState(1);
                            } else {                                                // 현재
                                sch.setState(0);
                            }
                            // stateSel 설정
                            sch.setStateSel(sch.getBrdBgnDtm().getTime() <= curTime && curTime < sch.getBrdClDtm().getTime() + 3600000 ? 0 : sch.getState());
                            // brdingSel 설정
                            sch.setBrdingSel(sch.getStateSel() == 0);
                            // onair 설정
                            sch.setOnair(sch.getState() == 0);
                		}
                		
//                		List<ProductSummaryRVO> productList = sch.getProductList();
//                    	if(!CollectionUtils.isEmpty(productList)) {
//                    		for(ProductSummaryRVO product : productList) {
//                    		    // 수량 체크(화면에서 이미지 변경 조건)
//                    		    product.setStockQty(getStockQty(product.getDpPrdId()));
//                    		}
//                    	}
                	}
                	
                }
                
                tvshoppingScheduleList = new PagingVO<>(tvshoppingScheduleSVO, pagingVo.getTotalCnt());
                tvshoppingScheduleList.setList(pagingVo.getList());
            }
            
        } catch(Exception e) {
            throw new ViewException(e.getMessage());
        }
        return tvshoppingScheduleList;
    }
    
    private BigDecimal getStockQty(String prdId) {
        return getProductOrdPssQtyForActionBar(prdId, 1) > 0 ? BigDecimal.ONE : BigDecimal.ZERO;
    }
    
    private Integer getProductOrdPssQtyForActionBar(String prdId, Integer defaultValue) {
        Integer result = null;
        try {
        	result = dspApi.getProductOrdPssQty(prdId);
        } catch (Exception e) {
            LOG.warn(e.getMessage(), e);
        }
        return Optional.ofNullable(result).orElse(defaultValue);
    }
    
    @SuppressWarnings("unchecked")
	@Override
	public List<ProductSummaryRVO> onAirTvShoppingProductList(String brdSchdId) throws ViewException {
		List<ProductSummaryRVO> productList = null;
		
		try {
			RestResponse<List<ProductSummaryRVO>> response = 
                    ((ResponseEntity<RestResponse<List<ProductSummaryRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastSchedule/onAirTvShoppingProductList", brdSchdId, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                productList = objectMapper.convertValue(response.getData(), new TypeReference<List<ProductSummaryRVO>>() {});
                
                if(!CollectionUtils.isEmpty(productList)) {
                	for(ProductSummaryRVO product : productList) {                		
                		// 수량 체크(화면에서 이미지 변경 조건)
                		product.setStockQty(getStockQty(product.getDpPrdId()));
                	}
                	
                }
            }
            
        } catch(Exception e) {
            throw new ViewException(e.getMessage());
        }
		
		return productList;
	}
	
    @SuppressWarnings("unchecked")
    @Override
    public String getOnAirToolTip(TvshoppingScheduleSVO svo) {
    	String toolTip = "";
    	
    	try {
    		RestResponse<String> response = 
                    ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastSchedule/getOnAirToolTip", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                toolTip = objectMapper.convertValue(response.getData(), new TypeReference<String>() {});
            }
    	} catch (RestException e) {
            LOG.warn(e.getMessage(), e);
		}
    	
		return toolTip;
    	
    }
    
    @SuppressWarnings("unchecked")
    @Override
    public LiveTalkInfoRVO getLiveTalkInfo(LiveTalkSVO svo) {
    	LiveTalkInfoRVO rvo = new LiveTalkInfoRVO();
		
    	try {
    		RestResponse<LiveTalkInfoRVO> response = (RestResponse<LiveTalkInfoRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/liveTalk/liveTalkInfo", svo, RestResponse.class, restUtil.getHeader()).getBody();
    		if (HttpStatus.OK.toString().equals(response.getResultCode())) {
    			rvo = objectMapper.convertValue(response.getData(), LiveTalkInfoRVO.class);
            }
    	} catch (RestException e) {
            LOG.warn(e.getMessage(), e);
		}
    	
		return rvo;
    }
    
    @SuppressWarnings("unchecked")
    @Override
    public List<ProductSummaryRVO> getLiveTalkProductList(String brdSchdId) {
    	List<ProductSummaryRVO> productList = null;

    	try {
			RestResponse<List<ProductSummaryRVO>> response = 
                    ((ResponseEntity<RestResponse<List<ProductSummaryRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastSchedule/onAirTvShoppingProductList", brdSchdId, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                productList = objectMapper.convertValue(response.getData(), new TypeReference<List<ProductSummaryRVO>>() {});
                
                if(!CollectionUtils.isEmpty(productList)) {
                	for(ProductSummaryRVO product : productList) {                		
                		// 수량 체크(화면에서 이미지 변경 조건)
                		product.setStockQty(getStockQty(product.getDpPrdId()));
                	}
                	
                }
            }
            
        } catch(RestException e) {
            LOG.warn(e.getMessage(), e);
        }
		
		return productList;
    }

    @SuppressWarnings("unchecked")
    @Override
    public LiveTalkMessageRVO saveLiveTalkMessage(LiveTalkMessageSVO liveTalkMessageSVO) {
    	RestResponse<LiveTalkMessageRVO> response = new RestResponse<LiveTalkMessageRVO>();
    	LiveTalkMessageRVO liveTalkMessageRVO = new LiveTalkMessageRVO();
    	// 라이브톡 작성의 경우 프로모션 정보 저장 후 데이터 저장
		if(StringUtil.isNotEmpty(liveTalkMessageSVO.getCstId()) && StringUtil.isNotEmpty(liveTalkMessageSVO.getLivetalkMsgCnn())) {
			PromotionPgmSVO promotionSVO = new PromotionPgmSVO();
			promotionSVO.setChnlId(liveTalkMessageSVO.getChnlId());
			promotionSVO.setCstId(liveTalkMessageSVO.getCstId());
			promotionSVO.setBhvrTpDtlCd(CodeConstants.BHVR_TP_DTL_CD_35);
			CommonUtil.setSystemId(promotionSVO);
			
			try {
				RestResponse<?> restRespPromorion = (RestResponse<?>) restUtil
						.sendPOSTRestFul(custordApiUrl + "/promotion/providePgmReward", promotionSVO, RestResponse.class, restUtil.getHeader()).getBody();
			} catch (Exception e) {
				LOG.error("ERROR : " + e.toString());
			}
		}    	
    	
    	try {
    		liveTalkMessageSVO.setDelYn(CodeConstants.YN_N);
    		CommonUtil.setSystemId(liveTalkMessageSVO);
    		response = ((ResponseEntity<RestResponse<LiveTalkMessageRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/liveTalk/liveTalkMessage", liveTalkMessageSVO, RestResponse.class, restUtil.getHeader())).getBody();
    		liveTalkMessageRVO = objectMapper.convertValue(response.getData(), new TypeReference<LiveTalkMessageRVO>() {});
    	} catch (RestException e) {
            LOG.warn(e.getMessage(), e);
    	}
    	
    	return liveTalkMessageRVO;
    	
    }
    
    @Override
	public RestResponse<?> liveTalkMessage(LiveTalkMessageSVO svo) {
		RestResponse<?> restResp = null;
		// 라이브톡 채택된 경우 프로모션 정보 저장 후 데이터 저장
		if(StringUtil.isNotEmpty(svo.getMsgTypeVal()) && "selected".equals(svo.getMsgTypeVal())) {
			PromotionPgmSVO promotionSVO = new PromotionPgmSVO();
			promotionSVO.setChnlId(svo.getChnlId());
			promotionSVO.setCstId(svo.getOrgCstId());
			promotionSVO.setBhvrTpDtlCd(CodeConstants.BHVR_TP_DTL_CD_36);
			CommonUtil.setSystemId(promotionSVO);
			
			try {
				RestResponse<?> restRespPromorion = (RestResponse<?>) restUtil
						.sendPOSTRestFul(custordApiUrl + "/promotion/providePgmReward", promotionSVO, RestResponse.class, restUtil.getHeader()).getBody();
			} catch (Exception e) {
				LOG.error("ERROR : " + e.toString());
			}
		}
		
		try {
			restResp = (RestResponse<?>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/liveTalk/liveTalkMessage", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			LOG.error("ERROR : " + e.toString());
		}
		return restResp;
	}

	@Override
	public RestResponse<String> checkLiveTalkPrtcPss(LiveTalkSVO svo) {
		RestResponse<String> restResp = null;
		try {
			restResp = (RestResponse<String>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/liveTalk/checkLiveTalkPrtcPss", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			LOG.error("ERROR : " + e.toString());
		}
		return restResp;
	}
}
