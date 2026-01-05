package com.kth.nkshop.emc.cstord.web.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.GiftiShowGiftBoxService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.board.EntryEventRVO;
import com.kth.nkshop.emtc.domain.giftishow.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.client.ResourceAccessException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * [class 설명]
 *
 * @author chanheejung
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025. 05. 27.    chanheejung        최초작성
 *      </pre>
 * @since 2025.05.27.
 */
@Service("OrdGiftiShowGiftBoxServiceImpl")
public class GiftiShowGiftBoxServiceImpl implements GiftiShowGiftBoxService {
    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;
	
	/**
     * 기프티쇼 선물함 사용가능 탭 조회
     * @param svo 타입의 요청 모델
     * @return GiftiShowPOSCouponsRVO 결과 모델
	 * @throws RestException 
     */
    @Override
	public RestResponse<List<MyCouponVO>> getCoupons(GiftiShowMBSCouponsSVO svo) throws RestException{
        try {
            @SuppressWarnings("unchecked")
            RestResponse<List<MyCouponVO>> restResponse = ((ResponseEntity<RestResponse<List<MyCouponVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftbox/getCoupons", svo, RestResponse.class, restUtil.getHeader())).getBody();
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
        return new RestResponse<List<MyCouponVO>>();
	}



    /**
     * 기프티쇼 선물함 전체보기 탭 조회
     *
     * @param svo 타입의 요청 모델
     * @return RestResponse<List<MyCouponVO>> 결과 모델
     * @throws RestException
     */
    @Override
    public RestResponse<List<MyCouponVO>> getReceiverExchposblInfo(GiftiShowMBSReceiverExchposblInfoSVO svo) throws RestException{
        try {
            @SuppressWarnings("unchecked")
            RestResponse<List<MyCouponVO>> restResponse = ((ResponseEntity<RestResponse<List<MyCouponVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftbox/getReceiverExchposblInfo", svo, RestResponse.class, restUtil.getHeader())).getBody();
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
        return new RestResponse<List<MyCouponVO>>();
    }



    /**
     * 기프티쇼 선물함 상세화면
     *
     * @param apiDto 타입의 요청 모델
     * @return RestResponse<MyCouponVO> 결과 모델
     * @throws RestException
     */
    @Override
    public RestResponse<MyCouponVO> getCouponDetail(ApiDto apiDto) throws RestException{
        try {
            @SuppressWarnings("unchecked")
            RestResponse<MyCouponVO> restResponse = ((ResponseEntity<RestResponse<MyCouponVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftbox/getCouponDetail", apiDto, RestResponse.class, restUtil.getHeader())).getBody();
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
        return new RestResponse<MyCouponVO>();
    }



    /**
     * 기프티쇼 매체연동 단일 쿠폰 상세 정보 (0451)
     *
     * @param svo 타입의 요청 모델
     * @return RestResponse<MyCouponVO> 결과 모델
     * @throws RestException
     */
    @Override
    public RestResponse<MyCouponVO> getCouponInfo(GiftiShowMBSCouponSVO svo) throws RestException{
        try {
            @SuppressWarnings("unchecked")
            RestResponse<MyCouponVO> restResponse = ((ResponseEntity<RestResponse<MyCouponVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftbox/getCouponInfo", svo, RestResponse.class, restUtil.getHeader())).getBody();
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
            return new RestResponse<MyCouponVO>();
    }



    /**
     * 기프티쇼 쿠폰 재전송
     * @return RestResponse<GiftiShowMBSResponseRVO> 결과 모델
     * @throws RestException
     */
    @Override
    public RestResponse<GiftiShowMBSResponseRVO> resendCoupon(GiftiShowMBSResendSVO svo) throws RestException{
        RestResponse<GiftiShowMBSResponseRVO> restResponse = null;
        try {
            restResponse = ((ResponseEntity<RestResponse<GiftiShowMBSResponseRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftbox/resendCoupon", svo, RestResponse.class, restUtil.getHeader())).getBody();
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
        return restResponse;
    }



    /**
     * 기프티쇼 쿠폰 자동 기간연장 API
     *
     * @param apiDto 타입의 요청 모델
     * @return RestResponse<GiftiShowApiResponse> 결과 모델
     * @throws RestException
     */
    @Override
    public RestResponse<GiftiShowApiResponse> extendCoupon(ApiDto apiDto) throws RestException{
        RestResponse<GiftiShowApiResponse> restResponse = null;
        try {
            restResponse = ((ResponseEntity<RestResponse<GiftiShowApiResponse>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftbox/extendCoupon", apiDto, RestResponse.class, restUtil.getHeader())).getBody();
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
        return restResponse;
    }



    /**
     * 기프티쇼 단일 상품 정보 (0101)
     * @param svo
     * @return RestResponse<GiftiShowMBSGoodsRVO>
     * @throws RestException
     */
    @Override
    public RestResponse<GiftiShowMBSGoodsRVO> goods(GiftiShowMBSGoodsSVO svo) throws RestException{
        RestResponse<GiftiShowMBSGoodsRVO> restResponse = null;
        try {
            restResponse = ((ResponseEntity<RestResponse<GiftiShowMBSGoodsRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftbox/goods", svo, RestResponse.class, restUtil.getHeader())).getBody();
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
        return restResponse;
    }



    /**
     * 기프티쇼 환불 제외 대상 목록
     */
    @Override
    public List<String> noRefundBrandCodeList() throws RestException{

        List<String> list = new ArrayList<>();

        try {
            RestResponse<List<String>> restResponse = ((ResponseEntity<RestResponse<List<String>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftbox/noRefundBrandCodeList", null, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                list = restResponse.getData();
                return list;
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
        return list;
    }



    /**
     * 기프티쇼 선물함 환불신청(포인트 환불)
     */
    @Override
    public RestResponse<Map<String, Object>> pointRefund(GiftiShowRefundSVO svo) throws RestException{
        RestResponse<Map<String, Object>> restResponse = null;
        try {
            restResponse = ((ResponseEntity<RestResponse<Map<String, Object>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftbox/pointRefund", svo, RestResponse.class, restUtil.getHeader())).getBody();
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
        return restResponse;
    }



    /**
     * 기프티쇼 선물함 환불신청(계좌입금 환불)
     */
    @Override
    public RestResponse<Map<String, Object>> acnRefund(GiftiShowRefundSVO svo) throws RestException{
        RestResponse<Map<String, Object>> restResponse = null;
        try {
            restResponse = ((ResponseEntity<RestResponse<Map<String, Object>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftbox/acnRefund", svo, RestResponse.class, restUtil.getHeader())).getBody();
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
        return restResponse;
    }



    /**
     * 선물거절 리스트
     * @param apiDto 타입의 요청 모델
     * @return RestResponse<List<MyCouponVO>> 결과 모델
     */
    @Override
    public RestResponse<List<MyCouponVO>> getCouponRefuseReceiveList(ApiDto apiDto) throws RestException{
        try {
            @SuppressWarnings("unchecked")
            RestResponse<List<MyCouponVO>> restResponse = ((ResponseEntity<RestResponse<List<MyCouponVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftbox/getCouponRefuseReceiveList", apiDto, RestResponse.class, restUtil.getHeader())).getBody();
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
        return new RestResponse<List<MyCouponVO>>();
    }



    /**
     * 수신거절 API
     * @param svo 타입의 요청 모델
     * @return RestResponse<GiftiShowApiResult> 결과 모델
     */
    @Override
    public RestResponse<GiftiShowApiResult> recvRefuse(RecvRefuseListSVO svo) throws RestException{
        try {
            @SuppressWarnings("unchecked")
            RestResponse<GiftiShowApiResult> restResponse = ((ResponseEntity<RestResponse<GiftiShowApiResult>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftbox/recvRefuse", svo, RestResponse.class, restUtil.getHeader())).getBody();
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
        return new RestResponse<GiftiShowApiResult>();
    }


    /**
     * 기프티쇼 환불잔액 조회
     */
    @Override
    public RestResponse<Map<String, Object>> getRefundBalance(GiftiShowRefundSVO svo) throws RestException{
        RestResponse<Map<String, Object>> restResponse = null;
        try {
            restResponse = ((ResponseEntity<RestResponse<Map<String, Object>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftbox/getRefundBalance", svo, RestResponse.class, restUtil.getHeader())).getBody();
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
        return restResponse;
    }

    /**
     * 기프티쇼 기간만료 환불 가능 채널(매체)코드
     */
    @Override
    public List<String> refundChanl() throws RestException{

        List<String> list = new ArrayList<>();

        try {
            RestResponse<List<String>> restResponse = ((ResponseEntity<RestResponse<List<String>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/giftbox/refundChanl", null, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                list = restResponse.getData();
                return list;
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
        return list;
    }

}
