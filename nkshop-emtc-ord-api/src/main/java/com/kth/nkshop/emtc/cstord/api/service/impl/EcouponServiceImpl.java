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

package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.GiftiShowMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderPayMapper;
import com.kth.nkshop.emtc.cstord.api.service.CustomerService;
import com.kth.nkshop.emtc.cstord.api.service.EcouponService;
import com.kth.nkshop.emtc.domain.common.MhowsResponse;
import com.kth.nkshop.emtc.domain.common.MhowsResult;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowLogSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMBSResendSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMBSResponseRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMBSTestSendSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.Valid;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 1. 22.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 22.    JoHyunChul        최초작성
 *      </pre>
 */

@Service
public class EcouponServiceImpl implements EcouponService {
    private static final Logger LOG = LoggerFactory.getLogger(EcouponServiceImpl.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;
    
    @Autowired
    private RestUtil restUtil;

    @Autowired
    private GiftiShowMapper giftiShowMapper;

    @Autowired
    private CustomerService customerService;

    @Autowired
    protected OrderPayMapper orderPayMapper;

    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.cstord.api.service.EcouponService#authUser(com.kth.nkshop.emtc.domain.ord.ecoupon.AuthUserSVO)
    */
    @Override
    public boolean authUser(@Valid AuthUserSVO svo) throws RestException {
        LOG.info("EcouponServiceImpl authUser svo : {}", svo);

        boolean result = false;
        RestResponse<?> restResponse = new RestResponse<>();

        try {
            if(CommonConstants.SPRING_PROFILES_ACTIVE_LOCAL.equals(System.getProperty(CommonConstants.SPRING_PROFILES_ACTIVE))){
                result = true;
            }else {
                if (StringUtil.isEmptyOrWhitespace(svo.getCtn())) {
                    throw new RestException(HttpStatus.BAD_REQUEST, "전화번호는 필수값입니다.");
                }
                String url = gatewayUrl + "/ecouponOrder/authUser";
                restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();

                LOG.info("EcouponServiceImpl authUser restResponse : {}", restResponse);

                if ("200".equals(restResponse.getResultCode())) {
                    result = true;
                }
            }
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return result;
    }

    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.cstord.api.service.EcouponService#requestEcoupon(com.kth.nkshop.emtc.domain.ord.ecoupon.RequestEcouponSVO)
    */
    @SuppressWarnings("unchecked")
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public MhowsRequestResponse requestEcoupon(@Valid RequestEcouponSVO svo) throws RestException {
        LOG.info("EcouponServiceImpl requestEcoupon svo : {}", svo);

    	MhowsRequestResponse rvo = new MhowsRequestResponse();
        RestResponse<MhowsRequestResponse> restResponse = new RestResponse<>();
        
        // 신규 기쇼상품 여부
        if (svo.getPrdId() != null) {
        	Map<String,String> param = new HashMap<String,String>();
        	param.put("prdId", svo.getPrdId());
        	int prdCnt = giftiShowMapper.selectGftsPrdCountByPrdId(param);
        	if (prdCnt == 0) {
        		svo.setGftsMstPrdYn("N");
        	}
        	else {
        		svo.setGftsMstPrdYn("Y");
        	}
        }
        else {
        	svo.setGftsMstPrdYn("N");
        }
        
        // 기프티쇼 로그
        GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();
        giftiShowLogSVO.setGftsLogNo(this.selectLogNo());
        giftiShowLogSVO.setLinkClsfVal("MBS");		            // 연동유형값
        giftiShowLogSVO.setApiCdVal("request");                 // API 코드값
        giftiShowLogSVO.setApiExeTpVal(CodeConstants.GIFTISHOWLOG_API_EXE_TP_VAL_FO_ORDER);				// API 실행구분값
        giftiShowLogSVO.setCstId(svo.getUserId());				// 고객ID
        giftiShowLogSVO.setEcpnPinNo(null);			     		// E쿠폰PIN번호
        giftiShowLogSVO.setTrstIdVal(svo.getTrId());			// 트랜잭션ID값
        giftiShowLogSVO.setOrdId(svo.getOrdId());				// 주문ID
        giftiShowLogSVO.setPrdId(svo.getPrdId());				// 상품ID
        giftiShowLogSVO.setReqsAmt(null);			 			// 요청금액
        giftiShowLogSVO.setReqsTrnsMsgCnn(svo.toString());		// 요청전문내용
        giftiShowLogSVO.setInstprId(svo.getInstprId());     	// 등록자ID
        giftiShowLogSVO.setMdfprId(svo.getMdfprId());

        try {
            giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[MMS발송 (request) EcouponServiceImpl requestEcoupon insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }
        
        try {
            String url = gatewayUrl + "/ecouponOrder/requestEcoupon";
            restResponse = (RestResponse<MhowsRequestResponse>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();
            LOG.info("EcouponServiceImpl requestEcoupon restResponse : {}", restResponse);
            rvo = objectMapper.convertValue(restResponse.getData(), MhowsRequestResponse.class);
            LOG.info("EcouponServiceImpl requestEcoupon rvo : {}", rvo);
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        finally {
	        try {
		        if (rvo != null && rvo.getResult() != null) {
		            // AnsMsgCnn 사이즈가 10이 넘어가면 AnsMsgCnn에 넣는다.
		            if (rvo.getResult().getCode().length() > 10) {
		                // log update data  
		                giftiShowLogSVO.setAnsMsgCnn(rvo.getResult().getCode() + ":" + rvo.getResult().getReason());
		                giftiShowLogSVO.setAnsTrnsMsgCnn(rvo.toString());
		            } else {
		                // log update data
		                giftiShowLogSVO.setAnsMsgCnn(rvo.getResult().getReason()); // 응답메시지내용
		                giftiShowLogSVO.setAnsCdVal(rvo.getResult().getCode());    // 응답코드값
		                giftiShowLogSVO.setAnsTrnsMsgCnn(rvo.toString());          // 응답전문내용
		            }
		        }else{
		            giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage()); // 응답메시지내용
		            giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());	   // 응답코드값
		        }
	        
	            giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
	        } catch (Exception e) {
	            LOG.error("[결제 취소 정보 전달 매체연동 (cancelPayCdet) updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
	        }
        }
        
        return rvo;
    }

    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.cstord.api.service.EcouponService#resendEcoupon(com.kth.nkshop.emtc.domain.ord.ecoupon.ResendEcouponSVO)
    */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public RestResponse<?> resendEcoupon(@Valid ResendEcouponSVO svo) throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();
        GiftiShowMBSResponseRVO giftiShowMBSResponseRVO = new GiftiShowMBSResponseRVO();

        MhowsRequestResponse rvo = new MhowsRequestResponse();
        MhowsResult mhowsResult = new MhowsResult();
        
        // 선물함일때는 mdcode를 판단해서 넘어옴
        if (!"FO_PRESENT".equals(svo.getApiExeTpVal())) {
	        // 신규 기쇼상품 여부
	        if (svo.getTrId() != null) {
	        	Map<String,String> param = new HashMap<String,String>();
	        	param.put("trId", svo.getTrId());
	        	int prdCnt = giftiShowMapper.selectGftsPrdCountByTrId(param);
	        	if (prdCnt == 0) {
	        		svo.setGftsMstPrdYn("N");
	        	}
	        	else {
	        		svo.setGftsMstPrdYn("Y");
	        	}
	        }
	        else {
	        	svo.setGftsMstPrdYn("N");
	        }
        }
        
        // 기프티쇼 로그
        GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();
        giftiShowLogSVO.setGftsLogNo(this.selectLogNo());
        giftiShowLogSVO.setLinkClsfVal("MBS");		            // 연동유형값
        giftiShowLogSVO.setApiCdVal("0454");                    // API 코드값
        giftiShowLogSVO.setApiExeTpVal(svo.getApiExeTpVal());	// API 실행구분값
        giftiShowLogSVO.setCstId(svo.getCstId());	            // 고객ID
        giftiShowLogSVO.setEcpnPinNo(null);			     		// E쿠폰PIN번호
        giftiShowLogSVO.setTrstIdVal(svo.getTrId());			// 트랜잭션ID값
        giftiShowLogSVO.setOrdId(svo.getOrdId());				// 주문ID
        giftiShowLogSVO.setPrdId(null);				            // 상품ID
        giftiShowLogSVO.setReqsAmt(null);			 			// 요청금액
        giftiShowLogSVO.setReqsTrnsMsgCnn(svo.toString());		// 요청전문내용
        giftiShowLogSVO.setInstprId(svo.getInstprId());     	// 등록자ID
        giftiShowLogSVO.setMdfprId(svo.getMdfprId());

        try {
            giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[재발송 (resendEcoupon) EcouponServiceImpl resendEcoupon insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }
        
        try {
            if(StringUtil.isEmptyOrWhitespace(svo.getTrId())) {
                throw new RestException(HttpStatus.BAD_REQUEST, "고유ID는 필수값입니다.");
            }

            GiftiShowMBSResendSVO giftiShowMBSResendSVO = new GiftiShowMBSResendSVO();
            giftiShowMBSResendSVO.setApiCode("0454");
            giftiShowMBSResendSVO.setTr_id(svo.getTrId());
            giftiShowMBSResendSVO.setSms_flag(svo.getSmsFlag());
            giftiShowMBSResendSVO.setLoggingApiExeTpVal("FO_CLAIM");

//            restResponse = (RestResponse<GiftiShowMBSResponseRVO>) restUtil.sendPOSTRestFul( gatewayUrl + "/giftishowmbs/resend", giftiShowMBSResendSVO, RestResponse.class, restUtil.getHeader()).getBody();
//            giftiShowMBSResponseRVO = objectMapper.convertValue(restResponse.getData(), GiftiShowMBSResponseRVO.class);

            String url = gatewayUrl + "/ecouponOrder/resendEcoupon";
            restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();
            mhowsResult = objectMapper.convertValue(restResponse.getData(), MhowsResult.class);
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        finally {
	        try {
		        if (mhowsResult != null) {
		            // AnsMsgCnn 사이즈가 10이 넘어가면 AnsMsgCnn에 넣는다.
		            if (mhowsResult.getCode().length() > 10) {
		                // log update data
		                giftiShowLogSVO.setAnsMsgCnn(mhowsResult.getCode() + ":" + mhowsResult.getReason());
		                giftiShowLogSVO.setAnsTrnsMsgCnn(mhowsResult.toString());
		                giftiShowLogSVO.setAnsCdVal("9999");
		            } else {
		                // log update data
		                giftiShowLogSVO.setAnsMsgCnn(mhowsResult.getReason()); // 응답메시지내용
		                giftiShowLogSVO.setAnsCdVal(mhowsResult.getCode());    // 응답코드값
		                giftiShowLogSVO.setAnsTrnsMsgCnn(mhowsResult.toString());          // 응답전문내용
		            }
		        }else{
		            giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage()); // 응답메시지내용
		            giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());	   // 응답코드값
		        }

//                if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
//                    // 쿠폰재전송 성공
//                    if("0000".equals(giftiShowMBSResponseRVO.getResCode())){
//                        // log update data
//                        giftiShowLogSVO.setAnsMsgCnn(giftiShowMBSResponseRVO.getResMsg());
//                        giftiShowLogSVO.setAnsCdVal(giftiShowMBSResponseRVO.getResCode());
//                        giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowMBSResponseRVO.toString());
//
//                    }else{
//                        // AnsMsgCnn 사이즈가 10이 넘어가면 AnsMsgCnn에 넣는다.
//                        if(giftiShowMBSResponseRVO.getResCode().length() > 10){
//                            // log update data
//                            giftiShowLogSVO.setAnsMsgCnn(giftiShowMBSResponseRVO.getResCode() + ":" + giftiShowMBSResponseRVO.getResMsg());
//                            giftiShowLogSVO.setAnsCdVal("9999");
//                            giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowMBSResponseRVO.toString());
//                        }else{
//                            // log update data
//                            giftiShowLogSVO.setAnsMsgCnn(giftiShowMBSResponseRVO.getResMsg());
//                            giftiShowLogSVO.setAnsCdVal(giftiShowMBSResponseRVO.getResCode());
//                            giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowMBSResponseRVO.toString());
//                        }
//                    }
//
//                }else{
//                    // log update data
//                    giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());
//                    giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());
//                }
	        
	            giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
	        } catch (Exception e) {
	            LOG.error("[재발송 (resendEcoupon) EcouponServiceImpl updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
	        }
        }
        return restResponse;
    }

    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.cstord.api.service.EcouponService#getEcouponStatus(com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponStatusSVO)
    */
    @Override
    public RestResponse<?> getEcouponStatus(@Valid EcouponStatusSVO svo) throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();
        
        // 신규 기쇼상품 여부
        if (svo.getTrId() != null) {
        	Map<String,String> param = new HashMap<String,String>();
        	param.put("trId", svo.getTrId());
        	int prdCnt = giftiShowMapper.selectGftsPrdCountByTrId(param);
        	if (prdCnt == 0) {
        		svo.setGftsMstPrdYn("N");
        	}
        	else {
        		svo.setGftsMstPrdYn("Y");
        	}
        }
        else {
        	svo.setGftsMstPrdYn("N");
        }
        
        try {
            if(StringUtil.isEmptyOrWhitespace(svo.getTrId())) {
                throw new RestException(HttpStatus.BAD_REQUEST, "고유ID는 필수값입니다.");
            }
            String url = gatewayUrl + "/ecouponOrder/getEcouponStatus";
            restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return restResponse;
    }

    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.cstord.api.service.EcouponService#cancelEcoupon(com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponCancelSVO)
    */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public RestResponse<?> cancelEcoupon(@Valid EcouponCancelSVO svo) throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();
        MhowsResponse<MhowsResult> rvo = new MhowsResponse<MhowsResult>();
        
        // 신규 기쇼상품 여부
        if (svo.getOrdId() != null) {
        	Map<String,String> param = new HashMap<String,String>();
        	param.put("ordId", svo.getOrdId());
        	int prdCnt = giftiShowMapper.selectGftsPrdCountByOrdId(param);
        	if (prdCnt == 0) {
        		svo.setGftsMstPrdYn("N");
        	}
        	else {
        		svo.setGftsMstPrdYn("Y");
        	}
        }
        else {
        	svo.setGftsMstPrdYn("N");
        }
        
        // 기프티쇼 로그
        GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();
        giftiShowLogSVO.setGftsLogNo(this.selectLogNo());
        giftiShowLogSVO.setLinkClsfVal("MBS");		            // 연동유형값
        giftiShowLogSVO.setApiCdVal("coupon_cancel");          // API 코드값
        giftiShowLogSVO.setApiExeTpVal("FO_CLAIM");				// API 실행구분값
        giftiShowLogSVO.setCstId(svo.getCstId());	            // 고객ID
        giftiShowLogSVO.setEcpnPinNo(null);			     		// E쿠폰PIN번호
        giftiShowLogSVO.setTrstIdVal(svo.getTrId());			// 트랜잭션ID값
        giftiShowLogSVO.setOrdId(svo.getOrdId());				// 주문ID
        giftiShowLogSVO.setPrdId(null);				            // 상품ID
        giftiShowLogSVO.setReqsAmt(null);			 			// 요청금액
        giftiShowLogSVO.setReqsTrnsMsgCnn(svo.toString());		// 요청전문내용
        giftiShowLogSVO.setInstprId(svo.getInstprId());     	// 등록자ID
        giftiShowLogSVO.setMdfprId(svo.getMdfprId());

        try {
            giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[e쿠폰취소 (cancelEcoupon) EcouponServiceImpl cancelEcoupon insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }
        
        try {
            if(StringUtil.isEmptyOrWhitespace(svo.getTrId())) {
                throw new RestException(HttpStatus.BAD_REQUEST, "고유ID는 필수값입니다.");
            }

            LOG.info("EcouponServiceImpl cancelEcoupon svo >>>>>>>>>>>>>>> {}", svo);

            String url = gatewayUrl + "/ecouponOrder/cancelEcoupon";
            restResponse = (RestResponse<MhowsResponse<MhowsResult>>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();
            LOG.info("EcouponServiceImpl cancelEcoupon restResponse >>>>>>>>>>>>>>> {}", restResponse);
            rvo = objectMapper.convertValue(restResponse.getData(), MhowsResponse.class);
            LOG.info("EcouponServiceImpl cancelEcoupon rvo >>>>>>>>>>>>>>> {}", rvo);
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        finally {
	        try {
		        if (rvo != null && rvo.getResult() != null) {
                    // log update data
                    giftiShowLogSVO.setAnsMsgCnn(rvo.getResult().getStatusText());      // 응답메시지내용
                    giftiShowLogSVO.setAnsCdVal(rvo.getResult().getStatusCode());       // 응답코드값
                    giftiShowLogSVO.setAnsTrnsMsgCnn(rvo.toString());          // 응답전문내용
		        }else{
		            giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage()); // 응답메시지내용
		            giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());	   // 응답코드값
		        }
	        
	            giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
	        } catch (Exception e) {
	            LOG.error("[e쿠폰취소 (cancelEcoupon) EcouponServiceImpl updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
	        }
        }
        return restResponse;
    }
    
    /**
     * 쿠폰 정보 조회 - 쿠폰 유효기간 
     * 
     * @param 
     * @return 
     * @exception
     */
    @SuppressWarnings("unchecked")
    @Override
    public EcouponCouponDetailRVO getCouponInfo(@Valid RequestEcouponSVO svo) throws RestException {
    	EcouponCouponDetailRVO couponRvo = null;
    	
    	// 신규 기쇼상품 여부
        if (svo.getOrdId() != null) {
        	Map<String,String> param = new HashMap<String,String>();
        	param.put("ordId", svo.getOrdId());
        	int prdCnt = giftiShowMapper.selectGftsPrdCountByOrdId(param);
        	if (prdCnt == 0) {
        		svo.setGftsMstPrdYn("N");
        	}
        	else {
        		svo.setGftsMstPrdYn("Y");
        	}
        }
        else {
        	svo.setGftsMstPrdYn("N");
        }
        
        try {
            String url = gatewayUrl + "/ecouponOrder/getCouponInfo";
            RestResponse<EcouponInfoRVO> restResponse = (RestResponse<EcouponInfoRVO>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();
            EcouponInfoRVO rvo = objectMapper.convertValue(restResponse.getData(), EcouponInfoRVO.class);
            
            if (StringUtil.isNotEmpty(rvo)) {
            	couponRvo = objectMapper.convertValue(rvo.getValue().getCouponlist(), EcouponCouponDetailRVO.class);
            	
            	if (StringUtil.isNotEmpty(couponRvo) && StringUtil.isNotEmpty(couponRvo.getPeriodEnd())) {
            		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
            		Date limitDate = format.parse(couponRvo.getPeriodEnd());
            		
            		couponRvo.setLimitDate(DateUtil.getStringToDate(couponRvo.getPeriodEnd(),"MM/dd"));
        			
            		String limitDay = DateUtil.getDayOfTheWeek(limitDate);
            		couponRvo.setLimitDay(limitDay);
            		
            	} else {
            		LOG.error("쿠폰 유효기간 조회 오류 - 기프티쇼 연동 값 null");
            	}
            }
        } catch(Exception e) {
            LOG.error("쿠폰 정보 조회 오류 : {}" ,  e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        
        return couponRvo;
    }
    
    /**
     * E쿠폰 정보 - 상품상태조회(요청한 상품의 현 판매 상태 확인을 위한 API)
     */
    @SuppressWarnings("unchecked")
    @Override
    public boolean getCheckProductInfo(@Valid RequestEcouponSVO svo) throws RestException {
    	boolean result = false;
    	
    	// 신규 기쇼상품 여부
        if (svo.getPrdId() != null) {
        	Map<String,String> param = new HashMap<String,String>();
        	param.put("prdId", svo.getPrdId());
        	int prdCnt = giftiShowMapper.selectGftsPrdCountByPrdId(param);
        	if (prdCnt == 0) {
        		svo.setGftsMstPrdYn("N");
        	}
        	else {
        		svo.setGftsMstPrdYn("Y");
        	}
        }
        else {
        	svo.setGftsMstPrdYn("N");
        }
    	
    	try {
        	String url = gatewayUrl + "/ecouponOrder/getCheckProductInfo";
        	RestResponse<?> restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();
        	if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
        		MhowsResult rvo = objectMapper.convertValue(restResponse.getData(), MhowsResult.class);
        		
        		if(null != rvo && "0".equals(rvo.getCode())) {
        			result = true;
        		}
        	}
        } catch(Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return result;
    }

    /**
     * 결제 정보 전달 매체연동 (regPayCdet)
     * @param svo
     * @return MhowsResult
     * @throws RestException
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public MhowsResult regPayCdet(@Valid RegPayCdetSVO svo) throws RestException {
        MhowsResult rvo = new MhowsResult();
        RestResponse<MhowsResult> restResponse = new RestResponse<>();

        // 대표고객 아이디 조회
        String dlgCstId = customerService.searchDlgCstIdByCstId(svo.getMemId());
        svo.setMemId(dlgCstId);

        // 기프티쇼 로그
        GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();
        giftiShowLogSVO.setGftsLogNo(this.selectLogNo());
        giftiShowLogSVO.setLinkClsfVal("MBS");		                // 연동유형값
        giftiShowLogSVO.setApiCdVal("regPayCdet");                  // API 코드값
        giftiShowLogSVO.setApiExeTpVal(CodeConstants.GIFTISHOWLOG_API_EXE_TP_VAL_FO_ORDER);					// API 실행구분값
        giftiShowLogSVO.setCstId(svo.getMemId());				    // 고객ID
        giftiShowLogSVO.setOrdId(svo.getOrdId());                   // 주문ID
        giftiShowLogSVO.setReqsAmt(svo.getPayAmt());				// 요청금액
        giftiShowLogSVO.setReqsTrnsMsgCnn(svo.toString());			// 요청전문내용
        giftiShowLogSVO.setInstprId(svo.getInstprId());     		// 등록자ID
        giftiShowLogSVO.setMdfprId(svo.getMdfprId());

        // log Insert 결제취소 매체연동 (cancelPayCdet)
        try {
            giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[결제 정보 전달 매체연동 (regPayCdet) insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        try {
            LOG.info("EcouponServiceImpl regPayCdet svo >>>>>>>>>>>>>>> {}", svo);
            String url = gatewayUrl + "/ecouponOrder/regPayCdet";
            restResponse = (RestResponse<MhowsResult>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();
            LOG.info("EcouponServiceImpl regPayCdet restResponse >>>>>>>>>>>>>>> {}", restResponse);
            rvo = objectMapper.convertValue(restResponse.getData(), MhowsResult.class);
        } catch(Exception e) {
            LOG.error("[결제 정보 전달 매체연동 (regPayCdet) 호출 오류 ===== ] {}", e.getMessage());
//            LOG.debug(e.getMessage());
//            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        LOG.info("EcouponServiceImpl regPayCdet rvo >>>>>>>>>>>>>>> {}", rvo);

        try {
	        if (rvo.getCode() != null) {
	            // AnsMsgCnn 사이즈가 10이 넘어가면 AnsMsgCnn에 넣는다.
	            if (rvo.getCode().length() > 10) {
	                // log update data
	                giftiShowLogSVO.setAnsMsgCnn(rvo.getCode() + ":" + rvo.getReason());
	                giftiShowLogSVO.setAnsTrnsMsgCnn(rvo.toString());
	            } else {
	                // log update data
	                giftiShowLogSVO.setAnsMsgCnn(rvo.getReason());            // 응답메시지내용
	                giftiShowLogSVO.setAnsCdVal(rvo.getCode());            // 응답코드값
	                giftiShowLogSVO.setAnsTrnsMsgCnn(rvo.toString());        // 응답전문내용
	            }
	        }else{
	            giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());		// 응답메시지내용
	            giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());			// 응답코드값
	        }
	        
	        // log update 결제취소 매체연동 (cancelPayCdet)        
            giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[결제정보 전달 매체연동 (regPayCdet) updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        return rvo;
    }

    /**
     * 결제 취소 정보 전달 매체연동 (cancelPayCdet)
     * @param svo
     * @return MhowsResult
     * @throws RestException
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public MhowsResult cancelPayCdet(@Valid CancelPayCdetSVO svo) throws RestException {
        MhowsResult rvo = new MhowsResult();
        RestResponse<MhowsResult> restResponse = new RestResponse<>();

        // 신규 기쇼상품 여부
        if (svo.getOrdId() != null) {
        	Map<String,String> param = new HashMap<String,String>();
        	param.put("ordId", svo.getOrdId());
        	int prdCnt = giftiShowMapper.selectGftsPrdCountByOrdId(param);
        	
        	if (prdCnt > 0) {        
		        // 대표고객 아이디 조회
		        String dlgCstId = customerService.searchDlgCstIdByCstId(svo.getCanlerAccNo());
		        svo.setCanlerAccNo(dlgCstId);
		
		        // 기프티쇼 로그
		        GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();
		        giftiShowLogSVO.setGftsLogNo(this.selectLogNo());
		        giftiShowLogSVO.setLinkClsfVal("MBS");		                // 연동유형값
		        giftiShowLogSVO.setApiCdVal("cancelPayCdet");               // API 코드값
		        giftiShowLogSVO.setApiExeTpVal("FO_CLAIM");					// API 실행구분값
		        giftiShowLogSVO.setCstId(svo.getCanlerAccNo());				// 고객ID
		        giftiShowLogSVO.setOrdId(svo.getOrdId());                   // 주문ID
		        giftiShowLogSVO.setReqsAmt(svo.getCancelAmt());				// 요청금액
		        giftiShowLogSVO.setReqsTrnsMsgCnn(svo.toString());			// 요청전문내용
		        giftiShowLogSVO.setInstprId(svo.getInstprId());     		// 등록자ID
		        giftiShowLogSVO.setMdfprId(svo.getMdfprId());
		
		        // log Insert 결제취소 매체연동 (cancelPayCdet)
		        try {
		            giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
		        } catch (Exception e) {
		            LOG.error("[결제 취소 정보 전달 매체연동 (cancelPayCdet) insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
		        }
		
		        try {
		            String url = gatewayUrl + "/ecouponOrder/cancelPayCdet";
		            restResponse = (RestResponse<MhowsResult>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader()).getBody();
		            rvo = objectMapper.convertValue(restResponse.getData(), MhowsResult.class);
		        } catch(Exception e) {
		            LOG.error("[결제 취소 정보 전달 매체연동 (cancelPayCdet) 호출 오류 ===== ] {}", e.getMessage());
		//            LOG.debug(e.getMessage());
		//            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		        }
		        
		        try {
			        if (rvo.getCode() != null) {
			            // AnsMsgCnn 사이즈가 10이 넘어가면 AnsMsgCnn에 넣는다.
			            if (rvo.getCode().length() > 10) {
			                // log update data
			                giftiShowLogSVO.setAnsMsgCnn(rvo.getCode() + ":" + rvo.getReason());
			                giftiShowLogSVO.setAnsTrnsMsgCnn(rvo.toString());
			            } else {
			                // log update data
			                giftiShowLogSVO.setAnsMsgCnn(rvo.getReason());            // 응답메시지내용
			                giftiShowLogSVO.setAnsCdVal(rvo.getCode());            // 응답코드값
			                giftiShowLogSVO.setAnsTrnsMsgCnn(rvo.toString());        // 응답전문내용
			            }
			        }else{
			            giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());		// 응답메시지내용
			            giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());			// 응답코드값
			        }
			        
			        // log update 결제취소 매체연동 (cancelPayCdet)        
		            giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
		        } catch (Exception e) {
		            LOG.error("[결제 취소 정보 전달 매체연동 (cancelPayCdet) updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
		        }
        	}
        }
        	
        return rvo;
    }


    /**
     * 기프티쇼로그 시퀀스 생성
     */
    public String selectLogNo(){
        String selectLogNo = "";
        try{
            selectLogNo = giftiShowMapper.selectLogNo();
        } catch (Exception e) {
            LOG.error("[알파포인트 지급결재 마스터 시퀀스 생성 selectLogNo 호출 오류 ===== ] {}", e.getMessage());
        }
        return selectLogNo;
    }


    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)
    public GiftiShowMBSResponseRVO testSendEcoupon(@Valid TestSendEcouponSVO svo) throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();
        GiftiShowMBSResponseRVO giftiShowMBSResponseRVO = new GiftiShowMBSResponseRVO();
        Map<String, Object> sqlParam = new HashMap<String, Object>();
        /**
         svo.ordId로 실제 prd_id, dlg_prd_id 조회
         */
        sqlParam.put("ordId", svo.getOrdId());
        Map<String, Object> prdMap = giftiShowMapper.selectEcpnPrdInfo(sqlParam);
        if(prdMap == null || prdMap.isEmpty()) {
            throw new RestException(HttpStatus.BAD_REQUEST, "INVALID_PRD");
        } else {
            svo.setPrdId(prdMap.get("PRD_ID").toString());
            svo.setGoodsId(prdMap.get("DLR_PRD_ID").toString());
        }

        /**
         * E쿠폰 테스트 MMS 발송 가능 여부 체크
         *  : 회원당  1일 3건 : 회원이 하루에 3건 다 발송 했으면 새로운 주문에서는 테스트 발송 불가
         */
        sqlParam = new HashMap<String, Object>();
        sqlParam.put("apiCdVal", CommonConstants.TEST_SEND_MMSG_API_CODE);
//        sqlParam.put("ordId", svo.getOrdId());
        sqlParam.put("cstId", svo.getCstId());
        sqlParam.put("apiExeTpVal", CodeConstants.GIFTISHOWLOG_API_EXE_TP_VAL_FO_ORDER);
        sqlParam.put("ansCdVal", CodeConstants.GIFTISHOW_RESULT_CODE_SUCCESS);
        sqlParam.put("checkType", "DAILYCHECK");

        int testMmsSendCnt = giftiShowMapper.selectTestMmsCount(sqlParam);
        if(testMmsSendCnt >= 3) {        //3건초과 발송
            throw new RestException(HttpStatus.BAD_REQUEST, "TEST_SEND_LIMIT_3");
        }
//        System.out.println("testMmsSendCnt ==> "+testMmsSendCnt);

        GiftiShowMBSTestSendSVO request = new GiftiShowMBSTestSendSVO();
        request.setApi_code(CommonConstants.TEST_SEND_MMSG_API_CODE);
        String trUUID = "TRID"+UUID.randomUUID().toString().replace("-", "").substring(0, 16);

        svo.setTrId(trUUID);
        request.setTr_id(trUUID);

        request.setTitle(CommonConstants.GIFTISHOW_MMS_SEND_TITLE);
        request.setMsg(svo.getMsg());

        List<Map<String, Object>> giftishowCardBannerList = orderPayMapper.getGiftishowCardBanner();
        Map<String, Object> giftishowCardBannerMap = new HashMap<String, Object>();
        for(Map<String, Object> map : giftishowCardBannerList) {
            //GIFT_THM_CARD_ID, GFTS_LINK_ID
            giftishowCardBannerMap.put(map.get("GIFT_THM_CARD_ID").toString(), map.get("GFTS_LINK_ID"));
        }

        request.setBanner_id(String.valueOf(giftishowCardBannerMap.get(svo.getBannerId())));
        request.setTemplate_id(String.valueOf(giftishowCardBannerMap.get(svo.getTemplateId())));

        request.setGoods_id(svo.getGoodsId());
        request.setPhone_no(svo.getPhoneNo());
        request.setSender_no(svo.getSenderNo());

        MhowsRequestResponse rvo = new MhowsRequestResponse();

        // 기프티쇼 로그
        GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();
        giftiShowLogSVO.setGftsLogNo(this.selectLogNo());
        giftiShowLogSVO.setLinkClsfVal("MBS");		            // 연동유형값
        giftiShowLogSVO.setApiCdVal(CommonConstants.TEST_SEND_MMSG_API_CODE);                    // API 코드값
        giftiShowLogSVO.setApiExeTpVal(CodeConstants.GIFTISHOWLOG_API_EXE_TP_VAL_FO_ORDER);				// API 실행구분값

        giftiShowLogSVO.setCstId(svo.getCstId());	            // 고객ID

        giftiShowLogSVO.setTrstIdVal(svo.getTrId());			// 트랜잭션ID값
        giftiShowLogSVO.setOrdId(svo.getOrdId());				// 주문ID
        giftiShowLogSVO.setPrdId(svo.getPrdId());				            // 상품ID
        giftiShowLogSVO.setReqsTrnsMsgCnn(svo.toString());		// 요청전문내용
        giftiShowLogSVO.setInstprId(svo.getInstprId());     	// 등록자ID
        giftiShowLogSVO.setMdfprId(svo.getMdfprId());

        try {
            giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[테스트발송 (testSendEcoupon) EcouponServiceImpl testSendEcoupon insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        try {
            if(StringUtil.isEmptyOrWhitespace(svo.getTrId())) {
                throw new RestException(HttpStatus.BAD_REQUEST, "고유ID는 필수값입니다.");
            }

            restResponse = (RestResponse<GiftiShowMBSResponseRVO>) restUtil.sendPOSTRestFul( gatewayUrl + "/giftishowmbs/testsendMMS", request, RestResponse.class, restUtil.getHeader()).getBody();
            giftiShowMBSResponseRVO = objectMapper.convertValue(restResponse.getData(), GiftiShowMBSResponseRVO.class);
            giftiShowMBSResponseRVO.setSendTryCnt(  ++testMmsSendCnt  );

        } catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        finally {
            try {

                if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                    // 쿠폰재전송 성공
                    if("0000".equals(giftiShowMBSResponseRVO.getResCode())){
                        // log update data
                        giftiShowLogSVO.setAnsMsgCnn(giftiShowMBSResponseRVO.getResMsg());
                        giftiShowLogSVO.setAnsCdVal(giftiShowMBSResponseRVO.getResCode());
                        giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowMBSResponseRVO.toString());

                    }else{
                        // AnsMsgCnn 사이즈가 10이 넘어가면 AnsMsgCnn에 넣는다.
                        if(giftiShowMBSResponseRVO.getResCode().length() > 10){
                            // log update data
                            giftiShowLogSVO.setAnsMsgCnn(giftiShowMBSResponseRVO.getResCode() + ":" + giftiShowMBSResponseRVO.getResMsg());
                            giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowMBSResponseRVO.toString());
                        }else{
                            // log update data
                            giftiShowLogSVO.setAnsMsgCnn(giftiShowMBSResponseRVO.getResMsg());
                            giftiShowLogSVO.setAnsCdVal(giftiShowMBSResponseRVO.getResCode());
                            giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowMBSResponseRVO.toString());
                        }
                    }

                }else{
                    // log update data
                    giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());
                    giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());
                }

                giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
            } catch (Exception e) {
                LOG.error("[테스트발송 (testSendEcoupon) EcouponServiceImpl updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
            }
        }
        return giftiShowMBSResponseRVO;
    }

}
