package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.*;
import com.kth.nkshop.emtc.domain.ord.order.CardCodeVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;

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
public interface GiftishowAlphaPointService {
	/**
     * 기프티쇼 알파포인트 사용가능 포인트 조회
     * @param cstId
     * @return String
	 * @throws RestException 
     */
	public String getUsePssAlphaPnAmt(String cstId) throws RestException;

	/**
	 * 소멸예정포인트(30일이내) 조회
	 * @param cstId
	 * @return String
	 * @throws RestException
	 */
	public String getExtAlphaPnAmt(String cstId) throws RestException;

	/**
	 * 포인트 이력 조회
	 * @param pointHistoryParam
	 * @return List<GSPointListVo>
	 * @throws RestException
	 */
	public GiftiShowPointRVO getAlphaPnHistoryList(GiftiShowPointSVO.PointHistoryParam pointHistoryParam) throws RestException;

	/**
	 * 환불가능 포인트 목록 조회
	 * @param pointRefundPossibleParam
	 * @return List<GSPointListVo>
	 * @throws RestException
	 */
	public List<GiftiShowPointRVO.GSPointListVo> getAlphaPnRefundPossibleList(GiftiShowPointSVO.PointRefundPossibleParam pointRefundPossibleParam) throws RestException;

	/**
	 * 금액권잔액확인
	 * @param svo
	 * @return List<GSPointListVo>
	 * @throws RestException
	 */
	public GiftiShowPOSBalanceCheckerRVO getGiftishowposBlanceChecker(GiftiShowPOSBalanceCheckerSVO svo) throws RestException;

	/**
	 * 기프티쇼 상품권 등록 알파포인트 전환
	 * @param svo
	 * @return List<GSPointListVo>
	 * @throws RestException
	 */
	public RestResponse<Map<String, Object>> cpnRegToAlphaPointChgn(GiftiShowMBSCouponSVO svo) throws RestException;

	/**
	 * 알파포인트 포인트 적립 취소(충전취소)
	 * @param svo
	 * @return List<GSPointListVo>
	 * @throws RestException
	 */
	public RestResponse<Map<String, Object>> pointAddCancel(GiftiShowPointSVO svo) throws RestException;

	/**
	 * 잔액 환불 포인트 조회
	 * @param cstId
	 * @return String
	 * @throws RestException
	 */
	public String getPointRefundRemain(String cstId) throws RestException;

	/**
	 * 알파포인트 환불 신청
	 * @param svo
	 * @return List<GSPointListVo>
	 * @throws RestException
	 */
	public RestResponse<Map<String, Object>> refundRequest(GiftiShowPointSVO svo) throws RestException;

	/**
	 * 신용카드 관리 ID 정보 조회
	 * @return String
	 * @throws RestException
	 */
	public MypageOrderRVO getCardCdInfo(String cstId) throws RestException;

	/**
	 * 전시공통정보관리 maxPoint 조회
	 * @return int
	 * @throws RestException
	 */
	public int getMaxPoint() throws RestException;

}
