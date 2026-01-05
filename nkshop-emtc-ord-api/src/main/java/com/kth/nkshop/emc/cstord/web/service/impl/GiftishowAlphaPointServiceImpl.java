package com.kth.nkshop.emc.cstord.web.service.impl;

import static com.kth.nkshop.emc.cstord.web.util.ServletUtil.getOriginHeader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.cstord.web.service.GiftishowAlphaPointService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.giftishow.*;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPointRVO.GSPointVo;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPointRVO.GSPointListVo;
import com.kth.nkshop.emtc.domain.ord.order.CardCodeVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GiftishowAlphaPointServiceImpl implements GiftishowAlphaPointService {

    private static final Logger LOG = LoggerFactory.getLogger(GiftishowAlphaPointServiceImpl.class);

    @Autowired
    private RestUtil restUtil;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    /**
     * 기프티쇼 알파포인트 사용가능 포인트 조회
     * 
     * @param cstId
     * @return String
     * @exception
     */
    @Override
    public String getUsePssAlphaPnAmt(String cstId) throws RestException {

        String usePssAlphaPnAmt = "0";

        if (!StringUtils.isEmpty(cstId)) {
            RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();
            GiftiShowPointRVO rvo = new GiftiShowPointRVO();

            try {
                restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftishowpoint/pointBalance", cstId, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
                rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

                if("0000".equals(rvo.getResCode())) {
                    rvo.setSuccess(true);

                    if (rvo.getBalancePoint() != null && !rvo.getBalancePoint().isEmpty()) {
                        usePssAlphaPnAmt = rvo.getBalancePoint();
                    } else {
                        usePssAlphaPnAmt = "0";
                    }
                }

            } catch(Exception e) {

                LOG.error("알파포인트 조회 오류!! 0원 셋팅 {}",e.getMessage());
                usePssAlphaPnAmt = "0";
            }
        } else {
            LOG.error("알파포인트 조회 cstId 없음 0원 셋팅");
        }

        return usePssAlphaPnAmt;
    }

    /**
     * 소멸예정포인트(30일이내) 조회
     *
     * @param cstId
     * @return String
     * @exception
     */
    @Override
    public String getExtAlphaPnAmt(String cstId) throws RestException {

        String extAlphaPnAmt = "0";

        if (!StringUtils.isEmpty(cstId)) {
            RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();
            GiftiShowPointRVO rvo = new GiftiShowPointRVO();

            try {
                restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftishowpoint/pointExtinction", cstId, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
                rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

                if("0000".equals(rvo.getResCode())) {
                    rvo.setSuccess(true);

                    for (GSPointVo pointVo: rvo.getPointVo()) {
                        if ("1".equals(pointVo.getPointType())) {
                            extAlphaPnAmt =  pointVo.getPointValue();
                        }
                    }

//                    if (rvo.getBalancePoint() != null && !rvo.getBalancePoint().isEmpty()) {
//                        extAlphaPnAmt = rvo.getBalancePoint();
//                    } else {
//                        extAlphaPnAmt = "0";
//                    }
                } else {
                    extAlphaPnAmt = "0";
                }

            } catch(Exception e) {

                LOG.error("소멸예정포인트 조회 오류!! 0원 셋팅 {}",e.getMessage());
                extAlphaPnAmt = "0";
            }
        } else {
            LOG.error("소멸예정포인트 cstId 없음 0원 셋팅");
        }

        return extAlphaPnAmt;
    }

    /**
     * 포인트 이력 조회
     *
     * @param pointHistoryParam
     * @return List<GSPointListVo>
     * @exception
     */
    @Override
    public GiftiShowPointRVO getAlphaPnHistoryList(GiftiShowPointSVO.PointHistoryParam pointHistoryParam) throws RestException {
        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();
        GiftiShowPointRVO rvo = new GiftiShowPointRVO();

        List<GSPointListVo> alphaPnHistoryList = null;

        try {
            restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftishowpoint/pointHistory", pointHistoryParam, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

            LOG.info("GiftishowAlphaPointServiceImpl getAlphaPnHistoryList rvo : " + rvo);
            if("0000".equals(rvo.getResCode())) {
                rvo.setSuccess(true);
//                alphaPnHistoryList = rvo.getPointList();
            }
        } catch(Exception e) {
            LOG.error("포인트 이력 조회 오류!! 0원 셋팅 {}",e.getMessage());
        }

        return rvo;
    }

    /**
     * 환불 가능 포인트 목록 조회
     *
     * @param pointRefundPossibleParam
     * @return List<GSPointListVo>
     * @exception
     */
    @Override
    public List<GSPointListVo> getAlphaPnRefundPossibleList(GiftiShowPointSVO.PointRefundPossibleParam pointRefundPossibleParam) throws RestException {
        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();
        GiftiShowPointRVO rvo = new GiftiShowPointRVO();

        List<GSPointListVo> pointRefundPossibleList = null;

        try {
            restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftishowpoint/pointRefundPossible", pointRefundPossibleParam, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

            if("0000".equals(rvo.getResCode())) {
                rvo.setSuccess(true);
                pointRefundPossibleList = rvo.getPointList();
            }
        } catch(Exception e) {
            LOG.error("환불 가능 포인트 목록 조회 오류!! {}",e.getMessage());
        }

        return pointRefundPossibleList;
    }

    /**
     * 금액권잔액확인
     *
     * @param svo
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    public GiftiShowPOSBalanceCheckerRVO getGiftishowposBlanceChecker(GiftiShowPOSBalanceCheckerSVO svo) throws RestException {
        RestResponse<GiftiShowPOSBalanceCheckerRVO> restResponse = new RestResponse<GiftiShowPOSBalanceCheckerRVO>();

        GiftiShowPOSBalanceCheckerRVO rvo = new GiftiShowPOSBalanceCheckerRVO();

        try {
            restResponse = (RestResponse<GiftiShowPOSBalanceCheckerRVO>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftishowpos/blanceChecker", svo, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowPOSBalanceCheckerRVO.class);

        } catch(Exception e) {
            LOG.error("금액권잔액확인회 오류!! {}",e.getMessage());
        }

        return rvo;
    }

    /**
     * 기프티쇼 상품권 등록 알파포인트 전환
     *
     * @param svo
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    public RestResponse<Map<String, Object>> cpnRegToAlphaPointChgn(GiftiShowMBSCouponSVO svo) throws RestException {
        RestResponse<Map<String, Object>> restResponse = new RestResponse<Map<String, Object>>();

        try {
            restResponse = (RestResponse<Map<String, Object>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftishowpoint/cpnRegToAlphaPointChgn", svo, RestResponse.class, getOriginHeader(), 50*1000).getBody(); //250916 emtc.cstord.api SessionUtil 사용으로 getOriginHeader 적용
        } catch(Exception e) {
            LOG.error("기프티쇼 상품권 등록 알파포인트 전환 오류!! {}",e.getMessage());
        }

        return restResponse;
    }

    /**
     * 알파포인트 포인트 적립 취소(충전취소)
     *
     * @param svo
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    public RestResponse<Map<String, Object>> pointAddCancel(GiftiShowPointSVO svo) throws RestException {
        RestResponse<Map<String, Object>> restResponse = new RestResponse<Map<String, Object>>();

        try {
            restResponse = (RestResponse<Map<String, Object>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftishowpoint/pointAddCancel", svo, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
        } catch(Exception e) {
            LOG.error("알파포인트 포인트 적립 취소(충전취소) 오류!! {}",e.getMessage());
        }

        return restResponse;
    }

    /**
     * 잔액 환불 포인트 조회
     *
     * @param cstId
     * @return String
     * @exception
     */
    @Override
    public String getPointRefundRemain(String cstId) throws RestException {

        String refundPssAlphaPnAmt = "0";

        if (!StringUtils.isEmpty(cstId)) {
            RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();
            GiftiShowPointRVO rvo = new GiftiShowPointRVO();

            try {
                restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftishowpoint/pointRefundRemain", cstId, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
                rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

                if("0000".equals(rvo.getResCode())) {
                    rvo.setSuccess(true);

                    if (rvo.getPointValue() != null && !rvo.getPointValue().isEmpty()) {
                        refundPssAlphaPnAmt = rvo.getPointValue();
                    } else {
                        refundPssAlphaPnAmt = "0";
                    }
                }

            } catch(Exception e) {

                LOG.error("잔액 환불 포인트 조회 오류!! 0원 셋팅 {}",e.getMessage());
                refundPssAlphaPnAmt = "0";
            }
        } else {
            LOG.error("잔액 환불 포인트 조회 cstId 없음 0원 셋팅");
        }

        return refundPssAlphaPnAmt;
    }

    /**
     * 알파포인트 환불 신청
     *
     * @param svo
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    public RestResponse<Map<String, Object>> refundRequest(GiftiShowPointSVO svo) throws RestException {
        RestResponse<Map<String, Object>> restResponse = new RestResponse<Map<String, Object>>();

        try {
            restResponse = (RestResponse<Map<String, Object>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftishowpoint/refundRequest", svo, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
        } catch(Exception e) {
            LOG.error("알파포인트 환불 신청 오류!! {}",e.getMessage());
        }

        return restResponse;
    }

    /**
     * 신용카드 관리 ID 정보 조회
     *
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    public MypageOrderRVO getCardCdInfo(String cstId) throws RestException {
        RestResponse<MypageOrderRVO> restResponse = new RestResponse<MypageOrderRVO>();
        MypageOrderRVO rvo = new MypageOrderRVO();
        try {
            restResponse = (RestResponse<MypageOrderRVO>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftishowpoint/getCardCdInfo", cstId, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), MypageOrderRVO.class);
        } catch(Exception e) {
            LOG.error("알파포인트 신용카드 관리 ID 정보 조회 오류!! {}",e.getMessage());
        }

        return rvo;
    }

    /**
     * 전시공통정보관리 maxPoint 조회
     *
     * @return List<GSPointListVo>
     * @exception
     */
    @Override
    public int getMaxPoint() throws RestException {
        RestResponse<Map<String, Object>> restResponse = new RestResponse<Map<String, Object>>();
        Map<String, Object> map = new HashMap<String, Object>();

        int maxPoint = 0;

        try {
            restResponse = (RestResponse<Map<String, Object>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftishowpoint/getMaxPoint", null, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            map = objectMapper.convertValue(restResponse.getData(), Map.class);

            if(map != null) {
                Object value = map.get("maxPoint");

                LOG.info("GiftishowAlphaPointServiceImpl getMaxPoint value : {}", value);
                if (value != null) {
                    maxPoint = Integer.parseInt(value.toString());
                    LOG.info("GiftishowAlphaPointServiceImpl getMaxPoint maxPoint : {}", maxPoint);
                }
            }
        } catch(Exception e) {
            LOG.error("전시공통정보관리 maxPoint 조회 오류!! {}",e.getMessage());
        }

        return maxPoint;
    }
}
