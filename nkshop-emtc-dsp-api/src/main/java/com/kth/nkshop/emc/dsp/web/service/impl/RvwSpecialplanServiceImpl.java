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

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.dsp.web.service.RvwSpecialplanService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.*;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.text.NumberFormat;
import java.util.List;

/**
 * 리뷰기획전 Service
 *
 * @author minsung.lee
 * @since 2024. 7. 28.
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2024. 7. 28.   minsung.lee  최초 생성
 * </pre>
 */
@Service("DspRvwSpecialplanServiceImpl")
public class RvwSpecialplanServiceImpl implements RvwSpecialplanService {
	private static final Logger LOG = LoggerFactory.getLogger(RvwSpecialplanServiceImpl.class);

	@Autowired
	private MessageSource messageSource;

	@Autowired
	private RestUtil restUtil;

    @Value("${api.dsp.url}")
    private String dspApiUrl;

    @Value("${api.custord.url}")
    private String custordApiUrl;

    @Autowired
	private DspData dspData;

    private static final ObjectMapper objectMapper = new ObjectMapper()
            .setSerializationInclusion(Include.NON_NULL).configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    /**
     * 리뷰기획전 상세 조회
     *
     * @author minsung.lee
     * @since 2024. 7. 29.
     * @param RvwSpecialplanSVO spdpId, expoMdaTpCd, expoMmrClsfCd
     * @return RvwSpecialplanRVO
     * @throws
     */
    @Override
    public RestResponse<RvwSpecialplanRVO> getRvwSpecialplanDetail(RvwSpecialplanSVO svo) {
        RestResponse<RvwSpecialplanRVO> restResp = new RestResponse<RvwSpecialplanRVO>();
        RvwSpecialplanRVO data = dspData.getRvwSpecialplanDetail(svo);
        if (data != null) {
            restResp.setData(data);
            restResp.setResult(HttpStatus.OK, messageSource);
        }
        return restResp;
    }

    /**
     * 리뷰기획전 인기방송 조회
     *
     * @author minsung.lee
     * @since 2024. 7. 29.
     * @param RvwSpecialplanSVO spdpId, expoMmrClsfCd, replayExpoCont
     * @return List<RvwProductRVO>
     * @throws
     */
    @Override
    public RestResponse<List<RvwProductRVO>> getPgmVodList(RvwSpecialplanSVO svo) {
        RestResponse<List<RvwProductRVO>> restResp = new RestResponse<List<RvwProductRVO>>();
        List<RvwProductRVO> data = dspData.getPgmVodList(svo);
        if (data != null) {
            restResp.setData(data);
            restResp.setResult(HttpStatus.OK, messageSource);
        }
        return restResp;
    }

    /**
     * 편성 정보 목록 조회
     *
     * @author minsung.lee
     * @since 2024. 7. 29.
     * @param RvwSpecialplanSVO spdpId, type, replayExpoCont
     * @return List<RvwPgmRVO>
     * @throws
     */
    @Override
    public RestResponse<List<RvwPgmRVO>> getPgmList(RvwSpecialplanSVO svo) {
        RestResponse<List<RvwPgmRVO>> restResp = new RestResponse<List<RvwPgmRVO>>();
        List<RvwPgmRVO> data = dspData.getPgmList(svo);
        if (data != null) {
            restResp.setData(data);
            restResp.setResult(HttpStatus.OK, messageSource);
        }
        return restResp;
    }

    /**
     * 편성 상품 목록 조회
     *
     * @author minsung.lee
     * @since 2024. 7. 29.
     * @param RvwSpecialplanSVO brdSchdId, expoMmrClsfCd
     * @return List<RvwProductRVO>
     * @throws
     */
    @Override
    public RestResponse<List<RvwProductRVO>> getPgmProductList(RvwSpecialplanSVO svo) {
        RestResponse<List<RvwProductRVO>> restResp = new RestResponse<List<RvwProductRVO>>();
        List<RvwProductRVO> data = dspData.getPgmProductList(svo);
        if (data != null) {
            restResp.setData(data);
            restResp.setResult(HttpStatus.OK, messageSource);
        }
        return restResp;
    }

    /**
     * 리뷰 목록 조회
     *
     * @author minsung.lee
     * @since 2024. 7. 29.
     * @param RvwSpecialplanSVO
     * @return PagingVO<RvwSpecialplanCmntRVO>
     * @throws
     */
    @Override
    public RestResponse<PagingVO<RvwSpecialplanCmntRVO>> getRvwCmntList(RvwSpecialplanCmntSVO svo) {
        RestResponse<PagingVO<RvwSpecialplanCmntRVO>> restResp = null;
        try {
            restResp = (RestResponse<PagingVO<RvwSpecialplanCmntRVO>>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/rvwspecialplan/getRvwCmntList", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch (Exception e) {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
        return restResp;
    }

    /**
     * 리뷰 등록
     *
     * @author minsung.lee
     * @since 2024. 7. 29.
     * @param RvwSpecialplanCmntSVO
     * @return RestResponse
     * @throws
     */
    @Override
    public RestResponse<RvwPromotionRVO> regRvwCmnt(RvwSpecialplanCmntSVO svo) throws RestException {
        try {
            // 리뷰 등록
            RestResponse<RvwPromotionRVO> restResponse = ((ResponseEntity<RestResponse<RvwPromotionRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/rvwspecialplan/regPgmRvw", svo, RestResponse.class, restUtil.getHeader())).getBody();
            
            try {
                if("N".equals(svo.getRplyYn()) && restResponse.getResultCode().equals(HttpStatus.OK.toString())) {
                    RvwPromotionRVO rvwPromotionRVO = objectMapper.convertValue(restResponse.getData(), RvwPromotionRVO.class);
    
                    if(rvwPromotionRVO != null && StringUtil.isNotEmpty(rvwPromotionRVO.getIntgEventId())) {
                        if (CodeConstants.BHVR_TP_DTL_CD_34.equals(rvwPromotionRVO.getBhvrTpDtlCd())) {
                            if ("50".equals(rvwPromotionRVO.getOfrClsClsfCd())) { // 쿠폰 즉시 지급
                                ProvideCouponSVO promotionSVO = new ProvideCouponSVO();
                                promotionSVO.setIntgEventId(rvwPromotionRVO.getIntgEventId());
                                promotionSVO.setCpnId(rvwPromotionRVO.getCpnId());
                                promotionSVO.setIseCstId(svo.getUsrId());
                                promotionSVO.setEmYn(SessionUtil.getEmYn());
                                promotionSVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());
                                CommonUtil.setSystemId(promotionSVO);
    
                                RestResponse<?> promotionResp = (RestResponse<?>) restUtil.sendPOSTRestFul(custordApiUrl + "/promotion/provideCoupon", promotionSVO, RestResponse.class, restUtil.getHeader()).getBody();
    
                                if (promotionResp.getResultCode().equals(HttpStatus.OK.toString())) {
                                    String resultMsg = "쿠폰이 발급되었습니다.";
                                    String ofrAmt = NumberFormat.getInstance().format(rvwPromotionRVO.getOfrAmt());
                                    if("1".equals(rvwPromotionRVO.getFeeRtAmntTpCd())) {
                                        rvwPromotionRVO.setOfrNm(ofrAmt + "원");
                                    } else {
                                        rvwPromotionRVO.setOfrNm(ofrAmt + "%");
                                    }
                                    rvwPromotionRVO.setOfrYn("Y");

                                    restResponse.setData(rvwPromotionRVO);
                                    restResponse.setResult(HttpStatus.OK, resultMsg);
                                } else {
                                    LOG.info("regRvwCmnt : {}, {}, {}", rvwPromotionRVO.getIntgEventId(), promotionResp.getResultCode(), promotionResp.getResultMessage());
                                }
    
                            } else if ("20".equals(rvwPromotionRVO.getOfrClsClsfCd())) { // 적립금 즉시 지급
                                ProvidePointSVO promotionSVO = new ProvidePointSVO();
                                promotionSVO.setIntgEventId(rvwPromotionRVO.getIntgEventId());
                                promotionSVO.setIseCstId(svo.getUsrId());
                                promotionSVO.setEmYn(SessionUtil.getEmYn());
                                promotionSVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());
                                CommonUtil.setSystemId(promotionSVO);
    
                                RestResponse<?> promotionResp = (RestResponse<?>) restUtil.sendPOSTRestFul(custordApiUrl + "/promotion/providePoint", promotionSVO, RestResponse.class, restUtil.getHeader()).getBody();

                                if (promotionResp.getResultCode().equals(HttpStatus.OK.toString())) {
                                    String resultMsg = "적립금이 지급되었습니다.";
                                    String ofrAmt = NumberFormat.getInstance().format(rvwPromotionRVO.getOfrAmt());
                                    rvwPromotionRVO.setOfrNm(ofrAmt + "원");
                                    rvwPromotionRVO.setOfrYn("Y");

                                    restResponse.setData(rvwPromotionRVO);
                                    restResponse.setResult(HttpStatus.OK, resultMsg);
                                } else {
                                    LOG.info("regRvwCmnt : {}, {}, {}", rvwPromotionRVO.getIntgEventId(), promotionResp.getResultCode(), promotionResp.getResultMessage());
                                }
    
                            } else if ("60".equals(rvwPromotionRVO.getOfrClsClsfCd())) { // 경품 응모
                                EntryCustomerSaveSVO promotionSVO = new EntryCustomerSaveSVO();
                                promotionSVO.setIntgEventId(rvwPromotionRVO.getIntgEventId());
                                promotionSVO.setCstId(svo.getUsrId());
                                CommonUtil.setSystemId(promotionSVO);
    
                                RestResponse<?> promotionResp = (RestResponse<?>) restUtil.sendPOSTRestFul(custordApiUrl + "/promotion/entryPromotion", promotionSVO, RestResponse.class, restUtil.getHeader()).getBody();
                                
                                if (promotionResp.getResultCode().equals(HttpStatus.OK.toString())) {
                                    rvwPromotionRVO.setOfrYn("Y");

                                    restResponse.setData(rvwPromotionRVO);
                                    restResponse.setResult(HttpStatus.OK, "이벤트 응모가 완료되었습니다.");
                                } else {
                                    LOG.info("regRvwCmnt : {}, {}, {}", rvwPromotionRVO.getIntgEventId(), promotionResp.getResultCode(), promotionResp.getResultMessage());
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                LOG.error(e.toString(), e.fillInStackTrace());
            }
            
            return restResponse;
        } catch (Exception e) {
            LOG.error(e.toString(), e.fillInStackTrace());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    /**
     * 리뷰 수정
     *
     * @author minsung.lee
     * @since 2024. 7. 29.
     * @param RvwSpecialplanCmntSVO
     * @return RestResponse
     * @throws
     */
    @Override
    public RestResponse<?> modifyRvwCmnt(RvwSpecialplanCmntSVO svo) throws RestException {
        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(dspApiUrl + "/rvwspecialplan/modifyRvwCmnt", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    /**
     * 리뷰 삭제
     *
     * @author minsung.lee
     * @since 2024. 7. 29.
     * @param RvwSpecialplanCmntSVO
     * @return RestResponse
     * @throws
     */
    @Override
    public RestResponse<?> removeRvwCmnt(RvwSpecialplanCmntSVO svo) throws RestException {
        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(dspApiUrl + "/rvwspecialplan/removeRvwCmnt", svo, RestResponse.class, restUtil.getHeader())).getBody();
            return restResponse;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    /**
	 * 리뷰기획전 추천상품 조회
	 *
	 * @author
	 * @since 2025.02.06.
	 * @param RvwSpecialplanCtntCtlSVO
	 * @return RestResponse
	 * @throws
	 */
	@Override
	public RestResponse<RvwSpecialplanCtntWithProductRVO> getRvwSpecialplanCtnt(RvwSpecialplanCtntCtlSVO svo)
			throws RestException {
		RestResponse<RvwSpecialplanCtntWithProductRVO> restResp = new RestResponse<RvwSpecialplanCtntWithProductRVO>();
		RvwSpecialplanCtntWithProductRVO data = dspData.getRvwSpecialplanCtnt(svo);
        if (data != null) {
            restResp.setData(data);
            restResp.setResult(HttpStatus.OK, messageSource);
        }
        return restResp;
	}
}
