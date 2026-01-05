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
package com.kth.nkshop.emtc.cstord.api.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

 /**
 * controller 호출 시 공통으로 로그 남기는 클래스
 *
 * @author stkim7
 * @since 2018. 11. 21.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 11. 21.    stkim7        최초작성
 *      </pre>
 */

@Aspect
@Component
public class QueryTImeLogAspect {
    private final static Logger LOG = LoggerFactory.getLogger(QueryTImeLogAspect.class);
    
    private StopWatch stopWatch;
    
    @Before("execution(public * com.kth.nkshop.emtc.cstord.api.dao..*.*(..))")
    public void beforeCallingMethod(JoinPoint joinPoint) {
        if(!LOG.isDebugEnabled()) {
            return;
        }
        stopWatch = new StopWatch("dspQueryTime");
        stopWatch.start();
    }
    
    @AfterReturning(pointcut = "execution(public * com.kth.nkshop.emtc.cstord.api.dao..*.*(..))")
    public void afterCallingMethod(JoinPoint joinPoint) {
        if(!LOG.isDebugEnabled()) {
            return;
        }
        long resultTime = 0;
        if(stopWatch.isRunning()) {
            stopWatch.stop();
            resultTime = stopWatch.getTotalTimeMillis();
        }
        String className = joinPoint.getSignature().getDeclaringTypeName();
        className = className.substring(className.lastIndexOf(".")+1);
        LOG.debug("[querytimecheck] {}.{}, responseTime:{}ms",className , joinPoint.getSignature().getName(), resultTime);
    }
}

