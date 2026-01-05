/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emc.cstord.web.service;

import java.util.List;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

/**
 * [class 설명]
 *
 * @author choijinu
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.21.    choijinu        최초작성
 *      </pre>
 * @since 2019.03.21.
 */
public interface MypageAlphaService {
	
	/**
     * @param alphaPointSummarySVO
     * @return
     * @throws RestException
     */
	AlphaPointSummaryRVO getSummaryAlphaPoint(AlphaPointSummarySVO alphaPointSummarySVO) throws RestException;
	 
	 /**
     * @param alphaPointSVO
     * @return
     * @throws RestException
     */
	RestResponse<PagingVO<AlphaPointRVO>> getAlphaPointList(AlphaPointSVO alphaPointSVO) throws RestException;
    
    /**
     * 상세주문내역 조회
     * @param MypageOrderSVO
     * @return
     * @throws RestException
     */
	AlphaPointInfoRVO getAlphaPointDetail(AlphaPointInfoSVO svo) throws ViewException;
	
	/**
     * 공통코드 조회
     * @param codeVo
     * @return
     * @throws RestException
     */
    public List<CommCodeVO> getEmBnrInfo(CommCodeVO codeVo) throws ViewException;
}
