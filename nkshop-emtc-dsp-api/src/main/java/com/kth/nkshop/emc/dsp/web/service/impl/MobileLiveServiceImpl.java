package com.kth.nkshop.emc.dsp.web.service.impl;

import static com.kth.nkshop.emc.dsp.web.config.XRedisConfig.*;
import static java.util.stream.Collectors.toList;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.dsp.web.service.MobileLiveService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlBrdRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlBrdSchdListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlBrdSchdSecondListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlBrdStatusRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlPrdRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlSchdInfoListRVO;
import com.kth.nkshop.emtc.domain.mobilelive.broadcast.MlWebPlayerBrdInfo;
import com.kth.nkshop.emtc.domain.mobilelive.request.MlBrdSVO;
import com.kth.nkshop.emtc.domain.mobilelive.request.MlSchdListSVO;

@Service("DspMobileLiveServiceImpl")
public class MobileLiveServiceImpl implements MobileLiveService {

	private static final Logger LOG = LoggerFactory.getLogger(MobileLiveServiceImpl.class);

	/* Api 호출 URL */
	@Value("${api.mobilelive.url}")
	private String mobileliveApiUrl;
	
	@Value("${api.custord.url}")
	private String custordApiUrl;
	
	@Value("${api.dsp.url}")
	private String dspApiUrl;

	@Autowired
	private RestUtil restUtil;
	
	private final ObjectMapper objectMapper = new ObjectMapper();

	@SuppressWarnings("unchecked")
	@Override
	@Cacheable(value="api-getBroadcastSchdList", key="'api-getBroadcastSchdList_' + #cstClsfCd + '_' + #device")
	public RestResponse<MlBrdSchdListRVO> getBroadcastSchdList(String cstClsfCd, String device) throws RestException {
		MlSchdListSVO schdSvo = new MlSchdListSVO();
		schdSvo.setClientMediaType(device);
		schdSvo.setCstClsfCd(cstClsfCd);
		
		return (RestResponse<MlBrdSchdListRVO>) restUtil.sendPOSTRestFul(mobileliveApiUrl + "/getBroadcastSchdList", schdSvo, RestResponse.class, restUtil.getHeader()).getBody();
	}

	@SuppressWarnings("unchecked")
	@Override
	@Cacheable(value="api-getBroadcastSchdSecList", key="'api-getBroadcastSchdSecList_' + #cstClsfCd + '_' + #device")
	public RestResponse<MlBrdSchdSecondListRVO> getBroadcastSchdSecList(String cstClsfCd, String device) throws RestException {
		MlSchdListSVO schdSvo = new MlSchdListSVO();
		schdSvo.setClientMediaType(device);
		schdSvo.setCstClsfCd(cstClsfCd);
		
		return (RestResponse<MlBrdSchdSecondListRVO>) restUtil.sendPOSTRestFul(mobileliveApiUrl + "/2.0/getBroadcastSchdList", schdSvo, RestResponse.class, restUtil.getHeader()).getBody();
	}

	@Cacheable(cacheManager = XREDIS_CACHE_MANAGER_TTL_1S
			, condition    = CACHE_ON_CONDITION
			, cacheNames   = KEY_ML_BROADCAST_CURRENT
			, key = "'now'")
	@Override
	@SuppressWarnings("unchecked")
	public RestResponse<MlWebPlayerBrdInfo> getWebPlayerCurrentBroadcastInfo() throws RestException {
		return (RestResponse<MlWebPlayerBrdInfo>) restUtil.sendPOSTRestFul(mobileliveApiUrl + "/webplayer/getCurrentBroadcastInfo", null, RestResponse.class, restUtil.getHeader()).getBody();
	}
	
	@SuppressWarnings("unchecked")
	@Override
	@Cacheable(value="api-getBroadcastInfo", key="'api-getBroadcastInfo_' + #cstClsfCd + '_' + #device + '_' + #brdSchdId")
	public RestResponse<MlSchdInfoListRVO> getBroadcastInfo(String cstClsfCd, String device, String brdSchdId, String cstId) throws RestException {

		MlSchdListSVO schdSvo = new MlSchdListSVO();
		schdSvo.setBrdSchdId(brdSchdId);
		schdSvo.setClientMediaType(device);
		schdSvo.setCstClsfCd(cstClsfCd);
		schdSvo.setSearchType("brdInfo");
		
		RestResponse<MlSchdInfoListRVO> restResponse = (RestResponse<MlSchdInfoListRVO>) restUtil.sendPOSTRestFul(mobileliveApiUrl + "/2.0/getBroadcastInfo", schdSvo, RestResponse.class, restUtil.getHeader()).getBody();
		MlSchdInfoListRVO mlSchdInfoList = objectMapper.convertValue(restResponse.getData(), MlSchdInfoListRVO.class);

		if(mlSchdInfoList != null) {
		    List<String> prdIdList = Optional.ofNullable(mlSchdInfoList.getPrdList()).map(Collection::stream).orElseGet(Stream::empty)
		            .map(MlPrdRVO::getPrdId)
		            .filter(Objects::nonNull)
                    .distinct()
                    .sorted()
                    .collect(toList());
		    
		    if (CollectionUtils.isNotEmpty(prdIdList)) {
	            ProductSummarySVO productSvo = new ProductSummarySVO();
	            productSvo.setCstId(cstId);
	            productSvo.setExpoMmrClsfCd(cstClsfCd);
	            productSvo.setPrdIds(prdIdList);
	            
	            RestResponse<List<ProductSummaryRVO>> restResponse2 = (RestResponse<List<ProductSummaryRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/getProductSummaryInfoList", productSvo, RestResponse.class, restUtil.getHeader()).getBody();
	            
	            List<ProductSummaryRVO> products = objectMapper.convertValue(restResponse2.getData(), new TypeReference<List<ProductSummaryRVO>>() {});
	            mlSchdInfoList.setPrdInfoList(Optional.ofNullable(products).map(Collection::stream).orElseGet(Stream::empty)
	                    .filter(Objects::nonNull)
	                    .peek(p -> DisplayCommonPresentation.dpBadgeCheck(p, 2))
	                    .collect(Collectors.toList()));
		    }
		}
		
		restResponse.setData(mlSchdInfoList);
		
		return restResponse;
	}

	@SuppressWarnings("unchecked")
	@Override
	@Cacheable(value="api-getCurrentBroadcastInfo", key="'api-getCurrentBroadcastInfo_' + #cstClsfCd + '_' + #device")
	public RestResponse<MlBrdRVO> getCurrentBroadcastInfo(String cstClsfCd, String device) throws RestException {
		MlSchdListSVO schdSvo = new MlSchdListSVO();
		schdSvo.setClientMediaType(device);
		schdSvo.setCstClsfCd(cstClsfCd);
		
		return (RestResponse<MlBrdRVO>) restUtil.sendPOSTRestFul(mobileliveApiUrl + "/getCurrentBroadcastInfo", schdSvo, RestResponse.class, restUtil.getHeader()).getBody();
	}

	@SuppressWarnings("unchecked")
	@Override
	@Cacheable(value="api-getBroadcastStatus", key="#svo.brdSchdId")
	public RestResponse<MlBrdStatusRVO> getBroadcastStatus(MlBrdSVO svo) throws RestException {
		return (RestResponse<MlBrdStatusRVO>) restUtil.sendPOSTRestFul(mobileliveApiUrl + "/getBroadcastStatus", svo, RestResponse.class, restUtil.getHeader()).getBody();
	}
	
	@SuppressWarnings("unchecked")
	@Override
//	@Cacheable(value="api-getBroadcastInfoByPrdId", key="'api-getBroadcastInfoByPrdId_' + #cstClsfCd + '_' + #device + '_' + #prdId")
	public RestResponse<MlBrdRVO> getBroadcastInfoByPrdId(String cstClsfCd, String device, String prdId) throws RestException {
		MlSchdListSVO schdSvo = new MlSchdListSVO();
		schdSvo.setPrdId(prdId);
		schdSvo.setClientMediaType(device);
		schdSvo.setCstClsfCd(cstClsfCd);
		schdSvo.setSearchType("brdInfo");
		
		RestResponse<MlBrdRVO> restResponse = (RestResponse<MlBrdRVO>) restUtil.sendPOSTRestFul(mobileliveApiUrl + "/getBroadcastInfoByPrdId", schdSvo, RestResponse.class, restUtil.getHeader()).getBody();
		
		return restResponse;
	}
}
