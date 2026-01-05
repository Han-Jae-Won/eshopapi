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

package com.kth.nkshop.emc.dsp.web.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.dsp.web.service.AllianceGoodsService;
import com.kth.nkshop.emtc.domain.alliance.AllianceGoodsInfoRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;

/**
 * [class 설명] 
 *
 * @author seo9093
 * @since 2019. 8. 20.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 8. 20.    seo9093        최초작성
 *      </pre>
 */
@Service("DspAllianceGoodsServiceImpl")
public class AllianceGoodsServiceImpl implements AllianceGoodsService{
    private static final Logger LOG = LoggerFactory.getLogger(AllianceGoodsServiceImpl.class);

    @Autowired
    private RestUtil restUtil;
    
    /* Api 호출 URL */
    @Value("${api.dsp.url}")
    private String dspApiUrl;
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.AllianceGoodsService#getGoodsInfo(com.kth.nkshop.emtc.domain.alliance.AllianceGoodsInfoRVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public AllianceGoodsInfoRVO getGoodsInfo(String version, String prdId) throws RestException {
        return ((ResponseEntity<AllianceGoodsInfoRVO>)restUtil.sendGETRestFul(dspApiUrl+"/goods/api/"+version+"/goodsInfo?goodsCode="+prdId, AllianceGoodsInfoRVO.class, restUtil.getHeader())).getBody();
    }
}
