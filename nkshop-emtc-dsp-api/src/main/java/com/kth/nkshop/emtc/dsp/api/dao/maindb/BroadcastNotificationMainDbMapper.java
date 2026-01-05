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
package com.kth.nkshop.emtc.dsp.api.dao.maindb;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO;

/**
 * 클래스에 대한 상세 설명
 *
 * @author goldfish
 * @since 2019. 2. 20.
 * @version
 * @see
 *
 *      <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 2. 20.  goldfish  최초 생성
 *      </pre>
 */
@Mapper
@Repository
public interface BroadcastNotificationMainDbMapper {

	/**
	 * 방송상품 알림
	 */
	BroadcastNotificationSaveSVO selectbroadcastNtfcAlreadyAddYn(@Param("cstId") String cstId, @Param("prdId") String prdId);

	String selectCstMblTelno(@Param("cstId") String cstId);
	
	String selectSmsRcvYn(@Param("cstId") String cstId);

	String selectBrdNtfCSeq(@Param("cstId") String cstId);
	
	int insertBroadcastNtfc(BroadcastNotificationSaveSVO svo);

	int updateCustomerSmsReceiveYn(BroadcastNotificationSaveSVO svo);

	int selectBroadcastNtfcCnt(BroadcastNotificationSVO svo);

	List<BroadcastNotificationRVO> selectBroadcastNtfc(BroadcastNotificationSVO svo);

	int selectBroadcastNtfcWithPgmCnt(BroadcastNotificationSVO svo);

	List<BroadcastNotificationRVO> selectBroadcastNtfcWithPgm(BroadcastNotificationSVO svo);

	BroadcastNotificationRVO selectBroadcastNtfcDetail(BroadcastNotificationDetailSVO svo);

	BroadcastNotificationRVO selectBroadcastNtfcWithPgmDetail(BroadcastNotificationDetailSVO svo);

	int updateBroadcastNtfc(BroadcastNotificationSaveSVO svo);

	int deleteBroadcastNtfc(BroadcastNotificationRemoveSVO listSvo);
	
	BroadcastNotificationSaveSVO selectMobileLiveNtfcAlreadyAddYn(@Param("cstId") String cstId, @Param("schdSeq") String schdSeq);
	
	BroadcastNotificationSaveSVO selectMobileLiveNtfcAllAddYn(@Param("cstId") String cstId);
	
	BroadcastNotificationSaveSVO selecMobileLiveNtfcAddYn(@Param("cstId") String cstId, @Param("brdNtfcCtlSeq") String brdNtfcCtlSeq, @Param("schdSeq") String schdSeq);
	
	int deleteMobileLiveNtfc(BroadcastNotificationRemoveSVO listSvo);
	
	List<String> selectMobileLiveNtfcList(@Param("cstId") String cstId);

	BroadcastNotificationRVO selectPgmNtfcDetail(BroadcastNotificationDetailSVO svo);

	List<BroadcastNotificationRVO> selectSpecialplanPgmList(BroadcastNotificationDetailSVO svo);
}
