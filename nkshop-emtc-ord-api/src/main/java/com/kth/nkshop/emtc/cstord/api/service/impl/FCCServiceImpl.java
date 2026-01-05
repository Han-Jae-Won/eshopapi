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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.FCCMapper;
import com.kth.nkshop.emtc.cstord.api.service.FCCService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.FCCRVO;
import com.kth.nkshop.emtc.domain.cst.customer.FCCSVO;
import com.kth.nkshop.emtc.domain.cst.customer.FCCSaveSVO;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2019. 1. 17.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 17.    pecman        최초작성
 *      </pre>
 */
@Service
public class FCCServiceImpl implements FCCService{

    @Autowired
    private RestUtil restUtil;

    @Value("${emtc.gateway.url}")
    private String emtcGWUrl;
    
    @Autowired
    private FCCMapper fccMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();
    
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.FCCService#inquiry(java.lang.String)
     */
    @Override
    @SuppressWarnings({"unchecked"})
    public FCCRVO inquiry(FCCSVO fccSVO) throws RestException {
        
        FCCRVO fccRVO = new FCCRVO();
        
        fccRVO = fccMapper.searchPhoneInfo(fccSVO);
  
        if(fccRVO != null) {
            
            fccRVO.setResultCode("9999");
            fccRVO.setResultMessage("실행성공");
            
        }else {
            
            fccRVO = new FCCRVO();
            
            String startDate = fccMapper.searchSystemConfig("FCC_FAIL_SDATE");
            String endDate = fccMapper.searchSystemConfig("FCC_FAIL_EDATE");
            
            if(startDate != null && endDate != null) {
                long currTime = System.currentTimeMillis();
                long sTime = DateUtil.getDate(startDate, "yyyyMMddHHmmss").getTime();
                long eTime = DateUtil.getDate(endDate, "yyyyMMddHHmmss").getTime();
                
                if(currTime > sTime && currTime < eTime) {
                    fccRVO.setResultCode("8888");
                    fccRVO.setResultMessage("콜게이트 서비스 정검시간입니다.");
                    return fccRVO;
                }
            }
            
            RestResponse<FCCRVO> restResponse = new RestResponse<FCCRVO>();
            
            restResponse = (RestResponse<FCCRVO>) restUtil
                .sendPOSTRestFul(emtcGWUrl + "/cust/fcc/checkNumber", fccSVO, RestResponse.class)
                .getBody();
            
            FCCSaveSVO fccSaveSVO = new FCCSaveSVO();
            fccSaveSVO.setPhoneNo(fccSVO.getPhoneNo());
            String smartPhoneYn = "";
            fccRVO = objectMapper.convertValue(restResponse.getData(), FCCRVO.class);
            
            if(fccRVO.getPhoneType().equalsIgnoreCase("S")){
                smartPhoneYn = "Y";
                fccRVO.setPhoneType("Y");
            }else {
                smartPhoneYn = "N";
                fccRVO.setPhoneType("N");
            }
            
            fccRVO.setPlatformType(null);
            fccRVO.setTelcomType(null);
            
            fccSaveSVO.setSmartPhoneYn(smartPhoneYn);
            fccSaveSVO.setInstprId(fccSVO.getInstprId());
            fccSaveSVO.setMdfprId(fccSVO.getMdfprId());
            
            fccMapper.insertPhoneInfo(fccSaveSVO);
            
        }
        return fccRVO;
    }

}
