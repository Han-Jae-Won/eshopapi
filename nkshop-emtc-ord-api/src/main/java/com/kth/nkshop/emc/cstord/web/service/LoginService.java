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
import com.kth.nkshop.emtc.domain.common.TooltipRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

/**
 * [class 설명]
 *
 * @author leewo
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2022.06.15    leewo        최초작성
 *      </pre>
 * @since 2022.06.15
 */
public interface LoginService {
	
    /**
     * 툴팁 조회
     * 
     * @param svo
     * @return
     * @throws RestException
     */
    public List<TooltipRVO> getTooltipList(TooltipRVO svo) throws ViewException;
}
