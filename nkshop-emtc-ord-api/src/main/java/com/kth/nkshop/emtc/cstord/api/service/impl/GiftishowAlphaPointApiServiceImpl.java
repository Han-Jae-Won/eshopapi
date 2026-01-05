package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.CustomException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.GiftiShowAlphaPointMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.GiftiShowMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.KtVoucherMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.CustomerMapper;
import com.kth.nkshop.emtc.cstord.api.service.SimpleMypageService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.giftishow.*;
import com.kth.nkshop.emtc.cstord.api.service.CustomerService;
import com.kth.nkshop.emtc.cstord.api.service.GiftishowAlphaPointApiService;
import com.kth.nkshop.emtc.cstord.api.service.GiftishowLogService;
import com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponCancelSVO;
import com.kth.nkshop.emtc.domain.ord.order.CardCodeVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliverySVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class GiftishowAlphaPointApiServiceImpl implements GiftishowAlphaPointApiService {

    private static final Logger LOG = LoggerFactory.getLogger(GiftishowAlphaPointApiServiceImpl.class);

    @Autowired
    private RestUtil restUtil;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /* gw 호출 URL */
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    @Autowired
    private GiftiShowAlphaPointMapper giftiShowAlphaPointMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private GiftiShowMapper giftiShowMapper;

    @Autowired
    private KtVoucherMapper ktVoucherMapper;

    @Autowired
    private GiftishowLogService giftishowLogService;

    @Autowired
    SimpleMypageService simpleMypageService;

    @Autowired
    private Aes256Cipher cipher;

    @Autowired
    protected CustomerMapper customerMapper;
    
    @Autowired
    private CustomerService customerService;

    /**
     * 기프티쇼 알파포인트 사용가능 포인트 조회
     * 
     * @param cstId
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    public GiftiShowPointRVO getUsePssAlphaPnAmt(String cstId) throws RestException {
        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();
        GiftiShowPointSVO.PointBalanceParam pointsvo = new GiftiShowPointSVO.PointBalanceParam();
        GiftiShowPointRVO rvo = new GiftiShowPointRVO();

//        if(Objects.isNull(cstId)) {
//            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "회원정보가 없습니다.");
//        }

        String dlgCstId = customerService.searchDlgCstIdByCstId(cstId);
        pointsvo.setUser_id(dlgCstId);

        try {
            restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpoint/pointBalance", pointsvo, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

        } catch(Exception e) {
            LOG.error("알파포인트 조회 오류!! 0원 셋팅 {}",e.getMessage());
        }

        return rvo;
    }

    /**
     * 소멸예정포인트(30일이내) 조회
     *
     * @param cstId
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    public GiftiShowPointRVO getExtAlphaPnAmt(String cstId) throws RestException {
        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();
        GiftiShowPointSVO.PointExtinctionParam pointsvo = new GiftiShowPointSVO.PointExtinctionParam();
        GiftiShowPointRVO rvo = new GiftiShowPointRVO();

//        if(Objects.isNull(cstId)) {
//            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "회원정보가 없습니다.");
//        }

        pointsvo.setUser_id(cstId);

        try {
            restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpoint/pointExtinction", pointsvo, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

        } catch(Exception e) {
            LOG.error("소멸예정포인트 조회 오류!! 0원 셋팅 {}",e.getMessage());
        }

        return rvo;
    }

    /**
     * 포인트 이력 조회
     *
     * @param pointHistoryParam
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    public GiftiShowPointRVO getAlphaPnHistoryList(GiftiShowPointSVO.PointHistoryParam pointHistoryParam) throws RestException {
        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();

        GiftiShowPointRVO rvo = new GiftiShowPointRVO();

        try {
        	String dlgCstId = customerService.searchDlgCstIdByCstId(pointHistoryParam.getUser_id());
            pointHistoryParam.setUser_id(dlgCstId);
        	
            restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpoint/pointHistory", pointHistoryParam, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

            LOG.info("GiftishowAlphaPointApiServiceImpl start getAlphaPnHistoryList rvo : " + rvo);

            if (rvo != null) {
                if (rvo.getPointList() != null && !rvo.getPointList().isEmpty()) {
                    for (GiftiShowPointRVO.GSPointListVo pointHistory : rvo.getPointList()) {
                        if("01".equals(pointHistory.getActionType()) && "02".equals(pointHistory.getActionTypeDetail())){ // 포인트 충전
                            Map<String, Object> paramMap = new HashMap<String, Object>();
                            paramMap.put("type", "charge");
                            paramMap.put("ordId", pointHistory.getRequestInfo1());

                            MypageOrderPayRVO payRVO = giftiShowAlphaPointMapper.selectAlphaPnPayList(paramMap);

                            if (payRVO.getPayMnsIdNo() != null) {
                                payRVO.setPayMnsIdNo(cipher.decrypt(payRVO.getPayMnsIdNo()));
                            }

                            LOG.info("GiftishowAlphaPointApiServiceImpl getAlphaPnHistoryList payRVO : " + payRVO);

                            if("01".equals(payRVO.getPayMnsCtlId())){ //카드
                                if(!StringUtil.isEmpty(payRVO.getPayMnsIdNo())){
                                    pointHistory.setPayMent(payRVO.getPayMnsNm()+ " " + payRVO.getPayMnsIdNm() + " " + payRVO.getPayMnsIdNo() + " 일시불");
                                }else{
                                    pointHistory.setPayMent(payRVO.getPayMnsNm()+ " " + payRVO.getPayMnsIdNm() + " 일시불");
                                }
                            }else if("12".equals(payRVO.getPayMnsCtlId())){ //실시간이체
                                if(!StringUtil.isEmpty(payRVO.getPayMnsIdNo())){
                                    pointHistory.setPayMent(payRVO.getPayMnsNm()+ " " + payRVO.getPayMnsIdNm() + " " + payRVO.getPayMnsIdNo());
                                }else{
                                    pointHistory.setPayMent(payRVO.getPayMnsNm()+ " " + payRVO.getPayMnsIdNm());
                                }
                            }
                        }else if("02".equals(pointHistory.getActionType()) && "03".equals(pointHistory.getActionTypeDetail())){ // 포인트 충전 취소
                            Map<String, Object> paramMap = new HashMap<String, Object>();
                            paramMap.put("type", "cancel");
                            paramMap.put("ordId", pointHistory.getRequestInfo1());

                            MypageOrderPayRVO payRVO = giftiShowAlphaPointMapper.selectAlphaPnPayList(paramMap);

                            if (payRVO.getPayMnsIdNo() != null) {
                                payRVO.setPayMnsIdNo(cipher.decrypt(payRVO.getPayMnsIdNo()));
                            }

                            LOG.info("GiftishowAlphaPointApiServiceImpl getAlphaPnHistoryList payRVO : " + payRVO);

                            if("51".equals(payRVO.getPayMnsCtlId())){ //카드
                                if(!StringUtil.isEmpty(payRVO.getPayMnsIdNo())){
                                    pointHistory.setPayMent(payRVO.getPayMnsNm()+ " " + payRVO.getPayMnsIdNm() + " " + payRVO.getPayMnsIdNo() + " 일시불");
                                }else{
                                    pointHistory.setPayMent(payRVO.getPayMnsNm()+ " " + payRVO.getPayMnsIdNm() + " 일시불");
                                }
                            }else if("62".equals(payRVO.getPayMnsCtlId())){ //실시간이체
                                if(!StringUtil.isEmpty(payRVO.getPayMnsIdNo())){
                                    pointHistory.setPayMent(payRVO.getPayMnsNm()+ " " + payRVO.getPayMnsIdNm() + " " + payRVO.getPayMnsIdNo());
                                }else{
                                    pointHistory.setPayMent(payRVO.getPayMnsNm()+ " " + payRVO.getPayMnsIdNm());
                                }
                            }
                        }else if("02".equals(pointHistory.getActionType()) && "01".equals(pointHistory.getActionTypeDetail())) { // 사용완료
                            Map<String, Object> paramMap = new HashMap<String, Object>();
                            paramMap.put("ordId", pointHistory.getRequestInfo1());

                            int orderCnt = giftiShowAlphaPointMapper.orderChk(paramMap);

                            LOG.info("GiftishowAlphaPointApiServiceImpl getAlphaPnHistoryList 02 orderCnt : " + orderCnt);

                            if(orderCnt == 0){
                                pointHistory.setRequestInfo1("");
                            }

                        }else if("01".equals(pointHistory.getActionType()) && "01".equals(pointHistory.getActionTypeDetail())) { // 사용취소
                            Map<String, Object> paramMap = new HashMap<String, Object>();
                            paramMap.put("ordId", pointHistory.getRequestInfo1());

                            int orderCnt = giftiShowAlphaPointMapper.orderChk(paramMap);

                            LOG.info("GiftishowAlphaPointApiServiceImpl getAlphaPnHistoryList 01 orderCnt : " + orderCnt);

                            if(orderCnt == 0){
                                pointHistory.setRequestInfo1("");
                            }
                        }
                    }
                }
            }
        } catch(Exception e) {
            LOG.error("포인트 이력 조회 오류!! {}",e.getMessage());
        }

        LOG.info("GiftishowAlphaPointApiServiceImpl final getAlphaPnHistoryList rvo : " + rvo);
        return rvo;
    }

    /**
     * 환불 가능 포인트 목록 조회
     *
     * @param pointRefundPossibleParam
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    public GiftiShowPointRVO getAlphaPnRefundPossibleList(GiftiShowPointSVO.PointRefundPossibleParam pointRefundPossibleParam) throws RestException {
        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();

        GiftiShowPointRVO rvo = new GiftiShowPointRVO();

        String dlgCstId = customerService.searchDlgCstIdByCstId(pointRefundPossibleParam.getUser_id());
        pointRefundPossibleParam.setUser_id(dlgCstId);
        try {
            restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpoint/pointRefundPossible", pointRefundPossibleParam, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

        } catch(Exception e) {
            LOG.error("환불 가능 포인트 목록 조회 오류!! {}",e.getMessage());
        }

        return rvo;
    }

    /**
     * 상품권 -> 포인트 전환 프로세스
     *
     * @param pointAddParam
     * @return Boolean
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public Boolean cpnRegToAlphaPointChgn(GiftiShowPointSVO.PointAddParam pointAddParam) throws RestException {
        Boolean cpnRegToAlphaPointChgn = false;

        String logIdx = "";
        String apprvNo = "";

        String pointResCode = "";
        String pointResMsg = "";

        String posResCode = "";
        String posResMsg = "";

        Map<String, Object> resultMap = new HashMap<String, Object>();

        pointAddParam.setLimit_end_dt(getLimitEndDt(5));

        try {
            Map<String, Object> insertApnHngXMap = new HashMap<String, Object>();

            // 포인트 적립
//            GiftiShowPointRVO giftiShowPointRVO = pointAdd(pointAddParam);
            GiftiShowPointRVO giftiShowPointRVO = giftishowLogService.pointAdd(pointAddParam);

            if(giftiShowPointRVO != null) {
                pointResCode = giftiShowPointRVO.getResCode();
                pointResMsg = giftiShowPointRVO.getResMsg();

                resultMap.put("pointResCode", giftiShowPointRVO.getResCode());
                resultMap.put("pointResMsg", giftiShowPointRVO.getResMsg());

                if("0000".equals(giftiShowPointRVO.getResCode())){
                    logIdx = giftiShowPointRVO.getLogIdx();

                    insertApnHngXMap.put("LOG_ID", logIdx);

                    // 상품권 전환
                    GiftiShowPOSBalanceCheckerSVO giftiShowPOSBalanceCheckerSVO = new GiftiShowPOSBalanceCheckerSVO();
                    giftiShowPOSBalanceCheckerSVO.setPos_fun_type("02");
                    giftiShowPOSBalanceCheckerSVO.setReceiver_chk_type("2");
                    giftiShowPOSBalanceCheckerSVO.setNum_input_type("1");
                    giftiShowPOSBalanceCheckerSVO.setPin_no(pointAddParam.getRequest_info1());
                    giftiShowPOSBalanceCheckerSVO.setRequest_amount(pointAddParam.getCharge_amount());
                    giftiShowPOSBalanceCheckerSVO.setCstId(pointAddParam.getUser_id());
                    giftiShowPOSBalanceCheckerSVO.setLoggingApiExeTpVal("FO_GFT2PNT");

//                    GiftiShowPOSBalanceCheckerRVO giftiShowPOSBalanceCheckerRVO = blanceChecker(giftiShowPOSBalanceCheckerSVO);
                    GiftiShowPOSBalanceCheckerRVO giftiShowPOSBalanceCheckerRVO = giftishowLogService.blanceChecker(giftiShowPOSBalanceCheckerSVO);

                    if(giftiShowPOSBalanceCheckerRVO != null) {
                        posResCode = giftiShowPOSBalanceCheckerRVO.getResCode();
                        posResMsg = giftiShowPOSBalanceCheckerRVO.getResMsg();

                        resultMap.put("posResCode", giftiShowPOSBalanceCheckerRVO.getResCode());
                        resultMap.put("posResMsg", giftiShowPOSBalanceCheckerRVO.getResMsg());

                        if("0000".equals(giftiShowPOSBalanceCheckerRVO.getResCode())){
                            apprvNo = giftiShowPOSBalanceCheckerRVO.getApprvNo();

                            insertApnHngXMap.put("TRST_ID_VAL", apprvNo);
                            insertApnHngXMap.put("HNG_RSL_CD_VAL", giftiShowPOSBalanceCheckerRVO.getResCode());
                            insertApnHngXMap.put("HNG_RSL_CNN", giftiShowPOSBalanceCheckerRVO.getResMsg());

                            // 알파포인트 처리내역 저장
                            String ordApnHngSeq = giftiShowAlphaPointMapper.getOrdApnHngSequenceNo();	//알파포인트처리내역 알파포인트처리일련번호.

                            insertApnHngXMap.put("NEW_APN_HNG_SEQ", ordApnHngSeq);
                            insertApnHngXMap.put("APN_HNG_CLSF_CD", "100");
                            insertApnHngXMap.put("APN_HNG_DTL_CD", "102");
                            insertApnHngXMap.put("DSPSR_ID", pointAddParam.getUser_id());
                            insertApnHngXMap.put("CST_ID", pointAddParam.getUser_id());
//        insertApnHngXMap.put("ORD_ID", apnHngInfo.get("ORD_ID"));
//        insertApnHngXMap.put("PRD_ID", apnHngInfo.get("PRD_ID"));
                            insertApnHngXMap.put("ECPN_PIN_NO", pointAddParam.getRequest_info1());
                            insertApnHngXMap.put("VCHR_AMT", Integer.valueOf(pointAddParam.getCharge_amount()));
                            insertApnHngXMap.put("INSTPR_ID", pointAddParam.getUser_id());
                            insertApnHngXMap.put("MDFPR_ID", pointAddParam.getUser_id());

                            giftiShowAlphaPointMapper.insertApnHngX(insertApnHngXMap);

                            cpnRegToAlphaPointChgn = true;
                        }else{
                            LOG.error("상품권 -> 포인트 전환 프로세스 상품권 전환 오류!!");

                            throw new CustomException("상품권 -> 포인트 전환 프로세스 상품권 전환 오류!!");
                        }
                    }else{
                        LOG.error("상품권 -> 포인트 전환 프로세스 상품권 전환 오류!!");

                        throw new CustomException("상품권 -> 포인트 전환 프로세스 상품권 전환 오류!!");
                    }
                }else{
                    LOG.error("상품권 -> 포인트 전환 프로세스 포인트 적립 오류!!");

                    throw new CustomException("상품권 -> 포인트 전환 프로세스 포인트 적립 오류!!");
                }
            }else{
                LOG.error("상품권 -> 포인트 전환 프로세스 포인트 적립 오류!!");

                throw new CustomException("상품권 -> 포인트 전환 프로세스 포인트 적립 오류!!");
            }
        } catch (Exception e) {
            LOG.error("상품권 -> 포인트 전환 프로세스 오류!! {}",e.getMessage());

            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();

            cpnRegToAlphaPointChgn = false;

            //포인트 적립을 성공했을 경우 포인트 적립을 취소
            if("0000".equals(pointResCode)){
                GiftiShowPointSVO.PointAddCancelParam pointAddCancelParam = new GiftiShowPointSVO.PointAddCancelParam();
                pointAddCancelParam.setUser_id(pointAddParam.getUser_id());
                pointAddCancelParam.setLoggingApiExeTpVal("FO_PNT2GFT");
                pointAddCancelParam.setAction_type("02");
                pointAddCancelParam.setAction_type_detail("07");
                pointAddCancelParam.setMemo("상품권 포인트 전환 취소");
                pointAddCancelParam.setCancel_amount(pointAddParam.getCharge_amount());
                pointAddCancelParam.setRequest_info1(pointAddParam.getRequest_info1());
                pointAddCancelParam.setEcpnPinNo(pointAddParam.getRequest_info1());
                pointAddCancelParam.setRequest_info2("");
                pointAddCancelParam.setLog_idx(logIdx);

                giftishowLogService.pointAddCancel(pointAddCancelParam);
            }

            //상품권 교환을 성공했을 경우 상품권 취소
            if("0000".equals(posResCode)){
                GiftiShowPOSBalanceCheckerSVO giftiShowPOSBalanceCheckerSVO = new GiftiShowPOSBalanceCheckerSVO();
                giftiShowPOSBalanceCheckerSVO.setPos_fun_type("03");
                giftiShowPOSBalanceCheckerSVO.setReceiver_chk_type("2");
                giftiShowPOSBalanceCheckerSVO.setNum_input_type("1");
                giftiShowPOSBalanceCheckerSVO.setPin_no(pointAddParam.getRequest_info1());
                giftiShowPOSBalanceCheckerSVO.setRequest_amount(pointAddParam.getCharge_amount());
                giftiShowPOSBalanceCheckerSVO.setCstId(pointAddParam.getUser_id());
                giftiShowPOSBalanceCheckerSVO.setLoggingApiExeTpVal("FO_PNT2GFT");
                giftiShowPOSBalanceCheckerSVO.setApprovement_no(apprvNo);

                giftishowLogService.blanceChecker(giftiShowPOSBalanceCheckerSVO);
            }
        }

        return cpnRegToAlphaPointChgn;
    }

    /**
     * 잔액 환불 포인트 조회
     *
     * @param cstId
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    public GiftiShowPointRVO getPointRefundRemain(String cstId) throws RestException {
        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();
        GiftiShowPointSVO.PointRefundRemainParam pointsvo = new GiftiShowPointSVO.PointRefundRemainParam();
        GiftiShowPointRVO rvo = new GiftiShowPointRVO();

        String dlgCstId = customerService.searchDlgCstIdByCstId(cstId);
        pointsvo.setUser_id(dlgCstId);

        try {
            restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpoint/pointRefundRemain", pointsvo, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

        } catch(Exception e) {
            LOG.error("잔액 환불 포인트 조회 오류!! 0원 셋팅 {}",e.getMessage());
        }

        return rvo;
    }

    /**
     * 알파포인트 환불 신청
     *
     * @param svo
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public Map<String, Object> refundRequest(GiftiShowPointSVO svo) throws RestException {
        Map<String, Object> resultMap = new HashMap<String, Object>();
        resultMap.put("resCd", "0000");
        resultMap.put("resMsg", "알파포인트 환불 신청 성공");
        
        // 환불 계좌 조회
        RefundAccountSVO refundAccountSVO = new RefundAccountSVO();
        refundAccountSVO.setCstId(svo.getCstId());
        refundAccountSVO.setCurrentPage(1);
        refundAccountSVO.setRowsPerList(1);
        refundAccountSVO.setRowsPerPage(1);
        if(!StringUtil.isEmpty(svo.getDecodedSelectAcn()) && "Y".equals(svo.getSelectAcnYn())) {
            refundAccountSVO.setAccountEncryptYn("N");
            refundAccountSVO.setAcnNo(svo.getDecodedSelectAcn());
        }

        PagingVO<RefundAccountRVO> refundAccountList = simpleMypageService.findRefundAccount(refundAccountSVO);

        RefundAccountRVO account = new RefundAccountRVO();

        if(refundAccountList != null && refundAccountList.getList() != null) {
            refundAccountList.getList().forEach(refundAccount -> {
                refundAccount.setMaskAcnNo(StringUtil.getMaskingAccNum(refundAccount.getAcnNo()));
            });

            account = refundAccountList.getList().get(0);
        }

        if(account != null) {
            for (GiftiShowPointSVO.PointRefundApplyParam pointRefundApplyParam : svo.getPointRefundApplyParamList()) {
                try {
                    Map<String, Object> apnRfnReqsMap = new HashMap<String, Object>();

                    //알파포인트 환불 요청 내역 알파포인트환불요청일련번호
                    String apnRfnReqsSeq = giftiShowAlphaPointMapper.getApnRfnReqsSeq();

                    apnRfnReqsMap.put("apnRfnReqsSeq", apnRfnReqsSeq);
                    /**
                    10 : 잔여포인트 계좌 환불 (60%이상 사용 시 수수료 3% 제외 환불)
                    20 : 기간만료 계좌 환불 (90% 환불)
                    30 : 기간만료 포인트 환불 (90% 환불)
                    40 : 기간만료 자동 환불 (90% 환불)
                     **/
                    apnRfnReqsMap.put("apnRfnWayCd", "10"); //알파포인트환불방법코드
                    apnRfnReqsMap.put("apnRfnReqsAmt", Integer.valueOf(pointRefundApplyParam.getUse_amount())); // 알파포인트환불요청금액
                    apnRfnReqsMap.put("apnRfnFeeAmt", Integer.valueOf(pointRefundApplyParam.getApnRfnFeeAmt()));  // 알파포인트환불수수료금액
                    apnRfnReqsMap.put("apnLsRfnAmt", Integer.valueOf(pointRefundApplyParam.getApnLsRfnAmt()));   // 알파포인트최종환불금액
                    apnRfnReqsMap.put("apnRfnArrDate", getTodayAddDays(14));   // 알파포인트환불예정일자
                    apnRfnReqsMap.put("apnRfnReqsStsCd", "0");   // 알파포인트환불상태코드, 0 : 요청접수, 1 : 요청승인, 2 : 요청반려, 3 : 환불완료
                    apnRfnReqsMap.put("acnNo", cipher.encrypt(account.getAcnNo()));   // 계좌번호
                    apnRfnReqsMap.put("cstId", svo.getCstId());
                    apnRfnReqsMap.put("instprId", pointRefundApplyParam.getLoggingInstprId());
                    apnRfnReqsMap.put("mdfprId", pointRefundApplyParam.getLoggingInstprId());
                    apnRfnReqsMap.put("gftsCstId", pointRefundApplyParam.getUser_id()); //기프티쇼고객ID
                    apnRfnReqsMap.put("bnId", account.getBnId()); //은행ID

                    // 알파포인트 환불 요청 내역 저장
                    giftiShowAlphaPointMapper.insertApnRfnReqs(apnRfnReqsMap);

                    // 포인트 환불 신청에 의한 차감
                    GiftiShowPointRVO giftiShowPointRVO = giftishowLogService.pointRefundApply(pointRefundApplyParam, svo.getCstId());

                    LOG.info("GiftishowAlphaPointApiServiceImpl refundRequest giftiShowPointRVO >>>>>>>>>>>>>>> {}", giftiShowPointRVO);

                    if (giftiShowPointRVO != null) {
                        LOG.info("GiftishowAlphaPointApiServiceImpl refundRequest giftiShowPointRVO.getResCode() >>>>>>>>>>>>>>> {}", giftiShowPointRVO.getResCode());
                        LOG.info("GiftishowAlphaPointApiServiceImpl refundRequest giftiShowPointRVO.getResMsg() >>>>>>>>>>>>>>> {}", giftiShowPointRVO.getResMsg());

                        resultMap.put("resCd", giftiShowPointRVO.getResCode());
                        resultMap.put("resMsg", giftiShowPointRVO.getResMsg());

                        if ("0000".equals(giftiShowPointRVO.getResCode())) {
                            // 알파포인트 환불 요청 내역 로그ID 업데이트
                            apnRfnReqsMap.put("logId", giftiShowPointRVO.getLogIdx());

                            giftiShowAlphaPointMapper.updateApnRfnReqsLogId(apnRfnReqsMap);
                        } else {
                            LOG.error("알파포인트 환불 신청 오류!!");

                            throw new CustomException("알파포인트 환불 신청 오류!!");
                        }
                    } else {
                        resultMap.put("resCd", "9998");
                        resultMap.put("resMsg", "포인트 환불 신청에 의한 차감 중 오류가 발생했습니다.");

                        LOG.error("알파포인트 환불 신청 오류!!");

                        throw new CustomException("알파포인트 환불 신청 오류!!");
                    }
                } catch (Exception e) {
                    LOG.error("알파포인트 환불 신청 오류!! {}", e.getMessage());

                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                }
            }
        } else {
            resultMap.put("resCd", "9999");
            resultMap.put("resMsg", "환불 계좌 조회 중 오류가 발생했습니다.");
        }

        return resultMap;
    }

    /**
     * 포인트충전(상품권 -> 포인트 전환 프로세스)
     *
     * @param payTransVO, pinNoList
     * @return Boolean
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public Boolean alphaPointCharge(PayTransVO payTransVO, List<String> pinNoList) throws RestException {
        LOG.info("GiftishowAlphaPointApiServiceImpl alphaPointCharge payTransVO >>>>>>>>>>>>>>> {}", payTransVO);
        LOG.info("GiftishowAlphaPointApiServiceImpl alphaPointCharge pinNoList >>>>>>>>>>>>>>> {}", pinNoList);

        Boolean alphaPointCharge = false;

        String logIdx = "";
        Map<String, Object> insertApnHngXMap = new HashMap<String, Object>();

        String pointResCode = "";

        List<GiftiShowPOSSuccessDto> blanceCheckerSuccessList = new ArrayList<>();

        GiftiShowPointSVO.PointAddParam pointAddParam = new GiftiShowPointSVO.PointAddParam();

        // 대표고객아이디 조회
        CustomerRVO customerRVO =  customerMapper.searchDlgCstIdByCstId(payTransVO.getCstId());
        LOG.info("GiftishowAlphaPointApiServiceImpl alphaPointCharge customerRVO >>>>>>>>>>>>>>> {}", customerRVO);

        String dlgCstId = customerRVO.getDlgCstId();
        LOG.info("GiftishowAlphaPointApiServiceImpl alphaPointCharge dlgCstId >>>>>>>>>>>>>>> {}", dlgCstId);

        pointAddParam.setUser_id(dlgCstId);
        pointAddParam.setLoggingApiExeTpVal("FO_PAY2PNT");
        pointAddParam.setAction_type("01");
        pointAddParam.setAction_type_detail("02");
        pointAddParam.setMemo("포인트 충전");
//        pointAddParam.setCharge_amount(String.valueOf(payTransVO.getRlTotalOrdAmt()));
        pointAddParam.setCharge_amount(payTransVO.getRlTotalOrdAmt().toPlainString());
        pointAddParam.setRequest_info1(payTransVO.getOrdId());
        pointAddParam.setOrdId(payTransVO.getOrdId());
        pointAddParam.setPrdId(payTransVO.getPrdId());
        pointAddParam.setRequest_info2("");
        pointAddParam.setRecharge_type_cd("06");
        pointAddParam.setLimit_end_dt(getLimitEndDt(5));
        pointAddParam.setPg_type_cd("01");
        pointAddParam.setPg_pay_type_cd("01".equals(payTransVO.getPayMnsCtlId()) ? "02" : "03"); //PG 결재 유형(PG로 충전한 경우 필수 )  01:휴대폰 , 02:신용카드, 03:계좌이체
        pointAddParam.setPay_sprton_cd("02");
        pointAddParam.setPay_status_cd("01");

        LOG.info("GiftishowAlphaPointApiServiceImpl alphaPointCharge pointAddParam >>>>>>>>>>>>>>> {}", pointAddParam);

        try {
            //포인트 적립 및 기프티쇼 로그
            GiftiShowPointRVO giftiShowPointRVO = giftishowLogService.pointAdd(pointAddParam);

            LOG.info("GiftishowAlphaPointApiServiceImpl alphaPointCharge giftiShowPointRVO >>>>>>>>>>>>>>> {}", giftiShowPointRVO);

            if(giftiShowPointRVO != null) {
                pointResCode = giftiShowPointRVO.getResCode();

                if("0000".equals(giftiShowPointRVO.getResCode())){
                    logIdx = giftiShowPointRVO.getLogIdx();

                    insertApnHngXMap.put("LOG_ID", logIdx);

                    // 알파포인트 처리내역 저장
                    String ordApnHngSeq = giftiShowAlphaPointMapper.getOrdApnHngSequenceNo();	//알파포인트처리내역 알파포인트처리일련번호.

                    insertApnHngXMap.put("NEW_APN_HNG_SEQ", ordApnHngSeq);
                    insertApnHngXMap.put("APN_HNG_CLSF_CD", "100");
                    insertApnHngXMap.put("APN_HNG_DTL_CD", "101");
                    insertApnHngXMap.put("DSPSR_ID", pointAddParam.getUser_id());
                    insertApnHngXMap.put("CST_ID", pointAddParam.getUser_id());
                    insertApnHngXMap.put("ORD_ID", payTransVO.getOrdId());
                    insertApnHngXMap.put("PRD_ID", payTransVO.getPrdId());
                    insertApnHngXMap.put("ECPN_PIN_NO", "");
                    insertApnHngXMap.put("VCHR_AMT", Integer.valueOf(pointAddParam.getCharge_amount()));
                    insertApnHngXMap.put("INSTPR_ID", pointAddParam.getUser_id());
                    insertApnHngXMap.put("MDFPR_ID", pointAddParam.getUser_id());
                    insertApnHngXMap.put("HNG_RSL_CD_VAL", giftiShowPointRVO.getResCode());
                    insertApnHngXMap.put("HNG_RSL_CNN", giftiShowPointRVO.getResMsg());

                    LOG.info("GiftishowAlphaPointApiServiceImpl alphaPointCharge insertApnHngXMap >>>>>>>>>>>>>>> {}", insertApnHngXMap);

                    giftiShowAlphaPointMapper.insertApnHngX(insertApnHngXMap);

                    for(String pinNo: pinNoList) {
                        BigDecimal divided = payTransVO.getRlTotalOrdAmt().divide(BigDecimal.valueOf(pinNoList.size()), 0, RoundingMode.DOWN);

                        String requestAmount = divided.toPlainString();

                        // 상품권 전환 POS시스템 (0459) 및 기프티쇼 로그
                        GiftiShowPOSBalanceCheckerSVO giftiShowPOSBalanceCheckerSVO = new GiftiShowPOSBalanceCheckerSVO();
                        giftiShowPOSBalanceCheckerSVO.setPos_fun_type("02");
                        giftiShowPOSBalanceCheckerSVO.setReceiver_chk_type("2");
                        giftiShowPOSBalanceCheckerSVO.setNum_input_type("1");
                        giftiShowPOSBalanceCheckerSVO.setPin_no(pinNo);
                        giftiShowPOSBalanceCheckerSVO.setRequest_amount(requestAmount);
                        giftiShowPOSBalanceCheckerSVO.setCstId(pointAddParam.getUser_id());
                        giftiShowPOSBalanceCheckerSVO.setLoggingApiExeTpVal("FO_PAY2PNT");
                        giftiShowPOSBalanceCheckerSVO.setOrdId(payTransVO.getOrdId());
                        giftiShowPOSBalanceCheckerSVO.setPrdId(payTransVO.getPrdId());

                        LOG.info("GiftishowAlphaPointApiServiceImpl alphaPointCharge giftiShowPOSBalanceCheckerSVO >>>>>>>>>>>>>>> {}", giftiShowPOSBalanceCheckerSVO);

                        GiftiShowPOSBalanceCheckerRVO giftiShowPOSBalanceCheckerRVO = giftishowLogService.blanceChecker(giftiShowPOSBalanceCheckerSVO);

                        LOG.info("GiftishowAlphaPointApiServiceImpl alphaPointCharge giftiShowPOSBalanceCheckerRVO >>>>>>>>>>>>>>> {}", giftiShowPOSBalanceCheckerRVO);

                        if(giftiShowPOSBalanceCheckerRVO != null) {

                            if("0000".equals(giftiShowPOSBalanceCheckerRVO.getResCode())){
                                String apprvNo = giftiShowPOSBalanceCheckerRVO.getApprvNo();

                                GiftiShowPOSSuccessDto success = new GiftiShowPOSSuccessDto();
                                success.setApprvNo(apprvNo);
                                success.setPinNo(pinNo);
                                success.setRequestAmount(requestAmount);

                                blanceCheckerSuccessList.add(success);

                                // 알파포인트 처리상세 저장
                                Map<String, Object> insertApnHngDMap = new HashMap<String, Object>();
                                insertApnHngDMap.put("NEW_APN_HNG_SEQ", ordApnHngSeq);
                                insertApnHngDMap.put("ECPN_PIN_NO", pinNo);
                                insertApnHngDMap.put("PRD_ID", payTransVO.getPrdId());
                                insertApnHngDMap.put("LOG_ID", logIdx);
                                insertApnHngDMap.put("TRST_ID_VAL", apprvNo);
                                insertApnHngDMap.put("VCHR_AMT", Integer.valueOf(pointAddParam.getCharge_amount()) / pinNoList.size());
                                insertApnHngDMap.put("HNG_RSL_CD_VAL", giftiShowPOSBalanceCheckerRVO.getResCode());
                                insertApnHngDMap.put("HNG_RSL_CNN", giftiShowPOSBalanceCheckerRVO.getResMsg());
                                insertApnHngDMap.put("INSTPR_ID", pointAddParam.getUser_id());
                                insertApnHngDMap.put("MDFPR_ID", pointAddParam.getUser_id());

                                LOG.info("GiftishowAlphaPointApiServiceImpl alphaPointCharge insertApnHngDMap >>>>>>>>>>>>>>> {}", insertApnHngDMap);

                                giftiShowAlphaPointMapper.insertApnHngD(insertApnHngDMap);

                                alphaPointCharge = true;
                            }else{
                                LOG.error("포인트충전(상품권 -> 포인트 전환 프로세스) 상품권 전환 오류!!");

                                throw new CustomException("포인트충전(상품권 -> 포인트 전환 프로세스) 상품권 전환 오류!!");
                            }
                        }else{
                            LOG.error("포인트충전(상품권 -> 포인트 전환 프로세스) 상품권 전환 오류!!");

                            throw new CustomException("포인트충전(상품권 -> 포인트 전환 프로세스) 상품권 전환 오류!!");
                        }
                    }
                }else{
                    LOG.error("포인트충전(상품권 -> 포인트 전환 프로세스) 포인트 적립 오류!!");

                    throw new CustomException("포인트충전(상품권 -> 포인트 전환 프로세스) 포인트 적립 오류!!");
                }
            }else{
                LOG.error("포인트충전(상품권 -> 포인트 전환 프로세스) 포인트 적립 오류!!");

                throw new CustomException("포인트충전(상품권 -> 포인트 전환 프로세스) 포인트 적립 오류!!");
            }
        } catch (Exception e) {
            LOG.error("포인트충전(상품권 -> 포인트 전환 프로세스) 오류!! {}",e.getMessage());

            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();

            alphaPointCharge = false;

            // 포인트 적립을 성공했을 경우 포인트 적립을 취소
            if("0000".equals(pointResCode)){
                GiftiShowPointSVO.PointAddCancelParam pointAddCancelParam = new GiftiShowPointSVO.PointAddCancelParam();
                pointAddCancelParam.setUser_id(dlgCstId);
                pointAddCancelParam.setLoggingApiExeTpVal("FO_PNT2PAY");
                pointAddCancelParam.setAction_type("02");
                pointAddCancelParam.setAction_type_detail("03");
                pointAddCancelParam.setMemo("포인트 충전취소");
                pointAddCancelParam.setCancel_amount(pointAddParam.getCharge_amount());
                pointAddCancelParam.setRequest_info1(payTransVO.getOrdId());
                pointAddCancelParam.setRequest_info2("");
                pointAddCancelParam.setLog_idx(logIdx);
                pointAddCancelParam.setOrdId(payTransVO.getOrdId());
                pointAddCancelParam.setPrdId(payTransVO.getPrdId());

                giftishowLogService.pointAddCancel(pointAddCancelParam);
            }

            // 상품권 교환을 성공했을 경우 상품권 취소
            for(GiftiShowPOSSuccessDto giftiShowPOSSuccessDto: blanceCheckerSuccessList) {
                GiftiShowPOSBalanceCheckerSVO giftiShowPOSBalanceCheckerSVO = new GiftiShowPOSBalanceCheckerSVO();
                giftiShowPOSBalanceCheckerSVO.setPos_fun_type("03");
                giftiShowPOSBalanceCheckerSVO.setReceiver_chk_type("2");
                giftiShowPOSBalanceCheckerSVO.setNum_input_type("1");
                giftiShowPOSBalanceCheckerSVO.setPin_no(giftiShowPOSSuccessDto.getPinNo());
                giftiShowPOSBalanceCheckerSVO.setRequest_amount(giftiShowPOSSuccessDto.getRequestAmount());
                giftiShowPOSBalanceCheckerSVO.setCstId(pointAddParam.getUser_id());
                giftiShowPOSBalanceCheckerSVO.setLoggingApiExeTpVal("FO_PAY2PNT");
                giftiShowPOSBalanceCheckerSVO.setApprovement_no(giftiShowPOSSuccessDto.getApprvNo());
                giftiShowPOSBalanceCheckerSVO.setOrdId(payTransVO.getOrdId());
                giftiShowPOSBalanceCheckerSVO.setPrdId(payTransVO.getPrdId());

                giftishowLogService.blanceChecker(giftiShowPOSBalanceCheckerSVO);
            }
        }
        return alphaPointCharge;
    }

    /**
     * 포인트 취소 클릭 시 상품권 취소
     *
     * @param giftiShowPOSBalanceCheckerSVO
     * @return Boolean
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public RestResponse<GiftiShowPOSBalanceCheckerRVO> blanceCheckerReturnRest(GiftiShowPOSBalanceCheckerSVO giftiShowPOSBalanceCheckerSVO) throws RestException {
        return giftishowLogService.blanceCheckerReturnRest(giftiShowPOSBalanceCheckerSVO);
    }

    /**
     * 포인트 취소 클릭 시 포인트 취소
     *
     * @param pointAddCancelParam
     * @return Boolean
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public RestResponse<GiftiShowPointRVO> pointAddCancelReturnRest(GiftiShowPointSVO.PointAddCancelParam pointAddCancelParam, List<GiftiShowApnHngRVO> ordApnHngDList) throws RestException {
        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();

        GiftiShowPointRVO giftiShowPointRVO = new GiftiShowPointRVO();

        Map<String, Object> insertApnHngXMap = new HashMap<String, Object>();

        String logIdx = "";
        try {
            restResponse = giftishowLogService.pointAddCancelReturnRest(pointAddCancelParam);
            giftiShowPointRVO = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

            if(giftiShowPointRVO != null) {
                if("0000".equals(giftiShowPointRVO.getResCode())){
                    logIdx = giftiShowPointRVO.getLogIdx();

                    insertApnHngXMap.put("LOG_ID", logIdx);

                    // 알파포인트 처리내역 저장
                    String ordApnHngSeq = giftiShowAlphaPointMapper.getOrdApnHngSequenceNo();	//알파포인트처리내역 알파포인트처리일련번호.

                    insertApnHngXMap.put("NEW_APN_HNG_SEQ", ordApnHngSeq);
                    insertApnHngXMap.put("APN_HNG_CLSF_CD", "110");
                    insertApnHngXMap.put("APN_HNG_DTL_CD", "111");
                    insertApnHngXMap.put("DSPSR_ID", pointAddCancelParam.getUser_id());
                    insertApnHngXMap.put("CST_ID", pointAddCancelParam.getUser_id());
                    insertApnHngXMap.put("ORD_ID", pointAddCancelParam.getOrdId());
                    insertApnHngXMap.put("PRD_ID", pointAddCancelParam.getPrdId());
                    insertApnHngXMap.put("ECPN_PIN_NO", "");
                    insertApnHngXMap.put("VCHR_AMT", Integer.valueOf(pointAddCancelParam.getCancel_amount()));
                    insertApnHngXMap.put("INSTPR_ID", pointAddCancelParam.getUser_id());
                    insertApnHngXMap.put("MDFPR_ID", pointAddCancelParam.getUser_id());
                    insertApnHngXMap.put("HNG_RSL_CD_VAL", giftiShowPointRVO.getResCode());
                    insertApnHngXMap.put("HNG_RSL_CNN", giftiShowPointRVO.getResMsg());

                    giftiShowAlphaPointMapper.insertApnHngX(insertApnHngXMap);

                    for (GiftiShowApnHngRVO apnHngRVO : ordApnHngDList) {
                        // 알파포인트 처리상세 저장
                        Map<String, Object> insertApnHngDMap = new HashMap<String, Object>();
                        insertApnHngDMap.put("NEW_APN_HNG_SEQ", ordApnHngSeq);
                        insertApnHngDMap.put("ECPN_PIN_NO", apnHngRVO.getEcpnPinNo());
                        insertApnHngDMap.put("PRD_ID", pointAddCancelParam.getPrdId());
                        insertApnHngDMap.put("LOG_ID", logIdx);
                        insertApnHngDMap.put("TRST_ID_VAL", apnHngRVO.getTrstIdVal());
                        insertApnHngDMap.put("VCHR_AMT", Integer.valueOf(apnHngRVO.getVchrAmt()));
                        insertApnHngDMap.put("HNG_RSL_CD_VAL", apnHngRVO.getResCode());
                        insertApnHngDMap.put("HNG_RSL_CNN", apnHngRVO.getResMsg());
                        insertApnHngDMap.put("INSTPR_ID", pointAddCancelParam.getUser_id());
                        insertApnHngDMap.put("MDFPR_ID", pointAddCancelParam.getUser_id());

                        giftiShowAlphaPointMapper.insertApnHngD(insertApnHngDMap);
                    }
                }
            }
        } catch (Exception e) {
            LOG.error("포인트 취소 클릭 시 포인트 취소 오류!! {}",e.getMessage());

            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        }

        return restResponse;
    }

    /**
     * 포인트 전체 취소(포인트 차감 취소)
     *
     * @param pointUseCancelParam
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public RestResponse<GiftiShowPointRVO> pointUseCancel(GiftiShowPointSVO.PointUseCancelParam pointUseCancelParam) throws RestException {

        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();
        restResponse = giftishowLogService.pointUseCancelReturnRest(pointUseCancelParam);

        return restResponse;
    }

    /**
     * 포인트 부분 취소(포인트 차감 취소)
     *
     * @param pointUsePartCancelParam
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public RestResponse<GiftiShowPointRVO> pointUsePartCancel(GiftiShowPointSVO.PointUsePartCancelParam pointUsePartCancelParam) throws RestException {
        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();
        return giftishowLogService.pointUsePartCancelReturnRest(pointUsePartCancelParam);
    }

    /**
     * 신용카드 관리 ID 정보 조회
     *
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    public MypageOrderRVO getCardCdInfo() throws RestException {
        MypageOrderRVO rvo = new MypageOrderRVO();
        rvo.setCardCodeList(orderMapper.selectCardCdInfo());

        return rvo;
    }

    /**
     * 포인트 취소 클릭 시 포인트 취소 실패시 원복
     *
     * @param ordApnHngDList
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public void pointAddCancelFailRestore(List<GiftiShowApnHngRVO> ordApnHngDList) throws RestException {
//        LOG.info("GiftishowAlphaPointApiServiceImpl pointAddCancelFailRestore pointAddCancelParam >>>>>>>>>>>>>>> {}", pointAddCancelParam);
        LOG.info("GiftishowAlphaPointApiServiceImpl pointAddCancelFailRestore ordApnHngDList >>>>>>>>>>>>>>> {}", ordApnHngDList);
//        LOG.info("GiftishowAlphaPointApiServiceImpl pointAddCancelFailRestore ecouponCancelSucessList >>>>>>>>>>>>>>> {}", ecouponCancelSucessList);


        //e쿠폰 발행취소 성공 리스트들 -> 다시 발생으로
//        if(ecouponCancelSucessList.size() > 0){
//
//        }

        // 알파포인트 상품권 전환 취소 성공 리스트들 -> 다시 전환으로
        for (GiftiShowApnHngRVO ordApnHng : ordApnHngDList) {
            LOG.info("GiftishowAlphaPointApiServiceImpl pointAddCancelFailRestore ordApnHng >>>>>>>>>>>>>>> {}", ordApnHng);

            // 상품권 전환 POS시스템 (0459) 및 기프티쇼 로그
            GiftiShowPOSBalanceCheckerSVO giftiShowPOSBalanceCheckerSVO = new GiftiShowPOSBalanceCheckerSVO();
            giftiShowPOSBalanceCheckerSVO.setPos_fun_type("02");
            giftiShowPOSBalanceCheckerSVO.setReceiver_chk_type("2");
            giftiShowPOSBalanceCheckerSVO.setNum_input_type("1");
            giftiShowPOSBalanceCheckerSVO.setPin_no(ordApnHng.getEcpnPinNo());
            giftiShowPOSBalanceCheckerSVO.setRequest_amount(ordApnHng.getVchrAmt());
            giftiShowPOSBalanceCheckerSVO.setCstId(ordApnHng.getCstId());
            giftiShowPOSBalanceCheckerSVO.setLoggingApiExeTpVal("FO_PAY2PNT");
            giftiShowPOSBalanceCheckerSVO.setOrdId(ordApnHng.getOrdId());
            giftiShowPOSBalanceCheckerSVO.setPrdId(ordApnHng.getPrdId());

            LOG.info("GiftishowAlphaPointApiServiceImpl pointAddCancelFailRestore giftiShowPOSBalanceCheckerSVO >>>>>>>>>>>>>>> {}", giftiShowPOSBalanceCheckerSVO);

            GiftiShowPOSBalanceCheckerRVO giftiShowPOSBalanceCheckerRVO = giftishowLogService.blanceChecker(giftiShowPOSBalanceCheckerSVO);

            LOG.info("GiftishowAlphaPointApiServiceImpl pointAddCancelFailRestore giftiShowPOSBalanceCheckerRVO >>>>>>>>>>>>>>> {}", giftiShowPOSBalanceCheckerRVO);

            if(giftiShowPOSBalanceCheckerRVO != null) {

                if("0000".equals(giftiShowPOSBalanceCheckerRVO.getResCode())){
                    String apprvNo = giftiShowPOSBalanceCheckerRVO.getApprvNo();

                    LOG.info("GiftishowAlphaPointApiServiceImpl pointAddCancelFailRestore apprvNo >>>>>>>>>>>>>>> {}", apprvNo);

                    // 알파포인트 처리상세 트랜잭션ID값 업데이트
                    Map<String, Object> updateApnHngDMap = new HashMap<String, Object>();
                    updateApnHngDMap.put("apnHngSeq", ordApnHng.getApnHngSeq());
                    updateApnHngDMap.put("ecpnPinNo", ordApnHng.getEcpnPinNo());
                    updateApnHngDMap.put("trstIdVal", apprvNo);
                    updateApnHngDMap.put("mdfprId", ordApnHng.getCstId());

                    giftiShowAlphaPointMapper.updateApnHngDTrstIdVal(updateApnHngDMap);
                }else{
                    LOG.error("포인트 취소 클릭 시 포인트 취소 실패시 원복 상품권 전환 오류!");
                }
            }else{
                LOG.error("포인트 취소 클릭 시 포인트 취소 실패시 원복 상품권 전환 오류!!");
            }

        }

        // 알파포인트 취소 성공 -> 다시 알파포인트 충전으로
//        if("Y".equals(pointAddCancelParam.getPointAddCancelSuecssYn())){
//
//        }
    }

    /**
     * (구)알파포인트 -> (신)알파포인트 적립
     *
     * @param pointAddParam
     * @return Boolean
     * @exception
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public Boolean convertOldPointsToNew(GiftiShowPointSVO.PointAddParam pointAddParam) throws RestException {
        Boolean result = false;

        String logIdx = "";
        String pointResCode = "";
        String pointResMsg = "";

//        pointAddParam.setLimit_end_dt(getLimitEndDt(5));

        try {
            Map<String, Object> insertApnHngXMap = new HashMap<String, Object>();

            // 포인트 적립
            GiftiShowPointRVO giftiShowPointRVO = giftishowLogService.pointAdd(pointAddParam);

            if(giftiShowPointRVO != null) {
                pointResCode = giftiShowPointRVO.getResCode();
                pointResMsg = giftiShowPointRVO.getResMsg();
                logIdx = giftiShowPointRVO.getLogIdx();

                if("0000".equals(giftiShowPointRVO.getResCode())){
                    insertApnHngXMap.put("HNG_RSL_CD_VAL", pointResCode);
                    insertApnHngXMap.put("HNG_RSL_CNN", pointResMsg);

                    // 알파포인트 처리내역 저장
                    String ordApnHngSeq = giftiShowAlphaPointMapper.getOrdApnHngSequenceNo();	//알파포인트처리내역 알파포인트처리일련번호.

                    insertApnHngXMap.put("NEW_APN_HNG_SEQ", ordApnHngSeq);
                    insertApnHngXMap.put("APN_HNG_CLSF_CD", "100");
                    insertApnHngXMap.put("APN_HNG_DTL_CD", "102");
                    insertApnHngXMap.put("DSPSR_ID", pointAddParam.getUser_id());
                    insertApnHngXMap.put("CST_ID", pointAddParam.getUser_id());
//                        insertApnHngXMap.put("ORD_ID", apnHngInfo.get("ORD_ID"));
//                        insertApnHngXMap.put("PRD_ID", apnHngInfo.get("PRD_ID"));
                    insertApnHngXMap.put("LOG_ID", logIdx);
                    insertApnHngXMap.put("ECPN_PIN_NO", pointAddParam.getRequest_info1());
                    insertApnHngXMap.put("VCHR_AMT", Integer.valueOf(pointAddParam.getCharge_amount()));
                    insertApnHngXMap.put("INSTPR_ID", pointAddParam.getUser_id());
                    insertApnHngXMap.put("MDFPR_ID", pointAddParam.getUser_id());

                    giftiShowAlphaPointMapper.insertApnHngX(insertApnHngXMap);

                    result = true;
                }else{
                    LOG.error("(구)알파포인트 -> (신)알파포인트 적립 오류!!");

                    throw new CustomException("(구)알파포인트 -> (신)알파포인트 적립 오류!!");
                }
            }else{
                LOG.error("(구)알파포인트 -> (신)알파포인트 적립 오류!!");

                throw new CustomException("(구)알파포인트 -> (신)알파포인트 적립 오류!!");
            }
        } catch (Exception e) {
            LOG.error("(구)알파포인트 -> (신)알파포인트 적립 오류!! {}",e.getMessage());

            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();

            result = false;
        }

        return result;
    }

    /**
     * 전시공통정보관리 maxPoint 조회
     *
     * @return GiftiShowPointRVO
     * @exception
     */
    @Override
    public int getMaxPoint() throws RestException {
        int maxPoint = giftiShowAlphaPointMapper.getMaxPoint();

        return maxPoint;
    }

    public static String getLimitEndDt(int addYear) {
        LocalDate today = LocalDate.now();
        LocalDate futureDate = today.plusYears(addYear);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        return futureDate.format(formatter);
    }

    public static String getTodayAddDays(int addDay) {
        LocalDate today = LocalDate.now();
        LocalDate targetDate = today.plusDays(addDay);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        return targetDate.format(formatter);
    }
}
