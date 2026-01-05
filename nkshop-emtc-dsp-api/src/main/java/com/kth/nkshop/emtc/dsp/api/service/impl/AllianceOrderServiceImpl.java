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

package com.kth.nkshop.emtc.dsp.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emtc.domain.alliance.*;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.AllianceOrderDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.AllianceOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AllianceOrderServiceImpl implements AllianceOrderService {

    private static final Logger logger = LoggerFactory.getLogger(AllianceOrderServiceImpl.class);

    @Autowired
    private AllianceOrderDspDbMapper allianceOrderDspDbMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public List<AllianceOrderLinkRVO> getOrderLink(AllianceOrderLinkSVO svo) {
        return allianceOrderDspDbMapper.getOrderLink(svo);
    }

    @Override
    public AllianceOrderLinkDetailRVO getOrderLinkDetail(AllianceOrderLinkSVO svo) {
        return allianceOrderDspDbMapper.getOrderLinkDetail(svo);
    }

    @Override
    public List<AllianceOrderLinkHistoryRVO> getOrderLinkHistoryList(AllianceOrderLinkSVO svo) {
        return allianceOrderDspDbMapper.getOrderLinkHistoryList(svo);
    }

}