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
package com.kth.nkshop.emtc.dsp.api.service;

import java.util.List;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO;
import com.kth.nkshop.emtc.dsp.api.model.MobileLiveNtfcResult;

/**
 * 클래스에 대한 상세 설명
 *
 * @author goldfish
 * @since 2019. 2. 20.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 2. 20.  goldfish  최초 생성
 * </pre>
 */
public interface BroadcastNotificationService {

	MobileLiveNtfcResult addMobileLiveNtfc(BroadcastNotificationSaveSVO svo) throws Exception;
	MobileLiveNtfcResult removeMobileLiveNtfc(BroadcastNotificationRemoveSVO svo) throws Exception;
	void saveMobileLiveNtfcHistory(MobileLiveNtfcResult res, Object svo);


	/**
     * 기존에 방송알림에 등록된 상품인지 체크
     * @author goldfish
     * @since 2019. 2. 20.
     * @param cstId
     * @param prdId
     * @return
     * @throws RestException
     */
	BroadcastNotificationSaveSVO findbroadcastNtfcAlreadyAddYn(String cstId, String prdId) throws RestException;
    /**
     * 방송상품 알림 등록
     * @author goldfish
     * @since 2019. 2. 20.
     * @param svo
     * @return
     * @throws RestException
     */
	String addBroadcastNtfc(BroadcastNotificationSaveSVO svo) throws RestException;
    /**
     * 방송상품 알림 목록 조회
     * @author goldfish
     * @since 2019. 2. 20.
     * @param svo
     * @return
     * @throws RestException
     */
    PagingVO<BroadcastNotificationRVO> findBroadcastNtfc(BroadcastNotificationSVO svo) throws RestException;
    
    /**
     * 방송상품 알림 단건 조회
     * @author goldfish
     * @since 2019. 4. 9.
     * @param svo
     * @return
     * @throws RestException
     */
    BroadcastNotificationRVO findBroadcastNtfcDetail(BroadcastNotificationDetailSVO svo) throws RestException;
    /**
     * 방송상품 알림 수정
     * @author goldfish
     * @since 2019. 2. 20.
     * @param svo
     * @return
     * @throws RestException
     */
    int modifyBroadcastNtfc(BroadcastNotificationSaveSVO svo) throws RestException;
    /** 
     * 방송상품 알림 삭제
     * @author goldfish
     * @since 2019. 2. 20.
     * @param svo
     * @return
     * @throws RestException
     */
    int removeBroadcastNtfc(BroadcastNotificationRemoveSVO listSvo) throws RestException;
    
	/**
	 * 모바일라이브 방송편성 정보 확인 및 방송 알림 등록 여부 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	BroadcastNotificationSaveSVO findMobileLiveNtfcAlreadyAddYn(String cstId, String schdSeq) throws RestException;
	
	/**
	 * 모바일라이브 전체 방송 알림 등록 여부 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	BroadcastNotificationSaveSVO findMobileLiveNtfcAllAddYn(String cstId) throws RestException;
	
	/**
	 * 모바일라이브 전체 방송 중 방송알림 해제건 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	BroadcastNotificationSaveSVO findMobileLiveNtfcAddYn(String cstId, String brdNtfcCtlSeq, String schdSeq) throws RestException;
	
	/** 
     * 모바일라이브 알림 삭제
     * @author goldfish
     * @since 2019. 2. 20.
     * @param svo
     * @return
     * @throws RestException
     */
	// int removeMobileLiveNtfc(BroadcastNotificationRemoveSVO listSvo) throws RestException;

	List<String> findMobileLiveNtfcList(String cstId) throws RestException;

	/**
	 * PGM 방송 알림 조회
	 * @author minsung.lee
	 * @since 2024. 8. 2.
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	BroadcastNotificationRVO findPgmNtfcDetail(BroadcastNotificationDetailSVO svo) throws RestException;

	/**
	 * 상품상세 방송알림 PGM 리스트 조회
	 * @since 2025. 6. 23.
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	List<BroadcastNotificationRVO> selectSpecialplanPgmList(BroadcastNotificationDetailSVO svo) throws RestException;

}
