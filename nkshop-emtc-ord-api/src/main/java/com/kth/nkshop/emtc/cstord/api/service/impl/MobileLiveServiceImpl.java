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

package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveSalesInformationRVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveSalesInformationSVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MobileLiveMapper;
import com.kth.nkshop.emtc.cstord.api.service.MobileLiveService;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveCstOrdRVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveCstOrdSVO;

import java.util.List;

/**
 * [class 설명]
 *
 * @author choijinu
 * @since 2019. 9. 24.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 9. 24.    choijinu        최초작성
 *      </pre>
 */

@Service
public class MobileLiveServiceImpl implements MobileLiveService {
	
	@Autowired
    private MobileLiveMapper mobileLiveMapper;

	@Override
	public MobileLiveCstOrdRVO getCustomerOrder(MobileLiveCstOrdSVO svo) throws RestException {
		MobileLiveCstOrdRVO rvo = new MobileLiveCstOrdRVO();
		
		rvo.setPrdlist(mobileLiveMapper.selectCustomerOrder(svo));
		
		return rvo;
	}

	@Override
	public List<MobileLiveSalesInformationRVO> getSalesInformationPerMinute(MobileLiveSalesInformationSVO svo) throws RestException {
		return mobileLiveMapper.selectSalesInformationPerMinute(svo);
	}

}
