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

import java.util.List;

import com.kth.nkshop.emtc.domain.common.DisplayTopDrawRVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emtc.domain.common.TooltipRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.CodeDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.BOCodeDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.TooltipMapper;
import com.kth.nkshop.emtc.dsp.api.service.CodeService;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2019. 3. 20.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 3. 20.    pecman        최초작성
 *      </pre>
 */
@Service
public class CodeServiceImpl implements CodeService{
    
    @Autowired
    CodeDspDbMapper codeDspDbMapper;
    
    @Autowired
    BOCodeDspDbMapper BOcodeDspDbMapper;
    
    @Autowired
    TooltipMapper tooltipMapper;
       
    public List<CommCodeVO> getCodeInfo(CommCodeVO commCodeVO) {
        List<CommCodeVO> commCodeRVO = codeDspDbMapper.getCodeInfo(commCodeVO);
        return commCodeRVO;
    }
    
    public List<CommCodeVO> getBOCodeInfo(CommCodeVO commCodeVO) {
        List<CommCodeVO> commCodeRVO = BOcodeDspDbMapper.getBOCodeInfo(commCodeVO);
        return commCodeRVO;
    }

	@Override
	public List<TooltipRVO> getTooltip(TooltipRVO svo) {
		List<TooltipRVO> TooltipRVO = tooltipMapper.getTooltip(svo.getTltpTpCd());
        return TooltipRVO;
	}

    @Override
    public DisplayTopDrawRVO getTopDrawInfo() {
        CommCodeVO commCodeVO = new CommCodeVO();
        commCodeVO.setCodeGrpId("EMC_TOP_INFO");
        return new DisplayTopDrawRVO(getBOCodeInfo(commCodeVO));
    }

}
