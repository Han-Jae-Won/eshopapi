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

import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.TestMainMapper;
import com.kth.nkshop.emtc.dsp.api.service.TestService;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * [class 설명] 
 *
 * @author changhohur
 * @since 2018. 12. 18.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 18.    changhohur        최초작성
 *      </pre>
 */
@Service
@Transactional("mainTxManager")
public class TestServiceImpl implements TestService {
    
    private static final Logger LOG = LoggerFactory.getLogger(TestServiceImpl.class);
    
    @Autowired
    private TestMainMapper testMainMapper;

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.TestService#updateMultiTable(java.lang.String)
     */
    @Override
//    @Transactional("mainTxManager")
    public void updateMultiTable(String name) {
        int result = testMainMapper.updateTableMdId(name);
        
        LOG.debug("updateTableMdId complete. {} updated.", result);
        LOG.debug("updateTableMdId complete. {} updated.", result);
        LOG.debug("updateTableMdId complete. {} updated.", result);
        
        /*if(System.currentTimeMillis() % 2 == 0) {
            throw new RuntimeException();
        }*/
        
        result += testMainMapper.updateTableInId(name);
        
        LOG.debug("updateTableMdId complete. total {} updated.", result);
        LOG.debug("updateTableMdId complete. total {} updated.", result);
        LOG.debug("updateTableMdId complete. total {} updated.", result);
        
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.TestService#getDataTest()
     */
    @Override
    @Cacheable(value="dspQueryCache", cacheManager="redisQueryCacheManager", key="'oracle:sysdate:'.concat(#param)") // key springEL 사용하세요.
    public String getDataTest(String param) {
        LOG.debug("data not cached. retrieve database.");
        return testMainMapper.getSysdate();
    }
    
    public static void main(String[] args) {
    	String result = "";
    	//result = randomRate(3);
    	
    	//System.out.println("result : " + result);
    	
    	//String a = "12345";
    	LocalTime now = LocalTime.now();
    	int hour = now.getHour();
    	System.out.println("now hour : " + hour);
    	if(hour > 22) {
    		System.out.println("now time : " + hour);
    	}
    	
    }
    
    public static String randomRate(int n) {
        String result = "";
        double lucky, rate1 = 0.005, rate2 = 0.03, rate3 = 0.05, rate4 = 0.07, rate5 = 1;
        
        lucky = new SecureRandom().nextDouble() * 0.07;    // 최대값 0.07로 변경 
        lucky = (new SecureRandom().nextDouble() * (1 - 0.03)) + 0.03;    // 최대값 1,  최소값 0.03 으로 변경 
        //lucky = 1;

        if (lucky < rate5)
        {
           System.out.println("rate10");
           System.out.println("lucky : " + lucky);
           result = "10";
           //break;
        } 
        
        if (lucky < rate4) {
           System.out.println("rate15");
           System.out.println("lucky : " + lucky);
           result = "15";
           //break;
        }
        
        if(lucky < rate3) {
            System.out.println("rate30");
            System.out.println("lucky : " + lucky);
            result = "30";
            //break;
        }
        
        if(lucky < rate2) {
            System.out.println("rate50");
            System.out.println("lucky : " + lucky);
            result = "50";
            //break;
        } 
        
        if(lucky < rate1){
            System.out.println("rate90");
            System.out.println("lucky : " + lucky);
            result = "90";
            //break;
        } 
        
        //System.out.println("result : " + result);
        if(StringUtil.isEmpty(result)) {
            if(n == 0) {
                return "";
            } else {
                randomRate(n - 1);
            }
        }
        
        return result;
    }

}
