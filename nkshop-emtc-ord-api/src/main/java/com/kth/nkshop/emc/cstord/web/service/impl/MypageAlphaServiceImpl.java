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
package com.kth.nkshop.emc.cstord.web.service.impl;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.validation.Valid;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.tvapp.util.DateUtil;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.cstord.web.service.MypageAlphaService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

/**
 * [class 설명]
 *
 * @author choijinu
 * @version 1.0.0
 * @see
 * 
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.21.    choijinu        최초작성
 *      </pre>
 * 
 * @since 2019.03.21.
 */
@Service("CstMypageAlphaServiceImpl")
public class MypageAlphaServiceImpl implements MypageAlphaService {

	private static final Logger LOG = LoggerFactory.getLogger(MypageAlphaServiceImpl.class);

	@Autowired
	private RestUtil restUtil;

	/* Api 호출 URL */
	@Value("${api.custord.url}")
	private String ordApiUrl;
	
	@Value("${api.dsp.url}")
    private String dspApiUrl;

	private final ObjectMapper objectMapper = new ObjectMapper();

	/**
     * 적립금 합계 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getSummaryAlphaPoint(com.kth.nkshop.emtc.domain.cst.mypage.alpha.AlphaPointSummarySVO)
     */
    @Override
    public AlphaPointSummaryRVO getSummaryAlphaPoint(AlphaPointSummarySVO alphaPointSummarySVO) throws RestException {

    	AlphaPointSummaryRVO     rvo     = new AlphaPointSummaryRVO();

        try {
            @SuppressWarnings("unchecked")
            RestResponse<AlphaPointSummaryRVO> restResponse = ((ResponseEntity<RestResponse<AlphaPointSummaryRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/alpha/getSummaryAlphaPoint", alphaPointSummarySVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), AlphaPointSummaryRVO.class);
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return rvo;
    }
	
	/**
     * 알파포인트 전환/사용/소멸예정 내역조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getAlphaPointList(com.kth.nkshop.emtc.domain.cst.mypage.alpha.AlphaPointSVO)
     */
    @Override
    public RestResponse<PagingVO<AlphaPointRVO>> getAlphaPointList(AlphaPointSVO alphaPointSVO) throws RestException {

        if (StringUtils.isEmpty(alphaPointSVO.getCstId())) {
        	alphaPointSVO.setCstId(SessionUtil.getCstId());
        }

        try {
            @SuppressWarnings("unchecked")
            RestResponse<PagingVO<AlphaPointRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<AlphaPointRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/alpha/getAlphaPointList", alphaPointSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                return restResponse;
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return new RestResponse<PagingVO<AlphaPointRVO>>();
    }

	@Override
	public AlphaPointInfoRVO getAlphaPointDetail(AlphaPointInfoSVO svo) throws ViewException {
		AlphaPointInfoRVO rvo = null;
		
		try {
			RestResponse<AlphaPointInfoRVO> restResponse = ((ResponseEntity<RestResponse<AlphaPointInfoRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/alpha/getAlphaPointDetail", svo, RestResponse.class,restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<AlphaPointInfoRVO>() {});
			}
		} catch (ResourceAccessException e) {
			if (e.getCause() instanceof ViewException) {
				throw (ViewException) e.getCause();
			} else {
				throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
			}
		} catch (Exception e) {
			throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}
		
		return rvo;
	}
	
	@Cacheable(value = "getEmBnrInfo", key = "#codeVo.getCodeGrpId()", cacheManager="ehcacheManager")
	@Override
	public List<CommCodeVO> getEmBnrInfo(CommCodeVO codeVo) throws ViewException {
		
		List<CommCodeVO> codeList = null;
		try {
			@SuppressWarnings("unchecked")
			RestResponse<List<CommCodeVO>> restResponse = ((ResponseEntity<RestResponse<List<CommCodeVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/code/getBOCode", codeVo, RestResponse.class, restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				codeList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CommCodeVO>>() {});
		 	} else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
		 		return codeList;
		 	} else {
		 		throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "임직원 전용 배너 코드 조회가 실패되었습니다.");
		 	}
		} catch (Exception e) {
			throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}
	        
		return codeList;
	}
}
