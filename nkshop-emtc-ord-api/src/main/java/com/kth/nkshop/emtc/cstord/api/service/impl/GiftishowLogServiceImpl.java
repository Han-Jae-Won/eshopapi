package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.GiftiShowMapper;
import com.kth.nkshop.emtc.cstord.api.service.GiftishowLogService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GiftishowLogServiceImpl implements GiftishowLogService {

    private static final Logger LOG = LoggerFactory.getLogger(GiftishowLogServiceImpl.class);

    @Autowired
    private RestUtil restUtil;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /* gw 호출 URL */
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    @Autowired
    private GiftiShowMapper giftiShowMapper;

    /**
     * 포인트 적립
     *
     * @param pointAddParam
     * @return giftiShowPointRVO
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public GiftiShowPointRVO pointAdd(GiftiShowPointSVO.PointAddParam pointAddParam) throws RestException {
        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();

        GiftiShowPointRVO giftiShowPointRVO = new GiftiShowPointRVO();

        GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();

        String gftsLogNo = giftiShowMapper.selectLogNo();

        giftiShowLogSVO.setGftsLogNo(gftsLogNo);							     // 기프티쇼 로그 번호
        giftiShowLogSVO.setLinkClsfVal(pointAddParam.getLoggingLinkClsfVal());   // 연동유형값
        giftiShowLogSVO.setApiCdVal("G3003");									 // API 코드값
        giftiShowLogSVO.setApiExeTpVal(pointAddParam.getLoggingApiExeTpVal());	 // API 실행구분값
        giftiShowLogSVO.setCstId(pointAddParam.getUser_id());					 // 고객ID
        giftiShowLogSVO.setEcpnPinNo(pointAddParam.getEcpnPinNo());			     // E쿠폰PIN번호
        giftiShowLogSVO.setTrstIdVal(pointAddParam.getTrId());					 // 트랜잭션ID값
        giftiShowLogSVO.setOrdId(pointAddParam.getOrdId());					     // 주문ID
        giftiShowLogSVO.setPrdId(pointAddParam.getPrdId());					     // 상품ID
        giftiShowLogSVO.setReqsAmt(pointAddParam.getCharge_amount());			 // 요청금액
        giftiShowLogSVO.setReqsTrnsMsgCnn(pointAddParam.toString());			 // 요청전문내용
        giftiShowLogSVO.setInstprId(pointAddParam.getUser_id());				 // 등록자ID
        giftiShowLogSVO.setMdfprId(pointAddParam.getUser_id());					 // 수정자ID

        try {
            giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[포인트시스템 포인트 적립 (0103) GiftishowLogServiceImpl pointAdd insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        try {
            restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpoint/pointAdd", pointAddParam, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            giftiShowPointRVO = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);
        } catch (Exception e) {
            LOG.error("[포인트시스템 포인트 적립 (0103) GiftishowLogServiceImpl pointAdd Gateway 호출 오류 ===== ] {}", e.getMessage());
        }

        if(giftiShowPointRVO != null){
            giftiShowLogSVO.setLogId(giftiShowPointRVO.getLogIdx());            // 로그ID

            if(giftiShowPointRVO.getResCode().length() > 10){
                giftiShowLogSVO.setAnsMsgCnn(giftiShowPointRVO.getResCode() + ":" + giftiShowPointRVO.getResMsg());
                giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowPointRVO.toString());
            }else{
                giftiShowLogSVO.setAnsMsgCnn(giftiShowPointRVO.getResMsg());			// 응답메시지내용
                giftiShowLogSVO.setAnsCdVal(giftiShowPointRVO.getResCode());			// 응답코드값
                giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowPointRVO.toString());		// 응답전문내용
            }
        }else{
            giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());		// 응답메시지내용
            giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());			// 응답코드값
        }

        try {
            giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[포인트시스템 포인트 적립 (0103) GiftishowLogServiceImpl pointAdd updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        return giftiShowPointRVO;
    }

    /**
     * 상품권 전환
     *
     * @param giftiShowPOSBalanceCheckerSVO
     * @return giftiShowPOSBalanceCheckerRVO
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public GiftiShowPOSBalanceCheckerRVO blanceChecker(GiftiShowPOSBalanceCheckerSVO giftiShowPOSBalanceCheckerSVO) throws RestException {
        GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();

        String gftsLogNo = giftiShowMapper.selectLogNo();

        giftiShowLogSVO.setGftsLogNo(gftsLogNo);							           // 기프티쇼 로그 번호
        giftiShowLogSVO.setLinkClsfVal("POS");                                         // 연동유형값
        giftiShowLogSVO.setApiCdVal("0459");									       // API 코드값
        giftiShowLogSVO.setApiExeTpVal(giftiShowPOSBalanceCheckerSVO.getLoggingApiExeTpVal()); // API 실행구분값
        giftiShowLogSVO.setCstId(giftiShowPOSBalanceCheckerSVO.getCstId());			   // 고객ID
        giftiShowLogSVO.setEcpnPinNo(giftiShowPOSBalanceCheckerSVO.getPin_no());	   // E쿠폰PIN번호
//        giftiShowLogSVO.setTrstIdVal(giftiShowPOSBalanceCheckerSVO.getTrId());			// 트랜잭션ID값 -> 승인번호를 아래에서 업데이트 함
        giftiShowLogSVO.setOrdId(giftiShowPOSBalanceCheckerSVO.getOrdId());				// 주문ID
        giftiShowLogSVO.setPrdId(giftiShowPOSBalanceCheckerSVO.getPrdId());				// 상품ID
        giftiShowLogSVO.setReqsAmt(giftiShowPOSBalanceCheckerSVO.getRequest_amount()); // 요청금액
        giftiShowLogSVO.setReqsTrnsMsgCnn(giftiShowPOSBalanceCheckerSVO.toString());   // 요청전문내용
        giftiShowLogSVO.setInstprId(giftiShowPOSBalanceCheckerSVO.getCstId());		   // 등록자ID
        giftiShowLogSVO.setMdfprId(giftiShowPOSBalanceCheckerSVO.getCstId());		   // 수정자ID

        try {
            giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[POS시스템 (0459) GiftishowLogServiceImpl blanceChecker insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        RestResponse<GiftiShowPOSBalanceCheckerRVO> posRestResponse = new RestResponse<GiftiShowPOSBalanceCheckerRVO>();

        GiftiShowPOSBalanceCheckerRVO giftiShowPOSBalanceCheckerRVO = new GiftiShowPOSBalanceCheckerRVO();

        try {
            posRestResponse = (RestResponse<GiftiShowPOSBalanceCheckerRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpos/blanceChecker", giftiShowPOSBalanceCheckerSVO, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            giftiShowPOSBalanceCheckerRVO = objectMapper.convertValue(posRestResponse.getData(), GiftiShowPOSBalanceCheckerRVO.class);
        } catch (Exception e) {
            LOG.error("[POS시스템 (0459) GiftishowLogServiceImpl blanceChecker Gateway 호출 오류 ===== ] {}", e.getMessage());
        }

        if(giftiShowPOSBalanceCheckerRVO != null){
            giftiShowLogSVO.setTrstIdVal(giftiShowPOSBalanceCheckerRVO.getApprvNo());            // 승인번호

            if(giftiShowPOSBalanceCheckerRVO.getResCode().length() > 10){
                giftiShowLogSVO.setAnsMsgCnn(giftiShowPOSBalanceCheckerRVO.getResCode() + ":" + giftiShowPOSBalanceCheckerRVO.getResMsg());
                giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowPOSBalanceCheckerRVO.toString());
            }else{
                giftiShowLogSVO.setAnsMsgCnn(giftiShowPOSBalanceCheckerRVO.getResMsg());		// 응답메시지내용
                giftiShowLogSVO.setAnsCdVal(giftiShowPOSBalanceCheckerRVO.getResCode());		// 응답코드값
                giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowPOSBalanceCheckerRVO.toString());		// 응답전문내용
            }
        }else{
            giftiShowLogSVO.setAnsMsgCnn(posRestResponse.getResultMessage());		// 응답메시지내용
            giftiShowLogSVO.setAnsCdVal(posRestResponse.getResultCode());			// 응답코드값
        }

        try {
            giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[POS시스템 (0459) GiftishowLogServiceImpl blanceChecker updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        return giftiShowPOSBalanceCheckerRVO;
    }

    /**
     * 상품권 전환
     *
     * @param giftiShowPOSBalanceCheckerSVO
     * @return giftiShowPOSBalanceCheckerRVO
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public RestResponse<GiftiShowPOSBalanceCheckerRVO> blanceCheckerReturnRest(GiftiShowPOSBalanceCheckerSVO giftiShowPOSBalanceCheckerSVO) throws RestException {
        GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();

        String gftsLogNo = giftiShowMapper.selectLogNo();

        giftiShowLogSVO.setGftsLogNo(gftsLogNo);							           // 기프티쇼 로그 번호
        giftiShowLogSVO.setLinkClsfVal("POS");                                         // 연동유형값
        giftiShowLogSVO.setApiCdVal("0459");									       // API 코드값
        giftiShowLogSVO.setApiExeTpVal(giftiShowPOSBalanceCheckerSVO.getLoggingApiExeTpVal()); // API 실행구분값
        giftiShowLogSVO.setCstId(giftiShowPOSBalanceCheckerSVO.getCstId());			   // 고객ID
        giftiShowLogSVO.setEcpnPinNo(giftiShowPOSBalanceCheckerSVO.getPin_no());	   // E쿠폰PIN번호
//        giftiShowLogSVO.setTrstIdVal(giftiShowPOSBalanceCheckerSVO.getTrId());			// 트랜잭션ID값 -> 승인번호를 아래에서 업데이트 함
        giftiShowLogSVO.setOrdId(giftiShowPOSBalanceCheckerSVO.getOrdId());				// 주문ID
        giftiShowLogSVO.setPrdId(giftiShowPOSBalanceCheckerSVO.getPrdId());				// 상품ID
        giftiShowLogSVO.setReqsAmt(giftiShowPOSBalanceCheckerSVO.getRequest_amount()); // 요청금액
        giftiShowLogSVO.setReqsTrnsMsgCnn(giftiShowPOSBalanceCheckerSVO.toString());   // 요청전문내용
        giftiShowLogSVO.setInstprId(giftiShowPOSBalanceCheckerSVO.getCstId());		   // 등록자ID
        giftiShowLogSVO.setMdfprId(giftiShowPOSBalanceCheckerSVO.getCstId());		   // 수정자ID

        try {
            giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[POS시스템 (0459) GiftishowLogServiceImpl blanceCheckerReturnRest insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        RestResponse<GiftiShowPOSBalanceCheckerRVO> posRestResponse = new RestResponse<GiftiShowPOSBalanceCheckerRVO>();

        GiftiShowPOSBalanceCheckerRVO giftiShowPOSBalanceCheckerRVO = new GiftiShowPOSBalanceCheckerRVO();

        try {
            posRestResponse = (RestResponse<GiftiShowPOSBalanceCheckerRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpos/blanceChecker", giftiShowPOSBalanceCheckerSVO, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            giftiShowPOSBalanceCheckerRVO = objectMapper.convertValue(posRestResponse.getData(), GiftiShowPOSBalanceCheckerRVO.class);
        } catch (Exception e) {
            LOG.error("[POS시스템 (0459) GiftishowLogServiceImpl blanceCheckerReturnRest Gateway 호출 오류 ===== ] {}", e.getMessage());
        }

        if(giftiShowPOSBalanceCheckerRVO != null){
            giftiShowLogSVO.setTrstIdVal(giftiShowPOSBalanceCheckerRVO.getApprvNo());            // 승인번호

            if(giftiShowPOSBalanceCheckerRVO.getResCode().length() > 10){
                giftiShowLogSVO.setAnsMsgCnn(giftiShowPOSBalanceCheckerRVO.getResCode() + ":" + giftiShowPOSBalanceCheckerRVO.getResMsg());
                giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowPOSBalanceCheckerRVO.toString());
            }else{
                giftiShowLogSVO.setAnsMsgCnn(giftiShowPOSBalanceCheckerRVO.getResMsg());		// 응답메시지내용
                giftiShowLogSVO.setAnsCdVal(giftiShowPOSBalanceCheckerRVO.getResCode());		// 응답코드값
                giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowPOSBalanceCheckerRVO.toString());		// 응답전문내용
            }
        }else{
            giftiShowLogSVO.setAnsMsgCnn(posRestResponse.getResultMessage());		// 응답메시지내용
            giftiShowLogSVO.setAnsCdVal(posRestResponse.getResultCode());			// 응답코드값
        }

        try {
            giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[POS시스템 (0459) GiftishowLogServiceImpl blanceCheckerReturnRest updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        return posRestResponse;
    }

    /**
     * 포인트 적립 취소
     *
     * @param pointAddCancelParam
     * @return giftiShowPointRVO
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public GiftiShowPointRVO pointAddCancel(GiftiShowPointSVO.PointAddCancelParam pointAddCancelParam) throws RestException {
        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();

        GiftiShowPointRVO giftiShowPointRVO = new GiftiShowPointRVO();

        GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();

        String gftsLogNo = giftiShowMapper.selectLogNo();

        giftiShowLogSVO.setGftsLogNo(gftsLogNo);							         // 기프티쇼 로그 번호
        giftiShowLogSVO.setLinkClsfVal(pointAddCancelParam.getLoggingLinkClsfVal()); // 연동유형값
        giftiShowLogSVO.setApiCdVal("G3004");									     // API 코드값
        giftiShowLogSVO.setApiExeTpVal(pointAddCancelParam.getLoggingApiExeTpVal()); // API 실행구분값
        giftiShowLogSVO.setCstId(pointAddCancelParam.getUser_id());					 // 고객ID
        giftiShowLogSVO.setEcpnPinNo(pointAddCancelParam.getEcpnPinNo());			 // E쿠폰PIN번호
        giftiShowLogSVO.setTrstIdVal(pointAddCancelParam.getTrId());				 // 트랜잭션ID값
        giftiShowLogSVO.setOrdId(pointAddCancelParam.getOrdId());					 // 주문ID
        giftiShowLogSVO.setPrdId(pointAddCancelParam.getPrdId());			         // 상품ID
        giftiShowLogSVO.setReqsAmt(pointAddCancelParam.getCancel_amount());			 // 요청금액
        giftiShowLogSVO.setReqsTrnsMsgCnn(pointAddCancelParam.toString());			 // 요청전문내용
        giftiShowLogSVO.setInstprId(pointAddCancelParam.getUser_id());				 // 등록자ID
        giftiShowLogSVO.setMdfprId(pointAddCancelParam.getUser_id());				 // 수정자ID

        try {
            giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[포인트시스템 포인트 적립 취소 (0104) GiftishowLogServiceImpl pointAddCancel insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        try {
            restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpoint/pointAddCancel", pointAddCancelParam, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            giftiShowPointRVO = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);
        } catch (Exception e) {
            LOG.error("[포인트시스템 포인트 적립 취소 (0104) GiftishowLogServiceImpl pointAddCancel Gateway 호출 오류 ===== ] {}", e.getMessage());
        }

        if(giftiShowPointRVO != null){
            giftiShowLogSVO.setLogId(giftiShowPointRVO.getLogIdx());            // 로그ID

            if(giftiShowPointRVO.getResCode().length() > 10){
                giftiShowLogSVO.setAnsMsgCnn(giftiShowPointRVO.getResCode() + ":" + giftiShowPointRVO.getResMsg());
                giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowPointRVO.toString());
            }else{
                giftiShowLogSVO.setAnsMsgCnn(giftiShowPointRVO.getResMsg());			// 응답메시지내용
                giftiShowLogSVO.setAnsCdVal(giftiShowPointRVO.getResCode());			// 응답코드값
                giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowPointRVO.toString());		// 응답전문내용
            }
        }else{
            giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());		// 응답메시지내용
            giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());			// 응답코드값
        }

        try {
            giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[포인트시스템 포인트 적립 취소 (0104) GiftishowLogServiceImpl pointAddCancel updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        return giftiShowPointRVO;
    }

    /**
     * 포인트 환불 신청에 의한 차감 및 기프티쇼 로그
     *
     * @param pointRefundApplyParam
     * @return giftiShowPointRVO
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public GiftiShowPointRVO pointRefundApply(GiftiShowPointSVO.PointRefundApplyParam pointRefundApplyParam, String cstId) throws RestException {
        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();

        GiftiShowPointRVO giftiShowPointRVO = new GiftiShowPointRVO();

        GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();

        String gftsLogNo = giftiShowMapper.selectLogNo();

        giftiShowLogSVO.setGftsLogNo(gftsLogNo);							           // 기프티쇼 로그 번호
        giftiShowLogSVO.setLinkClsfVal(pointRefundApplyParam.getLoggingLinkClsfVal()); // 연동유형값
        giftiShowLogSVO.setApiCdVal("G3012");									       // API 코드값
        giftiShowLogSVO.setApiExeTpVal(pointRefundApplyParam.getLoggingApiExeTpVal()); // API 실행구분값
        giftiShowLogSVO.setCstId(cstId);				                               // 고객ID
//        giftiShowLogSVO.setEcpnPinNo(pointRefundApplyParam.getRequest_info1());	   // E쿠폰PIN번호
//        giftiShowLogSVO.setTrstIdVal(svo.getTrId());							       // 트랜잭션ID값
        giftiShowLogSVO.setReqsAmt(pointRefundApplyParam.getUse_amount());			   // 요청금액
        giftiShowLogSVO.setReqsTrnsMsgCnn(pointRefundApplyParam.toString());		   // 요청전문내용
        giftiShowLogSVO.setInstprId(pointRefundApplyParam.getLoggingInstprId());	   // 등록자ID
        giftiShowLogSVO.setMdfprId(pointRefundApplyParam.getLoggingInstprId());		   // 수정자ID

        try {
            giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[포인트 환불 신청에 의한 차감 (0112) GiftishowLogServiceImpl pointRefundApply insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        try {
            restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpoint/pointRefundApply", pointRefundApplyParam, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            giftiShowPointRVO = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);
        } catch (Exception e) {
            LOG.error("[포인트 환불 신청에 의한 차감 (0112) GiftishowLogServiceImpl pointRefundApply Gateway 호출 오류 ===== ] {}", e.getMessage());
        }

        if(giftiShowPointRVO != null){
            giftiShowLogSVO.setLogId(giftiShowPointRVO.getLogIdx());            // 로그ID

            if(giftiShowPointRVO.getResCode().length() > 10){
                giftiShowLogSVO.setAnsMsgCnn(giftiShowPointRVO.getResCode() + ":" + giftiShowPointRVO.getResMsg());
                giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowPointRVO.toString());
            }else{
                giftiShowLogSVO.setAnsMsgCnn(giftiShowPointRVO.getResMsg());			// 응답메시지내용
                giftiShowLogSVO.setAnsCdVal(giftiShowPointRVO.getResCode());			// 응답코드값
                giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowPointRVO.toString());		// 응답전문내용
            }
        }else{
            giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());		// 응답메시지내용
            giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());			// 응답코드값
        }

        try {
            giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[포인트 환불 신청에 의한 차감 (0112) GiftishowLogServiceImpl pointRefundApply updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        return giftiShowPointRVO;
    }

    /**
     * 포인트 적립 취소
     *
     * @param pointAddCancelParam
     * @return giftiShowPointRVO
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public RestResponse<GiftiShowPointRVO> pointAddCancelReturnRest(GiftiShowPointSVO.PointAddCancelParam pointAddCancelParam) throws RestException {
        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();

        GiftiShowPointRVO giftiShowPointRVO = new GiftiShowPointRVO();

        GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();

        String gftsLogNo = giftiShowMapper.selectLogNo();

        giftiShowLogSVO.setGftsLogNo(gftsLogNo);							         // 기프티쇼 로그 번호
        giftiShowLogSVO.setLinkClsfVal(pointAddCancelParam.getLoggingLinkClsfVal()); // 연동유형값
        giftiShowLogSVO.setApiCdVal("G3004");									     // API 코드값
        giftiShowLogSVO.setApiExeTpVal(pointAddCancelParam.getLoggingApiExeTpVal()); // API 실행구분값
        giftiShowLogSVO.setCstId(pointAddCancelParam.getUser_id());					 // 고객ID
        giftiShowLogSVO.setEcpnPinNo(pointAddCancelParam.getEcpnPinNo());			 // E쿠폰PIN번호
        giftiShowLogSVO.setTrstIdVal(pointAddCancelParam.getTrId());				 // 트랜잭션ID값
        giftiShowLogSVO.setOrdId(pointAddCancelParam.getOrdId());					 // 주문ID
        giftiShowLogSVO.setPrdId(pointAddCancelParam.getPrdId());			         // 상품ID
        giftiShowLogSVO.setReqsAmt(pointAddCancelParam.getCancel_amount());			 // 요청금액
        giftiShowLogSVO.setReqsTrnsMsgCnn(pointAddCancelParam.toString());			 // 요청전문내용
        giftiShowLogSVO.setInstprId(pointAddCancelParam.getUser_id());				 // 등록자ID
        giftiShowLogSVO.setMdfprId(pointAddCancelParam.getUser_id());				 // 수정자ID

        try {
            giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[포인트시스템 포인트 적립 취소 (0104) GiftishowLogServiceImpl pointAddCancelReturnRest insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        try {
            restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpoint/pointAddCancel", pointAddCancelParam, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            giftiShowPointRVO = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);
        } catch (Exception e) {
            LOG.error("[포인트시스템 포인트 적립 취소 (0104) GiftishowLogServiceImpl pointAddCancelReturnRest Gateway 호출 오류 ===== ] {}", e.getMessage());
        }

        if(giftiShowPointRVO != null){
            giftiShowLogSVO.setLogId(giftiShowPointRVO.getLogIdx());            // 로그ID

            if(giftiShowPointRVO.getResCode().length() > 10){
                giftiShowLogSVO.setAnsMsgCnn(giftiShowPointRVO.getResCode() + ":" + giftiShowPointRVO.getResMsg());
                giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowPointRVO.toString());
            }else{
                giftiShowLogSVO.setAnsMsgCnn(giftiShowPointRVO.getResMsg());			// 응답메시지내용
                giftiShowLogSVO.setAnsCdVal(giftiShowPointRVO.getResCode());			// 응답코드값
                giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowPointRVO.toString());		// 응답전문내용
            }
        }else{
            giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());		// 응답메시지내용
            giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());			// 응답코드값
        }

        try {
            giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[포인트시스템 포인트 적립 취소 (0104) GiftishowLogServiceImpl pointAddCancelReturnRest updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        return restResponse;
    }

    /**
     * 포인트 전체 취소 G3006
     *
     * @param pointUseCancelParam
     * @return giftiShowPointRVO
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public RestResponse<GiftiShowPointRVO> pointUseCancelReturnRest(GiftiShowPointSVO.PointUseCancelParam pointUseCancelParam) throws RestException {
        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();

        GiftiShowPointRVO giftiShowPointRVO = new GiftiShowPointRVO();

        GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();

        String gftsLogNo = giftiShowMapper.selectLogNo();

        giftiShowLogSVO.setGftsLogNo(gftsLogNo);							                    // 기프티쇼 로그 번호
        giftiShowLogSVO.setApiCdVal("G3006");									                // API 코드값
        giftiShowLogSVO.setLinkClsfVal(pointUseCancelParam.getLoggingLinkClsfVal());            // 연동유형값
        giftiShowLogSVO.setApiExeTpVal(pointUseCancelParam.getLoggingApiExeTpVal());            // API 실행구분값
        giftiShowLogSVO.setOrdId(pointUseCancelParam.getLoggingOrdId());			            // 주문ID
        giftiShowLogSVO.setCstId(pointUseCancelParam.getUser_id());					            // 고객ID
        giftiShowLogSVO.setReqsAmt(pointUseCancelParam.getCancel_amount());			            // 요청금액
        giftiShowLogSVO.setReqsTrnsMsgCnn(pointUseCancelParam.toString());			            // 요청전문내용
        giftiShowLogSVO.setInstprId(pointUseCancelParam.getLoggingInstprId());				    // 등록자ID
        giftiShowLogSVO.setMdfprId(pointUseCancelParam.getLoggingInstprId());				    // 수정자ID

        try {
            giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[포인트 전체 취소 (G3006) GiftishowLogServiceImpl pointUseCancelReturnRest insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        try {
            restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpoint/pointUseCancel", pointUseCancelParam, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            giftiShowPointRVO = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);
        } catch (Exception e) {
            LOG.error("[포인트 전체 취소 (G3006) GiftishowLogServiceImpl pointUseCancelReturnRest Gateway 호출 오류 ===== ] {}", e.getMessage());
        }

        if(giftiShowPointRVO != null){
            giftiShowLogSVO.setLogId(giftiShowPointRVO.getLogIdx());            // 로그ID

            if(giftiShowPointRVO.getResCode().length() > 10){
                giftiShowLogSVO.setAnsMsgCnn(giftiShowPointRVO.getResCode() + ":" + giftiShowPointRVO.getResMsg());
                giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowPointRVO.toString());
            }else{
                giftiShowLogSVO.setAnsMsgCnn(giftiShowPointRVO.getResMsg());			// 응답메시지내용
                giftiShowLogSVO.setAnsCdVal(giftiShowPointRVO.getResCode());			// 응답코드값
                giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowPointRVO.toString());		    // 응답전문내용
            }
        }else{
            giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());		// 응답메시지내용
            giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());			// 응답코드값
        }

        try {
            giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[포인트시스템 포인트 적립 취소 (0104) GiftishowLogServiceImpl pointAddCancelReturnRest updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        return restResponse;
    }

    /**
     * 포인트 부분 취소
     *
     * @param pointUsePartCancelParam
     * @return giftiShowPointRVO
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public RestResponse<GiftiShowPointRVO> pointUsePartCancelReturnRest(GiftiShowPointSVO.PointUsePartCancelParam pointUsePartCancelParam) throws RestException {
        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();

        GiftiShowPointRVO giftiShowPointRVO = new GiftiShowPointRVO();

        GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();

        String gftsLogNo = giftiShowMapper.selectLogNo();

        giftiShowLogSVO.setGftsLogNo(gftsLogNo);							                        // 기프티쇼 로그 번호
        giftiShowLogSVO.setApiCdVal("G3015");									                    // API 코드값
        giftiShowLogSVO.setLinkClsfVal(pointUsePartCancelParam.getLoggingLinkClsfVal());            // 연동유형값
        giftiShowLogSVO.setApiExeTpVal(pointUsePartCancelParam.getLoggingApiExeTpVal());            // API 실행구분값
        giftiShowLogSVO.setOrdId(pointUsePartCancelParam.getLoggingOrdId());			            // 주문ID
        giftiShowLogSVO.setCstId(pointUsePartCancelParam.getUser_id());					            // 고객ID
        giftiShowLogSVO.setReqsAmt(pointUsePartCancelParam.getCancel_amount());			            // 요청금액
        giftiShowLogSVO.setReqsTrnsMsgCnn(pointUsePartCancelParam.toString());			            // 요청전문내용
        giftiShowLogSVO.setInstprId(pointUsePartCancelParam.getLoggingInstprId());				    // 등록자ID
        giftiShowLogSVO.setMdfprId(pointUsePartCancelParam.getLoggingInstprId());				    // 수정자ID

        try {
            giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[포인트 전체 취소 (G3006) GiftishowLogServiceImpl pointUseCancelReturnRest insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        try {
            restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpoint/pointUsePartCancel", pointUsePartCancelParam, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            giftiShowPointRVO = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);
        } catch (Exception e) {
            LOG.error("[포인트 전체 취소 (G3006) GiftishowLogServiceImpl pointUseCancelReturnRest Gateway 호출 오류 ===== ] {}", e.getMessage());
        }

        if(giftiShowPointRVO != null){
            giftiShowLogSVO.setLogId(giftiShowPointRVO.getLogIdx());            // 로그ID

            if(giftiShowPointRVO.getResCode().length() > 10){
                giftiShowLogSVO.setAnsMsgCnn(giftiShowPointRVO.getResCode() + ":" + giftiShowPointRVO.getResMsg());
                giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowPointRVO.toString());
            }else{
                giftiShowLogSVO.setAnsMsgCnn(giftiShowPointRVO.getResMsg());			// 응답메시지내용
                giftiShowLogSVO.setAnsCdVal(giftiShowPointRVO.getResCode());			// 응답코드값
                giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowPointRVO.toString());		// 응답전문내용
            }
        }else{
            giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());		// 응답메시지내용
            giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());			// 응답코드값
        }

        try {
            giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[포인트시스템 포인트 적립 취소 (0104) GiftishowLogServiceImpl pointAddCancelReturnRest updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        return restResponse;
    }
}
