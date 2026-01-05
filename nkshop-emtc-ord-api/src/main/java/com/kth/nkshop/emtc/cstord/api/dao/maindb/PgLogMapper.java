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

import com.kth.nkshop.emtc.domain.dsp.support.PgSettleMonRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgLogVO;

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
 * 2019.05.30   youngpyo        최초작성
 *      </pre>
 * @since 2019.05.30
 */
@Mapper
@Repository
public interface PgLogMapper {
    /**
     * 이니시스 로그 저장.
     * @param pgLogVO
     * @return
     */
    int insertInicisLog(PgLogVO pgLogVO);

    /**
     * b2c 프로젝트 신규 이니시스 로그 저장.
     * @param pgLogVO
     * @return
     */
    int insertNewInicisLog(PgLogVO pgLogVO);
    /**
     * KICC 로그 저장.
     * @param pgLogVO
     * @return
     */
    int insertKiccLog(PgLogVO pgLogVO);
    /**
     * KICC 로그 저장.
     * @param pgLogVO
     * @return
     */
    int insertTossLog(PgLogVO pgLogVO);
    
    /**
     * 스마트로 로그 저장.
     * @param pgLogVO
     * @return
     */
    int insertSmartroLog(PgLogVO pgLogVO);
    
    /**
     * KCP 로그 저장.
     * @param pgLogVO
     * @return
     */
    int insertKcpLog(PgLogVO pgLogVO);

    /**
     * 모빌리언스 로그 저장
     * @param pgLogVO
     * @return
     */
    int insertMobiliansLog(PgLogVO pgLogVO);

    /**
     *
     * TV HUB 로그 저장
     * @param pgLogVO
     * @return
     */
    int insertTvhubLog(PgLogVO pgLogVO);
    
    /**
     * pg사별 결제건수 조회
     * @param
     * @return
     */
    List<PgSettleMonRVO> getPgSettleMonList();
    
    /**
     * 네이버페이 로그 저장
     * 
     * @param 
     * @return 
     * @exception
     */
    int insertNaverPayLog(PgLogVO pgLogVO);
    
    /**
     * 앱카드 티비허브 로그 저장
     * 
     * @param 
     * @return 
     * @exception
     */
    int insertAppCardTvhubLog(PgLogVO pgLogVO);
    
    /**
     * 네이버페이 로그NO 발번
     *
     * @return
     */
    String selectNaverPgLogNo();
}
