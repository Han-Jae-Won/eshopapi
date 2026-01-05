package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import com.kth.nkshop.emtc.domain.giftishow.GiftiShowLogSVO;
import com.kth.nkshop.emtc.domain.giftishow.OrdGftsRcvRflXSVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
@Repository
public interface GiftiShowMapper {
    /* 기프티쇼 로그  시퀀스 생성 */
    String selectLogNo();

    /* 기프티쇼 로그 INSERT */
    void insertGiftiShowL(GiftiShowLogSVO giftiShowLogSVO);

    /* 기프티쇼 로그 UPDATE */
    void updateGiftiShowL(GiftiShowLogSVO giftiShowLogSVO);

    /* 쿠폰재전송횟수 조회 */
    int getResendCouponCnt(Map<String, Object> paramMap);

    /* 기프티쇼 선물함 환불 제외 목록 */
    List<String> noRefundBrandCodeList();

    /* 핀번호로 거래아이디 조회 */
    String findOrdIdByPin(@Param("pinNo") String pinNo);

    /* 기프티쇼 수신거절 처리시 수신자번호 및 핀번호 UPDATE */
    void updateRecvRefuse(Map<String, Object> paramMap);

    /* 기프티쇼수신거부내역 로그  시퀀스 생성 */
    String selectSqOrdGftsRcvRflX();

    /* 기프티쇼수신거부내역 로그 INSERT */
    void insertOrdGftsRcvRflX(OrdGftsRcvRflXSVO ordGftsRcvRflXSVO);

    int selectTestMmsCount(Map<String, Object> sqlParam);

    Map<String, Object> selectEcpnPrdInfo(Map<String, Object> sqlParam);

    /* TR_ID로 발신자명 조회 */
    List<Map<String, Object>> selectSenderNameByTrId(@Param("chunk") List<String> trIdList);

    /* 기프티쇼 상품연동 아이디로 브랜드명 조회*/
    List<Map<String, Object>> selectBrandNameByGoodsCd(@Param("chunk") List<String> goodsCdList);
    
    /* 기프티쇼마스터 존재여부 */
    int selectGftsPrdCountByPrdId(Map<String, String> sqlParam);
    
    /* 기프티쇼마스터 상품번호 조회 */
    int selectGftsPrdCountByOrdId(Map<String, String> sqlParam);
    
    /* 기프티쇼마스터 trid 조회 */
    int selectGftsPrdCountByTrId(Map<String, String> sqlParam);
}
