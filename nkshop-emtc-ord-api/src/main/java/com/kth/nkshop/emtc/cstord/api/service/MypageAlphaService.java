package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;

public interface MypageAlphaService {

	/**
     * 
     * @param alphaPointSummarySVO
     * @return
     */
	AlphaPointSummaryRVO getSummaryAlphaPoint(AlphaPointSummarySVO alphaPointSummarySVO);

	/**
	 * 회원통합 시 전환가능한 알파포인트 총합 조회
	 * @param alphaPointSummarySVO
	 * @return
	 */
	AlphaPointSummaryRVO getIntgTargetAlphaPoint(AlphaPointSummarySVO alphaPointSummarySVO);
	
	/**
     * 
     * @param alphaPointSVO
     * @return
     */
	PagingVO<AlphaPointRVO> getAlphaPointList(AlphaPointSVO alphaPointSVO);
	
	/**
     * 
     * @param alphaPointInfoSVO
     * @return
     */
	AlphaPointInfoRVO getAlphaPointDetail(AlphaPointInfoSVO alphaPointInfoSVO);
	
	/**
     * 환불 가능 금액 조회
     * @param alphaPointSummarySVO
     * @return
     */
	AlphaPointSummaryRVO getRfnPssAlphaPoint(AlphaPointSummarySVO alphaPointSummarySVO);
}
