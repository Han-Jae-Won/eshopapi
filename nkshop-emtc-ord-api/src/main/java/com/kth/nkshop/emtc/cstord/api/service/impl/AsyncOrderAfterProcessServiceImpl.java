/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in compliance
 * with license agreement with kth corp. Any redistribution or use of this software, with or without
 * modification shall be strictly prohibited without prior written approval of kth corp, and the
 * copyright notice above does not evidence any actual or intended publication of such software.
 */
package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.PgConstants;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderPayMapper;
import com.kth.nkshop.emtc.cstord.api.service.AsyncOrderAfterProcessService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.inipay.IniPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.inipay.IniPayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderEcpnDetailVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelTransSVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.kth.nkshop.emc.common.util.StringUtil;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * [class 설명]
 *
 * @author b2c
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025.08.13    b2c plateer        최초작성
 *      </pre>
 * @since 2025.08.13
 */
@Service
public class AsyncOrderAfterProcessServiceImpl implements AsyncOrderAfterProcessService {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(AsyncOrderAfterProcessService.class);

    @Value("${batch.server.url}")
    private String batchServerUrl;    // 배치서버 호출을 위한 주소 추가 2021-05-24 by Andrew Kim
    @Autowired
    private RestUtil restUtil;

    @Autowired
    OrderPayEcouponServiceImpl orderPayEcouopnService;
    @Autowired
    protected OrderPayMapper orderPayMapper;
    /*
        1. 즉시발송 대상 쿠폰들 발송 처리
        2. 물류 프로시져 호출
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void asyncEcpnAfterProcessTp10(String ordId) {
        LOG.info("asyncEcpnAfterProcessTp10 처리 시작 - Thread: {}", Thread.currentThread().getName());
        LOG.info("asyncEcpnAfterProcessTp10  - ordId: {} ", ordId);
        try {

            boolean isRetry = false;

            //E쿠폰 발송.
            isRetry = orderPayEcouopnService.onlySendEcouopn(ordId, false);     //1번째

            if (isRetry) {
                isRetry = orderPayEcouopnService.onlySendEcouopn(ordId, false); //2번째

                if (isRetry) {
                    isRetry = orderPayEcouopnService.onlySendEcouopn(ordId, true);//3번째 - 이번에 실패시 발송실패(90)으로 업데이트
                }
            }

            // KSHOPSR-1514 E쿠폰 물류데이터 입력 오류 수정 (ord_ord_bsc_d 테이블에 ord_sts_cd값이 '20'으로 되어야 물류데이터 입력처리됨)
                /* b2c tobe
                 즉시 발송 : 비동기 API처리
                 예약 발송 : 배치에서 실행
                */
            Map<String, Object> paramMap = new HashMap<String, Object>();
            paramMap.put("ORD_CLSF_CD", CodeConstants.ORD_CLSF_10);
            paramMap.put("USR_ID", "ASYNC");
            paramMap.put("ORD_ID", ordId);

            orderPayMapper.exceEcouponInvcStatus(paramMap);

            int successCnt = Integer.parseInt(StringUtil.defaultString(paramMap.get("SUCCES_CNT"), "0"));
            if (StringUtil.isEmpty(paramMap.get("RESULT_CODE")) || !"00000".equals(paramMap.get("RESULT_CODE")) || successCnt <= 0) {
                LOG.error(">>>물류데이터결과코드:{}, 결과메시지:{}, 결과성공횟수:{}", paramMap.get("RESULT_CODE"), paramMap.get("RESULT_ARGUMENTS"), paramMap.get("SUCCES_CNT"));
                // exception 던지지 말자
                //throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "E쿠폰 물류데이터 입력에 실패하였습니다.");
            }

            LOG.info("asyncEcpnAfterProcessTp10 처리 완료");

            // 결과를 DB에 저장하거나 알림 발송 등

        } catch (Exception e) {
            LOG.error("asyncEcpnAfterProcessTp10 처리 오류", e);
        }

    }

}
