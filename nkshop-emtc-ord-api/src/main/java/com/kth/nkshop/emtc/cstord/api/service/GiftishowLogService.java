package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPOSBalanceCheckerRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPOSBalanceCheckerSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPointRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPointSVO;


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
 * 2025.06.25.    taeyong        최초작성
 *      </pre>
 * @since 2025.06.25.
 */
public interface GiftishowLogService {
	/**
     * 포인트 적립 및 기프티쇼 로그
     * @param pointAddParam
     * @return GiftiShowPointRVO
	 * @throws RestException 
     */
	public GiftiShowPointRVO pointAdd(GiftiShowPointSVO.PointAddParam pointAddParam) throws RestException;


	/**
	 * POS시스템 (0459) 및 기프티쇼 로그
	 * @param giftiShowPOSBalanceCheckerSVO
	 * @return GiftiShowPointRVO
	 * @throws RestException
	 */
	public GiftiShowPOSBalanceCheckerRVO blanceChecker(GiftiShowPOSBalanceCheckerSVO giftiShowPOSBalanceCheckerSVO) throws RestException;

	/**
	 * 포인트 적립 취소 및 기프티쇼 로그
	 * @param pointAddCancelParam
	 * @return List<GSPointListVo>
	 * @throws RestException
	 */
	public GiftiShowPointRVO pointAddCancel(GiftiShowPointSVO.PointAddCancelParam pointAddCancelParam) throws RestException;

	/**
	 * 포인트 환불 신청에 의한 차감 및 기프티쇼 로그
	 * @param pointRefundApplyParam
	 * @return List<GSPointListVo>
	 * @throws RestException
	 */
	public GiftiShowPointRVO pointRefundApply(GiftiShowPointSVO.PointRefundApplyParam pointRefundApplyParam, String cstId) throws RestException;

	/**
	 * POS시스템 (0459) 및 기프티쇼 로그
	 * @param giftiShowPOSBalanceCheckerSVO
	 * @return RestResponse<GiftiShowPOSBalanceCheckerRVO>
	 * @throws RestException
	 */
	public RestResponse<GiftiShowPOSBalanceCheckerRVO> blanceCheckerReturnRest(GiftiShowPOSBalanceCheckerSVO giftiShowPOSBalanceCheckerSVO) throws RestException;

	/**
	 * 포인트 적립 취소 및 기프티쇼 로그
	 * @param pointAddCancelParam
	 * @return RestResponse<GiftiShowPointRVO>
	 * @throws RestException
	 */
	public RestResponse<GiftiShowPointRVO> pointAddCancelReturnRest(GiftiShowPointSVO.PointAddCancelParam pointAddCancelParam) throws RestException;

	/**
	 * 포인트 전체 취소
	 * @param pointUseCancelParam
	 * @return RestResponse<GiftiShowPointRVO>
	 * @throws RestException
	 */
	public RestResponse<GiftiShowPointRVO> pointUseCancelReturnRest(GiftiShowPointSVO.PointUseCancelParam pointUseCancelParam) throws RestException;

	/**
	 * 포인트 부분 취소
	 * @param pointUsePartCancelParam
	 * @return RestResponse<GiftiShowPointRVO>
	 * @throws RestException
	 */
	public RestResponse<GiftiShowPointRVO> pointUsePartCancelReturnRest(GiftiShowPointSVO.PointUsePartCancelParam pointUsePartCancelParam) throws RestException;
}
