/**
 * [KShopping] version [1.0.0]
 *
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 * This is a proprietary software of kth corp, and you may not use this file except in compliance
 * with license agreement with kth corp. Any redistribution or use of this software, with or without
 * modification shall be strictly prohibited without prior written approval of kth corp, and the
 * copyright notice above does not evidence any actual or intended publication of such software.
 *
 */
package com.kth.nkshop.emtc.cstord.api.controller.advice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.ResourceAccessException;

import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.OrderErrorCodeException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;

/**
 * 공통 에러 핸들러
 * 
 * @author stkim7
 * @since 2018.10.30
 * @version 1.0.0
 * @see
 * 
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *  수정일      수정자        수정내용
 * ----------    ---------      ------------
 * 2018.10.30  stkim7       최초작성
 *      </pre>
 */

@ControllerAdvice
public class GlobalControllerAdvice {
    private static final Logger LOG = LoggerFactory.getLogger(GlobalControllerAdvice.class);

    @ExceptionHandler(value = {RestException.class})
    @ResponseBody
    protected ResponseEntity<?> handleException(RestException ex) {
        // 정의한 익셉션 클래스에는 stack trace 정보가 포함되어 있어
        // 외부에는 에러 메시지만 내보내도록 하기 위해 Error response 새로 만듦
        HttpStatus httpStatus = ex.getHttpStatus();
        if (httpStatus == null) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return new ResponseEntity<>(new ErrorResponse(ex), httpStatus);
    }

    @ExceptionHandler(value = {OrderErrorCodeException.class})
    @ResponseBody
    protected RestResponse<?> handleException(OrderErrorCodeException ex) {
    	// 사용자가 정의한 에러코드를 화면에 내려주기 위한 Exception
    	return new RestResponse<>(ex.getErrorCode(), ex.getErrorMsg());
    }

    @ExceptionHandler(value = {Exception.class})
    @ResponseBody
    protected ResponseEntity<?> handleException(Exception ex) {
        LOG.error(ex.getMessage(),ex);
        return new ResponseEntity<>(new ErrorResponse(ex), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(value = {HttpMessageConversionException.class})
    @ResponseBody
    protected ResponseEntity<?> handleException(HttpMessageConversionException ex) {
        return new ResponseEntity<>(new ErrorResponse(ex), HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(value = {HttpRequestMethodNotSupportedException.class})
    @ResponseBody
    protected ResponseEntity<?> handleException(HttpRequestMethodNotSupportedException ex) {
        return new ResponseEntity<>(new ErrorResponse(ex), HttpStatus.METHOD_NOT_ALLOWED);
    }
    
    @ExceptionHandler(value = {ResourceAccessException.class})
    @ResponseBody
    protected ResponseEntity<?> handleException(ResourceAccessException ex) {
        return new ResponseEntity<>(new ErrorResponse(ex), HttpStatus.BAD_REQUEST);
    }
}
