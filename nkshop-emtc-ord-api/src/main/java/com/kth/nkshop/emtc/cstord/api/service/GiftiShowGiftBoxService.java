package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.*;
import com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponCancelSVO;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;


public interface GiftiShowGiftBoxService {
    /**
     * 기프티쇼 매체연동 구매내역 및 선물 받은 내역 리스트 (0401)
     * @param giftiShowMBSCouponsSVO 타입의 요청 모델
     * @return List<MyCouponVO> 결과 모델
     * @throws RestException
     */
    public List<MyCouponVO> getCoupons(GiftiShowMBSCouponsSVO giftiShowMBSCouponsSVO) throws RestException;

    /**
     * 기프티쇼 매체연동 수신자 교환가능 핀 정보 조회 (0410)
     * @param giftiShowMBSReceiverExchposblInfoSVO 타입의 요청 모델
     * @return List<MyCouponVO> 결과 모델
     * @throws RestException
     */
    public List<MyCouponVO> getReceiverExchposblInfo(GiftiShowMBSReceiverExchposblInfoSVO giftiShowMBSReceiverExchposblInfoSVO) throws RestException;

    /**
     * 기프티쇼 매체연동 수신자 교환가능 핀 정보 조회 (0410)
     * 바텀바 > 바코드 > 바로사용 기프티쇼 목록 조회 (잔액 존재 금액권도 목록에 노출)
     * @param giftiShowMBSReceiverExchposblInfoSVO 타입의 요청 모델
     * @return List<MyCouponVO> 결과 모델
     * @throws RestException
     */
    public List<MyCouponVO> getReceiverExchposblInfoBarcode(GiftiShowMBSReceiverExchposblInfoSVO giftiShowMBSReceiverExchposblInfoSVO) throws RestException;

    /**
     * 기프티쇼 매체연동 단일 쿠폰 상세 정보
     * @param apiDto 타입의 요청 모델
     * @return MyCouponVO 결과 모델
     * @throws RestException
     */
    public MyCouponVO getCouponDetail(ApiDto apiDto) throws RestException;

    /**
     * 기프티쇼 매체연동 단일 쿠폰 상세 정보 (0451)
     * @param giftiShowMBSCouponSVO 타입의 요청 모델
     * @return MyCouponVO 결과 모델
     * @throws RestException
     */
    public MyCouponVO getCouponInfo(GiftiShowMBSCouponSVO giftiShowMBSCouponSVO) throws RestException;

    /**
     * 기프티쇼 쿠폰 재전송
     * @param giftiShowMBSResendSVO 타입의 요청 모델
     * @return GiftiShowMBSResponseRVO 결과 모델
     * @throws RestException
     */
    public GiftiShowMBSResponseRVO resendCoupon(GiftiShowMBSResendSVO giftiShowMBSResendSVO) throws RestException;
        
    /**
     * 기프티쇼 쿠폰 자동 기간연장 API
     * @param apiDto 타입의 요청 모델
     * @return GiftiShowApiResponse 결과 모델
     * @throws RestException
     */
    public GiftiShowApiResponse extendCoupon(ApiDto apiDto) throws RestException;

    /**
     * 기프티쇼 단일 상품 정보 (0101)
     * @param giftiShowMBSGoodsSVO
     * @return GiftiShowMBSGoodsRVO
     * @throws RestException
     */
    public GiftiShowMBSGoodsRVO goods(GiftiShowMBSGoodsSVO giftiShowMBSGoodsSVO) throws RestException;

    /**
     * 기프티쇼 환불 제외 대상 목록
     */
    public List<String> noRefundBrandCodeList() throws RestException;

    /**
     * 기프티쇼 선물함 환불신청(포인트 환불)
     * @param giftiShowRefundSVO
     * @return Map<String, Object>
     * @throws RestException
     */
    public Map<String, Object> pointRefund(GiftiShowRefundSVO giftiShowRefundSVO) throws RestException;

    /**
     * 기프티쇼 선물함 환불신청(포인트 환불)
     * @param giftiShowRefundSVO
     * @return Map<String, Object>
     * @throws RestException
     */
    public Map<String, Object> acnRefund(GiftiShowRefundSVO giftiShowRefundSVO) throws RestException;

    /**
     * 기프티쇼 포인트 사용
     */
    public GiftiShowPointRVO pointUse(GiftiShowPointSVO.PointUseParam pointUseParam, GiftiShowLogSVO giftiShowLogSVO) throws RestException;

    /**
     * 수신거절 리스트
     * @param apiDto 타입의 요청 모델
     * @return List<MyCouponVO> 결과 모델
     * @throws RestException
     */
    public List<MyCouponVO> getCouponRefuseReceiveList(ApiDto apiDto) throws RestException;

    /**
     * 수신거절 리스트
     * @param recvRefuseListSVO 타입의 요청 모델
     * @return List<RecvRefuseRVO> 결과 모델
     * @throws RestException
     */
    public List<RecvRefuseRVO> recvRefuse(RecvRefuseListSVO recvRefuseListSVO) throws RestException;

    /**
     * 기프티쇼 환불잔액 조회
     * @param giftiShowRefundSVO
     * @return Map<String, Object>
     * @throws RestException
     */
    public Map<String, Object> getRefundBalance(GiftiShowRefundSVO giftiShowRefundSVO) throws RestException;

    /**
     * 기프티쇼 기간만료 환불 가능 채널(매체)코드
     */
    public List<String> refundChanl() throws RestException;

    /**
     * 상품권 상태확인 API
     * 상품권 취소 전 단계, 상품권 상태를 확인 한 후에 취소가 가능할 경우 취소API를 이용한다
     * @param svo
     * @return GiftiShowApiResult
     * @throws RestException
     */
    public ApiCouponStatusResponse apiCouponStatus(EcouponCancelSVO svo) throws RestException;
}
