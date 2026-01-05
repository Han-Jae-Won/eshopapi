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

import javax.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.kth.nkshop.emc.common.util.CommonUtil;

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
public class LoggingAspect {
    private final static Logger LOG = LoggerFactory.getLogger(LoggingAspect.class);
    ObjectMapper mapper = null;
    
    //private StopWatch stopWatch;
    
    public LoggingAspect() {
        this.mapper = new ObjectMapper();
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
    }
    
   /*@Before("execution(public * com.kth.nkshop.emtc.cstord.api.controller.*.*(..))")
    public void beforeCallingMethod(JoinPoint joinPoint) {
        if(!LOG.isInfoEnabled()) {
            return;
        }
        stopWatch = new StopWatch("custordApiRequestWatch");
        stopWatch.start();
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
                .getRequest();
        
        String transactionId = CommonUtil.guid();
        request.setAttribute("TRANSACTION_ID", transactionId);
        
        LOG.info("----------------------------------------------------------------------");
        try {
            LOG.info("transaction Id: " + transactionId);
            LOG.info("method: " + request.getMethod());
            LOG.info("request url: " + request.getRequestURL());
            LOG.info("controller method: " + joinPoint.getSignature().getName());
            LOG.debug("arguments: " + CommonUtil.objectArrayToString(joinPoint.getArgs()));
        } catch (Exception ex) {
            LOG.warn(ex.getMessage(), ex);
        }
        LOG.info("----------------------------------------------------------------------");
    }
    
    @AfterReturning(pointcut = "execution(public * com.kth.nkshop.emtc.cstord.api.controller.*.*(..))", returning = "rtnObj")
    public void afterCallingMethod(JoinPoint joinPoint, Object rtnObj) throws IllegalArgumentException, IllegalAccessException, InstantiationException, JsonProcessingException {
        if(!LOG.isInfoEnabled()) {
            return;
        }
        long resultTime = 0;
        if(stopWatch.isRunning()) {
            stopWatch.stop();
            resultTime = stopWatch.getTotalTimeMillis();
        }
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
                .getRequest();
        String transactionId = (String) request.getAttribute("TRANSACTION_ID");
        
        LOG.info("----------------------------------------------------------------------");
        LOG.info("transaction Id: " + transactionId);
        
        try {
            if(rtnObj instanceof ResponseEntity) {
                ResponseEntity<?> responseEntity = (ResponseEntity<?>) rtnObj;
                LOG.debug("return: " + responseEntity.getBody());
            } else {
                LOG.debug("return : " + mapper.writeValueAsString(rtnObj));
            }
        } catch (Exception ex) {
            LOG.warn(ex.getMessage(), ex);
        }
        String className = joinPoint.getSignature().getDeclaringTypeName();
        className = className.substring(className.lastIndexOf(".")+1);
        LOG.info("[timecheck] {}.{}({}), responseTime:{}ms",className , joinPoint.getSignature().getName(), request.getServletPath(), resultTime);
        LOG.info("----------------------------------------------------------------------");
    }*/

     /**
      * - Can't stop StopWatch: it's not running 오류 대응
      *  stopWatch 인스턴스 변수 중복 사용으로 의심.
      * */
    // @Before, @AfterReturning을 대체
    @Around("execution(public * com.kth.nkshop.emtc.cstord.api.controller.*.*(..))")
    public Object logAroundMethod(ProceedingJoinPoint pjp) throws Throwable {

        if (!LOG.isInfoEnabled()) {
            return pjp.proceed();
        }

        StopWatch stopWatch = new StopWatch("custordApiRequestWatch");
        Object rtnObj = null;

        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
                .getRequest();

        String transactionId = CommonUtil.guid();
        request.setAttribute("TRANSACTION_ID", transactionId);

        try {
            // BEFORE 로직 시작 (StopWatch 시작 및 요청 정보 로깅)
            stopWatch.start();

            LOG.info("----------------------------------------------------------------------");
            LOG.info("transaction Id: " + transactionId);
            LOG.info("method: " + request.getMethod());
            LOG.info("request url: " + request.getRequestURL());
            LOG.info("controller method: " + pjp.getSignature().getName());
            LOG.debug("arguments: " + CommonUtil.objectArrayToString(pjp.getArgs()));
            LOG.info("----------------------------------------------------------------------");

            rtnObj = pjp.proceed();

        } catch (Throwable t) {
            throw t; // 예외를 다시 던져서 Spring의 예외 처리 흐름을 유지
        } finally {
            //  AFTER / AFTER RETURNING 로직 (시간 측정 종료 및 최종 로깅)
            long resultTime = 0;

            if (stopWatch.isRunning()) {
                stopWatch.stop();
                resultTime = stopWatch.getTotalTimeMillis();
            }

            LOG.info("----------------------------------------------------------------------");
            LOG.info("transaction Id: " + transactionId);

            try {
                if (rtnObj != null) {
                    if (rtnObj instanceof ResponseEntity) {
                        ResponseEntity<?> responseEntity = (ResponseEntity<?>) rtnObj;
                        LOG.debug("return: " + responseEntity.getBody());
                    } else {
                        LOG.debug("return : " + mapper.writeValueAsString(rtnObj));
                    }
                }
            } catch (Exception ex) {
                LOG.warn(ex.getMessage(), ex);
            }
            String className = pjp.getSignature().getDeclaringTypeName();
            className = className.substring(className.lastIndexOf(".") + 1);
            LOG.info("[timecheck] {}.{}({}), responseTime:{}ms", className, pjp.getSignature().getName(), request.getServletPath(), resultTime);
            LOG.info("----------------------------------------------------------------------");
        }

        return rtnObj;
    }
}

