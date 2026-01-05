package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponRVO;
import com.kth.nkshop.emtc.domain.giftishow.*;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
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
 * 2025.05.27.    chanheejung        최초작성
 *      </pre>
 * @since 2025.05.27.
 */
public interface GiftiShowGiftBoxService {
	/**
     * 기프티쇼 선물함 전체보기 탭 조회
     * @param giftiShowMBSCouponsSVO 타입의 요청 모델
     * @return GiftiShowPOSCouponsRVO 결과 모델
	 * @throws RestException 
     */
	public RestResponse<List<MyCouponVO>> getCoupons(GiftiShowMBSCouponsSVO giftiShowMBSCouponsSVO) throws RestException;

	/**
	 * 기프티쇼 선물함 사용가능 탭 조회
	 * @param giftiShowMBSReceiverExchposblInfoSVO 타입의 요청 모델
	 * @return RestResponse<List<MyCouponVO>> 결과 모델
	 */
	public RestResponse<List<MyCouponVO>> getReceiverExchposblInfo(GiftiShowMBSReceiverExchposblInfoSVO giftiShowMBSReceiverExchposblInfoSVO) throws RestException;

	/**
	 * 기프티쇼 선물함 상세화면
	 * @param apiDto 타입의 요청 모델
	 * @return RestResponse<MyCouponVO> 결과 모델
	 */
	public RestResponse<MyCouponVO> getCouponDetail(ApiDto apiDto) throws RestException;

	/**
	 * 기프티쇼 매체연동 단일 쿠폰 상세 정보 (0451)
	 * @param giftiShowMBSCouponSVO 타입의 요청 모델
	 * @return RestResponse<MyCouponVO> 결과 모델
	 */
	public RestResponse<MyCouponVO> getCouponInfo(GiftiShowMBSCouponSVO giftiShowMBSCouponSVO) throws RestException;

	/**
	 * 기프티쇼 쿠폰 재전송
	 * @param giftiShowMBSResendSVO
	 * @return
	 */
	public RestResponse<GiftiShowMBSResponseRVO> resendCoupon(GiftiShowMBSResendSVO giftiShowMBSResendSVO) throws RestException;

	/**
	 * 기프티쇼 쿠폰 자동 기간연장 API
	 * @param apiDto 타입의 요청 모델
	 * @return RestResponse<GiftiShowApiResponse> 결과 모델
	 */
	public RestResponse<GiftiShowApiResponse> extendCoupon(ApiDto apiDto) throws RestException;

	/**
	 * 기프티쇼 단일 상품 정보 (0101)
	 * @param giftiShowMBSGoodsSVO
	 * @return RestResponse<GiftiShowMBSGoodsRVO>
	 */
	public RestResponse<GiftiShowMBSGoodsRVO> goods(@RequestBody GiftiShowMBSGoodsSVO giftiShowMBSGoodsSVO) throws RestException;

	/**
	 * 기프티쇼 선물함 환불 제외 대상 목록
	 */
	public List<String> noRefundBrandCodeList() throws RestException;

	/**
	 * 기프티쇼 선물함 환불신청(포인트 환불)
	 */
	public RestResponse<Map<String, Object>> pointRefund(GiftiShowRefundSVO giftiShowRefundSVO) throws RestException;

	/**
	 * 기프티쇼 선물함 환불신청(계좌입금 환불)
	 */
	public RestResponse<Map<String, Object>> acnRefund(GiftiShowRefundSVO giftiShowRefundSVO) throws RestException;

	/**
	 * 선물거절 리스트
	 * @param apiDto 타입의 요청 모델
	 * @return RestResponse<List<MyCouponVO>> 결과 모델
	 */
	public RestResponse<List<MyCouponVO>> getCouponRefuseReceiveList(ApiDto apiDto) throws RestException;

	/**
	 * 수신거절 API
	 * @param recvRefuseListSVO 타입의 요청 모델
	 * @return RestResponse<GiftiShowApiResult> 결과 모델
	 */
	public RestResponse<GiftiShowApiResult> recvRefuse(RecvRefuseListSVO recvRefuseListSVO) throws RestException;

	/**
	 * 기프티쇼 환불잔액 조회
	 */
	public RestResponse<Map<String, Object>> getRefundBalance(GiftiShowRefundSVO giftiShowRefundSVO) throws RestException;

	/**
	 * 기프티쇼 선물함 환불 제외 대상 목록
	 */
	public List<String> refundChanl() throws RestException;
}
