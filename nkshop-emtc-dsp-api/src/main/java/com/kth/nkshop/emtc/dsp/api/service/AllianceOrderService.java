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

import com.kth.nkshop.emtc.domain.alliance.AllianceOrderLinkDetailRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceOrderLinkHistoryRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceOrderLinkRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceOrderLinkSVO;

import java.util.List;

public interface AllianceOrderService {

    List<AllianceOrderLinkRVO> getOrderLink(AllianceOrderLinkSVO svo);

    AllianceOrderLinkDetailRVO getOrderLinkDetail(AllianceOrderLinkSVO svo);

    List<AllianceOrderLinkHistoryRVO> getOrderLinkHistoryList(AllianceOrderLinkSVO svo);

}