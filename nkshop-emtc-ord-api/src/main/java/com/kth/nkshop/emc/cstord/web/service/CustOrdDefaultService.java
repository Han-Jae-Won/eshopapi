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

package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emtc.domain.common.EMCMemberRVO;
import com.kth.nkshop.emtc.domain.common.EcBasicRVO;
import com.kth.nkshop.emtc.domain.common.McBasicRVO;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 3. 11.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 3. 11.    JoHyunChul        최초작성
 *      </pre>
 */

public interface CustOrdDefaultService {
    EMCMemberRVO getMemberBasicInfo(boolean authChange) throws RestException;
    McBasicRVO getMCBasicInfo() throws ViewException;
    EcBasicRVO getECBasicInfo() throws ViewException;
    EMCMemberRVO getNonMemberBasicInfo() throws RestException;
}
