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

package com.kth.nkshop.emtc.cstord.api.aspect;

import com.kth.nkshop.emc.common.annotation.IntegrityConstraint;
import com.kth.nkshop.emc.common.exception.IntegrityConstraintException;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.TransactionMapper;
import com.kth.nkshop.emtc.domain.common.TransactionSVO;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * 쿠폰/적립금 중복 등록 방지를 위해 트랜잭션아이디를 DB 등록 후 삭제하는 클래스
 *
 * @author minsung.lee
 * @since 2021. 11. 03.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2021. 11. 03.    minsung.lee        최초작성
 *      </pre>
 */

@Aspect
@Component
public class TransactionAspect {
    private final static Logger LOG = LoggerFactory.getLogger(TransactionAspect.class);

    @Autowired
    TransactionMapper transactionMapper;

    @Before("@annotation(com.kth.nkshop.emc.common.annotation.IntegrityConstraint)")
    public void beforeTargetMethod(JoinPoint joinPoint) throws IntegrityConstraintException {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        IntegrityConstraint integrityConstraint = methodSignature.getMethod().getAnnotation(IntegrityConstraint.class);
        String trstId = (String)TransactionAspect.getDynamicValue(methodSignature.getParameterNames(), joinPoint.getArgs(), integrityConstraint.trstId());

        try {
            if(StringUtil.isNotEmpty(trstId)) {
                TransactionSVO transactionSVO = new TransactionSVO();
                transactionSVO.setTrstIdVal(trstId);
                transactionSVO.setInstprId("EMC");
                transactionSVO.setMdfprId("EMC");
                transactionMapper.insertTrst(transactionSVO);

                LOG.info("Integrity Constraint : @Before inserted {} ", trstId);
            }
        } catch(Exception e) {
            throw new IntegrityConstraintException(HttpStatus.BAD_REQUEST, "이미 진행중인 요청이 있습니다.");
        }
    }

    @AfterReturning(pointcut = "@annotation(com.kth.nkshop.emc.common.annotation.IntegrityConstraint)", returning = "obj")
    public void afterReturningTargetMethod(JoinPoint joinPoint, Object obj) {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        IntegrityConstraint integrityConstraint = methodSignature.getMethod().getAnnotation(IntegrityConstraint.class);
        String trstId = (String)TransactionAspect.getDynamicValue(methodSignature.getParameterNames(), joinPoint.getArgs(), integrityConstraint.trstId());

        if(StringUtil.isNotEmpty(trstId)) {
            TransactionSVO transactionSVO = new TransactionSVO();
            transactionSVO.setTrstIdVal(trstId);
            transactionMapper.deleteTrst(transactionSVO);

            LOG.info("Integrity Constraint : @AfterReturning deleted {} ", trstId);
        }
    }

    @AfterThrowing(pointcut = "@annotation(com.kth.nkshop.emc.common.annotation.IntegrityConstraint)", throwing = "e")
    public void afterThrowingTargetMethod(JoinPoint joinPoint, Exception e) {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        IntegrityConstraint integrityConstraint = methodSignature.getMethod().getAnnotation(IntegrityConstraint.class);
        String trstId = (String)TransactionAspect.getDynamicValue(methodSignature.getParameterNames(), joinPoint.getArgs(), integrityConstraint.trstId());

        if(StringUtil.isNotEmpty(trstId)) {
            if(e instanceof IntegrityConstraintException) {
                LOG.info("Integrity Constraint : @AfterThrowing IntegrityConstraintException {} ", trstId);
            } else {
                TransactionSVO transactionSVO = new TransactionSVO();
                transactionSVO.setTrstIdVal(trstId);
                transactionMapper.deleteTrst(transactionSVO);

                LOG.info("Integrity Constraint : @AfterThrowing deleted {} ", trstId);
            }
        }
    }

    public static Object getDynamicValue(String[] parameterNames, Object[] args, String key) {
        ExpressionParser parser = new SpelExpressionParser();
        StandardEvaluationContext context = new StandardEvaluationContext();

        for (int i = 0; i < parameterNames.length; i++) {
            context.setVariable(parameterNames[i], args[i]);
        }
        return parser.parseExpression(key).getValue(context, Object.class);
    }
}


