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

package com.kth.nkshop.emc.cstord.web.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import com.kth.nkshop.emc.common.controller.DefaultEMCController;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.cstord.web.service.CustOrdDefaultService;
import com.kth.nkshop.emtc.domain.common.EMcBasicRVO;
import com.kth.nkshop.emtc.domain.common.EcBasicRVO;
import com.kth.nkshop.emtc.domain.common.McBasicRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;

/**
 * DefaultLayout HTML을 호출하는 Controller에서 상속받을 Controller 
 *
 * @author JoHyunChul
 * @since 2019. 3. 8.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 3. 8.    JoHyunChul        최초작성
 *      </pre>
 */

public class CustOrdDefaultEMCController extends DefaultEMCController{
    private static final String STORE_CLSF_CTG = "001";     // 매장유형코드 : 001(카테고리매장)
    
    @Autowired
    private CustOrdDefaultService custOrdDefaultService;

    protected EcBasicRVO getECBasicInfo() throws ViewException{     
        return custOrdDefaultService.getECBasicInfo();
    }
    
    protected McBasicRVO getMCBasicInfo() throws ViewException{     
    	return custOrdDefaultService.getMCBasicInfo();
    }

}
