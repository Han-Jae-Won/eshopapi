package com.kth.nkshop.emc.cstord.web.util;

import com.kth.nkshop.emc.common.util.SessionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class LoginUtil {

    /**
     * 로그인 시작 전, 이전 세션정보를 초기화시킨다.
     */
    public static void clearLoginSession() {
        SessionUtil.setApCi(null);
        SessionUtil.setGftCi(null);
        SessionUtil.setApUser(null);
        SessionUtil.setGftUser(null);
        SessionUtil.setGsCstId(null);
        SessionUtil.setApCstId(null);
    }
}
