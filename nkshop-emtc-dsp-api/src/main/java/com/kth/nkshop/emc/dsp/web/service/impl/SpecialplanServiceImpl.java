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

import java.util.List;

import com.kth.nkshop.emtc.domain.dsp.specialplan.*;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.dsp.web.service.SpecialplanService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;

/**
 * 기획전 서비스 구체화 클래스
 *
 * @author removealot
 * @since 2019. 4. 4.
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 4. 4.   removealot  최초 생성
 * </pre>
 */
@Service("DspSpecialplanServiceImpl")
public class SpecialplanServiceImpl implements SpecialplanService {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(SpecialplanServiceImpl.class);

	@Autowired
	private MessageSource messageSource;

	@Autowired
	private RestUtil restUtil;

	/** 전시 API URL */
	@Value("${api.dsp.url}")
	private String dspApiUrl;

	@Value("${api.custord.url}")
    private String ordApiUrl;
	
	@Value("${redisdb.use.dsp}")
    private boolean isRedisDBUse;
	
	@Value("${redisdb.use.afterLogin}")
    private boolean isRedisDBUseAfterLogin;
	
	// 사용하지 않는 것은 제거
	/*
	@Autowired
    private SpecialplanMgmt specialplanMgmt;
	*/

	@Autowired
	private DspData dspData;

    private static final ObjectMapper objectMapper = new ObjectMapper()
            .setSerializationInclusion(Include.NON_NULL).configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    
	/**
	 * {@inheritDoc}
	 *
	 * @author removealot
	 * @since 2019. 4. 4.
	 * @param svo
	 * @return
	 */
	@SuppressWarnings("unchecked")
	@Override
	public RestResponse<PagingVO<SpecialplanMasterWithUnitRVO>> getSpecialplanList(SpecialplanListSVO svo) {
		RestResponse<PagingVO<SpecialplanMasterWithUnitRVO>> restResp = null;
		try {
			restResp = (RestResponse<PagingVO<SpecialplanMasterWithUnitRVO>>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/specialplan/specialplanList", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		return restResp;
	}

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.SpecialplanService#getSpecialplan(com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterSVO)
     */
	@SuppressWarnings("unchecked")
    @Override
    public RestResponse<SpecialplanMasterWithTopContentsRVO> getSpecialplan(SpecialplanMasterSVO specialplanMasterSvo) {
        RestResponse<SpecialplanMasterWithTopContentsRVO> restResp = null;
        try {
            restResp = (RestResponse<SpecialplanMasterWithTopContentsRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/specialplan/specialplan", specialplanMasterSvo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
        return restResp;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.SpecialplanService#getSpecialplanDetail(com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanContentsSVO)
     */
	@SuppressWarnings("unchecked")
    @Override
    public RestResponse<SpecialplanDetailWithContentsRVO> getSpecialplanDetail(SpecialplanContentsSVO specialplanContentsSvo) {
        RestResponse<SpecialplanDetailWithContentsRVO> restResp = null;
        try {
            restResp = (RestResponse<SpecialplanDetailWithContentsRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/specialplan/getSpecialplanDetail", specialplanContentsSvo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
        return restResp;
    }

    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<SpecialplanListWithProductRVO>> getSpecialplanListWithProducts(SpecialplanListSVO specialplanListSvo) {
        // DspData 적용
        RestResponse<List<SpecialplanListWithProductRVO>> restResp = new RestResponse<List<SpecialplanListWithProductRVO>>();
        List<SpecialplanListWithProductRVO> data = dspData.getSpecialplanListWithProducts(specialplanListSvo);
        if (CollectionUtils.isNotEmpty(data)) {
            data.stream().forEach(plan -> {
                plan.setBnrMainTpcNm(StringUtil.unEscapeString(plan.getBnrMainTpcNm()));
                plan.setBnrSubTpcNm(StringUtil.unEscapeString(plan.getBnrSubTpcNm()));
                plan.setProductList(DisplayCommonPresentation.displayPrdListMediaCheck(specialplanListSvo.getExpoMdaTpCd(), plan.getProductList()));
            });
            restResp.setData(data);
            restResp.setResult(HttpStatus.OK, messageSource);
        }
        return restResp;
    }
    
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<SpecialplanListWithProductRVO>> getSpecialplanListWithProductsForBest(SpecialplanListSVO specialplanListSvo) {

        RestResponse<List<SpecialplanListWithProductRVO>> restResp = new RestResponse<List<SpecialplanListWithProductRVO>>();

        try {
            restResp = (RestResponse<List<SpecialplanListWithProductRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/specialplan/specialplanListWithProducts", specialplanListSvo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }

        return restResp;
    }

    /**
     * 기획전 상단 컨텐츠 정보 불러오기
     * @param specialplanMasterSvo
     * @return
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<SpecialplanTopContentsWithProductRVO> getSpecialplanTopContents(SpecialplanMasterSVO specialplanMasterSvo) {

        RestResponse<SpecialplanTopContentsWithProductRVO> restResp = new RestResponse<SpecialplanTopContentsWithProductRVO>();
        SpecialplanTopContentsWithProductRVO data = dspData.getSpecialplanTopContents(specialplanMasterSvo);
        if (data != null) {
            restResp.setData(data);
            restResp.setResult(HttpStatus.OK, messageSource);            
        }
        return restResp;
    }
    
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<SpecialplanDetailWithContentsRVO>> getSpecialplanContents(SpecialplanContentsSVO specialplanContentsSvo) {
    	/*
    	RestResponse<List<SpecialplanDetailWithContentsRVO>> restResp = new RestResponse<List<SpecialplanDetailWithContentsRVO>>();
    	List<SpecialplanDetailWithContentsRVO> specialplanDetailWithContentsRVOList = null;
    	
    	boolean isRedis = false;
		
		if(isRedisDBUse) {
			if(!isRedisDBUseAfterLogin) {
				if(specialplanContentsSvo.getCstId() == null || specialplanContentsSvo.getCstId().contentEquals("")) {
					isRedis = true;
				}
			}else {
				isRedis = true;
			}
		}
		
    	if(isRedis) {
        	try {
	        	specialplanDetailWithContentsRVOList = specialplanMgmt.getSpecialplanContents(specialplanContentsSvo);
        	}catch(Exception e) {
        	}
        }
    	
    	if(specialplanDetailWithContentsRVOList == null ||  specialplanDetailWithContentsRVOList.size() == 0) {
	        try {
	            restResp = (RestResponse<List<SpecialplanDetailWithContentsRVO>>) restUtil
	                    .sendPOSTRestFul(dspApiUrl + "/specialplan/getSpecialplanContents", specialplanContentsSvo, RestResponse.class, restUtil.getHeader()).getBody();
	            if(restResp.getData() != null) {
	            	objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	            	specialplanDetailWithContentsRVOList = objectMapper.convertValue(restResp.getData(), new TypeReference<List<SpecialplanDetailWithContentsRVO>>(){});
	            }
	            
	        } catch (Exception e) {
	            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
	        }
    	}else {
    		LOG.debug("Redis에서 데이터 처리:getSpecialplanTopContents");
//        	restResp.setData(specialplanDetailWithContentsRVOList);
//        	restResp.setResult(HttpStatus.OK, messageSource);
    	}
    	if(specialplanDetailWithContentsRVOList != null && specialplanDetailWithContentsRVOList.size() > 0) {
        	for(SpecialplanDetailWithContentsRVO ele : specialplanDetailWithContentsRVOList) {
    			ele.setSpdpDtlNm(StringUtil.unEscapeString(ele.getSpdpDtlNm()));
    			ele.setMdPmtPhrsNm(StringUtil.unEscapeString(ele.getMdPmtPhrsNm()));
    			ele.setProductList(DisplayCommonPresentation.displayPrdListMediaCheck(specialplanContentsSvo.getExpoMdaTpCd(), ele.getProductList()));
        	}
        	restResp.setData(specialplanDetailWithContentsRVOList);
        	restResp.setResult(HttpStatus.OK, messageSource);
    	}
        return restResp;
        */
        // DspData 적용
        RestResponse<List<SpecialplanDetailWithContentsRVO>> restResp = new RestResponse<List<SpecialplanDetailWithContentsRVO>>();
        List<SpecialplanDetailWithContentsRVO> data = dspData.getSpecialplanContents(specialplanContentsSvo);
        if (CollectionUtils.isNotEmpty(data)) {
            data.stream().forEach(planDetail -> {
                planDetail.setSpdpDtlNm(StringUtil.unEscapeString(planDetail.getSpdpDtlNm()));
                planDetail.setMdPmtPhrsNm(StringUtil.unEscapeString(planDetail.getMdPmtPhrsNm()));
                planDetail.setProductList(DisplayCommonPresentation.displayPrdListMediaCheck(specialplanContentsSvo.getExpoMdaTpCd(), planDetail.getProductList()));
            });
            restResp.setData(data);
            restResp.setResult(HttpStatus.OK, messageSource);
        }
        return restResp;
    }

    /**
     * 제휴 골드 등급 부여 처리 추가 2022-08-19 by Andrew Kim
     * @param svo
     * @return
     */
    @Override
    public RestResponse<SpecialplanBzetRVO> provideBzetGrade(SpecialplanBzetSVO svo) {
        RestResponse<SpecialplanBzetRVO> restResp = new RestResponse<SpecialplanBzetRVO>();

        try {
            restResp = (RestResponse<SpecialplanBzetRVO>) restUtil
                    .sendPOSTRestFul(ordApiUrl + "/promotion/provideBzetGrade", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }

        return restResp;
    }
    
//    @SuppressWarnings("unchecked")
//    @Override
//    public RestResponse<SpecialplanDetailWithContentsRVO> getSpecialplanContents(SpecialplanContentsSVO specialplanContentsSvo) {
//        RestResponse<SpecialplanDetailWithContentsRVO> restResp = null;
//        try {
//            restResp = (RestResponse<SpecialplanDetailWithContentsRVO>) restUtil
//                    .sendPOSTRestFul(dspApiUrl + "/specialplan/getSpecialplanContents", specialplanContentsSvo, RestResponse.class, restUtil.getHeader()).getBody();
//        } catch (Exception e) {
//            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
//        }
//        return restResp;
//    }

    /**
     * 리뷰기획전 여부 조회
     * @param svo
     * @return
     */
    @Override
    public boolean isRvwSpecialplan(String spdpId) {
        boolean isRvwSpecialplan = false;

        try {
            RestResponse<Boolean> restResp = (RestResponse<Boolean>) restUtil
                    .sendGETRestFul(dspApiUrl + "/specialplan/isRvwSpecialplan?spdpId=" + spdpId, RestResponse.class, restUtil.getHeader()).getBody();
            isRvwSpecialplan = objectMapper.convertValue(restResp.getData(), new TypeReference<Boolean>(){});
        } catch (Exception e) {
            LOG.error(e.toString(), e.fillInStackTrace());
            return false;
        }

        return isRvwSpecialplan;
    }

    /**
     * 기획전 전시 여부 조회
     * @param svo
     * @return
     */
    @Override
    public boolean isReadySpecialplan(String spdpId) {
        boolean isReadySpecialplan = false;

        try {
            RestResponse<Boolean> restResp = (RestResponse<Boolean>) restUtil
                    .sendGETRestFul(dspApiUrl + "/specialplan/isReadySpecialplan?spdpId=" + spdpId, RestResponse.class, restUtil.getHeader()).getBody();
            isReadySpecialplan = objectMapper.convertValue(restResp.getData(), new TypeReference<Boolean>(){});
        } catch (Exception e) {
            LOG.error(e.toString(), e.fillInStackTrace());
            return false;
        }

        return isReadySpecialplan;
    }
}
