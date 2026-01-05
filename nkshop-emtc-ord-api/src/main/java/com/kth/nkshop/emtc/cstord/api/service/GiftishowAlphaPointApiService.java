package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.giftishow.*;
import com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponCancelSVO;
import com.kth.nkshop.emtc.domain.ord.order.CardCodeVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;

import java.util.List;
import java.util.Map;


/**
 * [class 설명]
 *
 * @author taeyong
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025.06.20.    taeyong        최초작성
 *      </pre>
 * @since 2025.06.20.
 */
public interface GiftishowAlphaPointApiService {
	/**
     * 기프티쇼 알파포인트 사용가능 포인트 조회
     * @param cstId
     * @return GiftiShowPointRVO
	 * @throws RestException 
     */
	public GiftiShowPointRVO getUsePssAlphaPnAmt(String cstId) throws RestException;


	/**
	 * 소멸예정포인트(30일이내) 조회
	 * @param cstId
	 * @return GiftiShowPointRVO
	 * @throws RestException
	 */
	public GiftiShowPointRVO getExtAlphaPnAmt(String cstId) throws RestException;

	/**
	 * 포인트 이력 조회
	 * @param pointHistoryParam
	 * @return GiftiShowPointRVO
	 * @throws RestException
	 */
	public GiftiShowPointRVO getAlphaPnHistoryList(GiftiShowPointSVO.PointHistoryParam pointHistoryParam) throws RestException;

	/**
	 * 환불 가능 포인트 목록 조회
	 * @param pointRefundPossibleParam
	 * @return GiftiShowPointRVO
	 * @throws RestException
	 */
	public GiftiShowPointRVO getAlphaPnRefundPossibleList(GiftiShowPointSVO.PointRefundPossibleParam pointRefundPossibleParam) throws RestException;

	/**
	 * 상품권 -> 포인트 전환 프로세스
	 * @param pointAddParam
	 * @return Boolean
	 * @throws RestException
	 */
	public Boolean cpnRegToAlphaPointChgn(GiftiShowPointSVO.PointAddParam pointAddParam) throws RestException;

	/**
	 * 잔액 환불 포인트 조회
	 * @param cstId
	 * @return GiftiShowPointRVO
	 * @throws RestException
	 */
	public GiftiShowPointRVO getPointRefundRemain(String cstId) throws RestException;

	/**
	 * 알파포인트 환불 신청
	 * @param svo
	 * @throws RestException
	 */
	public Map<String, Object> refundRequest(GiftiShowPointSVO svo) throws RestException;

	/**
	 * 포인트충전(상품권 -> 포인트 전환 프로세스)
	 * @param payTransVO, pinNoList
	 * @return Boolean
	 * @throws RestException
	 */
	public Boolean alphaPointCharge(PayTransVO payTransVO, List<String> pinNoList) throws RestException;

	/**
	 * 포인트 취소 클릭 시 상품권 취소
	 * @param giftiShowPOSBalanceCheckerSVO
	 * @return Boolean
	 * @throws RestException
	 */
	public RestResponse<GiftiShowPOSBalanceCheckerRVO> blanceCheckerReturnRest(GiftiShowPOSBalanceCheckerSVO giftiShowPOSBalanceCheckerSVO) throws RestException;

	/**
	 * 포인트 취소 클릭 시 포인트 취소
	 * @param pointAddCancelParam
	 * @return Boolean
	 * @throws RestException
	 */
	public RestResponse<GiftiShowPointRVO> pointAddCancelReturnRest(GiftiShowPointSVO.PointAddCancelParam pointAddCancelParam, List<GiftiShowApnHngRVO> ordApnHngDList) throws RestException;

	/**
	 * 포인트 전체 취소(포인트 차감 취소)
	 * @param pointUseCancelParam
	 * @return Boolean
	 * @throws RestException
	 */
	public RestResponse<GiftiShowPointRVO> pointUseCancel(GiftiShowPointSVO.PointUseCancelParam pointUseCancelParam) throws RestException;

	/**
	 * 포인트 부분 취소(포인트 부분 취소)
	 * @param pointUsePartCancelParam
	 * @return Boolean
	 * @throws RestException
	 */
	public RestResponse<GiftiShowPointRVO> pointUsePartCancel(GiftiShowPointSVO.PointUsePartCancelParam pointUsePartCancelParam) throws RestException;

	/**
	 * 신용카드 관리 ID 정보 조회
	 * @return MypageOrderRVO
	 * @throws RestException
	 */
	public MypageOrderRVO getCardCdInfo() throws RestException;

	/**
	 * 포인트 취소 클릭 시 포인트 취소 실패시 원복
	 * @param ordApnHngDList
	 * @throws RestException
	 */
	public void pointAddCancelFailRestore(List<GiftiShowApnHngRVO> ordApnHngDList) throws RestException;

	/**
	 * (구)알파포인트 -> (신)알파포인트 전환
	 * @param pointAddParam
	 * @return Boolean
	 * @throws RestException
	 */
	public Boolean convertOldPointsToNew(GiftiShowPointSVO.PointAddParam pointAddParam) throws RestException;

	/**
	 * 전시공통정보관리 maxPoint 조회
	 * @throws RestException
	 */
	public int getMaxPoint() throws RestException;
}
