package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import com.kth.nkshop.emtc.domain.giftishow.GiftiShowLogSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMessageSendCallBackRVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * 기프티쇼닷컴 결제 취소 수신 처리 Mapper
 *
 * @author minseo
 * @since 25. 8. 18.
 * @version 1.0
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 8. 18.       minseo      최초 생성
 * </pre>
 */
@Mapper
@Repository
public interface GiftiShowCallBackMapper {
    /* 기프티쇼 로그 테이블 GFTS_LOG_NO 생성 */
    String selectGiftiShowLogNo();

    /* 수신 결과 리포트 대상 e쿠폰 정보 조회 */
    GiftiShowMessageSendCallBackRVO selectEcpnInfoByTrid(@Param("ordIdParam") String ordIdParam, @Param("ordSeqParam") String ordSeqParam, @Param("ecpnDstSeqParam") String ecpnDstSeqParam);

    /* 수신 결과 리포트로 E쿠폰주문발송내역갱신 */
    int updateEcpnDstStsCdByMessageSendReport(GiftiShowMessageSendCallBackRVO rvo);

    /* 기프티쇼 로그 INSERT */
    void insertGiftiShowL(GiftiShowLogSVO giftiShowLogSVO);
}
