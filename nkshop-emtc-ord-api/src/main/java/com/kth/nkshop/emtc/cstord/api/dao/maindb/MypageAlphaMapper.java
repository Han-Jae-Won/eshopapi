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

package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;

/**
 * [class 설명]
 *
 * @author heomh
 * @since 2021. 09. 27.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2021. 09. 27.    heomh        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface MypageAlphaMapper {
    /* 알파포인트 합계 조회(사용가능 알파포인트, 이번달 소멸예정 알파포인트) */
    AlphaPointSummaryRVO getSummaryAlphaPoint(AlphaPointSummarySVO alphaPointSummarySVO);

    /* 전환가능한 알파포인트 총합 조회 */
    AlphaPointSummaryRVO getIntgTargetAlphaPoint(AlphaPointSummarySVO alphaPointSummarySVO);
    
    int getAlphaPointListCnt(AlphaPointSVO alphaPointSVO);
    
    /* 알파포인트 내역 조회 */
    List<AlphaPointRVO> getAlphaPointList(AlphaPointSVO alphaPointSVO);
    
    int getExtiExpeAlphaPointListCnt(AlphaPointSVO AlphaPointSVO);

    /* 알파포인트 소멸예정 내역 조회 */
    List<AlphaPointRVO> getExtiExpeAlphaPointList(AlphaPointSVO AlphaPointSVO);
    
    /* 알파포인트 상세 */
    List<AlphaPointInfoRVO> getAlphaPointInfo(AlphaPointInfoSVO AlphaPointInfoSVO);
    
    /* 알파포인트 환불가능 금액 */
    AlphaPointSummaryRVO getRfnPssAlphaPoint(AlphaPointSummarySVO alphaPointSummarySVO);
}
