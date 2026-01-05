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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.kth.nkshop.emtc.domain.dsp.marketing.EventOfferRVO;
import com.kth.nkshop.emtc.domain.dsp.marketing.EventOfferSVO;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.MarketingMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.MarketingService;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2018. 12. 31.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 31.    JoHyunChul        최초작성
 *      </pre>
 */

@Service
public class MarketingServiceImpl implements MarketingService {
    
    @Autowired
    MarketingMainDbMapper marketingMainDbMapper;

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.MarketingService#getEventOfferList(com.kth.nkshop.emtc.domain.dsp.marketing.EventOfferSVO)
     */
    @Override
    public List<EventOfferRVO> getEventOfferList(EventOfferSVO eventOfferSvo) {
        return marketingMainDbMapper.getEventOfferList(eventOfferSvo);
    }

}
