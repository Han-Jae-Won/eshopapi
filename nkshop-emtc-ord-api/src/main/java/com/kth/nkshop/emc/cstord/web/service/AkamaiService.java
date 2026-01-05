package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;

/**
 * 아카마이 추가인증 처리 서비스
 *
 * @author jungmo
 * @version 1.0
 * @see <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 8. 7.        jungmo      최초 생성
 * </pre>
 * @since 25. 8. 7.
 */
public interface AkamaiService {
    /**
     * 아카마이 추가 인증 > URL 문자 발송
     * @param phoneNO
     * @param uuid,
     * @param procId
     * @return
     * @throws RestException
     */
    Boolean msgSend(String phoneNO, String uuid, String procId) throws RestException;
}
