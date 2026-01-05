/**
 * [KShopping] version [1.0.0]
 *
 * Copyright ⓒ [2025] ktalpha corp. All rights reserved.
 *
 * This is a proprietary software of ktalpha corp, and you may not use this file except in
 * compliance with license agreement with ktalpha corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of ktalpha corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */

package com.kth.nkshop.emc.cstord.web.util;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public final class ServletUtil {

    /**
     * UI -> API 요청 시 기존 쿠키를 유지하는 헤더 생성
     * @return
     */
    public static HttpHeaders getOriginHeader() {
        // 1. 현재 요청 가져오기
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (!(requestAttributes instanceof ServletRequestAttributes)) {
            return new HttpHeaders(); // 빈 헤더 반환
        }

        HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();

        // 2. 쿠키 가져오기
        Cookie[] cookies = request.getCookies();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON_UTF8);

        if (cookies != null && cookies.length > 0) {
            StringBuilder cookieHeader = new StringBuilder();
            for (int i = 0; i < cookies.length; i++) {
                Cookie cookie = cookies[i];
                cookieHeader.append(cookie.getName()).append("=").append(cookie.getValue());
                if (i < cookies.length - 1) {
                    cookieHeader.append("; ");
                }
            }
            // 3. Cookie 헤더 추가
            headers.add(HttpHeaders.COOKIE, cookieHeader.toString());
        }

        return headers;
    }

}
